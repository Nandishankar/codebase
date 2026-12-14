package com.custodymesh;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers(disabledWithoutDocker = true)
class CustodyMeshBackendIntegrationTest {

    private static final String RUNTIME_USER = "custodymesh_app";
    private static final String RUNTIME_PASS = UUID.randomUUID().toString();

    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine")
        .withDatabaseName("custodymesh")
        .withUsername("custodymesh_owner")
        .withPassword(UUID.randomUUID().toString());

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", () -> RUNTIME_USER);
        registry.add("spring.datasource.password", () -> RUNTIME_PASS);
        registry.add("spring.flyway.url", postgres::getJdbcUrl);
        registry.add("spring.flyway.user", postgres::getUsername);
        registry.add("spring.flyway.password", postgres::getPassword);
        registry.add("spring.flyway.placeholders.app_db_user", () -> RUNTIME_USER);
        registry.add("spring.flyway.placeholders.app_db_password", () -> RUNTIME_PASS);
    }

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void healthEndpointReturnsUpAndDatabaseUp() {
        RestClient client = RestClient.create("http://localhost:" + port);
        ResponseEntity<Map> response = client.get()
            .uri("/api/v1/health")
            .retrieve()
            .toEntity(Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("status", "UP");
        assertThat(response.getBody()).containsEntry("database", "UP");
    }

    @Test
    void protectedEndpointsRequireAuthentication() {
        RestClient client = RestClient.create("http://localhost:" + port);
        assertThatThrownBy(() -> client.get().uri("/api/v1/assets").retrieve().toBodilessEntity())
            .isInstanceOf(HttpClientErrorException.Unauthorized.class);
    }

    @Test
    void flywayCreatedExpectedTablesAndAppUserIsLeastPrivilege() {
        String currentUser = jdbcTemplate.queryForObject("SELECT current_user", String.class);
        assertThat(currentUser).isEqualTo(RUNTIME_USER);

        Boolean isSuper = jdbcTemplate.queryForObject(
            "SELECT rolsuper FROM pg_roles WHERE rolname = current_user",
            Boolean.class
        );
        assertThat(isSuper).isFalse();

        List<String> tables = jdbcTemplate.queryForList(
            """
            SELECT table_name FROM information_schema.tables
            WHERE table_schema = 'public' AND table_type = 'BASE TABLE'
            """,
            String.class
        );
        assertThat(tables).contains(
            "users", "organizations", "organization_members", "user_public_keys",
            "assets", "transfers", "custody_events", "evidence_files",
            "sync_conflicts", "disputes", "dispute_comments",
            "checkpoints", "notifications", "audit_logs"
        );

        List<String> privileges = jdbcTemplate.queryForList(
            """
            SELECT privilege_type FROM information_schema.role_table_grants
            WHERE grantee = current_user AND table_name = 'custody_events'
            """,
            String.class
        );
        assertThat(privileges).containsExactlyInAnyOrder("SELECT", "INSERT");
    }

    @Test
    void runtimeUserCanInsertAndSelectCustodyEventsButCannotUpdateOrDelete() {
        UUID orgId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID assetId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();

        jdbcTemplate.update(
            "INSERT INTO organizations (id, name, slug) VALUES (?, ?, ?)",
            orgId, "Physics Lab", "physics-lab-" + orgId.toString().substring(0, 8)
        );
        jdbcTemplate.update(
            "INSERT INTO users (id, email, full_name, password_hash, status) VALUES (?, ?, ?, ?, ?)",
            userId, "admin-" + userId + "@college.edu", "Lab Admin", "hash", "ACTIVE"
        );
        jdbcTemplate.update(
            """
            INSERT INTO assets (id, org_id, tag, name, category, status, custodian_id, head_seq, head_hash)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            assetId, orgId, "TAG-" + assetId.toString().substring(0, 8), "Oscilloscope",
            "Electronics", "IN_CUSTODY", userId, 0, "0".repeat(64)
        );
        jdbcTemplate.update(
            """
            INSERT INTO custody_events (id, org_id, asset_id, seq, type, prev_hash, event_hash, body_json)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?::jsonb)
            """,
            eventId, orgId, assetId, 0L, "REGISTRATION", "0".repeat(64), "a".repeat(64), "{}"
        );

        Integer count = jdbcTemplate.queryForObject(
            "SELECT count(*) FROM custody_events WHERE id = ?",
            Integer.class,
            eventId
        );
        assertThat(count).isEqualTo(1);

        assertThatThrownBy(() ->
            jdbcTemplate.update("UPDATE custody_events SET type = 'TAMPERED' WHERE id = ?", eventId)
        ).isInstanceOf(DataAccessException.class);

        assertThatThrownBy(() ->
            jdbcTemplate.update("DELETE FROM custody_events WHERE id = ?", eventId)
        ).isInstanceOf(DataAccessException.class);
    }
}


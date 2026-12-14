-- Least-privilege runtime role setup.
-- Application runtime user can SELECT and INSERT on custody_events (and checkpoints, audit_logs),
-- and has NO UPDATE, DELETE, or TRUNCATE rights on append-only tables.

DO $$
DECLARE
    app_role TEXT := '${app_db_user}';
    app_pass TEXT := '${app_db_password}';
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = app_role) THEN
        EXECUTE format(
            'CREATE ROLE %I WITH LOGIN PASSWORD %L NOSUPERUSER NOCREATEDB NOCREATEROLE NOINHERIT',
            app_role,
            app_pass
        );
    ELSE
        EXECUTE format(
            'ALTER ROLE %I WITH LOGIN PASSWORD %L NOSUPERUSER NOCREATEDB NOCREATEROLE NOINHERIT',
            app_role,
            app_pass
        );
    END IF;

    EXECUTE 'REVOKE ALL ON SCHEMA public FROM PUBLIC';
    EXECUTE 'REVOKE ALL ON ALL TABLES IN SCHEMA public FROM PUBLIC';

    EXECUTE format('GRANT USAGE ON SCHEMA public TO %I', app_role);

    -- Mutable operational tables
    EXECUTE format(
        'GRANT SELECT, INSERT, UPDATE, DELETE ON users, organizations, organization_members, user_public_keys, assets, transfers, evidence_files, sync_conflicts, disputes, dispute_comments, notifications TO %I',
        app_role
    );

    -- Append-only integrity and audit tables: SELECT and INSERT only
    EXECUTE format(
        'GRANT SELECT, INSERT ON custody_events, checkpoints, audit_logs TO %I',
        app_role
    );
    EXECUTE format(
        'REVOKE UPDATE, DELETE, TRUNCATE ON custody_events, checkpoints, audit_logs FROM %I',
        app_role
    );
END
$$;


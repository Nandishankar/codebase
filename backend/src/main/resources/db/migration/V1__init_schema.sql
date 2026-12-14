-- CustodyMesh initial schema (Design Document v1)
-- Executed by the Flyway migration/owner user.

CREATE TABLE users (
    id                UUID PRIMARY KEY,
    email             TEXT NOT NULL UNIQUE,
    full_name         TEXT NOT NULL,
    password_hash     TEXT NOT NULL,
    status            TEXT NOT NULL,
    is_platform_admin BOOLEAN NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE organizations (
    id         UUID PRIMARY KEY,
    name       TEXT NOT NULL,
    slug       TEXT UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE organization_members (
    id         UUID PRIMARY KEY,
    org_id     UUID NOT NULL REFERENCES organizations(id),
    user_id    UUID NOT NULL REFERENCES users(id),
    role       TEXT NOT NULL,
    status     TEXT NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (org_id, user_id)
);

CREATE TABLE user_public_keys (
    id              UUID PRIMARY KEY,
    user_id         UUID NOT NULL REFERENCES users(id),
    device_label    TEXT NOT NULL,
    public_key      TEXT NOT NULL,
    key_fingerprint TEXT NOT NULL,
    status          TEXT NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    revoked_at      TIMESTAMPTZ
);

CREATE TABLE assets (
    id           UUID PRIMARY KEY,
    org_id       UUID NOT NULL REFERENCES organizations(id),
    tag          TEXT NOT NULL,
    name         TEXT NOT NULL,
    serial       TEXT,
    category     TEXT NOT NULL,
    department   TEXT,
    status       TEXT NOT NULL,
    custodian_id UUID REFERENCES users(id),
    head_seq     BIGINT NOT NULL DEFAULT 0,
    head_hash    CHAR(64),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (org_id, tag),
    CHECK (head_seq >= 0),
    CHECK (head_hash IS NULL OR char_length(head_hash) = 64)
);

CREATE TABLE transfers (
    id         UUID PRIMARY KEY,
    org_id     UUID NOT NULL REFERENCES organizations(id),
    asset_id   UUID NOT NULL REFERENCES assets(id),
    from_user  UUID NOT NULL REFERENCES users(id),
    to_user    UUID NOT NULL REFERENCES users(id),
    state      TEXT NOT NULL,
    offer_json JSONB NOT NULL,
    sender_sig TEXT NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Append-only hash-chained ledger. Application runtime user must never UPDATE or DELETE rows.
CREATE TABLE custody_events (
    id          UUID PRIMARY KEY,
    org_id      UUID NOT NULL REFERENCES organizations(id),
    asset_id    UUID NOT NULL REFERENCES assets(id),
    seq         BIGINT NOT NULL,
    type        TEXT NOT NULL,
    prev_hash   CHAR(64) NOT NULL,
    event_hash  CHAR(64) NOT NULL,
    body_json   JSONB NOT NULL,
    received_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (asset_id, seq),
    UNIQUE (event_hash),
    CHECK (seq >= 0),
    CHECK (char_length(prev_hash) = 64),
    CHECK (char_length(event_hash) = 64)
);

CREATE TABLE evidence_files (
    id          UUID PRIMARY KEY,
    org_id      UUID NOT NULL REFERENCES organizations(id),
    asset_id    UUID REFERENCES assets(id),
    sha256      CHAR(64) NOT NULL,
    size        BIGINT NOT NULL,
    mime        TEXT NOT NULL,
    storage_key TEXT NOT NULL,
    uploader_id UUID NOT NULL REFERENCES users(id),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (org_id, sha256),
    CHECK (size >= 0),
    CHECK (char_length(sha256) = 64)
);

CREATE TABLE sync_conflicts (
    id                  UUID PRIMARY KEY,
    org_id              UUID NOT NULL REFERENCES organizations(id),
    asset_id            UUID NOT NULL REFERENCES assets(id),
    transfer_id         UUID,
    body_json           JSONB NOT NULL,
    reason              TEXT NOT NULL,
    status              TEXT NOT NULL,
    resolution_event_id UUID REFERENCES custody_events(id),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    resolved_at         TIMESTAMPTZ
);

CREATE TABLE disputes (
    id          UUID PRIMARY KEY,
    org_id      UUID NOT NULL REFERENCES organizations(id),
    asset_id    UUID NOT NULL REFERENCES assets(id),
    transfer_id UUID REFERENCES transfers(id),
    raised_by   UUID NOT NULL REFERENCES users(id),
    status      TEXT NOT NULL,
    title       TEXT NOT NULL,
    description TEXT NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    closed_at   TIMESTAMPTZ
);

CREATE TABLE dispute_comments (
    id         UUID PRIMARY KEY,
    org_id     UUID NOT NULL REFERENCES organizations(id),
    dispute_id UUID NOT NULL REFERENCES disputes(id),
    author_id  UUID NOT NULL REFERENCES users(id),
    body       TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE checkpoints (
    id         UUID PRIMARY KEY,
    org_id     UUID NOT NULL REFERENCES organizations(id),
    body_json  JSONB NOT NULL,
    signature  TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE notifications (
    id           UUID PRIMARY KEY,
    org_id       UUID NOT NULL REFERENCES organizations(id),
    recipient_id UUID NOT NULL REFERENCES users(id),
    type         TEXT NOT NULL,
    title        TEXT NOT NULL,
    message      TEXT NOT NULL,
    read_at      TIMESTAMPTZ,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE audit_logs (
    id           UUID PRIMARY KEY,
    org_id       UUID REFERENCES organizations(id),
    actor_id     UUID REFERENCES users(id),
    action       TEXT NOT NULL,
    target_type  TEXT,
    target_id    UUID,
    details_json JSONB,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_org_members_user ON organization_members (user_id);
CREATE INDEX idx_public_keys_user ON user_public_keys (user_id);
CREATE INDEX idx_assets_org ON assets (org_id);
CREATE INDEX idx_transfers_asset_state ON transfers (asset_id, state);
CREATE INDEX idx_custody_events_org_asset ON custody_events (org_id, asset_id, seq);
CREATE INDEX idx_sync_conflicts_org_asset ON sync_conflicts (org_id, asset_id, status);
CREATE INDEX idx_disputes_org_asset ON disputes (org_id, asset_id, status);
CREATE INDEX idx_notifications_recipient ON notifications (recipient_id, read_at);
CREATE INDEX idx_audit_logs_org_created ON audit_logs (org_id, created_at);


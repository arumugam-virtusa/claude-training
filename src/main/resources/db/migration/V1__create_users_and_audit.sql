-- V1__create_users_and_audit.sql
-- NFR-05: append-only migrations. No DROP/destructive ALTER ever, in this or any future migration.

CREATE TABLE users (
    id              UUID PRIMARY KEY,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    role            VARCHAR(20)  NOT NULL,
    status          VARCHAR(20)  NOT NULL,
    available_cash  DECIMAL(19,2) NOT NULL,
    created_at      TIMESTAMP NOT NULL
);

CREATE TABLE role_change_audit (
    id               UUID PRIMARY KEY,
    target_user_id   UUID NOT NULL,
    actor_user_id    UUID NOT NULL,
    previous_role    VARCHAR(20) NOT NULL,
    new_role         VARCHAR(20) NOT NULL,
    timestamp        TIMESTAMP NOT NULL
);

CREATE INDEX idx_role_change_audit_target ON role_change_audit(target_user_id);

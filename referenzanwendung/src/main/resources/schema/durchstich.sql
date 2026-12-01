-- Schema der Referenzanwendung fuer den Durchstich. Tabellenform nach SPEC-256 (obj_<typeId> mit Historie, tenant_id
-- in jedem Schluessel), Tabellen der Ports nach SPEC-441 und der Datensatz des Lebenszyklus (iam_, SPEC-446 Nr. 2).
-- Grenze: von Hand geschrieben; die Ableitung der Schemadatei (SPEC-256) und der Migrationsschritt (SPEC-282) fehlen.
CREATE TABLE IF NOT EXISTS blf_tenant (
    tenant_id text PRIMARY KEY,
    state     text   NOT NULL,
    version   bigint NOT NULL
);

CREATE TABLE IF NOT EXISTS obj_identity (
    tenant_id   text   NOT NULL,
    id          uuid   NOT NULL,
    version     bigint NOT NULL,
    given_name  text,
    family_name text,
    email       text,
    PRIMARY KEY (tenant_id, id)
);

CREATE TABLE IF NOT EXISTS obj_identity_history (
    tenant_id   text   NOT NULL,
    id          uuid   NOT NULL,
    version     bigint NOT NULL,
    given_name  text,
    family_name text,
    email       text,
    PRIMARY KEY (tenant_id, id, version)
);

CREATE TABLE IF NOT EXISTS blf_outbox (
    tenant_id      text        NOT NULL,
    event_id       uuid        NOT NULL,
    aggregate_id   uuid        NOT NULL,
    occurred_at    timestamptz NOT NULL,
    type           text        NOT NULL,
    message_key    text        NOT NULL,
    headers        text        NOT NULL,
    body           bytea       NOT NULL,
    message_digest text        NOT NULL,
    causes         text        NOT NULL,
    PRIMARY KEY (tenant_id, event_id)
);

CREATE TABLE IF NOT EXISTS blf_audit_head (
    tenant_id  text PRIMARY KEY,
    sequence   bigint NOT NULL,
    audit_id   uuid,
    event_hash text
);

CREATE TABLE IF NOT EXISTS blf_audit (
    tenant_id          text        NOT NULL,
    sequence           bigint      NOT NULL,
    audit_id           uuid        NOT NULL,
    actor_issuer       text        NOT NULL,
    actor_principal_id text        NOT NULL,
    action             text        NOT NULL,
    object_kind        text        NOT NULL,
    object_type_id     text,
    object_id          text        NOT NULL,
    object_version     bigint,
    occurred_at        text        NOT NULL,
    correlation_id     text        NOT NULL,
    outcome            text        NOT NULL,
    reason_code        text,
    previous_hash      text        NOT NULL,
    event_hash         text        NOT NULL,
    appended_at        timestamptz NOT NULL,
    PRIMARY KEY (tenant_id, sequence)
);

CREATE TABLE IF NOT EXISTS iam_identity_lifecycle (
    tenant_id   text    NOT NULL,
    identity_id text    NOT NULL,
    kind        text    NOT NULL,
    state       text    NOT NULL,
    ever_active boolean NOT NULL,
    since       text    NOT NULL,
    version     bigint  NOT NULL,
    PRIMARY KEY (tenant_id, identity_id)
);

-- Altform der Audit-Tabellen, wie sie das Durchstich-DDL der Referenzanwendung auf einer bestehenden Installation
-- anlegt oder additiv ergaenzt. Jeder Abschnitt gleicht Byte fuer Byte einem Abschnitt von
-- referenzanwendung/src/main/resources/schema/durchstich.sql; DurchstichAltformTest der Referenzanwendung haelt das.
-- Abschnitt aus durchstich.sql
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
    correlation_id     varchar(128) NOT NULL,
    outcome            text        NOT NULL,
    reason_code        text,
    previous_hash      text        NOT NULL,
    event_hash         text        NOT NULL,
    appended_at        timestamptz NOT NULL,
    PRIMARY KEY (tenant_id, sequence)
);

ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS payload text NOT NULL DEFAULT '{}';
ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS policy_change text;
CREATE UNIQUE INDEX IF NOT EXISTS ux_blf_audit_id ON blf_audit (tenant_id, audit_id);

CREATE TABLE IF NOT EXISTS blf_installation_audit_head (
    singleton       boolean PRIMARY KEY CHECK (singleton = TRUE),
    installation_id text    NOT NULL,
    root_hash       text    NOT NULL,
    sequence        bigint  NOT NULL,
    audit_id        uuid,
    event_hash      text
);

CREATE TABLE IF NOT EXISTS blf_installation_audit_event (
    installation_id text        NOT NULL,
    sequence        bigint      NOT NULL,
    audit_id        uuid        NOT NULL UNIQUE,
    action          text        NOT NULL,
    occurred_at     timestamptz NOT NULL,
    correlation_id  varchar(128) NOT NULL,
    outcome         text        NOT NULL,
    previous_hash   text        NOT NULL,
    event_hash      text        NOT NULL,
    appended_at     timestamptz NOT NULL,
    payload         text        NOT NULL,
    PRIMARY KEY (installation_id, sequence)
);

-- Das Archivpräfix und exakte Zeitwerte ergänzen bestehende Audit-Ketten ohne Änderung alter Siegel.
ALTER TABLE blf_audit_head ADD COLUMN IF NOT EXISTS archived_through bigint;
ALTER TABLE blf_installation_audit_head ADD COLUMN IF NOT EXISTS archived_through bigint;
ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS ids_are_json boolean;
ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS occurred_at_submillis bigint;
ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS appended_at_submicro bigint;
ALTER TABLE blf_installation_audit_event ADD COLUMN IF NOT EXISTS occurred_at_submillis bigint;
ALTER TABLE blf_installation_audit_event ADD COLUMN IF NOT EXISTS appended_at_submicro bigint;

CREATE TABLE IF NOT EXISTS blf_audit_checkpoint (
    tenant_id    text NOT NULL,
    sequence     bigint NOT NULL,
    head_audit_id uuid NOT NULL,
    head_hash    text NOT NULL,
    anchor_hash  text NOT NULL,
    signed_at    timestamptz NOT NULL,
    key_id       text NOT NULL,
    gap          jsonb,
    signature    text NOT NULL,
    PRIMARY KEY (tenant_id, sequence)
);

CREATE TABLE IF NOT EXISTS blf_installation_audit_checkpoint (
    sequence      bigint PRIMARY KEY,
    head_audit_id uuid NOT NULL,
    head_hash     text NOT NULL,
    anchor_hash   text NOT NULL,
    signed_at     timestamptz NOT NULL,
    key_id        text NOT NULL,
    gap           jsonb,
    signature     text NOT NULL
);

ALTER TABLE blf_audit_checkpoint ADD COLUMN IF NOT EXISTS signed_at_submicro bigint;
ALTER TABLE blf_installation_audit_checkpoint ADD COLUMN IF NOT EXISTS signed_at_submicro bigint;
-- Abschnitt aus durchstich.sql
ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS rule_package_id text;
ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS rule_package_version text;
-- Abschnitt aus durchstich.sql
ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS governance text;
ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS drift text;

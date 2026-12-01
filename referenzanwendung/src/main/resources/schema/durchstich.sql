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

-- Regelpakete und Neuberechnung: Tabellen des Katalogs (blf-catalog, SPEC-446 Nr. 5) und der Auftraege
-- (RecalculationStore, SPEC-441 Nr. 6), das berechnete Attribut der Identitaet und der Stand der Regel im Audit
-- (SPEC-123 a)).
ALTER TABLE obj_identity ADD COLUMN IF NOT EXISTS display_name text;
ALTER TABLE obj_identity_history ADD COLUMN IF NOT EXISTS display_name text;
ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS rule_package_id text;
ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS rule_package_version text;

CREATE TABLE IF NOT EXISTS blf_rule_package_sequence (
    tenant_id     text   NOT NULL,
    counter_id    text   NOT NULL,
    last_sequence bigint NOT NULL,
    PRIMARY KEY (tenant_id, counter_id)
);

CREATE TABLE IF NOT EXISTS blf_rule_package_receipt (
    tenant_id   text   NOT NULL,
    package_id  text   NOT NULL,
    version     text   NOT NULL,
    digest      text   NOT NULL,
    sequence    bigint NOT NULL,
    received_at text   NOT NULL,
    content     text   NOT NULL,
    PRIMARY KEY (tenant_id, package_id, version, digest),
    UNIQUE (tenant_id, sequence)
);

CREATE TABLE IF NOT EXISTS blf_rule_package_lifecycle (
    tenant_id  text NOT NULL,
    package_id text NOT NULL,
    version    text NOT NULL,
    digest     text NOT NULL,
    status     text NOT NULL,
    PRIMARY KEY (tenant_id, package_id, version, digest)
);

CREATE TABLE IF NOT EXISTS blf_rule_package_state (
    tenant_id        text   NOT NULL,
    state_key        text   NOT NULL,
    package_id       text   NOT NULL,
    active_version   text,
    active_digest    text,
    active_sequence  bigint,
    highest_sequence bigint NOT NULL,
    revision         bigint NOT NULL,
    PRIMARY KEY (tenant_id, state_key)
);

CREATE TABLE IF NOT EXISTS blf_recalculation_job (
    tenant_id            text        NOT NULL,
    job_id               uuid        NOT NULL,
    object_id            uuid        NOT NULL,
    type_id              text        NOT NULL,
    rule_package_id      text        NOT NULL,
    rule_package_version text        NOT NULL,
    cause_id             uuid        NOT NULL,
    cause_version        bigint      NOT NULL,
    causes               text        NOT NULL,
    status               text        NOT NULL,
    attempts             integer     NOT NULL,
    next_run_at          timestamptz NOT NULL,
    lease_version        bigint      NOT NULL,
    lease_until          timestamptz,
    PRIMARY KEY (tenant_id, job_id),
    UNIQUE (tenant_id, object_id, rule_package_id, rule_package_version, cause_id, cause_version)
);

CREATE INDEX IF NOT EXISTS blf_recalculation_job_due ON blf_recalculation_job (tenant_id, status, next_run_at);

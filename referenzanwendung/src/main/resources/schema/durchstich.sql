-- Grundbestand der Referenzanwendung fuer den Durchstich. Tabellenform nach SPEC-256 (obj_<typeId> mit Historie,
-- rel_<relationId>, tenant_id in jedem Schluessel), Tabellen der Ports nach SPEC-441.
-- Der gemeinsame Schemaaufbau ergaenzt die IAM-Modultabellen und blf_command aus den abgeleiteten Quellen.
CREATE TABLE IF NOT EXISTS blf_tenant (
    tenant_id text PRIMARY KEY,
    state     text   NOT NULL,
    version   bigint NOT NULL
);

CREATE TABLE IF NOT EXISTS obj_identity (
    tenant_id   text   NOT NULL,
    id          uuid   NOT NULL,
    schema_version  text   NOT NULL,
    version     bigint NOT NULL,
    x_given_name  text,
    x_family_name text,
    x_email       text,
    PRIMARY KEY (tenant_id, id)
);

CREATE TABLE IF NOT EXISTS obj_identity_history (
    tenant_id   text   NOT NULL,
    id          uuid   NOT NULL,
    schema_version  text   NOT NULL,
    version     bigint NOT NULL,
    x_given_name  text,
    x_family_name text,
    x_email       text,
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

ALTER TABLE blf_outbox
    ADD COLUMN IF NOT EXISTS occurred_at_submicro bigint,
    ADD COLUMN IF NOT EXISTS handled_at timestamptz,
    ADD COLUMN IF NOT EXISTS handled_at_submicro bigint,
    ADD COLUMN IF NOT EXISTS sent_at timestamptz,
    ADD COLUMN IF NOT EXISTS sent_at_submicro bigint,
    ADD COLUMN IF NOT EXISTS trace_context text,
    ALTER COLUMN aggregate_id DROP NOT NULL,
    ALTER COLUMN type DROP NOT NULL,
    ALTER COLUMN message_key DROP NOT NULL,
    ALTER COLUMN headers DROP NOT NULL,
    ALTER COLUMN body DROP NOT NULL;
ALTER TABLE blf_outbox ALTER COLUMN trace_context TYPE text USING trace_context::text;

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
    correlation_id  text        NOT NULL,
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

-- Regelpakete und Neuberechnung: Tabellen des Katalogs (blf-catalog, SPEC-446 Nr. 5) und der Auftraege
-- (RecalculationStore, SPEC-441 Nr. 6), das berechnete Attribut der Identitaet und der Stand der Regel im Audit
-- (SPEC-123 a)).
ALTER TABLE obj_identity ADD COLUMN IF NOT EXISTS x_display_name text;
ALTER TABLE obj_identity_history ADD COLUMN IF NOT EXISTS x_display_name text;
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
    signatures  text   NOT NULL,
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

ALTER TABLE blf_recalculation_job ADD COLUMN IF NOT EXISTS next_run_at_submicro bigint;
ALTER TABLE blf_recalculation_job ADD COLUMN IF NOT EXISTS lease_until_submicro bigint;

CREATE TABLE IF NOT EXISTS blf_activation_job (
    tenant_id  text    NOT NULL,
    package_id text    NOT NULL,
    sequence   bigint  NOT NULL,
    type_id    text    NOT NULL,
    causes     text    NOT NULL,
    cursor     uuid,
    completed  boolean NOT NULL,
    version    bigint  NOT NULL,
    PRIMARY KEY (tenant_id, package_id, sequence, type_id)
);

CREATE TABLE IF NOT EXISTS blf_open_input_cause (
    tenant_id        text   NOT NULL,
    change_id        uuid   NOT NULL,
    object_id        uuid   NOT NULL,
    input_key        text   NOT NULL,
    attribute_id     text,
    relation_type_id text,
    target_id        uuid,
    cause_id         uuid   NOT NULL,
    cause_version    bigint NOT NULL,
    event_id         uuid,
    causes           text   NOT NULL,
    jobs             jsonb,
    PRIMARY KEY (tenant_id, change_id, object_id, input_key)
);

CREATE TABLE IF NOT EXISTS blf_recalculation_block (
    tenant_id      text        NOT NULL,
    object_id      uuid        NOT NULL,
    attribute_id   text        NOT NULL,
    baseline       text,
    inputs         text        NOT NULL,
    causes         text        NOT NULL,
    since          timestamptz NOT NULL,
    since_submicro bigint,
    version        bigint      NOT NULL,
    PRIMARY KEY (tenant_id, object_id, attribute_id)
);

-- permissions: Textliste der Berechtigungen (SPEC-253 Nr. 10 a)) als JSON-Array in text; der Attributtyp LIST (SPEC-254) fehlt.
CREATE TABLE IF NOT EXISTS obj_role (
    tenant_id   text   NOT NULL,
    id          uuid   NOT NULL,
    schema_version  text   NOT NULL,
    version     bigint NOT NULL,
    name        text,
    permissions text,
    PRIMARY KEY (tenant_id, id)
);

CREATE TABLE IF NOT EXISTS obj_role_history (
    tenant_id   text   NOT NULL,
    id          uuid   NOT NULL,
    schema_version  text   NOT NULL,
    version     bigint NOT NULL,
    name        text,
    permissions text,
    PRIMARY KEY (tenant_id, id, version)
);

CREATE TABLE IF NOT EXISTS rel_role_assignment (
    tenant_id   text   NOT NULL,
    relation_id uuid   NOT NULL,
    source_id   uuid   NOT NULL,
    target_id   uuid   NOT NULL,
    version     bigint NOT NULL,
    PRIMARY KEY (tenant_id, relation_id),
    CONSTRAINT fk_rel_role_assignment_source FOREIGN KEY (tenant_id, source_id) REFERENCES obj_role (tenant_id, id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_rel_role_assignment_target FOREIGN KEY (tenant_id, target_id) REFERENCES obj_identity (tenant_id, id)
        ON DELETE RESTRICT
);
CREATE INDEX IF NOT EXISTS rel_role_assignment_source ON rel_role_assignment (tenant_id, source_id);
CREATE INDEX IF NOT EXISTS rel_role_assignment_target ON rel_role_assignment (tenant_id, target_id);

-- Konto einer Identitaet in einem Ziel (SPEC-253 Nr. 10 b)); die Relation account_of fuehrt es zur Identitaet.
CREATE TABLE IF NOT EXISTS obj_account (
    tenant_id       text    NOT NULL,
    id              uuid    NOT NULL,
    schema_version   text   NOT NULL,
    version         bigint  NOT NULL,
    target_id       text,
    external_id     text,
    state           text,
    service_account boolean,
    stable_id       text,
    PRIMARY KEY (tenant_id, id)
);

CREATE TABLE IF NOT EXISTS obj_account_history (
    tenant_id       text    NOT NULL,
    id              uuid    NOT NULL,
    schema_version   text   NOT NULL,
    version         bigint  NOT NULL,
    target_id       text,
    external_id     text,
    state           text,
    service_account boolean,
    stable_id       text,
    PRIMARY KEY (tenant_id, id, version)
);

CREATE TABLE IF NOT EXISTS rel_account_of (
    tenant_id   text   NOT NULL,
    relation_id uuid   NOT NULL,
    source_id   uuid   NOT NULL,
    target_id   uuid   NOT NULL,
    version     bigint NOT NULL,
    PRIMARY KEY (tenant_id, relation_id),
    CONSTRAINT fk_rel_account_of_source FOREIGN KEY (tenant_id, source_id) REFERENCES obj_account (tenant_id, id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_rel_account_of_target FOREIGN KEY (tenant_id, target_id) REFERENCES obj_identity (tenant_id, id)
        ON DELETE RESTRICT
);
-- max 1: eindeutig auf [tenant_id, source_id]; Name ux_ + 16 Hexziffern SHA-256('<Tabelle>.source_id'), SPEC-256 Nr. 4
CREATE UNIQUE INDEX IF NOT EXISTS ux_f97aae2865bc20f4 ON rel_account_of (tenant_id, source_id);
CREATE INDEX IF NOT EXISTS rel_account_of_target ON rel_account_of (tenant_id, target_id);

-- Verantwortliche einer Dienstidentitaet (SPEC-253 Nr. 10 d)): Quelle die Dienstidentitaet, Ziel die verantwortliche Identitaet.
CREATE TABLE IF NOT EXISTS rel_identity_responsible (
    tenant_id   text   NOT NULL,
    relation_id uuid   NOT NULL,
    source_id   uuid   NOT NULL,
    target_id   uuid   NOT NULL,
    version     bigint NOT NULL,
    PRIMARY KEY (tenant_id, relation_id),
    CONSTRAINT fk_rel_identity_responsible_source FOREIGN KEY (tenant_id, source_id) REFERENCES obj_identity (tenant_id, id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_rel_identity_responsible_target FOREIGN KEY (tenant_id, target_id) REFERENCES obj_identity (tenant_id, id)
        ON DELETE RESTRICT
);
-- max 1: eindeutig auf [tenant_id, source_id]; Name ux_ + 16 Hexziffern SHA-256('<Tabelle>.source_id'), SPEC-256 Nr. 4
CREATE UNIQUE INDEX IF NOT EXISTS ux_773732f5fbf94168 ON rel_identity_responsible (tenant_id, source_id);
CREATE INDEX IF NOT EXISTS rel_identity_responsible_target ON rel_identity_responsible (tenant_id, target_id);

-- Prozess und Zuweisung: das gelesene Attribut der Regel, das Genehmigungskennzeichen der Rolle (SPEC-253 Nr. 10 a)),
-- Kennungen der Governance (SPEC-314 Nr. 4 b)) und Felder von DRIFT_REPORTED (SPEC-123 g)) im Audit.
ALTER TABLE obj_identity ADD COLUMN IF NOT EXISTS x_department text;
ALTER TABLE obj_identity_history ADD COLUMN IF NOT EXISTS x_department text;
ALTER TABLE obj_role ADD COLUMN IF NOT EXISTS approval_required boolean;
ALTER TABLE obj_role_history ADD COLUMN IF NOT EXISTS approval_required boolean;
ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS governance text;
ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS drift text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS locks text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS since text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS deletion_due_at text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS erasure_started_at text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS key_destruction_pending boolean;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS recorded_destroyed_keys text[];

CREATE TABLE IF NOT EXISTS blf_process_instance (
    tenant_id           text   NOT NULL,
    instance_id         text   NOT NULL,
    package_id          text   NOT NULL,
    definition_id       text   NOT NULL,
    definition_version  text   NOT NULL,
    package_digest      text   NOT NULL,
    trigger_event_id    text   NOT NULL,
    trigger_occurred_at text   NOT NULL,
    subject_id          text,
    causes              text   NOT NULL,
    status              text   NOT NULL,
    correlation_id      text   NOT NULL,
    current_step        text   NOT NULL,
    results             text   NOT NULL,
    step_attempts       bigint NOT NULL,
    next_run_at         bigint NOT NULL,
    lease_version       bigint NOT NULL,
    lease_until         bigint,
    PRIMARY KEY (tenant_id, instance_id)
);
CREATE UNIQUE INDEX IF NOT EXISTS blf_process_instance_trigger ON blf_process_instance (tenant_id, definition_id, trigger_event_id);
CREATE INDEX IF NOT EXISTS blf_process_instance_due ON blf_process_instance (tenant_id, status, next_run_at);

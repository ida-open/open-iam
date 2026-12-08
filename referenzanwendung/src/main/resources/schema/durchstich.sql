-- Schema der Referenzanwendung fuer den Durchstich. Tabellenform nach SPEC-256 (obj_<typeId> mit Historie, rel_<relationId>,
-- tenant_id in jedem Schluessel), Tabellen der Ports nach SPEC-441, der Datensatz des Lebenszyklus und die Datensaetze
-- der Provisionierung nach SPEC-451 Nr. 7 (iam_, SPEC-446 Nr. 2). Zeitpunkte der Auftraege stehen als Millisekunden seit
-- der Epoche, desired und verification als kanonisches JSON in text.
-- Grenze: von Hand geschrieben; die Ableitung der Schemadatei (SPEC-256) und der Migrationsschritt (SPEC-282) fehlen.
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

CREATE TABLE IF NOT EXISTS iam_identity_lifecycle (
    tenant_id   text    NOT NULL,
    identity_id text    NOT NULL,
    kind        text    NOT NULL,
    state       text    NOT NULL,
    reason      text,
    ever_active boolean NOT NULL,
    since       text    NOT NULL,
    version     bigint  NOT NULL,
    PRIMARY KEY (tenant_id, identity_id)
);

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

CREATE TABLE IF NOT EXISTS iam_target_pair (
    tenant_id       text   NOT NULL,
    target_id       text   NOT NULL,
    subject_id      text   NOT NULL,
    target_type     text   NOT NULL,
    subject_type_id text   NOT NULL,
    desired_version bigint NOT NULL,
    external_id     text,
    ever_managed    boolean NOT NULL,
    version         bigint NOT NULL,
    PRIMARY KEY (tenant_id, target_id, subject_id)
);
CREATE INDEX IF NOT EXISTS iam_target_pair_subject_id ON iam_target_pair (tenant_id, subject_id);

-- Nachweis der Anlage je Paar (AccountCreation, SPEC-365 Nr. 3): das Kennzeichen, das der Connector vor dem Senden meldet.
CREATE TABLE IF NOT EXISTS iam_account_creation (
    tenant_id  text   NOT NULL,
    target_id  text   NOT NULL,
    object_id  text   NOT NULL,
    marker     text   NOT NULL,
    created_at bigint NOT NULL,
    PRIMARY KEY (tenant_id, target_id, object_id)
);

CREATE TABLE IF NOT EXISTS iam_provisioning_order (
    tenant_id        text    NOT NULL,
    order_id         text    NOT NULL,
    command_id       text    NOT NULL,
    target_id        text    NOT NULL,
    binding_id       text    NOT NULL,
    subject_type_id  text    NOT NULL,
    subject_id       text    NOT NULL,
    subject_person_ids text  NOT NULL,
    desired_version  bigint  NOT NULL,
    mapping_version  bigint  NOT NULL,
    desired          text    NOT NULL,
    causes           text    NOT NULL,
    state            text    NOT NULL,
    attempts         bigint  NOT NULL,
    read_retries     bigint  NOT NULL,
    next_run_at      bigint  NOT NULL,
    lease_version    bigint  NOT NULL,
    lease_until      bigint,
    outcome_unknown  boolean NOT NULL,
    visible_until    bigint,
    external_id      text,
    last_error_code  text,
    last_reason_code text,
    verification     text,
    correlation_id   text    NOT NULL,
    created_at       bigint  NOT NULL,
    version          bigint  NOT NULL,
    PRIMARY KEY (tenant_id, order_id)
);
CREATE UNIQUE INDEX IF NOT EXISTS iam_provisioning_order_target_subject_version
    ON iam_provisioning_order (tenant_id, target_id, subject_id, desired_version);
CREATE INDEX IF NOT EXISTS iam_provisioning_order_state_next_run_at ON iam_provisioning_order (tenant_id, state, next_run_at);
CREATE INDEX IF NOT EXISTS iam_provisioning_order_target_id_state ON iam_provisioning_order (tenant_id, target_id, state);
CREATE INDEX IF NOT EXISTS iam_provisioning_order_subject_id ON iam_provisioning_order (tenant_id, subject_id);

-- Prozess und Zuweisung: das gelesene Attribut der Regel, das Genehmigungskennzeichen der Rolle (approvalRequired,
-- SPEC-253 Nr. 10 a)), die Kennungen eines Ereignisses der Governance im Audit (SPEC-314 Nr. 4 b)), die Felder von DRIFT_REPORTED (SPEC-123 g)), die stabile Kennung des Paars (SPEC-451 Nr. 4), die Zuweisungen (iam_role_assignment, SPEC-316; live_key ist bei einer nicht beendeten Zuweisung
-- Identitaet und Rolle, sonst ohne Wert) und die Prozessinstanzen (blf_process_instance, SPEC-446 Nr. 5, SPEC-454 Nr. 11).
ALTER TABLE obj_identity ADD COLUMN IF NOT EXISTS x_department text;
ALTER TABLE obj_identity_history ADD COLUMN IF NOT EXISTS x_department text;
ALTER TABLE obj_role ADD COLUMN IF NOT EXISTS approval_required boolean;
ALTER TABLE obj_role_history ADD COLUMN IF NOT EXISTS approval_required boolean;
ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS governance text;
ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS drift text;
ALTER TABLE iam_target_pair ADD COLUMN IF NOT EXISTS stable_id text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS locks text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS since text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS deletion_due_at text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS erasure_started_at text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS key_destruction_pending boolean;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS recorded_destroyed_keys text[];

CREATE TABLE IF NOT EXISTS iam_role_assignment (
    tenant_id                   text   NOT NULL,
    assignment_id               text   NOT NULL,
    identity_id                 text   NOT NULL,
    role_id                     text   NOT NULL,
    valid_from                  text   NOT NULL,
    state                       text   NOT NULL,
    end_reason                  text,
    origin_kind                 text   NOT NULL,
    origin_package_id           text,
    origin_definition_id        text,
    origin_rule_package_version text,
    origin_decision_id          text,
    origin_causes               text   NOT NULL,
    live_key                    text,
    version                     bigint NOT NULL,
    PRIMARY KEY (tenant_id, assignment_id)
);
CREATE UNIQUE INDEX IF NOT EXISTS iam_role_assignment_live_key ON iam_role_assignment (tenant_id, live_key);
CREATE INDEX IF NOT EXISTS iam_role_assignment_identity_id ON iam_role_assignment (tenant_id, identity_id);
CREATE INDEX IF NOT EXISTS iam_role_assignment_role_id ON iam_role_assignment (tenant_id, role_id);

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

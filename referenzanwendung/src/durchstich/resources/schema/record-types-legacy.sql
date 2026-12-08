-- Effektives Ausgangsschema der fünf Adaptermigrationstabellen auf Commit 9a4a6d41.
-- BLF-Tabellen aus dem Referenz-SQL, IAM-Tabellen aus der neutralen Ressource mit d-migrate 1.17.0.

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

ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS ids_are_json boolean;

ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS occurred_at_submillis bigint;

ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS appended_at_submicro bigint;

ALTER TABLE blf_installation_audit_event ADD COLUMN IF NOT EXISTS occurred_at_submillis bigint;

ALTER TABLE blf_installation_audit_event ADD COLUMN IF NOT EXISTS appended_at_submicro bigint;

ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS rule_package_id text;

ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS rule_package_version text;

ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS governance text;

ALTER TABLE blf_audit ADD COLUMN IF NOT EXISTS drift text;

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

CREATE TABLE "iam_account_creation" (
    "created_at" BIGINT NOT NULL,
    "marker" TEXT NOT NULL,
    "object_id" TEXT NOT NULL,
    "target_id" TEXT NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    PRIMARY KEY ("tenant_id", "target_id", "object_id")
);

CREATE TABLE "iam_provisioning_order" (
    "attempts" BIGINT NOT NULL,
    "binding_id" TEXT NOT NULL,
    "causes" TEXT NOT NULL,
    "command_id" TEXT NOT NULL,
    "correlation_id" TEXT NOT NULL,
    "created_at" BIGINT NOT NULL,
    "desired" TEXT NOT NULL,
    "desired_version" BIGINT NOT NULL,
    "external_id" TEXT,
    "last_error_code" TEXT,
    "last_reason_code" TEXT,
    "lease_until" BIGINT,
    "lease_version" BIGINT NOT NULL,
    "mapping_version" BIGINT NOT NULL,
    "next_run_at" BIGINT NOT NULL,
    "order_id" TEXT NOT NULL,
    "outcome_unknown" BOOLEAN NOT NULL,
    "read_retries" BIGINT NOT NULL,
    "state" TEXT NOT NULL,
    "subject_id" TEXT NOT NULL,
    "subject_person_ids" TEXT NOT NULL,
    "subject_type_id" TEXT NOT NULL,
    "target_id" TEXT NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    "verification" TEXT,
    "version" BIGINT NOT NULL,
    "visible_until" BIGINT,
    PRIMARY KEY ("tenant_id", "order_id")
);

CREATE INDEX "iam_provisioning_order_state_next_run_at" ON "iam_provisioning_order" ("tenant_id", "state", "next_run_at");

CREATE INDEX "iam_provisioning_order_subject_id" ON "iam_provisioning_order" ("tenant_id", "subject_id");

CREATE INDEX "iam_provisioning_order_target_id_state" ON "iam_provisioning_order" ("tenant_id", "target_id", "state");

CREATE UNIQUE INDEX "iam_provisioning_order_target_subject_version" ON "iam_provisioning_order" ("tenant_id", "target_id", "subject_id", "desired_version");

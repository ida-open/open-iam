CREATE TABLE "iam_assignment_revision" (
    "identity_id" UUID NOT NULL,
    "revision" BIGINT NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    PRIMARY KEY ("tenant_id", "identity_id")
);

CREATE TABLE "iam_closed_mark" (
    "category" TEXT NOT NULL,
    "closed_at" TIMESTAMP WITH TIME ZONE NOT NULL,
    "closed_at_submicro" BIGINT NOT NULL,
    "mark_id" TEXT NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    PRIMARY KEY ("tenant_id", "category", "mark_id")
);

CREATE TABLE "iam_mark_pending" (
    "category" TEXT NOT NULL,
    "mark_id" TEXT NOT NULL,
    "op" TEXT NOT NULL,
    "payload" TEXT,
    "payload_digest" TEXT NOT NULL,
    "recorded_at" TIMESTAMP WITH TIME ZONE NOT NULL,
    "recorded_at_submicro" BIGINT NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    PRIMARY KEY ("tenant_id", "category", "mark_id", "op", "payload_digest")
);

CREATE INDEX "iam_mark_pending_recorded_at" ON "iam_mark_pending" ("tenant_id", "recorded_at");

CREATE TABLE "iam_org_revision" (
    "revision" BIGINT NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    PRIMARY KEY ("tenant_id")
);

CREATE TABLE "iam_source" (
    "effective_version" BIGINT,
    "source_id" UUID NOT NULL,
    "state" TEXT NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    "version" BIGINT NOT NULL,
    PRIMARY KEY ("tenant_id", "source_id")
);

CREATE TABLE "iam_source_block" (
    "block_id" UUID NOT NULL,
    "created_at" TIMESTAMP WITH TIME ZONE NOT NULL,
    "identity_id" UUID NOT NULL,
    "key_id" TEXT NOT NULL,
    "kind" TEXT NOT NULL,
    "mac" TEXT NOT NULL,
    "source_id" UUID NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    PRIMARY KEY ("tenant_id", "block_id")
);

CREATE INDEX "iam_source_block_identity" ON "iam_source_block" ("tenant_id", "identity_id");

CREATE INDEX "iam_source_block_mac" ON "iam_source_block" ("tenant_id", "key_id", "mac");

CREATE TABLE "iam_source_configuration" (
    "columns" JSONB NOT NULL,
    "config_version" BIGINT NOT NULL,
    "source_id" UUID NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    PRIMARY KEY ("tenant_id", "source_id", "config_version")
);

CREATE TABLE "iam_source_holdback" (
    "beneficiary_person_ids" JSONB NOT NULL,
    "correlation_mac" TEXT,
    "created_at" TIMESTAMP WITH TIME ZONE NOT NULL,
    "holdback_id" UUID NOT NULL,
    "key_id" TEXT,
    "name" TEXT NOT NULL,
    "object_id" UUID,
    "run_id" UUID NOT NULL,
    "source_id" UUID,
    "tenant_id" VARCHAR(64) NOT NULL,
    "version" BIGINT NOT NULL,
    PRIMARY KEY ("tenant_id", "holdback_id")
);

CREATE UNIQUE INDEX "iam_source_holdback_object" ON "iam_source_holdback" ("tenant_id", "object_id", "name");

CREATE UNIQUE INDEX "iam_source_holdback_source" ON "iam_source_holdback" ("tenant_id", "source_id", "key_id", "correlation_mac", "name");

CREATE TABLE "iam_source_link" (
    "correlation_mac" TEXT NOT NULL,
    "identity_id" UUID NOT NULL,
    "key_id" TEXT NOT NULL,
    "link_id" UUID NOT NULL,
    "missing_since" TIMESTAMP WITH TIME ZONE,
    "source_id" UUID NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    "version" BIGINT NOT NULL,
    PRIMARY KEY ("tenant_id", "link_id")
);

CREATE UNIQUE INDEX "iam_source_link_identity" ON "iam_source_link" ("tenant_id", "identity_id");

CREATE INDEX "iam_source_link_mac" ON "iam_source_link" ("tenant_id", "key_id", "correlation_mac");

CREATE TABLE "iam_source_revision" (
    "revision" BIGINT NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    PRIMARY KEY ("tenant_id")
);
CREATE TABLE "iam_access_grant" (
    "end_reason" TEXT,
    "grant_id" TEXT NOT NULL,
    "identity_id" TEXT NOT NULL,
    "live_key" TEXT,
    "offer_id" TEXT NOT NULL,
    "origin_causes" TEXT NOT NULL,
    "origin_kind" TEXT NOT NULL,
    "origin_principal" TEXT,
    "origin_request_id" TEXT,
    "relation_type_id" TEXT NOT NULL,
    "setters" TEXT,
    "state" TEXT NOT NULL,
    "target_id" TEXT NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    "valid_from" TIMESTAMP WITH TIME ZONE NOT NULL,
    "valid_to" TIMESTAMP WITH TIME ZONE,
    "version" BIGINT NOT NULL,
    PRIMARY KEY ("tenant_id", "grant_id")
);

CREATE INDEX "iam_access_grant_end" ON "iam_access_grant" ("tenant_id", "state", "valid_to");

CREATE INDEX "iam_access_grant_identity_id" ON "iam_access_grant" ("tenant_id", "identity_id");

CREATE UNIQUE INDEX "iam_access_grant_live_key" ON "iam_access_grant" ("tenant_id", "live_key");

CREATE INDEX "iam_access_grant_relation_type_id" ON "iam_access_grant" ("tenant_id", "relation_type_id");

CREATE INDEX "iam_access_grant_start" ON "iam_access_grant" ("tenant_id", "state", "valid_from");

CREATE INDEX "iam_access_grant_target_id" ON "iam_access_grant" ("tenant_id", "target_id");

CREATE TABLE "iam_access_target" (
    "revision" BIGINT NOT NULL,
    "target_id" TEXT NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    PRIMARY KEY ("tenant_id", "target_id")
);

ALTER TABLE "iam_role_assignment" ADD COLUMN "valid_to" TIMESTAMP WITH TIME ZONE;

CREATE INDEX "iam_role_assignment_end" ON "iam_role_assignment" ("tenant_id", "state", "valid_to");

CREATE INDEX "iam_role_assignment_start" ON "iam_role_assignment" ("tenant_id", "state", "valid_from");
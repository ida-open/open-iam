CREATE TABLE "blf_pseudonymization_run" (
    "attempts" BIGINT NOT NULL,
    "attribute_id" TEXT NOT NULL,
    "causes" TEXT NOT NULL,
    "cursor" UUID,
    "destroyed_key_id" VARCHAR(64),
    "kind" TEXT NOT NULL,
    "lease_until" TIMESTAMP WITH TIME ZONE,
    "lease_version" BIGINT NOT NULL,
    "next_run_at" TIMESTAMP WITH TIME ZONE NOT NULL,
    "processed" BIGINT NOT NULL,
    "run_id" UUID NOT NULL,
    "seal_key_id" VARCHAR(64),
    "started_at" TIMESTAMP WITH TIME ZONE NOT NULL,
    "status" TEXT NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    "total" BIGINT,
    "type_id" TEXT NOT NULL,
    "unreadable" BIGINT,
    PRIMARY KEY ("tenant_id", "run_id")
);

CREATE INDEX "blf_pseudonymization_run_due" ON "blf_pseudonymization_run" ("tenant_id", "status", "next_run_at");
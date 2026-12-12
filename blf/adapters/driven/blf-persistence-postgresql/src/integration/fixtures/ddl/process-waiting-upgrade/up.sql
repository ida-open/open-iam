CREATE TABLE "blf_expected_event" (
    "causes" TEXT NOT NULL,
    "change" TEXT,
    "correlation_id" VARCHAR(128) NOT NULL,
    "event_id" UUID NOT NULL,
    "expires_at" TIMESTAMP WITH TIME ZONE NOT NULL,
    "occurred_at" TIMESTAMP WITH TIME ZONE NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    "type" TEXT NOT NULL,
    PRIMARY KEY ("tenant_id", "event_id")
);

CREATE INDEX "blf_expected_event_correlation" ON "blf_expected_event" ("tenant_id", "correlation_id");

CREATE INDEX "blf_expected_event_expiry" ON "blf_expected_event" ("tenant_id", "expires_at");

CREATE TABLE "blf_process_correlation" (
    "correlation_id" VARCHAR(128) NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    PRIMARY KEY ("tenant_id", "correlation_id")
);

ALTER TABLE "blf_process_instance" ADD COLUMN "awaited" JSONB;

ALTER TABLE "blf_process_instance" ADD COLUMN "execution_attempts" BIGINT;

ALTER TABLE "blf_process_instance" ADD COLUMN "execution_generation" UUID;

ALTER TABLE "blf_process_instance" ADD COLUMN "execution_pending" TEXT;

ALTER TABLE "blf_process_instance" ADD COLUMN "execution_retry_at" TIMESTAMP WITH TIME ZONE;

ALTER TABLE "blf_process_instance" ADD COLUMN "wait_until" TIMESTAMP WITH TIME ZONE;

CREATE INDEX "blf_process_instance_correlation" ON "blf_process_instance" ("tenant_id", "correlation_id", "status");

CREATE INDEX "blf_process_instance_pending" ON "blf_process_instance" ("tenant_id", "execution_pending", "execution_retry_at");
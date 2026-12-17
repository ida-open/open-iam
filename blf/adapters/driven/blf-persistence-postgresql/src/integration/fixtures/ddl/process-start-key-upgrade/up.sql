ALTER TABLE "blf_process_instance" ADD COLUMN "branch_returns" JSONB;

ALTER TABLE "blf_process_instance" ADD COLUMN "follow_up_of" JSONB;

ALTER TABLE "blf_process_instance" ADD COLUMN "path_changes" BIGINT;

ALTER TABLE "blf_process_instance" ADD COLUMN "start_key" TEXT;

ALTER TABLE "blf_process_instance" ADD COLUMN "trigger_causes" TEXT;

ALTER TABLE "blf_process_instance" ADD COLUMN "trigger_object_version" BIGINT;

CREATE UNIQUE INDEX "blf_process_instance_start" ON "blf_process_instance" ("tenant_id", "start_key");

DROP INDEX "blf_process_instance_trigger";
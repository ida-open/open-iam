ALTER TABLE "blf_process_instance" ADD COLUMN "block_waits" BIGINT;

ALTER TABLE "blf_process_instance" ADD COLUMN "original_state" JSONB;

ALTER TABLE "blf_process_instance" ADD COLUMN "own_writes" JSONB;

ALTER TABLE "blf_process_instance" ADD COLUMN "start_revision" BIGINT;
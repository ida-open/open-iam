ALTER TABLE "blf_recalculation_job" ADD COLUMN "lease_until_submicro" BIGINT;

ALTER TABLE "blf_recalculation_job" ADD COLUMN "next_run_at_submicro" BIGINT;
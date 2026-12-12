ALTER TABLE "blf_recalculation_job" ADD COLUMN "activation_cause_package_id" VARCHAR(64);

ALTER TABLE "blf_recalculation_job" ALTER COLUMN "cause_id" DROP NOT NULL;

CREATE UNIQUE INDEX "ux_blf_recalculation_activation_cause" ON "blf_recalculation_job" ("tenant_id", "object_id", "rule_package_id", "rule_package_version", "activation_cause_package_id", "cause_version");
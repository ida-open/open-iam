CREATE TABLE "iam_account_exemption" (
    "account_mac" VARCHAR(64) NOT NULL,
    "causes" TEXT NOT NULL,
    "exempted_by" JSONB,
    "exemption_id" UUID NOT NULL,
    "external_id" TEXT,
    "justification" TEXT,
    "key_id" TEXT NOT NULL,
    "match_comparison_id" VARCHAR(64),
    "match_mac" VARCHAR(64),
    "state" TEXT NOT NULL,
    "target_id" TEXT NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    "until" TIMESTAMP WITH TIME ZONE,
    "version" BIGINT NOT NULL,
    PRIMARY KEY ("tenant_id", "exemption_id")
);

CREATE INDEX "iam_account_exemption_account_mac" ON "iam_account_exemption" ("tenant_id", "target_id", "key_id", "account_mac");

CREATE INDEX "iam_account_exemption_match_mac" ON "iam_account_exemption" ("tenant_id", "target_id", "key_id", "match_mac");

CREATE INDEX "iam_account_exemption_until" ON "iam_account_exemption" ("tenant_id", "until");

ALTER TABLE "iam_account_creation" ADD COLUMN "delivered_id" TEXT;

ALTER TABLE "iam_account_creation" ALTER COLUMN "marker" DROP NOT NULL;

ALTER TABLE "iam_provisioning_order" ALTER COLUMN "desired" DROP NOT NULL;

ALTER TABLE "iam_target_pair" ADD COLUMN "activation_pending" BOOLEAN;
CREATE TABLE "blf_pseudonym_key" (
    "activated_at" TEXT,
    "compromised_from" TEXT,
    "destroyed_at" TEXT,
    "key_id" VARCHAR(64) NOT NULL,
    "purpose" TEXT NOT NULL,
    "retired_at" TEXT,
    "revoked_at" TEXT,
    "tenant_id" VARCHAR(64) NOT NULL,
    "version" BIGINT NOT NULL,
    PRIMARY KEY ("tenant_id", "key_id")
);

CREATE TABLE "blf_pseudonym_seal_state" (
    "key_id" VARCHAR(64) NOT NULL,
    "state_key" TEXT NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    "valid_from" TEXT NOT NULL,
    PRIMARY KEY ("tenant_id", "state_key")
);
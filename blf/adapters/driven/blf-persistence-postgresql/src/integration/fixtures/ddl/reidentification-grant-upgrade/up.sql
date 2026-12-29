CREATE TABLE "blf_reidentification_grant" (
    "approved_at" TIMESTAMP WITH TIME ZONE,
    "approved_by" TEXT,
    "attribute_ids" TEXT NOT NULL,
    "expires_at" TIMESTAMP WITH TIME ZONE NOT NULL,
    "grant_id" UUID NOT NULL,
    "object_id" UUID NOT NULL,
    "purpose" TEXT NOT NULL,
    "requested_at" TIMESTAMP WITH TIME ZONE NOT NULL,
    "requested_by" TEXT NOT NULL,
    "status" TEXT NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    "type_id" TEXT NOT NULL,
    "used_at" TIMESTAMP WITH TIME ZONE,
    PRIMARY KEY ("tenant_id", "grant_id")
);

CREATE INDEX "blf_reidentification_grant_expiry" ON "blf_reidentification_grant" ("tenant_id", "status", "expires_at");
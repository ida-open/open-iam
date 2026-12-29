CREATE TABLE "blf_installation_issuer_rejection" (
    "issuer" TEXT NOT NULL,
    "over_count" BIGINT NOT NULL,
    "over_from" TEXT,
    "over_to" TEXT,
    "summary_due_at" TEXT,
    "total" BIGINT NOT NULL,
    "window_end" TEXT NOT NULL,
    "window_limit" BIGINT NOT NULL,
    "window_start" TEXT NOT NULL,
    PRIMARY KEY ("issuer")
);

CREATE INDEX "blf_installation_issuer_rejection_due" ON "blf_installation_issuer_rejection" ("summary_due_at");
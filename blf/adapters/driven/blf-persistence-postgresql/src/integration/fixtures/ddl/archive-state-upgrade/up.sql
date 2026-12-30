CREATE TABLE "blf_installation_archive_state" (
    "disabled_at" TIMESTAMP WITH TIME ZONE NOT NULL,
    "justification" TEXT NOT NULL,
    "state_key" TEXT NOT NULL,
    PRIMARY KEY ("state_key")
);
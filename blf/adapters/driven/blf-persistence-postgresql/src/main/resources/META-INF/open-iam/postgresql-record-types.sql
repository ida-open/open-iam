-- Adaptermigration für den vor der nativen Typabbildung angelegten Referenzbestand.
DO $$
BEGIN
    LOCK TABLE blf_process_instance, blf_audit, blf_installation_audit_event,
        iam_provisioning_order, iam_account_creation IN ACCESS EXCLUSIVE MODE;

    IF EXISTS (SELECT 1 FROM blf_process_instance WHERE char_length(correlation_id) > 128)
        OR EXISTS (SELECT 1 FROM blf_audit WHERE char_length(correlation_id) > 128)
        OR EXISTS (SELECT 1 FROM blf_installation_audit_event WHERE char_length(correlation_id) > 128)
        OR EXISTS (SELECT 1 FROM iam_provisioning_order WHERE char_length(correlation_id) > 128) THEN
        RAISE EXCEPTION 'Korrelationskennung überschreitet 128 Zeichen' USING ERRCODE = '22001';
    END IF;
    IF EXISTS (SELECT 1 FROM blf_process_instance WHERE char_length(tenant_id) > 64) THEN
        RAISE EXCEPTION 'Prozessmandant überschreitet 64 Zeichen' USING ERRCODE = '22001';
    END IF;
    IF EXISTS (SELECT 1 FROM blf_process_instance
               WHERE trigger_occurred_at !~ '(Z|[+-][0-9]{2}:[0-9]{2})$') THEN
        RAISE EXCEPTION 'Auslösezeitpunkt erfordert eine UTC-Abweichung' USING ERRCODE = '22007';
    END IF;

    -- Tag und Rest bleiben einzeln exakt. Die Zeitrechnung verwendet eine UTC-Kalenderzeit.
    ALTER TABLE blf_process_instance
        ALTER COLUMN tenant_id TYPE varchar(64),
        ALTER COLUMN instance_id TYPE uuid USING instance_id::uuid,
        ALTER COLUMN trigger_event_id TYPE uuid USING trigger_event_id::uuid,
        ALTER COLUMN subject_id TYPE uuid USING subject_id::uuid,
        ALTER COLUMN trigger_occurred_at TYPE timestamptz USING trigger_occurred_at::timestamptz,
        ALTER COLUMN results TYPE jsonb USING results::jsonb,
        ALTER COLUMN correlation_id TYPE varchar(128),
        ALTER COLUMN next_run_at TYPE timestamptz USING
            ((TIMESTAMP '1970-01-01' + (next_run_at / 86400000)::integer * INTERVAL '1 day'
                + (next_run_at % 86400000) * INTERVAL '1 millisecond') AT TIME ZONE 'UTC'),
        ALTER COLUMN lease_until TYPE timestamptz USING
            ((TIMESTAMP '1970-01-01' + (lease_until / 86400000)::integer * INTERVAL '1 day'
                + (lease_until % 86400000) * INTERVAL '1 millisecond') AT TIME ZONE 'UTC');

    ALTER TABLE iam_provisioning_order
        ALTER COLUMN correlation_id TYPE varchar(128),
        ALTER COLUMN desired TYPE jsonb USING desired::jsonb,
        ALTER COLUMN subject_person_ids TYPE jsonb USING subject_person_ids::jsonb,
        ALTER COLUMN verification TYPE jsonb USING verification::jsonb,
        ALTER COLUMN created_at TYPE timestamptz USING
            ((TIMESTAMP '1970-01-01' + (created_at / 86400000)::integer * INTERVAL '1 day'
                + (created_at % 86400000) * INTERVAL '1 millisecond') AT TIME ZONE 'UTC'),
        ALTER COLUMN next_run_at TYPE timestamptz USING
            ((TIMESTAMP '1970-01-01' + (next_run_at / 86400000)::integer * INTERVAL '1 day'
                + (next_run_at % 86400000) * INTERVAL '1 millisecond') AT TIME ZONE 'UTC'),
        ALTER COLUMN lease_until TYPE timestamptz USING
            ((TIMESTAMP '1970-01-01' + (lease_until / 86400000)::integer * INTERVAL '1 day'
                + (lease_until % 86400000) * INTERVAL '1 millisecond') AT TIME ZONE 'UTC'),
        ALTER COLUMN visible_until TYPE timestamptz USING
            ((TIMESTAMP '1970-01-01' + (visible_until / 86400000)::integer * INTERVAL '1 day'
                + (visible_until % 86400000) * INTERVAL '1 millisecond') AT TIME ZONE 'UTC');

    ALTER TABLE iam_account_creation
        ALTER COLUMN created_at TYPE timestamptz USING
            ((TIMESTAMP '1970-01-01' + (created_at / 86400000)::integer * INTERVAL '1 day'
                + (created_at % 86400000) * INTERVAL '1 millisecond') AT TIME ZONE 'UTC');

    ALTER TABLE blf_audit ALTER COLUMN correlation_id TYPE varchar(128);
    ALTER TABLE blf_installation_audit_event ALTER COLUMN correlation_id TYPE varchar(128);
END
$$;

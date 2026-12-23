BEGIN;
SET LOCAL search_path = pg_catalog, pg_temp;

DO $check_roles$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_catalog.pg_roles
        WHERE rolname = '{{owner_role}}' AND NOT rolcanlogin AND NOT rolsuper
    ) THEN
        RAISE EXCEPTION 'Tresor-Eigentümer muss eine NOLOGIN-Rolle ohne Superuser-Rechte sein';
    END IF;
    IF pg_catalog.pg_has_role('{{runtime_role}}', '{{owner_role}}', 'MEMBER') THEN
        RAISE EXCEPTION 'Anwendungsrolle gehört zur Tresorrolle';
    END IF;
END;
$check_roles$;

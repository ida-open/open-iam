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

CREATE SCHEMA blf_vault AUTHORIZATION "{{owner_role}}";
ALTER TABLE "{{table_schema}}".blf_vault_entry SET SCHEMA blf_vault;
ALTER TABLE "{{table_schema}}".blf_vault_lookup SET SCHEMA blf_vault;
ALTER TABLE blf_vault.blf_vault_entry OWNER TO "{{owner_role}}";
ALTER TABLE blf_vault.blf_vault_lookup OWNER TO "{{owner_role}}";

SET LOCAL ROLE "{{owner_role}}";
REVOKE ALL ON SCHEMA blf_vault FROM PUBLIC, "{{runtime_role}}";
REVOKE ALL ON ALL TABLES IN SCHEMA blf_vault FROM PUBLIC, "{{runtime_role}}";

CREATE FUNCTION blf_vault.get_entry(p_tenant text, p_type text, p_attribute text, p_token text)
RETURNS TABLE(token text, seal_key_id text, sealed text, ref_count bigint, key_id text, mac text)
LANGUAGE sql STABLE SECURITY DEFINER
SET search_path = pg_catalog, pg_temp
AS $function$
    SELECT e.token, e.seal_key_id::text, e.sealed, e.ref_count, l.key_id::text, l.mac
    FROM blf_vault.blf_vault_entry AS e
    LEFT JOIN blf_vault.blf_vault_lookup AS l USING (tenant_id, type_id, attribute_id, token)
    WHERE e.tenant_id = p_tenant AND e.type_id = p_type AND e.attribute_id = p_attribute AND e.token = p_token
    ORDER BY l.key_id COLLATE "C", l.mac COLLATE "C"
$function$;

-- Die Lesung nach der Sperre ist eine eigene Anweisung: Unter READ COMMITTED sieht sie auch die Suchschluessel, die
-- der vorige Halter festgeschrieben hat. Ohne gesperrte Zeile gibt es kein Ergebnis.
CREATE FUNCTION blf_vault.get_entry_for_update(p_tenant text, p_type text, p_attribute text, p_token text)
RETURNS TABLE(token text, seal_key_id text, sealed text, ref_count bigint, key_id text, mac text)
LANGUAGE plpgsql VOLATILE SECURITY DEFINER
SET search_path = pg_catalog, pg_temp
AS $function$
BEGIN
    PERFORM 1 FROM blf_vault.blf_vault_entry AS e
    WHERE e.tenant_id = p_tenant AND e.type_id = p_type AND e.attribute_id = p_attribute AND e.token = p_token
    FOR UPDATE;
    IF NOT FOUND THEN
        RETURN;
    END IF;
    RETURN QUERY
        SELECT bound.*
        FROM blf_vault.get_entry(p_tenant, p_type, p_attribute, p_token) AS bound
        ORDER BY bound.key_id COLLATE "C", bound.mac COLLATE "C";
END;
$function$;

CREATE FUNCTION blf_vault.find_entry(p_tenant text, p_type text, p_attribute text, p_key_id text, p_mac text)
RETURNS TABLE(token text, seal_key_id text, sealed text, ref_count bigint, key_id text, mac text)
LANGUAGE sql STABLE SECURITY DEFINER
SET search_path = pg_catalog, pg_temp
AS $function$
    SELECT found.*
    FROM blf_vault.blf_vault_lookup AS search
    CROSS JOIN LATERAL blf_vault.get_entry(p_tenant, p_type, p_attribute, search.token) AS found
    WHERE search.tenant_id = p_tenant AND search.type_id = p_type AND search.attribute_id = p_attribute
      AND search.key_id = p_key_id AND search.mac = p_mac
    ORDER BY found.key_id COLLATE "C", found.mac COLLATE "C"
$function$;

CREATE FUNCTION blf_vault.insert_entry(
    p_tenant text, p_type text, p_attribute text, p_token text, p_seal_key_id text, p_sealed text,
    p_ref_count bigint, p_key_ids text[], p_macs text[]
)
RETURNS boolean
LANGUAGE plpgsql SECURITY DEFINER
SET search_path = pg_catalog, pg_temp
AS $function$
DECLARE
    added bigint;
BEGIN
    IF p_ref_count IS NULL OR p_ref_count < 1 THEN
        RAISE EXCEPTION USING ERRCODE = '22023', MESSAGE = 'refCount muss positiv sein';
    END IF;
    INSERT INTO blf_vault.blf_vault_entry (tenant_id, type_id, attribute_id, token, seal_key_id, sealed, ref_count)
    VALUES (p_tenant, p_type, p_attribute, p_token, p_seal_key_id, p_sealed, p_ref_count)
    ON CONFLICT (tenant_id, type_id, attribute_id, token) DO NOTHING;
    IF NOT FOUND THEN
        RETURN false;
    END IF;
    IF p_key_ids IS NULL OR p_macs IS NULL OR pg_catalog.cardinality(p_key_ids) <> pg_catalog.cardinality(p_macs) THEN
        RAISE EXCEPTION USING ERRCODE = '22023', MESSAGE = 'Ungültige Suchschlüssel';
    END IF;
    INSERT INTO blf_vault.blf_vault_lookup (tenant_id, type_id, attribute_id, token, key_id, mac)
    SELECT p_tenant, p_type, p_attribute, p_token, pairs.key_id, pairs.mac
    FROM ROWS FROM (pg_catalog.unnest(p_key_ids), pg_catalog.unnest(p_macs)) AS pairs(key_id, mac)
    ON CONFLICT (tenant_id, type_id, attribute_id, key_id, mac) DO NOTHING;
    GET DIAGNOSTICS added = ROW_COUNT;
    IF added <> pg_catalog.cardinality(p_key_ids) THEN
        RAISE SQLSTATE 'VLT01';
    END IF;
    RETURN true;
EXCEPTION
    WHEN SQLSTATE 'VLT01' THEN RETURN false;
END;
$function$;

CREATE FUNCTION blf_vault.add_ref(p_tenant text, p_type text, p_attribute text, p_token text)
RETURNS boolean
LANGUAGE plpgsql SECURITY DEFINER
SET search_path = pg_catalog, pg_temp
AS $function$
BEGIN
    UPDATE blf_vault.blf_vault_entry SET ref_count = ref_count + 1
    WHERE tenant_id = p_tenant AND type_id = p_type AND attribute_id = p_attribute AND token = p_token
      AND ref_count < 9223372036854775807;
    RETURN FOUND;
END;
$function$;

CREATE FUNCTION blf_vault.release_ref(p_tenant text, p_type text, p_attribute text, p_token text)
RETURNS void
LANGUAGE plpgsql SECURITY DEFINER
SET search_path = pg_catalog, pg_temp
AS $function$
DECLARE
    refs bigint;
BEGIN
    SELECT ref_count INTO refs FROM blf_vault.blf_vault_entry
    WHERE tenant_id = p_tenant AND type_id = p_type AND attribute_id = p_attribute AND token = p_token
    FOR UPDATE;
    IF NOT FOUND THEN
        RETURN;
    END IF;
    IF refs > 1 THEN
        UPDATE blf_vault.blf_vault_entry SET ref_count = refs - 1
        WHERE tenant_id = p_tenant AND type_id = p_type AND attribute_id = p_attribute AND token = p_token;
        RETURN;
    END IF;
    DELETE FROM blf_vault.blf_vault_lookup
    WHERE tenant_id = p_tenant AND type_id = p_type AND attribute_id = p_attribute AND token = p_token;
    DELETE FROM blf_vault.blf_vault_entry
    WHERE tenant_id = p_tenant AND type_id = p_type AND attribute_id = p_attribute AND token = p_token;
END;
$function$;

CREATE FUNCTION blf_vault.reseal_entry(
    p_tenant text, p_type text, p_attribute text, p_token text, p_seal_key_id text, p_sealed text,
    p_key_ids text[], p_macs text[]
)
RETURNS boolean
LANGUAGE plpgsql SECURITY DEFINER
SET search_path = pg_catalog, pg_temp
AS $function$
DECLARE
    added bigint;
BEGIN
    UPDATE blf_vault.blf_vault_entry SET seal_key_id = p_seal_key_id, sealed = p_sealed
    WHERE tenant_id = p_tenant AND type_id = p_type AND attribute_id = p_attribute AND token = p_token;
    IF NOT FOUND THEN
        RETURN NULL;
    END IF;
    DELETE FROM blf_vault.blf_vault_lookup
    WHERE tenant_id = p_tenant AND type_id = p_type AND attribute_id = p_attribute AND token = p_token;
    IF p_key_ids IS NULL OR p_macs IS NULL OR pg_catalog.cardinality(p_key_ids) <> pg_catalog.cardinality(p_macs) THEN
        RAISE EXCEPTION USING ERRCODE = '22023', MESSAGE = 'Ungültige Suchschlüssel';
    END IF;
    INSERT INTO blf_vault.blf_vault_lookup (tenant_id, type_id, attribute_id, token, key_id, mac)
    SELECT p_tenant, p_type, p_attribute, p_token, pairs.key_id, pairs.mac
    FROM ROWS FROM (pg_catalog.unnest(p_key_ids), pg_catalog.unnest(p_macs)) AS pairs(key_id, mac)
    ON CONFLICT (tenant_id, type_id, attribute_id, key_id, mac) DO NOTHING;
    GET DIAGNOSTICS added = ROW_COUNT;
    IF added <> pg_catalog.cardinality(p_key_ids) THEN
        RAISE SQLSTATE 'VLT01';
    END IF;
    RETURN true;
EXCEPTION
    WHEN SQLSTATE 'VLT01' THEN RETURN false;
END;
$function$;

CREATE FUNCTION blf_vault.erase_tenant(p_tenant text, p_limit integer)
RETURNS integer
LANGUAGE plpgsql SECURITY DEFINER
SET search_path = pg_catalog, pg_temp
AS $function$
DECLARE
    candidate record;
    removed integer := 0;
BEGIN
    IF p_limit IS NULL OR p_limit < 1 THEN
        RAISE EXCEPTION USING ERRCODE = '22023', MESSAGE = 'limit muss positiv sein';
    END IF;
    FOR candidate IN
        SELECT type_id, attribute_id, token FROM blf_vault.blf_vault_entry
        WHERE tenant_id = p_tenant
        ORDER BY type_id, attribute_id, token
        LIMIT p_limit
        FOR UPDATE
    LOOP
        DELETE FROM blf_vault.blf_vault_lookup
        WHERE tenant_id = p_tenant AND type_id = candidate.type_id AND attribute_id = candidate.attribute_id
          AND token = candidate.token;
        DELETE FROM blf_vault.blf_vault_entry
        WHERE tenant_id = p_tenant AND type_id = candidate.type_id AND attribute_id = candidate.attribute_id
          AND token = candidate.token;
        removed := removed + 1;
    END LOOP;
    RETURN removed;
END;
$function$;

REVOKE ALL ON ALL FUNCTIONS IN SCHEMA blf_vault FROM PUBLIC, "{{runtime_role}}";
GRANT USAGE ON SCHEMA blf_vault TO "{{runtime_role}}";
GRANT EXECUTE ON FUNCTION blf_vault.get_entry(text, text, text, text) TO "{{runtime_role}}";
GRANT EXECUTE ON FUNCTION blf_vault.get_entry_for_update(text, text, text, text) TO "{{runtime_role}}";
GRANT EXECUTE ON FUNCTION blf_vault.find_entry(text, text, text, text, text) TO "{{runtime_role}}";
GRANT EXECUTE ON FUNCTION blf_vault.insert_entry(text, text, text, text, text, text, bigint, text[], text[])
    TO "{{runtime_role}}";
GRANT EXECUTE ON FUNCTION blf_vault.add_ref(text, text, text, text) TO "{{runtime_role}}";
GRANT EXECUTE ON FUNCTION blf_vault.release_ref(text, text, text, text) TO "{{runtime_role}}";
GRANT EXECUTE ON FUNCTION blf_vault.reseal_entry(text, text, text, text, text, text, text[], text[])
    TO "{{runtime_role}}";
GRANT EXECUTE ON FUNCTION blf_vault.erase_tenant(text, integer) TO "{{runtime_role}}";

DO $check_access$
BEGIN
    IF pg_catalog.has_any_column_privilege(
        '{{runtime_role}}', 'blf_vault.blf_vault_entry', 'SELECT, INSERT, UPDATE, REFERENCES'
    ) OR pg_catalog.has_table_privilege(
        '{{runtime_role}}', 'blf_vault.blf_vault_entry', 'DELETE, TRUNCATE, TRIGGER, MAINTAIN'
    ) OR pg_catalog.has_any_column_privilege(
        '{{runtime_role}}', 'blf_vault.blf_vault_lookup', 'SELECT, INSERT, UPDATE, REFERENCES'
    ) OR pg_catalog.has_table_privilege(
        '{{runtime_role}}', 'blf_vault.blf_vault_lookup', 'DELETE, TRUNCATE, TRIGGER, MAINTAIN'
    ) OR pg_catalog.has_schema_privilege('{{runtime_role}}', 'blf_vault', 'CREATE') THEN
        RAISE EXCEPTION 'Anwendungsrolle hat direkte Tresorrechte';
    END IF;
END;
$check_access$;
COMMIT;

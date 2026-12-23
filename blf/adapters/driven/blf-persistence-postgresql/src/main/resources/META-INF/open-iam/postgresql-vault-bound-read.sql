-- Die Lesung nach der Sperre ist eine eigene Anweisung: Unter READ COMMITTED sieht sie auch die Suchschluessel, die
-- der vorige Halter festgeschrieben hat. Ohne gesperrte Zeile gibt es kein Ergebnis.
CREATE OR REPLACE FUNCTION blf_vault.get_entry_for_update(p_tenant text, p_type text, p_attribute text, p_token text)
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

REVOKE ALL ON FUNCTION blf_vault.get_entry_for_update(text, text, text, text) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION blf_vault.get_entry_for_update(text, text, text, text) TO "{{runtime_role}}";

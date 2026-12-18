-- Adapternachschritt ohne Schemaänderung: bindet Folgeinstanzen an ihren Folgeschlüssel
-- `["followUp",parentInstanceId,triggerEventId]` in der kanonischen JSON-Textform des Kerns; `to_json` maskiert
-- dieselben Zeichen in derselben Schreibweise, beide Kennungen stehen in Kleinschreibung.
-- Kandidat ist jede Zeile mit `follow_up_of.instanceId`, in jedem Status, deren `start_key` nicht ihr Folgeschlüssel
-- ist und deren Folgeschlüssel im Mandanten keine Zeile trägt; eine Zeile ohne diese Kennung behält ihren Schlüssel.
-- Unter den Kandidaten eines Mandanten mit demselben Folgeschlüssel erhält ihn die mit der kleinsten `instance_id`
-- (Vergleich von `uuid`, Byte für Byte); die übrigen behalten Schlüssel, Kennung und Status. Ein zweiter Lauf findet
-- keinen Kandidaten mehr.
-- Lauf bei angehaltener Anwendung in einer Transaktion, nach `postgresql-process-start-key.sql`, wenn beide laufen.
LOCK TABLE blf_process_instance IN ACCESS EXCLUSIVE MODE;
UPDATE blf_process_instance AS target
    SET start_key = chosen.follow_up_key
    FROM (
        SELECT DISTINCT ON (candidate.tenant_id, candidate.follow_up_key)
               candidate.tenant_id, candidate.instance_id, candidate.follow_up_key
        FROM (
            SELECT tenant_id, instance_id, start_key,
                   '["followUp",' || to_json(lower(follow_up_of ->> 'instanceId'))::text || ','
                       || to_json(trigger_event_id::text)::text || ']' AS follow_up_key
            FROM blf_process_instance
            WHERE follow_up_of ->> 'instanceId' IS NOT NULL
        ) AS candidate
        WHERE candidate.start_key IS DISTINCT FROM candidate.follow_up_key
          AND NOT EXISTS (
              SELECT 1 FROM blf_process_instance AS holder
              WHERE holder.tenant_id = candidate.tenant_id AND holder.start_key = candidate.follow_up_key
          )
        ORDER BY candidate.tenant_id, candidate.follow_up_key, candidate.instance_id
    ) AS chosen
    WHERE target.tenant_id = chosen.tenant_id AND target.instance_id = chosen.instance_id;

-- Adapternachschritt nach dem neutralen Hinweg auf das Prozessschema mit `start_key`, in derselben Transaktion.
-- Jede Bestandsinstanz ohne Schlüssel erhält ihren gewöhnlichen Schlüssel `["ordinary",definitionId,triggerEventId]`
-- in der kanonischen JSON-Textform des Kerns; `to_json` maskiert dieselben Zeichen in derselben Schreibweise.
-- Ereignisversion und Urheber der Ereignisgrundlage bleiben ohne Wert.
LOCK TABLE blf_process_instance IN ACCESS EXCLUSIVE MODE;
UPDATE blf_process_instance
    SET start_key = '["ordinary",' || to_json(definition_id)::text || ',' || to_json(trigger_event_id::text)::text || ']'
    WHERE start_key IS NULL;

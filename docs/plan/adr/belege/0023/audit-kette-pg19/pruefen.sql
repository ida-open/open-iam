-- Kette pruefen: Luecken, Vorgaenger-Hash, eigener Hash, Kettenkopf, eine Outbox-Zeile je Ereignis.
WITH m AS (SELECT '00000000-0000-0000-0000-000000000001'::uuid AS id),
k AS (
  SELECT sequence, inhalt, previous_hash, event_hash,
         lag(event_hash) OVER w AS vorgaenger, lag(sequence) OVER w AS vorige
  FROM audit_event, m WHERE tenant_id = m.id WINDOW w AS (ORDER BY sequence))
SELECT count(*) AS ereignisse,
  count(*) FILTER (WHERE sequence <> coalesce(vorige, 0) + 1) AS luecken,
  count(*) FILTER (WHERE previous_hash <> coalesce(vorgaenger,
    (SELECT sha256(convert_to(id::text, 'UTF8')) FROM m))) AS vorgaenger_falsch,
  count(*) FILTER (WHERE event_hash <> sha256(convert_to(inhalt::text, 'UTF8') || previous_hash)) AS hash_falsch,
  (SELECT count(*) FROM kettenkopf h JOIN audit_event e
     ON e.tenant_id = h.tenant_id AND e.sequence = h.sequence AND e.event_hash = h.hash) AS kopf_passt,
  (SELECT count(*) FROM outbox) AS outbox
FROM k;

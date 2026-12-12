**Vorgang:** slice-406
**Fund:** `PostgresRecordStore.find` ohne Index schrieb auf einer Tabelle mit Primärschlüssel allein aus `tenant_id`
  `ORDER BY` ohne Ausdruck, einen SQL-Fehler; die Tabellen von `open-iam-identity` lagen im Durchstich, aber kein
  Aufrufer und kein Vertragsfall fragte sie über `find` ab. Gefunden hat es das Lesen des Adapters gegen die neue
  Probetabelle in `PERS-CT-10`; der Integrationslauf war vor der Korrektur rot.
**Quelle:** Plan slice-406 §3 (Nachzug des Implementers vor dem Code);
  [Verifikation](../../../../../../reviews/2026-12-12-slice-406-verifikation.md) §Die Klasse „Sichernde Stelle ohne
  Fall“.

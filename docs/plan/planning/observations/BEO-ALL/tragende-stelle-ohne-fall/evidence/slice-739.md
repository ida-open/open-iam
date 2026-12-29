**Vorgang:** slice-739
**Fund:** Die Suche mit der gespeicherten Form prüfte die Entfernung der Zeilen. Erst die Suche mit einem
  bekannten Klartext vor der Bereinigung erkennt einen fehlenden Filter auf `destroyedAt` an zwei Treffern
  statt einem. Beim Port blieben die Audit-Ausgänge und das Rücksetzen der Versuche ungeprüft.
**Quelle:** [Review](../../../../../../reviews/2026-12-29-slice-739.md) F-3 und
  [Nachverifikation](../../../../../../reviews/2026-12-29-slice-739-nachverifikation.md) V-2 und V-3.

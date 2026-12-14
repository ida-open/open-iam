**Vorgang:** slice-346
**Fund:** Die Test-Fixture speicherte gleiche Objektkennungen in mehreren Mandanten und erzeugte Aktivierungsaufträge
  für unveränderte Regelsätze. Die Ereignis-Fixture verwendete eine Ereigniskennung für verschiedene Änderungen.
  Die Nachschau fand eine leere Snapshot-Version in gespeicherten Person- und Team-Zeilen. Die Fälle verwenden
  eigene Objekt- und Ereigniskennungen, fachlich verschiedene Stände und kanonisch abgeleitete Snapshot-Versionen.
**Quelle:** [Review](../../../../../../reviews/2026-12-14-slice-346-review.md) F-1, F-2 und F-5,
  [Nachschau](../../../../../../reviews/2026-12-14-slice-346-review-nachschau.md) N-1,
  [Verifikation](../../../../../../reviews/2026-12-14-slice-346-verifikation.md) „Nachschau“.

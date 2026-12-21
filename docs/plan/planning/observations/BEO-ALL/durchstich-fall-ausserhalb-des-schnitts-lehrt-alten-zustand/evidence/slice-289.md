**Vorgang:** slice-289
**Fund:** Die ältere Legacy-Schemaauswahl, die bisherigen Rights-Sperrorakel und zwei vorhandene
Ereigniszeit-Fixtures setzten nach dem neuen Wirkbeginnvertrag noch ihren alten Bestand voraus.
Der erste reguläre PostgreSQL-Durchstich auf `0f32d1c28` meldete 41 Fehler, der zweite auf
`60ad75c31` einen Fehler. Die Korrekturen der gebundenen Ressource, der vollständigen
Sperrfolgen und der Ereigniszeiten wurden im laufenden Slice unabhängig geprüft. Der erneute
reguläre Durchstich auf `92cad4a2c` bestand alle 202 Fälle.
**Quelle:**
[Slice-Plan](../../../../in-progress/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md) §7;
[unabhängiger Korrekturreview](../../../../../../reviews/2026-12-21-slice-289-e2e-korrektur-review.md).

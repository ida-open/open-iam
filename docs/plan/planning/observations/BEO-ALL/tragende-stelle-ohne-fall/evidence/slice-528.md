**Vorgang:** slice-528
**Fund:** Kein Fall prüfte ein Befehlsfeld außerhalb von `properties` mit einem unbestimmten, pseudonymisierten oder
  Listenwert; die Auswertung reichte jeden Wert weiter, und `AssignmentGate` endete mit `ClassCastException` statt
  `EVALUATION_ERROR` (Review F-1). Geschlossen in `866bd7422` mit Fall für gespeichertes Objekt und Kandidat; M15
  bis M19 rot.
**Quelle:** [Review](../../../../../../reviews/2026-12-19-slice-528-review.md) F-1 und Nachschau.

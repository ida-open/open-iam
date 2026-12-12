**Vorgang:** slice-398
**Fund:** Die KDoc von `PostgresRecordStore` sagte, Schreibzugriffe sperrten den vollständigen Schlüssel;
  `eraseTenant` wurde ein wirkender Schreibzugriff ohne Schlüsselsperren (F-1, MEDIUM). Behoben: Die KDoc nennt die
  sperrenden Operationen einzeln und legt die Sperren des Löschlaufs beim Aufrufer fest.
**Quelle:** [Review](../../../../../../reviews/2026-12-12-slice-398-review.md) F-1.

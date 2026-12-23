**Vorgang:** slice-317
**Fund:** Bei einem Datenbankfehler warf das Double des Tresors `TransactionFailed`, der PostgreSQL-Tresor nicht. Der
  Unit-Fall O16 blieb grün, während der Objektport `PSEUDONYMIZATION_UNAVAILABLE` meldete und nicht wiederholte (F-1,
  HIGH). Behoben; am echten Tresor hält es ein Integrationsfall je Funktion.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-23-slice-317-review.md) F-1.

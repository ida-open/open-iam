**Vorgang:** slice-349
**Fund:** Die erste Lesenaht verengte den gespeicherten Versuchszähler ohne JDBC-Bereichsprüfung. Die Naht für
  Int-Spalten verwendet JDBC-`getInt`. Der native Fall beobachtet den Bereichsfehler mit SQLSTATE `22003` und
  `TransactionFailed.Kind.UNAVAILABLE` am öffentlichen Speicherport.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-16-slice-349-abschluss-review.md) F-3.

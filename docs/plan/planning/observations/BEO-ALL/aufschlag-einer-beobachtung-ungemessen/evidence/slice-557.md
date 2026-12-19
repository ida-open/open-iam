**Vorgang:** slice-557
**Fund:** `JdbcTransaction` beobachtet jedes Objekt aus `java.sql` über einen Proxy; jeder Aufruf, darunter jedes
  `next` und jeder Spaltenzugriff, läuft über Reflexion. Nicht gemessen (Code-Review F-8); `make skalierungsmessung`
  gegen den Stand vor dem Slice zeigt den Aufschlag. Weiter offen.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-19-slice-557-review-code.md) F-8.

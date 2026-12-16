**Vorgang:** slice-468
**Fund:** F-2. Der frühe Vergleich von `SubscriptionRequest` hielt die Reihenfolge der Typenliste fest.
  `SPEC-429` Nr. 5 d) nennt die Typen je Rolle. Der korrigierte Fall vergleicht Mengen je Abonnementname und
  die Anzahl der Abonnements. Er prüft beide Dauerhaftigkeitswerte für jede Rollenvariante, damit ihr Wert
  unabhängig von der Rollenbindung beobachtbar ist.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-16-slice-468-abschluss-review.md) F-2 und Nachschau
  auf `7a94687d6`.

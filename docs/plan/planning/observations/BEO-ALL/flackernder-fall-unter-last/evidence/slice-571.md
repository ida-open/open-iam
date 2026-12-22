**Vorgang:** slice-571
**Fund:** Drei Fälle in `ReadableEqualityFormsTest` stellten die Uhr und ließen `keys` in echter Zeit laufen; als
  Restfrist blieben 1 ms (zweimal) und 5 ms. Unter Last endete ein Fall mit `POLICY_UNAVAILABLE` statt mit dem Ergebnis.
  Mit einer Antwort nach 20 ms sind genau diese drei rot, mit tausendfachen Budgets und Schritten grün. Der Fund bestand
  schon auf `main`.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-22-slice-571-code-review.md) F-1.

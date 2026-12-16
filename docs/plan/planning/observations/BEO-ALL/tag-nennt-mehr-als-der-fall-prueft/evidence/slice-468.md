**Vorgang:** slice-468
**Fund:** F-1. Der frühe Brokerfall beobachtete die Anfrage erst nach `verifyCalculationBroker()`.
  Der Fall wäre bei verzögertem Erstaufruf grün geblieben. `SPEC-429` Nr. 9 verlangt die Prüfung beim Bau.
  Der korrigierte Fall liest die einzige Anfrage unmittelbar nach dem Konstruktoraufruf.
  Danach prüft er `VERIFIED` und weiterhin dieselbe einzige Anfrage.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-16-slice-468-abschluss-review.md) F-1 und Nachschau
  auf `7a94687d6`.

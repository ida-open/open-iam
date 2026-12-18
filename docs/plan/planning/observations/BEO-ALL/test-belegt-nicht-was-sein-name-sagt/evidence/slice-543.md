**Vorgang:** slice-543
**Fund:** Der Zweig „geloeschte Quellversion“ des Durchstichs „Herkunft“ löschte die Identität vor dem Regelschritt;
  die Instanz endete schon in `EVALUATE_RULE` und erreichte Befehl und Standwahl nie. Die Erwartung galt auch, wenn die
  Standwahl eine gelöschte Ereignisversion falsch behandelte (V-5, MEDIUM). Behoben: der Fall steht vor dem Löschen
  auf `assign`.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-18-slice-543-verifikation.md) V-5.

**Vorgang:** slice-379
**Fund:** Mit dem Zugang `PortableRecalculationBlocks` im Double liefen die Zweige ohne ihn in
  `RecalculationScheduler.removeDeletedObjectData` und `InitialCalculationProof.hasBlock` in keinem Fall von
  `make test`; die Mutation des Zweigs war am Kopf grün, an der Basis rot (Review F-3, MEDIUM). Behoben durch ein
  zweites Double ohne den Zugang (`TypedOnlyRecalculationStore`), das den Vertragslauf besteht, und je einen Fall;
  beide Mutationen sind rot.
**Quelle:** [Review](../../../../../../reviews/2026-12-13-slice-379-review.md) F-3.

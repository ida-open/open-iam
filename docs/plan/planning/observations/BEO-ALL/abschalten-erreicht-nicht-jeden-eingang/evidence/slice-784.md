**Vorgang:** slice-784
**Fund:** `Basiskomposition.close` wartete bis zu 30 Sekunden auf die Prozess-Worker und schloss den Brokereingang erst
  danach; so lange nahm er Nachrichten an. Behoben: Brokereingang und Archivtransport nehmen ab dem Aufruf nichts an.
**Quelle:** [Review](../../../../../../reviews/2026-12-25-slice-784-review.md) F-1.

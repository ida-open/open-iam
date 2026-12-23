**Vorgang:** slice-639
**Fund:** „Rot, wenn die zweite neu liest“
  ([ADR-0164](../../../../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)) nennt auch
  `make integration-test`. Dort bleibt der Lauf grün, weil die Engine nicht im Klassenpfad einer Integrationseinheit
  liegt ([ADR-0102](../../../../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 b)). Rot werden `make test` und
  `make e2e-embedded`.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-23-slice-639-review.md) F-3.

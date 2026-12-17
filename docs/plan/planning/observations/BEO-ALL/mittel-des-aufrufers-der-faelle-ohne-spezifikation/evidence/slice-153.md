**Vorgang:** slice-153
**Fund:** Die Mittel des Aufrufers der Fälle von `ProcessExecution` (`ProcessEngineFixture.restart` für
  `PRC-CT-04`, `setReachable` für `PRC-CT-06`) stehen weiter allein im Testkit, nicht in `SPEC-454` Nr. 12. Der
  Träger aus der Closure von slice-139 (slice-153 §6) hat sie nicht festgelegt, weil der Slice keinen `PRC-CT`-Fall
  baut. Neuer Träger: slice-446 Nr. 10.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-17-slice-153-verifikation.md)
  §„Träger von ‚Benannt statt gebaut‘ und §6“.

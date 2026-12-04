**Vorgang:** slice-167
**Fund:** `PSEUDO-E2E-006.16` verlangte bei Ausfall von Tresor oder Provider für ein benutztes oder nicht freigegebenes
  Grant und einen anderen Principal nie `PSEUDONYMIZATION_UNAVAILABLE`, obwohl `SPEC-239` Nr. 4 b) die Stelle des
  Ausfalls nach dem Zustand nicht festlegt; eine Umsetzung mit Ausfall vor dem Zustand fiel durch. Behoben: das Orakel
  nimmt beide Codes hin, die Lesart steht als `G-167-4` im Plan (Träger `slice-216`).
**Quelle:** [Review](../../../../../../reviews/2026-12-04-slice-167-review.md) F-1;
  [Verifikation](../../../../../../reviews/2026-12-04-slice-167-verifikation.md) Abgleich F-1 (Gegenprobe G2 grün).

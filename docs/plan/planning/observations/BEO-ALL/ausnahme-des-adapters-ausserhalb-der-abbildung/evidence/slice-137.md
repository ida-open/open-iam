**Vorgang:** slice-137
**Fund:** `policyData.view(...)` lief außerhalb des `try`, das die Ausnahme der Policy als `POLICY_UNAVAILABLE` fasst
(behoben: `BlfException`, `SecurityTest`, Mutant rot). Offen: `endsUnavailable` im Double von `PolicyDefect` lässt jede
`RuntimeException` als „nicht auswertbar“ gelten; Träger `slice-163`.
**Quelle:** [Review](../../../../../../reviews/2026-12-03-slice-137-review.md) F-7, F-13;
[Verifikation](../../../../../../reviews/2026-12-03-slice-137-verifikation.md) F-7, V-4.

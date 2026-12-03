**Vorgang:** slice-137
**Fund:** Die neuen Arme für `UndeterminedValue` und `PseudonymizedValue` in `PostgresStores.bind` und
`ProvisioningOrder` wiesen den Wert ab, ohne dass ein Test sie rief; ein Arm, der den Wert still durchreichte, blieb
grün. Behoben mit `BindTest` und `TargetObjectJsonTest`, beide unter Mutation rot. Die Klasse war verkörpert; das Review
fing sie ab.
**Quelle:** [Review](../../../../../../reviews/2026-12-03-slice-137-review.md) F-9;
[Verifikation](../../../../../../reviews/2026-12-03-slice-137-verifikation.md) Negativbefunde, Mutationen 3 und 4.

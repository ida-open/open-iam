**Vorgang:** slice-137
**Fund:** Die neuen Arme für `UndeterminedValue` und `PseudonymizedValue` in `PostgresStores.bind` und
`ProvisioningOrder` wiesen den Wert ab, ohne dass ein Test sie rief; ein Arm, der den Wert still durchreichte, blieb
grün. Behoben mit `BindTest` und `TargetObjectJsonTest`, beide unter Mutation rot. Die Klasse war verkörpert; das Review
fing sie ab.
**Quelle:** [Review](../../../../done/wave-002-ports/archive.zip) F-9;
[Verifikation](../../../../done/wave-002-ports/archive.zip) Negativbefunde, Mutationen 3 und 4.

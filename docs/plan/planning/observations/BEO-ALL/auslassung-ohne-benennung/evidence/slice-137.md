**Vorgang:** slice-137
**Fund:** Die Deklaration von `PolicyQueryPort` ließ `limits`, `path[]` und den Elementtyp von `unconsidered` aus und
machte `ObjectResult.model` nullbar, ohne es als Lücke zu führen; die Prüfung nach `SPEC-382` Nr. 2 c) fehlte in der
Liste „Benannt statt gebaut“ (V-2). Behoben: KDoc und §3 nennen die Auslassungen, `slice-160` führt Nr. 2 c). Die Klasse
war verkörpert; Review und Verifikation fingen sie ab.
**Quelle:** [Review](../../../../../../reviews/2026-12-03-slice-137-review.md) F-6;
[Verifikation](../../../../../../reviews/2026-12-03-slice-137-verifikation.md) V-2.

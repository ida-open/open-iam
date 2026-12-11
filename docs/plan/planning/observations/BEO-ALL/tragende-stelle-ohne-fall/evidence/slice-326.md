**Vorgang:** slice-326
**Fund:** `RuleGraphCalculationPreview` hatte keinen Fall; die Mutation M1 (Liste wird `MissingInput`) blieb grün
  (F-4, geschlossen mit `RuleGraphCalculationPreviewTest`). Danach blieben die Proben V1 (Objekt fehlt nur vorher
  oder nur nachher ergibt `MissingInput`) und V2 (Ausdrucksknoten zählen nicht zum Aufwand) grün (V-2, V-3, Träger
  slice-334). Am Guard bleiben vertauschte Fehlerkennungen grün (M3, F-5, Träger slice-331).
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-11-slice-326-code.md) F-4, F-5;
  [Verifikation](../../../../../../reviews/2026-12-11-slice-326-verifikation.md) V-2, V-3.

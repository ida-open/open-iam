**Vorgang:** slice-394
**Fund:** `RecordDeclarations.load()` bricht mit der Schemaressource von `open-iam-identity` ab
  („`iam_org_revision`: Primärschlüssel ohne tenant_id an erster Stelle oder ohne fachliche Spalte“); dieselbe Form
  tragen `iam_principal_state`, `iam_tenant_time_zone` und `iam_source_revision`. Die beiden Fälle von
  `open-iam-identity` blieben im Durchstich; Träger: slice-406, vor dessen Start der Architect den
  Re-Evaluierungs-Trigger von
  [ADR-0108](../../../../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  prüft.
**Quelle:** Plan slice-394 §3 („Stufe je Fall“); [Review](../../../../../../reviews/2026-12-12-slice-394-review.md) F-6.

**Vorgang:** slice-444
**Fund:** `SPEC-253` Nr. 4 f) (2) nannte als Feldpfad ohne `typeId` den „voll qualifizierten Namen der Klasse“; bei
  einer verschachtelten Klasse sind der kanonische Name und der Name nach `Class.getName` verschieden, Code und Fälle
  folgten dem zweiten. Der Spec-Commit `3c195bfd6` legt den Namen nach `Class.getName` fest.
**Quelle:** [Spec-Review](../../../../../../reviews/2026-12-18-slice-444-spec.md) F-3,
  [Code-Review](../../../../../../reviews/2026-12-18-slice-444-code.md) Negativbefund zu `3c195bfd6`.

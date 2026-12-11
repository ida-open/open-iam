**Vorgang:** slice-326
**Fund:** Zweimal im selben Vorgang. Der Commit des Plans `6faa142ac` löscht `CalculatedObjectValuePreview.kt`;
  Engine und Guard stellt erst `781783d09` um (F-1, angenommen, der Stand geht so nach `main`). Der Merge von
  `main` `47f3f0cc5` übersetzt nicht: `MutationModelComparisonTest.kt:76` aus `main` nennt den entfernten Typ
  `ObjectValuePreviewResult` (V-1). Der Merge lief ohne `make gates`; ersetzt durch `011bd59c9`, der nie
  übersetzende Merge erreichte keinen geteilten Zweig.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-11-slice-326-code.md) F-1;
  [Verifikation](../../../../../../reviews/2026-12-11-slice-326-verifikation.md) V-1 und Auflage A-1.

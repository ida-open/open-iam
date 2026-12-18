**Vorgang:** slice-548
**Fund:** Spec-Review F-2: Die Klammern zu Türkisch und Litauisch in `SPEC-220` Nr. 6 a) lesen sich wie die
  vollständige Regel; die Klammer zu Türkisch lässt „`I` vor `U+0307` → `i`“ aus, die zu Litauisch nennt den Punkt
  `U+0307` als behalten statt eingefügt. Maßgeblich ist `SpecialCasing.txt`; der Code nutzt `Locale`, und der
  Mengen-Fall prüft `I` + `U+0307` (Verifikation, Negativbefund). Den Wortlaut trägt slice-549 Teil A Nr. 4.
**Quelle:** [Spec-Review](../../../../../../reviews/2026-12-18-slice-548-spec.md) F-2;
  [Verifikation](../../../../../../reviews/2026-12-18-slice-548-verifikation.md) „Negativbefunde“.

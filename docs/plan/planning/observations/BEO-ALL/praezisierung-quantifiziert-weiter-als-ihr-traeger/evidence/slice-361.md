**Vorgang:** slice-361
**Fund:** Zweimal im selben Slice, je LOW: `SPEC-384` Nr. 5 sagte „mit dessen `ruleId` und Feldpfad in der
  Meldung“; `RulePackageCatalog.validateModel` nennt allein, was der Eintrag hat, und ein Verstoß an `$.policyModel`
  oder in `protectedAttributes` hat keine `ruleId` (F-2). Die Nutzerdoku sagte „ein Weg hat mindestens einen
  Schritt“; der Leser nimmt `target.path: []` an und zählt ihn wie einen fehlenden (F-3). Behoben vor der
  Verifikation („soweit der Eintrag sie hat“, Satz der Doku auf `path` der Regel begrenzt); die Verifikation las
  jeden neuen Satz gegen seine Codestelle, ohne weiteren Treffer.
**Quelle:** [Review](../../../../../../reviews/2026-12-13-slice-361-review.md) F-2 und F-3,
  [Verifikation](../../../../../../reviews/2026-12-13-slice-361-verifikation.md) „Plan gegen Code“.

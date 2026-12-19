**Vorgang:** slice-558
**Fund:** In jedem Liefer-Punkt und an der ADR zum Löschprotokoll stand eine Ausnahme fern ihrer allgemeinen Regel:
  `TransactionFailed` beim Ausfall des Tresors (Spec-Review Prozesskern F-9), Abbruch durch eine `BlfException` aus
  `removing` neben „der Teilnehmer weist kein Löschen ab“ (Nachschau Policy/IAM N-5), Geltung von `ScopeViolation`
  (Spec-Review Persistenz F-14) und zwei Stellen der ADR zum Löschprotokoll. Die Reviews nannten die Klasse innerhalb
  des Slice zum dritten Mal; jede Stelle ist geschlossen.
**Quelle:** [Spec-Review Prozesskern](../../../../../../reviews/2026-12-18-slice-558-spec-prozesskern.md) F-9;
  [Nachschau Policy/IAM](../../../../../../reviews/2026-12-18-slice-558-spec-policy-iam-nachschau.md) N-5;
  [Spec-Review Persistenz](../../../../../../reviews/2026-12-18-slice-558-spec-persistenz-api.md) F-14;
  [Review Löschprotokoll](../../../../../../reviews/2026-12-19-slice-558-review-adr-0129.md).

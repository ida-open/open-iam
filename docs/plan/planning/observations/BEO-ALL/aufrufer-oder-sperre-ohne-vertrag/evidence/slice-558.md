**Vorgang:** slice-558
**Fund:** In fast jeder Runde nannte eine Festlegung einen Aufrufer ohne Vertrag (Spec-Reviews der Liefer-Punkte,
  Nachreviews B-2, R-1, R-4, M-2, Reviews R-1, R-2, S-4) oder begründete Nebenläufigkeit allein sequenziell: zwei
  Initialisierungen nach einem Restore (Review Löschprotokoll R-5), die Freigabe der Bestätigung gegen jeden Schreiber
  eines bestätigten Stands (Review Bestätigung T-4), und nach dessen Korrektur an der ADR fehlte die Sperre im Port
  `StandCauseStore`, fail-open unter Nebenläufigkeit (gemeinsames Review G3-H1). Vor der Annahme mit `lockForConfirm`,
  `expected` und nebenläufigem Fall geschlossen.
**Quelle:** [Review Löschprotokoll](../../../../../../reviews/2026-12-19-slice-558-review-adr-0129.md) R-1, R-2, R-5;
  [Review Bestätigung](../../../../../../reviews/2026-12-19-slice-558-review-adr-0131.md) T-4;
  [gemeinsames Review](../../../../../../reviews/2026-12-19-slice-558-review-gemeinsam-adr-0129-bis-0132.md) G3-H1;
  [Nachreview Onlyby](../../../../../../reviews/2026-12-19-slice-558-nachreview-adr-0124-spec.md) B-2;
  [Nachreview Löschen](../../../../../../reviews/2026-12-19-slice-558-nachreview-adr-0127-spec.md) R-1, R-4;
  [Nachreview Bedingungen](../../../../../../reviews/2026-12-19-slice-558-nachreview-adr-0130-spec.md) M-2;
  [Review Bedingungen](../../../../../../reviews/2026-12-19-slice-558-review-adr-0130.md) S-4.

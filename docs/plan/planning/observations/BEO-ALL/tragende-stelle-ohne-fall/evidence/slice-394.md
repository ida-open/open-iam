**Vorgang:** slice-394
**Fund:** Die Zustandsfilter von `RecordPlannedAccess` (`valid_to`, `state == SCHEDULED`) und von
  `RecordEffectiveRoles` (`ENDED`) hielt nach dem Umzug kein Fall in `make test`; die Mutationen blieben grün,
  weil die Kataloge des Testkits nur geplante Sätze ohne Ende anlegen (Review F-2, LOW). Geschlossen: zwei Fälle in
  `AccessSourcesContractTest`, vier Mutationen des Implementers und V1 der Verifikation rot.
**Quelle:** [Review](../../../../../../reviews/2026-12-12-slice-394-review.md) F-2;
  [Verifikation](../../../../../../reviews/2026-12-12-slice-394-verifikation.md) V1.

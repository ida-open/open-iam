**Vorgang:** slice-557
**Fund:** `PostgresPolicyDataSource.view` warf in der abgebrochenen Transaktion nicht, obwohl `SPEC-441` Nr. 2 a) es
  von jeder Bindung verlangt; das Double warf (Code-Review F-4). Das gebundene Double überschrieb eine zweite Relation
  mit derselben `relationId` statt `UNIQUENESS_VIOLATED` nach Nr. 4 c) (Spec-Review F-4). Beide geschlossen im Slice.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-19-slice-557-review-code.md) F-4;
  [Spec-Review](../../../../../../reviews/2026-12-19-slice-557-review-spec.md) F-4.

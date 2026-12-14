**Vorgang:** slice-433
**Fund:** Die Mutation „unbekannte Systemrolle eines Eintrags von `systemRoles` nur mit Wert von `principalType`“ (Cb)
  stand im Plan als „grün, gleichwertig“ und überlebte `:blf-policy:test`; der Reviewer fuhr sie nach (F-1). Ursache:
  Der Nachbar `systemRoles` war ein Wert falscher Art, der Verstoß am Eintrag der Liste fehlte als Nachbar. Mit den
  Einträgen der Listen als Nachbarn (CbF1, Cb3 bis Cb5) sind sie rot; die Verifikation fuhr alle neun Proben der
  Mutationsliste mit denselben Farben. N4, N6 und M4 aus slice-411 sind rot.
**Quelle:** [Review](../../../../../../reviews/2026-12-14-slice-433-review.md) F-1;
  [Verifikation](../../../../../../reviews/2026-12-14-slice-433-verifikation.md) „Mutationsproben“.

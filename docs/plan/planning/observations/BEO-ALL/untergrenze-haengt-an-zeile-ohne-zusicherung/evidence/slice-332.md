**Vorgang:** slice-332
**Fund:** Die Untergrenze 95 für `blf-security` hatte eine Zeile Spielraum (967 von 1017); diese Zeile war der Default
  `sourceProfiles = emptyMap()` in `AdoptOperatorBindings`, gedeckt allein, weil der Testhelfer `port()` den
  Parameter wegließ (Review F-1, Mutation D1 grün). Geschlossen: der Helfer übergibt den Parameter wieder, die
  Untergrenze folgt der Regel aus dem Ist ohne diese Zeile (966 von 1017, 94,9 %, Untergrenze 90).
**Quelle:** [Review](../../../../../../reviews/2026-12-12-slice-332-review.md) F-1;
  [Verifikation](../../../../../../reviews/2026-12-12-slice-332-verifikation.md) (Nachschau F-1).

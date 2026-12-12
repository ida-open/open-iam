**Vorgang:** slice-406
**Fund:** In `RecordDormancy.isDormant` blieb die Prüfung, dass jeder Schlüssel der Einträge einer Stellung lesbar ist,
  gegen den verlagerten Ruhensfall grün: `role-c` trug allein einen Eintrag unter dem nicht lesbaren Schlüssel, der Fall
  wurde über `PrincipalKeys.key` rot, nicht über die Prüfung (Review F-1, MEDIUM). Geschlossen: `role-c` trägt vorn
  einen passenden Eintrag unter `active`; die Mutation ist im Lauf des Implementers und in V-M1 der Verifikation rot.
**Quelle:** [Review](../../../../../../reviews/2026-12-12-slice-406-review.md) F-1;
  [Verifikation](../../../../../../reviews/2026-12-12-slice-406-verifikation.md) V-M1.

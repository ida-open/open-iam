**Vorgang:** slice-440
**Fund:** Spec-Review F-1: `SPEC-220` Nr. 6 b) verlangt den genauen Vergleich auch beim Auflösen aus den zuweisbaren
  Rollen; die Liste nannte nur Lesen und Entzug, `Grants.rolesWrite` mit `lowercase` blieb ohne roten Fall. Code-Review
  F-1: Unter der Mutation des Vergleichs nach `group-by-path` ohne Schreibweise blieben alle Fälle grün; F-2: die
  Prüfung der Rückgabe `List<Value Class>` in `JavaCallersTest` hatte keine Gegenprobe. Spec-Review N-1: kein Fall für
  eine `clientId` allein in anderer Schreibweise. Alle im Slice geschlossen (Mutationen M8, F1, J4, Fall in
  `KeycloakTargetKindsTest`).
**Quelle:** [Spec-Review](../../../../../../reviews/2026-12-17-slice-440-spec-review.md) F-1, N-1 ·
  [Code-Review](../../../../../../reviews/2026-12-17-slice-440-code-review.md) F-1, F-2 ·
  [Nachschau](../../../../../../reviews/2026-12-17-slice-440-code-review-2.md) §Ausgang je Finding.

**Vorgang:** slice-557
**Fund:** Fünfmal in einem Slice: Von acht Stellen der Abbruchliste wurde allein die des Zählers rot (Spec-Review
  F-2); der Wortlaut der sechsten Ausführung ließ den Fall unter PostgreSQL am Weg vorbeigehen (Spec-Nachschau N-2);
  die Stellen des Abbruchs in `JdbcTransaction` hatten keinen roten Fall (Code-Review F-1); das Durchlaufen des
  Schließens nach dem Abbruch blieb unter `RELEASING` leer grün (Code-Nachschau N-1); die Abbruchrichtung von
  `isPolicyReadFailure` (Glieder der Klassenliste, Zeitpunkt, Ausschluss von `CONFLICT`) blieb unter vier Mutationen
  grün (Verifikation V-1). Geschlossen im Slice: Ausführungen 5 bis 7, Fall je Auslöser und Sperre, Matrix der
  Abbruchrichtung in §3 mit je einer roten Mutation (V08 bis V57).
**Quelle:** [Spec-Review](../../../../../../reviews/2026-12-19-slice-557-review-spec.md) F-2, N-2;
  [Code-Review](../../../../../../reviews/2026-12-19-slice-557-review-code.md) F-1, N-1;
  [Verifikation](../../../../../../reviews/2026-12-19-slice-557-verifikation.md) V-1.

**Vorgang:** slice-549
**Fund:** Spec-Review F-2 und Verifikation V-2: `SPEC-220` Nr. 1 c) führte neues vorausgesetztes Verhalten von
  Keycloak (Abweisung beim Anlegen, einmaliges Dekodieren des Segments) ohne Fall; geschlossen mit (3) und den Fällen
  Z18 und Z23 der Integrationseinheit, (4) ohne Zusage. Spec-Nachschau N-1: Die Grenze (2) setzte voraus, dass die
  Kollation der Datenbank von Keycloak `master` nicht über die Vergleichsform hinaus gleichsetzt
  (`utf8mb4_general_ci`: `ß` = `s`), ohne Träger beim Betreiber; geschlossen mit dem Platzhalter in (1) und der
  Begrenzung der Wirkung über den Selbsttest, den slice-551 baut.
**Quelle:** [Spec-Review](../../../../../../reviews/2026-12-18-slice-549-spec.md) F-2, Nachschau N-1;
  [Verifikation](../../../../../../reviews/2026-12-18-slice-549-verifikation.md) V-2.

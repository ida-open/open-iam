**Vorgang:** slice-440
**Fund:** Das Restrisiko N-2 (Name der Standard-Rolle unter der Sprachumgebung des Keycloak-Servers) stand erst allein
  in §3 als „bleibt Restrisiko“ (Code-Review F-3), dann in §6 mit „akzeptiert, ohne Träger“. Die Begründung „kein
  Schutzverlust“ deckte den Zweig nicht, in dem der Betreiber den unter türkischer Sprachumgebung gebildeten Namen in
  die Positivliste übernimmt; dann kann der Connector die Standard-Rolle zuordnen und entziehen (Nachschau N-1,
  Verifikation V-1). Die Closure gibt den Ausgang „eingetreten“ mit Folge-Slice slice-548.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-17-slice-440-code-review.md) F-3 ·
  [Nachschau](../../../../../../reviews/2026-12-17-slice-440-code-review-2.md) N-1 ·
  [Verifikation](../../../../../../reviews/2026-12-17-slice-440-verifikation.md) V-1.

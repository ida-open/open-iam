**Vorgang:** slice-531
**Fund:** F-1: Aufräumen und Einschluss des Vorgangs in `LoadRejections.within` hatten keinen Fall. V-1: Die
  Markierungen der Ladeverträge an `targets.current`, `RecalculationRightCheck.open` und `commandRights` hielt
  kein Fall; ohne sie blieben vier Module grün. Behoben mit Fällen und Mutationen; die Markierungen in
  `ObjectProcessRelationCommands` bleiben ohne Vorgang wirkungslos, Träger slice-550.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-18-slice-531-code.md) F-1;
  [Verifikation](../../../../../../reviews/2026-12-18-slice-531-verifikation.md) V-1, Nachschau N-M1, N-M2.

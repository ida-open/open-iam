**Vorgang:** slice-380
**Fund:** Die Bindung `commandModes = ProcessCommandModes(objects.processRelations::mode)` und die der Handler in
  `Basiskomposition` hielt kein Fall in `make test`; v1 und v2 blieben grün (Review F-2, Verifikation V-2). Ebenso
  fehlte der Fall zu `MANAGED_TYPE_WRITE_REJECTED` bei `REPLACE_RELATION` (V-1), das Orakel `REJECTED` in den Zellen
  zu eigenen Gunsten von `DELETE_RELATION` und `REPLACE_RELATION` (V-5) und nach der Nacharbeit jede Art außer den
  Beziehungen in der Formprüfung von `validateScope` (Nachschau N-2). Behoben mit `ProzessBefehleKompositionTest` und
  den Fällen je Art; m19, v1, v2 und n1 bis n10 rot in §3 des Plans.
**Quelle:** [Review](../../../../../../reviews/2026-12-17-slice-380-review.md) F-2, Nachschau N-2;
  [Verifikation](../../../../../../reviews/2026-12-17-slice-380-verifikation.md) V-1, V-2, V-5.

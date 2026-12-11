**Vorgang:** slice-321
**Fund:** Das KDoc der Sperrwahl sagte `ADVANCE` für jeden Leseweg der aktiven Regelstände zu, der Code nahm nur Regeln
  mit rechterelevanter Ausgabe (F-6); der korrigierte Schlusssatz schloss Regeln aus, deren Ausgabe eine Eingabe einer
  Abbildung ist, die der Code zählt (N-3). Der Durchgang des Implementers nach der Nachschau fand zwei weitere KDocs,
  die mehr sagten als der Code: das Klassen-KDoc von `ObjectComponent` (`POLICY_UNAVAILABLE` für jede Änderung ohne
  gebundene Prüfung) und das KDoc zum Delta in `ObjectMutationRights` (nannte weder die Quelle des Ruhenszustands noch,
  dass nur eine noch nicht bestehende Relation als neue zählt). Dazu Konjunktiv über die verworfene Alternative im KDoc
  des neuen Falls zu F-1 (N-1, HIGH) und im Durchstich-Fall zum Löschen („läse“). Alle behoben in `50b4786f6`.
**Quelle:** [Review](../../../../../../reviews/2026-12-11-slice-321-code.md) F-6;
  [Nachschau](../../../../../../reviews/2026-12-11-slice-321-code-r2.md) N-1, N-3;
  [Verifikation](../../../../../../reviews/2026-12-11-slice-321-verifikation.md) (AGENTS.md §3.7).

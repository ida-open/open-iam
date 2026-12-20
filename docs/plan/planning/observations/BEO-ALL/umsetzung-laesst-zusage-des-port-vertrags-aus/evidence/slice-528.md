**Vorgang:** slice-528
**Fund:** Die Handler der Prozessbefehle (`ProcessCandidateCommandHandler`) reichten Codes, die Objekt- und
  Relationsspeicher beim Schreiben melden, als `BlfException` statt als `CommandRejected` (`SPEC-401` Nr. 3 e)):
  im neuen Objekthandler `UNIQUENESS_VIOLATED` und `PSEUDONYMIZATION_UNAVAILABLE` (Review F-2), im Relationshandler
  aus slice-380 `RELATION_INVALID` und `OBJECT_VERSION_CONFLICT` (Nachschau N-1). Geschlossen in `866bd7422`,
  `8edda9149` und `d1d7220e6`, je Code ein Fall mit roter Mutation (M20 bis M24).
**Quelle:** [Review](../../../../../../reviews/2026-12-19-slice-528-review.md) F-2, Nachschau N-1.

**Vorgang:** slice-549
**Fund:** Die Abweisung des Realms `master` erkannte ihn zuerst allein am Vergleich ohne Groß-/Kleinschreibung; unter
  einer Kollation mit Auffüllen durch Leerzeichen träfe `master ` den Verwaltungs-Realm (Code-Review I-1), unter
  `utf8mb4_general_ci` `maßter` (Spec-Nachschau „Dichtheit gegen die Kollationen“). Geschlossen mit der Vergleichsform
  nach `SPEC-220` Nr. 1 c) (1) samt Platzhalter; den Rest nennt (2) als Grenze. Dazu Spec-Review F-1: Der zugesagte
  Ausgang `TARGET_DEFINITION_MISSING` galt für einen überlangen Namen nicht; geschlossen mit der Grenze von 255
  Codepunkten.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-18-slice-549-code.md) I-1;
  [Spec-Review](../../../../../../reviews/2026-12-18-slice-549-spec.md) F-1, Nachschau des Spec-Commits `598539c81`.

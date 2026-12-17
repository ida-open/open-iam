**Vorgang:** slice-380
**Fund:** Klasse „Ausnahme der Spezifikation im zweiten Pfad ohne Träger“, zweites Auftreten an derselben Auswahl nach
  slice-300: `triggering` der Relationsbefehle kopierte die Auswahl aus `AssignmentGate`, nahm `ACTIVATION` und
  `TARGET_CHANGE` ohne die Bedingung von SPEC-402 Nr. 9 e) aus und `OWN_ASSIGNMENT` nicht aus; die Träger slice-356 und
  slice-325 nannten allein die Zuweisungsschranke (F-3). Nach der Nacharbeit vergleicht `triggering` jedes Paar mit
  demselben Bezug, ohne die Rolle zu kennen, die Nr. 9 e) nennt, und `AssignmentGate` zählt `OWN_ASSIGNMENT` weiter als
  auslösend, ohne Träger (Nachschau N-1 (a) und (b)). Dazu hatten zwei Kriterien von
  [LH-FA-50](../../../../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) („Boundary (Wechsel durch
  Prozess)“, „Negative (Mandant)“) weder Fall noch Listeneintrag (Verifikation V-4, behoben). Träger von N-1:
  slice-530.
**Quelle:** [Review](../../../../../../reviews/2026-12-17-slice-380-review.md) F-3, Nachschau N-1;
  [Verifikation](../../../../../../reviews/2026-12-17-slice-380-verifikation.md) V-4.

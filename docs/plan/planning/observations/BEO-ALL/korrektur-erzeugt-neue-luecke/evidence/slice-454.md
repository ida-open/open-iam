**Vorgang:** slice-454
**Fund:** Die Korrektur von V-1 (Übernahme liest in Runden an unverändert gelassenen Aufträgen vorbei) begrenzte die
  Gruppe allein über `limit`. Wurden zwischen zwei Runden früher geordnete Zeilen frei, verdrängten sie die
  unverändert gelassenen aus dem Fenster, und die Übernahme nahm mehr als `RECALCULATION_CLAIM_SIZE` Aufträge
  (Klasse der Befunde: „Gruppengrenze hängt an der Lieferform von `due`“). Geschlossen mit der Grenze je Auftrag und
  einem Fall je Zusammensetzung des Fensters; Mutation G rot.
**Quelle:** [Review 2](../../../../../../reviews/2026-12-17-slice-454-review-2.md) F-1 ·
  [Verifikation 2](../../../../../../reviews/2026-12-17-slice-454-verifikation-2.md) F-1.

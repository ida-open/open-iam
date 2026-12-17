**Vorgang:** slice-057
**Fund:** Das KDoc von `StartKey` sagte „Kennungen stehen in Kleinschreibung“; klein sind nur die UUIDs (F-6). Die
  KDocs zweier Vergleichsfälle nannten als Ursache eine Übernahme, die das Compare-and-Set schon fände; gebaut ist eine
  Änderung allein an `step_attempts` bzw. `lease_until` (N-3). Beide berichtigt.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-17-slice-057-code-review.md) F-6 ·
  [Nachschau](../../../../../../reviews/2026-12-17-slice-057-code-review-2.md) N-3.

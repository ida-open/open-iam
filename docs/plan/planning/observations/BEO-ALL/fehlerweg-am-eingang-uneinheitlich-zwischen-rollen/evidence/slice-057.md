**Vorgang:** slice-057
**Fund:** Die Rolle `process` nahm einen Umschlag ohne gültige `aggregateVersion` hin, die Rolle `recalculation` wies
  ihn als `unreadable` ab (F-2). Nach der strengen Lesung antwortete der Brokerweg der Rolle `process` mit `RETRY`
  statt mit der Abweisung nach `SPEC-429` Nr. 6 (N-2). Danach nahm die Rolle `process` eine UUID in Großschreibung an,
  und die Rolle `recalculation` wies `change` außerhalb des Katalogs mit `EVENT_MESSAGE_MISMATCH` statt `unreadable`
  ab (V-3). Geschlossen mit dem Abgleich je Feld im Plan §3; verbleibender Unterschied mit Grund in §6 Risiko 4.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-17-slice-057-code-review.md) F-2 ·
  [Nachschau](../../../../../../reviews/2026-12-17-slice-057-code-review-2.md) N-2 ·
  [Verifikation](../../../../../../reviews/2026-12-17-slice-057-verifikation.md) V-3.

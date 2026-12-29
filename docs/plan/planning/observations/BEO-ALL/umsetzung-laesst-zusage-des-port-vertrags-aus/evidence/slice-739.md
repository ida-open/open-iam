**Vorgang:** slice-739
**Fund:** Die Wiederholung von `resume` nach Rechteentzug meldete `ACCESS_DENIED` ohne Abweisungsereignis.
  Beim Erstaufruf blieb die ursprüngliche Transaktion für das Audit offen. Beide Pfade schreiben die Abweisung
  jetzt nach dem Zurückrollen in einer eigenen Transaktion.
**Quelle:** [Review](../../../../../../reviews/2026-12-29-slice-739.md) F-1 und F-2 und
  [Nachschau](../../../../../../reviews/2026-12-29-slice-739-nachschau.md).

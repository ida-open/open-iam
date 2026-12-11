**Vorgang:** slice-326
**Fund:** SPEC-386 Nr. 9 nennt `baseline` eines Neuberechnungsvermerks den letzten bestimmten `ObjectValue`;
  `RecalculationBlock.baseline` in `blf-api` ist `TypedValue?`, und `RecalculationRightCheck.block` bricht für
  einen Listenwert mit `POLICY_UNAVAILABLE` ab. Die Zusage „auch eine Liste“ der Vorschau gilt für einen blockierten
  Wert nur, weil der Weg davor endet. Träger slice-379.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-11-slice-326-verifikation.md) H-2.

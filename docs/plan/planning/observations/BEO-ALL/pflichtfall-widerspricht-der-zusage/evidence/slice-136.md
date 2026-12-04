**Vorgang:** slice-136
**Fund:** Die Orakel von `FLC-SC-09` bis `-11` verlangten für jede unversehrte Kette `OK` ohne Befund, wo `SPEC-222` Nr.
  5 nach einem Restore `RESTORE_GAP` (`NOTICE`) ausweist: eine Umsetzung nach der Spezifikation fiele durch, das Double
  bestand nur, weil es keine Lücke kennt (Review F-1, merge-blockierend). Behoben vor der Closure: `expectIntact` prüft
  allein „kein Befund der Schwere `MANIPULATION`“, die Verletzung `LIFE_RESTORE_GAP_AS_MANIPULATION` färbt die Fälle.
**Quelle:** [Review](../../../../../../reviews/2026-12-04-slice-136-review.md) F-1;
  [Verifikation](../../../../../../reviews/2026-12-04-slice-136-verifikation.md) Tabelle „Befunde des Reviews“.

**Vorgang:** slice-784
**Fund:** Zwei Fälle verlangten sofort nach `close(Duration.ZERO)` genau einen laufenden Aufruf. Fragte der zweite Faden
  gerade nach Arbeit, waren es zwei: 2 von 500 Wiederholungen rot, ohne Last und ohne Fehler im Code. Behoben; der Fall
  wartet, bis allein der angehaltene Aufruf übrig ist.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-25-slice-784-verifikation.md) V-1.

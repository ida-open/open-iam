**Vorgang:** slice-371
**Fund:** Die Abweisung von Leerraum in `tools/repo/solid-check.sh` prüft `[[:space:]]`; die Fälle nutzten nur das
  Leerzeichen, und eine Verengung des Musters auf `' '` ließ `make solid-fixtures` grün (F-3, INFO). Geschlossen:
  Fälle Kotlin-Pfad mit Tab und Wagenrücklauf und Wurzel mit Tab; die Verengung ist rot (Gegenprobe in §3 des Plans,
  Verifikation G6).
**Quelle:** [Review](../../../../done/wave-011-testabdeckung/archive.zip) F-3;
  [Verifikation](../../../../done/wave-011-testabdeckung/archive.zip) G6.

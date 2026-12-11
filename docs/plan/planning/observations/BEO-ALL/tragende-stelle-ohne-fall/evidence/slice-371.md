**Vorgang:** slice-371
**Fund:** Die Abweisung von Leerraum in `tools/repo/solid-check.sh` prüft `[[:space:]]`; die Fälle nutzten nur das
  Leerzeichen, und eine Verengung des Musters auf `' '` ließ `make solid-fixtures` grün (F-3, INFO). Geschlossen:
  Fälle Kotlin-Pfad mit Tab und Wagenrücklauf und Wurzel mit Tab; die Verengung ist rot (Gegenprobe in §3 des Plans,
  Verifikation G6).
**Quelle:** [Review](../../../../../../reviews/2026-12-11-slice-371-code.md) F-3;
  [Verifikation](../../../../../../reviews/2026-12-11-slice-371-verifikation.md) G6.

**Vorgang:** slice-291
**Fund:** Nach dem Zusammenführen von `main` in den Zweig waren Fälle von `make durchstich` rot, während
  `make gates` grün blieb; sichtbar wurden sie erst beim nächsten Lauf des Targets. Ob das ein Fall des ersten
  Re-Evaluierungs-Triggers von
  [ADR-0071](../../../../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) ist (Messgröße: zwei Fälle
  in einer Welle), entscheidet der Trigger-Audit der Welle-Closure.
**Quelle:** Closure-Notiz von `slice-291`.

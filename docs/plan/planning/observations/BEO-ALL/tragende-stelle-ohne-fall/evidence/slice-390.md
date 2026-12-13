**Vorgang:** slice-390
**Fund:** Viermal dieselbe Klasse an `make e2e-report` und seinem Laufnachweis: `e2e-lauf.sh` schrieb die Felder
  der Bindung an Commit und sauberen Stand, ohne dass ein Fall in `make gates` das Skript fuhr (Review F-1); fünf
  Exit-2-Zweige und die Rangstelle FAIL/SKIPPED von `e2e-report.sh` hatten kein rotes Beispiel (F-2); in der
  Nachschau überlebte der Mutant `nur-unverfolgt`, weil eine geänderte verfolgte Datei kein Beispiel hatte (N-2); in
  der Verifikation überlebten `fehlt-rang-null` und `ausgenommen-nur-26` (V-3). Geschlossen mit Beispielen und
  Mutationen je Zweig, Rangstelle und Ausnahmekennung, zuletzt in `45701aca4`. Verlangt war jedes Mal die Abdeckung
  der Klasse; geliefert wurde zunächst die der genannten Stellen.
**Quelle:** [Review](../../../../../../reviews/2026-12-13-slice-390-review.md) F-1, F-2, N-2;
  [Verifikation](../../../../../../reviews/2026-12-13-slice-390-verifikation.md) V-3.

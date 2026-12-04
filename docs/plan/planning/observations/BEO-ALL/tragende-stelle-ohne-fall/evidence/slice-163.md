**Vorgang:** slice-163
**Fund:** Der Zweig „Port wirft“ in `endsUnavailable` (`it is Exception`) hatte kein Double, das bei Ausfall wirft; ein
  Umbau auf `false` blieb grün (Review F-4, behoben mit `POLICY_THROWS_ON_OUTAGE`). Die DoD-Zusage „eine Ausnahme der
  Transaktion und ein Fehler im Aufbau des Falls enden nicht als bestandener Fall“ hielt allein die Lage des `try`;
  Mutationen M4 und M5 der Verifikation blieben grün (V-1, behoben mit `POLICY_TRANSACTION_FAILS_ON_OUTAGE`,
  `POLICY_BATCH_TOO_FEW_ON_OUTAGE`, `POLICY_BATCH_TOO_MANY_ON_OUTAGE`). Ein `view.find`, das bei Ausfall wirft, hat
  weiter kein Double (V-2, weiter offen, Träger `slice-193`).
**Quelle:** [Review](../../../../../../reviews/2026-12-04-slice-163-review.md) F-4;
  [Verifikation](../../../../../../reviews/2026-12-04-slice-163-verifikation.md) V-1, V-2.

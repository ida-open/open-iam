**Vorgang:** slice-604
**Fund:** `tools/repo/architecture-check.sh` ließ so auf dem Stand vor dem Slice `allow` in 11 und `ignore_symbols`
  in 21 von 40 Läufen durch. Behoben im Slice, Zelle K4 hält es. Fünf weitere Stellen in drei Skripten verlieren
  heute keinen Treffer; allein die Suche in der Detekt-Konfiguration (`tools/repo/solid-check.sh`) könnte dabei
  fälschlich grün werden, die Umstellung verlangt `harness/sensors/solid-check.md` §Grenze.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-24-slice-604-verifikation.md) „K4 im Einzelnen“;
  [Review](../../../../../../reviews/2026-12-24-slice-604-review.md), offener Punkt (1).

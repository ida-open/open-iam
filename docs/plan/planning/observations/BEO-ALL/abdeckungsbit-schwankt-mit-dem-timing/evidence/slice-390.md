**Vorgang:** slice-390
**Fund:** Die Stichprobe von `make test` schrieb `stempel/test-blf-testing-jdk21.abdeckung` mit gekippten Bits von
  `WallContractClock`, `MemoryLocks` und `MemoryProcessEngine`, bei Änderungen allein an KDoc (`6013988bf`,
  `54404c0d9`) und erneut vor der Closure (`472f38388`). Hier wird die Schwankung zur Kopplung: Der Laufnachweis
  `e2e-lauf.sh` verlangt einen ganz sauberen Arbeitsbaum, eine gekippte Messdatei vor den E2E-Läufen ergibt
  `sauber nein` und am Bericht Exit 2 (Review N-1, Verifikation V-6). `133de9236` nimmt `stempel/` aus der Prüfung
  des Berichts; die Closure committet die Messdatei vor den Läufen.
**Quelle:** [Review](../../../../../../reviews/2026-12-13-slice-390-review.md) N-1;
  [Verifikation](../../../../../../reviews/2026-12-13-slice-390-verifikation.md) V-6.

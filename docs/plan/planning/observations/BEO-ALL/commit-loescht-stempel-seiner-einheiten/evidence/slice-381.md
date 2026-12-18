**Vorgang:** slice-381
**Fund:** Nach dem Merge von `main` meldete `make coverage-check` `fremde-kennung` für die Messdateien von
  `test-blf-engine-jdk21` und `test-blf-testing-jdk21`. Der Lauf löschte die beiden Stempel von Hand, statt die
  Einheiten mit `STICHPROBE` zu fahren; `make gates` schrieb Stempel und Messdateien neu, der Commit trägt sie. Die
  Löschung erreichte keinen Commit, der Weg umging aber die vorgesehene Stichprobe.
**Quelle:** [Review](../../../../../../reviews/2026-12-18-slice-381-code.md) F-2.

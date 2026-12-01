**Vorgang:** slice-045
**Fund:** Die Glob-Pfade des Rahmens in `tools/repo/stempel.sh` fragten ignorierte Dateien mit
`git ls-files --directory` ab; im Hauptbaum meldete git `.harness/state/` für jeden Glob-Pfad, und keine Einheit war
stempelbar, bei grünem `make gates`. In den Worktrees der Läufe ist `.harness/state` eine Verknüpfung, dort blieb der
Fehler unsichtbar (`8fdaa7f`).

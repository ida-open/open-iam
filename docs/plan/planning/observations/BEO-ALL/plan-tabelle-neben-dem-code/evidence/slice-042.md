**Vorgang:** slice-042
**Fund:** Die Tabelle des Laufs nannte die Module der Korrektur `33aa9b9` nicht (`blf-security`,
`blf-persistence-postgresql`, `ProcessKernelTest`), die Tabelle des Planners `tools/repo/durchstich.sh` als `update`
für ein unverändertes Skript (V-7). Dieselbe Klasse fanden die Verifikationen von `slice-040` (V-7) und `slice-041`
(V-6); deren Closures haben sie nicht eingetragen.

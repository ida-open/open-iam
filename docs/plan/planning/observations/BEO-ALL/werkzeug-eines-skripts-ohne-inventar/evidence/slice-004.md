**Vorgang:** slice-004
**Fund:** `architecture-fixtures.sh` braucht GNU `find -printf`, `grep -z`, `cp --parents`, `wait -n` und `diff`; kein
Inventar prüft diese Fähigkeiten, `diff` stand in keinem (Review F-7, LOW). Die Closure von `slice-004` hat den Fund an
die Welle übergeben, nicht eingetragen; nachgetragen bei der Closure von `slice-043`.

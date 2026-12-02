**Vorgang:** slice-003
**Fund:** `tools/repo/gradle.sh` verlangt mit `mode=()` unter `set -u` Bash ab 4.4, das Inventar sagt Bash ab 4.0 zu;
kein Gate fährt eine ältere Bash (Review F-5, LOW; aus der Bash-Semantik abgeleitet, nicht ausgeführt).

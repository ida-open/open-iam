#!/usr/bin/env bash
# Zeilen je Quelldatei von blf-persistence-postgresql aus den Messdateien des letzten make test.
# Aufruf aus der Wurzel des Arbeitsbaums: bash messen.sh <KlassenAbdeckung.java> <ausgabe-allein> <ausgabe-alle>
# Jeder java-Lauf endet nach 300 Sekunden und hat höchstens 2 GiB Speicher (Scope von systemd-run) und 1 GiB Heap.
set -euo pipefail
quelle="$1"
allein="$2"
alle="$3"
werkzeug=build/stempel/abdeckung/werkzeug
java_home="$(awk -F '\t' '$1 == "java" { print $2 }' "$werkzeug")"
klassenpfad="$(awk -F '\t' '$1 == "klassenpfad" { print $2 }' "$werkzeug")"
klassen=blf/adapters/driven/blf-persistence-postgresql/build/classes/kotlin/main
ausnahmen=tools/repo/coverage/jdbc-ausnahmen.tsv
java_gedeckelt() {
	timeout 300 systemd-run --user --scope -q -p MemoryMax=2G \
		"$java_home/bin/java" -Xmx1g -cp "$klassenpfad" "$quelle" "$klassen" "$ausnahmen" "$@"
}
java_gedeckelt stempel/test-blf-persistence-postgresql-jdk*.abdeckung >"$allein"
mapfile -t dateien < <(cut -f5 build/stempel/abdeckung/herkunft)
java_gedeckelt "${dateien[@]}" >"$alle"

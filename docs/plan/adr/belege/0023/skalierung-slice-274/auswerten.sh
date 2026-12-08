#!/usr/bin/env bash
# Zusage: Prüft den eingefrorenen A-Beleg und gibt die exakte Zeitzerlegung als TSV aus.
set -euo pipefail
export LC_ALL=C

skript="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
root="$(cd -- "$skript/../../../../../.." && pwd)"
roh="$root/docs/plan/adr/belege/0023/skalierung-slice-049/protokoll"

fehler() {
    printf '%s\n' "$*" >&2
    exit 2
}

pruefe_csv() {
    local pfad="$1" name="$2" soll ist
    soll="$(awk -v name="$name" '$2 == name { print $1 }' "$roh/SHA256SUMS")"
    ist="$(sha256sum < "$pfad")" || fehler "CSV nicht lesbar: $name"
    [[ -n "$soll" && "${ist%% *}" == "$soll" ]] || fehler "CSV-Prüfsumme weicht ab: $name"
}

[[ $# == 2 ]] || fehler 'Aufruf: auswerten.sh <entpackte Rechte-CSV> <entpackte Katalog-CSV>'
(cd -- "$root" && sha256sum --check --status "$skript/quellen.sha256") || fehler 'Primärbeleg weicht ab'
pruefe_csv "$1" hauptlauf.txt.rechte.csv
pruefe_csv "$2" hauptlauf.txt.katalog.csv
arbeit="$(mktemp -d)"
trap 'rm -rf -- "$arbeit"' EXIT
awk -v fenster="$arbeit/fenster" -f "$skript/marken.awk" \
    "$roh/hauptlauf.txt.laeufe.tsv" "$roh/hauptlauf.txt" "$1" "$2" > "$arbeit/ereignisse"
sort -k1,1 -k2,2n "$arbeit/ereignisse" > "$arbeit/sortiert"
awk -f "$skript/intervalle.awk" "$arbeit/fenster" "$arbeit/sortiert" > "$arbeit/auswertung"
cat "$arbeit/auswertung"

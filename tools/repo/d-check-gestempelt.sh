#!/usr/bin/env bash
# d-check-gestempelt.sh — das abgelegte d-check hinter dem lokalen Stempel (SPEC-513 Anm. 6 Nr. 11; ADR-0211).
# Aufruf: d-check-gestempelt.sh [<argument>...]
# Zusage: Ohne Argument prueft es die Dokumente des Arbeitsbaums, zu dem es gehoert, und uebernimmt bei gleichem Merkmal
# das letzte gruene Ergebnis mit Exit 0. Mit Argument faehrt d-check mit genau diesen Argumenten; ein Stempel wird weder
# gelesen noch geaendert. Der Exit ist der von d-check, 2 ohne das Programm.
# Aufrufer: make docs-check-host ueber DCHECK_CARRIER in repo.mk; make docs-check faehrt das Programm ohne Stempel.
set -euo pipefail

root="$(cd -P "${BASH_SOURCE[0]%/*}/../.." && pwd)"
programm="$root/.harness/state/bin/d-check"
[ -x "$programm" ] || {
	echo "docs-check-host: $programm fehlt — make dcheck-fetch legt es ab (braucht Netz an genau diesem Aufruf)." >&2
	exit 2
}
[ $# -eq 0 ] || exec "$programm" "$@"

cd "$root"
if merkmal="$(bash tools/repo/lokaler-stempel.sh vorher docs-check-host)"; then
	echo "$merkmal"
	exit 0
fi
"$programm" || exit $?
bash tools/repo/lokaler-stempel.sh nachher docs-check-host "$merkmal"

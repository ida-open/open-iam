#!/usr/bin/env bash
# architecture-check.sh — das Gate `make architecture-check` (SPEC-022, SPEC-076, SPEC-279; ADR-0014).
# Aufruf: architecture-check.sh [wurzel]  (ohne Argument: das Repository, in dem das Skript liegt)
# Zusage: Exit nach SPEC-121 Nr. 4 — 0 ohne offenen Befund, 1 bei einem Befund, 2 bei einem Werkzeugfehler oder
# ungueltigen Pruefaufbau. a-check laeuft zuerst (Image A_CHECK_REF, netzlos, nur lesend), dann Gradle mit dem Task
# architectureCheck; dessen Bericht liegt unter <wurzel>/build/reports/architecture-check/ (JSON, JUnit XML,
# exit-code). Ein fehlender oder unlesbarer Bericht ist Exit 2, nie Erfolg.
# Kopplung: A_CHECK_REF setzt repo.mk aus a-check.mk; der Task liest build/architecture-check/a-check.{out,exit}.
set -euo pipefail

root="$(cd "${1:-${BASH_SOURCE[0]%/*}/../..}" && pwd)"
eingang="$root/build/architecture-check"
bericht="$root/build/reports/architecture-check"

die() {
	echo "architecture-check: $*" >&2
	exit 2
}

[ -n "${A_CHECK_REF:-}" ] || die "A_CHECK_REF fehlt — Aufruf ueber make architecture-check"
rm -rf "$eingang" "$bericht"
mkdir -p "$eingang"

set +e
docker run --rm --network none -v "$root:/src:ro" "$A_CHECK_REF" /src >"$eingang/a-check.out" 2>"$eingang/a-check.err"
status=$?
set -e
echo "$status" >"$eingang/a-check.exit"
# Exit 125 bis 127 stammen von docker selbst (Image fehlt, Start scheitert), nicht von a-check.
case "$status" in
0 | 1 | 2) ;;
*) cat "$eingang/a-check.err" >&2; die "a-check lief nicht (docker Exit $status) — make a-check-fetch" ;;
esac
[ "$status" -ne 2 ] || cat "$eingang/a-check.err" >&2

bash "$root/tools/repo/gradle.sh" architecture || echo "architecture-check: Gradle endete mit Exit $?" >&2

[ -r "$bericht/exit-code" ] || die "kein Bericht unter $bericht — Gradle brach vor der Pruefung ab"
exit_code="$(cat "$bericht/exit-code")"
case "$exit_code" in
0 | 1 | 2) exit "$exit_code" ;;
*) die "Bericht nennt den Exit-Code '$exit_code'" ;;
esac

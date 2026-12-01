#!/usr/bin/env bash
# architecture-fixtures.sh — die Negativfixtures von architecture-check (SPEC-082) und ihre Gegenproben.
# Aufruf: architecture-fixtures.sh [fixture-id ...]  (ohne Argument: alle unter tools/repo/architecture/fixtures/)
# Zusage: Exit 0 genau dann, wenn jedes Fixture den erwarteten Exit-Code und genau die erwarteten Ergebniszeilen liefert.
# Ein Fixture ist ein Verzeichnis mit
#   erwartet       erste Zeile exit=<0|1|2>, danach je Zeile ein Ergebnis von architecture-check in der Form der
#                  Konsole ohne Praefix (FAIL/PASS <ruleId> <modul> <datei[:zeile]> <abhaengigkeit> [exceptionId=..]
#                  bzw. ERROR <meldung>); verglichen wird die Menge, nicht die Reihenfolge;
#   baum/          optional: Dateien, die ueber die Kopie des Repositorys gelegt werden;
#   aenderung.sh   optional: laeuft in der Kopie nach dem Ueberlagern (bash, Arbeitsverzeichnis ist die Kopie).
# Jedes Fixture laeuft in einer eigenen Kopie der versionierten und neuen Dateien des Arbeitsbaums ausserhalb des
# Repositorys; die Kopie teilt die Werkzeuge ueber .harness/state/tools. Bis zu FIXTURE_JOBS (Default 3) laufen parallel.
# Exit 2: Werkzeug fehlt, Fixture-Verzeichnis leer oder unvollstaendig.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
fixtures="$root/tools/repo/architecture/fixtures"
jobs="${FIXTURE_JOBS:-3}"

die() {
	echo "architecture-fixtures: $*" >&2
	exit 2
}

[ -n "${A_CHECK_REF:-}" ] || die "A_CHECK_REF fehlt — Aufruf ueber make architecture-fixtures"
tools="$(cd -P "$root/.harness/state/tools" 2>/dev/null && pwd)" || die "$root/.harness/state/tools fehlt — ./.viper.sh"

if [ "$#" -gt 0 ]; then
	ids=("$@")
else
	mapfile -t ids < <(find "$fixtures" -mindepth 1 -maxdepth 1 -type d -printf '%f\n' | sort)
fi
[ "${#ids[@]}" -gt 0 ] || die "keine Fixtures unter $fixtures"

arbeit="$(mktemp -d)"
trap 'rm -rf "$arbeit"' EXIT

# Die Dateiliste einmal: versioniert und neu, ohne die Fixtures selbst.
(cd "$root" && git ls-files -co --exclude-standard -z | grep -zv '^tools/repo/architecture/fixtures/') >"$arbeit/dateien"

# lauf <id>: baut die Kopie, faehrt das Gate und schreibt das Urteil nach $arbeit/<id>.urteil.
lauf() {
	local id="$1" quelle="$fixtures/$1" kopie="$arbeit/$1/repo" protokoll="$arbeit/$1.log"
	[ -r "$quelle/erwartet" ] || { echo "FEHLT $id: erwartet fehlt" >"$arbeit/$id.urteil"; return; }
	mkdir -p "$kopie/.harness/state"
	(cd "$root" && xargs -0 cp --parents -t "$kopie" <"$arbeit/dateien")
	ln -s "$tools" "$kopie/.harness/state/tools"
	[ ! -d "$quelle/baum" ] || cp -R "$quelle/baum/." "$kopie/"
	[ ! -r "$quelle/aenderung.sh" ] || (cd "$kopie" && bash "$quelle/aenderung.sh")
	local status=0
	bash "$kopie/tools/repo/architecture-check.sh" "$kopie" >"$protokoll" 2>&1 || status=$?
	local soll_exit
	soll_exit="$(sed -n '1s/^exit=//p' "$quelle/erwartet")"
	sed -n '2,$p' "$quelle/erwartet" | grep -v '^$' | sort >"$arbeit/$id.soll" || true
	sed -n 's/^architecture-check: \(FAIL\|PASS\|ERROR\) /\1 /p' "$protokoll" | sort >"$arbeit/$id.ist"
	if [ "$status" = "$soll_exit" ] && cmp -s "$arbeit/$id.soll" "$arbeit/$id.ist"; then
		echo "OK $id (Exit $status)" >"$arbeit/$id.urteil"
	else
		{
			echo "ABWEICHUNG $id: Exit $status, erwartet $soll_exit"
			diff "$arbeit/$id.soll" "$arbeit/$id.ist" | sed 's/^/  /' || true
			echo "  Protokoll (Ende):"
			tail -n 15 "$protokoll" | sed 's/^/    /'
		} >"$arbeit/$id.urteil"
	fi
	rm -rf "${arbeit:?}/${id:?}"
}

for id in "${ids[@]}"; do
	[ -d "$fixtures/$id" ] || die "Fixture $id fehlt unter $fixtures"
	while [ "$(jobs -rp | wc -l)" -ge "$jobs" ]; do wait -n || true; done
	lauf "$id" &
done
wait

fehler=0
for id in "${ids[@]}"; do
	cat "$arbeit/$id.urteil"
	grep -q '^OK ' "$arbeit/$id.urteil" || fehler=1
done
echo "architecture-fixtures: ${#ids[@]} Fixture(s), $([ "$fehler" = 0 ] && echo alle wie erwartet || echo Abweichung)"
exit "$fehler"

#!/usr/bin/env bash
# kante-des-durchstichs.sh — das Gate `make durchstich-kante-check` (SPEC-541; ADR-0101 Nr. 9).
# Aufruf: kante-des-durchstichs.sh [--wurzel <verz>] | --probe
# Gegenstand: die versionierten Dateien, ueber die die Durchstiche Eingaben beziehen (KANTE): jede Build-Datei
# (*.gradle.kts), die Quellen von build-logic, der Quellsatz durchstich der Referenzanwendung samt Ressourcen, ihre
# Compose-Dateien und keycloak/, der Hauptcode von blf-testing, tools/repo/durchstich*.sh, tools/repo/gradle.sh und
# repo.mk. Gesucht wird je Zeile MUSTER: ein Pfad unter src/test, testFixtures oder der Quellsatz test.
# Zusage: Exit 0, wenn jede Fundstelle als Paar aus Pfad und Zeile (ohne Leerraum am Rand) in ERLAUBT steht und jeder
# Eintrag aus ERLAUBT genau so vorkommt. Exit 1 mit `pfad:zeile: durchstich-kante` je weiterer Fundstelle. Exit 2, wenn
# ein Eintrag aus ERLAUBT keine Fundstelle hat, die Wurzel kein git-Baum ist oder ein Aufruf falsch ist.
# --probe faehrt die Faelle in Wegwerf-Baeumen und endet mit 0, wenn jeder mit seinem Exit und seiner Zeile endet.
# Abgrenzung: Der erste Eintrag ist die eine Datei unter src/test, die der Durchstich liest (sie ist von der Ausnahme
# nach ADR-0101 Nr. 9 ausgenommen); die uebrigen richten die Test-Tasks von make test ein, nicht den Durchstich.
# Grenze: Textpruefung der Zeilen. Ein zusammengesetzter Pfad, ein Lesen ueber eine Umgebungsvariable oder eine Datei
# ausserhalb von KANTE faellt nicht auf.
set -euo pipefail
export LC_ALL=C

skript="$(cd "${BASH_SOURCE[0]%/*}" && pwd)/${BASH_SOURCE[0]##*/}"
wurzel="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
KANTE=('*.gradle.kts' 'build-logic/src' 'referenzanwendung/src/durchstich' 'referenzanwendung/compose*.yaml'
	'referenzanwendung/keycloak' 'blf/testing/blf-testing/src/main' 'tools/repo/durchstich*.sh' tools/repo/gradle.sh
	repo.mk)
MUSTER='src/test|testFixtures|sourceSets\.test|sourceSets\["test"\]|getByName\("test"\)|TEST_SOURCE_SET_NAME'
ERLAUBT=(
	$'referenzanwendung/build.gradle.kts\tval signatures = "blf/core/blf-security/src/test/resources/audit-checkpoint-signatures.tsv"'
	$'build-logic/src/main/kotlin/openiam.library.gradle.kts\ttestClassesDirs = sourceSets.test.get().output.classesDirs'
	$'build-logic/src/main/kotlin/openiam.library.gradle.kts\tclasspath = sourceSets.test.get().runtimeClasspath'
	$'build-logic/src/main/kotlin/openiam.stempel.gradle.kts\tif (!sourceSets.getByName("test").allSource.isEmpty) {'
)

die() {
	echo "durchstich-kante: $*" >&2
	exit 2
}

pruefen() {
	local w="$1" pfad nr zeile schluessel befund=0
	git -C "$w" rev-parse --git-dir >/dev/null 2>&1 || die "$w ist kein git-Baum"
	declare -A GESEHEN=() ERLAUBT_MENGE=()
	for schluessel in "${ERLAUBT[@]}"; do ERLAUBT_MENGE[$schluessel]=1; done
	while IFS= read -r -d '' pfad; do
		[ -f "$w/$pfad" ] || continue
		while IFS=: read -r nr zeile; do
			zeile="${zeile#"${zeile%%[![:space:]]*}"}"
			zeile="${zeile%"${zeile##*[![:space:]]}"}"
			schluessel="$pfad"$'\t'"$zeile"
			if [ -n "${ERLAUBT_MENGE[$schluessel]+x}" ]; then
				GESEHEN[$schluessel]=1
			else
				echo "$pfad:$nr: durchstich-kante"
				befund=1
			fi
		done < <(grep -nE -- "$MUSTER" "$w/$pfad" || true)
	done < <(git -C "$w" ls-files -z -- "${KANTE[@]}")
	for schluessel in "${ERLAUBT[@]}"; do
		[ -n "${GESEHEN[$schluessel]+x}" ] || die "Eintrag ohne Fundstelle: ${schluessel/$'\t'/: }"
	done
	[ "$befund" -eq 0 ] || exit 1
	echo "durchstich-kante: keine Datei unter src/test ausser den erlaubten auf der Kante der Durchstiche"
}

# probe: je Fall ein Baum mit den erlaubten Zeilen (Leerraum an beiden Raendern), dazu eine Aenderung; der Fall endet
# mit seinem Exit und seiner Zeile.
probe() {
	local fehler=0
	tmp="$(mktemp -d)"
	trap 'rm -rf "$tmp"' EXIT
	export GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null
	baum() {
		local t="$tmp/$1" eintrag
		mkdir -p "$t"
		git -C "$t" init -q
		for eintrag in "${ERLAUBT[@]}"; do
			mkdir -p "$t/$(dirname "${eintrag%%$'\t'*}")"
			printf '    %s \t\n' "${eintrag#*$'\t'}" >>"$t/${eintrag%%$'\t'*}"
		done
		echo "$t"
	}
	fall() { # fall <name> <exit> <zeile> <baum>
		local rc=0 aus
		aus="$(bash "$skript" --wurzel "$4" 2>&1)" || rc=$?
		if [ "$rc" -ne "$2" ] || ! grep -qF -- "$3" <<<"$aus"; then
			echo "durchstich-kante: Probe $1: Exit $rc, erwartet $2 mit '$3'"
			sed 's/^/  /' <<<"$aus"
			fehler=1
		fi
	}
	zusatz() { # zusatz <baum> <pfad> <zeile>: haengt an und nimmt die Datei auf
		mkdir -p "$1/$(dirname "$2")"
		printf '%s\n' "$3" >>"$1/$2"
		git -C "$1" add -A
	}
	local t
	t="$(baum sauber)" && git -C "$t" add -A && fall sauber 0 "keine Datei unter src/test" "$t"
	t="$(baum build)" && zusatz "$t" referenzanwendung/build.gradle.kts '    from("blf/x/src/test/resources/y.tsv")' &&
		fall build 1 "referenzanwendung/build.gradle.kts:2: durchstich-kante" "$t"
	t="$(baum quelle)" && zusatz "$t" referenzanwendung/src/durchstich/kotlin/X.kt 'val p = Path.of("blf/x/src/test/y")' &&
		fall quelle 1 "referenzanwendung/src/durchstich/kotlin/X.kt:1: durchstich-kante" "$t"
	t="$(baum fixtures)" && zusatz "$t" blf/a/build.gradle.kts 'testImplementation(testFixtures(project(":b")))' &&
		fall fixtures 1 "blf/a/build.gradle.kts:1: durchstich-kante" "$t"
	t="$(baum quellsatz)" && zusatz "$t" blf/a/build.gradle.kts 'from(sourceSets["test"].output)' &&
		fall quellsatz 1 "blf/a/build.gradle.kts:1: durchstich-kante" "$t"
	t="$(baum testing)" && zusatz "$t" blf/testing/blf-testing/src/main/kotlin/T.kt 'val d = "src/test/resources"' &&
		fall testing 1 "blf/testing/blf-testing/src/main/kotlin/T.kt:1: durchstich-kante" "$t"
	t="$(baum skript)" && zusatz "$t" tools/repo/durchstich.sh 'cp blf/x/src/test/y "$work"' &&
		fall skript 1 "tools/repo/durchstich.sh:1: durchstich-kante" "$t"
	t="$(baum compose)" && zusatz "$t" referenzanwendung/compose.yaml '      - ../blf/x/src/test/y:/y:ro' &&
		fall compose 1 "referenzanwendung/compose.yaml:1: durchstich-kante" "$t"
	t="$(baum ausserhalb)" && zusatz "$t" blf/a/src/test/kotlin/U.kt 'val d = "src/test/resources"' &&
		fall ausserhalb 0 "keine Datei unter src/test" "$t"
	t="$(baum veraltet)" && sed -i '/audit-checkpoint-signatures/d' "$t/referenzanwendung/build.gradle.kts" &&
		git -C "$t" add -A && fall veraltet 2 "Eintrag ohne Fundstelle: referenzanwendung/build.gradle.kts" "$t"
	fall kein-baum 2 "ist kein git-Baum" "$tmp"
	[ "$fehler" -eq 0 ] || exit 1
	echo "durchstich-kante: Probe gruen (sauber und ausserhalb Exit 0; Build-Datei, Quellsatz durchstich, testFixtures," \
		"Quellsatz test, blf-testing, Skript, Compose Exit 1; veralteter Eintrag, kein git-Baum Exit 2)"
}

case "${1:-}" in
--probe) [ $# -eq 1 ] || die "Aufruf: kante-des-durchstichs.sh --probe" && probe ;;
--wurzel) [ $# -eq 2 ] || die "Aufruf: kante-des-durchstichs.sh --wurzel <verz>" && pruefen "$2" ;;
"") pruefen "$wurzel" ;;
*) die "Aufruf: kante-des-durchstichs.sh [--wurzel <verz>] | --probe" ;;
esac

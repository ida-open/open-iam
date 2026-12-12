#!/usr/bin/env bash
# umzugsbilanz-fixtures.sh — die Beispiele von umzugsbilanz (SPEC-544 Anm. 11 Nr. 8; ADR-0109 Nr. 8).
# Aufruf: umzugsbilanz-fixtures.sh
# Aufbau: Je Beispiel aus tools/repo/umzugsbilanz/fixtures/beispiele.sh ein gestelltes git-Repository in einem
# Wegwerfverzeichnis, ohne Konfiguration des Rechners; das Gate tools/repo/umzugsbilanz.sh laeuft darin mit eigenem
# Bericht.
# Zusage: Exit 0 genau dann, wenn jedes Beispiel mit seinem Exit endet, die Befundzeilen auf stdout (Zeilen, die weder
# mit `umzugsbilanz:` noch mit Leerzeichen beginnen) genau die Menge seiner Sollbefunde sind, jede genannte Zeile in der
# Ausgabe und in JSON und XML steht, jede ausgeschlossene fehlt, und jeder Grund aus `umzugsbilanz.sh --gruende` in
# mindestens einem roten Beispiel als Sollbefund steht. Exit 1 sonst. Exit 2 bei jedem Abbruch vor dem Ende des Laufs,
# etwa einem gescheiterten Aufbau.
set -euo pipefail
export LC_ALL=C

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
PRUEFER="$root/tools/repo/umzugsbilanz.sh"
PLAN=docs/plan/planning/in-progress/slice-1-umzug.md
fehler=0
WEG="$(mktemp -d)"
# Den Exit 0 oder 1 setzt allein das Ende des Laufs (ende=1); jeder Abbruch davor ist ein Aufbau-Fehler mit Exit 2.
ende=0
trap 'rc=$?; rm -rf "$WEG"; [ "$ende" -eq 1 ] && exit "$rc"; echo "umzugsbilanz-fixtures: Aufbau gescheitert (Exit $rc)" >&2; exit 2' EXIT

unset GIT_DIR GIT_WORK_TREE GIT_INDEX_FILE GIT_PREFIX GIT_OBJECT_DIRECTORY GIT_ALTERNATE_OBJECT_DIRECTORIES
export GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_SYSTEM=/dev/null GIT_CONFIG_NOSYSTEM=1
export GIT_AUTHOR_NAME=beispiel GIT_AUTHOR_EMAIL=beispiel@example.invalid GIT_COMMITTER_NAME=beispiel \
	GIT_COMMITTER_EMAIL=beispiel@example.invalid

# Helfer der Beispiele.
datei() { mkdir -p "$(dirname "$1")"; cat >"$1"; }
# kt <pfad> <klasse> <methode>...: eine Testklasse; eine Methode mit fuehrendem - ist ein fun ohne Annotation.
kt() {
	local pfad="$1" klasse="$2" m
	shift 2
	mkdir -p "$(dirname "$pfad")"
	{
		printf 'package p\n\nimport org.junit.jupiter.api.Test\n\nclass %s {\n' "$klasse"
		for m in "$@"; do
			case "$m" in
			-*) printf '    fun `%s`() {\n    }\n\n' "${m#-}" ;;
			*) printf '    @Test\n    fun `%s`() {\n    }\n\n' "$m" ;;
			esac
		done
		printf '}\n'
	} >"$pfad"
}
# plan [<pfad>]: ein Slice-Plan mit der Tabelle aus stdin unter `### Fall → Ziel`, in §3 (KAPITEL setzt ein anderes
# Kapitel, KOPF eine andere Kopfzeile).
plan() {
	local pfad="${1:-$PLAN}"
	mkdir -p "$(dirname "$pfad")"
	{
		printf '# Slice 1\n\n## 1. Ziel und Abgrenzung\n\nUmzug.\n\n## 3. Plan (vor Code)\n\nText.\n\n'
		[ "${KAPITEL:-3}" = 3 ] || printf '## %s. Anderes\n\n' "$KAPITEL"
		printf '### Fall → Ziel\n\n%s\n|---|---|---|\n' "${KOPF:-| Fall | Ziel | Rest gehalten von |}"
		cat
		printf '\n## 7. Closure-Notiz\n\nText.\n'
	} >"$pfad"
}
commit() { git add -A && git commit -q --allow-empty -m beispiel; }

# vorlage: das Standard-Repository einmal je Lauf (main mit zwei Commits).
vorlage() {
	mkdir -p "$WEG/vorlage"
	cd "$WEG/vorlage"
	git init -q --template= .
	git symbolic-ref HEAD refs/heads/main
	kt a/src/test/kotlin/p/AlphaTest.kt AlphaTest eins zwei
	kt a/src/durchstich/kotlin/p/BetaTest.kt BetaTest drei
	kt b/src/test/kotlin/p/GammaTest.kt GammaTest vier
	kt c/src/test/kotlin/p/GammaTest.kt GammaTest vier
	datei docs/plan/adr/0001-entscheidung.md <<-'MD'
		# ADR-0001: Entscheidung
	MD
	datei docs/plan/planning/README.md <<-'MD'
		# Planung
	MD
	datei docs/plan/planning/open/slice-2-traeger.md <<-'MD'
		# Slice 2

		## 3. Plan (vor Code)

		| Fall | Herkunft |
		|---|---|
		| `AlphaTest` „eins“ | slice-1 |
		| `BetaTest` „drei“ | slice-1 |
		| `AlphaTest` „zwei “ | slice-1 |

		## 4. Trigger

		`GammaTest` „vier“
	MD
	datei docs/plan/planning/done/slice-3-fertig.md <<-'MD'
		# Slice 3

		## 3. Plan (vor Code)

		`BetaTest` „drei“
	MD
	commit
	printf 'zweiter Stand\n' >README.md
	commit
}
# repo: eine Kopie der Vorlage auf dem Zweig arbeit.
repo() {
	rm -rf "$WEG/r"
	cp -R "$WEG/vorlage" "$WEG/r"
	cd "$WEG/r"
	git checkout -q -b arbeit
}
# leeres_repo: ein Repository ohne Commit auf main.
leeres_repo() {
	rm -rf "$WEG/r"
	mkdir -p "$WEG/r"
	cd "$WEG/r"
	git init -q --template= .
	git symbolic-ref HEAD refs/heads/main
}
# klon: ein Klon der Vorlage auf main; mit FLACH=1 flach mit Tiefe 1.
klon() {
	rm -rf "$WEG/r"
	if [ "${FLACH:-0}" = 1 ]; then
		git clone -q --depth 1 "file://$WEG/vorlage" "$WEG/r"
	else
		git clone -q "file://$WEG/vorlage" "$WEG/r"
	fi
	cd "$WEG/r"
}

# Soll eines Beispiels.
soll() { SOLL_EXIT="$1"; }
befund() { SOLL_BEFUNDE+=("$1: $2: $3"); }
zeile() { SOLL_ZEILEN+=("$1"); }
nicht() { SOLL_NICHT+=("$1"); }
json() { SOLL_JSON+=("$1"); }
xml() { SOLL_XML+=("$1"); }

. "$root/tools/repo/umzugsbilanz/fixtures/beispiele.sh"

vorlage
mapfile -t beispiele < <(declare -F | awk '$3 ~ /^b_/ { print $3 }')
[ "${#beispiele[@]}" -gt 0 ] || { echo "umzugsbilanz-fixtures: keine Beispiele" >&2; exit 2; }
declare -A gedeckt=()
for b in "${beispiele[@]}"; do
	SOLL_EXIT="" LAUF_IN=. PRUEFER_LAUF="$PRUEFER"
	SOLL_BEFUNDE=() SOLL_ZEILEN=() SOLL_NICHT=() SOLL_JSON=() SOLL_XML=()
	cd "$WEG"
	"$b"
	[ -n "$SOLL_EXIT" ] || { echo "umzugsbilanz-fixtures: $b nennt keinen Exit" >&2; exit 2; }
	bericht="$WEG/bericht/$b"
	rc=0
	(cd "$LAUF_IN" && bash "$PRUEFER_LAUF" --bericht "$bericht") >"$WEG/aus" 2>"$WEG/fehl" || rc=$?
	name="${b#b_}"
	abweichung=""
	[ "$rc" -eq "$SOLL_EXIT" ] || abweichung="Exit $rc, erwartet $SOLL_EXIT"
	grep -v -e '^umzugsbilanz:' -e '^ ' "$WEG/aus" >"$WEG/ist.roh" || [ $? -eq 1 ] || exit 2
	sort "$WEG/ist.roh" >"$WEG/ist"
	if [ "${#SOLL_BEFUNDE[@]}" -gt 0 ]; then
		printf '%s\n' "${SOLL_BEFUNDE[@]}" | sort >"$WEG/soll"
	else
		: >"$WEG/soll"
	fi
	if ! cmp -s "$WEG/ist" "$WEG/soll"; then
		# diff endet bei einem Unterschied mit Exit 1; die Liste entsteht in einer Datei, nicht in einer Pipe.
		diff "$WEG/soll" "$WEG/ist" >"$WEG/unterschied" || [ $? -eq 1 ] || exit 2
		abweichung="$abweichung${abweichung:+; }Befunde weichen ab (< Soll, > Ist): $(grep '^[<>]' "$WEG/unterschied" | tr '\n' ' ')"
	fi
	for z in ${SOLL_ZEILEN[@]+"${SOLL_ZEILEN[@]}"}; do
		grep -qF -- "$z" "$WEG/aus" "$WEG/fehl" || abweichung="$abweichung${abweichung:+; }ohne die Zeile '$z'"
	done
	for z in ${SOLL_NICHT[@]+"${SOLL_NICHT[@]}"}; do
		! grep -qF -- "$z" "$WEG/aus" "$WEG/fehl" || abweichung="$abweichung${abweichung:+; }mit '$z'"
	done
	for z in ${SOLL_JSON[@]+"${SOLL_JSON[@]}"}; do
		grep -qF -- "$z" "$bericht/umzugsbilanz.json" 2>/dev/null || abweichung="$abweichung${abweichung:+; }JSON ohne '$z'"
	done
	for z in ${SOLL_XML[@]+"${SOLL_XML[@]}"}; do
		grep -qF -- "$z" "$bericht/umzugsbilanz.xml" 2>/dev/null || abweichung="$abweichung${abweichung:+; }XML ohne '$z'"
	done
	if [ -n "$abweichung" ]; then
		echo "umzugsbilanz-fixtures: $name: $abweichung"
		sed 's/^/  /' "$WEG/aus" "$WEG/fehl"
		fehler=1
	elif [ "$SOLL_EXIT" -ne 0 ]; then
		for z in ${SOLL_BEFUNDE[@]+"${SOLL_BEFUNDE[@]}"}; do
			gedeckt["${z##*: }"]=1
		done
	fi
done

# Jeder Grund des Gates hat ein rotes Beispiel, das ihn erwartet.
gruende="$(bash "$PRUEFER" --gruende)" || { echo "umzugsbilanz-fixtures: --gruende scheitert" >&2; exit 2; }
while read -r grund _; do
	[ -n "$grund" ] || continue
	if [ -z "${gedeckt[$grund]+x}" ]; then
		echo "umzugsbilanz-fixtures: der Grund $grund hat kein rotes Beispiel, das ihn erwartet"
		fehler=1
	fi
done <<<"$gruende"

if [ "$fehler" -eq 0 ]; then
	echo "umzugsbilanz-fixtures: ${#beispiele[@]} Beispiele mit Exit, Befundmenge, Zeilen, JSON und XML wie erwartet;" \
		"jeder Grund aus --gruende hat ein rotes Beispiel"
fi
ende=1
exit "$fehler"

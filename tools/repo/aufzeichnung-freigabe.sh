#!/usr/bin/env bash
# aufzeichnung-freigabe.sh — Freigabelauf einer Integrationseinheit: belegt die Auswahl je Testklasse und schreibt die
# Zeile der Einheit in tools/repo/aufzeichnung/freigabe.tsv (ADR-0249, SPEC-542 Anm. 10 Nr. 13 a)).
# Aufruf: aufzeichnung-freigabe.sh <projekt> [<ablage>]; Vorgabe ${XDG_STATE_HOME:-~/.local/state}/open-iam/freigabe/<projekt>
# Arbeitet am Commit HEAD in einem Klon unter <ablage>/<commit>/klon; <ablage> liegt ausserhalb des Arbeitsbaums. Braucht
# einen sauberen Arbeitsbaum, Docker und den Bericht von make contract-test. Schritte:
#   1. Drei Laeufe mit eigener leerer Ablage der Eintraege, zwei in alphabetischer, einer in umgekehrter Folge der
#      Testklassen, und ihr Vergleich (Klassenauswahl reihenfolge). Nennt er Testklassen, die ohne Vorgaengerin zu
#      fahren sind, je einer ein weiterer Lauf mit ihr an erster Stelle, und ein zweiter Vergleich.
#   2. Ein voller Lauf ohne Aufzeichnung, ein erster Lauf mit Auswahl und einer am selben Stand. Der letzte nennt den
#      Anteil der nicht bestimmbaren Gruende; faehrt er eine Testklasse, die ausnahmen.tsv nicht nennt, endet das
#      Skript dort mit Exit 2.
#   3. Je Zeile von tools/repo/aufzeichnung/fehler-<projekt>.tsv ein voller Lauf und einer mit Auswahl. Ist in diesem
#      nichts uebernommen und nennt eine Testklasse nicht die Kennung des Fehlers, endet das Skript mit Exit 2.
#   4. Je Datei <ablage>/aenderungen/<name>.patch, am Commit anwendbar: Zeit eines vollen Laufs und eines mit Auswahl.
#      Gerechnete Zeiten stehen als fertige Zeilen `zeit` in <ablage>/gerechnet.tsv.
# Jeder Lauf mit Auswahl zu 3 und 4 beginnt mit den Eintraegen aus 2. Ein fertiger Schritt steht unter
# <ablage>/<commit>/belege/; ein neuer Aufruf am selben Commit setzt dahinter fort.
# Zusage: schreibt weder stempel/ noch einen Laufnachweis noch die Eintraege des Benutzers. Exit 0 mit geschriebener
# Zeile, 1, wenn ein Beleg fehlt oder abweicht (dann keine Zeile), 2 bei jedem anderen Fehler.
# Kopplung: integration-test.sh (OPENIAM_KLASSENAUSWAHL_MODUS, auswahl.txt), openiam.aufzeichnung.Freigabe (Belege).
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"

die() {
	echo "aufzeichnung-freigabe: $*" >&2
	exit 2
}

[ $# -ge 1 ] && [ $# -le 2 ] && [ -n "$1" ] || die "Aufruf: aufzeichnung-freigabe.sh <projekt> [<ablage>]"
projekt="$1"
verz="$(git -C "$root" ls-files | sed -n "s#^\(\(.*/\)\?$projekt\)/src/integration/compose\.yaml\$#\1#p")"
[ -n "$verz" ] && [ "$(wc -l <<<"$verz")" -eq 1 ] || die "$projekt ist keine Integrationseinheit"
ziel="$(realpath -m "${2:-${XDG_STATE_HOME:-$HOME/.local/state}/open-iam/freigabe/$projekt}")"
case "$ziel/" in "$root"/*) die "die Ablage $ziel liegt im Arbeitsbaum" ;; esac
[ -f "$root/tools/repo/aufzeichnung/fehler-$projekt.tsv" ] || die "tools/repo/aufzeichnung/fehler-$projekt.tsv fehlt"
[ -z "$(git -C "$root" status --porcelain)" ] || die "der Arbeitsbaum ist geaendert"
commit="$(git -C "$root" rev-parse HEAD)"
jdk="$(sed -n 's/^default=//p' "$root/gradle/jvm-targets.properties")"
eigenes="$(sed -n "s/^$projekt=//p" "$root/gradle/jvm-targets.properties")"
kennung="integration-$projekt-jdk${eigenes:-$jdk}"

arbeit="$ziel/$commit"
klon="$arbeit/klon"
belege="$arbeit/belege"
mkdir -p "$belege" "$arbeit/laeufe"

aufsetzen() {
	[ ! -d "$klon" ] || return 0
	rm -rf "$klon.neu"
	cp "$root/build/reports/contract-test/contract-test.json" "$arbeit/" ||
		die "der Bericht der Vertragsfaelle fehlt — make contract-test"
	git clone -q --no-local "$root" "$klon.neu"
	git -C "$klon.neu" checkout -q --detach "$commit"
	printf '/.cache-gradle\n/.harness/state/tools\n' >>"$klon.neu/.git/info/exclude"
	cp -a "$root/.cache-gradle" "$klon.neu/.cache-gradle"
	mkdir -p "$klon.neu/.harness/state"
	ln -s "$(readlink -f "$root/.harness/state/tools")" "$klon.neu/.harness/state/tools"
	mv -T "$klon.neu" "$klon"
}

zuruecksetzen() {
	git -C "$klon" checkout -q -f "$commit" -- .
	git -C "$klon" clean -fdq
	mkdir -p "$klon/build/reports/contract-test"
	cp "$arbeit/contract-test.json" "$klon/build/reports/contract-test/"
}

# lauf <name> <modus> <eintraege|->: ein Lauf der Einheit im Klon; - ist eine eigene Ablage ohne Eintraege. Ausgabe,
# ROT (rote Testklassen, mit Komma) und MS.
lauf() {
	local beginn rc=0 bericht="$klon/build/reports/integration-test/$kennung" junit
	junit="$klon/$verz/build/test-results/integrationTest"
	AUS="$arbeit/laeufe/$1.txt"
	rm -rf "$bericht" "$junit" "$klon/build/aufzeichnung"
	beginn="$(date +%s%3N)"
	OPENIAM_KLASSENAUSWAHL_MODUS="$2" OPENIAM_KLASSENAUSWAHL_ABLAGE="${3/#-/$arbeit/eintraege-ohne}" \
		bash "$klon/tools/repo/integration-test.sh" integration "$projekt" "$kennung" "$verz" >"$AUS" 2>&1 || rc=$?
	MS=$(($(date +%s%3N) - beginn))
	if [ "$2" = aus ]; then
		compgen -G "$junit/*.xml" >/dev/null || die "$1: Exit $rc ohne Ergebnis einer Testklasse, siehe $AUS"
		ROT="$(awk -F'"' '/^<testsuite / && !/ failures="0" errors="0"/ { print $2 }' "$junit"/*.xml | LC_ALL=C sort | paste -sd, -)"
	else
		grep -q '^Auswahl: .* Uebernahme an$' "$bericht/auswahl.txt" 2>/dev/null ||
			die "$1: Exit $rc ohne Auswahl, siehe $AUS"
		cp "$bericht/auswahl.txt" "$arbeit/laeufe/$1.auswahl.txt"
		ROT="$(sed -n 's/^  gelaufen  *\([^ ]*\) FAIL$/\1/p' "$bericht/auswahl.txt" | LC_ALL=C sort | paste -sd, -)"
	fi
	echo "aufzeichnung-freigabe: $1 Exit $rc, $MS ms, rot: ${ROT:--}"
	[ "$rc" -eq 0 ] || [ -n "$ROT" ] || die "$1: Exit $rc ohne rote Testklasse, siehe $AUS"
}
# jede_uebernommen <name>: Im Lauf ohne Aenderung faehrt allein, was ausnahmen.tsv nennt. Sonst belegt kein weiterer Lauf
# etwas: Was ohnehin jede Testklasse faehrt, macht jeden Fehler rot.
jede_uebernommen() {
	local gefahren
	gefahren="$(sed -n 's/^  gelaufen  *\([^ ]*\) .*/\1/p' "$arbeit/laeufe/$1.auswahl.txt" |
		grep -vxF -f <(sed -n '/^#/d; s/\t.*//p' "$klon/tools/repo/aufzeichnung/ausnahmen.tsv") | paste -sd, -)" || true
	[ -z "$gefahren" ] || die "$1: ohne Aenderung gefahren statt uebernommen: $gefahren"
	grep -q '^  uebernommen ' "$arbeit/laeufe/$1.auswahl.txt" || die "$1: keine Testklasse uebernommen"
}
# wirkt_durch <name> <Kennung>: Mit dem Fehler ist mindestens eine Testklasse uebernommen, oder jede gefahrene nennt die
# Kennung des Fehlers als Grund.
wirkt_durch() {
	local fremd
	! grep -q '^  uebernommen ' "$arbeit/laeufe/$1.auswahl.txt" || return 0
	fremd="$(awk -v kennung="$2" '
		/^  gelaufen / { if (klasse != "" && !ja) print klasse; klasse = $2; ja = 0; next }
		/^    / { if ($1 == kennung) ja = 1; next }
		{ if (klasse != "" && !ja) print klasse; klasse = "" }' "$arbeit/laeufe/$1.auswahl.txt" | paste -sd, -)"
	[ -z "$fremd" ] || die "$1: nichts uebernommen, und ohne Grund $2 gefahren: $fremd"
}
gruen() { [ -z "$ROT" ] || die "$1 ist ohne eingebauten Fehler rot: $ROT"; }

# folge <Vorwaerts|Rueckwaerts|Zuerst> [<Testklasse>]: legt im Klon eine Folge der Testklassen fest; Zuerst stellt die
# genannte an die erste Stelle, eine innere mit ihrer aeusseren. Ihr Paket liegt ausserhalb der Projekte, damit die
# Aufzeichnung sie keiner Testklasse zurechnet.
folge() {
	local ordner="$klon/$verz/src/integration"
	mkdir -p "$ordner/kotlin/freigabelauf" "$ordner/resources"
	sed "s/@KLASSE@/${2%%\$*}/" >"$ordner/kotlin/freigabelauf/Folge.kt" <<'KT'
package freigabelauf

import org.junit.jupiter.api.ClassOrderer
import org.junit.jupiter.api.ClassOrdererContext

class Vorwaerts : ClassOrderer {
    override fun orderClasses(context: ClassOrdererContext) =
        context.classDescriptors.sortWith(compareBy { it.testClass.name })
}

class Rueckwaerts : ClassOrderer {
    override fun orderClasses(context: ClassOrdererContext) =
        context.classDescriptors.sortWith(compareByDescending { it.testClass.name })
}

class Zuerst : ClassOrderer {
    override fun orderClasses(context: ClassOrdererContext) =
        context.classDescriptors.sortWith(compareBy({ it.testClass.name != "@KLASSE@" }, { it.testClass.name }))
}
KT
	echo "junit.jupiter.testclass.order.default=freigabelauf.$1" >"$ordner/resources/junit-platform.properties"
}

aufsetzen
# Ab hier kommt alles, was die Freigabe belegt, aus dem Klon: Der Arbeitsbaum darf sich waehrend der Laeufe aendern.
zuruecksetzen
fehlerliste="$arbeit/fehler.tsv"
cp "$klon/tools/repo/aufzeichnung/fehler-$projekt.tsv" "$fehlerliste"

# aufnehmen <name> <folge> [<Testklasse>]: ein voller Lauf in dieser Folge; seine Aufzeichnung liegt unter <name>.
aufnehmen() {
	[ ! -f "$arbeit/$1/fertig" ] || return 0
	rm -rf "${arbeit:?}/$1" "$arbeit/eintraege-folge"
	zuruecksetzen
	folge "$2" "${3:-}"
	lauf "$1" freigabelauf "$arbeit/eintraege-folge"
	gruen "$1"
	cp -R "$klon/build/aufzeichnung/auswahl/$kennung-1" "$arbeit/$1"
	touch "$arbeit/$1/fertig"
}

# vergleichen [<Angabe>]: schreibt reihenfolge.txt; Exit wie Klassenauswahl reihenfolge.
vergleichen() {
	"$java" -cp "$(sed -n 's/^klassenpfad\t//p' "$arbeit/reihenfolge-1/werkzeug")" openiam.aufzeichnung.Klassenauswahl \
		reihenfolge "aufzeichnungen=$arbeit/reihenfolge-1:$arbeit/reihenfolge-2:$arbeit/reihenfolge-3" "$@" \
		>"$arbeit/reihenfolge.txt"
}

if [ ! -f "$belege/reihenfolge" ]; then
	aufnehmen reihenfolge-1 Vorwaerts
	aufnehmen reihenfolge-2 Vorwaerts
	aufnehmen reihenfolge-3 Rueckwaerts
	java="$(sed -n 's/^java\t//p' "$arbeit/reihenfolge-1/werkzeug")/bin/java"
	rc=0 allein=
	vergleichen || rc=$?
	mapfile -t zuerst < <(sed -n 's/^  ohne Vorgaengerin zu fahren: //p' "$arbeit/reihenfolge.txt")
	for klasse in "${zuerst[@]}"; do
		aufnehmen "allein-$klasse" Zuerst "$klasse"
		allein="$allein${allein:+:}$klasse=$arbeit/allein-$klasse"
	done
	if [ -n "$allein" ]; then
		rc=0
		vergleichen "allein=$allein" || rc=$?
	fi
	cat "$arbeit/reihenfolge.txt"
	case "$rc" in
	0) printf 'reihenfolge\tgleich\n' >"$belege/reihenfolge" ;;
	1) printf 'reihenfolge\tabweichend, siehe reihenfolge.txt\n' >"$belege/reihenfolge" ;;
	*) die "der Vergleich der Reihenfolgen scheitert" ;;
	esac
fi

if [ ! -f "$belege/anteil" ]; then
	zuruecksetzen
	lauf voll aus -
	gruen voll
	echo "$MS" >"$arbeit/voll.ms"
	rm -rf "$arbeit/eintraege"
	lauf basis freigabelauf "$arbeit/eintraege"
	gruen basis
	lauf unveraendert freigabelauf "$arbeit/eintraege"
	gruen unveraendert
	jede_uebernommen unveraendert
	zeile="$(sed -n 's/^  nicht bestimmbar: \([0-9]*\) von \([0-9]*\) ms$/anteil\t\1\t\2/p' "$arbeit/laeufe/unveraendert.auswahl.txt")"
	[ -n "$zeile" ] || die "der Lauf unveraendert nennt keinen Anteil"
	printf '%s\n' "$zeile" >"$belege/anteil"
fi

# beide <name>: ein voller Lauf und einer mit Auswahl; setzt ROT_VOLL, MS_VOLL, ROT und MS.
beide() {
	lauf "$1-voll" aus -
	ROT_VOLL="$ROT" MS_VOLL="$MS"
	rm -rf "$arbeit/eintraege-$1"
	cp -R "$arbeit/eintraege" "$arbeit/eintraege-$1"
	lauf "$1-auswahl" freigabelauf "$arbeit/eintraege-$1"
	rm -rf "$arbeit/eintraege-$1"
}

image="$(sed -n 's/^ *image: *//p' "$klon/tools/repo/integration/compose-generator.yaml")"
while IFS=$'\t' read -r name art datei alt neu ddl rest; do
	case "$name" in '' | '#'*) continue ;; esac
	[[ "$name" =~ ^[a-z0-9-]+$ ]] && [ -n "$neu" ] && [ -z "$rest" ] && [[ "$ddl" =~ ^(ja|nein)$ ]] ||
		die "${fehlerliste##*/}: ungueltige Zeile '$name'"
	[ ! -f "$belege/fehler-$name" ] || continue
	zuruecksetzen
	datei="$klon/$datei" alt="$(printf '%b' "$alt" && echo x)"
	alt="${alt%x}"
	if [ "$alt" = "(neu)" ]; then
		[ ! -e "$datei" ] || die "$name: $datei besteht schon"
		mkdir -p "${datei%/*}"
		printf '%b\n' "$neu" >"$datei"
	else
		inhalt="$(cat "$datei" && echo x)"
		inhalt="${inhalt%x}"
		rest="${inhalt#*"$alt"}"
		[ "$rest" != "$inhalt" ] || die "$name: '$alt' steht nicht in $datei"
		[ "${rest#*"$alt"}" = "$rest" ] || die "$name: '$alt' steht mehrfach in $datei"
		printf '%s%b%s' "${inhalt%%"$alt"*}" "$neu" "$rest" >"$datei"
	fi
	if [ "$ddl" = ja ]; then
		bash "$klon/tools/repo/integration-test.sh" ddl-schreiben "$verz" "ableitung:$projekt" "$image" \
			>"$arbeit/laeufe/$name-ddl.txt" 2>&1 || die "$name: das DDL laesst sich nicht ableiten"
	fi
	beide "$name"
	wirkt_durch "$name-auswahl" "$art"
	printf 'fehler\t%s\t%s\t%s\t%s\n' "$name" "$art" "${ROT_VOLL:--}" "${ROT:--}" >"$belege/fehler-$name"
done <"$fehlerliste"

shopt -s nullglob
for patch in "$ziel/aenderungen"/*.patch; do
	name="$(basename "$patch" .patch)"
	[ ! -f "$belege/zeit-$name" ] || continue
	zuruecksetzen
	git -C "$klon" apply "$patch" || die "$patch laesst sich nicht anwenden"
	beide "zeit-$name"
	[ "$ROT" = "$ROT_VOLL" ] || die "$name: mit Auswahl rot '$ROT', voll '$ROT_VOLL'"
	printf 'zeit\t%s\t%s\t%s\tgefahren\n' "$name" "$MS_VOLL" "$MS" >"$belege/zeit-$name"
done

cat "$belege"/* >"$arbeit/belege.tsv"
[ ! -f "$ziel/gerechnet.tsv" ] || cat "$ziel/gerechnet.tsv" >>"$arbeit/belege.tsv"
werkzeug="$arbeit/reihenfolge-1/werkzeug"
zuruecksetzen
regelsatz="$klon/tools/repo/aufzeichnung/integration.regelsatz"
# shellcheck source=tools/repo/klassenauswahl.sh
dateien="$(. "$klon/tools/repo/klassenauswahl.sh" && klassenauswahl_dateien "$regelsatz" | paste -sd:)" ||
	die "die Regeln der Auswahl sind nicht lesbar"
rc=0
"$(sed -n 's/^java\t//p' "$werkzeug")/bin/java" -cp "$(sed -n 's/^klassenpfad\t//p' "$werkzeug")" \
	openiam.aufzeichnung.Klassenauswahl freigeben "ziel=$kennung" "commit=$commit" "belege=$arbeit/belege.tsv" \
	"regelsatz=$regelsatz" "dateien=$dateien" \
	"freigabe=$root/tools/repo/aufzeichnung/freigabe.tsv" || rc=$?
[ "$rc" -eq 0 ] || exit 1
echo "aufzeichnung-freigabe: $kennung freigegeben"

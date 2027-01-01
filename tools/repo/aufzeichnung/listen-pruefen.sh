#!/usr/bin/env bash
# listen-pruefen.sh — haelt je Regelsatz die Liste der Testklassen, die immer fahren, und die der Werte, die je Lauf
# wechseln (ADR-0249, SPEC-080).
# Aufruf: listen-pruefen.sh [--muster] [<regelsatz>...]; ohne Angabe jeder Regelsatz neben diesem Skript.
# Ausnahmen, je Zeile durch Tabulator getrennt: Testklasse, Kennung, Ursache, offener Slice. Eine Testklasse ist
# bekannt, wenn eine Datei unter einem Quellverzeichnis ihres Pakets sie erklaert.
# Wechselnde Werte: Name, Regel (teil, wert, verzeichnis), Muster, Ersatz, Grund. Ein Name ist verwaist, wenn ihn kein
# Skript oder Quelltext nennt; bei `Datei <Pfad>` zaehlt der letzte Teil des Pfads, `*` ist kein Name.
# --muster liest jede Liste wechselnder Werte zusaetzlich mit openiam.aufzeichnung.sonde.Wechselnd, das auch ihre Muster
# prueft; das braucht das gepinnte JDK. Ohne die Angabe laeuft das Skript ohne Build-Werkzeuge.
# LISTEN_WURZEL nennt einen anderen Baum (Probe). Ohne Netz.
# Zusage: Exit 0, wenn jede Zeile gilt; sonst Exit 2 mit Liste, Zeile und Grund.
set -euo pipefail

ort="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
wurzel="${LISTEN_WURZEL:-$(cd "$ort/../../.." && pwd)}"
planung="$wurzel/docs/plan/planning"

die() {
	echo "listen-pruefen: $*" >&2
	exit 2
}

slice_offen() {
	local -a offen fertig
	[[ "$1" =~ ^slice-[0-9]{3,}$ ]] || die "$2: '$1' hat nicht die Form slice-<Nummer>"
	[ -d "$planung" ] || die "$planung ist kein Verzeichnis"
	shopt -s nullglob globstar
	fertig=("$planung"/done/**/"$1"-*.md)
	offen=("$planung"/{open,next,in-progress}/"$1"-*.md)
	shopt -u nullglob globstar
	[ "${#fertig[@]}" -eq 0 ] || die "$2: $1 ist abgeschlossen, die Ausnahme gilt nicht"
	[ "${#offen[@]}" -gt 0 ] || die "$2: der Plan von $1 liegt nicht in open/, next/ oder in-progress/"
}

klasse_bekannt() {
	local paket="${1%.*}" name="${1##*.}" datei
	[[ "$1" =~ ^[A-Za-z0-9_]+(\.[A-Za-z0-9_]+)+$ ]] || return 1
	while IFS= read -r datei; do
		if grep -qE "^[a-z ]*class $name\b" "$datei"; then return 0; fi
	done < <(find "$wurzel" \( -name build -o -name '.*' \) ! -path "$wurzel" -prune -o -type f \
		-path "*/src/*/${paket//.//}/*" \( -name '*.kt' -o -name '*.java' \) -print)
	return 1
}

pruefen() {
	local liste="$1" zeile nummer=0 stelle tabs
	local -a feld
	local -A gesehen=()
	[ -f "$liste" ] || die "$liste fehlt"
	while IFS= read -r zeile || [ -n "$zeile" ]; do
		nummer=$((nummer + 1))
		[[ "$zeile" =~ ^[[:space:]]*(#.*)?$ ]] && continue
		stelle="${liste##*/}:$nummer"
		tabs="${zeile//[!$'\t']/}"
		[ "${#tabs}" -eq 3 ] || die "$stelle: erwartet Testklasse, Kennung, Ursache und Slice"
		mapfile -t feld <<<"${zeile//$'\t'/$'\n'}"
		case "${feld[1]}" in
		NEU | NICHT-BESTANDEN | WECHSELND | UNGUELTIG | KIND-UNVOLLSTAENDIG | DATEI) ;;
		*) die "$stelle: unbekannte Kennung '${feld[1]}'" ;;
		esac
		[[ "${feld[2]}" =~ [^[:space:]] ]] || die "$stelle: ohne Ursache"
		klasse_bekannt "${feld[0]}" || die "$stelle: unbekannte Testklasse ${feld[0]}"
		slice_offen "${feld[3]}" "$stelle"
		[ -z "${gesehen["${feld[0]} ${feld[1]}"]:-}" ] || die "$stelle: doppelte Zeile"
		gesehen["${feld[0]} ${feld[1]}"]=1
	done <"$liste"
}

name_benutzt() {
	local treffer
	treffer="$(grep -rlF --include='*.kt' --include='*.kts' --include='*.java' --include='*.sh' --include='*.yaml' \
		--exclude-dir=build --exclude-dir='.[!.]*' -- "$1" "$wurzel" || true)"
	[ -n "$treffer" ]
}

werte_pruefen() {
	local liste="$1" zeile nummer=0 stelle tabs
	local -a feld
	local -A gesehen=()
	[ -f "$liste" ] || die "$liste fehlt"
	while IFS= read -r zeile || [ -n "$zeile" ]; do
		nummer=$((nummer + 1))
		[[ "$zeile" =~ ^[[:space:]]*(#.*)?$ ]] && continue
		stelle="${liste##*/}:$nummer"
		tabs="${zeile//[!$'\t']/}"
		[ "${#tabs}" -eq 4 ] || die "$stelle: erwartet Name, Regel, Muster, Ersatz und Grund"
		mapfile -t feld <<<"${zeile//$'\t'/$'\n'}"
		case "${feld[1]}" in
		teil | wert | verzeichnis) ;;
		*) die "$stelle: unbekannte Regel '${feld[1]}'" ;;
		esac
		[[ "${feld[2]}" =~ [^[:space:]] ]] || die "$stelle: ohne Muster"
		[[ "${feld[3]}" =~ ^\<[a-z][a-z0-9-]*\>$ ]] || die "$stelle: der Ersatz '${feld[3]}' hat nicht die Form <name>"
		[[ "${feld[4]}" =~ [^[:space:]] ]] || die "$stelle: ohne Grund"
		[ -z "${gesehen["${feld[0]} ${feld[1]} ${feld[2]}"]:-}" ] || die "$stelle: doppelte Zeile"
		gesehen["${feld[0]} ${feld[1]} ${feld[2]}"]=1
		[ "${feld[0]}" != '*' ] || continue
		[[ "${feld[0]}" != "Datei "* ]] || feld[0]="${feld[0]##*[/ ]}"
		name_benutzt "${feld[0]}" || die "$stelle: ${feld[0]} ist verwaist, kein Skript oder Quelltext nennt den Namen"
	done <"$liste"
}

muster_pruefen() {
	local basis tmp rc=0
	basis="$(cd "$ort/../../.." && pwd)"
	[ -x "$basis/.harness/state/tools/jdk21/bin/javac" ] || die "das gepinnte JDK fehlt — ./.viper.sh"
	tmp="$(mktemp -d)" || die "mktemp scheitert"
	"$basis/.harness/state/tools/jdk21/bin/javac" -encoding UTF-8 -d "$tmp" \
		"$basis/build-logic/src/main/java/openiam/aufzeichnung/sonde/Wechselnd.java" "$ort/werte/WerteLesen.java" &&
		"$basis/.harness/state/tools/jdk21/bin/java" -Xshare:auto -cp "$tmp" WerteLesen "$@" || rc=$?
	rm -rf "$tmp"
	[ "$rc" -eq 0 ] || exit 2
}

muster=0
if [ "${1:-}" = --muster ]; then
	muster=1
	shift
fi
werte=()
[ "$#" -gt 0 ] || set -- "$ort"/*.regelsatz
[ -f "$1" ] || die "kein Regelsatz"
for satz in "$@"; do
	name="$(sed -n 's/^ausnahmen\t//p' "$satz")"
	[ -n "$name" ] || die "${satz##*/} nennt keine Liste ausnahmen"
	pruefen "$(dirname "$satz")/$name"
	name="$(sed -n 's/^wechselnd\t//p' "$satz")"
	[ -n "$name" ] || die "${satz##*/} nennt keine Liste wechselnd"
	werte_pruefen "$(dirname "$satz")/$name"
	werte+=("$(dirname "$satz")/$name")
done
[ "$muster" -eq 0 ] || muster_pruefen "${werte[@]}"

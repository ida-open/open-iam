#!/usr/bin/env bash
# listen-pruefen.sh — haelt je Regelsatz die Liste der Testklassen, die immer fahren, und die der Werte, die je Lauf
# wechseln (ADR-0249, SPEC-080).
# Aufruf: listen-pruefen.sh [<regelsatz>...]; ohne Angabe jeder Regelsatz neben diesem Skript.
# Ausnahmen, je Zeile durch Tabulator getrennt: Testklasse, Kennung, Ursache, offener Slice. Eine Testklasse ist
# bekannt, wenn eine Datei unter einem Quellverzeichnis ihres Pakets sie erklaert.
# Wechselnde Werte: Name, Regel (gesetzt, adresse, pfade, nichts), Grund. Ein Name ist verwaist, wenn ihn weder ein
# Build-Skript noch ein Skript unter tools/ noch ein Quelltext nennt.
# LISTEN_WURZEL nennt einen anderen Baum (Probe). Ohne Build und ohne Netz.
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
		[ "${#tabs}" -eq 2 ] || die "$stelle: erwartet Name, Regel und Grund"
		mapfile -t feld <<<"${zeile//$'\t'/$'\n'}"
		case "${feld[1]}" in
		gesetzt | adresse | pfade | nichts) ;;
		*) die "$stelle: unbekannte Regel '${feld[1]}'" ;;
		esac
		[[ "${feld[2]}" =~ [^[:space:]] ]] || die "$stelle: ohne Grund"
		[ -z "${gesehen["${feld[0]}"]:-}" ] || die "$stelle: doppelte Zeile"
		gesehen["${feld[0]}"]=1
		name_benutzt "${feld[0]}" || die "$stelle: ${feld[0]} ist verwaist, kein Skript oder Quelltext nennt den Namen"
	done <"$liste"
}

[ "$#" -gt 0 ] || set -- "$ort"/*.regelsatz
[ -f "$1" ] || die "kein Regelsatz"
for satz in "$@"; do
	name="$(sed -n 's/^ausnahmen\t//p' "$satz")"
	[ -n "$name" ] || die "${satz##*/} nennt keine Liste ausnahmen"
	pruefen "$(dirname "$satz")/$name"
	name="$(sed -n 's/^wechselnd\t//p' "$satz")"
	[ -n "$name" ] || die "${satz##*/} nennt keine Liste wechselnd"
	werte_pruefen "$(dirname "$satz")/$name"
done

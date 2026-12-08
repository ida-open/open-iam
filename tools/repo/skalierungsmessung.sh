#!/usr/bin/env bash
# skalierungsmessung.sh — Skalierungsmessung der Neuberechnung (SPEC-203 Nr. 2) mit einem und zwei Worker-Replikaten.
# Aufruf: skalierungsmessung.sh <protokolldatei> [auftraege] [laeufe]
#   Vorgaben: 10000 Auftraege, 5 Laeufe je Konfiguration. Die Replikate laufen auf der Grundeinstellung der
#   Basiskomposition; das Protokoll nennt je Lauf Faeden, Uebernahme und Vorrat der Verbindungen (SPEC-203 Nr. 2 e)).
#   <protokolldatei>.rechte.csv enthaelt je Lauf und Replikat Rechtezaehler-Versuche samt Commit-Zeitpunkten
#   und Commit-Kennzeichen.
# Zusage: baut den Klassenpfad ohne Netz (gradle.sh messung) und startet Datenbank, Replikate und Steuerung aus
# referenzanwendung/compose-messung.yaml im internen Netz. Der Bestand entsteht einmal ueber die Ports; je Lauf
# folgen abwechselnd einer mit einem und einer mit zwei Replikaten, jeder auf einer frischen Kopie des Bestands,
# danach die Gegenprobe der Pruefung und die Auswertung. Das Protokoll nennt Commit, Rechner, Images, jede Zuteilung,
# fremde Container, Last und Auslastung jedes Kerns je Lauf. Die Umgebung wird beim Ende entfernt, samt Volume, auch
# nach einem Fehler; Projektname je Aufruf.
# Kerne: MESSUNG_KERNE (Vorgabe 1,2,3) fuer Datenbank und Replikate, MESSUNG_KERN_STEUERUNG (Vorgabe 4).
# Exit 0: jeder Lauf ohne Befund und jede Gegenprobe richtig; Exit 1: ein Lauf mit Befund oder eine Gegenprobe falsch;
# Exit 2: nicht ausfuehrbar. Die Quote laesst den Aufruf nicht scheitern, sie steht in der Auswertung.
# Grenze: Ein Image, das lokal fehlt, holt Compose beim Start aus dem Netz; die Messung selbst laeuft im internen Netz.
set -Eeuo pipefail

# Der Aufruf nennt das Skript mit Verzeichnisanteil.
root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"

die() {
	echo "skalierungsmessung: $*" >&2
	exit 2
}

protokoll="${1:-}"
[ -n "$protokoll" ] || die "Aufruf: skalierungsmessung.sh <protokolldatei> [auftraege] [laeufe]"
rechte_csv="$protokoll.rechte.csv"
anzahl="${2:-10000}"
laeufe="${3:-5}"
case "$anzahl$laeufe" in *[!0-9]*) die "auftraege und laeufe sind ganze Zahlen" ;; esac

export MESSUNG_KERNE="${MESSUNG_KERNE:-1,2,3}"
export MESSUNG_KERN_STEUERUNG="${MESSUNG_KERN_STEUERUNG:-4}"
export MESSUNG_NUTZER
MESSUNG_NUTZER="$(id -u):$(id -g)"
export MESSUNG_KLASSENPFAD="$root/referenzanwendung/build/messung/lib"
export MESSUNG_ARBEIT
MESSUNG_ARBEIT="$(mktemp -d)" || die "mktemp scheitert"
project="openiam-messung-$$-$RANDOM"
compose=(docker compose --progress quiet -p "$project" --profile lauf -f "$root/referenzanwendung/compose-messung.yaml")

cleanup() {
	"${compose[@]}" down -v --remove-orphans >/dev/null 2>&1 || true
	rm -rf "$MESSUNG_ARBEIT"
}
trap cleanup EXIT

# Je Kern: belegt (user, nice, system, irq, softirq), gestohlen (steal) und gesamt aus /proc/stat.
kerne_stand() {
	awk '/^cpu[0-9]/ { print $1, $2 + $3 + $4 + $7 + $8, $9, $2 + $3 + $4 + $5 + $6 + $7 + $8 + $9 }' /proc/stat
}

# Auslastung je Kern zwischen zwei Staenden, in Prozent der Zeitspanne.
auslastung() {
	awk 'NR == FNR { b[$1] = $2; s[$1] = $3; t[$1] = $4; next }
		{ d = $4 - t[$1]; if (d > 0) printf " %s=%.0f%%", $1, 100 * ($2 - b[$1]) / d;
		  if (d > 0 && $3 > s[$1]) printf "(steal %.0f%%)", 100 * ($3 - s[$1]) / d }
		END { print "" }' "$1" "$2"
}

fremde_container() {
	docker ps --format '{{.Names}}' | awk -v p="$project" 'index($0, p) != 1 { n++; l = l " " $0 } END { print n + 0 l }'
}

steuerung() {
	"${compose[@]}" run --rm -T steuerung "$@"
}

zuteilung() {
	docker inspect -f '{{.Name}} image={{.Config.Image}} cpuset={{.HostConfig.CpusetCpus}} speicher={{.HostConfig.Memory}}' "$@"
}

status=0

# Die Spalten kommen aus Ausleihe.KOPF. Zeitpunkte sind monotone Nanosekunden, 0 bezeichnet einen ausgebliebenen Schritt.
rechte_exportieren() {
	local name="$1" signal="$2"
	awk -F, -v lauf="$name" '
		FNR == 1 {
			delete spalte
			for (i = 1; i <= NF; i++) spalte[$i] = i
			if (!("rechte_modus" in spalte && "rechte_angefragt" in spalte && "rechte_erhalten" in spalte &&
			      "replikat" in spalte && "art" in spalte && "commit_beginn" in spalte &&
			      "commit_ende" in spalte && "festgeschrieben" in spalte)) exit 2
			next
		}
		$(spalte["rechte_modus"]) != "" {
			print lauf, $(spalte["replikat"]), $(spalte["art"]), $(spalte["rechte_modus"]),
			      $(spalte["rechte_angefragt"]), $(spalte["rechte_erhalten"]),
			      $(spalte["commit_beginn"]), $(spalte["commit_ende"]), $(spalte["festgeschrieben"])
		}' OFS=, "$signal"/ausleihen-*.csv >>"$rechte_csv"
}

# lauf <wiederholung> <replikate>
lauf() {
	local name="lauf$1-r$2" signal="$MESSUNG_ARBEIT/signal/lauf$1-r$2" ids=() id r rc=0
	steuerung vorbereiten bestand lauf || die "Kopie des Bestands fuer $name gescheitert"
	mkdir -p "$signal"
	for ((r = 1; r <= $2; r++)); do
		id="$("${compose[@]}" run -d --rm -T -e MESSUNG_REPLIKAT="$r" \
			-e MESSUNG_SIGNAL="/arbeit/signal/$name" replikat)" || die "Replikat $r fuer $name startet nicht"
		ids+=("$id")
	done
	echo "ZUTEILUNG $name:"
	zuteilung "${ids[@]}" | sed 's/^/  /'
	echo "FREMDE_CONTAINER $(fremde_container)"
	echo "LAST_VOR $(</proc/loadavg)"
	kerne_stand >"$MESSUNG_ARBEIT/vor"
	steuerung messen lauf "$name" "$2" "$anzahl" "/arbeit/signal/$name" || rc=$?
	kerne_stand >"$MESSUNG_ARBEIT/nach"
	echo "LAST_NACH $(</proc/loadavg)"
	echo "AUSLASTUNG$(auslastung "$MESSUNG_ARBEIT/vor" "$MESSUNG_ARBEIT/nach")"
	# Ein Replikat endet nach seiner Datei fertig-<n>; ein schon entfernter Container ist kein Fehler.
	docker wait "${ids[@]}" >/dev/null 2>&1 || true
	case "$rc" in
	0|1) rechte_exportieren "$name" "$signal" || die "Rechtezaehler-Versuche fuer $name nicht exportierbar" ;;
	*) die "Lauf $name nicht ausfuehrbar (Exit $rc)" ;;
	esac
	rm -rf "$signal"
	if [ "$rc" -eq 1 ]; then status=1; fi
}

haupt() {
	printf '%s\n' lauf,replikat,art,rechte_modus,rechte_angefragt,rechte_erhalten,commit_beginn,commit_ende,festgeschrieben \
		>"$rechte_csv"
	echo "RECHTE_CSV $rechte_csv"
	echo "SKALIERUNGSMESSUNG SPEC-203 Nr. 2: auftraege=$anzahl laeufe=$laeufe"
	echo "DATUM $(TZ=UTC printf '%(%Y-%m-%dT%H:%M:%SZ)T' -1)"
	echo "COMMIT $(git -C "$root" rev-parse HEAD)$(git -C "$root" diff --quiet HEAD -- referenzanwendung tools/repo blf iam ||
		echo ' (Arbeitsbaum geaendert)')"
	echo "RECHNER $(grep -m1 '^model name' /proc/cpuinfo | sed 's/.*: //'), $(grep -c '^processor' /proc/cpuinfo) vCPU," \
		"$(awk '/^MemTotal/ { printf "%.1f GB", $2 / 1048576 }' /proc/meminfo), Kernel $(uname -r)"
	echo "KERNE anwendung_und_datenbank=$MESSUNG_KERNE steuerung=$MESSUNG_KERN_STEUERUNG"
	echo "FREMDE_CONTAINER $(fremde_container)"
	echo "LAST $(</proc/loadavg)"

	echo "BAU gradle.sh messung (ohne Netz)"
	bash "$root/tools/repo/gradle.sh" messung >"$MESSUNG_ARBEIT/bau.txt" 2>&1 || {
		tail -n 40 "$MESSUNG_ARBEIT/bau.txt" >&2
		die "Bau gescheitert"
	}
	echo "KLASSENPFAD $(cd "$MESSUNG_KLASSENPFAD" && printf "%s " ./*.jar)"
	bash "$root/tools/repo/durchstich-schema.sh" "$MESSUNG_ARBEIT" >/dev/null || die "Schemaerzeugung gescheitert"

	"${compose[@]}" up -d --wait postgres >/dev/null 2>&1 || die "Datenbank startet nicht"
	echo "ZUTEILUNG datenbank:"
	zuteilung "$("${compose[@]}" ps -q postgres)" | sed 's/^/  /'
	echo "NETZ $(docker network inspect -f '{{.Name}} internal={{.Internal}}' "${project}_messung")"
	steuerung umgebung || die "Umgebung der Datenbank nicht lesbar"
	steuerung laden bestand "$anzahl" || die "Laden gescheitert"

	local i
	for ((i = 1; i <= laeufe; i++)); do
		lauf "$i" 1
		lauf "$i" 2
	done

	local rc=0
	steuerung gegenprobe lauf "$anzahl" || rc=$?
	case "$rc" in
	0) ;;
	1) status=1 ;;
	*) die "Gegenprobe nicht ausfuehrbar (Exit $rc)" ;;
	esac
	steuerung auswerten || die "Auswertung gescheitert"
	echo "ENDE $(TZ=UTC printf '%(%Y-%m-%dT%H:%M:%SZ)T' -1) status=$status"
	exit "$status"
}

# Das Protokoll erhaelt jede Zeile, auch die Fehlerausgabe. haupt laeuft als Glied der Pipe in einer Subshell; dort
# beendet jeder unbehandelte Fehler sie mit Exit 2 (ERR-Falle, auch in den Funktionen), und mit pipefail ist ihr
# Exit-Code der des Aufrufs.
haupt_mit_falle() {
	trap 'exit 2' ERR
	haupt
}
haupt_mit_falle 2>&1 | awk -v f="$protokoll" '{ print; print > f; fflush(); fflush(f) }'

#!/usr/bin/env bash
# Skalierungsmessung (SPEC-203 Nr. 2) der produktiven Profile A (SHARED) und B (ADVANCE).
# Je Bestand ein und zwei Replikate abwechselnd auf Kopien desselben über Driving Ports erzeugten Stands.
# Das Protokoll und seine CSV-/TSV-Dateien bleiben auch bei Befund oder Abbruch erhalten.
# Exit 0: gültiges Raster ohne Befund. Exit 1: fachlicher Befund, Gegenprobe oder A-Quote.
# Exit 2: unvollständiger oder nicht ausführbarer Lauf. Images kommen aus dem gepinnten Compose-Setup.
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
katalog_csv="$protokoll.katalog.csv"
laeufe_tsv="$protokoll.laeufe.tsv"
anzahl="${2:-10000}"
laeufe="${3:-5}"
diagnose="${MESSUNG_DIAGNOSE:-aus}"
marken="$protokoll.marken"
[[ "$diagnose" == aus || "$diagnose" == an || "$diagnose" == sperren || "$diagnose" == vorprobe || "$diagnose" == einrichtungsfehler ]] || die "MESSUNG_DIAGNOSE erlaubt aus, an, sperren, vorprobe oder einrichtungsfehler"
[[ "$anzahl" =~ ^[1-9][0-9]*$ && "$laeufe" =~ ^[1-9][0-9]*$ ]] || die "auftraege und laeufe sind positive ganze Zahlen"

export MESSUNG_KERNE="${MESSUNG_KERNE:-1,2,3}"
export MESSUNG_KERN_STEUERUNG="${MESSUNG_KERN_STEUERUNG:-4}"
export MESSUNG_NUTZER
MESSUNG_NUTZER="$(id -u):$(id -g)"
export MESSUNG_KLASSENPFAD="$root/referenzanwendung/build/messung/lib"
export MESSUNG_KERN_ARCHIV="${MESSUNG_KERN_ARCHIV:-5}"
export MESSUNG_HILFSPFAD="$root/referenzanwendung/build/messhilfe/lib"
export MESSUNG_ARBEIT="" MESSUNG_PRIVAT=""
project=""
lauf_pid=""
source "$root/tools/repo/messbelege.sh"
source "$root/tools/repo/messarchiv.sh"
source "$root/tools/repo/messarchiv-ausgaben.sh"
umask 077

cleanup() {
    local rc=$? fehler=0 id container prueffehler=0
    trap - EXIT
    trap '' INT TERM
    if [[ -n "$lauf_pid" ]]; then
        kill -TERM -- "-$lauf_pid" 2>/dev/null || true
        wait "$lauf_pid" 2>/dev/null || true
    fi
    if [[ -n "$MESSUNG_ARBEIT" && -f "$MESSUNG_ARBEIT/ergebnisse.tsv" ]]; then
        cp -- "$MESSUNG_ARBEIT/ergebnisse.tsv" "$laeufe_tsv" || fehler=1
    fi
    if [[ -n "$MESSUNG_PRIVAT" && -f "$MESSUNG_PRIVAT/setup/pruefmuster" ]]; then
        local pruefung=PASS
        messarchiv_ausgaben_pruefen || { pruefung=FAIL; prueffehler=1; }
        echo "ARCHIV pruefung=ausgaben ergebnis=$pruefung"
        echo "ARCHIV pruefung=ausgaben ergebnis=$pruefung" >> "$protokoll" || fehler=1
    fi
    if [[ -n ${project:-} ]]; then
        container="$(docker ps -aq --filter "label=com.docker.compose.project=$project" \
            --filter "label=com.docker.compose.oneoff=True")" || fehler=1
        for id in $container; do docker rm -f "$id" >/dev/null 2>&1 || fehler=1; done
        "${compose[@]}" down -v --remove-orphans >/dev/null 2>&1 || fehler=1
    fi
    if [[ -n "$MESSUNG_ARBEIT" ]]; then rm -rf -- "$MESSUNG_ARBEIT" || fehler=1; fi
    if [[ -n "$MESSUNG_PRIVAT" ]]; then rm -rf -- "$MESSUNG_PRIVAT" || fehler=1; fi
    messbelege_freigeben || fehler=1
    if (( fehler )); then echo "Abbau unvollständig projekt=${project:-unzugeteilt}" >&2; exit 2; fi
    if (( prueffehler )); then exit 2; fi
    exit "$rc"
}
trap cleanup EXIT
trap 'exit 2' INT TERM
messbelege_reservieren "$protokoll" || die "Belegmenge nicht verfügbar"
messarchiv_kerne || die "Ein eigener gültiger Kern für das Archiv ist erforderlich"
mkdir -p -- "$(dirname -- "$protokoll")" || die "Belegverzeichnis fehlt"
MESSUNG_ARBEIT="$(mktemp -d)" || die "Arbeitsverzeichnis fehlt"
MESSUNG_PRIVAT="$(mktemp -d)" || die "Privates Verzeichnis fehlt"
mkdir -m 700 -- "$MESSUNG_PRIVAT"/{server,client,setup} "$MESSUNG_PRIVAT/setup/leer" "$MESSUNG_PRIVAT/setup/ddl"
project="openiam-messung-$UID-$$-${MESSUNG_PRIVAT##*.}"
project="${project,,}"
compose=(docker compose --progress quiet -p "$project" --profile lauf -f "$root/referenzanwendung/compose-messung.yaml"
    -f "$root/referenzanwendung/compose-messung-identity.yaml")
steuerungsdienst=steuerung-a
replikatdienst=replikat-a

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

zuteilung() {
	docker inspect -f '{{.Name}} image={{.Config.Image}} cpuset={{.HostConfig.CpusetCpus}} speicher={{.HostConfig.Memory}}' "$@"
}

steuerung() {
	local id rc
	id="$("${compose[@]}" run -d -T "$steuerungsdienst" "$@")" || die "Steuerung $1 startet nicht"
	echo "ZUTEILUNG steuerung schritt=$1"
	zuteilung "$id" | sed 's/^/  /' || die "Zuteilung der Steuerung $1 fehlt"
	docker logs -f "$id" || die "Ausgabe der Steuerung $1 fehlt"
	rc="$(docker wait "$id")" || die "Exit der Steuerung $1 fehlt"
	docker rm "$id" >/dev/null || die "Steuerung $1 nicht abgebaut"
	if [[ "$rc" == 0 && "$1" == vorbereiten && "$steuerungsdienst" == steuerung-a ]]; then
        messarchiv_schritt lookup-fachkopie messarchiv_lookup replikat-a
    fi
    return "$rc"
}

status=0

# Übernimmt jede Rohzeile einschließlich Ausleihen, Claims, Commit und Rollback ohne Sperrmarker.
exportieren() {
	local name="$1" dir="$2" paar="$3" konfiguration="$4" profil="$5"
	local datei io
	for io in ausleihen katalog; do
		local ziel="$rechte_csv" kopf
		if [ "$io" = katalog ]; then ziel="$katalog_csv"; fi
		for datei in "$dir"/"$io"-*.csv; do
			[ -f "$datei" ] || continue
			read -r kopf <"$datei"
			if [ ! -s "$ziel" ]; then
				printf 'lauf,profil,paar,replikate,%s\n' "$kopf" >"$ziel"
			fi
			[ "$(head -n1 "$ziel")" = "lauf,profil,paar,replikate,$kopf" ] || die "CSV-Kopf in $name"
			awk -v prefix="$name,$profil,$paar,$konfiguration," 'NR > 1 {print prefix $0}' "$datei" >>"$ziel"
		done
	done
}

diagnose_export() {
	local signal="$1" ziel="$2" datei
	mkdir "$ziel"
	for datei in "$signal"/zeit.tsv "$signal"/aufnahme/marker-*.{jfr,manifest,tsv}; do
		[ -f "$datei" ] || continue
		cp "$datei" "$ziel/"
	done
}

lauf() {
	local profil="$1" komposition="$2" paar="$3" konfiguration="$4" modus="${5:-}"
	local name="$profil-lauf$paar-r$konfiguration" ids=() opts=() id r rc=0 worker_rc
	[ -z "$modus" ] || name="$name-$modus"
	local signal="$MESSUNG_ARBEIT/signal/$name"
	if [ "$modus" = an ]; then
		opts=(-e "MESSUNG_MARKEN_LAUF=$name")
		mkdir -p "$signal/aufnahme"
	fi
	steuerung vorbereiten "bestand_${profil,,}" lauf || die "Kopie des Bestands fuer $name gescheitert"
	mkdir -p "$signal"
	for ((r = 1; r <= konfiguration; r++)); do
		id="$("${compose[@]}" run -d -T -e MESSUNG_REPLIKAT="$r" -e MESSUNG_PROFIL="$komposition" \
			-e MESSUNG_SIGNAL="/arbeit/signal/$name" "${opts[@]}" "$replikatdienst")" || die "Replikat $r fuer $name startet nicht"
		ids+=("$id")
	done
	echo "ZUTEILUNG $name"
	zuteilung "${ids[@]}" | sed 's/^/  /'
	echo "FREMDE_CONTAINER $(fremde_container)"
	echo "LAST_VOR $(</proc/loadavg)"
	kerne_stand >"$MESSUNG_ARBEIT/vor"
	steuerung messen "$profil" "$paar" "$konfiguration" "$anzahl" lauf "/arbeit/signal/$name" ${modus:+"$modus"} || rc=$?
	kerne_stand >"$MESSUNG_ARBEIT/nach"
	echo "LAST_NACH $(</proc/loadavg)"
	echo "AUSLASTUNG$(auslastung "$MESSUNG_ARBEIT/vor" "$MESSUNG_ARBEIT/nach")"
	exportieren "$name" "$signal" "$paar" "$konfiguration" "$profil"
	if [ -n "$modus" ]; then diagnose_export "$signal" "$marken/$name"; fi
	for id in "${ids[@]}"; do
		docker logs "$id"
		if [ "$rc" -le 1 ]; then
			worker_rc="$(docker wait "$id")"
			[ "$worker_rc" -eq 0 ] || rc=2
		fi
	done
	echo "LAUF_EXIT $name $rc"
	case "$rc" in
		0|1) docker rm "${ids[@]}" >/dev/null ;;
		*) die "Lauf $name nicht ausfuehrbar (Exit $rc)" ;;
	esac
	[ "$rc" -eq 0 ] || status=1
}

profil_laden() {
	local profil="$1" komposition="$2" kommando="$3"
	if [[ "$profil" == B ]]; then steuerungsdienst=steuerung; replikatdienst=replikat; fi
	bash "$root/tools/repo/durchstich-schema.sh" "$MESSUNG_ARBEIT" "$komposition" >"$MESSUNG_ARBEIT/schema-image"
	echo "SCHEMA profil=$profil erzeuger=$(<"$MESSUNG_ARBEIT/schema-image") sha256=$(sha256sum "$MESSUNG_ARBEIT/schema.yaml" | cut -d' ' -f1)"
	steuerung "$kommando" "bestand_${profil,,}" "$anzahl" || die "Laden von Profil $profil gescheitert"
}

diagnose_laeufe() {
	local paar
	mkdir "$marken" || die "Neues Belegverzeichnis $marken erforderlich"
	profil_laden A legacy laden
	for paar in 1 2 3; do
		if [ "$paar" = 2 ]; then
			lauf A legacy "$paar" 2 an
			lauf A legacy "$paar" 2 aus
		else
			lauf A legacy "$paar" 2 aus
			lauf A legacy "$paar" 2 an
		fi
	done
	profil_laden B modell modell-laden
	lauf B modell 1 2 an
	if [ "$status" -eq 0 ]; then
		steuerung diagnose-auswerten "/arbeit/signal" || die "Diagnosepaare unvollständig oder nicht gleichwertig"
	fi
}

haupt() {
	: >"$rechte_csv"
	: >"$katalog_csv"
	rm -f "$laeufe_tsv"
	echo "RECHTE_CSV $rechte_csv"
	echo "KATALOG_CSV $katalog_csv"
	echo "LAEUFE_TSV $laeufe_tsv"
	if [ "$diagnose" = an ]; then
		echo "DIAGNOSEMESSUNG SPEC-203 Nr. 2: auftraege=$anzahl paare_A=3 markenprobe_B=1"
	elif [ "$diagnose" = sperren ] || [ "$diagnose" = vorprobe ]; then
		echo "DIAGNOSE $diagnose außerhalb der Lastmessung"
	else
		echo "SKALIERUNGSMESSUNG SPEC-203 Nr. 2: auftraege=$anzahl paare_je_profil=$laeufe"
	fi
	echo "DATUM $(TZ=UTC printf '%(%Y-%m-%dT%H:%M:%SZ)T' -1)"
	echo "COMMIT $(git -C "$root" rev-parse HEAD)$(git -C "$root" diff --quiet HEAD -- referenzanwendung tools/repo blf iam ||
		echo ' (Arbeitsbaum geaendert)')"
	echo "RECHNER $(grep -m1 '^model name' /proc/cpuinfo | sed 's/.*: //'), $(grep -c '^processor' /proc/cpuinfo) vCPU," \
		"$(awk '/^MemTotal/ { printf "%.1f GB", $2 / 1048576 }' /proc/meminfo), Kernel $(uname -r)"
	echo "HOST $(uname -n)"
	echo "KERNE anwendung_und_datenbank=$MESSUNG_KERNE steuerung=$MESSUNG_KERN_STEUERUNG archiv=$MESSUNG_KERN_ARCHIV"
	echo "FREMDE_CONTAINER $(fremde_container)"
	echo "LAST $(</proc/loadavg)"

	echo "BAU gradle.sh messung (ohne Netz)"
	bash "$root/tools/repo/gradle.sh" messung >"$MESSUNG_ARBEIT/bau.txt" 2>&1 || {
		tail -n 40 "$MESSUNG_ARBEIT/bau.txt" >&2
		die "Bau gescheitert"
	}
	echo "KLASSENPFAD $(cd "$MESSUNG_KLASSENPFAD" && printf "%s " ./*.jar)"
	"${compose[@]}" up -d --wait postgres >/dev/null 2>&1 || die "Datenbank startet nicht"
	echo "ZUTEILUNG datenbank"
	zuteilung "$("${compose[@]}" ps -q postgres)" | sed 's/^/  /'
	echo "NETZ $(docker network inspect -f '{{.Name}} internal={{.Internal}}' "${project}_messung")"
	messarchiv_starten
	steuerung umgebung || die "Umgebung der Datenbank nicht lesbar"

	if [ "$diagnose" = vorprobe ]; then
		source "$root/tools/repo/skalierungsmessung-vorprobe.sh"
		diag_vorprobe
		echo "MARKENVORPROBE_EXIT 0"
		exit 0
	fi
	if [ "$diagnose" = sperren ]; then
		mkdir "$marken" "$MESSUNG_ARBEIT/sperrprobe" || die "Neues Belegverzeichnis $marken erforderlich"
		bash "$root/tools/repo/durchstich-schema.sh" "$MESSUNG_ARBEIT" legacy
		steuerung laden lauf 1 || die "Sperrfixture fehlt"
		local sperr_rc=0
		steuerung sperrprobe lauf /arbeit/sperrprobe || sperr_rc=$?
		local datei
		for datei in "$MESSUNG_ARBEIT"/sperrprobe/{marker-1.jfr,marker-1.manifest,postgresql-sperren.tsv}; do
			[ ! -f "$datei" ] || cp "$datei" "$marken/"
		done
		echo "SPERRENPROBE_EXIT $sperr_rc"
		exit "$sperr_rc"
	fi
	if [ "$diagnose" = an ]; then
		diagnose_laeufe
		echo "ENDE $(TZ=UTC printf '%(%Y-%m-%dT%H:%M:%SZ)T' -1) status=$status"
		exit "$status"
	fi

	local p komposition i rc
	for p in A B; do
		case "$p" in
			A) komposition=legacy; profil_laden A legacy laden ;;
			B) komposition=modell; profil_laden B modell modell-laden ;;
		esac
		for ((i = 1; i <= laeufe; i++)); do
			lauf "$p" "$komposition" "$i" 1
			lauf "$p" "$komposition" "$i" 2
		done
		rc=0
		steuerung gegenprobe "$p" "bestand_${p,,}" lauf "$anzahl" || rc=$?
		case "$rc" in
			0) ;;
			1) status=1 ;;
			*) die "Gegenprobe $p nicht ausfuehrbar (Exit $rc)" ;;
		esac
	done
	rc=0
	steuerung auswerten "$anzahl" "$laeufe" || rc=$?
	case "$rc" in
		0) ;;
		1) status=1 ;;
		*) die "Auswertung nicht ausfuehrbar (Exit $rc)" ;;
	esac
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
set -m
(set +m; haupt_mit_falle 2>&1 | awk -v f="$protokoll" '{ print; print > f; fflush(); fflush(f) }') &
lauf_pid=$!
set +m
lauf_rc=0
wait "$lauf_pid" || lauf_rc=$?
lauf_pid=""
exit "$lauf_rc"

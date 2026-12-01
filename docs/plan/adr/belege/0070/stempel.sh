#!/usr/bin/env bash
# stempel.sh — Probe zu ADR-0070: Pruefeinheiten, Eingangs-Hash und Stempel nach den Nummern 2, 4, 6 und 7 der ADR.
# Aufruf: stempel.sh [-C wurzel] einheiten
#         stempel.sh [-C wurzel] hash <einheit>
#         stempel.sh [-C wurzel] dateien <einheit>       Eingangsdateien: Modus, SHA-256, Pfad
#         stempel.sh [-C wurzel] hashes                  je Einheit: Kennung und Hash
#         stempel.sh [-C wurzel] task <einheit>          Gradle-Task einer Test-Einheit
#         stempel.sh [-C wurzel] schreibe <einheit> <verzeichnis>
#         stempel.sh [-C wurzel] entscheide <einheit> <verzeichnis>
# wurzel ist ein Klon des Repositorys; ohne -C der Klon, in dem das Arbeitsverzeichnis liegt.
# Zusage: Die Dateimenge kommt aus git. STEMPEL_DATEIEN=versioniert (Default) nimmt `git ls-files`,
# STEMPEL_DATEIEN=mit-neuen nimmt `git ls-files -co --exclude-standard`; der Wert geht in den Hash ein.
# Inhalt und Ausfuehrbar-Bit liest das Skript aus dem Arbeitsbaum, nicht aus dem Index; eine versionierte Datei, die im
# Arbeitsbaum fehlt, geht mit Modus `fehlt` ein. Zeitstempel gehen nicht ein.
# Der Hash geht ueber Format-Version, Kennung, Dateimengen-Variante, Betriebssystem und Architektur (uname -s -m), bei
# einer Test-Einheit die Zeile der JDK aus tools/repo/tool-pins.txt, den Inhalt dieses Skripts und je Eingangsdatei
# Modus, SHA-256 und Pfad in der Sortierung von LC_ALL=C.
# Eingangsmengen (ADR-0070 Nr. 4):
#   jede Einheit: build-logic/, settings.gradle.kts, build.gradle.kts, gradle.properties, gradle/libs.versions.toml,
#     gradle/verification-metadata.xml, gradle/wrapper/, gradle/jvm-targets.properties, tools/repo/tool-pins.txt und
#     die Skripte, die die Einheit fahren (tools/repo/gradle.sh; bei den Architektur-Einheiten zusaetzlich
#     tools/repo/architecture-check.sh, beim Fixture tools/repo/architecture-fixtures.sh);
#   Test-Einheit: das Verzeichnis des Projekts und jedes Projekts, das es ueber `project(":...")` in den
#     build.gradle.kts transitiv erreicht; Markdown ausserhalb von src/<set>/resources/ geht nicht ein;
#   Architektur-Einheit: a-check.mk, .a-check.yml und die Verzeichnisse aller Projekte, beim Fixture dazu
#     tools/repo/architecture/fixtures/<ID>/.
# Kennungen: test-<projekt>-jdk<n> je Projekt mit Dateien unter src/test/ und je JDK aus `supported` ab seinem
# Uebersetzungsziel; architecture-check; fixture-<ID> je Verzeichnis unter tools/repo/architecture/fixtures/.
# Stempel: eine Datei <verzeichnis>/<kennung> mit den vier Zeilen format, einheit, hash, ergebnis=PASS.
# `schreibe` faehrt die Einheit nicht; es schreibt den Stempel fuer den aktuellen Stand.
# `entscheide` gibt `uebernehmen` aus, wenn der Stempel byte-gleich dem fuer den aktuellen Stand ist, sonst `fahren`.
# Exit 2: unbekannte Einheit, falscher Aufruf oder kein git-Klon.
# Grenze: Projektkanten liest das Skript als Text aus den build.gradle.kts, nicht aus dem Projektgraphen von Gradle;
# eine Kante, die ein Build-Skript aus einer Variablen bildet, sieht es nicht.
set -euo pipefail
export LC_ALL=C

FORMAT=1
selbst="${BASH_SOURCE[0]}"

die() {
	echo "stempel.sh: $*" >&2
	exit 2
}

wurzel=""
if [ "${1:-}" = "-C" ]; then
	[ "$#" -ge 2 ] || die "-C braucht ein Verzeichnis"
	wurzel="$2"
	shift 2
fi
wurzel="$(git -C "${wurzel:-.}" rev-parse --show-toplevel 2>/dev/null)" || die "kein git-Klon: ${wurzel:-.}"

variante="${STEMPEL_DATEIEN:-versioniert}"
case "$variante" in
versioniert) ls_optionen=() ;;
mit-neuen) ls_optionen=(-co --exclude-standard) ;;
*) die "STEMPEL_DATEIEN ist versioniert oder mit-neuen, nicht '$variante'" ;;
esac

arbeit="$(mktemp -d)"
trap 'rm -rf "$arbeit"' EXIT

# Die Dateiliste, ein Pfad je Zeile; ein Pfad mit Zeilenumbruch ist ein Abbruch.
git -C "$wurzel" ls-files "${ls_optionen[@]}" -z >"$arbeit/liste0"
[ -z "$(tr -cd '\n' <"$arbeit/liste0" | tr '\n' x)" ] || die "ein Pfad enthaelt einen Zeilenumbruch"
tr '\0' '\n' <"$arbeit/liste0" | sort -u >"$arbeit/dateien"

# Projekte aus settings.gradle.kts: Zeilen "<name> <verzeichnis>".
awk '
	/^[[:space:]]*\/\// { next }
	/^artifacts\(/ { drin = 1; verzeichnis = ""; next }
	drin && /^\)/ { drin = 0; next }
	drin && match($0, /"[^"]*"/) {
		wert = substr($0, RSTART + 1, RLENGTH - 2)
		if (verzeichnis == "") verzeichnis = wert; else print wert, verzeichnis "/" wert
		next
	}
	/^include\("/ && match($0, /"[^"]*"/) { wert = substr($0, RSTART + 1, RLENGTH - 2); print wert, wert }
' "$wurzel/settings.gradle.kts" | sort >"$arbeit/projekte"

declare -A projekt_verzeichnis=()
while read -r name verzeichnis; do
	projekt_verzeichnis["$name"]="$verzeichnis"
done <"$arbeit/projekte"

# kanten <projekt>: die Projekte, die seine build.gradle.kts ueber project(":...") nennt.
kanten() {
	local datei="$wurzel/${projekt_verzeichnis[$1]}/build.gradle.kts"
	[ -r "$datei" ] || return 0
	grep -o 'project("[^"]*")' "$datei" | sed 's/^project(":\{0,1\}\([^"]*\)")$/\1/' | sort -u
}

# huelle <projekt>: das Projekt und jedes, das es transitiv erreicht, sortiert.
huelle() {
	local -A gesehen=()
	local offen=("$1") p k
	while [ "${#offen[@]}" -gt 0 ]; do
		p="${offen[0]}"
		offen=("${offen[@]:1}")
		[ -z "${gesehen[$p]:-}" ] || continue
		gesehen["$p"]=1
		[ -n "${projekt_verzeichnis[$p]:-}" ] || die "Projektkante auf unbekanntes Projekt '$p'"
		while read -r k; do
			[ -z "$k" ] || offen+=("$k")
		done < <(kanten "$p")
	done
	printf '%s\n' "${!gesehen[@]}" | sort
}

eigenschaft() {
	sed -n "s/^$1=//p" "$wurzel/gradle/jvm-targets.properties" | tr -d ' '
}

# einheiten: Kennungen in fester Reihenfolge.
einheiten() {
	local name verzeichnis ziel jdk
	local supported default
	supported="$(eigenschaft supported)"
	default="$(eigenschaft default)"
	while read -r name verzeichnis; do
		grep -q "^$verzeichnis/src/test/" "$arbeit/dateien" || continue
		ziel="$(eigenschaft "$name")"
		ziel="${ziel:-$default}"
		for jdk in ${supported//,/ }; do
			[ "$jdk" -lt "$ziel" ] || echo "test-$name-jdk$jdk"
		done
	done <"$arbeit/projekte"
	echo "architecture-check"
	sed -n 's|^tools/repo/architecture/fixtures/\([^/]*\)/.*|fixture-\1|p' "$arbeit/dateien" | sort -u
}

pruefe_einheit() {
	einheiten >"$arbeit/einheiten"
	grep -qxF -- "$1" "$arbeit/einheiten" || die "unbekannte Einheit '$1' — stempel.sh einheiten"
}

# muster <einheit>: Zeilen "datei <pfad>", "baum <praefix>" und "projekt <praefix>" der Eingangsmenge.
muster() {
	local einheit="$1" p
	printf 'datei %s\n' settings.gradle.kts build.gradle.kts gradle.properties gradle/libs.versions.toml \
		gradle/verification-metadata.xml gradle/jvm-targets.properties tools/repo/tool-pins.txt tools/repo/gradle.sh
	printf 'baum %s\n' build-logic/ gradle/wrapper/
	case "$einheit" in
	test-*)
		p="${einheit#test-}"
		p="${p%-jdk*}"
		huelle "$p" | while read -r p; do echo "projekt ${projekt_verzeichnis[$p]}/"; done
		;;
	architecture-check | fixture-*)
		printf 'datei %s\n' a-check.mk .a-check.yml tools/repo/architecture-check.sh
		while read -r _ p; do echo "projekt $p/"; done <"$arbeit/projekte"
		if [ "${einheit#fixture-}" != "$einheit" ]; then
			echo "datei tools/repo/architecture-fixtures.sh"
			echo "baum tools/repo/architecture/fixtures/${einheit#fixture-}/"
		fi
		;;
	esac
}

# auswahl <einheit>: die Eingangsdateien der Einheit, sortiert.
auswahl() {
	muster "$1" >"$arbeit/muster"
	awk '
		NR == FNR { art[NR] = $1; wert[NR] = $2; n = NR; next }
		{
			for (i = 1; i <= n; i++) {
				if (art[i] == "datei" && $0 == wert[i]) { print; next }
				if (substr($0, 1, length(wert[i])) != wert[i]) continue
				if (art[i] == "baum") { print; next }
				if (art[i] == "projekt") {
					if ($0 ~ /\.md$/ && $0 !~ /\/src\/[^\/]+\/resources\//) next
					print; next
				}
			}
		}
	' "$arbeit/muster" "$arbeit/dateien" | sort -u
}

# abdruecke <listendatei>: je Pfad "modus sha256 pfad"; Modus aus dem Arbeitsbaum.
abdruecke() {
	local liste="$1" art pfad ziel
	: >"$arbeit/arten"
	if [ -s "$liste" ]; then
		# find meldet eine fehlende Datei auf stderr und gibt sie nicht aus; sie geht als `fehlt` ein.
		(cd "$wurzel" && sed 's|^|./|' "$liste" | tr '\n' '\0' |
			xargs -0 bash -c 'find "$@" -maxdepth 0 \
				\( -type l -printf "l %p\0" \) -o \( -type f -perm -u=x -printf "x %p\0" \) -o \
				\( -type f -printf "f %p\0" \) -o -printf "a %p\0" 2>/dev/null' _) >"$arbeit/arten" || true
	fi
	declare -A modus=() inhalt=()
	while IFS= read -r -d '' art; do
		pfad="${art#? ./}"
		case "${art%% *}" in
		l) modus["$pfad"]=120000 ;;
		x) modus["$pfad"]=100755 ;;
		f) modus["$pfad"]=100644 ;;
		*) modus["$pfad"]=andere ;;
		esac
	done <"$arbeit/arten"
	(cd "$wurzel" && while IFS= read -r pfad; do
		case "${modus[$pfad]:-}" in 100755 | 100644) printf '%s\0' "$pfad" ;; esac
	done <"$liste" | xargs -0 -r sha256sum -z --) >"$arbeit/summen"
	while IFS= read -r -d '' art; do
		inhalt["${art#*  }"]="${art%%  *}"
	done <"$arbeit/summen"
	while IFS= read -r pfad; do
		case "${modus[$pfad]:-fehlt}" in
		120000)
			ziel="$(cd "$wurzel" && find "./$pfad" -maxdepth 0 -printf '%l')"
			printf '120000 %s %s\n' "$(printf '%s' "$ziel" | sha256sum | awk '{ print $1 }')" "$pfad"
			;;
		100755 | 100644) printf '%s %s %s\n' "${modus[$pfad]}" "${inhalt[$pfad]}" "$pfad" ;;
		fehlt) printf 'fehlt - %s\n' "$pfad" ;;
		*) printf 'andere - %s\n' "$pfad" ;;
		esac
	done <"$liste"
}

# kopf <einheit>: die Zeilen vor den Dateien.
kopf() {
	local einheit="$1" jdk
	echo "format=$FORMAT"
	echo "einheit=$einheit"
	echo "dateien=$variante"
	echo "plattform=$(uname -s) $(uname -m)"
	case "$einheit" in
	test-*)
		jdk="${einheit##*-jdk}"
		echo "jdk=$(grep "^jdk$jdk|" "$wurzel/tools/repo/tool-pins.txt" || echo "jdk$jdk fehlt")"
		;;
	esac
	echo "skript=$(sha256sum <"$selbst" | awk '{ print $1 }')"
}

eingangs_hash() {
	auswahl "$1" >"$arbeit/auswahl"
	{
		kopf "$1"
		abdruecke "$arbeit/auswahl"
	} | sha256sum | awk '{ print $1 }'
}

stempel_text() {
	printf 'format=%s\neinheit=%s\nhash=%s\nergebnis=PASS\n' "$FORMAT" "$1" "$(eingangs_hash "$1")"
}

befehl="${1:-}"
case "$befehl" in
einheiten)
	einheiten
	;;
hash)
	[ "$#" -eq 2 ] || die "Aufruf: stempel.sh hash <einheit>"
	pruefe_einheit "$2"
	eingangs_hash "$2"
	;;
dateien)
	[ "$#" -eq 2 ] || die "Aufruf: stempel.sh dateien <einheit>"
	pruefe_einheit "$2"
	auswahl "$2" >"$arbeit/auswahl"
	kopf "$2"
	abdruecke "$arbeit/auswahl"
	;;
hashes)
	einheiten >"$arbeit/einheiten"
	while read -r e; do
		echo "$e $(eingangs_hash "$e")"
	done <"$arbeit/einheiten"
	;;
task)
	[ "$#" -eq 2 ] || die "Aufruf: stempel.sh task <einheit>"
	pruefe_einheit "$2"
	case "$2" in test-*) ;; *) die "$2 ist keine Test-Einheit" ;; esac
	p="${2#test-}"
	jdk="${p##*-jdk}"
	p="${p%-jdk*}"
	ziel="$(eigenschaft "$p")"
	ziel="${ziel:-$(eigenschaft default)}"
	if [ "$jdk" = "$ziel" ]; then echo ":$p:test"; else echo ":$p:testJdk$jdk"; fi
	;;
schreibe)
	[ "$#" -eq 3 ] || die "Aufruf: stempel.sh schreibe <einheit> <verzeichnis>"
	pruefe_einheit "$2"
	mkdir -p "$3"
	stempel_text "$2" >"$3/$2"
	;;
entscheide)
	[ "$#" -eq 3 ] || die "Aufruf: stempel.sh entscheide <einheit> <verzeichnis>"
	pruefe_einheit "$2"
	stempel_text "$2" >"$arbeit/soll"
	if [ -f "$3/$2" ] && cmp -s "$arbeit/soll" "$3/$2"; then echo uebernehmen; else echo fahren; fi
	;;
*)
	die "Aufruf: stempel.sh [-C wurzel] einheiten|hash|dateien|hashes|task|schreibe|entscheide ..."
	;;
esac

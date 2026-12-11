#!/usr/bin/env bash
# stempel.sh — Stempel je Pruefeinheit: Hash-Funktion samt Eingangsliste und Selbstprobe, Plan mit Stichprobe,
# Abschluss mit Stempel und Bericht, Lauf eines Fixture-Satzes, Pruefung der Stempel (ADR-0070).
# Aufruf: stempel.sh selbstprobe
#         stempel.sh werte <lauf>            (tools/repo/gradle.sh test vor Gradle)
#         stempel.sh plan <lauf>             (Task stempelPlan, gestartet von tools/repo/gradle.sh test)
#         stempel.sh abschluss <lauf> <rc>   (tools/repo/gradle.sh test nach Gradle)
#         stempel.sh satz <kennung>          (Target des Fixture-Satzes, nach make test)
#         stempel.sh check                   (make stempel-check)
#         stempel.sh gemessen <kennung> <zieldatei>   (tools/repo/coverage-check.sh)
# Einheiten sind (1) ein Test-Task `test` oder `testJdk<n>` eines Projekts mit Testquellen, Kennung
# test-<projekt>-jdk<n>, und (2) jeder Fixture-Satz aus SATZ_LAUF. Eingang einer Test-Einheit sind RAHMEN, diese Datei
# und die Verzeichnisse der Projekte ihrer Huelle; die Huelle schreibt jedes Projekt nach <lauf>/huelle/ (build-logic,
# openiam.stempel). Eingang eines Satzes sind allein SATZ_EINGANG und die Werte SATZ_WERTE, wie sein Skript sie aus der
# Umgebung erhaelt. Alles Uebrige ist kein Eingang.
# Dateimenge: git ls-files -co --exclude-standard; Inhalt und Ausfuehrbar-Bit aus dem Arbeitsbaum. Serialisierung, je
# Feld mit NUL abgeschlossen: Format-Version, Kennung, Betriebssystem, Architektur, dann je Wert in Listenfolge Name,
# Art w und SHA-256 des mit NUL abgeschlossenen Werts, dann je Datei in Byte-Ordnung Pfad, Art (f, ausfuehrbar x) und
# SHA-256; der Hash ist das SHA-256 dieser Folge.
# Nicht stempelbar ist eine Einheit mit symbolischem Link, Gitlink oder ignorierter Datei ausserhalb von build/,
# .gradle/ und .kotlin/ unter ihren Eingaengen oder mit Quell- oder Ressourcenverzeichnis eines Projekts der Huelle
# ausserhalb seines Projektverzeichnisses; sie faehrt und bekommt keinen Stempel.
# Exit 2: ein Werkzeug scheitert, einer Datei fehlt die Pruefsumme, die Selbstprobe weicht ab, Aufruf oder Eingabe
# fehlerhaft, ein Satz ausserhalb der Stichprobe endet mit ERROR. Exit 1: abschluss mit einer Einheit, die nicht PASS
# ist, oder Gradle rot; satz mit FAIL oder mit einer Stichprobe, die nicht PASS ist; check mit einem Befund;
# gemessen fuer eine Kennung, die keine gemessene Einheit ist.
# Testkit-Einheiten sind test-blf-testing-jdk<d> und test-open-iam-testing-jdk<d> mit <d> = default aus
# gradle/jvm-targets.properties (BERICHT_MODULE, ADR-0094). Ihr Test-Task schreibt den Bericht von make contract-test
# nach <lauf>/arbeit/<projekt>-<task>/bericht/<modul>/ (contract-test.json und .xml); abschluss legt ihn nach PASS als
# stempel/<Kennung>.bericht.json und .bericht.xml neben den Stempel, uebernimmt ihn bei einem Treffer von dort und
# vergleicht ihn in der Stichprobe Byte fuer Byte mit dem frischen. Eine Einheit ohne beide Berichtsdateien mit Kopf
# PASS passt nicht. abschluss schreibt build/reports/contract-test/<modul>/, je Modul eine Zeile in herkunft
# (`<modul> <Kennung> <Entscheidung> <Hash oder -> <Ergebnis>`) und am Ende den laufstatus.
# Gemessene Einheiten (ADR-0099 Nr. 4 und 5) sind test-<projekt>-jdk<z> mit <z> aus gradle/jvm-targets.properties
# (Zeile des Projekts, sonst default). Ihr Test-Task schreibt die Textform der Messung nach
# <lauf>/arbeit/<projekt>-test/abdeckung.txt; abschluss setzt die Kopfzeilen format, einheit und hash davor und legt
# sie nach PASS als stempel/<Kennung>.abdeckung neben den Stempel, auch in der Stichprobe, bei einer nicht stempelbaren
# Einheit unter build/stempel/abdeckung/. Ein Stempel einer gemessenen Einheit ohne Messdatei mit seinem Hash passt
# nicht, und ein PASS ohne Textform ist ERROR. Nach gruenem Abschluss stehen unter build/stempel/abdeckung/ herkunft (je
# gemessener Einheit `<Kennung> TAB <Entscheidung> TAB <Hash oder -> TAB <Ergebnis> TAB <Messdatei>`), module und
# werkzeug.
# Kopplung: tools/repo/gradle.sh legt <lauf> an und ruft werte und abschluss; build-logic/src/main/kotlin/
# openiam.stempel.gradle.kts schreibt die Huelle, die Module und das Werkzeug, liest den Plan und setzt
# OPENIAM_CONTRACT_BERICHT; repo.mk ruft satz und check; tools/repo/contract-test.sh liest herkunft und Berichte,
# tools/repo/coverage-check.sh liest build/stempel/abdeckung/ und ruft gemessen. abschluss legt den Plan der Saetze
# unter build/stempel/saetze ab, satz liest ihn.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
ENTZUG="$root/build/stempel/entzug"
ABDECKUNG="$root/build/stempel/abdeckung"
FORMAT=1
# Eingangsliste des Rahmens (Pathspecs relativ zur Wurzel); die Hash-Funktion selbst steht darin.
RAHMEN=(build-logic settings.gradle.kts build.gradle.kts gradle.properties gradle gradlew tools/repo/tool-pins.txt
	tools/repo/gradle.sh tools/repo/stempel.sh Makefile ':(glob)*.mk' ':(glob)harness/mk/*.mk')
# Hash des festen Baums der Selbstprobe.
SELBSTPROBE_HASH=7295fb9bbf3afd81b8521f0fecf76d9d4834e10164a61680c0ae4a47e13e7050
STICHPROBE_ZAHL=2
# Module des Testkits, deren Test-Task den Bericht von make contract-test schreibt (ADR-0094).
BERICHT_MODULE=(blf-testing open-iam-testing)
BERICHT_KOPF='{"gate":"contract-test","status":"PASS"'
# Fixture-Saetze (ADR-0070 Nr. 2 b) und c)): je Kennung das Skript des Laufs (Exit 0 PASS, 1 FAIL, sonst ERROR), die
# Eingaenge (Pathspecs relativ zur Wurzel, durch Leerraum getrennt) und die Namen der Werte aus der Umgebung.
declare -A SATZ_LAUF=([fixtures-architecture-check]=tools/repo/architecture-fixtures.sh
	[fixtures-solid-check]=tools/repo/solid-fixtures.sh [fixtures-coverage-check]=tools/repo/coverage-fixtures.sh)
# fixtures-solid-check: Konfiguration, Build und Pruefsummen des Pruefers, Beispiele, Aufruf- und Laufskript, gradle.sh
# mit den Pins, die es liest (Katalog, Wrapper, JDK).
declare -A SATZ_EINGANG=([fixtures-architecture-check]=".a-check.yml tools/repo/architecture-settings.gradle.kts
	tools/repo/architecture-check.sh tools/repo/architecture-fixtures.sh tools/repo/architecture/beispiele
	tools/repo/stempel.sh"
	[fixtures-solid-check]="tools/repo/solid/detekt.yml tools/repo/solid/pruefer tools/repo/solid/fixtures
	tools/repo/solid-check.sh tools/repo/solid-fixtures.sh tools/repo/gradle.sh gradle/libs.versions.toml
	gradle/wrapper gradle/jvm-targets.properties gradlew tools/repo/tool-pins.txt tools/repo/stempel.sh"
	[fixtures-coverage-check]="build-logic tools/repo/coverage/fixtures tools/repo/coverage-check.sh
	tools/repo/coverage-fixtures.sh gradle/libs.versions.toml gradle/verification-metadata.xml
	gradle/jvm-targets.properties tools/repo/tool-pins.txt tools/repo/stempel.sh")
declare -A SATZ_WERTE=([fixtures-architecture-check]=A_CHECK_REF)
# Werte der Einheit, die einheit_hash gerade rechnet, je Eintrag name=wert; leer bei Test-Einheiten.
WERTE=()

die() {
	echo "stempel.sh: $*" >&2
	exit 2
}

# bericht_kennung <modul>: die Kennung der Testkit-Einheit des Moduls, test-<modul>-jdk<d> mit <d> = default aus
# gradle/jvm-targets.properties.
bericht_kennung() {
	local d
	d="$(sed -n 's/^default=//p' "$root/gradle/jvm-targets.properties")" || die "sed scheitert"
	[[ "$d" =~ ^[0-9]+$ ]] || die "default fehlt in gradle/jvm-targets.properties"
	echo "test-$1-jdk$d"
}

# bericht_init: BERICHT_KENNUNG[<Kennung>]=<modul> je Testkit-Einheit.
declare -A BERICHT_KENNUNG=()
bericht_init() {
	local modul kennung
	BERICHT_KENNUNG=()
	for modul in "${BERICHT_MODULE[@]}"; do
		kennung="$(bericht_kennung "$modul")" || exit 2
		BERICHT_KENNUNG[$kennung]="$modul"
	done
}

# bericht_pass <datei>: eine regulaere Datei (kein Link), deren erste Zeile mit dem Kopf `status PASS` beginnt.
bericht_pass() {
	[ -f "$1" ] && [ ! -L "$1" ] && [[ "$(head -n 1 "$1")" == "$BERICHT_KOPF"* ]]
}

# bericht_vorhanden <kennung>: wahr fuer eine Einheit ohne Bericht und fuer eine Testkit-Einheit, zu deren Stempel
# beide Berichtsdateien als regulaere nichtleere Dateien liegen und der Kopf der JSON PASS nennt.
bericht_vorhanden() {
	[ -n "${BERICHT_KENNUNG[$1]+x}" ] || return 0
	bericht_pass "$root/stempel/$1.bericht.json" && [ -f "$root/stempel/$1.bericht.xml" ] &&
		[ -s "$root/stempel/$1.bericht.xml" ] &&
		[ ! -L "$root/stempel/$1.bericht.xml" ]
}

# gemessen <kennung> [<zieldatei>]: wahr fuer test-<projekt>-jdk<z> mit <z> = Uebersetzungsziel des Projekts nach
# <zieldatei> (sonst gradle/jvm-targets.properties). Auch Unterbefehl: tools/repo/coverage-check.sh fragt ihn so.
gemessen() {
	local projekt jdk ziel datei="${2:-$root/gradle/jvm-targets.properties}"
	[[ "$1" =~ ^test-(.+)-jdk([0-9]+)$ ]] || return 1
	projekt="${BASH_REMATCH[1]}" jdk="${BASH_REMATCH[2]}"
	ziel="$(awk -F '=' -v p="$projekt" '$1 == p { z = $2 } $1 == "default" && d == "" { d = $2 }
		END { print (z != "" ? z : d) }' "$datei")" || die "awk scheitert"
	[[ "$ziel" =~ ^[0-9]+$ ]] || die "kein Uebersetzungsziel fuer $projekt in $datei"
	[ "$jdk" = "$ziel" ]
}

# messdatei_passend <datei> <kennung> <hash>: eine regulaere Datei (kein Link), deren drei erste Zeilen format 1,
# einheit <kennung> und hash <hash> sind.
messdatei_passend() {
	[ -f "$1" ] && [ ! -L "$1" ] &&
		[ "$(head -n 3 "$1")" = "$(printf 'format %s\neinheit %s\nhash %s' "$FORMAT" "$2" "$3")" ]
}

# messung_vorhanden <kennung> <hash>: wahr fuer eine nicht gemessene Einheit und fuer eine gemessene, zu deren Stempel
# stempel/<kennung>.abdeckung mit diesem Hash liegt.
messung_vorhanden() {
	gemessen "$1" || return 0
	messdatei_passend "$root/stempel/$1.abdeckung" "$1" "$2"
}

# Arbeitsdateien eines Aufrufs; der Aufruf raeumt sie beim Ende ab.
TMP="$(mktemp -d)" || die "mktemp scheitert"
trap 'rm -rf "$TMP"' EXIT

# liste <datei> <git-argument>...: NUL-getrennte Ausgabe von git nach <datei>, Exit 2, wenn git scheitert.
liste() {
	local datei="$1"
	shift
	git "$@" >"$datei" || die "git $* scheitert"
}

# tabelle <wurzel>: Art und SHA-256 jeder Datei der Dateimenge in ART[pfad] und SUMME[pfad]; eine versionierte Datei,
# die im Arbeitsbaum fehlt, steht nicht darin.
declare -A ART SUMME
tabelle() {
	local wurzel="$1" pfad zeile anzahl=0
	local -a dateien=() alle=()
	ART=() SUMME=()
	liste "$TMP/tabelle" -C "$wurzel" ls-files -co --exclude-standard -z
	mapfile -d '' alle <"$TMP/tabelle"
	for pfad in "${alle[@]}"; do
		if [ -L "$wurzel/$pfad" ]; then
			ART[$pfad]=l
		elif [ -d "$wurzel/$pfad" ]; then
			ART[$pfad]=g
		elif [ -f "$wurzel/$pfad" ]; then
			if [ -x "$wurzel/$pfad" ]; then ART[$pfad]=x; else ART[$pfad]=f; fi
			dateien+=("$pfad")
		fi
	done
	[ "${#dateien[@]}" -gt 0 ] || return 0
	(cd "$wurzel" && printf '%s\0' "${dateien[@]}" | xargs -0 sha256sum -z --) >"$TMP/summen" ||
		die "sha256sum scheitert"
	while IFS= read -r -d '' zeile; do
		[[ "$zeile" =~ ^([0-9a-f]{64})\ [\ *](.*)$ ]] || die "sha256sum liefert eine fremde Zeile"
		SUMME[${BASH_REMATCH[2]}]="${BASH_REMATCH[1]}"
		anzahl=$((anzahl + 1))
	done <"$TMP/summen"
	for pfad in "${dateien[@]}"; do
		[ -n "${SUMME[$pfad]+x}" ] || die "keine Pruefsumme fuer $pfad"
	done
	[ "$anzahl" -eq "${#dateien[@]}" ] || die "sha256sum liefert $anzahl Pruefsummen fuer ${#dateien[@]} Dateien"
}

# summe <feld>...: SHA-256 der Felder, je mit NUL abgeschlossen, nach HASH.
summe() {
	HASH="$(printf '%s\0' "$@" | sha256sum)" || die "sha256sum scheitert"
	HASH="${HASH%% *}"
	[[ "$HASH" =~ ^[0-9a-f]{64}$ ]] || die "sha256sum liefert keinen Hash"
}

# einheit_hash <wurzel> <kennung> <os> <arch> <pathspec>...: setzt HASH, oder GRUND fuer nicht stempelbar.
einheit_hash() {
	local wurzel="$1" kennung="$2" os="$3" arch="$4" pfad
	shift 4
	HASH="" GRUND=""
	local -a felder=("$FORMAT" "$kennung" "$os" "$arch") pfade=()
	local wert
	for wert in "${WERTE[@]}"; do
		summe "${wert#*=}"
		felder+=("${wert%%=*}" w "$HASH")
	done
	HASH=""
	# `--directory` meldet bei einem Glob-Pfad jedes ignorierte Verzeichnis des Baums; Glob-Pfade laufen deshalb ohne.
	local -a einfach=() glob=()
	for pfad in "$@"; do
		case "$pfad" in ':(glob)'*) glob+=("$pfad") ;; *) einfach+=("$pfad") ;; esac
	done
	: >"$TMP/ignoriert.e"
	: >"$TMP/ignoriert.g"
	[ "${#einfach[@]}" -eq 0 ] ||
		liste "$TMP/ignoriert.e" -C "$wurzel" ls-files -oi --exclude-standard --directory -z -- "${einfach[@]}"
	[ "${#glob[@]}" -eq 0 ] || liste "$TMP/ignoriert.g" -C "$wurzel" ls-files -oi --exclude-standard -z -- "${glob[@]}"
	mapfile -d '' pfade <"$TMP/ignoriert.e"
	mapfile -d '' -O "${#pfade[@]}" pfade <"$TMP/ignoriert.g"
	for pfad in "${pfade[@]}"; do
		case "/$pfad/" in
		*/build/* | */.gradle/* | */.kotlin/*) ;;
		*) GRUND="ignorierte Datei $pfad" && return 0 ;;
		esac
	done
	liste "$TMP/menge" -C "$wurzel" ls-files -co --exclude-standard -z -- "$@"
	LC_ALL=C sort -zu "$TMP/menge" >"$TMP/menge.sortiert" || die "sort scheitert"
	mapfile -d '' pfade <"$TMP/menge.sortiert"
	for pfad in "${pfade[@]}"; do
		case "${ART[$pfad]:-}" in
		l) GRUND="symbolischer Link $pfad" && return 0 ;;
		g) GRUND="Gitlink $pfad" && return 0 ;;
		f | x) felder+=("$pfad" "${ART[$pfad]}" "${SUMME[$pfad]}") ;;
		*) [ ! -e "$wurzel/$pfad" ] || die "keine Pruefsumme fuer $pfad" ;;
		esac
	done
	summe "${felder[@]}"
}

# arbeitsbaum_hash: SHA-256 ueber Pfad, Art und Pruefsumme jeder Datei der Tabelle ausser stempel/, nach HASH.
arbeitsbaum_hash() {
	local pfad
	local -a felder=("$FORMAT" arbeitsbaum) pfade=()
	printf '%s\0' "${!ART[@]}" | LC_ALL=C sort -z >"$TMP/baum" || die "sort scheitert"
	mapfile -d '' pfade <"$TMP/baum"
	for pfad in "${pfade[@]}"; do
		case "$pfad" in stempel/*) continue ;; esac
		felder+=("$pfad" "${ART[$pfad]}" "${SUMME[$pfad]:-}")
	done
	summe "${felder[@]}"
}

# selbstprobe: ein fester Baum ergibt SELBSTPROBE_HASH, jede Mutation einen anderen oder nicht stempelbar. Sie laeuft
# in einer Subshell; ihre Tabelle ersetzt keine des Aufrufers.
selbstprobe() {
	local rc=0
	mkdir "$TMP/probe" || die "mkdir scheitert"
	(selbstprobe_in "$TMP/probe") || rc=$?
	rm -rf "$TMP/probe"
	[ "$rc" -eq 0 ] || exit "$rc"
}

selbstprobe_in() {
	local probe="$1" basis wert
	export GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null
	WERTE=()
	git -C "$probe" init -q || die "git init scheitert"
	mkdir -p "$probe/p/src" || die "mkdir scheitert"
	printf 'build/\n*.log\nw/\n' >"$probe/.gitignore"
	printf 'eins\n' >"$probe/p/src/eins.txt"
	printf 'zwei\n' >"$probe/p/zwei.sh"
	git -C "$probe" add .gitignore p/src/eins.txt || die "git add scheitert"
	probe_hash() {
		tabelle "$probe"
		einheit_hash "$probe" probe probe-os probe-arch p
	}
	probe_hash
	basis="$HASH"
	[ "$basis" = "$SELBSTPROBE_HASH" ] ||
		die "Selbstprobe: fester Baum ergibt ${basis:-nicht stempelbar ($GRUND)}, erwartet $SELBSTPROBE_HASH"
	mkdir -p "$probe/p/build" || die "mkdir scheitert"
	printf 'x\n' >"$probe/p/build/aus.txt"
	probe_hash
	[ "$HASH" = "$basis" ] || die "Selbstprobe: eine Datei unter build/ aendert den Hash"
	printf 'eins!\n' >"$probe/p/src/eins.txt"
	probe_hash
	[ -n "$HASH" ] && [ "$HASH" != "$basis" ] || die "Selbstprobe: ein geaendertes Byte aendert den Hash nicht"
	printf 'eins\n' >"$probe/p/src/eins.txt"
	printf 'neu\n' >"$probe/p/src/neu.txt"
	probe_hash
	[ -n "$HASH" ] && [ "$HASH" != "$basis" ] || die "Selbstprobe: eine neue Datei aendert den Hash nicht"
	rm -f "$probe/p/src/neu.txt" || die "rm scheitert"
	chmod +x "$probe/p/src/eins.txt" || die "chmod scheitert"
	probe_hash
	[ -n "$HASH" ] && [ "$HASH" != "$basis" ] || die "Selbstprobe: das Ausfuehrbar-Bit aendert den Hash nicht"
	chmod -x "$probe/p/src/eins.txt" || die "chmod scheitert"
	ln -s eins.txt "$probe/p/src/link" || die "ln scheitert"
	probe_hash
	[ -z "$HASH" ] && [ -n "$GRUND" ] || die "Selbstprobe: ein symbolischer Link ist stempelbar"
	rm -f "$probe/p/src/link" || die "rm scheitert"
	printf 'x\n' >"$probe/p/src/aus.log"
	probe_hash
	[ -z "$HASH" ] && [ -n "$GRUND" ] || die "Selbstprobe: eine ignorierte Datei ist stempelbar"
	rm -f "$probe/p/src/aus.log" || die "rm scheitert"
	probe_hash
	[ "$HASH" = "$basis" ] || die "Selbstprobe: der wiederhergestellte Baum ergibt einen anderen Hash"
	WERTE=(probe=eins)
	probe_hash
	wert="$HASH"
	[ -n "$wert" ] && [ "$wert" != "$basis" ] || die "Selbstprobe: ein Wert aendert den Hash nicht"
	WERTE=(probe=zwei)
	probe_hash
	[ -n "$HASH" ] && [ "$HASH" != "$wert" ] || die "Selbstprobe: ein geaenderter Wert aendert den Hash nicht"
	WERTE=()
	mkdir -p "$probe/w" || die "mkdir scheitert"
	printf 'x\n' >"$probe/w/inhalt.txt"
	tabelle "$probe"
	einheit_hash "$probe" probe probe-os probe-arch p ':(glob)*.sh'
	[ "$HASH" = "$basis" ] ||
		die "Selbstprobe: ein ignoriertes Verzeichnis ausserhalb der Eingaenge aendert einen Glob-Eingang (${GRUND:-Hash})"
}

# stempel_lesen <datei> <kennung>: Hash eines gueltigen Stempels nach STEMPEL_HASH, sonst Befund nach STEMPEL_BEFUND.
stempel_lesen() {
	local datei="$1" kennung="$2" zeile n=0
	local -a soll=("format $FORMAT" "einheit $kennung" "hash " "ergebnis PASS")
	STEMPEL_HASH="" STEMPEL_BEFUND=""
	[ -f "$datei" ] && [ ! -L "$datei" ] || { STEMPEL_BEFUND="keine Datei" && return 0; }
	while IFS= read -r zeile || [ -n "$zeile" ]; do
		if [ "$n" -ge 4 ]; then
			STEMPEL_BEFUND="unbekanntes Feld: $zeile" && STEMPEL_HASH="" && return 0
		elif [ "$n" -eq 2 ]; then
			[[ "$zeile" =~ ^hash\ ([0-9a-f]{64})$ ]] || { STEMPEL_BEFUND="Zeile 3 ist nicht 'hash <64 Hex>': $zeile" && return 0; }
			STEMPEL_HASH="${BASH_REMATCH[1]}"
		elif [ "$zeile" != "${soll[$n]}" ]; then
			STEMPEL_BEFUND="Zeile $((n + 1)) ist nicht '${soll[$n]}': $zeile" && STEMPEL_HASH="" && return 0
		fi
		n=$((n + 1))
	done <"$datei"
	[ "$n" -eq 4 ] || { STEMPEL_BEFUND="$n von 4 Zeilen" && STEMPEL_HASH="" && return 0; }
}

# satz_eingang <kennung>: die Pathspecs des Satzes nach EINGANG.
satz_eingang() {
	EINGANG=()
	read -r -d '' -a EINGANG <<<"${SATZ_EINGANG[$1]}" || true
	[ "${#EINGANG[@]}" -gt 0 ] || die "Satz $1 nennt keinen Eingang"
}

# satz_werte <kennung> <quelle>: WERTE des Satzes; <quelle> ist eine Datei mit Zeilen name TAB wert, oder - fuer die
# Umgebung.
satz_werte() {
	local kennung="$1" quelle="$2" name wert
	WERTE=()
	for name in ${SATZ_WERTE[$kennung]:-}; do
		if [ "$quelle" = - ]; then
			wert="${!name:-}"
		else
			wert="$(awk -F '\t' -v n="$name" '$1 == n { sub(/^[^\t]*\t/, ""); print; exit }' "$quelle")" ||
				die "awk scheitert"
		fi
		WERTE+=("$name=$wert")
	done
}

# werte <lauf>: schreibt <lauf>/werte mit je Wert aller Saetze name TAB wert aus der Umgebung. Gradle laeuft mit fester
# Umgebung; plan liest die Werte von hier.
werte() {
	local lauf="$1" kennung name
	[ -d "$lauf" ] || die "$lauf fehlt"
	: >"$lauf/werte.neu"
	for kennung in "${!SATZ_WERTE[@]}"; do
		for name in ${SATZ_WERTE[$kennung]}; do
			printf '%s\t%s\n' "$name" "${!name:-}" >>"$lauf/werte.neu"
		done
	done
	mv "$lauf/werte.neu" "$lauf/werte"
}

# plan <lauf>: liest <lauf>/huelle/* und <lauf>/werte, schreibt <lauf>/plan mit je Einheit
# kennung TAB taskpfad TAB projektverzeichnis TAB entscheidung TAB hash TAB grund (bei einem Satz Task und Verzeichnis
# `-`) und <lauf>/stichprobe.art (fest oder rotiert).
plan() {
	local lauf="$1" datei art a b projekt kennung task verz q os arch zeile
	beleggruppen_entziehen || die "offener Belegentzug konnte nicht abgeschlossen werden"
	[ -d "$lauf/huelle" ] || die "$lauf/huelle fehlt"
	[ -f "$lauf/werte" ] || die "$lauf/werte fehlt — stempel.sh werte"
	declare -A VERZ=() AUSSEN=() NUTZT=() EINHEIT_TASK=() EINHEIT_PROJEKT=()
	for datei in "$lauf/huelle"/*; do
		[ -f "$datei" ] || continue
		projekt=""
		while IFS=$'\t' read -r art a b _; do
			case "$art" in
			projekt) projekt="$a" && VERZ[$a]="$b" ;;
			aussen) AUSSEN[$projekt]="$a" ;;
			nutzt) NUTZT[$projekt]="${NUTZT[$projekt]:-}${a}"$'\n' ;;
			einheit) EINHEIT_TASK[$a]="$b" && EINHEIT_PROJEKT[$a]="$projekt" ;;
			*) die "$datei: unbekannte Zeile $art" ;;
			esac
		done <"$datei"
		[ -n "$projekt" ] || die "$datei nennt kein Projekt"
	done
	selbstprobe
	bericht_init
	tabelle "$root"
	os="$(uname -s)" || die "uname scheitert"
	arch="$(uname -m)" || die "uname scheitert"
	local -a passend=() kennungen=()
	declare -A ENTSCHEIDUNG=() H=() G=()
	mapfile -t kennungen < <(printf '%s\n' "${!EINHEIT_TASK[@]}" "${!SATZ_LAUF[@]}" | LC_ALL=C sort)
	for kennung in "${kennungen[@]}"; do
		[ -n "$kennung" ] || continue
		local -a pfade=()
		G[$kennung]=""
		WERTE=()
		if [ -n "${SATZ_LAUF[$kennung]+x}" ]; then
			[ -z "${EINHEIT_TASK[$kennung]+x}" ] || die "Kennung $kennung ist Test-Task und Fixture-Satz"
			satz_eingang "$kennung"
			pfade=("${EINGANG[@]}")
			satz_werte "$kennung" "$lauf/werte"
		else
			projekt="${EINHEIT_PROJEKT[$kennung]}"
			pfade=("${RAHMEN[@]}")
			while IFS= read -r q; do
				[ -n "$q" ] || continue
				[ -n "${VERZ[$q]+x}" ] || { G[$kennung]="keine Huelle zu $q" && break; }
				[ -z "${AUSSEN[$q]:-}" ] || { G[$kennung]="Quellverzeichnis ausserhalb von $q: ${AUSSEN[$q]}" && break; }
				pfade+=("${VERZ[$q]}")
			done <<<"${NUTZT[$projekt]:-}"
		fi
		H[$kennung]=""
		if [ -z "${G[$kennung]}" ]; then
			einheit_hash "$root" "$kennung" "$os" "$arch" "${pfade[@]}"
			H[$kennung]="$HASH" G[$kennung]="$GRUND"
		fi
		if [ -n "${G[$kennung]}" ]; then
			ENTSCHEIDUNG[$kennung]="nicht-stempelbar"
		else
			stempel_lesen "$root/stempel/$kennung" "$kennung"
			if [ -n "$STEMPEL_HASH" ] && [ "$STEMPEL_HASH" = "${H[$kennung]}" ] && bericht_vorhanden "$kennung" &&
				messung_vorhanden "$kennung" "$STEMPEL_HASH"; then
				ENTSCHEIDUNG[$kennung]="uebernommen"
				passend+=("$kennung")
			else
				ENTSCHEIDUNG[$kennung]="gelaufen"
			fi
		fi
	done
	WERTE=()
	# Stichprobe: <lauf>/stichprobe nennt sie fest, sonst folgt sie dem Hash des Arbeitsbaums ohne stempel/.
	local -a stichprobe=()
	if [ -s "$lauf/stichprobe" ]; then
		IFS=',' read -r -a stichprobe <"$lauf/stichprobe"
		for kennung in "${stichprobe[@]}"; do
			[ "${ENTSCHEIDUNG[$kennung]:-}" = uebernommen ] || die "STICHPROBE: $kennung hat keinen passenden Stempel"
		done
		echo fest >"$lauf/stichprobe.art"
	elif [ "${#passend[@]}" -le "$STICHPROBE_ZAHL" ]; then
		stichprobe=("${passend[@]}")
		echo rotiert >"$lauf/stichprobe.art"
	else
		arbeitsbaum_hash
		local i1=$((16#${HASH:0:8} % ${#passend[@]})) i2=$((16#${HASH:8:8} % (${#passend[@]} - 1)))
		[ "$i2" -lt "$i1" ] || i2=$((i2 + 1))
		stichprobe=("${passend[$i1]}" "${passend[$i2]}")
		echo rotiert >"$lauf/stichprobe.art"
	fi
	for kennung in "${stichprobe[@]}"; do ENTSCHEIDUNG[$kennung]=stichprobe; done
	: >"$lauf/plan.neu"
	for kennung in "${kennungen[@]}"; do
		[ -n "$kennung" ] || continue
		if [ -n "${SATZ_LAUF[$kennung]+x}" ]; then
			task=- verz=-
		else
			projekt="${EINHEIT_PROJEKT[$kennung]}"
			task="${EINHEIT_TASK[$kennung]}"
			verz="${VERZ[$projekt]}"
			if [ "${ENTSCHEIDUNG[$kennung]}" != uebernommen ]; then
				rm -rf "${root:?}/$verz/build/test-results/${task##*:}"
			fi
		fi
		# Ein leeres Feld steht als `-`: Tab gehoert zum IFS-Leerraum, zwei Tabs hintereinander liest read als einen Trenner.
		printf '%s\t%s\t%s\t%s\t%s\t%s\n' "$kennung" "$task" "$verz" "${ENTSCHEIDUNG[$kennung]}" "${H[$kennung]:--}" \
			"${G[$kennung]:--}" >>"$lauf/plan.neu"
	done
	mv "$lauf/plan.neu" "$lauf/plan"
}

# ergebnis <verz> <task>: PASS, FAIL oder ERROR aus den JUnit-Berichten des Test-Tasks.
ergebnis() {
	local dir="$root/$1/build/test-results/$2" datei n=0
	for datei in "$dir"/TEST-*.xml; do
		[ -f "$datei" ] || continue
		n=$((n + 1))
		grep -qE '<testsuite [^>]*(failures|errors)="[1-9]' "$datei" && echo FAIL && return 0
		grep -q '<testsuite ' "$datei" || { echo ERROR && return 0; }
	done
	[ "$n" -gt 0 ] && echo PASS || echo ERROR
}


# loeschen <kennung> <entscheidung> <hash> <grund>: entfernt einen vorhandenen Stempel samt Berichts- und Messdatei und nennt
# Einheit und Stempel, bei der Stichprobe mit dem Hash, der zugleich der des Stempels ist.
loeschen() {
	local was="$1" stempel="stempel/$1" datei vorhanden=0 fehler=0
	[ "$2" != stichprobe ] || was="Stichprobe $1" stempel="stempel/$1 ($3)"
	for datei in "$root/stempel/$1" "$root/stempel/$1.bericht.json" "$root/stempel/$1.bericht.xml" \
		"$root/stempel/$1.abdeckung"; do
		if [ -e "$datei" ] || [ -L "$datei" ]; then
			vorhanden=1
			rm -f "$datei" || fehler=1
		fi
	done
	[ "$fehler" -eq 0 ] || return 1
	[ "$vorhanden" -eq 0 ] || echo "stempel: $was $4; Stempel $stempel geloescht" >&2
}

# Ein offen vorgemerkter Entzug sperrt die Übernahme und die Berichtsfreigabe in diesem Arbeitsbaum.
entzug_offen() {
	[ -e "$ENTZUG" ] || [ -L "$ENTZUG" ]
}

# Die Vormerkung bleibt erhalten, bis der laufstatus und alle begonnenen Gruppen entzogen sind.
beleggruppen_entziehen() {
	local eintrag kennung fehler=0
	entzug_offen || return 0
	[ -d "$ENTZUG" ] && [ ! -L "$ENTZUG" ] || return 1
	rm -f "$root/build/reports/contract-test/laufstatus" || fehler=1
	for eintrag in "$ENTZUG"/* "$ENTZUG"/.[!.]*; do
		[ -e "$eintrag" ] || [ -L "$eintrag" ] || continue
		kennung="${eintrag##*/}"
		if [[ "$kennung" =~ ^test-[a-zA-Z0-9._-]+-jdk[0-9]+$ ]] && [ -f "$eintrag" ] && [ ! -L "$eintrag" ]; then
			loeschen "$kennung" gelaufen - "offener Belegentzug" || fehler=1
		else
			fehler=1
		fi
	done
	[ "$fehler" -eq 0 ] || return 1
	rm -rf "$ENTZUG"
}

# bericht_status <status> <frisch>: <status> der Testkit-Einheit; ein PASS ohne beide frische Berichtsdateien oder mit
# einem Kopf ohne PASS ist ERROR.
bericht_status() {
	if [ "$1" = PASS ] && ! {
		bericht_pass "$2/contract-test.json" && [ -f "$2/contract-test.xml" ] &&
			[ -s "$2/contract-test.xml" ] && [ ! -L "$2/contract-test.xml" ]
	}; then
		echo "stempel: Bericht unter $2 fehlt oder traegt keinen Status PASS" >&2
		echo ERROR
	else
		echo "$1"
	fi
}

# fehlabschluss <kennung> <entscheidung> <hash> <rc>: ein belegter anderer Eingang behält seine Gruppe.
fehlabschluss() {
	local kennung="$1" hash="$3"
	stempel_lesen "$root/stempel/$kennung" "$kennung"
	if [[ "$hash" =~ ^[0-9a-f]{64}$ ]] && [ -n "$STEMPEL_HASH" ] &&
		[ "$STEMPEL_HASH" != "$hash" ] && bericht_vorhanden "$kennung" && messung_vorhanden "$kennung" "$STEMPEL_HASH"; then
		echo "stempel: $kennung Altbeleg $STEMPEL_HASH bleibt erhalten (Plan $hash, Gradle-Exit $4)"
	else
		loeschen "$kennung" "$2" "$hash" "Gradle-Exit $4"
	fi
}

# stempel_ablage <ziel> [<kennung> <hash> <frischer-bericht-oder-leer> <messdatei-oder-leer>]...: publiziert Gruppen
# und Abschlussstatus. Beim Ersetzen einer Gruppe ist der Stempel abwesend, bis Berichte und Messdatei abgelegt sind.
# Vor der ersten Änderung einer Gruppe steht ihre Kennung im Entzug. Die Freigabe endet mit dem atomaren Verschieben
# der Vormerkungen in die Ablage auf demselben Dateisystem. Ohne diese Freigabe entzieht der nächste Plan die Gruppen.
stempel_ablage() (
	local ziel="$1" kennung hash frisch messung gruppe ablage rc entzug_angelegt=0
	shift
	ablage="$(mktemp -d "$root/build/stempel/.abschluss.XXXXXX")" || die "mktemp fuer die Beleggruppen scheitert"
	trap '
		rc=$?
		if [ "$rc" -ne 0 ] && [ "$entzug_angelegt" -eq 1 ]; then
			beleggruppen_entziehen || echo "stempel: offener Belegentzug bleibt vorgemerkt" >&2
		fi
		rm -rf "$ablage" || echo "stempel: Ablage konnte nicht entfernt werden" >&2
	' EXIT
	trap 'die "Beleggruppe oder Abschlussstatus konnte nicht abgelegt werden"' ERR
	while [ "$#" -gt 0 ]; do
		kennung="$1" hash="$2" frisch="$3" messung="$4"
		shift 4
		[[ "$hash" =~ ^[0-9a-f]{64}$ ]] || die "$kennung: kein gueltiger Hash im Plan"
		gruppe="$ablage/$kennung"
		mkdir "$gruppe"
		if [ -n "$frisch" ]; then
			cp "$frisch/contract-test.json" "$gruppe/bericht.json"
			cp "$frisch/contract-test.xml" "$gruppe/bericht.xml"
		fi
		[ -z "$messung" ] || cp "$messung" "$gruppe/abdeckung"
		printf 'format %s\neinheit %s\nhash %s\nergebnis PASS\n' "$FORMAT" "$kennung" "$hash" >"$gruppe/stempel"
	done
	mkdir "$ENTZUG"
	entzug_angelegt=1
	for gruppe in "$ablage"/*; do
		[ -d "$gruppe" ] || continue
		kennung="${gruppe##*/}"
		: >"$ENTZUG/$kennung"
		rm -f "$root/stempel/$kennung"
		if [ -f "$gruppe/bericht.json" ]; then
			rm -f "$root/stempel/$kennung.bericht.json" "$root/stempel/$kennung.bericht.xml"
			mv "$gruppe/bericht.json" "$root/stempel/$kennung.bericht.json"
			mv "$gruppe/bericht.xml" "$root/stempel/$kennung.bericht.xml"
		fi
		rm -f "$root/stempel/$kennung.abdeckung"
		[ ! -f "$gruppe/abdeckung" ] || mv "$gruppe/abdeckung" "$root/stempel/$kennung.abdeckung"
		mv "$gruppe/stempel" "$root/stempel/$kennung"
	done
	[ ! -d "$ziel/laufstatus" ] || die "Abschlussstatus ist ein Verzeichnis"
	mv "$ziel/laufstatus.neu" "$ziel/laufstatus"
	mv "$ENTZUG" "$ablage/abgeschlossen"
)

# berichte_ablage <ziel> [<modul> <herkunft-zeile> <status> <json-quelle> <xml-quelle>]...
# Sind Einzelergebnisse unvollständig, können ihre Quellen fehlen. Kopierfehler bleiben Werkzeugfehler.
berichte_ablage() {
	local ziel="$1" modul zeile status json xml fehler=0
	shift
	: >"$ziel/herkunft" || return 1
	while [ "$#" -gt 0 ]; do
		modul="$1" zeile="$2" status="$3" json="$4" xml="$5"
		shift 5
		if [ "$status" = PASS ] || [ -f "$json" ] || [ -f "$xml" ]; then
			if mkdir -p "$ziel/$modul"; then
				if [ "$status" = PASS ] || [ -f "$json" ]; then
					cp "$json" "$ziel/$modul/contract-test.json" || fehler=1
				fi
				if [ "$status" = PASS ] || [ -f "$xml" ]; then
					cp "$xml" "$ziel/$modul/contract-test.xml" || fehler=1
				fi
			else
				fehler=1
			fi
		fi
		printf '%s\n' "$zeile" >>"$ziel/herkunft" || fehler=1
	done
	return "$fehler"
}

# messung_frisch <lauf> <kennung> <task> <hash> <status>: bei PASS einer gemessenen Einheit die Messdatei aus Kopf
# und Textform des Test-Tasks unter <lauf>/abdeckung/<kennung>; ohne Textform ERROR. Gibt den Status aus.
messung_frisch() {
	local lauf="$1" kennung="$2" task="$3" hash="$4" projekt text
	if [ "$5" != PASS ] || ! gemessen "$kennung"; then
		echo "$5"
		return 0
	fi
	projekt="${task%:*}" && projekt="${projekt##*:}"
	text="$lauf/arbeit/$projekt-${task##*:}/abdeckung.txt"
	if [ ! -f "$text" ] || [ -L "$text" ]; then
		echo "stempel: Textform der Messung unter $text fehlt" >&2
		echo ERROR
		return 0
	fi
	mkdir -p "$lauf/abdeckung" || return 1
	{ printf 'format %s\neinheit %s\nhash %s\n' "$FORMAT" "$kennung" "$hash" && cat "$text"; } \
		>"$lauf/abdeckung/$kennung" || return 1
	echo PASS
}

# abschluss <lauf> <rc>: bewertet den vollständigen Plan und entwertet Belege vor der Ablage der Diagnoseberichte.
# build/stempel/einheiten und build/stempel/saetze halten die Einheiten und den Plan der Sätze für ihre Targets.
abschluss() {
	local lauf="$1" rc="$2" kennung task verz entscheidung hash grund status rot=0 uebernommen=0 stempelbar=0
	local modul frisch ziel einheiten="" saetze="" messungen="" ausgabefehler=0 datei
	local -a stichprobe=() neu=() berichte=() ungestempelt=()
	ziel="$root/build/reports/contract-test"
	rm -f "$ziel/laufstatus" || ausgabefehler=1
	rm -rf "$ziel" || ausgabefehler=1
	rm -rf "$ABDECKUNG" || ausgabefehler=1
	[ -f "$lauf/plan" ] || die "kein Plan — die Hash-Funktion oder der Gradle-Lauf davor scheiterte (Gradle-Exit $rc)"
	if entzug_offen; then die "offener Belegentzug — make test"; fi
	bericht_init
	while IFS=$'\t' read -r kennung task verz entscheidung hash grund; do
		einheiten+="$kennung"$'\n'
		[ "$entscheidung" = nicht-stempelbar ] || stempelbar=$((stempelbar + 1))
		[ "$entscheidung" != stichprobe ] || stichprobe+=("$kennung")
		if [ "$task" = - ]; then
			printf -v saetze '%s%s\t%s\t%s\n' "$saetze" "$kennung" "$entscheidung" "$hash"
		fi
		modul="${BERICHT_KENNUNG[$kennung]:-}"
		if [ "$entscheidung" = uebernommen ]; then
			uebernommen=$((uebernommen + 1))
			echo "stempel: $kennung uebernommen PASS (stempel/$kennung, $hash)" || ausgabefehler=1
			if [ -n "$modul" ]; then
				berichte+=("$modul" "$modul $kennung uebernommen $hash PASS" PASS
					"$root/stempel/$kennung.bericht.json" "$root/stempel/$kennung.bericht.xml")
			fi
			if gemessen "$kennung"; then
				printf -v messungen '%s%s\tuebernommen\t%s\tPASS\tstempel/%s.abdeckung\n' "$messungen" "$kennung" "$hash" \
					"$kennung"
			fi
			continue
		fi
		if [ "$task" = - ]; then
			echo "stempel: $kennung $entscheidung ($hash) — Ergebnis meldet stempel.sh satz $kennung" || ausgabefehler=1
			continue
		fi
		status="$(ergebnis "$verz" "${task##*:}")"
		frisch=""
		if [ -n "$modul" ]; then
			frisch="$lauf/arbeit/$modul-${task##*:}/bericht/$modul"
			status="$(bericht_status "$status" "$frisch")"
			if [ "$status" = PASS ] && [ "$entscheidung" = stichprobe ] &&
				! { cmp -s "$frisch/contract-test.json" "$root/stempel/$kennung.bericht.json" &&
					cmp -s "$frisch/contract-test.xml" "$root/stempel/$kennung.bericht.xml"; }; then
				echo "stempel: $kennung Bericht weicht vom abgelegten ab" >&2 || ausgabefehler=1
				status=FAIL
			fi
			berichte+=("$modul" "$modul $kennung $entscheidung $hash $status" "$status"
				"$frisch/contract-test.json" "$frisch/contract-test.xml")
		fi
		status="$(messung_frisch "$lauf" "$kennung" "$task" "$hash" "$status")" || die "Messdatei von $kennung scheitert"
		MESSUNG=""
		[ ! -f "$lauf/abdeckung/$kennung" ] || [ "$status" != PASS ] || MESSUNG="$lauf/abdeckung/$kennung"
		if gemessen "$kennung"; then
			datei="stempel/$kennung.abdeckung"
			if [ "$entscheidung" = nicht-stempelbar ]; then
				datei="build/stempel/abdeckung/$kennung.abdeckung"
				[ -z "$MESSUNG" ] || ungestempelt+=("$MESSUNG")
			fi
			printf -v messungen '%s%s\t%s\t%s\t%s\t%s\n' "$messungen" "$kennung" "$entscheidung" "$hash" "$status" "$datei"
		fi
		case "$entscheidung" in
		nicht-stempelbar) echo "stempel: $kennung nicht stempelbar ($grund) $status" || ausgabefehler=1 ;;
		*) echo "stempel: $kennung $entscheidung $status ($hash)" || ausgabefehler=1 ;;
		esac
		if [ "$rc" -ne 0 ] && [ "$entscheidung" != nicht-stempelbar ]; then
			fehlabschluss "$kennung" "$entscheidung" "$hash" "$rc" || ausgabefehler=1
		elif [ "$entscheidung" = stichprobe ] && [ "$status" != PASS ]; then
			loeschen "$kennung" "$entscheidung" "$hash" "ist $status" || ausgabefehler=1
		elif [ "$entscheidung" = gelaufen ] && [ "$status" = PASS ]; then
			neu+=("$kennung" "$hash" "$frisch" "$MESSUNG")
		elif [ "$entscheidung" = stichprobe ] && [ "$status" = PASS ] && [ -n "$MESSUNG" ]; then
			neu+=("$kennung" "$hash" "$frisch" "$MESSUNG")
		fi
		[ "$status" = PASS ] || rot=1
	done <"$lauf/plan"
	[ "$ausgabefehler" -eq 0 ] || die "Testabschluss: Ausgabe oder Entwertung fehlgeschlagen"
	mkdir -p "$root/build/stempel" "$root/stempel" "$ziel" || die "Ausgabeverzeichnisse konnten nicht angelegt werden"
	berichte_ablage "$ziel" "${berichte[@]}" || die "Vertragsberichte konnten nicht abgelegt werden"
	printf '%s' "$saetze" >"$root/build/stempel/saetze.neu"
	printf '%s' "$einheiten" >"$root/build/stempel/einheiten.neu"
	mv "$root/build/stempel/saetze.neu" "$root/build/stempel/saetze"
	mv "$root/build/stempel/einheiten.neu" "$root/build/stempel/einheiten"
	if [ "${#stichprobe[@]}" -gt 0 ]; then
		if [ "$(cat "$lauf/stichprobe.art" 2>/dev/null)" = fest ]; then
			echo "stempel: Stichprobe fest nach STICHPROBE: ${stichprobe[*]}"
		else
			echo "stempel: Stichprobe rotiert nach dem Hash des Arbeitsbaums: ${stichprobe[*]}"
		fi
	fi
	echo "stempel: $uebernommen von $stempelbar stempelbaren Einheiten uebernommen"
	[ "$rc" -eq 0 ] || rot=1
	printf '%s\n' "$rot" >"$ziel/laufstatus.neu" || die "Abschlussstatus konnte nicht vorbereitet werden"
	if [ "$rot" -eq 0 ]; then
		stempel_ablage "$ziel" "${neu[@]}"
		messung_ablage "$lauf" "$messungen" "${ungestempelt[@]}" || die "Herkunft der Messung konnte nicht abgelegt werden"
	else
		[ ! -d "$ziel/laufstatus" ] || die "Abschlussstatus ist ein Verzeichnis"
		mv "$ziel/laufstatus.neu" "$ziel/laufstatus" || die "Abschlussstatus konnte nicht abgelegt werden"
	fi
	return "$rot"
}

# messung_ablage <lauf> <herkunft> [<messdatei einer nicht stempelbaren Einheit>]...: build/stempel/abdeckung/ mit
# herkunft, module, werkzeug und den Messdateien nicht stempelbarer Einheiten; herkunft entsteht zuletzt.
messung_ablage() {
	local lauf="$1" herkunft="$2" datei
	shift 2
	mkdir -p "$ABDECKUNG" || return 1
	for datei in "$@"; do
		cp "$datei" "$ABDECKUNG/${datei##*/}.abdeckung" || return 1
	done
	if [ -d "$lauf/abdeckung-module" ]; then
		cat "$lauf/abdeckung-module"/* | LC_ALL=C sort >"$ABDECKUNG/module" || return 1
	fi
	[ ! -f "$lauf/abdeckung-werkzeug" ] || cp "$lauf/abdeckung-werkzeug" "$ABDECKUNG/werkzeug" || return 1
	printf '%s' "$herkunft" >"$ABDECKUNG/herkunft.neu" || return 1
	mv "$ABDECKUNG/herkunft.neu" "$ABDECKUNG/herkunft"
}

# satz <kennung>: rechnet den Hash des Fixture-Satzes, uebernimmt bei passendem Stempel, faehrt sonst sein Skript und
# schreibt nach PASS den Stempel, loescht ihn sonst. Stichprobe ist der Satz, wenn build/stempel/saetze ihn mit
# gleichem Hash so nennt; ohne diese Zeile entscheidet allein der Stempel.
satz() {
	local kennung="$1" entscheidung os arch hash status rc=0 k e h
	[ -n "${SATZ_LAUF[$kennung]+x}" ] || die "kein Fixture-Satz: $kennung"
	selbstprobe
	tabelle "$root"
	os="$(uname -s)" || die "uname scheitert"
	arch="$(uname -m)" || die "uname scheitert"
	satz_eingang "$kennung"
	satz_werte "$kennung" -
	einheit_hash "$root" "$kennung" "$os" "$arch" "${EINGANG[@]}"
	hash="$HASH"
	if [ -n "$GRUND" ]; then
		entscheidung=nicht-stempelbar
	else
		stempel_lesen "$root/stempel/$kennung" "$kennung"
		entscheidung=gelaufen
		if [ -n "$STEMPEL_HASH" ] && [ "$STEMPEL_HASH" = "$hash" ]; then
			entscheidung=uebernommen
			if [ -f "$root/build/stempel/saetze" ]; then
				while IFS=$'\t' read -r k e h; do
					[ "$k" != "$kennung" ] || [ "$e" != stichprobe ] || [ "$h" != "$hash" ] || entscheidung=stichprobe
				done <"$root/build/stempel/saetze"
			fi
		fi
	fi
	if [ "$entscheidung" = uebernommen ]; then
		echo "stempel: $kennung uebernommen PASS (stempel/$kennung, $hash)"
		return 0
	fi
	bash "$root/${SATZ_LAUF[$kennung]}" || rc=$?
	case "$rc" in 0) status=PASS ;; 1) status=FAIL ;; *) status=ERROR ;; esac
	if [ "$entscheidung" = nicht-stempelbar ]; then
		echo "stempel: $kennung nicht stempelbar ($GRUND) $status"
	else
		echo "stempel: $kennung $entscheidung $status ($hash)"
		mkdir -p "$root/stempel"
		if [ "$status" = PASS ]; then
			printf 'format %s\neinheit %s\nhash %s\nergebnis PASS\n' "$FORMAT" "$kennung" "$hash" >"$root/stempel/$kennung"
		else
			loeschen "$kennung" "$entscheidung" "$hash" "ist $status"
		fi
	fi
	case "$status" in
	PASS) return 0 ;;
	FAIL) exit 1 ;;
	*) [ "$entscheidung" = stichprobe ] && exit 1 || exit 2 ;;
	esac
}

# messdatei_form <datei> <kennung> <hash>: Kopf format 1, einheit, hash, dann je Zeile
# `klasse <16 Hex> <Name> <Proben aus 0 und 1 mit mindestens einer 1>`, streng aufsteigend nach Name, dann Kennung, in
# Byte-Ordnung; meldet die erste abweichende Zeile.
messdatei_form() {
	LC_ALL=C awk -v k="$2" -v h="$3" -v f="$FORMAT" -v d="stempel/${1##*/}" '
		function fehler(grund) { printf "stempel-check: %s Zeile %d: %s\n", d, NR, grund > "/dev/stderr"; schlecht = 1; exit 1 }
		NR == 1 { if ($0 != "format " f) fehler("nicht format " f); next }
		NR == 2 { if ($0 != "einheit " k) fehler("nicht einheit " k); next }
		NR == 3 { if ($0 != "hash " h) fehler("nicht der Hash des Stempels"); next }
		{
			n = split($0, t, " ")
			if ($0 !~ /^klasse [0-9a-f]+ [^ ]+ [01]*1[01]*$/ || n != 4 || length(t[2]) != 16)
				fehler("keine Klasse mit ausgefuehrter Probe")
			if (NR > 4 && (t[3] < name || (t[3] == name && t[2] <= id))) fehler("nicht in Byte-Ordnung")
			name = t[3]; id = t[2]
		}
		END {
			if (!schlecht && NR < 3) {
				printf "stempel-check: %s: Kopf unvollstaendig\n", d > "/dev/stderr"
				exit 1
			}
		}
	' "$1"
}

check() {
	local datei kennung k befund=0 gut
	local liste="$root/build/stempel/einheiten"
	if entzug_offen; then die "offener Belegentzug — make test"; fi
	selbstprobe
	bericht_init
	[ -f "$liste" ] || die "$liste fehlt — make test"
	for datei in "$root"/stempel/* "$root"/stempel/.[!.]*; do
		[ -e "$datei" ] || [ -L "$datei" ] || continue
		kennung="${datei##*/}"
		case "$kennung" in
		*.abdeckung)
			k="${kennung%.abdeckung}"
			if ! gemessen "$k" || ! grep -qxF -- "$k" "$liste"; then
				echo "stempel-check: stempel/$kennung gehoert zu keiner gemessenen Einheit des letzten make test" >&2
				befund=1
				continue
			fi
			stempel_lesen "$root/stempel/$k" "$k"
			if [ -z "$STEMPEL_HASH" ]; then
				echo "stempel-check: stempel/$kennung ohne gueltigen Stempel stempel/$k" >&2
				befund=1
			elif [ -L "$datei" ] || [ ! -f "$datei" ]; then
				echo "stempel-check: stempel/$kennung ist keine regulaere Datei" >&2
				befund=1
			elif ! messdatei_form "$datei" "$k" "$STEMPEL_HASH"; then
				befund=1
			fi
			continue
			;;
		*.bericht.json | *.bericht.xml)
			k="${kennung%.bericht.*}"
			gut=1
			if [ -z "${BERICHT_KENNUNG[$k]+x}" ] || ! grep -qxF -- "$k" "$liste"; then
				echo "stempel-check: stempel/$kennung gehoert zu keiner Testkit-Einheit des letzten make test" >&2
				gut=0
			elif [ ! -f "$root/stempel/$k" ] || [ -L "$root/stempel/$k" ]; then
				echo "stempel-check: stempel/$kennung ohne Stempel stempel/$k" >&2
				gut=0
			elif [ ! -f "$root/stempel/$k.bericht.json" ] || [ ! -f "$root/stempel/$k.bericht.xml" ] ||
				[ ! -s "$root/stempel/$k.bericht.xml" ] ||
				[ -L "$root/stempel/$k.bericht.json" ] || [ -L "$root/stempel/$k.bericht.xml" ]; then
				echo "stempel-check: stempel/$kennung: eine Berichtsdatei von $k fehlt, ist leer oder ein Link" >&2
				gut=0
			elif ! bericht_pass "$root/stempel/$k.bericht.json"; then
				echo "stempel-check: stempel/$k.bericht.json traegt keinen Status PASS" >&2
				gut=0
			fi
			[ "$gut" -eq 1 ] || befund=1
			continue
			;;
		esac
		if ! grep -qxF -- "$kennung" "$liste"; then
			echo "stempel-check: stempel/$kennung ist kein Stempel einer Einheit (Test-Task oder Fixture-Satz) des letzten make test" >&2
			befund=1
			continue
		fi
		stempel_lesen "$datei" "$kennung"
		if [ -n "$STEMPEL_BEFUND" ]; then
			echo "stempel-check: stempel/$kennung: $STEMPEL_BEFUND" >&2
			befund=1
		fi
	done
	[ "$befund" -eq 0 ] || exit 1
	echo "stempel-check: Selbstprobe und Stempel gueltig"
}

case "${1:-}" in
selbstprobe) selbstprobe && echo "stempel.sh: Selbstprobe gueltig" ;;
werte) [ $# -eq 2 ] || die "Aufruf: stempel.sh werte <lauf>" && werte "$2" ;;
plan) [ $# -eq 2 ] || die "Aufruf: stempel.sh plan <lauf>" && plan "$2" ;;
abschluss) [ $# -eq 3 ] || die "Aufruf: stempel.sh abschluss <lauf> <rc>" && abschluss "$2" "$3" ;;
satz) [ $# -eq 2 ] || die "Aufruf: stempel.sh satz <kennung>" && satz "$2" ;;
check) check ;;
gemessen) [ $# -eq 3 ] || die "Aufruf: stempel.sh gemessen <kennung> <zieldatei>" && gemessen "$2" "$3" ;;
*) die "Aufruf: stempel.sh selbstprobe|werte <lauf>|plan <lauf>|abschluss <lauf> <rc>|satz <kennung>|check|gemessen <kennung> <zieldatei>" ;;
esac

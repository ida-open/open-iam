#!/usr/bin/env bash
# stempel.sh — Stempel je Pruefeinheit: Hash-Funktion samt Eingangsliste und Selbstprobe, Plan mit Uebernahme,
# Abschluss mit Stempel und Bericht, Lauf eines Fixture-Satzes, Pruefung der Stempel (ADR-0070).
# Aufruf: stempel.sh selbstprobe
#         stempel.sh werte <lauf>            (tools/repo/gradle.sh test vor Gradle)
#         stempel.sh plan <lauf>             (Task stempelPlan, gestartet von tools/repo/gradle.sh test)
#         stempel.sh abschluss <lauf> <rc>   (tools/repo/gradle.sh test nach Gradle)
#         stempel.sh satz <kennung>          (Target des Fixture-Satzes mit vorliegender Stichprobenwahl, sofern vorhanden)
#         stempel.sh check                   (make stempel-check)
#         stempel.sh gemessen <kennung> <zieldatei>   (tools/repo/coverage-check.sh)
#         stempel.sh integration [<projekt>]  (make integration-test, make integration-test-<projekt>)
#         stempel.sh form <compose-datei>     (Formpruefung allein; tools/repo/stempel-probe.sh)
#         stempel.sh integration-hash <kennung>  (Hash einer Integrations- oder Generator-Einheit; Probe)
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
# sie nach PASS als stempel/<Kennung>.abdeckung neben den Stempel, der ihr SHA-256 nennt (ADR-0160 Nr. 1), in der
# Stichprobe und bei einer nicht stempelbaren Einheit allein unter build/stempel/abdeckung/. Ein PASS ohne Textform ist
# ERROR. Nach gruenem Abschluss stehen unter build/stempel/abdeckung/ herkunft (je gemessener Einheit
# `<Kennung> TAB <Entscheidung> TAB <Hash oder -> TAB <Ergebnis> TAB <Messdatei>`), module und werkzeug.
# Geltung (SPEC-513 Anm. 6 Satz 2): stempel_gueltig prueft Stempel, Berichtsdateien und Messdatei; passend ist ein
# gueltiger Stempel mit dem Eingangs-Hash der Einheit. Den Dateiaufbau beschreibt harness/sensors/stempel-check.md.
# Eine Stichprobe mit PASS schreibt in keinem Unterbefehl eine Datei unter stempel/ (Satz 6).
# Kopplung: tools/repo/gradle.sh legt <lauf> an und ruft werte und abschluss; build-logic/src/main/kotlin/
# openiam.stempel.gradle.kts schreibt die Huelle, die Module und das Werkzeug, liest den Plan und setzt
# OPENIAM_CONTRACT_BERICHT; repo.mk ruft satz und check; tools/repo/contract-test.sh liest herkunft und Berichte,
# tools/repo/coverage-check.sh liest build/stempel/abdeckung/ und ruft gemessen. abschluss legt den Plan der Saetze
# unter build/stempel/saetze ab, satz liest ihn.
# Integrations- und Generator-Einheiten (SPEC-542 Anm. 10 Nr. 2 bis 5 und Nr. 8 b)): Die Huelle je Einheit schreibt
# build-logic (openiam.integration) nach <lauf>/integration/; abschluss legt sie unter build/stempel/integration/ ab
# und nimmt die Kennungen in build/stempel/einheiten auf. Ein Projekt mit Huelle hat die Einheit
# integration-<projekt>-jdk<z>. Die Einheit ddl-<projekt> hat jedes Projekt mit einer versionierten schema.yaml oder
# before.yaml unter src/integration/fixtures/ddl/, mit oder ohne Huelle; ohne Huelle ist <projekt> der Name seines
# Verzeichnisses. Eingang der Integrationseinheit sind RAHMEN, die Verzeichnisse der Huelle, die Dateien, die
# src/integration/compose.yaml einbringt, INTEGRATION_LAUF und AUSWAHL_LAUF; Eingang der Generator-Einheit je Paar neutrales Schema
# (schema.yaml) und DDL (schema.sql daneben), je Migrationspaar before.yaml, after.yaml, up.sql und down.sql,
# GENERATOR_COMPOSE samt eingebrachten Dateien, INTEGRATION_LAUF, diese Datei und die Make-Dateien. Vor dem Hash prueft
# compose_form die Form
# der Compose-Datei; ein Befund ist Exit 2 im Lauf und Exit 1 in check. integration faehrt die Einheiten ohne passenden
# Stempel und im Aggregat dazu die, die STICHPROBE_INTEGRATION nennt (ADR-0213), schreibt nach PASS den Stempel einer
# Einheit, die keinen passenden hat, und loescht ihn, wenn sie nicht PASS ist. Ohne solche Einheit startet kein Docker.
# Eine Einheit mit Zeile in FREIGABE faehrt mit Auswahl je Testklasse (Nr. 13); Docker prueft dann ihr Laufskript, weil
# eine Einheit, deren Testklassen alle uebernommen sind, es nicht braucht. VOLLER_LAUF=welle-closure, release-kandidat
# oder release faehrt im Aggregat jede solche Einheit, im Release jede, mit allen Testklassen und ohne Stempel, Eintraege
# und Aufzeichnung und schreibt VOLLER_BERICHT; check mit derselben Angabe verlangt diesen Bericht am Commit. Ebenso
# ohne Stempel faehrt eine solche Einheit, die STICHPROBE_INTEGRATION nennt.
# Mit OPENIAM_AUFZEICHNUNG=1 faehrt integration jede gewaehlte Einheit als Probelauf; stempel/ bleibt unveraendert.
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
# Module des Testkits, deren Test-Task den Bericht von make contract-test schreibt (ADR-0094).
BERICHT_MODULE=(blf-testing open-iam-testing)
BERICHT_KOPF='{"gate":"contract-test","status":"PASS"'
# Fixture-Saetze (ADR-0070 Nr. 2 b) und c)): je Kennung das Skript des Laufs (Exit 0 PASS, 1 FAIL, sonst ERROR), die
# Eingaenge (Pathspecs relativ zur Wurzel, durch Leerraum getrennt) und die Namen der Werte aus der Umgebung.
declare -A SATZ_LAUF=([fixtures-architecture-check]=tools/repo/architecture-fixtures.sh
	[fixtures-solid-check]=tools/repo/solid-fixtures.sh [fixtures-coverage-check]=tools/repo/coverage-fixtures.sh
	[fixtures-umzugsbilanz]=tools/repo/umzugsbilanz-fixtures.sh
	[fixtures-spec-abdeckung-selbsttest]=tools/repo/spec-abdeckung-selbsttest.sh
	[fixtures-e2e-report-selbsttest]=tools/repo/e2e-report-selbsttest.sh
	[fixtures-stempel-probe]=tools/repo/stempel-probe.sh [fixtures-integration-probe]=tools/repo/integration-probe.sh
	[fixtures-lokaler-stempel-probe]=tools/repo/lokaler-stempel-probe.sh)
# fixtures-solid-check: Konfiguration, Build und Pruefsummen des Pruefers, Beispiele, Aufruf- und Laufskript, gradle.sh
# mit den Pins, die es liest (Katalog, Wrapper, JDK).
declare -A SATZ_EINGANG=([fixtures-architecture-check]=".a-check.yml tools/repo/architecture-settings.gradle.kts
	tools/repo/architecture-referenzanwendung.gradle.kts
	tools/repo/architecture-check.sh tools/repo/architecture-fixtures.sh tools/repo/architecture/beispiele
	tools/repo/stempel.sh"
	[fixtures-solid-check]="tools/repo/solid/detekt.yml tools/repo/solid/pruefer tools/repo/solid/fixtures
	tools/repo/solid-check.sh tools/repo/solid-fixtures.sh tools/repo/gradle.sh tools/repo/bind-worktree-tools.sh
	gradle/libs.versions.toml gradle.properties
	gradle/wrapper gradle/jvm-targets.properties gradlew tools/repo/tool-pins.txt tools/repo/stempel.sh"
	[fixtures-coverage-check]="build-logic tools/repo/coverage/fixtures tools/repo/coverage-check.sh
	tools/repo/coverage-fixtures.sh gradle/libs.versions.toml gradle/verification-metadata.xml
	gradle/jvm-targets.properties tools/repo/tool-pins.txt tools/repo/stempel.sh"
	[fixtures-umzugsbilanz]="tools/repo/umzugsbilanz.sh tools/repo/umzugsbilanz-fixtures.sh
	tools/repo/umzugsbilanz/fixtures tools/repo/stempel.sh"
	[fixtures-spec-abdeckung-selbsttest]="Makefile repo.mk tools/repo/stempel.sh tools/repo/spec-abdeckung-selbsttest.sh
	tools/repo/spec-abdeckung.sh tools/repo/spec-abdeckung/beispiele.sh tools/repo/umzugsbilanz.sh"
	[fixtures-e2e-report-selbsttest]="tools/repo/e2e-report-selbsttest.sh tools/repo/e2e-report.sh
	tools/repo/e2e-lauf.sh tools/repo/e2e-report/beispiele.sh tools/harness/working-tree-hash.sh tools/repo/stempel.sh"
	[fixtures-stempel-probe]="tools/repo/stempel-probe.sh tools/repo/stempel-kernprobe.sh tools/repo/gradle.sh
	tools/repo/stempel.sh"
	[fixtures-integration-probe]="tools/repo/integration-probe.sh tools/repo/integration-test.sh tools/repo/stempel.sh
	tools/repo/klassenauswahl.sh
	tools/repo/gradle.sh build-logic gradlew gradle.properties gradle/wrapper gradle/jvm-targets.properties
	gradle/libs.versions.toml gradle/verification-metadata.xml tools/repo/tool-pins.txt"
	[fixtures-lokaler-stempel-probe]="tools/repo/lokaler-stempel-probe.sh tools/repo/lokaler-stempel.sh
	tools/repo/d-check-gestempelt.sh tools/repo/build-tools-verify.sh Makefile :(glob)*.mk :(glob)harness/mk/*.mk
	tools/repo/stempel.sh")
declare -A SATZ_WERTE=([fixtures-architecture-check]=A_CHECK_REF)
# Integrations- und Generator-Einheiten (SPEC-542 Anm. 10 Nr. 2 und Nr. 8 b)).
INTEGRATION="$root/build/stempel/integration"
INTEGRATION_LAUF=tools/repo/integration-test.sh
AUSWAHL_LAUF=tools/repo/klassenauswahl.sh
REGELSATZ=tools/repo/aufzeichnung/integration.regelsatz
FREIGABE=tools/repo/aufzeichnung/freigabe.tsv
VOLLER_BERICHT="$root/build/reports/integration-test/voller-lauf.tsv"
GENERATOR_COMPOSE=tools/repo/integration/compose-generator.yaml
SPEC_DATEI=spec/specification.md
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

# lf_am_ende <datei>: wahr, wenn das letzte Byte der Datei LF ist.
lf_am_ende() {
	[ "$(tail -c 1 -- "$1" | wc -l)" -eq 1 ]
}

# datei_summe <datei>: SHA-256 ueber alle Bytes der Datei nach DATEI_SUMME.
datei_summe() {
	DATEI_SUMME="$(sha256sum <"$1")" || die "sha256sum scheitert fuer $1"
	DATEI_SUMME="${DATEI_SUMME%% *}"
	[[ "$DATEI_SUMME" =~ ^[0-9a-f]{64}$ ]] || die "sha256sum liefert keinen Hash fuer $1"
}

# messung_vorhanden <kennung> <hash> <pruefsumme>: wahr fuer eine nicht gemessene Einheit und fuer eine gemessene, deren
# stempel/<kennung>.abdeckung eine regulaere Datei (kein Link) ist, messdatei_form erfuellt und diese Pruefsumme hat.
# check urteilt mit derselben messdatei_form.
messung_vorhanden() {
	local datei="$root/stempel/$1.abdeckung"
	gemessen "$1" || return 0
	[ -f "$datei" ] && [ ! -L "$datei" ] || return 1
	messdatei_form "$datei" "$1" "$2" 2>/dev/null || return 1
	datei_summe "$datei"
	[ "$DATEI_SUMME" = "$3" ]
}

# Arbeitsdateien eines Aufrufs; der Aufruf raeumt sie beim Ende ab.
TMP="$(mktemp -d)" || die "mktemp scheitert"
trap 'rm -rf "$TMP"' EXIT

# git_lokalen_kontext_entfernen: Git sucht seine Repository-Daten am jeweiligen Zielverzeichnis.
git_lokalen_kontext_entfernen() {
	local namen name
	namen="$(git rev-parse --local-env-vars)" || die "git rev-parse --local-env-vars scheitert"
	while IFS= read -r name; do
		unset "$name"
	done <<<"$namen"
	unset GIT_LITERAL_PATHSPECS GIT_GLOB_PATHSPECS GIT_NOGLOB_PATHSPECS GIT_ICASE_PATHSPECS
}

# liste <datei> <git-argument>...: NUL-getrennte Ausgabe von git nach <datei>, Exit 2, wenn git scheitert.
liste() {
	local datei="$1"
	shift
	git "$@" >"$datei" || die "git $* scheitert"
}

# tabelle <wurzel> [<pathspec>...]: Art und SHA-256 der gewaehlten Dateimenge in ART[pfad] und SUMME[pfad].
# Ohne Pathspecs gilt der ganze Arbeitsbaum. Die Tabelle enthaelt vorhandene Dateien.
declare -A ART SUMME
tabelle() {
	local wurzel="$1" pfad zeile anzahl=0
	shift
	local -a dateien=() alle=()
	ART=() SUMME=()
	liste "$TMP/tabelle" -C "$wurzel" ls-files -co --exclude-standard -z -- "$@"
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
	git_lokalen_kontext_entfernen
	unset GIT_DEFAULT_HASH GIT_DEFAULT_REF_FORMAT
	export GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_SYSTEM=/dev/null
	WERTE=()
	git -C "$probe" init -q --template= || die "git init scheitert"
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

# compose_form <datei>: Form der Compose-Datei (relativ zur Wurzel) nach SPEC-542 Anm. 10 Nr. 3. Setzt FORM (je Befund
# eine Zeile `datei:zeile: grund`, leer ohne Befund), QUELLEN (die eingebrachten Dateien relativ zur Wurzel) und BILD
# (das erste `image`). Eine Quelle ausserhalb des Repositorys oder ohne versionierte Datei ist ein Befund.
compose_form() {
	local datei="$1" art a b basis pfad
	FORM="" QUELLEN=() BILD=""
	if [ ! -f "$root/$datei" ] || [ -L "$root/$datei" ]; then
		FORM="$datei:0: Compose-Datei fehlt oder ist keine regulaere Datei"
		return 0
	fi
	awk "$COMPOSE_FORM_AWK" "$root/$datei" >"$TMP/form" || die "awk scheitert"
	basis="${datei%/*}"
	while read -r art a b; do
		case "$art" in
		befund) FORM+="$datei:$a: $b"$'\n' ;;
		image) [ -n "$BILD" ] || BILD="$b" ;;
		quelle)
			pfad="$(pfad_normal "$basis" "$a")"
			if [ -z "$pfad" ] || [ -z "$(git -C "$root" ls-files -- "$pfad")" ]; then
				FORM+="$datei:0: Quelle $a liegt nicht versioniert im Repository"$'\n'
			else
				QUELLEN+=("$pfad")
			fi
			;;
		esac
	done <"$TMP/form"
	FORM="${FORM%$'\n'}"
}

# pfad_normal <basis> <pfad>: <pfad> relativ zu <basis> (beide relativ zur Wurzel) als Pfad relativ zur Wurzel ohne
# `.` und `..`; leer, wenn er absolut ist oder die Wurzel verlaesst.
pfad_normal() {
	local teil
	local -a aus=() ein=()
	case "$2" in /* | ~*) return 0 ;; esac
	IFS='/' read -r -a ein <<<"$1/$2"
	for teil in "${ein[@]}"; do
		case "$teil" in
		'' | .) ;;
		..) [ "${#aus[@]}" -gt 0 ] || return 0; unset 'aus[-1]' ;;
		*) aus+=("$teil") ;;
		esac
	done
	local IFS=/
	echo "${aus[*]}"
}

COMPOSE_FORM_AWK='
	# Formpruefung der Compose-Datei (SPEC-542 Anm. 10 Nr. 3). Ausgabe je Zeile: `befund <zeile> <grund>`,
	# `quelle <pfad>` je eingebrachter Datei (relativ zur Compose-Datei) und `image <dienst> <wert>`.
	function befund(grund) { printf "befund %d %s\n", NR, grund; schlecht = 1 }
	function wert(v) {
		sub(/^[ ]+/, "", v); sub(/[ ]+#.*$/, "", v); sub(/[ ]+$/, "", v)
		if (v ~ /^".*"$/ || v ~ ("^" Q ".*" Q "$")) v = substr(v, 2, length(v) - 2)
		return v
	}
	function erlaubt_dienst(k) {
		return k ~ /^x-/ || k ~ /^(image|command|entrypoint|environment|env_file|ports|expose|volumes|tmpfs|healthcheck|depends_on|networks|configs|secrets|user|working_dir|shm_size|ulimits|labels|mem_limit|cpus)$/
	}
	function kurz_volume(v, quelle) {
		quelle = v; sub(/:.*/, "", quelle)
		if (quelle ~ /^[.\/~]/) print "quelle " quelle
	}
	BEGIN { tiefe = 0; block = -1; Q = "\047" }
	{
		zeile = $0
		sub(/\r$/, "", zeile)
		if (zeile ~ /\t/) befund("Tabulator")
		ohne = zeile; gsub(/\$\$/, "", ohne)
		if (zeile !~ /^[ ]*#/ && index(ohne, "$") > 0) befund("Interpolation ($)")
		match(zeile, /^[ ]*/); ein = RLENGTH
		if (block >= 0) { if (zeile ~ /^[ ]*$/ || ein > block) next; block = -1 }
		if (zeile ~ /^[ ]*(#.*)?$/) next
		if (zeile ~ /^(---|\.\.\.)/) { befund("mehrere Dokumente"); next }
		rest = substr(zeile, ein + 1)
		seq = 0
		if (rest ~ /^- /) { seq = 1; rest = substr(rest, 3); sub(/^[ ]+/, "", rest); ein_inhalt = ein + 2 } else ein_inhalt = ein
		if (rest == "-") { befund("leerer Eintrag"); next }
		schluessel = ""; v = rest
		if (match(rest, /^[A-Za-z0-9_.\/-]+:( |$)/)) {
			schluessel = substr(rest, 1, RLENGTH); sub(/:[ ]*$/, "", schluessel)
			v = substr(rest, RLENGTH + 1)
		} else if (match(rest, /^"[^"]*":( |$)/) || match(rest, "^" Q "[^" Q "]*" Q ":( |$)")) {
			schluessel = substr(rest, 2, RLENGTH - 1); sub("[\"" Q "]:[ ]*$", "", schluessel)
			v = substr(rest, RLENGTH + 1)
		}
		w = wert(v)
		if (w ~ /^[{\[]/ || (schluessel == "" && rest ~ /^[{\[]/)) { befund("Fluss-Schreibweise"); next }
		if (w ~ /^[&*!]/ || rest ~ /^[&*!]/) { befund("Anker, Alias oder Tag"); next }
		if (schluessel == "<<") { befund("Merge-Schluessel"); next }
		if (w ~ /^[|>]/) block = ein
		# Stapel der Schluessel: Ebene je Einrueckung.
		if (seq) {
			while (tiefe > 0 && (ein_t[tiefe] > ein || (ein_t[tiefe] == ein && k_t[tiefe] ~ /^#/))) tiefe--
			eltern = pfad_bis(tiefe)
			if (schluessel == "") { eintrag(eltern, w); next }
			# Abbildung in einer Folge: neue Ebene mit dem Eintrag als Index.
			n_seq[eltern]++
			tiefe++; ein_t[tiefe] = ein; k_t[tiefe] = "#" n_seq[eltern]
			tiefe++; ein_t[tiefe] = ein_inhalt; k_t[tiefe] = schluessel
			schluessel_pruefen(pfad_bis(tiefe - 1), schluessel, w)
			next
		}
		while (tiefe > 0 && ein_t[tiefe] >= ein) tiefe--
		if (schluessel == "") { befund("keine Abbildung"); next }
		eltern = pfad_bis(tiefe)
		tiefe++; ein_t[tiefe] = ein; k_t[tiefe] = schluessel
		schluessel_pruefen(eltern, schluessel, w)
	}
	function pfad_bis(t,   i, p) { p = ""; for (i = 1; i <= t; i++) p = p "/" k_t[i]; return p }
	# eintrag <eltern> <wert>: ein skalarer Eintrag einer Folge.
	function eintrag(eltern, w) {
		if (eltern ~ /^\/services\/[^\/]+\/volumes$/) kurz_volume(w)
		else if (eltern ~ /^\/services\/[^\/]+\/env_file$/) print "quelle " w
	}
	function schluessel_pruefen(eltern, k, w,   n) {
		n = split(eltern, t, "/") - 1
		if (eltern == "") {
			if (k !~ /^(services|networks|volumes|configs|secrets)$/ && k !~ /^x-/) befund("Schluessel " k " auf oberster Ebene")
		} else if (eltern ~ /^\/services\/[^\/]+$/) {
			if (!erlaubt_dienst(k)) befund("Dienst-Schluessel " k)
			else if ((k == "mem_limit" || k == "cpus") && (w == "" || w ~ /^[|>]/)) befund(k " nicht skalar")
			else if (k == "image") print "image " t[3] " " w
			else if (k == "env_file" && w != "") print "quelle " w
		} else if (eltern ~ /^\/volumes\/[^\/]+$/) {
			if (k ~ /^(driver|driver_opts|external)$/) befund("Volume-Schluessel " k)
		} else if (eltern ~ /^\/(configs|secrets)\/[^\/]+$/) {
			if (k != "file") befund(t[2] "-Schluessel " k)
			else print "quelle " w
		} else if (eltern ~ /^\/services\/[^\/]+\/volumes\/#[0-9]+$/) {
			if (k == "type" && w !~ /^(bind|volume|tmpfs)$/) befund("Volume type " w)
			if (k == "type") typ[eltern] = w
			if (k == "source") quelle_lang[eltern] = w
		} else if (eltern ~ /^\/services\/[^\/]+\/env_file\/#[0-9]+$/) {
			if (k == "path") print "quelle " w
		}
	}
	END {
		for (e in quelle_lang) if (typ[e] == "bind") print "quelle " quelle_lang[e]
		for (e in quelle_lang) if (!(e in typ)) printf "befund 0 Volume ohne type\n"
		if (!(NR > 0)) print "befund 0 leere Datei"
	}

'

# integration_einheiten: liest die Huellen unter INTEGRATION und die Paare der Generator-Einheiten nach I_KENNUNGEN
# (Generator-Einheiten zuerst), I_VERZ, I_NAME, I_NUTZT und I_AUSSEN je Kennung; I_PAARE je Generator-Einheit die
# Pfade ihrer Paare, je Zeile einer.
declare -A I_VERZ=() I_NAME=() I_NUTZT=() I_AUSSEN=() I_PAARE=()
I_KENNUNGEN=()
integration_einheiten() {
	local datei kennung art a b name verz q
	local -a ddl=() integ=()
	I_VERZ=() I_NAME=() I_NUTZT=() I_AUSSEN=() I_PAARE=() I_KENNUNGEN=()
	# Paare: jede versionierte oder nicht ignorierte schema.yaml unter src/integration/fixtures/ddl/, schema.sql daneben;
	# Migrationspaare: jede before.yaml dort, after.yaml, up.sql und down.sql daneben.
	liste "$TMP/paare" -C "$root" ls-files -co --exclude-standard -z -- \
		':(glob)**/src/integration/fixtures/ddl/**/schema.yaml' ':(glob)**/src/integration/fixtures/ddl/**/before.yaml'
	while IFS= read -r -d '' datei; do
		verz="${datei%%/src/integration/fixtures/ddl/*}"
		name="${verz##*/}"
		[ -n "${I_VERZ[ddl-$name]+x}" ] || ddl+=("ddl-$name")
		I_VERZ[ddl-$name]="$verz" I_NAME[ddl-$name]="$name"
		if [ "${datei##*/}" = schema.yaml ]; then
			I_PAARE[ddl-$name]+="$datei"$'\n'"${datei%schema.yaml}schema.sql"$'\n'
		else
			q="${datei%before.yaml}"
			I_PAARE[ddl-$name]+="$datei"$'\n'"${q}after.yaml"$'\n'"${q}up.sql"$'\n'"${q}down.sql"$'\n'
		fi
	done < <(LC_ALL=C sort -z "$TMP/paare")
	if [ ! -d "$INTEGRATION" ]; then
		I_KENNUNGEN=("${ddl[@]}")
		return 0
	fi
	for datei in "$INTEGRATION"/integration-*; do
		[ -f "$datei" ] || continue
		kennung="${datei##*/}" name="" verz=""
		while IFS=$'\t' read -r art a b; do
			case "$art" in
			projekt) name="${a##*:}" verz="$b" ;;
			nutzt) I_NUTZT[$kennung]+="$a"$'\n' ;;
			aussen) I_AUSSEN[$kennung]="$a" ;;
			*) die "$datei: unbekannte Zeile $art" ;;
			esac
		done <"$datei"
		[[ "$kennung" =~ ^integration-(.+)-jdk[0-9]+$ ]] && [ "${BASH_REMATCH[1]}" = "$name" ] ||
			die "$datei nennt nicht das Projekt seiner Kennung"
		I_VERZ[$kennung]="$verz" I_NAME[$kennung]="$name"
		integ+=("$kennung")
		[ -z "${I_VERZ[ddl-$name]+x}" ] || [ "${I_VERZ[ddl-$name]}" = "$verz" ] ||
			die "$datei: Projekt $name liegt nicht unter ${I_VERZ[ddl-$name]}"
	done
	I_KENNUNGEN=("${ddl[@]}" "${integ[@]}")
}

# entscheidend: setzt ENTSCHEIDEND auf alles, was ueber den Vergleich je Testklasse entscheidet, aus der einen Aufzaehlung
# in klassenauswahl.sh.
entscheidend() {
	local namen
	namen="$(. "$root/$AUSWAHL_LAUF" && klassenauswahl_dateien "$REGELSATZ")" || die "die Regeln der Auswahl sind nicht lesbar"
	mapfile -t ENTSCHEIDEND <<<"$namen"
}

# integration_hash <kennung> <os> <arch>: Form der Compose-Datei nach FORM; ohne Befund HASH oder GRUND der Einheit.
integration_hash() {
	local kennung="$1" verz="${I_VERZ[$1]}" q compose
	local -a pfade=()
	HASH="" GRUND=""
	WERTE=()
	if [[ "$kennung" == ddl-* ]]; then
		compose_form "$GENERATOR_COMPOSE"
		while IFS= read -r q; do
			[ -z "$q" ] || pfade+=("$q")
		done <<<"${I_PAARE[$kennung]}"
		pfade+=("$GENERATOR_COMPOSE" "$INTEGRATION_LAUF" tools/repo/stempel.sh ':(glob)*.mk' ':(glob)harness/mk/*.mk')
	else
		compose="$verz/src/integration/compose.yaml"
		compose_form "$compose"
		entscheidend
		pfade=("${RAHMEN[@]}" "$INTEGRATION_LAUF" "${ENTSCHEIDEND[@]}")
		[ -z "${I_AUSSEN[$kennung]:-}" ] || GRUND="Quellverzeichnis ausserhalb von $verz: ${I_AUSSEN[$kennung]}"
		while IFS= read -r q; do
			[ -z "$q" ] || pfade+=("$q")
		done <<<"${I_NUTZT[$kennung]:-}"
	fi
	[ -z "$FORM" ] || return 0
	pfade+=("${QUELLEN[@]}")
	[ -z "$GRUND" ] || return 0
	einheit_hash "$root" "$kennung" "$2" "$3" "${pfade[@]}"
}

# vertrag_vorbedingung: der Bericht von make contract-test mit laufstatus 0 und Status PASS (SPEC-081), sonst Exit 2.
vertrag_vorbedingung() {
	local bericht="$root/build/reports/contract-test"
	[ -f "$bericht/laufstatus" ] && [ "$(cat "$bericht/laufstatus")" = 0 ] ||
		die "Vorbedingung: build/reports/contract-test/laufstatus ist nicht 0 — make test und make contract-test"
	bericht_pass "$bericht/contract-test.json" ||
		die "Vorbedingung: build/reports/contract-test/contract-test.json fehlt oder traegt keinen Status PASS — make contract-test"
}

# mit_eintraegen <kennung>: wahr, wenn die Einheit Klasseneintraege benutzt (Zeile in FREIGABE, SPEC-542 Anm. 10 Nr. 13 a)).
mit_eintraegen() {
	[[ "$1" == integration-* ]] && grep -q "^$1"$'\t' "$root/$FREIGABE" 2>/dev/null
}

# voller_lauf_angabe: prueft VOLLER_LAUF, die Angabe des vollen Laufs nach Nr. 13 h).
voller_lauf_angabe() {
	case "${VOLLER_LAUF:-}" in
	'' | welle-closure | release-kandidat | release) ;;
	*) die "VOLLER_LAUF=$VOLLER_LAUF, erwartet welle-closure, release-kandidat, release oder leer" ;;
	esac
}

# voll_faellig <kennung>: wahr, wenn die Einheit mit der Angabe ohne Stempel und Eintraege faehrt; im Release jede.
voll_faellig() {
	[ -n "${VOLLER_LAUF:-}" ] && { [ "$VOLLER_LAUF" = release ] || mit_eintraegen "$1"; }
}

# voller_lauf_bericht <commit> <status-vorher> <rot>: schreibt VOLLER_BERICHT mit Angabe, Commit, Stand des Arbeitsbaums
# und je Einheit aus VOLL Ergebnis und ob Aufzeichnung und Uebernahme an waren, wie ihr Laufskript es berichtet.
voller_lauf_bericht() {
	local kennung an baum=sauber ergebnis=PASS bericht="${VOLLER_BERICHT%/*}"
	[ -z "$2" ] || baum=geaendert
	[ "$3" -eq 0 ] || ergebnis=FAIL
	mkdir -p "$bericht"
	{
		printf 'angabe\t%s\ncommit\t%s\narbeitsbaum\t%s\n' "$VOLLER_LAUF" "$1" "$baum"
		for kennung in "${I_KENNUNGEN[@]}"; do
			[ -n "${VOLL[$kennung]+x}" ] || continue
			an="Aufzeichnung aus, Uebernahme aus"
			if [[ "$kennung" == integration-* ]]; then
				grep -qx "Aufzeichnung aus" "$bericht/$kennung/aufzeichnung.txt" 2>/dev/null &&
					head -n 1 "$bericht/$kennung/auswahl.txt" 2>/dev/null | grep -q "Uebernahme aus" ||
					an="Aufzeichnung oder Uebernahme an"
			fi
			printf 'einheit\t%s\t%s\t%s\n' "$kennung" "${VOLL[$kennung]}" "$an"
		done
		printf 'ergebnis\t%s\n' "$ergebnis"
	} >"$VOLLER_BERICHT"
	cat "$VOLLER_BERICHT"
}

# voller_lauf_check: haelt den Bericht des vollen Laufs gegen Angabe, Commit und jede faellige Einheit; Rueckgabe 1 mit
# dem Grund, wenn er fehlt oder abweicht.
voller_lauf_check() {
	local commit kennung zeile
	[ -f "$VOLLER_BERICHT" ] ||
		{ echo "stempel-check: kein voller Lauf $VOLLER_LAUF — VOLLER_LAUF=$VOLLER_LAUF make integration-test" >&2 && return 1; }
	commit="$(git -C "$root" rev-parse HEAD)" || die "git scheitert"
	for zeile in "angabe"$'\t'"$VOLLER_LAUF" "commit"$'\t'"$commit" "arbeitsbaum"$'\t'"sauber" "ergebnis"$'\t'"PASS"; do
		grep -qxF "$zeile" "$VOLLER_BERICHT" || {
			echo "stempel-check: ${VOLLER_BERICHT#"$root/"} nennt nicht '${zeile/$'\t'/ }'" >&2
			return 1
		}
	done
	for kennung in "${I_KENNUNGEN[@]}"; do
		voll_faellig "$kennung" || continue
		grep -qxF "einheit"$'\t'"$kennung"$'\t'"PASS"$'\t'"Aufzeichnung aus, Uebernahme aus" "$VOLLER_BERICHT" || {
			echo "stempel-check: $kennung ohne vollen Lauf ohne Aufzeichnung und Uebernahme in ${VOLLER_BERICHT#"$root/"}" >&2
			return 1
		}
	done
}

# integration [<projekt>]: Lauf der Integrations- und Generator-Einheiten (SPEC-542 Anm. 10 Nr. 4).
integration() {
	local auswahl="${1:-}" kennung os arch rc status modus baum commit rot=0 fehler=0 probelauf="${OPENIAM_AUFZEICHNUNG:-0}"
	local -a gewaehlt=() formfehler=()
	declare -A ENTSCHEIDUNG=() H=() G=() VOLL=()
	if entzug_offen; then die "offener Belegentzug — make test"; fi
	case "$probelauf" in
	0 | 1) ;;
	*) die "OPENIAM_AUFZEICHNUNG=$probelauf, erwartet 1, 0 oder leer" ;;
	esac
	[ "$probelauf" = 0 ] || [ -z "${OPENIAM_DURCHSTICH_ABDECKUNG:-}" ] ||
		die "OPENIAM_AUFZEICHNUNG und OPENIAM_DURCHSTICH_ABDECKUNG schliessen sich aus"
	voller_lauf_angabe
	if [ -n "${VOLLER_LAUF:-}" ]; then
		[ -z "$auswahl" ] && [ "$probelauf" = 0 ] && [ -z "${OPENIAM_DURCHSTICH_ABDECKUNG:-}" ] ||
			die "VOLLER_LAUF gilt allein fuer make integration-test ohne Aufzeichnung und Abdeckung"
		rm -f "$VOLLER_BERICHT"
		commit="$(git -C "$root" rev-parse HEAD)" || die "git scheitert"
		baum="$(git -C "$root" status --porcelain)" || die "git scheitert"
	fi
	# Einen Stempel schreibt allein der Lauf mit Freigabe und der volle ohne Auswahl, mit den Eintraegen des Benutzers.
	case "${OPENIAM_KLASSENAUSWAHL_MODUS:-auswahl}" in
	auswahl | aus) ;;
	freigabelauf) die "ein Freigabelauf schreibt keinen Stempel — make klassenauswahl-freigabe" ;;
	voll) die "den vollen Lauf gegen die Eintraege nennt VOLLER_LAUF oder STICHPROBE_INTEGRATION" ;;
	*) die "OPENIAM_KLASSENAUSWAHL_MODUS=$OPENIAM_KLASSENAUSWAHL_MODUS, erwartet auswahl, aus oder leer" ;;
	esac
	[ -z "${OPENIAM_KLASSENAUSWAHL_ABLAGE:-}" ] || die "OPENIAM_KLASSENAUSWAHL_ABLAGE gilt nicht fuer make integration-test"
	[ -z "${OPENIAM_DURCHSTICH_ABDECKUNG:-}" ] || die "ein Messlauf schreibt keinen Stempel — make durchstich-abdeckung"
	selbstprobe
	[ -d "$INTEGRATION" ] || die "Vorbedingung: $INTEGRATION fehlt — make test"
	integration_einheiten
	for kennung in "${I_KENNUNGEN[@]}"; do
		[ -n "$auswahl" ] && [ "${I_NAME[$kennung]}" != "$auswahl" ] || gewaehlt+=("$kennung")
	done
	if [ -n "$auswahl" ] && [ "${#gewaehlt[@]}" -eq 0 ]; then
		die "Vorbedingung: keine Huelle einer Einheit von $auswahl aus make test"
	fi
	if [ -n "${STICHPROBE_INTEGRATION:-}" ] && [ -z "${I_VERZ[$STICHPROBE_INTEGRATION]+x}" ]; then
		die "STICHPROBE_INTEGRATION: $STICHPROBE_INTEGRATION ist keine Integrations- oder Generator-Einheit"
	fi
	vertrag_vorbedingung
	tabelle "$root"
	os="$(uname -s)" || die "uname scheitert"
	arch="$(uname -m)" || die "uname scheitert"
	for kennung in "${gewaehlt[@]}"; do
		integration_hash "$kennung" "$os" "$arch"
		if [ -n "$FORM" ]; then
			formfehler+=("$FORM")
			continue
		fi
		H[$kennung]="$HASH" G[$kennung]="$GRUND"
		if [ -n "$GRUND" ]; then
			ENTSCHEIDUNG[$kennung]=nicht-stempelbar
			continue
		fi
		stempel_lesen "$root/stempel/$kennung" "$kennung"
		if [ -n "$STEMPEL_HASH" ] && [ "$STEMPEL_HASH" = "$HASH" ]; then
			ENTSCHEIDUNG[$kennung]=uebernommen
		else
			ENTSCHEIDUNG[$kennung]=gelaufen
		fi
	done
	if [ "${#formfehler[@]}" -gt 0 ]; then
		printf 'integration: Form der Compose-Datei verletzt (SPEC-542 Anm. 10 Nr. 3):\n' >&2
		printf '%s\n' "${formfehler[@]}" >&2
		exit 2
	fi
	# Stichprobe von Hand, allein im Aggregat: STICHPROBE_INTEGRATION nennt eine Einheit, die trotz passendem Stempel
	# faehrt. Eine Einheit ohne passenden Stempel faehrt ohnehin und schreibt ihn.
	if [ -z "$auswahl" ] && [ -n "${STICHPROBE_INTEGRATION:-}" ] &&
		mit_eintraegen "$STICHPROBE_INTEGRATION"; then
		ENTSCHEIDUNG[$STICHPROBE_INTEGRATION]=voll
	elif [ -z "$auswahl" ] && [ -n "${STICHPROBE_INTEGRATION:-}" ] &&
		[ "${ENTSCHEIDUNG[$STICHPROBE_INTEGRATION]}" = uebernommen ]; then
		ENTSCHEIDUNG[$STICHPROBE_INTEGRATION]=stichprobe
	fi
	for kennung in "${gewaehlt[@]}"; do
		! voll_faellig "$kennung" || ENTSCHEIDUNG[$kennung]=voll
	done
	# Mit Schalter faehrt jede gewaehlte Einheit als Probelauf: Er liest und schreibt keinen Stempel.
	if [ "$probelauf" = 1 ]; then
		for kennung in "${gewaehlt[@]}"; do ENTSCHEIDUNG[$kennung]=probelauf; done
	fi
	for kennung in "${gewaehlt[@]}"; do
		[ "${ENTSCHEIDUNG[$kennung]}" = uebernommen ] && continue
		case "${ENTSCHEIDUNG[$kennung]}" in gelaufen | nicht-stempelbar) ! mit_eintraegen "$kennung" || continue ;; esac
		docker info >/dev/null 2>&1 || die "Docker fehlt oder antwortet nicht"
		break
	done
	for kennung in "${gewaehlt[@]}"; do
		case "${ENTSCHEIDUNG[$kennung]}" in
		uebernommen)
			echo "integration: $kennung uebernommen PASS (stempel/$kennung, ${H[$kennung]})"
			continue
			;;
		esac
		rc=0 modus="${OPENIAM_KLASSENAUSWAHL_MODUS:-auswahl}"
		[ "${ENTSCHEIDUNG[$kennung]}" != voll ] || modus=voll
		if [[ "$kennung" == ddl-* ]]; then
			compose_form "$GENERATOR_COMPOSE"
			bash "$root/$INTEGRATION_LAUF" ddl "${I_VERZ[$kennung]}" "$BILD" || rc=$?
		else
			OPENIAM_KLASSENAUSWAHL_MODUS="$modus" \
				bash "$root/$INTEGRATION_LAUF" integration "${I_NAME[$kennung]}" "$kennung" "${I_VERZ[$kennung]}" || rc=$?
		fi
		case "$rc" in 0) status=PASS ;; 1) status=FAIL ;; *) status=ERROR ;; esac
		if [ "${ENTSCHEIDUNG[$kennung]}" = probelauf ]; then
			echo "integration: $kennung Probelauf mit Aufzeichnung $status, kein Stempel"
		elif [ "${ENTSCHEIDUNG[$kennung]}" = voll ]; then
			echo "integration: $kennung voller Lauf $status, ohne Stempel"
			VOLL[$kennung]="$status"
			[ "$status" = PASS ] || loeschen "$kennung" voll - "ist im vollen Lauf $status" || fehler=1
		elif [ "${ENTSCHEIDUNG[$kennung]}" = nicht-stempelbar ]; then
			echo "integration: $kennung nicht stempelbar (${G[$kennung]}) $status"
		else
			echo "integration: $kennung ${ENTSCHEIDUNG[$kennung]} $status (${H[$kennung]})"
			mkdir -p "$root/stempel"
			if [ "$status" = PASS ]; then
				[ "${ENTSCHEIDUNG[$kennung]}" = stichprobe ] ||
					stempel_schreiben "$root/stempel/$kennung" "$kennung" "${H[$kennung]}"
			else
				loeschen "$kennung" "${ENTSCHEIDUNG[$kennung]}" "${H[$kennung]}" "ist $status" || fehler=1
			fi
		fi
		case "$status" in PASS) ;; FAIL) rot=1 ;; *) [ "$rot" -eq 2 ] || rot=2 ;; esac
	done
	[ -z "${VOLLER_LAUF:-}" ] || voller_lauf_bericht "$commit" "$baum" "$rot"
	[ "$fehler" -eq 0 ] || die "Stempel konnte nicht geloescht werden"
	[ "$rot" -ne 2 ] || exit 2
	[ "$rot" -eq 0 ] || exit 1
	if [ "$probelauf" = 1 ]; then
		echo "integration: ${#gewaehlt[@]} Einheit(en) PASS, Probelauf mit Aufzeichnung, kein Nachweis"
		return
	fi
	echo "integration: ${#gewaehlt[@]} Einheit(en) PASS"
}

# adapter_zeile <Titel>: setzt ZEILE_NAMEN auf die Namen der Zeile „<Titel>“ der Spezifikation, je Zeile einer;
# Rueckgabe 1, wenn die Datei oder die Zeile fehlt.
adapter_zeile() {
	local zeile
	ZEILE_NAMEN=""
	zeile="$(grep -m 1 "^   \*\*$1:\*\* " "$root/$SPEC_DATEI" 2>/dev/null)" || return 1
	zeile="${zeile#*:\*\* }"
	[ "$zeile" != keine. ] || return 0
	ZEILE_NAMEN="$(grep -oE '`[^`]+`' <<<"$zeile" | tr -d '`')" || true
}

# integration_check: Teil von check fuer die Einheiten nach SPEC-542 Anm. 10 Nr. 5 und die Zeilen „Umgestellte
# Adapter“ und „Teilweise umgestellte Adapter“ nach Nr. 9: Jedes Projekt mit Quellsatz integration steht in genau
# einer, jeder Name dort hat den Quellsatz. Setzt BEFUND_I auf 1 bei einem Befund.
integration_check() {
	local kennung os arch name titel namen=""
	BEFUND_I=0
	integration_einheiten
	for titel in "Umgestellte Adapter" "Teilweise umgestellte Adapter"; do
		if adapter_zeile "$titel"; then
			while IFS= read -r name; do
				[ -z "$name" ] || namen+="$titel"$'\t'"$name"$'\n'
			done <<<"$ZEILE_NAMEN"
		elif [ "${#I_KENNUNGEN[@]}" -gt 0 ]; then
			echo "stempel-check: Zeile $titel fehlt in $SPEC_DATEI" >&2
			BEFUND_I=1
		fi
	done
	[ "${#I_KENNUNGEN[@]}" -gt 0 ] || [ -n "$namen" ] || return 0
	os="$(uname -s)" || die "uname scheitert"
	arch="$(uname -m)" || die "uname scheitert"
	for kennung in "${I_KENNUNGEN[@]}"; do
		integration_hash "$kennung" "$os" "$arch"
		if [ -n "$FORM" ]; then
			echo "stempel-check: $kennung: Form der Compose-Datei verletzt" >&2
			printf '%s\n' "$FORM" >&2
			BEFUND_I=1
			continue
		fi
		stempel_lesen "$root/stempel/$kennung" "$kennung"
		if [ -n "$GRUND" ]; then
			echo "stempel-check: $kennung nicht stempelbar ($GRUND)"
		elif [ -z "$STEMPEL_HASH" ]; then
			echo "stempel-check: $kennung ohne Stempel — make integration-test"
		elif [ "$STEMPEL_HASH" != "$HASH" ]; then
			echo "stempel-check: $kennung Stempel ungueltig ($STEMPEL_HASH, Eingang $HASH) — make integration-test"
		fi
	done
	declare -A MIT=() GENANNT=()
	for kennung in "${I_KENNUNGEN[@]}"; do
		[[ "$kennung" == integration-* ]] && MIT[${I_NAME[$kennung]}]=1
	done
	while IFS=$'\t' read -r titel name; do
		[ -n "$name" ] || continue
		if [ -n "${GENANNT[$name]+x}" ]; then
			echo "stempel-check: $SPEC_DATEI nennt $name unter ${GENANNT[$name]} und unter $titel" >&2
			BEFUND_I=1
			continue
		fi
		GENANNT[$name]="$titel"
		if [ -z "${MIT[$name]+x}" ]; then
			echo "stempel-check: $SPEC_DATEI nennt $name unter $titel, es hat keinen Quellsatz integration" >&2
			BEFUND_I=1
		fi
	done <<<"$namen"
	for name in "${!MIT[@]}"; do
		[ -z "${GENANNT[$name]+x}" ] || continue
		echo "stempel-check: $name hat den Quellsatz integration und fehlt unter Umgestellte Adapter und unter" \
			"Teilweise umgestellte Adapter in $SPEC_DATEI" >&2
		BEFUND_I=1
	done
}

# stempel_schreiben <ziel> <kennung> <hash> [<messdatei>]: der Stempel nach PASS; bei einer gemessenen Einheit nennt er
# das SHA-256 ihrer Messdatei.
stempel_schreiben() {
	local summe=""
	if [ -n "${4:-}" ]; then
		datei_summe "$4"
		summe="messdatei $DATEI_SUMME"$'\n'
	fi
	printf 'format %s\neinheit %s\nhash %s\n%sergebnis PASS\n' "$FORMAT" "$2" "$3" "$summe" >"$1"
}

# stempel_lesen <datei> <kennung>: prueft den Aufbau eines Stempels. STEMPEL_HASH und bei einer gemessenen Einheit
# STEMPEL_SUMME (Pruefsumme der Messdatei) tragen seine Angaben; bei einem Verstoss sind beide leer, und STEMPEL_BEFUND
# nennt ihn.
stempel_lesen() {
	local datei="$1" kennung="$2" zeile n=0 hash="" summe=""
	local -a soll=("format $FORMAT" "einheit $kennung" hash "ergebnis PASS")
	! gemessen "$kennung" || soll=("${soll[@]:0:3}" messdatei "ergebnis PASS")
	STEMPEL_HASH="" STEMPEL_SUMME="" STEMPEL_BEFUND=""
	[ -f "$datei" ] && [ ! -L "$datei" ] || { STEMPEL_BEFUND="keine Datei" && return 0; }
	while IFS= read -r zeile || [ -n "$zeile" ]; do
		if [ "$n" -ge "${#soll[@]}" ]; then
			STEMPEL_BEFUND="unbekanntes Feld: $zeile" && return 0
		fi
		case "${soll[$n]}" in
		hash | messdatei)
			[[ "$zeile" =~ ^${soll[$n]}\ ([0123456789abcdef]{64})$ ]] ||
				{ STEMPEL_BEFUND="Zeile $((n + 1)) ist nicht '${soll[$n]} <64 Hex>': $zeile" && return 0; }
			if [ "${soll[$n]}" = hash ]; then hash="${BASH_REMATCH[1]}"; else summe="${BASH_REMATCH[1]}"; fi
			;;
		*)
			[ "$zeile" = "${soll[$n]}" ] ||
				{ STEMPEL_BEFUND="Zeile $((n + 1)) ist nicht '${soll[$n]}': $zeile" && return 0; }
			;;
		esac
		n=$((n + 1))
	done <"$datei"
	[ "$n" -eq "${#soll[@]}" ] || { STEMPEL_BEFUND="$n von ${#soll[@]} Zeilen" && return 0; }
	lf_am_ende "$datei" || { STEMPEL_BEFUND="letzte Zeile ohne LF" && return 0; }
	STEMPEL_HASH="$hash" STEMPEL_SUMME="$summe"
}

# stempel_gueltig <kennung>: wahr, wenn stempel/<kennung> dem Aufbau folgt und die Dateien der Beleggruppe zu ihm
# gehoeren; STEMPEL_HASH traegt dann seinen Eingangs-Hash.
stempel_gueltig() {
	stempel_lesen "$root/stempel/$1" "$1"
	[ -n "$STEMPEL_HASH" ] && bericht_vorhanden "$1" && messung_vorhanden "$1" "$STEMPEL_HASH" "$STEMPEL_SUMME"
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
# `-`). Eine Einheit mit passendem Stempel wird uebernommen (ADR-0210); faehrt sie trotzdem, nennt <lauf>/stichprobe sie.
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
	local -a kennungen=()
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
			if stempel_gueltig "$kennung" && [ "$STEMPEL_HASH" = "${H[$kennung]}" ]; then
				ENTSCHEIDUNG[$kennung]="uebernommen"
			else
				ENTSCHEIDUNG[$kennung]="gelaufen"
			fi
		fi
	done
	WERTE=()
	# Stichprobe von Hand: Allein <lauf>/stichprobe nennt Einheiten, die trotz passendem Stempel fahren.
	local -a stichprobe=()
	if [ -s "$lauf/stichprobe" ]; then
		IFS=',' read -r -a stichprobe <"$lauf/stichprobe"
		for kennung in "${stichprobe[@]}"; do
			case "$kennung" in
			integration-* | ddl-*) die "STICHPROBE: $kennung ist eine Integrations- oder Generator-Einheit — STICHPROBE_INTEGRATION mit make integration-test" ;;
			esac
			[ "${ENTSCHEIDUNG[$kennung]:-}" = uebernommen ] || die "STICHPROBE: $kennung hat keinen passenden Stempel"
		done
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

# fehlabschluss <kennung> <entscheidung> <hash> <rc>: ein gültiger Stempel zu einem anderen Eingang behält seine Gruppe.
fehlabschluss() {
	local kennung="$1" hash="$3"
	if [[ "$hash" =~ ^[0-9a-f]{64}$ ]] && stempel_gueltig "$kennung" && [ "$STEMPEL_HASH" != "$hash" ]; then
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
		stempel_schreiben "$gruppe/stempel" "$kennung" "$hash" "$messung"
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
	local -a stichprobe=() neu=() berichte=() frische=()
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
			if [ "$entscheidung" != gelaufen ]; then
				datei="build/stempel/abdeckung/$kennung.abdeckung"
				[ -z "$MESSUNG" ] || frische+=("$MESSUNG")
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
		fi
		[ "$status" = PASS ] || rot=1
	done <"$lauf/plan"
	[ "$ausgabefehler" -eq 0 ] || die "Testabschluss: Ausgabe oder Entwertung fehlgeschlagen"
	mkdir -p "$root/build/stempel" "$root/stempel" "$ziel" || die "Ausgabeverzeichnisse konnten nicht angelegt werden"
	berichte_ablage "$ziel" "${berichte[@]}" || die "Vertragsberichte konnten nicht abgelegt werden"
	integration_ablage "$lauf" || die "Huellen der Integrationseinheiten konnten nicht abgelegt werden"
	integration_einheiten
	for kennung in "${I_KENNUNGEN[@]}"; do einheiten+="$kennung"$'\n'; done
	printf '%s' "$saetze" >"$root/build/stempel/saetze.neu"
	printf '%s' "$einheiten" >"$root/build/stempel/einheiten.neu"
	mv "$root/build/stempel/saetze.neu" "$root/build/stempel/saetze"
	mv "$root/build/stempel/einheiten.neu" "$root/build/stempel/einheiten"
	if [ "${#stichprobe[@]}" -gt 0 ]; then
		echo "stempel: Stichprobe nach STICHPROBE: ${stichprobe[*]}"
	fi
	echo "stempel: $uebernommen von $stempelbar stempelbaren Einheiten uebernommen"
	[ "$rc" -eq 0 ] || rot=1
	printf '%s\n' "$rot" >"$ziel/laufstatus.neu" || die "Abschlussstatus konnte nicht vorbereitet werden"
	if [ "$rot" -eq 0 ]; then
		stempel_ablage "$ziel" "${neu[@]}"
		messung_ablage "$lauf" "$messungen" "${frische[@]}" || die "Herkunft der Messung konnte nicht abgelegt werden"
	else
		[ ! -d "$ziel/laufstatus" ] || die "Abschlussstatus ist ein Verzeichnis"
		mv "$ziel/laufstatus.neu" "$ziel/laufstatus" || die "Abschlussstatus konnte nicht abgelegt werden"
	fi
	return "$rot"
}

# integration_ablage <lauf>: ersetzt INTEGRATION durch <lauf>/integration/ (Huellen der Integrationseinheiten aus
# build-logic, openiam.integration); ohne dieses Verzeichnis entfaellt INTEGRATION.
integration_ablage() {
	rm -rf "$INTEGRATION" || return 1
	[ -d "$1/integration" ] || return 0
	mkdir -p "${INTEGRATION%/*}" && cp -R "$1/integration" "$INTEGRATION"
}

# messung_ablage <lauf> <herkunft> [<frische messdatei>]...: build/stempel/abdeckung/ mit herkunft, module, werkzeug und
# den Messdateien der Stichprobe und der nicht stempelbaren Einheiten; herkunft entsteht zuletzt.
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
# schreibt nach PASS den Stempel, ausser in der Stichprobe, und loescht ihn, wenn der Satz nicht PASS ist. Stichprobe
# ist der Satz, wenn build/stempel/saetze ihn mit gleichem Hash so nennt; ohne diese Zeile entscheidet allein der
# Stempel.
satz() {
	local kennung="$1" entscheidung os arch hash status rc=0 k e h
	[ -n "${SATZ_LAUF[$kennung]+x}" ] || die "kein Fixture-Satz: $kennung"
	selbstprobe
	git_lokalen_kontext_entfernen
	os="$(uname -s)" || die "uname scheitert"
	arch="$(uname -m)" || die "uname scheitert"
	satz_eingang "$kennung"
	satz_werte "$kennung" -
	GIT_WORK_TREE="$root" tabelle "$root" "${EINGANG[@]}"
	GIT_WORK_TREE="$root" einheit_hash "$root" "$kennung" "$os" "$arch" "${EINGANG[@]}"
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
			[ "$entscheidung" = stichprobe ] || stempel_schreiben "$root/stempel/$kennung" "$kennung" "$hash"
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
# `klasse <16 Hex> <Name> <Proben aus 0 und 1 mit mindestens einer 1>`, aufsteigend nach Name, dann Kennung, in
# Byte-Ordnung, jede Klasse (Name und Kennung) einmal, die letzte Zeile mit LF. <Name> ist der JVM-Name einer Klasse
# unter io/github/pt9912/openiam/. Meldet die erste abweichende Zeile mit ihrem Grund.
messdatei_form() {
	LC_ALL=C awk -v k="$2" -v h="$3" -v f="$FORMAT" -v d="stempel/${1##*/}" '
		function fehler(grund) { printf "stempel-check: %s Zeile %d: %s\n", d, NR, grund > "/dev/stderr"; schlecht = 1; exit 1 }
		NR == 1 { if ($0 != "format " f) fehler("nicht format " f); next }
		NR == 2 { if ($0 != "einheit " k) fehler("nicht einheit " k); next }
		NR == 3 { if ($0 != "hash " h) fehler("nicht der Hash des Stempels"); next }
		{
			n = split($0, t, " ")
			t[2] = t[2] ""
			if ($0 !~ /^klasse [0-9a-f]+ [^ ]+ [01]+$/ || n != 4 || length(t[2]) != 16)
				fehler("keine Zeile klasse mit Kennung, Name und Proben")
			if (t[3] !~ /^io\/github\/pt9912\/openiam(\/[^[:space:][:cntrl:].;[\/]+)+$/)
				fehler("kein Klassenname unter io/github/pt9912/openiam/")
			if (t[4] !~ /1/) fehler("Klasse ohne ausgefuehrte Probe")
			if (NR > 4 && t[3] == name && t[2] == id) fehler("Klasse doppelt")
			if (NR > 4 && (t[3] < name || (t[3] == name && t[2] < id))) fehler("nicht in Byte-Ordnung")
			name = t[3]; id = t[2]
		}
		END {
			if (!schlecht && NR < 3) {
				printf "stempel-check: %s: Kopf unvollstaendig\n", d > "/dev/stderr"
				exit 1
			}
		}
	' "$1" || return 1
	lf_am_ende "$1" || { echo "stempel-check: stempel/${1##*/}: letzte Zeile ohne LF" >&2 && return 1; }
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
			else
				messdatei_form "$datei" "$k" "$STEMPEL_HASH" || befund=1
				datei_summe "$datei"
				if [ "$DATEI_SUMME" != "$STEMPEL_SUMME" ]; then
					echo "stempel-check: stempel/$kennung hat eine andere Pruefsumme, als stempel/$k nennt" >&2
					befund=1
				fi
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
		local -a gruppe=()
		[ -z "${BERICHT_KENNUNG[$kennung]+x}" ] || gruppe+=("$datei.bericht.json" "$datei.bericht.xml")
		! gemessen "$kennung" || gruppe+=("$datei.abdeckung")
		for k in "${gruppe[@]}"; do
			[ ! -e "$k" ] && [ ! -L "$k" ] || continue
			echo "stempel-check: stempel/$kennung ohne stempel/${k##*/}" >&2
			befund=1
		done
	done
	tabelle "$root"
	integration_check
	[ "$BEFUND_I" -eq 0 ] || befund=1
	voller_lauf_angabe
	[ -z "${VOLLER_LAUF:-}" ] || voller_lauf_check || befund=1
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
integration) [ $# -le 2 ] || die "Aufruf: stempel.sh integration [<projekt>]" && integration "${2:-}" ;;
form)
	[ $# -eq 2 ] || die "Aufruf: stempel.sh form <compose-datei>"
	compose_form "$2"
	[ -z "$FORM" ] || { printf '%s\n' "$FORM" >&2 && exit 2; }
	for q in "${QUELLEN[@]}"; do printf 'quelle %s\n' "$q"; done
	;;
integration-hash)
	[ $# -eq 2 ] || die "Aufruf: stempel.sh integration-hash <kennung>"
	integration_einheiten
	[ -n "${I_VERZ[$2]+x}" ] || die "keine Einheit $2"
	tabelle "$root"
	integration_hash "$2" "$(uname -s)" "$(uname -m)"
	[ -z "$FORM" ] || { printf '%s\n' "$FORM" >&2 && exit 2; }
	echo "${HASH:-nicht-stempelbar ($GRUND)}"
	;;
*) die "Aufruf: stempel.sh selbstprobe|werte <lauf>|plan <lauf>|abschluss <lauf> <rc>|satz <kennung>|check|gemessen <kennung> <zieldatei>|integration [<projekt>]|form <datei>|integration-hash <kennung>" ;;
esac

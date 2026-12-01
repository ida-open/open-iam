#!/usr/bin/env bash
# stempel.sh — Stempel je Pruefeinheit: Hash-Funktion samt Eingangsliste und Selbstprobe, Plan mit Stichprobe,
# Abschluss mit Stempel und Bericht, Pruefung der Stempel (ADR-0070).
# Aufruf: stempel.sh selbstprobe
#         stempel.sh plan <lauf>             (Task stempelPlan, gestartet von tools/repo/gradle.sh test)
#         stempel.sh abschluss <lauf> <rc>   (tools/repo/gradle.sh test nach Gradle)
#         stempel.sh check                   (make stempel-check)
# Einheit ist ein Test-Task `test` oder `testJdk<n>` eines Projekts mit Testquellen, Kennung test-<projekt>-jdk<n>.
# Eingang einer Einheit sind RAHMEN, diese Datei und die Verzeichnisse der Projekte ihrer Huelle; die Huelle schreibt
# jedes Projekt nach <lauf>/huelle/ (build-logic, openiam.stempel). Alles Uebrige ist kein Eingang.
# Dateimenge: git ls-files -co --exclude-standard; Inhalt und Ausfuehrbar-Bit aus dem Arbeitsbaum. Serialisierung, je
# Feld mit NUL abgeschlossen: Format-Version, Kennung, Betriebssystem, Architektur, dann je Datei in Byte-Ordnung Pfad,
# Art (f, ausfuehrbar x) und SHA-256; der Hash ist das SHA-256 dieser Folge.
# Nicht stempelbar ist eine Einheit mit symbolischem Link, Gitlink oder ignorierter Datei ausserhalb von build/,
# .gradle/ und .kotlin/ unter ihren Eingaengen oder mit Quell- oder Ressourcenverzeichnis eines Projekts der Huelle
# ausserhalb seines Projektverzeichnisses; sie faehrt und bekommt keinen Stempel.
# Exit 2: ein Werkzeug scheitert, einer Datei fehlt die Pruefsumme, die Selbstprobe weicht ab, Aufruf oder Eingabe
# fehlerhaft. Exit 1: abschluss mit einer Einheit, die nicht PASS ist, oder Gradle rot; check mit einem Befund.
# Kopplung: tools/repo/gradle.sh legt <lauf> an und ruft abschluss; build-logic/src/main/kotlin/openiam.stempel.gradle.kts
# schreibt die Huelle und liest den Plan; repo.mk ruft check.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
FORMAT=1
# Eingangsliste des Rahmens (Pathspecs relativ zur Wurzel); die Hash-Funktion selbst steht darin.
RAHMEN=(build-logic settings.gradle.kts build.gradle.kts gradle.properties gradle gradlew tools/repo/tool-pins.txt
	tools/repo/gradle.sh tools/repo/stempel.sh Makefile ':(glob)*.mk' ':(glob)harness/mk/*.mk')
# Hash des festen Baums der Selbstprobe.
SELBSTPROBE_HASH=7295fb9bbf3afd81b8521f0fecf76d9d4834e10164a61680c0ae4a47e13e7050
STICHPROBE_ZAHL=2

die() {
	echo "stempel.sh: $*" >&2
	exit 2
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
	local probe="$1" basis
	export GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null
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
			STEMPEL_BEFUND="unbekanntes Feld: $zeile" && return 0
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

# plan <lauf>: liest <lauf>/huelle/*, schreibt <lauf>/plan mit je Einheit
# kennung TAB taskpfad TAB projektverzeichnis TAB entscheidung TAB hash TAB grund.
plan() {
	local lauf="$1" datei art a b projekt kennung task verz q os arch zeile
	[ -d "$lauf/huelle" ] || die "$lauf/huelle fehlt"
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
	tabelle "$root"
	os="$(uname -s)" || die "uname scheitert"
	arch="$(uname -m)" || die "uname scheitert"
	local -a passend=() kennungen=()
	declare -A ENTSCHEIDUNG=() H=() G=()
	mapfile -t kennungen < <(printf '%s\n' "${!EINHEIT_TASK[@]}" | LC_ALL=C sort)
	for kennung in "${kennungen[@]}"; do
		[ -n "$kennung" ] || continue
		projekt="${EINHEIT_PROJEKT[$kennung]}"
		local -a pfade=("${RAHMEN[@]}")
		G[$kennung]=""
		while IFS= read -r q; do
			[ -n "$q" ] || continue
			[ -n "${VERZ[$q]+x}" ] || { G[$kennung]="keine Huelle zu $q" && break; }
			[ -z "${AUSSEN[$q]:-}" ] || { G[$kennung]="Quellverzeichnis ausserhalb von $q: ${AUSSEN[$q]}" && break; }
			pfade+=("${VERZ[$q]}")
		done <<<"${NUTZT[$projekt]:-}"
		H[$kennung]=""
		if [ -z "${G[$kennung]}" ]; then
			einheit_hash "$root" "$kennung" "$os" "$arch" "${pfade[@]}"
			H[$kennung]="$HASH" G[$kennung]="$GRUND"
		fi
		if [ -n "${G[$kennung]}" ]; then
			ENTSCHEIDUNG[$kennung]="nicht-stempelbar"
		else
			stempel_lesen "$root/stempel/$kennung" "$kennung"
			if [ -n "$STEMPEL_HASH" ] && [ "$STEMPEL_HASH" = "${H[$kennung]}" ]; then
				ENTSCHEIDUNG[$kennung]="uebernommen"
				passend+=("$kennung")
			else
				ENTSCHEIDUNG[$kennung]="gelaufen"
			fi
		fi
	done
	# Stichprobe: <lauf>/stichprobe nennt sie fest, sonst folgt sie dem Hash des Arbeitsbaums ohne stempel/.
	local -a stichprobe=()
	if [ -s "$lauf/stichprobe" ]; then
		IFS=',' read -r -a stichprobe <"$lauf/stichprobe"
		for kennung in "${stichprobe[@]}"; do
			[ "${ENTSCHEIDUNG[$kennung]:-}" = uebernommen ] || die "STICHPROBE: $kennung hat keinen passenden Stempel"
		done
	elif [ "${#passend[@]}" -le "$STICHPROBE_ZAHL" ]; then
		stichprobe=("${passend[@]}")
	else
		arbeitsbaum_hash
		local i1=$((16#${HASH:0:8} % ${#passend[@]})) i2=$((16#${HASH:8:8} % (${#passend[@]} - 1)))
		[ "$i2" -lt "$i1" ] || i2=$((i2 + 1))
		stichprobe=("${passend[$i1]}" "${passend[$i2]}")
	fi
	for kennung in "${stichprobe[@]}"; do ENTSCHEIDUNG[$kennung]=stichprobe; done
	: >"$lauf/plan.neu"
	for kennung in "${kennungen[@]}"; do
		[ -n "$kennung" ] || continue
		projekt="${EINHEIT_PROJEKT[$kennung]}"
		task="${EINHEIT_TASK[$kennung]}"
		verz="${VERZ[$projekt]}"
		if [ "${ENTSCHEIDUNG[$kennung]}" != uebernommen ]; then
			rm -rf "${root:?}/$verz/build/test-results/${task##*:}"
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

abschluss() {
	local lauf="$1" rc="$2" kennung task verz entscheidung hash grund status rot=0 uebernommen=0 stempelbar=0
	[ -f "$lauf/plan" ] || die "kein Plan — die Hash-Funktion oder der Gradle-Lauf davor scheiterte (Gradle-Exit $rc)"
	mkdir -p "$root/build/stempel" "$root/stempel"
	: >"$root/build/stempel/einheiten.neu"
	while IFS=$'\t' read -r kennung task verz entscheidung hash grund; do
		echo "$kennung" >>"$root/build/stempel/einheiten.neu"
		[ "$entscheidung" = nicht-stempelbar ] || stempelbar=$((stempelbar + 1))
		if [ "$entscheidung" = uebernommen ]; then
			uebernommen=$((uebernommen + 1))
			echo "stempel: $kennung uebernommen PASS (stempel/$kennung, $hash)"
			continue
		fi
		status="$(ergebnis "$verz" "${task##*:}")"
		case "$entscheidung" in
		nicht-stempelbar) echo "stempel: $kennung nicht stempelbar ($grund) $status" ;;
		*) echo "stempel: $kennung $entscheidung $status ($hash)" ;;
		esac
		if [ "$rc" -ne 0 ] && [ "$entscheidung" != nicht-stempelbar ]; then
			# Endet Gradle nicht mit Exit 0, belegt kein Bericht ein PASS: Jede gefahrene Einheit verliert ihren Stempel.
			rm -f "$root/stempel/$kennung"
		elif [ "$status" = PASS ] && [ "$entscheidung" != nicht-stempelbar ]; then
			printf 'format %s\neinheit %s\nhash %s\nergebnis PASS\n' "$FORMAT" "$kennung" "$hash" >"$root/stempel/$kennung"
		fi
		if [ "$status" != PASS ]; then
			rot=1
			if [ "$entscheidung" = stichprobe ]; then
				rm -f "$root/stempel/$kennung"
				echo "stempel: Stichprobe $kennung ist $status; Stempel stempel/$kennung ($hash) geloescht" >&2
			fi
		fi
	done <"$lauf/plan"
	mv "$root/build/stempel/einheiten.neu" "$root/build/stempel/einheiten"
	echo "stempel: $uebernommen von $stempelbar stempelbaren Einheiten uebernommen"
	[ "$rc" -eq 0 ] && [ "$rot" -eq 0 ] || exit 1
}

check() {
	local datei kennung befund=0
	local liste="$root/build/stempel/einheiten"
	selbstprobe
	[ -f "$liste" ] || die "$liste fehlt — make test"
	for datei in "$root"/stempel/* "$root"/stempel/.[!.]*; do
		[ -e "$datei" ] || [ -L "$datei" ] || continue
		kennung="${datei##*/}"
		if ! grep -qxF -- "$kennung" "$liste"; then
			echo "stempel-check: stempel/$kennung ist kein Stempel einer Einheit (Test-Task) des letzten make test" >&2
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
plan) [ $# -eq 2 ] || die "Aufruf: stempel.sh plan <lauf>" && plan "$2" ;;
abschluss) [ $# -eq 3 ] || die "Aufruf: stempel.sh abschluss <lauf> <rc>" && abschluss "$2" "$3" ;;
check) check ;;
*) die "Aufruf: stempel.sh selbstprobe|plan <lauf>|abschluss <lauf> <rc>|check" ;;
esac

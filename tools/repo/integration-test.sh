#!/usr/bin/env bash
# integration-test.sh — Laufskript einer Integrations- oder Generator-Einheit (SPEC-542 Anm. 10 Nr. 2 und Nr. 8 b)).
# Aufruf: integration-test.sh integration <projekt> <kennung> <projektverzeichnis>
#         integration-test.sh ddl <projektverzeichnis> <image>
#         integration-test.sh ddl-schreiben <projektverzeichnis> <quelle> <image>
#           <quelle>: neutrales Schema (Datei), Verzeichnis mit <name>/schema.yaml oder <name>/before.yaml und
#           <name>/after.yaml, oder ableitung:<projekt>
#         integration-test.sh vergleich <bericht-integration> <bericht-contract-test> <ports>   (Probe)
# Aufrufer von integration und ddl ist tools/repo/stempel.sh integration, nach Formpruefung und Hash; von ddl-schreiben
# das Schreibtarget in repo.mk.
# integration: faehrt den Task integrationTest des Projekts ueber tools/repo/gradle.sh unter einem Compose-Projekt je
# Lauf (openiam-it-<pid>-<zufall>) mit allein der Datei src/integration/compose.yaml und ohne COMPOSE_FILE; die Faelle
# legen ihre Dienste an und starten sie, dieses Skript entfernt sie samt Volumes, auch nach einem Fehler. Der
# Bericht der Faelle nach SPEC-081 liegt danach unter build/reports/integration-test/<kennung>/contract-test.json. PASS
# verlangt Gradle-Exit 0, einen Bericht mit Status PASS, genau die Ports aus src/integration/ports des Projekts und je
# Port dieselbe Menge der ruleId wie im Bericht von make contract-test (build/reports/contract-test/contract-test.json).
# ddl: je Paar unter src/integration/fixtures/ddl/ (jede schema.yaml, daneben schema.sql) erzeugt es mit dem Image ohne
# Netz aus schema.yaml das DDL und vergleicht es Byte fuer Byte mit schema.sql; je Migrationspaar (jede before.yaml,
# daneben after.yaml, up.sql und down.sql) erzeugt es mit `schema migrate` von before.yaml nach after.yaml Hin- und
# Rueckweg und vergleicht beide Byte fuer Byte mit up.sql und down.sql. Vorher vergleicht es jedes Erzeugnis mit einer
# Kopie seines DDL mit einem geaenderten Byte und verlangt Ungleichheit. Ohne Paar ist es Exit 2, ebenso fuer ein
# Verzeichnis, das Paar und Migrationspaar zugleich ist.
# ddl-schreiben: Ist die Quelle eine Datei, schreibt es sie als ddl/schema.yaml und das daraus erzeugte DDL als
# ddl/schema.sql; ist sie ein Verzeichnis, je <name>/schema.yaml darin ddl/<name>/schema.yaml und ddl/<name>/schema.sql
# und je <name>/before.yaml mit after.yaml darin beide Schemas und ddl/<name>/up.sql und ddl/<name>/down.sql.
# `ableitung:<projekt>` ist das Verzeichnis, das `gradle.sh ddl-ableitung <projekt>` schreibt. Die Dateien entstehen
# erst, wenn jedes DDL erzeugt ist.
# Aufzeichnung: OPENIAM_AUFZEICHNUNG=1 faehrt integration mit dem Agenten aus build-logic (openiam.aufzeichnung); leer
# oder 0 ist aus, jeder andere Wert und jede Verbindung mit OPENIAM_DURCHSTICH_ABDECKUNG Exit 2 vor dem ersten Test.
# Der Lauf entsteht unter build/aufzeichnung/.<kennung>.neu und heisst nach dem Abschluss build/aufzeichnung/<kennung>;
# die vorige Aufzeichnung liegt danach unter <kennung>.vorher, und die Vorschau vergleicht beide. Scheitert der
# Abschluss oder aendert sich im Lauf eine Datei des Arbeitsbaums, bleibt die vorige Aufzeichnung, und ein sonst
# gruener Lauf endet mit Exit 2. Der Bericht jeder Einheit nennt in aufzeichnung.txt, ob die Aufzeichnung an war.
# Ablage und Vorschau beschreibt harness/sensors/aufzeichnung.md.
# Auswahl je Testklasse (SPEC-542 Anm. 10 Nr. 13): OPENIAM_KLASSENAUSWAHL_MODUS ist auswahl (Vorgabe), aus, voll oder
# freigabelauf. Nennt tools/repo/aufzeichnung/freigabe.tsv die Einheit, zeichnet integration auf, faehrt allein die
# Testklassen mit einem Grund und uebernimmt die uebrigen; voll faehrt jede ohne Aufzeichnung und haelt ihr Ergebnis
# gegen die Eintraege; freigabelauf waehlt ohne Freigabe aus, mit eigener Ablage der Eintraege. Sonst, im Probelauf
# und im Messlauf der Abdeckung faehrt jede Testklasse ohne Auswahl. Der Bericht der Einheit nennt Auswahl, Grund und
# je Testklasse gelaufen oder uebernommen in auswahl.txt. Faehrt keine, startet Docker nicht. Den Bericht der
# Vertragsfaelle liefert die eine Testklasse, deren Quelltext openiam.integration.bericht nennt; ist sie uebernommen,
# gilt der gespeicherte. Endet der Lauf rot oder bricht er ab, ohne dass je Testklasse ein Urteil steht, verwirft er die
# Eintraege der gefahrenen Testklassen, ohne Auswahl die der Einheit. Schnittstelle: tools/repo/klassenauswahl.sh.
# Exit 0 PASS, 1 FAIL (Vertragsfaelle weichen ab, Faelle rot, DDL weicht ab), 2 ERROR (Aufruf, Docker, Image, Werkzeug,
# Bericht fehlt, Gegenprobe des Vergleichs greift nicht).
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"

die() {
	echo "integration-test.sh: $*" >&2
	exit 2
}

# faelle <bericht> [<port>]: je Befund des Berichts `portId TAB ruleId`, sortiert und ohne Doppel; mit <port> allein
# dessen Befunde.
faelle() {
	LC_ALL=C awk -v port="${2:-}" '
		match($0, /"ruleId":"[^"]*","portId":"[^"]*"/) {
			t = substr($0, RSTART, RLENGTH)
			split(t, f, "\"")
			if (port == "" || f[8] == port) print f[8] "\t" f[4]
		}' "$1" | LC_ALL=C sort -u
}

# vergleich <bericht-integration> <bericht-contract-test> <ports>: Exit 0, wenn der erste Bericht genau die Ports der
# Datei <ports> nennt (je Zeile eine portId) und jeder dieselbe Menge der ruleId hat wie im zweiten; sonst 1 mit den
# abweichenden Ports und Faellen.
vergleich() {
	local port abweichung=0 ports soll
	[ -s "$3" ] || { echo "integration-test: $3 nennt keinen Port" >&2 && return 1; }
	ports="$(faelle "$1" | cut -f1 | LC_ALL=C sort -u)"
	soll="$(grep -v '^$' "$3" | LC_ALL=C sort -u)"
	if [ "$ports" != "$soll" ]; then
		echo "integration-test: Ports des Berichts weichen von $3 ab (< Bericht, > Soll):" >&2
		diff <(printf '%s\n' "$ports") <(printf '%s\n' "$soll") | grep '^[<>]' >&2 || true
		return 1
	fi
	while IFS= read -r port; do
		if ! diff <(faelle "$1" "$port") <(faelle "$2" "$port") >"$tmp/diff"; then
			echo "integration-test: Vertragsfaelle von $port weichen vom Fake-Lauf ab (< Integration, > make contract-test):" >&2
			grep '^[<>]' "$tmp/diff" >&2 || true
			abweichung=1
		fi
	done <<<"$ports"
	return "$abweichung"
}

# erzeugen <arbeit> <image>: <arbeit>/schema.sql aus <arbeit>/schema.yaml mit dem Generator, ohne Netz.
erzeugen() {
	docker image inspect "$2" >/dev/null 2>&1 || die "Image $2 fehlt lokal — docker pull $2"
	docker run --rm --pull never --network none --user "$(id -u):$(id -g)" \
		--mount "type=bind,source=$1,target=/schema" -w /schema "$2" schema generate \
		--source /schema/schema.yaml --target postgresql --output /schema/schema.sql --deterministic --strict \
		>"$1/generator.log" 2>&1 || { cat "$1/generator.log" >&2 && die "der Generator scheitert"; }
}

# migrieren <arbeit> <image>: <arbeit>/up.sql und <arbeit>/down.sql aus <arbeit>/before.yaml und <arbeit>/after.yaml
# mit `schema migrate` samt Rueckweg, ohne Netz.
migrieren() {
	docker image inspect "$2" >/dev/null 2>&1 || die "Image $2 fehlt lokal — docker pull $2"
	docker run --rm --pull never --network none --user "$(id -u):$(id -g)" \
		--mount "type=bind,source=$1,target=/schema" -w /schema "$2" schema migrate \
		--source=/schema/after.yaml --target=file:/schema/before.yaml --dialect=postgresql --target-version=19 \
		--strict --output=/schema/up.sql --generate-rollback --rollback-output=/schema/down.sql \
		>"$1/generator.log" 2>&1 || { cat "$1/generator.log" >&2 && die "der Generator scheitert"; }
}

# vergleichen <arbeit> <verz> <datei> <quelle>: Gegenprobe und Vergleich des Erzeugnisses <arbeit>/<datei> mit
# <verz>/<datei>; Rueckgabe 1 bei Abweichung, Exit 2, wenn die Gegenprobe nicht greift.
vergleichen() {
	local erstes ersatz=x
	erstes="$(head -c 1 "$2/$3")"
	[ "$erstes" != x ] || ersatz=y
	{ printf '%s' "$ersatz" && tail -c +2 "$2/$3"; } >"$1/gegenprobe"
	if cmp -s "$1/$3" "$1/gegenprobe"; then
		die "Gegenprobe: eine Kopie des DDL $2/$3 mit geaendertem Byte gleicht dem Erzeugnis"
	fi
	cmp -s "$1/$3" "$2/$3" || {
		echo "integration-test: DDL aus $2/$4 weicht von $3 ab — make integration-ddl-schreiben-<projekt>" >&2
		return 1
	}
}

# aufzeichnung_schalter <bericht>: setzt AUFZEICHNUNG (an oder aus) und schreibt es in den Bericht der Einheit.
aufzeichnung_schalter() {
	case "${OPENIAM_AUFZEICHNUNG:-0}" in
	0) AUFZEICHNUNG=aus ;;
	1) AUFZEICHNUNG=an ;;
	*) die "OPENIAM_AUFZEICHNUNG=$OPENIAM_AUFZEICHNUNG, erwartet 1, 0 oder leer" ;;
	esac
	[ "$AUFZEICHNUNG" = aus ] || [ -z "${OPENIAM_DURCHSTICH_ABDECKUNG:-}" ] ||
		die "OPENIAM_AUFZEICHNUNG und OPENIAM_DURCHSTICH_ABDECKUNG schliessen sich aus"
	rm -rf "$1"
	mkdir -p "$1"
	echo "Aufzeichnung $AUFZEICHNUNG" >"$1/aufzeichnung.txt"
}

# auswahl_entscheiden <kennung>: setzt MODUS und OHNE, den Grund, warum jede Testklasse ohne Auswahl faehrt, oder leer.
auswahl_entscheiden() {
	MODUS="${OPENIAM_KLASSENAUSWAHL_MODUS:-auswahl}" OHNE=""
	case "$MODUS" in
	auswahl | aus | voll | freigabelauf) ;;
	*) die "OPENIAM_KLASSENAUSWAHL_MODUS=$MODUS, erwartet auswahl, aus, voll oder freigabelauf" ;;
	esac
	if [ "$MODUS" = freigabelauf ]; then
		[ "$AUFZEICHNUNG" = aus ] && [ -z "${OPENIAM_DURCHSTICH_ABDECKUNG:-}" ] ||
			die "ein Freigabelauf ist weder Probelauf noch Messlauf der Abdeckung"
	elif [ "$AUFZEICHNUNG" = an ]; then
		OHNE="Probelauf der Aufzeichnung"
	elif [ -n "${OPENIAM_DURCHSTICH_ABDECKUNG:-}" ]; then
		OHNE="Messlauf der Abdeckung"
	elif [ "$MODUS" = aus ]; then
		OHNE="im Aufruf abgeschaltet"
	elif ! grep -q "^$1"$'\t' "$root/tools/repo/aufzeichnung/freigabe.tsv" 2>/dev/null; then
		OHNE="keine Freigabe fuer $1"
		[ "$MODUS" != voll ] || OHNE="voller Lauf, $OHNE"
	fi
}

# umgebung_ausfall <gradle-exit>: setzt DIENST auf die Dienste des Compose-Projekts, die nicht laufen oder nicht gesund
# sind, sonst auf -. Hat keine Testklasse einen Dienst angelegt, ist das ein Ausfall, wenn Gradle rot endete.
umgebung_ausfall() {
	local da soll dienst ausfall=""
	DIENST=-
	if ! soll="$(docker compose -p "$name" -f "$compose" config --services 2>/dev/null)" ||
		! da="$(docker compose -p "$name" -f "$compose" ps -a --format '{{.Service}} {{.State}} {{.Health}}' 2>/dev/null)"; then
		DIENST="Docker antwortet nicht"
		return 0
	fi
	if [ -z "$da" ]; then
		[ "$1" -eq 0 ] || DIENST="Einrichtung ohne Dienst"
		return 0
	fi
	while IFS= read -r dienst; do
		grep -qE "^$dienst running ?(healthy)?\$" <<<"$da" || ausfall+="${ausfall:+, }$dienst"
	done <<<"$soll"
	[ -z "$ausfall" ] || DIENST="$ausfall"
}

# umgebung_abbauen: entfernt die Dienste samt Volumes; ABBAU ist -, wenn danach nichts vom Projekt steht, sonst der Rest.
umgebung_abbauen() {
	local rest art
	ABBAU=-
	docker compose -p "$name" -f "$compose" down -v --remove-orphans >/dev/null 2>&1 || ABBAU="docker compose down scheitert"
	for art in "ps -a" "volume ls" "network ls"; do
		# shellcheck disable=SC2086
		rest="$(docker $art -q --filter "label=com.docker.compose.project=$name" 2>/dev/null)" || rest=unbekannt
		[ -z "$rest" ] || ABBAU="docker $art nennt noch Teile von $name"
	done
}

# runde <kennung> <projekt> <verz> <nummer>: faehrt den Test-Task mit der geltenden Auswahl, haelt die Dienste fest,
# baut sie ab und legt die JUnit-Berichte unter $tmp/ergebnisse-<nummer> ab. Mit Auswahl zeichnet sie auf; ein Fehler
# der Aufzeichnung ist gemeldet und aendert das Ergebnis nicht.
runde() {
	local junit="$root/$3/build/test-results/integrationTest" neu="$root/build/aufzeichnung/auswahl/$1-$4" rc=0
	rm -rf "$junit" "$neu"
	unset OPENIAM_AUFZEICHNUNG OPENIAM_AUFZEICHNUNG_ABLAGE
	if klassenauswahl_an; then
		AUFZEICHNUNGEN+=("$neu")
		if mkdir -p "$neu" 2>/dev/null; then
			export OPENIAM_AUFZEICHNUNG=1 OPENIAM_AUFZEICHNUNG_ABLAGE="$neu"
		else
			echo "Aufzeichnung: $neu laesst sich nicht anlegen" >&2
		fi
	fi
	bash "$root/tools/repo/gradle.sh" integration "$2" "$name" "$bericht" || rc=$?
	umgebung_ausfall "$rc"
	umgebung_abbauen
	[ "$DIENST" = - ] || DIENSTE="$DIENST"
	[ "$ABBAU" = - ] || ABGEBAUT="$ABBAU"
	[ "$rc" -eq 0 ] || GRADLE="$rc"
	[ -d "$junit" ] || die "$1: Gradle-Exit $rc ohne Ergebnis einer Testklasse"
	cp -R "$junit" "$tmp/ergebnisse-$4"
	ERGEBNISSE+=("$tmp/ergebnisse-$4")
	[ -n "${OPENIAM_AUFZEICHNUNG:-}" ] || return 0
	aufzeichnung_bilden "$neu" "$1" "$compose" "$rc" ||
		echo "Aufzeichnung: ungueltig; die Ergebnisse gelten, und die Testklassen fahren wieder" >&2
}

# vertragsklasse <verz>: die Testklasse, die den Bericht der Vertragsfaelle schreibt.
vertragsklasse() {
	local quelle="$root/$1/src/integration/kotlin" datei
	datei="$(grep -rlF --include='*.kt' 'openiam.integration.bericht' "$quelle")" ||
		die "$1: keine Testklasse schreibt den Bericht der Vertragsfaelle"
	[ "$(wc -l <<<"$datei")" -eq 1 ] || die "$1: mehrere Testklassen schreiben den Bericht der Vertragsfaelle"
	datei="${datei#"$quelle/"}"
	datei="${datei%.kt}"
	echo "${datei//\//.}"
}

# vertragsbericht_kopieren <von> <nach>
vertragsbericht_kopieren() {
	local datei
	for datei in contract-test.json contract-test.xml; do
		[ ! -f "$1/$datei" ] || cp "$1/$datei" "$2/"
	done
}

# auswahl_fahren <projekt> <kennung> <verz>: ein Lauf mit Auswahl. Rueckgabe 0, wenn jede Testklasse gelaufen und
# bestanden oder uebernommen ist, sonst 1; contract-test.json im Bericht ist danach der geltende der Vertragsfaelle.
auswahl_fahren() {
	local projekt="$1" kennung="$2" verz="$3" aufz="$root/tools/repo/aufzeichnung" nummer=1 rc=0 vertrag beigaben=-
	local ergebnisse an=aus
	AUFZEICHNUNGEN=() ERGEBNISSE=() DIENSTE=- ABGEBAUT=- GRADLE=0
	vertrag="$(vertragsklasse "$verz")" || exit 2
	export OPENIAM_KLASSENAUSWAHL_TASK=integrationTest
	klassenauswahl_beginnen "$kennung" "$tmp/auswahl" "$aufz/integration.regelsatz" "$aufz/freigabe.tsv" "$MODUS" || exit 2
	bash "$root/tools/repo/gradle.sh" klassenauswahl "$projekt" "$name" "$bericht" ||
		die "$kennung: Gradle scheitert vor den Tests"
	klassenauswahl_waehlen "$compose" || exit 2
	! klassenauswahl_an || an=an
	if klassenauswahl_offen; then
		docker info >/dev/null 2>&1 || die "Docker fehlt oder antwortet nicht"
		klassenauswahl_vormerken "$kennung" "$tmp/auswahl/laufen" || exit 2
		OFFEN=1 GEFAHREN="$tmp/auswahl/laufen"
		runde "$kennung" "$projekt" "$verz" 1
		while [ "$an" = an ]; do
			klassenauswahl_nachschau "${AUFZEICHNUNGEN[@]}" || exit 2
			klassenauswahl_nachlauf || break
			nummer=$((nummer + 1))
			[ "$nummer" -le 2 ] || die "$kennung: nach dem Nachlauf ist noch eine Testklasse offen"
			echo "Auswahl: Nachlauf, $(wc -l <"$tmp/auswahl/nachlauf") Eintraege passen nicht zur Einrichtung dieses Laufs"
			klassenauswahl_vormerken "$kennung" "$tmp/auswahl/laufen" || exit 2
			runde "$kennung" "$projekt" "$verz" "$nummer"
		done
	else
		echo "Auswahl: keine Testklasse faehrt, Docker startet nicht"
	fi
	if [ -f "$bericht/contract-test.json" ]; then
		beigaben="$tmp/beigaben"
		mkdir -p "$beigaben/$vertrag"
		vertragsbericht_kopieren "$bericht" "$beigaben/$vertrag"
	elif [ -d "$tmp/auswahl/uebernommen/$vertrag" ]; then
		vertragsbericht_kopieren "$tmp/auswahl/uebernommen/$vertrag" "$bericht"
	fi
	ergebnisse="$(IFS=: && echo "${ERGEBNISSE[*]}")"
	klassenauswahl_abschliessen "$(date -u +%Y%m%dT%H%M%SZ)-$name" "$(git -C "$root" rev-parse HEAD)" "$DIENSTE" \
		"$ABGEBAUT" "$beigaben" "${ergebnisse:--}" "${AUFZEICHNUNGEN[@]}" >"$tmp/auswahl.txt" || rc=$?
	[ "$rc" -gt 1 ] || ! klassenauswahl_erklaert "$GRADLE" "$tmp/auswahl.txt" || OFFEN=0
	echo "Aufzeichnung $an" >"$bericht/aufzeichnung.txt"
	{ echo "Auswahl: $kennung, Modus $MODUS, Aufzeichnung $an, Uebernahme $an" && cat "$tmp/auswahl.txt"; } |
		tee "$bericht/auswahl.txt"
	[ "$rc" -le 1 ] || exit 2
	[ "$GRADLE" -eq 0 ] || echo "integration-test: $kennung Gradle-Exit $GRADLE" >&2
	[ "$rc" -eq 0 ] && [ "$GRADLE" -eq 0 ]
}

# beenden: Abbau und, wenn der Lauf ohne Urteil je Testklasse endet, das Verwerfen ihrer Eintraege, danach das Loeschen des
# Vermerks; laeuft bei jedem Ende ausser SIGKILL. Dann haelt der Vermerk die Testklassen fuer die naechste Auswahl fest.
beenden() {
	local rc=$?
	docker compose -p "$name" -f "$compose" down -v --remove-orphans >/dev/null 2>&1 || true
	if [ "$OFFEN" -eq 0 ] || klassenauswahl_verwerfen "$kennung" "$GEFAHREN"; then
		klassenauswahl_erledigt || rc=2
	else
		rc=2
	fi
	rm -rf "$tmp"
	exit "$rc"
}

# arbeitsbaum <ziel>: je Datei des Arbeitsbaums, versioniert oder nicht ignoriert, Pruefsumme und Pfad.
arbeitsbaum() {
	(cd "$root" && git ls-files -coz --exclude-standard | LC_ALL=C sort -zu |
		while IFS= read -r -d '' datei; do [ ! -f "$datei" ] || printf '%s\0' "$datei"; done |
		xargs -0r sha256sum -z | tr '\0' '\n') >"$1"
}

# aufzeichnung_bilden <ablage> <kennung> <compose> <exit>: schliesst die Ablage eines Laufs ab.
aufzeichnung_bilden() {
	local java pfad ergebnis=PASS baum=sauber
	[ -f "$1/werkzeug" ] || { echo "Aufzeichnung: kein Testprozess ist gestartet" >&2 && return 1; }
	java="$(sed -n 's/^java\t//p' "$1/werkzeug")/bin/java"
	pfad="$(sed -n 's/^klassenpfad\t//p' "$1/werkzeug")"
	[ "$4" -eq 0 ] || ergebnis=FAIL
	[ -z "$(git -C "$root" status --porcelain)" ] || baum=geaendert
	"$java" -cp "$pfad" openiam.aufzeichnung.Hauptprogramm abschliessen "$1" "$root" "$3" \
		"$root/tools/repo/aufzeichnung/einmalig.tsv" "$2" "$(git -C "$root" rev-parse HEAD)" "$baum" "$ergebnis"
}

# aufzeichnung_abschliessen <kennung> <projektverzeichnis> <compose> <exit> <bericht>: schliesst den Lauf unter
# $OPENIAM_AUFZEICHNUNG_ABLAGE ab und ruft die Vorschau gegen die vorige Aufzeichnung. Rueckgabe 1, wenn keine gueltige
# Aufzeichnung entsteht oder die Vorschau scheitert.
aufzeichnung_abschliessen() {
	local neu="$OPENIAM_AUFZEICHNUNG_ABLAGE" ziel="$root/build/aufzeichnung/$1" java pfad
	arbeitsbaum "$tmp/baum-nachher" || return 1
	if ! cmp -s "$tmp/baum-vorher" "$tmp/baum-nachher"; then
		echo "Aufzeichnung: verworfen, im Lauf geaenderte Dateien des Arbeitsbaums:" >&2
		diff "$tmp/baum-vorher" "$tmp/baum-nachher" | sed -n 's/^[<>] [0-9a-f]*  */  /p' | LC_ALL=C sort -u >&2
		return 1
	fi
	[ -f "$neu/werkzeug" ] || { echo "Aufzeichnung: verworfen, kein Testprozess ist gestartet" >&2 && return 1; }
	java="$(sed -n 's/^java\t//p' "$neu/werkzeug")/bin/java"
	pfad="$(sed -n 's/^klassenpfad\t//p' "$neu/werkzeug")"
	aufzeichnung_bilden "$neu" "$1" "$3" "$4" ||
		{ echo "Aufzeichnung: verworfen" >&2 && return 1; }
	rm -f "$neu/konfiguration" "$neu/klassenpfad" "$neu/werkzeug" && rm -rf "$ziel.vorher" || return 1
	[ ! -d "$ziel" ] || mv -T "$ziel" "$ziel.vorher" || return 1
	mv -T "$neu" "$ziel" || {
		echo "Aufzeichnung: verworfen, die Ablage laesst sich nicht umbenennen" >&2
		[ ! -d "$ziel.vorher" ] || mv -T "$ziel.vorher" "$ziel"
		return 1
	}
	echo "Aufzeichnung: build/aufzeichnung/$1"
	[ -d "$ziel.vorher" ] || return 0
	"$java" -cp "$pfad" openiam.aufzeichnung.Hauptprogramm vorschau "$ziel.vorher" "$ziel.vorher/stand.tsv" \
		"$ziel/stand.tsv" "$ziel" "$root/tools/repo/aufzeichnung/ausnahmen.tsv" "$root/docs/plan/planning" \
		"$5/vorschau" || return 1
}

tmp="$(mktemp -d)" || die "mktemp scheitert"
trap 'rm -rf "$tmp"' EXIT

case "${1:-}" in
integration)
	[ $# -eq 4 ] || die "Aufruf: integration-test.sh integration <projekt> <kennung> <projektverzeichnis>"
	projekt="$2" kennung="$3" verz="$4"
	compose="$root/$verz/src/integration/compose.yaml"
	bericht="$root/build/reports/integration-test/$kennung"
	name="openiam-it-$$-$RANDOM"
	unset COMPOSE_FILE COMPOSE_PROJECT_NAME OPENIAM_AUFZEICHNUNG_ABLAGE OPENIAM_KLASSENAUSWAHL \
		OPENIAM_KLASSENAUSWAHL_TASK OPENIAM_KLASSENAUSWAHL_EINTRAEGE OPENIAM_KLASSENAUSWAHL_WECHSELND
	# shellcheck source=tools/repo/klassenauswahl.sh
	. "$root/tools/repo/klassenauswahl.sh"
	OFFEN=0 GEFAHREN=""
	aufzeichnung_schalter "$bericht"
	auswahl_entscheiden "$kennung"
	abschluss=0
	if [ "$AUFZEICHNUNG" = an ]; then
		export OPENIAM_AUFZEICHNUNG_ABLAGE="$root/build/aufzeichnung/.$kennung.neu"
		rm -rf "$OPENIAM_AUFZEICHNUNG_ABLAGE"
		mkdir -p "$OPENIAM_AUFZEICHNUNG_ABLAGE"
		arbeitsbaum "$tmp/baum-vorher"
	fi
	trap beenden EXIT
	trap 'exit 130' INT
	trap 'exit 143' TERM
	rc=0
	if [ -z "$OHNE" ]; then
		if ! klassenauswahl_ablage; then
			[ "$MODUS" != freigabelauf ] || die "die Ablage der Eintraege ist nicht beschreibbar"
			OHNE="die Ablage der Eintraege ist nicht beschreibbar"
		fi
	fi
	if [ -z "$OHNE" ]; then
		auswahl_fahren "$projekt" "$kennung" "$verz" || exit 1
		[ -f "$bericht/contract-test.json" ] ||
			{ echo "integration-test: $kennung: kein Bericht der Vertragsfaelle, auch nicht im Eintrag" >&2 && exit 1; }
	else
		echo "Auswahl: $kennung faehrt jede Testklasse, Uebernahme aus: $OHNE" | tee "$bericht/auswahl.txt"
		docker info >/dev/null 2>&1 || die "Docker fehlt oder antwortet nicht"
		klassenauswahl_vormerken "$kennung" || exit 2
		OFFEN=1
		bash "$root/tools/repo/gradle.sh" integration "$projekt" "$name" "$bericht" || rc=$?
	fi
	if [ "$AUFZEICHNUNG" = an ]; then
		aufzeichnung_abschliessen "$kennung" "$verz" "$compose" "$rc" "$bericht" || abschluss=1
	fi
	json="$bericht/contract-test.json"
	[ -f "$json" ] || die "Bericht $json fehlt (Gradle-Exit $rc)"
	[ "$rc" -eq 0 ] || { echo "integration-test: $kennung Gradle-Exit $rc" >&2 && exit 1; }
	head -n 1 "$json" | grep -q '^{"gate":"contract-test","status":"PASS"' ||
		{ echo "integration-test: $json traegt keinen Status PASS" >&2 && exit 1; }
	vergleich "$json" "$root/build/reports/contract-test/contract-test.json" "$root/$verz/src/integration/ports" || exit 1
	OFFEN=0
	[ "$abschluss" -eq 0 ] || die "$kennung: Faelle PASS, Aufzeichnung oder Vorschau gescheitert"
	;;
ddl)
	[ $# -eq 3 ] || die "Aufruf: integration-test.sh ddl <projektverzeichnis> <image>"
	aufzeichnung_schalter "$root/build/reports/integration-test/ddl-${2##*/}"
	fixtures="$root/$2/src/integration/fixtures/ddl"
	mapfile -t paare < <(cd "$fixtures" 2>/dev/null &&
		find . \( -name schema.yaml -o -name before.yaml \) -type f | LC_ALL=C sort)
	[ "${#paare[@]}" -gt 0 ] || die "kein Paar schema.yaml und schema.sql unter $fixtures"
	abweichung=0 i=0
	for paar in "${paare[@]}"; do
		verz="$(dirname "$fixtures/${paar#./}")"
		i=$((i + 1))
		arbeit="$tmp/paar-$i"
		mkdir -p "$arbeit"
		if [ "${paar##*/}" = schema.yaml ]; then
			[ ! -e "$verz/before.yaml" ] || die "$verz ist Paar und Migrationspaar zugleich"
			[ -f "$verz/schema.sql" ] || die "$verz/schema.sql fehlt neben schema.yaml"
			cp "$verz/schema.yaml" "$arbeit/schema.yaml"
			erzeugen "$arbeit" "$3"
			vergleichen "$arbeit" "$verz" schema.sql schema.yaml || abweichung=1
		else
			for datei in after.yaml up.sql down.sql; do
				[ -f "$verz/$datei" ] || die "$verz/$datei fehlt neben before.yaml"
			done
			cp "$verz/before.yaml" "$verz/after.yaml" "$arbeit/"
			migrieren "$arbeit" "$3"
			vergleichen "$arbeit" "$verz" up.sql before.yaml || abweichung=1
			vergleichen "$arbeit" "$verz" down.sql before.yaml || abweichung=1
		fi
	done
	[ "$abweichung" -eq 0 ] || exit 1
	;;
ddl-schreiben)
	[ $# -eq 4 ] ||
		die "Aufruf: integration-test.sh ddl-schreiben <projektverzeichnis> <quelle> <image>"
	fixtures="$root/$2/src/integration/fixtures/ddl"
	quelle="$3"
	if [ "${quelle#ableitung:}" != "$quelle" ]; then
		bash "$root/tools/repo/gradle.sh" ddl-ableitung "${quelle#ableitung:}" "$tmp/ableitung" >&2 ||
			die "die Ableitung von ${quelle#ableitung:} scheitert"
		quelle="$tmp/ableitung"
	elif [ "${quelle#/}" = "$quelle" ]; then
		quelle="$root/$quelle"
	fi
	declare -a namen=()
	if [ -f "$quelle" ]; then
		mkdir -p "$tmp/neu/."
		cp "$quelle" "$tmp/neu/schema.yaml"
		namen=(.)
	elif [ -d "$quelle" ]; then
		mapfile -t namen < <(cd "$quelle" &&
			find . -mindepth 2 -maxdepth 2 \( -name schema.yaml -o -name before.yaml \) -type f | LC_ALL=C sort |
			sed 's|^\./||; s|/[a-z]*\.yaml$||')
		[ "${#namen[@]}" -gt 0 ] || die "neutrales Schema fehlt: kein <name>/schema.yaml unter $3"
		for name in "${namen[@]}"; do
			mkdir -p "$tmp/neu/$name"
			if [ -f "$quelle/$name/schema.yaml" ]; then
				[ ! -e "$quelle/$name/before.yaml" ] || die "$name ist Paar und Migrationspaar zugleich"
				cp "$quelle/$name/schema.yaml" "$tmp/neu/$name/schema.yaml"
			else
				[ -f "$quelle/$name/after.yaml" ] || die "$name/after.yaml fehlt neben before.yaml"
				cp "$quelle/$name/before.yaml" "$quelle/$name/after.yaml" "$tmp/neu/$name/"
			fi
		done
	else
		die "neutrales Schema $3 fehlt"
	fi
	declare -A dateien=()
	for name in "${namen[@]}"; do
		if [ -f "$tmp/neu/$name/schema.yaml" ]; then
			erzeugen "$tmp/neu/$name" "$4"
			dateien[$name]="schema.yaml schema.sql"
		else
			migrieren "$tmp/neu/$name" "$4"
			dateien[$name]="before.yaml after.yaml up.sql down.sql"
		fi
	done
	for name in "${namen[@]}"; do
		mkdir -p "$fixtures/$name"
		for datei in ${dateien[$name]}; do cp "$tmp/neu/$name/$datei" "$fixtures/$name/$datei.neu"; done
	done
	for name in "${namen[@]}"; do
		for datei in ${dateien[$name]}; do mv "$fixtures/$name/$datei.neu" "$fixtures/$name/$datei"; done
		echo "integration-test: $fixtures/$name: ${dateien[$name]} geschrieben"
	done
	;;
vergleich)
	[ $# -eq 4 ] || die "Aufruf: integration-test.sh vergleich <bericht-integration> <bericht-contract-test> <ports>"
	vergleich "$2" "$3" "$4" || exit 1
	;;
*) die "Aufruf: integration-test.sh integration|ddl|ddl-schreiben|vergleich ..." ;;
esac

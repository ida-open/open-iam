#!/usr/bin/env bash
# klassenauswahl-probe.sh — Proben der Auswahl je Testklasse ohne Docker, Netz und Gradle (ADR-0249).
# Aufruf: klassenauswahl-probe.sh [laufskript]; mit laufskript allein die Faelle von integration-test.sh
# Aufbau: javac des gepinnten JDK uebersetzt build-logic/src/main/java/openiam/aufzeichnung/ und die gestellten
# Testklassen unter tools/repo/klassenauswahl-probe/. Ein Laufskript der Probe folgt der Reihenfolge aus
# klassenauswahl.sh; jeder Lauf ist eine eigene JVM mit dem Agenten der Aufzeichnung.
# Zusage: Exit 0 genau dann, wenn jede Erwartung zutrifft; Exit 1 mit einer Zeile `FEHLT <Zelle>: ...` je Abweichung;
# Exit 2, wenn der Aufbau scheitert.
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
probe="$root/tools/repo/klassenauswahl-probe"
java_home="$root/.harness/state/tools/jdk21"
P=io.github.pt9912.openiam.probe
V=io/github/pt9912/openiam/probe
ALLE="AufbauTest DateiTest DienstTest EinsTest InnenTest InnenTest\$EigeneTest KindTest RessourceTest UmgebungTest ZweiTest"
# Der Eingang dieser beiden ist nie bestimmbar; jede Erwartung nennt sie mit.
IMMER="DateiTest KindTest"

die() {
	echo "klassenauswahl-probe: $*" >&2
	exit 2
}
version() { sed -n "s/^$1 = \"\(.*\)\"$/\1/p" "$root/gradle/libs.versions.toml"; }
archive() {
	find "$root/.cache-gradle/caches/modules-2/files-2.1/$1" -name "*$2.jar" ! -name '*-sources.jar' 2>/dev/null |
		LC_ALL=C sort | paste -sd:
}

[ -x "$java_home/bin/javac" ] || die "$java_home fehlt — ./.viper.sh"
arbeit="$(mktemp -d)"
trap 'rm -rf "$arbeit"' EXIT
unset OPENIAM_KLASSENAUSWAHL_ABLAGE
asm="$(archive org.ow2.asm "-$(version asm)")"
junit="$(archive org.junit.jupiter "-$(version junit)"):$(archive org.junit.platform "-$(version junit)")"
junit="$junit:$(archive org.opentest4j ''):$(archive org.apiguardian ''):$(archive org.jspecify '')"
mapfile -t quellen < <(find "$root/build-logic/src/main/java/openiam/aufzeichnung" -name '*.java')
mkdir -p "$arbeit/werkzeug" "$arbeit/agent/META-INF/services" "$arbeit/kern" "$arbeit/laufklasse"
"$java_home/bin/javac" -Xlint:all -Werror -encoding UTF-8 -cp "$asm:$junit" -d "$arbeit/werkzeug" "${quellen[@]}" ||
	die "javac scheitert am Werkzeug"
"$java_home/bin/javac" -encoding UTF-8 -cp "$arbeit/werkzeug:$junit" -d "$arbeit/laufklasse" "$probe/lauf/probe/"*.java ||
	die "javac scheitert am Lauf der Probe"
s=openiam/aufzeichnung/sonde
mkdir -p "$arbeit/agent/$s" "$arbeit/kern/$s"
cp "$arbeit/werkzeug/$s/"{Start,Beobachter}*.class "$arbeit/agent/$s/"
cp "$arbeit/werkzeug/$s/"*.class "$arbeit/kern/$s/"
rm "$arbeit/kern/$s/"{Start,Beobachter}*.class
echo openiam.aufzeichnung.sonde.Beobachter \
	>"$arbeit/agent/META-INF/services/org.junit.platform.launcher.TestExecutionListener"
printf 'Premain-Class: openiam.aufzeichnung.sonde.Start\nCan-Retransform-Classes: true\n' >"$arbeit/manifest"
"$java_home/bin/jar" cfm "$arbeit/agent.jar" "$arbeit/manifest" -C "$arbeit/agent" .
"$java_home/bin/jar" cf "$arbeit/kern.jar" -C "$arbeit/kern" .

fehler=0
fehlt() {
	echo "FEHLT $1: $2"
	fehler=1
}

# baum <name>: ein eigener Arbeitsbaum mit einem Regelsatz wie dem der Integration, uebersetzt.
baum() {
	local b="$arbeit/$1"
	mkdir -p "$b/tools/repo/aufzeichnung" "$b/projekt/src"
	cp "$root/tools/repo/klassenauswahl.sh" "$b/tools/repo/"
	cp -R "$probe/quelle/." "$b/projekt/src/"
	printf '%s\t%s\n' diensteintraege alle vorgaenger nein einmalig einmalig.tsv wechselnd wechselnd.tsv ausnahmen ausnahmen.tsv \
		erzeugt keine skripte "tools/repo/integration-test.sh,build-logic/src/main/kotlin/openiam.integration.gradle.kts" \
		grenze-zeit 50 >"$b/tools/repo/aufzeichnung/probe.regelsatz"
	: >"$b/tools/repo/aufzeichnung/einmalig.tsv"
	: >"$b/tools/repo/aufzeichnung/ausnahmen.tsv"
	printf '%s\n' $'probe.schalter\twert\t/.*/schalter\t<schalter>\tProbe' \
		$'probe.gesetzt\tgesetzt\t-\t<gesetzt>\tProbe' $'PROBE_ADRESSE\tteil\t//probehost:[0-9]+\t<adresse>\tProbe' \
		$'probe.adresse\tteil\t//probehost:[0-9]+\t<adresse>\tProbe' >"$b/tools/repo/aufzeichnung/wechselnd.tsv"
	werkzeug_dateien "$b"
	printf 'eins\n' >"$b/liste.txt"
	: >"$b/projekt/build.gradle.kts"
	bauen "$1"
}
# werkzeug_dateien <baum>: Stellvertreter der Quellen, die klassenauswahl_dateien nennt; ihr Inhalt zaehlt allein als Summe.
werkzeug_dateien() {
	mkdir -p "$1/build-logic/src/main/java/openiam/aufzeichnung" "$1/build-logic/src/main/kotlin"
	echo x >"$1/build-logic/src/main/java/openiam/aufzeichnung/Quelle.java"
	echo x >"$1/build-logic/src/main/kotlin/openiam.klassenauswahl.gradle.kts"
	echo x >"$1/build-logic/src/main/kotlin/openiam.aufzeichnung.gradle.kts"
	echo x >"$1/build-logic/src/main/kotlin/openiam.integration.gradle.kts"
	echo x >"$1/tools/repo/integration-test.sh"
}
# JAVAC: weitere Argumente des Uebersetzers.
JAVAC=()
bauen() {
	local p="$arbeit/$1/projekt" java
	rm -rf "$p/build"
	mkdir -p "$p/build/classes/java/test" "$p/build/resources/test"
	mapfile -t java < <(find "$p/src/java" -name '*.java')
	"$java_home/bin/javac" "${JAVAC[@]}" -encoding UTF-8 -cp "$junit" -d "$p/build/classes/java/test" "${java[@]}" ||
		die "javac scheitert an den Testklassen"
	cp -R "$p/src/ressourcen/." "$p/build/resources/test/"
}
# aendern <baum> <Klasse> <sed-Ausdruck>: aendert den Quelltext und uebersetzt.
aendern() {
	local datei="$arbeit/$1/projekt/src/java/$V/$2.java" vorher
	vorher="$(cat "$datei")"
	sed -i "$3" "$datei"
	[ "$vorher" != "$(cat "$datei")" ] || die "$3 aendert $2 nicht"
	bauen "$1"
}

# lauf <baum>: ein Lauf nach klassenauswahl.sh. Einstellbar: MODUS, ABLAGE, ARGUMENTE, UMGEBUNG, JDK, DIENST, ABBAU,
# VOR_AUSWAHL und IM_LAUF (Befehle vor der Auswahl und vor dem Abschluss), OHNE_AGENT,
# NACH_JVM (Befehl zwischen Testprozess und Abschluss der Aufzeichnung), COMPOSE, COMPOSE_LAUF (was die
# Aufzeichnung als Dienste kennt, sonst COMPOSE), ARCHIV (fremdes Archiv im Klassenpfad), UMGEKEHRT.
# Ausgabe in $aus, Exit in $rc, Arbeitsverzeichnis in $w.
zaehler=0
FREIGABE="$arbeit/freigabe.tsv"
zuruecksetzen() {
	MODUS=freigabelauf ABLAGE="$arbeit/eintraege" DIENST=- ABBAU=- IM_LAUF='' ARGUMENTE=() UMGEBUNG=() JDK=jdk
	OHNE_AGENT=0 NACH_JVM='' COMPOSE=- COMPOSE_LAUF='' ARCHIV='' UMGEKEHRT=0 VOR_AUSWAHL=''
}
zuruecksetzen
lauf() {
	zaehler=$((zaehler + 1))
	w="$arbeit/lauf-$zaehler" aus="$arbeit/lauf-$zaehler.aus" rc=0
	(einlauf "$arbeit/$1") >"$aus" 2>&1 || rc=$?
}
einlauf() {
	local b="$1" p="$1/projekt" pfad runde=0 agent=() argumente auf=() klassen
	export OPENIAM_KLASSENAUSWAHL_ABLAGE="$ABLAGE"
	# shellcheck source=tools/repo/klassenauswahl.sh
	. "$b/tools/repo/klassenauswahl.sh"
	klassenauswahl_beginnen probe "$w" "$b/tools/repo/aufzeichnung/probe.regelsatz" "$FREIGABE" "$MODUS" || exit 2
	pfad="$p/build/classes/java/test:$p/build/resources/test:$arbeit/laufklasse:$junit${ARCHIV:+:$ARCHIV}"
	argumente=("-Dprobe.schalter=$arbeit/schalter" "-Dprobe.gesetzt=,$(ls "$arbeit/schalter" | paste -sd,)," "-Dprobe.baum=$b" "${ARGUMENTE[@]}")
	printf '%s' "$pfad" >"$w/klassenpfad"
	printf '%s' "$p/build/classes/java/test" >"$w/testklassen"
	printf 'java\t%s\nklassenpfad\t%s\n' "$java_home" "$arbeit/werkzeug:$asm" >"$w/werkzeug"
	env "${UMGEBUNG[@]}" "$java_home/bin/java" -cp "$arbeit/laufklasse:$arbeit/werkzeug" probe.Vorgaben "$w/vorgabe" \
		"$ABLAGE" "$b" "$OPENIAM_KLASSENAUSWAHL_WECHSELND" "$JDK" "${argumente[@]}" || exit 2
	[ -z "$VOR_AUSWAHL" ] || eval "$VOR_AUSWAHL"
	klassenauswahl_waehlen "$COMPOSE" || exit 2
	mkdir "$w/ergebnisse" "$w/beigaben"
	rm -f "$arbeit/schalter/daten"
	cp "$w/laufen" "$w/fahren"
	while [ -s "$w/fahren" ]; do
		runde=$((runde + 1))
		[ "$runde" -le 2 ] || exit 2
		echo gestartet >>"$w/umgebung"
		agent=()
		if klassenauswahl_an; then
			mkdir "$w/aufzeichnung-$runde"
			auf+=("$w/aufzeichnung-$runde")
			printf '%s\n' "kern=$arbeit/kern.jar" "werkzeug=$arbeit/werkzeug:$asm" "ablage=$w/aufzeichnung-$runde" \
				"wurzel=$b" "einmalig=$b/tools/repo/aufzeichnung/einmalig.tsv" "klassenpfad=$pfad" \
				"wechselnd=$OPENIAM_KLASSENAUSWAHL_WECHSELND" >"$w/konfiguration"
			[ "$OHNE_AGENT" -eq 1 ] || agent=(-Xshare:off "-javaagent:$arbeit/agent.jar=$w/konfiguration")
			printf '%s' "$pfad" >"$w/aufzeichnung-$runde/klassenpfad"
		fi
		mapfile -t klassen <"$w/fahren"
		[ "$UMGEKEHRT" -eq 0 ] || mapfile -t klassen < <(tac "$w/fahren")
		sed 's/^/g\t/' "$w/fahren" >>"$w/reihenfolge"
		(cd "$p" && env "${UMGEBUNG[@]}" "$java_home/bin/java" "${agent[@]}" "${argumente[@]}" -cp "$pfad" \
			probe.Faelle "$w/ergebnisse" "${klassen[@]}") || [ "$?" -eq 1 ] || exit 2
		[ -z "$NACH_JVM" ] || eval "$NACH_JVM"
		if klassenauswahl_an && [ "$OHNE_AGENT" -eq 0 ]; then
			"$java_home/bin/java" -cp "$arbeit/werkzeug:$asm" openiam.aufzeichnung.Hauptprogramm abschliessen \
				"$w/aufzeichnung-$runde" "$b" "${COMPOSE_LAUF:-$COMPOSE}" "$b/tools/repo/aufzeichnung/einmalig.tsv" "lauf-$zaehler" probe sauber \
				PASS || exit 2
		fi
		: >"$w/fahren"
		if klassenauswahl_an; then
			klassenauswahl_nachschau "${auf[@]}" || exit 2
			cp "$w/nachlauf" "$w/fahren"
		fi
	done
	mkdir -p "$w/beigaben/$P.EinsTest"
	echo vertrag >"$w/beigaben/$P.EinsTest/bericht.json"
	[ -z "$IM_LAUF" ] || eval "$IM_LAUF"
	klassenauswahl_abschliessen "lauf-$zaehler" "$(printf '%040d' "$zaehler")" "$DIENST" "$ABBAU" "$w/beigaben" \
		"$w/ergebnisse" "${auf[@]}"
}

# erwarte <zelle> <exit> <gelaufene Klassen>: Exit und genau diese Klassen, jede andere uebernommen.
erwarte() {
	local soll ist
	[ "$rc" -eq "$2" ] || fehlt "$1" "Exit $rc statt $2: $(tail -n 3 "$aus" | tr '\n' ' ')"
	soll="$(tr ' ' '\n' <<<"$3" | sed '/^$/d' | LC_ALL=C sort -u | tr '\n' ' ')"
	ist="$(sed "s/^$P\.//" "$w/laufen" 2>/dev/null | LC_ALL=C sort -u | tr '\n' ' ')"
	[ "$ist" = "$soll" ] || fehlt "$1" "gelaufen '$ist', erwartet '$soll'"
}
# abbruch <zelle>: Exit 2.
abbruch() { [ "$rc" -eq 2 ] || fehlt "$1" "Exit $rc statt 2"; }
# grund <zelle> <klasse> <kennung> <text>: die Auswahl nennt den Grund mit diesem Gegenstand.
grund() {
	grep -qF -- "$4" <<<"$(grep -F -- $'grund\t'"$P.$2"$'\t'"$3"$'\t' "$w/auswahl.tsv")" ||
		fehlt "$1" "$2 ohne $3 '$4': $(grep -F "$P.$2"$'\t' "$w/auswahl.tsv" | tr '\n' ' ')"
}
ohne() {
	if grep -qF -- $'grund\t'"$P.$2"$'\t'"$3"$'\t' "$w/auswahl.tsv"; then fehlt "$1" "$2 mit $3"; fi
}
sagt() { grep -qF -- "$2" "$aus" || fehlt "$1" "Ausgabe ohne '$2'"; }
# nirgends <zelle> <text> <datei>...: keine der Dateien nennt den Text.
nirgends() {
	if grep -qF -- "$2" "${@:3}"; then fehlt "$1" "'$2' steht da"; fi
}
neu() {
	rm -rf "$ABLAGE" "$arbeit/schalter"
	mkdir "$arbeit/schalter"
}
# erster <zelle> <baum>: leere Ablage, ein gruener Lauf.
erster() {
	neu
	lauf "$2"
	erwarte "$1 erster Lauf" 0 "$ALLE"
}
eintrag() { find "$ABLAGE/probe/$P.$1" -name "${2:-pass}-*.gz" | head -n 1; }

# --- Das Laufskript der Integration mit Stellvertretern von gradle.sh und docker; die Testklassen fahren wirklich. ---
# DateiTest und KindTest fehlen hier, damit ein Lauf ohne fahrende Testklasse moeglich ist. EinsTest schreibt den Bericht
# der Vertragsfaelle.
baum i
i="$arbeit/i" ki=integration-einheit
ie="$i/build/reports/integration-test/$ki"
rm "$i/projekt/src/java/$V/"{DateiTest,KindTest}.java
bauen i
ALLE_I="AufbauTest DienstTest EinsTest InnenTest InnenTest\$EigeneTest RessourceTest UmgebungTest ZweiTest"
mkdir -p "$i/einheit/src/integration/kotlin/$V" "$i/build/reports/contract-test" "$i/build/stellvertreter"
cp "$root/tools/repo/integration-test.sh" "$i/tools/repo/"
mv "$i/tools/repo/aufzeichnung/probe.regelsatz" "$i/tools/repo/aufzeichnung/integration.regelsatz"
# Die Liste wechselnder Werte und das Plugin der Integration sind die echten: Ein Lauf ohne Aenderung uebernimmt damit
# trotz neuen temporaeren Ordners und trotz -Xmx, das Gradle setzt.
grep -v '^#' "$root/tools/repo/aufzeichnung/wechselnd-integration.tsv" >>"$i/tools/repo/aufzeichnung/wechselnd.tsv"
cp "$root/build-logic/src/main/kotlin/openiam.integration.gradle.kts" "$i/build-logic/src/main/kotlin/"
printf 'services:\n  a:\n    image: x\n' >"$i/einheit/src/integration/compose.yaml"
echo Port >"$i/einheit/src/integration/ports"
echo '// openiam.integration.bericht' >"$i/einheit/src/integration/kotlin/$V/EinsTest.kt"
vertragsbericht() {
	printf '{"gate":"contract-test","status":"PASS","befunde":[\n{"ruleId":"%s","portId":"Port"}\n]}\n' "$1"
}
vertragsbericht R1 >"$i/build/reports/contract-test/contract-test.json"
printf 'build/\n' >"$i/.gitignore"
cat >"$i/tools/repo/gradle.sh" <<'G'
# Stellvertreter von gradle.sh: klassenauswahl schreibt die Vorgaben, integration faehrt die Testklassen.
set -euo pipefail
echo "gradle $1" >>"$PROBE_PROTOKOLL"
pfad="$PROBE_PFAD" argumente=("-Dprobe.schalter=$PROBE_SCHALTER" "-Dprobe.gesetzt=,$(ls "$PROBE_SCHALTER" | paste -sd,)," "-Dprobe.baum=$PROBE_BAUM")
werkzeug() { printf 'java\t%s\nklassenpfad\t%s\n' "$PROBE_JAVA" "$PROBE_WERKZEUG" >"$1"; }
# Wie openiam.klassenauswahl: je Aufruf ein eigener temporaerer Ordner. Wie Gradle: Ohne maxHeapSize am Task
# integrationTest bekommt der Testprozess -Xmx512m, und die Vorgabe nennt es nicht.
if [ -n "${OPENIAM_KLASSENAUSWAHL:-}" ]; then
	temp="$OPENIAM_KLASSENAUSWAHL/temp$(date +%s%N)"
	mkdir "$temp"
	argumente+=("-Djava.io.tmpdir=$temp")
fi
heap="$(sed -n 's/^    maxHeapSize = "\(.*\)"$/-Xmx\1/p' "$PROBE_BAUM/build-logic/src/main/kotlin/openiam.integration.gradle.kts")"
if [ "$1" = klassenauswahl ]; then
	w="$OPENIAM_KLASSENAUSWAHL"
	[ -z "$heap" ] || argumente+=("$heap")
	printf '%s' "$pfad" >"$w/klassenpfad"
	printf '%s' "$PROBE_BAUM/projekt/build/classes/java/test" >"$w/testklassen"
	werkzeug "$w/werkzeug"
	exec "$PROBE_JAVA/bin/java" -cp "$PROBE_LAUFKLASSE:$PROBE_WERKZEUG" probe.Vorgaben "$w/vorgabe" \
		"$OPENIAM_KLASSENAUSWAHL_EINTRAEGE" "$PROBE_BAUM" "$OPENIAM_KLASSENAUSWAHL_WECHSELND" jdk "${argumente[@]}"
fi
klassen=()
while IFS= read -r klasse; do
	[ -z "${OPENIAM_KLASSENAUSWAHL:-}" ] || ! grep -qxF "$klasse" "$OPENIAM_KLASSENAUSWAHL/uebernehmen" || continue
	klassen+=("$klasse")
done <<<"$PROBE_KLASSEN"
printf 'gefahren %s\n' "${klassen[@]}" >>"$PROBE_PROTOKOLL"
# Wie openiam.klassenauswahl: die Folge der Testklassen dieses Tasks.
[ -z "${OPENIAM_KLASSENAUSWAHL:-}" ] || printf 'task\t%s\n' "${klassen[@]}" >>"$OPENIAM_KLASSENAUSWAHL/reihenfolge"
sed -s '1d; s/^/vermerkt /' "$OPENIAM_KLASSENAUSWAHL_ABLAGE"/*.offen/*-* >>"$PROBE_PROTOKOLL" 2>/dev/null || true
[ -z "${PROBE_FEST:-}" ] || chmod 500 "$PROBE_FEST"
# Waehrend des Laufs entfernt ein anderer den Eintrag von PROBE_ENTFAELLT; dann faehrt sie im Nachlauf.
[ -z "${PROBE_ENTFAELLT:-}" ] || rm -rf "${OPENIAM_KLASSENAUSWAHL_ABLAGE:?}"/*/"$PROBE_ENTFAELLT"
ablage="${OPENIAM_AUFZEICHNUNG_ABLAGE:-}" agent=()
if [ -n "$ablage" ] && [ -z "${PROBE_OHNE_AGENT:-}" ]; then
	printf '%s\n' "kern=$PROBE_KERN" "werkzeug=$PROBE_WERKZEUG" "ablage=$ablage" "wurzel=$PROBE_BAUM" \
		"einmalig=$PROBE_BAUM/tools/repo/aufzeichnung/einmalig.tsv" "klassenpfad=$pfad" \
		"wechselnd=${OPENIAM_KLASSENAUSWAHL_WECHSELND:-$PROBE_BAUM/tools/repo/aufzeichnung/wechselnd.tsv}" >"$ablage/konfiguration"
	printf '%s' "$pfad" >"$ablage/klassenpfad"
	werkzeug "$ablage/werkzeug"
	agent=(-Xshare:off "-javaagent:$PROBE_AGENT=$ablage/konfiguration")
fi
ergebnisse="$PROBE_BAUM/einheit/build/test-results/integrationTest"
mkdir -p "$ergebnisse"
[ -z "${PROBE_VERTRAG:-}" ] || ! grep -qx "gefahren .*EinsTest" "$PROBE_PROTOKOLL" ||
	printf '%s\n' "$PROBE_VERTRAG" >"$4/contract-test.json"
rc=0
(cd "$PROBE_BAUM/projekt" && "$PROBE_JAVA/bin/java" "${agent[@]}" "${heap:--Xmx512m}" "${argumente[@]}" -cp "$pfad" probe.Faelle \
	"$ergebnisse" "${klassen[@]}") || rc=$?
# Der Testprozess stirbt, bevor PROBE_STUMM einen Fall meldet, oder er endet mit PROBE_ENDE.
[ -z "${PROBE_STUMM:-}" ] || rm "$ergebnisse/TEST-$PROBE_STUMM.xml"
rc="${PROBE_ENDE:-$rc}"
if [ -n "${PROBE_HALT:-}" ]; then
	: >"$PROBE_HALT"
	sleep 60
fi
exit "$rc"
G
cat >"$arbeit/docker" <<'D'
#!/usr/bin/env bash
# Stellvertreter von docker: ein Dienst a, dessen Zustand PROBE_ZUSTAND nennt; PROBE_REST bleibt nach dem Abbau.
echo "docker $*" >>"$PROBE_PROTOKOLL"
case "$*" in
*"config --services") echo a ;;
*"ps -a --format"*) [ -z "$PROBE_ZUSTAND" ] || echo "$PROBE_ZUSTAND" ;;
"ps -a -q"*) [ -z "${PROBE_REST:-}" ] || echo "$PROBE_REST" ;;
esac
D
mkdir "$arbeit/bin"
mv "$arbeit/docker" "$arbeit/bin/docker"
chmod +x "$arbeit/bin/docker"
git_i() { GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null git -C "$i" -c user.name=p -c user.email=p@example.invalid "$@"; }
# belege: gueltige Belege eines Freigabelaufs; freigeben <datei> <regelsatz> <ziel> schreibt daraus die Zeile.
belege() {
	local art
	printf 'reihenfolge\tgleich\n'
	for art in METHODE AUFBAU RESSOURCE SCHEMA EINRICHTUNG BIBLIOTHEK DIENST JVM UMGEBUNG; do
		printf 'fehler\tF-%s\t%s\tx.A\tx.A,x.B\n' "$art" "$art"
	done
	printf 'zeit\ts%s\t100\t50\tgefahren\n' 1 2 3
	printf 'anteil\t2\t100\n'
}
freigeben() {
	local dateien
	rc=0
	aus="$arbeit/freigeben.aus"
	dateien="$(. "${2%/aufzeichnung/*}/klassenauswahl.sh" && klassenauswahl_dateien "$2" | grep -v "${OHNE_DATEI:-^$}" | paste -sd:)"
	"$java_home/bin/java" -cp "$arbeit/werkzeug:$asm" openiam.aufzeichnung.Klassenauswahl freigeben "ziel=$3" \
		"dateien=$dateien" "regelsatz=$2" "freigabe=$1" "belege=$arbeit/belege" "commit=$(printf '%040d' 1)" >"$aus" 2>&1 || rc=$?
}
belege >"$arbeit/belege"
freigeben "$i/tools/repo/aufzeichnung/freigabe.tsv" "$i/tools/repo/aufzeichnung/integration.regelsatz" "$ki"
[ "$rc" -eq 0 ] || die "Freigabe der Einheit: $(cat "$aus")"
git_i init -q && git_i add -A && git_i commit -qm probe

# einheit [<variable=wert>...]: ein Lauf der Einheit; Ausgabe in $aus, Exit in $rc, Protokoll in $protokoll.
protokoll="$arbeit/protokoll"
mkdir "$arbeit/abgebrochen"
einheit() {
	zaehler=$((zaehler + 1)) rc=0 aus="$arbeit/einheit-$zaehler.aus"
	: >"$protokoll"
	env "PATH=$arbeit/bin:$PATH" "OPENIAM_KLASSENAUSWAHL_ABLAGE=$arbeit/eintraege-i" "PROBE_PROTOKOLL=$protokoll" \
		"PROBE_BAUM=$i" "PROBE_SCHALTER=$arbeit/schalter" "PROBE_JAVA=$java_home" "PROBE_WERKZEUG=$arbeit/werkzeug:$asm" \
		"PROBE_LAUFKLASSE=$arbeit/laufklasse" "PROBE_KERN=$arbeit/kern.jar" "PROBE_AGENT=$arbeit/agent.jar" \
		"PROBE_PFAD=$i/projekt/build/classes/java/test:$i/projekt/build/resources/test:$arbeit/laufklasse:$junit" \
		"PROBE_KLASSEN=$(tr ' ' '\n' <<<"$ALLE_I" | sed "s/^/$P./")" "PROBE_VERTRAG=$(vertragsbericht R1)" \
		"PROBE_ZUSTAND=a running healthy" "$@" \
		bash "$i/tools/repo/integration-test.sh" integration einheit "$ki" einheit >"$aus" 2>&1 || rc=$?
}
# fuhr <zelle> <exit> <Klassen>
fuhr() {
	local soll ist
	[ "$rc" -eq "$2" ] || fehlt "$1" "Exit $rc statt $2: $(tail -n 4 "$aus" | tr '\n' ' ')"
	soll="$(tr ' ' '\n' <<<"$3" | sed '/^$/d' | LC_ALL=C sort | tr '\n' ' ')"
	ist="$(sed -n "s/^gefahren $P\.//p" "$protokoll" | LC_ALL=C sort | tr '\n' ' ')"
	[ "$ist" = "$soll" ] || fehlt "$1" "gefahren '$ist', erwartet '$soll'"
	# Jede gefahrene Testklasse war beim Start ihres Testprozesses vorgemerkt.
	grep -qxF "vermerkt *" "$protokoll" || grep -q "nicht beschreibbar" "$aus" ||
		[ -z "$(comm -23 <(sed -n 's/^gefahren //p' "$protokoll" | sort -u) <(sed -n 's/^vermerkt //p' "$protokoll" | sort -u))" ] ||
		fehlt "$1" "eine gefahrene Testklasse war nicht vorgemerkt"
}
neu_i() {
	rm -rf "$arbeit/eintraege-i" "$arbeit/schalter"
	mkdir "$arbeit/schalter"
}
neu_i
einheit
fuhr "Lauf erster" 0 "$ALLE_I"
sagt "Lauf erster" "Auswahl: $ki, Modus auswahl, Aufzeichnung an, Uebernahme an"
grep -qx "Aufzeichnung an" "$ie/aufzeichnung.txt" || fehlt "Lauf erster" "Bericht ohne Aufzeichnung an"
einheit
fuhr "Lauf A1" 0 ""
if grep -q "^docker\( compose.*\)\? \(info\|up\|ps\|config\)\|gradle integration" "$protokoll"; then
	fehlt "Lauf A1" "Docker oder Test-Task gestartet: $(tr '\n' ' ' <"$protokoll")"
fi
grep -q "uebernommen $P.EinsTest aus Lauf" "$ie/auswahl.txt" || fehlt "Lauf A1" "Bericht ohne uebernommene Klasse"
cmp -s "$ie/contract-test.json" <(vertragsbericht R1) || fehlt "Lauf A19" "Vertragsfaelle der uebernommenen Klasse"
touch "$arbeit/schalter/ZweiTest"
einheit
fuhr "Lauf Schalter zaehlt nicht" 0 ""
rm "$arbeit/schalter/ZweiTest"

# Was die Auswahl abschaltet, faehrt alles auf dem Weg ohne Auswahl und nennt den Grund.
for fall in "OPENIAM_KLASSENAUSWAHL_MODUS=aus|im Aufruf abgeschaltet" "OPENIAM_DURCHSTICH_ABDECKUNG=x|Messlauf der Abdeckung" \
	"OPENIAM_KLASSENAUSWAHL_ABLAGE=/dev/null/x|Ablage der Eintraege ist nicht beschreibbar"; do
	einheit "${fall%%|*}"
	fuhr "Lauf ${fall%%|*}" 0 "$ALLE_I"
	sagt "Lauf ${fall%%|*}" "Uebernahme aus: "
	sagt "Lauf ${fall%%|*}" "${fall#*|}"
	grep -qx "Aufzeichnung aus" "$ie/aufzeichnung.txt" || fehlt "Lauf ${fall%%|*}" "Aufzeichnung nicht aus"
done
# Ein fremdes Arbeitsverzeichnis aus der Umgebung waehlt nichts aus.
mkdir "$arbeit/fremd"
echo "$P.EinsTest" >"$arbeit/fremd/uebernehmen"
einheit OPENIAM_KLASSENAUSWAHL_MODUS=aus "OPENIAM_KLASSENAUSWAHL=$arbeit/fremd"
fuhr "Lauf fremdes Verzeichnis" 0 "$ALLE_I"
einheit
fuhr "Lauf gruen ohne Auswahl behaelt Eintraege" 0 ""
einheit OPENIAM_KLASSENAUSWAHL_MODUS=voll
fuhr "Lauf voll" 0 "$ALLE_I"
head -n 1 "$ie/auswahl.txt" | grep -q "Uebernahme aus" || fehlt "Lauf voll" "$(head -n 1 "$ie/auswahl.txt")"
grep -qx "Aufzeichnung aus" "$ie/aufzeichnung.txt" || fehlt "Lauf voll" "Aufzeichnung nicht aus"
einheit OPENIAM_KLASSENAUSWAHL_MODUS=anders
[ "$rc" -eq 2 ] || fehlt "Lauf Modus" "Exit $rc statt 2"
frei="$i/tools/repo/aufzeichnung/freigabe.tsv"
mv "$frei" "$arbeit/freigabe-i"
einheit
fuhr "Lauf ohne Freigabe" 0 "$ALLE_I"
sagt "Lauf ohne Freigabe" "keine Freigabe fuer $ki"
grep -qx "Aufzeichnung aus" "$ie/aufzeichnung.txt" || fehlt "Lauf ohne Freigabe" "Aufzeichnung nicht aus"
mv "$arbeit/freigabe-i" "$frei"

# Ein roter oder abgebrochener Lauf ohne Auswahl entwertet das fruehere PASS: Der Fehler bleibt im naechsten Lauf rot.
rot_danach() {
	einheit
	fuhr "$1 danach" 1 "$2"
	rm "$arbeit/schalter/EinsTest"
}
for fall in OPENIAM_KLASSENAUSWAHL_MODUS=aus OPENIAM_DURCHSTICH_ABDECKUNG=x OPENIAM_AUFZEICHNUNG=1 ohne voll; do
	neu_i
	einheit
	touch "$arbeit/schalter/EinsTest"
	case "$fall" in
	ohne | voll)
		mv "$frei" "$arbeit/freigabe-i"
		einheit "OPENIAM_KLASSENAUSWAHL_MODUS=$([ "$fall" = voll ] && echo voll || echo auswahl)"
		mv "$arbeit/freigabe-i" "$frei"
		;;
	*) einheit "$fall" ;;
	esac
	fuhr "Lauf rot $fall" 1 "$ALLE_I"
	sagt "Lauf rot $fall" "Eintraege von $ki verworfen"
	rot_danach "Lauf rot $fall" "$ALLE_I"
done
# Eine gefahrene Testklasse ohne Ergebnis verliert ihr PASS, auch wenn sonst nichts den Lauf rot macht: mit voll, mit
# Auswahl und als Ausnahme, die danach entfaellt. Endet der Testprozess rot und keine Testklasse ist es, verlieren es
# alle gefahrenen; eine rote Testklasse erklaert das Ende, und die uebrigen behalten ihres.
ausnahme() {
	printf '%s' "${1:+$P.$1	DATEI	Probe	slice-001
}" >"$i/tools/repo/aufzeichnung/ausnahmen.tsv"
	freigeben "$frei" "$i/tools/repo/aufzeichnung/integration.regelsatz" "$ki"
}
for fall in "stumm voll||EinsTest|PROBE_STUMM=$P.EinsTest PROBE_ENDE=0 OPENIAM_KLASSENAUSWAHL_MODUS=voll" \
	"stumm Ausnahme|EinsTest|EinsTest|PROBE_STUMM=$P.EinsTest PROBE_ENDE=0" \
	"stumm und rot voll||$ALLE_I|PROBE_STUMM=$P.EinsTest PROBE_ENDE=1 OPENIAM_KLASSENAUSWAHL_MODUS=voll" \
	"ohne rote voll||$ALLE_I|PROBE_ENDE=1 OPENIAM_KLASSENAUSWAHL_MODUS=voll" \
	"ohne rote Ausnahme|EinsTest|EinsTest|PROBE_ENDE=1"; do
	IFS='|' read -r fall allein soll angaben <<<"$fall"
	neu_i
	einheit
	ausnahme "$allein"
	# shellcheck disable=SC2086
	einheit $angaben
	fuhr "Lauf $fall" 1 "${allein:-$ALLE_I}"
	ausnahme ""
	einheit
	fuhr "Lauf $fall danach" 0 "$soll"
done
neu_i
einheit "PROBE_STUMM=$P.EinsTest" PROBE_ENDE=0
fuhr "Lauf stumm Auswahl" 1 "$ALLE_I"
einheit
fuhr "Lauf stumm Auswahl danach" 0 EinsTest
neu_i
einheit PROBE_ENDE=1
fuhr "Lauf ohne rote Auswahl" 1 "$ALLE_I"
sagt "Lauf ohne rote Auswahl" "keine Testklasse ist rot"
einheit
fuhr "Lauf ohne rote Auswahl danach" 0 "$ALLE_I"
neu_i
touch "$arbeit/schalter/EinsTest"
einheit
fuhr "Lauf rote erklaert" 1 "$ALLE_I"
rot_danach "Lauf rote erklaert" EinsTest
# Verworfen ist allein ein bestandenes Ergebnis: Eine wechselnde Testklasse faehrt danach weiter in jedem Lauf.
for fall in "ohne Auswahl|$ALLE_I|PROBE_ENDE=1 OPENIAM_KLASSENAUSWAHL_MODUS=aus" "ohne rote|EinsTest|PROBE_ENDE=1"; do
	IFS='|' read -r fall soll angaben <<<"$fall"
	neu_i
	touch "$arbeit/schalter/EinsTest"
	einheit
	rm "$arbeit/schalter/EinsTest"
	einheit
	sagt "Lauf wechselnd $fall" "WECHSELND"
	# shellcheck disable=SC2086
	einheit $angaben
	fuhr "Lauf wechselnd $fall" 1 "$soll"
	einheit
	fuhr "Lauf wechselnd $fall danach" 0 "$soll"
	einheit
	fuhr "Lauf wechselnd $fall wieder" 0 EinsTest
done
# Mit voll erklaert eine rote Testklasse das Ende ebenso; hat ihr Eingang sich geaendert, verliert allein sie ihr PASS.
neu_i
einheit
sed -i 's/^        return 1;/        return 7;/' "$i/projekt/src/java/$V/Hilfe.java"
bauen i
touch "$arbeit/schalter/EinsTest"
einheit OPENIAM_KLASSENAUSWAHL_MODUS=voll
fuhr "Lauf voll rot geaendert" 1 "$ALLE_I"
! grep -q "keine Testklasse ist rot" "$aus" || fehlt "Lauf voll rot geaendert" "die Meldung nennt keine rote Testklasse"
sed -i 's/^        return 7;/        return 1;/' "$i/projekt/src/java/$V/Hilfe.java"
bauen i
rot_danach "Lauf voll rot geaendert" EinsTest
# Mit vorgaenger auf ja, wie im Regelsatz der Integration: VorTest hinterlaesst Daten, wenn der Schalter vor steht; an
# ihnen scheitert ZuletztTest. Der Schalter zaehlt nicht zum Eingang, ZweiTest faehrt zuletzt.
grep -qx $'vorgaenger\tja' "$root/tools/repo/aufzeichnung/integration.regelsatz" ||
	fehlt "Lauf VORGAENGER" "der Regelsatz der Integration schaltet die Vorgaengerinnen nicht ein"
cp "$frei" "$arbeit/freigabe-nein"
sed -i 's/^vorgaenger.*/vorgaenger\tja/' "$i/tools/repo/aufzeichnung/integration.regelsatz"
freigeben "$frei" "$i/tools/repo/aufzeichnung/integration.regelsatz" "$ki"
[ "$rc" -eq 0 ] || die "Freigabe der Einheit: $(cat "$aus")"
qi="$i/projekt/src/java/$V"
sed -e 's/class EinsTest/class VorTest/' \
	-e 's/Schalter.pruefen("EinsTest");/if (System.getProperty("probe.gesetzt").contains(",vor,")) { System.setProperty("probe.gesetzt", ",daten,"); }/' \
	"$qi/EinsTest.java" >"$qi/VorTest.java"
sed -e 's/class EinsTest/class ZuletztTest/' -e 's/"EinsTest"/"daten"/' "$qi/EinsTest.java" >"$qi/ZuletztTest.java"
bauen i
alle_vorher="$ALLE_I"
ALLE_I="${ALLE_I/ ZweiTest/} VorTest ZuletztTest ZweiTest"
for fall in "voll|${ALLE_I/ ZweiTest/}|OPENIAM_KLASSENAUSWAHL_MODUS=voll" "aus|$ALLE_I|OPENIAM_KLASSENAUSWAHL_MODUS=aus" \
	"stumm|$ALLE_I|PROBE_STUMM=$P.ZuletztTest OPENIAM_KLASSENAUSWAHL_MODUS=voll" \
	"Ausfall|$ALLE_I|PROBE_ZUSTAND=a@exited@ OPENIAM_KLASSENAUSWAHL_MODUS=voll"; do
	IFS='|' read -r fall soll angaben <<<"$fall"
	neu_i
	einheit
	fuhr "Lauf VORGAENGER $fall gruen" 0 "$ALLE_I"
	# ZuletztTest aendert sich, damit ein voller Lauf den Eintraegen nicht widerspricht.
	aendern i ZuletztTest 's/Schalter.pruefen/System.out.println("x"); Schalter.pruefen/'
	touch "$arbeit/schalter/vor"
	# Eine andere rote Testklasse erklaert das Ende des Laufs; dass ZuletztTest kein Ergebnis hat, zaehlt trotzdem.
	if [ "$fall" = stumm ]; then
		touch "$arbeit/schalter/EinsTest"
		aendern i EinsTest 's/Schalter.pruefen/System.out.println("x"); Schalter.pruefen/'
	fi
	read -r -a angaben <<<"$angaben"
	einheit "${angaben[@]//@/ }"
	fuhr "Lauf VORGAENGER $fall rot" 1 "$ALLE_I"
	einheit
	fuhr "Lauf VORGAENGER $fall danach" 1 "$soll"
	einheit
	fuhr "Lauf VORGAENGER $fall bleibt" 1 "${ALLE_I/ ZweiTest/}"
done
sed -i 's/System.out.println("x"); //' "$qi/EinsTest.java"
rm "$qi/VorTest.java" "$qi/ZuletztTest.java"
bauen i
ALLE_I="$alle_vorher"
sed -i 's/^vorgaenger.*/vorgaenger\tnein/' "$i/tools/repo/aufzeichnung/integration.regelsatz"
mv "$arbeit/freigabe-nein" "$frei"
neu_i
# abbrechen <Signal> [<variable=wert>...]: ein Lauf, dem nach den Testklassen ein Signal an die ganze Gruppe das Ende setzt.
abbrechen() {
	local gruppe signal="$1"
	shift
	rm -f "$arbeit/haelt"
	set -m
	einheit "PROBE_HALT=$arbeit/haelt" "$@" &
	gruppe=$!
	set +m
	for _ in $(seq 600); do [ ! -e "$arbeit/haelt" ] || break; sleep 0.1; done
	[ -e "$arbeit/haelt" ] || fehlt "Lauf Abbruch" "der Lauf erreicht die Testklassen nicht"
	kill "-$signal" -- "-$gruppe"
	wait "$gruppe" 2>/dev/null || true
	# Nach TERM raeumt das Laufskript noch auf, nach KILL niemand.
	for _ in $(seq 100); do
		[ "$signal" = TERM ] && [ -n "$(find "$arbeit/eintraege-i/$ki.offen" -type f -name "*-*" 2>/dev/null)" ] || break
		sleep 0.1
	done
}
for fall in TERM:aus TERM:auswahl KILL:aus KILL:auswahl; do
	signal="${fall%%:*}" fall="${fall#*:}"
	neu_i
	einheit
	touch "$arbeit/schalter/EinsTest"
	# Mit Auswahl faehrt allein EinsTest, als Ausnahme: Ihr PASS hat den gleichen Eingang.
	[ "$fall" = aus ] || printf '%s\tDATEI\tProbe\tslice-001\n' "$P.EinsTest" >"$i/tools/repo/aufzeichnung/ausnahmen.tsv"
	[ "$fall" = aus ] || freigeben "$frei" "$i/tools/repo/aufzeichnung/integration.regelsatz" "$ki"
	abbrechen "$signal" "OPENIAM_KLASSENAUSWAHL_MODUS=$fall" "TMPDIR=$arbeit/abgebrochen"
	[ "$signal" = KILL ] || [ -z "$(find "$arbeit/eintraege-i/$ki.offen" -type f -name "*-*" 2>/dev/null)" ] || fehlt "Lauf Abbruch $fall" "der Vermerk bleibt nach TERM"
	: >"$i/tools/repo/aufzeichnung/ausnahmen.tsv"
	freigeben "$frei" "$i/tools/repo/aufzeichnung/integration.regelsatz" "$ki"
	davor="Lauf Abbruch $signal $fall"
	rot_danach "$davor" "$([ "$fall" = aus ] && echo "$ALLE_I" || echo EinsTest)"
	[ "$signal" = TERM ] || grep -q "ein Lauf endete ohne Urteil je Testklasse" "$ie/auswahl.txt" || fehlt "$davor" "der Grund fehlt"
done
neu_i
einheit
sed -i 's/^        return 1;/        return 7;/' "$i/projekt/src/java/$V/Hilfe.java"
bauen i
einheit "PROBE_ENTFAELLT=$P.ZweiTest"
fuhr "Lauf Nachlauf" 0 "EinsTest ZweiTest"
sagt "Lauf Nachlauf" "Auswahl: Nachlauf, 1 Eintraege"
sed -i 's/^        return 7;/        return 1;/' "$i/projekt/src/java/$V/Hilfe.java"
bauen i
neu_i
einheit
abbrechen KILL OPENIAM_KLASSENAUSWAHL_MODUS=aus "TMPDIR=$arbeit/abgebrochen"
einheit
fuhr "Lauf Abbruch KILL ohne Fehler danach" 0 "$ALLE_I"
einheit
fuhr "Lauf Abbruch KILL ohne Fehler erledigt" 0 ""
# Ein Vermerk eines laufenden Prozesses bleibt und waehlt nichts aus; einer aus einem frueheren Rechnerstart, mit anderer
# Startzeit oder ohne lesbaren Kopf gilt als abgebrochen.
offen="$arbeit/eintraege-i/$ki.offen"
beginn="$(sed 's/.*) //' "/proc/$$/stat" | cut -d' ' -f20)" start="$(cat /proc/sys/kernel/random/boot_id)"
mkdir "$offen"
printf '%s\n' "$$ $beginn $start" "$P.EinsTest" >"$offen/p"
einheit
fuhr "Lauf Vermerk laufend" 0 ""
[ -e "$offen/p" ] || fehlt "Lauf Vermerk laufend" "der Vermerk ist weg"
for kopf in "$$ $beginn anderer-start" "$$ 1$beginn $start" "unlesbar"; do
	printf '%s\n' "$kopf" "$P.EinsTest" >"$offen/p"
	einheit
	fuhr "Lauf Vermerk $kopf" 0 EinsTest
	[ ! -e "$offen/p" ] || fehlt "Lauf Vermerk $kopf" "der Vermerk bleibt"
	mkdir -p "$offen"
done
: >"$offen/p"
einheit
fuhr "Lauf Vermerk leer" 0 "$ALLE_I"
# Lassen sich die Eintraege nicht entwerten, ist der Lauf kein Ergebnis.
neu_i
einheit
touch "$arbeit/schalter/EinsTest"
einheit OPENIAM_KLASSENAUSWAHL_MODUS=aus "PROBE_FEST=$offen"
chmod 700 "$offen"
[ "$rc" -eq 2 ] || fehlt "Lauf rot, Eintraege fest" "Exit $rc statt 2"
sagt "Lauf rot, Eintraege fest" "stehen noch"
rot_danach "Lauf rot, Eintraege fest" "$ALLE_I"
# Laesst sich der Vermerk nicht schreiben, faehrt keine Testklasse.
neu_i
einheit
rm -rf "$offen"
chmod 500 "$arbeit/eintraege-i"
einheit OPENIAM_KLASSENAUSWAHL_MODUS=aus
chmod 700 "$arbeit/eintraege-i"
fuhr "Lauf Vermerk fest" 2 ""
sagt "Lauf Vermerk fest" "der Vermerk zu $ki laesst sich nicht schreiben"

# A14: Ein Fehler der Aufzeichnung aendert das Ergebnis nicht.
neu_i
einheit PROBE_OHNE_AGENT=1
fuhr "Lauf A14" 0 "$ALLE_I"
sagt "Lauf A14" "Aufzeichnung: ungueltig"
einheit
fuhr "Lauf A14 danach" 0 "$ALLE_I"

# A18, A8: Dienst nicht erreichbar, Einrichtung gescheitert, Abbau mit Rest.
for fall in "PROBE_ZUSTAND=a exited |Ausfall der Testumgebung: a" "PROBE_ZUSTAND=a running unhealthy|Ausfall der Testumgebung: a" \
	"PROBE_ZUSTAND=|Ausfall der Testumgebung: Einrichtung ohne Dienst"; do
	neu_i
	touch "$arbeit/schalter/EinsTest"
	einheit "${fall%%|*}"
	fuhr "Lauf A18 ${fall%%|*}" 1 "$ALLE_I"
	sagt "Lauf A18 ${fall%%|*}" "${fall#*|}"
	rm "$arbeit/schalter/EinsTest"
	einheit
	fuhr "Lauf A18 danach" 0 "$ALLE_I"
	einheit
	fuhr "Lauf A18 nicht wechselnd" 0 ""
done
neu_i
einheit PROBE_REST=abc
fuhr "Lauf A8" 0 "$ALLE_I"
sagt "Lauf A8" "Abbau gescheitert: docker ps -a nennt noch Teile"
einheit
fuhr "Lauf A8 danach" 0 "$ALLE_I"

# A19: Ohne Bericht der Vertragsfaelle oder mit einem fehlenden Fall ist die Einheit nicht PASS, auch aus einem Eintrag.
for fall in "|kein Bericht der Vertragsfaelle" "$(vertragsbericht R2)|weichen vom Fake-Lauf ab"; do
	neu_i
	einheit "PROBE_VERTRAG=${fall%|*}"
	fuhr "Lauf A19" 1 "$ALLE_I"
	einheit
	fuhr "Lauf A19 uebernommen" 1 ""
	sagt "Lauf A19 uebernommen" "${fall##*|}"
done

# A17: Das Skript des Freigabelaufs an einem Stellvertreter von integration-test.sh: Der Inhalt von einheit/lage.txt
# bestimmt, welche Testklasse im vollen Lauf und im Lauf mit Auswahl rot ist.
j="$arbeit/j"
mkdir -p "$j/tools/repo/aufzeichnung" "$j/tools/repo/integration" "$j/gradle" "$j/einheit/src/integration" "$j/stempel" \
	"$j/build/reports/contract-test" "$j/.harness/state/tools" "$j/.cache-gradle" "$arbeit/fakejava/bin" "$arbeit/heim"
cp "$root/tools/repo/"{aufzeichnung-freigabe.sh,klassenauswahl.sh} "$j/tools/repo/"
werkzeug_dateien "$j"
cp "$i/tools/repo/aufzeichnung/"{integration.regelsatz,einmalig.tsv,ausnahmen.tsv,wechselnd.tsv} "$j/tools/repo/aufzeichnung/"
echo 'default=21' >"$j/gradle/jvm-targets.properties"
echo '    image: x' >"$j/tools/repo/integration/compose-generator.yaml"
echo gut >"$j/einheit/lage.txt"
echo alt >"$j/stempel/integration-einheit-jdk21"
echo x >"$j/einheit/src/integration/compose.yaml"
echo x >"$j/build/reports/contract-test/contract-test.json"
printf 'build/\n/.cache-gradle\n/.harness/state/\n' >"$j/.gitignore"
cat >"$arbeit/fakejava/bin/java" <<FJ
#!/usr/bin/env bash
case " \$* " in
*" allein=x.B="*) echo Vergleich mit x.B ;;
*" reihenfolge "*) echo Vergleich; [ -z "\${PROBE_ALLEIN:-}" ] || echo "  ohne Vorgaengerin zu fahren: x.B"; exit "\${PROBE_FOLGE:-0}" ;;
*) exec "$java_home/bin/java" "\$@" ;;
esac
FJ
chmod +x "$arbeit/fakejava/bin/java"
cat >"$j/tools/repo/integration-test.sh" <<'IT'
set -euo pipefail
baum="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
if [ "$1" = ddl-schreiben ]; then echo "ddl $2 $3" >>"$PROBE_PROTOKOLL" && exit 0; fi
lage="$(cat "$baum/$4/lage.txt")"
echo "lauf $OPENIAM_KLASSENAUSWAHL_MODUS $lage $(ls "$baum/$4/src/integration/resources" 2>/dev/null || true)" >>"$PROBE_PROTOKOLL"
if grep -q 'Zuerst$' "$baum/$4/src/integration/resources/junit-platform.properties" 2>/dev/null; then
	sed -n 's/.*testClass.name != "\(.*\)" .*/zuerst \1/p' \
		"$baum/$4/src/integration/kotlin/freigabelauf/Folge.kt" >>"$PROBE_PROTOKOLL"
fi
# Auch der Arbeitsbaum darf sich aendern.
[ -z "${PROBE_AENDERN:-}" ] || echo "# neu" >>"$PROBE_AENDERN"
# Der Bericht im Arbeitsbaum darf waehrend des Freigabelaufs wegfallen.
rm -f "$PROBE_BERICHT"
rot=0 wort=PASS
case "$lage $OPENIAM_KLASSENAUSWAHL_MODUS" in "boese "* | "still aus") rot=1 wort=FAIL ;; esac
if [ "$OPENIAM_KLASSENAUSWAHL_MODUS" = aus ]; then
	sleep 0.3
	ort="$baum/$4/build/test-results/integrationTest"
	mkdir -p "$ort"
	printf '<?xml version="1.0"?>\n<testsuite name="x.%s" tests="1" skipped="0" failures="%s" errors="0">\n' A "$rot" >"$ort/TEST-x.A.xml"
	printf '<?xml version="1.0"?>\n<testsuite name="x.%s" tests="1" skipped="0" failures="0" errors="0">\n' B >"$ort/TEST-x.B.xml"
else
	mkdir -p "$OPENIAM_KLASSENAUSWAHL_ABLAGE" "$baum/build/reports/integration-test/$3" "$baum/build/aufzeichnung/auswahl/$3-1"
	# Mit Eintraegen faehrt x.A allein bei geaenderter Lage und x.B allein mit den Gruenden PROBE_GRUND; ohne Aenderung
	# faehrt allein PROBE_FAEHRT.
	a="  gelaufen    x.A $wort" b="  gelaufen    x.B PASS"
	if [ -e "$OPENIAM_KLASSENAUSWAHL_ABLAGE/eintrag" ]; then
		if [ "$lage" = gut ]; then
			[ "${PROBE_FAEHRT:-}" = x.A ] || a="  uebernommen x.A aus Lauf l, Commit c"
			[ -n "${PROBE_FAEHRT:-}" ] || b="  uebernommen x.B aus Lauf l, Commit c"
			[ "${PROBE_FAEHRT:-}" != keine ] || a="" b=""
		else
			a="$a$(printf '\n    %s x' METHODE AUFBAU RESSOURCE SCHEMA EINRICHTUNG BIBLIOTHEK DIENST JVM UMGEBUNG)"
			b="$b$(printf '\n    %s x' ${PROBE_GRUND:-})"
			[ -n "${PROBE_GRUND:-}" ] || b="  uebernommen x.B aus Lauf l, Commit c"
		fi
	fi
	echo x >>"$OPENIAM_KLASSENAUSWAHL_ABLAGE/eintrag"
	printf 'java\t%s\nklassenpfad\t%s\n' "$PROBE_FAKEJAVA" "$PROBE_WERKZEUG" >"$baum/build/aufzeichnung/auswahl/$3-1/werkzeug"
	printf '%s\n' "Auswahl: $3, Modus x, Aufzeichnung an, Uebernahme an" "$a" "$b" "$3: Summe" \
		"  nicht bestimmbar: 1 von 100 ms" >"$baum/build/reports/integration-test/$3/auswahl.txt"
fi
exit "$rot"
IT
git_j() { GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null git -C "$j" -c user.name=p -c user.email=p@example.invalid "$@"; }
git_j init -q
# freigabelauf <zelle> <exit> <Ersatz der ersten Zeile> [<variable=wert>]: je Kennung ein eingebauter Fehler.
freigabelauf() {
	local art lage="$3" vorher
	for art in METHODE AUFBAU RESSOURCE SCHEMA EINRICHTUNG BIBLIOTHEK DIENST JVM UMGEBUNG; do
		printf 'f-%s\t%s\teinheit/lage.txt\tgut\\n\t%s\\n\t%s\n' "${art,,}" "$art" "$lage" "$([ "$art" = SCHEMA ] && echo ja || echo nein)"
		lage=boese
	done >"$j/tools/repo/aufzeichnung/fehler-einheit.tsv"
	rm -f "$j/tools/repo/aufzeichnung/freigabe.tsv"
	git_j add -A && git_j commit -qm "$1" --allow-empty
	vorher="$(cat "$j/stempel/"*)"
	zaehler=$((zaehler + 1))
	erneut "${@:4}"
	[ "$rc" -eq "$2" ] || fehlt "$1" "Exit $rc statt $2: $(tail -n 3 "$aus" | tr '\n' ' ')"
	[ "$vorher" = "$(cat "$j/stempel/"*)" ] || fehlt "$1" "stempel/ geaendert"
	[ ! -e "$arbeit/heim/open-iam/klassen" ] || fehlt "$1" "Eintraege des Benutzers geaendert"
	if [ "$2" -eq 0 ]; then
		grep -q "^integration-einheit-jdk21" "$j/tools/repo/aufzeichnung/freigabe.tsv" || fehlt "$1" "keine Zeile"
	else
		[ ! -e "$j/tools/repo/aufzeichnung/freigabe.tsv" ] || fehlt "$1" "Freigabedatei trotz Mangel"
	fi
}
erneut() {
	rc=0 aus="$arbeit/freigabelauf.aus"
	: >"$protokoll"
	echo x >"$j/build/reports/contract-test/contract-test.json"
	env "PROBE_BERICHT=$j/build/reports/contract-test/contract-test.json" "XDG_STATE_HOME=$arbeit/heim" "PROBE_PROTOKOLL=$protokoll" "PROBE_FAKEJAVA=$arbeit/fakejava" \
		"PROBE_WERKZEUG=$arbeit/werkzeug:$asm" "$@" bash "$j/tools/repo/aufzeichnung-freigabe.sh" einheit >"$aus" 2>&1 || rc=$?
}
mkdir -p "$arbeit/heim/open-iam/freigabe/einheit/aenderungen"
for fall in 1 2 3; do
	printf -- '--- a/einheit/zeit.txt\n+++ b/einheit/zeit.txt\n@@ -0,0 +1 @@\n+%s\n' "$fall" \
		>"$arbeit/heim/open-iam/freigabe/einheit/aenderungen/z$fall.patch"
done
freigabelauf "Freigabelauf gut" 0 boese
[ "$(grep -c '^lauf freigabelauf gut junit-platform.properties' "$protokoll")" -eq 3 ] ||
	fehlt "Freigabelauf gut" "nicht drei Laeufe mit Folge: $(tr '\n' ' ' <"$protokoll")"
[ "$(grep -c '^ddl einheit ableitung:einheit' "$protokoll")" -eq 1 ] || fehlt "Freigabelauf gut" "DDL nicht abgeleitet"
summe="$(cut -f5 "$j/tools/repo/aufzeichnung/freigabe.tsv")"
git_j checkout -q -- . && git_j clean -fdq
erneut
[ "$rc" -eq 0 ] && [ ! -s "$protokoll" ] || fehlt "Freigabelauf erneut" "Exit $rc, $(wc -l <"$protokoll") Laeufe"
# Die Freigabe nennt die Regeln der geprueften Kopie, auch wenn der Arbeitsbaum inzwischen andere hat.
for datei in aufzeichnung/integration.regelsatz aufzeichnung/einmalig.tsv aufzeichnung/wechselnd.tsv klassenauswahl.sh \
	../../build-logic/src/main/kotlin/openiam.integration.gradle.kts; do
	freigabelauf "Freigabelauf $datei" 0 boese "PROBE_AENDERN=$j/tools/repo/$datei"
	[ "$(cut -f5 "$j/tools/repo/aufzeichnung/freigabe.tsv")" = "$summe" ] ||
		fehlt "Freigabelauf $datei" "die Zeile nennt die Summe der geaenderten Datei"
	git_j checkout -q -- . && git_j clean -fdq
done
freigabelauf "Freigabelauf still" 1 still
sagt "Freigabelauf still" "f-methode: x.A ist mit"
freigabelauf "Freigabelauf ungeeignet" 1 harmlos
sagt "Freigabelauf ungeeignet" "f-methode macht im vollen Lauf keine Klasse rot"
# Ohne Aenderung faehrt eine Testklasse: Das Skript endet vor dem ersten Fehler, ausser ausnahmen.tsv nennt sie.
for fall in x.A x.B; do
	freigabelauf "Freigabelauf nicht uebernommen $fall" 2 boese "PROBE_FAEHRT=$fall"
	sagt "Freigabelauf nicht uebernommen $fall" "unveraendert: ohne Aenderung gefahren statt uebernommen: "
	! grep -q "^lauf .* boese" "$protokoll" || fehlt "Freigabelauf nicht uebernommen $fall" "ein Fehler ist gefahren"
done
cp "$j/tools/repo/aufzeichnung/ausnahmen.tsv" "$arbeit/ausnahmen-j"
printf 'x.B\tDATEI\tProbe\tslice-1\n' >>"$j/tools/repo/aufzeichnung/ausnahmen.tsv"
freigabelauf "Freigabelauf Ausnahme" 0 boese PROBE_FAEHRT=x.B
freigabelauf "Freigabelauf Ausnahme andere" 2 boese PROBE_FAEHRT=x.A
cp "$arbeit/ausnahmen-j" "$j/tools/repo/aufzeichnung/ausnahmen.tsv"
freigabelauf "Freigabelauf ohne Testklasse" 2 boese PROBE_FAEHRT=keine
sagt "Freigabelauf ohne Testklasse" "unveraendert: keine Testklasse uebernommen"
# Mit einem Fehler faehrt alles: Es zaehlt allein, wenn jede Testklasse die Kennung des Fehlers nennt.
freigabelauf "Freigabelauf fremder Grund" 2 boese PROBE_GRUND=JVM
sagt "Freigabelauf fremder Grund" "f-methode-auswahl: nichts uebernommen, und ohne Grund METHODE gefahren: x.B"
freigabelauf "Freigabelauf breiter Fehler" 0 boese \
	"PROBE_GRUND=METHODE AUFBAU RESSOURCE SCHEMA EINRICHTUNG BIBLIOTHEK DIENST JVM UMGEBUNG"
freigabelauf "Freigabelauf Folge" 1 boese PROBE_FOLGE=1
freigabelauf "Freigabelauf ohne Vorgaengerin" 0 boese PROBE_FOLGE=1 PROBE_ALLEIN=1
[ "$(grep -c '^lauf freigabelauf gut junit-platform.properties' "$protokoll")" -eq 4 ] ||
	fehlt "Freigabelauf ohne Vorgaengerin" "nicht vier Laeufe mit Folge: $(tr '\n' ' ' <"$protokoll")"
# Die Folge gehoert keinem Projekt: Ihr Code zaehlt sonst als Arbeit jeder Testklasse und weicht mit der Folge ab.
! sed -n "s/^package //p; s/.*order.default=//p" "$root/tools/repo/aufzeichnung-freigabe.sh" | grep -q "^io.github.pt9912.openiam" ||
	fehlt "Freigabelauf Folge eigener Code" "das Paket der Folge gehoert zu den Projekten"
grep -qx "zuerst x.B" "$protokoll" || fehlt "Freigabelauf ohne Vorgaengerin" "x.B fuhr nicht zuerst"
echo x >"$j/neu.txt"
erneut
[ "$rc" -eq 2 ] || fehlt "Freigabelauf geaendert" "Exit $rc statt 2"
rm "$j/neu.txt"
if [ "${1:-}" = laufskript ]; then
	[ "$fehler" -eq 0 ] || exit 1
	echo "klassenauswahl-probe: $zaehler Laeufe des Laufskripts, jede Erwartung trifft zu"
	exit 0
fi
zaehler=0

baum a

# A1, A3, A19: erster Lauf, unveraendert, kein Start der Testumgebung, wenn nichts faehrt.
erster A1 a
grund A3-NEU EinsTest NEU "kein Eintrag"
lauf a
erwarte A1 0 "$IMMER"
grund A3-DATEI DateiTest DATEI "liste.txt"
grund A3-KIND KindTest KIND-UNVOLLSTAENDIG "weiteren JVM"
sagt A1 "uebernommen $P.EinsTest aus Lauf lauf-1, Commit 0000000000000000000000000000000000000001"
sagt C2 "BEFUND: "
[ "$(cat "$w/uebernommen/$P.EinsTest/bericht.json")" = vertrag ] || fehlt A19 "Beigabe der uebernommenen Klasse"
grep -q PASS "$w/uebernommen/$P.InnenTest/faelle.tsv" || fehlt A19 "Faelle der uebernommenen Klasse"
mv "$arbeit/a/projekt/src/java/$V/"{DateiTest,KindTest}.java "$arbeit/"
bauen a
lauf a
erwarte "A1 leer" 0 ""
[ ! -e "$w/umgebung" ] || fehlt A1 "Testumgebung gestartet, obwohl keine Klasse faehrt"
mv "$arbeit/"{DateiTest,KindTest}.java "$arbeit/a/projekt/src/java/$V/"
bauen a

# A2, A5: je Eingangsart genau die betroffenen Klassen.
aendern a Hilfe 's/return 1;/return 4;/'
lauf a
erwarte A2-METHODE 0 "$IMMER EinsTest"
grund A2-METHODE EinsTest METHODE "Hilfe.eins"
ohne A2-METHODE EinsTest NEU
aendern a Hilfe 's/return 3;/return 5;/'
lauf a
erwarte "A2 nicht ausgefuehrt" 0 "$IMMER"
aendern a Form 's/int feld;/int feld; long neu;/'
lauf a
erwarte A2-AUFBAU 0 "$IMMER AufbauTest"
grund A2-AUFBAU AufbauTest AUFBAU "Form"
echo neu >"$arbeit/a/projekt/src/ressourcen/daten.txt"
bauen a
lauf a
erwarte A2-RESSOURCE 0 "$IMMER RessourceTest"
grund A2-RESSOURCE RessourceTest RESSOURCE "daten.txt"
# Eine Variable, die eine Klasse der JVM las, zaehlt fuer jede dieser JVM; eine nicht gelesene fuer keine.
erster A2-UMGEBUNG a
UMGEBUNG=(PROBE_FREI=1)
lauf a
erwarte "A2-UMGEBUNG frei" 0 "$IMMER"
UMGEBUNG=(PROBE_GELESEN=1 PROBE_FREI=1)
lauf a
erwarte A2-UMGEBUNG 0 "$ALLE"
grund A2-UMGEBUNG UmgebungTest UMGEBUNG "PROBE_GELESEN"
UMGEBUNG=(PROBE_GELESEN=1 OPENIAM_X=1)
lauf a
erwarte "A2-UMGEBUNG Muster" 0 "$ALLE"
grund "A2-UMGEBUNG Muster" EinsTest UMGEBUNG "OPENIAM_X"
ARGUMENTE=(-Dprobe.neu=1)
lauf a
erwarte A2-JVM 0 "$ALLE"
grund A2-JVM EinsTest JVM "probe.neu neu"
sagt A5 "Argumente und Eigenschaften gelten für die ganze JVM."
JDK=anderes
lauf a
erwarte "A2-JVM JDK" 0 "$ALLE"
grund "A2-JVM JDK" EinsTest JVM "JDK geändert"
zuruecksetzen

# Datei ausserhalb des Arbeitsbaums: ihr Inhalt zaehlt fuer die Testklasse, die sie las. Nennt ihr Pfad einen Wert, der
# je Lauf wechselt, ist er vor dem Lauf nicht bekannt.
mkdir "$arbeit/temp"
ARGUMENTE=("-Djava.io.tmpdir=$arbeit/temp")
echo eins >"$arbeit/extern.txt"
lesen='java.nio.file.Files.readString(java.nio.file.Path.of(System.getProperty('
aendern a ZweiTest "s|Schalter.pruefen|${lesen}\"probe.baum\")).resolveSibling(\"extern.txt\")); Schalter.pruefen|"
erster Aussen a
lauf a
erwarte "Aussen gleich" 0 "$IMMER"
echo zwei >"$arbeit/extern.txt"
lauf a
erwarte Aussen 0 "$IMMER ZweiTest"
grund Aussen ZweiTest RESSOURCE "extern.txt"
cp "$probe/quelle/java/$V/ZweiTest.java" "$arbeit/a/projekt/src/java/$V/"
aendern a ZweiTest "s|Schalter.pruefen|${lesen}\"probe.schalter\"), \"lesen\")); Schalter.pruefen|"
neu
echo eins >"$arbeit/schalter/lesen"
lauf a
lauf a
erwarte "Aussen Ort" 0 "$IMMER ZweiTest"
grund "Aussen Ort" ZweiTest UNGUELTIG "Ort erst im Lauf bekannt"
cp "$probe/quelle/java/$V/ZweiTest.java" "$arbeit/a/projekt/src/java/$V/"
# Schreibt die Testklasse nach dem Lesen, liegt nach dem Lauf ein anderer Inhalt da, als ihr PASS belegt.
pfad='java.nio.file.Path.of(System.getProperty("probe.baum")).resolveSibling('
aendern a ZweiTest "s|Schalter.pruefen|java.nio.file.Files.readString(${pfad}\"extern.txt\")); \
java.nio.file.Files.writeString(${pfad}\"extern.txt\"), \"drei\", java.nio.file.StandardOpenOption.APPEND); Schalter.pruefen|"
erster "Aussen anders" a
lauf a
erwarte "Aussen anders" 0 "$IMMER ZweiTest"
grund "Aussen anders" ZweiTest UNGUELTIG "extern.txt: gelesener Inhalt nicht mehr da"
cp "$probe/quelle/java/$V/ZweiTest.java" "$arbeit/a/projekt/src/java/$V/"
# Fragen nach einem Pfad: ob es ihn gibt, wie gross er ist, wohin er fuehrt. Es zaehlt allein die Antwort.
ort='java.nio.file.Path.of(System.getProperty("probe.baum")).resolveSibling("frage")'
frage() {
	cp "$probe/quelle/java/$V/ZweiTest.java" "$arbeit/a/projekt/src/java/$V/"
	aendern a ZweiTest "s|Schalter.pruefen|java.nio.file.Files.$2; Schalter.pruefen|"
	rm -rf "$arbeit/frage"
	eval "$3"
	erster "Frage $1" a
	lauf a
	erwarte "Frage $1 gleich" 0 "$IMMER"
	eval "$4"
	lauf a
	erwarte "Frage $1 andere Antwort" 0 "$IMMER ZweiTest"
	grund "Frage $1" ZweiTest RESSOURCE "/frage"
	eval "$5"
	lauf a
	erwarte "Frage $1 dieselbe Antwort" 0 "$IMMER"
}
echo 12 >"$arbeit/ziel1"
echo 34 >"$arbeit/ziel2"
frage Abfrage "exists($ort)" : 'echo 12 >"$arbeit/frage"' 'echo 345 >"$arbeit/frage"'
frage Größe "size($ort)" 'echo 12 >"$arbeit/frage"' 'echo 123 >"$arbeit/frage"' 'echo 456 >"$arbeit/frage"'
frage Ort "exists($ort.toRealPath())" 'ln -s ziel1 "$arbeit/frage"' 'ln -sfn ziel2 "$arbeit/frage"' 'echo 56 >"$arbeit/ziel2"'
rm -rf "$arbeit/frage"
# Was die Aufzeichnung nennt und der Vergleich nicht kennt, faehrt die Testklasse.
cp "$probe/quelle/java/$V/ZweiTest.java" "$arbeit/a/projekt/src/java/$V/"
aendern a ZweiTest "s|Schalter.pruefen|java.nio.file.Files.exists($ort); Schalter.pruefen|"
fremd() {
	NACH_JVM="find \"\$w/aufzeichnung-\$runde\" -name '*.tsv' -exec sed -i '$3' {} +"
	erster "Fremd $1" a
	NACH_JVM=''
	lauf a
	erwarte "Fremd $1" 0 "$2"
	grund "Fremd $1" ZweiTest UNGUELTIG "$4"
}
fremd Art "$IMMER ZweiTest" 's/^o\tAbfrage \(.*frage\t\)/o\tNeuart \1/' "Art der Aufzeichnung Neuart"
fremd JVM "$ALLE" 's/^JVM\tSystemeigenschaft java.vendor\t/JVM\tSystemeigenschaft java.neu\t/' "java.neu: aufgezeichnet, aber ohne Vergleich"
fremd Argument "$ALLE" 's/^JVM\tArgument -Xshare:off\t/JVM\tArgument -Xneu\t/' "Argument -Xneu: aufgezeichnet"
fremd Variable "$ALLE" 's/^\(VARIABLE\tPATH\t.*\)\tfrei$/\1\tneu/' "Variable PATH: neu"
fremd Angabe "$ALLE" 's/^metadaten\t.*/&\nneues\tx/' "neues: aufgezeichnet"
cp "$probe/quelle/java/$V/ZweiTest.java" "$arbeit/a/projekt/src/java/$V/"
bauen a
# Rechner: Betriebssystem, Architektur und Zeitzone zaehlen fuer jede Testklasse, die Zone mit Regeln und Namen.
mkdir -p "$arbeit/zonen" "$arbeit/etc"
echo regeln1 | tee "$arbeit/zonen/Berlin" >"$arbeit/zonen/Wien"
echo regeln2 >"$arbeit/zonen/Tokio"
ln -s ../zonen/Berlin "$arbeit/etc/localtime"
echo Berlin >"$arbeit/etc/timezone"
UMGEBUNG=("PROBE_ETC=$arbeit/etc")
erster Rechner a
lauf a
erwarte "Rechner gleich" 0 "$IMMER"
rechner() {
	eval "$3"
	lauf a
	erwarte "Rechner $1" 0 "$ALLE"
	grund "Rechner $1" EinsTest JVM "$2"
}
rechner Regeln "Zeitzone des Rechners" 'echo regeln3 >"$arbeit/zonen/Berlin"'
rechner Tokio "Zeitzone des Rechners" 'ln -sfn ../zonen/Tokio "$arbeit/etc/localtime"'
echo regeln2 >"$arbeit/zonen/Wien"
rechner Name "Zeitzone des Rechners" 'ln -sfn ../zonen/Wien "$arbeit/etc/localtime"'
rechner timezone "Zeitzone des Rechners" 'echo Wien >"$arbeit/etc/timezone"'
rechner Betriebssystem "Systemeigenschaft os.name" 'UMGEBUNG+=(PROBE_OS_NAME=Anders)'
rechner Architektur "Systemeigenschaft os.arch" 'UMGEBUNG+=(PROBE_OS_ARCH=anders)'
ARGUMENTE=("-Djava.io.tmpdir=$arbeit/temp") UMGEBUNG=()

# Verzeichnis: Es zaehlen die Namen darin.
mkdir "$arbeit/ordner"
echo eins >"$arbeit/ordner/a"
echo eins >"$arbeit/ordner/b"
aendern a ZweiTest "s|Schalter.pruefen|try (var n = java.nio.file.Files.list(${pfad}\"ordner\"))) { n.count(); } Schalter.pruefen|"
erster "Aussen Verzeichnis" a
echo zwei >"$arbeit/ordner/a"
lauf a
erwarte "Aussen Verzeichnis gleich" 0 "$IMMER"
echo eins >"$arbeit/ordner/c"
lauf a
erwarte "Aussen Verzeichnis" 0 "$IMMER ZweiTest"
grund "Aussen Verzeichnis" ZweiTest RESSOURCE "ordner"
cp "$probe/quelle/java/$V/ZweiTest.java" "$arbeit/a/projekt/src/java/$V/"
# Archiv eines eigenen Klassenladers: Der Inhalt zaehlt fuer jede Testklasse, die Zeit eines Eintrags nicht.
packen() {
	echo "$1" >"$arbeit/wert.txt"
	touch -d "$2" "$arbeit/wert.txt"
	"$java_home/bin/jar" --create --no-manifest --file "$arbeit/selbst.jar" -C "$arbeit" wert.txt
}
packen eins 2020-01-01
aendern a ZweiTest "s|Schalter.pruefen|try (var l = new java.net.URLClassLoader(new java.net.URL[] {${pfad}\"selbst.jar\").toUri().toURL()}, null)) { l.getResource(\"wert.txt\"); } Schalter.pruefen|"
erster "Aussen Archiv" a
packen eins 2021-01-01
lauf a
erwarte "Aussen Archiv gleich" 0 "$IMMER"
packen zwei 2021-01-01
lauf a
erwarte "Aussen Archiv" 0 "$ALLE"
grund "Aussen Archiv" EinsTest RESSOURCE "selbst.jar"
cp "$probe/quelle/java/$V/ZweiTest.java" "$arbeit/a/projekt/src/java/$V/"
# Klassenpfad einer weiteren JVM: wie ein Archiv ohne die Klassen der Projekte, fuer die startende Testklasse. Beide
# Testklassen warten auf ihre JVM, deshalb ist auch der Eingang von KindTest bestimmbar.
aendern a KindTest "s/start()/start().waitFor()/"
aendern a ZweiTest "s|Schalter.pruefen|new ProcessBuilder(System.getProperty(\"java.home\") + \"/bin/java\", \"-Djava.io.tmpdir=$arbeit/temp\", \"-cp\", \
System.getProperty(\"java.class.path\") + \":\" + ${pfad}\"selbst.jar\"), \"$P.Kind\").start().waitFor(); Schalter.pruefen|"
erster "Aussen Klassenpfad" a
packen zwei 2022-01-01
lauf a
erwarte "Aussen Klassenpfad gleich" 0 DateiTest
mkdir -p "$arbeit/$V"
echo x >"$arbeit/$V/Nur.class"
"$java_home/bin/jar" --update --no-manifest --file "$arbeit/selbst.jar" -C "$arbeit" "$V/Nur.class"
lauf a
erwarte "Aussen Klassenpfad Projekt" 0 DateiTest
packen drei 2022-01-01
lauf a
erwarte "Aussen Klassenpfad" 0 "DateiTest ZweiTest"
grund "Aussen Klassenpfad" ZweiTest RESSOURCE "Klassenpfad"
cp "$probe/quelle/java/$V/KindTest.java" "$arbeit/a/projekt/src/java/$V/"
cp "$probe/quelle/java/$V/ZweiTest.java" "$arbeit/a/projekt/src/java/$V/"
bauen a
zuruecksetzen

# Einmalige Arbeit legt eine Datei an, EinsTest aendert sie, ohne dass die Sonde das Schreiben sieht: durch den Strom, den
# einmalige Arbeit oeffnete, oder durch ein Programm, das sie an Ort und Stelle ueberschreibt. ZweiTest liest sie und
# faehrt nach einer Aenderung an EinsTest mit Grund; ohne die Aenderung durch EinsTest zaehlt die Datei nicht.
ARGUMENTE=("-Djava.io.tmpdir=$arbeit/temp")
q="$arbeit/a/projekt/src/java/$V"
cat >"$q/Strom.java" <<'JAVA'
package io.github.pt9912.openiam.probe;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

final class Strom {
    static final Path DATEI = Path.of(System.getProperty("probe.schalter"), "strom.txt");
    private static OutputStream strom;

    private Strom() {
    }

    static synchronized OutputStream strom() throws Exception {
        if (strom == null) {
            strom = Files.newOutputStream(DATEI);
        }
        return strom;
    }

    static synchronized void anlegen() throws Exception {
        if (strom == null) {
            strom = Files.newOutputStream(DATEI);
            strom.write("eins".getBytes());
        }
    }

    static void programm(String wert) throws Exception {
        new ProcessBuilder("/bin/sh", "-c", "printf %s \"$0\" >\"$1\"", wert, DATEI.toString()).start().waitFor();
    }

    static synchronized void zugleich(Thread programm, java.util.concurrent.CountDownLatch los) throws Exception {
        Files.writeString(DATEI, "drei");
        los.countDown();
        programm.join();
    }

    static synchronized void kind() throws Exception {
        new ProcessBuilder(System.getProperty("java.home") + "/bin/java", "-Djava.io.tmpdir=" + System.getProperty("java.io.tmpdir"),
            "-cp", System.getProperty("java.class.path"), "io.github.pt9912.openiam.probe.Kindstrom", DATEI.toString())
            .start().waitFor();
    }
}

final class Kindstrom {
    private Kindstrom() {
    }

    public static void main(String[] argumente) throws Exception {
        Files.writeString(Path.of(argumente[0]), "drei");
    }
}
JAVA
printf '%s\t%s\teinmalig\tprojekt\tProbe\n' "$P.Strom" strom "$P.Strom" anlegen "$P.Strom" zugleich "$P.Strom" kind >"$arbeit/a/tools/repo/aufzeichnung/einmalig.tsv"
sed -i 's|Schalter.pruefen|if (!java.nio.file.Files.readString(Strom.DATEI).equals("eins")) { throw new AssertionError("strom"); } Schalter.pruefen|' "$q/ZweiTest.java"
aendern a EinsTest 's|Schalter.pruefen|Strom.strom().write("eins".getBytes()); Schalter.pruefen|'
ungesehen() {
	rm -f "$arbeit/schalter/strom.txt"
	neu
	lauf a
	erwarte "Ungesehen $1 erster Lauf" 0 "$ALLE"
	aendern a EinsTest "$2"
	lauf a
	erwarte "Ungesehen $1" 1 "$IMMER EinsTest ZweiTest"
	grund "Ungesehen $1" ZweiTest UNGUELTIG "strom.txt"
}
ungesehen Strom 's|"eins".getBytes|"zwei".getBytes|'
# Ein zugleich angelegter Verweis auf die Datei erklaert ihren neuen Inhalt nicht.
cp "$probe/quelle/java/$V/EinsTest.java" "$q/"
aendern a EinsTest 's|Schalter.pruefen|Strom.strom().write("eins".getBytes()); java.nio.file.Path v = Strom.DATEI.resolveSibling("verweis"); java.nio.file.Files.deleteIfExists(v); java.nio.file.Files.createSymbolicLink(v, Strom.DATEI); Schalter.pruefen|'
ungesehen "Strom mit Verweis" 's|"eins".getBytes|"zwei".getBytes|'
rm "$arbeit/schalter/verweis"
# Die einmalige Arbeit laeuft in EinsTest unmittelbar vor dem Programm oder zugleich mit ihm, in einer weiteren JVM oder
# schon in der Testklasse davor.
cp "$probe/quelle/java/$V/EinsTest.java" "$q/"
aendern a EinsTest 's|Schalter.pruefen|Strom.anlegen(); Strom.programm("eins"); Schalter.pruefen|'
ungesehen Programm 's|programm("eins")|programm("zwei")|'
cp "$probe/quelle/java/$V/EinsTest.java" "$q/"
aendern a EinsTest 's|Schalter.pruefen|var los = new java.util.concurrent.CountDownLatch(1); Thread t = new Thread(() -> { try { los.await(); Strom.programm("eins"); } catch (Exception e) { throw new IllegalStateException(e); } }); t.start(); Strom.zugleich(t, los); Schalter.pruefen|'
ungesehen "Programm zugleich" 's|programm("eins")|programm("zwei")|'
cp "$probe/quelle/java/$V/EinsTest.java" "$q/"
aendern a EinsTest 's|Schalter.pruefen|Strom.programm("eins"); Schalter.pruefen|'
# Die weitere JVM schreibt vor der ersten Testklasse; sonst zaehlt sie auch zu der laufenden.
cat >"$q/Zuhoerer.java" <<'JAVA'
package io.github.pt9912.openiam.probe;

import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestPlan;

public final class Zuhoerer implements TestExecutionListener {
    @Override
    public void testPlanExecutionStarted(TestPlan plan) {
        try {
            Strom.kind();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
JAVA
dienste="$arbeit/a/projekt/src/ressourcen/META-INF/services/org.junit.platform.launcher.TestExecutionListener"
echo "$P.Zuhoerer" >"$dienste"
bauen a
ungesehen Kind 's|programm("eins")|programm("zwei")|'
rm "$q/Zuhoerer.java" "$dienste"
cp "$probe/quelle/java/$V/EinsTest.java" "$q/"
aendern a EinsTest 's|Schalter.pruefen|Strom.programm("eins"); Schalter.pruefen|'
aendern a AufbauTest 's|void fall() *\(throws Exception *\)\?{|void fall() throws Exception { Strom.anlegen();|'
ungesehen "Programm spaeter" 's|programm("eins")|programm("zwei")|'
cp "$probe/quelle/java/$V/EinsTest.java" "$q/"
bauen a
rm -f "$arbeit/schalter/strom.txt"
neu
lauf a
lauf a
erwarte "Ungesehen ohne Aenderung" 0 "$IMMER"
# Die lesende Testklasse ueberschreibt die Datei danach selbst; was sie davor las, kam durch den Strom.
cp "$probe/quelle/java/$V/AufbauTest.java" "$q/"
aendern a EinsTest 's|Schalter.pruefen|Strom.strom().write("eins".getBytes()); Schalter.pruefen|'
aendern a ZweiTest 's|Schalter.pruefen|java.nio.file.Files.writeString(Strom.DATEI, "vier"); Schalter.pruefen|'
ungesehen "Strom ueberschrieben" 's|"eins".getBytes|"zwei".getBytes|'
rm -f "$q/Strom.java" "$arbeit/schalter/strom.txt"
cp "$probe/quelle/java/$V/"{EinsTest,ZweiTest}.java "$q/"
: >"$arbeit/a/tools/repo/aufzeichnung/einmalig.tsv"
bauen a
neu
zuruecksetzen

# Ein neuer Klassenname in einem Archiv zaehlt fuer jede Testklasse, der Inhalt einer Klasse, die keine lud, fuer keine.
# archivieren <version> <Klasse=Rueckgabe>...
archivieren() {
	local ort="$arbeit/fremd-$1" angabe
	mkdir -p "$ort/quelle" "$ort/klassen"
	for angabe in "${@:2}"; do
		echo "package fremd; public class ${angabe%%=*} { public int w() { return ${angabe#*=}; } }" \
			>"$ort/quelle/${angabe%%=*}.java"
	done
	"$java_home/bin/javac" -d "$ort/klassen" "$ort/quelle/"*.java || die "javac scheitert am Archiv"
	ARCHIV="$arbeit/probefremd-$1.jar"
	"$java_home/bin/jar" cf "$ARCHIV" -C "$ort/klassen" .
}
archivieren 1 A=1
erster Archivnamen a
archivieren 2 A=2
lauf a
erwarte "Archivnamen Inhalt" 0 "$IMMER"
archivieren 3 A=2 B=1
lauf a
erwarte Archivnamen 0 "$ALLE"
grund Archivnamen EinsTest BIBLIOTHEK "probefremd: Klassennamen"
zuruecksetzen
erster Fremdklasse a
mkdir "$arbeit/a/projekt/src/java/fremd"
echo 'package fremd; class Neu { }' >"$arbeit/a/projekt/src/java/fremd/Neu.java"
bauen a
lauf a
erwarte Fremdklasse 0 "$ALLE"
grund Fremdklasse EinsTest RESSOURCE "fremd/Neu.class neu"
rm -r "$arbeit/a/projekt/src/java/fremd"
bauen a

# Laufverzeichnis: Das Skript legt es vor der Auswahl an und nennt seinen Ort; je Lauf ein anderer Ordner und Anschluss.
cp "$arbeit/a/tools/repo/aufzeichnung/wechselnd.tsv" "$arbeit/wechselnd-alt"
printf '%s\n' $'probe.lauf\tverzeichnis\t/.*/lv-[0-9]+\t<lauf>\tProbe' \
	$'*\tteil\t(?<=<lauf>)/g[12](?=/|$)\t<gruppe>\tProbe' $'*\tteil\t(?<=<lauf>/tmp/)junit-[0-9]+\t<junit>\tProbe' \
	$'Datei <lauf><gruppe>/url\tteil\t(?<=//probehost:)[0-9]+(?=/)\t<port>\tProbe' \
	>>"$arbeit/a/tools/repo/aufzeichnung/wechselnd.tsv"
# laufort <nummer> <datenbank> [<datenbank der zweiten Gruppe>]
laufort() {
	local ort="$arbeit/lv-$1"
	ARGUMENTE=("-Djava.io.tmpdir=$arbeit/temp" "-Dprobe.lauf=$ort")
	mkdir -p "$ort/g1" "$ort/tmp"
	echo "x://probehost:$1/$2" >"$ort/g1/url"
	VOR_AUSWAHL="printf '<lauf>\t$ort\n<gruppe>\t/g1\n' >\"\$w/orte\""
	[ -n "${3:-}" ] || return 0
	mkdir -p "$ort/g2"
	echo "x://probehost:9/$3" >"$ort/g2/url"
	VOR_AUSWAHL="$VOR_AUSWAHL; printf '<gruppe>\t/g2\n' >>\"\$w/orte\""
}
aendern a ZweiTest "s|Schalter.pruefen|${lesen}\"probe.lauf\"), \"g1/url\")); Schalter.pruefen|"
laufort 1 a
erster Laufort a
laufort 2 a
lauf a
erwarte "Laufort gleich" 0 "$IMMER"
laufort 3 a a
lauf a
erwarte "Laufort zwei Gruppen" 0 "$IMMER"
laufort 4 b
lauf a
erwarte "Laufort Inhalt" 0 "$IMMER ZweiTest"
grund "Laufort Inhalt" ZweiTest RESSOURCE "<lauf><gruppe>/url"
laufort 5 b c
lauf a
erwarte "Laufort verschieden" 0 "$IMMER ZweiTest"
lauf a
erwarte "Laufort bleibt verschieden" 0 "$IMMER ZweiTest"
grund "Laufort bleibt verschieden" ZweiTest UNGUELTIG "Inhalt je Gruppe verschieden"
VOR_AUSWAHL="printf 'lauf\n' >\"\$w/orte\""
lauf a
abbruch "Laufort Form"
cp "$probe/quelle/java/$V/ZweiTest.java" "$arbeit/a/projekt/src/java/$V/"
# Erzeugte Dateien: Ein Programm schreibt sie im Test an einen Ort, den vorher niemand kennt. Die Liste nennt Image,
# Aufruf und Quelle; nennt die Aufzeichnung eines davon nicht, faehrt die Testklasse weiter.
aendern a ZweiTest 's|@Test||; s|^    void fall|    void erzeugen() throws Exception { java.nio.file.Path d = java.nio.file.Files.createTempDirectory( \
java.nio.file.Path.of(System.getProperty("probe.lauf"), "tmp"), "junit-").resolve("schema.sql"); new ProcessBuilder("/bin/sh", "-c", "echo x >\\"$0\\"", d.toString()).start().waitFor(); \
java.nio.file.Files.readString(d); }\n    @Test\n    void fall|; s|Schalter.pruefen|erzeugen(); Schalter.pruefen|'
mkdir -p "$arbeit/a/projekt/src/integration"
COMPOSE="$arbeit/a/projekt/src/integration/compose.yaml"
digest="sha256:$(printf '%064d' 1)"
compose() { printf '%s\n' 'services:' '  generator:' "    image: $1" >"$COMPOSE"; }
# erzeugt <image> <aufruf> <quelle>: die eine Zeile der Liste
erzeugt() {
	printf '<lauf>/tmp/<junit>/schema.sql\tprojekt/src/integration/compose.yaml %s\t%s\t%s\tProbe\n' "$@" \
		>"$arbeit/a/tools/repo/aufzeichnung/erzeugt.tsv"
}
compose "gen:1@$digest"
laufort 6 a
erster Erzeugt a
lauf a
erwarte "Erzeugt ohne Liste" 0 "$IMMER ZweiTest"
grund "Erzeugt ohne Liste" ZweiTest UNGUELTIG "<lauf>/tmp/<junit>/schema.sql: Ort erst im Lauf bekannt"
sed -i 's/^erzeugt.*/erzeugt\terzeugt.tsv/' "$arbeit/a/tools/repo/aufzeichnung/probe.regelsatz"
erzeugt generator "$P.ZweiTest.erzeugen" "$P.Hilfe.zwei"
lauf a
laufort 7 a
lauf a
erwarte "Erzeugt gelistet" 0 "$IMMER"
for fall in "fehlt $P.ZweiTest.erzeugen $P.Hilfe.zwei:Image projekt/src/integration/compose.yaml fehlt" \
	"generator $P.ZweiTest.anders $P.Hilfe.zwei:$P.ZweiTest.anders" "generator $P.ZweiTest.erzeugen $P.Hilfe.eins:$P.Hilfe.eins"; do
	read -r -a teile <<<"${fall%%:*}"
	erzeugt "${teile[@]}"
	neu
	lauf a
	lauf a
	erwarte "Erzeugt ohne ${fall#*:}" 0 "$IMMER ZweiTest"
	grund "Erzeugt ohne ${fall#*:}" ZweiTest UNGUELTIG "erzeugt ohne aufgezeichneten Eingang ${fall#*:}"
done
erzeugt generator "$P.ZweiTest.erzeugen" "$P.Hilfe.zwei"
# EinsTest laesst die Datei erzeugen, ZweiTest liest sie: Aufruf und Quelle stehen allein im Eingang von EinsTest.
cp "$arbeit/a/projekt/src/java/$V/ZweiTest.java" "$arbeit/erzeugen"
cp "$probe/quelle/java/$V/ZweiTest.java" "$arbeit/a/projekt/src/java/$V/"
sed -i 's|@Test||; s|^    void fall|    void erzeugen() throws Exception { java.nio.file.Path d = java.nio.file.Files.createDirectories( \
java.nio.file.Path.of(System.getProperty("probe.lauf"), "tmp/junit-1")).resolve("schema.sql"); new ProcessBuilder("/bin/sh", "-c", "echo x >\\"$0\\"", d.toString()).start().waitFor(); }\n    @Test\n    void fall|; s|Schalter.pruefen|erzeugen(); Schalter.pruefen|' \
	"$arbeit/a/projekt/src/java/$V/EinsTest.java"
aendern a ZweiTest "s|Schalter.pruefen|${lesen}\"probe.lauf\"), \"tmp/junit-1/schema.sql\")); Schalter.pruefen|"
erzeugt generator "$P.EinsTest.erzeugen" "$P.Hilfe.eins"
erster "Erzeugt von anderer" a
lauf a
erwarte "Erzeugt von anderer" 0 "$IMMER ZweiTest"
grund "Erzeugt von anderer" ZweiTest UNGUELTIG "erzeugt ohne aufgezeichneten Eingang $P.EinsTest.erzeugen"
cp "$probe/quelle/java/$V/EinsTest.java" "$arbeit/a/projekt/src/java/$V/"
cp "$arbeit/erzeugen" "$arbeit/a/projekt/src/java/$V/ZweiTest.java"
erzeugt generator "$P.ZweiTest.erzeugen" "$P.Hilfe.zwei"
bauen a
compose gen:1
erster "Erzeugt ohne Digest" a
lauf a
grund "Erzeugt ohne Digest" ZweiTest UNGUELTIG "erzeugt ohne aufgezeichneten Eingang Image"
compose "gen:1@$digest"
erster "Erzeugt Image" a
compose "gen:1@sha256:$(printf '%064d' 2)"
lauf a
erwarte "Erzeugt Image" 0 "$ALLE"
grund "Erzeugt Image" ZweiTest DIENST "generator Image"
sed -i 's/^erzeugt.*/erzeugt\tkeine/' "$arbeit/a/tools/repo/aufzeichnung/probe.regelsatz"
cp "$probe/quelle/java/$V/ZweiTest.java" "$arbeit/a/projekt/src/java/$V/"
cp "$arbeit/wechselnd-alt" "$arbeit/a/tools/repo/aufzeichnung/wechselnd.tsv"
bauen a
zuruecksetzen

# Mehrere Compose-Dateien und das Skript, das die Dienste startet: Eine Aenderung an jeder faehrt jede Testklasse.
mkdir -p "$arbeit/a/projekt/src/integration"
umgebung="$arbeit/a/projekt/src/integration"
printf '%s\n' 'services:' '  datenbank:' '    image: db:1' >"$umgebung/compose.yaml"
printf '%s\n' 'services:' '  anmeldung:' '    image: idp:1' '    volumes: ["./realm.json:/r"]' >"$umgebung/zweite.yaml"
echo '{}' >"$umgebung/realm.json"
echo 'docker compose up' >"$umgebung/start.sh"
COMPOSE="$umgebung/compose.yaml:$umgebung/zweite.yaml:$umgebung/start.sh"
erster "Dienste mehrere" a
lauf a
erwarte "Dienste gleich" 0 "$IMMER"
for datei in zweite.yaml realm.json start.sh; do
	case "$datei" in zweite.yaml) sed -i 's/idp:1/idp:2/' "$umgebung/$datei" ;; *) echo neu >>"$umgebung/$datei" ;; esac
	lauf a
	erwarte "Dienste $datei" 0 "$ALLE"
	grund "Dienste $datei" EinsTest DIENST "$([ "$datei" = zweite.yaml ] && echo "anmeldung Image" || echo "(Datei) Inhalt")"
done
COMPOSE_LAUF="$COMPOSE" COMPOSE="$umgebung/compose.yaml:$umgebung/start.sh"
neu
lauf a
abbruch "Dienste fehlt"
sagt "Dienste fehlt" "projekt/src/integration/realm.json, projekt/src/integration/zweite.yaml"
rm -r "$umgebung"
zuruecksetzen

# Angaben der Compose-Datei und die Variablen, die sie nennt.
mkdir -p "$arbeit/a/projekt/src/integration"
COMPOSE="$arbeit/a/projekt/src/integration/compose.yaml"
printf '%s\n' 'services:' '  datenbank:' '    image: db:1' '    command: ["-p", "${PROBE_ANSCHLUSS:-1}"]' >"$COMPOSE"
UMGEBUNG=(PROBE_ANSCHLUSS=1)
erster A2-DIENST a
lauf a
erwarte "A2-DIENST gleich" 0 "$IMMER"
UMGEBUNG=(PROBE_ANSCHLUSS=2)
lauf a
erwarte "A2-DIENST Variable" 0 "$ALLE"
grund "A2-DIENST Variable" EinsTest UMGEBUNG "PROBE_ANSCHLUSS"
sed -i 's/db:1/db:2/' "$COMPOSE"
lauf a
erwarte A2-DIENST 0 "$ALLE"
grund A2-DIENST EinsTest DIENST "datenbank Image"
rm -r "$arbeit/a/projekt/src/integration"
zuruecksetzen

# Ein Schema zaehlt fuer jede Testklasse; die Ursache nennt die Tabelle.
echo 'CREATE TABLE konto (id int);' >"$arbeit/a/projekt/src/ressourcen/schema.sql"
bauen a
erster A2-SCHEMA a
echo 'CREATE TABLE konto (id bigint);' >"$arbeit/a/projekt/src/ressourcen/schema.sql"
bauen a
lauf a
erwarte A2-SCHEMA 0 "$ALLE"
grund A2-SCHEMA EinsTest SCHEMA "Tabelle konto"
rm "$arbeit/a/projekt/src/ressourcen/schema.sql"
bauen a

# Diensteintrag nach dem Regelsatz: fuer jede Klasse, oder allein fuer die, die ihn liest. Liest ihn eine
# Initialisierung, zaehlt er auch mit `benutzt` fuer jede.
satz="$arbeit/a/tools/repo/aufzeichnung/probe.regelsatz"
dienst="$arbeit/a/projekt/src/ressourcen/META-INF/services/$P.Dienst"
erster Diensteintrag a
echo "$P.Dienst\$Zweiter" >"$dienst"
bauen a
lauf a
erwarte "Diensteintrag alle" 0 "$ALLE"
grund "Diensteintrag alle" EinsTest RESSOURCE "META-INF/services"
sed -i 's/^diensteintraege.*/diensteintraege\tbenutzt/' "$satz"
lauf a
erwarte "Diensteintrag Regel" 0 "$ALLE"
grund "Diensteintrag Regel" EinsTest UNGUELTIG "Geltung der Diensteinträge"
echo "$P.Dienst\$Erster" >"$dienst"
bauen a
lauf a
erwarte "Diensteintrag benutzt" 0 "$IMMER DienstTest"
grund "Diensteintrag benutzt" DienstTest RESSOURCE "META-INF/services"
mv "$arbeit/a/projekt/src/java/$V/DienstTest.java" "$arbeit/"
cat >"$arbeit/a/projekt/src/java/$V/DienstTest.java" <<'JAVA'
package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class DienstTest {
    static final String NAME = java.util.ServiceLoader.load(Dienst.class).iterator().next().name();

    @Test
    void fall() {
        NAME.length();
    }
}
JAVA
bauen a
erster "Diensteintrag Initialisierung" a
echo "$P.Dienst\$Zweiter" >"$dienst"
bauen a
lauf a
erwarte "Diensteintrag Initialisierung" 0 "$ALLE"
mv "$arbeit/DienstTest.java" "$arbeit/a/projekt/src/java/$V/"
echo "$P.Dienst\$Erster" >"$dienst"
bauen a
sed -i 's/^diensteintraege.*/diensteintraege\talle/' "$satz"

# Abschnitt initialisierung: Die Arbeit einer Methode zaehlt fuer jede Testklasse, die ihre Klasse benutzt, und fuer keine
# andere; unter einmalig zaehlt sie fuer jede.
q="$arbeit/a/projekt/src/java/$V"
cat >"$q/Merker.java" <<'JAVA'
package io.github.pt9912.openiam.probe;

final class Merker {
    private static Integer wert;

    private Merker() {
    }

    static int wert() {
        if (wert == null) {
            wert = fuellen();
        }
        return wert;
    }

    private static int fuellen() {
        return 1;
    }
}
JAVA
for name in EinsTest ZweiTest; do sed -i 's/Schalter.pruefen(/Merker.wert(); Schalter.pruefen(/' "$q/$name.java"; done
bauen a
for abschnitt in "initialisierung:$IMMER EinsTest ZweiTest" "einmalig:$ALLE"; do
	printf '%s\n' "$P.Merker"$'\tfuellen\t'"${abschnitt%%:*}"$'\tprojekt\tProbe' >"$arbeit/a/tools/repo/aufzeichnung/einmalig.tsv"
	erster "Abschnitt ${abschnitt%%:*}" a
	aendern a Merker 's/return 1/return 11/'
	lauf a
	erwarte "Abschnitt ${abschnitt%%:*}" 0 "${abschnitt#*:}"
done
: >"$arbeit/a/tools/repo/aufzeichnung/einmalig.tsv"
rm "$q/Merker.java"
cp "$probe/quelle/java/$V/"{EinsTest,ZweiTest}.java "$q/"
bauen a

# Liste wechselnder Werte.
aendern a UmgebungTest 's/PROBE_GELESEN/PROBE_ADRESSE/'
UMGEBUNG=(PROBE_ADRESSE=jdbc:x://probehost:1/a) ARGUMENTE=(-Dprobe.adresse=jdbc:x://probehost:1/a)
erster Werte a
UMGEBUNG=(PROBE_ADRESSE=jdbc:x://probehost:2/a) ARGUMENTE=(-Dprobe.adresse=jdbc:x://probehost:2/a)
lauf a
erwarte "Werte Port" 0 "$IMMER"
UMGEBUNG=(PROBE_ADRESSE=jdbc:x://probehost:2/b)
lauf a
erwarte "Werte Datenbank" 0 "$ALLE"
grund "Werte Datenbank" UmgebungTest UMGEBUNG "PROBE_ADRESSE"
nirgends Werte "jdbc:x" "$w/vorgabe" "$w/auswahl.tsv"
UMGEBUNG=(PROBE_ADRESSE=jdbc:x://probehost:2/a) ARGUMENTE=(-Dprobe.adresse=jdbc:x://probehost:2/b)
lauf a
erwarte "Werte Eigenschaft" 0 "$ALLE"
grund "Werte Eigenschaft" EinsTest JVM "Systemeigenschaft probe.adresse"
zuruecksetzen

# A7, A8: roter Lauf, dann wechselnd, bis der Eingang sich aendert.
erster A7 a
touch "$arbeit/schalter/EinsTest"
aendern a Hilfe 's/return 4;/return 6;/'
aendern a Hilfe 's/return 2;/return 7;/'
lauf a
erwarte "A8 rot" 1 "$IMMER EinsTest ZweiTest"
lauf a
erwarte "A8 danach" 1 "$IMMER EinsTest"
grund A3-NICHT-BESTANDEN EinsTest NICHT-BESTANDEN "rot in Lauf"
rm "$arbeit/schalter/EinsTest"
lauf a
erwarte "A7 PASS nach rot" 0 "$IMMER EinsTest"
sagt A7 "EinsTest: WECHSELND."
lauf a
erwarte "A7 bleibt" 0 "$IMMER EinsTest"
grund A3-WECHSELND EinsTest WECHSELND "zuletzt in Lauf"
aendern a Hilfe 's/return 6;/return 8;/'
lauf a
erwarte "A7 geaendert" 0 "$IMMER EinsTest"
lauf a
erwarte "A7 endet" 0 "$IMMER"

# A7, A9: Ein Fehlschlag loescht das PASS mit gleichem Eingang, auch wenn die Klasse als Ausnahme fuhr.
printf '%s\tDATEI\tProbe\tslice-001\n' "$P.EinsTest" >"$arbeit/a/tools/repo/aufzeichnung/ausnahmen.tsv"
touch "$arbeit/schalter/EinsTest"
find "$ABLAGE/probe/$P.EinsTest" -name "pass-*" >"$arbeit/vorher"
lauf a
erwarte "A9 Ausnahme" 1 "$IMMER EinsTest"
grund A9 EinsTest DATEI "Ausnahme: Probe (slice-001)"
[ "$(find "$ABLAGE/probe/$P.EinsTest" -name 'pass-*' | wc -l)" -eq $(($(wc -l <"$arbeit/vorher") - 1)) ] ||
	fehlt A7 "PASS mit gleichem Eingang steht noch"
: >"$arbeit/a/tools/repo/aufzeichnung/ausnahmen.tsv"
rm "$arbeit/schalter/EinsTest"
lauf a
erwarte "A7 geloescht" 0 "$IMMER EinsTest"

# Schwankende Methoden: Erreicht ein Lauf eine Methode nicht, die ein frueherer bestandener Lauf erreichte, zaehlt sie
# weiter. Der Schalter stellt Arbeit im Hintergrund dar.
aendern a EinsTest 's/Hilfe.eins() == 0/java.nio.file.Files.exists(java.nio.file.Path.of(System.getProperty("probe.schalter"), "manchmal")) \&\& Hilfe.ungenutzt() == 0 || Hilfe.eins() == 0/'
neu
touch "$arbeit/schalter/manchmal"
lauf a
rm "$arbeit/schalter/manchmal"
aendern a Hilfe 's/return 8;/return 10;/'
lauf a
erwarte "Vereinigung Lauf ohne die Methode" 0 "$IMMER EinsTest"
sagt Vereinigung "EinsTest: 1 Methoden erreichte allein ein früherer bestandener Lauf"
aendern a Hilfe 's/return 5;/return 11;/'
lauf a
erwarte Vereinigung 0 "$IMMER EinsTest"
grund Vereinigung EinsTest METHODE "Hilfe.ungenutzt"
lauf a
erwarte "Vereinigung danach" 0 "$IMMER"

# Zweige teilen sich die Ablage: Ein anderer bestandener Lauf erreichte eine Methode, die der passende Eintrag nicht
# kennt. Sie zaehlt, wenn sie sich seit dem Lauf des passenden geaendert hat; der Wert im anderen Zweig zaehlt nicht.
aendern a Hilfe 's/return 10;/return 1;/'
neu
lauf a
touch "$arbeit/schalter/manchmal"
cp -R "$arbeit/a" "$arbeit/d"
aendern d Hilfe 's/return 1;/return 20;/'
aendern d Hilfe 's/return 11;/return 21;/'
lauf d
erwarte "Zweige zweiter" 0 "$IMMER EinsTest"
rm "$arbeit/schalter/manchmal"
lauf a
erwarte "Zweige unveraendert" 0 "$IMMER"
aendern a Hilfe 's/return 11;/return 21;/'
lauf a
erwarte "Zweige dritter" 0 "$IMMER EinsTest"
grund "Zweige dritter" EinsTest METHODE "Hilfe.ungenutzt()I geändert"
lauf a
erwarte "Zweige danach" 0 "$IMMER"
find "$ABLAGE/probe.staende" -name '*.gz' -exec sh -c 'echo x >"$1"' _ {} \;
lauf a
erwarte "Zweige Stand" 0 "$ALLE"
grund "Zweige Stand" EinsTest UNGUELTIG "der übersetzte Stand von Lauf"
lauf a
erwarte "Zweige Stand danach" 0 "$IMMER"
neu
lauf a
[ "$(ls "$ABLAGE/probe.staende" | wc -l)" -eq 1 ] || fehlt "Zweige Stand" "nicht ein Stand je Lauf"
# Ein Stand, den kein Eintrag mehr nennt, faellt mit dem naechsten Lauf weg.
rm -r "$ABLAGE/probe/$P."*
aendern a Hilfe 's/return 21;/return 22;/'
lauf a
[ "$(ls "$ABLAGE/probe.staende" | wc -l)" -eq 1 ] || fehlt "Zweige Stand" "ein Stand ohne Eintrag steht noch"
aendern a Hilfe 's/return 22;/return 21;/'
cp "$probe/quelle/java/$V/EinsTest.java" "$arbeit/a/projekt/src/java/$V/"

# Teilauswahl: StartTest startet eine weitere JVM, die eine Variable liest und den Aufruf der Einrichtung absetzt. Faehrt
# StartTest nicht mit, fehlt beides in der Aufzeichnung; weder die uebernommenen noch die gefahrene Testklasse verlieren
# es, und keine gilt deshalb als geaendert.
q="$arbeit/a/projekt/src/java/$V"
cat >"$q/StartTest.java" <<'JAVA'
package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class StartTest {
    @Test
    void fall() throws Exception {
        Process kind = new ProcessBuilder(System.getProperty("java.home") + "/bin/java", "-cp",
            System.getProperty("java.class.path"), "io.github.pt9912.openiam.probe.Liest",
            System.getProperty("probe.schalter")).inheritIO().start();
        if (kind.waitFor() != 0) {
            throw new IllegalStateException("weitere JVM");
        }
    }
}
JAVA
cat >"$q/Liest.java" <<'JAVA'
package io.github.pt9912.openiam.probe;

final class Liest {
    private Liest() {
    }

    public static void main(String[] args) throws Exception {
        System.getenv("PROBE_KIND");
        einrichten(args[0]);
    }

    static void einrichten(String ort) throws Exception {
        new ProcessBuilder(ort + "/docker", "up").start().waitFor();
    }
}
JAVA
# EinsTest setzt einen eigenen Aufruf ab; so nennt jede Aufzeichnung mit ihr eine Einrichtung, ohne StartTest nicht "up".
cat >"$q/Eigen.java" <<'JAVA'
package io.github.pt9912.openiam.probe;

final class Eigen {
    private Eigen() {
    }

    static void einrichten(String ort) throws Exception {
        new ProcessBuilder(ort + "/docker", "info").start().waitFor();
    }
}
JAVA
printf '%s\teinmalig\tprojekt\tProbe\n' "$P.Liest	main" "$P.Liest	einrichten" "$P.Eigen	einrichten" \
	>"$arbeit/a/tools/repo/aufzeichnung/einmalig.tsv"
aendern a EinsTest 's|Schalter.pruefen|Eigen.einrichten(System.getProperty("probe.schalter")); Schalter.pruefen|'
neu
printf '#!/bin/sh\n' >"$arbeit/schalter/docker"
chmod +x "$arbeit/schalter/docker"
UMGEBUNG=(PROBE_KIND=a)
lauf a
erwarte "Teilauswahl erster Lauf" 0 "$ALLE StartTest"
grep -q "^EINRICHTUNG" "$w/aufzeichnung-1/gemeinsam.tsv" "$w"/aufzeichnung-1/*/gemeinsam.tsv 2>/dev/null ||
	fehlt "Teilauswahl erster Lauf" "kein Aufruf der Einrichtung aufgezeichnet"
aendern a Hilfe 's/return 1;/return 2;/'
lauf a
erwarte "Teilauswahl ohne StartTest" 0 "$IMMER EinsTest"
lauf a
erwarte "Teilauswahl unveraendert" 0 "$IMMER"
aendern a StartTest 's/"weitere JVM"/"andere JVM"/'
lauf a
erwarte "Teilauswahl mit StartTest" 0 "$IMMER StartTest"
UMGEBUNG=(PROBE_KIND=b)
lauf a
erwarte "Teilauswahl Variable" 0 "$ALLE StartTest"
grund "Teilauswahl Variable" EinsTest UMGEBUNG PROBE_KIND
zuruecksetzen
rm "$q/StartTest.java" "$q/Liest.java" "$q/Eigen.java"
cp "$probe/quelle/java/$V/EinsTest.java" "$q/"
: >"$arbeit/a/tools/repo/aufzeichnung/einmalig.tsv"
bauen a

# Freigabelauf: Vergleich zweier gleicher Laeufe und eines umgekehrten. Merker.fuellen laeuft je JVM einmal; WandertTest
# benutzt den Merker allein ohne den Schalter.
q="$arbeit/a/projekt/src/java/$V"
cat >"$q/Merker.java" <<'JAVA'
package io.github.pt9912.openiam.probe;

final class Merker {
    private static Integer wert;

    private Merker() {
    }

    static int wert() {
        if (wert == null) {
            wert = fuellen();
        }
        return wert;
    }

    private static int fuellen() {
        return 1;
    }
}
JAVA
for name in ZuletztTest WandertTest; do
	sed -e "s/class EinsTest/class $name/" -e 's/Schalter.pruefen("EinsTest");/Merker.wert();/' \
		"$probe/quelle/java/$V/EinsTest.java" >"$q/$name.java"
done
sed -i 's/Merker.wert();/if (!java.nio.file.Files.exists(java.nio.file.Path.of(System.getProperty("probe.schalter"), "ohne"))) { Merker.wert(); }/' \
	"$q/WandertTest.java"
bauen a
# aufnehmen: ein voller Lauf; $w/aufzeichnung-1 ist seine Aufzeichnung.
aufnehmen() {
	rm -rf "$ABLAGE"
	lauf a
	[ "$rc" -eq 0 ] || fehlt B4 "Lauf endet mit $rc"
	eval "$1=\"\$w/aufzeichnung-1\""
}
# reihenfolge <zelle> <exit> <aufzeichnung>...
reihenfolge() {
	local IFS=:
	rc=0 aus="$arbeit/reihenfolge.aus"
	"$java_home/bin/java" -cp "$arbeit/werkzeug:$asm" openiam.aufzeichnung.Klassenauswahl reihenfolge \
		"aufzeichnungen=${*:3}" >"$aus" 2>&1 || rc=$?
	[ "$rc" -eq "$2" ] || fehlt "$1" "Exit $rc statt $2: $(tail -n 3 "$aus" | tr '\n' ' ')"
}
neu
aufnehmen eins
aufnehmen zwei
UMGEKEHRT=1
aufnehmen rueck
UMGEKEHRT=0
touch "$arbeit/schalter/ohne"
aufnehmen schwankt
rm "$arbeit/schalter/ohne"
# allein <zelle> <exit> <Testklasse> <aufzeichnung>: dazu die Aufzeichnung eines Laufs ohne Vorgaengerin.
allein() {
	rc=0 aus="$arbeit/reihenfolge.aus"
	"$java_home/bin/java" -cp "$arbeit/werkzeug:$asm" openiam.aufzeichnung.Klassenauswahl reihenfolge \
		"aufzeichnungen=$eins:$zwei:$rueck" "allein=$P.$3=$4" >"$aus" 2>&1 || rc=$?
	[ "$rc" -eq "$2" ] || fehlt "$1" "Exit $rc statt $2: $(tail -n 3 "$aus" | tr '\n' ' ')"
}
reihenfolge "B4 wandert" 1 "$eins" "$zwei" "$rueck"
sagt "B4 wandert" "ungeklaert $P.WandertTest $P.Merker.fuellen"
sagt "B4 wandert" "ungeklaert $P.ZuletztTest $P.Merker.fuellen"
# In einem der beiden fehlt Merker.fuellen; eine wandernde Methode erklaert auch das nicht.
for ort in "$eins" "$rueck"; do
	allein "B4 wandert allein" 1 WandertTest "$ort"
	sagt "B4 wandert allein" "ungeklaert $P.WandertTest $P.Merker.fuellen"
done
reihenfolge "B4 wandert zwischen gleichen" 1 "$eins" "$schwankt" "$eins"
sagt "B4 wandert zwischen gleichen" "ungeklaert $P.WandertTest $P.Merker.fuellen"
printf '%s\n' "$P.Merker"$'\tfuellen\teinmalig\tprojekt\tProbe' >"$arbeit/a/tools/repo/aufzeichnung/einmalig.tsv"
aufnehmen eins
aufnehmen zwei
UMGEKEHRT=1
aufnehmen rueck
UMGEKEHRT=0
reihenfolge "B4 Liste" 0 "$eins" "$zwei" "$rueck"
sagt "B4 Liste" "Reihenfolge: 0 Abweichungen"
touch "$arbeit/schalter/ohne"
aufnehmen schwankt
rm "$arbeit/schalter/ohne"
reihenfolge "B4 schwankt" 0 "$eins" "$schwankt" "$rueck"
sagt "B4 schwankt" "schwankt   $P.WandertTest $P.Merker.wert"
reihenfolge "B4 allein umgekehrt" 1 "$eins" "$zwei" "$schwankt"
reihenfolge "B4 zwei Laeufe" 2 "$eins" "$zwei"
# NachTest fuehrt Hilfe.ungenutzt allein aus, wenn VorTest davor lief: VorTest hinterlaesst Daten des Laufs.
sed -e 's/class EinsTest/class VorTest/' -e 's/Schalter.pruefen("EinsTest");/new java.io.File(System.getProperty("probe.schalter"), "daten").createNewFile();/' \
	"$probe/quelle/java/$V/EinsTest.java" >"$q/VorTest.java"
sed -e 's/class EinsTest/class NachTest/' -e 's/Schalter.pruefen("EinsTest");/if (new java.io.File(System.getProperty("probe.schalter"), "daten").exists()) { Hilfe.ungenutzt(); }/' \
	"$probe/quelle/java/$V/EinsTest.java" >"$q/NachTest.java"
bauen a
UMGEKEHRT=1
aufnehmen eins
aufnehmen zwei
UMGEKEHRT=0
aufnehmen rueck
reihenfolge "B4 nach anderen ohne Lauf" 1 "$eins" "$zwei" "$rueck"
sagt "B4 nach anderen ohne Lauf" "ungeklaert $P.NachTest $P.Hilfe.ungenutzt()I"
sagt "B4 nach anderen ohne Lauf" "ohne Vorgaengerin zu fahren: $P.NachTest"
allein "B4 nach anderen" 0 NachTest "$rueck"
sagt "B4 nach anderen" "nach anderen $P.NachTest $P.Hilfe.ungenutzt()I"
allein "B4 nach anderen auch allein" 1 NachTest "$eins"
sagt "B4 nach anderen auch allein" "ungeklaert $P.NachTest $P.Hilfe.ungenutzt()I"

# Was allein der Lauf mit allen Testklassen zeigt, bleibt im Eingang, auch nach mehr Laeufen mit Auswahl, als Eintraege
# je Testklasse bleiben.
rm "$q/ZuletztTest.java" "$q/WandertTest.java"
bauen a
UMGEKEHRT=1
neu
lauf a
erwarte "Nach anderen alle" 0 "$ALLE NachTest VorTest"
# Ein Lauf mit Auswahl und gleichem Eingang ersetzt den Eintrag; er zaehlt weiter als der des Laufs mit allen.
# UmgebungTest faehrt mit, weil sie eine Variable liest, die fuer jede Testklasse zaehlt.
printf '%s\tDATEI\tProbe\tslice-001\n' "$P.NachTest" "$P.UmgebungTest" "$P.VorTest" >"$arbeit/a/tools/repo/aufzeichnung/ausnahmen.tsv"
lauf a
erwarte "Nach anderen ersetzt" 0 "$IMMER NachTest UmgebungTest VorTest"
[ "$(find "$ABLAGE/probe/$P.NachTest" -name 'pass-*.gz' | wc -l)" -eq 1 ] || fehlt "Nach anderen ersetzt" "zwei Eintraege"
: >"$arbeit/a/tools/repo/aufzeichnung/ausnahmen.tsv"
for wert in 31 32 33 34 35 36 37 38 39; do
	sed -i "s/class NachTest {/class NachTest { int f$wert = $wert;/" "$q/NachTest.java"
	bauen a
	lauf a
	erwarte "Nach anderen Lauf $wert" 0 "$IMMER NachTest"
done
sagt "Nach anderen Lauf 39" "NachTest: 1 Methoden erreichte allein ein früherer bestandener Lauf"
[ "$(find "$ABLAGE/probe/$P.NachTest" -name 'pass-*.gz' | wc -l)" -eq 9 ] ||
	fehlt "Nach anderen" "nicht acht Eintraege und der des Laufs mit allen"
vorher="$(cat "$q/Hilfe.java")"
sed -i '/ungenutzt()/,/}/s/return \([0-9]*\);/return 1\1;/' "$q/Hilfe.java"
bauen a
lauf a
erwarte "Nach anderen geaendert" 0 "$IMMER NachTest"
grund "Nach anderen geaendert" NachTest METHODE "Hilfe.ungenutzt()I"
printf '%s\n' "$vorher" >"$q/Hilfe.java"
UMGEKEHRT=0
neu
rm "$q/VorTest.java" "$q/NachTest.java"
: >"$arbeit/a/tools/repo/aufzeichnung/einmalig.tsv"
rm "$q/Merker.java"
bauen a

# VORGAENGER: VorTest hinterlaesst Daten, an denen ZuletztTest scheitert; ZweiTest laeuft danach. Die Daten leben je Lauf.
satz="$arbeit/a/tools/repo/aufzeichnung/probe.regelsatz"
sed -i 's/^vorgaenger.*/vorgaenger\tja/' "$satz"
q="$arbeit/a/projekt/src/java/$V"
sed -e 's/class EinsTest/class VorTest/' -e 's/Schalter.pruefen("EinsTest");/System.setProperty("probe.gesetzt", ",daten,");/' \
	"$q/EinsTest.java" >"$q/VorTest.java"
sed -e 's/class EinsTest/class ZuletztTest/' -e 's/"EinsTest"/"daten"/' "$q/EinsTest.java" >"$q/ZuletztTest.java"
bauen a
vorher_alle="${ALLE/ ZweiTest/} VorTest ZuletztTest"
neu
lauf a
erwarte "VORGAENGER rot" 1 "$ALLE VorTest ZuletztTest"
lauf a
erwarte VORGAENGER 1 "$vorher_alle"
grund VORGAENGER VorTest VORGAENGER "lief vor $P.ZuletztTest"
ohne VORGAENGER ZuletztTest VORGAENGER
[ "$(tail -n 1 "$w/zusammen" | tr '\t' '\n' | tail -n 2 | tr '\n' ' ')" = "$P.VorTest $P.ZuletztTest " ] ||
	fehlt VORGAENGER "zusammen: $(cat "$w/zusammen")"
aendern a ZuletztTest 's/Schalter.pruefen/System.out.println("Diagnose"); Schalter.pruefen/'
lauf a
erwarte "VORGAENGER Diagnoseausgabe" 1 "$vorher_alle"
cp -R "$arbeit/a" "$arbeit/c"
aendern c ZuletztTest 's/Diagnose/Anders/'
cp -R "$ABLAGE" "$arbeit/eintraege-c"
ABLAGE="$arbeit/eintraege-c"
lauf c
erwarte "VORGAENGER anderer Arbeitsbaum" 0 "$IMMER ZuletztTest"
ABLAGE="$arbeit/eintraege"
IM_LAUF='printf "h\t%s\n" "'"$P"'.ZuletztTest" >"$w/reihenfolge"; sed -i "s/<failure\/>//" "$w/ergebnisse/"*'
lauf a
IM_LAUF=
sagt "VORGAENGER andere Gruppe" "ZuletztTest: kein Eintrag, sie bestand ohne ihre Vorgängerinnen"
lauf a
erwarte "VORGAENGER bleibt" 1 "$vorher_alle"
aendern a VorTest 's/System.setProperty(/System.getProperty(/'
lauf a
erwarte "VORGAENGER behoben" 0 "$vorher_alle"
grund "VORGAENGER behoben" VorTest METHODE "VorTest.fall"
lauf a
erwarte "VORGAENGER danach" 0 "$IMMER"
# Ein roter Lauf ohne Aufzeichnung haelt die Vorgaengerinnen ebenso fest. ZuletztTest aendert sich, damit ein voller Lauf
# den Eintraegen nicht widerspricht.
for modus in voll aus; do
	neu
	lauf a
	erwarte "VORGAENGER $modus gruen" 0 "$ALLE VorTest ZuletztTest"
	aendern a VorTest 's/System.getProperty(/System.setProperty(/'
	aendern a ZuletztTest 's/Diagnose/Diagnose x/'
	MODUS=$modus
	lauf a
	MODUS=freigabelauf
	erwarte "VORGAENGER $modus rot" 1 "$ALLE VorTest ZuletztTest"
	lauf a
	erwarte "VORGAENGER $modus danach" 1 "$vorher_alle"
	grund "VORGAENGER $modus danach" AufbauTest VORGAENGER "lief vor $P.ZuletztTest"
	lauf a
	erwarte "VORGAENGER $modus bleibt" 1 "$vorher_alle"
	aendern a VorTest 's/System.setProperty(/System.getProperty(/'
done
# Zwei Testprozesse eines Tasks: Die Folge je Gruppe steht in ihren Ereignissen. In der Gruppe der roten Testklasse lief
# vor ihr allein EinsTest; VorTest lief in der anderen.
aendern a VorTest 's/System.getProperty(/System.setProperty(/'
neu
ereignisse() {
	local klasse
	for klasse in "$@"; do printf '%s\tid\t%s\tfall\t1\n' register "$P.$klasse" start "$P.$klasse" pass "$P.$klasse"; done
}
ereignisse VorTest ZweiTest >"$arbeit/ereignisse-1"
ereignisse 'EinsTest$Innen' ZuletztTest AufbauTest >"$arbeit/ereignisse-2"
IM_LAUF='klassenauswahl_gruppen "$arbeit/ereignisse-1" "$arbeit/ereignisse-2" || exit 2'
lauf a
erwarte "Gruppen rot" 1 "$ALLE VorTest ZuletztTest"
IM_LAUF=
lauf a
erwarte Gruppen 0 "$IMMER EinsTest ZuletztTest"
ohne Gruppen VorTest VORGAENGER
IM_LAUF='klassenauswahl_gruppen "$arbeit/leer" || exit 2'
: >"$arbeit/leer"
lauf a
abbruch "Gruppen leer"
ereignisse EinsTest FehltTest >"$arbeit/leer"
lauf a
abbruch "Gruppen unbekannt"
IM_LAUF=
rm "$q/VorTest.java" "$q/ZuletztTest.java"
bauen a
sed -i 's/^vorgaenger.*/vorgaenger\tnein/' "$satz"

# A8: kein Eintrag bei gescheitertem Abbau, geaendertem Stand und Abbruch.
neu
ABBAU="Container bleibt"
lauf a
ABBAU=-
erwarte "A8 Abbau" 0 "$ALLE"
sagt "A8 Abbau" "Abbau gescheitert: Container bleibt"
lauf a
erwarte "A8 nach Abbau" 0 "$ALLE"
neu
IM_LAUF="echo neu2 >'$arbeit/a/projekt/build/resources/test/daten.txt'"
lauf a
IM_LAUF=
abbruch "A8 Stand"
bauen a
lauf a
erwarte "A8 nach Aenderung" 0 "$ALLE"
neu
IM_LAUF="exit 3"
lauf a
IM_LAUF=
lauf a
erwarte "A8 nach Abbruch" 0 "$ALLE"

# A18: Ausfall der Testumgebung.
neu
touch "$arbeit/schalter/EinsTest"
DIENST=datenbank
lauf a
DIENST=-
erwarte A18 1 "$ALLE"
sagt A18 "Ausfall der Testumgebung: datenbank"
rm "$arbeit/schalter/EinsTest"
lauf a
erwarte "A18 danach" 0 "$ALLE"
lauf a
erwarte "A18 nicht wechselnd" 0 "$IMMER"

# A12: beschaedigte Eintraege.
schaden() {
	local datei sicher="$arbeit/sicher.gz"
	datei="$(eintrag EinsTest)"
	cp "$datei" "$sicher"
	case "$1" in
	unlesbar) echo x >"$datei" ;;
	summe) gzip -dc "$sicher" | sed 's/^dauer\t.*/dauer\t7/' | gzip >"$datei" ;;
	format) gzip -dc "$sicher" | sed 's/^format\t.*/format\t0/' | gzip >"$datei" ;;
	link) mv "$datei" "$arbeit/ziel.gz" && ln -s "$arbeit/ziel.gz" "$datei" ;;
	name) mv "$datei" "${datei%/*}/pass-00.gz" ;;
	esac
	lauf a
	erwarte "A12 $1" 0 "$IMMER EinsTest"
	grund "A12 $1" EinsTest UNGUELTIG "$2"
}
schaden unlesbar "nicht lesbar"
schaden summe "falsche Prüfsumme"
schaden format "fremdes Format"
schaden link "symbolischer Link"
schaden name "anderen Eingang"
lauf a
erwarte "A12 danach" 0 "$IMMER"

# A14: Ohne gueltige Aufzeichnung bleibt das Ergebnis, und die Klassen fahren wieder.
neu
OHNE_AGENT=1
lauf a
OHNE_AGENT=0
erwarte "A14 ohne Agent" 0 "$ALLE"
lauf a
erwarte "A14 danach" 0 "$ALLE"
grund A3-UNGUELTIG EinsTest UNGUELTIG "keine Aufzeichnung"

# A6: neue, umbenannte und geloeschte Testklasse; eine gefahrene, die uebernommen ist, und eine ohne Ergebnis.
q="$arbeit/a/projekt/src/java/$V"
sed 's/ZweiTest/UmbenanntTest/g' "$q/ZweiTest.java" >"$q/UmbenanntTest.java"
mv "$q/ZweiTest.java" "$arbeit/"
bauen a
lauf a
erwarte A6 0 "$IMMER UmbenanntTest"
grund A6 UmbenanntTest NEU "kein Eintrag"
nirgends A6 ZweiTest "$w/auswahl.tsv"
IM_LAUF="echo '<t><testcase classname=\"$P.EinsTest\" name=\"x\"/></t>' >\"\$w/ergebnisse/TEST-x.xml\""
lauf a
abbruch "A6 doch gelaufen"
IM_LAUF="rm \"\$w/ergebnisse/TEST-$P.DateiTest.xml\""
lauf a
IM_LAUF=
erwarte "A6 ohne Ergebnis" 1 "$IMMER"
sagt "A6 ohne Ergebnis" "DateiTest: kein Ergebnis"
mv "$arbeit/ZweiTest.java" "$q/"
rm "$q/UmbenanntTest.java"
bauen a

# Form einer Klasse: Je Art aendert sich an einem Typ allein, was sein Test ueber die Spiegelung liest. Der erste Lauf ist
# gruen; im zweiten ist jeder Test rot, weil er die alte Form erwartet, und faehrt deshalb nur mit genanntem Grund.
baum f
formen="$arbeit/f/projekt/src/java/$V"
rm "$formen/"*Test.java
ALLE=''
declare -A form_nachher=() form_grund=()
# form <Art> <AUFBAU oder METHODE> <Ausdruck, am alten Stand wahr> <Typ vorher> <Typ nachher>; X ist der Name des Typs.
form() {
	local typ="Form$1"
	ALLE="$ALLE ${typ}Test"
	form_grund[$1]="$2"
	form_nachher[$1]="package $P; ${5//X/$typ}"
	echo "package $P; ${4//X/$typ}" >"$formen/$typ.java"
	printf '%s\n' "package $P;" "class ${typ}Test {" "	@org.junit.jupiter.api.Test" "	void fall() throws Exception {" \
		"		if (!(${3//X/$typ})) { throw new AssertionError(); }" "	}" "}" >"$formen/${typ}Test.java"
}
marke='@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME) @java.lang.annotation.Target'
T=java.lang.annotation.ElementType
echo "package $P; $marke({$T.TYPE, $T.FIELD, $T.METHOD, $T.PARAMETER}) @interface MarkeA { }
$marke({$T.TYPE, $T.FIELD, $T.METHOD, $T.PARAMETER}) @interface MarkeB { }
$marke($T.TYPE_USE) @interface MarkeTypA { }
$marke($T.TYPE_USE) @interface MarkeTypB { }
$marke($T.RECORD_COMPONENT) @interface MarkeK { }
$marke($T.RECORD_COMPONENT) @interface MarkeL { }
$marke($T.TYPE) @interface MarkeWerte { String[] value(); }
interface FlaecheA { }
interface FlaecheB { }" >"$formen/Marken.java"
erste='.getAnnotations()[0].annotationType() == MarkeA.class'
form Felder AUFBAU 'X.class.getDeclaredFields()[0].getName().equals("a")' 'class X { int a; int b; }' 'class X { int b; int a; }'
form Schnittstellen AUFBAU 'X.class.getInterfaces()[0] == FlaecheA.class' \
	'class X implements FlaecheA, FlaecheB { }' 'class X implements FlaecheB, FlaecheA { }'
form Komponenten AUFBAU 'X.class.getRecordComponents()[0].getName().equals("a")' \
	'record X(String a, String b) { }' 'record X(String b, String a) { }'
form Recordparameter AUFBAU 'X.class.getDeclaredConstructors()[0].getParameters()[0].getName().equals("a")' \
	'record X(String a, String b) { X { } }' 'record X(String b, String a) { X { } }'
form Annotationen AUFBAU "X.class$erste" '@MarkeA @MarkeB class X { }' '@MarkeB @MarkeA class X { }'
form Feldannotationen AUFBAU "X.class.getDeclaredField(\"a\")$erste" \
	'class X { @MarkeA @MarkeB int a; }' 'class X { @MarkeB @MarkeA int a; }'
form Methodenannotationen AUFBAU "X.class.getDeclaredMethod(\"m\")$erste" \
	'class X { @MarkeA @MarkeB void m() { } }' 'class X { @MarkeB @MarkeA void m() { } }'
form Parameterannotationen AUFBAU "X.class.getDeclaredMethod(\"m\", int.class).getParameters()[0]$erste" \
	'class X { void m(@MarkeA @MarkeB int p) { } }' 'class X { void m(@MarkeB @MarkeA int p) { } }'
form Typannotationen AUFBAU \
	'X.class.getDeclaredField("a").getAnnotatedType().getAnnotations()[0].annotationType() == MarkeTypA.class' \
	'class X { @MarkeTypA @MarkeTypB String a; }' 'class X { @MarkeTypB @MarkeTypA String a; }'
form Komponentenannotation AUFBAU 'X.class.getRecordComponents()[0].getAnnotations().length == 1' \
	'record X(@MarkeK String a) { }' 'record X(String a) { }'
form Komponentenfolge AUFBAU \
	'X.class.getRecordComponents()[0].getAnnotations()[0].annotationType() == MarkeK.class' \
	'record X(@MarkeK @MarkeL String a) { }' 'record X(@MarkeL @MarkeK String a) { }'
form Annotationswert AUFBAU 'X.class.getAnnotation(MarkeWerte.class).value().length == 2' \
	'@MarkeWerte({"a", "b"}) class X { }' '@MarkeWerte({"a null=String b"}) class X { }'
form Annotationslaenge AUFBAU 'X.class.getAnnotation(MarkeWerte.class).value().length == 2' \
	'@MarkeWerte({"a", "b"}) class X { }' '@MarkeWerte({"a null=String 1 b"}) class X { }'
form Parametername AUFBAU 'X.class.getDeclaredMethod("m", int.class).getParameters()[0].getName().equals("a")' \
	'class X { void m(int a) { } }' 'class X { void m(int b) { } }'
form Unterklassen AUFBAU 'X.class.getPermittedSubclasses()[0] == X.A.class' \
	'sealed interface X permits X.A, X.B { final class A implements X { } final class B implements X { } }' \
	'sealed interface X permits X.B, X.A { final class A implements X { } final class B implements X { } }'
form Innere AUFBAU 'X.class.getDeclaredClasses()[0] == Class.forName(X.class.getName() + "$B")' \
	'class X { class A { } class B { } }' 'class X { class B { } class A { } }'
form Ausnahmen AUFBAU 'X.class.getDeclaredMethod("m").getExceptionTypes()[0] == java.io.IOException.class' \
	'class X { void m() throws java.io.IOException, InterruptedException { } }' \
	'class X { void m() throws InterruptedException, java.io.IOException { } }'
form Generisch AUFBAU 'X.class.getDeclaredField("a").getGenericType().toString().contains("String")' \
	'class X { java.util.List<String> a; }' 'class X { java.util.List<Integer> a; }'
form Konstante AUFBAU '"\ud800".equals(X.class.getDeclaredField("K").get(null))' \
	'class X { static final String K = "\ud800"; }' 'class X { static final String K = "\ud801"; }'
form Surrogat METHODE '"\ud800".equals(X.k())' \
	'class X { static String k() { return "\ud800"; } }' 'class X { static String k() { return "\ud801"; } }'
form Quelldatei AUFBAU 'X.class.getDeclaredMethod("m").invoke(null).equals("X.java")' \
	'class X { static String m() { return new Throwable().getStackTrace()[0].getFileName(); } }' \
	'class X { static String m() { return new Throwable().getStackTrace()[0].getFileName(); } }'
JAVAC=(-parameters)
bauen f
erster Form f
lauf f
erwarte "Form unveraendert" 0 ''
# Eine Leerzeile aendert allein Zeilennummern.
for art in "${!form_nachher[@]}"; do sed -i '1s/^/\n/' "$formen/Form$art.java"; done
bauen f
lauf f
erwarte "Form Zeilennummer" 0 ''
for art in "${!form_nachher[@]}"; do echo "${form_nachher[$art]}" >"$formen/Form$art.java"; done
mv "$formen/FormQuelldatei.java" "$formen/FormAndere.java"
bauen f
lauf f
erwarte "Form geaendert" 1 "$ALLE"
for art in "${!form_nachher[@]}"; do grund "Form $art" "Form${art}Test" "${form_grund[$art]}" "Form$art"; done
ABLAGE="$arbeit/eintraege-form"
mkdir "$ABLAGE"
lauf f
for art in "${!form_nachher[@]}"; do
	grep -qF "Form${art}Test" "$w/rot" || fehlt "Form $art" "der Test ist nach der Aenderung nicht rot"
done
JAVAC=()
zuruecksetzen
ALLE="AufbauTest DateiTest DienstTest EinsTest InnenTest InnenTest\$EigeneTest KindTest RessourceTest UmgebungTest ZweiTest"

# A13: zwei Arbeitsbaeume mit verschiedenen Staenden zugleich an einer Ablage.
neu
baum b
aendern b Hilfe 's/return 1;/return 9;/'
(
	zaehler=800
	lauf a
) &
(
	zaehler=900
	lauf b
) &
wait
lauf a
erwarte "A13 a" 0 "$IMMER"
lauf b
erwarte "A13 b" 0 "$IMMER"

# A15: Freigabe und ihre Pruefsummen; ohne sie faehrt alles.
MODUS=auswahl
lauf a
erwarte "A15 ohne Datei" 0 "$ALLE"
sagt A15 "Übernahme aus: keine Freigabedatei"
ablehnen() {
	belege | sed "$2" >"$arbeit/belege"
	freigeben "$arbeit/abgelehnt.tsv" "$satz" probe
	abbruch "A17 $1"
	sagt "A17 $1" "$3"
	[ ! -e "$arbeit/abgelehnt.tsv" ] || fehlt "A17 $1" "Freigabedatei geschrieben"
}
ablehnen "nicht gefunden" '/F-JVM/s/x.A,x.B$/x.B/' "x.A ist mit Übernahme nicht rot"
ablehnen "wirkungslos" '/F-JVM/s/\tx.A\t/\t-\t/' "keine Klasse rot"
ablehnen "Art fehlt" '/F-SCHEMA/d' "kein eingebauter Fehler für SCHEMA"
ablehnen "Reihenfolge" 's/gleich/x.A weicht ab/' "umgekehrte Reihenfolge"
ablehnen "Zeit" 's/\t50\t/\t51\t/' "Zeit mit Übernahme 51.0 %"
ablehnen "zu wenige" '/\ts3\t/s/gefahren/gerechnet/' "aus 2 gefahrenen"
ablehnen "Anteil" 's/^anteil\t2\t100/anteil\t201\t10000/' "nicht bestimmbare Gründe brauchen 2.1 %"
# Mit grenze-zeit keine zaehlt die Zeit nicht; der Anteil der nicht bestimmbaren Gruende zaehlt weiter.
sed -i 's/^grenze-zeit.*/grenze-zeit\tkeine/' "$satz"
belege | sed 's/\t50\t/\t90\t/; /\ts3\t/d' >"$arbeit/belege"
freigeben "$arbeit/ohne-grenze.tsv" "$satz" probe
[ "$rc" -eq 0 ] && [ -s "$arbeit/ohne-grenze.tsv" ] || fehlt "A17 ohne Grenze" "$(cat "$aus")"
ablehnen "ohne Grenze Anteil" 's/^anteil\t2\t100/anteil\t201\t10000/' "nicht bestimmbare Gründe brauchen 2.1 %"
sed -i 's/^grenze-zeit.*/grenze-zeit\t50/' "$satz"
belege >"$arbeit/belege"
freigeben "$FREIGABE" "$satz" probe
[ "$rc" -eq 0 ] || fehlt A15 "Freigabe: $(cat "$aus")"
lauf a
erwarte "A15 frei" 0 "$IMMER"
cp "$FREIGABE" "$arbeit/frei"
for feld in 3:Sonde 4:Auswertung; do
	awk -F'\t' -v OFS='\t' -v f="${feld%%:*}" '{$f="0"; print}' "$arbeit/frei" >"$FREIGABE"
	lauf a
	erwarte "A15 ${feld#*:}" 0 "$ALLE"
	sagt "A15 ${feld#*:}" "Übernahme aus: ${feld#*:} geändert seit der Freigabe"
done
cp "$arbeit/frei" "$FREIGABE"
# Jede Datei, die ueber den Vergleich entscheidet, traegt die Freigabe; dazu zwei Listen einmaliger Arbeit.
: >"$arbeit/a/tools/repo/aufzeichnung/zweite.tsv"
: >"$arbeit/a/tools/repo/aufzeichnung/erzeugt.tsv"
sed -i -e 's/^einmalig.*/einmalig\teinmalig.tsv,zweite.tsv/' -e 's/^erzeugt.*/erzeugt\terzeugt.tsv/' "$satz"
freigeben "$FREIGABE" "$satz" probe
lauf a
lauf a
erwarte "A15 zwei Listen" 0 "$IMMER"
for fall in tools/repo/aufzeichnung/{einmalig,zweite,erzeugt,wechselnd,ausnahmen}.tsv tools/repo/klassenauswahl.sh \
	tools/repo/integration-test.sh build-logic/src/main/kotlin/openiam.integration.gradle.kts \
	tools/repo/aufzeichnung/probe.regelsatz build-logic/src/main/java/openiam/aufzeichnung/Quelle.java \
	build-logic/src/main/kotlin/openiam.{klassenauswahl,aufzeichnung}.gradle.kts; do
	cp "$arbeit/a/$fall" "$arbeit/vorige"
	echo "# neu" >>"$arbeit/a/$fall"
	lauf a
	erwarte "A15 $fall" 0 "$ALLE"
	sagt "A15 $fall" "Übernahme aus: Regeln und Skripte geändert seit der Freigabe"
	cat "$arbeit/vorige" >"$arbeit/a/$fall"
done
for fall in zweite.tsv ausnahmen.tsv erzeugt.tsv wechselnd.tsv integration-test.sh openiam.integration.gradle.kts; do
	OHNE_DATEI="/$fall\$" freigeben "$arbeit/abgelehnt.tsv" "$satz" probe
	abbruch "A15 Aufzaehlung ohne $fall"
	sagt "A15 Aufzaehlung ohne $fall" "dateien nennt $fall nicht"
done
mv "$arbeit/a/tools/repo/aufzeichnung/zweite.tsv" "$arbeit/vorige"
lauf a
abbruch "A15 Liste fehlt"
sagt "A15 Liste fehlt" "zweite.tsv fehlt"
mv "$arbeit/vorige" "$arbeit/a/tools/repo/aufzeichnung/zweite.tsv"
sed -i -e 's/^einmalig.*/einmalig\teinmalig.tsv/' -e 's/^erzeugt.*/erzeugt\tkeine/' "$satz"
cp "$arbeit/frei" "$FREIGABE"
MODUS=aus
lauf a
erwarte "A15 abgeschaltet" 0 "$ALLE"
sagt "A15 abgeschaltet" "im Aufruf abgeschaltet"
# Ein roter Lauf ohne Uebernahme, im vollen Lauf oder bei Ausfall eines Diensts entwertet das PASS der roten Testklasse
# und laesst das der anderen.
for fall in aus ohne voll dienst; do
	MODUS=auswahl
	neu
	lauf a
	lauf a
	erwarte "A15 rot $fall vorher" 0 "$IMMER"
	touch "$arbeit/schalter/EinsTest"
	case "$fall" in
	aus) MODUS=aus ;;
	dienst)
		# Mit Auswahl faehrt EinsTest allein nach einer Aenderung; der Stand davor steht danach wieder da.
		aendern a EinsTest 's/Schalter.pruefen/System.out.println("Diagnose"); Schalter.pruefen/'
		DIENST=datenbank
		;;
	*)
		[ "$fall" = ohne ] || MODUS=voll
		echo "# neu" >>"$satz"
		;;
	esac
	lauf a
	DIENST=-
	erwarte "A15 rot $fall" 1 "$([ "$fall" = dienst ] && echo "$IMMER EinsTest" || echo "$ALLE")"
	cp "$probe/quelle/java/$V/EinsTest.java" "$arbeit/a/projekt/src/java/$V/"
	bauen a
	sed -i '/^# neu$/d' "$satz"
	MODUS=auswahl
	lauf a
	# Der volle Lauf findet den Widerspruch zum Eintrag und loescht alle.
	erwarte "A15 rot $fall danach" 1 "$([ "$fall" = voll ] && echo "$ALLE" || echo "$IMMER EinsTest")"
done
neu
lauf a

# A17: Ein Freigabelauf weist die Ablage des Benutzers ab.
MODUS=freigabelauf ABLAGE="$arbeit/benutzer/open-iam/klassen"
export XDG_STATE_HOME="$arbeit/benutzer"
lauf a
unset XDG_STATE_HOME
abbruch A17
[ ! -e "$ABLAGE" ] || fehlt A17 "Ablage des Benutzers beruehrt"
ABLAGE="$arbeit/eintraege"

# A11, B3: voller Lauf ohne Eintraege; ein Widerspruch loescht alle.
MODUS=voll
lauf a
erwarte A11 0 "$ALLE"
sagt A11 "Übernahme aus: voller Lauf"
[ -n "$(eintrag EinsTest)" ] || fehlt A11 "voller Lauf ohne Widerspruch loescht Eintraege"
touch "$arbeit/schalter/EinsTest"
lauf a
erwarte B3 1 "$ALLE"
sagt B3 "WIDERSPRUCH $P.EinsTest: FAIL"
[ -z "$(ls "$ABLAGE/probe")" ] || fehlt B3 "Eintraege des Ziels stehen noch"
# Ein uebersprungener Fall macht den Lauf nicht rot; der Widerspruch zu einem Eintrag mit PASS schon.
rm "$arbeit/schalter/EinsTest"
MODUS=freigabelauf
lauf a
erwarte "B3 neu" 0 "$ALLE"
MODUS=voll IM_LAUF='sed -i -E "s#<testcase ([^>]*[^/>])/?>(</testcase>)?#<testcase \1><skipped/></testcase>#; s#skipped=\"0\"#skipped=\"1\"#" "$w/ergebnisse/"*EinsTest*'
lauf a
erwarte "B3 uebersprungen" 1 "$ALLE"
sagt "B3 uebersprungen" "WIDERSPRUCH $P.EinsTest: SKIP"
zuruecksetzen

# A9, A10 und die Liste der Werte: das Gate.
g="$arbeit/gate"
mkdir -p "$g/tools" "$g/docs/plan/planning/"{open,next,in-progress,done} "$g/p/src/test/java/$V"
cp "$probe/quelle/java/$V/EinsTest.java" "$g/p/src/test/java/$V/"
echo 'echo "$PROBE_NAME"' >"$g/tools/x.sh"
touch "$g/docs/plan/planning/open/slice-001-x.md" "$g/docs/plan/planning/done/slice-002-x.md"
printf 'ausnahmen\tausnahmen.tsv\nwechselnd\twechselnd.tsv\nerzeugt\terzeugt.tsv\n' >"$g/tools/x.regelsatz"
: >"$g/tools/wechselnd.tsv"
: >"$g/tools/erzeugt.tsv"
: >"$g/tools/ausnahmen.tsv"
mkdir -p "$g/p/src/test/resources"
: >"$g/p/src/test/resources/quelle.yaml"
printf '%s\n' 'services:' '  gut:' "    image: g:1@sha256:$(printf '%064d' 1)" '  offen:' '    image: g:1' >"$g/compose.yaml"
# gate <zelle> <exit> <text> <liste> <zeile...>; die Felder einer Zeile trennt ein Schraegstrich.
gate() {
	rc=0 aus="$arbeit/gate.aus"
	printf '%s\n' "${@:5}" | tr '/' '\t' >"$g/tools/$4.tsv"
	LISTEN_WURZEL="$g" bash "$root/tools/repo/aufzeichnung/listen-pruefen.sh" "$g/tools/x.regelsatz" >"$aus" 2>&1 || rc=$?
	[ "$rc" -eq "$2" ] || fehlt "$1" "Exit $rc statt $2: $(cat "$aus")"
	[ -z "$3" ] || sagt "$1" "$3"
}
gate "A9 Felder" 2 "ausnahmen.tsv:1: erwartet" ausnahmen "$P.EinsTest/DATEI/slice-001"
gate "A9 Kennung" 2 "unbekannte Kennung 'METHODE'" ausnahmen "$P.EinsTest/METHODE/U/slice-001"
gate "A9 Ursache" 2 "ohne Ursache" ausnahmen "$P.EinsTest/DATEI/ /slice-001"
gate "A9 leere Ursache" 2 "ohne Ursache" ausnahmen "$P.EinsTest/DATEI//slice-001"
gate "A9 Klasse" 2 "unbekannte Testklasse" ausnahmen "$P.FehltTest/DATEI/U/slice-001"
gate "A9 doppelt" 2 ":2: doppelte Zeile" ausnahmen "$P.EinsTest/DATEI/U/slice-001" "$P.EinsTest/DATEI/V/slice-001"
gate "A9 Slice" 2 "nicht die Form" ausnahmen "$P.EinsTest/DATEI/U/"
gate "A10 fehlt" 2 "liegt nicht in" ausnahmen "$P.EinsTest/DATEI/U/slice-003"
gate "A10 abgeschlossen" 2 "ist abgeschlossen" ausnahmen "$P.EinsTest/DATEI/U/slice-002"
gate "A9 gueltig" 0 "" ausnahmen "# x" "$P.EinsTest/WECHSELND/U/slice-001"
gate "Werte verwaist" 2 "ist verwaist" wechselnd "PROBE_FEHLT/wert/m/<m>/G"
gate "Werte gueltig" 0 "" wechselnd "PROBE_NAME/wert/m/<m>/G" "*/teil/m/<m>/G"
gut="<lauf>:s.sql/compose.yaml gut/$P.EinsTest.fall/Ressource quelle.yaml/G"
gate "Erzeugt gueltig" 0 "" erzeugt "$gut"
gate "Erzeugt doppelt" 2 ":2: doppelte Zeile" erzeugt "$gut" "$gut"
gate "Erzeugt Felder" 2 "erwartet Pfad" erzeugt "${gut%/G}"
gate "Erzeugt Grund" 2 "ohne Grund" erzeugt "${gut%G} "
gate "Erzeugt Pfad" 2 "keinen Wert des Laufs" erzeugt "${gut#<lauf>}"
gate "Erzeugt Digest" 2 "kein Image mit Digest" erzeugt "${gut/gut/offen}"
gate "Erzeugt Dienst" 2 "kein Image mit Digest" erzeugt "${gut/gut/fehlt}"
gate "Erzeugt Methode" 2 "unbekannte Methode" erzeugt "${gut/.fall/.fehlt}"
gate "Erzeugt Ressource" 2 "unbekannte Ressource" erzeugt "${gut/quelle.yaml/fehlt.yaml}"

[ "$fehler" -eq 0 ] || exit 1
echo "klassenauswahl-probe: $zaehler Laeufe, jede Erwartung trifft zu"

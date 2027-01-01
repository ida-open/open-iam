#!/usr/bin/env bash
# klassenauswahl-probe.sh — Proben der Auswahl je Testklasse ohne Docker, Netz und Gradle (ADR-0249).
# Aufruf: klassenauswahl-probe.sh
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
		grenze-zeit 50 >"$b/tools/repo/aufzeichnung/probe.regelsatz"
	: >"$b/tools/repo/aufzeichnung/einmalig.tsv"
	: >"$b/tools/repo/aufzeichnung/ausnahmen.tsv"
	printf 'probe.schalter\tgesetzt\tProbe\nPROBE_ADRESSE\tadresse\tProbe\n' >"$b/tools/repo/aufzeichnung/wechselnd.tsv"
	printf 'eins\n' >"$b/liste.txt"
	bauen "$1"
}
bauen() {
	local p="$arbeit/$1/projekt" java
	rm -rf "$p/build"
	mkdir -p "$p/build/classes/java/test" "$p/build/resources/test"
	mapfile -t java < <(find "$p/src/java" -name '*.java')
	"$java_home/bin/javac" -encoding UTF-8 -cp "$junit" -d "$p/build/classes/java/test" "${java[@]}" ||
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
# IM_LAUF (Befehl vor dem Abschluss), OHNE_AGENT. Ausgabe in $aus, Exit in $rc, Arbeitsverzeichnis in $w.
zaehler=0
FREIGABE="$arbeit/freigabe.tsv"
zuruecksetzen() {
	MODUS=freigabelauf ABLAGE="$arbeit/eintraege" DIENST=- ABBAU=- IM_LAUF='' ARGUMENTE=() UMGEBUNG=() JDK=jdk
	OHNE_AGENT=0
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
	pfad="$p/build/classes/java/test:$p/build/resources/test:$arbeit/laufklasse:$junit"
	argumente=("-Dprobe.schalter=$arbeit/schalter" "-Dprobe.baum=$b" "${ARGUMENTE[@]}")
	printf '%s' "$pfad" >"$w/klassenpfad"
	printf '%s' "$p/build/classes/java/test" >"$w/testklassen"
	printf 'java\t%s\nklassenpfad\t%s\n' "$java_home" "$arbeit/werkzeug:$asm" >"$w/werkzeug"
	env "${UMGEBUNG[@]}" "$java_home/bin/java" -cp "$arbeit/laufklasse:$arbeit/werkzeug" probe.Vorgaben "$w/vorgabe" \
		"$ABLAGE" "$b" "$OPENIAM_KLASSENAUSWAHL_WECHSELND" "$JDK" "${argumente[@]}" || exit 2
	klassenauswahl_waehlen || exit 2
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
				"wurzel=$b" "einmalig=$b/tools/repo/aufzeichnung/einmalig.tsv" "klassenpfad=$pfad" >"$w/konfiguration"
			[ "$OHNE_AGENT" -eq 1 ] || agent=(-Xshare:off "-javaagent:$arbeit/agent.jar=$w/konfiguration")
			printf '%s' "$pfad" >"$w/aufzeichnung-$runde/klassenpfad"
		fi
		mapfile -t klassen <"$w/fahren"
		sed 's/^/g\t/' "$w/fahren" >>"$w/reihenfolge"
		(cd "$p" && env "${UMGEBUNG[@]}" "$java_home/bin/java" "${agent[@]}" "${argumente[@]}" -cp "$pfad" \
			probe.Faelle "$w/ergebnisse" "${klassen[@]}") || [ "$?" -eq 1 ] || exit 2
		if klassenauswahl_an && [ "$OHNE_AGENT" -eq 0 ]; then
			"$java_home/bin/java" -cp "$arbeit/werkzeug:$asm" openiam.aufzeichnung.Hauptprogramm abschliessen \
				"$w/aufzeichnung-$runde" "$b" - "$b/tools/repo/aufzeichnung/einmalig.tsv" "lauf-$zaehler" probe sauber \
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
printf 'x.Y\tz\tinitialisierung\tProbe\n' >"$arbeit/a/tools/repo/aufzeichnung/einmalig.tsv"
lauf a
abbruch "Abschnitt initialisierung"
: >"$arbeit/a/tools/repo/aufzeichnung/einmalig.tsv"

# Liste wechselnder Werte.
aendern a UmgebungTest 's/PROBE_GELESEN/PROBE_ADRESSE/'
UMGEBUNG=(PROBE_ADRESSE=jdbc:x://h:1/a)
erster Werte a
UMGEBUNG=(PROBE_ADRESSE=jdbc:x://h:2/a)
lauf a
erwarte "Werte Port" 0 "$IMMER"
UMGEBUNG=(PROBE_ADRESSE=jdbc:x://h:2/b)
lauf a
erwarte "Werte Datenbank" 0 "$ALLE"
grund "Werte Datenbank" UmgebungTest UMGEBUNG "PROBE_ADRESSE"
nirgends Werte "jdbc:x" "$w/vorgabe" "$w/auswahl.tsv"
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
cp "$probe/quelle/java/$V/EinsTest.java" "$arbeit/a/projekt/src/java/$V/"

# VORGAENGER: VorTest hinterlaesst Daten, an denen ZuletztTest scheitert; ZweiTest laeuft danach. Die Daten leben je Lauf.
satz="$arbeit/a/tools/repo/aufzeichnung/probe.regelsatz"
sed -i 's/^vorgaenger.*/vorgaenger\tja/' "$satz"
q="$arbeit/a/projekt/src/java/$V"
sed -e 's/class EinsTest/class VorTest/' -e 's/Schalter.pruefen("EinsTest");/new java.io.File(System.getProperty("probe.schalter"), "daten").createNewFile();/' \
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
aendern a VorTest 's/.createNewFile()/.exists()/'
lauf a
erwarte "VORGAENGER behoben" 0 "$vorher_alle"
grund "VORGAENGER behoben" VorTest METHODE "VorTest.fall"
lauf a
erwarte "VORGAENGER danach" 0 "$IMMER"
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
	rc=0
	aus="$arbeit/freigeben.aus"
	"$java_home/bin/java" -cp "$arbeit/werkzeug:$asm" openiam.aufzeichnung.Klassenauswahl freigeben ziel=probe \
		"regelsatz=$satz" "freigabe=$1" "belege=$arbeit/belege" "commit=$(printf '%040d' 1)" >"$aus" 2>&1 || rc=$?
}
ablehnen() {
	belege | sed "$2" >"$arbeit/belege"
	freigeben "$arbeit/abgelehnt.tsv"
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
belege >"$arbeit/belege"
freigeben "$FREIGABE"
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
echo "# neu" >"$arbeit/a/tools/repo/aufzeichnung/einmalig.tsv"
lauf a
erwarte "A15 Liste" 0 "$ALLE"
sagt "A15 Liste" "Liste einmaliger Arbeit geändert"
: >"$arbeit/a/tools/repo/aufzeichnung/einmalig.tsv"
MODUS=aus
lauf a
erwarte "A15 abgeschaltet" 0 "$ALLE"
sagt "A15 abgeschaltet" "im Aufruf abgeschaltet"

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
zuruecksetzen

# A9, A10 und die Liste der Werte: das Gate.
g="$arbeit/gate"
mkdir -p "$g/tools" "$g/docs/plan/planning/"{open,next,in-progress,done} "$g/p/src/test/java/$V"
cp "$probe/quelle/java/$V/EinsTest.java" "$g/p/src/test/java/$V/"
echo 'echo "$PROBE_NAME"' >"$g/tools/x.sh"
touch "$g/docs/plan/planning/open/slice-001-x.md" "$g/docs/plan/planning/done/slice-002-x.md"
printf 'ausnahmen\tausnahmen.tsv\nwechselnd\twechselnd.tsv\n' >"$g/tools/x.regelsatz"
: >"$g/tools/wechselnd.tsv"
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
gate "Werte Felder" 2 "wechselnd.tsv:1: erwartet" wechselnd "PROBE_NAME/gesetzt"
gate "Werte Regel" 2 "unbekannte Regel 'egal'" wechselnd "PROBE_NAME/egal/G"
gate "Werte Grund" 2 "ohne Grund" wechselnd "PROBE_NAME/gesetzt/"
gate "Werte doppelt" 2 ":2: doppelte Zeile" wechselnd "PROBE_NAME/gesetzt/G" "PROBE_NAME/nichts/G"
gate "Werte verwaist" 2 "ist verwaist" wechselnd "PROBE_FEHLT/gesetzt/G"
gate "Werte gueltig" 0 "" wechselnd "PROBE_NAME/gesetzt/G"

[ "$fehler" -eq 0 ] || exit 1
echo "klassenauswahl-probe: $zaehler Laeufe, jede Erwartung trifft zu"

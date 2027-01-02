#!/usr/bin/env bash
# aufzeichnung-probe.sh — die Proben der Aufzeichnung ohne Docker und ohne Netz.
# Aufruf: aufzeichnung-probe.sh
# Aufbau: javac des gepinnten JDK uebersetzt build-logic/src/main/java/openiam/aufzeichnung/ und die Probeklassen unter
# tools/repo/aufzeichnung/probe/quelle/, der Uebersetzer von Kotlin die Kotlin-Quellen; die Archive kommen in den
# Versionen aus gradle/libs.versions.toml aus .cache-gradle/ (make build-fetch). Der Baum der Probe liegt in einem
# Wegwerfverzeichnis. Jeder Lauf ist eine eigene JVM mit dem Agenten.
# PROBE_BEHALTEN nennt ein Verzeichnis, in das der Baum der Probe am Ende kopiert wird.
# Zusage: Exit 0 genau dann, wenn jede Erwartung zutrifft; Exit 1 mit je einer Zeile `FEHLT <Zelle>: ...` oder
# `ZUVIEL <Zelle>: ...`; Exit 2, wenn der Aufbau scheitert.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
quelle="$root/tools/repo/aufzeichnung/probe/quelle"
werkzeugquelle="$root/build-logic/src/main/java/openiam/aufzeichnung"
java_home="$root/.harness/state/tools/jdk21"
P=io.github.pt9912.openiam.probe
V=io/github/pt9912/openiam/probe

die() {
	echo "aufzeichnung-probe: $*" >&2
	exit 2
}

# version <name>: der Wert aus [versions] des Katalogs.
version() {
	sed -n "s/^$1 = \"\(.*\)\"$/\1/p" "$root/gradle/libs.versions.toml"
}

# archiv <gruppe> <name> <version>: das geladene Archiv.
archiv() {
	local datei
	datei="$(find "$root/.cache-gradle/caches/modules-2/files-2.1/$1/$2/$3" -name "$2-$3.jar" 2>/dev/null | head -n 1)"
	[ -n "$datei" ] || die "$1:$2:$3 fehlt — make build-fetch"
	printf '%s' "$datei"
}

# alle <gruppe> <version>: jedes geladene Archiv der Gruppe in dieser Version.
alle() {
	find "$root/.cache-gradle/caches/modules-2/files-2.1/$1" -path "*/$2/*" -name "*-$2.jar" 2>/dev/null |
		LC_ALL=C sort | paste -sd:
}

[ -x "$java_home/bin/javac" ] || die "$java_home fehlt — ./.viper.sh"
arbeit="$(cd "$(mktemp -d)" && pwd)"
trap 'rm -rf "$arbeit"' EXIT

asm="$(version asm)" junit="$(version junit)" kotlin="$(version kotlin)"
[ -n "$asm" ] && [ -n "$junit" ] && [ -n "$kotlin" ] || die "gradle/libs.versions.toml nennt asm, junit oder kotlin nicht"
asm_archive="$(archiv org.ow2.asm asm "$asm"):$(archiv org.ow2.asm asm-tree "$asm"):$(archiv org.ow2.asm asm-commons "$asm")"
junit_archive="$(alle org.junit.jupiter "$junit"):$(alle org.junit.platform "$junit")"
junit_archive="$junit_archive:$(find "$root/.cache-gradle/caches/modules-2/files-2.1/"{org.opentest4j,org.apiguardian,org.jspecify} \
	-name '*.jar' ! -name '*-sources.jar' | LC_ALL=C sort | paste -sd:)"
kotlin_lib="$(archiv org.jetbrains.kotlin kotlin-stdlib "$kotlin")"
kotlin_reflect="$(archiv org.jetbrains.kotlin kotlin-reflect "$kotlin")"
kotlin_archive="$(archiv org.jetbrains.kotlin kotlin-compiler-embeddable "$kotlin"):$kotlin_lib:$kotlin_reflect"
for name in kotlin-script-runtime kotlin-daemon-embeddable; do
	kotlin_archive="$kotlin_archive:$(archiv org.jetbrains.kotlin "$name" "$kotlin")"
done
kotlin_archive="$kotlin_archive:$(find "$root/.cache-gradle/caches/modules-2/files-2.1/"{org.jetbrains.kotlinx/kotlinx-coroutines-core-jvm,org.jetbrains/annotations} \
	-name '*.jar' ! -name '*-sources.jar' | LC_ALL=C sort | paste -sd:)"

# Aufbau: Werkzeug, Archiv des Agenten, Archiv der Sonde.
mkdir -p "$arbeit/werkzeug" "$arbeit/agent/META-INF/services" "$arbeit/kern"
mapfile -t dateien < <(find "$werkzeugquelle" -name '*.java')
"$java_home/bin/javac" -Xlint:all -encoding UTF-8 -cp "$asm_archive:$junit_archive" -d "$arbeit/werkzeug" \
	"${dateien[@]}" || die "javac scheitert am Werkzeug"
s=openiam/aufzeichnung/sonde
mkdir -p "$arbeit/agent/$s" "$arbeit/kern/$s"
cp "$arbeit/werkzeug/$s/"{Start,Beobachter}.class "$arbeit/agent/$s/"
cp "$arbeit/werkzeug/$s/"{Sonde,Abschnitt,Faden,Kinddatei,Wechselnd}*.class "$arbeit/kern/$s/"
echo openiam.aufzeichnung.sonde.Beobachter \
	>"$arbeit/agent/META-INF/services/org.junit.platform.launcher.TestExecutionListener"
printf 'Premain-Class: openiam.aufzeichnung.sonde.Start\nCan-Retransform-Classes: true\n' >"$arbeit/manifest"
"$java_home/bin/jar" cfm "$arbeit/agent.jar" "$arbeit/manifest" -C "$arbeit/agent" .
"$java_home/bin/jar" cf "$arbeit/kern.jar" -C "$arbeit/kern" .

mkdir -p "$arbeit/laufklasse" "$arbeit/werkzeuge"
"$java_home/bin/javac" -encoding UTF-8 -cp "$junit_archive" -d "$arbeit/laufklasse" "$quelle/lauf/probe/Lauf.java" ||
	die "javac scheitert an Lauf"
printf '#!/bin/sh\necho "${0##*/} $*"\n' | tee "$arbeit/werkzeuge/docker" >"$arbeit/werkzeuge/keytool"
chmod +x "$arbeit/werkzeuge/"*
# Der Ordner der Testprozesse fuer temporaere Dateien; was darin liegt, zaehlt nicht. aussen/ liegt ausserhalb des
# Arbeitsbaums der Probe und zaehlt.
mkdir -p "$arbeit/temp/werte" "$arbeit/aussen"
werte="$arbeit/temp/werte"
echo up >"$werte/einrichtung"
echo 1 >"$werte/port"
echo eins >"$arbeit/aussen/datei"
cp "$arbeit/werkzeuge/docker" "$arbeit/aussen/docker"
mkdir "$arbeit/fremd"
"$java_home/bin/javac" -encoding UTF-8 -cp "$junit_archive" -d "$arbeit/fremd" "$quelle/fremd/fremd/"*.java \
	"$quelle/fremd/kotlin/gestellt/"*.java "$quelle/fremd/org/"{gradle,junit}/gestellt/*.java || die "javac scheitert an Leser"
printf '%s\n' "$P.Benannt	<init>	einmalig	projekt	Probe" "$P.Benannt	aufbau	komposition	projekt	Probe" \
	"$P.Einrichtung	starten	einmalig	projekt	Probe" "$P.Eintrag	<clinit>	einmalig	projekt	Probe" \
	"$P.Behalten	rechnen	initialisierung	projekt	Probe" \
	"$P.Lesen	einmal	einmalig	projekt	Probe" "$P.Lesen	anmelden	einmalig	projekt	Probe" \
	"$P.Wege	vorbereiten	einmalig	projekt	Probe" \
	"$P.Gemeinsam	<init>	einmalig	projekt	Probe" \
	"$P.Starter	starten	einmalig	projekt	Probe" "$P.Wechsel	starten	einmalig	projekt	Probe" "$P.GelistetB	wert_delegate\$lambda\$0	einmalig	projekt	Probe" >"$arbeit/einmalig.tsv"

# uebersetzen <baum>: <baum>/projekt/src/test/{java,kotlin} nach <baum>/projekt/build/classes/{java,kotlin}/test und
# src/test/resources nach build/resources/test; legt den Klassenpfad des Baums unter <baum>.pfad ab.
uebersetzen() {
	local p="$1/projekt" java kt
	rm -rf "$p/build"
	mkdir -p "$p/build/classes/java/test" "$p/build/classes/kotlin/test" "$p/build/resources/test"
	mapfile -t java < <(find "$p/src/test/java" -name '*.java' | LC_ALL=C sort)
	mapfile -t kt < <(find "$p/src/test/kotlin" -name '*.kt' | LC_ALL=C sort)
	"$java_home/bin/java" -cp "$kotlin_archive" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect \
		-nowarn -jvm-target 21 -cp "$kotlin_lib:$kotlin_reflect" -d "$p/build/classes/kotlin/test" "${kt[@]}" \
		"$p/src/test/java/$V/"{JeK,JeH}.java ||
		die "kotlinc scheitert"
	"$java_home/bin/javac" -encoding UTF-8 -parameters -cp "$p/build/classes/kotlin/test:$junit_archive:$kotlin_lib:$1/.cache-gradle/fremd-1.0.jar" \
		-d "$p/build/classes/java/test" "${java[@]}" || die "javac scheitert an den Probeklassen"
	echo ausgabe >"$p/build/ausgabe"
	[ ! -d "$p/src/test/resources" ] || cp -r "$p/src/test/resources/." "$p/build/resources/test/"
	printf '%s' "$p/build/classes/java/test:$p/build/classes/kotlin/test:$p/build/resources/test" >"$1.pfad"
}

# lauf <baum> <ablage> <klasse>...: ein Testprozess mit Agent; Ausgabe in <ablage>.<erste Klasse>.aus, Exit in $rc. ARGUMENTE nennt
# weitere Argumente der JVM, JAVA das JDK.
ARGUMENTE=()
JAVA="$java_home"
lauf() {
	local baum="$1" ablage="$2" pfad konf="$2/konfiguration-$3"
	shift 2
	pfad="$(cat "$baum.pfad"):$arbeit/laufklasse:$junit_archive:$kotlin_lib:$kotlin_reflect"
	pfad="$pfad:$baum/.cache-gradle/fremd-1.0.jar:$baum/.cache-gradle/leer-1.0.jar"
	mkdir -p "$ablage"
	printf '%s' "$pfad" >"$ablage/klassenpfad"
	printf '%s\n' "kern=$arbeit/kern.jar" "werkzeug=$arbeit/werkzeug:$asm_archive" "ablage=$ablage" "wurzel=$baum" \
		"einmalig=$arbeit/einmalig.tsv" "klassenpfad=$pfad" ${WECHSELND:+"wechselnd=$WECHSELND"} >"$konf"
	rc=0
	# Alle Ablagen der Probe teilen einen Schluessel, auch die in einem anderen Ordner.
	[ ! -f "$arbeit/.schluessel" ] || [ -f "${ablage%/*}/.schluessel" ] || cp -p "$arbeit/.schluessel" "${ablage%/*}/"
	(cd "$baum/projekt" && exec timeout 60 "$JAVA/bin/java" -Xshare:off "-javaagent:$arbeit/agent.jar=$konf" \
		"-Djava.io.tmpdir=$arbeit/temp" "-Dprobe.werte=$werte" "-Dprobe.aussen=$arbeit/aussen" \
		"-Dprobe.cache=$baum/.cache-gradle/leer-1.0.jar" "-Dprobe.werkzeuge=$arbeit/werkzeuge" "${ARGUMENTE[@]}" -cp "$pfad" probe.Lauf "$@") \
		>"$ablage.$1.aus" 2>&1 || rc=$?
}

fehler=0
fehlt() { echo "FEHLT $1: $2"; fehler=1; }
# hat <zelle> <datei> <zeile>: die Datei traegt genau diese Zeile. ohne: sie traegt sie nicht.
hat() { grep -qxF -- "$3" "$2" 2>/dev/null || fehlt "$1" "'$3' in ${2#"$arbeit/"}"; }
ohne() {
	if [ ! -f "$2" ]; then
		fehlt "$1" "Datei ${2#"$arbeit/"}"
	elif grep -qxF -- "$3" "$2"; then
		echo "ZUVIEL $1: '$3' in ${2#"$arbeit/"}"
		fehler=1
	fi
}
# ist <zelle> <wert> <soll>
ist() { [ "$2" = "$3" ] || { echo "FEHLT $1: '$3', gefunden '$2'" && fehler=1; }; }
m() { printf 'm\t%s/%s\t%s\t%s' "$V" "$1" "$2" "${3:--}"; }
k() { printf '%s/klasse-%s.%s.tsv' "$1" "$P" "$2"; }

basis="$arbeit/basis"
mkdir -p "$basis/projekt/src/test"
cp -r "$quelle/grund/." "$basis/projekt/src/test/"
# Eine Methode knapp unter der Grenze von 64 KiB: Mit der Sonde ueberschreitet sie sie.
{
	printf 'package %s;\n\nfinal class Gross {\n    static int rechnen() {\n        int i = 0;\n' "$P"
	yes '        i++;' | head -n 21843 || true
	printf '        return i;\n    }\n}\n'
} >"$basis/projekt/src/test/java/$V/Gross.java"
mkdir -p "$basis/projekt/dateien/"{liste,stromliste} "$basis/.cache-gradle"
for name in strom kanal raf scanner bibliothek variable; do echo "$name" >"$basis/projekt/dateien/$name"; done
echo '<a/>' >"$basis/projekt/dateien/xml"
"$java_home/bin/jar" cf "$basis/.cache-gradle/fremd-1.0.jar" -C "$arbeit/fremd" .
mkdir -p "$basis/.cache-gradle/caches/modules-2/files-2.1"
echo daneben | tee "$basis/.cache-gradle/daneben" >"$basis/.cache-gradle/caches/modules-2/files-2.1/daneben"
cp -r "$arbeit/fremd" "$arbeit/fremd-text"
echo text >"$arbeit/fremd-text/fremd/text"
"$java_home/bin/jar" cf "$basis/.cache-gradle/leer-1.0.jar" -C "$arbeit/fremd-text" .
mkdir -p "$basis/projekt/src/integration/einstellung" "$basis/tools/repo"
printf '%s\n' services: '  datenbank:' "    image: postgres@sha256:$(printf 1%.0s {1..64})" '    volumes:' \
	'      - ./einstellung/postgres.conf:/etc/postgres.conf:ro' >"$basis/projekt/src/integration/compose.yaml"
echo an >"$basis/projekt/src/integration/einstellung/postgres.conf"
echo eins >"$basis/tools/repo/gradle.sh"
echo '//' >"$basis/projekt/build.gradle.kts"
export PROBE_DATEI=dateien/variable
unset TZ DOCKER_HOST PGPASSWORD PROBE_KIND PROBE_ANDERS
uebersetzen "$basis"

# --- A10, A17, A18 ----------------------------------------------------------------------------------------------------
ARGUMENTE=("-Dprobe.ablage=$arbeit/kind")
lauf "$basis" "$arbeit/kind" KindTest KindHartTest KindOhneTest WerkzeugTest TrennungEinsTest
a="$arbeit/kind/jvm-1"
ist A10 "$rc" 0
hat A10 "$(k "$a" KindTest)" "$(m Kind 'regulaer()V')"
hat A10 "$(k "$a" KindTest)" "k	java	vollstaendig"
hat A10 "$(k "$a" KindHartTest)" "$(m Kind 'hart()V')"
hat A10 "$(k "$a" KindHartTest)" "k	java	vollstaendig"
hat A10 "$(k "$a" KindOhneTest)" "k	java	fehlt"
ist A10 "$(grep -c '^k' "$(k "$a" WerkzeugTest)" || true)" 0
ohne A10 "$(k "$a" TrennungEinsTest)" "$(m Kind 'regulaer()V')"

ARGUMENTE=()
lauf "$basis" "$arbeit/zwei" TrennungEinsTest InitEinsTest & eins=$!
lauf "$basis" "$arbeit/zwei" TrennungZweiTest InitZweiTest & zwei=$!
wait "$eins" "$zwei" || true
ist A17 "$(cd "$arbeit/zwei" && ls -d jvm-* | paste -sd' ')" "jvm-1 jvm-2"
ist A17 "$(cd "$arbeit/zwei" && ls jvm-*/klasse-* | sed 's|.*/||' | sort | uniq -d | wc -l)" 0
ist A17 "$(cd "$arbeit/zwei" && ls jvm-*/klasse-* | wc -l)" 4
for j in 1 2; do hat A17 "$arbeit/zwei/jvm-$j/init.tsv" "$(m InitHilfe 'mittelbar()I')"; done

lauf "$basis" "$arbeit/name" NameTest NameWurfTest EinmaligTest
a="$arbeit/name/jvm-1"
hat A18 "$(k "$a" NameTest)" "$(m Werk 'teil()V' komposition)"
hat A18 "$(k "$a" NameTest)" "$(m Werk 'teil()V')"
hat A18 "$(k "$a" NameTest)" "$(m Werk 'nurBenannt()V' komposition)"
ohne A18 "$(k "$a" NameTest)" "$(m Werk 'nurBenannt()V')"
hat A18 "$(k "$a" NameTest)" "$(m Werk 'eins()I')"
hat A18 "$(k "$a" NameWurfTest)" "$(m Werk 'zwei()I')"
hat A5 "$a/einmalig.tsv" "$(m Werk 'einmalig()V')"
ohne A5 "$(k "$a" EinmaligTest)" "$(m Werk 'einmalig()V')"
hat A5 "$(k "$a" EinmaligTest)" "$(m Werk 'zwei()I')"

# --- A1 bis A4, A6, A7 ------------------------------------------------------------------------------------------------
lauf "$basis" "$arbeit/hin" TrennungEinsTest TrennungZweiTest AbbruchTest InitEinsTest InitZweiTest LazyEinsTest \
	LazyZweiTest FadenTest FadenLangTest FadenDanachTest VorNachTest
# Arbeit nach dem Ende der letzten Testklasse zaehlt fuer jede.
lauf "$basis" "$arbeit/danach" DanachTest
hat "A1 danach" "$arbeit/danach/jvm-1/einmalig.tsv" "$(m Werk 'danach()V')"
ohne "A1 danach" "$(k "$arbeit/danach/jvm-1" DanachTest)" "$(m Werk 'danach()V')"
lauf "$basis" "$arbeit/her" LazyZweiTest LazyEinsTest InitZweiTest InitEinsTest
for lauf in hin her; do
	a="$arbeit/$lauf/jvm-1"
	hat A3 "$a/init.tsv" "$(m InitHilfe 'mittelbar()I')"
	hat A3 "$a/init.tsv" "$(m Init 'bauen()[I')"
	for name in objekt companion datei; do hat A4 "$a/init.tsv" "$(m Bau "$name()I")"; done
	hat A4 "$a/init.tsv" "$(m Farbe "values()[L$V/Farbe;")"
done
a="$arbeit/hin/jvm-1"
hat A1 "$(k "$a" TrennungEinsTest)" "$(m Werk 'eins()I')"
ohne A1 "$(k "$a" TrennungEinsTest)" "$(m Werk 'zwei()I')"
hat A1 "$(k "$a" TrennungZweiTest)" "$(m Werk 'zwei()I')"
ohne A1 "$(k "$a" TrennungZweiTest)" "$(m Werk 'eins()I')"
hat A2 "$(k "$a" AbbruchTest)" "$(m Werk 'wirft()V')"
hat A6 "$(k "$a" FadenTest)" "$(m Werk 'imFaden()V')"
hat A6 "$(k "$a" FadenLangTest)" "$(m Werk 'spaet()V')"
hat A6 "$(k "$a" FadenDanachTest)" "$(m Werk 'spaet()V')"
ohne A6 "$(k "$a" VorNachTest)" "$(m Werk 'spaet()V')"
for name in vorAlle nachAlle innen; do
	hat A7 "$(k "$a" VorNachTest)" "$(m Werk "$name()V")"
	ohne A7 "$a/einmalig.tsv" "$(m Werk "$name()V")"
done
ist A7 "$(find "$a" -name "klasse-*Innen*" | wc -l)" 0

# --- Auswertung: Werkzeuge der Zellen ab hier -------------------------------------------------------------------------
haupt() { "$java_home/bin/java" -cp "$arbeit/werkzeug:$asm_archive" openiam.aufzeichnung.Hauptprogramm "$@"; }
compose() { [ -f "$1/projekt/src/integration/compose.yaml" ] && echo "$1/projekt/src/integration/compose.yaml" || echo -; }
# stand <baum>: <baum>.stand
stand() {
	printf '%s' "$(cat "$1.pfad"):$junit_archive:$kotlin_lib:$kotlin_reflect:${BIBLIOTHEKEN:-$1/.cache-gradle/fremd-1.0.jar:$1/.cache-gradle/leer-1.0.jar}" \
		>"$1.standpfad"
	haupt stand "$1" "$1.standpfad" "$(compose "$1")" "$1.stand" || die "stand $1 scheitert"
}
# abschliessen <baum> <ablage>
abschliessen() { haupt abschliessen "$2" "$1" "$(compose "$1")" "${EINMALIG:-$arbeit/einmalig.tsv}" probe 0 sauber PASS || die "abschliessen $2 scheitert"; }
# vorschau <ziel> <aufzeichnung> <stand-vorher> <stand-nachher> [<neue aufzeichnung>]: Ausgabe in <ziel>.aus, Exit in $rc
: >"$arbeit/keine.tsv"
AUSNAHMEN="$arbeit/keine.tsv"
vorschau() {
	rc=0
	haupt vorschau "$2" "$3" "$4" "${5:--}" "$AUSNAHMEN" "$arbeit/planung" "$1" >"$1.aus" 2>&1 || rc=$?
}
# gruende <ziel> <klasse>: die Kennungen der Klasse, durch Leerzeichen; `-`, wenn sie uebernommen waere.
gruende() { awk -F '\t' -v k="$P.$2" '$1 == k { print $2 }' "$1/vorschau.tsv" | LC_ALL=C sort -u | paste -sd' '; }
# betroffen <ziel>: die Klassen, die laufen, ohne Paket und Endung Test.
betroffen() { awk -F '\t' -v p="$P." '$2 != "-" { sub(p, "", $1); sub(/Test$/, "", $1); print $1 }' "$1/vorschau.tsv" | LC_ALL=C sort -u | paste -sd' '; }
# kopie <von> <nach>: ein Baum mit eigenem Klassenpfad, ohne neue Uebersetzung.
kopie() {
	cp -r "$1" "$2"
	sed "s|$1/|$2/|g" "$1.pfad" >"$2.pfad"
}

# --- A8, A9, A16, B3, B8 (Namen): zwei uebersetzte Staende gegen eine Aufzeichnung --------------------------------------
anders="$arbeit/anders" j="projekt/src/test/java/$V" r=projekt/src/test/resources
mkdir "$anders" && cp -r "$basis/." "$anders/"
ersetzen() { grep -q -- "$2" "$anders/$1" || die "Muster '$2' fehlt in $1"; sed -i "s/$2/$3/" "$anders/$1"; }
ersetzen "$j/Rumpf.java" 'return 1;' 'return 2;'
ersetzen "$j/Konst.java" 'WERT = 1' 'WERT = 2'
ersetzen projekt/src/test/kotlin/Inline.kt 'Int = 11' 'Int = 12'
ersetzen "$j/AufbauFeld.java" 'int a;' 'int a; int b;'
ersetzen "$j/AufbauOber.java" OberEins OberZwei
ersetzen "$j/AufbauSignatur.java" 'int a' 'long a'
ersetzen "$j/AufbauAnnotation.java" 'wert = 1' 'wert = 2'
ersetzen "$j/AufbauZugriff.java" 'int a;' 'private int a;'
ersetzen "$j/AufbauSchnittstelle.java" 'Schnittstelle {' 'Schnittstelle implements java.io.Serializable {'
ersetzen "$j/Unter.java" '^}' '    int wert() { return 2; } }'
ersetzen "$j/Gespiegelt.java" 'a = 1;' 'a = 1; int b;'
ersetzen "$j/K3.java" '^}' '    int neu; }'
ersetzen "$j/SucheFeld.java" 'int wert;' 'int wert; static int neu;'
ersetzen "$j/SucheOber.java" 'int geerbt;' 'int geerbt; static int neu;'
ersetzen "$j/SucheMerkmal.java" 'Merkmal {' 'Merkmal extends java.io.Serializable {'
for name in SucheLiteral SucheName SucheFremd SucheAussen SucheUmgebend; do ersetzen "$j/$name.java" 'int a;' 'int a; int b;'; done
ersetzen "$j/NeueMethodeTest.java" '^}' '    @Test void neu() { } }'
ersetzen "$j/JeH.java" 'return 3;' 'return 4;'
ersetzen "$j/JeImpl.java" 'return 1;' 'return 2;'
ersetzen "$j/Eintrag.java" 'wert = 5' 'wert = 6'
ersetzen "$j/Starter.java" 'return 5;' 'return 6;'
ersetzen projekt/src/test/kotlin/JeB.kt 'Bau.hashCode()' 'Bau.hashCode() + 1'
ersetzen "$j/NameZiel.java" 'a = 1;' 'a = 2;'
ersetzen "$j/DienstAnbieter.java" 'return 1;' 'return 2;'
ersetzen "$j/NeueInnereTest.java" '^}' '    @Nested class Neu { @Test void neu() { } } }'
ersetzen "$j/GemerktHilfe.java" 'return 3;' 'return 4;'
ersetzen "$j/BehaltenHilfe.java" 'return 3;' 'return 4;'
for name in VorbFeld VorbInnen VorbGeholt VorbSpaet GegBib; do ersetzen "$j/$name.java" 'int a;' 'int a; int b;'; done
ersetzen "$j/VorbRechnen.java" 'return 1;' 'return 2;'
printf 'package %s;\n\nclass Spaeter {\n}\n' "$P" >"$anders/$j/Spaeter.java"
echo anders >"$anders/$r/probe/eins.txt"
echo neu >"$anders/$r/probe/spaeter.txt"
uebersetzen "$anders"
stand "$basis"
stand "$anders"
still=(TrennungEinsTest RumpfTest RumpfGleichTest KonstTest InlineTest AufbauFeldTest AufbauOberTest AufbauSignaturTest
	AufbauAnnotationTest AufbauZugriffTest AufbauSchnittstelleTest UeberschreiberTest SpiegelLiteralTest SpiegelNameTest
	KetteTest MetadatenTest RessourceEinsTest RessourceZweiTest RessourceFehltTest NameFehltTest AngebotTest)
lauf "$basis" "$arbeit/still" "${still[@]}"
ist A8 "$rc" 0
abschliessen "$basis" "$arbeit/still"
vorschau "$arbeit/v-anders" "$arbeit/still" "$basis.stand" "$anders.stand"
v="$arbeit/v-anders"
ist A8 "$rc" 0
ist A8 "$(gruende "$v" RumpfTest)" METHODE
hat A8 "$v/vorschau.tsv" "$P.RumpfTest	METHODE	$P.Rumpf.geaendert()I geändert	-"
ist A8 "$(gruende "$v" RumpfGleichTest)" -
ist A8 "$(gruende "$v" KonstTest)" METHODE
hat A8 "$v/vorschau.tsv" "$P.KonstTest	METHODE	$P.KonstNutzer.lesen()I geändert	-"
ist A8 "$(gruende "$v" InlineTest)" METHODE
hat A8 "$v/vorschau.tsv" "$P.InlineTest	METHODE	$P.InlineNutzer.lesen()I geändert	-"
for name in Feld Signatur Annotation Zugriff Schnittstelle; do ist "A9 $name" "$(gruende "$v" "Aufbau${name}Test")" AUFBAU; done
ist "A9 Ober" "$(gruende "$v" AufbauOberTest)" "AUFBAU METHODE"
hat "A9 Feld" "$v/vorschau.tsv" "$P.AufbauFeldTest	AUFBAU	$P.AufbauFeld: mit Feld b I 0	-"
hat "A9 Ober" "$v/vorschau.tsv" "$P.AufbauOberTest	AUFBAU	$P.AufbauOber: ohne Oberklasse $V/OberEins; mit Oberklasse $V/OberZwei	-"
ist A9 "$(gruende "$v" UeberschreiberTest)" AUFBAU
ist A9 "$(gruende "$v" SpiegelLiteralTest)" AUFBAU
ist A9 "$(gruende "$v" SpiegelNameTest)" AUFBAU
ist A16 "$(gruende "$v" KetteTest)" AUFBAU
ist A16 "$(gruende "$v" MetadatenTest)" -
ist B3 "$(gruende "$v" RessourceEinsTest)" RESSOURCE
hat B3 "$v/vorschau.tsv" "$P.RessourceEinsTest	RESSOURCE	probe/eins.txt geändert	$r/probe/eins.txt"
ist B3 "$(gruende "$v" RessourceZweiTest)" -
ist B3 "$(gruende "$v" RessourceFehltTest)" RESSOURCE
ist B8 "$(gruende "$v" NameFehltTest)" AUFBAU
hat B8 "$v/vorschau.tsv" "$P.NameFehltTest	AUFBAU	$P.Spaeter angelegt	-"
ist B5 "$(gruende "$v" TrennungEinsTest)" -
hat B5 "$v.aus" "$P.TrennungEinsTest wäre übernommen"
lauf "$basis" "$arbeit/spiegel" SpiegelNameTest SpiegelLiteralTest
abschliessen "$basis" "$arbeit/spiegel"
vorschau "$arbeit/v-spiegel" "$arbeit/spiegel" "$basis.stand" "$anders.stand"
ist "A9 umgekehrt" "$(betroffen "$arbeit/v-spiegel")" "SpiegelLiteral SpiegelName"

# Eine Klasse, die schon die Suche nach Testklassen lud, zaehlt bei jeder Testklasse, die sie benutzt, auch ohne eine
# ihrer Methoden auszufuehren: statisches Feld, geerbtes Feld, Schnittstelle, Literal, Name, innere Klasse.
lauf "$basis" "$arbeit/suche" SucheLaderTest SucheFeldTest SucheErbeTest SucheMerkmalTest SucheLiteralTest SucheNameTest \
	SucheInnereTest SucheAeussereTest NeueInnereTest NeueMethodeTest \
	TrennungEinsTest
ist "A19" "$rc" 0
for name in Feld Ober Erbe Merkmal Literal 'Aussen$Innen' Umgebend; do
	hat "A19" "$arbeit/suche/jvm-1/einmalig.tsv" "c	$V/Suche$name	suche"
done
ist "A19" "$(grep -c "$V/Suche[^	]*()V" "$arbeit/suche/jvm-1/"*.tsv | grep -v ':0$' | grep -vc 'klasse-')" 0
abschliessen "$basis" "$arbeit/suche"
v="$arbeit/v-suche"
vorschau "$v" "$arbeit/suche" "$basis.stand" "$anders.stand"
for name in Feld Erbe Merkmal Literal Name Innere Aeussere; do ist "A19 $name" "$(gruende "$v" "Suche${name}Test")" AUFBAU; done
hat "A19 Erbe" "$v/vorschau.tsv" "$P.SucheErbeTest	AUFBAU	$P.SucheOber: mit Feld neu I 8	-"
ist "A19 neue innere Klasse" "$(gruende "$v" NeueInnereTest)" AUFBAU
ist "A19 neue Testmethode" "$(gruende "$v" NeueMethodeTest)" AUFBAU
ist "A19 unbenutzt" "$(gruende "$v" TrennungEinsTest)" -
# Sucht im Lauf eine fremde Bibliothek die Klasse, oder findet die Suche einen Namen nicht, zaehlt es fuer jede.
lauf "$basis" "$arbeit/suche-fremd" SucheLaderFremdTest SucheFremdTest TrennungEinsTest
abschliessen "$basis" "$arbeit/suche-fremd"
vorschau "$arbeit/v-suche-fremd" "$arbeit/suche-fremd" "$basis.stand" "$anders.stand"
ist "A19 Bibliothek" "$(betroffen "$arbeit/v-suche-fremd")" "SucheFremd SucheLaderFremd TrennungEins"
ARGUMENTE=("-Dprobe.vorab=$P.Spaeter")
lauf "$basis" "$arbeit/vorab" TrennungEinsTest
ARGUMENTE=()
abschliessen "$basis" "$arbeit/vorab"
vorschau "$arbeit/v-vorab" "$arbeit/vorab" "$basis.stand" "$anders.stand"
hat "A19 vergeblich" "$arbeit/v-vorab/vorschau.tsv" "$P.TrennungEinsTest	AUFBAU	$P.Spaeter angelegt	-"
v="$arbeit/v-anders"

# --- Vorbereitung einer Testklasse durch JUnit --------------------------------------------------------------------------
# vorbereitung <name> <betroffen> <klasse>...: Ablage <name> gegen den Stand anders; betroffen sind genau diese Klassen.
vorbereitung() {
	local name="$1" soll="$2"
	shift 2
	lauf "$basis" "$arbeit/vb-$name" "$@"
	ist "Vorbereitung $name" "$rc" 0
	abschliessen "$basis" "$arbeit/vb-$name"
	vorschau "$arbeit/v-vb-$name" "$arbeit/vb-$name" "$basis.stand" "$anders.stand"
	ist "Vorbereitung $name" "$(betroffen "$arbeit/v-vb-$name")" "$soll"
}
# Den Feldtyp laedt JUnit vor dem Beginn der ersten Testklasse, die ihn nennt, und danach nicht erneut.
vorbereitung Feld-hin "VorbBreit VorbBreitZwei" VorbSchmalTest VorbBreitTest VorbBreitZweiTest TrennungEinsTest
hat "Vorbereitung Feld" "$(k "$arbeit/vb-Feld-hin/jvm-1" VorbBreitTest)" "c	$V/VorbFeld"
hat "Vorbereitung Feld" "$(k "$arbeit/vb-Feld-hin/jvm-1" VorbBreitTest)" "n	$V/VorbFeld	gefunden"
ist "Vorbereitung Feld einmalig" "$(grep -c "$V/VorbFeld" "$arbeit/vb-Feld-hin/jvm-1/einmalig.tsv")" 0
vorbereitung Feld-her "VorbBreit VorbBreitZwei" VorbBreitZweiTest VorbBreitTest VorbSchmalTest
# Geschachtelt, auch allein gewaehlt; mit Filter laedt niemand den Feldtyp der ausgelassenen Testklasse.
vorbereitung Innen-hin VorbAussen VorbAussenTest VorbSchmalTest
vorbereitung Innen-her VorbAussen VorbSchmalTest VorbAussenTest
vorbereitung Innen-allein VorbAussen 'VorbAussenTest$Innen' VorbSchmalTest
ARGUMENTE=(-Dprobe.ohne=VorbBreitTest)
vorbereitung Filter VorbBreitZwei VorbBreitTest VorbSchmalTest VorbBreitZweiTest
ARGUMENTE=()
# Setzt Code bei der Vorbereitung Zustand, zaehlt er fuer jede, auch fuer die Testklasse, die ihn allein liest.
for name in Statik Gebaut; do
	vorbereitung "$name-hin" "$(printf '%s\n' VorbLiest VorbSchmal "Vorb$name" | LC_ALL=C sort | paste -sd' ')" "Vorb${name}Test" VorbLiestTest VorbSchmalTest
	vorbereitung "$name-her" "$(printf '%s\n' VorbLiest VorbSchmal "Vorb$name" | LC_ALL=C sort | paste -sd' ')" VorbSchmalTest VorbLiestTest "Vorb${name}Test"
done
hat "Vorbereitung Statik" "$arbeit/v-vb-Statik-hin/vorschau.tsv" "$P.VorbLiestTest	METHODE	$P.VorbRechnen.statisch()I geändert	-"
hat "Vorbereitung Gebaut" "$arbeit/v-vb-Gebaut-hin/vorschau.tsv" "$P.VorbLiestTest	METHODE	$P.VorbRechnen.gebaut()I geändert	-"
hat "Vorbereitung Gebaut Name" "$arbeit/v-vb-Gebaut-hin/vorschau.tsv" "$P.VorbLiestTest	AUFBAU	$P.VorbGeholt: mit Feld b I 0	-"
hat "Vorbereitung Gebaut Grund" "$arbeit/vb-Gebaut-hin/jvm-1/einmalig.tsv" "c	$V/VorbGeholt	Bibliothek"
hat "Vorbereitung Gebaut Grund" "$arbeit/vb-Gebaut-hin/jvm-1/einmalig.tsv" "c	$V/VorbZustand	Projektcode oder Bibliothek zwischen Testklassen"
# Laedt eine Bibliothek ueber die Hilfsklassen von JUnit, behaelt sie die Klasse womoeglich fuer jede weitere Testklasse,
# gleich ob JUnit sie vor deren Beginn baut oder in der laufenden ruft. VorbSchmalTest steht fuer jede weitere.
for name in konstruktor beforeAll; do
	ARGUMENTE=("-Dprobe.halter=$name")
	vorbereitung "Bibliothek-$name-hin" "GegBibEins GegBibZwei VorbSchmal" GegBibEinsTest GegBibZweiTest VorbSchmalTest
	vorbereitung "Bibliothek-$name-her" "GegBibEins GegBibZwei VorbSchmal" VorbSchmalTest GegBibZweiTest GegBibEinsTest
	hat "Vorbereitung Bibliothek $name" "$arbeit/vb-Bibliothek-$name-hin/jvm-1/einmalig.tsv" "n	$V/GegBib	gefunden	Bibliothek"
done
ARGUMENTE=()
# Vor den Testklassen: Zustand aus einer Initialisierung und eine Erweiterung fuer den ganzen Lauf.
ARGUMENTE=("-Dprobe.vorab=$P.VorbStatik")
vorbereitung vorab "VorbLiest VorbSchmal" VorbLiestTest VorbSchmalTest
ARGUMENTE=(-Djunit.jupiter.extensions.autodetection.enabled=true)
vorbereitung Erkennung "" VorbSchmalTest TrennungEinsTest
hat "Vorbereitung Erkennung" "$arbeit/vb-Erkennung/jvm-1/einmalig.tsv" "c	$V/VorbAutomatik	Bibliothek"
# Folgt keine Testklasse mehr, zaehlt es fuer jede.
ARGUMENTE=("-Dprobe.danach=$P.VorbSpaet")
vorbereitung danach "TrennungEins VorbSchmal" VorbSchmalTest TrennungEinsTest
hat "Vorbereitung danach" "$arbeit/vb-danach/jvm-1/einmalig.tsv" "c	$V/VorbSpaet	keine Testklasse danach"
# Sucht JUnit in einer Testklasse: Gefunden zaehlt es zu ihr, vergeblich fuer jede.
ARGUMENTE=("-Dprobe.innen=$P.Spaeter")
vorbereitung vergeblich "TrennungEins VorbSchmal" VorbSchmalTest TrennungEinsTest
hat "Vorbereitung vergeblich" "$arbeit/vb-vergeblich/jvm-1/einmalig.tsv" "n	$V/Spaeter	fehlt	von JUnit vergeblich gesucht"
ARGUMENTE=()
v="$arbeit/v-anders"

# --- A20 bis A22: Initialisierung je Klasse ---------------------------------------------------------------------------
# Wer JeK oder JeL benutzt, braucht JeH.rechnen() aus der Initialisierung, gleich welche Testklasse sie ausloeste.
je=(JeMethodeTest JeFeldTest JeStufeTest JeErbeTest JeErbeFeldTest JeInnenTest JeSchnittstelleTest JeLazyTest JeKeineTest)
lauf "$basis" "$arbeit/je-hin" "${je[@]}"
lauf "$basis" "$arbeit/je-her" JeKeineTest JeLazyTest JeSchnittstelleTest JeInnenTest JeErbeFeldTest JeErbeTest JeStufeTest JeFeldTest JeMethodeTest
awk -F '\t' -v OFS='\t' '$1 == "m" { $4 = "neu" } { print }' "$basis.stand" >"$arbeit/alle-neu.stand"
for lauf in hin her; do
	abschliessen "$basis" "$arbeit/je-$lauf"
	vorschau "$arbeit/v-je-$lauf" "$arbeit/je-$lauf" "$basis.stand" "$anders.stand"
	for name in "${je[@]}"; do
		soll="METHODE	$P.JeH.rechnen()I geändert"
		[ "$name" != JeKeineTest ] || soll="-	wäre übernommen"
		[ "$name" != JeSchnittstelleTest ] || soll="METHODE	$P.JeImpl.rechnen()I geändert"
		ist "A20 ${name%Test} $lauf" "$(awk -F '\t' -v OFS='\t' -v k="$P.$name" '$1 == k { print $2, $3 }' "$arbeit/v-je-$lauf/vorschau.tsv")" "$soll"
	done
	vorschau "$arbeit/v-alle-$lauf" "$arbeit/je-$lauf" "$basis.stand" "$arbeit/alle-neu.stand"
done
for name in "${je[@]}"; do
	lauf "$basis" "$arbeit/allein-$name" "$name"
	a="$arbeit/allein-$name/jvm-1"
	cat "$a/init.tsv" "$a/einmalig.tsv" "$(k "$a" "$name")" |
		awk -F '\t' '$1 == "m" { gsub("/", ".", $2); print $2 "." $3 " geändert" }' | LC_ALL=C sort -u >"$arbeit/allein-$name.methoden"
	[ -s "$arbeit/allein-$name.methoden" ] || fehlt "A22 ${name%Test}" "Methoden"
	for lauf in hin her; do
		ist "A22 ${name%Test} $lauf" "$(awk -F '\t' -v k="$P.$name" '$1 == k && $2 == "METHODE" { print $3 }' "$arbeit/v-alle-$lauf/vorschau.tsv" |
			LC_ALL=C sort -u | LC_ALL=C comm -13 - "$arbeit/allein-$name.methoden" | paste -sd' ')" ""
	done
done
# init_alle <zelle> <klasse> <grund> <gegenstand>: was <klasse> in ihrer Initialisierung sucht, trifft auch eine unbeteiligte.
init_alle() {
	lauf "$basis" "$arbeit/i-$2" "$2" TrennungEinsTest
	abschliessen "$basis" "$arbeit/i-$2"
	vorschau "$arbeit/v-i-$2" "$arbeit/i-$2" "$basis.stand" "$anders.stand"
	for name in "$2" TrennungEinsTest; do
		ist "$1 $name" "$(awk -F '\t' -v k="$P.$name" '$1 == k { print $2, $3 }' "$arbeit/v-i-$2/vorschau.tsv")" "$3 $4 geändert"
	done
}
init_alle A21 NameInitTest METHODE "$P.NameZiel.<init>()V"
init_alle "A21 Dienst" DienstInitTest METHODE "$P.DienstAnbieter.wert()I"
init_alle "A21 Ressource" RessourceInitTest RESSOURCE probe/eins.txt
init_alle "A21 Kotlin" KotlinInitTest METHODE "$P.NameZiel.<init>()V"
lauf "$basis" "$arbeit/i-kind" KindInitTest TrennungEinsTest
ist "A21 Kind" "$rc" 0
hat "A21 Kind" "$arbeit/i-kind/jvm-1/einmalig.tsv" "$(m Kind 'regulaer()V')"
for name in LadenInit UrlLadenInit; do
	lauf "$basis" "$arbeit/laden-$name" "${name}Test"
	rc=0
	AUS="$(haupt abschliessen "$arbeit/laden-$name" "$basis" - "$arbeit/einmalig.tsv" probe 0 sauber PASS 2>&1)" || rc=$?
	ist "A21 loadClass $name" "$rc $(grep -cF "$P.$name.<clinit>()V ruft ClassLoader.loadClass in init" <<<"$AUS")" "2 1"
done
# Ein Name, den die JVM in einer Initialisierung vergeblich sucht, zaehlt fuer jede.
weg="$arbeit/weg"
kopie "$basis" "$weg"
rm "$weg/projekt/build/classes/java/test/$V/WegZiel.class"
lauf "$weg" "$arbeit/i-weg" WegInitTest TrennungEinsTest
ist "A21 vergeblich" "$rc" 0
abschliessen "$weg" "$arbeit/i-weg"
stand "$weg"
vorschau "$arbeit/v-i-weg" "$arbeit/i-weg" "$weg.stand" "$basis.stand"
hat "A21 vergeblich" "$arbeit/v-i-weg/vorschau.tsv" "$P.TrennungEinsTest	AUFBAU	$P.WegZiel angelegt	-"

# Eine Testklasse, die eine Methode erst selbst ruft und dann eine Initialisierung ausloest, die sie ebenfalls ruft.
lauf "$basis" "$arbeit/gemerkt" GemerktEinsTest GemerktZweiTest TrennungEinsTest
abschliessen "$basis" "$arbeit/gemerkt"
hat "A3 vorher gerufen" "$arbeit/gemerkt/jvm-1/init.tsv" "$(m GemerktHilfe 'rechnen()I')"
vorschau "$arbeit/v-gemerkt" "$arbeit/gemerkt" "$basis.stand" "$anders.stand"
ist "A3 vorher gerufen" "$(betroffen "$arbeit/v-gemerkt")" "GemerktEins GemerktZwei"

# --- A23, A24: die Liste einmaliger Arbeit an und in einer Initialisierung ----------------------------------------------
# liste <zelle> <gegenstand> <klasse>...: der geaenderte Rumpf trifft jede der Klassen, in beiden Reihenfolgen.
liste() {
	local zelle="$1" gegenstand="$2" name lauf
	shift 2
	for lauf in "$1 $2" "$2 $1"; do
		rm -rf "$arbeit/liste" "$arbeit/v-liste"
		# shellcheck disable=SC2086 # zwei Klassennamen
		lauf "$basis" "$arbeit/liste" $lauf
		abschliessen "$basis" "$arbeit/liste"
		vorschau "$arbeit/v-liste" "$arbeit/liste" "$basis.stand" "$anders.stand"
		for name in "$@"; do hat "$zelle" "$arbeit/v-liste/vorschau.tsv" "$P.$name	METHODE	$gegenstand geändert	-"; done
	done
}
liste A23 "$P.Eintrag.<clinit>()V" EintragAusloeserTest EintragLeserTest
liste A24 "$P.Starter.starten()I" StartInitTest TrennungEinsTest
liste "A24 lazy" "$P.GelistetB.wert_delegate\$lambda\$0()I" LazyGelistetTest TrennungEinsTest
# Abschnitt initialisierung: Der behaltene Wert zaehlt fuer beide Benutzer, in jeder Reihenfolge, und fuer sonst keine.
liste "A24 behalten" "$P.BehaltenHilfe.rechnen()I" BehaltenEinsTest BehaltenZweiTest
lauf "$basis" "$arbeit/behalten" BehaltenEinsTest BehaltenZweiTest TrennungEinsTest
abschliessen "$basis" "$arbeit/behalten"
vorschau "$arbeit/v-behalten" "$arbeit/behalten" "$basis.stand" "$anders.stand"
ist "A24 behalten allein" "$(grep -F BehaltenHilfe "$arbeit/v-behalten/vorschau.tsv" | cut -f1 | sort | paste -sd' ')" \
	"$P.BehaltenEinsTest $P.BehaltenZweiTest"
printf '%s\n' "$P.Eintrag	<clinit>	komposition	projekt	Probe" >"$arbeit/einmalig-name.tsv"
cp "$arbeit/einmalig.tsv" "$arbeit/einmalig.merk"
cp "$arbeit/einmalig-name.tsv" "$arbeit/einmalig.tsv"
lauf "$basis" "$arbeit/liste-name" EintragAusloeserTest
cp "$arbeit/einmalig.merk" "$arbeit/einmalig.tsv"
ist "A24 Name" "$(grep -c "Eintrag	.*<clinit> ist eine Initialisierung und trägt keinen Namen" "$arbeit/liste-name/jvm-1/gemeinsam.tsv")" 1

# Leerzeilen und kotlin.Metadata: je ein eigener Stand.
leer="$arbeit/leer"
mkdir "$leer" && cp -r "$basis/." "$leer/"
find "$leer/projekt/src/test" \( -name '*.java' -o -name '*.kt' \) -exec sed -i '1s/$/\n\n/' {} +
uebersetzen "$leer"
stand "$leer"
ist "A8 Leerzeile" "$(diff <(grep -v '^c' "$basis.stand") <(grep -v '^c' "$leer.stand") | wc -l)" 0
ist "A8 Leerzeile wirkt" "$(diff <(grep '^c' "$basis.stand") <(grep '^c' "$leer.stand") | grep -c '^<' | awk '{ print ($1 > 0) }')" 1
vorschau "$arbeit/v-leer" "$arbeit/still" "$basis.stand" "$leer.stand"
ist "A8 Leerzeile" "$(betroffen "$arbeit/v-leer")" ""
meta="$arbeit/meta"
mkdir "$meta" && cp -r "$basis/." "$meta/"
sed -i 's/List<String>/List<String?>/' "$meta/projekt/src/test/kotlin/Metadaten.kt"
uebersetzen "$meta"
stand "$meta"
vorschau "$arbeit/v-meta" "$arbeit/still" "$basis.stand" "$meta.stand"
ist "A16 Metadaten" "$(betroffen "$arbeit/v-meta")" ""
lauf "$basis" "$arbeit/reflexion" ReflexionTest MetadatenTest TrennungEinsTest
ist A16 "$rc" 0
abschliessen "$basis" "$arbeit/reflexion"
vorschau "$arbeit/v-reflexion" "$arbeit/reflexion" "$basis.stand" "$meta.stand"
ist "A16 Metadaten mit Reflexion" "$(betroffen "$arbeit/v-reflexion")" "Metadaten Reflexion"

# --- B3, B8: Diensteintraege der Projekte -----------------------------------------------------------------------------
for name in META-INF/services/org.junit.platform.launcher.LauncherSessionListener junit-platform.properties \
	"META-INF/services/$P.AngebotTest\$Angebot"; do
	dienst="$arbeit/dienst-${name##*/}"
	kopie "$basis" "$dienst"
	for ort in "$r" projekt/build/resources/test; do
		mkdir -p "$dienst/$ort/$(dirname "$name")"
		echo '#' >"$dienst/$ort/$name"
	done
	stand "$dienst"
	vorschau "$dienst.v" "$arbeit/still" "$basis.stand" "$dienst.stand"
	ist "B3 ${name##*/}" "$(cut -f2- "$dienst.v/vorschau.tsv" | sort -u)" "RESSOURCE	$name angelegt	$r/$name"
	ist "B3 ${name##*/}" "$(wc -l <"$dienst.v/vorschau.tsv")" "${#still[@]}"
done

# --- B8: Dateien ------------------------------------------------------------------------------------------------------
lauf "$basis" "$arbeit/dateien" DateiStromTest DateiKanalTest DateiRafTest DateiScannerTest DateiXmlTest \
	DateiListeTest DateiStromlisteTest DateiVariableTest DateiKeineTest DateiBauTest
ist B8 "$rc" 0
abschliessen "$basis" "$arbeit/dateien"
vorschau "$arbeit/v-dateien" "$arbeit/dateien" "$basis.stand" "$basis.stand"
for name in Strom Kanal Raf Scanner Xml Liste Stromliste Variable; do
	hat "B8 $name" "$arbeit/v-dateien/vorschau.tsv" \
		"$P.Datei${name}Test	DATEI	liest projekt/dateien/${name,,}	projekt/dateien/${name,,}"
done
ist "B8 Keine" "$(gruende "$arbeit/v-dateien" DateiKeineTest)" -
for name in projekt/build/ausgabe .cache-gradle/daneben; do
	hat "B8 Bau" "$arbeit/v-dateien/vorschau.tsv" "$P.DateiBauTest	DATEI	liest $name	$name"
done
ist "B8 je eine" "$(grep -c DATEI "$arbeit/v-dateien/vorschau.tsv")" 10
lauf "$basis" "$arbeit/bibliothek" DateiBibliothekTest TrennungEinsTest
abschliessen "$basis" "$arbeit/bibliothek"
vorschau "$arbeit/v-bibliothek" "$arbeit/bibliothek" "$basis.stand" "$basis.stand"
ist "B8 Bibliothek" "$(cut -f2,3 "$arbeit/v-bibliothek/vorschau.tsv" | sort | uniq -c | sed 's/^ *//')" \
	"2 DATEI	liest projekt/dateien/bibliothek"

# --- A12, B2: gemeinsame Eingaenge ------------------------------------------------------------------------------------
paar=(EinrichtungTest UmgebungTest TrennungEinsTest)
export PROBE_WERT=eins
# umfeld <baum> <ablage>: Lauf der drei Klassen, abgeschlossen.
umfeld() {
	lauf "$1" "$2" "${paar[@]}"
	[ "$rc" -eq 0 ] || fehlt B2 "Lauf $2 rot"
	abschliessen "$1" "$2"
}
ARGUMENTE=(-Dopeniam.integration.composeProjekt=lauf-eins)
umfeld "$basis" "$arbeit/u-alt"
ort="$arbeit/anderer/ort/basis"
mkdir -p "${ort%/*}"
kopie "$basis" "$ort"
ARGUMENTE=(-Dopeniam.integration.composeProjekt=lauf-zwei)
cp -r "$werte" "$arbeit/temp/andere"
werte="$arbeit/temp/andere"
echo 2 >"$werte/port"
umfeld "$ort" "$arbeit/anderer/u-ort"
ist A12 "$(diff -r "$arbeit/u-alt" "$arbeit/anderer/u-ort" -x klassenpfad -x 'konfiguration*' -x laufzeit.tsv -x kopf)" ""
ist A12 "$(diff <(grep -v laufzeit "$arbeit/u-alt/kopf") <(grep -v laufzeit "$arbeit/anderer/u-ort/kopf"))" ""
hat A12 "$arbeit/u-alt/jvm-1/gemeinsam.tsv" \
	"EINRICHTUNG	$V/Einrichtung.java	$arbeit/werkzeuge/docker compose -p <compose-projekt> -f <wurzel>/projekt/src/integration/compose.yaml --env-file <tmp>/einrichtung -e KENNWORT=#$(grep -ho 'KENNWORT=#[0-9a-f]*' "$arbeit/u-alt/jvm-1/gemeinsam.tsv" | cut -d'#' -f2) up 127.0.0.1:<port>"
ARGUMENTE=(-Dopeniam.integration.composeProjekt=lauf-eins)
# gemeinsam <name> <baum> <grund> <gegenstand> <datei>: ein neuer Lauf in <baum> trifft alle drei mit genau dieser Angabe.
gemeinsam() {
	umfeld "$2" "$arbeit/u-$1"
	vorschau "$arbeit/v-$1" "$arbeit/u-alt" "$arbeit/u-alt/stand.tsv" "$arbeit/u-$1/stand.tsv" "$arbeit/u-$1"
	ist "B2 $1" "$(cut -f2- "$arbeit/v-$1/vorschau.tsv" | sort -u)" "$3	$4	$5"
	ist "B2 $1" "$(betroffen "$arbeit/v-$1")" "Einrichtung TrennungEins Umgebung"
}
ohne_datei="(Aufruf; keine Datei des Build-Rahmens geändert)"
gleich="$arbeit/gleich"
kopie "$basis" "$gleich"
echo zwei >"$gleich/tools/repo/gradle.sh"
umfeld "$gleich" "$arbeit/u-gleich"
vorschau "$arbeit/v-gleich" "$arbeit/u-alt" "$arbeit/u-alt/stand.tsv" "$arbeit/u-gleich/stand.tsv" "$arbeit/u-gleich"
ist "B2 ohne Wirkung" "$(betroffen "$arbeit/v-gleich")" ""
digest="$arbeit/digest"
kopie "$basis" "$digest"
sed -i 's/sha256:1/sha256:2/' "$digest/projekt/src/integration/compose.yaml"
gemeinsam digest "$digest" DIENST "datenbank Image: postgres@sha256:$(printf 1%.0s {1..64}) -> postgres@sha256:2$(printf 1%.0s {1..63})" \
	projekt/src/integration/compose.yaml
conf="$arbeit/conf"
kopie "$basis" "$conf"
echo aus >"$conf/projekt/src/integration/einstellung/postgres.conf"
gemeinsam conf "$conf" DIENST "(Datei) Inhalt: $(echo an | sha256sum | cut -c1-64) -> $(echo aus | sha256sum | cut -c1-64)" \
	projekt/src/integration/einstellung/postgres.conf
ARGUMENTE+=(-Xmx300m)
gemeinsam argument "$gleich" JVM "Argument -Xmx300m: neu" tools/repo/gradle.sh
ARGUMENTE=("${ARGUMENTE[0]}" -Dprobe.eigen=a)
gemeinsam eigenschaft "$basis" JVM "Systemeigenschaft probe.eigen: neu" "$ohne_datei"
ARGUMENTE=("${ARGUMENTE[0]}")
echo down >"$werte/einrichtung"
umfeld "$basis" "$arbeit/u-einrichtung"
echo up >"$werte/einrichtung"
vorschau "$arbeit/v-einrichtung" "$arbeit/u-alt" "$arbeit/u-alt/stand.tsv" "$arbeit/u-einrichtung/stand.tsv" "$arbeit/u-einrichtung"
ist "B2 Einrichtung" "$(cut -f2,4 "$arbeit/v-einrichtung/vorschau.tsv" | sort -u)" "EINRICHTUNG	$V/Einrichtung.java"
ist "B2 Einrichtung" "$(grep -c ' down 127.0.0.1:<port>: neu	' "$arbeit/v-einrichtung/vorschau.tsv")" 3
PROBE_WERT=zwei gemeinsam umgebung "$basis" UMGEBUNG "PROBE_WERT: geändert" "$ohne_datei"
PROBE_WERT="" gemeinsam leer "$basis" UMGEBUNG "PROBE_WERT: geändert" "$ohne_datei"
# „Nicht gesetzt“ ist ein Wert: Eine Variable, die der Lauf liest oder die das JDK selbst liest, zaehlt neu und entfallen.
(unset PROBE_WERT && gemeinsam ohne-wert "$basis" UMGEBUNG "PROBE_WERT: entfallen" "$ohne_datei" && exit "$fehler") || fehler=1
TZ=Asia/Tokyo gemeinsam zone "$basis" UMGEBUNG "TZ: neu" "$ohne_datei"
DOCKER_HOST=tcp://127.0.0.1:1 gemeinsam docker "$basis" UMGEBUNG "DOCKER_HOST: neu" "$ohne_datei"
vorschau "$arbeit/v-zone-weg" "$arbeit/u-zone" "$arbeit/u-zone/stand.tsv" "$arbeit/u-alt/stand.tsv" "$arbeit/u-alt"
ist "B2 Zeitzone entfallen" "$(cut -f2,3 "$arbeit/v-zone-weg/vorschau.tsv" | sort -u)" "UMGEBUNG	TZ: entfallen"
for name in timezone=Asia/Tokyo language=tr variant=x; do
	ARGUMENTE+=("-Duser.$name")
	wie=neu
	[ "$name" = timezone=Asia/Tokyo ] || [ "$name" = variant=x ] || wie=geändert
	gemeinsam "user.${name%=*}" "$basis" JVM "Systemeigenschaft user.${name%=*}: $wie" "$ohne_datei"
	ARGUMENTE=("${ARGUMENTE[0]}")
done
# ohne_wirkung <name>: ein neuer Lauf trifft keine Klasse.
ohne_wirkung() {
	umfeld "$basis" "$arbeit/u-$1"
	vorschau "$arbeit/v-$1" "$arbeit/u-alt" "$arbeit/u-alt/stand.tsv" "$arbeit/u-$1/stand.tsv" "$arbeit/u-$1"
	ist "B2 $1" "$rc $(betroffen "$arbeit/v-$1")" "0 "
}
PROBE_FREI=x ohne_wirkung ungelesen
ARGUMENTE+=(-Duser.name=anders)
ohne_wirkung benutzer
ARGUMENTE=("${ARGUMENTE[0]}")
paar=(EinrichtungTest UmgebungTest TrennungEinsTest GanzeUmgebungTest)
umfeld "$basis" "$arbeit/u-ganz"
paar=(EinrichtungTest UmgebungTest TrennungEinsTest)
PROBE_FREI=x umfeld "$basis" "$arbeit/u-ganz-neu"
vorschau "$arbeit/v-ganz" "$arbeit/u-ganz" "$arbeit/u-ganz/stand.tsv" "$arbeit/u-ganz-neu/stand.tsv" "$arbeit/u-ganz-neu"
ist "B2 ganze Umgebung" "$(cut -f2,3 "$arbeit/v-ganz/vorschau.tsv" | sort -u)" "UMGEBUNG	PROBE_FREI: neu"

# --- A10: was eine weitere JVM laedt und liest --------------------------------------------------------------------------
export PROBE_KIND=eins
kindlauf() {
	lauf "$basis" "$arbeit/$1" KindUmfeldTest TrennungEinsTest
	ist "A10 Umfeld $1" "$rc" 0
	abschliessen "$basis" "$arbeit/$1"
	stand "$basis"
}
kindlauf ku-alt
a="$arbeit/ku-alt/jvm-1"
hat "A10 Umfeld" "$(k "$a" KindUmfeldTest)" "k	java	vollstaendig"
hat "A10 Archiv" "$a/gemeinsam.tsv" "BIBLIOTHEK	fremd-1.0.jar	geladen"
ist "A10 Variable" "$(grep -c "^VARIABLE	PROBE_KIND	[0-9a-f]\{64\}	gelesen$" "$a/gemeinsam.tsv")" 1
ist "A10 abweichende Variable" "$(grep -c "^UMGEBUNG	weitere JVM PROBE_ANDERS	[0-9a-f]\{64\}$" "$a/gemeinsam.tsv")" 1
ist "A10 Version" "$(grep -c "^UMGEBUNG	weitere JVM Version	[0-9a-f]\{64\}$" "$a/gemeinsam.tsv")" 1
ist "A10 Aufruf" "$(grep -c "^EINRICHTUNG	$V/Kind.java	$arbeit/aussen/docker kind " "$a/gemeinsam.tsv")" 1
# kind_trifft <zelle> <grund> <gegenstand>: der zweite Lauf trifft beide Klassen mit genau dieser Angabe.
kind_trifft() {
	kindlauf "ku-$1"
	vorschau "$arbeit/v-ku-$1" "$arbeit/ku-alt" "$basis.stand" "$basis.stand" "$arbeit/ku-$1"
	ist "A10 $1" "$(cut -f2,3 "$arbeit/v-ku-$1/vorschau.tsv" | sort | uniq -c | sed 's/^ *//')" "2 $2	$3"
}
# kind_allein <zelle> <gegenstand>: der zweite Lauf trifft allein die Testklasse, deren weitere JVM die Datei benutzt.
kind_allein() {
	kindlauf "ku-$1"
	vorschau "$arbeit/v-ku-$1" "$arbeit/ku-alt" "$basis.stand" "$basis.stand" "$arbeit/ku-$1"
	ist "A10 $1" "$(cut -f1-3 "$arbeit/v-ku-$1/vorschau.tsv" | sort)" "$P.KindUmfeldTest	RESSOURCE	$2
$P.TrennungEinsTest	-	wäre übernommen"
}
kind_trifft gleich - "wäre übernommen"
ist "A10 eigene Dateien" "$(cat "$a/"*.tsv | grep -c "agent.jar\|kern.jar\|BIBLIOTHEK	j[a-z]*\.[a-z]*	")" 0
PROBE_FREI=x kind_trifft ungelesen - "wäre übernommen"
PROBE_KIND=zwei kind_trifft Umgebung UMGEBUNG "PROBE_KIND: geändert"
echo zwei >"$arbeit/aussen/datei"
kind_allein Datei "Datei $arbeit/aussen/datei geändert"
echo eins >"$arbeit/aussen/datei"
echo '# neu' >>"$arbeit/aussen/docker"
kind_allein Programm "Programm $arbeit/aussen/docker geändert"
cp "$arbeit/werkzeuge/docker" "$arbeit/aussen/docker"
kopie "$basis" "$arbeit/ku-baum"
echo x >>"$arbeit/ku-baum/.cache-gradle/fremd-1.0.jar"
stand "$arbeit/ku-baum"
vorschau "$arbeit/v-ku-archiv" "$arbeit/ku-alt" "$basis.stand" "$arbeit/ku-baum.stand"
ist "A10 Archiv" "$(cut -f2,3 "$arbeit/v-ku-archiv/vorschau.tsv" | sort | uniq -c | sed 's/^ *//')" \
	"2 BIBLIOTHEK	fremd-1.0.jar -> fremd-1.0.jar"

# Ein Archiv ausserhalb des Klassenpfads zaehlt mit seinen Eintraegen, nicht mit ihren Zeiten; JAVA_HOME ueber einen
# anderen Pfad zum selben JDK ist derselbe Wert.
archivlauf() {
	lauf "$basis" "$arbeit/ar-$1" ArchivFremdTest GanzeUmgebungTest
	ist "A12 Archivlauf $1" "$rc" 0
	abschliessen "$basis" "$arbeit/ar-$1"
}
"$java_home/bin/jar" --create --date=2001-02-03T04:05:06Z --file "$arbeit/aussen/selbst-1.0.jar" -C "$arbeit/fremd" .
ln -s "$JAVA" "$arbeit/aussen/jdk"
JAVA_HOME="$JAVA" archivlauf alt
"$java_home/bin/jar" --create --date=2011-02-03T04:05:06Z --file "$arbeit/aussen/selbst-1.0.jar" -C "$arbeit/fremd" .
JAVA_HOME="$arbeit/aussen/jdk" archivlauf zeit
vorschau "$arbeit/v-ar-zeit" "$arbeit/ar-alt" "$basis.stand" "$basis.stand" "$arbeit/ar-zeit"
ist "A12 Archivzeit" "$(cut -f2,3 "$arbeit/v-ar-zeit/vorschau.tsv" | sort -u)" "-	wäre übernommen"
"$java_home/bin/jar" cf "$arbeit/aussen/selbst-1.0.jar" -C "$arbeit/fremd-text" .
JAVA_HOME="$arbeit/aussen" archivlauf inhalt
vorschau "$arbeit/v-ar-inhalt" "$arbeit/ar-alt" "$basis.stand" "$basis.stand" "$arbeit/ar-inhalt"
ist "A12 Archivinhalt" "$(cut -f2,3 "$arbeit/v-ar-inhalt/vorschau.tsv" | sort -u)" "BIBLIOTHEK	selbst-1.0.jar: geändert
RESSOURCE	Archiv $arbeit/aussen/selbst-1.0.jar geändert
UMGEBUNG	JAVA_HOME: geändert"
# Dieselben Eintragsnamen mit anderem Inhalt sind ein geaendertes Archiv.
echo anders >"$arbeit/fremd-text/fremd/text"
"$java_home/bin/jar" cf "$arbeit/aussen/selbst-1.0.jar" -C "$arbeit/fremd-text" .
echo text >"$arbeit/fremd-text/fremd/text"
JAVA_HOME="$arbeit/aussen" archivlauf eintrag
vorschau "$arbeit/v-ar-eintrag" "$arbeit/ar-inhalt" "$basis.stand" "$basis.stand" "$arbeit/ar-eintrag"
ist "A12 Eintragsinhalt" "$(cut -f2,3 "$arbeit/v-ar-eintrag/vorschau.tsv" | sort -u)" "BIBLIOTHEK	selbst-1.0.jar: geändert
RESSOURCE	Archiv $arbeit/aussen/selbst-1.0.jar geändert"

# Der PostgreSQL-Treiber ruft System.getenv() ohne Namen; es zaehlt allein, was er daraus liest. Die Liste der Sonde
# stimmt mit dem gepinnten Treiber ueberein.
pgjdbc="$(version postgresql)"
treiber="$(archiv org.postgresql postgresql "$pgjdbc")"
# treiberliest <Klasse>: die Konstanten, deren Namen die Klasse in System.getenv() sucht, je Aufruf eine.
treiberliest() {
	"$java_home/bin/javap" -c -p -cp "$treiber" "org.postgresql.jdbcurlresolver.$1" |
		sed -n 's/.*PGEnvironment\.\([A-Z_]*\):.*/\1/p; s/.*System\.getenv:()Ljava.*/getenv/p' |
		awk '$0 == "getenv" { print vorher } { vorher = $0 }'
}
ist "B2 Treiber PgPassParser" "$(treiberliest PgPassParser)" PGPASSFILE
ist "B2 Treiber PgServiceConfParser" "$(treiberliest PgServiceConfParser)" "PGSERVICEFILE
PGSYSCONFDIR"
ARGUMENTE+=("-Dprobe.treiber=$treiber")
treiberlauf() {
	lauf "$basis" "$arbeit/tr-$1" TreiberUmgebungTest TrennungEinsTest
	ist "B2 Treiber $1" "$rc" 0
	abschliessen "$basis" "$arbeit/tr-$1"
}
PROBE_FREI=eins PGSYSCONFDIR=/eins treiberlauf alt
hat "B2 Treiber" "$arbeit/tr-alt/jvm-1/gemeinsam.tsv" "umgebung	benannt"
PROBE_FREI=zwei PGSYSCONFDIR=/eins treiberlauf frei
vorschau "$arbeit/v-tr-frei" "$arbeit/tr-alt" "$basis.stand" "$basis.stand" "$arbeit/tr-frei"
ist "B2 Treiber frei" "$(cut -f2,3 "$arbeit/v-tr-frei/vorschau.tsv" | sort -u)" "-	wäre übernommen"
PROBE_FREI=eins PGSYSCONFDIR=/zwei treiberlauf gelesen
vorschau "$arbeit/v-tr-gelesen" "$arbeit/tr-alt" "$basis.stand" "$basis.stand" "$arbeit/tr-gelesen"
ist "B2 Treiber gelesen" "$(cut -f2,3 "$arbeit/v-tr-gelesen/vorschau.tsv" | sort)" "RESSOURCE	Datei /eins/pg_service.conf entfallen
UMGEBUNG	PGSYSCONFDIR: geändert
UMGEBUNG	PGSYSCONFDIR: geändert"
# Beide Klassen behalten nichts: kein statisches Feld, das veraenderlich ist oder aus einer Datei kommt.
for name in PgPassParser PgServiceConfParser; do
	ist "B2 Treiber $name behaelt nichts" "$("$java_home/bin/javap" -p -cp "$treiber" "org.postgresql.jdbcurlresolver.$name" |
		grep ' static ' | grep -v '(\|{};\| final java.util.logging.Logger LOGGER;\| final char [A-Z]*;' | paste -sd' ')" ""
done

# --- B12: wer liest, und was ein eigener Klassenlader oeffnet -----------------------------------------------------------
# leselauf <name> <Weg von LeseEinsTest> [<Weg von LeseZweiTest>]: LESE nennt weitere Argumente, KLASSEN die Testklassen.
LESE=()
KLASSEN=(LeseEinsTest LeseZweiTest TrennungEinsTest)
leselauf() {
	ARGUMENTE=("-Dprobe.leseEins=$2" "-Dprobe.leseZwei=${3:-nichts}" "-Dprobe.merker=$arbeit/aussen/merker" "${LESE[@]}")
	lauf "$basis" "$arbeit/$1" "${KLASSEN[@]}"
	ist "B12 Lauf $1" "$rc" 0
	ARGUMENTE=()
	abschliessen "$basis" "$arbeit/$1"
}
# leseunterschied <Zelle> <Klassen> <Grund und Gegenstand>: zwischen l-alt und l-neu trifft genau das genau diese Klassen.
leseunterschied() {
	rm -rf "$arbeit/v-l"
	vorschau "$arbeit/v-l" "$arbeit/l-alt" "$basis.stand" "$basis.stand" "$arbeit/l-neu"
	ist "B12 $1" "$rc $(betroffen "$arbeit/v-l") $(awk -F '\t' '$2 != "-" { print $2, $3 }' "$arbeit/v-l/vorschau.tsv" |
		sed "s|$arbeit/||g" | LC_ALL=C sort -u | paste -sd';')" "0 $2 $(tr ';' '\n' <<<"$3" | LC_ALL=C sort | paste -sd';')"
	rm -rf "$arbeit/l-alt" "$arbeit/l-neu"
}
alle="LeseEins LeseZwei TrennungEins"
mkdir -p "$arbeit/aussen/"{baum/innen,ordner,heim}
for name in merker ordner/text heim/datei baum/innen/datei; do echo eins >"$arbeit/aussen/$name"; done
echo 'handlers=' >"$arbeit/aussen/protokoll"
echo text >"$arbeit/fremd-text/fremd/text"
# Was eine Bibliothek, Kotlin oder das JDK einmal je JVM liest oder startet, zaehlt auch fuer den zweiten Benutzer.
for name in merker initialisierung; do
	leselauf l-alt "$name" "$name"
	echo zwei >"$arbeit/aussen/merker"
	leselauf l-neu "$name" "$name"
	echo eins >"$arbeit/aussen/merker"
	leseunterschied "$name" "$alle" "RESSOURCE Datei aussen/merker geändert"
done
LESE=("-Dprobe.merker=dateien/strom")
leselauf l-alt merker merker
leselauf l-neu merker merker
leseunterschied "merker im Arbeitsbaum" "$alle" "DATEI liest projekt/dateien/strom"
LESE=()
LESE=("-Dprobe.rufer=$arbeit/aussen/docker rufer")
leselauf l-alt rufer rufer
echo '# neu' >>"$arbeit/aussen/docker"
leselauf l-neu rufer rufer
cp "$arbeit/werkzeuge/docker" "$arbeit/aussen/docker"
leseunterschied rufer "$alle" "RESSOURCE Programm aussen/docker geändert"
LESE=("-Dprobe.rufer=$JAVA/bin/java -version")
leselauf l-alt rufer
hat "B12 rufer java" "$arbeit/l-alt/jvm-1/einmalig.tsv" "k	java	vollstaendig"
rm -rf "$arbeit/l-alt"
LESE=(-Dprobe.merker=build/resources/test/probe/eins.txt)
leselauf l-alt merker
hat "B12 merker Klassenpfad" "$arbeit/l-alt/jvm-1/einmalig.tsv" "r	probe/eins.txt"
rm -rf "$arbeit/l-alt"
LESE=()
leselauf l-alt protokoll
echo '# neu' >>"$arbeit/aussen/protokoll"
leselauf l-neu protokoll
leseunterschied protokoll "$alle" "RESSOURCE Datei aussen/protokoll geändert"
LESE=()
# Was das JDK fuer die Testklasse oeffnet oder JUnit je Testklasse aufraeumt, zaehlt allein fuer sie.
leselauf l-alt baum
echo neu >"$arbeit/aussen/baum/innen/zweite"
leselauf l-neu baum
leseunterschied baum LeseEins "RESSOURCE Datei aussen/baum/innen geändert"
KLASSEN=(LeseOrdnerTest TrennungEinsTest) LESE=("-Dprobe.lauf=$arbeit/temp")
printf 'probe.lauf	verzeichnis	/.*/temp	<lauf>	Probe\n' >"$arbeit/wechselnd.tsv"
WECHSELND="$arbeit/wechselnd.tsv" leselauf l-alt nichts
ist "B12 JUnit" "$(grep -l '^o	Datei <lauf>/junit' "$arbeit/l-alt/jvm-1/"*.tsv | sed 's|.*/||' | paste -sd' ')" "klasse-$P.LeseOrdnerTest.tsv"
rm -rf "$arbeit/l-alt"
KLASSEN=(LeseEinsTest LeseZweiTest TrennungEinsTest) LESE=()
# Was die lesende Testklasse samt ihrer weiteren JVM erzeugt hat, folgt aus gezaehlten Eingaengen. Was eine andere
# Testklasse oder ein fremdes Programm erzeugt hat oder vorher da war, zaehlt mit seinem Inhalt.
# schreiblauf <Zelle> <Klassen> <Gegenstaende ohne merker> <Weg von LeseEins> [<Weg von LeseZwei>]
schreiblauf() {
	local zelle="$1" wer="$2" was="$3" name
	shift 3
	for name in ${REIHE:-l-alt l-neu}; do
		rm -rf "$arbeit/aussen/"{neu,vorher,ziel} "$basis/projekt/build/geteilt"
		cp "$arbeit/aussen/merker" "$arbeit/aussen/vorher"
		leselauf "$name" "$@"
		echo zwei >"$arbeit/aussen/merker"
	done
	echo eins >"$arbeit/aussen/merker"
	leseunterschied "$zelle" "$wer" "$was${was:+;}RESSOURCE Datei aussen/merker geändert"
}
geteilt="RESSOURCE Datei <wurzel>/projekt/build/geteilt geändert;RESSOURCE Datei aussen/neu/datei geändert"
schreiblauf "selbst" LeseEins "" schreiben-lesen
schreiblauf "eigene Namen" LeseEins "" namen
schreiblauf "andere schrieb" "LeseEins LeseZwei" "$geteilt" schreiben geteilt
schreiblauf "einmalig schrieb" "$alle" "" schreiben-einmalig geteilt
schreiblauf "kind liest" LeseEins "" schreiben-kind
schreiblauf "kind schrieb" LeseEins "" kind-schreibt
schreiblauf "kind einer anderen schrieb" "LeseEins LeseZwei" "$geteilt" kind-schreibt geteilt
schreiblauf "Programm schrieb" LeseEins \
	"RESSOURCE Datei aussen/neu geändert;RESSOURCE Datei aussen/neu/eins entfallen" programm-schreibt
schreiblauf "Programm ersetzte" LeseEins "RESSOURCE Datei aussen/ziel geändert" programm-ersetzt
schreiblauf "vorher gelesen" LeseEins "RESSOURCE Datei aussen/vorher geändert" vorher-lesen
schreiblauf "vorher da" LeseEins "RESSOURCE Datei aussen/vorher geändert" vorher-anhaengen
schreiblauf "umbenannt vorher da" LeseEins "RESSOURCE Datei aussen/neu/datei geändert" vorher-umbenennen
# Kommt ein anderer Schreiber in Frage, zaehlt der Inhalt, auch wenn einmalige Arbeit oder der Lesende beteiligt ist.
ziel="RESSOURCE Datei aussen/ziel geändert"
schreiblauf "Faden aus einmaliger Arbeit schrieb" "LeseEins LeseZwei" "$ziel" ziel-pool ziel
schreiblauf "kind aus einmaliger Arbeit schrieb" "LeseEins LeseZwei" "$ziel" ziel-kind ziel
schreiblauf "kind der anderen schrieb spaeter" "LeseEins LeseZwei" "$ziel" kind-hinterlassen ziel-zurufen
schreiblauf "RandomAccessFile schrieb" "LeseEins LeseZwei" "$ziel" ziel-wahlfrei ziel
schreiblauf "Faden der anderen schrieb" "LeseEins LeseZwei" "$ziel" ziel-eigener-faden ziel-faden
schreiblauf "Schreiben scheiterte" LeseEins "RESSOURCE Datei aussen/vorher geändert" vorher-gesperrt
schreiblauf "Verweis" LeseEins "$ziel" verweis
# Jeder Aufruf des Betriebssystems, den das JDK fuer Dateien kennt, steht im Plan unter „Dateioperationen“. Eine andere
# Version mit einem weiteren macht diese Liste unvollstaendig.
ist "B12 Dateioperationen des JDK" "$("$JAVA/bin/javap" -p java.io.{FileInputStream,FileOutputStream,RandomAccessFile,UnixFileSystem} \
	sun.nio.fs.{UnixNativeDispatcher,LinuxNativeDispatcher,UnixFileSystem,LinuxWatchService} |
	sed -n 's/.* native .* \([A-Za-z0-9_]*\)(.*/\1/p' | LC_ALL=C sort -u | paste -sd' ')" "$(echo \
	access0 available0 bufferedCopy0 canonicalize0 checkAccess0 chmod0 chown0 close0 closedir configureBlocking \
	createDirectory0 createFileExclusively0 delete0 directCopy0 dup endmntent eventOffsets eventSize fchmod0 fchown0 \
	fdopendir fgetxattr0 flistxattr fremovexattr0 fsetxattr0 fstat0 fstatat0 futimens0 futimes0 \
	getBooleanAttributes0 getFilePointer getLastModifiedTime0 getLength0 getNameMax0 getSpace0 getcwd getgrgid \
	getgrnam0 getlinelen getmntent0 getpwnam0 getpwuid init initIDs inotifyAddWatch inotifyInit inotifyRmWatch \
	lchown0 length0 link0 list0 lstat0 lutimes0 mkdir0 mknod0 open0 openat0 opendir0 poll position0 posix_fadvise \
	read0 readBytes readBytes0 readdir0 readlink0 realpath0 rename0 renameat0 rewind rmdir0 seek0 \
	setLastModifiedTime0 setLength0 setPermission0 setReadOnly0 setmntent0 skip0 socketpair stat0 statvfs0 strerror \
	symlink0 unlink0 unlinkat0 utimes0 write write0 writeBytes writeBytes0)"
# Die erste Testklasse loescht, bewegt, schreibt unter einem zweiten Namen oder nimmt Rechte; die zweite sieht nach.
wege() {
	local weg
	for weg in delete file-delete rmdir sicher-delete move file-rename sicher-move umweg; do
		printf 'RESSOURCE Datei aussen/neu/%s %s;' "$weg" "$1"
	done
	for weg in link symlink sicher-write chmod fchmod file-rechte file-nurlesen; do
		printf 'RESSOURCE Datei aussen/neu/%s/datei %s;' "$weg" "$1"
	done
	printf 'RESSOURCE Abfrage aussen/neu/ordner/innen/datei %s;RESSOURCE Datei aussen/neu %s' "$1" "$1"
}
schreiblauf "Wege entfallen" "LeseEins LeseZwei" "$(wege entfallen)" wege wege-nachsehen
REIHE="l-neu l-alt" schreiblauf "Wege neu" "LeseEins LeseZwei" "$(wege neu)" wege wege-nachsehen
# Sieht dieselbe Testklasse nach, folgt alles aus ihrem Code; nur ein Name in einem selbst umbenannten Ordner zaehlt.
schreiblauf "Wege selbst" LeseEins "RESSOURCE Abfrage aussen/neu/ordner/innen/datei entfallen" wege-selbst
# Je Aufruf, der nach einem Pfad fragt, aendert sich allein, was er erfaehrt; das Alter und gehen zaehlen nicht.
f="$arbeit/aussen/fragen"
mkdir -p "$f/"{sicher,baum,gehen,a,b,anlegen}
for name in groesse sicher-groesse file-groesse sicher/datei baum/datei gehen/datei ausfuehrbar alter loeschen; do
	echo eins >"$f/$name"
done
ln -s a "$f/ziel" && ln -s a "$f/ort" && ln -s a "$f/file-ort" && ln -s a "$f/verweis"
cp "$JAVA/lib/libprefs.so" "$f/bibliothek.so"
leselauf l-alt fragen
for name in exists art lesbar file-exists file-lesbar file-alter; do echo neu >"$f/$name"; done
echo neu >"$basis/projekt/dateien/frage"
cp "$JAVA/lib/libextnet.so" "$f/bibliothek.so"
for name in groesse sicher-groesse file-groesse sicher/datei baum/datei gehen/datei; do echo laenger >"$f/$name"; done
for name in ziel ort file-ort verweis; do ln -sfn b "$f/$name"; done
chmod +x "$f/ausfuehrbar" && touch -d 2001-02-03T04:05:06Z "$f/alter" && rm -rf "$f/anlegen" "$f/loeschen"
leselauf l-neu fragen
rm "$basis/projekt/dateien/frage"
leseunterschied fragen LeseEins "$(
	for name in exists art lesbar ausfuehrbar verweis file-exists file-lesbar file-alter ziel; do
		printf 'RESSOURCE Abfrage aussen/fragen/%s geändert;' "$name"
	done
	for name in groesse file-groesse sicher-groesse baum/datei; do
		printf 'RESSOURCE Größe aussen/fragen/%s geändert;' "$name"
	done
	for name in ort file-ort; do printf 'RESSOURCE Ort aussen/fragen/%s geändert;' "$name"; done
	printf 'RESSOURCE Abfrage <wurzel>/projekt/dateien/frage geändert;RESSOURCE Datei aussen/fragen/sicher/datei geändert'
	printf ';RESSOURCE Datei aussen/fragen geändert;RESSOURCE Datei aussen/fragen/bibliothek.so geändert'
)"
for name in gehen suchen; do
	echo eins >"$f/gehen/datei"
	leselauf l-alt "$name"
	echo laenger >"$f/gehen/datei"
	leselauf l-neu "$name"
	leseunterschied "$name" "$([ $name = gehen ] || echo LeseEins)" \
		"$([ $name = gehen ] || echo "RESSOURCE Größe aussen/fragen/gehen/datei geändert")"
done
rm -rf "$f"
rm -rf "$arbeit/aussen/"{neu,vorher,ziel} "$basis/projekt/build/geteilt"
# System.getenv() als Ganzes, ohne Projektcode auf dem Stapel.
PROBE_FREI=eins leselauf l-alt umfeld
PROBE_FREI=zwei leselauf l-neu umfeld
leseunterschied umfeld "$alle" "UMGEBUNG PROBE_FREI: geändert"
for name in gradle junit; do
	leselauf l-alt "$name-umfeld"
	hat "B12 $name" "$arbeit/l-alt/jvm-1/gemeinsam.tsv" "umgebung	benannt"
	rm -rf "$arbeit/l-alt"
done
LESE=(-Dprobe.umfeld=true)
leselauf l-alt nichts
hat "B12 vor dem ersten Test" "$arbeit/l-alt/jvm-1/gemeinsam.tsv" "umgebung	benannt"
rm -rf "$arbeit/l-alt"
LESE=()
# Ein eigener Klassenlader: Ein Archiv bleibt offen und zaehlt fuer jede, ein Ordner je Testklasse. Zeiten zaehlen nicht.
eigen() { "$java_home/bin/jar" --create --date="$1" --file "$2" -C "$arbeit/fremd-text" .; }
eigen 2001-02-03T04:05:06Z "$arbeit/aussen/eigen.jar"
for name in lader-archiv adresse; do
	wer=LeseEins
	[ "$name" = adresse ] || wer="$alle"
	leselauf l-alt "$name"
	eigen 2011-02-03T04:05:06Z "$arbeit/aussen/eigen.jar"
	leselauf l-neu "$name"
	cp -r "$arbeit/l-alt" "$arbeit/l-merk"
	leseunterschied "$name Zeit" "" ""
	mv "$arbeit/l-merk" "$arbeit/l-alt"
	echo neuer >"$arbeit/fremd-text/fremd/text"
	eigen 2001-02-03T04:05:06Z "$arbeit/aussen/eigen.jar"
	leselauf l-neu "$name"
	echo text >"$arbeit/fremd-text/fremd/text"
	eigen 2001-02-03T04:05:06Z "$arbeit/aussen/eigen.jar"
	leseunterschied "$name" "$wer" "RESSOURCE Archiv aussen/eigen.jar geändert"
done
leselauf l-alt lader-ordner
echo zwei >"$arbeit/aussen/ordner/text"
leselauf l-neu lader-ordner
leseunterschied lader-ordner LeseEins "RESSOURCE Datei aussen/ordner/text geändert"
leselauf l-alt lader-arbeitsbaum
leselauf l-neu lader-arbeitsbaum
leseunterschied lader-arbeitsbaum LeseEins "DATEI liest projekt/dateien/strom"
# Die zweite Testklasse liest ueber die Adresse aus dem Archiv, das die erste offen hielt.
eigen 2001-02-03T04:05:06Z "$arbeit/aussen/eigen.jar"
leselauf l-alt adresse adresse
echo offen >"$arbeit/fremd-text/fremd/text"
eigen 2001-02-03T04:05:06Z "$arbeit/aussen/eigen.jar"
leselauf l-neu adresse adresse
echo text >"$arbeit/fremd-text/fremd/text"
leseunterschied "adresse offen" "LeseEins LeseZwei" "RESSOURCE Archiv aussen/eigen.jar geändert"
# „zaehlt anderswo“: Benutzerordner, Archive von Gradle, Klassenpfad ueber einen eigenen Klassenlader, Version des JDK.
LESE=("-Duser.home=$arbeit/aussen/heim")
leselauf l-alt heim
echo zwei >"$arbeit/aussen/heim/datei"
leselauf l-neu heim
leseunterschied heim LeseEins "RESSOURCE Datei <home>/datei geändert"
LESE=()
eigen 2001-02-03T04:05:06Z "$basis/.cache-gradle/arbeiter.jar"
leselauf l-alt gradle-lader
echo neuer >"$arbeit/fremd-text/fremd/text"
eigen 2001-02-03T04:05:06Z "$basis/.cache-gradle/arbeiter.jar"
leselauf l-neu gradle-lader
leseunterschied gradle-lader "$alle" "BIBLIOTHEK arbeiter.jar: geändert"
leselauf l-alt lader-klassenpfad
kopie "$basis" "$arbeit/l-baum"
eigen 2001-02-03T04:05:06Z "$arbeit/l-baum/.cache-gradle/leer-1.0.jar"
stand "$arbeit/l-baum"
vorschau "$arbeit/v-l-pfad" "$arbeit/l-alt" "$basis.stand" "$arbeit/l-baum.stand"
ist "B12 lader-klassenpfad" "$(betroffen "$arbeit/v-l-pfad") $(gruende "$arbeit/v-l-pfad" LeseEinsTest)" "LeseEins RESSOURCE"
echo text >"$arbeit/fremd-text/fremd/text"
rm -rf "$arbeit/l-alt" "$basis/.cache-gradle/arbeiter.jar"
leselauf version nichts
ist "B12 Version" "$(grep -c '^JVM	Systemeigenschaft java\.\(vm\|runtime\)\.version	[0-9a-f]\{64\}$' "$arbeit/version/jvm-1/gemeinsam.tsv")" 2
ist "B12 Zeitzone des Rechners" "$(grep -c '^JVM	Zeitzone des Rechners	[0-9a-f]\{64\}$' "$arbeit/u-alt/jvm-1/gemeinsam.tsv")" 1
# Klassenpfad einer weiteren JVM: Ein Archiv zaehlt ohne die Klassen der Projekte, die je Methode zaehlen.
kindarchiv="$arbeit/kindarchiv"
mkdir -p "$kindarchiv/$V" "$kindarchiv/fremd"
cp "$basis/projekt/build/classes/java/test/$V/Kind.class" "$kindarchiv/$V/"
echo eins >"$kindarchiv/fremd/text"
packen() { "$java_home/bin/jar" --create --date=2001-02-03T04:05:06Z --file "$arbeit/aussen/kind.jar" -C "$kindarchiv" .; }
packen
LESE=("-Dprobe.kindpfad=$arbeit/aussen/kind.jar")
leselauf l-alt kind
cp "$basis/projekt/build/classes/java/test/$V/Lesen.class" "$kindarchiv/$V/"
packen
leselauf l-neu kind
cp -r "$arbeit/l-alt" "$arbeit/l-merk"
leseunterschied "kind Klasse" "" ""
mv "$arbeit/l-merk" "$arbeit/l-alt"
echo zwei >"$kindarchiv/fremd/text"
packen
leselauf l-neu kind
leseunterschied kind LeseEins "RESSOURCE Klassenpfad aussen/kind.jar geändert"
# Ein Archiv auf dem Klassenpfad des Kindes, aus dem es keine Ressource liest, zaehlt ebenso.
leselauf l-alt kind-ohne-lesen
echo offen >"$kindarchiv/fremd/text"
packen
leselauf l-neu kind-ohne-lesen
leseunterschied "kind ohne Lesen" LeseEins "RESSOURCE Klassenpfad aussen/kind.jar geändert"
LESE=("-Dprobe.kindpfad=$kindarchiv") c="$basis/.cache-gradle/fremd-1.0.jar"
leselauf l-alt kind
"$java_home/bin/javac" -g:none -encoding UTF-8 -d "$kindarchiv" -cp "$basis/projekt/build/classes/java/test:$c" \
	"$basis/projekt/src/test/java/$V/Kind.java"
echo drei >"$kindarchiv/fremd/text"
leselauf l-neu kind
leseunterschied "kind Ordner" LeseEins "RESSOURCE Datei kindarchiv/fremd/text geändert"
LESE=()

# --- B10: kein Wert im Klartext -----------------------------------------------------------------------------------------
# geheimlauf <name>: ein Lauf, der das Geheimnis als Variable, Eigenschaft, Argument und Aufruf von docker sieht.
geheimlauf() {
	ARGUMENTE=(-Dopeniam.integration.composeProjekt=lauf-eins "-Dprobe.kennwort=$PGPASSWORD" "-XX:OnError=$PGPASSWORD")
	lauf "$basis" "$arbeit/$1" EinrichtungTest KindUmfeldTest
	ist "B10 Lauf $1" "$rc" 0
	ARGUMENTE=()
}
export PGPASSWORD=geheim-7312 DOCKER_AUTH_CONFIG=geheim-7312 OPENIAM_PROBE_SECRET=geheim-7312
geheimlauf g-eins
# Die Konfiguration des Testprozesses und die Trefferdatei einer weiteren JVM liegen vor dem Abschluss noch da.
ist "B10 vor dem Abschluss" "$(grep -rlF geheim-7312 "$arbeit/g-eins" "$arbeit/g-eins."*.aus | paste -sd' ')" ""
abschliessen "$basis" "$arbeit/g-eins"
geheimlauf g-gleich
abschliessen "$basis" "$arbeit/g-gleich"
export PGPASSWORD=geheim-9999
geheimlauf g-zwei
abschliessen "$basis" "$arbeit/g-zwei"
vorschau "$arbeit/v-g-gleich" "$arbeit/g-eins" "$basis.stand" "$basis.stand" "$arbeit/g-gleich"
ist "B10 gleicher Wert" "$(betroffen "$arbeit/v-g-gleich")" ""
vorschau "$arbeit/v-g-zwei" "$arbeit/g-eins" "$basis.stand" "$basis.stand" "$arbeit/g-zwei"
for name in "UMGEBUNG	PGPASSWORD: geändert" "JVM	Systemeigenschaft probe.kennwort: geändert" "JVM	Argument -XX:OnError: geändert"; do
	hat B10 "$arbeit/v-g-zwei/vorschau.tsv" "$P.EinrichtungTest	$name	$ohne_datei"
done
ist "B10 Klartext" "$(grep -rlE 'geheim-(7312|9999)' "$arbeit"/{g-*,v-g-*} | paste -sd' ')" ""
unset PGPASSWORD DOCKER_AUTH_CONFIG OPENIAM_PROBE_SECRET PROBE_KIND
s="$arbeit/.schluessel"
ist "B10 Schluessel" "$(stat -c %a "$s") $(grep -cxE '[0-9a-f]{64}' "$s") $(find "$arbeit" -maxdepth 1 -name '.schluessel-*' | wc -l)" "600 1 0"
ist "B10 Schluessel in Ausgaben" "$(grep -rlF "$(cat "$s")" "$arbeit" --exclude=.schluessel | wc -l)" 0
ist "B10 einfache Pruefsumme" "$(grep -rlF "$(printf geheim-7312 | sha256sum | cut -c1-64)" "$arbeit/g-eins" | wc -l)" 0
# Das Wort hinter einer Option fuer ein Geheimnis steht als Pruefsumme, auch wenn keine Variable es traegt.
leselauf l-wort anmelden
ist "B10 Wort" "$(grep -rlF wort-4711 "$arbeit/l-wort" | wc -l) $(grep -c 'docker login --password #[0-9a-f]\{16\} rechner$' "$arbeit/l-wort/jvm-1/gemeinsam.tsv")" "0 1"
# Ein anderer Schluessel macht die Werte unvergleichbar; ein fuer andere lesbarer beendet die JVM vor dem ersten Test.
mkdir -p "$arbeit/fremdschluessel"
printf '%064d' 7 >"$arbeit/fremdschluessel/.schluessel"
lauf "$basis" "$arbeit/fremdschluessel/offen" TrennungEinsTest
ist "B10 offener Schluessel" "$([ "$rc" -ne 0 ] && echo rot) $(ls "$arbeit/fremdschluessel/offen/jvm-1" 2>/dev/null | wc -l)" "rot 0"
chmod 600 "$arbeit/fremdschluessel/.schluessel"
ARGUMENTE=(-Dopeniam.integration.composeProjekt=lauf-eins)
umfeld "$basis" "$arbeit/fremdschluessel/u"
ARGUMENTE=()
vorschau "$arbeit/v-schluessel" "$arbeit/u-alt" "$basis.stand" "$basis.stand" "$arbeit/fremdschluessel/u"
ist "B10 anderer Schluessel" "$(cut -f2,3 "$arbeit/v-schluessel/vorschau.tsv" | sort -u)" "UNGUELTIG	Prüfsummen mit einem anderen Schlüssel"
# archive <name> <grund> <gegenstand> <archiv>...: der Stand mit diesen fremden Archiven trifft jede Klasse genau so.
archive() {
	local zelle="$1" soll="$2	$3"
	shift 3
	cp "$basis.pfad" "$arbeit/archive.pfad" && rm -rf "$arbeit/archive"
	kopie "$basis" "$arbeit/archive"
	BIBLIOTHEKEN="$(IFS=: && echo "$*")" stand "$arbeit/archive"
	vorschau "$arbeit/v-archive" "$arbeit/u-alt" "$basis.stand" "$arbeit/archive.stand"
	ist "B2 $zelle" "$(cut -f2,3 "$arbeit/v-archive/vorschau.tsv" | sort | uniq -c | sed 's/^ *//')" "3 $soll"
}
c="$basis/.cache-gradle"
mkdir -p "$arbeit/neues/neu" "$arbeit/fremdes"
"$java_home/bin/jar" cf "$arbeit/fremdes/neu-1.0.jar" -C "$arbeit/fremd" fremd
"$java_home/bin/javac" -d "$arbeit/neues" "$quelle/fremd/fremd/Leser.java"
mv "$arbeit/neues/fremd" "$arbeit/neues/anders"
"$java_home/bin/jar" cf "$arbeit/fremdes/leer-1.0.jar" -C "$arbeit/fremd-text" . -C "$arbeit/neues" anders
archive "neues Archiv" BIBLIOTHEK "neu-1.0.jar neu" "$c/fremd-1.0.jar" "$c/leer-1.0.jar" "$arbeit/fremdes/neu-1.0.jar"
archive "Archiv entfallen" BIBLIOTHEK "leer-1.0.jar -> fehlt" "$c/fremd-1.0.jar"
archive "neue Klassennamen" BIBLIOTHEK "leer-1.0.jar -> leer-1.0.jar" "$c/fremd-1.0.jar" "$arbeit/fremdes/leer-1.0.jar"
archive "zweites Archiv" BIBLIOTHEK "leer-1.0.jar #2 neu
3 JVM	Reihenfolge des Klassenpfads" "$c/fremd-1.0.jar" "$c/leer-1.0.jar" "$arbeit/fremdes/leer-1.0.jar"
# Eine Klasse ausserhalb des Pakets der Projekte, die hinzukommt: Wer ihren Namen vergeblich suchte, steht nirgends.
kopie "$basis" "$arbeit/fremdklasse"
mkdir "$arbeit/fremdklasse/projekt/build/classes/java/test/neu"
cp "$arbeit/fremd/fremd/Leser.class" "$arbeit/fremdklasse/projekt/build/classes/java/test/neu/"
stand "$arbeit/fremdklasse"
vorschau "$arbeit/v-fremdklasse" "$arbeit/u-alt" "$basis.stand" "$arbeit/fremdklasse.stand"
ist "B8 fremde Klasse" "$(cut -f2,3 "$arbeit/v-fremdklasse/vorschau.tsv" | sort | uniq -c | sed 's/^ *//')" \
	"3 RESSOURCE	neu/Leser.class angelegt"
# B3: Ressourcen eines fremden Archivs, aufgelistete Verzeichnisse, ein selbst geoeffnetes Archiv.
ablageklassen=(ListeWurzelTest ListeKlassenTest ArchivSelbstTest ArchivAdresseTest RessourceEinsTest TrennungEinsTest)
lauf "$basis" "$arbeit/listen" "${ablageklassen[@]}"
ist "B3 Listen" "$rc" 0
cp -r "$arbeit/listen" "$arbeit/listen-roh"
abschliessen "$basis" "$arbeit/listen"
vorschau "$arbeit/v-listen-gleich" "$arbeit/listen" "$basis.stand" "$basis.stand"
ist "B3 Listen gleich" "$(betroffen "$arbeit/v-listen-gleich")" ""
# listen <zelle> <klassen>: der Stand <baum>.stand trifft genau diese Klassen.
listen() {
	vorschau "$arbeit/v-listen" "$arbeit/listen" "$basis.stand" "$arbeit/$1.stand"
	ist "B3 $1" "$(betroffen "$arbeit/v-listen")" "$2"
}
kopie "$basis" "$arbeit/wurzelliste"
mkdir "$arbeit/wurzelliste/projekt/build/resources/test/neu"
echo neu >"$arbeit/wurzelliste/projekt/build/resources/test/neu/datei"
stand "$arbeit/wurzelliste"
listen wurzelliste ListeWurzel
listen anders "ListeKlassen RessourceEins"
echo anders >"$arbeit/fremd-text/fremd/text"
kopie "$basis" "$arbeit/archivtext"
"$java_home/bin/jar" cf "$arbeit/archivtext/.cache-gradle/leer-1.0.jar" -C "$arbeit/fremd-text" .
stand "$arbeit/archivtext"
listen archivtext "ArchivAdresse ArchivSelbst"
hat "B3 Archiv" "$arbeit/v-listen/vorschau.tsv" "$P.ArchivSelbstTest	RESSOURCE	(Archiv) leer geändert	leer"
hat "B3 Adresse" "$arbeit/v-listen/vorschau.tsv" "$P.ArchivAdresseTest	RESSOURCE	fremd/text geändert	leer-1.0.jar!/fremd/text"
# F-5: jede Zeile der Liste nennt eine Klasse und Methode ihrer Einheit.
listenfehler() {
	printf '%s\n' "$3" >"$arbeit/einmalig-falsch.tsv"
	rc=0
	cp -r "$arbeit/listen" "$arbeit/listen-falsch"
	AUS="$(haupt abschliessen "$arbeit/listen-falsch" "$basis" "$(compose "$basis")" "$arbeit/einmalig-falsch.tsv" probe 0 sauber PASS 2>&1)" || rc=$?
	rm -rf "$arbeit/listen-falsch"
	ist "B7 $1" "$rc $(grep -cF "$2" <<<"$AUS")" "2 1"
}
mkdir -p "$basis/anderes" && echo '//' >"$basis/anderes/build.gradle.kts"
listenfehler Klasse "einmalig-falsch.tsv:1: projekt hat keine Klasse $P.Umbenannt" "$P.Umbenannt	starten	einmalig	projekt	Probe"
listenfehler Methode "einmalig-falsch.tsv:1: $P.Starter hat keine Methode weg" "$P.Starter	weg	einmalig	projekt	Probe"
listenfehler "fremde Methode" "einmalig-falsch.tsv:1: $P.Starter hat keine Methode weg" "$P.Starter	weg	einmalig	anderes	Probe"
listenfehler Einheit "einmalig-falsch.tsv:1: unbekannte Einheit weg" "$P.Starter	starten	einmalig	weg	Probe"
listenfehler Felder "einmalig-falsch.tsv:1: 4 Felder" "$P.Starter	starten	einmalig	Probe"
EINMALIG="$arbeit/einmalig-fremd.tsv"
printf '%s\n' "$P.Anderswo	starten	einmalig	anderes	Probe" >"$EINMALIG"
abschliessen "$basis" "$arbeit/listen-roh"
unset EINMALIG
# --- B11: Werte, die erst der Lauf vergibt ------------------------------------------------------------------------------
werteliste=("probe.lauf	verzeichnis	/.*/tmp\.[A-Za-z]+	<lauf>	Ordner des Laufs" \
	"probe.projekt	wert	probe-[0-9a-f]{8}	<projekt>	Name des Compose-Projekts" \
	"*	teil	(?<=-iam-)[0-9a-f]{6}	<nummer>	Nummer im Namen einer Gruppe" \
	"probe.nummer	teil	[0-9a-f]{6}	<nummer>	dieselbe Nummer" \
	"PROBE_GEHEIM	teil	[0-9a-f]{32}	<geheimnis>	je Lauf gezogen" \
	"Datei <lauf>/cid	teil	[0-9a-f]{64}	<container>	Kennung des Containers" \
	"probe.gesetzt	gesetzt	-	<gesetzt>	je Lauf gezogen" \
	"probe.pfade	pfade	-	<fremd>	Ordner des Rechners")
liste_schreiben() { printf '%s\n' "$@" >"$arbeit/wechselnd.tsv"; }
# wechsellauf <name> <ordner> <ziffer> <datenbank> [<gesetzt> [<fremde Datei>]]: ein Lauf, dessen wechselnde Werte alle aus <ziffer> bestehen.
wechsellauf() {
	local z
	z="$(printf "$3%.0s" {1..64})"
	mkdir -p "$2"
	[ -f "$2/datei" ] || echo inhalt >"$2/datei"
	echo "$z" >"$2/cid"
	ARGUMENTE=("-Dprobe.lauf=$2" "-Dprobe.projekt=probe-${z:0:8}" "-Dprobe.nummer=${z:0:6}"
		"-Dprobe.jdbc=jdbc:x://127.0.0.1:${z:0:4}/$4" "-Dprobe.gesetzt=${5-zufall$3}"
		"-Dprobe.pfade=$basis/a.jar:/rechner$3/${6:-b.jar},/rechner$3/c.jar:frei")
	WECHSELND="$arbeit/wechselnd.tsv" PROBE_GEHEIM="${z:0:32}" lauf "$basis" "$arbeit/$1" WechselndTest TrennungEinsTest
	ist "B11 Lauf $1" "$rc" 0
	ARGUMENTE=()
}
alles() { cat "$arbeit/$1/jvm-1/"{gemeinsam,einmalig,init,klasse-*}.tsv; }
verschieden() { diff <(alles "$1") <(alles "$2") | grep '^[<>]' | cut -f1,2 | cut -c3- | sort -u | paste -sd' '; }
liste_schreiben "${werteliste[@]}"
# Der zweite Ordner liegt im Ordner fuer temporaere Dateien; dort zaehlt allein, was die Liste nennt.
lauf_a="$arbeit/laeufe/tmp.Aa" lauf_b="$arbeit/temp/tmp.Bb"
wechsellauf w-eins "$lauf_a" 1 haupt
wechsellauf w-zwei "$lauf_b" 2 haupt
ist "B11 gleich" "$(verschieden w-eins w-zwei)" ""
g="$arbeit/w-eins/jvm-1/gemeinsam.tsv"
ist "B11 Datei" "$(alles w-eins | grep -c '^o	Datei <lauf>/\(datei\|cid\)	[0-9a-f]\{64\}$')" 2
ist "B11 Aufruf" "$(grep -c "docker run --label probe=#[0-9a-f]* --cidfile <lauf>/cid -v <lauf>/innen:/x -p <projekt>-iam-<nummer>-g2$" "$g")" 1
ist "B11 Rechte" "$(stat -c %a "$arbeit/w-eins/jvm-1/"*.konfiguration)" 600
ist "B11 Klartext" "$(alles w-eins | grep -c "111111\|:1111\|tmp\.Aa")" 0
wechsellauf w-drei "$lauf_b" 2 neben
ist "B11 Datenbank" "$(verschieden w-eins w-drei)" "JVM	Systemeigenschaft probe.jdbc"
echo anders >"$lauf_b/datei"
wechsellauf w-vier "$lauf_b" 2 haupt
ist "B11 Inhalt" "$(verschieden w-eins w-vier)" "o	Datei <lauf>/datei"
echo inhalt >"$lauf_b/datei"
wechsellauf w-leer "$lauf_b" 2 haupt ""
ist "B11 gesetzt" "$(verschieden w-eins w-leer)" "JVM	Systemeigenschaft probe.gesetzt"
wechsellauf w-pfad "$lauf_b" 2 haupt zufall d.jar
ist "B11 pfade" "$(verschieden w-eins w-pfad)" "JVM	Systemeigenschaft probe.pfade"
# Jede Zeile der Liste ist noetig: Ohne sie unterscheiden sich die beiden Laeufe.
for i in "${!werteliste[@]}"; do
	liste_schreiben "${werteliste[@]:0:i}" "${werteliste[@]:i+1}"
	wechsellauf "w-ohne-$i-eins" "$lauf_a" 1 haupt
	wechsellauf "w-ohne-$i-zwei" "$lauf_b" 2 haupt
	[ -n "$(verschieden "w-ohne-$i-eins" "w-ohne-$i-zwei")" ] || fehlt "B11 ohne Zeile $((i + 1))" Unterschied
done
# Ein kurzer Wert ist anderswo womoeglich Teil eines anderen: Er zaehlt allein unter seinem Namen als Ersatz.
liste_schreiben "probe.kurz	wert	p[0-9]	<kurz>	Probe"
for i in 1 2; do
	ARGUMENTE=("-Dprobe.kurz=p$i" "-Dprobe.pool=xp$i")
	WECHSELND="$arbeit/wechselnd.tsv" lauf "$basis" "$arbeit/w-kurz-$i" TrennungEinsTest
done
ARGUMENTE=()
ist "B11 kurzer Wert" "$(verschieden w-kurz-1 w-kurz-2)" "JVM	Systemeigenschaft probe.pool"
# werteliste_falsch <meldung> <zeile>...: Der Testprozess endet vor dem ersten Test.
werteliste_falsch() {
	local meldung="$1"
	shift
	liste_schreiben "$@"
	rm -rf "$arbeit/w-falsch"
	WECHSELND="$arbeit/wechselnd.tsv" lauf "$basis" "$arbeit/w-falsch" TrennungEinsTest
	ist "B11 $meldung" "$([ "$rc" -ne 0 ] && echo rot) $(grep -cF "wechselnd.tsv:$#: $meldung" "$arbeit/w-falsch.TrennungEinsTest.aus")" "rot 1"
}
werteliste_falsch "das Muster trifft beliebigen Text" "a	teil	.+	<a>	x"
werteliste_falsch "das Muster trifft beliebigen Text" "a	teil	[0-9]*	<a>	x"
werteliste_falsch "das Muster trifft beliebigen Text" "*	teil	[a-z]+	<a>	x"
werteliste_falsch "das Muster trifft beliebigen Text" "a	wert	[0-9]+	<a>	x"
# "ech" ist allein ein Stueck von "rechner" in der Adresse unter UEBLICH.
werteliste_falsch "das Muster trifft beliebigen Text" "a	teil	ech	<a>	x"
werteliste_falsch "das Muster ist ungültig" "a	teil	[	<a>	x"
werteliste_falsch "unbekannte Regel 'nichts'" "a	nichts	ab	<a>	x"
werteliste_falsch "die Regel gesetzt hat als Muster allein -" "a	gesetzt	ab	<a>	x"
werteliste_falsch "PROBE_TOKEN benennt ein Geheimnis" "PROBE_KEYCLOAK_PROJEKT	wert	ab	<a>	x" "PROBE_TOKEN	wert	ab	<a>	x"
werteliste_falsch "PROBE_SECRET_DIR benennt ein Geheimnis" "PROBE_SECRET_DIR	verzeichnis	ab	<a>	x"
werteliste_falsch "der Ersatz 'a' hat nicht die Form" "a	teil	ab	a	x"
werteliste_falsch "die Regel wert braucht einen Namen" "*	wert	ab	<a>	x"
werteliste_falsch "erwartet Name, Regel, Muster, Ersatz und Grund" "a	teil	ab	<a>"
werteliste_falsch "doppelte Zeile" "a	teil	ab	<a>	x" "a	teil	ab	<b>	x"
fremd="$arbeit/fremd-neu"
kopie "$basis" "$fremd"
mv "$fremd/.cache-gradle/leer-1.0.jar" "$fremd/.cache-gradle/leer-2.0.jar"
echo x >>"$fremd/.cache-gradle/leer-2.0.jar"
BIBLIOTHEKEN="$fremd/.cache-gradle/fremd-1.0.jar:$fremd/.cache-gradle/leer-2.0.jar" stand "$fremd"
vorschau "$arbeit/v-leerarchiv" "$arbeit/dateien" "$basis.stand" "$fremd.stand"
ist "B2 Archiv ohne Klasse" "$(awk -F '\t' '$2 == "BIBLIOTHEK"' "$arbeit/v-leerarchiv/vorschau.tsv")" ""
mv "$fremd/.cache-gradle/fremd-1.0.jar" "$fremd/.cache-gradle/fremd-2.0.jar"
echo x >>"$fremd/.cache-gradle/fremd-2.0.jar"
mkdir -p "$fremd/gradle" && echo neu >"$fremd/gradle/libs.versions.toml"
BIBLIOTHEKEN="$fremd/.cache-gradle/fremd-2.0.jar:$fremd/.cache-gradle/leer-2.0.jar" stand "$fremd"
vorschau "$arbeit/v-archiv" "$arbeit/bibliothek" "$basis.stand" "$fremd.stand"
ist "B2 Archiv" "$(awk -F '\t' '$2 == "BIBLIOTHEK"' "$arbeit/v-archiv/vorschau.tsv" | cut -f2- | sort | uniq -c | sed 's/^ *//')" \
	"2 BIBLIOTHEK	fremd-1.0.jar -> fremd-2.0.jar	gradle/libs.versions.toml"

# --- B4: jeder Grund der Liste ----------------------------------------------------------------------------------------
ARGUMENTE=("-Dprobe.ablage=$arbeit/rot")
: >"$arbeit/werkzeuge/rot"
lauf "$basis" "$arbeit/rot" RotTest AusgelassenTest KindOhneTest TrennungEinsTest
rm "$arbeit/werkzeuge/rot"
ist B4 "$rc" 1
abschliessen "$basis" "$arbeit/rot"
vorschau "$arbeit/v-rot" "$arbeit/rot" "$basis.stand" "$basis.stand"
ist "B4 rot" "$(gruende "$arbeit/v-rot" RotTest)" NICHT-BESTANDEN
ist "B4 ausgelassen" "$(gruende "$arbeit/v-rot" AusgelassenTest)" NICHT-BESTANDEN
ist "B4 Kind" "$(gruende "$arbeit/v-rot" KindOhneTest)" KIND-UNVOLLSTAENDIG
ist "B4 Rest" "$(gruende "$arbeit/v-rot" TrennungEinsTest)" -
ARGUMENTE=()
vorschau "$arbeit/v-neu" "$arbeit/u-alt" "$basis.stand" "$basis.stand" "$arbeit/still"
ist "B4 NEU" "$(gruende "$arbeit/v-neu" RumpfTest)" NEU
lauf "$basis" "$arbeit/gross" GrossTest TrennungEinsTest
ist "B4 Agentfehler, Test" "$rc" 0
abschliessen "$basis" "$arbeit/gross"
vorschau "$arbeit/v-gross" "$arbeit/gross" "$basis.stand" "$basis.stand"
for name in GrossTest TrennungEinsTest; do ist "B4 Agentfehler" "$(gruende "$arbeit/v-gross" "$name")" UNGUELTIG; done
ist "B4 Agentfehler nennt die Klasse" "$(grep -c "UNGUELTIG	$V/Gross: .*MethodTooLarge" "$arbeit/v-gross/vorschau.tsv")" 2
# defekt <name> <sed-Ausdruck> <datei> <betroffen>
defekt() {
	cp -r "$arbeit/name-fertig" "$arbeit/defekt-$1"
	sed -i "$2" "$arbeit/defekt-$1/$3"
	vorschau "$arbeit/v-defekt-$1" "$arbeit/defekt-$1" "$basis.stand" "$basis.stand" "$arbeit/name-fertig"
	ist "B4 $1" "$(betroffen "$arbeit/v-defekt-$1") $(cut -f2 "$arbeit/v-defekt-$1/vorschau.tsv" | grep -v -- - | sort -u)" "$4 UNGUELTIG"
}
cp -r "$arbeit/name" "$arbeit/name-fertig"
abschliessen "$basis" "$arbeit/name-fertig"
defekt klasse '$d' "jvm-1/klasse-$P.NameTest.tsv" Name
defekt einmalig '$d' jvm-1/einmalig.tsv "Einmalig Name NameWurf"
defekt stand '$d' stand.tsv "Einmalig Name NameWurf"
defekt format 's/^format.*/format	0/' kopf "Einmalig Name NameWurf"

# Ein Eintrag der einmaligen Arbeit ohne seine Methode; eine Klasse einer anderen Einheit ist kein Fehler.
printf '%s\n' "fremd.Klasse	x	einmalig	anderes	Probe" "$P.Benannt	umbenannt	einmalig	projekt	Probe" >"$arbeit/einmalig-alt.tsv"
cp -r "$arbeit/name" "$arbeit/name-alt"
rc=0
AUS="$(haupt abschliessen "$arbeit/name-alt" "$basis" - "$arbeit/einmalig-alt.tsv" probe 0 sauber PASS 2>&1)" || rc=$?
ist "A5 Eintrag ohne Methode" "$rc $(grep -c "einmalig-alt.tsv:2: $P.Benannt hat keine Methode umbenannt" <<<"$AUS")" "2 1"

# --- B5, B6: unbekannte Angaben, Summen -------------------------------------------------------------------------------
# verfaelschen <name> <datei> <zeile>: haengt eine Zeile an und traegt die neue Pruefsumme in den Kopf ein.
verfaelschen() {
	local alt neu
	cp -r "$arbeit/name-fertig" "$arbeit/falsch-$1"
	alt="$(sha256sum <"$arbeit/falsch-$1/$2" | cut -c1-64)"
	printf '%s\n' "$3" >>"$arbeit/falsch-$1/$2"
	neu="$(sha256sum <"$arbeit/falsch-$1/$2" | cut -c1-64)"
	sed -i "s/$alt/$neu/" "$arbeit/falsch-$1/kopf"
}
verfaelschen angabe "jvm-1/klasse-$P.NameTest.tsv" "z	x"
vorschau "$arbeit/v-angabe" "$arbeit/falsch-angabe" "$basis.stand" "$basis.stand"
ist "B5 Angabe" "$rc $(grep -c "$P.NameTest: unbekannte Angabe" "$arbeit/v-angabe.aus")" "2 1"
verfaelschen art jvm-1/gemeinsam.tsv "SONST	x	y"
vorschau "$arbeit/v-art" "$arbeit/name-fertig" "$basis.stand" "$basis.stand" "$arbeit/falsch-art"
ist "B5 Art" "$rc $(grep -c "nicht zuzuordnender Unterschied SONST x: .* bei .*$P.NameTest" "$arbeit/v-art.aus")" "2 1"
ist B6 "$(awk -F '\t' '$1 == "laufen" { print $2 }' "$v/summen.tsv")" \
	"$(awk -F '\t' '$2 != "-" { print $1 }' "$v/vorschau.tsv" | sort -u | wc -l)"
summe() { awk -F '\t' 'NR == FNR { t[$1] = $2; next } !($1 in g) { g[$1]; s += t[$1] } END { print s + 0 }' \
	"$arbeit/still/jvm-1/laufzeit.tsv" -; }
ist "B6 Zeit" "$(awk -F '\t' '$1 == "laufen" { print $3 }' "$v/summen.tsv")" \
	"$(awk -F '\t' '$2 != "-"' "$v/vorschau.tsv" | summe)"
for g in METHODE AUFBAU RESSOURCE; do
	ist "B6 $g" "$(awk -F '\t' -v g="$g" '$1 == g { print $2, $3 }' "$v/summen.tsv")" \
		"$(awk -F '\t' -v g="$g" '$2 == g { print $1 }' "$v/vorschau.tsv" | sort -u | wc -l) $(awk -F '\t' -v g="$g" '$2 == g' "$v/vorschau.tsv" | summe)"
done
ist "B6 allein" "$(awk -F '\t' '$1 == "METHODE" { print $2 - $4 }' "$v/summen.tsv")" 1

# --- B7: Ausnahmeliste ------------------------------------------------------------------------------------------------
mkdir -p "$arbeit/planung"/{open,next,in-progress,done/wave-001}
: >"$arbeit/planung/open/slice-901-offen.md"
: >"$arbeit/planung/done/wave-001/slice-902-fertig.md"
AUSNAHMEN="$arbeit/ausnahmen.tsv"
# ausnahme <zelle> <exit> <meldung> <zeile>...
ausnahme() {
	local zelle="$1" soll="$2" text="$3"
	shift 3
	printf '%s\n' "$@" >"$AUSNAHMEN"
	vorschau "$arbeit/v-ausnahme" "$arbeit/name-fertig" "$basis.stand" "$basis.stand"
	ist "B7 $zelle" "$rc $(grep -cF -- "$text" "$arbeit/v-ausnahme.aus")" "$soll 1"
}
n="$P.NameTest"
ausnahme gut 0 "DATEI Ausnahme: liest immer (slice-901)" "# Kommentar" "$n	DATEI	liest immer	slice-901"
ausnahme ohne-Grund 2 "ausnahmen.tsv:1: unbekannte Kennung ''" "$n		x	slice-901"
ausnahme fremder-Grund 2 "ausnahmen.tsv:1: unbekannte Kennung 'METHODE'" "$n	METHODE	x	slice-901"
ausnahme ohne-Ursache 2 "ausnahmen.tsv:1: ohne Ursache" "$n	DATEI		slice-901"
ausnahme Klasse 2 "ausnahmen.tsv:1: unbekannte Testklasse x.Y" "x.Y	DATEI	x	slice-901"
ausnahme abgeschlossen 2 "ausnahmen.tsv:1: slice-902 ist abgeschlossen" "$n	DATEI	x	slice-902"
ausnahme fehlt 2 "ausnahmen.tsv:1: der Plan von slice-903 fehlt" "$n	DATEI	x	slice-903"
ausnahme doppelt 2 "ausnahmen.tsv:2: doppelte Zeile" "$n	DATEI	x	slice-901" "$n	DATEI	y	slice-901"
ausnahme Felder 2 "ausnahmen.tsv:1: 3 Felder" "$n	DATEI	x"
AUSNAHMEN="$arbeit/keine.tsv"

# --- Schutzstellen: was eine Aufzeichnung unbrauchbar macht, und ein fremder Faden --------------------------------------
lauf "$basis" "$arbeit/fremdfaden" FremdFadenStartTest FremdFadenTest
for name in FremdFadenStartTest FremdFadenTest; do
	hat "A6 fremder Faden" "$(k "$arbeit/fremdfaden/jvm-1" "$name")" "$(m Werk 'spaet()V')"
done
mkdir -p "$arbeit/lader/$V"
printf 'package %s;\n\npublic final class Ausserhalb {\n    public static int wert() {\n        return 1;\n    }\n}\n' "$P" \
	>"$arbeit/lader/Ausserhalb.java"
"$java_home/bin/javac" -d "$arbeit/lader" "$arbeit/lader/Ausserhalb.java"
# schutz <name> <meldung> <klasse>...: Der Lauf ist gruen, und jede Testklasse gilt als UNGUELTIG mit dieser Meldung.
schutz() {
	local zelle="$1" meldung="$2"
	shift 2
	lauf "$basis" "$arbeit/s-$zelle" "$@"
	ist "A11 $zelle" "$rc" 0
	abschliessen "$basis" "$arbeit/s-$zelle"
	vorschau "$arbeit/v-s-$zelle" "$arbeit/s-$zelle" "$basis.stand" "$basis.stand"
	for name in "$@"; do ist "A11 $zelle" "$(gruende "$arbeit/v-s-$zelle" "$name")" UNGUELTIG; done
	ist "A11 $zelle" "$(grep -cF "$meldung" "$arbeit/v-s-$zelle/vorschau.tsv")" $#
}
schutz Agentfehler-Kind "$V/Gross" KindGrossTest TrennungEinsTest
ARGUMENTE=("-Dprobe.lader=$arbeit/lader/")
schutz Klassenlader "steht nicht im Klassenpfad der Projekte" EigenerLaderTest TrennungEinsTest
ARGUMENTE=(-Djunit.jupiter.execution.parallel.enabled=true -Djunit.jupiter.execution.parallel.mode.default=concurrent
	-Djunit.jupiter.execution.parallel.mode.classes.default=concurrent
	-Djunit.jupiter.execution.parallel.config.strategy=fixed -Djunit.jupiter.execution.parallel.config.fixed.parallelism=2)
schutz zugleich "läuft zugleich mit" ZugleichEinsTest ZugleichZweiTest
ARGUMENTE=()
schutz Sondenfehler "(Sonde): Datei" SondeFehlerTest TrennungEinsTest
lauf "$basis" "$arbeit/ueberlauf" KindUeberlaufTest TrennungEinsTest
ist "A10 Ueberlauf" "$rc" 0
abschliessen "$basis" "$arbeit/ueberlauf"
vorschau "$arbeit/v-ueberlauf" "$arbeit/ueberlauf" "$basis.stand" "$basis.stand"
ist "A10 Ueberlauf" "$(gruende "$arbeit/v-ueberlauf" KindUeberlaufTest)" KIND-UNVOLLSTAENDIG
lauf "$basis" "$arbeit/doppelt" TrennungEinsTest
lauf "$basis" "$arbeit/doppelt" TrennungEinsTest
rc=0
AUS="$(haupt abschliessen "$arbeit/doppelt" "$basis" - "$arbeit/einmalig.tsv" probe 0 sauber PASS 2>&1)" || rc=$?
ist "A17 zwei Prozesse" "$rc $(grep -c "TrennungEinsTest lief in jvm-1 und in jvm-2" <<<"$AUS")" "2 1"

# --- B9: gestellte Staende --------------------------------------------------------------------------------------------
sed "s|\(Werk	eins()I	\)[0-9a-f]*|\1neu|; s|\(Werk	zwei()I	\)[0-9a-f]*|\1neu|" "$basis.stand" >"$arbeit/b9-nachher"
cp -r "$arbeit/name-fertig" "$arbeit/b9"
alt="$(sha256sum <"$arbeit/b9/stand.tsv" | cut -c1-64)"
sed -i '/Werk	zwei()I	/d' "$arbeit/b9/stand.tsv"
sed -i "s/$alt/$(sha256sum <"$arbeit/b9/stand.tsv" | cut -c1-64)/" "$arbeit/b9/kopf"
for name in NameWurfTest EinmaligTest; do
	alt="$(sha256sum <"$(k "$arbeit/b9/jvm-1" "$name")" | cut -c1-64)"
	sed -i '/Werk	zwei()I/d' "$(k "$arbeit/b9/jvm-1" "$name")"
	sed -i "s/$alt/$(sha256sum <"$(k "$arbeit/b9/jvm-1" "$name")" | cut -c1-64)/" "$arbeit/b9/kopf"
done
vorschau "$arbeit/v-b9" "$arbeit/b9" "$basis.stand" "$arbeit/b9-nachher"
ist B9 "$(betroffen "$arbeit/v-b9")" Name
ist B9 "$(cat "$arbeit/v-b9/fehlend.tsv")" "$P.Werk.zwei()I"
ist B9 "$(grep -E '^(geaendert|fehlend)' "$arbeit/v-b9/summen.tsv" | cut -f1,2 | paste -sd' ')" "geaendert	2 fehlend	1"

# --- B1 am Stand: das DDL je Tabelle ----------------------------------------------------------------------------------
ddl="$arbeit/ddl"
kopie "$basis" "$ddl"
for ort in "$r" projekt/build/resources/test; do sed -i 's/wert INT/wert TEXT/' "$ddl/$ort/ddl/schema.sql"; done
stand "$ddl"
lauf "$basis" "$arbeit/schema" SchemaTest TrennungEinsTest
abschliessen "$basis" "$arbeit/schema"
vorschau "$arbeit/v-ddl" "$arbeit/schema" "$basis.stand" "$ddl.stand"
for name in SchemaTest TrennungEinsTest; do
	hat B1 "$arbeit/v-ddl/vorschau.tsv" "$P.$name	SCHEMA	Tabelle konto geändert	$r/ddl/schema.sql"
done
ist B1 "$(wc -l <"$arbeit/v-ddl/vorschau.tsv")" 2

# --- A11, A13: das Laufskript der Einheiten mit einem Stellvertreter von gradle.sh --------------------------------------
t="$arbeit/baum"
mkdir -p "$t"/{tools/repo/aufzeichnung,docs/plan/planning,projekt,einheit/src/integration,bin,build/reports/contract-test}
cp "$root/tools/repo/"{integration-test,klassenauswahl}.sh "$t/tools/repo/"
export OPENIAM_KLASSENAUSWAHL_ABLAGE="$arbeit/eintraege"
cp "$arbeit/einmalig.tsv" "$arbeit/keine.tsv" "$t/tools/repo/aufzeichnung/"
mv "$t/tools/repo/aufzeichnung/keine.tsv" "$t/tools/repo/aufzeichnung/ausnahmen.tsv"
printf 'services:\n  a:\n    image: x\n' >"$t/einheit/src/integration/compose.yaml"
echo '//' | tee "$t/projekt/build.gradle.kts" >"$t/einheit/build.gradle.kts"
echo Port >"$t/einheit/src/integration/ports"
echo alt >"$t/datei"
printf 'build/\nbin/\n' >"$t/.gitignore"
printf '{"gate":"contract-test","status":"PASS","befunde":[\n{"ruleId":"R1","portId":"Port"}\n]}\n' \
	>"$t/build/reports/contract-test/contract-test.json"
printf '#!/bin/sh\nexit 0\n' >"$t/bin/docker"
chmod +x "$t/bin/docker"
cat >"$t/tools/repo/gradle.sh" <<'G'
# Stellvertreter: legt die Ablage eines fertigen Testprozesses hin und endet mit PROBE_RC.
cp "$PROBE_BERICHT" "$4/contract-test.json"
echo gelaufen >>"$PROBE_PROTOKOLL"
[ -z "${OPENIAM_AUFZEICHNUNG_ABLAGE:-}" ] || {
	cp -r "$PROBE_ROH/jvm-1" "$PROBE_ROH/klassenpfad" "$OPENIAM_AUFZEICHNUNG_ABLAGE/"
	printf 'java\t%s\nklassenpfad\t%s\n' "$PROBE_JAVA" "$PROBE_WERKZEUG" >"$OPENIAM_AUFZEICHNUNG_ABLAGE/werkzeug"
}
eval "${PROBE_TUN:-}"
exit "${PROBE_RC:-0}"
G
export GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null
git -C "$t" init -q && git -C "$t" add -A
git -C "$t" -c user.name=probe -c user.email=probe@example.invalid commit -qm probe
export PROBE_BERICHT="$t/build/reports/contract-test/contract-test.json" PROBE_PROTOKOLL="$arbeit/protokoll" \
	PROBE_JAVA="$java_home" PROBE_WERKZEUG="$arbeit/werkzeug:$asm_archive" PROBE_ROH="$arbeit/roh-gruen"
# Die Ablagen vor dem Abschluss: ein gruener und ein roter Testprozess.
lauf "$basis" "$arbeit/roh-gruen" RotTest TrennungEinsTest
: >"$arbeit/werkzeuge/rot"
lauf "$basis" "$arbeit/roh-rot" RotTest TrennungEinsTest
rm "$arbeit/werkzeuge/rot"
einheit="$t/build/aufzeichnung/integration-einheit"
bericht="$t/build/reports/integration-test/integration-einheit"
# einheit_lauf: ein Lauf der Einheit; Ausgabe in $AUS, Exit in $rc.
einheit_lauf() {
	rc=0
	: >"$PROBE_PROTOKOLL"
	AUS="$(PATH="$t/bin:$PATH" bash "$t/tools/repo/integration-test.sh" integration einheit integration-einheit einheit 2>&1)" || rc=$?
}
unset OPENIAM_AUFZEICHNUNG OPENIAM_DURCHSTICH_ABDECKUNG
einheit_lauf
ist "A13 aus" "$rc $(cat "$bericht/aufzeichnung.txt") $(ls "$t/build/aufzeichnung" 2>/dev/null | wc -l)" "0 Aufzeichnung aus 0"
export OPENIAM_AUFZEICHNUNG=1
einheit_lauf
ist "A13 an" "$rc $(cat "$bericht/aufzeichnung.txt")" "0 Aufzeichnung an"
ist A11 "$(ls -A "$t/build/aufzeichnung") $(ls "$einheit" | paste -sd' ')" "integration-einheit jvm-1 kopf stand.tsv"
ist A11 "$(ls "$einheit/jvm-1" | grep -c '^kind\|^fertig')" 0
stempel="$(sha256sum <"$einheit/kopf")"
# verworfen <zelle> <meldung>: Exit 2, die vorige Aufzeichnung bleibt.
verworfen() {
	einheit_lauf
	ist "A11 $1" "$rc $(grep -cF -- "$2" <<<"$AUS") $([ "$stempel" = "$(sha256sum <"$einheit/kopf")" ] && echo gleich)" "2 1 gleich"
}
PROBE_TUN='rm "$OPENIAM_AUFZEICHNUNG_ABLAGE/jvm-1/fertig"' verworfen Abbruch "jvm-1 ist abgebrochen"
PROBE_TUN='echo neu >"${0%/*}/../../datei"' verworfen "Datei geaendert" "  datei"
git -C "$t" checkout -q datei
rc=0
AUS="$(PROBE_TUN='kill -9 $PPID' PATH="$t/bin:$PATH" bash "$t/tools/repo/integration-test.sh" integration einheit integration-einheit einheit 2>&1)" || rc=$?
ist "A11 hart beendet" "$([ "$rc" -ne 0 ] && echo rot) $(sha256sum <"$einheit/kopf")" "rot $stempel"
# Scheitert das Umbenennen der Ablage oder des Vermerks zu einem offenen Lauf, meldet die Einheit es, und die vorige
# Aufzeichnung liegt wieder an ihrem Ort.
cat >"$t/bin/mv" <<'M'
#!/bin/sh
case "$*" in *$PROBE_MV*) exit 1 ;; esac
PATH="${PATH#*:}" exec mv "$@"
M
chmod +x "$t/bin/mv"
PROBE_MV="/build/aufzeichnung/.integration-einheit.neu" verworfen Umbenennen "die Ablage laesst sich nicht umbenennen"
# Der Vermerk schuetzt Eintraege des Ziels; ohne sie ist er entbehrlich.
mkdir -p "$OPENIAM_KLASSENAUSWAHL_ABLAGE/integration-einheit"
PROBE_MV=".offen/.neu" verworfen "Umbenennen des Vermerks" "der Vermerk zu integration-einheit laesst sich nicht schreiben"
rm "$t/bin/mv"
PROBE_ROH="$arbeit/roh-rot" PROBE_RC=1 einheit_lauf
ist "A11 rot" "$rc $(grep -c '^ergebnis	FAIL$' "$einheit/kopf")" "1 1"
einheit_lauf
# RotTest fragt, ob es die Datei gibt, die ihn rot macht; auch das ist ein Grund.
ist "A11 nach rot" "$rc $(gruende "$bericht/vorschau" RotTest) $(gruende "$bericht/vorschau" TrennungEinsTest)" "0 NICHT-BESTANDEN RESSOURCE -"
OPENIAM_DURCHSTICH_ABDECKUNG=x einheit_lauf
ist "A13 beide" "$rc $(grep -c "schliessen sich aus" <<<"$AUS") $(wc -l <"$PROBE_PROTOKOLL")" "2 1 0"
OPENIAM_AUFZEICHNUNG=ja einheit_lauf
ist "A13 Wert" "$rc $(wc -l <"$PROBE_PROTOKOLL")" "2 0"

if [ "$fehler" -ne 0 ]; then
	[ -z "${PROBE_BEHALTEN:-}" ] || cp -r "$arbeit" "$PROBE_BEHALTEN"
	exit 1
fi
[ -z "${PROBE_BEHALTEN:-}" ] || cp -r "$arbeit" "$PROBE_BEHALTEN"
echo "aufzeichnung-probe: PASS"

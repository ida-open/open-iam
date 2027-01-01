#!/usr/bin/env bash
# vorabversion-probe.sh — Nachweis von make vorabversion (SPEC-1015 Nr. 7; LH-FA-16, LH-FA-17).
# Aufruf: vorabversion-probe.sh [ablage]   `ablage` laesst die Verbraucher (V-10 bis V-13) aus.
# Gegenstand ist der Commit HEAD: Die Probe legt ihn aus einem eigenen Klon ab, nie nach ~/.local/share/open-iam, und
# baut danach zwei Verbraucher (tools/repo/vorabversion/verbraucher/) mit Gradle und Maven ausserhalb des Checkouts
# allein aus dieser Ablage. Geaenderte Dateien des Arbeitsbaums prueft sie nicht und nennt sie.
# Zusage: Je Zelle V-<n> eine Zeile `PASS` oder `FAIL` mit Befund. Die Verbraucher haben Gegenproben an einer
# veraenderten Kopie der Ablage: Sie muessen scheitern, und ihre Ausgabe muss den veraenderten Gegenstand nennen.
# HOME und user.home zeigen auf leere Verzeichnisse; Distribution und Cache von Gradle stehen unter .cache-gradle des
# jeweiligen Checkouts, der Cache von Maven unter build/vorabversion-probe/m2, beide unabhaengig davon.
# Netz: Maven holt beim ersten Lauf seine Plugins; alles andere laeuft ohne Netz. Deshalb ist die Probe kein Gate.
# VORABVERSION_PROBE_ARBEIT nennt ein Arbeitsverzeichnis, das liegen bleibt; ein spaeterer Lauf nutzt Klon und
# Uebersetzung darin weiter. Ohne Angabe entsteht und verschwindet es mit dem Lauf.
# Exit 0: jede Zelle PASS. Exit 1: mindestens eine FAIL. Exit 2: der Aufbau scheitert.
# Grenze: Die Probe braucht keine Datenbank; den Betrieb des Persistenzadapters belegt sie nicht.
set -euo pipefail

root="$(cd -P "${BASH_SOURCE[0]%/*}/../.." && pwd)"
export GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null
fehler=0

die() {
	echo "vorabversion-probe: $*" >&2
	exit 2
}

umfang="${1:-alles}"
case "$umfang" in alles | ablage) ;; *) die "Aufruf: vorabversion-probe.sh [ablage]" ;; esac

# ergebnis <zelle> <gegenstand> <befund>: ein leerer Befund ist PASS.
ergebnis() {
	if [ -z "$3" ]; then
		echo "PASS $1 $2"
	else
		echo "FAIL $1 $2: $3"
		fehler=$((fehler + 1))
	fi
}

arbeit="${VORABVERSION_PROBE_ARBEIT:-}"
aufraeumen=""
if [ -z "$arbeit" ]; then
	arbeit="$(mktemp -d)" || die "mktemp scheitert"
	aufraeumen=1
fi
arbeit="$(realpath -m -- "$arbeit")"
case "$arbeit/" in "$root"/*) die "das Arbeitsverzeichnis $arbeit liegt im Checkout" ;; esac
trap 'rc=$?; [ -z "$aufraeumen" ] || rm -rf -- "$arbeit"
	[ "$rc" -eq 0 ] || [ "$rc" -eq 2 ] || { [ "$rc" -eq 1 ] && [ "$fehler" -gt 0 ]; } || exit 2' EXIT

klon="$arbeit/klon"
lauf="$arbeit/lauf"
rm -rf -- "$lauf"
mkdir -p -- "$lauf"
werkzeuge="$(cd -P "$root/.harness/state/tools" 2>/dev/null && pwd)" || die ".harness/state/tools fehlt — ./.viper.sh"
maven="$werkzeuge/maven-$(sed -n 's/^maven|\([^|]*\)|.*/\1/p' "$root/tools/repo/tool-pins.txt")"
java_home="$werkzeuge/jdk21-$(sed -n 's/^jdk21|\([^|]*\)|.*/\1/p' "$root/tools/repo/tool-pins.txt")"
[ -x "$maven/bin/mvn" ] && [ -x "$java_home/bin/java" ] || die "Maven oder JDK 21 fehlt unter $werkzeuge — ./.viper.sh"
java="$java_home/bin/java"
pruefer="$root/tools/repo/vorabversion/Ablagepruefer.java"

commit="$(git -C "$root" rev-parse --verify HEAD)" || die "kein Commit"
[ -z "$(git -C "$root" status --porcelain)" ] ||
	echo "vorabversion-probe: geprueft wird ${commit:0:12}; Aenderungen im Arbeitsbaum zaehlen nicht" >&2

# (1) Klon des Commits mit eigenem Gradle-Cache
if [ ! -d "$klon/.git" ]; then
	git clone -q --no-checkout "$root" "$klon" || die "git clone scheitert"
fi
git -C "$klon" fetch -q "$root" "$commit" || die "git fetch scheitert"
git -C "$klon" checkout -qf --detach "$commit" || die "git checkout scheitert"
: >"$klon/.git/info/exclude"
git -C "$klon" clean -qfd || die "git clean scheitert"
if [ ! -d "$klon/.cache-gradle" ]; then
	(cd "$klon" && bash tools/repo/bind-worktree-tools.sh "$werkzeuge" "$root/.cache-gradle") >/dev/null ||
		die "die Werkzeugbindung des Klons scheitert"
fi

# ablegen <home> <ausgabe> [<ablage>]: ein Lauf von vorabversion.sh im Klon; rc traegt seinen Exit.
ablegen() {
	local home="$1" ausgabe="$2"
	shift 2
	rc=0
	env HOME="$home" bash "$klon/tools/repo/vorabversion.sh" "$@" >"$ausgabe" 2>"$ausgabe.err" || rc=$?
}

# namen <verzeichnis>: die Eintraege, mit Leerzeichen getrennt; leer, wenn es fehlt.
namen() { find "$1" -mindepth 1 -maxdepth 1 -printf "%f " 2>/dev/null || true; }
inhalt() { find "$1" -mindepth 1 2>/dev/null | head -n 5 | tr '\n' ' ' || true; }
# zustand <verzeichnis>: je Datei Zeitstempel, Pruefsumme und Pfad.
zustand() { (cd "$1" && find . -type f -printf '%T@ %p\n' | sort && find . -type f -exec sha256sum {} + | sort); }

anzahl="$(git -C "$klon" rev-list HEAD | wc -l)"
version="0.0.0-dev.$anzahl.g$(printf '%s' "$commit" | cut -c1-12)"

# (2) V-5: jeder abweichende Stand endet vor dem Bauen
abgewiesen() {
	local name="$1" baum="$2" meldung="$3" befund="" rc=0
	mkdir -p "$lauf/leer"
	env HOME="$lauf/leer" bash "$baum/tools/repo/vorabversion.sh" "$lauf/abgewiesen" >"$lauf/v5" 2>&1 || rc=$?
	[ "$rc" -eq 2 ] || befund="Exit $rc"
	grep -qF -- "$meldung" "$lauf/v5" || befund="$befund ohne Meldung '$meldung'"
	[ ! -e "$lauf/abgewiesen" ] || befund="$befund abgelegt: $(inhalt "$lauf/abgewiesen")"
	rm -rf "$lauf/abgewiesen"
	ergebnis V-5 "$name" "$befund"
}
echo >>"$klon/README.md"
abgewiesen "geaenderte Datei" "$klon" "README.md"
git -C "$klon" add README.md
abgewiesen "vorgemerkte Aenderung" "$klon" "README.md"
git -C "$klon" reset -q --hard
rm "$klon/LICENSE"
abgewiesen "geloeschte Datei" "$klon" "LICENSE"
git -C "$klon" reset -q --hard
echo neu >"$klon/blf/neu.txt"
git -C "$klon" config status.showUntrackedFiles no
abgewiesen "neue Datei, auch wenn git status sie ausblendet" "$klon" "blf/neu.txt"
git -C "$klon" config --unset status.showUntrackedFiles
rm "$klon/blf/neu.txt"
quelle=blf/core/blf-engine/src/main/resources/fremd.orig
mkdir -p "$klon/${quelle%/*}"
echo fremd >"$klon/$quelle"
echo '*.orig' >"$lauf/ignoriert"
git config --file "$lauf/gitconfig" core.excludesFile "$lauf/ignoriert"
(
	export GIT_CONFIG_GLOBAL="$lauf/gitconfig"
	[ -z "$(git -C "$klon" status --porcelain)" ] || exit 1
) || die "core.excludesFile blendet die Datei nicht aus"
GIT_CONFIG_GLOBAL="$lauf/gitconfig" abgewiesen "Hauptquelle, die allein core.excludesFile nennt" "$klon" "$quelle"
echo '*.orig' >"$klon/.git/info/exclude"
[ -z "$(git -C "$klon" status --porcelain)" ] || die ".git/info/exclude blendet die Datei nicht aus"
abgewiesen "Hauptquelle, die allein .git/info/exclude nennt" "$klon" "$quelle"
: >"$klon/.git/info/exclude"
rm "$klon/$quelle"
rm -rf "$arbeit/gekuerzt"
git -c advice.detachedHead=false clone -q --depth 1 "file://$klon" "$arbeit/gekuerzt" || die "der gekuerzte Klon scheitert"
abgewiesen "gekuerzte Historie" "$arbeit/gekuerzt" "Historie ist gekuerzt"
rm -rf "$arbeit/gekuerzt"

# (3) V-7: Eine Datei an der Stelle des Verzeichnisses build/libs laesst den Lauf beim Bauen scheitern
vorgabe=.local/share/open-iam/vorabversionen
mkdir -p "$lauf/home-vorgabe" "$lauf/home-ort" "$klon/blf/testing/blf-testing/build"
rm -rf "$klon/blf/testing/blf-testing/build/libs"
: >"$klon/blf/testing/blf-testing/build/libs"
ablegen "$lauf/home-vorgabe" "$lauf/abbruch"
rm "$klon/blf/testing/blf-testing/build/libs"
befund=""
[ "$rc" -ne 0 ] || befund="Exit 0"
grep -qF "blf-testing" "$lauf/abbruch.err" || befund="$befund anderer Grund, siehe $(tail -n 3 "$lauf/abbruch.err" | tr '\n' ' ')"
[ -z "$(inhalt "$lauf/home-vorgabe/$vorgabe")" ] || befund="$befund es bleibt $(inhalt "$lauf/home-vorgabe/$vorgabe")"
ergebnis V-7 "Abbruch beim Bauen laesst nichts in der Ablage" "$befund"

# (4) Derselbe Stand unter der Vorgabe, mit einer ignorierten Datei
mkdir -p "$klon/blf/ports/blf-api/build"
echo fremd >"$klon/blf/ports/blf-api/build/fremd.txt"
ablegen "$lauf/home-vorgabe" "$lauf/vorgabe"
befund=""
[ "$rc" -eq 0 ] || befund="Exit $rc: $(tail -n 3 "$lauf/vorgabe.err" | tr '\n' ' ')"
ergebnis V-19 "eine ignorierte Datei haelt das Ablegen nicht auf" "$befund"
ergebnis V-7 "der naechste Lauf gelingt" "$befund"
abgelegt="$lauf/home-vorgabe/$vorgabe/$version"
befund=""
[ "$(namen "$lauf/home-vorgabe/$vorgabe")" = "$version " ] ||
	befund="unter der Vorgabe liegt: $(namen "$lauf/home-vorgabe/$vorgabe")"
ergebnis V-4 "Version $version" "$befund"
ergebnis V-17 "Ablage unter der Vorgabe" "$befund"
if [ "$fehler" -gt 0 ] && [ ! -d "$abgelegt" ]; then
	echo "vorabversion-probe: ohne abgelegte Version laufen die uebrigen Zellen nicht" >&2
	exit 1
fi

# pruefen <checkout> <verzeichnis der Version> <version> <ausgabe> <gegenstand>
pruefen() {
	local rc=0 zelle befund
	"$java" "$pruefer" pruefen "$1" "$2" "$3" "$4" >"$lauf/befunde" 2>"$lauf/befunde.err" || rc=$?
	[ "$rc" -le 1 ] && [ ! -s "$lauf/befunde.err" ] || die "Ablagepruefer: $(cat "$lauf/befunde.err")"
	for zelle in V-1 V-2 V-3 V-8 V-9 V-14 V-15 V-16 V-18; do
		befund="$(grep "^$zelle " "$lauf/befunde" | head -n 3 | cut -c1-400 || true)"
		ergebnis "$zelle" "$5" "${befund//$'\n'/; }"
	done
}
pruefen "$klon" "$abgelegt" "$version" "$lauf/vorgabe" "Inhalt der Ablage"

# (5) V-17: der genannte Ort
ort="$lauf/ort mit leerzeichen"
ablegen "$lauf/home-ort" "$lauf/genannt" "$ort"
befund=""
[ "$rc" -eq 0 ] || befund="Exit $rc"
[ "$(namen "$ort")" = "$version " ] || befund="$befund am genannten Ort liegt: $(inhalt "$ort")"
[ -z "$(inhalt "$lauf/home-ort")" ] || befund="$befund unter HOME liegt: $(inhalt "$lauf/home-ort")"
ergebnis V-17 "Ablage am genannten Ort" "$befund"

# (6) V-6: derselbe Stand erneut
zustand "$lauf/home-vorgabe/$vorgabe" >"$lauf/vorher"
ablegen "$lauf/home-vorgabe" "$lauf/erneut"
befund=""
[ "$rc" -eq 0 ] || befund="Exit $rc"
grep -q "^Schon vorhanden" "$lauf/erneut" || befund="$befund ohne Meldung"
zustand "$lauf/home-vorgabe/$vorgabe" | cmp -s - "$lauf/vorher" || befund="$befund Dateien geaendert"
ergebnis V-6 "erneutes Ablegen" "$befund"

# (7) Ein Nachfolger mit einem gestellten Modul: ohne Zeile in der Matrix bricht der Lauf ab, mit ihr ist es abgelegt;
# an der Auswahl aendert der Commit nichts.
gestellt=blf-probe-gestellt
neu="$klon/blf/core/$gestellt"
commit_im_klon() {
	git -C "$klon" add -A
	git -C "$klon" -c user.name=probe -c user.email=probe@example.invalid commit -qm "$1" --no-verify
}
rm -rf "$neu"
mkdir -p "$neu/src/main/kotlin"
printf 'plugins {\n    id("openiam.library")\n}\n\ndependencies {\n    api(project(":blf-api"))\n}\n' >"$neu/build.gradle.kts"
printf 'package io.github.pt9912.openiam.blf.probe\n\nclass Gestellt\n' >"$neu/src/main/kotlin/Gestellt.kt"
printf '\nartifacts("blf/core", "%s")\n' "$gestellt" >>"$klon/settings.gradle.kts"
commit_im_klon "gestelltes Modul"
ablegen "$lauf/home-ort" "$lauf/ohne-zeile" "$lauf/ohne-zeile.ablage"
befund=""
[ "$rc" -eq 1 ] || befund="Exit $rc"
grep -q "fehlen in der Matrix.*$gestellt" "$lauf/ohne-zeile.err" || befund="$befund ohne Meldung zu $gestellt"
[ -z "$(inhalt "$lauf/ohne-zeile.ablage")" ] || befund="$befund es bleibt $(inhalt "$lauf/ohne-zeile.ablage")"
ergebnis V-1 "Projekt mit Hauptquelle ohne Zeile in der Matrix" "$befund"
sed -i "s/^| \`blf-api\` |.*/&\n| \`$gestellt\` | Modul der Probe | \`blf-api\` | IAM |/" "$klon/spec/specification.md"
commit_im_klon "Zeile in der Matrix"
nachfolger="0.0.0-dev.$((anzahl + 2)).g$(git -C "$klon" rev-parse HEAD | cut -c1-12)"
ablegen "$lauf/home-ort" "$lauf/nachfolger" "$ort"
if [ "$rc" -eq 0 ] && [ -d "$ort/$nachfolger" ]; then
	pruefen "$klon" "$ort/$nachfolger" "$nachfolger" "$lauf/nachfolger" "Nachfolger mit gestelltem Modul"
else
	ergebnis V-1 "Nachfolger mit gestelltem Modul" "Exit $rc, erwartet $nachfolger: $(tail -n 3 "$lauf/nachfolger.err" | tr '\n' ' ')"
fi
git -C "$klon" checkout -qf --detach "$commit"

# (8) V-4: Ordnung in Maven; die in Gradle prueft der Verbraucher mit denselben Paaren
hash="${version##*.g}"
paare="$version $nachfolger
$nachfolger 0.1.0
0.0.0-dev.999.g$hash 0.0.0-dev.1000.g$hash"
befund=""
while read -r kleiner groesser; do
	"$java" -cp "$maven/lib/*" org.apache.maven.artifact.versioning.ComparableVersion "$kleiner" "$groesser" |
		grep -qF "$kleiner < $groesser" || befund="$befund $kleiner nicht unter $groesser;"
done <<<"$paare"
ergebnis V-4 "Ordnung in Maven" "$befund"

# (9) Die Verbraucher
kotlin="$(sed -n 's/^kotlin = "\(.*\)"/\1/p' "$root/gradle/libs.versions.toml")"
m2="$root/build/vorabversion-probe/m2"
mkdir -p "$m2" "$lauf/home-leer"

# verbraucher_anlegen <ziel>: Kopie der Quellen mit erzeugtem Programm ueber jedes Modul, POMs und Versionspaaren.
verbraucher_anlegen() {
	local ziel="$1" name module modul version_x
	cp -R "$root/tools/repo/vorabversion/verbraucher" "$ziel"
	mkdir -p "$ziel/alle/src/main/kotlin"
	"$java" "$pruefer" typen "$abgelegt" "$version" >"$ziel/alle/src/main/kotlin/Typen.kt" || die "Typen.kt scheitert"
	module="$(sed -n 's/^    println("\([a-z0-9-]*\) .*/\1/p' "$ziel/alle/src/main/kotlin/Typen.kt")"
	for name in anwendung alle testkit; do
		case "$name" in
		anwendung) modul="blf-policy blf-persistence-postgresql" ;;
		alle) modul="$module" ;;
		testkit) modul="blf-testing" ;;
		esac
		# shellcheck disable=SC2086
		printf '    <dependency><groupId>io.github.pt9912.openiam</groupId><artifactId>%s</artifactId></dependency>\n' \
			$modul >"$lauf/abhaengigkeiten"
		sed -e "s/@NAME@/$name/" -e "/@ABHAENGIGKEITEN@/{r $lauf/abhaengigkeiten" -e 'd}' "$ziel/modul.pom.xml" >"$ziel/$name/pom.xml"
	done
	printf 'kotlinVersion=%s\nblfVersion=%s\nmodule=%s\norg.gradle.jvmargs=-Xmx1g\nkotlin.compiler.execution.strategy=in-process\n' \
		"$kotlin" "$version" "${module//$'\n'/,}" >"$ziel/gradle.properties"
	mkdir -p "$ziel/gradle" "$ziel/ordnung"
	sed 's|</configuration>|<trusted-artifacts><trust group="io.github.pt9912.openiam"/><trust group="probe.ordnung"/></trusted-artifacts></configuration>|' \
		"$root/gradle/verification-metadata.xml" >"$ziel/gradle/verification-metadata.xml"
	printf '%s\n' "$paare" >"$ziel/ordnung/paare"
	for version_x in $paare; do
		mkdir -p "$ziel/ordnung/probe/ordnung/x/$version_x"
		printf '<project><modelVersion>4.0.0</modelVersion><groupId>probe.ordnung</groupId><artifactId>x</artifactId><version>%s</version><packaging>pom</packaging></project>\n' \
			"$version_x" >"$ziel/ordnung/probe/ordnung/x/$version_x/x-$version_x.pom"
	done
}

# mit_gradle <verbraucher> <ablage> <home> <task>...: ohne Netz; Distribution und Cache sind die des Klons.
mit_gradle() {
	local ziel="$1" ablage="$2" home="$3"
	shift 3
	rc=0
	env -u JAVA_TOOL_OPTIONS -u JDK_JAVA_OPTIONS -u _JAVA_OPTIONS -u JAVA_OPTS -u GRADLE_OPTS HOME="$home" JAVA_HOME="$java_home" \
		GRADLE_USER_HOME="$klon/.cache-gradle" "$klon/gradlew" -p "$ziel" --no-daemon --console=plain --offline \
		--dependency-verification strict "-Duser.home=$home" "-Dorg.gradle.java.installations.paths=$java_home" \
		-Dorg.gradle.java.installations.auto-detect=false -Dorg.gradle.java.installations.auto-download=false \
		"-Pablage=$ablage" "$@" >"$ziel.gradle.log" 2>&1 || rc=$?
}

# mit_maven <verbraucher> <ablage> <home> <option>...: io.github.pt9912.openiam liegt vor dem Lauf in keinem Cache.
mit_maven() {
	local ziel="$1" ablage="$2" home="$3"
	shift 3
	rc=0
	rm -rf "$m2/io/github/pt9912/openiam"
	env -u JAVA_TOOL_OPTIONS -u JDK_JAVA_OPTIONS -u _JAVA_OPTIONS -u MAVEN_ARGS HOME="$home" JAVA_HOME="$java_home" \
		MAVEN_OPTS="-Xmx1g -Duser.home=$home" "$maven/bin/mvn" -B -C -f "$ziel/pom.xml" "-Dmaven.repo.local=$m2" \
		"-Dablage=file://$ablage" "-Dblf.version=$version" "-Dkotlin.version=$kotlin" \
		-Dkotlin.compiler.daemon=false "$@" compile \
		>"$ziel.maven.log" 2>&1 || rc=$?
}
# Gegenproben laufen ohne Netz; die Ablage ist auch dann lesbar.
ohne_netz=(-o -Daether.offline.protocols=file)

# programme <verbraucher> <zusatz im Klassenpfad> <werkzeug>: startet die drei Programme und haelt jedes JAR von
# io.github.pt9912.openiam Byte fuer Byte gegen die Ablage.
programme() {
	local ziel="$1" zusatz="$2" werkzeug="$3" name programm zelle pfad klassenpfad befund jar modul herkunft="" gezaehlt=0
	for name in anwendung alle testkit; do
		case "$name" in
		anwendung) programm=AnwendungKt zelle=$4 ;;
		alle) programm=TypenKt zelle=$4 ;;
		testkit) programm=TestkitKt zelle=V-12 ;;
		esac
		befund=""
		klassenpfad="$(cat "$ziel/$name/klassenpfad.txt")"
		"$java" -cp "$klassenpfad:$ziel/$name/$zusatz" "$programm" >"$lauf/programm" 2>&1 ||
			befund="$(head -n 3 "$lauf/programm" | tr '\n' ' ')"
		[ "$name" != anwendung ] || grep -qF "Version $version" "$lauf/programm" || befund="$befund andere Version"
		ergebnis "$zelle" "$werkzeug: $name" "$befund"
		while IFS= read -r -d : pfad; do
			jar="${pfad##*/}"
			case "$jar" in
			blf-*.jar | open-iam-*.jar)
				modul="${jar%-"$version".jar}"
				gezaehlt=$((gezaehlt + 1))
				cmp -s "$pfad" "$abgelegt/io/github/pt9912/openiam/$modul/$version/$jar" || herkunft="$herkunft $pfad"
				;;
			*)
				case "$pfad" in "$m2"/* | "$klon"/.cache-gradle/* | "$ziel"/*) ;; *) herkunft="$herkunft $pfad" ;; esac
				;;
			esac
		done <<<"$klassenpfad:"
	done
	[ "$gezaehlt" -gt 0 ] || herkunft="kein JAR der Ablage im Klassenpfad"
	ergebnis V-13 "$werkzeug: jedes JAR stammt aus der Ablage" "$herkunft"
}

# scheitert <zelle> <gegenstand> <log> <erwarteter Text>: die Gegenprobe ist rot und nennt ihren Grund.
scheitert() {
	local befund=""
	[ "$rc" -ne 0 ] || befund="der Verbraucher gelingt"
	grep -qE -- "$4" "$3" || befund="$befund ohne '$4': $(tail -n 5 "$3" | tr '\n' ' ')"
	ergebnis "$1" "Gegenprobe $2" "$befund"
}

# kopie <name>: eine veraenderbare Kopie der Version; $k ist ihr Gruppenverzeichnis.
kopie() {
	kopie="$lauf/kopie-$1"
	cp -R "$abgelegt" "$kopie"
	k="$kopie/io/github/pt9912/openiam"
}

if [ "$umfang" = alles ]; then
	verbraucher_anlegen "$lauf/gradle"
	verbraucher_anlegen "$lauf/maven"

	mit_gradle "$lauf/gradle" "$abgelegt" "$lauf/home-leer" klassenpfad ordnung
	if [ "$rc" -eq 0 ]; then
		ergebnis V-4 "Ordnung in Gradle" ""
		programme "$lauf/gradle" build/classes/kotlin/main Gradle V-10
	else
		ergebnis V-10 "Gradle" "Exit $rc: $(grep -A 8 'went wrong' "$lauf/gradle.gradle.log" | tr '\n' ' ')"
	fi
	mit_maven "$lauf/maven" "$abgelegt" "$lauf/home-leer"
	if [ "$rc" -eq 0 ]; then
		programme "$lauf/maven" target/classes Maven V-11
	else
		ergebnis V-11 "Maven" "Exit $rc: $(grep -F '[ERROR]' "$lauf/maven.maven.log" | head -n 4 | tr '\n' ' ')"
	fi

	kopie transitiv
	rm -r "$k/blf-rules"
	mit_gradle "$lauf/gradle" "$kopie" "$lauf/home-leer" :anwendung:klassenpfad
	scheitert V-10 "ohne das transitive Modul blf-rules" "$lauf/gradle.gradle.log" 'Could not find io.github.pt9912.openiam:blf-rules:'

	kopie bom
	pom="$k/blf-bom/$version/blf-bom-$version.pom"
	awk '/<dependency>/ { block = $0; drin = 1; next } drin { block = block "\n" $0
		if (/<\/dependency>/) { if (block !~ />blf-policy</) print block; drin = 0 } next } { print }' "$pom" >"$pom.neu"
	mv "$pom.neu" "$pom"
	sha1sum "$pom" | cut -d ' ' -f 1 >"$pom.sha1"
	mit_maven "$lauf/maven" "$kopie" "$lauf/home-leer" "${ohne_netz[@]}"
	scheitert V-11 "ohne den BOM-Eintrag von blf-policy" "$lauf/maven.maven.log" "dependencies.dependency.version' for io.github.pt9912.openiam:blf-policy:jar is missing"

	kopie testkit
	pom="$k/blf-testing/$version/blf-testing-$version.pom"
	sed -i -e '/<dependencies>/,/<\/dependencies>/d' -e '/published-with-gradle-metadata/d' "$pom"
	sha1sum "$pom" | cut -d ' ' -f 1 >"$pom.sha1"
	rm "${pom%.pom}.module"
	mit_gradle "$lauf/gradle" "$kopie" "$lauf/home-leer" :testkit:klassenpfad
	scheitert V-12 "Testkit ohne transitive Abhaengigkeiten, Gradle" "$lauf/gradle.gradle.log" "[Uu]nresolved reference|[Cc]annot access"
	mit_maven "$lauf/maven" "$kopie" "$lauf/home-leer" "${ohne_netz[@]}" -pl testkit
	scheitert V-12 "Testkit ohne transitive Abhaengigkeiten, Maven" "$lauf/maven.maven.log" "[Uu]nresolved reference|[Cc]annot access"

	# Eine leere Ablage; die Version liegt allein in ~/.m2 des gestellten Benutzers
	mkdir -p "$lauf/leere-ablage" "$lauf/home-m2/.m2"
	cp -R "$abgelegt" "$lauf/home-m2/.m2/repository"
	mit_gradle "$lauf/gradle" "$lauf/leere-ablage" "$lauf/home-m2" klassenpfad
	scheitert V-13 "leere Ablage, Version in ~/.m2, Gradle" "$lauf/gradle.gradle.log" "Could not find io.github.pt9912.openiam:blf-bom:"
	mit_maven "$lauf/maven" "$lauf/leere-ablage" "$lauf/home-m2" "${ohne_netz[@]}"
	scheitert V-13 "leere Ablage, Version in ~/.m2, Maven" "$lauf/maven.maven.log" "io.github.pt9912.openiam:blf-bom:pom:"
fi

if [ "$fehler" -gt 0 ]; then
	echo "vorabversion-probe: $fehler Befunde" >&2
	exit 1
fi
echo "vorabversion-probe: jede Zelle PASS an ${commit:0:12}"

#!/usr/bin/env bash
# lokaler-stempel-probe.sh — Faelle L1 bis L14 der lokalen Stempel von make build-tools-verify und make docs-check-host
# (SPEC-513 Anm. 6 Nr. 11; ADR-0211) und der Pruefung der Ausnahmen davor (SPEC-080; ADR-0221).
# Aufruf: lokaler-stempel-probe.sh
# Zusage: Je Gruppe liegt eine Kopie von lokaler-stempel.sh, d-check-gestempelt.sh und build-tools-verify.sh in einem
# temporaeren git-Baum; Werkzeuge, gradle.sh und d-check sind Stellvertreter, die jeden Start vermerken und mit dem
# gestellten Ausgang enden. Ein Fall haelt Exit und ob ein Programm startete. Jeder Fall einer Aenderung haelt zuerst,
# dass der Stand davor uebernommen wird, dann, dass die Pruefung faehrt. solid-check.sh ist im Baum der Dokumente ein
# Stellvertreter, der seine Starts fuer sich vermerkt; L14 haelt ihre Zahl, Argumente und Folge, auch zu
# listen-pruefen.sh. L12 liest die Rezepte des echten Baums.
# Kopplung: Eine weitere Datei im Merkmal der Build-Werkzeuge bekommt ihren Fall in l3.
# Aufrufer: make stempel-probe als Satz fixtures-lokaler-stempel-probe; ein passender Stempel wird uebernommen.
# Exit 0: jeder Fall wie erwartet. Exit 1: mindestens ein Fall anders. Exit 2: der Aufbau scheitert.
# Grenze: Die echten Werkzeuge, solid-check.sh und d-check laufen nicht; welche Dateien sie lesen, belegt die Probe nicht.
set -euo pipefail

wurzel="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
tmp="$(mktemp -d)"
fehler=0
faelle=0
rc=0
trap 'rc=$?; chmod -R u+rwX "$tmp"; rm -rf "$tmp"; [ "$rc" -eq 0 ] && exit 0
	[ "$rc" -eq 1 ] && [ "$fehler" -gt 0 ] && exit 1
	echo "lokaler-stempel-probe: Aufbau gescheitert (Exit $rc)" >&2; exit 2' EXIT
export GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null
export GIT_AUTHOR_NAME=probe GIT_AUTHOR_EMAIL=probe@example.invalid GIT_COMMITTER_NAME=probe \
	GIT_COMMITTER_EMAIL=probe@example.invalid
# Die Probe laeuft selbst aus make; make -n in l12 beginnt ohne dessen Optionen.
unset MAKEFLAGS MAKELEVEL MFLAGS DCHECK_CARRIER

# ist <Name> <Ist> <Soll>: ein Fall.
ist() {
	faelle=$((faelle + 1))
	[ "$2" = "$3" ] || { echo "lokaler-stempel-probe: $1: \"$2\", erwartet \"$3\"" >&2; fehler=$((fehler + 1)); }
}

# stellvertreter <Datei> <Ausgabe>: vermerkt Start und Argumente in $x/starts, fuehrt $x/waehrend aus, falls es liegt,
# und gibt <Ausgabe> aus.
stellvertreter() {
	mkdir -p "$(dirname "$1")"
	cat >"$1" <<-PROGRAMM
		#!/bin/sh
		echo "\${0##*/} \$*" >>"$x/starts"
		[ ! -e "$x/waehrend" ] || . "$x/waehrend"
		echo '$2'
	PROGRAMM
	chmod +x "$1"
}

# baum <build-tools-verify|docs-check-host>: $t ist der Baum, $x die Ablage daneben, $s der Stempel der Pruefung.
baum() {
	pruefung="$1" t="$tmp/baum" x="$tmp/ablage"
	s="$t/.harness/state/lokaler-stempel/$pruefung"
	mkdir -p "$t/tools/repo" "$t/.harness/state/bin" "$t/gradle/wrapper" "$t/stempel" "$t/docs" "$x"
	cp "$wurzel/tools/repo/"{lokaler-stempel.sh,d-check-gestempelt.sh,build-tools-verify.sh} "$t/tools/repo/"
	: >"$x/starts"
	echo 0 >"$x/ausgang"
	printf 'state/\n' >"$t/.harness/.gitignore"
	printf '/.cache-gradle/\n' >"$t/.gitignore"
	case "$pruefung" in
	build-tools-verify) werkzeuge ;;
	docs-check-host) dokumente ;;
	esac
	git -C "$t" init -q
	git -C "$t" add -A
	git -C "$t" commit -qm Anfang
}

werkzeuge() {
	local dist="$t/.cache-gradle/wrapper/dists"
	printf '%s\n' '# Pins' 'jdk21|21.0|u|p' 'maven|3.1|u|p' 'shellcheck|0.1|u|p' 'bats|1.1|u|p' \
		>"$t/tools/repo/tool-pins.txt"
	printf 'distributionUrl=https\\://example.invalid/gradle-9.1-bin.zip\n' \
		>"$t/gradle/wrapper/gradle-wrapper.properties"
	printf 'jar\n' >"$t/gradle/wrapper/gradle-wrapper.jar"
	printf 'default=21\n' >"$t/gradle/jvm-targets.properties"
	printf 'org.gradle.parallel=true\n' >"$t/gradle.properties"
	stellvertreter "$t/gradlew" unbenutzt
	stellvertreter "$t/tools/repo/gradle.sh" 'Gradle 9.1'
	printf 'read -r ausgang <"%s/ausgang"\nexit "$ausgang"\n' "$x" >>"$t/tools/repo/gradle.sh"
	stellvertreter "$x/jdk21-21.0/bin/java" 'openjdk version "21.0"'
	stellvertreter "$x/jdk21-21.0/bin/javap" 21.0
	stellvertreter "$x/jdk21-21.0/bin/javac" 'javac 21.0'
	stellvertreter "$x/maven-3.1/bin/mvn" 'Apache Maven 3.1 (x)'
	stellvertreter "$x/shellcheck-0.1/shellcheck" 'version: 0.1'
	stellvertreter "$x/bats-1.1/bin/bats" 'Bats 1.1'
	stellvertreter "$x/jdk21-21.0/bin/zusatz" zusatz
	mkdir -p "$x/jdk21-21.0/lib" "$x/jdk21-21.0/conf" "$x/dist/bin" "$dist" "$t/.harness/state/tools"
	printf 'zwoelfzeichen' >"$x/jdk21-21.0/lib/daten"
	printf 'conf\n' >"$x/jdk21-21.0/conf/daten"
	printf 'gradle\n' >"$x/dist/bin/daten"
	for name in jdk21-21.0 maven-3.1 shellcheck-0.1 bats-1.1; do ln -s "$x/$name" "$t/.harness/state/tools/$name"; done
	ln -s "$x/dist" "$dist/gradle-9.1-bin"
}

# programm <Ausgabe>: d-check als Stellvertreter mit dem Ausgang aus $x/ausgang.
programm() {
	stellvertreter "$t/.harness/state/bin/d-check" "$1"
	printf 'read -r ausgang <"%s/ausgang"\nexit "$ausgang"\n' "$x" >>"$t/.harness/state/bin/d-check"
}

dokumente() {
	: >"$x/ausnahmen"
	echo 0 >"$x/ausnahmen-ausgang"
	printf 'echo "$*" >>"%s/ausnahmen"\nread -r ausgang <"%s/ausnahmen-ausgang"\nexit "$ausgang"\n' "$x" "$x" \
		>"$t/tools/repo/solid-check.sh"
	echo 0 >"$x/listen-ausgang"
	mkdir -p "$t/tools/repo/aufzeichnung"
	printf 'read -r ausgang <"%s/listen-ausgang"\nexit "$ausgang"\n' "$x" >"$t/tools/repo/aufzeichnung/listen-pruefen.sh"
	programm 'd-check: 0 Befund(e)'
	printf 'links: [docs]\n' >"$t/.d-check.yml"
	printf '# Seite\n' >"$t/docs/Seite.md"
	printf 'Bild\n' >"$t/docs/bild.txt"
	printf 'Quelle\n' >"$t/docs/quelle.txt"
	ln -s bild.txt "$t/docs/verweis"
	printf 'format 1\n' >"$t/stempel/einheit"
}

# lauf [<Argument>...]: die Pruefung; Exit in RC, Ausgabe in AUS, LIEF sagt, ob ein Programm startete.
lauf() {
	local vorher skript=build-tools-verify.sh
	[ "$pruefung" = build-tools-verify ] || skript=d-check-gestempelt.sh
	vorher="$(wc -l <"$x/starts")"
	RC=0 LIEF=nein
	AUS="$(bash "$t/tools/repo/$skript" "$@" 2>&1)" || RC=$?
	[ "$(wc -l <"$x/starts")" = "$vorher" ] || LIEF=ja
}

gestempelt() { [ -e "$s" ] && echo ja || echo nein; }

# lauf_ist <Name> <Exit> <gestartet> <Stempel danach>
lauf_ist() { ist "$1: Exit, gestartet, Stempel danach" "$RC $LIEF $(gestempelt)" "$2 $3 $4"; }

# faehrt <Name> <Befehl>...: Der Stand davor wird uebernommen, nach dem Befehl faehrt die Pruefung.
faehrt() {
	local name="$pruefung, $1"
	shift
	lauf
	lauf_ist "$name, davor" 0 nein ja
	"$@"
	lauf
	lauf_ist "$name" 0 ja ja
}

anhaengen() { printf '# geaendert\n' >>"$t/$1"; }
neu() { mkdir -p "$(dirname "$1")" && printf 'neu\n' >"$1"; }

l1() {
	baum "$1"
	lauf
	lauf_ist "$1, L1 erster Lauf" 0 ja ja
	lauf
	lauf_ist "$1, L1 zweiter Lauf" 0 nein ja
	ist "$1, L1 Ausgabe" "$(grep -c "^$1: uebernommen PASS (.harness/state/lokaler-stempel/$1, [0-9a-f]\{64\})\$" \
		<<<"$AUS" || true)" "1"
	ist "$1, L1 git status" "$(git -C "$t" status --porcelain)" ""
}

# gleich_gross <Datei> <Text gleicher Laenge>: anderer Inhalt bei gleicher Groesse.
gleich_gross() { printf '%s' "$2" >"$1"; }
groesser() { printf x >>"$d" && touch -d 2020-01-01 "$d"; }
zeit_zurueck() {
	touch -r "$d" "$x/zeit"
	gleich_gross "$d" "ZWOELFzeichenx"
	touch -r "$x/zeit" "$d"
}
umziehen() {
	mv "$x/jdk21-21.0" "$x/jdk-anders"
	ln -sfn "$x/jdk-anders" "$t/.harness/state/tools/jdk21-21.0"
	d="$x/jdk-anders/lib/daten"
}
# durch_verweis: ein Verweis mit Rechten, Groesse und Aenderungszeit der Datei an ihrer Stelle.
durch_verweis() {
	touch -r "$d" "$x/zeit"
	mv "$d" "$x/ersatz01"
	ln -s "../../ersatz01" "$d"
	touch -h -r "$x/zeit" "$d"
}

l2() {
	local d
	baum build-tools-verify
	d="$x/jdk21-21.0/lib/daten"
	lauf
	touch -d 2020-01-01 "$d"
	lauf
	faehrt "L2 andere Groesse, gleiche Aenderungszeit" groesser
	faehrt "L2 andere Aenderungszeit" touch -d 2021-01-01 "$d"
	faehrt "L2 Aenderungszeit zurueckgesetzt" zeit_zurueck
	faehrt "L2 Verweis auf ein anderes Verzeichnis" umziehen
	faehrt "L2 Programm ohne Ausfuehrbit" chmod a-x "$x/jdk-anders/bin/zusatz"
	faehrt "L2 Datei umbenannt" mv "$x/jdk-anders/bin/zusatz" "$x/jdk-anders/bin/zusaty"
	faehrt "L2 Verzeichnis umbenannt" mv "$x/jdk-anders/conf" "$x/jdk-anders/cong"
	faehrt "L2 Rechte wie ein Verweis" chmod 777 "$d"
	faehrt "L2 Datei durch einen Verweis ersetzt" durch_verweis
	faehrt "L2 Datei fehlt" rm "$d"
	faehrt "L2 neue Datei" neu "$x/jdk-anders/lib/neu"
	faehrt "L2 maven" neu "$x/maven-3.1/neu"
	faehrt "L2 shellcheck" neu "$x/shellcheck-0.1/neu"
	faehrt "L2 bats" neu "$x/bats-1.1/neu"
	faehrt "L2 Gradle-Distribution" neu "$x/dist/bin/neu"
}

cache_verweis() { mv "$t/.cache-gradle" "$x/cache" && ln -s "$x/cache" "$t/.cache-gradle"; }

l3() {
	local datei
	baum build-tools-verify
	lauf
	for datei in tools/repo/build-tools-verify.sh tools/repo/lokaler-stempel.sh tools/repo/tool-pins.txt \
		tools/repo/gradle.sh gradlew gradle/wrapper/gradle-wrapper.properties gradle/wrapper/gradle-wrapper.jar \
		gradle/jvm-targets.properties gradle.properties; do
		faehrt "L3 $datei" anhaengen "$datei"
	done
	for datei in gradle/wrapper/neu .mvn/maven.config gradle/gradle-daemon-jvm.properties; do
		faehrt "L3 $datei neu" neu "$t/$datei"
		faehrt "L3 $datei" anhaengen "$datei"
	done
	faehrt "L3 gradlew ohne Ausfuehrbit" chmod a-x "$t/gradlew"
	for datei in init.gradle init.gradle.kts gradle.properties init.d/a.gradle; do
		faehrt "L3 .cache-gradle/$datei" neu "$t/.cache-gradle/$datei"
	done
	faehrt "L3 .cache-gradle/init.d/ mit Verweis ins Leere" ln -s fehlt "$t/.cache-gradle/init.d/b.gradle"
	faehrt "L3 .cache-gradle ist ein Verweis" cache_verweis
}

l4() {
	baum docs-check-host
	lauf
	faehrt "L4 Markdown geaendert" anhaengen docs/Seite.md
	faehrt "L4 .d-check.yml geaendert" anhaengen .d-check.yml
	faehrt "L4 andere Datei geaendert" anhaengen docs/quelle.txt
	faehrt "L4 neue Datei" neu "$t/docs/neu.md"
	faehrt "L4 neue Datei geaendert" anhaengen docs/neu.md
	faehrt "L4 Datei umbenannt" mv "$t/docs/quelle.txt" "$t/docs/quellf.txt"
	faehrt "L4 Modus geaendert" chmod a+x "$t/docs/Seite.md"
	faehrt "L4 Verweis zeigt auf eine andere Datei" ln -sfn Seite.md "$t/docs/verweis"
	faehrt "L4 verlinkte Datei geloescht" rm "$t/docs/bild.txt"
	faehrt "L4 Verweis ins Leere" ln -sfn bild.txt "$t/docs/verweis"
	faehrt "L7 anderes d-check" programm 'd-check: 0 Befund(e), andere Version'

	# Zuletzt: Mit einem eigenen Repository im Baum entsteht kein Stempel mehr.
	git init -q "$t/docs/eigen"
	neu "$t/docs/eigen/Seite.md"
	git -C "$t/docs/eigen" add -A
	git -C "$t/docs/eigen" commit -qm Anfang
	lauf
	lauf_ist "L4 eigenes Repository im Baum" 0 ja nein
	anhaengen docs/eigen/Seite.md
	lauf
	lauf_ist "L4 Datei im eigenen Repository geaendert" 0 ja nein
}

l5_l6() {
	baum docs-check-host
	lauf
	anhaengen stempel/einheit
	lauf
	lauf_ist "L5 Inhalt unter stempel/ geaendert" 0 nein ja
	faehrt "L5 Modus unter stempel/ geaendert" chmod a+x "$t/stempel/einheit"
	faehrt "L5 Datei unter stempel/ geloescht" rm "$t/stempel/einheit"
	faehrt "L6 vor dem Commit" anhaengen docs/Seite.md
	# versioniert, obwohl .gitignore sie nennt: Allein der Index dieses Baums fuehrt sie.
	printf '/docs/erzwungen.txt\n' >>"$t/.gitignore"
	printf 'erzwungen\n' >"$t/docs/erzwungen.txt"
	git -C "$t" add -f docs/erzwungen.txt
	lauf
	git -C "$t" add -A
	git -C "$t" commit -qm Zweiter
	lauf
	lauf_ist "L6 geaenderte Datei committet" 0 nein ja
	# Der Push-Hook ruft make mit dem Git-Kontext seines Aufrufers.
	mkdir "$tmp/fremd"
	git -C "$tmp/fremd" init -q
	GIT_DIR="$tmp/fremd/.git" GIT_INDEX_FILE="$tmp/fremd/.git/index" lauf
	lauf_ist "Fremder Git-Kontext" 0 nein ja
}

# l8_l11 <Pruefung>: Ablauf und Form des Stempels.
l8_l11() {
	local datei=gradle.properties andere=docs-check-host code
	baum "$1"
	[ "$1" = build-tools-verify ] || datei=docs/Seite.md andere=build-tools-verify
	lauf
	cp "$t/$datei" "$x/davor"
	for code in 1 2; do
		anhaengen "$datei"
		echo "$code" >"$x/ausgang"
		# build-tools-verify endet mit 2 allein an einer Pin-Datei in falscher Form.
		if [ "$1 $code" = "build-tools-verify 2" ]; then
			cp "$t/tools/repo/tool-pins.txt" "$x/pins"
			echo 'bats|1.1' >>"$t/tools/repo/tool-pins.txt"
		fi
		lauf
		lauf_ist "$1, L8 Exit $code" "$code" ja nein
		lauf
		lauf_ist "$1, L8 Exit $code, noch einmal" "$code" ja nein
		echo 0 >"$x/ausgang"
		cp "$x/davor" "$t/$datei"
		[ ! -e "$x/pins" ] || cp "$x/pins" "$t/tools/repo/tool-pins.txt"
		lauf
		lauf_ist "$1, L8 nach Exit $code wieder der gruene Stand" 0 ja ja
	done

	# L9: Das Programm aendert die Datei selbst.
	anhaengen "$datei"
	printf 'echo waehrend >>"%s"\n' "$t/$datei" >"$x/waehrend"
	lauf
	lauf_ist "$1, L9 Datei waehrend des Laufs geaendert" 0 ja nein
	rm "$x/waehrend"
	lauf
	lauf_ist "$1, L9 danach" 0 ja ja

	# L11
	cp "$s" "$x/stempel"
	: >"$s"
	lauf
	lauf_ist "$1, L11 Stempel leer" 0 ja ja
	head -n 3 "$x/stempel" >"$s"
	lauf
	lauf_ist "$1, L11 Stempel abgeschnitten" 0 ja ja
	sed "s/^pruefung .*/pruefung $andere/" "$x/stempel" >"$s"
	lauf
	lauf_ist "$1, L11 Stempel der anderen Pruefung" 0 ja ja
	chmod 000 "$s"
	lauf
	lauf_ist "$1, L11 Stempel nicht lesbar" 0 ja ja
	ist "$1, L11 Stempel danach" "$(cmp -s "$s" "$x/stempel" && echo gleich || echo anders)" gleich

	# L10
	if [ "$1" = build-tools-verify ]; then chmod 000 "$x/jdk21-21.0/lib"; else mv "$t/.git" "$x/git"; fi
	for code in 0 0 1; do
		echo "$code" >"$x/ausgang"
		lauf
		lauf_ist "$1, L10 Merkmal nicht bildbar, Pruefung mit $code" "$code" ja nein
	done
}

l12() {
	local aus
	aus="$(make -C "$wurzel" --no-print-directory -n docs-check-host)"
	ist "L12 Dokupruefung ruft den gestempelten Aufruf" "$(grep -cxF '"tools/repo/d-check-gestempelt.sh"' <<<"$aus" || true)" 1
	ist "L12 d-check-verify davor ruft das abgelegte Programm" \
		"$(grep -c '^"\.harness/state/bin/d-check" --print-mk ' <<<"$aus" || true)" 1
	aus="$(make -C "$wurzel" --no-print-directory -n docs-check)"
	ist "L12 make docs-check ohne Stempel" "$(grep -c gestempelt <<<"$aus" || true)" 0
}

l13() {
	baum docs-check-host
	lauf --print-mk "a b"
	lauf_ist "L13 mit Argument" 0 ja nein
	ist "L13 Argumente" "$(tail -n 1 "$x/starts")" "d-check --print-mk a b"
	lauf
	lauf --hilfe
	lauf_ist "L13 mit Argument und Stempel" 0 ja ja
	echo 1 >"$x/ausgang"
	lauf --hilfe
	lauf_ist "L13 mit Argument, Exit 1" 1 ja ja
	rm "$t/.harness/state/bin/d-check"
	lauf
	ist "L13 ohne Programm: Exit" "$RC" 2
	ist "L13 ohne Programm: Meldung" "$(grep -c 'make dcheck-fetch' <<<"$AUS" || true)" 1
}

# l14: die Ausnahmen vor dem Stempel, bei jedem Aufruf ohne Argument.
l14() {
	baum docs-check-host
	lauf
	: >"$x/ausnahmen"
	lauf
	lauf_ist "L14 Stempel gueltig, Ausnahmen gruen" 0 nein ja
	ist "L14 Stempel gueltig: Starts der Ausnahmen" "$(cat "$x/ausnahmen")" --nur-ausnahmen
	ist "L14 Uebernahme" "$(grep -c '^docs-check-host: uebernommen PASS' <<<"$AUS" || true)" 1
	echo 2 >"$x/ausnahmen-ausgang"
	lauf
	lauf_ist "L14 Stempel gueltig, Ausnahmen Exit 2" 2 nein ja
	ist "L14 Ausnahmen Exit 2: keine Uebernahme" "$(grep -c uebernommen <<<"$AUS" || true)" 0
	echo 0 >"$x/ausnahmen-ausgang"
	echo 2 >"$x/listen-ausgang"
	lauf
	lauf_ist "L14 Stempel gueltig, Listen der Klassenauswahl Exit 2" 2 nein ja
	echo 2 >"$x/ausnahmen-ausgang"
	: >"$x/ausnahmen"
	lauf --hilfe
	lauf_ist "L14 mit Argument" 0 ja ja
	ist "L14 mit Argument: Starts der Ausnahmen" "$(cat "$x/ausnahmen")" ""
	rm "$s"
	lauf
	lauf_ist "L14 ohne Stempel, Ausnahmen Exit 2" 2 nein nein
}

# nebenher <Name> <Funktion> [<Argument>]: in einer Subshell mit eigenem $tmp; ohne Zaehler ist der Aufbau gescheitert.
NEBENHER=()
nebenher() {
	local name="$1"
	shift
	NEBENHER+=("$name")
	mkdir "$tmp/n-$name"
	(
		tmp="$tmp/n-$name" faelle=0 fehler=0
		"$@"
		printf '%s %s\n' "$faelle" "$fehler" >"$tmp/zaehler"
	) &
}
for p in build-tools-verify docs-check-host; do
	nebenher "l1-$p" l1 "$p"
	nebenher "l8-$p" l8_l11 "$p"
done
for f in l2 l3 l4 l5_l6 l12 l13 l14; do nebenher "$f" "$f"; done
wait
for name in "${NEBENHER[@]}"; do
	[ -s "$tmp/n-$name/zaehler" ] || { echo "lokaler-stempel-probe: $name ohne Ergebnis" >&2; exit 2; }
	read -r n_faelle n_fehler <"$tmp/n-$name/zaehler"
	faelle=$((faelle + n_faelle)) fehler=$((fehler + n_fehler))
done

echo "lokaler-stempel-probe: $faelle Faelle, $fehler anders als erwartet"
[ "$fehler" -eq 0 ] || exit 1

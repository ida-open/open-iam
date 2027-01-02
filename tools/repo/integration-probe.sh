#!/usr/bin/env bash
# integration-probe.sh — Faelle des Rahmens der Integrationsstufe (SPEC-542 Anm. 10 Nr. 1 a), 2 bis 5, 8 b) und 9;
# ADR-0102, ADR-0213).
# Aufruf: integration-probe.sh
# Zusage: Je Fall liegt eine Kopie von stempel.sh in einem temporaeren git-Baum mit einem Adapter `adapter`, dessen
# Huelle (build/stempel/integration/), Dateien ausserhalb der Huelle, die die Compose-Datei einbringt (gemeinsam/), und
# dem Bericht von make contract-test; das Laufskript der Einheiten ist ein
# Stellvertreter, der seine Aufrufe protokolliert und mit PROBE_RC endet, `docker` ein Stellvertreter, der seinen Aufruf
# vermerkt. Geprueft werden: die Form der Compose-Datei (stempel.sh form) je verbotener Form und die erlaubten; der Hash
# je eingebrachter Form, je Eingang der Generator-Einheit und gegen eine Datei ausserhalb; die Vorbedingungen von
# stempel.sh integration ohne Aufruf von docker und ohne Aenderung von stempel/; Lauf, Uebernahme jedes
# passenden Stempels ohne docker, Stichprobe allein mit STICHPROBE_INTEGRATION, Loeschen und die Reihenfolge Generator
# vor Integration; die Generator-Einheit eines Projekts ohne Huelle mit zwei Paaren
# (Eingaenge, Lauf, Uebernahme, Abweichung); STICHPROBE in make test; stempel.sh check fuer Stempel und die Zeilen
# „Umgestellte Adapter“ und „Teilweise umgestellte Adapter“; integration-test.sh ddl und ddl-schreiben gegen einen
# Stellvertreter von docker, der das Schema als DDL kopiert (Paare und Migrationspaare: Aufruf, Abweichung je DDL,
# Gegenprobe je DDL, Form, Schreiben aus Datei und Verzeichnis); der Vergleich der Vertragsfaelle (integration-test.sh vergleich); die Umgebung, mit der
# `gradle.sh test` Gradle startet (ohne docker, DOCKER_HOST ins Leere); die Stufengrenze des Klassenpfads
# (openiam.integration) an einem gestellten Gradle-Build; der Probelauf mit Aufzeichnung (jede Einheit faehrt, stempel/
# bleibt) und der Agent der Aufzeichnung allein mit Schalter.
# Jeder Fall prueft Exit UND eine Meldung oder einen Zustand.
# Aufrufer: make stempel-probe als Satz fixtures-integration-probe; ein passender Stempel wird uebernommen.
# Exit 0: jeder Fall wie erwartet. Exit 1: mindestens ein Fall anders. Exit 2: der Aufbau scheitert.
# Grenze: Docker laeuft nicht; dass integration-test.sh Compose, Gradle und den Generator richtig ruft, belegt allein
# make integration-test.
set -euo pipefail

wurzel="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
tmp="$(mktemp -d)"
fehler=0
faelle=0
trap 'rc=$?; rm -rf "$tmp"; [ "$rc" -eq 0 ] && exit 0; [ "$rc" -eq 1 ] && [ "$fehler" -gt 0 ] && exit 1
	echo "integration-probe: Aufbau gescheitert (Exit $rc)" >&2; exit 2' EXIT
export GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null
unset STICHPROBE STICHPROBE_INTEGRATION OPENIAM_AUFZEICHNUNG OPENIAM_DURCHSTICH_ABDECKUNG

ki=integration-adapter-jdk21
kd=ddl-adapter
bild='postgres:19-alpine@sha256:cac45fb483caee3668946088a1c0532db89d5285c28dbfeac889b4068296e06f'
kopf='{"gate":"contract-test","status":"PASS","befunde":['

# ist <Name> <Ist> <Soll>: ein Fall.
ist() {
	faelle=$((faelle + 1))
	[ "$2" = "$3" ] || { echo "integration-probe: $1: \"$2\", erwartet \"$3\"" >&2; fehler=$((fehler + 1)); }
}

# compose_gut: eine Compose-Datei mit jeder Form, die eine Datei einbringt, und den erlaubten Schreibweisen.
compose_gut() {
	cat <<EOF
# Kommentar mit \$ und { [
x-gemeinsam:
  hinweis: frei
services:
  archive:
    image: $bild
    mem_limit: 512m
    cpus: 1
    env_file:
      - ../../../gemeinsam/umgebung.env
    environment:
      ESCAPE: "\$\$HOME"
    entrypoint:
      - sh
      - -ec
      - |
        exec docker-entrypoint.sh "\$\$@"
    volumes:
      - daten:/var/lib/postgresql
      - ../../../gemeinsam/pg_hba.conf:/etc/pg_hba.conf:ro
      - ../../../gemeinsam/verzeichnis:/verzeichnis:ro
      - type: bind
        source: ../../../gemeinsam/lang.conf
        target: /lang.conf
      - type: tmpfs
        target: /tmp
    configs:
      - eintrag
    secrets:
      - geheim
    healthcheck:
      test:
        - CMD-SHELL
        - pg_isready
volumes:
  daten:
configs:
  eintrag:
    file: ../../../gemeinsam/conf.txt
secrets:
  geheim:
    file: ../../../gemeinsam/geheim.txt
EOF
}

# baum: ein frischer Baum mit stempel.sh, Stellvertreter-Laufskript, dem Adapter, Huelle, Bericht und Spezifikation;
# $t ist seine Wurzel, $a das Integrationsverzeichnis, $p das Protokoll, $d der Vermerk des docker-Aufrufs.
baum() {
	t="$tmp/baum"
	a="$t/adapter/src/integration"
	p="$tmp/protokoll"
	d="$tmp/docker-gerufen"
	rm -rf "$t" "$p" "$d"
	mkdir -p "$t/tools/repo/integration" "$a/fixtures/ddl" "$t/gemeinsam/verzeichnis" "$t/stempel" "$t/spec" "$t/anderes" \
		"$t/build/stempel/integration" "$t/build/reports/contract-test"
	cp "$wurzel/tools/repo/"{stempel.sh,klassenauswahl.sh} "$t/tools/repo/"
	mkdir -p "$t/tools/repo/aufzeichnung" "$t/build-logic/src/main/java/openiam/aufzeichnung" \
		"$t/build-logic/src/main/kotlin"
	printf '%s\t%s\n' einmalig eins.tsv,zwei.tsv wechselnd wechselnd.tsv ausnahmen ausnahmen.tsv erzeugt erzeugt.tsv \
		skripte tools/repo/integration-test.sh,build-logic/src/main/kotlin/openiam.integration.gradle.kts \
		>"$t/tools/repo/aufzeichnung/integration.regelsatz"
	for datei in tools/repo/aufzeichnung/{eins,zwei,wechselnd,ausnahmen,erzeugt,daneben}.tsv \
		build-logic/src/main/java/openiam/aufzeichnung/Quelle.java \
		build-logic/src/main/kotlin/openiam.{klassenauswahl,aufzeichnung,integration}.gradle.kts; do
		echo x >"$t/$datei"
	done
	cat >"$t/tools/repo/integration-test.sh" <<'EOF'
printf '%s\n' "$*" >>"$PROBE_PROTOKOLL"
exit "${PROBE_RC:-0}"
EOF
	printf 'services:\n  generator:\n    image: %s\n' "$bild" >"$t/tools/repo/integration/compose-generator.yaml"
	compose_gut >"$a/compose.yaml"
	for datei in pg_hba.conf umgebung.env lang.conf conf.txt geheim.txt verzeichnis/eins; do
		printf '%s\n' "$datei" >"$t/gemeinsam/$datei"
	done
	printf 'schema\n' >"$a/fixtures/ddl/schema.yaml"
	printf 'ddl\n' >"$a/fixtures/ddl/schema.sql"
	printf 'quelle\n' >"$t/adapter/Quelle.kt"
	printf 'anders\n' >"$t/anderes/Datei.kt"
	printf '   **Umgestellte Adapter:** `adapter`.\n   **Teilweise umgestellte Adapter:** keine.\n' \
		>"$t/spec/specification.md"
	printf 'build/\n' >"$t/.gitignore"
	mkdir -p "$t/gradle"
	printf 'default=21\nsupported=21\n' >"$t/gradle/jvm-targets.properties"
	git -C "$t" init -q
	git -C "$t" add -A
	printf 'projekt\t:adapter\tadapter\nnutzt\tadapter\n' >"$t/build/stempel/integration/$ki"
	printf '%s\n' "$ki" "$kd" >"$t/build/stempel/einheiten"
	echo 0 >"$t/build/reports/contract-test/laufstatus"
	printf '%s\n]}\n' "$kopf" >"$t/build/reports/contract-test/contract-test.json"
	mkdir -p "$tmp/bin"
	printf '#!/bin/sh\n: >"%s"\nexit 0\n' "$d" >"$tmp/bin/docker"
	chmod +x "$tmp/bin/docker"
}

# lauf [<argumente>]: stempel.sh integration; Ausgabe in $AUS, Exit in $RC.
lauf() {
	RC=0
	AUS="$(PATH="$tmp/bin:$PATH" PROBE_PROTOKOLL="$p" bash "$t/tools/repo/stempel.sh" integration "$@" 2>&1)" || RC=$?
}

# meldung <Name> <Text>: $AUS enthaelt den Text.
meldung() {
	ist "$1: Meldung" "$(grep -qF -- "$2" <<<"$AUS" && echo ja || echo nein)" ja
}

# docker_gerufen <Name> <ja|nein>
docker_gerufen() {
	local ist=nein
	[ ! -e "$d" ] || ist=ja
	ist "$1: docker gerufen" "$ist" "$2"
}

# gefahren: Art der Einheiten, die das Laufskript seit dem letzten Loeschen des Protokolls fuhr, durch Leerzeichen.
gefahren() {
	[ ! -e "$p" ] || cut -d ' ' -f1 "$p" | paste -sd ' '
}

# stempel_stand: Inhalt von stempel/ als eine Zeile je Datei mit Pruefsumme.
stempel_stand() {
	(cd "$t/stempel" && find . -type f -exec sha256sum {} + | sort)
}

# hash <kennung>: Hash der Einheit ohne Lauf.
hash() {
	bash "$t/tools/repo/stempel.sh" integration-hash "$1"
}

# --- Form der Compose-Datei (Nr. 3) ---

# form_fall <Name> <Soll-Exit> <Meldung> : Compose-Datei aus stdin.
form_fall() {
	local rc=0 aus
	cat >"$a/compose.yaml"
	git -C "$t" add adapter/src/integration/compose.yaml
	aus="$(bash "$t/tools/repo/stempel.sh" form adapter/src/integration/compose.yaml 2>&1)" || rc=$?
	ist "Form $1: Exit" "$rc" "$2"
	[ -z "$3" ] || ist "Form $1: Meldung" "$(grep -qF -- "$3" <<<"$aus" && echo ja || echo nein)" ja
}

baum
form_fall "erlaubte Formen" 0 "quelle gemeinsam/pg_hba.conf" < <(compose_gut)
for quelle in umgebung.env lang.conf conf.txt geheim.txt verzeichnis; do
	form_fall "Quelle $quelle" 0 "quelle gemeinsam/$quelle" < <(compose_gut)
done
# verletzt <Name> <Meldung> <sed-Ausdruck auf die erlaubte Datei>
verletzt() {
	form_fall "$1" 2 "$2" < <(compose_gut | sed "$3")
}
verletzt "build" "Dienst-Schluessel build" 's|^    image: .*|&\n    build: .|'
verletzt "extends" "Dienst-Schluessel extends" 's|^    image: .*|&\n    extends: anderer|'
verletzt "fremder Dienst-Schluessel" "Dienst-Schluessel privileged" 's|^    image: .*|&\n    privileged: true|'
verletzt "include" "Schluessel include auf oberster Ebene" 's|^services:|include:\n  - andere.yaml\n&|'
verletzt "name" "Schluessel name auf oberster Ebene" 's|^services:|name: fremd\n&|'
verletzt "driver_opts" "Volume-Schluessel driver_opts" 's|^  daten:|&\n    driver_opts:\n      type: none|'
verletzt "external" "Volume-Schluessel external" 's|^  daten:|&\n    external: true|'
verletzt "type image" "Volume type image" 's|^      - type: tmpfs|      - type: image|'
verletzt "Fluss-Mapping" "Fluss-Schreibweise" 's|^    cpus: 1|    cpus: 1\n    labels: {a: b}|'
verletzt "Fluss-Liste" "Fluss-Schreibweise" 's|^        - CMD-SHELL|        - [CMD-SHELL]|'
verletzt "Fluss-Dienst" "Fluss-Schreibweise" 's|^services:|&\n  zweiter: {image: x}|'
verletzt "\${...}" "Interpolation" 's|- ../../../gemeinsam/pg_hba.conf:|- ${OPENIAM_DIR:?}/pg_hba.conf:|'
verletzt "\$NAME" "Interpolation" 's|ESCAPE: "\$\$HOME"|ESCAPE: "$HOME"|'
verletzt "Anker" "Anker" 's|^x-gemeinsam:|x-gemeinsam: \&gemeinsam|'
verletzt "Tag" "Tag" 's|^    cpus: 1|    cpus: !!str 1|'
verletzt "mem_limit als Liste" "mem_limit" 's|^    mem_limit: 512m|    mem_limit:\n      - 512m|'
verletzt "configs ohne file" "configs" 's|^    file: ../../../gemeinsam/conf.txt|    content: frei|'
verletzt "Quelle ausserhalb" "liegt nicht versioniert im Repository" 's|- ../../../gemeinsam/pg_hba.conf:|- ../../../../pg_hba.conf:|'
verletzt "absolute Quelle" "liegt nicht versioniert im Repository" 's|- ../../../gemeinsam/pg_hba.conf:|- /etc/pg_hba.conf:|'
baum
printf 'neu\n' >"$a/unversioniert.conf"
form_fall "unversionierte Quelle" 2 "liegt nicht versioniert" < <(compose_gut | sed 's|- ../../../gemeinsam/pg_hba.conf:|- ./unversioniert.conf:|')

# --- Eingaenge (Nr. 3 c), Nr. 8 b)) ---

# eingang <Name> <Kennung> <Pfad unter $t> <aendert|gleich>
eingang() {
	local vorher nachher
	baum
	vorher="$(hash "$2")"
	printf '# x\n' >>"$t/$3"
	nachher="$(hash "$2")"
	ist "Eingang $1" "$([ "$vorher" != "$nachher" ] && echo aendert || echo gleich)" "$4"
}
eingang "kurze Form" "$ki" gemeinsam/pg_hba.conf aendert
eingang "Verzeichnis" "$ki" gemeinsam/verzeichnis/eins aendert
eingang "lange Form" "$ki" gemeinsam/lang.conf aendert
eingang "env_file" "$ki" gemeinsam/umgebung.env aendert
eingang "configs" "$ki" gemeinsam/conf.txt aendert
eingang "secrets" "$ki" gemeinsam/geheim.txt aendert
eingang "Compose-Datei" "$ki" adapter/src/integration/compose.yaml aendert
eingang "Huelle" "$ki" adapter/Quelle.kt aendert
eingang "Laufskript" "$ki" tools/repo/integration-test.sh aendert
eingang "Auswahl je Testklasse" "$ki" tools/repo/klassenauswahl.sh aendert
for datei in integration.regelsatz {eins,zwei,wechselnd,ausnahmen,erzeugt}.tsv; do
	eingang "Regel der Auswahl $datei" "$ki" "tools/repo/aufzeichnung/$datei" aendert
done
eingang "Werkzeug der Auswahl" "$ki" build-logic/src/main/java/openiam/aufzeichnung/Quelle.java aendert
eingang "Plugin der Integration" "$ki" build-logic/src/main/kotlin/openiam.integration.gradle.kts aendert
eingang "Liste ohne Regelsatz" "$ki" tools/repo/aufzeichnung/daneben.tsv gleich
eingang "ausserhalb" "$ki" anderes/Datei.kt gleich
eingang "Generator: Schema" "$kd" adapter/src/integration/fixtures/ddl/schema.yaml aendert
eingang "Generator: DDL" "$kd" adapter/src/integration/fixtures/ddl/schema.sql aendert
eingang "Generator: Image" "$kd" tools/repo/integration/compose-generator.yaml aendert
eingang "Generator: Laufskript" "$kd" tools/repo/integration-test.sh aendert
eingang "Generator: ausserhalb" "$kd" adapter/Quelle.kt gleich

# --- Vorbedingungen (Nr. 4): Exit 2 vor docker, stempel/ unveraendert ---

# vorbedingung <Name> <Meldung> [<projekt>]: Aenderung am Baum vorher ueber $1-spezifische Befehle des Aufrufers.
vorbedingung() {
	local vorher
	vorher="$(stempel_stand)"
	lauf "${@:3}"
	ist "Vorbedingung $1: Exit" "$RC" 2
	meldung "Vorbedingung $1" "$2"
	docker_gerufen "Vorbedingung $1" nein
	ist "Vorbedingung $1: stempel/" "$(stempel_stand)" "$vorher"
	ist "Vorbedingung $1: keine Einheit gefahren" "$([ -e "$p" ] && echo ja || echo nein)" nein
}
baum
printf 'format 1\neinheit %s\nhash %s\nergebnis PASS\n' "$ki" "$(printf '%064d' 1)" >"$t/stempel/$ki"
rm -rf "$t/build/stempel/integration"
vorbedingung "ohne Huelle" "build/stempel/integration fehlt"
baum
rm "$t/build/reports/contract-test/laufstatus"
vorbedingung "ohne laufstatus" "laufstatus ist nicht 0"
baum
echo 1 >"$t/build/reports/contract-test/laufstatus"
vorbedingung "laufstatus 1" "laufstatus ist nicht 0"
baum
printf '{"gate":"contract-test","status":"FAIL","befunde":[\n]}\n' >"$t/build/reports/contract-test/contract-test.json"
vorbedingung "Bericht ohne PASS" "keinen Status PASS"
baum
rm "$t/build/reports/contract-test/contract-test.json"
vorbedingung "ohne Bericht" "keinen Status PASS"
baum
export STICHPROBE_INTEGRATION=test-blf-testing-jdk21
vorbedingung "fremde Kennung in STICHPROBE_INTEGRATION" "keine Integrations- oder Generator-Einheit"
unset STICHPROBE_INTEGRATION
baum
compose_gut | sed 's|- type: tmpfs|- type: image|' >"$a/compose.yaml"
vorbedingung "Form verletzt" "Volume type image"
baum
compose_gut | sed 's|^    image: .*|&\n    build: .|' >"$a/compose.yaml"
vorbedingung "Form verletzt (build)" "Dienst-Schluessel build"
baum
RC=0
AUS="$(PATH="$tmp/bin:$PATH" bash "$t/tools/repo/stempel.sh" integration anderer 2>&1)" || RC=$?
ist "Vorbedingung Projekt ohne Huelle: Exit" "$RC" 2
meldung "Vorbedingung Projekt ohne Huelle" "keine Huelle einer Einheit von anderer"

# STICHPROBE in make test nennt keine Einheit nach Nr. 2 oder Nr. 8 b).
for k in "$ki" "$kd"; do
	baum
	mkdir -p "$tmp/lauf/huelle"
	: >"$tmp/lauf/werte"
	printf '%s\n' "$k" >"$tmp/lauf/stichprobe"
	RC=0
	AUS="$(bash "$t/tools/repo/stempel.sh" plan "$tmp/lauf" 2>&1)" || RC=$?
	ist "STICHPROBE $k in make test: Exit" "$RC" 2
	meldung "STICHPROBE $k in make test" "STICHPROBE_INTEGRATION mit make integration-test"
	rm -rf "$tmp/lauf"
done

# --- Lauf, Uebernahme, Stichprobe, Loeschen (Nr. 4, Nr. 8 b)) ---

baum
lauf
ist "Lauf ohne Stempel: Exit" "$RC" 0
ist "Lauf ohne Stempel: Reihenfolge" "$(cut -d ' ' -f1 "$p" | tr '\n' ' ')" "ddl integration "
ist "Lauf ohne Stempel: Stempel Integration" "$(sed -n 's/^hash //p' "$t/stempel/$ki")" "$(hash "$ki")"
ist "Lauf ohne Stempel: Stempel Generator" "$(sed -n 's/^hash //p' "$t/stempel/$kd")" "$(hash "$kd")"
ist "Lauf ohne Stempel: kein Bericht neben dem Stempel" "$(ls "$t/stempel" | tr '\n' ' ')" "$kd $ki "
docker_gerufen "Lauf ohne Stempel" ja
rm -f "$p" "$d"
vorher="$(stempel_stand)"
lauf
ist "Aggregat mit Stempeln: Exit" "$RC" 0
ist "Aggregat mit Stempeln: keine Einheit gefahren" "$(gefahren)" ""
for k in "$ki" "$kd"; do meldung "Aggregat mit Stempeln, $k" "$k uebernommen PASS"; done
docker_gerufen "Aggregat mit Stempeln" nein
ist "Aggregat mit Stempeln: stempel/" "$(stempel_stand)" "$vorher"
rm -f "$p" "$d"
lauf adapter
ist "Projekt mit Stempeln: Exit" "$RC" 0
ist "Projekt mit Stempeln: keine Einheit gefahren" "$([ -e "$p" ] && echo ja || echo nein)" nein
docker_gerufen "Projekt mit Stempeln" nein
rm -f "$p"
for k in "$ki" "$kd"; do
	touch -d 2020-01-01 "$t/stempel/$k"
	vorher="$(stat -c '%i %Y' "$t/stempel/$k")"
	rm -f "$p"
	STICHPROBE_INTEGRATION="$k" lauf
	ist "Stichprobe PASS $k: allein sie gefahren" "$(gefahren)" "${k%%-*}"
	ist "Stichprobe PASS $k: Exit" "$RC" 0
	meldung "Stichprobe PASS $k" "$k stichprobe PASS"
	ist "Stichprobe PASS $k: Stempel nicht neu geschrieben" "$(stat -c '%i %Y' "$t/stempel/$k")" "$vorher"
done
for k in "$ki" "$kd"; do
	cp "$t/stempel/$k" "$tmp/ohne-summe"
	sed -i '3a messdatei '"$(printf '%064d' 1)" "$t/stempel/$k"
	lauf adapter
	meldung "Stempel $k mit Pruefsumme einer Messdatei" "$k gelaufen PASS"
	ist "Stempel $k mit Pruefsumme einer Messdatei: neu ohne sie" \
		"$(cmp -s "$tmp/ohne-summe" "$t/stempel/$k" && echo ja || echo nein)" ja
done
for k in "$ki" "$kd"; do
	rm "$t/stempel/$k"
	rm -f "$p"
	STICHPROBE_INTEGRATION="$k" lauf
	meldung "STICHPROBE_INTEGRATION $k ohne passenden Stempel" "$k gelaufen PASS"
	ist "STICHPROBE_INTEGRATION $k ohne passenden Stempel: gefahren" "$(gefahren)" "${k%%-*}"
	ist "STICHPROBE_INTEGRATION $k ohne passenden Stempel: Stempel" \
		"$(sed -n 's/^hash //p' "$t/stempel/$k" 2>/dev/null)" "$(hash "$k")"
done
for k in "$ki" "$kd"; do
	[ "$k" = "$ki" ] && anderer="$kd" || anderer="$ki"
	for fall in "1 1" "3 2"; do
		lauf
		rm -f "$p"
		STICHPROBE_INTEGRATION="$k" PROBE_RC="${fall% *}" lauf
		ist "Stichprobe $k, Laufskript mit ${fall% *}: Exit" "$RC" "${fall#* }"
		ist "Stichprobe $k, Laufskript mit ${fall% *}: gefahren" "$(gefahren)" "${k%%-*}"
		ist "Stichprobe $k, Laufskript mit ${fall% *}: allein ihr Stempel geloescht" "$(ls "$t/stempel")" "$anderer"
	done
done
rm -f "$p"
PROBE_RC=3 lauf
ist "Lauf ERROR: Exit" "$RC" 2
ist "Lauf ERROR: kein Stempel" "$([ -e "$t/stempel/$kd" ] && echo ja || echo nein)" nein
baum
lauf
printf 'x' >>"$t/gemeinsam/pg_hba.conf"
rm -f "$p"
lauf adapter
ist "Eingang geaendert: gefahren" "$(cut -d ' ' -f1 "$p")" integration
ist "Eingang geaendert: neuer Stempel" "$(sed -n 's/^hash //p' "$t/stempel/$ki")" "$(hash "$ki")"
for fall in "$ki gemeinsam/pg_hba.conf" "$kd tools/repo/integration/compose-generator.yaml"; do
	k="${fall% *}"
	[ "$k" = "$ki" ] && anderer="$kd" || anderer="$ki"
	printf '# x\n' >>"$t/${fall#* }"
	rm -f "$p"
	lauf
	ist "Aggregat, Eingang von $k geaendert: Exit" "$RC" 0
	ist "Aggregat, Eingang von $k geaendert: allein sie gefahren" "$(gefahren)" "${k%%-*}"
	meldung "Aggregat, Eingang von $k geaendert" "$anderer uebernommen PASS"
	ist "Aggregat, Eingang von $k geaendert: neuer Stempel" "$(sed -n 's/^hash //p' "$t/stempel/$k")" "$(hash "$k")"
done

# --- make stempel-check (Nr. 5, Nr. 9) ---

# check_fall <Name> <Soll-Exit> <Meldung>
check_fall() {
	local rc=0 aus
	aus="$(bash "$t/tools/repo/stempel.sh" check 2>&1)" || rc=$?
	ist "check $1: Exit" "$rc" "$2"
	[ -z "$3" ] || ist "check $1: Meldung" "$(grep -qF -- "$3" <<<"$aus" && echo ja || echo nein)" ja
}
baum
lauf
check_fall "gueltige Stempel" 0 ""
for k in "$ki" "$kd"; do
	cp "$t/stempel/$k" "$tmp/ohne-summe"
	sed -i '3a messdatei '"$(printf '%064d' 1)" "$t/stempel/$k"
	check_fall "Stempel $k mit Pruefsumme einer Messdatei" 1 "stempel/$k: Zeile 4 ist nicht 'ergebnis PASS'"
	cp "$tmp/ohne-summe" "$t/stempel/$k"
done
printf 'x' >>"$t/gemeinsam/pg_hba.conf"
check_fall "ungueltiger Stempel" 0 "$ki Stempel ungueltig"
rm "$t/stempel/$kd"
check_fall "fehlender Stempel" 0 "$kd ohne Stempel"
baum
lauf
for fremd in durchstich-referenzanwendung-jdk21 e2e-embedded-referenzanwendung; do
	printf 'format 1\neinheit %s\nhash %064d\nergebnis PASS\n' "$fremd" 1 >"$t/stempel/$fremd"
	check_fall "Stempel $fremd" 1 "ist kein Stempel einer Einheit"
	rm "$t/stempel/$fremd"
done
compose_gut | sed 's|- type: tmpfs|- type: image|' >"$a/compose.yaml"
check_fall "Form verletzt" 1 "Form der Compose-Datei verletzt"
baum
lauf
# spec_zeilen <Umgestellte Adapter> <Teilweise umgestellte Adapter>: schreibt beide Zeilen der gestellten Spezifikation.
spec_zeilen() {
	printf '   **Umgestellte Adapter:** %s\n   **Teilweise umgestellte Adapter:** %s\n' "$1" "$2" \
		>"$t/spec/specification.md"
}
spec_zeilen keine. keine.
check_fall "Quellsatz ohne Zeile" 1 "fehlt unter Umgestellte Adapter und unter Teilweise umgestellte Adapter"
spec_zeilen keine. '`adapter`.'
check_fall "Quellsatz unter Teilweise" 0 ""
spec_zeilen '`adapter`.' '`adapter`.'
check_fall "Quellsatz unter beiden" 1 "nennt adapter unter Umgestellte Adapter und unter Teilweise umgestellte Adapter"
spec_zeilen '`adapter`, `zweiter`.' keine.
check_fall "Zeile ohne Quellsatz" 1 "nennt zweiter unter Umgestellte Adapter"
spec_zeilen '`adapter`.' '`zweiter`.'
check_fall "Teilweise ohne Quellsatz" 1 "nennt zweiter unter Teilweise umgestellte Adapter"
printf '   **Umgestellte Adapter:** `adapter`.\n' >"$t/spec/specification.md"
check_fall "Zeile Teilweise fehlt" 1 "Zeile Teilweise umgestellte Adapter fehlt"
rm "$t/spec/specification.md"
check_fall "Zeile fehlt" 1 "Zeile Umgestellte Adapter fehlt"

# --- Aufzeichnung: ein Probelauf faehrt jede Einheit und laesst stempel/ byte-gleich ---

baum
lauf
for zustand in gueltig ungueltig; do
	[ "$zustand" = gueltig ] || printf '# x\n' >>"$t/adapter/Quelle.kt"
	vorher="$(stempel_stand)"
	for rc in 0 1; do
		rm -f "$p" "$d"
		OPENIAM_AUFZEICHNUNG=1 PROBE_RC="$rc" lauf
		ist "Aufzeichnung, Stempel $zustand, Lauf $rc: Exit" "$RC" "$rc"
		ist "Aufzeichnung, Stempel $zustand, Lauf $rc: gefahren" "$(gefahren)" "ddl integration"
		ist "Aufzeichnung, Stempel $zustand, Lauf $rc: stempel/" "$(stempel_stand)" "$vorher"
		meldung "Aufzeichnung, Stempel $zustand, Lauf $rc" "$ki Probelauf mit Aufzeichnung"
	done
done
ist "Aufzeichnung: ungueltiger Stempel bleibt ungueltig" \
	"$([ "$(sed -n 's/^hash //p' "$t/stempel/$ki")" = "$(hash "$ki")" ] && echo gueltig || echo ungueltig)" ungueltig
baum
OPENIAM_AUFZEICHNUNG=ja vorbedingung "Aufzeichnung mit fremdem Wert" "OPENIAM_AUFZEICHNUNG=ja"
OPENIAM_AUFZEICHNUNG=1 OPENIAM_DURCHSTICH_ABDECKUNG=x vorbedingung "Aufzeichnung und Abdeckung" "schliessen sich aus"

# --- Stempel schreibt allein der Lauf mit Freigabe oder der volle ohne Auswahl ---

for zustand in ohne mit; do
	baum
	[ "$zustand" = ohne ] || lauf
	rm -f "$p" "$d"
	OPENIAM_KLASSENAUSWAHL_MODUS=freigabelauf vorbedingung "Freigabelauf, $zustand Stempel" "make klassenauswahl-freigabe"
	OPENIAM_KLASSENAUSWAHL_MODUS=voll vorbedingung "voller Lauf aus der Umgebung, $zustand Stempel" "nennt VOLLER_LAUF"
	OPENIAM_KLASSENAUSWAHL_MODUS=anders vorbedingung "fremder Modus, $zustand Stempel" "erwartet auswahl, aus oder leer"
	OPENIAM_KLASSENAUSWAHL_ABLAGE=/x vorbedingung "fremde Ablage, $zustand Stempel" "gilt nicht fuer make integration-test"
	OPENIAM_DURCHSTICH_ABDECKUNG=x vorbedingung "Messlauf, $zustand Stempel" "make durchstich-abdeckung"
done
baum
OPENIAM_KLASSENAUSWAHL_MODUS=aus lauf
ist "voller Lauf ohne Auswahl: Stempel" "$(sed -n 's/^hash //p' "$t/stempel/$ki")" "$(hash "$ki")"
baum
rm "$t/tools/repo/aufzeichnung/zwei.tsv"
vorbedingung "Liste des Regelsatzes fehlt" "Regeln der Auswahl sind nicht lesbar"

# --- Klasseneintraege und voller Lauf (Nr. 13 g) und h)) ---

# baum_frei: baum mit einer Zeile in freigabe.tsv fuer $ki, committet; das Laufskript legt den Bericht der Einheit ab und
# haelt seinen Modus in $modi fest. PROBE_AN=1 berichtet eine Aufzeichnung.
modi="$tmp/modi"
voller="$t/build/reports/integration-test/voller-lauf.tsv"
commit_t() {
	git -C "$t" add -A
	GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null git -C "$t" -c user.name=probe -c user.email=probe@example.invalid \
		commit -qm "$1" --allow-empty
}
baum_frei() {
	baum
	rm -f "$modi"
	mkdir -p "$t/tools/repo/aufzeichnung"
	printf '%s\tx\n' "$ki" >"$t/tools/repo/aufzeichnung/freigabe.tsv"
	cat >"$t/tools/repo/integration-test.sh" <<'EOF'
printf '%s\n' "$*" >>"$PROBE_PROTOKOLL"
printf '%s %s\n' "$1" "${OPENIAM_KLASSENAUSWAHL_MODUS:-ohne}" >>"$PROBE_MODI"
if [ "$1" = integration ]; then
	b="${BASH_SOURCE[0]%/*}/../../build/reports/integration-test/$3"
	mkdir -p "$b"
	an=aus
	[ -z "${PROBE_AN:-}" ] || an=an
	echo "Aufzeichnung $an" >"$b/aufzeichnung.txt"
	echo "Auswahl: $3, Modus voll, Aufzeichnung $an, Uebernahme $an" >"$b/auswahl.txt"
fi
exit "${PROBE_RC:-0}"
EOF
	export PROBE_MODI="$modi"
	commit_t probe
}
# modus <art>: der Modus, mit dem das Laufskript diese Art zuletzt fuhr.
modus() {
	sed -n "s/^$1 //p" "$modi" | tail -n 1
}
baum_frei
lauf
ist "Freigabe: Modus" "$(modus integration)" auswahl
ist "Freigabe: Stempel" "$(sed -n 's/^hash //p' "$t/stempel/$ki")" "$(hash "$ki")"
printf '# x\n' >>"$t/adapter/Quelle.kt"
rm -f "$p" "$d"
lauf
ist "Freigabe, allein diese Einheit: gefahren" "$(gefahren)" integration
docker_gerufen "Freigabe, allein diese Einheit" nein
# Voller Lauf: an Welle und Release-Kandidat die Einheit mit Eintraegen trotz Stempel, im Release jede.
for fall in welle-closure:integration release-kandidat:integration "release:ddl integration"; do
	baum_frei
	lauf
	commit_t stempel
	vorher="$(stempel_stand)"
	rm -f "$p"
	VOLLER_LAUF="${fall%%:*}" check_fall "${fall%%:*} ohne Lauf" 1 "kein voller Lauf ${fall%%:*}"
	VOLLER_LAUF="${fall%%:*}" lauf
	ist "${fall%%:*}: Exit" "$RC" 0
	ist "${fall%%:*}: gefahren" "$(gefahren)" "${fall#*:}"
	ist "${fall%%:*}: Modus" "$(modus integration)" voll
	ist "${fall%%:*}: stempel/" "$(stempel_stand)" "$vorher"
	VOLLER_LAUF="${fall%%:*}" check_fall "${fall%%:*}" 0 ""
done
VOLLER_LAUF=welle-closure check_fall "andere Angabe" 1 "nennt nicht 'angabe welle-closure'"
commit_t spaeter
VOLLER_LAUF=release check_fall "anderer Commit" 1 "nennt nicht 'commit"
check_fall "ohne Angabe" 0 ""
VOLLER_LAUF=anders check_fall "fremde Angabe" 2 "VOLLER_LAUF=anders"
VOLLER_LAUF=release PROBE_AN=1 lauf
VOLLER_LAUF=release check_fall "Nachweis mit Aufzeichnung" 1 "ohne vollen Lauf ohne Aufzeichnung und Uebernahme"
printf 'neu\n' >"$t/anderes/neu"
VOLLER_LAUF=release lauf
VOLLER_LAUF=release check_fall "geaenderter Arbeitsbaum" 1 "nennt nicht 'arbeitsbaum sauber'"
rm "$t/anderes/neu"
VOLLER_LAUF=release PROBE_RC=1 lauf
ist "voller Lauf rot: Exit" "$RC" 1
ist "voller Lauf rot: Stempel geloescht" "$(ls "$t/stempel")" ""
VOLLER_LAUF=release check_fall "voller Lauf rot" 1 "nennt nicht 'ergebnis PASS'"
# Ohne passenden Stempel schreibt der volle Lauf auch keinen.
VOLLER_LAUF=release lauf
ist "voller Lauf ohne Stempel: kein neuer" "$(ls "$t/stempel")" ""
baum_frei
VOLLER_LAUF=welle-closure vorbedingung "voller Lauf eines Projekts" "allein fuer make integration-test" adapter
VOLLER_LAUF=anders vorbedingung "fremde Angabe" "VOLLER_LAUF=anders"
VOLLER_LAUF=release OPENIAM_AUFZEICHNUNG=1 vorbedingung "voller Lauf mit Aufzeichnung" "allein fuer make integration-test"
# Die Stichprobe einer Einheit mit Eintraegen faehrt voll, mit und ohne passenden Stempel, und schreibt keinen.
for zustand in mit ohne; do
	baum_frei
	lauf
	[ "$zustand" = mit ] || rm "$t/stempel/$ki"
	vorher="$(stempel_stand)"
	rm -f "$p"
	STICHPROBE_INTEGRATION="$ki" lauf
	ist "Stichprobe mit Eintraegen, $zustand Stempel: gefahren" "$(gefahren)" integration
	ist "Stichprobe mit Eintraegen, $zustand Stempel: Modus" "$(modus integration)" voll
	ist "Stichprobe mit Eintraegen, $zustand Stempel: stempel/" "$(stempel_stand)" "$vorher"
done
ist "voller Lauf: Bericht nur mit Angabe" "$([ -e "$voller" ] && echo ja || echo nein)" nein
unset PROBE_MODI

# --- Generator-Einheit ohne Huelle und mit zwei Paaren (Nr. 8 b)) ---

# baum_p: baum mit einem Projekt zweig/persistenz ohne Huelle, Paaren eins/ und zwei/, dem Migrationspaar drei/ und
# einer Datei daneben.
kp=ddl-persistenz
baum_p() {
	local m q="$t/zweig/persistenz/src/integration/fixtures/ddl"
	baum
	mkdir -p "$q/eins" "$q/zwei/module" "$q/drei"
	printf 'eins\n' >"$q/eins/schema.yaml"
	printf 'ddl eins\n' >"$q/eins/schema.sql"
	printf 'zwei\n' >"$q/zwei/schema.yaml"
	printf 'ddl zwei\n' >"$q/zwei/schema.sql"
	printf 'modul\n' >"$q/zwei/module/modul.yaml"
	for m in before.yaml after.yaml up.sql down.sql; do printf 'drei %s\n' "$m" >"$q/drei/$m"; done
	git -C "$t" add -A
	printf '%s\n' "$ki" "$kd" "$kp" >"$t/build/stempel/einheiten"
}
for f in eins/schema.yaml:aendert eins/schema.sql:aendert zwei/schema.yaml:aendert zwei/schema.sql:aendert \
	drei/before.yaml:aendert drei/after.yaml:aendert drei/up.sql:aendert drei/down.sql:aendert \
	zwei/module/modul.yaml:gleich; do
	baum_p
	vorher="$(hash "$kp")"
	printf '# x\n' >>"$t/zweig/persistenz/src/integration/fixtures/ddl/${f%%:*}"
	ist "Eingang ohne Huelle ${f%%:*}" "$([ "$vorher" != "$(hash "$kp")" ] && echo aendert || echo gleich)" "${f#*:}"
done
baum_p
vorher="$(hash "$kp")"
sed -i 's/sha256:c/sha256:d/' "$t/tools/repo/integration/compose-generator.yaml"
ist "Eingang ohne Huelle: Digest" "$([ "$vorher" != "$(hash "$kp")" ] && echo aendert || echo gleich)" aendert
baum_p
lauf
ist "ohne Huelle: Exit" "$RC" 0
ist "ohne Huelle: Reihenfolge" "$(cut -d ' ' -f1,2 "$p" | tr '\n' ' ')" \
	"ddl adapter ddl zweig/persistenz integration adapter "
ist "ohne Huelle: Stempel" "$(sed -n 's/^hash //p' "$t/stempel/$kp")" "$(hash "$kp")"
ist "ohne Huelle: keine Integrationseinheit" "$(ls "$t/stempel" | tr '\n' ' ')" "$kd $kp $ki "
check_fall "ohne Huelle, Zeile ohne das Projekt" 0 ""
rm -f "$p" "$d"
lauf persistenz
ist "ohne Huelle, Projekt mit Stempel: Exit" "$RC" 0
meldung "ohne Huelle, Projekt mit Stempel" "$kp uebernommen PASS"
docker_gerufen "ohne Huelle, Projekt mit Stempel" nein
STICHPROBE_INTEGRATION="$kp" PROBE_RC=1 lauf
ist "ohne Huelle, Abweichung: Exit" "$RC" 1
ist "ohne Huelle, Abweichung: Stempel geloescht" "$([ -e "$t/stempel/$kp" ] && echo ja || echo nein)" nein
check_fall "ohne Huelle, ohne Stempel" 0 "$kp ohne Stempel"

# --- integration-test.sh ddl und ddl-schreiben gegen einen Stellvertreter von docker (Nr. 8 b)) ---

# Der Stellvertreter schreibt schema.sql als Kopie von schema.yaml des eingebundenen Verzeichnisses, mit `schema
# migrate` up.sql als before.yaml mit after.yaml und down.sql als after.yaml mit before.yaml; mit PROBE_GEN_RC ungleich
# 0 scheitert er; mit PROBE_MIGRATE_PROTOKOLL vermerkt er jeden migrate-Aufruf, die Quelle des Mounts als X.
mkdir -p "$tmp/gen/bin"
cat >"$tmp/gen/bin/docker" <<'STELLVERTRETER'
#!/bin/sh
[ "$1" = image ] && exit 0
[ "${PROBE_GEN_RC:-0}" -eq 0 ] || exit "$PROBE_GEN_RC"
for a in "$@"; do
	case "$a" in type=bind,source=*) q="${a#type=bind,source=}" && q="${q%%,target=*}" ;; esac
done
case " $* " in
*" schema migrate "*)
	[ -z "${PROBE_MIGRATE_PROTOKOLL:-}" ] || echo "$*" | sed 's|source=[^,]*,|source=X,|' >>"$PROBE_MIGRATE_PROTOKOLL"
	cat "$q/before.yaml" "$q/after.yaml" >"$q/up.sql"
	cat "$q/after.yaml" "$q/before.yaml" >"$q/down.sql"
	;;
*) cp "$q/schema.yaml" "$q/schema.sql" ;;
esac
STELLVERTRETER
chmod +x "$tmp/gen/bin/docker"
g2="$tmp/gen/baum"
gf="$g2/proj/src/integration/fixtures/ddl"
# gen_baum: Laufskript und Projekt proj mit den Paaren eins/ und zwei/, je DDL gleich dem Schema.
gen_baum() {
	rm -rf "${g2:?}"
	mkdir -p "$g2/tools/repo" "$gf/eins" "$gf/zwei"
	cp "$wurzel/tools/repo/integration-test.sh" "$g2/tools/repo/integration-test.sh"
	for n in eins zwei; do
		printf '%s\n' "$n" >"$gf/$n/schema.yaml"
		printf '%s\n' "$n" >"$gf/$n/schema.sql"
	done
}
# gen_mig: gen_baum mit dem Migrationspaar mig/, Hin- und Rueckweg wie vom Stellvertreter erzeugt.
gen_mig() {
	gen_baum
	mkdir -p "$gf/mig"
	printf 'vorher\n' >"$gf/mig/before.yaml"
	printf 'nachher\n' >"$gf/mig/after.yaml"
	printf 'vorher\nnachher\n' >"$gf/mig/up.sql"
	printf 'nachher\nvorher\n' >"$gf/mig/down.sql"
}
# gen <Argumente>: integration-test.sh mit dem Stellvertreter; Ausgabe in $AUS, Exit in $RC.
gen() {
	RC=0
	AUS="$(PATH="$tmp/gen/bin:$PATH" bash "$g2/tools/repo/integration-test.sh" "$@" 2>&1)" || RC=$?
}
gen_baum
gen ddl proj bild
ist "ddl zwei Paare gleich: Exit" "$RC" 0
ist "ddl zwei Paare gleich: keine Meldung" "$AUS" ""
printf 'anders\n' >"$gf/zwei/schema.sql"
gen ddl proj bild
ist "ddl Abweichung im zweiten Paar: Exit" "$RC" 1
meldung "ddl Abweichung im zweiten Paar" "ddl/zwei/schema.yaml weicht von schema.sql ab"
ist "ddl Abweichung: erstes Paar nicht genannt" "$(grep -c "ddl/eins/schema.yaml weicht" <<<"$AUS" || true)" 0
gen_baum
printf 'xa\n' >"$gf/eins/schema.yaml"
printf 'Qa\n' >"$gf/eins/schema.sql"
gen ddl proj bild
ist "ddl Gegenprobe greift nicht: Exit" "$RC" 2
meldung "ddl Gegenprobe greift nicht" "Gegenprobe"
gen_baum
rm -f "${gf:?}/zwei/schema.sql"
gen ddl proj bild
ist "ddl ohne schema.sql: Exit" "$RC" 2
meldung "ddl ohne schema.sql" "schema.sql fehlt neben schema.yaml"
gen_baum
rm -rf "${gf:?}"
gen ddl proj bild
ist "ddl ohne Paar: Exit" "$RC" 2
meldung "ddl ohne Paar" "kein Paar schema.yaml und schema.sql"
gen_baum
mkdir -p "$tmp/gen/quelle/eins" "$tmp/gen/quelle/drei"
printf 'neu eins\n' >"$tmp/gen/quelle/eins/schema.yaml"
printf 'neu drei\n' >"$tmp/gen/quelle/drei/schema.yaml"
gen ddl-schreiben proj "$tmp/gen/quelle" bild
ist "ddl-schreiben Verzeichnis: Exit" "$RC" 0
ist "ddl-schreiben Verzeichnis: Paare" "$(cat "$gf"/{drei,eins}/schema.{yaml,sql} | tr '\n' ' ')" \
	"neu drei neu drei neu eins neu eins "
ist "ddl-schreiben Verzeichnis: anderes Paar bleibt" "$(cat "$gf/zwei/schema.sql")" zwei
gen_baum
PROBE_GEN_RC=1 gen ddl-schreiben proj "$tmp/gen/quelle" bild
ist "ddl-schreiben Generator scheitert: Exit" "$RC" 2
ist "ddl-schreiben Generator scheitert: unveraendert" "$(cat "$gf/eins/schema.yaml"; ls "$gf" | tr '\n' ' ')" \
	"eins
eins zwei "
# Migrationspaare: Aufruf von schema migrate, Hin- und Rueckweg je fuer sich, Gegenprobe, Form.
migrate_soll="run --rm --pull never --network none --user $(id -u):$(id -g) --mount type=bind,source=X,target=/schema"
migrate_soll+=" -w /schema bild schema migrate --source=/schema/after.yaml --target=file:/schema/before.yaml"
migrate_soll+=" --dialect=postgresql --target-version=19 --strict --output=/schema/up.sql --generate-rollback"
migrate_soll+=" --rollback-output=/schema/down.sql"
gen_mig
PROBE_MIGRATE_PROTOKOLL="$tmp/gen/migrate" gen ddl proj bild
ist "ddl Migrationspaar gleich: Exit" "$RC" 0
ist "ddl Migrationspaar gleich: keine Meldung" "$AUS" ""
ist "ddl Migrationspaar: Aufruf von schema migrate" "$(cat "$tmp/gen/migrate")" "$migrate_soll"
gen_mig
printf 'anders\n' >"$gf/mig/up.sql"
gen ddl proj bild
ist "ddl Hinweg weicht ab: Exit" "$RC" 1
meldung "ddl Hinweg weicht ab" "ddl/mig/before.yaml weicht von up.sql ab"
ist "ddl Hinweg weicht ab: Rueckweg nicht genannt" "$(grep -c "weicht von down.sql" <<<"$AUS" || true)" 0
gen_mig
printf 'anders\n' >"$gf/mig/down.sql"
gen ddl proj bild
ist "ddl Rueckweg weicht ab: Exit" "$RC" 1
meldung "ddl Rueckweg weicht ab" "ddl/mig/before.yaml weicht von down.sql ab"
ist "ddl Rueckweg weicht ab: Hinweg nicht genannt" "$(grep -c "weicht von up.sql" <<<"$AUS" || true)" 0
gen_mig
printf 'xa\n' >"$gf/mig/before.yaml"
printf '\n' >"$gf/mig/after.yaml"
printf 'Qa\n\n' >"$gf/mig/up.sql"
gen ddl proj bild
ist "ddl Gegenprobe des Hinwegs greift nicht: Exit" "$RC" 2
meldung "ddl Gegenprobe des Hinwegs greift nicht" "Gegenprobe: eine Kopie des DDL $gf/mig/up.sql"
gen_mig
printf '\n' >"$gf/mig/before.yaml"
printf 'xa\n' >"$gf/mig/after.yaml"
printf '\nxa\n' >"$gf/mig/up.sql"
printf 'Qa\n\n' >"$gf/mig/down.sql"
gen ddl proj bild
ist "ddl Gegenprobe des Rueckwegs greift nicht: Exit" "$RC" 2
meldung "ddl Gegenprobe des Rueckwegs greift nicht" "Gegenprobe: eine Kopie des DDL $gf/mig/down.sql"
for f in after.yaml up.sql down.sql; do
	gen_mig
	rm -f "${gf:?}/mig/$f"
	gen ddl proj bild
	ist "ddl Migrationspaar ohne $f: Exit" "$RC" 2
	meldung "ddl Migrationspaar ohne $f" "$f fehlt neben before.yaml"
done
gen_mig
printf 'mig\n' >"$gf/mig/schema.yaml"
printf 'mig\n' >"$gf/mig/schema.sql"
gen ddl proj bild
ist "ddl Paar und Migrationspaar zugleich: Exit" "$RC" 2
meldung "ddl Paar und Migrationspaar zugleich" "ist Paar und Migrationspaar zugleich"
gen_mig
rm -rf "${gf:?}/eins" "${gf:?}/zwei"
gen ddl proj bild
ist "ddl allein ein Migrationspaar: Exit" "$RC" 0
gen_mig
mkdir -p "$tmp/gen/mquelle/mig" "$tmp/gen/mquelle/vier"
printf 'v1\n' >"$tmp/gen/mquelle/mig/before.yaml"
printf 'n1\n' >"$tmp/gen/mquelle/mig/after.yaml"
printf 'vier\n' >"$tmp/gen/mquelle/vier/schema.yaml"
gen ddl-schreiben proj "$tmp/gen/mquelle" bild
ist "ddl-schreiben Migrationspaar: Exit" "$RC" 0
ist "ddl-schreiben Migrationspaar: Dateien" "$(cat "$gf"/mig/{before.yaml,after.yaml,up.sql,down.sql} | tr '\n' ' ')" \
	"v1 n1 v1 n1 n1 v1 "
ist "ddl-schreiben Migrationspaar: Paar daneben" "$(cat "$gf"/vier/schema.{yaml,sql} | tr '\n' ' ')" "vier vier "
rm -f "$tmp/gen/mquelle/mig/after.yaml"
gen_mig
gen ddl-schreiben proj "$tmp/gen/mquelle" bild
ist "ddl-schreiben Migrationspaar ohne after.yaml: Exit" "$RC" 2
ist "ddl-schreiben Migrationspaar ohne after.yaml: unveraendert" "$(cat "$gf/mig/up.sql"; ls "$gf" | tr '\n' ' ')" \
	"vorher
nachher
eins mig zwei "
gen_baum
printf 'datei\n' >"$tmp/gen/datei.yaml"
gen ddl-schreiben proj "$tmp/gen/datei.yaml" bild
ist "ddl-schreiben Datei: Exit" "$RC" 0
ist "ddl-schreiben Datei: Paar" "$(cat "$gf"/schema.{yaml,sql} | tr '\n' ' ')" "datei datei "

# --- Vergleich der Vertragsfaelle (Nr. 2) ---

fall_zeile() { printf '{"ruleId":"%s","portId":"%s","modul":"%s","ergebnis":"PASS"}\n' "$1" "$2" "$3"; }
{
	printf '%s\n' "$kopf"
	fall_zeile DL-01 deletion-log-archive memory
	fall_zeile DL-02 deletion-log-archive memory
	fall_zeile MA-01 durable-mark-archive memory
	fall_zeile AN-01 anderer-port memory
	printf ']}\n'
} >"$tmp/fake.json"
# vergleich_fall <Name> <Soll-Exit> <ruleId:portId ...>
vergleich_fall() {
	local name="$1" soll="$2" rc=0 f
	shift 2
	{
		printf '%s\n' "$kopf"
		for f in "$@"; do fall_zeile "${f%%:*}" "${f#*:}" postgresql; done
		printf ']}\n'
	} >"$tmp/integration.json"
	bash "$wurzel/tools/repo/integration-test.sh" vergleich "$tmp/integration.json" "$tmp/fake.json" "$tmp/ports" \
		>/dev/null 2>&1 || rc=$?
	ist "Vergleich $name" "$rc" "$soll"
}
printf 'deletion-log-archive\ndurable-mark-archive\n' >"$tmp/ports"
vergleich_fall "gleich" 0 DL-01:deletion-log-archive DL-02:deletion-log-archive MA-01:durable-mark-archive
vergleich_fall "Fall fehlt" 1 DL-01:deletion-log-archive MA-01:durable-mark-archive
vergleich_fall "Fall zu viel" 1 DL-01:deletion-log-archive DL-02:deletion-log-archive DL-03:deletion-log-archive \
	MA-01:durable-mark-archive
vergleich_fall "Port nicht im Fake-Lauf" 1 DL-01:deletion-log-archive DL-02:deletion-log-archive \
	MA-01:durable-mark-archive XX-01:fremder-port
vergleich_fall "ohne Fall" 1
vergleich_fall "Port fehlt" 1 DL-01:deletion-log-archive DL-02:deletion-log-archive
: >"$tmp/ports"
vergleich_fall "ohne Liste der Ports" 1 DL-01:deletion-log-archive DL-02:deletion-log-archive MA-01:durable-mark-archive

# --- Test-Tasks von make test ohne Docker (Nr. 1 a)) ---

# Ein Baum mit der echten tools/repo/gradle.sh, den Werkzeugen des Klons und Stellvertretern fuer gradlew und
# stempel.sh; `gradle.sh test` startet den Stellvertreter von gradlew, der in seiner Umgebung `docker` und den Socket
# zu erreichen versucht. Im PATH und in DOCKER_HOST des Aufrufers liegen ein `docker`, der seinen Aufruf vermerkt,
# und der Standard-Socket.
w="$tmp/wrapper-baum"
mkdir -p "$w/tools/repo" "$w/gradle" "$w/.harness/state"
cp "$wurzel/tools/repo/gradle.sh" "$wurzel/tools/repo/tool-pins.txt" "$w/tools/repo/"
cp -R "$wurzel/gradle/wrapper" "$w/gradle/wrapper"
cp "$wurzel/gradle/jvm-targets.properties" "$w/gradle/"
ln -s "$(cd -P "$wurzel/.harness/state/tools" && pwd)" "$w/.harness/state/tools"
dist="$(sed -n 's|^distributionUrl=.*/\([^/]*\)\.zip$|\1|p' "$w/gradle/wrapper/gradle-wrapper.properties")"
mkdir -p "$w/.cache-gradle/wrapper/dists/$dist/fixture"
: >"$w/.cache-gradle/wrapper/dists/$dist/fixture/$dist.zip.ok"
printf 'exit 0\n' >"$w/tools/repo/stempel.sh"
{
	printf '#!/bin/sh\n{\n'
	printf '\tif command -v docker >/dev/null 2>&1; then docker info >/dev/null 2>&1; echo "docker gefunden"; '
	printf 'else echo "docker fehlt"; fi\n'
	printf '\techo "DOCKER_HOST $DOCKER_HOST"\n'
	printf '\t[ -S "${DOCKER_HOST#unix://}" ] && echo "Socket da" || echo "Socket fehlt"\n'
	printf '\techo "$GRADLE_USER_HOME"\n'
	printf '} >"%s"\n' "$tmp/gradlew-umgebung"
} >"$w/gradlew"
chmod +x "$w/gradlew"
rm -f "$d"
RC=0
PATH="$tmp/bin:$PATH" DOCKER_HOST=unix:///var/run/docker.sock bash "$w/tools/repo/gradle.sh" test >/dev/null 2>&1 ||
	RC=$?
ist "make test ohne Docker: Exit" "$RC" 0
ist "make test ohne Docker: docker im PATH des Test-Tasks" "$(sed -n 1p "$tmp/gradlew-umgebung" 2>/dev/null)" \
	"docker fehlt"
ist "make test ohne Docker: DOCKER_HOST zeigt ins Laufverzeichnis" \
	"$(sed -n 's|^DOCKER_HOST unix://.*/kein-docker.sock$|leer|p' "$tmp/gradlew-umgebung" 2>/dev/null)" leer
ist "make test ohne Docker: Socket" "$(sed -n 3p "$tmp/gradlew-umgebung" 2>/dev/null)" "Socket fehlt"
ist "make test verwendet den lokalen Gradle-Cache" "$(sed -n 4p "$tmp/gradlew-umgebung" 2>/dev/null)" \
	"$(cd -P "$w" && pwd)/.cache-gradle"
docker_gerufen "make test ohne Docker" nein

# --- Stufengrenze des Klassenpfads (Nr. 2): ein gestellter Gradle-Build mit je einem Adapter je Fall ---

g="$tmp/gradle-bau"
mkdir -p "$g/gradle"
cp -R "$wurzel/build-logic" "$g/build-logic"
rm -rf "$g/build-logic/build" "$g/build-logic/.gradle"
cp "$wurzel/gradle/libs.versions.toml" "$wurzel/gradle/verification-metadata.xml" "$g/gradle/"
printf 'default=21\nsupported=21\n' >"$g/gradle/jvm-targets.properties"
{
	printf 'pluginManagement { includeBuild("build-logic") }\nrootProject.name = "gestellt"\n'
	printf 'fun projekt(name: String, verz: String) { include(name); project(":$name").projectDir = file(verz) }\n'
} >"$g/settings.gradle.kts"
# projekt <name> <verzeichnis> <Build-Datei>
projekt() {
	mkdir -p "$g/$2"
	printf '%s\n' "$3" >"$g/$2/build.gradle.kts"
	printf 'projekt("%s", "%s")\n' "$1" "$2" >>"$g/settings.gradle.kts"
}
# adapter <name> <Kante>: ein Adapter mit dem Plugin unter blf/adapters/driven/<name>.
adapter() {
	projekt "$1" "blf/adapters/driven/$1" "$(printf 'plugins {\n    java\n    id("openiam.integration")\n}\n')
dependencies { $2 }"
}
projekt referenzanwendung referenzanwendung 'plugins { `java-library` }'
projekt kern blf/core/kern 'plugins { `java-library` }'
projekt anwendung iam/application/anwendung 'plugins { `java-library` }'
projekt helfer blf/testing/helfer 'plugins { `java-library` }'
projekt anderer-adapter iam/adapters/driven/anderer-adapter 'plugins { `java-library` }'
projekt helfer-mit-kern blf/testing/helfer-mit-kern 'plugins { `java-library` }
dependencies { api(project(":kern")) }'
adapter erlaubt '"integrationImplementation"(project(":helfer"))'
adapter komposition '"integrationImplementation"(project(":referenzanwendung"))'
adapter kern-direkt '"integrationImplementation"(project(":kern"))'
adapter anwendung-laufzeit '"integrationRuntimeOnly"(project(":anwendung"))'
adapter kern-transitiv '"integrationImplementation"(project(":helfer-mit-kern"))'
adapter kern-haupt '"implementation"(project(":kern"))'
adapter zweiter '"integrationRuntimeOnly"(project(":anderer-adapter"))'
RC=0
AUS="$(bash "$wurzel/tools/repo/gradle.sh" gestellt "$g" 2>&1)" || RC=$?
grep -qF "SPEC-542 Anm. 10 Nr. 2" <<<"$AUS" || { printf '%s\n' "$AUS" | tail -20 >&2 && exit 2; }
ist "Klassenpfad: Konfiguration endet mit Fehler" "$([ "$RC" -ne 0 ] && echo rot || echo gruen)" rot
for m in ":komposition -> :referenzanwendung (Komposition)" ":kern-direkt -> :kern (Core)" \
	":anwendung-laufzeit -> :anwendung (Core)" ":kern-transitiv -> :kern (Core)" ":kern-haupt -> :kern (Core)" \
	":zweiter -> :anderer-adapter (zweiter Adapter)"; do
	meldung "Klassenpfad $m" "$m"
done
for m in ":erlaubt ->" ":kern-transitiv -> :helfer-mit-kern"; do
	ist "Klassenpfad ohne Befund $m" "$(grep -qF -- "$m" <<<"$AUS" && echo ja || echo nein)" nein
done

# --- Agent der Aufzeichnung (openiam.aufzeichnung): allein mit Schalter am Task integrationTest ---

rm -rf "$g/blf" "$g/iam" "$g/referenzanwendung"
sed -i '/^projekt(/d' "$g/settings.gradle.kts"
projekt allein blf/adapters/driven/allein 'plugins {
    java
    id("openiam.integration")
}
repositories { mavenCentral() }
println("ARGUMENTE " + tasks.named<Test>("integrationTest").get().allJvmArgs.joinToString(" "))'
# agenten <Schalter>: Zahl der Agenten, die der Task bekaeme; `-`, wenn die Konfiguration scheitert.
agenten() {
	AUS="$(OPENIAM_AUFZEICHNUNG="$1" OPENIAM_AUFZEICHNUNG_ABLAGE="$tmp/ablage" \
		bash "$wurzel/tools/repo/gradle.sh" gestellt "$g" 2>&1)" || { printf '%s\n' "$AUS" | tail -20 >&2; echo -; return; }
	sed -n 's/^ARGUMENTE //p' <<<"$AUS" | grep -o -- '-javaagent:[^ ]*' | grep -c 'aufzeichnung-agent.jar=' || true
}
ist "Aufzeichnung: Agent ohne Schalter" "$(agenten "")" 0
ist "Aufzeichnung: Agent mit Schalter" "$(agenten 1)" 1

# --- Temporaerer Ordner der Testprozesse (openiam.klassenauswahl): je Aufruf neu und leer, allein mit Auswahl ---

mkdir "$tmp/wahl" "$tmp/wahl-eintraege"
: >"$tmp/wahl-werte"
# ordner [<variable=wert>...]: java.io.tmpdir, das der Task bekaeme; `-`, wenn er keins setzt.
ordner() {
	local aus
	aus="$(env "$@" bash "$wurzel/tools/repo/gradle.sh" gestellt "$g" 2>&1)" || { printf '%s\n' "$aus" | tail -20 >&2; }
	aus="$(sed -n 's/^ARGUMENTE //p' <<<"$aus" | grep -o -- '-Djava.io.tmpdir=[^ ]*' || echo -)"
	echo "${aus#*=}"
}
mit=("OPENIAM_KLASSENAUSWAHL=$tmp/wahl" OPENIAM_KLASSENAUSWAHL_TASK=integrationTest
	"OPENIAM_KLASSENAUSWAHL_EINTRAEGE=$tmp/wahl-eintraege" "OPENIAM_KLASSENAUSWAHL_WECHSELND=$tmp/wahl-werte")
eins="$(ordner "${mit[@]}")"
zwei="$(ordner "${mit[@]}")"
ist "Temporaerer Ordner: ohne Auswahl" "$(ordner)" -
ist "Temporaerer Ordner: im Arbeitsverzeichnis" "${eins%/*} ${zwei%/*}" "$tmp/wahl $tmp/wahl"
ist "Temporaerer Ordner: je Aufruf ein anderer" "$([ "$eins" != "$zwei" ] && echo ja || echo nein)" ja
ist "Temporaerer Ordner: leer" "$(ls -A "$eins" "$zwei" | grep -v ':$' | tr -d '\n')" ""

echo "integration-probe: $faelle Faelle, $fehler anders als erwartet"
[ "$fehler" -eq 0 ] || exit 1

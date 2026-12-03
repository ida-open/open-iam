#!/usr/bin/env bash
# Aufruf der Probe: braucht Docker und Netz (Maven Central, Gradle-Plugin-Portal), schreibt nur ausgabe.txt.
# Je Fall ein Gradle-Lauf in einem Wegwerfverzeichnis; das Gradle-Benutzerverzeichnis wird zwischen den Fällen geteilt.
set -u
cd "$(dirname "$0")"
HERE=$PWD
G21=gradle@sha256:6ff88c00498d0330eb2b2c23087cbcff90b12a2c5ac07c80ad55c1fe4de0d36a
G25=gradle@sha256:eac075c62b05b8129307dace8bdfd5da4e7c9c87ef0fc896324ef1608bab8742
MN=5.2.26; SPRING=4.2.0; KSP=2.3.15
W=$(mktemp -d); chmod 777 "$W"; mkdir "$W/home" && chmod 777 "$W/home"
trap 'docker run --rm -v "$W":/w alpine@sha256:f59abe656b692d901e184be3445e084786602108599d2a51d229c0f5a48c71bf rm -rf /w/* >/dev/null 2>&1; rm -rf "$W"' EXIT
fall() { # $1 Titel, $2 Image, $3 Projekt, $4 Kotlin, $5 Fehlerereignis (oder leer); Umgebung für die Anwendung
  local d=$W/$3-$4-$RANDOM; rm -rf "$d"; cp -r "$HERE/$3" "$d"; chmod -R 777 "$d"
  echo; echo "-- $1"
  docker run --rm -v "$d":/w -v "$W/home":/home/gradle/.gradle -w /w -e MICRONAUT_SERVER_PORT=18080 -e FEHLER="$5" $2 \
    timeout 900 gradle --no-daemon --console=plain -q -Pkotlin=$4 -Pksp=$KSP -Pmicronaut=$MN -Pspring=$SPRING run 2>&1 \
    | grep -E "^PROBE|^e: |What went wrong|^> |^ +> |BUILD|ERROR io.micronaut" \
    | cut -c1-260 | head -n 14
  echo "Ende des Falls (Exit des Gradle-Laufs: ${PIPESTATUS[0]})"
}
{
echo "Lauf: $(date -u +%Y-%m-%dT%H:%M:%SZ), Gradle-Images $G21 (JDK 21) und $G25 (JDK 25), Micronaut $MN, Spring Boot $SPRING, KSP $KSP"
echo "Gradle: $(docker run --rm $G25 gradle --version | grep -E '^Gradle|^Launcher' | tr '\n' ' ')"
echo; echo "== A  Micronaut mit Kotlin: Startereignis, Fehler, Reihenfolge zum HTTP-Server (JDK 25, Kotlin 2.4.21)"
fall "kein Fehler" $G25 micronaut 2.4.21 ""
fall "Fehler im StartupEvent" $G25 micronaut 2.4.21 StartupEvent
fall "Fehler im ServerStartupEvent" $G25 micronaut 2.4.21 ServerStartupEvent
echo; echo "== B  Achsen von SUPPORTED_RUNTIMES (JDK 21 und 25; Kotlin 2.3.21 und 2.4.21)"
fall "Micronaut, JDK 25, Kotlin 2.3.21" $G25 micronaut 2.3.21 ""
fall "Micronaut, JDK 21, Kotlin 2.4.21" $G21 micronaut 2.4.21 ""
fall "Spring Boot, JDK 21, Kotlin 2.3.21" $G21 spring 2.3.21 ""
fall "Spring Boot, JDK 21, Kotlin 2.4.21" $G21 spring 2.4.21 ""
fall "Spring Boot, JDK 25, Kotlin 2.3.21" $G25 spring 2.3.21 ""
fall "Spring Boot, JDK 25, Kotlin 2.4.21" $G25 spring 2.4.21 ""
} > ausgabe.txt 2>&1

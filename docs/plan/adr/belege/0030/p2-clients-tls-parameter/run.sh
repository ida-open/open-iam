#!/usr/bin/env bash
# Aufruf der Probe: braucht Docker und beim ersten Lauf Netz (Maven Central, nur für fetch.sh), schreibt nur ausgabe.txt.
# Die Clients verbinden sich mit einem Server im selben Container (Loopback), der allein das ClientHello liest.
set -u
cd "$(dirname "$0")"
HERE=$PWD
JDK=eclipse-temurin@sha256:c861c938f5ca89b5f2c22ac53d1dc270a1b029bace4fbccb6aa7966d569656d0
LIB=$(mktemp -d); chmod 755 "$LIB"
trap 'rm -rf "$LIB"' EXIT
./fetch.sh "$LIB" >&2 || { echo "Bibliotheken nicht verfügbar" > ausgabe.txt; exit 1; }
{
echo "Lauf: $(date -u +%Y-%m-%dT%H:%M:%SZ), JDK $JDK, Clients jnats 2.27.0, kafka-clients 4.3.1 und temporal-serviceclient 1.41.1 (jars.sha256)"
for c in jnats kafka temporal; do for m in standard profil brainpool; do
  echo; echo "== $c, $m"
  docker run --rm --network none -v "$HERE":/p:ro -v "$LIB":/jars:ro $JDK timeout 120 java -cp '/jars/*' /p/Probe.java $c $m 2>&1
done; done
} > ausgabe.txt 2>&1

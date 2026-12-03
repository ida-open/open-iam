#!/usr/bin/env bash
# Aufruf: fetch.sh <Zielverzeichnis>; braucht Docker und Netz. Holt die Bibliotheken aus pom.xml von Maven Central und
# schreibt die Prüfsummen nach jars.sha256, falls die Datei fehlt; sonst prüft es sie. Alle Werkzeuge laufen im Image.
set -eu
cd "$(dirname "$0")"
OUT=$1
IMG=maven@sha256:99e61abcff91a9b1333463bd8451fb18495d6eba9250ac66a338b518f8278320
mkdir -p "$OUT"
docker run --rm -v "$PWD":/p:ro -v "$OUT":/out $IMG mvn -q -f /p/pom.xml dependency:copy-dependencies -DoutputDirectory=/out
if [ -f jars.sha256 ]; then
  docker run --rm -v "$PWD":/p:ro -v "$OUT":/out $IMG sh -c 'cd /out && sha256sum -c /p/jars.sha256' >/dev/null && echo "Prüfsummen stimmen"
else
  docker run --rm -v "$OUT":/out $IMG sh -c 'cd /out && sha256sum *.jar' > jars.sha256; echo "jars.sha256 geschrieben"
fi

#!/bin/sh
# Probe P12: Dateinamen der Bibliotheken im Image der JVM von d-migrate, ohne Netz, Dateisystem nur lesend.
# Protokoll: run.out (./run.sh > run.out 2>&1).
set -u
IMG=ghcr.io/pt9912/d-migrate:1.16.1@sha256:b6fb10d2edee8b3cc3def21c3de89e7f3a70441a7ac973d559dba51a2d59cb08
echo "== Verzeichnisse mit .jar-Dateien (Anzahl)"
docker run --rm --pull never --network none --read-only --entrypoint sh "$IMG" -c \
  'find / -xdev -name "*.jar" 2>/dev/null | sed "s|/[^/]*$||" | sort | uniq -c'
echo "== Dateien mit kerb oder kerby im Namen"
docker run --rm --pull never --network none --read-only --entrypoint sh "$IMG" -c \
  'find / -xdev -iname "*kerb*" 2>/dev/null | sort'
echo "== alle .jar-Dateien unter /opt/d-migrate/lib"
docker run --rm --pull never --network none --read-only --entrypoint sh "$IMG" -c 'ls -1 /opt/d-migrate/lib'

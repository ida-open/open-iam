#!/bin/sh
# Pakete und Lizenznennungen eines JRE-Basis-Images; das Image wird beim ersten Lauf bezogen (Netz erforderlich).
set -u
cd "$(dirname "$0")"
IMG=docker.io/library/eclipse-temurin:21-jre@sha256:d77e090ae1f6970c047b443c6f0a6c1358b0426d44432bb5a7753408cd43de0d
docker run --rm --network none -v "$PWD:/w:ro" --entrypoint sh "$IMG" /w/inhalt.sh > inhalt.out

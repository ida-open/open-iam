#!/usr/bin/env bash
# Probe zu den Issue-Entwuerfen: a-check v0.25.0 netzlos ueber jedes Verzeichnis neben diesem Skript.
# Aufruf: bash lauf.sh  (aus diesem Verzeichnis); schreibt <probe>.out, .err und .exit neben das Verzeichnis.
set -euo pipefail
IMAGE="ghcr.io/pt9912/a-check@sha256:c7a81ebad61c6a9d134bc215288660a44334f22f908a2877867ade701231d776" # v0.25.0
cd "$(dirname "${BASH_SOURCE[0]}")"
ALT="ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7" # v0.24.0
# lauf <ausgabename> <verzeichnis> [optionen...]; mit IMAGE=$ALT vor dem Aufruf laeuft v0.24.0
lauf() {
  local name="$1" dir="$2"; shift 2
  set +e
  docker run --rm --network none -v "$PWD/$dir:/src:ro" "${IMG:-$IMAGE}" "$@" /src >"$name.out" 2>"$name.err"
  echo $? >"$name.exit"
  set -e
}
for d in basis f1 f2 f3 f3b f4 f4b f4c f5 f5b f6 f7 f7-ohne f7b f7c f7d f8 f8b f9 f9b f9c f9d f10 f11 f12 f12b; do lauf "$d" "$d"; done
lauf f1-json f1 --format json
lauf f1-junit f1 --format junit
lauf f6-graph f6 --print-graph
IMG="$ALT" lauf f7-ohne-v0.24 f7-ohne

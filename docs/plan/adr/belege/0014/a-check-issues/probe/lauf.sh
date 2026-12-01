#!/usr/bin/env bash
# Probe zu den Issue-Entwuerfen: a-check v0.24.0 netzlos ueber jedes Verzeichnis neben diesem Skript.
# Aufruf: bash lauf.sh  (aus diesem Verzeichnis); schreibt <probe>.out, .err und .exit neben das Verzeichnis.
set -euo pipefail
IMAGE="ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7" # v0.24.0
cd "$(dirname "${BASH_SOURCE[0]}")"
lauf() {
  local name="$1"; shift
  set +e
  docker run --rm --network none -v "$PWD/${name%%-format}:/src:ro" "$IMAGE" "$@" /src >"$name.out" 2>"$name.err"
  echo $? >"$name.exit"
  set -e
}
for d in basis f1 f2 f4 f4b f5 f6 f7 f7b f8 f8b f9 f10 f11 f12; do lauf "$d"; done
lauf f1-format --format json

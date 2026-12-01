#!/usr/bin/env bash
# Aufruf: run.sh <textfassung-des-handbuchs>. Schreibt auszug.out neben das Skript.
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
text="$(realpath "$1")"
image="python:3.12-slim@sha256:5e2bdb1b0d542d5039cffb8181c65930093949194a65c365dfb1b0fe13a4fa5b"
docker run --rm --network none -v "$here/auszug.py:/probe/auszug.py:ro" -v "$text:/daten/handbuch.txt:ro" \
  "$image" python -I /probe/auszug.py /daten/handbuch.txt > "$here/auszug.out"

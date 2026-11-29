#!/usr/bin/env bash
# Fragt die Referenz der Identity Store API ab und schreibt den Text je Seite nach abfrage.out. Braucht Docker und Netz.
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
image='python:3.12-slim@sha256:5e2bdb1b0d542d5039cffb8181c65930093949194a65c365dfb1b0fe13a4fa5b'
docker run --rm -v "$here/abfrage.py:/abfrage.py:ro" "$image" python3 -I /abfrage.py >"$here/abfrage.out"

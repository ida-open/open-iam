#!/bin/sh
# Abfrage der Dokumentation von Cloudsmith; Netz erforderlich, schreibt nur nach abfrage.out.
set -u
cd "$(dirname "$0")"
docker run --rm -v "$PWD:/w:ro" -w /w \
  python:3.12-slim@sha256:5e2bdb1b0d542d5039cffb8181c65930093949194a65c365dfb1b0fe13a4fa5b python abfrage.py > abfrage.out

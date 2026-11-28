#!/bin/sh
# Probe P7: Abfrage der Release-Metadaten; Netz erforderlich, schreibt nur nach abfrage.out.
set -u
cd "$(dirname "$0")"
{
  echo "## Abfrage $(date -u +%Y-%m-%dT%H:%MZ)"
  docker run --rm -v "$PWD:/w:ro" -w /w \
    python:3.12-slim@sha256:5e2bdb1b0d542d5039cffb8181c65930093949194a65c365dfb1b0fe13a4fa5b python abfrage.py
  echo "## --version"
  docker run --rm --network none \
    ghcr.io/pt9912/d-migrate:1.16.1@sha256:b6fb10d2edee8b3cc3def21c3de89e7f3a70441a7ac973d559dba51a2d59cb08 --version
} > abfrage.out 2>&1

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
    ghcr.io/pt9912/d-migrate:1.13.0@sha256:ea0b0cba63da45c236c2ca34cbac9d4e3b55bfe659171b6bbf65ca518926db3d --version
} > abfrage.out 2>&1

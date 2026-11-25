#!/bin/sh
# Digest der Tags eclipse-temurin:21-jre und d-migrate:1.14.0 bei ihren Registries; Netz erforderlich.
set -u
cd "$(dirname "$0")"
docker run --rm -v "$PWD:/w:ro" -w /w \
  python:3.12-slim@sha256:5e2bdb1b0d542d5039cffb8181c65930093949194a65c365dfb1b0fe13a4fa5b python registry.py > registry.out

#!/bin/sh
# d-migrate 1.16.1 (JVM), ohne Netz; ./in nur lesend als /in, ./out als /out (Arbeitsverzeichnis)
d=$(cd "$(dirname "$0")" && pwd)
exec docker run --rm --pull never --network none --user "$(id -u):$(id -g)" -v "$d/in:/in:ro" -v "$d/out:/out" -w /out ghcr.io/pt9912/d-migrate:1.16.1@sha256:b6fb10d2edee8b3cc3def21c3de89e7f3a70441a7ac973d559dba51a2d59cb08 "$@"

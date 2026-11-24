#!/bin/sh
# gepinntes d-migrate (SPEC-261), Eingaben unter ./in als /w
exec docker run --rm --network ${NET:-none} --user "$(id -u):$(id -g)" -v "$(dirname "$0")/in:/w" -w /w ghcr.io/pt9912/d-migrate:1.12.1@sha256:9bf3e144ec8311c0ebe8c6c60ffb2081582f3c987f18a6ca5cd012e7b97bb604 "$@"

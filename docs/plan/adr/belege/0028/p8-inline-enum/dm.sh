#!/bin/sh
# d-migrate 1.12.2 (JVM), Eingaben unter ./in als /w
exec docker run --rm --network ${NET:-none} --user "$(id -u):$(id -g)" -v "$(dirname "$0")/in:/w" -w /w ghcr.io/pt9912/d-migrate:1.12.2@sha256:c77ba32b8de270514f74a845d203f51e0602e13bec01a37167b0f4833feb83d2 "$@"

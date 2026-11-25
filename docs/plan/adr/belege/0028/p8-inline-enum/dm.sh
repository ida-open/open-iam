#!/bin/sh
# d-migrate 1.14.0 (JVM), Eingaben unter ./in als /w
exec docker run --rm --network ${NET:-none} --user "$(id -u):$(id -g)" -v "$(dirname "$0")/in:/w" -w /w ghcr.io/pt9912/d-migrate:1.14.0@sha256:844d5c475789934247959a23781e3eda437fcf3da6e0c4c47fd8829a9b6da162 "$@"

#!/bin/sh
# d-migrate 1.16.1 (JVM), Eingaben unter ./in als /w; DM_ENV (z. B. "-e D_MIGRATE_CONFIG=/w/x.yaml") ist optional.
exec docker run --rm --network none $DM_ENV --user "$(id -u):$(id -g)" -v "$(dirname "$0")/in:/w" -w /w ghcr.io/pt9912/d-migrate:1.16.1@sha256:b6fb10d2edee8b3cc3def21c3de89e7f3a70441a7ac973d559dba51a2d59cb08 "$@"

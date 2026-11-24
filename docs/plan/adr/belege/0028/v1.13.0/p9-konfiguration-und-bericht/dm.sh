#!/bin/sh
# d-migrate 1.13.0 (JVM), Eingaben unter ./in als /w; DM_ENV (z. B. "-e D_MIGRATE_CONFIG=/w/x.yaml") ist optional.
exec docker run --rm --network none $DM_ENV --user "$(id -u):$(id -g)" -v "$(dirname "$0")/in:/w" -w /w ghcr.io/pt9912/d-migrate:1.13.0@sha256:ea0b0cba63da45c236c2ca34cbac9d4e3b55bfe659171b6bbf65ca518926db3d "$@"

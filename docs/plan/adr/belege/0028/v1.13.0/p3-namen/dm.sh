#!/bin/sh
# d-migrate 1.13.0 (JVM), Eingaben unter ./in als /w
exec docker run --rm --network ${NET:-none} --user "$(id -u):$(id -g)" -v "$(dirname "$0")/in:/w" -w /w ghcr.io/pt9912/d-migrate:1.13.0@sha256:ea0b0cba63da45c236c2ca34cbac9d4e3b55bfe659171b6bbf65ca518926db3d "$@"

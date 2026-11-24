#!/bin/sh
# run pinned d-migrate, netzlos, in dir $PWD/in mounted at /w
exec docker run --rm --network none --user "$(id -u):$(id -g)" -v "$(dirname "$0")/in:/w" -w /w ghcr.io/pt9912/d-migrate@sha256:308f27753036c9cc423f716b9fc4c9e68016543a8003ecd2f8282e05a2ee6491 "$@"

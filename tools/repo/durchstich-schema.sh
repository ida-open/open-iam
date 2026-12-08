#!/usr/bin/env bash
# Erzeugt im Verzeichnis des Aufrufs das gemeinsame Schema von Durchstich und Messung.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
work="${1:?Verzeichnis des Laufs fehlt}"
profil="${2:-legacy}"
generator=ghcr.io/pt9912/d-migrate:1.17.0@sha256:ff2c2d8ce5f359ba0607d17ed3bd6d95b619941d31e456db7d557e5e75e39f2e

if ! docker image inspect "$generator" >/dev/null 2>&1; then
	docker pull "$generator" >&2
fi
bash "$root/tools/repo/gradle.sh" schema "$work/schema.yaml" "$profil" >&2
docker run --rm --pull never --network none --user "$(id -u):$(id -g)" \
	--mount "type=bind,source=$work,target=/schema" -w /schema "$generator" schema generate \
	--source /schema/schema.yaml --target postgresql --output /schema/ergaenzung.sql --deterministic --strict >&2
if [ "$profil" = modell ]; then
    cp "$work/ergaenzung.sql" "$work/durchstich.sql"
else
    cat "$root/referenzanwendung/src/main/resources/schema/durchstich.sql" "$work/ergaenzung.sql" >"$work/durchstich.sql"
fi
printf '%s\n' "$generator"

#!/usr/bin/env bash
# Erzeugt im Verzeichnis des Aufrufs das gemeinsame Schema von Durchstich und Messung.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
work="${1:?Verzeichnis des Laufs fehlt}"
profil="${2:-legacy}"
generator=ghcr.io/pt9912/d-migrate:1.18.0@sha256:efa3c192dce8b9788dcd20c57c29ef3f814a6038f251054cfee6959ff090aa10

if ! docker image inspect "$generator" >/dev/null 2>&1; then
	docker pull "$generator" >&2
fi
bash "$root/tools/repo/gradle.sh" schema "$work/schema.yaml" "$profil" >&2
limits=()
generation=()
migration=()
if [ -n "${OPENIAM_EMBEDDED_PROJECT:-}" ]; then
    limits=(--memory 384m --cpus 1 --label "openiam.embedded=$OPENIAM_EMBEDDED_PROJECT")
    generation=(--cidfile "${OPENIAM_EMBEDDED_GENERATORS:?}/generate")
    migration=(--cidfile "${OPENIAM_EMBEDDED_GENERATORS:?}/migrate")
fi
docker run --rm "${limits[@]}" "${generation[@]}" --pull never --network none --user "$(id -u):$(id -g)" \
	--mount "type=bind,source=$work,target=/schema" -w /schema "$generator" schema generate \
	--source /schema/schema.yaml --target postgresql --output /schema/ergaenzung.sql --deterministic --strict >&2
if [ "$profil" != legacy ]; then
    cp "$work/ergaenzung.sql" "$work/durchstich.sql"
else
    # Die Legacy-Differenz führt den gemeinsamen Schlüssel und allein die neue Herkunftsspalte.
    scheme="$root/referenzanwendung/src/main/resources/schema"
    cp "$scheme/legacy-history-provenance.yaml" "$work/legacy-history-after.yaml"
    sed '/^      provenance:/d' "$work/legacy-history-after.yaml" >"$work/legacy-history-before.yaml"
    docker run --rm "${limits[@]}" "${migration[@]}" --pull never --network none --user "$(id -u):$(id -g)" \
        --mount "type=bind,source=$work,target=/schema" -w /schema "$generator" schema migrate \
        --source=/schema/legacy-history-after.yaml --target=file:/schema/legacy-history-before.yaml \
        --dialect=postgresql --target-version=19 --strict --output=/schema/legacy-history.sql >&2
    cat "$scheme/durchstich.sql" "$work/ergaenzung.sql" "$work/legacy-history.sql" >"$work/durchstich.sql"
fi
if [ "$profil" = legacy ] || [ "$profil" = modell ]; then
    {
        echo "BEGIN;"
        cat "$work/replay-locks.sql" "$work/durchstich.sql" "$work/replay-layouts.sql"
        echo "COMMIT;"
    } >"$work/installation.sql"
    mv "$work/installation.sql" "$work/durchstich.sql"
fi
printf '%s\n' "$generator"

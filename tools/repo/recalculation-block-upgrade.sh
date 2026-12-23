#!/usr/bin/env bash
# Erzeugt die neutrale Spaltenergänzung der Vermerke und installiert sie in einer Transaktion.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
: "${OPENIAM_RECALCULATION_BLOCK_UPGRADE_JDBC_URL:?OPENIAM_RECALCULATION_BLOCK_UPGRADE_JDBC_URL fehlt}"
work="$(mktemp -d)"
trap 'rm -rf -- "$work"' EXIT
generator="$(bash "$root/tools/repo/durchstich-schema.sh" "$work" recalculation-block)"
# Der Ausgang des Übergangs ist dieselbe Tabelle ohne die Spalte der beitragenden Aufträge.
sed '/^      jobs:/d' "$work/schema.yaml" >"$work/before.yaml"
docker run --rm --pull never --network none --user "$(id -u):$(id -g)" \
	--mount "type=bind,source=$work,target=/schema" -w /schema "$generator" schema migrate \
	--source=/schema/schema.yaml --target=file:/schema/before.yaml --dialect=postgresql --target-version=19 --strict \
	--output=/schema/upgrade.sql >&2
bash "$root/tools/repo/gradle.sh" schema "$work/upgrade.sql" recalculation-block-upgrade

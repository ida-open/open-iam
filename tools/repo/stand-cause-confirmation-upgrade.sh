#!/usr/bin/env bash
# Erzeugt die neutrale Spaltenergänzung der Urheberträger und installiert sie in einer Transaktion.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
: "${OPENIAM_STAND_CAUSE_CONFIRMATION_UPGRADE_JDBC_URL:?OPENIAM_STAND_CAUSE_CONFIRMATION_UPGRADE_JDBC_URL fehlt}"
work="$(mktemp -d)"
trap 'rm -rf -- "$work"' EXIT
generator="$(bash "$root/tools/repo/durchstich-schema.sh" "$work" stand-cause-confirmation)"
# Der Ausgang des Übergangs ist dieselbe Tabelle ohne die beiden Angaben zur Bestätigung.
sed '/^      confirmed_by:/d; /^      confirmed_from:/d' "$work/schema.yaml" >"$work/before.yaml"
docker run --rm --pull never --network none --user "$(id -u):$(id -g)" \
	--mount "type=bind,source=$work,target=/schema" -w /schema "$generator" schema migrate \
	--source=/schema/schema.yaml --target=file:/schema/before.yaml --dialect=postgresql --target-version=19 --strict \
	--output=/schema/upgrade.sql >&2
bash "$root/tools/repo/gradle.sh" schema "$work/upgrade.sql" stand-cause-confirmation-upgrade

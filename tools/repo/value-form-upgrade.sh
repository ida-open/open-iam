#!/usr/bin/env bash
# Übernimmt den Bestand in die Formtabellen der Werte (pfv_), die die Schemadatei der Anwendung führt: je Tabelle ein
# Schemapaar, daraus das DDL mit dem Generator ohne Netz, danach Prüfung, Anlage und Übernahme in einer Transaktion.
# Kopplung: Das Image des Generators nennt tools/repo/durchstich-schema.sh.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
: "${OPENIAM_VALUE_FORM_UPGRADE_SCHEMA:?OPENIAM_VALUE_FORM_UPGRADE_SCHEMA fehlt}"
: "${OPENIAM_VALUE_FORM_UPGRADE_RETENTION_DAYS:?OPENIAM_VALUE_FORM_UPGRADE_RETENTION_DAYS fehlt}"
: "${OPENIAM_VALUE_FORM_UPGRADE_JDBC_URL:?OPENIAM_VALUE_FORM_UPGRADE_JDBC_URL fehlt}"
OPENIAM_VALUE_FORM_UPGRADE_SCHEMA="$(realpath -e -- "$OPENIAM_VALUE_FORM_UPGRADE_SCHEMA")"
export OPENIAM_VALUE_FORM_UPGRADE_SCHEMA
generator="$(sed -n 's/^generator=//p' "$root/tools/repo/durchstich-schema.sh")"
docker image inspect "$generator" >/dev/null 2>&1 || docker pull "$generator" >&2
work="$(mktemp -d)"
trap 'rm -rf -- "$work"' EXIT
bash "$root/tools/repo/gradle.sh" schema "$work" value-form-upgrade-plan >&2
for pair in "$work"/pfv_*; do
	docker run --rm --pull never --network none --user "$(id -u):$(id -g)" \
		--mount "type=bind,source=$pair,target=/schema" -w /schema "$generator" schema migrate \
		--source=/schema/after.yaml --target=file:/schema/before.yaml --dialect=postgresql --target-version=19 \
		--strict --output=/schema/up.sql >&2
done
bash "$root/tools/repo/gradle.sh" schema "$work" value-form-upgrade

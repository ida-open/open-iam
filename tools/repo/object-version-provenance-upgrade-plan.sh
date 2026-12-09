#!/usr/bin/env bash
# Der neutrale Plan ergänzt die Herkunftsspalten und bindet den physischen Ausgangs- und Zielkatalog.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
: "${PROVENANCE_UPGRADE_DIR:?PROVENANCE_UPGRADE_DIR fehlt}"
: "${OPENIAM_PROVENANCE_UPGRADE_REVISION:?OPENIAM_PROVENANCE_UPGRADE_REVISION fehlt}"
: "${OPENIAM_PROVENANCE_UPGRADE_SOURCE_JDBC_URL:?OPENIAM_PROVENANCE_UPGRADE_SOURCE_JDBC_URL fehlt}"
: "${OPENIAM_PROVENANCE_UPGRADE_TARGET_JDBC_URL:?OPENIAM_PROVENANCE_UPGRADE_TARGET_JDBC_URL fehlt}"
mkdir -p -- "$PROVENANCE_UPGRADE_DIR"
work="$(cd "$PROVENANCE_UPGRADE_DIR" && pwd)"
if [ -e "$work/upgrade.properties" ]; then
	echo "Das Planverzeichnis enthält bereits einen gebundenen Stand." >&2
	exit 2
fi
generator=ghcr.io/pt9912/d-migrate:1.18.0@sha256:efa3c192dce8b9788dcd20c57c29ef3f814a6038f251054cfee6959ff090aa10
bash "$root/tools/repo/gradle.sh" schema "$work" provenance-upgrade-projection
docker run --rm --pull never --network none --user "$(id -u):$(id -g)" \
	--mount "type=bind,source=$work,target=/schema" -w /schema "$generator" schema migrate \
	--source=/schema/target.yaml --target=file:/schema/source.yaml --dialect=postgresql --target-version=19 \
	--strict --output=/schema/up.sql --report=/schema/report.json --report-format=json
bash "$root/tools/repo/gradle.sh" schema "$work" provenance-upgrade-plan

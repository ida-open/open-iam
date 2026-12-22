#!/usr/bin/env bash
# Bindet und installiert die neutral erzeugte Urheberträger-Ergänzung im angehaltenen Bestand.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
mode="${1:?plan oder install erforderlich}"
plan="${STAND_CAUSE_UPGRADE_DIR:?STAND_CAUSE_UPGRADE_DIR fehlt}"
work="$(mktemp -d)"
trap 'rm -rf -- "$work"' EXIT
bash "$root/tools/repo/durchstich-schema.sh" "$work" stand-causes >/dev/null
case "$mode" in
plan)
    : "${OPENIAM_STAND_CAUSE_UPGRADE_REVISION:?OPENIAM_STAND_CAUSE_UPGRADE_REVISION fehlt}"
    : "${OPENIAM_STAND_CAUSE_SOURCE_JDBC_URL:?OPENIAM_STAND_CAUSE_SOURCE_JDBC_URL fehlt}"
    : "${OPENIAM_STAND_CAUSE_TARGET_JDBC_URL:?OPENIAM_STAND_CAUSE_TARGET_JDBC_URL fehlt}"
    cp "$work/schema.yaml" "$plan/extension.yaml"
    cp "$work/ergaenzung.sql" "$plan/up.sql"
    bash "$root/tools/repo/gradle.sh" schema "$plan" stand-cause-upgrade-plan
    ;;
install)
    : "${OPENIAM_STAND_CAUSE_UPGRADE_JDBC_URL:?OPENIAM_STAND_CAUSE_UPGRADE_JDBC_URL fehlt}"
    cmp "$work/schema.yaml" "$plan/extension.yaml"
    cmp "$work/ergaenzung.sql" "$plan/up.sql"
    bash "$root/tools/repo/gradle.sh" schema "$plan" stand-cause-upgrade
    ;;
*) exit 2 ;;
esac

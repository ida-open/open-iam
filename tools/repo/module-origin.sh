#!/usr/bin/env bash
# Richtet den Nachweis der Modultabellen ein (`upgrade`) oder schreibt ihn mit dem DDL eines Schemapaars fort (`migrate`).
# Beide Unterlagen liegen getrennt vor: die des Ausgangsstands und die der Migration.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
mode="${1:-}"
: "${OPENIAM_MODULE_ORIGIN_JDBC_URL:?OPENIAM_MODULE_ORIGIN_JDBC_URL fehlt}"
: "${OPENIAM_BACKUP_MODULE_MANIFEST:?OPENIAM_BACKUP_MODULE_MANIFEST fehlt}"
: "${OPENIAM_MIGRATION_MODULE_MANIFEST:?OPENIAM_MIGRATION_MODULE_MANIFEST fehlt}"
if [[ "$OPENIAM_BACKUP_MODULE_MANIFEST" -ef "$OPENIAM_MIGRATION_MODULE_MANIFEST" ]]; then
    echo "Inventar des Ausgangsstands und Migrationsunterlage müssen getrennt vorliegen" >&2
    exit 2
fi
OPENIAM_BACKUP_MODULE_MANIFEST="$(realpath -e -- "$OPENIAM_BACKUP_MODULE_MANIFEST")"
OPENIAM_MIGRATION_MODULE_MANIFEST="$(realpath -e -- "$OPENIAM_MIGRATION_MODULE_MANIFEST")"
export OPENIAM_BACKUP_MODULE_MANIFEST OPENIAM_MIGRATION_MODULE_MANIFEST
case "$mode" in
upgrade)
    work="$(mktemp -d)"
    trap 'rm -rf -- "$work"' EXIT
    bash "$root/tools/repo/durchstich-schema.sh" "$work" module-origin >/dev/null
    bash "$root/tools/repo/gradle.sh" schema "$work/ergaenzung.sql" module-origin-upgrade
    ;;
migrate)
    : "${OPENIAM_MODULE_MIGRATION_DDL:?OPENIAM_MODULE_MIGRATION_DDL fehlt}"
    ddl="$(realpath -e -- "$OPENIAM_MODULE_MIGRATION_DDL")"
    bash "$root/tools/repo/gradle.sh" schema "$ddl" module-origin-migrate
    ;;
*)
    echo "Aufruf: module-origin.sh upgrade|migrate" >&2
    exit 2
    ;;
esac

#!/bin/sh
# Probe P2 zu ADR-0038: (a) Methoden von java.sql.DatabaseMetaData zu CHECK-Constraints (ohne Netz),
# (b) Dokumentation des PostgreSQL-JDBC-Treibers zu sslmode und sslfactory (mit Netz).
set -u
cd "$(dirname "$0")"
{
  echo "## (a) javap java.sql.DatabaseMetaData: Methoden für Tabellen, Spalten, Schlüssel, Indizes; danach Methoden mit check oder constraint im Namen"
  docker run --rm --network none \
    gradle:8.14-jdk21@sha256:ef0d44ca3acc3bd124a70943d4fa48bf7fec388d1a5dfc203d74e276a5b77314 sh -c \
    'java -version 2>&1 | head -1; javap java.sql.DatabaseMetaData | grep -o -E "get(PrimaryKeys|ImportedKeys|ExportedKeys|IndexInfo|Columns|Tables)\(" | sort -u | tr "\n" " "; echo; javap java.sql.DatabaseMetaData | grep -i -E "check|constraint" || echo "(keine Methode)"'
  echo "## (b) Dokumentation des Treibers"
  docker run --rm -v "$PWD:/w:ro" -w /w \
    python:3.12-slim@sha256:5e2bdb1b0d542d5039cffb8181c65930093949194a65c365dfb1b0fe13a4fa5b python abfrage.py
} > abfrage.out 2>&1

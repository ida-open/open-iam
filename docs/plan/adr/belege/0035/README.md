# Belege zu ADR-0035

Abfragen vom 2026-11-24 (Netz erforderlich, schreiben nur `*.out`).

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `python:3.12-slim@sha256:5e2bdb1b0d542d5039cffb8181c65930093949194a65c365dfb1b0fe13a4fa5b` | [`p1-quellen-des-runners/`](p1-quellen-des-runners/) | `abfrage.out`: Dateien, Veröffentlichungsdatum und Prüfsummen der vier Artefakte der Referenzbestückung bei Maven Central (SHA-1 von Maven Central gegen die berechnete, SHA-256 gegen den Pin in der Dokumentation der Referenzanwendung), Lizenz und Abhängigkeit aus den POM, Sätze der Dokumentation von Flyway; `registry.out`: Digest der Manifest-Liste von `eclipse-temurin:21-jre` und von `d-migrate:1.14.0` bei ihren Registries gegen den Pin zum Zeitpunkt der Abfrage; Aufrufe `run.sh` und `registry.sh` |

## Was nicht belegt ist

- Was Flyway mit den Skripten tut (`RUNNER-01`, `RUNNER-04`, `RUNNER-05`), belegt erst die Vertragsprüfung gegen die
  Bestückung; eine Probe mit Flyway 13.13.0 liegt nicht bei.
- Dass die Dokumentation von Flyway ein fehlgeschlagenes Skript zurückrollt, steht dort nicht in einem Satz: Die Seite
  `executeInTransaction` nennt die Voreinstellung `true`, die Seite `group` nennt Datenbanken mit DDL in Transaktionen;
  das Zurückrollen ist die Folgerung daraus.
- Die Zeile zu d-migrate in `registry.out` gilt allein für 1.14.0 und sagt nichts über den Pin des Generators; ihn
  belegt die Ablage zu [ADR-0034](../../0034-migrationsschritt-generator-d-migrate.md) (P7).
- Ob Redgate die Open Source Edition über Version 13 hinaus fortführt, belegt keine Quelle.

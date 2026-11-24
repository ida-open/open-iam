# Belege zu ADR-0020

Läufe vom 2026-11-24. Die Aussagen über PostgreSQL stehen in
[`ADR-0020`](../../0020-persistenz-und-messagingprodukt.md) und in der Dokumentation der Referenzanwendung als
Aussagen der Referenzbestückung; die Proben belegen sie für PostgreSQL 18.7.

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71` (18.7), Container ohne Netz | [`p1-katalog-rechte-sperren/`](p1-katalog-rechte-sperren/) | `pg_constraint` (derselbe CHECK-Name in zwei Tabellen, `NOT NULL` mit `contype = 'n'`), `pg_get_constraintdef` als `= ANY (ARRAY[…])`, Eigentum für `ALTER TABLE`, Sperre `ACCESS EXCLUSIVE` und Prüfung jeder Zeile beim Anlegen eines CHECK, Sicht einer Rolle mit `REFERENCES` auf `information_schema`, Rechte über `PUBLIC`, Fremdschlüssel zwischen temporärer und dauerhafter Tabelle, Advisory Lock, `archive_timeout`; Aufruf `run.sh`, Ergebnis `run.out` |
| P2 | `gradle:8.14-jdk21@sha256:ef0d44ca3acc3bd124a70943d4fa48bf7fec388d1a5dfc203d74e276a5b77314` (OpenJDK 21.0.13) ohne Netz und `python:3.12-slim@sha256:5e2bdb1b0d542d5039cffb8181c65930093949194a65c365dfb1b0fe13a4fa5b` mit Netz | [`p2-jdbc/`](p2-jdbc/) | `java.sql.DatabaseMetaData` kennt keine Methode zu CHECK-Constraints; Dokumentation des Treibers `org.postgresql:postgresql` zu `sslmode` (Voreinstellung `prefer`) und `sslfactory`, abgerufen am 2026-11-24; Aufruf `run.sh`, Ergebnis `abfrage.out` |

## Was nicht belegt ist

- Die Aussagen der Alternativen von [`ADR-0020`](../../0020-persistenz-und-messagingprodukt.md) über MariaDB, MySQL,
  RabbitMQ, NATS und Kafka (implizites Commit von DDL,
  `SKIP LOCKED`, Streams, Consumer-Groups) stützen sich auf keine abgelegte Probe und keine Fundstelle; sie tragen die
  Entscheidung nicht allein, die Referenzbestückung wählt PostgreSQL und Kafka als Präferenz.
- `archive_timeout` setzt P1 per `ALTER SYSTEM` und lädt neu; die Wirkung auf die WAL-Archivierung und das Recovery
  Point Objective (SPEC-203 Nr. 4) belegt P1 nicht.
- Die Aussage, dass die Voreinstellung `prefer` des Treibers kein erzwungenes TLS ist, ist die der Dokumentation, kein
  Lauf gegen einen Server.

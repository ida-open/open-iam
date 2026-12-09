# Wiederholungsproben für d-migrate 1.18.0

Prüfdatum 2026-12-09. Ausgangsrevision `bcfdac7b762c`.
Gepinntes JVM-Image für `linux/amd64`:
`ghcr.io/pt9912/d-migrate:1.18.0@sha256:efa3c192dce8b9788dcd20c57c29ef3f814a6038f251054cfee6959ff090aa10`.
[Release](https://github.com/pt9912/d-migrate/releases/tag/v1.18.0) und
[OCI-Veröffentlichung](https://github.com/pt9912/d-migrate/actions/runs/48220545640/job/148025401774)
belegen den Bezug. Das ausgeführte Image meldete Version 1.18.0. Der OCI-Index enthält unsignierte
SLSA-Provenienz. Release-Assets, GitHub und der cosign-Tag lieferten keine geprüfte Signatur.
Die Notices und der enthaltene Oracle-JDBC-Treiber sind gegenüber 1.17.0 unverändert.

## Wiederholung des bestehenden Umfangs

Die unabhängige Prüfung wiederholte P1, P3, P5 und P7 bis P12 mit den ursprünglichen Eingaben.
In den Kopien des [Wiederholungs-Skripts](../versionswechsel-1.17.0/run.sh) und des
[P11-Skripts](../p11-schemaformat-1.17.0/run.sh) wurden Version und Digest auf 1.18.0 gesetzt.
Beide Läufe endeten mit Exit 0. Die bestehenden Positiv- und Negativorakel galten weiterhin.
P11 prüfte unter anderem den Katalog nach Neuaufbau und Upgrade, `ON DELETE RESTRICT` mit
SQLSTATE `23001` und `UNKNOWN_SCHEMA_KEY` mit Exit 3 bei strikter Verarbeitung.

## Gegengeprüfte neue Funktionen

Der synthetische Ausgangsstand führt `TEXT`, `VARCHAR(4096)` und zwei B-Baum-Regeln. Der Sollstand im
Schemaformat 1.1 führt beide Werte als `json` sowie `type: equality` mit und ohne `unique: true`.
Zwei strikte deterministische Neuaufbauten lieferten bytegleiches SQL. Der Übergang ohne Overlay blockierte.
Das gebundene Overlay erzeugte dieselbe Up-DDL beim Vergleich mit der Ausgangsdatei und dem live gelesenen
PostgreSQL-19-Katalog. Eine Änderung am Ausgangskatalog blockierte mit `OVERLAY_STALE_SOURCE_FINGERPRINT`.

Der migrierte Katalog entsprach dem frischen Katalog. Nach erzwungenem Abbruch entsprach der physische
Katalog einschließlich beider Indizes dem Ausgangsstand. Alter Text, leere Werte, SQL-NULL und wörtliche
JSON-Form blieben erhalten. Ein Down-Plan meldete `PG_TYPE_CONVERSION_DOWN_MANUAL`. Bei gleicher Hashzahl
wurden zwei unterschiedliche Werte gespeichert. Zwei gleichzeitige Schreibzugriffe auf denselben Wert
im selben Mandanten ergaben genau eine gespeicherte Zeile und eine Abweisung mit SQLSTATE `23P01`.
Die synthetische Suche belegte den Ausdrucksindex bei erzwungenem Indexplan.

## Referenzanwendung

`make durchstich` auf `bcfdac7b762c` mit allein geändertem Generatorpin endete mit Exit 0.
Alle 201 Fälle liefen und bestanden. Der Durchstich installierte die generierte DDL und verwendete
für weitere aus registrierten Typen abgeleitete Testschemata denselben Pin. Der produktive
Upgrade-Nachweis auf dem Slice-Kandidaten bleibt Teil seiner Abnahme.

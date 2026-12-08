# Verifikation für slice-059 · 2026-12-08

**Prüfstand** · Separater Leseklon auf `main` bei `700d0ee31069d8e175e10807a26fa11120a4333e` . Herkunft des
geprüften Adapters ist `db19192a` . 28 von 30 Pfaden des Herkunftsdiffs sind im Hauptstand bytegleich. Die beiden
Integrationsdeltas sind die gemeinsame Sensorbeschreibung und die RecordValue-Typisierung in `CatalogFixture.kt` .
Der bestehende Rechtezähler des Katalog-Fallpfads bleibt gebunden. Der Dokumentationsnachfolger `4a394b6c`
aktualisiert die öffentliche Adapteranleitung. `a1ad4ce69d71a62bbf80d0c0e003e63e387e5a55` ergänzt den
PostgreSQL-Installationsfall und dessen Sensorbeschreibung bei unverändertem Produktcode. Der abschließende Kandidat
`ee962f90774ce6509942da77dfdf4db7fbceee25` korrigiert zwei IAM-Testdoubles am Objektport und präzisiert den
Neubauhinweis für die frühere JVM-Signatur von `Bound` . Der endgültige Prüfstand ist
`1acc8e21b364bd5f4f9d187f8a7bde962ab5992a` . Der veröffentlichte Nachfolger `ceebdb3f` übernimmt ausschließlich die
erzeugten Stempel.

**Verdikt** · Auf `1acc8e21` sind die Lieferzusagen zu den nativen Speicherformen, typisierten Prozesspfaden und
Schlüsselsperren bestätigt. Die Gates und drei Durchstiche sind grün. Vier gezielte Gegenproben und der
Installations-Gegenfall zeigen die erwarteten Fehler.

## DoD, Reviews und Carveout

| Lieferzusage | Unabhängig geprüfter Nachweis |
|---|---|
| PERS-CT-09 und CO-008 R-7 | `RecordLocks` verwendet dieselbe transaktionsgebundene Identität für lesende Sperren und Primärschlüssel-Schreiber. Sie enthält Namensraum, Tabelle, Geltungsbereich und typisierte Schlüsselwerte in Spaltenreihenfolge. Der reale Fehlzeilen-Test hält einen Schlüssel, beobachtet den wartenden Insert und seine Freigabe nach Abort. Unabhängige Transaktionen belegen davon abweichende Mandanten, Tabellen und Schlüsselbestandteile. Die `get`-/`find`-Probe beobachtet den Vorrang eines wartenden `EXCLUSIVE` und unmittelbaren Wiederaufruf des geteilten Halters. Der Indexseitenfall versetzt den zuerst gewählten Datensatz während der Wartezeit und beobachtet nach Savepoint-Rollback die freigegebene alte Schlüsselposition. PERS-CT-14 belegt die verschiedene Schreibweise von `TEXT` und die Gleichheit von UUID-Schreibweisen im SQL-Wert. |
| Acht Datentypen und Altbestand | Das native Record-Orakel vergleicht SQL-Typen und Fachwerte für `TEXT`, `BIGINTEGER`, `DECIMAL`, `BOOLEAN`, `DATE`, `DATETIME`, `UUID` und `JSON`. Ein vorhandenes JSON-`null` bleibt von SQL-NULL unterscheidbar. Falsche Schlüssel- oder Abfragewerte bleiben Programmfehler. Der PostgreSQL-Vorschritt prüft in einer Nicht-UTC-Sitzung positive und negative Epoch-Millisekunden, UUID, JSON und SQL-NULL. Überlange Korrelation, normalisierte UUID-Kollision und später JSON-Fehler rollen den Vorschritt zurück. Der Katalogvergleich beobachtet Pflichtspalten, Default, Constraints und Indizes der fünf vollständigen Vorgängertabellen gegen den tatsächlich per Referenz-SQL und d-migrate aufgebauten Stand. |
| Prozess, Korrelation und Zieltexte | UUIDs und UTC-Zeitspalten bleiben in Anlage, Lease und Fortsetzung des produktiven Prozesses nativ. Der JSONB-Prozessstand hält die Ergebnislisten. Vier Korrelationsspalten halten den Text bis 128 Zeichen und die übergebene Schreibweise. Prozessinstanz und Provisionierungsauftrag erhalten kanonischen CauseSet-Text einschließlich maskiertem U+0000. `desired` und `verification` sind Text für kanonische Dokumente mit freien Zielzeichenfolgen. Der Rohwert- und Leserfall belegt U+0000 im Dokument, einschließlich `verification.externalId`. Die separate skalare SQL-Textspalte `external_id` behält ihren Vertrag. `subject_person_ids` bleibt natives JSONB. |
| Öffentliche Port- und Verbraucherschnittstelle | `RecordValue` ist der gemeinsame Obertyp für die bisherigen zulässigen Fachwerte und die fünf nativen Record-Varianten. Die bisherigen direkten Unterarten von `TypedValue` bleiben erhalten. Kotlin kann `List<TypedValue>` als Schlüsselliste weiter übergeben. Eigene Implementierungen und Aufrufer mit explizit enger gelesenen Record-Feldern, Filtern und Cursorpositionen stellen auf `RecordValue` um. JVM-Aufrufer von Konstruktor oder Wert-Getter von `Bound` bauen neu. Der nachgezogene Port-Textstand belegt den Quellvertrag. [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) und SPEC-079 grenzen den Release-ABI-Vergleich gegen das letzte freigegebene Artefakt ab. |

R2 schließt die vier Funde aus R1 an kanonischen Zieltexten, versiegeltem Fachtyp, Migrationskatalog und der alten
Warteseite. Deren integrierte Produktionspfade und die zugehörigen Positivorakel entsprechen dem Herkunftsstand. Der
Integrationsreview bestätigt die gemeinsame Sensorbeschreibung und den erhaltenen Katalog-Fallpfad.

**Dokumentationsbefund** · Auf `700d0ee3` beschreibt die öffentliche Anleitung für eigene Adapter noch einen älteren
RecordStore. Sie nennt beim belegten Primärschlüssel `CONFLICT` , führt `eraseTenant` als fehlend und nimmt fehlende
Schlüssel von der Sperre aus. `4a394b6c` korrigiert diese drei Aussagen und dokumentiert `RecordValue` sowie die
Kotlin- und JVM-Umstellung. Der Nachfolger ändert die Adapteranleitung.

**Sperrnachweis für den Installationsbereich** · Der vorhandene PostgreSQL-Fall belegt, dass Installationsdaten aus
unterschiedlichen Mandantentransaktionen sichtbar sind, mit der Objekttransaktion zurückrollen und mit `SHARED`
gelesen werden können. Der getrennte konkurrierende Fehlzeilen-Test verwendet Mandantentabellen. Auf dem
ursprünglichen Prüfstand gab es für den gemeinsamen Installations-Sperrschlüssel in verschiedenen Transaktionsscopes
noch kein Warte-Orakel. Der Produktionscode setzt für diesen Bereich `tenantId = null` unabhängig vom
Transaktionsscope. Der Ergänzungscommit `a1ad4ce69` führt dasselbe unbelegte Installationsobjekt mit `EXCLUSIVE` in
zwei Datenbanksitzungen. Er deckt Installation zu Mandant und Mandant zu anderem Mandant ab. `pg_locks` muss den
zweiten Advisory-Lock tatsächlich als wartend melden. Ein anderer Installationsschlüssel lässt sich währenddessen
anlegen. Der Zustand nach Commit bestätigt die Freigabe. Der Aufbau verwendet die konfigurierte Installationstabelle
in einer eigenen Probedatenbank. Der isolierte Positivlauf auf `a0f6c671` besteht alle sechs fokussierten Fälle. Die
Gegenprobe nimmt den Transaktionsscope fälschlich in die Schlüsselidentität auf. PostgreSQL meldet dadurch keinen
wartenden Advisory-Lock. Genau dieses Orakel ist rot, Make-Exit 2, ein Fehlschlag bei sechs Fällen. Der Test ist in
der gemeinsamen Fassung enthalten und besteht dort im PostgreSQL-Integrationslauf.

## Laufnachweise und Grenzen

- Der echte PostgreSQL-Positivlauf auf `db19192a` zeigt 131 Tests, ohne Fehler, Fehlschläge oder Skips. Die
  Rohberichte enthalten fünf native Wert- und Schlüsselfälle, drei Migrationsfälle, 13 Prozess- und sieben
  Provisionierungsfälle. Diese Quelle trägt den Vergleich der produktiven Pfade und ersetzt den endgültigen
  Hauptzweiglauf nicht.
- `make docs-check` ist in der Integrationsfassung ohne Befund. Der zunächst schreibgeschützte Gradle-Wrapper-Pfad
  blockierte beim Signatur-Aufruf die vorgeschaltete Werkzeugprüfung. Der nachfolgende Aufruf mit verfügbarer
  Werkzeugablage lief erfolgreich. Das markiert die behobene Umgebungshürde der Signaturprüfung.
- Die gezielte Fehlzeilen-Gegenprobe auf `db19192a` überspringt `EXCLUSIVE` für die Schlüsselfixture.
  `make durchstich` meldet Exit 2. Die fokussierte RecordStore-Suite führt fünf Fälle und meldet genau zwei
  Abweichungen. Die Fehlzeilenprobe und das Vorrangorakel sehen die jeweils erwartete wartende Advisory-Sperre
  nicht.
- Die drei übrigen Rotläufe auf `db19192a` melden Make-Exit 2 und je einen vorgesehenen Fehlschlag. Die veraltete
  Indexseite liefert Rang 1 statt der neu gültigen Seite Rang 2. Die gelockerte Dezimalbindung lässt die erwartete
  `IllegalArgumentException` ausbleiben. Die Verkürzung der Epoch-Konvertierung auf ganze Sekunden liefert
  `1969-12-30T23:59:59Z` statt `1969-12-30T23:59:59.999Z` .
- Der vorangegangene Haupt-Gate auf `a1ad4ce69` scheitert bei zwei `compileTestKotlin` -Tasks. Die Signaturen von
  `AssignmentGateTest` und dem Provisionierungs-`MemoryObjectStore` verwenden am Objektport irrtümlich
  `List<RecordValue>` . Der geprüfte Korrekturdiff stellt beide auf `List<TypedValue>` zurück. Die produktive
  RecordStore-Signatur bleibt unverändert. `ee962f90` präzisiert darüber hinaus die Nutzeranleitung zum Neubau für
  die frühere `Bound` -Signatur.
- Auf `ee962f90774ce6509942da77dfdf4db7fbceee25` endeten `make durchstich` , `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` jeweils mit Exit 0. Das neu ausgewertete Originalarchiv `durchstich-junit.tar.gz`
  zählt 148, 13 und 1 Fälle in 24, 1 und 1 Suiten, ohne Fehler, Fehlschläge oder Skips. Die gemeinsame Datei
  `commit` ordnet die Exitdateien und Laufprotokolle diesem Stand zu. Das Archiv hat SHA-256
  `ac18ae9f8322ca61f3eb68dd118578c38ff76702163e54a3d807d168a87b1ad7` . Der PostgreSQL-Lauf enthält sechs grüne
  RecordStore-Wert- und Sperrfälle, darunter die neu eingeführte Installationsprobe, und drei grüne Migrationsfälle.
- Auf `ee962f90` waren alle geführten Testeinheiten der Matrix grün. `make gates` endete anschließend mit Exit 2 am
  SOLID-Befund `MAX_CYCLOMATIC_COMPLEXITY` für `RecordColumn.read` . Der Vertragsbericht nach SOLID wurde in diesem
  Lauf nicht erreicht.
- Die beiden Folgediffs betreffen gemeinsam allein `PostgresRecordValues.kt` . `ac8fef08` zieht die bestehenden
  `wasNull()` -Prüfungen für Boolean und Integer in private Helfer. Der SOLID-Vorlauf meldete danach noch denselben
  Befund. `1acc8e21` bündelt die bereits vorhandenen Nullprüfungen der sechs Referenztypen. Jede Spalte verwendet
  weiter genau einen identischen JDBC-Getter. `wasNull()` folgt bei primitiven Typen direkt auf den Getter.
  SQL-NULL, `false` , `0` , die UTC-Konvertierung und der kanonische JSON-Wert behalten ihre bisherige Behandlung.
  Die statischen Nachschauen R3/R4 bestätigen den Übergang. Der SOLID-Vorlauf auf `1acc8e21` zählt null Befunde.
- `make gates` endete auf `1acc8e21b364bd5f4f9d187f8a7bde962ab5992a` mit Exit 0. Der Gate-HEAD nennt genau diesen
  Commit. SOLID meldet null Befunde, `contract-test` meldet 556 PASS und 0 FAIL, `stempel-check` meldet gültige
  Stempel und 254 Selbstprobefälle ohne Abweichung. Von 44 stempelbaren Einheiten übernimmt der Lauf 38. Die übrigen
  sechs wurden gefahren. Das vollständige Protokoll liegt als `1acc8e21-gates.log` vor.
- `make durchstich` , `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten auf
  `1acc8e21b364bd5f4f9d187f8a7bde962ab5992a` jeweils mit Exit 0. Das frische JUnit-Archiv `durchstich-junit.tar.gz`
  zählt 148, 13 und 1 Fälle in 24, 1 und 1 Suiten. Es enthält keine Fehler, Fehlschläge oder Skips. Seine SHA-256
  lautet `cc9d8bc88e32268116eaaec5f2f7936fc0509ac5c9b31107b9b3bd905e63a931` . Der PostgreSQL-Lauf enthält sechs
  grüne RecordStore-Wert- und Sperrfälle einschließlich der Installationsergänzung und drei grüne Migrationsfälle.
  Der Planner hält die Nachweise zu CO-008 R-2, R-7 und R-17, Lerneintrag, Beobachtung und Risikoausgänge fest.
- Die produktiven Ergänzungen am Prozesszustand bleiben bei W004. Fehlende fachliche IAM-Spalten, Indizes und
  Schlüssel bleiben bei W005. Der Release- und Flyway-Nachweis liegt in den benannten späteren Wellen.

# Verifikation für slice-253 · 2026-12-08

**Prüfstände** · Herkunftslauf auf `40f2d56f6f0c3dd5bb7c8274be2821207633857d`, Integrationslauf auf
`fdaac7bb8782269f18258d2f41207bb9dd2f97fa`, anschließender `main` auf `a089b1b1bd5ff4a1441e5c3cb96c89e879cff719` mit dem
Slice-Commit `eace89ca`. Die gemeinsame Hauptzweigbasis `308a5234` liegt auf der Historie von `origin/main`. Die Prüfung
verwendet die sauber ausgecheckten Herkunfts- und Integrationsstände, das commitgenaue Git-Delta und die vorhandenen
Laufartefakte.

**Verdikt** · Die drei fachlichen Lieferzusagen und die vier gezielten Gegenproben sind bestätigt. Auf dem integrierten
Hauptstand stehen die vollständigen Gates und die exakten Durchstichnachweise aus.

## Lieferzusagen und Review

| DoD | Unabhängig geprüfter Nachweis |
|---|---|
| Kette mit Archivpräfix und Prüfpunkt, Scope und Cursor | Der durch d-migrate installierte PostgreSQL-Pfad führt den ausführbaren `AuditChainStoreContract` mit PERS-CT-16 aus. Die Logik bindet Cursor und Seite an dieselbe Kette in einer SQL-Anweisung. Ein unbekannter oder fremder Cursor ergibt `AuditCursorNotFound`. Die Grenzprobe beobachtet per separater SQL-Abfrage die Sequenz 2 und die Partition 1–2 / 3–5 bei unveränderten Ereignissen sowie die vorherige Grenze nach Rollback. Der Kettenkopf und die Archivgrenze überstehen das Entfernen der Zeilen. Der nächste Append setzt den bisherigen Hash fort. |
| Ausstellerschlüsselstand | Die Referenzkomposition bindet `AuditIssuerKeyRecord` an `PostgresAuditChainStore`. Der Leser sucht das Ereignis `SECURITY_POLICY_RELAXED` für Mandant, Aussteller und genau die RSA-Mindestbitzahl des Tokens. Der Portvertrag führt Online- und Archivtreffer, einen fehlenden Treffer und Lesestörung nach voriger Bestätigung aus. Die Probe auf der zweiten Seite unterscheidet den Transportparameter vom Tokenparameter. Ein weggefallener interner Cursor ergibt `PERSISTENCE_UNAVAILABLE`. Bei bestätigtem `CONFLICT` beginnt der Leser einen neuen vollständigen Transaktionsversuch bis zur konfigurierten Grenze. Ausfall und unbekannter Transaktionsausgang enden unmittelbar mit `PERSISTENCE_UNAVAILABLE`. |
| Exakte Kennungen und Siegel | Das additive Referenzschema liest eine vorher erstellte Altzeile mit den sechs wörtlichen Zeichen `\u0000`. Der neue Datensatz speichert in beiden Fachkennungen ein echtes U+0000. Die Rohwerte `false` und `true` für das Kodierungsmerkmal belegen die Unterscheidung. Die Probe prüft beide vorher festgelegten Hashwerte, ihre Rekonstruktion aus Fachwerten, den Vorgängerhash und den Prüfpunkt-Roundtrip. |
| Review R2 | F-1 ist durch die iterative Audit-Dekodierung und den PostgreSQL-Fall mit 96 Ebenen und vollständig rekonstruiertem Siegel gehalten. F-2 liest Installationsbindung und Prüfpunkte in einer SQL-Anweisung, bevor ein fremder Prüfpunkt dekodiert werden könnte. F-3 ist durch den echten Transaktionsretry-Nachweis gehalten. F-4 (LOW) bleibt als Testaufbau-Befund bestehen: Der JDBC-Proxy lässt beim Erstbindungsfall einen separaten Schreibvorgang in einem weiteren Faden festschreiben und wartet höchstens fünf Sekunden. Dieser Ablauf gehört allein zum Orakel. Der Planner hält den Ausgang in der Closure fest. |

## Gezielt gebrochene Zusagen

Jeder Lauf installierte auf `40f2d56f` eine einzelne Änderung in genau einer Produktionsdatei. Pro Lauf wurden 108
PostgreSQL-Fälle ausgeführt. Die XML-Summen zeigen jeweils einen Fehlschlag, null weitere Fehler und null Skips. `make
durchstich` meldete jeweils Exit 2.

| Änderung | Beobachteter Fehlschlag |
|---|---|
| Archivgrenze wird nach weiter bestehender Kopfprüfung nicht geschrieben | Die SQL-Probe erwartet Grenzsequenz 2 und liest `NULL`. |
| Installationsbindung und Prüfpunkte werden getrennt gelesen | Der konkurrierend gesetzte fremde Erstprüfpunkt wird nicht abgewiesen. Das Orakel erhält die erwartete `BlfException` nicht. |
| Allgemeine JSON-Tiefengrenze gilt zusätzlich für gespeicherte Audit-Fachwerte | Der 96-stufige Governance-Datensatz scheitert beim Lesen mit `TransactionFailed(UNAVAILABLE)` und der SQL-Diagnose zur unlesbaren Audit-Zeile. |
| Bestätigter Lesekonflikt wird sofort als Ausfall behandelt | Der erwartete Treffer nach dem erneuten Transaktionsversuch endet mit `PERSISTENCE_UNAVAILABLE`. |

## Abgleich zum Hauptstand und Laufgrenzen

- Die drei Durchstiche des Herkunftsstands `40f2d56f` endeten mit Exit 0. Die Original-XML zählen 108 PostgreSQL-, 13
  Keycloak- und einen Ganzer-Weg-Test ohne Fehler oder Skips. Alle sieben Fälle des `AuditLesepfadDurchstichTest` sind
  grün.
- 13 der 16 Slice-Dateien sind in `fdaac7bb` bytegleich: `PostgresAuditChain.kt`, `PostgresAuditChainStore.kt`,
  `PostgresAuditLog.kt`, `PostgresAuditRows.kt`, `PostgresAuditLogTest.kt`, `AuditIssuerKeyRecord.kt`, `AuditJson.kt`,
  `JsonReader.kt`, `Audit.kt`, der Slice-Plan, `AuditLesepfadDurchstichTest.kt`, `AuditSchreibpfadDurchstichTest.kt` und
  `Basiskomposition.kt`.
- Die drei gemeinsamen Dateien erweitern unterschiedliche Bestandteile. `postgresql-base.yaml` enthält zusätzlich die
  Outbox-Feldgruppen als Text, Zeitreste und den erweiterten Outbox-Index. Die Neuberechnung stellt strukturierte Werte
  als verlustfreien Text dar und führt submikrosekundengenaue Zeitdaten. `durchstich.sql` ergänzt Outbox-Spalten und
  -Altbestand sowie Aktivierungsaufträge, offene Ursachen, Neuberechnungsjob und Vermerke. Die Audit-Tabellen,
  Archivgrenzen und Kodierungsmerkmale stammen unverändert aus slice-253. `harness/README.md` führt die
  Sensorbeschreibung für die gemeinsamen Adapterprüfungen zusammen.
- Der Integrationslauf auf `fdaac7bb` meldet Exit 0 und 122 PostgreSQL-Fälle ohne Fehler oder Skips, darunter alle
  sieben Audit-Lese-, acht Outbox- und sechs Neuberechnungsfälle. Das vollständige Baumdelta zu `a089b1b1` betrifft
  Planungs- und Review-Dokumente sowie Stempel. Ausführbarer Code, Schemaressourcen, Sensorbeschreibung und Testinhalte
  sind bytegleich.
- **Noch offen auf dem exakten Hauptstand** · Gesamtausgang von `make gates` und bestätigter Gate-HEAD sowie Exit- und
  XML-Belege für `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` auf `a089b1b1`. Der
  Gate-Lauf hat begonnen. Die Closure hält Lerneintrag, Risiken und Beobachtungen fest. Den periodischen Verifier und
  das Aufbewahrungsverfahren trägt Wave 004.

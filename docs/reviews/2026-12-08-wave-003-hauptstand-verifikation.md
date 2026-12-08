# Verifikation für die Welle 003 · Hauptstand · 2026-12-08

**Umfang** · `slice-053`, `slice-251`, `slice-264` und `slice-253` auf `main` bei
`f4f0eca37cad2127e097984d43c4a526518b065d`. Die Verifikation liest Git-Objekte, Review-Berichte und die tatsächlich
erzeugten Laufartefakte. Sie verwendet die auf dem Hauptzweig verankerte Basis `308a5234`. Der Übergang vom
PostgreSQL-Integrationskandidaten `fdaac7bb` zu `a089b1b1` berührt nur Dokumente und Stempel. Zwischen `a089b1b1` und
`38d34ed1` ändern sich an den ausführbaren Eingängen der Prozessfilter-Test (`e9658b81`) und die erwartete
ISO-06-Erkennung für den RecalculationStore-Mutanten (`ae31e6b6`). Bis zum endgültigen Prüfstand `f4f0eca3` ändert sich
allein der aus den Portquellen erzeugte Textstand. Die produktiven Adapterpfade sowie die PostgreSQL-Orakel sind in
diesem Übergang bytegleich. Der veröffentlichte Nachfolger `856028f0` übernimmt ausschließlich die tatsächlich erzeugten
Stempel. Sein Baumdelta zu `f4f0eca3` enthält keine weiteren Pfade.

**Verdikt** · Die fachlichen Lieferzusagen von `slice-053`, `slice-251`, `slice-264` und `slice-253` sind auf dem
korrigierten Hauptstand verifiziert. `make gates` und alle drei Durchstiche sind grün. Die gezielten 053/251-Gegenproben
schlagen auf beiden JDKs wie erwartet fehl. Der Befund zum 253-Testaufbau (LOW) bleibt im Risikoausgang zu
dokumentieren.

## Lieferzusagen

| Slice | Unabhängig geprüfter Nachweis |
|---|---|
| `slice-053` · Ledger, RecordStore, Modulressourcen | `CommandLedger` steht im Signaturstand. Principal-Anlage und -Änderung liefern nach erneuter Erlaubnis das erste Ergebnis und weisen veränderten Inhalt ab. Die PostgreSQL-Proben prüfen Ledger, Wirkung, Audit und Outbox sowie abgelehnte Erstaufrufe. Das eigenständige `ASSIGN_ROLE`-Orakel aus `819d7291` setzt den Schritt mit geändertem Rollenwert erneut fällig und belegt das alte Ergebnis ohne zweiten Handleraufruf. Das `END_ASSIGNMENT`-Orakel hält den Rücklauf aus der zuerst begonnenen ADVANCE-Transaktion und die erfolgreiche SHARED-Wiederholung. Beide halten die Ledger-Entsorgung im Abschlusscommit. Der PostgreSQL-RecordStore prüft `primary_key` bei früherer Belegung und beim zweiten Insert in derselben Transaktion sowie die Behandlung eines konkurrierenden Inserts, Rückrollen, `insertIfAbsent = false` und Constraint-Namen. Die Produktprobe liest die fünf IAM-Ressourcentabellen und das Command-Schema in einer Datenbank. Die fachlichen Schemaergänzungen bleiben bei W005, die Typabbildung und der vollständige Sperrnachweis von PERS-CT-09 bei `slice-059`. |
| `slice-251` · Reproduzierbare Schemaableitung | Zwei unabhängige Registrierungen liefern gleiche Dateien und Digests. Der PostgreSQL-Durchstich installiert d-migrate-DDL aus genau dieser Ableitung in leerer Datenbank. Zwei Mandanten teilen dieselbe Objekt-ID. SQLSTATE `23505` belegt Eindeutigkeit, SQLSTATE `23503` den fremden Verweis. `EXPLAIN` verwendet den abgeleiteten Index und führt ihn nach dem Entfernen nicht mehr. Die frühere FK-Gegenprobe zeigt das ausbleibende Ausnahmeorakel, sobald die Referenz fehlt. F-1 aus dem Schema-Review ist durch die Quellenprüfung in `slice-264` abgedeckt. F-2 und F-3 bleiben gehalten. Für F-4 lehnt die Ableitung eine physische Namenskollision ab. F-5 aus R2 ist mit `d58a43c1` korrigiert: Der gemeinsame Validator lehnt eine leere Schemaergänzung vor der Ausgabe ab. |
| `slice-264` · Dialektgrenze nach [ADR-0096](../plan/adr/0096-sql-ausdruecke-allein-im-postgresql-adapter.md) | Alle drei Modul-Einstiege verwenden den gemeinsamen Quellenleser. Ein syntaktisch gültiges SQL-CHECK in einer Ressource scheitert mit Datei-, Tabellen- und Constraint-Anker. Der PostgreSQL-Adapter validiert und rendert typisierte ENUM- und Singleton-Regeln. Die vier Alt-Neu-Dateien auf JDK 21.0.13.1 und 25.0.5.1 sind bytegleich mit SHA-256 `a14bfbd1e0adca72259a541efa944ada0b863c450008a7cd54b878a919ed0124`. Ein gezielter Quellenmutant auf `308a5234` erzeugt genau den erwarteten Fehler im Abweisungsorakel. Der ergänzte produktive d-migrate-Fall aus `bcdbe0aa` prüft auf der aus der Schemadatei installierten PostgreSQL-Datenbank einen erfolgreichen `TRUE`-Insert mit Rücklesen, den benannten CHECK in `pg_constraint` und `FALSE` mit SQLSTATE `23514`. Das ENUM-Orakel prüft `ACTIVE` und `UNKNOWN`. Der RecordStore hält den Namen eines verletzten CHECK in `RecordViolation`. Ein eigener Oracle-Adapter nutzt dieselben dialektfreien Ressourcen und verantwortet sein DDL. |
| `slice-253` · Audit-Lesepfad | `AuditChainStore` liest PERS-CT-16 auf PostgreSQL, bindet Cursor an die eigene Kette und liefert für einen unbekannten Cursor eine neutrale Abweisung. Das Archiv-Orakel beobachtet Grenzsequenz, Partition und Rollback mit gesonderter SQL-Abfrage. Bindung und Installationsprüfpunkte stammen aus einem SQL-Lesebild. Der Ausstellerleser unterscheidet Treffer, Abwesenheit und Störung, führt den gesamten Seitenlauf nach bestätigtem Konflikt in einer neuen Transaktion aus und hält das Retry-Budget. Die additive Schema-Probe unterscheidet wörtliches `\u0000` von echtem U+0000 in beiden Fachkennungen, rekonstruiert beide vorher festgelegten Hashwerte und hält die Kette. Die R2-Gegenproben für Archivgrenze, Erstbindung, 96-stufige Governance und Konfliktwiederholung zeigten je einen isolierten erwarteten Fehler auf `40f2d56f`. Der begrenzte Wartepunkt des Erstbindungs-Testproxies aus R2 F-4 (LOW) bleibt ein Befund des Testaufbaus. Periodischer Verifier und Aufbewahrungsverfahren verbleiben in W004. |

## Beobachtete Laufbelege

- Die aufgezeichneten JDK-Tests von `38d34ed1` zeigen `ProcessKernelTest` mit 12 Fällen je JDK und `PostgresSchemaTest`
  mit acht Fällen je JDK. Die XML-Fälle zu `ASSIGN_ROLE`, `END_ASSIGNMENT`, Schemaergänzung ohne Tabellen und Ablehnung
  von SQL-CHECKs sind auf beiden JDKs namentlich grün. Die erwartete zusätzliche ISO-06-Erkennung ist belegt. Sie
  betrifft den RecalculationStore und ist kein Nachweis der gezielten Ledger- oder Schema-Gegenprobe.
- Die 053-Vorbelege zeigen im produktiven PostgreSQL-Fall das Weglassen von Reautorisierung, Erstautorisierung oder
  Ledger-Aufräumen mit drei erwarteten Einzelfehlern. Die früheren Proben wiesen außerdem Fehler der Inhalte, des
  Prozess-CAS und des Kollisionsvertrags nach. Diese Belege betreffen andere Änderungen als die neue gezielte
  ASSIGN_ROLE-Gegenprobe.
- Auf dem Integrationskandidaten `fdaac7bb` liefen 122 PostgreSQL-Fälle ohne Fehler oder Skips. Das umfasst alle sieben
  Audit-Lesefälle sowie die Schemafälle und die neuen Speicherpfade. Der frühere 264-Positivlauf auf `308a5234` plus
  reinem Testdiff hat die Singleton-Zusage bereits mit der tatsächlichen Datenbank belegt.

## Korrigierter Gate-Befund

`make gates` auf `38d34ed1` meldete 556 grüne Vertragsfälle und grüne Testeinheiten. Der Gesamtprozess scheiterte
anschließend am `port-signaturen-check` mit Exit 1. Im erzeugten Textstand fehlte der vorhandene Import
`java.util.IdentityHashMap` aus `blf-api/Audit.kt`. `make port-signaturen-schreiben` hat den Eintrag erzeugt. `f4f0eca3`
übernimmt genau die eine ausstehende Zeile in `tools/repo/ports/signaturstand.txt`. Die vollständige Folgeprüfung endete
auf diesem Commit mit Exit 0. Der Gate-HEAD nennt genau `f4f0eca3`. Der `port-signaturen-check` und `stempel-check` sind
grün. `contract-test` meldet 556 PASS und 0 FAIL. Der Lauf übernahm 42 der 44 stempelbaren Einheiten und fuhr zwei
Stichproben.

## Exakte Durchstiche

`make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten auf `f4f0eca3` jeweils mit Exit
0. Das frische JUnit-XML zählt 122 PostgreSQL-Fälle, 13 Keycloak-Fälle und einen Ganzer-Weg-Fall. Es enthält keine
Fehler, Fehlschläge oder Skips. Der PostgreSQL-Lauf enthält beide Schemafälle, alle sieben Audit-Lesefälle und alle 14
RecordStore-Fälle.

## Gezielte 053/251-Gegenproben auf dem Prüfstand

Der isolierte Klon stand auf `f4f0eca3`. Der Produktionsdiff übersprang die Ledger-Wiederholung ausschließlich für
`ASSIGN_ROLE` und entfernte die Abweisung der leeren Tabellenmenge. Ein getrennter Werkzeugdiff beschränkte `make test`
auf die beiden Testklassen je JDK und schrieb keine Stempel. `make test` endete mit dem erwarteten Exit 2.

- `ProcessKernelTest` führt pro JDK zwölf Fälle aus. Genau der `ASSIGN_ROLE`-Fall scheitert mit `expected: <STEPPED> but
  was: <RETRY>`. Das `END_ASSIGNMENT`-Orakel bleibt grün.
- `PostgresSchemaTest` führt pro JDK acht Fälle aus. Genau die leere Schemaergänzung scheitert mit der erwarteten, beim
  Mutanten ausbleibenden `IllegalArgumentException`. Die übrigen Schemaorakel bleiben grün.
- Die vier JUnit-Dateien ergeben zusammen 40 Tests, vier erwartete Fehlschläge, null Fehler und null Skips. Der
  Isolationsklon wurde bereinigt.

Closure-Notizen, Beobachtungen und dokumentierte Risikoausgänge vervollständigen die administrativen DoD-Punkte der vier
Slices.

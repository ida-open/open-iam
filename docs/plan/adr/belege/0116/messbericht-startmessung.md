# Messbericht: Startmessung von `blf-persistence-postgresql`

**Aufbau:** Stand `3744d2605` (Hauptzweig), eigener Arbeitsbaum ohne Änderungen, `make test` und danach
`make coverage-check`, beide Exit 0. `make test` übernahm die Stempel beider Einheiten des Moduls
(`test-blf-persistence-postgresql-jdk21` und `-jdk25`, Entscheidung `uebernommen`); gemessen ist allein die Einheit
auf dem Übersetzungsziel, `test-blf-persistence-postgresql-jdk21`. Im Messfenster lief in einem anderen Arbeitsbaum
`make gates`; die Zählung liest eingecheckte Messdateien und übersetzte Klassen und hängt nicht an der Last.

## Modulzeile des Gates

Aus [`coverage-check.txt`](coverage-check.txt) und [`roh.txt`](roh.txt), in der Rundung des Berichts:

| Größe | Wert |
|---|---|
| Zeilen gedeckt / gemessen | 2319 / 3240 (71.5 %) |
| Zweige gedeckt / gemessen | 1413 / 1988 (71.0 %) |
| Untergrenze | 70 % |
| Abstand zum Ziel (Bericht) | 8.5 Prozentpunkte |
| Abstand in Zeilen: `ceil(0,8 × 3240) − 2319` | 2592 − 2319 = 273 |

Klassenausnahmen des Moduls (Feld `klassenausnahmen`): `JdbcAuditRow` 0/6, `JdbcCounterErasure` 0/15,
`JdbcOutboxReadAccess` 0/22, `JdbcOutboxWriteAccess` 0/21, je 0 Zweige; dazu `JdbcArchiveWrites` 0/29 in
`blf-archive-postgresql`. Ausgenommen sind fünf Klassen von zehn, die größte hat 29 Zeilen.

## Zählung je Datei

`messen.sh` rechnet mit `KlassenAbdeckung.java` dieselben Summen wie das Gate: Zeile `summe` in [`alle.tsv`](alle.tsv)
ist 2319 / 3240 Zeilen und 1413 / 1988 Zweige. Allein mit der Messdatei des Moduls ([`allein.tsv`](allein.tsv)) sind
es 2293 Zeilen; 26 Zeilen deckt nur eine Messdatei eines anderen Moduls. Ungedeckt sind 921 Zeilen in 35 Dateien.

## Einteilung der ungedeckten Zeilen

[`einteilung.awk`](einteilung.awk) ordnet jede der 921 Zeilen einer Klasse zu ([`einteilung.tsv`](einteilung.tsv)):

| Klasse | Zeilen | Bedeutung |
|---|---:|---|
| Logik | 165 | jede andere Zeile: Entscheidung, Umrechnung, Fehlerzweig, Weitergabe an einen Typ des Moduls; ein Unit-Fall kann das Ergebnis gegen Fakes einer Naht zusichern, ohne Datenbank und ohne Doubles von JDBC |
| Messung | 50 | `PostgresJfr.kt` (37) und `PostgresMessmarken.kt` (13): Ereignisse des Messlaufs über JFR; ein Fall kann sie mit einer Aufzeichnung in der Test-JVM zusichern |
| JDBC | 706 | die Zeile selbst ruft oder bindet über ein Objekt aus `java.sql`, deklariert, erzeugt oder übergibt eines, trägt SQL-Text oder ist nur Teil eines solchen Ausdrucks |

Die Logik-Zahl ist eine **Obergrenze** für Weg (a): Das Urteil gilt je Zeile und zählt eine Zeile als Logik, wenn sie
selbst kein Objekt aus `java.sql` braucht, gleich ob ihre Naht schon besteht. Liegt sie in einer Klasse, die eine
`Connection` hält, erreicht ein Unit-Fall sie erst nach einer Naht. Größte Posten der Logik: `PostgresStores.kt` 29,
`PostgresUnitOfWork.kt` 16, `PostgresAuditLog.kt` 14, `PostgresAuditChain.kt` 13, `PostgresOutboxStore.kt` 12,
`PostgresPolicyDataSource.kt` 12, `PostgresCounterStore.kt` 10, `PostgresRecalculationStandUpgrade.kt` 9. Größte
Posten von JDBC: `PostgresStores.kt` 120, `PostgresAuditChainStore.kt` 78, `PostgresPseudonymVault.kt` 70,
`PostgresAuditLog.kt` 64, `PostgresCounterStore.kt` 57.

## Klassen für eine Ausnahme nach ADR-0101 Nr. 8

Aus den Zeilen `klasse` und `methode` in `alle.tsv`, Zeilen gedeckt/gesamt der Klasse:

| Klasse (Datei) | Zeilen | Zweige | Voraussetzung |
|---|---:|---:|---|
| `JdbcRecordSql` (`PostgresRecordSql.kt`) | 0/19 | 0 | eigene Datei |
| `JdbcCommandBatch` (`PostgresCommandBatch.kt`) | 0/14 | 0 | Datei nach dem Klassennamen |
| `JdbcRecalculationAccess` (`PostgresRecalculationAccess.kt`) | 0/11 | 0 | eigene Datei |
| `PostgresCounterStore$JdbcCounterSession` | 0/10 | 0 | als eigene Klasse herauslösen |
| `JdbcRecordMetadata` (`PostgresRecordSql.kt`) | 0/6 | 0 | eigene Datei |
| `JdbcRegisteredObjectAccess` (`PostgresRegisteredObjectStore.kt`) | 0/4 | 0 | eigene Datei |
| Schreibteil von `JdbcObjectDeletionLogAccess` (`record`, `confirm`, Konstruktor) | 0/18 | 0 | Klasse teilen; das Lesen mit Zeilenschleife hat 2 Zweige und bleibt |
| Schreibteil von `JdbcRecalculationStandAccess` (`record`, Konstruktor) | 0/15 | 0 | Klasse teilen; das Lesen hat 2 Zweige und bleibt |

Die Zeilen der geteilten Klassen sind Methodenzeilen auf dem Stand `3744d2605`; nach dem Schnitt misst der Lauf sie neu.
Alle übrigen Klassen mit JDBC-Zeilen haben Zweige (`JdbcAuditStoreAccess` 24, `JdbcVaultAccess` 14,
`JdbcAuditAppendAccess` 10, `JdbcAuditHeadAccess` 10, `JdbcOutboxCursor` 9, `PostgresCounterStore$CounterSlot` 22)
oder mischen JDBC mit Logik (`PostgresTenantRegistry` 55 Zweige).

## Rechnung je Weg

Ziel erreicht, wenn gedeckte Zeilen ≥ `ceil(Ziel × Nenner)`. Eine ausgenommene Klasse verlässt Zähler und Nenner; ihre
Zeilen sind ungedeckt, also sinkt nur der Nenner.

| Weg | Ausgenommen | Nenner | Nötig gedeckt | Fehlende Zeilen | Reichweite von (a) |
|---|---:|---:|---:|---:|---:|
| (a) allein, Ziel 80 % | 0 | 3240 | 2592 | 273 | 165 Logik, mit Messung 215 |
| (a) + (b) fünf Klassen ohne Teilung (19, 14, 11, 10, 6) | 60 | 3180 | 2544 | 225 | 165 / 215 |
| (a) + (b) fünf größte nach Teilung (19, 18, 15, 14, 11) | 77 | 3163 | 2531 | 212 | 165 / 215 |
| (a) + (b) über zehn Klassen, alle Logik gedeckt | ≥ 135 | ≤ 3105 | ≤ 2484 | ≤ 165 | 165 |
| (c) Ziel 75 %, (a) allein | 0 | 3240 | 2430 | 111 | 165 / 215 |
| (c) Ziel 75 %, (a) + (b) fünf größte nach Teilung | 77 | 3163 | 2373 | 54 | 165 / 215 |

Zeile 4: `(273 − 165) / 0,8 = 135` ausgenommene Zeilen. Die acht zweiglosen Kandidaten oben tragen zusammen 97
Zeilen; die übrigen 38 kämen nur aus Klassen mit Zweigen, also erst nach einem Umbau, der sie zweiglos macht. Mit den
fünf bestehenden Ausnahmen sind es mehr als zehn Klassen. Deckt (a) nicht jede Logikzeile, wächst der Bedarf um 1,25
Zeilen je ungedeckter Logikzeile; deckt (a) 60 % der Logik (99 Zeilen), sind es 218 Zeilen.

## Grenze

- Die Einteilung ist ein Urteil je Zeile, keine Messung; ein Reviewer prüft es an `einteilung.tsv`.
- Ein Umbau, der eine Naht einzieht, ändert die Zeilen selbst; die Reichweite beschreibt den Stand `3744d2605`, den
  tatsächlichen Zuwachs misst der Lauf nach dem Umbau.
- Gemessen ist ein Lauf auf JDK 21; die Zählung ist deterministisch, Streuung gibt es nicht.

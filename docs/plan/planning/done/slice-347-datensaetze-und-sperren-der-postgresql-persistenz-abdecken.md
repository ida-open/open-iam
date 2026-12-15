# Slice slice-347: Datensätze und Sperren der PostgreSQL-Persistenz abdecken

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8.

**Berührte Spec-Stellen:** `SPEC-446` Nr. 3 (Datensätze und RecordStore) · `SPEC-441` Nr. 2 a), c), d) und g)
(Transaktion, Fehler und Geltungsraum) · `SPEC-300` Nr. 5 und `SPEC-256` Nr. 11 (Mandantenisolation) ·
`SPEC-470` Nr. 4 (Deklaration der Spaltenformen) · `SPEC-539` (Untergrenzen) ·
`SPEC-542` Anm. 10 Nr. 6 und 7 (Pflichtläufe).

**Verantwortlich:** Codex (Implementer, Zweig `slice-347-umsetzung`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Unit-Tests belegen die Logik des Datensatzspeichers für Datensätze, Werte und Sperren nach `SPEC-446` Nr. 3
und den Geltungsraum des Ports nach `SPEC-441` Nr. 2 g). Für die dazu nötigen JDBC-Zugriffe verwendet der Slice Fakes
schmaler Interfaces (§3). Als erster Slice der Welle mit JDBC-Rand prüft er die Folgepflicht aus
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8 am konkreten Schnitt.
Mit dem ersten tatsächlichen Ausschluss einer JDBC-Klasse baut der Slice die Ausnahme je Klasse (§3).
Andernfalls geht die Folgepflicht an den nächsten Slice der Reihenfolge, der eine Klasse ausnimmt
([Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten)).

**Ist und Ziel:** Die Vorabmessung vom 2026-12-14 mit `make coverage-check` auf `f4a6dcbb2` meldet
`blf-persistence-postgresql` mit 23,6 % (762 von 3217 Zeilen, Untergrenze 20). Bis `05c3deda6` änderten sich allein
Plan- und Review-Dokumente. Die Startmessung ermittelt Modulwert und ungedeckte Zeilen des Gegenstands neu.
`blf-persistence-postgresql` hebt seine Untergrenze nach der Sperrklinke. Das Ziel von 80 % trägt die Folge bis
[slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md).
Gemessen wird allein `make test`; die Läufe mit Testumgebung zählen nicht (Folge-ADR aus
[slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Durchstich-Tests als Ersatz — die Fälle liegen im Quellsatz `test` und laufen unter `make test`; das Ziel misst
  allein sie. Was bisher nur ein Durchstich erreicht, bekommt einen Unit-Test. `make durchstich-abdeckung` zeigt diese
  Zeilen als Diagnose, sein Ergebnis zählt nicht.
- Produktionscode ist auf die für die Fälle nötigen Testnähte aus §3 nach
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 begrenzt. Reine Wertlogik wird direkt getestet.
  Entscheidungen über Geltungsraum, Abfrage, Typ, Sperrmodus und Fehler bleiben über den JDBC-Zugriffen.
- Kein Fall zu registrierten Objekten, Objekten, Relationen, Befehlen, Neuberechnung, Zählern, Audit, Tresor und Ausgang
  — die tragen [slice-348](../in-progress/slice-348-registrierte-objekte-der-postgresql-persistenz-abdecken.md),
  [slice-338](../open/slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md),
  [slice-349](../open/slice-349-auftraege-der-neuberechnung-in-der-postgresql-persistenz-abdecken.md),
  [slice-339](../open/slice-339-neuberechnung-und-zaehler-der-postgresql-persistenz-abdecken.md),
  [slice-340](../open/slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md) und
  [slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md).
- PostgreSQL-Sperrverhalten, Isolation, tatsächliche SQL-Wirkung und Constraints belegt die Integrationseinheit
  der Persistenz. Unit-Fälle belegen die Auswahl und Reihenfolge der Adapteroperationen sowie die Abbildung ihrer
  Ergebnisse. §3 nennt die vorhandenen Träger beider Stufen.
- Kein Fall allein für die Prozentzahl — jeder Fall prüft eine Zusage aus den Kriterien der Anforderungen im Bezug oder
  der Spezifikationsstelle, die sie verfeinert; eine ausgeführte Zeile ohne Zusicherung zählt im Gate, belegt aber
  nichts ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), Konsequenz
  „Zeilenabdeckung misst Ausführung“).
- Kein Fall, der ein Verhalten gegen die Spezifikation festschreibt — zeigt ein Fall eine Abweichung, bekommt sie einen
  Träger mit Kennung (Folge-Slice in `open/`), und der Fall prüft die Zusage, nicht das Ist.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Datensätze: `PostgresRecordStore` hat Unit-Fälle zu Lesen und Schreiben, Compare-and-Set mit passendem und
      abweichendem `expected`, Filter, Grenzen und Cursor sowie zur Abbildung der in `SPEC-446` Nr. 3 g) genannten
      Verletzungen. Falscher Geltungsraum scheitert vor dem Datenzugriff (`SPEC-441` Nr. 2 g)). Abfragen und
      Mutationen auf Mandantentabellen führen den Mandanten (`SPEC-300` Nr. 5).
- [x] Spalten, Werte und Sperren: `RecordColumn`, Wertfunktionen in `PostgresRecordValues.kt` und `RecordLocks`
      haben Unit-Fälle zu Wertform und Typprüfung (`SPEC-446` Nr. 3 b), c), h), j)), zu Sperrmodus, Schlüssel und
      Ablauf von gesperrtem Lesen und Schreiben (Nr. 3 d)). Fakes der Modulnähte liegen im Testquellsatz.
- [x] Fallmatrix und Satztabelle in §3 nennen je zitierter Zusage die Eingangsstände, die festgelegten Rangpaare
      und ihren Fall, vorhandenen Träger oder begründeten Ausschluss.
- [x] Ausnahme je JDBC-Klasse, nur wenn der Slice eine Klasse ausnimmt: Eintrag, Auswertung, Exit 2 und Fälle nach
      [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8 wie in §3, Festlegung in `SPEC-537` und
      `SPEC-539`. Nimmt er keine aus, nennt §7 das, und die Folgepflicht geht nach Welle §5 weiter.
- [x] Untergrenze: Die Zeilen von `blf-persistence-postgresql` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539`
      sind nach der Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
      Nr. 7: größtes Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit
      Zeile in der Historie der Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere
      Untergrenze.
- [x] Normative Fälle leiten ihre Erwartungen aus Lastenheft und Spezifikation ab. Ihre KDocs nennen
      die tatsächlich beobachteten Zusagen. §3/R2 benennt die technischen Bestandsproben und ihren Grund.
- [x] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins — und mit einem roten Fall beobachtet, in einem
      eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht
      in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder ist in §7 als Spec-Lücke benannt (Lehre aus
      slice-300).
- [x] Der Diff in §7 bleibt im Prüfschnitt nach §3. Er enthält Unit-Fälle in
      `blf/adapters/driven/blf-persistence-postgresql/src/test/`, die lokalen Testnähte und den erweiterten
      BOOLEAN-Rundlauf in `PostgresRecordValuesIntegrationTest.kt` samt Probetabellen-Definition.
      `harness/README.md`, `harness/sensors/test.md` und `harness/sensors/integration-test.md` halten die
      betroffenen Bindungen. Untergrenze, `SPEC-539` samt Historie, erzeugte Matrix, Stempel und
      Plan-/Review-Dokumente gehören zum Prüfnachweis.
- [x] Jeder neue oder geänderte normative Fall trägt seine tatsächlich belegten Kennungen als `@spec` im
      KDoc der Klasse oder des Falls. §3/R2 hält den Grund der technischen Fälle ohne eigene Kennung fest.
      Die Zuordnung folgt [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
      Nr. 1 und Nr. 5 und der [Sensorbeschreibung](../../../../harness/sensors/spec-abdeckung.md#der-tag).
      `make spec-abdeckung` meldet Exit 0 und keinen Formbefund. Die Matrix entsteht nach dem letzten Merge
      von `main` in den Zweig und trägt den erzeugenden Stand.
      Den Unit-Bestand hat
      [slice-419](../done/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md) abgeglichen.
- [x] `make gates` ist grün. `make stempel-check` meldet am Verifikationsstand gültige Integrations- und
      Generator-Stempel. Fehlt einer oder ist er ungültig, fährt der Implementer `make integration-test` und
      committet die erzeugten Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Enthält der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets
      nacheinander auf dem Stand, der nach `main` geht, und verankert Exit und Commit je Target in §7
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `PostgresRecordStoreTest.kt` | neu | Geltungsraum, Schreibschutz, Compare-and-Set und Zuordnung der Schreibfehler |
| `PostgresRecordQueryTest.kt` | neu | Präfixe, Grenzen, Ordnung, Cursor und `count` |
| `PostgresRecordLocksTest.kt` | neu | Sperrmodus, Schlüsselidentität und erneutes Lesen innerhalb des Savepoints |
| `PostgresRecordValuesTest.kt` | neu | Physische Spaltenformen, native Werte und Normalisierung |
| `RecordSqlProbe.kt` | neu | Fake der internen SQL-Naht mit erwarteten Aufträgen und gestellten physischen Zeilen |
| `PostgresStores.kt` | update | Ausführung der Satzabfragen, Mutationen und Katalogzugriffe hinter der Modulnaht |
| `PostgresRecordValues.kt` | update | Typprüfung, Kanonisierung und Zuordnung zwischen physischen und fachlichen Werten oberhalb der Naht |
| `PostgresRecordLocks.kt` | update | Auswahl der Advisory-Abfrage, Schlüssel und Ablauf der Savepoints |
| `PostgresRecordSql.kt` | neu | SQL und Parameter an die Transaktionsverbindung, Rohdaten und Metadaten darüber, Savepoints auf derselben Verbindung |
| `PostgresUnitOfWork.kt` | update | Gemeinsame Prüfung des Transaktionsgeltungsraums vor dem Verbindungszugriff |
| `PostgresRecordValuesIntegrationTest.kt` | update | BOOLEAN-Wert und SQL-NULL auf einer lokalen realen Probetabelle |
| `harness/README.md` und `harness/sensors/{test,integration-test}.md` | update | Unit- und Integrationsfälle in den jeweiligen Sensor-Bindungen |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update | Untergrenzen nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 aus dem Lauf auf dem Closure-Stand; beide Zeilen gleich (Pin in `make docs-check`) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Beobachtete PostgreSQL-Units, Referenzanwendung und PostgreSQL-Integration (`AGENTS.md` §3.8) |

**Startmessung des Moduls.** `make coverage-check` endete auf `125f7b732` mit Exit 0.
`blf-persistence-postgresql` erreicht 23,6 % der Zeilen (762/3217) und 22,4 % der Zweige (429/1913) bei
Untergrenze 20. Zwischen Messung und Anspruch änderte der Start von Slice 437 ausschließlich Planungsdokumente.
Vor dem ersten neuen Fall wurden dieselben Messdaten mit `openiam.abdeckung.Abdeckung` aus dem Gate gegen die
übersetzten Klassenfamilien getrennt ausgewertet. Das Modul lieferte auf denselben Eingängen 762/3217 Zeilen und
429/1913 Zweige. Die Familien schließen generierte innere Klassen ein. Beleg `start-klassen.roh`.

| Klassenfamilie | Zeilen gedeckt/gesamt | Zweige gedeckt/gesamt |
|---|---:|---:|
| `PostgresRecordStore` | 0/235 | 0/156 |
| `RecordColumn` | 0/51 | 0/45 |
| `PostgresRecordValuesKt` | 0/33 | 0/27 |
| `RecordLocks` | 0/28 | 0/16 |

- Bei Bedarf zeigt die Diagnose `make durchstich-abdeckung` je Modul, wie viele Zeilen die Läufe mit Testumgebung
  zusätzlich zu `make test` erreichen. Die Startmessung und die Untergrenze stammen aus `make coverage-check`.
- Erwartungen kommen aus den Kriterien der Anforderungen im Bezug und aus den genannten Spec-Stellen, nicht aus der
  Ausgabe des Ist-Codes. Ein Fall, der nur mit dem Ist grün wird, ist ein Befund, kein Fall.
- Fehlt die Zusage für eine ungedeckte Zeile in der Spezifikation, bekommt sie keinen Fall; §7 nennt die Stelle als
  Spec-Lücke mit Träger. Ein Modul, das so unter dem Ziel bleibt, bleibt dort, bis der Träger entschieden ist.
- `RecordSql` führt vorbereitete Anweisungen auf der Transaktionsverbindung aus und gibt physische Spalten und
  Werte aus `RecordRows` weiter. `PostgresRecordStore` bestimmt SQL und Parameter, `RecordColumn` die Wertformen,
  `RecordLocks` den Advisory-Schlüssel und die Savepoint-Folge. Der Geltungsraum wird vor dem Öffnen dieser Naht
  geprüft. `eraseTenant` bleibt am bestehenden `RecordErasure` und der PostgreSQL-Verbindung.
- `SPEC-446` Nr. 3 e) bindet Schlüssel, Mandant und alle `expected`-Bedingungen in dieselbe Änderung oder Löschung.
  Bei fehlender Zeile oder abweichendem Wert liefert der Port `false` ohne Wirkung. `RecordViolation` aus Nr. 3 g)
  trägt Tabelle und Constraint der fehlgeschlagenen Schreiboperation. Die Entsprechung `null` zu SQL-`NULL` bleibt
  eine eigene Zelle. `SPEC-441` Nr. 2 d) trägt Fehler der Transaktion, Nr. 4 b) die Versionsbedingung des
  Objektports.
- `SPEC-441` Nr. 2 g) und `SPEC-446` Nr. 3 a) binden die Tabellenart und den Aufruf an den Transaktionsgeltungsraum.
  Unit-Proben halten `ScopeViolation` für einen fremden Mandanten vor Metadaten-, Sperr- und Satzabfragen. Ein
  deklarierter Installationssatz ist in beiden Geltungsräumen erreichbar. Für mandantengebundene RecordStore-Zeilen
  bindet der Speicher `tenant_id` in Prädikaten und Schreibwerten. Die Abfragen nutzen die vorhandene Verbindung der
  Transaktion.
- `SPEC-446` Nr. 3 d) verlangt auch für einen fehlenden Schlüssel eine Sperre. `RecordLocks` wählt Modus und
  vollständigen Schlüssel oberhalb der Naht. Die Schlüssel enthalten Tabelle, Mandant oder Installation und die
  fachlich verglichenen Schlüsselwerte. Bei `find` steuert die gemessene Logik das Sperren, erneute Lesen und den
  Rücksprung zum Savepoint, wenn die Seite sich ändert. Die Advisory-Sperre greift unabhängig vom Zeilenbestand.
  `FOR UPDATE` wirkt auf vorhandene Zeilen.
- Bestand zur Fallmatrix aus §2:
  [slice-419](../done/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md) hält im
  Unit-Quellsatz `RecordErasureTest` für Fremdschlüsselreihenfolge und Zyklus bei Bindung der Ressourcen,
  `PostgresSchemaTest` für physische Typen und mandantengebundene Schlüssel und `PostgresUnitOfWorkTest` für
  Transaktionsrahmen und dessen Fehlerklassifikation. `BindTest` prüft die gemeinsame Objektwertbindung.
  [slice-426](../done/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md) weist
  `RecordstoreUndMandantensatzIntegrationTest` für Compare-and-Set, Cursor, Mandant und Constraint-Fehler sowie
  `PostgresRecordValuesIntegrationTest` für SQL-Werte, Sperren fehlender Schlüssel, Sperrvorrang und erneutes Lesen
  der Indexseite aus. Dort bleiben die Belege für Auswirkungen in PostgreSQL.
- Testkit-Bindung nach
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 1 bis 4: `MemoryContracts` in `blf-testing` fährt den Vertrag gegen den gebundenen `MemoryRecordStore`.
  `PersistenzVertragsfaelleTest` gleicht die Probetabellen der Integration mit der Testkit-Deklaration ab und
  fährt denselben `RecordStoreContract` gegen PostgreSQL. Die Unit-Fälle dieses Slice prüfen den Adapter mit Fakes
  seiner internen JDBC-Nähte. Ein Fake des Ports selbst müsste den Vertragslauf des Testkits bestehen.
- Die auf diesem Schnitt übersetzten JDBC-Klassen bleiben vollständig im Nenner. Die JaCoCo-Auswertung
  (`post-klassen.roh`, Produktionsquellen aus `501f334e9`) zählt für `JdbcRecordSql` zwölf Zeilen und null Zweige,
  für `JdbcRecordRows` sechs Zweige und für `PostgresRecordSqlKt` acht Zweige. Die Ausführungsanweisungen und
  Savepoints von `JdbcRecordSql` bleiben zusammen mit der verzweigenden Bindung und den Rohwerten Teil der
  Modulmengen. Der Trigger in [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8 tritt beim ersten
  tatsächlichen Ausschluss ein. `PostgresRecordValuesIntegrationTest` beobachtet Sperren fehlender Schlüssel,
  Vorrang, erneutes Lesen und Freigabe. Die realen SQL-Bindungen und Constraint-Verletzungen tragen zusätzlich
  die Fälle in `RecordstoreUndMandantensatzIntegrationTest` und `PersistenzVertragsfaelleTest`.
- Mutationsproben in §3, je tragender Bedingung jeder Teil. Kandidaten sind der Wegfall der Advisory-Key-Sperre,
  falscher Sperrmodus oder falscher Schlüssel, ein entfallenes Mandantenprädikat, eine ignorierte
  Compare-and-Set-Bedingung sowie ein falsch zugeordneter Constraint. Die tatsächliche Sperrwirkung, Bindung und
  der Rollback in PostgreSQL haben die genannten Integrationsträger.

| Festlegung | Stand und Erwartung | Fall oder realer Träger |
|---|---|---|
| `SPEC-441` Nr. 2 g), `SPEC-446` Nr. 3 a), `SPEC-300` Nr. 5 | Gleicher Mandant und Installationsscope mit benanntem Mandanten binden die Kennung. Fremder oder fehlender Mandant, Mandant bei einer Installationstabelle und eine undeklarierte Installationstabelle scheitern vor der Naht. Deklarierte Installationstabelle akzeptiert beide Scopes ohne Mandant. | `PostgresRecordStoreTest`, Geltungsräume und Bindungen |
| `SPEC-446` Nr. 2 und Nr. 3 h) | Undeklarierte Mandantentabelle, Spalte bzw. Index, falsche Schlüssellänge und falsch typisierte Werte werden abgewiesen. | `PostgresRecordStoreTest` und `PostgresRecordQueryTest`, ungültige Aufrufe · `PersistenzVertragsfaelleTest`, deklarierte Ressourcen |
| `SPEC-446` Nr. 3 b), e) | Lesen gibt nur Fachspalten zurück. Schreiben bindet den vollständigen Schlüssel in Reihenfolge und allein die genannten Änderungen. CAS erwartet alle benannten Werte. SQL-`NULL` braucht `IS NULL`, ein entfernter Wert bindet SQL-`NULL`. Bei einem Treffer `true`, bei null Treffern `false`, für `update` und `delete`. | `PostgresRecordStoreTest`, Lesen, Anlegen und CAS · `RecordstoreUndMandantensatzIntegrationTest`, echter Datenstand und Wirkung |
| `SPEC-446` Nr. 3 g), `SPEC-441` Nr. 2 a), d) und Nr. 4 b) | Primärschlüssel und Eindeutigkeit haben getrennte Namen, FK/Check den Constraint, eine fehlende Pflichtspalte ihren Spaltennamen. Bei `insertIfAbsent` ergibt belegter Primärschlüssel `false`. Transaktionsrollback und Übersetzung von SQLSTATE `40001` zu `CONFLICT` liegen an der Transaktionsgrenze. Veraltete Objektversion gehört zum Objektport. | `PostgresRecordStoreTest`, Schreibmeldungen · `PostgresUnitOfWorkTest`, Rollback und Klassifizierung · `RecordstoreUndMandantensatzIntegrationTest`, echte Verletzung · `PersistenzVertragsfaelleTest`, wirklicher Transaktionszustand |
| `SPEC-446` Nr. 3 f) | Präfix mit Wert oder `NULL`, offene/geschlossene Unter- und Obergrenze, aufsteigende und absteigende Cursor mit Wert und `NULL`, Gleichstand über Primärschlüssel. Folgeseite nur bei weiterer Zeile. `count` ignoriert Cursor, Richtung, Limit und Sperrmodus. | `PostgresRecordQueryTest`, Suche, Cursor und zählen · `RecordstoreUndMandantensatzIntegrationTest`, echte Cursor und Reihenfolge |
| `SPEC-446` Nr. 3 c), h), j) | Zulässige native Spaltenformen bleiben typstabil, SQL-`NULL` bleibt von JSON `null` und BOOLEAN `false` getrennt. Unzulässiger Typ oder nicht darstellbare Dezimal-/JSON-Zahl scheitert. Wertegleichheit bei Dezimalmaßstab, JSON-Schlüsselfolge, UUID-Schreibweise und Zeiten innerhalb derselben Mikrosekunde. TEXT bleibt buchstabengenau. | `PostgresRecordValuesTest`, Wertformen · `PostgresRecordValuesIntegrationTest`, reale Spaltentypen und Vergleich |
| `SPEC-446` Nr. 3 d), `SPEC-441` Nr. 2 c) | `NONE` liest ohne Sperre. `SHARED`/`EXCLUSIVE` wählen die passende Advisory-Funktion auch bei fehlender Zeile. Gleiche fachliche Schlüssel treffen denselben Sperrwert, ein anderes Schlüsselfeld, Tabelle oder Mandant ändert ihn. | `PostgresRecordLocksTest`, Modus und Schlüssel · `PostgresRecordStoreTest`, Reihenfolge · `PostgresRecordValuesIntegrationTest`, Sperrwirkung, Vorrang, Wiedererwerb |
| `SPEC-446` Nr. 3 d), f), `SPEC-441` Nr. 2 c), d) | Ohne Sperrmodus bleiben keine Advisory-Schlüssel gehalten. Eine leere Seite enthält keine Sätze und hält keine neuen Advisory-Schlüssel. Die erneut gelesene Reihenfolge bestimmt das Ergebnis, auch bei gleicher Schlüsselmenge. Wechselt die Mitgliedschaft, liefert die Seite die neu gelesenen Werte und hält deren Schlüssel. Wiederholt instabile Mitgliedschaft ergibt `CONFLICT`. | `PostgresRecordLocksTest`, Ergebnis und gehaltene Schlüssel im Savepoint-Modell · `PostgresRecordValuesIntegrationTest`, reale Freigabe und geänderte Indexseite in PostgreSQL bei Limit 1 |

Die Mutation, die für `tenantId=null` allein den Tabellenpräfix als Ausschluss entfernt, ist im regulären
Tabellenmodell äquivalent: Die separate Prüfung der deklarierten Installationstabellen weist Mandantentabellen
weiterhin ab. Der Plan hält dafür eigene Gegenfälle für den Aufruf einer Installationstabelle mit Mandant und für
eine undeklarierte Installationstabelle. Ein `RecordStore`-Schreibauftrag betrifft höchstens eine Zeile des
Primärschlüssels. Im Ergebnisvergleich sind `== 1` und `> 0` unter dieser Zusage äquivalent. Die Gegensonde
vertauscht die Behandlung der zulässigen Trefferzahlen null und eins.

- **Planpräzisierung 2026-12-15:** `SPEC-446` Nr. 3 b), e) und das `RecordStore.update`-KDoc legen die
  benannten Änderungen und die Compare-and-Set-Bedingungen fest. Die Behandlung eines leeren `changes` ist eine
  bestehende Implementierungsvorbedingung in PostgreSQL und im eingebundenen Memory-Double. Der Grenzfall hat
  derzeit keine eigene Port-Zusage. Der neue Unit-Fall belegt stattdessen Schlüssellänge, Schlüsselschutz,
  unzulässige Schreibspalten und Werttypen. Der beobachtete ältere Leer-Fall trägt keinen Nachweis der DoD.
- `SPEC-441` Nr. 2 c), d) und `SPEC-446` Nr. 3 d), f) tragen das erneute Lesen nach Erwerb der Sperren und
  `CONFLICT` bei fortdauernder Instabilität. Die private Zahl `PAGE_ATTEMPTS` beschreibt die Umsetzung. Das
  Positivorakel liest die stabilisierte Seite nach dem Rücksprung. Das Konfliktorakel speist für jeden Versuch
  erneut abweichende Schlüssel ein und erwartet `CONFLICT` nach einem solchen Versuch. Die zwei Varianten zur
  exakten privaten Wiederholungszahl zählen nicht als normative Gegensonden.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `PostgresRecordValuesIntegrationTest` „alle acht Spaltenarten behalten Typ und Wert und JSON-null ist von SQL-NULL verschieden“ | `PostgresRecordValuesIntegrationTest` „Spaltentypen erhalten Werte und unterscheiden JSON-null und false von SQL-NULL“ | `PersistenzVertragsfaelleTest` „RecordStore erfüllt den Persistenzvertrag auf den Tabellen der Modulressource“ |

Der neue Methodenname bezeichnet denselben realen Rundlauf mit zusätzlichem BOOLEAN-`false` und SQL-`NULL`.
Das Lesen eines gespeicherten BOOLEAN-`true` prüft der gebundene RecordStore-Vertrag in
`RecordStoreProbes.lengths`. Der reale Integrationsvertragsbericht auf `1089f7b28` meldet
`PERS-CT-09` für `record-store` als PASS.

### Nacharbeit zur Komplexität von `RecordColumn.read`

Das Vollgate auf `6920179b5` endete mit Exit 2. `solid-check` meldete `MAX_CYCLOMATIC_COMPLEXITY` in
`PostgresRecordValues.kt` Zeile 27. Die private Nullwert-Abbildung bündelt die acht bisherigen `?.let`-Ausdrücke.
Die Auswahl der physischen Spaltenform, ihre Rohwertabfrage und die Transformation eines vorhandenen Werts bleiben
je Spaltentyp gleich. Der gemeinsame Zweig gibt einen fehlenden Rohwert als `null` zurück und transformiert einen
vorhandenen Rohwert. Beide Richtungen erhalten jeweils eine eigene Mutation.

Die vier Aliasvarianten von `varchar`, `bpchar`, `int2` und `int4` werden gegen den Fall zu den physischen
Spaltenformen wiederholt. Hinzu kommen die Zeitzonenvariante und die JSON-Feldordnung, deren Fälle die Zuordnung
beim Rücklesen prüfen. Mandantenbindung, SQL-Prädikate, Sperren, Eingabeprüfung und SQL-Parameter liegen außerhalb
von `RecordColumn.read`. Die zugehörigen Quell- und Orakelbelege gelten an ihren dokumentierten Git-Ständen weiter.
Der ursprüngliche SOLID-Bericht und die 90 Einzelproben der ersten vollständigen Fassung bleiben archiviert.

### Nacharbeit zur fachlichen Review-Grenze

Bezug ist der unabhängige Erstbericht `8bbb0711f68023989da18f2bc5f543cd68995987`, F-1 bis F-5.

Die Typzuordnung einschließlich Entscheidung über Präzision und Maßstab in `RecordColumn` folgt
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7. Der JDBC-Rand liefert rohe
Metadaten. Die Katalogauswertung liest Präzision und Maßstab allein für `numeric`, beim Rücklesen
der Sätze reichen Spaltenzahl und Name. Die vorhandene Behandlung von `bpchar`, `int2`, `int4`
sowie `numeric` ohne Präzisionsangabe bleibt Bestandskompatibilität. `SPEC-470` Nr. 4 trägt
`varchar`, `int8` und `numeric(p,s)` als deklarierte Formen. Die JDBC-Klassen bleiben nach Nr. 8 im Nenner.

| Review-Grenze | Orakel und geplante Einzelprobe |
|---|---|
| Transaktionsvertrag | Das Unit-Orakel des RecordStore beobachtet allein die weitergereichte Ausnahme. Rollback und `40001`-Übersetzung tragen die Transaktionsfälle der Satztabelle. Die frühere Gegenprobe am Store wird als Adapterbeobachtung archiviert. |
| Unvollständige Anlage | Das Orakel liest die Tabelle und die benannte Pflichtspalte nach `SPEC-446` Nr. 3 g). Die frühere Fragment-Sperrprobe scheidet aus der Vertragsmatrix aus. |
| Gehaltene Sperrseite | Die Fakes modellieren den nach Savepoint-Rollback gehaltenen Schlüsselsatz. Fortdauernde Instabilität, ausgelassener Rollback, falsche Menge gelieferter und gehaltener Schlüssel, fehlende Wiederlesung und falsches `NONE` bleiben fachliche Gegenproben. Zulässige erneute Reihenfolge derselben Schlüsselmenge wird auf beiden JDKs separat grün belegt. Eine nach zunächst leerem Stand neu sichtbare Zeile darf nur gesperrt zurückkommen. Die interne Savepoint-Freigabe bleibt technische Umsetzung. |
| Deklarierte Spaltenform | Der Präzisionsfall liest sein Format durch die Katalognaht. Getrennte Proben lassen numerische Präzision und Maßstab aus. Dazu kommen die Varianten der Dezimalgrenzen. `bpchar`, `int2`, `int4` und unbegrenztes `numeric` haben einen eigenen ungetaggten Bestandsfall. |
| JDBC-Nullbehandlung | Ein vorhandener Realfall schreibt BOOLEAN `false`, setzt dieselbe Spalte per CAS auf SQL-`NULL` und liest beide Stände. Das lokale DDL der Probetabelle erlaubt dafür SQL-`NULL`. Ein isolierter Wegfall der `wasNull`-Abfrage im BOOLEAN-Getter muss denselben PostgreSQL-Fall rot machen. Die Testtabellen der Generator- und Portverträge sind davon unberührt. |

Das JaCoCo-Werkzeug zählt auf `b7f328b55` für `JdbcRecordSql` zwölf Zeilen und null Zweige, für
`JdbcRecordRows` acht Zeilen und vier Zweige, für `JdbcRecordMetadata` sechs Zeilen und null Zweige und
für `PostgresRecordSqlKt` zehn Zeilen und acht Zweige. Die Klassenfamilie `RecordColumn` erreicht
38 von 39 Zweigen. Die Modulauswertung enthält diese Klassen. Damit bleibt die Folgepflicht aus Nr. 8 beim
ersten tatsächlichen Ausschluss. Beleg `mutationen/review/jdbc-klassen.roh`.

Die frühere Matrix und ihre XML-Belege bleiben als Material der vorherigen Fassung im Slice-Laufordner.
Geänderte Testorakel und relevante Produktstellen werden auf dem nachgearbeiteten Stand erneut beprobt.

### Normative Einzelproben und erlaubte Varianten

Jeder Einzelfall lief in einer eigenen Mutation mit vorher grünem JUnit-Orakel auf JDK 21 und 25. Die Tabelle
enthält 86 normative rote Unit-Einzelproben. Davon liefen 19 auf `ac6ced66f` neu. Der
Verweis `mutationen/review/neubelege.tsv` im Slice-Laufordner verbindet jede erneute Variante mit eigenem Patch,
Quellblob und frischen grünen sowie roten XML-Dateien. Die reale BOOLEAN-Gegenprobe steht unter den Sensorbelegen.

Die 67 weiter geltenden Fälle unterscheiden sich in keiner geprüften Quellbedingung und haben denselben
JUnit-Methodenkörper. Die SQL-/Parameterprüfung des Fakes ist gleich geblieben. Die Fixtures der fortgeltenden
Store- und Query-Fälle liefern dieselben Text- und Ganzzahlmetadaten, Zellen und Schlüssel wie vor der Nahtkorrektur.
Die Wiedergabe dieser Eingaben durch die rohe Metadatennaht enthält keine Dezimalspalte. Die Advisory-Identitätsfälle
beobachten denselben Parameterabgleich, die direkten Wert- und JSON-Fälle verwenden keine SQL-Fixture.
`mutationen/review/altbelege.tsv` nennt Quell- und Testpfad, Fallhash, Git-Bezug und älteres Einzelartefakt.
Die zugehörigen Quell-/Test-/Fixture-Diffs gegen die alte Probenbasis und den übernommenen Stand von `main`
liegen im Ordner `quell-und-fixture-diffs`. Gegen den später übernommenen Hauptzweigstand `4de439d32`
hält `normen-und-pfade-nach-main.tsv` die gleichen Festlegungen und die bytegleichen PostgreSQL-Quellen,
Tests, Fixtures und die Coverage-Konfiguration.

Der Vergleich der erneut gelesenen Schlüsselmengen bei gleicher Mitgliedschaft besteht den Fall zur geänderten
Reihenfolge auf beiden JDKs. Die beiden Savepoint-Freigaben, der Fragment-Sperrversuch bei fehlender Pflichtspalte
und die Weitergabe der ursprünglichen SQL-Ausnahme bleiben technische Beobachtungen in den früheren Proben.
Vier weitere rote Proben auf `ac6ced66f` prüfen bestehende PostgreSQL-Kompatibilität mit `bpchar`, `int2`,
`int4` und `numeric` ohne Präzisionsangabe. Diese physischen Formen tragen keine Zusage aus `SPEC-470` Nr. 4.
Die vollständige vorherige Tabelle mit 92 Einzelproben liegt als `mutationsmatrix-solid-belegt.md` vor.

| Festlegung | Stelle | Mutation | Roter Fall auf JDK 21 und 25 |
|---|---|---|---|
| `SPEC-441` Nr. 2 g) | `PostgresUnitOfWork.kt:167` | Vergleich mit dem Mandanten des Transaktionsgeltungsraums umkehren | `PostgresRecordStoreTest` · fremder Mandant wird vor der Transaktionsnaht abgewiesen |
| `SPEC-446` Nr. 3 a) | `PostgresStores.kt:534` | Mandantenparameter für Installationstabellen in der Geltungsraumprüfung zulassen | `PostgresRecordStoreTest` · falsche Kombinationen aus Mandant und Tabelle erreichen die Datenbank nicht |
| `SPEC-446` Nr. 2 und Nr. 3 a) | `PostgresStores.kt:535` | Vorhandensein der Installationstabelle in der Deklaration umgekehrt entscheiden | `PostgresRecordStoreTest` · falsche Kombinationen aus Mandant und Tabelle erreichen die Datenbank nicht |
| `SPEC-446` Nr. 2 und Nr. 3 h) | `PostgresStores.kt:536` | Vorhandensein der Mandantentabelle in der Deklaration umgekehrt entscheiden | `PostgresRecordStoreTest` · falsche Kombinationen aus Mandant und Tabelle erreichen die Datenbank nicht |
| `SPEC-300` Nr. 5 | `PostgresStores.kt:542` | Mandantenprädikat aus der SQL-Anweisung entfernen | `PostgresRecordStoreTest` · Compare-and-Set bindet alle Bedingungen am selben Update oder Delete und wertet Treffer aus |
| `SPEC-300` Nr. 5 | `PostgresStores.kt:546` | Mandantenwert aus der Liste der SQL-Parameter entfernen | `PostgresRecordStoreTest` · get bindet den Mandanten und sperrt vor dem Lesen auch einen fehlenden Schlüssel |
| `SPEC-446` Nr. 3 b) | `PostgresStores.kt:846` | `tenant_id` in den gelesenen fachlichen Datensatz übernehmen | `PostgresRecordStoreTest` · get bindet den Mandanten und sperrt vor dem Lesen auch einen fehlenden Schlüssel |
| `SPEC-446` Nr. 3 b) | `PostgresStores.kt:563` | Zu kurze Schlüssel akzeptieren | `PostgresRecordStoreTest` · ungültige Schlüssel Werte und Änderungen erreichen keine Satzabfrage oder Mutation |
| `SPEC-446` Nr. 3 h) | `PostgresStores.kt:565` | Typprüfung der Schlüsselwerte auslassen | `PostgresRecordStoreTest` · ungültige Schlüssel Werte und Änderungen erreichen keine Satzabfrage oder Mutation |
| `SPEC-446` Nr. 3 h) | `PostgresStores.kt:572` | Fehlende Tabellenspalte bei der Prüfung der Änderungen übergehen | `PostgresRecordStoreTest` · ungültige Schlüssel Werte und Änderungen erreichen keine Satzabfrage oder Mutation |
| `SPEC-446` Nr. 3 h) | `PostgresStores.kt:572` | Typprüfung eines Schreibwerts auslassen | `PostgresRecordStoreTest` · ungültige Schlüssel Werte und Änderungen erreichen keine Satzabfrage oder Mutation |
| `SPEC-446` Nr. 3 b) | `PostgresStores.kt:549` | `tenant_id` als fachliche Schreibspalte zulassen | `PostgresRecordStoreTest` · ungültige Schlüssel Werte und Änderungen erreichen keine Satzabfrage oder Mutation |
| `SPEC-446` Nr. 3 b) | `PostgresStores.kt:623` | Primärschlüsselspalten in `changes` zulassen | `PostgresRecordStoreTest` · ungültige Schlüssel Werte und Änderungen erreichen keine Satzabfrage oder Mutation |
| `SPEC-446` Nr. 3 d) | `PostgresStores.kt:603` | Beim Insert ausschließlich unvollständige Schlüssel sperren | `PostgresRecordStoreTest` · Anlegen bindet nur genannte Spalten und insertIfAbsent behandelt den Primärschlüssel als Konfliktziel |
| `SPEC-446` Nr. 3 g) | `PostgresStores.kt:586` | Die letzte Primärschlüsselspalte aus dem Konfliktziel von `insertIfAbsent` entfernen | `PostgresRecordStoreTest` · Anlegen bindet nur genannte Spalten und insertIfAbsent behandelt den Primärschlüssel als Konfliktziel |
| `SPEC-446` Nr. 3 g) | `PostgresStores.kt:590` | Einen Insert ohne geänderte Zeile als Treffermeldung ausgeben | `PostgresRecordStoreTest` · Anlegen bindet nur genannte Spalten und insertIfAbsent behandelt den Primärschlüssel als Konfliktziel |
| `SPEC-446` Nr. 3 e) | `PostgresStores.kt:631` | Ein Update ohne geänderte Zeile als Treffermeldung ausgeben | `PostgresRecordStoreTest` · Compare-and-Set bindet alle Bedingungen am selben Update oder Delete und wertet Treffer aus |
| `SPEC-446` Nr. 3 e) | `PostgresStores.kt:650` | Ein Delete ohne geänderte Zeile als Treffermeldung ausgeben | `PostgresRecordStoreTest` · Compare-and-Set bindet alle Bedingungen am selben Update oder Delete und wertet Treffer aus |
| `SPEC-446` Nr. 3 e) | `PostgresStores.kt:660` | Die letzte Schlüsselspalte aus dem Compare-and-Set-Prädikat entfernen | `PostgresRecordStoreTest` · Compare-and-Set bindet alle Bedingungen am selben Update oder Delete und wertet Treffer aus |
| `SPEC-446` Nr. 3 e) | `PostgresStores.kt:660` | Die letzte `expected`-Bedingung aus dem Prädikat entfernen | `PostgresRecordStoreTest` · Compare-and-Set bindet alle Bedingungen am selben Update oder Delete und wertet Treffer aus |
| `SPEC-446` Nr. 3 e) | `PostgresStores.kt:661` | Eine fehlende erwartete Spalte mit `IS NOT NULL` prüfen | `PostgresRecordStoreTest` · Compare-and-Set bindet alle Bedingungen am selben Update oder Delete und wertet Treffer aus |
| `SPEC-446` Nr. 3 e) | `PostgresStores.kt:655` | Fehlende `expected`-Werte zusätzlich als SQL-Parameter binden | `PostgresRecordStoreTest` · Compare-and-Set bindet alle Bedingungen am selben Update oder Delete und wertet Treffer aus |
| `SPEC-446` Nr. 3 b) | `PostgresStores.kt:625` | Die letzte benannte Änderung aus `SET` entfernen | `PostgresRecordStoreTest` · Compare-and-Set bindet alle Bedingungen am selben Update oder Delete und wertet Treffer aus |
| `SPEC-446` Nr. 3 d) | `PostgresStores.kt:624` | Die Schlüsselsperre beim Update auslassen | `PostgresRecordStoreTest` · Compare-and-Set bindet alle Bedingungen am selben Update oder Delete und wertet Treffer aus |
| `SPEC-446` Nr. 3 d) | `PostgresStores.kt:646` | Die Schlüsselsperre beim Delete auslassen | `PostgresRecordStoreTest` · Compare-and-Set bindet alle Bedingungen am selben Update oder Delete und wertet Treffer aus |
| `SPEC-446` Nr. 3 g) | `PostgresStores.kt:823` | Im Portfehler eine andere Tabelle melden | `PostgresRecordStoreTest` · Schreibverletzungen haben Tabelle und den für die Art geltenden Servernamen |
| `SPEC-446` Nr. 3 g) | `PostgresStores.kt:816` | Primärschlüssel und individuelle Eindeutigkeit im Portfehler vertauschen | `PostgresRecordStoreTest` · Schreibverletzungen haben Tabelle und den für die Art geltenden Servernamen |
| `SPEC-446` Nr. 3 g) | `PostgresStores.kt:818` | Den SQLSTATE einer abgewiesenen Fremdschlüssellöschung ohne Portübersetzung weitergeben | `PostgresRecordStoreTest` · Schreibverletzungen haben Tabelle und den für die Art geltenden Servernamen |
| `SPEC-446` Nr. 3 g) | `PostgresStores.kt:818` | Den SQLSTATE der Fremdschlüsselverletzung ohne Portübersetzung weitergeben | `PostgresRecordStoreTest` · Schreibverletzungen haben Tabelle und den für die Art geltenden Servernamen |
| `SPEC-446` Nr. 3 g) | `PostgresStores.kt:818` | Den SQLSTATE der Check-Verletzung ohne Portübersetzung weitergeben | `PostgresRecordStoreTest` · Schreibverletzungen haben Tabelle und den für die Art geltenden Servernamen |
| `SPEC-446` Nr. 3 g) | `PostgresStores.kt:820` | Bei fehlendem Pflichtwert das Constraint-Feld statt des Spaltenfelds lesen | `PostgresRecordStoreTest` · Schreibverletzungen haben Tabelle und den für die Art geltenden Servernamen |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:746` | Für einen fehlenden Präfixwert `IS NOT NULL` einsetzen | `PostgresRecordQueryTest` · Cursor und Filter behandeln NULL in umgekehrter Reihenfolge und füllen keinen Cursor bei Teilseiten |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:753` | An der geschlossenen Untergrenze den Grenzwert ausschließen | `PostgresRecordQueryTest` · eine volle Seite liefert bei weiterer Zeile den Cursor aus Index und Primärschlüssel |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:753` | An der offenen Untergrenze den Grenzwert einschließen | `PostgresRecordQueryTest` · Zählen bindet nur Mandant Präfix und Grenzen |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:757` | An der geschlossenen Obergrenze den Grenzwert ausschließen | `PostgresRecordQueryTest` · Zählen bindet nur Mandant Präfix und Grenzen |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:757` | An der offenen Obergrenze den Grenzwert einschließen | `PostgresRecordQueryTest` · eine volle Seite liefert bei weiterer Zeile den Cursor aus Index und Primärschlüssel |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:668` | Primärschlüssel als Ordnung für gleiche Indexwerte auslassen | `PostgresRecordQueryTest` · eine volle Seite liefert bei weiterer Zeile den Cursor aus Index und Primärschlüssel |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:668` | Bereits in der Ordnung auftretende Primärschlüsselspalten erneut übernehmen | `PostgresRecordQueryTest` · gesperrte Primärschlüsselseite liest nach der Sperre und nutzt jede Ordnungsspalte einmal |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:674` | Absteigend fehlende Werte ans Ende stellen | `PostgresRecordQueryTest` · Cursor und Filter behandeln NULL in umgekehrter Reihenfolge und füllen keinen Cursor bei Teilseiten |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:786` | In aufsteigender Ordnung den Cursorwert erneut einschließen | `PostgresRecordQueryTest` · eine volle Seite liefert bei weiterer Zeile den Cursor aus Index und Primärschlüssel |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:786` | In absteigender Ordnung den Cursorwert erneut einschließen | `PostgresRecordQueryTest` · Cursor und Filter behandeln NULL in umgekehrter Reihenfolge und füllen keinen Cursor bei Teilseiten |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:786` | Die nach einem vorhandenen aufsteigenden Cursorwert folgenden NULL-Werte ausschließen | `PostgresRecordQueryTest` · eine volle Seite liefert bei weiterer Zeile den Cursor aus Index und Primärschlüssel |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:777` | Bei einem fehlenden aufsteigenden Cursorwert die Alternative für seine Spalte beibehalten | `PostgresRecordQueryTest` · aufsteigend entfernt ein fehlender Indexwert die erste Cursoralternative |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:783` | Nach einem fehlenden absteigenden Cursorwert weitere fehlende Werte behandeln wie vorhandene | `PostgresRecordQueryTest` · Cursor und Filter behandeln NULL in umgekehrter Reihenfolge und füllen keinen Cursor bei Teilseiten |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:780` | Eine frühere im Cursor fehlende Ordnungsspalte als vorhanden prüfen | `PostgresRecordQueryTest` · Cursor und Filter behandeln NULL in umgekehrter Reihenfolge und füllen keinen Cursor bei Teilseiten |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:780` | Eine frühere Ordnungsspalte auf Abweichung vom Cursor statt Gleichheit prüfen | `PostgresRecordQueryTest` · eine volle Seite liefert bei weiterer Zeile den Cursor aus Index und Primärschlüssel |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:686` | Die Cursorerzeugung um eine Zeile vor das vereinbarte Seitenlimit verschieben | `PostgresRecordQueryTest` · Cursor und Filter behandeln NULL in umgekehrter Reihenfolge und füllen keinen Cursor bei Teilseiten |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:705` | Das Ergebnis der Folgesatzprüfung umkehren | `PostgresRecordQueryTest` · eine volle Seite liefert bei weiterer Zeile den Cursor aus Index und Primärschlüssel |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:768` | Zu kurze Cursor akzeptieren | `PostgresRecordQueryTest` · ungültige Abfragen scheitern vor der Satzabfrage |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:770` | Den Werttyp jeder Cursorposition ungeprüft lassen | `PostgresRecordQueryTest` · ungültige Abfragen scheitern vor der Satzabfrage |
| `SPEC-446` Nr. 3 f) und h) | `PostgresStores.kt:733` | Ein zusätzliches Präfix- oder Grenzglied hinter der letzten Indexspalte zulassen | `PostgresRecordQueryTest` · ungültige Abfragen scheitern vor der Satzabfrage |
| `SPEC-446` Nr. 3 d) | `PostgresRecordLocks.kt:18` | `NONE` sperren lassen und die ausschließliche Sperre auslassen | `PostgresRecordLocksTest` · NONE sperrt nicht und beide Sperrmodi verwenden denselben Schlüssel |
| `SPEC-446` Nr. 3 d) | `PostgresRecordLocks.kt:23` | Advisory-Funktionen für geteilte und ausschließliche Sperre vertauschen | `PostgresRecordLocksTest` · NONE sperrt nicht und beide Sperrmodi verwenden denselben Schlüssel |
| `SPEC-446` Nr. 3 d) | `PostgresRecordLocks.kt:20` | Für die Advisory-Identität eine feste Tabelle einsetzen | `PostgresRecordLocksTest` · Sperrschlüssel unterscheidet den vollständigen fachlichen Schlüssel in seiner Reihenfolge |
| `SPEC-446` Nr. 3 d) | `PostgresRecordLocks.kt:20` | Für die Advisory-Identität einen festen Mandanten einsetzen | `PostgresRecordLocksTest` · Sperrschlüssel unterscheidet den vollständigen fachlichen Schlüssel in seiner Reihenfolge |
| `SPEC-446` Nr. 3 d) | `PostgresRecordLocks.kt:20` | Das letzte Glied aus der Advisory-Identität entfernen | `PostgresRecordLocksTest` · Sperrschlüssel unterscheidet den vollständigen fachlichen Schlüssel in seiner Reihenfolge |
| `SPEC-446` Nr. 3 d) | `PostgresRecordLocks.kt:20` | Schlüsselglieder vor Bildung der Advisory-Identität nach ihren Werten sortieren | `PostgresRecordLocksTest` · Sperrschlüssel unterscheidet den vollständigen fachlichen Schlüssel in seiner Reihenfolge |
| `SPEC-446` Nr. 3 d) und `SPEC-441` Nr. 2 c) | `PostgresRecordLocks.kt:29` | Eine geteilte Seite ohne Sperrprüfung zurückgeben | `PostgresRecordLocksTest` · geänderte Reihenfolge derselben Schlüssel liefert die neu gelesene Seite |
| `SPEC-446` Nr. 3 d) | `PostgresRecordLocks.kt:32` | Eine nach leerem Stand neu sichtbare Seite ohne Sperrerwerb zurückgeben | `PostgresRecordLocksTest` · ein nach leerer Seite sichtbarer Satz wird nur gesperrt geliefert |
| `SPEC-446` Nr. 3 d) und `SPEC-441` Nr. 2 c) | `PostgresRecordLocks.kt:40` | Bei einer geänderten Schlüsselseite das Zurücksetzen auslassen | `PostgresRecordLocksTest` · bei geänderter Mitgliedschaft bleiben die Schlüssel der neu gelesenen Seite gehalten |
| `SPEC-441` Nr. 2 c) und d) | `PostgresRecordLocks.kt:43` | Andauernde Seiteninstabilität als `UNAVAILABLE` melden | `PostgresRecordLocksTest` · nach wiederholtem Schlüsselwechsel scheitert die gesperrte Seitenabfrage als Konflikt |
| `SPEC-446` Nr. 3 c) und d) | `PostgresRecordValues.kt:121` | Dezimalschlüssel mit ihrer ursprünglichen Skala in die Advisory-Identität übernehmen | `PostgresRecordLocksTest` · Gleichwertige Dezimal Zeit und UUID Schreibweisen ergeben denselben Schlüssel |
| `SPEC-470` Nr. 4 und `SPEC-446` Nr. 3 c) | `PostgresRecordValues.kt:70` | `varchar` bei der Zuordnung der physischen Textform auslassen | `PostgresRecordValuesTest` · jede Spaltenform behält im Lesen ihren Wert und unterscheidet SQL-NULL |
| `SPEC-470` Nr. 4 und `SPEC-446` Nr. 3 h) | `PostgresRecordValues.kt:20` | Fremde Werttypen bei einer Dezimalspalte zulassen | `PostgresRecordValuesTest` · Dezimalwerte mit exakter Darstellung bleiben zulässig und Rundung oder Überlauf scheitern |
| `SPEC-470` Nr. 4 und `SPEC-446` Nr. 3 h) | `PostgresRecordValues.kt:23` | Einen darstellbaren Dezimalwert mit voller Präzision abweisen | `PostgresRecordValuesTest` · Dezimalwerte mit exakter Darstellung bleiben zulässig und Rundung oder Überlauf scheitern |
| `SPEC-470` Nr. 4 und `SPEC-446` Nr. 3 h) | `PostgresRecordValues.kt:23` | Bei der typisierten Dezimalspalte eine zusätzliche Stelle zulassen | `PostgresRecordValuesTest` · Dezimalwerte mit exakter Darstellung bleiben zulässig und Rundung oder Überlauf scheitern |
| `SPEC-470` Nr. 4 und `SPEC-446` Nr. 3 h) | `PostgresRecordValues.kt:22` | Dezimalwerte mit zusätzlicher Nachkommastelle runden | `PostgresRecordValuesTest` · Dezimalwerte mit exakter Darstellung bleiben zulässig und Rundung oder Überlauf scheitern |
| `SPEC-446` Nr. 3 c) | `PostgresRecordValues.kt:92` | Zeitpunkte auf Millisekunden kürzen | `PostgresRecordValuesTest` · Bindewerte halten native Typen und kürzen DATETIME ohne Rundung |
| `SPEC-446` Nr. 3 c) und h) | `PostgresRecordValues.kt:103` | Die eingelesene Feldreihenfolge eines JSON-Objekts beibehalten | `PostgresRecordValuesTest` · JSON Objektordnung und Dezimalschreibweise ändern den Vergleichswert nicht |
| `SPEC-446` Nr. 3 c) und h) | `PostgresRecordValues.kt:111` | Exakte Dezimalzahlen im kanonischen JSON gegebenenfalls in Exponentialschreibweise ausgeben | `PostgresRecordValuesTest` · JSON Eingaben mit doppeltem Feld oder einer nicht darstellbaren Zahl werden nicht gebunden |
| `SPEC-446` Nr. 3 c) und h) | `PostgresRecordValues.kt:109` | Die äußerste darstellbare Vorkommastelle in JSON-Zahlen abweisen | `PostgresRecordValuesTest` · JSON Eingaben mit doppeltem Feld oder einer nicht darstellbaren Zahl werden nicht gebunden |
| `SPEC-446` Nr. 3 c) und h) | `PostgresRecordValues.kt:109` | Eine zusätzliche Vorkommastelle in JSON-Zahlen zulassen | `PostgresRecordValuesTest` · JSON Eingaben mit doppeltem Feld oder einer nicht darstellbaren Zahl werden nicht gebunden |
| `SPEC-446` Nr. 3 c) und h) | `PostgresRecordValues.kt:110` | Die äußerste darstellbare Nachkommastelle in JSON-Zahlen abweisen | `PostgresRecordValuesTest` · JSON Eingaben mit doppeltem Feld oder einer nicht darstellbaren Zahl werden nicht gebunden |
| `SPEC-446` Nr. 3 c) und h) | `PostgresRecordValues.kt:110` | Eine zusätzliche Nachkommastelle in JSON-Zahlen zulassen | `PostgresRecordValuesTest` · JSON Eingaben mit doppeltem Feld oder einer nicht darstellbaren Zahl werden nicht gebunden |
| `SPEC-446` Nr. 3 d) | `PostgresStores.kt:679` | Den Sperrmodus der Seitensuche auf `NONE` setzen | `PostgresRecordQueryTest` · gesperrte Primärschlüsselseite liest nach der Sperre und nutzt jede Ordnungsspalte einmal |
| `SPEC-446` Nr. 3 d) | `PostgresStores.kt:525` | Den Sperrmodus der Einzelabfrage auf `NONE` setzen | `PostgresRecordStoreTest` · get bindet den Mandanten und sperrt vor dem Lesen auch einen fehlenden Schlüssel |
| `SPEC-446` Nr. 3 f) | `PostgresStores.kt:748` | Für einen vorhandenen Präfixwert auf Ungleichheit prüfen | `PostgresRecordQueryTest` · eine volle Seite liefert bei weiterer Zeile den Cursor aus Index und Primärschlüssel |
| `SPEC-446` Nr. 3 h) | `PostgresStores.kt:736` | Die Werttypprüfung der Grenzen auslassen | `PostgresRecordQueryTest` · ungültige Abfragen scheitern vor der Satzabfrage |
| `SPEC-470` Nr. 4 und `SPEC-446` Nr. 3 h) | `PostgresRecordValues.kt:23` | Dezimalwerte trotz nicht exakt darstellbarer Skala annehmen | `PostgresRecordValuesTest` · Dezimalwerte mit exakter Darstellung bleiben zulässig und Rundung oder Überlauf scheitern |
| `SPEC-446` Nr. 3 c) | `PostgresRecordValues.kt:34` | Die Zeitzone des gelesenen Zeitpunkts verwerfen und die Ortszeit als UTC deuten | `PostgresRecordValuesTest` · jede Spaltenform behält im Lesen ihren Wert und unterscheidet SQL-NULL |
| `SPEC-446` Nr. 3 j) | `PostgresRecordValues.kt:118` | Textschlüssel für die Advisory-Identität in Kleinschreibung umformen | `PostgresRecordLocksTest` · Sperrschlüssel unterscheidet den vollständigen fachlichen Schlüssel in seiner Reihenfolge |
| `SPEC-446` Nr. 3 c) | `PostgresRecordValues.kt:42` | Einen fehlenden Rohwert als vorhandenen Text zurückgeben | `PostgresRecordValuesTest` · jede Spaltenform behält im Lesen ihren Wert und unterscheidet SQL-NULL |
| `SPEC-446` Nr. 3 c) | `PostgresRecordValues.kt:42` | Einen vorhandenen Rohwert bei der Zuordnung auslassen | `PostgresRecordValuesTest` · jede Spaltenform behält im Lesen ihren Wert und unterscheidet SQL-NULL |
| `SPEC-470` Nr. 4 und `SPEC-446` Nr. 3 h) | `PostgresRecordValues.kt:60` | Maßstab der begrenzten numerischen Spalte beim Lesen weglassen | `PostgresRecordValuesTest` · Dezimalwerte mit exakter Darstellung bleiben zulässig und Rundung oder Überlauf scheitern |
| `SPEC-470` Nr. 4 und `SPEC-446` Nr. 3 h) | `PostgresRecordValues.kt:60` | Präzision der begrenzten numerischen Spalte beim Lesen weglassen | `PostgresRecordValuesTest` · Dezimalwerte mit exakter Darstellung bleiben zulässig und Rundung oder Überlauf scheitern |
| `SPEC-446` Nr. 3 d) und `SPEC-441` Nr. 2 c) | `PostgresRecordLocks.kt:36` | Gehaltene und gelesene Schlüssel nur nach Anzahl vergleichen | `PostgresRecordLocksTest` · bei geänderter Mitgliedschaft bleiben die Schlüssel der neu gelesenen Seite gehalten |

### Sensorbelege vor der SOLID-Nacharbeit

`make -k -j2 contract-test coverage-check spec-abdeckung stempel-check` auf `e1dacb8f0` endete mit Exit 0.
`contract-test` meldete 558 bestandene Fälle. `coverage-check` maß im PostgreSQL-Modul 33,0 % Zeilen (1065/3223)
und 34,6 % Zweige (673/1944) bei Untergrenze 30 ohne Ratchethinweis. `spec-abdeckung` erzeugte nach dem letzten
Merge von `main` die Matrix mit 2027 Fällen mit Kennung und ohne Formbefund. `stempel-check` bestätigte alle
Integrations- und Generatorstempel. Die Logs und maschinenlesbaren Berichte liegen im dauerhaften Slice-Laufordner.

Die vorher erforderliche Docker-Integration auf `86ffd47b` endete mit Exit 0. Die PostgreSQL-Einheit lief mit
Eingang `07dfaf6804232bff64ecd05e81dfdbec304b06d3b0024fbcc641b58fc5eabd34` und bestand 139 JUnit-Fälle.
Der Integrationsvertragsbericht bestätigte 109 Einträge. Dieser Eingang passt auch auf der gemeinsamen Basis mit
Slice 439 unverändert zum PASS-Stempel. Die Prüfflächen aus `SPEC-542` Anm. 10 Nr. 7 sind in diesem Slice-Diff
unberührt. Die Closure übernimmt damit gültige Integrations- und Generatorstempel.


### Sensorbelege auf der SOLID-korrigierten Basis

Auf `1998bcae7` meldete `make solid-check` keinen Fehlschlag. Die Vertrags- und Abdeckungsmessung lief ebenfalls
mit Exit 0. Die erneute Docker-Integration auf `fc62482f5` bestand alle fünf Einheiten einschließlich der
Archiv-DDL-Stichprobe. PostgreSQL lief tatsächlich neu auf Eingang
`83192235c345ca3664f937f8dc3b2c209abdd7b18ac1fb09b74b423b31656787` mit 139 bestandenen JUnit-Fällen.
Der Integrationsvertragsbericht bestätigte 109 Einträge.

Der gemeinsame Lauf von `make contract-test`, `make coverage-check`, `make spec-abdeckung` und `make stempel-check`
endete auf `fc62482f5` mit dem neu geschriebenen Integrationsstempel im Arbeitsbaum mit Exit 0. Die 558
Vertragsfälle bestanden. PostgreSQL erreicht 33,0 % Zeilen (1067/3225), 34,0 % Zweige (657/1928) und hält die
Untergrenze 30 ohne Ratchethinweis. Die Matrix enthält 2027 Fälle mit Kennung und keine Formbefunde. Die
Integrations- und Generatorstempel sind gültig. Am Auslöserstatus nach `SPEC-542` Anm. 10 Nr. 7 ändert die
Korrektur im PostgreSQL-Adapter nichts.


### Realer PostgreSQL-Nachweis der Review-Korrektur

Auf `b7f328b55` endeten SOLID-, Abdeckungs- und Vertragssensor mit Exit 0. Die vier JDK-Units für
PostgreSQL und Referenzanwendung liefen und bestanden. Das PostgreSQL-Modul erreichte 33,2 % Zeilen (1072/3228)
und 34,2 % Zweige (662/1932) bei Untergrenze 30. Der Vertragsbericht umfasst 558 bestandene Fälle.

Der PostgreSQL-Eingang änderte sich auf
`cfd8ed93175d3fadad1f7cf38763abd09a24285231192f1e996e36caa48626bb`. Auf `1089f7b28` endete
`make integration-test` mit Exit 0 und fünf bestandenen Einheiten. Die PostgreSQL-Einheit lief mit 139
bestandenen JUnit-Fällen und 109 Integrationsvertragsfällen. Der Generatorstempel der Persistenz blieb gültig.
Der echte Integrationsstempel ist auf `ac6ced66f` verankert.

Die getrennte Gegenprobe auf `ac6ced66f` entfernte die Abfrage `wasNull()` allein aus dem BOOLEAN-Getter.
Nach grünem `make contract-test` mit 558 Fällen erzwang der neue Eingang
`201053e3f973edc3c4c4bce11da9ff2b2cf0a7e761dfdf589973208269c525b7` einen eigenen PostgreSQL-Lauf.
`make integration-test-blf-persistence-postgresql` endete mit Exit 2. Der einzige der 139 fehlschlagenden
JUnit-Fälle erwartete `active=null` nach CAS und las `active=Bool(value=false)`. Auf der unmutierten Basis
bestand genau dieser Fall. `mutationen/review/` enthält den einzelnen Patch, Basis und Blob, beide XML-Berichte
sowie die vollständigen Läufe. Der Probenbaum war nach Rücknahme von Quellmutation und Stempeln sauber.

Die Läufe haben `918b1928` als Vorgänger auf `main`. Die nachträgliche Zuordnung der Sensorbindung zum
Testcommit änderte zwischen `ac6ced66f` und dem entsprechenden `f9fb52f0b` nur `harness/README.md` und
`harness/sensors/test.md`. Quell-, Test-, Fixture- und Stempelpfade sind bytegleich. Das Git-Bundle
`probenbasis-vor-sensor-zuordnung.bundle` und `neuzuordnung-diff.tsv` im Review-Probenordner halten
die exakten Laufstände und die reine Dokumentationsänderung fest.

### Sensorbelege der gemeinsamen Review-Basis

`make -j2 contract-test coverage-check spec-abdeckung stempel-check umzugsbilanz` endete auf
`629a91a27` mit Exit 0. Die Basis der Umzugsbilanz ist `4de439d32`. Der Bericht enthält das eine
bilanzpflichtige Methodenpaar mit Ziel und Rest sowie keine Befunde oder Hinweise. Der Vertragsbericht
enthält 558 bestandene Fälle.

Die nach dem Merge erzeugte Matrix enthält 2094 Fälle mit Kennung und keine Formbefunde. Beide
Referenzanwendungs-Unit-Stempel stammen aus dem neuen Lauf. Die Modulauswertung bestätigt 33,2 % Zeilen (1072/3228)
und 34,2 % Zweige (662/1932) bei Untergrenze 30. `make stempel-check` bestätigt alle Stempel einschließlich der
Integrations- und Generator-Einheiten. Der PostgreSQL-Integrationsstempel trägt den beobachteten Eingang
`cfd8ed93175d3fadad1f7cf38763abd09a24285231192f1e996e36caa48626bb`.

Der Pfaddiff gegen `4de439d32` enthält keinen Auslöser aus `SPEC-542` Anm. 10 Nr. 7. Die Artefakte
`review-end-sensoren.log`, `review-end-fallliste.tsv`, `review-end-umzugsbilanz.json` und
`review-end-e2e-ausloeser.tsv` liegen im dauerhaften Slice-Laufordner.

Auf `8352de7ef` meldete das Vollgate zwei Dokuform-Befunde im Unit-Sensorindex und in der
Integrationssensor-Beschreibung. Der kürzere Tabellenvertrag und der Zeilenumbruch beheben die beiden
Formverstöße. Der erste Lauf steht in `review-final-vollgate-erstlauf.log`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`, und seine Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ist `Accepted`;
[slice-337](../done/slice-337-prozesskern-belegen.md) liegt in `done/`;
der Modul-WIP-Platz nach [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei;
keiner aus `wave-004-kern`, der dieselbe Komponente ändert (slice-317), liegt in `in-progress/`. slice-342 ist keine
Bedingung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Liefer-Punkt braucht eine Änderung des
  Portverhaltens oder einen Umbau außerhalb der Nähte in §3. Der Planner prüft den Schnitt mit dem gefundenen Umbau.
- `in-progress` → `open` (blockiert): Ein Slice aus `wave-004-kern`, der dieselbe Komponente ändert, geht nach
  `in-progress/`; dieser Slice wartet auf dessen Closure, weil seine Fälle sonst einen Stand prüfen, der gerade
  wechselt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die Untergrenze ist nach der Sperrklinke angehoben, und die
Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Persistenzfolge trägt das Ziel von 80 % Modulzeilen. **Ausgang: weiter offen.** Die Messung in §7
  belegt den Stand nach diesem Datensatz-Schnitt. Slice 350 §5 trägt das Modulziel.
- Eine fachliche Abweichung im Abnahmebestand braucht einen eigenen Träger. **Ausgang: entfallen.** Die
  unveränderte Prüfbasis trägt die gültigen Fälle. §3 belegt die erwarteten Fehler der Einzelmutationen.
- Ein Fake braucht einen beobachteten Vertragsausgang. **Ausgang: eingetreten.** F-2 und F-3 des Reviews
  nennen zu breite Zuordnungen und interne Aufrufbedingungen. §3 belegt die Korrekturen an den
  Sperrseitenfällen und grenzt die getestete Weitergabe einer Ausnahme auf ihr tatsächliches Orakel ein.
## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

### Gelieferte Nachweise

- **Datensätze und Spalten:** Die Fall- und Satztabelle in §3 bindet Lesefilter, Schreibbedingungen,
  Geltungsraum, Wertformen, Sperrmodi und Schlüssel an die beobachteten Adapterausgänge. Die JDBC-Naht liefert
  rohe Katalogmetadaten und Werte. Der Katalogpfad darüber entscheidet, wann Präzision und Maßstab benötigt werden.
  Der separat gelieferte Sperrseitenfall beobachtet die sichtbare Seite und die im Modell gehaltenen Schlüssel.
- **Lieferumfang:** `git diff --stat 615c79822..2cb6c8937` zeigt 25 Dateien im Implementer-Diff. Die Testquellen
  und Nähte liegen in `blf-persistence-postgresql`. Die PostgreSQL-Integrationsfixture belegt den BOOLEAN-Rundlauf
  anhand ihrer lokalen Probetabelle. Die Sensorbeschreibungen halten die Unit- und Integrationsbindung fest.
- **Abdeckung:** Die Startmessung auf `125f7b732` weist für `blf-persistence-postgresql` 23,6 % Zeilen
  (762/3217) und 22,4 % Zweige aus. Der letzte Closure-Lauf auf `c9e372c92` weist 33,2 % Zeilen (1072/3228)
  und 34,2 % Zweige (662/1932) aus.
  Die Sperrklinke hebt `SPEC-539` und die Gate-Konfiguration von 20 auf 30. Alle Klassen bleiben im Nenner.
  Die gemeinsame Folgepflicht für die erste tatsächliche JDBC-Klassenausnahme folgt
  [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten).
- **Mutationsbelege:** §3 bindet 67 unveränderte normative Altbelege und die neuen Einzelproben an ihre tatsächlichen
  JUnit-Fälle. 19 normative und vier technische Varianten waren auf JDK 21 und 25 rot. Der Vergleich derselben
  Schlüsselmenge bei geänderter Reihenfolge war auf beiden JDKs grün. Die eigenständige PostgreSQL-Gegenprobe
  zum BOOLEAN-Lesen macht bei ausgelassenem `wasNull()` genau einen von 139 Fällen rot. Er erwartet SQL-NULL
  und beobachtet `Bool(false)`.
- **Vertrag, Matrix und Umzugsbilanz:** Vertrags- und Integrationsbelege sind in §3 verankert. Die Abschlussbilanz
  ordnet den erweiterten BOOLEAN-Rundlauf zu. `PERS-CT-09` trägt die Beobachtung des vorhandenen Werts `true`.
  558 Vertragsfälle bestehen. Die abgeglichene Matrix enthält 2.094 Fälle mit Kennung, 511 Festlegungen ohne
  Nachweis und keinen Formbefund. Die Umzugsbilanz meldet auf der Basis `615c79822` genau ein Paar ohne Befund.
  Die unabhängige Stempelprüfung bestätigt alle drei Integrations- und beide Generator-Einheiten.
- **Rollenbelege:** [Review](../../../reviews/2026-12-15-slice-347-review.md) in `8bbb0711f`,
  [Nachreview](../../../reviews/2026-12-15-slice-347-nachreview.md) in `cb98c82dc` und
  [Verifikation](../../../reviews/2026-12-15-slice-347-verifikation.md) in `81831fa9b`. F-1 bis F-5 sind geschlossen.
  Die DoD benennt die lokale PostgreSQL-Fixture und ihre Sensorbindung sowie die beiden technischen Bestandsproben
  ohne fachliche Kennung. Damit sind V-1 und V-2 des Verifikationsberichts erfasst.
- **Gates:** Das Vollgate des Implementers auf `2cb6c8937` endete nach 317 s mit Exit 0. Das Vollgate auf
  `c9e372c92`: Exit 0 nach 330 s. Beide festen Unit-Stichproben PASS.
  Der Pfadabgleich nach `SPEC-542` Anm. 10 Nr. 7 ergibt keinen E2E-Auslöser.
  Die Wellen-Closure trägt ihre E2E-Pflichtläufe.

### Steering Loop und verbleibende Träger

- **Steering-Loop-Eintrag:** Die fachliche Probe beobachtet bei einer gesperrten Seite die sichtbaren Sätze und
  die gehaltenen Schlüssel. Die Sicherung einer Wertabbildung zwischen JDBC und Modell hält eine echte Probe auf
  beiden Seiten des Rohwertübergangs. Der PostgreSQL-Fall unterscheidet den vorhandenen Wert `false` von SQL-NULL.
- **Beobachtungs-Register:**
  [`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-347.md)
  und
  [`BEO-ALL/tragende-stelle-ohne-fall`](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-347.md).
- **Weiterer Träger:** [slice-348](../in-progress/slice-348-registrierte-objekte-der-postgresql-persistenz-abdecken.md)
  belegt die registrierten Objekte.
  [slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md)
  hält das Ziel von 80 % Modulzeilen für den Abschluss der Persistenzfolge.
- **Drei Paarungen:** Die Wellen-Closure prüft Anker, Folge-Slices und Register.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen und die
Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-10 durchgegangen. Treffer:
`BEO-ALL/fitness-mutation-wirkungslos` (offen, 1×) — die Mutationsproben laufen in einem eigenen Arbeitsbaum und müssen
rot werden, je Teil einer Bedingung; `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×) — höchstens drei
Liefer-Punkte; `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) — die Bezugsgröße entscheidet die
Folge-ADR aus slice-328 vor den Fällen; `BEO-ALL/verhalten-erst-im-ganzen-weg` (offen, 1×) — das Verhalten der Datenbank
zeigt erst der Durchstich; der Unit-Test belegt den Adapter; verkörpert und weiter zu beachten:
`BEO-ALL/tragende-stelle-ohne-fall`, `BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`,
`BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`.

Alle berührten Sub-Areas GF.

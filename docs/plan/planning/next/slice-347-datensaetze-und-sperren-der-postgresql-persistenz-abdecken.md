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
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** `SPEC-446` Nr. 3 (Datensätze und RecordStore) · `SPEC-441` Nr. 2 g) (Geltungsraum) ·
`SPEC-300` Nr. 5 und `SPEC-256` Nr. 11 (Mandantenisolation) · `SPEC-539` (Untergrenzen) ·
`SPEC-537` (falls eine JDBC-Klasse ausgenommen wird) · `SPEC-542` Anm. 10 Nr. 6 und 7 (Pflichtläufe).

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
[slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md). Gemessen wird allein
`make test`; die Läufe mit Testumgebung zählen nicht (Folge-ADR aus
[slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Durchstich-Tests als Ersatz — die Fälle liegen im Quellsatz `test` und laufen unter `make test`; das Ziel misst
  allein sie. Was bisher nur ein Durchstich erreicht, bekommt einen Unit-Test. `make durchstich-abdeckung` zeigt diese
  Zeilen als Diagnose, sein Ergebnis zählt nicht.
- Produktionscode ist auf die für die Fälle nötigen Testnähte aus §3 nach
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 begrenzt. Reine Wertlogik wird direkt getestet.
  Entscheidungen über Geltungsraum, Abfrage, Typ, Sperrmodus und Fehler bleiben über den JDBC-Zugriffen.
- Kein Fall zu registrierten Objekten, Objekten, Relationen, Befehlen, Neuberechnung, Zählern, Audit, Tresor und Ausgang
  — die tragen [slice-348](../open/slice-348-registrierte-objekte-der-postgresql-persistenz-abdecken.md),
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

- [ ] Datensätze: `PostgresRecordStore` hat Unit-Fälle zu Lesen und Schreiben, Compare-and-Set mit passendem und
      abweichendem `expected`, Filter, Grenzen und Cursor sowie zur Abbildung der in `SPEC-446` Nr. 3 g) genannten
      Verletzungen. Falscher Geltungsraum scheitert vor dem Datenzugriff (`SPEC-441` Nr. 2 g)). Abfragen und
      Mutationen auf Mandantentabellen führen den Mandanten (`SPEC-300` Nr. 5).
- [ ] Spalten, Werte und Sperren: `RecordColumn`, Wertfunktionen in `PostgresRecordValues.kt` und `RecordLocks`
      haben Unit-Fälle zu Wertform und Typprüfung (`SPEC-446` Nr. 3 b), c), h), j)), zu Sperrmodus, Schlüssel und
      Ablauf von gesperrtem Lesen und Schreiben (Nr. 3 d)). Fakes der Modulnähte liegen im Testquellsatz.
- [ ] Fallmatrix und Satztabelle in §3 nennen je zitierter Zusage die Eingangsstände, die festgelegten Rangpaare
      und ihren Fall, vorhandenen Träger oder begründeten Ausschluss.
- [ ] Ausnahme je JDBC-Klasse, nur wenn der Slice eine Klasse ausnimmt: Eintrag, Auswertung, Exit 2 und Fälle nach
      [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8 wie in §3, Festlegung in `SPEC-537` und
      `SPEC-539`. Nimmt er keine aus, nennt §7 das, und die Folgepflicht geht nach Welle §5 weiter.
- [ ] Untergrenze: Die Zeilen von `blf-persistence-postgresql` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539`
      sind nach der Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
      Nr. 7: größtes Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit
      Zeile in der Historie der Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere
      Untergrenze.
- [ ] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [ ] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins — und mit einem roten Fall beobachtet, in einem
      eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht
      in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder ist in §7 als Spec-Lücke benannt (Lehre aus
      slice-300).
- [ ] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur
      `blf/adapters/driven/blf-persistence-postgresql/src/test/`, `spec/specification.md` (`SPEC-539`, Historie),
      `tools/repo/coverage/untergrenzen.txt`, `docs/developer/spec-abdeckung.md` und `stempel/`, dazu die Testnähte
      aus §3 und bei einer JDBC-Klassenausnahme die dort genannten Änderungen für die Ausnahme.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Unit-Bestand hat
      [slice-419](../done/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md) abgeglichen.
- [ ] `make gates` ist grün. `make stempel-check` meldet am Verifikationsstand gültige Integrations- und
      Generator-Stempel. Fehlt einer oder ist er ungültig, fährt der Implementer `make integration-test` und
      committet die erzeugten Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Enthält der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets
      nacheinander auf dem Stand, der nach `main` geht, und verankert Exit und Commit je Target in §7
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/src/test/` | neu, update | Fälle zu den Liefer-Punkten aus §2 |
| `PostgresStores.kt` | update | Ausführung der Satzabfragen, Mutationen und Katalogzugriffe hinter der Modulnaht |
| `PostgresRecordValues.kt` | update bei Bedarf | Rohe JDBC-Werte und Metadaten an der Naht, geprüfte Formen und Konvertierung darüber |
| `PostgresRecordLocks.kt` | update | Auswahl der Advisory-Abfrage, Schlüssel und Ablauf der Savepoints |
| JDBC-Umsetzung der Modulnähte | neu bei Bedarf | Ausführung der vorbereiteten Abfragen auf der bestehenden Transaktionsverbindung |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update | Untergrenzen nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 aus dem Lauf auf dem Closure-Stand; beide Zeilen gleich (Pin in `make docs-check`) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel und Messdateien, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Startmessung des Moduls.** `make coverage-check` endete auf `125f7b732` mit Exit 0.
`blf-persistence-postgresql` erreicht 23,6 % der Zeilen (762/3217) und 22,4 % der Zweige (429/1913) bei
Untergrenze 20. Zwischen Messung und Anspruch änderte der Start von Slice 437 ausschließlich Planungsdokumente.
Die gemessenen Klassenwerte zum abgegrenzten Gegenstand ergänzt der Implementer vor dem ersten Fall.

- Gegenstand, nach ungedeckten Zeilen je Klasse beim Neuschnitt (Messdateien unter `stempel/`, ausgewertet mit JaCoCo je
  Klasse): `PostgresRecordStore` (223), `RecordColumn` (51), `PostgresRecordValues` (33), `RecordLocks` (28). Die Liste
  hält den Zuschnitt beim Neuschnitt fest. §1 grenzt den Gegenstand ab. Der Implementer trägt die Startmessung
  je Klasse und für das Modul vor dem ersten Fall hier ein.
- Bei Bedarf zeigt die Diagnose `make durchstich-abdeckung` je Modul, wie viele Zeilen die Läufe mit Testumgebung
  zusätzlich zu `make test` erreichen. Die Startmessung und die Untergrenze stammen aus `make coverage-check`.
- Erwartungen kommen aus den Kriterien der Anforderungen im Bezug und aus den genannten Spec-Stellen, nicht aus der
  Ausgabe des Ist-Codes. Ein Fall, der nur mit dem Ist grün wird, ist ein Befund, kein Fall.
- Fehlt die Zusage für eine ungedeckte Zeile in der Spezifikation, bekommt sie keinen Fall; §7 nennt die Stelle als
  Spec-Lücke mit Träger. Ein Modul, das so unter dem Ziel bleibt, bleibt dort, bis der Träger entschieden ist.
- Testnähte nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 für die JDBC-Operationen
  aus der Datei-Tabelle. `Transaction.jdbc` und die vorhandenen Methoden für Bindung und Spaltenzugriff sind
  bereits delegierende Zugriffspunkte. `JdbcTransaction.connectionFor`, `bindRecord` und `RecordColumn.read`
  enthalten weiterhin Entscheidungen zu Geltungsraum oder Typ und können als Ganzes keine Ausnahme tragen.
  Fakes beobachten an der Modulnaht Eingaben, Reihenfolge, Ergebnisse und Fehler. Die Naht hält insbesondere
  Mandantenprädikate samt Bindungen, Sortierung und Cursorbedingungen, Abbildung der Serverfehler, Sperrmodus und
  Gleichheit des vollständigen Schlüssels in der gemessenen Logik. Reine Wertfunktionen werden direkt geprüft.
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
- Ausnahme je JDBC-Klasse nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8: Nimmt dieser
  Slice die erste Klasse aus, nennt der Plan vor dem Code die konkrete Klasse und ihren Integrationsträger nach
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6. Eignung zeigt die tatsächliche, nach JaCoCo
  verzweigungsfreie Umsetzung, die Abfragen ausführt und Spalten zuordnet. Die Folgepflicht umfasst den Gate-Eintrag
  mit Pfad und Integrationsgrund, Auswertung ohne die Klasse samt Bericht, Exit 2 bei einem Zweig, bei einem Eintrag
  ohne übersetzte Klasse sowie außerhalb der drei Module, Fälle in `make coverage-fixtures` und die Festlegung in
  `SPEC-537` und `SPEC-539`. Ein möglicher erster Kandidat ist die JDBC-Operation für die bereits ausgewählte
  Advisory-Abfrage mit ihrem Schlüssel. Die Integrationsfälle zu fehlenden Schlüsseln und zum Sperrvorrang in
  `PostgresRecordValuesIntegrationTest` beobachten exklusive und geteilte Zugriffe über die gebundene Operation.
  Umfasst die Naht weitere Operationen, braucht jede ihren Integrationsbeleg. Der Implementer prüft die tatsächliche
  Bindung am übersetzten Stand und lässt Klassen ohne vollständigen Beleg oder mit JaCoCo-Zweig im Nenner.
- Mutationsproben in §3, je tragender Bedingung jeder Teil. Kandidaten sind der Wegfall der Advisory-Key-Sperre,
  falscher Sperrmodus oder falscher Schlüssel, ein entfallenes Mandantenprädikat, eine ignorierte
  Compare-and-Set-Bedingung sowie ein falsch zugeordneter Constraint. Die tatsächliche Sperrwirkung, Bindung und
  der Rollback in PostgreSQL haben die genannten Integrationsträger.
- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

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

- Das Ziel von 80 % ist mit Fällen zu Zusagen der Spezifikation nicht erreichbar, weil ungedeckte Zeilen keine Zusage
  tragen oder nur bei einem Fehler des Werkzeugs laufen.
- Ein Fall zeigt ein Verhalten gegen die Spezifikation; der Befund braucht einen Träger, bevor das Modul das Ziel
  erreichen kann.
- Ein Fall gegen den Fake prüft nur den Wortlaut einer SQL-Anweisung. Tragende Erwartungen ergeben sich aus
  `SPEC-446` Nr. 3, `SPEC-441` Nr. 2 g) und `SPEC-300` Nr. 5, etwa die Wirkung des Geltungsraums, die Bedingungen
  für Compare-and-Set und die Abbildung der Fehler.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

# Slice slice-348: Registrierte Objekte der PostgreSQL-Persistenz abdecken

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** `SPEC-441` Nr. 2 g) und Nr. 4 (Speicher) · `SPEC-300` Nr. 4 bis 6 (Mandant) ·
`SPEC-001`, `SPEC-254` und `SPEC-256` (Werte und Layout) · `SPEC-539` (Untergrenze).

**Verantwortlich:** Codex (Implementer, Zweig `slice-348-umsetzung`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Unit-Fälle belegen die Zusagen des `PostgresRegisteredObjectStore` zu Lesen, Schreiben, Historie und
Gleichheitsformen (`SPEC-441` Nr. 4) sowie die Zuordnung der Spalten und Werte des registrierten Snapshots.
Die PostgreSQL-Integration belegt die Wirkung der Abfragen und des abgeleiteten Schemas.

**Ist und Ziel:** Die Vorabmessung des Moduls liegt im
[Plan zu 347](../done/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md#1-ziel-und-abgrenzung).
Nach dessen Closure misst der Implementer mit `make coverage-check` den Modulwert neu und trägt ihn mit Commit,
Untergrenze und ungedeckten Zeilen je Klasse in §3 ein. Das Modul hebt seine Untergrenze nach der Sperrklinke an.
Die Reihe bis [slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md)
trägt das Ziel von 80 % aus `make test`.

**JDBC-Ausnahme:** §4 prüft, ob die Folgepflicht nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8 bei diesem Slice liegt.
Die Eignung hängt von der konkreten übersetzten Klasse und einem Integrationsträger aus §3 ab.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Wirkung von Abfragen, Mutationen und Constraints auf realen Tabellen belegen die Adapterfälle in §3. Die physische
  Objektzeilensperre trägt der dort genannte Referenzfall. Fälle für die gemessene Adapterlogik laufen unter
  `make test` mit Fakes der schmalen Modulnähte. `make durchstich-abdeckung` ist Diagnose.
- Der Hauptcode dieses Slice trägt die Testnähte gemäß §3 und
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7. Prüfung und Entscheidungslogik bleiben
  oberhalb von JDBC. Speicherport, Transaktionsklammer und Treiberbindung behalten ihren Vertrag.
- [slice-347](../done/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md) trägt
  `RecordStore` und seine Schlüsselsperren.
  [slice-338](../in-progress/slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md) trägt
  `PostgresObjectStore`, `PostgresRelationStore`, `PostgresCommandStore` und `PostgresObjectDeletionLog`. Hier zählt
  beim Löschprotokoll allein die sichtbare Grenze der registrierten Mandantenbereinigung nach `SPEC-441` Nr. 4 d).
- `SPEC-440` Nr. 5 legt Berechtigung, Versionsermittlung, Schemaprüfung und Regeln beim Anwendungsfall fest.
  Der Speicher prüft das ihm übergebene `expectedVersion` atomar gemäß `SPEC-441` Nr. 4 b). Änderungen an produktiven
  Pseudonymisierungsabläufen trägt [slice-317](../open/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md).
  Der SQL-Generator und Migrationen erhalten ihre vorhandenen Träger aus §3. Die Unit-Fälle prüfen die Zuordnung der
  registrierten Objekt-, Historien- und Formdaten zum gelieferten Layout.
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

- [x] Speicher: Unit-Fälle zu Lesen und Seitengrenze, Anlage und bedingter Mutation, Historie, Gleichheitsformen
      und begrenzter Löschung im registrierten Speicher. Der Geltungsraum geht jedem Zugriff voraus
      (`SPEC-441` Nr. 2 g)). Abfragen und Mutationen halten den Mandanten (`SPEC-300` Nr. 5).
- [x] Layout und Werte: `RegisteredObjectLayout` und die Wertabbildung in `RegisteredObjectValues.kt` halten
      die Zuordnung der Spalten und Historie, jede zulässige Wertart und die Abweisung unzulässiger Speicherformen
      aus `SPEC-001`, `SPEC-254` und `SPEC-256`. Fachliche Gleichheit und kanonische Eingabe sind getrennt belegt
      (`AGENTS.md` §3.9).
- [x] Fallmatrix und Satztabelle in §3 ordnen jeder Zusage Eingangsstände, festgelegte Rangpaare und einen Unit-Fall,
      einen vorhandenen Integrationsträger oder eine begründete Grenze zu.
- [x] Nimmt der Slice eine JDBC-Klasse aus, liegen Nachweis und Gate-Bindung gemäß §3 und §4 vor. Die Closure
      nennt die Klasse und den Integrationsträger oder gibt die unerfüllte Folgepflicht gemäß Welle §5 weiter.
- [x] Untergrenze: Die Zeilen von `blf-persistence-postgresql` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539`
      sind nach der Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
      Nr. 7: größtes Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit
      Zeile in der Historie der Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere
      Untergrenze.
- [x] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [x] Gegenproben und Fallnachweise: Die 46 in §3 und §7 belegten Gegenproben bilden die Abschlussauswahl.
      Die Verifikation gleicht die weiteren Zusagen mit den zugeordneten Unit- und Integrationsfällen am
      Lieferstand ab. Die bestätigte Reduktion vom 16. Dezember 2026 gilt für Slice 348.
- [x] Test-Slice mit interner JDBC-Testnaht, belegt durch den Diff vom Start- bis zum Closure-Stand.
      Außer Planung und Review ändern sich der Testquellsatz und die vier in §3 benannten Adapterdateien
      `PostgresRecordSql.kt`, `PostgresRegisteredObjectStore.kt`, `RegisteredObjectLayout.kt` und
      `RegisteredObjectValues.kt`. Die Naht hält den bestehenden Port-, Transaktions- und JDBC-Vertrag.
      Dazu kommen die Untergrenze samt Spec-Historie, erzeugte Matrix, Stempel und Testbindung.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Unit-Bestand hat
      [slice-419](../done/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md) abgeglichen.
- [x] `make gates` ist grün. `make stempel-check` meldet auf dem Verifikationsstand gültige Integrations- und
      Generator-Stempel. Gibt es eine ungültige Einheit, fährt der Implementer `make contract-test` und
      `make integration-test` und committet die erzeugten Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Enthält der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand, der nach `main` geht. §7 verankert Exit und Commit je Target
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
| `blf/adapters/driven/blf-persistence-postgresql/src/test/` | neu, update | Fälle zu den Liefer-Punkten aus §2 |
| `PostgresRegisteredObjectStore.kt` | update | Anfragen, Bindewerte und Schreibergebnisse an der JDBC-Naht |
| `RegisteredObjectLayout.kt`, `RegisteredObjectValues.kt` | update bei Bedarf | Rohe Spalten und Metadaten von der Naht, Wertzuordnung aus dem Snapshot darüber |
| `RegisteredObjectListValuesTest.kt` | neu | Unit-Fälle zur Wertform und Reihenfolge in Listen |
| JDBC-Umsetzung der Modulnähte | neu bei Bedarf | Ressourcen, Bindung und rohe Spalten der registrierten Tabellen |
| `PostgresRecordSql.kt`, `RecordSqlProbe.kt` | update | Benannte rohe Ergebnisspalten und wiederholte gebundene Befehle für die bestehende Naht |
| `harness/README.md`, `harness/sensors/test.md` | update | Zielzeile und Beschreibung für die Fälle der registrierten Objekte |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update | Untergrenzen nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 aus dem Lauf auf dem Closure-Stand; beide Zeilen gleich (Pin in `make docs-check`) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel und Messdateien, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Gegenstand der Startmessung in §1: `PostgresRegisteredObjectStore`, `RegisteredObjectLayout`,
  `RegisteredObjectProperty` und die Datei `RegisteredObjectValues.kt` mit ihren Wertfunktionen. Der Start vergleicht
  gegen die Stände nach slice-347. `make durchstich-abdeckung` kann die zusätzlichen ausgeführten Zeilen je Modul
  zeigen. Seine Messung belegt weder einzelnes Verhalten noch das Abdeckungsziel.
- Testnähte nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7. Schmale Modulnähte führen
  vorbereitete Abfragen oder Mutationen mit der Verbindung der gegebenen Transaktion aus. Der Fake beobachtet
  Abfragemerkmale, Bindewerte, erforderliche Aufrufreihenfolge und Ergebnisse wie Zeilenzahl und Fehlermerkmale.
  Filter, Selektion, Sperrmodus, Fehlerabbildung und Formwechsel bleiben in der gemessenen Logik. Eine Spaltennaht
  liefert rohe Werte einschließlich SQL-NULL. Bei einem Serverfehler braucht die Logik SQLSTATE und Constraint-Name.
  Typprüfung, JSON-Dekodierung und Zuordnung der Spalten zu Eigenschaften zählen zur gemessenen Logik.
  Reine Wertfunktionen werden direkt geprüft. Allgemeine Treiber- und Transaktionsmechanismen behalten ihre Träger.
  Die Tests verwenden Fakes der Modulnähte. JDBC-Schnittstellen gehören an die Integrationsseite der Naht.
- Integration nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6. Die Unit-Fälle prüfen
  Anfragen und deren Auswertung. Der vorhandene `ObjectStoreContract` in `PersistenzVertragsfaelleTest` führt
  seine Prüfungen mit `PostgresRegisteredObjectStore` auf dem Referenzschema mit und ohne
  `ON DELETE RESTRICT` aus. `PostgresSchemaTest`
  und `DdlFixtureTest` aus
  [slice-419](../done/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md) tragen
  Schemaableitung und Fixture-Bindung. `PostgresSchemaIntegrationTest` belegt wirksame Schlüssel und Indexe im
  abgeleiteten Schema. Die Integrationsfälle der folgenden Tabelle liegen im Bestand aus
  [slice-426](../done/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md).
- Ausnahme nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8. Vor Code benennt §3 für
  jede geplante Ausnahme die Quelldatei und die Fälle der Adapter-Integration, die jede Operation der Naht belegen
  ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6). Die übersetzte Klasse führt vorbereitete
  Abfragen und rohe Spaltenzuordnungen aus und hat laut JaCoCo keinen Verzweigungspunkt. Für eine ausgegliederte
  Operation mit Objektzeilensperre gehört die Sperrwirkung zum Adapterbeleg. Der erste tatsächliche Ausschluss
  braucht den Gate-Eintrag, Auswertung und Bericht sowie Fälle in `make coverage-fixtures` und Festlegungen in
  `SPEC-537` und `SPEC-539`. Das Gate meldet Exit 2 bei einem Zweig, einem Eintrag ohne übersetzte Klasse oder in
  einem unzulässigen Modul. Eine auf `main` vorhandene Bindung verwendet dieser Slice für einen zulässigen Eintrag.
  Für den heutigen Bestand ist keine Klassenausnahme nachgewiesen.

### Startmessung und Naht

Der veröffentlichte Startstand `d6b34d7af` misst `blf-persistence-postgresql` mit `make coverage-check`.
Beide festen Persistenzstichproben auf JDK 21 und JDK 25 bestehen. Die Modulzeilen liegen bei 33,2 % (1072/3228),
die Zweige bei 34,2 % (662/1932), die Untergrenze bei 30 %. Der Lauf endet nach 83 s mit Exit 0.
Die Klassenauswertung nutzt dieselben PASS-Messdateien und zählt jede Klassenfamilie einschließlich ihrer
Binnenklassen. Die vier Familien haben zusammen 347 ungedeckte Zeilen.

| Klassenfamilie | Zeilen gedeckt / gesamt | Zeilen ungedeckt | Zweige gedeckt / gesamt |
|---|---:|---:|---:|
| `PostgresRegisteredObjectStore` | 0 / 192 | 192 | 0 / 85 |
| `RegisteredObjectLayout` | 0 / 58 | 58 | 0 / 58 |
| `RegisteredObjectProperty` | 0 / 72 | 72 | 0 / 111 |
| `RegisteredObjectValuesKt` | 2 / 27 | 25 | 4 / 40 |

Der Wiederholungslauf `make -j2 coverage-check solid-check` am 15. Dezember 2026 auf
`353009cccafebdb6258887ff1b347a555d4250f5` (Hauptbasis `d6b34d7af`) endete nach 70 s mit Exit 0.
Die Stichprobe fuhr `test-blf-engine-jdk21` und `test-open-iam-access-jdk21`. Die geänderten Persistenz- und
Referenzanwendungseinheiten liefen auf JDK 21 und JDK 25 mit `PASS`. Die neuen Speichersuiten melden je JDK
17 und 9 Fälle ohne Fehler oder Auslassung. `solid-check` meldet 0 FAIL. Die Protokolle mit XMLs und
Messdatei-Herkunft liegen in der Arbeitsablage zu Slice 348 unter `wiederholung-sensor/`.

Die Persistenz erreicht 43,1 % (1.385/3.208) Zeilen und 47,7 % (924/1.934) Zweige. Die geltende Untergrenze
ist 30 %. Der Messlauf empfiehlt 40 % nach der Sperrklinke. Der Wert geht auf die beim Abschluss gemessene
Hauptbasis in Gate und Spezifikation. Die Klassendiagnostik derselben PASS-Messdateien und des übersetzten
Klassensatzes läuft bei 256 MiB mit 30 s Grenze.

| JVM-Klassenfamilie | Zeilen gedeckt / gesamt | Zeilen offen | Zweige gedeckt / gesamt |
|---|---:|---:|---:|
| `PostgresRegisteredObjectStore` | 153 / 163 | 10 | 69 / 89 |
| `RegisteredObjectLayout` | 58 / 58 | 0 | 53 / 58 |
| `RegisteredObjectProperty` | 70 / 72 | 2 | 105 / 111 |
| `RegisteredObjectValuesKt` | 26 / 27 | 1 | 37 / 40 |

Die registrierte Abfragelogik behält ihre bestehenden PostgreSQL-Anweisungen. `RecordSql` führt Abfragen,
gebundene Befehle und die Formenfolge über dieselbe Transaktionsverbindung aus. `RecordRows` löst die vom
Snapshot benannten Spalten im Ergebnis auf. Layout und Wertabbildung lesen über diese Naht und bauen den
gebundenen Wert oberhalb von JDBC. Der registrierte Zugang begrenzt den Geltungsraum vor dem ersten Auftrag.
Der öffentliche Konstruktor sowie die vorhandenen Helfer für Versionsherkunft und Neuberechnungsmarker bleiben
bei ihren Trägern. Der Integrationsfall `ObjectVersionProvenanceIntegrationTest` prüft Lesen und Ergänzen des
Herkunftsbelegs auf der wirklichen Transaktion. Alle Klassen bleiben in der Messung.

| Konkretes Gegenpaar im Unit-Prüfschnitt | Erwarteter Befund je Gegenprobe |
|---|---|
| Eigener Mandant vs. fehlend/fremd, zulässige `INSTALLATION` vs. fremdes Objektargument | Dieselbe gültige Bindung für jeden gelesenen oder geschriebenen Satz. Bei abweichendem Scope kein SQL-Auftrag und dieselbe `ScopeViolation` ohne Kennung. Jeder getrennte Wegfall einer vorkommenden Mandantenbindung oder eines Prädikats macht das zugehörige Orakel rot. |
| Eigene Seite vs. leere Auswahl; Cursor fehlt, liegt auf Treffern oder zwischen ihnen | Rückgabe der vom passenden Auftrag gelieferten IDs und Versionen. Mandant, `>`, Ordnung, Limit und Vergleichswerte liegen gemeinsam in der SQL-Anfrage, die physische Wirkung bleibt bei `PERS-CT-20` und `PERS-CT-21`. Eine Änderung je Glied macht den zugehörigen Auftrag rot. |
| Schreibauftrag mit Version passt vs. gespeicherte Version abweichend oder fehlend | Erfolg liefert die Mutation und die geschriebene Version. Der Gegenwert bleibt unverändert. Ohne Treffer entstehen weder Historie noch Formen noch ein Herkunftsschlüssel. Je entfallener Folgeschritt auf einem Erfolgsweg und pro Folgeschritt bei fehlender Übereinstimmung gibt es eine Gegenprobe. |
| Bekannte normale und Text-Objekteindeutigkeit; Referenz beim Löschen über jeweils einen der zwei PostgreSQL-Codes | Verletzungsart und die für den Objekttyp bekannte Eigenschaft sind beobachtbar. Bei Referenzfehler bleiben Marker- und Historienlöschung aus. Den Fehlercode und die Zuordnung prüft jeweils ein eigenes Gegenstück. |
| Bestehende Form ersetzt, genannte Form geleert, nicht genannte Form unverändert; Restlimit über zwei registrierte Typen | Formenlöschung geht je Schlüssel ihren gebundenen Wert an. Objektlöschung zählt Zeilen des Stammobjekts und gibt das Restlimit an den nächsten Typ weiter. Der vorhandene Vertragsfall hält die Wirkung realer DDL und Löschung. |
| Bestimmter, unbestimmter und fehlender Wert; zwei verschiedene reguläre oder erweiterte Attribute | Spaltenzuordnung bleibt über den Snapshot verbunden. Nur unbestimmte berechnete Attribute tragen den Marker und den nullen Spaltenwert. Die Historie erhält dasselbe logische Ergebnis. Getrennter Verlust jedes Markerterms färbt den passenden Fall. |
| Text mit und ohne Nullzeichen und Text in der Form des Markerobjekts; leere und ungeordnete Dezimallisten | Bindung und gelesene Form halten die Text- bzw. Listenwerte. Gleichwertige Dezimalwerte vergleichen fachlich gleich. Gespeicherte Elementformen JSON-Zahl, Nullwert, `"-2.50"`, `"-0"` und `"1000"` weisen Live-Leser und Historienleser als ganzen Wert ab. |
| Übrige deklarierte Wertarten, kanonische UUID, UTC-Zeit und beide Pseudonymisierungsarten | Je deklarierter Wertart erhält das Layout die erwartete Spaltenform und genau den Fachwert zurück. Zeitwerte binden nach Mikrosekunden. Anerkennung, Zuordnung und Abgrenzung erhalten getrennte Gegenproben. |

Die Kriterien für Eindeutigkeit, lesbaren Bestand ohne neues Feld, Versionskonflikt, referenzierte Löschung und
Mandantentrennung tragen die genannten Unit- und Adapterfälle. Typregistrierung und Kardinalität widerlegbarer
Snapshots, fehlende Pflichtfelder, Wertebereich und Laufzeitänderung von Typen liegen bei `SPEC-253` und dem Kern
nach `SPEC-440`; Relationenkante und fremde Principals liegen bei ihren Ports und Driving-Adaptern. Konto-, Restore-,
Ablage-, Autorisierungs- und Löschprotokollkriterien bleiben bei den Trägern aus §1. Die reproduzierbare Komposition,
Indexwirkung und Wiederholung der Schemaableitung belegen der vorhandene Generator- und Integrationsnachweis.
Der Slice behält deren Fixture und den neutralen Schemastand.

### Speicher · Zustands- und Satztabelle

| Festlegung | Zustände und Unit-Orakel | Integration oder Grenze |
|---|---|---|
| `SPEC-441` Nr. 2 g) (1) bis (3) | `ScopeViolation` ohne Kennung und ohne Anfrage für `TENANT(A)` mit Aufruf B und für Objektmandant B bei Aufruf A auch in `INSTALLATION`. Passender Mandant in beiden Geltungsräumen erreicht die Naht. | `PERS-CT-18`. |
| `SPEC-300` Nr. 4 a), c), Nr. 5 und 6 | Eigener Treffer, keine Zeile und Kennung nur bei B. Je Zugriff wird der Mandant geprüft und mit der Objektkennung gebunden, auch für Historie und Formen. B bleibt unverändert. | `ISO-01` bis `ISO-04` des `ObjectStoreContract` und `typeOf` für einen fremden Objektbestand in `RegistryObjectPortIntegrationTest`. |
| `SPEC-441` Nr. 4 a) und b) | Anlage bzw. passende Version schreibt Objekt und Historie. Kein Treffer oder abweichende Version (kleiner bzw. größer) bei Update oder Delete ergibt `false` ohne Historien-, Form- oder Löschmutation. `find` fordert je Flag gesperrtes bzw. ungesperrtes Lesen an. | `PERS-CT-01` trägt Rollback und `PERS-CT-04` den Versionskonflikt. `ISO-01` prüft Isolation auch mit `forUpdate`. Die physische Sperrwirkung hat einen Referenzfall. |
| `SPEC-441` Nr. 4 a) (1), (3) · `SPEC-256` Nr. 4, Nr. 9 d) | Neue Formen je Attribut ersetzen den Stand. Leere Liste entfernt, fehlender Schlüssel der Map erhält. `COLUMN` prüft den vollständigen Wert vor `limit`, `FORM_TABLE` trifft nur über eine genannte Form am richtigen Objekt, Attribut und Mandanten. Mehrere Formen desselben Objekts ergeben eine Zeile. | `PERS-CT-20` prüft auch Auswahl über das eindeutige Textattribut. `PERS-CT-21` prüft Formen. |
| `SPEC-441` Nr. 4 a) (2), e) (1) und (2) | Seite mit `id/version` und höchstens `limit`. Cursor fehlt, trifft die Grenze, liegt zwischen Treffern oder trägt eine gelöschte Kennung. Grenze ist strikt, Ordnung vorzeichenlos. Historie enthält aktuelle und frühere Versionen in Reihenfolge, leere Liste für gelöschtes Objekt oder anderen Typ. | `PERS-CT-20`. Der Kern erzeugt `nextCursor`. |
| `SPEC-441` Nr. 4 c) · `SPEC-256` Nr. 3 und 4 | Eindeutigkeitsverletzung einer Objektspalte oder Form und referenziertes Objekt sind unterschiedliche Ergebnisse. Syntax- und Verbindungsfehler werden gemäß Vertrag weitergegeben. Meldungen nennen keine Werte oder fremde Kennungen. | `PERS-CT-04` hält die Fehlerabbildung für Objektspalte, Form und referenziertes Objekt mit beiden Schemavarianten. `PostgresSchemaIntegrationTest` hält den Text-Constraint auf DDL-Ebene. |
| `SPEC-441` Nr. 4 a), d), d) (1) | Löschen entfernt Historie und Formen zusammen mit dem Objekt. `eraseTenant` reicht das Restlimit über zwei Typen weiter, zählt Objekte und lässt Löschprotokoll und B unverändert. `removeForms` begrenzt und zählt Formen des ausgewählten Schlüssels. | `PERS-CT-21` hält die Formenentfernung. `PERS-CT-22` beobachtet Löschbudget und Zählung am selben Objekttyp sowie das verbleibende Löschprotokoll. Die Grenze über zwei Layouts bleibt ein Unit-Orakel. Die Protokolloperationen trägt slice-338. |
| `SPEC-441` Nr. 4 f) (1) bis (5) | Erfolg der Objektmutation hält den Schlüssel der geschriebenen Version zur Herkunft fest. Versionsgrenzen und Fehlversuche des gemeinsamen Herkunftsspeichers bleiben bei dessen Integrationsträger. | `ObjectVersionProvenanceIntegrationTest` hält gleiche Transaktion, inklusiven Bereich, fehlenden Beleg, Rollback und Löschung. Die Prozess- und Outbox-Erzeugung liegt beim Kern. |

`ObjectMutationLockDurchstichTest` beobachtet im registrierten Referenzaufbau die tatsächlichen Wartebeziehungen an
der Objektzeilensperre. Die Fallzuordnung steht in
[slice-429](../done/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md) §7.

Die Auswahl eines Typs über `typeOf` prüft den eindeutigen Treffer und die Kennung ohne Treffer.
[Slice 426](../done/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md) §7 führt
den künstlich mehrdeutigen Stand ohne zugesagte Fehlerform. `SPEC-300` Nr. 4 c) setzt installationsweit eindeutige
Objektkennungen voraus. Eine Fehlerklasse für diese Mehrdeutigkeit gehört daher in keinen neuen Fall.

### Layout und Werte · Zustands- und Satztabelle

| Festlegung | Zustände und Unit-Orakel | Integration oder Grenze |
|---|---|---|
| `SPEC-256` Nr. 2, 5 und 11 · `SPEC-254` Nr. 4 | Ein Snapshot mit Stamm- und Erweiterungsattribut bindet Namen einschließlich `a_<attributeId>` in Kleinschreibung. Objekt und Historie tragen Mandant, UUID, Schema- und Objektversion. Zwei ungleiche Eigenschaften prüfen Zuordnung und Reihenfolge der Bindungen. | `PostgresSchemaTest`, `PostgresSchemaIntegrationTest`. |
| `SPEC-256` Nr. 2 · `SPEC-001` | Berechnetes Attribut bestimmt, unbestimmt oder fehlt. Der Marker steht allein für den unbestimmten Wert, dessen Wertspalte SQL-NULL ist. Ohne berechnetes Attribut braucht das Layout die Markerspalte nicht. | Historien- und Live-Fall in `RegistryObjectPortIntegrationTest`. |
| `SPEC-001` · `SPEC-254` Typentabelle, Nr. 5 und 6 | Je Wertform aus der Typentabelle stimmen Bindewert und wieder gelesener Wert aus Live-Spalte und Historie. `DATETIME` kürzt auf Mikrosekunden. Kanonische UUID-Textform, Enum-Name und Pseudonymform werden erhalten. | Physische Spaltentypen: `PostgresSchemaTest`. Typdeklaration und Enum-Werteliste prüft der Kern, zusätzlich wirkt der DB-CHECK. |
| `SPEC-254` Nr. 5 · `SPEC-256` Nr. 2 | Text ohne und mit U+0000, leere Stücke innen und außen, Zeichen außerhalb der BMP, markerähnlicher Klartext. Einzelne Surrogate sind ungültig. Live und Historie geben den ursprünglichen fachlichen Text zurück. | `RegistryObjectPortIntegrationTest` hält die PostgreSQL-Abbildung. |
| `SPEC-254` Nr. 6 · `SPEC-001` | Leere Liste, gleiche Liste mit anders skalierten Dezimalwerten und Reihenfolgewechsel. Je unzulässiger gelesener Form gesamte Liste abweisen: JSON-Zahl, `null`, `"-2.50"`, `"-0"` und `"1000"`. | `DezimallistenIntegrationTest` hält die Live-Spalte und Historie auf der DB. |
| `SPEC-256` Nr. 2, 4 und 9 a) bis d) | Normales, tokenisiertes und deterministisches Attribut in Objekt- und Historienwerten. Nur die Form eines Pseudonyms wird gespeichert. Für `DETERMINISTIC` bindet das Layout die Attribut-Formtabelle, mit Eindeutigkeitszuordnung je Deklaration. | `RegistryObjectPortIntegrationTest` und Formenfälle im Persistenzvertrag. Tresor und Bildung der Formen liegen außerhalb dieses Speichers. |

Das Modul leitet die Datei und ihren Digest nach `SPEC-256` Nr. 1 bis 6 und 9 bis 11 ab. Die bestehende
Schema- und Generator-Prüfung trägt die übrigen Sätze über Artefakt, Grundschema, Relationstabellen, CHECK und Digest.
Der Versionsherkunftsträger der Speicher-Tabelle prüft Nr. 2 c).
Nr. 2 a) und b) behandeln den Wechsel des Schemas. Nr. 7 und 8 betreffen Tresor und eigene Adapter.
Der kompositionsübergreifende Release-Nachweis aus
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) folgt seinem bestehenden
Träger und ist keine Unit-Anforderung an den Speicher.

### Unit-Fälle nach Vertragsstelle

| Festlegung | Prüffälle |
|---|---|
| `SPEC-441` Nr. 2 g), `SPEC-300` Nr. 4 c), Nr. 5 und Nr. 6 | `PostgresRegisteredObjectStoreTest.rejectsForeignScopesBeforeAnyStatement`, `findsTheRegisteredTypeOnlyWithinTheSelectedTenant`. Fremder Scope scheitert vor der Naht, ein anderer zulässiger Mandant erhält seine eigene Bindung. |
| `SPEC-441` Nr. 4 a) (3), b), e) (1) und (2), `SPEC-256` Nr. 2, Nr. 4 und Nr. 9 d) | `findsTheObjectWithAndWithoutTheRequestedLock`, `includesTheCurrentVersionInItsOwnOrderedHistory`, `boundsAndOrdersPagesEvenWhenTheCursorIsAbsentFromTheSelection`, `selectsTheCompleteIndexedTextAndAnOrdinaryColumnBeforeLimit`, `selectsFormTextFromTheChosenAttributeBeforePaging`. Die Seitenfälle binden das Prädikat gemeinsam mit Mandant, Cursor, Ordnung und Grenze. |
| `SPEC-441` Nr. 4 a), b) und f) (2), `SPEC-256` Nr. 2 | `insertsTheObjectAndItsHistoryOnTheSameAccess`, `updatesTheMatchingVersionAndReplacesTheNamedFormsOnly`, `clearsAnExplicitlyEmptyFormListAndLeavesUnmentionedFormsAlone`, `leavesFormsAndHistoryAloneAfterARejectedUpdate`. Angelegte und passende Versionen wechseln Objekt, Historie und genannte Formen in derselben Transaktion. |
| `SPEC-441` Nr. 4 c), `SPEC-256` Nr. 3, Nr. 4 und Nr. 9 d) | `mapsTheMatchingUniqueConstraintWithoutReturningStoredValues`, `reportsTheUniqueFormAtItsOwningProperty`, `mapsBothReferenceFailuresBeforeDeletingFurtherObjectState`. Der gebundene Artefaktname bestimmt die verletzte Eigenschaft. |
| `SPEC-441` Nr. 4 b), d) und d) (1), `SPEC-300` Nr. 5 | `deletesOnlyWhenTheExpectedVersionLocksTheObject`, `erasesAtMostTheRemainingNumberOfWholeObjectsAcrossRegisteredTypes`, `boundsFormRemovalToTheRequestedAttributeAndKey`. Das Restlimit bleibt beim Wechsel des Typs erhalten und stoppt die Auswahl beim Ausschöpfen. |
| `SPEC-001`, `SPEC-254` und `SPEC-256` Nr. 2 | `RegisteredObjectValuesTest.bindsAndReadsEachRegisteredScalarType`, `readsTextAndIntegerListsIncludingEmptyAndMissingLists`, `bindsCanonicalUuidAndReadsOnlyTheFormOfEachPseudonymization`. Bindung, Live-Spalte und Historie halten typisierte Werte und UTC-Mikrosekunden. |
| `SPEC-254` Nr. 5 und Nr. 6 | `distinguishesNullSeparatedTextFromTextThatLooksLikeTheMarker`, `rejectsAnIsolatedSurrogateBeforeBinding`, `canonicalizesDecimalListsByValueWhileRetainingOrder`, `rejectsEachNoncanonicalDecimalInLiveAndHistoricalState`. Unzulässige Textmarker und Dezimalelemente weisen den betroffenen gespeicherten Wert ab. |
| `SPEC-256` Nr. 2 und Nr. 11 | `mapsCalculatedAndExtensionFieldsByTheirPhysicalColumns`, `rejectsAnInconsistentCalculatedMarkerWithoutReturnOfAPartialObject`. Die Markerspalte trägt nur explizit unbestimmte berechnete Werte. |

### Vertrags- und Integrationsbefund

Der Lauf am 15. Dezember 2026 auf `9706ae64e107ed1547a2be801d7fcad3543b2f13` (Hauptbasis `d6b34d7af`)
führte `make -j2 contract-test spec-abdeckung stempel-check` mit Exit 0 in 30 s. Der zusammengesetzte Vertrag
meldete 558 PASS. Die vorläufige Matrix hatte 2.120 Fälle mit Kennung und 0 Formbefunde. Die Matrix des
Abschlussstands folgt auf der letzten Hauptbasis. Der Stempelcheck meldete für
`integration-blf-persistence-postgresql-jdk21` den alten Hash
`cfd8ed93175d3fadad1f7cf38763abd09a24285231192f1e996e36caa48626bb`
gegen den Eingang `5f581ed8bdfdf71e6338eb16a8555f8d82d605a13aaedb393254f6ce0ff5e65b`.

`make integration-test` auf demselben Quellstand endete mit Exit 0 in 126 s und fünf bestandenen Einheiten.
`ddl-blf-persistence-postgresql` lief als gültige Stichprobe. `integration-blf-persistence-postgresql-jdk21`
lief mit der PostgreSQL-Umgebung und schrieb den Stempel des zuvor ermittelten Eingangs. Die Original-XMLs
weisen 139 bestandene JUnit-Fälle in 30 Suiten und 109 bestandene Integrationsvertragseinträge aus. Die
Laufprotokolle, XMLs und Prüfsummen liegen in der Arbeitsablage zu Slice 348 unter `vertrag-und-integration/`.

**Teillieferung der Listenfälle.** `RegisteredObjectListValuesTest` führt die Zustände für die
kanonische Schreibform von Dezimallisten und die Speicherung typisierter Text- und Ganzzahllisten aus.
Die Teilnachweise gehören zu `SPEC-254` Nr. 6 und `SPEC-001`. Die DoD gilt für den gesamten Slice.

### Mutationsproben

Am 16. Dezember 2026 hat der Operator die DoD von Slice 348 auf die 46 bereits belegten Gegenproben begrenzt.
Die folgenden Varianten halten den ursprünglichen Prüfschnitt fest. Für die übrigen 44 Varianten prüft der
Verifier die zugeordneten regulären Unit- und Integrationsnachweise.

- Je Operation Mandantenprädikat und Mandantenbindung separat entfernen bzw. festsetzen. Bei `FORM_TABLE` das
  Zurückbinden von Objektkennung und Mandant je einzeln kappen. Der Gegenfall verwendet A und B und zwei Objekte,
  deren Formen oder Werte sich überschneiden. Der Prüfpunkt liegt vor der Naht, wenn der Scope falsch ist.
- Bei `update` und `delete` Prädikate für ID und erwartete Version einzeln entfallen lassen, bei `find` den
  Sperrmodus umkehren. Bei abgewiesenem Update die Historie oder Formen dennoch schreiben. Vom Erfolg je einmal
  Historie, Entfernen alter Formen, Setzen neuer Formen und den Eintrag der geschriebenen Version weglassen.
- Beim Lesen und Löschen eine falsche Tabelle oder Spalte wählen. Seitenoperator `>` einzeln durch `>=` ersetzen,
  Reihenfolge und Grenze einzeln ändern, Eignung eines Treffers erst hinter der Seitengrenze prüfen.
  Bei `eraseTenant` Restlimit und Zähleinheit einzeln ändern. Bei `removeForms` Schlüsselbindung und Grenze
  einzeln ändern. Zuordnungen zu Constraint und zu jedem der Codes `23001` und `23503` einzeln prüfen.
- An Spalten- und Historienwerten je Typwache einen Fehler einspielen. Bei Listen die Datentyp- und Elementtypwache
  einzeln entfallen lassen. Bei berechneten Werten den Marker für fehlenden/bestimmten Wert setzen oder die
  Markerprüfung je Teil ändern. Bei Text und Dezimalliste die Formwache, bei Zeitwerten die Genauigkeit ändern.
  Die Falltabellen nennen die Gegenwerte. §3 erhält pro tatsächlicher Probe Stelle, Variante, Fall und beobachtetes
  Rot. Der Verifier prüft unabhängig aus einem committeten Stand.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.
- **Planänderung 2026-12-14** (Planner): Der Stand `565421d11` bindet die Falltabellen an den Driven-Port-Vertrag
  und führt die bestehenden Unit- und Integrationsbelege je Zusage. Der offene Slice übernimmt die E2E-Pflicht
  aus dem geltenden Auslöser und die bedingte JDBC-Folgepflicht. Die Startmessung bleibt bei §4.

### Nachschärfung nach dem ersten Unit-Sensor

Auf `81eb272d5` bestehen die beiden neuen Suiten mit je 17 Speicher- und neun Wertfällen auf JDK 21 und
JDK 25. Auch die Referenz-Units und beide festen Stichproben bestehen. Der kombinierte Lauf endet mit Exit 2
am SOLID-Befund `MAX_CYCLOMATIC_COMPLEXITY` in `RegisteredObjectProperty.live` (19 bei Grenze 15).
Die typisierten Spaltenkonvertierungen nutzen die schmale skalare Hilfsfunktion über `RecordRows`. Sie
behält die Typeinstellung, den gelesenen Nullwert und die Konvertierungsfunktion bei. Der Folgelauf prüft
erneut beide Unit-Einheiten, die Modulabdeckung und den gemeldeten SOLID-Befund.

### Beobachtete Mutationsproben 001–024

Alle Varianten wurden aus dem festen Scratch-Commit `9706ae64e` hergestellt. Die Tabelle nennt je einen Quellhunk
und den in frischen JUnit-Berichten auf JDK 21 und JDK 25 beobachteten roten Fall aus
`PostgresRegisteredObjectStoreTest`. Jeder `make test` endete dafür mit Exit 2. Die genauen Patches und XMLs liegen
in der Arbeitsablage zu Slice 348 unter `mutationen/`, je Variante zugeordnet über `resultate.tsv`.

| Variante | Funktion | Änderung | Roter Fall auf beiden JDKs |
|---|---|---|---|
| `scope-pruefung` | `accessFor` | Prüfung des Transaktionsgeltungsraums entfällt | `rejectsForeignScopesBeforeAnyStatement` |
| `insert-objektmandant` | `insert` | Prüfung des Objektmandanten entfällt | `rejectsForeignScopesBeforeAnyStatement` |
| `update-objektmandant` | `update` | Prüfung des Objektmandanten entfällt | `rejectsForeignScopesBeforeAnyStatement` |
| `typ-mandant` | `typeOf` | Mandantenprädikat entfällt | `findsTheRegisteredTypeOnlyWithinTheSelectedTenant` |
| `typ-bindung` | `typeOf` | Mandantenparameter entfällt | `findsTheRegisteredTypeOnlyWithinTheSelectedTenant` |
| `find-mandant` | `find` | Mandantenprädikat entfällt | `findsTheObjectWithAndWithoutTheRequestedLock` |
| `find-bindung` | `find` | Mandantenparameter entfällt | `findsTheObjectWithAndWithoutTheRequestedLock` |
| `find-sperre` | `find` | Sperrflag wird invertiert | `findsTheObjectWithAndWithoutTheRequestedLock` |
| `historie-mandant` | `versions` | Mandantenprädikat entfällt | `includesTheCurrentVersionInItsOwnOrderedHistory` |
| `historie-bindung` | `versions` | Mandantenparameter entfällt | `includesTheCurrentVersionInItsOwnOrderedHistory` |
| `historie-ordnung` | `versions` | Versionen absteigend sortiert | `includesTheCurrentVersionInItsOwnOrderedHistory` |
| `historie-tabelle` | `versions` | Aktivtabelle als Quelle gelesen | `includesTheCurrentVersionInItsOwnOrderedHistory` |
| `seiten-mandant` | `page` | Mandantenprädikat durch `TRUE` ersetzt | `boundsAndOrdersPagesEvenWhenTheCursorIsAbsentFromTheSelection` |
| `seiten-bindung` | `page` | Mandantenparameter entfällt | `boundsAndOrdersPagesEvenWhenTheCursorIsAbsentFromTheSelection` |
| `seiten-cursor` | `page` | Cursor verwendet inklusive Grenze `>=` | `boundsAndOrdersPagesEvenWhenTheCursorIsAbsentFromTheSelection` |
| `seiten-ordnung` | `page` | Objektkennungen absteigend sortiert | `boundsAndOrdersPagesEvenWhenTheCursorIsAbsentFromTheSelection` |
| `seiten-limit` | `page` | Gebundenes Limit um eins erhöht | `boundsAndOrdersPagesEvenWhenTheCursorIsAbsentFromTheSelection` |
| `seiten-auswahl` | `page` | Trefferauswahl hinter der Seitengrenze eingesetzt | `selectsTheCompleteIndexedTextAndAnOrdinaryColumnBeforeLimit` |
| `index-mandant` | `columnSelection` | Fester Mandant im neutralen Indexwert | `selectsTheCompleteIndexedTextAndAnOrdinaryColumnBeforeLimit` |
| `index-bindung` | `columnSelection` | Fester Mandant in der gebundenen Form des Indexwerts | `selectsTheCompleteIndexedTextAndAnOrdinaryColumnBeforeLimit` |
| `index-praedikat-mandant` | `columnSelection` | Nichtnull-Prädikat des Mandanten entfällt | `selectsTheCompleteIndexedTextAndAnOrdinaryColumnBeforeLimit` |
| `index-praedikat-wert` | `columnSelection` | Nichtnull-Prädikat des Fachwerts entfällt | `selectsTheCompleteIndexedTextAndAnOrdinaryColumnBeforeLimit` |
| `form-mandant` | `formSelection` | Mandantenzuordnung von Form und Objekt entfällt | `selectsFormTextFromTheChosenAttributeBeforePaging` |
| `form-objekt` | `formSelection` | Objektzuordnung von Form und Objekt entfällt | `selectsFormTextFromTheChosenAttributeBeforePaging` |

Der Batch 003–012 prüfte zehn Varianten vom 15. Dezember 2026 um 09:39:22 bis 09:45:42 MEZ, Peak 1,51 GiB.
Der Batch 013–024 prüfte zwölf Varianten um 09:47:57 bis 09:55:10 MEZ, Peak 1,50 GiB. Jeder Lauf restaurierte
seinen Arbeitsbaum. Die Hostprotokolle der beiden Suiten weisen die Archiv-Gegenproben als parallelen, getrennt
gekappten Lauf aus. Der eigenständige Abdeckungs-Selbsttest aus Slice 464 war in zwei Aufnahmen der zweiten Suite
zusätzlich sichtbar und hatte einen eigenen 1-GiB-Scope.

### Beobachtete Mutationsproben 025–036

Alle Varianten wurden auf `9706ae64e` geprüft. Der benannte Fall aus `PostgresRegisteredObjectStoreTest`
ist in den frischen JUnit-Berichten auf beiden JDKs rot. `make test` lieferte je Variante Exit 2.

| Variante | Funktion | Änderung | Roter Fall auf beiden JDKs |
|---|---|---|---|
| `form-wert` | `formSelection` | Formwert über die Schlüsselkennung verglichen | `selectsFormTextFromTheChosenAttributeBeforePaging` |
| `insert-bindung` | `insert` | Mandantenparameter entfällt | `insertsTheObjectAndItsHistoryOnTheSameAccess` |
| `insert-version` | `insert` | Auftrag für Historie und Formen entfällt | `insertsTheObjectAndItsHistoryOnTheSameAccess` |
| `insert-verfolgen` | `insert` | Eintrag der geschriebenen Version entfällt | `insertsTheObjectAndItsHistoryOnTheSameAccess` |
| `update-mandant` | `update` | Mandantenprädikat entfällt | `updatesTheMatchingVersionAndReplacesTheNamedFormsOnly` |
| `update-bindung` | `update` | Mandantenparameter entfällt | `updatesTheMatchingVersionAndReplacesTheNamedFormsOnly` |
| `update-objekt` | `update` | Objektprädikat entfällt | `updatesTheMatchingVersionAndReplacesTheNamedFormsOnly` |
| `update-version` | `update` | Versionsgrenze verwendet `>=` | `updatesTheMatchingVersionAndReplacesTheNamedFormsOnly` |
| `update-laufzahl` | `update` | Zahl geänderter Zeilen mit `< 0` geprüft | `leavesFormsAndHistoryAloneAfterARejectedUpdate` |
| `update-historie` | `update` | Auftrag für Historie und Formen entfällt | `updatesTheMatchingVersionAndReplacesTheNamedFormsOnly` |
| `update-verfolgen` | `update` | Eintrag der geschriebenen Version entfällt | `updatesTheMatchingVersionAndReplacesTheNamedFormsOnly` |
| `historie-schreiben` | `writeVersion` | Anweisung zum Einfügen der Historie entfällt | `updatesTheMatchingVersionAndReplacesTheNamedFormsOnly` |

Der Beleg 025 liegt in der Arbeitsablage unter `mutationen/batch-025-036-teil-025/`. Die Hostprüfung hielt danach
vor Variante 026 wegen zweier neu hinzugekommener fremder Make-Prozesse an. Die separat freigegebene Fortsetzung
enthält 026–036 unter `mutationen/batch-025-036/`, geprüft am 15. Dezember 2026 von 10:31:48 bis 10:39:00 MEZ.
Der Speicherpeak der Fortsetzung betrug 1,52 GiB. Alle elf Hostprüfungen dokumentieren den parallelen Archiv-Scope.

### Beobachtete Mutationsprobe 042

Die ausgeführte Variante zu 042 begrenzt den fachlichen Gegenbeleg auf die bereits bereinigte Zuordnung des
Fixture-Attributs `slug` für eine gewöhnliche Eindeutigkeitsverletzung. `uniqueViolations` löst den
Constraint weiterhin über die bestehende Zuordnung auf und bildet den fachlichen Fehler über `StoreViolation`.
Die Variante lässt allein das normalisierte Fixture-Attribut ohne Formtabelle für diesen Fehlerfall aus.

Auf `9706ae64e` endete `make test` am 15. Dezember 2026 mit Exit 2 in 39 s.
`PostgresRegisteredObjectStoreTest.mapsTheMatchingUniqueConstraintWithoutReturningStoredValues` war auf
beiden JDKs beim Vergleich von `attributeId` rot. Nach erfolgreicher Prüfung von Fehlercode und Objekttyp
erwartete der Test `slug` und beobachtete `null`. Er war je JDK der einzige rote Fall seiner Persistenz-Einheit.
Der eigenständige Test zur Eindeutigkeit in der Formtabelle war auf beiden JDKs grün. Die grüne Referenz auf
`353009ccc` hat denselben Persistenz-Quellbaum. Der Arbeitsbaum wurde restauriert. Gefahrener Quellhunk,
JUnit-Berichte und Laufprotokoll liegen unter `mutationen/eindeutigkeitszuordnung-042/` in der Arbeitsablage zu
Slice 348.

### Beobachtete Mutationsproben 043, 056 und 057

Die gefahrenen, engeren Varianten belegen die fachliche Fehlercode-Zuordnung je anerkanntem Fehlerfall.
Der bestehende Pfad klassifiziert die Ablehnung und wirft `StoreViolation` am bisherigen Punkt.
Die ausgeführten Hunks setzen allein den festen fachlichen Enumwert für das jeweilige Fixture anders.

| Fall | Zuordnungspunkt | Rotes Orakel auf JDK 21 und JDK 25 | Beobachteter Code |
|---|---|---|---|
| 043 | Normalisierte Eindeutigkeit am gewöhnlichen Textattribut `name` | `mapsTheMatchingUniqueConstraintWithoutReturningStoredValues` | `OBJECT_REFERENCED` bei erwartetem `UNIQUENESS_VIOLATED`. 33 s. |
| 056 | Anerkannter Referenzfehler `23001` | `mapsBothReferenceFailuresBeforeDeletingFurtherObjectState` | `UNIQUENESS_VIOLATED` bei erwartetem `OBJECT_REFERENCED`. 33 s. |
| 057 | Anerkannter Referenzfehler `23503` | `mapsBothReferenceFailuresBeforeDeletingFurtherObjectState` | `UNIQUENESS_VIOLATED` bei erwartetem `OBJECT_REFERENCED`. 35 s. |

Die drei getrennten `make test`-Aufrufe auf `9706ae64e` am 15. Dezember 2026 lieferten jeweils Exit 2.
In der Persistenz-Einheit war der benannte Test aus `PostgresRegisteredObjectStoreTest` je JDK der einzige
rote Fall. Der Test zur Eindeutigkeit in der Formtabelle war in allen Läufen grün. Die grüne Referenz
auf `353009ccc` hat denselben Persistenz-Quellbaum. Der Arbeitsbaum wurde je Variante und am Ende
restauriert. Die tatsächlich gefahrenen Quellhunks, die frischen JUnit-Berichte und die Laufprotokolle
liegen unter `mutationen/fehlercodes-043-056-057/` in der Arbeitsablage zu Slice 348.

### Beobachtete Mutationsprobe 076

| Variante | Funktion | Änderung | Roter Fall auf beiden JDKs |
|---|---|---|---|
| `zeit-historie` | `objectHistoryValue` | Kürzt ein gültiges historisches DATETIME-Objektattribut auf Millisekunden. | `RegisteredObjectValuesTest.bindsAndReadsEachRegisteredScalarType` |

Auf dem festen Arbeitsbaum `9706ae64e` endete `make test` am 15. Dezember 2026 mit Exit 2 in 78 s.
Auf beiden JDKs war der benannte Test der einzige rote Fall seiner Persistenz-Einheit. Bei der
synthetischen Eingabe erwartete der Test `2026-12-14T01:02:03.123456Z` und beobachtete
`2026-12-14T01:02:03.123Z`. Der Arbeitsbaum wurde restauriert. Quellhunk, frische JUnit-Berichte
und Laufprotokoll liegen unter `mutationen/datetime-historie-076/` in der Arbeitsablage zu Slice 348.

### Beobachtete Mutationsprobe 082

| Variante | Funktion | Änderung | Roter Fall auf beiden JDKs |
|---|---|---|---|
| `decimal-reihenfolge` | `RegisteredObjectProperty.physical` | Kehrt nur die Reihenfolge gültiger Dezimalwerte beim Schreiben der Objektspalte um. | `RegisteredObjectValuesTest.canonicalizesDecimalListsByValueWhileRetainingOrder` |

Auf dem festen Arbeitsbaum `9706ae64e` endete `make test` am 15. Dezember 2026 mit Exit 2 in 42 s.
Auf JDK 21 und JDK 25 war der benannte Test jeweils der einzige rote Fall seiner Persistenz-Einheit.
Die kanonischen Dezimalzeichenketten wurden mit umgekehrter Reihenfolge gebunden. Der Arbeitsbaum wurde
restauriert. Quellhunk, frische JUnit-Berichte und Laufprotokoll liegen unter
`mutationen/dezimalreihenfolge-082/` in der Arbeitsablage zu Slice 348.

### Beobachtete Mutationsprobe 086

| Variante | Funktion | Änderung | Roter Fall auf beiden JDKs |
|---|---|---|---|
| `marker-schreibleer` | `RegisteredObjectLayout.parameters` | Bindet bei einer leeren Markermenge das JSON-Array `[]`. | `RegisteredObjectValuesTest.mapsCalculatedAndExtensionFieldsByTheirPhysicalColumns` |

Auf dem festen Arbeitsbaum `9706ae64e` bestand der Referenzlauf am 15. Dezember 2026 mit `make test`
und Exit 0 in 23 s. Die Persistenz-Stichproben lieferten frische grüne XML-Berichte auf JDK 21 und JDK 25.
Der isolierte Originalhunk ergab danach `make test` mit Exit 2 in 39 s. Auf beiden JDKs erwartete der
benannte Test für regulär bestimmte Attribute einen SQL-NULL-Bindewert und beobachtete JSON `[]`.
Er war jeweils der einzige rote Fall seiner Persistenz-Einheit. Der Arbeitsbaum wurde restauriert.
Quellhunk, grüne und rote JUnit-Berichte sowie Laufprotokolle liegen unter
`mutationen/marker-schreibleer-086/` in der Arbeitsablage zu Slice 348.

### Beobachtete Mutationsproben 085, 089 und 090

Der Referenzlauf aus Probe 086 ist auf demselben Quellenstand `9706ae64e` auf JDK 21 und JDK 25 grün.
Am 15. Dezember 2026 lief jeder der drei ursprünglichen Quellhunks einzeln im eigenen Arbeitsbaum.
`make test` endete jeweils mit Exit 2. Der Test
`RegisteredObjectValuesTest.mapsCalculatedAndExtensionFieldsByTheirPhysicalColumns` war auf beiden JDKs rot.

| Variante | Funktion | Änderung | Beobachteter Befund je JDK |
|---|---|---|---|
| `marker-schreibform` (085) | `RegisteredObjectLayout.parameters` | Markiert bereits bestimmte Attribute beim Schreiben. | Der Test erwartete einen leeren Marker und erhielt Attributkennungen. 33 s. |
| `layout-marker-spalte` (089) | `RegisteredObjectLayout.valueColumns` | Lässt die Markerspalte im berechneten Layout weg. | Im erwarteten Spaltensatz fehlt `undetermined_attributes`. 36 s. |
| `layout-historie-status` (090) | `RegisteredObjectLayout.historical` | Liest die Schema-Version als Quelle der historischen Eigenschaften. | Die Historienabbildung weist den falsch zugeordneten Zustand mit `gespeicherter Objektstand passt nicht zum registrierten Typ` ab. Auch der Historientest des registrierten Speichers scheitert. 37 s. |

Die Persistenz-Einheiten meldeten für 085 und 089 je einen, für 090 je zwei rote Fälle auf beiden JDKs.
Der Arbeitsbaum wurde zwischen den Proben und am Ende restauriert. Quellhunks, frische JUnit-Berichte
und Laufprotokolle liegen unter `mutationen/markerzuordnung-085-089-090/` in der Arbeitsablage zu Slice 348.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/` und [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ist `Accepted`.
[slice-347](../done/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md) liegt in `done/`.
Der Modul-WIP-Platz nach [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei.
[slice-317](../open/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) liegt außerhalb `in-progress/`.
§3 hält die Startmessung vor dem ersten Fall. Bei einer geplanten JDBC-Ausnahme prüft §3, ob `main` die
Auswertung für Klassenausnahmen trägt. Für den ersten Ausschluss gilt die Zuweisung aus
[Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten). Ohne vollständigen Integrationsträger bleibt die Klasse
in der Messung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (Zerlegung): Die Tests einer Zusage erfordern eine Änderung an der öffentlichen API, am
  gemeinsamen Transaktionsrahmen oder am Verhalten des Adapters. Der Planner gibt die Änderung einem eigenen
  Träger. Das gilt auch, wenn der dafür nötige Umbau über die registrierten Abfragen und die Wertabbildung in
  §3 hinausgeht.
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
- Ein Fall gegen den Fake prüft die Form der Anfrage statt einer Zusage; dann hält er das Ist fest. Erwartet
  wird, was `SPEC-441` und die genannten Stellen zusagen: Mandant je Anfrage, Auswahl, Sperre und Fehlerabbildung.
  Das beobachtbare Ergebnis und seine Wirkung bei PostgreSQL haben die jeweiligen Träger in §3.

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

### Mutationspiloten im separaten Arbeitsbaum

Der Gegenproben-Arbeitsbaum `open-iam-slice-348-gegenproben` steht auf `9706ae64e107ed1547a2be801d7fcad3543b2f13`
mit Hauptbasis `d6b34d7af`. Zum grünen Quellstand `353009ccc` unterscheiden sich der Slice-Plan und die vom Lauf
erzeugten Unit-Stempel. Der Git-Baum der Persistenz-Quellen und die Eingänge der beiden externen Stichproben
`test-blf-engine-jdk21` und `test-open-iam-access-jdk21` stimmen bytegleich überein.

Die Positivkontrolle am 15. Dezember 2026 mit getrennten Gradle-Cache-, Wrapper- und Daemon-Pfaden fuhr auf beiden
Persistenz-JDKs `make test` mit Exit 0 in 168 s. Je JDK melden die frischen XMLs 17 und 9 PASS-Fälle.
Die gepinnten JDK-Inhalte und der d-check-Träger stimmen mit dem Hauptarbeitsbaum überein. Der Speicherpeak für den
kalten Aufbau betrug 3,09 GiB.

| Entfernte Prüfung | Start und Ende am 15. Dezember 2026 | Ergebnis |
|---|---|---|
| Transaktionsgeltungsraum in `accessFor` | 09:18:51–09:19:24 MEZ | `make test` Exit 2. `rejectsForeignScopesBeforeAnyStatement()` ist auf JDK 21 und JDK 25 rot. Peak 1,46 GiB. |
| Objektmandant beim Einfügen in `insert` | 09:33:27–09:34:06 MEZ | `make test` Exit 2. Derselbe Test ist auf beiden JDKs beim eigenen Geltungsraum mit fremdem Objekt rot. Peak 1,49 GiB. |

Beim zweiten Piloten erfasste der Hostcheck um 09:33:52 MEZ gleichzeitig die beiden `make test`-Prozesse in den
getrennten Scratch-Arbeitsbäumen und CPU-/Speicher-Scopes von Slice 341 und Slice 348. Die Stände wurden danach
restauriert. Die beiden roten Varianten zählen je einmal. Patch, XMLs, Scope- und Hostprotokolle liegen unter
`mutationen/pilot-001/`, `mutationen/pilot-002/` und `mutationen/geltung/` in der Arbeitsablage zu Slice 348.

### Prüfstand auf veröffentlichter Hauptbasis

Der Merge `6042e250bc7c1339c3ad642c2e21935f7c3d26de` hat `7e15bada79b7fa0a29c75d6ff1b40a9e19488caf` von
`origin/main` übernommen. Der 348-Diff zu dieser Hauptbasis umfasst den Persistenz-Quellsatz, den Slice-Plan,
die Testbindung und Stempel. Die Git-Baumobjekte der Persistenz-Kotlinquellen Main, Test und Integration
stimmen mit dem Gegenprobenstand `9706ae64e` überein. Der Hash-Rahmen der Prüfeinheiten ist auf dieser
Hauptbasis gleich.

Der Lauf am 15. Dezember 2026 mit `make -j2 contract-test spec-abdeckung coverage-check stempel-check` endete
mit Exit 0 in 28 s. Der Vertragsbericht meldete 558 PASS. Die Matrix des Laufs umfasst 2.120 Fälle mit
Kennung und 0 Formbefunde. Der Stempelcheck meldete für keine Integrations- oder Generator-Einheit einen
fehlenden oder ungültigen Stempel. Beide festen Unit-Stichproben liefen mit PASS. Die Berichte und
Prüfsummen liegen unter `hauptbasis-7e15bada7/` in der Arbeitsablage zu Slice 348.

PostgreSQL-Persistenz erreichte 43,1 % (1.385/3.208) Zeilen und 47,7 % (924/1.934) Zweige. Die konfigurierte
Untergrenze und `SPEC-539` übernehmen 40 % nach der Sperrklinke. Der Messlauf verglich mit der vorigen
Untergrenze von 30 %.

Die 46 Pflichtgegenproben 001–036, 042–043, 056–057, 076, 082, 085–086 und 089–090 lieferten je
`make test` mit Exit 2 und den benannten roten Fall auf JDK 21 und JDK 25. Die Tabellen in §3 verankern die
Einzelbelege.
Für die vorbereiteten Varianten 037–041, 044–055, 058–075, 077–081, 083–084 und 087–088 steht
der Laufbeleg aus. Der Gate-Lauf auf der veröffentlichten Hauptbasis steht im folgenden Abschnitt.

### Prüfstand auf der veröffentlichten Basis mit Slice 464

Die veröffentlichte Hauptbasis ist `a6048071d7957564a1229aac64cd90c6bb766acf`. Der Merge `5105fbc6a`
erhält beide Historienzeilen zu Fixture-Satz und 40-%-Sperrklinke. Die drei Git-Bäume für Persistenz-Kotlin
in Main, Test und Integration sind mit `9706ae64e` bytegleich. Der neue Prüfrahmen erzeugt neue Eingänge
für die Teststempel. Der Slice-Diff zur veröffentlichten Hauptbasis enthält keinen E2E-Auslöser.

`make -j2 contract-test spec-abdeckung coverage-check stempel-check` endete auf `5105fbc6a` mit Exit 0 in 43 s.
Der Vertrag meldete 558 PASS, die Matrix 2.120 Fälle mit Kennung und 0 Formbefunde. Die erzeugte Matrix ist
bytegleich zur gemergten Fassung. PostgreSQL-Persistenz hält 43,1 % Zeilen bei 40 % Untergrenze und 47,7 %
Zweige. Die Persistenz- und Referenzanwendungseinheiten liefen auf beiden JDKs mit PASS. Der Stempelcheck
meldete allein den alten Eingangs-Hash der Persistenz-Integration als ungültig.

Auf `85c7d273f` endete `make integration-test` mit Exit 0 in 147 s. Die Persistenz-DDL-Stichprobe und die
native PostgreSQL-Einheit liefen mit PASS. Fünf Einheiten sind bestanden. Die neue Integrationseinheit
meldet 139 bestandene JUnit-Fälle und 109 bestandene Integrationsvertragseinträge. Das Compose-Projekt
`openiam-it-724375-12194` wurde abgeräumt. Die tatsächlich erzeugten Stempel und die Berichte sind über
`hauptbasis-a6048071/` in der Arbeitsablage zu Slice 348 nachvollziehbar.

Die ersten beiden Native-Hostchecks waren interaktive Startkommandos. Sie setzten jeweils eine leere
Docker- und Make-Liste voraus und hielten bei der lokalen Registry beziehungsweise dem separaten
341-Gate an. Der ignorierte Runner `hauptbasis-a6048071/native.sh` prüft die Registry, getrennte lokale
Caches und die tatsächlich gekappten Scopes. Die Rechnung umfasst den Datenbankdeckel und 2 GiB Reserve.

Die 46 beobachteten Einzelbelege stehen in §3. Die übrigen 44 Varianten sind seit der DoD-Freigabe vom
16. Dezember 2026 außerhalb der Abschlussauswahl. Review und Verifikation des Lieferstands stehen aus.

`make -j4 gates` endete auf `f362f2764700b2f7877f57b3f6121e1d8bf9c2a6` mit Exit 0 in 266 s. Der Lauf
bezieht sich auf den oben genannten Hauptzweigvorgänger `a6048071d`. Zwischen ihm und dem Laufstand liegen
die Persistenz-Tests, Sensor- und Untergrenzenpflege, erneuerte Stempel und dieser Plan. Die Dokuprüfung
meldete 0 Befunde, SOLID und Architektur meldeten 0 Fehler, und alle 22 gemessenen Module erfüllten ihre
Untergrenze. Der Stempelcheck bestätigte die Stempel. Der erste Lauf auf `07869f95a` endete nach 107 s mit
Exit 2 wegen dreier zu langer Planzeilen. `f362f2764` bricht diese Zeilen inhaltlich unverändert um. Der
gezielte Dokumentationscheck endete danach mit Exit 0 in 3 s. Die Rohbelege stehen in `hauptbasis-a6048071/`
unter `gates.log` und `gates-wiederholung/gates.log`.

### Abschluss auf der Hauptbasis vom 16. Dezember 2026

Der Lieferdiff geht von `668cdc9b7` aus. Der Prüfstand `afd15a579` vereint die Tests für registrierte Objekte,
die interne JDBC-Testnaht und die bereits auf `main` veröffentlichten Listenfälle. Seit dem Gegenprobenstand
`9706ae64e` sind Haupt- und Integrationsquellen des Adapters bytegleich. Im Unit-Quellsatz ist allein
`RegisteredObjectListValuesTest.kt` hinzugekommen.

Die Verifikation bestätigt 46 Gegenproben auf JDK 21 und JDK 25. Für die weiteren 44 Zuordnungen hat der
Verifier 14 verschiedene reguläre Unit-Fälle je JDK mit PASS beobachtet. Die fünf nativen und
Generator-Einheiten waren grün, darunter 139 neu gelaufene PostgreSQL-Integrationsfälle. Der Vertragslauf
meldete 558 PASS. `make spec-abdeckung` meldete null Formbefunde. `make gates` endete auf `afd15a579`
mit Exit 0 und gültigen Stempeln. Der Lieferlauf prüft den Abschlussstand nach Berichten und Lifecycle-Wechsel.

[Review](../../../reviews/2026-12-16-slice-348-review.md) und
[Verifikation](../../../reviews/2026-12-16-slice-348-verifikation.md) sind abgeschlossen. Der Pfadabgleich
nach `SPEC-542` Anm. 10 Nr. 7 ergab keinen E2E-Auslöser. Die Paarungen prüft die Wellen-Closure.

Die Zeilenabdeckung beträgt 43,1 % im vollständigen Klassennenner. Die Sperrklinke erhöht die Untergrenze
von 30 % auf 40 %. Die JDBC-Auswertung nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) trägt nach §5 der Welle der erste Slice,
der eine JDBC-Klasse tatsächlich vom Nenner ausnimmt.

**Risiko-Ausgänge**

- Eingetreten. Die registrierten Objektpfade erreichen allein noch keine 80 % Modulabdeckung. Die
  Persistenzfolge ab
  [slice-338](../in-progress/slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md)
  übernimmt den restlichen Modulgegenstand.
- Entfallen. Review und Verifikation fanden in der internen Testnaht keinen abweichenden Port-,
  Transaktions- oder Treibervertrag. Die native Integration bestätigt die fachliche Wirkung.
- Weiter offen. Die Unit-Orakel sind teilweise an den genauen SQL-Text gebunden. Die native Integration
  belegt die Wirkung der Anfrage. Der
  [Beleg](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/evidence/slice-348.md)
  hält die verbleibende Formkopplung fest.

**Lerneintrag**

Die Fallmatrix ordnet jedem Test seine fachliche Zusage und den Integrationsträger zu. Die Auswahl der
Gegenproben ist für Slice 348 ausdrücklich begrenzt. Die übrigen Zusagen brauchen zugeordnete und beobachtete
reguläre Orakel auf dem tatsächlichen Lieferstand.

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
registrierten Testnähte, die Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-14 durchgesehen. Treffer:
`BEO-ALL/fitness-mutation-wirkungslos` (offen, 1×) — die Mutationsproben laufen in einem eigenen Arbeitsbaum und müssen
rot werden, je Teil einer Bedingung; `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×) — höchstens drei
Liefer-Punkte; `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) — die Bezugsgröße entscheidet die
Folge-ADR aus slice-328 vor den Fällen; `BEO-ALL/verhalten-erst-im-ganzen-weg` (offen, 1×) — das Verhalten der Datenbank
zeigt erst der Durchstich; der Unit-Test belegt den Adapter; verkörpert und weiter zu beachten:
`BEO-ALL/tragende-stelle-ohne-fall`, `BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`,
`BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`.

Alle berührten Sub-Areas GF.

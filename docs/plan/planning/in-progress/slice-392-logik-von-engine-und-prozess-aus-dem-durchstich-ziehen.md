# Slice slice-392: Logik von Engine und Prozess aus dem Durchstich ziehen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 a), Nr. 7, §Übergang Schritt 4) ·
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

**Berührte Spec-Stellen:** Eintrag der Teststufen aus `slice-382` · `SPEC-024`. Die Spec-Stellen der Fälle selbst nennt
die Inventur je Fall.

**Verantwortlich:** Claude (Zweig `slice-392`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Fall, den `slice-383` als Unit von `blf-engine` und `blf-process` führt (24 `@Test` in 10 Klassen),
läuft gegen Fakes in `make test` und nicht mehr im Quellsatz `durchstich`. Der Slice ist ein Folge-Slice von
`slice-385` aus dem Schnitt je Modul in §3 von `slice-383`. Neun Engine-Fälle, die vier aus `slice-385` übernommenen
und die vier Prozessfälle trägt nach der Rückführung (§4) `slice-403`; §3 nennt sie.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Adapterfälle — sie ziehen in die Integration ihres Adapters (`slice-384`, `slice-387`, `slice-388` und die
  Folge-Slices aus `slice-383`).
- Keine neuen Fälle — der Slice zieht um, was es gibt; neue Fälle für die Zeilenabdeckung trägt
  `wave-011-testabdeckung`.
- Keine Untergrenze anheben — die Sperrklinke schreibt `wave-011-testabdeckung` je Modul mit WIP-Limit eins
  (`tools/repo/coverage/untergrenzen.txt`, `SPEC-539`); ein Hinweis von `make coverage-check` auf eine höhere
  Untergrenze bleibt stehen.
- Kein Umbau des Hauptcodes über eine Testnaht (Sichtbarkeit, Konstruktor) hinaus — ein Umbau ist ein eigener Slice; ein
  Fall, der ihn bräuchte, bleibt bis dahin im Durchstich und steht in §6.
- Keine E2E-Fälle — `slice-389`.
- Keine Unit-Fälle anderer Module — `slice-385` und die übrigen Folge-Slices nach dem Schnitt von `slice-383`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Module `blf-engine`, `blf-process`: Jeder Fall, den `slice-383` als Unit eines dieser Module führt und den §3
      keinem Träger übergibt, läuft in `make test` gegen Fakes und ist aus dem Quellsatz `durchstich` entfernt; der Ort
      ist der Test-Task von `blf-testing`, dessen Doubles die Vertragsfälle des Testkits bestehen (Nr. 1 a)), für
      `RuleCheckerTest` ohne Port der Test-Task von `blf-rules`.
- [ ] Kein Verlust beim Umzug: §3 nennt je verlagertem Fall Quelle, Ziel und jede Zusicherung des Durchstich-Falls mit
      ihrer Entsprechung; je Fall wird eine Mutation, die den Durchstich-Fall rot machte, im Unit-Fall rot beobachtet,
      in einem eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6).
- [ ] `make gates` grün. Die Closure fährt die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
      §Übergang für „jeden anderen Slice mit Code“: die drei Durchstich-Targets nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und das Aggregat der
      Integration für die Einheiten, die es dann gibt (Nr. 4 a)), Beleg Exit 0 mit Commit; Dauer je Target in §7.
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
| `blf/testing/blf-testing/src/test/` | neu | verlagerte Unit-Fälle der Engine gegen die vertragsgebundenen Doubles (`memory/`) |
| `blf/core/blf-rules/src/test/` | update | Pfad der Ausdrucksprüfung aus `NumericExpressionsDurchstichTest` (Logik von `RuleChecker`) |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` | update | Ablage von skalarem Text mit U+0000 und einem Zeichen außerhalb der BMP (Rest des Codepunkt-Falls) |
| `harness/sensors/durchstich.md` | update | Sätze zu den umgezogenen Fällen entfallen |
| `referenzanwendung/src/durchstich/` | update, entfernt | verlagerte Fälle verlassen den Quellsatz; Helfer ohne Aufrufer entfallen |
| `docs/plan/planning/in-progress/slice-393-…`, `docs/plan/planning/open/slice-395-…` | update | Träger der umgestuften Fälle nennen sie |
| `docs/plan/planning/open/slice-403-…`, `docs/plan/planning/wave-012-teststufen.md` | neu, update | Folge-Slice der Fälle, die nicht in den Lauf passten, und seine Zeile in der Welle |
| `stempel/` | update | Stempel der Test-Tasks, die `make gates` schreibt |

- Die Datei-Liste je Modul übernimmt der Lauf aus der Zuordnungstabelle von `slice-383`; Reihenfolge: Core vor Adapter
  vor Referenzanwendung, im Core das Modul mit den meisten Unit-Fällen zuerst.
- Erwartungen kommen aus dem Durchstich-Fall und den Spec-Stellen, die er nennt, nicht aus der Ausgabe eines Laufs des
  Ist-Codes.
- Je Modul ein Commit; ein Modul, dessen Fälle nicht in den Lauf passen, wird zum Folge-Slice (§4).
- Übernommen aus `slice-385` (umgestuft von Unit `blf-policy`, die Zusicherung ist Logik der Engine), aus
  `MutationRightsPostgresTest`: „gültiger Befehl schreibt Wert und eingebettete Relation im selben Versuch“,
  „Rückschreiben führt den offenen Urheber allein der gelesenen Kante“, „Rückschreiben der Erstbestimmung aus der
  Anlage gibt das Recht am neuen Objekt“, „Rückschreiben führt den offenen Urheber allein des gelesenen Endobjekts“.
- Startstand der Quelle ist `main` `ac5cce14a`; jede Zusicherung wird gegen `git show` dieses Stands gelesen.
- Stufe aller verlagerten Fälle: Unit ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a)), Modul
  wie in der Tabelle. Der Durchstich-Fall bindet heute Komposition, Policy und PostgreSQL; die Zusicherung, die der
  Unit-Fall hält, ist die Logik des genannten Moduls gegen Fakes im Speicher. Was der Durchstich-Fall darüber hinaus
  hielt, nennt die Spalte „Rest“ mit dem Fall, der es hält, oder „kein Fall“.
- **Fakes:** Die Engine-Fälle liegen im Test-Task von `blf-testing` und bauen ihre Ports aus den Doubles, die
  `MemoryContracts` gegen die Vertragsfälle fährt: `MemoryUnitOfWork`, `MemoryObjectStore`, `MemoryRelationStore`,
  `MemoryOutboxStore`, `MemoryRecalculationStore`, `MemoryCounterStore`, `MemoryCommandStore` mit `DefaultCommandLedger`
  und `MemoryTenantRegistry`, wie `ObjectPortKernelFixture`. Haken (nach dem Commit, beim Abbruch eines Teilnehmers)
  setzt eine Delegation `object : X by memory`. Lokale Stubs nur für Ports ohne Vertragsfälle: `AuthorizationStep`,
  `CatalogView`, `AuditWriter` (wie `ObjectPortKernelAudit`), `MutationParticipant`. Die Build-Kante
  `testImplementation(project(":blf-engine"))` von `blf-testing` besteht. Die Fakes in `blf-engine` (`InMemory.kt`)
  bekommen keinen neuen Port.
- **Prozessfälle:** `ProcessKernel` und `ProcessInstanceQueries` lesen und schreiben `blf_process_instance` und
  `blf_expected_event` über `RecordStore`. `MemoryRecordStore` führt allein die Tabellen des Vertrags (`id`,
  `(grp, rank)`, `code`) und vergleicht nur `Integer` und `Text`; Uhrzeit- und UUID-Grenzen der Prozessindizes
  trägt er nicht. Ein lokaler Fake wäre ein Fake eines Ports mit Vertragsfällen ohne Vertragslauf. Die vier
  Prozessfälle bleiben deshalb im Durchstich und gehen an `slice-403`, das `MemoryRecordStore` um deklarierte
  Tabellen erweitert.

### Zuordnung Fall → Ziel

Alle Ziele sind neue Fälle; wo der Unit-Fall nur einen Teil hält, steht der Rest mit seinem Träger dabei. Namen
gleich dem Durchstich-Fall, außer wo der Unit-Fall weniger hält; dann sagt der Name nur, was er prüft.

**`blf-engine`** (Klassen im Test-Task von `blf-testing`, `RuleCheckerTest` in `blf-rules`)

| Durchstich-Fall | Ziel (Klasse, Fall) | Rest |
|---|---|---|
| `NumericExpressionsDurchstichTest` „signierter Ausdruck speichert typisierte Ergebnisse und Wiederholung erzeugt keine Version“ | `NumericRecalculationTest`, gleicher Name ohne „signierter“: „Ausdruck speichert typisierte Ergebnisse und Wiederholung erzeugt keine Version“ | Signatur des Pakets: `UebernommeneAllowlistTest` „mit dem uebernommenen Stand des Mandanten wird ein Paket entgegengenommen und aktiviert“ (`blf-catalog`); Auftrag aus dem Aktivierungslauf statt aus `create`: `RuleActivationPostgresTest` „abgeloester Stand und sein Nachfolger materialisieren getrennt nach Neustart“, `RuleActivationProcessTest` „neue JVM nimmt aktivierte Stände nach einem Prozessabbruch vollständig auf“ |
| … „Rechenfehler schreibt weder erste Wirkung noch Objektversion oder Ereignis“ | `NumericRecalculationTest`, gleicher Name | Auftrag aus dem Aktivierungslauf: dieselben Fälle wie in der Zeile davor |
| … „numerischer Schrittfehler meldet EVALUATION_ERROR am gespeicherten Stand“ | `NumericRecalculationTest`, gleicher Name | Aktivierung des Prozesspakets: `RulePackageCatalogTest` „Uebergabe vergibt sequence und speichert, Aktivierung macht den Stand aktiv“ (`blf-catalog`) |
| … „numerisch unzulässige Paketargumente nennen ihren Ausdruckspfad“ | `RuleCheckerTest` (`blf-rules`) „numerisch unzulässige Argumente nennen ihren Ausdruckspfad“ | Code `RULE_PACKAGE_REJECTED` der Einreichung: bestehend `RulePackageCatalogTest` (`blf-catalog`) |
| `RegistryObjectPortDurchstichTest` „der Objektport zählt Codepunkte vor der verlustfreien Textablage“ | `ObjectCommandBoundaryTest` „der Objektport misst Text in Codepunkten und weist ein einzelnes Surrogat ab“ | verlustfreie Ablage in PostgreSQL: `RegistryObjectPortIntegrationTest` „skalarer Text bewahrt Nullzeichen und Zeichen außerhalb der BMP“ (neu) und „LIST vergleicht Elemente in Reihenfolge und bewahrt Nullzeichen und gewoehnliche Markertexte“ |
| … „verwalteter Typ weist direkte Befehle nach Berechtigung vor Version und Schema ab“ | `ObjectCommandBoundaryTest`, gleicher Name | `iam_provisioning_order` und `rel_org_unit_parent` leer: im Unit-Fall als Teilnehmer ohne Änderung, Outbox und Befehle leer |
| `RelationPathDurchstichTest` „zwei skalare Schritte lesen am Endobjekt und ein fehlender Schritt lässt den Wert entfallen“ | `RelationPathRecalculationTest`, gleicher Name | — |
| … „Änderung des Endobjekts nach der Vorbereitung wird vor dem Rückschreiben berücksichtigt“ | `RelationPathRecalculationTest`, gleicher Name | — |
| `LocalRelationSchedulingDurchstichTest` „lokaler Commit findet alle Ausgangsobjekte über bestehende Kanten“ | `LocalRelationSchedulingTest`, gleicher Name | — |

**Folge-Slice** — Rückführung „zu groß“ nach §4: Die Engine-Fälle brauchen Doubles für offene Anlässe, eine Outbox
mit Spur, den Brokereingang und die Rechteprüfung des Rückschreibens, die nicht in den Lauf passten; die Prozessfälle
einen `MemoryRecordStore` mit den Tabellen des Prozesskerns (§3, Prozessfälle). Sie bleiben bis dahin im
Durchstich; [slice-403](../open/slice-403-uebrige-engine-faelle-aus-dem-durchstich-ziehen.md) nennt jeden in seinem §3
mit Ziel-Klasse, Fall und Rest:

| Durchstich-Fall | Träger |
|---|---|
| `RecalculationCatchupDurchstichTest` „Nachholen bindet abgelaufene und entfernte Änderungen in begrenzten Gruppen“ | `slice-403` |
| … „gesperrter Mandant ruht und ein fälliger Rest wird angezeigt“ | `slice-403` |
| `BrokerIntakePostgresTest` „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ | `slice-403` |
| … „historischer Body Digest bleibt erhalten und wird im Intake abgewiesen“ | `slice-403` |
| … „Brokeradapter verifiziert die gemeinsame Typmenge vor der Empfangsfreigabe“ | `slice-403` |
| … „gleichzeitige Brokerpruefungen teilen den ersten bestaetigten Erfolg“ | `slice-403` |
| `ModelRecalculationPostgresTest` „signiertes Modell mit Schreibrecht fuehrt rechtewirksame Eingabe nicht ohne Vorschau aus“ | `slice-403` |
| … „fehlendes Modell und nachgewiesener Ladefehler haben getrennte Wiederholungswege“ | `slice-403` |
| … „identisch gebundener Principal mit Identitaet oder Person erfuellt den neutralen Anlagenachweis nicht“ | `slice-403` |
| `MutationRightsPostgresTest` „gültiger Befehl schreibt Wert und eingebettete Relation im selben Versuch“ | `slice-403` |
| … „Rückschreiben führt den offenen Urheber allein der gelesenen Kante“ | `slice-403` |
| … „Rückschreiben der Erstbestimmung aus der Anlage gibt das Recht am neuen Objekt“ | `slice-403` |
| … „Rückschreiben führt den offenen Urheber allein des gelesenen Endobjekts“ | `slice-403` |
| `ProzessArbeitsTest` „Cleanup bearbeitet den naechsten Mandanten trotz Speicherfehler“ | `slice-403` |
| … „alte Auswahl ueberspringt eine neue Dispatch-Wartezeit nicht“ | `slice-403` |
| `ProzessTest` „der Aufruf fuer einen Mandanten fuehrt keine Instanz eines anderen aus“ | `slice-403` |
| … „der Prozessport zeigt nur freigegebene Objektkennungen und bindet seinen Cursor an die Filter“ | `slice-403` |

**Umgestuft** — der Fall bindet mehr als die Logik eines dieser Module; er bleibt im Quellsatz, der Träger nennt ihn in
seinem §3:

| Durchstich-Fall | Grund | Träger |
|---|---|---|
| `ProzessTest` „die Nachricht von RoleAssignmentChanged v1 ist der DomainEvent in Huellform, Zuweisung und Entzug“ | Nutzinhalt aus `AssignmentGate` (`open-iam-access`), Hülle aus `OutboxEventWriter` (`blf-engine`), Korrelation aus dem Prozesskern: zwei Core-Module ohne gemeinsame Abhängigkeit (R-6 in `slice-383`) | `slice-395` |
| `RuleActivationPostgresTest` „Aktivierung weist gespeicherten Entwurf ab und erhaelt den lesbaren Altstand“ | Abweisung und Altstand liegen in `RulePackageCatalog` (`blf-catalog`) | `slice-393` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-383` liegt in `done/`; kein Slice aus `wave-011-testabdeckung` oder
`wave-004-kern`, der dasselbe Modul ändert, liegt in `in-progress/`. Läuft neben `slice-384`, `slice-385`, `slice-386`,
`slice-387`, `slice-388` und den übrigen Folge-Slices, soweit die Module verschieden sind.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Gegenstand eines Moduls passt nicht in den Lauf; dann
  teilt der Planner nach Modulen.
- `in-progress` → `open` (blockiert): Ein Fall braucht einen Fake, für dessen Port das Testkit keine Vertragsfälle
  führt, oder eine Naht über Sichtbarkeit oder Konstruktor hinaus; dann bekommt die Lücke einen Träger (Architect bzw.
  eigener Slice), und der Fall bleibt bis dahin im Durchstich.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die drei Durchstich-Targets enden auf dem Closure-Stand mit Exit
0, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fake weicht vom Adapter ab, und der verlagerte Fall prüft das Verhalten des Fakes statt der Zusage; bis die
  Integration seines Adapters dieselben Vertragsfälle fährt, sieht das kein Lauf.
- Der Umzug verliert eine Zusicherung, die der Durchstich nur nebenbei hielt (etwa Audit oder Outbox im selben Fall).
- Ein verlagerter Fall hebt die Zeilenabdeckung eines Moduls, dessen Slice in `wave-011-testabdeckung` noch aussteht;
  dessen Ist beim Start ist höher als im Plan genannt.
- Die Engine-Fälle laufen im Test-Task von `blf-testing`; die Zeilenabdeckung von `blf-engine` misst sie nur, soweit
  die Messung dieses Tasks die Klassen der Engine einschließt.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Testquellen,
Build-Konvention, Skripte und Dokumente dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (offen, 1×) — der dritte Liefer-Punkt;
`BEO-ALL/verhalten-erst-im-ganzen-weg` (offen, 1×) — ein Fall mit Wechselwirkung der Worker bleibt E2E;
`BEO-ALL/testdouble-beendet-seine-faeden-nicht` (offen, 1×) — Fakes mit Fäden; verkörpert und zu beachten:
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`.

Alle berührten Sub-Areas GF.

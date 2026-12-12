# Slice slice-385: Logik aus dem Durchstich nach make test ziehen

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

**Verantwortlich:** Claude (Zweig `slice-385`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Fall, den `slice-383` als Unit von `blf-policy` führt, läuft gegen Fakes in `make test` dieses Moduls
und nicht mehr im Quellsatz `durchstich`; Logik des Core zuerst, weil ein Core-Slice ab der Umstellung des ersten
Adapters keine Durchstiche mehr fährt ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) §Konsequenzen).
`blf-policy` hat im Core die meisten Unit-Fälle; die übrigen Module tragen die Folge-Slices aus dem Schnitt von
`slice-383`.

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
- Keine Unit-Fälle anderer Module — `slice-392` bis `slice-395`, je Bereich ein Slice nach dem Schnitt von `slice-383`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `blf-policy`: Jeder Fall, den `slice-383` als Unit von `blf-policy` führt, läuft in `make test` dieses Moduls
      gegen Fakes und ist aus dem Quellsatz `durchstich` entfernt; ein Fake eines Ports mit Vertragsfällen im Testkit
      besteht sie (Nr. 1 a)). Ausgenommen sind die Fälle, die §3 unter „Umgestuft“ mit Grund und Träger nennt; sie
      bleiben im Quellsatz, bis ihr Träger sie umzieht.
- [x] Kein Verlust beim Umzug: §3 nennt je verlagertem Fall Quelle, Ziel und jede Zusicherung des Durchstich-Falls mit
      ihrer Entsprechung; je Fall wird eine Mutation, die den Durchstich-Fall rot machte, im Unit-Fall rot beobachtet,
      in einem eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6).
- [x] `make gates` grün. Die Closure fährt die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
      §Übergang für „jeden anderen Slice mit Code“: die drei Durchstich-Targets nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und das Aggregat der
      Integration für die Einheiten, die es dann gibt (Nr. 4 a)), Beleg Exit 0 mit Commit; Dauer je Target in §7.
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
| `blf/core/blf-policy/src/test/` | neu, update | verlagerte Unit-Fälle; `GuardWorld` nimmt die Typen des Falls als Parameter |
| `blf/core/blf-engine/src/test/` | update | Nachfolger der Zusicherung „eingebettete Relationen gehen an den Wächter“ |
| `referenzanwendung/src/durchstich/` | update, verschoben | verlagerte Fälle verlassen den Quellsatz |
| `docs/plan/planning/open/` slice-389, slice-392, slice-393 | update | Träger der umgestuften Fälle nennen sie |
| `stempel/` | update | Stempel der Test-Tasks, die `make gates` schreibt |

- Erwartungen kommen aus dem Durchstich-Fall und den Spec-Stellen, die er nennt, nicht aus der Ausgabe eines Laufs des
  Ist-Codes. Startstand der Quelle ist `main` `f26c5d0d1`; jede Zusicherung wird gegen `git show` dieses Stands
  gelesen.
- Stufe aller verlagerten Fälle: Unit, Modul `blf-policy` ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
  Nr. 1 a)). Der Durchstich-Fall bindet heute
  Komposition, Engine, Identität und PostgreSQL; die Entscheidung über den eigenen Vorteil ist die Logik von
  `blf-policy` und läuft gegen `GuardWorld` (Fakes der Lesesicht, der Identitäten, der Rollen, der Vorschau). Für den
  Rest jeder Zusicherung nennt die Zuordnung unten den Nachfolger. Ein neuer Fake eines Ports entsteht nicht;
  `GuardWorld` ist der bestehende Testaufbau des Wächters in `blf-policy`.
- `MutationRightsSourcesPostgresTest` wird zu `OwnAdvantageSourcesTest` in `blf-policy`: Die Namen der 54 Fälle
  bleiben, git erkennt die Datei als umbenannt. Nach `AGENTS.md` §3.3 sind Move und Inhalt zwei Commits; der Stand
  nach dem reinen Move übersetzt nicht, erst der Inhalts-Commit stellt die Fälle auf den Wächter um. Die übrigen
  Unit-Klassen sind neue Dateien, die Durchstich-Klassen verlieren Methoden und die Helfer, die allein sie nutzten,
  darunter die Typen von Gruppe und Unterstellung.

### Zuordnung Fall → Ziel

**A. `MutationRightsSourcesPostgresTest` (54 Fälle) → `OwnAdvantageSourcesTest` in `blf-policy`**, je Fall gleicher
Methodenname. Der Unit-Fall baut das Modell aus `MutationRightsModel.bytes(source, prohibition)` als Regeln derselben
Form (Regel `source` mit `probe:read`, Stützregeln ohne Berechtigung), die Ausgangslage aus dem Aufbau des Durchstichs
(Träger mit fester und, außer beim Hinzufügen, variabler Relation; Abteilung `gesperrt`; Zuweisung mit `probe:read` an
Handelndem, anderer Person und Dienstidentität) und die geplante Änderung so, wie die Engine sie für den Befehl an
den Wächter gibt. Je Zusicherung des Durchstich-Falls:

| Zusicherung im Durchstich | Entsprechung |
|---|---|
| Code `OWN_ADVANTAGE_REJECTED` bzw. Erfolg | Unit: `RightsCheck.Reject(OWN_ADVANTAGE_REJECTED)` bzw. `RightsCheck.Allow` aus `ModelRightsChangeGuard.check` |
| Begünstigter Handelnder, andere Person, verantwortete Dienstidentität | Unit: Identität des Begünstigten; die Identitäten der Person des Handelnden sind Handelnder und Dienstidentität |
| Ausführender Principal `operator`, zweiter Principal, Dienstprincipal | Unit: drei `ActorRecord` derselben Person; die Auflösung Principal → Person → Identitäten trägt `PrincipalIdentityDurchstichTest` „Personenprojektion enthält Dienstidentität …“ (E2E, `slice-389`) |
| Objektbefehl mit `addRelations`/`removeRelations` gibt die Relation an den Wächter | neu in `ObjectMutationCommandRightsTest` (`blf-engine`): eingebettete Relationen von `update` und `create` als `PlannedRelationChange` |
| `createRelation`, `deleteRelation`, `delete` geben Relation bzw. Objekt und alle Relationen an den Wächter | bestehend `ObjectMutationCommandRightsTest`: „Anlegen einer Relation prüft …“, „Entfernen einer Relation prüft …“, „Löschen prüft das Objekt und alle entfernten Relationen …“ |
| Abweisung: Bestand unverändert, keine Aufzeichnung, Audit `REJECTED` mit Grund | bestehend „Abweisung zu eigenen Gunsten hinterlässt allein ihr Audit“ in `ObjectMutationCommandRightsTest` (drei Operationen) und `ObjectMutationRightsOrderTest` (`update`) |
| Erfolg: Rechtezähler +1, Outbox, Aufträge, Aufzeichnung, Audit `EXECUTED` | bestehend: Phase „Rechtezähler ADVANCE“ und `assertWrittenChecked` in `ObjectMutationCommandRightsTest`; Szenarien `OCP-SC-07` bis `OCP-SC-10` in `blf-testing` |
| Wert der Relation bzw. von `x_department` nach dem Erfolg | bestehend: Szenarien `OCP-SC-08`, `OCP-SC-09` (Relation), Schreibszenarien von `ObjectCommandPort` (Attribut) |

**B. `MutationRightsPostgresTest`, U-Fälle → `OwnAdvantageCommandTest` in `blf-policy`**, Modell aus
`MutationRightsModel.bytes` derselben Schalter, Typen Prüftyp mit `rights_probe_identity` und `rights_probe_other`. Der
Unit-Fall prüft allein das Urteil des Wächters, `RightsCheck.Reject(OWN_ADVANTAGE_REJECTED)` bzw. `RightsCheck.Allow`,
und trägt einen Namen, der nichts darüber hinaus sagt. Die Wirkung, die der Durchstich-Fall zusätzlich prüfte, hält der
in der letzten Spalte genannte Fall in `make test`.

| Durchstich-Fall | Unit-Fall: Urteil | Wirkung (Audit, Outbox, Bestand, Auftrag) gehalten von |
|---|---|---|
| „fachlich abgewiesener Befehl hinterlässt genau sein Abweisungsaudit“ (`update`) | „Objektbefehl, dessen Leserecht erst der Wert nachher gibt, wird abgewiesen“: `summary` vorher leer, nachher `nachher` aus der Vorschau, Leseregel auf `nachher` → Reject; Vorschau über die Relation: `RuleGraphCalculationPreviewTest` (`blf-engine`) | `ObjectMutationRightsOrderTest` „Abweisung zu eigenen Gunsten hinterlässt allein ihr Audit“ (`update`: Objekte, Outbox, Teilnehmer, Aufzeichnung, Historie unverändert, Audit `REJECTED` mit Grund) |
| „Anlegen mit eingebetteter Relation, das allein am neuen Objekt ein Recht gibt, gelingt“ (`create`) | gleicher Name: neues Objekt mit Relation auf den Handelnden → Allow (SPEC-386 Nr. 4 e) Satz 1) | `ObjectMutationCommandRightsTest` „zulässiges Anlegen schreibt Objekt, Relation, Auftrag, Outbox und Audit mit geprüftem Urheber“; Bestand auch `OCP-SC-02` (`blf-testing`) |
| „Anlegen mit Relationen, das über das neue Objekt ein Recht an einer Identität gibt, wird abgewiesen“ (`create`) | gleicher Name: neues Objekt über `rights_probe_identity` auf die andere Person, `rights_probe_other` auf den Handelnden → Reject (Nr. 4 d), e)) | `ObjectMutationCommandRightsTest` „Abweisung des Anlegens zu eigenen Gunsten hinterlässt allein ihr Audit“ (kein Objekt, keine Relation, kein Auftrag, keine Outbox, keine Aufzeichnung, Audit `OBJECT_CREATE` `REJECTED` mit Grund und `rightsChange`) |
| „Anlegen einer Relation an eine andere Identität gelingt mit Auftrag, Outbox und Audit“ | „Anlegen einer Relation an eine andere Identität gelingt“: Allow unter der Leseregel ohne Wert | `ObjectMutationCommandRightsTest` „Anlegen einer Relation prüft die neue Relation und schreibt mit geprüftem Kontext“ (Relation, Outbox, Audit `EXECUTED`), Rechtezähler in „zulässige Operationen öffnen vor dem Lesen …“; Auftrag: „Anlegen und Entfernen einer Relation legen je einen Auftrag am Quellobjekt an“ |
| „Anlegen einer Relation an die eigene Identität wird ohne Zustandsänderung abgewiesen“ | „Anlegen einer Relation an die eigene Identität wird abgewiesen“: Reject unter der Leseregel ohne Wert | `ObjectMutationCommandRightsTest` „Abweisung zu eigenen Gunsten hinterlässt allein ihr Audit“ (`createRelation`) |
| „Entfernen einer Relation an eine andere Identität gelingt mit Auftrag, Outbox und Audit“ | „Entfernen einer Relation an eine andere Identität gelingt“: Allow unter den Verboten | `ObjectMutationCommandRightsTest` „Entfernen einer Relation prüft die entfernte Relation mit Ruhenszustand“ (Relation, Outbox, Audit `EXECUTED`), Rechtezähler wie oben; Auftrag: „Anlegen und Entfernen einer Relation legen je einen Auftrag am Quellobjekt an“ |
| „Entfernen einer Relation, das ein Verbot des Handelnden entfallen lässt, wird abgewiesen“ | gleicher Name: Reject unter den Verboten | `ObjectMutationCommandRightsTest` „Abweisung zu eigenen Gunsten hinterlässt allein ihr Audit“ (`deleteRelation`) |
| „Löschen eines Objekts ohne Weg zum Handelnden gelingt mit Relation, Outbox und Audit“ | „Löschen eines Objekts ohne Weg zum Handelnden gelingt“: Objekt ohne Nachherbild und jede seiner Relationen entfernt → Allow | `ObjectMutationCommandRightsTest` „Löschen prüft das Objekt und alle entfernten Relationen und schreibt mit geprüftem Kontext“ (Objekt und Relationen entfernt, Outbox, Audit `EXECUTED`), `OCP-SC-07` |
| „Löschen eines Objekts, das ein Verbot des Handelnden trägt, wird abgewiesen“ | gleicher Name: wie oben → Reject | `ObjectMutationCommandRightsTest` „Abweisung zu eigenen Gunsten hinterlässt allein ihr Audit“ (`delete`) |

**C. Weitere Klassen → `blf-policy`:**

| Durchstich-Fall | Ziel und Entsprechung |
|---|---|
| `TenantPolicyGraphDurchstichTest` „ruhende oder fremde Kante ersetzt keinen wirksamen Weg“ | `PolicyGraphEdgeTest`: Modell aus `TenantPolicyGraphModel`, dessen Prüffälle bestehen; ruhende Kante → DENY, ohne sie → ALLOW, ohne Elternkante → DENY, fremder Mandant mit vollständigem Weg → ALLOW |
| `TenantPolicyRuleDurchstichTest` „nur passende Prozessregeln erlauben Schreiben und das allgemeine Verbot gilt weiterhin“ | `ProcessRuleDecisionTest`: Prozessmodell aus `RuleExamples`, dessen Prüffälle bestehen; die sieben Entscheidungen des Falls |
| `TenantModelPostgresTest` „Typfragen und konkretes Verbot haben in Compiler und Policy dieselbe Praezedenz“ | `TypeQuestionPrecedenceTest`: Prüffälle bestehen; konkretes Lesen DENY, `ALL_OF_TYPE` Lesen DENY, `ANY_OF_TYPE` Lesen ALLOW, `ALL_OF_TYPE` Ändern DENY; DENY → `ACCESS_DENIED` am Objektport ist Logik der Autorisierung (`SecurityTest`, `blf-security`) |
| `TenantModelPostgresTest` „Auswertungsgrenze hat nach einer Erlaubnis Vorrang in Compiler und Policy“ | `TypeQuestionPrecedenceTest`: Prüffall mit 10001 Berechtigungen `FAILED`, Entscheidung `FAILED` mit `POLICY_LIMIT_EXCEEDED`; Weitergabe des Codes an den Aufrufer `SecurityTest` (`blf-security`) |

### Umgestuft

Die Zusicherung dieser Fälle bindet mehr als die Logik von `blf-policy`; sie bleiben im Quellsatz, und der Träger nennt
sie in seinem §3:

| Durchstich-Fall | Grund | Träger |
|---|---|---|
| `MutationRightsPostgresTest` „gültiger Befehl schreibt Wert und eingebettete Relation im selben Versuch“ | Schreiben, Wiederholung und Aufträge des Objektbefehls: Engine | `slice-392` |
| `MutationRightsPostgresTest` „Rückschreiben führt den offenen Urheber allein der gelesenen Kante“ | Urheber beim Rückschreiben: Neuberechnung der Engine | `slice-392` |
| `MutationRightsPostgresTest` „Rückschreiben der Erstbestimmung aus der Anlage gibt das Recht am neuen Objekt“ | Rechteprüfung beim Rückschreiben (`RecalculationRightCheck`): Engine | `slice-392` |
| `MutationRightsPostgresTest` „Rückschreiben führt den offenen Urheber allein des gelesenen Endobjekts“ | wie oben | `slice-392` |
| `TenantModelPostgresTest` „ein defekter aktiver Inhalt liefert auditiertes FAILED und keine Modellabwesenheit“ | Integrität des Belegs und Ladeaudit: Katalog | `slice-393` |
| `TenantModelPostgresTest` „Compiler prueft historische Signaturen eines reinen Autorenentwurfs vor der Auswertung“ | Signaturen des Belegs: Katalog | `slice-393` |
| `TenantModelPostgresTest` „ein fremder gespeicherter Nachweis behaelt seinen Ladegrund im Audit“ | Geltungsraum des Belegs und Ladeaudit: Katalog | `slice-393` |
| `TenantModelPostgresTest` „Aktivierungsform wird erst nach Mandant Identitaet und regulaerer Erlaubnis offengelegt“ | Reihenfolge der Prüfung in `activate` und `submit`: Katalog | `slice-393` |
| `TenantPolicyRuleDurchstichTest` „signierte Modellprüffälle halten die registrierte Dezimalgrenze auch in Listen ein“ | Umsetzung des Berichts in den Fehler der Einreichung: Katalog | `slice-393` |
| `TenantPolicyRuleDurchstichTest` „fehlendes und leeres Relationsziel nennen Fachcode Regel und Feldpfad“ | wie oben, mit Text der Meldung | `slice-393` |
| `TenantModelPostgresTest` „kalter Modellkatalog verwendet nach verzögerter Metadatenabfrage nur seine Restfrist“ | Frist über eine gesperrte Tabelle und eine verzögerte Abfrage in PostgreSQL | `slice-389` |
| `TenantPolicyGraphDurchstichTest` „nicht lesbare Relation liefert einen Fehler statt fachlicher Abwesenheit“ | Savepoint des Lesegangs in PostgreSQL und Entscheidung zugleich | `slice-389` |

Summe: 54 + 9 + 4 verlagert, 12 umgestuft, zusammen 79.

**Mutation je Klasse** (eigener Arbeitsbaum des committeten Stands): `OwnAdvantageSourcesTest` und
`OwnAdvantageCommandTest` — Vergleich vorher/nachher im Wächter liefert nie einen Vorteil; `PolicyGraphEdgeTest` —
ruhende Kanten zählen als wirksam; `ProcessRuleDecisionTest` — der Prozess einer Regel wird nicht verglichen;
`TypeQuestionPrecedenceTest` — Verbot vor Erlaubnis bei Typfragen vertauscht bzw. Aufwandsgrenze nicht geprüft;
Nachfolger in `blf-engine` — `update` gibt eingebettete Relationen nicht an den Wächter; Abweisung des Anlegens —
die Abweisung des Wächters wird übergangen bzw. das Audit verliert `rightsChange`; zulässiges Anlegen — die Urheber
bleiben ungeprüft, ohne Planung aus Objekt- und Relationsschreiben fehlt der Auftrag; Auftrag der Relationsbefehle —
`createRelation` bzw. `deleteRelation` meldet die Relation nicht an den Scheduler. Jede Mutation trifft
Produktionscode, den auch der Durchstich-Fall ausführt.

**Benannt statt gebaut:** Ein Unit-Fall für `RecordPrincipalIdentity.identitiesOfActors` mit zweitem Principal
derselben Identität entsteht nicht; die Auflösung über die Verknüpfung des Principals hält der E2E-Fall oben.

**Review-Befunde F-3 bis F-5** (`docs/reviews/2026-12-12-slice-385-review.md`), angenommen ohne Änderung am Code: F-3
— die Wirkung der Abweisung von `create` hält ein neuer Engine-Fall, Tabelle B nennt ihn; F-4 — die Fälle über zweiten
Principal und Dienstprincipal prüfen den Wächter, die Auflösung hält allein der E2E-Fall (siehe oben); F-5 — die
Mutationen „Vorteil bei jeder Bedingungsänderung“ und „gelöschtes Objekt zählt“ bleiben grün, wie schon gegen den
Durchstich.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-383` liegt in `done/`, und seine Tabelle führt Unit-Fälle; kein Slice aus
`wave-011-testabdeckung` oder `wave-004-kern`, der dasselbe Modul ändert, liegt in `in-progress/`. Den Schnitt je Modul
hat `slice-383` gemacht: dieser Slice behält `blf-policy`, `slice-392` bis `slice-395` tragen die übrigen Module. Läuft
neben `slice-384`, `slice-386`, `slice-387`, `slice-388` und den Folge-Slices, soweit die Module verschieden sind.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Gegenstand passt nicht in den Lauf; dann teilt der
  Planner nach Klassen.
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

- **Was hat funktioniert:** 67 Fälle laufen in `make test` von `blf-policy` gegen `GuardWorld` (54 in
  `OwnAdvantageSourcesTest`, 9 in `OwnAdvantageCommandTest`, je einer in `PolicyGraphEdgeTest` und
  `ProcessRuleDecisionTest`, zwei in `TypeQuestionPrecedenceTest`); der Quellsatz `durchstich` hat 237 statt 304 Fälle.
  Die zwölf umgestuften Fälle stehen weiter dort und in §3 ihres Trägers. Kein Hauptcode, kein neuer Fake eines Ports.
- **Was ging anders als geplant:** Die ersten Namen in `OwnAdvantageCommandTest` waren die der Durchstich-Fälle und
  versprachen Audit, Outbox und Auftrag, die allein der Wächter-Fall nicht prüft (F-1); für `create` und für den
  Auftrag der Relationsbefehle hielt danach kein Fall die Wirkung (F-3). Vier Engine-Fälle in
  `ObjectMutationCommandRightsTest` kamen dazu.
- **Abgrenzung „Keine neuen Fälle“ (V-2):** Die vier neuen Engine-Fälle sind Nachfolger von Zusicherungen der
  Durchstich-Fälle, die nach dem Umzug kein Fall hielt; DoD-Zeile 2 verlangt sie, der Ausschluss in §1 meint Fälle
  für die Zeilenabdeckung.
- **Mutationen (V-3):** eigener Arbeitsbaum `open-iam-s385-mut`. Auf `a76adb4bb` (vor `7c091073b`, Namen vor F-1):
  m1 „nie Vorteil“ 47 rot (42 aus A, 5 aus B), m1c „Begünstigter als Handelnder“ 14 rot (12 A, 2 B), m1d „neues
  Objekt zählt“ 1 rot, m1f 3 rot, m2 „ruhende Kante zählt“ `PolicyGraphEdgeTest` rot, m3 „Prozess nicht verglichen“
  `ProcessRuleDecisionTest` rot, m4 „Typfrage vertauscht“ und m4b „Grenze ungeprüft“ je ein Fall von
  `TypeQuestionPrecedenceTest` rot, m5 „eingebettete Relationen fehlen“ „Objektbefehl gibt eingebettete Relationen an
  den Guard“ rot; m1b und m1e grün (F-5). Auf `d1dcf38fa`: m6 und m6b (Abweisung übergangen, ohne `rightsChange`) je
  drei Abweisungsfälle rot, m7 „Urheber ungeprüft“ vier rot, m8 und m8b (Relation ohne Auftrag) und m9 (Anlegen ohne
  Auftrag) die Auftragsfälle rot. Jeder der 67 Fälle und jeder neue Engine-Fall war unter einer Mutation rot; F-1
  benannte die fünf Fälle danach um, ohne ihren Inhalt zu ändern.
- **Doku-Update:** `harness/sensors/durchstich.md`; kein öffentlicher Vertrag berührt.
- **Review:** [Review](../../../reviews/2026-12-12-slice-385-review.md), nicht blockierend. F-1 (MEDIUM, Namen
  versprechen Wirkung) behoben durch Umbenennung und die Engine-Fälle; F-2 (LOW, Helfer ohne Aufrufer im Quellsatz)
  behoben; F-3 (INFO, Abweisung von `create`) geschlossen durch „Abweisung des Anlegens zu eigenen Gunsten hinterlässt
  allein ihr Audit“; F-4 (INFO, Auflösung Principal → Identitäten) angenommen, Träger der E2E-Fall in `slice-389`;
  F-5 (INFO, m1b und m1e grün) angenommen, der Durchstich fing beide ebenso wenig.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-385-verifikation.md), verifiziert. V-1 (INFO):
  Auf dem Zweig `slice-393` gibt slice-393 die sechs Katalog- und Belegfälle aus §3 „Umgestuft“ an
  [slice-402](../in-progress/slice-402-logik-von-betreiberbindung-siegel-und-katalog-aus-dem-durchstich-ziehen.md)
  weiter;
  `slice-402` ist ihr Endträger, sobald dieser Zweig auf `main` liegt. Den Konflikt in den Plänen von slice-392 und
  slice-393 löst, wer als Zweiter merged. V-2 und V-3 oben.
- **Belege mit Commit:** `main` (`ac5cce14a`) ist im Zweig enthalten, kein Merge nötig. Auf `fa55d8864`, nacheinander
  nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a): `make durchstich`
  Exit 0, 237 Fälle, 0 rot, 6 min 2 s; `make durchstich-keycloak` Exit 0, 12 Fälle, 1 min 58 s;
  `make durchstich-ganzer-weg` Exit 0, 1 Fall, 1 min 19 s. Danach `make contract-test` Exit 0 (556 Fälle PASS),
  `make integration-test` Exit 0 (5 Einheiten PASS, vier übernommen, eine Stichprobe), `make stempel-check` Exit 0;
  es nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel, kein Stempel änderte sich. `make gates`
  auf dem Endstand im Commit danach.
- **Risiken aus §6:**
  - Fake weicht vom Adapter ab: **entfallen** für diesen Slice — kein neuer Fake eines Ports; `GuardWorld` ist der
    bestehende Testaufbau des Wächters.
  - Umzug verliert eine Zusicherung: **eingetreten** — Audit, Outbox und Auftrag (F-1, F-3), behoben vor der
    Verifikation.
  - Zeilenabdeckung steigt: **entfallen** — `blf-policy` 95,9 % bei Untergrenze 95 %, `make coverage-check` gibt für
    `blf-policy` keinen Hinweis.
- **Lerneintrag (neuer Sensor, benannt):** Beim Umzug fielen erneut Wirkungen weg (Audit, Outbox, Auftrag), versteckt
  hinter Testnamen, die sie noch versprachen. Gefunden hat es das Review, kein Lauf. Mit dieser Evidence hat
  `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` vier Auftreten und liegt über der Schwelle 3. Die Verkörperung als
  Gate „Umzugsbilanz“ (je verlagertem Fall Quelle, Ziel und Nachfolger jeder Zusicherung gegen den Quellsatz
  gehalten) liegt dem Menschen zur Entscheidung vor; bis dahin hält das Review die Regel.
- **Beobachtungs-Register:** Evidenz `slice-385` zu `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren`
  ([Eintrag](../observations/BEO-ALL/abdeckung-beim-umzug-der-tests-verloren/observation.md)), viertes Auftreten,
  Stand offen bis zur Entscheidung.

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

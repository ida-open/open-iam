# Slice slice-395: Logik der Referenzanwendung aus dem Durchstich ziehen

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

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Fall, den `slice-383` als Unit von `referenzanwendung` führt (9 `@Test` in 5 Klassen), läuft gegen Fakes
in `make test` seines Moduls und nicht mehr im Quellsatz `durchstich`. Der Slice ist ein Folge-Slice von `slice-385` aus
dem Schnitt je Modul in §3 von `slice-383`.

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

- [ ] `referenzanwendung`: Jeder Fall, den `slice-383` als Unit von `referenzanwendung` führt, läuft in `make test`
      seines Moduls gegen Fakes und ist aus dem Quellsatz `durchstich` entfernt; ein Fake eines Ports mit Vertragsfällen
      im Testkit besteht sie (Nr. 1 a)).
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
| `src/test/` der Module, die die Inventur nennt | neu, update | verlagerte Unit-Fälle |
| `referenzanwendung/src/durchstich/` | update, entfernt | verlagerte Fälle verlassen den Quellsatz |
| `stempel/` | update | Stempel der Test-Tasks, die `make gates` schreibt |

- Die Datei-Liste je Modul übernimmt der Lauf aus der Zuordnungstabelle von `slice-383`; Reihenfolge: Core vor Adapter
  vor Referenzanwendung, im Core das Modul mit den meisten Unit-Fällen zuerst.
- Erwartungen kommen aus dem Durchstich-Fall und den Spec-Stellen, die er nennt, nicht aus der Ausgabe eines Laufs des
  Ist-Codes.
- Je Modul ein Commit; ein Modul, dessen Fälle nicht in den Lauf passen, wird zum Folge-Slice (§4).
- Schnitt nach dem Ergebnis zu R-6 in §4, je Fall nach seiner Bindung: allein Kern-Module in den Test-Task von
  `blf-testing`; Komposition oder IAM-Modul neben einem weiteren Modul ohne Port mit Vertragsfällen nach
  `referenzanwendung/src/test/`; Verdrahtung von `Basiskomposition` oder ein gebundenes Double außerhalb von
  `blf-testing` und den IAM-Modulen: E2E, bleibt im Durchstich für `slice-389` und steht mit Grund in §7.
- Übernommen aus `slice-392` (umgestuft von Unit `blf-process`, die Zusicherung bindet `open-iam-access`,
  `blf-engine` und den Prozesskern), aus `ProzessTest`: „die Nachricht von RoleAssignmentChanged v1 ist der DomainEvent
  in Huellform, Zuweisung und Entzug“.
- Übernommen aus `slice-394` (umgestuft von Unit `open-iam-access` bzw. `open-iam-identity`: der Fall bindet neben
  der Logik seines Moduls die Komposition, die Engine oder das andere Modul, nach
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 c) keine Unit des Moduls): `AccessReadDurchstichTest` „Rollen aus Zuweisungssätzen prüfen das halboffene
  Intervall vor dem Arbeiter“, „Vormerkungen stammen aus den Access-Sätzen des Mandanten“, „Owner-Paare bleiben bei
  mehrfacher Zuordnung eindeutig und Ruhen folgt dem Principal“; `AccessSourcesContractDurchstichTest`
  „Verantwortungsquelle hält den ISO-01-Katalog in PostgreSQL“; `PrincipalIdentityDurchstichTest` „fachliche
  Personenanlage schreibt Objekt und Lifecycle einmalig“, „direkte Organisationsanlage wird ohne Fachänderung erfasst“,
  „führende Organisation legt Wurzel nach Berechtigung und mit einmaliger Revision an“, „geführtes Attribut bleibt
  unverändert und die freie Änderung hält die Person des Principals fest“, „Objektlesepfad verwendet die Zuordnung und
  erfasst Abweisungen am Mandanten“, „Lesesicht bindet Typregistratur und listet die registrierte Relation“,
  „anonymisierte Zeile unterscheidet Abweichung fehlendes Ziel und fehlenden Schlüssel“. Die beiden ersten halten
  zugleich den Weg der Rollen- und der Vormerkungsquelle über die Komposition und PostgreSQL, die die Kataloge in
  `open-iam-access` nicht prüfen, und die Zustandsfilter beider Quellen (`ENDED` der Rollen; `valid_to` und
  `state == SCHEDULED` der Vormerkungen), die die Kataloge nicht anlegen; die Filter halten in `make test` zusätzlich
  zwei Fälle von `AccessSourcesContractTest`. Die Fälle lesen die Tabellen von `open-iam-identity`; deren
  Schemaressource lädt das Double erst mit
  [slice-406](../done/slice-406-einzelsatz-tabellen-im-satzspeicher-und-faelle-von-identity.md).
- Zu klären, aus der Verifikation von slice-404: `blf_record_values` in
  `referenzanwendung/src/durchstich/resources/META-INF/open-iam/schema/durchstich-record-values.yaml` deklariert einen
  Index über `json` ohne `type: equality`. Das gebundene Double des `RecordStore` weist diese Form beim Laden ab
  (`SPEC-446` Nr. 3 f)), und die Spec nennt für den Adapter keine Ordnung von `json` in einem solchen Index. Zieht ein
  Fall mit dieser Deklaration in eine Unit-Stufe, entscheidet dieser Slice über die Deklaration oder geht an den
  Architect. Dieselbe Datei führt `tenant_id` in allen sechs Tabellen ohne `max_length: 64` und verletzt damit
  `SPEC-256` Nr. 11; das Double weist sie schon daran ab (Prüfung des Architects in §4 von
  [slice-406](../done/slice-406-einzelsatz-tabellen-im-satzspeicher-und-faelle-von-identity.md)).
- Übernommen aus `slice-402`, nach
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 c) keine Unit eines Kern-Moduls (Katalog mit Compiler, Policy, Objektport oder Engine), oder sie prüfen die
  Verdrahtung in `Basiskomposition`, die sich ohne PostgreSQL nicht bauen lässt. Die Fälle stehen mit voller Prüfung
  im Durchstich, bis dieser Slice sie umzieht:

  | Fall | gebunden |
  |---|---|
  | `TenantModelPostgresTest` „ein defekter aktiver Inhalt liefert auditiertes FAILED und keine Modellabwesenheit“ | Modellkatalog, Compiler, Objektport |
  | `TenantModelPostgresTest` „Compiler prueft historische Signaturen eines reinen Autorenentwurfs vor der Auswertung“ | Modellkatalog, Compiler, `app.policy.check` (`blf-policy`) |
  | `TenantModelPostgresTest` „ein fremder gespeicherter Nachweis behaelt seinen Ladegrund im Audit“ | Modellkatalog, `app.policy.decide` (`blf-policy`), Objektport, Audit der Komposition |
  | `TenantModelPostgresTest` „Aktivierungsform wird erst nach Mandant Identitaet und regulaerer Erlaubnis offengelegt“ | Modellkatalog, Policy |
  | `TenantPolicyRuleDurchstichTest` „signierte Modellprüffälle halten die registrierte Dezimalgrenze auch in Listen ein“ | Katalog, `blf-policy`, Engine |
  | `TenantPolicyRuleDurchstichTest` „fehlendes und leeres Relationsziel nennen Fachcode Regel und Feldpfad“ | Katalog, `blf-policy`, Engine |
  | `NeuberechnungTest` „ein fehlerhaftes Paket wird abgewiesen, nichts wird gespeichert, die Abweisung steht in der Kette“ | `Basiskomposition`: Katalog und Engine; nach der Abweisung legt ein Objekt keinen Neuberechnungsauftrag an |
  | `NeuberechnungTest` „ohne Freigabe und mit fremden Schluesseln wird kein Paket aktiv, die Abweisungen stehen in der Kette“ | `Basiskomposition`: Katalog und Engine; nach der Abweisung legt ein Objekt keinen Neuberechnungsauftrag an |
  | `TenantAllowlistPostgresTest` „Mandanten gesperrt, geloescht und getrennt“ | `Basiskomposition`: `TenantAllowlist` mit `initialized::get`; nach `close()` ist `allowlistPort` `NOT_INITIALIZED` |
  | `TenantAllowlistPostgresTest` „Gemischter Altbeleg laedt nach Rotation mit operatorgebundenen Altschluesseln“ | `Basiskomposition`: Parameter `allowlist` als Altschlüssel des Katalogs |
- Übernommen aus `slice-403`, nach
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 c) keine Unit der Engine (Modellkatalog und `blf-policy`), dazu die Verdrahtung in `BlfModelComposition`. Die
  Fälle stehen mit voller Prüfung im Durchstich, bis dieser Slice sie umzieht:

  | Fall | gebunden |
  |---|---|
  | `ModelRecalculationPostgresTest` „signiertes Modell mit Schreibrecht fuehrt rechtewirksame Eingabe nicht ohne Vorschau aus“ | Modellkatalog, Schreibrecht des Modells aus `blf-policy`, Sperrfolge der SQL-Anweisungen der Abweisung (Rechtezähler `SHARED` vor dem Kettenkopf) |
  | `ModelRecalculationPostgresTest` „fehlendes Modell und nachgewiesener Ladefehler haben getrennte Wiederholungswege“ | Integritätsprüfung der Quittung im Modellkatalog, Rechtequelle der Komposition (`POLICY_UNAVAILABLE` ohne Modell), Audit der Komposition |

- Ebenfalls aus `slice-403`: Drei Fälle laufen dort als Unit-Fall in `blf-testing` und prüfen im Durchstich die
  Verdrahtung in `Basiskomposition`, die kein anderer Fall hält. Sie stehen mit voller Prüfung im Durchstich, bis dieser
  Slice die Verdrahtung anders hält:

  | Fall | Verdrahtung |
  |---|---|
  | `RecalculationCatchupDurchstichTest` „Nachholen bindet abgelaufene und entfernte Änderungen in begrenzten Gruppen“ | Frist aus `eventRetentionDays` an `RecalculationCatchup` |
  | `RecalculationCatchupDurchstichTest` „gesperrter Mandant ruht und ein fälliger Rest wird angezeigt“ | Gruppengröße aus `eventCausesCleanupBatchSize` an `RecalculationCatchup` |
  | `ProzessTest` „der Prozessport zeigt nur freigegebene Objektkennungen und bindet seinen Cursor an die Filter“ | kein Audit beim Lesen über `processQueries` mit dem Autorisierungsschritt und den Grants der Komposition |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-383` liegt in `done/`; kein Slice aus `wave-011-testabdeckung` oder
`wave-004-kern`, der dasselbe Modul ändert, liegt in `in-progress/`. Dazu hat der Architect R-6 a) bis c) aus §3 von
`slice-383` beantwortet: was `SPEC-542` Anm. 10 Nr. 1 für einen Test mehrerer Module ohne Testumgebung, für einen Test
zweier Adapter ohne Core und für ein Werkzeug der Referenzanwendung gegen PostgreSQL ohne Core sagt. Läuft neben
`slice-384`, `slice-385`, `slice-386`, `slice-387`, `slice-388` und den übrigen Folge-Slices, soweit die Module
verschieden sind. Für die aus `slice-394` übernommenen Fälle, die Tabellen von `open-iam-identity` lesen, liegt
[slice-406](../done/slice-406-einzelsatz-tabellen-im-satzspeicher-und-faelle-von-identity.md) in `done/`.

**Ergebnis der Prüfung (Architect, 2026-12-12): aus Spec und ADRs ableitbar, keine Folge-ADR, keine Präzisierung der
Spezifikation.** Grundlage ist `SPEC-542` Anm. 10 Nr. 1 nach
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1: Jeder Test gehört genau einer Stufe an, und sie
folgt aus dem, was er bindet. a) ist ohne Testumgebung; b) ist genau ein Adapter gegen sein System ohne Komposition, und
Nr. 2 lässt die Konfiguration mit `:referenzanwendung`, einem Projekt des Core oder einem zweiten Adapter im Klassenpfad
scheitern. Was mit Testumgebung weder a) noch b) ist, ist E2E; so schließt Nr. 1 c) selbst („weder a) noch b) und damit
E2E“).

- **R-6 a), mehrere Module ohne Testumgebung: Unit.** Ohne System ist es nicht b), ohne Testumgebung nicht c). „Gegen
  Fakes“ gilt für Ports und Systeme: Ein Port mit Vertragsfällen im Testkit läuft gegen sein gebundenes Double, echte
  Klassen der gebundenen Module sind zulässig. Den Ort lassen Nr. 1 a) (letzter Satz) und
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 c) offen; er folgt aus den zulässigen Kanten, als Test-Task von `make test`, der alle gebundenen Module sieht:
  - Allein Module unter `blf/core/`: der Test-Task von `blf-testing`. Er bindet jedes Kern-Modul ein und sieht die
    gebundenen Doubles.
  - Mit der Komposition oder mit einem IAM-Modul neben einem weiteren Modul: der Test-Task von `referenzanwendung`
    (`referenzanwendung/src/test/`, gestempelt). Die gebundenen Doubles erreicht er nicht: `SPEC-061` lässt die Kante
    auf die Test-Fixtures von `blf-testing` allein den vier IAM-Modulen der Anwendungsschicht zu. Dort ist ein Fall
    Unit, wenn er keinen Port mit Vertragsfällen im Testkit braucht, etwa die Prüfungen von Konfiguration und
    Installationswerten unter `U ref`.
  - `Basiskomposition` baut ihre Adapter selbst über JDBC (`PostgresUnitOfWork`, `PostgresRecordStore` und weitere);
    ohne PostgreSQL entsteht sie nicht, und eine Naht dafür ist ein Umbau des Hauptcodes (§1). Ein Fall, dessen
    Zusicherung die Verdrahtung in `Basiskomposition` ist, bindet Core, Persistenzadapter und PostgreSQL: **E2E** nach
    Nr. 1 c). Er bleibt im Quellsatz `durchstich`, den Nr. 9 für E2E offenhält, fährt an der Closure nach
    [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) mit und gehört zu
    `slice-389`.
- **R-6 b), zwei Adapter ohne Core gegen eine Testumgebung: E2E**, wenn die Zusicherung beide bindet. Wegen der
  Testumgebung ist es nicht a), wegen des zweiten Adapters nicht b). Ist der zweite nur Startbedingung der Komposition
  (Kante 5 in §3 von `slice-383`), entfällt er mit ihr: Die Integration des genannten Adapters lädt keine Komposition.
  Im Bestand bindet kein Fall zwei Adapter.
- **R-6 c), Werkzeug der Referenzanwendung gegen PostgreSQL ohne Core: E2E.** Wegen der Testumgebung ist es nicht a);
  das Werkzeug liegt in `referenzanwendung/src/main/`, und Nr. 2 lässt `:referenzanwendung` im Klassenpfad der
  Integration scheitern, also nicht b). Dazu passt Nr. 7: Jede Datei unter `referenzanwendung/` löst die E2E aus, eine
  Änderung am Werkzeug fährt die Targets, die es prüfen. Integration wird ein solcher Fall erst, wenn die Logik in das
  Adapter-Projekt zieht wie beim Upgrade des Berechnungsstands; das ist nicht Gegenstand dieses Slice. Die sechs Fälle
  der Upgrade-Werkzeuge aus `slice-383` gehören zu `slice-389`.

Akzeptierte Negative:

- Der Wortlaut von Nr. 1 c) nennt allein „Core und mindestens ein Adapter“; b) und c) oben folgen aus der
  Geschlossenheit der Stufen, nicht aus einem eigenen Satz. Die Spezifikation bleibt so, weil kein Fall im Bestand zwei
  Adapter bindet, die Werkzeuge an Nr. 2 eindeutig scheitern und die Zuordnung darüber hinaus das Review hält
  (Nr. 11). Eine Präzisierung mit eigener ADR wird fällig, wenn eine solche Zuordnung bestritten wird.
- Ein Fall, dessen Zusicherung Logik eines IAM-Moduls mit einem weiteren Modul ist und ein gebundenes Double braucht,
  hat in `make test` keinen Ort. Er bleibt im Durchstich und ist dort nach seiner Bindung E2E. Ein Ort mit Doubles im
  Test-Task von `referenzanwendung` lockert `SPEC-061` und braucht nach `AGENTS.md` §3.6 eine ADR; sie wird fällig,
  wenn ein Slice einen solchen Fall in `make test` braucht.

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

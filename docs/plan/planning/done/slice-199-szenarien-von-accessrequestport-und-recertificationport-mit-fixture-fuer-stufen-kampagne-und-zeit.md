# Slice slice-199: Szenarien von `AccessRequestPort` und `RecertificationPort`, mit Fixture für Stufen, Kampagne, Zeit

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung);
[LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung);
[LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod);
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-310` · `SPEC-312` · `SPEC-412` · `SPEC-314` · `SPEC-348` · `SPEC-443` ·
`SPEC-315` · `SPEC-299` · `SPEC-181`

**Verantwortlich:** Codex (Zweig `slice-199`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die zwei Use-Case-Ports der Governance, die `slice-194` nicht baut — `AccessRequestPort` und
`RecertificationPort` aus `slice-143` —, führen Contract-Szenarien in `open-iam-testing`, die gegen ein
vertragskonformes Testdouble laufen und unter eingespielter Verletzung rot werden; `SPEC-299` Nr. 2 b) verlangt sie je
Driving Port. Die Fixture führt dafür zwei Mittel, die `AccessFixture` und `GovernanceFixture` (`slice-194`) nicht
herstellen: die Uhr (`FixtureClock.setNow`, `SPEC-299` Nr. 2 d) (2) c)) und die Erlaubnis der Policy für einen
Prüfenden, der nicht aufruft (`FixtureRights.allow`, `SPEC-312` Nr. 2 c)). Rollen mit Genehmigungsstufen, `owners`,
`approvers`, Vorgesetzte, Zuweisungen und Zugriffe stellen `AccessFixture` und `GovernanceFixture` schon her, Kampagnen
und Positionen die Ports selbst (`create`, `start`): die Fixture führt allein, was kein Port bietet (`SPEC-299` Nr. 2
d) (1)).

Quelle: Plan `slice-194` §1 und §3 „Benannt statt gebaut“ (dort: ein Folge-Slice je Port, den der Planner anlegt; er
ist hier vorgezogen, damit die Zusage `SPEC-299` Nr. 2 b) für beide Ports einen Träger hat, bevor `slice-194` schließt).
Die Szenarien folgen dem Muster von `slice-178` und `slice-194` (Fixture-Kennung `<KÜRZEL>-SC-nn`, `portId` je Port,
Katalog der Verletzungen je Zusage); Kürzel und `portId` setzt der Implementer wie dort, Kennungen und Formen, die die
Spezifikation nicht festlegt, nennt er als Lücke an den Architect statt sie zu wählen.

**Form des Aufbaus:** `SPEC-299` Nr. 2 d) (1) bis (4) legt sie fest (Teil-Interfaces je Art der Mittel, `FixtureClock`,
`FixtureRights`; `AccessFixture` hält höchstens zehn eigene Funktionen, `SPEC-181` erlaubt elf je Interface); die
Entscheidung dazu ist [ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md)
(`Proposed`). Dieser Slice setzt sie um und wählt keine zweite Form; fällt die ADR, ist die Fixture nachzuziehen (§6).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Signaturen und Typen der Ports — `slice-143`; der Slice startet erst, wenn sie in `done/` liegen.
- Die Form des Aufbaus für einen Driving Adapter (`SPEC-299` Nr. 2 d)) — sie ist eine Änderung der Spezifikation und
  gehört dem Architect; dieser Slice folgt ihr.
- Die Szenarien von `DeputyPort`, `SodExceptionPort` und `AccessReportPort` und die Grundform von `GovernanceFixture` —
  `slice-194`; dieser Slice erweitert sie und ändert die Form von Liefer-Punkt 1 dort nicht.
- Die Architect-Fragen der drei Ports aus `slice-194` §3 — `slice-200`; kein Szenario hier setzt eine Antwort voraus.
- Szenarien, die die Fixture nicht herstellt: Vertretung, Audit, Ereignisse, `FixtureReads` und `FixtureTenants` (§3
  „Benannt statt gebaut“).
- Die Szenarien der Zeitsteuerung, des Lebenszyklus, des Audits und der Ereignisse für Vertretung, Ausnahme und
  Bericht (`slice-194` §3 „Zu den gebauten Ports“) — `slice-201`; die Uhr der Fixture steht ihm zur Verfügung, dieser
  Slice nutzt sie allein für die Fristen von Anfrage und Kampagne an `decide`.
- Die Szenarien von `RoleCatalogPort`, `RoleAssignmentPort`, `AccessOfferPort` und `AccessGrantPort` — `slice-178`,
  Lücken `slice-197`; die von `ProvisioningOrderPort`, `InventoryPort`, `TargetAdoptionPort` und `TargetMappingPort` —
  `slice-195`.
- Ausführung der genehmigten Anfrage und Wirkung von Austritt, Sperre und Wechsel der Vorgesetzten auf Zustimmungen
  (`SPEC-310` Nr. 6, 9; `SPEC-312` Nr. 5) sowie die Fehlercodes, die `ErrorCode` nicht führt — `wave-005-iam`; die
  Doubles führen keine Umsetzung, ein Szenario nennt nur Codes, die `ErrorCode` führt, und was ein Double ohne
  Umsetzung nicht tragen kann, steht im Teil-Vermerk des Berichts mit diesem Träger.
- Signaturstand und Vollständigkeit von `make contract-test` gegen die Portliste — `slice-147`.

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als
einer mit vier erfundenen; die vier Klassen sind ein Suchraster, keine
Ausfüll-Liste. Suchreihenfolge: Was übernimmt ein **Folge-Slice** (mit
Kennung — und die Kennung muss den Punkt auch annehmen)? Was bleibt als
**Bestand** bewusst stehen (mit Begründung)? Was wäre ein **anderer Vorgang**?
Welche **Schicht** rührt der Slice nicht an?

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt:
Wer später etwas mitnimmt, das hier ausgeschlossen war, hat den Plan
**geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Fixture: `FixtureClock` (`setNow`) und `FixtureRights` (`allow`) als Teil-Interfaces der Fixture; `AccessFixture`
      und `GovernanceFixture` führen sie in der Vereinigung, ohne die Form der Szenarien aus `slice-178` und `slice-194`
      zu ändern; deren Szenarien bleiben grün und ihr Katalog der Verletzungen gleich.
      `FixtureRights.allow(actor, action, on)` bindet die Erlaubnis an das Ziel nach `SPEC-299` Nr. 2 d) (2) f).
- [x] Anfrage: `AccessRequestPort` führt die Szenarien `ARQ-SC-nn` (portId `access-request`) für `submit`, `decide`,
      `withdraw`, `get` und `list` (Tabelle in §3), grün gegen ein vertragskonformes Testdouble und rot gegen eines mit
      Verletzung (je Szenario mindestens eine, die es und die Szenarien färbt, die dieselbe Zusage oder denselben Aufbau
      prüfen); was ein Szenario nicht prüft, steht als Teil-Vermerk im Bericht.
- [x] Rezertifizierung: ebenso `REC-SC-nn` (portId `recertification`) für `create`, `start` ohne `autoRevoke`, `decide`,
      `get` und `report`.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update: die Zeile von `make contract-test` in `harness/README.md` und `docs/developer/bauen-und-testen.md`
      nennen die Szenarien ohne Zahl (`AGENTS.md` §4).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `SPEC-299` Nr. 2 d) (2) f) und [ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) Nr. 3 | update | Zielbindung der Fixture-Erlaubnis für den Kampagnenvorschlag |
| `FixtureClock.kt`, `FixtureRights.kt` in `iam/testing/open-iam-testing/src/main` | neu | Teil-Interfaces für die Uhr (`setNow`) und die ressourcengebundene Erlaubnis der Policy für einen Prüfenden (`allow`) |
| `AccessFixture.kt`, `GovernanceFixture.kt` | update | `AccessFixture` erbt `FixtureClock`, `GovernanceFixture` erbt `FixtureRights`; keine eigene Funktion kommt hinzu |
| `AccessRequestContract.kt`, `SubmitScenarios.kt`, `DecideScenarios.kt`, `FourEyesScenarios.kt`, `WithdrawScenarios.kt`, `ReadScenarios.kt`, `CommandScenarios.kt` | neu | Szenarien `ARQ-SC-01` bis `-09` mit Aufbau, Ablauf und Hilfen von `AccessRequestPort` |
| `RecertificationContract.kt`, `CreateScenarios.kt`, `StartScenarios.kt`, `DecideCampaignScenarios.kt`, `ReportScenarios.kt`, `CampaignCommandScenarios.kt` | neu | Szenarien `REC-SC-01` bis `-07` mit Aufbau, Ablauf und Hilfen von `RecertificationPort` |
| `MemoryAccessRequests.kt`, `RequestDefects.kt`, `MemoryRecertifications.kt`, `CampaignDefects.kt` in `src/test` | neu | Doubles der zwei Ports und ihre Verletzungen |
| `MemoryAccessWorld.kt`, `MemoryGovernanceWorld.kt` | update | setzbare Uhr (`setNow`, `reset` stellt `FIXED_NOW`), Erlaubnisse nach `allow` |
| `ApprovalCatalog.kt`, `MemoryContracts.kt`, `ViolationTests.kt`, `ContractGateTest.kt` | neu, update | Katalog der Verletzungen je Port, Aufbau je Port, Mengengleichheit der roten Szenarien, Kennungen und Teil-Vermerke im Bericht |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Zeile von `make contract-test` nennt die zwei Ports und ihre Teil-Vermerke ohne Zahl (`AGENTS.md` §4) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Liefer-Punkte dieses Laufs.** (1) Fixture: `FixtureClock`, `FixtureRights`, (2) Szenarien `AccessRequestPort`,
(3) Szenarien `RecertificationPort`; Punkt 1 geht den beiden anderen voraus, Punkt 2 und 3 teilen die Uhr, aber keinen
Zustand der Doubles. Alle Szenarien ziehen die Hilfen von `slice-178` und `slice-194`; keine zweite Form.

**Gelesen wurden** (ohne Änderung): `SPEC-308` Nr. 1 (Stufen und Zahl der Zustimmungen), `SPEC-323`
(`ACCESS_REQUEST_PERIOD`, 14 Tage) und `SPEC-181` (Breite einer Schnittstelle).

**Review-Nacharbeit.** Die Kampagnensicht vergleicht den Prüferkreis als Multimenge.
Die Wiederholungen von `decide` zeichnen wenige Sekunden vor der jeweiligen Frist auf.
Damit bleibt der Aufruf nach Fristablauf innerhalb der zulässigen Mindestaufbewahrung von einem Tag. Für `REC-SC-07`
und `ARQ-SC-09` kommt die erneute Bedingung für die entscheidende Handlung hinzu. `ARQ-SC-04` prüft die Zustimmung
nach dem Ende der zu entziehenden Rollenzuweisung und liest den unveränderten Antrag. Der Fall prüft außerdem den
Duplikatschutz im offenen Zustand `APPROVED`. `ARQ-SC-08` beobachtet die Listenberechtigung benannter Genehmigender bei
Stufen- und Zustandswechseln.
`REC-SC-04` liest den Rollenumfang einer nachfolgenden Kampagne. `REC-SC-06` unterscheidet Kampagne und Bericht
für `recertification.approve` und weist Cursor ohne Fortschritt ab. Die Mutationskataloge halten die rote Fallmenge.
`REC-SC-02` prüft den vollständigen Prüferkreis einschließlich Reihenfolgeunabhängigkeit, Häufigkeit und Ruhezustand.
Die Mandant-B-Proben geben keine Identitätsbehauptung aus A mit.
Bei `decide` prüft die Wiederholung zugeordnete Identität und Aktivität vor dem Inhaltsvergleich. Die Bedingung für die
entscheidende Handlung bleibt hinter dem Inhaltsvergleich und der Berechtigung. Der Bericht weist auch Positionen ab,
die mit einem anderen Cursor wiederkehren. Die Zustimmung zu `REVOKE` behandelt `validTo = now` als Ende der
Zuweisung, bevor die Zeitsteuerung läuft.

**Szenarien — Themen je Port** (Quelle je Zeile; der Teil-Vermerk des Berichts nennt, was ein Szenario nicht prüft):

| Fall | Thema | Quelle |
|---|---|---|
| `ARQ-SC-01` | `submit`: Datensatz, `dueAt` = `requestedAt` + 14 Tage mit gesetzter Uhr, `get` danach | `SPEC-310` Nr. 1, 3, `SPEC-315` Nr. 7 |
| `ARQ-SC-02` | `submit`: `access.request.self` bzw. `.other` nach der Identität des Principals, Berechtigung vor Existenz, Mandant B | `SPEC-310` Nr. 3, `SPEC-126` |
| `ARQ-SC-03` | `submit`: Begründung 1 und 2000 Zeichen, Gültigkeit bei `REVOKE`, Zuweisbarkeit, bestehende Zuweisung, `MANAGER_MISSING`, höchstens eine offene Anfrage je Identität, Rolle und Art | `SPEC-310` Nr. 2 b), Nr. 3 a) bis c) |
| `ARQ-SC-04` | `decide`: Stufen nacheinander (`OWNERS`, `NAMED`, `MANAGER`), `APPROVE` ohne letzte Zustimmung bleibt `REQUESTED`, letzte setzt `APPROVED`, `REJECT` je Stufe, nur die offene Stufe | `SPEC-310` Nr. 2, 4 a), d), f) |
| `ARQ-SC-05` | `decide`: Berechtigung vor Existenz vor Version vor Zustand und Frist (Uhr auf `dueAt` und eine Sekunde davor) vor Bedingung; Vertretung ohne Festlegung | `SPEC-310` Nr. 4, `SPEC-412` Nr. 6 a), `SPEC-348` Nr. 2 |
| `ARQ-SC-06` | `decide`: Vier-Augen-Regel (Antragsteller, Person des Antragstellers, Begünstigter, frühere Zustimmende, zweite Stufe derselben Person) | `SPEC-310` Nr. 4 c), f) (3), `SPEC-348` Nr. 5, 6 |
| `ARQ-SC-07` | `withdraw`: allein der Antragsteller (Principal, nicht Person, nicht anderer `issuer`), Zustand `REQUESTED`, Version | `SPEC-310` Nr. 5, `SPEC-009` |
| `ARQ-SC-08` | `get` und `list`: Leser nach Nr. 7 a) bis d), Berechtigung vor Existenz, Mandant B, aufsteigend nach `requestId` (vorzeichenlose Bytefolge), `limit`, Cursor | `SPEC-310` Nr. 7, `SPEC-314` Nr. 8 e) |
| `ARQ-SC-09` | `commandId` von `submit`, `decide`, `withdraw` | `SPEC-443` Nr. 1 bis 4 |
| `REC-SC-01` | `create`: `recertification.manage`, Datensatz in `DRAFT`, `get` danach | `SPEC-312` Nr. 1, 2, 9 |
| `REC-SC-02` | `create`: genau eine Liste, nicht leer, Objekte vorhanden, Prüfende (ohne Doppelte, mit Identität, Erlaubnis der Policy für den konkreten Vorschlag), `deadline` in der Zukunft, Selbstbenennung, Dienstidentität als Prüfender | `SPEC-312` Nr. 2 a), c), d), `SPEC-299` Nr. 2 d) (2) f) |
| `REC-SC-03` | `start` ohne `autoRevoke`: `DRAFT` nach `RUNNING`, Position `OPEN` je Zuweisung des Umfangs (`roleIds`, `identityIds`, `offerIds`), ohne Position `CLOSED`, später entstehende gehören nicht dazu, `deadline` | `SPEC-312` Nr. 2 b) |
| `REC-SC-04` | `decide`: wer entscheidet (Prüfende mit Erlaubnis, sonst `ACCESS_DENIED`), `CONFIRM` und `REVOKE`, Wirkung auf die Zuweisung, Position und Version, Vertretung ohne Festlegung | `SPEC-312` Nr. 3, `SPEC-412` Nr. 6 a) |
| `REC-SC-05` | `decide`: Prüfreihenfolge (Berechtigung, Existenz, Version der Position, Zustand und Frist der Kampagne, Status der Position, Bedingung, eigene Zuweisung) | `SPEC-312` Nr. 3 a), c) |
| `REC-SC-06` | `get` und `report`: Leser nach Nr. 6, allein `get` mit `recertification.approve`, Berechtigung vor Existenz, Mandant B, Positionen aufsteigend nach `assignmentId`, `limit`, Cursor | `SPEC-312` Nr. 6, 9, `SPEC-314` Nr. 8 a), e) |
| `REC-SC-07` | `commandId` von `create`, `start`, `decide` | `SPEC-443` Nr. 1 bis 4 |

**Gebaut** (Träger: dieser Slice): die Fixture-Mittel Uhr und Erlaubnis; Szenarien und Doubles der Operationen
`AccessRequestPort.submit`, `.decide`, `.withdraw`, `.get`, `.list` und `RecertificationPort.create`, `.start` (ohne
`autoRevoke`), `.decide`, `.get`, `.report`; je Zusage der Tabelle ein Fall und mindestens eine Verletzung im Katalog.
`REC-SC-02` richtet für denselben Principal und dieselbe Aktion die Erlaubnis für einen von zwei gültigen
Kampagnenvorschlägen ein. Die Vorschläge unterscheiden sich in einer weiteren sichtbaren Prüfer-Verknüpfung. Die
jeweils weiteren Prüfenden sind für ihren Vorschlag erlaubt. Der erste Vorschlag gelingt, der zweite wird abgewiesen.
Der Fall färbt die Verletzung, welche die Zielbindung der Erlaubnis übergeht.

**Benannt statt gebaut** (Träger und Startbedingungen stehen in den verlinkten Folge-Slices):

- `AccessRequestPort.catalog`, `.catalogTargets`, `.previewBundle`, `.submitBundle`, `.withdrawBundle` und Anfragen auf
  einzelne Objekte (`offerId` mit `targetId`) — `SPEC-413`, `SPEC-425`, `SPEC-436`; das Double wirft für sie
  `UnsupportedOperationException`.
  [`slice-229`](../open/slice-229-vertragsfaelle-anfragekatalog-zielobjekte-und-sammelanfragen.md).
- `RecertificationPort.previewStart`, `.decideStart`, `.withdrawStart` und `start` mit `autoRevoke` (Zustand `PENDING`,
  Zustimmung einer zweiten Person) — `SPEC-312` Nr. 7; ebenso `UnsupportedOperationException`.
  [`slice-230`](../open/slice-230-vertragsfaelle-zweite-person-beim-kampagnenstart.md).
- Entscheidung in Vertretung mit wirksamer Vertretung (`SPEC-412` Nr. 6 b) bis g)); die Fixture stellt keine Vertretung
  her, der Slice prüft allein, dass `representedIdentityId` ohne wirksame Vertretung `ACCESS_DENIED` ist.
  [`slice-231`](../open/slice-231-vertragsfaelle-wirksame-vertretung-bei-anfrage-und-rezertifizierung.md).
- Zeitsteuerung der Fristen (`IamBackgroundWorkPort.runDue` mit `GOVERNANCE_DUE`: Verfall der Anfrage, Fristende der
  Kampagne, `OVERDUE`, `ESCALATED`, `LAPSED`, Entscheidung des Security Officers) — die Szenarien prüfen die Frist
  allein an `decide`, das sie „ohne den Lauf der Zeitsteuerung“ wirken lässt (`SPEC-310` Nr. 4). Das Double trägt
  keinen Lauf.
  [`slice-232`](../open/slice-232-vertragsfaelle-governance-fristen-mit-hintergrundarbeit.md).
- Ausführung der genehmigten Anfrage (`EXECUTED`, `FAILED`, `SPEC-310` Nr. 6), Entfall von Zustimmungen (Nr. 9),
  Funktionstrennung bei Antrag und Zustimmung (`SPEC-311`), Anträge der Verarbeitung (`REQUEST_ASSIGNMENT`),
  Mandantensperre und Restore (`SPEC-312` Nr. 8), Audit und Ereignisse beider Ports — Umsetzung `wave-005-iam`; die
  Szenarien beobachten Audit, Ereignisse und das Lesen von Outbox über `FixtureReads`.
  `slice-201` trägt die Mittel für Vertretung, Ausnahme und Bericht.
  [`slice-233`](../open/slice-233-vertragsfaelle-ausfuehrung-lebenszyklus-funktionstrennung-und-nachweise.md).
- Nicht prüfbar mit den gebauten Mitteln, daher keine Verletzung im Katalog: Der Zustand der Kampagne `PENDING` und
  `ESCALATED` (ohne `autoRevoke` und Zeitsteuerung nicht erreichbar) und die Prüfung „Zustand der Kampagne außer der
  Frist“ an `decide` — eine solche Verletzung färbt kein Szenario; `decide` an einer `CLOSED` Kampagne endet an der
  Position (`RECERTIFICATION_ITEM_DECIDED`) wie an dem Zustand.
  [`slice-230`](../open/slice-230-vertragsfaelle-zweite-person-beim-kampagnenstart.md) und
  [`slice-232`](../open/slice-232-vertragsfaelle-governance-fristen-mit-hintergrundarbeit.md).
- `FixtureTenants` (`forTenant(B)`): kein Fall dieses Slice stellt Zustand im Mandanten B her; Mandant B prüft je
  Operation den Aufruf mit einem Kontext des Mandanten B gegen Zustand des Mandanten A.
  [`slice-233`](../open/slice-233-vertragsfaelle-ausfuehrung-lebenszyklus-funktionstrennung-und-nachweise.md).

**Gegenbeispiele je Feld:** Je Eingabe mit Grenze (Begründung 1 und 2000 Zeichen, `dueAt`, `deadline`, Zahl der
Zustimmungen je Stufe, `limit`) ein Fall auf der Grenze und einer einen Schritt darüber bzw. darunter, je Fall eine
Verletzung im Katalog; je Operation mit Berechtigung ein Fall ohne sie mit unbekannter Kennung (Berechtigung vor
Existenz), je Operation ein Fall mit Kontext des Mandanten B, je Zustand (`REQUESTED`, `APPROVED`, `REJECTED`,
`WITHDRAWN`, `DRAFT`, `RUNNING`, `CLOSED`) ein Fall, wo das Double ihn erreicht.

**Architect-Fragen** (offene Fragen erhalten einen Träger zur Closure, Trigger: Entscheidung des Architect):

1. **Geklärt.** `SPEC-299` Nr. 2 d) (2) f) und
   [ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) Nr. 3 tragen
   `FixtureRights.allow(actor, action, on)`. `ResourceRef` führt Objekt, Relation und den Policy-Vorschlag
   `CampaignProposal`. Die Erlaubnis für die Frage nach `SPEC-312` Nr. 2 c) gilt für die vorgesehenen
   Prüfer-Verknüpfungen des konkreten Vorschlags.
2. `SPEC-310` Nr. 4 a) und `SPEC-312` Nr. 3: Wo die Bestimmung für die offene Stufe bzw. die Benennung in `reviewers`
   in der Prüfreihenfolge steht (nach Existenz, aber vor oder nach Version, Zustand, Bedingung, Vier-Augen-Regel); die
   Szenarien stellen sie so, dass alle übrigen Prüfungen bestehen.
3. `SPEC-310` Nr. 3 a): Reihenfolge von „Eingaben“ und „Existenz von Identität und Rolle“.
4. `SPEC-310` Nr. 5: Prüfreihenfolge der Rücknahme (Existenz, Version, Zustand, Antragsteller); Nr. 5 nennt keine.
5. **Geklärt.** `SPEC-312` Nr. 6 und `SPEC-314` Nr. 8 a) erlauben mit `recertification.approve` allein `get` der
   Kampagne ohne Positionen. `report` verlangt eine Berichtsberechtigung. `REC-SC-06` prüft beides.
6. `SPEC-312` Nr. 2: Prüfreihenfolge von `create` (Berechtigung, Eingaben nach a), Selbstbenennung, Dienstidentität,
   Policy) ist nur ab a) festgelegt; die Reihenfolge von `recertification.manage` zu a) und von `start` (Version,
   Zustand,   `deadline`) nennt die Spezifikation nicht, ebenso nicht den Code von `start` bei verstrichener `deadline`.
7. `SPEC-310` Nr. 4 d): Wo `REJECT` ohne `reason` (`ACCESS_REQUEST_INVALID`) in der Prüfreihenfolge steht, bleibt offen.
   Nr. 4 c) beschränkt die Regel früherer Zustimmender auf weitere Zustimmungen. `ARQ-SC-06` prüft die Ablehnung.
8. **Geklärt.** Der allgemeine Code `OBJECT_VERSION_CONFLICT` nach `SPEC-009` gilt bei veralteter erwarteter Version
   auch für `decide` und `withdraw` (`SPEC-314` Nr. 8). Die übrige Prüfreihenfolge von `withdraw` bleibt Frage 4.

Die offenen Festlegungen aus den Fragen 2, 3, 4, 6 und 7 trägt
[`slice-234`](../open/slice-234-pruefreihenfolge-und-abweisungen-von-anfrage-und-rezertifizierung-festlegen.md).

**Mutationsprobe** (Wegwerf-Kopie des committeten Stands als eigener Arbeitsbaum, je Mutation ein Lauf von
`:open-iam-testing:test`, danach zurückgesetzt): Grenze der Begründung im Szenario von 2000 auf 1999 — rot:
`JUSTIFICATION_MAXIMUM_TOO_SHORT`; Fall „auf `dueAt`“ aus `ARQ-SC-05` entfernt — rot: `DUE_AT_INCLUSIVE`; Eintrag aus
dem Katalog entfernt — rot: Vollständigkeit des Katalogs; die Prüfung „`limit` 1 liefert einen Eintrag“ aus `ARQ-SC-08`
entfernt — rot: `LIST_LIMIT_BEFORE_FILTER`; „Start ab `deadline`“ aus `REC-SC-03` entfernt — rot:
`START_DEADLINE_INCLUSIVE` und
`START_DEADLINE_UNCHECKED`; im vertragskonformen Double `dueAt` inklusiv, `withdraw` im Mandanten B mit anderem Code
als bei unbekannter Kennung bzw. eigene Zuweisung vor der Bedingung — rot: `ContractGateTest`. Nicht rot: das Entfernen
des Codevergleichs „Mandant B wie unbekannt“ aus `ARQ-SC-07`, weil der Vergleich mit dem Zustand der Anfrage dieselbe
Verletzung (`WITHDRAW_FOREIGN_TENANT`) färbt; der Codevergleich allein hat keine eigene Verletzung.

**Restrisiken:** Die Doubles tragen die Zusagen nur, soweit ein Szenario sie prüft; die Orakel setzen die Lesarten aus
den jeweiligen Spezifikationsabschnitten voraus. Die offenen Prüfreihenfolgen bleiben bei den Fragen 2, 3, 4, 6 und 7.
[ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) steht auf `Proposed`;
fällt sie, ist die Form der Fixture nachzuziehen (§6).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-194` liegt in `done/` (`GovernanceFixture`, Form des Katalogs und der
Kennungen sind gebaut und verifiziert), `slice-143` und `slice-148` liegen in `done/`, die Spezifikation auf `main`
legt die Form des Aufbaus für einen Driving Adapter fest (Lücke 5 von `slice-183`, Stufen, Zustimmende und Uhr
eingeschlossen), und kein Slice, der dieselben Dateien in `open-iam-testing` ändert (`slice-195`, `slice-197`,
`slice-200`), liegt in `in-progress/`. Der Slice geht `slice-147` voraus: `make contract-test` führt dann jeden Port
der Liste mit Szenarien.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fixture-Erweiterung wächst über beide Ports hinaus oder
  die Zeitsteuerung der Rezertifizierung braucht eine eigene Form; der Slice trennt sich dann nach Port.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
  geändert, `slice-143` ändert eine Signatur nach, oder der Entscheid zu Lücke 5 von `slice-183` ändert die Form des
  Aufbaus nach dem Start.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Entscheid zu Lücke 5 von `slice-183` ändert die Form von `GovernanceFixture` (`slice-194`) —
  **Ausgang: entfallen.** Die Erweiterung nach `SPEC-299` erhält die Form der vorhandenen Szenarien und
  Fixtures. Die Fälle und Verletzungskataloge von `slice-178` und `slice-194` sind im unabhängigen Abgleich
  unverändert.
- Stufen, Fristen und Kampagne erfordern mehr Umsetzung als der vorgesehene Testdouble — **Ausgang: entfallen**
  für die drei Liefer-Punkte. Zeitsteuerung und produktive Ausführung bleiben bei den Trägern in §3.
- Die spezifischen Codes `ACCESS_REQUEST_INVALID`, `ACCESS_REQUEST_STATE_INVALID` und `CAMPAIGN_INVALID` fehlen
  im öffentlichen `ErrorCode` — **Ausgang: weiter offen.** Die Szenarien weisen die Grenze als `teil` aus.
  Träger für die Codes ist `wave-005-iam` in der [Roadmap](../in-progress/roadmap.md#nächste-wellen). Der Trigger
  für die Vertragsfälle ist die Verfügbarkeit der nötigen Ports und Fehlercodes, siehe
  [`slice-233`](../open/slice-233-vertragsfaelle-ausfuehrung-lebenszyklus-funktionstrennung-und-nachweise.md).
  [Registerbeleg](../observations/BEO-ALL/pruefumfang-kleiner-als-die-zusage/evidence/slice-199.md).
- Architect-Fragen zur Prüfreihenfolge und zu Abweisungen — **Ausgang: weiter offen.** Fragen 1, 5 und 8 sind
  geklärt. Fragen 2, 3, 4, 6 und 7 trägt
  [`slice-234`](../open/slice-234-pruefreihenfolge-und-abweisungen-von-anfrage-und-rezertifizierung-festlegen.md)
  mit der Antwort des Architect als Trigger.
  [Registerbeleg](../observations/BEO-ALL/spec-luecke-ohne-traeger/evidence/slice-199.md).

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

- **Was hat funktioniert:** Die Vertragsfälle für Anfrage und Rezertifizierung prüfen die öffentlichen Ports
  mit einstellbarer Uhr und ressourcengebundener Erlaubnis. Die IAM-Kataloge halten die exakten roten Fallmengen.
- **Was ging anders als geplant:** Der Spec-Review sicherte die Bindung an den konkreten Kampagnenvorschlag ab.
  Das Code-Review schärfte Frist- und Wiederholungsorakel, Mandantengrenze, Cursor-Fortschritt und Zielbindung.
  `8954201a` vergleicht die Prüfenden der Kampagnenansicht als Multimenge.
- **Belege:** Auf `8954201a` endeten `make gates` in 75,35 s und `make durchstich`,
  `make durchstich-keycloak` und `make durchstich-ganzer-weg` mit Exit 0 (21 s, 21 s, 11 s).
  Die Stempel stehen in `e0f78b9a`. Der unabhängige Abgleich bestätigt 500 Vertragsfälle `PASS`
  (369 BLF, 131 IAM), darunter neun Anfrage- und sieben Rezertifizierungsfälle. Die frischen `ViolationTests`
  liefen auf JDK 21 und 25 mit je 1389 bestandenen Fällen. Vier neue Gegenproben isolieren die Zielbindung und
  die Reihenfolgeunabhängigkeit, Häufigkeit und den Ruhezustand der Prüfer-Verknüpfungen.
- **Berichte:** [Spec-Review](../../../reviews/2026-12-07-slice-199-spec-review.md),
  [Nachreview Anfrage](../../../reviews/2026-12-07-slice-199-access-review-r3.md),
  [Nachreview Rezertifizierung](../../../reviews/2026-12-07-slice-199-recertification-review-r4.md) und
  [Verifikation](../../../reviews/2026-12-07-slice-199-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt).** Fälle zur Zielbindung
  halten Principal und Aktion fest und variieren das sichtbare Ziel. Sie wählen den Vergleich nach der
  Zusage des Ports. Bei einer Multimenge prüfen sie auch die Häufigkeit und lassen die Reihenfolge frei.
- **Beobachtungs-Register:** `BEO-ALL/pruefumfang-kleiner-als-die-zusage` trägt den
  [Beleg](../observations/BEO-ALL/pruefumfang-kleiner-als-die-zusage/evidence/slice-199.md) zu Zielbindung und Codes.
  `BEO-ALL/spec-luecke-ohne-traeger` trägt den
  [Nachweis zu den Prüfreihenfolgen](../observations/BEO-ALL/spec-luecke-ohne-traeger/evidence/slice-199.md).
- **Folge-Slices:** Die in §3 verlinkten Slices 229 bis 234 tragen die offenen Punkte. Die Roadmap führt die
  Fälle der späteren Welle und die vorgelagerte Entscheidung. Die nächste Welle-Closure prüft die Paarungen.
- **Risiken aus §6:** Die Zielbindung ist in `SPEC-299` festgelegt. Die verbleibenden Fehlercodes und
  Prüfreihenfolgen haben die in §6 genannten Träger. Die Teil-Vermerke in der Verifikation weisen die Grenzen
  der Port-Beobachtungen aus.
  [ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) bleibt `Proposed`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger`:
dieser Slice ist der Träger, den `slice-194` §3 unter „Benannt statt gebaut“ nannte; `BEO-ALL/dod-sagt-ungebautes-zu`
(verkörpert): die DoD sagt nur zu, was die Abschnitte tragen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): je
Zusage ein Fall mit Einbau im Katalog; `BEO-ALL/spec-luecke-ohne-traeger`: Lücken, die der Lauf findet, tragen eine
Datei; `BEO-ALL/abschliessende-liste-unvollstaendig`: die Portliste ist die geschlossene Liste aus `SPEC-279` Nr. 1.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

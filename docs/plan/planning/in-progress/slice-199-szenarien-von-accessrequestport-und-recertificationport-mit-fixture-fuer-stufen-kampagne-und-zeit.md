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

**Berührte Spec-Stellen:** `SPEC-310` · `SPEC-312` · `SPEC-413` · `SPEC-425` · `SPEC-436` ·
`SPEC-412` · `SPEC-315` · `SPEC-299`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-199`)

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
Driving Port. Dazu führt `GovernanceFixture` (`slice-194`) das, was beide Ports brauchen und `AccessFixture` und die
Fixture von `slice-194` nicht herstellen: Rollen mit Genehmigungsstufen, Zustimmende mit Eigenschaft (`owners`,
`approvers`, Vorgesetzte, Vertretung als Entscheidende), Kampagnen mit Positionen und eine vom Test gesetzte Uhr
(`Clock`, `SPEC-315` Nr. 7).

Quelle: Plan `slice-194` §1 und §3 „Benannt statt gebaut“ (dort: ein Folge-Slice je Port, den der Planner anlegt; er
ist hier vorgezogen, damit die Zusage `SPEC-299` Nr. 2 b) für beide Ports einen Träger hat, bevor `slice-194` schließt).
Die Szenarien folgen dem Muster von `slice-178` und `slice-194` (Fixture-Kennung `<KÜRZEL>-SC-nn`, `portId` je Port,
Katalog der Verletzungen je Zusage); Kürzel und `portId` setzt der Implementer wie dort, Kennungen und Formen, die die
Spezifikation nicht festlegt, nennt er als Lücke an den Architect statt sie zu wählen.

**Abhängigkeit zu `slice-183` Lücke 5:** Die Form des Aufbaus für einen Driving Adapter (`SPEC-299` Nr. 2 d),
`SPEC-304` Nr. 1) ist offen, und dieser Slice braucht sie in zwei Teilen, die `slice-194` nicht hatte: wie der Aufrufer
dem Harness die Stufen einer Rolle und die Zustimmenden mit Eigenschaft nennt, und wie er die Zeit steuert (Frist der
Anfrage, `deadline` der Kampagne). Der Entscheid zu Lücke 5 gehört dem Architect in `slice-183`; dieser Slice wählt
keine zweite Form, sondern startet erst, wenn er auf `main` liegt (§4). `slice-194` Frage 7 (Form der Mittel für
Governance) und `slice-197` Frage 1 hängen am selben Entscheid.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Signaturen und Typen der Ports — `slice-143`; der Slice startet erst, wenn sie in `done/` liegen.
- Die Entscheidung zu Lücke 5 von `slice-183` (Form des Aufbaus für einen Driving Adapter) — sie ist eine Änderung der
  Spezifikation und gehört dem Architect; dieser Slice folgt ihr.
- Die Szenarien von `DeputyPort`, `SodExceptionPort` und `AccessReportPort` und die Grundform von `GovernanceFixture` —
  `slice-194`; dieser Slice erweitert sie und ändert die Form von Liefer-Punkt 1 dort nicht.
- Die Architect-Fragen der drei Ports aus `slice-194` §3 — `slice-200`; kein Szenario hier setzt eine Antwort voraus.
- Die Szenarien der Zeitsteuerung, des Lebenszyklus und des Wechsels der Vorgesetzten für Vertretung und Ausnahme
  (`slice-194` §3 „Zu den gebauten Ports“) — der Folge-Slice, den die Closure von `slice-194` dafür anlegt; die Uhr
  der Fixture steht ihm danach zur Verfügung, dieser Slice baut sie nur für die Fristen von Anfrage und Kampagne.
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

- [ ] Fixture: `GovernanceFixture` führt Rollen mit Genehmigungsstufen, Zustimmende mit Eigenschaft, Kampagnen mit
      Positionen und eine setzbare Uhr, ohne die Form der Szenarien aus `slice-178` und `slice-194` zu ändern; deren
      Szenarien bleiben grün und ihr Katalog der Verletzungen gleich.
- [ ] Anfrage: `AccessRequestPort` führt einen Satz Szenarien mit Fixture-Kennung und `portId` (Tabelle in §3), grün
      gegen ein vertragskonformes Testdouble und rot gegen eines mit Verletzung (je Szenario mindestens eine, die es
      und die Szenarien färbt, die dieselbe Zusage oder denselben Aufbau prüfen); was ein Szenario nicht prüft, steht
      als Teil-Vermerk im Bericht.
- [ ] Rezertifizierung: ebenso für `RecertificationPort`.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update: die Zeile von `make contract-test` in `harness/README.md` und `docs/developer/bauen-und-testen.md`
      nennen die Szenarien ohne Zahl (`AGENTS.md` §4).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/testing/open-iam-testing/src/main` | update, neu | `GovernanceFixture` um Stufen, Zustimmende mit Eigenschaft, Kampagnen und Uhr; neu `AccessRequestContract`, `RecertificationContract` |
| `iam/testing/open-iam-testing/src/test` | update, neu | `MemoryAccessRequests`, `MemoryRecertifications` (Doubles); `GovernanceCatalog`, `MemoryContracts`, `ContractGateTest` und `ViolationTests` nehmen die zwei Ports auf |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Zeile von `make contract-test` nennt die Szenarien ohne Zahl (`AGENTS.md` §4) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Liefer-Punkte dieses Laufs.** (1) Fixture-Erweiterung, (2) Szenarien `AccessRequestPort`, (3) Szenarien
`RecertificationPort`; Punkt 1 geht den beiden anderen voraus, Punkt 2 und 3 teilen die Uhr, aber keinen Zustand der
Doubles. Alle Szenarien ziehen die Hilfen von `slice-178` und `slice-194` (`Cast`, `Member`, `ContractCase`,
`runCases`, `oracle`, `expectCode`, `expectRejected`, `CommandLog`, `violationTests`); keine zweite Form.

**Szenarien — Themen je Port** (Quellen: `SPEC-310`, `SPEC-413`, `SPEC-425`, `SPEC-436`, `SPEC-412` Nr. 6, `SPEC-315`
Nr. 7, `SPEC-312`, `SPEC-299` Nr. 2 b); der Implementer legt Kennungen und Zusagen je Zeile nach dem Muster von
`slice-194` §3 fest und führt je Zeile Quelle und Teil-Vermerk):

| Port | Thema | Quelle |
|---|---|---|
| `AccessRequestPort` | Antrag: Berechtigung `access.request.self` und `.other`, Eingaben, Existenz, Prüfreihenfolge der Schranke, höchstens eine offene Anfrage je Mandant, Identität, Rolle und Art | `SPEC-310` Nr. 2 b), Nr. 3 |
| `AccessRequestPort` | Stufen: nacheinander entschieden, `APPROVE` ohne letzte Zustimmung bleibt `REQUESTED`, letzte setzt `APPROVED`, `REJECT` in jeder Stufe, Berechtigung vor Existenz vor Version vor Zustand | `SPEC-310` Nr. 2, 4 a), d), f) |
| `AccessRequestPort` | Vier-Augen-Regel: Antragsteller, Begünstigter, frühere Zustimmende, Person; `FOUR_EYES_VIOLATION` | `SPEC-310` Nr. 4 c), `SPEC-348` Nr. 5, 6 |
| `AccessRequestPort` | Rücknahme allein durch den Antragsteller, Zustand, Lesen (Antragsteller, `owners`, Vorgesetzte, `access.request.read`) | `SPEC-310` Nr. 5, 7 |
| `AccessRequestPort` | Frist `dueAt` mit gesetzter Uhr: an der Grenze entscheidbar, danach `ACCESS_REQUEST_STATE_INVALID` | `SPEC-310` Nr. 3, 4, `SPEC-315` Nr. 7 |
| `AccessRequestPort` | Bestellkatalog, Zugriffsanfragen auf einzelne Objekte, Sammelanfrage mit Vorschau | `SPEC-413`, `SPEC-425`, `SPEC-436` |
| `AccessRequestPort` | Entscheidung in Vertretung: wirksame Vertretung, Stellung der vertretenen Person, nicht weitergebbar | `SPEC-412` Nr. 6 |
| `AccessRequestPort` | `commandId` von `submit`, `decide`, `withdraw` | `SPEC-443` Nr. 1 bis 4 |
| `RecertificationPort` | Anlegen und Start: `recertification.manage`, `CAMPAIGN_INVALID`, Selbstbenennung, Position je Zuweisung des Umfangs | `SPEC-312` Nr. 2 |
| `RecertificationPort` | Entscheidung `CONFIRM`/`REVOKE`: wer entscheidet, Prüfreihenfolge, eigene Zuweisung, Vertretung nie in `ESCALATED` | `SPEC-312` Nr. 3, `SPEC-412` Nr. 6 |
| `RecertificationPort` | Fristende mit gesetzter Uhr: Position `OPEN` wird `OVERDUE`, Kampagne `ESCALATED`, Entscheidung nach der Frist | `SPEC-312` Nr. 4, `SPEC-315` Nr. 7 |
| `RecertificationPort` | Bericht und Lesen der Kampagne und ihrer Positionen, Seiten, Mandant | `SPEC-312` Nr. 6, 9 |
| `RecertificationPort` | Zustimmung einer zweiten Person bei `autoRevoke`; `commandId` | `SPEC-312` Nr. 7, `SPEC-443` |

**Benannt statt gebaut** (Träger: ein Folge-Slice je Punkt, den der Planner bei der Closure in `open/` anlegt, die
Kennung vergibt er; Trigger: die Closure dieses Slice): Was ein Double ohne Umsetzung nicht tragen kann (Ausführung
und `FAILED`, Entfall einer Zustimmung nach Sperre oder Wechsel der Vorgesetzten, Mandantensperre und Restore
nach `SPEC-312` Nr. 8) steht im Bericht als Teil-Vermerk mit `wave-005-iam` als Träger; welche Punkte es sind, steht
nach dem Lauf im Bericht, nicht hier. Der Plan nennt keine Szenarien, die die Fixture nicht herstellt.

**Gegenbeispiele je Feld:** Je Eingabe mit Grenze (Frist `dueAt`, `deadline`, Länge der Begründung, Stufe, Zahl der
Zustimmungen) ein Fall auf der Grenze und einer einen Schritt darüber bzw. darunter, je Fall eine Verletzung im
Katalog; je Operation mit Berechtigung ein Fall ohne sie mit unbekannter Kennung (Berechtigung vor Existenz), je Zustand
(`REQUESTED`, `APPROVED`, `DRAFT`, `RUNNING`, `ESCALATED`) ein Fall.

**Architect-Fragen:** Was der Lauf an Lücken der Spezifikation findet, nennt er in §6 und §7 als „Architect-Frage,
Träger offen, Trigger: seine Antwort“ und wählt keine Antwort (erfundener Vertrag); `slice-200` trägt die Fragen der
drei Ports aus `slice-194`, nicht die dieser zwei.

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

- Der Entscheid zu Lücke 5 von `slice-183` fällt anders aus, als `GovernanceFixture` (`slice-194`) sie setzt, und die
  Fixture-Erweiterung ist nachzuziehen — **Ausgang:** bei Closure (Träger: dieser Slice bis zur Closure; danach der
  Slice, der die Form ändert).
- Die Stufen, die Zeitsteuerung der Fristen und die Kampagne brauchen im Double mehr Umsetzung, als ein Testdouble
  trägt (Ausführung, Entfall von Zustimmungen); der Umfang wächst über drei Liefer-Punkte — **Ausgang:** bei Closure
  (Träger: Teil-Vermerk mit `wave-005-iam` oder Rückführung nach `next` mit Trennung nach Port).
- Die Szenarien nennen Codes, die `ErrorCode` nicht führt (`ACCESS_REQUEST_INVALID`, `ACCESS_REQUEST_STATE_INVALID`,
  `CAMPAIGN_INVALID` und weitere) — **Ausgang:** bei Closure (Träger: `wave-005-iam`, die Roadmap führt sie mit
  Trigger; die Doubles tragen den Code in der Meldung von `SCHEMA_VALIDATION_FAILED` wie in `slice-194`).
- Architect-Fragen, die der Lauf findet — **Ausgang:** bei Closure (Träger: „Architect-Frage, Träger offen, Trigger:
  seine Antwort“, in §7 mit Kennung des Folge-Slice, den der Planner anlegt).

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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

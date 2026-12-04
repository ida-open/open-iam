# Slice slice-162: `PolicyQueryPort`: `checkModel`, `simulate`, `limits` und `path[]`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen);
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik);
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) (Scope);
[ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-387` Nr. 1, Nr. 6, Nr. 8 und Nr. 9 · `SPEC-382` · `SPEC-500`

**Verantwortlich:** Claude Code (Maschine w1, Zweig `slice-162`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `PolicyQueryPort` führt die zwei Operationen `checkModel` und `simulate` und die Felder, die
[`slice-137`](../done/slice-137-policy-ports-und-systemrollen.md) als Lücke der Spezifikation benannt ausgelassen
hat: `limits` der `Explanation`, `path[]` von `MatchedRule` und den Elementtyp von `unconsidered`. Die Fälle der
Abfragen laufen im Gerüst von `slice-134` gegen ein Testdouble und rot gegen eines mit Verletzung.

**Spec-Lücke, vor dem Bau benannt:** Die Spezifikation legt nicht fest, (1) welchen Typ und welche Form `packageRef`
hat, (2) woraus die Elemente von `ModelCheckReport` bestehen — Nr. 8 nennt drei Bestandteile (Inhaltsfehler, Ergebnisse
der Prüffälle, rechterelevante Kennungen), nicht deren Elementform —, (3) welchen Typ `draft` und `active` von
`SimulationResult { draft, active?, differs }` haben (offen ist allein der Typ), (4) was `limits` nennt („Tiefe und
Aufwand“, Nr. 6) und in welcher Form, (5) welche Form `path[]` hat und (6) welchen Elementtyp `unconsidered` führt (im
Code `String`). Der Architect legt sie vor dem Bau fest (`SPEC-*` oder ADR); der Slice erfindet sie nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Umsetzung der Abfragen in `blf-policy` — `wave-004-kern` (`slice-073`); hier stehen Port, Typen, Double und Fälle.
- Die Berechtigung der Abfragen und die Blätterfolge — bestehen seit `slice-137` und ändern sich nicht.
- Isolationsfälle der Policy-Ports — `slice-163`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `PolicyQueryPort` trägt `checkModel` und `simulate` mit den Typen aus der Festlegung des Architect, `Explanation`
      trägt `limits`, `MatchedRule` `path[]`, `unconsidered` den festgelegten Elementtyp; die KDoc nennt keine Lücke
      mehr.
- [ ] Die Fälle zu `checkModel` und `simulate` (`SPEC-387` Nr. 8) laufen im Gerüst von `slice-134` grün gegen ein
      vertragskonformes Testdouble und rot gegen eines mit Verletzung.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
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
| `blf-api` (`PolicyQuery.kt`) | update | `checkModel`, `simulate`; `PackageRef`, `ModelCheckReport`, `SimulationResult`, `PolicyLimits`, `PathStep`; `model` der Abfragen ist `PackageRef`; die KDoc nennt keine Lücke mehr |
| `blf-api` (`Errors.kt`) | update | `POLICY_RELATION_TARGET_MISSING` als Code der Inhaltsfehler (`ModelContentError.code`) |
| `blf-api` (`PolicyQueryTypesTest.kt`) | neu | Namen und Form der Typen aus `SPEC-387` Nr. 9 |
| `blf-testing` (`main`: `PolicyQueryFixture.kt`, `PolicyQueryScenarios.kt`, `PolicyQueryModelCases.kt`, `PolicyQuerySimulationCases.kt`) | neu | Fixture, Einstieg und die Szenarien `PQP-SC-01` bis `PQP-SC-13` |
| `blf-testing` (`test`: `MemoryPolicyQuery.kt`, `PolicyQueryDefect.kt`, `PolicyQueryMemoryContracts.kt`, `PolicyQueryViolationTest.kt`) | neu | Testdouble, Liste der Verletzungen, Einstieg gegen das Double, Beleg der roten Szenarien je Verletzung |
| `blf-testing` (`test`: `ContractGateTest.kt`) | update | der Bericht führt den Port `policy-query` und seine Kennungen |
| `docs/developer/bauen-und-testen.md` | update | die Zeile von `make contract-test` nennt `PolicyQueryPort` |
| Aufrufer von `PolicyQueryPort` | entfällt | keiner im Repo außer dem Double; kein Modul ruft den Port (`blf-policy` kommt mit `slice-073`) |

- Der Signaturstand ([`slice-147`](../open/slice-147-signaturstand-und-vollstaendigkeit-des-pruefaufbaus.md)) zieht nach
  `SPEC-532` Nr. 6 nach, wenn er vor diesem Slice abgelegt wurde.

**Plan der Szenarien** (`PolicyQueryPort` ist ein Driving Port; Vorbild sind die Szenarien von `BackgroundWorkPort`,
`portId` `policy-query`, Kennung `PQP-SC-<NN>`; die Spezifikation führt keine Tabelle dafür, `SPEC-299` Nr. 2 b) und
`SPEC-078` lassen den Fall als Code zu). Aufbau und Orakel stehen aus `SPEC-387` Nr. 6, Nr. 8 und Nr. 9, `SPEC-384`
Nr. 4 und Nr. 6 b), `SPEC-385` Nr. 1 und Nr. 2:

| Szenario | Gegenstand | Wächter (Verletzung im Double, `PolicyQueryDefect`) |
|---|---|---|
| `PQP-SC-01` | `rightsRelevant`: je Liste aufsteigend, ohne Doppel, leer ohne Kennungen | `RIGHTS_*` |
| `PQP-SC-02` | `contentErrors`: Code, `ruleId`, `fieldPath`, kein Wert | `ERRORS_*` |
| `PQP-SC-03` | `testResults`: Reihenfolge, `passed`, `FAILED` besteht nie, `HIDE` | `RESULTS_*` |
| `PQP-SC-04` | `checkModel`: Erlaubnis nur bei aktivem Modell | `CHECK_PERMISSION_*` |
| `PQP-SC-05` | `packageRef`: unbekannt, andere Version, fremder `digest`, Regelpaket, anderer Mandant, Installation | `REF_*` |
| `PQP-SC-06` | `packageRef` mit 64 Zeichen je Kennung und allen Zeichen der Menge | `REF_LENGTH_SHORT`, `REF_PATTERN_NARROW` |
| `PQP-SC-07` | `simulate`: Länge, Reihenfolge, `draft`, `active`, `differs`, `model` | `SIM_*` |
| `PQP-SC-08` | `simulate` macht den Entwurf nicht wirksam | `SIM_ACTIVATES_DRAFT` |
| `PQP-SC-09` | `active` fehlt, wo der aktive Stand die Anfrage nicht auswerten kann; `differs` wahr | `SIM_ACTIVE_ALWAYS_PRESENT`, `SIM_ABSENT_NOT_DIFFERS` |
| `PQP-SC-10` | Eintrag mit `process` | `PROCESS_*` |
| `PQP-SC-11` | Eintrag, der sich nicht treffen lässt: `DENY` mit `POLICY_UNAVAILABLE` bzw. `POLICY_LIMIT_EXCEEDED` | `UNDECIDABLE_*` |
| `PQP-SC-12` | `simulate` ohne aktives Modell bzw. ohne `policy.model.simulate`: `ACCESS_DENIED` | `SIMULATE_*` |
| `PQP-SC-13` | `POLICY_BATCH_MAX`: leer, genau der Wert, einer darüber | `BATCH_*` |

**Benannt statt gebaut** (steht in keiner DoD-Zeile dieses Slice):

- `check`, `explain`, `objects`, `identities` führen keine Szenarien; das Double wirft dort
  `UnsupportedOperationException`. Damit ohne Fall: `limits` und `path` der Erklärung (nur Typ und KDoc),
  `unconsidered` für eine abwesende Identität (nur der Elementtyp `String`, `SPEC-387` Nr. 9 f)) und `policy.query`.
- Die Lesbarkeit der Werte und Objekte bei `checkModel` und `simulate` (`SPEC-387` Nr. 8, Satz 3) und dass `checkModel`
  keine gespeicherten Objekte liest: Das Szenario hat keine Datenhaltung; die Szenarien tragen den Teil-Vermerk.
- Die Grenzen der Form von `packageRef` über der Länge und außerhalb der Zeichenmenge: Ein 65. Zeichen oder ein Zeichen
  außerhalb der Menge ist am Port von einem unbekannten Stand nicht zu unterscheiden (beides
  `SCHEMA_VALIDATION_FAILED`); belegt ist allein der Wert 64 mit allen Zeichen der Menge.
- Die Aktivierung (`SPEC-384` Nr. 5), die Prüfung der Unterschriften und der Inhalt der Regelpakete: Die Fixture setzt
  einen Stand aktiv, ohne sie.
- Isolationsfälle der Policy-Ports: `slice-163`.

**Lücken der Spezifikation, die der Lauf antraf und nicht schloss** (die sechs aus §1 sind in `SPEC-387` Nr. 9
geschlossen):

- Welchen `model` eine Entscheidung `draft` trägt: Nr. 9 f) nennt den aktiven Stand; ob der `draft` den Stand des
  Entwurfs nennt, steht nicht da. Die Szenarien prüfen `model` allein an `active`.
- Die Reihenfolge von Berechtigungsprüfung und Prüfung von `packageRef` (`ACCESS_DENIED` oder
  `SCHEMA_VALIDATION_FAILED`) bei einem Aufruf, der beides verletzt. Die Szenarien bilden keinen solchen Aufruf.
- Ob `contentErrors` in einer festen Reihenfolge stehen: Nr. 9 b) ordnet `testResults`, `rightsRelevant`, nicht sie.
  `PQP-SC-02` vergleicht als Menge.
- Ob ein Modell mit Inhaltsfehlern seine Prüffälle ausführt (`testResults` neben `contentErrors`); `PQP-SC-02` führt
  für das fehlerhafte Modell keinen Prüffall.
- Ob `unconsidered` auch Regeln nennt, die `call.*` oder `principal.*` lesen und deren Aktion nicht zur Frage passt
  (`SPEC-385` Nr. 1 wertet nur passende aus), und welches `outcome` eine abwesende Identität trägt, wenn allein eine
  unberücksichtigte Erlaubnis zutreffen könnte (`POSSIBLE` oder `DENY`). Beides liegt außerhalb der Szenarien.
- `Explanation.limits` gleicht in jeder Komposition; ob `effort` bei `FAILED` mit der Grenze oder dem erreichten Wert
  endet, steht nicht da (`SPEC-387` Nr. 9 d)). Ohne Szenario.

**Gelesen wurden** (ohne Änderung): `SPEC-382` Nr. 1 und Nr. 8, `SPEC-384` Nr. 1 bis Nr. 6, `SPEC-385` Nr. 1 bis Nr. 6,
`SPEC-386` Nr. 1, `SPEC-388` Nr. 1, `SPEC-390`, `SPEC-391`, `SPEC-394`, `SPEC-078`, `SPEC-299` Nr. 2 und Nr. 6,
`SPEC-102`; [`LH-FA-50`](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-FA-21`](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).

**Belege des Laufs** (Stand `82177bca` auf dem Hauptzweig, Code in `39c46c24`; Maschine w1):

- `make gates` Exit 0 auf dem Stand vor dem Doku-Rebase (`contract-test`: 223 Fälle PASS, `solid-check` 0 Befunde,
  `docs-check` 0 Befunde); danach nur Markdown anderer Läufe nachgezogen, Push über den Doku-Weg des Hooks.
- Jede der 47 Verletzungen aus `PolicyQueryDefect` färbt in `PolicyQueryViolationTest` genau die Szenarien rot, die die
  Liste dort nennt; die Menge ist gleich, nicht Teilmenge, und jedes Szenario `PQP-SC-01` bis `PQP-SC-13` ist durch
  mindestens eine Verletzung gedeckt. Zwei Abweichungen des ersten Laufs führten zu Änderungen: `PQP-SC-10` war
  symmetrisch (Umkehrung der Ergebnisse blieb grün) und ist umgestellt; drei gewollte Kopplungen stehen in der KDoc der
  Testklasse.
- `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`: je Exit 0 auf `82177bca`, nacheinander,
  vor jedem Lauf `docker ps` ohne fremden Container.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [`slice-137`](../done/slice-137-policy-ports-und-systemrollen.md) liegt in
`done/`, und der Architect hat die sechs Lücken aus §1 in der Spezifikation geschlossen (Stand von `SPEC-387` auf
`main`, keine der sechs Formen mehr offen).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegung der Lücken wächst zu einem eigenen Modell (etwa
  ein Format für `packageRef`); sie geht in einen Slice davor.
- `in-progress` → `open` (blockiert — Carveout?): Der Architect legt die Form anders als der Plan an und ändert dabei
  Name oder Operation von `SPEC-387` Nr. 1.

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

- Die Festlegung des Architects zieht sich, während `slice-147` den Signaturstand ablegt; dann zieht der Stand nach —
  **Ausgang:** bei Closure.
- Eine Sicherung des Doubles (etwa die Prüfung, dass `simulate` den Entwurf nicht wirksam macht) hält im Code ohne Fall
  (`BEO-ALL/tragende-stelle-ohne-fall`) — **Ausgang:** bei Closure.
- Die Welle `wave-002-ports` schließt erst mit diesem Slice; bleibt die Festlegung aus, hält sie die Welle auf —
  **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): jede DoD-Zeile gegen die
Liste „Ausdrücklich NICHT“ gelesen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): zu jeder Sicherung ein Fall, der
unter ihrem Bruch rot wird. `BEO-ALL/spec-luecke-ohne-traeger-diagramm-schweigt` (verkörpert): die Lücken haben hier
ihren Träger.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

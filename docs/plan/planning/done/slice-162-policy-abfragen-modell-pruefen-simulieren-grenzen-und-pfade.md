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

**Berührte Spec-Stellen:** `SPEC-387` Nr. 1, Nr. 6, Nr. 8, Nr. 9 und Nr. 10 · `SPEC-382` · `SPEC-500`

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
- Szenarien zu `check`, `explain`, `objects` und `identities`, zu `limits` und `path` der Erklärung, zu `unconsidered`
  einer abwesenden Identität und zu `policy.query`, dazu `owners`, `reviewer` und die transitive Hülle von
  `rightsRelevant` (`SPEC-387` Nr. 10 i)) — `slice-177`: Sie brauchen ein Double je Operation und eine Fixture für
  berechnete Attribute, die über diesen Slice hinauswachsen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `PolicyQueryPort` trägt `checkModel` und `simulate` mit den Typen aus der Festlegung des Architect, `Explanation`
      trägt `limits`, `MatchedRule` `path[]`, `unconsidered` den festgelegten Elementtyp; die KDoc nennt keine Lücke
      mehr.
- [x] Die Fälle `PQP-SC-01` bis `PQP-SC-13` zu `checkModel` und `simulate` (`SPEC-387` Nr. 8 bis Nr. 10) laufen im
      Gerüst von `slice-134` grün gegen ein vertragskonformes Testdouble und rot gegen eines mit Verletzung. Ohne
      Fall bleiben die Lesbarkeit der Werte und Objekte (Nr. 8, Satz 3), die Aussage, dass `checkModel` keine
      gespeicherten Objekte liest, und `owners`, `reviewer` und die transitive Hülle von `rightsRelevant` (Nr. 10 i));
      die übrigen Operationen mit ihren Feldern führt `slice-177` (§1).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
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
| `blf-api` (`PolicyQuery.kt`) | update | `checkModel`, `simulate`; `PackageRef`, `ModelCheckReport`, `SimulationResult`, `PolicyLimits`, `PathStep`; `model` der Abfragen ist `PackageRef?` (fehlt allein ohne aktives Modell, `draft.model` nie); die KDoc nennt keine Lücke mehr |
| `blf-api` (`Errors.kt`) | update | `POLICY_RELATION_TARGET_MISSING` als Code der Inhaltsfehler (`ModelContentError.code`) |
| `blf-api` (`PolicyQueryTypesTest.kt`) | neu | die Feldnamen der Typen aus `SPEC-387` Nr. 9 und die Namen ihrer Aufzählungen; `model` und `active` nullbar |
| `blf-testing` (`main`: `PolicyQueryFixture.kt`, `PolicyQueryScenarios.kt`, `PolicyQueryModelCases.kt`, `PolicyQuerySimulationCases.kt`) | neu | Fixture, Einstieg und die Szenarien `PQP-SC-01` bis `PQP-SC-13` |
| `blf-testing` (`test`: `MemoryPolicyQuery.kt`, `ContentErrorOrder.kt`, `PolicyQueryDefect.kt`, `PolicyQueryMemoryContracts.kt`, `PolicyQueryViolationTest.kt`) | neu | Testdouble mit der Reihenfolge von `contentErrors` in eigener Datei, Liste der Verletzungen, Einstieg gegen das Double, Beleg der roten Szenarien je Verletzung |
| `blf-testing` (`test`: `ContractGateTest.kt`) | update | der Bericht führt den Port `policy-query` und seine Kennungen |
| `docs/developer/bauen-und-testen.md` | update | die Zeile von `make contract-test` nennt `PolicyQueryPort` |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |
| Aufrufer von `PolicyQueryPort` | entfällt | keiner im Repo außer dem Double; kein Modul ruft den Port (`blf-policy` kommt mit `slice-073`) |

- Der Signaturstand
  ([`slice-147`](../in-progress/slice-147-signaturstand-und-vollstaendigkeit-des-pruefaufbaus.md)) zieht nach
  `SPEC-532` Nr. 6 nach, wenn er vor diesem Slice abgelegt wurde.

**Plan der Szenarien** (`PolicyQueryPort` ist ein Driving Port; Vorbild sind die Szenarien von `BackgroundWorkPort`,
`portId` `policy-query`, Kennung `PQP-SC-<NN>`; die Spezifikation führt keine Tabelle dafür, `SPEC-299` Nr. 2 b) und
`SPEC-078` lassen den Fall als Code zu). Aufbau und Orakel stehen aus `SPEC-387` Nr. 6, Nr. 8 und Nr. 9, `SPEC-384`
Nr. 4 und Nr. 6 b), `SPEC-385` Nr. 1 und Nr. 2:

| Szenario | Gegenstand | Wächter (Verletzung im Double, `PolicyQueryDefect`) |
|---|---|---|
| `PQP-SC-01` | `rightsRelevant`: je Liste aufsteigend, ohne Doppel, leer ohne Kennungen; Teil-Vermerk: ohne `owners`, `reviewer`, transitive Hülle | `RIGHTS_*` |
| `PQP-SC-02` | `contentErrors`: Code, `ruleId`, `fieldPath`, kein Wert, geordnet nach `ruleId`, `fieldPath`, `code` (Bytefolge UTF-8, Fehlendes zuerst, Gleiches einmal); `testResults` leer bei Inhaltsfehler (`SPEC-387` Nr. 10 c), d)) | `ERRORS_*`, `RESULTS_WITH_CONTENT_ERRORS` |
| `PQP-SC-03` | `testResults`: Reihenfolge, `passed`, `FAILED` besteht nie, auch neben einer zutreffenden Erlaubnis, `HIDE` erwartet und `HIDE` statt `ALLOW` | `RESULTS_*`, `UNDECIDABLE_BEHIND_ALLOWANCE` |
| `PQP-SC-04` | `checkModel`: Erlaubnis nur bei aktivem Modell, ein Verbot dafür gilt; ohne Modell entscheidet die Form (`SPEC-387` Nr. 10 a)) | `CHECK_PERMISSION_*`, `PERMISSION_PROHIBITION_IGNORED` |
| `PQP-SC-05` | `packageRef`: unbekannt, andere Version, fremder `digest`, Regelpaket, anderer Mandant, Installation; verletzte Berechtigung und ungültige Form: `ACCESS_DENIED`, mit Erlaubnis `SCHEMA_VALIDATION_FAILED` | `REF_*`, `CHECK_FORM_BEFORE_PERMISSION` |
| `PQP-SC-06` | `packageRef` mit 64 Zeichen je Kennung und allen Zeichen der Menge | `REF_LENGTH_SHORT`, `REF_PATTERN_NARROW` |
| `PQP-SC-07` | `simulate`: Länge, Reihenfolge, `draft`, `active`, `differs`, `model` von `draft` (`packageRef` des Aufrufs) und `active` | `SIM_*` |
| `PQP-SC-08` | `simulate` macht den Entwurf nicht wirksam | `SIM_ACTIVATES_DRAFT` |
| `PQP-SC-09` | `active` ist `DENY` für einen Typ ohne Regel im aktiven Stand (`differs` aus den Ergebnissen); `active` fehlt allein bei `FAILED` des aktiven Stands (`RuleSeed.fails`), `differs` wahr | `SIM_ACTIVE_ALWAYS_PRESENT`, `SIM_ACTIVE_ABSENT_WITHOUT_RULE`, `SIM_ABSENT_NOT_DIFFERS` |
| `PQP-SC-10` | Eintrag mit `process`: Erlaubnis nur mit gleichem `process`; Verbot ohne `process` und mit gleichem gilt, mit anderem nicht | `PROCESS_*` |
| `PQP-SC-11` | Eintrag, der sich nicht treffen lässt: `DENY` mit `POLICY_UNAVAILABLE` bzw. `POLICY_LIMIT_EXCEEDED`, auch neben einer Erlaubnis | `UNDECIDABLE_*` |
| `PQP-SC-12` | `simulate` ohne aktives Modell, ohne `policy.model.simulate` bzw. mit einem Verbot dafür: `ACCESS_DENIED` vor der Form von `packageRef` | `SIMULATE_*`, `PERMISSION_PROHIBITION_IGNORED` |
| `PQP-SC-13` | `POLICY_BATCH_MAX`: leer, genau der Wert, einer darüber; ohne Erlaubnis `ACCESS_DENIED` vor der Grenze | `BATCH_*`, `SIMULATE_BATCH_BEFORE_PERMISSION` |

**Benannt statt gebaut** (steht in keiner DoD-Zeile dieses Slice; Träger `slice-177` in `open/`, wo genannt):

- `check`, `explain`, `objects`, `identities` führen keine Szenarien; das Double wirft dort
  `UnsupportedOperationException`. Damit ohne Fall: `limits` und `path` der Erklärung (nur Typ und KDoc),
  `unconsidered` für eine abwesende Identität (nur der Elementtyp `String`, `SPEC-387` Nr. 9 f)) und `policy.query`.
  Träger: `slice-177`.
- `owners`, `reviewer` und die transitive Hülle berechneter Attribute in `rightsRelevant` (`SPEC-386` Nr. 1,
  `SPEC-387` Nr. 10 i)): `ModelSeed` kennt weder berechnete Attribute noch diese Schritte; `PQP-SC-01` trägt den
  Teil-Vermerk. Träger: `slice-177`.
- Die Lesbarkeit der Werte und Objekte bei `checkModel` und `simulate` (`SPEC-387` Nr. 8, Satz 3) und dass `checkModel`
  keine gespeicherten Objekte liest: Das Szenario hat keine Datenhaltung; `PQP-SC-01` bis `PQP-SC-13` tragen den
  Teil-Vermerk. Dauerhaft ohne Datenhaltung.
- Die Grenzen der Form von `packageRef` über der Länge und außerhalb der Zeichenmenge sowie eine leere Kennung: Ein
  65. Zeichen, ein Zeichen außerhalb der Menge und eine leere Kennung sind am Port von einem unbekannten Stand nicht zu
  unterscheiden (alle `SCHEMA_VALIDATION_FAILED`), weil kein Stand mit ihnen besteht; belegt ist allein der Wert 64 mit
  allen Zeichen der Menge, und mit 65 Zeichen die Reihenfolge nach der Berechtigung.
- Der aktive Stand je Geltungsraum am Double (ein Double, das auf den aktiven Stand eines anderen Geltungsraums
  zurückfällt, bleibt grün): `slice-163` führt die Isolationsfälle der Policy-Ports.
- `limits` bei `FAILED` (`SPEC-387` Nr. 10 g)) und `limits.effort` überhaupt: kein Fall, weil `explain` keinen trägt;
  akzeptiertes Negativ, weil die Spezifikation die Zahl außer bei `POLICY_MAX_DEPTH` und `POLICY_MAX_EFFORT` nicht
  festlegt (sie hängt von der Reihenfolge der Regeln ab). Träger der Erklärung: `slice-177`.
- Die Aktivierung (`SPEC-384` Nr. 5), die Prüfung der Unterschriften und der Inhalt der Regelpakete: Die Fixture setzt
  einen Stand aktiv, ohne sie.
- Isolationsfälle der Policy-Ports: `slice-163`.

**Lücken der Spezifikation, die der Lauf antraf:** Der Architect hat sie in `SPEC-387` Nr. 9 f) und Nr. 10 a) bis i)
geschlossen, die Fälle lesen sie: `model` von `draft` (Nr. 9 f)), Berechtigung vor Form und Stand (Nr. 10 a)), leere
Liste (b)), Reihenfolge von `contentErrors` (c)), Prüffälle bei Inhaltsfehlern (d)), `unconsidered` und `outcome` einer
abwesenden Identität (e), f)), `limits` bei `FAILED` (g)), `active` (h)), `rightsRelevant` (i)). Offen bleibt, ob eine
Regel einen leeren Weg haben kann (`MatchedRule.path`): kein Fall liest es, Träger `slice-177`.

**Gelesen wurden** (ohne Änderung): `SPEC-382` Nr. 1 und Nr. 8, `SPEC-384` Nr. 1 bis Nr. 6, `SPEC-385` Nr. 1 bis Nr. 6,
`SPEC-386` Nr. 1, `SPEC-388` Nr. 1, `SPEC-390`, `SPEC-391`, `SPEC-394`, `SPEC-078`, `SPEC-299` Nr. 2 und Nr. 6,
`SPEC-102`; [`LH-FA-50`](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-FA-21`](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).

**Belege des Laufs** (Stand `1fe164b5` auf dem Hauptzweig, Code in `c8b611c4`, danach nur Markdown und Stempel; Maschine
w1):

- `make gates` Exit 0 auf `1fe164b5` nach dem letzten Rebase mit Code (`contract-test`: 223 Fälle PASS, `solid-check` 0
  Befunde, `stempel-check` gültig).
- Jede Verletzung aus `PolicyQueryDefect` färbt in `PolicyQueryViolationTest` genau die Szenarien rot, die die Liste
  dort nennt; die Menge ist gleich, nicht Teilmenge, und jedes Szenario `PQP-SC-01` bis `PQP-SC-13` ist durch
  mindestens eine Verletzung gedeckt. Die Kopplungen stehen in der KDoc der Testklasse.
- Die Mutationen des Reviews sind je eine Verletzung des Katalogs und rot gesehen: M-1 `PROCESS_PROHIBITION_SKIPPED`
  (`PQP-SC-10`), M-2 `PROCESS_PROHIBITION_ANY` (`PQP-SC-10`), M-3 `UNDECIDABLE_BEHIND_ALLOWANCE` (`PQP-SC-03`, `-11`),
  M-6 `SIM_DRAFT_WITHOUT_MODEL` (`PQP-SC-07`), M-7 `CHECK_FORM_BEFORE_PERMISSION` (`PQP-SC-05`), M-8
  `SIMULATE_BATCH_BEFORE_PERMISSION` (`PQP-SC-13`) und `SIMULATE_FORM_BEFORE_PERMISSION` (`PQP-SC-12`), M-9
  `ERRORS_DESCENDING`, `ERRORS_UNSORTED` und fünf weitere der Reihenfolge (`PQP-SC-02`), M-11
  `PERMISSION_PROHIBITION_IGNORED` (`PQP-SC-04`, `-12`), M-12 `RESULTS_HIDE_PASSES` (`PQP-SC-03`); M-4 entfällt mit
  `ModelSeed.typeIds`, M-5 und M-10 sind Grenzen (oben, „Benannt statt gebaut“).
- Der Typtest liest die Feldnamen: In einer Wegwerfkopie auf `1fe164b5` umbenannt (`PolicyLimits.effort` und
  `PathStep.fromId`), färbt `PolicyQueryTypesTest` rot auf beiden JDKs (`make test`, Exit 2); die Kopie ist entfernt.
  Dass `model` von `ObjectResult` und `IdentityResult` nullbar ist, hält allein die Übersetzung des Tests; ein
  Rückbau auf nicht nullbar wurde nicht gefahren.
- `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`: je Exit 0 auf `1fe164b5`, nacheinander,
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
  **Ausgang:** entfallen; der Architect legte vor dem Bau fest (`77054a12`), und der Signaturstand
  (`tools/repo/ports/signaturstand.txt`) liegt noch nicht auf `main`; `slice-147` leitet ihn aus dem Quelltext ab und
  nimmt `PolicyQueryPort` mit seinen Typen dabei auf.
- Eine Sicherung des Doubles (etwa die Prüfung, dass `simulate` den Entwurf nicht wirksam macht) hält im Code ohne Fall
  (`BEO-ALL/tragende-stelle-ohne-fall`) — **Ausgang:** eingetreten; Review F-1 bis F-3 (Reihenfolge, Verbot-Zweig,
  Ränder der Entscheidungsfolge) behoben, die Verifikation fuhr 17 Mutationen, alle rot. Weiter offen mit Träger: der
  aktive Stand je Geltungsraum am Double (M-5, F-19), Träger `slice-163`; hingenommen: die leere Kennung (M-10), am Port
  von einem unbekannten Stand nicht zu unterscheiden (§3). Die Fälle der übrigen Operationen, `limits`, `path`,
  `unconsidered`, `policy.query` und `owners`, `reviewer` und die Hülle von `rightsRelevant` führt `slice-177`
  (F-4, F-6).
- Die Welle `wave-002-ports` schließt erst mit diesem Slice; bleibt die Festlegung aus, hält sie die Welle auf —
  **Ausgang:** entfallen; die Festlegung kam (`77054a12`). Die Welle schließt nicht mit diesem Slice, sondern mit
  `slice-147` (M2), dem `slice-177` vorausgeht.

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

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr; ein anderer Kontext hat sie nicht
gelesen. Bau, Review, Verifikation, Einarbeitung und Planner sind „gleiche Maschine, anderer Kontext“
(`modul-08-agentenrollen.md`): Subagenten desselben Kontexts der Maschine `open-iam-w1`, kein zweiter Mensch und keine
zweite Maschine.

- **Ergebnis:** `PolicyQueryPort` trägt `checkModel` und `simulate` mit `PackageRef`, `ModelCheckReport`,
  `SimulationResult`, `PolicyLimits` und `PathStep`; `Explanation` trägt `limits`, `MatchedRule` `path`, `unconsidered`
  den Elementtyp `String`; `model` der Abfragen ist `PackageRef?`. Das Testkit `blf-testing` führt die Szenarien
  `PQP-SC-01` bis `PQP-SC-13` mit Fixture, einem Double (`MemoryPolicyQuery`) und einem Katalog von Verletzungen, die
  `PolicyQueryViolationTest` je Szenario rot sieht. Bau `39c46c24`, `82177bca`, `3428b0e1`; Spec-Entscheide des
  Architects `77054a12` (`SPEC-387` Nr. 1, Nr. 9 f), Nr. 10 a) bis i)); Einarbeitung des Reviews `c8b611c4`, `f41ded67`,
  `1fe164b5`, `445d35a4`, `e64f784a`. Review `docs/reviews/2026-12-04-slice-162.md` (`8480764f`): 0 HIGH, 10 MEDIUM,
  3 LOW, 6 INFO. Verifikation `docs/reviews/2026-12-04-slice-162-verifikation.md` (`204b2876`): Verdikt BESTÄTIGT,
  0 HIGH, 0 MEDIUM, 0 LOW, 4 INFO; 17 Mutationen rot, zwei benannte Grenzen grün (M-5, M-10); Zeilen 1 und 2 der DoD
  bestätigt.
- **DoD, Stand der Closure:** Zeile 1 und 2 (Liefer-Punkte): bestätigt durch die Verifikation. Zeile 3 (`make gates`):
  Beleg unten. Zeile 4 (Review), 5 (Doku-Update: die Zeile von `make contract-test` in
  `docs/developer/bauen-und-testen.md` nennt `PolicyQueryPort`), 6 bis 9: gesetzt, belegt durch Review, Verifikation,
  den Beleg unten und diese Notiz. Keine Zeile hängt an einer `Proposed`-ADR.
- **Beleg der Pflichtläufe nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3:**
  - Gefahren in dieser Closure in einem Arbeitsbaum außerhalb des Repos (`git worktree`) auf `204b2876` (Vorfahr von
    `origin/main`, sauber vor und nach den Läufen), nacheinander: `make gates` (`contract-test`: 223 Fälle PASS,
    0 FAIL; `stempel-check` gültig), `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`, je
    Exit 0; `docker ps` vor jedem Lauf und danach ohne Container; 09:10 bis 09:21.
  - Der Satz in §3 („Exit 0 auf `1fe164b5`“) ist damit durch einen Lauf auf einem Stand belegt, der `iam/ports` mit
    den Änderungen von `slice-143` trägt; der Slice berührt sie nicht (`git diff --stat 1fe164b5..HEAD` zeigt in
    `blf/`, `iam/` und `referenzanwendung/` allein Dateien unter `iam/ports/open-iam-api`).
  - Der Beleg gilt, solange sich `blf/`, `iam/` und `referenzanwendung/` auf dem Hauptzweig bis zur Übernahme nicht
    weiter ändern.
- **Was hat funktioniert:** Die Mutationsprobe am Double je Zusage fand, was Fälle und KDoc zusammen als stimmig
  erscheinen ließen: Von 16 Mutationen des Reviews färbten zwölf kein Szenario rot (Berechtigung vor Form, Verbot-Zweig,
  Ränder der Entscheidungsfolge); die Verifikation fuhr sie nach der Einarbeitung neu und fand 17 rot. Der Architect
  schloss die Lücken des Plans in der Spezifikation (`77054a12`), statt dass das Double sie festlegte.
- **Was ging anders als geplant:**
  - **Review F-1 bis F-3, F-5, F-7 bis F-13:** behoben vor der Closure (`c8b611c4`, `f41ded67`, `1fe164b5`, `445d35a4`,
    `e64f784a`), je mit Fall und Mutation, soweit sie Code betreffen.
  - **Review F-4 (MEDIUM):** `owners`, `reviewer` und die Hülle von `rightsRelevant` bleiben am Double aus; Teil-Vermerk
    an `PQP-SC-01`, Träger `slice-177` (Liefer-Punkt 3). **F-6:** Träger `slice-177` liegt in `open/`.
  - **Review F-10:** `model` der Abfragen ist `PackageRef?` (Nr. 9 f)). **F-16 (INFO):** ob eine Regel einen leeren Weg
    haben kann (`MatchedRule.path`), steht in der Spezifikation nicht; kein Fall liest es. Weiter offen, Träger
    `slice-177` (§1, „Ausdrücklich NICHT“), die Entscheidung gehört dem Architect vor dessen Bau.
  - **Review F-19 (INFO), M-5:** der aktive Stand je Geltungsraum am Double: Träger `slice-163`. **M-10:**
    hingenommen, am Port nicht beobachtbar. **F-14, F-15, F-17 (INFO):** Hinweise ohne Folge.
  - **Verifikation V-1 (INFO):** Die KDoc von `PolicyQueryScenarios` nennt `slice-177` und `slice-163` als Träger.
    Hingenommen: Die Kennung bleibt auflösbar (`git grep slice-177`), solange der Slice besteht; `RecalculationJobs.kt`
    führt dieselbe Form. Eine Änderung brächte nur Text in `src/main` und einen Lauf von `make gates` für nichts, was
    ein Gate liest. Register: `BEO-ALL/slice-kennung-als-traeger-im-code-kommentar` (1×, `offen`).
  - **V-2 (INFO, F-18):** Die Abbildung von `RuleSeed.fails` und `HIDE` in einer echten Umsetzung hatte keinen Träger;
    jetzt ein Halbsatz zu `slice-073` in `wave-004-kern` der Roadmap. **V-3 (INFO):** Der Test der beiden Codes ist
    schwach, seine KDoc nennt es; Register `BEO-ALL/test-belegt-nicht-was-sein-name-sagt`. **V-4:** Zustand vor der
    Closure, mit dieser Notiz entfallen.
  - **Spec-Commit:** `77054a12` kam nach dem Review; die Verifikation las ihn (`SPEC-387` Nr. 9 und Nr. 10 gegen Port,
    Double und Fälle). Ein zweiter Leser einer anderen Maschine liegt nicht vor; die Frage geht an den Operator, bis
    dahin zählt die Closure ihn nicht als zweitgelesen (`BEO-ALL/spec-commit-nach-dem-review`).
- **Steering-Loop-Eintrag:** **Benannte Spec-Lücke:** `SPEC-387` Nr. 9 e) sagt nicht, ob eine Regel einen leeren Weg
  haben kann; das KDoc von `MatchedRule.path` legt „leere Liste“ als „Weg ohne Schritt“ fest (F-16), Träger `slice-177`
  (§1), Entscheidung beim Architect. **Gelernt:** Eine Lücke, die der Plan als Lesart führt und die der Architect nach
  dem Review schließt, ändert das Orakel eines Falls (F-5, F-13); der Fall wird gegen die geschlossene Lesart gelesen,
  nicht gegen die des Doubles, und die Reihenfolge von Berechtigung und Eingabeprüfung braucht einen Aufruf mit beidem
  verletzt (F-1; `BEO-ALL/eingabepruefung-vor-berechtigung`, mit dieser Closure 2×, `offen`). **Neuer Sensor:** keiner;
  **geschärfte Regel:** keine neu, die Klassen mit Zähler ab 3× sind verkörpert.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-162.md`, kein Zähler gesetzt:
  - `BEO-ALL/eingabepruefung-vor-berechtigung` (F-1; **2×, `offen`**)
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-2, F-3, F-19)
  - `BEO-ALL/auslassung-ohne-benennung` (F-4, F-11)
  - `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest` (F-5, F-13)
  - `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (F-6; **2×, `offen`**)
  - `BEO-ALL/dod-sagt-ungebautes-zu` (F-7)
  - `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-8, F-12)
  - `BEO-ALL/test-belegt-nicht-was-sein-name-sagt` (F-9, V-3; **2×, `offen`**)
  - `BEO-ALL/spec-luecke-ohne-traeger` (F-10, F-16, F-17; **2×, `offen`**)
  - `BEO-ALL/spec-commit-nach-dem-review` (`77054a12`)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (F-18, V-2)
  - neu `BEO-ALL/slice-kennung-als-traeger-im-code-kommentar` (V-1; **1×, `offen`**)
  - Schwelle 3: Keine Klasse erreicht mit dieser Closure 3× neu; die Klassen ab 3× tragen `verkörpert`.
    `wave-002-ports` läuft, der Lese-Schritt gehört in ihre Closure (`/close-welle`).
- **Folge-Slices:** keiner neu. Träger der offenen Punkte: `slice-177` (Szenarien der vier Operationen, `limits`,
  `path`, `unconsidered`, `policy.query`, `rightsRelevant`, leerer Weg), `slice-163` (Isolation, M-5), `slice-073`
  (`wave-004-kern`, Abbildung von `fails` und `HIDE`), `slice-147` (Signaturstand mit `PolicyQueryPort`) und das
  Register.
- **Risiken aus §6:** alle mit Ausgang: entfallen die Festlegung gegen `slice-147` und die Welle; eingetreten die
  Sicherungen ohne Fall (behoben bis auf M-5 mit Träger `slice-163` und das hingenommene M-10).
- **Drei Paarungen:** Anker: keine neue Regel mit Herkunfts-Anker, keine Zeile in `AGENTS.md` oder Reviewer-Skill.
  Folge-Slice: keiner angelegt; Träger sind `slice-177`, `slice-163`, `slice-073`, `slice-147` und das Register
  (oben). Register: die 12 Verzeichnisse oben; jedes trägt ein nicht leeres `evidence/`.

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
unter ihrem Bruch rot wird. `BEO-ALL/spec-luecke-ohne-traeger-diagramm-schweigt` (verkörpert): die Lücken der Lesung
sind in `SPEC-387` Nr. 10 geschlossen, was die Fälle nicht lesen, trägt `slice-177` oder `slice-163` (§3).

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

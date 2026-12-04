# Review-Report: slice-162 (Verifikation) — 2026-12-04

**Review-Art:** Verifikation (Modul 11) gegen DoD, Plan §1 bis §3 und §6, `SPEC-387` Nr. 1, 6, 8, 9 und 10 sowie
`AGENTS.md` §3.2, §3.7, §3.8 und §4.

**Gegenstand:** slice-162 auf `origin/main`.

- Spitze zum Zeitpunkt des `git pull`: `e64f784a`. Der Lauf endete mit `main` auf `0615a937`, andere Läufe haben danach
  Commits abgelegt.
- Bau: `39c46c24`, `82177bca`, `3428b0e1`.
- Review: Report `2026-12-04-slice-162` (`8480764f`; 0 HIGH, 10 MEDIUM, 3 LOW, 6 INFO).
- Spec-Entscheide: `77054a12` (`SPEC-387` Nr. 1, Nr. 9 f), Nr. 10 a) bis i)).
- Einarbeitung: `c8b611c4`, `f41ded67`, `1fe164b5`, `445d35a4`, `e64f784a`.
- Alle zehn Commits sind Vorfahren von `origin/main`.

**Skill:** keiner (Verifier-Rolle), Agenten-Typ `verifier`
**Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:** 2026-12-04

**Gleiche Maschine, anderer Kontext:** Bau, Review und Verifikation sind drei Subagenten derselben Maschine w1. Der
Verifier lief in frischem Kontext in einem eigenen Wegwerf-Worktree auf `e64f784a`. Dorthin kopierte er
`.harness/state/bin` und legte den Symlink `tools` an. Der Worktree ist entfernt. Im Hauptbaum änderte er nichts außer
dem verlangten `git pull`. Es gab keinen Commit und keinen Push. Der Verifier durfte keine Datei schreiben und lieferte
den Bericht als Text; der Planner legte ihn hier ab.

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-162`, `slice-177`, `SPEC-387`,
> [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)), `make <target>` und Baseline-Stellen als
> Tag + Pfad in Inline-Code. Das Feld `Pfad` nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan slice-162 und die DoD-Bestätigung samt Sensor-Belegen des Bauers: `make gates` grün (223 Fälle), drei
  Durchstiche Exit 0 auf `1fe164b5`
- `SPEC-387`,
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)
- Review-Report `2026-12-04-slice-162` mit den Findings F-1 bis F-19 und den Mutationen M-1 bis M-16
- Träger-Slice `slice-177` (`open/`)
- `AGENTS.md` (Hard Rules)

---

## Findings

Die Spalten folgen dem Output-Schema des Reviewer-Skills; Quelle der Form:
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | INFO | Die KDoc von `PolicyQueryScenarios` (`src/main`) nennt `slice-177` und `slice-163`. Der Verweis zeigt auf ein vergängliches Artefakt: Mit der Archivierung verfällt er. Das Repo hat dafür ein Vorbild (`RecalculationJobs.kt`). Die Zeile trägt den Träger als „Grenze“ (§3.7); die Entscheidung bleibt unberührt, kein Slice-Vermerk im Sinne der Spec-Straten. | `AGENTS.md` §3.7 | `PolicyQueryScenarios.kt` · „(Träger `slice-177`)“ | ja — `git grep` | Rang-Zeiger auf vergängliches Artefakt |
| V-2 | INFO | F-18 des Reviews (Herstellbarkeit von `RuleSeed.fails` und `HIDE` ohne Datenhaltung im echten Adapter) steht weder im Plan §3 noch in `slice-177`. Die KDoc von `RuleSeed.fails` sagt „Code, mit dem die Auswertung der Regel scheitert“, nicht, welche Abbildung ein echter Adapter wählen darf. Ohne Wirkung auf die DoD. | Review F-18 | `PolicyQueryFixture.kt` · „[fails] nennt den Code“ | nein — Lesart | Hinweis ohne Träger |
| V-3 | INFO | `PolicyQueryTypesTest` prüft `POLICY_RELATION_TARGET_MISSING` und `RULE_PACKAGE_REJECTED` über `ErrorCode.valueOf(x).name` gleich `x`. Das ist erfüllt, sobald die Konstante besteht, und liest keine Zuordnung zu `ModelContentError.code`. Der Typ nimmt jeden `ErrorCode` (Review F-15). Der Test behauptet in der KDoc nur die Namen der Aufzählungen. | `AGENTS.md` §3.7 | `PolicyQueryTypesTest.kt` · „die Inhaltsfehler eines Modells nennen die beiden Codes“ | ja — Lesen | Test schwach, KDoc ehrlich |
| V-4 | INFO | Die DoD-Kästchen und §7 stehen noch offen (Review-Report, Doku-Update und Folge-Zeilen). Eine Closure ist noch nicht vollzogen; das ist Zustand, kein Mangel. | Plan §2, §7 | `slice-162` · Kästchen offen | ja | Zustand vor Closure |

## Läufe dieser Verifikation

Alle Läufe fanden im Wegwerf-Worktree statt.

| Lauf | Ergebnis |
|---|---|
| `make test` | Exit 0; 42 von 44 Einheiten übernommen, Stichprobe `test-blf-rules-jdk21` und `test-referenzanwendung-jdk21` PASS |
| `make contract-test` | Exit 0; 223 Fälle PASS, 0 FAIL (`blf-testing` 223, `open-iam-testing` 0) |
| `make architecture-check` | Exit 0; 0 Befunde |
| `make architecture-fixtures` | Exit 0; Stempel übernommen PASS |
| `make solid-check` | Exit 0; 0 Befunde (359 Kotlin-, 3 Java-Dateien) |
| `make docs-check-host` | Exit 0; 1472 Dateien, 0 Befunde |
| `make stempel-check` | Exit 0; Selbstprobe und Stempel gültig |
| `make gates` | nicht gefahren; die Einzel-Gates sind grün, den Beleg des Bauers habe ich nicht überschrieben |
| drei Durchstiche | nicht gefahren, wie beauftragt |

- **Beleg der Durchstiche:** `1fe164b5` ist Vorfahr von `origin/main`. Zwischen `c8b611c4` und `1fe164b5` ändert sich
  keine Nicht-Markdown-Datei außerhalb von `stempel/`. Zwischen `1fe164b5` und `e64f784a` ändern sich nur die
  Roadmap, der Slice-Plan, ein Review-Bericht und `spec/specification.md`. In der Spezifikation liegen die Änderungen
  bei Zeile 8289 und danach, `SPEC-387` (Zeile 4185 ff.) bleibt unberührt. Der Beleg der drei Targets deckt den
  verifizierten Stand (`AGENTS.md` §6, Beleg mit Commit).
- **Zeilenlänge und Suppression:** Kein Treffer über 120 Zeichen in den Kotlin-Dateien des Slice. Es gibt keine
  Suppression (`@Suppress`, `@SuppressWarnings`, `noqa`, `nolint`).
- **Stempel:** Die Läufe löschten im Worktree Stempel, weil die Mutationen den Eingang änderten. Das betrifft nur den
  Wegwerf-Worktree. Von Hand wurde keiner geschrieben (§3.8).

## DoD-Zeilen

| DoD-Zeile | Befund |
|---|---|
| 1: `PolicyQueryPort` mit `checkModel`, `simulate` und den Typen der Festlegung; `limits`, `path[]`, `unconsidered` | **bestätigt.** `PolicyQuery.kt` gegen `SPEC-387` Nr. 9 gelesen (Details unten). Die KDoc von `PolicyQuery.kt` enthält kein „Lücke“. Die Kopf-KDoc nennt die Lücke nicht mehr. |
| 2: `PQP-SC-01` bis `-13` grün gegen vertragskonformes Double, rot gegen eines mit Verletzung | **bestätigt.** 13 Fälle in `ContractGateTest` grün. `PolicyQueryViolationTest` (Mengen gleich, nicht Teilmenge) läuft grün. Die Deckungsprobe belegt, dass jedes Szenario durch mindestens eine Verletzung gedeckt ist. Eine weitere Probe belegt, dass jede der Verletzungen verbaut ist. Die Zeile nennt „Ohne Fall bleiben …“ ausdrücklich. Sie stimmt mit „Benannt statt gebaut“ überein. |
| 3: `make gates` grün | **auf dem verifizierten Stand nicht neu gefahren.** Die Einzel-Gates oben sind grün; Beleg des Bauers: Exit 0 auf `1fe164b5`. Nach `1fe164b5` änderte sich nur Markdown. Den Rest tragen die Folge-Zeilen. |
| Folge-Zeilen: Review, Doku-Update, Closure-Notiz, Register, Risiko-Ausgänge, Paarungen | **noch offen und zulässig.** Der Review-Report liegt vor. Das Doku-Update in `docs/developer/bauen-und-testen.md` liegt im Diff. Alle Kästchen stehen auf `[ ]`, §7 und §6 „Ausgang“ stehen auf „offen bis zur Closure“. Das ist der Zustand vor der Closure und kein Befund. |

**Prüfung der DoD gegen „Benannt statt gebaut“ und „Ausdrücklich NICHT“:** Keine Zeile sagt zu, was dort steht.

- Die Liefer-Zeile 2 trägt die Einschränkung „Ohne Fall bleiben …“ (F-7 behoben).
- Der Träger `slice-177` steht in `open/` und trägt drei Liefer-Punkte (≤ 3). Es gibt `check` und `explain`;
  `objects` und `identities`; `rightsRelevant` (`owners`, `reviewer`, transitive Hülle).
- Die Isolationsfälle trägt `slice-163`.

## Plan gegen Code

### `PolicyQuery.kt` gegen `SPEC-387` Nr. 9 und Nr. 10

- `PackageRef { packageId, version, digest }` stimmt. Die Form `[A-Za-z0-9._-]{1,64}` steht in der KDoc und im Double.
- `ModelCheckReport { contentErrors, testResults, rightsRelevant }`, `ModelContentError { code, ruleId?, fieldPath? }`,
  `ModelTestResult { caseId, expected, actual, passed }` und
  `RightsRelevant { attributeIds, relationTypeIds, permissions }` stimmen. `TestExpectation` hat `ALLOW`, `DENY`,
  `HIDE`. `TestOutcome` hat zusätzlich `FAILED`.
- `SimulationResult { draft, active?, differs }` stimmt (`active` nullbar).
- `PolicyLimits { depth, effort }` stimmt.
- `PathStep { relationId, direction: FORWARD | REVERSE, fromId, toId }` stimmt. `MatchedRule.path: List<PathStep>?` ist
  nullbar, wie `path[]?` in Nr. 1.
- `QueryDecision.model`, `ObjectResult.model` und `IdentityResult.model` sind `PackageRef?`. Das schließt F-10 und
  stimmt mit Nr. 9 f) (1) überein. `unconsidered` ist `List<String>`.
- `SimulationRequest` und `SimulationActor` setzen „statt `subject` einen `process`“ (Nr. 8) um.
- `ErrorCode.POLICY_RELATION_TARGET_MISSING` steht in `Errors.kt`.

### Double `MemoryPolicyQuery` gegen `SPEC-387` Nr. 10

- **a) Berechtigung zuerst:**
  - `simulate` prüft die Berechtigung vor Form, Stand und Stapelgrenze. Ohne aktives Modell ist es `ACCESS_DENIED`.
  - `checkModel` verlangt die Erlaubnis nur bei aktivem Modell, ohne Modell entscheidet die Form zuerst.
  - Ein Verbot für `policy.model.simulate` gilt (`granted` über `verdict`).
  - Mutationen M-7, M-8, M-11 und M-22 belegen es.
- **b) Leere Liste:** bei `simulate` leer, nach vorheriger Berechtigung.
- **c) Reihenfolge von `contentErrors`:** `ContentErrorOrder` nach `ruleId`, `fieldPath`, `code`, UTF-8-Bytefolge,
  Fehlendes zuerst, Gleiches einmal. Mutation M-9 färbt `PQP-SC-02` rot.
- **d) `testResults`:** bei Inhaltsfehler leer (M-17 rot).
- **h) `active`:** fehlt nur bei `FAILED` des aktiven Stands (M-20 rot). Ein Typ ohne Regel im aktiven Stand ergibt
  `DENY` (M-19 rot). `differs` ist ohne `active` wahr (M-23 rot).
- **`draft.model`:** ist der `packageRef` des Aufrufs (M-6 und M-18 rot).
- **i) `rightsRelevant`:** Das Double führt nur die direkt gelesenen Kennungen. Das ist ein benannter Teil-Vermerk,
  Träger `slice-177` (siehe Findings).

### Szenarien `PQP-SC-01` bis `-13`

Alle 13 Szenarien sind in `PolicyQueryScenarios` verdrahtet.

- `PQP-SC-09` ist neu. Es hat `active` `DENY` für einen Typ ohne Regel und `active` fehlt nur bei `FAILED`.
- `PQP-SC-05`, `-12` und `-13` erwarten `ACCESS_DENIED` bei verletzter Berechtigung und ungültiger Form (`unknown`,
  65 Zeichen, `POLICY_BATCH_MAX` + 1). Mit der Erlaubnis erwarten sie `SCHEMA_VALIDATION_FAILED`.
- `PQP-SC-01` bis `-13` tragen alle den Teil-Vermerk (`SEEN_READS`, `-01` zusätzlich `SEEN_RIGHTS`). Das schließt F-11.

## Befunde des Reviews (F-1 bis F-19)

| Finding | Ausgang |
|---|---|
| F-1 (Berechtigung vor Form) | **behoben:** `PQP-SC-05`, `-12`, `-13` plus Verletzungen. M-7 und M-8 jetzt rot. |
| F-2 (Verbot-Zweig `process`, Verbot der Erlaubnis) | **behoben:** `PQP-SC-10` führt Verbote, `PQP-SC-04` und `-12` führen ein Verbot der Erlaubnis. M-1, M-2 und M-11 rot. |
| F-3 (Ränder der Entscheidungsfolge) | **behoben:** `FAILED` neben zutreffender Erlaubnis und `HIDE` statt `ALLOW`. M-3 und M-12 rot. |
| F-4 (`rightsRelevant` unvollständig) | **mit Ausgang:** Teil-Vermerk an `PQP-SC-01`, Träger `slice-177` (Liefer-Punkt 3). |
| F-5 (Lesart in `PQP-SC-09`) | **behoben** nach `SPEC-387` Nr. 10 h). |
| F-6 (Träger fehlt) | **behoben:** `slice-177` in `open/`, Bezug im Plan §3. |
| F-7 (DoD ohne Einschränkung) | **behoben** (Zeile 2). |
| F-8 (KDoc Szenarien sagt mehr) | **behoben:** „Ein Szenario liest die Felder, die sein Orakel nennt“. |
| F-9 (Typtest-KDoc) | **behoben:** Er liest `declaredFields` der genannten Typen und die Namen der Aufzählungen. |
| F-10 (`model` nicht nullbar) | **behoben.** |
| F-11 (Teil-Vermerk an `-01` bis `-06`) | **behoben.** |
| F-12 (Kopplungs-KDoc) | **behoben:** Die Kopplungen decken sich mit den Mengen von `CHECK_PERMISSION_WITHOUT_ACTIVE`, `SIM_REVERSED` und `SIM_DROPS_LAST`. |
| F-13 (leere Liste) | **behoben:** Lesart in `SPEC-387` Nr. 10 b). |
| F-14 bis F-19 (INFO) | **mit Ausgang:** F-16 (`path` leer) bleibt als Spec-Lücke beim Architect, kein Fall liest es, Träger `slice-177`. F-19 trägt `slice-163`. F-14, F-15 und F-17 sind Hinweise. F-18 ist im Plan nicht benannt (siehe Befund V-2). |

## Mutationen M-1 bis M-16 des Reviews und eigene Nachfahrt

Der Verifier fuhr die Mutationen am Double auf dem korrekten Pfad (`defect == null`). Je Lauf nur `ContractGateTest`,
17 rote und 2 grüne Läufe, Ergebnis über die Meldungen in `ContractGateTest.xml`.

| Nr. | Mutation | Ergebnis |
|---|---|---|
| M-1 | Verbot gilt nie für einen Prozess (Review M-1) | rot: `PQP-SC-10` |
| M-2 | Verbot gilt für jeden Prozess (Review M-2) | rot: `PQP-SC-10` |
| M-3 | scheiternde Regel zählt nicht neben einer Erlaubnis (Review M-3) | rot: `PQP-SC-03`, `-11` |
| M-6 | `draft` ohne `model` (Review M-6) | rot: `PQP-SC-07` |
| M-7 | `checkModel` löst die Referenz vor der Berechtigung auf (Review M-7) | rot: `PQP-SC-05` |
| M-8 | `simulate` prüft die Stapelgrenze vor der Berechtigung (Review M-8) | rot: `PQP-SC-13` |
| M-9 | `contentErrors` umgekehrt (Review M-9) | rot: `PQP-SC-02` |
| M-11 | Verbot für `policy.model.simulate` zählt nicht (Review M-11) | rot: `PQP-SC-04`, `-12` |
| M-12 | `actual` `HIDE` besteht immer (Review M-12) | rot: `PQP-SC-03` |
| M-17 | `testResults` trotz Inhaltsfehler gefüllt | rot: `PQP-SC-02` |
| M-18 | `draft.model` ist der aktive Stand | rot: `PQP-SC-07` |
| M-19 | `active` fehlt für Typ ohne Regel | rot: `PQP-SC-09` |
| M-20 | `active` bei `FAILED` als `DENY` vorhanden | rot: `PQP-SC-09` |
| M-21 | Stapelgrenze `>=` statt `>` | rot: `PQP-SC-13` |
| M-22 | `simulate` ohne aktives Modell erlaubt | rot: `PQP-SC-12` |
| M-23 | `differs` falsch, wenn `active` fehlt | rot: `PQP-SC-09` |
| M-24 | `FAILED` besteht | rot: `PQP-SC-03` |
| M-5 | `activeSeed` fällt auf den Stand eines anderen Geltungsraums zurück | grün, **Grenze**: Träger `slice-163` (Plan §3) |
| M-10 | leere Kennung als wohlgeformt | grün, **Grenze**: als „am Port nicht unterscheidbar“ benannt (Plan §3) |

M-4 entfällt, weil `ModelSeed.typeIds` nicht mehr besteht. M-13 bis M-16 waren schon im Review rot und gehören nicht
zur Nachfahrt. Von den zwölf im Review überlebenden Mutationen M-1 bis M-12 sind neun rot, M-4 entfällt, M-5 und M-10
sind benannte Grenzen. Das sind 17 rote Läufe über dem Mindestmaß von zwölf.

**`PolicyQueryTypesTest`:** Er liest `declaredFields` ohne statische Felder und vergleicht sie mit den Feldnamen der
Spezifikation (`PackageRef`, `ModelCheckReport`, `SimulationResult`, `PolicyLimits`, `PathStep` und weitere), dazu die
Namen der Aufzählungen. Er ist tragend. Ein Rückbau von `model` auf nicht nullbar fiele beim Übersetzen des Tests auf.
Diese Mutation fuhr der Verifier nicht, der Plan nennt das selbst.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `PolicyQuery.kt` und `Errors.kt` gegen `SPEC-387` Nr. 9 | geprüft, ohne Befund: Namen, Formen, Nullbarkeit (`model`, `active`, `path`) und `unconsidered` als `List<String>` stimmen. Die KDoc nennt keine Lücke. |
| `MemoryPolicyQuery` und `ContentErrorOrder` gegen Nr. 10 a) bis d), h) | geprüft, ohne Befund: Berechtigung zuerst, `draft.model`, Reihenfolge von `contentErrors`, `testResults` leer bei Inhaltsfehler, `active` `DENY` für Typ ohne Regel und fehlend nur bei `FAILED`. 17 Mutationen färben genau das erwartete Szenario rot. |
| Szenarien `PQP-SC-01` bis `-13` | geprüft, ohne Befund über V-1 hinaus: Orakel gegen die Spezifikation gelesen, `ACCESS_DENIED` bei verletzter Berechtigung und ungültiger Form in `-05`, `-12`, `-13`. |
| `PolicyQueryViolationTest` | geprüft, ohne Befund: Mengen gleich, Deckungsprobe und Verbautprobe grün; Kopplungs-KDoc deckt sich mit den Mengen. |
| Träger `slice-177` | geprüft, ohne Befund: liegt in `open/`, drei Liefer-Punkte, Gegenstand gedeckt. |
| Beleg der drei Durchstiche | geprüft, ohne Befund: Vorfahr von `main`, nach `1fe164b5` nur Markdown. |
| Zeilenlänge, Suppression, Stempel, §3.7, `AGENTS.md` §4 | geprüft, ohne Befund über V-1 hinaus: keine Zeile über 120 Zeichen, keine Suppression, Stempel nur aus dem Lauf, keine Zahl aus dem Bestand ohne Prüfung in den Sensor-Zeilen. |
| `make gates`, Durchstiche | nicht gefahren, begründet (siehe Läufe). |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Rang-Zeiger auf vergängliches Artefakt · Hinweis ohne Träger · Test schwach, KDoc
ehrlich · Zustand vor Closure

**Zählung:**

- Fälle: 223 PASS, 0 FAIL (`make contract-test`). Darunter 13 Fälle `PQP-SC-01` bis `-13`.
- 17 Nachfahr-Mutationen rot, 2 benannte Grenzen grün (M-5, M-10), M-4 entfällt.
- 7 Einzel-Gates grün (`test`, `contract-test`, `architecture-check`, `architecture-fixtures`, `solid-check`,
  `docs-check-host`, `stempel-check`).
- DoD-Zeilen 1 und 2 bestätigt; Zeile 3 über Einzel-Gates und Beleg des Bauers; die Folge-Zeilen warten auf die
  Closure.
- Review-Findings: F-1 bis F-3 und F-5 bis F-13 behoben, F-4, F-16 und F-19 mit Ausgang (Träger `slice-177` bzw.
  `slice-163`), F-14, F-15, F-17 und F-18 sind Hinweise.

## Verdikt

**Merge-blockierend:** nein — **Verdikt: BESTÄTIGT.** Der Code und die Fälle halten die Zusagen der DoD und die
Lesarten von `SPEC-387` Nr. 9 und Nr. 10. Der Beleg der Durchstiche gilt für den verifizierten Stand.

**Übergabe:** an den Planner. Vor dem Übergang nach `done/` bleiben die Closure-Pflichten: Closure-Notiz mit
Lerneintrag, Register, Risiko-Ausgänge und die drei Paarungen. Dieser Report ist ein Lauf-Beleg und wird nicht wieder
gelesen.

# Review-Report: slice-140 (Verifikation) — 2026-12-04

**Review-Art:** Verifikation (Modul 11) — Code und Spec gegen DoD, Plan (§1 bis §3, §6) und die Entscheidungen; Frage:
Bauen wir es richtig? Kein Code-Review, keine Validierung.

**Gegenstand:** slice-140 auf dem Zweig `slice-140`, Spitze `3e6a657f` (`origin/slice-140`): Bau `6b42643f` bis
`a5c1cf8a`, Review-Report `6de52630`, Einarbeitung `4058982a` (Review F-1 bis F-3, F-5, F-8 bis F-11, F-13, F-15), zwei
Merges von `main`, Stempel. Review-Report `2026-12-04-slice-140-review` (0 HIGH, 10 MEDIUM, 5 INFO). Die Spezifikation
habe ich von `origin/main` gelesen (`798f7b94`); die Abschnitte der Einstiegs-Ports sind dort gleich dem Zweig, `main`
hat seit der Gründung des Zweigs (`ba80a669`) allein die Abschnitte der Persistenz-Ports, die Schwelle der
Interface-Breite und die Begriffsliste geändert.

**Skill:** `.claude/agents/verifier` (Modul 11) · Gleiche Maschine, anderer Kontext (frischer Lauf; Worktree
`open-iam-slice-140` nur lesend, Mutationen in Wegwerfkopien des committeten Stands unter dem Scratchpad, nie im
Arbeitsbaum). **Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:** 2026-12-04

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-140`, `SPEC-486`), `make <target>` und
> Baseline-Stellen als Tag + Pfad in Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form:
> Reviewer-Skill). Das Feld `Pfad` nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan slice-140 (§1 bis §8), insbesondere §3 „Abgleich“, „Gebaut“, „Benannt statt gebaut“ und die Lücken G-1 bis
  G-14; die Slices `slice-136`, `slice-150` (Träger-Vorschläge G-2, G-8)
- [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
- `SPEC-486`, `SPEC-489`, `SPEC-428`, `SPEC-357`, `SPEC-358` Nr. 1, `SPEC-301` Nr. 6 und Nr. 7, `SPEC-299`, `SPEC-025`,
  `SPEC-456`, `SPEC-336`, `SPEC-403`, `SPEC-443` Nr. 1
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
- `AGENTS.md` (§3.2, §3.7, §3.8, §4, §6); Review-Report `2026-12-04-slice-140-review`

**Läufe dieses Verifiers (alle auf `3e6a657f`, Arbeitsbaum sauber vor und nach den Läufen):**

- `make gates` Exit 0 (BUILD SUCCESSFUL; `d-check` 0 Befunde, `solid-check` 0 Befunde, `contract-test`: Status PASS,
  194 Fälle PASS, 0 FAIL; `stempel-check`: Selbstprobe und Stempel gültig; `git status` nach dem Lauf leer, die Stempel
  im Commit sind die des Laufs).
- `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`: je Exit 0, die Test-Tasks
  `durchstichTest`, `keycloakTest` und `ganzerWegTest` liefen, nacheinander, auf diesem Stand
  ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).
- Sieben Mutationen und fünf Wiederholungen von `EntryViolationTest` unter Last (Wegwerfkopie, siehe unten).
- Ein Lauf der Tests von `blf-testing` auf dem Merge-Stand von `3e6a657f` und `origin/main` (Exit 0, Wegwerfkopie).
- `make docs-check-host` vor dem Commit dieses Reports: 0 Befunde (Zeile unten).

---

## Bestätigte DoD-Zeilen (Behauptung gegen Beleg)

Kästchen im Plan nicht gesetzt (Aufgabe des Implementers bzw. der Closure).

| DoD-Zeile | Urteil | Beleg des Verifiers |
|---|---|---|
| 1 Sechs neue Ports mit den Typen ihrer Signaturen; `InitializationParticipant` benannt statt gebaut (G-1); die vier vorhandenen Ports abgeglichen, jede Abweichung behoben oder benannt | bestätigt | `Runtime.kt`, `Lifecycle.kt`, `Allowlist.kt`, `RecalculationJobs.kt`, `OperatorBindings.kt`, `UndeterminedValues.kt` gegen `SPEC-025`, `SPEC-456`, `SPEC-428` Nr. 1, `SPEC-336` Nr. 1, `SPEC-489`, `SPEC-357` Nr. 1, `SPEC-403` Nr. 1 (Spec von `origin/main`) Feld für Feld: Operationen, Parameter, Rückgaben und Nullbarkeit gleich; `OperatorBinding` trägt alle Felder und genügt `IdentitySource.open(tenantId, binding, request)` (`SPEC-358` Nr. 1); `ObjectPage { id, version }` gleicht `SPEC-025`. `Errors.kt`: 14 Codes, alle in der Spezifikation genannt, `BlfException` wird `open` (Compile aller Module grün). Abgleich: `BackgroundWorkPort` (zwölf Arbeiten, drei Arme, `WorkResult`) und `RuleCatalogPort` (`submit`, `activate`) gleich der Spec; die Abweichungen von `ObjectCommandPort` (`create`, `update` allein), `ObjectQueryPort` (`get` allein) und `ObjectInstance` stehen im Plan so, wie `SPEC-440` Nr. 1 sie festlegt; der Diff ändert keinen vorhandenen Port |
| 2 Contract-Szenarien nach `SPEC-486` Nr. 4 und der übrigen Ports, im Gerüst von `slice-134` gegen ein Double, rot unter Mutation | bestätigt, mit V-4, V-5 | Neun Szenarien `BGW-SC-01` bis `-09` (kein Fälliges, Gruppe mit Rest, zwei gleichzeitige Aufrufe, gesperrter Mandant, fremde Arbeit, `ALL_TENANTS`, Ausfall, vor `READY`, unbekannter Mandant), elf `RJP-SC`, acht `FLC-SC`; Nummern und Inhalt gleich Plan §3 (Review F-11 behoben). Je Szenario mindestens eine Verletzung in `EntryViolationTest` (303 Tests, Menge gleich, nicht Teilmenge); die Szenarien von `BackgroundWorkPort` laufen je Umsetzung (`BackgroundWorkOwnershipTest`: Engine, Prozess, Sicherheit). Mutationen und Wiederholungen unten: alle erkannt |
| 3 Kein Aufrufer nachzuziehen; `make durchstich` grün | bestätigt, selbst gefahren | Diff ändert keine Signatur eines vorhandenen Ports (nur `Errors.kt`: Codes ergänzt, `BlfException` `open`); alle Module übersetzen; `make durchstich` Exit 0, dazu die beiden anderen Durchstiche Exit 0 |
| 4 `make gates` grün | bestätigt, selbst gefahren | Exit 0 auf `3e6a657f`, siehe Läufe |
| 5 Review durchgeführt, Report liegt vor | bestätigt | `docs/reviews/2026-12-04-slice-140-review.md`, 0 HIGH, 10 MEDIUM, 5 INFO; Ausgang je Finding unten |
| 6 Doku-Update, falls ein öffentlicher Vertrag berührt ist | bestätigt | Zeile von `make contract-test` in `harness/README.md` §Sensors und in `docs/developer/bauen-und-testen.md` nennt die Szenarien der Driving Ports bzw. die drei Ports ohne Zahl aus dem Bestand (`AGENTS.md` §4); Bindung trägt die drei Anforderungen des Plans (Bezug) |
| 7 bis 10 (Closure-Notiz, Register, Risiko-Ausgänge, Paarungen) | offen, erwartet | §7 steht auf „offen bis zur Closure“; die drei Risiken in §6 tragen „bei Closure“; kein Register-Eintrag im Diff; die Kästchen setzt der Träger mit der Closure; kein Befund vor der Closure |

## Review F-1 bis F-15: tatsächlich behoben?

| Finding | Urteil | Beleg |
|---|---|---|
| F-1 (MEDIUM) `BGW-SC-03` ohne erzwungene Überlappung | behoben, gemessen | Der erste Aufruf hält die Gruppe an einem Haltepunkt der Fixture (`holdNextProcessing`), der zweite läuft, solange der erste hält; keine Schlaf-Zeit mehr im Szenario. `EntryViolationTest` (303 Tests, darunter `WORK_NO_LEASE`) fünfmal hintereinander mit `--rerun` unter voller Last aller 8 Kerne: 5 × Exit 0, 0 Fehlschläge |
| F-2 (MEDIUM) Szenario an eine Arbeit statt an die Umsetzung gebunden | behoben | `owned()` aus `fixture.ownedWork`; `restingWork()` wählt je Umsetzung eine ruhende Arbeit; `BackgroundWorkOwnershipTest` fährt die Szenarien für die Arbeit von Engine, Prozess und Sicherheit, alle grün (Mutation M3 und M4 färben ihn rot) |
| F-3 (MEDIUM) Ruhen ohne Fall je Arbeit | behoben | `BGW-SC-04` fährt je geführter Arbeit aus `resting` (Neuberechnung samt Nachholen und Aktivierung, `PROCESS_STEP`, `PROCESS_WAKE`, `PROCESS_ABORT`, `PSEUDONYMIZATION_RUN`) und `continuing` (`EVENT_DELIVERY`, `CLEANUP`, `PROCESS_CLEANUP`) in `SUSPENDED` und `DELETION_PENDING`; drei Einbauten `WORK_SUSPENDED_*_RUNS` je Arbeit. Die Mutation des Reviews (`RECALCULATION_CATCHUP`, `RULE_ACTIVATION` aus `resting`) ist jetzt rot (M1). Rest V-4, V-5 |
| F-4 (MEDIUM) Zusage der Spec als „nennt keine“ geführt | benannt, ohne Träger | Plan §3 „Benannt statt gebaut“ nennt jetzt `SPEC-299` Nr. 2 b) und `OWN-ADAPTER-02` ausdrücklich, „Kein Slice trägt sie“, Vorschlag für den Planner; kein Slice in `open/` führt sie (V-1) |
| F-5 (MEDIUM) DoD weiter als §3 | behoben | DoD Zeile 1 nennt `InitializationParticipant` als benannt statt gebaut (G-1) und „die vier vorhandenen Ports“; §3 führt die vier plus `ObjectInstance` |
| F-6 (MEDIUM) Abweichung der Objekt-Ports ohne deklarierenden Träger | benannt, ohne Träger | Plan §3: „kein Träger“, Vorschlag: ein Slice in `open/` vor `slice-147`; der Slice existiert nicht (V-1) |
| F-7 (MEDIUM) Träger-Vorschläge ohne Gegenstück im Träger | benannt, ohne Gegenstück | G-1, G-2, G-8 stehen als „Vorschlag für den Planner“; `slice-136` nennt `auditVerification` nicht, `slice-150` nennt `DISCARDED` nicht, kein Slice für G-1 (V-1) |
| F-8 (MEDIUM) KDoc von `FrameworkLifecycle` weiter als der Fall | behoben, Rest V-6 | KDoc trennt jetzt `InitializationFailed` (Fehler der Schritte, `state` `CREATED`) von `INITIALIZATION_STATE_INVALID` (`BlfException`, `state` bleibt); `FLC-SC-03`, `-05`, `-07` prüfen `state` nach der Abweisung (`expectState`) |
| F-9 (MEDIUM) Fehlerfälle von `RecalculationJobPort` ohne Fall und Vermerk | behoben | `RJP-SC-10` (`NOT_INITIALIZED` vor Berechtigung und Auftrag) und `RJP-SC-11` (`TENANT_SUSPENDED`, gelöschter Mandant), Einbauten `JOB_READY_*`, `JOB_SUSPENDED_*`, `JOB_DELETED_AS_SUSPENDED`; der Teil-Vermerk nennt `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED`, `PERSISTENCE_UNAVAILABLE` und die Berechtigung bei der Wiederholung ausdrücklich |
| F-10 (MEDIUM) `commandId` mit einem Zeichen ohne Fall | behoben, gemessen | `RJP-SC-09` ruft mit `x` auf; Einbau `JOB_CMD_MIN_LENGTH_2`; die Mutation „Mindestlänge 2“ im konformen Double ist rot (M2) |
| F-11 (INFO) Szenario-Nummern des Plans | behoben | Plan §3 führt 9 · 11 · 8 Szenarien mit den Nummern des Codes |
| F-12 (INFO) DoD Zeile 3 ohne Gegenstand | behoben | DoD Zeile 3: „Kein Aufrufer ist nachzuziehen (§3, keine Signaturänderung)“ |
| F-13 (INFO) Lückenliste enthält Lesarten | behoben | G-11 gestrichen (kein Eintrag, keine Verweise im Code); G-12 auf `more` im gesperrten Mandanten verengt, die Ruhe-Menge steht als Fall (F-3); G-1 bis G-10, G-13, G-14 bleiben Lücken |
| F-14 (INFO) `OperatorBinding` | bestätigt | Bestätigt (DoD 1); das Verhältnis von `open(tenantId, …)` zu `binding.tenantId` bleibt G-6 |
| F-15 (INFO) Textform nennt Werte | behoben | `ValidationRequest`, `AttributeQuery`, `ProposedChange` überschreiben `toString` ohne Werte (`EntryTypesTest`, „Textform der Eingaben der Laufzeit“) |

## Mutationen und Wiederholungen (Wegwerfkopie des committeten Stands)

| Probe | Ergebnis |
|---|---|
| M1 `RECALCULATION_CATCHUP` und `RULE_ACTIVATION` aus `resting` im Double von `BackgroundWorkPort` (Mutation des Reviews, damals unentdeckt) | rot — `BackgroundWorkOwnershipTest` (Engine), `ContractGateTest`, dazu alle Verletzungen von `background-work` in `EntryViolationTest` (jede färbt nun `BGW-SC-04` zusätzlich) |
| M2 Mindestlänge der `commandId` 2 statt 1 (Mutation des Reviews, damals unentdeckt) | rot — `ContractGateTest`, dazu alle Verletzungen von `recalculation-job` in `EntryViolationTest` (`RJP-SC-09`) |
| M3 `PROCESS_ABORT` aus `resting` | rot — allein `BackgroundWorkOwnershipTest` (Prozess-Engine); `EntryViolationTest` und `ContractGateTest` fahren mit der Arbeit des Kerns und sehen sie nicht, der Ownership-Test trägt die Zusage |
| M4 `PSEUDONYMIZATION_RUN` aus `resting` | rot — `BackgroundWorkOwnershipTest` (Sicherheit), `ContractGateTest` |
| M5 bis M7 `restoreId`: Ausdruck `{1,65}`, `{0,64}`, ohne Bindestrich in der Zeichenmenge | rot — je `EntryTypesTest` (65 Zeichen bzw. leer bzw. Zeichenmenge) |
| Wiederholung `EntryViolationTest` ×5 unter Last (`--rerun`, 8 Hintergrund-Prozesse) | 5 × grün, 303 Tests je Lauf; `BGW-SC-03` ist nicht flackernd |

## Benannte Lücken (Plan §3 „Spec-Lücken“) und Träger-Aussage

| Lücke | Urteil |
|---|---|
| G-1 `InitializationParticipant` | benannt, Träger-Vorschlag (Architect, danach Slice in `open/`); Slice nicht angelegt |
| G-2 `ChainVerification` im Bericht | benannt, Träger `slice-136` vorgeschlagen; `slice-136` nennt `auditVerification` nicht |
| G-3, G-4, G-5, G-6, G-9, G-10, G-13 Formen, Codes, Elementtypen | benannt mit gewählter Form; keine Träger-Aussage (V-2) |
| G-7 Kennung der Szenarien (`SPEC-102`, `SPEC-299`) | benannt, Vorschlag: Zeilen in `SPEC-299` Nr. 6 |
| G-8 `DISCARDED` in `RecalculationStatus` | benannt, Träger `slice-150` vorgeschlagen; dessen Plan nennt `DISCARDED` nicht |
| G-11 | gestrichen, kein Verweis mehr |
| G-12 `more` im gesperrten Mandanten | benannt; Ruhen je Arbeit ist Fall; Rest V-5 |
| G-14 Art der Ausnahme bei `INITIALIZATION_STATE_INVALID` | benannt, `state` ist Fall; die Art nicht (V-6) |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die Träger der benannten Punkte bestehen nicht: Kein Slice in `open/` oder `next/` trägt (a) die Szenarien von `BusinessLogicRuntime`, `AllowlistPort`, `OperatorBindingPort`, `UndeterminedValuePort` samt `OWN-ADAPTER-02`, (b) die fehlenden Operationen und Typen der Objekt-Ports vor `slice-147`, (c) `InitializationParticipant` (G-1); `slice-136` nennt `auditVerification` (G-2) und `slice-150` `DISCARDED` (G-8) nicht. Der Plan führt alles als „Vorschlag für den Planner“. Der Ausgang steht erst mit der Closure (Folge-Slices, §7). | `SPEC-299` Nr. 2 b) und Nr. 5; `SPEC-440` Nr. 1; `SPEC-428` Nr. 1; Plan §3 „Benannt statt gebaut“; Review F-4, F-6, F-7 | `docs/plan/planning/in-progress/slice-140-einstiegs-ports-des-kerns.md` · „Vorschlag für den Planner: ein Slice in `open/`“ | nein — Suche nach `OWN-ADAPTER-02`, `auditVerification`, `DISCARDED` in `docs/plan/planning` ohne Treffer in `open/` | Träger-Vorschlag ohne Gegenstück beim Träger |
| V-2 | LOW | Die Überschrift „Spec-Lücken (nicht erfunden; Träger-Vorschlag je Lücke)“ sagt mehr als die Liste: Nur G-1, G-2, G-7 und G-8 nennen einen Träger oder Adressaten; G-3 bis G-6, G-9, G-10, G-13, G-14 nennen die gewählte Form ohne Adressaten. | Plan §3 (Überschrift); `AGENTS.md` §3.7 (Zusage der Stelle gegen den Inhalt) | Plan §3 · „Träger-Vorschlag je Lücke“ | nein | Überschrift sagt mehr als die Liste |
| V-3 | LOW | Eine Kotlin-Zeile hat 127 Zeichen (Grenze 120): `return resting && defect != EntryDefect.WORK_SUSPENDED_PROCESSES && (defect == null || …)`; eingeführt in der Einarbeitung `4058982a`. Kein Gate liest Kotlin-Zeilen, der Plan nennt die Grenze nicht als Zusage. | Reviewer-Skill (Zeilenlänge Kotlin, LOW) | `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryBackgroundWork.kt` · „return resting && defect != EntryDefect.WORK_SUSPENDED_PROCESSES“ (Zeile 158) | ja — Suche nach Zeilen über 120 Zeichen | Kotlin-Zeile über der Grenze |
| V-4 | LOW | `BGW-SC-04` verlangt für `PSEUDONYMIZATION_RUN` das Ruhen der ganzen Arbeit. Die Zeile der Tabelle in `SPEC-486` nennt dort auch den fälligen Abgleich des Schlüsselbestands, der „auch im gesperrten und vorgemerkten Mandanten“ läuft (`SPEC-301` Nr. 6 a): „kein Auftrag“); nur die Läufe ruhen. Die Fixture-Doku legt nicht fest, dass `makeDue(PSEUDONYMIZATION_RUN)` einen Lauf, keinen Abgleich anlegt; die Umsetzung von `blf-security` entscheidet das erst mit ihrer Fixture. | `SPEC-486` Tabelle (`PSEUDONYMIZATION_RUN`); `SPEC-301` Nr. 6 a); Plan §3 G-12 | `BackgroundWorkScenarios.kt` · „PSEUDONYMIZATION_RUN,“ in `resting`; `BackgroundWorkFixture.makeDue` · „fällige Einheiten der Arbeit“ | ja — Fixture für `PSEUDONYMIZATION_RUN` mit fälligem Abgleich im gesperrten Mandanten | Szenario nennt die Arbeit, die Spec zwei Einheiten mit verschiedenem Ruhen |
| V-5 | LOW | Der Teil-Vermerk der `BGW-SC-*` nennt nicht, was `BGW-SC-04` ungeprüft lässt: das Ruhen von `EVENT_PROCESSING` und `AUDIT_CHECKPOINT` (der Plan benennt es in G-12), und `SPEC-301` Nr. 7 b) (für einen Mandanten mit `erasureStartedAt` keine Zustellung; das Szenario legt `DELETION_PENDING` ohne ihn an und verlangt dort die Zustellung); Nr. 7 b) steht auch im Plan nicht. | `SPEC-301` Nr. 6 a) und Nr. 7 b); `SPEC-299` Nr. 2 b) (Teil-Vermerk) | `BackgroundWorkScenarios.kt` · „Einheiten und Gruppengröße stellt die Fixture; die Wirkung der Arbeit bleibt ungeprüft“ | nein | Teil-Vermerk nennt nicht alle ungeprüften Stellen |
| V-6 | INFO | G-14 und KDoc wählen für `INITIALIZATION_STATE_INVALID` eine `BlfException`, „nicht `InitializationFailed`“. `FLC-SC-03`, `-05`, `-07` prüfen Code und `state`, nicht die Art; ein Double, das `InitializationFailed` mit diesem Code wirft, besteht (`InitializationFailed` ist eine `BlfException`). | Plan §3 G-14; `AGENTS.md` §3.7 | `LifecycleScenarios.kt` · `expectStateInvalid`; Plan §3 · „(nicht `InitializationFailed`“ | ja — Einbau, der `InitializationFailed` wirft, färbt kein Szenario | Zusage der Wahl weiter als der Fall |
| V-7 | INFO | Der Beleg gilt für `3e6a657f`. `origin/main` (`798f7b94`) liegt sieben Commits davor (Slice 149 mit Dateien von `blf-testing`, darunter `ContractGateTest.kt`, `MemoryDoublesTest.kt`; Closure von Slice 139). Der Merge ist textuell konfliktfrei (`git merge-tree`); die Tests von `blf-testing` laufen auf dem Merge-Stand Exit 0 (Wegwerfkopie). `make gates` und die drei Durchstiche auf dem Merge-Stand fehlen. | `AGENTS.md` §6 (Beleg mit Commit auf dem Hauptzweig) | `git log origin/main..slice-140` | ja — `make gates` auf dem Merge-Stand | Beleg auf Zweig-Spitze, `main` seither weiter |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Spec-Treue `blf-api` gegen `SPEC-025`, `SPEC-456`, `SPEC-428` Nr. 1, `SPEC-336` Nr. 1, `SPEC-357` Nr. 1, `SPEC-358` Nr. 1, `SPEC-403` Nr. 1, `SPEC-489` (von `origin/main`) | geprüft, ohne Befund: Operationen, Parameter, Rückgaben, Nullbarkeit und Defaults gleich; Lücken G-3 bis G-6, G-9, G-10 sind Formen, die die Spec nicht nennt, und stehen im Plan |
| `SPEC-486` Nr. 1, Nr. 3, Nr. 4 gegen `BGW-SC-01` bis `-09` | geprüft, ohne Befund über V-4, V-5 hinaus: Gruppe (genau eine, eine mehr), `more`, Reihenfolge und Summe von `ALL_TENANTS`, Ausfall mit `PERSISTENCE_UNAVAILABLE` nach den übrigen, fremde Arbeit und `INSTALLATION` (allein `AUDIT_CHECKPOINT`), `NOT_INITIALIZED` vor Mandant und Arbeit, `TENANT_SUSPENDED` nie geliefert |
| `SPEC-489`, `SPEC-443` Nr. 1 gegen `RJP-SC-01` bis `-11` | geprüft, ohne Befund: Berechtigung vor Zustand, nicht unterscheidbare Abweisung, `limit` (1, 1000, 0, 1001, -1, ohne), `commandId` (1, 128, 0, 129 Zeichen, Zeichenmenge, Konflikt, Unabhängigkeit je Principal, Operation, Mandant) |
| `SPEC-428` Nr. 2, 4, 5, 7 gegen `FLC-SC-01` bis `-08` | geprüft, ohne Befund über V-6 hinaus: Zustandsfolge, zweiter Aufruf gleich und anders, `INITIALIZING`, `CLOSED`, Fehler mit Gegenstand und erneutem Aufruf, `unfinished` |
| „Ausdrücklich NICHT“ (Plan §1) und Vorgänger-Grenzen | geprüft, ohne Befund: keine Umsetzung in `blf-engine`, `blf-catalog`, `blf-security`, kein `SchemaQueryPort`, kein REST-Adapter, kein `ISO-08`/`ISO-09`; keine DoD-Zeile sagt `InitializationParticipant`, Szenarien der vier übrigen Ports, die Fehler mit Policy- und Datenhaltungs-Ausfall oder die Objekt-Ports zu |
| „Gemessen vor dem Code“ und Zahlen im Bestand (`AGENTS.md` §4) | geprüft, ohne Befund: die Zeilen von `make contract-test` in `harness/README.md` und `docs/developer/bauen-und-testen.md` nennen Ports, keine Zahl aus dem Bestand; kein Target neu |
| Kommentare (`AGENTS.md` §3.7) | geprüft, ohne Befund: Suche nach „sonst“, „wäre“, „würde“, „früher“, „bisher“, „statt“, `slice-`, `F-n`, `G-n` in den hinzugefügten Kommentar- und KDoc-Zeilen: ein Treffer („sonst `SCHEMA_VALIDATION_FAILED`“, Indikativ über den Zustand); die KDocs von `FrameworkLifecycle`, `RecalculationJobPort` und `BusinessLogicRuntime` nennen Grenze und Abweisung im Indikativ |
| Stempel (`AGENTS.md` §3.8) | geprüft, ohne Befund: `make gates` auf dem Stand schreibt keinen Stempel um (Arbeitsbaum danach sauber), `make stempel-check` gültig; kein Hinweis auf einen von Hand geschriebenen Stempel |
| Suppression (`AGENTS.md` §3.2), Hard Rules §3.1, §3.3, §3.5, §3.6, Decken-Regel | geprüft, ohne Befund: `make solid-check` in `make gates` grün, kein `@Suppress`; Werkzeuge über `tools/repo/gradle.sh` und `make`; kein `git mv` im Diff; keine ADR und keine Stelle von `spec/` geändert; Commit-Nachrichten (15, ohne Merges) nennen `LH-FA-*` oder `slice-140` und keine `SPEC-*`/`ARC-*` |
| Zeilenlänge Dokumente | geprüft, ohne Befund: keine Nicht-Tabellenzeile über 120 Zeichen in Plan, Review-Report und den zwei Doku-Dateien (Tabellenzeilen sind vom Gate ausgenommen); Kotlin: V-3 |
| Durchstich-Beleg ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)) | geprüft, ohne Befund: der Slice ändert Nicht-Markdown außerhalb der Ausnahmen; drei Targets Exit 0 auf `3e6a657f` (Rest in V-7) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 4 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Träger-Vorschlag ohne Gegenstück beim Träger · Überschrift sagt mehr als die Liste ·
Kotlin-Zeile über der Grenze · Szenario nennt die Arbeit, die Spec zwei Einheiten mit verschiedenem Ruhen ·
Teil-Vermerk nennt nicht alle ungeprüften Stellen · Zusage der Wahl weiter als der Fall · Beleg auf Zweig-Spitze, `main`
seither weiter

## Verdikt

**Verifiziert:** ja, mit Auflagen — DoD-Punkte 1 bis 6 halten gegen Code, Plan und Spezifikation von `origin/main`;
Review F-1 bis F-3, F-5, F-8 bis F-13 und F-15 sind behoben, F-4, F-6 und F-7 sind im Plan benannt, ihre Träger stehen
noch aus (V-1); `make gates` und die drei Durchstiche sind auf `3e6a657f` Exit 0; vier Mutationen des Doubles (zwei des
Reviews) und drei des `restoreId`-Ausdrucks färben Fälle rot, `BGW-SC-03` ist in fünf Läufen unter Last stabil.

**Merge-blockierend:** nein für den Zweigstand. Die **Closure** braucht: Beleg auf dem Merge-Stand (V-7: `make gates`
und die drei Durchstiche); in §7 die Folge-Slices der Träger aus V-1 (Szenarien der vier Driving Ports samt
`OWN-ADAPTER-02`; fehlende Operationen und Typen der Objekt-Ports vor `slice-147`; `InitializationParticipant` G-1; die
Zeilen in `slice-136` und `slice-150` für G-2 und G-8) und die Lücken G-3 bis G-6, G-9, G-10, G-13, G-14 als Folge an
den Architect; Ausgang der drei Risiken in §6; DoD-Punkte 7 bis 10 durch den Träger.

**Übergabe:** V-1 und V-2 gehen an den Planner (Träger der benannten Punkte, Überschrift oder Adressaten der Lücken);
V-4 geht als Frage an den Architect (welche Einheit trägt `PSEUDONYMIZATION_RUN` im gesperrten Mandanten); V-3 und V-5
sind Nachzug an Code und Teil-Vermerk, V-6 an den Fall oder die Lückenliste; V-7 ist Beleg-Pflicht der Closure. Die
Finding-Klassen gehen in die Slice-Closure §7. Diese Verifikation ersetzt weder Review noch Validierung.

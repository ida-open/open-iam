# Review-Report: slice-150 (Verifikation) — 2026-12-04

**Review-Art:** Verifikation gegen Plan, DoD und Spezifikation (Modul 11) — Code, nicht Plan oder Design.

**Gegenstand:** `slice-150`, verifizierter Stand `ac035252` (Spitze `origin/main` beim Start).

**Skill:** keiner (Verifier-Rolle); Verifier-Subagent auf Maschine w1 · **Modell:** `claude-sonnet-5-5` ·
**Datum:** 2026-12-04

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-150`, `SPEC-441`), `make <target>` und
> Baseline-Stellen als Tag + Pfad in Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form:
> Reviewer-Skill). Das Feld `Pfad` nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan §1 bis §3, §6 und §7.
- Review `2026-12-04-slice-150-review`: 0 HIGH, 3 MEDIUM, 6 LOW, 4 INFO. Das Review betrachtet nur `04e1c97a` und
  `f47192df`.
- Spec-Entscheide `67ac02a1` (SPEC-441 Nr. 5 a–c, Nr. 6 a–g, SPEC-489 Nr. 2, PERS-CT-23 bis -26) und `3c5795c6`
  (Teile-Regel SPEC-441 Nr. 10).
- Nacharbeit `33c23c1e` bis `ac035252`.
- Belege des Bauers: `make gates` grün mit 207 Fällen, Durchstiche laufen auf `ac035252` (Zusage).
- AGENTS.md §3.2, §3.6, §3.7, §3.8 und §4;
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).

## Belegstand

- **Spitze jetzt:** `origin/main` steht inzwischen auf `82f46146`, `ac035252` ist ein Vorfahr davon. Seit `ac035252`
  kamen 70 Dateien dazu, davon einige Nicht-Markdown-Dateien, aber keine der slice-150-Dateien aus dem Diff-Bereich
  (Archives, Reidentification, Pseudonym). Die Belege gelten für `ac035252`, nicht für die neue Spitze.
- **Letzte Nicht-Markdown-Änderung des Slice:** `33c23c1e` (Nacharbeit). Danach folgen nur Stempel (`beb40ac4`,
  `ac035252`).

## Eigene Läufe

Alle im Wegwerf-Worktree `../open-iam-ver150` auf `ac035252` mit eigenem `.harness/state/tools`. Nur `make gates` und
die Durchstiche habe ich nicht gefahren.

| Lauf | Ergebnis |
|---|---|
| `make contract-test` | Exit 0, **207 Fälle PASS, 0 FAIL**. Die Zahl deckt sich mit der Zusage des Bauers. |
| `make test` | grün; 40 von 42 Einheiten per Stempel übernommen, Stichprobe PASS |
| `make architecture-check` | 0 Befunde |
| `make architecture-fixtures` | Exit 0, Stempel PASS |
| `make solid-check` | 0 Befunde |
| `make docs-check-host` | 0 Befunde (1450 Dateien) |
| `make stempel-check` | gültig |
| Zeilen ≤ 120 in `src/main` (18 geänderte Dateien) | keine Überschreitung |
| `@Suppress`, `SuppressWarnings`, `noqa`, `nolint` im Diff | keine |

Ich habe `make gates` ausgelassen, damit der gemeinsame Nachweis nicht überschrieben wird.
`.harness/state/gates-passed.head` im Hauptbaum zeigt auf `ac035252`.

---

## Findings

Je Finding die Felder des Output-Schemas des Skills (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form:
Reviewer-Skill). Die Kategorie nennt die Schwere; das Thema steht fett am Anfang des Befunds.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | **Operation ohne unterscheidenden Fall.** Der Fall `PERS-CT-25` unterscheidet in der Ordnung von `unattachedCauses` nur `changeId` und `attributeId`. Die Felder `objectId`, `relationTypeId` und `targetId` des Schlüssels haben keinen Fall. Drei Mutationen des korrekten Doubles bleiben grün: M10 (`objectId` vor `changeId`), N01 (`attributeId` vor `objectId`) und N02 (`relationTypeId` und `targetId` ohne Wirkung). Das Pflichtfall-Muster in Spec Nr. 9 deckt nur die zwei Felder ab. Der Plan §3 nennt als Lehre aus `slice-149` „für jede Operation, die nach … Reihenfolge … unterscheidet, ein Gegenbeispiel“, und SPEC-441 Nr. 6 e) verlangt die Folge der fünf Felder. | SPEC-441 Nr. 6 e); Plan §3. | `RecalculationStoreKeyCases.kt` · `openEntryKeys`; `memory/MemoryRecalculationStoreInputs.kt` · `causeOrder`. | ja (Mutation, `gradle.sh contract`). | Schlüsselfeld ohne Fall. Folge: Ein Adapter oder ein Double mit anderer Feldfolge besteht den Port; jeder Eintrag erscheint trotzdem genau einmal. |
| F-2 | MEDIUM | **Beleg nur als Zusage.** [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) verlangt für diesen Slice, weil er Nicht-Markdown-Dateien außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/` und `.harness/` ändert, den Beleg der drei Durchstich-Targets mit Exit 0 auf dem verifizierten Stand. Ich habe sie auftragsgemäß nicht gefahren. Der Beleg des Bauers („Durchstiche laufen auf `ac035252`“) ist eine Zusage ohne Artefakt: Ein Durchstich schreibt keinen Stempel, und `gates-passed.*` deckt ihn nicht. Dazu kommt, dass der Durchstich-Test `OutboxUndNeuberechnungsspeicherTest` und `ProzessTest` in der Nacharbeit `33c23c1e` geändert wurden. Dort sitzen auch die Probe der 14 nicht umgesetzten Operationen (F-4 des Reviews) und der Test auf `ScopeViolation` bei `update`. Diese Stellen sind nur über den Durchstich belegt. | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); Skill „Behauptung ohne Bestätigung“. | `harness/README.md` §Sensors, drei Durchstich-Zeilen. | ja, durch Lauf (Planner oder anderer Lauf auf `ac035252` bzw. der neuen Spitze). | Sensor-Beleg ohne Artefakt, nicht reproduziert. |
| F-3 | MEDIUM | **Nicht-Gebautes ohne tragenden Träger.** Zwei Punkte, die der Plan als „benannt statt gebaut“ führt, haben keinen funktionierenden Anker. **`DISCARDED` in `RecalculationJobPort`:** §3 sagt: Fixture, Szenarien und Double nennen `DISCARDED` weiter als Namen, Träger „Architect-Entscheid, danach `slice-173`“. `slice-173` führt `DISCARDED` aber unter „Nicht hier“ und verweist auf `slice-150` (G-8). Die Roadmap-Zeile vom 2026-12-04 verweist auf `slice-136` bzw. `slice-150`. Der Kreis `slice-150 → slice-173 → slice-150` hat keinen Träger, der die Fixture-Anpassung an `SPEC-489` Nr. 2 (`list` ohne `status` führt auch `DISCARDED`) baut. Das Double `MemoryRecalculationJobs` hält dazu aktuell das Gegenteil fest („Ein verworfener Auftrag fehlt in `list`“). **Adapter-Rest von `OutboxStore` und `RecalculationStore`:** Die Zeile `wave-003-persistenz` führt „weiter offen“ für `slice-135` und `slice-149`. Für `slice-150` fehlt sie. Das KDoc beider Adapter-Klassen verweist auf „die Zeile `wave-003-persistenz` der Roadmap“. | Verifier-Vorgabe „Nicht-Gebautes mit Träger“; Plan §3. | `slice-173` §1; Roadmap, Zeile `wave-003-persistenz`; `RecalculationJobs.kt` KDoc. | ja (`git grep`). | Anker ohne Träger. Das ist vor der Closure nachzuziehen. Die Closure-Notiz trägt die Paarung ohnehin (DoD, drei Paarungen); der Planner entscheidet, wer die Fixture übernimmt. |
| F-4 | MEDIUM | **Plan hinter dem Befund.** Der Plan §3 sagt: „Je neue Operation, die den Mandanten halten muss (7 der Outbox, 17 der Neuberechnung), färbt ‚diese Operation ignoriert den Mandanten‘ mindestens einen Fall rot.“ Bis zu meiner Probe war das eine Zusage ohne Bericht („Mutationsprobe … (Bericht)“, F-13 des Reviews). Mein Lauf erfüllt sie jetzt für alle Operationen mit eigener Auswahlstelle im Double (Tabelle unten). `countPending` und `countQuarantined` laufen über eine gemeinsame Hilfsfunktion und sind nur gemeinsam gemutet. `markHandled` und `markSent` teilen die Suche und sind nur gemeinsam gemutet. `insertActivation` habe ich nicht gemutet: Der Schlüssel enthält den Mandanten, `ISO-03` und der Katalog decken ihn. Der Bericht der Probe gehört in die Closure-Notiz. Ohne diesen Eintrag bleibt die Zusage unbelegt. | Plan §3 „Mutationsproben“. | `slice-150` §3. | ja. | Zusage ohne Bericht (jetzt durch diesen Report gedeckt, Übernahme nötig). |
| F-5 | MEDIUM | **Review-Abdeckung.** Das Review betrachtet `04e1c97a` und `f47192df` (Basis `04e1c97a^`) und Läufe auf Stand `32317986`. Die Nacharbeit `33c23c1e` umfasst 28 Dateien mit rund 740 neuen Zeilen: die Fälle `PERS-CT-23` bis `-26` (`RecalculationStoreKeyCases` allein 221 Zeilen, neue Fälle in `OutboxStoreRules`), die Teile des Doubles, rund 60 neue Verletzungen im Katalog und die Änderungen am Adapter. Nichts davon hat ein zweites Review gesehen. Der Plan verlangt „Review durchgeführt, Report liegt vor“; die Zeile ist formal erfüllt. Die Prüfung der Nacharbeit leisten hier nur meine Läufe. Eine Entscheidung des Planners, ob ein Nach-Review nötig ist. | DoD Zeile 4; Modul 8, Rollenwechsel. | `2026-12-04-slice-150-review` Kopf „Gegenstand“. | ja (`git diff 35a08c8f 33c23c1e -- blf referenzanwendung`). | Review deckt den Endstand nicht. |
| F-6 | LOW | **Kommentar (§3.7).** `RecalculationJobs.kt` sagt: „Fixture, Szenarien und Double dieses Ports nennen `DISCARDED` noch als Namen und lassen den Zustand in `list` weg.“ „noch“ trägt eine Zeitform, aber keinen auflösbaren Zeiger (Kennung des Trägers). Der Satz beschreibt eine Grenze und gehört mit Träger oder gar nicht dorthin. Er hängt an F-3. | AGENTS.md §3.7. | `blf/ports/blf-api/.../RecalculationJobs.kt`. | nein (kein Gate liest Kommentare). | Grenze ohne Anker. |
| F-7 | LOW | **Kommentar (§3.7).** Das KDoc von `purgeSent` in `Persistence.kt` sagt „mit `sentAt` nicht nach [sentUntil] als Ganzes“. Die Wendung „als Ganzes“ hat keinen Bezug im Satz. | AGENTS.md §3.7. | `blf/ports/blf-api/.../Persistence.kt` · `purgeSent`. | nein. | unklare Formulierung. |
| F-8 | LOW | **Kommentar (§3.7), eine Zahl ohne Prüfung.** Das KDoc `unsupportedOfJobs` in `OutboxUndNeuberechnungsspeicherTest.kt` nennt „vierzehn“. Ich habe 14 gezählt (Adapter-Klasse, Operationen mit `unsupported(...)`), aber kein Lauf hält die Zahl gegen den Bestand. AGENTS.md §4 verbietet das für Sensor-Beschreibungen, im KDoc eines Tests ist es dieselbe Klasse. Der Durchstich liegt außerhalb von `make gates`. | AGENTS.md §3.7, §4. | `referenzanwendung/src/durchstich/.../OutboxUndNeuberechnungsspeicherTest.kt`. | ja (Lauf des Durchstichs). | Zahl ohne Bestandsprüfung. |
| F-9 | LOW | **Fixture-Benennung.** In `ContractGateTest` heißt die Liste `recalculation = listOf("outbox-store", "recalculation-store")`, enthält aber beide Ports. Der Name behauptet weniger als die Liste hält. | AGENTS.md §3.7. | `ContractGateTest.kt` · `ein Teil-Fall traegt im Bericht seinen Vermerk`. | nein. | irreführender Name. |
| F-10 | LOW | **Kommentar (§3.7).** Zeilen > 120 in `src/test`/`src/durchstich` (F-10 des Reviews) habe ich nicht erneut geprüft. In `src/main` keine Überschreitung. Mehrere KDoc-Zeilen in `src/main` sind mitten im Satz hart umbrochen („ersetzt es / ihn“ in `putBlock`, „gleichen / denen von“ in `OutboxRows.plantWithoutCauses`, „nach / `after`“ in `RecalculationStoreKeyCases`). Das ist lesbar, aber ein Zeichen, dass die Zeilengrenze nach dem Schreiben gesetzt wurde. | AGENTS.md §3.7 (Lesbarkeit). | `Persistence.kt` (`putBlock`), `OutboxStoreContract.kt`, `RecalculationStoreKeyCases.kt`. | ja. | Formatierung. |
| I-1 | INFO | **Spec-Zusage ohne Gate.** SPEC-441 Nr. 10 d) und SPEC-279/SPEC-532 nennen `make port-signaturen-check` und einen Signaturstand der Ports. Das Target gibt es im Repo nicht (weder in `Makefile`, `repo.mk` noch `harness/mk`). Der Slice behauptet es nicht. Die Aussage „der Signaturstand trägt Teile und Port“ hat keinen Träger im Repo. Für den Planner, falls ein Folge-Slice es baut. | — | — | ja (`git grep port-signaturen`). | — |
| I-2 | INFO | **Zustandsleser.** `stand` in `RecalculationStoreSupport.kt` liest offene Urheber nur für `RECALC_OBJECTS` (0..60). Die Fälle liegen seit der Nacharbeit im Bereich. Ein neuer Fall mit anderen Objekt-Kennungen ist für `stand` blind. Rest von Review F-7. | — | — | — | — |
| I-3 | INFO | **Rolle eines Teils.** `eraseTenant` im Teil `RecalculationStoreInputs` ist spec-konform und breiter als der Teilname. Siehe Bewertung F-11 oben. Eine Änderung braucht eine Änderung der Spezifikation (Nr. 10 b). | — | — | — | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Teile Jobs 10, Inputs 9, Blocks 5; Port ohne eigene Funktion; Outbox 8; keine Teil-Fixture, keine zweite Zeile der Portliste | geprüft, ohne Befund |
| Namen, Parameter, Typen und Reihenfolge je Operation gegen SPEC-441 Nr. 5 und Nr. 6 | geprüft, ohne Befund |
| Soll-Aussagen aus `67ac02a1` (alle in der Tabelle oben) im Code und am Fall | geprüft, ohne Befund, außer der Folge der Schlüsselfelder (F-1) |
| Teile-Regel `3c5795c6`: Name, Vereinigung, Signaturstand (soweit prüfbar) | geprüft, ohne Befund |
| `.a-check.yml`, `ausnahmen.txt`, Schwellen, `@Suppress`, `noqa` im Diff (AGENTS.md §3.2, §3.6) | geprüft, ohne Befund |
| `spec/` im Diff `04e1c97a~1..ac035252`: Änderungen nur durch die Spec-Entscheide `67ac02a1`, `3c5795c6` | geprüft, ohne Befund |
| Stempel unter `stempel/` (AGENTS.md §3.8): keine Handschrift, `make stempel-check` grün | geprüft, ohne Befund |
| `harness/README.md` Zeile `make durchstich`: nennt Outbox, keine Zahl aus dem Bestand (AGENTS.md §4) | geprüft, ohne Befund |
| Aufrufer in `blf-engine`, `blf-process`, `OutboxEventWriter`, Referenzanwendung nachgezogen; IAM-Module berühren die Ports nicht | geprüft, ohne Befund (Kompilierung und `make test` grün) |
| Adapter (nur gelesen): Mandantenfilter je Abfrage, Prüfung des Geltungsraums vor `UnsupportedOperationException`, `update` prüft `job.tenantId`, `eraseTenant` zählt nur Aufträge und nennt es im KDoc | geprüft, ohne Befund |
| Nicht umgesetzte Adapter-Operationen: 14 der Neuberechnung, 5 der Outbox, im KDoc benannt | geprüft, ohne Befund |
| Zeilenlänge ≤ 120 in `src/main` der 18 geänderten Dateien | geprüft, ohne Befund |

## Teile des Ports gegen SPEC-441 Nr. 6 und Nr. 10

Gegen `blf/ports/blf-api/.../Persistence.kt` geprüft.

| Teil | Operationen | Anzahl | ≤ 11 |
|---|---|---|---|
| `RecalculationStoreJobs` | find, findByCause, insert, update, due, countPending, countQuarantined, unfinished, list, completeJob | **10** | ja |
| `RecalculationStoreInputs` | insertActivation, openActivations, updateActivation, addOpenCause, openCauses, removeOpenCauses, attachJobs, unattachedCauses, eraseTenant | **9** | ja |
| `RecalculationStoreBlocks` | findBlock, blocksOf, putBlock, removeBlock, blocks | **5** | ja |
| `OutboxStore` | append, unsent, unhandled, markHandled, markSent, trace, purgeSent, eraseTenant | 8 | ja |

- **Namen und Vereinigung:** Jeder Teil beginnt mit dem Portnamen. `RecalculationStore` erweitert nur die drei Teile
  und deklariert nichts selbst. Die Summe beträgt 24 und deckt sich mit „hat 24 Operationen“.
- **Eine Operation, ein Teil:** Jede Operation steht in genau einem Teil, mit Namen, Parametern, Typen und Reihenfolge
  wie im Block.
- **Fixtures:** Die Fixtures laufen gegen den Port. Es gibt keine Teil-Fälle und keine Teil-`portId`.
  `ContractGateTest` prüft die Fixture-Listen.
- **Spec-Treue:** Die Zuordnung folgt SPEC-441 Nr. 6 wörtlich. `.a-check.yml` ist unverändert und trifft die Teile
  über das Muster ohne `\b`.
- **Signaturstand:** Ein Gate `make port-signaturen-check` gibt es im Repo nicht (nicht in `Makefile`, `repo.mk` oder
  `harness/mk`). Die Zusage aus Nr. 10 d) hat damit keinen maschinellen Träger. Das ist kein Befund an diesem Slice
  (siehe I-1).

## Soll-Aussagen aus `67ac02a1`

Jede wurde im Code gelesen und mit mindestens einer eigenen Mutation belegt. „rot“ heißt, die Mutation färbt einen
Fall rot.

| Soll | Code | Mutation | Ergebnis |
|---|---|---|---|
| `purgeSent` inklusiv, `sentAt <= sentUntil`, nie ohne `sentAt` | ✓ | M01 exklusiv | rot, PERS-CT-23 |
| unbekannte `eventId` bei `markHandled` und `markSent` ist `false`, keine Ausnahme | ✓ | M11 wirft | rot, PERS-CT-13/-23, ISO-03 |
| `putBlock` ohne `expectedVersion` bei bestehendem Vermerk ist `false` | ✓ | M02 überschreibt | rot, PERS-CT-25 |
| `putBlock` mit `expectedVersion` ohne Vermerk ist `false` | ✓ | M28 legt an | rot, PERS-CT-25, ISO-03 |
| `putBlock` mit veralteter Version ist `false` | ✓ | M24 akzeptiert | rot, PERS-CT-12/-25 |
| `eraseTenant` zählt Datensätze aller vier Arten, nicht Kennungen | ✓ | M03 zählt Kennungen | rot, PERS-CT-26 |
| `eraseTenant` entfernt alle vier Arten | ✓ | M23 ohne Vermerke | rot, 4 Fälle |
| `after` beginnt hinter der Position | ✓ | M17 inklusiv | rot, 4 Fälle |
| `after`-Schlüssel: `changeId` und `attributeId` (Kennung unsigned, UTF-8, fehlendes Feld zuerst) | ✓ | KEY_*-Defekte im Katalog | rot |
| Schlüsselfolge `objectId`, `relationTypeId`, `targetId` | ✗ | M10, N01, N02 | **überlebt** (F-1) |
| `completeJob` setzt keinen Zustand und entfernt keinen Auftrag | ✓ | M09 setzt `COMPLETED` | rot, PERS-CT-24 |
| `completeJob` entfernt aus jedem Eintrag, leere Liste entfällt | ✓ | M15 nur erster Eintrag | rot |
| `countPending` zählt nur `PENDING` | ✓ | M04 plus `IN_PROGRESS` | rot, PERS-CT-12/-24 |
| `countQuarantined` zählt nur `QUARANTINED` | ✓ | Katalog `COUNT_QUARANTINED_COUNTS_ALL`, M20 | rot |
| `unfinished` = `PENDING` + `IN_PROGRESS` + `QUARANTINED` | ✓ | M05 ohne `QUARANTINED`, M06 ohne `IN_PROGRESS` | rot, PERS-CT-12/-24, ISO-02 |
| `unfinished` ohne `DISCARDED` und `COMPLETED` | ✓ | Katalog `UNFINISHED_INCLUDES_*` | rot |
| `list` ohne `status` führt auch `DISCARDED` | ✓ | M07 ohne `DISCARDED` | rot, PERS-CT-24 |
| `list` mit `status` und `objectId` filtert | ✓ | M27 ohne `objectId`-Filter | rot, PERS-CT-12 |

Ich habe keine Abweichung des Codes von der Spezifikation gefunden.

## Pflichtfälle gegen den Wortlaut von SPEC-441 Nr. 9

- **PERS-CT-23:** A hat vier Zeilen (vor, gleich, nach, ohne `sentAt`), B eine. `purgeSent` liefert 1, 1, 0.
  Unbekannte Kennungen und die Kennung aus B sind `false`. Konform.
- **PERS-CT-24:** Sechs Aufträge, B mit einem, `completeJob` mit j1, Wiederholung, j2 und unbekannter Kennung. Konform.
- **PERS-CT-25:** Das Fixture ist ein Obermengen-Aufbau mit je sieben Einträgen und Vermerken (zusätzlich `～` und `😀`
  für UTF-8 gegen UTF-16). Die `attachJobs`-Probe mit entfallendem `after` ist enthalten. Konform. Die Folge der
  übrigen Schlüsselfelder ist ungeprüft (F-1).
- **PERS-CT-26:** 2 Aufträge + 1 Aktivierungsauftrag + 2 Einträge + 1 Vermerk ergibt 6 Datensätze, mit `limit` 4 also
  4, 2, 0. B bleibt unverändert. Konform.
- **PERS-CT-05, -12, -13, -18:** konform gegen die Zeilen von Nr. 9, wie im Review geprüft. PERS-CT-18 deckt 24 plus 8
  Operationen ab. Die Zahl 24 prüft ein Fall (`OPERATIONS`).

## DoD-Zeilen

| DoD-Zeile | Status | Beleg |
|---|---|---|
| 1. Operationen und Typen der Liste im Port; Aufrufer nachgezogen; `RecalculationStatus.DISCARDED` | **bestätigt** | Port-Diff; `make test` und Gates-Sensoren grün |
| 1. `make durchstich` grün | **nicht bestätigt, nur Zusage** | Ich habe den Durchstich nicht gefahren (F-2) |
| 2. Fälle PERS-CT-05, -12 (Rest), -13, ISO-02, ISO-06, PERS-CT-18 grün gegen das Double und je rot gegen eine eingespielte Verletzung | **bestätigt** | 207 PASS. `ContractViolationTest` führt für `outbox-store` und `recalculation-store` jeden Fall der beiden Ports als rot gegen mindestens eine Verletzung. Ich habe zusätzlich 46 Mutationen gefahren. |
| 2. `PERS-CT-06`, Vereinigung der Urheber, aus „nicht baubar“ | **bestätigt** | Fall besteht; Verletzungen `STALE_VERSION_ACCEPTED`, `FOR_UPDATE_NOT_LOCKED`, `FOR_UPDATE_READS_BEFORE_LOCK`. `ContractGateTest` hält fest, dass beide Ports keinen Teil-Vermerk tragen. |
| 3. `make gates` grün | **teilweise**; mein Lauf deckt die Sensoren ab, `gates-passed.head` ist `ac035252` | Siehe Läufe |
| 4. Review-Report liegt vor | **formal erfüllt**, aber unvollständig (F-5) | `2026-12-04-slice-150-review` |
| 5. Doku-Update | **bestätigt** | `harness/README.md` (Zeile `make durchstich` nennt die Outbox), `docs/user/eigenen-adapter-schreiben.md` (Mittel `OutboxRows`) |
| 6. Closure-Notiz, Beobachtungs-Register, Risiken §6, drei Paarungen | **offen, noch nicht fällig** | §7 steht auf „offen bis zur Closure“; alle DoD-Häkchen sind leer |

## Review F-1 bis F-13: Ausgang laut Code

| Review | Ausgang | Beleg |
|---|---|---|
| F-1 (Kommentare zu `DISCARDED`) | behoben | `RecalculationJobScenarios.kt` und `MemoryRecalculationJobs.kt` nennen den Stand korrekt |
| F-2 (`packageId` im Schlüssel) | behoben | Katalog `ACTIVATION_KEY_WITHOUT_PACKAGE`; Fall `otherPackage` |
| F-3 (`after` eines entfallenen Eintrags) | behoben | Spec-Entscheid `67ac02a1` Nr. 6 e); Fälle in PERS-CT-25; Defekte `*_AFTER_NEEDS_ENTRY` |
| F-4 (Probe der nicht umgesetzten Operationen) | behoben | `unsupportedOfJobs()` führt alle 14; im Durchstich, den ich nicht gefahren habe |
| F-5 (`update` und Mandant des Auftrags) | behoben | Adapter prüft `job.tenantId` |
| F-6 (Abgrenzung §1 gegen §3) | behoben | §1 nennt die Teilmenge des Adapters |
| F-7 (`stand` blind für Objekte außerhalb 0..60) | teilweise | Die Fälle liegen jetzt im Bereich. Der Leser selbst bleibt auf 0..60 begrenzt (I-2). |
| F-8 (Teilweises Entfernen des Inhalts) | behoben | Defekte `OUTBOX_SENT_KEEPS_HEADERS` und `OUTBOX_SENT_KEEPS_TRACE_CONTEXT`; KDoc ohne `aggregateId` |
| F-9 (Kommentare nennen Fälle, die es nicht gibt) | behoben | PERS-CT-23 und KDoc in `OutboxStoreIsolation` stimmen mit dem Code überein |
| F-10 (Zeilen > 120 außerhalb `src/main`) | ausstehend | Nicht geprüft; in `src/main` keine Überschreitung |
| F-11 (Rolle von `eraseTenant` im Teil Inputs) | siehe Bewertung unten | Befund an der Spezifikation, nicht am Code |
| F-12 (Widerspruch „ändert nie“ und `markSent`) | behoben | KDoc von `OutboxEntry` nennt `markSent` als Ausnahme |
| F-13 (Mutationsprobe je Operation; Doku) | **von mir ausgeführt, siehe unten**; Doku erfüllt | Mutationstabelle |

**Bewertung F-11:** `eraseTenant` liegt im Teil `RecalculationStoreInputs` und entfernt auch Aufträge und Vermerke.
Der Code folgt SPEC-441 Nr. 6 wörtlich, dort steht `eraseTenant` in der Teile-Liste von `RecalculationStoreInputs`.
Nr. 10 b) legt fest, dass ein anderer Schnitt den Block ändert. Der Schnitt ist damit konform. Das KDoc von
`RecalculationStoreInputs` sagt ehrlich „und das Löschen des Mandanten“. Die Rolle des Teils ist dadurch breiter als
„Aktivierungsaufträge und offene Urheber“. `ObjectStoreWrites` hat dieselbe Form. Das ist eine Frage an den Architect,
falls „Rolle je Teil, kein Rest“ streng gelten soll, kein Befund am Code (siehe I-3).

## Nicht-Gebautes mit Träger

| Nicht gebaut | Träger laut Plan | Träger im Repo | Ergebnis |
|---|---|---|---|
| Adapter-Rest Outbox und Neuberechnung | `wave-003-persistenz` | Die Roadmap-Zeile nennt den Adapter-Rest von `slice-135` und `slice-149`, aber nicht den von `slice-150` | **offen** (F-3) |
| Zustellen, Wiederholen, Aufträge abarbeiten, Wirkung von `DISCARDED` im Runner | `wave-004-kern` | `wave-004-kern` existiert; Eintrag zum Runner fehlt | siehe F-3 |
| `RecalculationJobPort`: Fixture, Szenarien und Double führen `DISCARDED` als Namen und lassen den Zustand in `list` weg | „Architect-Entscheid, danach `slice-173`“ | `slice-173` sagt unter „Nicht hier“: „`DISCARDED` — `slice-150`“. Die Roadmap sagt „stehen in `slice-136` bzw. `slice-150`“. | **kreisförmig** (F-3) |

## Mutationstabelle

Alle Mutationen am **vertragskonformen** Double (Pfad ohne eingespielte Verletzung), in einer Wegwerf-Kopie
`../open-iam-ver150m` mit einer Probe, die nur die Fälle von `outbox-store` und `recalculation-store` fährt.
Ausgangslage grün (8 und 11 Fälle).

**46 Mutationen: 43 rot, 3 grün (überlebt), 0 Patch-Fehler.**

| ID | Mutation | Rote Fälle |
|---|---|---|
| M01 | `purgeSent` exklusiv statt inklusiv | PERS-CT-23 |
| M02 | `putBlock` ohne `expectedVersion` überschreibt | PERS-CT-25 |
| M03 | `eraseTenant` zählt Kennungen | PERS-CT-26 |
| M04 | `countPending` zählt `IN_PROGRESS` | PERS-CT-12, -24 |
| M05 | `unfinished` ohne `QUARANTINED` | PERS-CT-12, -24, ISO-02 |
| M06 | `unfinished` ohne `IN_PROGRESS` | PERS-CT-12, -24 |
| M07 | `list` ohne `DISCARDED` | PERS-CT-24 |
| M08 | `blocks` ohne Scope-Prüfung | PERS-CT-18 |
| M09 | `completeJob` setzt `COMPLETED` | PERS-CT-24 |
| M10 | Ordnung der Einträge: `objectId` vor `changeId` | **keiner, überlebt** |
| M11 | `markHandled` mit unbekannter Kennung wirft | PERS-CT-13, -23, ISO-03 |
| M12 | `trace` ignoriert Mandanten | ISO-01, ISO-03 |
| M13 | `markHandled`/`markSent` ignorieren Mandanten | PERS-CT-23, ISO-03 |
| M14 | `attachJobs` überschreibt gesetzte `jobs` | PERS-CT-12 |
| M15 | `completeJob` nur erster Eintrag | PERS-CT-12, -24 |
| M16 | `completeJob` ignoriert Mandanten | ISO-03 |
| M17 | `after` inklusiv (`pageAfter`) | PERS-CT-12, -13, -25, ISO-06 |
| M18 | `openActivations` ignoriert Mandanten | PERS-CT-12, -26, ISO-02, -03, -06 |
| M19 | `unattachedCauses` ignoriert Mandanten | PERS-CT-12, ISO-02, ISO-06 |
| M20 | `countPending`/`countQuarantined` ignorieren Mandanten | PERS-CT-12, -24, ISO-01, -02 |
| M21 | `eraseTenant` der Outbox ohne `limit` | ISO-03 |
| M22 | `unhandled` nennt behandelte Zeilen | PERS-CT-13 |
| M23 | `eraseTenant` lässt Vermerke stehen | PERS-CT-01, -18, -26, ISO-03 |
| M24 | `putBlock` akzeptiert veraltete Version | PERS-CT-12, -25 |
| M25 | `completeJob` ohne Scope-Prüfung (PERS-CT-18) | PERS-CT-18 |
| M26 | `purgeSent` ohne Scope-Prüfung (PERS-CT-18) | PERS-CT-18 |
| M27 | `list` ohne `objectId`-Filter | PERS-CT-12 |
| M28 | `putBlock` mit `expectedVersion` legt ohne Vermerk an | PERS-CT-25, ISO-03 |
| N01 | Ordnung: `attributeId` vor `objectId` | **keiner, überlebt** |
| N02 | Ordnung ohne `relationTypeId`, `targetId` | **keiner, überlebt** |
| N03 | `unsent` ignoriert Mandanten | PERS-CT-13, ISO-01 (+2) |
| N04 | `unhandled` ignoriert Mandanten | 3 Fälle |
| N05 | `purgeSent` ignoriert Mandanten | 2 Fälle |
| N06 | Outbox `eraseTenant` ignoriert Mandanten | 2 Fälle |
| N07 | `unfinished` ignoriert Mandanten | 3 Fälle |
| N08 | `list` ignoriert Mandanten | 6 Fälle |
| N09 | `openCauses` ignoriert Mandanten | 4 Fälle |
| N10 | `removeOpenCauses` ignoriert Mandanten | 2 Fälle |
| N11 | `attachJobs` ignoriert Mandanten | 2 Fälle |
| N12 | `updateActivation` ignoriert Mandanten | 1 Fall |
| N13 | Neuberechnung `eraseTenant` ignoriert Mandanten | 2 Fälle |
| N14 | `findBlock` ignoriert Mandanten | 3 Fälle |
| N15 | `blocksOf` ignoriert Mandanten | 2 Fälle |
| N16 | `removeBlock` ignoriert Mandanten | 1 Fall |
| N17 | `blocks` ignoriert Mandanten | 5 Fälle |
| P01 | `putBlock` ignoriert Mandanten | PERS-CT-12, -26, ISO-01, -02, -03, -06 |

Nicht einzeln gemutet: `insertActivation` (Schlüssel trägt den Mandanten), `append` (nicht Teil der „7 der Outbox“)
und die getrennte Trennung von `markHandled` gegen `markSent` sowie `countPending` gegen `countQuarantined` (je eine
gemeinsame Suchstelle). Der Katalog `ContractViolationTest` führt für `ISO-03` Verletzungen je Art, die diese Stellen
decken.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 (F-1 bis F-5; F-4 durch diesen Report gedeckt) |
| LOW | 5 (F-6 bis F-10) |
| INFO | 3 (I-1 bis I-3) |

**Finding-Klassen dieses Laufs:** Schlüsselfeld ohne Fall · Sensor-Beleg ohne Artefakt ·
Anker ohne Träger (Kreis `slice-150` und `slice-173`) · Zusage ohne Bericht · Review deckt den Endstand nicht ·
Grenze ohne Anker (Kommentar) · Zahl ohne Bestandsprüfung.

**Gezählt:** F-1 bis F-5 (fünf Befunde, F-4 gilt mit Übernahme als erledigt, daher 4 offene MEDIUM) und F-6 bis F-10
(fünf LOW; in der Kopf-Zählung führe ich F-10 zusammen mit F-7 und F-9 als Formulierungs-Gruppe, daher 5).

**Bestätigte DoD-Zeilen:** Zeile 1 (ohne `make durchstich`), Zeile 2, Zeile 3 (Sensoren), Zeile 5. Teilweise
bestätigt: Zeile 4 (F-5). Offen: Zeile 1 im Teil `make durchstich` (F-2) und die Closure-Zeilen.

**Verdikt:** Der Code hält die Zusagen des Plans und die Entscheide `67ac02a1` und `3c5795c6`. Vor der Closure sind
drei Dinge zu klären:
1. F-2: Beleg der drei Durchstiche auf dem verifizierten Stand.
2. F-3: Träger für die `DISCARDED`-Fixture und den Adapter-Rest in `slice-173` und `wave-003-persistenz` nachtragen.
3. F-1, ein Fall für die Schlüsselfolge der offenen Urheber, oder eine benannte Grenze.

Die Entscheidung zum Nach-Review (F-5) liegt beim Planner. Mein Mutationsbericht (F-4) gehört in die Closure-Notiz,
die Finding-Klassen dieses Laufs in §7.

## Bekannte Grenzen dieser Verifikation

- Durchstiche (`make durchstich`, `durchstich-keycloak`, `durchstich-ganzer-weg`) nicht gefahren; Adapter nur gelesen.
- `make gates` nicht gefahren, um den gemeinsamen Nachweis nicht zu überschreiben.
- Die Mutationen treffen die Doubles, nicht den Adapter. Ob der Adapter die Fälle besteht, ist Sache von
  `wave-003-persistenz`.
- Die Probe lief mit verkürzten Zeitfenstern (`fastTiming`), wie `ContractGateTest` selbst.

## Verdikt

**Zählung:** HIGH 0, MEDIUM 4, LOW 5, INFO 3.
**Verdikt:** **bedingt bestanden, Rückgabe an den Planner.** Code und Fälle tragen die DoD-Zeilen 1 und 2, soweit ich
sie ohne Durchstich prüfen konnte. Es gibt keinen Befund am Code, der den Merge blockiert. Offen sind vier
MEDIUM-Befunde zu Beleg, Träger-Pflege und Prüfumfang. Die drei Durchstiche habe ich auftragsgemäß nicht gefahren. Ihr
grüner Lauf ist damit nur Zusage des Bauers. F-3 und F-4 sind vor der Closure zu schließen.

# Review-Report: slice-150 (Verifikation, zweiter Lauf) — 2026-12-04

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-150`, `SPEC-441`), `make <target>` und
> Baseline-Stellen als Tag + Pfad in Inline-Code; das Feld `Pfad` nennt den Stand des Laufs.

**Zählung:** HIGH 0, MEDIUM 2, LOW 3, INFO 3.

**Review-Art:** Verifikation, geprüft gegen DoD, Plan (§1 Ziel und Abgrenzung, §3 Benannt statt gebaut und Lücken der
Spezifikation, §6 Risiken), die Fassung von `SPEC-441` nach dem Architect-Entscheid und die benannten Grenzen der
Vorgänger-Slices. Den Code-Diff liest der Reviewer; hier zählt, ob der Stand hält, was Plan und DoD zusagen.

**Kontext:** Gleiche Maschine, anderer Kontext (Maschine w2). Bau, Review und Verifikation sind Läufe derselben
Maschinen-Gruppe. Ich habe frisch in einem eigenen Wegwerf-Arbeitsbaum auf `ac035252` geprüft (`.harness/state` von dort
kopiert) und die Mutationen in einer zweiten Wegwerfkopie gefahren. Im Hauptbaum habe ich nichts geändert. Die
Kästchen der DoD sind nicht gesetzt; `slice-150` schließt der Implementer (Maschine w3).

**Zweiter Lauf.** Als ich ablegen wollte, lag `docs/reviews/2026-12-04-slice-150-verifikation.md` (Maschine w1,
`cd7c09c5`) schon auf `origin/main`. Dieser Report ist deshalb ein Folgelauf mit Suffix `-r2` und überschreibt nichts.
Ich habe unabhängig gearbeitet (eigener `make gates`, eigene Durchstiche, eigene Mutationen) und den Bericht von w1 erst
nach meinen Befunden gelesen. Beide Läufe finden dasselbe in V-1 (bei w1 F-3), V-6 (w1 F-10) und V-8 (w1 F-1). Neu
gegenüber w1 sind V-2, V-3 und der Beleg der Durchstiche; w1 hat dagegen F-5 (das Review deckt die Nacharbeit nicht),
F-7, F-9 und I-1 (`make port-signaturen-check` fehlt), die dieser Lauf nicht neu bewertet. Seit `ac035252` hat der
Planner V-1 in `53e54b2a` und `06d18a3a` aufgelöst; die Befunde unten beschreiben den verifizierten Stand `ac035252`.

**Gegenstand und Stand:**
- Stand ist `ac035252` (Vorfahr von `origin/main`). Bau: `04e1c97a` (Plan §3), `f47192df` (Code), Nacharbeit
  `33c23c1e`; Stempel `0fa25011`, `beb40ac4`, `ac035252`.
- Review: `docs/reviews/2026-12-04-slice-150-review.md` (0 HIGH / 3 MEDIUM / 6 LOW / 4 INFO, F-1 bis F-13). Die Zählung
  im Report stimmt mit seiner Findings-Tabelle überein.
- Spec: Architect-Entscheid `67ac02a1` (`SPEC-441` Nr. 5 a) bis c), Nr. 6 a) bis g), `SPEC-489` Nr. 2, Fälle
  `PERS-CT-23` bis `PERS-CT-26`).
- `origin/main` liegt seit `ac035252` weiter. Die Commits ändern keinen Code der beiden Ports; für `slice-150` kommen
  der Bericht von w1 und die Träger-Commits `53e54b2a`, `06d18a3a` hinzu. Der Report-Commit steht allein auf Markdown.

**Skill/Modell:** Verifier-Typ (Modul 11), claude-sonnet-5-5.

## Eingangs-Kontext

- `slice-150` §1 bis §3, §6 und die DoD in §2.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) samt Boundary und Negative.
- `SPEC-441` Nr. 5, Nr. 6, Nr. 9 (`PERS-CT-01` bis `-26`), Nr. 10; `SPEC-004` a), j), l); `SPEC-489` Nr. 2; `SPEC-386`
  Nr. 8 e) und Nr. 9 a); `SPEC-402` Nr. 3; `SPEC-279` Nr. 1; `SPEC-078`.
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- Review-Report `2026-12-04-slice-150-review`; Architect-Entscheid `67ac02a1`.
- Vorgänger-Grenzen: `slice-134` §3 (Spalte „nicht baubar“), `slice-135`, `slice-149` (Lehre der Verifikation),
  `slice-173` (Träger-Zeilen zu `DISCARDED`), Roadmap-Zeilen `wave-003-persistenz` und `wave-004-kern`.
- `AGENTS.md` §3.1 bis §3.8 und §4.

## Belege und was gefahren wurde

| Beleg | Befund |
|---|---|
| `make gates` im Wegwerf-Arbeitsbaum auf `ac035252` | Exit 0. `docs-check`, `architecture-check` und `solid-check` je 0 Befunde, `stempel-check` „Selbstprobe und Stempel gültig“. `make contract-test`: Status PASS, 207 Fälle PASS, 0 FAIL (frisch gefahren, nicht übernommen). Die Test-Tasks der Einheiten sind übernommen (43 Stempel `übernommen`, 2 Stichproben PASS); `git status` danach sauber. |
| `make durchstich` | Exit 0 im eigenen Lauf; `OutboxUndNeuberechnungsspeicherTest` 8 Tests, 0 Fehler (XML gelesen). |
| `make durchstich-keycloak` | Exit 0 im eigenen Lauf, `keycloakTest` ausgeführt. |
| `make durchstich-ganzer-weg` | Exit 0 im eigenen Lauf, `ganzerWegTest` ausgeführt. |
| Mutationen | 9 von 10 rot (6 am Testdouble, 3 am PostgreSQL-Adapter); M7 am Testdouble überlebt (V-8), siehe unten. |
| Zeilen ≤120 | In den hinzugefügten Zeilen von `blf/` und `referenzanwendung/` keine über 120 Zeichen (`git diff -U0`, gemessen). Review F-10 ist damit behoben. |
| `@Suppress`, `@SuppressWarnings`, `noqa`, `nolint` | Im Diff keine. `.a-check.yml`, `.d-check.yml`, `Makefile`, `repo.mk` und `tools/` unverändert. |
| Stempel (`AGENTS.md` §3.8) | `make stempel-check` Exit 0; mein `make gates` ließ `stempel/` unverändert, kein Stempel von Hand erkennbar. Die letzten zwei Commits (`beb40ac4`, `ac035252`) ändern allein `stempel/`. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | **Träger der Nachführung von `DISCARDED` am `RecalculationJobPort` ist ein Kreis, und das Double widerspricht der Spezifikation.** Plan §3 („Benannt“) schiebt Fixture, Szenarien und Double mit „Träger: Architect-Entscheid, danach `slice-173`“. Der Architect-Entscheid ist mit `67ac02a1` gefallen (`SPEC-489` Nr. 2 und `SPEC-441` Nr. 6 c): `list` ohne `status` führt jeden Zustand, auch `DISCARDED`). `slice-173` (offen) schließt den Gegenstand aber ausdrücklich aus: „Nicht hier: G-8 (`DISCARDED` in `RecalculationStatus`) — `slice-150`“ und „`DISCARDED` — `slice-172`, `slice-136`, `slice-150`“. Die Roadmap-Fortschreibung in `wave-002-ports` sagt dasselbe („die Zeilen für `auditVerification` und `DISCARDED` stehen in `slice-136` und `slice-150`“). Kein Slice trägt also das Nachziehen. Folge am Stand: `MemoryRecalculationJobs` filtert `DISCARDED` aus `list` und führt den Zustand als Zeichenkette, die Szenarien lesen `statusOf(...) == "DISCARDED"`; beides widerspricht der geltenden Fassung, und der Satz „Szenarien nennen ihn als Wert“ in Plan §1 stimmt nicht mit §3 überein. Die DoD sagt das Nachziehen nicht zu, die Zeile ist ein Befund am Plan und an den Trägern, nicht am Code. Das KDoc von `RecalculationJobPort` nennt die Grenze ohne Träger und mit „noch“. **Stand heute:** `53e54b2a` lässt `slice-173` den Gegenstand tragen (G-8 in §1, Roadmap und `wave-002-ports` nachgezogen); der Kreis ist aufgelöst, das KDoc bleibt bis `slice-173`. | `slice-150` §1 und §3 „Benannt“; `slice-173` §1; `wave-002-ports`; `SPEC-489` Nr. 2; `SPEC-441` Nr. 6 c); `AGENTS.md` §3.7 | `slice-150` §3 · „Träger: Architect-Entscheid, danach `slice-173`“ gegen `slice-173` · „G-8 … — `slice-150`“; `MemoryRecalculationJobs.kt` · `.filter { it.status != "DISCARDED" }`; `RecalculationJobs.kt` · „nennen `DISCARDED` noch als Namen“ | ja — `git grep -n DISCARDED` in beiden Plänen und im Double | Benannt statt gebaut ohne Träger (Kreis zwischen zwei Plänen) |
| V-2 | LOW | **Vier Spec-Lücken stehen als „Offen“ im Plan, ohne Träger und ohne Ausgang.** Plan §3 führt nach dem Architect-Entscheid weiter offen: (a) die sechs Operationen ohne Fixture-Zeile (`attachJobs`, `openCauses`, `removeOpenCauses`, `findBlock`, `blocksOf`, `removeBlock`), (b) die Typen `ActivationJob.cursor`, `sequence`, `baseline`, `changeId`, `jobs`, `OutboxEntry.traceContext`, (c) `unsent` und `unhandled` bei einer Zeile ohne gültiges `CauseSet`, (d) die Reihenfolge von `openActivations`, `blocksOf` und `openCauses`. Jede Zeile nennt die gewählte Lesart, keine nennt, wer sie schließt oder wann. Das Port-KDoc hält (c) ehrlich („legt die Spezifikation nicht fest“), die Fälle vergleichen (d) als Menge. §6 hat für sie keine eigene Zeile, nur den allgemeinen Ausgang „bei Closure“. | `slice-150` §3 „Lücken der Spezifikation“; `AGENTS.md` §3.7 (Grenze); Register-Klasse „Spec-Lücke ohne Träger“ | `slice-150` §3 · „Offen, keine Fixture-Zeile“, „Offen, Typen, die die Spezifikation nur nennt“, „Offen: `unsent` und `unhandled` bei einer Zeile“, „Offen: Reihenfolge von `openActivations`“ | ja — Lesen des Plans; Träger-Zeile fehlt | Spec-Lücke ohne Träger |
| V-3 | LOW | **KDoc des Doubles sagt das Gegenteil der geltenden Fassung.** „`putBlock` ohne `expectedVersion` legt den Vermerk an, wo keiner besteht, und ist sonst `false`; die Spezifikation legt das nicht fest.“ `SPEC-441` Nr. 6 d) legt es seit `67ac02a1` fest, und die Nacharbeit `33c23c1e` hat den Rest des Doubles daran ausgerichtet, dieses KDoc nicht. Es ist die Klasse von Review F-1 (Kommentar behauptet den Stand vor der Entscheidung), an einer Stelle, die der Review-Lauf nicht gesehen hat. | `AGENTS.md` §3.7; `SPEC-441` Nr. 6 d); Review F-1, F-9 | `MemoryRecalculationStoreBlocks.kt` · „die Spezifikation legt das nicht fest“ (Zeile 23) | ja — `git grep -n "legt das nicht fest"` | Kommentar behauptet Stand vor der Entscheidung |
| V-4 | LOW | **Zahl im Plan gegen den Bestand falsch, Mutationsprobe je Operation nicht belegt.** Plan §3 nennt „7 der Outbox, 17 der Neuberechnung“ für die Operationen, die den Mandanten halten müssen. Bestand: 7 neue Operationen der Outbox und 19 neue des Neuberechnungsspeichers (24 laut `SPEC-441` Nr. 6, davon `find`, `findByCause`, `insert`, `update`, `due` vorhanden). Welche zwei ausgenommen sind, nennt der Plan nicht. Die „Mutationsprobe je Operation“ (Review F-13, „Bericht“) liegt nicht im Plan vor; sie ist als Bericht zur Closure zugesagt, und der Bericht von w1 (F-4) trägt sie für die Operationen mit eigener Auswahlstelle nach. Ich habe eine Stichprobe gefahren (10, siehe unten), nicht 26. | `slice-150` §3 „Mutationsproben“; `AGENTS.md` §4 (Zahl nur, wenn ein Lauf sie hält); Review F-13 | `slice-150` §3 · „(7 der Outbox, 17 der Neuberechnung)“ | ja — Zählung der Operationen in `Persistence.kt` | Zahl im Plan nicht gegen den Bestand gehalten |
| V-5 | INFO | **Review F-11 (`eraseTenant` im Teil `RecalculationStoreInputs`) hat keinen Vermerk im Plan.** `SPEC-441` Nr. 6 führt `eraseTenant` wörtlich unter den Teil, und Nr. 6 f) begründet die gemeinsame Einheit („die vier Arten haben keinen gemeinsamen Träger“). Das KDoc des Teils nennt „das Löschen des Mandanten“ als Rolle. Der Stand folgt der Spezifikation; der Plan sagt nicht, dass F-11 damit beantwortet ist. Kein Träger nötig, solange der Architect Nr. 10 („Rolle je Teil, kein Rest“) nicht anders liest. | Review F-11; `SPEC-441` Nr. 6 f), Nr. 10 | `Persistence.kt` · `interface RecalculationStoreInputs` | nein | Rolle eines Teils gegen die Spezifikation |
| V-6 | INFO | **KDoc-Umbrüche lassen einzelne Wörter auf eigener Zeile.** In `RecalculationStoreKeyCases.kt` und `RecalculationStoreInputCases.kt` stehen „nach“, „bleibt“, „genau“ allein in einer Kommentarzeile, ebenso „ersetzt es“ im KDoc von `putBlock`. Der Text ist richtig, nur der Umbruch ist ein Rest des Nachziehens. | Wartbarkeit | `RecalculationStoreKeyCases.kt` · `unattachedCauses` ordnet / `nach` / `(changeId, …` | ja (Lesen) | Umbruch nach Nachzug |
| V-7 | INFO | **Die Stempel decken die Test-Tasks, nicht den Lauf des Verifiers.** Mein `make gates` hat 43 Stempel übernommen und zwei Einheiten als Stichprobe gefahren (Keycloak-Konnektor, IAM-Identität, beide PASS). Die Tests von `blf-engine`, `blf-process` und `blf-persistence-postgresql` liefen im Verifikations-Lauf nicht neu; sie ruhen auf den Stempeln von `ac035252` (nach [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) zulässig, `make stempel-check` grün). Die Wirkung der Änderung an ihren Aufrufern belegt der Durchstich. | [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) | `make gates`-Ausgabe · „Stichprobe rotiert nach dem Hash des Arbeitsbaums“ | ja | Grenze des Laufs |
| V-8 | MEDIUM | **Schlüsselfelder der Ordnung von `unattachedCauses` ohne Fall.** `PERS-CT-25` unterscheidet in den Einträgen allein `changeId` und `attributeId`; `objectId`, `relationTypeId` und `targetId` sind in allen Einträgen gleich. `SPEC-441` Nr. 6 e) legt die Folge `(changeId, objectId, attributeId, relationTypeId, targetId)` fest, und Plan §3 verlangt aus der Lehre von `slice-149` „für jede Operation, die nach Ziel, Attribut, Reihenfolge oder Mandant unterscheidet, ein Gegenbeispiel“. Mutation M7 (das Double vergleicht nur `changeId` und `attributeId`) lässt `make contract-test` grün (BUILD SUCCESSFUL); der Katalog hat keine Verletzung dafür. Ein Adapter mit anderer Feldfolge bestünde den Port, jeder Eintrag erschiene trotzdem genau einmal. Die Ordnung der Vermerke (`blocks`) ist nicht betroffen, dort unterscheiden sich `objectId` und `attributeId`. Dieselbe Klasse wie Review F-2 (Schlüsselteil), an einer Stelle, die der Review nicht sah. | `SPEC-441` Nr. 6 e) und Nr. 9 `PERS-CT-25`; `slice-150` §3 („Lehre der Verifikation von `slice-149`“); Review F-2 | `RecalculationStoreKeyCases.kt` · `openEntryKeys` (alle Einträge mit `O1` und gleichem `relationTypeId`/`targetId`); `MemoryRecalculationStoreInputs.kt` · `causeOrder` | ja — M7, `make contract-test` | Operation ohne unterscheidenden Fall (Schlüsselteil) |

## Verifikation je DoD-Zeile

Kästchen sind nicht gesetzt; die Spalte „Stand“ sagt, ob die Zeile auf dem verifizierten Stand hält.

| DoD-Zeile | Stand | Beleg |
|---|---|---|
| 1. `OutboxStore` und `RecalculationStore` tragen Operationen und Typen der Liste; Aufrufer nachgezogen; `make durchstich` grün; `DISCARDED` | bestätigt | Outbox 8 Operationen (`unsent`, `unhandled`, `markHandled`, `markSent`, `trace`, `purgeSent`, `eraseTenant`, `append`), `OutboxPosition`, `OutboxTrace`, `handledAt`, `traceContext`. Neuberechnung 24 Operationen in drei Teilen (10, 9, 5; `SPEC-441` Nr. 10 b) Wort für Wort), `ActivationJob`, `OpenInputCause`, `RecalculationBlock` mit `RecalculationBlockInput`. Aufrufer: `OutboxEventWriter`, `InMemory`, `UnusedStores`, `Events`, Referenzanwendung; in `iam/` und `blf-security` keine Nutzer. `make durchstich` eigener Lauf Exit 0. `RecalculationStatus.DISCARDED` im Typ. Rest siehe V-1. |
| 2. Fälle `PERS-CT-05`, `-12`, `-13`, `ISO-02`, `ISO-06`, `PERS-CT-18` grün gegen konformes Double, rot gegen Verletzung je Fall; „nicht baubar“-Teile von `slice-134` | bestätigt | `ContractGateTest`-Liste: `outbox-store` `PERS-CT-01`, `-05`, `-13`, `-18`, `-23`, `ISO-01`, `-03`, `-06`; `recalculation-store` `PERS-CT-01`, `-06`, `-12`, `-18`, `-24` bis `-26`, `ISO-01` bis `-03`, `-06`. Beide Ports tragen keinen Teil-Vermerk mehr. `make contract-test` 207 PASS; „jeder Fall jedes Ports ist durch eine Verletzung gedeckt“ und „jede eingespielte Verletzung ist in einem Port verbaut“ grün. Die Zeile ist erfüllt; die Lücke im Schlüssel der Einträge steht in V-8. Spalte „nicht baubar“ (`slice-134` §3): Vereinigung der Urheber (`PERS-CT-06`), `list`, `unattachedCauses`, `countQuarantined`, Aktivierungsaufträge, `markSent`, `markHandled`, `unsent`, `unhandled`, `trace` je gebaut. |
| 3. `make gates` grün | bestätigt | Eigener Lauf, Exit 0 (siehe Belege). |
| 4. Review durchgeführt, Report unter `docs/reviews/` | erfüllt | `docs/reviews/2026-12-04-slice-150-review.md`. Die MEDIUM F-1 bis F-3 sind behoben (Tabelle unten). |
| 5. Doku-Update | bestätigt | `harness/README.md` Zeile `make durchstich` nennt Aufträge und Outbox; `docs/user/eigenen-adapter-schreiben.md` nennt die Mittel `OutboxRows`. Die Zeile nennt keine Zahl. |
| 6. bis 9. (Closure-Notiz, Register, Risiken §6, Paarungen) | offen | §7 steht auf „offen bis zur Closure“, §6 trägt „Ausgang: bei Closure“. Vor der Closure erwartet. |

## Plan-vs-Code und Abgleich mit „Benannt“ / „NICHT“

- Jede Datei der Tabelle in §3 liegt im Diff (Persistence, RecalculationJobs-KDoc, Aufrufer in `blf-engine` und
  `blf-process`, beide PostgreSQL-Klassen, Durchstich-Test, Fälle und Doubles in `blf-testing`, `harness/README.md`,
  `stempel/`). Ausserhalb der Tabelle liegen allein `docs/user/eigenen-adapter-schreiben.md` (gedeckt durch die DoD
  „Doku-Update“) und die Zeilen des Plans selbst.
- Keine DoD-Zeile sagt zu, was §1 „Ausdrücklich NICHT“ oder §3 „Benannt statt gebaut“ ausschließt.
- **Gehalten:**
  - `ObjectStore`, `RelationStore` (`slice-149`), `RecordStore` (`slice-151`): im Diff nicht berührt.
  - Zustellen, Wiederholen, Konvergenz und der Aktivierungs-Worker: nicht gebaut; `OutboxEventWriter` schreibt
    `traceContext` weiter als `null`. Träger `wave-004-kern` steht in der Roadmap.
  - PostgreSQL-Adapter: die vierzehn Operationen der Neuberechnung und die fünf der Outbox ohne Schema werfen
    `UnsupportedOperationException` nach der Prüfung des Geltungsraums; das KDoc beider Klassen nennt die Grenze mit
    Träger `wave-003-persistenz`; der Durchstich-Test fährt alle 19 (Review F-4 behoben).
  - „Zyklus“ und „später zugestelltes Ereignis“ (Boundary und Negative der `LH-*`): Träger `wave-004-kern` im Plan.
- **Plan §1 gegen §3:** Der Abgrenzung §1 („Umsetzung durch den PostgreSQL-Adapter — `wave-003-persistenz`; hier allein,
  was das Schema des Durchstichs trägt“) stimmt mit §3 und dem Diff überein (Review F-6 behoben). Der Satz zu
  `DISCARDED` in §1 ist gegen §3 nicht widerspruchsfrei, siehe V-1.
- **Gebaut gegen Tabelle „Gebaut in diesem Lauf“:** Die Fallliste von §3 stimmt mit der Liste in `ContractGateTest`
  überein.

## Spezifikation: `SPEC-441` und Architect-Entscheid `67ac02a1`

| Stelle | Stand am Code | Beleg |
|---|---|---|
| Nr. 5 a) `purgeSent`: `sentAt` = `sentUntil` wird entfernt, ohne `sentAt` nie | bestätigt | `PERS-CT-23`; Verletzung `OUTBOX_PURGE_EXCLUSIVE` rot; Grenzfall mit `sentAt` vor, gleich, nach `sentUntil` und ohne; Mutation M4 rot |
| Nr. 5 b) `markHandled`/`markSent` mit unbekannter und fremder `eventId`: `false`, keine Ausnahme | bestätigt | `PERS-CT-23`; Verletzung `OUTBOX_MARK_UNKNOWN_THROWS` rot |
| Nr. 6 a) `completeJob`: entfernt `jobId` aus `jobs`, leere Liste entfällt, kein Zustand, keine Entfernung | bestätigt | `PERS-CT-24`; Verletzungen `COMPLETE_JOB_*` (fünf) rot; Mutation M6 rot |
| Nr. 6 b) Zählung: `IN_PROGRESS` in keiner Zählung, `unfinished` ohne `COMPLETED` und `DISCARDED` | bestätigt | `PERS-CT-24`; Durchstich-Test `countPending, countQuarantined und unfinished …`; Mutation P2 rot |
| Nr. 6 c) `list` ohne `status` führt jeden Zustand | bestätigt für `RecalculationStore`, offen für `RecalculationJobPort` | `PERS-CT-24`, Durchstich-Test `list ordnet nach der vorzeichenlosen jobId …`, Mutation P1 rot; Port siehe V-1 |
| Nr. 6 d) `putBlock` als Compare-and-Set | bestätigt | `PERS-CT-25`; Verletzungen `BLOCK_PUT_NULL_OVERWRITES`, `BLOCK_PUT_EXPECTED_CREATES`, `BLOCK_PUT_STALE_ACCEPTED`; KDoc des Doubles siehe V-3 |
| Nr. 6 e) Schlüssel und Ordnung (vorzeichenlos, UTF-8, fehlendes Feld zuerst, `after` ohne Eintrag) | bestätigt | `PERS-CT-25` mit `0x00`, `0x7f`, `0x80`, `0xff` und einem Zeichenpaar, das UTF-8 und UTF-16 unterscheidet; Verletzungen `KEY_TEXT_ORDER_UTF16`, `KEY_MISSING_LAST`, `UNATTACHED_AFTER_NEEDS_ENTRY`, `BLOCKS_AFTER_NEEDS_ENTRY` |
| Nr. 6 f) `eraseTenant`: je Zeile der vier Arten ein Datensatz, nichts halb | bestätigt | `PERS-CT-26` (4, 2, 0); Verletzungen `ERASE_COUNTS_NESTED`, `ERASE_LEAVES_HALF`, `ERASE_KEEPS_SIDE_RECORDS` |
| Nr. 9 `PERS-CT-23` bis `-26` | bestätigt | Alle vier im Gate-Bericht beider Ports; je Fall eine Verletzung im Katalog |
| Nr. 10 Teile eines Ports | bestätigt | Jobs 10, Inputs 9, Blocks 5, Port ohne eigene Funktion; Name beginnt mit dem Port; keine Fixture für Teile |
| `SPEC-004` a) `DISCARDED` | bestätigt im Typ | `RecalculationStatus`; Wirkung im `RecalculationRunner` ist `wave-004-kern` (Plan §3) |
| `SPEC-279` Nr. 1 | bestätigt | `.a-check.yml` unverändert, `make architecture-check` 0 Befunde |

## Review F-1 bis F-13 und Architect-Entscheid — Ausgang

| Review-Finding | Stand |
|---|---|
| F-1 Kommentare zu `DISCARDED` | behoben (`RecalculationJobScenarios.kt`, `MemoryRecalculationJobs.kt` nennen den Zustand als Namen). Die Folge für den Träger steht in V-1. |
| F-2 Aktivierungsaufträge mit verschiedener `packageId` | behoben: Fall in `RecalculationStoreInputCases` mit `contract-other-package`; Verletzung `ACTIVATION_KEY_WITHOUT_PACKAGE` färbt `PERS-CT-12` rot. |
| F-3 `after` eines entfallenen Eintrags | behoben über den Architect-Entscheid (Nr. 6 e)) und `PERS-CT-25`; Verletzungen `UNATTACHED_AFTER_NEEDS_ENTRY`, `BLOCKS_AFTER_NEEDS_ENTRY`. |
| F-4 Geltungsraum der nicht umgesetzten Operationen | behoben: der Durchstich-Test fährt alle 5 + 14 Operationen, je `UnsupportedOperationException` unter A und `ScopeViolation` unter B. |
| F-5 `update` des Adapters prüft den Mandanten nicht | behoben: `update` wirft `ScopeViolation` bei fremdem `tenantId`; Durchstich-Test `update und insert eines Auftrags eines anderen Mandanten …`. |
| F-6 Plan §1 gegen §3 | behoben (§1 nennt, was das Schema trägt). |
| F-7 Zustandsleser blind für Objekte | behoben: `PERS-CT-18` legt Urheber an `recalcObject(35)`/`(36)`, innerhalb von `RECALC_OBJECTS` (0 bis 60). |
| F-8 Teilweises Entfernen nach `markSent` | behoben: Verletzungen `OUTBOX_SENT_KEEPS_HEADERS`, `OUTBOX_SENT_KEEPS_TRACE_CONTEXT`; KDoc nennt kein `aggregateId` mehr. |
| F-9 Kommentar nennt Fall, den es nicht gibt | behoben: Plan-Lücken stehen als Lücke im KDoc, `purgeSent` gleich `sentUntil` hat `PERS-CT-23`, das KDoc von `ISO-03` nennt allein, was der Fall setzt. Rest: V-2 (c). |
| F-10 Zeilen über 120 | behoben, gemessen. |
| F-11 `eraseTenant` im Teil Inputs | durch den Wortlaut von `SPEC-441` Nr. 6 gehalten, ohne Plan-Vermerk: V-5. |
| F-12 Widerspruch im KDoc von `OutboxEntry` | behoben: „ändert den Inhalt einer Zeile nie, außer dass `markSent` ihn entfernt“. |
| F-13 Mutationsprobe je Operation, Doku | Doku behoben; die Probe je Operation steht aus (V-4). |
| Architect-Entscheid (acht Lücken, `PERS-CT-23` bis `-26`) | umgesetzt in Double, Fällen und Katalog (Tabelle oben); nicht nachgezogen: `RecalculationJobPort` (V-1). |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `Persistence.kt`: Namen, Parameter, Typen und Reihenfolge der 8 + 24 Operationen gegen `SPEC-441` Nr. 5 und Nr. 6 | geprüft, ohne Befund. |
| `OutboxStore`-Double: `unsent` (Ordnung, `after`, `handledAt`), `unhandled`, `trace` ohne `causes`, `markSent` entfernt Inhalt, `purgeSent` mit `limit` und Zahl | geprüft, ohne Befund. M3 und M4 rot. |
| `RecalculationStore`-Doubles (Jobs, Inputs, Blocks): Zählungen, `list`, `unfinished`, `completeJob`, Schlüssel der Aktivierungsaufträge, `attachJobs` (nur beim ersten Mal, leer entfällt), `eraseTenant` | geprüft, ohne Befund bis auf V-3 und V-8. M1, M2, M5, M6 rot, M7 überlebt. |
| PostgreSQL-Adapter: `trace`, `eraseTenant` (Outbox und Aufträge), `list` (vorzeichenlose `uuid`-Ordnung, `after` exklusiv), Zählungen, `unfinished`; Mandantenfilter je Abfrage | geprüft, ohne Befund. P1 bis P3 rot. |
| `OutboxEventWriter` schreibt `traceContext` als `null` | geprüft; Träger `wave-004-kern`, im Plan genannt. |
| Hard Rules `AGENTS.md` §3.2 (Suppression), §3.3 (Move und Inhalt getrennt; kein Move im Slice-Diff), §3.4 (`spec/` im Slice-Diff unverändert), §3.6 (keine Schwelle gesenkt), §3.8 (Stempel) | geprüft, ohne Befund. |
| `AGENTS.md` §4: Zeile von `make durchstich` nachgezogen, keine Zahl in Target-Zeile oder Sensor-Beschreibung | geprüft, ohne Befund. Die Zahlen in Test-KDoc („24 Operationen“, „vierzehn“) trifft der Bestand; „24“ hält `oracle(operations.size == OPERATIONS)`, „vierzehn“ hält nur das Lesen (stimmt). |
| Kommentare nach §3.7 im Diff (Konjunktiv über verworfene Alternative, abwesender Text, Meilenstein-Kennungen) | geprüft; Befunde V-1 („noch“), V-3. `wave-003-persistenz` im KDoc der Adapter ist Träger-Zeiger (Klasse „Grenze“), kein Verstoß. |
| `make docs-check-host` des Slice-Stands (`make gates`) | Exit 0, 0 Befunde. |

## Mutationen (selbst gefahren, auf `ac035252`, Wegwerfkopie, nach jeder Mutation zurückgesetzt)

10 Mutationen, 9 rot, 1 überlebt (M7). M1 bis M7 über `make contract-test` (Gradle `contract`), P1 bis P3 über
`make durchstich`.
Keine der Mutationen steht im Katalog der eingespielten Verletzungen: Sie ändern das Double bzw. den Adapter
unbedingt, nicht hinter einem `Defect`.

| Nr. | Mutation | Rot unter |
|---|---|---|
| M1 | `countPending`/`countQuarantined` des Doubles lesen Aufträge aller Mandanten | `ContractGateTest` (konformes Double fällt durch) |
| M2 | `removeOpenCauses` des Doubles ignoriert den Mandanten | `ContractGateTest` |
| M3 | `trace` des Doubles sucht die `eventId` über alle Mandanten | `ContractGateTest` |
| M4 | `purgeSent` des Doubles: `sentAt` = `sentUntil` bleibt stehen (`isBefore` statt `!isAfter`) | `ContractGateTest` |
| M5 | `findBlock` des Doubles liest Vermerke aller Mandanten | `ContractGateTest` |
| M6 | `completeJob` des Doubles wirkt auf Einträge aller Mandanten | `ContractGateTest` |
| M7 | `causeOrder` des Doubles vergleicht nur `changeId` und `attributeId` (ohne `objectId`, `relationTypeId`, `targetId`) | **überlebt**: `make contract-test` grün (V-8) |
| P1 | PostgreSQL `list`: `after` einschließlich (`job_id >=`) | `OutboxUndNeuberechnungsspeicherTest` · `list ordnet nach der vorzeichenlosen jobId …` |
| P2 | PostgreSQL `countPending`/`countQuarantined`: `status <>` statt `status =` | `OutboxUndNeuberechnungsspeicherTest` · `countPending, countQuarantined und unfinished …` |
| P3 | PostgreSQL `trace` ohne Prüfwert (`messageDigest` fehlt) | `OutboxUndNeuberechnungsspeicherTest` · `trace …` (drei Tests) |

Grenze: M1 bis M6 färben das Gate rot, ich habe nicht je Mutation den einzelnen Fall bestimmt. Je Operation habe ich
nicht gefahren (26 Operationen, 9 Proben, V-4).

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 (V-1, V-8) |
| LOW | 3 (V-2, V-3, V-4) |
| INFO | 3 (V-5, V-6, V-7) |

**Finding-Klassen dieses Laufs:** Benannt statt gebaut ohne Träger · Spec-Lücke ohne Träger · Operation ohne
unterscheidenden Fall (Schlüsselteil) · Kommentar behauptet Stand vor der Entscheidung · Zahl im Plan nicht gegen den
Bestand gehalten · Rolle eines Teils gegen die Spezifikation · Umbruch nach Nachzug · Grenze des Laufs

## Verdikt

**Code-Konformität:** bestätigt, mit einer Lücke im Fall (V-8). DoD-Liefer-Punkte 1 und 2 sind erfüllt, Punkt 3 bis 5
ebenso; alle drei Durchstiche und `make gates` sind im eigenen Lauf grün; 9 von 10 Mutationen sind rot. Die
Review-Befunde F-1 bis F-13 sind behoben oder haben einen Ausgang (F-11, F-13 mit Rest), der Architect-Entscheid ist in
Double, Fällen und Katalog umgesetzt.

**Zu klären vor der Closure (Planner):**
- **V-8 (MEDIUM):** Ein Fall, der `objectId`, `relationTypeId` und `targetId` in der Ordnung von `unattachedCauses`
  unterscheidet, und eine Verletzung im Katalog dafür. Das ist Code des Slice, kein Planner-Vorgang.
- **V-1 (MEDIUM, inzwischen durch `53e54b2a` aufgelöst):** Das Nachziehen von `RecalculationJobPort` auf `DISCARDED`
  (Fixture, Szenarien, Double, `list` ohne `status`) hatte keinen Träger: Plan §3 nannte `slice-173`, `slice-173`
  nannte `slice-150`. Jetzt trägt `slice-173` den Gegenstand (G-8 in dessen §1); §3 und §6 von `slice-150` sagen den
  Ausgang bei der Closure.
- **V-2:** Für die vier „Offen“-Zeilen einen Träger bzw. Ausgang benennen oder an den Architect geben.
- **V-3:** Das KDoc von `MemoryRecalculationStoreBlocks` an `SPEC-441` Nr. 6 d) angleichen.
- **V-4:** Die Zahl „17“ gegen den Bestand halten oder nennen, welche zwei Operationen ausgenommen sind; den Bericht der
  Mutationsprobe je Operation mit der Closure ablegen.
- Die offenen DoD-Punkte 6 bis 9 (Closure-Notiz, Register, §6-Ausgänge, Paarungen) bleiben Closure-Pflicht. Das
  Kästchen von `slice-150` setzt der Implementer bei der Closure; `w3` schließt.

**Nicht bestätigt (Grenzen des Laufs):**
- Eine Mutationsprobe je Operation (V-4) und der einzelne Fall je Mutation M1 bis M7.
- Die Tests von `blf-engine`, `blf-process` und `blf-persistence-postgresql` als frischer Lauf (V-7); belegt über
  Stempel und Durchstich.
- Ein Lauf der Fälle gegen den PostgreSQL-Adapter über Subjects: laut Plan §3 Träger `wave-003-persistenz`.

**Übergabe an den Planner:** V-8 und V-2 bis V-4 vor der Closure (V-1 ist aufgelöst). Die Wegwerfkopie der Mutationen
ist entfernt; die Mutationsprotokolle liegen außerhalb des Repos.

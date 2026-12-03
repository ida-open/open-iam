# Review-Report: slice-134 (Verifikation) — 2026-12-03

**Review-Art:** Verifikation (Modul 11) — Code, Spec und Doubles gegen DoD, Plan, `SPEC-441`, `SPEC-081`, `SPEC-078`,
`SPEC-087`, `SPEC-121` und die Entscheidungen des Plans; Frage: Bauen wir es richtig? Kein Code-Review, keine
Validierung.

**Gegenstand:** slice-134 auf `origin/main` (Stand `66d04917`, nach `git pull`); Bau 43112d7c (Gerüst und Fälle
0c2e8ef7, Berichtstest 8daaf673, Sperrfall 41c5df9c), Review-Report `2026-12-03-slice-134-review` (26e60af5, 0 HIGH,
13 MEDIUM, 5 INFO), Spec-Entscheide d0e280f5 (`SPEC-441` Nr. 3 f), Nr. 6, `SPEC-078`), Träger-Nachzug 06349ef0,
Nacharbeit a4736e05 (Testkit 55525d7f, Probe und Doku 74c6276e, Stempel a4736e05), Plan-Stand 66d04917.

**Skill:** `.claude/agents/verifier` (Modul 11) · **Maschine:** w1 — andere Maschine als der Bauer (Bau und Review:
Subagenten von w3); die Verifikation ist ein Verifier-Subagent in frischem Kontext · eigener Wegwerf-Worktree
`../open-iam-ver134` auf `66d04917` (Zweig `ver134`), Mutationen dort, nie in `/Development/open-iam`.
**Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:** 2026-12-03

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-134`, `SPEC-441`,
> [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)), `make <target>` und
> Baseline-Stellen als Tag + Pfad in Inline-Code (`v7.0.0` · `regelwerk/modul-11-verification.md`). Das Feld `Pfad`
> nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan slice-134 (§1 bis §8) und die Träger `slice-135`, `slice-138`, `slice-140` bis `slice-143`, `slice-147`
- Review-Report `2026-12-03-slice-134-review` mit F-1 bis F-18
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
- `SPEC-441` Nr. 2 g), Nr. 3 f), Nr. 4 c) und e), Nr. 6, Nr. 9; `SPEC-078`; `SPEC-081`; `SPEC-087`; `SPEC-121` Nr. 4;
  `SPEC-299` Nr. 2; `SPEC-500`; `SPEC-304` Nr. 1
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
- `AGENTS.md` (§3.2, §3.7, §3.8, §4, §6)

**Läufe dieses Verifiers** (alle im Wegwerf-Worktree, `HEAD` = `66d04917`, Arbeitsbaum danach sauber):

- `make contract-test` (fährt `make test` vorab): Exit 0, Bericht `PASS`, 38 Fälle `PASS`, 0 `FAIL`, 11 mit
  Teil-Vermerk; Gradle-Teil 57 s.
- `make contract-test-probe`: Exit 0, 10 Fälle, 0 anders als erwartet.
- `make gates` im Worktree (eigener Nachweis unter dessen `.harness/state/`, der gemeinsame Nachweis im Hauptbaum blieb
  unberührt): Exit 0, `gates-passed.head` = `66d04917`; darin `solid-check` 0 Befunde, `stempel-check` gültig,
  `contract-test` wie oben.
- Mutationen: 14 (unten), 13 rot, 1 überlebt (V-4).
- Nicht gefahren: die drei Durchstich-Targets (Docker bei anderen; V-1).

---

## Bestätigte DoD-Zeilen (Behauptung gegen Beleg)

| DoD-Zeile | Urteil | Beleg des Verifiers |
|---|---|---|
| 1 Einstieg je Port mit Mitteln für `initialState`, Lesen, Fehlerinjektion; `make contract-test` mit Bericht nach `SPEC-081`, Exit 0, 1, 2, in `make gates`, Zeile in §Sensors | bestätigt | zehn Einstiege `run(adapterId, factory)` mit Subject (Leser `OutboxReader`, `AuditReader`, `ContractFaults`, `SecretVault`); Bericht trägt `gate`, `status`, je Befund `ruleId`, `portId`, `modul`, `ergebnis`, `art`, `teil`, `exceptionId`; `contract-test` steht in `GATE_CHECKS` (`repo.mk`), Zeile in `harness/README.md` §Sensors und `docs/developer/bauen-und-testen.md`; Exit 0 (Lauf), 1 und 2 (Mutationen M2, M8; Probe 10 Fälle) |
| 2 Fälle `PERS-CT`, `ISO-01` bis `ISO-07`, `SPV-CT-01` bis `-03`, `CLK-CT-01` grün gegen das vertragskonforme Double, rot unter Verletzung, soweit die Signaturen tragen; Teil-Fall mit Vermerk `teil`, Rest in §3 mit Träger | bestätigt, mit V-2 | 38 Fälle `PASS`; je Fall durch eine Verletzung gedeckt (`ContractViolationTest`: Liste der Verletzungen, Deckung je Port, jede Verletzung verbaut); 11 Teil-Vermerke im JSON und `(Teil)` im XML; Rest steht in §3 mit Träger `slice-135` bis `slice-143`; Restwortlaut der DoD siehe V-2 |
| 3 `make gates` grün | bestätigt, selbst gefahren | Exit 0 im Worktree auf `66d04917`; der Nachweis des Bauers im Hauptbaum nennt denselben Commit |
| 4 Review mit Report | bestätigt | `docs/reviews/2026-12-03-slice-134-review.md`, 0 HIGH, 13 MEDIUM; Ausgang je Finding siehe unten |
| 5 Doku-Update | bestätigt | `harness/README.md` §Sensors (zwei Zeilen), `docs/developer/bauen-und-testen.md` (zwei Zeilen), keine Zahl aus dem Bestand in den Target-Zeilen (`AGENTS.md` §4) |
| 6 bis 9 (Closure-Notiz, Register, Risiko-Ausgänge, Paarungen) | offen, erwartet | §7 steht auf „offen bis zur Closure“; unter `observations/` liegt kein Beleg zu `slice-134`; alle sechs Risiken in §6 tragen einen Ausgang (zwei entfallen, vier weiter offen mit Träger oder Trigger) |

## Review F-1 bis F-18: behoben oder mit Ausgang

| ID | Urteil | Beleg |
|---|---|---|
| F-1 | behoben bis auf Rest (V-2) | DoD trägt „soweit die Signaturen des Ports den Teil tragen“ und den Vermerk `teil`; ganze Fälle `PERS-CT-05`, `-13`, `ISO-05` stehen nicht im Wortlaut |
| F-2 | behoben | 11 Fälle tragen `teil` (u. a. `PERS-CT-12`, `PERS-CT-07`, `ISO-07`); `ContractGateTest` prüft den Vermerk |
| F-3 | behoben | JSON führt `portId`; `classname` = `adapterId.portId`; Test „alle Ports unter einer adapterId“ hält die Eindeutigkeit |
| F-4 | behoben | `SPEC-441` Nr. 6 nennt Ordnung `nextRunAt`, dann `jobId` (vorzeichenlos); Fall `dueOrdersTiesByJobId`; Mutationen M3 und `DUE_ORDER_BY_JOB_ID` rot |
| F-5 | behoben, mit V-7 | Entwurf trägt den Mandanten des Geltungsraums; Test mit `TenantChecking`-Adapter besteht |
| F-6 | behoben | `SPEC-441` Nr. 3 f) legt den Geltungsraum fest; Ereignis der Installation in `slice-055` §3 getragen |
| F-7 | behoben | `ISO-06` in `slice-135` (Kettenkopf, Löschprotokoll) und `slice-138`; `ISO-08`, `ISO-09` in `slice-142` und `slice-140` |
| F-8 | behoben | Fall `causesAreUnited` in `PERS-CT-06`; Verletzungen `FOR_UPDATE_NOT_LOCKED` und `FOR_UPDATE_READS_BEFORE_LOCK` rot |
| F-9 | behoben | `Arrival.reached()` vor dem beobachteten Aufruf; Test „langsame Verbindung“ mit `LOCK_NOT_HELD` |
| F-10 | behoben, Lesart offen (V-3) | verstrichene Frist und `IOException` oder `UNAVAILABLE` sind `ERROR`, Exit 2 (Mutation M8: Exit 2); die vom Fall selbst gehaltene Frist bleibt `FAIL` |
| F-11 | behoben | KDoc von `UnitOfWorkSubject`: Mandanten ohne Mandantensatz, `ISO-07` legt ihn an; gleich `TenantRegistrySubject` |
| F-12 | behoben | `ContractGateTest` vergleicht die Kennungen je Port gegen eine feste Liste (`assertEquals(expectedFixtures, byPort)`) |
| F-13 | behoben | `make contract-test-probe`, 10 Fälle; fünf Mutationen des Skripts rot (S1 bis S5) |
| F-14 | Ausgang in §6 | „weiter offen“ mit Trigger; gemessen: Gradle-Teil 57 s, wie im Plan |
| F-15 | behoben für die Zeilen des Slice | `gradle.sh` Zeilen 13, 65, 155 sind Bestand vom 2026-12-01 (`git blame`), nicht von `slice-134`; Rest siehe V-6 |
| F-16 | behoben | Doubles folgen dem Vertrag: `insert` des `ObjectStore` überschreibt nicht, Scope-Prüfung bei `TENANT(t)`, `list` nach UTF-8-Bytefolge; Beobachter siehe V-4 und V-8 |
| F-17 | behoben | Meldung nennt die Ausnahme der wartenden Transaktion |
| F-18 | Ausgang in §6 und Spec | `SPEC-078` lässt den Fall als Code zu; der Ort der Doubles ist „entfallen“ bestätigt |

## Doubles gegen die Spezifikation

| Zusage | Double | Urteil |
|---|---|---|
| `SPEC-441` Nr. 2 g): Geltungsraum `TENANT(t)` nimmt allein `t` | `requireScope` in jeder Operation der Stores (`ObjectStore`, `RelationStore`, `OutboxStore`, `RecalculationStore`, `RecordStore`) und `requireSet` in `TenantRegistry`; Meldung ohne Mandant | im Code für alle Operationen; beobachtet nur am `ObjectStore` (V-4, M1 rot, M9 überlebt) |
| Nr. 3 f): `find`, `insert` in `INSTALLATION` jeder Satz, in `TENANT(t)` allein `t`; `list` allein in `INSTALLATION` | `MemoryTenantRegistry`, fünf Verletzungen `REGISTRY_*` | bestätigt, je Verletzung rot |
| Nr. 3 e): `list` aufsteigend nach UTF-8-Bytefolge; ohne `state` auch `DELETED` | `compareUnsigned` über UTF-8; Fall `orderedList` | bestätigt; M4 (Collator) rot, Gleichheit von UTF-16 und UTF-8 siehe V-8 |
| Nr. 4 c): `insert` überschreibt nicht, `UNIQUENESS_VIOLATED` | `MemoryObjectStore.insert` wirft bei belegtem Schlüssel | bestätigt; M2 (Überschreiben) rot allein durch `MemoryDoublesTest`, kein Fall beobachtet es |
| Nr. 4 e): Kennung ordnet als vorzeichenlose Bytefolge | `unsignedUuidOrder` für `bySource`, `byTarget`, `due` | bestätigt; M3 (`UUID.compareTo`) rot |
| Nr. 6: `due` ordnet `nextRunAt`, Gleichstand `jobId`, `limit` nennt die ersten dieser Ordnung; gesperrte Aufträge fehlen | `dueOrder`, Schleife über Kandidaten mit `tryAcquireExclusive` | bestätigt; `DUE_ORDER_BY_JOB_ID`, `DUE_TIE_BY_SIGNED_ID`, `DUE_IGNORES_LIMIT`, `DUE_IGNORES_LOCKS` je rot |
| `TenantRegistry`-Fälle `PERS-CT-01`, `-11` (Teil), `ISO-07` (Teil) | drei Fälle, Teil-Vermerke „ohne update, version und locks“ und „ohne SUSPEND“ | bestätigt gegen die Signatur von `blf-api` (kein `update`) |
| `SPEC-500`: `SPV-CT-01` bis `-03`, `CLK-CT-01` | vier Arten, zwei `scope`, Wechsel, unbekannte und nicht erreichbare Referenz ohne Wert in der Meldung; vier Zeitpunkte ohne Zwischenspeicher | bestätigt, je Fall durch eine bis vier Verletzungen gedeckt |

## Mutationen (Wegwerf-Worktree, je danach `git checkout`)

| Nr. | Mutation | Ergebnis |
|---|---|---|
| S1 | `contract-test.sh`: Zweig `FAIL` endet mit Exit 0 | Probe rot (2 Fälle) |
| S2 | Zweig „Bericht `PASS`, Gradle rot“ endet mit Exit 2 | Probe rot (1 Fall) |
| S3 | Zweig `ERROR` und unbekannter Status endet mit Exit 1 | Probe rot (3 Fälle) |
| S4 | `rm -rf "$bericht"` entfällt | Probe rot („Bericht eines früheren Laufs“) |
| S5 | fehlender Bericht endet mit Exit 1 | Probe rot (3 Fälle) |
| M1 | `requireScope` ohne Wirkung | Exit 1; Gate-Fall rot, `MemoryDoublesTest` rot |
| M2 | `ObjectStore.insert` überschreibt | Exit 1 über „Bericht `PASS`, Gradle rot“; nur `MemoryDoublesTest` rot |
| M3 | Gleichstand von `due` nach `UUID.compareTo` (vorzeichenbehaftet) | Exit 1; `PERS-CT-12` rot |
| M4 | `TenantRegistry.list` nach `Collator` statt nach Bytefolge | Exit 1; `PERS-CT-11` rot |
| M5 | Katalog: eine Verletzung (`VALUE_CACHED`) aus `ContractViolationTest` gestrichen | Exit 1; „durch eine Verletzung gedeckt“ und „verbaut“ rot |
| M6 | Orakel „veraltete Version ist true“ aus `ObjectStoreContract` entfernt | Exit 1; `STALE_VERSION_ACCEPTED` bleibt nicht rot |
| M7 | `ContractReport`: leerer Bericht nicht `ERROR` | Exit 1; `ContractReportTest` rot |
| M8 | `stillWaiting` immer falsch | Exit 2 (Status `ERROR`); `ContractGateTest` und `ContractViolationTest` rot |
| M9 | `RelationStore.insert` ohne `requireScope` | **überlebt**: Exit 0, 38 Fälle `PASS`, kein Test rot (V-4) |

## Hinweise des Bauers

| Nr. | Hinweis | Bewertung |
|---|---|---|
| 1 | Ein Timeout, den der Fall selbst hält, bleibt `FAIL` mit Exit 1 statt `ERROR` mit Exit 2 | Lesart tragfähig, aber nicht festgelegt. `SPEC-087` sagt „Ein Timeout … ist `ERROR`, nicht `PASS`“ ohne Ausnahme; `SPEC-121` Nr. 4 trennt Befund (1) von Werkzeugfehler (2). Hält der Fall die Sperre selbst und der Adapter antwortet nicht, ist das Ausbleiben die beobachtete Verletzung (`ISO-06`: kein Warten auf den Kopf von A); jede andere Frist ist `ERROR`. Der Plan führt es in §6 mit Ausgang „weiter offen“ und Trigger; die Doku-Zeilen sagen mehr (V-3) |
| 2 | Doubles werfen eigene Fehlertypen `ScopeMismatch` und `MemoryUniquenessViolation`, Träger `slice-135` | tragfähig: `blf-api` führt keinen Typ, `SPEC-441` Nr. 2 g) sagt „ein Fehler“; die Typen liegen in der Test-Quelle, nicht in der API. Folge: Das Orakel der Fälle nimmt jede Ausnahme außer `TransactionFailed` und `ContractError` als Fehler des Geltungsraums (V-5) |
| 3 | `tools/repo/gradle.sh` Zeilen über 120 | Bestand: Zeilen 13, 65, 155 stammen aus Commits vom 2026-12-01; die beiden Kommentarzeilen des Slice (122, 130 Zeichen laut Review) sind umbrochen (V-6 für den Rest) |
| 4 | Zahlen in der Doku nur, wenn ein Lauf sie hält | bestätigt: Weder `harness/README.md` noch `docs/developer/bauen-und-testen.md` noch die Skript-Köpfe nennen eine Zahl aus dem Bestand; die Probe zählt ihre Fälle im Lauf |

## Belegstand

| Prüfung | Ergebnis |
|---|---|
| Belegstand Vorfahr von `main` | `a4736e05` ist Vorfahr von `66d04917` (`git merge-base --is-ancestor`) |
| Nicht-Markdown-Dateien seit `a4736e05` | keine (`git diff --name-only a4736e05 HEAD`, ohne `.md`: leer) |
| Durchstiche auf `a4736e05` | Behauptung des Bauers (Exit 0); Log oder Ausgabe liegt dem Verifier nicht vor (V-1) |
| `make gates` auf `66d04917` | selbst gefahren, Exit 0 |
| Stempel (`AGENTS.md` §3.8) | `test-blf-testing-jdk21` und `-jdk25` stehen in Commits, die allein `stempel/` ändern; `make test` im Worktree übernahm sie, der Baum blieb sauber; `make stempel-check` gültig |
| Suppression (`AGENTS.md` §3.2) | keine in `blf/testing/blf-testing` |
| Zeilen über 120 in `src/main` | keine |
| Kommentare (`AGENTS.md` §3.7) | Stichprobe aller KDocs der Verträge und der Skript-Köpfe gegen den Code: ohne Befund; keine Konjunktiv-Abwägung über eine verworfene Alternative |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Der Slice ändert Nicht-Markdown außerhalb der ausgenommenen Verzeichnisse (`blf/testing`, `tools/repo`, `repo.mk`); der Beleg der drei Durchstich-Targets mit Exit 0 liegt dem Verifier nicht vor: Kein Log mit Commit im Repo, kein Eintrag in §7 (steht auf „offen bis zur Closure“), die Targets liefen auf Maschine w3. Der Stand `a4736e05` ist Vorfahr, und seit ihm ändert keine Nicht-Markdown-Datei; trägt der Beleg, deckt er `66d04917`. Eine Behauptung ohne Bestätigung. | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); Verifier-Zusage dieses Repos | `docs/plan/planning/in-progress/slice-134-contract-test-geruest-und-faelle-der-vorhandenen-ports.md` · „§7 Closure-Notiz“ | nein — `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` auf einem Stand, der ab `a4736e05` ohne Nicht-Markdown-Änderung liegt, mit Log und Commit | Durchstich-Beleg nur als Behauptung |
| V-2 | LOW | Die DoD nennt `PERS-CT` der vorhandenen Persistenz-Ports samt `ISO-01` bis `ISO-07` und schränkt auf „soweit die Signaturen des Ports den Teil tragen“ ein; ganze Fälle fehlen im Bericht (`PERS-CT-05` und `-13` des `OutboxStore`, `ISO-05`), die „Benannt statt gebaut“ und §3 führen. „Teil“ deckt Fall-Teile, nicht ganze Fälle; der Restwortlaut sagt zu, was der Plan als benannt führt. Ein Befund an der DoD, nicht am Code. | `BEO-ALL/dod-sagt-ungebautes-zu`; Plan §3 „Benannt statt gebaut“ | `docs/plan/planning/in-progress/slice-134-contract-test-geruest-und-faelle-der-vorhandenen-ports.md` · „soweit die Signaturen des Ports den Teil tragen“ | ja — Kennungen der DoD gegen die 38 Kennungen des Berichts | DoD-Zeile sagt zu, was der Plan als benannt führt |
| V-3 | LOW | Die Doku sagt, eine verstrichene Frist sei `ERROR` und Exit 2; ein Timeout, den der Fall selbst hält (Sperre des Falls, Signal des Adapters), ist im Code `FAIL` mit Exit 1. §6 des Plans nennt die Ausnahme, die beiden Doku-Zeilen nicht. | `AGENTS.md` §3.7; `SPEC-087`; `SPEC-121` Nr. 4 | `docs/developer/bauen-und-testen.md` · „eine verstrichene Frist und nicht erreichbare Infrastruktur sind Exit 2“ | ja — Fall mit `LOCK_NOT_HELD` und blockierendem Double gegen die Zeile | Doku sagt mehr als der Code |
| V-4 | LOW | Die Geltungsraum-Prüfung der Doubles (`SPEC-441` Nr. 2 g)) ist für `RelationStore`, `OutboxStore`, `RecalculationStore` und `RecordStore` ohne Beobachter: Entfällt sie in `RelationStore.insert` (M9), bleibt jeder Test grün; `MemoryDoublesTest` prüft sie allein am `ObjectStore`. Der Ausgang „entfallen“ des ersten Risikos in §6 („die Mutationen am Double sind rot“) trägt für den Katalog der Fälle, nicht für diese Eigenschaft der Doubles. Folgenlos für die heutigen Fälle. | `BEO-ALL/tragende-stelle-ohne-fall`; Plan §6 | `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryStores.kt` · `tx.requireScope(tenantId)` in `MemoryRelationStore.insert` | ja — Mutation M9 auf `66d04917` | Double-Eigenschaft ohne Beobachter |
| V-5 | INFO | Die Fälle `PERS-CT-11` nehmen für „Fehler des Geltungsraums“ jede Ausnahme außer `TransactionFailed` und `ContractError`, geprüft wird allein, dass die Meldung den fremden Mandanten nicht nennt; ein Adapter mit einem anderen Fehler (etwa SQL) besteht. Folge der fehlenden Typ-Deklaration; Träger `slice-135` im Plan. | `SPEC-441` Nr. 2 g); Plan §6 | `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/TenantRegistryContract.kt` · `failure !is TransactionFailed && failure !is ContractError` | ja — Double mit `IllegalStateException` statt `ScopeMismatch` | — |
| V-6 | INFO | Neue Zeilen über 120 Zeichen: `repo.mk` Zeilen 97, 101, 109 (Bestand führt weitere, bis 204) und sieben Zeilen in `src/test` von `blf-testing` (`MemoryDatabase`, `MemoryPersistence`, `MemorySecretsAndClock`). `src/main`: keine. | Reviewer-Skill LOW „Kotlin-Zeile über 120 Zeichen“ (Geltung `src/main`) | `repo.mk` · `contract-test: ## Faelle der Driven Ports` | ja — Zeilenlänge | — |
| V-7 | INFO | Plan §3 sagt, die Fälle der Kette der Installation „tragen den Mandanten nicht“; der Code setzt für das Ereignis der Installation `tenantId` = `contract-installation`, weil `AuditEventDraft` kein Feld `installationId` führt (KDoc nennt es). Abweichung Plan gegen Code ohne Wirkung auf Verträge; Träger ist `slice-055` §3. | `SPEC-123`; Plan §3 | `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/AuditLogContract.kt` · `TenantId("contract-installation")` | nein — Lesung Plan §3 gegen Code | — |
| V-8 | INFO | `TenantId` erlaubt allein `[A-Za-z0-9_-]`; für diese Zeichen sind UTF-8-Bytefolge und UTF-16-Ordnung gleich. Eine Mutation auf UTF-16 wäre äquivalent und bleibt grün; der Fall prüft die Ordnung nach Schreibweise, Sonderzeichen und Ziffern (M4 rot). | `SPEC-441` Nr. 3 e) | `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/TenantRegistryContract.kt` · `"-dash", "0num", "Zeta", "_under", "alpha"` | nein — Lesung | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Berichtsform `ContractReport` (`SPEC-081`: `gate`, `status`, `ruleId`, `modul`, `ergebnis`, `exceptionId`; dazu `portId`, `art`, `teil`; JUnit-`classname` je Port) | geprüft, ohne Befund |
| Exit-Zweige von `tools/repo/contract-test.sh` (0, 1, 2) und Probe | geprüft, ohne Befund; fünf Mutationen rot |
| Doubles `ObjectStore`, `RelationStore`, `OutboxStore`, `RecalculationStore`, `RecordStore`, `TenantRegistry`, `AuditLog`, `SecretProvider`, `Clock` gegen `SPEC-441`, `SPEC-500` | geprüft, ohne Befund außer V-4 |
| Katalog `ContractViolationTest` (jeder Fall gedeckt, jede Verletzung verbaut, Menge der roten Fälle gleich) | geprüft, ohne Befund; M5, M6 rot |
| `harness/README.md` §Sensors, `docs/developer/bauen-und-testen.md` | geprüft, ohne Befund außer V-3; Zeile im selben Commit wie das Target, Bindung nennt ADR und `LH-*` |
| Spezifikation im Diff (`d0e280f5`) | geprüft, ohne Befund; keine ADR-, Slice- oder Wellen-Kennung in den geänderten Stellen, Historie-Zeile ohne Verweis nach unten |
| Stempel, Suppression, Kommentar-Regel, Zeilenlänge `src/main` | geprüft, ohne Befund |
| Träger in `slice-135`, `slice-138`, `slice-140` bis `slice-143` | geprüft, ohne Befund; `ISO-06` und `ISO-08`, `ISO-09` stehen dort |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Durchstich-Beleg nur als Behauptung · DoD-Zeile sagt zu, was der Plan als benannt
führt · Doku sagt mehr als der Code · Double-Eigenschaft ohne Beobachter

## Verdikt

**Merge-blockierend:** nein für den Code — 0 HIGH, die DoD-Zeilen 1 bis 5 sind am Stand `66d04917` bestätigt, die 18
Findings des Reviews sind behoben oder tragen einen Ausgang. **Die Closure blockiert V-1:** Der Beleg der drei
Durchstich-Targets mit Exit 0 braucht Log und Commit (oder einen Lauf auf dem Stand der Closure); trägt er `a4736e05`
oder später, deckt er den Stand, weil seither keine Nicht-Markdown-Datei geändert ist. V-2 bis V-4 sind vor oder mit der
Closure zu beantworten (DoD-Wortlaut schärfen, die beiden Doku-Zeilen um die Ausnahme ergänzen, einen Fall oder Test für
den Scope-Check der übrigen Stores in `slice-135` benennen); V-5 bis V-8 sind Hinweise.

**Übergabe:** Findings gehen an den Planner (V-2) und den Implementer (V-1, V-3, V-4); die Lesart zu Hinweis 1 (Timeout
des Falls) bleibt beim Architect. Die **Finding-Klassen** gehen in die Slice-Closure §7 und von dort in den Zähler.
Dieser Report ist ein **Lauf-Beleg**; die Validierung (Bauen wir das Richtige?) ersetzt er nicht.

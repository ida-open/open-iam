# Review-Report: slice-136 (Verifikation) — 2026-12-04

**Review-Art:** Verifikation (Modul 11) — Code und Spec gegen DoD, Plan und die Entscheidungen; Frage: Bauen wir es
richtig? Kein Code-Review, keine Validierung.

**Gegenstand:** slice-136 auf Zweigspitze `0e8da2f1` (`origin/slice-136`); Review-Report
`2026-12-04-slice-136-review` (0 HIGH, 7 MEDIUM, 2 LOW, 4 INFO), Nacharbeit bis `0e8da2f1`. Der Implementer fuhr Gates
und Durchstiche auf `ec24726d`; `0e8da2f1` ändert gegenüber `ec24726d` allein Plan §3 (eine Datei), dieser Lauf fuhr
beides auf `0e8da2f1` selbst.

**Skill:** keiner (Verifier-Rolle) · Gleiche Maschine, anderer Kontext (frischer Verifier-Lauf; Worktree
`open-iam-slice-136` gelesen und gefahren, Mutationen in einer Wegwerfkopie des committeten Stands, danach entfernt).
**Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:** 2026-12-04

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-136`, `SPEC-482`,
> [ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md)), `make <target>`
> und Baseline-Stellen als Tag + Pfad in Inline-Code. Das Feld `Pfad` nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan slice-136 (§1 bis §3, §6), die Lücken G-1 bis G-11, die Träger-Vorschläge (1) bis (4), die Zusagen mit
  Träger `slice-136` aus `slice-135` (§7) und `slice-140` (G-2)
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) (`Proposed`),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
- Spezifikation auf `origin/main` (nach `git fetch` gelesen, `origin/main` steht auf `5303ae80`): `SPEC-458`,
  `SPEC-207`, `SPEC-222` Nr. 3 bis 6, `SPEC-123`, `SPEC-481`, `SPEC-482`, `SPEC-300` Nr. 2 e), `SPEC-480` Nr. 6 f),
  `SPEC-428` Nr. 1, `SPEC-304` Nr. 1
- Review-Report `2026-12-04-slice-136-review`
- `AGENTS.md` (§3.2, §3.7, §3.8, §4, §6)

**Läufe dieses Verifiers:**

- `make gates` im Worktree auf `0e8da2f1`: Exit 0 im ersten Lauf (kein `NoSuchFileException`); `contract-test`
  Status PASS, 232 Fälle PASS, 0 FAIL (`blf-testing` 232, `open-iam-testing` 0); `solid-check` 0 Befunde;
  `docs-check` 0 Befunde (1472 Dateien); `stempel-check` gültig; danach Arbeitsbaum sauber (der Lauf schrieb keinen
  Stempel um).
- Die Änderung berührt Dateien außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/`, die keine
  Markdown-Datei sind (`blf-api`, `blf-testing`). Beleg nach
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), nacheinander auf
  `0e8da2f1` gefahren: `make durchstich` Exit 0, `make durchstich-keycloak` Exit 0, `make durchstich-ganzer-weg`
  Exit 0 (die Test-Tasks `durchstichTest`, `keycloakTest`, `ganzerWegTest` liefen, nicht „up to date“).
- Mutationsprobe in einer Wegwerfkopie (`git worktree` des Stands, je ein Eingriff, `bash tools/repo/contract-test.sh`,
  danach zurückgesetzt): sieben von acht Eingriffen werden rot gesehen, einer überlebt (Tabelle unten, V-2).
- Zeilenlänge der Kotlin-Dateien des Diffs per `awk` (V-1), Konfliktmarker (`git grep '<<<<<<<'` außerhalb
  `.harness/baseline`: kein Treffer), Suppression (`@Suppress`, `@SuppressWarnings`, `noqa`, `nolint` in den
  hinzugefügten Zeilen: kein Treffer), Zellenlänge in `harness/README.md`, Commit-Nachrichten gegen `SPEC-*`/`ARC-*`.
- `make docs-check-host` auf den Stand mit diesem Report: 0 Befunde.
- Belegstand: `0e8da2f1` und der Beleg-Commit `ec24726d` liegen nicht auf `main`; der Zweig wird nicht neu aufgesetzt,
  der Merge-Commit auf `main` nimmt beide als Vorgänger auf (V-6). `origin/main` ist vier Commits weiter
  (`slice-143`, allein `iam/ports/open-iam-api`, `.a-check.yml`, dessen Plan und Stempel); `git merge-tree` meldet
  keinen Konflikt, die Spezifikation ist seit dem Stand des Zweigs unverändert (`git diff HEAD origin/main -- spec`
  leer).

| Eingriff (Wegwerfkopie) | Ergebnis |
|---|---|
| `expectManipulation` akzeptiert jeden Befundcode statt `HASH_MISMATCH` | rot: `EntryViolationTest` `LIFE_FINDING_DROPPED`, `LIFE_FINDING_WRONG_CODE` |
| Zeile mit leeren Daten in `AKP-CT-01` gelöscht | rot: allein `AuditViolationTest` `SIGN_EMPTY_DATA` |
| Zweig `SHA256withECDSAinP1363Format` in `verifies` gelöscht | rot: `AuditViolationTest` (mehrere Verletzungen, deren Menge die Fälle der Signatur nennt) |
| `FindingCode.HASH_MISMATCH` mit Schwere `NOTICE` | rot: `ContractGateTest` (konformes Double) und `EntryViolationTest` |
| `expectIntact` ohne den Ausschluss von `NOT_EXECUTED` | rot: `EntryViolationTest` `LIFE_NOT_EXECUTED_MIXES` |
| Orakel „ohne `RestoreNotice` fehlt `auditVerification`“ in `FLC-SC-02` gelöscht | rot: `EntryViolationTest` `LIFE_VERIFICATION_WITHOUT_RESTORE` |
| `expectManipulation` ohne `result == FINDINGS` | rot: `EntryViolationTest` `LIFE_FINDING_RESULT_OK` |
| Zeile `expectSignature(installation, "inst-ec", payload)` in `AKP-CT-01` gelöscht | **überlebt**: Exit 0, kein Test rot (V-2) |

---

## Findings

Keine Verletzung der DoD, des Plans oder einer Entscheidung; keine HIGH und keine MEDIUM. Die Nacharbeit zum Review
ist am Quelltext und an Läufen belegt (Abschnitt „Befunde des Reviews“); drei LOW und vier INFO bleiben.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Drei neue Zeilen in `EntryViolationTest.kt` haben 123, 125 und 126 Zeichen (Zeilen 135, 142, 145; die Aufrufe von `life(...)` für `LIFE_VERIFICATION_NO_INSTALLATION`, `_NAMED_TENANTS_ONLY`, `_TENANT_ID_MISSING`). Die Nacharbeit hat F-8 des Reviews (`AuditViolationTest`) behoben und dieselbe Klasse in der Datei daneben neu erzeugt. | Reviewer-Skill, LOW „Kotlin-Zeile über 120 Zeichen“; `AGENTS.md` §4 | `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/EntryViolationTest.kt` · „EntryDefect.LIFE_VERIFICATION_NAMED_TENANTS_ONLY, "FLC-SC-08", "FLC-SC-09", "FLC-SC-10", "FLC-SC-11", "FLC-SC-12","“ | ja — `awk 'length($0)>120'` auf die Datei; kein Gate hält die Grenze | Zeile über 120 Zeichen in neuer Testzeile |
| V-2 | LOW | Die Zeile `expectSignature(installation, "inst-ec", payload)` in `AKP-CT-01` ist durch keine Verletzung aus `AuditDefect` gedeckt: Mit ihr gelöscht bleibt alles grün (Exit 0). Sie ist die einzige Prüfung der Signatur von `ECDSA_P256` der Installation, und Plan §3 nennt „auch `ECDSA_P256` der Installation“ als Teil des Falls; die Beleg-Behauptung „ohne den Zweig `r‖s` fällt `ContractGateTest`“ trägt (siehe Tabelle), die Zeile selbst färbt aber keine Verletzung rot. | Reviewer-Skill, MEDIUM „Tragende Stelle ohne Fall“ (hier als LOW: der Zweig `r‖s` und der Fall sind belegt, die Zeile ist es nicht einzeln) | `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/AuditKeyContract.kt` · „expectSignature(installation, "inst-ec", payload)“ | ja — Mutation der Zeile; Verletzung „`sign` der Installation mit `ECDSA_P256` liefert eine fremde Signatur“ | Zeile eines Falls ohne Verletzung, die sie rot färbt |
| V-3 | LOW | Die Überschrift der Lücken in Plan §3 sagt „Träger-Vorschlag je Zeile“. G-8 (Kennungen `AKP-CT-04` und `ISO-01`), G-9 (Reihenfolge des Berichts) und G-11 (Art der Ausnahme von `sign`) tragen keinen; die Vorschläge (1) bis (4) nennen G-1, G-7, G-2, G-3, G-6 und G-10. G-4 und G-5 brauchen keinen (keine Lücke, folgenlos). Kein Verbraucher hängt daran (die Szenarien vergleichen nach `tenantId`, die Fälle nehmen jede Ausnahme), sie bleiben aber ohne Ort, an dem der Architect sie entscheidet. | Reviewer-Skill, MEDIUM „DoD-Zeile sagt zu …“ analog (Überschrift sagt zu, was die Zeilen nicht haben); Klasse im Register: `uebergebener-befund-ohne-traeger` | `docs/plan/planning/in-progress/slice-136-audit-und-aussteller-ports.md` · „**Spec-Lücken (nicht erfunden; gewählte Form; Träger-Vorschlag je Zeile):**“; „(3) ein Slice für die Entscheidungen des Architect zu G-2, G-3, G-6 und G-10“ | nein | Lücke ohne Träger-Vorschlag trotz Zusage der Überschrift |
| V-4 | INFO | Ein zweiter Review-Lauf über die Nacharbeit fehlt (das Review hatte F-1 bis F-7 als merge-blockierend geführt). Dieser Report liest F-1 bis F-13 am Quelltext und mit Läufen nach (Abschnitt „Befunde des Reviews“); er ersetzt kein Review. | `AGENTS.md` §6 (Rollenfolge) | `docs/reviews/2026-12-04-slice-136-review.md` · „**Merge-blockierend:** ja für F-1“ | ja — Lauf des Reviewers auf `0e8da2f1` | Nacharbeit zu einem MEDIUM ohne zweiten Lauf |
| V-5 | INFO | `ISO-01` im Port `audit-key` ist der Name des Falls, nicht der Wortlaut aus `SPEC-304` Nr. 1 („Lesen nach Kennung und Auflisten“); die Liste der Ports dort, für die das Testkit die Isolationsfälle führt, nennt `AuditKeyProvider` nicht (wohl `PseudonymKeyProvider` und `LookupKeyProvider`, deren `ISO-01` derselben Form folgt: `LookupKeyContract`). DoD Zeile 2 sagt „`ISO-01` für `AuditKeyProvider`“ zu und der Plan benennt die Wahl als G-8; der Fall ist gebaut und belegt. | `SPEC-304` Nr. 1; `SPEC-299` Nr. 2 b) | `docs/plan/planning/in-progress/slice-136-audit-und-aussteller-ports.md` · „`ISO-01` dieselbe `keyId` in A, B und der Installation sind drei Schlüssel“ | nein | Fallname außerhalb der Liste der Spezifikation, im Plan benannt |
| V-6 | INFO | Der Beleg des Laufs nennt `ec24726d`; der Commit liegt nicht auf `main`, und `origin/main` ist inzwischen vier Commits weiter. Der Plan begründet es (Zweig wird nicht neu aufgesetzt, der Commit löst als Vorgänger des Merge-Commits auf `main` auf; so gingen die Zweige bis `slice-166` nach `main`). Die Aussage trägt allein für einen Merge ohne Rebase; der Review-Report vom selben Tag nennt dagegen „der Zweig wird beim Merge neu aufgesetzt“. Die Frist bis dahin trägt kein Gate. | `AGENTS.md` §6 (Beleg mit Commit) | `docs/plan/planning/in-progress/slice-136-audit-und-aussteller-ports.md` · „der Zweig wird nicht neu aufgesetzt, der Commit löst als Vorgänger des Merge-Commits auf dem Hauptzweig auf“ | ja — `git merge-base --is-ancestor <hash> origin/main` nach dem Merge | Beleg-Commit löst erst nach dem Merge auf |
| V-7 | INFO | DoD Zeile 3 schließt mit „die Spec-Lücke G-1 steht im Bericht“; welcher Bericht gemeint ist, sagt die Zeile nicht (G-1 steht in Plan §3 unter „Spec-Lücken“ und im Report des Reviews als F-10). | `modul-05-planning-harness.md` §Ziel-Form: Slice (DoD-Zeilen prüfbar) | `docs/plan/planning/in-progress/slice-136-audit-und-aussteller-ports.md` · „die Spec-Lücke G-1 steht im Bericht“ | nein | DoD-Verweis ohne Ziel |

## Befunde des Reviews (F-1 bis F-13)

| Befund | Stand | Beleg |
|---|---|---|
| F-1 (MEDIUM, Orakel verlangt keinen Befund, wo die Spezifikation `RESTORE_GAP` ausweist) | behoben | `expectIntact` prüft allein „kein Befund der Schwere `MANIPULATION`“ und „nicht `NOT_EXECUTED`“; das Double nennt `RESTORE_GAP` (`NOTICE`) in jeder Kette (`SPEC-222` Nr. 5 (d), Nr. 4 f)). Die Verletzung `LIFE_RESTORE_GAP_AS_MANIPULATION` (Lücke als `CHAIN_BROKEN`) färbt `FLC-SC-09` bis `-12` rot. Nicht zu locker: `expectManipulation` verlangt `FINDINGS` und `HASH_MISMATCH` als `MANIPULATION` in der veränderten Kette (Mutationen 1, 4, 7 rot), und eine unversehrte Kette mit einem Befund `MANIPULATION` fällt durch (`LIFE_FINDING_MIXES_TENANTS`, `LIFE_RESTORE_GAP_AS_MANIPULATION`). Nicht zu eng: weitere Befunde neben `HASH_MISMATCH` und `RESTORE_GAP` lässt das Orakel zu, das Ergebnis `OK` oder `FINDINGS` bei `NOTICE` wird nicht verlangt (G-6). |
| F-2 (MEDIUM, Zusage aus `slice-135` §7 ohne Träger) | behoben mit Vermerk | Plan §3 „Benannt statt gebaut“ führt Cursor, `headAuditId`/`headHash` (nicht nullbar, `SPEC-222` Nr. 2 d)), `AuditHead` und `records` mit unbekanntem `after` (G-10, Vorschlag (3) → Fall in `PERS-CT`). |
| F-3 (MEDIUM, Träger von G-1 und G-7 ohne Slice) | behoben mit Träger-Vorschlag | Vorschläge (1) bis (3) im Plan; kein Slice in `open/` auf `origin/main` führt die fünf Ports (`git grep`), die Closure legt sie an (offen, siehe DoD). V-3 für G-8, G-9, G-11. |
| F-4 (MEDIUM, DoD weiter als §3) | behoben | DoD Zeile 3 sagt keine Szenarien der Driving Ports zu und nennt `ISO-09` als Fall des Driving Adapters (Träger `slice-152`); Zeile 2 nennt `AKP-CT` und `ISO-01` für `AuditKeyProvider`. Beide stimmen mit §3 überein. |
| F-5 (MEDIUM, `slice-152` nennt den Port nicht) | behoben als Vorschlag | Vorschlag (4): der Satz für `slice-152` §1 und der Start-Trigger `slice-136`; `slice-152` selbst ist nicht geändert (der Lauf legt keinen Slice an; ändert die Closure). |
| F-6 (MEDIUM, `NOT_EXECUTED` ohne Fall) | behoben | `FLC-SC-12`: A und die Installation ohne geladenen Schlüsselbestand sind genau `ChainVerification(tenantId, NOT_EXECUTED)`, die Initialisierung wird `READY`, B bleibt unversehrt; vier Verletzungen (`LIFE_NOT_EXECUTED_AS_OK`, `_DROPS_CHAIN`, `_MIXES`, `_FAILS_INITIALIZATION`) färben allein `FLC-SC-12`; Mutation 5 rot. |
| F-7 (MEDIUM, leere Daten ohne Verletzung) | behoben | Verletzung `SIGN_EMPTY_DATA` färbt allein `AKP-CT-01`; Mutation 2 rot. |
| F-8 (LOW, Zeile 121 in `AuditViolationTest`) | behoben, Klasse neu in `EntryViolationTest` | keine Zeile über 120 in `AuditViolationTest`; V-1. |
| F-9 (LOW, Beleg-Commit löst nicht auf) | behoben mit Vermerk | Beleg nennt `ec24726d` und die Begründung; V-6. |
| F-10 (INFO, Lücken-Lesarten) | übernommen | G-4 als „keine Lücke“, G-9 als lesbar (Szenarien vergleichen nach `tenantId`), G-5 folgenlos. |
| F-11 (INFO, Zweige ohne Fall) | behoben bis auf V-2 | `r‖s`: das Double signiert `ECDSA_P256` der Installation in dieser Form, Mutation 3 rot; Schlüssel `ECDSA_P256` der Installation: `inst-ec` (V-2); Orakel „Kette nicht mehrfach“: `LIFE_VERIFICATION_DUPLICATES_CHAIN` färbt `FLC-SC-08` bis `-12`. |
| F-12 (INFO, KDoc-Zusagen ohne Fall) | behoben | `keys` für einen Geltungsraum ohne Schlüssel: Zeile in `AKP-CT-04`, Verletzung `KEYS_THROW_WITHOUT_KEYS`; die Gleichheit der Ausnahme von `sign` für fremden und unbekannten Schlüssel steht als G-11. |
| F-13 (INFO, Folgen) | übernommen | [ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) `Proposed`, Plan §6 führt das Risiko. |

## DoD Punkt für Punkt

Kästchen setzt dieser Report nicht; „erfüllt“ heißt: am Code belegt.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| 1. Sechs Ports mit den Typen ihrer Signaturen; `InitializationReport.auditVerification` | erfüllt | `AuditKeyProvider` (`keys`, `sign`), `AuditQueryPort.list(context, cursor, limit)`, `AuditVerifier`, `AuditRetention` mit `RetentionReport { archived, removed, finding?, verification? }`, `IssuerRejectionPort.record(issuer, principalId, tenantId?, correlationId)`, `IssuerKeyRecordPort.isRecorded(tenantId, issuer, minBits)` stehen in `blf-api`, Namen, Operationen, Parameter und Fehlerlisten wie `SPEC-458`, `SPEC-481`, `SPEC-482`, `SPEC-300` Nr. 2 e), `SPEC-480` Nr. 6 f); `AuditSigningKey` führt die acht Felder von `SPEC-222` Nr. 6 a), `FindingCode` alle zehn Codes mit Schwere nach Nr. 4 e) und f), `ChainVerification` die Felder nach Nr. 4 und die Form von `NOT_EXECUTED` (Nr. 4 g)); `AuditRecovery` ist Vertrag, kein Port (`SPEC-482` Nr. 6). `auditVerification: List<ChainVerification>? = null` steht nach `restoreId` und vor `tlsDeviations`, wie `SPEC-428` Nr. 1 ordnet; die Grenze „ohne `auditVerification`“ im KDoc ist durch die Zusage ersetzt. `a-check` (in `make gates`) bestanden. |
| 2. `AKP-CT`, `ISO-01` und die Szenarien zu `auditVerification` grün gegen ein konformes, rot gegen ein verletzendes Double | erfüllt | grün: `ContractGateTest` (232 Fälle, `audit-key` mit `AKP-CT-01` bis `-04` und `ISO-01`, `framework-lifecycle` mit `FLC-SC-01` bis `-12`); rot: `AuditViolationTest` (17 Verletzungen, Mengen gleich) und `EntryViolationTest` (18 neue Verletzungen, Mengen gleich), im Gate gelaufen; sieben von acht Mutationen rot, eine überlebt (V-2). Die Orakel von `FLC-SC-09` bis `-12` lassen jede Umsetzung nach `SPEC-222` Nr. 5 und `SPEC-482` Nr. 5 bestehen, die `RESTORE_GAP` ausweist (F-1). |
| 3. Keine Contract-Szenarien der Driving Ports; `ISO-09` Träger `slice-152`; G-1 im Bericht | erfüllt | §3 „Benannt statt gebaut“ führt dasselbe; keine Szenarien der fünf Driving Ports im Diff; `ISO-08` und `ISO-09` nicht gebaut. V-7 (Verweis „im Bericht“). |
| 4. `make gates` grün | erfüllt | Exit 0 auf `0e8da2f1`, siehe Läufe. |
| 5. Review durchgeführt, Report liegt vor | erfüllt | `2026-12-04-slice-136-review` (0 HIGH, 7 MEDIUM, 2 LOW, 4 INFO); zweiter Lauf fehlt (V-4). |
| 6. Doku-Update | offen bei Closure | `harness/README.md` §Sensors nennt in der Bindung von `make contract-test` [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität); geändert ist allein die Spalte Bindung (die Zelle der Spalte Vertrag hat 199 Zeichen, unverändert), keine Zahl aus dem Bestand; ob weitere Doku nötig ist, entscheidet die Closure-Notiz. |
| 7. Closure-Notiz mit Steering-Loop-Lerneintrag | offen | §7 steht auf „offen bis zur Closure“. |
| 8. Beobachtungs-Register fortgeschrieben | offen | kein Eintrag unter `docs/plan/planning/observations/` im Diff; die Klassen des Reviews und dieses Reports gehen mit der Closure ins Register. |
| 9. Risiken aus §6 mit Ausgang | offen | alle drei stehen auf „bei Closure“; das zweite (Spec-Lücken) ist gemessen (G-1 bis G-11), das dritte ([ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) `Proposed`) bleibt offen. |
| 10. Paarungen (Anker · Folge-Slice · Register) | offen | Folge-Slices (1) bis (4) sind Vorschläge, keiner angelegt (kein Slice in `open/` führt die fünf Driving Ports); Anker und Register bei der Closure. |

## Plan gegen Code

| Plan §3 | Code |
|---|---|
| `blf-api/src/main`: vier Dateien (`AuditKeys.kt`, `AuditQuery.kt`, `AuditVerification.kt`, `IssuerPorts.kt`) | stimmt; Typen wie in der Tabelle „Gebaut“, `AuditEntry` trägt `AuditEvent` unverändert. |
| `Lifecycle.kt`: Feld `auditVerification` | stimmt; das KDoc nennt die Zusage statt der alten Grenze. Das Feld hat einen Vorgabewert, im Bestand liegt kein positionaler Aufrufer ab dem siebten Parameter. |
| `blf-api/src/test`: Form von `ChainVerification` und Schwere der `FindingCode` | stimmt (`AuditVerificationTest`). |
| `blf-testing/src/main`: `AuditKeyContract`, `LifecycleScenarios` | stimmt: `AKP-CT-01` bis `-04` und `ISO-01`; `FLC-SC-02` um die Prüfung, neu `-09` bis `-12`; `LifecycleFixture` um `restoredTenants`, `tamperChain`, `leaveKeysUnloaded`. |
| `blf-testing/src/test`: `MemoryAuditKeys`, `AuditDefect`, `AuditMemoryContracts`, `AuditViolationTest`, `MemoryLifecycle`, `EntryDefect`, `EntryViolationTest`, `EntryMemoryContracts`, `ContractGateTest` (zwei Stellen) | stimmt; `FLC-SC-%02d` reicht bis 12, `audit-key` steht im Bericht und in der Liste der Kennungen. |
| `harness/README.md`: Bindung nennt [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), keine Zahl | stimmt. |
| `stempel/` | allein geschrieben vom Lauf (nur Pfade unter `stempel/` neben Code, Plan, Report und README im Diff; `make stempel-check` gültig, nach `make gates` kein geänderter Stempel). |
| Keine Änderung in `blf-model`, `blf-security`, `blf-engine`, Aufrufern, `referenzanwendung` | stimmt; der Diff berührt keinen dieser Pfade. |
| „Ausdrücklich NICHT“ (`AuditChainStore`, Umsetzung in `blf-security`, OIDC-Adapter) | nichts davon im Diff; der Diff ändert keine Datei unter `spec/`. |
| „Benannt statt gebaut“ | nichts in der DoD zugesagt, was dort steht: Szenarien der Driving Ports, `ISO-08`/`ISO-09`, Bericht gegen echte Kette (`E2E-028`), Logeintrag `ERROR`, Cursor und `AuditHead`. |
| Nicht im Plan, aber im Diff | allein der Review-Report; die Änderung von `InitializationReport` ist in §1 und §3 benannt (G-2 aus `slice-140`). |

## Spezifikation gegen Code

`SPEC-458` (Port, Pflichtfälle `-01` bis `-03`: je `ED25519` und `ECDSA_P256`, nicht in `keys` eines anderen
Geltungsraums
und `sign` wirft, Ausnahme bei nicht erreichbarer Verwaltung, nie leerer Bestand als Erfolg), `SPEC-222` Nr. 2 bis 6
(Prüfpunktfelder, Befundcodes und Schwere, Form von `NOT_EXECUTED`, Restore je Mandant des wiederhergestellten
Satzes und der Installation, Schlüssel je Mandant, `AuditSigningKey`), `SPEC-207` (Verfahren; die Form der
„losgelösten Signatur“ lässt die Spezifikation offen, der Fall nimmt DER und `r‖s`, das KDoc nennt es, G-3),
`SPEC-482` Nr. 1 bis 7 (Ports ohne Sicherheitskontext, `RetentionReport`, Befunde der Restore-Prüfung je Mandant und
für die Installation ohne `tenantId`, ohne `RestoreNotice` fehlt das Feld, ein Befund lässt die Initialisierung nicht
scheitern, Fehlerlisten), `SPEC-481` (Typen und Fehler; Cursor ohne Szenario, G-1), `SPEC-300` Nr. 2 e)
(`IssuerRejectionPort`
mit Signatur und Fehlern), `SPEC-480` Nr. 6 f) (`IssuerKeyRecordPort`, fail-closed bei nicht lesbarer Kette),
`SPEC-428` Nr. 1 (Feldfolge von `InitializationReport`): Ports, Typen, KDoc und Szenarien stimmen überein; kein
Widerspruch zwischen den Stellen gefunden. `SPEC-123` ist am Typ `AuditEvent` aus `slice-135` nicht erfüllt
(Felder `lifecycle` u. a. fehlen); das ist G-7 des Plans, benannt, nicht Gegenstand dieses Slice.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Kommentare (`AGENTS.md` §3.7) | geprüft, ohne Befund — KDoc der Ports und des Testkits nennt Zusage, Grenze und Kopplung im Indikativ; keine verworfene Alternative im Konjunktiv, kein Verweis auf Review-Befund oder Slice; die Kopplungsaussage in `AuditViolationTest` (`AKP-CT-02` bis `-04` enden mit einer Signatur, `AKP-CT-03` liest vor dem Ausfall) stimmt mit dem Code überein. |
| Suppression (`AGENTS.md` §3.2) | geprüft, ohne Befund. |
| Stempel (`AGENTS.md` §3.8) | geprüft, ohne Befund — `make gates` ändert nach dem Lauf keine Datei unter `stempel/`, `make stempel-check` Exit 0; am Diff nicht beweisbar, dass kein Stempel von Hand entstand; `make test` übernahm 42 von 44 Einheiten und fuhr zwei Stichproben (jeweils `PASS`). |
| Zahlen im Bestand (`AGENTS.md` §4) | geprüft, ohne Befund — die Zeile von `make contract-test` nennt keine Zahl; die Zahlen dieses Reports stammen aus den hier gefahrenen Läufen. |
| Gemeinsame Dateien (`ContractGateTest`, `EntryMemoryContracts`, `harness/README.md`) | geprüft, ohne Befund — je eine Ergänzung (Port im Bericht, `FLC-SC` bis 12, Bindung), kein Eingriff in fremde Zeilen; Merge mit `origin/main` ohne Konflikt. |
| Konfliktmarker | geprüft, ohne Befund — `git grep '<<<<<<<'` außerhalb `.harness/baseline` ohne Treffer. |
| Decken-Regel (`AGENTS.md` §3.4) | geprüft, ohne Befund — keine Commit-Nachricht des Zweigs gegenüber `origin/main` nennt eine `SPEC-*`- oder `ARC-*`-Kennung, jede nennt `slice-136` oder eine `LH-*`-Kennung; der Diff ändert keine Spec-Datei. |
| Hard Rules §3.1, §3.3, §3.5, §3.6 | geprüft, ohne Befund — keine Host-Toolchain vorausgesetzt, kein `git mv`, keine ADR geändert, keine Schwelle gesenkt. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 3 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Zeile über 120 Zeichen in neuer Testzeile · Zeile eines Falls ohne Verletzung, die sie
rot färbt · Lücke ohne Träger-Vorschlag trotz Zusage der Überschrift · Nacharbeit zu einem MEDIUM ohne zweiten Lauf ·
Fallname außerhalb der Liste der Spezifikation, im Plan benannt · Beleg-Commit löst erst nach dem Merge auf ·
DoD-Verweis ohne Ziel

## Verdikt

**Merge-blockierend:** nein. Die DoD-Punkte 1 bis 5 sind am Code und an Läufen erfüllt; `make gates` und die drei
Durchstiche sind auf `0e8da2f1` Exit 0. Die Punkte 6 bis 10 (Doku-Update, Closure-Notiz, Register, Risiken, Paarungen)
stehen offen und gehören der Closure; V-1 und V-2 behebt der Implementer vor der Closure (zwei Zeilen umbrechen, eine
Verletzung für die Signatur der Installation), V-3 und V-7 beim Nachzug des Plans, die Träger (1) bis (4) legt die
Closure an. Nach dem Merge von `origin/main` (vier Commits, kein Konflikt) läuft `make gates` einmal neu.

**Übergabe:** Befunde gehen an den Implementer; V-3 und V-5 zusätzlich als Träger- und Lückenfragen an den Planner
(G-8, G-9, G-11) und an den Architect (G-8: Aufnahme von `AuditKeyProvider` in die Liste von `SPEC-304` Nr. 1). Die
Finding-Klassen gehen in die Slice-Closure §7. Dieser Report ersetzt kein Review der Nacharbeit (V-4).

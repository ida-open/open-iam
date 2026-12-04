# Slice slice-136: Ports des Audits und der Aussteller: Lesen, Prüfen, Aufbewahren, Schlüsselbestand

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität);
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) (Scope);
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-481` · `SPEC-482` · `SPEC-458` · `SPEC-300` · `SPEC-480` · `SPEC-222` · `SPEC-279` ·
`SPEC-428` · `SPEC-304` · `SPEC-207`

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-136

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Ports rund um die Audit-Kette stehen nach der Spezifikation in `blf-api`: `AuditQueryPort` (`SPEC-481`),
`AuditVerifier` und `AuditRetention` samt Vertrag `AuditRecovery` (`SPEC-482`), `AuditKeyProvider` (`SPEC-458`),
`IssuerRejectionPort` (`SPEC-300` Nr. 2) und `IssuerKeyRecordPort` (`SPEC-480` Nr. 6 f)). Die Fälle `AKP-CT` (`SPEC-458`
Nr. 5) laufen gegen Testdoubles; für die Driving Ports stehen die Contract-Szenarien, die ihr Abschnitt nennt.

Dazu trägt `InitializationReport` das Feld `auditVerification` vom Typ `ChainVerification` (`SPEC-482` Nr. 4,
`SPEC-428` Nr. 2): `slice-140` hat den Bericht von `FrameworkLifecycle` ohne dieses Feld gebaut, weil der Typ zu diesem
Slice gehört (dort Lücke G-2); hier entsteht der Typ, und der Bericht nimmt das Feld auf.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `AuditChainStore` und die Persistenz-Ports — `slice-135`; diese Ports lesen und prüfen auf ihm.
- Umsetzung in `blf-security` und die Prüfoperation — `wave-004-kern`; hier allein Deklaration, Fälle, Doubles.
- Der OIDC-Adapter, der `IssuerRejectionPort` ruft — `wave-006-adapter`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die sechs Ports stehen mit den Typen ihrer Signaturen (`SPEC-279` Nr. 2 e)); Name, Operation und Fehlercodes
      entsprechen den genannten `SPEC-*`; `InitializationReport.auditVerification` führt `ChainVerification`.
- [x] `AKP-CT` (`SPEC-458` Nr. 5) und `ISO-01` für `AuditKeyProvider` laufen im Gerüst von `slice-134` grün gegen ein
      vertragskonformes Testdouble, rot gegen eines mit Verletzung; die Szenarien von `FrameworkLifecycle` zu
      `InitializationReport.auditVerification` ebenso.
- [x] Für die Driving Ports dieses Slice stehen keine Contract-Szenarien: ihre Abschnitte nennen keine, `ISO-09` ist
      ein Fall des Driving Adapters und nicht gebaut (Träger `slice-152`); die Spec-Lücke G-1 steht in §3 des Plans
      unter „Spec-Lücken“.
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
| `blf/ports/blf-api/src/main` | neu | vier Dateien: Schlüsselbestand (`AuditKeyProvider`), Lesen (`AuditQueryPort`), Prüfung und Aufbewahrung (`AuditVerifier`, `AuditRetention`, `AuditRecovery`), Aussteller (`IssuerRejectionPort`, `IssuerKeyRecordPort`) mit den Typen ihrer Signaturen |
| `blf/ports/blf-api/src/main` (`Lifecycle.kt`) | update | Feld `auditVerification` von `InitializationReport` (`SPEC-428` Nr. 1, `SPEC-482` Nr. 5) |
| `blf/ports/blf-api/src/test` | neu | Form von `ChainVerification` und Schwere der `FindingCode` |
| `blf/testing/blf-testing/src/main` | neu, update | `AuditKeyContract` (`AKP-CT`, `ISO-01`) mit Verwahrung des Aufrufers; `LifecycleScenarios` führt die Prüfung des Berichts |
| `blf/testing/blf-testing/src/test` | neu, update | Double `MemoryAuditKeys`, Katalog `AuditDefect`, Einstieg `AuditMemoryContracts`, `AuditViolationTest`; `MemoryLifecycle`, `EntryDefect`, `EntryViolationTest` und `EntryMemoryContracts` für `auditVerification`; `ContractGateTest` nimmt den Port in Bericht und Liste der Kennungen auf (zwei Stellen) |
| `harness/README.md` | update | Bindung von `make contract-test` nennt [LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) (Fälle `AKP-CT`); die Zeile nennt keine Zahl (`AGENTS.md` §4) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |
| `blf-model`, `blf-security`, `blf-engine`, Aufrufer in Kern und `referenzanwendung` | keine Änderung | Umsetzung ist `wave-004-kern`; `auditVerification` hat einen Vorgabewert, kein Aufrufer ist nachzuziehen |

**Gemessen vor dem Code (Bestand und Spezifikation):** `blf-api` führt keinen der sechs Ports und keinen ihrer Typen
(`AuditSigningKey`, `ChainVerification`, `Finding`, `RetentionReport`, `AuditPage`); `AuditEvent`, `AuditCheckpoint`,
`TransactionScope`, `TenantId` und `SecurityContext` liegen vor. `.a-check.yml` nennt alle sechs Ports in der Regel
der Deklaration in `blf-api` und `AuditKeyProvider` in der Liste der Worker-Bindung; die Namen der neuen Typen
beginnen mit keinem Eintrag dieser Liste. `ErrorCode` führt jeden Code, den die Abschnitte nennen.

**Gebaut — Ports und Typen der Signaturen:**

| Port | Spezifikation | Typen |
|---|---|---|
| `AuditKeyProvider` (Driven) | `SPEC-458`, `SPEC-222` Nr. 6 a) | `AuditSigningKey`, `AuditKeyAlgorithm` |
| `AuditQueryPort` (Driving) | `SPEC-481` | `AuditPage`, `AuditEntry` (`AuditEvent` liegt vor) |
| `AuditVerifier`, `AuditRetention` (Driving) | `SPEC-482`, `SPEC-222` Nr. 4 | `ChainVerification`, `Finding`, `FindingCode`, `FindingSeverity`, `VerificationResult`, `RetentionReport`, `RetentionFinding` |
| `AuditRecovery` (Vertrag, kein Port) | `SPEC-482` Nr. 6, `SPEC-222` Nr. 5, `SPEC-352` Nr. 4 | — |
| `IssuerRejectionPort` (Driving) | `SPEC-300` Nr. 2 e) | — |
| `IssuerKeyRecordPort` (Driving) | `SPEC-480` Nr. 6 f) | — |
| `InitializationReport.auditVerification` | `SPEC-428` Nr. 1, `SPEC-482` Nr. 5 | `List<ChainVerification>?` |

**Gebaut — Fälle und Szenarien (Fixture-Kennung, `portId`):** Die Fälle laufen gegen Testdoubles in
`blf-testing/src/test`; eine Verletzung je Zusage in eigenem Katalog `AuditDefect` bzw. `EntryDefect` (Vorbild
`PolicyDefect`, `PseudonymDefect`, `EntryDefect`), je Fall mindestens eine Verletzung, die ihn und nur die Fälle rot
färbt, die dieselbe Zusage prüfen.

| `portId` | Fälle | Quelle |
|---|---|---|
| `audit-key` | `AKP-CT-01` Signatur besteht gegen `publicKey`, je `ED25519` und `ECDSA_P256`, im Mandanten und in der Installation, auch über leere Daten, auch `ECDSA_P256` der Installation (Verletzung `SIGN_INSTALLATION_ECDSA_FOREIGN`); `AKP-CT-02` Schlüssel von A nicht in B und der Installation, `sign` wirft, und umgekehrt, auch für Unbekanntes; `AKP-CT-03` nicht erreichbar: `keys` und `sign` werfen für Mandant und Installation, nie leer, danach wieder erreichbar; `AKP-CT-04` `keys` nennt jeden Schlüssel mit Gültigkeit, Widerruf, Kompromittierung, `tenantId`, und für einen Geltungsraum ohne Schlüssel die leere Liste; `ISO-01` dieselbe `keyId` in A, B und der Installation sind drei Schlüssel | `SPEC-458` Nr. 5 (`-01` bis `-03`); `-04` und `ISO-01` wählt der Plan nach `SPEC-222` Nr. 6, `SPEC-304` Nr. 1 (Lücke G-8) |
| `framework-lifecycle` | `FLC-SC-02` ohne `RestoreNotice` fehlt `auditVerification`; das Orakel lässt `RESTORE_GAP` (`NOTICE`) in jeder Kette zu und verlangt in der manipulierten `HASH_MISMATCH`, in den übrigen keinen Befund `MANIPULATION`; `-08` mit beiden Sequenz-Angaben nennt der Bericht A, B und die Installation; `-09` ohne Angaben: je Mandant des Satzes eine, auch ohne Eintrag in `lastKnownSequences`, und die Installation ohne `installationSequence`; `-10` Befund `MANIPULATION` in A lässt die Initialisierung nicht scheitern und steht allein bei A; `-11` ebenso für die Installation; `-12` Kette ohne geladenen Schlüsselbestand ist `NOT_EXECUTED` ohne Befund, die Initialisierung wird `READY` | `SPEC-482` Nr. 5, `SPEC-222` Nr. 5, `SPEC-428` Nr. 3 g) |

**Benannt statt gebaut (die DoD sagt es nicht zu):**

- Szenarien der Driving Ports `AuditQueryPort`, `AuditVerifier`, `AuditRetention`, `IssuerRejectionPort` und
  `IssuerKeyRecordPort`: ihre Abschnitte nennen keine Contract-Szenarien (`SPEC-481` Nr. 7 nennt `LIB-E2E-005` und
  `TEN-E2E-003`, `SPEC-482` Nr. 8 nennt E2E-028 und `make audit-chain-verify`, `SPEC-300` Nr. 2 e) nennt `ISO-09`
  für den Driving Adapter, `SPEC-480` Nr. 6 f) keines), Lücke G-1. Träger-Vorschlag (1) unten.
- `ISO-08` und `ISO-09` (`SPEC-304` Nr. 1): Fälle des Driving Adapters, Träger `slice-152`; die Nennung von
  `IssuerRejectionPort` dort ergänzt der Vorschlag (4) unten.
- `InitializationReport.auditVerification` gegen einen Adapter mit echter Kette (`E2E-028`): braucht die Umsetzung,
  `wave-004-kern`; die Szenarien laufen gegen ein Double.
- Logeintrag `ERROR` zu `MANIPULATION` und `NOT_EXECUTED` (`SPEC-482` Nr. 5): kein Port sieht ihn; der Teil-Vermerk
  der Szenarien von `FrameworkLifecycle` nennt es.
- Der Cursor von `AuditQueryPort` (`SPEC-481` Nr. 3: unbekannter Cursor ist `SCHEMA_VALIDATION_FAILED`) und die
  Zusage von `slice-135` §7 zu `AuditCheckpoint.headAuditId` und `AuditHead`: kein Szenario, weil der Port keines hat
  (G-1). `headAuditId` und `headHash` sind nicht nullbar, weil der Prüfpunkt nach dem Anfügen entsteht (`SPEC-222` Nr. 2
  d)); `AuditHead` ist optional allein für `lockHead` einer leeren Kette; kein Port dieses Slice liest einen Prüfpunkt,
  also kein Änderungsbedarf. Was `AuditChainStore.records` bei unbekanntem `after` tut, legt `SPEC-441` Nr. 7 a) nicht
  fest, Lücke G-10.
- `IssuerKeyRecordPort` und `IssuerRejectionPort` stehen auf der Festlegung von
  [ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md), die
  `Proposed` ist; die Spezifikation trägt sie schon, eine abweichende Annahme änderte beide Ports (§6).
- `AuditEvent` ohne die Felder `lifecycle` u. a. von `SPEC-123`: Typ aus `slice-135`; `AuditEntry`
  trägt ihn unverändert, die geschützten Angaben nach `SPEC-481` Nr. 4 sind darin nicht ausdrückbar, Lücke G-7.

**Spec-Lücken (nicht erfunden; gewählte Form; Träger-Vorschlag je Zeile, soweit eine
Entscheidung offen ist):**

- G-1 Contract-Szenarien der fünf Driving Ports: `SPEC-102` und `SPEC-299` Nr. 2 b) verlangen sie, die Abschnitte nennen
  keine (siehe oben). Vorschlag (1) unten.
- G-2 `AuditSigningKey.publicKey`: `SPEC-458` und `SPEC-222` Nr. 6 a) nennen weder Typ noch Kodierung. Gewählt:
  `java.security.PublicKey`. Vorschlag (3) unten: die Form in `SPEC-458`.
- G-3 Form der Signatur von `ECDSA_P256`: `SPEC-207` nennt „losgelöste Signatur“, nicht DER oder `r‖s`. Der Fall nimmt
  beide Formen als gültig und sagt es im KDoc; die Prüfoperation (`wave-004-kern`) braucht eine.
  Vorschlag (3) unten: `SPEC-207`.
- G-4 `sign` mit einem widerrufenen oder abgelaufenen Schlüssel: `SPEC-458` Nr. 2 legt die Wahl in das Framework, der
  Port muss nicht abweisen; keine Lücke, kein Fall, das KDoc nennt es.
- G-5 Rückgabe von `AuditRecovery.recordRestore` und `recordInstallationRestore`: `SPEC-222` Nr. 5 und `SPEC-352` Nr. 4
  nennen keine. Gewählt: nichts (`Unit`).
- G-6 `ChainVerification.result` bei Befunden nur der Schwere `NOTICE`: `SPEC-222` Nr. 4 g) liest „0 bei `OK` und
  höchstens `NOTICE`-Befunden“; ob dort `OK` oder `FINDINGS` steht, ist offen. Die Szenarien prüfen allein `FINDINGS`
  bei `MANIPULATION`. Vorschlag (3) unten: `SPEC-222` Nr. 4.
- G-7 `AuditEvent` führt die Felder von `SPEC-123` nach `eventHash` nicht vollständig (`lifecycle`, `tenantChange`,
  `policyChange` u. a.): Der Typ stammt aus `slice-135`. Vorschlag (2) unten.
- G-8 Kennungen `AKP-CT-04` und `ISO-01` des Ports `audit-key`: `SPEC-458` Nr. 5 nennt `-01` bis `-03`; der Plan wählt
  `-04` für den Bestand mit Zustand (Zusage `SPEC-222` Nr. 6 a), „hält die öffentlichen Schlüssel aller `keyId`“) und
  `ISO-01` nach `PKP-CT`/`ISO-01` des Schlüsselsatzes. Vorschlag (3) unten.
- G-9 Reihenfolge von `InitializationReport.auditVerification`: `SPEC-482` Nr. 5 nennt „je Mandant“ und die
  Installation; die Ordnung der Restore-Aufrufe nennt `SPEC-222` Nr. 5, die des Berichts nicht. Die Szenarien
  vergleichen nach `tenantId`, nicht nach Position. Vorschlag (3) unten.
- G-10 `AuditChainStore.records` mit einem `after`, das die Kette nicht führt: `SPEC-441` Nr. 7 a) legt es nicht fest,
  `SPEC-481` Nr. 3 verlangt dafür `SCHEMA_VALIDATION_FAILED`, das der Port nur erkennt, wenn `records` es unterscheidbar
  macht. Vorschlag (3) unten: `SPEC-441` Nr. 7 a); danach ein Fall in `PERS-CT` von `audit-chain-store`.
- G-11 Art der Ausnahme von `AuditKeyProvider.sign` für einen unbekannten Schlüssel und für den eines anderen
  Geltungsraums: `SPEC-304` Nr. 1 nennt für `ISO-01` „wie nicht vorhanden“, `SPEC-458` keinen Fehlercode; die Fälle
  nehmen jede Ausnahme und unterscheiden die beiden nicht. Vorschlag (3) unten.

**Träger-Vorschläge an den Planner** (der Lauf legt keinen Slice an; die Closure tut es): (1) ein Slice in `open/` für
die Contract-Szenarien von `AuditQueryPort`, `AuditVerifier`, `AuditRetention`, `IssuerRejectionPort` und
`IssuerKeyRecordPort` nach dem Muster von `slice-171`, Start nach G-7 und G-10; (2) ein Slice in `open/` für die Felder
von `AuditEvent` aus `SPEC-123` (G-7), von dem (1) abhängt; (3) ein Slice für die Entscheidungen des Architect zu G-2,
G-3, G-6, G-8 (`AKP-CT-04` und `ISO-01` in `SPEC-458` Nr. 5 aufnehmen oder streichen), G-9 (Ordnung von
`auditVerification` in `SPEC-482` Nr. 5), G-10 und G-11 (Fehlerart von `sign` in `SPEC-458`);
(4) in `slice-152` §1 der Satz „`ISO-09` ruft `IssuerRejectionPort.record` (`slice-136`) und prüft
`ISSUER_TENANT_REJECTED` im Audit der Installation“ und im Start-Trigger `slice-136` in `done/`.

**Grenzen mit Fall:** `AKP-CT-01` leere Daten und nicht leere; `AKP-CT-02` und `ISO-01` jede Richtung zwischen zwei
Mandanten und der Installation; `ISO-01` dieselbe `keyId` in drei Geltungsräumen; `AKP-CT-04` ein Schlüssel mit
`validUntil`, einer ohne, `keys` ohne angelegten Schlüssel; `FLC-SC-09` ein Mandant ohne Eintrag in
`lastKnownSequences`, `restore` ohne `installationSequence`; `FLC-SC-10` und `-11` der Befund in genau einer von
mehreren Ketten; `FLC-SC-12` zwei Ketten ohne Schlüsselbestand neben einer geladenen.

**Rollen der Fabrikmittel (Aufbau der Fälle, `SPEC-299` Nr. 2 d)):** `AuditKeyCustody` stellt den Bestand her
(`introduce`, `revoke`, `compromise`, `setReachable`); `LifecycleFixture` nimmt `restoredTenants` und `tamperChain` auf.

**Gelesen wurden (nicht geändert):** `SPEC-078`, `SPEC-102`, `SPEC-123`, `SPEC-288`, `SPEC-301`,
`SPEC-352`, `SPEC-441`, `SPEC-455`, `SPEC-482`, `SPEC-085` (E2E-028), `SPEC-105` (`LIB-E2E-005`).

**Belege des Laufs** (Stand `6be95438` auf Zweig `slice-136`, Spitze nach dem Merge von `origin/main` bis `slice-148`;
ein weiterer Merge vor dem Übergang nach `main` ändert den Stand, der Beleg gilt für diesen Hash; Maschine
open-iam-w2):

- `make gates` Exit 0 auf diesem Stand (`contract-test` PASS ohne FAIL, `solid-check` und `docs-check` ohne Befund);
  `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` je Exit 0, nacheinander.
- Jede Verletzung aus `AuditDefect` färbt in `AuditViolationTest` genau die Fälle rot, die die Liste dort nennt, und
  jeder Fall von `audit-key` ist durch mindestens eine gedeckt; die Verletzungen `LIFE_VERIFICATION_*`,
  `LIFE_FINDING_*`, `LIFE_NOT_EXECUTED_*` und `LIFE_RESTORE_GAP_AS_MANIPULATION` aus `EntryDefect` tun es in
  `EntryViolationTest` für `FLC-SC-02` und `-08` bis `-12`.
- Mutationen am geprüften Code, je in einer Wegwerfkopie (eigener Arbeitsbaum, danach entfernt) rot gesehen:
  ohne die Prüfung von `ChainVerification` bei `NOT_EXECUTED` und mit `HASH_MISMATCH` als `NOTICE` fallen zwei Tests
  von `AuditVerificationTest` (beide JDKs), `ContractGateTest` und `EntryViolationTest`; mit einer Prüfung der
  Signatur auf „nicht leer“ fallen `AuditViolationTest` und `ContractGateTest`; ohne die Zeile mit leeren Daten in
  `AKP-CT-01` fällt allein `SIGN_EMPTY_DATA`; ohne den Zweig `r‖s` in `verifies` fällt `ContractGateTest` (das Double
  signiert `ECDSA_P256` der Installation in dieser Form); ohne das Orakel „Kette nicht mehrfach“ in `verificationsOf`
  fällt `LIFE_VERIFICATION_DUPLICATES_CHAIN`; mit einem `expectIntact`, das `MANIPULATION` zulässt, fallen
  `LIFE_RESTORE_GAP_AS_MANIPULATION` und `LIFE_FINDING_MIXES_TENANTS`; ohne die Prüfung der leeren Liste in
  `AKP-CT-04` fällt `KEYS_THROW_WITHOUT_KEYS`; `SIGN_INSTALLATION_ECDSA_FOREIGN` färbt allein `AKP-CT-01` (die Zeile mit
  `inst-ec`).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` liegt in `done/` (Gerüst von `make contract-test`) und `slice-135`
ebenso (`AuditChainStore`), und kein Slice, der dieselbe Datei in `blf-api` bzw. `open-iam-api` ändert, liegt in
`in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Mehr als zwei Schichten (Deklaration, Double, Fälle) wachsen
  über die Ports hinaus; die Ports teilen sich dann in zwei Slices nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
  geändert. Oder [ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) wird
  anders angenommen und ändert `IssuerKeyRecordPort`.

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

- Der Slice wächst an der Aufwandsgrenze; erreicht `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` mit ihm 3×, ist sie
  eine Lücke und braucht einen eigenen Slice — **Ausgang:** bei Closure.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** bei Closure.
- [ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) steht auf
  `Proposed`; eine abweichende Annahme ändert den Port (`BEO-ALL/abweichung-gedeckt-von-proposed-adr`) — **Ausgang:**
  bei Closure.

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

- **Was hat funktioniert:** Bau, Review und Verifikation je in frischem Kontext (gleiche Maschine, anderer Kontext). Das
  Review fand kein HIGH, sieben MEDIUM, zwei LOW und vier INFO, die Verifikation kein HIGH und kein MEDIUM (drei LOW,
  vier INFO); sieben von acht Mutationen der Verifikation färbten je einen Test rot, jede Verletzung von `AuditDefect`
  und die neuen von `EntryDefect` färbt genau die Fälle ihrer Liste. Beleg auf dem Stand mit `origin/main` (`dc991684`,
  Merge `c3409334`): `make docs-check-host` 0 Befunde; `make gates` Exit 0 (`contract-test`: 232 Fälle `PASS`, 0 `FAIL`;
  die Stempel der Einheiten, deren Eingang sich mit dem Merge änderte, schreibt der Lauf und stehen im Commit danach);
  `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` Exit 0 auf dem Stand mit allem Code;
  die Commits danach ändern allein Markdown unter `docs/` und `stempel/`. Ein erster Lauf von `make gates` überlappte
  den eines anderen Arbeitsbaums und nannte dessen Pfad im Bericht; der Beleg ist der zweite Lauf. Der Beleg gilt für
  den Zweig; liegt `main` beim Merge weiter, läuft er neu.
- **Was ging anders als geplant:** Ein Orakel war enger als die Spezifikation (F-1): `FLC-SC-09` bis `-11` verlangten
  für unversehrte Ketten `OK` ohne Befund, wo `SPEC-222` Nr. 5 nach einem Restore `RESTORE_GAP` ausweist. Dazu kamen die
  Zusage aus `slice-135` §7 ohne Träger im Plan (F-2), Träger-Vorschläge ohne Slice (F-3, F-5, V-3), eine DoD weiter als
  §3 (F-4), der Rand `NOT_EXECUTED` ohne Fall (F-6, `FLC-SC-12`), zwei Zeilen von `AKP-CT-01` ohne Verletzung (F-7, V-2:
  die Zeile der Installation mit `ECDSA_P256` ist in der Nacharbeit zur Verifikation durch
  `SIGN_INSTALLATION_ECDSA_FOREIGN` gedeckt) und Zeilen über 120 Zeichen (F-8, V-1). Alles behoben vor der Closure, bis
  auf die Träger: sie legt diese Closure an. Doku-Update: `harness/README.md` §Sensors nennt in der Bindung von `make
  contract-test` die Anforderung; `docs/developer/bauen-und-testen.md` nennt die Driven Ports und `FrameworkLifecycle`
  schon, kein Nachzug. Berichte: [Review](../../../reviews/2026-12-04-slice-136-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-136-verifikation.md).
- **Steering-Loop-Eintrag:** Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert): Das Orakel eines Falls,
  dessen Gegenstand die Spezifikation an eine Bedingung bindet, verlangt nicht mehr, als sie festlegt; das konforme
  Double trägt jeden Nebenbefund, den die Spezifikation ausweist (hier `RESTORE_GAP` nach dem Restore), sonst besteht es
  nur, weil es ihn nicht kennt, und eine Umsetzung nach der Spezifikation fällt durch. Und ein „Träger-Vorschlag“ im
  Plan ist kein Träger: Die Closure legt den Slice in `open/` an und nennt seine Kennung im Plan, bevor das Review sie
  verlangt; eine Nacharbeit zu einem MEDIUM geht durch einen zweiten Review-Lauf oder die Closure sagt, dass sie nur die
  Verifikation gelesen hat (V-4: hier gelesen, kein zweiter Lauf). Spec-Lücken dieses Slice: G-1 bis G-11 (G-4 keine
  Lücke, G-5 folgenlos), Träger `slice-185` (G-1), `slice-186` (G-7) und `slice-187` (G-2, G-3, G-6, G-8, G-9, G-10,
  G-11 und die Kennungen der Szenarien von `slice-185`). Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
  Klassen dieses Laufs ohne Eintrag im Register (die Aufnahme liegt beim Menschen): „Randfall des Berichts ohne Fall und
  ohne Vermerk“ (F-6), „Lückenliste enthält Lesarten, die die Spezifikation trägt“ (F-10), „KDoc-Zusage ohne Fall“
  (F-12), „Fallname außerhalb der Liste der Spezifikation, im Plan benannt“ (V-5), „DoD-Verweis ohne Ziel“ (V-7).
- **Beobachtungs-Register (`../observations/`):** Je eine Datei `evidence/slice-136.md` in
  `BEO-ALL/pflichtfall-widerspricht-der-zusage` (F-1; mit ihr liegen vier Dateien vor, Stand offen: `slice-016`,
  `slice-020`, `slice-139`, `slice-136`), `BEO-ALL/tragende-stelle-ohne-fall` (F-7, V-2, F-11),
  `BEO-ALL/dod-sagt-ungebautes-zu` (F-4), `BEO-ALL/uebergebener-befund-ohne-traeger` (F-2, F-3, F-5, V-3),
  `BEO-ALL/nacharbeit-zu-medium-ohne-zweiten-lauf` (V-4), `BEO-ALL/kotlin-zeile-ueber-120-zeichen` (F-8, V-1),
  `BEO-ALL/review-zitiert-stand-vor-dem-rebase` (F-9, V-6) und `BEO-ALL/abweichung-gedeckt-von-proposed-adr` (F-13).
  Kein Zähler gesetzt; `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` bekommt keine Datei (siehe §6).
- **Folge-Slices:** `slice-185` (Szenarien der fünf Driving Ports `AuditQueryPort`, `AuditVerifier`, `AuditRetention`,
  `IssuerRejectionPort`, `IssuerKeyRecordPort`; Start: `slice-136`, `slice-186` und `slice-175` in `done/`, G-10
  festgelegt), `slice-186` (Felder von `AuditEvent` nach `SPEC-123`, G-7; Start: `slice-136` in `done/`) und `slice-187`
  (Lücken der Audit-Ports: Architect-Entscheid, danach Fälle; Start: die Spezifikation schließt die Lücken), alle in
  `wave-002-ports` vor `slice-147`, in `open/`. `slice-152` nennt `IssuerRejectionPort` (`ISO-09` ruft
  `IssuerRejectionPort.record` und prüft `ISSUER_TENANT_REJECTED` im Audit der Installation) und `slice-136` in `done/`
  im Start-Trigger. Geprüft vor dem Anlegen: `slice-171`, `slice-173` und `slice-177` tragen den Gegenstand nicht.
- **Risiken aus §6:**
  - Aufwandsgrenze — **entfallen:** Review und Verifikation führen den Slice nicht als große Änderung an der
    Aufwandsgrenze; ein Eintrag in `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` entsteht nicht, der Zähler bleibt
    bei zwei Dateien.
  - Operation oder Typ nur in Prosa — **eingetreten:** G-1 bis G-11 sind benannt, nicht erfunden; Träger `slice-185`,
    `slice-186`, `slice-187`.
  - [ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) `Proposed` —
    **weiter offen:** `IssuerKeyRecordPort` und `IssuerRejectionPort` stehen auf ihr
    (`BEO-ALL/abweichung-gedeckt-von-proposed-adr`); Trigger: die Annahme durch den Operator, bei abweichender Annahme
    Nacharbeit an beiden Ports in `slice-185`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (1×, offen):
höchstens drei Liefer-Punkte, gezählt in §2; `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (2×, offen): ein dritter
Fall in dieser Welle machte den Eintrag zur Lücke, deshalb Risiko in §6; `BEO-ALL/abschliessende-liste-unvollstaendig`
(1×, offen): Die Portliste ist die geschlossene Liste aus `SPEC-279` Nr. 1, nicht der Bestand im Code.
`BEO-ALL/abweichung-gedeckt-von-proposed-adr` (10×, verkörpert) für die `Proposed`-ADR.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

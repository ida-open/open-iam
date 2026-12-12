# Slice slice-393: Logik von Security und Katalog aus dem Durchstich ziehen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 a), Nr. 7, §Übergang Schritt 4) ·
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

**Berührte Spec-Stellen:** Eintrag der Teststufen aus `slice-382` · `SPEC-024`. Die Spec-Stellen der Fälle selbst nennt
die Inventur je Fall.

**Verantwortlich:** Claude (Zweig `slice-393`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Fall, den `slice-383` als Unit von `blf-security` und `blf-catalog` führt (22 `@Test` und eine
`@TestFactory` in 6 Klassen), läuft gegen Fakes in `make test` seines Moduls und nicht mehr im Quellsatz `durchstich`.
Der Slice ist ein Folge-Slice von `slice-385` aus dem Schnitt je Modul in §3 von `slice-383`.
Er übernimmt auch die drei Fälle „Seiten und Schlusskopf …“, „PostgreSQL erhält Signaturzeit …“ und „leere Ketten
…“ aus `AuditVerifierDurchstichTest` (Befunde von `StoredAuditVerifier`), obwohl `slice-383` sie als `I P` führt;
danach entfallen sie im Durchstich.

**Schnitt im Lauf (§4, „zu groß“):** Der Gegenstand beider Module passt nicht in einen Lauf. Dieser Slice zieht die
Fälle der Audit-Kette um (`StoredAuditVerifier` und `AuditIssuerKeyRecord`, elf Fälle). Die übrigen Fälle von
`blf-security` (Betreiberbindung, Siegel), alle von `blf-catalog` und die sechs Katalog- und Belegfälle aus
`slice-385` trägt
[slice-402](../in-progress/slice-402-logik-von-betreiberbindung-siegel-und-katalog-aus-dem-durchstich-ziehen.md)
; dort stehen
sie namentlich (§3 „Fall → Ziel“ unten).

Die drei Fälle, die der Slice in `AuditPruefLesebildIntegrationTest` des PostgreSQL-Adapters ergänzt (Review F-1), sind
Reste umgezogener Fälle: Sie halten gegen PostgreSQL, was bisher allein der Durchstich-Fall hielt. Sie sind keine
Adapterfälle der Inventur und keine neue Abdeckung; die Ausschlüsse unten treffen sie nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Adapterfälle — sie ziehen in die Integration ihres Adapters (`slice-384`, `slice-387`, `slice-388` und die
  Folge-Slices aus `slice-383`).
- Keine neuen Fälle — der Slice zieht um, was es gibt; neue Fälle für die Zeilenabdeckung trägt
  `wave-011-testabdeckung`.
- Keine Untergrenze anheben — die Sperrklinke schreibt `wave-011-testabdeckung` je Modul mit WIP-Limit eins
  (`tools/repo/coverage/untergrenzen.txt`, `SPEC-539`); ein Hinweis von `make coverage-check` auf eine höhere
  Untergrenze bleibt stehen.
- Kein Umbau des Hauptcodes über eine Testnaht (Sichtbarkeit, Konstruktor) hinaus — ein Umbau ist ein eigener Slice; ein
  Fall, der ihn bräuchte, bleibt bis dahin im Durchstich und steht in §6.
- Keine E2E-Fälle — `slice-389`.
- Keine Unit-Fälle anderer Module — `slice-385` und die übrigen Folge-Slices nach dem Schnitt von `slice-383`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Audit-Kette (`StoredAuditVerifier`, `AuditIssuerKeyRecord` aus `blf-security`): Jeder Fall mit Ziel in diesem
      Slice nach §3 „Fall → Ziel“ läuft in `make test` gegen Fakes und ist aus dem Quellsatz `durchstich` entfernt; ein
      Fake eines Ports mit Vertragsfällen im Testkit besteht sie (Nr. 1 a)). Jeder Fall mit Ziel `slice-402` steht dort
      namentlich.
- [x] Kein Verlust beim Umzug: §3 nennt je verlagertem Fall Quelle, Ziel und jede Zusicherung des Durchstich-Falls mit
      ihrer Entsprechung im Unit-Fall oder dem Fall der Integration, der sie gegen PostgreSQL hält; je Fall wird eine
      Mutation, die den Durchstich-Fall rot machte, im Unit-Fall rot beobachtet, je neuem Integrationsfall eine
      Mutation am Adapter, in einem eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6).
- [x] `make gates` grün. Die Closure fährt die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
      §Übergang für „jeden anderen Slice mit Code“: die drei Durchstich-Targets nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und das Aggregat der
      Integration für die Einheiten, die es dann gibt (Nr. 4 a)), Beleg Exit 0 mit Commit; Dauer je Target in §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/StoredAuditVerifierTest.kt` | neu | Befunde von `StoredAuditVerifier` gegen die Kette im Speicher |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/AuditIssuerKeyRecordTest.kt` | neu | Ausstellerleser gegen die Kette im Speicher |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/AuditPruefBestand.kt` | neu | Aufbau beider: Kette, Prüfpunkte, Prüfschlüssel, Eingriffe in den Bestand |
| `referenzanwendung/src/durchstich/` | update | `AuditVerifierDurchstichTest` behält die drei E-Fälle, `AuditLesepfadDurchstichTest` entfällt |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/AuditVerifierPostgresFixture.kt` | update | Helfer ohne Aufrufer entfernt (`countHeads`, `FixturePublicAuditKeys.set`, `FixtureSigner.compromised`, Parameter von `verifier`) |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Zeile von `make test` und ihre Beschreibung nennen die Fälle der Auditkette |
| `docs/plan/planning/open/slice-402-…` | neu | Träger der übrigen Fälle, namentlich |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/AuditPruefLesebildIntegrationTest.kt` | update | drei Fälle für die Reste im Adapter: beschädigter Prüfpunkt, nicht lesbare Kette, Rohformen der Governance |
| `docs/plan/planning/wave-012-teststufen.md` | update | Zeile von `slice-402` |
| `stempel/` | update | Stempel der Test-Tasks, die `make gates` schreibt |

- **Stufe** aller Fälle dieses Slice: Unit ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a)).
  Geprüft wird Logik aus `blf-security` gegen Fakes.
- **Ort `blf-testing`, nicht `blf-security`:** Beide Klassen lesen über `UnitOfWork`, `AuditChainStore`, `AuditLog`
  und `TenantRegistry`; für jeden dieser Ports führt das Testkit Vertragsfälle. Fakes, die sie bestehen, liegen allein
  im Testquellsatz von `blf-testing` (`MemoryUnitOfWork`, `MemoryAuditChainStore`, `MemoryAuditLog`,
  `MemoryTenantRegistry`, gebunden in `MemoryContracts`). `blf-testing` hängt schon mit `testImplementation` an
  `blf-security`; `blf-security` darf nach seiner Build-Allowlist in `.a-check.yml` nicht an `blf-testing` hängen. Der
  Fall fährt damit im Test-Task von `blf-testing` in `make test`. Nach der Definition in `slice-383` (das Modul ist das,
  dessen Test-Task den Fall fährt) ist das eine Umstufung von „U security“ nach „U testing“; Grund ist Nr. 1 a), nicht
  die Logik.
- **Neue Fakes von Ports entstehen nicht.** Test-eigen sind: der Prüfschlüssel-Bestand `AuditKeyProvider` (er liefert
  allein öffentliche Schlüssel, `sign` ruft der Prüfport nicht; wie `FixturePublicAuditKeys` im Durchstich) und
  Verzierer über `MemoryAuditChainStore`, die eine beschädigte Zeile als `Damaged` liefern, eine Lesestörung als
  `TransactionFailed` werfen oder Seiten zählen — so wie der Durchstich-Fall die Zeilen per SQL änderte. Eingriffe in
  den Bestand (Zeile ändern ohne neuen Hash, Glied löschen, Prüfpunkt ersetzen) schreiben über `MemoryTransaction`
  direkt in die Kette, an `AuditLog` vorbei.
- Erwartungen aus dem Durchstich-Fall und `SPEC-222` Nr. 4 (Prüfoperation), Nr. 5 (Restore) und Nr. 6 (Schlüssel),
  für den Ausstellerleser aus `SPEC-480` Nr. 6 f) und `SPEC-445`. Startstand der Quelle ist `main` `ac5cce14a`; jede
  Zusicherung ist gegen `git show` dieses Stands gelesen.
- Gelesen wurden `SPEC-222`, `SPEC-480` Nr. 6 f), `SPEC-481`; der Diff ändert keine Spec-Stelle.

**Fall → Ziel.** „Rest“ nennt, was der neue Fall nicht prüft, und wer es hält. Fälle dieses Slice stehen in
`StoredAuditVerifierTest` (V) bzw. `AuditIssuerKeyRecordTest` (A).

| Quelle (Klasse „Fall“) | Ziel | Zusicherungen und Entsprechung |
|---|---|---|
| `AuditVerifierDurchstichTest` „Seiten und Schlusskopf bleiben bei gleichzeitigem Append und Archivwechsel in demselben Lesebild“ | V „Seiten über hundert Glieder, geänderte und beschädigte Zeile und gelöschtes Glied ergeben OK, HASH_MISMATCH und CHAIN_BROKEN“ | mehr als eine Seite, `OK`, Von- und Bis-Kennung; geänderte Zeile `HASH_MISMATCH`; beschädigte Zeile `FINDINGS` mit `HASH_MISMATCH` an ihrer `auditId`, Bis-Kennung bleibt; gelöschtes Glied `CHAIN_BROKEN`. Rest: dasselbe Lesebild trotz Append und Archivwechsel zwischen den Seiten, Lesen der beschädigten Zeile als `Damaged` und Abbruch des gewöhnlichen Lesens hält `AuditPruefLesebildIntegrationTest` „Seiten Prüfpunkte und Kopf bleiben …“ |
| `AuditVerifierDurchstichTest` „leere Ketten bleiben unverändert und der schreibfreie Adapter weist Kopf-Anlage ab“ | V „leere Ketten sind OK ohne Kopf-Anlage, ein unbekannter Mandant ist TENANT_UNKNOWN und vor der Initialisierung NOT_INITIALIZED“ | beide leeren Ketten `OK` ohne weitere Felder; kein Kopf entsteht (die Prüfung ruft `lockHead` nicht); `TENANT_UNKNOWN`; `NOT_INITIALIZED`. Rest: Abweisung von `lockHead` im schreibfreien Adapter hält `AuditPruefLesebildIntegrationTest` „leere Ketten bleiben im Lesebild leer …“ |
| `AuditVerifierDurchstichTest` „geladener leerer Schlüsselbestand eigener Scope und Nichtausführung sind unterscheidbar“ | V gleichnamig | fremder Scope `CHECKPOINT_KEY_UNKNOWN`, gleiche `keyId` mit anderem Schlüssel `CHECKPOINT_SIGNATURE_INVALID`, leerer Bestand `CHECKPOINT_KEY_UNKNOWN`, nicht geladen `NOT_EXECUTED`, Lesestörung `NOT_EXECUTED`. Rest: dass PostgreSQL eine nicht lesbare Kette als `TransactionFailed` meldet, hält `AuditPruefLesebildIntegrationTest` „eine nicht lesbare Kette meldet jedes Lesen der Glieder als TransactionFailed“ |
| `AuditVerifierDurchstichTest` „ein beschädigtes Gap bleibt als Manipulation seiner Sequenz sichtbar“ | V gleichnamig | gültige Lücke `RESTORE_GAP`; beschädigter Prüfpunkt `FINDINGS` mit `CHECKPOINT_SIGNATURE_INVALID` und `CHECKPOINT_SEQUENCE_GAP` an Sequenz 3, ohne `auditId`, `MANIPULATION`. Rest: Lesen des Prüfpunkts mit `gap = '[]'` als `Damaged` und Abbruch des gewöhnlichen Lesens hält `AuditPruefLesebildIntegrationTest` „ein Prüfpunkt mit leerem Gap wird als Damaged seiner Sequenz gelesen und das gewöhnliche Lesen scheitert“ |
| `AuditVerifierDurchstichTest` „ein jüngerer falscher Prüfpunkt schließt das nach dem gültigen Prüfpunkt offene Fenster nicht“ | V gleichnamig | jede Zusicherung des Falls (Signatur, Kopf, gültiger Kopf, frühere und Kopf-Beschädigung, `unprotectedFromAuditId` je Stand) |
| `AuditVerifierDurchstichTest` „gültig signierter Restore-Gap und regulär gekürzter Anfang bleiben prüfbar“ | V gleichnamig | jede Zusicherung des Falls (Von-Kennung nach `remove`, `RESTORE_GAP` mit Fenster, falscher Kopf, beschädigte Signatur ohne `RESTORE_GAP`) |
| `AuditVerifierDurchstichTest` „PostgreSQL erhält Signaturzeit und große Sequenzen für beide Verfahren exakt“ | V „große Sequenzen und Signaturzeit in Nanosekunden ergeben für beide Verfahren je ausgewiesener Lücke RESTORE_GAP“ | je Verfahren und Sequenz `RESTORE_GAP`, beim zweiten Prüfpunkt zweimal. Rest: exakter Rundweg über PostgreSQL hält `AuditPruefLesebildIntegrationTest` „PostgreSQL erhält Signaturzeit …“ |
| `AuditVerifierDurchstichTest` „Kompromittierter Prüfpunkt nennt das Fenster zwischen den unbetroffenen Prüfpunkten“ | V gleichnamig | jede Zusicherung des Falls (Code, `NOTICE`, Sequenz, Fenster) |
| `AuditVerifierDurchstichTest` „beide gespeicherten Governance-Rohformen führen zu festen Projektionsbytes“ | V gleichnamig | fester Digest der Projektion mit und ohne leeres `permissions`, `OK` vorher und nachher. Rest: dass PostgreSQL die Rohform ohne das Feld getrennt liefert und beide denselben Digest ergeben, hält `AuditPruefLesebildIntegrationTest` „gespeicherte Governance mit leerem und ohne Feld wird getrennt gelesen und ergibt dieselbe Projektion“ |
| `AuditVerifierDurchstichTest` „die produktive Prüfung erfüllt die drei Fahrszenarien gegen PostgreSQL“ | bleibt, E (`slice-389`) | — |
| `AuditVerifierDurchstichTest` „Operator-JVM meldet 0 1 und 2 …“, „Operator-JVM meldet allein die Prüfpunktverspätung …“ | bleiben, E (`slice-389`) | — |
| `AuditLesepfadDurchstichTest` „Ausstellerleser belegt Online-Treffer, Archiv-Treffer und die Lesestörung nach Bestätigung“ | A „Ausstellerleser besteht die Vertragsfälle über der Kette im Speicher, liest über Seiten und Archiv und weist vor der Initialisierung ab“ | Vertragsfälle `IKR-SC-01`, `IKR-SC-02` mit `AuditIssuerKeyRecord`; `NOT_INITIALIZED`; hundert Glieder und fremder Parameter `false`, passendes Glied nach der ersten Seite `true`. Rest: den Lauf über der Kette in PostgreSQL zerlegt Nr. 1 b) (die Integration lädt keinen Core); die Leseverträge von `AuditChainStore` über Archiv und Online-Speicher hält `PERS-CT-16` in `PersistenzVertragsfaelleTest`, die Lesestörung `AuditPruefLesebildIntegrationTest` „eine nicht lesbare Kette …“ |
| `AuditLesepfadDurchstichTest` „Ausstellerleser wiederholt nach Konflikt mit neuer Transaktion bis zur Grenze“ | A gleichnamig | jede Zusicherung des Falls (zwei Versuche mit zwei Transaktionen, je Art Versuchszahl und `PERSISTENCE_UNAVAILABLE`) |
| `OperatorBindingPostgresTest` „die Betreiberbindungs-Vertragsfälle …“, „unbekannte Quellprofile …“, „Erklaerungen aendern …“ | `slice-402` | — |
| `PseudonymKeyStoreDurchstichTest` „MAC Leser …“, „Erstbindung rollt zurück …“ | `slice-402` | — |
| `NeuberechnungTest` „ein fehlerhaftes Paket wird abgewiesen …“, „ohne Freigabe und mit fremden Schluesseln …“ | `slice-402` | — |
| `TenantAllowlistPostgresTest` die neun Fälle außer „Zwei Replikate …“, „Auditfehler rollt …“, „ungueltiger Auditwert …“, „parallele Loeschung …“, dazu die `@TestFactory` | `slice-402` | — |
| `TenantModelPostgresTest` „ein defekter aktiver Inhalt …“, „Compiler prueft historische Signaturen …“, „ein fremder gespeicherter Nachweis …“, „Aktivierungsform wird erst …“; `TenantPolicyRuleDurchstichTest` „signierte Modellprüffälle …“, „fehlendes und leeres Relationsziel …“ (aus `slice-385`) | `slice-402` | — |

Summe: elf Fälle in diesem Slice, davon drei aus `slice-399`; 22 Fälle und die `@TestFactory` an `slice-402`. Helfer im
Quellsatz `durchstich`, die danach keinen Aufrufer haben, entfernt der Lauf.

**Mutation je Fall** (DoD Punkt 2; Wegwerf-Arbeitsbaum des committeten Stands, danach entfernt; je Mutation ein Lauf
von `:blf-testing:test` mit `--tests` der Klasse, Erwartung: der Fall rot). Die Mutation trifft Produktionscode, den
auch der Durchstich-Fall ausführt. Die Mutation je Fall und ihr beobachtetes Ergebnis ergänzt der Lauf unten.

Beobachtet auf `ca886d7d8` in einem eigenen Arbeitsbaum, je Mutation ein Lauf beider Klassen; rot war jeweils allein der
genannte Fall, alle übrigen der beiden Klassen blieben grün.

| Fall | Mutation (Produktionscode) | Ergebnis |
|---|---|---|
| „Seiten über hundert Glieder …“ | `StoredAuditVerifier`: Schleife über die Seiten endet nach der ersten (`while (false)`) | rot |
| „leere Ketten sind OK ohne Kopf-Anlage …“ | `StoredAuditVerifier`: Abweisung `NOT_INITIALIZED` entfernt | rot |
| „geladener leerer Schlüsselbestand …“ | `AuditCheckpointChecks`: Schlüssel nicht mehr nach `tenantId` gefiltert | rot |
| „ein beschädigtes Gap …“ | `AuditCheckpointChecks`: beschädigter Prüfpunkt ohne `CHECKPOINT_SEQUENCE_GAP` | rot |
| „ein jüngerer falscher Prüfpunkt …“ | `AuditRecordChecks`: unsignierter Prüfpunkt schützt den Kopf (`entry.signed` entfernt) | rot |
| „gültig signierter Restore-Gap …“ | `AuditRecordChecks`: Anker stets die Kettenwurzel statt `anchorHash` des Prüfpunkts | rot |
| „große Sequenzen und Signaturzeit …“ | `AuditCheckpointSignatures`: `sequence` über `Double` in die signierten Bytes | rot |
| „Kompromittierter Prüfpunkt …“ | `AuditCheckpointChecks`: Fensterbeginn der früheste statt der letzte unbetroffene Prüfpunkt | rot |
| „beide gespeicherten Governance-Rohformen …“ | `AuditJson` (`blf-model`): leere Werte bleiben in der Projektion | rot |
| „Ausstellerleser besteht die Vertragsfälle …“ | `AuditIssuerKeyRecord`: Suche endet nach der ersten Seite | rot |
| „Ausstellerleser wiederholt nach Konflikt …“ | `AuditIssuerKeyRecord`: jede Störung wird wiederholt, nicht allein `CONFLICT` | rot |

**Integrationsfälle der Reste** (DoD Punkt 2): Je neuem Fall eine Mutation am Adapter in einem Wegwerf-Arbeitsbaum,
ein Lauf von `make integration-test-blf-persistence-postgresql`; Ergebnis unten.

Beobachtet auf `625d2a802` in einem eigenen Arbeitsbaum nach `make contract-test` (Exit 0); je Mutation ein Lauf, rot
war jeweils der genannte Fall:

| Fall | Mutation (Adapter) | Ergebnis |
|---|---|---|
| „ein Prüfpunkt mit leerem Gap …“ | `PostgresAuditRows`: ein nicht lesbarer Prüfpunkt wirft im Prüflesen, statt `Damaged` zu liefern | rot, allein dieser Fall |
| „eine nicht lesbare Kette …“ | `PostgresAuditChainStore`: `records` und `verificationRecords` liefern bei `SQLException` eine leere Seite | rot; dazu „Seiten Prüfpunkte und Kopf …“ und „fremde Kernschlüssel …“, die das gewöhnliche Lesen ebenso zusichern |
| „gespeicherte Governance mit leerem und ohne Feld …“ | `PostgresAuditLog`: Governance ohne leere Werte gespeichert | rot; dazu „Altzeile und exakte Fachwerte …“ |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-383` liegt in `done/`; kein Slice aus `wave-011-testabdeckung` oder
`wave-004-kern`, der dasselbe Modul ändert, liegt in `in-progress/`. Läuft neben `slice-384`, `slice-385`, `slice-386`,
`slice-387`, `slice-388` und den übrigen Folge-Slices, soweit die Module verschieden sind.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Gegenstand eines Moduls passt nicht in den Lauf; dann
  teilt der Planner nach Modulen.
- `in-progress` → `open` (blockiert): Ein Fall braucht einen Fake, für dessen Port das Testkit keine Vertragsfälle
  führt, oder eine Naht über Sichtbarkeit oder Konstruktor hinaus; dann bekommt die Lücke einen Träger (Architect bzw.
  eigener Slice), und der Fall bleibt bis dahin im Durchstich.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die drei Durchstich-Targets enden auf dem Closure-Stand mit Exit
0, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fake weicht vom Adapter ab, und der verlagerte Fall prüft das Verhalten des Fakes statt der Zusage; bis die
  Integration seines Adapters dieselben Vertragsfälle fährt, sieht das kein Lauf.
- Der Umzug verliert eine Zusicherung, die der Durchstich nur nebenbei hielt (etwa Audit oder Outbox im selben Fall).
- Ein verlagerter Fall hebt die Zeilenabdeckung eines Moduls, dessen Slice in `wave-011-testabdeckung` noch aussteht;
  dessen Ist beim Start ist höher als im Plan genannt.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

- **Was hat funktioniert:** Die elf Fälle der Audit-Kette laufen in `make test` von `blf-testing` gegen die Fakes, die
  `MemoryContracts` an die Vertragsfälle bindet: neun in `StoredAuditVerifierTest`, zwei in `AuditIssuerKeyRecordTest`,
  Aufbau in `AuditPruefBestand`. `AuditLesepfadDurchstichTest` ist entfallen, `AuditVerifierDurchstichTest` führt allein
  die drei E-Fälle; der Quellsatz `durchstich` hat 226 statt 237 Fälle. Kein Hauptcode, kein neuer Fake eines Ports.
- **Was ging anders als geplant:** Der Gegenstand beider Module passte nicht in einen Lauf (§4 „zu groß“). Der Schnitt
  im Lauf gibt
  [slice-402](../in-progress/slice-402-logik-von-betreiberbindung-siegel-und-katalog-aus-dem-durchstich-ziehen.md)
  22 Fälle
  und die `@TestFactory` aus `blf-security` und `blf-catalog`, dazu die sechs Katalog- und Belegfälle aus `slice-385`;
  alle stehen dort namentlich. Drei Reste der umgezogenen Fälle gingen zuerst an
  [slice-340](../open/slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md), der sie nach seinem §1 nicht
  aufnehmen kann (F-1); sie liegen jetzt als drei Fälle in `AuditPruefLesebildIntegrationTest`, slice-340 ist
  unverändert.
- **Mutationen:** eigene Arbeitsbäume, Tabellen in §3. Unit auf `ca886d7d8`: jede der elf Mutationen am
  Produktionscode machte allein ihren Fall rot. Integration auf `625d2a802`: jede der drei Mutationen am Adapter machte
  ihren Fall rot. Beide Commits liegen im Zweig und kommen mit dem Merge ohne Rebase auf `main` (I-3, V-3).
- **Doku-Update:** Zeile `make test` in `harness/README.md`, `docs/developer/bauen-und-testen.md`,
  `harness/sensors/integration-test.md`; kein öffentlicher Vertrag berührt.
- **Review:** [Review](../../../reviews/2026-12-12-slice-393-review.md), merge-blockierend wegen F-1, danach behoben.
  F-1 (MEDIUM, drei Reste gegen PostgreSQL ohne tragfähigen Träger) behoben durch drei Integrationsfälle in
  `AuditPruefLesebildIntegrationTest` (beschädigter Prüfpunkt als `Damaged`, nicht lesbare Kette als
  `TransactionFailed`, beide Rohformen der Governance mit demselben Digest), je Fall eine Mutation am Adapter rot;
  F-2 (MEDIUM, KDoc und Entwicklerdoku versprachen mehr Prüfung) behoben, beide nennen jetzt die Lesesicht und die
  Fälle der Integration; F-3 (MEDIUM, DoD sagte zu, was §3 als ungebaut führte) behoben, §3 ohne „hält keiner“,
  DoD-Punkt 2 nennt den Halter in der Integration. I-1 (`IKR-SC-01`/`-02` über PostgreSQL ohne Träger nach Nr. 1 b))
  angenommen; I-2 (Zählung in slice-383 „U catalog 7“ statt 9) angenommen, die Summen hier und in slice-402 folgen dem
  Quellstand; I-3 (Zweig-Commits der Mutationen) erledigt durch Merge ohne Rebase.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-393-verifikation.md), verifiziert. V-1 (LOW, §1
  schloss Adapterfälle und neue Fälle aus, die DoD sagte drei Integrationsfälle zu) behoben durch den Absatz in §1;
  V-2 (INFO, Integrationsstempel von Archiv und Keycloak-Connector ungültig) erledigt durch `make integration-test`
  an der Closure, Stempel in `6f9095c66`; V-3 (INFO, slice-389 trägt die drei E-Fälle über seinen DoD-Punkt)
  angenommen.
- **Belege mit Commit:** `main` (`c7473b645`, Claim von slice-394) in `4a79d0426` gemergt, ohne Konflikt. Auf
  `4a79d0426`: `make gates` Exit 0, 2 min 27 s, kein Stempel geändert. Danach nacheinander nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a): `make durchstich` Exit 0,
  226 Fälle, 0 rot, 5 min 50 s; `make durchstich-keycloak` Exit 0, 12 Fälle, 1 min 7 s; `make durchstich-ganzer-weg`
  Exit 0, 1 Fall, 56 s. In einem anderen Arbeitsbaum lief zugleich `make gates`, kein Durchstich. Danach
  `make contract-test` Exit 0 (556 Fälle PASS, 21 s), `make integration-test` Exit 0 (5 Einheiten PASS, Archiv und
  Keycloak-Connector gelaufen, 1 min 50 s), `make stempel-check` Exit 0 (30 s), es nennt danach keine Integrations-
  oder Generator-Einheit ohne gültigen Stempel. `make gates` auf dem Endstand im Commit danach.
- **Risiken aus §6:**
  - Fake weicht vom Adapter ab: **entfallen** — kein neuer Fake eines Ports; was die test-eigenen Verzierer über
    `MemoryAuditChainStore` liefern (`Damaged`, `TransactionFailed`), halten die Integrationsfälle gegen PostgreSQL.
  - Umzug verliert eine Zusicherung: **eingetreten** — drei Adapter-Zusicherungen gegen PostgreSQL (F-1), behoben vor
    der Verifikation.
  - Zeilenabdeckung steigt: **eingetreten** — `blf-security` 50,2 % bei Untergrenze 25 %; `make coverage-check` gibt
    den Hinweis auf 50 %. Er bleibt stehen, die Sperrklinke trägt `wave-011-testabdeckung` (§1).
- **Lerneintrag (benannte Regel-Lücke, Review statt Lauf):** Der Umzug verlor zuerst drei Adapter-Zusicherungen gegen
  PostgreSQL. Sie waren einem Träger (slice-340) zugeschrieben, der sie laut seinem §1 gar nicht aufnehmen konnte.
  Gefunden hat es das Review, kein Lauf. Ein Rest mit Träger ist erst übergeben, wenn Ziel und Abgrenzung des Trägers
  ihn zulassen; das prüft heute allein das Review.
- **Beobachtungs-Register:** Evidenz `slice-393` zu `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren`
  ([Eintrag](../observations/BEO-ALL/abdeckung-beim-umzug-der-tests-verloren/observation.md)), fünftes Auftreten.
  `state.md` bleibt unverändert; die Entscheidung über das Gate „Umzugsbilanz“ liegt beim Menschen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Testquellen,
Build-Konvention, Skripte und Dokumente dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (offen, 1×) — der dritte Liefer-Punkt;
`BEO-ALL/verhalten-erst-im-ganzen-weg` (offen, 1×) — ein Fall mit Wechselwirkung der Worker bleibt E2E;
`BEO-ALL/testdouble-beendet-seine-faeden-nicht` (offen, 1×) — Fakes mit Fäden; verkörpert und zu beachten:
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`.

Alle berührten Sub-Areas GF.

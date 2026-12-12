# Verifikation: slice-393 — 2026-12-12

**Gegenstand:** slice-393, Zweig `slice-393`, Stand `e7beab215` (`main` `d18fae611` mit slice-385 enthalten).
`e7beab215` schreibt allein die Stempel, die `make gates` auf `d958ea947` geschrieben hat.

**Prüfgrundlage:** DoD, §1 und §3 des Plans,
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 a) und b), Nr. 7, §Übergang),
[LH-QA-22](../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen), Review von slice-393
(F-1 bis F-3, I-1 bis I-3), die Träger slice-402, slice-340 und slice-389, §7 von slice-385, Quellstand `ac5cce14a`.

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

- `make stempel-check` im Arbeitsbaum des Zweigs auf dem reinen Stand `e7beab215`, mit `MemoryMax=4G`: Exit 0.
  `test`: 45 von 47 Einheiten übernommen, Stichprobe `test-blf-process-jdk25` und `test-open-iam-access-jdk21` PASS;
  die drei Fixture-Sätze übernommen; `integration-blf-persistence-postgresql-jdk21` gültig. Ungültig gemeldet:
  `integration-blf-archive-postgresql-jdk21` und `integration-open-iam-connector-keycloak-jdk21` (V-2). Danach ist
  der Arbeitsbaum unverändert.
- Mutationsprobe in einem Wegwerf-Arbeitsbaum des Stands `e7beab215`, danach entfernt: In `StoredAuditVerifier` die
  Abweisung `NOT_INITIALIZED` entfernt, `:blf-testing:test --tests '*StoredAuditVerifierTest'` mit `MemoryMax=8G`.
  Exit 1, rot allein „leere Ketten sind OK ohne Kopf-Anlage, …“, 9 Fälle gelaufen, 1 rot. Das deckt sich mit der
  Mutationstabelle in §3.

Gelesen statt gefahren:

- Nachweis `.harness/state/gates-passed.head` nennt `d958ea947`; `e7beab215` ändert dagegen allein `stempel/`, und
  `make stempel-check` übernimmt diese Stempel.
- Die übrigen Mutationen der Tabelle in §3 (Unit auf `ca886d7d8`, Integration auf `625d2a802`).

Nicht gefahren: Durchstiche, `make gates`, `make integration-test-blf-persistence-postgresql`. Für F-1 war der Lauf
nicht nötig: Der Stempel der Einheit ist für den Stand gültig, und die Zusicherungen sind gelesen (unten).

## DoD

- **Audit-Kette: Fälle in `make test` gegen Fakes, aus `durchstich` entfernt, Ziel slice-402 dort namentlich:**
  erfüllt. `AuditLesepfadDurchstichTest` ist entfernt, `AuditVerifierDurchstichTest` führt allein die drei E-Fälle
  („die produktive Prüfung …“, „Operator-JVM meldet 0 1 und 2 …“, „Operator-JVM meldet allein …“). Die elf Fälle
  liegen in `StoredAuditVerifierTest` (9) und `AuditIssuerKeyRecordTest` (2); `AuditPruefBestand` baut auf
  `MemoryUnitOfWork`, `MemoryAuditLog`, `MemoryAuditChainStore` und `MemoryTenantRegistry`, die `MemoryContracts` an
  die Vertragsfälle bindet. Die Stempel `test-blf-testing-jdk21` und `-jdk25` sind gültig. Für slice-402 siehe
  Übergaben.
- **Kein Verlust beim Umzug, Mutation je Fall rot, je neuem Integrationsfall eine Mutation am Adapter:** erfüllt.
  §3 nennt je Fall Quelle, Ziel, Zusicherungen und Rest mit Halter; kein Rest steht ohne Halter. Stichprobe und F-1
  siehe unten. Die Mutationstabellen nennen je Fall einen roten Lauf; eine davon ist selbst nachgefahren.
- **`make gates` grün:** belegt für `d958ea947`, siehe oben. Die Durchstiche und das Aggregat der Integration
  laufen an der Closure. Die Ausnahme für „Umgestellte Adapter“ greift nicht, weil der Diff `referenzanwendung/` und
  `blf-testing` berührt.
- **Review-Report:** erfüllt, `docs/reviews/2026-12-12-slice-393-review.md`.
- **Doku bei öffentlichem Vertrag:** Kein öffentlicher Vertrag ist berührt. Die Zeile `make test` in
  `harness/README.md`, `docs/developer/bauen-und-testen.md` und `harness/sensors/integration-test.md` sind
  nachgezogen.
- **Closure-Notiz, Register, Risiken, Paarungen:** offen, Pflichten der Closure.

Abgleich mit „Ausdrücklich NICHT“ und den Grenzen der Vorgänger: siehe V-1. Keine DoD-Zeile sagt eine höhere
Untergrenze, E2E-Fälle, einen Umbau des Hauptcodes oder Unit-Fälle anderer Module zu. Der Diff ändert keinen
Hauptcode.

## Review-Nachschau

- **F-1:** behoben. Gelesen gegen `git show ac5cce14a:` von `AuditVerifierDurchstichTest`:
  - „ein Prüfpunkt mit leerem Gap …“: setzt `gap = '[]'` wie der alte Fall. Zugesichert sind `[Readable(first),
    Damaged(3)]` aus `verificationCheckpoints` und `TransactionFailed` mit `UNAVAILABLE` aus `checkpoints`. Das ist
    genau der Teil, den der alte Fall über PostgreSQL hielt. Die Befunde (`CHECKPOINT_SIGNATURE_INVALID`,
    `CHECKPOINT_SEQUENCE_GAP`, Sequenz 3, `MANIPULATION`) hält der Unit-Fall gleichen Namens. Dass der Prüfpunkt hier
    nicht echt signiert ist, ändert am Lesen im Adapter nichts.
  - „eine nicht lesbare Kette …“: Die Einengung auf das Lesen der Glieder ist sachlich richtig. Der alte Fall
    benannte `blf_audit` um. Danach scheitert allein das Lesen der Glieder; `blf_audit_checkpoint`, `blf_audit_head`
    und `blf_tenant` bleiben lesbar. Die Prüfung liest erst die Prüfpunkte, dann die Glieder, und bildet jedes
    `TransactionFailed` aus dem Lesebild auf `NOT_EXECUTED` ab (`StoredAuditVerifier.verify`). Der alte Fall wurde
    also über `verificationRecords` rot, und genau das sichert der neue Fall zu, dazu `records`. Die Abbildung auf
    `NOT_EXECUTED` hält der Unit-Fall „geladener leerer Schlüsselbestand …“ über einen Fake, der allein `records` und
    `verificationRecords` scheitern lässt; das deckt sich mit PostgreSQL. Es fehlt nichts.
  - „gespeicherte Governance mit leerem und ohne Feld …“: Beide Rohformen werden über `records` und
    `verificationRecords` gleich gelesen. Das leere `permissions` ist vorhanden, nach dem `UPDATE` fehlt es, und der
    Digest `7cc05a…de1e` ist für beide derselbe. Das `OK` der Prüfung vor und nach dem Eingriff hält der Unit-Fall.
    Zusätzlich sichert der Fall den Ereignis-Hash nach `Kettenglieder` zu.

  Alle drei laufen ohne Core: `AuditJson`, `CanonicalJson` und `Sha256` kommen aus `blf-model`, `Kettenglieder` ist
  der Testtyp der Integration. Der zuvor genannte Träger slice-340 entfällt; der Diff gegen `main` lässt slice-340
  unverändert.
- **F-2:** behoben. Das KDoc von `StoredAuditVerifierTest` und von `AuditPruefBestand` sowie die Entwicklerdoku sagen
  jetzt, dass Beschädigungen allein eine Lesesicht markieren. Die Entwicklerdoku nennt für
  `AuditPruefLesebildIntegrationTest` beschädigte Glieder und Prüfpunkte, die nicht lesbare Kette und die Rohformen der
  Governance. Das sind genau die Fälle, die dort stehen. Dasselbe gilt für `harness/sensors/integration-test.md`.
- **F-3:** behoben. In §3 steht kein „hält keiner“ mehr, und „Benannt statt gebaut“ ist entfallen. Den Rest von
  `IKR-SC-01`/`-02` über PostgreSQL begründet die Zeile mit Nr. 1 b). DoD-Punkt 2 lässt jetzt einen Halter in der
  Integration zu.
- **I-1, I-2:** ohne Aktion, stimmen. **I-3:** offen bis zum Merge, siehe V-3.

## Stichprobe „Fall → Ziel“ gegen `ac5cce14a`

| Zeile | Ergebnis |
|---|---|
| „Seiten und Schlusskopf …“ → V „Seiten über hundert Glieder …“ | entspricht: mehr als eine Seite, `OK`, Von- und Bis-Kennung, `HASH_MISMATCH`, beschädigte Zeile mit `auditId`, `CHAIN_BROKEN`. Lesebild trotz Append, `Damaged` und Abbruch des gewöhnlichen Lesens hält die Integration „Seiten Prüfpunkte und Kopf …“ |
| „leere Ketten bleiben unverändert …“ → V „leere Ketten sind OK ohne Kopf-Anlage …“ | entspricht: beide `OK`, kein `lockHead` (Store wirft bei Aufruf), keine Köpfe, `TENANT_UNKNOWN`, `NOT_INITIALIZED`. Die Abweisung von `lockHead` im schreibfreien Adapter hält die Integration „leere Ketten bleiben im Lesebild leer …“ |
| „ein jüngerer falscher Prüfpunkt …“ → V gleichnamig | entspricht Zusicherung für Zusicherung; `DELETE` auf den Prüfpunkt ist `replaceCheckpoints`, `UPDATE` der Zeile ist `change` |
| „gültig signierter Restore-Gap …“ → V gleichnamig | entspricht: Von-Kennung nach `remove`, `RESTORE_GAP` mit Fenster, falscher Kopf mit beiden Kennungen, `signature = 'broken'` ohne `RESTORE_GAP` |
| `AuditLesepfadDurchstichTest` „Ausstellerleser wiederholt nach Konflikt …“ → A gleichnamig | entspricht: zwei Versuche mit verschiedenen Transaktionen, je Art Versuchszahl und `PERSISTENCE_UNAVAILABLE` |

## Übergaben

- **slice-402:** Jeder Fall, den §3 an slice-402 gibt, steht dort mit dem Namen aus `ac5cce14a`, Zeichen für Zeichen
  geprüft: 3 aus `OperatorBindingPostgresTest`, 2 aus `PseudonymKeyStoreDurchstichTest`, 2 aus `NeuberechnungTest`,
  9 und die `@TestFactory` aus `TenantAllowlistPostgresTest`, dazu die sechs aus slice-385. Diese sechs stimmen mit
  den Zeilen mit Träger `slice-393` in §3 von slice-385 überein. Summe 22 und die `@TestFactory`. Die Klassen liegen
  weiter im Quellsatz `durchstich`.
- **slice-340:** Es gibt keine Übergabe mehr (F-1). Der Plan nennt slice-340 nicht, und der Diff lässt die Datei
  unverändert.
- **slice-389:** siehe V-3.
- **slice-385 §7:** Der Link `../open/slice-402-…` aus `done/` löst auf; `make docs-check-host` ist grün.

## Befunde

| ID | Kategorie | Befund |
|---|---|---|
| V-1 | LOW | §1 „Ausdrücklich NICHT“ schließt „Adapterfälle“ und „neue Fälle“ aus. Nach F-1 fügt der Slice drei Fälle in die Integration des PostgreSQL-Adapters ein, und DoD-Punkt 2 sagt sie zu („je neuem Integrationsfall eine Mutation am Adapter“). In der Sache trägt das: Es sind Reste umgezogener Unit-Fälle, keine Adapterfälle der Inventur, und keine Fälle für die Zeilenabdeckung. §1 sagt das aber nicht, und nach dem Wortlaut sagt die DoD zu, was §1 ausschließt. Das ist ein Befund an der DoD, nicht am Code. Korrektur: ein Satz in §1, dass die Reste der verlagerten Fälle in der Integration der Persistenz zum Umzug gehören. Nicht blockierend. |
| V-2 | INFO | `make stempel-check` meldet `integration-blf-archive-postgresql-jdk21` und `integration-open-iam-connector-keycloak-jdk21` ohne gültigen Stempel. Beide hängen über `integrationImplementation` an `blf-testing` bzw. `open-iam-testing`, deren Eingang sich mit diesem Zweig oder dem Merge geändert hat. Nach §Übergang von [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) ist das ein Befund. Er wird an der Closure mit dem Aggregat `make integration-test` erledigt, das DoD-Punkt 3 ohnehin verlangt. Alles andere ist konsistent. |
| V-3 | INFO | slice-389 nennt die drei E-Fälle von `AuditVerifierDurchstichTest` nicht namentlich. Es trägt sie über seinen DoD-Punkt „jeder Fall, den `slice-383` als E2E führt“, und slice-383 führt die Klasse mit „E 3“. Das reicht als Übergabe. Zu I-3: Die Mutationen nennen die Zweig-Commits `ca886d7d8` und `625d2a802`. Bei einem Merge ohne Rebase liegen sie auf `main`, sonst gilt AGENTS.md §6 an der Closure. |

## Verdikt

**Verifiziert**, nicht blockiert. Die DoD-Liefer-Punkte 1 und 2 sind belegt, Punkt 3 bis zur Closure. F-1 bis F-3 sind
behoben, und die Reste von F-1 stehen jetzt gegen PostgreSQL ohne Core. V-1 ist eine Textkorrektur in §1 vor der
Closure. V-2 erledigt sich mit den Closure-Läufen. Eine Klasse aus einer früheren Runde kehrt nicht wieder.

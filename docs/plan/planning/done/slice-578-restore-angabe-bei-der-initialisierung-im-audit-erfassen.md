# Slice slice-578: Restore-Angabe bei der Initialisierung im Audit erfassen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a) (Restore als
Audit-Ereignis je Mandant, ausgewiesene Lücke) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ·
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md)

**Berührte Spec-Stellen:** `SPEC-222` Nr. 2 a) bis e), Nr. 3 (Signaturausfall), Nr. 4 a) und e) und Nr. 5 · `SPEC-268`
(Millisekunden) · `SPEC-352` Nr. 4 · `SPEC-354` · `SPEC-357` Nr. 3 · `SPEC-428` Nr. 1, Nr. 3 c), d), f) und g), Nr. 4
bis Nr. 6 und Nr. 8 a) · `SPEC-458` Nr. 2 bis Nr. 4 · `SPEC-482` Nr. 5 und Nr. 6 · `SPEC-085` (`E2E-025` mit
Restore-Angabe, `E2E-028` Teil `restore`) — gelesen, nicht geändert; es gilt die Fassung vom
2026-12-24 mit `SPEC-222` Nr. 5 (g).

**Verantwortlich:** Claude (Implementer), Zweig slice-578.

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Nennt der Betreiber beim Start einen Restore, erfasst die Initialisierung ihn vor jedem anderen Schreiben je
Mandant und für die Installation genau einmal im Audit, weist die Lücke in einem signierten Prüfpunkt aus und prüft
danach die Ketten. Eine Manipulation neben der Lücke bleibt ein Befund. Ist ein Signaturschlüssel nicht erreichbar,
startet das System dennoch; ein späterer Start mit derselben Restore-Angabe holt den Prüfpunkt nach.

**Startweg:** Die `Basiskomposition` führt vier getrennte Schritte aus. `SPEC-428` Nr. 3 und
Nr. 8 a) verlangen sie: Erreichbarkeit der Ablage prüfen, Module eintragen, Restore erfassen,
Ablage anwenden. Der Restore liegt zwischen Eintragen und Anwenden, deshalb stellt dieser Slice die
Reihenfolge her (R-20). Gewollte Folge: Ein eigenes Modul, dessen verlangter `MutationParticipant` fehlt, scheitert
beim Anwenden schon beim ersten Start mit `PORT_NOT_CONFIGURED` (`SPEC-125` g) (8)).

**Herkunft:** Die Verifikation von [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md)
(V-2) fand für diesen Teil von [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a)
keinen Slice, der ihn liefert. `RestoreNotice` und `AuditRecovery` stehen als Vertrag in `blf-api`; im Hauptcode setzt
sie nichts um, und keine Stelle erzeugt einen Prüfpunkt.

**Warum ein eigener, vorgezogener Slice:**
[slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) hat drei Liefer-Punkte und
läuft nach
`wave-004-kern` ohne Kante zu
[slice-534](../open/slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md),
[slice-535](../open/slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md),
[slice-538](../open/slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md),
[slice-540](../open/slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md) und
[slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Diese fünf und
die auf 541 folgenden Teile, darunter
[slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md), beschreiben Fälle mit
Restore-Angabe und brauchen eine Initialisierung, die sie entgegennimmt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Umsetzung von `FrameworkLifecycle` mit Zuständen, Frist und vollständigem Bericht — sie baut
  [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) auf dem hier gebauten
  Schritt.
- Keine weiteren Folgen des Restore nach `SPEC-428` Nr. 3 d) (Anforderungen, Öffnungen, Läufe, Kampagnen, Sperren,
  Zurückhalten von Aufträgen) — jeder Teilnehmer bringt sie mit seinem eigenen Slice in `applyRestore` mit; hier wird
  der Aufruf gebaut und am vorhandenen Teilnehmer der Betreiberbindung belegt.
- Keine Restore-Angabe an `BlfModelComposition` — sie bindet weder Ablage noch Betreiberstart, genutzt wird sie von
  Messung und Tests, und ihre Reihenfolge stimmt; den Port selbst baut slice-522.
- Kein Nachholen im laufenden Betrieb und kein Alter des Prüfpunkts als Metrik — beides trägt der Worker aus
  [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) §3; bis dahin
  holt
  allein ein Neustart mit derselben Angabe nach.
- `AuditKeyProvider` ist hier nur mit Restore-Angabe Pflicht des Starts (R-22) — ohne sie signiert bis slice-514
  nichts; die Pflicht für jeden Start nach `SPEC-458` Nr. 4 kommt dort mit dem Worker.
- Kein Festhalten des Restores in `blf_restore` — Tabelle und `lastRestoreId` baut
  [slice-661](../open/slice-661-eigene-datensaetze-externer-module.md), der die Zeile nach
  [ADR-0215](../../adr/0215-restore-eines-mandanten-mit-dem-audit-ereignis-festhalten.md) in die Transaktion des
  Ereignisses legt.
- Kein Nachweis, dass eine Kette verfahrensgemäß entfernt wurde — entfernen kann sie erst slice-514; bis dahin meldet
  die Prüfung `CHAIN_BROKEN` (R-18).
- Kein Merkmal des Brokers — es entsteht mit dem Messaging-Adapter in
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Keine Prüfpunkte nach Zeit oder Zahl und keine Aufbewahrung — sie trägt
  [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md), mit derselben
  Erzeugung.
- Keine Messung von RPO und RTO — sie trägt
  [slice-580](../open/slice-580-wiederherstellung-der-datenhaltung-messen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Audit-Erfassung:** `AuditRecovery` hat in `blf-security` eine Umsetzung für Mandanten und Installation, auch
      bei nicht erreichbarem Schlüssel. Die Zellen R-1 bis R-6, R-14 bis R-19, R-21, R-23, R-25 bis R-27, R-29, R-30,
      R-33, R-34 und E-1 bis E-4 in §3 laufen in `make test`, R-4, R-5, R-15, R-17, R-27 und R-28 in
      `make e2e-embedded`, der Fall am Adapter zu R-17 in `make integration-test`.
- [x] **Initialisierung:** Der Start der Referenzanwendung nimmt die Restore-Angabe des Betreibers entgegen und führt
      die vier Schritte aus §1 in ihrer Reihenfolge aus; er erfasst den Restore vor jedem anderen Schreiben ins Audit,
      ruft danach `applyRestore` der gebundenen Teilnehmer mit den wiederhergestellten Mandanten, wendet die Ablage an
      und liefert die Prüfung je Kette. Je `restoreId` und Mandant wirkt der Teilnehmer einmal. Die Zellen R-7 bis
      R-11, R-20, R-22, R-24, R-31 und R-32 laufen in `make test`.
- [x] **Nachweis:** R-12 und R-13 laufen in `make e2e-embedded` mit eigenem Tag zu
      [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a) neben dem aus
      slice-315; R-12 belegt auch die Reihenfolge aus R-20. Die Betreiberanleitung nennt die Übergabe der Angabe, das
      Vorgehen bei nicht erreichbarem Schlüssel, das Entfernen der Angabe und den Umgang mit unbekannten Mandanten.

### Abnahme- und Closure-Pflichten

- [x] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Der Implementer fährt vor dem Review einmal `make e2e-embedded`, weil sich Start und Verdrahtung der Komposition
      ändern.
- [x] `SPEC-542` Anm. 10 Nr. 7 ist ausgelöst (Dateien unter `referenzanwendung/`): Die Closure fährt alle E2E-Targets
      nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün. — Exit 0 auf `4be8e4e93` und auf `main` (`4ce502cbe`).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/AuditVerification.kt` | update | `restoredAt` an `recordRestore` und `recordInstallationRestore`; `recordRestore` liefert `Boolean`: `false` allein für einen nach dem Restore angelegten Mandanten; das KDoc von `AuditRecovery` zieht mit |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Lifecycle.kt` | update | `InitializationParticipant.applyRestore(restore, restoredTenants: Set<TenantId>)`; Grenzen der Angabe in `RestoreNotice` (E-1, E-2); KDoc von `InitializationFailed` zu `parameter` und `tenantId` |
| `tools/repo/ports/signaturstand.txt` | update | neu geschrieben mit `make port-signaturen-schreiben` |
| `blf/core/blf-security/src/main/` (Paket `audit/chain`) | neu | `StoredAuditRecovery` setzt `AuditRecovery` um, `RestoredChain` liest die Kette und rechnet die Lücke, `AuditCheckpointCreation` wählt den Schlüssel und erzeugt und signiert den Prüfpunkt; die Signaturprüfung liegt gemeinsam mit den Prüfungen in `AuditCheckpointSignatures` |
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/FrameworkLog.kt` | neu | Metrik und Logeintrag mit `tenant_id` bzw. `scope`; ohne `Observability` geht der Logeintrag an `System.Logger` (R-14). Erfassung und Initialisierung nutzen ihn |
| `blf/core/blf-security/src/main/` (`audit/chain/AuditCheckpointChecks.kt`) | update | ein `gap` gilt allein von r + 1 bis n - 1 und mit `from` nicht nach `to`, auch ohne Sprung (R-23) |
| `blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/AdoptOperatorBindings.kt`, `blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/OperatorBindingRecords.kt` | update | `applyRestore` setzt Stände und Belegungen allein bei den Mandanten aus `restoredTenants` zurück (R-26). Ob ein Mandant nach dem Restore angelegt ist, entscheidet allein `recordRestore` an der Kette (`SPEC-222` Nr. 5 (a)); `since` des Mandantensatzes genügt nicht. Je Mandant hält eine Zeile fest, dass die `restoreId` gewirkt hat, geschrieben in der Transaktion des Zurücksetzens: eine weitere Zeile in `blf_operator_binding_state` mit eigenem `state_key`, das Schema bleibt. `AUDIT_RESTORE` allein belegt das nicht, weil der Start zwischen Ereignis und Teilnehmer abbrechen kann (R-11). `resetClaims` liest bis zur leeren Seite; mit Belegungen, die bleiben, braucht das Freigeben einen Cursor |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RestoreInitialization.kt` | neu | Schritte d) und g) der Initialisierung mit `RestoreNotice`; sammelt die Mandanten, für die `recordRestore` `true` liefert, und ruft damit die Teilnehmer; gerufen wird `recordRestore` bei jeder Initialisierung mit Angabe |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` | update | `readHead` für die Installation liest ohne Kennung, ob ein Kettenkopf besteht; jeder andere Zugriff bleibt ohne Kennung `INSTALLATION_CONFIGURATION_INVALID` (R-17). Der Speicher im Testkit zieht mit |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | übergibt `IdentityArchiveStartup` die Bausteine und ruft es einmal. Nimmt die Angabe und `auditKeys: AuditKeyProvider?` ohne Voreinstellung eines Schlüssels an und reicht ihn an Erfassung und Prüfung. Anlegen tut ihn der Aufrufer, also der Betreiber der Anwendung; in den Tests `MemoryAuditKeys` mit im Lauf erzeugten Schlüsseln. `AuditOperatorKeyFile` ist dafür ungeeignet: Es signiert nicht, und jeder Start gälte als Signaturausfall |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/IdentityArchiveStartup.kt` | update | führt die vier Schritte und die Prüfung in einer Methode aus: Ablage erreichbar, Module eintragen, Restore, Ablage anwenden. R-8, R-9 und R-20 laufen an dieser Methode, R-22 in `BasiskompositionTest`: kein Verbindungsaufbau, kein Eintrag im Modulverzeichnis. Dass die `Basiskomposition` sie ruft und die Angabe weiterreicht, belegt R-12 |
| `blf/core/blf-security/src/test/`, `blf/core/blf-engine/src/test/`, `blf/testing/blf-testing/src/test/`, `referenzanwendung/src/test/` | neu, update | Unit-Zellen; `RestoreErfassungTest`, `RestoreNachholenTest`, `RestoreInitialisierungTest` und `RestoreStartReihenfolgeTest` tragen die Zellen. `ProvisioningModuleStartTest` und `BasiskompositionTest` folgen dem Startweg: Die Module stehen vor dem Anwenden der Ablage im Verzeichnis, ein für die Eintragung unlesbares Verzeichnis scheitert schon dort, `OperatorBindingAdoptionTest` und `OperatorBindingOperationsTest` folgen R-11 und R-26, in `AuditPruefoperationTest` wird im Fall `gap-restore` `AuditGap(3, 1, …)` zu `AuditGap(3, 2, …)`, der alte Bereich bleibt als roter Fall, und das KDoc zieht mit (R-23) |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` | update | allein der Fall zu `readHead` ohne Kennung (R-17) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/LifecycleParticipantScenarios.kt`, `blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryLifecycleParticipation.kt` | update | neue Signatur von `applyRestore` |
| `tools/repo/process-proof/soll.tsv` | update | führt den Konstruktor der `Basiskomposition` mit Signatur und Prüfwert; Angabe und `AuditKeyProvider` ändern beides |
| `referenzanwendung/src/durchstich/` | neu | R-12 und R-13, Signierer mit im Lauf erzeugten Schlüsseln; R-4, R-5, R-15, R-17, R-27 und R-28 an PostgreSQL, mit einem Testaufbau aus Erfassung und Kettenspeicher wie in `AuditVerifierPostgresFixture`, ohne `Basiskomposition`. `OperatorBindingPostgresTest` ruft `applyRestore` und den Konstruktor von `AdoptOperatorBindings` und zieht mit |
| `docs/user/betrieb-restore.md` | update | Nach „wiederholt die Schritte des Restores nicht“: Ist der Signaturschlüssel eines Mandanten nicht erreichbar, gelingt der Start, `WARN` nennt den Mandanten, und der Prüfpunkt fehlt; nach Rückkehr des Schlüssels mit unveränderter Angabe neu starten; bis dahin meldet eine Prüfung mit einer verlorenen Nummer `CHECKPOINT_NEWEST_MISSING`. Außerdem: Eine ungültige `restoreId` weist der Konstruktor mit `IllegalArgumentException` ab, nicht `INITIALIZATION_STATE_INVALID` (`SPEC-428` Nr. 6). Zusätzlich: „Entfernen Sie die Restore-Angabe, sobald alle Instanzen `READY` sind und kein Prüfpunkt aussteht. Solange sie übergeben wird, signiert ein Neustart einen gelöschten Prüfpunkt des Restores erneut.“ und „Nennt `lastKnownSequences` einen Mandanten, den die Sicherung nicht enthält, startet das System und schreibt je Eintrag ein `WARN`. Prüfen Sie dann die Schreibweise.“ |
| `docs/referenzanwendung/` | update | Übergabe der Angabe und des `AuditKeyProvider` in der Referenzanwendung; `AuditOperatorKeyFile` genügt dafür nicht |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | neue Fälle, Matrix, Stempel aus den Läufen |

**Zellen** (r ist die `sequence` des jüngsten wiederhergestellten Prüfpunkts, L die `lastKnownSequence` des Betreibers,
S die Sekunden bis `restoredAt`, n die `sequence` des neuen Prüfpunkts):

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| R-1 | r = 5; L = 8, L = 5, L = 3; danach je eine Prüfung mit der verlorenen Nummer 7 | L = 8: n = 9, `gap` 6 bis 8; L = 5 und L = 3: n = 6, `gap` 6 bis 5; immer `from` = `occurredAt` des Kettenkopfs, `to` = `restoredAt`; die Prüfung meldet `RESTORE_GAP`, kein `MANIPULATION`; die Prüfung mit 7 meldet nach L = 8 kein `MANIPULATION`, nach L = 5 und L = 3 `CHECKPOINT_NEWEST_MISSING` | n = r + 1; `toSequence` = L; `to` = Uhr statt `restoredAt` | Unit |
| R-2 | L fehlt; S je unter und über r; danach Prüfung mit einer verlorenen Nummer unter n und, nach Löschen des neuen Prüfpunkts, mit n | n = max(r, S) + 1, `toSequence` ist n - 1; die verlorene Nummer ergibt kein `MANIPULATION`, der gelöschte Prüfpunkt `CHECKPOINT_NEWEST_MISSING` | n aus r allein | Unit |
| R-3 | Restore eines Mandanten und der Installation; eigener Lauf mit einem älteren Prüfpunkt, dessen Anker nicht die Kettenwurzel ist | `AUDIT_RESTORE` trägt `restoreId`, Grenzen der Lücke und `headAuditId`, keine Inhalte; der Prüfpunkt ist mit dem Schlüssel des Geltungsraums signiert und als `AUDIT_CHECKPOINT` erfasst; `anchorHash` ist der des vorigen Prüfpunkts | `headAuditId` des neuen Ereignisses bzw. Schlüssel eines anderen Geltungsraums; Anker immer die Kettenwurzel | Unit |
| R-4 | dieselbe `restoreId` zweimal nacheinander und in zwei Instanzen gleichzeitig; danach eine andere `restoreId` | je Kette genau ein Ereignis und ein Prüfpunkt mit `gap`; die andere `restoreId` wirkt erneut | Prüfung auf vorhandene `restoreId` ausgelassen bzw. ohne Sperre | Unit, E2E |
| R-5 | Schlüssel beim Prüfpunkt nicht erreichbar (je ein Lauf: `keys` wirft, kein gültiger Schlüssel, `sign` wirft); danach ein weiteres Ereignis; danach Start mit derselben Angabe und erreichbarem Schlüssel | Erster Start gelingt: ein `AUDIT_RESTORE`, kein Prüfpunkt, `WARN` ohne Schlüsselmaterial und ohne Text der Ausnahme. Zweiter Start: kein zweites Ereignis, ein Prüfpunkt mit den Grenzen des Ereignisses, Kopf ist das jüngste Ereignis. Dazwischen: Wirft `sign`, enthält das Ergebnis des ersten Starts auch bei L über r kein `MANIPULATION`, eine Prüfung mit L meldet `CHECKPOINT_NEWEST_MISSING`; wirft `keys`, steht `NOT_EXECUTED` im Ergebnis; neben dem `WARN` steht dann auch der `ERROR` zu `NOT_EXECUTED` | Ereignis ohne Prüfpunkt gilt als erledigt; der Start scheitert; `from` aus dem Kettenkopf des zweiten Starts; Prüfung beim Start mit L; Ereignis allein gilt als Ausweis | Unit, E2E |
| R-6 | Prüfpunkt mit unzulässiger Zeichenkette nach `SPEC-222` Nr. 2 c) (F58 aus slice-558 §3, bisher slice-514) | `IllegalArgumentException` vor `sign`; der Signierer wird nicht gerufen, es entsteht weder Prüfpunkt noch `AUDIT_CHECKPOINT`, auch kein `AUDIT_RESTORE`; der Start scheitert | Prüfung nach `sign`; Ausnahme als Signaturausfall gewertet | Unit |
| R-7 | Angabe mit L für einen von zwei Mandanten und für die Installation | aufsteigend nach `tenantId`, zuletzt die Installation; jede Kette rechnet mit ihrer Angabe, der andere Mandant ohne | L eines Mandanten für alle verwendet bzw. Installation zuerst | Unit |
| R-8 | Angabe, dazu eine archivierte Löschung und ein archivierter Vermerk | in jeder Kette steht `AUDIT_RESTORE` vor jedem Ereignis dieses Starts; `applyRestore` läuft danach und vor der Ablage | Ablage vor dem Schritt d) angewendet | Unit |
| R-9 | derselbe Bestand ohne Angabe | kein `AUDIT_RESTORE`, kein `applyRestore`, keine Prüfung im Ergebnis; Löschung und Vermerk wirken | Schritt d) ohne Angabe ausgeführt | Unit |
| R-10 | Lücke mit verlorenem Prüfpunkt; dazu ein Ereignis außerhalb der Lücke entfernt; eigener Lauf mit nicht ladbarem Schlüsselbestand eines Mandanten | ohne Entfernen `RESTORE_GAP` als `NOTICE` und kein `MANIPULATION`; mit Entfernen `CHAIN_BROKEN`; der Start gelingt in beiden Fällen, das Ergebnis führt je Kette eine Prüfung, aufsteigend nach der UTF-8-Bytefolge von `tenantId`, zuletzt die Installation ohne `tenantId`; je `MANIPULATION` und je `NOT_EXECUTED` ein Logeintrag `ERROR` mit Code und `tenant_id`, für die Installation mit `scope` gleich `installation` | Befund innerhalb des Mandanten als Lücke gewertet bzw. Start scheitert am Befund bzw. Logeintrag bei `NOT_EXECUTED` ausgelassen bzw. `tenant_id` an der Installation | Unit |
| R-11 | `applyRestore` eines Teilnehmers scheitert; danach neuer Start mit derselben Angabe. Eigener Lauf: Teilnehmer hat gewirkt, danach übergibt der Betreiber seine Bindungen; Start einer zweiten Instanz mit derselben Angabe, danach Start mit anderer `restoreId` | Fehler mit Code, keine Anfrage bedient; danach wirkt der Teilnehmer, und je Kette bleibt es bei einem Ereignis. Eigener Lauf: Stand, Belegungen und Zugang der ersten Instanz bleiben; die andere `restoreId` setzt erneut zurück | Teilnehmer nach erfasster `restoreId` übersprungen; Teilnehmer setzt bei jedem Start zurück (Stand auf `main`) | Unit |
| R-12 | `E2E-025` mit Restore-Angabe: PostgreSQL zurückgesetzt, Ablage behält ihren Stand und ist zuerst angehalten; danach ein dritter Start mit derselben Angabe | zuerst `ARCHIVE_UNAVAILABLE` ohne bediente Anfrage; danach sind Löschung und Vermerk vor der ersten Anfrage wirksam, je Kette ein `AUDIT_RESTORE` auch nach dem dritten Start, die Lücke ist ausgewiesen | Angabe beim zweiten Versuch verworfen; beim dritten doppelt erfasst; `Basiskomposition` reicht die Angabe nicht weiter | E2E |
| R-13 | `E2E-028`, Teil `restore`: zwei Instanzen mit derselben Angabe | beide starten; je Kette genau ein `AUDIT_RESTORE`; beide führen die Prüfung je Kette | wie R-4 | E2E |
| R-14 | Restore eines Mandanten und der Installation, je mit und ohne Observability-Adapter | je Prüfpunkt die Metrik `blf.audit.checkpoint` und ein Logeintrag `INFO` mit `sequence` und `tenant_id` bzw. `scope`, ohne Inhalte | Meldung ausgelassen bzw. ohne `sequence` | Unit |
| R-15 | Prüfpunkt steht aus, Schlüssel erreichbar; je ein Lauf: Start ohne Angabe; `AUDIT_RESTORE` ohne jede Angabe in die Datenbank eingefügt; Start mit derselben `restoreId`, aber anderem L bzw. anderem `restoredAt`; Start mit einer älteren `restoreId`, nachdem ein jüngeres `AUDIT_RESTORE` in der Kette steht. Weitere Läufe: (a) Start mit anderer `restoreId`; (b) Prüfpunkt r nach dem ersten Start gelöscht, Start mit derselben Angabe | kein Prüfpunkt, `sign` nicht gerufen; (a) neues Ereignis und ein Prüfpunkt zur neuen `restoreId`, keiner zur alten; (b) `sign` nicht gerufen; steht der Prüfpunkt aus und passt die Angabe nicht, nennt ein `WARN` mit `tenant_id` bzw. `scope` die Abweichung, hinter einem vorhandenen Prüfpunkt keines | Nachholen allein aus dem gespeicherten Ereignis; Vergleich der Werte ausgelassen, je einzeln auch `fromSequence`; das ältere statt des jüngsten Ereignisses maßgeblich; `WARN` bei abweichender Angabe ausgelassen bzw. auch mit vorhandenem Prüfpunkt | Unit, E2E |
| R-16 | Kette mit Ereignissen ohne Prüfpunkt; L fehlt bzw. L = 4. Eigener Lauf: Mandant in `ACTIVE`, alle Ereignisse und Prüfpunkte gelöscht, Kettenkopf steht | `fromSequence` 1; n = S + 1 bzw. 5. Eigener Lauf: Ereignis und Prüfpunkt entstehen, `from` ist `1970-01-01T00:00:00Z`, weil das Ereignis zum Kettenkopf nicht lesbar vorhanden ist, `headAuditId` die des stehenden Kopfs, `anchorHash` ist die Kettenwurzel, die Prüfung meldet `CHAIN_BROKEN`, der Start gelingt | fehlender Prüfpunkt bricht ab; Anker aus dem Vorgänger des ersten vorhandenen Ereignisses; Start scheitert am fehlenden Ereignis | Unit |
| R-17 | Kette der Installation, an die nie angefügt wurde; mit `INSTALLATION_ID`; ohne sie je ein Lauf ohne und mit bestehender Kette der Installation. Träger ohne Kennung ist die Erfassung, nicht die `Basiskomposition`: deren Kennung hat eine Voreinstellung. Dazu am Adapter `readHead` der Installation ohne Kennung, mit und ohne Kopf | `AUDIT_RESTORE` ist das erste Ereignis, ohne `headAuditId`; `from` ist `1970-01-01T00:00:00Z`; Anker ist die Kettenwurzel, Kopf das Ereignis; kein `MANIPULATION`. Ohne Kennung und ohne Kette: Schritt und Prüfung der Installation entfallen, der Start gelingt. Ohne Kennung, mit Kette: `INSTALLATION_CONFIGURATION_INVALID` mit `INSTALLATION_ID` in `parameter`, kein `AUDIT_RESTORE` in irgendeiner Kette. Am Adapter: ohne Kennung nennt `readHead`, ob ein Kopf besteht | leere Kette übersprungen; `from` = `to`; Installation bei fehlender Kennung stets übersprungen; Prüfung der Kennung erst nach den Mandanten; `readHead` wirft ohne Kennung (Stand auf `main`) | Unit, E2E; Fall am Adapter Integration |
| R-18 | Mandant in `DELETED` ohne Ereignis und Prüfpunkt, Kettenkopf steht; eigener Lauf mit bestehender Kette | ohne Kette: kein Ereignis, kein `sign`, die Prüfung steht im Ergebnis und meldet `CHAIN_BROKEN`, der Start gelingt; mit Kette: erfasst und geprüft wie jede andere | jeder Mandant in `DELETED` übersprungen; Prüfung bei entfernter Kette ausgelassen; Ereignis an die entfernte Kette angefügt | Unit |
| R-19 | Mandanten A und B, Schlüssel fehlt allein bei A; eigener Lauf: Schlüssel fehlt allein der Installation | Start gelingt; B und die Installation haben ihren Prüfpunkt, A nicht; beide haben ihr Ereignis. Eigener Lauf: Start gelingt, jeder Mandant hat seinen Prüfpunkt, die Installation allein ihr Ereignis | Ausfall bei A beendet den Schritt; Ausfall an der Installation beendet den Start | Unit |
| R-20 | Startweg der `Basiskomposition` mit Restore-Angabe, Löschung und Vermerk in der Ablage; Modulverzeichnis im Sicherungsstand leer | Reihenfolge: Ablage erreichbar geprüft, Module eingetragen, `AUDIT_RESTORE`, Löschung, Vermerk, Freigabe. Bricht die Löschung ab, steht das Modulverzeichnis schon. Ohne Angabe dieselbe Reihenfolge ohne `AUDIT_RESTORE`. Ist die Ablage nicht erreichbar, ist kein Modul eingetragen | Eintragen nach dem Anwenden der Ablage (Stand auf `main`) | Unit, E2E mit R-12 |
| R-21 | Bestand mit je einem widerrufenen, kompromittierten, abgelaufenen und noch nicht gültigen Schlüssel neben zwei gültigen; eigener Lauf mit gleichem `validFrom` | signiert wird mit dem gültigen Schlüssel mit dem spätesten `validFrom`, bei Gleichstand mit der kleinsten `keyId`; der Bestand wird vor dem Signieren gelesen | je Bedingung der Wahl einzeln ausgelassen | Unit |
| R-22 | Start mit Restore-Angabe ohne gebundenen `AuditKeyProvider` | `PORT_NOT_CONFIGURED` mit dem Portnamen, bevor Module eingetragen sind oder ein Ereignis entsteht | fehlender Port als Signaturausfall gewertet | Unit |
| R-23 | signierter Prüfpunkt n = r + 1 mit `gap` von r + 1 bis n - 1; je ein Lauf mit `toSequence` unter r, `toSequence` über n - 1, falschem `fromSequence` und `from` nach `to` | der erste ergibt `RESTORE_GAP`, jeder andere `CHECKPOINT_SEQUENCE_GAP` | jedes `toSequence` unter n zugelassen (Stand auf `main`); je Bedingung einzeln ausgelassen | Unit |
| R-24 | Angabe mit L für einen bestehenden und einen nicht geführten Mandanten | Start gelingt; der bestehende rechnet mit seinem L; für den anderen kein Ereignis, kein `sign`, keine Prüfung im Ergebnis, genau ein `WARN` mit seiner `tenant_id` | Start scheitert; Eintrag ohne `WARN` verworfen; Kette für ihn angelegt | Unit |
| R-25 | Kettenkopf nach `restoredAt` (nachgereichte Angabe) | `from` = `to`; `RESTORE_GAP`, kein `MANIPULATION` | `from` bleibt der Zeitpunkt des Kopfs | Unit |
| R-26 | Mandant C nach `restoredAt` angelegt, danach Start einer weiteren Instanz mit derselben Angabe; daneben die Kette der Installation, deren erstes Ereignis `AUDIT_RESTORE` ist und deren Prüfpunkt aussteht. Eigener Lauf: wiederhergestellter Mandant, nach `restoredAt` gesperrt und wieder freigegeben | bei C kein `AUDIT_RESTORE` und kein Prüfpunkt des Restores, die Prüfung von C steht im Ergebnis; der erste Start setzt Stand und Belegungen jedes wiederhergestellten Mandanten zurück, kein Start ändert die von C; `restoredTenants` enthält C nicht, auch keinen Mandanten, der erst nach dem Erfassen und vor `applyRestore` entsteht; bei der Installation wird der Prüfpunkt nachgeholt. Eigener Lauf: Er wird erfasst und zurückgesetzt | jede Kette ohne diese `restoreId` erfasst; Teilnehmer wirkt auf jeden Mandanten (Stand auf `main`); Entscheidung nach `since` des Mandantensatzes; Menge aus dem Mandantensatz statt aus `recordRestore`; Ausnahme gilt auch für die Installation | Unit |
| R-27 | `restoredAt` in Nanosekunden, Prüfpunkt steht aus, Start mit derselben Angabe, auch gegen PostgreSQL | nachgeholt; `from` und `to` auf Millisekunden abgeschnitten | Vergleich mit dem ungekürzten Wert | Unit, E2E |
| R-28 | zwei Instanzen holen gleichzeitig nach | ein Prüfpunkt, ein `AUDIT_CHECKPOINT` | Prüfung auf vorhandenen Prüfpunkt vor der Sperre des Kettenkopfs | E2E |
| R-29 | wiederhergestellter Mandant ohne Ereignis und ohne Kettenkopf; erster Start ohne Schlüssel, zweiter Start mit derselben Angabe und Schlüssel | `recordRestore` liefert beide Male `true`, der Prüfpunkt ist nachgeholt, kein zweites `AUDIT_RESTORE` | `AUDIT_RESTORE` als erstes Ereignis zählt als Anlage nach dem Restore | Unit |
| R-30 | je ein Lauf: jüngster Prüfpunkt strukturell beschädigt; jüngster lesbar mit ungültiger Signatur und gefälschtem `anchorHash`, Anfang der Kette entfernt; kein Prüfpunkt mit gültiger Signatur; Ereignis zum Kettenkopf beschädigt; ein früheres Ereignis beschädigt. Zwei weitere Läufe, je mit gekürzter Kette: (a) der Schlüssel des jüngsten Prüfpunkts fehlt im Bestand, danach nachgereicht; (b) `keys` wirft beim ersten Start, zweiter Start mit derselben Angabe | Start gelingt, `AUDIT_RESTORE` und Prüfpunkt entstehen; r ist die `sequence` des schadhaften Prüfpunkts, `anchorHash` der des jüngsten mit gültiger Signatur, sonst die Kettenwurzel; `from` ist bei beschädigtem Kopf `1970-01-01T00:00:00Z`; die Prüfung meldet den Schaden, im zweiten Lauf `CHECKPOINT_SIGNATURE_INVALID` und `CHAIN_BROKEN`, auch in einer späteren Prüfung. (a) sein `anchorHash`, `CHECKPOINT_KEY_UNKNOWN`, kein `CHAIN_BROKEN`; nach dem Nachreichen kein `MANIPULATION`. (b) nach dem ersten Start steht der Prüfpunkt aus, nach dem Nachholen trägt er den richtigen Anker | Lesen mit `checkpoints` bzw. `records`; Anker des jüngsten lesbaren Prüfpunkts ohne Prüfung der Signatur; r aus dem jüngsten gültigen; (a) unbekannte Signatur gilt als ungültig; (b) Rückfall auf die Kettenwurzel | Unit |
| R-31 | Mandant wird `DELETED`, nachdem der Restore seinen Zustand gelesen hat; eigener Lauf mit zwei Mandanten | die Löschung wartet, danach steht keine Zeile des Mandanten ([LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c)); alle Mandantensätze sind geteilt gesperrt, bevor die erste Zeile entsteht (`SPEC-386` Nr. 6) | Zustand ohne Sperre gelesen; Sperre je Mandant erst vor seiner Zeile | Unit |
| R-32 | Bindung über die `Basiskomposition` übergeben, danach Start mit Restore-Angabe, erneute Übergabe und weiterer Start mit derselben Angabe | nach dem ersten Start gilt weder Bindung noch Belegung, nach dem weiteren bleiben beide | `operatorBindings` fehlt in den Teilnehmern des Restores in `Basiskomposition` | Unit (`BasiskompositionTest`) |
| R-33 | Kette mit mehr als 100 Ereignissen vor dem Restore; zwei Starts mit derselben Angabe | `from` ist der Zeitpunkt des Kettenkopfs; ein `AUDIT_RESTORE`, ein Prüfpunkt | allein die erste Seite gelesen; `AUDIT_RESTORE` allein auf der ersten Seite gesucht | Unit |
| R-34 | Transaktion der Erfassung scheitert ein-, vier- und fünfmal mit `CONFLICT`, einmal mit `UNAVAILABLE`; eigener Lauf: Lesen der Mandanten in der Initialisierung scheitert | bis zum fünften Versuch wiederholt, ein Ereignis und ein Prüfpunkt; danach und bei `UNAVAILABLE` sofort `PERSISTENCE_UNAVAILABLE` ohne Ereignis; eigener Lauf: `InitializationFailed` mit diesem Code und Ursache | keine Wiederholung; ein Versuch mehr; jeder Fehler wiederholt; `TransactionFailed` durchgereicht, je an Erfassung und Initialisierung | Unit |
| E-1 | `RestoreNotice` mit letzter bekannter Nummer je Feld: 0, 10^15, −1, 10^15 + 1, `Long.MAX_VALUE`; ungültig allein der zweite Eintrag von `lastKnownSequences` | 0 und 10^15 gelingen, alles andere ist `IllegalArgumentException`; der Text nennt das Feld, nicht den Wert | eine Grenze fehlt oder ist um eins verschoben; `installationSequence` ungeprüft; allein der erste Eintrag geprüft; Wert im Text | Unit (`RestoreNoticeTest`) |
| E-2 | `RestoreNotice` mit `restoredAt` am Rand und eine Nanosekunde davor bzw. danach | `1970-01-01T00:00:00Z` und `9999-12-31T23:59:59.999999999Z` gelingen, sonst `IllegalArgumentException` | eine der beiden Grenzen fehlt | Unit (`RestoreNoticeTest`) |
| E-3 | Gespeicherte Nummer r des jüngsten Prüfpunkts, `restoreId` neu, je für einen Mandanten und die Installation: 2^53 − 2, 2^53 − 1, `Long.MAX_VALUE` | r = 2^53 − 2 gelingt mit n = 2^53 − 1; sonst `PERSISTENCE_UNAVAILABLE` mit `sequence`, beim Mandanten mit `tenantId`; Kette und Prüfpunkte unverändert | `IllegalStateException` statt des Codes; Grenze um eins verschoben, nach unten und oben; `tenantId` fehlt | Unit (`RestoreErfassungTest`) |
| E-4 | `restoreId` erfasst, Prüfpunkt vorhanden; danach r = 2^53 − 1 bzw. `Long.MAX_VALUE`; dieselbe Angabe erneut | kein Fehler, kein zweites `AUDIT_RESTORE`, kein neuer Prüfpunkt, `recordRestore` liefert `true` | Grenze vor der Frage nach der erfassten `restoreId` geprüft | Unit (`RestoreNachholenTest`) |

**Abgrenzung zu R-6:** Die `IllegalArgumentException` vor `sign` ist kein Signaturausfall, der Zweig aus R-5 fängt sie
nicht ab. Als nicht erreichbar zählen allein `keys`, die Wahl des Schlüssels und `sign` (`SPEC-458` Nr. 2).

**Mutationen zu R-12.** Lauf am 2026-12-24 auf `5525577c4`, je Mutation eine eigene Umgebung mit PostgreSQL und
Ablage, allein `RestoreAngabePostgresTest`. Rot ist jeweils der Fall „Restore mit getrennter Ablage wird einmal
erfasst und wendet Löschung und Vermerk an“:

| Mutation | Folge im Fall |
|---|---|
| Angabe beim zweiten Versuch verworfen (allein der erste Start des Prozesses mit Angabe reicht sie weiter) | keine Prüfung der Ketten im Ergebnis des Starts |
| Angabe beim dritten Start doppelt erfasst (dieselbe `restoreId` gilt nicht als erfasst) | zweites `AUDIT_RESTORE` |
| `Basiskomposition` reicht die Angabe nicht weiter | keine Prüfung der Ketten im Ergebnis des Starts |

**Mutationen zu E-1 bis E-4.** Lauf am 2026-12-24 auf `dabf094b7` in einer Wegwerfkopie, der Grundlauf war grün. Alle
roten Mutationen der vier Zellen wurden rot, jeweils am Fall der Zelle; dazu eine eingeschlossene obere Grenze von
`restoredAt` (E-2) und ein fehlendes `sequence` (E-3).

**Satztabelle.** Teststufe und rote Mutation stehen bei der Zelle.

| Stelle | Aussage | Zelle, Träger oder Ausnahme mit Grund |
|---|---|---|
| `SPEC-222` Nr. 2 a), b) | Nummer, Kopf und Anker eines Prüfpunkts | R-1, R-2, R-3, R-17 |
| Nr. 2 c) | `gap` nur im ersten Prüfpunkt nach einem Restore; Signatur mit dem Schlüssel des Geltungsraums | R-3, R-4 |
| Nr. 2 c) | signierte Bytes | R-3 (Prüfung liest die Signatur); Form der Bytes: vorhandene Fälle der Prüfung an `AuditCheckpointSignatures` |
| Nr. 2 c) | Abweisung einer unzulässigen Zeichenkette vor `sign` | R-6 |
| Nr. 2 d) | Sperren, lesen, signieren, speichern, `AUDIT_CHECKPOINT` | R-3, R-4 (E2E mit zwei Instanzen) |
| Nr. 2 e) | Metrik und Logeintrag `INFO` je Prüfpunkt | R-14 |
| Nr. 3 | nicht erreichbar, auch bei nicht angelegtem Schlüssel; `WARN` ohne Schlüsselmaterial; fremder Schlüssel ersetzt nie | R-5, R-19 |
| Nr. 3 | Abstand, Wiederholung im Betrieb, Alter als Metrik, Aufbewahrungslauf | Ausnahme: slice-514, dort drei Zellen |
| Nr. 4 a) | Prüfung nach jedem Restore | R-10 |
| Nr. 4 e) | `CHECKPOINT_NEWEST_MISSING` ohne Ausweis | R-1, R-2, R-5 |
| Nr. 5 Einleitung | vor Anfragen, je Mandant aufsteigend, `restoredAt` und `lastKnownSequence` aus der Angabe | R-1, R-7, R-8 |
| Nr. 5 Einleitung | Aufruf bei jeder Initialisierung mit Angabe; bei schon erfasster `restoreId` kein zweites Ereignis, derselbe Rückgabewert, allein das Nachholen | R-4, R-5, R-26, R-29 |
| Nr. 5 (a) | Kopf und r lesen; ohne Prüfpunkt r = 0; beschädigter Prüfpunkt; die ganze Kette | R-1, R-16, R-30, R-33 |
| Nr. 5 (a) | entfernte Kette eines Mandanten in `DELETED`, die Prüfung bleibt; nach dem Restore angelegter Mandant | R-18, R-26, R-29; Nachweis der verfahrensgemäßen Entfernung: Ausnahme, slice-514 |
| Nr. 5 (a), `SPEC-354` | Installation ohne `INSTALLATION_ID`, ohne und mit Kette | R-17 |
| Nr. 5 (b) | `from`, `to`, `fromSequence`, `toSequence`, leerer Bereich, nie benutzte Kette; Ereignis zum Kettenkopf nicht lesbar; `from` nach `to`; Millisekunden (`SPEC-268`) | R-1, R-2, R-16, R-17, R-25, R-27, R-30 |
| Nr. 5 (b) | Herkunft von `lastKnownSequence` beim Betreiber | Ausnahme: Handlung des Betreibers, steht in `betrieb-restore.md` |
| Nr. 5 (c) | `AUDIT_RESTORE` mit seinen Feldern, ohne Kopf ohne `headAuditId` | R-3, R-17 |
| Nr. 5 (d) | n mit und ohne L; verlorene Nummer in der Lücke; Kürzung danach; zu kleines L; Anker ohne vorigen Prüfpunkt und bei schadhaftem, auch mit ungültiger oder unbekannter Signatur | R-1, R-2, R-16, R-30 |
| Nr. 5 (d) | keine höhere Nummer nach beschädigter gespeicherter Nummer: Code, Gegenstand, nichts angefügt; bei erfasster `restoreId` läuft der Start weiter | E-3, E-4 |
| Nr. 5 (e) | Folgen je Teilnehmer, danach Ablage und Prüfung | R-8, R-10, R-11; Ausnahme: Inhalt der weiteren Folgen, §1 |
| Nr. 5 (f) | Installation nach den Mandanten | R-3, R-7 |
| Nr. 5 (g) | Ereignis bleibt, Start läuft weiter, Prüfpunkt steht aus und trägt Grenzen und jüngsten Kopf | R-5, R-19 |
| Nr. 5 (g) | `anchorHash` erst bei der Erzeugung bestimmt; nicht lesbarer Schlüsselbestand ist weder ungültige noch unbekannte Signatur | R-30 |
| Nr. 5 (g) | kein anderer Prüfpunkt, solange er aussteht; Aufbewahrungslauf endet mit Befund | Ausnahme: slice-514, vorher erzeugt nichts sonst einen Prüfpunkt |
| Nr. 5 (g) | Nachholen allein mit gleicher Angabe und gleichen Werten; jüngstes Ereignis maßgeblich; gleichzeitige Versuche ergeben einen Prüfpunkt | R-5, R-15, R-27, R-28 |
| Nr. 5 (g) | bis dahin erklärt kein Ausweis eine fehlende Nummer | R-5 |
| Nr. 5, letzter Absatz | `RESTORE_GAP` gegen `CHECKPOINT_SEQUENCE_GAP`; Ereignis außerhalb der Lücke | R-10, R-23; `sequence` ab 0 abwärts und Sprung ohne `gap`: vorhandene Fälle in `AuditPruefoperationTest` |
| `SPEC-352` Nr. 4 | `recordInstallationRestore` und `verifyInstallationChain` wirken wie je Mandant; `scope` statt `tenant_id` | R-3, R-10, R-14, R-17 |
| `SPEC-428` Nr. 1 | Form der Restore-Angabe; Ergebnis je Kette allein mit Angabe | R-7, R-9, R-10; Ausnahme: Port und vollständiger Bericht, slice-522 |
| Nr. 1 | `applyRestore` mit `restoredTenants`; der Teilnehmer leitet die Menge nicht selbst ab | R-26 |
| Nr. 3 c) | Ablage erreichbar, sonst `ARCHIVE_UNAVAILABLE`; danach Module eintragen | R-20, R-12; Ausnahme: `ModuleUseStore` und Bindung, slice-572 |
| Nr. 3 d) | vor jedem anderen Schreiben; `applyRestore` danach, auch an der Betreiberbindung (`SPEC-366` Nr. 8) | R-8, R-11, R-32; Ausnahme: Merkmal des Brokers und weitere Folgen, §1 |
| Nr. 3 f) | Ablage danach, auch ohne Angabe | R-8, R-9, R-20 |
| Nr. 3 g) | Prüfung ohne `lastKnownSequence` | R-5, R-10 |
| Nr. 4 | Fehler mit Code, nichts bedient, festgeschriebene Schritte bleiben | R-11, R-12, R-20, R-34, E-3 |
| Nr. 5 | erneuter Aufruf; mehrere Instanzen | R-4, R-11, R-13; Ausnahme: Zustände des Ports, slice-522 |
| Nr. 6 | Form der `restoreId` | vorhandener Fall `RestoreNoticeTest` |
| Nr. 6 | Grenzen von `restoredAt` und der letzten bekannten Nummern; 0; Text ohne Wert | E-1, E-2 |
| Nr. 6 | Nummer je Mandant, fehlender Eintrag, Installation; einmal je `restoreId` und Mandant, auch am Teilnehmer; jede Instanz dieselbe Angabe | R-4, R-7, R-11, R-13 |
| Nr. 6 | Nach dem Restore angelegter Mandant: Kein Schritt verwirft, schließt oder beendet etwas | R-26; Ausnahme: Teilnehmer späterer Slices belegen es mit ihren eigenen Folgen, der automatische Entzug einer Kampagne (`SPEC-312` Nr. 8 b)) in slice-509 |
| Nr. 6 | Sperren bis zu einer Freigabe gelten auch für ihn und entstehen mit der nächsten Initialisierung | Ausnahme: Die Sperren bauen slice-674, slice-535 und spätere, §1 |
| Nr. 6 | Eintrag für einen nicht geführten Mandanten | R-24 |
| Nr. 6 | Der Betreiber entfernt die Angabe; solange er sie übergibt, auch erneut, wird ein gelöschter Prüfpunkt des Restores erneut signiert | Ausnahme: Handlung des Betreibers und benannte Grenze, steht in `betrieb-restore.md`; der Weg ist der aus R-5 |
| Nr. 6 | Nach Starts ohne Angabe dieselbe Angabe unverändert erneut übergeben: Nachgelieferte Nachweise ergänzen festgehaltene Stände bis zur Freigabe der Restore-Sperre | Ausnahme: Kennzeichen und Restore-Sperre einer Fachdomäne gibt es hier noch nicht; Träger ist [slice-663](../open/slice-663-umfang-und-konfiguration-einer-zielbindung.md), Zelle „Nachweis fehlt beim Restore“ |
| Nr. 6 | ausstehender Prüfpunkt hindert `READY` nicht; Nachholen ohne zweites Ereignis | R-5, R-19 |
| Nr. 6 | ohne Angabe: Ablage ja, Lücke und Folgen nein | R-9 |
| Nr. 8 a) | Module vor dem ersten Schreiben eines Moduls eingetragen | R-20; Ausnahme: `keeps_restriction_log`, slice-534 |
| `SPEC-441` Nr. 2 e), `SPEC-445` | Wiederholung bei `CONFLICT` bis zum Budget | R-34 |
| `SPEC-446` Nr. 5 | Marke je `restoreId` und Mandant in der Transaktion des Zurücksetzens; keine für einen Mandanten in `DELETED` | R-11, R-31 |
| `SPEC-386` Nr. 6 | Mandantensätze vor den Datensätzen gesperrt | R-31 |
| `SPEC-458` Nr. 2, Nr. 3 | Wahl des Schlüssels; Lesen vor jedem Signieren | R-21; Ausnahme: Lesen im Abstand und Kompromittierung, slice-514 |
| Nr. 4 | Pflicht des Ports | R-22; Ausnahme: Start ohne Angabe, slice-514 |
| `SPEC-482` Nr. 5 | Reihenfolge der Ergebnisse, entfallende Prüfung, Feld fehlt ohne Angabe, Start scheitert nicht, `ERROR` | R-9, R-10, R-17, R-18, R-24, R-30 |
| Nr. 6 | allein die Initialisierung ruft `AuditRecovery` | Ausnahme: Verdrahtung, prüft das Review |
| `SPEC-085` `E2E-025` | Initialisierung mit `RestoreNotice` bei angehaltener, dann erreichbarer Ablage | R-12; Ausnahme: übrige Teile, geliefert mit slice-315 |
| `SPEC-085` `E2E-028` | zwei Instanzen mit gleicher `restoreId`, `auditVerification` je Kette | R-13; Ausnahme: übrige Teile, slice-522 |
| DoD: Audit-Erfassung | Erfassung je Geltungsraum, auch ohne erreichbaren Schlüssel | R-1 bis R-6, R-14 bis R-19, R-21, R-23, R-25 bis R-30, R-33, R-34, E-1 bis E-4 |
| DoD: Initialisierung | vier Schritte, Teilnehmer, Prüfung je Kette | R-7 bis R-11, R-20, R-22, R-24, R-31, R-32 |
| DoD: Nachweis | ganzer Weg an PostgreSQL; Anleitung | R-12, R-13; Anleitung prüft das Review |

**Fitness Function von**
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md):

| Zeile | Stufe | Träger oder Ausnahme mit Grund |
|---|---|---|
| `E2E-025` | E2E | R-12 in `make e2e-embedded`; verteilt mit slice-512 |
| `E2E-026`, `E2E-029`, Sicherung und Restore je Fachbereich | E2E | Ausnahme: Gegenstand ist die Ablage selbst, hier unverändert |
| Sicherheitsfälle zu Öffnung, Bindung und Ablage | E2E | Ausnahme: kein neuer Weg für Principals; die Angabe nimmt allein der Betreiberstart an |
| Port-Contract-Fixtures der Ablage | Unit | Ausnahme: Ports der Ablage unverändert |
| Restore-Test: Lücke ohne Manipulationsbefund | E2E | R-12; Messung von RPO und RTO: slice-580 |

Die Fitness Function von [ADR-0215](../../adr/0215-restore-eines-mandanten-mit-dem-audit-ereignis-festhalten.md) trägt
slice-661 (W-14, W-16 bis W-18), weil erst er `blf_restore` baut.

**Umfang:** 38 Zellen in drei Liefer-Punkten, R-31 bis R-34 aus Review und Verifikation, E-1 bis E-4 zu F-3. Das
Startreview vom 2026-12-24 empfiehlt keinen Schnitt: Erfassen und Nachholen teilen Transaktion, Sperre, Rechnung der
Lücke und Testaufbau. Baufolge: Prüfer (R-23), Erfassung, Startweg mit Teilnehmer, zuletzt das Nachholen. So bleibt
die Naht aus §4 bis zum Schluss ohne Umbau möglich.

**Umziehende Fälle:** Benennt oder verlegt der Bau einen Testfall, steht er mit Ziel und Rest in einer Tabelle nach
`SPEC-544` in diesem Abschnitt (`make umzugsbilanz`).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Die drei Fragen an den Architect sind am 2026-12-24 beantwortet, mit einer
Entscheidung des Nutzers zur dritten:

- Kette ohne Ereignis oder ohne Prüfpunkt: r ist 0, `from` ist `1970-01-01T00:00:00Z`, wenn nie angefügt wurde
  (`SPEC-222` Nr. 5 (a) und (b); R-16, R-17).
- Grenzen von `gap` bei L gleich oder unter r: `toSequence` ist immer n - 1, der Bereich ist dann leer (Nr. 5 (b);
  R-1).
- Signaturausfall nach dem Restore: Das System startet auch ohne erreichbaren Signaturschlüssel; nachgeholt wird mit
  derselben Restore-Angabe (Nr. 5 (g); R-5, R-15, R-19).

Zu R-23 ist die Antwort da: Jeder andere Bereich ist `CHECKPOINT_SEQUENCE_GAP`, auch ohne Sprung der `sequence`. Vor
`next/` ist nichts mehr offen.

**Start** (`next` → `in-progress`): Der Nutzer hat den Bau am 2026-12-24 freigegeben. Die Spezifikation zum Restore
und [ADR-0215](../../adr/0215-restore-eines-mandanten-mit-dem-audit-ereignis-festhalten.md) (`Accepted`) liegen auf
`main`, das Startreview ist eingearbeitet. Offen ist allein:
[slice-714](../done/slice-714-zeitgrenze-ueber-den-ganzen-aufruf-am-keycloak-connector.md) liegt in `done/`.
Beim Start ändert kein Slice in `in-progress/` den Startweg der Referenzanwendung oder das Paket `audit/chain` von
`blf-security`.
[slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) liegt in `done/`. Er gehört zu
`wave-004-kern`; die Closure der Welle wartet auf ihn, nicht er auf sie.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor der Teil von slice-510 mit der Bestandsaufnahme,
[slice-534](../open/slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md),
[slice-535](../open/slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md),
[slice-538](../open/slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md),
[slice-540](../open/slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md),
[slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md),
[slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md),
[slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) oder
[slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) beginnt.
slice-572 ändert dieselbe
Stelle des
Startwegs und baut auf den vier Schritten auf.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Erzeugung des Prüfpunkts verlangt eine Schemaänderung der
  Persistenz; dann trägt ein eigener Slice Erzeugung und Schema, und dieser behält Initialisierung und Nachweis.
- `in-progress` → `next` (zu groß): Ein eigener Slice direkt danach trägt das Nachholen (R-5 ab dem zweiten Start,
  R-15, R-27, R-28, R-29 und den Teil der Installation aus R-26); dieser behält Erfassung, Startweg und Nachweis.
  Zwischen beiden gibt es kein Release.
- `in-progress` → `open` (blockiert): Ein Satz der berührten Stellen lässt zwei Lesarten zu; §6 nennt sie, und der
  Slice wartet auf den Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die drei Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Drei offene Fragen zur Kette ohne Ereignis, zu den Grenzen von `gap` und zum Signaturausfall. — **Ausgang:**
  entfallen, beantwortet am 2026-12-24 (§4).
- Die Prüfung auf `main` nimmt bei n = r + 1 jedes `toSequence` unter n hin, und ein Fall in `AuditPruefoperationTest`
  belegt `toSequence` = L. — **Ausgang:** entfallen, die Spezifikation legt `CHECKPOINT_SEQUENCE_GAP` fest; R-23 baut
  es.
- `AuditKeyProvider` ist bis
  [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) P-4 allein mit
  Restore-Angabe Pflicht, `SPEC-458` Nr. 4 verlangt ihn bei jedem Start. Dazwischen gibt es kein Release; die Zeile
  von `wave-008-release` in der [Roadmap](../in-progress/roadmap.md#nächste-wellen) hält es fest. — **Ausgang:**
  eingetreten, Folge-Slice
  [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md)
  (Zelle P-4).
- Die Prüfung meldet jede entfernte Kette als `CHAIN_BROKEN`, auch eine verfahrensgemäß entfernte. Entfernen kann sie
  erst slice-514; dort stehen Regel und Zellen (P-5, P-6), und R-18 zieht mit. — **Ausgang:**
  eingetreten, Folge-Slice slice-514.
- Bis slice-514 holt allein ein Neustart mit derselben Angabe einen ausstehenden Prüfpunkt nach. — **Ausgang:**
  eingetreten, Folge-Slice slice-514 (Zellen P-1 bis P-3). Bis dahin meldet jeder Start mit Angabe das Ausbleiben als
  `WARN`, und die Anleitung nennt den Neustart.
- [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) und
  [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) bauen auf
  Initialisierung und Prüfpunkt auf; ein anderer Zuschnitt dort verlangt einen Umbau. — **Ausgang:** entfallen.
  Beide beginnen erst nach diesem Slice und planen gegen den gebauten Stand.
- Der Slice liegt auf dem Weg zu mehreren anderen; verzögert er sich, wartet auch
  [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) samt den
  darauf folgenden Teilen. — **Ausgang:** entfallen, der Slice ist geliefert.
- Ist ein `AUDIT_RESTORE` selbst beschädigt, zählt es nicht als erfasst: Der nächste Start mit derselben Angabe schreibt
  ein zweites und einen Prüfpunkt, danach bleibt der Stand stabil. Die Prüfung meldet das beschädigte Ereignis weiter,
  und die Teilnehmer wirken nicht doppelt. — **Ausgang:** entfallen als Risiko dieses Slice: Die Folge ist
  begrenzt, die Prüfung meldet die Ursache weiter, und das KDoc von `RestoredChain` nennt sie.
- Jeder Start mit Angabe liest jede Kette von Anfang an und hält dabei die Sperre ihres Kettenkopfs; das Audit anderer
  Instanzen an derselben Kette wartet so lange. Die Anleitung lässt die Angabe nach dem Restore entfernen. —
  **Ausgang:** eingetreten, Folge-Slice
  [slice-580](../open/slice-580-wiederherstellung-der-datenhaltung-messen.md): Die Dauer ist ungemessen, er misst sie
  im RTO.
- F-3 des Reviews: Für eine zu hohe Nummer in der Angabe oder im Bestand nannte die Spezifikation keinen Code. —
  **Ausgang:** entfallen, `SPEC-428` Nr. 6 und `SPEC-222` Nr. 5 (d) legen Grenzen und Code fest; E-1 bis E-4 bauen es.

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

**Closure, 2026-12-24.** Der Start der Referenzanwendung nimmt nach einem Restore die Angabe des Betreibers entgegen. Er
hält den Restore in der Audit-Kette jedes Mandanten und der Installation fest und signiert die Lücke mit einem
Prüfpunkt. Bindungen und Belegungen aus der Sicherung gelten erst nach erneuter Übergabe. Fehlt der Signaturschlüssel,
startet die Anwendung trotzdem und holt den Prüfpunkt beim nächsten Start mit derselben Angabe nach.

- **Was hat funktioniert:** Die Zellen standen vor dem Bau, und das Startreview fand zehn Punkte im Plan statt im Code.
  Ereignis und Prüfpunkt entstehen unter derselben Sperre; dazu fanden Review und Verifikation nichts.
- **Was ging anders als geplant:**
  - F-1: Wich die Angabe beim zweiten Start ab, blieb der Prüfpunkt ohne Meldung aus. Seit `655b17b95` entsteht `WARN`.
  - V-1 bis V-3: Drei Zusagen hielt der Code, aber kein Fall. `164cfc527` ergänzt sie.
  - F-3: Für zu hohe Nummern nannte die Spezifikation keinen Code. Sie legt ihn jetzt fest; `30f457966` baut es mit E-1
    bis E-4.
- **Berichte:** [Startreview](../../../reviews/2026-12-24-plan-slice-578-startreview.md): zehn Punkte, alle
  eingearbeitet. [Review](../../../reviews/2026-12-24-slice-578-review.md) mit zwei Nachschauen und
  [Verifikation](../../../reviews/2026-12-24-slice-578-verifikation.md) mit Nachverifikation: zuletzt alle nicht
  blockierend.
  - F-1 bis F-5, N-1, V-1 bis V-5: behoben. F-6: kein Handlungsbedarf, die Referenzanwendung führt immer eine Kennung.
  - N-2: offen. Die Codetabellen der Spezifikation und von `docs/user/komposition.md` ordnen eine ungültige `restoreId`
    dem falschen Code zu. Der Widerspruch ist älter als dieser Slice, der Code ist richtig. Der Wortlaut steht im
    Review; die Korrektur ist eine eigene Doku-Änderung des Architects auf `main`.
- **Läufe zur Closure**, 2026-12-24, nach dem Einmischen von slice-633:

| Target | Commit | Exit |
|---|---|---|
| `make process-proof-check` | `f5df59928` | 0 |
| `make test` | `f5df59928` | 0 |
| `make contract-test` | `f5df59928` | 0 |
| `make integration-test` | `f5df59928` | 0 |
| `make spec-abdeckung` | `f5df59928` | 0 |
| `make gates` | `4be8e4e93` | 0 |
| `make e2e-embedded` | `4be8e4e93` | 0 |
| `make keycloak-e2e-embedded` | `4be8e4e93` | 0 |

`4be8e4e93` ergänzt gegenüber `f5df59928` allein Stempel und Abdeckungsmatrix. Der Gate-Nachweis und die Laufnachweise
der E2E-Targets nennen `4be8e4e93` mit sauberem Arbeitsbaum: `make e2e-embedded` 276 Fälle, `make keycloak-e2e-embedded`
14 Fälle und der ganze Weg, kein Fehler, keiner übersprungen. Danach ändern sich allein Dateien unter `docs/`; nach
`SPEC-542` Anm. 10 Nr. 6 b) gelten beide Läufe weiter. `stempel.sh check` nennt keine Einheit ohne gültigen Stempel.

- **Lauf auf `main`:** `make spec-abdeckung` (Matrix unverändert) und `make gates` auf `4ce502cbe`, je Exit 0.
- **Übergaben:**
  - [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) M-12: Der Löschlauf
    entfernt die Marken je `restoreId` beim Übergang nach `DELETED` noch einmal; ein Start mit Angabe kann sie bis dahin
    neu schreiben.
  - slice-514 P-8: `StoredAuditRecovery.record` liest den Mandantenzustand ohne Sperre. Das wird erst zum Fehler, wenn
    das Aufbewahrungsverfahren Ketten entfernt.
- **Lerneintrag, benannte Lücke:** Die Matrix prüfte den Teilnehmer für die Bindungen nur im direkten Aufruf und die
  Kette nur mit wenigen Ereignissen. Ohne Eintrag in der `Basiskomposition` (V-1) wären alte Zielbindungen nach dem
  Restore weiter gültig gewesen. Beim Lesen nur der ersten Seite (V-2) hätte jeder Start ein weiteres Ereignis
  geschrieben. Unter beiden Mutationen blieb jeder Test grün.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Zwei Zellen gehören in jede Matrix, wenn es sie gibt: die
  Verdrahtung einer neuen Wirkung im produktiven Start und ein Bestand über mehr als eine Seite.
- **Geschlossene Spec-Lücke:** Grenzen der Restore-Angabe und der Code bei beschädigter Nummer (`SPEC-428` Nr. 6,
  `SPEC-222` Nr. 5 (d)).
- **Beobachtungs-Register:** Belege zu
  [tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-578.md) (V-1 bis V-3),
  [Plan-Tabelle neben dem Code](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-578.md) (V-4),
  [Kommentar neben dem Code](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-578.md) (V-5)
  und zu N-2
  [zwei Stellen](../observations/BEO-ALL/zwei-stellen-derselben-festlegung-ohne-abgleich/evidence/slice-578.md).
  F-1 ohne Eintrag: einzelner Fehler, im Slice behoben.
- **Risiken aus §6:** vier eingetreten mit Folge-Slice (slice-514, slice-580), die übrigen entfallen; Begründung dort.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`,
`blf-security`, `blf-engine` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (dieser Slice ist
der Träger zu V-2 der Verifikation von slice-315) und `BEO-ALL/tragende-stelle-ohne-fall` (jede Zelle mit roter
Mutation).

Alle berührten Sub-Areas GF.

# Slice slice-557: Abbruchzustand nach RecordViolation im gebundenen Double

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) (Scope);
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 3.

**Berührte Spec-Stellen:** `SPEC-446` Nr. 3 g) (gelesen) · `SPEC-441` Nr. 9 (Vertragsfälle der Persistenz-Ports).

**Verantwortlich:** Claude (Implementer), Zweig slice-557

**Autor:** Claude (Architect). **Datum:** 2026-12-18.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: Spec-Nachschau von
[slice-555](../done/slice-555-folgeinstanz-je-elterninstanz-und-ausloeseereignis-bauen.md) (N-1).
`SPEC-446` Nr. 3 g) sagt: Nach einer `RecordViolation` lässt sich die Transaktion allein zurückrollen. Das gebundene
Double des Testkits schreibt nach einer abgefangenen Verletzung dennoch fest (`MemoryUnitOfWork` ruft `commit` nach
jeder normal endenden Arbeit), und kein Vertragsfall von `RecordStore` oder `UnitOfWork` prüft den Zustand. Ein Modul,
das die Verletzung fängt und weiterarbeitet, besteht `make test` gegen das Double; unter PostgreSQL geht sein Commit
verloren.

**Ziel:** Ein Vertragsfall der Persistenz-Ports hält die abgebrochene Transaktion nach `SPEC-441` Nr. 2 a) — nach einer
`RecordViolation`, einer `StoreViolation` eines Speichers oder einem Fehler der Datenhaltung ist jede weitere Operation,
die `tx` nimmt, und die normale Rückkehr von `work` ein Programmfehler, kein Schreiben des Laufs ist festgeschrieben —,
`VLT-CT-02` hält die Fortsetzung nach einer Verletzung des Tresors, und der PostgreSQL-Adapter und das gebundene Double
bestehen beide.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eigene Fakes in den Test-Tasks der Kern-Module (`StandwahlFixture`, `ProcessKernelFixture`) — sie fahren die
  Vertragsfälle nicht, weil
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 b) keine Kante aus einem Kern-Modul zu den Test-Fixtures deckt; das wäre eine eigene Entscheidung.
- `insertIfAbsent` — liefert nach Nr. 3 g) `false` statt einer Verletzung und lässt die Transaktion fortsetzbar.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] Spezifikation vor dem Code: Der Fall steht als `PERS-CT-28` in `SPEC-441` Nr. 9 (Kennung, Aufbau, Orakel);
      `SPEC-441` Nr. 2 a) nennt die Reaktion, `SPEC-446` Nr. 3 g) und `SPEC-236` Nr. 8 c) verweisen darauf.
      **Festgelegt** (slice-558 §3, F71, 2026-12-18): Sobald eine Operation mit einer `RecordViolation`, einer
      `StoreViolation` eines Speichers oder einem Fehler der Datenhaltung endet, ist die Transaktion bei jeder Bindung
      abgebrochen. Jede weitere Operation, die `tx` nimmt (Speicher, `RecordStore`, Tresor, `PolicyDataSource.view`,
      Verträge in der Transaktion des Aufrufers), und eine normale Rückkehr von `work` sind eine Ausnahme ohne
      Fehlercode, weder `TransactionFailed` noch `BlfException`; nichts wird festgeschrieben, auch kein Schreiben vor
      dem Abbruch, und nichts wiederholt. `PERS-CT-28` prüft es in vier Ausführungen, die vierte mit einem gefangenen
      Fehler der Datenhaltung aus der Fehlerinjektion. Nach einer `StoreViolation` des Tresors bleibt die Transaktion
      fortsetzbar (`SPEC-237` Nr. 4): `VLT-CT-02` verlangt nach jeder Verletzung ein gelingendes `insert` und den
      Commit. Der PostgreSQL-Adapter merkt sich den Abbruch je Transaktion, weil PostgreSQL ein `COMMIT` nach einem
      Abbruch still zurückrollt und der Treiber das nicht meldet, und sichert `insert` und `reseal` des Tresors so ab,
      dass ihre Verletzung die Transaktion nicht abbricht; das gebundene Double hält denselben Zustand.
      **Nachgezogen** (Architect, 2026-12-19, Satztabelle in §3): Auch ein `CONFLICT`, das ein Speicher oder der
      `RecordStore` ohne Fehler der Datenhaltung selbst meldet, bricht die Transaktion ab (`SPEC-441` Nr. 2 a) (1)).
      `PERS-CT-28` hat fünf Ausführungen: die dritte im Aufbau von `relation-store`, die fünfte im Aufbau von
      `counter-store` mit einem gefangenen `CONFLICT` des Zählers.
- [ ] Der Vertragsfall läuft in `make contract-test` grün gegen PostgreSQL und das gebundene Double; eine Mutation des
      Doubles, die nach der abgefangenen Verletzung festschreibt, ist in einer Wegwerfkopie gefahren und rot.

### Abnahme- und Closure-Pflichten

- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Vertragsfälle in `blf/testing/blf-testing/src/main/kotlin/` (`RecordStoreAbort.kt` und `AbortedTransactions.kt` neu, Einträge in `RecordStoreContract.kt`, `RelationStoreContract.kt`, `CounterStoreContract.kt`) | update | `PERS-CT-28` nach der Satztabelle: Ausführungen 1, 2 und 4 über die Probetabellen (`record-store`), 3 im Aufbau von `relation-store`, 5 im Aufbau von `counter-store`; jeder Eintrag nennt die Ausführungen der anderen als `teil`. `RecordStoreSubject` und `satztabellen` bleiben ohne Relation |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ContractSupport.kt`, `RecordStoreContract.kt` | update | neues Mittel `fun interface ContractWriteFaults { fun failNextWrite() }`: das nächste Schreiben eines Speichers in der Transaktion scheitert mit einem Fehler der Datenhaltung, danach arbeitet der Adapter regulär; `RecordStoreSubject` trägt es als Pflicht (`SPEC-299` Nr. 2 d) (3)) |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` (`PersistenzVertragsfaelleTest.kt`, `SchreibFehler.kt` neu neben `CommitFehler.kt`) | update | Integrationsaufbau setzt `ContractWriteFaults` so um, dass PostgreSQL die nächste Schreibanweisung selbst mit einem Fehler beantwortet und die Transaktion abbricht, nicht ein Wrapper ohne Serverfehler: `SET TRANSACTION READ ONLY` vor der nächsten Anweisung, das Schreiben endet mit `25006` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PseudonymVaultContract.kt` | update | `VLT-CT-02`: `insert` und Commit nach jeder Verletzung |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` (`PostgresPseudonymVault`) | keine Änderung | `insert` und `reseal` brechen die Transaktion bei einer Verletzung nicht ab: `blf_vault.insert_entry` und `blf_vault.reseal_entry` in `postgresql-vault.sql` fangen `unique_violation` in einem `EXCEPTION`-Block und liefern `false`; `VLT-CT-02` gegen PostgreSQL belegt es |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` (`PostgresUnitOfWork`, `PostgresCounterStore`, `PostgresRecalculationStore`, `PostgresRecalculationStands`, `PostgresStores` (`RecordStore.find` um `RecordLocks.page`)) | update | `JdbcTransaction` merkt sich den Abbruch je Transaktion nach jeder `SQLException` an Verbindung, Anweisung oder Ergebnis (daraus folgen `RecordViolation` und `StoreViolation` der Speicher), nach einer `SQLException` aus dem Lesegang der Policy und nach jedem `CONFLICT`, das ein Speicher oder der `RecordStore` selbst meldet (`Transaction.aborting`); danach wirft jede weitere Operation, die `tx` nimmt, ohne die Datenbank zu erreichen, und eine normale Rückkehr von `work` rollt zurück und wirft statt festzuschreiben. Anweisungen unter dem Budget der Policy laufen über dessen Verbindung; ein Fehler, den sein Savepoint auffängt (`POLICY_UNAVAILABLE`), bricht nicht ab |
| `MemoryObjectAndRelationStores.kt`, `MemoryRecordStore.kt`, `RecordConstraints.kt`, `MemoryStores.kt`, `MemoryPersistence.kt` (`testFixtures`) | update | jede `RecordViolation` und jede `StoreViolation` von `ObjectStore` und `RelationStore` bricht die Transaktion an ihrer Stelle ab; eine zweite Relation mit derselben `relationId` im Mandanten ist `UNIQUENESS_VIOLATED` (`SPEC-441` Nr. 4 c)), das Double überschrieb sie; `recordStore()` trägt `writeFaults` |
| `PseudonymViolationTest.kt`, `ContractGateTest.kt`, `ContractViolationTest.kt`, `RecordProbeTest.kt` (`blf-testing`, Test-Task) | update | `VAULT_RESEAL_ACCEPTS_FOREIGN_LOOKUP` färbt jetzt auch `VLT-CT-02` rot; `PERS-CT-28` in der Liste von `record-store` und in den Mengen der roten Fälle; Aufbau mit `writeFaults` |
| `blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryDatabase.kt`, `MemoryCounterAndCommandStore.kt`, `MemoryRecalculationStoreJobs.kt`, `MemoryRecalculationStands.kt`, `Defect.kt` | update | `MemoryUnitOfWork` hält den Abbruchzustand nach `RecordViolation`, nach `StoreViolation` von `ObjectStore` und `RelationStore`, nach dem Fehler der Datenhaltung, den `failNextWrite` auslöst, nach einer nicht gewährten Sperre und nach jedem selbst gemeldeten `CONFLICT` des Zählers, der Aufträge und der Berechnungsstände, nicht nach der `StoreViolation` des Tresors; das Double setzt `ContractWriteFaults` um; Defekt `ABORT_NOT_KEPT` färbt `PERS-CT-28` in allen drei Aufbauten rot |
| Fälle, die gegen das Double eine Verletzung fangen und weiterarbeiten | update | Menge nach dem Messbefehl, vor dem Code in §3 genannt; sie zeigen einen Fehler, der unter PostgreSQL schon besteht; Messbefehl: `git grep -n 'catch (.*\(Record\|Store\)Violation'`; im Hauptcode werfen die drei Fänger (`EngineObjectWriter`, `ObjectComponent`, `ObjectRelationWriter`) weiter. Gemessen beim Start (2026-12-19, `main` f19065cf5): kein Testquelltext trifft; der vierte Treffer, `MemoryObjectVault.kt` (`testFixtures`), fängt die `StoreViolation` des Tresors, die die Transaktion nicht abbricht (`SPEC-237` Nr. 4), und bleibt |

**Satztabelle** (Architect, 2026-12-19, nach dem Spec-Commit zu den Fragen des Baus; Stellen in `SPEC-441`):

| Stelle | Satz in Kurzform | Erwartung für den Bau | Rote Mutation |
|---|---|---|---|
| Nr. 2 a), Auslöser | Abgebrochen nach `RecordViolation`, `StoreViolation` eines Speichers, Fehler der Datenhaltung oder einem `CONFLICT`, das ein Speicher oder der `RecordStore` selbst meldet; nach der `StoreViolation` des Tresors fortsetzbar | Adapter und Double setzen den Abbruch an jeder Stelle, an der ein Speicher oder der `RecordStore` selbst `TransactionFailed` wirft. Bestand am 2026-12-19, PostgreSQL: `PostgresCounterStore.lock` (`expected`), `PostgresRecalculationStore.checkReplayedJobId`, `PostgresRecalculationStands.recordCompletedSequence`, `PostgresRecordLocks.page`, dazu jede `SQLException` einer Anweisung. Double: `MemoryCounterAndCommandStore` (`expected`), `MemoryRecalculationStoreJobs.insert`, `MemoryRecalculationStands`, nicht gewährte Sperre in `MemoryDatabase.acquire`. `StandCauseStore.confirm` hat noch keine Umsetzung; sie hält die Regel, wenn sie entsteht | Double ohne Abbruch nach dem `CONFLICT` des Zählers: fünfte Ausführung rot, `RIGHTS` von A steht auf 1; ebenso gegen PostgreSQL ohne Abbruch in `PostgresCounterStore` |
| Nr. 2 a), Folge | Danach wirft jede Operation mit `tx`, die normale Rückkehr von `work` ist eine Ausnahme ohne Fehlercode, nichts ist festgeschrieben | unverändert gegenüber dem Start | `ABORT_NOT_KEPT` (bestehend) |
| Nr. 2 a) (1) | Lesart: `CONFLICT` heißt nach d), dass nichts festgeschrieben ist; die Herkunft ändert daran nichts | keine eigene Stelle im Code, trägt die Zeile „Auslöser“ | — (Begründung) |
| Nr. 9, `PERS-CT-28` Ausführungen 1, 2, 4 | Probetabellen: `RecordViolation` gefangen; gefangen und `get`; Fehler aus `failNextWrite` gefangen | wie gebaut, `record-store` | bestehend |
| Nr. 9, `PERS-CT-28` Ausführung 3 | Im Aufbau von `relation-store`: Quelle und Ziel in eigener Transaktion, dann r1 und eine zweite Relation mit derselben `relationId`, `StoreViolation` gefangen; danach `find` von r1 | Eintrag `PERS-CT-28` in `RelationStoreContract` über `RelationStoreSubject`; `RecordStoreSubject` und die DDL-Vorlage `satztabellen` bleiben unverändert; jeder der drei Einträge nennt als `teil` die Ausführungen der anderen | Double ohne Abbruch nach der `StoreViolation` der Relation: r1 ist festgeschrieben, rot |
| Nr. 9, `PERS-CT-28` Ausführung 5 | Im Aufbau von `counter-store`: `RIGHTS` von A nie erhöht, `ADVANCE` ohne `expected`, dann `ADVANCE` mit `expected` 0, `CONFLICT` gefangen; danach `READ` | Eintrag `PERS-CT-28` in `CounterStoreContract`; Orakel: Ausnahme ohne Fehlercode, weder `TransactionFailed` noch `BlfException`, `RIGHTS` von A auf 0 | wie Zeile „Auslöser“ |

Verworfen, mit Grund: `RecordStoreSubject` um `RelationStore` und `ObjectStore` erweitern und `satztabellen` um Objekt-
und Relationstabellen — der Aufbau von `relation-store` führt beide Speicher samt Schema schon, und der Zweck des Falls
hängt nicht daran, dass die `StoreViolation` neben den Probetabellen entsteht. Abbruch allein nach einem Fehler der
Datenhaltung — das Double meldet Fälle, die unter PostgreSQL ein Fehler der Datenhaltung sind (nicht gewährte Sperre,
doppelte Auftragskennung), selbst; eine Unterscheidung nach Herkunft ließe die Bindungen an diesen Stellen
auseinanderlaufen. Akzeptiertes Negativ: Ein `TransactionFailed`, das ein Modul in eigenem Code wirft (etwa
`IdentityRevisions`), sieht keine Bindung; die Regel nennt deshalb allein Speicher und `RecordStore`. Grund: Kein
Bestandscode fängt `TransactionFailed` innerhalb von `work` und arbeitet weiter (`git grep` am 2026-12-19: jeder Fänger
in `src/main` und `testFixtures` steht außerhalb von `execute` oder wirft weiter).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): kein Slice in `in-progress/` ändert `MemoryDatabase.kt`, `PostgresUnitOfWork.kt`,
`PostgresUnitOfWorkTest.kt` oder den Vorrat der Persistenz (`PostgresConnectionPool.kt`, Nr. 17 in
[slice-571](../open/slice-571-abweichungen-von-persistenz-und-archiv-angleichen.md), der nach diesem Slice startet).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Messbefehl aus §3 findet Produktivcode, der eine Verletzung fängt und
  weiterarbeitet; dessen Korrektur wird ein eigener Slice.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` grün; die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Bestehende Fälle gegen das Double werden rot, weil sie eine Verletzung abfangen — **Ausgang:** bei Closure.

**E2E-Auslöser (geprüft beim Start, 2026-12-19):** Der Diff setzt keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Er
ändert `PostgresUnitOfWork.kt` unter `blf/adapters/driven/blf-persistence-postgresql/src/main/`, Integrationsquellen
desselben Moduls und `blf-testing` (`src/main`, `testFixtures`); keine Datei unter `referenzanwendung/`, keine Datei
des Rahmens nach `SPEC-513` Anm. 6 Nr. 3 (`build-logic/`, Wurzel-Builddateien, `gradle/`, `gradlew`,
`tools/repo/tool-pins.txt`, `tools/repo/gradle.sh`) und kein Skript eines E2E-Targets. Die E2E-Targets laufen an der
Closure dieses Slice nicht; berührte Integrationseinheit ist allein die von `blf-persistence-postgresql`.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register.

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 beim Übergang nach `next/` durchgegangen.
Treffer: `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (verkörpert) — der Slice schließt eine solche Lücke am
Double; `BEO-ALL/wechsel-des-doubles-nimmt-zweigen-den-fall` (offen) — ein Fall, der gegen das Double rot wird (§6),
wird umgestellt, nicht entfernt.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

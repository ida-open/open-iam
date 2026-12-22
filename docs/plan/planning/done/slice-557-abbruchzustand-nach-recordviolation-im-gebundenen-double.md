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
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b) und
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) (Fortsetzung nach `POLICY_UNAVAILABLE`);
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 3.

**Berührte Spec-Stellen:** geändert: `SPEC-441` Nr. 2 a) mit (1) und Nr. 9 (`PERS-CT-28`, Absatz nach der Tabelle) ·
`SPEC-388` Nr. 7 e) · Historie; in der DoD zitiert, gelesen: `SPEC-446` Nr. 3 g) · `SPEC-236` Nr. 8 c) · `SPEC-237`
Nr. 4 · `SPEC-299` Nr. 2 d) (3).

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
      `PERS-CT-28` hat sieben Ausführungen: die dritte im Aufbau von `relation-store`, die fünfte in `counter-store`,
      die sechste und siebte in `recalculation-store`; zwei Stellen halten Tests der Bindung. Nach einem Fehler der
      Datenhaltung, den `withinPolicyBudget` bis zum Sicherungspunkt zurückrollt und als `POLICY_UNAVAILABLE` meldet,
      bleibt die Transaktion fortsetzbar ([LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b),
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)); das halten zwei Fälle der
      Integrationseinheit.
- [x] Der Vertragsfall läuft grün gegen PostgreSQL in der Integrationseinheit von `blf-persistence-postgresql` und gegen
      das gebundene Double in `make test` (Bericht in `make contract-test`); eine Mutation des
      Doubles, die nach der abgefangenen Verletzung festschreibt, ist in einer Wegwerfkopie gefahren und rot.

### Abnahme- und Closure-Pflichten

- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Vertragsfälle in `blf/testing/blf-testing/src/main/kotlin/` (`RecordStoreAbort.kt` und `AbortedTransactions.kt` neu, Einträge in `RecordStoreContract.kt`, `RelationStoreContract.kt`, `CounterStoreContract.kt`, `RecalculationStoreContract.kt`) | update | `PERS-CT-28` nach der Satztabelle: Ausführungen 1, 2 und 4 über die Probetabellen (`record-store`), 3 im Aufbau von `relation-store`, 5 im Aufbau von `counter-store`, 6 und 7 im Aufbau von `recalculation-store` (j1 mit Änderung, j2 mit Aktivierung als Ursache, o1 mit Folge 4); jeder Eintrag nennt die Ausführungen der anderen als `teil`. `RecordStoreSubject` und `satztabellen` bleiben ohne Relation |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ContractSupport.kt`, `RecordStoreContract.kt` | update | neues Mittel `fun interface ContractWriteFaults { fun failNextWrite() }`: das nächste Schreiben eines Speichers in der Transaktion scheitert mit einem Fehler der Datenhaltung, danach arbeitet der Adapter regulär; `RecordStoreSubject` trägt es als Pflicht (`SPEC-299` Nr. 2 d) (3)) |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` (`PersistenzVertragsfaelleTest.kt`, `SchreibFehler.kt` neu neben `CommitFehler.kt`) | update | Integrationsaufbau setzt `ContractWriteFaults` so um, dass PostgreSQL die nächste Schreibanweisung selbst mit einem Fehler beantwortet und die Transaktion abbricht, nicht ein Wrapper ohne Serverfehler: `SET TRANSACTION READ ONLY` vor der nächsten Anweisung, das Schreiben endet mit `25006` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PseudonymVaultContract.kt` | update | `VLT-CT-02`: `insert` und Commit nach jeder Verletzung |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` (`PostgresPseudonymVault`) | keine Änderung | `insert` und `reseal` brechen die Transaktion bei einer Verletzung nicht ab: `blf_vault.insert_entry` und `blf_vault.reseal_entry` in `postgresql-vault.sql` fangen `unique_violation` in einem `EXCEPTION`-Block und liefern `false`; `VLT-CT-02` gegen PostgreSQL belegt es |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` (`PostgresUnitOfWork`, `PostgresCounterStore`, `PostgresRecalculationStore`, `PostgresRecalculationStands`, `PostgresStores` (`RecordStore.find` um `RecordLocks.page`), `PostgresPolicyDataSource`) | update | `JdbcTransaction` merkt sich den Abbruch je Transaktion nach jeder `SQLException` an einem beobachteten Objekt: der Verbindung und jedem Ergebnis, das eine Schnittstelle aus `java.sql` trägt (Anweisungen, Ergebnisse, Metadaten aller Art, Array, LOB, Savepoint, auch über `unwrap` und `getObject`; daraus folgen `RecordViolation` und `StoreViolation` der Speicher); beobachtete Argumente erreichen die Verbindung als ihr Ziel, `unwrap` außerhalb von `java.sql` ist abgewiesen; nach jedem `CONFLICT`, das ein Speicher oder der `RecordStore` selbst meldet (`Transaction.aborting`), und wenn der Lesegang der Policy mit einer `SQLException` oder einem `TransactionFailed` endet (auch ein gescheitertes `recover`); danach wirft jede weitere Operation, die `tx` nimmt (`jdbc`, `withinPolicyBudget`, `PolicyDataSource.view`), und jeder Aufruf an einem beobachteten Objekt außer `close`, `isClosed` und `free`, ohne die Datenbank zu erreichen, und eine normale Rückkehr von `work` rollt zurück und wirft statt festzuschreiben. Anweisungen unter dem Budget der Policy laufen über dessen Verbindung; was `isPolicyReadFailure` als `POLICY_UNAVAILABLE` meldet, bricht nicht ab (`PostgresPolicyBudget` unverändert) |
| `blf/adapters/driven/blf-persistence-postgresql/src/test/` (`PostgresAbortedTransactionTest.kt` neu) | update | Abbruchzustand der `JdbcTransaction` an einer gestellten Verbindung, die für jede Schnittstelle aus `java.sql` ein gestelltes Objekt liefert und an jeder Methode werfen kann: ein Fall je Auslöser (Verbindung, Anweisung, vorbereitete Anweisung, Aufruf, Ergebnis, `ResultSetMetaData`, `ParameterMetaData`, `DatabaseMetaData`, Array, LOB, Objekt über `unwrap`), je Sperre nach dem Abbruch (dieselben Objekte, `prepareCall`, `setSavepoint`, `rollback`, `releaseSavepoint`, `jdbc`, `withinPolicyBudget`, `view`; allein Schließen und Freigeben erreichen die Verbindung), Lesegang der Policy (`40001` und gescheitertes `recover` brechen ab, `57014` schreibt fest), beobachtete Argumente, `unwrap` außerhalb von `java.sql`, `aborting` |
| `blf/adapters/driven/blf-persistence-postgresql/src/test/` (`PostgresRecordQueryTest.kt`) | update | Test der Bindung an `RecordLocks.page`: Lesung, die bei jedem Versuch eine andere Schlüsselfolge liefert, nach einem Schreiben in `work` gefangen; erwartet die Ausnahme ohne Fehlercode beim Abschluss, die Verbindung sieht kein `commit`. Eine gleichbleibende Folge vor dem dritten Versuch schreibt ohne Abbruch fest |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` (`PolicyFristIntegrationTest.kt` neu) | update | zwei Fälle der Fortsetzung auf `policydaten`: `contract_node` schreiben, Lesen von `contract_object` scheitert (`57014` unter `LOCK TABLE` einer zweiten Verbindung bzw. `42P01` nach Umbenennen vor der Entscheidung), `POLICY_UNAVAILABLE`, zweites Objekt schreiben, Commit, beide gelesen |
| `MemoryObjectAndRelationStores.kt`, `MemoryRecordStore.kt`, `RecordConstraints.kt`, `MemoryStores.kt`, `MemoryPersistence.kt` (`testFixtures`) | update | jede `RecordViolation` und jede `StoreViolation` von `ObjectStore` und `RelationStore` bricht die Transaktion an ihrer Stelle ab; eine zweite Relation mit derselben `relationId` im Mandanten ist `UNIQUENESS_VIOLATED` (`SPEC-441` Nr. 4 c)), das Double überschrieb sie; `recordStore()` trägt `writeFaults` |
| `PseudonymViolationTest.kt`, `ContractGateTest.kt`, `ContractViolationTest.kt`, `RecordProbeTest.kt`, `MemoryLockAbortTest.kt` neu (`blf-testing`, Test-Task) | update | `VAULT_RESEAL_ACCEPTS_FOREIGN_LOOKUP` färbt jetzt auch `VLT-CT-02` rot; `PERS-CT-28` in den Listen von `record-store`, `relation-store`, `counter-store` und `recalculation-store`, als Teil-Fall in allen vier und in den Mengen der roten Fälle; Aufbau mit `writeFaults`; Bindung an `MemoryLocks.acquire`: zweite Transaktion hält h1, die Uhr überschreitet die Frist, `CONFLICT` nach dem Schreiben von d1 gefangen, Ausnahme ohne Fehlercode, d1 nicht festgeschrieben |
| `blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryDatabase.kt`, `MemoryCounterAndCommandStore.kt`, `MemoryRecalculationStoreJobs.kt`, `MemoryRecalculationStands.kt`, `Defect.kt` | update | `MemoryUnitOfWork` hält den Abbruchzustand nach `RecordViolation`, nach `StoreViolation` von `ObjectStore` und `RelationStore`, nach dem Fehler der Datenhaltung, den `failNextWrite` auslöst, nach einer nicht gewährten Sperre und nach jedem selbst gemeldeten `CONFLICT` des Zählers, der Aufträge und der Berechnungsstände, nicht nach der `StoreViolation` des Tresors; das Double setzt `ContractWriteFaults` um; Defekt `ABORT_NOT_KEPT` färbt `PERS-CT-28` in allen vier Aufbauten rot |
| Fälle, die gegen das Double eine Verletzung fangen und weiterarbeiten | update | Menge nach dem Messbefehl, vor dem Code in §3 genannt; sie zeigen einen Fehler, der unter PostgreSQL schon besteht; Messbefehl: `git grep -n 'catch (.*\(Record\|Store\)Violation'`; im Hauptcode werfen die drei Fänger (`EngineObjectWriter`, `ObjectComponent`, `ObjectRelationWriter`) weiter. Gemessen beim Start (2026-12-19, `main` f19065cf5): kein Testquelltext trifft; der vierte Treffer, `MemoryObjectVault.kt` (`testFixtures`), fängt die `StoreViolation` des Tresors, die die Transaktion nicht abbricht (`SPEC-237` Nr. 4), und bleibt |
| `spec/specification.md` (`SPEC-441` Nr. 2 a) mit (1) und Nr. 9, `SPEC-388` Nr. 7 e), Historie) | update | Abbruch auch nach selbst gemeldetem `CONFLICT`, Ausführungen 3 und 5 bis 7 von `PERS-CT-28`, Tests der Bindung, Fortsetzung nach `POLICY_UNAVAILABLE` (Satztabelle unten) |
| `harness/README.md` §Sensors, `harness/sensors/integration-test.md` | update | Zeile und Beschreibung von `make integration-test-blf-persistence-postgresql` nennen `PERS-CT-28` und die Fälle der Frist (`AGENTS.md` §4) |
| `stempel/` | update | Stempel aus `make test`, `make gates` und den Integrationseinheiten von Persistenz, Archiv und Keycloak-Connector |

**Satztabelle** (Architect, 2026-12-19, nach dem Spec-Commit zu den Fragen des Baus, nachgezogen nach dem Review
`docs/reviews/2026-12-19-slice-557-review-spec.md`; Stellen in `SPEC-441`, wo nicht anders genannt):

| Stelle | Satz in Kurzform | Erwartung für den Bau | Roter Fall unter fehlendem Abbruch bzw. fehlender Fortsetzung |
|---|---|---|---|
| Nr. 2 a), Auslöser | Abgebrochen nach `RecordViolation`, `StoreViolation` eines Speichers, Fehler der Datenhaltung oder einem `CONFLICT`, das ein Speicher oder der `RecordStore` selbst meldet | Abbruch an jeder Stelle, an der ein Speicher oder der `RecordStore` selbst `TransactionFailed` wirft, dazu bei jeder `SQLException` einer Anweisung; die Stellen je Zeile darunter | je Stelle die Zeile darunter |
| Nr. 2 a), Zähler | `CONFLICT` bei abweichendem `expected` | `PostgresCounterStore.lock`, `MemoryCounterStore.lock` | `PERS-CT-28` Ausführung 5 (`counter-store`), beide Bindungen: `RIGHTS` von A steht auf 1 |
| Nr. 2 a), Auftragskennung | `CONFLICT` bei belegter Kennung eines Auftrags | `PostgresRecalculationStore.insert` (über `checkReplayedJobId`), `MemoryRecalculationStoreJobs.insert` | `PERS-CT-28` Ausführung 6 (`recalculation-store`), beide Bindungen: j3 ist festgeschrieben. Aufbau nach der Spec: j2 gleicht j1 in Objekt, Regelversion und `causeVersion`, hat eine eigene Kennung und eine Aktivierung als Ursache; die Kopie von j2 mit der Kennung von j1 trifft unter PostgreSQL `ON CONFLICT` der Ursache und damit `checkReplayedJobId`, nicht `23505` (Vorbild `jobIdentity` in `RecalculationStoreContract`) |
| Nr. 2 a), Folge der Neuberechnung | `CONFLICT`, wenn eine höhere Folge gespeichert ist | `PostgresRecalculationStands.recordCompletedSequence`, `MemoryRecalculationStands.recordCompletedSequence` | `PERS-CT-28` Ausführung 7 (`recalculation-store`), beide Bindungen: o2 hat die Folge 1 |
| Nr. 9, Absatz nach der Tabelle | `CONFLICT` des Adapters bei `find` mit Sperre, wenn sich die Schlüssel bei jedem Versuch ändern | `PostgresRecordStore.find` (über `RecordLocks.page`) | Test der Bindung in `make test` neben `PostgresRecordLocksTest`: Lesung, die bei jedem Versuch eine andere Schlüsselfolge liefert, nach einem Schreiben in `work` gefangen; erwartet die Ausnahme ohne Fehlercode beim Abschluss |
| Nr. 9, Absatz nach der Tabelle | Sperre, die das Double nach seiner Frist nicht gewährt | `MemoryLocks.acquire` (`MemoryDatabase.kt`) | Test der Bindung in `make test` (Test-Task von `blf-testing`): zweite Transaktion hält den Schlüssel, die Uhr des Doubles überschreitet die Frist, `CONFLICT` nach einem Schreiben gefangen; Ausnahme ohne Fehlercode, nichts festgeschrieben |
| Nr. 2 a), Ausnahme Tresor | Nach der `StoreViolation` des Tresors fortsetzbar | unverändert | `VLT-CT-02` (bestehend) |
| Nr. 2 a), Ausnahme Frist; SPEC-388 Nr. 7 e) | Ein Fehler der Datenhaltung in `withinPolicyBudget`, den der Adapter bis zum Sicherungspunkt zurückrollt und als `POLICY_UNAVAILABLE` meldet (Ablauf und jeder Lesefehler außer den Klassen `08`, `25`, `2D`, `3B`, `40`, `57` und `CONFLICT`), lässt die Transaktion fortsetzbar; jeder andere bricht ab | `PostgresPolicyBudget.read` wie im Bestand vor dem Slice: Was `isPolicyReadFailure` als `POLICY_UNAVAILABLE` meldet, setzt keinen Abbruch; scheitert `recover`, bricht die Transaktion ab. Das Double hat keine blockierende Sicht und keine Frist | Zwei Fälle der Integrationseinheit von `blf-persistence-postgresql`, je Datensatz schreiben, Fehler beim Lesen, `POLICY_UNAVAILABLE`, zweiten Datensatz schreiben, Commit, beide festgeschrieben: (a) Frist läuft ab, während eine zweite Verbindung eine gelesene Tabelle mit `LOCK TABLE` sperrt (`57014`; der Adapter setzt kein `lock_timeout`); (b) eine zweite Verbindung benennt vor der Entscheidung eine Tabelle der Sicht um, die die Transaktion noch nicht gelesen hat, sonst wartet das Umbenennen (`42P01`), danach zurückbenannt. Rot, wenn `57014` bzw. `42P01` abbricht |
| Nr. 2 a), intern aufgefangen | Ein Fehler, den ein Speicher in seiner Operation auffängt, ohne dass sie mit ihm endet, ist kein Auslöser | `blf_vault.insert_entry` und `reseal_entry` (`EXCEPTION`-Block), Rückroll auf den Sicherungspunkt in `RecordLocks.page` vor einem weiteren Versuch | `VLT-CT-02` (Tresor); für `RecordLocks.page` der Test der Bindung oben, wenn er vor dem dritten Versuch eine gleichbleibende Folge liefert und ohne Abbruch festschreibt |
| Nr. 2 a), Folge | Danach wirft jede Operation mit `tx`, die normale Rückkehr von `work` ist eine Ausnahme ohne Fehlercode, nichts ist festgeschrieben | unverändert gegenüber dem Start | `ABORT_NOT_KEPT` (bestehend) |
| Nr. 2 a) (1) | Lesart: `CONFLICT` heißt nach d), dass nichts festgeschrieben ist; die Herkunft ändert daran nichts | keine eigene Stelle im Code | — (Begründung) |
| Nr. 9, `PERS-CT-28` Ausführungen 1, 2, 4 | Probetabellen: `RecordViolation` gefangen; gefangen und `get`; Fehler aus `failNextWrite` gefangen | wie gebaut, `record-store` | bestehend |
| Nr. 9, `PERS-CT-28` Ausführung 3 | Im Aufbau von `relation-store`: Quelle und Ziel in eigener Transaktion, dann r1 und eine zweite Relation mit derselben `relationId`, `StoreViolation` gefangen; danach `find` von r1 | Eintrag `PERS-CT-28` in `RelationStoreContract`; `RecordStoreSubject` und `satztabellen` bleiben; jeder Eintrag nennt als `teil` die Ausführungen der anderen. Voraussetzung: `MemoryRelationStore.insert` meldet die zweite `relationId` als `UNIQUENESS_VIOLATED` (Nr. 4 c)) | r1 ist festgeschrieben |

Die Menge der Stellen, an denen ein Speicher oder der `RecordStore` selbst `TransactionFailed` wirft, ist am
2026-12-19 gegen `src/main` und `testFixtures` unter `blf/` und `iam/` gehalten (`git grep 'TransactionFailed('`): Die
übrigen Würfe liegen außerhalb von `work` (Commit-Fehler des Doubles, Leihe in `PostgresUnitOfWork`) oder in Code von
Modulen. `StandCauseStore.confirm` (Nr. 4 g) (6)) hat keine Umsetzung; die erste bekommt ihre Ausführung in
`PERS-CT-28`. Gesucht nach Stellen der Spezifikation, die nach einem Fehler der Datenhaltung in derselben Transaktion
weiterarbeiten (Fortsetzung, Sicherungspunkt, Frist, Tresor): Treffer allein Tresor und Frist; die Sicherungspunkte
des JDBC-Connectors (`SPEC-148` Nr. 4) gelten einer Transaktion der Zieldatenbank, nicht der `UnitOfWork`.

Wege, auf denen ein Fehler der Datenhaltung in `work` zu einem Ergebnis mit Fehlerkennung wird und `work` danach
normal zurückkehren kann (Nachschau N-1, Stand 2026-12-19): `decide` und `decideBatch` (`TenantModelPolicy`: jede
Entscheidung in `withinPolicyBudget`, `FAILED` mit `POLICY_UNAVAILABLE` nach SPEC-382 Nr. 1 b)) — Ausnahme greift. Die
Wege der Berechtigungsabfragen (`check`, `simulate` mit `draft` `DENY`, Erklärung, Listen, Vorschau nach SPEC-387)
haben im Hauptcode noch keine Umsetzung; ihre Einträge sind Entscheidungen unter `POLICY_MAX_DURATION` (SPEC-385
Nr. 6) und fallen, sobald sie gebaut sind, unter dieselbe Ausnahme. Der Guard (`ModelRightsChangeGuard`, SPEC-388
Nr. 1 a)) liest ohne `withinPolicyBudget`: Ein Fehler der Datenhaltung erreicht ihn als `SQLException` bzw.
`TransactionFailed` und verlässt `work`; `Reject(POLICY_UNAVAILABLE)` entsteht dort nur aus Fehlern ohne Datenhaltung.
Er fällt nicht unter die Ausnahme und braucht sie nicht, weil kein Ergebnis mit Fehlerkennung aus einem Fehler der
Datenhaltung entsteht. Das Double hat keine Frist; seine eingespielten Ausfälle der Policy sind keine Fehler der
Datenhaltung.

Verworfen, mit Grund: `RecordStoreSubject` um `RelationStore` und `ObjectStore` erweitern und `satztabellen` um Objekt-
und Relationstabellen — der Aufbau von `relation-store` führt beide Speicher samt Schema schon. Abbruch allein nach
einem Fehler der Datenhaltung — das Double meldet Fälle selbst, die unter PostgreSQL ein Fehler der Datenhaltung sind
(nicht gewährte Sperre, doppelte Auftragskennung); eine Unterscheidung nach Herkunft ließe die Bindungen dort
auseinanderlaufen. Fortsetzung allein nach Ablauf der Frist — sie widerspricht
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b) und
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g): `check` mit mehreren Einträgen gäbe statt
der Antwort je Eintrag eine Ausnahme. Ein Port-Vertrag für die Seitenwiederholung und die Frist des Doubles — er lässt
sich ohne Eingriff in die Bindung nicht gezielt herbeiführen. Akzeptiertes Negativ: Ein `TransactionFailed`, das ein
Modul in eigenem Code wirft (etwa `IdentityRevisions`), sieht keine Bindung. Grund: Kein Bestandscode fängt
`TransactionFailed` innerhalb von `work` und arbeitet weiter (jeder Fänger steht außerhalb von `execute` oder wirft
weiter).

**Matrix der Abbruchrichtung im Lesegang der Policy** (`PostgresPolicyBudget.isPolicyReadFailure` mit
`JdbcTransaction.withinPolicyBudget`; Fall „die Abbruchrichtung im Lesegang der Policy folgt Zustand und Zeitpunkt“
in `PostgresAbortedTransactionTest`, dazu „der Lesegang der Policy bricht ab …“):

| Zustand | Zeitpunkt | Erwartung | Spec-Stelle |
|---|---|---|---|
| `08006`, `25P02`, `2D000`, `3B001`, `40002`, `57P01` (je eine Klasse der Liste, `40` ohne `CONFLICT`) | beim Lesen | `SQLException` verlässt das Budget, Abbruch, kein `commit` | SPEC-388 Nr. 7 e); SPEC-441 Nr. 2 a) |
| `40001`, `55P03`, `23505` (`CONFLICT`, die letzten beiden außerhalb der Klassen) | beim Lesen | Abbruch, kein `commit` | SPEC-388 Nr. 7 e) („kein `CONFLICT`“) |
| `57014` | beim Lesen | `POLICY_UNAVAILABLE`, Transaktion schreibt fest | SPEC-388 Nr. 7 e); SPEC-441 Nr. 2 a) Ausnahme |
| `42P01` (außerhalb der Klassen) | beim Lesen | `POLICY_UNAVAILABLE`, Transaktion schreibt fest | SPEC-388 Nr. 7 e) |
| `42P01` | vor dem Lesen (Abfrage der Frist) | Abbruch, kein `commit` | SPEC-388 Nr. 7 e) („beim Lesen“) |
| gescheitertes Rückrollen auf den Sicherungspunkt | nach dem Fehler | `TransactionFailed`, Abbruch | SPEC-441 Nr. 2 a) |

**Mutationen je Stelle** (Implementer, 2026-12-19, nach dem Code-Review; je Mutation `make test` bzw. die
Integrationseinheit in einer Wegwerfkopie des committeten Stands, rot heißt: der genannte Fall schlägt fehl). Das
Protokoll je Mutation (Ersetzung, Exit, Ursachen und rote Fälle) steht in
[`docs/reviews/2026-12-19-slice-557-mutationen.md`](../../../reviews/2026-12-19-slice-557-mutationen.md):

| Stelle | Mutation | Roter Fall |
|---|---|---|
| `withinPolicyBudget`, `SQLException` | Zweig entfernt | `PostgresAbortedTransactionTest` „der Lesegang der Policy bricht ab …“ (`40001`) |
| `withinPolicyBudget`, `TransactionFailed` aus `recover` | Zweig entfernt | derselbe Fall, gescheitertes Rückrollen auf den Sicherungspunkt |
| `TRANSACTION_STATES`, je Glied | ohne `"08"`, `"25"`, `"2D"`, `"3B"`, `"40"` bzw. `"57"` (je eine Mutation) | „die Abbruchrichtung im Lesegang der Policy folgt Zustand und Zeitpunkt“ (der Zustand des Glieds) |
| `isPolicyReadFailure`, Zeitpunkt | ohne `reading &&` | derselbe Fall (Fehler vor dem Lesen) |
| `isPolicyReadFailure`, `CONFLICT` | Ausschluss von `CONFLICT` entfernt | derselbe Fall (`55P03`, `23505`) |
| `SQLException` an einem beobachteten Objekt | Merker entfernt | „jede SQLException an einem beobachteten Objekt …“ und „nach dem Abbruch erreicht kein Aufruf …“ |
| Sperre nach dem Abbruch | `requireOpen` im Beobachter entfernt | „nach dem Abbruch erreicht kein Aufruf die Verbindung“ |
| Schließen, `isClosed` und Freigeben nach dem Abbruch | `RELEASING` leer | „nach dem Abbruch erreicht kein Aufruf die Verbindung“ (Ergebnis und erreichte Aufrufe außerhalb des erwarteten Wurfs) |
| Beobachtung der Ergebnisse aus `java.sql` | allein die Verbindung beobachtet | „jede SQLException …“ und „nach dem Abbruch …“ |
| `unwrap` außerhalb von `java.sql` | Prüfung entfernt | „beobachtete Argumente erreichen die Verbindung als sie selbst …“ |
| Argumente als ihr Ziel | Auspacken entfernt | derselbe Fall |
| `PostgresPolicyDataSource.view` | `requireOpen` entfernt | „nach dem Abbruch erreicht kein Aufruf die Verbindung“ |
| `RecordStore.find` um `RecordLocks.page` | `aborting` entfernt | `PostgresRecordQueryTest` „instabile gesperrte Seite …“ |
| `PostgresCounterStore.lock` | `aborting` entfernt | Integration: `PERS-CT-28` Ausführung 5 (`counter-store`) |
| `checkReplayedJobId` | `aborting` entfernt | Integration: `PERS-CT-28` Ausführung 6 |
| `PostgresRecalculationStands` | `aborting` entfernt | Integration: `PERS-CT-28` Ausführung 7 |
| Abbruch vor dem Commit (PostgreSQL) | `requireOpen` vor `commit` entfernt | Integration: `PERS-CT-28` in `record-store`, `relation-store`, `counter-store` |
| Fortsetzung nach `POLICY_UNAVAILABLE` | Abbruch bei jeder `RuntimeException` | Integration: beide Fälle von `PolicyFristIntegrationTest` |
| Double: Abbruch vor dem Commit | `requireOpen` vor `commit` entfernt | `ContractGateTest`, `PERS-CT-28` (memory) |
| Double: Zähler, Auftragskennung, Folge | `aborting` entfernt | `PERS-CT-28` Ausführung 5, 6 bzw. 7 (memory) |
| Double: Relation | `aborting` entfernt | `ContractGateTest`, `PERS-CT-28` Ausführung 3 (memory) |
| Double: Sperre nach der Frist | `abort` entfernt | `MemoryLockAbortTest` |
| Double: Tresor bleibt fortsetzbar | Tresor bricht ab | `VLT-CT-02` (memory) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): kein Slice in `in-progress/` ändert `MemoryDatabase.kt`, `PostgresUnitOfWork.kt`,
`PostgresUnitOfWorkTest.kt` oder den Vorrat der Persistenz (`PostgresConnectionPool.kt`, Nr. 17 in
[slice-571](../in-progress/slice-571-abweichungen-von-persistenz-und-archiv-angleichen.md), der nach diesem
Slice startet).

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

- Bestehende Fälle gegen das Double werden rot, weil sie eine Verletzung abfangen — **Ausgang:** entfallen (§7).

**E2E-Auslöser (geprüft beim Start, 2026-12-19):** Der Diff setzt keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Er
ändert `PostgresUnitOfWork.kt` unter `blf/adapters/driven/blf-persistence-postgresql/src/main/`, Integrationsquellen
desselben Moduls und `blf-testing` (`src/main`, `testFixtures`); keine Datei unter `referenzanwendung/`, keine Datei
des Rahmens nach `SPEC-513` Anm. 6 Nr. 3 (`build-logic/`, Wurzel-Builddateien, `gradle/`, `gradlew`,
`tools/repo/tool-pins.txt`, `tools/repo/gradle.sh`) und kein Skript eines E2E-Targets. Die E2E-Targets laufen an der
Closure dieses Slice nicht. Berührte Integrationseinheiten sind die von `blf-persistence-postgresql` (Code und
Quellen) sowie über den Eingang `blf-testing` die von `blf-archive-postgresql` und `open-iam-connector-keycloak`;
alle drei sind gefahren und ihre Stempel erneuert.

**Hinweise aus dem Code-Review (`docs/reviews/2026-12-19-slice-557-review-code.md`), ohne Änderung in diesem Slice:**

- F-6: Unter dem Budget der Policy laufen Anweisungen über die Verbindung von `PostgresPolicyBudget`, nicht über die
  Beobachtung; den Abbruch setzt allein die Art der Ausnahme, die `withinPolicyBudget` verlässt. Übersetzte ein
  Speicher dort eine `SQLException` in eine Verletzung, bräche die Transaktion nicht ab. Heute liest unter dem Budget
  allein die Policy-Sicht, und ihre Lesepfade übersetzen nicht.
- F-7: Der Fall mit `LOCK TABLE` in `PolicyFristIntegrationTest` kann auf einem langsamen Rechner am abgelaufenen Budget
  vor der ersten Leseanweisung enden statt an `57014`; er bleibt dann grün, prüft aber die Klasse `57` nicht.
- F-8: Die Kosten der Beobachtung (Reflexion je Aufruf) sind nicht gemessen; `make skalierungsmessung` zeigt sie.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register.

**Ergebnis.** Nach einer `RecordViolation`, einer `StoreViolation` eines Speichers, einem Fehler der Datenhaltung oder
einem `CONFLICT`, das ein Speicher selbst meldet, ist die Transaktion in beiden Bindungen abgebrochen (`SPEC-441`
Nr. 2 a)): Jede weitere Operation mit `tx` und die normale Rückkehr von `work` enden mit einer Ausnahme ohne
Fehlercode, nichts ist festgeschrieben. `PERS-CT-28` prüft es in sieben Ausführungen über die Aufbauten von
`record-store`, `relation-store`, `counter-store` und `recalculation-store`, gegen PostgreSQL und das gebundene Double.
`JdbcTransaction` beobachtet jedes Objekt aus `java.sql`; nach dem Abbruch erreichen allein Schließen und Freigeben
die Verbindung. Nach der `StoreViolation` des Tresors (`VLT-CT-02`) und nach einem Lesefehler, den `withinPolicyBudget`
bis zum Sicherungspunkt zurückrollt und als `POLICY_UNAVAILABLE` meldet (`SPEC-388` Nr. 7 e)), bleibt sie
fortsetzbar.

**Belege.** [Spec-Review](../../../reviews/2026-12-19-slice-557-review-spec.md) (`98ccb8cc2`, Nachschau `2b237acbb`
zu `e3f2865eb`), [Code-Review](../../../reviews/2026-12-19-slice-557-review-code.md) (`896bc27a4`, Nachschau
`c6e79327f` zu `2eb474c8e` bis `5505d084a`), [Verifikation](../../../reviews/2026-12-19-slice-557-verifikation.md)
(`658108a0d` auf `8bc516b71`, Verdikt BESTÄTIGT),
[Mutationsprotokolle](../../../reviews/2026-12-19-slice-557-mutationen.md).
Den Spec-Commit `cfe337fc4` nach der Spec-Nachschau (schließt deren N-1 und N-2) prüfte die Verifikation in eigenem
Kontext gegen Lastenheft und Satztabelle (Abschnitt „Spec-Festlegungen gegen Lastenheft und ADRs“).

**DoD.** `make gates` Exit 0 auf `fb710ef6d` (`.harness/state/gates-passed.head`). Die Stempel der
Integrations- und Generator-Einheiten (`integration-blf-persistence-postgresql-jdk21`,
`integration-blf-archive-postgresql-jdk21`, `integration-open-iam-connector-keycloak-jdk21`,
`ddl-blf-persistence-postgresql`, `ddl-blf-archive-postgresql`) tragen auf `fb710ef6d` den Hash, den
`stempel.sh integration-hash` berechnet, mit `PASS`; keine Einheit ohne gültigen Stempel
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)), `make integration-test` lief an der Closure
nicht. Die Mutation des Doubles, die nach der abgefangenen Verletzung festschreibt, ist rot (Verifikation V10, §3
„Double: Abbruch vor dem Commit“). Die Kästchen der Paarungen bleiben der Closure von
[wave-004-kern](../wave-004-kern.md).

**V-1 der Verifikation: im Slice geschlossen, nach der Verifikation gebaut.** `d050a7aaf` gibt
`PostgresAbortedTransactionTest` je Zustand der Liste einen Fall (Klassen `08`, `25`, `2D`, `3B`, `40` außer `CONFLICT`,
`57` außer `57014`; `CONFLICT` außerhalb der Liste mit `55P03` und `23505`; Fehler vor dem Lesen; Zustand außerhalb
beim Lesen mit `POLICY_UNAVAILABLE` und Commit) und zieht KDoc (V-3) und Sensor-Zeile samt Beschreibung (V-4) nach;
`2eda11872` trägt die Matrix der Abbruchrichtung und die Mutationen in §3 und den Träger in der DoD (V-2) nach;
`fb710ef6d` erneuert die Stempel der drei Integrationseinheiten. Jede Mutation der Matrix ist rot (Protokolle V08,
V25, V2c, V2d, V2f, V2g, V3B, V57). Eine Nachschau dazu gibt es nicht; die Closure hat die Fälle gegen die Matrix und
`SPEC-388` Nr. 7 e) gelesen. Die Closure-Gates decken diesen Stand: `make gates` und die Integrationsstempel liegen auf
`fb710ef6d`, danach ändern sich allein Plan, Register und slice-514.

**E2E an der Closure:** keiner gefahren. Der Diff setzt keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 — keine Datei
unter `referenzanwendung/`, im Rahmen nach `SPEC-513` Anm. 6 oder an einem Skript eines E2E-Targets (§6, Verifikation).
**Validator:** n/a — der Slice liefert einen Vertragsfall und den Abbruchzustand der Bindungen, keinen Wert für
Endnutzer.

**Befunde und ihr Ausgang.**

- Spec-Review F-1 (Ausnahmen der Abbruchregel unvollständig) und Spec-Nachschau N-1 (Abbruch nach anderen
  Lesefehlern widerspricht [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b)): behoben in
  `e3f2865eb` und `cfe337fc4`, `SPEC-441` Nr. 2 a) und `SPEC-388` Nr. 7 e); Fälle in `PolicyFristIntegrationTest`.
- Spec-Review F-2 (Stelle ohne Fall), F-3 (Bezeichner), Spec-Nachschau N-2 (Weg der sechsten Ausführung): behoben,
  Ausführungen 5 bis 7, Satztabelle mit Bezeichnern, Aufbau nach `jobIdentity` in `cfe337fc4`.
- Spec-Review F-4 (zweite `relationId` im Double): behoben, `UNIQUENESS_VIOLATED` nach `SPEC-441` Nr. 4 c).
- Spec-Review F-5 (jeder `23505` ist `CONFLICT`): außerhalb von §1; Träger
  [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  Nr. 17, dessen Festlegung die Einstufung von `23505` nach `SPEC-441` Nr. 2 h) (5) samt Fall schon nennt.
- Spec-Review F-6 (Abbruch allein nach `SQLException`): behoben, `Transaction.aborting` für selbst gemeldetes
  `CONFLICT`.
- Code-Review F-1, F-2 und Code-Nachschau N-1: behoben in `2eb474c8e`, `18be076d9` und `47e9d6940`; je Stelle eine
  rote Mutation (R1 bis R9, N1).
- Code-Review F-3 (Schreiben vor der Lesung), F-4 (`view` nach dem Abbruch), F-5 (Zeilenlänge): behoben in
  `2eb474c8e`.
- Code-Review F-6, F-7, F-8: Ausgänge unter „Risiken aus §6“.
- Code-Review F-9 (`CallableStatement` in `SchreibFehler`, Integrationseinheiten in §6): behoben in `2eb474c8e`, §6
  nennt alle drei Einheiten.
- Verifikation V-1 bis V-4: im Slice geschlossen, siehe oben.

**Risiken aus §6.**

1. Bestehende Fälle gegen das Double werden rot: *entfallen*. Der Messbefehl aus §3 trifft keinen Testquelltext; die
   drei Fänger im Hauptcode werfen weiter, `MemoryObjectVault` fängt die `StoreViolation` des Tresors, die nicht
   abbricht; `make gates` grün auf `fb710ef6d`.
2. `unwrap` auf einen Typ außerhalb von `java.sql` ist abgewiesen (Code-Nachschau, gefragter Punkt): *entfallen* für
   den Bestand — `git grep` findet `unwrap` allein in `PostgresUnitOfWork` und dessen Test, kein Speicher castet auf
   eine Treiberklasse. Für künftigen Code nennt das KDoc von `observe` die Grenze.
3. F-6, Budget der Policy unbeobachtet: *weiter offen*; Träger
   [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md), der die
   ersten neuen Lesepfade unter `withinPolicyBudget` baut. Sein dritter Liefer-Punkt führt den Satz: Kein dort neu
   genommener Lesepfad übersetzt eine `SQLException` in eine Verletzung oder ein Ergebnis, und ein neuer Lesepfad von
   `PostgresPolicyDataSource` bekommt einen Fall in `PostgresAbortedTransactionTest` mit Abbruch nach `40001`.
4. F-7, `57014`-Fall auf langsamem Rechner: *weiter offen*, Register
   [`BEO-ALL/fristfall-erreicht-ausgang-ueber-anderen-weg`](../observations/BEO-ALL/fristfall-erreicht-ausgang-ueber-anderen-weg/state.md).
   Beide Richtungen der Klasse `57` hält ohne Datenbank `PostgresAbortedTransactionTest`.
5. F-8, Kosten der Beobachtung: *weiter offen*, Register
   [`BEO-ALL/aufschlag-einer-beobachtung-ungemessen`](../observations/BEO-ALL/aufschlag-einer-beobachtung-ungemessen/state.md).
   Kein offener Slice misst den Aufschlag; slice-359 schließt Laufzeit in §1 aus, slice-571 Fälle über seine Nummern.

**Lerneintrag.**

- *Geschärfte Regel (Vorschlag, Träger: Lese-Schritt der Closure von [wave-004-kern](../wave-004-kern.md) für
  `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder`):* Die Regel des Architects zur geschlossenen Menge (§3 hält sie
  gegen den Bestand, · seit wave-012-teststufen) verlangt die Stellen, die die Menge trifft, nicht den Fall je Glied.
  Hier setzte der Spec-Commit `cfe337fc4` im laufenden Slice eine geschlossene Liste (sechs SQL-Klassen), einen
  Ausschluss (`CONFLICT`) und eine Zeitbedingung („beim Lesen“); die Matrix ihrer Stände kam erst nach V-1, und
  „Tragende Stelle ohne Fall“ trat fünfmal auf. Schärfung: Setzt eine Änderung der Spezifikation, auch im laufenden
  Slice, eine geschlossene Liste, einen Ausschluss oder eine Zeitbedingung, zieht derselbe Commit oder der nächste
  Commit des Plans die Matrix ihrer Stände in §3 nach — je Glied, je Ausschluss und je Zeitpunkt ein Fall mit der
  Mutation, die ihn rot färbt —, bevor gebaut wird.

**Beobachtungs-Register.** `evidence/slice-557.md` angelegt in (Zählstand danach):

- `BEO-ALL/tragende-stelle-ohne-fall` (Spec-Review F-2, N-2; Code-Review F-1, N-1; Verifikation V-1), 162, verkörpert;
- `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (Klasse über alle Runden), 26, verkörpert;
- `BEO-ALL/korrektur-erzeugt-neue-luecke` (Spec-Nachschau N-1, Code-Nachschau N-1), 60, verkörpert;
- `BEO-ALL/abschliessende-liste-unvollstaendig` (Spec-Review F-1, F-3, N-1), 18, verkörpert;
- `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (Code-Review F-2), 27, verkörpert;
- `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (Code-Review F-4, Spec-Review F-4), 11, verkörpert;
- `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest` (Code-Review F-3), 8, verkörpert;
- `BEO-ALL/kotlin-zeile-ueber-120-zeichen` (Code-Review F-5), 13, verkörpert;
- `BEO-ALL/dod-messung-auf-anderem-weg-erhoben` (Verifikation V-2), 2, offen;
- `BEO-ALL/kommentar-beschreibt-nicht-den-code` (Verifikation V-3), 51, verkörpert;
- `BEO-ALL/target-zeile-hinter-dem-inhalt` (Verifikation V-4), 16, verkörpert;
- `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (Closure: Kopf ohne `SPEC-441` Nr. 2 a), `SPEC-388` Nr. 7 e) und die
  zitierten `LH-*`), 44, verkörpert;
- `BEO-ALL/plan-tabelle-neben-dem-code` (Closure: §3 ohne Spezifikation, Sensor-Index und Stempel), 39, verkörpert;
- neu `BEO-ALL/fristfall-erreicht-ausgang-ueber-anderen-weg` (Code-Review F-7), 1, offen;
- neu `BEO-ALL/aufschlag-einer-beobachtung-ungemessen` (Code-Review F-8), 1, offen.

Kein Eintrag erreicht mit diesem Slice 3×, der nicht verkörpert ist. Spec-Review F-5 ist kein neues Auftreten einer
Klasse dieses Slice: Gegenstand und Festlegung führt slice-448.

**Folge-Slices.** Keiner neu. Träger bestehen: slice-448 (Spec-Review F-5), slice-514 (F-6).

**Was ging anders als geplant:** Die Spezifikation bekam im Slice zwei Schärfungen (Abbruch nach selbst gemeldetem
`CONFLICT`; Fortsetzung nach jedem wiederhergestellten Lesefehler der Frist), die zweite aus einem HIGH der
Spec-Nachschau gegen das Lastenheft. `PERS-CT-28` wuchs von vier auf sieben Ausführungen. Nach der Verifikation kamen
die Fälle der Abbruchrichtung dazu, ohne Nachschau; die Closure las sie gegen Matrix und Stelle. Die Closure
ging nicht an den Implementer zurück.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 beim Übergang nach `next/` durchgegangen.
Treffer: `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (verkörpert) — der Slice schließt eine solche Lücke am
Double; `BEO-ALL/wechsel-des-doubles-nimmt-zweigen-den-fall` (offen) — ein Fall, der gegen das Double rot wird (§6),
wird umgestellt, nicht entfernt.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

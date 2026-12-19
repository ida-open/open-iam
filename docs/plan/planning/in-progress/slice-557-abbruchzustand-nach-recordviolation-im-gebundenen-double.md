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
| Vertragsfälle des `RecordStore` in `blf/testing/blf-testing/src/main/kotlin/` | update | `PERS-CT-28` über die Probetabellen, vier Ausführungen |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ContractSupport.kt`, `RecordStoreContract.kt` | update | neues Mittel `fun interface ContractWriteFaults { fun failNextWrite() }`: das nächste Schreiben eines Speichers in der Transaktion scheitert mit einem Fehler der Datenhaltung, danach arbeitet der Adapter regulär; `RecordStoreSubject` trägt es als Pflicht (`SPEC-299` Nr. 2 d) (3)) |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` (`PersistenzVertragsfaelleTest.kt`, neben `CommitFehler.kt`) | update | Integrationsaufbau setzt `ContractWriteFaults` so um, dass PostgreSQL die nächste Schreibanweisung selbst mit einem Fehler beantwortet und die Transaktion abbricht, nicht ein Wrapper ohne Serverfehler |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PseudonymVaultContract.kt` | update | `VLT-CT-02`: `insert` und Commit nach jeder Verletzung |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` (`PostgresPseudonymVault`) | update | `insert` und `reseal` brechen die Transaktion bei einer Verletzung nicht ab (`VLT-CT-02`); hält der Code das schon, bleibt er und §7 nennt den Fall, der es belegt |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` (`PostgresUnitOfWork`) | update | merkt sich den Abbruch je Transaktion nach `RecordViolation`, `StoreViolation` eines Speichers und jedem Fehler der Datenhaltung (`SQLException` einer Anweisung, auch einer, die `work` fängt), wirft bei jeder weiteren Operation, die `tx` nimmt, und bei normaler Rückkehr von `work` statt festzuschreiben |
| `blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryDatabase.kt` | update | `MemoryUnitOfWork` hält den Abbruchzustand nach `RecordViolation`, nach `StoreViolation` von `ObjectStore` und `RelationStore` und nach dem Fehler der Datenhaltung, den `failNextWrite` auslöst, nicht nach der `StoreViolation` des Tresors; das Double setzt `ContractWriteFaults` um |
| Fälle, die gegen das Double eine Verletzung fangen und weiterarbeiten | update | Menge nach dem Messbefehl, vor dem Code in §3 genannt; sie zeigen einen Fehler, der unter PostgreSQL schon besteht; Messbefehl: `git grep -n 'catch (.*\(Record\|Store\)Violation'`; im Hauptcode werfen die drei Fänger (`EngineObjectWriter`, `ObjectComponent`, `ObjectRelationWriter`) weiter. Gemessen beim Start (2026-12-19, `main` f19065cf5): kein Testquelltext trifft; der vierte Treffer, `MemoryObjectVault.kt` (`testFixtures`), fängt die `StoreViolation` des Tresors, die die Transaktion nicht abbricht (`SPEC-237` Nr. 4), und bleibt |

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

# Review-Report: slice-135 (Verifikation) — 2026-12-03

**Review-Art:** Verifikation (Modul 11) — Code, Spec und Tests gegen DoD, Plan, die Spec-Entscheide `SPEC-441`,
`SPEC-446`, `SPEC-443`, `SPEC-222`, `SPEC-352` und die Entscheidungen des Plans; Frage: Bauen wir es richtig? Kein
Code-Review, keine Validierung.

**Gegenstand:** slice-135 als Teilstück auf `origin/main` (Stand `f647427d`, nach `git pull`; Plan auf das Gebaute
gekürzt, `278ed0b6`). Bau `8c68bb5f` und seine Vorgänger-Commits mit Präfix `slice-135`, Review-Report
`2026-12-03-slice-135-review` (`656552d5`, 0 HIGH, 8 MEDIUM, 5 INFO), Spec-Entscheide `d530c299`, Nacharbeit `cc849e2b`
(slice-135b), Stempel `4a648571`, Pläne der Folge-Slices `slice-149` bis `slice-151` (`06349ef0`, `d0e280f5`); die
Blöcke `slice-153` bis `slice-159` sind reserviert.

**Skill:** `.claude/agents/verifier` (Modul 11) · **Maschine:** w1 — andere Maschine als der Bauer (Bau und Review:
Subagenten von w3); die Verifikation ist ein Verifier-Subagent in frischem Kontext · eigener Wegwerf-Worktree
`../open-iam-ver135` auf `f647427d` (detached), Mutationen dort, nie in `/Development/open-iam`.
**Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:** 2026-12-03

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-135`, `SPEC-441`,
> [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)), `make <target>` und
> Baseline-Stellen als Tag + Pfad in Inline-Code (`v7.0.0` · `regelwerk/modul-11-verification.md`). Das Feld `Pfad`
> nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan slice-135 (§1 bis §3, §6, §7) und die Träger `slice-149` bis `slice-151`, `slice-134`, `slice-136`,
  `wave-002-ports`, Roadmap
- Review-Report `2026-12-03-slice-135-review` mit F-1 bis F-13
- `SPEC-441` Nr. 2 g), Nr. 3 a), d), f), Nr. 7 a) bis e), Nr. 8 a), b), Nr. 9 mit `PERS-CT-15` bis `-18`;
  `SPEC-446` Nr. 3 h); `SPEC-443` Nr. 7, 8; `SPEC-222` Nr. 2; `SPEC-352` Nr. 1; `SPEC-401` Nr. 3 e); `SPEC-279`
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)
- `AGENTS.md` (§3.2, §3.7, §3.8, §4, §6)

**Läufe dieses Verifiers** (Wegwerf-Worktree, `HEAD` = `f647427d`, Arbeitsbaum danach sauber):

- `make test`: Exit 0; 40 von 42 Einheiten übernommen, zwei Stichproben gefahren (`test-blf-process-jdk25`,
  `test-open-iam-api-jdk21`), `PASS`. Wiederholt unter `make stempel-check`, gleiches Ergebnis.
- `make contract-test`: Exit 0, 111 Fälle `PASS`, 0 `FAIL`; in ihm lief `ContractViolationTest` (die eingespielten
  Verletzungen) grün. Die vier Ports des Teilstücks tragen 23 Fälle (`counter-store` 6, `audit-chain-store` 7,
  `command-store` 6, `tenant-registry` 4), dazu `audit-log` (`PERS-CT-07`, `ISO-06`) und `unit-of-work` (`ISO-07`); der
  Katalog führt 56 Verletzungen an diesen vier Ports.
- `make solid-check`: Exit 0, 0 Befunde. `make architecture-check`: Exit 0, 0 Befunde. `make architecture-fixtures`:
  Exit 0. `make docs-check-host`: Exit 0, 0 Befunde. `make stempel-check`: Exit 0.
- `make gates`: Exit 0 im Wegwerf-Worktree (eigene Kopie von `.harness/state`; der gemeinsame Nachweis im Hauptbaum
  blieb unberührt); `gates-passed.head` dort nennt `f647427d`.
- Belegstand: `4a648571` ist Vorfahr von `origin/main`; Nicht-Markdown seit `4a648571` bis `f647427d`: kein Treffer
  (`git diff --name-only`), auch kein Stempel. Zeilen ≤ 120 in `src/main` aller Commits mit Präfix `slice-135`
  (awk über die hinzugefügten Zeilen): 0 Treffer; kein `@Suppress`, `@SuppressWarnings`, `noqa` im Diff.
- Mutationen: 18 (unten), 18 rot, 0 überlebt.
- Nicht gefahren: die drei Durchstich-Targets (Docker bei anderen; V-5). Der Stand wurde nur gelesen: das
  `PersistenzSignaturenTest` der Durchstich-Quelle (`update` mit `locks`, `ScopeViolation` ohne Kennung) und die
  `ALTER`-Zeile in `durchstich.sql`.

---

## Bestätigte DoD-Zeilen (Behauptung gegen Beleg)

| DoD-Zeile | Urteil | Beleg des Verifiers |
|---|---|---|
| 1 `CounterStore`, `AuditChainStore`, `CommandStore` mit Typen, `TenantRegistry.update`, `ScopeViolation`, `StoreViolation`, `CommandRejected` mit `reasonCode` und `event?`, Aufrufer nachgezogen, `make durchstich` grün | Signaturen bestätigt; Durchstich Behauptung | Signaturen Zeile für Zeile gegen `SPEC-441` Nr. 3, 7, 8, `SPEC-222` Nr. 2 und `SPEC-401` Nr. 3 e) gelesen (unten); alle Module übersetzen und testen (`make test`). Der Beleg `make durchstich` steht im Repo allein als Satz in §6 ohne Commit (V-5) |
| 2 Fälle `PERS-CT-01`, `-02`, `-07`, `-08`, `-11`, `-15` bis `-18`, `ISO-01`, `-03`, `-06` (Kettenkopf), `-07` grün gegen Testdouble und rot gegen Verletzung; Schema trägt `locks` | bestätigt | Tabelle „Gebaut“ des Plans gegen `contract-test.json` gelesen: jede Zeile steht, je Fall eine Verletzung, die ihn färbt (Katalog, „Menge gleich, nicht Teilmenge“); 18 Mutationen rot; `ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS locks text` in `durchstich.sql`, Adapter schreibt und liest sie |
| 3 `make gates` grün | bestätigt | Exit 0 in diesem Lauf auf `f647427d` |
| 4 Review, Report unter `docs/reviews/` | bestätigt | `2026-12-03-slice-135-review.md`; Ausgang je Finding siehe unten |
| 5 Doku-Update, falls Vertrag berührt | bestätigt | Zeile von `make contract-test` in `harness/README.md` nachgezogen, ohne Bestandszahl (`AGENTS.md` §4); Spezifikation vom Architect geschlossen, `spec/` im Diff des Slice unberührt |
| 8 jedes Risiko aus §6 trägt einen Ausgang | bestätigt | acht Punkte, je „eingetreten“, „entfallen“ oder „weiter offen“; Träger je Punkt siehe V-1, V-2 |
| 6 Closure-Notiz, 7 Beobachtungs-Register, 9 drei Paarungen | **Haken ohne Beleg** | §7 steht auf „offen bis zur Closure“ in allen sechs Feldern; unter dem Register steht für slice-135 nichts (V-4) |

Keine DoD-Zeile sagt zu, was „Benannt statt gebaut“ oder „Ausdrücklich NICHT“ ausschließt: Signaturen der übrigen
Speicher, `RecordQuery` mit `from`, `after`, `descending`, `uuid`, die Folge je Wirkung beim Abweisen eines Befehls und
der Adapter für die drei Ports stehen in keiner Zeile der DoD. Der Haken auf Zeile 1 und 2 trägt nur die Ports des
Teilstücks (F-1 behoben).

## Soll-Aussagen der Spezifikation gegen das Gebaute

| Aussage (`d530c299`) | Urteil | Beleg |
|---|---|---|
| `ADVANCE`: `expected` gegen den Stand vor, `lock` liefert den Stand nach der Erhöhung; abweichendes `expected` ändert nichts; nie erhöht liefert 1 | bestätigt | KDoc von `CounterStore.lock`; `PERS-CT-15` (1/1, 2/2, `CONFLICT`, Stand 2, andere Zähler 0); M1 (liefert alt) und M2 (`expected` gegen Stand nach) rot |
| `after` ist die `auditId` des letzten gelesenen Ereignisses, Archiv vor Online | bestätigt | `records(tx, scope, after: UUID?, limit)`; `PERS-CT-16` (`[e1..e3]`, `[e3,e4]`, `[e5]`, `[]`); M14 (`after` einschließlich) rot |
| `checkpoints` aufsteigend nach `sequence` als Zahl | bestätigt | `PERS-CT-16` mit 10, 2, 3; M5 (Text-Ordnung) rot |
| `purge`: strikt vor `createdUntil`, `limit` auf der Grenze, nur Principals | bestätigt | `PERS-CT-17` (r0/r1/r2 mit Mikrosekunden, 1/1/0); M3 (Gleichheit entfernt) rot |
| `dropDigests`: `digest` und `macKeyId` null, sonst nichts, Wiederholung wirkt nicht | bestätigt | `PERS-CT-17` (o1, o1, o2, B); Orakel von `ISO-03` nutzt nicht mehr den gelesenen `macKeyId` (F-12); M4 (`macKeyId` bleibt) rot |
| `archive`/`remove` mit unbekannter `throughAuditId` (auch nach früherem `remove`, auch Ereignis von B) = Programmfehler | bestätigt | `expectProgramError` schließt `ScopeViolation`, `StoreViolation`, `BlfException`, `TransactionFailed` aus; Aufrufe in `PERS-CT-16`; M6 im Verbund rot (V-10) |
| `remove` ändert den Kopf nie; nächstes `append` übergibt ihn an `seal` | bestätigt | `PERS-CT-16` am Ende (`lockHead` gleich Kopf von e5, `seal` erhält ihn); M7 (Kopf zurückgesetzt) rot |
| `ScopeViolation` ohne Kennung, Programmfehler ohne Fehlercode | bestätigt | Klasse ohne Parameter, feste Meldung; `expectScopeViolation` prüft Typ und fremde Kennung in der Meldung; `MemoryDoublesTest` hält es je Operation |
| Prüfpunkt der Installation ohne `tenantId`; `saveCheckpoint` mit unpassendem `tenantId` ist `ScopeViolation` ohne Wirkung | bestätigt | `AuditCheckpoint.tenantId` nullbar; `PERS-CT-16`; M12 rot |
| `PERS-CT-18` je Speicher: `ScopeViolation` in `TENANT(A)`, nichts gelesen oder geändert, in `INSTALLATION` gelingt jeder Aufruf, die Aufrufe mit A gelingen | für die vier Ports bestätigt | M8, M9, M10, M11/M17, M15, M16 je rot; die übrigen Speicher: V-1 |
| `CommandRejected` mit `reasonCode` und `event?`; Prozesskern erfasst es in eigener Transaktion | bestätigt | drei Fälle in `ProcessKernelTest` (mit Ereignis, ohne, andere Ausnahme); K1 (`event` immer `null`) rot |
| `TenantRegistry.update` (`version`, `locks`), `find`/`insert`/`update` je Satz, `list` nur in der Installation | bestätigt | `PERS-CT-11` (`.partial` für die Felder, die `Tenant` nicht trägt, Träger `slice-151`); M13 (`update` verliert `locks`) rot |
| Typen in `blf-api`, keine in `blf-model` | bestätigt | `CounterKey`, `CommandKey`, `CommandRecord`, `CommandCaller`, `AuditCheckpoint`, `AuditGap`, `TenantLock` in `blf-api`; `make architecture-check` 0 Befunde |

Strukturabweichung ohne Folge: `CommandRecord` trägt die Felder `tenantId`, `caller`, `operation`, `commandId` als
`key: CommandKey`, die Spezifikation führt sie flach; die Signaturen der Operationen bleiben die der Spezifikation.

## Review F-1 bis F-13: behoben oder mit Ausgang

| Finding | Urteil | Beleg |
|---|---|---|
| F-1 (DoD sagt Ungebautes zu) | behoben | DoD nennt allein die vier Ports; §3 „Benannt statt gebaut“ trägt den Rest mit `slice-149` bis `slice-151` in `open/`; Träger im Einzelnen V-1 |
| F-2 (Adapter wirft `IllegalArgumentException`) | behoben für `find`, `insert`, `update` | `connectionFor` wirft `ScopeViolation`; `list` und zwei `require` bleiben (V-7) |
| F-3 (Adapter verliert `locks`) | behoben | `INSERT`, `UPDATE`, `SELECT` führen die Spalte; Kodierung `from\|until;…` in KDoc; Durchstich-Test gelesen, nicht gefahren |
| F-4 (Mandant doppelt) | behoben, Regel ohne Spec | Prüfung im Double und im Fall; die Regel selbst V-3 |
| F-5 (Kette ohne Wächter) | behoben | `checkChainScope` an jeder Operation; M10, M11, M17 rot |
| F-6 (Beobachter deckt weniger) | teilweise | `update` der Mandantensätze, `RecordStore.update`, `findByCause` ergänzt; der Name sagt weiter „Jede Operation“ (V-8) |
| F-7 (KDoc schließt Lücke) | behoben | Lesart in `SPEC-441` Nr. 3 a) (1), `PERS-CT-15`, M1 und M2 rot |
| F-8 (`CommandRejected` ohne Fall) | behoben | drei Fälle, K1 rot |
| F-9 (fremde Fall-Kennung) | behoben | `PERS-CT-16` und `-17` tragen `records`, `archive`, `remove`, `purge`, `dropDigests` |
| F-10 (Test-Implementierer ohne Versionsvergleich) | behoben | `InMemoryTenants.update` vergleicht und schreibt `state` und `version`; `locks` speichert er nicht (V-9) |
| F-11 (Lücke unbenannt) | offen, ohne Ausgang | `headAuditId`, `headHash` nicht nullbar; `records` mit unbekanntem `after` liefert im Double die ganze Kette; weder §3 noch Spec nennen es (V-9) |
| F-12 (Orakel tautologisch) | behoben | `SPEC-441` Nr. 8 b); Orakel prüft `macKeyId` null; M4 rot |
| F-13 (Zeilen > 120 im Testcode) | nicht behoben | zehn Zeilen in `MemoryDoublesTest`, `MemoryCounterAndCommandStore`, `MemoryRegistryAndAudit` unverändert; kein Gate für `src/test` (V-9) |

## Mutationen (Wegwerf-Worktree, je danach `git checkout`)

Stand `f647427d`. Die Mutation steht im Testdouble (`src/test/.../memory`) bzw. im Prozesskern; der Lauf ist
`make contract-test` (die Fälle gegen das mutierte Double) bzw. `:blf-process:test`. Je Port zusammengefasste Läufe,
die gefärbten Fälle je Mutation gegeneinander abgegrenzt; M12 und M17 liefen zusätzlich allein.

| Nr. | Mutation | Ergebnis |
|---|---|---|
| M1 | `ADVANCE` liefert den Stand vor der Erhöhung | rot: `counter-store` `PERS-CT-15` |
| M2 | `expected` gegen den Stand nach der Erhöhung | rot: `counter-store` `PERS-CT-02`, `-15` |
| M3 | `purge` entfernt auch bei Gleichheit (`!isAfter`) | rot: `command-store` `PERS-CT-17` |
| M4 | `dropDigests` lässt `macKeyId` stehen | rot: `command-store` `PERS-CT-17`, `ISO-03` |
| M5 | `checkpoints` nach `sequence` als Text | rot: `audit-chain-store` `PERS-CT-16` |
| M6 | `archive`/`remove` mit unbekannter `throughAuditId` ohne Fehler | rot: `PERS-CT-16` (im Verbund mit M12, V-10) |
| M7 | `remove` setzt den Kettenkopf zurück | rot: `PERS-CT-16` |
| M8 | `CounterStore.eraseTenant` ohne Geltungsraum-Prüfung | rot: `PERS-CT-18` |
| M9 | `CommandStore.purge` ohne Prüfung | rot: `PERS-CT-18` |
| M10 | `AuditChainStore.records` ohne Prüfung | rot: `PERS-CT-18`, `ISO-01` |
| M11 | `AuditChainStore.checkpoints` ohne Prüfung | rot: `PERS-CT-18` (im Verbund mit M17, V-10) |
| M12 | `saveCheckpoint` in `INSTALLATION` ohne Abgleich von `tenantId` | rot: `PERS-CT-16` |
| M13 | `TenantRegistry.update` verwirft `locks` | rot: `PERS-CT-01`, `-11`, `ISO-07` (`tenant-registry`, `unit-of-work`) |
| M14 | `AuditChainStore.records` mit `after` einschließlich | rot: `PERS-CT-16` |
| M15 | `CounterStore.lock` ohne Prüfung | rot: `PERS-CT-18` |
| M16 | `CommandStore.dropDigests` ohne Prüfung | rot: `PERS-CT-18` |
| M17 | `AuditChainStore.removeCheckpoints` ohne Prüfung | rot: `PERS-CT-18` |
| K1 | `ProcessKernel`: `fail(claimed, null)` statt Ereignis der `CommandRejected` | rot: 1 von 13 Tests (Fall mit Ereignis) |

## Findings

Je Finding eine Zeile, ohne Lösungsvorschlag.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Der Geltungsraum-Vertragsfall `PERS-CT-18` steht für `ObjectStore`, `RelationStore`, `OutboxStore`, `RecalculationStore` und `RecordStore` nur als „weiter offen, Träger `slice-149` bis `slice-151`“ in §6; DoD, §1 und §3 jener drei Slices nennen den Fall nicht (`git grep PERS-CT-18` in `docs/plan/planning` trifft allein `slice-135`), sie nennen allein „Beobachter des Geltungsraums“ für die neuen Operationen. `SPEC-441` Nr. 9 verlangt ihn für jeden Speicher. | `slice-135` §6 · „Der Vertragsfall zum Geltungsraum (`PERS-CT-18`) steht nur für die vier Ports des Teilstücks“; Skill „Träger nennt den Gegenstand nicht“ | `slice-149`, `slice-150`, `slice-151` · §2 | ja — `git grep` | Träger ohne Gegenstand-Zeile |
| V-2 | MEDIUM | Der Adapter für die drei Ports und die Textform von `Tenant.locks` (`from\|until;…`) tragen als Träger `wave-003-persistenz`, Trigger „Start des Slice des Adapters“; die Roadmap-Zeile der Welle nennt weder `CounterStore`, `AuditChainStore`, `CommandStore` noch die Kodierung (die Zeile von `wave-004-kern` trägt für die Folge je Wirkung einen Halbsatz, diese nicht), und `slice-053` nennt `CommandLedger`, nicht die Umsetzung von `CommandStore`. Die Entscheidung über die Spaltenform liegt beim Adapter-Slice ohne Eintrag. | `slice-135` §6 · „Der PostgreSQL-Adapter trägt die drei neuen Ports nicht“; Skill „Träger ohne Eintrag“ | Roadmap · Zeile `wave-003-persistenz` | ja — `git grep CounterStore` in `docs/plan/planning` | Träger ohne Träger (Welle statt Eintrag) |
| V-3 | MEDIUM | Die Regel „der Mandant im Schlüssel oder in der Aufzeichnung ist `tenantId`, sonst `ScopeViolation`“ steht nicht in `SPEC-441`, `SPEC-443` oder den Lücken von §3; sie steht im KDoc von `CommandStore`, im Double (auch in `INSTALLATION`) und in zwei Aufrufen von `PERS-CT-18`, während der Pflichtfall der Spezifikation nur `tenantId` B nennt und „in `INSTALLATION` gelingt jeder Aufruf“ sagt. Ein spezifikationskonformer Adapter, der den Mandanten des Schlüssels ignoriert, wäre rot. | `SPEC-441` Nr. 2 g), Nr. 8, Nr. 9 `PERS-CT-18`; Review F-4 | `CommandStoreContract.kt` · „lock mit dem Mandanten B im Schlüssel“ | ja — Fall ohne die beiden Zeilen, Adapter nach Wortlaut | Fall schließt Lücke der Spezifikation |
| V-4 | LOW | Die DoD trägt Haken auf Zeile 6 (Closure-Notiz mit Lerneintrag), 7 (Beobachtungs-Register) und 9 (drei Paarungen), während §7 in allen sechs Feldern „offen bis zur Closure“ sagt und `docs/plan/planning/observations/` für slice-135 nichts führt (`git grep slice-135` dort: allein eine Datei von slice-134). Ein Haken ist keine Aussage über einen späteren Stand. | `slice-135` §2 und §7 · „offen bis zur Closure“ | `slice-135` · §2 | ja — `git grep` | Haken ohne Beleg |
| V-5 | LOW | Der Beleg der drei Durchstich-Targets (Exit 0 auf `4a648571`) steht im Repo allein als Satz in §6 („enden auf `main` mit Exit 0“) ohne Commit; die Closure-Notiz mit dem Beleg ist leer. Seit `4a648571` ändert sich nichts Nicht-Markdown, der genannte Stand gilt also für `main`; der Verifier hat die Targets nicht gefahren. | `AGENTS.md` §6 · „Ein Beleg mit Commit nennt einen Commit, der auf dem Hauptzweig liegt“; [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | `slice-135` · §6 | ja — Closure-Notiz mit Commit | Beleg nur als Behauptung |
| V-6 | LOW | Titel und Zeile in `wave-002-ports` sagen „Persistenz-Ports vollständig: `CounterStore`, `AuditChainStore`, `CommandStore`, Rest der Signaturen“, der Plan schließt als Teilstück und führt den Rest als benannt statt gebaut (gleiche Klasse wie V-4 von slice-141). | `slice-135` §1, §3 | `slice-135` · Kopfzeile; `wave-002-ports` · Zeile slice-135 | ja — Vergleich | Titel sagt Ungebautes zu |
| V-7 | LOW | `PostgresTenantRegistry.list` läuft über `jdbc(null)` und wirft in `TENANT(A)` keine `ScopeViolation` (`SPEC-441` Nr. 3 f): `list` allein in der Installation); `PostgresStores` (Relation) und `PostgresRecalculationStore` melden einen fremden Mandanten weiter per `require`, nicht als `ScopeViolation`. Kein Fall läuft gegen den Adapter. | `SPEC-441` Nr. 3 f), Nr. 2 g) | `PostgresStores.kt` · „tx.jdbc(null).prepareStatement(“ | ja — `PERS-CT-18` gegen den Adapter | Adapter bricht Zusage, Fall fehlt |
| V-8 | LOW | Das KDoc von `foreignCalls` sagt „Jede Operation jedes mandantengebundenen Speichers“, die Menge führt `ObjectStore.find` und `insert`, `TenantRegistry.find`, `insert`, `list` nicht (gleiche Klasse wie F-6, nur halb behoben). | AGENTS.md §3.7 | `MemoryDoublesTest.kt` · „Jede Operation jedes mandantengebundenen Speichers“ | ja — Vergleich mit den Ports | Beobachter deckt weniger als sein Name |
| V-9 | INFO | Offen ohne Ausgang aus dem Review: F-11 (`headAuditId`, `headHash` nicht nullbar, `records` mit unbekanntem `after` liefert die ganze Kette), F-13 (zehn Zeilen > 120 in `src/test`); dazu speichert `InMemoryTenants` in `blf-engine` `locks` nicht, ungenutzt. | Review F-11, F-13; `SPEC-441` Nr. 3 d) | `Audit.kt` · „val headAuditId: UUID,“ | nein | Befund ohne Ausgang |
| V-10 | INFO | Die Mutationen M6 und M11 liefen im Verbund mit M12 bzw. M17 im selben Port und färbten dieselbe Menge; allein M12 und M17 sind isoliert belegt. Die Verletzungen `UNKNOWN_THROUGH_ACCEPTED` und `SCOPE_NOT_CHECKED` des Katalogs decken beide Formen. | Skill „Mutation nur im Verbund“ | `ContractViolationTest.kt` · „UNKNOWN_THROUGH_ACCEPTED“ | nein | Belegtiefe der Mutation |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-api` `CounterStore`, `AuditChainStore`, `CommandStore`, Typen, `ScopeViolation`, `StoreViolation`, `CommandRejected` gegen `SPEC-441`, `SPEC-222`, `SPEC-401` | geprüft, ohne Befund außer der flachen Form von `CommandRecord` (kein Befund, siehe oben) |
| Fälle `PERS-CT-01`, `-02`, `-07`, `-08`, `-11`, `-15` bis `-18`, `ISO-01`, `-03`, `-06`, `-07` der vier Ports | geprüft, ohne Befund außer V-3; 18 Mutationen rot |
| Katalog der Verletzungen (Menge gleich, jeder Fall gedeckt, jede Verletzung verbaut) | geprüft, ohne Befund; grün in `make contract-test` |
| `CommandRejected` im Prozesskern, drei Fälle | geprüft, ohne Befund; K1 rot |
| `blf-persistence-postgresql` `update`, `insert`, `find`, Spalte `locks`, `ALTER` in `durchstich.sql` | geprüft, ohne Befund außer V-7 (gelesen, nicht gefahren) |
| Grenzen der Vorgänger (`slice-134` Spalte „nicht baubar“, `slice-055`, `slice-136`) | geprüft, ohne Befund: jede Zeile der Spalte hat einen Träger (`slice-149` bis `slice-151`, `slice-138`, `wave-002-ports`); Träger im Einzelnen V-1 |
| DoD gegen „Benannt statt gebaut“ und „Ausdrücklich NICHT“ | geprüft, ohne Befund in der DoD; Träger siehe V-1, V-2 |
| Folge-Slices `slice-149` bis `slice-151` in `open/` mit Gegenstand, DoD und §1 | geprüft, ohne Befund außer V-1; `wave-002-ports` und Roadmap führen sie |
| Folge je Wirkung beim Abweisen eines Befehls | geprüft, ohne Befund: Halbsatz in der Zeile `wave-004-kern` mit Trigger |
| Teil `uuid` von `PERS-CT-14` | geprüft, ohne Befund: `slice-151` §6 trägt Trigger und Träger |
| Suppression, Zeilenlänge in `src/main`, Solid-Ausnahmen (`AGENTS.md` §3.2, §3.6) | geprüft, ohne Befund |
| Kommentare im Diff (`AGENTS.md` §3.7) | geprüft, ohne Befund außer V-8; KDoc der Fälle nennt, was der Fall belegt |
| Stempel (`AGENTS.md` §3.8) | geprüft, ohne Befund: `make stempel-check` Exit 0; im Diff erscheinen sie als Commits „Stempel des Laufs“ |
| `harness/README.md` Zeile `make contract-test` (`AGENTS.md` §4) | geprüft, ohne Befund: nachgezogen, keine Bestandszahl |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 5 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Träger ohne Gegenstand-Zeile · Träger ohne Träger (Welle statt Eintrag) · Fall
schließt Lücke der Spezifikation · Haken ohne Beleg · Beleg nur als Behauptung · Titel sagt Ungebautes zu · Adapter
bricht Zusage, Fall fehlt · Beobachter deckt weniger als sein Name · Befund ohne Ausgang

## Verdikt

**Merge-blockierend:** nein für den Code — beide Liefer-Punkte der DoD sind gegen `SPEC-441`, `SPEC-222`, `SPEC-443` und
`SPEC-401` bestätigt, die Sensoren (`make gates`, `make contract-test`, `make solid-check`, `make architecture-check`)
laufen grün, 18 von 18 Mutationen sind rot, die Entscheide von `d530c299` stehen Punkt für Punkt im Code und im Fall.
**Closure blockiert:** ja, bis V-1 und V-2 einen Träger auf `main` haben, der den Gegenstand auch nennt (eine Zeile in
`slice-149` bis `slice-151` bzw. ein Halbsatz in der Roadmap-Zeile von `wave-003-persistenz`), V-3 vom Architect
entschieden ist (Regel in die Spezifikation oder den Fall zurückbauen) und §7 samt Register und Beleg der
Durchstiche mit Commit steht (V-4, V-5). Das sind Änderungen an Plänen, Roadmap und Spezifikation, nicht am Code.

**Übergabe:** Findings gehen an den Planner (Rückkante Verifikation → Plan, V-3 an den Architect); die
**Finding-Klassen** gehen zusätzlich in die Slice-Closure §7 und von dort in den Zähler. Dieser Report ist ein
**Lauf-Beleg**; er ersetzt weder Review noch Validierung.

# Verifikation slice-060: Konto und Sollzustand der Provisionierung — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3, §6) und die
Zusagen der Spec-Stellen des Kopfes (`SPEC-341`, `SPEC-225`, `SPEC-340`, `SPEC-253`, `SPEC-451`, `SPEC-365`) mit
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), nicht gegen den Diff; den hat das
[Review](2026-12-02-slice-060.md) getan.

**Vorbehalt:** Verifier ist der Lauf in `/Development/open-iam-verif-060`. Gebaut hat slice-060 w3, reviewt hat w1
(F-1 bis F-15), w2 hat verifiziert. Dieser Lauf hat weder gebaut noch reviewt. Eine Implementer-Datei liegt nicht vor;
die Behauptung sind die DoD, die Commit-Folge, §3 mit M1 bis M46 und der Review-Report. Keine Aussage daraus ist ohne
eigenen Lauf übernommen.

**Stand:** `720b3eb` (Arbeitsbaum `/Development/open-iam-verif-060`, detached, vor den Läufen sauber, danach ohne
Änderung). Slice-Commits seit der Basis `ebea43c`: `deee172` Plan, `5845c98` Code, `8c48f70` Fälle, `2300aaf`,
`393430c`, `2266d26` Plan und Zeile, `cbdce24` und `18c8b67` Behebung der Befunde des Reviews, `12a4a0e` Nachtrag in §3,
`720b3eb` Hashes; dazu die Stempel `101734b` und `30054ee`. Alle liegen auf dem Hauptzweig.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Ergebnis:** Die drei Liefer-Punkte der DoD und `make gates` sind auf `720b3eb` bestätigt. Die drei Durchstich-Targets
enden mit Exit 0. Die Behebung von F-1, F-2, F-3, F-7 und F-11 hält: M41, M42, M43, M44, M45, M46 sind unter eigenem
Lauf rot, der Fall dazu ist genau der genannte. Von acht Mutationen an Stellen ohne Zeile in der Tabelle sind drei rot
(O2, O3, O8) und fünf grün (O1, O4, O5, O6, O7); zwei davon (O1, O5) decken eine tragende Stelle ohne Fall auf, drei
sind folgenlos. Zwei MEDIUM-Befunde für die Closure (V-1: R-6 trägt noch `lockShared`; V-2: die CO-008-Zeilen aus F-4
fehlen), zwei LOW (V-3, V-4: Fälle fehlen), kein HIGH. Alle zehn Kästchen von §2 stehen offen; Review-Kästchen und
Doku-Kästchen sind inhaltlich erfüllt und nur zu haken, Closure-Notiz, Register, Risiken und Paarungen sind Sache der
Closure.

## DoD Zeile für Zeile

| Nr. | Behauptung (§2) | Beleg (selbst gefahren) | bestätigt |
|---|---|---|---|
| 1 | `DesiredStateRecorder` liest Zustand und Grund über `IdentityDirectory`, leitet den Sollzustand nach `SPEC-225` Nr. 2 und 3 ab; Fall DISABLED rot unter Mutation; Abgleichsmerkmal ohne Wert erzeugt Auftrag (`SPEC-340` Nr. 7 d)); Auftrag trägt `causes`, `bindingId`, `subjectTypeId`, `subjectPersonIds`, `correlationId`; M-6 gleich gelesen, Fall verzögerte Sichtbarkeit | Code gelesen (`intent`, `desired`, `order`, `blockedReason`, `visibilityWait`, `settleSuperseded`): sechs Kombinationen aus Zustand und Grund gleich der Tabelle `SPEC-225` Nr. 2. `SollzustandTest` 18 Fälle grün (Kopie, JDK 21). Rot unter eigener Mutation: M1 (`DISABLED` ergibt `ACTIVE`, 7 Fälle, darunter `eine Identität in DISABLED mit LEFT deaktiviert …`), O2 (`MAPPING_VIOLATION` auch mit `DISABLED`: `ohne Abgleichswert läuft ein Auftrag mit DISABLED ohne das Feld`), M13 (`waitsForVisibility` immer falsch: beide M-6-Fälle), M46 (`subjectPersonIds` leer: zwei Fälle), O3 (`earlierOpen` entfällt: `ein jüngerer Auftrag wartet …`, M-6-Fall). Der Auftrag mit den fünf Feldern trägt der Fall `der Auftrag trägt causes, bindingId, …`. Spec-Zeile `SPEC-451` Nr. 6 trägt `correlationId` (Spezifikation `400de39`) | ja |
| 2 | Konto ist `account` mit `everManaged`; das Paar führt die externe Kennung nicht für Subjekte mit `account`; Zuordnungen aus `permissions` der Rolle | `Accounts.verified` legt Objekt, Relation `account_of` und `everManaged` in der Transaktion von `VERIFIED` an; das Paar entsteht mit `externalId = null` und bekommt sie nirgends (`TargetPair(…, null, 1)`, kein Schreiben von `external_id`); `RolePermissions` ist aus dem Baum entfernt (`git grep` ohne Treffer), `permissions` kommt als JSON-Array aus dem Textattribut. `KontoTest` (7 Fälle) grün. Rot: M41 (Konto in zweiter Transaktion: `scheitert das Schreiben des Kontos …`, genau dieser Fall), M21 u. a. Nicht rot: O1 (V-3), O7 (gleichwertig, siehe unten) | ja, mit V-3 |
| 3 | Anlage mit verlorener Antwort erkennt der nächste Versuch über den Eigentumsnachweis als eigene; Fall mit verlorener Antwort; die drei Durchstich-Targets grün | `EigentumsnachweisTest` (7 Fälle) und `KeycloakTargetOwnershipTest` (7 Fälle) grün; Durchstich gegen den echten Keycloak: `eine Anlage mit verlorener Antwort erkennt der nächste Versuch als eigene` und `ein Benutzer mit gleichem Abgleichsmerkmal ohne oder mit fremdem Kennzeichen wird nicht übernommen` laufen in `keycloakTest` (10 Fälle, 0 übersprungen). Rot: M21 (jedes gefundene Objekt verwaltet, 4 Fälle), M42 (Prüfung nach der Anlage entfällt: `zeigt das Lesen nach der Anlage das Kennzeichen nicht …`). Die drei Targets: siehe Läufe, alle Exit 0 | ja |
| 4 | `make gates` grün | Exit 0, 56 s, `28 von 30 stempelbaren Einheiten uebernommen`, `gesamt: 0 Befund(e)`, `solid-check: 7 Befund(e), davon 0 FAIL`, `stempel-check: Selbstprobe und Stempel gueltig`; Arbeitsbaum danach ohne Änderung. Weil der Lauf die Tests der drei Module übernahm, habe ich sie selbst gefahren (Läufe) | ja |
| 5 | Review durchgeführt, Report liegt vor | `docs/reviews/2026-12-02-slice-060.md` (w1, nicht Bauer w3), Stand `2266d26`; die Behebung steht in `cbdce24`, `18c8b67`, `12a4a0e` (siehe nächste Tabelle). Das Kästchen steht offen | Report ja; Kästchen offen |
| 6 | Doku-Update, falls öffentlicher Vertrag berührt | `harness/README.md` Zeile `make durchstich-keycloak` nachgezogen, ohne Zahl aus dem Bestand; `docs/user/ziele-und-quellen.md` nennt `ownershipMarker` schon vor dem Slice; `make docs-check` läuft in `make gates` ohne Befund | ja; Kästchen offen |
| 7 | Closure-Notiz mit Lerneintrag | §7 steht auf „offen bis zur Closure“ | nein, steht aus |
| 8 | Beobachtungs-Register fortgeschrieben | §3 nennt keinen Eintrag; keine Datei zu slice-060 unter `docs/plan/planning/observations/` seit der Basis | nein, steht aus |
| 9 | Jedes Risiko aus §6 trägt einen Ausgang | eine Zeile (`BEO-ALL/tragende-stelle-ohne-fall`), Ausgang „bei Closure“, kein Wert; V-3 und V-4 sind neue Fälle dieser Klasse | nein, steht aus |
| 10 | Die drei Paarungen getragen | Closure-Pflicht der Welle | nein, steht aus |

## Befunde des Reviews: Ausgang je Befund

| Befund | Gehalten durch | Beleg (eigener Lauf) | Ausgang vorhanden |
|---|---|---|---|
| F-1 MEDIUM | `KontoTest` · `scheitert das Schreiben des Kontos …` (Speicher wirft beim Anlegen, der Übergang bleibt nicht bestehen) | M41: Konto in zweiter Transaktion hinter dem Übergang, rot, genau dieser Fall | ja |
| F-2 MEDIUM | `OrderProcessor.markerMissing`; `EigentumsnachweisTest` · `zeigt das Lesen nach der Anlage das Kennzeichen nicht …` (Doppel mit `dropsMarker`) | M42: Zweig entfällt, rot, genau dieser Fall. Prüft `verify` das Kennzeichen: ja, `QUARANTINED` mit `TARGET_DEFINITION_MISSING`. Gegen den Test-Realm kein Fall (benannt in §3) | ja |
| F-3 MEDIUM | `RecordIdentityDirectory.personIds` (PERSON: Identität selbst; SERVICE: Ziel von `identity_responsible`; ohne Relation Identität selbst; nie leer); `RelationStore.bySource` im Port und in PostgreSQL; Tabelle `rel_identity_responsible` | M44 (Relation ignoriert): rot, 1 Fall. M45 (leer): rot, 3 Fälle. M46 (Auftrag trägt `emptyList()`): rot, 2 Fälle (`SollzustandTest`). `bySource` gegen PostgreSQL: `ProvisionierungsspeicherTest` 4 Fälle grün in `make durchstich`. Spezifikation `b55521f` legt Inhalt und „nie leer“ fest | ja |
| F-4 MEDIUM | — | Kein Eintrag in CO-008, kein Träger für (b), (c), (d), (f), (g); `TargetObject.matchValue` nullbar gegen `SPEC-450` Nr. 2 offen (Zeile 10530 der Spezifikation: `matchValue: TypedValue`) | nein (V-2) |
| F-5 MEDIUM | Spezifikation `b55521f` (Facetten von `IdentityDirectory`, „Operationen und Signaturen legt der Bau fest“) | `SPEC-341` Nr. 1 a) im Stand `720b3eb` gelesen | ja, Spec-Lücke geschlossen |
| F-6 INFO | Spezifikation `400de39` (`changed(…, correlationId)`) | `SPEC-451` Nr. 6 gelesen | ja |
| F-7 LOW | `OrderStateMachineTest` · `der nächste Lauf im Sichtbarkeitsfenster liest nach dem Backoff, spätestens am Ende des Fensters` | M43: `minOf` entfällt, rot, genau dieser Fall | ja |
| F-8 INFO | nicht behoben (Hinweis an Architect) | nicht erneut geprüft | Übergabe Architect |
| F-9 INFO | `AUS-005` bleibt für `slice-064` (§3 nennt es) | `solid-check`: 7 Befunde, 0 FAIL | ja |
| F-10 INFO | Betreiberpflicht dünn belegt | Durchstich liest das Kennzeichen nach der Anlage (`mit VERIFIED entsteht das Konto, und das Kennzeichen steht im Ziel …`); nach `PUT enabled` liest kein Fall es erneut | offen, INFO |
| F-11 INFO | benannte Grenze in §3 (Nachtrag), Ausnahme verlässt `process` und `runDue` | Text in §3 gelesen; Grenze gilt wie beschrieben | ja |
| F-12 bis F-15 INFO | Grenzen, im Review benannt | nicht verändert | ja |

## Plan §3 gegen den Diff

Basis `ebea43c`, nur die Commits mit dem Betreff `slice-060:` ohne Stempel und ohne die Plan-Datei (34 Dateien).

| Zeile der Tabelle in §3 | Im Diff |
|---|---|
| `IdentityDirectory.kt` neu | ja (`DirectoryState`, `DirectoryReason`, `DirectoryLifecycle`, `lifecycle`, `personIds`) |
| `Provisioning.kt` update | ja (`correlationId` in `changed`, `creation`, `marker`, `recordCreation`, `matchValue` nullbar) |
| `open-iam-identity`, `open-iam-domain` · Lebenszyklus | ja (`RecordIdentityDirectory`, `IdentityLifecycleRecorder`, `IdentityLifecycle` mit `reason`) |
| `DesiredStateRecorder.kt` | ja (Ableitung, Felder, `permissions`; `RolePermissions` entfällt) |
| `ProvisioningOrder.kt`, `OrderStateMachine.kt` | ja (Felder, `everManaged`, `visibilityWait`, `visibleUntil` bei `verified` geleert) |
| `Accounts.kt` neu | ja |
| `OrderProcessor.kt` | ja (Kennung aus `account`, Eigentumsnachweis, `blockedReason`, Wartezeit im Fenster) |
| `KeycloakTarget.kt` | ja (Kennzeichen als Benutzerattribut, vor dem Senden gemeldet) |
| Referenzanwendung (Schema, Komposition, Realm, Tests) | ja (`durchstich.sql`, `Basiskomposition.kt`, `realm-openiam-ziel.json`, vier Durchstich-Tests) |
| Tests der berührten Module | ja (`SollzustandTest`, `KontoTest`, `EigentumsnachweisTest`, `OrderStateMachineTest`, `RecordIdentityDirectoryTest`, `KeycloakTargetOwnershipTest`, `Doubles.kt`, `ProvisioningFixture.kt`) |

Im Diff, nicht in der Tabelle von §3 genannt: `blf-api` · `Persistence.kt` und `PostgresStores.kt`
(`RelationStore.bySource`; nur im Nachtrag-Text, nicht in der Tabelle), `AssignmentGate.kt` (der Parameter
`correlationId`; im Text von Punkt 1), `harness/README.md` (Zeile eines Targets, nach `AGENTS.md` §4 gefordert). Nicht
im Diff und nicht erwartet: ADRs, `spec/`, Gradle-Prüfsummen, `tools/`. `bySource` hat im Port keinen Cursor `after?`,
den `SPEC-451`-nahe Zeile 997 der Spezifikation nennt; `byTarget` ist im selben Zustand (INFO, V-6).

## Spec gegen Code

| Zusage | Stelle | Beleg | bestätigt |
|---|---|---|---|
| `SPEC-341` Nr. 1 a): Zustand mit Grund und Person lesen | `IdentityDirectory.lifecycle`, `personIds`; Umsetzung `RecordIdentityDirectory` | M28-nahe Fälle, M44, M45, M46 rot | ja |
| `SPEC-225` Nr. 2: `PLANNED` kein Auftrag; `ACTIVE`; `DISABLED` je Grund; `DELETED` | `intent` | M1 rot; Fälle je Zeile; `DELETED` ergibt `DISABLED` (benannte Grenze, `allowDelete` ungelesen) | ja, mit benannter Grenze |
| `SPEC-225` Nr. 3: überholter Auftrag, unbekannter Ausgang | `settleSuperseded`, `claim`, `earlierOpen` | O3 und M13 rot | ja |
| `SPEC-340` Nr. 7 d): Auftrag ohne Abgleichswert | `matchValue` nullbar, `blockedReason` | O2 rot; Connector ohne Wert bei `DISABLED` handelt anders (Review (f), V-2) | teilweise (V-2) |
| `SPEC-253` Nr. 10 b), c): `account` in der Transaktion von `VERIFIED` | `Accounts.verified`, `store` | M41 rot | ja |
| `SPEC-451` Nr. 4: Paar führt Kennung nicht für Subjekte mit `account` | `advancePair`, `Accounts.externalId` | Code gelesen; Fall `ein späterer Auftrag liest die Kennung aus dem Konto, auch wenn das Paar keine führt` | ja |
| `SPEC-365` Nr. 2 b), Nr. 3 c): Kennzeichen als Nachweis, nie das Abgleichsmerkmal | `managed`, `markerMissing`, `recordCreation` | M21, M42 rot; Durchstich gegen Keycloak grün | ja |
| `SPEC-308` Nr. 1 a): Zuordnungen aus `permissions` | `DesiredStateRecorder.permissions` (JSON-Text statt `LIST`) | Fälle grün; die Form weicht von `SPEC-254` ab, ohne Eintrag (V-2) | teilweise (V-2) |

## CO-008: Ausgang je Zeile (nur die Behauptung der Auflösung gegen den Code)

Der Auflösungs-Trigger von CO-008 verlangt: Folge-Slice in `done/` und ein Review, das die Stelle als konform belegt.
Beides schreibt die Closure; geprüft ist hier, ob der Code die Zeile trägt.

| Zeile | Behauptung | Code | Urteil |
|---|---|---|---|
| R-4 | Sollzustand folgt dem Lebenszyklus | `intent` liest Zustand und Grund; M1 rot | getragen; `allowDelete = true` bleibt ohne Träger (V-2) |
| R-5 | externe Kennung nicht am Paar für Identitäten, `everManaged` | Paar führt `externalId` nie, `everManaged` wird mit `account` wahr | getragen |
| R-6 | verlorene Anlage endet nicht in `SCOPE_VIOLATION`; **ohne `lockShared`, `recordCreation`** | `recordCreation` gebaut, Eigentumsnachweis gebaut; `lockShared` gibt es im Port `ApplySession` nicht (`git grep lockShared` im Code: kein Treffer) und §3 benennt es nicht | **teilweise (V-1)** |
| R-8 | Auftrag auch ohne Abgleichswert | `matchValue` nullbar, `blockedReason`, O2 rot | getragen im Framework; Connector-Verhalten bei `DISABLED` bleibt (V-2) |
| R-28 | Zuordnungen aus `permissions` | `RolePermissions` entfernt; Form JSON-Text | getragen; Form weicht ab (V-2) |
| R-29 | Auftrag trägt `causes`, `bindingId`, `subjectTypeId`, `subjectPersonIds`, `correlationId` der Mutation | M8 bis M12 laut §3, M46, M9-Fall `jede Meldung gibt dem Auftrag die correlationId ihrer Änderung` grün; `subjectPersonIds` nie leer (F-3) | getragen |

## Mutationen

Wegwerfkopie `…/scratchpad/verif060/mut` (`git archive 720b3eb`), je eine Mutation, danach zurückgesetzt, je
`:open-iam-provisioning:test` bzw. `:open-iam-identity:test` auf JDK 21 mit strengen Prüfsummen, ohne Netz, Umgebung wie
`tools/repo/gradle.sh`. Basislauf der Kopie grün (drei Module und die Domäne, 105 Fälle, 65 s).

| M | Mutation | Ergebnis | Fälle rot |
|---|---|---|---|
| M41 | Konto in zweiter Transaktion nach dem Übergang | rot | `KontoTest` · `scheitert das Schreiben des Kontos …` |
| M42 | Prüfung des Kennzeichens nach der Anlage entfällt | rot | `EigentumsnachweisTest` · `zeigt das Lesen nach der Anlage das Kennzeichen nicht …` |
| M43 | `visibilityWait` ohne `minOf` mit dem Ende des Fensters | rot | `OrderStateMachineTest` · `der nächste Lauf im Sichtbarkeitsfenster …` |
| M44 | `personIds` ignoriert `identity_responsible` | rot | `RecordIdentityDirectoryTest` · `die Person einer Dienstidentität …` |
| M45 | `personIds` liefert leer | rot | drei Fälle von `RecordIdentityDirectoryTest` |
| M46 | Auftrag trägt `emptyList()` als Personen | rot | `SollzustandTest` · `der Auftrag trägt causes, …` und `die Person im Auftrag …` |
| M1 | `DISABLED` ergibt `ACTIVE` | rot | 7 Fälle von `SollzustandTest` |
| M13 | `waitsForVisibility` immer falsch | rot | `bei verzögerter Sichtbarkeit gilt …`, `im Sichtbarkeitsfenster liest …` |
| M21 | jedes gefundene Objekt ist verwaltet | rot | 4 Fälle (`EigentumsnachweisTest`, `ProvisioningTest`) |
| O1 | `accountId` ohne `targetId` | **grün** | V-3 |
| O2 | `MAPPING_VIOLATION` auch mit Sollzustand `DISABLED` | rot | `ohne Abgleichswert läuft ein Auftrag mit DISABLED ohne das Feld` |
| O3 | `earlierOpen` ohne die Prüfung offener früherer Aufträge | rot | `ein jüngerer Auftrag wartet …`, M-6-Fall |
| O4 | `verified` leert `visibleUntil` nicht | **grün** | V-5 |
| O5 | `markerMissing` ohne `current.externalId != null` | **grün** | V-4 |
| O6 | `MAX_ASSIGNMENTS`: `<` statt `<=` | **grün** | V-5 |
| O7 | `markEverManaged` ohne den Rücksprung bei wahrem `everManaged` | **grün** | V-5 (gleichwertig: Aufruf nur beim Anlegen) |
| O8 | `plan` ohne die Prüfung ausstehender Entzüge bei verbotener Zuordnung | rot | 4 Fälle (`ProvisioningTest`, `RevocationOutcomeTest`) |

O1 bis O8 liegen an Stellen ohne eigene Zeile in der Tabelle von §3 (O2 berührt die Zeilen M6 und M7, aber an der
Gegenseite; O3 und O8 gehören zu Zeilen anderer Slices). Rot erwartet waren O2, O3, O8; grün war nicht erwartet bei O1
und O5.

## Läufe

Alle auf `720b3eb` im Arbeitsbaum `/Development/open-iam-verif-060` (mit der Ablage von `.harness/state/bin` und dem
Verweis auf `.harness/state/tools` des Hauptklons, beides ignoriert), Docker, seriell in der Reihenfolge der Tabelle;
vorher keine fremden Container (`docker ps -a` leer). Auf dem Host lief zeitgleich ein fremder `make gates`, ohne
beobachtete Störung.

| Befehl | Exit | Dauer | Maßgebliche Zeilen |
|---|---|---|---|
| `make durchstich` | 0 | 57 s | `BUILD SUCCESSFUL`; `durchstichTest`: `DurchstichTest` 7, `ProzessTest` 11, `NeuberechnungTest` 11, `ProvisionierungsspeicherTest` 4 Fälle, 0 übersprungen, 0 Fehler |
| `make durchstich-keycloak` | 0 | 48 s | `BUILD SUCCESSFUL`; `KeycloakDurchstichTest` 10 Fälle, 0 übersprungen, 0 Fehler |
| `make durchstich-ganzer-weg` | 0 | 38 s | `BUILD SUCCESSFUL`; `GanzerWegTest` 1 Fall, 0 Fehler |
| `make gates` | 0 | 56 s | `28 von 30 stempelbaren Einheiten uebernommen`; `solid-check: 7 Befund(e), davon 0 FAIL`; `stempel-check: Selbstprobe und Stempel gueltig`; `gesamt: 0 Befund(e)` |
| `:open-iam-provisioning:test :open-iam-identity:test :open-iam-connector-keycloak:test :open-iam-domain:test` (Kopie) | 0 | 65 s | 105 Fälle, 0 Fehler, 0 übersprungen |
| Mutationen (Tabelle oben) | — | je ca. 60 s | siehe Tabelle |
| `make docs-check-host` mit diesem Bericht | 0 | — | siehe Commit |

**Wo `ProvisionierungsspeicherTest` läuft:** Er liegt im Quellsatz `durchstich` der Referenzanwendung und läuft allein
unter `make durchstich` (Task `durchstichTest`, gegen PostgreSQL aus Compose); weder `make test` noch `make gates`
fahren ihn. Mit `make durchstich` ist er in diesem Bericht gefahren (4 Fälle, darunter `bySource`).

## Hard Rules und ADR-Konformität

| Regel / ADR | Prüfung | Ergebnis |
|---|---|---|
| `AGENTS.md` §3.1 Pins | keine Datei unter `gradle/`, `tools/`, `d-check.mk` im Diff der Slice-Commits | ok |
| §3.2 Suppression | `git diff` nach `@Suppress`, `SuppressWarnings`, `noqa`; `make solid-check` 0 FAIL | ohne Treffer |
| §3.3 `git mv` | Diff der Slice-Commits ohne Rename | ok |
| §3.4 Sicht, Decke | kein Spec-Stratum im Diff der Slice-Commits; `make docs-check` ohne Befund | ok |
| §3.5 ADR | keine ADR im Diff | ok |
| §3.8 Stempel | von `make gates` geschrieben (`101734b`, `30054ee`), `stempel-check` grün; dieser Lauf änderte nichts | ok |
| §4 Zeile eines Targets | `harness/README.md` Zeile von `make durchstich-keycloak` im Commit der Änderung, ohne Zahl aus dem Bestand | ok |
| §6 Beleg mit Commit | Mutationen in §3 nennen `54d72a3`, `d262252`, `9e7e7fc` und deren Nachfolger auf dem Hauptzweig (`8c48f70`, `cbdce24`, `18c8b67`) | ok |
| [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | Slice ändert Code außerhalb von `docs/`, `spec/` | die drei Targets Exit 0 auf `720b3eb` |
| Commit-Messages | `git log --grep='^slice-060'`: nennen [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), keine Struktur-ID | ok |

## Befunde

| ID | Kategorie | Befund | Beleg |
|---|---|---|---|
| V-1 | MEDIUM | **R-6 gilt als von slice-060 gelöst, ihre Abweichung nennt aber zwei Teile: „ohne `lockShared`, `recordCreation`“.** `recordCreation` ist gebaut; `lockShared` nicht (kein Treffer im Code, `ApplySession` kennt es nicht), und §3 „Benannt statt gebaut“ führt es nicht. Löst die Closure R-6 als Ganzes auf, verschwindet der Teil `lockShared` aus jeder Liste. Übergabe: Planner, bei der Closure R-6 teilen (der Rest an `wave-002-ports` oder eine neue Zeile) oder in §3 als nicht betroffen begründen (Keycloak führt keine gemeinsamen Zielobjekte). | CO-008 R-6; `git grep lockShared -- iam` ohne Treffer |
| V-2 | MEDIUM | **F-4 des Reviews ist nicht behoben: CO-008 ist im Slice nicht angefasst.** Es fehlen Zeilen (ab R-36) für `permissions` als JSON-Text statt `LIST`, `allowDelete` ungelesen, Fenster aus der Bindung statt `MappingCheck.delayedVisibility` (Beginn nach `apply`, fester Abstand), Connector ohne Abgleichswert bei `DISABLED`, Nachweis entfällt nicht mit dem `account`; dazu die Spec-Lücke `TargetObject.matchValue` nullbar gegen `SPEC-450` Nr. 2 (Spezifikation Zeile 10530 unverändert). Gehört **vor** die Closure: Die Closure schreibt CO-008 fort und führt R-4, R-8, R-28 als aufgelöst; ohne die Zeilen ist der Weg zu den Punkten danach nicht mehr auffindbar. Übergabe: Planner (Zeilen und Folge-Slices), Architect (`matchValue`). | `git diff ebea43c..HEAD -- docs/plan/carveouts` leer; `grep R-36` ohne Treffer |
| V-3 | LOW | Tragende Stelle ohne Fall: Die Kennung des Kontos folgt aus `(targetId, identityId)` (`SPEC-253` Nr. 10 b), „höchstens ein Konto je Identität und Ziel“). Fällt `targetId` aus der Kennung (O1), bleiben alle Fälle grün: Alle Tests führen ein Ziel. Mit zwei Zielen überschriebe das zweite `VERIFIED` das Konto des ersten (`existing != null`, `target_id` und `external_id` neu). Die Komposition führt heute ein Ziel, die Wirkung ist künftig. Klasse `BEO-ALL/tragende-stelle-ohne-fall`. Übergabe: Implementer, ein Fall mit zwei Zielen derselben Identität; sonst als Register-Zeile bei der Closure. | O1 grün |
| V-4 | LOW | Tragende Stelle ohne Fall: `markerMissing` greift nur, wenn der Auftrag die Kennung selbst erhielt (`current.externalId != null`, „nach der Anlage dieses Auftrags“, §3 F-2). Entfällt die Bedingung (O5), bleibt alles grün; dann quarantänierte ein späterer Auftrag für ein bestehendes Konto, dessen Kennzeichen im Ziel fehlt oder wechselt, mit `TARGET_DEFINITION_MISSING`, obwohl nur die Anlage das Kennzeichen schuldet. Klasse wie V-3. Übergabe: Implementer, ein Fall (verwaltetes Konto, Kennzeichen fehlt beim Lesen eines späteren Auftrags; erwartet: kein `TARGET_DEFINITION_MISSING`). | O5 grün |
| V-5 | INFO | Drei weitere grüne Mutationen ohne Folge: O4 (`verified` leert `visibleUntil`; der Wert eines `VERIFIED`-Auftrags wird nirgends gelesen), O6 (Grenze `MAX_ASSIGNMENTS`, die 1000. Zuweisung; fail-closed so oder so), O7 (gleichwertig, `markEverManaged` wird allein beim Anlegen gerufen). Kein Befund; als Hinweis an die Register-Zeile. | O4, O6, O7 |
| V-6 | INFO | `RelationStore.bySource` ohne den Cursor `after?`, den die Signatur in der Spezifikation (Zeile 997) führt, wie `byTarget` schon vorher. Die Tabelle in §3 führt `Persistence.kt`, `PostgresStores.kt` und `AssignmentGate.kt` nicht; der Nachtrag-Text nennt `bySource`. Übergabe: Planner (Plan nachziehen, falls die Closure die Dateiliste führt), Architect (`after?`). | Diff |
| V-7 | INFO | Zwei Spec-Lücken des Reviews sind schon zu: F-5 (`IdentityDirectory`, Spezifikation `b55521f`) und F-6 (`changed(… correlationId)`, `400de39`). Bleibt F-8 (`mismatch` und `readable &&`, Hinweis an Architect) und die Frage zu `matchValue` (V-2). | Spezifikation |
| V-8 | INFO | Der Fall „Identität in DISABLED, deren Konto deaktiviert wird“ läuft in den Einheitstests gegen das Doppel; im Durchstich gegen Keycloak gibt es ihn nicht (R-4 ist dort nicht erreichbar: `open-iam-identity` führt keinen Übergang aus `ACTIVE`, CO-008 „Begründung“). Die Zusage der DoD („Fall … rot unter Mutation“) ist erfüllt. | `KeycloakDurchstichTest` |
| V-9 | INFO | Zehn Kästchen von §2 offen; Closure-Notiz, Register, Ausgang des Risikos, Paarungen stehen aus (siehe DoD-Tabelle). | §2, §6, §7 |

## Offene Punkte: vor oder in die Closure

| Punkt | Wohin | Begründung |
|---|---|---|
| CO-008-Zeilen aus F-4 (V-2), Teilung von R-6 (V-1) | **vor** die Closure | Die Closure fasst R-4, R-5, R-6, R-8, R-28, R-29 als aufgelöst; die Zeilen müssen stehen, bevor sie aus der Liste verschwinden |
| `TargetObject.matchValue` nullbar gegen `SPEC-450` Nr. 2; `bySource` mit `after?`; F-8 | Architect, **vor** der Closure als benannte Spec-Lücke (z. B. `slice-108`) | Eine Spec-Lücke ohne Träger ist ein Befund der Welle-Closure |
| V-3, V-4 | in die Closure: Register-Zeile `BEO-ALL/tragende-stelle-ohne-fall` fortschreiben und den Ausgang des Risikos in §6 nennen (oder je ein Fall vor der Closure) | Das Risiko aus §6 trägt zwei neue Fälle |
| Closure-Notiz, Lerneintrag, Register, Paarungen | Closure | Inhalt der Closure |

## Grenzen

- Nicht mutiert: der Durchstich-Fall gegen Keycloak (`Kennzeichen steht im Ziel …`) und `ProvisionierungsspeicherTest`;
  die Mutationen laufen gegen die Einheitstests. Ein Fall, den allein der Durchstich trägt, ist nicht mutiert belegt.
- Nicht gefahren: `make skalierungsmessung`; Mutationen M2 bis M12, M14 bis M20, M22 bis M33 der Tabelle (auf M1, M13,
M21   und M41 bis M46 beschränkt; der Rest folgt dem Review, das M23, M26, M29, M33 wiederholt hat).
- Die Spec ist gegen den Code gelesen, nicht gegen das Lastenheft neu geprüft.
- Der Bericht ersetzt kein Review und setzt keine DoD-Kästchen.
- Die Scratchpad-Ablage dieser Sitzung trägt Dateien anderer Läufe; `run.sh` und die vier Logs `durchstich*.log`,
`gates.log`   in ihrem Wurzelverzeichnis sind von diesem Lauf überschrieben worden (Wegwerfdateien, ohne Wirkung auf das
Repo).

## Übergabe

Planner: V-1, V-2 (CO-008 vor der Closure), Closure mit V-3 und V-4 im Register und im Ausgang des Risikos.
Implementer: V-3 und V-4 (je ein Fall), falls sie vor der Closure geschlossen werden. Architect: `matchValue`,
`bySource` mit `after?`, F-8.

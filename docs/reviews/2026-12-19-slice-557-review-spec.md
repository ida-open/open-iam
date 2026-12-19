# Review-Report: slice-557 — 2026-12-19 (Abbruch nach selbst gemeldetem CONFLICT, Aufbau von PERS-CT-28)

**Review-Art:** Plan-Review einer Spec-Änderung: Spezifikation und Satztabelle des Plans gegen Lastenheft,
angenommene ADRs, die übrigen Stellen der Spezifikation und den Bestand. Unabhängiger Lauf in frischem Kontext, eine
Runde. Geprüft wird nicht gegen die DoD. Blockierend sind allein ein Widerspruch zu ADR oder Lastenheft, ein Verstoß
gegen die Decken-Regel und eine Zusage ohne Prüfform; jeder andere Befund geht an den Verfasser oder einen Folge-Slice.

**Gegenstand:** Commit `182c41888` auf dem Zweig `slice-557` (liegt nicht auf `main`), gelesen mit `git show`. Geändert
sind SPEC-441 Nr. 2 a) samt neuem Punkt (1), die Zeile `PERS-CT-28` in Nr. 9, eine Historie-Zeile, der erste
Liefer-Punkt und die Satztabelle in §3 des Plans von slice-557. Der Bestand ist am Stand desselben Commits gelesen;
die Läufe fuhren in einer Wegwerfkopie dieses Stands.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-19

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten.

**Eingangs-Kontext:**

- Plan von slice-557 ganz, am Stand des Commits
- SPEC-441 Nr. 1 bis 9 ganz; SPEC-442; SPEC-388 Nr. 7 e); SPEC-401 Nr. 3 c); SPEC-237 Nr. 4 und die Stelle zur
  Zeile des Siegels (Wiederholung genau einmal); die Stelle zur Wiederholung der Auswertung bei `CONFLICT`
  (`DECISION_INPUT_INCONSISTENT`); die Stelle zu `advance` der `assignmentRevision`
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) (Atomarität, Konfliktfehler)
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) (Transaktionsklammer),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 3
- Bestand unter `blf/` und `iam/` (`src/main`, `testFixtures`): jede Stelle, die `TransactionFailed` erzeugt, und jeder
  Fänger von `TransactionFailed`, `RuntimeException`, `Exception` und `Throwable` sowie jedes `runCatching`
- Testkit: `CounterStoreContract`, `RelationStoreContract`, `ContractCases`, `ContractReport`
- `AGENTS.md` §3

---

## Findings

### F-1 — MEDIUM: Die Ausnahmen von der Abbruchregel sind nicht vollständig; die Liste des Plans folgt der engen Lesart

- **quelle:** SPEC-441 Nr. 2 a) und h) (5); SPEC-388 Nr. 7 e); SPEC-442 Nr. 5; Maintainability
- **pfad:** `spec/specification.md` · „allein nach einer `StoreViolation` des Tresors (SPEC-236 Nr. 8 c) und f)) bleibt
  sie fortsetzbar“; Plan von slice-557, Satztabelle · „dazu jede `SQLException` einer Anweisung“
- **befund:** Nach Nr. 2 a) bricht jeder Fehler der Datenhaltung die Transaktion ab, und allein die Verletzung des
  Tresors bleibt fortsetzbar. SPEC-388 Nr. 7 e) sagt dagegen für den Ablauf des Policy-Budgets, ein Fehler der
  Datenhaltung mit Zustand `57014`, der Adapter liefere `POLICY_UNAVAILABLE` und stelle den SQL-Zustand „für die
  weitere Transaktionsführung“ wieder her. Der Commit schreibt den Satz neu und schließt im Plan die Menge mit „jede
  `SQLException` einer Anweisung“, ohne diese zweite Ausnahme. Ein Bau nach der Liste bricht beim Budgetablauf ab.
  Dann wird jede weitere Operation derselben Transaktion zu einem Programmfehler statt `POLICY_UNAVAILABLE`, etwa ein
  Vermerk, den SPEC-442 Nr. 5 in derselben Transaktion schreibt. Der Folgecommit `0e6eeb207` des Zweigs nimmt die
  Anweisungen unter dem Budget vom Abbruch aus und folgt also der anderen Lesart; ein Satz der Spezifikation trägt das
  nicht.
- **verifizierbar:** nein (kein Vertragsfall fährt den Budgetablauf und danach eine Operation in derselben
  Transaktion)
- **klasse:** Ausnahme von der Abbruchregel nicht vollständig aufgezählt

### F-2 — MEDIUM: Von acht Stellen der geschlossenen Liste wird allein die des Zählers unter ihrem Bruch rot

- **quelle:** Reviewer-Skill, MEDIUM „Tragende Stelle ohne Fall“; SPEC-441 Nr. 2 a); `PERS-CT-28`
- **pfad:** Plan von slice-557, Satztabelle, Zeile „Nr. 2 a), Auslöser“ · „Adapter und Double setzen den Abbruch an
  jeder Stelle, an der ein Speicher oder der `RecordStore` selbst `TransactionFailed` wirft“
- **befund:** Die Zeile verlangt den Abbruch an jeder Wurfstelle einzeln und nennt sie: vier unter PostgreSQL, vier
  im Double. Die rote Mutation und die fünfte Ausführung treffen allein den Zähler in beiden Bindungen. Ohne
  Abbruch an `checkReplayedJobId`, `recordCompletedSequence`, `RecordLocks.page`, `MemoryRecalculationStoreJobs.insert`,
  `MemoryRecalculationStands` oder der nicht gewährten Sperre des Doubles bleibt `make contract-test` grün. §3 führt
  diese Stellen auch nicht als ungeprüft. Ein `work`, das eines dieser `CONFLICT` fängt und normal zurückkehrt, schriebe
  dann jedes Schreiben vor dem `CONFLICT` fest, etwa unter PostgreSQL nach dem dritten gescheiterten Seitenversuch von
  `RecordLocks.page`. Heute fängt kein Bestandscode so; der Fehler bliebe bis zum ersten solchen Aufrufer still.
- **verifizierbar:** ja — je Stelle eine Mutation ohne Abbruch in einer Wegwerfkopie, `make contract-test` bleibt grün
- **klasse:** Tragende Stelle ohne Fall

### F-3 — LOW: Drei Einträge der geschlossenen Liste nennen keine auffindbare Stelle

- **quelle:** Reviewer-Skill §Prüfungen im Plan- und Code-Review (geschlossene Soll-Mengen, Einträge und Verweise in
  beiden Richtungen)
- **pfad:** Plan von slice-557, Satztabelle · „nicht gewährte Sperre in `MemoryDatabase.acquire`“
- **befund:** `MemoryDatabase` hat kein `acquire`; die Stelle ist `MemoryLocks.acquire` in `MemoryDatabase.kt`.
  „`MemoryCounterAndCommandStore` (`expected`)“ nennt die Datei, nicht `MemoryCounterStore.lock`, und
  „`MemoryRecalculationStands`“ nennt keine Operation (`recordCompletedSequence`). Gemeint ist jeweils eindeutig eine
  Stelle; die Liste hält sie aber nicht als Kennung, gegen die sich der Bestand messen lässt.
- **verifizierbar:** nein
- **klasse:** Eintrag einer geschlossenen Liste ohne auffindbaren Bezeichner

### F-4 — INFO: Die dritte Ausführung setzt eine Meldung des Doubles voraus, die der Bestand nicht hat

- **quelle:** SPEC-441 Nr. 4 c) („Eine zweite Relation mit derselben `relationId` im Mandanten ist
  `UNIQUENESS_VIOLATED`“); Plan von slice-557, Satztabelle, Zeile „Ausführung 3“
- **pfad:** `blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryObjectAndRelationStores.kt`
  · `tx.memory().put(key(tenantId, relation.relationId), relation)`
- **befund:** Am Stand des Commits überschreibt `MemoryRelationStore.insert` eine Relation derselben `relationId`
  ohne `StoreViolation`. PostgreSQL meldet `UNIQUENESS_VIOLATED`. Die Spalte „Erwartung für den Bau“ nennt diese
  Änderung des Doubles nicht, und kein anderer Fall prüft den Satz. Die Ausführung wird gegen den Bestand rot, nur
  nicht aus dem Grund, den die rote Mutation nennt. Der Folgecommit `0e6eeb207` ergänzt die Meldung. Für den
  Implementer.
- **verifizierbar:** ja — Ausführung 3 gegen das Double, `make contract-test`
- **klasse:** Voraussetzung eines Falls nicht in der Erwartung des Baus

### F-5 — INFO: Jeder `23505` ist im Adapter `CONFLICT` (außerhalb des Gegenstands)

- **quelle:** SPEC-441 Nr. 2 h) (5) („auch ein anderer `23505`, den kein Speicher … übersetzt“ ist `UNAVAILABLE`)
- **pfad:** `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresUnitOfWork.kt`
  · `setOf("40001", "40P01", "55P03", "23505")`
- **befund:** Die Einstufung macht jeden nicht übersetzten `23505` zu `CONFLICT`, nicht allein den an den vier
  genannten Operationen. Mit der neuen Regel bleibt das ohne Folge für den Abbruch, weil beide Arten abbrechen. Die
  Abweichung führt slice-448 schon.
- **verifizierbar:** nein
- **klasse:** Einstufung eines Zustands der Datenhaltung weiter als festgelegt

### F-6 — INFO: Der Folgecommit setzt den Abbruch allein nach `SQLException` (für Implementer und Verifier)

- **quelle:** SPEC-441 Nr. 2 a); Plan von slice-557, Satztabelle, Zeile „Nr. 2 a), Auslöser“
- **pfad:** Commit `0e6eeb207`, `PostgresUnitOfWork.kt` · „eine `SQLException` bricht die Transaktion ab“
- **befund:** Der Bau, der nach diesem Spec-Commit auf dem Zweig liegt, setzt den Abbruch unter PostgreSQL über die
  beobachtete Verbindung, also allein bei einer `SQLException`. Das `CONFLICT` aus `PostgresCounterStore.lock` und die
  übrigen selbst gemeldeten Stellen erreicht es nicht; die fünfte Ausführung fehlt dort noch. Kein Befund gegen den
  geprüften Commit, ein Hinweis auf den offenen Teil.
- **verifizierbar:** ja — fünfte Ausführung gegen PostgreSQL in `make contract-test`
- **klasse:** —

## Durchgerechnet

**Ausführung 5** (`counter-store`; der Aufbau liefert je Fall einen frischen Speicher, alle Zähler auf 0):

| Schritt | Zustand in der Transaktion | festgeschrieben |
|---|---|---|
| `ADVANCE` ohne `expected` | Sperre, Stand vor der Erhöhung 0, schreibt 1, liefert 1 (Nr. 3 a) (1)) | 0 |
| `ADVANCE` mit `expected` 0 | Sperre (Wiedereintritt), Stand 1 ≠ 0: `CONFLICT` vor dem Schreiben, beide Bindungen | 0 |
| `work` fängt, kehrt normal zurück | abgebrochen nach Nr. 2 a): Ausnahme ohne Fehlercode, Rollback | 0 |
| neue Transaktion, `READ` | 0 | 0 |

Ohne Abbruch schreibt der Commit die erste Erhöhung fest, `READ` liefert 1: Die rote Mutation der Satztabelle ist
richtig gerechnet. Die übrigen Fälle des Zählers fangen `CONFLICT` allein außerhalb von `execute`
(`expectedCompare`, `changesNeverCrossTenants`, `advanceReturnsTheStandAfter`) und bleiben gültig.

**Ausführung 3** (`relation-store`; `RelationStoreSubject` führt `ObjectStore`): eigene Transaktion legt Quelle und
Ziel an und schreibt fest. Dann r1, danach eine zweite Relation mit derselben `relationId`: `UNIQUENESS_VIOLATED`
unter PostgreSQL. Trägt der Typ `max` 1, kann es `RELATION_INVALID` sein; beides ist eine `StoreViolation` nach
Nr. 4 c) und bricht ab. `work` fängt und kehrt normal zurück: Ausnahme ohne Fehlercode, nichts festgeschrieben. `find`
von r1 in neuer Transaktion liefert `null`; Quelle und Ziel bleiben. Ohne Abbruch ist r1 festgeschrieben. Gegen das
Double am Stand des Commits siehe F-4.

## Negativbefunde

Je betrachtetem Bereich eine Zeile:

- **Geschlossene Liste, Bestand → Liste** (jede Stelle in `src/main` und `testFixtures` unter `blf/` und `iam/`, an
  der ein Speicher oder der `RecordStore` `TransactionFailed` erzeugt): geprüft, ohne Befund. PostgreSQL hat vier
  Stellen und die Einstufung der `SQLException`, das Double vier. Commit-Fehler des Doubles und der Wurf in
  `PostgresUnitOfWork` vor `work` liegen außerhalb von `work`; die übrigen Würfe sind Code von Modulen (akzeptiertes
  Negativ).
- **Geschlossene Liste, Liste → Bestand:** geprüft. Jede genannte Stelle besteht und wirft `CONFLICT` (Bezeichner
  siehe F-3); `StandCauseStore` hat keine Umsetzung.
- **Fänger von `CONFLICT` innerhalb von `work`** (Hauptcode, Testkit, `testFixtures`): geprüft, ohne Befund. Jeder
  Fänger von `TransactionFailed` steht um `execute` oder wirft weiter. Die breiten Fänger innerhalb von `work` werfen
  `TransactionFailed` weiter oder fangen allein Aufrufe an Schlüsseln und Kodierungen.
- **Andere Stellen der Spezifikation** (Nr. 2 e) Wiederholung, Nr. 3 a) `expected`, Nr. 6 d) `putBlock` als
  `CONFLICT`, Nr. 6 h), `due` und Lease, SPEC-401 Nr. 3 c), SPEC-237 Nr. 4, Zeile des Siegels,
  `DECISION_INPUT_INCONSISTENT`, `assignmentRevision`): geprüft, ohne Befund. Jede wiederholt nach dem Zurückrollen in
  neuem `work` oder liefert `false` statt `CONFLICT`.
- **`PERS-CT-02`, `PERS-CT-09`, `PERS-CT-11`, `PERS-CT-15`:** geprüft, ohne Befund. Das erwartete `CONFLICT` verlässt
  `execute`; kein Fall arbeitet nach ihm in derselben Transaktion weiter.
- **Lastenheft** ([LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)): geprüft, ohne Befund. Die Regel
  schärft die atomare Speicherung; kein Satz lässt ein Weiterarbeiten nach einem Konflikt zu.
- **ADR** ([ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)):
  geprüft, ohne Befund. Die Änderung präzisiert die Klammer ohne neue Kante, Port-Typ oder Abhängigkeit.
- **Decken-Regel** (Diff der Spezifikation samt Historie-Zeile): geprüft, ohne Befund.
- **Zeilenlänge und Verweise:** geprüft, ohne Befund; d-check am Stand des Commits meldet 0 Befunde.
- **Teilfall über drei Aufbauten** (`teil` im Bericht): geprüft, ohne Befund. Der Mechanismus besteht
  (`ContractReport`, Vorbild `PERS-CT-07`).

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Ausnahme von der Abbruchregel nicht vollständig aufgezählt · Tragende Stelle ohne
Fall · Eintrag einer geschlossenen Liste ohne auffindbaren Bezeichner · Voraussetzung eines Falls nicht in der
Erwartung des Baus · Einstufung eines Zustands der Datenhaltung weiter als festgelegt

## Verdikt

**Merge-blockierend:** nein. Kein Befund widerspricht Lastenheft oder ADR, die Decken-Regel ist gehalten, und die
neue Zusage hat ihre Prüfform (fünfte Ausführung von `PERS-CT-28`). F-1 ist ein Widerspruch innerhalb der
Spezifikation und geht an den Architect. F-2 und F-3 gehen an den Architect als Verfasser der Satztabelle. Die
Lücken schließen sich im selben Slice. F-4 und F-6 gehen an den Implementer. F-5 führt slice-448.

**Übergabe:** Findings gehen an Architect und Implementer von slice-557; die Finding-Klassen gehen in die Closure §7.
Der Report ersetzt keine Verifikation.

---

## Nachschau — 2026-12-19

**Gegenstand:** Commit `e3f2865eb` auf dem Zweig `slice-557` (liegt nicht auf `main`), gelesen mit `git show`; dazu
SPEC-387 Nr. 6, SPEC-388 Nr. 1 a) und Nr. 7 e), `PostgresRecalculationStore.insert`, das Schema von
`blf_recalculation_job`, `JdbcRecalculationStandWrites`, `MemoryRecalculationStoreJobs.insert`,
`MemoryRecalculationStands`, der Vorbildfall `jobIdentity` im Testkit,
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und
[LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b). Geprüft sind allein F-1 bis F-3 und neue
Lücken derselben Klassen. d-check am Stand des Commits: 0 Befunde.

### Ausgang je Finding

- **F-1 (Ausnahme Frist): behoben für den Ablauf der Frist.** SPEC-441 Nr. 2 a) nennt die Fortsetzung nach dem
  Ablauf von `withinPolicyBudget`, SPEC-388 Nr. 7 e) verweist zurück, und ein Fall der Integrationseinheit hält sie.
  Der Fall ist ausführbar: Der Adapter setzt kein `lock_timeout`, die Wartezeit an `LOCK TABLE` endet also mit `57014`
  und nicht mit `55P03`. Die Korrektur entscheidet zugleich, dass jeder andere Fehler der Datenhaltung unter der Frist
  abbricht, und öffnet damit N-1.
- **F-2 (Stelle ohne Fall): behoben.** Jede Stelle der Liste hat einen roten Fall: Zähler (Ausführung 5),
  Auftragskennung (6), Folge der Neuberechnung (7), Seitenwiederholung von `RecordLocks.page` und die Sperre des
  Doubles je ein Test der Bindung. Die Rechnung steht unten; zum Wortlaut der sechsten Ausführung N-2.
- **F-3 (Bezeichner): behoben.** Die Satztabelle nennt `MemoryLocks.acquire` (`MemoryDatabase.kt`),
  `MemoryCounterStore.lock` und `recordCompletedSequence`.

### Durchgerechnet

**Ausführung 6** (`recalculation-store`; Aufbau nach dem Vorbild `jobIdentity`: j2 ist eine Kopie von j1 mit eigener
Kennung und der Ursache `Activation`, gleiches Objekt, gleiche Regelversion, gleiche `causeVersion`):

| Schritt | PostgreSQL | Double | festgeschrieben |
|---|---|---|---|
| Aufbau | j1, j2 in eigener Transaktion | ebenso | j1, j2 |
| `insert` j3, eigene Ursache | eine Zeile eingefügt | j3 geschrieben | j1, j2 |
| Kopie von j2, Kennung j1 | (a): kein `23505`, `CONFLICT` | andere Ursache: `CONFLICT` | j1, j2 |
| `work` fängt, kehrt normal zurück | abgebrochen: Ausnahme ohne Fehlercode | ebenso | j1, j2 |
| neue Transaktion, `find` j3 | `null` | `null` | — |

(a) `ON CONFLICT` auf `ux_blf_recalculation_activation_cause` trifft j2; danach liest `checkReplayedJobId` j1 mit
der Ursache `Change`. Im Double sperrt `insert` j1 und die Ursache, bevor es vergleicht.

Unter PostgreSQL trifft die Ausführung den selbst gemeldeten Weg und nicht `23505`. Der Grund: Die Zielspalten von
`ON CONFLICT` sind die Ursache, und die schon belegte Ursache von j2 lässt das Einfügen nichts schreiben, bevor der
Primärschlüssel geprüft wird. Ohne Abbruch an `checkReplayedJobId` ist j3 festgeschrieben, rot.

**Ausführung 7** (Aufbau: Folge 4 für Attribut X an o1, Paket p):

| Schritt | PostgreSQL | Double | festgeschrieben |
|---|---|---|---|
| `recordCompletedSequence` o2, {X}, 1 | eine Zeile | o2/X = 1 | o1/X = 4 |
| `recordCompletedSequence` o1, {X}, 2 | 0 Zeilen ≠ 1: `CONFLICT` (b) | 4 > 2: `CONFLICT` | o1/X = 4 |
| `work` fängt, kehrt normal zurück | abgebrochen | ebenso | o1/X = 4 |
| neue Transaktion, `completedSequences` o2 | leer | leer | — |

(b) `NOT EXISTS` scheitert an 4 > 2, kein Fehler der Datenhaltung. Ohne Abbruch hat o2 die Folge 1,
rot. Beide Bindungen schreiben bei diesem `CONFLICT` nichts Teilweises.

### Neue Findings

#### N-1 — HIGH (blockierend): Abbruch nach anderen Lesefehlern unter der Frist widerspricht dem Lastenheft

- **quelle:** [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b) („eine, die sich nicht treffen
  lässt, ist als verweigert mit ihrer Fehlerkennung ausgewiesen“);
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) („wird verweigert …
  mit einer eigenen Fehlerkennung“); SPEC-387 Nr. 6; SPEC-441 Nr. 2 a)
- **pfad:** `spec/specification.md` · „jeder andere Fehler der Datenhaltung in `withinPolicyBudget` bricht ab“;
  Plan von slice-557, Satztabelle · „auch einer, den `isPolicyReadFailure` als `POLICY_UNAVAILABLE` meldet, bricht ab“
- **befund:** `check` mit e1 und e2 liest nach SPEC-387 Nr. 6 aus einem Lesestand in einer Transaktion. Das Lesen
  von e1 endet unter der Frist mit einem Fehler der Datenhaltung, der kein `57014` ist (etwa `54001` oder ein `22…`).
  Der Adapter meldet `POLICY_UNAVAILABLE`, die Transaktion ist abgebrochen. e2 kann nicht mehr gelesen werden. Die
  normale Rückkehr von `work` mit dem Ergebnis endet dann mit einer Ausnahme ohne Fehlercode. Der Aufrufer erhält
  weder e1 als verweigert mit `POLICY_UNAVAILABLE` noch e2 mit seiner Einzelentscheidung, auch nicht bei einem
  einzelnen Eintrag. Wo die Abweisung als Ausnahme aus `work` geht, etwa bei der Prüfung auf Vorteile nach SPEC-388
  Nr. 1 a) oder bei der Neuberechnung, ist das ohne Folge. Der Widerspruch trifft die Wege, die eine nicht getroffene
  Entscheidung als Ergebnis zurückgeben. SPEC-388 selbst widerspricht nicht: Nr. 7 e) sagt die Wiederherstellung allein
  für den Ablauf zu, und Nr. 1 a) gibt `TransactionFailed` weiter.
- **verifizierbar:** nein (kein Fall fährt einen Lesefehler außer `57014` in `check` mit zwei Einträgen)
- **klasse:** Ausnahme von der Abbruchregel nicht vollständig aufgezählt — **zweites Auftreten nach F-1**

Die Klasse tritt in der Nachschau wieder auf. Verlangt ist deshalb ihre vollständige Abdeckung, keine Korrektur
dieser einen Stelle: Für jeden Weg, auf dem ein Fehler der Datenhaltung innerhalb von `work` zu einem Ergebnis mit
Fehlerkennung wird und `work` danach normal zurückkehrt, legt die Spezifikation fest, ob die Transaktion
fortsetzbar bleibt oder der Weg die Abweisung als Ausnahme aus `work` gibt. Gemeint sind Entscheidung, Stapel,
Erklärung, Simulation, Listen und Vorschau der Policy sowie der Entscheidungs-Port mit `DENY`. Jeder Weg bekommt
einen Fall. Bis dahin ist die Fortsetzung nach `isPolicyReadFailure`, die der Bestand vor diesem Slice hatte, die
Fassung, die das Lastenheft trägt.

#### N-2 — LOW: Der Wortlaut der sechsten Ausführung legt den Weg unter PostgreSQL nicht fest

- **quelle:** SPEC-441 Nr. 6 (Ursache als `objectId`, Regelversion, Ursache, `causeVersion`), `PERS-CT-26`
  („ein Aktivierungsauftrag“ ist dort `ActivationJob`)
- **pfad:** `spec/specification.md`, `PERS-CT-28` · „einen Änderungsauftrag j1 und einen Aktivierungsauftrag j2“,
  „einen Auftrag mit der Ursache von j2 und der Kennung von j1“
- **befund:** „Aktivierungsauftrag“ heißt in PERS-CT-26 ein `ActivationJob`, der keine Auftragsursache trägt. „Mit
  der Ursache von j2“ legt Objekt, Regelversion und `causeVersion` nicht fest. Weicht eines davon von j2 ab, greift
  `ON CONFLICT` nicht. Dann endet das Einfügen unter PostgreSQL mit `23505` am Primärschlüssel, als Fehler der
  Datenhaltung, und die Ausführung bleibt bei fehlendem Abbruch an `checkReplayedJobId` grün. Der Plan nennt den
  Vorbildfall `jobIdentity`, der den Weg trifft; die Spezifikation trägt ihn nicht.
- **verifizierbar:** ja — Mutation ohne Abbruch an `checkReplayedJobId`, Ausführung 6 gegen PostgreSQL
- **klasse:** Tragende Stelle ohne Fall (Wortlaut lässt den Fall am Weg vorbeigehen)

### Summary der Nachschau

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 (N-1) |
| MEDIUM | 0 |
| LOW | 1 (N-2) |
| INFO | 0 |

F-1 ist für den Ablauf der Frist behoben, F-2 und F-3 sind behoben.

**Verdikt der Nachschau:** blockierend wegen N-1, Widerspruch zum Lastenheft. N-1 geht an den Architect, mit der
Abdeckung der ganzen Klasse. Nach dieser einen Nachschau wird nichts mehr korrigiert. Bleibt N-1 offen, führt es ein
Slice in `open/`. N-2 geht an den Verfasser.

# Review-Report: slice-557 — 2026-12-19 (Code: abgebrochene Transaktion in Adapter und Double)

**Review-Art:** Code-Review: der Diff gegen Plan (Satztabelle in §3), Spezifikation, angenommene ADRs und die Hard
Rules. Unabhängiger Lauf in frischem Kontext, eine Runde. Geprüft wird nicht gegen die DoD.

**Gegenstand:** `git diff 8dde550b4..HEAD` auf dem Zweig `slice-557` (liegt nicht auf `main`); Implementer-Commits
`0e6eeb207`, `45d64a461`, `799dc975c`, `34256dcde`, Stempel `f22144467`, `9e41048ab`. Die Spec-Commits `182c41888`,
`e3f2865eb`, `cfe337fc4` sind im Bericht `2026-12-19-slice-557-review-spec.md` reviewt und hier allein Maßstab.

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

- Plan von slice-557 ganz, darin Satztabelle und Datei-Tabelle in §3
- SPEC-441 Nr. 2 a) samt (1), Nr. 9 mit `PERS-CT-28` und dem Absatz nach der Tabelle; SPEC-388 Nr. 7 e); SPEC-237
  Nr. 4
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b),
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)
- [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 3
- `AGENTS.md` §3 und §4; `make solid-check` §`SOLID-ZEIT-01`
- Vorherige Findings am Modul: `2026-12-19-slice-557-review-spec.md` samt Nachschau (Klassen „Tragende Stelle ohne
  Fall“ in F-2 und N-2, „Ausnahme von der Abbruchregel nicht vollständig aufgezählt“ in F-1 und N-1)
- Bestand des Adapters: jeder Fänger von `SQLException`, jede Stelle von `StoreViolation`, `RecordViolation` und
  `TransactionFailed` in `src/main` unter `blf/` und `iam/` und in `testFixtures`

**Läufe:** eine Wegwerfkopie des Stands `9e41048ab` unter dem Scratchpad, gebundener Gradle-Cache und Werkzeuge,
danach entfernt. `make test` unter `systemd-run` (`MemoryMax=8G`) mit zwei Mutationen in `blf-persistence-postgresql`
zugleich: (A) beide `catch`-Zweige in `JdbcTransaction.withinPolicyBudget` entfernt, (B) `tx.aborting` in
`PostgresRecordStore.find` durch `throw failure` ersetzt. Ergebnis: je JDK 334 Fälle, genau einer rot —
`PostgresRecordQueryTest` „instabile gesperrte Seite bricht die Transaktion ab …“ (B). Mutation A bleibt in `make test`
grün. Kein Docker-Lauf.

---

## Findings

### F-1 — MEDIUM: Stellen des Abbruchs in `JdbcTransaction` ohne roten Fall — drittes Auftreten der Klasse

- **quelle:** Reviewer-Skill, MEDIUM „Tragende Stelle ohne Fall“; SPEC-441 Nr. 2 a) („jeder andere Fehler der
  Datenhaltung in `withinPolicyBudget` bricht ab“); Plan von slice-557 §3, Zeile `PostgresUnitOfWork` und Satztabelle,
  Zeile „Nr. 2 a), Ausnahme Frist“
- **pfad:** `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresUnitOfWork.kt`
  · `} catch (failure: TransactionFailed) {` (in `withinPolicyBudget`, Commit `799dc975c`); dieselbe Datei
  · `val REACHING = setOf(` und `type == ResultSet::class.java ->` (Commit `0e6eeb207`)
- **befund:** §3 erklärt diese Stellen zur Sicherung des Abbruchs, und kein Fall wird unter ihrem Bruch rot:
  (a) Abbruch nach einer `SQLException` aus `withinPolicyBudget` (Klassen `08`, `25`, `2D`, `3B`, `40`, `57` außer
  `57014`, `CONFLICT`), (b) nach einem `TransactionFailed` aus gescheitertem `recover`. Beide sind gemessen: Mutation A
  bleibt in `make test` grün, und die Integrationseinheit hat allein die zwei Fälle der Fortsetzung. Weiter nach
  Lesung der Fakes in `PostgresAbortedTransactionTest`: (c) eine `SQLException` aus einem `ResultSet` oder einer
  Methode der Verbindung selbst — der Fake wirft allein aus `executeUpdate`. (d) Die Sperre von `prepareCall`,
  `setSavepoint`, `rollback` und `releaseSavepoint` nach dem Abbruch — geprüft sind allein `createStatement` und
  `executeQuery`. Versagen zu (a): Ein Lesegang endet mit `40001`, der Aufrufer fängt das `CONFLICT` in `work` und
  kehrt normal zurück. Ohne die Stelle schreibt `execute` fest, was vor dem Lesen geschrieben wurde, statt nach d) und
  e) neu auszuführen. Zu (c): `JdbcOutboxReadAccess` liest mit Abrufgröße, `ResultSet.next` erreicht dort den Server.
  Ein Fehler an dieser Stelle bricht die PostgreSQL-Transaktion ab, und das `COMMIT` rollt still zurück.
- **verifizierbar:** ja — Mutation A in einer Wegwerfkopie, `make test` grün (gefahren); (c) und (d) je eine Mutation,
  `make test`
- **klasse:** Tragende Stelle ohne Fall — **drittes Auftreten nach F-2 und N-2 des Spec-Reviews**

Die Klasse tritt in diesem Slice zum dritten Mal auf. Verlangt ist ihre vollständige Abdeckung, keine Korrektur der
gemessenen Stelle: Jeder Auslöser und jede Sperre, die der KDoc von `JdbcTransaction` und §3 nennen, bekommt einen Fall,
der unter ihrem Bruch rot wird, oder §3 führt sie als ungeprüft. Das Muster tritt zum dritten Mal auf, deshalb geht die
Klasse nach Reviewer-Skill §Pflege zusätzlich an den Architect: Ist die Kategorie richtig, fehlt ein Eintrag im
Briefing des Implementers, gibt es einen Prüfer?

### F-2 — MEDIUM: Der Proxy beobachtet nicht alle Objekte, die eine `SQLException` aus der Datenhaltung tragen

- **quelle:** Reviewer-Skill, MEDIUM „Wächter-Rand“ und „Kommentar sagt mehr als der Code“ (AGENTS.md §3.7);
  SPEC-441 Nr. 2 a)
- **pfad:** `PostgresUnitOfWork.kt` · „Anweisungen, Ergebnisse und Metadaten, die der Aufruf liefert, werden ebenso
  beobachtet“ und `else -> result` in `observed` (Commit `0e6eeb207`)
- **befund:** `observed` umhüllt `Statement`, `PreparedStatement`, `CallableStatement`, `ResultSet` und
  `DatabaseMetaData`. Nicht umhüllt sind `ResultSetMetaData` (aus `ResultSet.getMetaData`), `ParameterMetaData`,
  `java.sql.Array`, LOB-Objekte und das Ergebnis von `unwrap`. Ihre `SQLException` setzt keinen Abbruch, und über sie
  erreicht ein Aufruf die Datenbank auch nach dem Abbruch. Der Treiber schlägt bei `getColumnType` und
  `getColumnTypeName` eine nicht zwischengespeicherte OID mit einer Abfrage in derselben Transaktion nach. Diese
  Methoden ruft `instance` in `PostgresStores.kt` auf, `JdbcRecordMetadata` und `JdbcOutboxReadAccess` ebenso. Scheitert
  diese Abfrage (etwa `57014`) und fängt `work` den Fehler, rollt PostgreSQL das `COMMIT` still zurück, und `execute`
  kehrt mit Erfolg zurück. Der KDoc nennt „Metadaten“ allgemein. Der Satz „jede Anweisung über eine schon übergebene
  Verbindung“ gilt allein für die Methoden `execute*`: Abfragen über `DatabaseMetaData` und Nachladen über
  `ResultSet.next` erreichen die Datenbank auch nach dem Abbruch.
- **verifizierbar:** ja — Fake-Verbindung, deren `ResultSetMetaData` wirft; `work` fängt, `execute` schreibt fest
- **klasse:** Wächter erkennt den Gegenstand an einer engeren Form als zugesagt

### F-3 — LOW: Der Test der Bindung an `RecordLocks.page` schreibt vor der Lesung nicht

- **quelle:** SPEC-441 Nr. 9, Absatz nach der Tabelle („fängt das `CONFLICT` in `work` nach einem Schreiben“);
  Satztabelle in §3 („nach einem Schreiben in `work` gefangen“)
- **pfad:** `blf/adapters/driven/blf-persistence-postgresql/src/test/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresRecordQueryTest.kt`
  · `instabile gesperrte Seite bricht die Transaktion ab, auch wenn work das CONFLICT faengt` (Commit `799dc975c`)
- **befund:** Der Fall führt allein die Lesung. Die Datei-Tabelle in §3 hat der Commit `799dc975c` auf „Kein Schreiben
  vor der Lesung“ umgeschrieben; Spezifikation und Satztabelle verlangen weiter ein Schreiben vorher. Eine
  Sicherungslücke folgt daraus nicht, weil das fehlende `commit` der Verbindung auch ein früheres Schreiben ausschließt.
  Fall und Festlegung sagen dennoch Verschiedenes, und die Änderung am Plan steht ohne Entscheidung des Architects.
- **verifizierbar:** nein
- **klasse:** Test der Bindung weicht vom festgelegten Aufbau ab

### F-4 — LOW: `PostgresPolicyDataSource.view` wirft in der abgebrochenen Transaktion nicht

- **quelle:** SPEC-441 Nr. 2 a) („jede weitere Operation, die `tx` nimmt (… `PolicyDataSource.view` …), [wirft]“)
- **pfad:** `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresPolicyDataSource.kt`
  · `return View(tx, restricted)`
- **befund:** `view` legt die Sicht an, ohne die Verbindung zu nehmen. Unter PostgreSQL wirft erst die erste Lesung der
  Sicht, im Double schon `view` (`stand(tx)` über `tx.memory()`). Die Bindungen verhalten sich an der in Nr. 2 a)
  genannten Operation verschieden. Kein Fall prüft `view` nach dem Abbruch. Folgen für die Daten hat das nicht, weil die
  Lesung und der Abschluss werfen.
- **verifizierbar:** nein
- **klasse:** Bindungen weichen an einer festgelegten Operation voneinander ab

### F-5 — LOW: Zeile über 120 Zeichen in `src/main`

- **quelle:** Reviewer-Skill, LOW „Kotlin-Zeile über 120 Zeichen“ (bis
  [ADR-0076](../plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) `Accepted`)
- **pfad:** `PostgresUnitOfWork.kt` · „Lesegang bis zum Sicherungspunkt zurückrollt und als `POLICY_UNAVAILABLE` meldet,
  bricht nicht ab (SPEC-388 Nr. 7 e)).“ (Commit `799dc975c`)
- **befund:** Die KDoc-Zeile hat 121 Zeichen.
- **verifizierbar:** nein (kein Gate hält die Grenze)
- **klasse:** Kotlin-Zeile über 120 Zeichen

### F-6 — INFO: In `withinPolicyBudget` setzt allein die Art der Ausnahme den Abbruch

- **quelle:** SPEC-441 Nr. 2 a)
- **pfad:** `PostgresUnitOfWork.kt` · `return policyBudget?.statements ?: observed`
- **befund:** Unter dem Budget laufen Anweisungen über die Verbindung von `PostgresPolicyBudget`, nicht über den
  Proxy. Übersetzt ein Speicher dort eine `SQLException` in eine `StoreViolation` oder `RecordViolation`, rollt das
  Budget auf den Sicherungspunkt zurück und wirft weiter, ohne Abbruch. Heute liest unter dem Budget allein die
  Policy-Sicht, und ihre Lesepfade übersetzen nicht. Für Implementer und Architect.
- **verifizierbar:** nein
- **klasse:** —

### F-7 — INFO: Fall (a) der Frist kann auf einem langsamen Rechner am Budget statt an `57014` enden

- **quelle:** Reviewer-Skill §Prüfungen (nebenläufiger Fall mit begrenzter Frist); SPEC-388 Nr. 7 e)
- **pfad:** `blf/adapters/driven/blf-persistence-postgresql/src/integration/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PolicyFristIntegrationTest.kt`
  · `const val FRIST_MILLIS = 500L`
- **befund:** Die Sperre steht vor dem Lesen, ein Wettlauf entsteht nicht. Ist die Frist vor der ersten
  Leseanweisung abgelaufen, meldet `beforeRead` `POLICY_UNAVAILABLE`, ohne dass ein `57014` entsteht. Der Fall bleibt
  grün, prüft dann aber den Weg der Klasse `57` nicht. `SOLID-ZEIT-01` gilt für `src/integration` nicht. Kein Befund.
- **verifizierbar:** nein
- **klasse:** —

### F-8 — INFO: Kosten des Proxys ohne Messung; keine Regel verlangt sie

- **quelle:** [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)
- **pfad:** `PostgresUnitOfWork.kt` · `Proxy.newProxyInstance(type.classLoader, arrayOf(type))`
- **befund:** Jeder Aufruf an Verbindung, Anweisung und Ergebnis, darunter jedes `next` und jeder Spaltenzugriff, läuft
  über Reflexion. Die Anforderung misst das Verhältnis zweier Worker und die Dauer bis zum Ziel im Release, nicht je
  Slice. Ein fester Aufschlag je Aufruf verschiebt das Verhältnis kaum. Ein Messbeleg ist nach keiner Regel
  geschuldet. `make skalierungsmessung` zeigt den Aufschlag, falls der Verifier ihn sehen will.
- **verifizierbar:** ja — `make skalierungsmessung` gegen den Stand vor dem Slice
- **klasse:** —

### F-9 — INFO: `SchreibFehler` umhüllt `CallableStatement` falsch; §6 nennt zu wenige Integrationseinheiten

- **quelle:** Maintainability; Plan von slice-557 §6 („berührte Integrationseinheit ist allein die von
  `blf-persistence-postgresql`“)
- **pfad:** `blf/adapters/driven/blf-persistence-postgresql/src/integration/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/SchreibFehler.kt`
  · `is PreparedStatement -> anweisung(PreparedStatement::class.java, ergebnis, verbindung)`
- **befund:** Ruft ein Speicher hinter `SchreibFehler` `prepareCall`, wandelt `observed` das Ergebnis in
  `CallableStatement` und scheitert mit `ClassCastException`. Heute ruft der Satzspeicher `prepareCall` nicht. Der
  Commit `9e41048ab` erneuert zudem die Stempel der Integrationseinheiten von Archiv und Keycloak-Connector. Ihr Eingang
  hat sich also geändert, anders als §6 sagt. Für den Verifier.
- **verifizierbar:** nein
- **klasse:** —

## Negativbefunde

- **Satztabelle, Stelle → Code** (Zähler, Auftragskennung, Folge, `RecordLocks.page`, `MemoryLocks.acquire`, Tresor,
  Frist, intern aufgefangen, Folge des Abbruchs, Ausführungen 1 bis 7): geprüft. Jede Stelle ist in beiden Bindungen
  umgesetzt. `PostgresCounterStore.lock`, `PostgresRecalculationStore` (`checkReplayedJobId`),
  `PostgresRecalculationStands.recordCompletedSequence` und `PostgresRecordStore.find` rufen `tx.aborting`. Im Double
  tun es `MemoryCounterStore.lock`, `MemoryRecalculationStoreJobs.insert`, `MemoryRecalculationStands` und
  `MemoryTransaction.lock`. Die Ausnahme der Frist steht unter F-1.
- **Satztabelle, roter Fall je Stelle:** geprüft. `RecordLocks.page` gefahren (Mutation B rot in beiden JDKs). Zähler,
  Auftragskennung und Folge durchgerechnet: Ohne Abbruch sind `RIGHTS` 1, j3 und o2/X 1 festgeschrieben, rot in
  `PERS-CT-28` beider Bindungen. `MemoryLocks.acquire`: ohne Abbruch d1 festgeschrieben, `MemoryLockAbortTest` rot. Die
  Fortsetzung nach `57014` und `42P01` wird rot, wenn eines davon abbricht (`assertThrows(BlfException)` bzw. das
  zweite Schreiben). Lücken unter F-1.
- **Bestand → Liste** (`TransactionFailed(`, `StoreViolation(`, `RecordViolation(` in `src/main` und `testFixtures`):
  geprüft, ohne weitere Stelle. Jede Verletzung im Double ruft `tx.aborting`, ausgenommen der Tresor. Unter
  PostgreSQL entsteht jede aus einer `SQLException` des Proxys. Kein Fänger einer `SQLException` im Adapter arbeitet
  nach dem Fehler in der Operation weiter. `insertIfAbsent` liefert `false` über `ON CONFLICT DO NOTHING`.
- **Proxy, Bestand der Aufrufe** (`unwrap`, `commit`, `setAutoCommit`, `updateRow`, Caches nach Verbindung): geprüft,
  ohne Befund. Kein Speicher ruft eine dieser Methoden über die übergebene Verbindung. `commit` und `autoCommit` stehen
  allein im Rahmen der `UnitOfWork`, in der Rechtesperre vor dem Snapshot, im Vorrat und im Upgrade.
- **Policy-Budget:** geprüft. `isPolicyReadFailure` meldet `POLICY_UNAVAILABLE` ohne Abbruch, `PostgresPolicyBudget`
  ist unverändert. Ein gescheitertes `recover` wirft `SQLException` oder `TransactionFailed`, und beide setzen den
  Abbruch (SPEC-388 Nr. 7 e), SPEC-441 Nr. 2 a)). Ohne Fall, F-1.
- **Tags gegen Rumpf, KDoc gegen Code** (`PostgresAbortedTransactionTest`, `PostgresRecordQueryTest`,
  `MemoryLockAbortTest`, `PolicyFristIntegrationTest`, `AbortedTransactions`, `RecordStoreAbort`, `SchreibFehler`,
  `ContractWriteFaults`, KDoc von `MemoryTransaction`, `MemoryUnitOfWork`, `PostgresUnitOfWork`): geprüft. Abweichungen
  stehen unter F-2 und F-3. Jeder Test-KDoc nennt, was der Rumpf prüft.
- **Kommentare nach AGENTS.md §3.7:** geprüft, ohne Befund außer F-2. Kein Kommentar beschreibt eine verworfene
  Alternative oder abwesenden Text.
- **§3-Datei-Tabelle gegen Diff:** geprüft, ohne Befund. Jede geänderte Datei steht in einer Zeile, jede Zeile hat
  ihren Diff; `PostgresPseudonymVault` ist wie angekündigt unverändert.
- **Stempel:** geprüft, ohne Befund. `f22144467` und `9e41048ab` ändern allein Stempel mit `PASS`. In der Wegwerfkopie
  übernahm `make test` 43 von 49 Einheiten mit dem eingecheckten Hash. Ein von Hand geschriebener Stempel mit passendem
  Hash ist damit nicht ausgeschlossen (AGENTS.md §3.8, Grenze der Stichprobe).
- **Zeitabhängigkeit:** geprüft. `MemoryLockAbortTest` wartet über `ContractClock` (`awaitUntil`), ohne Wanduhr der
  Zone; `holder.join` fällt nicht unter `SOLID-ZEIT-01`. Zu `PolicyFristIntegrationTest` F-7.
- **Suppression, `git mv`, Host-Toolchain:** geprüft, ohne Befund.
- **Decken-Regel:** nicht Gegenstand; der Spec-Diff ist im Spec-Review geprüft.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 3 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall (drittes Auftreten) · Wächter erkennt den Gegenstand an
einer engeren Form als zugesagt · Test der Bindung weicht vom festgelegten Aufbau ab · Bindungen weichen an einer
festgelegten Operation voneinander ab · Kotlin-Zeile über 120 Zeichen

## Verdikt

**Merge-blockierend:** ja, bis F-1 und F-2 geschlossen sind. Beide sind Lücken an Fällen und Kommentaren, die sich im
selben Slice schließen. Kein Befund widerspricht Lastenheft oder ADR.

**Übergabe:** F-1, F-2 und F-5 gehen an den Implementer. Die Klasse von F-1 geht nach Skill §Pflege zusätzlich an den
Architect. F-3 und F-4 gehen an den Architect, weil Spezifikation und Satztabelle den Aufbau festlegen. F-6 bis F-9
sind Hinweise, F-9 für den Verifier. Nach der Korrektur prüft eine Nachschau allein F-1 und F-2. Der Report ersetzt
keine Verifikation.

---

## Nachschau — 2026-12-19

**Gegenstand:** Commits `2eb474c8e` (Code und Fälle zu F-1 bis F-5 und F-9), `560076865` (Stempel), `382272ef0`
(Plan §3 und §6, Aufteilung der gestellten Verbindung), `5505d084a` (Stempel) auf dem Zweig `slice-557` (nicht auf
`main`). Geprüft sind allein F-1 und F-2 sowie neue Lücken derselben Klassen. Gelesen: die Mutationsprotokolle R1 bis
R9 des Implementers (je `make test`, je ein roter Fall in `blf-persistence-postgresql`). Gefahren: ein gezielter Lauf
`make test` in einer Wegwerfkopie des Stands `5505d084a` unter `systemd-run` (`MemoryMax=8G`) mit einer Mutation,
danach entfernt (siehe N-1). d-check am Stand dieses Berichts: 0 Befunde.

### Ausgang je Finding

- **F-1 (Abbruchstellen ohne Fall): behoben.** `PostgresAbortedTransactionTest` hat je Auslöser einen Fall. Das sind
  die Verbindung, jede Art von Anweisung, Ergebnis, `ResultSetMetaData`, `ParameterMetaData`, `DatabaseMetaData`,
  Array, LOB und ein über `unwrap` geliefertes Objekt. Die Sperre nach dem Abbruch ist je Methode geprüft, ebenso der
  Lesegang der Policy mit `40001` und gescheitertem Rückrollen (`TransactionFailed`) gegenüber `57014`
  (`POLICY_UNAVAILABLE`, danach `commit`). R1 und R2 (Zweige in `withinPolicyBudget`), R3 (Merker), R4 (Sperre),
  R5 (Beobachtung der Ergebnisse) und R8 (`view`) sind rot. Die Mutationstabelle steht in §3. Die Stellen der
  Integrationseinheit dort sind nicht nachgefahren.
- **F-2 (Proxy unvollständig): behoben.** `observed` umhüllt jedes Ergebnis mit seinen Schnittstellen aus `java.sql`,
  ohne `Wrapper` (`SQL_INTERFACES`). Das umfasst auch Ergebnisse von `unwrap` und `getObject`. Beobachtete Argumente
  erreichen das Ziel ausgepackt (R7 rot), und `unwrap` auf einen Typ außerhalb von `java.sql` ist abgewiesen (R6 rot).
  Der KDoc nennt jetzt dieselbe Menge wie der Code. Er sagt nicht mehr, dass das Schließen die Verbindung nicht
  erreicht.

### Gefragte Punkte

- **`close`, `isClosed` und `free` laufen durch — entspricht SPEC-441 Nr. 2 a).** Die Regel gilt für Operationen, die
  `tx` nehmen: Speicher, `RecordStore`, Tresor, `PolicyDataSource.view` und Verträge in der Transaktion des Aufrufers.
  Jede davon wirft weiterhin vor der Datenhaltung, über `connectionFor` bzw. `requireOpen` in `view`. Das Freigeben
  eines JDBC-Objekts ist keine solche Operation. `use` in den Speichern schließt auch nach dem Abbruch, und der
  ursprüngliche Fehler bleibt dabei erhalten. Freigeben kann den Server erreichen: `ResultSet.close` eines Cursors
  schließt das Portal, `Blob.free` schließt das Large Object, `Connection.close` die Verbindung. Keine dieser Aufrufe
  schreibt etwas fest, und den Commit verhindert `requireOpen` in `execute`. Kein Befund.
- **Abweisen von `unwrap` bricht keinen Bestandsweg.** `git grep` über `*.kt` und `*.java` findet `unwrap`,
  `isWrapperFor`, `PGConnection`, `PGStatement`, `PgResultSet` und `org.postgresql` allein in `PostgresUnitOfWork` und
  dessen Test. Kein Speicher castet ein JDBC-Objekt auf eine Treiberklasse. `serverField` liest die Servermeldung an der
  Ausnahme, die unverändert weitergeht. Werte aus `getObject` ohne Schnittstelle aus `java.sql` (etwa `PGobject`)
  bleiben roh. Die Verhaltensänderung trifft allein künftigen Code und ist im KDoc genannt. Kein Befund.

### Neue Findings

#### N-1 — LOW: Das Durchlaufen des Schließens nach dem Abbruch hat keinen roten Fall — viertes Auftreten der Klasse

- **quelle:** Reviewer-Skill, MEDIUM „Tragende Stelle ohne Fall“ und „Kommentar sagt mehr als der Code“ (Test-KDoc);
  wegen des schwachen Versagens als LOW geführt
- **pfad:** `blf/adapters/driven/blf-persistence-postgresql/src/test/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresAbortedTransactionTest.kt`
  · `assertEquals(listOf("ResultSet.close", "Statement.close", "Array.free"), reached)` (Commit `2eb474c8e`)
- **befund:** Der KDoc sagt „allein das Schließen und Freigeben läuft durch“. Die Prüfung dazu steht in `work` nach
  `rows.close()`. Gefahren: Mit `RELEASING = setOf<String>()` wirft schon `rows.close()` eine
  `IllegalStateException`. Sie verlässt `work`, und das äußere `assertThrows<IllegalStateException>` ist erfüllt.
  `events` ist `rollback`, und die Zeile mit `reached` läuft nie. `make test` bleibt grün, für beide JDKs. Die
  Mutationstabelle in §3 führt die Stelle nicht. Versagen: Wird das Schließen nach dem Abbruch gesperrt, schließt
  kein Speicher mehr seine Anweisungen. Vorbereitete Anweisungen bleiben dann auf der Verbindung des Vorrats liegen,
  bis der Treiber sie bereinigt. Ein Datenfehler folgt daraus nicht.
- **verifizierbar:** ja — die Mutation oben, `make test` (gefahren, grün)
- **klasse:** Tragende Stelle ohne Fall — **viertes Auftreten in diesem Slice** (F-2 und N-2 des Spec-Reviews, F-1
  dieses Berichts)

Die Klasse tritt auch in der Nachschau wieder auf. Verlangt ist weiter ihre vollständige Abdeckung: Jede Zeile der
Mutationstabelle in §3 und jede Zusage eines Test-KDoc braucht einen Fall, dessen Prüfung unter der Mutation erreicht
wird. Bei vier Auftreten in einem Slice greift Reviewer-Skill §Pflege: Die Klasse geht an den Architect, mit der Frage,
ob ein Eintrag im Briefing des Implementers oder ein Prüfer der Mutationstabelle sie verhindert.

Weitere Lücken der Klassen von F-1 und F-2 sind nicht gefunden. Gelesen sind dafür: das Auspacken allein auf oberster
Ebene der Argumente (kein Bestandsaufruf reicht ein beobachtetes Objekt verschachtelt weiter), die Ausnahme der
Methoden von `Object` und die Verbindung des Policy-Budgets, die weiter unbeobachtet ist (F-6, Hinweis).

### Summary der Nachschau

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 (N-1) |
| INFO | 0 |

F-1 und F-2 sind behoben.

**Verdikt der Nachschau:** nicht blockierend. N-1 geht an den Implementer, die Klasse an den Architect. Nach dieser
einen Nachschau wird nichts mehr korrigiert; N-1 lässt sich im selben Slice schließen oder bleibt in diesem Bericht.

# Review-Report: slice-114, Nachschau — 2026-12-03

**Review-Art:** Code, Nachschau zum Bericht [`2026-12-03-slice-114.md`](2026-12-03-slice-114.md) — gegen Plan,
Spezifikation, Entscheidungen des Architect und Hard Rules. Geprüft ist allein die Behebung von F-1 bis F-9; die DoD ist
nicht geprüft (Verifikation), und es ist kein neuer voller Review.

**Vorbehalt:** Reviewer hat nicht gebaut. slice-114 hat der Bauer (open-iam-w3) gebaut; die Rücknahme von F-1 und die
Fälle folgen den Entscheidungen des Architect (open-iam-w1) zu F-1, F-3, F-5 und F-9. Keine Einschätzung des Bauers ist
ungeprüft übernommen: Von der Tabelle in §3 habe ich neun Zeilen nachgefahren (R-4, R-4b, R-1, R-21, R-3, R-3b, R-25,
R-26, R-30) und vier mit dem neuen Entzugsfall (M13 bis M16), dazu 14 eigene Mutationen an Stellen ohne Zeile. `make
gates`, die drei Durchstiche und alles, was PostgreSQL oder Keycloak braucht, habe ich nicht gefahren (kein Docker, die
Läufe hält die Verifikation, [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)); die
Liste steht am Ende. Die Hash-Angabe `fd1af9a` aus dem Auftrag und aus §3 löst im Repo nicht auf (N-1); den Vergleich
von Accounts.kt habe ich gegen den Vorgänger des Reviews (`bcaa00dc`) und gegen `f2e3e434~1` geführt, beide gleich.

**Gegenstand:** Commits `f2e3e434` (Fälle und Korrekturen), `489bfc6b` (Plan §3), `92598f01` (Stempel), `743a9dd5`
(Rücknahme von F-1, Code), `fd2150ad` (Stempel); Stand `22a161e1` auf `origin/main`, Arbeitsbaum `open-iam-rv114c`,
detached, geändert ist allein dieser Bericht.

**Skill:** `.harness/skills/reviewer.md` Version 9 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Eingangs-Kontext:** Slice-Plan slice-114 (§1, §3, §6); der Bericht oben;
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) k); `SPEC-365` Nr. 3, `SPEC-253` Nr. 10, `SPEC-340`,
`SPEC-341`, `SPEC-348`, `SPEC-441` Nr. 4 e), `SPEC-450`; die Zeilen `wave-005-iam` und `wave-003-persistenz` der
Roadmap; AGENTS.md §3.7, §3.8, §4; Entscheidungen des Architect zu F-1, F-3, F-5, F-9 (Auftrag).

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 0 | 3 | 4 |

## Stand der behobenen Findings

| Finding | Urteil | Beleg |
|---|---|---|
| F-1 Zweig des vorhandenen `account` | **behoben** (Rücknahme) | Diff `Accounts.kt` allein KDoc; R-4, R-4b rot |
| F-2 Träger der Grenze | **behoben** | Roadmap-Zeile `wave-005-iam` trägt den Wortlaut (unten) |
| F-3 `permissions` und `MAX_ASSIGNMENTS` beim Entzug | **behoben** (fail-closed, benannt) | zwei Fälle; N-4 |
| F-4 Fangen auf `VERIFIED` beschränkt | **behoben** | R-1 rot (1), R-21 rot (2) |
| F-5 `after?` und Obergrenze | **behoben** (Grenze mit Trigger, Träger) | `byTarget`-KDoc; Roadmap |
| F-6 Log von `verifiedNotWritten` | **behoben** | N1, N2, N3, R-3, R-3b je rot (2) |
| F-7 Zeile von `make durchstich-keycloak` | **behoben** | `Mandant` steht in der Zeile (199 Zeichen) |
| F-8 Lease und Version | **behoben** | R-25, R-26 je rot (1) |
| F-9 Ordnung der Kennung | **behoben am Doppel**; PostgreSQL nicht gefahren | R-30, N18, N19 rot; N-2 |

## Findings

### N-1. LOW — `fd1af9a` in §3 löst nicht auf; die Kopfzeile der Mutationstabelle trägt Zahlen eines früheren Stands

- `kategorie`: LOW (Skill „Commit löst auf `main` nicht auf“; AGENTS.md §3.7, „ein auflösbares Feld“)
- `quelle`: Maintainability; Plan §3 „Mutationen“
- `pfad`: Plan slice-114 §3 · „liefen auf `fd1af9a` (R-32 gegen PostgreSQL mit `make durchstich`)“
- `befund`: `git cat-file -t fd1af9a` meldet „Not a valid object name“; der Hash lag auf dem Zweig des Bauers und ist
  nach dem Rebase und der Rücknahme (`743a9dd5`) kein Stand von `main`. Dieselbe Zeile nennt „Provisionierung 182,
  Durchstich 34 bzw. 13“; der Stand `22a161e1` trägt 189 Fälle (gefahren) und mit dem Fall zur Ordnung 35 im
  Durchstich. M13 steht mit 1 rotem Fall, ist jetzt 2 (der Fall zum Entzug wird ebenfalls rot). Die Zeilen ab R-4,
  die ich nachgefahren habe, stimmen mit den Zahlen der Tabelle überein; stale ist die Beschriftung, nicht das
  Ergebnis.
- `verifizierbar`: ja (`git cat-file`)
- `klasse`: Anker auf nicht aufgelösten Commit

### N-2. LOW — Doppel der Ordnung: `byTarget` und das Doppel in `RecordIdentityDirectoryTest` ohne Fall

- `kategorie`: LOW (`SPEC-441` Nr. 4 e): „jeder Speicher und jedes Testdoppel hält diese Ordnung“; Skill „Tragende
  Stelle ohne Fall“ liegt hier nicht vor, weil §3 die Ordnung allein für `bySource` zusagt)
- `quelle`: `SPEC-441` Nr. 4 e); Plan §3 „`bySource`“
- `pfad`: `Doubles.kt` · `MemoryRelationStore.byTarget` · `.sortedWith(compareBy(UUID_BYTES) { it.relationId })`;
  `RecordIdentityDirectoryTest.kt` · `private fun unsigned(a: UUID, b: UUID): Int`
- `befund`: Das Doppel `MemoryRelationStore.byTarget` ordnet nach der vorzeichenlosen Bytefolge; die Mutation auf
  `sortedBy { it.relationId }` (N9) bleibt grün (189 Fälle, Exit 0). Das Doppel in `RecordIdentityDirectoryTest` ordnet
  `bySource` ebenso; vorzeichenbehaftet (N10) bleibt grün (6 Fälle). Beides ist die Zeile, die die Spezifikation für
  jedes Testdoppel nennt; ein Fall mit gesetztem höchsten Bit trägt allein `bySource` des Doppels der Provisionierung
  (R-30, N18, N19 rot). `byTarget` führt keinen Cursor; die Ordnung zeigt sich erst im Seitenschnitt (`limit`) oder
  beim Blättern. In PostgreSQL ist `byTarget` `ORDER BY relation_id` über die Spalte `UUID`, also bytefolgenrichtig,
  ohne Fall dazu.
- `verifizierbar`: ja (N9, N10)
- `klasse`: Zusage für jedes Doppel, Fall für eines

### N-3. LOW — Grenze (a) steht nicht in §6; der Trigger trägt an drei Stellen verschiedene Worte

- `kategorie`: LOW (DoD „Jedes Risiko aus §6 trägt einen Ausgang“; Entscheidung des Architect zu F-1: zwei Grenzen mit
  Trigger und Träger)
- `quelle`: Maintainability; Plan §3 „`account` mit fremder `external_id` (F-14)“, §6 zweiter Punkt, §2 Punkt (2)
- `pfad`: Plan slice-114 §6 · „das Ändern von `external_id` bei einem verwalteten Paar bleibt bis zu diesem Trigger
  offen“
- `befund`: §3 und das KDoc von `Accounts` nennen beide Grenzen: (a) die Umbenennung bei vorhandenem `account` legt ein
  zweites Zielobjekt an, das erste bleibt aktiv; (b) ein geänderter `external_id` bei einem verwalteten Paar wird
  befolgt. §6 nennt nur (b). Der Trigger lautet in §3 „ein Weg kann `account` schreiben, `MANAGED_TYPE_WRITE_REJECTED`
  ist gebaut“, in §2 und §6 „`MANAGED_TYPE_WRITE_REJECTED` gebaut“ und in der Roadmap-Zeile `wave-005-iam` „solange ein
  Weg `account` schreiben kann“. Wird ein Schreibweg freigegeben, ohne dass der Schutz gebaut ist, löst allein die
  Fassung des Architect und der Roadmap aus; die Roadmap überlebt die Closure, §6 nicht. Das Verhalten (a) ist durch
  den Fall gepinnt (R-4, R-4b rot) und die Roadmap trägt den Eigentumsnachweis bei vorhandenem `account` beim Namen,
  deshalb LOW.
- `verifizierbar`: ja (Lesen)
- `klasse`: benannte Grenze nicht an jeder Stelle geführt

### N-4. INFO — F-3 trägt den Trigger „ein Betreiber meldet einen blockierten Entzug“ allein in §6

Die Entscheidung des Architect (fail-closed zulässig, Grenze im KDoc und §6 mit Trigger, kein Slice) ist gebaut: Zwei
Fälle (`ein defektes permissions einer anderen zugewiesenen Rolle blockiert auch den Entzug`, `ab MAX_ASSIGNMENTS
Zuweisungen scheitert auch der Entzug einer einzelnen`); M13, M14, M16 je 2 rot, M15 1 rot, N7 (Nicht-Text-Element
ausgefiltert) und N8 (Lesegrenze `MAX - 1`) je rot. Die KDoc von `entitlements` und `permissions` nennt die Grenze,
den Trigger nennt sie nicht. Nach der Closure steht er nirgends mehr; ein Träger in der Roadmap oder `open/` ist
nach der Entscheidung nicht vorgesehen. Hinweis, keine Aktion erwartet.

### N-5. INFO — Wortlaut, der gelesen werden muss

- Plan §1 und §2 sagen „mehr als `MAX_ASSIGNMENTS` Zuweisungen“, §3 und der Code „ab“ (`check(size < MAX)`, ab 1000
  scheitert es; der Fall `ab MAX_ASSIGNMENTS` bei 1000 hält es). §3 gilt.
- KDoc von `KontoEigentumTest`: „Beide Aussagen sind Grenzen“ folgt auf drei Aussagen; gemeint sind die letzten zwei.
  Die erste (kein fremdes Objekt bei einem Paar ohne `everManaged`) ist keine Grenze, sondern gehalten (M11, R-23).
- KDoc von `Accounts.verified` („mit dem Konto wird `everManaged` des Paars wahr“) gilt allein bei der Anlage des
  `account`; die KDoc der Klasse sagt es genau. Gelesen als „mit der Anlage des Kontos“ stimmt der Satz.
- DoD (2) nennt als zweiten Zweig die kleinste Minderung („Fund über `EXTERNAL_ID` nur mit `account_of` und
  Kennzeichen“), die §3 unter „Benannt statt gebaut“ führt. Der Zweig greift nur, wo der Fall rot zeigt, und der
  dritte Satz derselben Zeile trägt den Weg, den der Slice geht (benannte Grenze mit Trigger in §6 und im Fall). Ich
  habe ihn nicht als Treffer der Regel „DoD sagt zu, was benannt ist“ gewertet; die Verifikation liest die Zeile.

### N-6. INFO — Vorhandene Stelle ohne Fall außerhalb der Behebung

`OrderProcessor.store`: `if (stored && next.state == OrderState.VERIFIED) accounts.verified(tx, next)`. Ohne `stored &&`
(N17) bleibt der Lauf grün (189 Fälle, Exit 0): Scheitert der Compare-and-Set mit `false`, schreibt die Transaktion
trotzdem `account`, `account_of` und `everManaged`. Die Zeile liegt nicht im Diff der Behebung; sie stammt aus
slice-060, dessen §3 sie nicht als Sicherung führt. Ob der Pfad erreichbar ist, habe ich nicht verfolgt. Hinweis an
den Architect, keine Einstufung.

### N-7. INFO — Ablesen der Zeile von `make durchstich-keycloak`

Die Zelle nennt `Mandant` wieder; die Trenner sind „/“ statt „,“, in der Länge 199 Zeichen. `Realm ohne Attribut` steht
unter lauter Einzelwörtern. Der Wortlaut bleibt lesbar; AGENTS.md §4 (Zeile nennt, was das Target fährt) ist erfüllt.

## Antwort auf die Schwerpunkte

| Nr. | Punkt | Urteil |
|---|---|---|
| 1 | F-1 zurückgenommen | Diff `Accounts.kt` gegen `bcaa00dc`: allein KDoc, keine Code-Zeile; `bySource`, `markEverManaged`, `relations.insert` im Zweig `existing == null` |
| 1 | Fall pinnt das heutige Verhalten | rot unter R-4 (`everManaged` im Zweig) und R-4b (`account_of` im Zweig), je 1 Fall; N13 (Eigenschaften vertauscht) rot (2) |
| 1 | KDoc nach §3.7 | `Accounts` und `KontoEigentumTest` sagen, was der Code tut (Indikativ); N-5 listet Mehrdeutigkeit |
| 1 | Roadmap-Zeile gegen Trägertext | Zeile: „Eigentumsnachweis bei einem vorhandenen `account`: `MANAGED_TYPE_WRITE_REJECTED` und ein Fund über `EXTERNAL_ID` nur mit `account_of` und Kennzeichen, solange ein Weg `account` schreiben kann“; gleich dem Text in §3 bis auf „einem“; Grenze (a) nicht beim Namen (N-3) |
| 2 | F-3 | Beide Fälle da, Grenze im KDoc, Trigger in §6 (N-4) |
| 3 | F-4 | R-1 und R-21 rot |
| 3 | F-6, Logger als Parameter | 9 Parameter, `log` mit Standardwert, die Komposition ruft mit sechs; `make solid-check`: 7 Befunde, 0 FAIL, wie vor dem Slice; `SPEC-178` bis `SPEC-181` führen keine Grenze für Parameter. Fälle: Stufe (N1), Auftrag (N2), Mandant (N3), Ausnahme (R-3b), Ausfall des Aufrufs (R-3) je rot |
| 3 | F-7 | Zeile nennt `Mandant` (N-7) |
| 3 | F-8 | `leaseUntil` (R-25) und `version` (R-26) je 1 rot; N5 (`nextRunAt = now`) und N6 (Zustand `RETRYABLE`) je 6 rot |
| 3 | F-9 | Doppel: R-30 (vorzeichenbehaftet), N18 (Filter), N19 (Sortierung) je 1 rot. `PostgresStores.bySource`: `WHERE … AND relation_id > ? ORDER BY relation_id LIMIT ?` über eine Spalte `UUID`, bytefolgenrichtig; der Fall `bySource ordnet die Kennung als vorzeichenlose Bytefolge, auch mit gesetztem höchsten Bit` erwartet `1, MAX, MIN, -1` und die Seiten 2/2/1 (gelesen: stimmt); **er läuft nur unter `make durchstich`, den ich nicht gefahren habe** |
| 4 | Mutationen | 27 Läufe, 24 rot, 3 grün (N9, N10, N17); 14 an Stellen ohne Zeile in §3 (Anlage) |
| 5 | Hard Rules | kein `@Suppress`/`@SuppressWarnings`/`noqa` im Diff; `tools/repo/solid/ausnahmen.txt` unverändert; `make stempel-check`: 28 von 30 Einheiten übernommen, Stichprobe PASS, nur von `make gates` geschrieben (nur `stempel/` in `92598f01`, `fd2150ad`); Messages mit [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) bzw. [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), keine `SPEC-`/`ARC-`; DoD gegen „benannt statt gebaut“: N-5 |

## Geprüft, ohne Befund

- `iam/application/open-iam-provisioning/src/main` (`Accounts`, `OrderProcessor.store`/`verifiedNotWritten`,
  `OrderStateMachine.unreadable`, `DesiredStateRecorder`): Der Zweig `existing != null` setzt nichts, der KDoc nennt
  genau das; `store` fängt jede `RuntimeException` außer `TransactionFailed` allein bei `VERIFIED`; das Log trägt
  Stufe, Auftrag, Mandant, Klasse und die Ausnahme selbst; `entitlements` liest mit `limit` = `MAX` und bricht ab `MAX`.
- `blf/ports/blf-api/…/Persistence.kt`: KDoc von `byTarget` nennt Grenze, Auflösung und Träger (`wave-003-persistenz`
  der Roadmap trägt „`byTarget` mit `after?`, sobald ein Aufrufer blättert“); KDoc von `bySource` nennt die Ordnung
  nach `SPEC-441` Nr. 4 e); `SPEC-441` Nr. 4 e) steht in der Spezifikation (Ordnung und Bedeutung von `after`).
- Kommentare der Diff auf „wäre/würde/bliebe/sonst/früher/vorher/zuvor/bisher/heute“ durchsucht: kein Treffer; die zwei
  Abgrenzungen „nicht `UUID.compareTo`“ (Port und Doppel) schreiben an den, der die Stelle ändert.
- Plan §3: Tabelle der Dateien nennt je geänderte Datei den roten Fall; `Accounts.kt` (KDoc), `KontoEigentumTest`.

## Anlage — Mutationen (selbst gefahren)

Wegwerfkopie von `22a161e1` (`git archive`, nie im Arbeitsbaum), Einstellungen von `tools/repo/gradle.sh` (zwei JDKs
im Gradle-Aufruf, offline, `--dependency-verification strict`, `--no-daemon`, Umgebung gelöscht, `--continue`), Task
`:open-iam-provisioning:test` auf JDK 21 (ohne Mutation: Exit 0, 189 Fälle); `:open-iam-identity:test` 6 Fälle und
`:blf-api:test` 2 Fälle, je Exit 0. Rot heißt Exit 1 des Test-Tasks; die Zahl nennt die roten Fälle.

**Eigene Mutationen an Stellen ohne Zeile in §3 (14):**

| # | Mutation | Ergebnis |
|---|---|---|
| N1 | `verifiedNotWritten` loggt `WARNING` statt `ERROR` | rot, 2 Fälle |
| N2 | Meldung ohne die Kennung des Auftrags | rot, 2 Fälle |
| N3 | Meldung ohne den Mandanten | rot, 2 Fälle |
| N5 | `unreadable`: `nextRunAt = now` | rot, 6 Fälle |
| N6 | `unreadable`: Zustand `RETRYABLE` statt `RECONCILING` | rot, 6 Fälle |
| N7 | `permissions`: Nicht-Text-Elemente ausgefiltert | rot, 1 Fall |
| N8 | `entitlements`: Lesegrenze `MAX - 1` | rot, 2 Fälle |
| N9 | Doppel `byTarget` nach `UUID.compareTo` | **grün** (N-2) |
| N10 | Doppel in `RecordIdentityDirectoryTest` vorzeichenbehaftet | **grün** (N-2) |
| N13 | `Accounts.verified`: Eigenschaften des vorhandenen `account` vor den neuen | rot, 2 Fälle |
| N15 | `verifiedNotWritten`: Fehlerklasse `PERMANENT` | rot, 5 Fälle |
| N17 | `store`: `account` auch bei verlorenem Compare-and-Set | **grün** (N-6) |
| N18 | Doppel `bySource`: Filter von `after` nach `UUID.compareTo` | rot, 1 Fall |
| N19 | Doppel `bySource`: Sortierung nach `UUID.compareTo` | rot, 1 Fall |

**Gegenprobe der Tabelle von §3 (13):**

| # | Mutation | Ergebnis |
|---|---|---|
| R-4 | der Zweig `existing != null` setzt `everManaged` | rot, 1 Fall wie in §3 |
| R-4b | der Zweig `existing != null` legt `account_of` an | rot, 1 Fall wie in §3 |
| R-1 | `store` verschluckt Ausnahmen anderer Übergänge | rot, 1 Fall wie in §3 |
| R-21 | `store` fängt nur `IllegalStateException` | rot, 2 Fälle wie in §3 |
| R-3 | Aufruf des Logs entfällt | rot, 2 Fälle wie in §3 |
| R-3b | Log ohne die Ausnahme | rot, 2 Fälle wie in §3 |
| R-25 | `unreadable`: `leaseUntil` bleibt gesetzt | rot, 1 Fall wie in §3 |
| R-26 | `unreadable`: `version` ohne Zunahme | rot, 1 Fall wie in §3 |
| R-30 | Doppel ordnet vorzeichenbehaftet (`UUID.compareTo`) | rot, 1 Fall wie in §3 |
| M13 | `check` `<` → `<=` | rot, 2 Fälle (§3: 1; der Fall zum Entzug kam dazu, N-1) |
| M14 | `check` entfällt | rot, 2 Fälle wie in §3 |
| M15 | `check` `< MAX - 1` | rot, 1 Fall wie in §3 |
| M16 | `permissions` tolerant | rot, 2 Fälle wie in §3 |

Das sind 27 Läufe: 24 rot, 3 grün (N9, N10, N17), 14 an Stellen ohne Zeile in §3. Nicht nachgefahren: M1 bis M12,
M17 bis M22, R-5, R-32 (PostgreSQL).

**Nicht gefahren, nicht belegt von mir:** `make gates`, `make durchstich` (damit der Fall zur Ordnung gegen PostgreSQL
und R-32), `make durchstich-keycloak`, `make durchstich-ganzer-weg`, `make architecture-check` (a-check braucht
Docker), die Tasks `testJdk25`. Gefahren in der Wegwerfkopie: die drei Test-Tasks oben und `make solid-check`
(7 Befunde, 0 FAIL); im Arbeitsbaum `make stempel-check` und `make docs-check-host`.

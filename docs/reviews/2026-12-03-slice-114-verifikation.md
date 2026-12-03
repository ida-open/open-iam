# Verifikation slice-114: Nacharbeit zu Konto und Sollzustand der Provisionierung — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6)
und die Zusagen von `SPEC-253` Nr. 10, `SPEC-365` Nr. 3, `SPEC-138` Nr. 5, `SPEC-210`, `SPEC-441` Nr. 4 e) mit
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und
[LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), nach dem
[Review](2026-12-03-slice-114.md) (F-1 bis F-10) und der Festlegung des Architect zum Zweig `existing != null`.

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Gebaut hat slice-114 open-iam-w3, das Review hat w2
geschrieben, verifiziert hat w1 (Arbeitsbaum `/Development/open-iam-ver114`, detached). Keine Aussage der
Commit-Nachrichten, des Plans oder des Reviews ist ohne eigenen Lauf oder eigenes Lesen übernommen; was ich nicht
selbst gefahren habe, steht unter „Nicht eigen gefahren“.

**Stand:** `36c790e5` (enthält `fd2150ad`, den Stand der Anfrage). Seitdem ändert `origin/main` (bis `01d65cca`) weder
Code noch Plan von slice-114 (`git diff HEAD origin/main` außerhalb `docs/` und `spec/`: allein
`.claude/commands/implement-slice.md`). Der Arbeitsbaum war nach allen Läufen sauber (`git status` leer), `docker ps -a`
vor und nach den Läufen leer.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Alle drei Liefer-Punkte der DoD sind am Code und an den Fällen bestätigt: elf von elf eigenen Mutationen
rot, `make gates` und die drei Durchstiche Exit 0 auf `36c790e5`, die Fälle halten das Verhalten, das §3 nennt, und
der Zweig `existing != null` steht so im Code, wie der Architect ihn vorgab. Offen sind ein Beleg-Anker, der nicht
auflöst (V-1, MEDIUM), eine DoD-Zeile gegen die Liste „Benannt statt gebaut“ (V-2, LOW) und die Closure.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 1 | 2 | 4 |

## Befunde des Reviews, Stand auf `36c790e5`

| Review | Befund | Stand | bestätigt |
|---|---|---|---|
| F-1 | Zweig `existing != null` setzt `everManaged` nicht, KDoc sagt das Gegenteil | KDoc von `Accounts` sagt, der Zweig setze weder `account_of` noch `everManaged`; `Accounts.verified` setzt beides nur bei `existing == null`; Fall „Grenze bis zum Eigentumsnachweis bei vorhandenem account …“ prüft `external_id`, `everManaged`, `account_of`, zweites Zielobjekt; R-4 (selbst gefahren) rot | ja |
| F-2 | Träger der Grenze löst nicht auf | Roadmap-Zeile `wave-005-iam` nennt `MANAGED_TYPE_WRITE_REJECTED`, Fund über `EXTERNAL_ID` nur mit `account_of` und Kennzeichen, Trigger „solange ein Weg `account` schreiben kann“; kein Slice in `open/` (siehe I-2) | ja, als benannte Grenze |
| F-3 | Entzug scheitert an defektem `permissions` einer anderen Rolle und ab `MAX_ASSIGNMENTS` | KDoc von `entitlements` und `permissions` nennen den Entzug; zwei Fälle (`… blockiert auch den Entzug`, `ab MAX_ASSIGNMENTS … Entzug einer einzelnen`); M13 rot (2 Fälle) | ja |
| F-4 | Fangen auf `VERIFIED` beschränkt, kein Fall | Fall „Ausnahme beim Schreiben eines anderen Übergangs … verlässt runDue“, Fälle `IllegalArgumentException`, `ClassCastException`; R-1, R-21 nicht eigen gefahren | Fälle ja, Rot nicht eigen |
| F-5 | `after?`: Typ und Semantik nicht in der Spezifikation | `SPEC-441` Nr. 4 e) legt Ordnung und Bedeutung fest (vorzeichenlose Bytefolge); KDoc von `byTarget` trägt Grenze, Trigger und Träger | ja |
| F-6 | Log von `verifiedNotWritten` ohne Fall | zwei Fälle lesen das Log (Auftrag, Mandant, Ausnahme); R-3, R-3b nicht eigen gefahren | Fälle ja |
| F-7 | Zeile von `make durchstich-keycloak` nennt den Mandanten nicht | `harness/README.md` §Sensors nennt „… Pflichtrolle/Mandant/Dienstkonto“ und den Realm ohne Attribut | ja |
| F-9 | Doppel ordnet vorzeichenbehaftet | Doppel (`UUID_BYTES`) und `RecordIdentityDirectoryTest` ordnen vorzeichenlos; Fälle mit gesetztem höchsten Bit am Doppel und gegen PostgreSQL; R-30 und M20 rot | ja |

## DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; „bestätigt“ ist das Ergebnis dieser Prüfung. Kästchen und Closure setze
ich nicht.

| Nr. | Zusage | Beleg (selbst gelesen oder gefahren) | bestätigt |
|---|---|---|---|
| (1) F-8 | nicht lesbarer Istzustand im Fenster zählt als lesende Wiederholung, Fall unter N-10 rot | `OrderStateMachine.mismatch`: `readable && …` nur im ersten Zweig, sonst `unreadable` (`readRetries` + 1, Wartezeit aus `Retry-After`, nach `MAX_READ_RETRIES` `RETRIES_EXHAUSTED`); zwei Fälle; M1 (= N-10) rot, M3 rot (3 Fälle) | ja |
| (1) F-11 | andere Ausnahme als `TransactionFailed` beim Schreiben des Kontos: fangen und zählen oder Grenze im KDoc | `OrderProcessor.store` fängt `RuntimeException` bei `VERIFIED`, `verifiedNotWritten` schreibt `readFailed(RETRYABLE)` und loggt; `TransactionFailed` bleibt verlorene Lease (Grenze, KDoc, Fall); M5 rot (5 Fälle) | ja |
| (1) F-12 | überholter Lauf: höchstens ein Nachweis ohne Objekt, kein fremdes Objekt verwaltet | `recordCreation` ohne Lease-Prüfung, KDoc nennt die Grenze; zwei Fälle (Nachweis ohne Objekt, fremdes Objekt `SCOPE_VIOLATION`); M8 bis M10 nicht eigen gefahren | Fälle ja |
| (1) F-15 | `permissions`-Text ohne JSON-Array und mehr als `MAX_ASSIGNMENTS` Zuweisungen scheitern, nichts abgeschnitten | fünf Formen (`kein json`, `{}`, `null`, `[1]`, Array mit Nicht-Text) und Grenzfälle 999 gelingt, 1000 scheitert; `check(roles.size < MAX_ASSIGNMENTS)`; M13 rot | ja |
| (1) N-4 | `pending`/`outstanding` ein Maß oder Grenze im KDoc | KDoc von `Revocations.pending` nennt die Grenze, zwei Fälle; M17 rot (2 Fälle) | ja |
| (1) | je Fall eine Mutation, rot, mit Stand und Commit auf dem Hauptzweig | Tabelle §3 nennt `c284ac5`, `81abc89` (beide auf `origin/main`) und `fd1af9a` (löst nicht auf) | teilweise (V-1) |
| (2) F-14 | Fall gegen die Positivliste: `account` mit fremder `external_id` ohne verwaltetes Paar wird nicht verwaltet | `Accounts.externalId` liefert nur bei `everManaged`; Fall „ein account ohne verwaltetes Paar …“ und Fall mit `SCOPE_VIOLATION`; M11 rot (3 Fälle) | ja |
| (2) | Vorgabe des Architect: Zweig `existing != null` setzt weder `everManaged` noch `account_of`, der Fall pinnt es | Code: `markEverManaged` und `account_of` allein im Zweig `existing == null`; im Zweig `else if` allein `objects.update`; der Fall prüft `external_id` = eigene Kennung, `everManaged` falsch, kein `account_of`, zweites Zielobjekt nach Umbenennung; R4 (`markEverManaged` im Zweig) rot, 1 Fall | ja |
| (2) | benannte Grenze mit Trigger in §6 und im Fall | §6 (zweiter Punkt) und Fall `Grenze bis MANAGED_TYPE_WRITE_REJECTED gebaut ist …`; Trigger in Roadmap-Zeile `wave-005-iam` | ja |
| (2) | „kleinste Minderung (Fund über `EXTERNAL_ID` nur mit `account_of` und Kennzeichen)“ | gebaut ist `everManaged`, nicht diese Form; §3 führt sie unter „Benannt statt gebaut“ | siehe V-2 |
| (3) | Fall gegen Keycloak mit Realm ohne `openiam_owner`: `QUARANTINED`, `TARGET_DEFINITION_MISSING` | Fall in `KeycloakDurchstichTest`; `make durchstich-keycloak` Exit 0 (13 Fälle); M21 (`markerMissing` nie wahr) rot | ja |
| (3) | `bySource` führt `after?`, Fall hält das Blättern (Port, Doppel, PostgreSQL) unter Mutation | Port-Signatur mit `after: UUID?`, `PostgresRelationStore.bySource` mit `relation_id > ?`; Doppel und PostgreSQL halten Cursor exklusiv, aufsteigend, vorzeichenlos; M18, R30 und M20 (PostgreSQL) rot | ja |
| — | Produktcode ändert sich nur, wo ein Fall rot zeigte; §3 nennt den roten Fall je Datei | Produktdateien im Diff: `OrderStateMachine`, `OrderProcessor` (`log`, `store`), `Accounts`, Port und `PostgresStores`, `RecordIdentityDirectory`; `DesiredStateRecorder` und `Revocations` allein KDoc; §3 führt je Zeile den Fall | ja |
| — | `make gates` grün | Exit 0 | ja |
| — | drei Durchstiche je Exit 0 auf dem Stand ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)) | siehe Läufe | ja |
| — | Review durchgeführt, Report liegt vor | `docs/reviews/2026-12-03-slice-114.md` liegt (siehe I-3) | ja |
| — | Closure-Notiz mit Lerneintrag; Ausgänge der Risiken aus §6 | §7 und §6 tragen „offen bis zur Closure“ / „bei Closure“ | nein (offen) |

## Plan gegen Code

- §3 Dateiliste gegen den Diff (`e6e36aa5~1..HEAD`, nur slice-114-Commits ausgewertet; die Dateien von slice-083
  im selben Bereich — `KeycloakTarget.kt`, `RevocationCheck.kt`, `Der.kt`, `TestPki.kt` — gehören nicht zu diesem
  Slice): jede Produktdatei steht im Plan, keine zusätzliche. `MANAGED_TYPE_WRITE_REJECTED` ist nicht gebaut
  (`grep`: allein KDoc und Fallname).
- „Ausdrücklich NICHT“ (§1): `byTarget` bleibt ohne Cursor und führt Grenze, Trigger und Träger im KDoc; F-3, F-4, V-1
  bis V-5 von slice-060, `matchValue`, `Retry-After`, Migration unberührt. Die Änderung der Zeile von
  `make durchstich-keycloak` zieht im selben Slice nach (`AGENTS.md` §4).
- „Benannt statt gebaut“ (§3) gegen die DoD: DoD (2) nennt in Klammern als kleinste Minderung, was die Liste als nicht
  gebaut führt (V-2). Die übrigen Zeilen sagen nichts zu, was die Liste ausschließt.
- Vorgänger-Grenzen: die Grenzen von slice-113 und slice-116 (N-1, Lease nach `apply`) sagt keine DoD-Zeile zu.

## Mutationen

Eigene Wegwerfkopie (`git clone` des Stands, `git checkout --detach 36c790e5`, nie der Arbeitsbaum), je
`bash tools/repo/gradle.sh test` (beide JDKs); Basis ohne Mutation Exit 0. Rot heißt Gradle-Exit 1 mit roten Fällen im
Modul `open-iam-provisioning`, null `e:`-Zeilen. M20 und M21 fuhren mit `make durchstich` bzw.
`make durchstich-keycloak` gegen PostgreSQL und Keycloak.

| # | Mutation | rot? | Fälle (eindeutig, beide JDKs gleich) |
|---|---|---|---|
| M1 (N-10) | `mismatch` ohne `readable &&` im Fensterzweig | ja | 2 (beide Fälle zu F-8) |
| M3 | der nicht lesbare Istzustand zählt nicht (`readRetries` bleibt) | ja | 3 |
| M5 | `store` fängt die Ausnahme nicht | ja | 5 (zwei zu F-11, `IllegalArgumentException`, `ClassCastException`, `KontoTest`) |
| M11 | Fund über `EXTERNAL_ID` ohne Prüfung des Paars | ja | 3 |
| M13 | `check` `<` → `<=` | ja | 2 (Meldung, Entzug) |
| M17 | `pending` zählt `ATTRIBUTE` | ja | 2 |
| M18 | Doppel von `bySource` ignoriert `after` | ja | 4 |
| R30 | Doppel ordnet vorzeichenbehaftet | ja | 1 (Fall mit gesetztem höchsten Bit) |
| R4 | Zweig `existing != null` setzt `everManaged` | ja | 1 (Grenze bei vorhandenem `account`) |
| M20 | PostgreSQL nimmt den Cursor mit (`>=`) | ja | 2 (beide `bySource`-Fälle, `make durchstich` Exit 2, 35 Fälle, 2 rot) |
| M21 | `markerMissing` nie wahr (Prüfung des fehlenden Kennzeichens entfällt) | ja | 1 (Fall zum zweiten Realm, `make durchstich-keycloak` Exit 2, 13 Fälle) |

Elf von elf rot. Die Zahlen von M1, M3, M17, R30, R4 decken sich mit §3; M5 (3), M11 (2), M13 (1) und M18 (3) stehen
in §3 niedriger, weil die Tabelle den Stand `c284ac5` bzw. `81abc89` führt und später Fälle hinzukamen (I-1). Beim
ersten Lauf lag meine Kopie als `git archive` ohne Git-Verzeichnis; `stempelPlan` scheiterte schon ohne Mutation, die
Läufe zählen nicht.

## Läufe

| Lauf | Exit | Dauer |
|---|---|---|
| `docker ps -a` vorher | leer | — |
| `make gates` | 0 | 61 s |
| `make durchstich` | 0 | 21 s |
| `make durchstich-keycloak` | 0 | 44 s |
| `make durchstich-ganzer-weg` | 0 | 44 s |
| `docker ps -a` nachher | leer | — |

Die Läufe liefen seriell auf `36c790e5`; die Testberichte zeigen `durchstichTest` 35 Fälle, `keycloakTest` 13,
`ganzerWegTest` 1, je 0 Fehler und 0 übersprungen. Beleg nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) ist damit erbracht.

## Befunde

**HIGH:** keine.

**MEDIUM**

- **V-1 Ein Beleg-Anker löst nicht auf.** §3 sagt „Die Zeilen ab R-4 liefen auf `fd1af9a`“; der Commit existiert in
  keinem Zweig und nicht im Repo (`git cat-file -t fd1af9a`: ungültiger Objektname, auch im Hauptklon), vermutlich vor
  einem Rebase entstanden. `AGENTS.md` §6 verlangt für einen Beleg mit Commit einen Commit auf dem Hauptzweig oder den
  Vorgänger und die geänderten Dateien, die DoD (1) „Stand und Commit auf dem Hauptzweig“. Betroffen sind R-4, R-4b,
  R-1, R-21, R-3, R-3b, R-25, R-26, R-30, R-32 (Durchstich gegen PostgreSQL). Eigen auf `36c790e5` wiederholt und rot:
  R-4 und R-30 (als R4, R30) sowie das PostgreSQL-Gegenstück M20; nicht wiederholt: R-1, R-3, R-3b, R-4b, R-21, R-25,
  R-26, R-32. Ihre Fälle liegen im Diff. Abhilfe: Anker auf einen Commit des Hauptzweigs setzen (etwa `743a9dd5`) oder
  die Reihe neu fahren.

**LOW**

- **V-2 DoD (2) sagt in Klammern zu, was §3 „Benannt statt gebaut“ nennt.** Die Klammer („der Fund über `EXTERNAL_ID`
  zählt nur mit `account_of` zu einer Identität des Mandanten und dem Kennzeichen des Paars“) beschreibt die kleinste
  Minderung als diese Form; gebaut ist die Prüfung `everManaged`, die Form der Klammer führt §3 unter „Benannt statt
  gebaut“ mit Träger `wave-005-iam`. Die Zeile ist konditional („oder, wo der Fall rot zeigt …“), der Code deckt sich
  mit §3; die Klammer verspricht mehr, als die Zeile gebaut hat. Befund an der DoD, nicht am Code.
- **V-3 Die Mutationstabelle in §3 ist keine Tabelle.** Zwischen der Zeile M22 und R-4 steht eine Leerzeile; die Zeilen
  ab R-4 stehen ohne Kopf als Fließtext. Die Aussage bleibt lesbar, die Spalten „rot“ und „Fälle“ sind dort nicht
  zugeordnet.

**INFO**

- **I-1 Zahlen der Tabelle gegen den Stand.** §3 führt je Mutation die Zahl der roten Fälle zum genannten Stand; auf
  `36c790e5` sind es bei M5 fünf (§3: drei), M11 drei (zwei), M13 zwei (eins), M18 vier (drei). Es sind mehr Fälle
  rot, nicht weniger; die Tabelle ist kein Widerspruch zum Stand, wohl aber für einen, der sie zählt.
  `make durchstich` fährt 35 Fälle, §3 nennt 34 (Plan, keine Target-Zeile; `AGENTS.md` §4 trifft sie nicht).
- **I-2 Träger der Grenze ist eine Wellen-Zeile, kein Slice.** F-14 steht als benannte Grenze mit Träger
  `wave-005-iam` und Trigger „solange ein Weg `account` schreiben kann“. Das erfüllt DoD (2) („benannte Grenze mit
  Auflösungs-Trigger“); ein Slice in `open/` führt der Plan nicht (Baseline-Regelwerk `modul-04-adrs.md`, Ausgang
  „offen“). Der Ausgang bei Closure entscheidet, ob die Zeile als Ort genügt.
- **I-3 Das Review liegt vor der Nacharbeit.** Der Report stützt sich auf `4f48fd3`; `f2e3e434`, `489bfc6b`,
  `743a9dd5` und `92598f01` (Zweig des vorhandenen `account` nach Festlegung des Architect, Plan, Stempel) kamen
  danach. Ich habe sie gelesen und gefahren, ein Reviewer hat sie nicht gesehen. Die Frage der Closure ist, ob das
  genügt.
- **I-4 Assertion-Text im Konjunktiv.** `RevocationsTest`: „ein apply könnte ihn nicht senden“. Kein KDoc und keine
  verworfene Alternative, sondern die Eigenschaft von `apply` mit der Vorgabe der Entzüge; ich zähle es nicht als
  Verstoß gegen `AGENTS.md` §3.7. Die übrigen neuen KDocs und Kommentare des Slice (`Accounts`, `OrderProcessor`,
  `OrderStateMachine`, `DesiredStateRecorder`, `Revocations`, `Persistence`, drei Testklassen) stehen im Indikativ
  über den Zustand; kein Konjunktiv über eine verworfene Alternative gefunden.

## Nicht eigen gefahren

- Mutationen aus §3: M2, M4, M6 bis M10, M12, M14 bis M16, M18b, M19, M22, R-1, R-3, R-3b, R-4b, R-21, R-25, R-26,
  R-32 (siehe V-1); ihre Fälle sind gelesen.
- Zeilenlänge: Die Grenze von 120 Zeichen gilt für Markdown (`.d-check.yml`, Modul `linelength`) und hält in
  `make docs-check` (Teil von `make gates`, Exit 0); für die Kotlin-Hauptquellen gibt es keine Grenze, einige
  bestehende Zeilen sind länger als 140 Zeichen und nicht Gegenstand des Slice.
- Die Spezifikation habe ich gegen den Code gelesen (`SPEC-441` Nr. 4 e) nach `after`), nicht gegen das Lastenheft
  neu bewertet; die Spec-Commits zwischen Review und Stand sind nicht auf Slice- oder ADR-Verweise gelesen.
- Der Fall zum zweiten Realm im Betrieb eines Kunden, `byTarget` mit mehr als einer Seite und der Entzug einer Rolle
  bei defektem `permissions` im Betrieb liegen außerhalb von Fällen und Durchstichen.

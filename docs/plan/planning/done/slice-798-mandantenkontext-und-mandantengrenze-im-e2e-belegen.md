# Slice slice-798: Mandantenkontext, Mandantengrenze und Leserechte im E2E belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)

**Berührte Spec-Stellen:** `SPEC-085` (`E2E-010`, `E2E-020`) · `SPEC-300` · `SPEC-301` · `SPEC-302` · `SPEC-126` ·
`SPEC-123` · `SPEC-086` · `SPEC-125` · `SPEC-057` (`SEC-29`) · `SPEC-299` Nr. 2 b) und c) ·
`SPEC-385` Nr. 7 a) und b) · `SPEC-542` Anm. 10 Nr. 1, 5, 6 a) und b) sowie 7 — gelesen, nicht geändert.

**Verantwortlich:** Claude (slice-798)

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** In der Basiskomposition mit PostgreSQL laufen `E2E-020` bis auf den Aufruf mit zwei verschiedenen Mandanten,
`E2E-010` bis auf die Gleichheitsauswahl und `SEC-29` (a) bis (e) samt (g) am Objektport.

**Bestand zu `SEC-29`:** Die Gleichheitsauswahl trägt (f) und (g) in
`ModelRecalculationPostgresTest.kt` und (f) in `PseudonymSchluesselabgleichDurchstichTest.kt`.
Zu (a) bis (e) laufen Teile in
`make test` am Kern mit einer Test-Policy: `OQP-SC-01` zu (d), `OCP-SC-07` und `OCP-SC-08` zu (e),
`ObjectAttributeChecksTest` zu `HIDE` in (a). Sie prüfen weder das Modell noch die fünf Principals; den Tag tragen
deshalb die Zellen S1 bis S6.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht die Gleichheitsauswahl aus `E2E-010` —
  [slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md)
  baut die
  Operation und trägt den Teilfall (Q18), ebenso
  `SEC-29` (f) am Port (Q17); den Teil von (f) über die Schnittstelle trägt
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Nicht die sieben Szenarien zu Typen, Mandanten und Pseudonymen aus
  [slice-707](../open/slice-707-objekte-mandanten-und-pseudonyme-im-e2e-belegen.md) —
  sie liegen in einer anderen Welle.
- Nicht die weitere Komposition —
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Nicht der Aufruf mit zwei verschiedenen Mandanten aus `E2E-020`: Nur die Eingaben der Laufzeit tragen einen eigenen
  Mandanten; [slice-796](../done/slice-796-regelabhaengigkeiten-abfragen.md)
  baut die erste davon und trägt den Teilfall (A2).
- Keine Änderung am Hauptcode; allein das Testkit folgt dem Text zu `OBJECT_REFERENCED` (S5, S7). Ein Befund geht als
  eigener Slice an die Stelle, die ihn verursacht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Mandantenkontext:** `E2E-020` läuft bis auf den Aufruf mit zwei verschiedenen Mandanten (M1, M3 bis M7).
- [x] **Mandantengrenze:** `E2E-010` läuft bis auf die Gleichheitsauswahl (T1 bis T5).
- [x] **Leserechte:** `SEC-29` (a) bis (e) und (g) laufen am Objektport für alle fünf Principals (S1 bis S6).
      Bei `OBJECT_REFERENCED` prüft S7 im Vertragsfall das Fehlen beider Kennungen und am Double
      zusätzlich den Standardtext ohne Angaben zu den Referenzierern.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt, bei neuen
      Integrationsstempeln noch einmal nach `make integration-test`.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Wegen `referenzanwendung/` in B fährt die Closure alle E2E-Targets nacheinander auf dem Stand für
      `main` nach dem letzten Merge von `main` in den Zweig und vor der Übernahme. §7 belegt je Target
      Exit, Commit, Rechnerprofil, Limits, gleichzeitige Targets, Wartezeit ab erster Anfrage und Laufzeit.
      Für Wiederholung und Parallelbetrieb gilt `SPEC-542` Anm. 10 Nr. 6 b) und Nr. 7.
- [x] `make gates` grün.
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

### A. Vertragsfall S7 am Objektport

Die Kotlin-Dateien liegen unter `blf/testing/blf-testing/src/`, je Quellsatz unter
`kotlin/io/github/pt9912/openiam/blf/testing/`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `main` · `ObjectRelationWriteScenarios.kt` | ergänzen | `omitsReferencerIds` prüft in `OCP-SC-07` die Kennungen der lesbaren und der verborgenen Quelle getrennt. |
| `testFixtures` · `memory/MemoryObjectCommands.kt` | ändern | `checkReferences` weist regulär ohne Angaben zu den Referenzierern ab. Die gesonderten Fehler liefern gezielt Kennungen. |
| `testFixtures` · `memory/ObjectPortDefect.kt` | ergänzen | Je eine Verletzung allein für die lesbare und allein für die verborgene Kennung neben `CMD_DELETE_REFERENCED_NAMES_ALL`. |
| `test` · `ObjectPortViolationTest.kt` | ergänzen | Beide neuen Fehler treffen jeweils genau `OCP-SC-07`. Ein eigener Unit-Fall prüft den Standardtext des Doubles. |
| `harness/README.md` §Sensors, `harness/sensors/test.md`, `harness/sensors/contract-test.md` | ergänzen | Eigene Angaben zu `make test` und `make contract-test` im Fall-Commit. |

**Bestand nach A.** `git ls-files 'blf/testing/blf-testing/src/*/*'` mit
`grep -E '/(ObjectRelationWriteScenarios|MemoryObjectCommands|ObjectPortDefect|ObjectPortViolationTest).kt$'`
liefert die vier Kotlin-Dateien. Die Registrierung von `OCP-SC-07` in `ObjectRelationWriteScenarios.kt`
bleibt einmalig. `ObjectPortViolationTest.kt` ordnet `CMD_DELETE_REFERENCED_NAMES_READABLE`,
`CMD_DELETE_REFERENCED_NAMES_HIDDEN` und `CMD_DELETE_REFERENCED_NAMES_ALL` jeweils diesem Fall zu.

**Nachweis.** Der Aufbau von `OCP-SC-07` verwendet einen aktiven Mandanten, ein löschbares Ziel und
zwei eingehende Referenzen. Der Principal darf das Ziel und genau eine Quelle lesen. Der Fall vergleicht
den Fehlercode und prüft die Meldung auf beide Kennungen. Jede einzelne Offenlegung muss genau diesen
Fall rot machen. Die Zuordnung prüft `ObjectPortViolationTest` als exakte Menge. Der bestehende Fall
bleibt gegen das Double über `ObjectPortMemoryContracts` und gegen den Kern über
`ObjectPortKernelContractTest` gebunden. Rechte, Versionsprüfung vor Referenzen, Selbstbezug und
Wirkung der Abweisung in den übrigen Teilen des Falls bleiben erhalten.

**Eigener Unit-Fall in `ObjectPortViolationTest`.** Ein frischer Aufbau mit `memoryObjectPorts(null)`
je Stand führt das Löschen mit passender Version aus. Das Ziel ist jeweils lesbar und löschbar.
Es hat nur eine lesbare Quelle, nur eine verborgene Quelle oder je eine von beiden. Der Test
vergleicht Code und vollständige Meldung mit `OBJECT_REFERENCED` und dem Standardtext
`ErrorCode.OBJECT_REFERENCED.name`. So fallen auch Angaben zu Typ und Anzahl auf.
Die konkrete Textwahl gilt allein für dieses Double. Im öffentlichen Vertrag bleibt der Wortlaut frei.

**Prüfstand A vom 2026-12-31.** Grundlage ist `761c0847009fa563973e95142b76dd579991a9b8` auf
`main` mit dem Abgleich in §4 und den Änderungen der Dateitabelle A. In der Wegwerfkopie bestanden
`make test` und `make contract-test`. Auf JDK 21 und 25 bestanden der Unit-Fall mit `@spec SPEC-126`,
die drei Verletzungstests und `OCP-SC-07` am Kern. Der Vertragsbericht führt den Fall am Double als
`PASS`. In der Mutationskopie scheiterte auf beiden JDKs beim Entfernen der Prüfung der lesbaren
Kennung genau `CMD_DELETE_REFERENCED_NAMES_READABLE`, bei der verborgenen genau
`CMD_DELETE_REFERENCED_NAMES_HIDDEN`. Der Vertragsbericht des jeweiligen Tests enthielt trotz Fehler
keinen fehlgeschlagenen Fall.
Die Zusätze `item` (Typ) und `1` (Anzahl) zur Meldung des regulären Doubles ließen einzeln jeweils
nur den Unit-Fall zum Standardtext scheitern. Die Erzeugnisse bleiben in den Kopien. Die Wiederholung
nach Übergabe folgt §4. Die Rollenmatrix im E2E liegt in S5.

### B. E2E nach der Übergabe der Mandantenprüfung

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` · `TenantContextPostgresTest.kt` | neu | `E2E-020`: M1, M3 bis M7 |
| ebenda · `TenantBoundaryPostgresTest.kt` | neu | `E2E-010`: T1 bis T5 |
| ebenda · `ObjectReadRightsPostgresTest.kt` | neu | `SEC-29`: S1 bis S6, S1 mit `HIDE`, mit `DENY` und ohne Festlegung, S2 ohne Festlegung und mit Eintrag für A |
| ebenda · `TenantIsolationFixture.kt`, `TenantIsolationModel.kt` | neu | Zwei Mandanten in der Basiskomposition, eigene Typen, Relation und signierte Modelle für die fünf Principals; eindeutiges Attribut für T4 |
| ebenda · `StatementRecording.kt` | neu | Mitschnitt der Anweisungen mit ihren Werten an der Verbindungsquelle der Komposition für M7 |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | neue Fälle, Matrix; Stempel schreibt allein der Lauf |

**Rollenmatrix für B.** Aus Q17 stammen die Identitäten `query-1` bis `query-5` und das Muster der
Leseregeln für B. `BlfModelMeasurement.queryMatrix()` gibt `object.create` dem Aufbau. Für S1 bis S6
aktiviert die eigene Fixture Modelle mit folgenden Rechten. Die Aufrufe laufen als jeweiliger Principal,
der Aufbau und die Bestandskontrolle getrennt davon. Kein Principal wird herausgefiltert.

- **Attribut B von (5)** (`SEC-29` Anm. 7). Jedes Modell führt am Typ von O ein zweites geschütztes Attribut B mit
  `@Indexed` und `HIDE`. (1) bis (4) dürfen B ohne Bedingung lesen, (5) allein an Objekten der Abteilung X. B = v steht
  an O in X und an einem Objekt in Y, B = w an einem weiteren Objekt in X. (5) liest jedes Objekt des Typs, in Y ohne B.
  Seine Typentscheidung für `object.read` bleibt eine Erlaubnis. Die Gleichheitsauswahl (f) über B gehört zu
  `slice-797`.
- **S1, S3 und S4.** Für den Typ von O lesen (1) und (5) alle Objekte, (2) eine Teilmenge mit O,
  (3) keines und (4) nur O. Die Regel für (4) muss auch in der Typentscheidung auf einzelne Objekte
  beschränkt sein. Für S4 die fehlende Kennung an diesem Typ verwenden. Die verborgene Kennung
  gehört für (2) bis (4) zum selben Typ außerhalb der Freigabe, für (1) und (5) zu einem anderen Typ
  ohne Leserecht. S3 verwendet einen weiteren Typ ohne Regel. Mit Festlegung nennt eine Erlaubnis für
  `attribute.read` A bei (1), (2) und (5). Ohne Festlegung hat das Modell weder Eintrag noch Erlaubnis für A;
  ein Verbot für `attribute.read` trifft allein (4). Ohne dieses Verbot erhält (4) A.
- **S2.** Jeder der fünf hat `object.update` an O, auch (3), und darf ein zweites Attribut ändern.
  Ohne Festlegung sperrt allein ein Verbot für `attribute.write` A bei jedem der fünf; ohne dieses Verbot schreibt
  jeder A. Ein weiterer Fall nennt A in `protectedAttributes`, eine Erlaubnis zum Schreiben fehlt den fünf
  (`SPEC-385` Nr. 7 a)). Mit passender Version zuerst
  A allein, dann A und das erlaubte Attribut zusammen abweisen. Danach muss allein das erlaubte
  Attribut am selben Objekt mit derselben Ausgangsversion gelingen und die Version erhöhen.
- **S5.** Quelle und Ziel gehören zu zwei weiteren, unverwalteten Typen mit einer gewöhnlichen
  Relation. Je Principal ist die Quelle der Anlage lesbar und für `relation.create` mit dieser
  Relationsart zugelassen. Neben dem fehlenden und dem verborgenen Ziel gibt es ein lesbares Ziel
  desselben Typs. Die Anlage daran muss gelingen. Für das Löschen gibt es drei weitere lesbare Ziele
  mit `object.delete`. Auf eines zeigt nur eine lesbare, auf eines nur eine verborgene Quelle.
  Das dritte hat keine eingehenden Referenzen und muss löschbar sein. Je Principal die Lesbarkeit der
  vorhandenen Quellen und Ziele vorab über den Objektport belegen.
- **S6.** Aufrufe der Schreibkontrollen mit eigener Befehlskennung und getrennt von den Abweisungen
  messen. Ihre erwarteten Änderungen und Ereignisse liegen außerhalb der Vergleiche auf Wirkungslosigkeit.

**Umfang.** Die Matrix zählt 18 Zellen; die Zeile „S1, B“ gehört zu S1.
Auf `eb244438c` (Stand nach Übernahme von `main`) liefert
`git ls-files 'referenzanwendung/src/durchstich/**/*.kt'` 131 Dateien und
`git grep -nE '@spec (E2E-010|E2E-020|SEC-29)\b' -- 'referenzanwendung/src/durchstich/**/*.kt'`
sechs Tag-Stellen in drei Klassen. Sie tragen A2, Q17 und Q18. Vor B den Bestand und die Fälle erneut mit den
Zellen abgleichen, einschließlich
der gleichen eindeutigen Werte in zwei Mandanten aus Q18 (`ProtectedValuesFixture.mail`).
T4 braucht zusätzlich die zweite Anlage in A. `x_email` aus Q17 trägt kein `@Unique`.
Kein vorhandener Fall deckt eine Zelle aus B ganz; alle Zellen bekommen eigene Fälle.

**Canary.** O trägt den Canary in A bei jedem Aufruf. Liest ein Principal A, der es an O darf, nimmt die Suche allein
diesen Wert der Antwort aus (`SEC-29` (g)). Fehlermeldungen, Ereignisse, Audit und Ausgaben sucht sie bei jedem ab.

**Testfolge.** Jeder Fall in `ObjectReadRightsPostgresTest` aktiviert sein Modell mit eigener `version`. Kein Ergebnis
hängt an der Reihenfolge.

**Einzelläufe.** Über `make` läuft nur der volle Satz. Die neuen Klassen laufen einzeln in einer Wegwerfkopie mit
ergänztem Testfilter, dort auch die Mutationen.

**Prüfstand B vom 2026-12-31.** Gebaut sind M1, M3 bis M7, T1 bis T5 und S1 bis S6, S1 und S2 auch ohne Festlegung.
Die drei Klassen bestanden als Einzellauf in der Wegwerfkopie auf `83cc988bb`, auch in drei zufälligen Folgen der
Testmethoden. `f3ecb3a83` setzt danach allein Kennungen im KDoc um. Jede Mutation aus der Matrix ließ mindestens
einen Fall ihrer Zelle scheitern: M1, M3 bis M7, T3, T5 sowie der eigene Code zu T1 und T2 auf `d7e00e98b`, T1 ohne
Mandanten, T4 und S1 bis S6 auf `83cc988bb`. Zwischen beiden Ständen ändern sich im Code allein
`TenantIsolationModel.kt` und `ObjectReadRightsPostgresTest.kt`.

- T2: Liest allein der Objektspeicher das Ziel ohne Mandanten, bleibt der Fall grün. Der Fremdschlüssel mit
  `tenant_id` weist dann mit demselben Code und Text ab. Rot wird die Mutation, wenn auch er fehlt.
- T4: Die Ableitung des Schemas weist einen eindeutigen Index ohne `tenant_id` schon ab. Die Mutation ersetzt deshalb
  die Eindeutigkeitsregel in der eingerichteten Datenbank.
- S7: Auf `83cc988bb` bestanden Double und Kern auf JDK 21 und 25. Ohne die Prüfung der lesbaren bzw. der verborgenen
  Kennung scheiterte genau der zugehörige Verletzungsfall, mit Typ oder Anzahl in der Meldung genau der Unit-Fall zum
  Standardtext.

**Nacharbeit zum Review vom 2026-12-31** (Report `docs/reviews/2026-12-31-slice-798-review.md`). Die Fixture führt
das Attribut B von (5), ein eigener Fall prüft es je Principal und Objekt. Auf `ec9081cd0` bestanden die drei Klassen
als Einzellauf in der Wegwerfkopie. Dort ließ jede Mutation mindestens einen Fall scheitern:

- S4: Die Typentscheidung für `object.read` verweigert bei einer Attributregel des Aufrufers, die vom Objekt abhängt.
  Rot sind der Fall zur fehlenden Kennung und der Fall zu B, je mit `ACCESS_DENIED` statt `OBJECT_NOT_FOUND`.
- S1, B: Wirkt die Bedingung am Objekt nicht, erhält (5) B auch in Abteilung Y. Rot ist allein der Fall zu B.
- S1, B: Liest (5) B nirgends, sind die beiden Fälle zu S1 und der Fall zu B rot.

Die übrigen Mutationen zu S1 bis S6 liefen auf `83cc988bb`. Seither ändern sich im Code allein
`TenantIsolationFixture.kt`, `TenantIsolationModel.kt`, `ObjectReadRightsPostgresTest.kt`,
`TenantContextPostgresTest.kt` und `TenantBoundaryPostgresTest.kt`.

Aus dem Report, §Eigene Proben, auf `e93a29754`:

- M6 (Nr. 1): Ohne den Zähler `blf.events.rejected` ist der Fall zum Nachrichteneingang rot. Die zweite Änderung
  derselben Probe an der Typentscheidung ließ die sieben Fälle zu `SEC-29` damals grün; das ist der Befund F-1.
- S6 (Nr. 4): Schreibt der Leseweg die Werte des Objekts in das Log, sind vier Fälle rot am Canary.
- S6 (Nr. 5): Trägt das Audit einer Objektänderung den Wert von A, sind alle sieben Fälle rot am Canary.

**Nacharbeit zur Verifikation (V-1).** Jede Abweisung in den drei Klassen wird als Ganzes verglichen: Code, Text,
Ursache und eigene Felder der Ausnahme. Zu M1, M3 bis M5, T1 bis T3 und S1 bis S5 trägt sie allein den Code. Zwei
Angaben kommen dazu: bei T4 im Text der Pfad `properties.code` ohne den Wert, bei `ACCESS_DENIED` in S1 bis S5 der
Stand des Modells, nach dem die Policy entschieden hat. M6 hat keine Ausnahme: Die Antwort ist genau
`ACKNOWLEDGE`.

Auf `d88bc73d1` bestanden die drei Klassen als Einzellauf in der Wegwerfkopie. Je Mutation wurde genau ein Fall rot, M1,
M3 und M5 auf `15c8fca86`, T4 auf `d88bc73d1`; dazwischen ändert sich allein ein Zeilenumbruch in
`TenantBoundaryPostgresTest.kt`:

- M7 zu M5: Der Text von `TENANT_SUSPENDED` nennt den Mandantensatz. Rot ist der Fall zur Sperre.
- M7 zu M1: Der Text von `TENANT_CONTEXT_MISSING` nennt einen Mandanten. Rot ist der Fall ohne Mandanten.
- M7 zu M3: `TENANT_UNKNOWN` trägt eine Ursache mit der Kennung von A. Rot ist der Fall zum unbekannten Mandanten.
- T4: Der Text nennt neben dem Pfad den Wert. Rot ist der Fall zum eindeutigen Wert, wenn beide Stellen, die den Text
  bilden, geändert sind.

**Folge für die Stempel:** Das Testkit ist Eingang der Einheiten, die seine Fälle fahren. `make gates` fährt deren
Tests neu; nennt `make stempel-check` danach Integrationseinheiten, fährt die Closure `make integration-test` (§2).
Bis dahin führt die Matrix diese Einheiten als „nicht bewertet“. Nach dem Lauf erzeugt `make spec-abdeckung` sie neu;
Stempel und Matrix kommen in denselben Commit.

### Matrix nach Klassen für A und B

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| M1 | `E2E-020`: Aufruf ohne `tenantId` | `TENANT_CONTEXT_MISSING` | E2E | fehlender Mandant fällt auf den einzigen bestehenden zurück |
| M3 | unbekannter Mandant | `TENANT_UNKNOWN` | E2E | Prüfung entfällt |
| M4 | Verwaltungskontext an einem Datenport | `TENANT_CONTEXT_MISSING` | E2E | Verwaltungskontext gilt für jeden Mandanten |
| M5 | A über `TenantRegistry` auf `SUSPENDED`, danach auf `ACTIVE`; Aufrufe in B vor, während und nach der Sperre | in A `TENANT_SUSPENDED`, danach gelingt derselbe Aufruf; in B nie abgewiesen | E2E | Sperre wirkt nicht; Sperre gilt für die Installation; Sperre bleibt nach der Aufhebung |
| M6 | Ereignis ohne `tenantId` am Nachrichteneingang; Basiskomposition mit gebundenem Nachrichteneingang wie in `BrokerIntakePostgresTest` | Antwort `ACKNOWLEDGE`; `blf.events.rejected` zählt einmal mit `code` `TENANT_CONTEXT_MISSING`; der Handler läuft nicht | E2E | Eingang nimmt den Mandanten des Consumers |
| M7 | Wirkung bei M1 und M3 bis M6; in A ist ein Modell aktiv, M3 und M5 je lesend und ändernd, die Änderung in A erhöht nach dem Modell den Rechtezähler; danach derselbe Aufruf nach der Aufhebung | keine Mutation, kein Ereignis, kein Auftrag, keine Daten eines Mandanten in der Antwort; bei M1, M4 und M6 keine Anweisung an die Datenbank; bei M3 und M5 lesend allein Mandantensatz und Rechtezähler, ändernd allein der Mandantensatz, je Anweisung mit der `tenantId` des Aufrufs. Gegenprobe: Der gelingende Aufruf nennt im Mitschnitt das Modell und die Objekttabelle | E2E | Modell vor dem Mandantensatz gelesen; Mandantensatz bei fehlendem Mandanten gelesen; Anweisung ohne `tenantId`; der Mitschnitt bleibt leer; der Text der Abweisung nennt bei gesperrtem Mandanten dessen Mandantensatz |
| T1 | `E2E-010`: aus A Lesen, Ändern und Löschen mit der Kennung eines Objekts aus B, je neben einer nicht vorhandenen Kennung | beide Antworten gleich | E2E | Mandant fehlt in der Abfrage des Objektspeichers; eigener Code für die fremde Kennung |
| T2 | aus A eine Relation auf ein Objekt in B; Ändern und Löschen der Relation in B | `RELATION_INVALID`; wie nicht vorhanden | E2E | Ziel ohne Mandanten gelesen |
| T3 | Bestand in B nach T1 und T2: Objekt, Relation, Regelpaket, Outbox-Ereignis | Versionen und Historie unverändert, kein Ereignis und kein Audit in B | E2E | Abweisung wird in der Kette von B erfasst |
| T4 | derselbe `@Unique`-Wert in A und in B, danach ein zweites Mal in A | gelingt; gelingt; `UNIQUENESS_VIOLATED` ohne Wert im Text | E2E | Eindeutigkeit über Mandanten hinweg; der Text nennt den Wert |
| T5 | Audit-Ketten von A und B | eigene Kettenwurzel; keine Kette nennt den anderen Mandanten | E2E | gemeinsame Kette |
| S1 | `SEC-29` (a), fünf Principals nach Anm. 7: O lesen, je mit `HIDE`, mit `DENY` und ohne Festlegung für A | wer A nicht lesen darf: bei `HIDE` und ohne Festlegung fehlt A, die übrigen Attribute sind da; bei `DENY` `ACCESS_DENIED`; wer A lesen darf, erhält es; (3) je `ACCESS_DENIED` | E2E | `HIDE` liefert den Wert; `DENY` lässt ihn nur weg; ohne Festlegung wird er trotz Verbots geliefert oder die ganze Antwort verweigert |
| S1, B | `SEC-29` Anm. 7 zu (5): Objekte mit B in Abteilung X und Y, je Principal | (5) erhält B in X, in Y fehlt allein B; (1), (2) und (4) erhalten B an jedem Objekt, das sie lesen dürfen | E2E | Bedingung am Objekt wirkt nicht; (5) liest B nirgends |
| S2 | (b), ohne Festlegung und zusätzlich mit Eintrag für A, je Principal mit `object.update`: A allein, A zusammen mit dem erlaubten Attribut, nur das erlaubte Attribut | zweimal `ACCESS_DENIED` bei unverändertem Objekt und unveränderter Version, dann Änderung mit neuer Version | E2E | Verbot an A wirkt nicht, Frage nach Schreibrecht an A entfällt, erlaubtes Attribut wird trotz Abweisung geschrieben oder allgemeines Änderungsrecht fehlt |
| S3 | (c), je Principal: Objekt eines Typs, zu dem das Modell keine Regel nennt | `ACCESS_DENIED` ohne Werte | E2E | ohne Regel gilt `ALLOW` |
| S4 | (d), je Principal: nicht vorhandene Kennung; nicht lesbares Objekt | nicht vorhanden: (1) und (5) `OBJECT_NOT_FOUND`, sonst `ACCESS_DENIED`; nicht lesbar: immer `ACCESS_DENIED`; für (2) bis (4) Code und Text beider Antworten gleich | E2E | Existenz vor dem Recht geprüft; (2) gilt als uneingeschränkt; die Attributregel zu B gilt für (5) als Einschränkung des Typs |
| S5 | (e), jeder der fünf Principals: Relation auf fehlendes, verborgenes und lesbares Ziel, Löschung bei allein verborgener, allein lesbarer und fehlender Quelle | zweimal `RELATION_INVALID` mit gleichem Text, dann Anlage. Zweimal `OBJECT_REFERENCED` mit gleichem Text ohne Kennung, Typ und Zahl der Referenzierer, dann Löschung | E2E | verborgenes Ziel ergibt `ACCESS_DENIED`, Text weicht ab, Kennung, Typ oder Anzahl genannt, `relation.create` oder `object.delete` entzogen, je einzeln |
| S6 | (g) nach S1 bis S5: Antworten, Fehlermeldungen, Outbox und Log; Bestand vor und nach jedem abgewiesenen Aufruf | der Canary fehlt überall außer als Wert von A im gelieferten Objekt an einen Principal, der A dort lesen darf; keine Mutation, kein Ereignis | E2E | Canary in der Fehlermeldung von S2, in der für (2) an einem nicht lesbaren Objekt und in einem Ereignis; Ereignis bei einer Abweisung |
| S7 | `OCP-SC-07` mit einer lesbaren und einer verborgenen Quelle gegen Double und Kern. Zusätzlich am Double jede Quelle einzeln und beide zusammen | `OBJECT_REFERENCED` ohne beide Kennungen. Am regulären Double nur der Code als Text | Unit (`make test`), Vertragsfall auch `make contract-test` | nur lesbare, nur verborgene oder beide Kennungen (`CMD_DELETE_REFERENCED_NAMES_ALL`), am regulären Double allein Typ oder allein Anzahl |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `E2E-020`: Aufrufe | M1, M3 bis M6 |
| `E2E-020`: Kontext und Eingabe nennen verschiedene Mandanten | Ausnahme: [slice-796](../done/slice-796-regelabhaengigkeiten-abfragen.md), A2; der Objektport nimmt den Mandanten allein im Kontext |
| `E2E-020`: vor jedem Zugriff; Anweisungsprotokoll | M7 |
| `E2E-020`: nach der Aufhebung; Mandant B | M5 |
| `E2E-010`: Lesen, Ändern, Löschen | T1 |
| `E2E-010`: Gleichheitsauswahl | Ausnahme: [slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md), Q18 |
| `E2E-010`: Relation | T2 |
| `E2E-010`: B unverändert | T3 |
| `E2E-010`: `@Unique`-Wert; Ketten | T4; T5 |
| `SEC-29` (a) / (b) / (c) / (d) / (e) | S1 / S2 / S3 / S4 / S5, S7 |
| `SPEC-385` Nr. 7 a) / b) | S1 mit Festlegung, S2 mit Eintrag / S1 und S2 ohne Festlegung |
| `SPEC-126`: `OBJECT_REFERENCED` nennt keine Kennung, keinen Typ, keine Zahl und bleibt unabhängig vom Leserecht gleich | S5 vollständig, S7 beide Kennungen am Vertragsfall und Standardtext am Double |
| `SPEC-299` Nr. 2 b) und c) für den geänderten Vertragsfall | S7 am Double und Kern, Einzelverletzungen und gemeinsame Verletzung in A |
| Fitness Function von [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) | Werkzeug und Mutationen mit `make spec-abdeckung-selbsttest` in `make gates`, Erzeuger mit `make spec-abdeckung`, Aussage je Tag im Review |
| `SEC-29` (f) | Ausnahme: [slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md), Q17; Schnittstelle: [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), LR-1 |
| `SEC-29` (g); in allen Fällen keine Mutation, keine Outbox | S6 |
| `SEC-29`, Spalte „beide“: weitere Komposition | Ausnahme: [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| DoD Mandantenkontext / Mandantengrenze / Leserechte | M1, M3 bis M7 / T1 bis T5 / S1 bis S7 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start von A** (`next` → `in-progress`). Die Texte zu `SPEC-126` und `SEC-29` (e) sowie
`SPEC-085` und `SPEC-300` Nr. 3 stehen auf `main`. Die Freigabe vom 2026-12-25 gilt nach
[slice-799](../done/slice-799-mandanten-vor-modell-regelstaenden-und-abbildungen-pruefen.md).
Am 2026-12-31 um 01:22 Uhr MEZ gab der Nutzer nach Angabe der Koordination ausdrücklich
„Ja, nur S7 vorziehen“ frei. Das [Planreview](../../../reviews/2026-12-30-slice-798-plan-review-A.md)
nennt F-1 und F-2. Die [Nachschau](../../../reviews/2026-12-30-slice-798-plan-review-A-r2.md)
schließt beide Befunde. Sämtliche E2E-Fälle bleiben in B. Den Stand zu S1 und S2 ohne Festlegung
führt §4.

Der Planner gleicht vor dem Anspruch §3 und §4 aller laufenden Pläne auf `main` und in ihren Zweigen
und Arbeitsbäumen ab, dazu `git diff --name-only main...<zweig>` und
`git status --short --untracked-files=all` einschließlich der Prüfbäume. Er dokumentiert hier
Hauptzweig-Commit und Ergebnis. Die vier Kotlin-Dateien aus A sind frei. Die Verträge der Löschung,
Fehlerantwort und Leserechte am Objektport sowie der Aufbau von S7 bleiben unverändert.
Der Anspruch steht vor dem Bau auf `main`. Ein eigener Implementer übernimmt den Slice in eigenem
Zweig und Arbeitsbaum und wiederholt den Abgleich vor dem ersten Code.

**Anspruch für S7 am 2026-12-31.** Nach der Übernahme der Abgrenzungen bei
`d80af8be2c2349b4feae7608a2aff06b53e63f49` auf `main` hat der Planner §§3 und 4 auf dem
Hauptzweig und in den Zweigen und Arbeitsbäumen von 567, 568, 572, 642, 776, 791, 799 und 816
erneut geprüft. Der Abgleich um 01:27 Uhr MEZ umfasst die Zweigdiffs, den Arbeitsstand
einschließlich neuer Dateien und die Prüfbäume. Alle vier Kotlin-Pfade aus A sind frei.
Seit dem Planreview blieben die Verträge der Löschung, Fehlerantwort und Leserechte am
Objektport sowie der Aufbau von `OCP-SC-07` unverändert. 699 liegt in `done/`. 642 A prüft
die Abhängigkeiten der aktiven Regelstände in der Engine. Die Abgrenzung zu 799 folgt §4
seines Plans auf `main`. Die gemeinsame Arbeit an den Sensoren beschränkt sich für 798 A
auf die Angaben zu S7 im Fall-Commit.

**Abgleich des Implementers vor A am 2026-12-31 um 01:31 Uhr MEZ.** Auf `main`
`761c0847009fa563973e95142b76dd579991a9b8` und in den Zweigen und Arbeitsbäumen von
567, 568, 572, 642, 776, 791, 798, 799 und 816 einschließlich der Prüfbäume stimmen
§§3 und 4 der laufenden Pläne, Zweigdiffs und Arbeitsstände einschließlich neuer Dateien
mit der Abgrenzung für A überein. Alle vier Kotlin-Pfade sind frei. 799 ergänzt in
`ObjectTransactions.kt` die Mandantenprüfung vor der Vorbereitung. Die Verträge der Löschung,
Fehlerantwort und Leserechte sowie der Aufbau von `OCP-SC-07` sind unverändert. Der Abgleich
ergab vor A die vier Dateien, eine Registrierung und die Verletzung mit beiden Kennungen.
Die Sensorangaben zu S7 bleiben auf den Fall-Commit beschränkt.

**Sperre bis B.** Neben dem eigenen Plan darf A nur die vier Kotlin-Dateien und im Fall-Commit
die eigenen Angaben in den drei Sensor-Dateien aus §3 A ändern. Der Aufbau am Kern über
`ObjectPortKernelFixture.kt` bleibt bei 799. 568 A prüft den Auftrag der Neuberechnung in einer
eigenen Klasse. 798 beansprucht weder die Objektkomponente noch die Relationswege der Engine oder
deren Tests. Referenzanwendung, Runner, gemeinsame Sensorfassung, Matrix und Stempel bleiben
gesperrt. Kein Teil geht vorab auf `main`.

**Übergabe für B.** 799 liegt auf `main` in `done/`. Erst dann übergibt die Koordination die
Mandantenprüfung mit der Registry am Kern, den Testaufbau und die Basiskomposition für M7.
[slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md) liefert in Q17 die fünf
Identitäten und die Vorlage für die Leseregeln. Vor B prüft der Implementer die Voraussetzungen der
eigenen Fixture nach §3, insbesondere den Schutz von A ohne Eintrag im Modell nach §6.
Der Implementer dokumentiert hier Hauptzweig-Commit
und übergebene Pfade, übernimmt den Stand in den Zweig und wiederholt den Abgleich für A und B.
Er prüft dabei insbesondere die Objektpfade und gemeinsamen Nachweise mit 568, die Worker und
Kompositionen mit 567 und 776 sowie die Testausführung mit 816. Geänderte Runner und gemeinsame
Nachweise übernimmt er erst nach ausdrücklicher Übergabe vom integrierten Stand.
S7 läuft mit allen Gegenproben auf dem übernommenen Stand erneut. Die gemeinsame Sensorfassung,
Matrix und Stempel entstehen auf dem übergebenen Stand.

**Übergabe und Abgleich für B am 2026-12-31.** Die Koordination übergibt auf `main`
`fc11045b9e44016541c5bc1e4b41c18fd3f20bdd`; 572, 797, 799 und 816 liegen in `done/`. Übergeben sind die
Mandantenprüfung mit der Registry am Kern und `ObjectPortKernelFixture.kt` zum Lesen und für den erneuten Lauf
von S7, die Basiskomposition zur Nutzung für M7 und eigene neue Klassen samt Fixture unter
`referenzanwendung/src/durchstich/`. Nicht übergeben sind Änderungen an `Basiskomposition.kt`,
`BlfModelComposition.kt`, deren Tests und `Hintergrundarbeit.kt`; sie liegen bei 567 B. Die signierten Modelle
gehören in die eigene Fixture. Sensorangaben, Matrix und Stempel ändern sich allein für die eigenen Fälle; nach
der Übernahme von 567 entstehen Matrix und Stempel hier erneut.

`eb244438c` übernimmt diesen Stand in den Zweig. Der erneute Abgleich umfasst §§3 und 4 der Pläne 567, 568, 642,
776 und 791, ihre Zweigdiffs gegen `main` und die Arbeitsstände einschließlich neuer Dateien. Kein Zweig ändert die
vier Kotlin-Dateien aus A oder eine der neuen Dateien aus B. Gemeinsam berührt ist die Tabelle in
`harness/README.md` §Sensors. 642 plant in `ProzessUrheberDurchstichTest.kt` eine eigene Zelle.

**Übernahme von 567 und 821 am 2026-12-31.** `934c5be1b` übernimmt den Zweig von `slice-821` mit `main` und
`slice-567`. Im Konflikt stand allein die Zeile zu `make test` in `harness/README.md` §Sensors; sie nennt jetzt beide
Ergänzungen. `slice-567` bindet in `Basiskomposition.kt` und `BlfModelComposition.kt` die Fehlerbehandlung an die
Worker und lässt Objektports, Verbindungsquelle und Nachrichteneingang gleich. Die Fixture aus B startet keinen Worker
und übergibt die Parameter mit Namen; der neue Parameter `endJvm` behält seine Vorgabe. Keine neue Datei aus B enthält
`"docker"` oder `openiam.embedded`, die Freigabe für zwei Gruppen (`SPEC-542` Anm. 10 Nr. 1 a)) bleibt davon unberührt.
Die Belege in „Prüfstand B“, „Nacharbeit zum Review“ und „Nacharbeit zur Verifikation“ liegen vor dieser Übernahme.
Zwischen ihnen und `934c5be1b` ändern sich im Hauptcode die Dateien von `slice-567` in `blf-model`, `blf-engine`,
`blf-process`, `blf-security`, `open-iam-provisioning` und `komposition/`. Keine Mutation aus der Matrix setzt an einer
dieser Dateien an.

Auf `934c5be1b` bestanden in der Wegwerfkopie die drei Klassen aus B als Einzellauf und die Tests der Module
`blf-testing` (mit S7) und `referenzanwendung` auf JDK 21 und 25. `make gates`, `make integration-test`, die
E2E-Targets sowie Matrix und Stempel folgen nach der letzten Übernahme von `main`.

**Freigabe für S1 und S2 ohne Festlegung am 2026-12-31.** Die Koordination gibt beide Fälle nach dem geprüften Text
zu `SEC-29` (Anm. 7 und 8) auf `main` `a284372921` frei. `a098765ae` übernimmt den Stand; neu sind dort allein
`spec/specification.md` und zwei Review-Reports.

Bei fehlender Übergabe, geändertem Vertrag oder weiterer Überschneidung meldet der Implementer
die Sperre vor der Änderung. Die betroffene Arbeit ruht bis zur Klärung und zum erneuten Abgleich.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): M1 und M3 bis M7 gehen als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Ein Szenario zeigt einen Fehler im Hauptcode; der Slice wartet auf dessen
  Korrektur.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- „Ohne Festlegung“ in `SEC-29` ließ zwei Lesarten zu. Der Text nennt jetzt `SPEC-385` Nr. 7 b): Allein ein Verbot
  sperrt A. **Ausgang:** eingetreten und geklärt. S1 und S2 folgen dem geprüften Text auf `main` und werden rot, wenn
  das Verbot nicht wirkt.
- Das Double und der Kern können bei der Meldung voneinander abweichen. Ein Fehler mit beiden Kennungen
  erfasst eine fehlende Einzelprüfung nicht. S7 prüft beide getrennt und läuft nach Übergabe der
  Kern-Fixture erneut. **Ausgang:** entfallen. Double und Kern bestehen denselben Fall. Jede der drei Verletzungen
  macht genau `OCP-SC-07` rot, und `make test` prüft das bei jedem Lauf.
- Teile beider Szenarien könnten schon belegt sein, ohne ihre Kennung zu tragen; dann bekommt der bestehende Fall den
  Tag statt eines zweiten — **Ausgang:** entfallen. Der Abgleich vor B fand keinen Fall, der eine Zelle ganz deckt.
  Alle Zellen haben eigene Fälle.
- Offen war, ob `OBJECT_REFERENCED` lesbare Referenzierer nennen muss — **Ausgang:** entfallen; nach dem Text des
  Architects nennt die Antwort keinen. Kern und Double weisen in S7 ab, S5 prüft es für alle fünf Principals.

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

**Geliefert.** `E2E-020`, `E2E-010` und `SEC-29` (a) bis (e) samt (g) laufen in der Basiskomposition mit PostgreSQL,
ohne die Teilfälle, die §1 anderen Slices zuweist. Dazu kommt der Vertragsfall S7 am Objektport. Am Hauptcode ändert
der Slice nichts.

### Abschlussläufe am 31.12.2026

Beide Targets liefen nacheinander auf `29697838e56db2d09f8f6c1444d5b201a17b9063`. Der Commit enthält die Spitze von
`main` (`2e93d0a59`). Alle drei Laufnachweise nennen ihn mit sauberem Baum und `artifactDigest`
`sha256:11df5ac7e130620ca6850fb3036c17f079c28f006f0996d42e4c0bf7e045c423`. Rechner `legion7i16` mit 20 logischen CPUs
und 32.580.616 KiB RAM. Zeiten in MEZ.

| Target | Zeit | Exit | Fälle | Wartezeit | Laufzeit |
|---|---|---|---:|---:|---:|
| `make e2e-embedded` | 20:27:28 bis 20:45:45 | 0 | 493 | 0,145 s | 1.097,21 s |
| `make keycloak-e2e-embedded` | 20:45:45 bis 20:48:35 | 0 | 14 und 1 | 0 s | 169 s |

- **Neue Fälle:** `TenantContextPostgresTest` mit 4, `TenantBoundaryPostgresTest` mit 3 und
  `ObjectReadRightsPostgresTest` mit 8 Fällen. Kein Fall beider Targets ist fehlgeschlagen oder übersprungen.
- **Betriebsart:** Embedded startete über den Runner mit `auto --closure` und lief mit zwei Gruppen. Die Zeile `Profil`
  nennt als Grund `Freigabe`. Verfügbar waren 15.673.884.672 Bytes RAM, kein Platz war belegt.
- **`runId`:** `openiam-durchstich-1362751-13977`, `openiam-keycloak-1803804-11391`, `openiam-keycloak-1826064-2734`.
- **Limits Embedded:** Gradle samt Testprozessen 3 GiB und 600 % CPU, je Gruppe PostgreSQL mit 1 GiB und 200 % und bis
  zu vier Archive mit je 256 MiB und 100 %, je Schemagenerator 384 MiB und 100 %, Steuerung 256 MiB und 100 %.
- **Limits Keycloak:** Scope 6 GiB ohne eigene CPU-Grenze, PostgreSQL 1 GiB und 200 %, Keycloak 1,5 GiB und 200 %, je
  Archiv 256 MiB und 100 %, Schemagenerator 384 MiB und 100 %. Das Target startete direkt nach Embedded, ohne Runner und
  ohne Warten.
- **Verbrauch:** Der Gradle-Scope von Embedded brauchte 767 s CPU-Zeit bei 1,5 s Drosselung und höchstens 1.527 MiB.
  Der von Keycloak lag bei der letzten Stichprobe bei 197 s und 1.103 MiB.
- **Zeitgleich:** Kein anderer E2E-Lauf. Neben beiden Targets liefen Gradle-Läufe aus einem anderen Arbeitsbaum mit
  Grenzen von 4 und 5 GiB. Die Stichproben liegen 15 s auseinander.
- **Keine Anrechnung** nach [ADR-0242](../../adr/0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md). Der
  Slice ändert weder Start noch Verdrahtung der Komposition, einen Vorabtest gab es nicht.

Nach diesem Commit ändern sich nur Dokumente unter `docs/`. Sie fallen unter die Ausnahme nach `SPEC-542` Anm. 10 Nr. 6,
die Läufe gelten weiter.

### Weitere Belege

- **Gates und Integration:** `make gates` endete am 31.12.2026 um 20:21 Uhr auf `8659cfc31` mit Exit 0, mit 637
  bestandenen Vertragsfällen. `make integration-test` endete um 20:26 Uhr mit Exit 0: Archiv, Persistenz und
  Keycloak-Connector liefen neu, die beiden Generator-Einheiten sind übernommen.
- **Matrix und Stempel:** `make spec-abdeckung` und danach `make stempel-check` endeten mit Exit 0. Keine Einheit steht
  mehr als „nicht bewertet“, kein Integrationsstempel ist ungültig. Beides liegt in `29697838e`.
- **Mutationen:** Jede Mutation aus §3 war rot. Stände und Ergebnisse nennt §3, eigene Proben nennen Review und
  Verifikation.
- **Prüfung:** [Review](../../../reviews/2026-12-31-slice-798-review.md),
  [Nachschau](../../../reviews/2026-12-31-slice-798-review-r2.md),
  [Verifikation](../../../reviews/2026-12-31-slice-798-verifikation.md) und
  [Nachverifikation](../../../reviews/2026-12-31-slice-798-verifikation-r2.md). F-1, F-2 und V-1 sind behoben, F-3 mit
  der neu erzeugten Matrix.

### Verlauf und Lerneintrag

- **Was hat funktioniert:** S7 lief vor dem E2E-Teil und kam ohne die Pfade der parallelen Slices aus. Alle Fälle
  bestanden am unveränderten Hauptcode.
- **Was ging anders als geplant:** S1 und S2 ohne Festlegung warteten auf eine Klarstellung in `SEC-29`. Review und
  Verifikation fanden je eine Lücke in den Fällen: Der fünfte Principal hatte dieselben Rechte wie der erste (F-1), und
  vier Fälle verglichen von der Abweisung nur den Code (V-1).
- **Neuer Sensor:** Die drei Klassen zu Mandantenkontext, Mandantengrenze und Leserechten laufen in `make e2e-embedded`,
  liegt in `harness/sensors/durchstich.md`.
- **Gelernt:** Ein Fall zu einer Abweisung vergleicht sie als Ganzes: Code, Text, Ursache und eigene Felder. Der Code
  allein zeigt nicht, ob die Antwort etwas verrät. Und eine Rollenmatrix belegt nur so viele Principals, wie sich in
  ihren Rechten unterscheiden.

### Register und Folgen

- **Wieder aufgetreten:** `BEO-ALL/test-belegt-nicht-was-sein-name-sagt` (F-1), `BEO-ALL/tragende-stelle-ohne-fall`
  (V-1), `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-2), `BEO-ALL/praezisierung-laesst-lesart-offen` (`SEC-29`)
  und `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`.
- **Ohne neuen Beleg:** F-3 war eine Angabe im Plan. `BEO-ALL/double-und-adapter-weichen-an-randform-ab` und
  `BEO-ALL/szenario-der-nachweisliste-ohne-fall` traten nicht auf.
- **Folge-Slices:** keine neuen. Die Schnittstelle zu `SEC-29` (f) und die weitere Komposition trägt
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- **Risiken aus §6:** eines eingetreten und geklärt, drei entfallen. Keines bleibt offen.
- **Paarungen:** Der Zielort trägt `seit slice-798`, der Folge-Slice liegt in `open/`, die Kennungen haben ihren Beleg
  im Register. Das Kästchen in §2 setzt die Closure der Welle.
- **Übernahme:** ohne Rebase und ohne Squash, damit die genannten Commits auf `main` liegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert das Testkit
und Tests der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-31 im
[Register](../observations/README.md). Für S7 gilt `BEO-ALL/double-und-adapter-weichen-an-randform-ab`,
für die E2E-Fälle `BEO-ALL/szenario-der-nachweisliste-ohne-fall`. Die Risiken stehen in §6.

Alle berührten Sub-Areas GF.

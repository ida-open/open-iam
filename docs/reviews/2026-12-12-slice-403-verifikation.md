# Verifikation: slice-403 — 2026-12-12

**Gegenstand:** slice-403, Zweig `slice-403`, Stand `796a6fc6e` (Basis `3380d28c3`). Die Nacharbeit des Reviews ist
`f206aef36` (Plan, slice-395 §3) und `796a6fc6e` (drei Fälle zurück im Durchstich, KDoc, Doku, Stempel).

**Prüfgrundlage:** DoD und §3 des Plans mit den Tabellen „Fall → Ziel“, „Im Durchstich verblieben“ und „Durchsicht
der Verdrahtung“; [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
Nr. 2 c), [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md); `SPEC-542` Anm. 10, `SPEC-544`, `SPEC-491`; Review
von slice-403 (F-1 bis F-5, I-1 bis I-3).

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Alle Läufe mit `timeout` und `systemd-run --user --scope -p MemoryMax=…` (Gradle 6G, Skripte 2G bis 3G). Kein
`make gates`, kein ganzer Durchstich. Vor jedem Durchstich-Lauf zeigte `pgrep -ax make` kein `make durchstich*` und
kein `make integration-test*`.

- `bash tools/repo/umzugsbilanz.sh` auf `796a6fc6e`: Exit 0, `PASS`. Basis `3380d28c3`, 1981 Fälle der Basis, 1984 des
  Arbeitsbaums, bilanzpflichtig 12, Befunde 0, Hinweise 2 („Ziel hält alles“ für Typmenge und gleichzeitige
  Prüfungen). 12 sind die 15 Quellfälle ohne die drei verbliebenen.
- `make stempel-check` auf `796a6fc6e`: Exit 0, nennt aber drei Integrations-Einheiten ohne gültigen Stempel (V-1).
- Mutationen im Wegwerf-Arbeitsbaum `../open-iam-s403-verif` auf `796a6fc6e`, je Mutation einzeln, danach
  zurückgesetzt; Baum und Container sind entfernt. Durchstich-Klassen gegen PostgreSQL aus Compose wie
  `tools/repo/durchstich.sh`, gefiltert mit `--tests`.

  | Nr. | Mutation | Lauf | Ergebnis |
  |---|---|---|---|
  | — | keine | `ModelRecalculationPostgresTest` „fehlende Anlage …“ und „Anlage Replay …“, beide Fälle von `MutationRightsBackgroundPostgresTest`, `MutationRightsPostgresTest` „Aktivierung eines Regelpakets …“, `DurchstichTest` „Principal wiederholt Anlage und Änderung …“ | 6 Fälle grün |
  | V1 | `BlfModelComposition`: `provenanceOutbox = null` statt der Outbox der Komposition | `ModelRecalculationPostgresTest` „fehlende Anlage und unabgearbeiteter Urheber einer gelesenen Eingabe sperren Erstbestimmung“ | rot, Zeile 252 (`RETRY` erwartet) |
  | V2 | `Basiskomposition`: `RecalculationRunner` mit `guard = null` statt `guardForRecalculation` | beide Fälle von `MutationRightsBackgroundPostgresTest` | rot beide: „… zugunsten einer anderen Person“ an Zeile 72 (zweiter Schritt nicht `COMPLETED`), „… werden nach zwei Schritten abgewiesen“ an Zeile 120 |
  | V3 | `Basiskomposition`: Ledger des `ObjectComponent` liefert bei `lookup` nie ein Replay | `MutationRightsPostgresTest` „Aktivierung eines Regelpakets …“, `DurchstichTest` „Principal wiederholt …“, `ModelRecalculationPostgresTest` „Anlage Replay …“ | rot allein „Principal wiederholt …“ an Zeile 238; „Aktivierung eines Regelpakets …“ und „Anlage Replay …“ grün |
  | V5 | `RecalculationRightCheck.inputs`: Knoten allein `job.objectId`, ohne die Objekte des Pfads | `:blf-testing:test --tests '*RecalculationAuthorsTest*'` | rot allein „… des gelesenen Endobjekts“, Zeile 56 (`READ_END_AUTHOR in authors`) |

## Belege des Implementers (gelesen)

- `gates4.log` (17:24, nach `796a6fc6e` um 17:21): Lauf bis `stempel-check: Selbstprobe und Stempel gueltig`,
  Umzugsbilanz `PASS` mit 12 bilanzpflichtigen Fällen, `coverage-check` 0 Module unter der Untergrenze.
  `.harness/state/gates-passed.head` des Arbeitsbaums nennt `796a6fc6e`. Derselbe Lauf nennt die drei ungültigen
  Integrations-Stempel aus V-1.
- `mut.log`: 15 Mutationen der Engine bzw. des Prozesskerns, je ein Unit-Fall; 14 rot, „urheber-endobjekt“ grün vor
  `5b3d55f10`. Das Review hat dieselbe Mutation auf `5b3d55f10` rot gesehen (R2); V5 oben ist die zweite.
- `k-base.log`, `k-K1.log` bis `k-K3.log` mit `kmut.py` und `krun.sh`: Basislauf der drei verbliebenen Fälle grün; K1
  (Frist `Duration.ZERO`) rot in „Nachholen bindet …“ an Zeile 48, K2 (Gruppengröße
  `RuleActivationWork.DEFAULT_GROUP_SIZE`) rot in „gesperrter Mandant …“ an Zeile 84 (`WorkResult(1, true)`), K3
  (auditierende Hülle um `authorization` vor `processQueries`) rot in „der Prozessport …“ an Zeile 603 (Zahl der
  Auditzeilen). Der Wegwerf-Arbeitsbaum der K-Läufe ist entfernt, sein Stand ist nicht mehr feststellbar. Das trägt
  den Beleg trotzdem: `Basiskomposition.kt`, `RecalculationCatchupDurchstichTest.kt` und `CalculationGraphFixture.kt`
  sind zwischen `3380d28c3` und `796a6fc6e` unverändert, und `ProzessTest.kt` unterscheidet sich allein um den
  entfernten Fall „Mandant des Aufrufs“.

## Nachschau zum Review

### F-1 und F-2: behoben

Die drei Fälle stehen wortgleich zum Stand `3380d28c3` im Durchstich. `git diff 3380d28c3..796a6fc6e` nennt
`RecalculationCatchupDurchstichTest.kt` und `CalculationGraphFixture.kt` (mit `suspendTenant`, Zeile 147) nicht;
in `ProzessTest.kt` entfällt allein „der Aufruf fuer einen Mandanten fuehrt keine Instanz eines anderen aus“, der Fall
„der Prozessport …“ ist unberührt. K1 bis K3 sind rot; die Verdrahtung von Frist, Gruppengröße und Lesesicht ohne Audit
hält damit wieder eine Stufe. slice-395 §3 nennt die drei Fälle.

### Tabelle „Durchsicht der Verdrahtung“

| Quellfall | Halter laut Plan | Urteil |
|---|---|---|
| Nachholen in Gruppen, Gesperrter Mandant | Fall bleibt im Durchstich | trägt (K1, K2) |
| Brokerfälle | keine Zusicherung über die Komposition | trägt: `BrokerIntakePostgresFixture` baute `BrokerMessageIntake` ohne Komposition |
| Anlagenachweis | „fehlende Anlage …“ | trägt (V1). Der Quellfall lief über `BlfModelComposition`, der Halter auch. |
| Eingebettete Relation, `ADVANCE` und Audit | „Aktivierung eines Regelpakets …“ | trägt: Der Halter fährt `Basiskomposition` über `replica` und prüft `ADVANCE`, Relation, Aufträge, Outbox und `EXECUTED`. |
| Eingebettete Relation, Replay über das Ledger | „Anlage Replay …“ | **trägt nicht** (V-3). „Anlage Replay …“ fährt `BlfModelComposition` mit eigenem Ledger und bleibt unter V3 grün. Das Ledger von `Basiskomposition`, über das der Quellfall lief, hält `DurchstichTest` „Principal wiederholt Anlage und Änderung nach Inhaltsvergleich und erneuter Erlaubnis“ (V3 rot). Ein Verlust entsteht nicht, die Zelle nennt den falschen Halter. |
| Urheber der Kante, des Endobjekts, Erstbestimmung | „Neuberechnung und Prozess wirken … anderen Person“ | trägt (V2): Ohne den Wächter der Komposition ist der genannte Halter rot, der zweite Fall der Klasse auch. Welche Urheber ein Ereignis trägt, entscheidet die Engine (`RecalculationRightCheck`), und das hält `RecalculationAuthorsTest` (V5, `mut.log`). |
| Cleanup, Dispatch-Wartezeit | keine | trägt: Kern bzw. Worker im Fall gebaut |
| Mandant des Aufrufs | „Anlage einer zutreffenden Identitaet …“ | trägt nach dem Quelltext: Der Halter fährt `app.processes` und prüft die Zuweisung des Handlers der Komposition. Die Mandantenwahl im Lauf ist Kernlogik, die `ProcessWorkTest` hält. |
| Prozessport | Fall bleibt im Durchstich | trägt (K3) |

**Lesen oder Mutation.** Für die drei offenen Zeilen genügte das Lesen nicht. Die Klasse „Abdeckung beim Umzug
verloren“ tritt in der Welle zum dritten Mal auf. F-1 dieses Reviews war eine Halter-Zelle, die beim Lesen trug und
bei der Mutation nicht. Deshalb sind V1 bis V3 gefahren.

### F-3 bis F-5: behoben

- **F-3.** Die Rest-Zellen nennen „fehlende Anlage …“ und `MutationRightsBackgroundPostgresTest` „Neuberechnung und
  Prozess …“. Zur Tragfähigkeit siehe V1 und V2.
- **F-4.** Das KDoc von `ProcessInstanceQueriesTest` nennt `SPEC-491`.
- **F-5.** `docs/developer/bauen-und-testen.md` hat einen Absatz zu den sieben Klassen und nennt, was `make durchstich`
  an Verdrahtung hält. Die Zeile `make test` in `harness/README.md` nennt „Broker“. Die Zelle stimmt noch:
  „Objekte“ und „Schreiben“ sind weiter als „Objektports“ und „Schreibphasen“, sagen aber nichts Falsches, und die
  Zelle ist eine Aufzählung von Themen, keine vollständige Liste. Das Nachholen nennt sie nicht eigens, es fällt unter
  „Aufträge“. Die Zelle hat 202 Zeichen zwischen den Trennern; `make docs-check-host` meldet 0 Befunde.

### I-3: Endobjekt-Fall und DoD Nr. 2

Ja, für den Endobjekt-Fall ist DoD Nr. 2 erfüllt, und zwar in beiden Fassungen der Zeile. Die Fassung bis
`5b3d55f10` verlangte eine Mutation, die den Durchstich-Fall rot machte und im Unit-Fall rot ist. V5 nimmt dem
Rückschreiben die Objekte des Pfads. Damit fehlt `READ_END_AUTHOR`, an dem auch der Quellfall
(`assertTrue(READ_END_AUTHOR in authors)`) rot würde, und der Unit-Fall ist rot. Die Fassung ab `f206aef36` verlangt
„je Unit-Fall eine Mutation rot“. Das belegen R2 des Reviews und V5. `5b3d55f10` fügt mit `OTHER_END_AUTHOR` eine
Zusicherung hinzu, die der Quellfall nicht hatte. Das ist kein neuer Fall im Sinne von §1, sondern eine schärfere
Prüfung desselben Falls.

Die Änderung der DoD-Zeile selbst ist ein Befund (V-2).

## DoD

1. **15 Fälle in `blf-testing`, Quellsatz, slice-395: erfüllt.** Die sieben Klassen stehen im Test-Task von
   `blf-testing`. Die Doubles kommen aus den Test-Fixtures; lokal sind nur Ports ohne Vertragsfälle (Review I-2). Die
   12 Fälle aus „Fall → Ziel“ fehlen im Quellsatz (Umzugsbilanz `PASS`). Die drei verbliebenen und die zwei
   umgestuften stehen mit voller Prüfung im Durchstich, und slice-395 §3 nennt alle fünf.
2. **Kein Verlust beim Umzug: erfüllt bis auf eine Halter-Zelle (V-3).** §3 nennt je Fall Quelle, Ziel und
   Zusicherungen mit Entsprechung; die Durchsicht nennt je Quellfall die Verdrahtung und einen Halter. Mutationen: 15
   je Unit-Fall (`mut.log`, R2, V5), K1 bis K3 je verbliebener Verdrahtung. V1 bis V3 prüfen die Halter der übrigen
   Verdrahtung. Jede Zusicherung über die Komposition hat einen Fall, der unter ihrer Mutation rot wird. Allein die
   Zelle zum Replay über das Ledger nennt den falschen Fall.
3. **`make gates` grün: erfüllt auf `796a6fc6e`.** Durchstiche und das Aggregat der Integration sind Sache der
   Closure, siehe V-1 und V-4.
4. **Review: erfüllt.** `docs/reviews/2026-12-12-slice-403-review.md`.
5. **Doku-Update: erfüllt.** `harness/README.md`, `harness/sensors/durchstich.md`, `docs/developer/bauen-und-testen.md`.
6. **Closure-Notiz, Register, Risiken, Paarungen: offen.** Sache der Closure.

Abgleich mit „Ausdrücklich NICHT“ (§1) und den Grenzen der Vorgänger: Keine DoD-Zeile sagt etwas zu, das dort
ausgeschlossen ist. „Keine neuen Fälle“: Die Zusicherung zu `OTHER_END_AUTHOR` schärft einen bestehenden Fall. „Kein
Umbau des Hauptcodes“: Der Diff ändert unter `src/main` nichts. „Keine Untergrenze anheben“: `tools/repo/coverage/`
ist unberührt.

## Befunde der Verifikation

### V-1 — Integrations-Stempel ungültig (Closure)

`make stempel-check` nennt auf `796a6fc6e` drei Einheiten ohne gültigen Stempel:

- `integration-blf-archive-postgresql-jdk21`
- `integration-blf-persistence-postgresql-jdk21`
- `integration-open-iam-connector-keycloak-jdk21`

Nach der Regel der Verifikation ist das ein Befund. DoD Nr. 3 verlangt an der Closure ohnehin das Aggregat der
Integration. Vor dem Gang nach `main` läuft `make integration-test`, die geschriebenen Stempel werden committet, und
danach nennt `make stempel-check` keine Einheit mehr. Der Code ist davon nicht betroffen.

### V-2 — DoD Nr. 2 nach dem Review geändert, ohne dass der Plan es nennt (LOW)

`f206aef36` ersetzt „je Fall wird eine Mutation, die den Durchstich-Fall rot machte, im Unit-Fall rot beobachtet“ durch
„je Unit-Fall wird eine Mutation rot beobachtet, je verbliebener Verdrahtung eine Mutation der Komposition im
Durchstich-Fall“. Die neue Fassung ist für die Verdrahtung strenger und für den Unit-Fall schwächer: Sie verlangt
nicht mehr, dass die Mutation auch den Quellfall rot machte. Die Commit-Meldung sagt dazu „DoD Nr. 1 und 2 sagen zu,
was gilt“, §3 und §7 sagen nichts. Für diesen Slice folgt kein Verlust, denn V5 erfüllt auch die alte Fassung für den
Fall, an dem sie zählte (I-3). Die Closure-Notiz nennt die Änderung und ihren Grund. Eine DoD-Zeile, die nach dem
Review schwächer wird, gehört vor den Code und ist kein Nebenprodukt der Nacharbeit.

### V-3 — Halter-Zelle zum Replay über das Ledger nennt den falschen Fall (LOW, Klasse wiederholt)

„Durchsicht der Verdrahtung“, Zeile „Eingebettete Relation“, und die Rest-Zelle derselben Zeile in „Fall → Ziel“
nennen `ModelRecalculationPostgresTest` „Anlage Replay und offener Wert tragen denselben originaren Auftrag im
Outbox-Commit“ als Halter für das Replay über das Ledger der Komposition. Der Quellfall rief `app.commands` von
`Basiskomposition` zweimal. Der genannte Fall fährt `BlfModelComposition`, die ein eigenes `DefaultCommandLedger`
baut. V3 nimmt dem Ledger von `Basiskomposition` das Replay: Der genannte Fall bleibt grün, rot wird `DurchstichTest`
„Principal wiederholt Anlage und Änderung nach Inhaltsvergleich und erneuter Erlaubnis“. Ein Verlust entsteht nicht.

Das ist dieselbe Klasse wie F-3 des Reviews („Rest-Zelle nennt einen Halter, der den Rest nicht prüft“), und sie
überstand die Nacharbeit. Verlangt ist deshalb die vollständige Abdeckung der Klasse, keine Einzelkorrektur. Diese
Verifikation hat sie geliefert: Jede Zeile der Durchsicht mit einer Zusicherung über die Komposition ist durch eine
Mutation der Komposition belegt (K1 bis K3, V1 bis V3). Die übrigen Zeilen bauen ihren Gegenstand ohne Komposition.
Nur diese eine Zelle ist falsch. Die Korrektur ist ein Nachtrag im Plan (unten Nr. 3). Sie sperrt nicht und braucht
keine weitere Nachschau.

### V-4 — `main` ist weitergegangen (Closure)

`main` steht auf `3802715c9`. Seit der Basis haben slice-406 und die Antworten auf R-6 für slice-395 unter anderem
`docs/plan/planning/open/slice-395-…` §3 (+58 Zeilen) und `harness/sensors/durchstich.md` geändert. Beide ändert
auch dieser Slice. Nach dem Zusammenführen prüft die Closure, dass die Ergänzung in slice-395 §3 (zwei umgestufte und
drei verbliebene Fälle) vollständig steht. Dann laufen `make gates`, die drei Durchstiche und `make integration-test`
auf dem Stand, der nach `main` geht.

### I-1 — „wortgleich in §3 dort“ (INFO)

„Im Durchstich verblieben“ sagt, slice-395 nenne die Fälle „wortgleich“. Die Fallnamen sind wortgleich. Die Spalte
der Verdrahtung ist in slice-395 knapper gefasst, ohne Abweichung im Gehalt: Bei der Frist fehlt
„(`recalculationCatchup` der Komposition)“, die Lesesicht ist zusammengefasst. Das ist kein Befund.

## Plan gegen Code

Code und Plan stimmen in Fällen, Zielen und Rest-Zellen überein. Die Umzugsbilanz bestätigt die 12 Zeilen, der
Quelltext die drei verbliebenen und die zwei umgestuften Fälle. Abweichungen:

- V-3: eine Halter-Zelle nennt den falschen Fall.
- Die Datei-Tabelle in §3 nennt `docs/developer/bauen-und-testen.md` und `harness/README.md` nicht, die der Diff
  ändert (F-5), und auch nicht `docs/reviews/`.
- §3 nennt „slice-395 … wortgleich“ (I-1).

Nachzutragen an der Closure:

1. §7: Mutationen mit Stand und Ergebnis: `mut.log`, R2 und V5 je Unit-Fall, K1 bis K3, V1 bis V3. Dazu Exit und
   Commit der drei Durchstiche, `make integration-test` und `make stempel-check` ohne genannte Integrations-Einheit
   (V-1).
2. §7: die Änderung der DoD Nr. 2 mit Grund (V-2).
3. §3, Zeile „Eingebettete Relation“ in „Durchsicht der Verdrahtung“ und die Rest-Zelle derselben Zeile in
   „Fall → Ziel“: Für das Replay über das Ledger nennen sie `DurchstichTest` „Principal wiederholt Anlage und Änderung
   nach Inhaltsvergleich und erneuter Erlaubnis“ statt „Anlage Replay …“ (V-3). Danach läuft
   `bash tools/repo/umzugsbilanz.sh` erneut. Die Datei-Tabelle bekommt `harness/README.md` und
   `docs/developer/bauen-und-testen.md`.
4. §7: die Finding-Klassen des Reviews; „Abdeckung beim Umzug verloren“ zählt auf
   `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren`. Dazu die Ausgänge der drei Risiken aus §6: Das zweite ist
   eingetreten (F-1, F-2) und behoben, das erste und dritte sind entfallen.

## Verdikt

**DoD-konform bis auf die Closure-Pflichten und einen Nachtrag im Plan; ADR und Spec gefolgt.** Die 15 Fälle laufen
als Unit-Fälle gegen die gebundenen Doubles ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md)
Nr. 1 a),
[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
Nr. 2 b)). Die zwei Fälle mit Modellkatalog und `blf-policy` bleiben nach Nr. 2 c) im Durchstich. Die Umzugsbilanz
nach [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md) und `SPEC-544` ist `PASS`. `SPEC-491` Nr. 3 hält wieder
der Durchstich (K3). F-1 bis F-5 sind behoben. Die drei Fälle stehen wortgleich zur Basis im Durchstich, und jede
Zusicherung über die Komposition hat einen Fall, der unter ihrer Mutation rot wird.

Nicht merge-blockierend: V-2 und V-3 (LOW) und I-1. Offen für die Closure:

- Nachträge 1 bis 4;
- V-1: `make integration-test`, danach `make stempel-check` ohne genannte Integrations-Einheit;
- V-4: Zusammenführen mit `main` und Prüfung von slice-395 §3;
- `make gates`, die drei Durchstiche und das Aggregat der Integration auf dem Stand, der nach `main` geht.

Keiner dieser Punkte verlangt eine Änderung am Code.

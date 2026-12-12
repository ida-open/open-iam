# Verifikation: slice-401 — 2026-12-12

**Gegenstand:** slice-401, Zweig `slice-401`, Stand `ba152851d` (`main` hineingemergt). `ba152851d` ändert gegenüber
`8608a5408` allein den Plan.

**Prüfgrundlage:** DoD und §3 des Plans, [ADR-0106](../plan/adr/0106-steuerbare-uhr-im-testkit.md) mit den Stellen
aus `Schärft:` (`SPEC-299` Nr. 2 d), `SPEC-087`, `SPEC-111`, `SPEC-082`), Review von slice-401 (F-1 bis F-7),
[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Alle Läufe im Wegwerf-Arbeitsbaum `../open-iam-s401-ver` auf `ba152851d`, mit `MemoryMax=6G`; Gradle-Läufe mit
`timeout 300`. Der Arbeitsbaum ist entfernt.

- `make stempel-check` auf dem reinen Stand: Exit 0, 110 s. `test`: 45 von 47 Einheiten übernommen, Stichprobe
  `test-open-iam-domain-jdk21` und `test-open-iam-testing-jdk21` PASS; die drei Fixture-Sätze übernommen. Der Lauf
  nennt fünf Einheiten mit ungültigem Stempel: `ddl-blf-archive-postgresql`, `ddl-blf-persistence-postgresql`,
  `integration-blf-archive-postgresql-jdk21`, `integration-blf-persistence-postgresql-jdk21`,
  `integration-open-iam-connector-keycloak-jdk21` (V-1).
- `:blf-testing:test` und `:blf-testing:testJdk25` mit `--rerun-tasks` auf dem reinen Stand: Exit 0. Summe der
  JUnit-Berichte: 17,0 s (JDK 21) und 17,0 s (JDK 25), 25 Suiten; längste Suite `ManualContractClockTest` 3,4 s.
- Mutation M1, Uhr ohne Wandzeit-Schranke (`if (left <= 0)` in `drive` nie wahr), `ManualContractClockTest`:
  Exit 1 nach 223 s. Rot: „Double, das nie liefert“, „Faden, der außerhalb der Uhr blockiert“ und „Faden, der ohne
  Warten kreist“, je am `@Timeout` von 60 s; die zwei übrigen Fälle grün. Die Test-JVM lief über 2 min mit bis zu
  190 % CPU; `jstack` zeigt die Fäden der abgelaufenen Fälle weiter in `drive`, ohne Schranke kreisend. Das ist die
  Wirkung der Mutation, kein Hänger: Jeder Fall endete an seiner Vorgabe, die JVM endete von selbst.
- Mutation M2, Uhr ohne Wecken (`wakeAll` setzt die Fristen der Fäden nicht zurück), `ManualContractClockTest` und
  `EngineContractsTest`: am `timeout 300` beendet. Rot: „wartender Faden wacht an seiner Frist auf“ mit
  `ContractError` an der Schranke, „gestarteter Faden … endet an der Zeitvorgabe“ am `@Timeout` von 10 s,
  `EngineContractsTest` mit Fehlschlägen je Fall. CPU der Test-JVM unter 5 %; `jstack` zeigt den Test-Faden in
  `drive` auf `awaitNanos`, begrenzt durch die Schranke von 20 s je Warten. Kein Busy-Wait, kein Hänger; nach dem
  Abbruch blieb keine JVM des Arbeitsbaums stehen.
- `SOLID-ZEIT-01`, Mutation: `latch.await(1, TimeUnit.SECONDS)` in `EventTriggerTest` (blf-process),
  `Thread.sleep(5)` in `EngineContractSupport.kt` (Testkit, `src/main`), `MILLISECONDS.sleep(5)` nach statischem
  Import in `AssignmentGateTest` (open-iam-access). `make solid-check`: Skript Exit 1, drei `FAIL` an genau diesen
  Zeilen, dazu `PASS ZEIT-POLICY-BUDGET`. Derselbe Lauf auf dem reinen Stand: Exit 0, ein Befund, die gedeckte
  Ausnahme.

Nicht gefahren: Durchstiche, `make integration-test`, `make gates` (Closure).

## DoD

- **Uhr und Scheduler in der API von `blf-testing`, Zone umgestellt, Spec nachgezogen, Integrationsstufe grün:**
  am Code erfüllt, die letzte Zusage ist **unbelegt** (V-1). `ContractClock` mit `wall()` und `ManualContractClock`
  in `src/main`; die Mutationen M1 und M2 zeigen, dass die Fälle der Uhr ihre Aussage tragen. Die Fälle gegen die
  echten Adapter haben auf dem Kopf keinen gültigen Stempel.
- **`SOLID-ZEIT-01` mit `ARCH-NEG-32`, Mutationsprobe Exit 1:** erfüllt. Eigene Mutation oben; `Z01` bis `Z10` in
  `tools/repo/solid/fixtures/erwartet.txt`; der Stempel `fixtures-solid-check` wird übernommen. Die einzige Ausnahme
  `ZEIT-POLICY-BUDGET` steht in `tools/repo/solid/ausnahmen.txt`, begründet (Budget des Produktivcodes nach
  `SPEC-385` Nr. 6, außerhalb der Zone nach Nr. 3 a) der ADR) und befristet bis 2027-06-30; §7 muss sie nennen.
- **Messung, `blf-testing` ≤ 30 s je JDK:** erfüllt. Eigene Messung 17,0 s / 17,0 s; die Berichte im Arbeitsbaum des
  Zweigs (Lauf 09:34) 17,7 s / 15,8 s. Hinweis V-2 zur Messdatei.
- **`make gates` grün:** belegt für `8608a5408` (Protokoll des Implementers, Exit 0 in 119 s, `contract-test` 556
  PASS); `ba152851d` ändert allein den Plan, die Test-Stempel werden übernommen. Der Lauf auf dem Stand nach `main`:
  Closure.
- **Review-Report:** erfüllt, `docs/reviews/2026-12-12-slice-401-review.md`.
- **Doku bei öffentlichem Vertrag:** erfüllt. `docs/user/eigenen-adapter-schreiben.md` (Wahl der Uhr),
  `harness/sensors/solid-check.md` (Regel, `Z01` bis `Z10`, Grenze), `harness/README.md` §Sensors (beide Zeilen,
  ohne Zahl aus dem Bestand), Hilfetext von `make solid-check`.
- **Closure-Notiz, Register, Risiken, Paarungen:** offen, Pflichten der Closure.

Abgleich mit „Ausdrücklich NICHT“ in §1: Keine DoD-Zeile sagt Umstellung der Integrationsstufe, Wartezeit im
Produktivcode, Regel in a-check oder weitere Test-JVMs zu; der Diff baut nichts davon.

## Review-Befunde

- **F-1:** behoben. `Wartezeit.java` und `solid-check.sh` erkennen `sleep` auf statisch importierter Einheit und ohne
  Empfänger nach statischem Import aus `Thread`; Beispiele `Z07` bis `Z10`; `SPEC-111` und Sensor-Beschreibung
  nennen beides, den Import unter Alias als Grenze. Eigene Mutation mit `MILLISECONDS.sleep` rot.
- **F-2:** behoben. `SPEC-087` schränkt die Wandzeit-Schranke auf das Warten fremder Fäden ein und sagt für
  gestartete Fäden die Zeitvorgabe des Testlaufs; der neue Fall in `ManualContractClockTest` zeigt es, M2 macht ihn rot.
- **F-3:** behoben. Keine hinzugefügte Zeile in `src/main` über 120 Zeichen.
- **F-7:** behoben. Der Hilfetext von `make solid-check` nennt `SOLID-ZEIT-01`.
- **F-4 bis F-6:** im Plan §3 angenommen; F-4 geht an der Closure in `BEO-ALL/flackernder-fall-unter-last`.

## Spec-Decke und Sensorzeilen

Der Diff an `spec/specification.md` nennt keine ADR, keinen Slice, keine Welle und keinen Commit; die Historienzeile
nennt allein `SPEC-*`. Die Schärfungen aus `Schärft:` sind da: `SPEC-299` Nr. 2 d) (1) (Uhr im Aufbau), `SPEC-087`
(Warten auf der Uhr), `SPEC-111` (`SOLID-ZEIT-01`), `SPEC-082` (`ARCH-NEG-32`). `harness/README.md` §Sensors und
`harness/sensors/solid-check.md` sind im selben Zweig nachgezogen (`AGENTS.md` §4).

## Befunde

### V-1 — Integrationsstufe ohne gültigen Stempel (blockiert die Closure)

`make stempel-check` auf `ba152851d` nennt drei Integrations- und zwei Generator-Einheiten mit ungültigem Stempel
(Liste oben). Der Zweig ändert das Testkit, auf dem die Integrationsfälle laufen, und die Testquellen von
`open-iam-connector-keycloak`; kein Commit des Zweigs schreibt einen Stempel unter `stempel/integration-*` oder
`stempel/ddl-*`. Damit ist die Zusage der ersten DoD-Zeile „die Fälle gegen die echten Adapter in der
Integrationsstufe bleiben grün“ nicht belegt, und nach §Übergang von
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) ist eine solche Einheit an der Closure ein Befund.
Auflösung: `make integration-test` auf dem Stand, der nach `main` geht, die Stempel committen und den Lauf in §7
nennen.

### V-2 — Nachher-Messung vor dem letzten Stand der Uhr (Hinweis)

Die Nachher-Werte in `messung.txt` (12,7 / 9,5 s und 13,5 / 11,6 s; `make gates` 172 / 177 s) entstanden um 07:53,
vor `0f5b27085` bis `8608a5408`, die Uhr, Schranke und Fälle noch änderten. Auf dem Kopf sind es 17,0 / 17,0 s
(eigener Lauf) und 17,7 / 15,8 s (Berichte des Zweigs), weiter unter 30 s. §7 nennt Dauern des Stands, der nach
`main` geht, oder sagt, welcher Stand gemessen ist. Nicht blockierend.

## Verdikt

**DoD am Code erfüllt; Closure blockiert durch V-1**, bis `make integration-test` die fünf Einheiten auf dem Stand nach
`main` gestempelt hat. Kein Hänger: Fehlen Schranke oder Wecken der Uhr, enden die Fälle rot an Schranke oder
Vorgabe, die Test-JVM endet. F-1, F-2, F-3 und F-7 sind behoben, F-4 bis F-6 angenommen. V-2 geht als Hinweis an §7.

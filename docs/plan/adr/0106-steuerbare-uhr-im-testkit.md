# ADR-0106: Steuerbare Uhr im Testkit, Wanduhr allein für echte Adapter

**Status:** Accepted

**Datum:** 2026-12-12

**Autor:** Claude (Architect)

**Supersedes:** —

**Bezug:**
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) (Testkit für Autoren eigener
Adapter), [ADR-0102](0102-teststufen-unit-integration-e2e.md) (Teststufen),
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) (Stempel je Prüfeinheit),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) (a-check, keine Ausnahme),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md) (Träger von `solid-check`)

**Schärft:**
[`SPEC-299`](../../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)
(Nr. 2 d), Mittel des Aufrufers: Uhr der Fälle),
[`SPEC-087`](../../../spec/specification.md#spec-087--asynchronität-fehler-und-recovery) (Warten des Runners),
[`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix) (neue Regel `SOLID-ZEIT-01`),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures) (neuer Fall `ARCH-NEG-32`). Diese
ADR ändert keine Spec-Datei; die Schärfungen landen mit dem umsetzenden Slice.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

`make test` schläft. `blf-testing` braucht rund 285 s je JDK bei einem Median von 1 ms je Fall; die Zeit fällt in
`ContractViolationTest`, `EngineContractViolationTest`, `EngineContractsTest`, `ContractGateTest` und den
Lifecycle-Fällen an. Ursachen: `ContractTiming` (`waitWindow` 300 ms je Abwesenheitsbeweis, `deadline` 10 s),
`settle()` und `Thread.sleep` in `EngineContractSupport.kt`, Fristen in den Speicher-Doubles (`MemoryLocks`,
`MemoryBroker`, `MemoryLifecycleParticipation`), `shutdown(Duration.ofSeconds(5))` und `await(…, SECONDS)`. Die
Unit-Stufe läuft bei jeder Änderung an Kern oder API neu; das kostet jeden Slice rund zehn Minuten bei untätigem
Rechner. `SPEC-087` verbietet fixe `sleep()`-Wartezeiten als Synchronisation schon heute; kein Gate hält das.

Ein Double hält keinen fremden Prozess. Ob es eine Aufgabe blockiert, entscheidet allein sein Code; die Wanduhr misst
dort nichts, was eine steuerbare Uhr nicht genauso zeigt. Gegen PostgreSQL, Keycloak oder einen Broker ist die Zeit
echt.

**Reichweite von a-check.** `.a-check.yml` nimmt `**/src/test/**`, `**/src/testFixtures/**` und
`**/src/integration/**` global aus, und für `architecture-check` gibt es nach
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) und `SPEC-080` keine Ausnahme. Den Ausschluss zu
heben, stellte jede Testquelle unter alle Schicht- und Technikregeln; eine Ausnahmedatei ist dort verboten. a-check
trägt die Regel nicht. `solid-check` liest Test- und Hauptquellen, führt den Ausnahmevertrag nach `SPEC-080`
(`tools/repo/solid/ausnahmen.txt`, mit Ablauf), Beispiele in `make solid-fixtures` und Berichte nach `SPEC-081`. Es ist
die kleinste Ersatzprüfung.

## Entscheidung

1. **Zeit wird im Testkit injiziert.**
   - a) `blf-testing` führt in seiner öffentlichen API eine Uhr der Fälle `ContractClock` mit Zeitpunkt, Warten mit
     Frist und Start von Hintergrundarbeit (Scheduler), dazu zwei Umsetzungen: `ContractClock.wall()` und
     `ManualContractClock`. `ContractTiming` bekommt das Feld `clock` mit Vorgabe `wall()`; ein Aufrufer, der es nicht
     setzt, verhält sich wie bisher. Die Fixture-Schnittstelle nach `SPEC-299` Nr. 2 d) (1) reicht die Uhr des Aufbaus
     an den Fall; der Aufrufer wählt sie mit seinem Adapter.
   - b) Jedes Warten des Testkits (`waitWindow`, `deadline`, `settle`, Shutdown-Frist, Hintergrundarbeit der Fälle)
     geht über `timing.clock`. Mit `ManualContractClock` stellt ein Abwesenheitsbeweis die Uhr um `waitWindow` vor:
     `advance` kehrt zurück, wenn jeder über die Uhr gestartete Faden auf der Uhr wartet oder fertig ist, und weckt
     dann die fälligen. Ein Faden, der außerhalb der Uhr blockiert, hält `advance` bis zu einer festen Wandzeit-Schranke
     der Uhr; danach ist der Fall `ERROR` nach `SPEC-087`, nie `PASS`.
   - c) Die Speicher-Doubles laufen auf `ManualContractClock`; ihre Sperren, Fristen und Verzögerungen warten auf ihr.
   - d) Die Uhr der Fälle ist nicht die fachliche Uhr des Adapters (`setNow`, `SPEC-299` Nr. 2 d) (2) c)); beide
     bleiben getrennt.
2. **Wanduhr allein für echte Adapter.** Fälle gegen PostgreSQL, Keycloak oder Broker laufen mit `wall()` in der
   Integrations- oder E2E-Stufe ([ADR-0102](0102-teststufen-unit-integration-e2e.md)). Die Unit-Stufe nutzt
   `ManualContractClock`. Ein positives Warten (etwas geschieht) wartet in Testquellen ohne Frist; gegen Hänger setzt
   der Test-Task eine Vorgabe `junit.jupiter.execution.timeout.default` an einer Stelle in `build-logic/`.
3. **Fitness Function: `SOLID-ZEIT-01` in `make solid-check`.**
   - a) Zone: `**/src/test/**`, `blf/testing/*/src/main/**`, `iam/testing/*/src/main/**` — damit Testkit, Fälle und
     Doubles. Nicht in der Zone: `src/integration`, `referenzanwendung/src/durchstich`, `src/messung` und
     Hauptquellen außerhalb des Testkits.
   - b) Verboten: `Thread.sleep`, `TimeUnit.<Einheit>.sleep`, ein Aufruf `settle(` und `await`, `get`, `poll`,
     `tryAcquire`, `tryLock`, `awaitTermination` mit einem Argument `TimeUnit` oder `Duration`. Kotlin über den
     Syntaxbaum von Konsist wie `SOLID-SUP-01`, Java über Textmuster.
   - c) Die Umsetzung von `ContractClock.wall()` ist der einzige Ort, an dem das Testkit auf der Wanduhr wartet; die
     Regel nennt diese eine Datei als Träger, sie ist keine Ausnahme.
   - d) Jede weitere Stelle braucht eine Ausnahme nach `SPEC-080` in `tools/repo/solid/ausnahmen.txt` mit Begründung
     und Ablauf.
   - e) Beispiel `ARCH-NEG-32` in `make solid-fixtures`: je ein Treffer der Muster aus b) in Kotlin und Java, eine
     gedeckte Ausnahme, die Datei nach c) und ein `await()` ohne Frist ohne Befund. Das folgt Nr. 1 der
     [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) sinngemäß für `solid-check`.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Fristen nur kürzen | Kleinster Diff | Jeder Abwesenheitsbeweis schläft weiter; kurze Fenster flackern unter Last; nichts hält den nächsten `sleep` fern |
| B — mehrere Test-JVMs je Task | Ohne Änderung an Fällen | Teilt die Wartezeit nur auf; mehr Speicher je Lauf, vgl. den Speicherabbruch vom 2026-12-10; gemeinsame Zustände der Doubles prüfen |
| C — Fälle in die Integrationsstufe | Unit-Stufe sofort schnell | Die Fälle gegen Doubles verlören ihren Lauf bei jeder Änderung an Kern und API; die Zeit wanderte nur |
| D — nichts tun | Kein Aufwand | Rund zehn Minuten je Slice, wachsend mit jedem Fall |
| **E — steuerbare Uhr im Testkit, Regel in `solid-check` (gewählt)** | Abwesenheit wird ohne Wandzeit bewiesen; deterministisch; die Regel hält neue Fälle fern | Testkit-API wächst; Doubles werden umgebaut; `advance` braucht Ruheerkennung |
| E mit a-check als Prüfer | Ein Prüfer für Textmuster | Testquellen ausgeschlossen, keine Ausnahme ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f)) |

## Konsequenzen

- Positiv: Ein Abwesenheitsbeweis gegen ein Double kostet keine Wandzeit; flackernde Fenster unter Last entfallen.
- Negativ: `ContractTiming` ist eine `data class`; das neue Feld ändert ihre ABI. `make api-compatibility-check`
  weist es wie jede Änderung der öffentlichen API aus (`SPEC-299` Nr. 1).
- Negativ, akzeptiert: Die Regel ist textuell. Ein Warten über eine eigene Hilfsfunktion mit anderem Namen trifft sie
  nicht; das hält das Review. Grund: Der Syntaxbaum kennt keine Typen, und eine Typauflösung im Prüfer wäre ein eigener
  Build.
- Negativ, akzeptiert: Produktivcode mit Wartezeit (Worker) bleibt außerhalb der Zone; seine Tests setzen die Wartezeit
  über den vorhandenen Parameter.
- Folgepflicht: der umsetzende Slice — Uhr und Doubles, Umstellung der Fälle, Regel mit Beispiel, Spec-Stellen aus
  `Schärft:`, `harness/sensors/solid-check.md`, Messung vorher und nachher.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Konsist (Kotlin), Textmuster (Java) im Prüfer von `solid-check` | `SOLID-ZEIT-01` nach Nr. 3; Befund `FAIL` ohne gültige Ausnahme, Exit 1 | `make solid-check` |
| Beispiel `ARCH-NEG-32` | Befundmenge nach Nr. 3 e) | `make solid-fixtures` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- `blf-testing` in einem Lauf von `make test` je JDK mehr als 30 s braucht (Summe der JUnit-Berichte);
- `tools/repo/solid/ausnahmen.txt` mehr als drei Ausnahmen zu `SOLID-ZEIT-01` führt;
- a-check Testquellen mit einem Ausnahmevertrag prüfen kann oder
  [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) abgelöst wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-12 | Proposed | — |
| 2026-12-12 | Accepted durch den Menschen | — |
| 2026-12-12 | Teilweise abgelöst in Nr. 3 a) (Zone von `SOLID-ZEIT-01`) | [ADR-0108](0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) |

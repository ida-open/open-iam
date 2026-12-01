# CO-001: architecture-fixtures außerhalb von `make gates`

**Status:** Aufgelöst.

**Datum angelegt:** 2026-12-01. **Letzte Prüfung:** 2026-12-01. **Aufgelöst:** 2026-12-01.

**Betroffenes Gate:** `make architecture-fixtures` (Teil von `make gates`).

**Geltungsbereich:** das Target `architecture-fixtures` in `repo.mk`; `make architecture-check` bleibt in `make gates`.

**Folge-Slice:** `slice-047` (Rest des Architektur-Gates; wird mit der Folge-ADR zu
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) angelegt).

Regeln: Baseline-Regelwerk `modul-07-carveouts.md` §Ziel-Form: Carveout — ein
Carveout braucht immer einen Auflösungs-Trigger **und** einen Folge-Slice.

---

## Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — technische Begründung, keine
„noch nicht geschafft"-Aussagen.

`architecture-fixtures` prüft den Prüfer, nicht den Code: Jede der 48 Fixtures baut eine Kopie des Arbeitsbaums und
fährt darin `architecture-check` mit einem frischen Gradle-Lauf, der `build-logic` jedes Mal neu übersetzt. Gemessen
am 2026-12-01 auf einem ruhigen Rechner: 644 s von rund 650 s eines `make gates`; a-check selbst kostet 0,4 s je Lauf,
ein frischer Gradle-Lauf 25,6 s. Der Prüfer ändert sich selten, `make gates` läuft bei jedem Turn eines Agenten. Ein
Gate von elf Minuten bindet die Arbeit an Gates statt am Framework.

Die Fixtures selbst bleiben bestehen und lauffähig; nur ihre Aufnahme in `make gates` ruht. `make architecture-check`
auf dem echten Code bleibt in `make gates`.

## Handregel bis zur Auflösung

Wer den Prüfer ändert, fährt `make architecture-fixtures` von Hand vor dem Push und nennt das Ergebnis im Bericht.
Zum Prüfer gehören: `a-check.mk`, `.a-check.yml`, alles unter `tools/repo/architecture/`,
`tools/repo/architecture-check.sh`, `tools/repo/architecture-fixtures.sh`, `tools/repo/gradle.sh`, `build-logic/`,
`gradle/` und der Abschnitt `SPEC-279` in `spec/specification.md`.

Diese Regel hält kein Gate; der Reviewer prüft sie an Diffs, die eine dieser Stellen berühren.

## Auflösungs-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — konkret und prüfbar. „Wenn Zeit ist" ist kein Trigger.

`slice-047` liegt in `done/`, und `architecture-fixtures` hängt wieder an `GATE_CHECKS` — entweder so schnell, dass
ein `make gates` mit allen Fixtures unter einer Minute bleibt, oder gebunden an einen Stempel, der die Fixtures nur
bei geändertem Prüfer fahren lässt.

## Geltungs-Konfiguration

| Datei | Zeile/Section | Wert |
|---|---|---|
| `repo.mk` | Block „Architektur-Gate“, Zeile `GATE_CHECKS +=` | `architecture-fixtures` fehlt dort; Kommentar `CO-001` |
| `harness/README.md` | §Sensors, Tabelle „Werkzeuge“, Zeile `make architecture-fixtures` | Bindung verlinkt diesen Carveout |

## Verifikation (nach Auflösung)

- [x] Gate ist für den Geltungsbereich aktiviert (Gate-Konfiguration aktualisiert): `repo.mk` hängt
      `architecture-fixtures` an `GATE_CHECKS`.
- [x] `make gates` grün ohne Ausnahme; die Beispiele laufen darin in ≈ 1,2 s, `make gates` unter einer Minute.
- [x] Datei wird nach `docs/plan/carveouts/done/` bewegt (reiner `git mv`). <!-- d-check:ignore (Move folgt) -->
- [x] Folge-Slice explizit dokumentiert: `slice-047` liefert die Beispiele in einem Lauf nach
      [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md); mit seiner Closure liegt er in `done/`, die
      zweite Hälfte des Auflösungs-Triggers.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-01 | Angelegt auf Vorgabe des Operators („`make gates` muss schnell sein“) | — |
| 2026-12-01 | Aufgelöst auf Vorgabe des Operators: Die 48 Fixtures sind durch neunzehn Beispiele in einem a-check-Lauf ersetzt, die wieder in `make gates` laufen; der Rest des Triggers (`slice-047` in `done/`) hängt an dessen Closure | [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) |
| 2026-12-01 | Auflösungs-Trigger vollständig eingetreten: `slice-047` liegt nach Review und Verifikation in `done/`. Unter einer Minute bleibt `make gates` mit übernommenen Stempeln; nach einer Änderung am Rahmen der Tests fahren alle Test-Einheiten, die Beispiele davon ≈ 1,2 s | Closure-Notiz von `slice-047` |

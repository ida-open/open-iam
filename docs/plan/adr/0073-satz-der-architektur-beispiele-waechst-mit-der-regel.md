# ADR-0073: Der Satz der Architektur-Beispiele wächst mit der Regel

**Status:** Proposed

**Datum:** 2026-12-02

**Autor:** Claude Code (Architect, w1)

**Supersedes:** [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), allein in den Stellen, die §Umfang der
Ablösung nennt: die feste Zahl der Beispiele in Nr. 4 und ihre Wiederholungen.

**Bezug:**
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md)

**Schärft:** [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 4 legt den Satz der negativen Architektur-Beispiele
auf neunzehn fest, je Beispiel mit dem Fall aus `SPEC-082`, in einem a-check-Lauf; jedes über die ersten zwölf hinaus
belegt eine eigene Zeile von `.a-check.yml`, die sonst kein Beispiel trifft. Die ADR ist `Accepted`; jedes weitere
Beispiel wäre eine Änderung ihrer Entscheidung.

Die Welle der Ports baut Ports und Typen und mit ihnen Architekturregeln, deren ADRs Beispiele nennen, die heute nicht
laufen (`ARCH-NEG-07`, `ARCH-NEG-11`, der Logik-Teil von `ARCH-NEG-12`, `ARCH-NEG-19`, `ARCH-NEG-20`, die Regel zum
Audit). Mit einer festen Zahl erbte die Welle Prüfungen, die sie nicht bauen dürfte, oder bräuchte je Beispiel eine
Folge-ADR. Ein Teil dieser Beispiele lässt sich mit a-check nicht ausdrücken (eine Entscheidung im Connector, Logik
in einem Typmodul); dort hilft kein weiteres Beispiel.

Annahmen: Der Lauf über alle Beispiele bleibt ein a-check-Lauf von etwa einer Sekunde und gestempelt nach
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md); `AGENTS.md` §4 lässt eine Zahl aus dem Bestand nur stehen,
wo ein Lauf sie hält.

## Entscheidung

Wir wählen **den Satz, der mit der Regel wächst** (Option B):

1. **Mit der Zeile das Beispiel.** Ein Slice, der eine Zeile von `.a-check.yml` hinzufügt oder in dem ändert, was sie
   trifft, bringt im selben Slice das Beispiel mit, das genau diese Zeile trifft und sonst keine; der Fall steht in
   `SPEC-082`, die erwartete Zeile in der Befundmenge. Sein Review prüft das. Die Regel aus
   [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 4 — eine eigene Zeile je Beispiel, ein Lauf, kein
   Beispiel für das Verhalten von a-check selbst — gilt unverändert.
2. **Keine Zahl.** Der Satz hat keine feste Zahl. Wo eine Datei die Zahl nennt, hält ein Lauf sie (`AGENTS.md` §4);
   sonst steht dort keine.
3. **Was a-check nicht ausdrückt.** Eine Fitness Function, die a-check nicht ausdrücken kann, wird kein Beispiel. Sie
   steht als Grenze in der Sensor-Beschreibung von `architecture-check`, mit Issue an a-check oder mit einem Test in
   `make test`, der sie hält; eine ADR, die ein solches Beispiel nennt, nennt diesen Weg.
4. **Stempel.** Ein neues Beispiel ist Eingang des Fixture-Satzes; der Satz fährt nach
   [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) neu.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Feste Zahl, je neues Beispiel eine Folge-ADR | Jede Erweiterung ist eine Entscheidung mit Review | Eine ADR je Beispiel; die Welle der Ports bräuchte mehrere, ohne dass eine Wahl zu treffen wäre |
| **B — Der Satz wächst mit der Regel, der Slice bringt das Beispiel (gewählt)** | Regel und Beleg entstehen zusammen; keine ADR ohne Wahl; die Bedingung „eine Zeile je Beispiel“ hält den Satz klein | Den Zusammenhang hält das Review; ein Sensor, der je Zeile ein Beispiel verlangt, fehlt |
| C — Keine weiteren Beispiele; neue Regeln belegt ein Test in `make test` | Der Satz bleibt fest | Zwei Prüfer für eine Regelquelle; der Beleg der Konfiguration liegt außerhalb ihres Laufs |
| D — Jede ADR bringt ihre Beispiele bei der Annahme mit | Beleg an der Entscheidung | Die Annahme hinge an Code; eine ADR ohne Slice könnte nicht angenommen werden |

## Konsequenzen

- Positiv: Die Welle der Ports kann die Beispiele bauen, die ihre ADRs nennen, ohne je Beispiel eine Folge-ADR.
- Positiv: Die Zahl der Beispiele steht nur noch dort, wo ein Lauf sie hält.
- Negativ: Dass jede Zeile von `.a-check.yml` ein Beispiel hat, hält das Review, kein Sensor.
- Grenze: Fitness Functions, die a-check nicht ausdrückt, bleiben außerhalb des Satzes; ihre ADR nennt den Weg nach
  Nr. 3.
- Folgepflicht: In `SPEC-082` und in der Sensor-Beschreibung von `architecture-check` entfällt die Zahl, soweit kein
  Lauf sie hält; die ADRs, die nicht ausdrückbare Beispiele nennen, nennen bei ihrer Annahme den Weg nach Nr. 3.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| a-check über die Beispiele | Die Befundmenge gleicht der erwarteten Menge; ein Beispiel ohne Befund oder ein Befund ohne erwartete Zeile macht den Lauf rot | `make architecture-fixtures` |
| Review des Slices | Eine neue oder geänderte Zeile in `.a-check.yml` ohne Beispiel im selben Diff ist ein Befund | — |

## Re-Evaluierungs-Trigger

- `make architecture-fixtures` braucht ohne Stempel länger als 3 s (Messgröße: Wandzeit des ungestempelten Laufs).
- Ein Review findet eine Zeile von `.a-check.yml` ohne Beispiel, die ein Slice ohne Befund durchgelassen hat
  (Messgröße: ein Fall); dann kommt ein Sensor, der je Zeile ein Beispiel verlangt.
- a-check liefert einen Bericht, welche Regelzeile welcher Befund trifft (Messgröße: Release-Notes beim Wechsel des
  Pins); dann prüft ihn der Lauf.

## Umfang der Ablösung

[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) (Accepted); alles Übrige gilt weiter, darunter die Liste der
Beispiele 1 bis 19 als heutiger Bestand und die Regel „eine eigene Zeile je Beispiel“:

| Stelle | Ausgang |
|---|---|
| Nr. 4, „Das sind neunzehn Beispiele in **einem** a-check-Lauf“, soweit es die Zahl festlegt | abgelöst durch Nr. 1 und 2: ein Lauf, keine feste Zahl |
| §Verglichene Alternativen, Option D, „neunzehn Beispiele in einem Lauf“ | abgelöst wie oben; die Wahl von D gilt |
| §Konsequenzen und §Fitness Function, „die neunzehn Beispiele“ | abgelöst: „die Beispiele des Satzes“ |

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Proposed | Querbefund 1 der Durchsicht der ADRs vor der Annahme-Runde |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).

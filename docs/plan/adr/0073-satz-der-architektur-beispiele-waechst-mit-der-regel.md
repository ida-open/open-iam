# ADR-0073: Der Satz der Architektur-Beispiele wächst mit der Regel

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Claude Code (Architect, w1)

**Supersedes:** [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), allein in den Stellen, die §Umfang der
Ablösung nennt: die feste Zahl der Beispiele in Nr. 4, deren „eigene Zeile“ für jedes Beispiel über die ersten zwölf
hinaus und ihre Wiederholungen.

**Bezug:**
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md)

**Schärft:** [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Bedrohung, Grenze, Ausgang.

---

## Kontext

[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 4 legt den Satz der negativen Architektur-Beispiele
auf neunzehn fest, je Beispiel mit dem Fall aus
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures), in einem a-check-Lauf; jedes
über die ersten zwölf hinaus belege eine eigene Zeile von `.a-check.yml`, die sonst kein Beispiel trifft. Die ADR ist
`Accepted`; jedes weitere Beispiel wäre eine Änderung ihrer Entscheidung.

Welche Zeilen ein Beispiel treffen kann, zeigt `.a-check.yml`: Eine Zeile unter `tech` oder `constructs` und die
Allowlist einer Zeile unter `shapes` verbieten; ein Beispiel trifft sie mit der verbotenen Form. Eine Zeile unter
`edges` erlaubt, eine unter `layers` und `resolution` ordnet zu; `wrong-direction` und `lateral-adapter` entstehen aus
dem Fehlen einer Kante, nicht aus einer Zeile (B07 bis B09, B15, B16). Die meisten verbietenden Zeilen haben heute kein
eigenes Beispiel: `SPEC-082` führt je Fall eines, nicht je Variante.

Die Ports und Typen, die als Nächstes entstehen, bringen Architekturregeln, deren ADRs Beispiele nennen, die heute nicht
laufen (`ARCH-NEG-07`, `ARCH-NEG-11`, der Logik-Teil von `ARCH-NEG-12`, `ARCH-NEG-19`, `ARCH-NEG-20`, die Regel zum
Audit). Mit einer festen Zahl erbte ihr Bau Prüfungen, die er nicht bauen dürfte, oder bräuchte je Beispiel eine
Folge-ADR. Ein Teil dieser Beispiele lässt sich mit a-check nicht ausdrücken (eine Entscheidung im Connector, Logik
in einem Typmodul); dort hilft kein weiteres Beispiel.

Annahmen: Der Lauf über alle Beispiele bleibt ein a-check-Lauf von etwa einer Sekunde und gestempelt nach
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md); `AGENTS.md` §4 lässt eine Zahl aus dem Bestand nur stehen,
wo ein Lauf sie hält.

## Entscheidung

Wir wählen **den Satz, der mit der Regel wächst** (Option B):

1. **Mit der verbietenden Zeile das Beispiel.** Verbietend sind eine Zeile unter `tech`, eine unter `constructs` und
   die Allowlist einer Zeile unter `shapes`. Ein Slice, der nach der Annahme eine solche Zeile hinzufügt oder in dem
   ändert, was sie trifft, und damit einen Fall nach
   [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures) belegbar macht, den noch kein
   Beispiel belegt, bringt im selben Slice das Beispiel mit, das genau diese Zeile trifft und sonst keine; der Fall
   steht in `SPEC-082` (fehlt er dort, trägt ihn der Slice nach), die erwartete Zeile in der Befundmenge, und das
   Beispiel ist Eingang des Fixture-Satzes
   ([ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 b)). Ein weiteres Muster für einen belegten Fall ist
   eine Variante und braucht keines. Zeilen unter `edges`, `layers` und `resolution` erlauben oder ordnen zu: Das
   Beispiel zu ihnen belegt die fehlende Kante oder die Schicht und trifft keine eigene Zeile; sie brauchen keines je
   Zeile. Der Bestand wird nicht nachgetragen. Ein Lauf hält allein, dass `erwartet.txt` genau `B01` bis `Bnn` führt
   (`beispiele_soll` im Skript) und jede Beispieldatei einer Kennung gehört; ob eine verbietende Zeile ihr Beispiel
   hat, prüft das Review, mit Träger nach der Folgepflicht. Von
   [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 4 gilt weiter: ein Lauf, kein Beispiel für das
   Verhalten von a-check selbst.
2. **Keine feste Zahl.** Die Entscheidung legt keine Zahl fest. Die Zahl, die ein Lauf hält, ist `beispiele_soll` im
   Skript; ein Slice, der ein Beispiel bringt, zählt sie hoch, sonst wird der Lauf rot. Wo eine andere Datei die Zahl
   nennt, hält ein Lauf sie (`AGENTS.md` §4); sonst steht dort keine.
3. **Was a-check nicht ausdrückt.** Eine Regel, die a-check nicht ausdrückt, wird kein Beispiel. Sie steht als Grenze
   in der Sensor-Beschreibung von `architecture-check` und hat einen dieser Ausgänge, den die ADR nennt, die sie führt:
   - a) *gemindert:* ein Test in `make test`, der sie hält. Liest er Quelltext, hängt sein Stempel nach
     [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 a) am gelesenen Quelltext (ein eigener Test-Task,
     dessen Eingang die gelesenen Quellen einschließt), oder er läuft ungestempelt (Form nach SPEC-513 Anm. 6 Nr. 9);
     liegt das geprüfte Modul im Klassenpfad des Tests, gilt ADR-0070 Nr. 4 a) unverändert.
   - b) *akzeptiert:* die ADR nennt das Warum und einen Re-Evaluierungs-Trigger, wie
     [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) §Konsequenzen. Hält das Review die Regel, lautet der
     Trigger „ein Verstoß, den das Review übersehen hat (ein Fall)“, der Reviewer-Skill führt die Regel als Zeile, und
     eine Festlegung der Spezifikation, die die Abweisung durch das Gate zusagt, ist nachgezogen.
   - c) *offen:* ein Slice in `open/` trägt den Test; die ADR nennt ihn als „ein Slice in `open/` trägt …“, ohne
     Kennung. Bis der Test läuft, nennt die ADR zugleich b).

   Ein Issue an a-check ist kein Ausgang, sondern Teil des Triggers: Drückt a-check die Regel aus, wird sie ein
   Beispiel nach Nr. 1. Review ist keine Fitness Function; eine Regel, die allein das Review hält, steht in der ADR als
   akzeptiertes Negativ nach b), nicht in ihrer Tabelle der Fitness Functions.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Feste Zahl, je neues Beispiel eine Folge-ADR | Jede Erweiterung ist eine Entscheidung mit Review | Eine ADR je Beispiel; der Bau der Ports bräuchte mehrere, ohne dass eine Wahl zu treffen wäre |
| **B — Der Satz wächst mit der Regel, der Slice bringt das Beispiel (gewählt)** | Regel und Beleg entstehen zusammen; keine ADR ohne Wahl; die Bedingung „ein Beispiel nur für einen Fall ohne Beispiel“ hält den Satz klein | Den Zusammenhang hält das Review; ein Sensor, der je Zeile ein Beispiel verlangt, fehlt |
| C — Keine weiteren Beispiele; neue Regeln belegt ein Test in `make test` | Der Satz bleibt fest | Zwei Prüfer für eine Regelquelle; der Beleg der Konfiguration liegt außerhalb ihres Laufs |
| D — Jede ADR bringt ihre Beispiele bei der Annahme mit | Beleg an der Entscheidung | Die Annahme hinge an Code; eine ADR ohne Slice könnte nicht angenommen werden |

## Konsequenzen

- Positiv: Der Bau der Ports kann die Beispiele bauen, die ihre ADRs nennen, ohne je Beispiel eine Folge-ADR.
- Positiv: Die Zahl der Beispiele steht nur noch dort, wo ein Lauf sie hält.
- Negativ: Dass eine neue verbietende Zeile von `.a-check.yml` ihr Beispiel hat, hält das Review, kein Sensor: a-check
  meldet je Befund `pfad:zeile: regel`, den Regelnamen, nicht die Zeile der Konfiguration, und ein Sensor je Zeile ist
  auf dem Pin nicht baubar. Akzeptiert: Jeder Diff an `.a-check.yml` gilt ohnehin als Änderung der Architekturregel und
  wird im Review gelesen (Sensor-Beschreibung von `architecture-check`). Trigger: der zweite unten.
- Negativ: Die meisten verbietenden Zeilen des Bestands haben kein eigenes Beispiel. Akzeptiert: Nr. 1 gilt ab der
  Annahme und der Bestand wird nicht nachgetragen; ein Muster für einen belegten Fall ist eine Variante, und
  [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures) führt je Fall ein Beispiel.
  Trigger: der zweite unten.
- Grenze: Regeln, die a-check nicht ausdrückt, bleiben außerhalb des Satzes; ihre ADR nennt den Ausgang nach Nr. 3.
- Folgepflicht (bei Annahme): Der Reviewer-Skill (`.harness/skills/reviewer.md`) führt die Prüfung nach Nr. 1 und die
  Regeln, die nach Nr. 3 b) das Review halten, als eine Zeile; die Sensor-Beschreibung von `architecture-check` nennt
  die Pflicht in §Ein Modul oder eine Kante nachtragen und die Ausgänge nach Nr. 3 in §Grenze.
- Folgepflicht (bei Annahme): Keine Zahl, soweit kein Lauf sie hält, in `harness/README.md` §Sensors, im Hilfetext von
  `architecture-fixtures` in `repo.mk`, in `docs/developer/bauen-und-testen.md` und in der Sensor-Beschreibung von
  `architecture-check` („Der Bestand ist fest …“ nennt den Bestand bis `beispiele_soll`, nicht „fest“). Der Kommentar
  von `tools/repo/architecture-fixtures.sh` und der Kopf von `erwartet.txt` nennen diese ADR statt
  [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 4.
- Folgepflicht (bei Annahme): `SPEC-082` führt je neues Beispiel eine Zeile in seiner Tabelle und nennt für
  `ARCH-NEG-07` und den Teil Logik von `ARCH-NEG-12` den Ausgang nach Nr. 3 statt der Abweisung durch das Gate (der
  Nachzug in `SPEC-076` d) ist geschehen). Die ADRs, die nicht ausdrückbare Beispiele nennen, nennen bei ihrer Annahme
  den Ausgang nach Nr. 3.
- Folgepflicht (bei Annahme): Der ADR-Index vermerkt bei
  [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) „teils abgelöst“ auch durch diese ADR.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| a-check über die Beispiele | Die Befundmenge gleicht der erwarteten Menge; ein Beispiel ohne Befund oder ein Befund ohne erwartete Zeile macht den Lauf rot | `make architecture-fixtures` |
| Bestand der Kennungen | `erwartet.txt` führt genau `B01` bis `Bnn` (`beispiele_soll`), jede Beispieldatei gehört einer Kennung, jede Build-Datei im Beispielbaum steht in einer erwarteten Zeile | `make architecture-fixtures` |

Dass eine neue verbietende Zeile ihr Beispiel hat, hält kein Lauf; das Review hält es als akzeptiertes Negativ
(Konsequenzen), nicht als Fitness Function.

## Re-Evaluierungs-Trigger

- `make architecture-fixtures` braucht ohne Stempel länger als 3 s (Messgröße: Wandzeit des ungestempelten Laufs).
- Ein Review findet nach der Annahme eine verbietende Zeile ohne das Beispiel nach Nr. 1, die ein Slice ohne Befund
  durchgelassen hat, oder ein Verstoß bleibt unentdeckt, den eine Zeile ohne Beispiel hätte abweisen sollen
  (Messgröße: je ein Fall); dann prüft diese ADR erneut, ob ein Sensor je Zeile ein Beispiel verlangt.
- a-check liefert einen Bericht, welche Regelzeile welcher Befund trifft (Messgröße: Release-Notes beim Wechsel des
  Pins); dann prüft ihn der Lauf.

## Umfang der Ablösung

[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) (Accepted); alles Übrige gilt weiter, darunter die Liste der
Beispiele 1 bis 19 als heutiger Bestand sowie ein Lauf und kein Beispiel für das Verhalten von a-check selbst:

| Stelle | Ausgang |
|---|---|
| Nr. 4, „Das sind neunzehn Beispiele in **einem** a-check-Lauf“, soweit es die Zahl festlegt | abgelöst durch Nr. 1 und 2: ein Lauf, keine feste Zahl |
| Nr. 4, „Jedes über die ersten zwölf hinaus … belegt eine eigene Zeile von `.a-check.yml`, die sonst kein Beispiel trifft“ | abgelöst durch Nr. 1: die eigene Zeile gilt für verbietende Zeilen; ein Beispiel für eine fehlende Kante (B15, B16) oder die Schicht belegt keine Zeile |
| §Verglichene Alternativen, Option D, „neunzehn Beispiele in einem Lauf“ | abgelöst wie oben; die Wahl von D gilt |
| §Konsequenzen und §Fitness Function, „die neunzehn Beispiele“ | abgelöst: „die Beispiele des Satzes“ |

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Proposed | Querbefund 1 der Durchsicht der ADRs vor der Annahme-Runde |
| 2026-12-02 | Überarbeitet nach Durchsicht, weiter Proposed: Nr. 1 gilt für verbietende Zeilen ab der Annahme, ein Beispiel je Fall statt je Variante, Träger im Reviewer-Skill; Nr. 3 mit den Ausgängen gemindert, akzeptiert, offen und dem Stempel eines Tests, der Quelltext liest; Nr. 4 entfällt (folgt aus [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 b)); Folgepflichten zu Zahl, Spezifikation und Index; Review kein Eintrag der Fitness Function | Review-Report [`2026-12-02-adr-0073.md`](../../reviews/2026-12-02-adr-0073.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Wortlaut zu Nr. 3 a) angeglichen, weiter Proposed | Review-Report [`2026-12-02-adr-0073-nachschau.md`](../../reviews/2026-12-02-adr-0073-nachschau.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-08 | Accepted | Ausdrückliche Freigabe des Operators für die vorliegende Fassung |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).

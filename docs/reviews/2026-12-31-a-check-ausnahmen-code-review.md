# Review-Report: Schlüsselprüfung von `architecture-check` — 2026-12-31

**Review-Art:** Code-Review

**Gegenstand:** `git diff 64eef64b0..ef9a28f08` auf Zweig `a-check-0-29-1`: `architecture-check.sh`,
`architecture-fixtures.sh`, `.a-check.yml` (Kommentar), `AGENTS.md` §3.1, `harness/README.md`, Sensor-Beschreibung

**Skill:** `.harness/skills/reviewer.md`, Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-31

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Er nennt Kennungen statt Adressen; ein
> Zitat aus dem geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**
[LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f),
[ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 5 und §Fitness Function, SPEC-080,
SPEC-082, die Reports `2026-12-31-a-check-ausnahmen-spec-review` und `2026-12-31-a-check-0-29-1-review`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | `acknowledge` kommt in zwei Schreibweisen an der Prüfung vorbei; a-check nimmt beide an. (a) Eine Zeichenkette in der Zeile einer Port-Schicht läuft über den Zeilenumbruch, und die Folgezeile beginnt mit `#`: Das Skript verwirft sie als Kommentar, samt dem Schlüssel dahinter. (b) Die Folgezeile einer Zeichenkette in einfachen Anführungszeichen beginnt mit `  - {`: Das Skript nimmt sie als Listenzeile und streicht das Escape im Schlüssel. SPEC-080 verlangt Exit 2 „an jeder Stelle“, der Kommentar sagt „jede YAML-Form“ zu. Die Folge ist klein: `acknowledge` kürzt allein den Hinweis zum Port-Scope, kein Befund und kein Exit ändert sich. Beide Lücken bestanden vor diesem Diff. | SPEC-080 | `tools/repo/architecture-check.sh` · „haelt jede YAML-Form, in der a-check einen Schluessel annimmt“ | ja, durch zwei Formen in `schicht_zeilen` | Wächter-Zusage gilt am Rand nicht |

## Korrektur

- **F-1:** Unter `layers:` allein die Zeilenform des Bestands zulassen, statt weitere Schreibweisen zu sperren.
  `layers:` steht allein in seiner Zeile, und jede Zeile darunter, die weder leer noch Kommentar ist, hat die Form
  `  <name>: {globs: ["…", …], role: app|port|adapter[, direction: driving|driven]}`, ohne `"` und `\` in einem Glob.
  Erprobt: Der Bestand passt, beide Formen fallen heraus. Beide kommen in die Schlüsselprobe.
- **Klasse:** Dieselbe wie F-1 des Spezifikations-Reviews. Die Korrektur deckt sie für `acknowledge` ganz ab. Die
  übrigen vier Schlüssel verlangen einen Schlüssel oberster Ebene außerhalb der Liste, und dort fand sich keine
  Umgehung.

## Stand der früheren Befunde

| Befund | Stand |
|---|---|
| Spezifikations-Review F-1 | behoben: eingerückte Konfiguration und Flow-Mapping enden mit Exit 2, beide stehen in der Probe |
| Spezifikations-Review F-2 | behoben: Die Probe verlangt je Form die Meldung ihrer Prüfung; jede stillgelegte Prüfung macht sie rot |
| Pin-Review F-1 | behoben: `AGENTS.md` §3.1 nennt `a-check.mk` und `make a-check-verify` |

## Umgehungsversuche

Skript und a-check v0.29.1 getrennt, je Form auf einer Wegwerfkopie. „Durch“ heißt: Das Skript startet a-check.

| Form | Skript | a-check |
|---|---|---|
| Zeichenkette mit Folgezeile `#`, danach `acknowledge` | durch | nimmt an (F-1) |
| Zeichenkette mit Folgezeile `  - {`, danach Escape | durch | nimmt an (F-1) |
| `!!str acknowledge`, komplexer Schlüssel mit Umbruch, `?` im Flow-Mapping | Exit 2 | nimmt an |
| `!!binary` für `acknowledge` | durch | Exit 2 |
| Zweites Dokument, `...`, `---` am Anfang, BOM, UTF-16 | Exit 2 | nimmt an |
| Merge, Merge mit Tag, Anker, `!!binary` und Leerzeichen vor `:` an `cycles` | Exit 2 | nimmt an |
| `cycles` zwischen zwei Kommentarzeilen mit `"` | Exit 2 | nimmt an |
| Tab, U+2003 oder Leerzeichen vor `cycles` am Ende; VT und FF im Kommentar | durch | Exit 2 |
| Doppelter Schlüssel `version` oder `coverage` | durch | Exit 2 |
| NUL, ungültiges UTF-8, U+00A0 vor `cycles` | Exit 2 | Exit 2 |

Wo das Skript durchlässt und a-check selbst mit Exit 2 abbricht, endet das Gate ebenfalls mit Exit 2.

Zulässig und nicht abgewiesen: Bestand, Kommentar- und Leerzeilen am Anfang und Ende, Kommentar hinter einem obersten
Schlüssel, andere Reihenfolge, Umlaut in einem Glob. Ein Kommentar hinter `version: 1` ist Exit 2; das sagen Skript und
Sensor-Beschreibung so.

## Mutationen

Eigene Läufe des Beispielsatzes: unverändert Exit 0 (107 Befunde, 50 Konfigurationen); Prüfung zu `acknowledge` still,
Prüfung der ersten Zeile still und `cycles` in der Liste je Exit 1 mit den erwarteten Formen; `resolution` aus der Liste
Exit 2. Das Protokoll des Implementers führt 13 Mutationen, alle rot; die beiden gemeinsamen stimmen überein. Sein
Schlusslauf „alle Pruefungen aus“ brach ab, weil die Kopie währenddessen verschwand. Er zählt nicht; dass a-check die
Formen annimmt, die er nicht mehr erreichte, belegen die Einzelmutationen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Liste im Skript gegen SPEC-080 | geprüft, ohne Befund: dieselben 14 Schlüssel |
| Kommentare in Skript, Probe und `.a-check.yml` | geprüft, ohne Befund außer der Zusage in F-1 |
| Sensor-Beschreibung und Zeilen in `harness/README.md` | geprüft, ohne Befund: im selben Commit nachgezogen, stimmen mit dem Code überein |
| Lockerung eines Gates | geprüft, ohne Befund: Jede Änderung ist strenger |
| Stempel | nicht geprüft: Der Stempel der Beispiele folgt laut Commit-Message auf dem gemeinsamen Stand mit slice-821 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Wächter-Zusage gilt am Rand nicht

## Verdikt

**Merge-blockierend:** nein. F-1 ist klein und lässt sich mit dem ausstehenden Stempel der Beispiele zusammen beheben.

**Übergabe:** an den Implementer. Der Report ersetzt keine Verifikation.

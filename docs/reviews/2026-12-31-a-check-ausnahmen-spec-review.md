# Review-Report: `exceptions` und Schlüsselliste von `architecture-check` — 2026-12-31

**Review-Art:** Review einer Änderung der Spezifikation samt Bauvorgabe, vor dem Code

**Gegenstand:** Commit `553049636` auf Zweig `a-check-0-29-1`: SPEC-080, SPEC-082 und die Bauvorgabe in der
Commit-Message

**Skill:** `.harness/skills/reviewer.md`, Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-31

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Er nennt Kennungen statt Adressen; ein
> Zitat aus dem geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**
[LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f),
[ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 5 und §Fitness Function,
SPEC-121 Nr. 1, `.a-check.yml`, `architecture-check.sh`, `architecture-fixtures.sh`, Quelltext der Konfiguration von
a-check v0.29.1.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Vorgabe lässt einen Schlüssel außerhalb der Liste durch: Die obersten Schlüssel stehen um ein Zeichen eingerückt, `version: 1` folgt als letzte Zeile in Spalte 0. Nichts wird abgewiesen, a-check liest den eingerückten Teil und wendet `adapter_sink` an. Eine Flow-Form ab ` {` mit Schlüsseln in Spalte 0 geht ebenso durch. SPEC-080 sagt für jeden solchen Schlüssel Exit 2 zu. | SPEC-080 | Commit-Message · „version muss in Spalte 0 stehen“ | ja, durch eine Form in der Schlüsselprobe | Wächter-Zusage gilt am Rand nicht |
| F-2 | MEDIUM | Mit der Liste belegen die vorhandenen Formen der Schlüsselprobe ihre eigene Prüfung nicht mehr: `allow`, `markers`, `build_edges` und `exceptions` fängt schon die Liste, und die Probe verlangt nur eine Meldung, die mit `architecture-check: ` beginnt. Alle vier Einzelprüfungen lassen sich entfernen, ohne dass die Probe rot wird; [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) nennt genau das als roten Fall. | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) §Fitness Function | `tools/repo/architecture-fixtures.sh` · „grep -q '^architecture-check: '“ | ja, durch Mutation des Skripts | tragende Stelle ohne Fall |
| F-3 | LOW | Der Text nennt für das Review allein Schlüssel „unterhalb der obersten Ebene“. `exclude`, `composition_root` und `languages` stehen in der Liste, liegen auf oberster Ebene und nehmen mit einem engen Glob ebenfalls Dateien aus der Prüfung. Der Grundsatz davor deckt sie, der letzte Satz liest sich, als hielte sie niemand. | SPEC-080, [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) | `spec/specification.md` · „Einen anderen Schlüssel unterhalb der obersten Ebene“ | nein | Aufzählung unvollständig |
| F-4 | INFO | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) sagt in Nr. 5 und §Konsequenzen weiter „vier Schlüssel“ und „fällt erst im Review auf“. Die Spezifikation geht vor, die Änderung ist strenger und folgt dem Grundsatz „Keine Ausnahme“. Sie braucht keine Folge-ADR; den Nachzug führt die vorgeschlagene ADR-Fassung zu den Regel-Kennungen. Wird jene nicht angenommen, bleibt der überholte Wortlaut stehen. | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 5 | wie links | nein | ADR-Wortlaut überholt |

## Korrektur

- **F-1:** Statt „`version` steht in Spalte 0“ gilt: Die erste Zeile, die weder leer noch Kommentar ist, lautet genau
  `version: 1`. Damit ist die Wurzel ein Block-Mapping in Spalte 0. Eine eingerückte Zeile kann danach keinen obersten
  Schlüssel tragen; a-check bricht dann selbst mit Exit 2 ab. Beide Umgehungen kommen als Form in die Schlüsselprobe.
- **F-2:** Die Probe verlangt je Form die Meldung ihrer Prüfung, etwa den Namen des Schlüssels.
- **F-3:** Im letzten Satz auch die Werte der zugelassenen obersten Schlüssel dem Review zuweisen.

## Antworten auf die Prüffragen

- **Menge:** a-check v0.29.1 kennt 22 oberste Schlüssel. Die Liste führt genau die 14, die `.a-check.yml` benutzt; die
  Beispiele bringen keine eigene Konfiguration mit. Draußen bleiben `allow`, `markers`, `exceptions`, `build_edges`,
  `adapter_sink`, `cycles`, `implements` und `rule_ids`.
- **Erlaubte Schlüssel als Ausnahme:** Ja, `exclude`, `composition_root` und `languages` können so wirken. Ein Glob auf
  zwei Beispieldateien unter `exclude` oder `composition_root` nahm zwei Befunde weg, auch mit `coverage: fail`.
  Geregelt ist das durch die Bestimmung „Ausnahme“ in
  [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md)
  Nr. 3 f) und das Review (F-3). `coverage` und
  `resolution` nehmen keinen einzelnen Befund heraus; ihr Fehlen oder Verengen schwächt die Prüfung und ist im Diff
  sichtbar.
- **Schalter des Aufrufs:** Der Satz ist gedeckt: `architecture-check.sh` übergibt keinen, und das Skript gehört zum
  Eingang der Beispiele.

## Stichproben

Mit a-check v0.29.1 auf einer Kopie des Baums samt Beispielen und mit einer Umsetzung der Vorgabe im Skript:

| Form | Vorgabe | a-check |
|---|---|---|
| Bestand | läuft | 107 Befunde |
| `adapter_sink` in Spalte 0, auch in Anführungszeichen | Exit 2 | nähme es an |
| nach CR, U+0085 oder U+2028 in einem Kommentar | Exit 2 | nähme es an |
| zweites Dokument nach `---` oder `...`; BOM am Anfang | Exit 2 | nähme es an |
| oberste Schlüssel eingerückt, `version: 1` am Ende | **läuft** | wendet `adapter_sink` an |
| Flow-Mapping ab ` {` mit `version: 1,` in Spalte 0 | **läuft** | nimmt es an |
| erste Zeile `version: 1`, übrige Schlüssel eingerückt | läuft | Exit 2 |

Escape, komplexer Schlüssel, Anker, Alias und Merge weist das Skript schon heute ab.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel, Historie-Zeile | geprüft, ohne Befund |
| SPEC-082 gegen SPEC-080 | geprüft, ohne Befund: fünf Schlüssel und ein Fall für die Liste |
| Lockerung eines Gates | geprüft, ohne Befund: Die Regel wird enger |
| Werkzeuge der Vorgabe | geprüft, ohne Befund: mit den Werkzeugen des Inventars umsetzbar; `grep -P` steht dort nicht |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Wächter-Zusage gilt am Rand nicht · tragende Stelle ohne Fall · Aufzählung
unvollständig · ADR-Wortlaut überholt

## Verdikt

**Merge-blockierend:** nein für den Text der Spezifikation; er widerspricht weder Lastenheft noch ADR-Grundsatz und hat
eine Prüfform. **Die Bauvorgabe ist so nicht zu bauen:** F-1 und F-2 gehören vorher hinein.

**Übergabe:** F-1 und F-2 an den Implementer als geänderte Vorgabe, F-3 und F-4 an den Verfasser. Der Report ersetzt
keine Verifikation.

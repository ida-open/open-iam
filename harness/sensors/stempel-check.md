# `make stempel-check` — hält jede Datei unter `stempel/` gegen ihre Einheit

## Vertrag

Rot heißt: Unter `stempel/` liegt eine Datei, die kein gültiger Stempel einer Einheit ist oder nicht zu einem gehört.
Welche Einheiten es gibt, wann ein Stempel gilt und passt, was die Stichprobe tut und was dieses Target abweist, legt
[`SPEC-513`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) (Anm. 6) fest, Inhalt und Auswertung der
Messdatei [`SPEC-537`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) (Anm. 8). Diese Datei
beschreibt, wie die Dateien aufgebaut sind und wie ein Lauf zu lesen ist. · seit slice-486

## Dateiaufbau

Alle Dateien sind Text in UTF-8, jede Zeile endet mit LF, auch die letzte; eine Zeile ist ein Feldname, ein Leerzeichen
und der Wert. Prüfsummen und Hashes stehen mit 64 Hex-Ziffern in Kleinbuchstaben.

**Stempel** `stempel/<Kennung>`, die Zeilen in dieser Folge:

```text
format 1
einheit <Kennung>
hash <Eingangs-Hash>
messdatei <Prüfsumme der Messdatei>
ergebnis PASS
```

Die Zeile `messdatei` steht allein bei einer gemessenen Einheit; jeder andere Stempel hat die übrigen vier Zeilen.

**Messdatei** `stempel/<Kennung>.abdeckung`: drei Kopfzeilen, dann je Klasse eine Zeile:

```text
format 1
einheit <Kennung>
hash <Eingangs-Hash>
klasse <Klassen-Kennung> <Name> <Proben>
```

Die Klassen-Kennung hat 16 Hex-Ziffern in Kleinbuchstaben, der Name die Form `io/github/pt9912/openiam/...`, die
Proben sind eine Folge von `0` und `1`. Denselben Aufbau haben die Messdateien unter `build/stempel/abdeckung/` und,
mit dem Lauf als Kennung und `hash -`, die von [`make durchstich-abdeckung`](durchstich-abdeckung.md).

**Bericht der Testkit-Einheit** `stempel/<Kennung>.bericht.json` und `.bericht.xml`: der Bericht des Moduls, den
[`make contract-test`](contract-test.md) liest.

## Grenze — was das Grün nicht abdeckt

- Ob ein Lauf den Stempel geschrieben hat, sieht das Target nicht: Einen von Hand geschriebenen Stempel mit passendem
  Hash findet kein Lauf von sich aus. Eine geänderte Messdatei mit nachgetragener Prüfsumme fällt allein auf, wenn
  `STICHPROBE` die Einheit nennt und ein Modul mit der frischen Messung unter seine Untergrenze fällt.
- Ein fehlender oder unpassender Stempel einer Integrations- oder Generator-Einheit ist ein Hinweis, kein Rot.
- Ob an einer Welle-Closure oder einem Release ein voller Lauf der Integration nötig ist, weiß das Target allein aus der
  Angabe `VOLLER_LAUF`. Ohne sie verlangt es keinen.

## Voller Lauf der Integration

`VOLLER_LAUF=<welle-closure|release-kandidat|release> make stempel-check` verlangt den Bericht eines Laufs von
[`make integration-test`](integration-test.md#ablauf) mit derselben Angabe am geprüften Commit und sauberem
Arbeitsbaum, in dem jede fällige Einheit ohne Aufzeichnung und Übernahme `PASS` hat. Sonst endet es mit Exit 1 und
nennt, was fehlt.

## Ausgabe und Ausgänge

| Exit | Bedeutung |
|---|---|
| 0 | Selbstprobe und Stempel gültig |
| 1 | je Befund eine Zeile mit Datei und Grund |
| 2 | Selbstprobe weicht ab, ein Werkzeug scheitert, `build/stempel/einheiten` fehlt oder ein Belegentzug ist offen |

Weg aus einem Befund: die Einheit neu fahren, eine Test-Einheit mit `make test`, einen Fixture-Satz mit seinem Target,
eine Integrations- oder Generator-Einheit mit [`make integration-test`](integration-test.md). Einen Stempel zu löschen
ist dabei immer sicher, die Einheit fährt dann; ihn von Hand zu schreiben verbietet `AGENTS.md` §3.8.

## Bindung

[ADR-0070](../../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0160](../../docs/plan/adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md).

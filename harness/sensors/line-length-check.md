# `make line-length-check` — meldet Prosazeilen über 120 Zeichen

## Vertrag

Verletzt ist: eine Prosazeile hat mehr als 120 Zeichen. Prüfbereich, Zählweise, Ausnahmen und Schwelle legt
[`SPEC-286`](../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge) fest; diese Datei sagt, wo das Grün
endet und wie ein Lauf zu lesen ist.

## Grenze — was das Grün nicht abdeckt

1. **Eingerückter Code-Block** — er ist keine Ausnahme; seine Zeilen zählen wie Prosa.
2. **Tabulator in der Einrückung** — das Skript zählt ihn mit Stopps im Abstand 4 ab dem Rest der Zeile nach den
   Zitat- und Listenmarkern, nicht ab dem Zeilenanfang wie CommonMark. Folgt ein Tabulator auf einen solchen Marker,
   grenzt es Blöcke deshalb anders ab als CommonMark, in beiden Richtungen: Nach einer Zeile `>`, Tabulator und Zaun
   hält es den Zaun im Zitat offen, und eine lange Prosazeile danach bleibt ungemeldet; nach einem Listenpunkt `-`,
   Tabulator und Text meldet es die Zeilen eines Zauns mit vier Leerzeichen Einrückung in diesem Listenpunkt.
3. **Selbstprobe** — vor dem Lauf prüft eine Selbstprobe mit festen Beispielzeilen die Zählung und je Ausnahme eine
   freie und eine gemeldete Zeile, dazu Container und einen HTML-Block; sie belegt nicht jede Form, die das Skript
   liest, etwa keinen mehrzeiligen Titel und keinen Tabulator.

**Wie groß der Ausschnitt ist, sagt der Lauf, nicht diese Datei:** `make line-length-check` nennt am Ende die Zahl der
geprüften Dateien. Sie sagt etwas über den Prüfbereich, nicht über das Repo.

## Ausgabe und Ausgänge

Je Befund eine Zeile mit Datei, Zeilennummer und Länge; ohne Befund nennt der Lauf die Zahl der geprüften Dateien.

| Exit | Bedeutung |
|---|---|
| 0 | kein Befund |
| 1 | mindestens ein Befund |
| 2 | Bedien- oder Umgebungsfehler: unbekannte Option, nicht lesbare Datei, leerer Prüfbereich, fehlendes Prüfprogramm, fehlgeschlagene Selbstprobe, unvollständiger Lauf |

Der Lauf ist netzlos und hängt das Repository nur lesend ein.

## Bindung

[`ADR-0033`](../../docs/plan/adr/0033-zeilenlaenge-der-dokumente-als-gate.md) · Spec-Kennung
[`SPEC-286`](../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge) · Schwelle 120 Zeichen

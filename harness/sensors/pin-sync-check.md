# `make pin-sync-check` — hält gepinnte Werte an mehreren Stellen gleich

## Vertrag

Verletzt ist: ein Pin des Blocks `pinsync` in `.d-check.yml` hat in seinen Quellen nicht denselben Wert. Pins, Quellen
und Befundarten legt [`SPEC-294`](../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge) fest; diese Datei
sagt, wie ein Lauf zu lesen ist und wann er ohne Befund abbricht.

## Ausgabe und Ausgänge

| Exit | Bedeutung |
|---|---|
| 0 | kein Befund |
| 1 | mindestens ein Befund |
| 2 | Eingabefehler ohne Befund |

**Eingabefehler (Exit 2 ohne Befund):**

- ein Pin mit weniger als zwei Quellen
- ein Muster ohne genau eine Fanggruppe
- eine Quelle, die fehlt, ein Verzeichnis oder ein Symlink ist oder sich nicht lesen lässt
- jede andere ungültige Konfiguration

Werkzeug ist d-check 0.91.0, Verfahren des Moduls `pinsync`. Der Lauf ist netzlos und hängt das Repository nur lesend
ein.

## Bindung

[`ADR-0033`](../../docs/plan/adr/0033-zeilenlaenge-der-dokumente-als-gate.md) · Spec-Kennung
[`SPEC-294`](../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)

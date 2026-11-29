# `make environment-check` — prüft, ob die Umgebung die deklarierte ist

## Vertrag

Rot heißt: Ein Werkzeug eines Inventars fehlt, weicht vom Soll ab oder hat die Fähigkeit nicht, die ein Skript
braucht. Das ist ein Befund über die Umgebung, nicht über den Inhalt des Repositorys. Die Prüfung steht in `make gates`
vor den übrigen Checks. Prüfformen, Vergleich und Ausgänge legt
[`SPEC-487`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) fest.

## Inventar und Soll

| Gate | Inventar bzw. Gegenstand |
|---|---|
| `make environment-check` | `tools/harness/environment-inventory.txt`, vom Werkzeug `ai-harness-init` geschrieben |
| `make environment-check-repo` | `tools/repo/environment-inventory.txt`, Werkzeuge der Repo-Skripte |
| `make d-check-verify` | Version des abgelegten d-check gegen `d-check.mk` |

Woher das Soll kommt und wo geprüft wird, legt [`MR-003`](../conventions.md#aktive-adaptionen) fest. Fehlt d-check,
legt `make dcheck-fetch` es ab (braucht Netz).

## Grenze — was das Grün nicht abdeckt

1. **Drift zwischen zwei Läufen:** Der Check stellt die Umgebung zum Zeitpunkt des Laufs fest.
2. **Werkzeuge außerhalb der Inventare:** Die Inventare sind von Hand gepflegt; eine Probe in leerer Umgebung belegt
   ihre Vollständigkeit nicht.
3. **Build-Werkzeuge:** JDK, Maven, `shellcheck` und `bats` stehen in `tools/repo/tool-pins.txt`; `.viper.sh` prüft sie
   beim Einrichten, kein Gate.
4. **Keine Isolation:** Weitere Programme im `PATH` bleiben unbemerkt.
5. **d-check:** Verglichen wird die gemeldete Version, nicht der Digest.

## Ausgabe und Ausgänge

| Exit | Bedeutung |
|---|---|
| 0 | jedes Pflicht-Werkzeug trägt sein Soll |
| 1 | Befund über die Umgebung, je Werkzeug eine Zeile |
| 2 | Inventar unlesbar oder fehlerhaft |

## Bindung

[`SPEC-487`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) ·
[`ADR-0063`](../../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) ·
[`MR-003`](../conventions.md#aktive-adaptionen)

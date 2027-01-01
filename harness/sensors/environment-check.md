# `make environment-check` — prüft, ob die Umgebung die deklarierte ist

## Vertrag

Rot heißt: Ein Werkzeug eines Inventars fehlt, weicht vom Soll ab oder hat die Fähigkeit nicht, die ein Skript
braucht. Das ist ein Befund über die Umgebung, nicht über den Inhalt des Repositorys. Die Prüfung steht in `make gates`
vor den übrigen Checks. Die ersten vier Werkzeugprüfungen unten laufen vor jedem inhaltlichen Check, durch
Ordnungskanten in `repo.mk`, auch mit `make -j`; ein Check aus `make gates`, einzeln aufgerufen, fährt sie ebenso
zuerst. Außerhalb der Gate-Kette liegen `make docs-check` und die `doc-*`-Targets; sie laufen ohne Werkzeugprüfung.
Umfasst ein Aufruf `make architecture-check` oder `make architecture-fixtures`, allein oder wie in `make gates`, läuft
nach den vier `make a-check-verify` vor jedem inhaltlichen Check dieses Aufrufs; andere Aufrufe fahren es nicht.
Prüfformen, Vergleich und Ausgänge legt
[`SPEC-487`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) fest.

## Inventar und Soll

| Gate | Inventar bzw. Gegenstand |
|---|---|
| `make environment-check` | `tools/harness/environment-inventory.txt`, vom Werkzeug `ai-harness-init` geschrieben |
| `make environment-check-repo` | `tools/repo/environment-inventory.txt`, Werkzeuge der Repo-Skripte |
| `make d-check-verify` | Version des abgelegten d-check gegen `d-check.mk` |
| `make build-tools-verify` | jedes Werkzeug aus `tools/repo/tool-pins.txt` einschließlich JDK-`javac` und `javap` gegen seinen Pin, Gradle gegen die Wrapper-Konfiguration |
| `make a-check-verify` | Image von a-check unter dem Digest aus `a-check.mk`, Ausgabe von `--version` gegen die Version dort |

Woher das Soll kommt und wo geprüft wird, legt [`MR-003`](../conventions.md#aktive-adaptionen) fest. Fehlt d-check,
legt `make dcheck-fetch` es ab, fehlt das Image von a-check, holt es `make a-check-fetch` (beide brauchen Netz).

## Lokaler Stempel

`make build-tools-verify` übernimmt sein letztes grünes Ergebnis mit Exit 0 und nennt das in der Ausgabe, solange
Skripte, Pins, Wrapper-Dateien und Werkzeugdateien ihr Merkmal behalten. Merkmal und Ablauf legt
[`SPEC-513`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6 Nr. 11 fest. Der Stempel liegt
unter `.harness/state/lokaler-stempel/` und gilt allein für diesen Arbeitsbaum; wer die Prüfung auf jeden Fall fahren
will, löscht ihn. Die übrigen Werkzeugprüfungen fahren immer. Die Fälle fährt `make stempel-probe`.

## Grenze — was das Grün nicht abdeckt

1. **Drift zwischen zwei Läufen:** Der Check stellt die Umgebung zum Zeitpunkt des Laufs fest.
2. **Werkzeuge außerhalb der Inventare:** Die Inventare sind von Hand gepflegt; eine Probe in leerer Umgebung belegt
   ihre Vollständigkeit nicht.
3. **Build-Werkzeuge:** `make build-tools-verify` vergleicht die Ablage im Werkzeugverzeichnis, nicht, was im `PATH`
   liegt. Verglichen wird die gemeldete Version, nicht die Prüfsumme; die der Gradle-Distribution prüft der Wrapper
   allein beim Laden. `environment-check.sh` trägt diese Prüfung nicht: Seine Prüfform `exakt` sucht im `PATH`, fragt
   mit `<werkzeug> version` und nimmt das Soll aus dem Inventar.
4. **Keine Isolation:** Weitere Programme im `PATH` bleiben unbemerkt.
5. **d-check:** Verglichen wird die gemeldete Version, nicht der Digest. Bei a-check gelten Digest und Version.
6. **Übernommenes Ergebnis:** Unbemerkt bleiben ein Werkzeug mit anderem Inhalt bei gleichem Namen, gleicher Größe und
   gleichen Zeiten und eine Änderung außerhalb der Werkzeugverzeichnisse, etwa an einer Systembibliothek.

## Ausgabe und Ausgänge

| Exit | Bedeutung |
|---|---|
| 0 | jedes Pflicht-Werkzeug trägt sein Soll |
| 1 | Befund über die Umgebung, je Werkzeug eine Zeile |
| 2 | Inventar unlesbar oder fehlerhaft; bei `make a-check-verify` ein fehlender oder fehlerhafter Pin und ein nicht erreichbares Docker |

`make a-check-verify` endet mit Exit 1, wenn das Image fehlt, a-check nicht startet, eine andere Version meldet oder
seine Ausgabe nicht genau die Zeile `a-check <Version>` ist. Die Meldung nennt gepinnten Digest, gepinnte und gemeldete
Version, soweit sie vorliegen. `make` selbst endet bei jedem roten Gate mit Exit 2 und nennt den Exit des Gates als
„Fehler“ bzw. „Error“.

## Bindung

[`SPEC-487`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) ·
[`ADR-0063`](../../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) ·
[`ADR-0211`](../../docs/plan/adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md) ·
[`MR-003`](../conventions.md#aktive-adaptionen)

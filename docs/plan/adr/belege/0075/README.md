# Belege zu ADR-0075

Stand: 2026-12-02. Proben zu [ADR-0075](../../0075-offene-dod-haken-in-abgeschlossenen-plaenen-als-gate.md);
abgelegt nach [MR-001](../../../../../harness/conventions/MR-001-belege-der-adrs.md).

Werkzeug: das abgelegte d-check, `version.txt` nennt Tag und Digest aus `d-check.mk` und die Ausgabe von `--print-mk`
(Version v0.93.0). Aufruf: `bash docs/plan/adr/belege/0075/lauf.sh`; braucht git und python3, kein Docker und kein Netz.
Jede Probe läuft über eine Kopie des eingecheckten Baums (`git archive HEAD`); `.d-check.yml` des Repositories und alle
Dateien im Baum bleiben unberührt. Die Konfiguration einer Probe ist die des Repositories mit einem zusätzlichen Eintrag
im Block `structure`, gewählt mit `--config`; `<probe>.out` (Befunde), `.err` (Zusammenfassung der Module) und `.exit`
liegen neben dem Skript. Ein Plan, den eine Probe anlegt, ist eine Abwandlung von `slice-025-sicht-verlinkung.md` (die
Zeile des Falls steht in der Tabelle) mit der Nummer 099 und einem leeren Report unter `docs/reviews/`, damit das
Modul `reviews` nichts meldet, was nicht Gegenstand der Probe ist.

**Der Eintrag** (`soll`, `repo-neu`): `max-open-tasks: 0` auf `## 2. Definition of Done` jedes Plans direkt unter
`done/`, `open-tasks-require-marker: "Gegenstand"` mit der Suche in der Closure-Notiz. **Marke ohne Fettschrift und
Doppelpunkt:** die Konfiguration trägt das bloße Wort; d-check macht daraus `**Gegenstand:**`. Die Schreibweise
`"**Gegenstand:**"` in der Konfiguration packt doppelt (`repo-marke-fett`: der Befund nennt `****Gegenstand:**:**`)
und färbt jeden der vier Pläne rot, die die Zeile tragen.

## Bestand

| Probe | Der Baum zeigt | Ergebnis |
|---|---|---|
| `offene-haken.txt` | offene Kästchen je Plan unter `done/` | vier Pläne mit 6, 6, 6 und 4 offenen Kästchen; 28 Kurzfassungen in Unterverzeichnissen |
| `archive-haken.txt` | die 28 archivierten Pläne, aus den ZIP gelesen | alle 28 mit offenem Kästchen; zwei mit Zeile `Gegenstand:`; bei 26 ist das einzige offene Kästchen das der drei Paarungen, ohne Zeile |
| `repo-alt` | Konfiguration des Repositories, ohne Eintrag | Exit 0, 0 Befunde |
| `repo-neu` | mit dem Eintrag | Exit 0, 0 Befunde: die vier Pläne tragen die Zeile |
| `repo-ohne-marke` | derselbe Eintrag ohne Marke | 22 `section-tasks-open`, je offenem Kästchen eines auf seiner Zeile; die Marke tilgt sie in `repo-neu` |
| `repo-marke-fett` | Marke `"**Gegenstand:**"` in der Konfiguration | 4 `section-open-tasks-marker-missing`, Marke doppelt gepackt |
| `repo-rekursiv-ohne` | Glob `**/slice-*.md`, `sections: each`, ohne Ausnahme | 28 `section-missing`: die Kurzfassungen tragen keine Abschnitte |
| `repo-rekursiv-mit` | dazu `exempt-paths` für `altbestand` und `wave-*` | 0 Befunde; die Ausnahme nimmt genau die Dateien aus, die die Regel sonst läse |
| `zeit.txt` | zwölf Läufe je Konfiguration, abwechselnd | `repo-alt` und `repo-neu` gleichauf, gut eine Sekunde |

## Rot (Mutation gesehen)

Alle haben einen gelieferten Plan unter `done/` (Abwandlung von `slice-025-sicht-verlinkung.md`) mit offenen
Kästchen in der DoD und Exit 1 mit genau einem Befund.

| Probe | Die Abwandlung | Befund |
|---|---|---|
| `rot-ohne-zeile` | die Zeile `Gegenstand:` der Closure-Notiz entfällt (die Prosa der Notiz nennt das Wort weiter) | `section-open-tasks-marker-missing` |
| `rot-ohne-fett` | die Zeile lautet `- Gegenstand:` ohne Fettschrift | `section-open-tasks-marker-missing` |
| `rot-prosa` | die Zeile lautet `- Der Gegenstand liegt bei …` | `section-open-tasks-marker-missing` |
| `rot-falscher-abschnitt` | die fette Zeile steht in §6 statt in der Closure-Notiz | `section-open-tasks-marker-missing` |
| `rot-ueberschrift` | die Überschrift der DoD heißt `## 2. DoD` | `section-missing` |
| `rot-kurzfassung` | eine Kurzfassung ohne Abschnitte liegt flach unter `done/` | `section-missing` |
| `rot-stern` | alle offenen Kästchen mit `*` statt `-` als Listenmarke, ohne Zeile | `section-open-tasks-marker-missing` |

## Grün und blind

| Probe | Die Abwandlung | Ergebnis |
|---|---|---|
| `gruen-marke-doppelpunkt-aussen` | `- **Gegenstand**:` | Exit 0 |
| `gruen-marke-ohne-listenpunkt` | `**Gegenstand:**` ohne Listenpunkt am Zeilenanfang | Exit 0 |
| `gruen-alle-gesetzt` | alle Kästchen gesetzt, keine Zeile | Exit 0: die Marke gilt nur, wo ein Haken offen ist |
| `gruen-zitat` | die offenen Kästchen im Zitat (`> - [ ]`), keine Zeile | Exit 0: Grenze der Zählung |
| `gruen-zaun` | ein offenes Kästchen in einem Zaun, die übrigen gesetzt, keine Zeile | Exit 0: Grenze der Zählung |
| `blind-zaun` | ein Zaun ohne Ende vor den Kästchen, keine Zeile | allein `fence-unclosed` des Moduls `spans`, kein Befund von `structure` |

**Was die Probe nicht belegt.** Sie zeigt das Verhalten von d-check v0.93.0 an dieser Konfiguration, nicht, dass eine
Zeile `Gegenstand:` wahr ist. Die Pläne der Abwandlungen sind Kopien eines gelieferten Plans, keine Pläne mit
übernommenem Gegenstand. Die Zeiten stammen von einem Rechner mit der Last des Laufs; verglichen werden nur die Läufe
in `zeit.txt`.

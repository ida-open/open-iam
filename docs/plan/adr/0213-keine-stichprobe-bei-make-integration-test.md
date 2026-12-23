# ADR-0213: Keine Stichprobe bei `make integration-test`

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** teilweise, je allein in den Sätzen aus [Umfang der Ablösung](#umfang-der-ablösung):
[ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 3 und Nr. 4 c) und
[ADR-0210](0210-keine-stichprobe-ueber-gueltige-stempel.md) Nr. 5 und Zeile P8 der Fitness Function.

**Bezug:** keine Anforderung des Lastenhefts; die Laufzeit der Prüfläufe ist ein Werkzeug der Entwicklung.

**Schärft:** [`SPEC-542`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 4 und
Nr. 11

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

`make integration-test` fährt jede Integrations- und Generator-Einheit ohne passenden Stempel und dazu eine mit
passendem, gewählt nach dem Hash des Arbeitsbaums ([ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 3).
[ADR-0210](0210-keine-stichprobe-ueber-gueltige-stempel.md) hat dieselbe Wahl für `make test` abgeschafft und für
diesen Lauf als Frage offen gelassen.

**Entscheidung des Operators vom 2026-12-23:** Die Stichprobe fällt auch hier dauerhaft weg; der Bau ist freigegeben.

Heute gibt es fünf solche Einheiten. Jeder Lauf mit lauter passenden Stempeln startet also Docker für eine von ihnen.
Wie lange eine Einheit dauert, ist nicht gemessen.

## Entscheidung

Wir wählen: **Auch `make integration-test` übernimmt jeden passenden Stempel und fährt von sich aus nur Einheiten ohne
passenden.**

1. **Keine automatische Stichprobe.** Passt jeder Stempel, fährt der Lauf keine Einheit und startet Docker nicht. Das
   gilt an jedem Stand, auch an der Closure einer Welle.
2. **Die Wahl von Hand bleibt, ohne Pflicht.** `STICHPROBE_INTEGRATION=<Kennung>` fährt bei `make integration-test` die
   genannte Einheit trotz passendem Stempel, mit dem heutigen Ausgang: `PASS` schreibt den Stempel nicht neu; sonst
   fällt er weg, und der Lauf endet mit Exit 1 oder 2. Kein Gate und keine Closure verlangt sie.
3. **Lockerung.** Das ist eine Lockerung nach `AGENTS.md` §3.6, und diese ADR ist die dort verlangte. Kein Pflichtlauf
   nach ADR-0102 Nr. 4 entfällt, und das Release fährt diese Einheiten weiter ohne Stempel.

## Umfang der Ablösung

Alles hier nicht Genannte gilt fort.

| Stelle | Ausgang |
|---|---|
| ADR-0102 Nr. 3, Satz 1 „und zusätzlich eine mit gültigem …“ samt Auswahl nach dem Hash | abgelöst durch Nr. 1 und 2 |
| ADR-0102 Nr. 3, „Ist sie nicht `PASS`, löscht der Lauf ihren Stempel …“ | gilt fort, allein für die Wahl von Hand |
| ADR-0102 Nr. 3, `make gates` fährt keine Integrationseinheit | gilt fort |
| ADR-0102 Nr. 4 c), „(Stempel und Stichprobe)“ | die Stichprobe entfällt; das Aggregat bleibt Pflicht an der Welle-Closure |
| ADR-0102 §Umfang, die Zeilen zu ADR-0070 Nr. 8 und ADR-0071 Nr. 3 c), soweit sie eine Stichprobe nach Nr. 3 nennen | gelten fort, allein für die Wahl von Hand |
| ADR-0102 §Konsequenzen, Docker-Daemon und Kernel: „bis die Stichprobe die Einheit trifft oder das Release …“ | abgelöst durch [Konsequenzen](#konsequenzen) |
| ADR-0102 Trigger „die Stichprobe eine Integrationseinheit nicht `PASS` findet“ | abgelöst durch den Trigger hier |
| ADR-0210 Nr. 5, Umfangszeile zu ADR-0102 Nr. 3 und Zeile P8 der Fitness Function | abgelöst; die offene Frage dort ist beantwortet |
| ADR-0210 §Texte außerhalb der Spezifikation und „P8 … bleiben“, soweit sie `make integration-test` unverändert lassen | abgelöst durch [Texte außerhalb der Spezifikation](#texte-außerhalb-der-spezifikation) und I1 bis I6 dieser ADR |

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — wie bisher, eine Einheit je Lauf | Ein Unterschied an Docker oder Kernel fällt irgendwann auf | Jeder Lauf startet Docker, auch wenn sich nichts geändert hat; andere Regel als bei `make test` |
| B — allein an der Closure einer Welle | Die Gegenprobe bleibt an einem festen Punkt | Der Operator hat einen festen Punkt für `make test` schon abgelehnt; ein weiterer Sonderfall |
| **C — keine, Wahl von Hand bleibt (gewählt)** | Dieselbe Regel überall; kleinster Umbau | Ein Unterschied an Docker oder Kernel hält bis zu einem geänderten Eingang oder zum Release |
| D — keine, auch keine Wahl von Hand | Eine Variable weniger | Wer eine Einheit gezielt nachfahren will, muss ihren Stempel löschen |

## Konsequenzen

- Positiv: `make integration-test` mit lauter passenden Stempeln läuft ohne Docker durch.
- Negativ, akzeptiert: Ein Verhalten, das allein am Docker-Daemon oder am Kernel liegt, ein wackliger Test und ein
  verdeckter Eingang halten ein altes `PASS`, bis sich ein Eingang ändert, `STICHPROBE_INTEGRATION` die Einheit nennt
  oder das Release sie ohne Stempel fährt. Grund: Die Images sind per Digest gepinnt, und das Release bleibt als Netz.
- Negativ, akzeptiert: An der Closure einer Welle belegt `make integration-test` bei lauter passenden Stempeln allein,
  dass sie zum Stand passen. Die E2E laufen dort weiter in jedem Fall.
- Bau: Er ändert dasselbe Skript wie der Bau von ADR-0210. Beide in einem Lauf machen die Stempel nur einmal ungültig.
  `arbeitsbaum_hash` in `tools/repo/stempel.sh` hat danach keinen Aufrufer mehr und entfällt. I1 ersetzt den Fall
  „Aggregat mit Stempeln: eine Stichprobe“ der Integrationsprobe.
- Folgepflicht (Annahme): Text aus [Entwurf der Spezifikation](#entwurf-der-spezifikation) mit Zeile in der Historie;
  Vermerk der Teilablösung im Index bei ADR-0102 und ADR-0210.

## Fitness Function

Alle Fälle laufen in `tools/repo/integration-probe.sh`, Satz `fixtures-integration-probe` von `make stempel-probe`, und
damit in `make gates`, ohne Docker. Rot macht sie die genannte Mutation von `tools/repo/stempel.sh`.

| Nr. | Fall | Erwartet | Rote Mutation |
|---|---|---|---|
| I1 | Aggregat, jeder Stempel passt | Exit 0, jede Einheit `uebernommen`, keine gefahren, Docker nicht gerufen, `stempel/` unverändert | Wahl nach dem Hash des Arbeitsbaums wieder eingesetzt |
| I2 | Aggregat, der Stempel einer Einheit passt nicht, der andere passt | Allein die eine fährt und bekommt ihren Stempel | wie I1 |
| I3 | `STICHPROBE_INTEGRATION` nennt eine Einheit mit passendem Stempel, je Art einmal | Allein sie fährt; `PASS`, Stempel nicht neu geschrieben | die genannte Wahl wird übergangen |
| I4 | Wie I3, das Laufskript endet mit 1 und mit 3 | Exit 1 und 2; ihr Stempel fällt weg, der andere bleibt | der Stempel bleibt nach rotem Lauf; der Exit wird verworfen |
| I5 | `STICHPROBE_INTEGRATION` nennt eine Einheit ohne passenden Stempel | Sie fährt und bekommt ihren Stempel | der Lauf behandelt sie als Stichprobe und schreibt keinen |
| I6 | `STICHPROBE_INTEGRATION` nennt eine fremde Kennung | Exit 2 vor Docker, kein Stempel geändert | die Prüfung der Kennung entfällt |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text.

**SPEC-542 Anm. 10 Nr. 4** — von „`make integration-test` fährt zusätzlich eine Einheit …“ bis „… andere Kennung ist
Exit 2.“ neu:

> Von sich aus fährt kein Lauf eine Einheit mit passendem Stempel; passt jeder, startet er Docker nicht. **Stichprobe
> von Hand:** `STICHPROBE_INTEGRATION=<Kennung>` nennt `make integration-test` eine Einheit mit passendem Stempel, die
> trotzdem fährt; kein Gate und keine Closure verlangt das. Ist sie `PASS`, schreibt der Lauf ihren Stempel nicht neu.
> Hat die genannte Einheit keinen passenden Stempel, fährt sie wie ohne Nennung und bekommt ihn nach `PASS`. Die
> Variable nennt allein Einheiten nach Nr. 2 und Nr. 8 b), jede andere Kennung ist Exit 2.

**SPEC-542 Anm. 10 Nr. 11** — „hält ein altes `PASS`, bis die Stichprobe die Einheit trifft oder das Release sie ohne
Stempel fährt“ wird:

> hält ein altes `PASS`, bis sich ein Eingang der Einheit ändert, `STICHPROBE_INTEGRATION` sie nennt oder das Release
> sie ohne Stempel fährt

**Gelesen und unverändert:** SPEC-513 Anm. 6 Nr. 1 und Nr. 6 verweisen für diese Einheiten auf SPEC-542 Anm. 10 Nr. 4
und nennen `STICHPROBE_INTEGRATION` als deren Wahl; das trifft weiter zu. SPEC-542 Anm. 10 Nr. 6 verlangt an der Closure
gültige Stempel und an der Welle-Closure den Lauf, keine Stichprobe. SPEC-542 Anm. 10 Nr. 10 nennt die Variable allein
mit einer fremden Kennung (I6). SPEC-054 nennt keine Stichprobe.

**Historie, mit der Annahme:**

> | 2026-12-23 | Auch `make integration-test` fährt von sich aus keine Einheit mit passendem Stempel mehr;
> `STICHPROBE_INTEGRATION` bleibt als Wahl von Hand (SPEC-542 Anm. 10 Nr. 4 und Nr. 11) |

## Texte außerhalb der Spezifikation

Diese Texte ändert der Bau im selben Commit wie das Skript.

| Datei | Was sich ändert |
|---|---|
| `harness/README.md` §Sensors, Zeile `make integration-test` | „sowie Stichprobe“ entfällt; Bindung an diese ADR |
| `harness/sensors/integration-test.md` §Ablauf | „im Aggregat fährt eine davon als Stichprobe“ wird „von sich aus fährt keine davon“; `STICHPROBE_INTEGRATION` als freiwillige Wahl; ohne ungültigen Stempel startet Docker nicht |
| `docs/developer/bauen-und-testen.md`, Zeile `make integration-test` | „und fährt eine als Stichprobe“ entfällt |
| `.claude/commands/close-welle.md`, Schritt 1 | „mit Stempeln und Stichprobe“ wird „mit Stempeln“ |
| `repo.mk`, Hilfetext von `integration-test` | „und eine Stichprobe“ entfällt |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn eine Integrations- oder Generator-Einheit mit passendem Stempel beim Fahren auf demselben Stand rot
ist, im Release oder mit `STICHPROBE_INTEGRATION` (ein Fall, ohne gestellten Fehler; festgehalten im
Beobachtungs-Register unter `BEO-ALL/eingang-eines-stempels-fehlt`, bei einem wackligen Test unter
`BEO-ALL/flackernder-fall-unter-last`).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed | Entscheidung des Operators vom 2026-12-23: Stichprobe auch hier dauerhaft weg, Bau freigegeben |
| 2026-12-23 | `Accepted` durch den Operator | Befunde des Reviews vorher eingearbeitet, Text in die Spezifikation übernommen |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0213`.

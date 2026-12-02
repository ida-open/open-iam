# ADR-0071: Tests mit Testumgebung außerhalb von `make gates`

**Status:** Proposed

**Datum:** 2026-12-02

**Autor:** Claude Code (Architect)

**Supersedes:** [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md), allein in den Stellen, die §Umfang der
Ablösung nennt: der Halbsatz „läuft in jedem `make gates`“ von Nr. 3 für die Durchstich-Targets und die Tests mit
Testumgebung.

**Bezug:**
[`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e),
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md), [ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)

**Schärft:** — Die Spezifikation legt nicht fest, welche Prüfungen `make gates` fährt;
[`SPEC-513`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6 Nr. 1 sagt für die hier
betroffenen Prüfungen allein „nie gestempelt“, und das gilt unverändert.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 3 zählt `make durchstich`, jeden Test mit Testumgebung
über Docker Compose, Netz oder laufenden Dienst, jeden Contract-Test und jeden E2E-Lauf zu dem, was nie gestempelt
wird und in jedem `make gates` läuft. `repo.mk` und `harness/README.md` §Sensors führen `make durchstich`,
`make durchstich-keycloak`, `make durchstich-ganzer-weg` und `make skalierungsmessung` dagegen als Werkzeug, kein
Gate. Der Widerspruch fiel im Trigger-Audit einer Welle-Closure auf; die Trigger für die Frage, ob ein
Durchstich-Target in `make gates` kommt, sind eingetreten.

Gemessen auf einem frischen Klon: `make gates` ≈ 40 s, `make durchstich-ganzer-weg` allein 57 s mit Docker, PostgreSQL
und Keycloak; ein roter Lauf wartet bis zu 60 s je Frist. `make durchstich` und `make durchstich-keycloak` decken
Fälle, die der ganze Weg nicht fährt (Mandantentrennung, Fencing, Abweisung der Schranke, Ausfall des Connectors).
Die Gates laufen am Rechner und ohne Netz (`harness/README.md` §Safety); ein Durchstich braucht Docker und beim ersten
Lauf Netz ([ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)).

Vorgaben des Operators: `make gates` ist schnell; kein Volllauf; Ziel ist das Framework, kein 100-%-Gate; eine
Lockerung braucht eine ADR (`AGENTS.md` §3.6).

Ein fehlender, nicht ausgeführter oder fehlgeschlagener Contract-Test oder E2E-Lauf blockiert die Freigabe
([`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e)). Das ist das
Release-Gate eines Release, nicht `make gates` vor einer Übergabe.

## Entscheidung

Wir wählen **Tests mit Testumgebung als Werkzeug außerhalb von `make gates`, mit Pflichtlauf an der Closure**
(Option C).

1. **Lockerung.** `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` und jeder Test mit
   Testumgebung über Docker Compose, Netz oder laufenden Dienst — auch ein Contract-Test oder E2E-Lauf mit
   Testumgebung — sind kein Teil von `make gates`. Das ist eine Lockerung nach `AGENTS.md` §3.6, und diese ADR ist
   die dort verlangte. Sie bleiben nie gestempelt.
2. **Was bleibt.** Das Übersetzen aller Artefakte samt Quellsatz `durchstich` läuft in jedem `make gates`; ein Test
   mit Testumgebung übersetzt also in jedem Lauf, er fährt nur nicht. Alles Übrige von Nr. 3 der
   [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) gilt unverändert.
3. **Pflichtlauf an der Closure.**
   - a) **Slice:** Ändert ein Slice `referenzanwendung/`, ein Skript oder eine Compose-Datei eines Durchstich-Targets
     oder einen Test mit Testumgebung, belegt seine DoD einen grünen Lauf jedes Targets, das einen berührten Test fährt,
     auf dem Stand der Verifikation.
   - b) **Welle:** Die Closure jeder Welle belegt auf einem frischen Klon des Closure-Stands je einen grünen Lauf jedes
     Targets, das bei der Closure einen Test mit Testumgebung fährt — heute `make durchstich`,
     `make durchstich-keycloak` und `make durchstich-ganzer-weg`.
   - c) Beleg ist Exit 0 mit Commit in DoD bzw. Closure-Notiz. Ein roter Lauf hält die Closure auf.
4. **Messwerkzeug.** `make skalierungsmessung` misst, es prüft nicht; es liegt außerhalb von `make gates` ohne
   Pflichtlauf nach Nr. 3. Wann es läuft, legt die Messung fest.
5. **Freigabe.** Das Release-Gate nach
   [`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
   [`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) und
   [`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) fährt seine
   Contract-Tests und E2E-Läufe selbst, nie gestempelt, nie übernommen. Diese ADR berührt es nicht.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts tun | Kein Aufwand | Accepted-ADR und Gate-Kette widersprechen sich weiter; jeder Lauf liest eine Zusage, die nicht gilt |
| B — Durchstich-Targets in `make gates` | Stärkster Beleg; jede Übergabe fährt den Weg | ≈ 40 s werden mehr als 2 min, rot bis zu 60 s je Frist; braucht Docker und beim ersten Lauf Netz, gegen netzlose Gates; wächst mit jedem Adapter und Connector |
| **C — Werkzeug, Pflichtlauf an Slice- und Welle-Closure (gewählt)** | `make gates` bleibt schnell und netzlos; kein neues Target, keine neue Mechanik; der Weg läuft, wo er sich ändert, und mindestens je Welle | Ein Bruch durch Code außerhalb von Nr. 3 a) fällt erst an der nächsten Welle-Closure auf; den Pflichtlauf hält kein Gate, sondern die Verifikation |
| D — Eigenes Target `make gates-umgebung` neben `make gates` | Ein Name für alle Läufe mit Testumgebung | Ein zweiter Gate-Satz, den niemand erzwingt; der Name verspricht ein Gate; dieselbe Pflicht wie C, mit einem Target mehr zu pflegen |
| E — Stempel über den Quellsatz `durchstich` | Läuft nur bei geändertem Eingang | Gegen Nr. 3 der [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) und deren Negativ: Umgebung und Image-Digests liegen außerhalb der Hülle; die Hülle der Referenzanwendung erreicht fast jedes Projekt, fast jede Code-Änderung fährt 57 s und mehr; braucht Docker im Gate |

## Umfang der Ablösung

[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) (Accepted); alles Übrige gilt weiter, darunter „nie
gestempelt“ für jede in Nr. 3 genannte Prüfung und der Ort eines Tests mit Testumgebung in eigenem Task:

| Stelle | Ausgang |
|---|---|
| Nr. 3, „läuft in jedem `make gates`“, soweit es `make durchstich`, jeden Test mit Testumgebung und jeden Contract-Test oder E2E-Lauf mit Testumgebung trifft | abgelöst durch Nr. 1 und 3 |
| §Konsequenzen, erster Punkt, „außer den nie gestempelten Prüfungen“, soweit er diese Prüfungen meint | abgelöst: Sie fahren nicht in `make gates` |

## Konsequenzen

- Positiv: `make gates` bleibt bei ≈ 40 s, ohne Docker und ohne Netz. Gate-Kette, `repo.mk` und ADR sagen dasselbe.
- Negativ, akzeptiert: Ein Bruch des Durchstichs durch eine Änderung außerhalb von Nr. 3 a), etwa im Kern, bleibt bis
  zur nächsten Welle-Closure oder zum nächsten Slice nach Nr. 3 a) unbemerkt. Grund: Übersetzen und `make test` halten
  die Typen und die Logik ohne Testumgebung in jedem Lauf; der Durchstich prüft das Zusammenspiel mit PostgreSQL und
  Keycloak, dessen Bruch eine Welle tragen kann. Trigger unten.
- Negativ, akzeptiert: Ob eine Closure ihren Pflichtlauf belegt, prüft kein Gate. Grund: Die Verifikation prüft die
  DoD ohnehin Zeile für Zeile; ein Wächter wäre nur Kandidat (Baseline-Regelwerk `modul-13-quality-gates.md`
  §Guard-Härtung).
- Folgepflicht: In `harness/README.md` §Sensors tragen die Zeilen der Durchstich-Targets die Bindung an diese ADR, und
  „Nicht behauptet“ nennt, dass `make gates` sie nicht fährt.
- Folgepflicht (bei Annahme): Der ADR-Index vermerkt bei [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) die
  Teilablösung.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Stempel-Prüfung nach [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) | Ein Stempel für eine Prüfung, die nie gestempelt wird, macht sie rot (Exit 1) — hält Nr. 1, Satz 3 | `make stempel-check` |
| Übersetzen in `make test` | Ein Test mit Testumgebung, der nicht übersetzt, macht `make gates` rot — hält Nr. 2 | `make test` |
| Verifikation (kein Gate, Grenze) | DoD bzw. Closure-Notiz belegen den Pflichtlauf nach Nr. 3 mit Exit 0 und Commit | — |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Pflichtlauf nach Nr. 3 einen Bruch findet, den eine Änderung außerhalb von Nr. 3 a) verursacht hat (Messgröße:
  zwei Fälle in einer Welle) — dann trägt die Slice-Regel nicht;
- eine Closure ohne Beleg des Pflichtlaufs nach `done/` geht (ein Fall);
- ein CI-Runner hinzukommt, der Docker und Netz bereitstellt;
- die Durchstich-Targets zusammen unter 10 s laufen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Proposed; Durchsicht in getrenntem Kontext steht aus | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).

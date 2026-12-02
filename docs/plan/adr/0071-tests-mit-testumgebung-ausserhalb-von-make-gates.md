# ADR-0071: Tests mit Testumgebung außerhalb von `make gates`

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Claude Code (Architect)

**Supersedes:** [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md), allein in den Stellen, die §Umfang der
Ablösung nennt: der Halbsatz „läuft in jedem `make gates`“ von Nr. 3 für die Durchstich-Targets und die Tests mit
Testumgebung, die die Spezifikation keiner Stufe „Pull Request“ zuweist.

**Bezug:**
[`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e),
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md), [ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)

**Schärft:** — Die Spezifikation legt nicht fest, welche Prüfungen `make gates` fährt;
[`SPEC-513`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6 Nr. 1 sagt für die hier
betroffenen Prüfungen allein „nie gestempelt“, und das gilt unverändert. Die Stufen „Pull Request“ in
[`SPEC-054`](../../../spec/specification.md#spec-054--gate-stufen-und-exit-codes),
[`SPEC-088`](../../../spec/specification.md#spec-088--ci-stufen-make-targets-und-exit-codes) und
[`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix) berührt diese ADR nicht (Nr. 1).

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

Gemessen ([`belege/0071/`](belege/0071/README.md)): `make gates` 41 s mit übernommenen Stempeln,
`make durchstich-ganzer-weg` allein 57 s auf einem frischen Klon mit Docker, PostgreSQL und Keycloak; ein roter Lauf
wartet bis zu 60 s je Frist. `make durchstich` und `make durchstich-keycloak` decken Fälle, die der ganze Weg nicht
fährt (Mandantentrennung, Fencing, Abweisung der Schranke, Ausfall des Connectors). Die Gates laufen am Rechner und
ohne Netz (`harness/README.md` §Safety); ein Durchstich braucht Docker und beim ersten Lauf Netz
([ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)).

Vorgaben des Operators: `make gates` ist schnell; kein Volllauf; Ziel ist das Framework, kein 100-%-Gate; eine
Lockerung braucht eine ADR (`AGENTS.md` §3.6).

Ein fehlender, nicht ausgeführter oder fehlgeschlagener Contract-Test oder E2E-Lauf blockiert die Freigabe
([`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e)). Das ist das
Release-Gate eines Release, nicht `make gates` vor einer Übergabe. Die Spezifikation führt außerdem eine Stufe „Pull
Request“, die den Merge blockiert: das Smoke-Subset von `make e2e-embedded` gegen eine echte Testdatenbank, die
betroffenen Fixtures von `make contract-test` und schnelle Negativtests der Basiskomposition. Ob diese Stufe in einem
Repo ohne CI-Runner `make gates` ist, legt keine Quelle fest; die Targets gibt es noch nicht.

## Entscheidung

Wir wählen **Tests mit Testumgebung als Werkzeug außerhalb von `make gates`, mit Pflichtlauf an der Closure**
(Option C).

1. **Lockerung.** `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` und jeder Test mit
   Testumgebung über Docker Compose, Netz oder laufenden Dienst sind kein Teil von `make gates`. Das ist eine
   Lockerung nach `AGENTS.md` §3.6, und diese ADR ist die dort verlangte. Sie bleiben nie gestempelt. Ausgenommen ist
   jede Prüfung, die die Spezifikation der Stufe „Pull Request“ zuweist (`SPEC-054`, `SPEC-088`, `SPEC-111`; die drei
   Targets oben nennt sie nicht): Für sie
   gilt Nr. 3 der [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) unverändert, bis die Spezifikation sagt,
   wo diese Stufe läuft.
2. **Was bleibt.** Das Übersetzen aller Artefakte samt Quellsatz `durchstich` läuft in jedem `make gates`; ein Test
   mit Testumgebung übersetzt also in jedem Lauf, er fährt nur nicht. Alles Übrige von Nr. 3 der
   [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) gilt unverändert.
3. **Pflichtlauf an der Closure.** Gefahren werden je einmal `make durchstich`, `make durchstich-keycloak` und
   `make durchstich-ganzer-weg`, dazu jedes spätere Target nach Nr. 1; Beleg ist Exit 0 mit Commit, ein roter Lauf
   hält die Closure auf.
   - a) **Slice:** an jeder Slice-Closure auf dem Stand der Verifikation, außer der Diff des Slice ändert allein
     Dateien unter `docs/`, `spec/`, `stempel/`, `.claude/` oder `.harness/` oder Markdown-Dateien. Der Implementer
     hängt den Lauf als Sensor-Beleg an (`.claude/commands/implement-slice.md` Schritt 18), die Verifikation bestätigt
     ihn.
   - b) **Welle:** an jeder Welle-Closure auf einem frischen Klon des Closure-Stands, als Beleg in Schritt 1 von
     `.claude/commands/close-welle.md`. Die Welle-Closure führt der Planner ohne Verifier.
   - c) Das ist kein Volllauf nach Nr. 8 der [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md): Der meint
     gestempelte Einheiten, gefahren ohne Stempel. Die Targets hier sind keine Einheit; Nr. 8 gilt unverändert.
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
| B — Durchstich-Targets in `make gates` | Stärkster Beleg; jede Übergabe fährt den Weg | 41 s werden mehr als 2 min, rot bis zu 60 s je Frist; braucht Docker und beim ersten Lauf Netz, gegen netzlose Gates; wächst mit jedem Adapter und Connector |
| **C — Werkzeug, Pflichtlauf an Slice- und Welle-Closure (gewählt)** | `make gates` bleibt schnell und netzlos; kein neues Target; Auslöser geschlossen und ohne Urteil prüfbar; jeder Code-Slice fährt den Weg einmal | Zwischenstände eines Slice und Commits ohne Slice fahren ihn nicht; den Pflichtlauf hält kein Gate |
| D — Eigenes Target `make gates-umgebung` neben `make gates` | Ein Name für alle Läufe mit Testumgebung | Ein zweiter Gate-Satz, den niemand erzwingt; der Name verspricht ein Gate; dieselbe Pflicht wie C, mit einem Target mehr zu pflegen |
| E — Stempel über den Quellsatz `durchstich` | Läuft nur bei geändertem Eingang | Gegen Nr. 3 der [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) und deren Negativ: Umgebung und Image-Digests liegen außerhalb der Hülle; die Hülle der Referenzanwendung erreicht fast jedes Projekt, fast jede Code-Änderung fährt 57 s und mehr; braucht Docker im Gate |

## Umfang der Ablösung

[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) (Accepted); alles Übrige gilt weiter, darunter „nie
gestempelt“ für jede in Nr. 3 genannte Prüfung, der Ort eines Tests mit Testumgebung in eigenem Task und Nr. 8:

| Stelle | Ausgang |
|---|---|
| Nr. 3, „läuft in jedem `make gates`“, soweit es `make durchstich` und jeden Test mit Testumgebung trifft, auch einen Contract-Test oder E2E-Lauf, außer der Stufe „Pull Request“ | abgelöst durch Nr. 1 und 3 |
| §Konsequenzen, erster Punkt, „außer den nie gestempelten Prüfungen“, soweit er diese Prüfungen meint | abgelöst: Sie fahren nicht in `make gates` |

## Konsequenzen

- Positiv: `make gates` bleibt bei 41 s, ohne Docker und ohne Netz. Gate-Kette, `repo.mk` und ADR sagen dasselbe.
- Negativ: Jede Closure eines Slice mit Code kostet einen Lauf der drei Targets, mehr als 57 s. Akzeptiert, einmal je
  Slice statt je Übergabe.
- Negativ, akzeptiert: Zwischenstände eines Slice und Commits auf dem Hauptzweig ohne Slice fahren den Durchstich
  nicht; ein Bruch dort fällt an der nächsten Closure auf. Grund: Übersetzen und `make test` halten Typen und Logik
  ohne Testumgebung in jedem Lauf; die Closure ist der Punkt, an dem ein Stand als fertig gilt.
- Negativ, akzeptiert: Ob eine Closure ihren Pflichtlauf belegt, prüft kein Gate. Am Slice bestätigt die Verifikation
  den Sensor-Beleg; an der Welle steht er als Beleg in Schritt 1 des Ablaufs, den der Planner führt. Ein Wächter wäre
  nur Kandidat (Baseline-Regelwerk `modul-13-quality-gates.md` §Guard-Härtung).
- Folgepflicht (bei Annahme): In `.claude/commands/close-welle.md` Schritt 1 eine Zeile für Nr. 3 b), in
  `.claude/commands/implement-slice.md` Schritt 18 und `.claude/agents/verifier.md` je eine für Nr. 3 a). In
  `harness/README.md` §Sensors tragen die Zeilen der drei Durchstich-Targets und von `make skalierungsmessung` die
  Bindung an diese ADR, und „Nicht behauptet“ nennt den Pflichtlauf an der Closure. Der ADR-Index vermerkt bei
  [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) die Teilablösung.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Stempel-Prüfung nach [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) | Ein Stempel für eine Prüfung, die nie gestempelt wird, macht sie rot (Exit 1) — hält Nr. 1, Satz 3 | `make stempel-check` |
| Übersetzen in `make test` | Ein Test mit Testumgebung, der nicht übersetzt, macht `make gates` rot — hält Nr. 2 | `make test` |
| Grenze, kein Gate | Slice: Sensor-Beleg des Implementers, bestätigt von der Verifikation. Welle: Beleg in Schritt 1 von `close-welle.md`, ohne Verifier | — |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine Closure einen Bruch findet, den ein Commit ohne Slice oder ein Zwischenstand verursacht hat, der zu einem
  anderen Slice gehörte (Messgröße: zwei Fälle in einer Welle);
- eine Closure ohne Beleg des Pflichtlaufs nach `done/` geht (ein Fall; beobachtet im Trigger-Audit der Welle-Closure,
  einen Wächter gibt es nicht);
- die Spezifikation festlegt, wo die Stufe „Pull Request“ läuft;
- ein CI-Runner hinzukommt, der Docker und Netz bereitstellt;
- die Durchstich-Targets zusammen unter 10 s laufen.

## Belege

[`belege/0071/`](belege/0071/README.md): Protokolle von `make gates` und `make durchstich-ganzer-weg`. Nicht gemessen:
`make durchstich`, `make durchstich-keycloak`, Streuung.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Proposed | — |
| 2026-12-02 | Überarbeitet nach Durchsicht in getrenntem Kontext, weiter Proposed: Auslöser des Pflichtlaufs geschlossen, Stufe „Pull Request“ ausgenommen, Träger je Closure, Abgrenzung gegen Nr. 8 der 0070, Belege | Review-Report [`2026-12-02-adr-0071.md`](../../reviews/2026-12-02-adr-0071.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Accepted nach kurzer Nachschau in getrenntem Kontext, ohne Einwand; Folgepflichten nachgezogen | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).

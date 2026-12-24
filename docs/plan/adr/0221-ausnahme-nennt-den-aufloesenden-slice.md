# ADR-0221: Jede befristete Ausnahme nennt den offenen Slice, der sie auflöst

**Status:** Accepted

**Datum:** 2026-12-24

**Autor:** Claude (Architect)

**Supersedes:** —

**Bezug:**
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md) (Ausnahmevertrag),
[ADR-0106](0106-steuerbare-uhr-im-testkit.md) Nr. 3 d) (Ausnahmen zu `SOLID-ZEIT-01`),
[ADR-0211](0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md) (lokaler Stempel der Dokuprüfung),
[ADR-0076](0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) (Proposed; ihre Ausnahmen brauchen nach der Annahme
einen offenen Slice, wie sie es schon vorsieht)

**Schärft:** [`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag),
[`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix),
[`SPEC-054`](../../../spec/specification.md#spec-054--gate-stufen-und-exit-codes),
[`SPEC-513`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6 Nr. 11

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Ausnahme von `make solid-check` trägt Ablauf, Begründung und Genehmigung. Ihr Feld `reviewIssue` nimmt beliebigen
Text an. Die Ausnahme `ZEIT-POLICY-BUDGET` galt bis 2027-06-30, und kein Slice löste sie auf; gemerkt hat es der
Operator, kein Lauf. `AGENTS.md` §3.6 verlangt den Folge-Slice als Text, geprüft wird er nicht.

**Vorgabe des Operators vom 2026-12-24:** Ausnahmen gelten nur vorübergehend; jede braucht einen Slice, der sie auflöst.
Reine Doku-Stände brauchen weiter kein `make gates`, und `make solid-check` bekommt keinen Stempel.

Ob ein Slice offen ist, sagt allein der Ordner seines Plans. Ihn zu verschieben, ist ein reiner Doku-Stand; dort läuft
nur `make docs-check-host`. Eine Prüfung allein in `make solid-check` sähe den Abschluss erst beim nächsten
`make gates`.

## Entscheidung

Wir wählen **`reviewIssue` als Kennung des auflösenden Slice, geprüft in `make solid-check` und vor
`make docs-check-host`**.

1. **Feld.** `reviewIssue` nennt genau einen Slice mit seiner Kennung, ohne Pfad und Titel.
2. **Offen.** Sein Plan liegt unmittelbar in `open/`, `next/` oder `in-progress/`. Ein Plan mit dieser Kennung in
   `done/`, auch in einem Wellen-Ordner und auch neben einem offenen, und ein fehlender Plan machen die Ausnahme
   ungültig. Bevor der Plan nach `done/` geht, ist sie entfernt oder nennt einen anderen offenen Slice.
3. **Ausgang.** Exit 2 vor dem Start der Werkzeuge, wie bei jeder anderen ungültigen Ausnahme. Eine abgelaufene bleibt
   ein Befund mit Exit 1.
4. **Doku-Weg.** `make docs-check-host` prüft vorher dieselben Regeln, ausgenommen den Ablauf, jedes Mal und ohne
   Stempel. Der Aufruf steht in `tools/repo/d-check-gestempelt.sh` vor dem lokalen Stempel. Ein Ablauf hängt am Datum,
   nicht am Doku-Stand; ihn meldet `make solid-check`.
5. **Geltung.** Die Regel gilt für jede Ausnahme nach `SPEC-080`, heute allein bei `make solid-check`. Die Listen und
   das abweichende Ziel der Abdeckung haben kein Ablaufdatum; über sie entscheiden ihre eigenen ADRs und deren
   Re-Evaluierungs-Trigger.

Das ist eine Verschärfung, keine Lockerung nach `AGENTS.md` §3.6. ADR-0014 und ADR-0106 Nr. 3 d) gelten
unverändert; diese ADR ergänzt beide.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — nichts tun, das Review hält die Regel | Kein Aufwand | Genau so blieb die Ausnahme ohne Slice unbemerkt |
| B — Prüfung allein in `make solid-check` | Kleinster Umbau | Der Abschluss des Slice auf dem Doku-Weg bleibt bis zum nächsten `make gates` unbemerkt |
| C — eigenes Feld neben `reviewIssue` | Beide Bedeutungen getrennt | Neuntes Feld; `reviewIssue` bleibt ungeprüfter Text |
| D — Planungsdateien brauchen `make gates` | Eine Prüfstelle | Gegen die Vorgabe des Operators |
| **E — `reviewIssue`, geprüft an beiden Stellen (gewählt)** | Jeder Push nach `main` über den Hook ist gedeckt; kein neuer Stempel | `make docs-check-host` prüft nun auch eine Datei unter `tools/` |
| F — wie E, aber eigenes Target als Vorbedingung in `repo.mk` | Verdrahtung in `make` sichtbar | `repo.mk` gehört zum Rahmen der Stempel (`SPEC-513` Anm. 6 Nr. 3): Alle Test-Einheiten, Integration und E2E liefen neu |

## Konsequenzen

- Positiv: Eine Ausnahme überlebt den Abschluss ihres Slice nicht.
- Negativ: Geht der Gegenstand an einen anderen Slice, ist vorher die Zeile der Ausnahme zu ändern; dieser Stand braucht
  `make gates`.
- Negativ, akzeptiert: Ob der genannte Slice die Ausnahme wirklich auflösen will, prüft kein Lauf. Das hält das Review.
  Entfernt er sie nicht, wird sein Abschluss rot.
- Negativ, akzeptiert: Ein lokaler Commit und ein Push mit `--no-verify` bleiben ungeprüft, wie bei jedem Gate.
- Folgepflicht (Annahme): Text in `SPEC-080`, `SPEC-111`, `SPEC-054` und `SPEC-513` mit Zeile in der Historie.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| `tools/repo/solid-check.sh` | Ausnahme ohne offenen Slice: Exit 2 vor den Werkzeugen | `make solid-check` |
| `tools/repo/solid-check.sh --nur-ausnahmen` | dieselbe Prüfung ohne Werkzeuge und ohne Ablauf | `make docs-check-host` |
| `tools/repo/solid-fixtures.sh` | je Ordner ein grüner Fall; rot: abgeschlossen, archiviert, fehlend, Präfix, falsche Form, offen und abgeschlossen zugleich | `make solid-fixtures` |
| `tools/repo/lokaler-stempel-probe.sh` | `make docs-check-host` prüft die Ausnahmen auch bei gültigem Stempel; ein roter Ausgang verhindert die Übernahme | `make stempel-probe` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn ein zweites Gate Ausnahmen nach `SPEC-080` zulässt (Änderung der Spezifikation) oder eine Ausnahme
trotz grüner Prüfung ihren Slice überlebt (ein Fall, festgehalten im Beobachtungs-Register unter
`BEO-ALL/befristete-ausnahme-ohne-aufloesenden-slice`).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-24 | Proposed | Vorgabe des Operators vom 2026-12-24: Ausnahmen gelten nur vorübergehend |
| 2026-12-24 | Accepted durch den Operator | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0221`.

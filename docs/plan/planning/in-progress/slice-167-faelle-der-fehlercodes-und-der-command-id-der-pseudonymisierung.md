# Slice slice-167: Fälle zu drei Fehlercodes und zur commandId an den Driving Ports der Pseudonymisierung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Scope);
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-484` · `SPEC-443` · `SPEC-348` · `SPEC-239`

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-167

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Was `slice-138` im Teil-Vermerk benennt, trägt einen Fall: `NOT_INITIALIZED`, `IDENTITY_CONTEXT_MISSING` und
`PSEUDONYMIZATION_UNAVAILABLE` (`SPEC-484` Nr. 6, kein Fall in `blf-testing`), die ungültige Form der `commandId` an
`decide` und `resume` (`SPEC-443` Nr. 1; `PSEUDO-E2E-006.11` prüft allein `request`, `resume` im Double ohne Prüfung)
und die Wiederholung einer `commandId` (`SPEC-443` Nr. 4: Berechtigung bei der Wiederholung, Ergebnis aus der
Aufzeichnung bei mehreren Principals). Alle Festlegungen stehen schon in der Spezifikation.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Signaturen und Typen, die die Spezifikation nicht festlegt (G-2 bis G-6, G-9a) — `slice-165` und `slice-166`; hier
  steht jede Festlegung schon auf `main`.
- Fälle, die den Kern brauchen (Ereignisse, Scanner, Läufe über 501 Objekte, `REKEY_VAULT`) — `slice-168`; am Port ist
  dort nichts sichtbar.
- `randomBytes` und `activeKeyId` von `PseudonymKeyProvider` — `activeKeyId` hängt an G-3 (`slice-165`); `randomBytes`
  bleibt Teil-Vermerk von `slice-138`, solange die Spezifikation keinen beobachtbaren Rand nennt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Code `NOT_INITIALIZED`, `IDENTITY_CONTEXT_MISSING` und `PSEUDONYMIZATION_UNAVAILABLE` steht ein Szenario oder
      Fall, rot gegen ein Double mit Verletzung; ist der Aufbau an keinem Port herstellbar, steht der Code mit Grund
      als Teil-Vermerk im Bericht (`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`).
- [ ] Je `request`, `decide` und `resume` steht ein Fall mit ungültiger Form der `commandId` (leer, 129 Zeichen, ein
      Zeichen außerhalb von `[A-Za-z0-9_.:-]`) und je Rand (1 und 128 Zeichen) einer ohne Abweisung; das Double von
      `resume` prüft die Form wie die anderen beiden.
- [ ] Die Wiederholung einer `commandId` hat Fälle: dieselbe Berechtigung liefert das Ergebnis der Aufzeichnung, eine
      fehlende Berechtigung wird auch bei der Wiederholung abgewiesen, und das Ergebnis aus der Aufzeichnung bei
      mehreren Principals ist je Principal getrennt.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/testing/blf-testing/src/main` | update | Szenarien der Driving Ports: drei Codes, Form der `commandId`, Wiederholung (`SPEC-443` Nr. 1 und 4) |
| `blf/testing/blf-testing/src/test` | update | `MemoryPseudonymizationRuns` prüft die Form an `resume`; Katalog `PseudonymDefect`: je Fall ein Einbau |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | nur, falls die Zeile von `make contract-test` eine neue Aussage braucht (ohne Zahl, `AGENTS.md` §4) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-138` liegt in `done/` (Doubles, Szenarien und Katalog, die dieser Slice
ändert), und kein Slice, der dieselben Dateien in `blf-testing` ändert, liegt in `in-progress/`. Eine Festlegung der
Spezifikation ist nicht nötig.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die drei Wiederholungs-Fälle verlangen einen Aufbau, der das
  Double umschreibt; sie wandern in einen eigenen Slice.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der Fehlercodes oder der Idempotenz ändert sich vor
  dem Start.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Code ist an keinem Port herstellbar (die Spezifikation verlangt einen Zustand, den kein Aufruf erreicht) —
  **Ausgang:** bei Closure.
- Der Slice wächst an der Aufwandsgrenze von drei Liefer-Punkten (`BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte`)
  — **Ausgang:** bei Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert);
`BEO-ALL/randwert-ohne-fall` (verkörpert): die Ränder der Form haben je einen Fall;
`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` (verkörpert); `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte`
(offen): drei Liefer-Punkte, gezählt in §2.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

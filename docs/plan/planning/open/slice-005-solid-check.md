# Slice slice-005: Suppression- und SOLID-Gate `make solid-check`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus
`open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD
bleiben leer.

**Welle:** welle-001-geruest-und-gates.

**Bezug:** [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung);
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md).

**Berührte Spec-Stellen:** `SPEC-077`, `SPEC-081`, `SPEC-111`, `SPEC-178`, `SPEC-179`, `SPEC-180`, `SPEC-181`.

**Verantwortlich:** —

**Autor:** Claude Code (Planner). **Datum:** 2026-11-28.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make solid-check` bricht bei Inline-Suppression und beim Überschreiten der Heuristik-Schwellen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Modul- und Importregeln — `slice-004` übernimmt sie.
- Der Nachweis `DesignReview` für neue öffentliche Ports (`SPEC-077`) — die ersten Ports bringt `welle-002-ports`.
- Der Ausnahmevertrag — `slice-004` liefert ihn; ohne ihn gibt es keine Ausnahme.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je ein Fixture mit `@Suppress("...")` in Kotlin und `@SuppressWarnings("...")` in Java lässt `make solid-check`
      fehlschlagen; das Target hängt an `GATE_CHECKS` (`SOLID-SUP-01`, `AGENTS.md` §3.2).
- [ ] Komplexität, Größe und Interface-Breite werden gegen die versionierte Konfiguration mit den Anfangswerten
      `SPEC-178` bis `SPEC-181` geprüft, je Schwelle mit rotem Fall und Bericht nach `SPEC-081`
      ([LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Linter-Konfiguration und Quelltext-Prüfung | neu | einzige Stelle für begründete Ausnahmen |
| Negativ-Fixtures | neu | je Regel ein roter Fall |
| `repo.mk`, `harness/README.md` | update | Target, `GATE_CHECKS`, Zeile in §Sensors |
| `AGENTS.md` §3.2 | update | der Satz zur Durchsetzung nennt dann das Gate |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-003` liegt in `done/`.

**Rückführungen:**

- `in-progress` → `next`: Suppression-Prüfung und Heuristiken passen nicht in einen Lauf.
- `in-progress` → `open`: Kein Werkzeug läuft netzlos mit den gewählten Sprachversionen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, rote Gegenfälle belegt, Review-Report und Closure-Notiz liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Textprüfung für Java meldet Fundstellen in Kommentaren oder generiertem Code. — **Ausgang:** bei Closure.
- Die Schwellen sind für öffentliche Ports zu eng (`SPEC-181`); jede Lockerung braucht eine ADR (`AGENTS.md` §3.6). —
  **Ausgang:** bei Closure.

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

Offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt die Default-Sub-Area `*` aus `harness/conventions.md`; eine feinere
Sub-Area ist dort nicht deklariert.

**Vorgelagert — offene Beobachtungen sichten:** ein Eintrag in `*`, `BEO-ALL/urheberregeln-oeffnen-ketten` (1×). Er
betrifft Regeln zu auslösenden Personen, nicht diesen Gegenstand.

Alle berührten Sub-Areas GF.

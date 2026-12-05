# Slice slice-219: Wiederholung einer `commandId` bei gesperrtem Mandanten, gelöschtem Objekt, Aufbewahrung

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
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-443` Nr. 4 und Nr. 7 · `SPEC-484`

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-219

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Herkunft:** `slice-167`, §3 „Benannt statt gebaut“ (G-167-6), Review- und Verifikationsbericht von `slice-167`
**Herkunft:** (F-1).

**Ziel:** Die Wiederholung einer `commandId` bei gesperrtem Mandanten (`SPEC-443` Nr. 4, erster Schritt) an
`ReidentificationPort` und `PseudonymizationRunPort`, bei einem nicht mehr vorhandenen Objekt (Nr. 4, Frage auf
Typebene) und die Aufbewahrung der Kennung am Laufport (Nr. 7) haben Fälle. Die Spezifikation entscheidet; die
Fixtures haben keinen Mandantenzustand, löschen kein Objekt, und die Fixture des Laufports hat keine Uhr.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Rand der Aufbewahrung (Gleichheit am Ablauf) — Lücke der Spezifikation, `slice-216` (`G-167-2`).
- Die Wiederholung selbst mit Berechtigung und Principal-Trennung — gebaut in `slice-167` (`PSEUDO-E2E-006.18`,
  `009.9`).
- Löschen und Mandantenzustand im Kern — `wave-004-kern`; hier die Mittel der Fixtures gegen Testdoubles.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Beide Fixtures stellen den Mandantenzustand her (gesperrt, wieder freigegeben); die Fixture des Laufports hat
      eine Uhr; die Fixture der Rückführung löscht ein Objekt.
- [ ] Fälle: Wiederholung bei gesperrtem Mandanten an beiden Ports, bei gelöschtem Objekt an `ReidentificationPort`,
      Aufbewahrung davor und lange danach am Laufport; je rot gegen ein Double mit Verletzung.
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
| `blf/testing/blf-testing/src/main` | update | `ReidentificationFixture`, `PseudonymizationRunFixture`: Mandantenzustand, Uhr, Löschen; Fälle `PSEUDO-E2E-006.20` ff. und `009.10` ff. |
| `blf/testing/blf-testing/src/test` | update | `MemoryReidentification`, `MemoryPseudonymizationRuns`: Zustand, Uhr, Löschen; Einbauten je Zusage |
| `docs/plan/planning/open/slice-168-*.md` | update (kleine Zeile) | Fixture-Pflicht um Mandantenzustand, Uhr und Löschen |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Die Mittel der Fixtures (Mandantenzustand, Uhr, Löschen) braucht der Kern in `slice-168` als Umsetzung; der Slice
nennt sie dort.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-167` liegt in `done/`, und kein Slice, der dieselben Dateien in
**Start** (`next` → `in-progress`): `blf-testing` ändert, liegt in `in-progress/` (`slice-216` und `slice-217` ändern
**Start** (`next` → `in-progress`): dieselben Fixtures: sie laufen nacheinander).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Mandantenzustand und Uhr verlangen zwei Umbauten der
  Doubles; der Slice teilt sich dann nach Fixture.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-443` Nr. 4 oder Nr. 7 ändert sich vor dem Start.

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

- Das Löschen eines Objekts ist an `ReidentificationPort` nicht herstellbar und steht als Teil-Vermerk — **Ausgang:**
  bei Closure.
- Der Kern (`slice-168`) setzt Mandantenzustand, Uhr oder Löschen nicht um und die Fälle laufen dort rot —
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

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
**Vorgelagert — offene Beobachtungen sichten:** jede Lücke trägt diesen Slice als Datei;
**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/uebergebener-befund-ohne-traeger` (verkörpert): der Befund
**Vorgelagert — offene Beobachtungen sichten:** steht hier, nicht als „Vorschlag“;
**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/pflichtfall-widerspricht-der-zusage` (offen): ein Orakel
**Vorgelagert — offene Beobachtungen sichten:** bleibt innerhalb der Festlegung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

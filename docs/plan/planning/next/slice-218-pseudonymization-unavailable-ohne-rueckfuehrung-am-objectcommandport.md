# Slice slice-218: `PSEUDONYMIZATION_UNAVAILABLE` ohne Rückführung: Fälle von `PSEUDO-E2E-011` am `ObjectCommandPort`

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
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-236` Nr. 5 · `SPEC-246` · `SPEC-242` (`PSEUDO-E2E-011`)

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-218

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Herkunft:** `slice-167`, §3 „Benannt statt gebaut“ (G-167-7), Review- und Verifikationsbericht von `slice-167`
**Herkunft:** (F-1).

**Ziel:** `PSEUDONYMIZATION_UNAVAILABLE` ohne Rückführung — kein aktiver Schlüssel, die Siegelungsgrenze, ein
bekannter Schlüssel fehlt im Bestand — steht als Fall am `ObjectCommandPort`, dem Port, an dem Formen gebildet und
gesiegelt werden. Kein Aufruf von `ReidentificationPort` oder `PseudonymizationRunPort` erreicht diesen Zustand
(`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`). Die Spezifikation entscheidet; es fehlt die Fixture, die einen Typ
mit pseudonymisiertem Attribut, Schlüsselstand und Bestand herstellt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Fälle zur Rückführung selbst (`execute` bei Ausfall) — `slice-167`.
- Die Lesart von Ausfall gegenüber dem Zustand der Freigabe — `slice-216` (`G-167-4`).
- Umsetzung der Siegelung und des Schlüsselbestands im Kern — `wave-004-kern`; hier Fälle gegen Testdoubles.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Fixture von `ObjectCommandScenarios` stellt Schlüsselstand (kein aktiver Schlüssel, Siegelungsgrenze,
      Schlüssel fehlt im Bestand) her.
- [ ] Je Ursache ein Fall zu `PSEUDO-E2E-011` mit `PSEUDONYMIZATION_UNAVAILABLE` ohne Wirkung am Objekt, rot gegen ein
      Double mit Verletzung.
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
| `blf/testing/blf-testing/src/main` | update | `ObjectCommandScenarios`: Fixture-Mittel für Schlüsselstand und Typ mit pseudonymisiertem Attribut; Fälle `PSEUDO-E2E-011` |
| `blf/testing/blf-testing/src/test` | update | `MemoryObjectCommands`: Schlüsselstand; Einbauten je Ursache |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Ist der Aufbau auch am `ObjectCommandPort` für eine der drei Ursachen nicht herstellbar, steht sie mit Grund als
Teil-Vermerk (`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-167` und `slice-170` liegen in `done/`, und kein Slice, der dieselben
**Start** (`next` → `in-progress`): Dateien in `blf-testing` ändert, liegt in `in-progress/` (`slice-180` ändert
**Start** (`next` → `in-progress`): `ObjectCommandScenarios`: beide laufen nacheinander).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fixture für den Schlüsselstand verlangt einen Umbau des
  Doubles; sie wandert in einen eigenen Slice.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-236` Nr. 5 oder `SPEC-246` ändert sich vor dem Start.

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

- Eine der drei Ursachen ist an keinem Port herstellbar — **Ausgang:** bei Closure.
- `ObjectCommandScenarios` überschreitet die Klassengrenze der SOLID-Schwellen — **Ausgang:** bei Closure.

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

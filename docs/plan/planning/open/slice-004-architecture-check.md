# Slice slice-004: Architektur-Gate `make architecture-check`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus
`open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD
bleiben leer.

**Welle:** wave-001-geruest-und-gates.

**Bezug:** [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung);
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md),
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md).

**Berührte Spec-Stellen:** `SPEC-022`, `SPEC-061`, `SPEC-075`, `SPEC-076`, `SPEC-080`, `SPEC-081`, `SPEC-082`,
`SPEC-279`.

**Verantwortlich:** Claude Code auf open-iam-w3 (Zweig `slice-004`)

**Autor:** Claude Code (Planner). **Datum:** 2026-11-28.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make architecture-check` weist eine verbotene Abhängigkeit mit Regel, Modul und Datei ab, bevor die erste
Fachklasse entsteht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Fixtures `ARCH-NEG-03`, `ARCH-NEG-04`, `ARCH-NEG-11`, `ARCH-NEG-12`, `ARCH-NEG-19` und `ARCH-NEG-20` — sie
  brauchen Port- und Typdeklarationen (bei `ARCH-NEG-20` `ProcessStepPort`), die erst `wave-002-ports` bringt.
- `ARCH-NEG-07` (Entscheidung im Connector) — es gibt noch keinen Connector; die Roadmap-Zeile von `wave-006-adapter`
  führt die Fixture.
- Die Prüfung, dass die Worker und der Abbruch ihre Arbeit allein über `BackgroundWorkPort` bzw. `ProcessStepPort`
  auslösen (`SPEC-279` Nr. 2 d)) — die Ports entstehen in `wave-002-ports`, deren Roadmap-Zeile die Prüfung führt.
- `make module-boundary-check` als Alias und der ABI-Vergleich — gehören zu den Publikations-Gates
  (`wave-008-release`).
- Suppression und Heuristiken — `slice-005` übernimmt sie.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Modulgraph und Importverbote: `ARCH-NEG-01`, `-02`, `-08`, `-09`, `-10` und `-18` lassen `make
      architecture-check` mit Exit 1 fehlschlagen; das Target hängt an `GATE_CHECKS`
      ([LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
      [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)).
- [ ] Hexagon-Regeln `HEX-01` bis `HEX-05` je Rolle und Paket (`SPEC-279`): `ARCH-NEG-14` bis `-17` sind rot; ein
      Modul ohne Rolle ist Exit 2
      ([LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)).
- [ ] Bericht als JSON und JUnit XML mit Regel-ID, Modul, Datei und verletzter Abhängigkeit; Ausnahmen nur nach
      `SPEC-080`, eine abgelaufene (`ARCH-NEG-06`) blockiert
      ([LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)).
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
| Prüfregeln im Build | neu | `SPEC-076`, `SPEC-279`; Rollen je Modul an einer Stelle |
| `.a-check.yml` und Pin des a-check-Images per Digest | neu | a-check ist Teil von `architecture-check` ([ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md), [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 5) |
| Überführung der a-check-Befunde in den Bericht | neu | `ruleId` `HEX-01` bis `HEX-06` (`SPEC-279`), JSON und JUnit XML (`SPEC-081`) |
| Testprojekte je Negativ-Fixture | neu | je Fixture genau eine verbotene Kante (`SPEC-082`) |
| `repo.mk`, `harness/README.md` | update | Target, `GATE_CHECKS`, Zeile in §Sensors |
| Abgleich der Verzeichnisse mit `build.gradle.kts` gegen `settings.gradle.kts` und die Matrizen | neu | Ein Verzeichnis außerhalb der Modulliste wird nicht gebaut, ein roter Test darin bleibt grün ([Review slice-003](../../../reviews/2026-12-01-slice-003-build-geruest.md), F-8; `SPEC-107`, `SPEC-110`) |

Ansatz: zuerst Modulgraph, dann a-check und die Bytecode-Regeln, dann Berichtsform. Eine leere Prüfmenge ist ein
Fehler, kein Grün. Vor der Einführung von a-check werden die Annahmen aus
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) (Ausgabe,
Exit-Codes, Regelnamen, Image, Netzbedarf) am gepinnten Stand geprüft; weicht er ab, greift der Re-Evaluierungs-Trigger
der ADR.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-003` liegt in `done/`.

**Rückführungen:**

- `in-progress` → `next`: Modulgraph und Hexagon-Regeln passen nicht in einen Lauf.
- `in-progress` → `open`: Eine Regel aus `SPEC-279` ist so nicht maschinell prüfbar; dann ist
  [ADR-0001](../../adr/0001-hexagonale-kotlin-module.md) zu prüfen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, jedes genannte Fixture nachweislich aus dem richtigen Grund rot, Review-Report und Closure-Notiz
liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Auf leeren Modulen läuft die Importprüfung ins Leere und meldet Grün. — **Ausgang:** bei Closure.
- a-check trägt am gepinnten Stand eine angenommene Eigenschaft nicht. — **Ausgang:** bei Closure.
- Die zweite Rolle je Paket (`SPEC-279` Nr. 2) lässt sich mit dem gewählten Werkzeug nicht prüfen. — **Ausgang:** bei
  Closure.
- Die Rollentabelle im Prüfaufbau und in der Spezifikation laufen auseinander. — **Ausgang:** bei Closure.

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

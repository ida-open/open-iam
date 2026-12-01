# Slice slice-046: Stempel für `architecture-check` und je Fixture von `architecture-fixtures`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-001-geruest-und-gates.

**Bezug:**
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung);
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md).

**Berührte Spec-Stellen:** `specification.md §7` (der Eintrag zu den Stempeln aus `slice-045`) · `SPEC-022` ·
`SPEC-082`.

**Verantwortlich:** —

**Autor:** Claude Code (Planner). **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make gates` übernimmt `architecture-check` als Ganzes und jedes Fixture von `architecture-fixtures` einzeln
aus seinem Stempel, solange dessen Eingänge unverändert sind, und `make gates-full` prüft beide Arten nach.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Regeln, Fixtures und Bericht von `architecture-check` — sie gehören `slice-004` und bleiben, wie sie sind; dieser
  Slice ändert allein, ob eine Prüfung läuft oder übernommen wird.
- Hash-Funktion, Stempelformat, die Targets `stempel-check`, `stempel-fixtures` und `gates-full` und die Hard Rule —
  `slice-045` liefert sie; dieser Slice erweitert nur Einheitsarten und Eingangsmengen.
- `make solid-check` (`slice-005`) als Einheit — es steht nicht in der Positivliste von
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2; eine weitere Art wäre eine eigene Änderung
  der Spezifikation, ein anderer Vorgang.
- Ein schnellerer Volllauf der Fixtures (mehr Parallelität, gemeinsame Kopie) — ein anderer Vorgang: Er ändert die
  Laufzeit von `make gates-full`, nicht, was übernommen wird.
- Stempel für `make contract-test` und spätere Prüfungen von Ports und Adaptern — es gibt sie noch nicht
  (`wave-002-ports`); ein Contract-Test eines Release wird nach
  [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ohnehin nie
  übernommen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Der Eintrag zu den Stempeln in §7 der Spezifikation nennt `architecture-check` und jedes Fixture als
      Einheitsart, mit Kennung und Eingangsmenge nach ADR Nr. 4 (`a-check.mk`, `.a-check.yml`, Quellen und
      Build-Dateien aller Projekte, beim Fixture sein Verzeichnis); die Zeile von `SPEC-022` nennt die Übernahme, und
      zu `SPEC-082` ist festgelegt, dass ein übernommenes Fixture als `PASS` mit Herkunft zählt.
- [ ] `make architecture-check` und `make architecture-fixtures` übernehmen bei passendem Hash und schreiben ihre
      Stempel nach beobachtetem `PASS` — beim Fixture: erwarteter Exit-Code und erwartete Ergebniszeilen
      ([LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
      [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung):
      die eingeführte verbotene Abhängigkeit bleibt rot belegt). Belege: Ein Commit allein unter `docs/` übernimmt
      beide Arten; eine Änderung im Verzeichnis eines Fixtures fährt allein dieses Fixture.
- [ ] `make stempel-fixtures` deckt die neuen Eingangsklassen: Je eine Mutation in `a-check.mk`, `.a-check.yml`, den
      Daten der Prüfung unter `tools/repo/architecture/` und dem Verzeichnis eines Fixtures ändert den Hash jeder
      betroffenen Einheit; Gegenprobe: Eine Änderung in Fixture A ändert nicht den Hash von Fixture B.
      `make stempel-check` ist rot beim Stempel eines entfernten Fixtures und bei einem Stempel für eine Einheit, die
      die Spezifikation nicht nennt.
- [ ] `make gates` grün; `make gates-full` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update: `harness/sensors/architecture-check.md` und die Zeilen von `architecture-check` und
      `architecture-fixtures` in `harness/README.md` §Sensors nennen die Übernahme und binden an
      [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).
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
| `spec/specification.md` §7 | update | Einheitsarten b) und c) im Eintrag, Zeile von `SPEC-022`, Bezug zu `SPEC-082` |
| `tools/repo/architecture-check.sh` | update | Übernahme und Schreiben für die Einheit `architecture-check` |
| `tools/repo/architecture-fixtures.sh` | update | Übernahme und Schreiben je Fixture; die übrigen laufen wie bisher in eigener Kopie |
| Hash-Funktion aus `slice-045` | update | Eingangsmengen der Architektur-Einheiten |
| Stempel-Prüfung und Eingangs-Fixtures aus `slice-045` | update | neue Einheitsarten, rote Fälle und Gegenprobe |
| `stempel/` | update | ein Stempel für `architecture-check`, einer je Fixture |
| `harness/sensors/architecture-check.md`, `harness/README.md` | update | Übernahme benannt, Bindung an die ADR |

Ansatz:

- Kennungen, Vorschlag: `architecture-check` und `architecture-fixture-<verzeichnis>`; jedes Verzeichnis unter
  `tools/repo/architecture/fixtures/` ist eine Einheit, Gegenproben eingeschlossen.
- Die Eingangsmenge nach ADR Nr. 4 nennt die Daten der Prüfung unter `tools/repo/architecture/` (etwa `technik.txt`)
  nicht ausdrücklich; die Prüfung liest sie. Der Eintrag der Spezifikation nimmt sie auf, ohne die anderen Fixtures —
  das präzisiert die ADR („jeder Eingang erfasst“) und erweitert sie nicht.
- Ein Fixture läuft in einer Kopie des ganzen Arbeitsbaums; seine Eingangsmenge ist trotzdem die aus ADR Nr. 4, nicht
  der ganze Baum. Was die Kopie darüber hinaus trägt (Dokumente, Pläne, Stempel), liest die Prüfung nicht; prüft das
  ein Fixture der Eingänge nicht, steht es in §6.
- `make architecture-fixtures` bekommt die Liste der Fixtures ohne passenden Stempel als Argument; das Skript nimmt
  heute schon Fixture-Kennungen an.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-045` und `slice-004` liegen in `done/`.

`slice-045` bringt Hash-Funktion, Format und Prüfungen und setzt die Annahme von
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) schon voraus. `slice-004` ändert Skripte, Regeln und
Fixture-Satz von `architecture-check` noch; zwei Läufe in denselben Skripten stören einander, und jeder seiner Commits
machte jeden Stempel ungültig.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): `architecture-check` und die Fixtures passen nicht in eine
  Review-Sitzung — der Schnitt dann: `architecture-check` zuerst, die Fixtures danach.
- `in-progress` → `open` (blockiert): Ein Fixture hängt an Zustand außerhalb seiner Eingänge (ein Image ohne Digest,
  Netz); ADR Nr. 3 verbietet dafür einen Stempel, bis das Fixture netzlos und gepinnt läuft — die Frage geht an den
  Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig; auf dem Closure-Stand übernimmt `make gates` nach einem Commit allein unter `docs/`
`architecture-check` und jedes Fixture (Zahl im Bericht), und `make gates-full` ist grün; die roten Fälle sind belegt;
Review-Report und Closure-Notiz mit Lerneintrag liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Quellen aller Projekte sind Eingang jeder Architektur-Einheit; jede Änderung an Code fährt `architecture-check` und
  alle Fixtures. Die Ersparnis bleibt auf Änderungen außerhalb der Projekte beschränkt (Trigger der ADR: weniger als
  ein Viertel übernommen). — **Ausgang:** bei Closure, mit der Zahl aus dem Bericht.
- Ein Fixture oder die Prüfung liest eine Datei, die die Eingangsmenge nicht nennt, aus der Kopie des Arbeitsbaums; ein
  übernommenes `PASS` hält dann bis zum nächsten Volllauf. — **Ausgang:** bei Closure.
- Mit je einem Stempel je Fixture (heute 30) wächst die Zahl der Stempeldateien und damit die Gelegenheit zu
  Merge-Konflikten (Trigger der ADR: mehr als fünf in einer Welle). — **Ausgang:** bei Closure, mit der Zahl.
- `make stempel-check` erkennt ein Fixture an seinem Verzeichnis; ein Fixture anderer Ablage passiert am Rand
  ungeprüft (`BEO-ALL/waechter-zusage-gilt-am-rand-nicht`). — **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** Register in `*` durchgegangen, ein Treffer:
`BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (2×), als Risiko in §6. Liefert schon `slice-045` den dritten Beleg, ist
der Eintrag bei Start dieses Slice eine Lücke mit eigenem Slice, und dieser Slice nennt ihn. Die übrigen Einträge
betreffen Spec-Review, Regeln, Ports und Messaufbau, nicht diesen Gegenstand.

Alle berührten Sub-Areas GF.

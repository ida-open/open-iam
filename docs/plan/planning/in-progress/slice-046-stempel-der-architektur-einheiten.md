# Slice slice-046: Stempel der Fixture-Sätze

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
[ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md).

**Berührte Spec-Stellen:** `specification.md §7` (der Eintrag zu den Stempeln aus `slice-045`) · `SPEC-082`.

**Verantwortlich:** open-iam-w1 (Agent), Zweig `slice-046`

**Autor:** Claude Code (Planner). **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Fixture-Satz, den es beim Start gibt — die Beispiele von `architecture-check` nach
[ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 4 und, liegt `slice-005` in `done/`, die
Fixtures von `make solid-check` —, ist eine Einheit mit Stempel allein über seinen Prüfer
([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 b) und c), Nr. 4 b)): Er läuft, wenn sich der
Prüfer ändert oder die Stichprobe ihn trifft, nie wegen einer Code-Änderung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `architecture-check` selbst als Einheit — die ADR schließt ihn aus (Nr. 3); er läuft in jedem `make gates`.
- Hash-Funktion, Stempelformat, Stichprobe, `make stempel-check` und die Hard Rule — `slice-045` liefert sie; dieser
  Slice fügt nur Einheiten und ihre Eingänge hinzu.
- Regeln, Beispiele und Bericht von `architecture-check` — `slice-047`; dieser Slice ändert an den Beispielen allein,
  dass jedes die Dateien mitbringt, auf die es zeigt (ADR Nr. 4 b)).
- Ein Fixture-Satz, der erst nach dem Start entsteht — der Slice seines Gates bindet ihn über den Eintrag der
  Spezifikation (ADR Nr. 2 c)); `slice-005` sagt das schon für `solid-check`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Der Eintrag zu den Stempeln in §7 der Spezifikation nennt jeden Fixture-Satz als Einheit, mit Kennung und
      geschlossener Eingangsliste nach ADR Nr. 4 b) (bei den Beispielen `.a-check.yml`, Sollform-Datei, aufgelöster
      `A_CHECK_REF`, Aufruf- und Laufskript, Beispieldateien mit erwarteter Menge); zu `SPEC-082` ist festgelegt, dass
      ein übernommener Satz als `PASS` mit Herkunft zählt.
- [ ] Jedes Beispiel bringt die Dateien mit, auf die es zeigt; der Satz übernimmt bei passendem Hash und schreibt
      seinen Stempel nach beobachtetem `PASS` (Befundmenge gleich der erwarteten,
      [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
      [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)).
      Belege: Eine Änderung an Projektquellen übernimmt den Satz; eine Änderung an `.a-check.yml` fährt ihn.
- [ ] `make stempel-check` kennt die neuen Einheiten: rot beim Stempel eines entfernten Satzes und bei einem Stempel für
      `architecture-check`.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update: `harness/sensors/architecture-check.md` und die Zeile von `architecture-fixtures` in
      `harness/README.md` §Sensors nennen die Übernahme und binden an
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
| `spec/specification.md` §7 | update | Fixture-Sätze im Eintrag, Bezug zu `SPEC-082` |
| Skript der Beispiele unter `tools/repo/` | update | Übernahme und Schreiben; Beispiele mit ihren Zielen |
| Skript der Fixtures von `solid-check`, falls vorhanden | update | Übernahme und Schreiben |
| Hash-Funktion und Stempel-Prüfung aus `slice-045` | update | Eingangslisten der Sätze, neue Kennungen |
| `stempel/` | update | ein Stempel je Satz |
| `harness/sensors/architecture-check.md`, `harness/README.md` | update | Übernahme benannt, Bindung an die ADR |

Ansatz:

- Kennungen, Vorschlag: `fixtures-<gate>`, etwa `fixtures-architecture-check`.
- Die Eingangsliste steht geschlossen im Eintrag der Spezifikation; die Hash-Funktion liest sie von dort nicht, sondern
  aus ihrer eigenen Eingangsliste, die damit selbst Eingang ist (ADR Nr. 4 c)).

**Plan des Implementer-Laufs** (Stand nach Rebase auf `slice-044`; Tests binden an DoD 1 bis 3 und
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) §Fitness Function):

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/stempel.sh` | update | Verzeichnis der Fixture-Sätze (Kennung, Skript des Laufs, Eingänge, Werte); Werte als Eintrag der Art `w` im Hash; `plan` bezieht die Sätze in Übernahme und Stichprobe ein; neuer Aufruf `satz <Kennung>` entscheidet, fährt, stempelt; `abschluss` führt die Sätze in der Einheitenliste; Rest-Befunde N-1/V-2, V-1, F-4 |
| `tools/repo/gradle.sh` | update | legt vor Gradle die Werte der Sätze (`stempel.sh werte`) im Laufverzeichnis ab; Gradle läuft mit fester Umgebung ohne sie |
| `repo.mk` | update | `architecture-fixtures` ruft `stempel.sh satz fixtures-architecture-check` und läuft nach `test`, dessen Plan es liest |
| `tools/repo/architecture-fixtures.sh` | unverändert | Skript des Laufs; die Beispiele bringen ihre Ziele schon mit (`B06Ziel.kt` usw., geprüft) |
| `spec/specification.md` §7 Anm. 6, Historie | update | `SPEC-513` Nr. 1 bis 4, 6 bis 9: Satz als Einheit, Eingänge, Wert im Hash, Ablauf, `SPEC-082`; V-6 |
| `stempel/` | update | alle Test-Einheiten neu (stempel.sh ist Rahmen), dazu `stempel/fixtures-architecture-check`; eigener Commit |
| `harness/sensors/architecture-check.md`, `harness/README.md` | update | Übernahme benannt, Bindung an die ADR |

Out-of-Scope bleibt §1; `solid-check` (`slice-005`, in `open/`) bekommt nichts außer der allgemeinen Form: ein Eintrag
im Verzeichnis der Sätze und ein Target, das `stempel.sh satz` ruft. Ablauf in `make gates`: `make test` plant alle
Einheiten samt Sätzen und wählt die Stichprobe über alle; der Plan der Sätze liegt unter `build/stempel/saetze`;
`make architecture-fixtures` rechnet den Hash selbst, übernimmt bei passendem Stempel, fährt sonst oder als Stichprobe,
schreibt den Stempel nach `PASS` und löscht ihn sonst. Gegenproben: Eingang geändert → fährt; Projektquelle geändert →
übernommen; falscher Stempel → `stempel-check` rot; `STICHPROBE=fixtures-architecture-check` bei roten Beispielen →
Stempel gelöscht, Exit ≠ 0.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-045` und `slice-047` liegen in `done/`.

`slice-045` bringt Hash-Funktion, Format, Stichprobe und Prüfung; `slice-047` bringt die Beispiele in einem Lauf. Ohne
beide gibt es nichts zu stempeln.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `open` (blockiert): Die Befundmenge eines Satzes hängt an Projektquellen, auch wenn jedes Beispiel
  seine Ziele mitbringt — die Frage geht an den Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig; auf dem Closure-Stand übernimmt `make gates` nach einer Änderung allein an Projektquellen jeden
Fixture-Satz (Bericht); Review-Report und Closure-Notiz mit Lerneintrag liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Beispiel liest doch eine Projektquelle; sein übernommenes `PASS` hält dann, bis sich der Prüfer ändert oder die
  Stichprobe trifft. — **Ausgang:** bei Closure.
- `make stempel-check` erkennt einen Fixture-Satz an seiner Kennung; ein Satz anderer Form passiert am Rand ungeprüft
  (`BEO-ALL/waechter-zusage-gilt-am-rand-nicht`). — **Ausgang:** bei Closure.
- Übernommen aus `slice-045` §7, zu erledigen mit dem Eingriff in `tools/repo/stempel.sh`, weil jede Änderung dort
  alle Einheiten neu fahren lässt: Endet ein Test-Task bei Gradle rot, ohne dass sein Bericht einen Fehler trägt,
  nennt der Bericht die Einheit `gelaufen PASS` bzw. `stichprobe PASS` und schweigt über ihren gelöschten Stempel;
  bei der Stichprobe fehlt die Zeile mit Einheit und Stempel nach ADR Nr. 8 (N-1, V-2). `plan` übernimmt einen
  Stempel mit unbekanntem Feld, den `check` abweist (V-1). Eine mit `STICHPROBE` festgelegte Auswahl steht im Bericht
  wie eine rotierte (F-4). Dazu im Eintrag der Spezifikation `SPEC-513` Nr. 1: Die Kennung nennt `<artifactId>`,
  gebaut ist der Gradle-Projektname, heute gleich (V-6). — **Ausgang:** bei Closure.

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

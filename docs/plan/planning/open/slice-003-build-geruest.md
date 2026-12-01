# Slice slice-003: Build-Gerüst der Module und `make test`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus
`open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD
bleiben leer.

**Welle:** wave-001-geruest-und-gates.

**Bezug:** [LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[LH-RB-01](../../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle);
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md),
[ADR-0008](../../adr/0008-generischer-framework-kern.md),
[ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md),
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md),
[ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md),
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md).

**Berührte Spec-Stellen:** `SPEC-024`, `SPEC-061`, `SPEC-107`, `SPEC-110`, `SPEC-199`, `SPEC-279`.

**Verantwortlich:** Claude Code (Zweig `main`)

**Autor:** Claude Code (Planner). **Datum:** 2026-11-28.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein frischer Klon übersetzt und testet die Module beider Matrizen mit den gepinnten Werkzeugen und `make`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Prüfung verbotener Abhängigkeiten — `slice-004` übernimmt sie.
- Suppression- und SOLID-Prüfung — `slice-005` übernimmt sie.
- Ports, Typen und Fachlogik; die Module bleiben bis auf den Nachweis des Test-Laufs leer — ohne die Port-Welle
  entstünden in jeder Session eigene Entwürfe.
- Publikationsmetadaten, BOM-Inhalt, Signatur und SBOM — es gibt noch keinen Release-Kandidaten (`wave-008-release`).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Jedes Artefakt aus `SPEC-107` und `SPEC-110` hat im Gradle-Build seinen Ort mit nur erlaubten Projektkanten,
      übersetzt mit den gepinnten JDKs für die Ziel-JDK nach `SPEC-199`
      ([LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
      [LH-RB-01](../../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle)).
- [ ] `make test` übersetzt alle Module und fährt die Tests ohne Netz, hängt an `GATE_CHECKS`, und ein absichtlich
      roter Test lässt `make gates` fehlschlagen (`SPEC-024`).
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
| Gradle-Dateien im Wurzelverzeichnis und je Modul | neu | Modulzuschnitt nach `SPEC-107`, `SPEC-110`; Pakete unter dem Basispaket (`SPEC-201`) |
| Gradle-Wrapper mit Prüfsumme und Zuordnung beider JDKs | neu | Gepinnte Werkzeuge (`AGENTS.md` §3.1) |
| `tools/repo/tool-pins.txt` | update | Pins, die der Build zusätzlich braucht |
| `repo.mk` | update | `make test` und seine Zeile in `GATE_CHECKS` |
| `harness/README.md` | update | Zeile je neuem Target; Absatz „Nicht behauptet“ nachziehen |
| Entwicklerdokumentation (`harness/conventions.md`, MR-002) | neu | Wie gebaut und getestet wird |
| Beispieltest und roter Gegenfall | neu | Nachweis, dass das Gate fehlschlagen kann |

Ansatz:

- Vor dem ersten Diff ist geklärt, ob das Werkzeug `ai-harness-init` für Kotlin ein eigenes Code-Gate-Fragment liefert
  und ob es genutzt wird.
- Welches Gradle-Projekt welches Artefakt trägt, steht hier, bevor Dateien entstehen (`SPEC-107`: Artefakte sind nicht
  zwingend 1:1 Projekte).
- Die Dateien, die jede spätere Session ändert (Modulliste, Versionskatalog, `repo.mk`), sind so geschnitten, dass ein
  neues Modul möglichst eine Zeile ist.
- Container-, Netz- und Volume-Namen sind je Klon eindeutig (Closure-Kriterium der Welle).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Trigger der Welle `wave-001-geruest-und-gates` ist eingetreten, und
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md),
[ADR-0008](../../adr/0008-generischer-framework-kern.md),
[ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md),
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md),
[ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) und
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) stehen auf `Accepted`: Sie tragen Zuschnitt,
Gates, Laufzeitversionen und Werkzeuge des Gerüsts.

**Rückführungen:**

- `in-progress` → `next`: Gerüst und Test-Gate passen nicht in einen Lauf.
- `in-progress` → `open`: Die Abhängigkeiten lassen sich nicht netzlos bereitstellen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist auf einem frischen Klon grün, und die Closure-Notiz nennt
den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Gates laufen ohne Netz (`harness/README.md`, Safety and scope boundaries); der Weg, Abhängigkeiten gepinnt
  bereitzustellen, ist offen. — **Ausgang:** bei Closure.
- Verschiedene Ziel-JDKs (`SPEC-199`) verlangen mehr als eine Toolchain im Image. — **Ausgang:** bei Closure.
- Laufende Spec-Änderungen an der Modulmatrix verschieben den Zuschnitt. — **Ausgang:** bei Closure.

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

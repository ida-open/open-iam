# Slice slice-001: Prototyp zur Leistung von Autorisierung und Audit-Kette

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus
`open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD
bleiben leer.

**Welle:** wave-001-geruest-und-gates.

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
[LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance),
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung);
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md).

**Berührte Spec-Stellen:** `SPEC-123`, `SPEC-188`, `SPEC-189`, `SPEC-190`, `SPEC-203`, `SPEC-284`, `SPEC-285`,
`SPEC-386`, `SPEC-399`, `SPEC-400`, `SPEC-404`.

**Verantwortlich:** Claude Code (Zweig `main`)

**Autor:** Claude Code. **Datum:** 2026-11-27.

---

## 1. Ziel und Abgrenzung

**Ziel:** Vor dem Bau ist gemessen, ob zwei Worker die Neuberechnung bei aktiver Audit-Kette ausreichend beschleunigen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Latenzen im Lastprofil und der Messbestand mit 1 Million Objekten — `slice-036` (Schnitt vom 2026-12-01).
- Produktiver Code von Kern oder Modulen — der Prototyp wird verworfen.
- Änderungen an Lastenheft oder Spezifikation — sie sind eigene, reviewte Änderungen.
- Optimierung über das hinaus, was die Antwort „trägt oder trägt nicht“ braucht — gehört zur Umsetzung.
- Das Release-Gate `make performance-test` — es misst gegen die Referenzanwendung (`SPEC-203`), die es noch nicht gibt
  (`wave-008-release`).
- Die weitere Komposition mit Broker und Workflow-Engine sowie Provisionierungsdauer, Wiederherstellung und
  Quellenlauf (`SPEC-203` Nr. 3 bis Nr. 6) — gefragt sind die Anteile, die die Form von Ports und Audit-Kette
  bestimmen; der Bericht nennt die Restunsicherheit.

## 2. Definition of Done

- [x] Serieller Anteil und Skalierung: 10.000 Neuberechnungsaufträge mit aktiver Audit-Kette, ein und zwei Worker, je
      fünf Läufe, Median; ausgewiesen sind Commit-Latenz, Wartezeit am Kettenkopf, serielle Append-Zeit, ihr Anteil
      und die Quote gegen `SCALING_MIN_SPEEDUP`
      ([LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung); Kette nach
      `SPEC-123`).
- [x] Ein Bericht nennt je Zusage, ob sie hält; für jede, die nicht hält, Alternative und Preis.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Wegwerf-Prototypen mit Protokollen unter `docs/plan/adr/belege/0023/` | neu | Messgegenstand ohne Driving Ports und ohne Target; Ausführung mit Docker Compose |
| Messbericht unter `docs/plan/planning/` | neu | Beleg zu [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) |

Ansatz:

- Umgebung nach `PERF_TEST_ENVIRONMENT` (`SPEC-188`) mit den dort genannten Zuteilungen, auf dem Entwicklungsrechner.
- Skalierung mit einem und zwei Worker-Replikaten (`SPEC-203` Nr. 2); jede Rückschreibung hängt ein Ereignis an die
  Kette des Mandanten an.
- Driving Ports, ein Target, der Messbestand über die Ports und die Latenzmessung gehören zu `slice-036`.

Stufen (Festlegung der ausführenden Session, 2026-11-30):

1. **Risikotest, Budget 60 Agentenminuten:** allein SQL gegen die Testdatenbank, ohne Driving Ports: eine Transaktion
   aus Objektänderung, Rechtezähler, Audit-Kette und Outbox; gemessen sind Commit-Latenz, Wartezeit am Kettenkopf,
   Append-Rate und die Beschleunigung mit zwei Schreibern bei angenommener Rechenzeit je Auftrag. Das Ergebnis ist
   vorläufig und erfüllt keinen Punkt der DoD. Skripte und Protokoll liegen als Beleg unter
   `docs/plan/adr/belege/0023/`, nicht in einem eigenen Verzeichnis; ein Target gibt es dafür nicht.
2. **Kleiner Prototyp in Kotlin, Budget 120 Agentenminuten** (Entscheidung des Nutzers, 2026-12-01): die Schritte
   eines Neuberechnungsauftrags (Übernahme, Auswertung, Zurückschreiben mit Prüfung auf eigene Vorteile, Abschluss)
   gegen die Testdatenbank, kleiner Bestand; gemessen sind die Zeit außerhalb und innerhalb der schreibenden
   Transaktion und die Skalierung mit 10.000 Aufträgen. Er ersetzt weder Ports noch Policy-Modell des Frameworks; der
   Bericht nennt, was nachgebildet ist und was nicht.

## 4. Trigger

**Start** (`next` → `in-progress`): Auf `main` trägt [`spec/lastenheft.md`](../../../../spec/lastenheft.md) mindestens
die Version 0.75.0, mit Spezifikation, Sicht,
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) und
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) dieses Stands; die ADRs dürfen `Proposed` sein. Der
Prototyp wartet nicht auf `slice-003`.

**Rückführungen:**

- `in-progress` → `next`: Latenzen und Skalierung lassen sich nicht in einem Lauf messen; dann wird die Skalierung ein
  eigener Slice derselben Welle.
- `in-progress` → `open`: Die Messumgebung steht nicht zur Verfügung.

## 5. Closure-Trigger

Alle Messungen liegen mit Protokoll vor, der Bericht ist reviewt, jede nicht haltende Zusage ist an Architect und
Auftraggeber übergeben, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Die Serialisierung je Mandant begrenzt den Durchsatz der Mutationen unter den Zielwert. — **Ausgang:** eingetreten:
  slice-036 misst die Latenzen; die Skalierung ist bei rechterelevanten Werten verfehlt (Messbericht).
- Der serielle Anteil am Kettenkopf ist für die Quote zu groß. — **Ausgang:** entfallen: Die Schranke ist
  `min(2, 1 / f)`, nicht die Amdahl-Rechnung; in der Hauptreihe bindet die Kette nicht.
- Große Änderungen werden häufig an der Aufwandsgrenze abgewiesen. — **Ausgang:** eingetreten: slice-036 (dorthin
  übergeben, nicht gemessen).
- Das Laden des Bestands dauert so lange, dass der Lauf nicht wiederholbar ist. — **Ausgang:** eingetreten:
  slice-036 (dorthin übergeben, nicht gemessen).
- Der Prototyp misst etwas anderes als die spätere Umsetzung. — **Ausgang:** weiter offen: →
  `BEO-ALL/messaufbau-legt-offene-entscheidung-fest`.

## 7. Closure-Notiz

- **Was hat funktioniert:** Billiger Risikotest zuerst, dann kleiner Prototyp; jede Stufe reviewt.
- **Was ging anders als geplant:** Der Slice wurde geschnitten (Latenzen nach slice-036). Die ausführende Session
  wartete rund neun Stunden auf Entscheidungen, deren Empfehlung vorlag. Zwei Zwischenmeldungen waren zu weit
  gefasst und wurden zurückgenommen.
- **Ergebnis, dem Nutzer am 2026-12-01 vorgelegt:** `docs/plan/adr/belege/0023/messbericht-slice-001.md`:
  Skalierungsquote bei rechterelevanten Werten verfehlt, bei nicht rechterelevanten nicht entschieden; die Messung
  ist in der Spezifikation unterbestimmt.
- **Reviews:** `docs/reviews/2026-11-30-slice-001-stufe-1.md`, `docs/reviews/2026-12-01-slice-001-stufe-2.md`,
  `docs/reviews/2026-12-01-slice-001-nachschau.md`. Ein eigener Verifikationslauf fand nicht statt.
- **Steering-Loop-Eintrag:** Benannte Spec-Lücke: Die Skalierungsmessung legt Arbeit je Auftrag, Rechterelevanz,
  Fäden je Replikat und Zahl der Mandanten nicht fest.
- **Beobachtungs-Register (`../observations/`):** neu `BEO-ALL/messaufbau-legt-offene-entscheidung-fest`.
- **Folge-Slices:** slice-036.
- **Risiken aus §6:** siehe §6.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt die Default-Sub-Area `*` aus `harness/conventions.md`; eine feinere
Sub-Area ist dort nicht deklariert.

**Vorgelagert — offene Beobachtungen sichten:** ein Eintrag in `*`, `BEO-ALL/urheberregeln-oeffnen-ketten` (1×). Er
berührt die Prüfung auf eigene Vorteile, die der Prototyp nachbildet; Risiko in §6.

Alle berührten Sub-Areas GF.

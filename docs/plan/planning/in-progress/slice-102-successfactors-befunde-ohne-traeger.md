# Slice slice-102: Befunde der SuccessFactors-Spezifikation ohne Träger

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle),
[LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel),
[ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md).

**Berührte Spec-Stellen:** `SPEC-505` Nr. 2, 5 bis 8 · `SPEC-506` Nr. 2 bis 5, 8, 9 · `SPEC-507` Nr. 2, 4 bis 7 ·
`SPEC-508` · `SPEC-225` Nr. 8 · `SPEC-356` Nr. 3 g) · `SPEC-358` Nr. 1 · `SPEC-359` Nr. 1, 5 b), 7 a), 8 · `SPEC-363`
Nr. 4 · `SPEC-231` · `SPEC-450` Nr. 2 · `SPEC-137` Nr. 11 (nur gelesen) · Rückverfolgung (die Zeilen der drei
Anforderungen) · Bedrohungsregister (`THR-061`, `SEC-84`, `SEC-85`) · Vertragsfall `SRC-CT-04` ·
`docs/plan/adr/belege/0066/`

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-102`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Befunde des Reviews von `slice-037`, die dieser dem Slice überließ, „der den Adapter baut“, und die
Befunde der Nachschau von `slice-103` zu denselben Stellen haben je einen Ausgang vor dem Bau; die zwei Zahlen von
`SPEC-505` stehen im Einklang mit ihrem Beleg, und der Beleg ist neu erzeugbar.

**Liefer-Punkte (drei):**

1. Die Befunde V-2, V-5 und V-6 der Verifikation von `slice-037` (M2 bis M7, L1, L2, L4 bis L6, N4): Fassungen und
   Fälle in `SPEC-505` bis `SPEC-508`, `SPEC-225`, `SPEC-356`, `SPEC-363`, die zwei Zahlen und der Beleg.
2. Austritts- und Eintrittsdatum, Tag des Laufs und feste Eigenschaften (B-1, B-2, B-5, B-7 der Nachschau): `runDate`
   an Quelle und Connector, `endDate` als letzter Tag, Fehlerkennung der festen Eigenschaften, Eintritt vom
   vorrangigen Verhältnis (`SF-E2E-018`, `-019`).
3. Ausnahme für `defect` und ihre Folgen (B-3, B-4, B-6, B-13): Reichweite, Ränder, Fälle (`SF-E2E-011`, `-015`,
   `-019`).

Die Funde des Reviews und der Verifikation von `slice-102` arbeiten in diese drei Punkte ein.

Befunde: Verifikation `slice-037` V-2, V-5, V-6; Nachschau `docs/reviews/2026-12-03-slice-103-nachschau.md`, Teil B,
von w1 diesem Slice zugeteilt. B-13 ist Lesehilfe (§6). Ausgang je Befund: Nachtrag in der Closure-Notiz von
`wave-010-durchstich`.

Die Rückführung „zu groß“ (§4) ist nicht gezogen: Alle drei Punkte ändern Text derselben Spezifikationsabschnitte
(`SPEC-505` bis `SPEC-508`) und sind in einem Lauf zu prüfen; eine Teilung nach Spec-Abschnitt träfe jeden Abschnitt
zweimal.


**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Annahme von [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) und die Entscheidung über die
  Abschwächungen von [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p)
  (V-3) — Architect und Operator.
- Der Bau des Adapters — `wave-006-adapter`; hier allein die Spezifikation, die er liest.
- Die Nachschau der Korrektur zu N1 bis N3 — `slice-103`.

## 2. Definition of Done

- [ ] Punkt 1: M2 bis M7, L1, L2, L4 bis L6 und N4 des Reviews von `slice-037` (im Archiv von `wave-010-durchstich`)
      haben je Befund einen Ausgang (Fassung in der Spezifikation, Slice, oder entfallen mit Grund); `customPageSize`
      und die Grenze von 300 000 Sätzen stehen im Einklang mit dem abgelegten Auszug, oder der Wert nennt seinen
      anderen Grund; der Beleg zu `belege/0066` nennt die Grenze seiner Neuerzeugung oder ist mit Erzeugungsweg
      abgelegt.
- [ ] Punkt 2: B-1, B-2, B-5 und B-7 haben ihre Fassung und ihren Fall (`endDate` als letzter Tag, `runDate` an Quelle
      und Connector, feste Eigenschaften fail-closed, Eintritt vom vorrangigen Verhältnis).
- [ ] Punkt 3: B-3, B-4, B-6 und B-13 haben ihre Fassung und ihren Fall (Ausnahme für `defect` nach dem Wortlaut des
      Lastenhefts, Ränder, kein Lesen bei `DISABLED`).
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

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-505`, `SPEC-507`, `SPEC-508`, `SPEC-225`, `SPEC-356`, `SPEC-363`) | update | Punkte 1 und 2 |
| `docs/plan/adr/belege/0066/README.md` | update | Punkt 3: Grenze der Neuerzeugung; Zahlen nach dem Auszug |
| `docs/user/ziele-und-quellen.md` | update | Zeile des Ziels in zwei Tabellen, leeres Attribut, `VERIFIED` bei Sperre (Punkt 1: L1, N4) |
| `docs/plan/adr/0066-sap-successfactors-quelle-und-ziel.md` | update | Nachzug der Bezeichnung der Prüffälle (`Proposed`) |
| `docs/plan/planning/in-progress/roadmap.md` | update | Träger der Befunde, die die Spezifikation nicht schließt |
| `spec/specification.md` (`SPEC-358`, `SPEC-359`, `SPEC-506`, `SPEC-508`) | update | Punkte 4 bis 6: Tag des Laufs, `defect`, Eintritt |
| `docs/user/betrieb-rechte-im-ziel.md`, `docs/user/ziele-und-quellen.md` | update | Rechte an festen Eigenschaften, `endDate` als letzter Tag |

## 4. Trigger

**Start** (`next` → `in-progress`): kein Hindernis; vor dem Start von `wave-006-adapter`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Zahl der Befunde in Punkt 1 trägt mehr als einen Lauf — Teilung nach
  Spec-Abschnitt.
- `in-progress` → `open` (blockiert): Ein Befund hängt an der Annahme von
  [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md).

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

**Ausgang je Befund** (Prüfung von `slice-037`, M-Nummern nach dem Review, V-Nummern nach der Verifikation):

- **M2** (auch eigene Objekte): Fassung in `SPEC-507` Nr. 2; das Lesen ohne Seitenfolge schließt
  [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) aus (Out-of-Scope);
  Pflichtfall `SF-E2E-009`. Keine Änderung des Lastenhefts.
- **M3** (leeres Attribut) und **M7** (Sperre, `VERIFIED` ohne Lesen): Fassung in `SPEC-507` Nr. 5 und `SPEC-225` Nr. 8;
  Pflichtfall `SF-E2E-011`. Hängt an der Entscheidung über die Abschwächung von
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) (V-3): Fällt sie anders aus, ist die Fassung
  zu ändern. Akzeptiert: Das Audit unterscheidet `VERIFIED` ohne Lesen nicht von dem nach Lesen; Grund: Sperre und
  Austritt bewirken in diesem Ziel nichts, die Anwenderdoku sagt es.
- **M4** (Kreislaufsperre): Fassung in `SPEC-356` Nr. 3 g); Pflichtfall `SF-E2E-012`.
- **M5** (Pflichtinhalt von
  [LH-QA-41](../../../../spec/lastenheft.md#lh-qa-41--reproduzierbare-sap-successfactors-integrations-e2e)) und **M6**
  (kritische Festlegungen ohne Fall): `SF-E2E-016` und `SF-E2E-017`; `PROV-E2E-006`, `-007`, `-009` stehen für das Ziel
  ausdrücklich als `notApplicable`.
- **L1**: Zeile in `SPEC-363` Nr. 4 und in zwei Tabellen der Anwenderdoku. **N4**: Folge der Unterpunkte, Prüfung des
  Benutzerstatus bei den Prüfungen vor dem Schreiben, Doku-Zeile.
- **L2** (`Schärft:` der ADR): Träger `slice-120` (`open/`), dort das zweite Kästchen der DoD.
- **L4** (`seqNumber`): Fassung in `SPEC-505` Nr. 6, Pflichtfall `SF-E2E-003`. **L5** (`upsert` zu fehlender Person) und
  der Beleg zu S. 624 und S. 651: weiter offen, Träger Roadmap-Zeile `wave-006-adapter` (`slice-037` V-5, L4, L5),
  Trigger: der Slice von `open-iam-source-successfactors` geht nach `in-progress/`. Grund: Der Wortlaut der Seiten liegt
  nicht im Repo; ohne ihn bliebe jede Aussage dazu eine Behauptung. Die Spezifikation stützt sich auf keine der beiden.
- **L6** (Nebenwirkungen eines `upsert`): `SPEC-505` Nr. 8 führt es als nicht dokumentierte Annahme; Träger der Prüfung
  ist der Trigger „Test-Mandant“ von [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md).
- **V-5** (Beleg neu erzeugbar): Der Beleg nennt die Grenze (`belege/0066/README.md`); die Ablage der Textfassung samt
  Konverter trägt dieselbe Roadmap-Zeile. Nicht bitgleich erzeugbar bleibt er bis dahin; akzeptiert, weil der Konverter
  nicht festgehalten ist und eine neue Ablage das Handbuch brauchte.
- **V-6** (zwei Zahlen): `SPEC-505` Nr. 5 und 7 stimmen mit dem Auszug überein (keine eigene Seitengröße bei der Quelle,
  höchstens 999 beim Connector; 300 000 als benannte Schutzschwelle).
- **Nicht Gegenstand, nicht entschieden:** M1 (Voraussetzung Employee Central) und M8 (Rückführungs-Trigger,
  Abschwächung von [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p)) liegen bei V-3. M9 (inaktive Benutzer) ist im
  Text behoben (`SPEC-507` Nr. 4 und Nr. 7 a)).

Weiter offen, Lastenheft-Bedarf: keiner aus den Befunden M2 bis V-6 oben; die drei Fragen unten (O-1 bis O-3, Träger
   `slice-131`) stammen aus der Nachschau und dem Review.

**Nachschau `slice-103`, Teil B** (Ausgang je Befund):

- **B-1** (`endDate` als letzter Tag): Fassung. `EmpEmployment.endDate` gilt als letzter Tag, wie
  [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c) „beendet“ zusagt;
  `SPEC-505` Nr. 8 führt es als angenommen, nicht belegt (Prüfung am Test-Mandanten: Trigger von
  [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md)); die Anleitung nennt die Folge eines ersten Tags
  danach (ein Tag zu langes „laufend“). Fall `SF-E2E-018`.
- **B-2** (Uhr und Zone): Fassung. `SourceRequest` trägt `runDate`, den Tag in `LIFECYCLE_TIME_ZONE` aus dem Port
  `Clock`; der Adapter liest keine eigene Uhr. Fall `SF-E2E-018` (00:30 Ortszeit, UTC noch der Vortag).
- **B-7** (feste Felder ohne Recht und Fehler): Fassung. Fehlt `isECRecord`, `assignmentClass` oder `endDate` in den
  Metadaten oder einer Antwort, scheitert der Lauf; das Ansichtsrecht darauf gehört zur Pflichtkonfiguration und zur
  Anleitung. Akzeptiert: Ein verborgener Wert, der leer erscheint, lässt einen Austritt ausbleiben, und der Lauf erkennt
  es nicht; Grund: Die Schnittstelle zeigt nicht, ob sie ein verborgenes Feld leer oder gar nicht liefert
  (`SPEC-505` Nr. 8), und die Schutzschwellen zählen keine ausbleibenden Austritte; die Grenze steht in `SPEC-506`
  Nr. 9 und in der Anleitung.
- **B-3** (Zusagen ohne Fall): Fälle `SF-E2E-018` (`endDate` gleich Tag des Laufs, mehrere nicht beendete
  Verhältnisse, Wiedereinstellung mit geplantem Austritt), `SF-E2E-019` (`defect` mit Datum, Ränder der Auswahl:
  `User.isPrimaryAssignment`, gleiches spätestes `endDate`), `SF-E2E-011` und `SF-E2E-015` (kein Lesen bei `DISABLED`,
  auch am Mandanten ohne `EmpEmployment`).
- **B-4** (zwei Lesarten bei mehreren Werten): Fassung nach
  [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b): mehrere verschiedene
  Werte eines Verhältnisses sind in jedem Fall `defect`, das Datum bleibt das späteste. Fall `SF-E2E-019`.
- **B-6** (Reichweite der Ausnahme): Das Lastenheft trägt die Ausnahme vom Abweisen für Datensätze nach b) allein beim
  Adapter von SAP SuccessFactors; `SPEC-358` Nr. 1 und `SPEC-359` Nr. 7 a) sagen es jetzt so. Bei jedem anderen Adapter
  und bei nicht eindeutigem Korrelationsmerkmal wird kein Austritt angewandt; die nicht eindeutige Spalte bleibt in
  `fields` leer. Fall `SF-E2E-019`.
- **B-5** (Eintritt): Das Lastenheft regelt in c) nur den Austritt. Es gilt b): Eintritt vom vorrangigen Verhältnis,
  sonst `defect`; die Regel „früheste der laufenden“ entfällt, Fall `SF-E2E-019`.
- **B-13** (Lesehilfe): kein Träger; bei der nächsten Änderung von `SPEC-453` Nr. 2 mitzulesen. Grund: Die Strenge geht
  in die sichere Richtung, die Voraussetzung steht richtig im Lastenheft.

**Operator-Fragen (Lastenheft-Bedarf, nicht entschieden).** Träger:
   [`slice-131`](../open/slice-131-lastenheft-aenderungen-zu-den-quelleneigenschaften-von-successfactors.md) (Muster
   `slice-129`); Trigger: die Freigabe des Operators je Punkt; getragen in der Roadmap-Zeile `wave-006-adapter`. Bis zur
   Antwort gilt `SPEC-506` Nr. 5 wie geschrieben.

O-1. [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b) verweist für das
   Eintrittsdatum auf c), das nichts dazu sagt. Entweder streicht das Lastenheft den Verweis (die Spezifikation gilt
   dann wie jetzt) oder es sagt die Regel „früheste der laufenden“ zu (dann ist `SPEC-506` Nr. 5 zu ändern).
O-2. [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) e) nennt als
   Voraussetzung allein „jedes abgebildete Feld“; die festen Eigenschaften der Auswahl (`endDate`, `isECRecord`,
   `assignmentClass`, `User.isPrimaryAssignment`) stehen nur in der Spezifikation. Ob das Lastenheft sie nennt, und ob
   ausbleibende Austritte eine Schutzschwelle bekommen sollen, entscheidet der Mensch.

- Die Korrektur erzeugt eine neue Lücke (`BEO-ALL/korrektur-erzeugt-neue-luecke`, bei `slice-037` schon zweimal) —
  **Ausgang:** bei Closure; `slice-103` liest die Schlussfassung der Welle der SuccessFactors-Kennungen mit.

**Funde des Reviews (`docs/reviews/2026-12-03-slice-102.md`), Ausgang je Fund:**

- **F-1** (Connector ohne `runDate`): Fassung. Der Tag des Versuchs kommt dem Connector im `TargetRef` (`runDate`) zu;
   das Framework bildet ihn je Aufruf aus `Clock` in der Zeitzone des Mandanten (Verifikation V-1: Die Zone war dem
   Connector nicht zugänglich); Fall `SF-E2E-018` (7).
- **F-2** (Name des Adapters): Vorbehalt des `adapterType` wie beim `targetType`; die Ausnahme für `defect` gilt allein
  für den ausgelieferten Adapter.
- **F-3** (Rest B-7): Das Register nennt ihn als nicht verhindert, mit Re-Evaluierung. **Stufe und Weg** nach
  [LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates): Stufe hoch, weil die
  Gegenmaßnahmen den Rest nicht decken und das inhärente Risiko hoch ist; Weg: Der Security Owner entscheidet
  `residualRisk` oder eine befristete Risikoakzeptanz vor dem Release-Gate (Träger: `wave-008-release`). Trigger der
  Re-Evaluierung: Ein Betreiber meldet einen ausgebliebenen Austritt bei verborgenem `endDate`, oder die Schnittstelle
  liefert verborgene Felder als Fehler.
- **F-4**: Die zwei Fragen tragen die Kennungen O-1 und O-2 mit Träger und Trigger (oben); der Widerspruch ist
   aufgelöst.
- **F-5** (Sammelzeilen, B-11): Ziffern ordnen Orakel den Abläufen zu, für `SF-E2E-002`, `-003`, `-004`, `-011`,
  `-012` und `-016` bis `-019`.
- **F-6**: Lastenheft-Stelle zur Zone: [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
  „einer Zeitzone der Installation“, eine Änderung „gilt für noch nicht wirksame Daten“. Die Zone je Mandant ist damit
  der Zwischenstand bis zur Anpassung, kein zweiter Wert; `SPEC-231` sagt es. Lesart-Frage an den Operator (O-3, Träger
  `slice-131`, Trigger: die Antwort des Operators): Der Tag des Laufs folgt der Zone des Mandanten (engere Lesart); wer
  die Zone der Installation will, ändert `SPEC-358` Nr. 1 und `SPEC-507` Nr. 4. `runDate` gilt in der Zeitzone des
  Mandanten und wird beim Planen im `SourceRun` festgehalten. **F-7**: Fehlerkennung `SOURCE_UNAVAILABLE`. **F-8**: die
  vier Ränder der Ausnahme für `defect` sind festgelegt, ein Fall mehr. **F-9**, **F-10**, **F-14**: Spezifikation und
  Anwenderdoku nachgezogen. **F-11**: Seitenverweis im Beleg-README. **F-12**: Zuordnung in der Rückverfolgung.
  **F-13**: `SRC-CT-04` prüft, dass der Adapter keine eigene Uhr liest.
- **F-15**: Der Kopf nennt die Rückverfolgung, das Register und den Vertragsfall.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zusage-ohne-prueffall` und
`BEO-ALL/korrektur-erzeugt-neue-luecke` — beide treffen den Gegenstand; Zähler bleiben, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

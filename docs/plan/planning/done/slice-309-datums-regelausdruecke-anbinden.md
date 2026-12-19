# Slice slice-309: Datums- und Zeitoperationen der Regelsprache anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) ·
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md).

**Berührte Spec-Stellen:** SPEC-043 · SPEC-186 · SPEC-460.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Typgeprüfte Datums- und Zeitliterale, Vergleiche und Datumsoperationen werden in der produktiven
Regel- und Policy-Auswertung in UTC nach SPEC-460 Nr. 9 ausgewertet.

**Abgrenzung**

- Übernommen aus [slice-364](../done/slice-364-ausdruecke-und-werte-des-modells-angleichen.md) §1: In der
  Bedingung eines Berechtigungsmodells nimmt die Typprüfung von `ModelPackageReader` `dateAdd`, `dateDiff` und das
  Literal `DATE` an, und `ExpressionValues` wertet sie aus. Attribute vom Typ `DATE` und ihr Vergleich liefert
  slice-364.
- Die Auswertung verarbeitet die übergebenen Werte. Die Betriebsuhr bleibt im Auswertungskontext und
  erzeugt keine neue Ausdrucksfunktion.
- Die Ergebnisdarstellung folgt der vorhandenen kanonischen Datums- und Zeitform.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `DATE` und `DATETIME` sind typgeprüfte Literale und Operanden. `dateAdd` und `dateDiff` prüfen
      literal angegebene Einheiten je Typ. Eine ungültige Form oder Einheit liefert den verorteten Paketfehler.
- [ ] Die Auswertung belegt Datums- und Zeitvergleiche, Monats- und Jahresende, negative Abstände,
      volle Einheiten und den Bereich 0001 bis 9999. Ein produktiver Berechnungsfall schreibt den
      typkorrekten Wert zurück, ein Policy-Fall belegt dieselbe Semantik an einer Zeitbedingung.
- [ ] Ein Ergebnis außerhalb des Bereichs liefert `EVALUATION_ERROR`. Ein fehlender Operand bleibt gemäß
      SPEC-460 Nr. 10 fehlend und die Fälle unterscheiden ihn vom Fehler.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Paketmodell, `RuleChecker`, `Evaluator` und Policy-Auswertung | Update | Typ und Semantik der Ausdrucksfamilie. |
| PostgreSQL-Durchstich | Update | Signiertes Paket und produktive Auswertung mit Gegenfällen. |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die gebundene Typregistratur liefert Datum und Zeitpunkt in den
portablen Ausdrücken und der Berechnungspfad kann die Ergebniswerte schreiben.

**Rückführungen**

- `in-progress` → `next`: Die gemeinsame Typ- oder Wertrepräsentation braucht einen eigenen Lieferwert.
- `in-progress` → `open`: Das benötigte Eingabe- oder Ergebnisformat ist im Produktaufbau nicht bindbar.

## 5. Closure-Trigger

Der produktive Pfad und sein PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Länge eines Monats oder eine Zeitumstellung könnte die Anzahl voller Einheiten verändern.
  — **Ausgang:** entfallen: dieser Slice liefert nichts; das Risiko steht in §6 von
  [slice-308](../open/slice-308-sammlungs-regelausdruecke-anbinden.md).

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

- **Gegenstand:** übernommen von
  [slice-308](../open/slice-308-sammlungs-regelausdruecke-anbinden.md)
  — Zusammenlegung vom 2026-12-19 bei der Einsortierung nach
  [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md): beide erweitern dieselbe
  Ausdrucksfamilie in Paketmodell, `RuleChecker`, `Evaluator` und Policy-Auswertung und denselben
  PostgreSQL-Durchstich, zusammen 16 Dateien im Bestand. Gegenstand, §3 und DoD stehen dort; dieser Slice hat nichts
  geliefert, die Liefer-Punkte der DoD bleiben leer.
- **Was ging anders als geplant:** Der Start-Trigger dieses Slice nannte keinen beobachtbaren Zustand; slice-308 startet
  nach slice-528.
- **Steering-Loop-Eintrag:** Ein Schnitt ohne eigene Zusage und mit kleinem Diff geht in einen verwandten Slice
  derselben Welle — gezählt, nicht verkörpert; die Regel steht schon in `.claude/agents/planner.md` · seit slice-326.
- **Beobachtungs-Register (`../observations/`):** keine Beobachtung angefallen; die Zusammenlegung folgt dem
  freigegebenen Einordnungsbericht, kein Befund.
- **Folge-Slices:** keine.
- **Risiken aus §6:** jedes mit Ausgang *entfallen* in §6.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

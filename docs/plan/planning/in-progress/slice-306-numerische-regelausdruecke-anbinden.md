# Slice slice-306: Numerische Regelausdrücke an Paket und Laufzeit anbinden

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

**Berührte Spec-Stellen:** SPEC-043 · SPEC-186 · SPEC-384 · SPEC-460 · SPEC-461.

**Verantwortlich:** Codex (Zweig `slice-306`).

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Typkorrekte numerische Operatoren und Funktionen aus einem signierten Paket werden
in produktiven Ausdrücken mit den spezifizierten Typen und Werten ausgewertet.

**Abgrenzung**

- Dieser Slice trägt Zahlen, ihre Vergleiche und `toNumber`. Text-, Sammlungs- und Datumsoperationen
  haben eigene Auswertungsfälle. Zeitgrenze und Auswertungsbudget gehören zu
  [Slice 290](../open/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md).
- `toText` verwendet dieselbe kanonische Wertform in seiner Ausdrucksfamilie. Die Speicherung und
  Rückschreibung behalten die bestehenden Typregeln der registrierten Attribute.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Paketannahme und Typprüfung erlauben `add`, `sub`, `mul`, `div`, `abs`, `min`, `max`, `round`,
      `floor`, `ceil`, numerische Vergleiche und `toNumber` mit der Signatur aus SPEC-460 Nr. 6.
      Unzulässige Argumenttypen, Rundungsstellen und Literalformen liefern den verorteten Paketfehler.
- [ ] Die produktive Auswertung belegt gemischte Ganzzahl-/Dezimalwerte, numerische Gleichheit unabhängig
      von der Dezimalskala, ganzzahlige und dezimale Ergebnisformen, leere numerische Sammlungen und
      Rundung an beiden Vorzeichengrenzen. Eine Policy-Bedingung und ein Berechnungspaket verwenden dieselbe
      numerische Semantik. Der gespeicherte Wert hält `precision` und `scale` des Attributs.
- [ ] Fehlerfälle für 64-Bit-Überlauf, die Dezimalstellenobergrenze, Division durch null, ungültige Zahlkonvertierung
      und eine unmögliche Attributrepräsentation bleiben `EVALUATION_ERROR` ohne partielle Fachänderung.
      Ein Fehler im nicht gewählten Ausdruckszweig bleibt nach SPEC-460 Nr. 10 b) sichtbar.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Paketmodell, Regel- und Policy-Prüfung | Update | Gemeinsame numerische Signaturen und gültige Literalformen. |
| Regel- und Policy-Auswertung | Update | Gemeinsame exakte Rechenoperationen und Zahlenvergleiche. |
| PostgreSQL-Durchstich | Update | Signiertes Paket, Rückschreibung, produktive Policy und unveränderter Zustand bei Fehlern. |

Ganzzahlen und Dezimalwerte liegen in der Typregistratur und im Objektpfad bereits typisiert vor. Der Rechner und
das Berechtigungsmodell binden dieselbe numerische Signatur und Auswertung. Der Katalog weist unzulässige Formen
und Typen am Ausdruckspfad ab. Der Worker prüft die Repräsentation am Zielattribut und schreibt die Wirkung erst
nach erfolgreicher Auswertung fest. Eine leere numerische Sammlung aus einem registrierten Attribut ist ein Wert,
deren Minimum und Maximum fehlen. Typisierte Listenliterale bleiben bei der eigenen Ausdrucksfamilie.

Prüfplan für [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
und [LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler):

- Paketannahme und Policy-Prüfung belegen korrekte Signaturen, verortete Typ- und Formfehler und numerische
  Gleichheit bei zwei zulässigen Dezimalskalen. Falsche Literalform scheitert vor dem Vergleich. Signierte
  Policy-Prüffälle belegen die Grenzen des Snapshots für Dezimalwerte und Dezimallisten.
- Rückschreibung belegt gemischte Typen, leere Sammlung und Vorzeichenrundung. Fehlerfall-Tabellen prüfen
  Überlauf, Division durch null, ungültige Konvertierung, Zielgenauigkeit und den ungewählten Zweig.
  Der Worker wiederholt einen fehlgeschlagenen Auftrag ohne Fachschreiben. Der reguläre Schritt-Evaluator
  meldet den numerischen Fehler an seinem gebundenen Stand als `EVALUATION_ERROR`.
- Bestehende Gates prüfen wiederholte Zustellungen, Zyklen und allgemeine Auswertungsgrenzen. Die
  Zeitgrenze und das Auswertungsbudget am Laufzeiteinstieg verbleiben bei
  [Slice 290](../open/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Typregistratur und Paketkatalog kennen Ganzzahl und Dezimalwert.
Der produktive Berechnungspfad bindet das Regelpaket und die portablen numerischen Eingaben.

**Rückführungen**

- `in-progress` → `next`: Die Auswertung braucht einen eigenständigen Lieferwert zur gemeinsamen Typrepräsentation.
- `in-progress` → `open`: Eine spezifizierte Eingabe- oder Ergebnisform fehlt in den angebundenen Typen.

## 5. Closure-Trigger

Der produktive Pfad und sein PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Unterschiedliche numerische Typen oder Dezimalskalen könnten in zwei Laufzeiteinstiegen verschieden
  verglichen werden. **Ausgang:** bei Closure.
- Ein arithmetischer Fehler könnte im Ergebnis nur als fehlender Wert ankommen. **Ausgang:** bei Closure.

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
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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

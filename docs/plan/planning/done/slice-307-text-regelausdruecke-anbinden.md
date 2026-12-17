# Slice slice-307: Textoperationen der Regelsprache anbinden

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

**Berührte Spec-Stellen:** SPEC-043 · SPEC-186 · SPEC-443 · SPEC-460 · SPEC-461.

**Verantwortlich:** Codex · Zweig `slice-307`

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Runtime wertet Zeichenfolgen aus signierten Regeln mit den definierten Unicode- und
Kanonisierungsregeln aus.

**Abgrenzung**

- Die Operationen arbeiten mit Unicode-Codepunkten auf dem gegebenen Wert. Bei `toText` dient
  die kanonische Wertform des jeweiligen Typs nach SPEC-460 Nr. 4 und SPEC-443 Nr. 3.
- Zahlkonvertierung trägt [Slice 306](../done/slice-306-numerische-regelausdruecke-anbinden.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Paketannahme erlaubt die Textsignaturen aus SPEC-460 Nr. 6 und `toText` für skalare Typen.
      Falsche Argumente und Sammlungen bei `toText` führen zum verorteten Paketfehler.
- [x] Regel- und Policy-Auswertung belegen Unicode-Codepunkte bei Vergleich, Länge und `substring`,
      gebietsschemafreie Groß- und Kleinschreibung, Unicode-Leerraum und literalen Ersatz.
      `toText` übernimmt die kanonische Textform der bereits gebundenen Werttypen.
- [x] Negativer Beginn, Ende vor dem Beginn und leerer Suchtext liefern `EVALUATION_ERROR`.
      Die Durchstichfälle beobachten außerdem das abschließende Zeichenintervall, Begrenzung am Textende
      und die gemeinsame Behandlung eines fehlenden Werts.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Paketmodell, `RuleChecker`, `Evaluator` und Policy-Auswertung | Update | Typ und Semantik der Ausdrucksfamilie. |
| Unit-Tests in `blf-rules`, `blf-engine` und `blf-policy` | neu / update | Textsignaturen und Auswertung. |
| Durchstich der Regelauswertung in `referenzanwendung/` | update | Produktive Auswertung und Gegenfälle. |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

Die Zeichenindizes, Suche und Ordnung liegen in `blf-model` (`TextExpressions.kt`).
`RulePackage.kt` liest die Aufrufe; `RuleChecker.kt` und `ModelPackageReader.kt` prüfen ihre Typen.
`Evaluator.kt` und `ExpressionValues.kt` verwenden dieselbe Textsemantik. `MutationCondition.kt`
übernimmt die Semantik fehlender Argumente beim Vergleich. Die Unit-Fälle liegen in
`RuleCheckerTest.kt`, `EvaluatorTest.kt` und `ModelConditionMatrixTest.kt`.
Der Leser-Fall in `RulePackageReaderTest.kt` prüft die Ablehnung einer weiterhin ungebundenen Funktion.
Der produktive Textfall liegt in `NeuberechnungTest.kt`.

Die Literalersetzung zählt die UTF-8-Bytes des Ergebnisses vor der Expansion. Die Auswerter verwenden
ihre bestehenden Wertgrenzen. Die Umwandlung in Text hält die kanonische Dezimal- und Zeitform.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Paketprüfung und produktive Auswertung führen `TEXT` bereits.
Die kanonische Textform der eingebundenen skalaren Typen ist aufrufbar.

Auf `ad940fdd4` führen `RuleChecker` und `Evaluator` den Typ `TEXT`.
Die laufenden Slices 341, 348 und 450 schreiben diese Komponenten nicht.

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

- Unicode-Zeichen außerhalb der BMP könnten beim Ausschneiden oder Vergleichen als zwei Einheiten zählen.
  **Ausgang:** entfallen. Der PostgreSQL-Durchstich belegt die Zeichenintervalle mit ergänzendem
  Unicode-Zeichen, und der Unit-Gegenfall unterscheidet Codepunkte von UTF-16-Codeeinheiten.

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

- **Was hat funktioniert:** Die gemeinsame Auswertung in Regel und Policy verwendet Codepunkte für Textordnung
  und Intervalle. Der PostgreSQL-Durchstich prüft die beiden Intervallgrenzen und den fehlenden Wert einschließlich
  Objektversion. Die Matrix aus `make spec-abdeckung` meldet auf dem letzten Merge-Stand null Formbefunde.
- **Was ging anders als geplant:** Die Änderungen aus Welle 11 und die Textfälle berühren die Vertragszelle von
  `make test`. Der Sensorindex fasst sie zusammen. Das Sensorblatt hält die jeweiligen Aussagen. Die Integration
  von Archiv und Persistenz erzeugte neue Stempel, weil der kombinierte Stand ihre Eingänge änderte.
- **Review:** [Code-Prüfung](../../../reviews/2026-12-15-slice-307-review.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-15-slice-307-verifikation.md).
- **Prüfbelege:** `make gates` bestand auf dem Implementer-Stand `31dac13bc`. Auf dem zusammengeführten Stand
  `7d7a83edf` halten die erneuerte Matrix und der Hash-Abgleich alle fünf Integrations- und Generatorstempel.
  Die Veröffentlichung setzt einen neuen Exit 0 von `make gates` auf dem finalen Liefercommit voraus.
- **E2E:** `make e2e-embedded` meldete 172 bestandene Fälle und Exit 0 auf `7d7a83edf`.
  `make keycloak-e2e-embedded` meldete 12 Provisionierungsfälle, einen bestandenen Fall zum ganzen Weg und Exit 0
  auf demselben sauberen Commit. Die drei JUnit-Laufbelege nennen `7d7a83edf` als geprüften Stand. Nach diesen Läufen
  fallen die Änderungen in die Dokumentationsausnahme nach `SPEC-542` Anm. 10 Nr. 6 b).
- **Steering-Loop-Eintrag:** Beim Zusammenführen zweier Änderungen an einem Sensor dessen Vertragszelle zusammen
  mit der Beschreibung prüfen. Die Zelle gibt den Überblick. Das Sensorblatt hält die einzelnen Zusagen.
- **Beobachtungs-Register:**
  [Beleg zur Vertragszelle](../observations/BEO-ALL/sensorzelle-nach-merge-zu-lang/evidence/slice-307.md).
- **Folge-Slices:** Die kanonische Zahlenform gehört zu Slice 306. Die Textsemantik aus `SPEC-460` ist in 307 belegt.
- **Risiken aus §6:** Entfallen. Der produktive Fall schneidet ein Zeichen außerhalb der BMP zusammen mit dem
  Folgezeichen aus und prüft das Kürzen am kürzeren Eingang. Die Unit-Gegenprobe unterscheidet Codepunkt- und
  UTF-16-Codeeinheitsindizes.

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

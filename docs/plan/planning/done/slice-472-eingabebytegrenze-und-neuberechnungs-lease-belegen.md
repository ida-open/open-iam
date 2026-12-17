# Slice slice-472: Eingabebytegrenze und Neuberechnungs-Lease belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
(Neuberechnung), [LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler)
(Eingabebytegrenze), [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** `SPEC-174` (Eingabebytes) und `SPEC-213` (Neuberechnungs-Lease, Backoff und CAS),
`SPEC-043` a) und b) (Messgegenstand), `SPEC-164` und `SPEC-166` (eingebundene Defaults),
`SPEC-542` Anm. 10 Nr. 6 und 7 (Pflichtläufe) sowie `SPEC-545` Anm. 12 (Fall und Matrix).

**Verantwortlich:** Codex (Zweig `slice-472`).

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die regulären Engine-Tests belegen die standardmäßige Eingabebytegrenze am vorbereiteten Pfadbild
und die Default-Lease samt Wiederholung und Lease-CAS bei Neuberechnungsaufträgen. Der Slice verankert die
beiden bestandenen Unit-Nachweise in der Matrix.

Der Quelltextdiff besteht aus regulären Testorakeln und ihrer Fixture. Für die Byteprobe zählt das vorbereitete
Pfadbild. Weitere Eingabefelder und die vorgelagerte Byteermittlung haben ihre eigenen Träger. Die Lease-Fälle
verwenden den echten Runner mit kontrollierter Uhr und einem transaktionsbewussten Speichertestträger.
Physische PostgreSQL-Gleichzeitigkeit und Zielantworten mit `Retry-After` gehören zu ihren nativen Pfaden.
Der Quarantänegrund nach `SPEC-007`, Decision Trace und fachlicher Transaktionsausgang nach `SPEC-047`,
monotone Auswertungsfrist nach `SPEC-173` und Prozessschritt-Vorgaben nach `SPEC-214` brauchen eigene Belege.

## 2. Definition of Done

- [x] Die Auswertung nutzt das Standardbudget. Das vorbereitete Pfadbild liefert bei 4 und bei exakt 1.048.576
      Eingabebytes denselben Fachwert. 1.048.577 ergibt `EVALUATION_BUDGET_EXCEEDED` mit `maxInputBytes`.
      Der Quellprobe liegen keine zusätzlichen Wertbytes zugrunde.
- [x] Der reguläre `RecalculationRunner` wird ohne Lease- und Versuchsparameter gebunden. Er hält die erste
      Lease genau 300 Sekunden. Die zweite Übernahme wartet unmittelbar vor dem Ablauf und gelingt am Termin.
      Sie erhöht die Lease-Version. Verliert der erste Worker die Lease, verwirft er seinen Ausgang.
      Bei fortgesetzt zählendem Problem hält der Runner Versuche 1–7 mit `PENDING` und Backoff fest.
      Der achte Versuch endet in `QUARANTINED`, und ein weiterer fälliger Aufruf verarbeitet den Job nicht.
- [x] Das Orakel bindet `nextRunAt`, Wartezeit und die nächste reguläre Ausführung. Es prüft die Anfangswartezeit von
      2 Sekunden, Verdopplung, das Jitter-Band und den Deckel von 300 Sekunden am dafür vorgesehenen Orakel.
      Abgewiesene Lease-CAS-Aufrufe beim Übernehmen, Abschließen und im Fehlerpfad tragen die erwartete
      Lease-Version. Sie erzeugen keinen angenommenen Claim und kein übernommenes Ergebnis. Der verlorene
      Abschluss-CAS hinterlässt im Speichertestträger weder fachlichen Teil-Commit noch zusätzliche Outbox-Zeile.
- [x] `make test` belegt die vorgesehenen Fälle auf JDK 21 und 25. `make spec-abdeckung` erzeugt beide
      Unit-Zuordnungen mit `PASS` und ohne Formbefund. Der Abgleich verankert die tatsächlichen zwei Abgänge
      aus *Ohne Nachweis*. `make coverage-check` belegt den laufenden Modulzustand.
- [x] `make gates` und der Stempelabgleich sind auf dem Prüfstand belegt. Bei fehlenden oder ungültigen
      Integrations- oder Generatorstempeln fährt `make integration-test` nach bestehender Bindung. §7 belegt
      den Diffabgleich zum E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7.
- [x] Reviewer und Verifier prüfen in getrennten Kontexten. §7 enthält ihre Berichte in `docs/reviews/`,
      den Steering-Loop-Lerneintrag, die Registersichtung und je Risiko einen belegten Ausgang.
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Die Kotlin-Pfade sind relativ zu `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `RelationEvaluationBudgetTest.kt` | update | Bestehende Methode „das vorbereitete Pfadbild trägt Ergebnis und Eingabebytes“ um Erfolg auf der Standardgrenze ergänzen. Tag `SPEC-174`. |
| `RecalculationFixture.kt` | update | Regulären Runner mit vorhandenen Ports, kontrollierter Uhr und ausgelassenen Produktionsparametern binden. |
| `RecalculationTest.kt` | update | Default-Lease, echte Acht-Versuche-Folge, Backoff und verworfene Lease-Ergebnisse beobachten. Tag `SPEC-213` an den tragenden Fällen. |
| `harness/README.md` §Sensors und `harness/sensors/test.md` | update | Die Bindung von `make test` nennt die Eingabegrenze und den beobachteten Neuberechnungsablauf dort, wo die Testausführung geändert wird. |
| `docs/developer/spec-abdeckung.md`, `stempel/` | erzeugt | Aus gültigen Läufen erzeugte Fall- und Stempelbelege am abgeglichenen Stand. |
| Wellenplan, Roadmap, `docs/reviews/` und Beobachtungs-Register | ergänzen | Folge, Messstand, getrennte Berichte und fällige Evidence verankern. |

### Bestandsabgleich vor der Zuordnung

Der veröffentlichte Ausgang `ce5990cc9` führt nach Slice 471 500 Positionen im Block *Ohne Nachweis*.
Beide Schlüssel sind darin offen. Der Anspruch prüft Fall- und Tagzahlen am Veröffentlichungsstand
und erfasst die betroffenen Schreibpfade.

| Datei | Fallannotationen | Kennungs-Tags | Erwartete zusätzliche Fallzuordnung |
|---|---:|---:|---|
| `RelationEvaluationBudgetTest.kt` | 5 | 0 | `SPEC-174` am Fall zum vorbereiteten Pfadbild. |
| `RecalculationTest.kt` | 28 | 1 | `SPEC-213` an den Fällen zu Default-Lease, Backoff, Versuchsende und Lease-CAS. |
| `RecalculationFixture.kt` | 0 | 0 | Testfixture, keine neue Fallzuordnung. |

```bash
basis=blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine
for datei in RelationEvaluationBudgetTest.kt RecalculationTest.kt RecalculationFixture.kt; do
    git ls-files -- "$basis/$datei"
    { rg '^\s*@(Test|TestFactory|ParameterizedTest)(\b|\()' "$basis/$datei" || true; } | wc -l
    { rg '@spec\s+(SPEC|LH)-' "$basis/$datei" || true; } | wc -l
done
```

### Satz- und Zustandsmatrix

| Festlegung / Satz | Orakel | Tragender Pfad oder Grenze |
|---|---|---|
| `SPEC-174` · Standardgröße der Eingabe | Ein vorbereitetes Pfadbild enthält 4, 1.048.576 oder 1.048.577 Eingabebytes. Das Quellobjekt liefert keine Attributbytes. Die ersten beiden Fälle liefern `Ende`, die Überschreitung `EVALUATION_BUDGET_EXCEEDED` und `maxInputBytes`. Der Sollwert ist unabhängig von der Produktkonstante. | `Evaluator.evaluate` mit Defaultbudget. Ermittlung der Bytezahl vor dem vorbereiteten Pfadbild liegt am bestehenden Eingabepfad. |
| `SPEC-213` · Default-Lease und übernommener Stand | Auslassung des Lease-Parameters, `leaseUntil` exakt Übernahmezeit plus 300 s. Ein zweiter Runner prüft unmittelbar davor und am Termin. Sein Claim erhöht `leaseVersion`, der alte Runner verwirft sein Ergebnis. | Echter `RecalculationRunner`, kontrollierte Uhr und Speichertestträger. Physisches Claim-Verhalten trägt der bestehende PostgreSQL-Test. |
| `SPEC-213` · Backoff und Höchstversuche | Auslassung des Versuchsparameters. Zustände `PENDING` für 1–7 und `QUARANTINED` für 8. `nextRunAt` im unabhängigen Wartebereich je Versuch, kein Claim vorher, Claim am Termin. Vorhandenes Backoff-Orakel prüft Jitter und Deckel. | Fehler im erlaubten regulären Ladepfad mit gezähltem Versuch. Der eigene Quarantänecode nach `SPEC-007` bleibt ein separater Nachweis. |
| `SPEC-213` · Zustandswechsel und Ergebnis nur bei gültigem CAS | Testport protokolliert die erwartete `leaseVersion` und meldet jeweils das abgewiesene Schreiben. Claim, Abschluss und Fehler werden getrennt beobachtet. Ein verlorener Abschluss liefert den verworfenen Ausgang und hält Job, Objekt, Historie und Outbox im Transaktionsmodell konsistent. | Bestehender transaktionsbewusster Speichertestträger. Native Gleichzeitigkeit hat ihre eigenen Belege. |

### Vorabmessung und Verifikation

Die isolierte kombinierte Vorabmessung auf `c8d9cc870` endete am 16.12.2026 um 15:19:22 MEZ mit Exit 0.
Je JDK bestanden fünf Fälle in `RelationEvaluationBudgetTest` und 30 Fälle in `RecalculationTest`.
Im nachgeführten Satz der Vorabmesskopie gingen genau `SPEC-174` und `SPEC-213` aus *Ohne Nachweis* ab
(502 auf 500, ohne Formbefund). Der aktuelle Hauptstand enthält bereits die Nachweise von Slice 471.
Der Lieferlauf ermittelt die entsprechende Änderung auf diesem neueren Ausgang erneut. Ein früherer
Vorablauf brach vor den Tests bei der Auswahl einer Stichprobe mit ungültigem Altstempel ab. Der bestandene
Lauf führte die geänderten Engine-Einheiten regulär aus.

Der abgelehnte Abschluss-CAS fällt nach den vorgemerkten Objekt- und Outbox-Schreibvorgängen. Die Probe
vergleicht nach der Rücknahme außerdem Historie und Berechnungsstand mit dem Ausgangszustand. Der Auditbestand
bleibt unverändert. Der Runner erreicht den Audit-Aufruf erst nach erfolgreichem Abschluss.

Review prüft den Diffumfang, unabhängige Sollwerte, die vollständige Satzmatrix und
welche CAS- und Transaktionsausgänge die Fixture wirklich beobachtet. Der Verifier fährt im eigenen Kontext
gezielte Gegenproben mit abweichenden erwarteten Werten zu Bytezahl, Lease-Dauer oder Versuchsende und
beobachtet den angegebenen CAS-Ausgang. §7 nennt den tatsächlichen Lauf, Stand, JDK und Assertion.
Der vorgesehene Diff betrifft Engine-Testquellen, Markdown und erzeugte Unit-Stempel. Dieser Umfang löst
keinen E2E-Lauf nach `SPEC-542` Anm. 10 Nr. 7 aus. Gültige Integrations- und Generatorstempel bleiben Pflicht.

## 4. Trigger

**Start** (`next` → `in-progress`):
[Slice 471](../done/slice-471-versionsfrage-und-objektaenderung-in-der-matrix-belegen.md) liegt auf
veröffentlichtem `main` in `done/`. §3 verankert den freigegebenen Quelldiff, bestandene reguläre Vorabfälle
für beide JDKs und genau die vorgesehenen Matrixzuordnungen. Die Engine-Testdateien, Matrix und gemeinsamen
Stempelpfade sind beim Anspruch mit den aktiven Läufen abgeglichen.

**Rückführungen**

- `in-progress` → `next`, falls eine Festlegung zusätzliche Produktlogik oder einen eigenen Träger verlangt.
- `in-progress` → `open`, falls die vorgesehene vollständige Zuordnung ausbleibt oder die Schreibpfade belegt sind.

## 5. Closure-Trigger

Die beiden Festlegungen sind auf dem zusammengeführten Stand mit regulären Unit-Berichten beider JDKs,
Fallliste und Matrix bestätigt. Vollgate, echte Stempel, getrennte Rollenberichte und E2E-Triggerprüfung
liegen vor. §7 verankert den tatsächlichen Laufstand, die Risikoausgänge, die Registersichtung und
den Lerneintrag.

## 6. Risiken und offene Punkte

- Der Bytefall bezieht unbeabsichtigt zusätzliche Eingabebytes ein. Die Probe verankert den leeren
  Quellwertsatz und prüft die exakte Grenze. **Ausgang** · bei Closure eintragen.
- Die Fixture übergibt die produktiven Defaults oder verschleiert einen Fehler im beobachteten CAS-Pfad.
  Review und Verifier halten Parameter, Zustandswechsel und fehlende Teilwirkung gegen §3.
  **Ausgang** · bei Closure eintragen.
- Ein Tag beansprucht physischen CAS, zusätzlichen Quarantänecode oder einen fachlichen Decision Trace.
  Die Satzmatrix bindet die Reichweite der Unit-Nachweise. **Ausgang** · bei Closure eintragen.

## 7. Closure-Notiz

**Lieferung.** Die Budget-Unit nutzt den Produktionsdefault und ein vorbereitetes Pfadbild mit leerem
Quellwertsatz. Bei vier und genau 1.048.576 Eingabebytes liefert die Auswertung `Ende`.
1.048.577 ergibt `EVALUATION_BUDGET_EXCEEDED` und `maxInputBytes`. Der Fall beobachtet die Auswertung
ab dem vorbereiteten Pfadbild.

Die Neuberechnungsfälle binden den regulären Runner ohne Lease- und Versuchsparameter. Die erste Lease
endet genau nach 300 Sekunden. Die zweite Übernahme wartet bis zu diesem Termin und erhöht die
Lease-Version. Sie verarbeitet den Auftrag, der erste Worker verwirft sein Ergebnis. Im regulären
Fehlerpfad hält der Runner Versuche 1–7 mit `PENDING` und dem erwarteten Backoff-Termin fest.
Unmittelbar vor jedem Termin bleibt der Versuch aus. Am Termin verarbeitet der Runner den Auftrag.
Der achte Versuch endet in `QUARANTINED`, und ein weiterer fälliger Aufruf übernimmt den Auftrag nicht.
Ein separates Backoff-Orakel prüft Jitter, exponentiellen Abstand und den 300-Sekunden-Deckel.

Der Speichertestträger weist den Lease-CAS bei Übernahme, Abschluss und erneuter Fälligkeit im
Fehlerpfad gezielt ab. Der Test beobachtet dabei den erwarteten Versionswert, Mandant und Auftrag. Bei
abgewiesenem Abschluss sind Objektversion und Outbox-Schreibwirkung zuerst innerhalb der Transaktion
sichtbar. Nach der Rücknahme entsprechen Objekt, Historie, Outbox und Berechnungsstand dem Ausgang.
Der Auditbestand bleibt gleich. Der Runner erreicht den Audit-Aufruf erst nach erfolgreichem Abschluss.

**Vorabmessung.** `c8d9cc870` mit dem isolierten Testdiff, am 16.12.2026 um 15:19:22 MEZ Exit 0.
Je JDK bestanden fünf Fälle in `RelationEvaluationBudgetTest` und 30 Fälle in `RecalculationTest`.
Gegen die ältere Vorabmatrix gingen `SPEC-174` und `SPEC-213` von 502 auf 500 offene Festlegungen ab.
Der frühere Versuch endete im Stempelplan vor den Tests, weil der ausgewählte alte Stichprobenstempel
nicht mehr zu seiner geänderten Unit-Einheit passte. Die Vorabmessung führte diese Einheit regulär aus.

**Technische Messung.** Veröffentlichter Anspruch `bb0563d7a`. Der Unit- und Matrixlauf auf
`6cdb958751315c4c42a14cb4e7fc856fb7a5713d` endete am 16.12.2026 um 15:22:58 MEZ mit Exit 0
(`technik-unit-exits.tsv`). Auf beiden JDKs bestanden fünf Budget- und 30 Neuberechnungsfälle jeweils
ohne Fehler oder Auslassung. Die Suite-Berichte heißen im Belegordner
`technik-{test,testJdk25}-{RelationEvaluationBudgetTest,RecalculationTest}.xml`.
Die Engine-Messung ergibt 3.028/3.191 Zeilen (94,8 %) bei 90 % Untergrenze und 2.082/2.540 Zweige
(`technik-unit.log` und `technik-coverage.json`). Die Matrix meldet 2.359 Fälle mit Kennung,
498 Festlegungen ohne Nachweis und 0 Befunde. Der technische Abgleich hält genau zwei Abgänge aus
*Ohne Nachweis* von 500 auf 498 fest. Die abgehenden Schlüssel sind `SPEC-174` und `SPEC-213`,
die Zugangsliste ist leer (`technik-matrix-abgaenge.txt`, `technik-matrix-zugaenge.txt`).
Die konkreten Fallbezüge stehen in `technik-faelle.tsv`.
Der technische Kandidat `f6975797653a352e49e5696d78337890e2445a44` übernimmt die Matrix und zwölf echte
Stempeldateien aus den beobachteten Unit-Läufen bei gleichen Testquellen.

### Prüfbelege

- [Review](../../../reviews/2026-12-16-slice-472-abschluss-review.md)
  · auf `f69757976` freigegeben, vier Befunde geschlossen.
- [Unabhängige Verifikation](../../../reviews/2026-12-16-slice-472-abschluss-verifikation.md)
  · technische DoD auf `f69757976` bestätigt.
- `make gates` · `f69757976`, 15:28:12 MEZ, Exit 0 (`technik-gates.tsv`).
  Stempel-Selbstprobe, Integrations- und Generatornachweise gültig.
- E2E-Auslöser · Der Diff vom Anspruch zum Technikstand betrifft Engine-Tests, Markdown und Unit-Stempel.
  Dieser Umfang löst keine Pflichtläufe nach `SPEC-542` Anm. 10 Nr. 7 aus.
- Lieferstand und Gate-Prüfmarker · Pre-Push prüft Gate-Marker und Inhalts-Hash am finalen Liefercommit.

### Gegenproben

Die getrennte Prüfkopie verwendet `f69757976`.
Der Lauf endete um 15:30:11 MEZ mit Exit 2 an den vier geplanten Assertions je JDK.
Je JDK bestanden alle 35 regulären Fälle. Vier Gegenproben trafen den vorgesehenen Assertion-Fehler.

| Orakel | Gezielte Abweichung im Unit-Test | Beobachtung auf JDK 21 und 25 |
|---|---|---|
| Eingabebytegrenze | `maxValueBytes` als erwarteter Name der ausgelösten Grenze. | Die Assertion meldet die tatsächlich gelesene Grenze `maxInputBytes`. |
| Lease-Dauer | Ablaufzeit der ersten Lease eine Sekunde vor dem regulären Solltermin. | Die beobachtete Lease endet 300 Sekunden ab Übernahme, eine Sekunde später als der Gegenwert. |
| Versuchsgrenze | Neun verbrauchte Versuche im erwarteten Quarantänestand. | Die Assertion meldet acht gezählte Versuche bei Quarantäne. |
| Abschluss-CAS | Übernommene Version plus eins im erwarteten `COMPLETED`-CAS. | Die abgelesene Abschlussversion entspricht der übernommenen Lease-Version. |

### Risikoausgänge zu §6

- **Zusätzliche Eingabebytes · entfallen.** Der leere Quellwertsatz hält die in der Probe
  gezählten Bytes am vorbereiteten Pfadbild fest.
  Die Budget-Gegenprobe beobachtet den benannten Grenzwert.
- **Übergebene Defaults oder verdeckte CAS-Folge · entfallen.** Der Test überlässt Lease und
  Versuchsgrenze dem Runner. Bei abgewiesenem Abschluss erkennt er die vorgemerkte Schreibwirkung und
  vergleicht den Zustand nach der Rücknahme.
  Die drei Runner-Gegenproben belegen Dauer, Versuchszahl und Abschluss-CAS.
- **Zu breite Tag-Aussage · entfallen.** Die Tags führen die Eingabebytegrenze und den fachlichen
  Ausgang im Speichertestträger.
  Review und Verifikation bestätigen die Bindung an die Unit-Orakel.

### Steering-Loop und Beobachtungs-Register

Beim abgewiesenen Abschluss-CAS unterscheiden die bezeugten Werte den schon vorgemerkten Schreibzustand
und die noch ausstehende Wirkung. Objekt- und Outbox-Änderung sind vor dem CAS sichtbar und danach
zurückgenommen. Der Auditbestand bleibt gleich, weil der Runner den zugehörigen Audit-Aufruf erst nach
erfolgreichem Abschluss erreicht. Der Plan hält diese Prüfreichweite fest.

- Vorabreview · [Audit-Orakel](../observations/BEO-ALL/aussage-ueber-den-messumfang-hinaus/evidence/slice-472.md)

**Drei Paarungen.** Die Wellen-Closure prüft Anker, Folge-Slice und Register.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Default-Sub-Area `*` gemäß
[Modus-Deklaration](../../../../harness/conventions.md#modus-deklaration-pro-sub-area).
Drei Kotlin-Dateien teilen Engine-Modul und Unit-Bindung. Doku und Stempel erfassen dieselben Nachweise.

**Vorgelagert — offene Beobachtungen sichten.**
[Tag nennt mehr als der Fall prüft](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
ist offen (33 Evidence-Dateien bei Sichtung). Die Satzmatrix bindet die Tags an den beobachteten Orakelumfang.
[Tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/state.md)
ist verkörpert (149 Evidence-Dateien). Die Grenze, der letzte Versuch und der abgewiesene CAS tragen
eigene Beobachtungen. Etwaige Evidence steht in §7.

**Modus Greenfield.** Für alle berührten Pfade gilt der deklarierte Default-Modus.

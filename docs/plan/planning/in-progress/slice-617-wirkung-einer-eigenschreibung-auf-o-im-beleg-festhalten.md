# Slice slice-617: Ergebnis eigener Schreibungen auf O an der Instanz festhalten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 1, 2 und 7 ·
[ADR-0135](../../adr/0135-positionsnachweis-je-objektversion.md) ·
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) (dritter Bauschritt)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 a) (5), Punkt „Offen“ · `SPEC-457` Nr. 5 c) und Nr. 6 (Form der Auswertung,
g) und h) neu) — geändert. `SPEC-124` (`originalState`) · `SPEC-401` Nr. 4 a) (1) bis (3) und (6), g), h) und j) ·
`SPEC-402` Nr. 7 · `SPEC-454` — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-617.

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Instanz hält je eigener Schreibung in `originalState` fest, woraus sich der Wert auf der
Ereignisgrundlage O ergab und wessen Angaben O dafür las. Spätere Schritte bilden den Wert der geschriebenen Position
auf O daraus. Eine spätere Änderung an einem Pfad oder Zielobjekt ändert O nicht mehr, und wessen Angabe allein O
las, erhält daraus keine Rolle.

**Herkunft:** Zwei Reste aus §6 von
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md): Zelle H9 (Pfad und fremd
geänderte Position im selben Ausdruck) und Grenze (b) (ein Feld ohne Pfad neben einem Feld, das heute keinen Wert
ergibt). Beide enden heute mit `PROVENANCE_MISSING`; auch ein Entzug unterbleibt dann. Dazu kommen die Ausnahmen aus
§1 desselben Slice.

**Aufteilung vom 2026-12-23:** Der Plan trug zuerst den ganzen Gegenstand der
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md). Er ist nach ihren
Bauschritten geteilt; die Punkte, die
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) hierher übergab, tragen jetzt:

| Punkt | Träger |
|---|---|
| gemeinsamer Lesestand, `SPEC-457` Nr. 5 a) | [slice-639](../done/slice-639-gemeinsamer-lesestand-beider-kandidaten.md) |
| Feld, Spalte und Upgrade, noch ohne Liste an neuen Instanzen | [slice-640](../done/slice-640-ergebnisliste-der-ereignisgrundlage-speichern.md) |
| Einträge samt leerer Liste und `adoptedCauses`, `SPEC-401` Nr. 4 a) (1) bis (3) und (6); H9 und Grenze (b) | dieser Slice |
| offene Position: N wirkt oder `FAILED` mit Folgeinstanz, (5) | [slice-641](../open/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) |
| Entzug im Zweifel, (5) | [slice-648](../open/slice-648-entzug-im-zweifel.md) |
| Warten auf die Neuberechnung; Urheber der Einträge über berechnete Attribute, (3) und (4) | [slice-642](../open/slice-642-neuberechnung-vor-der-standwahl-abwarten.md) |
| Wert berechneter Attribute auf O und Feststellung einer fremden Änderung daran, (4) und (5) | [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) |
| Fälle zu a) in Nr. 4 h) | erstens hier und in [slice-642](../open/slice-642-neuberechnung-vor-der-standwahl-abwarten.md), zweitens und drittens hier, drittens mit gelöschtem Objekt [slice-648](../open/slice-648-entzug-im-zweifel.md), viertens, sechstens und siebtens [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md), fünftens [slice-642](../open/slice-642-neuberechnung-vor-der-standwahl-abwarten.md) |
| Entzug aus dem Stand des Ereignisses bei unbestimmtem Attribut ohne eigene Schreibung, (7) | [slice-651](../open/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md) |
| Warten auf die Aufgabe eines Vermerks, Frist und Beleg aus dem Rechtezähler, (4) und (5) | [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) |
| Fälle neuntens bis zwölftens in Nr. 4 h) | Tabelle in §1 von [slice-651](../open/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md) |
| `SEC-53` (n) bis (p) | [slice-644](../open/slice-644-szenarien-zu-nicht-verwendeten-staenden-frueherer-schritte.md) |

Zugesagt ist die Entscheidung erst, wenn alle Teile gebaut sind. Bis dahin gilt für eine offene Position weiter
`SPEC-401` Nr. 4 g): Die Instanz endet ohne Wirkung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an Spalte und Speicherform — slice-640 speichert `expressionPath` ungeprüft; Bildung und Prüfung
  liegen hier (E12 bis E17).
- Kein Verhalten bei offener Position und keine Verwendung von `adoptedCauses` für die Wahl —
  [slice-641](../open/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) und
  [slice-648](../open/slice-648-entzug-im-zweifel.md); hier entsteht das Feld.
- Kein eigener Wert berechneter Attribute auf O —
  [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md); O liest sie bis dahin wie bisher.
- Kein `startRevision` und kein `ownWrites` —
  [slice-653](../open/slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md): Beide werden
  zusammen und für jede Schreibung geschrieben, auch die einer Activity; ein halb geführtes Feld machte eine eigene
  Schreibung fremd.
- Kein eigener Ausgang für ein unbestimmtes Attribut —
  [slice-651](../open/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md).
- Keine Einträge für Instanzen, die ohne `originalState` begannen — für sie gilt (6) bis zu ihrem Ende; gebaut und
  belegt ist das mit [slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md).
- Keine Auswertung eines Kandidaten nach einer Schreibung derselben Transaktion: Der gemeinsame Lesestand aus
  [slice-639](../done/slice-639-gemeinsamer-lesestand-beider-kandidaten.md) gilt für die ganze
  Transaktion, auch in `ProcessStepEvaluation.kt`; eine spätere Auswertung läse den Stand vor der Schreibung. Die
  Einträge entstehen aus den Auswertungen vor dem Befehl, die Version nach dem Schritt aus dessen Ergebnis (E18).
- Kein Attributwert an der Instanz und keine Änderung am Feldbeleg der Versionshistorie — die ADR verwirft beides.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Festhalten:** Jeder Commit eines `APPLY_COMMAND` mit `UPDATE_OBJECT` schreibt die Einträge nach `SPEC-401`
      Nr. 4 a) (1) bis (3), auch bei `NO_EFFECT` und dann mit `adoptedCauses`; jede neue Instanz beginnt mit leerer
      Liste.
- [x] **Lesen:** Spätere Schritte bilden den Wert und die Urheber einer eigenen Schreibung auf O aus dem Eintrag. H9
      und Grenze (b) enden für neue Instanzen nicht mehr mit `PROVENANCE_MISSING`.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert den Start oder die Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün: Exit 0 auf `33bf3de73`; zu dem Unit-Fall danach und zum Lauf auf `main` siehe §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/OriginalStateRecording.kt`, `OriginalStateValues.kt` | neu | Einträge aus den beiden geprüften Kandidaten bilden; den Wert eines Eintrags für O lesen |
| `ProcessStandwahl.kt`, `ProcessVersionHistory.kt`, `CheckedProcessCandidate.kt`, `ProcessReadBinding.kt`, `ProcessCandidateObservation.kt`, `HistoryOriginProof.kt` (`blf-process`) | update | O aus der Liste; Urheber der Einträge an gelesenen Positionen; Lesungen je Knoten am Kandidaten |
| `ProcessCommandStep.kt`, `ProcessWegwechsel.kt`, `ProcessTransitions.kt`, `ProcessKernel.kt` (`blf-process`) | update | Einträge vor `apply` vorbereiten, mit dessen Ergebnis abschließen, im Commit des Schritts speichern; leere Liste bei der Anlage |
| `OriginalState.kt`, `ProcessInstances.kt`, `ProcessHistoricalWrite.kt`, `ProcessPathWrite.kt` (`blf-process`) | update | KDoc: Form von `expressionPath`, Schreiber der Liste; Zuordnung nach (6) allein für Instanzen ohne Liste |
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/ExpressionNodes.kt` | neu | die `attr`-Knoten eines Ausdrucks mit `expressionPath`; Bilden (`blf-engine`) und Prüfen (`blf-process`) lesen dieselbe Funktion |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/ProcessReadCauses.kt` mit `signaturstand.txt` | update | `CandidateStepInputsWithCauses` nennt die Lesungen je Knoten; `evaluateRecorded` wertet ein Feld auf gespeicherten Eingaben aus. `blf-process` hängt nicht von `blf-engine` ab |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ProcessStepEvaluation.kt`, `RecordedFieldForms.kt` (neu) | update | beides umsetzen, ohne Relationen oder Objekte zu lesen |
| `StandwahlFixture.kt`, `CauseEvaluations.kt`, `ProcessOwnWritesTest.kt`, `ProcessPathWriteTest.kt`, `ProcessKernelGrundlageTest.kt`, `ProcessBelegfelderTest.kt` (`blf-process`), `ProcessWorld.kt` (`blf-testing`), `ProzessHerkunftSpeicherTest.kt` (`referenzanwendung`) | update | Doubles des Ports; die Fälle zu H0 bis H13 laufen an einer Instanz ohne Liste, ihre Teststellen zu `SPEC-401` Nr. 4 a) nennen (6) |
| `ProcessOriginalStateRecordingTest.kt` mit `OriginalStateFixture.kt` (`blf-process`), `RecordedFieldEvaluationTest.kt` (`blf-engine`), `ExpressionNodesTest.kt` (`blf-model-tests`) | neu | Zellen der Stufe Unit |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessEreignisgrundlageDurchstichTest.kt` | neu | Zellen der Stufe E2E (E4, E5, E8); `ProzessStandwahlPostgresTest` und `ProzessUrheberDurchstichTest` bleiben ohne Änderung grün |
| `ProzessUrheberFixture.kt` (dort) | update | zweite Datenbank am selben Server: vorhandene Rollen werden nicht erneut angelegt |
| `tools/repo/process-proof/AuthorityRules.java`, `JvmProofPolicy.java`, `soll.tsv` | update | Bildungsort der Einträge als geschlossene Kante (K1); Sollform der geänderten Klassen, das Delta wird vor dem Fortschreiben gelesen |
| `spec/specification.md` | update | Form und Prüfung der Lesungen je Knoten, `evaluateRecorded`; Folge eines fehlenden Stands bei der erneuten Auswertung |
| `docs/referenzanwendung/registry-text-upgrade.md` | update | Folge eines älteren Kerns, der nach dem Upgrade weiterarbeitet |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 17 Kotlin-Dateien im Hauptquellsatz, davon drei neu und vier allein im KDoc. **Gemeinsame Dateien:**
`ProcessKernel.kt` und `ProcessTransitions.kt` mit
[slice-633](../open/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md),
`ProcessStepEvaluation.kt` mit [slice-635](../open/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md),
[slice-303](../open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) und
[slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md).

**Matrix nach Klassen** (U ist die betroffene Person, X eine unbeteiligte; O ist die Ereignisgrundlage, N der
gesperrte Stand):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| E1 | ein anderer setzt vorher denselben Wert, N ändert nichts (`NO_EFFECT`) | Eintrag entsteht; O trägt den neuen Wert, keine Rolle aus dem alten | Unit | `NO_EFFECT` schreibt keinen Eintrag |
| E2 | O erreicht den Schritt nicht; O nennt ein anderes Objekt | Wert auf O unverändert, Eintrag ohne `value` mit den Urhebern seines Wegs | Unit | Wert von N wird übernommen; Urheber fehlen |
| E3 | Wegwechsel; gescheiterter Schritt; Rollback und neuer Versuch; Replay des Befehls | kein Eintrag; nach dem Rollback genau einer | Unit | Eintrag in jedem Fall; zweiter Eintrag beim Replay |
| E4 | O und N schreiben denselben Wert auf verschiedenen Wegen; später wirkt O | Eintrag nennt die Version; keine Rolle aus dem alten Wert | Unit, E2E | der gleiche Weg wird verlangt |
| E5 | Kopie, Literal, `max` und Pfadwert, auf O und N verschieden; danach ändern sich Pfad und eine eigene Angabe von U (H9, Grenze (b)) | O trägt den eigenen Wert, `END_ASSIGNMENT` wirkt | Unit, E2E | O trägt den alten Wert, den von N oder den heutigen Pfadwert, oder die Instanz hält |
| E6 | pseudonymisiertes Attribut mit abweichendem Wert | weder Wert noch Form im Eintrag | Unit | eines davon steht darin |
| E7 | zweiter Schritt kopiert die geschriebene Position | Kopie trägt Wert und Urheber von O | Unit | Kopie trägt den Wert von N oder ist offen |
| E8 | allein O liest die Angabe von U, N schreibt denselben Wert; später liest O die Position | U erhält keine Rolle | Unit, E2E | Eintrag ohne Urheber |
| E9 | Eingaben eines Eintrags: Position über einen Pfad, abwesende Position, `result`, früherer Eintrag | jede steht mit Version bzw. Bezug im Eintrag; O ergibt denselben Wert erneut | Unit | je Art: sie fehlt oder wird heute gelesen; das Regelergebnis von N steht im Eintrag |
| E10 | N übernimmt eine fremde Änderung bei `NO_EFFECT`, unmittelbar und über den Weg; dasselbe mit Wirkung | `adoptedCauses` nennt die Urheber; bei Wirkung fehlt das Feld, der Feldbeleg trägt sie | Unit | Feld fehlt; nur der Wert, nicht der Weg zählt |
| E11 | O und N nennen verschiedene Positionen; mehrere Schritte | je Position ein Eintrag, in Commit-Reihenfolge gelesen | Unit | nur die Positionen von N; ältester Eintrag gilt |
| E12 | Der Feldausdruck ist selbst ein `attr`-Knoten | ein Eintrag mit leerem `expressionPath` | Unit | Pfad ist `args[0]` |
| E13 | verschachtelter Ausdruck, der Knoten ist das erste Argument des zweiten Arguments | `expressionPath` ist `args[1].args[0]` | Unit | Zählung ab 1 |
| E14 | zwei `attr`-Knoten desselben Ausdrucks lesen dieselbe Position | zwei Einträge mit verschiedenem `expressionPath` | Unit | zu einem Eintrag zusammengefasst |
| E15 | Pfad erreicht dasselbe Objekt über zwei Wege und ein weiteres ohne Wert | drei Lesungen in `reads`; die erneute Auswertung ergibt denselben Wert | Unit | Doppelte Lesung fehlt; Lesung ohne Wert fehlt |
| E16 | Pfad erreicht kein Objekt | Eintrag mit leerem `reads` | Unit | Eintrag fehlt |
| E17 | gespeicherter Eintrag, je eigener Lauf: `expressionPath` benennt keinen `attr`-Knoten, der Eintrag eines Knotens fehlt, er steht doppelt | Position ist offen; bis [slice-641](../open/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) endet die Instanz ohne Wirkung nach `SPEC-401` Nr. 4 g) | Unit | je Lauf: gilt als fehlender Wert |
| E18 | Reihenfolge im Commit: `UPDATE_OBJECT` mit Wirkung, der Feldausdruck liest die geschriebene Position selbst und eine über einen Pfad zurück zum Objekt; ein weiterer Schritt liest beide | alle Auswertungen von O und N liegen vor der ersten Schreibung, danach keine; der Eintrag nennt die Version aus dem Ergebnis des Befehls; der weitere Schritt liest in eigener Transaktion den neuen Stand | Unit | Eintrag wertet den Kandidaten nach der Schreibung erneut aus; Version nach dem Schritt kommt aus dem Lesestand und ist die davor |
| E19 | die Auswertung meldet Lesungen, die nicht zu den Knoten des Felds passen: an einer direkten Lesung fremdes Attribut, fremder Typ, fremde Kennung, andere Version, zwei, keine; über einen Pfad fremdes Attribut; Knoten fehlt oder steht doppelt | `CAUSES_MISSING` vor der Schreibung; weder Version noch Eintrag | Unit | je Bestandteil der Prüfung (Attribut, Typ, Kennung, Version, Anzahl, Pfad, Knotenmenge): er fehlt, die Lesung wird festgehalten |
| E20 | gespeicherte Eingaben mit einem Objekt eines anderen Mandanten: das auslösende, eines von mehreren Endobjekten | `EVALUATION_ERROR` | Unit | die Prüfung lässt `subject` bzw. `paths` aus |
| E21 | die erneute Auswertung endet mit `EVALUATION_TIMEOUT` | Position ist offen, die Instanz endet nach `SPEC-401` Nr. 4 g) | Unit | der Code beendet den Schritt als Versuch |
| E22 | der Ausdruck liest einen Pfad, den die gespeicherten Eingaben nicht nennen; Gegenprobe leere Liste | `EVALUATION_ERROR`; mit leerer Liste der Wert des anderen Arguments | Unit | Prüfung entfernt: `PORT_NOT_CONFIGURED` |
| E23 | die erneute Auswertung meldet `RULE_SNAPSHOT_UNAVAILABLE`, `RULE_PACKAGE_INTEGRITY_FAILED` | der Schritt scheitert mit dem Code als gezählter Versuch, die Position ist nicht offen; der nächste Versuch wirkt | Unit | je Code: er macht die Position offen |
| B1 | neue Instanz und Folgeinstanz; Instanz ohne Liste | leere Liste; bisherige Regel, H0 bis H13 bleiben grün | Unit | fehlende Liste gilt als leer |
| K1 | Einträge entstehen allein im Kern aus den Auswertungen derselben Transaktion | geschlossen sind Konstruktor und Kopie des Eintrags, Vorbereitung und Abschluss; einziger weiterer Ort ist das Lesen der Spalte | `make process-proof-check` | ein weiterer Ort bildet sie; ein weiterer Ort ändert sie über `copy` |

**Fälle:** Die Stufe Unit ist geteilt. Der Kern läuft in `ProcessOriginalStateRecordingTest` mit dem wirklichen
`ProcessKernel.step`; allein Auswertung, Befehlshandler und Speicher sind Doubles, der Handler schreibt eine Version
samt Beleg. Die Auswertung der Engine (Bilden der Lesungen je Knoten, erneute Auswertung) läuft in
`RecordedFieldEvaluationTest` mit der wirklichen Umsetzung. Eine Zelle, deren Zusage in beiden liegt, hat in beiden
einen Fall (E12 bis E16).

| Zelle | Fall und Gegenprobe im selben Fall |
|---|---|
| E1 | Ein Dritter setzt `label` vorher auf den Wert, den N schreibt: Eintrag mit der gesperrten Version, `causes` von O; der nächste Schritt liest auf O diesen Wert |
| E2 | a) der Weg von O endet vor dem Schritt, b) O nennt ein anderes Objekt: je ein Eintrag ohne `value`; das Literal steht nicht auf O; liest ein weiterer Schritt die Position auf O, zählen die Urheber des Eintrags |
| E3 | je eigener Lauf: Wegwechsel, abgewiesener Befehl, Rollback beim Schreiben der Instanz mit neuem Versuch, Replay. Für den gescheiterten Schritt gibt es keine eigene Mutation: Sein Übergang hat kein Feld für Einträge, sie reisen allein im Fortschritt derselben Transaktion. Die Mutationen zu doppeltem Eintrag, Replay und Wegwechsel sind rot |
| E4, E5 | O und N mit gleichem Wert auf verschiedenen Wegen; je Kopie, Literal, `max` mit Pfad und Pfadwert allein mit verschiedenen Werten, danach geänderter Pfad |
| E6 | Attribut mit gespeicherter Form: Text der Spalte enthält weder Wert noch Form; die Position wird als Eingabe geführt |
| E7 | Kopie einer Kopie: der zweite Eintrag verweist auf den ersten, wenn sein Wert in keiner der beiden Versionen steht |
| E8 | allein die Regel von O liest die Angabe von U; mit bekannter Menge weist die Prüfung auf eigene Vorteile O ab, mit `unknown` endet der Befehl ebenso ohne Rolle |
| E9 | ein Feld mit Pfadwert, abwesender direkter Position und früherem Eintrag; `result` am Double, weil die Engine den Knoten erst mit [slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md) auswertet; die Regel trifft allein auf O zu |
| E10 | je unmittelbar, über den Weg und über einen früheren Eintrag bei `NO_EFFECT`; Gegenproben mit Wirkung, ohne fremde Änderung und mit wirkendem O |
| E11 | O und N nennen verschiedene Objekte, je einmal; zwei Schritte schreiben dieselbe Position, der jüngere Wert gilt, die Urheber beider zählen |
| E12 bis E16 | Engine: Pfade und Lesungen je Knoten am ausgewerteten Feld; Kern: dieselben Einträge in der Spalte und der gleiche Wert danach |
| E17 | je eigener Lauf: unbekannter Pfad statt eines Knotens und zusätzlich, fehlender, doppelter Pfad; dazu eine Lesung mit fremdem Attribut. Gegenprobe: Der Schritt liest die Position nicht und läuft |
| E18 | Aufzeichnung aller Aufrufe von Auswertung und `apply` in einer Liste |
| E19 | am Double, je Lauf genau eine Abweichung; die andere Version ist die vorhandene Fremdversion. Gegenprobe: Mit den tatsächlichen Lesungen entsteht der Eintrag |
| E20, E22 | an der wirklichen Umsetzung in `RecordedFieldEvaluationTest`, je mit Gegenprobe, die den Wert ergibt |
| E21, E23 | am Double von `evaluateRecorded`; die Engine meldet `EVALUATION_TIMEOUT` derzeit nirgends |
| B1 | gewöhnliche Instanz, Folgeinstanz, Instanz eines anderen Auslösers: `[]`; ohne Liste bleibt die Spalte nach einem Schreibschritt leer |

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `ProcessBelegfelderTest` „eine neue Instanz fuehrt auch nach einem UPDATE_OBJECT keines der Belegfelder“ | `ProcessBelegfelderTest` „eine neue Instanz fuehrt auch nach einem UPDATE_OBJECT allein original_state“ | Ziel hält alles |
| `ProcessBelegfelderTest` „eine Folgeinstanz fuehrt keines der Belegfelder“ | `ProcessBelegfelderTest` „eine Folgeinstanz uebernimmt keines der Belegfelder“ | Ziel hält alles |

### Bestehende Zelle, Festlegungen und Satztabelle

Zelle D5a aus [slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) prüft die
Mutation „Menge zur verwendeten Version lesen“. Mit `originalState` macht sie diesen Fall nicht mehr rot: O trägt die
Urheber aus dem Eintrag. Die Vorgabe hält jetzt der gesperrte Stand, der keinen Eintrag liest, mit dem Fall „der
gesperrte Stand liest nach einer Schreibung ohne Wirkung die gewachsenen Urheber“ in
`ProzessEreignisgrundlageDurchstichTest`; er wird unter der Mutation rot. Der alte Fall bleibt als Gegenprobe für O.

**Festlegungen beim Bauen**, je aus dem Wortlaut:

- Eine Position mit mehreren Einträgen trägt die Urheber aller (`SPEC-402` Nr. 7 d): „Einträgen“), auch die eines
  Eintrags ohne `value`.
- `adoptedCauses` steht allein, wenn N wirkte und ohne Wirkung blieb. Wirkt O, fehlt es, auch wenn N Fremdes las.
- Eine eigene Version mit `processWrite`, zu der ein Eintrag fehlt, macht ihre Positionen offen. Eine Activity schreibt
  heute kein `processWrite`; ihre Version gilt als fremd, und O behält den Ereigniswert, wie vor diesem Slice. Die
  Einordnung folgt mit [slice-641](../open/slice-641-offene-positionen-auf-der-ereignisgrundlage.md).
- Ein pseudonymisiertes Attribut, dessen Wert auf O allein aus Eingaben folgt, ist bis
  [slice-641](../open/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) offen: Ohne die Form des Schreibers
  stünde Klartext auf O.
- Unter einem anderen Auslöser als `ObjectChanged.v2` gibt es keine Ereignisgrundlage und keinen Eintrag; die Liste
  bleibt leer.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-401` Nr. 4 a), Einleitung: Wert der Ereignisversion, ersetzt durch das eigene Ergebnis auf O, gleich was am Objekt steht | E4, E5, E1 |
| ebenda: O unverändert bei nicht erreichtem Schritt oder anderem Objekt; Literal aus einem nur auf N erreichten Schritt | E2; bestehender Fall zum Literal bleibt grün |
| (1): je Position von O oder N ein Eintrag im Commit, auch bei `NO_EFFECT` | E1, E11 |
| (1): beide Kandidaten sind für den Eintrag schon ausgewertet; `SPEC-457` Nr. 5 a): gemeinsamer Lesestand | E18 |
| (1): keine spätere Änderung an Relation oder Zielobjekt ändert O | E5 |
| (1): Wegwechsel und gescheiterter Schritt schreiben nichts | E3 |
| (2): gleicher Wert in der Version nach dem Schritt oder der Ereignisversion | E4 |
| (2): sonst die Eingaben, auch über Relationen, bei Abwesenheit, aus früheren Einträgen und je `result`; erneute Auswertung liest nichts Heutiges | E5, E7, E9 |
| (2): pseudonymisiertes Attribut in der Form des Schreibers | E6 für den Eintrag; den Wert auf O belegt [slice-641](../open/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) |
| (3): Urheber des Befehls bzw. des Wegs; zählen, sobald O die Position liest; N unberührt | E8, E2 |
| (3): über ein berechnetes Attribut | Ausnahme: [slice-642](../open/slice-642-neuberechnung-vor-der-standwahl-abwarten.md) |
| (4), (5) | Ausnahme: [slice-641](../open/slice-641-offene-positionen-auf-der-ereignisgrundlage.md), [slice-642](../open/slice-642-neuberechnung-vor-der-standwahl-abwarten.md), [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md), [slice-648](../open/slice-648-entzug-im-zweifel.md); `adoptedCauses` festhalten E10 |
| (5), Punkt „Offen“: Scheitert die erneute Auswertung, ist die Position offen; ein fehlender oder nicht nachgewiesener Stand macht sie nicht offen | E21, E23; das Verhalten bei offener Position [slice-641](../open/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) |
| `SPEC-457` Nr. 6 g): Knoten je einmal, in der Reihenfolge der Auswertung, `reads` je Lesung und Weg; Prüfung vor der Fachwirkung | E12 bis E16, E19 |
| `SPEC-457` Nr. 6 h): allein auf den Eingaben, ohne Lesung; fehlender Wert, leere Liste, fehlender Pfad; fremder Mandant; Form des Schreibers | E5, E9, E20, E22 und die Engine-Fälle zu E12 bis E16; pseudonymisiert [slice-641](../open/slice-641-offene-positionen-auf-der-ereignisgrundlage.md), `results` in der Engine [slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md) |
| (6): neue Instanz mit leerer Liste; ohne Liste gilt die bisherige Regel | B1 |
| (6): (7) gilt ohne Liste nicht; ein unbestimmtes Attribut auf N ist dort ein gescheiterter Versuch | [slice-651](../open/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md) V6; bis dahin bestehendes Verhalten |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function | Ausnahme: Träger in §1 von [slice-651](../open/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md); Speicherung [slice-640](../done/slice-640-ergebnisliste-der-ereignisgrundlage-speichern.md) |
| `SPEC-124`: `version`, `value`, `adoptedCauses`, kein Wert in der Liste, Folgeinstanz leer | E1, E2, E6, E9, E10, B1 |
| `SPEC-124`: je `attr`-Knoten ein Eintrag; `expressionPath` je Stufe `args[<i>]` ab 0, mit `.` getrennt, für den Ausdruck selbst leer | E12, E13, E14 |
| `SPEC-124`: `reads` je erreichtem Weg, auch gleich und ohne Wert, leer ohne Objekt | E15, E16 |
| `SPEC-124`: unbekannter Pfad, fehlender oder doppelter Eintrag lässt die erneute Auswertung scheitern | E17 |
| `SPEC-124`: `unknown` in `causes` eines Eintrags wirkt wie bei einem Regelresultat | E8 mit `unknown` |
| `SPEC-454`: Spalte besteht vor dem ersten Schritt eines Kerns, der Einträge schreibt | [slice-640](../done/slice-640-ergebnisliste-der-ereignisgrundlage-speichern.md) vor diesem Slice; B1 |
| `SPEC-401` Nr. 4 j): Einträge aus derselben gebundenen Auswertung | K1 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function: „Nur O liest die Angabe von U“ · „Gleicher Wert auf verschiedenen Wegen“ · „Kopie, Literal, `max` und Pfadwert“ (je `make test` und `make e2e-embedded`) | E8 · E4 · E5 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function: „P setzt vorher denselben Wert“ · „Zweiter Schritt kopiert“ · „O erreicht den Schritt nicht“ · „Pseudonymisiertes Attribut“ · „Instanz ohne Liste“ (`make test`) | E1 · E7 · E2 · E6 · B1 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function: „Konstruktiver Nachweis“ (`make process-proof-check`) | K1 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, übrige Zeilen | Ausnahme: Träger in der Tabelle in §1; „Fremde Änderung am verbundenen Objekt, an der Relation, durch Aktivierung“ samt Aufteilung der Teststufen in [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md), C7, C7a und C9 |
| DoD Festhalten / Lesen | E1 bis E3, E6, E9 bis E16, E18, E19, B1, K1 / E4, E5, E7, E8, E15, E17, E20 bis E23 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-639](../done/slice-639-gemeinsamer-lesestand-beider-kandidaten.md) und
[slice-640](../done/slice-640-ergebnisliste-der-ereignisgrundlage-speichern.md) liegen in `done/`, das
Format von `expressionPath` steht als Klarstellung in `SPEC-124`, und kein Slice in `in-progress/` nennt in §3
`ProcessStandwahl.kt` oder `ProcessKernel.kt`.
Der Operator hat den Bau am 2026-12-23 freigegeben; der Slice beginnt nach diesen beiden, sobald einer
der drei Plätze frei ist.

**Übergabe 2026-12-23:** slice-302 nennt `ProcessKernel.kt`, ändert die Prozessdateien aber erst mit seinem
Prozessanschluss nach slice-650. Bis zur Closure dieses Slice gehören `ProcessStandwahl.kt` und
`ProcessKernel.kt` allein ihm.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): `adoptedCauses` geht mit E10 in
  [slice-641](../open/slice-641-offene-positionen-auf-der-ereignisgrundlage.md), das das Feld als Erstes liest.
- `in-progress` → `open` (blockiert): Ein Schritt erreicht `APPLY_COMMAND`, ohne dass beide Kandidaten ausgewertet
  vorliegen; der Architect entscheidet, was der Eintrag dann nennt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Bis [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) gebaut ist, liest O berechnete
  Attribute wie bisher; die Entscheidung ist erst dann zugesagt — **Ausgang:** eingetreten und übergeben an
  slice-643.
- Instanzen ohne Liste können bis zu ihrem Ende weiter mit `PROVENANCE_MISSING` enden, und ein unbestimmtes
  Attribut hält bei ihnen den Entzug weiter auf (`SPEC-401` Nr. 4 a) (6)). Ein Release gibt es noch nicht —
  **Ausgang:** entfallen. So legt es (6) fest, B1 und H0 bis H13 halten es. Jede neue Instanz beginnt mit der Liste,
  und kein Release hat Instanzen ohne sie angelegt.
- Ein Kern vor diesem Slice, der nach dem Upgrade weiterarbeitet, führt einen Schreibschritt einer neuen Instanz ohne
  Eintrag aus (`BEO-ALL/kern-ohne-neue-spalte-nach-dem-upgrade`). Mit einer Wirkung trägt die Version seinen Beleg:
  Der Eintrag fehlt sichtbar, die Position ist offen, die Instanz endet ohne Wirkung. Bei `NO_EFFECT` fehlt jede Spur,
  und O trüge den Wert der Ereignisversion. **Umgang:** Die Anleitung verlangt das Anhalten aller Kerne vor dem Upgrade
  (`SPEC-454`), und ein Release gibt es noch nicht; der Fall mit Wirkung hat hier einen Test — **Ausgang:** weiter
  offen, im Register als
  [Kern ohne neue Spalte](../observations/BEO-ALL/kern-ohne-neue-spalte-nach-dem-upgrade/observation.md). Die Anleitung
  nennt die Folge; für `NO_EFFECT` gibt es keinen Test und keinen Sensor.
- Der Port `ProcessCandidateCauseEvaluation` gewinnt eine Operation und eine Angabe je Knoten; das Verhalten folgt aus
  `SPEC-401` Nr. 4 a) (2). Die Form steht mit diesem Slice in `SPEC-457` Nr. 6 g) und h), nach dem Wortlaut des
  Architect — **Ausgang:** entfallen. Review und Verifikation haben Port und Umsetzung gegen beide Stellen geprüft, ohne
  offenen Befund.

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

**Closure, 2026-12-23.** Die Instanz hält je eigener Schreibung fest, woraus sich der Wert auf O ergab und wessen
Angaben O dafür las. Spätere Schritte lesen Wert und Urheber daraus.

- **Was hat funktioniert:** H9 und Grenze (b) aus slice-566 enden für neue Instanzen mit dem eigenen Wert, und der
  Entzug wirkt (E5, Unit und E2E). Die Aufteilung vom 2026-12-23 hielt; keine Zelle ging zurück.
- **Was ging anders als geplant:**
  - Form und Prüfung der Lesungen je Knoten standen nicht in der Spezifikation. Der Architect ergänzte `SPEC-457` Nr. 6
    g) und h) während des Baus; daraus und aus dem Review (F-1 bis F-3) kamen E19 bis E23 hinzu.
  - V-1: Kein Fall unterschied, ob der Eintrag das Regelergebnis von O oder das von N nennt. Der Code war richtig. Seit
    `8c01a1c9e` trifft die Regel in E9 allein auf O zu.
- **Berichte:** [Code-Review](../../../reviews/2026-12-23-slice-617-review.md): 5 LOW, 2 INFO, in der Nachschau alle
  erledigt. [Verifikation](../../../reviews/2026-12-23-slice-617-verifikation.md): 1 MEDIUM, 3 LOW, nicht blockierend;
  V-1 und V-4 behoben mit `8c01a1c9e`, V-2 dort nachgeholt, V-3 siehe „Weitergegebene Teile“.
- **Mutationen:** Jede Zelle ist rot belegt. Für „gescheiterter Schritt“ in E3 gibt es keine eigene Mutation, Grund in
  §3. Die Verifikation fuhr drei eigene; die zu V-1 blieb zuerst grün und ist mit dem geschärften Fall rot.
- **Läufe:**

  | Target | Commit | Exit |
  |---|---|---|
  | `make e2e-embedded` vor dem Review | `6d9a67a54` | 0 |
  | `make contract-test`, `make integration-test` | `3892f1127` | je 0 |
  | `make gates` | `33bf3de73` | 0 |
  | `make test`, `make spec-abdeckung` (mit Stichprobe) | `8c01a1c9e` | je 0 |
  | `make e2e-embedded` (253 Fälle, keiner übersprungen) | `4c82079c3` | 0 |
  | `make keycloak-e2e-embedded` (14 Fälle, dazu einer im zweiten Testlauf) | `4c82079c3` | 0 |
  | Prüfung von `make stempel-check` (`tools/repo/stempel.sh check`): keine Einheit ohne gültigen Stempel | `abe2929cd` | 0 |

  `main` ist bis `494ad8051` eingearbeitet; der letzte Merge `518ebb70f` liegt vor beiden E2E-Läufen. Nach `4c82079c3`
  ändern sich allein Dateien unter `docs/`. Auch `main` hat von `494ad8051` bis `d997908e4` allein Dateien der Ausnahme
  geändert. Beides löst nach `SPEC-542` Anm. 10 Nr. 6 keinen neuen E2E-Lauf aus.

  **Ausstehend:** `make gates` auf `main` (§5). Seit dem Lauf auf `33bf3de73` änderten sich der Unit-Fall zu E9 und
  seine Stempel; am geänderten Fall liefen seither `make test`, `make spec-abdeckung` und die Stempelprüfung, die
  übrigen Gates nicht. Der Zweig geht ohne Squash nach `main`, und der Lauf erfolgt dort vor dem Push. Bringt `main`
  vorher eine Datei außerhalb der Ausnahme, laufen auch die E2E-Targets und `make spec-abdeckung` erneut.
- **Lerneintrag, neuer Sensor:** Hält ein Eintrag etwas fest, das für O und N verschieden sein kann, belegt ein Fall das
  nur, wenn sich beide im Aufbau unterscheiden. `ProcessOriginalStateRecordingTest` „der Eintrag nennt jede Art von
  Eingabe und ergibt denselben Wert erneut“ trennt sie jetzt auch beim Regelergebnis. Dass allein der Kern Einträge
  bildet, hält `make process-proof-check` (K1).
- **Spec-Lücke, weiter offen:** `SPEC-457` Nr. 5 a) sagt nicht, was gilt, wenn eine Transaktion zuerst schreibt und
  danach einen Kandidaten auswertet (benannt in slice-639). Dieser Slice braucht die Reihenfolge nicht: E18 hält, dass
  alle Auswertungen vor der ersten Schreibung liegen. Als Nächstes betrifft sie slice-651, Zelle V11. Braucht ein Slice
  die andere Reihenfolge, entscheidet vorher der Architect.
- **Beobachtungs-Register:** Belege zu
  [Fall rot an anderer Stelle](../observations/BEO-ALL/fall-rot-an-anderer-stelle/evidence/slice-617.md) (V-2, zweiter
  Beleg),
  [Kern ohne neue Spalte](../observations/BEO-ALL/kern-ohne-neue-spalte-nach-dem-upgrade/evidence/slice-617.md) (zweiter
  Beleg),
  [tragende Stelle
  ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-617.md) (V-1),
  [Teil ohne Träger](../observations/BEO-ALL/benannt-statt-gebaut-ohne-traeger/evidence/slice-617.md) (V-3) und
  [Datei-Tabelle](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-617.md) (V-4).
- **Weitergegebene Teile**, neben der Tabelle in §1:

  | Teil | Träger |
  |---|---|
  | `result` in der erneuten Auswertung der Engine (V-3) | [slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md), Zelle R-1 |
  | Sollform in `tools/repo/process-proof/soll.tsv` für weitere Änderungen an Standwahl und Befehlsschritt; das Delta wird vor dem Fortschreiben gelesen | [slice-641](../open/slice-641-offene-positionen-auf-der-ereignisgrundlage.md), [slice-648](../open/slice-648-entzug-im-zweifel.md), [slice-651](../open/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md), je §3 |
  | Pseudonymisiertes Attribut mit abweichendem Wert auf O: bis dahin offen, die Instanz endet ohne Wirkung, auch bei einem Entzug | [slice-641](../open/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) |

- **Für den Betrieb:** Vor dem Upgrade sind alle Kerne anzuhalten. Ein älterer, der weiterarbeitet, hinterlässt bei
  einem Schritt ohne Wirkung keine Spur, und ein Entzug kann ausbleiben
  ([Anleitung](../../../referenzanwendung/registry-text-upgrade.md)).
- **Risiken aus §6:** eines eingetreten und übergeben, eines weiter offen, zwei entfallen; Begründung dort.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-process`,
`blf-engine` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-23 beim Anlegen und beim Start gegen das
[Register](../observations/README.md): `BEO-ALL/tragende-stelle-ohne-fall`, `BEO-ALL/dod-sagt-ungebautes-zu` und
`BEO-ALL/kern-ohne-neue-spalte-nach-dem-upgrade` (§6).

Alle berührten Sub-Areas GF.

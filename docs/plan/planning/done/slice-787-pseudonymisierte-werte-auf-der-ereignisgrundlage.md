# Slice slice-787: Pseudonymisierte Werte auf der Ereignisgrundlage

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
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Regeln, c)) ·
[ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) ·
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 a) (2) und (5) · `SPEC-238` Nr. 1 c) · `SPEC-241` Nr. 1 · `SPEC-242`
(`PSEUDO-E2E-024` (f)) · `SPEC-457` Nr. 5 und Nr. 6 h) — gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-787)

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Rechnet ein Prozess auf der Ereignisgrundlage O einen pseudonymisierten Wert aus gespeicherten Eingaben aus,
vergleicht er ihn wie einen geschriebenen. Fällt dabei die Schlüsselverwaltung aus, wartet der Schritt, statt zu
wählen.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-641-plan-review.md), F-1): aus
[slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md).
Allein diese Zellen brauchen den Vergleich aus
[slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md).

**Ist:** Der Vergleich verwendet die Gleichheitsformen aus der Suche. Für einen ausgerechneten Wert ohne
Tresoreintrag ist die Ungleichheit zu einem gespeicherten Token entscheidbar. Ein gespeicherter Klartext nach
dem Wechsel der Deklaration ergibt weiterhin `EVALUATION_ERROR`.

**Entscheidung des Architects** (Frage aus dem [Planreview](../../../reviews/2026-12-25-slice-787-plan-review.md), F-1;
der Text steht auf `main`): Die Engine erkennt einen ausgerechneten Wert an der Pflichtangabe
`evaluatedAttributes`, an `CandidateSubject` (`SPEC-457` Nr. 5 a)) und an `RecordedFieldInputs` (Nr. 6 h)), weil auch
ein gespeicherter Eintrag eine Position lesen kann, die O selbst ausgerechnet hat. `evaluateRecorded` ergibt den
Klartext, aus dem der Schreiber die Form bildete. Der Klartext bleibt im Speicher des Schritts. Die Formen liefert
`Pseudonymizer.equalityForms`, nicht `propose`: Dieses sperrt bei `TOKENIZED` die Siegelzeile und scheitert ohne
nutzbaren Schlüssel, obwohl nichts geschrieben wird.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Ausgänge bei offener Position —
  [slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md).
- Kein neuer Vergleich —
  [slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) bindet ihn auch
  an gespeicherte Eingaben.
- Keine berechneten Attribute auf O — [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md).
- Keine Wiederholungsregel bei Ausfall der Schlüsselverwaltung — sie steht seit
  [slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md); hier
  wird sie aus der Standwahl erreicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Vergleich auf O:** Ein auf O ausgerechneter Wert wird mit den Formen seines Klartexts verglichen, ohne
      Tresoreintrag; der Klartext einer gespeicherten Version nie (O2, O6, O14, O19 bis O23;
      A15 aus slice-780, falls slice-780 und slice-699 vorher in `done/` liegen).
- [x] **Ausfall:** Fallen die Formen aus, gibt es keine Wahl und keinen gezählten Versuch (O4).

### Abnahme- und Closure-Pflichten

- [ ] Der später integrierende Slice belegt den gemeinsamen Fall aus §3 und die Zusammenführung nach §4 in §7.
- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [x] `make gates` grün.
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
| `ProcessKernel.kt` (allein `StandwahlPorts` und `bind`), `ProcessStandwahl.kt`, `OpenRoutes.kt` in `blf-process` | update | Herkunft an O, N und dem vorigen N, Vergleich in `uncertainOnBypass` nur beim Schreiben auf das auslösende Objekt (O20) |
| `CandidateSubject` und `RecordedFieldInputs` in `blf-api`, `tools/repo/ports/signaturstand.txt` | update | Herkunft eines ausgerechneten Werts |
| `OriginalStateValues.kt`, `ProcessVersionHistory.kt`, `OriginalStateRecording.kt` in `blf-process` | update | Herkunft bis zum Kandidaten; Gleichheit in O20 und O23 nach `SPEC-401` Nr. 4 a) (2) und (8) |
| `ProcessStepEvaluation.kt`, `ProcessEqualityViews.kt`, `RecordedFieldForms.kt`, `Evaluator.kt` und der gemeinsame Vergleich in `ProtectedEquality.kt` aus [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) in `blf-engine`; bestehender Vertrag `QueryForms` für die Formen eines Klartexts | update / neu | Vergleich ohne gespeicherte Form |
| `PseudonymEqualityForms.kt`, `ReadableEqualityForms.kt`, `KeysWithinDeadline.kt` in `blf-security` | update | Der Regelvergleich befristet den Abruf von `keys` nach `SPEC-393` wie die Lesesicht der Policy, auch ohne Policy. |
| `Basiskomposition.kt` | update | `ruleForms` dient dem Regelvergleich, `forms` der Auswahl. Die private Bindung des Vergleichs bei Quellenführung liegt als Funktion außerhalb der Klasse (`MAX_LINES_PER_CLASS`). |
| Aufrufer der Pflichtangabe in Tests von `blf-engine`, `blf-process`, `blf-testing` und der Referenzanwendung | update | Gespeicherte Werte mit leerer Herkunftsmenge |
| `RecordedFieldEvaluationTest.kt`, `ProtectedCalculationTest.kt` (`blf-engine`), `ProcessEqualityTest.kt`, `ProcessPseudonymKernelWorld.kt`, `ProcessOriginalPseudonymTest.kt` (`blf-testing`) | update / neu | O2; O4, O6, O14, O19 bis O23 |
| `ProzessPseudonymDurchstichTest.kt`, `ProzessPseudonymFixture.kt` | update | O14 |
| `tools/repo/process-proof/soll.tsv`, `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Sollform, das Delta wird vor dem Fortschreiben gelesen; Matrix; Beschreibung der neuen Fälle; Stempel aus den Läufen |

**Abgleich vor dem Bau.** Der vorhandene Vertrag `QueryForms` bindet die Formen des Klartexts in derselben
Transaktion. Die Bindung in `StandwahlPorts` behält den Konstruktor mit drei Argumenten.
`ProtectedCalculationTest` bindet den Leser allein an gespeicherte Operanden. `StandwahlObservationTest`
verwendet den benannten Parameter für die historische Definition. Kein Fall fällt weg. Die Erwartung an das
ausgerechnete pseudonymisierte Feld in `RecordedFieldEvaluationTest` folgt Nr. 6 h). O19 prüft die Verweise des
verglichenen Attributs. Die Änderung der Notiz an der Identität schreibt deren Token in eine weitere Version.
O14 prüft die Auswahl auf O an der Verzweigung und am Befehl sowie das einmalige Ende der Zuweisung. O2 stellt
die Eingaben vor dem Wechsel der Deklaration am Versionsspeicher des Prozesskerns und an der Auswertung.

**Benannt statt gebaut.** Von den Grenz- und Negativfällen des Bezugs treffen Offenlegung und Ereignisinhalt
auf die Auswertung (O22), ein Ausfall vor der Wahl auf O4 und die Gleichheit über den Wechsel auf O6 und O20.
Nicht Teil der Zusage sind Zustellung, Broker, Aktivierung und Freigabe, andere Fristen als die für `keys`,
Mandantensperre, Löschung, Restore, Abfragen, externe Kennungen, Typregistrierung und Rückführung.
Die Wiederholung nach Absturz liegt außerhalb der Prüfung des Ausfalls beim Vergleich.

**Gemeinsame Datei mit slice-303.** In `ProcessStepEvaluation.kt` ändert slice-303 die Zulassung der
Regelwirkung im Zweig `Step.EvaluateRule` von `inputs` und die Behandlung des Treffers in `decided`.
Slice-303 bindet für R3a die zweite Pfadsicht in `inputs` und führt die Lesungen zusammen. Slice-787 liefert
die Herkunft der Eingaben und die Gleichheit in beiden Pfadsichten im lokalen `evaluate` sowie in
`evaluateRecorded`. Beide Änderungen am Konstruktor und an seiner Bindung in `Basiskomposition.kt` bleiben
erhalten: slice-303 übergibt die Ruhenssicht, slice-787 die Quelle für den Vergleich.
`ProcessCommandContext` in `Process.kt`, die Übernahme der Resultate am Befehl und das Audit gehören slice-303.
`CandidateSubject` in `ProcessCandidates.kt` und `RecordedFieldInputs` in `ProcessReadCauses.kt` gehören slice-787.
Dieser führt die Herkunft auch an den Aufrufstellen in `ProcessStandwahl.kt` nach. In `Basiskomposition.kt`
bindet slice-787 den Vergleich, slice-740 den Tresorlauf. `ProcessCommandStep.kt` bleibt bei slice-303.
Slice-787 bindet den Vergleich für `OriginalStateRecording` über `ProcessStandwahl`. Im gemeinsamen
Dateipfad `ProcessKernel.kt` ändert er allein `StandwahlPorts` und
dessen private Bindung am Dateiende. Den Schrittkern ändert allein slice-303. Für N und `previousN`
bleibt `evaluatedAttributes` leer, Eingaben über Pfade stammen aus dem gespeicherten Stand.

**Gemeinsamer Fall R3/O6** (Unit, beim später integrierenden Slice): Eine Regel `REQUEST_ACTION` vergleicht
ein auf O ausgerechnetes pseudonymisiertes Attribut mit dem eines Pfadziels. Auf O ist der Wert einmal gleich
und einmal verschieden, auf N jeweils umgekehrt. Bei Rückgriff auf O folgt `BRANCH` dessen Ergebnis.
Führt die Abweisung von N wegen eigenen Vorteils zum Wegwechsel, entsteht zunächst nur `PROCESS_STEP_SELECTION`.
Erst das Ereignis des folgenden wirksamen Befehls auf O nennt die `decisionId` des gewählten Resultats,
`matchedRuleIds` nur bei Treffer gefüllt, ohne Klartext oder Form. Bei Schlüsselausfall nach O4 keine Wahl,
kein gezählter Versuch und keine Wirkung eines vorbereiteten Befehls.
Zusätzlich erreicht der Vergleich nach O6 eine ruhende Beziehung. Das Ergebnis folgt R3a auch auf O.
Getrennte Gegenproben verwenden den Vergleich von N, das Resultat von N im Audit oder nur die erste Pfadsicht
oder behandeln den Ausfall als Ungleichheit.

**Matrix nach Klassen** (Nummern O2 bis O14 aus
[slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md); O
ist die Ereignisgrundlage, N der gesperrte Stand):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| O2 | Feld mit `eq` zwischen einer Position des auslösenden Objekts und derselben eines Pfadziels; ein neues Release deklariert das Attribut als pseudonymisiert, die gespeicherten Versionen tragen weiter gleichen Klartext | `EVALUATION_ERROR`, die Position ist offen | Unit | jeder Klartext erhält Formen und gilt als gleich |
| O4 | `keys` fällt aus, während O einen ausgerechneten `DETERMINISTIC`-Wert vergleicht; dasselbe mit `TOKENIZED` beim Suchen des Eintrags und bei verspäteter Rückgabe von `keys` im Selbstvergleich aus O19; danach behoben | keine Wahl, kein gezählter Versuch; danach wirkt der Schritt genau einmal | Unit | Position gilt als offen; Vergleich gilt als ungleich |
| O6 | Schritt 1 schreibt X aus S; O und N ergeben verschiedene Klartexte. Eine spätere Regel vergleicht X mit X eines Objekts M; auf O (a) `DETERMINISTIC`, M gleich, allein unter dem abgelösten Schlüssel, (b) verschieden, (c) `TOKENIZED`, M gleich, Eintrag vorhanden | (a) und (c) gleich, (b) ungleich; O folgt je dem Weg; weder Klartext noch Form in Eintrag, Audit und Log | Unit | Klartext gegen Form verglichen; allein die Form unter dem aktiven Schlüssel; O mit dem Wert von N |
| O14 | `PSEUDO-E2E-024` (f): Ein Prozess desselben Pakets weist U vorher die Rolle zu. Der Prozess setzt X (`TOKENIZED`) aus einer gewöhnlichen Position S und beendet danach eine Rolle von U, wenn `ne` zwischen X des Objekts und X eines Objekts M gilt; S trägt beim Ereignis einen Klartext ohne Tresoreintrag, U ändert S vor dem ersten Schritt auf den Klartext von M | nicht offen: auf O ungleich, die Rolle endet genau einmal; der Tresor führt keinen Eintrag zum Klartext der Ereignisversion. Die Folgeinstanz beendet keine zweite Rolle; `refCount` und Zahl der Einträge folgen allein der Schreibung von N | Unit, E2E | Wert ohne Eintrag gilt als nicht entscheidbar; das Auswerten legt einen Eintrag an |
| O19 | ausgerechneter `TOKENIZED`-Wert ohne Eintrag: `eq(X, X)`, `ne(X, X)`, `exists`, `isNull` | wahr, falsch, wahr, falsch | Unit | fehlende Form gilt als fehlender Wert; dieselbe Position ist nicht entscheidbar |
| O20 | wie O16 c) aus [slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) an einem pseudonymisierten Attribut: O erreicht den Schreibschritt nur bei einem der möglichen Werte und schriebe den Klartext, den X auf O schon trägt, einmal aus einer gespeicherten Form unter abgelöstem Schlüssel, einmal ausgerechnet; Gegenprobe: anderer Klartext | nicht offen, kein Entzug im Zweifel, Urheber beider Wege; Gegenprobe offen; ist der gemeinsame Schlüssel vernichtet, ist die Position offen | Unit | Klartext gegen Form gilt stets als verschieden; nicht entscheidbar gilt als gleich |
| O20 b | Der mögliche Schritt legt ein fremdes Objekt an oder setzt dessen gleichnamiges gewöhnliches Feld, mit festem oder auf O offenem Ziel. `keys` fällt aus. | Der Schritt wirkt am fremden Objekt. Bei fest fremdem Typ bleibt `originalState` auch bei offener Objektkennung unverändert. | Unit | Vergleich mit dem geschützten Feld des Auslösers hält fremde Schritte auf oder hinterlässt einen offenen Eintrag |
| O21 | Schritt 2 schreibt ein Feld, dessen Ausdruck X mit X eines Pfadziels vergleicht; X auf O stammt aus dem Eintrag von Schritt 1. Schritt 3 liest das Feld von Schritt 2 | `evaluateRecorded` vergleicht X über seine Formen; Schritt 3 trägt den Wert, den O beim Schreiben ergab | Unit | `evaluatedAttributes` allein an `CandidateSubject`: `EVALUATION_ERROR`, die Position gilt als offen |
| O22 | O6 und O19, danach Eintrag, Beobachtung, Ereignis, Fehlertext, Trace, Audit und Log durchsucht, auch nach einem gescheiterten Vergleich | kein Klartext, keine gespeicherte oder allein für den Vergleich ermittelte Form (O6 unter `mac-2`) | Unit | Klartext in Fehlertext, Ereignis oder Beobachtung |
| O23 | Der Befehl schreibt `s` aus einem `if` über eine direkt gelesene Angabe und einen Wert über eine Relation; U ändert die direkt gelesene Angabe; O ergibt den Klartext, den `s` in der Ereignisversion schon trägt, N einen anderen; danach wird das gelesene Objekt gelöscht | der Eintrag nennt die Ereignisversion; `s` bleibt auf O bekannt | Unit | ein gespeicherter Wert gilt stets als ungleich: Der Eintrag nennt die Eingaben, `s` ist offen |

In O23 ist `s` `DETERMINISTIC`.

Dazu A15 aus [slice-780](../open/slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md), falls slice-780 und
[slice-699](../in-progress/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md)
vorher in `done/` liegen.

Den vernichteten Schlüssel (früher O3) belegt
[slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md)
mit P9 (c), den Ausfall an gespeicherten
Eingaben mit P9 (d).

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-401` Nr. 4 a) (5) „Offen“: Schlüssel vernichtet; Ausfall an gespeicherten Eingaben | Ausnahme: [slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) (P9) |
| (5) „Offen“: inzwischen pseudonymisiert | O2 |
| (5): gleicher Wert auf beiden Wegen ist nicht offen | O20; übrige Attribute: Ausnahme, [slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) (O16) |
| (2) letzter Satz; `SPEC-238` Nr. 1 c) Satz 3 | O6, O14, O19 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Teil „pseudonymisiert“ | O2; vernichteter Schlüssel [slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) |
| `SPEC-241` Nr. 1: gespeicherte Versionen behalten nach dem Release den Klartext | O2 |
| `PSEUDO-E2E-024` (f) | O14; die übrigen Fälle: Ausnahme, [slice-650](../done/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md) und [slice-636](../done/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
| `SPEC-457` Nr. 5 a): `evaluatedAttributes`, jeder andere Klartext ohne Form | O6, O2 |
| `SPEC-457` Nr. 6 h): dasselbe an gespeicherten Eingaben, Ergebnis als Klartext | O21 |
| `SPEC-457` Nr. 5 a): Klartext allein im Speicher des Schritts | O22 |
| `SPEC-401` Nr. 4 a) (8) an (5) „Offen“ und an (2) | O20; O23 |
| DoD Vergleich auf O / Ausfall | O2, O6, O14, O19 bis O23, dazu A15 aus slice-780, falls slice-780 und slice-699 vorher in `done/` liegen / O4 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) und
[slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md)
liegen in `done/`. Abgesehen von der Ausnahme unten nennt kein Slice in `in-progress/`
in §3 `ProcessStepEvaluation.kt`, `OriginalStateValues.kt` oder `OriginalStateRecording.kt` (Ort:
die Pläne in `in-progress/`). Der Satz zu offenen Positionen steht auf `main`. Die Sätze
des Architects zu `SPEC-457` Nr. 5 a) und Nr. 6 h) und zu `SPEC-401` Nr. 4 a) (5) (Vergleich an einem
pseudonymisierten Attribut) stehen nach Freigabe durch den Nutzer seit dem 2026-12-25 auf `main`
([Review](../../../reviews/2026-12-25-spec-457-ausgerechneter-wert-review.md)). Das
[Planreview](../../../reviews/2026-12-25-slice-787-plan-review.md) ist eingearbeitet, und der Nutzer hat den Bau nach
Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-641 und slice-635.

**Ausnahme allein für slice-303 in `ProcessStepEvaluation.kt`.** Vor dem Start bestätigen das unabhängige
[Planreview](../../../reviews/2026-12-29-slice-303-787-planreview.md) und der Abgleich der laufenden Pläne und
Zweige samt Arbeitsbäumen die Aufteilung in §3. Bei weiteren Überschneidungen bleibt die betroffene Stelle
bis zur Klärung beim ersten Lauf. Jeder Slice hat einen eigenen Zweig und Arbeitsbaum.

**Zusammenführung.** Wer später integriert, übernimmt zuvor `main`, verbindet die Änderungen aus §3
und prüft die Bindung der Standwahl zusammen mit dem Audit der Wahl.
Er belegt dort R1 bis R3a, D1 bis D4, O2, O4, O6, O14 und O19 bis O23 samt gemeinsamem Fall und Gegenproben.
Die Bindung des Tresorlaufs und die Weitergabe der Unterbrechung aus slice-740 bleiben erhalten.
Slice-787 verwendet `PseudonymEqualityForms.ruleForms` und lässt den Schreibpfad des Tresorlaufs unverändert.
Signaturstand und Matrix aus dem gemeinsamen Stand erzeugen, die JVM-Formen für beide JDKs vor der Übernahme
gegen die Änderungen prüfen, auch nach Integration von slice-448 und slice-740.
Sensorbeschreibungen zusammenführen, Stempel allein durch die Läufe erzeugen. Review und Verifikation prüfen die
Zusammenführung vor dem Merge. §7 nennt den Stand und die Ergebnisse einschließlich Gates und E2E-Abschlussläufen.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor `wave-004-kern` schließt, damit vor dem ersten Release.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): O14 geht als eigener Slice direkt danach.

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

- **Weiter offen.** Die Standwahl liest Formen je verglichenem Wert. Wie viel Zeit das bei vielen
  gespeicherten Eingaben kostet, bleibt
  [ungemessen](../observations/BEO-ALL/aufwand-der-formen-je-wert-ungemessen/evidence/slice-787.md).

## 7. Closure-Notiz

**Ergebnis am 30.12.2026.** Auf der Ereignisgrundlage O unterscheidet `evaluatedAttributes` an
`CandidateSubject` und `RecordedFieldInputs` die errechneten Werte von gespeichertem Klartext.
O2 weist gespeicherten Klartext am geschützten Feld ab. O6 vergleicht auch zwei Schreibweisen desselben
Werts über einen Schlüsselwechsel. O19 erkennt einen errechneten Wert ohne Tresoreintrag als vorhanden und
sich selbst gleich. O21 erhält die Herkunft bei erneuter Auswertung. O20 und O23 belegen die Wahl zwischen
Version, gespeicherten Eingaben und offener Position. O4 wartet bei Ausfall der Formen oder verspäteter
Schlüsselliste ohne Wahl und ohne gezählten Versuch. Nach Freigabe endet die Rolle einmal. Das bestätigt
die [Validierung](../../../reviews/2026-12-30-slice-787-validierung.md) für den Bedarf des Betriebs.
O14 belegt den Entzug trotz nachträglich angeglichener Karte und den unveränderten Tresor beim Vergleich.

**Befunde.** Die [Nachschau](../../../reviews/2026-12-30-slice-787-nachschau.md) bestätigt die
[Korrekturen](../../../reviews/2026-12-30-slice-787-korrekturen.md) zu F-1 bis F-3 des
[Reviews](../../../reviews/2026-12-30-slice-787-review.md). Die Frist für `keys` gilt auch ohne Policy.
O20 b schließt den Vergleich für ein fremdes Schreibziel aus. O22 prüft auch die allein zur Suche
ermittelten Formen. Die [Verifikation](../../../reviews/2026-12-30-slice-787-verifikation.md)
ordnet die Fälle und Mutationen den Lieferpunkten zu. Die
[Nachverifikation](../../../reviews/2026-12-30-slice-787-nachverifikation.md) schließt V-1 zu O19 nach
[getrennten Gegenproben](../../../reviews/2026-12-30-slice-787-gegenproben.md) und bestätigt beide Lieferpunkte.

**Lerneintrag für den Steering Loop.** Bei einer Folge von Operatoren muss jede Mutation die Prüfung des
betroffenen Operators erreichen. O19 brach beim Selbstvergleich schon an `eq` ab. Erst der getrennte
Ersatz des errechneten Werts durch `null` für `exists` und für `isNull` zeigt am jeweiligen Operator
`RUNNING` statt `COMPLETED`. Das Protokoll nennt den Operator, an dem die Prüfung scheitert.

**Zusammenführung und Pflichten.** Der [Abgleich](../../../reviews/2026-12-30-slice-787-zusammenfuehrung.md)
mit den Slices 448, 740 und 788 bestätigt am Hauptkonstruktor die Übergabe desselben Tresors an den
Vergleich und den Tresorlauf sowie die Weitergabe der Unterbrechung. Der Regelvergleich nutzt `ruleForms`,
die Auswahl `forms`. Der gemeinsame Fall R3/O6 und die Gegenproben zur Standwahl mit Audit sind gemäß
§4 beim später integrierenden [slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md)
§§3 und 4 fällig. A15 liegt bei [slice-780](../open/slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md).
Weder dieser Slice noch
[slice-699](../in-progress/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md)
ist abgeschlossen.

**Register.** Die [Welle](../wave-004-kern.md) prüft die drei Paarungen und wägt T3 nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) erneut ab. Die beiden ersten Klassen der
Liste erreichen mit diesem Slice je drei Belege für den Steering Loop.

- [Zieltyp und Kennung](../observations/BEO-ALL/schluessel-ohne-dimension-des-datenmodells/evidence/slice-787.md)
- [Länge der Sensorzelle](../observations/BEO-ALL/sensorzelle-nach-merge-zu-lang/evidence/slice-787.md)
- [Frist des Schlüsselabrufs](../observations/BEO-ALL/frist-deckt-nur-einen-teil-des-weges/evidence/slice-787.md)
- [Ermittelte Suchformen](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-787.md)
- [Erreichter Operator](../observations/BEO-ALL/fall-rot-an-anderer-stelle/evidence/slice-787.md)
- [Leseaufwand](../observations/BEO-ALL/aufwand-der-formen-je-wert-ungemessen/evidence/slice-787.md)
- [Laufdauer](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-787.md)

**Prüfläufe.** Der Zusatzlauf von `make e2e-embedded` vor dem Review auf `d37eb7fc8` und die Wiederholung
vor der Nachschau auf `a5b19b607` bestanden mit jeweils 419 Fällen und Exit 0. Auf `2a2c96fb6` endete
`make -k docs-check-host test contract-test integration-test spec-abdeckung port-signaturen-check gates`
mit Exit 0. Beide JDKs bestätigten 3958 Formen und je zehn Fälle in `ProcessOriginalPseudonymTest`.
626 Vertragsfälle bestanden. Die [Matrix](../../../developer/spec-abdeckung.md) in `75016b1aa`
nennt 4761 Fälle mit Kennung, 576 Festlegungen ohne Nachweis und keinen Befund.

### E2E-Läufe der Closure

| Target | Stand | Exit | Bestanden | Wartezeit ab Anfrage | Laufzeit | RAM samt Diensten |
|---|---|---|---|---|---|---|
| `make keycloak-e2e-embedded` | `75016b1aa` | 0 | 15 von 15 | 0,154 s | 191 s | 6,5 GiB |
| `make e2e-embedded` | `75016b1aa` | 0 | 434 von 434 | 0,232 s | 1685 s | 6 GiB |

Die Läufe starteten nacheinander um 06:07:48 und 06:11:00 MEZ. Der Rechner hatte 20 logische CPUs und
nach 2 GiB Reserve 31.215.067.136 Byte gemeinsames RAM-Budget. Je Scope galten 300 % CPU und 3 GiB RAM,
für PostgreSQL 200 % und 1 GiB, je Archiv 100 % und 512 MiB, für Keycloak 200 % und 1,5 GiB.
CPU-Zeit und Drosselung im Scope betrugen 158,13 s und 5,29 s bei Keycloak, 689,43 s und 4,20 s bei
Embedded. Die Läufe trennten Arbeitsbäume, Gradle-Ablagen, Compose-Projekte und Berichte gemäß
[ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

Bei beiden Starts lief `make e2e-embedded` für slice-636. Bei Keycloak lief zusätzlich
`make -k test contract-test integration-test spec-abdeckung gates` für slice-795. Bei Embedded liefen
für slice-303 die Probe `make test` und der gemeinsame Aufruf von `make port-signaturen-schreiben`,
`make port-signaturen-check test process-proof-check contract-test spec-abdeckung` und
`make integration-test docs-check-host solid-check`. Auch die Gates von slice-636 und slice-795 liefen
zeitweise parallel zum Embedded-Lauf.

Der nachfolgende Merge von `170e47c9a` in `96c557546` änderte gegenüber `75016b1aa` ausschließlich
Markdown unter `docs/`. Damit gilt die Ausnahme in `SPEC-542` Anm. 10 Nr. 6 b). Auf `96c557546` endete
`make docs-check-host integration-test stempel-check gates` mit Exit 0. Die Stempel von Archiv,
PostgreSQL, Keycloak und beiden Generatoren sind gültig.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-engine`,
`blf-process`, `blf-security` und die Bindung in der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start am 2026-12-29 gegen das
[Register](../observations/README.md) wiederholt: `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.

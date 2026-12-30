# Slice slice-303: Entscheidungswirkungen an die produktive Laufzeit anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
· [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
[LH-QA-11](../../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) ·
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) · [ADR-0021](../../adr/0021-workflow-engine.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** `SPEC-043` · `SPEC-123` („Ausgewertete Regeln“) · `SPEC-340` Nr. 3 d) (3) ·
`SPEC-401` Nr. 3 und 4 · `SPEC-456` · `SPEC-461` Nr. 1, 4 und
5 · `SPEC-462` Nr. 3 · `SPEC-466` (`REG-E2E-013`) · `SPEC-457` Nr. 1, 5 und 6 · `SPEC-491` Nr. 2.
Die Spezifikation bleibt unverändert.

**Verantwortlich:** Codex (slice-303, Zusammenführung und Abschluss auf slice-303checks)

**Autor:** Codex (Planner). **Datum:** 2026-12-09; fortgeschrieben 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prozess wertet mit `EVALUATE_RULE` auch eine Regel `REQUEST_ACTION` aus und verzweigt danach. Das
Audit jedes Befehls, den ein Prozess ausführt, nennt die Regeln, die er davor ausgewertet hat, mit ihrer
`decisionId`.

**Ist:** `RulePackageReader.rule` liest `REQUEST_ACTION` und `ProcessStepEvaluation.inputs` wertet die Regel aus.
`commandContext` in `ProcessKernel.kt` bildet die Einträge für `evaluations` aus den Resultaten des gewählten
Wegs. `ProcessCommandChecks` und `AssignmentGate` übernehmen sie ins Audit.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-303-plan-review.md), F-2): Die Stände
der Vorschau und das Modell an `END_ASSIGNMENT` trägt
[slice-789](../in-progress/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md).

**Entscheidung des Architects** (Frage 1; `SPEC-401` Nr. 3 a), `SPEC-123` a)): `ProcessCommandContext` trägt
`evaluations[]` ohne Vorgabewert. Es zählen die Resultate, die für den Befehl gelten, also nicht die eines verlassenen
Wegs oder des verworfenen Kandidaten. Ein im Zweifel festgehaltenes Resultat ergibt einen Eintrag ohne `decisionId` und
ohne Treffer.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine `effects` und kein Decision Trace nach außen —
  [slice-304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md); der Prozess hält allein Treffer und
  `decisionId`.
- Keine Stände der Vorschau und kein Modell an `END_ASSIGNMENT` —
  [slice-789](../in-progress/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md);
  dafür ändern sich zwei Port-Verträge.
- Keine Validierungen — [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) und
  [slice-696](../done/slice-696-validierungen-am-prozessbefehl-auswerten.md) haben sie gebaut.
- Den mittelbaren Pfad über ein berechnetes Attribut prüft
  [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) mit der Neuberechnung auf O.
  R3a trägt die unmittelbaren Pfade.
- Keine Prozessausdrücke mit `result` — [slice-312](../in-progress/slice-312-produktive-prozessausdruecke-anbinden.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Wirkung:** Eine Regel `REQUEST_ACTION` ist im Paket zulässig und im Schritt auswertbar; sie schreibt nichts.
- [x] **Audit:** Jedes Ereignis eines Prozessbefehls nennt die vorher ausgeführten `EVALUATE_RULE` der Instanz.

### Abnahme- und Closure-Pflichten

- [x] Der später integrierende Slice belegt den gemeinsamen Fall aus §3 und die Zusammenführung nach §4 in §7.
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
- [x] Der Implementer belegt wegen der Verdrahtung vor dem Review zusätzlich `make e2e-embedded` mit Exit und
      Commit. Die Abschlussläufe bleiben geschuldet.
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
| `Basiskomposition.kt`, `ProcessStepEvaluation.kt`, `RelationExpressionReads.kt`, `ValidationReads.kt` | Bindung und Auswertung, Pfadlesung prüfen | R3a mit `identity?.dormancy` für unmittelbar gelesene Beziehungen; beide Lesungen berücksichtigen, Grenzen je Durchlauf |
| `RulePackage.kt` (`blf-model`), `RuleChecker.kt` (`blf-rules`), `ProcessStepEvaluation.kt` (`blf-engine`) | update | R1 bis R3 |
| `Process.kt` (`blf-api`), `tools/repo/ports/signaturstand.txt` | update | Feld an `ProcessCommandContext`, ohne Vorgabewert; dazu die Testdateien, die ihn bilden |
| `ProcessKernel.kt`, `ProcessCommandStep.kt` (`blf-process`) | update | Einträge aus den Resultaten der Instanz bzw. des Kandidaten |
| `ProcessCommandChecks.kt`, `EvaluatedStands.kt` (`blf-engine`), `AssignmentGate.kt` (`open-iam-access`) | update | Einträge in jedes Ereignis |
| `RequestedActionTest`, `ProcessStepReadCausesTest`, `ProcessRuleAuditTest`, `ProcessValidationKernelWorld` | update / neu | R1 bis R3b und D1 bis D3 im Kern |
| `ProcessCommandAuditTest`, `ProcessValidationFixture`, `ObjectProcessRelationCommandsTest`, `AssignmentGateTest`, `ProcessCommandStepTest`, `ProcessUndeterminedAttributeTest` | update / neu | D1 bis D3 an Handlern und Kontext, auch eine Neuauswertung bei unbestimmtem Attribut und getrennt ein vorgegebenes Resultat ohne Entscheidung |
| `ProcessOriginalPseudonymTest`, `ProcessPseudonymKernelWorld` | update | R3/O6 mit Schlüsselwechsel, Schlüsselausfall, ruhender Beziehung und Entscheidung auf O im Audit |
| `ValidierungDurchstichTest` | update | R3 und D4 in der Referenzanwendung |
| `docs/user/regelpakete.md`, `docs/user/betrieb-audit.md` | update | `REQUEST_ACTION`; was `evaluations` bei einem Prozess nennt |
| `tools/repo/process-proof/soll.tsv`, `AuthorityRules.java`, `harness/sensors/`, `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Sollform, Beschreibung der neuen Fälle, Matrix, Stempel |

**Abgleich vor dem Bau am 2026-12-29.** Gelesen wurden auch `SPEC-238` Nr. 1, `SPEC-402` Nr. 7,
`SPEC-463` und die Grenzen von slice-302, slice-566, slice-635 und slice-696. R1 läuft über die Übergabe an
den Katalog, ebenso R2 für Validierung und Berechnung. Für den abweichenden Typ prüft R2 die gelesene Regel
mit `RuleChecker.check` gegen die beiden Typen. R3 und D1 bis D3 teilen die Prozessumgebung in
`blf-testing`. Die Handler halten D1 und D2 auch einzeln. Die Auswertung schreibt keine Fachdaten.
Bei der Übernahme in die Instanz ändern sich Schritt und Resultate.
Für den Befehl ohne Standwahl liefert `ProcessStandwahl.taken` den durchlaufenen Weg, bei der Wahl
`CheckedProcessCandidate.results` die Resultate des Kandidaten. `EvaluatedStands.entries` ordnet die Einträge
mit Modell und Validierungen auch bei einer Abweisung. `ObjectRejectionTarget.of` übernimmt sie schon.
D2 prüft Abweisungen im Kern mit dem Auslöser `RELATION` ohne Standwahl und an den Handlern mit
vorgegebenen Kontexten. D3 prüft die neuen Kennungen bei Wirkung. `ProcessCommandStep.prepare` übergibt
dem Handler auch vor einer Abweisung die Resultate des gewählten Kandidaten.
Der Prozess übernimmt die neuen Resultate in diesem Fall nicht. Die Ansicht nach `SPEC-491` Nr. 2 enthält
keine Regelergebnisse.

**JVM-Form.** Die Kontextbildung erhält `ContinueProcess` direkt. Der Zugang zu `insertInstance` für
den Befehlsschritt ist in beiden JDKs `ProcessKernel$commands$3`. `AuthorityRules` verlangt genau diese
Kante genau einmal. `missingProvisioning` steht bei `requireProvisioningStart` außerhalb der Klasse,
damit die Bindung der zweiten Sicht in `Basiskomposition` die Klassengrenze einhält.

**Benannt statt gebaut.** D4 belegt für
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
den früheren Paketstand im Audit nach abgeschlossener Auswertung. Der Fall trägt die Anforderung ohne
Kriterium. Außerhalb von D4 liegen der Wechsel während einer laufenden Auswertung, Entzug
und Zurückschreiben trotz Validierung, das Verbot berechneter Attribute in Validierungen oder von Kundencode
und Adapterlogik. Von
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
stehen API-Kompatibilität, unzulässige Abhängigkeiten, Initialisierung und Restore außerhalb der Lieferpunkte.
Der geänderte Kontext ist der interne Handlervertrag nach `SPEC-401` Nr. 3 b).

**Gemeinsame Datei mit slice-787.** In `ProcessStepEvaluation.kt` ändert slice-303 die Zulassung der
Regelwirkung im Zweig `Step.EvaluateRule` von `inputs` und die Behandlung des Treffers in `decided`.
Slice-303 bindet für R3a die zweite Pfadsicht in `inputs` und führt die Lesungen zusammen. Jede
Auswertung der Bedingung erhält ihr eigenes Budget nach `SPEC-043`. Die Felder eines Befehls teilen
weiterhin ein Budget nach `SPEC-460` Nr. 11. Slice-787 liefert
die Herkunft der Eingaben und die Gleichheit in beiden Pfadsichten im lokalen `evaluate` sowie in
`evaluateRecorded`. Beide Änderungen am Konstruktor und an seiner Bindung in `Basiskomposition.kt` bleiben
erhalten: slice-303 übergibt die Ruhenssicht, slice-787 die Quelle für den Vergleich.
`ProcessCommandContext` in `Process.kt`, die Übernahme der Resultate am Befehl und das Audit gehören slice-303.
`CandidateSubject` in `ProcessCandidates.kt` und `RecordedFieldInputs` in `ProcessReadCauses.kt` gehören slice-787.
Dieser führt die Herkunft auch an den Aufrufstellen in `ProcessStandwahl.kt` nach. In `Basiskomposition.kt`
bindet slice-787 den Vergleich, slice-740 den Tresorlauf. `ProcessCommandStep.kt` bleibt bei slice-303.
In `ProcessKernel.kt` ändert slice-303 allein die Kontextbildung. `StandwahlPorts` und die private Funktion
`bind` am Dateiende gehören slice-787.
Slice-787 bindet den Vergleich für `OriginalStateRecording` über `ProcessStandwahl`. Für N und `previousN`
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

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| R3a | `REQUEST_ACTION` erreicht eine ruhende Beziehung. Die Bedingung trifft mit und ohne die ruhende Beziehung zu, allein in einer der beiden Sichten oder in keiner. | Treffer allein bei Zustimmung beider Sichten | Unit | die Auswertung einer Sicht genügt |
| R3b | Beide Sichten der Aktion am Objekt und am Kandidaten erreichen zusammen mehr Schritte, Eingabebytes oder Laufzeit als erlaubt, jede für sich hält die Grenze ein. Eine Sicht überschreitet die Schrittgrenze. | Beide Sichten dürfen ihre Grenze ausschöpfen. Überschreitet eine sie, scheitert die Auswertung mit `maxSteps`. Die Felder eines Befehls teilen sich die Grenze. | Unit | gemeinsames Budget der Sichten, neues Budget je Feld |
| R1 | Paket mit `REQUEST_ACTION`: gültig, mit und ohne `when`; `action` mit 1 und 64 Zeichen, fehlend, leer, mit 65 Zeichen, mit unzulässigem Zeichen; Feld `decision` daneben; `when` nicht `BOOLEAN`; `when` mit unzulässig verwendetem pseudonymisiertem Attribut | gültig gelesen; sonst `RULE_PACKAGE_REJECTED` mit Regel und Feldpfad | Unit | Form ungeprüft; `when` ohne Typprüfung |
| R2 | `EVALUATE_RULE` nennt `REQUEST_ACTION`; nennt `REJECT` bzw. `SET_CALCULATED_ATTRIBUTE`; Regel eines anderen Typs | zulässig; je `PROCESS_DEFINITION_INVALID` | Unit | jede Wirkung zulässig |
| R3 | `REQUEST_ACTION` mit `when` wahr, falsch, ohne Wert, ohne `when`; danach `BRANCH` | trifft zu, nicht, nicht, zu; der Weg folgt; `decisionId` an der Instanz; keine Version, keine Zeile der Outbox, kein Auftrag, kein Audit aus der Auswertung | Unit, E2E | fehlender Wert trifft zu; Auswertung erzeugt eine Wirkung |
| D1 | zwei `EVALUATE_RULE`, eine zutreffend, danach je Befehlsart mit gebautem Handler: Objekt, Relation, `REPLACE_RELATION`, `ASSIGN_ROLE`, `END_ASSIGNMENT`; ein dritter Regelschritt hinter dem Befehl, ein vierter auf dem nicht genommenen Zweig | zwei Einträge mit Paket, Version und eigener `decisionId`; `matchedRuleIds` nennt die zutreffende, sonst leer; dritter und vierter fehlen; untereinander in der Reihenfolge der Schritte, im Ereignis nach `SPEC-123` | Unit | nur der letzte Schritt; nur zutreffende; Rollenbefehle ohne Einträge |
| D2 | derselbe Befehl wird abgewiesen: Validierung, eigener Vorteil, Wächter mit eigener Aktion. Je zwei Aufrufe am Handler. Im Kern zwei Versuche bei Validierung, bei eigenem Vorteil sofort `FAILED` nach `SPEC-401` Nr. 3 e) (3) | jedes Ereignis `REJECTED` nennt dieselben Einträge | Unit | Einträge allein bei `EXECUTED` |
| D3 | N wirkt, Rückgriff auf O auch bei unbestimmtem Attribut auf N, Befehl nach Wegwechsel. Getrennt davon ein vorgegebenes Resultat ohne Entscheidung am Eingang von `commandContext` | beim Entzug die neu ausgewertete Entscheidung von O am Handler und an der Instanz. Beim vorgegebenen Resultat fehlt `decisionId` und `matchedRuleIds` bleibt leer | Unit | früheres Resultat statt neuer Auswertung, Resultate von N nach dem Rückgriff, Resultat ohne Entscheidung als Treffer genannt |
| D4 | `REG-E2E-013`, Prozessteil: Befehl nach `EVALUATE_RULE` unter zwei Validierungspaketen und einem Modell; nach Abschluss der Auswertung ein neuer Stand des Prozesspakets | das Ereignis nennt alle Stände und die `decisionId`; das frühere nennt weiter den früheren Stand; kein Attributwert | E2E | `evaluations` ohne den Regelschritt; Stand zur Lesezeit bestimmt |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-340` Nr. 3 d) (3) bei `REQUEST_ACTION` im Prozess | R3a |
| `SPEC-340` Nr. 3 d) letzter Absatz, `SPEC-043` a) bis d) im Prozess | R3b für Schritte, Eingabebytes und Zeit mit Testuhr |
| `SPEC-461` Nr. 1 und 4 zu `REQUEST_ACTION` | R1, R3; zu `DECIDE` gebaut |
| `SPEC-461` Nr. 5: `effects` | Ausnahme: [slice-304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) |
| `SPEC-462` Nr. 3 Satz 1 bis 3 | R2, R3 |
| `SPEC-123` „Ausgewertete Regeln“ a), `SPEC-401` Nr. 3 a): `evaluations` | D1 bis D3. Ausnahme bei offener Position auf O: den Entzug im Zweifel baut [slice-648](../in-progress/slice-648-entzug-im-zweifel.md), das Resultat bei unbestimmter Lesung auf N und die neue Wahl am Befehl [slice-790](../open/slice-790-entzug-im-zweifel-neben-einem-unbestimmten-attribut.md) Z11. |
| `SPEC-462` Nr. 5 g): dieselben Einträge an jedem Befehl einer Activity | Ausnahme: [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) (V7); liegt er vorher auf `main`, trägt dieser Slice die Zelle |
| `REQUEST_ASSIGNMENT` | Ausnahme: [slice-616](../open/slice-616-prozessbefehl-request-assignment-bauen.md), der seinen Handler baut |
| ebenda: Bestimmung vor dem Schreiben; Modell an `END_ASSIGNMENT` | Ausnahme: [slice-789](../in-progress/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md) |
| ebenda: Funktionstrennungsregeln | Ausnahme: [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) |
| ebenda b), c) | D1, D2 |
| `REG-E2E-013` | Prozessteil D4; Objektteil gebaut (`ValidierungDurchstichTest`) |
| DoD Wirkung / Audit | R1 bis R3b / D1 bis D4 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) und
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) liegen in `done/`.
[slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md),
[slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) und
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) liegen auf
`main`. Der Satz zu `evaluations` steht seit dem 2026-12-25 auf
`main`. Abgesehen von der Ausnahme unten nennt kein Slice in `in-progress/`
in §3 `ProcessStepEvaluation.kt`, `ProcessCommandStep.kt` oder `ProcessKernel.kt` (Ort: die Pläne in
`in-progress/`).
[slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) und
[slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md)
sind keine Vorgänger: Wer von den dreien
später kommt, gleicht `RuleChecker.kt` und `ProcessStepEvaluation.kt` ab. Das
[Planreview](../../../reviews/2026-12-25-slice-303-plan-review.md) ist eingearbeitet, und der Nutzer hat den Bau nach
Angabe des Koordinators am 2026-12-25 freigegeben.

**Ausnahme allein für slice-787 in `ProcessStepEvaluation.kt`.** Vor dem Start bestätigen das unabhängige
[Planreview](../../../reviews/2026-12-29-slice-303-787-planreview.md) und der Abgleich der laufenden Pläne und
Zweige samt Arbeitsbäumen die Aufteilung in §3. Bei weiteren Überschneidungen bleibt die betroffene Stelle
bis zur Klärung beim ersten Lauf. Jeder Slice hat einen eigenen Zweig und Arbeitsbaum.

**Zusammenführung.** Wer später integriert, übernimmt zuvor `main`, verbindet die Änderungen aus §3
und belegt dort R1 bis R3b, D1 bis D4, O2, O4, O6, O14 und O19 bis O23 samt gemeinsamem Fall und Gegenproben.
Die Bindung des Tresorlaufs und die Weitergabe der Unterbrechung aus slice-740 bleiben erhalten.
Für den Regelvergleich bindet die Basiskomposition `PseudonymEqualityForms.ruleForms` ein. Die Suche
verwendet `PseudonymEqualityForms.forms`. Der Schreibpfad des Tresorlaufs bleibt erhalten.
Signaturstand und Matrix aus dem gemeinsamen Stand erzeugen, die JVM-Formen für beide JDKs vor der Übernahme
gegen die Änderungen prüfen, auch nach Integration von slice-448 und slice-740.
Sensorbeschreibungen zusammenführen, Stempel allein durch die Läufe erzeugen. Review und Verifikation prüfen die
Zusammenführung vor dem Merge. §7 nennt den Stand und die Ergebnisse einschließlich Gates und E2E-Abschlussläufen.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) beginnt.

**Berührung:** [slice-312](../in-progress/slice-312-produktive-prozessausdruecke-anbinden.md)
ändert `RulePackage.kt`, `RuleChecker.kt`
und `ProcessStepEvaluation.kt` ebenso; er ist weder Vorgänger noch Nachfolger und läuft nicht daneben.
[slice-789](../in-progress/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md)
ist ebenso kein Nachfolger: Wer als
Zweiter auf `main` geht, führt in `AssignmentGate.kt` die Einträge des Kontexts und des Wächters zusammen, geordnet nach
`SPEC-123`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Das Audit (D1 bis D4) geht als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Die Resultate des gewählten Kandidaten sind beim Befehl nicht verfügbar; der
  Architect entscheidet.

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

- `evaluations` wächst mit der Zahl der `EVALUATE_RULE` einer Instanz und vergrößert jedes Ereignis — **Ausgang:**
  weiter offen. Die
  [Beobachtung](../observations/BEO-ALL/umfang-der-regelauswertungen-im-audit-ungemessen/evidence/slice-303.md)
  erfasst die ungemessene Größe bei langen Folgen von Regeln und Befehlen.

## 7. Closure-Notiz

**Ergebnis am 30.12.2026.** R1 bis R3b belegen die Paketprüfung und die Verzweigung nach
`REQUEST_ACTION`. Die Auswertung selbst schreibt keine Fachdaten. Bei einer unmittelbar gelesenen
ruhenden Beziehung müssen beide Sichten der Aktion zustimmen. D1 bis D4 belegen die Einträge des
gewählten Wegs auch bei Abweisung. Das Ereignis nennt für jede Auswertung mit Entscheidung deren
`decisionId`, die Regel nur bei einem Treffer. Die [Validierung](../../../reviews/2026-12-30-slice-303-validierung.md)
bestätigt den Nutzen für den Betrieb. Nach dem Wechsel des Pakets lässt sich am früheren Ereignis
weiterhin die damals gültige Version ablesen. Ein Wechsel während der Auswertung liegt außerhalb von D4.

**Belege.** Die [Übergabe](../../../reviews/2026-12-30-slice-303-uebergabe.md) ordnet die Gegenproben
den Fällen zu. Die [Nachschau](../../../reviews/2026-12-30-slice-303-nachschau.md) bestätigt die
[Korrekturen](../../../reviews/2026-12-30-slice-303-korrekturen.md) zu F-1 bis F-4 aus dem
[Review](../../../reviews/2026-12-30-slice-303-review.md). Die Anleitungen nennen das Audit als Quelle.
D3 trennt die Bildung des Kontexts aus einem vorgegebenen Resultat von der erneuten Wahl auf O.
Die [Verifikation](../../../reviews/2026-12-30-slice-303-verifikation.md) fand ein geteiltes Budget
und Abweichungen zwischen §3 und den Aufrufwegen von R2 und D2. Die
[Nachverifikation](../../../reviews/2026-12-30-slice-303-nachverifikation.md) bestätigt nach den
[Gegenproben](../../../reviews/2026-12-30-slice-303-gegenproben.md) die Korrekturen zu V-1 und V-2.

**Lerneintrag für den Steering Loop.** Bei zwei Auswertungen auf demselben Lesestand muss der Fall
auch die Grenze je Durchlauf prüfen. In R3b verbrauchen die beiden Sichten drei und zwei Schritte
bei einer Grenze von drei. Jede Sicht darf sie ausschöpfen. Das gemeinsame Budget scheiterte erst
in der zweiten Sicht. Dieselbe Probe trifft Eingabebytes und Zeit am Objekt und am Kandidaten.
Umgekehrt müssen die Felder eines Befehls zusammen in die Grenze passen. Die Gegenprobe mit einem
Budget je Feld lässt 25 Byte bei einer Grenze von 24 durch.

**Zusammenführung mit [slice-787](../done/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md).**
[Review](../../../reviews/2026-12-30-slice-303-merge-review.md),
[Nachschau](../../../reviews/2026-12-30-slice-303-merge-nachschau.md) und
[Verifikation](../../../reviews/2026-12-30-slice-303-merge-verifikation.md) bestätigen gemeinsam
R1 bis R3b, D1 bis D4, O2, O4, O6, O14 und O19 bis O23. Der Vergleich nutzt `ruleForms`, die Suche
`forms`. Die Bindung des Tresorlaufs, sein Schreibpfad und die Weitergabe der Unterbrechung bleiben erhalten.
Der [Abgleich](../../../reviews/2026-12-30-slice-303-zusammenfuehrung.md) belegt Signaturen, Sensoren,
Konstruktorform und die Gegenproben. In `ProcessOriginalPseudonymTest` bestanden auf beiden JDKs elf Fälle.

**Gemeinsamer Fall R3/O6.** Die Wahl folgt dem Vergleich auf O auch bei Schlüsselwechsel und zwei
Schreibweisen desselben Werts. Beim Wegwechsel steht zunächst nur `PROCESS_STEP_SELECTION` im Audit.
Der nächste wirksame Befehl nennt die Entscheidung von O. Bei ruhender Beziehung fehlt der Treffer
in der zweiten Sicht. Beim Schlüsselausfall wartet der Prozess ohne Wahl und ohne gezählten Versuch.
Die getrennten Eingriffe am Vergleichswert, am Resultat des Befehls, an der zweiten Sicht und am
Fehlerausgang machten jeweils diesen Fall rot.

**Register.** [wave-004-kern](../wave-004-kern.md) prüft die drei Paarungen und wägt T3 nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) erneut ab. Die beiden Abschlussläufe
dauerten zusammen 1818 Sekunden. Die Klasse zur abweichenden Falltabelle erreicht mit R2 und D2
den dritten Beleg für den Steering Loop der Welle.

- [Anforderungsbezug](../observations/BEO-ALL/neuer-fall-ohne-tag/evidence/slice-303.md)
- [Paketwechsel](../observations/BEO-ALL/kriteriums-tag-an-einem-baustein-fall/evidence/slice-303.md)
- [Aussage des KDoc](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-303.md)
- [Instanzansicht](../observations/BEO-ALL/anleitung-verweist-auf-nicht-sichtbare-daten/evidence/slice-303.md)
- [Vorbedingung des Entzugs](../observations/BEO-ALL/pflichtfall-aufbau-nicht-herstellbar/evidence/slice-303.md)
- [Budget je Sicht](../observations/BEO-ALL/budget-ueber-mehrere-durchlaeufe-geteilt/evidence/slice-303.md)
- [Aufrufwege von R2 und D2](../observations/BEO-ALL/falltabelle-beschreibt-anderen-ablauf/evidence/slice-303.md)
- [Vergleich auf O](../observations/BEO-ALL/fall-rot-an-anderer-stelle/evidence/slice-303.md)
- [Vertragszelle des Prozesssensors](../observations/BEO-ALL/sensorzelle-nach-merge-zu-lang/evidence/slice-303.md)
- [Ereignisgröße](../observations/BEO-ALL/umfang-der-regelauswertungen-im-audit-ungemessen/evidence/slice-303.md)
- [Laufdauer](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-303.md)

### Prüfläufe

Vor dem Review bestand `make e2e-embedded` auf `675036e42` mit Exit 0 und 419 Fällen.
Die beiden Abschlussläufe starteten auf dem sauberen gemeinsamen Stand nacheinander.

| Target | Stand | Start MEZ | Exit | Bestanden | Wartezeit ab Anfrage | Laufzeit | RAM samt Diensten |
|---|---|---|---|---|---|---|---|
| `make e2e-embedded` | `97db41d7e` | 06:31:17 | 0 | 435 von 435 | 0,164 s | 1637 s | 6 GiB |
| `make keycloak-e2e-embedded` | `97db41d7e` | 06:58:37 | 0 | 15 von 15 | 0,178 s | 181 s | 6,5 GiB |

Der Rechner hatte 20 logische CPUs und nach 2 GiB Reserve 31.215.067.136 Byte gemeinsames RAM-Budget.
Je Scope galten 300 % CPU und 3 GiB RAM, für PostgreSQL 200 % und 1 GiB, je Archiv 100 % und 512 MiB,
für Keycloak 200 % und 1,5 GiB. CPU-Zeit und Drosselung im Scope betrugen 647,69 s und 6,01 s bei
Embedded, 149,85 s und 4,93 s bei Keycloak. Die Läufe trennten Arbeitsbäume, Caches, Dienste und
Berichte gemäß [ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

Bei beiden Starts liefen `make gates` und in einer getrennten Probe `make e2e-embedded` für slice-636.
Beim Start von Embedded lief außerdem `make e2e-embedded` für slice-787, beim Start von Keycloak
die Probe `make e2e-embedded` für slice-795. Zeitweise liefen während Embedded auch die Prüfungen
`make -k solid-check spec-abdeckung gates` für slice-795 und `make -k test spec-abdeckung gates` für slice-636.

Die Übernahme von `9317b3b42` in `6dc23eadc` änderte gegenüber `97db41d7e` ausschließlich Markdown
unter `docs/`. Es gilt die Ausnahme in `SPEC-542` Anm. 10 Nr. 6 b). Auf `6dc23eadc` endete
`make -k docs-check-host test contract-test integration-test spec-abdeckung port-signaturen-check gates`
mit Exit 0. 626 Vertragsfälle bestanden, auf beiden JDKs stimmten 3957 Formen überein.
`make stempel-check` bestätigte alle Stempel einschließlich Archiv, Persistenz, Keycloak und beider
Generatoren. Die [Matrix](../../../developer/spec-abdeckung.md) nennt 4779 gekennzeichnete Fälle,
576 Festlegungen ohne Nachweis im Gesamtbestand und keinen Befund.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-model`, `blf-rules`,
`blf-engine`, `blf-process`, `blf-api`, `blf-catalog`, `blf-testing`, `open-iam-access` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Am 2026-12-29 im [Register](../observations/README.md) geprüft.
`BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.

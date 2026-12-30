# Slice slice-312: Produktive Prozessausdrücke an den Schrittstand binden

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
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) ·
[ADR-0021](../../adr/0021-workflow-engine.md).

**Berührte Spec-Stellen:** `SPEC-041` d) · `SPEC-043` · `SPEC-124` · `SPEC-186` · `SPEC-401` Nr. 4 a) (2), (5) ·
`SPEC-402` Nr. 7 e) · `SEC-53` (n) ·
`SPEC-457`, auch Nr. 6 h) · `SPEC-460` · `SPEC-461` · `SPEC-462` — gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-312)

**Autor:** Codex (Planner). **Datum:** 2026-12-09; fortgeschrieben 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Feld eines `APPLY_COMMAND` liest mit `{ "op": "result", "stepId": … }`, ob ein früherer `EVALUATE_RULE`
zutraf. Der Wert ist geprüft, folgt dem gewählten Kandidaten und trägt die Urheber des Ergebnisses weiter.

**Ist:** Relationspfade, Typprüfung und Herkunft der Felder stehen
([slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md)).
Die Engine meldet die gelesenen Regelschritte je Befehlsfeld. Der Prozesskern verwendet die Bezüge
für die Urheber und die Ereignisgrundlage.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein `result` in Parametern einer Activity —
  [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md)
  nutzt denselben Leser und dieselbe Auswertung.
- Keine Regel mit `REQUEST_ACTION` —
  [slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md).
- Kein Vergleich pseudonymisierter Attribute im Feld —
  [slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md).
  Die Abweisung unzulässiger Verwendung
  gilt (P5).
- Keine Suche über mögliche Wege — [slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Prüfen:** Der Leser nimmt `result` allein in einer Prozessdefinition an und bindet es an einen früher in der
      Liste stehenden `EVALUATE_RULE`; Typ `BOOLEAN` (P1 bis P5).
- [ ] **Auswerten:** Feld, Standwahl und erneute Auswertung lesen das übergebene Ergebnis; fehlt es, fehlt der Wert
      (P6, P9, P10, P12, R-1).
- [ ] **Urheber:** `resultSteps` nennt jeden ausgewerteten Bezug; Schreibung und Beleg tragen dessen Urheber
      (P7, P8, P11, P12, R-2).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `RulePackage.kt`, `ExpressionNodes.kt` (`blf-model`) | update | Knoten `Expr.Result`, Leser je Zusammenhang, `containsForeignOperation`, `depth` |
| `RuleChecker.kt` (`blf-rules`) | update | Typ `BOOLEAN` des im Leser geprüften Bezugs |
| `Evaluator.kt`, `ProcessStepEvaluation.kt` (`blf-engine`) | update | Wert aus `results`, `resultSteps` in beiden Trägern, `evaluateRecorded` und Grenzen der Auswertung |
| `ModelEvaluation.kt`, `MutationCondition.kt` (`blf-policy`) | update | Der Modellleser weist den Knoten ab. Die Auswertung bricht ab, wenn sie ihn dennoch erhält. |
| `ProcessReadBinding.kt` (`blf-process`) | update | Regelbezüge je Feld auch bei zwei übereinstimmenden Trägern prüfen |
| `OriginalStateRecording.kt`, `OriginalStateValues.kt` (`blf-process`) | update | Eingaben in Auswertungsreihenfolge und vollständige Bezüge beim Zurücklesen (P11) |
| Tests in `blf-process`, `blf-policy`, `blf-engine` und `blf-testing` | neu / update | Zellen der Stufe Unit |
| `ProzessHindernisDurchstichTest.kt`, `ProzessUrheberFixture.kt` (`referenzanwendung`) | update | P12, R-2 |
| `docs/user/regelpakete.md` | update | Befehlsfelder, nicht ausgeführter Regelschritt und `coalesce` |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `tools/repo/process-proof/soll.tsv`, `stempel/` | update, soweit nötig | Matrix, Beschreibung der neuen Fälle, Sollform, Stempel aus den Läufen |

Die Prüfung auf fremde Operationen läuft in einer eigenen Dateifunktion. Der Testaufbau
`OriginalStateFixture` trennt das Lesen der Argumente von der Auswertung des Aufrufs.

### Abgleich mit den Vorgängern

Gelesen wurden auch `ARC-004`, `SPEC-043` und `SPEC-441` Nr. 4 f). Der Rücksprung wegen fehlenden Zugriffs auf
Kandidatenwerte greift nicht. Alle Aufrufformen in `ProcessStepEvaluation.kt` erhalten die Werte des Aufrufers.
`RulePackageReader` prüft die Schrittfolge schon ohne gebundenen Teilnehmer. Dort steht daher auch die Prüfung des
früheren Regelschritts. `RuleChecker` prüft den Typ. Bei den Ladetests in Engine, Prozess und Testkit dient eine
unbekannte Operation im Befehlsfeld als Gegenfall zur zulässigen Form. In einer Regel bleibt `result` unzulässig.

`OriginalStateRecording.inputs` hält die Eingaben in der Reihenfolge der Knoten fest. Gleiche Regelbezüge zählen
einmal. P11 prüft einen gemischten Ausdruck und das Zurücklesen. Die gestellten Fälle im Prozess nennen die
Regelbezüge im Ausdruck. O16 d) und O18 c) haben je eine Probe mit der Engine.
`ProcessResultEvaluationTest` verwendet in `blf-testing` die Speicher aus `EngineWorld`.
Die Durchstichfälle ergänzen den Aufbau in `ProzessHindernisDurchstichTest.kt`. Die Vorgänger sind abgeschlossen,
R-1 und R-2 bleiben hier. Für R-2 setzt U bzw. X den Teiler vor dem ersten Versuch oder nach dessen Fehlschlag.

**Benannt statt gebaut.** Die Lieferpunkte betreffen ausschließlich Befehlsfelder. Aus
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
prüfen P2, P3 und P5 die Abweisung unzulässiger Ausdrücke. Hier ungeprüft bleiben die übrigen Verbote und Grenzen
bei Wiederzustellung nach Absturz, fremdem Schritt, Ereignistyp oder Befehl, Ereigniskreis, Freigabe, veränderter
Nachricht, neuem Stand, Ereignisinhalt, Aufbewahrung, Mandantensperre, Dauerhaftigkeit und späterer Erreichbarkeit
des Brokers, Knotenausfall und Ereignis vor Aktivierung. Keiner der Lieferpunkte sagt diese Wege oder die
ausgeschlossenen Parameter, Vergleiche, Regelwirkungen und die Suche selbst zu.


**Matrix nach Klassen** (Definition mit `EVALUATE_RULE` r1, danach `APPLY_COMMAND` c1; c1 liest r1):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P1 | `result` in einem Feld nach Nr. 4 (`identityId` über `if`), in `properties` unmittelbar an einem `BOOLEAN`-Attribut, geschachtelt in `and`, `not`, `isNull` und `coalesce` | angenommen | Unit | `result` allein auf oberster Ebene gelesen |
| P2 | `stepId` nennt a) einen später stehenden `EVALUATE_RULE`, b) c1 selbst, c) einen `BRANCH`, d) keinen Schritt; e) `stepId` fehlt; f) unbekanntes Feld am Knoten | je `PROCESS_DEFINITION_INVALID` mit dem Pfad des Knotens | Unit | Reihenfolge nicht geprüft; Schrittart nicht geprüft; unbekanntes Feld übergangen |
| P3 | `result` a) im `when` einer Regel, b) im Ausdruck einer `VALIDATE`- oder berechneten Regel, c) in einer Bedingung des Modells | a), b) `RULE_PACKAGE_REJECTED`, c) Abweisung des Modells, je mit Pfad | Unit | `result` in die gemeinsame Menge `OPERATIONS` aufgenommen |
| P4 | gespeicherter Stand wird geladen: a) `result` im Prozess und ein anderer Verstoß, b) `result` in einer Regel, c) gültiges `result` im Prozess | a) nicht als fremde Operation gemeldet, b) als fremde Operation, c) lädt | Unit | `containsForeignOperation` unverändert; `result` überall zugelassen |
| P5 | a) `result` an einem Feld anderen Typs und in `add`; b) `exists(result)`; c) `if(result, x, literal)` mit pseudonymisiertem x; d) `if(result, INTEGER, DECIMAL)` | a) bis c) `PROCESS_DEFINITION_INVALID` mit Pfad; d) angenommen, das Ergebnis ist `DECIMAL` | Unit | Typ des Knotens frei; `exists` nimmt jeden Ausdruck; Zweige nicht auf Pseudonyme geprüft |
| P6 | Ergebnis wahr, falsch und nicht ausgeführt; je unmittelbar am Attribut und mit `coalesce(result, false)` | Wert folgt dem Ergebnis; nicht ausgeführt: unmittelbar `EVALUATION_ERROR` ohne Wirkung, mit `coalesce` der Ersatz; ein nicht gewählter Zweig mit Fehler zählt | Unit | fehlendes Ergebnis gilt als falsch; Kurzschluss bei `if` |
| P7 | Urheber: r1 mit bekannter Menge, mit `unknown`, mit leerer Menge; r1 in zwei Feldern; ein zweites Feld ohne `result`; r1 nicht ausgeführt | die Schreibung trägt die Menge von r1 genau einmal; das Feld ohne `result` nennt keinen Bezug; `unknown` führt nach `CAUSES_MISSING`; nicht ausgeführt: Bezug ohne Beitrag | Unit | `resultSteps` leer; allein der gewählte Zweig nennt seinen Bezug; Bezug am ganzen Schritt statt am Feld |
| P7a | Regulärer Befehl und Kandidat melden leere, fremde oder dem falschen Feld zugeordnete Bezüge | Schritt endet vor der Wirkung mit `FAILED` | Unit | nur die Zugehörigkeit zu früheren Regeln und die Übereinstimmung der beiden Träger prüfen |
| P8 | Standwahl: r1 ist auf O falsch und auf N wahr; auch mit r1 allein auf einem Weg ausgeführt | jeder Kandidat liest sein eigenes Ergebnis; `CandidateDependencies` und `ExpressionReadCauses` nennen dieselben Schritte; der Beleg nennt am nicht ausgeführten `NOT_EVALUATED` | Unit | beide Kandidaten lesen das Ergebnis der Instanz; Bezüge nur in einem der beiden Träger |
| P9 | ein Feld aus `result` allein, das auslösende Objekt ist gelöscht; ein Feld liest zusätzlich `resource` | ohne Lesung läuft der Schritt; mit Lesung `EVALUATION_ERROR` | Unit | `result` gilt als Lesung des Objekts |
| P10 | Grenzen: `result` an der größten zulässigen Tiefe und eine Stufe tiefer; Zahl der Schritte an und über der Grenze | jeder `result`-Knoten zählt als ein Schritt und mit seiner Tiefe; darüber Abweisung bzw. `EVALUATION_BUDGET_EXCEEDED` | Unit | Knoten zählt nicht |
| P11 | eigene Schreibung, deren Feld r1 liest; danach ein Schritt, der sie zurückliest | `originalState` nennt `{ stepId, matched }` je Schritt einmal, in der Reihenfolge der Auswertung, ohne `matched` bei nicht ausgeführtem r1; die erneute Auswertung ergibt denselben Wert | Unit, mit echter Engine | Eingabe doppelt; `matched: false` statt fehlend |
| P11a | `coalesce` mit Ergebnisbezug im gespeicherten Beleg | Eintrag ohne `matched` erlaubt den Ersatz. Ein fehlender oder fremder Eintrag lässt die Position offen. | Unit | nur doppelte Einträge abweisen |
| P12 | Ganzer Weg: Regel trifft zu und trifft nicht zu; das Feld wählt danach die Rolle bzw. den Wert | der geschriebene Wert, sein Audit und seine Urheber stimmen | E2E mit PostgreSQL | `results` nicht übergeben |
| R-1 Erneute Auswertung mit `result` | Ein Befehlsfeld wählt seinen Wert nach dem Ergebnis eines früheren `EVALUATE_RULE`. `evaluateRecorded` erhält `results` mit wahr, eigener Lauf mit falsch, eigener Lauf ohne den Eintrag; weitere Lesungen gibt es nicht | Der Wert folgt je Lauf dem übergebenen Ergebnis und gleicht dem des regulären Schritts mit demselben Ergebnis. Ohne Eintrag ist `result` ein fehlender Wert; ergibt das Feld so keinen Wert, `EVALUATION_ERROR` | Unit | `results` wird nicht übergeben; ein fehlendes Ergebnis gilt als falsch; die Regel wird am heutigen Stand neu ausgewertet |
| R-1a | Die erneute Auswertung erhält einen Bezug auf eine andere frühere Regel oder eine zusätzliche Kennung | `EVALUATION_ERROR` | Unit | die fremde Eingabe übergehen |
| R-2 `SEC-53` (n), Feld | Aufbau von N1 aus [slice-644](../done/slice-644-szenarien-zu-nicht-verwendeten-staenden-frueherer-schritte.md); ein Feld des zweiten Schritts liest das Regelresultat mit `result` | `OWN_ADVANTAGE_REJECTED`, keine Rolle; mit X statt U trägt U die Rolle | E2E mit PostgreSQL | `result` im Feld ohne Urheber |

R-1: [slice-617](../done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md) hält je eigener
Schreibung die Eingaben fest und nennt diesen Slice als Träger für `results` in der Engine. R-2 geht an
[slice-644](../done/slice-644-szenarien-zu-nicht-verwendeten-staenden-frueherer-schritte.md),
wenn dieser beim Start nicht in
`done/` liegt.

Die Probe zu O16 d) und O18 c) aus [slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md)
steht in `ProcessResultKernelTest.kt`. Sie unterscheidet den möglichen vom ausgeschlossenen Regelschritt an
`originalState`. Die Gegenproben behandeln jeden Regelbezug als offen bzw. keinen als offen.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-460` Nr. 2: Form; allein in einer Prozessdefinition | P1, P2 e) und f), P3 |
| `SPEC-460` Nr. 5 und Nr. 6: Typ, `exists` | P5 |
| `SPEC-460` Nr. 10: fehlt bei nicht ausgeführtem Schritt; kein Kurzschluss | P6 |
| `SPEC-460` Nr. 11: Grenzen, Reihenfolge | P10, P11 |
| `SPEC-462` Nr. 3: früherer `EVALUATE_RULE`; `BOOLEAN`; gibt die Urheber weiter | P2, P5, P7 |
| `SPEC-462` Nr. 4: Feld ohne Wert; Regelresultat des gewählten Kandidaten | P6, P8 |
| `SPEC-462` Nr. 2 c): fehlendes Objekt | P9 |
| `SPEC-457`: `resultSteps` je Ausdruck; Gleichheit der beiden Träger; `evaluateRecorded` | P7, P7a, P8, R-1, R-1a |
| `SPEC-124`: Eingaben eines `result`-Knotens | P11, P11a |
| `SPEC-441` Nr. 4 f): `NOT_EVALUATED` | P8 |
| `SPEC-041` d): fremde Operation beim Laden | P4 |
| `SPEC-402` Nr. 7 e), `SEC-53` (n) | P7, R-2 |
| `SPEC-401` Nr. 4 a) (5): offenes Regelresultat | O16 d) und O18 c) aus [slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) mit der Engine |
| DoD Prüfen / Auswerten / Urheber | P1 bis P5 / P6, P9, P10, P12, R-1 / P7, P8, P11, P12, R-2 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md),
[slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) und
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) liegen auf
`main`. Kein Slice in `in-progress/` nennt in §3 `Evaluator.kt`, `RulePackage.kt`, `RuleChecker.kt` oder
`ProcessStepEvaluation.kt` (Ort: die Pläne in `in-progress/`), namentlich
[slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md),
[slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md),
[slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) und
[slice-704](../done/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md);
keiner von ihnen ist Vorgänger. Für R-2
liegt [slice-644](../done/slice-644-szenarien-zu-nicht-verwendeten-staenden-frueherer-schritte.md)
in `done/`; sonst geht R-2
mit seinem Haken an ihn, und der Slice startet ohne sie. Das
[Planreview](../../../reviews/2026-12-25-slice-312-plan-review.md) ist eingearbeitet, und der Nutzer hat den Bau nach
Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-296, slice-775 und slice-434.

**Rückführungen**

- `in-progress` → `next` (zu groß): Die Urheber (P7, P8, P11, R-2) gehen nie allein danach; dann geht der ganze Weg am
  `BOOLEAN`-Attribut zuerst, die übrigen Felder als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Das Regelergebnis des gewählten Kandidaten ist an der Auswertung nicht lesbar.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein fehlender Schrittwert könnte als falsche Bedingung oder als gültiges Befehlsfeld ankommen.
  **Ausgang:** bei Closure.
- Eine eigene Prozessauswertung könnte von der gemeinsamen Semantik für Relationspfade abweichen.
  **Ausgang:** bei Closure.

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

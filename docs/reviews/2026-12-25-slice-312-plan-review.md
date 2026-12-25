# Review-Report: Planreview slice-312 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-312 auf `main` `ffcd48394`; verglichen mit den Zweigen von slice-296
`a3fc4636f`, slice-434 `9a57481d9` und slice-775 `182e2498e`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-460 Nr. 2, 5, 6, 10 und 11; SPEC-462 Nr. 3 und 4; SPEC-457; SPEC-124; SPEC-401 Nr. 4;
SPEC-402 Nr. 7 e);
[ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md); Pläne slice-303, -304, -635, -641,
-644; `AGENTS.md`.

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf. Den Unterschied der Spezifikation bis
`main` `8274fd7c5` habe ich allein nach den hier berührten Stellen durchsucht.

**Schon gebaut:** Relationspfade in Befehlsfeldern und in `when` samt Typprüfung und Herkunft (slice-566). Die
Prozessseite für `result`: `ReadBinding` prüft und vereinigt `resultSteps`, `ProcessFieldEvidence` hält sie fest,
`OriginalStateRecording` schreibt die Eingabe `{ stepId, matched? }`, und alle Formen von `evaluate` nehmen `results`
entgegen. **Offen** ist allein der Knoten selbst: lesen, prüfen, auswerten und seine `resultSteps` liefern. Auf keinem
der drei Zweige ist davon etwas gebaut.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | §3 hat keine Matrix, nur R-1 und R-2, und keine Satztabelle. Drei Absätze Prosa beschreiben Lieferungen, die slice-566 schon gebracht hat (Pfade, Objektbezug, gelesener Relationswert). Der Implementer baut oder belegt sie doppelt, und die offenen Regeln zu `result` haben keine Zelle. | Modul 5, Ziel-Form Slice; SPEC-460, SPEC-462 | Plan §1 bis §3 | ja — Review | Matrix fehlt |
| F-2 | MEDIUM | `RulePackageReader.expr` liest Regeln, Modelle und Prozesse gemeinsam. `result` darf allein im Prozess gelten. Wird es nur aus `NOT_SUPPORTED` genommen, nehmen auch Regel und Modell es an. Bleibt `containsForeignOperation` unverändert, meldet das Laden bei einem anderen Verstoß im selben Paket eine fremde Operation und damit die falsche Abweisung. Der Plan nennt beides nicht. | SPEC-460 Nr. 2, SPEC-041 d) | `RulePackage.kt` · „private fun expr“, „fun containsForeignOperation“ | ja — P3, P4 | Zusage ohne Zelle |
| F-3 | MEDIUM | `resultSteps` fehlt im Plan als Lieferung. Ohne sie wertet das Feld richtig aus, aber die Urheber des Regelresultats erreichen weder Schreibung noch Beleg, und ein eigener Vorteil ginge durch. R-2 zeigt das erst im E2E. Beide Träger sind zu füllen: `ExpressionReadCauses.resultSteps` und `CandidateDependencies.resultSteps`; `ReadBinding` weist ungleiche Mengen ab. | SPEC-457 Nr. 5 und 6, SPEC-402 Nr. 7 e) | `ProcessStepEvaluation.kt` · „CandidateDependencies(result.reads)“, „fun causes“ | ja — P7, P8 | Urheber |
| F-4 | MEDIUM | Der Start hängt an slice-303. Fachlich braucht der Slice nichts daraus: `EVALUATE_RULE` mit `DECIDE` läuft, und `result` in Regeln ist unzulässig. Gemeinsam sind allein Dateien. | Modul 5, Trigger | Plan §4 | ja — Review | Entflechtung |
| F-5 | LOW | Die Dateitabelle nennt vier Namen. Ein neuer Knoten bricht jedes `when` über `Expr` ohne `else`, auch in `blf-policy`. | Modul 9, Schritt 4 | Plan §3 | ja — Übersetzung | Dateitabelle |
| F-6 | LOW | O16 d) und O18 c) aus slice-641 verwenden `result` in einem Feld. Die Engine kann das erst nach diesem Slice; im Einheitstest geht es mit gestellter Auswertung. Den Fall mit der echten Engine trägt niemand. | SPEC-401 Nr. 4 a) (5) | Plan slice-641 §3 | ja — Review | Zelle ohne Träger |

F-1 bis F-4 sind mit den Wortlauten unten behoben. Eine Frage an den Architect gibt es nicht; die Spezifikation legt
alle Fälle fest.

## Wortlaut §1

> **Ziel:** Ein Feld eines `APPLY_COMMAND` liest mit `{ "op": "result", "stepId": … }`, ob ein früherer `EVALUATE_RULE`
> zutraf. Der Wert ist geprüft, folgt dem gewählten Kandidaten und trägt die Urheber des Ergebnisses weiter.
>
> **Ist:** Relationspfade, Typprüfung und Herkunft der Felder stehen (slice-566). Der Prozesskern nimmt `resultSteps`
> entgegen; die Engine liefert keine, weil der Leser `result` abweist.
>
> **Ausdrücklich NICHT in diesem Slice:**
>
> - Kein `result` in Parametern einer Activity — slice-297 nutzt denselben Leser und dieselbe Auswertung.
> - Keine Regel mit `REQUEST_ACTION` — slice-303.
> - Kein Vergleich pseudonymisierter Attribute im Feld — slice-635. Die Abweisung unzulässiger Verwendung gilt (P5).
> - Keine Suche über mögliche Wege — slice-641.

## Wortlaut §2, Liefer-Punkte

> - [ ] **Prüfen:** Der Leser nimmt `result` allein in einer Prozessdefinition an und bindet es an einen früher in der
>       Liste stehenden `EVALUATE_RULE`; Typ `BOOLEAN` (P1 bis P5).
> - [ ] **Auswerten:** Feld, Standwahl und erneute Auswertung lesen das übergebene Ergebnis; fehlt es, fehlt der Wert
>       (P6, P9, P10, R-1).
> - [ ] **Urheber:** `resultSteps` nennt jeden ausgewerteten Bezug; Schreibung und Beleg tragen dessen Urheber
>       (P7, P8, P11, R-2).

Die übrigen Haken bleiben.

## Wortlaut §3

**Matrix** (Definition mit `EVALUATE_RULE` r1, danach `APPLY_COMMAND` c1; c1 liest r1)

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P1 | `result` in einem Feld nach Nr. 4 (`identityId` über `if`), in `properties` unmittelbar an einem `BOOLEAN`-Attribut, geschachtelt in `and`, `not`, `isNull` und `coalesce` | angenommen | Unit | `result` allein auf oberster Ebene gelesen |
| P2 | `stepId` nennt a) einen später stehenden `EVALUATE_RULE`, b) c1 selbst, c) einen `BRANCH`, d) keinen Schritt; e) `stepId` fehlt; f) unbekanntes Feld am Knoten | je `PROCESS_DEFINITION_INVALID` mit dem Pfad des Knotens | Unit | Reihenfolge nicht geprüft; Schrittart nicht geprüft; unbekanntes Feld übergangen |
| P3 | `result` a) im `when` einer Regel, b) im Ausdruck einer `VALIDATE`- oder berechneten Regel, c) in einer Bedingung des Modells | a), b) `RULE_PACKAGE_REJECTED`, c) Abweisung des Modells, je mit Pfad | Unit | `result` in die gemeinsame Menge `OPERATIONS` aufgenommen |
| P4 | gespeicherter Stand wird geladen: a) `result` im Prozess und ein anderer Verstoß, b) `result` in einer Regel, c) gültiges `result` im Prozess | a) nicht als fremde Operation gemeldet, b) als fremde Operation, c) lädt | Unit | `containsForeignOperation` unverändert; `result` überall zugelassen |
| P5 | a) `result` an einem Feld anderen Typs und in `add`; b) `exists(result)`; c) `if(result, x, literal)` mit pseudonymisiertem x; d) `if(result, INTEGER, DECIMAL)` | a) bis c) `PROCESS_DEFINITION_INVALID` mit Pfad; d) angenommen, das Ergebnis ist `DECIMAL` | Unit | Typ des Knotens frei; `exists` nimmt jeden Ausdruck; Zweige nicht auf Pseudonyme geprüft |
| P6 | Ergebnis wahr, falsch und nicht ausgeführt; je unmittelbar am Attribut und mit `coalesce(result, false)` | Wert folgt dem Ergebnis; nicht ausgeführt: unmittelbar `EVALUATION_ERROR` ohne Wirkung, mit `coalesce` der Ersatz; ein nicht gewählter Zweig mit Fehler zählt | Unit | fehlendes Ergebnis gilt als falsch; Kurzschluss bei `if` |
| P7 | Urheber: r1 mit bekannter Menge, mit `unknown`, mit leerer Menge; r1 in zwei Feldern; ein zweites Feld ohne `result`; r1 nicht ausgeführt | die Schreibung trägt die Menge von r1 genau einmal; das Feld ohne `result` nennt keinen Bezug; `unknown` führt nach `CAUSES_MISSING`; nicht ausgeführt: Bezug ohne Beitrag | Unit | `resultSteps` leer; allein der gewählte Zweig nennt seinen Bezug; Bezug am ganzen Schritt statt am Feld |
| P8 | Standwahl: r1 ist auf O falsch und auf N wahr; auch mit r1 allein auf einem Weg ausgeführt | jeder Kandidat liest sein eigenes Ergebnis; `CandidateDependencies` und `ExpressionReadCauses` nennen dieselben Schritte; der Beleg nennt am nicht ausgeführten `NOT_EVALUATED` | Unit | beide Kandidaten lesen das Ergebnis der Instanz; Bezüge nur in einem der beiden Träger |
| P9 | ein Feld aus `result` allein, das auslösende Objekt ist gelöscht; ein Feld liest zusätzlich `resource` | ohne Lesung läuft der Schritt; mit Lesung `EVALUATION_ERROR` | Unit | `result` gilt als Lesung des Objekts |
| P10 | Grenzen: `result` an der größten zulässigen Tiefe und eine Stufe tiefer; Zahl der Schritte an und über der Grenze | jeder `result`-Knoten zählt als ein Schritt und mit seiner Tiefe; darüber Abweisung bzw. `EVALUATION_BUDGET_EXCEEDED` | Unit | Knoten zählt nicht |
| P11 | eigene Schreibung, deren Feld r1 liest; danach ein Schritt, der sie zurückliest | `originalState` nennt `{ stepId, matched }` je Schritt einmal, in der Reihenfolge der Auswertung, ohne `matched` bei nicht ausgeführtem r1; die erneute Auswertung ergibt denselben Wert | Unit, mit echter Engine | Eingabe doppelt; `matched: false` statt fehlend |
| P12 | Ganzer Weg: Regel trifft zu und trifft nicht zu; das Feld wählt danach die Rolle bzw. den Wert | der geschriebene Wert, sein Audit und seine Urheber stimmen | E2E mit PostgreSQL | `results` nicht übergeben |

R-1 bleibt. R-2 bleibt und hat den Aufbau N1 aus slice-644.

**Satztabelle**

| Satz | Ausgang |
|---|---|
| SPEC-460 Nr. 2: Form; allein in einer Prozessdefinition | P1, P2 e) und f), P3 |
| SPEC-460 Nr. 5 und Nr. 6: Typ, `exists` | P5 |
| SPEC-460 Nr. 10: fehlt bei nicht ausgeführtem Schritt; kein Kurzschluss | P6 |
| SPEC-460 Nr. 11: Grenzen, Reihenfolge | P10, P11 |
| SPEC-462 Nr. 3: früherer `EVALUATE_RULE`; `BOOLEAN`; gibt die Urheber weiter | P2, P5, P7 |
| SPEC-462 Nr. 4: Feld ohne Wert; Regelresultat des gewählten Kandidaten | P6, P8 |
| SPEC-462 Nr. 2 c): fehlendes Objekt | P9 |
| SPEC-457: `resultSteps` je Ausdruck; Gleichheit der beiden Träger; `evaluateRecorded` | P7, P8, R-1 |
| SPEC-124: Eingaben eines `result`-Knotens; `NOT_EVALUATED` | P8, P11 |
| SPEC-041 d): fremde Operation beim Laden | P4 |
| SPEC-402 Nr. 7 e), `SEC-53` (n) | P7, R-2 |
| SPEC-401 Nr. 4 a) (5): offenes Regelresultat | Ausnahme: slice-641; mit echter Engine nach „Nachträge“ |

**Dateitabelle**

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `RulePackage.kt`, `ExpressionNodes.kt` (`blf-model`) | update | Knoten `Expr.Result`, Leser je Zusammenhang, `containsForeignOperation`, `depth` |
| `RuleChecker.kt` (`blf-rules`) | update | Bezug auf früheren `EVALUATE_RULE`, Typ `BOOLEAN` |
| `Evaluator.kt`, `ProcessStepEvaluation.kt` (`blf-engine`) | update | Wert aus `results`, `resultSteps` in beiden Trägern, `evaluateRecorded`; KDoc „Grenze“ entfällt |
| `ModelEvaluation.kt`, `ModelPackageReader.kt`, `ModelExpressionTypes.kt`, `TenantModelPolicy.kt`, `MutationCondition.kt`, `UnknownCauseSearch.kt` (`blf-policy`) | update, soweit ihr `when` kein `else` hat | der Knoten kommt dort nie an; der Zweig bricht ab, ohne einen Wert zu liefern |
| `ProcessReadBinding.kt`, `ProcessPathWrite.kt` (`blf-process`) | read, sonst update | haben ein `else`; `result` liest weder Objekt noch Pfad (P9) |
| Tests in `blf-model`, `blf-rules`, `blf-engine` (`RecordedFieldEvaluationTest.kt`) und `blf-testing` | neu / update | Zellen der Stufe Unit |
| neue Klasse unter `referenzanwendung/src/durchstich/` | neu | P12, R-2 |
| `docs/user/regelpakete.md` | update | `result` nennt „nur in Prozessen“; ergänzen: nicht ausgeführter Schritt und `coalesce` |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `tools/repo/process-proof/soll.tsv`, `stempel/` | update, soweit nötig | Matrix, Beschreibung der neuen Fälle, Sollform, Stempel aus den Läufen |

Die drei Absätze ab „Die vollständige `result`-Semantik aus §2“ entfallen.

**Größe:** etwa 5 Kotlin-Dateien im Hauptquelltext mit Verhalten, dazu bis zu 6 mit einem Zweig in `blf-policy`
(Schätzung). Ein Schnitt ist nicht nötig.

## Wortlaut §4, Start

> slice-296, slice-775 und slice-434 liegen auf `main`. Kein Slice in `in-progress/` nennt in §3 `Evaluator.kt`,
> `RulePackage.kt`, `RuleChecker.kt` oder `ProcessStepEvaluation.kt` (Ort: die Pläne in `in-progress/`), namentlich
> slice-303, slice-615, slice-635 und slice-704. Für R-2 liegt slice-644 in `done/`; sonst geht R-2 mit seinem Haken an
> slice-644, und der Slice startet ohne ihn. Der Nutzer gibt den Bau eigens frei.

**Frühester Start:** sobald slice-296, slice-775 und slice-434 auf `main` liegen, vor oder nach slice-303.

## Nachträge an andere Pläne

- **slice-641:** Zu O16 d) und O18 c) ergänzen: „Die Auswertung ist gestellt, solange slice-312 nicht auf `main` liegt.
  Wer von beiden als Zweiter auf `main` geht, ergänzt O16 d) mit der echten Engine.“ In slice-312 §3 denselben Satz.
- **slice-303, slice-304:** slice-312 als Berührung statt als Reihenfolge führen. slice-304 braucht `result` nicht: In
  einer Regel ist es unzulässig, also entsteht daraus keine Abhängigkeit.
- **slice-644:** R-2 aufnehmen, falls slice-312 vorher fertig ist.
- **wave-004-kern:** In der Reihe „slice-303 → slice-312 → slice-304“ slice-312 herausnehmen.

## Negativbefunde

- `BRANCH.on` und `matched` je Kandidat: richtig gebaut, `ProcessStandwahl` übergibt das Ergebnis des Kandidaten.
- `evaluateRecorded` nimmt `results` schon entgegen; ein neuer Port oder eine neue Signatur ist nicht nötig.
- Gespeicherte Form der Instanz: unverändert, kein Migrationspaar.
- `EMIT_EVENT` (slice-296) trägt keine Ausdrücke; dort entsteht kein Leser für `result`.
- R-1: Aufbau herstellbar, Erwartung und Mutationen passen zu SPEC-460 Nr. 10.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Matrix fehlt · Zusage ohne Zelle · Urheber · Entflechtung · Dateitabelle · Zelle ohne Träger

## Verdikt

**Baubar: ja, nach Einarbeitung** der Wortlaute. Ohne Schnitt, ohne Frage an den Architect, unabhängig von slice-303.

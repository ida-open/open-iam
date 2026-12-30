# Review-Report: Planreview slice-290 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-290 auf `main` `c37425f98`; verglichen mit den Zweigen von slice-296
`2ea2ea2e3`, slice-434 `97dd47135`, slice-775 `8273a25b9` und slice-280 `aa7b9acee`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-006, SPEC-043, SPEC-047, SPEC-057 (SEC-05), SPEC-120, SPEC-127, SPEC-172 bis SPEC-174,
SPEC-208, SPEC-385 Nr. 6, SPEC-388, SPEC-457, SPEC-460 Nr. 11;
[LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler); Pläne slice-303, -304, -312, -434,
-512, -567, -615, -635, -704; Wellenplan 004.

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut:** `ExpressionBudget` zählt Schritte, Eingabe, Werte und Tiefe mit den Vorgaben und meldet
`EVALUATION_BUDGET_EXCEEDED` mit `limit`; Unit-Fälle liegen vor. Zyklen weist die Übergabe ab. Es fehlen: Einstellung
der fünf Grenzen, `maxDuration` samt `EVALUATION_TIMEOUT` (der Code ist deklariert, niemand wirft ihn), SEC-05 am
Produktweg, Nachweise zu `SPEC-047` und `SPEC-173`. Kein anderer Slice trägt davon etwas; die vier Zweige auch nicht.
Der Slice entfällt nicht.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Falscher Einstieg. Der Plan bindet die Grenzen allein an `BusinessLogicRuntime.evaluate`. Ausgewertet wird schon heute an anderen Stellen: Validierung am Objekt, Neuberechnung, Prozessschritt, Vorschau und Lesen der Relationspfade. Dort gälte die Einstellung nicht. `evaluate` schreibt zudem nie; „keine Teilmutation“ lässt sich daran nicht belegen. | SPEC-043; [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) | Plan §2, §4; `ValidationRules.kt`, `RecalculationPreparation.kt`, `ProcessStepEvaluation.kt`, `RuleGraphCalculationPreview.kt`, `RelationExpressionReads.kt`; Vorgabebudget in `Evaluator.kt` · „budget: ExpressionBudget = ExpressionBudget()“ | ja — G1 | Falscher Einstieg |
| F-2 | HIGH | Codefehler: Ein Prozessschritt bekommt je Feld ein neues Budget. Nach der Spezifikation ist der Schritt mit seinen Ausdrücken eine Auswertung. Ein Befehl mit mehreren Feldern überschreitet `maxSteps` und `maxInputBytes` um das Vielfache, ohne abzubrechen. | SPEC-460 Nr. 11 | `ProcessStepEvaluation.kt` · „Evaluator.evaluateStep(“; `Evaluator.kt` · „uuidAttributes, ExpressionBudget()“ | ja — G4 | Grenze wirkt nicht |
| F-3 | HIGH | Matrix und Satztabelle fehlen. | Modul 5, Ziel-Form Slice | Plan §3 | ja — Review | Matrix fehlt |
| F-4 | MEDIUM | SEC-05 (b) erwartet `maxValueBytes`, mit den Vorgaben greift aber `maxInputBytes` zuerst: An der elften Ebene der Verdopplung trägt das Objekt die Quelle und zehn Zwischenwerte, zusammen 2047 KiB, und die Eingabe wird vor der Auswertung gezählt. | SPEC-057 Anm. 1 (b), Anm. 2 | `Evaluator.kt` · „input.budget.input(resource)“ | ja — S2 | Aufbau nicht herstellbar |
| F-5 | MEDIUM | SEC-05 (a) zu `maxDepth` und (f) zum zu langen Pfad sind mit einem festen Wert nicht erreichbar: Die Übergabe weist einen tieferen Ausdruck schon ab. Erreichbar ist der Abbruch allein, wenn der eingestellte Wert unter dem liegt, mit dem der Stand aktiviert wurde. Was dann beim Laden gilt, ist nicht festgelegt. | SPEC-006; SPEC-460 Nr. 11 | `RulePackageReader.kt` · „MAX_EXPRESSION_DEPTH“ | ja — G3 | Festlegung fehlt |
| F-6 | MEDIUM | Die Vorschau zu Vorteilen behandelt `EVALUATION_ERROR` und `EVALUATION_BUDGET_EXCEEDED` als „bisheriger Wert gilt“. Für `EVALUATION_TIMEOUT` ist nichts festgelegt. Gälte dasselbe, entschiede die Last des Rechners, ob ein Vorteil erkannt wird. | SPEC-388 Nr. 1 d); SPEC-386 Nr. 4 f) | `RuleGraphCalculationPreview.kt` · „EVALUATION_BUDGET_EXCEEDED“ | ja — T4 | Festlegung fehlt |
| F-7 | MEDIUM | slice-304 ist kein Vorgänger. Der Start hält den Slice hinter vier weiteren an, obwohl alle schreibenden Wege schon laufen. | Modul 5, Trigger | Plan §4; `wave-004-kern.md` §5 | ja — Review | Entflechtung |

## Fragen an den Architect, mit Empfehlung

**Frage 1 (F-5): Was gilt, wenn `maxDepth` kleiner eingestellt wird, als ein aktiver Stand braucht?** Empfehlung:
einstellbar von 1 bis 32; die Übergabe nimmt den eingestellten Wert, das Laden weiter 32. Sonst wäre ein aktiver Stand
nach der Umstellung nicht mehr ladbar, und jeder Schreibweg des Mandanten stünde. Satz für `SPEC-043` e):

> `maxDepth` ist von 1 bis `MAX_EXPRESSION_DEPTH` (SPEC-006) einstellbar. Die Übergabe weist einen Ausdruck über dem
> eingestellten Wert ab. Das Laden eines schon übergebenen Stands prüft gegen `MAX_EXPRESSION_DEPTH`; liegt ein
> Ausdruck darin über dem eingestellten Wert, bricht erst seine Auswertung mit `EVALUATION_BUDGET_EXCEEDED` ab.

**Frage 2 (F-6): Wie endet eine Vorschau mit `EVALUATION_TIMEOUT`?** Empfehlung: wie ein Ausfall, nicht mit dem
bisherigen Wert. Satz für `SPEC-388` Nr. 1 d), nach „gilt der bisherige Wert nach SPEC-386 Nr. 4 f)“:

> Das gilt nicht für `EVALUATION_TIMEOUT`: Die Vorschau endet dann ohne Ergebnis, und die Prüfung antwortet mit
> `POLICY_UNAVAILABLE`.

**Frage 3 (F-4): Mit welcher Eingabegrenze läuft SEC-05 (b)?** Empfehlung: Die Fixture stellt `maxInputBytes` höher.
Satz für `SPEC-057` Anm. 1 (b):

> (b) läuft mit `maxInputBytes` von 4 MiB und den übrigen Vorgaben, damit `maxValueBytes` als erste Grenze greift.

**Frage 4: Was heißt „keine partielle Mutation“ bei einer Kette berechneter Attribute?** Jede Auswertung schreibt für
sich; vor dem Abbruch der elften Ebene können die ersten zehn festgeschrieben sein. Empfehlung: Die Zusage gilt je
Auswertung. Satz für `SPEC-043` f), am Ende:

> Das gilt je Auswertung samt der Transaktion, die ihr Ergebnis schreibt. Vorher festgeschriebene Ergebnisse anderer
> Aufträge bleiben.

## Matrix

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| G1 | je Weg (Validierung, Neuberechnung, Prozessschritt, Vorschau, Relationspfad) eine eingestellte, kleinere Grenze `maxSteps` | Abbruch mit `limit = maxSteps` an jedem Weg | Unit | ein Weg nimmt die Vorgabe |
| G2 | `maxSteps`, `maxInputBytes`, `maxValueBytes` je genau an der Grenze und eins darüber | Abschluss; Abbruch mit dem eigenen `limit` | Unit | Grenze um eins verschoben; falsches `limit` |
| G3 | `maxDepth` kleiner als die Tiefe eines aktiven Stands; Übergabe eines solchen Pakets | Laden gelingt, Auswertung bricht mit `limit = maxDepth` ab; Übergabe weist ab | Unit | Laden weist ab; Auswertung nimmt 32 |
| G4 | Prozessbefehl mit drei Feldern, je Feld unter, zusammen über `maxSteps` bzw. `maxInputBytes`; Objekt passt einmal, aber nicht dreimal in `maxInputBytes` | die ersten beiden brechen ab; der dritte schließt ab | Unit | Budget je Feld; Objekt je Feld gezählt |
| G5 | Regel mit `when` und `value`, zusammen über `maxSteps` | Abbruch | Unit | Budget je Ausdruck |
| G6 | eingestellte Wertgrenze an einer Policy-Bedingung | Abbruch nach `SPEC-385` Nr. 6 mit dem eingestellten Wert | Unit | Policy nimmt die Vorgabe |
| K1 | keine Einstellung; alle fünf eingestellt | Vorgaben nach `SPEC-006`, `SPEC-172` bis `SPEC-174`, `SPEC-208`; die eingestellten Werte | Unit | ein Wert wird nicht durchgereicht |
| K2 | null, negativ, `maxDepth` 33 | Komposition startet nicht, die Meldung nennt die Einstellung | Unit | unzulässiger Wert gilt |
| T1 | gestellte monotone Uhr genau an und nach `maxDuration` | Abschluss; `EVALUATION_TIMEOUT` ohne `limit` | Unit | Wanduhr; Abbruch an der Grenze |
| T2 | Neuberechnung mit `EVALUATION_TIMEOUT` | ein gezählter Versuch, kein Wert, kein Ereignis | Unit | Wert wird geschrieben; Versuch zählt nicht |
| T3 | Prozessschritt mit `EVALUATION_TIMEOUT` | Ausgang nach `SPEC-457` Nr. 2, keine Wirkung | Unit | Schritt gilt als erledigt |
| T4 | Vorschau mit `EVALUATION_TIMEOUT`; Gegenprobe `EVALUATION_ERROR` | `POLICY_UNAVAILABLE`; bisheriger Wert | Unit | bisheriger Wert auch beim ersten |
| T5 | Lesen eines Relationspfads und der Gleichheitsformen dauert länger als `maxDuration` | kein Abbruch: Lesen zählt nicht | Unit | Uhr läuft beim Lesen |
| S1 | SEC-05 (a): Validierung am Schreiben eines Objekts über `maxSteps`; über einem nach der Aktivierung gesenkten `maxDepth` | Fehler mit dem jeweiligen `limit`; Objekt, Version und Outbox gleich | E2E | Objekt wird trotz Abbruch geschrieben |
| S2 | SEC-05 (b): Kette aus 16 Verdopplungen auf 1 KiB | Abbruch mit `limit = maxValueBytes` an der elften Ebene, dort kein Wert und kein Ereignis | E2E | Wertgrenze fehlt |
| S3 | SEC-05 (c): Objekt über `maxInputBytes`, zweimal derselbe Aufruf | beide Male `limit = maxInputBytes`, Objekt und Outbox gleich | E2E | Eingabe wird nicht gezählt |
| S4 | SEC-05 (d) mit gestellter Uhr in der Basiskomposition | `EVALUATION_TIMEOUT` ohne Teilzustand | E2E | wie T1 |
| S5 | SEC-05 (e): je eine Regel mit genau `maxSteps`, genau `maxDepth`, einer Eingabe von genau `maxInputBytes`, einem Wert von genau `maxValueBytes` | jede schließt ab und schreibt ihren Wert | E2E | Abbruch schon an der Grenze |
| S6 | SEC-05 (f): Entwurf mit direktem und mit transitivem Selbstbezug; Pfad über Relationen A, B, A; Pfad länger als ein nach der Aktivierung gesenktes `maxDepth` | `RULE_CYCLE_DETECTED`, aktiver Stand bleibt; Ergebnis des Pfads; `limit = maxDepth` ohne Teilmutation | E2E | allein der direkte Selbstbezug wird erkannt; der Pfad bricht am wiederholten Objekt ab; Pfadschritte zählen nicht |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-043` a), b) | G2; Größen je Datentyp gebaut (`EvaluatorTest`) |
| `SPEC-043` c) | S1 bis S3, S5; Vergleich zweier Kompositionen: Ausnahme, [slice-512](../plan/planning/open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| `SPEC-043` d), `SPEC-120`, `SPEC-173` | T1 bis T5, S4 |
| `SPEC-043` e), `SPEC-006` | G3 |
| `SPEC-043` f), `SPEC-047` | G1 bis G5, S1 bis S3 |
| `SPEC-043` g), `SPEC-127`, `SPEC-172` bis `SPEC-174`, `SPEC-208` | K1, K2 |
| `SPEC-043` h), `SPEC-385` Nr. 6 | G6 |
| `SPEC-460` Nr. 11 | G4, G5 |
| `SPEC-388` Nr. 1 d) zu `EVALUATION_TIMEOUT` | T4 |
| SEC-05 (a) bis (f), Basiskomposition | S1 bis S6; weitere Komposition: Ausnahme, slice-512 |
| `BusinessLogicRuntime.evaluate` | Ausnahme: [slice-304](../plan/planning/in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) übernimmt die Einstellungen |

## Wortlaute für den Plan

**§1 Ziel:**

> Die fünf Grenzen einer Auswertung sind in der Basiskomposition einstellbar und gelten an jeder Auswertung: Validierung
> am Objekt, Neuberechnung, Prozessschritt, Vorschau und Lesen der Relationspfade. Ein Prozessschritt hat dabei ein
> Budget für alle seine Felder. `maxDuration` bricht mit `EVALUATION_TIMEOUT` ab.

**§1, nicht in diesem Slice:**

> - `BusinessLogicRuntime.evaluate` und `validate` — sie gibt es noch nicht;
>   [slice-304](../plan/planning/in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) übernimmt die
>   Einstellungen beim Bau.
> - Verhalten der Worker nach `java.lang.Error` — es trägt
>   [slice-567](../plan/planning/open/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md).

**§2 Liefer-Punkte:**

> - [ ] **Grenzen:** Die eingestellten Grenzen gelten an jeder Auswertung, je Prozessschritt einmal (G1 bis G6, K1, K2).
> - [ ] **Laufzeit:** `maxDuration` bricht ohne Teilzustand ab, und das Lesen zählt nicht mit (T1 bis T5).
> - [ ] **Nachweis:** SEC-05 (a) bis (f) läuft in `make e2e-embedded` (S1 bis S6). Fixture, Einstellungen und
>   Ergebnisse stehen für den Vergleich in slice-512 bereit.

Der Haken zu `SPEC-047` und `SPEC-173` in der Matrix der Festlegungen bleibt unter den Abnahmepflichten. Dazu kommt:

> - [ ] Die Betriebsdokumentation nennt die fünf Einstellungen mit Vorgabe, zulässigem Bereich und Folge einer
>   Überschreitung.

**§3 Dateitabelle:**

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `Evaluator.kt` (`blf-engine`) | update | Budget aus Einstellungen, Laufzeit, Eingabe einmal je Auswertung |
| `ValidationRules.kt`, `RecalculationPreparation.kt`, `RuleGraphCalculationPreview.kt`, `RelationExpressionReads.kt` | update | Einstellungen je Weg |
| `ProcessStepEvaluation.kt` | update | ein Budget je Schritt |
| `RulePackageReader.kt`, `RulePackageCatalog.kt` | update | eingestellte Tiefe bei der Übergabe, 32 beim Laden |
| `ExpressionValues.kt` (`blf-policy`) | update | eingestellte Wertgrenze |
| `Basiskomposition.kt`, `BlfModelComposition.kt` | update | fünf Einstellungen, Prüfung beim Start |
| `EvaluatorTest.kt`, `RelationEvaluationBudgetTest.kt`; neue Klasse für G1 bis T5 | update / neu | Stufe Unit |
| neue Klasse zu SEC-05 unter `referenzanwendung/src/durchstich/` | neu | Stufe E2E |
| `docs/user/`, `tools/repo/process-proof/soll.tsv`, `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, Matrix, Stempel | update | Folgen |

**§4 Start:**

> [slice-434](../plan/planning/done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md)
> liegt auf
> `main`; er ändert `Evaluator.kt`, `RelationExpressionReads.kt`, `RuleGraphCalculationPreview.kt` und
> `RecalculationPreparation.kt`. Die Sätze zu `SPEC-043` e) und f), `SPEC-057` Anm. 1 (b) und `SPEC-388` Nr. 1 d)
> liegen auf `main`.

**§4 Berührung:**

> slice-303, slice-312, slice-615, slice-635 und slice-704 ändern dieselben Auswertungsdateien, slice-280 und slice-567
> die Kompositionen. Keiner ist Vorgänger; keiner läuft daneben an denselben Dateien. slice-304 ist kein Vorgänger.

**§4 Rückführung, statt der ersten Zeile:**

> `in-progress` → `next` (zu groß): Die Laufzeit (T1 bis T5, S4) geht als eigener Slice direkt danach.

**§6, Ausgang zum ersten Risiko:** weiter offen, geht an slice-512, der die Paritätsläufe fährt.

## Nachträge an andere Pläne

- **`wave-004-kern.md`, §5:** Kette „… → slice-304 → slice-290“ und der Satz „290 erhält die
  Auswertungs-/Runtime-Dateien danach von 304“ werden zu:

  > slice-290 steht außerhalb der Kette: Er startet nach slice-434, vor oder nach slice-303, aber nicht neben Slices,
  > die dieselben Auswertungsdateien ändern.

- **slice-304, §3, eine Zelle:** „Ist slice-290 in `done/`, wertet der Port mit den eingestellten Grenzen aus; rote
  Mutation: Vorgabe.“ Liegt slice-304 früher in `done/`, trägt slice-290 sie als weiteren Weg in G1.
- **slice-512:** kein Änderungsbedarf; sein Verweis auf slice-290 stimmt.

## Geprüft, ohne Befund

- **slice-567:** trägt das Verhalten nach `java.lang.Error` allein; keine Abhängigkeit.
- **slice-434:** Rückgabe des Verbrauchs an einem gescheiterten Pfad (`restore`) verträgt sich mit einem Budget je
  Schritt.
- **Größe:** rund zehn Hauptdateien, 19 Zellen, drei Liefer-Punkte. Trägt.

## Verdikt

**So nicht baubar, Gegenstand bleibt.** HIGH 3 · MEDIUM 4 · LOW 0 · INFO 0. Baubar nach Übernahme der Wortlaute, den
Antworten auf die vier Fragen und slice-434 auf `main`. Er kann vor slice-304 laufen. F-2 ist ein Fehler im Bestand.

# Review-Report: Planreview slice-635 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-635 auf `main` `2e2a37650`; Zweige slice-296 `cdc50b01c`, slice-434
`9a57481d9`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-238 Nr. 1, SPEC-401 Nr. 4 a) (2) und (5), SPEC-457;
[ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md); Pläne slice-615, slice-641, slice-704,
slice-767; `AGENTS.md` (Hard Rules).

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Gebaut:** Formen je Wert (slice-630, slice-631), Quelle im Dekorator (`PolicyQuellen.evaluation`, slice-634), die
Wiederholung ohne Versuch (slice-633), der gemeinsame Lesestand beider Kandidaten (slice-639) und die erneute Auswertung
gespeicherter Eingaben (`evaluateRecorded`, slice-617). Den Vergleich baut erst slice-615; dafür gibt es noch keinen
Zweig.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der vierte Weg der Auswertung fehlt: `evaluateRecorded` wertet Felder auf gespeicherten Eingaben aus, auch mit `eq` über einen Pfad. Bleibt er unverändert, vergleicht er weiter die Formen im Zustand. Zwei gleiche Werte unter verschiedenen Schlüsseln gelten dann auf O als ungleich, ohne Fehler, und die Wahl fällt falsch. slice-641 setzt den Vergleich hier voraus. | SPEC-238 Nr. 1 „für jede Auswertung der Engine“; SPEC-401 Nr. 4 a) (2) | Plan §3 · P3; `ProcessStepEvaluation.kt` · „override fun evaluateRecorded“ | ja — P9 | Weg übersehen |
| F-2 | MEDIUM | Keine Zelle belegt die Bindung in der gebauten Komposition. Gibt sie die Quelle ohne Dekorator oder gar nicht an die Auswertung, bleiben P1 bis P8 grün, und ein vernichteter Schlüssel zählt weiter. slice-615 belegt allein die Neuberechnung. | [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function „Test an der gebauten Komposition“ | Plan §3, Dateitabelle · „Quelle an die Auswertung des Schritts“ | ja — C1 | Verdrahtung ohne Fall |
| F-3 | LOW | Die Satztabelle nennt SPEC-238 Nr. 1 c) nicht. Satz 3 (Wert auf der Ereignisgrundlage) trägt slice-641 mit O6 und O14. | SPEC-238 Nr. 1 c) | Plan §3, Satztabelle | nein — Review | Satz ohne Ausgang |
| F-4 | LOW | P4 sagt „inzwischen gelöscht“. Fehlt das Objekt schon beim Lesen des Schritts, bleibt es bei `EVALUATION_ERROR`; `CONFLICT` gilt allein, wenn es zwischen dem Lesen des Werts und dem der Formen verschwindet. | SPEC-238 Nr. 1 d) letzter Satz | Plan §3 · P4; `ProcessStepEvaluation.kt` · „auslösendes Objekt fehlt“ | ja — P4 | Zelle ungenau |
| F-5 | LOW | §4 nennt keine Berührung. slice-434 ändert `ProcessStepEvaluation.kt` und `Evaluator.kt`, slice-767 dieselbe Klasse und dieselben Stellen für gescheiterte Auswertungen. | `AGENTS.md` §6 | Plan §4 | ja — `git diff main...slice-434` | Berührung nicht genannt |

## Wortlaute

**§1, Ziel,** nach dem ersten Satz:

> Das gilt für alle vier Wege: das gespeicherte Objekt, beide Kandidaten, die beobachtete Auswertung und die erneute
> Auswertung gespeicherter Eingaben.

**§3, Matrix:** in P4 „O bzw. das Ziel des Pfads verschwindet zwischen dem Lesen des Werts und dem der Formen;
Gegenprobe: Es fehlt schon beim Lesen“, Erwartung „`CONFLICT` ohne Wirkung; Gegenprobe wie bisher“. Neue Zellen:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P9 | `evaluateRecorded`: Feld mit `eq` zwischen O und einem Pfadziel, beide aus gespeicherten früheren Versionen: (a) gleicher Klartext unter zwei Schlüsseln mit gemeinsamem lesbarem, (b) verschiedener, (c) kein gemeinsamer lesbarer Schlüssel, (d) `keys` fällt aus; je einmal bis zur Wahl im echten Prozesskern | (a) wahr, (b) falsch; (c) `EVALUATION_ERROR`, die Position ist offen; (d) `PSEUDONYMIZATION_UNAVAILABLE`, keine Wahl, kein Versuch gezählt | Unit | Weg vergleicht die Form im Zustand; Formen des geltenden Werts; Ausfall gilt als offen |
| C1 | gebaute Basiskomposition, ohne und mit `blf-policy`: `EVALUATE_RULE` und ein Feld von `APPLY_COMMAND` mit `eq` über einen Pfad; Schlüssel vernichtet, Formen gespeichert; Gegenprobe im selben Aufbau mit lesbarem Schlüssel | Versuch gezählt, keine Wirkung; Gegenprobe wirkt | Unit (`make test`) | Quelle ohne Dekorator; Quelle nicht übergeben |

**§3, Dateitabelle:** `RecordedFieldEvaluationTest.kt` (`blf-engine`) für P9 und die Kompositionsklasse aus slice-615
für C1 ergänzen.

**§3, Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-238` Nr. 1 vor a): jede Auswertung der Engine, auch im Prozessschritt | P3, P9 |
| a) Dekorator in der Komposition | C1 |
| c) Satz 1 und 2: gesetzter und vorgegebener Wert | Ausnahme: slice-704; slice-304 |
| c) Satz 3: Wert auf der Ereignisgrundlage | Ausnahme: slice-641 (O6, O14); bis dahin ist ein solches Feld `EVALUATION_ERROR` und die Position offen, nie „ungleich“ |
| DoD Auswertung / Übergabe | P1 bis P9, C1 / T1, T2 |

Im Liefer-Punkt „Auswertung“ „für das gespeicherte Objekt und für beide Kandidaten“ ergänzen um „und für gespeicherte
Eingaben“.

**§4, Start:**

> slice-615 liegt in `done/`; slice-633 ist erfüllt. slice-434 liegt auf `main`. Kein Slice in `in-progress/` nennt in
> §3 `ProcessStepEvaluation.kt` oder `Evaluator.kt` (Ort: Pläne in `in-progress/`), namentlich slice-767, slice-312 und
> slice-303. Der Nutzer gibt den Bau frei.
> **slice-704 darf daneben laufen:** Beide geben in `RuleChecker.kt` je eine eigene Art von Ausdruck frei und reichen in
> `Basiskomposition.kt` dieselbe Quelle an verschiedene Klassen. Wer als Zweiter auf `main` geht, gleicht beide Stellen
> ab und erzeugt die Sollform neu.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| P1, P2, P5 bis P8 | geprüft gegen SPEC-238 Nr. 1 d) bis f) und [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), ohne Befund |
| T1, T2 | ohne Befund; slice-615 lässt die Prüfung je Art des Ausdrucks unterscheiden |
| Eine Sicht je `work` | vereinbar mit dem gemeinsamen Lesestand der Kandidaten |
| Rückführung „blockiert“ | nicht zu erwarten: Kandidat und gespeicherte Version tragen die Form ihres Werts |
| slice-296, slice-775 | allein über slice-615 bzw. `soll.tsv` berührt |
| Größe | passt in einen Lauf; der Schnitt in §4 trägt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen:** Weg übersehen · Verdrahtung ohne Fall · Satz ohne Ausgang · Zelle ungenau · Berührung nicht
genannt

## Verdikt

**Baubar:** ja, sobald F-1 und F-2 eingearbeitet sind, slice-615 in `done/` und slice-434 auf `main` liegt und der
Nutzer den Bau freigibt. Eine Nachschau ist nicht nötig, wenn die Wortlaute unverändert übernommen werden.

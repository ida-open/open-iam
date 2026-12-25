# Review-Report: Planreview slice-641 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-641 in der geschnittenen Fassung auf `main` `2e2a37650`; Zweige slice-296
`cdc50b01c`, slice-775 `de35dbae9`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-401 Nr. 4, SPEC-123, SPEC-124, SPEC-238 Nr. 1, SPEC-241 Nr. 1;
[ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
[ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md); `AGENTS.md`.

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut:**

- Offene Position erkennen (slice-617): `OriginalStateValues` meldet gelöschte Eingaben, offene Einträge und
  gescheiterte Auswertungen als `RecordedValue.Open`. `PSEUDONYMIZATION_UNAVAILABLE` reicht es durch.
- `adoptedCauses` schreiben und bis zum nächsten Eintrag weiterreichen. Die Wahl liest es noch nicht.
- Weg von O bis zum nächsten Befehl, auch hinter Warteschritten (`revocation`, slice-651).

Es fehlen: die Ausgänge, die Suche über beide Ziele, die Folgeinstanz bei `FAILED` und `adoptedCauses` in der Wahl.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Allein O2, O3, O6 und O14 brauchen slice-635, und der wartet auf slice-615. O1, O5 und O8 bis O13 brauchen ihn nicht. Die vier Zellen sind Arbeit in `blf-engine`: Das Feld wird mit `evaluateRecorded` gebildet, sein Vergleich im `Evaluator` ausgeführt. Beide Dateien fehlen im Plan. So wartet auch die Kette slice-648, slice-699, slice-780 grundlos auf den Vergleich pseudonymisierter Werte. | SPEC-238 Nr. 1 c) | Plan §3, Dateitabelle; §4 | ja — `git grep` | Schnitt nach falscher Abhängigkeit |
| F-2 | MEDIUM | Der Code führt zwei Lagen zusammen, die verschieden enden. Eine offene Position folgt (5). Eine eigene Version ohne Eintrag und ein Eintrag außerhalb der belegten Versionen sind fehlende Herkunft und bleiben bei g). Heute gelten beide als offen und enden gleich. Mit den neuen Ausgängen wirkte N ohne den nötigen Beleg. Keine Zelle hält das. | SPEC-401 Nr. 4 a) (1), (5) und g) | `ProcessVersionHistory.kt` · „recorded“, „recordOwn“ | ja — O17 | Fehlende Herkunft als offen |
| F-3 | MEDIUM | Der Eintrag eines Schritts ist ungeklärt, den N ausführt und den O nur bei einem der möglichen Werte erreicht. SPEC-124 lässt `value` weg, wenn O nichts schrieb, und nennt `open` bei einer offenen Eingabe. Hier ist offen, ob O schrieb. Fehlt der Wert, liest ein späterer Schritt auf O still den alten. | SPEC-124, SPEC-401 Nr. 4 a) (5) | Plan §3, keine Zelle; `OriginalStateRecording.kt` · „Origin.None“ | ja — O16 | Lage ohne Festlegung |
| F-4 | MEDIUM | Die Folgeinstanz bei `FAILED` entsteht in einer zweiten Transaktion nach dem Rollback, in `ProcessKernel.fail`. Die Datei fehlt im Plan, ebenso das Orakel: Das Audit nennt `followUpInstanceId`, und die Korrelationen werden vor der Instanz gesperrt. | SPEC-123, SPEC-401 Nr. 4 f), SPEC-386 Nr. 6 | Plan §3 · O11; `ProcessKernel.kt` · „finishFinal“ | ja — O11 | Schreibweg übersehen |
| F-5 | LOW | O9 nennt `EMIT_EVENT` nicht. Den Halt davor nennt die Spezifikation allein für den Entzug im Zweifel und für (7). Im ersten Ausgang zählt der nächste Befehl auch dahinter. `revocation` hält nach slice-296 dort an, lässt sich also nicht unverändert verwenden. | SPEC-401 Nr. 4 a) (5) | Plan §3 · O9 | ja — O9 | Zelle ungenau |
| F-6 | LOW | Bestehende Fälle erwarten bei offener Position `FAILED`, etwa „ein unstimmiger Eintrag macht die Position offen“. Sie ändern ihr Ergebnis. Die Klasse fehlt im Plan. | — | `ProcessOriginalStateRecordingTest.kt` | ja — `make test` | Berührung nicht genannt |

## Schnitt

| Slice | Inhalt | Start |
|---|---|---|
| slice-641 | O1, O5, O8 bis O13, neu O16 und O17 | nach slice-296 und slice-775 |
| neu (P): „Pseudonymisierte Werte auf der Ereignisgrundlage“, `wave-004-kern` | O2, O3, O4, O6, O14 | nach slice-641 und slice-635 |

Bis P gebaut ist, entsteht kein falsches Ergebnis: Ein Vergleich, den die Engine nicht bilden kann, ist
`EVALUATION_ERROR`, und die Position ist offen, nie „ungleich“.

## Frage an den Architect (vor dem Start)

Was hält der Eintrag fest, wenn O den Schreibschritt nur bei einem der möglichen Werte einer offenen Position erreicht
(F-3)? Empfehlung, neuer Satz in SPEC-401 Nr. 4 a) (5) unter „Offen“:

> Offen ist auch eine Position, die ein eigener `UPDATE_OBJECT` nennt, wenn O ihn bei einem der möglichen Werte einer
> offenen Position erreicht und bei einem anderen nicht; der Eintrag nennt `open` und die Urheber beider Wege.

## Wortlaute

**§1, Ausschlüsse, neu:**

> - Keine pseudonymisierten Werte auf O (O2 bis O4, O6, O14) — P; sie brauchen den Vergleich aus slice-635. Bis dahin
>   ist ein solcher Vergleich `EVALUATION_ERROR` und die Position offen.

**§3, Matrix:** O2 bis O4, O6 und O14 streichen; O5, O9, O10 und O11 ersetzen, O16 und O17 neu

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| O5 | erneute Auswertung scheitert; benötigte Eingabe ist selbst offen: N schreibt aus der offenen Position weiter, ein dritter Schritt liest die Kopie | offen; der Eintrag der Kopie nennt `open` | Unit | Fehler beendet den Schritt; Offenheit geht über den Eintrag verloren |
| O9 | offen, weder N noch ein möglicher nächster Befehl von O betrifft eine hinzugekommene Identität; der mögliche Befehl liegt je hinter `BRANCH`, Warteschritt und `EMIT_EVENT`; Gegenprobe: Er betrifft eine | N wirkt mit `FOREIGN_CHANGE`; Gegenprobe wie O11 | Unit, E2E | nur der Befehl von N wird geprüft; nur ein Ziel des `BRANCH`; Suche endet am `EMIT_EVENT` |
| O10 | wie O9, aber a) der N-Zweig ist nach e) gesperrt; b) das Feld mit der Identität liest die offene Position, und es gibt eine hinzugekommene | N wirkt nicht; a) ohne, b) mit Folgeinstanz, sonst wie O11 | Unit | Sperre entfällt; Identität gilt als nicht betroffen |
| O11 | offen, eine hinzugekommene Identität ist betroffen: a) Auslöser belegt, b) nicht belegt, c) Vorbereitung weist N mit `OWN_ADVANTAGE_REJECTED` ab, d) zu diesem Ereignis besteht schon eine Folgeinstanz | `FAILED` mit `PROVENANCE_MISSING`, keine Wirkung; a) und c) genau eine Folgeinstanz im selben Commit, vom Audit genannt, Korrelationen vor der Instanz gesperrt; b) keine; d) keine zweite | Unit; a) auch E2E | N wirkt; Rückgriff auf O; Folgeinstanz fehlt, entsteht doppelt oder in eigenem Commit |
| O16 | N führt einen `UPDATE_OBJECT` aus, den O nur bei einem der möglichen Werte erreicht; ein späterer Schritt liest die Position | Eintrag nennt `open`; die Position ist offen | Unit | Eintrag ohne Wert; O liest den Wert des Ereignisses |
| O17 | eigene Version ohne Eintrag; Eintrag außerhalb der belegten Versionen; N wäre `END_ASSIGNMENT` | `FAILED` mit `PROVENANCE_MISSING`, die Rolle bleibt, keine Folgeinstanz | Unit | fehlender Beleg gilt als offen |

**§3, Dateitabelle:** ersetzen bzw. ergänzen

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `ProcessStandwahl.kt`, `ProcessVersionHistory.kt`, `CheckedProcessCandidate.kt`; neue Datei für die möglichen nächsten Befehle | update / neu | offen getrennt von fehlender Herkunft, Wahl, Suche |
| `OriginalStateRecording.kt` | update | `open` im Eintrag (O5, O16) |
| `ProcessCommandStep.kt`, `ProcessKernel.kt`, `ProcessInstances.kt`, `ProcessTransitions.kt` | update | `FAILED` mit Folgeinstanz; das Anlegen liegt außerhalb von `ProcessKernel`, der nahe an der Grenze von 600 Zeilen steht |
| `ProcessOriginalStateRecordingTest.kt` | update | geänderter Ausgang bei offener Position |
| `ProzessEreignisgrundlageDurchstichTest.kt` | update | Zellen der Stufe E2E, statt in `ProzessStandwahlPostgresTest.kt` |

**§3, Satztabelle:** ersetzen

| Satz | Ausgang |
|---|---|
| (5) „Offen“: gelöscht, Eingabe selbst offen, Auswertung scheitert | O1, O5, O16 |
| (5) „Offen“: pseudonymisiert, Schlüssel vernichtet; `PSEUDONYMIZATION_UNAVAILABLE` | Ausnahme: P (O2 bis O4) |
| (1) und g): fehlender Beleg ist nicht offen | O17 |
| (2) letzter Satz; `PSEUDO-E2E-024` (f) | Ausnahme: P (O6, O14) |
| `SPEC-123`: `followUpInstanceId` am Commit von `FAILED` | O11 |
| [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Eingabe gelöscht, getilgt, pseudonymisiert …“ | O1, O5, O8, O9, O11; „pseudonymisiert“ P; übrige Ausnahmen wie bisher |
| DoD Erkennen / Ausgang / Übernommene Angaben | O1, O5, O13, O16, O17 / O8 bis O11 / O12 |

**§3, Größe:** „etwa 13 Kotlin-Dateien; Hauptcode in 8“.

**§4, Start:**

> slice-617 liegt in `done/`. slice-296 und slice-775 liegen auf `main`. Der Architect hat die Frage zu O16
> beantwortet, und der Satz steht in der Spezifikation. Kein Slice in `in-progress/` nennt in §3 `ProcessStandwahl.kt`,
> `ProcessCommandStep.kt` oder `ProcessKernel.kt` (Ort: die Pläne in `in-progress/`), namentlich slice-642, slice-648,
> slice-699 und slice-767. Der Nutzer gibt den Bau frei.

**Neuer Slice P, Matrix:** O4 und O6 unverändert, O2, O3 und O14 so

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| O2 | Feld mit `eq` zwischen einer Position des auslösenden Objekts und derselben eines Pfadziels; ein neues Release deklariert das Attribut als pseudonymisiert, die gespeicherten Versionen tragen weiter den Klartext (`SPEC-241` Nr. 1) | offen, bis zur Wahl im echten Prozesskern | Unit | Form wird mit dem Klartext verglichen |
| O3 | wie O2, beide Werte pseudonymisiert, ihr gemeinsamer Schlüssel vernichtet | offen, bis zur Wahl im echten Prozesskern | Unit | `EVALUATION_ERROR` beendet den Schritt |
| O14 | wie bisher | wie bisher | Unit, E2E | wie bisher |

Dateien von P: `ProcessStepEvaluation.kt`, `Evaluator.kt` und `RecordedFieldEvaluationTest.kt` in `blf-engine`, die
Bindung der Formen eines nicht gespeicherten Werts in `Basiskomposition.kt`, `OriginalStateValues.kt` in `blf-process`,
der Durchstich zu `PSEUDO-E2E-024` (f). Start: slice-641 und slice-635 in `done/`; eigenes Planreview.

**Andere Pläne:** In slice-635 (Satztabelle, SPEC-238 Nr. 1 c) Satz 3), slice-704 (ebenso) und slice-636
(`PSEUDO-E2E-024` (f)) slice-641 durch P ersetzen. In `wave-004-kern` slice-317 und slice-635 als Vorgänger von
slice-641 streichen und P nach beiden aufnehmen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| O1 | Das Löschen entfernt die Historie des Pfadobjekts; der Fall ist in PostgreSQL herstellbar |
| O8, O12, O13 | ohne Befund; der erste Teil von O12 (Schreibung mit Wirkung) ist gebaut und dient als Gegenprobe |
| Abgrenzung zu slice-643, slice-648, slice-780 | stimmt |
| slice-280, slice-366, slice-434 | keine gemeinsame Datei im Hauptcode |
| Schnitt O12 | bleibt als Rückführung brauchbar; er hängt an keiner anderen Zelle |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Schnitt nach falscher Abhängigkeit · Fehlende Herkunft als offen · Lage ohne Festlegung ·
Schreibweg übersehen · Zelle ungenau · Berührung nicht genannt

## Verdikt

**Baubar:** in der heutigen Fassung nein. Geschnitten ja, sobald F-1 bis F-4 eingearbeitet sind, der Architect O16
festgelegt hat, slice-296 und slice-775 auf `main` liegen und der Nutzer den Bau freigibt. Er wartet dann nicht mehr
auf slice-615 und slice-635. Eine Nachschau ist nicht nötig, wenn die Wortlaute unverändert übernommen werden und der
Architect der Empfehlung folgt.

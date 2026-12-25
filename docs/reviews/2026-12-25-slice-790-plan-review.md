# Review-Report: slice-790 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-790 (Entzug im Zweifel neben einem unbestimmten Attribut), Commit `54aa0657a`; Code am
Zweig slice-775, Commit `182e2498e`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-401 Nr. 4 a) (4) bis (7), SPEC-123, SPEC-124, SPEC-441 Nr. 4 f)
- [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md)
- Planreview zu slice-648 vom selben Tag; Pläne zu slice-642, slice-643, slice-648, slice-652 und slice-767
- Code: `ProcessStandwahl.kt`, `ProcessCommandStep.kt`, `ProcessKernel.kt`

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `ProcessCommandStep.kt` fehlt in Dateitabelle und Startbedingung. Am `EVALUATE_RULE` weist dort `undetermined` jede Instanz mit nicht leerer Liste `originalState` ab, bevor die Standwahl entscheidet. Ohne Änderung an dieser Stelle ist Z11 nicht erreichbar. | SPEC-401 Nr. 4 a) (7) | Plan §3, Dateitabelle, §4; `ProcessCommandStep.kt` · `undetermined` | ja — Z11 | Datei fehlt |
| F-2 | MEDIUM | C15 nennt den Schritt nicht und hat keine Gegenprobe. Wird allein der `APPLY_COMMAND` gebaut, bleibt C15 grün, und der Entzug aus der Ereignisversion scheitert am `EVALUATE_RULE` weiter. Und wer die Liste gar nicht mehr prüft, besteht C15 ebenfalls: O entschiede dann mit dem Wert der Ereignisversion, obwohl eine eigene Schreibung in `k` eingeht. | SPEC-401 Nr. 4 a) (4), (7) | Plan §3, C15; `ProcessStandwahl.kt` · `revocation` | ja — Fälle unten | Zustand ohne Zelle |
| F-3 | MEDIUM | (7) gilt nur, wenn nach (4) nicht zu warten ist. Das Warten baut slice-767, und der Plan setzt ihn nicht voraus. Vorher entzöge der Schritt im Zweifel, während eine Aktivierung `k` noch neu rechnet und der Wert danach bestimmt wäre. | SPEC-401 Nr. 4 a) (4) „Warten“, (7) Satz 1 | Plan §4, Start | ja — Fall unten | Vorgänger fehlt |
| F-4 | LOW | Z10 nennt die Folgeinstanz nicht. Sie ist geschuldet, wenn die fremde Änderung eine betroffene Person hinzubrachte, und sonst nicht. | SPEC-401 Nr. 4 a) (5), (7), f) | Plan §3, Z10 | ja — Fall unten | Erwartung unvollständig |

## Wortlaut

**F-1, §3, Dateitabelle:** erste Zelle der zweiten Zeile ersetzen durch „`ProcessCommandStep.kt`, `ProcessKernel.kt`,
`ProcessStepAudit.kt`, `ProcessFieldEvidence.kt` (`blf-process`)“, die Begründung durch „Eingang am `EVALUATE_RULE` bei
nicht leerer Liste, Resultat ohne `decisionId`, Audit, Herkunft des Befehls“.

**F-2 bis F-4, §3, Matrix:** Z10 und C15 ersetzen, Z18 neu

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Z10 | N liest `k` unbestimmt und ergibt keinen Befehl, O liest `k` aus der Ereignisversion und dazu eine offene direkte Position; die fremde Änderung stammt a) von der betroffenen Person, b) allein von einem Dritten; c) kein möglicher Entzug | a) und b) Entzug im Zweifel ohne gescheiterten Versuch, a) mit einer Folgeinstanz, b) ohne; c) `FAILED` mit `PROVENANCE_MISSING` | Unit; E2E für a) | der erste Ausgang nach (5) wird mit N versucht; der Versuch scheitert vorher; Folgeinstanz immer oder nie |
| C15 | N liest `k` unbestimmt, je am `EVALUATE_RULE` und am `APPLY_COMMAND`: a) die Instanz schrieb allein Positionen, die nicht in `k` eingehen; b) Gegenprobe: eine geschriebene Position geht ein, unmittelbar bzw. über ein Zwischenattribut | a) O trägt `k` aus der Ereignisversion, der Entzug wirkt wie bei leerer Liste, am `EVALUATE_RULE` mit `decisionId` der Auswertung auf O; b) der Versuch scheitert wie bisher, kein Entzug und kein Recht (bis slice-643) | Unit | jeder Eintrag lässt den Versuch scheitern; die Liste wird nicht geprüft; nur unmittelbare Eingänge zählen; allein `APPLY_COMMAND` gebaut |
| Z18 | wie Z10 a), der Aktivierungsauftrag für die Regel von `k` ist offen; je am `EVALUATE_RULE` und am `APPLY_COMMAND`; danach fertig und `k` bestimmt | wartet ohne Entzug und ohne gezählten Versuch; danach Wahl mit dem neuen Wert | Unit | der Entzug im Zweifel geht dem Warten vor |

**F-3, §3, Satztabelle:** ergänzen

| Satz | Ausgang |
|---|---|
| (7) Satz 1: „und ist nach (4) nicht zu warten“ | Z18; das Warten selbst: slice-767 |
| (4): eine geschriebene Position geht ein | C15 b) bis slice-643; danach dort |

**DoD-Zeile:** „C15 / Z10 bis Z12, Z18“; dieselben Zellen in §2, zweiter Liefer-Punkt.

**F-1 und F-3, §4, Start:** ersten und zweiten Satz ersetzen

> slice-648, slice-642 und slice-767 liegen in `done/`. Kein Slice in `in-progress/` nennt in §3 `ProcessStandwahl.kt`,
> `ProcessCommandStep.kt` oder `ProcessKernel.kt` (Ort: die Pläne in `in-progress/`).

**`wave-004-kern`, §5:** „slice-648, slice-642 und slice-767 → slice-790“.

**slice-643:** Bei C15 b) endet der gescheiterte Versuch mit dessen Regeln; sein Plan übernimmt die Zelle als Änderung.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| Schnitt nach dem Planreview zu slice-648 | übernommen; Z10 bis Z12 und C15 stehen allein hier |
| Z10 gegen (7): `k` ist auf O nicht offen, O liest aber eine offene Position | getragen: Allein der erste Ausgang nach (5) entfällt, die übrigen gelten |
| Z11 | deckt Resultat ohne `decisionId`, Beleg, Audit und die Neuauswertung am folgenden Befehl; das Resultat ohne `decisionId` führt slice-648 (Z2) ein |
| Z12 vor slice-652 | baubar: Das Setzen des unbestimmten Werts schreibt die Urheber in die Urhebermenge der Position, und im Zweifel zählen die Urheber von N. Offene Einträge trägt slice-652 (B4) |
| Bestandsinstanz ohne Liste | (6) unverändert; der bestehende Eingang weist sie weiter ab |
| Vorgänger slice-641 | über slice-648 gesichert |
| Größe | zwei Liefer-Punkte, etwa sieben Kotlin-Dateien; kein Schnitt nötig |

## Summary

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 3 | 1 | 0 |

**Finding-Klassen:** Datei fehlt, Zustand ohne Zelle, Vorgänger fehlt, Erwartung unvollständig.

## Verdikt

**Baubar nach Einarbeitung** der Wortlaute und nach slice-648, slice-642 und slice-767. In der heutigen Fassung nicht,
wegen F-1 bis F-3. Eine Nachschau ist nicht nötig.

**Übergabe:** an den Planner.

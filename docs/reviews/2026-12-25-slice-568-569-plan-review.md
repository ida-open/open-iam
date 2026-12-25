# Review-Report: slice-568 und slice-569 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Pläne zu slice-568 und slice-569, auf das Offene gekürzt, Commit `9ad47a77f`; Code am Zweig slice-434,
Commit `d37527cc3`, dazu dessen noch nicht committeter Arbeitsstand, soweit genannt.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-388 Nr. 1 a) und d), SPEC-386 Nr. 4 f), Nr. 5, Nr. 8 b) und Nr. 9 a), SPEC-440 Nr. 6 b), SPEC-461 Nr. 6,
  SPEC-004 h) bis j), SPEC-441 Nr. 2 e), SPEC-236 Nr. 5 und Nr. 8
- Pläne zu slice-434, slice-627, slice-628, slice-705, slice-762; wave-004-kern
- Code: `ObjectMutationRights.kt`, `RecalculationRightCheck.kt`, `RecalculationRunner.kt`, `EngineObjectWriter.kt`,
  `ObjectWriteBack.kt`, `RelationExpressionReads.kt`, `Evaluator.kt`, `RecordedFieldForms.kt`,
  `RuleGraphCalculationPreview.kt`, `AssignmentGate.kt`

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation; Aussagen dazu folgen aus dem gelesenen Code.

---

## Antworten auf die drei Fragen

1. **slice-568 Nr. 8, VU-1: zur Hälfte.** Was der endende Vermerk selbst beiträgt, regelt slice-628 neu (dort P1); dafür
   lohnt kein Fall. Dass die Urheber eines anderen Vermerks mitzählen, gilt davor und danach und schützt vor einem
   Recht aus eigener Angabe. Dieser Teil bleibt, als ein Fall.
2. **slice-568, SV-2: eigener Slice, in Welle 5, unmittelbar vor slice-705.** Kein kleiner Zusatz: Zwei Änderungen,
   die nur zusammen einen Vorteil geben, brauchen eine gemeinsame Rechteprüfung. Kein Aufrufer in Welle 4 nutzt es, und
   slice-705 baut als Nächster an derselben Schnittstelle.
3. **slice-569, PF-1: nein, die zweite Regel ist nicht betroffen.** Jede Regel löst ihre Pfade in eigenem Aufruf von
   `resolve` auf, in Neuberechnung, Vorschau, Validierung und Prozessschritt. Der Abbruch wirkt allein innerhalb einer
   Regel, und die scheitert ohnehin am ersten Pfad, weil jeder Knoten gelesen wird. slice-434 begrenzt ihn im
   Arbeitsstand zusätzlich auf die Grenze der Auswertung. Die Erwartung in PF-1 ist für die Neuberechnung aber falsch,
   siehe F-4.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | slice-568, Nr. 6: Eine dritte Stelle fehlt. `AssignmentGate` in `open-iam-access` prüft `END_ASSIGNMENT` selbst und reicht jeden Code weiter. Mit `ACCESS_DENIED` zählt der Prozessschritt dann Versuche und endet in `FAILED`, statt wie bei `POLICY_UNAVAILABLE` ohne Versuch zu warten: Ein Entzug bleibt aus. | SPEC-388 Nr. 1 a) | Plan §3, Dateitabelle und Zelle RC-1; `AssignmentGate.kt` · `checkEnd` | ja — Fall unten | Umfang fehlt im Plan |
| F-2 | MEDIUM | slice-568, SV-2 trägt nur Schreiben und Versionskonflikt. Offen sind die gemeinsame Rechteprüfung über alle Änderungen, dasselbe Objekt zweimal, die Sperrreihenfolge und die Eindeutigkeit untereinander. So gebaut, ließe sich eine Prüfung durch Aufteilen umgehen. | SPEC-440 Nr. 6 b); SPEC-386 Nr. 4 und Nr. 6 | Plan §3, Zelle SV-2; `EngineObjectWriter.kt` · `prepareMutation`, `open` | nein — Schnitt | Slice zu groß |
| F-3 | MEDIUM | slice-569, Nr. 16: Den Zieltyp eines Pfads setzt auch `RecordedFieldForms.kt`. Die Datei fehlt in der Tabelle und in der Rückführung „zu groß“. Bleibt sie unverändert, liest ein festgehaltener Feldwert ein unbekanntes Attribut weiter als fehlend. | SPEC-461 Nr. 6; SPEC-401 Nr. 4 a) (2) | Plan §3 und §4; `RecordedFieldForms.kt` · `recordedPath` | ja — Fall unten | Umfang fehlt im Plan |
| F-4 | MEDIUM | slice-569, PF-1: In der Neuberechnung rechnet die zweite Regel desselben Pakets nicht. Der Fehler der ersten beendet den ganzen Auftrag, und das ist so festgelegt: Er schreibt alle Attribute in einer Mutation, ein Fehler setzt ihn zurück. Der Fall würde rot und führte zu einer falschen Planänderung. | SPEC-004 i) und j) | Plan §3, Zelle PF-1, §6; `RecalculationPreparation.kt` · `calculate` | ja — Fall unten | Erwartung passt nicht zum Zustand |
| F-5 | LOW | slice-568, RC-1: Mit umgesetztem Code darf das Audit das Modell nicht als ausgewertet nennen. Die Stelle entscheidet das heute vor dem Weiterreichen nach dem rohen Code. | SPEC-123, „Ausgewertete Regeln“ | Plan §3, Zelle RC-1; `ObjectMutationRights.kt` · `check` | ja — Fall unten | Zustand ohne Zelle |
| F-6 | LOW | slice-569, TA-1 nennt für das Zurückschreiben kein Ergebnis; es gibt dort keinen Port, der `PERSISTENCE_UNAVAILABLE` meldet. | SPEC-004 h); SPEC-441 Nr. 2 e) | Plan §3, Zelle TA-1; `RecalculationRunner.kt` · `processJob` | ja — Fall unten | Erwartung unvollständig |

## Wortlaut zu slice-568

**F-1 und F-5, §3, Matrix, RC-1 ersetzen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| RC-1 | Nr. 6: Die Prüfung antwortet am Befehl mit `ACCESS_DENIED`; je am Objektport, bei einem Relationsbefehl, am Objektbefehl eines Prozesses und bei `END_ASSIGNMENT` | `POLICY_UNAVAILABLE`, auditiert ohne Angabe eines ausgewerteten Modells, nichts geschrieben; beim Prozess Wiederholung ohne Versuch | Unit | je Stelle: fremder Code weitergereicht; Modell als ausgewertet genannt |

In der Dateitabelle ergänzen:

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/application/open-iam-access/src/main/kotlin/io/github/pt9912/openiam/iam/access/AssignmentGate.kt`, `AssignmentGateTest` | update | derselbe Umgang mit einem anderen Code bei `END_ASSIGNMENT` (Nr. 6) |

**Nr. 8, VU-1 ersetzen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| VU-1 | Nr. 8: zwei Vermerke mit verschiedenen Urhebern; je eine Prüfung, die den einen beendet, und eine, die keinen beendet | die Urheber des anderen Vermerks werden mitgeprüft | Unit | allein die Urheber des geprüften Vermerks zählen |

In §1, Nr. 8, den letzten Satz ersetzen durch:

> VU-1 belegt, dass die Urheber eines anderen Vermerks mitzählen. Welche Urheber der endende Vermerk selbst beiträgt,
> regelt slice-628 neu (P1 dort).

In der Satztabelle zu `SPEC-386` Nr. 9 a) (2) slice-628 neben slice-627 nennen.

**F-2:** SV-2 streichen, ebenso das Risiko in §6 und die Rückführung „zu groß“ dazu. Im Liefer-Punkt „Vertrag von
`ObjectWriter`“ „Mehrere Änderungen und Handelnde“ durch „Mehrere Handelnde“ ersetzen, im Ziel ebenso. In §1 unter
„NICHT in diesem Slice“:

> - Mehrere Änderungen je Aufruf (Nr. 11) — eigener Slice in `wave-005-iam`, unmittelbar vor
>   slice-705: Kein Aufrufer in dieser Welle nutzt sie, und sie
>   brauchen eine gemeinsame Rechteprüfung. Bis dahin weist `ObjectWriter` sie mit `IllegalArgumentException` ab; der
>   KDoc am Vertrag nennt diese Grenze.

Der neue Slice trägt mindestens diese Zellen, Stufe Unit:

| Zelle | Klasse | Erwartung | Rote Mutation |
|---|---|---|---|
| M1 | Anlage und Änderung in einem Aufruf | beide geschrieben, je ein Ereignis und Audit, ein Ergebnis je Änderung in ihrer Folge | allein die erste geschrieben |
| M2 | die zweite scheitert an Version, Form oder Eindeutigkeit, auch gegen die erste | keine von beiden geschrieben | die erste bleibt |
| M3 | zwei Änderungen, jede für sich ohne Vorteil, zusammen zu Gunsten des Handelnden | `OWN_ADVANTAGE_REJECTED`, nichts geschrieben | je Änderung einzeln geprüft |
| M4 | allein die zweite ändert eine rechterelevante Eingabe | Rechtezähler erhöhend gesperrt | Sperrart nach der ersten bestimmt |
| M5 | Objekte in absteigender Folge genannt; dasselbe Objekt zweimal | aufsteigend gesperrt; die Reaktion auf dasselbe Objekt zweimal legt die Spezifikation vor dem Bau fest | Folge der Nennung |

slice-705 bekommt diesen Slice als Startbedingung und nennt ihn dort, wo es für mehrere Änderungen auf slice-568 zeigt.

## Wortlaut zu slice-569

**F-3, §3, Dateitabelle, zweite Zeile:** `RecordedFieldForms.kt` ergänzen; ebenso in §4 bei „zu groß“. Dazu eine Zelle:

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| UA-4 | festgehaltene Eingaben eines Befehlsfelds über einen Pfad mit höchstens einem Ziel, unbekanntes Attribut, mit und ohne Ziel | `EVALUATION_ERROR` | Pfadbild ohne Zieltyp gilt als fehlender Wert | Unit |

Ein Pfadbild ohne Fehler trägt den Zieltyp immer. Er hat keinen Vorgabewert, damit keine Stelle ihn vergisst.

**F-4, PF-1 ersetzen:**

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| PF-1 | Nr. 10: zwei Regeln eines Objekts, je mit eigenem Pfad; der erste nennt mehr Ziele, als seine Relation zulässt; a) Vorschau; b) Neuberechnung, beide in einem Paket; c) Neuberechnung, je in einem eigenen Paket | a) das erste Attribut behält seinen bisherigen Wert, das zweite trägt den neu berechneten; b) der Auftrag schreibt keines und zählt einen Versuch; c) der Auftrag des zweiten Pakets schreibt seinen Wert | a) der Fehler beendet die Vorschau oder gilt für beide; b) das zweite wird allein geschrieben | Unit |

In §6 das Risiko zu PF-1 streichen. In der Satztabelle ergänzt `SPEC-004` i) und j) die Zeile zu PF-1.

**F-6, TA-1, Spalte „Erwartung“ ergänzen:**

> beim Zurückschreiben schreibt er nichts; `PSEUDONYMIZATION_UNAVAILABLE` und `UNAVAILABLE` zählen einen Versuch,
> `CONFLICT` wiederholt die Transaktion, nach `OUTCOME_UNKNOWN` bleibt der Auftrag bis zum Ablauf seiner Lease stehen

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| slice-568: Nr. 9 und Nr. 18 als gebaut | stimmt; BE-1, BE-2 und MG-1 passen zum Code |
| slice-568: SV-1, SV-3, SV-4 | baubar; `restore` und `bootstrap` als Systemakteur stehen schon fest |
| slice-569: Nr. 1, 2, 12, 14, 15, 16 als gebaut | stimmt; VA-1, TV-1, FR-1, FO-1, DZ-1 und SE-1 passen zum Code |
| slice-569: Reihenfolge der Pfade gegen die Reihenfolge der Auswertung | gleich; der zuerst gelesene Fehler ist der gemeldete |
| Reihenfolge 434, 561, 568, 569 | stimmt; slice-762 und slice-642 schließt die Bedingung zu `blf-engine` aus |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Umfang fehlt im Plan (2) · Slice zu groß (1) · Erwartung passt nicht zum Zustand (1) · Zustand ohne
Zelle (1) · Erwartung unvollständig (1)

## Verdikt

**slice-568: baubar nach slice-434 und slice-561**, sobald F-1, F-2, F-5 und VU-1 eingearbeitet sind.

**slice-569: baubar nach slice-568**, sobald F-3, F-4 und F-6 eingearbeitet sind.

Eine weitere Nachschau ist nicht nötig. Der abgespaltene Slice bekommt sein eigenes Planreview.

**Übergabe:** Der Planner arbeitet den Wortlaut ein und legt den Slice zu mehreren Änderungen an.

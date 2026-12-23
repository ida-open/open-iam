# Review-Report: slice-650, Abschnitt 3 und Merge — 2026-12-23

**Review-Art:** Code — geprüft gegen Plan, Entscheidungen und Konventionen (Modul 10 §Drei Review-Arten).

**Gegenstand:** slice-650, Zweig `slice-650`, Diff `4e2101c14..7b3d5c246`: der Merge `d6c4fe737` von `main` und
Abschnitt 3. Die Abschnitte 1 und 2 nur, soweit dieser Teil sie ändert.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein Pfad auf den
> geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-650, §3; Pläne von slice-617 und slice-696, soweit sie diesen Teil berühren
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 5,
  [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md)
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
- SPEC-237 Nr. 4, SPEC-401 Nr. 3 und 4, SPEC-441 Nr. 2 e), SPEC-445, `PSEUDO-E2E-024`
- `AGENTS.md` (Hard Rules)

**Vorgehen:** Diff gelesen, die Konfliktauflösung mit `git show --remerge-diff`. In einer Wegwerfkopie von `7b3d5c246`
liefen `:blf-process:test`, `:blf-engine:test` und `:blf-testing:test`, einmal ohne und sechsmal mit Mutation. Nicht
gefahren: `make gates`, `make integration-test`, `make e2e-embedded`. Der Gate-Nachweis im Arbeitsordner nennt
`6218e42f7`; danach ändert sich nur der Plan.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| G-1 | LOW | Kein Fall hält die Reihenfolge von Eindeutigkeit und Sperre bei aktiver Validierung. Mit vertauschten Zeilen bleiben alle Fälle grün (M5). Die Folge ist gering: Beide Wege enden ohne Wirkung und mit gezähltem Versuch, nur der Code unterscheidet sich. | SPEC-461 Nr. 3 b), SPEC-401 Nr. 4 d) | `ObjectProcessObjectCommands.kt` · `validation.checkProcess(tx, tenantId, typeId)` | ja — Mutation M5 | Reihenfolge zweier Abweisungen ohne Fall |
| G-2 | LOW | Zwei neue Zeilen in `src/main` sind länger als 120 Zeichen. | Reviewer-Skill, „Kotlin-Zeile über 120 Zeichen“ | `Basiskomposition.kt` · `die übrigen Bausteine behalten`; `transactionAttempts = processTransactionAttempts,` | ja — Zeichenzählung | Kotlin-Zeile über 120 Zeichen |
| G-3 | INFO | `processTransactionAttempts` setzt `TRANSACTION_MAX_ATTEMPTS` allein für den Prozesskern. SPEC-445 führt den Wert je Installation. Ohne Angabe gilt überall 5, deshalb entsteht in der ausgelieferten Einstellung keine Abweichung. Siehe Frage 3. | SPEC-445 | `Basiskomposition.kt` · `processTransactionAttempts: Int` | nein | Installationswert nur an einem Baustein |

## Antworten auf die gestellten Fragen

1. **Merge: richtig aufgelöst.**
   - Die Vorbereitung prüft jetzt eigene Vorteile, dann die Eindeutigkeit, dann die Sperre für Typen mit aktiver
     Validierung. Das entspricht SPEC-401 Nr. 4 d) und SPEC-461 Nr. 3 b). Steht die Sperre vor der Vorteilsprüfung,
     werden zwei Fälle rot (M6); für das zweite Paar fehlt ein Fall (G-1).
   - Das KDoc von `ObjectComponent.kt` behält beide Aussagen und beschreibt den Stand richtig.
   - Gegen slice-617: Der Beleg der Ereignisgrundlage hält nur Version und Verweise auf Eingaben fest. Auch bei den nun
     möglichen pseudonymisierten Werten steht dort weder Klartext noch Form. Den Vergleich solcher Werte auf O nimmt der
     Plan für slice-641 aus.
2. **`StepConflicts`: richtig.**
   - Siegelzeile, Suchschlüssel und Token teilen sich eine Wiederholung; ein gewöhnlicher Konflikt dazwischen hebt sie
     nicht auf.
   - Alle Durchläufe zählen gegen dieselbe Höchstzahl, auch über einen Wechsel der Rechtesperre hinweg.
   - Fällt der erste Konflikt in den letzten erlaubten Durchlauf, bleibt `TransactionFailed` unverändert.
   - Fällt der zweite dorthin, gilt `PSEUDONYMIZATION_UNAVAILABLE`, wie am Objektport.
   - Die Mutationen M3 und M4 werden rot.
3. **`processTransactionAttempts`: kann bleiben (G-3).**
   - Anlass ist der Test: Der zweite Lauf von `PSEUDO-E2E-024` (h) verlangt den Wert 1. Der Wert ist aber eine echte
     Einstellung nach SPEC-445, und der Prozesskern weist Werte unter 1 ab.
   - Ein interner Zugang hilft nicht ohne Weiteres: Der Quellsatz `durchstich` sieht interne Teile von `main` nicht. Ein
     eigener Prozesskern im Test prüfte nicht mehr die Verdrahtung der Anwendung.
   - Das KDoc nennt die Grenze. Soll ein Betreiber den Wert setzen können, gehört er an alle Bausteine; das ist ein
     eigener Slice.
4. **`soll.tsv`: passt zum Code.** Neun Einträge ändern sich, einer entfällt mit der inneren Klasse `Conflicts`. Sieben
   betreffen den Prozesskern und folgen aus dem neuen Typ, zwei den Konstruktor der Komposition. `StepConflicts` hat
   keinen eigenen Eintrag. Die Klasse ändert keinen Prozesszustand und liegt außerhalb der Regel des Nachweises.
5. **Gestellte Konflikte mit E: tragfähig.** Eine zweite Transaktion schreibt über die echten Speicher zuerst fest. Die
   Zahl der fremden Einträge und der gezogenen Token zeigt, dass der erste Durchlauf an der Siegelzeile und der zweite
   am Suchschlüssel scheitert. Den Code nach dem Ende prüft der Fall mit E nicht; das tut `StepConflictsTest`, wie der
   Plan es festlegt.
6. **Zwei grün gebliebene Mutationen (P19 mit E): Begründung stimmt.** Nach dem SQL-Fehler scheitert auch jeder Versuch
   mit O in derselben Transaktion, und der umgedeutete Code zählt bis slice-633 genauso. Beide habe ich mit U
   nachgestellt; sie werden rot (M1, M2).

**Mutationen:**

| Nr. | Änderung | Ergebnis |
|---|---|---|
| — | keine | alle Fälle grün |
| M1 | Rückgriff auf O auch bei `TransactionFailed` der Art `UNAVAILABLE` | rot: `ProcessPseudonymStepTest`, Ausfall der Datenhaltung |
| M2 | dieser Fehler wird zu `PSEUDONYMIZATION_UNAVAILABLE` | rot: `ObjectPseudonymProcessTest`, `ObjectPseudonymFailureTest` |
| M3 | Höchstzahl vor dem zweiten Konflikt der Pseudonymisierung geprüft | rot: `StepConflictsTest` |
| M4 | der erste Konflikt der Pseudonymisierung wird nicht gemerkt | rot: `StepConflictsTest`, `ProcessPseudonymStepTest` |
| M5 | Sperre bei aktiver Validierung vor der Eindeutigkeit | **grün**, siehe G-1 |
| M6 | dieselbe Sperre vor der Vorteilsprüfung | rot: `ProcessValidationLockTest`, zwei Fälle |

## Negativbefunde

- `blf/core/blf-process/`: Zählung, Wechsel der Rechtesperre, Fehlerausgang und Klartext im Beleg geprüft — kein Befund.
- `blf/core/blf-engine/`: Konfliktauflösung geprüft — kein Befund außer G-1.
- `blf/testing/blf-testing/`: Fälle am Schritt gelesen; sie nutzen den echten Prozesskern und die echten Objektbefehle —
  kein Befund.
- `referenzanwendung/`: Komposition, Fixture und Fälle mit E gelesen — kein Befund außer G-2 und G-3.
- `harness/sensors/`: Beschreibungen gegen die Fälle gelesen — kein Befund.
- Keine Inline-Suppression im gelesenen Diff.

## Verdikt

**Mergereif.** Kein Befund blockiert. G-1 lässt sich mit einem kurzen Fall in `ProcessValidationLockTest` schließen:
vergebener Wert ohne Vorteil an einem Typ mit aktiver Validierung ergibt `UNIQUENESS_VIOLATED`. Sonst geht er an
slice-696, der die Sperre ersetzt. G-2 kann beim nächsten Anfassen der Datei mitgehen. G-3 verlangt in slice-650 nichts.
Eine Nachschau ist nicht nötig.

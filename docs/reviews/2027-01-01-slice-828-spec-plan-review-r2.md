# Review-Report: slice-828, Nachschau (r2) — 2027-01-01

**Review-Art:** Plan und Spezifikation, Nachschau zu [r1](2027-01-01-slice-828-spec-plan-review.md).

**Gegenstand:** Commits `91ac5b9d5` und `3562916b5`; den zweiten entscheidet der Nutzer

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

**Eingangs-Kontext:** Plan slice-828, `SPEC-646` bis `SPEC-659`,
[LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung), Spezifikation von Open
PEP (gelesen), Report r1

**Grenze:** durch Lesen geprüft; Gates, Tests und Mutationen liefen nicht, außer `make docs-check-host`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-7 | LOW | `report(CONTINUING)` und `report(CLOSED)` sind nach `SPEC-652` Nr. 5 b) erst im Zustand `EXPIRED` abgewiesen. Den setzt die Fristprüfung bis zu 5 s nach `validUntil`; dazwischen wäre der Bericht `ACCEPTED`. `open` und die Tabelle der Codes stellen auf `validUntil` ab. Vorschlag: „in `EXPIRED` oder `validUntil` ≤ jetzt“. | [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) c) | `SPEC-652` · „wenn der Zugriff in `EXPIRED`“ | ja — E-7 mit gesteuerter Uhr | Grenze je Operation verschieden |
| F-8 | LOW | Endet die Nutzung beim Enforcement Point sofort mit der Invalidierung oder an `validUntil`, steht der Zugriff noch in `INVALIDATED` oder `EXPIRED`. Sein `TERMINATION_VERIFIED` ist dann `ACCEPTED` ohne Übergang (Nr. 2, Nr. 5 b)), während Nr. 6 c) den Übergang ohne Einschränkung nennt. Er muss den Bericht nach der Anforderung wiederholen; das steht nirgends. Vorschlag: den Übergang aus beiden Zuständen zulassen oder die Wiederholung nennen. | Maintainability | `SPEC-652` · „Mit beiden Werten geht der Zugriff“ | ja — E-7 | Zwei Stellen, zwei Aussagen |
| F-9 | LOW | Nr. 6 d) sagt nicht, was ein Bericht mit `POSSIBLE` nach einem mit `NONE` bewirkt. Vorschlag: Die Exposition bleibt beendet, der Bericht ist gespeichert. | Maintainability | `SPEC-652` · „Ein weiterer Bericht“ | ja — E-7 | Reihenfolge offen |

Diese Liste nennt, was in die Spezifikation und den Plan gehört; weitere Hinweise für slice-540 gingen direkt an den
Auftraggeber.

## Stand der Findings aus r1

| ID | Stand |
|---|---|
| F-1 | behoben: `SPEC-647` Nr. 6 und `SPEC-652` Nr. 5 nennen je Operation Ergebnis, Ausnahme und Reihenfolge; E-6 bis E-9 prüfen sie |
| F-2 | behoben: Mittel (2) und (3); ein fehlendes Mittel macht den Fall nicht ausführbar |
| F-3, F-4, F-5, F-6 | behoben bzw. als Grenze im Plan genannt |

## Verifizierte Beendigung und verbleibende Exposition (`3562916b5`)

| Frage | Ergebnis |
|---|---|
| Vereinbar mit [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) e), h) und i) | als Lesart ja, zwingend ist sie nicht. e) trennt Maßnahme, Bestätigung und verifizierte Wirkung und verlangt verbleibende Exposition sichtbar und eskaliert; das hält Nr. 6 d). h) berührt sie nicht |
| Gegenstimme im Lastenheft | i) sperrt, bis die „Sicherheitsgrenze“ nachgewiesen ist, und das Negative-Kriterium sagt „bleibt ungewiss; kein verifizierter Erfolg“. `POSSIBLE` deckt auch „weiß es nicht“. Ob die Ungewissheit am Ziel dazugehört, sagt das Lastenheft nicht |
| `NONE` nach `TERMINATED_VERIFIED` | wird angenommen: Nr. 5 b) liefert `ACCEPTED` ohne Übergang, wenn `basedOnSequence` dem Stand aus der vorigen Antwort entspricht |
| Empfehlung | geteilt. Die Sperre schützt den Weg über den Enforcement Point, und eine neue Erlaubnis entsteht allein aus dem aktuellen Stand. Bedingung: Der Nutzer bestätigt die Lesart, am besten mit einem Satz im Lastenheft |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Reihenfolge der Gründe bei `open` | geprüft, ohne Befund: je zwei benachbarte Gründe lassen sich zugleich herstellen |
| Open PEP | geprüft, kein Widerspruch. Nachzuziehen sind dort `evidenceRef` und `residualExposure`, die Bedeutung von `TERMINATION_VERIFIED`, `ReportResult`, `DECISION_BINDING_MISMATCH` als Ausnahme und die Reaktion auf ein abgewiesenes `CLOSED` |
| Startregel | geprüft, ohne Befund: nach slice-824, nicht nach slice-661 |
| Liefer-Punkte, Mutationen | geprüft, ohne Befund: weiter drei, je Zelle eine herstellbare Mutation |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 3 |
| INFO | 0 |

## Verdikt

**Merge-blockierend:** nein für `91ac5b9d5`. `3562916b5` braucht vor dem Bau die Entscheidung des Nutzers; lehnt er ab,
entfallen der Commit, T-7 und P-10. F-7 bis F-9 nimmt der Implementer mit. Eine weitere Runde gibt es nicht.

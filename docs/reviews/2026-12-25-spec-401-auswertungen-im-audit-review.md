# Review-Report: Ausgewertete Regeln im Audit (SPEC-123, SPEC-388, SPEC-401) — 2026-12-25

**Review-Art:** Design — Änderung der Spezifikation gegen Lastenheft und übrige Spezifikation.

**Gegenstand:** `s-303-evaluations.patch` (SHA-256 beginnt mit `534d202b`) und `s-303-vorschau.patch` (`2e4e653d`) auf
`main` `542b907ef` nach `s-641-zwei-wege-r2` und `s-299-grenze-r2`; Vorarbeit zu slice-303, noch nicht committet.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Planreview zu slice-303 und die Planwortlaute des Verfassers
- SPEC-123 „Ausgewertete Regeln“, e) und f), SPEC-386 Nr. 4 und Nr. 5, SPEC-388 Nr. 1, SPEC-401 Nr. 3 und Nr. 4,
  SPEC-404, SPEC-440 Nr. 2 h) und Nr. 6 b), SPEC-456 Nr. 5, SPEC-461 Nr. 2, SPEC-462 Nr. 5 g)
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz)
- `RuleGraphCalculationPreview`, `ModelRightsChangeGuard`, `AuditEvaluation`; `AGENTS.md` (Hard Rules)

**Verfahren:** gelesen. Alle vier Patches lassen sich in dieser Reihenfolge anwenden; `make docs-check` in einer
Wegwerfkopie: Exit 0, 0 Befunde. Kein Test, kein `make gates`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Vorschau nennt nur Einträge für ausgewählte Attribute. Sie wertet aber auch Regeln von Zwischenwerten aus, die niemand ausgewählt hat. Führt ein anderes Paket einen solchen Zwischenwert, fehlt dessen Stand im Audit, obwohl er das Ergebnis bestimmt. | SPEC-123 „nennt jeden Stand, dessen Regeln … ausgewertet wurden“; [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) | Patch Vorschau, SPEC-388 Nr. 1 d) · „je ausgewähltem Attribut“; `RuleGraphCalculationPreview` · `calculateInputs` | ja — V2, ergänzt | Ausgewertete Regel nicht genannt |
| F-2 | LOW | SPEC-123 a) lässt `matchedRuleIds` nur leer, wenn die Regel für jedes Objekt scheitert. SPEC-388 Nr. 1 d) verlangt für die Nennung „ein Ergebnis“. Ergibt die Regel überall einen fehlenden Wert, sagen beide Stellen Verschiedenes. | SPEC-123 a), SPEC-460 Nr. 10 | Patch Vorschau, SPEC-388 Nr. 1 d) | ja — V2, ergänzt | Zwei Stellen verschieden |

## Ersatzwortlaute

**F-1 und F-2**, SPEC-388 Nr. 1 d), Anfang des neuen Absatzes bis „sonst leer.“:

> `evaluations` nennt je Attribut, dessen Regel die Vorschau ausgewertet hat, genau einen Eintrag nach SPEC-123, auch
> für ein nicht ausgewähltes, das als Zwischenwert in ein ausgewähltes eingeht, gleich für wie viele Objekte und wie oft
> sie es vorher, nachher und ohne ruhende Beziehungen rechnet: Paket und Version des aktiven Stands, ohne `decisionId`,
> `matchedRuleIds` mit der rechnenden Regel, wenn ihre Auswertung für mindestens ein Objekt nicht scheiterte, auch mit
> fehlendem Wert, sonst leer.

**Für den Planner**, V2 ergänzen:

- „ein nicht ausgewähltes Attribut aus einem dritten Paket geht als Zwischenwert ein“; Erwartung: ein Eintrag mit dessen
  Stand; rote Mutation: allein ausgewählte Attribute genannt.
- „eine Regel ergibt für jedes Objekt einen fehlenden Wert“; Erwartung: `matchedRuleIds` nennt sie; rote Mutation:
  fehlender Wert gilt als gescheitert.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Regelschritte je Befehl | vollständig: jeder vor dem Befehl auf seinem Weg ausgeführte `EVALUATE_RULE`, auch ohne Treffer und im Zweifel festgehalten. Resultate des verworfenen Kandidaten und eines verlassenen Wegs fehlen zu Recht; die Wahl steht in `PROCESS_STEP_SELECTION` |
| Abweisung eines Befehls | ohne Befund: Der Handler nimmt die Einträge auf. Erfasst `MutationParticipant.rejected` das Ereignis, bekommt er den Entwurf samt `evaluations` |
| Abweisung und Abbruch der Prüfungen | ohne Befund: `Reject`, `LimitExceeded` und `MissingInput` nennen die bis dahin ausgewerteten |
| Befehle einer Activity | ohne Befund: Jeder trägt dieselben Einträge, auch nach der Wiederholung des Abschlusses |
| „Je Änderung einmal“, zwei Stände derselben Regel | kein Verlust: Die Vorschau liest allein aktive Stände, und je Attribut führt höchstens eine Regel es (SPEC-461 Nr. 2 a)). Eine Aktivierung wartet auf den Rechtezähler, den die Transaktion hält. Der gebundene Stand einer Instanz und der eines Neuberechnungsauftrags sind eigene Auswertungen mit eigenem Eintrag |
| Zwei Prüfungen derselben Änderung | ohne Befund: Eine Regel mit Ergebnis steht einmal. Eine überall gescheiterte steht je Prüfung, weil ihr Eintrag die Regel nicht nennt und sich nicht zuordnen lässt |
| Validierungen | unverändert: Zusammengefasst werden allein Einträge der Vorschau und des Modells |
| Keine Werte im Audit | bestätigt: Kennungen von Paket, Version, Entscheidung und Regel, weder Objekt noch Wert |
| Größe | begrenzt durch Regeln und Schritte, nicht durch Objekte |
| Verträge | `ProcessCommandContext` ist intern. `PreviewResult` und `RightsCheck` ändern ihre Form; Signaturstand, Vertragsfälle und Doubles stehen im Plan zu V |
| Decken-Regel | eingehalten |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Ausgewertete Regel nicht genannt · Zwei Stellen verschieden

## Verdikt

**`s-303-evaluations.patch`:** frei.

**`s-303-vorschau.patch`:** merge-blockierend, allein F-1. Mit dem Wortlaut oben ist er frei; eine Nachschau ist dann
nicht nötig.

**Übergabe:** Befunde und Wortlaute gehen an den Verfasser, die Zellen an den Planner. Der Report ersetzt keine
Verifikation.

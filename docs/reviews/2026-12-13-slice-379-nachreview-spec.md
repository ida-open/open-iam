# Review-Report: slice-379 Nachreview Spec — 2026-12-13

**Review-Art:** Design (Spec-Änderung, Nachschau zu V-1 der Verifikation)

**Gegenstand:** Commit `91a5ccdd7` auf Zweig `slice-379` (Kopf `4fe700ea1`), `spec/specification.md`:
`SPEC-441` Nr. 6 i) und eine Historie-Zeile.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-13

**Eingangs-Kontext:**

- slice-379 (Plan, Fälle A1 bis P1) und `docs/reviews/2026-12-13-slice-379-verifikation.md` (Befund V-1)
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md)
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
- `AGENTS.md` (Hard Rules, §3.4 Decken-Regel)

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| — | — | keine | — | — | — | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Lesen: `RecalculationRightCheck` (`blockAccess.of`), `RuleGraphCalculationPreview` (`blocks.find`), `RecalculationScheduler.removeDeletedObjectData` (`portableBlocksOf`, sonst `blocksOf`), `InitialCalculationProof.hasBlock` (`findPortableBlock`, sonst `findBlock`) | geprüft, ohne Befund: jede Stelle liest portabel, wenn der Speicher ihn bietet; die vier Klammerglieder stimmen |
| Aufrufer von `findBlock`, `blocksOf`, `blocks`, `putBlock`, `removeBlock` in den Hauptquellen außerhalb von Port, Adapter und Testkit | geprüft, ohne Befund: die skalaren Aufrufe liegen nur im Zweig ohne Zugang (`RecalculationBlockAccess`, Scheduler, `InitialCalculationProof`) oder sind `removeBlock`; `blocks` ruft die Engine nicht |
| Schreiben | geprüft, ohne Befund: `putBlock`/`putPortableBlock` allein über `RecalculationBlockAccess.put` im Rückschreiben (`RecalculationRightCheck`); die Vorschau schreibt nicht |
| Entfernen | geprüft, ohne Befund: `removeBlock` je Attribut und Version in `RecalculationRightCheck.remove` und im Scheduler; kein portabler Entfernen-Aufruf. „allein" trägt |
| Ohne Zugang, `POLICY_UNAVAILABLE` | geprüft, ohne Befund: `scalarOf` wirft bei Nicht-`TypedValue`; Satz sagt „Schreiben", nicht „Lesen" |
| Decken-Regel | geprüft, ohne Befund: weder Satz noch Historie-Zeile nennen ADR, Slice oder Commit; Verweis geht nur auf `SPEC-441` in derselben Datei |
| Historie | geprüft, ohne Befund: Datum und Änderung, keine Version, kein Verweis nach unten |
| Fälle D1, D2, S1, S2, T1, P1, B3, `PERS-CT-25` | geprüft, ohne Befund: D1 (Löschen, beide Zugänge), D2 (Nachweis der Erstbestimmung), S1/S2 (Schreiben ohne Zugang), B3 (Entfernen im Rückschreiben) tragen je ein Glied; kein Fall widerspricht dem Satz |
| Nachbarstellen `SPEC-441` Nr. 6 i) (Absätze davor), `SPEC-386` Nr. 9, `SPEC-388` Nr. 1 d) | geprüft, ohne Befund: kein Widerspruch; `IllegalStateException` beim skalaren Lesen steht davor und bleibt gültig |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine

## Verdikt

**Merge-blockierend:** nein — V-1 ist behoben; der Satz reicht an keiner Stelle weiter, als der Code trägt.

**Übergabe:** keine Findings. Nicht belegt durch diesen Lauf: das Ergebnis von `make docs-check-host` steht in der
Abgabe des Laufs, nicht in diesem Report.

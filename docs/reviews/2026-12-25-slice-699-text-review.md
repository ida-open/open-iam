# Review-Report: SPEC-401 — Vierter Gegenfall zum Weiterlaufen

**Review-Art:** Spec-Review (Änderung an der Spezifikation vor dem Bau)
**Gegenstand:** `s-699-gegenfall.patch` (SHA-256 `14b856e0…`) auf `c37425f98`; Bau in slice-699
**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6
**Datum:** 2026-12-25

**Zitier-Form:** `SPEC-NNN Nr. n x)` meint die Spezifikation im gepatchten Stand.

## Eingangs-Kontext

- Planreview zu slice-699; SPEC-401 Nr. 4 h) und k), SPEC-460 Nr. 10, SPEC-461 Nr. 4, SPEC-462 Nr. 4.
- [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md).
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g).

**Nicht gefahren:** Tests, `make gates`, d-check. `git apply --check` gegen `main` gelingt.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | „null als Divisor“ steht hier neben „entfernt die Angabe“. In dieser Spezifikation entfernt `null` einen Wert, und ein fehlender Divisor lässt die Auswertung gerade nicht scheitern. Der Leser kann den Fall falsch herum bauen. Die Formulierung stammt aus meinem Planreview. | SPEC-460 Nr. 10 a) | SPEC-401 Nr. 4 h); Historie | ja, R4 | Mehrdeutig |

**Wortlaut zu F-1**, in h) und in der Zeile der Historie „etwa null als Divisor“ ersetzen:

> etwa die Zahl 0 als Divisor

## Antworten auf die Schwerpunkte

- **Herstellbar:** ja, beide Hälften. Ein fehlender Wert an einem Befehlsfeld ist `EVALUATION_ERROR`; an einer Regel
  trifft sie nicht zu. Eine Division durch 0 scheitert auch an der Regel.
- **ADR:** kein Widerspruch. Die Zusage, dass auch ein gescheiterter Regelschritt weiterführt, bleibt.
- **Lastenheft:** kein Widerspruch.

## Summary

HIGH 0 · MEDIUM 0 · LOW 1 · INFO 0

## Verdikt

**Frei: ja.** F-1 beim Einbau übernehmen; keine Nachschau.

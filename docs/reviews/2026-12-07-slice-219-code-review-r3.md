# Review-Report: slice-219 — 2026-12-07

**Review-Art:** Code-Review der Nacharbeit zu F-7 am Konfigurationsminimum.

**Gegenstand:** slice-219, Diff `057378a2..7de8a9de`. Geprüfter Implementierungsstand `7de8a9de`. Der Vergleich mit
`8a702d12` enthält allein den Umbruch und die Kürzung je eines KDoc-Abschnitts.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

> **Zitier-Form.** Der Report zitiert Kennungen, `make <target>` und Baseline-Stellen als Tag und Pfad
> in Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill).
> Das Feld `Pfad` hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [F-7 des zweiten Code-Reviews](2026-12-07-slice-219-code-review-r2.md#findings) und slice-219 §3.
- [SPEC-443](../../spec/specification.md#spec-443--idempotenz-über-commandid) Nr. 7 und
  [SPEC-444](../../spec/specification.md#3-defaults-und-konstanten),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).

---

## Findings

Die Nachschau ergab keine offenen oder neuen Befunde.

| Erstbefund | Ergebnis der Nachschau | Pfad |
|---|---|---|
| F-7 · Wiederholung mit unveränderter Testuhr am Konfigurationsminimum | Behoben. Bei einer Aufbewahrung von einem Tag wiederholt der erste Principal nach 18 Stunden. Die Ablaufprobe nach 30 Stunden trifft die unveränderte Frist von 24 Stunden und die jüngere Aufzeichnung mit einem Alter von 12 Stunden. Verlängert die Wiederholung die alte Frist, bleibt deren Aufzeichnung bis Stunde 42 gültig und die erwartete Zustandsabweisung fehlt. Der separate Test setzt ausdrücklich einen Tag, verlangt `PASS` für das intakte Double und prüft beim fristverlängernden Double genau `009.11` als `FAIL` ohne `ERROR`. | [PseudonymizationRunRepetitionScenarios.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PseudonymizationRunRepetitionScenarios.kt) · `fixture.advance(fixture.commandIdRetention.minus(quarterDay))`, [PseudonymViolationTest.kt](../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/PseudonymViolationTest.kt) · `commandIdRetention = Duration.ofDays(1)` |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Öffentlicher Fall `009.11` und Slice-Plan | Geprüft, ohne Befund. Erfolgreiche Wiederholung und jüngere Aufzeichnung liegen sechs Stunden vor dem alten Ablauf. Die Prüfung der jüngeren Aufzeichnung liegt sechs Stunden danach. Die erneute Verwendung der Kennung folgt einen Tag nach Ablauf. |
| Gegenprobe für eintägige Aufbewahrung | Geprüft, ohne Befund. Positiver Lauf und erwartete Fehlermenge verwenden dieselbe Dauer und denselben öffentlichen Szenariensatz. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein. F-7 ist behoben. Die Nachschau bestätigt auch den in F-2 geprüften Abstand zwischen den
Aufzeichnungen. F-1 bis F-6 bleiben behoben.

**Übergabe:** Dieser Bericht hält die statische Prüfung von `7de8a9de` fest. Ausführung der Gegenproben, erneuerter
gestempelter Vertragsbericht, `make gates` und die Durchstiche des finalen Stands stehen zur gesonderten
Verifikation aus.

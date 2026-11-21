# ADR-0003: Deklarative Ausdruckssprache

**Status:** Proposed

**Datum:** 2026-10-23

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dbqueue), [`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik)

**Schärft:** [`ARC-003`](../../../spec/architecture.md#1-komponenten-übersicht), [`SPEC-006`](../../../spec/spezifikation.md#3-defaults-und-konstanten), [`SPEC-011`](../../../spec/spezifikation.md#4-fehler-codes-und-logging-felder), [`SPEC-043`](../../../spec/spezifikation.md#spec-043--engine-limits), [`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus)

## Kontext

Value Templates müssen sicher und deterministisch sein.

## Entscheidung

Wir wählen **Typisierte, beschränkte DSL mit Positivliste ohne Kunden-Code**.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Keine berechneten Attribute | Einfacher Anfang | Erfüllt langfristige Anpassbarkeit nicht |
| B — Kundenskripte und SQL | Hohe kurzfristige Flexibilität | Risiko durch Kopplung, Sicherheit oder Betrieb |
| **C — Geschlossene DSL** | Entspricht den fachlichen und betrieblichen Leitplanken | Höherer Initialaufwand |

## Konsequenzen

- Positiv: Trennbarkeit, Testbarkeit und nachvollziehbare Architektur.
- Negativ: Zusätzliche Verträge, Tests und Migrationsaufwand.
- Folgepflicht: Entscheidung im ersten vertikalen Slice technisch verifizieren.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Regelpaket-Prüfung | Ungültige oder zyklische Ausdrücke werden vor Publish abgelehnt | `make rule-package-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn ein vertikaler Proof of Concept die gewählte Grenze oder Sicherheitsannahme widerlegt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-10-23 | Proposed | — |

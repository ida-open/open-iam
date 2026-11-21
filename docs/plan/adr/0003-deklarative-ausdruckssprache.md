# ADR-0003: Deklarative Ausdruckssprache

**Status:** Proposed

**Datum:** 2026-10-23

**Autor:** Architekturentwurf

**Bezug:** [Lastenheft](../../../spec/lastenheft.md)

**Schärft:** [Architektur](../../../spec/architecture.md) — ARC-003; [Spezifikation](../../../spec/spezifikation.md)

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
| Geplanter Architektur-/Integrationstest | Ungültige oder zyklische Ausdrücke werden vor Publish abgelehnt | `make arch-check` (noch nicht implementiert) |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn ein vertikaler Proof of Concept die gewählte Grenze oder Sicherheitsannahme widerlegt.

# ADR-0001: Hexagonale Kotlin-Module

**Status:** Proposed

**Datum:** 2026-10-23

**Autor:** Architekturentwurf

**Bezug:** [Lastenheft](../../../spec/lastenheft.md)

**Schärft:** [Architektur](../../../spec/architecture.md) — ARC-007, ARC-008, ARC-009, ARC-010; [Spezifikation](../../../spec/spezifikation.md)

## Kontext

Kopplung an Framework erschwert Tests und Adaptertausch.

## Entscheidung

Wir wählen **Kotlin-Domain/Application/Driving/Driven-Adapter je Service; Gradle-Modulgrenzen**.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Monolithische Frameworkschichten | Einfacher Anfang | Erfüllt langfristige Anpassbarkeit nicht |
| B — Nur Package-Konventionen | Hohe kurzfristige Flexibilität | Risiko durch Kopplung, Sicherheit oder Betrieb |
| **C — Getrennte Gradle-Module** | Entspricht den fachlichen und betrieblichen Leitplanken | Höherer Initialaufwand |

## Konsequenzen

- Positiv: Trennbarkeit, Testbarkeit und nachvollziehbare Architektur.
- Negativ: Zusätzliche Verträge, Tests und Migrationsaufwand.
- Folgepflicht: Entscheidung im ersten vertikalen Slice technisch verifizieren.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Geplanter Architektur-/Integrationstest | Framework-Abhängigkeit in Domain wird erkannt | `make arch-check` (noch nicht implementiert) |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn ein vertikaler Proof of Concept die gewählte Grenze oder Sicherheitsannahme widerlegt.

# ADR-0001: Hexagonale Kotlin-Module

**Status:** Proposed

**Datum:** 2026-10-23

**Autor:** Architekturentwurf

**Bezug:** [`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--randbedingung), [`LH-RB-02`](../../../spec/lastenheft.md#lh-rb-02--randbedingung), [`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung), [ADR-0008](./0008-generischer-framework-kern.md)

**Schärft:** [`ARC-007`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-008`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-009`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-010`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-018`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-020`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-021`](../../../spec/architecture.md#1-komponenten-übersicht), [`SPEC-022`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge), [`SPEC-076`](../../../spec/spezifikation.md#spec-076--modulgraph--und-dependency-inversion-check), [`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix)

## Kontext

Kopplung an Framework erschwert Tests und Adaptertausch.

## Entscheidung

Wir wählen **hexagonale Schichtung (Domain, Application, Driving-/Driven-Ports und -Adapter) im generischen Kern und in den Runtime-/Adapter-Modulen; Gradle-Modulgrenzen**.

Den Zuschnitt des generischen Kerns und seine Trennung von den IAM-/IGA-Modulen legt [ADR-0008](./0008-generischer-framework-kern.md) fest.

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
| Architekturtest | Framework-Abhängigkeit in Domain wird erkannt | `make architecture-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn ein vertikaler Proof of Concept die gewählte Grenze oder Sicherheitsannahme widerlegt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-10-23 | Proposed | — |

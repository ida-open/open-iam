# ADR-0005: OpenTelemetry Collector

**Status:** Proposed

**Datum:** 2026-10-23

**Autor:** Architekturentwurf

**Bezug:** [Lastenheft](../../../spec/lastenheft.md)

**Schärft:** [Architektur](../../../spec/architecture.md) — ARC-012; [Spezifikation](../../../spec/spezifikation.md)

## Kontext

Observability darf keine IAM-Geheimnisse offenlegen.

## Entscheidung

Wir wählen **OTLP-Telemetrie ausschließlich an OTel Collector; Audit separat**.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Keine Telemetrie | Einfacher Anfang | Erfüllt langfristige Anpassbarkeit nicht |
| B — Direkter Export an Anbieter | Hohe kurzfristige Flexibilität | Risiko durch Kopplung, Sicherheit oder Betrieb |
| **C — OTel Collector als Eingang** | Entspricht den fachlichen und betrieblichen Leitplanken | Höherer Initialaufwand |

## Konsequenzen

- Positiv: Trennbarkeit, Testbarkeit und nachvollziehbare Architektur.
- Negativ: Zusätzliche Verträge, Tests und Migrationsaufwand.
- Folgepflicht: Entscheidung im ersten vertikalen Slice technisch verifizieren.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Geplanter Architektur-/Integrationstest | Kein direkter Vendor-Exporter in Services | `make arch-check` (noch nicht implementiert) |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn ein vertikaler Proof of Concept die gewählte Grenze oder Sicherheitsannahme widerlegt.

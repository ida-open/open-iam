# ADR-0005: OpenTelemetry Collector

**Status:** Proposed

**Datum:** 2026-10-23

**Autor:** Architekturentwurf

**Bezug:** [`LH-QA-03`](../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz), [`LH-RB-03`](../../../spec/lastenheft.md#lh-rb-03--randbedingung)

**Schärft:** [`ARC-012`](../../../spec/architecture.md#3-externe-abhängigkeiten), [`SPEC-014`](../../../spec/spezifikation.md#5-metriken-und-tracing-felder), [`SPEC-015`](../../../spec/spezifikation.md#5-metriken-und-tracing-felder), [`SPEC-016`](../../../spec/spezifikation.md#5-metriken-und-tracing-felder)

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
| Architekturtest | Kein direkter Vendor-Exporter in Services | `make architecture-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn ein vertikaler Proof of Concept die gewählte Grenze oder Sicherheitsannahme widerlegt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-10-23 | Proposed | — |

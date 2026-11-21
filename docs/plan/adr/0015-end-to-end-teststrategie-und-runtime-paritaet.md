# ADR-0015: End-to-End-Teststrategie und Runtime-Parität

**Status:** Proposed

**Datum:** 2026-11-20

## Kontext

Unit-, Security-, Contract- und Conformance-Tests beweisen nicht, dass Objektänderung, Regelberechnung, Persistenz, Audit, Outbox, Prozessausführung und Zielsystemwirkung als vollständiger Ablauf zusammenarbeiten. Embedded und Distributed dürfen fachlich nicht auseinanderlaufen. Der Framework-Kern ist IAM-unabhängig.

## Entscheidung

Wir definieren **einen versionierten, generischen E2E-Szenariokatalog** und führen dessen fachliche Fixtures mit zwei Runtime-Harness-Adaptern aus. Embedded ist ohne Kubernetes, Kafka oder Temporal ausführbar; Distributed prüft Services, Broker und zusätzlich ein Kubernetes-Deployment. Assertions prüfen fachliche Endzustände und Nebenwirkungen statt technischer Transportdetails. Pflicht-E2E sind CI-/Release-Gates mit strukturiertem Report und fehlertoleranzfreiem Abdeckungscheck.

## Alternativen

| Option | Vorteile | Nachteile |
|---|---|---|
| Nur Unit-/Integrationstests | Schnell | Keine durchgängige Prozesswirkung |
| Getrennte E2E-Suites je Runtime | Infrastruktur leicht individuell | Fachliche Erwartungen driften auseinander |
| **Gemeinsame Fixtures, zwei Harnesses** | Vergleichbar, generisch, wiederverwendbar | Harness- und Orakelpflege |

## Konsequenzen

- Die Szenarien E2E-001–010 werden nach `SPEC-085` gepflegt; IAM-JML und UI-E2E sind separate Anwendungstests.
- Fehler, Recovery, Idempotenz, Snapshot-Pinning, Security und Audit werden über öffentliche Ports und reale technische Integrationsgrenzen getestet.
- Asynchronität wird zustandsbasiert mit Deadline geprüft, nicht über feste Sleeps.
- Fehlende Tests, Infrastrukturfehler, Paritätsabweichungen oder blockierte Pflichtfälle ergeben keinen grünen Release.
- E2E-010 bleibt bis zur Mandantenentscheidung `BLOCKED`; dies ist ein offener Freigabeentscheid.

## Fitness Functions

`make e2e-embedded`, `make e2e-distributed`, `make e2e-conformance`, `make e2e-report`. Diese Targets sind **spezifiziert, nicht implementiert**. Siehe `SPEC-083` bis `SPEC-090`.

## Re-Evaluierungs-Trigger

Neue Runtime, neue externe Prozesswirkung, geänderte Snapshot-/Transaktionssemantik, neue Mandantenisolation oder nicht deterministische fachliche Parität.

## Geschichte

| Datum | Ereignis |
|---|---|
| 2026-11-20 | Proposed; keine formale Annahme |

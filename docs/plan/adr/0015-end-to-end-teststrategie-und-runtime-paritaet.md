# ADR-0015: End-to-End-Teststrategie und Runtime-Parität

**Status:** Proposed

**Datum:** 2026-11-20

**Bezug:** [`LH-FA-22`](../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-beide-framework-runtimes), [`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--und-release-e2e), [`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), [`LH-QA-22`](../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen)

**Schärft:** [`ARC-037`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-038`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-039`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-040`](../../../spec/architecture.md#1-komponenten-übersicht), [`SPEC-083`](../../../spec/spezifikation.md#spec-083--e2e-szenarioformat) bis [`SPEC-090`](../../../spec/spezifikation.md#spec-090--abgrenzung-und-abnahme)

## Kontext

Unit-, Security-, Contract- und Conformance-Tests beweisen nicht, dass Objektänderung, Regelberechnung, Persistenz, Audit, Outbox, Prozessausführung und Zielsystemwirkung als vollständiger Ablauf zusammenarbeiten. Embedded und Distributed dürfen fachlich nicht auseinanderlaufen. Der Framework-Kern ist IAM-unabhängig.

## Entscheidung

Wir definieren **einen versionierten, generischen E2E-Szenariokatalog** und führen dessen fachliche Fixtures mit zwei Runtime-Harness-Adaptern aus. Embedded ist ohne Kubernetes, Kafka oder Temporal ausführbar; Distributed prüft Services, Broker und zusätzlich ein Kubernetes-Deployment. Assertions prüfen fachliche Endzustände und Nebenwirkungen statt technischer Transportdetails. Pflicht-E2E sind CI-/Release-Gates mit strukturiertem Report und fehlertoleranzfreiem Abdeckungscheck.

## Verglichene Alternativen

| Option | Vorteile | Nachteile |
|---|---|---|
| Nur Unit-/Integrationstests | Schnell | Keine durchgängige Prozesswirkung |
| Getrennte E2E-Suites je Runtime | Infrastruktur leicht individuell | Fachliche Erwartungen driften auseinander |
| **Gemeinsame Fixtures, zwei Harnesses** | Vergleichbar, generisch, wiederverwendbar | Harness- und Orakelpflege |

## Konsequenzen

- Die Szenarien E2E-001–010 werden nach [`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog) gepflegt; IAM-JML und UI-E2E sind separate Anwendungstests.
- Fehler, Recovery, Idempotenz, Snapshot-Pinning, Security und Audit werden über öffentliche Ports und reale technische Integrationsgrenzen getestet.
- Asynchronität wird zustandsbasiert mit Deadline geprüft, nicht über feste Sleeps.
- Fehlende Tests, Infrastrukturfehler, Paritätsabweichungen oder blockierte Pflichtfälle ergeben keinen grünen Release.
- E2E-010 bleibt bis zur Mandantenentscheidung `BLOCKED`; dies ist ein offener Freigabeentscheid.

## Fitness Functions

`make e2e-embedded`, `make e2e-distributed`, `make e2e-conformance`, `make e2e-report`. Stufen und Exit-Codes der Targets legt [`SPEC-088`](../../../spec/spezifikation.md#spec-088--ci-stufen-make-targets-und-exit-codes) fest.

## Re-Evaluierungs-Trigger

Neue Runtime, neue externe Prozesswirkung, geänderte Snapshot-/Transaktionssemantik, neue Mandantenisolation oder nicht deterministische fachliche Parität.

## Geschichte

| Datum | Ereignis |
|---|---|
| 2026-11-20 | Proposed |

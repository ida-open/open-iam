# ADR-0007: Deploymentunabhängige Runtime

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), [`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-und-distributed-runtime), [`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur), [`LH-QA-10`](../../../spec/lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität), [`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--randbedingung)

**Schärft:** [`ARC-011`](../../../spec/architecture.md#3-externe-abhängigkeiten), [`ARC-018`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-020`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-021`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-022`](../../../spec/architecture.md#1-komponenten-übersicht), [`LH-FA-09.a`](../../../spec/spezifikation.md#lh-fa-09a--framework-als-embedded-library), [`LH-FA-11.a`](../../../spec/spezifikation.md#lh-fa-11a--betriebsmodell-konformität), [`SPEC-033`](../../../spec/spezifikation.md#spec-033--embedded-driving-port), [`SPEC-034`](../../../spec/spezifikation.md#spec-034--distributed-driving-port)

## Kontext

[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) bis [`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-und-distributed-runtime) fordern einen eigenständigen Kotlin/JVM-Framework-Kern sowie Embedded- und Distributed-Runtime als vollwertige Betriebsmodelle. Ein ausschließlich auf Kubernetes ausgerichteter Entwurf würde diese Anforderungen nicht erfüllen.

## Entscheidung

Ein einziges generisches Kotlin/JVM-Framework mit Embedded- und Distributed-Runtime; Monolith zuerst als Referenz, Kubernetes als optionales Deployment.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nur Kubernetes | Unabhängige Skalierung | Widerspricht [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) |
| B — Zwei getrennte Engines | Je Runtime optimierbar | Semantikdrift |
| **C — Ein Kern, zwei Adapter-Runtimes** | Konformität und Wiederverwendung | Zusätzliche Adapter- und Testmatrix |

## Konsequenzen

- Positiv: Monolith und Microservices nutzen identische Fachsemantik.
- Negativ: Konformitätstests und lokale Prozess-/Queue-Adapter nötig.
- Folgepflicht: Embedded- und Distributed-Runtime durch dieselbe Konformitätssuite prüfen.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Embedded-Smoke | Keine Kubernetes-/Broker-Abhängigkeit im Embedded-Smoke-Test. | `make embedded-smoke` |
| Konformitätstest | Identische fachliche Ergebnisse in beiden Runtimes. | `make conformance-check` |

## Re-Evaluierungs-Trigger

Wenn Konformitätsabweichungen nicht beherrschbar sind oder ein Referenzbetrieb einen zentralen Remote-Dienst zwingend voraussetzt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |

# ADR-0007: Deploymentunabhängige Runtime

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [Lastenheft](../../../spec/lastenheft.md)

**Schärft:** [Architektur](../../../spec/architecture.md) — ARC-011, ARC-018, ARC-020, ARC-021, ARC-022; [Spezifikation](../../../spec/spezifikation.md)


## Kontext

[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)–11 fordert einen eigenständigen Kotlin/JVM-Framework-Kern sowie Embedded- und Distributed-Runtime als vollwertige Betriebsmodelle. Ein ausschließlich auf Kubernetes ausgerichteter Entwurf würde diese Anforderungen nicht erfüllen. Alle verbleibenden ADRs befinden sich in der Entwurfsphase.

## Entscheidung

Ein einziges generisches Kotlin/JVM-Framework mit Embedded- und Distributed-Runtime; Monolith zuerst als Referenz, Kubernetes als optionales Deployment. Dieser Entwurf entspricht dem Lastenheft v0.3.1; der ADR-Status bleibt bis zur Freigabe Proposed.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nur Kubernetes | Unabhängige Skalierung | Widerspricht [LH-FA-10](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) |
| B — Zwei getrennte Engines | Je Runtime optimierbar | Semantikdrift |
| **C — Ein Kern, zwei Adapter-Runtimes** | Konformität und Wiederverwendung | Zusätzliche Adapter- und Testmatrix |

## Konsequenzen

- Positiv: Monolith und Microservices nutzen identische Fachsemantik.
- Negativ: Konformitätstests und lokale Prozess-/Queue-Adapter nötig.
- Folgepflicht: Embedded- und Distributed-Runtime durch dieselbe Konformitätssuite prüfen.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Geplanter Konformitäts-/Architekturtest | Keine Kubernetes-/Broker-Abhängigkeit im Embedded-Smoke-Test; identische fachliche Ergebnisse in beiden Runtimes. | `make arch-check` / `make conformance-check` (noch nicht implementiert) |

## Re-Evaluierungs-Trigger

Wenn Konformitätsabweichungen nicht beherrschbar sind oder ein Referenzbetrieb einen zentralen Remote-Dienst zwingend voraussetzt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed (Entwurf, keine externe Freigabe) | Lastenheft v0.3.1 |

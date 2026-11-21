# ADR-0017: Open IAM als Library-First IAM-/IGA-Framework

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-26`](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries), [`LH-FA-27`](../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-optionale-betriebsadapter), [`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung), [`LH-QA-26`](../../../spec/lastenheft.md#lh-qa-26--wartbarkeit-iam-publikations--und-kompatibilitätsqualität), [ADR-0007](./0007-deploymentunabhängige-runtime.md), [ADR-0008](./0008-generischer-framework-kern.md), [ADR-0012](./0012-maven-modularisierung-bom-versionierung.md), [ADR-0015](./0015-end-to-end-teststrategie-und-runtime-paritaet.md), [ADR-0016](./0016-identity-provider-und-provisioning-connector-integration.md)

**Schärft:** [`ARC-045`](../../../spec/architecture.md#arc-045--produkt--und-modulgrenze), [`ARC-046`](../../../spec/architecture.md#arc-046--host-owned-embedded-composition), [`ARC-047`](../../../spec/architecture.md#arc-047--server-und-distributed-als-adapter), [`ARC-048`](../../../spec/architecture.md#arc-048--publikations--und-testgrenze), [`SPEC-099`](../../../spec/spezifikation.md#spec-099--primärer-consumer-vertrag) bis [`SPEC-106`](../../../spec/spezifikation.md#spec-106--dependency--sbom--und-security-gates), [`SPEC-110`](../../../spec/spezifikation.md#spec-110--iam-artefaktmatrix), [`SPEC-118`](../../../spec/spezifikation.md#spec-118--library-first-verifikation-und-iam-consumer-e2e)

## Kontext

Die Produktidee ist die direkte Einbettung vollständiger IAM-/IGA-Funktionen in Kotlin-/Java-Kundenanwendungen; `open-iam` ist weder eine eigenständige Plattform noch ein IAM-Server. Der generische BLF-Kern und die beiden Betriebsmodelle bleiben erhalten.

## Entscheidung

1. `open-iam` ist der Projekt-/Produktname und das primäre Produkt ist ein **einbettbares IAM-/IGA-Library-Framework**.
2. IAM-/IGA-Fachmodule sind eigene, veröffentlichbare Maven-Libraries oberhalb des BLF-Kerns; dessen Freiheit von IAM-Wissen legt [ADR-0008](./0008-generischer-framework-kern.md) fest. Abhängigkeiten verlaufen Host → IAM → BLF; niemals BLF → IAM.
3. Embedded ist ein vollständiges, serverloses JVM-Betriebsmodell. Kein separater IAM-Server, Kubernetes, Kafka, Temporal, Spring oder Keycloak ist erforderlich.
4. Server-/REST- und Distributed-Runtimes sind optionale Adapter/Kompositionen derselben Use Cases, keine eigenständigen Fachimplementierungen.
5. Das IAM-BOM (`open-iam-bom`) und das BLF-BOM bleiben logisch getrennt; das BLF-BOM regelt [ADR-0012](./0012-maven-modularisierung-bom-versionierung.md). Eine gemeinsame Kompatibilitäts-/Release-Policy wird vor Veröffentlichung verbindlich definiert.
6. Kotlin- und Java-Consumer-Tests, ABI-/Dependency-Gates und E2E-Parität sind verpflichtende Freigabekriterien.
7. Kundenspezifische Geschäftsregeln bleiben deklarativ im zentralen Catalog; keine beliebigen Skripte/Plugins.

## Alternativen

- Server-First: abgelehnt als Produktpriorität, da zusätzliche Laufzeit erforderlich.
- IAM-Funktionen nur im BLF: abgelehnt, weil der domänenunabhängige Kern damit seine Wiederverwendbarkeit verliert.
- Sofortige Multi-Repository-Aufteilung: nicht erforderlich; ein Monorepo `open-iam` ist zunächst möglich.

## Konsequenzen

Die Produktdokumentation muss Library-First priorisieren. Der IAM-Server ist nicht das Referenzprodukt. Keycloak ist ein optionaler IdP/Connector ([ADR-0016](./0016-identity-provider-und-provisioning-connector-integration.md)). Ein BLF-only-Consumer-Szenario genügt nicht als IAM-Library-Abnahme.

## Offene Entscheidungen

Finale Group-ID, Paketnamen, konkrete Modulgrenzen, BOM-Kompatibilitätsmatrix, Java-/Kotlin-/JDK-Versionen, ABI-Baselines, erster Veröffentlichungsumfang und optionale Server-Distribution.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Architekturtest | Keine Rückkante BLF → IAM und keine technischen Pflichtadapter in den IAM-Kernmodulen ([`SPEC-106`](../../../spec/spezifikation.md#spec-106--dependency--sbom--und-security-gates), [`SPEC-118`](../../../spec/spezifikation.md#spec-118--library-first-verifikation-und-iam-consumer-e2e)). | `make architecture-check` |
| Consumer-/ABI-Gates | Kotlin- und Java-Consumer kompilieren gegen den Release-Kandidaten; öffentliche APIs und binäre Kompatibilität werden gegen Baselines geprüft ([`SPEC-104`](../../../spec/spezifikation.md#spec-104--api--abi--und-consumer-gates)). | `make consumer-smoke`, `make api-compatibility-check` |
| E2E-Parität | Externe Host-Anwendung nutzt IAM-Libraries ohne IAM-Server; Embedded und optionale Distributed-Komposition teilen dieselben Orakel ([`SPEC-105`](../../../spec/spezifikation.md#spec-105--library-first-e2e-oracle), [`SPEC-118`](../../../spec/spezifikation.md#spec-118--library-first-verifikation-und-iam-consumer-e2e)). | `make e2e-embedded`, `make e2e-distributed` |

## Re-Evaluierungs-Trigger

Entscheidung über die IAM-Modulgrenzen ([`SPEC-100`](../../../spec/spezifikation.md#spec-100--iam-modulgrenzen)) oder über Group-ID, Version und Repository des IAM-BOM ([`SPEC-103`](../../../spec/spezifikation.md#spec-103--iam-bom-und-publikation)): Die Entscheidung wird gegen diese ADR geprüft und bestätigt oder durch eine Folge-ADR ersetzt.

# ADR-0017 — Open IAM als Library-First IAM-/IGA-Framework

**Status:** Proposed  
**Datum:** 2026-11-20

## Kontext

Die ursprüngliche Produktidee ist die direkte Einbettung vollständiger IAM-/IGA-Funktionen in Kotlin-/Java-Kundenanwendungen. Frühere Formulierungen als eigenständige Plattform oder IAM-Server waren missverständlich. Der generische BLF-Kern und die beiden Betriebsmodelle bleiben erhalten.

## Vorgeschlagene Entscheidung

1. `open-iam` ist der Projekt-/Produktname und das primäre Produkt ist ein **einbettbares IAM-/IGA-Library-Framework**.
2. IAM-/IGA-Fachmodule und BLF-Kern sind getrennte, veröffentlichbare Maven-Libraries. Abhängigkeiten verlaufen Host → IAM → BLF; niemals BLF → IAM.
3. Embedded ist ein vollständiges, serverloses JVM-Betriebsmodell. Kein separater IAM-Server, Kubernetes, Kafka, Temporal, Spring oder Keycloak ist erforderlich.
4. Server-/REST- und Distributed-Runtimes sind optionale Adapter/Kompositionen derselben Use Cases, keine eigenständigen Fachimplementierungen.
5. IAM-BOM und BLF-BOM bleiben logisch getrennt; gemeinsame Kompatibilitäts-/Release-Policy wird vor Veröffentlichung verbindlich definiert.
6. Kotlin- und Java-Consumer-Tests, ABI-/Dependency-Gates und E2E-Parität sind verpflichtende Freigabekriterien.
7. Kundenspezifische Geschäftsregeln bleiben deklarativ im zentralen Catalog; keine beliebigen Skripte/Plugins.

## Konsequenzen

Die Produktdokumentation muss Library-First priorisieren. Der IAM-Server ist nicht das Referenzprodukt. Keycloak ist ein optionaler IdP/Connector. Ein bestehendes BLF-only-Consumer-Szenario reicht nicht als IAM-Library-Abnahme.

## Alternativen

- Server-First: abgelehnt als Produktpriorität, da zusätzliche Laufzeit erforderlich.
- IAM-Funktionen nur im BLF: abgelehnt, weil der domänenunabhängige Kern damit seine Wiederverwendbarkeit verliert.
- Sofortige Multi-Repository-Aufteilung: nicht erforderlich; ein Monorepo `open-iam` ist zunächst möglich.

## Offene Entscheidungen

Finale Group-ID, Paketnamen, konkrete Modulgrenzen, BOM-Kompatibilitätsmatrix, Java-/Kotlin-/JDK-Versionen, ABI-Baselines, erster Veröffentlichungsumfang und optionale Server-Distribution. Keine Implementierung oder Gate-Ausführung behauptet.

## Verweise

[LH-FA-26](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries)–27, [LH-QA-25](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung)–26, SPEC-099–106, ARC-045–048, ADR-0007/0008/0012/0015/0016.

# ADR-0008: Generischer Framework Kern

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), [`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene), [`LH-RB-04`](../../../spec/lastenheft.md#lh-rb-04--randbedingung), [ADR-0001](./0001-hexagonale-kotlin-module.md)

**Schärft:** [`ARC-018`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-019`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-023`](../../../spec/architecture.md#1-komponenten-übersicht), [`SPEC-025`](../../../spec/spezifikation.md#spec-025--framework-api-und-runtime), [`SPEC-061`](../../../spec/spezifikation.md#spec-061--modul-abhängigkeitsregeln), [`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix)

## Kontext

Das Framework soll auch außerhalb der IAM-/IGA-Domäne verwendbar sein; dafür gliedert sich die Modulstruktur in einen generischen Kern und separate IAM-/IGA-Module.

## Entscheidung

Framework-Core (Domain, Application, Ports) enthält keine IAM-spezifischen Typen oder Framework-/Transportabhängigkeiten. IAM/IGA ist ein separates Modul-Set und eine Referenzanwendung.

Diese ADR präzisiert [ADR-0001](./0001-hexagonale-kotlin-module.md) für den Modulzuschnitt: [ADR-0001](./0001-hexagonale-kotlin-module.md) legt die hexagonale Schichtung fest, diese ADR den generischen Kern und seine Trennung von den IAM-/IGA-Modulen.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — IAM-spezifischer Kern | Wenig Abstraktion | Keine Wiederverwendung |
| B — Universelles Plugin-System | Maximale Erweiterbarkeit | Sicherheitsrisiko und verteilter Code |
| **C — Generischer deklarativer Kern** | Klare Portgrenzen | Sorgfältige generische Modellierung erforderlich |

## Konsequenzen

- Positiv: Wiederverwendbarkeit in anderen Domänen.
- Negativ: Höherer Modellierungsaufwand und API-Versionierung.
- Folgepflicht: Nicht-IAM-Referenzanwendung und Dependency-Tests.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Architekturtest | Generische Module importieren weder IAM noch Spring/Ktor/HTTP/JPA/Kafka/OTel. | `make architecture-check` |

## Re-Evaluierungs-Trigger

Wenn die zweite Referenzdomäne nicht ohne IAM-Abhängigkeiten implementierbar ist.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |

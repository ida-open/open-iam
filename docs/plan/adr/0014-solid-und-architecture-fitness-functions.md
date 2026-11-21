# ADR-0014: SOLID und Architecture Fitness Functions

**Status:** Proposed

**Datum:** 2026-11-20

**Bezug:** [`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln), [`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung), [`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung), [`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität), [`LH-RB-02`](../../../spec/lastenheft.md#lh-rb-02--randbedingung)

**Schärft:** [`ARC-033`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-034`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-035`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-036`](../../../spec/architecture.md#1-komponenten-übersicht), [`LH-FA-20.a`](../../../spec/spezifikation.md#lh-fa-20a--architecture-fitness-functions), [`LH-FA-21.a`](../../../spec/spezifikation.md#lh-fa-21a--gemeinsame-port-contracts-und-abi-gate), [`SPEC-075`](../../../spec/spezifikation.md#spec-075--architecture-rule-record) bis [`SPEC-082`](../../../spec/spezifikation.md#spec-082--negative-architecture-fixtures), [`SPEC-111`](../../../spec/spezifikation.md#spec-111--solid-regelmatrix)

## Kontext

Die Kotlin/JVM-Framework-Module sollen unabhängig von IAM/IGA und Infrastruktur bleiben. Beide Runtimes benötigen dieselben fachlichen Port-Contracts. SOLID als unverbindliche Guideline verhindert keine Architekturdrift.

## Entscheidung

SOLID wird als überprüfbares Architekturprinzip behandelt: Gradle-Modulgraph und verbotene Abhängigkeiten, ArchUnit/Konsist/Detekt, gemeinsame Adapter-Contract-Tests, Kotlin/JVM-ABI-Diff und verbindliche Designreviews. Der fachliche Business Logic Catalog bleibt die einzige autoritative Quelle kundenspezifischer Entscheidungen. Statische Regeln sind notwendige Indikatoren, kein formaler Beweis von SOLID.

## Verglichene Alternativen

| Option | Vorteile | Nachteile |
|---|---|---|
| Nur Coding Guideline | Geringer Aufwand | Nicht zuverlässig durchsetzbar |
| Nur statische Tools | Automatisierbar | SRP/OCP/LSP nicht vollständig beweisbar |
| **Kombinierte Fitness Functions + Contract-Tests + Review** | Nachvollziehbar, überprüfbar | Pflegeaufwand und Reviewdisziplin |

## Konsequenzen

- Neue Module und Ports benötigen dokumentierte Verantwortlichkeiten und Contracts.
- Verbotene Infrastruktur-Abhängigkeiten im Core und Zyklen blockieren Pull Requests.
- Port-Implementierungen werden anhand derselben fachlichen Fixtures geprüft.
- ABI-Brüche erfordern explizite Versions- und Freigabeentscheidung.
- Ausnahmen sind befristet, nachvollziehbar und eng begrenzt.

## Fitness Functions

`make architecture-check`, `make solid-check`, `make contract-test`, `make api-compatibility-check`; Negativfixtures `ARCH-NEG-01` bis `ARCH-NEG-07` ([`SPEC-082`](../../../spec/spezifikation.md#spec-082--negative-architecture-fixtures)). Die Zuordnung von Prinzip, Nachweis und Gate steht in [`SPEC-111`](../../../spec/spezifikation.md#spec-111--solid-regelmatrix).

## Re-Evaluierungs-Trigger

Neue Runtime, neues Port-/Adaptermodell, Änderung der Maven-Publikationsstruktur, neuer ABI-Toolstack oder wiederkehrende false positives.

## Geschichte

| Datum | Ereignis |
|---|---|
| 2026-11-20 | Proposed |

# ADR-0014: SOLID und Architecture Fitness Functions

**Status:** Proposed

**Datum:** 2026-11-20

**Kontext:** Die Kotlin/JVM-Framework-Module sollen unabhängig von IAM/IGA und Infrastruktur bleiben. Beide Runtimes benötigen dieselben fachlichen Port-Contracts. SOLID als unverbindliche Guideline verhindert keine Architekturdrift.

## Entscheidung

SOLID wird als überprüfbares Architekturprinzip behandelt: Gradle-Modulgraph und verbotene Abhängigkeiten, ArchUnit/Konsist/Detekt, gemeinsame Adapter-Contract-Tests, Kotlin/JVM-ABI-Diff und verbindliche Designreviews. Der fachliche Business Logic Catalog bleibt die einzige autoritative Quelle kundenspezifischer Entscheidungen. Statische Regeln sind notwendige Indikatoren, kein formaler Beweis von SOLID.

## Alternativen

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

`make architecture-check`, `make solid-check`, `make contract-test`, `make api-compatibility-check`; Negativfixtures `ARCH-NEG-01` bis `ARCH-NEG-07`. Details: `SPEC-075` bis `SPEC-082` und `SPEC-111`. **Noch nicht implementiert.**

## Re-Evaluierungs-Trigger

Neue Runtime, neues Port-/Adaptermodell, Änderung der Maven-Publikationsstruktur, neuer ABI-Toolstack oder wiederkehrende false positives.

## Geschichte

| Datum | Ereignis |
|---|---|
| 2026-11-20 | Proposed; keine formale Annahme |

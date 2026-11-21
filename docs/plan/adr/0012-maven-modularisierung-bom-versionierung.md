# ADR-0012: Maven-Modularisierung, BOM und Versionierung

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [Lastenheft](../../../spec/lastenheft.md) — [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), [LH-FA-11](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-und-distributed-runtime), [LH-FA-16](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom)–17, [LH-QA-15](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)–16

**Schärft:** [Architektur](../../../spec/architecture.md) — ARC-027–029; [Spezifikation](../../../spec/spezifikation.md) — SPEC-059–066, SPEC-107

## Kontext

Das domänenneutrale Kotlin/JVM Business Logic Framework muss sowohl als eingebettete Bibliothek im modularen Monolithen als auch mit verteilten Adaptern nutzbar sein. Veröffentlichte Artefakte brauchen klare Abhängigkeitsgrenzen, stabile APIs und konsistente Versionen. Interne Gradle-Module und veröffentlichte Maven-Libraries sind nicht identisch.

## Entscheidung (Vorschlag, nicht freigegeben)

1. Ein gemeinsamer Release-Train vergibt eine Version an alle tatsächlich veröffentlichten BLF-Artefakte.
2. Ein öffentliches `blf-bom` (`packaging=pom`) verwaltet über `dependencyManagement` **nur** die im jeweiligen Release publizierten eigenen BLF-Artefakte. Es pinnt keine fremden Framework-BOMs.
3. Kern, Runtimes, optionale Adapter und Testkit sind konzeptionell getrennt; die endgültige Artefaktzahl wird anhand öffentlicher APIs und Abhängigkeitsgrenzen festgelegt. Die 14 Funktionskandidaten plus BOM sind ein Ausgangspunkt, kein verbindliches Releaseversprechen.
4. Der Framework-Kern bleibt frei von IAM-Domänenwissen und von Spring-, Kafka-, Kubernetes- und Datenbanktreiber-Abhängigkeiten; Embedded und Distributed nutzen denselben fachlichen Engine-Kern.
5. Release-Gates prüfen BOM/POM, Modulzyklen, verbotene Abhängigkeiten, API-/Binärkompatibilität, externe Maven-/Gradle-Consumer und Conformance. Unvollständige oder fehlgeschlagene Gates blockieren.
6. Veröffentlichte Koordinaten werden nicht überschrieben; Versions- und Migrationspolitik wird vor der ersten öffentlichen Veröffentlichung festgelegt.

## Verglichene Alternativen

| Option | Vorteil | Nachteil |
|---|---|---|
| Ein einziges Framework-JAR | Einfacher Einstieg | Zieht optionale Technologie-Abhängigkeiten mit; schlechte API-Grenzen |
| Viele einzeln versionierte Libraries ohne BOM | Unabhängige Releases | Hoher Kompatibilitäts- und Upgrade-Aufwand |
| Mehrere BOMs für Core/Distributed | Flexible Versionssätze | Vorzeitig komplex, Konfliktrisiko |
| **Modulare Artefakte + ein BOM + gemeinsamer Release-Train** | Einfache Konsumierung, testbarer konsistenter Satz | Koordinierter Release-Prozess erforderlich |

## Konsequenzen

- Kunden wählen benötigte Runtime/Adapter; das BOM fügt keine JARs automatisch hinzu.
- BOM-Import mit Gradle `platform` ist keine harte Versionssperre; Konflikte müssen separat getestet werden.
- Spring Boot und andere Drittanbieter-BOMs werden nicht durch BLF ersetzt.
- Kotlin-ABI und Java-Interoperabilität brauchen explizite API-Reviews.
- Nicht publizierte Adapter dürfen nicht im BOM stehen.

## Fitness Function (falls maschinell prüfbar)

| Gate | Prüfgegenstand | Geplantes Target |
|---|---|---|
| Modulgrenzen | Zyklen, Kern-/Adapter-Importverbote | `make module-boundary-check` |
| BOM | Exakte Vollständigkeit und existierende Artefaktversionen | `make bom-check` |
| API | JVM-/Kotlin-ABI gegen freigegebenes Baseline-Release | `make api-compat-check` |
| Consumer | Externe Maven-/Gradle-Auflösung, Embedded-Smoke | `make consumer-smoke` |
| Publikation | POM, Metadata, Checksums, Immutability, Provenienz | `make publication-check` |

**Alle Targets sind spezifiziert, nicht implementiert oder ausgeführt.**

## Re-Evaluierungs-Trigger

Unabhängige Release-Zyklen, großer Adapter-Zuwachs, untragbare API-Kopplung, notwendige Drittanbieter-BOM-Steuerung, Breaking Changes oder Wechsel des Kotlin-/JDK-Kompatibilitätsprofils.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed, keine formale Freigabe | Lastenheft v0.5.0 |

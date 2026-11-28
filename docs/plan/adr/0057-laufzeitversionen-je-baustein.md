# ADR-0057: Laufzeitversionen je Baustein

**Status:** Proposed

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:**
[`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle),
[`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[ADR-0012](0012-maven-modularisierung-bom-versionierung.md),
[ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)

**Schärft:** [`SPEC-199`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-064`](../../../spec/spezifikation.md#spec-064--isolierte-verbraucher--und-conformance-tests),
[`SPEC-432`](../../../spec/spezifikation.md#spec-432--integrationen-für-spring-boot-und-micronaut)

## Kontext

[`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle) verlangt die zwei jüngsten
JDK-LTS-Versionen und nimmt allein Integrationen aus, deren Anwendungsframework eine höhere verlangt. Micronaut 5
verlangt Java 25 (Beleg unten). Ohne Festlegung je Baustein hebt die höchste Anforderung eines einzigen Artefakts die
Version für alle an, oder ein Artefakt wird für eine Version übersetzt, die sein Framework nicht lädt.

## Entscheidung

Wir wählen **die ältere der beiden JDK-Versionen als Übersetzungsziel aller Artefakte und eine höhere allein für eine
Integration, deren Anwendungsframework sie verlangt**.

1. **Übersetzungsziel.** Kern, IAM-Module, Adapter, Connectoren, Policy, Testkit und Integrationen ohne höhere
   Anforderung werden für die ältere der beiden JDK-Versionen übersetzt und gegen beide geprüft.
2. **Ausnahme.** `blf-micronaut` wird für Java 25 übersetzt und geprüft. Kein Artefakt, von dem andere abhängen, trägt
   eine Ausnahme; die Integration steht am Rand des Abhängigkeitsgraphen.
3. **Ein Ort.** Die Versionsnummern und die Ausnahmen führt eine Datei der Build-Konfiguration; sie entsteht mit dem
   ersten Build.
4. **Sichtbarkeit.** Die verlangte Version steht in den Metadaten des Artefakts, sodass ein Build mit älterem JDK beim
   Auflösen scheitert, und in der Anwenderdokumentation.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Ältere JDK-Version für alle, höhere allein für die Integration, die sie braucht (gewählt)** | Nutzer ohne Micronaut bleiben auf der älteren Version | Zwei Übersetzungsziele und eine Ausnahme in der Laufzeitmatrix |
| B — Alles ab der jüngsten JDK-Version | Ein Übersetzungsziel, eine Achse weniger | Nutzer der älteren LTS-Version können nichts verwenden; die Anforderung müsste dafür geändert werden |
| C — Ältere Hauptversion von Micronaut, die die ältere JDK-Version unterstützt | Keine Ausnahme | Bindet an eine Hauptversion, deren Pflege nicht belegt ist; Nutzer der aktuellen Version bleiben ohne Integration |

## Konsequenzen

- Positiv: Die Anforderung eines Anwendungsframeworks wirkt nicht auf andere Anwender.
- Negativ: Wer `blf-micronaut` einbindet, braucht Java 25.
- Negativ: Build und Konformitätstest führen für eine Integration eine eigene Achse.
- Folgepflicht: Eine neue Hauptversion eines Anwendungsframeworks wird auf ihre Mindestversionen geprüft, bevor sie
  übernommen wird.

## Fitness Function (falls maschinell prüfbar)

| Prüfung | Erwartung |
|---|---|
| `make consumer-smoke` je Achse ([`SPEC-064`](../../../spec/spezifikation.md#spec-064--isolierte-verbraucher--und-conformance-tests)) | Jedes Artefakt läuft auf jeder von ihm unterstützten JDK-Version; `blf-micronaut` allein ab Java 25 |

## Re-Evaluierungs-Trigger

- Die ältere der beiden JDK-LTS-Versionen erreicht die von der Ausnahme verlangte Version; dann entfällt sie.
- Ein Artefakt außerhalb der Integrationen braucht eine höhere Version.

## Belege

[`belege/0057/`](belege/0057/README.md): verlangte Java-Version in den veröffentlichten Artefakten von Micronaut.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |

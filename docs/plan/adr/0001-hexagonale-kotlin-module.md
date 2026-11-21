# ADR-0001: Hexagonale Kotlin-Module

**Status:** Proposed

**Datum:** 2026-10-23

**Autor:** Architekturentwurf

**Bezug:** [`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--randbedingung), [`LH-RB-02`](../../../spec/lastenheft.md#lh-rb-02--randbedingung), [`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung), [`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene), [ADR-0008](./0008-generischer-framework-kern.md)

**Schärft:** [`ARC-007`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-008`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-009`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-010`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-018`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-020`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-021`](../../../spec/architecture.md#1-komponenten-übersicht), [`SPEC-022`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge), [`SPEC-076`](../../../spec/spezifikation.md#spec-076--modulgraph--und-dependency-inversion-check), [`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix)

## Kontext

[`LH-RB-02`](../../../spec/lastenheft.md#lh-rb-02--randbedingung) schreibt eine hexagonale Architektur mit expliziten Driving und Driven Ports und Adaptern vor. [`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) verlangt, dass Domain-Module von Frameworks, Adaptern sowie Datenbank-, Messaging- und Telemetrie-Clients unabhängig sind, und weist das über eine Abhängigkeitsprüfung des Build-Systems und automatisierte Architekturtests nach; eine bewusst eingeführte verbotene Abhängigkeit muss den Check fehlschlagen lassen. Dieselbe Fachlogik läuft in zwei Betriebsmodellen ([`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--randbedingung): modularer Monolith ohne Kubernetes und optional verteilter Betrieb), die sich nur in Driving- und Driven-Adaptern und im Bootstrap unterscheiden ([`ARC-020`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-021`](../../../spec/architecture.md#1-komponenten-übersicht)). Web-Framework, Persistenz- und Messagingprodukt sind noch nicht entschieden ([Offene Entscheidungen](../../../spec/lastenheft.md#offene-entscheidungen)); die Fachlogik darf an keines davon gebunden sein. Die Architektursicht lässt Abhängigkeiten compile-time nach innen laufen ([Schichten und Constraints](../../../spec/architecture.md#2-schichten-und-constraints)); offen ist, an welcher Stelle der Build diese Richtung erzwingt.

## Entscheidung

Wir wählen **hexagonale Schichtung (Domain, Application, Driving-/Driven-Ports und -Adapter) im generischen Kern und in den Runtime-/Adapter-Modulen; Gradle-Modulgrenzen**.

Domain und Application liegen in Gradle-Modulen ohne Abhängigkeit auf Frameworks, Adapter sowie Datenbank-, Messaging- und Telemetrie-Clients. Driving Adapter rufen Inbound Ports auf, Driven Adapter implementieren Outbound Ports, und das Bootstrap-Modul verdrahtet beide. Abhängigkeiten laufen ausschließlich nach innen; Modulzyklen sind verboten. Ob ein Gradle-Modul als Maven-Artefakt veröffentlicht wird, ist davon getrennt und in [ADR-0012](./0012-maven-modularisierung-bom-versionierung.md) geregelt.

Den Zuschnitt des generischen Kerns und seine Trennung von den IAM-/IGA-Modulen legt [ADR-0008](./0008-generischer-framework-kern.md) fest.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Klassische Framework-Schichten in einem Modul (Controller, Service, Repository) | Framework-Funktionen wie Transaktionsverwaltung und Persistenz-Mapping sind in der Fachlogik direkt nutzbar; an den Schichtgrenzen entsteht kein Mapping | Domain-Typen würden Framework- und Persistenztypen enthalten; die in [`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) geforderte Unabhängigkeit ist so nicht herstellbar, und der Kern wäre an die noch offene Produktwahl gebunden |
| B — Hexagonale Schichtung nur über Package-Konventionen in einem Modul | Ports und Adapter ohne Mehr-Modul-Build; der Zuschnitt lässt sich durch Verschieben von Paketen ändern | Der Compiler lässt jeden Import zu, die Richtung wird erst von einer nachgelagerten Importprüfung erkannt; der Kern ist nicht als eigenes Artefakt ohne Adapter-Klassen auslieferbar, wie es [`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) für einen von Spring, Kafka und Kubernetes freien Kern verlangt |
| C — Vertikale Module je logischer Komponente (Metadata, Object, Calculation, …), jeweils intern geschichtet | Änderungen und Besitz je Komponente gebündelt; der Schnitt könnte dem Distributed-Deployment folgen | Die Aufteilung auf Services ist nicht festgelegt ([`SPEC-122`](../../../spec/spezifikation.md#spec-122--logische-komponenten)) und würde vorweggenommen; die Richtungsregeln müssten je Komponente wiederholt werden, obwohl alle Runtime-Adapter denselben Engine-Kern nutzen ([`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)) |
| **D — Schichtmodule (Domain, Application, Adapter, Bootstrap) mit Gradle-Modulgrenzen** | Gradle erlaubt nur deklarierte Abhängigkeiten: ein verbotener Import wird zum Kompilierfehler, eine verbotene Modulkante vom Modulgraph-Check erkannt ([`SPEC-076`](../../../spec/spezifikation.md#spec-076--modulgraph--und-dependency-inversion-check)); Embedded und Distributed komponieren dieselben Domain- und Application-Module | Jede Adaptergrenze braucht Mapping zwischen Transport- oder Persistenzmodell und Domänenmodell; ein falscher Modulzuschnitt ist teurer zu korrigieren als eine Paketverschiebung, und [`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix) führt den Zuschnitt noch als Kandidatenliste |

## Konsequenzen

- Positiv: Adapter für Web, Persistenz, Messaging und Telemetrie sind austauschbar, ohne Domain oder Application zu ändern; das hält die offenen Produktentscheidungen aus der Fachlogik heraus.
- Positiv: Domain und Application sind ohne Framework-Kontext testbar, und ein Verstoß gegen die Abhängigkeitsrichtung zeigt sich im Build statt im Review.
- Negativ: Das Mapping an den Adaptergrenzen und die Pflege der Port-Verträge sind laufender Aufwand; ein früh gewählter Modulzuschnitt bindet, bis er per Umbau geändert wird.
- Negativ: Modulgrenzen legen die Abhängigkeitsrichtung fest, sie isolieren nicht: Code in derselben JVM ist dadurch nicht abgeschottet ([`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), Out-of-Scope).
- Folgepflicht: Die endgültigen Abhängigkeitskanten werden vor der Implementierung als Build-Regeln festgelegt ([`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix)); die Negativfixtures `ARCH-NEG-01` (Spring-Import im Core) und `ARCH-NEG-02` (zyklische Gradle-Abhängigkeit) aus [`SPEC-082`](../../../spec/spezifikation.md#spec-082--negative-architecture-fixtures) belegen, dass der Check anschlägt.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Architekturtest | Framework-Abhängigkeit in Domain wird erkannt | `make architecture-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn bei der Festlegung der Modulmatrix ([`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix)) oder der Produktentscheidungen für Web-Framework, Persistenz und Messaging ein Adapter nur anschließbar ist, indem ein Port-Vertrag einen Framework- oder Adaptertyp in Domain oder Application führt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-10-23 | Proposed | — |
| 2026-11-21 | Kontext, Alternativen, Konsequenzen und Re-Evaluierungs-Trigger ausgearbeitet | — |

# ADR-0008: Generischer Framework Kern

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [Lastenheft](../../../spec/lastenheft.md)

**Schärft:** [Architektur](../../../spec/architecture.md) — ARC-018, ARC-019, ARC-023; [Spezifikation](../../../spec/spezifikation.md)



## Kontext

Das Framework soll auch außerhalb der IAM-/IGA-Domäne verwendbar sein; die alte servicebezogene Modulstruktur ist nicht ausreichend.

## Entscheidung

Framework-Core (Domain, Application, Ports) enthält keine IAM-spezifischen Typen oder Framework-/Transportabhängigkeiten. IAM/IGA ist ein separates Modul-Set und eine Referenzanwendung.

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
| Geplanter Konformitäts-/Architekturtest | Generische Module importieren weder IAM noch Spring/Ktor/HTTP/JPA/Kafka/OTel. | `make arch-check` / `make conformance-check` (noch nicht implementiert) |

## Re-Evaluierungs-Trigger

Wenn die zweite Referenzdomäne nicht ohne IAM-Abhängigkeiten implementierbar ist.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed (Entwurf, keine externe Freigabe) | Lastenheft v0.3.1 |

# ADR-0009: Zentraler Business Logic Catalog

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik), [`LH-QA-11`](../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz), [`LH-RB-04`](../../../spec/lastenheft.md#lh-rb-04--randbedingung)

**Schärft:** [`ARC-019`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-023`](../../../spec/architecture.md#1-komponenten-übersicht), [`LH-FA-12.a`](../../../spec/spezifikation.md#lh-fa-12a--autoritativer-business-logic-catalog), [`SPEC-027`](../../../spec/spezifikation.md#spec-027--regelpaket), [`SPEC-029`](../../../spec/spezifikation.md#spec-029--decision-trace), [`SPEC-035`](../../../spec/spezifikation.md#spec-035--geschäftslogik-verbot-in-adaptern)

## Kontext

Fachliche Logik darf nicht über Connectoren, externe Services und Prozessdefinitionen verteilt werden. Zugleich darf ein zentraler Netzwerkdienst kein Monolith-Zwang sein.

## Entscheidung

Logisch autoritativer, versionierter Katalog und eine gemeinsame deklarative Engine. Auswertungen pinnen unveränderliche Snapshots. Technische Adapter führen Entscheidungen aus, implementieren sie nicht.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Logik in Services | Lokale Freiheit | Drift und geringe Nachvollziehbarkeit |
| B — Zentraler Remote-Regeldienst | Ein Ausführungspunkt | Verfügbarkeit und Latenz als Engpass |
| **C — Logisch zentral, lokal auswertbar** | Eine Semantik und kein Netzwerkzwang | Snapshot-Distribution und Governance nötig |

## Konsequenzen

- Positiv: Impact-Analyse und reproduzierbare Entscheidungen.
- Negativ: Versionierung und Regelabhängigkeiten werden anspruchsvoller.
- Folgepflicht: Simulation, Trace, Snapshot-Pinning, Review-Gate.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Regelpaket-Prüfung | Keine ausführbare Kundenlogik; veröffentlichte Snapshots sind unveränderlich. | `make rule-package-check` |
| Architekturtest | Keine kundenspezifischen Decisions in Adaptern. | `make architecture-check` |
| E2E-Szenario | Snapshot-Pinning: Ein laufender Request bleibt an die Version bei Start gebunden. | `make e2e-embedded` / `make e2e-distributed` |

## Re-Evaluierungs-Trigger

Wenn eine Regel nicht zentral erklärt oder über die Abhängigkeitsanalyse gefunden werden kann.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |

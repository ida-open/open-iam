# ADR-0009: Zentraler Business Logic Catalog

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [Lastenheft](../../../spec/lastenheft.md)

**Schärft:** [Architektur](../../../spec/architecture.md) — ARC-019, ARC-023; [Spezifikation](../../../spec/spezifikation.md)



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
| Geplanter Konformitäts-/Architekturtest | Keine ausführbare Kundenlogik, Snapshot-Pinning, keine kundenspezifischen Decisions in Adaptern. | `make arch-check` / `make conformance-check` (noch nicht implementiert) |

## Re-Evaluierungs-Trigger

Wenn eine Regel nicht zentral erklärt oder über die Abhängigkeitsanalyse gefunden werden kann.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed (Entwurf, keine externe Freigabe) | Lastenheft v0.3.1 |

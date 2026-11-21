# ADR-0010: Transaktionaler Embedded Betrieb

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [Lastenheft](../../../spec/lastenheft.md)

**Schärft:** [Architektur](../../../spec/architecture.md) — ARC-002, ARC-020, ARC-022; [Spezifikation](../../../spec/spezifikation.md)



## Kontext

Die Embedded Runtime benötigt Crash-Recovery und zuverlässige Nachberechnung ohne externen Broker; ADR-0006 ist Proposed und noch nicht verbindlich freigegeben.

## Entscheidung

Ein UnitOfWork-Port garantiert atomaren Commit von Objekt-/Relationsmutation, Audit, Outbox und persistentem Recalculation-Auftrag. Nachgelagerte Verarbeitung ist idempotent und wiederaufnehmbar.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — In-Memory-Queue | Einfach | Auftragsverlust bei Crash |
| B — Direkter Publish vor Commit | Niedrige Latenz | Inkonsistenz bei Rollback |
| **C — Persistente lokale Outbox/Queue** | Wiederanlauf und atomare Grenzen | Zusätzliche Persistenz- und Retry-Logik |

## Konsequenzen

- Positiv: produktionsfähiger Monolith ohne Kafka.
- Negativ: Datenbankgebundene Transaktionsadapter müssen korrekt getestet werden.
- Folgepflicht: Crash-/Rollback- und Duplikat-Fault-Injection.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Geplanter Konformitäts-/Architekturtest | Crash nach Commit verliert keine Aufträge; Rollback publiziert keine fachlichen Events. | `make arch-check` / `make conformance-check` (noch nicht implementiert) |

## Re-Evaluierungs-Trigger

Wenn der Host keine geeignete transaktionale Persistenz bereitstellen kann.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed (Entwurf, keine externe Freigabe) | Lastenheft v0.3.1 |

# ADR-0010: Transaktionaler Embedded Betrieb

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), [`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), [`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur), [ADR-0006](./0006-transaktionale-outbox.md)

**Schärft:** [`ARC-002`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-020`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-022`](../../../spec/architecture.md#1-komponenten-übersicht), [`LH-FA-10.a`](../../../spec/spezifikation.md#lh-fa-10a--transaktionaler-monolith), [`SPEC-004`](../../../spec/spezifikation.md#spec-004--recalculation-job), [`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox), [`SPEC-037`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)

## Kontext

Die Embedded Runtime benötigt Crash-Recovery und zuverlässige Nachberechnung ohne externen Broker; die Outbox-Entscheidung aus [ADR-0006](./0006-transaktionale-outbox.md) gilt hier fort.

## Entscheidung

Die lokal-atomare Outbox gilt nach [ADR-0006](./0006-transaktionale-outbox.md). Ein UnitOfWork-Port erweitert diese Grenze: Er garantiert den atomaren Commit von Objekt-/Relationsmutation, Audit und persistentem Recalculation-Auftrag gemeinsam mit der Outbox. Nachgelagerte Verarbeitung ist idempotent und wiederaufnehmbar.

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
| Embedded-Smoke | Crash nach Commit verliert keine Aufträge; Rollback publiziert keine fachlichen Events. | `make embedded-smoke` |

## Re-Evaluierungs-Trigger

Wenn der Host keine geeignete transaktionale Persistenz bereitstellen kann.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |

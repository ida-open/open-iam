# ADR-0006: Transaktionale Outbox

**Status:** Proposed

**Datum:** 2026-10-23

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), [`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf)

**Schärft:** [`ARC-002`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-009`](../../../spec/architecture.md#1-komponenten-übersicht), [`LH-FA-02.a`](../../../spec/spezifikation.md#lh-fa-02a--objektänderung), [`LH-FA-10.a`](../../../spec/spezifikation.md#lh-fa-10a--transaktionaler-monolith), [`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox), [`SPEC-094`](../../../spec/spezifikation.md#spec-094--outbox-wiederholung-und-konvergenz)

## Kontext

Kein Eventverlust nach bestätigter Mutation.

## Entscheidung

Wir wählen **Objektänderung und Outbox in einer lokalen Transaktion**.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Best-effort Publish | Einfacher Anfang | Erfüllt langfristige Anpassbarkeit nicht |
| B — Verteilte Transaktionen | Hohe kurzfristige Flexibilität | Risiko durch Kopplung, Sicherheit oder Betrieb |
| **C — Transactional Outbox mit idempotentem Consumer** | Entspricht den fachlichen und betrieblichen Leitplanken | Höherer Initialaufwand |

## Konsequenzen

- Positiv: Trennbarkeit, Testbarkeit und nachvollziehbare Architektur.
- Negativ: Zusätzliche Verträge, Tests und Migrationsaufwand.
- Folgepflicht: Entscheidung im ersten vertikalen Slice technisch verifizieren.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Embedded-Smoke | Crash nach Commit verliert kein Event | `make embedded-smoke` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn ein vertikaler Proof of Concept die gewählte Grenze oder Sicherheitsannahme widerlegt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-10-23 | Proposed | — |

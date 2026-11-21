# ADR-0006: Transaktionale Outbox

**Status:** Proposed

**Datum:** 2026-10-23

**Autor:** Architekturentwurf

**Bezug:** [Lastenheft](../../../spec/lastenheft.md)

**Schärft:** [Architektur](../../../spec/architecture.md) — ARC-002, ARC-009; [Spezifikation](../../../spec/spezifikation.md)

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
| Geplanter Architektur-/Integrationstest | Crash nach Commit verliert kein Event | `make arch-check` (noch nicht implementiert) |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn ein vertikaler Proof of Concept die gewählte Grenze oder Sicherheitsannahme widerlegt.

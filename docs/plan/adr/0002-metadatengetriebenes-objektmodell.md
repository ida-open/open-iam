# ADR-0002: Metadatengetriebenes Objektmodell

**Status:** Proposed

**Datum:** 2026-10-23

**Autor:** Architekturentwurf

**Bezug:** [Lastenheft](../../../spec/lastenheft.md)

**Schärft:** [Architektur](../../../spec/architecture.md) — ARC-001, ARC-002; [Spezifikation](../../../spec/spezifikation.md)

## Kontext

Kunden benötigen freie Objekttypen ohne Codeänderung.

## Entscheidung

Wir wählen **Versionierte deklarative Schemata mit unveränderlichen veröffentlichten Snapshots**.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Starres relationales Modell | Einfacher Anfang | Erfüllt langfristige Anpassbarkeit nicht |
| B — Beliebige Plugins und Skripte | Hohe kurzfristige Flexibilität | Risiko durch Kopplung, Sicherheit oder Betrieb |
| **C — Validierte deklarative Metadaten** | Entspricht den fachlichen und betrieblichen Leitplanken | Höherer Initialaufwand |

## Konsequenzen

- Positiv: Trennbarkeit, Testbarkeit und nachvollziehbare Architektur.
- Negativ: Zusätzliche Verträge, Tests und Migrationsaufwand.
- Folgepflicht: Entscheidung im ersten vertikalen Slice technisch verifizieren.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Geplanter Architektur-/Integrationstest | Schema-Änderung ohne Applikationsdeployment | `make arch-check` (noch nicht implementiert) |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn ein vertikaler Proof of Concept die gewählte Grenze oder Sicherheitsannahme widerlegt.

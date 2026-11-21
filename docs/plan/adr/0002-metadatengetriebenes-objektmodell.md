# ADR-0002: Metadatengetriebenes Objektmodell

**Status:** Proposed

**Datum:** 2026-10-23

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--dynamische-objektmodelle), [`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration)

**Schärft:** [`ARC-001`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-002`](../../../spec/architecture.md#1-komponenten-übersicht), [`LH-FA-01.a`](../../../spec/spezifikation.md#lh-fa-01a--schema-publish), [`SPEC-001`](../../../spec/spezifikation.md#spec-001--objektinstanz), [`SPEC-002`](../../../spec/spezifikation.md#spec-002--schema-snapshot)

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
| Regelpaket-Prüfung | Schema-Änderung ohne Applikationsdeployment | `make rule-package-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn ein vertikaler Proof of Concept die gewählte Grenze oder Sicherheitsannahme widerlegt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-10-23 | Proposed | — |

# ADR-0011: Threat Modeling und Security Architecture

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [Lastenheft](../../../spec/lastenheft.md) — [LH-FA-13](../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling) bis [LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), [LH-QA-12](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) bis [LH-QA-14](../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler)

**Schärft:** [Architektur](../../../spec/architecture.md) — ARC-024 bis ARC-026; [Spezifikation](../../../spec/spezifikation.md) — SPEC-039 bis SPEC-050

## Kontext

Das Business Logic Framework entscheidet über privilegierte Identitäts- und Berechtigungsänderungen. Die Embedded Runtime teilt sich eine JVM mit dem Host; die Distributed Runtime besitzt zusätzliche Netzwerk-, Broker- und Service-Identitätsgrenzen. Manipulierte deklarative Regeln können auch ohne ausführbaren Kundencode Privilegien verändern. Sicherheitsanforderungen ohne systematische Bedrohungsanalyse sind nicht überprüfbar.

## Entscheidung

Wir verwenden **STRIDE pro Datenfluss und Trust Boundary**, pflegen einen versionierten Threat- und Maßnahmenkatalog und führen bei sicherheitsrelevanten Architekturänderungen ein verpflichtendes Security-Impact-Review durch. Regelpaket-Freigaben benötigen Integritätsnachweis und Trennung von Erstellung/Freigabe. Kritische und hohe offene Risiken blockieren die Freigabe, sofern keine dokumentierte, befristete und autorisierte Risikoakzeptanz vorliegt.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Einmaliges Security-Dokument | Geringer initialer Aufwand | Veraltet schnell, kein Änderungs-Gate |
| B — Nur automatisierte Scanner | Gut automatisierbar | Geschäftslogik- und Architekturmissbrauch nicht ausreichend abgedeckt |
| **C — STRIDE + versioniertes Risikoregister + Security-Review-Gate** | Nachvollziehbar und für beide Runtimes geeignet | Pflege- und Reviewaufwand |

## Konsequenzen

- Sicherheitsrelevante Datenflüsse, Rollen und Trust Boundaries werden vor Freigabe überprüft.
- Jede Bedrohung besitzt ID, Owner, Risiko, Gegenmaßnahme und Negativtest.
- Monolith und Distributed Runtime erhalten gemeinsame und spezifische Bedrohungsszenarien.
- Ein gemeinsamer JVM-Prozess ist keine Sicherheitsisolierung.
- Security Owner, Risiko-Matrix und technische Gate-Implementierung sind noch offen.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Geplanter Modell-/Referenzchecker | Alle DFDs/Trust Boundaries/Threats referenziert, Pflichtfelder ausgefüllt, offene kritische/hohe Risiken geprüft | `make threat-model-check` (noch nicht implementiert) |
| Geplante Security-Negativtests | AuthZ, Regelpaket-Tampering, Replay, Redaction, Ressourcenlimits, SoD | `make security-negative-test` (noch nicht implementiert) |

## Re-Evaluierungs-Trigger

Neue privilegierte Regeloperation, neue Trust Boundary, Änderung des Mandantenmodells, Connector-Klassen mit erweitertem Secret-Zugriff oder neue Runtime-Isolationsgarantie.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed; keine formale Freigabe | Lastenheft v0.4.0 |

## Verifikationsergänzung (2026-11-20)

`SPEC-051` bis `SPEC-058` definieren Fixture-/Report-Verträge, Runtime-Matrix, CI-Stufen, Exit-Codes und Risikoakzeptanz. ADR bleibt **Proposed**. Die Make-Targets sind weiterhin nicht implementiert.

# ADR-0011: Threat Modeling und Security Architecture

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-13`](../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling), [`LH-FA-14`](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), [`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), [`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates), [`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-und-privilegientrennung), [`LH-QA-14`](../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler)

**Schärft:** [`ARC-024`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-025`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-026`](../../../spec/architecture.md#1-komponenten-übersicht), [`LH-FA-13.a`](../../../spec/spezifikation.md#lh-fa-13a--versioniertes-threat-model-und-review-gate), [`LH-FA-14.a`](../../../spec/spezifikation.md#lh-fa-14a--sicherer-regelpaket-lifecycle), [`LH-FA-15.a`](../../../spec/spezifikation.md#lh-fa-15a--security-enforcement), [`SPEC-039`](../../../spec/spezifikation.md#spec-039--threat-record) bis [`SPEC-058`](../../../spec/spezifikation.md#spec-058--abnahmekriterien-und-review-grenzen), [`SPEC-112`](../../../spec/spezifikation.md#spec-112--threat-model-scope-assets-datenflüsse-und-trust-boundaries) bis [`SPEC-114`](../../../spec/spezifikation.md#spec-114--security-review-prozess)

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
- Security Owner und Risiko-Matrix sind als offene Entscheidung in [`SPEC-114`](../../../spec/spezifikation.md#spec-114--security-review-prozess) geführt.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Modell-/Referenzchecker | Alle DFDs/Trust Boundaries/Threats referenziert, Pflichtfelder ausgefüllt, offene kritische/hohe Risiken geprüft | `make threat-model-check` |
| Security-Negativtests | AuthZ, Regelpaket-Tampering, Replay, Redaction, Ressourcenlimits, SoD | `make security-negative-test` |

Fixture- und Report-Verträge, Runtime-Matrix, Gate-Stufen, Exit-Codes und Risikoakzeptanz der Targets legen [`SPEC-051`](../../../spec/spezifikation.md#spec-051--gemeinsamer-security-fixture-vertrag) bis [`SPEC-058`](../../../spec/spezifikation.md#spec-058--abnahmekriterien-und-review-grenzen) fest.

## Re-Evaluierungs-Trigger

Neue privilegierte Regeloperation, neue Trust Boundary, Änderung des Mandantenmodells, Connector-Klassen mit erweitertem Secret-Zugriff oder neue Runtime-Isolationsgarantie.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |
| 2026-11-20 | Fixture-/Report-Verträge, Runtime-Matrix, CI-Stufen, Exit-Codes und Risikoakzeptanz der Security-Gates durch [`SPEC-051`](../../../spec/spezifikation.md#spec-051--gemeinsamer-security-fixture-vertrag) bis [`SPEC-058`](../../../spec/spezifikation.md#spec-058--abnahmekriterien-und-review-grenzen) festgelegt | — |

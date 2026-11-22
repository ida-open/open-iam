# ADR-0022: Mandanten- und Installationsmodell

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--und-release-e2e), [`LH-QA-07`](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), [`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle), [ADR-0002](0002-metadatengetriebenes-objektmodell.md), [ADR-0011](0011-threat-modeling-und-security-architecture.md)

**Schärft:** [`ARC-037`](../../../spec/architecture.md#1-komponenten-übersicht), [`SPEC-042`](../../../spec/spezifikation.md#spec-042--security-context), [`SPEC-053`](../../../spec/spezifikation.md#spec-053--runtime-abdeckungsmatrix), [`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel), [`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog), [`SPEC-095`](../../../spec/spezifikation.md#spec-095--berechtigungs--und-mandantengrenzen), [`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister)

## Kontext

[`LH-QA-07`](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) verlangt, dass ein nicht autorisierter Akteur keine fremden Objekte liest, und [`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--und-release-e2e) fordert einen Pflichtfall zur Mandantentrennung. Der Auftraggeber legt die Single-Tenant-Installation als Grundmodell fest: Eine Installation gehört genau einem Mandanten. Offen ist die Umsetzung im Framework: Ob der Kern ein Mandantenkonzept kennt, wo die Trennung durchgesetzt wird und welche Rolle `tenantScope` im Sicherheitskontext spielt ([`SPEC-042`](../../../spec/spezifikation.md#spec-042--security-context)), bestimmt Schema, Persistenz, Regelpakete und Testaufbau jeder Runtime.

Entscheidungsdruck: Ein Mandantenkonzept im Kern wäre ein IAM-fremdes Fachkonzept im generischen Framework ([ADR-0008](0008-generischer-framework-kern.md)), und jede Shared-Variante verschiebt die Isolationsgarantie von der Infrastruktur in jede Abfrage.

## Entscheidung

Wir wählen die **Single-Tenant-Installation: Mandanten werden durch getrennte Installationen mit eigener Persistenz getrennt, der Kern kennt kein Mandantenkonzept, und `tenantScope` bleibt eine optionale Erweiterung des Sicherheitskontexts** ([`SPEC-042`](../../../spec/spezifikation.md#spec-042--security-context)).

1. Eine Installation (Datenbank, Outbox, Audit, Regelpakete, Schlüssel) gehört genau einem Mandanten; es gibt keinen Zugriffspfad zwischen Installationen.
2. `tenantScope` ist optional. Ist für die Installation ein Mandant konfiguriert, weist die Autorisierung einen Kontext mit abweichendem `tenantScope` mit `ACCESS_DENIED` ab; ohne konfigurierten Mandanten wird er nicht ausgewertet. Er wird nie aus Hostnamen oder Tokenclaims abgeleitet ([`SPEC-095`](../../../spec/spezifikation.md#spec-095--berechtigungs--und-mandantengrenzen)).
3. Ein Keycloak-Realm ist nicht automatisch ein Mandant ([`SPEC-095`](../../../spec/spezifikation.md#spec-095--berechtigungs--und-mandantengrenzen)).
4. `E2E-010` und `SEC-12` prüfen zwei getrennte Installationen A und B mit einem Principal, der nur in A berechtigt ist ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog), [`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Shared Multi-Tenancy mit Mandantenspalte in einer Datenbank | Ein Betrieb für alle Mandanten, geringste Infrastrukturkosten | Jede Abfrage, jeder Index und jedes Ereignis muss den Mandanten tragen; ein vergessener Filter ist ein Datenleck ([`THR-012`](../../../spec/spezifikation.md#spec-113--stride-risikoregister)); der Kern erhält ein Fachkonzept, das er sonst nicht braucht |
| B — Ein Schema je Mandant in einer gemeinsamen Datenbank | Trennung auf Schema-Ebene, ein Datenbankbetrieb | Migrationen ([`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration)) laufen je Schema; Ausfall und Last teilen sich alle Mandanten; Outbox und Audit müssen je Schema getrennt geführt werden |
| C — Eine Runtime mit mandantenabhängigem Routing auf getrennte Datenbanken | Trennung der Daten, ein Prozess für viele Mandanten | Eine JVM bedient mehrere Mandanten: Modulgrenzen sind keine Sandbox ([`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)), und ein Fehler im Routing legt die Mandanten offen |
| **D — Single-Tenant-Installation, `tenantScope` optional** | Isolation durch Infrastruktur statt durch Code; der Kern bleibt mandantenfrei; Regelpakete, Schlüssel und Snapshots gelten je Installation | Betrieb und Ressourcen je Mandant; ein Auftraggeber mit vielen kleinen Mandanten trägt höhere Kosten; mehrere Mandanten in einer Installation sind nicht zugesagt |

## Konsequenzen

- Positiv: Die Trennung ist eine Eigenschaft des Betriebs und mit dem Isolationsfall nachweisbar, ohne dass der Kern ein Mandantenkonzept braucht.
- Positiv: Typdefinitionen, Snapshots und Regelpakete ([ADR-0002](0002-metadatengetriebenes-objektmodell.md)) gelten je Installation und bleiben global innerhalb dieser.
- Negativ: Betrieb, Migration und Sicherung laufen je Installation; Shared Multi-Tenancy ist ausdrücklich nicht zugesagt ([`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--und-release-e2e)).
- Negativ: Der Testaufbau von `E2E-010` braucht zwei Installationen mit eigener Persistenz.
- Folgepflicht: Ein Host, der `tenantScope` setzt, konfiguriert den Mandanten der Installation; die Konfiguration wird beim Start validiert.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeugklassen: [ADR-0014](0014-solid-und-architecture-fitness-functions.md)) | Kein Modul des Kerns und der IAM-Domänenmodule führt ein Mandantenkonzept außer dem optionalen `tenantScope` des Sicherheitskontexts ([`SPEC-042`](../../../spec/spezifikation.md#spec-042--security-context)) | `make architecture-check` |
| E2E | `E2E-010`: Zugriff über die Installationsgrenze verweigert, ohne Datenleck, Mutation oder Ereignis ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |
| Security-Negativtest | `SEC-12`: abweichender `tenantScope` bei konfiguriertem Mandanten wird mit `ACCESS_DENIED` abgewiesen ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der Auftraggeber mehrere Mandanten in einer Installation verlangt (das Lastenheft wird dann geändert, [`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--und-release-e2e));
- `E2E-010` oder `SEC-12` bei ordnungsgemäß ausgeführtem Lauf einen Zugriff über die Installationsgrenze meldet, dessen Ursache in einer gemeinsam genutzten Ressource liegt (etwa einem geteilten Regelpaket-Speicher oder Schlüsselbund);
- der Betriebsaufwand je Installation den Betrieb eines Auftraggebers erkennbar nicht mehr trägt (Messgröße: Anzahl der Installationen je Betreiber, bei der der Betreiber den Betrieb einstellt oder bündelt).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |

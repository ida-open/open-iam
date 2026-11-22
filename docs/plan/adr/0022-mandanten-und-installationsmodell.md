# ADR-0022: Mandanten- und Installationsmodell

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:**
[`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e),
[`LH-QA-07`](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
[`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration),
[ADR-0002](0002-code-first-objektmodell.md), [ADR-0008](0008-generischer-framework-kern.md)

**Schärft:** [`ARC-037`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-042`](../../../spec/spezifikation.md#spec-042--security-context),
[`SPEC-053`](../../../spec/spezifikation.md#spec-053--runtime-abdeckungsmatrix),
[`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog),
[`SPEC-095`](../../../spec/spezifikation.md#spec-095--berechtigungs--und-mandantengrenzen),
[`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister)

## Kontext

[`LH-QA-07`](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) verlangt, dass ein nicht autorisierter Akteur
keine fremden Objekte liest, und
[`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e)
fordert einen Pflichtfall zur Mandantentrennung. Der Auftraggeber legt die Single-Tenant-Installation als Grundmodell
fest: Eine Installation gehört genau einem Mandanten, und mehrere Mandanten in einer Installation sind ausgeschlossen.
Zu entscheiden ist, ob der Kern ein Mandantenkonzept kennt, wo die Trennung durchgesetzt wird und welche Rolle
`tenantScope` im Sicherheitskontext spielt ([`SPEC-042`](../../../spec/spezifikation.md#spec-042--security-context));
das bestimmt Schema, Persistenz, Regelpakete und Testaufbau jeder Runtime.

Entscheidungsdruck: Ein Mandantenkonzept im Kern wäre ein IAM-fremdes Fachkonzept im generischen Framework
([ADR-0008](0008-generischer-framework-kern.md)), und jede Shared-Variante verschiebt die Isolationsgarantie von der
Infrastruktur in jede Abfrage.

## Entscheidung

Wir wählen die **Single-Tenant-Installation: Mandanten werden durch getrennte Installationen mit eigener Persistenz
getrennt, der Kern kennt keine Mandantenkennung an Ports und in Daten, und `tenantScope` präzisiert nur die
Installationsgrenze im Sicherheitskontext, die der Kern fail-closed prüft**
([`SPEC-042`](../../../spec/spezifikation.md#spec-042--security-context)).

1. Eine Installation (Datenhaltung, Outbox, Audit, Regelpakete, Schlüssel) gehört genau einem Mandanten, weil nur
   getrennte Installationen die Isolation durch Infrastruktur tragen; es gibt keinen Zugriffspfad zwischen
   Installationen.
2. Ist für die Installation ein Mandant konfiguriert, ist `tenantScope` im Sicherheitskontext Pflicht, und die
   Autorisierung entscheidet fail-closed; woher der Wert kommt und was für Worker- und Prozesskontexte gilt, legen
   [`SPEC-042`](../../../spec/spezifikation.md#spec-042--security-context) und
   [`SPEC-095`](../../../spec/spezifikation.md#spec-095--berechtigungs--und-mandantengrenzen) fest. Der Grund für die
   Regel: Ein aus dem Token abgeleiteter Wert ließe den Aussteller bestimmen, in welcher Installation er gilt.
3. Ein Keycloak-Realm ist nicht automatisch ein Mandant
   ([`SPEC-095`](../../../spec/spezifikation.md#spec-095--berechtigungs--und-mandantengrenzen)).
4. `E2E-010` und `SEC-12` prüfen zwei getrennte Installationen A und B mit einem Principal, der nur in A berechtigt ist,
   und die Fälle des Kontexts mit abweichendem und ohne `tenantScope` sowie der Worker-, Replay- und Prozesskontexte
   ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog),
   [`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)).

## Verglichene Alternativen

Die Optionen A bis C und E ordnen mehrere Mandanten einer Installation zu, was das Lastenheft ausschließt
([`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e));
sie sind verglichen, um die Kosten dieser Zusage sichtbar zu machen.

| Option | Pro | Contra |
|---|---|---|
| A — Shared Multi-Tenancy mit Mandantenspalte in einer Datenhaltung | Ein Betrieb für alle Mandanten, geringste Infrastrukturkosten | Jede Abfrage, jeder Index und jedes Ereignis muss den Mandanten tragen; ein vergessener Filter ist ein Datenleck (`THR-012`, [`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister)); der Kern erhält ein Fachkonzept, das er sonst nicht braucht |
| B — Ein Schema je Mandant in einer gemeinsamen Datenhaltung | Trennung auf Schema-Ebene, ein Datenbankbetrieb | Migrationen ([`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration)) laufen je Schema; Ausfall und Last teilen sich alle Mandanten; Outbox und Audit müssen je Schema getrennt geführt werden |
| C — Eine Runtime mit mandantenabhängigem Routing auf getrennte Datenhaltungen | Trennung der Daten, ein Prozess für viele Mandanten | Eine JVM bedient mehrere Mandanten: Modulgrenzen sind keine Sandbox ([`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)), und ein Fehler im Routing legt die Mandanten offen |
| **D — Single-Tenant-Installation mit `tenantScope` als Präzisierung der Installationsgrenze** | Isolation durch Infrastruktur statt durch Code; der Kern bleibt mandantenfrei; Regelpakete, Schlüssel und Snapshots gelten je Installation | Betrieb und Ressourcen je Mandant; ein Auftraggeber mit vielen kleinen Mandanten trägt höhere Kosten |
| E — Mandantenkennung auf allen Ports des Kerns, Filterung im Kern, eine Installation je Mandant oder mehrere | Der Kern setzt die Trennung selbst durch und trägt sie in jeder Betriebsform | Jeder Port, jedes Ereignis und jeder Testfall trägt die Kennung; der generische Kern erhält ein Fachkonzept, das nur ein Teil der Anwendungen nutzt; die Isolation hinge an der Vollständigkeit der Filter statt an der Infrastruktur |

## Konsequenzen

- Positiv: Die Trennung ist eine Eigenschaft des Betriebs und mit dem Isolationsfall nachweisbar, ohne dass der Kern ein
  Mandantenkonzept braucht.
- Positiv: Typdefinitionen, Snapshots und Regelpakete ([ADR-0002](0002-code-first-objektmodell.md)) gelten je
  Installation und bleiben global innerhalb dieser.
- Negativ: Betrieb, Migration und Sicherung laufen je Installation; Shared Multi-Tenancy ist ausdrücklich nicht zugesagt
  ([`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e)).
- Negativ: Der Testaufbau von `E2E-010` braucht zwei Installationen mit eigener Persistenz.
- Folgepflicht: Ist `tenantScope` gesetzt, ist der Mandant der Installation Konfiguration des Frameworks; der Driving
  Adapter setzt den Wert aus dieser Konfiguration
  ([`SPEC-042`](../../../spec/spezifikation.md#spec-042--security-context)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| E2E | `E2E-010`: Zugriff über die Installationsgrenze verweigert, ohne Datenleck, Mutation oder Ereignis ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |
| Security-Negativtest | `SEC-12`: Kontext mit abweichendem und Kontext ohne `tenantScope` bei konfiguriertem Mandanten wird mit `ACCESS_DENIED` abgewiesen ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der Auftraggeber mehrere Mandanten in einer Installation verlangt (das Lastenheft wird dann geändert,
  [`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e));
- `E2E-010` oder `SEC-12` bei ordnungsgemäß ausgeführtem Lauf einen Zugriff über die Installationsgrenze meldet, dessen
  Ursache in einer gemeinsam genutzten Ressource liegt (etwa einem geteilten Regelpaket-Speicher oder Schlüsselbund);
- ein Änderungsantrag zum Lastenheft die Zahl der Installationen je Betreiber als nicht tragbar ausweist.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |

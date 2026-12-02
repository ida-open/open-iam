# ADR-0062: Zugangsdaten allein über den Port SecretProvider

**Status:** Accepted

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:** [`LH-QA-23`](../../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md),
[ADR-0018](0018-provisionierungsziele-connector-vertrag.md),
[ADR-0030](0030-pkcs1-v15-signaturen-in-zertifikatsketten.md),
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
[ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)

**Schärft:** [`SPEC-095`](../../../spec/specification.md#spec-095--berechtigungs--und-mandantengrenzen),
[`SPEC-357`](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber),
[`SPEC-267`](../../../spec/specification.md#spec-267--tls-profil-der-transportabsicherung)

## Kontext

Connectoren, führende Quellen, Datenhaltung, Messaging und weitere Verbindungen brauchen Passwörter, Tokens,
Client-Geheimnisse oder private Schlüssel.
[`LH-QA-23`](../../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion) verlangt, dass
Telemetrie, Audit und Fehlermeldungen keine Secrets enthalten;
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), dass jeder Port öffentlich
ist. Das Framework gibt weder Betriebsplattform noch Geheimnisverwaltung vor.

Entscheidungsdruck: Steht ein Wert in einer Konfiguration, gelangt er in Dateien, Berichte und Abzüge, und eine Rotation
verlangt einen Neustart. Kann ein Mandant eine Referenz selbst nennen, kann er auf Zugangsdaten anderer zeigen.

## Entscheidung

Wir wählen **einen Driven Port `SecretProvider`, der eine Referenz je Versuch bzw. Verbindungsaufbau auflöst**
([`SPEC-095`](../../../spec/specification.md#spec-095--berechtigungs--und-mandantengrenzen) f)).

1. **Nur Referenzen.** Konfigurationen und Bindungen nennen eine Referenz, nie den Wert; Referenzen für Ziele und
   Quellen setzt allein der Betreiber
   ([ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md)).
2. **Kurze Haltedauer.** Das Framework hält einen Wert nur für den Versuch bzw. die Verbindung; eine Rotation hinter dem
   Port wirkt beim nächsten.
3. **Geschlossene Arten.** Passwort, Bearer-Token, Client-Anmeldedaten und Schlüssel mit Zertifikatskette. Verwahrung
   und Rotation legt das Framework nicht fest.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Port mit Referenzen, Auflösung je Versuch (gewählt)** | Jede Geheimnisverwaltung passt dahinter; kein Wert in Konfiguration oder Datenhaltung; Rotation ohne Neustart | Die Anwendung muss eine Umsetzung liefern; jeder Versuch ruft den Port |
| B — Werte in der Konfiguration, die die Anwendung beim Start übergibt | Kein Port | Werte leben für die Laufzeit im Speicher und in Konfigurationsobjekten; Rotation verlangt einen Neustart |
| C — Das Framework bindet eine bestimmte Geheimnisverwaltung an | Fertig nutzbar | Ein Produkt wäre vorgegeben und seine Client-Bibliothek eine Abhängigkeit |
| D — Das Framework speichert Zugangsdaten verschlüsselt in der Datenhaltung | Pflege über das Framework | Das Framework führte Schlüssel und Geheimnisse und wäre selbst die Geheimnisverwaltung |

## Konsequenzen

- Positiv: Secrets stehen weder in Konfiguration eines Mandanten noch in Datensätzen des Frameworks.
- Negativ: Ein nicht erreichbarer Provider hält Aufträge und Verbindungsaufbauten an.
- Negativ: Eine Treiber- oder Client-Bibliothek kann einen Wert länger halten, als das Framework es zusagt.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Port-Contract-Fixtures je Adapter | `resolve` liefert allein die vier Arten; ohne angebundenen Port scheitert die Initialisierung, wenn eine Referenz genannt ist; ein Fehler ist vorübergehend ohne schreibenden Aufruf; jeder Versuch ruft erneut ([`SPEC-095`](../../../spec/specification.md#spec-095--berechtigungs--und-mandantengrenzen) f) (1) bis (3), [`SPEC-078`](../../../spec/specification.md#spec-078--port-contract-fixture)) | `make contract-test` |
| Security-Negativtests | `SEC-14` (Zugangsdaten-Leck) ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| E2E | `E2E-009`: keine Secrets in Traces und Logs ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Ziel oder eine Verbindung eine Art von Zugangsdaten braucht, die keine der vier ausdrückt;
- ein Lauf einen Wert in Konfiguration, Datenhaltung, Audit, Log, Spur oder Bericht findet (Messgröße: ein Fall);
- die Auflösung je Versuch die Zielwerte nach [`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance) oder
  [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) verfehlen lässt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |

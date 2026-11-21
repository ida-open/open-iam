# ADR-0016: Identity Provider und Provisioning Connector Integration

**Status:** Proposed

**Datum:** 2026-11-20

**Bezug:** [`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung), [`LH-FA-25`](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-optionales-provisionierungsziel), [`LH-QA-23`](../../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-datenminimierung), [`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-integrations-e2e), [`LH-RB-07`](../../../spec/lastenheft.md#lh-rb-07--randbedingung), [ADR-0006](./0006-transaktionale-outbox.md)

**Schärft:** [`ARC-041`](../../../spec/architecture.md#arc-041--zwei-unabhängige-trust-boundaries), [`ARC-042`](../../../spec/architecture.md#arc-042--modulgrenzen-und-dependency-inversion), [`ARC-043`](../../../spec/architecture.md#arc-043--provisionierungszustandsmaschine), [`ARC-044`](../../../spec/architecture.md#arc-044--testgrenzen-und-runtime-parität), [`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze) bis [`SPEC-098`](../../../spec/spezifikation.md#spec-098--veröffentlichung-und-nachweise), [`SPEC-109`](../../../spec/spezifikation.md#spec-109--optionale-oidc--und-keycloak-artefakte), [`SPEC-117`](../../../spec/spezifikation.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness)

## Kontext

Ein OIDC-Provider authentisiert menschliche und technische Aufrufer; ein verwaltetes IAM-Zielsystem wird durch Provisionierung verändert. Keycloak kann beide Rollen einnehmen. Diese Rollen besitzen verschiedene Trust Boundaries, Zugangsdaten, Ports und Autorisierungsmodelle. Der generische BLF-Kern muss provider- und IAM-unabhängig bleiben.

## Entscheidung

1. **Inbound:** Ein optionaler generischer OIDC-Driving-/Security-Adapter verifiziert Access Tokens (Signatur, `iss`, `aud`, `exp`, `nbf`, zulässiger Algorithmus, Schlüsselrotation) und bildet sie in einen providerneutralen `SecurityContext` ab. Die Host-Anwendung trifft die fachliche Autorisierungsentscheidung; eine Keycloak-Adminrolle ist keine automatische IAM-Berechtigung. Interaktive Clients nutzen Authorization Code + PKCE, Service-Clients Client Credentials nach konkreter Policy. Keine ID-Tokens als API-Bearer-Tokens.
2. **Outbound:** Ein separater IAM-Keycloak-Connector implementiert generische Provisionierungsports und spricht die Keycloak Admin REST API. Benutzer, Gruppen, Realm-/Clientrollen und Zielzuordnungen werden explizit gemappt. Die Connector-Implementierung enthält keine eigene fachliche Regel-Engine.
3. **Verantwortung:** `blf-security-oidc` ist ein optionaler Kandidat für ein wiederverwendbares Framework-Artefakt; `iam-connector-keycloak` gehört zur IAM-/IGA-Host-Anwendung und **nicht** in den BLF-BOM. Keine Keycloak-SDK- oder REST-Abhängigkeit im `blf-api`/Kern.
4. **Konsistenz:** Die lokal-atomare Persistierung von fachlicher Mutation, Audit, Auftrag und Outbox gilt nach [ADR-0006](./0006-transaktionale-outbox.md). Keycloak-Aufrufe erfolgen nach Commit; keine behauptete verteilte ACID-Transaktion. Retry/Backoff, Idempotenz auf fachlicher Ebene, Read-after-write-Verifikation und Reconciliation behandeln unsichere Ergebnisse, Rate Limits und Drift.
5. **Sicherheit:** Technische Accounts mit Least Privilege und getrennten Berechtigungen für Authentisierung und Administration; Secrets/Tokens nie in Audit, Logs oder Testreports. Realm- und Mandantenzuordnung explizit und fail-closed. TLS und kontrollierte Endpunkte sind Pflicht.
6. **Tests:** OIDC-Negativtests und Provisionierungs-E2E mit realem Keycloak-Testcontainer, in Embedded und Distributed. Host-spezifische Szenarien ersetzen nicht die generische BLF-E2E-Suite.

## Alternativen

| Alternative | Bewertung |
|---|---|
| Keycloak direkt im BLF-Kern | Verworfen: verletzt Providerneutralität und DIP |
| Keycloak als einzige Identitäts- und Policy-Quelle | Verworfen: vermischt Authentisierung und IAM-Fachautorisierung |
| Generischer OIDC-Adapter + separater Zielsystemconnector | Bevorzugt: klar testbare Ports und Trust Boundaries |

## Konsequenzen und offene Entscheidungen

- `issuer + sub` ist die externe Principal-Referenz; Benutzername/E-Mail sind keine stabilen Schlüssel. Interne Identitäten und Konten werden explizit korreliert.
- Ein erfolgreicher Admin-API-HTTP-Status ist kein hinreichender fachlicher Erfolgsnachweis. Auch ein Timeout nach serverseitiger Wirkung muss sicher wiederholbar sein.
- Zu entscheiden: unterstützte Keycloak-Versionen, OIDC-Library, Service-Account-Auth (Secret/mTLS), Scope und Rollenmatrix, Realm-/Mandantenmodell, Reconciliation-Intervall, Zielobjektumfang, Rate-Limit-/SLO-Policy, Event-Integration und technische Modulgrenzen.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Architekturtest | Kein Keycloak-SDK und keine Keycloak-REST-Abhängigkeit in `blf-api`/Kern; keine Rückkante vom Kern zum Keycloak-Adapter ([`SPEC-061`](../../../spec/spezifikation.md#spec-061--modul-abhängigkeitsregeln), [`ARC-042`](../../../spec/architecture.md#arc-042--modulgrenzen-und-dependency-inversion)). | `make architecture-check` |
| OIDC-Negativtests | Falscher Issuer/Audience, manipulierte Signatur, abgelaufenes Token, unzulässiger Algorithmus, ID-Token als Bearer ([`SPEC-096`](../../../spec/spezifikation.md#spec-096--authentisierungs--und-connector-negativtests)). | `make oidc-security-check` |
| Keycloak-Integrations-E2E | Token-Validierung, Rollen-/Gruppenzuweisung, Entzug, Wiederholung, Recovery und Reconciliation gegen eine isolierte Keycloak-Testinstanz in beiden Runtimes ([`SPEC-097`](../../../spec/spezifikation.md#spec-097--keycloak-integrations-e2e), [`SPEC-117`](../../../spec/spezifikation.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness)). | `make keycloak-e2e-embedded`, `make keycloak-e2e-distributed`, `make keycloak-e2e-report` |

Exit-Codes und Verhältnis zu den BLF-Gates legt [`SPEC-098`](../../../spec/spezifikation.md#spec-098--veröffentlichung-und-nachweise) fest.

## Re-Evaluierungs-Trigger

Eintreten einer der im Abschnitt [§10 der Spezifikation](../../../spec/spezifikation.md#10-oidc-und-keycloak-referenzintegration) unter „Offen“ geführten Entscheidungen (unterstützte Keycloak-Versionen, OIDC-Clientbibliothek, Credential-Verfahren, Rollen-/Scope-Matrix, Realm-/Mandantenmodell, Provisionierungsumfang, Drift-Policy, Event-Schnittstelle, SLO- und Timeout-Budgets): Die Entscheidung wird gegen diese ADR geprüft und bestätigt oder durch eine Folge-ADR ersetzt.

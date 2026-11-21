# ADR-0016: Identity Provider und Provisioning Connector Integration

**Status:** Proposed  
**Datum:** 2026-11-20

## Kontext

Ein OIDC-Provider authentisiert menschliche und technische Aufrufer; ein verwaltetes IAM-Zielsystem wird durch Provisionierung verändert. Keycloak kann beide Rollen einnehmen. Diese Rollen besitzen verschiedene Trust Boundaries, Zugangsdaten, Ports und Autorisierungsmodelle. Der generische BLF-Kern muss provider- und IAM-unabhängig bleiben.

## Entscheidungsvorschlag

1. **Inbound:** Ein optionaler generischer OIDC-Driving-/Security-Adapter verifiziert Access Tokens (Signatur, `iss`, `aud`, `exp`, `nbf`, zulässiger Algorithmus, Schlüsselrotation) und bildet sie in einen providerneutralen `SecurityContext` ab. Die Host-Anwendung trifft die fachliche Autorisierungsentscheidung; eine Keycloak-Adminrolle ist keine automatische IAM-Berechtigung. Interaktive Clients nutzen Authorization Code + PKCE, Service-Clients Client Credentials nach konkreter Policy. Keine ID-Tokens als API-Bearer-Tokens.
2. **Outbound:** Ein separater IAM-Keycloak-Connector implementiert generische Provisionierungsports und spricht die Keycloak Admin REST API. Benutzer, Gruppen, Realm-/Clientrollen und Zielzuordnungen werden explizit gemappt. Die Connector-Implementierung enthält keine eigene fachliche Regel-Engine.
3. **Verantwortung:** `blf-security-oidc` ist ein optionaler Kandidat für ein wiederverwendbares Framework-Artefakt; `iam-connector-keycloak` gehört zur IAM-/IGA-Host-Anwendung und **nicht** in den BLF-BOM. Keine Keycloak-SDK- oder REST-Abhängigkeit im `blf-api`/Kern.
4. **Konsistenz:** Fachliche Mutation, Audit, Auftrag und Outbox werden lokal atomar persistiert. Keycloak-Aufrufe erfolgen nach Commit; keine behauptete verteilte ACID-Transaktion. Retry/Backoff, Idempotenz auf fachlicher Ebene, Read-after-write-Verifikation und Reconciliation behandeln unsichere Ergebnisse, Rate Limits und Drift.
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
- Die Integrationsadapter sind **nicht implementiert**; alle genannten Tests und Gates sind Entwurf.

## Verweise

- `spec/lastenheft.md`: [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung)–25, [LH-QA-23](../../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-datenminimierung)–24
- `spec/spezifikation.md`: SPEC-091–098, SPEC-117
- `spec/architecture.md`: ARC-041–044

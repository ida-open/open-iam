# ADR-0039: Keycloak als Identity Provider der Referenzanwendung

**Status:** Proposed

**Datum:** 2026-11-29

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[`LH-RB-07`](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc),
[`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[`LH-QA-37`](../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e),
[ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md),
[ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
[ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md), [ADR-0037](0037-aufbau-der-referenzanwendung.md),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md)

**Schärft:** [`ARC-016`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-069`](../../../spec/architecture.md#arc-069--referenzanwendung-und-funktionsnachweis),
[`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze),
[`SPEC-092`](../../../spec/spezifikation.md#spec-092--providerneutraler-securitycontext),
[`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung),
[`SPEC-283`](../../../spec/spezifikation.md#spec-283--funktionsnachweis-durch-die-referenzanwendung),
[`SPEC-335`](../../../spec/spezifikation.md#spec-335--identity-provider-der-referenzanwendung),
[`SPEC-480`](../../../spec/spezifikation.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext)

## Kontext

Das Framework hat keine eigene Anmeldung: Es nimmt OIDC-Access-Tokens eines Identity Providers an und bleibt
providerneutral ([`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[`LH-RB-07`](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc),
[ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md)). Die Referenzanwendung soll zeigen, wie
man das Framework sinnvoll einsetzt: Anmeldung, Mehr-Faktor-Anmeldung und Single Sign-on kommen von einem Identity
Provider, die Governance mit Vier-Augen-Regel
([ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)) und die Provisionierung vom Framework. Dafür braucht
sie echte Principals mit Mandant im Token; welche Identität ein Principal ist, bestimmt allein die Zuordnung des
Frameworks ([ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md)). Keycloak ist im Projekt
bereits Provisionierungsziel und Testinstanz. Das Lastenheft bindet die Referenzanwendung an kein Produkt.

Entscheidungsdruck: Ohne festgelegten Identity Provider trägt der Nachweis der Referenzanwendung nur testeigene Tokens
und zeigt nicht, wie Anmeldung, Mandant und Zuordnung eines Principals in einer Anwendung zusammenkommen.

## Entscheidung

Wir wählen **Keycloak als Identity Provider der Referenzanwendung in beiden Kompositionen, angebunden allein über den
generischen OIDC-Adapter**.

1. **Aufgabe.** Keycloak führt Anmeldung, Mehr-Faktor-Anmeldung und Single Sign-on. Die Referenzanwendung baut davon
   nichts selbst und verwaltet keine Kennwörter.
2. **Anbindung.** Die Wurzel der Referenzanwendung konfiguriert den OIDC-Adapter
   ([`ARC-055`](../../../spec/architecture.md#1-komponenten-übersicht)) mit dem Issuer des Realms; sie nutzt keine
   Keycloak-Bibliothek, und kein Modul des Frameworks erhält eine Keycloak-Abhängigkeit. Der Eintrag des Realms nennt
   in `tenants` die Mandanten der Referenzanwendung, sodass der Realm für keinen anderen gilt
   ([ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
   [`SPEC-480`](../../../spec/spezifikation.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext)).
3. **Claims und Zuordnung.** Das Token trägt den Mandanten als Claim, den der Realm-Import setzt und Benutzer nicht
   ändern. Ein Identitätsclaim ist nicht konfiguriert: Die Referenzanwendung pflegt die Zuordnung über den Port
   `PrincipalLinkPort` ([ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md)); ein Principal
   ohne Zuordnung führt keine entscheidende Handlung aus. Das Wiederöffnen des Startzustands löst sie nur über einen
   Betriebsweg aus, den kein Principal ihrer Schnittstellen erreicht
   ([`SPEC-335`](../../../spec/spezifikation.md#spec-335--identity-provider-der-referenzanwendung) Nr. 3).
4. **Berechtigungen.** Realm-Rollen sind keine Berechtigungen. Die Policy der Referenzanwendung entscheidet, auch
   darüber, welcher Principal die Systemrolle `security-officer` hat.
5. **Zwei Realms.** Der Realm der Anmeldung ist von den Realms getrennt, die der Keycloak-Connector provisioniert, mit
   eigenen Clients und Zugangsdaten. Ein Realm ist kein Mandant.
6. **Testinstanz.** Ein Container aus einem per Digest gepinnten Image mit versioniertem Realm-Import, ohne
   Produktivcredentials; die Version folgt derselben Regel wie beim Provisionierungsziel
   ([`SPEC-170`](../../../spec/spezifikation.md#3-defaults-und-konstanten)). Die Signaturschlüssel des Realms halten
   die Zulassungsregel ein, auch die Mindestlänge für `RS256`
   ([ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md)). Der Realm verlangt für interaktive Anmeldungen einen
   zweiten Faktor.
7. **Dokumentation.** `docs/referenzanwendung/` beschreibt Realm, Clients, Claims, die Zuordnung der Principals und die
   Zuordnung der Rollen als Beispiel, nicht als Vorgabe für andere Anwendungen.

## Verglichene Alternativen

Zum Identity Provider:

| Option | Pro | Contra |
|---|---|---|
| **A — Keycloak über den generischen OIDC-Adapter (gewählt)** | Ein Produkt, das das Projekt bereits als Ziel und Testinstanz betreibt, mit Digest-Pin; zeigt Anmeldung, Mehr-Faktor-Anmeldung und Single Sign-on außerhalb des Frameworks; die Providerneutralität bleibt, weil nur die Konfiguration das Produkt kennt | Die Testläufe starten einen zusätzlichen Realm bzw. Container; der Start kostet Zeit; die Referenzanwendung zeigt nur ein Produkt |
| B — Ein anderer OIDC-Identity-Provider (etwa Dex, authentik oder ZITADEL) | Belegt die Providerneutralität an einem zweiten Produkt; manche sind schlanker | Ein zweites Produkt mit eigenem Pin, Lizenzprüfung und Pflege neben Keycloak; ob Mehr-Faktor-Anmeldung und Claims ohne Zusatzdienste reichen, wäre je Produkt nachzuweisen |
| C — Nur ein testeigener Issuer mit Schlüsselpaar und JWKS | Schnell, deterministisch, keine Fremdkomponente | Zeigt weder Anmeldung noch Mehr-Faktor-Anmeldung noch Single Sign-on; der Zweck der Referenzanwendung, den Einsatz zu zeigen, bliebe unerfüllt |
| D — Eigene Anmeldung in der Referenzanwendung | Keine Fremdkomponente, vollständig steuerbar | Das Lastenheft schließt eine eigene Anmeldung des Frameworks aus, und ein Beispiel mit eigener Anmeldung führte Anwender in die falsche Richtung; Kennwortverwaltung im Projekt |

Zu den Mandanten, für die der Realm gilt:

| Option | Pro | Contra |
|---|---|---|
| **A — Liste der Mandanten der Referenzanwendung (gewählt)** | Der Realm erreicht keinen anderen Mandanten; das Beispiel zeigt die enge Bindung | Ein weiterer Mandant verlangt eine Änderung der Konfiguration |
| B — `allTenants` mit Begründung | Mandanten kommen im Betrieb ohne Änderung der Konfiguration hinzu | Wer im Realm den Mandantenclaim setzt, erreicht jeden Mandanten der Installation; das passt allein, wenn der Betreiber des Ausstellers die ganze Installation verantwortet |


## Konsequenzen

- Positiv: Die Referenzanwendung zeigt den Weg vom Token zu Mandant, zugeordneter Identität und Berechtigung mit einem
  echten Identity Provider.
- Positiv: Das Framework bleibt providerneutral; ein anderer Identity Provider ist eine Änderung der Konfiguration der
  Anwendung.
- Negativ: Ein Konto im Realm allein genügt für keine entscheidende Handlung; die Zuordnung ist ein eigener Schritt,
  nach dem Startzustand mit zweiter Person.
- Negativ: Läufe der Referenzanwendung hängen an einer zusätzlichen Testinstanz; ihr Ausfall blockiert den Nachweis.
- Negativ: Ob Keycloak Mehr-Faktor-Anmeldung und Single Sign-on richtig ausführt, prüft das Projekt nicht; geprüft wird
  die Annahme der Tokens und die Konfiguration des Realms.
- Folgepflicht: Digest und Version stehen in der Harness-Konfiguration; die Abhängigkeit liegt im Geltungsbereich der
  Lizenz- und Supply-Chain-Prüfung
  ([`SPEC-283`](../../../spec/spezifikation.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) Nr. 1).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Läufe der Referenzanwendung mit dem Realm der Anmeldung | Ein Token des Realms führt zu einem autorisierten Aufruf im Mandanten seines Claims; ein Principal ohne Zuordnung wird bei einer entscheidenden Handlung abgewiesen; ein Token eines anderen Realms wird vor jeder Mutation abgewiesen | `make e2e-embedded`, `make e2e-distributed` |
| Prüfung des Realm-Imports | Mandantenclaim gesetzt und für Benutzer nicht änderbar, kein Identitätsclaim konfiguriert, zweiter Faktor für interaktive Anmeldungen verlangt, Signaturschlüssel in zulässigem Verfahren und zulässiger Länge, keine Produktivcredentials; ein abweichender Digest bricht den Lauf mit Exit 2 ab | `make e2e-embedded` |
| Architekturtest ([ADR-0014](0014-solid-und-architecture-fitness-functions.md)) | Kein Modul des Frameworks hat eine Keycloak-Abhängigkeit außer dem Connector | `make architecture-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Lauf nur mit Keycloak-spezifischem Code in der Referenzanwendung oder im Framework besteht;
- für die gepinnte Version keine Sicherheitskorrekturen mehr erscheinen oder die Lizenz die Prüfung nicht besteht;
- das Lastenheft einen zweiten Identity Provider als Nachweis der Providerneutralität verlangt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-26 | Proposed | — |

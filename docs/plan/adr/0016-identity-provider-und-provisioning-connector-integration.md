# ADR-0016: Identity Provider und Provisioning Connector Integration

**Status:** Proposed

**Datum:** 2026-11-29

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[`LH-FA-25`](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[`LH-QA-23`](../../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion),
[`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e),
[`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung),
[`LH-RB-07`](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0008](0008-generischer-framework-kern.md),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md),
[ADR-0015](0015-end-to-end-teststrategie-und-paritaet-der-kompositionen.md),
[ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md)

**Schärft:**
[`SPEC-212`](../../../spec/spezifikation.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers),
[`SPEC-170`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`ARC-016`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-041`](../../../spec/architecture.md#arc-041--zwei-unabhängige-trust-boundaries),
[`ARC-042`](../../../spec/architecture.md#arc-042--modulgrenzen-und-dependency-inversion),
[`ARC-043`](../../../spec/architecture.md#arc-043--provisionierungszustandsmaschine),
[`ARC-044`](../../../spec/architecture.md#arc-044--testgrenzen-und-parität-der-kompositionen),
[`ARC-050`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-055`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-042`](../../../spec/spezifikation.md#spec-042--security-context),
[`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze),
[`SPEC-092`](../../../spec/spezifikation.md#spec-092--providerneutraler-securitycontext),
[`SPEC-093`](../../../spec/spezifikation.md#spec-093--provisioning-port-und-mapping),
[`SPEC-094`](../../../spec/spezifikation.md#spec-094--outbox-wiederholung-und-konvergenz),
[`SPEC-095`](../../../spec/spezifikation.md#spec-095--berechtigungs--und-mandantengrenzen),
[`SPEC-096`](../../../spec/spezifikation.md#spec-096--authentisierungs--und-connector-negativtests),
[`SPEC-097`](../../../spec/spezifikation.md#spec-097--keycloak-integrations-e2e),
[`SPEC-098`](../../../spec/spezifikation.md#spec-098--veröffentlichung-und-nachweise),
[`SPEC-109`](../../../spec/spezifikation.md#spec-109--oidc--und-keycloak-artefakte),
[`SPEC-117`](../../../spec/spezifikation.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness),
[`SPEC-119`](../../../spec/spezifikation.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen),
[`SPEC-135`](../../../spec/spezifikation.md#spec-135--fehlerklassen-der-keycloak-admin-api),
[`SPEC-035`](../../../spec/spezifikation.md#spec-035--geschäftslogik-verbot-in-adaptern),
[`SPEC-106`](../../../spec/spezifikation.md#spec-106--dependency--sbom--und-security-gates),
[`SPEC-110`](../../../spec/spezifikation.md#spec-110--iam-artefaktmatrix),
[`SPEC-137`](../../../spec/spezifikation.md#spec-137--gemeinsamer-connector-vertrag),
[`SPEC-141`](../../../spec/spezifikation.md#spec-141--zugangsdaten-transportabsicherung-und-redaction),
[`SPEC-150`](../../../spec/spezifikation.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien),
[`SPEC-162`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-163`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-220`](../../../spec/spezifikation.md#spec-220--keycloak-gegenstand-operationen-und-abgleich),
[`SPEC-480`](../../../spec/spezifikation.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext)

## Kontext

[`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) verlangt, dass Aufrufer über
OIDC-Access-Tokens authentisiert und als providerneutraler Sicherheitskontext an den Anwendungsfall übergeben werden;
ein ungültiges Token wird vor jeder Mutation abgewiesen.
[`LH-RB-07`](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc) schließt Keycloak als Pflicht-IdP aus, und
[`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung) lässt Keycloak
im aufgelösten Abhängigkeitsbaum der IAM-Library-Module keine Pflichtabhängigkeit sein.
[`LH-FA-25`](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) lässt einen Connector
kataloggesteuerte Änderungen in Keycloak umsetzen und den Zielzustand verifizieren; eine globale ACID-Transaktion mit
Keycloak ist ausgeschlossen.
[`LH-QA-23`](../../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion) verlangt Least
Privilege, die Isolation externer Identitätsbereiche und Secret-Redaktion,
[`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) reproduzierbare
Integrations-E2E gegen eine reale Keycloak-Testinstanz.

Die Spezifikation trennt die Inbound-Vertrauensgrenze
([`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze)) von der Outbound-Provisionierung
([`SPEC-093`](../../../spec/spezifikation.md#spec-093--provisioning-port-und-mapping),
[`ARC-041`](../../../spec/architecture.md#arc-041--zwei-unabhängige-trust-boundaries)) und legt die bindenden
Festlegungen beider Seiten fest: Token-Prüfung, Algorithmus-Allowlist, Token-Typ und Schlüsselrotation
([`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze)), Fehlercodes und HTTP-Abbildung
([`SPEC-120`](../../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts),
[`SPEC-129`](../../../spec/spezifikation.md#spec-129--transportabbildung-der-fehlercodes)), Zustandsmaschine
([`SPEC-119`](../../../spec/spezifikation.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen)
Nr. 3)
und die Fehlerklassen der Admin API
([`SPEC-135`](../../../spec/spezifikation.md#spec-135--fehlerklassen-der-keycloak-admin-api)). Die Keycloak-Anbindung
mit Credential-Verfahren, Rollenmenge, Provisionierungsumfang und Verantwortlichen führt
[`SPEC-095`](../../../spec/spezifikation.md#spec-095--berechtigungs--und-mandantengrenzen); Abrufintervall und
Cache-Dauer der Signaturschlüssel führt die Spezifikation als Defaults
([`SPEC-157`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-158`](../../../spec/spezifikation.md#3-defaults-und-konstanten)), ebenso die Uhrzeittoleranz
([`SPEC-171`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) und die Regel für die unterstützte
Keycloak-Version samt Pinning des Image-Digests der Testinstanz
([`SPEC-170`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).

Entscheidungsdruck: Zuschnitt der Adapter und Werkzeugklassen so, dass der Kern keine Keycloak- oder Token-Bibliothek
kennt ([`ARC-042`](../../../spec/architecture.md#arc-042--modulgrenzen-und-dependency-inversion)), der Keycloak-Zugriff
testbar bleibt und die Vertrauensgrenzen getrennt sind. Der gemeinsame Vertrag aller Provisionierungsziele steht in
[`SPEC-137`](../../../spec/spezifikation.md#spec-137--gemeinsamer-connector-vertrag); diese ADR begründet die Keycloak-
und OIDC-spezifischen Zuschnitte und wiederholt keine Festlegung der Spezifikation.

## Entscheidung

Wir wählen **zwei unabhängige, einzeln einzubindende Adapter an getrennten Vertrauensgrenzen: einen generischen
OIDC-Adapter ([`ARC-055`](../../../spec/architecture.md#1-komponenten-übersicht)) auf einer framework-freien
JWT-Bibliothek und einen Keycloak-Connector ([`ARC-050`](../../../spec/architecture.md#1-komponenten-übersicht)) auf
einem schmalen eigenen Client der Admin REST API, geprüft gegen eine echte, per Digest fixierte Keycloak-Instanz**. Die
Spezifikation legt die Werkzeugklassen fest und ordnet kein Produkt zu; wo diese ADR ein Produkt nennt, ist es ein
**Kandidat** für die genannte Werkzeugklasse, und die Klasse ist die Entscheidung; das Produkt wählt die gepinnte
Toolkonfiguration nach den genannten Kriterien, ohne dass die Klasse sich ändert.

1. **Inbound.** Der OIDC-Adapter verifiziert Access Tokens nach
   [`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze) und bildet sie auf den
   providerneutralen `SecurityContext` ab ([`SPEC-042`](../../../spec/spezifikation.md#spec-042--security-context),
   [`SPEC-092`](../../../spec/spezifikation.md#spec-092--providerneutraler-securitycontext)); den Fehlercode
   `TOKEN_REJECTED` und die Transportabbildung legen
   [`SPEC-120`](../../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts) und
   [`SPEC-129`](../../../spec/spezifikation.md#spec-129--transportabbildung-der-fehlercodes) fest. Welcher Claim welches
   Feld speist, steht allein in der Konfiguration des Adapters
   ([`SPEC-480`](../../../spec/spezifikation.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext)): Mandant
   und Angabe zur Identität kommen nur aus benannten Claims; `permissions` stammen allein aus dem Claim, den
   `permissionsClaim` nennt, ohne Voreinstellung, sodass weder `scope` noch Rollen oder Gruppen ungenannt beitragen;
   `principalType` ist der Text des Claims aus `principalTypeClaim` und ohne den Schlüssel `unknown`. Eine ungültige
   Konfiguration scheitert bei der Initialisierung, und Claims nennt sie allein auf der obersten Ebene des Tokens. Je
   Aussteller verlangt die Konfiguration genau eine Angabe der Mandanten, für die er gilt: `tenants` oder `allTenants`
   mit `allTenantsJustification` ([ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md)). Setzt der Adapter den
   Mandanten aus dem Claim und gilt der Aussteller nicht für ihn, weist er mit `ACCESS_DENIED` ab, ohne einen
   Sicherheitskontext zu bilden. Wer den Mandanten selbst setzt oder ihn als Gegenstand der Mandantenverwaltung nennt,
   fragt zuvor `permitsTenant` der öffentlichen API
   ([`SPEC-480`](../../../spec/spezifikation.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext) Nr. 5).
   Welche Identität der Principal ist, bestimmt allein die Zuordnung des Frameworks
   ([ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md)); eine abweichende Angabe weist es ab.
   Anmeldung, Mehr-Faktor-Anmeldung und Single Sign-on bleiben beim Identity Provider. Die Fachautorisierung trifft die
   Policy-Prüfung des Frameworks; eine Keycloak-Adminrolle ist keine IAM-Berechtigung, weil Keycloak sonst zum
   Pflicht-IdP würde ([`LH-RB-07`](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc)).
2. **JWT-Bibliothek.** Die Validierung nutzt eine JOSE-/JWT-Bibliothek ohne Framework-Bindung, die nur das Adaptermodul
   als Implementierungsabhängigkeit trägt; ihre Typen erscheinen nicht in der öffentlichen API, und das BLF-BOM
   verwaltet sie nicht ([`SPEC-109`](../../../spec/spezifikation.md#spec-109--oidc--und-keycloak-artefakte)).
   Kandidaten: Nimbus JOSE+JWT, jose4j, java-jwt; die Auswahl folgt den Kriterien, die die Negativtests
   ([`SPEC-096`](../../../spec/spezifikation.md#spec-096--authentisierungs--und-connector-negativtests)) nachweisen: Die
   Allowlist ([`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze) Nr. 1) wird vor der
   Schlüsselwahl erzwungen, `alg=none` wird nie akzeptiert, die Zeittoleranz ist konfigurierbar, der JWKS-Abruf ist
   cachefähig und ratenbegrenzbar ([`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze)
   Nr. 3), und die Bibliothek verlangt weder Spring noch eine Servlet-API.
3. **Begründung der Inbound-Regeln** (die Festlegung steht in
   [`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze) Nr. 1 bis 3). Nur asymmetrische
   Verfahren: Ein öffentlicher Verifikationsschlüssel darf nicht als gemeinsames Geheimnis eines symmetrischen
   Verfahrens dienen. Typregel nach RFC 9068 `typ` bzw. je Issuer konfiguriert: Nicht jeder IdP setzt `typ`, und die
   `aud`-Prüfung allein schließt ein ID-Token mit passender Audience nicht aus. Ratenbegrenzter Abruf bei unbekanntem
   `kid`: Ein ungebremster Abruf ließe sich zur Last auf den Issuer-Endpunkt missbrauchen; bereits geladene Schlüssel
   bleiben bei Nichterreichbarkeit gültig, weil sonst jeder IdP-Ausfall alle Aufrufe sperrte. Abrufintervall,
   Cache-Dauer und Mindestabstand beim unbekannten `kid` sind Defaults ohne Schlüssel in der Konfiguration des
   Adapters
   ([`SPEC-157`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
   [`SPEC-158`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
   [`SPEC-159`](../../../spec/spezifikation.md#3-defaults-und-konstanten)); die Zeittoleranz ist der Default
   `TOKEN_CLOCK_SKEW` ([`SPEC-171`](../../../spec/spezifikation.md#3-defaults-und-konstanten)). Der Abruf von Discovery
   und JWKS ist ein externer Datenfluss über eine eigene Vertrauensgrenze (`DF-17`, `TB-10`;
   [`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze) Nr. 4,
   [`SPEC-134`](../../../spec/spezifikation.md#6-externe-verträge)), mit der Bedrohung `THR-024` und dem Negativtest
   `SEC-19`.
4. **Outbound.** Der Keycloak-Connector implementiert `ProvisioningTarget`
   ([`SPEC-093`](../../../spec/spezifikation.md#spec-093--provisioning-port-und-mapping)) und erfüllt den gemeinsamen
   Connector-Vertrag ([`SPEC-137`](../../../spec/spezifikation.md#spec-137--gemeinsamer-connector-vertrag)). Er nutzt
   einen schmalen, projekteigenen Client der Keycloak Admin REST API, der nur die gemappten Objekte abdeckt: den
   Konten-Lebenszyklus verwalteter Benutzer sowie die Zuordnung vorhandener Realm-/Clientrollen und Gruppen
   ([`SPEC-220`](../../../spec/spezifikation.md#spec-220--keycloak-gegenstand-operationen-und-abgleich)); weder der
   Keycloak-eigene Admin-Client noch andere Keycloak-SDKs sind im Kern oder in den Pflichtmodulen Abhängigkeit. Diese
   ADR legt für jedes Ziel das folgende Kriterium fest (die Abhängigkeitsregel selbst steht in
   [`SPEC-150`](../../../spec/spezifikation.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien)
   Nr. 2): Eine Client-Bibliothek des Ziels (SDK) ist als Abhängigkeit des Connector-Artefakts zulässig, wenn (a) sie
   die Timeout-Budgets ([`SPEC-162`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
   [`SPEC-163`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) je Aufruf durch den Connector erzwingen
   lässt, (b) sie die Zuordnung jeder Antwort zu den Fehlerklassen
   ([`SPEC-135`](../../../spec/spezifikation.md#spec-135--fehlerklassen-der-keycloak-admin-api),
   [`SPEC-139`](../../../spec/spezifikation.md#spec-139--fehlerklassen-und-ursachencodes-der-connectoren)) dem Connector
   überlässt und (c) sie nicht an eine Server-Version gekoppelt ist, die der Connector nicht unterstützt (jede weitere
   unterstützte Version braucht eigene E2E-Läufe,
   [`SPEC-170`](../../../spec/spezifikation.md#3-defaults-und-konstanten)); andernfalls ersetzt ein schmaler eigener
   Client das SDK. Für Keycloak ist der schmale eigene Client gewählt, weil der Gegenstand klein und die Operationsmenge
   geschlossen ist ([`SPEC-220`](../../../spec/spezifikation.md#spec-220--keycloak-gegenstand-operationen-und-abgleich)
   Nr. 2) und der Connector so die Kriterien (a) und (b) je Aufruf selbst erzwingt. Als HTTP-Transport ist der
   JDK-eigene HTTP-Client Kandidat, weil er keine weitere Abhängigkeit trägt; gewählt wird der Transport, der die
   Timeout-Budgets [`SPEC-162`](../../../spec/spezifikation.md#3-defaults-und-konstanten) und
   [`SPEC-163`](../../../spec/spezifikation.md#3-defaults-und-konstanten) je Aufruf erzwingen kann. Basispfad und Realm
   sind Konfiguration, damit die unterstützten Keycloak-Versionen (Default
   [`SPEC-170`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) ohne Codeänderung am Endpunkt-Präfix
   auskommen. Port, Abbildung und manuelle Entscheidung über Aufträge, auch ihre Sperre für die eigene Person, sind die
   des gemeinsamen Vertrags ([ADR-0018](0018-provisionierungsziele-connector-vertrag.md)). Die Zuordnung der Antworten
   der Admin API zu Fehlerklassen und Zuständen legen
   [`SPEC-135`](../../../spec/spezifikation.md#spec-135--fehlerklassen-der-keycloak-admin-api) und
   [`SPEC-119`](../../../spec/spezifikation.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen)
   Nr. 3 fest; der Connector enthält keine fachliche Regel-Engine
   ([`SPEC-035`](../../../spec/spezifikation.md#spec-035--geschäftslogik-verbot-in-adaptern)).
5. **Zugangsdaten.** Der Connector authentisiert sich mit einer eigenen technischen Identität (Client Credentials,
   [`SPEC-141`](../../../spec/spezifikation.md#spec-141--zugangsdaten-transportabsicherung-und-redaction) Nr. 4),
   getrennt von jedem Inbound-Pfad, weil ein Inbound-Principal sonst Administrationsrechte erbte; die Rechte begrenzt
   [`SPEC-095`](../../../spec/spezifikation.md#spec-095--berechtigungs--und-mandantengrenzen) und zusätzlich der
   Betreiber im Keycloak nach
   [`SPEC-212`](../../../spec/spezifikation.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers);
   `KC-E2E-007` belegt das für die gepinnte Version.
6. **Verantwortung.** `blf-security-oidc` ist ein wiederverwendbares Framework-Artefakt; der Keycloak-Connector ist das
   Connector-Artefakt `open-iam-connector-keycloak`, ein Adapter ohne Aufnahme in den BLF-BOM. Jedes Release liefert
   beide, eine Anwendung bindet jeden nur bei Bedarf ein
   ([`SPEC-109`](../../../spec/spezifikation.md#spec-109--oidc--und-keycloak-artefakte),
   [`SPEC-110`](../../../spec/spezifikation.md#spec-110--iam-artefaktmatrix)). Keine Keycloak-SDK- oder
   REST-Abhängigkeit und keine JWT-Bibliothek im `blf-api`, im Kern oder in den Pflichtmodulen der IAM-Libraries
   ([`SPEC-106`](../../../spec/spezifikation.md#spec-106--dependency--sbom--und-security-gates)); „Kern ohne IAM-Wissen“
   legt [ADR-0008](0008-generischer-framework-kern.md) fest.
7. **Konsistenz.** Die lokal-atomare Persistierung von Mutation, Audit, Auftrag und Outbox gilt nach
   [ADR-0006](./0006-transaktionale-outbox.md); Keycloak-Aufrufe erfolgen nach dem Commit, eine verteilte
   ACID-Transaktion gibt es nicht
   ([`SPEC-094`](../../../spec/spezifikation.md#spec-094--outbox-wiederholung-und-konvergenz)). Ein Realm ist kein
   Mandant ([ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md)); ein Mandant kann einen oder mehrere Realms
   eines Ziels verwenden, und die Zuordnung ist explizit und fail-closed
   ([`SPEC-095`](../../../spec/spezifikation.md#spec-095--berechtigungs--und-mandantengrenzen)).
8. **Testinstanz und Tests.** Das Gate-Target startet die Keycloak-Instanz als Container aus einem per Digest fixierten
   Image mit einer versionierten Realm-/Client-/Rollen-Importdatei und ohne Produktivcredentials; der Testcode erhält
   nur Endpunkt und Testcredentials aus der Umgebung. Kandidat für die Container-Orchestrierung ist Docker Compose. Für
   `KC-E2E-004` und `KC-E2E-005` wird die Antwort der Admin API zwischen Connector und echtem Keycloak durch einen
   fehlerinjizierenden Proxy im Container-Verbund gestört (Timeout nach Zielwirkung, 403, 429, 5xx, Ausfall); ein
   Produkt für den Proxy benennt diese ADR nicht. Die OIDC-Negativtests (`make oidc-security-check`) laufen gegen einen
   testeigenen Issuer mit eigenem Schlüsselpaar und JWKS-Endpunkt, weil sich manipulierte Signatur, `alg=none`,
   Algorithmuswechsel und abgelaufene Tokens an einem echten Keycloak nicht kontrolliert erzeugen lassen; die
   Integration mit dem echten IdP prüfen `KC-E2E-001` und `KC-E2E-002`. Bericht und Harness legt
   [`SPEC-117`](../../../spec/spezifikation.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness) fest, die
   Nachweise [`SPEC-098`](../../../spec/spezifikation.md#spec-098--veröffentlichung-und-nachweise).
   Anwendungsspezifische Szenarien ersetzen die generische BLF-E2E-Suite nicht
   ([ADR-0015](./0015-end-to-end-teststrategie-und-paritaet-der-kompositionen.md)).

## Verglichene Alternativen

### Zuschnitt der Integration

| Option | Vorteil | Nachteil |
|---|---|---|
| A — Keycloak als Pflicht-IdP und Pflicht-Ziel in einem gemeinsamen Keycloak-Modul | Eine Konfiguration und ein Client für Token und Administration; Adminrollen lassen sich unmittelbar als Berechtigung lesen | [`LH-RB-07`](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc) und [`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) schließen Keycloak als Pflicht-IdP und die Ableitung der Fachautorisierung aus Realm-Rollen aus; gemeinsame Credentials verbinden zwei Vertrauensgrenzen, die [`ARC-041`](../../../spec/architecture.md#arc-041--zwei-unabhängige-trust-boundaries) trennt |
| B — IdP-spezifischer Code im BLF-Kern | Keine Adapterschicht, kürzester Weg zum Keycloak-Aufruf | Verletzt Providerneutralität und Dependency Inversion ([`ARC-042`](../../../spec/architecture.md#arc-042--modulgrenzen-und-dependency-inversion)); der Kern wäre nicht mehr IAM-unabhängig, und die Keycloak-Abhängigkeit stünde im Abhängigkeitsbaum der Library-Module ([`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung)) |
| C — Provisionierung ohne Verifikation (HTTP-Erfolg gilt als Wirkung) | Kein Lesezugriff und keine Reconciliation nötig | Ein 2xx belegt den Zielzustand nicht, und ein Timeout nach Zielwirkung bliebe unerkannt; [`LH-FA-25`](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) verlangt die Verifikation, [`SPEC-094`](../../../spec/spezifikation.md#spec-094--outbox-wiederholung-und-konvergenz) schließt HTTP-2xx allein als Erfolgsnachweis aus |
| **D — Zwei unabhängige, einzeln einzubindende Adapter: OIDC-Adapter inbound, Keycloak-Connector outbound** | Klar testbare Ports und Vertrauensgrenzen; getrennte Credentials; der Kern bleibt providerneutral, und jeder Adapter ist ohne den anderen austauschbar | Zwei Module, zwei Konfigurationen und zwei technische Identitäten sind zu betreiben; das Mapping zwischen Token-Principal und Zielsystemkonto ist explizit zu pflegen |

### Werkzeugklasse für die Token-Validierung

| Option | Vorteil | Nachteil |
|---|---|---|
| A — Eigenbau auf den JDK-Kryptoprimitiven | Keine Fremdabhängigkeit | Sicherheitskritischer Eigencode für JWS-Verarbeitung, JWKS-Cache und Rotation; jeder Fehler ist ein Bypass der Vertrauensgrenze |
| **B — JOSE-/JWT-Bibliothek ohne Framework-Bindung (Kandidaten: Nimbus JOSE+JWT, jose4j, java-jwt)** | Geprüfte Verarbeitung von JWS und JWKS; im Adaptermodul gekapselt und austauschbar | Eine Fremdabhängigkeit mit eigenem Release-Rhythmus; die Algorithmus-Erzwingung ist je Bibliothek eigens durch die Negativtests nachzuweisen |
| C — Resource-Server-Unterstützung eines Anwendungs-Frameworks (Kandidaten: Spring Security, Ktor-Authentifizierung) | Fertige Filterkette und Konfiguration | Bindet den generischen Adapter an ein Web-Framework, dessen Wahl Sache der Anwendung ist und das für die Library-Module keine Pflicht sein darf ([`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung)) |
| D — Token-Introspection am IdP statt lokaler Validierung | Widerruf wirkt sofort; kein JWKS-Cache | [`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze) verlangt die kryptographische Signaturprüfung; jede Anfrage hinge an der Erreichbarkeit des IdP |

### Werkzeugklasse für den Keycloak-Admin-Zugriff

| Option | Vorteil | Nachteil |
|---|---|---|
| **A — Schmaler eigener Client auf der Admin REST API** | Keine Keycloak-Bibliothek im Abhängigkeitsbaum der Anwendung; Fehlerklassifikation, Timeouts und 429-Behandlung liegen beim Projekt und sind gegen ein Fake-Zielsystem mit Effektjournal testbar; Basispfad und Realm sind Konfiguration | Das Projekt pflegt die genutzte Teilmenge der API und muss sie je unterstützter Keycloak-Version prüfen |
| B — Keycloak-eigener Admin-Client | Typisierte Aufrufe, vom Hersteller gepflegt | Zieht nach Annahme zum Prüfen eine eigene HTTP- und JAX-RS-Schicht in die Anwendung; ob Timeouts je Aufruf und Fehlerklassifikation durch den Connector erzwingbar sind und ob die Bibliothek an nicht unterstützte Server-Versionen koppelt (Kriterien (a) bis (c) der Entscheidung), wäre je Version nachzuweisen |
| C — Erweiterung im Keycloak-Server oder Zugriff auf dessen Datenbank | Direkter Zugriff auf den Zielzustand | Setzt Eingriffe in den Betrieb des Zielsystems voraus, die die Spezifikation nicht vorsieht, und umgeht dessen Autorisierung und Caches; [`ARC-041`](../../../spec/architecture.md#arc-041--zwei-unabhängige-trust-boundaries) nennt die Admin REST API als Schnittstelle |
| D — Generisches Provisionierungsprotokoll statt Admin REST API | Zielsystem-unabhängiger Transport | Setzt voraus, dass das Zielsystem dieses Protokoll bereitstellt; die Spezifikation legt die Admin REST API fest ([`ARC-041`](../../../spec/architecture.md#arc-041--zwei-unabhängige-trust-boundaries)) |

### Werkzeugklasse für die Testinstanz

| Option | Vorteil | Nachteil |
|---|---|---|
| **A — Echter Container, vom Gate-Target gestartet, Image per Digest, versionierter Realm-Import** | Entspricht [`SPEC-117`](../../../spec/spezifikation.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness); funktioniert im Docker-only-Lauf ohne Container-Zugriff aus dem Testcode; jede Komposition nutzt dieselbe Fixture | Der Start kostet Zeit und braucht eine Deadline statt fester Pausen; Image und Realm-Import sind zu pflegen |
| B — Container-Start aus dem Testcode (Kandidat: Testcontainers) | Lebenszyklus der Instanz im Test, gängig in JUnit | Der Testlauf braucht Zugriff auf die Container-Laufzeit, im Docker-only-Lauf also einen Durchgriff auf den Docker-Daemon aus dem Test-Container |
| C — Nur Fake- oder Mock-OIDC-Server | Schnell und vollständig kontrollierbar | Kein echter Keycloak; [`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) und [`LH-RB-07`](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc) verlangen eine reale Testinstanz; Admin-Verhalten und Token-Form des IdP blieben ungeprüft |
| D — Dauerhaft betriebene, geteilte Keycloak-Instanz | Kein Start je Lauf | Zustand läuft zwischen Läufen auseinander, die Version ist nicht fixiert, und [`SPEC-117`](../../../spec/spezifikation.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness) verlangt eine isolierte Instanz mit deterministischem Realm |

Gewählt ist in jeder Tabelle die fett gesetzte Zeile; genannte Produkte sind Kandidaten für ihre Klasse.

## Konsequenzen

- Positiv: Der OIDC-Adapter ist ohne Keycloak nutzbar, und die JWT-Bibliothek ist hinter dem providerneutralen
  `SecurityContext` austauschbar; der Connector lässt sich gegen ein Fake-Zielsystem mit Effektjournal testen, und der
  Connector bringt keine Keycloak-Bibliothek in die Abhängigkeiten der Anwendung.
- Positiv: Zwei getrennte Vertrauensgrenzen mit getrennten technischen Identitäten: Ein Inbound-Token ist kein
  Credential für den Admin-Zugriff auf Keycloak, und das Connector-Konto trägt keine Rechte eines Endbenutzers
  ([`SPEC-095`](../../../spec/spezifikation.md#spec-095--berechtigungs--und-mandantengrenzen)).
- Negativ: Der eigene Admin-Client muss Änderungen der Admin REST API in den unterstützten Keycloak-Versionen
  nachvollziehen; jede unterstützte Version ist durch die E2E-Szenarien nachzuweisen
  ([`SPEC-117`](../../../spec/spezifikation.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness)); welche
  Version unterstützt wird, führt die Spezifikation als Default
  ([`SPEC-170`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).
- Negativ: Gecachte Schlüssel gelten bis zur nächsten Aktualisierung; ein beim IdP widerrufener Schlüssel wirkt im
  Adapter erst nach Ablauf der Cache-Dauer `JWKS_CACHE_TTL`
  ([`SPEC-158`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).
- Negativ: Wer beim Identity Provider einen in der Konfiguration genannten Claim setzt, bestimmt die Eingaben, die
  daraus entstehen, den Mandanten allein unter denen, für die der Aussteller gilt; ohne `permissionsClaim` greifen
  Regeln nicht, die an Berechtigungen des Sicherheitskontexts hängen.
- Negativ: Gilt ein Aussteller für eine Liste, verlangt ein neuer Mandant eine Änderung der Konfiguration, bevor er
  angelegt werden kann.
- Negativ: Der testeigene Issuer der OIDC-Negativtests deckt keine IdP-spezifischen Abweichungen bei Claim-Form und
  Token-Typ ab; `KC-E2E-001` und `KC-E2E-002` gegen den echten Keycloak schließen diese Lücke, und die Typregel ist je
  Issuer zu konfigurieren.
- Negativ: Zwei technische Identitäten mit getrennten Rechten und eine Mappingpflege zwischen Token-Principal und
  Zielsystemkonto sind zu betreiben; die Rollenmenge des Service-Accounts führt
  [`SPEC-095`](../../../spec/spezifikation.md#spec-095--berechtigungs--und-mandantengrenzen); welche Rollen das je
  gepinnter Keycloak-Version sind, ermittelt `KC-E2E-007` in jedem Lauf (Bericht `requiredRolesPerTask`).
- Folgepflicht: Die Policy der Anbindung eines Mandanten verantwortet dessen Security Officer, die Rolle im laufenden
  System ([`SPEC-202`](../../../spec/spezifikation.md#spec-202--rollen-und-freigaben) Nr. 12,
  [ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)), und die Betreiberanleitung übernimmt
  die Rollenmenge, die `KC-E2E-007` ermittelt
  ([`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze),
  [`SPEC-095`](../../../spec/spezifikation.md#spec-095--berechtigungs--und-mandantengrenzen),
  [`SPEC-098`](../../../spec/spezifikation.md#spec-098--veröffentlichung-und-nachweise)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeugklassen: [ADR-0014](./0014-solid-und-architecture-fitness-functions.md)) | Kein Keycloak-SDK und keine Keycloak-REST-Abhängigkeit in `blf-api` und im Kern, keine JWT-Bibliothek dort, keine Rückkante vom Kern zum Keycloak-Adapter ([`SPEC-061`](../../../spec/spezifikation.md#spec-061--modul-abhängigkeitsregeln), [`ARC-042`](../../../spec/architecture.md#arc-042--modulgrenzen-und-dependency-inversion)); die Regelkonfiguration führt die Keycloak-Koordinaten und die gewählte JWT-Bibliothek als verbotene Kernabhängigkeit | `make architecture-check` |
| OIDC-Negativtests gegen einen testeigenen Issuer (JUnit, JWT-Bibliothek des Adapters zum Erzeugen der Tokens) | Falscher Issuer oder falsche Audience, manipulierte Signatur, abgelaufenes Token, unzulässiger Algorithmus, ID-Token als Bearer, manipulierte Discovery-/JWKS-Antwort (`SEC-19`), Berechtigungsclaim falschen Typs: jeweils `TOKEN_REJECTED` und keine Mutation; ungültige Adapterkonfiguration, auch ein Aussteller ohne oder mit doppelter Angabe seiner Mandanten: `OIDC_CONFIGURATION_INVALID`; ein Mandant, für den der Aussteller nicht gilt: `ACCESS_DENIED` (`SEC-80`); ohne `permissionsClaim` leere `permissions`; Secrets nicht in Logs und Reports ([`SPEC-096`](../../../spec/spezifikation.md#spec-096--authentisierungs--und-connector-negativtests), [`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze)) | `make oidc-security-check` |
| Keycloak-Container mit Digest-fixiertem Image und Realm-Import | `KC-E2E-001` und `KC-E2E-002`: gültiges Token führt zu genau einer autorisierten Mutation; ungültige Signatur, Issuer, Audience, Ablauf und ID-Token führen zu `TOKEN_REJECTED` (REST: 401, [`SPEC-120`](../../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)) ohne Mutation und Provisionierung ([`SPEC-117`](../../../spec/spezifikation.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness)) | `make keycloak-e2e-embedded`, `make keycloak-e2e-distributed` |
| Keycloak-Container mit Digest-fixiertem Image und Realm-Import; fehlerinjizierender Proxy zwischen Connector und Keycloak | `KC-E2E-003` bis `KC-E2E-010`: Zuweisung, Entzug, Joiner, Leaver, Löschen, Mehrdeutigkeit, nicht verwaltete Benutzer, Timeout nach Zielwirkung, Replay, 403/429/5xx, Ausfall, Wiederanlauf, falsches Realm-Mapping, Drift, Rechtegrenze der technischen Identität: Konvergenz ohne doppelte Wirkung, Retry und Quarantäne nach [`SPEC-135`](../../../spec/spezifikation.md#spec-135--fehlerklassen-der-keycloak-admin-api), keine Cross-Realm-Wirkung; der Teilfall fremder Mandant entspricht `E2E-010` ([`SPEC-097`](../../../spec/spezifikation.md#spec-097--keycloak-integrations-e2e), [`SPEC-117`](../../../spec/spezifikation.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness)) | `make keycloak-e2e-embedded`, `make keycloak-e2e-distributed` |
| Report-Prüfung (JUnit XML und JSON) | Die Berichte tragen die Komposition (`runtime`), Commit, Artefakt-Digest, Image-Digest, Keycloak-Version und Evidence-Referenzen, enthalten keine Secrets, und kein Pflichtfall fehlt oder wurde übersprungen ([`SPEC-117`](../../../spec/spezifikation.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness), [`ARC-044`](../../../spec/architecture.md#arc-044--testgrenzen-und-parität-der-kompositionen)) | `make keycloak-e2e-report` |

`make keycloak-e2e-embedded` und `make keycloak-e2e-distributed` sind Pflichtchecks jedes Release. Exit-Codes und das
Verhältnis zu den BLF-Gates legt [`SPEC-098`](../../../spec/spezifikation.md#spec-098--veröffentlichung-und-nachweise)
fest.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Pflichtfall aus
  [`SPEC-096`](../../../spec/spezifikation.md#spec-096--authentisierungs--und-connector-negativtests) vom Adapter
  akzeptiert wird (etwa manipulierte Signatur, unzulässiger Algorithmus, ID-Token als Bearer oder manipulierte
  Discovery-Antwort), wenn `KC-E2E-002` eine Mutation oder Provisionierung nach ungültigem Token zeigt oder wenn
  `KC-E2E-004` oder `KC-E2E-005` eine doppelte Wirkung oder eine stille Erfolgsmeldung ausweist
  ([`SPEC-117`](../../../spec/spezifikation.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness)); dann stehen
  Bibliothekswahl, Typregel und Fehlerklassifikation des Clients erneut zur Entscheidung (Messgröße: ein solcher Fall
  genügt);
- die unterstützte Keycloak-Version ([`SPEC-170`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) einen vom
  eigenen Client genutzten Endpunkt nicht oder anders trägt, das gewählte Credential-Verfahren vom HTTP-Transport nicht
  unterstützt wird, `KC-E2E-007` (a) bis (d) für die gepinnte Version nicht bestehbar ist oder die gewählte
  JWT-Bibliothek eines der Kriterien aus der Entscheidung nicht erfüllt (Messgröße: ein Pflichtfall, der nicht besteht).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |

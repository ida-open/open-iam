# ADR-0016: Identity Provider und Provisioning Connector Integration

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-25`](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
[`LH-FA-46`](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[`LH-FA-49`](../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten),
[`LH-QA-23`](../../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion),
[`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e),
[`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung),
[`LH-RB-07`](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0008](0008-generischer-framework-kern.md),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md),
[ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md)

**Schärft:**
[`SPEC-212`](../../../spec/specification.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers),
[`SPEC-170`](../../../spec/specification.md#3-defaults-und-konstanten),
[`ARC-016`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-041`](../../../spec/architecture.md#arc-041--zwei-unabhängige-trust-boundaries),
[`ARC-042`](../../../spec/architecture.md#arc-042--modulgrenzen-und-dependency-inversion),
[`ARC-043`](../../../spec/architecture.md#arc-043--provisionierungszustandsmaschine),
[`ARC-044`](../../../spec/architecture.md#arc-044--testgrenzen-und-parität-der-kompositionen),
[`ARC-050`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-055`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-042`](../../../spec/specification.md#spec-042--security-context),
[`SPEC-091`](../../../spec/specification.md#spec-091--inbound-oidc-vertrauensgrenze),
[`SPEC-092`](../../../spec/specification.md#spec-092--providerneutraler-securitycontext),
[`SPEC-093`](../../../spec/specification.md#spec-093--provisioning-port-und-mapping),
[`SPEC-094`](../../../spec/specification.md#spec-094--outbox-wiederholung-und-konvergenz),
[`SPEC-095`](../../../spec/specification.md#spec-095--berechtigungs--und-mandantengrenzen),
[`SPEC-096`](../../../spec/specification.md#spec-096--authentisierungs--und-connector-negativtests),
[`SPEC-097`](../../../spec/specification.md#spec-097--keycloak-integrations-e2e),
[`SPEC-098`](../../../spec/specification.md#spec-098--veröffentlichung-und-nachweise),
[`SPEC-109`](../../../spec/specification.md#spec-109--oidc--und-keycloak-artefakte),
[`SPEC-117`](../../../spec/specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness),
[`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen),
[`SPEC-135`](../../../spec/specification.md#spec-135--fehlerklassen-der-keycloak-admin-api),
[`SPEC-139`](../../../spec/specification.md#spec-139--fehlerklassen-und-ursachencodes-der-connectoren),
[`SPEC-035`](../../../spec/specification.md#spec-035--geschäftslogik-verbot-in-adaptern),
[`SPEC-106`](../../../spec/specification.md#spec-106--dependency--sbom--und-security-gates),
[`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix),
[`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag),
[`SPEC-141`](../../../spec/specification.md#spec-141--zugangsdaten-transportabsicherung-und-redaction),
[`SPEC-150`](../../../spec/specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien),
[`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien),
[`SPEC-162`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-163`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-220`](../../../spec/specification.md#spec-220--keycloak-gegenstand-operationen-und-abgleich),
[`SPEC-225`](../../../spec/specification.md#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund),
[`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung),
[`SPEC-309`](../../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke),
[`SPEC-363`](../../../spec/specification.md#spec-363--bestandsaufnahme-der-zielsysteme),
[`SPEC-364`](../../../spec/specification.md#spec-364--zuordnen-ausnehmen-und-aufheben),
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis),
[`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen),
[`SPEC-365`](../../../spec/specification.md#spec-365--erstübernahme-und-schutz-des-abgleichsmerkmals),
[`SPEC-408`](../../../spec/specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme),
[`SPEC-450`](../../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen),
[`SPEC-452`](../../../spec/specification.md#spec-452--abbildung-eines-ziels-schema),
[`ARC-095`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-480`](../../../spec/specification.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext)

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
([`SPEC-091`](../../../spec/specification.md#spec-091--inbound-oidc-vertrauensgrenze)) von der Outbound-Provisionierung
([`SPEC-093`](../../../spec/specification.md#spec-093--provisioning-port-und-mapping),
[`ARC-041`](../../../spec/architecture.md#arc-041--zwei-unabhängige-trust-boundaries)) und legt die bindenden
Festlegungen beider Seiten fest: Token-Prüfung, Algorithmus-Allowlist, Token-Typ und Schlüsselrotation
([`SPEC-091`](../../../spec/specification.md#spec-091--inbound-oidc-vertrauensgrenze)), Fehlercodes und HTTP-Abbildung
([`SPEC-120`](../../../spec/specification.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts),
[`SPEC-129`](../../../spec/specification.md#spec-129--transportabbildung-der-fehlercodes)), Zustandsmaschine
([`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen)
Nr. 3)
und die Fehlerklassen der Admin API
([`SPEC-135`](../../../spec/specification.md#spec-135--fehlerklassen-der-keycloak-admin-api)). Die Keycloak-Anbindung
mit Credential-Verfahren, Rollenmenge, Provisionierungsumfang und Verantwortlichen führt
[`SPEC-095`](../../../spec/specification.md#spec-095--berechtigungs--und-mandantengrenzen); Abrufintervall und
Cache-Dauer der Signaturschlüssel führt die Spezifikation als Defaults
([`SPEC-157`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-158`](../../../spec/specification.md#3-defaults-und-konstanten)), ebenso die Uhrzeittoleranz
([`SPEC-171`](../../../spec/specification.md#3-defaults-und-konstanten)) und die Regel für die unterstützte
Keycloak-Version samt Pinning des Image-Digests der Testinstanz
([`SPEC-170`](../../../spec/specification.md#3-defaults-und-konstanten)).

Programme brauchen in Keycloak Rechte, die denselben Regeln folgen wie die von Personen. Keycloak führt dafür je
Client einen Service-Account; Proben gegen Keycloak 26.8.2 ([Belege](#belege)) zeigen: Er heißt `service-account-` und
die `clientId` in Kleinschreibung, die exakte Suche findet ihn, die ungefilterte Benutzerliste nicht. Realm-Rollen,
Client-Rollen und Rollen aus Gruppen wirken auf neu ausgestellte Tokens. Das Deaktivieren verhindert neue Tokens, und
die Introspektion meldet zuvor ausgestellte als inaktiv; nach dem Entziehen einer Rolle trägt ein zuvor ausgestelltes
Token sie weiter. Nach dem Löschen des Service-Accounts scheitert der Tokenabruf des Clients, und ein anschließender
Abruf über den Client nennt einen neuen, aktiven Benutzer. Verwaltungsrollen aus einer Gruppe nennt allein die Abfrage
der effektiven Rollen. Beim Client der technischen Identität ohne den Client-Scope `kc-admin-api` war der erprobte
Aufruf der Admin API 401. Mit `manage-users` und `view-clients` gelingen die erprobten Aufgaben am Service-Account,
aber die Installations-Endpunkte liefern die Geheimnisse anderer Clients. Ohne Sicht auf `realm-management`
antworten die Abfragen der effektiven Rollen ohne Fehler mit leerer Liste. Feingranulare Administrationsberechtigungen
begrenzen die Sicht auf genannte Clients. Mit ihnen und `manage-users` bleiben auch Rollen und Gruppen außerhalb der
Positivliste zuweisbar. Der Realm `master` führt keinen Client `realm-management`; er führt für sich `master-realm`
und je weiterem Realm einen Client `<realm>-realm`. Allein mit `query-users`, `query-clients`, `query-groups` und
`view-users` und Berechtigungen auf Clients, Benutzer, Rollen und Gruppen gelingen die erprobten Aufgaben an Benutzern,
Zuordnungen außerhalb der Berechtigungen sind 403, und Verwaltungsrechte bleiben erkennbar; mit zusätzlichem
`view-realm` antworten die Abfragen der effektiven Rollen ohne Fehler leer, auch die nach den eigenen. Mit derselben
Einrichtung findet die technische Identität ihr Konto und die genannten Clients; ihre effektiven Rollen sind genau die
vier, und weitere erscheinen in derselben Abfrage. Zuordnungen liest sie über die unmittelbaren Abrufe zurück, auch eine
Realm-Rolle ohne Berechtigung; die Gesamtansicht blendet diese aus. Für Rollen eines nicht genannten Clients antworten
die Abrufe erfolgreich mit leerer Liste. Sie setzt Kennwort und E-Mail-Adresse jedes erprobten Benutzers, auch eines mit
`realm-admin`, und gibt sich selbst eine Rolle der Positivliste. Eine verneinende Berechtigung auf eine Gruppe schützt
deren Mitglieder; das Kennwortrecht für alle zu entziehen gelang auf den erprobten Wegen nur zusammen mit der
Verwaltung.

Entscheidungsdruck: Zuschnitt der Adapter und Werkzeugklassen so, dass der Kern keine Keycloak- oder Token-Bibliothek
kennt ([`ARC-042`](../../../spec/architecture.md#arc-042--modulgrenzen-und-dependency-inversion)), der Keycloak-Zugriff
testbar bleibt und die Vertrauensgrenzen getrennt sind. Der gemeinsame Vertrag aller Provisionierungsziele steht in
[`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag); diese ADR begründet die Keycloak-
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
   [`SPEC-091`](../../../spec/specification.md#spec-091--inbound-oidc-vertrauensgrenze) und bildet sie auf den
   providerneutralen `SecurityContext` ab ([`SPEC-042`](../../../spec/specification.md#spec-042--security-context),
   [`SPEC-092`](../../../spec/specification.md#spec-092--providerneutraler-securitycontext)); den Fehlercode
   `TOKEN_REJECTED` und die Transportabbildung legen
   [`SPEC-120`](../../../spec/specification.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts) und
   [`SPEC-129`](../../../spec/specification.md#spec-129--transportabbildung-der-fehlercodes) fest. Welcher Claim welches
   Feld speist, steht allein in der Konfiguration des Adapters
   ([`SPEC-480`](../../../spec/specification.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext)): Mandant
   und Angabe zur Identität kommen nur aus benannten Claims; `permissions` stammen allein aus dem Claim, den
   `permissionsClaim` nennt, ohne Voreinstellung, sodass weder `scope` noch Rollen oder Gruppen ungenannt beitragen;
   `principalType` ist der Text des Claims aus `principalTypeClaim` und ohne den Schlüssel `unknown`. Eine ungültige
   Konfiguration scheitert bei der Initialisierung, und Claims nennt sie allein auf der obersten Ebene des Tokens. Je
   Aussteller verlangt die Konfiguration genau eine Angabe der Mandanten, für die er gilt: `tenants` oder `allTenants`
   mit `allTenantsJustification` ([ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md)). Setzt der Adapter den
   Mandanten aus dem Claim und gilt der Aussteller nicht für ihn, weist er mit `ACCESS_DENIED` ab, ohne einen
   Sicherheitskontext zu bilden. Wer den Mandanten selbst setzt oder ihn als Gegenstand der Mandantenverwaltung nennt,
   fragt zuvor `permitsTenant` der öffentlichen API
   ([`SPEC-480`](../../../spec/specification.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext) Nr. 5).
   Welche Identität der Principal ist, bestimmt allein die Zuordnung des Frameworks
   ([ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md)); eine abweichende Angabe weist es ab.
   Anmeldung, Mehr-Faktor-Anmeldung und Single Sign-on bleiben beim Identity Provider. Die Fachautorisierung trifft die
   Policy-Prüfung des Frameworks; eine Keycloak-Adminrolle ist keine IAM-Berechtigung, weil Keycloak sonst zum
   Pflicht-IdP würde ([`LH-RB-07`](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc)).
2. **JWT-Bibliothek.** Die Validierung nutzt eine JOSE-/JWT-Bibliothek ohne Framework-Bindung, die nur das Adaptermodul
   als Implementierungsabhängigkeit trägt; ihre Typen erscheinen nicht in der öffentlichen API, und das BLF-BOM
   verwaltet sie nicht ([`SPEC-109`](../../../spec/specification.md#spec-109--oidc--und-keycloak-artefakte)).
   Kandidaten: Nimbus JOSE+JWT, jose4j, java-jwt; die Auswahl folgt den Kriterien, die die Negativtests
   ([`SPEC-096`](../../../spec/specification.md#spec-096--authentisierungs--und-connector-negativtests)) nachweisen: Die
   Allowlist ([`SPEC-091`](../../../spec/specification.md#spec-091--inbound-oidc-vertrauensgrenze) Nr. 1) wird vor der
   Schlüsselwahl erzwungen, `alg=none` wird nie akzeptiert, die Zeittoleranz ist konfigurierbar, der JWKS-Abruf ist
   cachefähig und ratenbegrenzbar ([`SPEC-091`](../../../spec/specification.md#spec-091--inbound-oidc-vertrauensgrenze)
   Nr. 3), und die Bibliothek verlangt weder Spring noch eine Servlet-API.
3. **Begründung der Inbound-Regeln** (die Festlegung steht in
   [`SPEC-091`](../../../spec/specification.md#spec-091--inbound-oidc-vertrauensgrenze) Nr. 1 bis 3). Nur asymmetrische
   Verfahren: Ein öffentlicher Verifikationsschlüssel darf nicht als gemeinsames Geheimnis eines symmetrischen
   Verfahrens dienen. Typregel nach RFC 9068 `typ` bzw. je Issuer konfiguriert: Nicht jeder IdP setzt `typ`, und die
   `aud`-Prüfung allein schließt ein ID-Token mit passender Audience nicht aus. Ratenbegrenzter Abruf bei unbekanntem
   `kid`: Ein ungebremster Abruf ließe sich zur Last auf den Issuer-Endpunkt missbrauchen; bereits geladene Schlüssel
   bleiben bei Nichterreichbarkeit gültig, weil sonst jeder IdP-Ausfall alle Aufrufe sperrte. Abrufintervall,
   Cache-Dauer und Mindestabstand beim unbekannten `kid` sind Defaults ohne Schlüssel in der Konfiguration des
   Adapters
   ([`SPEC-157`](../../../spec/specification.md#3-defaults-und-konstanten),
   [`SPEC-158`](../../../spec/specification.md#3-defaults-und-konstanten),
   [`SPEC-159`](../../../spec/specification.md#3-defaults-und-konstanten)); die Zeittoleranz ist der Default
   `TOKEN_CLOCK_SKEW` ([`SPEC-171`](../../../spec/specification.md#3-defaults-und-konstanten)). Der Abruf von Discovery
   und JWKS ist ein externer Datenfluss über eine eigene Vertrauensgrenze (`DF-17`, `TB-10`;
   [`SPEC-091`](../../../spec/specification.md#spec-091--inbound-oidc-vertrauensgrenze) Nr. 4,
   [`SPEC-134`](../../../spec/specification.md#6-externe-verträge)), mit der Bedrohung `THR-024` und dem Negativtest
   `SEC-19`.
4. **Outbound.** Der Keycloak-Connector implementiert `ProvisioningTarget`
   ([`SPEC-093`](../../../spec/specification.md#spec-093--provisioning-port-und-mapping)) und erfüllt den gemeinsamen
   Connector-Vertrag ([`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag)). Er nutzt
   einen schmalen, projekteigenen Client der Keycloak Admin REST API, der nur die gemappten Objekte abdeckt: den
   Konten-Lebenszyklus verwalteter Benutzer sowie die Zuordnung vorhandener Realm-/Clientrollen und Gruppen
   ([`SPEC-220`](../../../spec/specification.md#spec-220--keycloak-gegenstand-operationen-und-abgleich)); weder der
   Keycloak-eigene Admin-Client noch andere Keycloak-SDKs sind im Kern oder in den Pflichtmodulen Abhängigkeit. Diese
   ADR legt für jedes Ziel das folgende Kriterium fest (die Abhängigkeitsregel selbst steht in
   [`SPEC-150`](../../../spec/specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien)
   Nr. 2): Eine Client-Bibliothek des Ziels (SDK) ist als Abhängigkeit des Connector-Artefakts zulässig, wenn (a) sie
   die Timeout-Budgets ([`SPEC-162`](../../../spec/specification.md#3-defaults-und-konstanten),
   [`SPEC-163`](../../../spec/specification.md#3-defaults-und-konstanten)) je Aufruf durch den Connector erzwingen
   lässt, (b) sie die Zuordnung jeder Antwort zu den Fehlerklassen
   ([`SPEC-135`](../../../spec/specification.md#spec-135--fehlerklassen-der-keycloak-admin-api),
   [`SPEC-139`](../../../spec/specification.md#spec-139--fehlerklassen-und-ursachencodes-der-connectoren)) dem Connector
   überlässt und (c) sie nicht an eine Server-Version gekoppelt ist, die der Connector nicht unterstützt (jede weitere
   unterstützte Version braucht eigene E2E-Läufe,
   [`SPEC-170`](../../../spec/specification.md#3-defaults-und-konstanten)); andernfalls ersetzt ein schmaler eigener
   Client das SDK. Für Keycloak ist der schmale eigene Client gewählt, weil der Gegenstand klein und die Operationsmenge
   geschlossen ist ([`SPEC-220`](../../../spec/specification.md#spec-220--keycloak-gegenstand-operationen-und-abgleich)
   Nr. 2) und der Connector so die Kriterien (a) und (b) je Aufruf selbst erzwingt. Als HTTP-Transport ist der
   JDK-eigene HTTP-Client Kandidat, weil er keine weitere Abhängigkeit trägt; gewählt wird der Transport, der die
   Timeout-Budgets [`SPEC-162`](../../../spec/specification.md#3-defaults-und-konstanten) und
   [`SPEC-163`](../../../spec/specification.md#3-defaults-und-konstanten) je Aufruf erzwingen kann. Basispfad und Realm
   sind Konfiguration, damit die unterstützten Keycloak-Versionen (Default
   [`SPEC-170`](../../../spec/specification.md#3-defaults-und-konstanten)) ohne Codeänderung am Endpunkt-Präfix
   auskommen. Port, Abbildung und manuelle Entscheidung über Aufträge, auch ihre Sperre für die eigene Person, sind die
   des gemeinsamen Vertrags ([ADR-0018](0018-provisionierungsziele-connector-vertrag.md)). Die Zuordnung der Antworten
   der Admin API zu Fehlerklassen und Zuständen legen
   [`SPEC-135`](../../../spec/specification.md#spec-135--fehlerklassen-der-keycloak-admin-api) und
   [`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen)
   Nr. 3 fest; der Connector enthält keine fachliche Regel-Engine
   ([`SPEC-035`](../../../spec/specification.md#spec-035--geschäftslogik-verbot-in-adaptern)).
5. **Zugangsdaten.** Der Connector authentisiert sich mit einer eigenen technischen Identität (Client Credentials,
   [`SPEC-141`](../../../spec/specification.md#spec-141--zugangsdaten-transportabsicherung-und-redaction) Nr. 4),
   getrennt von jedem Inbound-Pfad, weil ein Inbound-Principal sonst Administrationsrechte erbte; die Rechte begrenzt
   [`SPEC-095`](../../../spec/specification.md#spec-095--berechtigungs--und-mandantengrenzen) und zusätzlich der
   Betreiber im Keycloak nach
   [`SPEC-212`](../../../spec/specification.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers);
   `KC-E2E-007` belegt das für die gepinnte Version.
6. **Verantwortung.** `blf-security-oidc` ist ein wiederverwendbares Framework-Artefakt; der Keycloak-Connector ist das
   Connector-Artefakt `open-iam-connector-keycloak`, ein Adapter ohne Aufnahme in den BLF-BOM. Jedes Release liefert
   beide, eine Anwendung bindet jeden nur bei Bedarf ein
   ([`SPEC-109`](../../../spec/specification.md#spec-109--oidc--und-keycloak-artefakte),
   [`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix)). Keine Keycloak-SDK- oder
   REST-Abhängigkeit und keine JWT-Bibliothek im `blf-api`, im Kern oder in den Pflichtmodulen der IAM-Libraries
   ([`SPEC-106`](../../../spec/specification.md#spec-106--dependency--sbom--und-security-gates)); „Kern ohne IAM-Wissen“
   legt [ADR-0008](0008-generischer-framework-kern.md) fest.
7. **Konsistenz.** Die lokal-atomare Persistierung von Mutation, Audit, Auftrag und Outbox gilt nach
   [ADR-0006](./0006-transaktionale-outbox.md); Keycloak-Aufrufe erfolgen nach dem Commit, eine verteilte
   ACID-Transaktion gibt es nicht
   ([`SPEC-094`](../../../spec/specification.md#spec-094--outbox-wiederholung-und-konvergenz)). Ein Realm ist kein
   Mandant ([ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md)); ein Mandant kann einen oder mehrere Realms
   eines Ziels verwenden, und die Zuordnung ist explizit und fail-closed
   ([`SPEC-095`](../../../spec/specification.md#spec-095--berechtigungs--und-mandantengrenzen)).
8. **Testinstanz und Tests.** Das Gate-Target startet die Keycloak-Instanz als Container aus einem per Digest fixierten
   Image mit einer versionierten Realm-/Client-/Rollen-Importdatei und ohne Produktivcredentials; der Testcode erhält
   nur Endpunkt und Testcredentials aus der Umgebung. Orchestriert wird mit Docker Compose. Für
   `KC-E2E-004` und `KC-E2E-005` wird die Antwort der Admin API zwischen Connector und echtem Keycloak durch einen
   fehlerinjizierenden Proxy im Container-Verbund gestört (Timeout nach Zielwirkung, 403, 429, 5xx, Ausfall); ein
   Produkt für den Proxy benennt diese ADR nicht. Die OIDC-Negativtests (`make oidc-security-check`) laufen gegen einen
   testeigenen Issuer mit eigenem Schlüsselpaar und JWKS-Endpunkt, weil sich manipulierte Signatur, `alg=none`,
   Algorithmuswechsel und abgelaufene Tokens an einem echten Keycloak nicht kontrolliert erzeugen lassen; die
   Integration mit dem echten IdP prüfen `KC-E2E-001` und `KC-E2E-002`. Bericht und Harness legt
   [`SPEC-117`](../../../spec/specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness) fest, die
   Nachweise [`SPEC-098`](../../../spec/specification.md#spec-098--veröffentlichung-und-nachweise).
   Anwendungsspezifische Szenarien ersetzen die generische BLF-E2E-Suite nicht
   ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)).
9. **Programme.** Rechte eines Programms gibt das Framework dem Service-Account eines Clients, den der Betrieb anlegt,
   über eine Identität der Art `SERVICE`
   ([`LH-FA-25`](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) f),
   [`LH-FA-49`](../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten)). Damit gelten Anfrage,
   Funktionstrennung, Rezertifizierung und Lebenszyklus ohne eigenen Weg, und das Framework braucht weder Clients zu
   verwalten noch Geheimnisse zu sehen. Die Festlegung steht in
   [`SPEC-220`](../../../spec/specification.md#spec-220--keycloak-gegenstand-operationen-und-abgleich) Nr. 8 und am Port
   in [`SPEC-450`](../../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) Nr. 2
   e) und f). Begründung:
   - a) Zugeordnet wird allein nach Bestätigung
     ([`SPEC-364`](../../../spec/specification.md#spec-364--zuordnen-ausnehmen-und-aufheben)), weil ein Service-Account
     bestehende Rechte tragen kann, die ein Abgleich über den Namen allein nicht zeigt.
   - b) Gefunden wird er mit der exakten Suche zu den Abgleichswerten der Dienstidentitäten, erkannt am Namensanfang.
     Die Suche ist in der Probe gezeigt und verlangt keine Operation an Clients. Der Abruf über den Client scheidet
     aus: Er nannte nach dem Löschen einen neuen Benutzer, ob er ihn anlegt, ist offen, und Bestandsaufnahme und
     Abgleich sollen nie schreiben.
   - c) Deaktiviert wird der Service-Account, nicht der Client: Die Wirkung auf Tokens ist in der Probe dieselbe, und
     der Client gehört dem Betrieb.
   - d) Gelöscht wird nie, weil danach der Tokenabruf des Clients scheitert; der Sollzustand folgt dem Muster der
     Gruppen
     ([`SPEC-225`](../../../spec/specification.md#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund) Nr. 4).
   - e) Attribute schreibt das Framework nicht: Der Service-Account gehört zum Client, nicht zu den Stammdaten der
     Identität.
   - f) Eine Rolle mit Rechten dort braucht für seine Identität eine Genehmigung wie bei einer Mehrnutzerklasse, weil
     ihn nutzt, wer das Client-Geheimnis kennt
     ([`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) g,
     [`SPEC-309`](../../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 8). Sie hängt am
     Konto und nicht an der Klasse, damit Benutzer von Personen direkt zuweisbar bleiben; deshalb wird auch das
     Zuordnen abgewiesen, solange nicht genehmigte Zuweisungen dadurch genehmigungspflichtig würden.
   - g) Ein Service-Account mit Verwaltungsrechten wird nicht zugeordnet, weil seine Verwaltung über das Framework
     Rechte am Realm verteilen oder wiederherstellen könnte
     ([`SPEC-220`](../../../spec/specification.md#spec-220--keycloak-gegenstand-operationen-und-abgleich) Nr. 8 g)).
     Erhält er sie später, bleiben Entzug und Deaktivieren verlangt, damit Sperre und Austritt nicht an ihnen scheitern;
     Zuordnen und Aktivieren folgen der Rechtegrenze. Steht er als Verwalterkonto in der geschützten Gruppe
     (Entscheidung 10 e), verweigert das Ziel Deaktivieren und Gruppenentzug; der Schutz vor Übernahme geht dann vor.
     Geprüft werden
     die effektiven Rollen, weil die unmittelbaren Zuordnungen Rechte aus Gruppen nicht zeigen. Eine Rolle von
     `realm-management` ordnet der Connector nie zu, weil die Grenze der Software nicht davon abhängen soll, was das
     Ziel verweigert.
     Rechte aus feingranularen Administrationsberechtigungen zeigen die effektiven Rollen nach Annahme zum Prüfen
     nicht; sie bleiben unerkannt, statt eine Erkennung zuzusagen, für die kein Weg erprobt ist.
   - h) Für einen im Ziel verschwundenen Service-Account gilt die Regel aller verwalteten Konten
     ([ADR-0018](0018-provisionierungsziele-connector-vertrag.md) Nr. 13); angelegt wird er nie.
10. **Rechte der technischen Identität.** Pflicht sind feingranulare Administrationsberechtigungen; aus
    `realm-management` trägt die technische Identität allein `query-users`, `query-clients`, `query-groups` und
    `view-users`. Ändern und Zuordnen geben ihr allein die Berechtigungen, an Rollen und Gruppen begrenzt auf die
    Positivliste. Die Festlegung steht in
    [`SPEC-212`](../../../spec/specification.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers).
    - a) So begrenzt das Ziel selbst die Zuordnungen an andere Benutzer auf die Positivliste, und der Nachweis am Ziel
      ist in der Probe erfüllbar; mit `manage-users` war er es nicht. Preis ist die Pflege je Rolle, Gruppe und Client.
    - b) **Selbsttest**
      ([`SPEC-220`](../../../spec/specification.md#spec-220--keycloak-gegenstand-operationen-und-abgleich) Nr. 9):
      Weil eine falsch eingerichtete Identität die Abfragen der effektiven Rollen ohne Fehler leer lässt, fragt der
      Connector vorher nach seinen eigenen Rollen, deren Antwort er kennt, und verweigert sonst. Verlangt ist die
      Menge genau, auch keine Rolle mehr: Mit einer weiteren Rolle von `realm-management` gälte die Begrenzung nach a)
      nicht mehr sicher. Preis ist, dass eine versehentlich vergebene Rolle den Connector stilllegt, auch Sperren und
      Austritte. Er tut das je Aufruf, weil sich die Einrichtung jederzeit ändern kann. Er deckt jede Arbeit und nicht
      allein Service-Accounts, weil dieselbe Einrichtung auch das Lesen verwalteter Konten trägt, auf das sich die
      Regel für verschwundene Konten stützt.
    - c) Deaktiviert wird vor allen übrigen Änderungen, damit eine fehlende Berechtigung Sperre und Austritt nicht
      aufhält. Ein abgewiesener Entzug oder ein abgewiesenes Deaktivieren hält die übrigen Entzüge nicht auf
      ([`SPEC-220`](../../../spec/specification.md#spec-220--keycloak-gegenstand-operationen-und-abgleich) Nr. 5):
      Rechte zu verringern ist auch teilweise besser, als bei der ersten Abweisung aufzuhören.
    - d) Eine Version ohne diese Möglichkeit ist nicht unterstützt, statt auf weitere Rollen zurückzufallen.
    - e) **Verwalterkonten:** Der verwaltete Realm führt keine; wo sich das nicht vermeiden lässt, stehen sie in einer
      Gruppe, an der eine verneinende Berechtigung der technischen Identität `manage-members` und
      `manage-membership-of-members` verweigert.
      Die Berechtigungen auf Benutzer kennen sonst keine Ausnahme, und das Kennwortrecht ließ sich auf den erprobten
      Wegen nicht für alle entziehen. Die eigene technische Identität ist ausgenommen, weil sonst jede Einrichtung die
      Gruppe bräuchte.
      Die Mitgliedschaft prüft das Framework nicht: Es sieht Verwaltungsrechte allein dort an, wo es sie für
      Service-Accounts braucht, und ein Prüflauf über alle Benutzer ist nicht festgelegt.
    - f) Was die Einrichtung nicht begrenzt, wird benannt statt zugesagt und hingenommen; die Grenzen führt
    [`SPEC-212`](../../../spec/specification.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers).
      Wer die Zugangsdaten der technischen Identität hat, ist wie ein Administrator der Benutzer zu behandeln.
11. **Lesen der Zuordnungen.** Die Festlegung steht in
    [`SPEC-220`](../../../spec/specification.md#spec-220--keycloak-gegenstand-operationen-und-abgleich) Nr. 6 und 10.
    - a) Gelesen werden die unmittelbaren Abrufe je Realm und genanntem Client, nie die Gesamtansicht, weil sie eine
      zugeordnete Realm-Rolle ohne Berechtigung verschweigt und ein Entzug oder eine fremde Zuordnung unbemerkt bliebe.
    - b) Vor dem Lesen sucht der Connector jeden genannten Client, weil die Abrufe für einen Client ohne Sicht
      erfolgreich leer antworten: Ohne die Suche sähe ein Entzug erledigt aus. Damit Sperre und Rücknahme daran nicht
      scheitern, deaktiviert und entzieht er dennoch, was er ohne den Client feststellen kann.
    - c) Die Standard-Rolle des Realms bleibt außer Betracht und darf nicht in der Positivliste stehen: Jeder Benutzer
      trägt sie, sie ergäbe je Konto eine Dauermeldung, und in der Positivliste entzöge sie der Connector jedem Konto,
      dem sie niemand zuweist. Erkannt wird sie am Namen, weil das Lesen des Realms eine ausgeschlossene Rolle
      verlangte.
    - d) Die Freigabe, die eine Client-Rolle aus der Positivliste nimmt, wird abgewiesen, solange Zuordnungen dieser
      Rolle bestehen, verwaltet oder mit offenem Entzug
      ([`SPEC-408`](../../../spec/specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme)
      Nr. 5 e)): Eine Verifikation führt allein Zuordnungen innerhalb der Positivliste, und ohne den Client läse sie
      kein Abruf; ein offener Entzug gälte als erledigt. Die Abweisung gilt je Rolle, weil eine Prüfung allein beim
      Streichen des ganzen Clients sich in zwei Schritten umgehen ließe: erst die Rolle, nach der nächsten Verifikation
      der Client. Geprüft wird an den Aufzeichnungen der Aufträge und nicht am Ziel, weil die Freigabe keine Verbindung
      aufbaut; Paare, die belegt nie verwaltet sind, zählen nicht, sonst hielte ein abgewiesener Auftrag die Rolle für
      immer. Einen Schalter, die Abweisung zu übergehen, gibt es nicht.
12. **Der Realm `master` ist kein Ziel.** Er führt keinen Client `realm-management` (Probe), an dem Selbsttest und
    Erkennen der Verwaltungsrechte hängen. Die Abbildung wird beim Vorlegen und Freigeben abgewiesen
    ([`SPEC-220`](../../../spec/specification.md#spec-220--keycloak-gegenstand-operationen-und-abgleich) Nr. 1 a)).

## Verglichene Alternativen

### Zuschnitt der Integration

| Option | Vorteil | Nachteil |
|---|---|---|
| A — Keycloak als Pflicht-IdP und Pflicht-Ziel in einem gemeinsamen Keycloak-Modul | Eine Konfiguration und ein Client für Token und Administration; Adminrollen lassen sich unmittelbar als Berechtigung lesen | [`LH-RB-07`](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc) und [`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) schließen Keycloak als Pflicht-IdP und die Ableitung der Fachautorisierung aus Realm-Rollen aus; gemeinsame Credentials verbinden zwei Vertrauensgrenzen, die [`ARC-041`](../../../spec/architecture.md#arc-041--zwei-unabhängige-trust-boundaries) trennt |
| B — IdP-spezifischer Code im BLF-Kern | Keine Adapterschicht, kürzester Weg zum Keycloak-Aufruf | Verletzt Providerneutralität und Dependency Inversion ([`ARC-042`](../../../spec/architecture.md#arc-042--modulgrenzen-und-dependency-inversion)); der Kern wäre nicht mehr IAM-unabhängig, und die Keycloak-Abhängigkeit stünde im Abhängigkeitsbaum der Library-Module ([`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung)) |
| C — Provisionierung ohne Verifikation (HTTP-Erfolg gilt als Wirkung) | Kein Lesezugriff und keine Reconciliation nötig | Ein 2xx belegt den Zielzustand nicht, und ein Timeout nach Zielwirkung bliebe unerkannt; [`LH-FA-25`](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) verlangt die Verifikation, [`SPEC-094`](../../../spec/specification.md#spec-094--outbox-wiederholung-und-konvergenz) schließt HTTP-2xx allein als Erfolgsnachweis aus |
| **D — Zwei unabhängige, einzeln einzubindende Adapter: OIDC-Adapter inbound, Keycloak-Connector outbound** | Klar testbare Ports und Vertrauensgrenzen; getrennte Credentials; der Kern bleibt providerneutral, und jeder Adapter ist ohne den anderen austauschbar | Zwei Module, zwei Konfigurationen und zwei technische Identitäten sind zu betreiben; das Mapping zwischen Token-Principal und Zielsystemkonto ist explizit zu pflegen |

### Werkzeugklasse für die Token-Validierung

| Option | Vorteil | Nachteil |
|---|---|---|
| A — Eigenbau auf den JDK-Kryptoprimitiven | Keine Fremdabhängigkeit | Sicherheitskritischer Eigencode für JWS-Verarbeitung, JWKS-Cache und Rotation; jeder Fehler ist ein Bypass der Vertrauensgrenze |
| **B — JOSE-/JWT-Bibliothek ohne Framework-Bindung (Kandidaten: Nimbus JOSE+JWT, jose4j, java-jwt)** | Geprüfte Verarbeitung von JWS und JWKS; im Adaptermodul gekapselt und austauschbar | Eine Fremdabhängigkeit mit eigenem Release-Rhythmus; die Algorithmus-Erzwingung ist je Bibliothek eigens durch die Negativtests nachzuweisen |
| C — Resource-Server-Unterstützung eines Anwendungs-Frameworks (Kandidaten: Spring Security, Ktor-Authentifizierung) | Fertige Filterkette und Konfiguration | Bindet den generischen Adapter an ein Web-Framework, dessen Wahl Sache der Anwendung ist und das für die Library-Module keine Pflicht sein darf ([`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung)) |
| D — Token-Introspection am IdP statt lokaler Validierung | Widerruf wirkt sofort; kein JWKS-Cache | [`SPEC-091`](../../../spec/specification.md#spec-091--inbound-oidc-vertrauensgrenze) verlangt die kryptographische Signaturprüfung; jede Anfrage hinge an der Erreichbarkeit des IdP |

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
| **A — Echter Container, vom Gate-Target gestartet, Image per Digest, versionierter Realm-Import** | Entspricht [`SPEC-117`](../../../spec/specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness); der Testcode braucht keinen Zugriff auf die Container-Laufzeit; jede Komposition nutzt dieselbe Fixture | Der Start kostet Zeit und braucht eine Deadline statt fester Pausen; Image und Realm-Import sind zu pflegen |
| B — Container-Start aus dem Testcode (Kandidat: Testcontainers) | Lebenszyklus der Instanz im Test, gängig in JUnit | Der Testlauf braucht Zugriff auf die Container-Laufzeit; Start und Abbau der Instanz liegen im Testcode statt im Gate-Target |
| C — Nur Fake- oder Mock-OIDC-Server | Schnell und vollständig kontrollierbar | Kein echter Keycloak; [`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) und [`LH-RB-07`](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc) verlangen eine reale Testinstanz; Admin-Verhalten und Token-Form des IdP blieben ungeprüft |
| D — Dauerhaft betriebene, geteilte Keycloak-Instanz | Kein Start je Lauf | Zustand läuft zwischen Läufen auseinander, die Version ist nicht fixiert, und [`SPEC-117`](../../../spec/specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness) verlangt eine isolierte Instanz mit deterministischem Realm |

### Rechte für Programme in Keycloak

| Option | Vorteil | Nachteil |
|---|---|---|
| **A — Vorhandenen Service-Account einer Dienstidentität zuordnen; das Framework vergibt Rollen und Gruppen allein aus genehmigten Anfragen und deaktiviert** | Governance und Lebenszyklus gelten ohne eigenen Weg; keine Rechte zur Konfiguration von Clients, keine Geheimnisse im Framework; wer das Geheimnis kennt, gibt sich allein keine Rechte | Der Betrieb legt Clients an; jede Rolle dort braucht eine Genehmigung, und das Zuordnen kann an Altbestand scheitern |
| B — Das Framework legt Clients mit Service-Account an | Selbstbedienung in einem Schritt | Braucht Rechte zur Konfiguration von Clients und die Ausgabe von Geheimnissen; Zugangsdaten sind nicht Gegenstand |
| C — Rechte von Programmen allein im Betrieb pflegen | Kein weiterer Code | Keine Anfrage, Rezertifizierung oder Sperre für Programmrechte |
| D — Wie A, aber ohne zusätzliche Genehmigungspflicht, wie bei gewöhnlichen Benutzern | Keine zusätzliche Regel; Regeln und Prozesse könnten zuweisen | Wer das Geheimnis kennt und zuweisen darf, gäbe sich allein Rechte |
| E — Keycloak-Benutzer insgesamt als Mehrnutzerklasse | Die vorhandene Regel genügt | Jede Rolle in einem Keycloak-Ziel bräuchte eine Genehmigung, auch für Personen |

### Verwaltungsrechte eines Service-Accounts

| Option | Vorteil | Nachteil |
|---|---|---|
| **A — Nicht zuordnen; später erhaltene erlauben nur Entzug und Deaktivieren** | Das Framework gibt einem privilegierten Konto nichts dazu; Sperre und Austritt wirken weiter | Solche Programme bleiben außerhalb der Governance; erkannt wird erst beim Lesen |
| B — Zuordnen und allein die Positivliste verwalten | Auch privilegierte Programme sind erfasst | Das Framework deaktivierte und reaktivierte ein Konto mit Verwaltungsrechten und gäbe ihm weitere |
| C — Nach dem Erhalt keinen Auftrag mehr ausführen | Keine Wirkung an privilegierten Konten | Sicherheitssperre, Austritt und Entzug blieben aus |

### Finden der Service-Accounts

| Option | Vorteil | Nachteil |
|---|---|---|
| **A — Exakte Suche zu den Abgleichswerten der Dienstidentitäten** | In der Probe gezeigte, lesende Suche; keine Aufzählung der Clients | Service-Accounts ohne Dienstidentität erscheinen nicht; bei pseudonymisiertem Quellattribut keine Suche; Erkennung am Namensanfang |
| B — Clients aufzählen und je Client den Service-Account abrufen | Vollständiger Bestand | Nach dem Löschen nannte der Abruf einen neuen Benutzer (Probe), sodass er schreiben kann |
| C — Clients aufzählen und je Client nach dem Namen suchen | Vollständiger Bestand, lesende Suche | Verlangt die Sicht auf alle Clients, die die technische Identität nicht trägt; eine Zuordnung braucht ohnehin eine Dienstidentität |
| D — Allein die Benutzerliste wie bei Benutzern | Kein Sonderfall | Die ungefilterte Liste enthält keine Service-Accounts (Probe) |

### Rechte der technischen Identität bei Keycloak

| Option | Vorteil | Nachteil |
|---|---|---|
| **A — Feingranulare Berechtigungen mit `query-users`, `query-clients`, `query-groups`, `view-users`** | Zuordnungen außerhalb der Berechtigungen 403; Verwaltungsrechte erkennbar; kein Geheimnis nicht genannter Clients auf den geprüften Wegen (Probe) | Pflege je Rolle, Gruppe und Client; Rechte an allen Benutzern, auch an Kennwort und E-Mail-Adresse; Rollen nicht genannter Clients bleiben unsichtbar; nur mit 26.8.2 erprobt; Geheimnisse genannter Clients bleiben lesbar |
| B — Feingranular mit `manage-users` und `query-clients` | Allein die Sicht auf Clients ist zu pflegen | Rollen und Gruppen außerhalb der Positivliste bleiben zuweisbar (Probe) |
| C — Wie A ohne `view-users` | Eine Rolle weniger | Verwaltungsrechte erscheinen als leere Liste ohne Fehler (Probe) |
| D — Wie A mit zusätzlichem `view-realm` | — | Die Abfrage der effektiven Rollen antwortet ohne Fehler leer (Probe) |
| E — `manage-users` und `view-clients` ohne feingranulare Berechtigungen | Keine Einrichtung je Client | Geheimnisse anderer Clients sind lesbar (Probe) |
| F — `manage-users` allein, Client-Kennungen vom Betreiber | Kein Geheimnis auf den erprobten Wegen lesbar | Verwaltungsrechte aus Gruppen und zusammengesetzten Rollen erscheinen als leere Liste ohne Fehler (Probe); neue Konfiguration je Client |
| G — `manage-users` und `view-realm` statt `view-clients` | Ohne feingranulare Berechtigungen | Erkennt von den erprobten mittelbaren Wegen allein die unmittelbare Gruppe (Probe) |

### Prüfung der eigenen Einrichtung

| Option | Vorteil | Nachteil |
|---|---|---|
| **A — Eigene Verwaltungsrollen vor jeder Arbeit lesen und bei jeder Abweichung von der Menge verweigern** | Eine Einrichtung, die Verwaltungsrechte unsichtbar lässt oder weitere Rechte gibt, fällt auf, bevor etwas geschieht | Zusätzliche Aufrufe; eine versehentlich vergebene Rolle legt auch Sperren und Austritte still; erkennt keine Berechtigungen; `query-users` und `query-groups` erscheinen auch allein aus `view-users` |
| D — Allein bei fehlenden Rollen verweigern | Eine versehentlich vergebene Rolle hält keine Sperre auf | Eine weitere Rolle wie `manage-users` höbe die Begrenzung nach Annahme zum Prüfen unbemerkt auf |
| B — Allein beim Erkennen an Service-Accounts prüfen | Benutzer werden unabhängig davon bearbeitet | Eine fehlerhafte Einrichtung bliebe bis zum ersten Programm unbemerkt |
| C — Der Einrichtung des Betreibers vertrauen | Keine Aufrufe | Eine leere Antwort gälte als keine Verwaltungsrechte |

### Schutz von Verwalterkonten

| Option | Vorteil | Nachteil |
|---|---|---|
| **A — Keine Verwalterkonten im verwalteten Realm, sonst eine Gruppe mit verneinender Berechtigung** | Das Ziel verweigert für Mitglieder Kennwort, E-Mail-Adresse, Deaktivieren und Verlassen der Gruppe (Probe); eine Berechtigung für alle | Wer fehlt, ist übernehmbar, und niemand prüft es; eine Sperre wirkt an Mitgliedern nicht, ein Austritt entzieht allein Rollen; Rollen der Positivliste bleiben zuweisbar |
| B — Verneinende Berechtigung je Verwalterkonto | Auch die Rollenzuweisung wird verweigert (Probe) | Eine Pflege je Konto |
| C — Das Kennwortrecht für alle Benutzer entziehen | Kein Konto wäre über das Kennwort übernehmbar | Auf den erprobten Wegen wurden Ändern, Deaktivieren und Löschen mit verweigert (Probe) |
| D — Allein als Restrisiko benennen | Keine zusätzliche Einrichtung | Die technische Identität könnte Administratoren des Realms übernehmen (Probe) |

### Lesen der Rollenzuordnungen

| Option | Vorteil | Nachteil |
|---|---|---|
| **A — Unmittelbare Abrufe je Realm und genanntem Client, vorher jeden Client suchen** | Auch Realm-Rollen ohne Berechtigung sichtbar (Probe); ein Client ohne Sicht fällt auf | Ein Abruf je Client; ein fehlender Client hält alle Aufträge mit Zuordnungen an |
| B — Gesamtansicht der Zuordnungen | Ein Abruf je Benutzer | Verschweigt Realm-Rollen ohne Berechtigung (Probe) |
| C — Unmittelbare Abrufe ohne Suche der Clients | Kein Anhalten wegen eines Clients | Ein Client ohne Sicht antwortet leer (Probe), und ein Entzug gälte als erledigt |
| D — Mitglieder je Rolle abrufen | Unabhängig vom Benutzer | Für Realm-Rollen 403 (Probe) |

### Der Realm `master`

| Option | Vorteil | Nachteil |
|---|---|---|
| **A — Als Ziel ausschließen** | Selbsttest und Erkennen der Verwaltungsrechte gelten in jedem verwalteten Realm gleich | Benutzer des Realms `master` lassen sich nicht verwalten |
| B — Eigene Erkennung über die Clients `<realm>-realm` und `master-realm` | `master` wäre verwaltbar | Nicht erprobt; Selbsttest, Berechtigungen und Verwalterkonten bräuchten eine zweite Form |
| C — Zulassen und dort allein keine Service-Accounts zuordnen | Benutzer sind verwaltbar | Der Selbsttest findet den Client `realm-management` nicht |

### Streichen einer Client-Rolle aus der Positivliste

| Option | Vorteil | Nachteil |
|---|---|---|
| **A — Freigabe abweisen, solange Zuordnungen der Rolle geführt werden** | Kein Entzug gilt als erledigt, ohne dass er gelesen wurde; keine neuen Daten | Auch eine einzelne Rolle bleibt, bis ihre Entzüge verifiziert sind; Zuordnungen anderer Herkunft ohne verifizierten Auftrag sieht die Prüfung nicht |
| B — Allein das Streichen des ganzen Clients abweisen | Rollen frei änderbar | In zwei Änderungen umgehbar |
| C — Je Paar und Rolle eine offene Zuordnung führen, bis ein Lesen ihr Fehlen bestätigt | Rollen frei änderbar | Neue Daten; Aufträge müssten Rollen außerhalb der Positivliste lesen |
| D — Allein den Betreiber vorher prüfen lassen | Keine Regel im System | Ein Versäumnis lässt Zuordnungen unbemerkt wirken |
| E — Bei der Freigabe am Ziel abfragen | Auch fremde Zuordnungen | Die Freigabe baute Verbindungen auf und hinge an der Erreichbarkeit des Ziels |

Gewählt ist in jeder Tabelle die fett gesetzte Zeile; genannte Produkte sind Kandidaten für ihre Klasse.

## Konsequenzen

- Positiv: Der OIDC-Adapter ist ohne Keycloak nutzbar, und die JWT-Bibliothek ist hinter dem providerneutralen
  `SecurityContext` austauschbar; der Connector lässt sich gegen ein Fake-Zielsystem mit Effektjournal testen, und der
  Connector bringt keine Keycloak-Bibliothek in die Abhängigkeiten der Anwendung.
- Positiv: Zwei getrennte Vertrauensgrenzen mit getrennten technischen Identitäten: Ein Inbound-Token ist kein
  Credential für den Admin-Zugriff auf Keycloak, und das Framework gibt dem Connector-Konto keine Rechte eines
  Endbenutzers
  ([`SPEC-095`](../../../spec/specification.md#spec-095--berechtigungs--und-mandantengrenzen)).
- Negativ: Der eigene Admin-Client muss Änderungen der Admin REST API in den unterstützten Keycloak-Versionen
  nachvollziehen; jede unterstützte Version ist durch die E2E-Szenarien nachzuweisen
  ([`SPEC-117`](../../../spec/specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness)); welche
  Version unterstützt wird, führt die Spezifikation als Default
  ([`SPEC-170`](../../../spec/specification.md#3-defaults-und-konstanten)).
- Negativ: Gecachte Schlüssel gelten bis zur nächsten Aktualisierung; ein beim IdP widerrufener Schlüssel wirkt im
  Adapter erst nach Ablauf der Cache-Dauer `JWKS_CACHE_TTL`
  ([`SPEC-158`](../../../spec/specification.md#3-defaults-und-konstanten)).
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
  [`SPEC-095`](../../../spec/specification.md#spec-095--berechtigungs--und-mandantengrenzen); dass sie je gepinnter
  Keycloak-Version genügt, belegt `KC-E2E-007` in jedem Lauf.
- Negativ: Weder Regeln noch Prozesse weisen einer Dienstidentität mit Service-Account Rechte dort zu. Wer das
  Client-Geheimnis kennt, nutzt genehmigte Rechte mit; zwei Personen gemeinsam, auch mit einer, die es kennt, geben
  ihm Rechte. Ausgestellte Tokens wirken bis zum Ablauf weiter, wo der Empfänger sie ohne Introspektion prüft.
- Negativ: Verwaltungsrechte nach der Zuordnung bemerkt das Framework erst beim nächsten Auftrag, Prüflauf oder bei
  der Bestandsaufnahme, und es entzieht sie nicht.
- Negativ: Die Bestandsaufnahme zeigt keine verwaisten Service-Accounts, auch keine mit Verwaltungsrechten.
- Negativ: Rechte eines Service-Accounts außerhalb der Positivliste bleiben und wirken nach dem Aktivieren wieder.
  Wird er im Ziel gelöscht, kann ein neuer, aktiver entstehen, auf den eine Sperre erst nach erneuter Zuordnung wirkt,
  obwohl ihr Auftrag erfolgreich ist; die Identität lässt sich löschen, während er aktiv ist. Ist die Identität schon
  `DELETED` oder das Abgleichsmerkmal nachträglich pseudonymisiert, lässt er sich nicht zuordnen.
- Negativ: Die technische Identität kann Kennwort und E-Mail-Adresse jedes Benutzers außerhalb der geschützten Gruppe
  setzen und ihn damit übernehmen und sich selbst Rollen der Positivliste geben; wer ihre Zugangsdaten hat, ist wie ein
  Administrator der Benutzer zu behandeln. Sie kann die Geheimnisse der Clients lesen, deren Rollen die Positivliste
  nennt, und sich als diese anmelden
  ([`SPEC-212`](../../../spec/specification.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers)).
- Negativ: Wer in der geschützten Gruppe fehlt, ist übernehmbar, und das Framework merkt das nicht. Ein Mitglied kann
  weiterhin Rollen der Positivliste erhalten und verlieren; ist es ein verwaltetes Konto, wirkt eine Sperre nicht, und
  ein Austritt entzieht allein die Rollen.
- Negativ: Rollen von Clients, die die Positivliste nicht nennt, finden weder die Prüfung auf Abweichungen noch die
  Bestandsaufnahme. Zuordnungen anderer Herkunft, die kein Auftrag verifiziert hat, bleiben nach dem Streichen eines
  Clients unentdeckt.
- Negativ: Wer eine Client-Rolle aus der Positivliste nimmt, muss zuerst ihre Entzüge bis zur Verifikation führen. Ist
  der Client in Keycloak gelöscht oder umbenannt, stellt der Betreiber ihn dafür wieder her. Solange für ein Konto kein
  Auftrag das Fehlen der Rolle bestätigt, bleibt die Freigabe abgewiesen.
- Negativ: Benutzer und Service-Accounts des Realms `master` verwaltet das Framework nicht.
- Negativ: Rechte aus der Standard-Rolle des Realms meldet das Framework nicht.
- Negativ: Ein nicht gefundener genannter Client hält alle Aufträge mit Zuordnungen und die Bestandsaufnahme des Ziels
  an; allein Deaktivieren und die Entzüge ohne diesen Client laufen.
- Negativ: Die Pflichteinrichtung ist nur mit 26.8.2 und über die Admin API erprobt, und ein Teil der Aufgaben des
  Connectors ist mit ihr nicht belegt ([`belege/0016/`](belege/0016/README.md)). Besteht eine gepinnte Version die
  Nachweise nicht, ist der Release blockiert.
- Negativ: Der Betreiber pflegt die Berechtigungen bei jeder Änderung der Positivliste und die Mitglieder der
  geschützten Gruppe. Fehlt eine Berechtigung, endet ein Auftrag, der sie braucht, dauerhaft.
- Negativ: Der Selbsttest erkennt weder Berechtigungen noch die geschützte Gruppe, und solange er scheitert, auch
  wegen einer versehentlich vergebenen Rolle, wirken auch Sicherheitssperre und Austritt im Ziel nicht.
- Folgepflicht: Die Policy der Anbindung eines Mandanten verantwortet dessen Security Officer, die Rolle im laufenden
  System ([`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben) Nr. 12,
  [ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)), und die Betreiberanleitung übernimmt
  die Pflichteinrichtung, die `KC-E2E-007` belegt
  ([`SPEC-091`](../../../spec/specification.md#spec-091--inbound-oidc-vertrauensgrenze),
  [`SPEC-095`](../../../spec/specification.md#spec-095--berechtigungs--und-mandantengrenzen),
  [`SPEC-098`](../../../spec/specification.md#spec-098--veröffentlichung-und-nachweise)).

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Auch mit der Pflichteinrichtung kann die technische Identität Kennwort und E-Mail-Adresse jedes Benutzers außerhalb der geschützten Gruppe setzen und ihn damit übernehmen, ihn ändern, deaktivieren und löschen, sich selbst Rollen der Positivliste geben und die Geheimnisse der genannten Clients lesen (`THR-020`) | `ARC-050` | Das Kennwortrecht ließ sich auf den erprobten Wegen nicht für alle entziehen, ohne die Verwaltung zu verbieten; Verwalterkonten schützt die geschützte Gruppe, die Positivliste hält die Software vor jedem Aufruf ein, und die Zugangsdaten sind wie die eines Administrators der Benutzer zu behandeln | ein Weg erprobt ist, der eines dieser Rechte entzieht, ohne die Aufgaben zu verbieten, oder die Identität so missbraucht wird (Messgröße: ein Fall) |
| Ein Verwalterkonto außerhalb der geschützten Gruppe bemerkt das System nicht, und Rollen nicht genannter Clients findet es nicht, auch Zuordnungen anderer Herkunft eines gestrichenen Clients (`THR-020`) | `ARC-050` | Die Sicht reicht allein auf genannte Clients, weil eine Sicht auf alle die Geheimnisse anderer Clients preisgäbe; Zuordnungen, die das System selbst verlangt hat, hält die Abweisung der Freigabe fest; die Pflege der Gruppe und die Prüfung fremder Zuordnungen sind Pflichten des Betreibers | ein ungeschütztes Verwalterkonto übernommen wird oder eine Zuordnung eines gestrichenen Clients unbemerkt weiter wirkt (Messgröße: ein Fall) |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeugklassen: [ADR-0014](./0014-solid-und-architecture-fitness-functions.md)) | Kein Keycloak-SDK und keine Keycloak-REST-Abhängigkeit in `blf-api` und im Kern, keine JWT-Bibliothek dort, keine Rückkante vom Kern zum Keycloak-Adapter ([`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln), [`ARC-042`](../../../spec/architecture.md#arc-042--modulgrenzen-und-dependency-inversion)); die Regelkonfiguration führt die Keycloak-Koordinaten und die gewählte JWT-Bibliothek als verbotene Kernabhängigkeit | `make architecture-check` |
| OIDC-Negativtests gegen einen testeigenen Issuer (JUnit, JWT-Bibliothek des Adapters zum Erzeugen der Tokens) | Falscher Issuer oder falsche Audience, manipulierte Signatur, abgelaufenes Token, unzulässiger Algorithmus, ID-Token als Bearer, manipulierte Discovery-/JWKS-Antwort (`SEC-19`), Berechtigungsclaim falschen Typs: jeweils `TOKEN_REJECTED` und keine Mutation; ungültige Adapterkonfiguration, auch ein Aussteller ohne oder mit doppelter Angabe seiner Mandanten: `OIDC_CONFIGURATION_INVALID`; ein Mandant, für den der Aussteller nicht gilt: `ACCESS_DENIED` (`SEC-80`); ohne `permissionsClaim` leere `permissions`; Secrets nicht in Logs und Reports ([`SPEC-096`](../../../spec/specification.md#spec-096--authentisierungs--und-connector-negativtests), [`SPEC-091`](../../../spec/specification.md#spec-091--inbound-oidc-vertrauensgrenze)) | `make oidc-security-check` |
| Keycloak-Container mit Digest-fixiertem Image und Realm-Import | `KC-E2E-001` und `KC-E2E-002`: gültiges Token führt zu genau einer autorisierten Mutation; ungültige Signatur, Issuer, Audience, Ablauf und ID-Token führen zu `TOKEN_REJECTED` (REST: 401, [`SPEC-120`](../../../spec/specification.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)) ohne Mutation und Provisionierung ([`SPEC-117`](../../../spec/specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness)) | `make keycloak-e2e-embedded`, `make keycloak-e2e-distributed` |
| Keycloak-Container mit Digest-fixiertem Image und Realm-Import; fehlerinjizierender Proxy zwischen Connector und Keycloak | `KC-E2E-003` bis `KC-E2E-015`: Zuweisung, Entzug, Joiner, Leaver, Löschen, Mehrdeutigkeit, nicht verwaltete Benutzer, Service-Accounts mit Zuordnung, Lebenszyklus, abgewiesenen Fällen, Verwaltungsrechten und verschwundenem Konto, Timeout nach Zielwirkung, Replay, 403/429/5xx, Ausfall, Wiederanlauf, falsches Realm-Mapping, Drift, Rechtegrenze der technischen Identität mit Selbsttest, geschützter Gruppe und am Ziel verweigerter Zuordnung außerhalb der Positivliste, abgewiesenem Realm `master` und abgewiesenem Streichen einer Client-Rolle: Konvergenz ohne doppelte Wirkung, Retry und Quarantäne nach [`SPEC-135`](../../../spec/specification.md#spec-135--fehlerklassen-der-keycloak-admin-api), keine Cross-Realm-Wirkung; der Teilfall fremder Mandant entspricht `E2E-010` ([`SPEC-097`](../../../spec/specification.md#spec-097--keycloak-integrations-e2e), [`SPEC-117`](../../../spec/specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness)) | `make keycloak-e2e-embedded`, `make keycloak-e2e-distributed` |
| Port-Contract-Fixtures | `TGT-CT-09`: Konten außerhalb der Aufzählung über Abgleichswerte genau einmal, ohne schreibenden Aufruf; `TGT-CT-10`: Verwaltungsrechte auch aus Gruppen und zusammengesetzten Rollen gemeldet ([`SPEC-450`](../../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) Nr. 10) | `make contract-test` |
| Report-Prüfung (JUnit XML und JSON) | Die Berichte tragen die Komposition (`runtime`), Commit, Artefakt-Digest, Image-Digest, Keycloak-Version und Evidence-Referenzen, enthalten keine Secrets, und kein Pflichtfall fehlt oder wurde übersprungen ([`SPEC-117`](../../../spec/specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness), [`ARC-044`](../../../spec/architecture.md#arc-044--testgrenzen-und-parität-der-kompositionen)) | `make keycloak-e2e-report` |

`make keycloak-e2e-embedded` und `make keycloak-e2e-distributed` sind Pflichtchecks jedes Release. Exit-Codes und das
Verhältnis zu den BLF-Gates legt [`SPEC-098`](../../../spec/specification.md#spec-098--veröffentlichung-und-nachweise)
fest.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- die gepinnte Version die Pflichteinrichtung nicht herstellen lässt oder `KC-E2E-007` (a), (b), (d), (f), (g) oder
  (h) mit ihr nicht besteht (Messgröße: ein Fall);
- ein Weg erprobt ist, der das Kennwortrecht für alle Benutzer entzieht, ohne die Verwaltung zu verbieten, oder
  `KC-E2E-007` (f) keine Übernahme anderer Benutzer mehr ausweist (Messgröße: ein Fall);
- `PROV-E2E-007` für die gepinnte Version eine fremde Realm-Rolle nicht meldet oder die Standard-Rolle meldet, oder
  ein Entzug als verifiziert gilt, obwohl die Zuordnung besteht (Messgröße: ein Fall);
- ein Pflichtfall aus
  [`SPEC-096`](../../../spec/specification.md#spec-096--authentisierungs--und-connector-negativtests) vom Adapter
  akzeptiert wird (etwa manipulierte Signatur, unzulässiger Algorithmus, ID-Token als Bearer oder manipulierte
  Discovery-Antwort), wenn `KC-E2E-002` eine Mutation oder Provisionierung nach ungültigem Token zeigt oder wenn
  `KC-E2E-004` oder `KC-E2E-005` eine doppelte Wirkung oder eine stille Erfolgsmeldung ausweist
  ([`SPEC-117`](../../../spec/specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness)); dann stehen
  Bibliothekswahl, Typregel und Fehlerklassifikation des Clients erneut zur Entscheidung (Messgröße: ein solcher Fall
  genügt);
- die unterstützte Keycloak-Version ([`SPEC-170`](../../../spec/specification.md#3-defaults-und-konstanten)) einen vom
  eigenen Client genutzten Endpunkt nicht oder anders trägt, das gewählte Credential-Verfahren vom HTTP-Transport nicht
  unterstützt wird, `KC-E2E-007` (a) bis (d) für die gepinnte Version nicht bestehbar ist oder die gewählte
  JWT-Bibliothek eines der Kriterien aus der Entscheidung nicht erfüllt (Messgröße: ein Pflichtfall, der nicht besteht);
- eines von `KC-E2E-011` bis `KC-E2E-014` für die gepinnte Version nicht bestehbar ist, etwa weil Client-Rollen oder
  Gruppen an einem Service-Account nicht wirken, die nötigen Rechte eine ausgeschlossene Rolle umfassen,
  Verwaltungsrechte nicht in den effektiven Rollen stehen oder Service-Accounts anders heißen oder gefunden werden
  ([`SPEC-117`](../../../spec/specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness);
  Messgröße: ein Fall);
- jemand mit der Kenntnis eines Client-Geheimnisses sich allein Rechte verschafft hat, `KC-E2E-007` (f) für die
  gepinnte Version auch zu genannten Clients keinen Weg zu ihrem Geheimnis mehr ausweist oder verwaiste privilegierte
  Service-Accounts erst außerhalb der Bestandsaufnahme auffallen (Messgröße: ein Fall);
- eine Verwaltung des Realms `master` verlangt wird oder eine gepinnte Version ihm einen Client `realm-management`
  gibt;
- zu Nr. 6 (Zuschnitt der Artefakte): ein aufgelöster Abhängigkeitsbaum eines Pflichtmoduls der IAM-Libraries eine
  Keycloak- oder JWT-Bibliothek trägt, obwohl `make architecture-check` grün ist, oder eine Anwendung den
  OIDC-Adapter oder den Keycloak-Connector nur zusammen mit dem jeweils anderen oder mit einem Keycloak-SDK einbinden
  kann ([`SPEC-106`](../../../spec/specification.md#spec-106--dependency--sbom--und-security-gates),
  [`SPEC-109`](../../../spec/specification.md#spec-109--oidc--und-keycloak-artefakte); Messgröße: ein Fall);
- zu Nr. 8 (Testinstanz, Proxy, testeigener Issuer): ein Token, das `make oidc-security-check` am testeigenen Issuer
  abweist oder annimmt und das `KC-E2E-001` oder `KC-E2E-002` am echten Keycloak anders behandeln, der
  fehlerinjizierende Proxy eine der genannten Störungen im Container-Verbund nicht erzeugen kann oder das Gate-Target
  die Instanz nicht aus dem per Digest fixierten Image startet
  ([`SPEC-117`](../../../spec/specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness);
  Messgröße: ein Fall);
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Belege

[`belege/0016/`](belege/0016/README.md), alle Proben gegen Keycloak 26.8.2: Verhalten des Service-Accounts eines
Clients (Rollen, Deaktivieren von Service-Account und Client, Löschen, ausgestellte Tokens, Suche und Benutzerliste);
Benutzername, Client-Rollen und Gruppen, Änderung allein von `enabled`, Client-Scope und Rollen der technischen
Identität; die Wege zu Client-Geheimnissen mit `view-clients`; Entzug und Erkennen von Verwaltungsrechten; was ohne
`view-clients` geht; die Sicht allein auf genannte Clients mit feingranularen Administrationsberechtigungen; der
Vergleich der Einrichtungen mit und ohne `manage-users`, die Rolle, die das Erkennen trägt, und die Aufgaben an
Benutzern mit der Pflichteinrichtung samt Selbsttest; eigenes Konto, Clients, Sichtbarkeit fremder Zuordnungen,
Selbstzuordnung, Kennwort und E-Mail-Adresse anderer; der Schutz von Verwaltern durch verneinende Berechtigungen und der
Versuch, das Kennwortrecht für alle zu entziehen; das Zurücklesen der Zuordnungen, die Abrufe für fremde, weitere eigene
Rollen, eine zusammengesetzte Client-Rolle und die Handlungen an geschützten Mitgliedern; entzogene Berechtigungen sowie
Gruppen und Rollen mit Verwaltungsrechten; die Verwaltungs-Clients des Realms `master`. Darauf stützen sich
Entscheidung 9 bis 12. Was die Proben nicht zeigen, steht im `README.md` des Verzeichnisses, etwa die Prüfung ohne
Introspektion, die Gültigkeitsdauer der Tokens, die Pflichteinrichtung im Realm `master` und die mit der
Pflichteinrichtung nicht erprobten Aufgaben.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Re-Evaluierungs-Trigger zu Nr. 6 (Zuschnitt der Artefakte) und Nr. 8 (Testinstanz, Proxy, testeigener Issuer) | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |

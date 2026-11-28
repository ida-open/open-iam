# Architektur — Business Logic Framework und die Kompositionen der Anwendung

**Status:** Aktiv. **Letzte Änderung:** 2026-11-28.

**Rolle:** Sicht-Stratum — *keine* eigenen Anforderungen, derivativ. Regeln:
Baseline-Regelwerk `modul-03-spec.md` §Ziel-Form: Architektur-Sicht.

**Hard Rule:** Diese Datei enthält *keine* Wellen, Slices, Commit-Hashes
oder Closure-Daten, **keine Bezüge auf Architekturentscheidungen** und **keine Historie**: `Letzte Änderung`
oben ist ein Frische-Marker, kein Protokoll.

---

## Architekturgrundsatz

Der **Kotlin/JVM-Kern** (BLF-Kern) ist unabhängig von IAM, Spring Boot/Ktor, Persistenz, OTel, Kubernetes und
Netzwerktransport. Er enthält das im Code typisiert deklarierte Objektmodell, das deklarative Regelmodell und die
gemeinsame Auswertungssemantik. Das **Framework** besteht aus allem, was die hexagonale Architektur ausmacht: dem Kern,
der Anwendungsschicht (den IAM-/IGA-Modulen), den Ports (Driving und Driven) und den Adaptern, dazu dem Testkit als
Werkzeug. Kern und Anwendungsschicht bilden das Hexagon und enthalten kein Produkt; jedes Produkt steht in einem Adapter
hinter einem Port. Die **Komposition**, die Ports und Adapter verdrahtet, bildet die Anwendung; die
Anwenderdokumentation beschreibt, wie. Komposition und Referenzanwendung gehören nicht zum Framework. Das Framework ist
ohne Netzwerk, Broker, Workflow-Server und Kubernetes in einer JVM betreibbar und lässt sich auf mehrere Services
verteilen; das Verhalten hängt an den gebundenen Adaptern, die fachliche Semantik ist in jeder Bindung dieselbe. Jedes
Release liefert alle Adapter, Connectoren und das Testkit des Frameworks; die Einbindung ist optional, ein Anwender
bindet nur ein, was seine Anwendung nutzt. Die Referenzanwendung bildet in jedem Release die Basiskomposition und die
weitere Komposition. Ein logisch zentraler Regelkatalog veröffentlicht unveränderliche Snapshots; lokale Auswertung ist
zulässig. Kundenspezifische Entscheidungen werden nicht in Connectoren oder externen Business-Services implementiert.

Eine **Installation** (Datenhaltung und Prozesse einer Anwendung) hält **mehrere Mandanten** in einer gemeinsamen
Datenbank mit gemeinsamen Tabellen; jede mandantengebundene Zeile trägt die Mandantenkennung `tenantId`. Aufrufe der
Ports tragen den **Mandantenkontext**
([`LH-FA-36`](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)), mit den Ausnahmen nach SPEC-300
Nr. 3 f) (Betreiber-Eingänge, Mandantenverwaltung, Installation); der Persistenzadapter erzwingt ihn in
jeder Abfrage und jeder Mutation. Die Mandanten einer Installation teilen sich den Typbestand und unterscheiden sich in
Daten, Regelpaketen, Konfiguration, Policies und Provisionierungszielen. Anlegen, Sperren, Aufheben und Löschen eines
Mandanten ist ein Anwendungsfall der IAM-Module ([`LH-FA-37`](lastenheft.md#lh-fa-37--mandantenverwaltung)); das
Sperren des eigenen Mandanten steht zusätzlich einem Principal im Mandantenkontext offen, alle anderen Übergänge dem
Installationsverwalter.

Zu den IAM-/IGA-Modulen gehört die **Governance** je Mandant: Rollenkatalog, Zuweisungen mit Gültigkeit,
Zugriffsanfragen mit Genehmigung, Funktionstrennung, Rezertifizierung und Berechtigungsberichte
([`LH-FA-38`](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) bis
[`LH-FA-43`](lastenheft.md#lh-fa-43--berechtigungsberichte); Abschnitt „Governance“). Eine eigene Anmeldung hat das
Framework nicht: Aufrufer authentisiert ein Identity Provider außerhalb (`ARC-016`). Die Autorisierung gehört dagegen
zum Framework: Über Zugriffe entscheidet der Policy-Port (`ARC-082`;
[`LH-FA-50`](lastenheft.md#lh-fa-50--berechtigungsmodell)), mit den Ausnahmen nach SPEC-382 Nr. 5, und welche
Identität ein Principal ist, bestimmt allein die Zuordnung des Frameworks (`ARC-089`;
[`LH-FA-24`](lastenheft.md#lh-fa-24--providerneutrale-authentisierung)).

Weiter gehören zu den IAM-/IGA-Modulen Organisation, Dienstidentitäten und ruhende Beziehungen (`ARC-091`, `ARC-092`),
die Übernahme aus führenden Quellen (`ARC-093`) sowie Bestandsaufnahme und Zielkonfiguration (`ARC-095`, `ARC-096`).

## 1. Komponenten-Übersicht

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TB
  subgraph BGBOX[" "]
    API["ARC-007 Driving Adapter: REST / Consumer / Worker"]
    UC["ARC-008 Application: Driving Ports und Use Cases"]
    DOM["ARC-008 Domain: Objekte, Regeln, Invarianten"]
    DP["Driven Ports (darunter ARC-049 Provisionierungs-Port)"]
    PG["ARC-009 Driven Adapter: Persistenz (PostgreSQL) / Outbox"]
    EXT["ARC-009 Driven Adapter: Messaging / Connector / Workflow Client"]
    AUD["ARC-056 Audit-Komponente, eine Kette und ein Signaturschlüssel je Mandant"]
    RLY["ARC-057 Outbox-Relay"]
    OBS["ARC-058 Observability-Port"]
    LCY["ARC-059 Lebenszyklus der Identität"]
    LSC["ARC-060 Zeitsteuerung des Lebenszyklus"]
    PSY["ARC-061 Pseudonymisierung"]
    MOD["ARC-063 Typmodule: Anwendung und IAM-Module"]
    REG["ARC-001 Typregistratur"]
    SCH["ARC-064 Persistenzschema: Ableitung der Schemadatei"]
    KMS["ARC-062 Schlüsselverwaltung (hinter dem Port), ein Schlüsselsatz je Mandant"]
    TCX["ARC-071 Mandantenkontext"]
    ISO["ARC-072 Mandantenisolation im Persistenzadapter"]
    TEN["ARC-073 Mandantenverwaltung"]
    ACC["ARC-075 Rollenkatalog, ARC-076 Zuweisungen und Zuweisungsschranke"]
    GOV["ARC-077 bis ARC-080 Anfragen, Funktionstrennung, Rezertifizierung, Berichte"]
    GSC["ARC-081 Zeitsteuerung der Governance"]
    REF["ARC-069 Referenzanwendung (bildet Basiskomposition und weitere Komposition; Funktionsnachweis)"]
    AUZ["ARC-082 Autorisierungsschritt und Policy-Port"]
    POL["ARC-083 bis ARC-085 ausgelieferte Policy, Berechtigungsabfragen, Prüfung auf eigene Vorteile"]
    CAU["ARC-086 Urheber, ARC-087 Prozessbefehle, ARC-088 unbestimmte Werte"]
    PRI["ARC-089 Principal-Zuordnung, ARC-090 Betreiber-Eingänge"]
    ORG["ARC-091 Organisation und Dienstidentitäten, ARC-092 ruhende Beziehungen"]
    SRC["ARC-093 Führende Quellen"]
    CSV["ARC-094 CSV-Adapter der führenden Quelle"]
    INV["ARC-095 Bestandsaufnahme, ARC-096 Zielkonfiguration"]
    MRK["ARC-097 Dauerhafte Vermerke und Löschprotokoll"]
    WRK["ARC-098 Worker der Zuordnung, Quellen und Bestandsaufnahme"]
    UC --> AUZ
    AUZ -->|"Policy-Port"| POL
    UC --> PRI
    UC --> CAU
    UC --> ORG
    UC --> SRC
    UC --> INV
    CSV --> SRC
    WRK --> SRC
    WRK --> INV
    SRC --> ORG
    SRC --> LCY
    SRC --> MRK
    MRK --> DP
    PRI --> AUD
    SRC --> AUD
    INV --> AUD
    SRC --> DP
    INV --> DP
    API --> UC
    API -->|"liefert den Kontext"| TCX
    UC -->|"prüft vor jedem Zugriff"| TCX
    UC --> TEN
    UC --> ACC
    UC --> GOV
    GOV --> ACC
    GSC --> ACC
    GSC --> GOV
    ACC --> AUD
    GOV --> AUD
    ACC --> DP
    GOV --> DP
    TEN --> DP
    TEN --> AUD
    PG --> ISO
    UC --> DOM
    UC --> DP
    UC --> AUD
    UC --> OBS
    UC --> LCY
    LSC --> LCY
    LCY --> AUD
    LCY --> DP
    UC --> PSY
    MOD --> REG
    PG --> SCH
    REF -->|"komponiert"| UC
    PSY --> KMS
    PSY --> PG
    PG --> RLY
    RLY --> EXT
    PG --> DP
    EXT --> DP
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

| ID        | Komponente                                                      | Rolle                                                     |
| --------- | --------------------------------------------------------------- | --------------------------------------------------------- |
| `ARC-001` | Typregistratur (Metadata-Komponente)                            | Registrierung der Typmodule beim Start, Ableitung unveränderlicher Snapshots mit ihrer Versionskennung, Vergleich zweier Snapshots, lesende Introspection; ein gemeinsamer Typbestand und ein Snapshot je Installation, für alle Mandanten |
| `ARC-002` | Object-Komponente                                               | Autoritative Objekt-/Relationsmutation und Outbox; Objekte und Relationen gehören genau einem Mandanten, eine Relation verbindet nur Objekte desselben Mandanten; ruft in der Transaktion die Verträge der IAM-Module auf (§2, „Verträge zwischen den Modulen“) |
| `ARC-003` | Calculation-Komponente                                          | Abhängigkeitsgraph, persistente Recalculation Jobs; jeder Auftrag gehört einem Mandanten und läuft in dessen Kontext |
| `ARC-004` | Process-Komponente                                              | Deklarative Prozesse und langlebige Ausführung; Definitionen sind Inhalt freigegebener Regelpakete, eine Instanz bindet ihren Stand, Befehle nur über `ARC-087` (SPEC-005) |
| `ARC-005` | Provisioning-Komponente                                         | Soll-/Ist-Abgleich, Connector-Steuerung und Zustandsmaschine; IAM-Modul `open-iam-provisioning` (SPEC-110); der Sollzustand folgt aus Regelkatalog, wirksamen Zuweisungen mit den Berechtigungen ihrer Rollen (`ARC-076`), Lebenszyklus (`ARC-059`) und freigegebener Zielkonfiguration (`ARC-096`); Ziele, Abbildungen und Aufträge gehören einem Mandanten |
| `ARC-006` | Policy-Komponente                                               | Logische Komponente der Autorisierung im Mandantenkontext: Autorisierungsschritt und Policy-Port (`ARC-082`) mit der ausgelieferten (`ARC-083`) oder einer eigenen Umsetzung; die Berechtigung zur Mandantenverwaltung gibt keinen Zugriff auf Mandantendaten |
| `ARC-007` | Driving Adapter                                                 | REST, Consumer, Worker ruft Driving Ports auf und legt den Mandantenkontext des Aufrufs fest (Token-Claim, Pfad, Header, Auftrag: Sache des Adapters); zu jedem Driving Port kann ein Anwender einen eigenen Adapter schreiben (Abschnitt „Eigene Adapter“) |
| `ARC-008` | Application/Domain                                              | Use Cases, Invarianten und fachliche Modelle              |
| `ARC-009` | Driven Adapter                                                  | Implementiert Persistenz-, Messaging- und Connector-Ports; der mitgelieferte Persistenzadapter `blf-persistence-postgresql` bedient PostgreSQL, ein anderes Datenbankprodukt bedient ein weiterer Adapter, den ein Anwender selbst schreibt; jeder Persistenzadapter erzwingt die Mandantengrenze (`ARC-072`); zu jedem Driven Port kann ein Anwender einen eigenen Adapter schreiben (Abschnitt „Eigene Adapter“) |
| `ARC-010` | Bootstrap                                                       | Dependency Injection und technische Konfiguration; Teil der Komposition der Anwendung, das Framework liefert die Ports dafür; fehlt ein Pflichtport oder Pflichtvertrag, endet der Start (SPEC-101, SPEC-388 Nr. 1) |
| `ARC-018` | BLF-Kern (Business Logic Framework Core) | IAM-unabhängige Kotlin-Bibliothek, Domain/Rules/Dependencies; kennt kein Produkt |
| `ARC-019` | Business Logic Catalog | Autoritative Regeldefinitionen, atomare Veröffentlichung, lokale Snapshots; Regelpakete gehören genau einem Mandanten; dazu zählen Funktionstrennungsregeln (`ARC-078`), Prozessdefinitionen (`ARC-004`) und das Berechtigungsmodell (`ARC-083`), das es je Mandant und für die Installation gibt (SPEC-027, SPEC-384) |
| `ARC-022` | Conformance Suite | Gemeinsame Fixtures und Vergleich kanonischer fachlicher Ergebnisse je Komposition der Referenzanwendung |
| `ARC-023` | Business Logic Explorer | Simulation, Entscheidungsbegründung und Abhängigkeitsanalyse |
| `ARC-024` | Threat Model Registry | STRIDE-Bedrohungen, Risiko-Owner, Kontrollen, Verifikationsnachweise |
| `ARC-025` | Rule Package Approval Boundary | Entgegennahme, Prüfung und Aktivierung eines Stands über den Driving Port `RuleCatalogPort`: zwei Unterschriften verschiedener Personen, gebunden an Installation und Mandant, Reihenfolge der Stände durch das Framework, übernommene Allowlist, Audit je Mandant bzw. Installation (SPEC-041, SPEC-336) |
| `ARC-026` | Security Enforcement | Principal-Kontext (mit dem Mandantenkontext `ARC-071` und der Identität aus der Zuordnung `ARC-089`), Autorisierungsschritt (`ARC-082`), Ressourcenlimits und Secret-Redaction |
| `ARC-027` | Maven Module Boundary | Module des Frameworks (Kern einschließlich des optionalen `blf-policy`, Anwendungsschicht, Ports, einzeln einzubindende Adapter, Werkzeuge) mit gerichteten Abhängigkeiten; je Datenbankprodukt ein Persistenzadapter: mitgeliefert ist `blf-persistence-postgresql`, ein weiteres Produkt bedient ein Adapter, den ein Anwender selbst schreibt |
| `ARC-028` | BLF BOM / Release Train | Ein versionskonsistenter Satz tatsächlich publizierter Framework-Artefakte |
| `ARC-029` | Publication Verification | ABI-, Metadaten-, Consumer- und Runtime-Conformance-Gates |
| `ARC-030` | SBOM Generator / Release Manifest | Erzeugt Artefakt-SBOMs und aggregierte Release-SBOM auf Basis aufgelöster Build-Abhängigkeiten |
| `ARC-031` | Supply Chain Verification Gate | Validiert SBOM/Artefakt-Digests, Vulnerability-/Lizenzpolicy, Ausnahmen und Provenance |
| `ARC-032` | Attestation / Publication Boundary | Verknüpft Build-Identität, Artefakte und SBOMs kryptografisch und blockiert unsichere Publikation |
| `ARC-033` | Modulgraph | Gerichteter Modulgraph: Kern und Domain-Module ohne Adapter-, Spring-/Ktor- oder IAM-Abhängigkeit; Adapter hängen von Ports ab |
| `ARC-034` | Port Contracts | Öffentliche, versionierte Port-Contracts mit identischen fachlichen Invarianten; ihre Vertragsfälle liegen als Testkit vor, für jeden mitgelieferten und jeden eigenen Adapter, und laufen für jede Komposition der Referenzanwendung; die Fixtures aller Ports prüfen die Mandantentrennung, und jeder Adapter besteht sie ([`LH-FA-21`](lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)) |
| `ARC-035` | Architecture Fitness Functions | CI-Gates für Modulgraph, SOLID-Heuristiken, Port-Contracts und ABI-Kompatibilität |
| `ARC-036` | Designreview und Ausnahmen | Fachliche SOLID-Beurteilung und befristete, begründete Ausnahmen |
| `ARC-037` | E2E-Szenariokatalog | Generische, einmal definierte fachliche Abläufe und Assertions ohne IAM-Domänenobjekte |
| `ARC-038` | E2E-Kompositions-Harness | Läufe der Basiskomposition mit lokaler Transaktion/Outbox und lokalem Worker; Läufe der weiteren Komposition mit Services, Broker, Workflow-Engine und Worker; beide in jedem Release |
| `ARC-039` | Kanonisches fachliches Orakel | Objektzustand, Regelentscheidung, Audit, Outbox, Prozessstatus, Snapshot und externe Effekte |
| `ARC-040` | E2E-Gate | JUnit-/JSON-Nachweise, Paritätsvergleich der Kompositionen, Fail-Closed bei fehlender Abdeckung |
| `ARC-049` | Provisionierungs-Port | `ProvisioningTarget` mit `readState`, `apply` und dem rein lesenden `listAccounts`: gemeinsamer Vertrag aller Connectoren (Driven Port des IAM-Moduls `open-iam-provisioning`) |
| `ARC-050` | Keycloak-Connector | Connector für Keycloak (Driven Adapter), Einbindung optional |
| `ARC-051` | SCIM-Connector | Connector für SCIM-2.0-Zielsysteme, nur Client (Driven Adapter), Einbindung optional |
| `ARC-052` | LDAP-Connector | Connector für LDAP-v3-Verzeichnisse, nur Client (Driven Adapter), Einbindung optional |
| `ARC-053` | Cloud-/Infrastruktur-Connector | Connectoren für die Cloud- und Infrastruktur-Ziele, je Ziel eine Ausprägung (Driven Adapter), Einbindung optional |
| `ARC-054` | JDBC-Connector | Connector für relationale Datenbanken über JDBC (Driven Adapter), Einbindung optional |
| `ARC-055` | OIDC-Adapter | Generischer Adapter, der Access Tokens in einen `SecurityContext` übersetzt (Driving-Seite), Einbindung optional; kann den Mandanten aus einem konfigurierten Claim lesen und einen Identitätsclaim höchstens als Angabe weitergeben, maßgeblich ist die Zuordnung `ARC-089` (SPEC-092) |
| `ARC-056` | Audit-Komponente | Append-only-Audit-Port, Archiv, Aufbewahrungsverfahren, eine Hash-Kette je Mandant mit eigener Kettenwurzel und eine Kette der Installation, die keinem Mandanten gehört, Prüfpunkte mit je eigenem Signaturschlüssel, Prüfoperation mit dem zugehörigen Verifikationsschlüssel, Restore-Erfassung und Löschprotokoll je Mandant; die Schlüsselhaltung liegt außerhalb der Audit-Datenhaltung; Append in der Transaktion des Schreibers (SPEC-123, SPEC-222, SPEC-352) |
| `ARC-057` | Outbox-Relay | `OutboxPublisher`: liest die Outbox nach dem Commit und veröffentlicht mindestens einmal; jedes Ereignis (`ObjectChanged.v2`, `RelationChanged.v2`) trägt die Mandantenkennung als Pflichtfeld, der Nachrichtenschlüssel bleibt die Objektkennung (SPEC-026, SPEC-094) |
| `ARC-058` | Observability-Port | Telemetrie-Port des Kerns; der OTLP-Adapter zum Collector wird nach Bedarf eingebunden (SPEC-132) |
| `ARC-059` | Lebenszyklus der Identität | Zustand, Grund der Deaktivierung, Daten für Eintritt, Rückkehr, Austritt und Wiedereintritt und Übergänge einer Identität im IAM-Modul `open-iam-identity`; schreibt Zustand, Audit-Ereignis, Outbox-Eintrag und Aufträge in einer Transaktion und liefert der Provisioning-Komponente den Zustand für die Sollzustandsberechnung (SPEC-224, SPEC-225, SPEC-339) |
| `ARC-060` | Zeitsteuerung des Lebenszyklus | Worker (Driving Adapter), der fällige Daten und Löschfristen prüft und die zeitgesteuerten Übergänge von `ARC-059` im Auslöser System ausführt, je Mandant im Kontext dieses Mandanten; führt auch den Löschlauf der Mandanten aus (SPEC-226, SPEC-301) |
| `ARC-061` | Pseudonymisierung | Port `Pseudonymizer` des BLF-Kerns (Modul `blf-security`): ersetzt Werte pseudonymisierter Attribute in der Transaktion der Mutation durch Formen, führt Gleichheitsformen, Rückführung (auf Anforderung mit Freigabe durch eine zweite Person, `ARC-089`, und im Auftrag) und die Läufe für Migration und Schlüsselwechsel aus; hält den Tresor der rückführbaren Pseudonyme über einen Driven Port; Schlüsselsatz (MAC, VAULT) und Tresor gehören je einem Mandanten, dasselbe Klartext-Pseudonym unterscheidet sich zwischen Mandanten (SPEC-235 bis SPEC-241) |
| `ARC-063` | Typmodul | Eigene Bibliothek mit Typdeklarationen, Ergänzungen und reinen Datenklassen, ohne Logik: je eines der Anwendung und der IAM-Module mit Typen (Typartefakte); das Typmodul der Anwendung kann freigegebene Framework-Typen erweitern; wird zur Buildzeit in den Classpath der Anwendung aufgenommen und beim Start registriert ([`LH-FA-01`](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code)) |
| `ARC-064` | Persistenzschema | Im Persistenzadapter `blf-persistence-postgresql`: leitet aus den registrierten Typen die neutrale Schemadatei ab, reproduzierbar und mit demselben Digest bei gleichen Typen, und hält das Grundschema des Adapters; eine Schemadatei je Installation, jede mandantengebundene Tabelle mit der Spalte `tenant_id` in Primärschlüssel und Indizes (Eindeutigkeit je Mandant); führt kein DDL aus; die Datei liegt als Hilfsartefakt vor, ihre Verwendung ist Sache der Anwendung; ein weiterer Adapter leitet sein Schema für sein Produkt selbst ab, und das Framework legt es für ihn nicht fest ([`LH-FA-34`](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)) |
| `ARC-071` | Mandantenkontext | Der Mandant, in dessen Datenraum ein Aufruf wirkt: Eingabe der Driving Ports und Teil des Sicherheitskontexts, an die Driven Ports mit mandantengebundenen Daten weitergegeben; ausgenommen sind Betreiber-Eingänge (Mandant als Parameter, ohne Sicherheitskontext), Mandantenverwaltung und Operationen der Installation (SPEC-300 Nr. 3 f); ein fehlender oder mehrdeutiger Kontext wird vor jedem Zugriff mit eindeutigem Fehlercode abgewiesen, ebenso der eines gesperrten Mandanten, auch für das Aufheben durch einen Principal des Mandanten; die Verwaltung der Installation läuft in einem Kontext ohne Mandant (SPEC-300, SPEC-302; [`LH-FA-36`](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)) |
| `ARC-072` | Mandantenisolation im Persistenzadapter | In jedem Persistenzadapter: erzwingt die Mandantenkennung in jeder Abfrage und jeder Mutation von Objekten, Relationen, Ereignissen, Aufträgen, Audit und Tresor; ein Objekt eines anderen Mandanten verhält sich wie nicht vorhanden; keine mandantenübergreifende Abfrage (SPEC-300; [`LH-FA-36`](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)) |
| `ARC-073` | Mandantenverwaltung | Use Cases der IAM-Module: Mandant anlegen, sperren, aufheben, löschen mit Frist; der Mandantensatz liegt hinter dem Driven Port `TenantRegistry` im Grundschema, kein Typ eines Typmoduls; berechtigt und auditiert, ohne Zugriff auf Mandantendaten; der Installationsverwalter führt alle Übergänge im Kontext ohne Mandant aus, ein Principal im Mandantenkontext mit der Berechtigung zum Sperren des eigenen Mandanten nur dieses Sperren (SPEC-301, SPEC-302; [`LH-FA-37`](lastenheft.md#lh-fa-37--mandantenverwaltung)) |
| `ARC-074` | Active-Directory-Connector | Connector für Active Directory über LDAP mit Transportabsicherung, nur Client (Driven Adapter), Artefakt `open-iam-connector-active-directory`, getrennt vom LDAP-Connector (`ARC-052`), Einbindung optional; legt Konten deaktiviert an und setzt kein Passwort; das erste Aktivieren im Verzeichnis ist keine Abweichung ([`LH-FA-44`](lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel)) |
| `ARC-075` | Rollenkatalog | IAM-Modul `open-iam-access`: Rollen mit Berechtigungen, verantwortlichen Principals, Genehmigungskennzeichen, Zahl und Art der Genehmigenden, zulässigen Identitätsarten und Höchstdauer je Mandant, versioniert; jede Änderung der Rollendefinition wird erst mit der Freigabe eines anderen Principals wirksam, der nicht dieselbe Person wie der Vorschlagende ist und dessen Person die Rolle weder trägt noch offen angefragt hat; das Audit nennt nur Kennungen, Berechtigungsnamen und Kennzeichen; einziger Schreibweg für Rollen ([`LH-FA-38`](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog)) |
| `ARC-076` | Zuweisungen und Zuweisungsschranke | IAM-Modul `open-iam-access`: einziger Schreibweg für Zuweisungen mit Beginn, Ende und Herkunft, geschrieben über `ARC-002`; prüft in der Transaktion Genehmigungskennzeichen, Höchstdauer, Zustand und Art der Identität, Selbstzuweisung, auslösende Personen und Funktionstrennung mit gültigen Ausnahmen ([`LH-FA-41`](lastenheft.md#lh-fa-41--befristete-zuweisungen), SPEC-309) |
| `ARC-077` | Zugriffsanfragen und Genehmigung | IAM-Modul `open-iam-governance`: Zustandsmaschine der Anfrage, Entscheidung durch Verantwortliche der Rolle bzw. die Vorgesetzte des Begünstigten (`ARC-091`) mit ausdrücklicher Erlaubnis der Policy, Vier-Augen-Regel, Entfall von Zustimmungen, Ausführung über `ARC-076`, Scheitern offener Anfragen beim Austritt und Löschen des Begünstigten ([`LH-FA-39`](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung)) |
| `ARC-078` | Funktionstrennung | Regeln als Teil des Regelkatalogs (`ARC-019`, Freigabe wie Regelpakete, `ARC-025`); IAM-Modul `open-iam-governance`: Genehmigung befristeter Ausnahmen und Meldung bestehender Konflikte; die Prüfung selbst liegt in `ARC-076` ([`LH-FA-40`](lastenheft.md#lh-fa-40--funktionstrennung-sod)) |
| `ARC-079` | Rezertifizierung | IAM-Modul `open-iam-governance`: Kampagnen je Mandant mit Umfang, Prüfenden und Frist, angelegt nur mit Prüfenden, denen die Policy das Entscheiden erlaubt; Bestätigen und Entziehen über `ARC-076`, Entscheiden und Lesen durch Prüfende und Security Officer nur mit ausdrücklicher Erlaubnis der Policy, Eskalation an den Security Officer, Ergebnisbericht, pseudonymisierte Attribute nur als Pseudonym ([`LH-FA-42`](lastenheft.md#lh-fa-42--rezertifizierung)) |
| `ARC-080` | Berechtigungsberichte | IAM-Modul `open-iam-governance`: lesender Use Case nach Identität und nach Rolle mit Herkunft, maschinenlesbarer Export; pseudonymisierte Attribute nur als Pseudonym ([`LH-FA-43`](lastenheft.md#lh-fa-43--berechtigungsberichte)) |
| `ARC-081` | Zeitsteuerung der Governance | Worker (Driving Adapter, Paket `adapter.driving` in `open-iam-access` und `open-iam-governance`): Beginn und Ende von Zuweisungen, Ablauf von Ausnahmen, Antragsfrist und Fristende von Kampagnen, je Mandant in dessen Kontext, idempotent und nachholend |
| `ARC-082` | Autorisierungsschritt und Policy-Port | Kern: Der Schritt (`blf-security`) prüft vor jedem Zugriff Mandant, Identität und Systemrolle (Port `SystemRoleProvider`) und fragt den Driven Port `PolicyPort` (`blf-api`); Bedingungen des Frameworks gelten neben jeder Erlaubnis (SPEC-382, SPEC-383) |
| `ARC-083` | Ausgelieferte Policy | Kern, optionales Modul `blf-policy`: Umsetzung des `PolicyPort` im Prozess ohne eigenen Datenbestand, wertet das aktivierte Berechtigungsmodell mit Prüffällen über `PolicyDataSource` aus (SPEC-384, SPEC-385) |
| `ARC-084` | Berechtigungsabfragen | Driving Port `PolicyQueryPort` (`blf-api`, Umsetzung `blf-policy`): Prüfen, Erklären, Auflisten, Modell prüfen und simulieren ([`LH-FA-51`](lastenheft.md#lh-fa-51--berechtigungsabfragen), SPEC-387) |
| `ARC-085` | Prüfung auf eigene Vorteile | Verträge `RightsChangeGuard` (`blf-policy`), `DerivedEffectGuard` (`open-iam-provisioning`) und `CalculatedValuePreview` (`blf-engine`) mit dem Rechtezähler je Mandant (SPEC-386, SPEC-404) |
| `ARC-086` | Urheberführung | Kern: Jeder Outbox-Eintrag und Auftrag führt die Urheber (`causes`) und gibt sie über alle Verarbeitungsschritte weiter (SPEC-402) |
| `ARC-087` | Befehle eines Prozesses | Abschließende Menge von Befehlen; `ProcessCommands` für die Activity, intern `ProcessCommandHandler`, gestellt von Objektkomponente, `open-iam-access` und `open-iam-governance` (SPEC-401) |
| `ARC-088` | Bestätigen unbestimmter Werte | Driving Port `UndeterminedValuePort` (`blf-api`, Umsetzung `blf-engine`): unbestimmte berechnete Werte auflisten, Vorschau, Bestätigen (SPEC-403) |
| `ARC-089` | Principal-Zuordnung und entscheidende Handlungen | `open-iam-identity`: Zuordnung Principal zu Identität mit zweiter Person und Startzustand (`PrincipalLinkPort`), Vertrag `PrincipalIdentity` für Auflösung und Vergleich der Person, Port `LookupKeyProvider` (SPEC-346 bis SPEC-349) |
| `ARC-090` | Betreiber-Eingänge | Driving Ports ohne Sicherheitskontext: `PrincipalBootstrapPort` (Startzustand öffnen und schließen) und `OperatorBindingPort` (Bindungen von Quellen und Zielen); daneben die Übergabe der Freigeber-Schlüssel (SPEC-336, SPEC-347, SPEC-357) |
| `ARC-091` | Organisation und Dienstidentitäten | `open-iam-identity`: Einheiten, Zugehörigkeit und Vorgesetzte (`OrganisationPort`), Identitätsart und Verantwortliche (`IdentityPort`) ([`LH-FA-47`](lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte), [`LH-FA-49`](lastenheft.md#lh-fa-49--nicht-menschliche-identitäten); SPEC-337, SPEC-338) |
| `ARC-092` | Ruhende Beziehungen | `open-iam-identity` mit Meldungen aus `open-iam-access` und `open-iam-governance`: Ruheeinträge ab dem Austritt, Bestätigen (`DormancyPort`), Auswertung mit und ohne ruhende Relationen (SPEC-340) |
| `ARC-093` | Führende Quellen | `open-iam-identity`: Konfiguration mit Freigabe, Lauf mit Schutzschwellen, Zurückhaltung für Beteiligte, Verknüpfungen und Sperren (`SourcePort`; [`LH-FA-45`](lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen); SPEC-356 bis SPEC-362) |
| `ARC-094` | CSV-Adapter der führenden Quelle | Driven Adapter `open-iam-source-csv` zum Driven Port `IdentitySource`, Einbindung optional (SPEC-358) |
| `ARC-095` | Bestandsaufnahme und Kontohandlungen | `open-iam-provisioning`: Konten je Ziel lesen und einstufen, Zuordnen, Ausnehmen, Erstübernahme, Eigentumsnachweis, Schutz des Abgleichsmerkmals (`InventoryPort`; [`LH-FA-46`](lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten); SPEC-363 bis SPEC-365) |
| `ARC-096` | Zielkonfiguration mit Freigabe | `open-iam-provisioning`: Abbildung und automatische Erstübernahme (`TargetMappingPort`, `TargetAdoptionPort`), Freigabe durch eine zweite Person, Neuableitung des Sollzustands (SPEC-408) |
| `ARC-097` | Dauerhafte Vermerke und Löschprotokoll | Driven Ports `DurableMarkArchive` und `DeletionLogArchive` zu einem Ablageort außerhalb der wiederherzustellenden Datenhaltung (SPEC-125, SPEC-362) |
| `ARC-098` | Worker der Zuordnung, Quellen und Bestandsaufnahme | Driving Adapter im Paket `adapter.driving` von `open-iam-identity` und `open-iam-provisioning`: Verfall von Anforderungen, Quellenläufe, Bestandsaufnahmen, Ende von Ausnehmungen, Neuableitung nach einer Zielfreigabe (SPEC-279 Nr. 2) |
| `ARC-101` | Worker des Kerns | Driving Adapter im Paket `adapter.driving` von `blf-engine` (Neuberechnung, Aktivierungsauftrag) und `blf-process` (Abbruch von Prozessinstanzen), im Prozess der Anwendung, auch ohne Messaging- und Prozess-Adapter (SPEC-279 Nr. 2) |

`ARC-041` bis `ARC-044` sind in „OIDC- und Keycloak-Integrationsarchitektur“, `ARC-045` bis `ARC-048` in „Open IAM
Library-First“ und `ARC-069` in „Referenzanwendung“ definiert, jeweils an der Überschrift; `ARC-062` und `ARC-070`
stehen in §3. Die Abschnitte „Lebenszyklus der Identität“, „Pseudonymisierung“ und „Typregistrierung und
Persistenzschema“ beschreiben `ARC-059` bis `ARC-062` bzw. `ARC-063` und `ARC-064`; der Abschnitt „Mandantenfähigkeit“
beschreibt `ARC-071` bis `ARC-073`, der Abschnitt „Governance“ `ARC-075` bis `ARC-081`, und der Abschnitt
„Provisionierungsziele“ führt `ARC-074` mit den Connectoren. Die Abschnitte „Autorisierung“, „Identitäten“, „Führende
Quellen“, „Bestandsaufnahme und Zielkonfiguration“ und „Dauerhafte Vermerke und Restore“ beschreiben `ARC-082` bis
`ARC-097`; `ARC-099` und `ARC-100` stehen in §3. Die Kennungen `ARC-020`, `ARC-021` und `ARC-065` bis `ARC-068` sind
nicht vergeben.

`ARC-001` bis `ARC-006` sind **logische** Komponenten (SPEC-122): Ohne Aufteilung laufen sie im selben Prozess; die
Aufteilung auf Services ist Sache der Anwendung und des Betriebs.

## 2. Schichten und Constraints

| Komponente(n) | Schicht     | Verantwortlichkeit          | Darf importieren                  | Darf NICHT importieren                |
| ------------- | ----------- | --------------------------- | --------------------------------- | ------------------------------------- |
| `ARC-008`     | Domain      | Reine Kotlin-Fachregeln     | Kotlin/JDK, eigene Domain-Typen   | Spring/Ktor, Datenbank, Transport, OTel |
| `ARC-008`     | Application | Use Cases und Port-Verträge | Domain                            | Konkrete Adapter, Spring/Ktor         |
| `ARC-007`     | Driving     | Transport zu Use Case; mitgeliefert oder vom Anwender geschrieben | Driving Ports, DTO-Mapping | Persistenzadapter direkt |
| `ARC-009`     | Driven      | Implementiert Driven Ports; mitgeliefert oder vom Anwender geschrieben | Ports, Domain, Technik | Driving Adapter |
| `ARC-050` bis `ARC-054`, `ARC-074` | Driven (Connector) | Implementiert `ARC-049` für genau ein Ziel | `ARC-049`, veröffentlichte Ports, Client-Bibliothek des eigenen Ziels | Kern-Interna, Driving Adapter, Client-Bibliotheken anderer Zielfamilien (SPEC-150) |
| `ARC-010`     | Bootstrap   | Verdrahtung                 | Alle für DI erforderlichen Module | Fachregeln implementieren             |
| `ARC-059`     | Application (IAM-Modul) | Lebenszyklus-Use-Cases der Identität | Domain, Driven Ports (Persistenz, Audit, Outbox) | Connectoren und Client-Bibliotheken der Ziele (SPEC-150) |
| `ARC-060`     | Driving (Worker, Paket `adapter.driving` in `open-iam-identity`, SPEC-279 Nr. 2) | Ruft `ARC-059` im Auslöser System auf | Driving Ports, Port `Clock` | Persistenzadapter direkt |
| `ARC-061`     | Application (BLF-Kern) | Pseudonymisieren, Gleichheitsformen, Rückführung, Läufe | Domain, Port `PseudonymKeyProvider`, Driven Port `PseudonymVault`, Kryptographie des JDK | Konkrete Adapter, Connectoren, IAM-Module (SPEC-107, `ARCH-NEG-09`) |
| `ARC-071`     | Application (BLF-Kern) | Mandantenkontext als Eingabe der Driving Ports und Teil des Sicherheitskontexts; Prüfung vor jedem Zugriff | Domain, Principal-Kontext | Konkrete Adapter, Wahl der Quelle des Kontexts (Token, Pfad, Header: Sache des Driving Adapters) |
| `ARC-072`     | Driven (Persistenzadapter) | Mandantengrenze in jeder Abfrage und Mutation der Persistenz | Driven Ports, Domain, Technik des Produkts | Zugriff ohne Mandantenkontext, mandantenübergreifende Abfrage, Driving Adapter |
| `ARC-073`     | Application (IAM-Modul) | Use Cases der Mandantenverwaltung | Domain, Driven Ports (Persistenz, Audit, Outbox) | Zugriff auf Mandantendaten, Connectoren und Client-Bibliotheken der Ziele (SPEC-150) |
| `ARC-075`, `ARC-076` | Application (IAM-Modul `open-iam-access`) | Rollenkatalog, Zuweisungen und Zuweisungsschranke | Domain, Driven Ports (Persistenz, Audit, Outbox), Snapshot des Regelkatalogs | `open-iam-governance`, Connectoren und Client-Bibliotheken der Ziele (SPEC-150) |
| `ARC-077` bis `ARC-080` | Application (IAM-Modul `open-iam-governance`) | Anfragen, Ausnahmen, Rezertifizierung, Berichte | Domain, Use-Case-Verträge von `open-iam-access`, Driven Ports | Schreiben von Zuweisungen an `ARC-076` vorbei, Connectoren und Client-Bibliotheken der Ziele (SPEC-150) |
| `ARC-081`     | Driving (Worker, Paket `adapter.driving` in `open-iam-access` und `open-iam-governance`) | Ruft `ARC-076`, `ARC-077` und `ARC-079` im Auslöser System auf | Driving Ports, Port `Clock` | Persistenzadapter direkt |
| `ARC-082`     | Application (BLF-Kern: `blf-security`, Port in `blf-api`) | Autorisierungsschritt, einziger Aufrufer des Policy-Ports neben den Abfragen | Domain, `PolicyPort`, `SystemRoleProvider`, `PrincipalIdentity` | Konkrete Adapter, IAM-Module |
| `ARC-083`, `ARC-084` | Application (BLF-Kern: `blf-policy`, optional) | Berechtigungsmodell auswerten, Berechtigungsabfragen | `blf-api`, `blf-model`, `blf-rules`, `blf-engine` | IAM-Module, Adapter, eigener Datenbestand (SPEC-107) |
| `ARC-085` bis `ARC-088` | Application (BLF-Kern; `DerivedEffectGuard` in `open-iam-provisioning`) | Prüfung auf eigene Vorteile, Urheber, Prozessbefehle, Bestätigen | Verträge in `blf-api`, Domain, Driven Ports | Kern-Kante zu IAM-Modulen (SPEC-401 Nr. 3 b), SPEC-061) |
| `ARC-089`, `ARC-091` bis `ARC-093` | Application (IAM-Modul `open-iam-identity`) | Zuordnung, Organisation, Dienstidentitäten, ruhende Beziehungen, Quellen | Domain, Driven Ports, Verträge in `blf-api` und `open-iam-api` | Connectoren und Client-Bibliotheken der Ziele (SPEC-150) |
| `ARC-090`     | Driving Ports (`blf-api` mit Umsetzung in `blf-security`; `open-iam-api` mit Umsetzung in `open-iam-identity`) | Übergaben des Betreibers entgegennehmen | Domain, Driven Ports | Sicherheitskontext oder Policy-Erlaubnis als Zugang (SPEC-347, SPEC-357) |
| `ARC-095`, `ARC-096` | Application (IAM-Modul `open-iam-provisioning`) | Bestandsaufnahme, Kontohandlungen, Zielkonfiguration | Domain, `ARC-049`, Driven Ports, Verträge in `blf-api` und `open-iam-api` | Konkrete Connectoren |
| `ARC-094`     | Driven (Adapter `open-iam-source-csv`) | Implementiert `IdentitySource` | `open-iam-identity` (Port), IAM-API, BLF-Ports (SPEC-110) | Driving Adapter, fachliche Prüfung der Werte (SPEC-358 Nr. 1) |
| `ARC-098`     | Driving (Worker, Paket `adapter.driving` in `open-iam-identity` und `open-iam-provisioning`) | Führt fällige Läufe und Fristen im Systemkontext aus | Driving Ports, Port `Clock` | Persistenzadapter direkt |
| `ARC-101`     | Driving (Worker, Paket `adapter.driving` in `blf-engine` und `blf-process`) | Führt Aufträge des Kerns nach dem Commit und beim Start im Systemkontext aus | Driving Ports, Port `Clock` | Persistenzadapter direkt, IAM-Module |
| `ARC-069`     | Komposition (Anwendung des Projekts) | Verdrahtet Kern, IAM-Module, Typmodule und die Adapter der Bestückung; trägt die Szenarien des Funktionsnachweises | Alle Module der Bestückung (SPEC-187) | Fachregeln (`HEX-06`), Eintrag im BOM |

`ARC-018` importiert nur Kotlin/JDK und interne generische Domain-Module (SPEC-061, SPEC-107). `ARC-019` definiert Ports
und Snapshots, aber keinen verpflichtenden zentralen Remote-Service. Jede Komposition verdrahtet **dieselbe**
fachliche Engine, es gibt nicht zwei Implementierungen der Geschäftsregeln; die Anwendung bildet die Komposition, das
Framework liefert sie nicht. Zwischen den IAM-Modulen der Governance zeigt die Kante nur von `open-iam-governance` auf
`open-iam-access`. Das optionale `blf-policy` gehört zum Kern, und kein anderes Modul hängt zwingend davon ab
(SPEC-107).

Abhängigkeiten sind compile-time nach innen gerichtet. Der Temporal-Adapter ist das eigene, einzeln einzubindende
Adapter-Modul `blf-process-temporal` mit der Rolle `adapter.driven`, der Kafka-Adapter `blf-messaging-kafka` ebenso; ein
Kafka Consumer ist Driving Adapter, ein Kafka Producer Driven Adapter. Der mitgelieferte Persistenzadapter ist das
Adapter-Modul `blf-persistence-postgresql` mit derselben Rolle und bedient PostgreSQL; jedes weitere Datenbankprodukt
bedient ein weiterer Adapter, den ein Anwender nach „Eigene Adapter“ selbst schreibt. Die Object-Komponente ist der
einzige autoritative Writer für Objekt- und Relationszustand (SPEC-034); in einer JVM besitzt sie die Mutation innerhalb
einer lokalen UnitOfWork.

### Verträge zwischen den Modulen

Braucht die Object-Komponente oder `open-iam-identity` eine Leistung eines Moduls, von dem es nicht abhängen darf, ruft
es einen Vertrag auf, den jenes Modul implementiert; so bleibt die Compile-Richtung erhalten. Diese Verträge sind keine
Driving Ports. Welche Pflicht sind, steht in SPEC-341 Nr. 1, SPEC-366 Nr. 1 und SPEC-388 Nr. 1.

| Vertrag | Deklariert in | Implementiert von | Aufgerufen von |
| --- | --- | --- | --- |
| `PrincipalIdentity` | `blf-api` | `open-iam-identity` | Driving Ports von Kern und IAM-Modulen, Rückführung (`ARC-061`) |
| `MutationParticipant`, `RestrictedRelationSource` | `blf-api` | `open-iam-identity` | Object-Komponente bzw. Auswertung der Engine |
| `RestrictionRecalculation` | `blf-api` | BLF-Kern | `open-iam-identity` |
| `MutationGuard` | `blf-api` | `open-iam-identity`, `open-iam-provisioning` | Object-Komponente |
| `DerivedEffectGuard` | `blf-api` | `open-iam-provisioning` | Object-Komponente, Rollenänderung, Lebenszyklus, Bestätigen |
| `ProcessCommandHandler` | `blf-api` | Object-Komponente, `open-iam-access`, `open-iam-governance` | Prozesskomponente |
| `PolicyDataSource` | `blf-api` | Persistenzadapter | `blf-policy` |
| `EffectiveRoleSource`, `ResponsibilitySource` | `blf-api` | `open-iam-access` | Autorisierung und Prüfung (`ARC-082` bis `ARC-085`) |
| `RightsChangeGuard`, `PolicyModelCompiler` | `blf-api` | `blf-policy` | Mutationen bzw. Regelkatalog |
| `CalculatedValuePreview` | `blf-api` | `blf-engine` | Prüfung auf eigene Vorteile (`ARC-085`) |
| `IdentityDirectory`, `AssignmentRevision`, `DormancyRecorder` | `open-iam-api` | `open-iam-identity` | `open-iam-access`, `open-iam-governance`, `open-iam-provisioning` |
| `IdentityLifecycleParticipant` | `open-iam-api` | `open-iam-access`, `open-iam-governance` | `open-iam-identity` |
| `IdentityRemovalParticipant` | `open-iam-api` | `open-iam-governance`, `open-iam-provisioning` | `open-iam-identity` |
| `MatchAttributeDirectory` | `open-iam-api` | `open-iam-provisioning` | `open-iam-identity` |
| `AssignmentGate` | `open-iam-access` | `open-iam-access` | `open-iam-governance` |

## Hexagonale Struktur — Abbildung von LH-QA-04

Die Sicht bildet die Anforderung
[LH-QA-04](lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) ab: hexagonale
Architektur mit expliziten Driving und Driven Ports und Adaptern. Sie führt keinen eigenen Anspruch ein, sondern
ordnet die Komponenten aus §1 und §2 den Rollen des Hexagons zu. Der Nachweis ist die Prüfung nach
[LH-QA-04](lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung); die Regeln und ihre
Prüfung stehen in SPEC-279.

Das Framework umfasst das Hexagon (Kern und Anwendungsschicht), die Ports, die Adapter und die Werkzeuge. Kern und
Anwendungsschicht liegen in der Mitte und enthalten kein Produkt. Ihre Grenze nach außen bilden Ports: Driving Ports
sind der Eintritt, über sie lösen Aufrufer einen Use Case aus; Driven Ports sind der Austritt, über sie nutzt die
Anwendungsschicht Persistenz, Messaging, Audit, Telemetrie und Zielsysteme. Links stehen die Driving Adapter, die
einen Transport in den Aufruf eines Driving Ports übersetzen, rechts die Driven Adapter, die einen Driven Port mit
einer Technik oder einem Zielsystem umsetzen. Die Abhängigkeiten zeigen zur Compile-Zeit nur nach innen: Ein Adapter
kennt den Port, den er aufruft oder implementiert; Kern und Anwendungsschicht kennen weder einen Adapter noch eine
Technik.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    CL["Anwender, Broker"]
    subgraph DRV["Driving Adapter (Eintritt)"]
      DA1["ARC-007 Driving Adapter: REST, Consumer, Worker"]
      DA2["ARC-055 OIDC-Adapter (Mandant aus konfigurierbarem Claim)"]
      DA3["ARC-060, ARC-081, ARC-098 und ARC-101 Worker"]
    end
    subgraph HEX["Hexagon: Kern und Anwendungsschicht"]
      DPI["ARC-008 Driving Ports"]
      APP["ARC-008 Application: Use Cases, dazu ARC-001 bis ARC-006, ARC-059, ARC-061, ARC-071, ARC-073, ARC-075 bis ARC-080, ARC-082 bis ARC-093, ARC-095, ARC-096"]
      DOM["ARC-018 Kern und ARC-008 Domain: Objekte, Regeln, Invarianten"]
      DPO["ARC-008 Driven Ports: ARC-049, ARC-056 Audit-Port, ARC-058, ARC-097, Persistenz-, Messaging-, Policy- und Quellen-Port"]
    end
    subgraph DRN["Driven Adapter (Austritt)"]
      VA1["ARC-009 Persistenzadapter für PostgreSQL und Outbox, ARC-064 Ableitung der Schemadatei, ARC-072 Mandantenisolation"]
      VA2["ARC-009 Messaging und Workflow Client"]
      VA3["ARC-050 bis ARC-054 und ARC-074 Connectoren"]
      VA4["ARC-009 OTLP-Adapter"]
      VA5["ARC-094 CSV-Adapter der führenden Quelle"]
    end
    IDP["ARC-016 Identity Provider"]
    E1["ARC-013 Relationale Persistenz (PostgreSQL)"]
    E2["ARC-014 Messaging, ARC-015 Workflow Engine"]
    E3["ARC-017 Provisionierungs-Zielsysteme"]
    E4["ARC-012 OpenTelemetry Collector"]
    E5["ARC-099 Führende Quelle"]
    CL --> DA1
    DA1 --> DPI
    DA2 --> DPI
    DA3 --> DPI
    DA2 --> IDP
    DPI --> APP
    APP --> DOM
    APP --> DPO
    VA1 --> DPO
    VA2 --> DPO
    VA3 --> DPO
    VA4 --> DPO
    VA5 --> DPO
    VA1 --> E1
    VA2 --> E2
    VA3 --> E3
    VA4 --> E4
    VA5 --> E5
    DOM -.->|"verboten"| VA1
    APP -.->|"verboten"| VA3
    DA1 -.->|"verboten"| VA1
    VA1 -.->|"verboten"| DA1
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
  style HEX fill:#fff7d6,stroke:#3730a3,color:#0b1220
  linkStyle 18,19,20,21 stroke:#b91c1c,stroke-width:2px,stroke-dasharray:6 4
```

Legende: Ein durchgezogener Pfeil ist eine erlaubte Abhängigkeit (Aufruf eines Ports oder Implementierung eines Ports)
bzw. ein Aufruf nach außen. Ein gestrichelter roter Pfeil mit der Beschriftung „verboten“ ist eine Kante, die der
`architecture-check` abweist: Kern oder Anwendungsschicht zu einem Adapter, ein Driving Adapter zu einem Driven
Adapter und ein Driven Adapter zu einem Driving Adapter (SPEC-279). Die Pfeile zwischen Adapter und Port zeigen die
Abhängigkeit, nicht den Datenfluss.

| Rolle | Komponenten | Hinweis |
| ----- | ----------- | ------- |
| Kern (Domain) | `ARC-018`, `ARC-008` Domain; `blf-policy` (`ARC-083`) | Reine Fachregeln, kein IAM, keine Technik (Schichtentabelle in §2) |
| Anwendungsschicht | `ARC-008` Application, `ARC-001`, `ARC-002` bis `ARC-004`, `ARC-006`, `ARC-061`, `ARC-071`, `ARC-082` bis `ARC-088`, `ARC-090` (`OperatorBindingPort`) im BLF; `ARC-005`, `ARC-059`, `ARC-073`, `ARC-075` bis `ARC-080`, `ARC-089`, `ARC-090` (`PrincipalBootstrapPort`), `ARC-091` bis `ARC-093`, `ARC-095`, `ARC-096` in IAM-Modulen | Use Cases und Port-Verträge; kennt Domain und Driven Ports, keinen Adapter |
| Driving Ports | `ARC-008` Application: lokale API (`BusinessLogicRuntime`), `RuleCatalogPort`, `PolicyQueryPort` (`ARC-084`), `UndeterminedValuePort` (`ARC-088`), `OperatorBindingPort` (`ARC-090`), Use-Case-Verträge von `open-iam-api` | Eintritt der Aufrufer; Eingaben tragen den Mandantenkontext (`ARC-071`), die Betreiber-Eingänge den Mandanten als Parameter, Mandantenverwaltung und Operationen der Installation ausgenommen (SPEC-300 Nr. 3 f)); öffentlich und versioniert |
| Driven Ports | `ARC-008` Application, darunter `ARC-049` (im IAM-Modul `open-iam-provisioning`, nicht im Kern), Audit-Port von `ARC-056`, `ARC-058`, Ports von `ARC-061`, `SecretProvider` zu `ARC-070`, `PolicyPort`, `PolicyDataSource`, `SystemRoleProvider`, `CursorKeyProvider`, `LookupKeyProvider`, `TenantRegistry`, `IdentitySource`, `DurableMarkArchive`, `DeletionLogArchive` | Austritt zu Technik und Zielsystemen; gehören der Innenseite; öffentlich und versioniert; mandantengebundene Operationen geben den Mandanten mit (SPEC-279 Nr. 1) |
| Driving Adapter | `ARC-007` (REST, Consumer, Worker), `ARC-055` (OIDC-Adapter), `ARC-060`, `ARC-081`, `ARC-098` und `ARC-101` (Worker) | Übersetzen einen Transport in den Aufruf eines Driving Ports und bestimmen dabei den Mandantenkontext; je Technik ein Adapter des Frameworks, den ein Anwender nach Bedarf einbindet; weitere schreibt er selbst |
| Driven Adapter | `ARC-009` (Persistenz für PostgreSQL, Outbox, Messaging, Workflow Client, OTLP), `ARC-064` und `ARC-072` im Persistenzadapter, `ARC-050` bis `ARC-054` und `ARC-074` (Connectoren), `ARC-094` (CSV) | Implementieren Driven Ports; ein Connector implementiert `ARC-049` für genau ein Ziel; je Technik ein Adapter des Frameworks, den ein Anwender nach Bedarf einbindet; weitere schreibt er selbst |
| Komposition (Sache der Anwendung) | `ARC-010` (Bootstrap), `ARC-069` (Referenzanwendung: bildet die Basiskomposition und die weitere Komposition) | Verdrahtet Adapter mit Ports; enthält keine Fachregel; dieselbe Engine in jeder Komposition; das Framework liefert die Bausteine und beschreibt in der Anwenderdokumentation, wie die Anwendung sie bildet, aber keine Komposition |
| Werkzeug des Frameworks außerhalb des Hexagons | Testkit (`blf-testing`) mit den Vertragsfällen der Ports (`ARC-034`) | Kein Adapter und kein Teil des Hexagons; das Framework liefert es |
| Deklaration ohne Rolle im Hexagon | `ARC-063` | Typmodule: Daten ohne Logik, Eingabe der Typregistratur beim Start |
| Außenwelt | `ARC-011` bis `ARC-017`, `ARC-062`, `ARC-070`, `ARC-099`, `ARC-100` | Systeme hinter den Driven Adaptern bzw. Aufrufer vor den Driving Adaptern |
| Prüfung der Struktur | `ARC-033`, `ARC-034`, `ARC-035` | Modulgraph, Port-Contracts und Fitness Functions halten die Rollen und Richtungen |

Jede Komposition verdrahtet **dasselbe** Hexagon: Eine Anwendung hängt je nach Bedarf unterschiedliche Adapter an
dieselben Ports, die fachliche Engine ist dieselbe. Ein Kafka Consumer ist ein Driving Adapter, ein Kafka Producer oder
der Temporal-Adapter (`blf-process-temporal`) ein Driven Adapter. Liegt ein Adapter in
einem Modul mit einer anderen Hauptrolle, steht er dort in einem eigenen Paket der zweiten Rolle (SPEC-279 Nr. 2).

### Eigene Adapter

Ein Anwender kann zu jedem Driving Port und zu jedem Driven Port einen eigenen Adapter schreiben. Die Ports sind
öffentlich, dokumentiert und versioniert, und ihre Vertragsfälle liegen im Testkit vor; der Anwender weist die
Konformität seines Adapters damit nach, ohne ein internes Paket des Frameworks zu nutzen
([`LH-FA-21`](lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)). Ein eigener Adapter steht neben den
mitgelieferten, hängt wie sie nur von Ports ab und wird in der Komposition der Anwendung verdrahtet. Die Sicht führt
dazu keine Anforderung ein (Festlegung:
[`SPEC-299`](spezifikation.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)); sie
zeigt, wo ein eigener Adapter in die Struktur passt.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    subgraph FW["Framework"]
      HX["Hexagon: Kern und Anwendungsschicht, kein Produkt"]
      PT["Port, Driving oder Driven: öffentlich, versioniert"]
      FA["Adapter des Frameworks, etwa blf-persistence-postgresql"]
      TK["Testkit: Vertragsfälle des Ports (ARC-034)"]
    end
    subgraph AN["Anwendung"]
      OA["Eigener Adapter, etwa für ein anderes Datenbankprodukt"]
      KO["Komposition (ARC-010): verdrahtet die gewählten Adapter"]
    end
    HX --- PT
    FA -->|"implementiert oder ruft auf"| PT
    OA -->|"implementiert oder ruft auf"| PT
    TK -.->|"prüft Konformität"| FA
    TK -.->|"prüft Konformität"| OA
    KO -->|"verdrahtet"| FA
    KO -->|"verdrahtet"| OA
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
  style FW fill:#fff7d6,stroke:#3730a3,color:#0b1220
```

| Port | Adapter des Frameworks | Platz für einen eigenen Adapter | Vertragsfälle im Testkit |
| ---- | ---------------------- | ------------------------------- | ------------------------ |
| Driving Ports: lokale API und Use-Case-Verträge (`ARC-008`) | OIDC-Adapter `ARC-055` (`blf-security-oidc`), Worker `ARC-060`, `ARC-081`, `ARC-098` | Driving Adapter für einen weiteren Transport oder Aufrufer; er entscheidet selbst, woher er den Mandantenkontext nimmt | Vertragsfälle der Driving Ports, darunter die Abweisung bei fehlendem Kontext |
| Driven Port Persistenz und Outbox, `TenantRegistry`, `PolicyDataSource` | Persistenzadapter `blf-persistence-postgresql` (`ARC-009`, mit `ARC-064`) bedient PostgreSQL | Adapter für ein anderes Datenbankprodukt; sein Schema leitet er selbst ab, das Framework legt es nicht fest ([`LH-FA-34`](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)); er erzwingt die Mandantengrenze wie `ARC-072` | Port-Contract-Fixtures der Persistenz (`ARC-034`), darunter die Isolations-Fixtures: Zugriff über die Mandantengrenze liefert nichts, ändert nichts und verrät nichts |
| Driven Port Messaging | `blf-messaging-kafka` (`ARC-014`) | Adapter für einen anderen Broker | Vertragsfälle des Messaging-Ports |
| Driven Port Prozessausführung | `blf-process-temporal` (`ARC-015`) | Adapter für eine andere Workflow-Engine | Vertragsfälle des Prozess-Ports |
| Driven Port Observability (`ARC-058`) | OTLP-Adapter `blf-observability-otel` (`ARC-012`) | Adapter für ein anderes Telemetrieziel | Vertragsfälle des Observability-Ports |
| Provisionierungs-Port `ARC-049` | Connectoren `ARC-050` bis `ARC-054` und `ARC-074` (`ARC-017`) | Connector für ein weiteres Zielsystem | Vertragsfälle des Provisionierungs-Ports |
| Ports `SecretProvider` (`ARC-070`), `PseudonymKeyProvider` (`ARC-062`), `PseudonymVault`, `LookupKeyProvider`, `CursorKeyProvider`, `SystemRoleProvider` | Der Tresor der Pseudonyme liegt im Persistenzadapter, je Mandant getrennt; für die übrigen führt die Modulmatrix kein Adapter-Artefakt; die Schlüsselverwaltung führt je Mandant eigene Schlüssel | Adapter zur Secret- bzw. Schlüsselverwaltung der Plattform und zur Zuteilung der Systemrolle | Vertragsfälle des jeweiligen Ports |
| Policy-Port (`ARC-082`) | Ausgelieferte Umsetzung `blf-policy` (`ARC-083`), Modul des Kerns, optional | Eigene Umsetzung, auch außerhalb des Prozesses; mit ihr sind die Berechtigungsabfragen (`ARC-084`) nicht angebunden | Fälle `POL-CT` (SPEC-382 Nr. 8) |
| Port `IdentitySource` | `open-iam-source-csv` (`ARC-094`, `ARC-099`) | Adapter für eine andere führende Quelle | Port-Contract-Fixtures der Quelle |
| Ports `DurableMarkArchive`, `DeletionLogArchive` (`ARC-097`) | Die Modulmatrix führt kein Adapter-Artefakt | Adapter zu einem Ablageort außerhalb der wiederherzustellenden Datenhaltung (`ARC-100`) | Port-Contract-Fixtures des jeweiligen Ports |

## 3. Externe Abhängigkeiten

| ID        | System/Schnittstelle                         | Rolle                                                      | Substituierbarkeit                                       |
| --------- | -------------------------------------------- | ---------------------------------------------------------- | -------------------------------------------------------- |
| `ARC-011` | Kubernetes                                   | Deployment und Skalierung einer auf Services verteilten Anwendung | Nicht erforderlich: das Framework läuft in einer JVM ohne Kubernetes |
| `ARC-012` | OpenTelemetry Collector                      | OTLP-Empfänger für Telemetrie                              | Exportziele konfigurierbar                               |
| `ARC-013` | Relationale Persistenz                       | Transaktionale Objekt- und Outbox-Speicherung in gemeinsamen Tabellen aller Mandanten einer Installation; der mitgelieferte Adapter bedient PostgreSQL | Adapter austauschbar: ein anderes Datenbankprodukt bedient ein Adapter des Anwenders; Migration aufwendig |
| `ARC-014` | Messaging (Kafka)                            | Asynchrone Eventverteilung, wenn ein Messaging-Adapter gebunden ist | Ohne Messaging-Adapter persistente lokale Queue; kein Brokerzwang |
| `ARC-015` | Workflow Engine (Temporal)                   | Durable-Prozessausführung, angebunden über den Adapter `blf-process-temporal`; Einbindung optional | Ohne Prozess-Adapter: persistente lokale Prozessausführung des Frameworks |
| `ARC-016` | Identity Provider (OIDC)                     | Authentifizierung außerhalb des Frameworks, mit Anmeldung, Mehr-Faktor-Anmeldung und Single Sign-on beim Identity Provider; der Mandant kann aus einem Claim des Tokens kommen, das legt der Driving Adapter fest; welche Identität der Principal ist, bestimmt dagegen allein die Zuordnung des Frameworks (`ARC-089`) | Standardprotokoll                                        |
| `ARC-017` | Provisionierungs-Zielsysteme (Keycloak, SCIM-Dienste, LDAP-Verzeichnisse, Active Directory, Cloud-/Infrastruktur-Ziele, relationale Datenbanken) | Provisionierungsziele eines Mandanten; das System ist nur Client; ein Mandant kann einen oder mehrere externe Identitätsbereiche eines Zielsystems verwenden | Je Ziel ein Connector, nach Zielfamilie gegliedert (`ARC-050` bis `ARC-054`, `ARC-074`); welche eingebunden werden, entscheidet die Anwendung |
| `ARC-062` | Schlüsselverwaltung außerhalb des Frameworks (KMS, HSM oder gleichwertige Verwahrung) | Verwahrt die Pseudonymisierungsschlüssel, je Mandant einen Schlüsselsatz (MAC, VAULT), und führt MAC, Siegelung und Öffnung aus; Schlüsselmaterial verlässt sie nicht. Auch die Schlüssel hinter `LookupKeyProvider` und `CursorKeyProvider` verantwortet der Betreiber (SPEC-202 Nr. 6) | Hinter den Ports austauschbar; ohne `PseudonymKeyProvider` keine Pseudonymisierung (fail-closed) |
| `ARC-070` | Secret-Verwaltung außerhalb des Frameworks (Secret-Manager der Plattform, Tresor des Betreibers oder gleichwertig) | Hält Zugangsdaten, private Schlüssel und Client-Zertifikate, die das Framework nur über eine Referenz bezieht, bei Zielen und Quellen aus der Bindung des Betreibers (`ARC-090`; SPEC-095 f)) | Hinter dem Port `SecretProvider` austauschbar; nennt eine Konfiguration eine Referenz und ist der Port nicht angebunden, endet der Start mit `PORT_NOT_CONFIGURED`, eine gescheiterte Auflösung baut keine Verbindung auf |
| `ARC-099` | Führende Quelle (CSV-Datei oder System eines Mandanten) | Liefert Datensätze zu Identitäten; die Daten sind unvertrauenswürdig | Hinter dem Port `IdentitySource`; ohne Quelle kein Lauf |
| `ARC-100` | Ablageort außerhalb der wiederherzustellenden Datenhaltung | Hält append-only Löschprotokoll und dauerhafte Vermerke, unabhängig vom Backup | Hinter `DeletionLogArchive` und `DurableMarkArchive`; ist er nach einem Restore nicht lesbar, bedient das Framework nichts |

## Betriebsmodelle und Datenbesitz

| Merkmal               | Ohne Messaging-Adapter, ohne Prozess-Adapter | Mit Messaging-Adapter, auf Services verteilt |
| --------------------- | ------------------------------------ | -------------------------------------------------------------------- |
| Nachweis              | Die Basiskomposition der Referenzanwendung bildet diese Bindung in jedem Release | Die weitere Komposition der Referenzanwendung bildet diese Bindung in jedem Release, mit Kubernetes-Testbereitstellung ([`LH-RB-01`](lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle)) |
| Framework             | JVM-Bibliothek in der Anwendung      | Dieselbe JVM-Bibliothek in den fachlichen Services der Anwendung     |
| Driving               | In-Process-API; REST nach Wahl       | REST/gRPC/Consumer als Driving Adapter                               |
| Driven                | Lokale UnitOfWork, persistente Queue, Prozessausführung des Frameworks | Transaktionale Outbox, Broker (Messaging-Adapter), Worker, auf Wunsch Workflow-Engine (Prozess-Adapter) |
| Schema/Regeln         | Aus den Typmodulen abgeleiteter, gepinnter lokaler Snapshot | Identischer gepinnter Snapshot pro Auswertung (gleiche Versionskennung bei gleichem Typmodul) |
| Anlage der Recalculation-Aufträge | Im selben Commit wie die Mutation | Durch den Calculation-Consumer aus den Ereignissen `ObjectChanged.v2` und `RelationChanged.v2`, dedupliziert (SPEC-026) |
| Policy und Urheber | `blf-policy` im Prozess; Aufträge führen ihre Urheber (`ARC-086`) | Dieselbe Umsetzung in jedem Service, aus derselben Datenhaltung ohne verzögerte Kopie; veröffentlichte Ereignisse tragen die Urheber nicht, die Zeile der Outbox führt sie (SPEC-382 Nr. 6, SPEC-402 Nr. 1) |
| Mandanten             | Mehrere Mandanten in einer Installation, gemeinsame Tabellen mit `tenant_id`, Mandantenkontext in jedem Aufruf (`ARC-071`, `ARC-072`) | Dieselbe gemeinsame Datenbank für alle Mandanten; der Mandantenkontext reist mit Auftrag und Ereignis zu den Services |
| Konsistenz            | Lokale ACID-Transaktion je Installation: Mutation, Audit-Append (`ARC-056`) in der Kette des Mandanten, Outbox und Auftragsanlage | Dieselbe Transaktion der gemeinsamen Datenbank der Installation für Mutation, Audit-Append in der Kette des Mandanten, Outbox und Auftragsanlage, auch bei aufgeteilten Services (SPEC-122, SPEC-222); zwischen Services und zum Broker eventual consistency |
| Deployment            | Eine JVM ohne Kubernetes             | Deployments der Services, etwa auf Kubernetes                        |
| Fachliche Konformität | `ARC-022`                            | `ARC-022`                                                            |

Die Spalten beschreiben, was die gebundenen Adapter bewirken, und keine Produktvarianten des Frameworks: Eine Anwendung
bindet Adapter nach Bedarf, die fachliche Semantik bleibt dieselbe.

**Kein Verteilen fachlicher Entscheidungen:** Prozess- und Connector-Adapter setzen ausschließlich zentral entschiedene
Effekte um. `ARC-023` erklärt Entscheidungen anhand derselben Regelversion; keine zweite Rule Engine.

## 4. Sequenz-Diagramme

### Use-Case: LH-FA-02 — Objekt aktualisieren
```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant C as Client
  participant D as Driving REST Adapter
  participant U as UpdateObject Use Case
  participant I as ARC-089 Principal-Zuordnung
  participant Y as ARC-082 Autorisierungsschritt
  participant P as Driven Repository Port
  participant O as Driven Outbox Port
  rect rgb(241,245,255)
    C->>D: PATCH /v1/objects/{id} + If-Match
    D->>U: UpdateObject(command, Mandantenkontext)
    U->>U: Mandantenkontext prüfen (vor jedem Zugriff)
    alt Kontext fehlt, ist mehrdeutig oder der Mandant ist gesperrt
      U-->>D: Fehlercode des Kontexts, kein Zugriff
      D-->>C: Abweisung
    else Kontext gültig
    U->>I: Identität des Principals bestimmen
    U->>Y: authorize(principal, identity, command)
    alt nicht berechtigt
      U-->>D: ACCESS_DENIED
      D-->>C: 403
    else berechtigt
      U->>P: load im Mandanten + optimistic version check
      U->>U: schema, invariants, Wächter und Prüfung auf eigene Vorteile
      U->>P: save(object) + audit
      U->>O: append(ObjectChanged.v2, Urheber)
      Note over P,O: Gleiche lokale Transaktion
      U-->>D: updated version (oder OBJECT_VERSION_CONFLICT)
      D-->>C: 200 / 409
    end
    end
  end
```

Der Mandantenkontext wird vor jedem Zugriff geprüft; ein Objekt eines anderen Mandanten verhält sich beim Laden wie
nicht vorhanden. Die Berechtigung wird vor der Versionsprüfung entschieden; ein nicht Berechtigter erhält nie einen
Versionskonflikt (SPEC-009, SPEC-126). Die Identität folgt aus der Zuordnung (SPEC-346 Nr. 3), Wächter und Prüfung auf
Vorteile laufen vor dem Commit (SPEC-366 Nr. 1, SPEC-386, SPEC-404).

### Use-Case: LH-FA-03 — Berechnung (mit Messaging-Adapter: Auftrag aus dem Ereignis)
```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant E as Event Consumer
  participant Q as Calculation Use Case
  participant J as Job Repository
  participant O as Object Command API
  rect rgb(241,245,255)
    E->>Q: ObjectChanged.v2 oder RelationChanged.v2 (mit Mandantenkennung)
    Q->>Q: Mandantenkontext aus dem Ereignis setzen
    Q->>J: enqueue deduplicated job (des Mandanten)
    Q->>J: claim due job
    Q->>Q: evaluate bounded DSL
    Q->>O: versioned update command
    Q->>J: mark completed / retry
  end
```

Ohne Messaging-Adapter entsteht der Auftrag im Commit der Mutation (nächste Sequenz); die Festlegung steht in SPEC-026.
Ein Auftrag gehört dem Mandanten des Ereignisses und läuft nur in dessen Kontext. Er führt die Urheber (`ARC-086`);
beim Zurückschreiben prüft `ARC-085`, und wirkt der Wert zu Gunsten eines Urhebers, bleibt er unbestimmt (`ARC-088`).
Nach der Aktivierung eines Regelpakets mit neuen Regeln legt ein Aktivierungsauftrag die Aufgaben ohne Ereignis an
(SPEC-402, [LH-FA-03](lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)).

### Use-Case: LH-FA-09 / LH-FA-10 — Betrieb in einer JVM
```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant H as Anwendung (Framework eingebettet)
  participant D as Driving In-Process Port
  participant U as Application Use Case
  participant Y as Policy Port
  participant E as Business Logic Engine
  participant T as UnitOfWork Driven Port
  participant Q as Persistente lokale Queue
  rect rgb(241,245,255)
    H->>D: updateObject(command, expectedVersion, Mandantenkontext)
    D->>U: execute(command, expectedVersion, pinnedSnapshot, Mandantenkontext)
    U->>T: UnitOfWork.execute(command, expectedVersion, operation)
    T->>T: Mandantenkontext prüfen (vor jedem Zugriff)
    T->>T: Identität des Principals bestimmen
    T->>Y: authorize(principal, identity, command)
    T->>T: expectedVersion prüfen (nach der Berechtigung)
    T->>E: validate and decide
    E-->>T: decision + effects
    T->>T: save object + audit (Kette des Mandanten) + outbox + recalculation job, mit Urhebern
    T-->>U: committed (ein lokaler Commit)
    U-->>H: version + decision reference
    Q-->>U: later: recalculate via same engine
  end
```

### Use-Case: LH-FA-11 / LH-FA-12 — Gleiche Semantik
```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant F as Conformance Fixture
  participant M as Runner der Basiskomposition
  participant K as Runner der weiteren Komposition der Referenzanwendung
  participant R as Gepinntes Rule Package
  rect rgb(241,245,255)
    F->>M: initialState + commands
    F->>K: initialState + commands
    M->>R: evaluate(version)
    K->>R: evaluate(version)
    M-->>F: canonicalState + decisions
    K-->>F: canonicalState + decisions after queue drained
    Note over F: Vergleich - Diff oder Timeout = Gate-Fehler
  end
```

Die Parität gilt zwischen der Basiskomposition und der weiteren Komposition der Referenzanwendung
([`LH-FA-11`](lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen)); ihre Läufe sind der Nachweis
([`LH-FA-22`](lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises)).

### Use-Case: LH-FA-05 — Provisionierung (alle Zielfamilien)
```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant W as Provisioning-Komponente ARC-005
  participant P as Provisionierungs-Port ARC-049
  participant C as Connector ARC-050 bis ARC-054, ARC-074
  participant T as Zielsystem ARC-017
  rect rgb(241,245,255)
    W->>W: Auftrag aus Outbox übernehmen (nach Commit), Mandantenkontext des Auftrags setzen
    W->>P: readState (Vorab-Abgleich vor jeder anlegenden Operation)
    P->>C: readState
    C->>T: Lesen über Abgleichsmerkmal
    W->>P: apply(command, stabile Command-ID)
    P->>C: apply
    C->>T: Operation
    W->>P: readState (Verifikation)
    P->>C: readState
    C->>T: Lesen
    C->>C: Istzustand mit Sollzustand der Abbildung vergleichen
    C-->>W: Ergebnis (Übereinstimmung, Abweichung oder Fehlerklasse)
    alt Istzustand = Sollzustand
      W->>W: VERIFIED
    else Ausgang unbekannt oder Abweichung
      W->>W: RECONCILING
    else temporärer Fehler ohne Zielwirkung
      W->>W: RETRYABLE
    else dauerhafter Fehler oder erschöpfte Versuche
      W->>W: QUARANTINED
    end
  end
```

Das Zielsystem gehört zum Mandanten des Auftrags; Ziele und Abbildungen eines anderen Mandanten sind nicht erreichbar.
Zustände und Übergänge: SPEC-119 Nr. 3; Fehlerklassen und Ursachencodes: SPEC-139. Die manuelle Entscheidung über einen
quarantänierten Auftrag (Wiederaufnahme oder Verwerfen) entscheidet die Policy-Komponente `ARC-006`; sie wird als
Audit-Ereignis erfasst (SPEC-119 Nr. 3, SPEC-123). Vor jedem Verbindungsaufbau prüft das Framework die Bindung des
Betreibers (`ARC-090`, SPEC-357). Ein gefundenes, nicht verwaltetes Objekt übernimmt ein Auftrag nur nach den Regeln
von `ARC-095`; vor dem ersten anlegenden Aufruf hält er den Eigentumsnachweis fest (SPEC-365).

## Security Architecture und Threat Modeling

Assets (A-01 bis A-17), Trust Boundaries (TB-01 bis TB-14) und Datenflüsse (DF-01 bis DF-23) sind in SPEC-112 und
SPEC-115 definiert; diese Sicht führt sie nicht ein, sondern zeigt die Flüsse und nennt je Fluss die Boundary der
Spezifikation. TB-07 ist keine Prozessisolierung (SPEC-112).

### Data Flow Diagram — gemeinsamer fachlicher Datenfluss

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    A["Anwender / Konfigurationsclient"] -->|"DF-01 (TB-01)"| B["ARC-007 Driving Adapter: legt den Mandantenkontext fest"]
    B -->|"DF-02 (TB-02), mit Mandantenkontext"| C["ARC-008 Application Use Case: prüft ARC-071"]
    P["ARC-019 Rule Catalog / Freigabe"] -->|"DF-03 (TB-03)"| E["ARC-018 Business Logic Engine"]
    C -->|"DF-04 (keine Boundary)"| E
    C -->|"DF-05 (TB-04)"| D[("ARC-013 Persistenz: gemeinsame Tabellen, ARC-072 erzwingt tenant_id")]
    C -->|"DF-05 (TB-04)"| AU["ARC-056 Audit-Komponente: Kette des Mandanten"]
    AU -->|"DF-05 (TB-04)"| D
    D -->|"DF-06 (TB-04)"| WK["ARC-007 Worker"]
    WK --> W["ARC-004 Prozess, ARC-005 Provisioning"]
    W --> PT["ARC-049 Provisionierungs-Port"]
    PT --> CN["ARC-050 bis ARC-054, ARC-074 Connector"]
    CN -->|"DF-07 (TB-05)"| T["ARC-017 Zielsystem"]
    OA["ARC-055 OIDC-Adapter"] -->|"DF-17 (TB-10)"| IP["ARC-016 Identity Provider: Discovery, JWKS"]
    C -->|"DF-18 (TB-11)"| PS["ARC-061 Pseudonymisierung"]
    PS -->|"DF-18 (TB-11), Schlüsselsatz des Mandanten"| KM["ARC-062 Schlüsselverwaltung (hinter dem Port)"]
    PS -->|"DF-05 (TB-04)"| D
    C -->|"DF-19 (TB-11), Suchschlüssel"| KM
    BT["Betreiber über die Anwendung"] -->|"DF-20, DF-22 (TB-12)"| OPS["ARC-090 Betreiber-Eingänge"]
    FQ["ARC-099 Führende Quelle"] -->|"DF-21 (TB-13)"| QA["ARC-094 CSV-Adapter"]
    QA --> QL["ARC-093 Lauf der Quelle"]
    C -->|"DF-23 (TB-14)"| PO["ARC-082 Policy-Port: Umsetzung der Policy"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Das Diagramm zeigt **logische** Flüsse; in einer JVM laufen B/C/E im selben Prozess, bei auf Services verteilter
Anwendung kommt TB-06 für Netzwerk- und Brokergrenzen hinzu. Die Mandantengrenze ist keine Trust Boundary des Netzes,
sondern eine Prüfung im Use Case (`ARC-071`) und eine Bedingung in jedem Zugriff der Persistenz (`ARC-072`); sie liegt
innerhalb von TB-04. DF-21 trägt Personendaten, deren Werte das Framework als unvertraut prüft. TB-14 betrifft eine
eigene Umsetzung der Policy, auch außerhalb des Prozesses.

### Data Flow Diagram — Betrieb mit Messaging-Adapter

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    S1["ARC-002 Object-Komponente"] --> RLY2["ARC-057 Outbox-Relay"]
    RLY2 -->|"DF-08 (TB-06), Ereignis mit Mandantenkennung"| M["ARC-014 Broker"]
    S1 --> AU2["ARC-056 Audit-Komponente"]
    M -->|"DF-09 (TB-06)"| S2["Worker (ARC-007): setzt den Mandantenkontext aus dem Ereignis"]
    K["ARC-019 Katalog / Snapshot-Abruf"] -->|"DF-10 (TB-03/TB-06)"| S2
    S2 --> PV2["ARC-005 Provisioning-Komponente"]
    PV2 --> PT2["ARC-049 Provisionierungs-Port"]
    PT2 --> CN2["ARC-050 bis ARC-054, ARC-074 Connector"]
    CN2 -->|"DF-11 (TB-05)"| X["ARC-017 Zielsystem"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

### Security Invariants

Die Invarianten sind keine eigenen Anforderungen der Sicht; die Tabelle ordnet jeder die Komponente und die Festlegung
zu ([`LH-FA-14`](lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[`LH-FA-15`](lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)).

| Invariante | Komponente | Festlegung |
| --- | --- | --- |
| Aktivierung eines Regelpakets nur nach Digest-Prüfung und zwei Unterschriften verschiedener Personen, gebunden an Installation und Mandant; kein früherer Stand wird erneut aktiv | `ARC-025` | SPEC-041, SPEC-044, SPEC-045 |
| Freigaben werden nur gegen einen im Audit erfassten Stand der Freigeberschlüssel geprüft | `ARC-025` | SPEC-336 |
| Verifizierter Principal-Kontext; jeder Zugriff wird im Use Case über den Policy-Port entschieden, außer in den Ausnahmen nach SPEC-382 Nr. 5; sonst wird ohne Erlaubnis und bei nicht auswertbarer Policy verweigert | `ARC-026`, `ARC-082` | SPEC-042, SPEC-126, SPEC-382 |
| Deklarative Regeln ohne Kundencode, unter Budget | `ARC-026` | SPEC-043, SPEC-119 Nr. 4 |
| Connectoren mit minimalen Rechten, Zieldaten unvertraut | `ARC-049` bis `ARC-054`, `ARC-074` | SPEC-119 Nr. 5, SPEC-137, SPEC-141 |
| Audit und Telemetrie getrennt, keine Secrets in Logs, Traces, Decision Traces | `ARC-026`, `ARC-056`, `ARC-058` | SPEC-029, SPEC-123, SPEC-132 |
| Manipulation am Audit-Speicher wird über die Kette und signierte Prüfpunkte erkannt; ein Restore wird als ausgewiesene Lücke von Manipulation unterschieden | `ARC-056` | SPEC-123, SPEC-207, SPEC-222 |
| Replay ohne zusätzliche Berechtigung, authentisierte Service-Identitäten | `ARC-026` | SPEC-053, SPEC-057 |
| Threat-Model-Review bei neuen Flüssen, Rechten, Operatoren oder Boundaries | `ARC-024` | SPEC-040, SPEC-056, SPEC-114 |
| Discovery und JWKS nur vom konfigurierten Issuer, Tokens ohne verifizierten Schlüssel abgewiesen | `ARC-055` | SPEC-091, SPEC-112 |
| Entscheidung über quarantänierte Aufträge nur mit ausdrücklicher Berechtigung, auditiert | `ARC-005`, `ARC-006` | SPEC-119 Nr. 3, SPEC-123, SPEC-126 |
| Eine Sicherheitssperre hebt nur der Security Officer auf, und weder der auslösende Principal noch dieselbe Person noch die gesperrte Identität selbst, auch nicht über eine verantwortete Dienstidentität | `ARC-059`, `ARC-006`, `ARC-089` | SPEC-202 Nr. 8, SPEC-224 Nr. 4 |
| Der Grund der Deaktivierung erreicht kein Zielsystem, kein Log und keine Fehlermeldung | `ARC-059`, `ARC-049`, `ARC-058` | SPEC-225 Nr. 5, SPEC-227 Nr. 2 |
| Der Klartext eines pseudonymisierten Attributs steht nur im Speicher der Operation und im gesiegelten Tresor, nie in Objektzustand, Version, Ereignis, Auftrag, Export, Audit, Log oder Fehlerantwort | `ARC-061`, `ARC-056`, `ARC-058` | SPEC-235 Nr. 5, SPEC-123, SPEC-128 |
| Die Rückführung geschieht nur berechtigt, auf Anforderung mit Freigabe durch einen anderen Principal, mit Identitätsverwaltung eine zweite Person, im Auftrag nur für Attribute der Abbildung, und ist immer auditiert | `ARC-061`, `ARC-006`, `ARC-005` | SPEC-239, SPEC-123, SPEC-348 Nr. 3 |
| Ohne Schlüssel oder Tresor scheitert die Mutation, ohne Klartext-Fallback | `ARC-061`, `ARC-062` | SPEC-236 Nr. 5 |
| Ein Typmodul enthält nur Daten und keine Logik; Typen entstehen nicht zur Laufzeit; ein Framework-Typ wird nur erweitert, nie verändert | `ARC-063`, `ARC-001` | SPEC-253 Nr. 1, Nr. 4 und Nr. 8, SPEC-019 |
| Der Persistenzadapter führt nie DDL aus; die abgeleitete Schemadatei ist ein Artefakt, kein Eingriff in die Datenbank | `ARC-064` | SPEC-256 |
| Aufrufe der Ports tragen den Mandantenkontext, mit den Ausnahmen für Betreiber-Eingänge, Mandantenverwaltung und Installation; fehlt ein verlangter Kontext oder ist er mehrdeutig, wird der Aufruf vor jedem Zugriff abgewiesen | `ARC-071`, `ARC-026` | SPEC-042, SPEC-126, SPEC-300 Nr. 3 |
| Jede Abfrage und Mutation der Persistenz ist auf den Mandanten des Aufrufs beschränkt; ein Objekt eines anderen Mandanten verhält sich wie nicht vorhanden, eine mandantenübergreifende Abfrage oder Relation gibt es nicht | `ARC-072`, `ARC-002` | SPEC-078 |
| Audit-Kette, Prüfpunkte, Signaturschlüssel der Prüfpunkte, Löschprotokoll, Schlüsselsatz und Tresor gehören je einem Mandanten; ein Mandant verändert die Kette eines anderen nicht | `ARC-056`, `ARC-061`, `ARC-062` | SPEC-123, SPEC-222, SPEC-235 Nr. 5 |
| Beim Löschen eines Mandanten werden die Schlüssel der Pseudonymisierung entfernt; der Schlüssel zur Prüfung seiner Prüfpunkte bleibt bis zum Ablauf der Audit-Aufbewahrung seiner Ereignisse erhalten | `ARC-056`, `ARC-062`, `ARC-073` | SPEC-222, SPEC-235 Nr. 5, SPEC-301 |
| Die Berechtigung zur Mandantenverwaltung gibt keinen Zugriff auf Mandantendaten; ein gesperrter Mandant weist alle Aufrufe in ihm ab; jede Verwaltungsoperation ist auditiert | `ARC-073`, `ARC-006`, `ARC-056` | SPEC-123, SPEC-126, SPEC-301 |
| Ein Principal im Mandantenkontext kann nur den eigenen Mandanten sperren, kein anderer Übergang steht ihm offen; die Berechtigung teilt die Policy des Mandanten zu, Deny-by-default | `ARC-073`, `ARC-006`, `ARC-071` | SPEC-301, SPEC-302 |
| Eine Zuweisung entsteht nur über die Zuweisungsschranke; bei Genehmigungskennzeichen nur aus einer genehmigten Anfrage, auch für den Regelkatalog | `ARC-076` | [`LH-FA-39`](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) |
| Eine Zugriffsanfrage entscheidet nur, wer verantwortlich oder Vorgesetzte ist und dem die Policy es ausdrücklich erlaubt, und weder Antragsteller noch Begünstigter, auch nicht über einen anderen Principal derselben Person | `ARC-077`, `ARC-089` | [`LH-FA-39`](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [`LH-FA-24`](lastenheft.md#lh-fa-24--providerneutrale-authentisierung), SPEC-348 |
| Benennung als Prüfender, Verantwortung für eine Rolle, Vorgesetztenverhältnis und Systemrolle allein berechtigen weder zum Handeln noch zum Lesen; ohne Erlaubnis der Policy liest und zieht nur der Antragsteller die eigene Anfrage zurück | `ARC-006`, `ARC-077` bis `ARC-079` | [`LH-FA-06`](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [`LH-FA-39`](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [`LH-FA-42`](lastenheft.md#lh-fa-42--rezertifizierung) |
| Eine Änderung der Rollendefinition wirkt erst nach der Freigabe durch eine zweite Person, deren Identitäten die Rolle weder tragen noch offen angefragt haben | `ARC-075`, `ARC-076`, `ARC-089` | [`LH-FA-38`](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) |
| Gleichzeitige Zuweisungen unverträglicher Rollen umgehen die Prüfung der Funktionstrennung nicht; eine Ausnahme ist befristet und nicht vom Begünstigten genehmigt | `ARC-076`, `ARC-078` | [`LH-FA-40`](lastenheft.md#lh-fa-40--funktionstrennung-sod) |
| Berechtigungsberichte enthalten nur Daten des Mandanten des Aufrufs; Berichte und Prüfende einer Rezertifizierung sehen bei pseudonymisierten Attributen nur Pseudonyme | `ARC-079`, `ARC-080`, `ARC-072`, `ARC-061` | [`LH-FA-42`](lastenheft.md#lh-fa-42--rezertifizierung), [`LH-FA-43`](lastenheft.md#lh-fa-43--berechtigungsberichte) |
| Zum Active Directory nur Verbindungen mit Transportabsicherung; das Framework setzt dort kein Passwort | `ARC-074` | [`LH-RB-16`](lastenheft.md#lh-rb-16--active-directory-zugriff), [`LH-FA-44`](lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel) |
| Welche Identität ein Principal ist, bestimmt allein die Zuordnung des Frameworks; mit eingebundener Identitätsverwaltung verlangen entscheidende Handlungen eine aktive Identität einer Person, ohne sie entfällt das bei Aufträgen, Rückführung und Zielkonfiguration | `ARC-089` | SPEC-346 Nr. 3, SPEC-348 Nr. 2 und Nr. 3 |
| Änderungen zu Gunsten der eigenen Person werden abgewiesen, auch über die Urheber einer Verarbeitung, im Umfang der jeweiligen Umsetzung; Ausnahmen, darunter eine von anderen genehmigte Zuweisung und die Freigabe eines Regelpakets oder einer Zieländerung mit einer zweiten Person, lassen eine Begünstigung zu | `ARC-085`, `ARC-086`, `ARC-076` | [`LH-FA-50`](lastenheft.md#lh-fa-50--berechtigungsmodell), SPEC-309 Nr. 3, SPEC-386, SPEC-402, SPEC-404 Nr. 2 und Nr. 10, SPEC-408 Nr. 10 |
| Ein Prozess wirkt nur mit der abschließenden Befehlsmenge eines freigegebenen Stands und handelt nicht als eigener Principal | `ARC-087`, `ARC-004` | SPEC-005, SPEC-401 |
| Konfiguration und angehaltener Lauf einer führenden Quelle wirken erst mit Freigabe; Beteiligte erhalten keine Werte zu eigenen Gunsten | `ARC-093` | SPEC-356, SPEC-360, SPEC-361 |
| Orte, Gegenstellen und Zugangsdaten legt allein der Betreiber fest; abweichende Gegenstellen erhalten weder Verbindung noch Zugangsdaten | `ARC-090`, `ARC-070` | SPEC-357 |
| Abbildung und Einschalten der Erstübernahme wirken erst mit Freigabe durch einen anderen Principal, mit Identitätsverwaltung eine zweite Person | `ARC-096` | SPEC-408 Nr. 6 |
| Ein nicht verwaltetes Zielobjekt ändert ein Auftrag nur nach Zuordnung, Erstübernahme oder Nachweis der eigenen Anlage | `ARC-095`, `ARC-005` | SPEC-364, SPEC-365 |
| Aus ruhenden Beziehungen folgt nichts Gewährendes, Verbote wirken weiter | `ARC-092` | SPEC-340 |
| Löschungen, Sperrvermerke und Ausnehmungen überstehen einen Restore | `ARC-097` | SPEC-125, SPEC-362 |
| Die Übergaben zum Berechtigungsmodell der Installation stehen in einer eigenen Audit-Kette, die kein Mandant ändert oder liest | `ARC-056` | SPEC-352 |
| Die Referenzanwendung belegt die Funktionen des Frameworks im E2E und ist keine veröffentlichte Library-API | `ARC-069` | SPEC-283, SPEC-187 Nr. 5 |

Risikokatalog: SPEC-113, SPEC-115 und SPEC-156.

### Security-Verifikationsarchitektur

```text
Threat Registry
→ Security Impact Review
→ Fixture Validator
→ Runner je Komposition der Referenzanwendung
→ State/Audit/Outbox/Telemetry Oracles
→ JUnit + JSON Report
→ Release Gate
```

Der JSON-Report ist autoritativ und bindet Commit und Artefakt-Digest; bei fehlendem Runner oder fehlenden Ergebnissen
wird nicht freigegeben. Verträge: SPEC-051 bis SPEC-058. Dazu kommen die Vertragsfälle des Policy-Ports im Testkit
(SPEC-382 Nr. 8), die Szenarien und Messungen der Autorisierung (SPEC-399) und die Nachweise zu Organisation,
Datierung, Dienstidentitäten, Quellen und Bestandsaufnahme (SPEC-344, SPEC-367).

## Maven-Modularisierung, BOM und Release-Architektur

Die Modulmatrix und die Abhängigkeitsrichtung je Artefakt legt SPEC-107 fest; jedes Release veröffentlicht alle
Artefakte, und sein Release-Manifest weist sie aus (SPEC-059).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    BOM["ARC-028 blf-bom: Versionen veröffentlichter BLF-Artefakte"]
    REF["ARC-069 Referenzanwendung (nicht im BOM)"]
    EMB["Basiskomposition: Komposition der Anwendung"]
    DIST["Weitere Komposition: Komposition der Anwendung"]
    CORE["ARC-018 gemeinsamer Engine-Kern"]
    JDBC["ARC-027 blf-persistence-postgresql"] --> API["BLF Ports / API"]
    KAFKA["ARC-027 blf-messaging-kafka"] --> API
    TEMP["ARC-027 blf-process-temporal"] --> API
    PLC["ARC-083 blf-policy (optional)"] --> API
    CORE --> API
    REF -->|"bildet"| EMB
    REF -->|"bildet"| DIST
    EMB --> CORE
    DIST --> CORE
    EMB --> JDBC
    DIST --> JDBC
    DIST --> KAFKA
    DIST --> TEMP
    EMB --> PLC
    DIST --> PLC
    BOM -.-> PLC
    BOM -.-> CORE
    BOM -.-> JDBC
    BOM -.-> KAFKA
    BOM -.-> TEMP
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

**Gestrichelte BOM-Kanten sind ausschließlich Versionsverwaltung, keine Laufzeit- oder transitiven
Modulabhängigkeiten.** Die Dependency-Richtung von Kern und Adaptern ist ausschließlich nach innen gerichtet. Die
Kompositionen stehen oberhalb der Adapter und hängen von ihnen ab; kein Modul des Frameworks hängt von einer Komposition
ab, und keine Komposition steht im BOM. Consumer-Smoke und API-Kompatibilität: SPEC-063, SPEC-064; das BOM steuert nur
BLF-Artefakte (SPEC-060). Der Quell-Adapter `open-iam-source-csv` (`ARC-094`) und die IAM-Module stehen in der
IAM-Matrix und im `open-iam-bom` (SPEC-110).

## Software Supply Chain und Release-Vertrauensgrenze

Der Release-Prozess ist **Build/CI → aufgelöste Dependencies → JAR/POM → SBOM und Release-Manifest →
Vulnerability-/Lizenzbewertung → Provenance/Signaturprüfung → Maven-Publikation**. `TB-08` und `TB-09` (SPEC-115)
begrenzen ihn nach außen. Die Build-Pipeline gehört nicht zur Rule-Engine-Runtime; `ARC-030` bis `ARC-032` sind
Build-/Release-Komponenten und koppeln den BLF-Kern nicht mit Scanner- oder Signatur-Abhängigkeiten.

Das Gate ist fail-closed (SPEC-073). Die Nachbewertung bereits veröffentlichter Releases nach späteren Advisories führt
SPEC-115. Orakel: SPEC-116.

## SOLID und Architecture Fitness Functions

`ARC-033` bis `ARC-036` (§1) werden durch die Regelmatrix SPEC-111, die Modul-Abhängigkeitsregeln SPEC-061 und SPEC-076
sowie die Negativfixtures SPEC-082 geprüft. Statische Metriken ersetzen kein fachliches Designreview. Kundenspezifische
Entscheidungen bleiben im autoritativen Business Logic Catalog; Connectoren bilden keine zweite Regel-Engine.

## E2E-Verifikationsarchitektur

`ARC-037` bis `ARC-040` (§1) bilden die Verifikationskette: einmal definierte Szenarien (`tests/e2e/`), zwei
Harnesses (Basiskomposition, weitere Komposition), ein kanonisches Orakel und das Gate. Verträge: SPEC-083 bis
SPEC-090; E2E-010 prüft die Mandantentrennung zweier Mandanten einer Installation (SPEC-085). Die IAM-Szenarien zu
Identitäten, Quellen, Bestandsaufnahme und Autorisierung laufen in denselben Kompositionen (SPEC-344, SPEC-367,
SPEC-399).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    F["ARC-037 Gemeinsame E2E-Fixtures"] --> E["ARC-038 Harness der Basiskomposition: JVM + DB + lokaler Worker"]
    F --> D["ARC-038 Harness der weiteren Komposition: Services + DB + Broker + Workflow-Engine"]
    E --> O["ARC-039 Normalisierte fachliche Orakel"]
    D --> O
    O --> G["ARC-040 Paritätsvergleich + CI-Gate"]
    X["Kontrolliertes externes Zielsystem"] --> O
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

## Referenzanwendung — ARC-069

Die Referenzanwendung ist Nachweisträger und nicht Teil des Frameworks; dieser Abschnitt zeigt ihre Komposition, die
übrigen Abschnitte zeigen das Framework.

### ARC-069 — Referenzanwendung und Funktionsnachweis

Die Referenzanwendung ist die vom Projekt bereitgestellte Anwendung. Sie bildet in jedem Release die
**Basiskomposition** (alles in einem JVM-Prozess, ohne Broker und Workflow-Server) und die **weitere Komposition** (mit
Broker, Workflow-Engine und mehreren Services, mit der Kubernetes-Testbereitstellung nach
[`LH-RB-01`](lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle)): Sie komponiert Kern, IAM-Module,
Typmodule und die Adapter der Bestückung (SPEC-187); zu ihrer Bestückung gehört ein Migrationsschritt, der ihr Schema
aktuell hält (SPEC-282). In der Verifikationskette ist sie mit beiden Kompositionen der Prüfling (`ARC-038`); beide
durchlaufen dieselben Szenarien in jedem Release, und ein fehlender, nicht ausgeführter oder fehlgeschlagener Lauf
blockiert das Gate (SPEC-089). Welche Funktion des Frameworks durch welches Szenario belegt ist, steht in der Spalte
„Referenzanwendung“ der Rückverfolgbarkeitstabelle (SPEC-280, SPEC-283); das Gate (`ARC-040`) bildet sie im Bericht ab.
Die Referenzanwendung ist ein Nachweis und kein veröffentlichtes Artefakt der Library: Sie steht nicht im BOM und trägt
keine Kompatibilitätszusage; ihre Kompositionen sind keine Module des Frameworks. Das Framework kennt keine Wahl ihrer
Bestückung. Die Szenarien der Mandantentrennung laufen in der Referenzanwendung mit mindestens zwei Mandanten einer
Installation.

Als Identity Provider setzt die Referenzanwendung Keycloak ein: Anmeldung, Mehr-Faktor-Anmeldung und Single Sign-on
liegen dort, die Referenzanwendung nimmt die Tokens über den OIDC-Adapter (`ARC-055`) an, und aus deren Claims kommt
der Mandant. Ein Identitätsclaim ist nicht konfiguriert: Die Zuordnung führt die Referenzanwendung über
`PrincipalLinkPort` (`ARC-089`, SPEC-335). Realm-Rollen sind keine Berechtigungen; über Berechtigungen und die
Systemrolle `security-officer` entscheidet ihre Policy. Der Realm der Anmeldung ist von den Realms getrennt, die der
Keycloak-Connector (`ARC-050`) provisioniert (`ARC-041`). Das Framework bleibt providerneutral. Der Lauf zeigt damit den
Einsatz des Frameworks: Anmeldung außerhalb, Governance und Provisionierung im Framework.

Weiter nutzt sie die ausgelieferte Policy `blf-policy` (`ARC-083`) mit Berechtigungsmodellen aus den Fixtures und
`open-iam-source-csv` (`ARC-094`) mit CSV-Dateien je Mandant. Systemrolle, Schlüssel der Cursor und Bindungen von
Quellen und Zielen kommen aus ihrer Betriebskonfiguration, die kein Principal ihrer Schnittstellen ändert (SPEC-187).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    REF["ARC-069 Referenzanwendung: Basiskomposition aus Kern, IAM-Modulen, Typmodulen, Adaptern der Bestückung"]
    MIG["Migrationsschritt der Referenzanwendung (Bestückung)"]
    KC["ARC-016 Keycloak als Identity Provider (Bestückung)"]
    CFG["Betriebskonfiguration der Referenzanwendung (Bestückung)"]
    CSVF["ARC-099 CSV-Dateien je Mandant (Bestückung)"]
    SZ["ARC-037 Szenarien: E2E, Lebenszyklus-, Pseudonymisierungs-, Governance-, Identitäts-, Autorisierungs- und Connector-E2E"]
    ADP["Weitere Komposition der Referenzanwendung"]
    ARCH["ARC-035 architecture-check über die Komposition"]
    ORA["ARC-039 Orakel und Bericht je Funktion"]
    GATE["ARC-040 E2E-Gate"]
    REF -.->|"Bestückung"| MIG
    REF -->|"nimmt Tokens an (ARC-055)"| KC
    REF -->|"Systemrolle, Schlüssel, Bindungen"| CFG
    REF -->|"liest über ARC-094"| CSVF
    REF -->|"bildet"| ADP
    SZ -->|"läuft in"| REF
    SZ -->|"läuft in"| ADP
    ARCH --> REF
    REF --> ORA
    ADP --> ORA
    ORA --> GATE
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

## 5. Fehlermodelle und Resilienz

| Fehlerquelle | Behandlung | Festlegung |
| --- | --- | --- |
| Mandantenkontext fehlt, ist mehrdeutig oder gehört einem gesperrten Mandanten | Abweisung mit eindeutigem Fehlercode vor jedem Zugriff, keine Mutation, kein Lesen | SPEC-126 |
| Zugriff auf ein Objekt eines anderen Mandanten | Verhalten wie bei einem fehlenden Objekt, kein Hinweis auf dessen Existenz | SPEC-078 |
| Nicht berechtigter Command | Ablehnung vor Versionsprüfung, keine Mutation | SPEC-009, SPEC-126 |
| Konkurrierende Commands | Optimistic Locking, Konflikt statt Last-Write-Wins | SPEC-009 |
| Fehlgeschlagener Commit | Rollback von Mutation, Audit, Outbox und Auftrag | SPEC-026 |
| Zustellung und Wiederanlauf | Mindestens einmal über den Outbox-Relay (`ARC-057`), idempotente Consumer, keine doppelte fachliche Wirkung | SPEC-094, SPEC-087 |
| Fehlender gepinnter Snapshot | Abbruch vor jeder Mutation, kein Wechsel auf die neueste Version | SPEC-027, SPEC-030 |
| Regelveröffentlichung während Auswertung | Atomarer Snapshot, laufende Auswertung behält ihre Version | SPEC-119 Nr. 2 |
| Ressourcenlimit der Regel-Engine | Sicherer Abbruch ohne Teilmutation | SPEC-043, SPEC-047 |
| Dauerhafter Fehler asynchroner Aufträge | Backoff, Quarantäne, manuelle Entscheidung (Wiederaufnahme oder Verwerfen) | SPEC-119 Nr. 1 und Nr. 3 |
| Zielsystem-Fehler | Fehlerklasse, Zustand des Auftrags, Reconciliation, Ergebnis-Audit | SPEC-119 Nr. 3, SPEC-123, SPEC-135, SPEC-139 |
| Begünstigter einer offenen Anfrage tritt aus oder wird gelöscht | Jede offene Anfrage zu ihm endet sofort, in derselben Transaktion, im Zustand „gescheitert“ mit codiertem Grund, auditiert | [`LH-FA-39`](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) |
| Genehmigte Anfrage nicht ausführbar (Begünstigter nicht zuweisbar, Funktionstrennung, Rolle geändert, beantragtes Ende vergangen, Zuweisungsstand geändert) | Anfrage endet im Zustand „gescheitert“ mit codiertem Grund, auditiert, keine Teilwirkung | [`LH-FA-39`](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) |
| Abbruch zwischen Genehmigung und Ausführung | Ausführung genau einmal nachgeholt | [`LH-FA-39`](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [`LH-QA-02`](lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) |
| Konflikt der Funktionstrennung ohne gültige Ausnahme | Anfrage, Genehmigung, Ausführung, direkte Zuweisung oder Bestätigung wird abgewiesen; bestehende Zuweisungen bleiben | [`LH-FA-40`](lastenheft.md#lh-fa-40--funktionstrennung-sod) |
| Ausfall der Zeitsteuerung der Governance | Fällige Übergänge werden nachgeholt, je genau einmal; sie ruhen bei gesperrtem Mandanten | [`LH-FA-41`](lastenheft.md#lh-fa-41--befristete-zuweisungen), [`LH-FA-42`](lastenheft.md#lh-fa-42--rezertifizierung) |
| Active Directory lehnt die Reaktivierung ab (Konto ohne Passwort) | Auftrag endet im dauerhaften Fehler, nie in stillschweigendem Erfolg | [`LH-FA-44`](lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel) |
| Ausfall der Zeitsteuerung des Lebenszyklus | Fällige Übergänge werden beim nächsten Lauf nachgeholt, je genau einmal (Compare-and-Set) | SPEC-226 |
| Schlüsselverwaltung oder Tresor nicht verfügbar | Mutation scheitert fail-closed, kein Klartext-Fallback; im Auftrag temporärer Fehler ohne Zielwirkung | SPEC-236 Nr. 5, SPEC-239 Nr. 2 |
| Verteilte Services und Broker ohne globale ACID-Garantie | Konvergenz durch versionierte Commands und idempotente Consumer | SPEC-034 |
| Konformitätslauf mit Diff oder Zeitüberschreitung | Gate schlägt fehl | SPEC-031, SPEC-036 |
| Policy nicht auswertbar oder Grenze überschritten | Abweisung ohne Zustandsänderung; in der Verarbeitung Wiederholung ohne Versuchszählung | SPEC-382 Nr. 2 und Nr. 7 |
| Änderung wirkt zu eigenen Gunsten | Abweisung und Audit; beim Zurückschreiben bleibt der Wert unbestimmt, ein Prozessschritt endet ohne Wirkung | SPEC-386 Nr. 5 und Nr. 9 |
| Urheber fehlen | Die UnitOfWork bricht eine Transaktion mit einem Eintrag ohne Urheber ab; Entzüge und zeitgesteuerte Übergänge wirken mit dem Kennzeichen „unbekannt“ | SPEC-402 Nr. 5 und Nr. 8 |
| Führende Quelle nicht lesbar oder fehlerhaft | Lauf endet ohne Änderung | SPEC-359 Nr. 5 a) |
| Schutzschwelle einer Quelle überschritten | Lauf angehalten, nichts angewandt, Freigabe durch eine andere Person oder Verfall | SPEC-360 |
| Bindung des Betreibers fehlt oder Gegenstelle weicht ab | Quellenlauf scheitert; Auftrag wartet bzw. endet dauerhaft, ohne Verbindung zur abweichenden Gegenstelle | SPEC-357 Nr. 5 |
| Neuableitung nach einer Zielfreigabe scheitert für einzelne Subjekte | Fehleintrag mit Wiederholung und Quarantäne, andere Subjekte warten nicht, Wiederaufnahme möglich | SPEC-408 Nr. 7 |
| Schlüssel der Principal-Zuordnung nicht verfügbar | Operationen, die ihn brauchen, scheitern fail-closed | SPEC-346 Nr. 2 |
| Ablage der Vermerke nach einem Restore nicht lesbar | Das Framework bedient nichts | SPEC-362 Nr. 6 |
| Zustimmender unter Sicherheitssperre oder neue Vorgesetzte durch ihn | Zustimmung entfällt, die Anfrage ist wieder beantragt | SPEC-310 Nr. 9 |
| Ausfall der Worker für Zuordnung, Quellen und Bestandsaufnahme | Fällige Anforderungen und Ausnehmungen werden nachgeholt, versäumte Zeitpunkte eines Quellenzeitplans führen zu höchstens einem Lauf | SPEC-346 Nr. 5 f), SPEC-359 Nr. 4, SPEC-364 Nr. 6 |
| OTel-Collector nicht erreichbar | Keine Blockade fachlicher Transaktionen (Observability-Port `ARC-058`) | SPEC-132 |

## OIDC- und Keycloak-Integrationsarchitektur

### ARC-041 — Zwei unabhängige Trust Boundaries

Inbound OIDC-Authentisierung
(`Identity Provider → ARC-055 OIDC Adapter → SecurityContext → ARC-089 Zuordnung → ARC-082 Autorisierung`;
der Abruf von Discovery und JWKS ist der Fluss DF-17 über TB-10, SPEC-091) und Outbound Provisionierung
(`BLF-Auftrag/Outbox → ARC-050 Keycloak-Connector → Keycloak Admin API`) sind getrennte Vertrauensgrenzen mit separaten
Credentials, Ports und Verantwortlichkeiten. Die BLF-Engine kennt keine Keycloak-REST- oder Realm-Modelle.

### ARC-042 — Modulgrenzen und Dependency Inversion

`blf-security-oidc` ist das einzeln einzubindende Artefakt des generischen OIDC-Adapters; der Keycloak-Connector ist das
Connector-Artefakt `open-iam-connector-keycloak` (SPEC-110) und gehört nicht in den BLF-BOM. Adapter hängen von
generischen Ports ab, und vom Kern führt keine Kante zum Keycloak-Adapter; die Engine trägt kein Keycloak-SDK als
transitive Pflichtabhängigkeit (SPEC-061, SPEC-137).

### ARC-043 — Provisionierungszustandsmaschine

Die Provisioning-Komponente (`ARC-005`) führt Zustände, Übergänge und persistierte Felder nach SPEC-119 Nr. 3 für alle
Zielfamilien gleichermaßen.

### ARC-044 — Testgrenzen und Parität der Kompositionen

Generische Framework-E2E bleiben von Keycloak und den übrigen Zielfamilien unabhängig. Die IAM-/IGA-E2E der Anwendung
gegen echte Zielinstanzen (SPEC-117, SPEC-151 bis SPEC-154) prüfen jede Komposition der Referenzanwendung, Negativfälle
und Recovery. Reale Secrets erscheinen weder in JUnit-XML noch in JSON-Evidenz.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    KC["ARC-016 Identity Provider (OIDC)"] --> OIDC["ARC-055 OIDC Adapter"]
    OIDC --> APP["ARC-046 Anwendung (Framework eingebettet): ARC-089 Zuordnung, ARC-082 Autorisierung"]
    APP --> BLF["ARC-018 Generische BLF Engine"]
    BLF --> OUT["ARC-005 Outbox + Provisionierungsauftrag"]
    OUT --> PRT["ARC-049 Provisionierungs-Port"]
    PRT --> CON["ARC-050 Keycloak-Connector"]
    CON --> API["ARC-017 Keycloak Admin REST API"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

## Provisionierungsziele — Connector-Familien (ARC-049 bis ARC-054, ARC-074)

Alle Connectoren erfüllen denselben Vertrag am Port `ARC-049` (SPEC-137) und durchlaufen dieselbe Sequenz (§4,
Provisionierung) und dieselbe Zustandsmaschine (`ARC-043`). Je Ziel gibt es einen Connector als Driven Adapter, den
jedes Release liefert und den nur einbindet, wer das Ziel nutzt, nach Zielfamilie gegliedert (Active Directory ist
mit `ARC-074` ein eigenes Ziel neben LDAP; bei Cloud und Infrastruktur sechs Connectoren, je Ziel ein
Connector-Artefakt, `ARC-053` bezeichnet die Familie; ein Artefakt kann mehrere Ausprägungen eines Ziels tragen, etwa
`jdbc:<Produkt>`); das System ist ausschließlich Client des Ziels. Die Familien-Festlegungen stehen in SPEC-142 bis
SPEC-149, die Artefaktkandidaten und Abhängigkeitsregeln in SPEC-150.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    PROV["ARC-005 Provisioning-Komponente"] --> PORT["ARC-049 Provisionierungs-Port"]
    PORT --> KCC["ARC-050 Keycloak-Connector"]
    PORT --> SCIM["ARC-051 SCIM-Connector"]
    PORT --> LDAP["ARC-052 LDAP-Connector"]
    PORT --> CLOUD["ARC-053 Cloud-/Infrastruktur-Connector"]
    PORT --> JDBC["ARC-054 JDBC-Connector"]
    PORT --> AD["ARC-074 Active-Directory-Connector"]
    AD --> T
    KCC --> T["ARC-017 Zielsysteme"]
    SCIM --> T
    LDAP --> T
    CLOUD --> T
    JDBC --> T
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Der Active-Directory-Connector (`ARC-074`) legt Konten deaktiviert an und setzt kein Passwort; Passwort und erstes
Aktivieren übernimmt der Betrieb des Verzeichnisses. Solange das System ein neu angelegtes Konto nicht selbst
deaktiviert hat, verlangt sein Sollzustand weder aktiv noch deaktiviert. Späteres Deaktivieren und Reaktivieren folgt
dem Sollzustand; lehnt das Verzeichnis eine Reaktivierung ab, endet der Auftrag im dauerhaften Fehler.

Die Richtung ist nach innen: Connectoren kennen den Port, der Port kennt keinen Connector; Client-Bibliotheken der Ziele
liegen allein im jeweiligen Connector-Artefakt (SPEC-150). Entscheidungslogik gehört in den Katalog, nicht in einen
Connector (SPEC-137).

## Lebenszyklus der Identität — ARC-059 und ARC-060

Eine Identität hat den Zustand `PLANNED` (Eintritt steht bevor), `ACTIVE`, `DISABLED` (mit Grund der Deaktivierung)
oder `DELETED`. `ARC-059` führt Zustand, Übergänge und die Daten für Eintritt, Rückkehr, Austritt und Wiedereintritt
([`LH-FA-48`](lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt)); `ARC-060` löst die fälligen Übergänge
aus, je Mandant in dessen Kontext. Zustand und Grund bestimmen den Sollzustand der Konten in den Zielen; für `PLANNED`
entsteht weder Konto noch Auftrag, und die Connectoren erhalten nur den Sollzustand, nie Zustand, Grund oder Datum
(SPEC-225). Die Übergänge und ihre Berechtigungen stehen in SPEC-224 Nr. 3, Daten und Zeitzone in SPEC-339, die
Zeitsteuerung in SPEC-226; eine Genehmigung für Übergänge des Lebenszyklus gibt es nicht.

In der Transaktion eines Übergangs melden sich die abhängigen Module über Verträge, ohne dass `open-iam-identity` von
ihnen abhängt: Beim Austritt entzieht `ARC-076` die Zuweisungen, auch noch nicht begonnene, beendet gültige Ausnahmen
und weist danach neue Zuweisungen ab; offene Zugriffsanfragen scheitern (`ARC-077`), auch beim Löschen; Ruheeinträge
entstehen (`ARC-092`), und eine wirksame Verantwortung für Dienstidentitäten fällt weg (`ARC-091`). Bei einer
Sicherheitssperre entfallen Zustimmungen der Identität und ihre offenen Anforderungen der Principal-Zuordnung.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> ACTIVE
    [*] --> PLANNED : Eintrittsdatum künftig
    state "DISABLED mit LEFT" as DLEFT
    state "DISABLED mit TEMPORARY_ABSENCE" as DTEMP
    state "DISABLED mit SECURITY_HOLD" as DHOLD
    PLANNED --> ACTIVE : Eintritt fällig (System)
    PLANNED --> DLEFT : Deaktivieren oder Austritt fällig
    PLANNED --> DHOLD : Deaktivieren
    ACTIVE --> DLEFT : Deaktivieren oder Austritt fällig
    ACTIVE --> DTEMP : Deaktivieren
    ACTIVE --> DHOLD : Deaktivieren
    DTEMP --> DTEMP : Rückkehrdatum setzen, ändern oder entfernen
    DTEMP --> DLEFT : Grund wechseln oder Austritt fällig
    DTEMP --> DHOLD : Grund wechseln
    DHOLD --> DLEFT : Grund wechseln oder Aufheben bei fälligem Austritt (Security Officer)
    DLEFT --> ACTIVE : Reaktivieren, Wiedereintritt (System)
    DTEMP --> ACTIVE : Reaktivieren, Rückkehrdatum (System)
    DHOLD --> ACTIVE : Aufheben (Security Officer)
    DLEFT --> DELETED : Löschfrist abgelaufen (System)
    DELETED --> ACTIVE : Reaktivieren, Wiedereintritt (neue Konten)
  }
```

War eine Identität nie `ACTIVE` und ist ihr Eintritt noch künftig, führt das Reaktivieren oder Aufheben einer Sperre
nach `PLANNED` statt nach `ACTIVE`.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    LSC["ARC-060 Zeitsteuerung"] -->|"fälliger Übergang, Auslöser System"| LCY["ARC-059 Lebenszyklus der Identität"]
    CMD["ARC-007 Driving Adapter: Befehl eines Principals"] --> LCY
    RUN["ARC-093 Lauf einer führenden Quelle"] -->|"Daten, Austritt"| LCY
    LCY -->|"Verträge in derselben Transaktion"| PART["ARC-076, ARC-077, ARC-091, ARC-092"]
    LCY -->|"Zustand und Grund"| PROV["ARC-005 Provisioning-Komponente: Sollzustand aus Zustand und Grund"]
    LCY -->|"Datensatz, Audit, Outbox in einer Transaktion"| D[("ARC-013 Persistenz")]
    PROV -->|"Aufträge je Ziel in derselben Transaktion; ältere Aufträge des Paars sind überholt; nach DELETED anlegend"| D
    LCY --> AUD["ARC-056 Audit-Komponente"]
    D --> RLY["ARC-057 Outbox-Relay"]
    RLY --> SUB["Empfänger von IdentityLifecycleChanged.v1"]
    D -->|"wartender Auftrag"| PROV
    PROV --> PORT["ARC-049 Provisionierungs-Port: nur Sollzustand"]
    PORT --> CON["ARC-050 bis ARC-054, ARC-074 Connector"]
    CON --> T["ARC-017 Zielsystem"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

## Governance — ARC-075 bis ARC-081

Die Governance ist je Mandant geführt und liegt in zwei IAM-Modulen: `open-iam-access` hält, was eine Zuweisung gültig
macht (Rollenkatalog, Zuweisungen, Schranke), `open-iam-governance` die Verfahren darum (Anfragen, Ausnahmen,
Rezertifizierung, Berichte). `open-iam-governance` hängt von `open-iam-access` ab, nie umgekehrt. Die Übergänge, ihre
Berechtigungen und Grenzwerte stehen in der Spezifikation; die Sicht zeigt nur, wo sie stecken.

- a) **Rollenkatalog (`ARC-075`).** Eine Rolle ist ein Objekt eines Framework-Typs in genau einem Mandanten. Jede
  Änderung der Rollendefinition, vom Anlegen bis zum Löschen, ist bis zur Freigabe durch eine zweite Person ein
  offener Vorschlag, höchstens einer je Rolle; erst die Freigabe ändert die Rolle und löst die Neuberechnung des
  Sollzustands aus. Nicht freigeben kann, wessen Person die Rolle trägt oder offen angefragt hat, und niemand benennt
  sich selbst als verantwortlich (`ARC-089`). Das Audit nennt Kennungen, Berechtigungsnamen und Kennzeichen, keine
  Namen und Beschreibungen. Eine Änderung braucht zwei Personen mit Identität, das Anlegen eine dritte als
  verantwortliche; welche Principals das sind und wie ihre Berechtigungen entstehen, liegt bei der Anwendung (SPEC-308
  Nr. 8). Rollen und Zuweisungen sind über die allgemeine Objekt- und Relationsverwaltung (`ARC-002`) nicht schreibbar,
  nur über diese Use Cases.
- b) **Zuweisungsschranke (`ARC-076`).** Jede Zuweisung entsteht auf diesem einen Weg, gleich ob aus einer genehmigten
  Anfrage, direkt, aus einem Prozess des Regelkatalogs (`ARC-087`) oder als Verlängerung. Die Schranke prüft in der
  Transaktion des Schreibens Genehmigungskennzeichen, Höchstdauer, Zustand und Art der Identität und Funktionstrennung
  mit gültigen Ausnahmen; sie weist eine direkte Zuweisung an die eigene Person und eine Zuweisung an auslösende
  Personen einer Verarbeitung ab (SPEC-309 Nr. 3). Zuweisungen derselben Identität werden dabei gegeneinander
  serialisiert. Die Sollzustandsberechnung (`ARC-005`) liest nur wirksame Zuweisungen.
- c) **Anfragen (`ARC-077`).** Eine Anfrage hat sieben Zustände (Diagramm); je nach Rolle entscheiden ihre
  Verantwortlichen, die Vorgesetzte des Begünstigten (`ARC-091`) oder beide, jeweils mit ausdrücklicher Erlaubnis der
  Policy (`ARC-006`) und nach der Vier-Augen-Regel über Identität und Person aus der Zuordnung (`ARC-089`).
  Verantwortliche und Vorgesetzte lesen Anfragen nur mit dieser Erlaubnis, der Antragsteller seine eigene ohne weitere.
  Unter den Bedingungen von SPEC-310 Nr. 9 entfällt eine Zustimmung wieder. Genehmigung und Ausführung sind getrennte
  Schritte; die Ausführung wird nach einem Abbruch genau einmal nachgeholt, und ein vorübergehender technischer Fehler
  oder die Sperre des Mandanten lassen die Anfrage nicht scheitern.
- d) **Funktionstrennung (`ARC-078`).** Die Regeln gehören zum Regelkatalog (`ARC-019`) und werden wie Regelpakete
  freigegeben (`ARC-025`). Ausnahmen sind befristet, vom Security Officer mit Erlaubnis der Policy genehmigt und nicht
  vom Begünstigten; wer die Ausnahme genehmigt, genehmigt nicht die zugehörige Anfrage. Eine neue Regel meldet Konflikte
  und entzieht nichts.
- e) **Rezertifizierung und Berichte (`ARC-079`, `ARC-080`).** Die Kampagne entzieht über `ARC-076`; ohne ausdrückliche
  Festlegung der Kampagne eskaliert das Fristende nur. Eine Kampagne entsteht nur, wenn die Policy (`ARC-006`) jedem
  benannten Prüfenden das Entscheiden erlaubt und niemand sich selbst benennt. Prüfende und der Security Officer
  entscheiden und lesen nur mit ausdrücklicher Erlaubnis der Policy. Der Bericht liest den aktuellen Stand und löst
  keine Rückführung aus.
- f) **Zeitsteuerung (`ARC-081`).** Ein Worker je Modul führt die zeitgesteuerten Übergänge als Auslöser System aus,
  nach dem Muster von `ARC-060`.

Der Security Officer ist eine feste Systemrolle `security-officer` außerhalb des Rollenkatalogs; wer sie wem zuteilt,
entscheidet die Anwendung, und das Framework erfährt es über den Port `SystemRoleProvider` (`ARC-082`). Die Rolle
allein berechtigt zu nichts, die Policy (`ARC-006`) teilt ihm jede Berechtigung ausdrücklich zu. Er verantwortet je
Mandant, wer Regelpakete freigeben darf (`ARC-025`), und die Policy der Keycloak-Anbindung (`ARC-050`). Zum Ändern
beider hat das Framework keinen Anwendungsfall; Weg und Zugriffsprüfung liegen bei der Anwendung. Eine geänderte Liste
der Freigeberschlüssel erfasst `ARC-025` beim Übernehmen im Audit; ohne Erfassung gilt sie nicht. Er ist nicht der
Security Owner des Projekts. Eine Genehmigung ist keine Aufgabe der Prozessausführung (`ARC-004`) und keines externen
Workflow-Systems.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    DRV["ARC-007 Driving Adapter: Befehl eines Principals"] --> REQ["ARC-077 Zugriffsanfragen"]
    DRV --> ROL["ARC-075 Rollenkatalog: Änderung mit Freigabe"]
    DRV --> SOD["ARC-078 Funktionstrennung: Ausnahmen"]
    DRV --> REC["ARC-079 Rezertifizierung"]
    DRV --> REP["ARC-080 Berechtigungsberichte"]
    DRV -->|"direkt, soweit zulässig"| GATE["ARC-076 Zuweisungsschranke"]
    SCH["ARC-081 Zeitsteuerung"] --> GATE
    ORGA["ARC-091 Vorgesetzte"] --> REQ
    PCMD["ARC-087 Prozessbefehle"] --> GATE
    PCMD --> REQ
    SCH --> REQ
    SCH --> REC
    REQ -->|"nach der Genehmigung"| GATE
    REC -->|"Entzug"| GATE
    SOD -->|"gültige Ausnahme"| GATE
    CAT["ARC-019 Regelkatalog: Funktionstrennungsregeln"] --> GATE
    ROL --> GATE
    GATE --> OBJ["ARC-002 Object-Komponente: Zuweisung, Audit, Outbox in einer Transaktion"]
    OBJ --> PROV["ARC-005 Provisioning-Komponente: Sollzustand"]
    PROV --> PORT["ARC-049 Provisionierungs-Port"]
    REP -->|"liest"| DB[("ARC-013 Persistenz")]
    OBJ --> DB
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    state "zurückgezogen" as zurueckgezogen
    state "ausgeführt" as ausgefuehrt
    [*] --> beantragt
    beantragt --> genehmigt : Genehmigung (ein oder zwei Personen)
    genehmigt --> beantragt : Entfall einer Zustimmung (System)
    beantragt --> abgelehnt : Ablehnung mit Begründung
    beantragt --> zurueckgezogen : Antragsteller
    beantragt --> verfallen : Antragsfrist (System)
    genehmigt --> ausgefuehrt : Zuweisung bzw. Entzug gespeichert
    genehmigt --> gescheitert : nicht ausführbar, Austritt oder Löschen (codierter Grund)
    beantragt --> gescheitert : Austritt oder Löschen (codierter Grund)
  }
```

### Use-Case: LH-FA-39 — Zugriffsanfrage

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant P as Antragsteller
  participant A as Genehmigender
  participant R as ARC-077 Zugriffsanfragen
  participant G as ARC-076 Zuweisungsschranke
  participant W as ARC-005 Provisioning
  participant U as ARC-056 Audit
  rect rgb(241,245,255)
    P->>R: Antrag (Begünstigter, Rolle, Art, Begründung, Gültigkeit)
    R->>G: Funktionstrennung prüfen
    R->>U: Ereignis Antrag ohne Begründungstext
    A->>R: Genehmigung
    R->>R: Erlaubnis und Vier-Augen-Regel (keine Person von Antragsteller oder Begünstigtem)
    R->>G: Funktionstrennung prüfen
    R->>U: Ereignis Genehmigung
    R->>G: Ausführung
    alt Schranke lässt zu
      G->>W: Zuweisung und Provisionierungsaufträge in einer Transaktion
      G-->>R: ausgeführt
    else nicht ausführbar
      G-->>R: gescheitert, codierter Grund
    end
    R->>U: Ereignis Ausführung bzw. Scheitern
  end
```

## Autorisierung — ARC-082 bis ARC-088

Die eigene Autorisierung folgt [`LH-FA-50`](lastenheft.md#lh-fa-50--berechtigungsmodell) und
[`LH-FA-51`](lastenheft.md#lh-fa-51--berechtigungsabfragen). Die Sicht zeigt, wer wen fragt; Regeln, Aktionen,
Grenzen und Fehlercodes stehen in SPEC-382 bis SPEC-404.

- a) **Schritt und Port (`ARC-082`).** Jeder Use Case, der den Zugriff eines Principals prüft, geht durch den
  Autorisierungsschritt: Mandant, Identität (`ARC-089`) und ihr Zustand, Systemrolle, dann der `PolicyPort` mit der
  Lesesicht der Operation. Außer ihm und den Abfragen ruft niemand den Port. Die Bedingungen des Frameworks
  (Vier-Augen-Regeln, Zuweisungsschranke, Rechtegrenze, Mandantentrennung) gelten auch neben einer Erlaubnis. Worker,
  Zeitsteuerung, Prozesse und Neuberechnung handeln in einem Systemkontext, den allein das Framework erzeugt; welche
  Wege ohne Frage an den Port wirken, legt SPEC-382 Nr. 5 fest. Die Mandantenverwaltung fragt die Policy der
  Installation, das Sperren des eigenen Mandanten die Policy des Mandanten (SPEC-301 Nr. 3).
- b) **Ausgelieferte Policy (`ARC-083`).** `blf-policy` läuft im Prozess, ist kein Dienst und hat keinen eigenen
  Datenbestand: Sie liest über `PolicyDataSource` aus der Datenhaltung der Installation, und eine Änderung wirkt ohne
  verzögernden Zwischenspeicher. Das Berechtigungsmodell ist ein Regelpaket (`ARC-019`) mit Prüffällen, je Mandant und
  für die Installation, freigegeben und geordnet wie andere Regelpakete (`ARC-025`). Eine eigene Umsetzung kann sie
  hinter dem Port ersetzen; ohne angebundene Umsetzung startet das Framework nicht.
- c) **Berechtigungsabfragen (`ARC-084`).** `PolicyQueryPort` wertet wie die Einzelentscheidung aus und simuliert
  Modellstände, ohne sie wirksam zu machen; er gilt für die ausgelieferte Policy.
- d) **Eigene Vorteile (`ARC-085`).** In der Transaktion einer Änderung vergleicht das Framework vorher und nachher für
  die Handelnden: bei Rechten über `RightsChangeGuard` (ausgelieferte Policy), bei Konten und Zuordnungen in Zielen über
  `DerivedEffectGuard`, mit vorab im Speicher bestimmten berechneten Werten (`CalculatedValuePreview`). Ein Rechtezähler
  je Mandant im Grundschema serialisiert solche Änderungen und die Aktivierung. Mit einer eigenen Umsetzung entfällt die
  Prüfung der Rechte; was dann gilt, steht in SPEC-386 und SPEC-404.
  Nicht jede Begünstigung wird abgewiesen: Wer ein Regelpaket oder eine Zieländerung mit einer zweiten Person freigibt,
  kann sich darin begünstigen, und beide stehen dafür ein ([`LH-FA-50`](lastenheft.md#lh-fa-50--berechtigungsmodell);
  SPEC-404 Nr. 2 und Nr. 10, SPEC-408 Nr. 10). Zieländerungen prüft das Framework gar nicht auf eigene Vorteile; weitere
  Ausnahmen, etwa für eine von anderen genehmigte Zuweisung, stehen in SPEC-402 Nr. 9.
- e) **Urheber (`ARC-086`).** Jeder Outbox-Eintrag, Auftrag und jede Prozessinstanz führt, wer die Wirkung ausgelöst
  hat; die Verarbeitung gibt die Urheber weiter, und die UnitOfWork nimmt keinen Eintrag ohne sie an. Prüfungen gegen
  Selbstbegünstigung greifen damit auch hinter asynchronen Schritten. Veröffentlichte Ereignisse
  tragen die Urheber nicht.
- f) **Befehle eines Prozesses (`ARC-087`).** Ein Prozess wirkt nur über die abschließende Befehlsmenge; die Activity
  erhält `ProcessCommands` für die Dauer ihres Schritts. Die Handler stellen Object-Komponente, `open-iam-access` und
  `open-iam-governance`; der Kern kennt von IAM nur Befehlsnamen und Feldwerte. Während einer Activity weisen die
  Driving Ports ändernde Aufrufe aus ihrem Ausführungskontext ab.
- g) **Unbestimmte Werte (`ARC-088`).** Wirkt eine Neuberechnung zu Gunsten eines Urhebers, bleibt der Wert unbestimmt;
  aus ihm folgt keine Erlaubnis. Über `UndeterminedValuePort` bestätigt ihn eine unbeteiligte Person nach einer
  Vorschau.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    DRV["ARC-007 Driving Adapter"] --> UC["ARC-008 Use Case"]
    UC --> STEP["ARC-082 Autorisierungsschritt"]
    STEP --> PI["ARC-089 Zuordnung: Identität und Person"]
    STEP --> SR["SystemRoleProvider"]
    STEP --> PORT["ARC-082 PolicyPort"]
    POL["ARC-083 blf-policy oder eigene Umsetzung"] -->|"implementiert"| PORT
    POL -->|"liest über PolicyDataSource"| DB[("ARC-013 Persistenz")]
    QRY["ARC-084 Berechtigungsabfragen"] --> POL
    UC --> GUARD["ARC-085 Prüfung auf eigene Vorteile mit Rechtezähler"]
    UC --> UOW["UnitOfWork: Mutation, Audit, Outbox, Aufträge mit Urhebern ARC-086"]
    UOW --> DB
    UOW --> WK["Verarbeitung: ARC-003 Neuberechnung, ARC-004 Prozess"]
    WK -->|"Befehle über ARC-087"| UC
    WK --> GUARD
    GUARD -->|"zu Gunsten beim Zurückschreiben"| UND["ARC-088 unbestimmter Wert, Bestätigen"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

## Identitäten — ARC-089 bis ARC-092

- a) **Zuordnung der Principals (`ARC-089`).** Welche Identität ein Principal ist, bestimmt allein die Zuordnung des
  Frameworks ([`LH-FA-24`](lastenheft.md#lh-fa-24--providerneutrale-authentisierung)); sie wird bei jedem Aufruf vor
  der Berechtigung bestimmt, und eine Angabe des Driving Adapters, die abweicht, wird abgewiesen. Ein neuer Mandant ist
  im Startzustand, in dem ein berechtigter Principal direkt zuordnet; sobald zwei Personen eine Zuordnung haben oder
  hatten, braucht jede Änderung die Zustimmung einer zweiten Person. Nach dem Löschen einer Identität hält die Zuordnung
  den Principal nur noch als Suchschlüssel, den der Port `LookupKeyProvider` bildet. Der Vertrag `PrincipalIdentity`
  liefert allen Modulen Identität, Person und den Vergleich „dieselbe Person“ für entscheidende Handlungen (SPEC-348).
- b) **Betreiber-Eingänge (`ARC-090`).** Das Wiederöffnen des Startzustands (`PrincipalBootstrapPort`), die Bindungen
  von Quellen und Zielen (`OperatorBindingPort`) und die Freigeber-Schlüssel erreichen das Framework über die
  Anwendung. Die beiden Ports nehmen keinen Sicherheitskontext; kein Principal und keine Konfiguration eines Mandanten
  öffnet den Startzustand oder ändert Bindungen (SPEC-347, SPEC-357). Bei den Freigeber-Schlüsseln prüft das Framework
  nicht, wer sie übergeben darf; im Mandanten verantwortet sie der Security Officer, Weg und Zugriffsprüfung liegen bei
  der Anwendung (SPEC-336, SPEC-202 Nr. 12).
- c) **Organisation und Dienstidentitäten (`ARC-091`).** Einheiten bilden Bäume; Zugehörigkeit und Vorgesetzte sind
  verwaltete Relationen. Eine Identität ist Person oder Dienstidentität, die Dienstidentität mit verantwortlicher
  Person; fällt sie weg, entstehen Ereignis und Eintrag, und neue Zuweisungen scheitern bis zur Benennung. Die
  Vorgesetzte dient der Genehmigung (`ARC-077`)
  ([`LH-FA-47`](lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte),
  [`LH-FA-49`](lastenheft.md#lh-fa-49--nicht-menschliche-identitäten)).
- d) **Ruhende Beziehungen (`ARC-092`).** Beim Austritt ruhen Beziehungen und Stellungen einer Identität, bis eine
  andere Person sie bestätigt ([`LH-FA-32`](lastenheft.md#lh-fa-32--lebenszyklus-der-identität)). Die Auswertung
  erfährt die ruhenden Relationen über `RestrictedRelationSource`, läuft mit und ohne sie und liefert bei Abweichung
  einen unbestimmten Wert; Berechtigungsmodell und Zielabbildungen leiten daraus nichts Gewährendes ab (SPEC-340).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant A as Anfordernder
  participant B as Zustimmender
  participant P as ARC-089 Principal-Zuordnung
  participant Y as ARC-082 Autorisierungsschritt
  participant D as Persistenz
  participant U as ARC-056 Audit
  rect rgb(241,245,255)
    A->>P: Änderung der Zuordnung anfordern
    P->>Y: Berechtigung prüfen
    P->>D: Anforderung speichern
    P->>U: Ereignis der Anforderung
    B->>P: Zustimmung
    P->>Y: Berechtigung prüfen
    P->>P: zweite Person, keine betroffene Identität
    P->>D: alle Einträge anwenden
    P->>U: Ereignis je Eintrag
  end
```

## Führende Quellen — ARC-093 und ARC-094

Eine führende Quelle liefert Identitäten eines Mandanten
([`LH-FA-45`](lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)). `ARC-093` besitzt den Port
`IdentitySource`; `ARC-094` setzt ihn für CSV-Dateien um, weitere Quellen sind eigene Adapter.

- a) Eine Konfiguration nennt für Ort und Zugang nur eine Bindung des Betreibers (`ARC-090`); sie trägt die
  deklarative Abbildung, die Schutzschwellen, den Zeitplan und das Verhalten beim Verschwinden und wirkt erst mit der
  Freigabe durch eine zweite Person (SPEC-356).
- b) Ein Lauf, angefordert oder zeitgesteuert (`ARC-098`), liest die Quelle als Ganzes, bildet den Plan und prüft vor
  der ersten Änderung die Schutzschwellen. Er wendet an oder hält an; den angehaltenen Lauf gibt eine andere Person
  frei, oder er verfällt.
- c) Angewandt wird je Identität in eigener Transaktion über die Use Cases (`ARC-002`, `ARC-059`, `ARC-091`); der Lauf
  wirkt kraft der freigegebenen Konfiguration, ohne Erlaubnis je Änderung. Werte zu Gunsten Beteiligter hält er zurück.
- d) Verknüpfte, geführte Attribute ändert sonst niemand (`MutationGuard`). Entknüpfte und gelöschte Identitäten
  hinterlassen Sperren, die außerhalb der wiederherzustellenden Datenhaltung mitgeführt werden (`ARC-097`).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant V as Vorschlagender
  participant F as Freigebender
  participant S as ARC-093 Führende Quellen
  participant Q as ARC-094 Adapter
  participant C as Use Cases (ARC-002, ARC-059, ARC-091)
  participant U as ARC-056 Audit
  rect rgb(241,245,255)
    V->>S: Konfiguration vorschlagen
    F->>S: freigeben (zweite Person)
    S->>Q: Quelle als Ganzes lesen
    Q-->>S: Datensätze
    S->>S: Plan bilden und Schutzschwellen prüfen
    alt Schwelle erreicht
      S->>U: Lauf angehalten
      F->>S: Lauf freigeben, sonst verfällt er
    end
    S->>C: je Identität anwenden, Werte für Beteiligte zurückhalten
    C->>U: Ereignisse mit der Quelle als Herkunft
  end
```

## Bestandsaufnahme und Zielkonfiguration — ARC-095 und ARC-096

- a) **Bestandsaufnahme (`ARC-095`).** Sie liest die Konten eines Ziels allein über `listAccounts` (`ARC-049`), stuft
  sie ein und hält nur den jüngsten Bericht. Zuordnen bestätigt genau die in der Vorschau gezeigten Änderungen,
  Ausnehmen verhindert die Übernahme; beides sind entscheidende Handlungen
  ([`LH-FA-46`](lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten)).
- b) **Erstübernahme und Eigentum.** Ein gefundenes, nicht verwaltetes Objekt übernimmt ein Auftrag nur bei bestätigter
  Zuordnung, eingeschalteter Automatik oder Nachweis der eigenen Anlage. Die Attribute des Abgleichsmerkmals sind über
  `MutationGuard` und `MatchAttributeDirectory` geschützt (SPEC-365).
- c) **Zielkonfiguration (`ARC-096`).** Abbildung mit Geltungsbereich und Positivliste und das Einschalten der
  Erstübernahme werden vorgelegt und erst mit der Freigabe durch eine zweite Person wirksam, ohne Identitätsverwaltung
  durch einen anderen Principal; das Ausschalten wirkt sofort
  ([`LH-FA-05`](lastenheft.md#lh-fa-05--provisionierung)). Ein Ziel ohne freigegebene Abbildung erhält keine Aufträge.
  Die Freigabe legt eine Neuableitung an, die den Sollzustand aller betroffenen Identitäten in Gruppen nachzieht
  (SPEC-408).
- d) **Übrige Connector-Konfiguration.** Sie und die Bindungen legt allein der Betreiber fest (`ARC-090`, SPEC-404
  Nr. 10).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant V as Vorlegender
  participant F as Freigebender
  participant T as ARC-096 Zielkonfiguration
  participant N as Neuableitung (Worker)
  participant P as ARC-005 Provisioning
  participant U as ARC-056 Audit
  rect rgb(241,245,255)
    V->>T: Abbildung oder Erstübernahme vorlegen
    T->>U: Ereignis Vorlage
    F->>T: freigeben (zweite Person)
    T->>T: neuen Stand wirksam machen, Neuableitung anlegen
    T->>U: Ereignis Freigabe
    N->>P: Sollzustand je betroffenem Subjekt ableiten
    P->>P: Auftrag je Abweichung
  end
```

## Dauerhafte Vermerke und Restore — ARC-097

Löschprotokoll (`DeletionLogArchive`) und dauerhafte Vermerke (`DurableMarkArchive`: Sperrvermerke und Sperren,
Zurückhaltungen, Ausnehmungen) schreibt das Framework nach dem Commit an einen Ablageort außerhalb der
wiederherzustellenden Datenhaltung (`ARC-100`), mindestens einmal und idempotent; was noch aussteht, steht ab der
Transaktion der Änderung in der Datenhaltung. Die Einträge tragen keine Attributwerte (SPEC-125, SPEC-362). Nach einem
Restore wirken die Schritte vor der Annahme von Schreibzugriffen in dieser Reihenfolge (SPEC-222 Nr. 5, SPEC-362 Nr. 6,
SPEC-366 Nr. 8):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    R1["Datenhaltung wiederhergestellt"] --> R2["ARC-056 Restore je Mandant im Audit erfassen, neuer Prüfpunkt"]
    R2 --> R3["Löschprotokoll anwenden (ARC-097)"]
    R3 --> R4["offene Anforderungen der Zuordnung entfallen, Öffnungen schließen (ARC-089)"]
    R4 --> R5["dauerhafte Vermerke anwenden (ARC-097)"]
    R5 --> R6["Läufe, offene Zuordnungen, Zieländerungen und Bindungen verwerfen, Erstübernahme aus"]
    R6 --> R7["Prüfoperation je Mandant, danach Kette der Installation"]
    R7 --> R8["Annahme von Anfragen, Bindungen erst nach erneuter Übergabe (ARC-090)"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Ist die Ablage nicht lesbar, bedient das Framework nichts (fail-closed). Aktivierende und löschende Übergänge des
Lebenszyklus führt `ARC-060` erst nach einem Aufschub aus (SPEC-226 Nr. 6).

## Pseudonymisierung — ARC-061 und ARC-062

Die Deklaration am Typ (`ARC-063`, auch in einer Erweiterung) legt fest, ob ein Textattribut pseudonymisiert wird
(stabil oder rückführbar); `ARC-061` ersetzt den Klartext in der Transaktion der Mutation durch eine Form und ruft dafür
die Schlüsselverwaltung (`ARC-062`, hinter dem Port `PseudonymKeyProvider`) und, bei rückführbaren Pseudonymen, den
Tresor in derselben Datenhaltung auf, jeweils mit dem Schlüsselsatz und dem Tresor des Mandanten des Aufrufs. Die
Schlüssel verlassen `ARC-062` nicht; Verfahren, Formen und Parameter stehen in
SPEC-235 bis SPEC-237, die Grenzen für Regeln und Abfragen in SPEC-238. Die Komponente gehört zum generischen Kern und
kennt keine IAM-Module (SPEC-107).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    V["ARC-008 Use Case: Schema-Validierung am Klartext"] -->|"pseudonymize"| PSY["ARC-061 Pseudonymisierung"]
    PSY -->|"MAC, Siegelung, Zufall"| KMS["ARC-062 Schlüsselverwaltung (hinter dem Port)"]
    PSY -->|"Tresoreintrag (rückführbar)"| D[("ARC-013 Persistenz: Objektzustand und Tresor")]
    PSY --> E["ARC-018 Business Logic Engine: Regeln auf dem Zustand mit Formen"]
    E -->|"Objekt, Audit, Outbox, Aufträge nur mit Formen"| D
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Die Rückführung auf Anforderung braucht zwei verschiedene Principals, mit Identitätsverwaltung zwei Personen
(`ARC-089`); den Vergleich führt das Framework über `PrincipalIdentity`, nicht die Policy. Im Pfad des Auftrags löst die
Provisioning-Komponente die Attribute der Abbildung im Speicher des Versuchs auf, der Connector erhält nur den Klartext
des Aufrufs und hat weder Schlüssel noch Tresor (SPEC-239).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant A as Principal A (Anfordernder)
  participant B as Principal B (Freigeber)
  participant R as ARC-061 Pseudonymisierung
  participant Y as ARC-006 Policy
  participant U as ARC-056 Audit
  participant K as ARC-062 Schlüsselverwaltung
  rect rgb(241,245,255)
    A->>R: Rückführung anfordern (Objekt, Attribute, Zweck)
    R->>Y: Berechtigung request und Lesen
    R->>U: Ereignis REQUESTED
    B->>R: Freigabe
    R->>Y: Berechtigung approve
    R->>R: Vier-Augen-Vergleich durch das Framework
    R->>U: Ereignis APPROVED
    A->>R: Ausführung innerhalb der Frist
    R->>K: Tresoreintrag öffnen
    R->>U: Ereignis EXECUTED ohne Klartext
    R-->>A: Klartext genau einmal
  end
```

## Mandantenfähigkeit — ARC-071 bis ARC-073

Eine Installation hält mehrere Mandanten in einer gemeinsamen Datenbank; ein Mandant ist ein Datenraum darin
([`LH-FA-36`](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)). Objekte, Relationen, Ereignisse,
Aufträge, Audit, Löschprotokoll, Pseudonym-Tresor, Regelpakete mit Berechtigungsmodell und die Datensätze der
IAM-Module gehören genau einem Mandanten; die Typen sind für alle Mandanten einer Installation dieselben, und allein
die Mandantensätze und die Datensätze der Installation (Audit, Freigeber-Schlüssel, Modell) gehören keinem (SPEC-300
Nr. 4). Die Sicht zeigt, wo der Mandant in der Struktur steckt:

- a) **Mandantenkontext (`ARC-071`).** Ein Aufruf eines Driving Ports trägt den Mandanten als Eingabe und im
  Sicherheitskontext (`ARC-026`); Driven Ports erhalten ihn mit. Ausgenommen sind die Mandantenverwaltung (Kontext
  ohne Mandant, außer beim Sperren des eigenen Mandanten), Operationen der Installation und die Betreiber-Eingänge,
  die den Mandanten ohne Sicherheitskontext als Parameter tragen (SPEC-300 Nr. 3 f)). Woher der Driving Adapter ihn
  nimmt (Token-Claim, Pfad, Header, Auftrag), entscheidet der Adapter; der OIDC-Adapter (`ARC-055`) kann einen
  konfigurierbaren Claim lesen. Worker und Consumer setzen den Kontext aus dem Auftrag oder dem Ereignis. Der Use Case
  prüft ihn vor jedem Zugriff; fehlt er, ist er mehrdeutig oder gehört er einem gesperrten Mandanten, endet der Aufruf
  mit einem eindeutigen Fehlercode.
- b) **Isolation im Persistenzadapter (`ARC-072`).** Der Adapter beschränkt jede Abfrage und jede Mutation auf den
  Mandanten des Aufrufs. Die abgeleitete Schemadatei (`ARC-064`) führt an jeder mandantengebundenen Tabelle die Spalte
  `tenant_id`;
  Primärschlüssel und Indizes berücksichtigen sie, Eindeutigkeitsindizes gelten je Mandant. Objektkennungen bleiben
  global eindeutig. Ein Objekt eines anderen Mandanten verhält sich wie nicht vorhanden; eine mandantenübergreifende
  Abfrage, Auswertung oder Relation und das Verschieben eines Objekts zwischen Mandanten gibt es nicht. Die Fixtures der
  Port-Contracts (`ARC-034`) prüfen das für jeden Adapter.
- c) **Audit und Schlüssel je Mandant.** Die Audit-Komponente (`ARC-056`) führt eine Kette je Mandant; die Kettenwurzel
  folgt aus der Mandantenkennung, Prüfpunkte, Restore-Erfassung und Löschprotokoll sind je Mandant, und Appends
  serialisieren nur je Mandant. Die Pseudonymisierung (`ARC-061`) nutzt je Mandant einen Schlüsselsatz (MAC, VAULT) der
  Schlüsselverwaltung (`ARC-062`) und einen Tresor; dasselbe Klartext-Pseudonym unterscheidet sich zwischen Mandanten.
  Auch der Schlüssel, der die Prüfpunkte der Kette signiert, und der Verifikationsschlüssel gehören genau einem
  Mandanten; ihre Haltung liegt außerhalb der Audit-Datenhaltung, die Prüfoperation eines Mandanten verwendet nur
  dessen Verifikationsschlüssel. Beim Löschen eines Mandanten fallen Schlüsselsatz und Tresor der Pseudonymisierung
  weg; der Schlüssel zur Prüfung der Prüfpunkte bleibt bis zum Ablauf der Audit-Aufbewahrung der Ereignisse des
  Mandanten erhalten, damit ihre Kette prüfbar bleibt.
- d) **Mandantenverwaltung (`ARC-073`).** Mandant anlegen, sperren, aufheben und löschen mit Frist sind Use Cases der
  IAM-Module ([`LH-FA-37`](lastenheft.md#lh-fa-37--mandantenverwaltung)); die Fristen folgen dem Muster der
  Lebenszyklus-Fristen der Identität (`ARC-059`, `ARC-060`), und der Löschlauf ruft auch `PolicyPort.deleteTenant` und
  entfernt die Einträge der Ablage (`ARC-097`). Der Mandantensatz liegt hinter dem Port `TenantRegistry` im Grundschema
  (`ARC-064`), kein Typ eines Typmoduls. Zwei Berechtigungen stehen nebeneinander: Die Berechtigung des
  Installationsverwalters gilt in einem Kontext ohne Mandant und umfasst alle Übergänge; die Berechtigung zum Sperren
  des eigenen Mandanten gilt im Mandantenkontext und umfasst nur das Sperren dieses Mandanten. Beide geben keinen
  Zugriff auf Mandantendaten, und einen Principal mit Datenzugriff über Mandanten hinweg gibt es nicht. Ein gesperrter
  Mandant weist alle Aufrufe in ihm ab (`ARC-071`), auch das Aufheben durch einen Principal des Mandanten; aufheben kann
  nur der Installationsverwalter. Jede Operation ist auditiert, die des Installationsverwalters und das Sperren in der
  Kette des betroffenen Mandanten; eine abgewiesene Aktion gegen einen nicht vorhandenen Mandanten steht in der Kette
  der Installation. Das Anlegen nimmt nur die Kennung des Mandanten und teilt keine Berechtigung zu: Mit der
  ausgelieferten Policy entstehen sie aus dem ersten Berechtigungsmodell (`ARC-083`), die ersten Identitäten und
  Zuordnungen im Startzustand (`ARC-089`).
- e) **Abgrenzung.** Ein Mandant ist kein externer Identitätsbereich (Realm, Domäne, Konto, Namespace) eines
  Zielsystems; ein Mandant kann einen oder mehrere solcher Bereiche verwenden.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    CL["Aufrufer eines Mandanten"] --> DRV["ARC-007 / ARC-055 Driving Adapter: bestimmt den Mandanten"]
    DRV -->|"Eingabe und Sicherheitskontext"| TCX["ARC-071 Mandantenkontext: Prüfung vor jedem Zugriff"]
    TCX -->|"fehlt, mehrdeutig, gesperrt"| REJ["Abweisung mit eindeutigem Fehlercode"]
    TCX -->|"gültig"| UC["ARC-008 Use Case"]
    UC -->|"Kontext wird mitgegeben"| ISO["ARC-072 Persistenzadapter: tenant_id in jeder Abfrage und Mutation"]
    ISO --> DB[("ARC-013 Gemeinsame Tabellen aller Mandanten")]
    UC --> AUD["ARC-056 Audit: Kette und Signaturschlüssel des Mandanten"]
    UC --> PSY["ARC-061 Pseudonymisierung: Schlüsselsatz und Tresor des Mandanten"]
    TEN["ARC-073 Mandantenverwaltung"] --> UC
    TEN --> REG["TenantRegistry"]
    TEN -.->|"kein Zugriff auf Mandantendaten"| DB
    IV["Installationsverwalter: Kontext ohne Mandant"] -->|"alle Übergänge"| TEN
    MA["Principal mit Berechtigung im Mandantenkontext"] -->|"nur Sperren des eigenen Mandanten"| TEN
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Die Zustände eines Mandanten (aktiv, gesperrt, zur Löschung vorgemerkt, gelöscht) und ihre Übergänge sind in der
Spezifikation festgelegt; die Sicht zeigt nur die Reihenfolge der Aufrufe der Mandantenverwaltung.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant V as Installationsverwalter (Kontext ohne Mandant)
  participant M as Principal im Mandantenkontext
  participant T as ARC-073 Mandantenverwaltung
  participant Y as ARC-006 Policy
  participant P as TenantRegistry
  participant U as ARC-056 Audit
  rect rgb(241,245,255)
    V->>T: Mandant anlegen, sperren, aufheben oder löschen
    T->>Y: Berechtigung der Installation zur Mandantenverwaltung prüfen
    alt nicht berechtigt
      T-->>V: Abweisung, keine Änderung
    else berechtigt
      T->>P: Mandantensatz ändern
      T->>U: Ereignis in der Kette des Mandanten, in derselben Transaktion
      T-->>V: Ergebnis
    end
    M->>T: eigenen Mandanten sperren (Kontext des Mandanten)
    T->>Y: Berechtigung zum Sperren des eigenen Mandanten prüfen
    alt Mandant gesperrt, nicht berechtigt oder anderer Übergang
      T-->>M: Abweisung, keine Änderung
    else berechtigt
      T->>P: Mandant sperren
      T->>U: Ereignis in der Kette des Mandanten, in derselben Transaktion
      T-->>M: Ergebnis
    end
    Note over T,P: Die Berechtigungen öffnen keinen Zugriff auf Objekte, Relationen oder Audit eines Mandanten
  end
```

## Typregistrierung und Persistenzschema — ARC-063 und ARC-064

Typen werden im Typmodul der Anwendung und in den Typmodulen der IAM-Module deklariert (`ARC-063`), je einer eigenen
Bibliothek.

- a) Einen freigegebenen IAM-Typ, etwa die Identität, kann das Typmodul der Anwendung um eigene Felder erweitern; die
  Ableitung führt die Felder des Frameworks und die Erweiterungen zu einem Snapshot und einer Tabelle zusammen.
- b) Das Framework registriert die Typmodule beim Start der Anwendung (`ARC-001`) und leitet daraus Validierung und
  einen unveränderlichen Snapshot ab, dessen Versionskennung aus dem Inhalt folgt; gleiche Typen ergeben dieselbe
  Versionskennung. Der Typbestand ist je Installation einer und gilt für alle Mandanten; ein Mandant hat keine eigenen
  Typen. Eine Änderung der Typen ist ein neues Release der Anwendung und gilt mit dessen Start. Der Vergleich
  zweier Snapshots ist eine Funktion des Frameworks; was die Anwendung mit dem Ergebnis tut, ist ihre Sache.
- c) Der Persistenzadapter (`ARC-064`) leitet aus den registrierten Typen die neutrale Schemadatei ab; gleiche Typen
  ergeben dieselbe Datei und denselben Digest; jede mandantengebundene Tabelle trägt `tenant_id` (`ARC-072`). Er führt
  nie DDL aus und braucht keine DDL-Rechte. Die Datei liegt als Artefakt vor, ihre Verwendung ist Hilfe, kein Zwang:
  Wie die Anwendung ihr Schema aktuell hält, ist ihre Sache.
- d) Typen zur Laufzeit anzulegen oder zu ändern ist nicht vorgesehen, die Typregistratur ist nur lesend einsehbar
  (SPEC-019).
- e) Verfahren, Typabbildung, Snapshot und Vergleich, Schemadatei und Digest stehen in SPEC-253 bis SPEC-256 und
  SPEC-259.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    MOD["ARC-063 Typmodule: Anwendung und IAM-Module"]
    REG["ARC-001 Typregistratur: Registrierung beim Start"]
    SNP["Unveränderlicher Snapshot mit Versionskennung"]
    PER["ARC-064 Persistenzadapter: Ableitung der Schemadatei"]
    DAT["Schemadatei (Artefakt, kein DDL)"]
    MOD -->|"Start der Anwendung"| REG
    REG --> SNP
    REG --> PER
    PER --> DAT
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

## Open IAM Library-First — ARC-045 bis ARC-048

### ARC-045 — Produkt- und Modulgrenze

`open-iam` ist das **einbettbare IAM-/IGA-Framework** als Hauptprodukt. Der generische BLF-Kern ist eine
wiederverwendbare interne Architekturschicht mit eigenständig veröffentlichbaren Artefakten; IAM-/IGA-Libraries sind
ebenfalls eigenständig konsumierbar. Eine Rückabhängigkeit von BLF auf IAM gibt es nicht (SPEC-061, SPEC-106).

### ARC-046 — Einbettung des Frameworks in der Anwendung

Die Komposition bildet die Anwendung; das Framework liefert Bausteine und beschreibt in der Anwenderdokumentation, wie
man sie bildet. Prozess, Lebenszyklus und technische Adapter liegen außerhalb der Libraries; Bootstrap, Lebenszyklus und
Transaktion (UoW) beziehen sie über dokumentierte Ports (SPEC-099, SPEC-026). Ohne Umsetzung des Policy-Ports
oder eines Pflichtvertrags startet das Framework nicht (SPEC-101, SPEC-388). IAM-Libraries exponieren typisierte Ports
und Use Cases. Die Einbettung setzt weder einen zentralen IAM-Dienst noch HTTP-Loopback, Spring, Kafka, Kubernetes,
Temporal oder Keycloak voraus (SPEC-101).

### ARC-047 — Weitere Komposition der Referenzanwendung

Die weitere Komposition der Referenzanwendung exponiert dieselben IAM-Use-Cases, etwa über REST und Messaging. Sie setzt
die Use-Cases um; die Geschäftslogik liegt im Katalog (SPEC-102). Konforme Kompositionen teilen die Rule-/Process-Engine
und IAM-Fachverträge. Eine Anwendung kann denselben Weg gehen; das Framework liefert dafür nur Bausteine.

### ARC-048 — Publikations- und Testgrenze

IAM-BOM und BLF-BOM sind getrennte Versionierungskataloge mit expliziter Kompatibilitätspolitik. Externe
Kotlin-/Java-Consumer, ABI-/Dependency-Gates und die E2E jeder Komposition der Referenzanwendung prüfen die
Produktgrenze. Ein Dienst, der die IAM-Use-Cases exponiert, ist kein Baustein des Frameworks und keine Abhängigkeit
der Libraries.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    APP["ARC-046 Kotlin/Java-Anwendung (Framework eingebettet)"] --> IAM["ARC-045 Open IAM Library API"]
    IAM --> DOMAIN["Identity / Access / Governance / Provisioning"]
    DOMAIN --> BLF["ARC-018 Generic BLF Engine / Catalog (ARC-019)"]
    MORE["ARC-047 Weitere Komposition der Referenzanwendung"] --> IAM
    DOMAIN --> PORTS["Persistence-, Audit-, Policy- und Quellen-Port, ARC-049 Connector-Port"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

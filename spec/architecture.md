# Architektur — Business Logic Framework und die Kompositionen der Anwendung

**Status:** Aktiv. **Letzte Änderung:** 2026-11-25.

**Rolle:** Sicht-Stratum — *keine* eigenen Anforderungen, derivativ. Regeln:
Baseline-Regelwerk `modul-03-spec.md` §Ziel-Form: Architektur-Sicht.

**Hard Rule:** Diese Datei enthält *keine* Wellen, Slices, Commit-Hashes
oder Closure-Daten, **keine Bezüge auf Architekturentscheidungen** und **keine Historie**: `Letzte Änderung`
oben ist ein Frische-Marker, kein Protokoll.

---

## Architekturgrundsatz

Der **Kotlin/JVM-Kern** (BLF-Kern) ist unabhängig von IAM, Spring Boot/Ktor, Persistenz, OTel, Kubernetes und
Netzwerktransport. Er enthält das im Code typisiert deklarierte Objektmodell, das deklarative Regelmodell und
die gemeinsame Auswertungssemantik. Das **Framework** besteht aus allem, was die hexagonale Architektur ausmacht: dem
Kern, der Anwendungsschicht (den IAM-/IGA-Modulen), den Ports (Driving und Driven) und den Adaptern, dazu den
Werkzeugen (Framework-Teil der Schema-App, Testkit). Kern und Anwendungsschicht bilden das Hexagon und enthalten kein
Produkt; jedes Produkt steht in einem Adapter hinter einem Port. Die **Komposition**, die Ports und Adapter verdrahtet,
bildet die Anwendung; die Anwenderdokumentation beschreibt, wie. Komposition, Referenzanwendung und die Schema-App einer
Anwendung gehören nicht zum Framework. **Embedded**
(vollwertiger modularer Monolith in einer JVM) und **Distributed** (Microservices, etwa auf Kubernetes) sind
Kompositionen mit fachlich derselben Semantik. Die Referenzanwendung bildet die Embedded Runtime in jedem Release und
optional weitere Kompositionen. Ein logisch zentraler Regelkatalog veröffentlicht unveränderliche Snapshots; lokale
Auswertung ist zulässig. Kundenspezifische Entscheidungen werden nicht in Connectoren oder externen Business-Services
implementiert.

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
    AUD["ARC-056 Audit-Komponente"]
    RLY["ARC-057 Outbox-Relay"]
    OBS["ARC-058 Observability-Port"]
    LCY["ARC-059 Lebenszyklus der Identität"]
    LSC["ARC-060 Zeitsteuerung des Lebenszyklus"]
    PSY["ARC-061 Pseudonymisierung"]
    MOD["ARC-063 Typmodule: Anwendung und IAM-Module"]
    SAP["ARC-066 Schema-App"]
    FLY["ARC-065 Runner der Schema-Skripte (Port SchemaMigrationRunner)"]
    GEN["ARC-068 Skriptgenerator (Vertrag, im Build)"]
    RLD["ARC-067 Nachladen der Typregistratur"]
    REG["ARC-001 Typregistratur"]
    SCH["ARC-064 Persistenzschema und Schemaprüfung"]
    KMS["ARC-062 Schlüsselverwaltung (hinter dem Port)"]
    REF["ARC-069 Referenzanwendung (bildet die Komposition ARC-020, optional ARC-021; Funktionsnachweis)"]
    API --> UC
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
    REG -->|"Prüfung gegen den veröffentlichten Stand, lesend"| PG
    PG --> SCH
    SAP --> MOD
    SAP -->|"als Bibliothek"| REG
    SAP --> SCH
    SAP -->|"über den Port"| FLY
    REF -->|"komponiert"| UC
    REF -.->|"Bestückung der Schema-App, eigener Prozess"| SAP
    GEN -->|"Skripte und Manifest im Image"| SAP
    SAP -->|"Snapshots, Versionszeichen, Ereignis"| PG
    PG --> RLD
    RLD --> REG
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
| `ARC-001` | Typregistratur (Metadata-Komponente)                            | Registrierung der Typmodule, Ableitung und Kompatibilitätsprüfung unveränderlicher Snapshots, lesende Introspection |
| `ARC-002` | Object-Komponente                                               | Autoritative Objekt-/Relationsmutation und Outbox         |
| `ARC-003` | Calculation-Komponente                                          | Abhängigkeitsgraph, persistente Recalculation Jobs        |
| `ARC-004` | Process-Komponente                                              | Deklarative Prozesse und langlebige Ausführung            |
| `ARC-005` | Provisioning-Komponente                                         | Soll-/Ist-Abgleich, Connector-Steuerung und Zustandsmaschine; IAM-Modul `open-iam-provisioning` (SPEC-110) |
| `ARC-006` | Policy-Komponente                                               | Fachliche Autorisierung                                   |
| `ARC-007` | Driving Adapter                                                 | REST, Consumer, Worker ruft Driving Ports auf; zu jedem Driving Port kann ein Anwender einen eigenen Adapter schreiben (Abschnitt „Eigene Adapter“) |
| `ARC-008` | Application/Domain                                              | Use Cases, Invarianten und fachliche Modelle              |
| `ARC-009` | Driven Adapter                                                  | Implementiert Persistenz-, Messaging- und Connector-Ports; der mitgelieferte Persistenzadapter `blf-persistence-postgresql` bedient PostgreSQL, ein anderes Datenbankprodukt bedient ein weiterer Adapter, den ein Anwender selbst schreibt; zu jedem Driven Port kann ein Anwender einen eigenen Adapter schreiben (Abschnitt „Eigene Adapter“) |
| `ARC-010` | Bootstrap                                                       | Dependency Injection und technische Konfiguration; Teil der Komposition der Anwendung, das Framework liefert die Ports dafür |
| `ARC-018` | BLF-Kern (Business Logic Framework Core) | IAM-unabhängige Kotlin-Bibliothek, Domain/Rules/Dependencies; kennt kein Produkt |
| `ARC-019` | Business Logic Catalog | Autoritative Regeldefinitionen, atomare Veröffentlichung, lokale Snapshots |
| `ARC-020` | Embedded Runtime | Komposition, die die Anwendung bildet; das Framework liefert sie nicht: verdrahtet In-Process-Driving-Ports, lokale Worker, UnitOfWork und Persistenzadapter in einer JVM; die Referenzanwendung bildet sie in jedem Release |
| `ARC-021` | Distributed Runtime | Komposition, die die Anwendung bildet; das Framework liefert sie nicht: verdrahtet Service-Bootstrap, Remote-Adapter, Messaging und verteilte Worker; die Referenzanwendung kann sie als weitere Komposition bilden |
| `ARC-022` | Conformance Suite | Gemeinsame Fixtures und Vergleich kanonischer fachlicher Ergebnisse je Komposition der Referenzanwendung |
| `ARC-023` | Business Logic Explorer | Simulation, Entscheidungsbegründung und Abhängigkeitsanalyse |
| `ARC-024` | Threat Model Registry | STRIDE-Bedrohungen, Risiko-Owner, Kontrollen, Verifikationsnachweise |
| `ARC-025` | Rule Package Approval Boundary | Freigabe, Integritätsprüfung und sichere Snapshot-Aktivierung |
| `ARC-026` | Security Enforcement | Principal-Kontext, Autorisierung, Ressourcenlimits und Secret-Redaction |
| `ARC-027` | Maven Module Boundary | Module des Frameworks (Kern, Anwendungsschicht, Ports, optionale Adapter, Werkzeuge) mit gerichteten Abhängigkeiten; je Datenbankprodukt ein Persistenzadapter: mitgeliefert ist `blf-persistence-postgresql`, ein weiteres Produkt bedient ein Adapter, den ein Anwender selbst schreibt |
| `ARC-028` | BLF BOM / Release Train | Ein versionskonsistenter Satz tatsächlich publizierter Framework-Artefakte |
| `ARC-029` | Publication Verification | ABI-, Metadaten-, Consumer- und Runtime-Conformance-Gates |
| `ARC-030` | SBOM Generator / Release Manifest | Erzeugt Artefakt-SBOMs und aggregierte Release-SBOM auf Basis aufgelöster Build-Abhängigkeiten |
| `ARC-031` | Supply Chain Verification Gate | Validiert SBOM/Artefakt-Digests, Vulnerability-/Lizenzpolicy, Ausnahmen und Provenance |
| `ARC-032` | Attestation / Publication Boundary | Verknüpft Build-Identität, Artefakte und SBOMs kryptografisch und blockiert unsichere Publikation |
| `ARC-033` | Modulgraph | Gerichteter Modulgraph: Kern und Domain-Module ohne Adapter-, Spring-/Ktor- oder IAM-Abhängigkeit; Adapter hängen von Ports ab |
| `ARC-034` | Port Contracts | Öffentliche, versionierte Port-Contracts mit identischen fachlichen Invarianten; ihre Vertragsfälle liegen als Testkit vor, für jeden mitgelieferten und jeden eigenen Adapter, und laufen für jede Komposition der Referenzanwendung ([`LH-FA-21`](lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)) |
| `ARC-035` | Architecture Fitness Functions | CI-Gates für Modulgraph, SOLID-Heuristiken, Port-Contracts und ABI-Kompatibilität |
| `ARC-036` | Designreview und Ausnahmen | Fachliche SOLID-Beurteilung und befristete, begründete Ausnahmen |
| `ARC-037` | E2E-Szenariokatalog | Generische, einmal definierte fachliche Abläufe und Assertions ohne IAM-Domänenobjekte |
| `ARC-038` | E2E-Runtime-Harness | Embedded mit lokaler Transaktion/Outbox; Distributed mit Services, Broker und Worker, soweit die Referenzanwendung sie bildet |
| `ARC-039` | Kanonisches fachliches Orakel | Objektzustand, Regelentscheidung, Audit, Outbox, Prozessstatus, Snapshot und externe Effekte |
| `ARC-040` | E2E-Gate | JUnit-/JSON-Nachweise, Runtime-Paritätsvergleich, Fail-Closed bei fehlender Abdeckung |
| `ARC-049` | Provisionierungs-Port | `ProvisioningTarget` mit `readState` und `apply`: gemeinsamer Vertrag aller Connectoren (Driven Port des IAM-Moduls `open-iam-provisioning`) |
| `ARC-050` | Keycloak-Connector | Optionaler Connector für Keycloak (Driven Adapter) |
| `ARC-051` | SCIM-Connector | Optionaler Connector für SCIM-2.0-Zielsysteme, nur Client (Driven Adapter) |
| `ARC-052` | LDAP-Connector | Optionaler Connector für LDAP-v3-Verzeichnisse, nur Client (Driven Adapter) |
| `ARC-053` | Cloud-/Infrastruktur-Connector | Optionaler Connector für die Cloud- und Infrastruktur-Ziele, je Ziel eine Ausprägung (Driven Adapter) |
| `ARC-054` | JDBC-Connector | Optionaler Connector für relationale Datenbanken über JDBC (Driven Adapter) |
| `ARC-055` | OIDC-Adapter | Optionaler generischer Adapter, der Access Tokens in einen `SecurityContext` übersetzt (Driving-Seite) |
| `ARC-056` | Audit-Komponente | Append-only-Audit-Port, Archiv, Aufbewahrungsverfahren, signierte Prüfpunkte der Hash-Kette je Installation, Prüfoperation und Restore-Erfassung; Append in der Transaktion des Schreibers (SPEC-123, SPEC-222) |
| `ARC-057` | Outbox-Relay | `OutboxPublisher`: liest die Outbox nach dem Commit und veröffentlicht mindestens einmal (SPEC-026, SPEC-094) |
| `ARC-058` | Observability-Port | Telemetrie-Port des Kerns mit optionalem OTLP-Adapter zum Collector (SPEC-132) |
| `ARC-059` | Lebenszyklus der Identität | Zustand, Grund der Deaktivierung und Übergänge einer Identität im IAM-Modul `open-iam-identity`; schreibt Zustand, Audit-Ereignis, Outbox-Eintrag und Aufträge in einer Transaktion und liefert der Provisioning-Komponente den Zustand für die Sollzustandsberechnung (SPEC-224, SPEC-225) |
| `ARC-060` | Zeitsteuerung des Lebenszyklus | Worker (Driving Adapter), der fällige Rückkehrdaten und Löschfristen prüft und die zeitgesteuerten Übergänge von `ARC-059` im Auslöser System ausführt (SPEC-226) |
| `ARC-061` | Pseudonymisierung | Port `Pseudonymizer` des BLF-Kerns (Modul `blf-security`): ersetzt Werte pseudonymisierter Attribute in der Transaktion der Mutation durch Formen, führt Gleichheitsformen, Rückführung (auf Anforderung mit Vier-Augen-Regel und im Auftrag) und die Läufe für Migration und Schlüsselwechsel aus; hält den Tresor der rückführbaren Pseudonyme über einen Driven Port (SPEC-235 bis SPEC-241) |
| `ARC-063` | Typmodul | Eigene Bibliothek mit Typdeklarationen, Ergänzungen und reinen Datenklassen, ohne Logik: je eines der Anwendung und der IAM-Module mit Typen (Typartefakte); das Typmodul der Anwendung kann freigegebene Framework-Typen erweitern; wird zur Buildzeit in den Classpath der Anwendung und der Schema-App aufgenommen ([`LH-FA-01`](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code)) |
| `ARC-064` | Persistenzschema und Schemaprüfung | Im Persistenzadapter `blf-persistence-postgresql`: leitet aus den Snapshots die Schemadatei für PostgreSQL ab, hält das Grundschema und prüft beim Start und beim Nachladen das Versionszeichen der Datenbank; führt kein DDL aus; der Dialekt ist Eigenschaft des Adapters, ein weiterer Adapter bringt Ableitung und Migration für sein Produkt selbst mit, und das Framework legt sie für ihn nicht fest ([`LH-FA-34`](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)) |
| `ARC-066` | Schema-App | Eigenständiges, privilegiertes Programm neben der Anwendung ohne Geschäftslogik, nicht Teil des Frameworks; der Entwickler/Integrator setzt es aus dem Framework-Teil der Schema-App und den Typen der Anwendung zusammen, der Plattformbetreiber führt es aus: liest die Typmodule, leitet Snapshots ab, führt über den Port `SchemaMigrationRunner` mit einem Runner (`ARC-065`) die im Build erzeugten Skripte aus (Prüfungen, Migration) und veröffentlicht in einer Transaktion Versionszeichen und Snapshots mit Audit- und Outbox-Ereignis; sie migriert selbst, läuft mit eigener Rolle der Datenbank und nie in der Anwendung ([`LH-FA-35`](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen)) |
| `ARC-067` | Nachladen der Typregistratur | Teil der Typregistratur (`ARC-001`) in der laufenden Anwendung: liest auf Ereignis oder Intervall das Versionszeichen und die veröffentlichten Snapshots, prüft sie und aktiviert sie für neue Auswertungen; ändert die Datenbank nie, bei einem Fehler bleibt der bisherige Stand aktiv ([`LH-FA-35`](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen)) |

`ARC-041` bis `ARC-044` sind in „OIDC- und Keycloak-Integrationsarchitektur“, `ARC-045` bis `ARC-048` in „Open IAM
Library-First“ und `ARC-069` in „E2E-Verifikationsarchitektur“ definiert, jeweils an der Überschrift; `ARC-062`,
`ARC-065`, `ARC-068` und `ARC-070` stehen in §3. Die Abschnitte „Lebenszyklus der Identität“, „Pseudonymisierung“ und
„Typregistrierung, Schema-App und Persistenzschema“ beschreiben `ARC-059` bis `ARC-062` bzw. `ARC-063` bis `ARC-068`.

`ARC-001` bis `ARC-006` sind **logische** Komponenten (SPEC-122): Eine Embedded Runtime betreibt sie im selben Prozess;
die Aufteilung auf Services ist in einer Distributed Runtime Sache der Anwendung und des Betriebs.

## 2. Schichten und Constraints

| Komponente(n) | Schicht     | Verantwortlichkeit          | Darf importieren                  | Darf NICHT importieren                |
| ------------- | ----------- | --------------------------- | --------------------------------- | ------------------------------------- |
| `ARC-008`     | Domain      | Reine Kotlin-Fachregeln     | Kotlin/JDK, eigene Domain-Typen   | Spring/Ktor, Datenbank, Transport, OTel |
| `ARC-008`     | Application | Use Cases und Port-Verträge | Domain                            | Konkrete Adapter, Spring/Ktor         |
| `ARC-007`     | Driving     | Transport zu Use Case; mitgeliefert oder vom Anwender geschrieben | Driving Ports, DTO-Mapping | Persistenzadapter direkt |
| `ARC-009`     | Driven      | Implementiert Driven Ports; mitgeliefert oder vom Anwender geschrieben | Ports, Domain, Technik | Driving Adapter |
| `ARC-050` bis `ARC-054` | Driven (Connector) | Implementiert `ARC-049` für genau ein Ziel | `ARC-049`, veröffentlichte Ports, Client-Bibliothek des eigenen Ziels | Kern-Interna, Driving Adapter, Client-Bibliotheken anderer Zielfamilien (SPEC-150) |
| `ARC-010`     | Bootstrap   | Verdrahtung                 | Alle für DI erforderlichen Module | Fachregeln implementieren             |
| `ARC-059`     | Application (IAM-Modul) | Lebenszyklus-Use-Cases der Identität | Domain, Driven Ports (Persistenz, Audit, Outbox) | Connectoren und Client-Bibliotheken der Ziele (SPEC-150) |
| `ARC-060`     | Driving (Worker, Paket `adapter.driving` in `open-iam-identity`, SPEC-279 Nr. 2) | Ruft `ARC-059` im Auslöser System auf | Driving Ports, Port `Clock` | Persistenzadapter direkt |
| `ARC-061`     | Application (BLF-Kern) | Pseudonymisieren, Gleichheitsformen, Rückführung, Läufe | Domain, Port `PseudonymKeyProvider`, Driven Port `PseudonymVault`, Kryptographie des JDK | Konkrete Adapter, Connectoren, IAM-Module (SPEC-107, `ARCH-NEG-09`) |
| `ARC-066`     | Schema-App (eigenes Programm der Anwendung aus dem Framework-Teil) | Ableiten, Migrieren und Veröffentlichen der Typen | `ARC-001` und `ARC-064` als Bibliotheken, die Typmodule (`ARC-063`), einen Runner (`ARC-065`) hinter dem Port `SchemaMigrationRunner`, die Skripte des Release, die Ressourcen der Module | Driving Adapter, Worker, Regel-Engine, Klassen der IAM-Module (SPEC-107, `ARCH-NEG-13`), `ARC-068` |
| `ARC-067`     | Application (BLF-Kern) | Nachladen und Aktivieren veröffentlichter Snapshots | Domain, Driven Port zum lesenden Zugriff auf Versionszeichen und Snapshots | Schreibzugriff und DDL, Schema-App (`ARC-066`) |
| `ARC-068`     | Build-Werkzeug hinter dem Vertrag des Skriptgenerators (Container per Digest; im Build und, nur lesend und nur mit der optionalen Fähigkeit `compare`, im Betreiberschritt `make schema-verify`) | Skripte aus der Schemadatei erzeugen; im Betreiberschritt, wenn er `compare` anbietet, die Struktur der Datenbank mit der Datei des Stands vergleichen | Die Schemadatei, die Dateien der Stände, das Manifest; im Betreiberschritt die Verbindung einer lesenden Rolle ohne Zugriff auf Zeilen (SPEC-257 Nr. 2 a)) | Im Build Datenbank, Netz und Zugangsdaten; immer Schreibzugriff, DDL, Zeilen der Tabellen, Klassen der Typmodule, Lauf der Schema-App |
| `ARC-069`     | Komposition (Anwendung des Projekts) | Verdrahtet Kern, IAM-Module, Typmodule und die Adapter der Bestückung; trägt die Szenarien des Funktionsnachweises | Alle Module der Bestückung (SPEC-187) | Fachregeln (`HEX-06`), Eintrag im BOM, Schema-App (`ARC-066`, eigenes Programm, `ARCH-NEG-13`) |

`ARC-018` importiert nur Kotlin/JDK und interne generische Domain-Module (SPEC-061, SPEC-107). `ARC-019` definiert Ports
und Snapshots, aber keinen verpflichtenden zentralen Remote-Service. `ARC-020` und `ARC-021` sind Kompositionen
**derselben** fachlichen Engine, nicht zwei Implementierungen der Geschäftsregeln; die Anwendung bildet sie, das
Framework liefert sie nicht.

Abhängigkeiten sind compile-time nach innen gerichtet. Der Temporal-Adapter ist das eigene optionale Adapter-Modul
`blf-process-temporal` mit der Rolle `adapter.driven`, der Kafka-Adapter `blf-messaging-kafka` ebenso; ein Kafka
Consumer ist Driving Adapter, ein Kafka Producer Driven Adapter. Der mitgelieferte Persistenzadapter ist das
Adapter-Modul `blf-persistence-postgresql` mit derselben Rolle und bedient PostgreSQL; jedes weitere Datenbankprodukt
bedient ein weiterer Adapter, den ein Anwender nach „Eigene Adapter“ selbst schreibt. Die Object-Komponente ist der
einzige autoritative Writer für Objekt- und Relationszustand (SPEC-034); im Monolithen besitzt sie die Mutation
innerhalb einer lokalen UnitOfWork.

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
      DA2["ARC-055 OIDC-Adapter"]
      DA3["ARC-060 Zeitsteuerung des Lebenszyklus (Worker)"]
    end
    subgraph HEX["Hexagon: Kern und Anwendungsschicht"]
      DPI["ARC-008 Driving Ports"]
      APP["ARC-008 Application: Use Cases, dazu ARC-001, ARC-002 bis ARC-006, ARC-059, ARC-061, ARC-067"]
      DOM["ARC-018 Kern und ARC-008 Domain: Objekte, Regeln, Invarianten"]
      DPO["ARC-008 Driven Ports: ARC-049 Provisionierungs-Port, ARC-056 Audit-Port, ARC-058 Observability-Port, Persistenz-, Messaging- und Policy-Port"]
    end
    subgraph DRN["Driven Adapter (Austritt)"]
      VA1["ARC-009 Persistenzadapter für PostgreSQL und Outbox, ARC-064 Schemaprüfung"]
      VA2["ARC-009 Messaging und Workflow Client"]
      VA3["ARC-050 bis ARC-054 Connectoren"]
      VA4["ARC-009 OTLP-Adapter"]
    end
    IDP["ARC-016 Identity Provider"]
    E1["ARC-013 Relationale Persistenz (PostgreSQL)"]
    E2["ARC-014 Messaging, ARC-015 Workflow Engine"]
    E3["ARC-017 Provisionierungs-Zielsysteme"]
    E4["ARC-012 OpenTelemetry Collector"]
    SAP["ARC-066 Schema-App (Programm der Anwendung außerhalb des Hexagons)"]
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
    VA1 --> E1
    VA2 --> E2
    VA3 --> E3
    VA4 --> E4
    SAP -->|"nutzt als Bibliothek"| VA1
    DOM -.->|"verboten"| VA1
    APP -.->|"verboten"| VA3
    DA1 -.->|"verboten"| VA1
    VA1 -.->|"verboten"| DA1
    SAP -->|"nutzt ARC-001 als Bibliothek"| APP
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
  style HEX fill:#fff7d6,stroke:#3730a3,color:#0b1220
  linkStyle 17,18,19,20 stroke:#b91c1c,stroke-width:2px,stroke-dasharray:6 4
```

Legende: Ein durchgezogener Pfeil ist eine erlaubte Abhängigkeit (Aufruf eines Ports oder Implementierung eines Ports)
bzw. ein Aufruf nach außen. Ein gestrichelter roter Pfeil mit der Beschriftung „verboten“ ist eine Kante, die der
`architecture-check` abweist: Kern oder Anwendungsschicht zu einem Adapter, ein Driving Adapter zu einem Driven
Adapter und ein Driven Adapter zu einem Driving Adapter (SPEC-279). Die Pfeile zwischen Adapter und Port zeigen die
Abhängigkeit, nicht den Datenfluss.

| Rolle | Komponenten | Hinweis |
| ----- | ----------- | ------- |
| Kern (Domain) | `ARC-018`, `ARC-008` Domain | Reine Fachregeln, kein IAM, keine Technik (Schichtentabelle in §2) |
| Anwendungsschicht | `ARC-008` Application, `ARC-001`, `ARC-002` bis `ARC-004`, `ARC-006`, `ARC-061`, `ARC-067` im BLF; `ARC-005`, `ARC-059` in IAM-Modulen | Use Cases und Port-Verträge; kennt Domain und Driven Ports, keinen Adapter |
| Driving Ports | `ARC-008` Application | Eintritt der Aufrufer: lokale API und Use-Case-Verträge der IAM-Module; öffentlich und versioniert |
| Driven Ports | `ARC-008` Application, darunter `ARC-049` (im IAM-Modul `open-iam-provisioning`, nicht im Kern), der Audit-Port von `ARC-056`, `ARC-058`, die Ports von `ARC-061`, der Port `SecretProvider` zu `ARC-070` | Austritt zu Technik und Zielsystemen; gehören der Innenseite; öffentlich und versioniert |
| Driving Adapter | `ARC-007` (REST, Consumer, Worker), `ARC-055` (OIDC-Adapter), `ARC-060` (Worker der Zeitsteuerung) | Übersetzen einen Transport in den Aufruf eines Driving Ports; je Technik ein optionaler Adapter des Frameworks, weitere schreibt der Anwender |
| Driven Adapter | `ARC-009` (Persistenz für PostgreSQL, Outbox, Messaging, Workflow Client, OTLP), `ARC-064` im Persistenzadapter, `ARC-050` bis `ARC-054` (Connectoren) | Implementieren Driven Ports; ein Connector implementiert `ARC-049` für genau ein Ziel; je Technik ein optionaler Adapter des Frameworks, weitere schreibt der Anwender |
| Komposition (Sache der Anwendung) | `ARC-010` (Bootstrap), `ARC-020`, `ARC-021`, `ARC-069` (Referenzanwendung: bildet `ARC-020`, optional `ARC-021`) | Verdrahtet Adapter mit Ports; enthält keine Fachregel; dieselbe Engine in jeder Komposition; das Framework liefert die Bausteine und beschreibt in der Anwenderdokumentation, wie die Anwendung sie bildet, aber keine Komposition |
| Werkzeug des Frameworks außerhalb des Hexagons | Framework-Teil der Schema-App (nutzt `ARC-001` und `ARC-064` als Bibliotheken; Port `SchemaMigrationRunner`), Testkit (`blf-testing`) mit den Vertragsfällen der Ports (`ARC-034`) | Kein Adapter und kein Teil des Hexagons; das Framework liefert sie |
| Schema-App der Anwendung (nicht Teil des Frameworks) | `ARC-066`, `ARC-065`, `ARC-068` | Programm, das der Entwickler/Integrator aus dem Framework-Teil und den Typen der Anwendung zusammensetzt, mit dem Runner hinter dem Port `SchemaMigrationRunner` und dem Skriptgenerator im Build; kein Teil der Anwendung |
| Deklaration ohne Rolle im Hexagon | `ARC-063` | Typmodule: Daten ohne Logik, Eingabe der Typregistratur |
| Außenwelt | `ARC-011` bis `ARC-017`, `ARC-062`, `ARC-070` | Systeme hinter den Driven Adaptern bzw. Aufrufer vor den Driving Adaptern |
| Prüfung der Struktur | `ARC-033`, `ARC-034`, `ARC-035` | Modulgraph, Port-Contracts und Fitness Functions halten die Rollen und Richtungen |

Embedded und Distributed Runtime sind zwei Kompositionen **desselben** Hexagons: Eine Anwendung hängt unterschiedliche
Adapter an dieselben Ports, die fachliche Engine ist dieselbe (`ARC-020`, `ARC-021`). Ein Kafka Consumer ist ein Driving
Adapter, ein Kafka Producer oder der Temporal-Adapter (`blf-process-temporal`) ein Driven Adapter. Liegt ein Adapter in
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
| Driving Ports: lokale API und Use-Case-Verträge (`ARC-008`) | OIDC-Adapter `ARC-055` (`blf-security-oidc`), Worker der Zeitsteuerung `ARC-060` | Driving Adapter für einen weiteren Transport oder Aufrufer | Vertragsfälle der Driving Ports |
| Driven Port Persistenz und Outbox | Persistenzadapter `blf-persistence-postgresql` (`ARC-009`, mit `ARC-064`) bedient PostgreSQL | Adapter für ein anderes Datenbankprodukt; wie sein Schema entsteht und migriert wird, legt das Framework nicht fest ([`LH-FA-34`](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)) | Port-Contract-Fixtures der Persistenz (`ARC-034`) |
| Driven Port Messaging | `blf-messaging-kafka` (`ARC-014`) | Adapter für einen anderen Broker | Vertragsfälle des Messaging-Ports |
| Driven Port Prozessausführung | `blf-process-temporal` (`ARC-015`) | Adapter für eine andere Workflow-Engine | Vertragsfälle des Prozess-Ports |
| Driven Port Observability (`ARC-058`) | OTLP-Adapter `blf-observability-otel` (`ARC-012`) | Adapter für ein anderes Telemetrieziel | Vertragsfälle des Observability-Ports |
| Provisionierungs-Port `ARC-049` | Connectoren `ARC-050` bis `ARC-054` (`ARC-017`) | Connector für ein weiteres Zielsystem | Vertragsfälle des Provisionierungs-Ports |
| Ports `SecretProvider` (`ARC-070`), `PseudonymKeyProvider` (`ARC-062`), `PseudonymVault` | Der Tresor der Pseudonyme liegt im Persistenzadapter; für die übrigen liefert das Framework keinen Adapter | Adapter zur Secret-Verwaltung bzw. Schlüsselverwaltung der Plattform | Vertragsfälle des jeweiligen Ports |
| Port `SchemaMigrationRunner` (`ARC-065`) | Kein Adapter des Frameworks; die Bestückung wählt die Bibliothek | Runner einer anderen Bibliothek | Fälle `RUNNER-01` bis `RUNNER-07` des Testkits |

## 3. Externe Abhängigkeiten

| ID        | System/Schnittstelle                         | Rolle                                                      | Substituierbarkeit                                       |
| --------- | -------------------------------------------- | ---------------------------------------------------------- | -------------------------------------------------------- |
| `ARC-011` | Kubernetes                                   | Deployment und Skalierung **nur einer Distributed Runtime** | Nicht erforderlich für die Embedded Runtime              |
| `ARC-012` | OpenTelemetry Collector                      | OTLP-Empfänger für Telemetrie                              | Exportziele konfigurierbar                               |
| `ARC-013` | Relationale Persistenz                       | Transaktionale Objekt- und Outbox-Speicherung; der mitgelieferte Adapter bedient PostgreSQL | Adapter austauschbar: ein anderes Datenbankprodukt bedient ein Adapter des Anwenders; Migration aufwendig |
| `ARC-014` | Messaging (Kafka)                            | Asynchrone Eventverteilung in einer Distributed Runtime    | Im Monolithen persistente lokale Queue; kein Brokerzwang |
| `ARC-015` | Workflow Engine (Temporal)                   | Optionale Durable-Prozessausführung, angebunden über den Adapter `blf-process-temporal` | Embedded: persistenter lokaler Prozessadapter            |
| `ARC-016` | Identity Provider (OIDC)                     | Authentifizierung                                          | Standardprotokoll                                        |
| `ARC-017` | Provisionierungs-Zielsysteme (optional: Keycloak, SCIM-Dienste, LDAP-Verzeichnisse, Cloud-/Infrastruktur-Ziele, relationale Datenbanken) | Provisionierungsziele; das System ist nur Client | Je Ziel ein Connector, nach Zielfamilie gegliedert (`ARC-050` bis `ARC-054`) |
| `ARC-062` | Schlüsselverwaltung außerhalb des Frameworks (KMS, HSM oder gleichwertige Verwahrung) | Verwahrt die Pseudonymisierungsschlüssel und führt MAC, Siegelung und Öffnung aus; Schlüsselmaterial verlässt sie nicht | Hinter dem Port `PseudonymKeyProvider` austauschbar; ohne sie keine Pseudonymisierung (fail-closed) |
| `ARC-065` | Runner der Schema-Skripte (Bibliothek in der Schema-App, Port `SchemaMigrationRunner`) | Wendet die Skripte des Release unverändert in der Reihenfolge ihrer Nummern an, prüft Prüfsummen und Verlauf der angewendeten Skripte und meldet Name, Version und Prüfsummen für den Bericht (SPEC-281); läuft im Prozess der Schema-App, nie im Prozess der Anwendung und nie als weiterer Container | Austauschbar über den Port: jede Bibliothek, die die Fälle `RUNNER-01` bis `RUNNER-07` besteht; die Wahl der Referenzanwendung steht in SPEC-282; ohne einen Runner keine Migration, das Framework startet in der Anwendung nur bei passendem Versionszeichen |
| `ARC-070` | Secret-Verwaltung außerhalb des Frameworks (Secret-Manager der Plattform, Tresor des Betreibers oder gleichwertig) | Hält Zugangsdaten, private Schlüssel und Client-Zertifikate, die das Framework nur über eine Referenz der Konfiguration bezieht (SPEC-095 f)) | Hinter dem Port `SecretProvider` austauschbar; nennt die Konfiguration eine Referenz und ist der Port nicht angebunden, endet der Start mit `PORT_NOT_CONFIGURED`, eine gescheiterte Auflösung baut keine Verbindung auf |
| `ARC-068` | Skriptgenerator (Vertrag, im Build; optional `compare` im Betreiberschritt `make schema-verify`) | Erzeugt im Build aus der Schemadatei die DDL als Skripte, Datei gegen Datei ohne Datenbank, und meldet je Skript die Berichtsfelder und `BLOCKED` mit Grund (SPEC-295); vergleicht im Betreiberschritt, wenn er `compare` anbietet, nur lesend die Struktur der Datenbank (SPEC-257 Nr. 2); liegt in keinem ausgelieferten Image | Austauschbar über den Vertrag: jedes Werkzeug, das die Fälle `GEN-01` bis `GEN-09` besteht, mit der Fähigkeit `compare` auch `GEN-10`; die Wahl der Referenzanwendung steht in SPEC-282; ohne einen Generator entstehen keine Skripte |

## Betriebsmodelle und Datenbesitz

| Merkmal               | Embedded Runtime (`ARC-020`)         | Distributed Runtime (`ARC-021`)                                      |
| --------------------- | ------------------------------------ | -------------------------------------------------------------------- |
| Bildung               | Die Referenzanwendung bildet sie in jedem Release | Optionale weitere Komposition der Referenzanwendung; bildet sie keine, entfallen die Läufe gegen eine weitere Komposition und werden als „nicht gebildet“ ausgewiesen (SPEC-121 Nr. 3) |
| Framework             | JVM-Bibliothek in der Anwendung      | Dieselbe JVM-Bibliothek in den fachlichen Services der Anwendung     |
| Driving               | In-Process-API; REST optional        | REST/gRPC/Consumer als Driving Adapter                               |
| Driven                | Lokale UnitOfWork, persistente Queue | Transaktionale Outbox, Broker/Worker                                 |
| Schema/Regeln         | Aus den Typmodulen abgeleiteter, gepinnter lokaler Snapshot | Identischer gepinnter Snapshot pro Auswertung (gleiche Versionskennung bei gleichem Typmodul) |
| Anlage der Recalculation-Aufträge | Im selben Commit wie die Mutation | Durch den Calculation-Consumer aus den Ereignissen `ObjectChanged.v1` und `RelationChanged.v1`, dedupliziert (SPEC-026) |
| Konsistenz            | Lokale ACID-Transaktion je Installation: Mutation, Audit-Append (`ARC-056`), Outbox und Auftragsanlage | Dieselbe Transaktion der gemeinsamen Datenbank der Installation für Mutation, Audit-Append, Outbox und Auftragsanlage, auch bei aufgeteilten Services (SPEC-122, SPEC-222); zwischen Services und zum Broker eventual consistency |
| Deployment            | Eine JVM ohne Kubernetes             | Kubernetes-Deployments                                               |
| Fachliche Konformität | `ARC-022`                            | `ARC-022`                                                            |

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
  participant Y as Policy Port
  participant P as Driven Repository Port
  participant O as Driven Outbox Port
  rect rgb(241,245,255)
    C->>D: PATCH /v1/objects/{id} + If-Match
    D->>U: UpdateObject(command)
    U->>Y: authorize(principal, command)
    alt nicht berechtigt
      U-->>D: ACCESS_DENIED
      D-->>C: 403
    else berechtigt
      U->>P: load + optimistic version check
      U->>U: schema, invariants
      U->>P: save(object) + audit
      U->>O: append(ObjectChanged)
      Note over P,O: Gleiche lokale Transaktion
      U-->>D: updated version (oder OBJECT_VERSION_CONFLICT)
      D-->>C: 200 / 409
    end
  end
```

Die Berechtigung wird vor der Versionsprüfung entschieden; ein nicht Berechtigter erhält nie einen Versionskonflikt
(SPEC-009, SPEC-126).

### Use-Case: LH-FA-03 — Berechnung (Distributed: Auftrag aus dem Ereignis)
```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant E as Event Consumer
  participant Q as Calculation Use Case
  participant J as Job Repository
  participant O as Object Command API
  rect rgb(241,245,255)
    E->>Q: ObjectChanged oder RelationChanged
    Q->>J: enqueue deduplicated job
    Q->>J: claim due job
    Q->>Q: evaluate bounded DSL
    Q->>O: versioned update command
    Q->>J: mark completed / retry
  end
```

In der Embedded Runtime entsteht der Auftrag im Commit der Mutation (nächste Sequenz); die Festlegung steht in SPEC-026.

### Use-Case: LH-FA-09 / LH-FA-10 — Embedded Runtime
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
    H->>D: updateObject(command, expectedVersion)
    D->>U: execute(command, expectedVersion, pinnedSnapshot)
    U->>T: UnitOfWork.execute(command, expectedVersion, operation)
    T->>Y: authorize(principal, command)
    T->>T: expectedVersion prüfen (nach der Berechtigung)
    T->>E: validate and decide
    E-->>T: decision + effects
    T->>T: save object + audit + outbox + recalculation job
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
  participant M as Embedded Runner
  participant K as Distributed Runner (je weiterer Komposition der Referenzanwendung)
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

### Use-Case: LH-FA-05 — Provisionierung (alle Zielfamilien)
```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant W as Provisioning-Komponente ARC-005
  participant P as Provisionierungs-Port ARC-049
  participant C as Connector ARC-050 bis ARC-054
  participant T as Zielsystem ARC-017
  rect rgb(241,245,255)
    W->>W: Auftrag aus Outbox übernehmen (nach Commit)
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

Zustände und Übergänge: SPEC-119 Nr. 3; Fehlerklassen und Ursachencodes: SPEC-139. Die manuelle Entscheidung über einen
quarantänierten Auftrag (Wiederaufnahme oder Verwerfen) entscheidet die Policy-Komponente `ARC-006`; sie wird als
Audit-Ereignis erfasst (SPEC-119 Nr. 3, SPEC-123).

## Security Architecture und Threat Modeling

Assets (A-01 bis A-10), Trust Boundaries (TB-01 bis TB-11) und Datenflüsse (DF-01 bis DF-18) sind in SPEC-112 und
SPEC-115 definiert; diese Sicht führt sie nicht ein, sondern zeigt die Flüsse und nennt je Fluss die Boundary der
Spezifikation. TB-07 ist keine Prozessisolierung (SPEC-112).

### Data Flow Diagram — gemeinsamer fachlicher Datenfluss

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    A["Anwender / Konfigurationsclient"] -->|"DF-01 (TB-01)"| B["ARC-007 Driving Adapter"]
    B -->|"DF-02 (TB-02)"| C["ARC-008 Application Use Case"]
    P["ARC-019 Rule Catalog / Freigabe"] -->|"DF-03 (TB-03)"| E["ARC-018 Business Logic Engine"]
    C -->|"DF-04 (keine Boundary)"| E
    C -->|"DF-05 (TB-04)"| D[("ARC-013 Persistenz")]
    C -->|"DF-05 (TB-04)"| AU["ARC-056 Audit-Komponente"]
    AU -->|"DF-05 (TB-04)"| D
    D -->|"DF-06 (TB-04)"| WK["ARC-007 Worker"]
    WK --> W["ARC-004 Prozess, ARC-005 Provisioning"]
    W --> PT["ARC-049 Provisionierungs-Port"]
    PT --> CN["ARC-050 bis ARC-054 Connector"]
    CN -->|"DF-07 (TB-05)"| T["ARC-017 Zielsystem"]
    OA["ARC-055 Optionaler OIDC-Adapter"] -->|"DF-17 (TB-10)"| IP["ARC-016 Identity Provider: Discovery, JWKS"]
    C -->|"DF-18 (TB-11)"| PS["ARC-061 Pseudonymisierung"]
    PS -->|"DF-18 (TB-11)"| KM["ARC-062 Schlüsselverwaltung (hinter dem Port)"]
    PS -->|"DF-05 (TB-04)"| D
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Das Diagramm zeigt **logische** Flüsse; im Monolithen laufen B/C/E im selben Prozess, Distributed nutzt zusätzlich TB-06
für Netzwerk- und Brokergrenzen.

### Data Flow Diagram — Distributed Runtime

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    S1["ARC-002 Object-Komponente"] --> RLY2["ARC-057 Outbox-Relay"]
    RLY2 -->|"DF-08 (TB-06)"| M["ARC-014 Broker"]
    S1 --> AU2["ARC-056 Audit-Komponente"]
    M -->|"DF-09 (TB-06)"| S2["Worker (ARC-007)"]
    K["ARC-019 Katalog / Snapshot-Abruf"] -->|"DF-10 (TB-03/TB-06)"| S2
    S2 --> PV2["ARC-005 Provisioning-Komponente"]
    PV2 --> PT2["ARC-049 Provisionierungs-Port"]
    PT2 --> CN2["ARC-050 bis ARC-054 Connector"]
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
| Aktivierung eines Regelpakets nur nach Digest-Prüfung und getrennter Freigabe | `ARC-025` | SPEC-041, SPEC-044, SPEC-045 |
| Verifizierter Principal-Kontext und Autorisierung im Use Case | `ARC-026` | SPEC-042, SPEC-126 |
| Deklarative Regeln ohne Kundencode, unter Budget | `ARC-026` | SPEC-043, SPEC-119 Nr. 4 |
| Connectoren mit minimalen Rechten, Zieldaten unvertraut | `ARC-049` bis `ARC-054` | SPEC-119 Nr. 5, SPEC-137, SPEC-141 |
| Audit und Telemetrie getrennt, keine Secrets in Logs, Traces, Decision Traces | `ARC-026`, `ARC-056`, `ARC-058` | SPEC-029, SPEC-123, SPEC-132 |
| Manipulation am Audit-Speicher wird über die Kette und signierte Prüfpunkte erkannt; ein Restore wird als ausgewiesene Lücke von Manipulation unterschieden | `ARC-056` | SPEC-123, SPEC-207, SPEC-222 |
| Replay ohne zusätzliche Berechtigung, authentisierte Service-Identitäten | `ARC-021` | SPEC-053, SPEC-057 |
| Threat-Model-Review bei neuen Flüssen, Rechten, Operatoren oder Boundaries | `ARC-024` | SPEC-040, SPEC-056, SPEC-114 |
| Discovery und JWKS nur vom konfigurierten Issuer, Tokens ohne verifizierten Schlüssel abgewiesen | `ARC-055` | SPEC-091, SPEC-112 |
| Entscheidung über quarantänierte Aufträge nur mit ausdrücklicher Berechtigung, auditiert | `ARC-005`, `ARC-006` | SPEC-119 Nr. 3, SPEC-123, SPEC-126 |
| Eine Sicherheitssperre hebt nur der Security Owner auf, und nicht der Principal, der sie ausgelöst hat | `ARC-059`, `ARC-006` | SPEC-202 Nr. 8, SPEC-224 Nr. 4 |
| Der Grund der Deaktivierung erreicht kein Zielsystem, kein Log und keine Fehlermeldung | `ARC-059`, `ARC-049`, `ARC-058` | SPEC-225 Nr. 5, SPEC-227 Nr. 2 |
| Der Klartext eines pseudonymisierten Attributs steht nur im Speicher der Operation und im gesiegelten Tresor, nie in Objektzustand, Version, Ereignis, Auftrag, Export, Audit, Log oder Fehlerantwort | `ARC-061`, `ARC-056`, `ARC-058` | SPEC-235 Nr. 5, SPEC-123, SPEC-128 |
| Die Rückführung geschieht nur berechtigt, auf Anforderung mit Freigabe durch einen anderen Principal, im Auftrag nur für Attribute der Abbildung, und ist immer auditiert | `ARC-061`, `ARC-006`, `ARC-005` | SPEC-239, SPEC-123 |
| Ohne Schlüssel oder Tresor scheitert die Mutation, ohne Klartext-Fallback | `ARC-061`, `ARC-062` | SPEC-236 Nr. 5 |
| Ein Typmodul enthält nur Daten und keine Logik; Typen entstehen nicht zur Laufzeit; ein Framework-Typ wird nur erweitert, nie verändert | `ARC-063`, `ARC-001` | SPEC-253 Nr. 1, Nr. 4 und Nr. 8, SPEC-019 |
| Das Schema ändert und Snapshots veröffentlicht nur ein Lauf der Schema-App mit eigener Rolle, berechtigt und auditiert; ohne passendes Versionszeichen verweigert das Framework den Start | `ARC-064`, `ARC-065`, `ARC-066` | SPEC-257 Nr. 3 und Nr. 5, SPEC-269 Nr. 4 und Nr. 5 |
| Die Schema-App migriert selbst über einen austauschbaren Runner und enthält keinen Skriptgenerator; die Skripte entstehen im Build über einen austauschbaren Generator und sind durch ihren SHA-256 festgelegt; das Framework ist an keine Werkzeugwahl der Bestückung gebunden | `ARC-065`, `ARC-066`, `ARC-068` | SPEC-257 Nr. 1 und Nr. 4, SPEC-272 Nr. 1, SPEC-281, SPEC-295 |
| Das Framework in der laufenden Anwendung übernimmt einen veröffentlichten Stand nur nach Prüfung, ohne Änderung der Datenbank; bei einem Fehler bleibt der bisherige Stand aktiv, laufende Auswertungen bleiben auf ihrem Snapshot | `ARC-067`, `ARC-001` | SPEC-270 Nr. 3 bis Nr. 5, SPEC-119 Nr. 2 |
| Die Referenzanwendung belegt die Funktionen des Frameworks im E2E und ist keine veröffentlichte Library-API | `ARC-069` | SPEC-283, SPEC-187 Nr. 5 |

Risikokatalog: SPEC-113, SPEC-115 und SPEC-156.

### Security-Verifikationsarchitektur

```text
Threat Registry
→ Security Impact Review
→ Fixture Validator
→ Embedded/Distributed Runner
→ State/Audit/Outbox/Telemetry Oracles
→ JUnit + JSON Report
→ Release Gate
```

Der JSON-Report ist autoritativ und bindet Commit und Artefakt-Digest; bei fehlendem Runner oder fehlenden Ergebnissen
wird nicht freigegeben. Verträge: SPEC-051 bis SPEC-058.

## Maven-Modularisierung, BOM und Release-Architektur

Die Modulmatrix und die Abhängigkeitsrichtung je Artefakt legt SPEC-107 fest; welche Artefakte ein Release
veröffentlicht, weist sein Release-Manifest aus (SPEC-059).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    BOM["ARC-028 blf-bom: Versionen veröffentlichter BLF-Artefakte"]
    REF["ARC-069 Referenzanwendung (nicht im BOM)"]
    EMB["ARC-020 Embedded Runtime: Komposition der Anwendung"]
    DIST["ARC-021 Distributed Runtime: weitere Komposition, optional"]
    CORE["ARC-018 gemeinsamer Engine-Kern"]
    JDBC["ARC-027 blf-persistence-postgresql: optional"] --> API["BLF Ports / API"]
    KAFKA["ARC-027 blf-messaging-kafka: optional"] --> API
    TEMP["ARC-027 blf-process-temporal: optional"] --> API
    CORE --> API
    REF -->|"bildet"| EMB
    REF -.->|"bildet optional"| DIST
    EMB --> CORE
    DIST --> CORE
    EMB --> JDBC
    DIST --> JDBC
    DIST --> KAFKA
    DIST --> TEMP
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
BLF-Artefakte (SPEC-060).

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
Runtime-Harnesses, ein kanonisches Orakel und das Gate. Verträge: SPEC-083 bis SPEC-090; E2E-010 prüft die
Mandantentrennung der Single-Tenant-Installation (SPEC-085).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    F["ARC-037 Gemeinsame E2E-Fixtures"] --> E["ARC-038 Embedded Harness: JVM + DB + lokaler Worker"]
    F --> D["ARC-038 Distributed Harness: Services + DB + Broker (je weiterer Komposition der Referenzanwendung)"]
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

Die Referenzanwendung ist die vom Projekt bereitgestellte Anwendung. Sie bildet die Embedded Runtime (`ARC-020`) in
jedem Release und optional weitere Kompositionen, etwa eine Distributed Runtime (`ARC-021`) oder einen Server: Sie
komponiert Kern, IAM-Module, Typmodule und die Adapter der Bestückung (SPEC-187); zu ihrer Bestückung gehört die
Schema-App mit dem Runner (`ARC-066`, `ARC-065`, SPEC-282), die als eigenes Programm neben der Anwendung läuft, und im
Build der Skriptgenerator (`ARC-068`). In der Verifikationskette ist sie mit der Embedded Runtime der Prüfling der
Runtime `embedded` (`ARC-038`); jede weitere Komposition, die sie bildet, durchläuft dieselben Szenarien. Bildet sie
keine weitere Komposition, entfallen diese Läufe und werden als „nicht gebildet“ ausgewiesen. Welche Funktion des
Frameworks durch welches Szenario belegt ist, steht in der Spalte „Referenzanwendung“ der Rückverfolgbarkeitstabelle
(SPEC-280, SPEC-283); das Gate (`ARC-040`) bildet sie im Bericht ab. Die Referenzanwendung ist ein Nachweis und kein
veröffentlichtes Artefakt der Library: Sie steht nicht im BOM und trägt keine Kompatibilitätszusage; ihre Kompositionen
sind keine Module des Frameworks. Das Framework kennt keine Wahl ihrer Bestückung; der Runner steht hinter dem Port
`SchemaMigrationRunner` (`ARC-065`), und der Skriptgenerator hinter dem Vertrag (`ARC-068`).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    REF["ARC-069 Referenzanwendung: Embedded Runtime (ARC-020) aus Kern, IAM-Modulen, Typmodulen, Adaptern der Bestückung"]
    SAP["ARC-066 Schema-App mit ARC-065 Runner der Bestückung"]
    GENR["ARC-068 Skriptgenerator der Bestückung, im Build"]
    SZ["ARC-037 Szenarien: E2E, Schema-E2E, Lebenszyklus-E2E, Pseudonymisierungs-E2E, Connector-E2E"]
    ADP["Jede weitere Komposition der Referenzanwendung, etwa Distributed Runtime (ARC-021)"]
    ARCH["ARC-035 architecture-check über die Komposition"]
    ORA["ARC-039 Orakel und Bericht je Funktion"]
    GATE["ARC-040 E2E-Gate"]
    REF -.->|"Bestückung, eigener Prozess"| SAP
    REF -.->|"Bestückung, im Build"| GENR
    REF -.->|"bildet optional"| ADP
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
| Nicht berechtigter Command | Ablehnung vor Versionsprüfung, keine Mutation | SPEC-009, SPEC-126 |
| Konkurrierende Commands | Optimistic Locking, Konflikt statt Last-Write-Wins | SPEC-009 |
| Fehlgeschlagener Commit | Rollback von Mutation, Audit, Outbox und Auftrag | SPEC-026 |
| Zustellung und Wiederanlauf | Mindestens einmal über den Outbox-Relay (`ARC-057`), idempotente Consumer, keine doppelte fachliche Wirkung | SPEC-094, SPEC-087 |
| Fehlender gepinnter Snapshot | Abbruch vor jeder Mutation, kein Wechsel auf die neueste Version | SPEC-027, SPEC-030 |
| Regelveröffentlichung während Auswertung | Atomarer Snapshot, laufende Auswertung behält ihre Version | SPEC-119 Nr. 2 |
| Ressourcenlimit der Regel-Engine | Sicherer Abbruch ohne Teilmutation | SPEC-043, SPEC-047 |
| Dauerhafter Fehler asynchroner Aufträge | Backoff, Quarantäne, manuelle Entscheidung (Wiederaufnahme oder Verwerfen) | SPEC-119 Nr. 1 und Nr. 3 |
| Zielsystem-Fehler | Fehlerklasse, Zustand des Auftrags, Reconciliation, Ergebnis-Audit | SPEC-119 Nr. 3, SPEC-123, SPEC-135, SPEC-139 |
| Ausfall der Zeitsteuerung des Lebenszyklus | Fällige Übergänge werden beim nächsten Lauf nachgeholt, je genau einmal (Compare-and-Set) | SPEC-226 |
| Schlüsselverwaltung oder Tresor nicht verfügbar | Mutation scheitert fail-closed, kein Klartext-Fallback; im Auftrag temporärer Fehler ohne Zielwirkung | SPEC-236 Nr. 5, SPEC-239 Nr. 2 |
| Distributed ohne globale ACID-Garantie | Konvergenz durch versionierte Commands und idempotente Consumer | SPEC-034 |
| Konformitätslauf mit Diff oder Zeitüberschreitung | Gate schlägt fehl | SPEC-031, SPEC-036 |
| OTel-Collector nicht erreichbar | Keine Blockade fachlicher Transaktionen (Observability-Port `ARC-058`) | SPEC-132 |

## OIDC- und Keycloak-Integrationsarchitektur

### ARC-041 — Zwei unabhängige Trust Boundaries

Inbound OIDC-Authentisierung (`Keycloak IdP → ARC-055 OIDC Adapter → SecurityContext → Fachautorisierung (Policy-Port)`;
der Abruf von Discovery und JWKS ist der Fluss DF-17 über TB-10, SPEC-091) und Outbound Provisionierung
(`BLF-Auftrag/Outbox → ARC-050 Keycloak-Connector → Keycloak Admin API`) sind getrennte Vertrauensgrenzen mit separaten
Credentials, Ports und Verantwortlichkeiten. Die BLF-Engine kennt keine Keycloak-REST- oder Realm-Modelle.

### ARC-042 — Modulgrenzen und Dependency Inversion

`blf-security-oidc` ist ein optionales Artefakt (generischer OIDC-Adapter); der Keycloak-Connector ist das
Connector-Artefakt `open-iam-connector-keycloak` (SPEC-110) und gehört nicht in den BLF-BOM. Adapter hängen von
generischen Ports ab, und vom Kern führt keine Kante zum Keycloak-Adapter; die Engine trägt kein Keycloak-SDK als
transitive Pflichtabhängigkeit (SPEC-061, SPEC-137).

### ARC-043 — Provisionierungszustandsmaschine

Die Provisioning-Komponente (`ARC-005`) führt Zustände, Übergänge und persistierte Felder nach SPEC-119 Nr. 3 für alle
Zielfamilien gleichermaßen.

### ARC-044 — Testgrenzen und Runtime-Parität

Generische Framework-E2E bleiben von Keycloak und den übrigen Zielfamilien unabhängig. Die IAM-/IGA-E2E der Anwendung
gegen echte Zielinstanzen (SPEC-117, SPEC-151 bis SPEC-154) prüfen jede Komposition der Referenzanwendung, Negativfälle
und Recovery. Reale Secrets erscheinen weder in JUnit-XML noch in JSON-Evidenz.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    KC["ARC-016 Keycloak IdP"] --> OIDC["ARC-055 Optionaler OIDC Adapter"]
    OIDC --> APP["ARC-046 Anwendung (Framework eingebettet) + Fachautorisierung"]
    APP --> BLF["ARC-018 Generische BLF Engine"]
    BLF --> OUT["ARC-005 Outbox + Provisionierungsauftrag"]
    OUT --> PRT["ARC-049 Provisionierungs-Port"]
    PRT --> CON["ARC-050 Keycloak-Connector"]
    CON --> API["ARC-017 Keycloak Admin REST API"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

## Provisionierungsziele — Connector-Familien (ARC-049 bis ARC-054)

Alle Connectoren erfüllen denselben Vertrag am Port `ARC-049` (SPEC-137) und durchlaufen dieselbe Sequenz (§4,
Provisionierung) und dieselbe Zustandsmaschine (`ARC-043`). Je Ziel gibt es einen Connector als optionalen Driven
Adapter, nach Zielfamilie gegliedert (bei Cloud und Infrastruktur sechs Connectoren, je Ziel ein Connector-Artefakt,
`ARC-053` bezeichnet die Familie; ein Artefakt kann mehrere Ausprägungen eines Ziels tragen, etwa `jdbc:<Produkt>`); das
System ist ausschließlich Client des Ziels. Die Familien-Festlegungen stehen in SPEC-142 bis SPEC-149, die
Artefaktkandidaten und Abhängigkeitsregeln in SPEC-150.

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
    KCC --> T["ARC-017 Zielsysteme"]
    SCIM --> T
    LDAP --> T
    CLOUD --> T
    JDBC --> T
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Die Richtung ist nach innen: Connectoren kennen den Port, der Port kennt keinen Connector; Client-Bibliotheken der Ziele
liegen allein im jeweiligen Connector-Artefakt (SPEC-150). Entscheidungslogik gehört in den Katalog, nicht in einen
Connector (SPEC-137).

## Lebenszyklus der Identität — ARC-059 und ARC-060

Eine Identität hat den Zustand `ACTIVE`, `DISABLED` (mit Grund der Deaktivierung) oder `DELETED`; `ARC-059` führt
Zustand und Übergänge, `ARC-060` löst die zeitgesteuerten Übergänge aus. Zustand und Grund bestimmen den Sollzustand der
Konten in den Zielen; die Connectoren erhalten nur den Sollzustand, nie den Grund (SPEC-225). Die Übergänge und ihre
Berechtigungen stehen in SPEC-224 Nr. 3, die Zeitsteuerung in SPEC-226.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> ACTIVE
    state "DISABLED mit LEFT" as DLEFT
    state "DISABLED mit TEMPORARY_ABSENCE" as DTEMP
    state "DISABLED mit SECURITY_HOLD" as DHOLD
    ACTIVE --> DLEFT : Deaktivieren
    ACTIVE --> DTEMP : Deaktivieren
    ACTIVE --> DHOLD : Deaktivieren
    DTEMP --> DTEMP : Rückkehrdatum setzen, ändern oder entfernen
    DTEMP --> DLEFT : Grund wechseln
    DTEMP --> DHOLD : Grund wechseln
    DHOLD --> DLEFT : Grund wechseln (Security Owner)
    DLEFT --> ACTIVE : Reaktivieren
    DTEMP --> ACTIVE : Reaktivieren, Rückkehrdatum (System)
    DHOLD --> ACTIVE : Aufheben (Security Owner)
    DLEFT --> DELETED : Löschfrist abgelaufen (System)
    DELETED --> ACTIVE : Reaktivieren (neue Konten)
  }
```

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    LSC["ARC-060 Zeitsteuerung"] -->|"fälliger Übergang, Auslöser System"| LCY["ARC-059 Lebenszyklus der Identität"]
    CMD["ARC-007 Driving Adapter: Befehl eines Principals"] --> LCY
    LCY -->|"Zustand und Grund"| PROV["ARC-005 Provisioning-Komponente: Sollzustand aus Zustand und Grund"]
    LCY -->|"Datensatz, Audit, Outbox in einer Transaktion"| D[("ARC-013 Persistenz")]
    PROV -->|"Aufträge je Ziel in derselben Transaktion; ältere Aufträge des Paars sind überholt; nach DELETED anlegend"| D
    LCY --> AUD["ARC-056 Audit-Komponente"]
    D --> RLY["ARC-057 Outbox-Relay"]
    RLY --> SUB["Empfänger von IdentityLifecycleChanged.v1"]
    D -->|"wartender Auftrag"| PROV
    PROV --> PORT["ARC-049 Provisionierungs-Port: nur Sollzustand"]
    PORT --> CON["ARC-050 bis ARC-054 Connector"]
    CON --> T["ARC-017 Zielsystem"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

## Pseudonymisierung — ARC-061 und ARC-062

Die Deklaration am Typ (`ARC-063`, auch in einer Erweiterung) legt fest, ob ein Textattribut pseudonymisiert wird
(stabil oder rückführbar); `ARC-061` ersetzt den Klartext in der Transaktion der Mutation durch eine Form und ruft dafür
die Schlüsselverwaltung (`ARC-062`, hinter dem Port `PseudonymKeyProvider`) und, bei rückführbaren Pseudonymen, den
Tresor in derselben Datenhaltung auf. Die Schlüssel verlassen `ARC-062` nicht; Verfahren, Formen und Parameter stehen in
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

Die Rückführung auf Anforderung braucht zwei verschiedene Principals; im Pfad des Auftrags löst die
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
    R->>Y: Berechtigung approve, B ungleich A
    R->>U: Ereignis APPROVED
    A->>R: Ausführung innerhalb der Frist
    R->>K: Tresoreintrag öffnen
    R->>U: Ereignis EXECUTED ohne Klartext
    R-->>A: Klartext genau einmal
  end
```

## Typregistrierung, Schema-App und Persistenzschema — ARC-063 bis ARC-068

Typen werden im Typmodul der Anwendung und in den Typmodulen der IAM-Module deklariert (`ARC-063`), je einer eigenen
Bibliothek.

- a) Einen freigegebenen IAM-Typ, etwa die Identität, kann das Typmodul der Anwendung um eigene Felder erweitern; die
  Ableitung führt die Felder des Frameworks und die Erweiterungen zu einem Snapshot und einer Tabelle zusammen.
- b) Die Schema-App (`ARC-066`), das Programm der Anwendung aus dem Framework-Teil der Schema-App und den Typmodulen,
  hängt von denselben Typmodulen in derselben Version ab wie die Anwendung, liest sie per Reflection, leitet Snapshots
  ab, führt über den Port `SchemaMigrationRunner` mit einem Runner (`ARC-065`) die Skripte aus, die der
  Skriptgenerator (`ARC-068`) im Build aus der Schemadatei erzeugt hat, und veröffentlicht als einzige Komponente die
  Snapshots. Welche Bibliothek der Runner und welches Werkzeug der Generator ist, wählt die Bestückung; die Bestückung
  der Referenzanwendung nennt SPEC-282.
- c) Das Framework registriert die Typen beim Start in der Anwendung nur als Prüfung (`ARC-001`, `ARC-064`; die
  abgeleitete Versionskennung muss der des aktiven Snapshots gleichen), veröffentlicht und migriert dabei nichts und
  lädt veröffentlichte Snapshots im Betrieb nach (`ARC-067`); es führt nie DDL aus und braucht keine DDL-Rechte.
- d) Typen zur Laufzeit anzulegen oder zu ändern ist nicht vorgesehen, die Typregistratur ist nur lesend einsehbar
  (SPEC-019).
- e) Verfahren, Typabbildung und Kompatibilitätsklassen stehen in SPEC-253 bis SPEC-257, Schema-App, Nachladen und
  Betriebsregel in SPEC-269 bis SPEC-272, der Port des Runners in SPEC-281, der Vertrag des Generators in SPEC-295.

Der zeitliche Ablauf hat fünf Stufen mit je eigenem Akteur; die Zählung ist die der Spezifikation (SPEC-257 Nr. 2).
Stufe 1: Der Build leitet je Phase Snapshots und Schemadatei ab und prüft sie ohne Datenbank.
Stufe 2: Der Skriptgenerator (`ARC-068`) erzeugt im Build je Phase aus der Schemadatei und der Datei des Stands davor
die DDL als Skripte mit Manifest; eine Phase ohne Änderung erzeugt kein Skript, und `contract` geht vom Stand nach
`expand` desselben Release aus. Die Datei eines Stands ist seine Schemadatei; sie führt den CHECK eines `ENUM` unter
eigenem Namen. Skripte und Dateien sind im Pull Request prüfbar.
Stufe 3: Der Build baut das Image der Schema-App mit dem Runner, den Skripten und den Dateien der Stände. Stufe 4: Der
Betreiber führt die Schema-App mit der Rolle der Schema-App aus, in der Regel über seine Pipeline oder einen Hook vor
dem Deployment; sie prüft zuerst ohne Datenbank und die Berechtigung, migriert über den Runner selbst und veröffentlicht
den Stand. Braucht der Lauf eine Freigabe, erteilt sie vorher ein zweiter Principal mit dem Kommando `approve` (SPEC-269
Nr. 8). Danach lädt das Framework in der laufenden Anwendung ihn nach, ohne Neustart. Stufe 5, Start des Frameworks: Das
Framework startet mit dem neuen Release der Anwendung, veröffentlicht und migriert nichts, prüft, ob die registrierten
Typen zum veröffentlichten Stand passen (Versionszeichen), und verweigert sonst den Start; das neue Release bringt für
den typisierten Zugriff die neuen Klassen mit. Die einzige Vorgabe an den Betrieb ist, dass Stufe 4 vor Stufe 5
abgeschlossen ist (SPEC-271); ein weiterer Migrationsschritt oder eine weitere Komponente liegt nicht dazwischen. Für
eine Rücknahme gilt die Vorgabe nicht, ihre Reihenfolge wählt der Betreiber. Außerhalb der Stufen vergleicht der
Betreiber bei Bedarf mit `ARC-068` nur lesend die Struktur der Datenbank mit der Datei des aktiven Stands
(`make schema-verify`, wenn der Generator `compare` anbietet; SPEC-257 Nr. 2). Baut ein Lauf der Schema-App die
Verbindung auf und besteht die Audit-Tabelle, auditiert er eine wirksame Abweichung der Transportabsicherung zuerst,
auch wenn er danach abgewiesen wird; fehlt sie, gilt der Punkt „Nur Audit“ unten.

Stufen 1 bis 3 im Build:

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant T as ARC-063 Typmodule
  participant B as Build
  participant G as ARC-068 Skriptgenerator
  rect rgb(241,245,255)
    Note over T,G: Stufe 1 - Ableiten
    B->>T: Typmodule lesen
    B->>B: make schema-derive, make schema-check
    Note over T,G: Stufe 2 - Skripte erzeugen (ohne Datenbank)
    B->>G: make schema-scripts: Schemadatei je Phase, Stand davor
    G-->>B: Skripte, Berichte, Manifest mit SHA-256
    Note over T,G: Stufe 3 - Image bauen
    B->>B: make schema-app-image
  end
```

Stufe 4, der Lauf der Schema-App:

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant P as Betreiber / Pipeline
  participant S as ARC-066 Schema-App
  participant F as ARC-065 Runner
  participant D as ARC-013 Persistenz
  rect rgb(255,247,214)
    opt Freigabe nötig
      P->>S: approve durch zweiten Principal
      S->>D: Freigabe, Audit SCHEMA_APPROVAL
    end
    P->>S: migrate mit schema.publish
    S->>S: Snapshots ableiten, ohne Datenbank prüfen
    alt Prüfung ohne Datenbank scheitert
      S-->>P: Exit 2, kein Datenbankzugriff
    else Berechtigung fehlt
      S-->>P: ACCESS_DENIED, nur Audit
    else bestanden
      S->>D: Sperre, Klassifikation, Freigaben, Verlauf, Struktur (lesend)
      alt Sperre belegt
        S-->>P: Exit 2, Datenbank unverändert
      else abgewiesen
        S-->>P: Fehlercode, Datenbank unverändert, nur Audit
      else bestanden
        S->>F: migrate bis zum maßgeblichen Skript der Phase
        F->>D: Skripte mit der Rolle der Schema-App
        alt ein Skript scheitert
          F-->>S: failedN, Skript zurückgerollt
          S-->>P: SCHEMA_MIGRATION_BLOCKED
        else alle angewendet
          S->>D: Veröffentlichung in einer Transaktion
        end
      end
    end
  end
```

Die Ausgänge von Stufe 4 im Einzelnen:

- Freigabe: Sie ist nötig für eine destruktive Operation oder einen Wechsel der Pseudonymisierung und gebunden an
  Manifest, Stand der Typen, Art und Phase.
- Prüfung ohne Datenbank: Digest der Schemadatei gegen das Manifest, SHA-256 der Skripte und der Dateien der Stände;
  scheitert sie, entsteht kein Audit.
- Abweisung nach dem Lesen: `SCHEMA_INCOMPATIBLE`, `SCHEMA_MIGRATION_BLOCKED`, `SCHEMA_CHANGE_NOT_APPROVED` bzw.
  `SCHEMA_VERSION_MISMATCH`, wenn eine Änderung ohne Strategie inkompatibel ist, eine Freigabe fehlt oder Verlauf bzw.
  Struktur abweicht; bei einer Rücknahme zählt die Klassifikation den Bestand, ohne Werte zu lesen.
- „Nur Audit“ heißt: das Audit der Ablehnung und einer wirksamen TLS-Abweichung. Fehlt die Audit-Tabelle, entsteht
  kein Audit, und ein Lauf mit TLS-Abweichung endet mit Exit 2; ausgenommen ist `migrate` bei leerem Verlauf des
  Runners: Er schreibt das Audit der TLS-Abweichung in der Transaktion des ersten Skripts und endet nur mit Exit 2,
  wenn er davor oder an diesem Skript scheitert.
- Skript gescheitert: Es ist zurückgerollt, frühere Skripte bleiben angewendet; Versionszeichen und Snapshots bleiben
  unverändert, die Freigabe unverbraucht. Steht kein Skript aus, ist nichts anzuwenden.
- Struktur weicht ab: Versionszeichen und Snapshots bleiben unverändert.
- Veröffentlichung: Versionszeichen, Snapshots, Lauf, verbrauchte Freigabe, Audit `SCHEMA_PUBLISH` und Ereignis
  `SchemaPublished.v1` in einer Transaktion.

Stufe 5, der Start des Frameworks mit dem neuen Release der Anwendung (nur Prüfung, keine Veröffentlichung):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant H as Anwendung, neues Release
  participant T as ARC-063 Typmodule
  participant D as ARC-013 Persistenz
  rect rgb(250,235,240)
    H->>T: Framework leitet Snapshots und Digest ab
    H->>D: Versionszeichen und aktive Snapshots lesen
    alt Zeichen oder Versionskennung fehlt oder weicht ab
      H-->>H: Start verweigert (SCHEMA_VERSION_MISMATCH)
    else passend
      H->>H: Typen aktiv, typisierter Zugriff
    end
  end
```

Das Nachladen (nach Stufe 4) im Einzelnen; ein Fehler lässt den bisherigen Stand aktiv:

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant D as ARC-013 Persistenz
  participant R as ARC-067 Nachladen
  participant G as ARC-001 Typregistratur
  participant E as Auswertung (laufend)
  rect rgb(241,245,255)
    D-->>R: Ereignis SchemaPublished.v1 oder Ablauf des Intervalls
    R->>D: Versionszeichen und neue Snapshots lesen
    R->>R: Digest, Ordinal, Lesbarkeit, Kompatibilität, Strategie oder Rücknahme (Grund im SnapshotLifecycle) und Versionszeichen prüfen
    alt Prüfung bestanden
      R->>G: alle neuen Snapshots atomar aktivieren
      G-->>E: neue Auswertungen pinnen den neuen Snapshot
    else Prüfung nicht bestanden
      R-->>G: bisheriger Snapshot bleibt aktiv
      R-->>R: Befund SCHEMA_RELOAD_FAILED, Wiederholung im nächsten Intervall
    end
    Note over E: laufende Auswertungen bleiben auf ihrem gepinnten Snapshot
  end
```

## Open IAM Library-First — ARC-045 bis ARC-048

### ARC-045 — Produkt- und Modulgrenze

`open-iam` ist das **einbettbare IAM-/IGA-Framework** als Hauptprodukt. Der generische BLF-Kern ist eine
wiederverwendbare interne Architekturschicht mit eigenständig veröffentlichbaren Artefakten; IAM-/IGA-Libraries sind
ebenfalls eigenständig konsumierbar. Eine Rückabhängigkeit von BLF auf IAM gibt es nicht (SPEC-061, SPEC-106).

### ARC-046 — Embedded-Komposition in der Anwendung

Die Komposition bildet die Anwendung; das Framework liefert Bausteine und beschreibt in der Anwenderdokumentation, wie
man sie bildet. Prozess, Lebenszyklus und technische Adapter liegen außerhalb der Libraries; Bootstrap, Lebenszyklus und
Transaktion (UoW) beziehen sie über dokumentierte Ports (SPEC-099, SPEC-026). IAM-Libraries exponieren typisierte Ports
und Use Cases. Embedded setzt weder einen zentralen IAM-Server noch HTTP-Loopback, Spring, Kafka, Kubernetes, Temporal
oder Keycloak voraus (SPEC-101).

### ARC-047 — Server und Distributed als Kompositionen

Eine optionale weitere Komposition der Referenzanwendung (Server oder Distributed Runtime) exponiert dieselben
IAM-Use-Cases. Sie setzt die Use-Cases um; die Geschäftslogik liegt im Katalog (SPEC-102). Konforme Kompositionen teilen
die Rule-/Process-Engine und IAM-Fachverträge. Eine Anwendung kann denselben Weg gehen; das Framework liefert dafür nur
Bausteine.

### ARC-048 — Publikations- und Testgrenze

IAM-BOM und BLF-BOM sind getrennte Versionierungskataloge mit expliziter Kompatibilitätspolitik. Externe
Kotlin-/Java-Consumer, ABI-/Dependency-Gates und die E2E jeder Komposition der Referenzanwendung prüfen die
Produktgrenze. Ein Server ist kein Baustein des Frameworks und keine Abhängigkeit der Libraries.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    APP["ARC-046 Kotlin/Java-Anwendung (Framework eingebettet)"] --> IAM["ARC-045 Open IAM Library API"]
    IAM --> DOMAIN["Identity / Access / Governance / Provisioning"]
    DOMAIN --> BLF["ARC-018 Generic BLF Engine / Catalog (ARC-019)"]
    SERVER["ARC-047 Weitere Komposition der Referenzanwendung: Server / Distributed Runtime"] -. optional .-> IAM
    DOMAIN --> PORTS["Persistence / Audit Ports und ARC-049 Connector-Port"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

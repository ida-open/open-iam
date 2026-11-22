# Architektur — Business Logic Framework mit Embedded und Distributed Runtime

**Status:** Aktiv. **Letzte Änderung:** 2026-11-22.

**Rolle:** Sicht-Stratum — *keine* eigenen Anforderungen, derivativ. Regeln:
Baseline-Regelwerk `modul-03-spec.md` §Ziel-Form: Architektur-Sicht.

**Hard Rule:** Diese Datei enthält *keine* Wellen, Slices, Commit-Hashes
oder Closure-Daten, **keine Bezüge auf Architekturentscheidungen** und **keine Historie**: `Letzte Änderung`
oben ist ein Frische-Marker, kein Protokoll.

---

## Architekturgrundsatz

Der **Kotlin/JVM-Framework-Kern** ist unabhängig von IAM, Spring Boot/Ktor, Persistenz, OTel, Kubernetes und Netzwerktransport. Er enthält das vom Host im Code typisiert deklarierte Objektmodell, das deklarative Regelmodell und die gemeinsame Auswertungssemantik. **Embedded** (vollwertiger modularer Monolith, in jedem Release geliefert) und **Distributed** (Microservices auf Kubernetes, optional) haben fachlich dieselbe Semantik. Ein logisch zentraler Regelkatalog veröffentlicht unveränderliche Snapshots; lokale Auswertung ist zulässig. Kundenspezifische Entscheidungen werden nicht in Connectoren oder externen Business-Services implementiert.

## 1. Komponenten-Übersicht

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TB
  subgraph BGBOX[" "]
    API["ARC-007 Driving Adapter: REST / Consumer / Worker"]
    UC["ARC-008 Application: Driving Ports und Use Cases"]
    DOM["ARC-008 Domain: Objekte, Regeln, Invarianten"]
    DP["Driven Ports (darunter ARC-049 Provisionierungs-Port)"]
    PG["ARC-009 Driven Adapter: Persistenz / Outbox"]
    EXT["ARC-009 Driven Adapter: Messaging / Connector / Workflow Client"]
    AUD["ARC-056 Audit-Komponente"]
    RLY["ARC-057 Outbox-Relay"]
    OBS["ARC-058 Observability-Port"]
    LCY["ARC-059 Lebenszyklus der Identität"]
    LSC["ARC-060 Zeitsteuerung des Lebenszyklus"]
    PSY["ARC-061 Pseudonymisierung"]
    MOD["ARC-063 Typmodul des Hosts"]
    REG["ARC-001 Typregistratur"]
    SCH["ARC-064 Persistenzschema und Schemaprüfung"]
    KMS["ARC-062 Schlüsselverwaltung des Hosts"]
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
    REG --> PG
    PG --> SCH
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
| `ARC-007` | Driving Adapter                                                 | REST, Consumer, Worker ruft Driving Ports auf             |
| `ARC-008` | Application/Domain                                              | Use Cases, Invarianten und fachliche Modelle              |
| `ARC-009` | Driven Adapter                                                  | Implementiert Persistenz-, Messaging- und Connector-Ports |
| `ARC-010` | Bootstrap                                                       | Dependency Injection und technische Konfiguration         |
| `ARC-018` | Business Logic Framework Core | IAM-unabhängige Kotlin-Bibliothek, Domain/Rules/Dependencies |
| `ARC-019` | Business Logic Catalog | Autoritative Regeldefinitionen, atomare Veröffentlichung, lokale Snapshots |
| `ARC-020` | Embedded Runtime | In-Process-Driving-Ports, lokale Worker, UnitOfWork und Persistenzadapter; in jedem Release |
| `ARC-021` | Distributed Runtime | Service-Bootstrap, Remote-Adapter, Messaging, verteilte Worker; optional je Release |
| `ARC-022` | Conformance Suite | Gemeinsame Fixtures und Vergleich kanonischer fachlicher Ergebnisse je ausgelieferter Runtime |
| `ARC-023` | Business Logic Explorer | Simulation, Entscheidungsbegründung und Abhängigkeitsanalyse |
| `ARC-024` | Threat Model Registry | STRIDE-Bedrohungen, Risiko-Owner, Kontrollen, Verifikationsnachweise |
| `ARC-025` | Rule Package Approval Boundary | Freigabe, Integritätsprüfung und sichere Snapshot-Aktivierung |
| `ARC-026` | Security Enforcement | Principal-Kontext, Autorisierung, Ressourcenlimits und Secret-Redaction |
| `ARC-027` | Maven Module Boundary | Fachliche Kernmodule und optionale Adapter mit gerichteten Abhängigkeiten |
| `ARC-028` | BLF BOM / Release Train | Ein versionskonsistenter Satz tatsächlich publizierter Framework-Artefakte |
| `ARC-029` | Publication Verification | ABI-, Metadaten-, Consumer- und Runtime-Conformance-Gates |
| `ARC-030` | SBOM Generator / Release Manifest | Erzeugt Artefakt-SBOMs und aggregierte Release-SBOM auf Basis aufgelöster Build-Abhängigkeiten |
| `ARC-031` | Supply Chain Verification Gate | Validiert SBOM/Artefakt-Digests, Vulnerability-/Lizenzpolicy, Ausnahmen und Provenance |
| `ARC-032` | Attestation / Publication Boundary | Verknüpft Build-Identität, Artefakte und SBOMs kryptografisch und blockiert unsichere Publikation |
| `ARC-033` | Modulgraph | Gerichteter Modulgraph: Kern und Domain-Module ohne Adapter-, Framework- oder IAM-Abhängigkeit; Adapter hängen von Ports ab |
| `ARC-034` | Port Contracts | Versionierte Port-Contracts mit identischen fachlichen Invarianten und gemeinsamen Tests für ausgelieferte Runtimes |
| `ARC-035` | Architecture Fitness Functions | CI-Gates für Modulgraph, SOLID-Heuristiken, Port-Contracts und ABI-Kompatibilität |
| `ARC-036` | Designreview und Ausnahmen | Fachliche SOLID-Beurteilung und befristete, begründete Ausnahmen |
| `ARC-037` | E2E-Szenariokatalog | Generische, einmal definierte fachliche Abläufe und Assertions ohne IAM-Domänenobjekte |
| `ARC-038` | E2E-Runtime-Harness | Embedded mit lokaler Transaktion/Outbox; Distributed mit Services, Broker und Worker, soweit ausgeliefert |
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
| `ARC-063` | Typmodul | Artefakt des Hosts mit Typdeklarationen, Ergänzungen und reinen Datenklassen, ohne Logik; wird zur Buildzeit des Hosts in den Classpath aufgenommen ([`LH-FA-01`](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code)) |
| `ARC-064` | Persistenzschema und Schemaprüfung | Im Persistenzadapter: leitet aus den Snapshots die Schemadatei ab, hält das Grundschema und prüft beim Start das Versionszeichen der Datenbank; führt kein DDL aus ([`LH-FA-34`](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)) |

`ARC-041` bis `ARC-044` sind in „OIDC- und Keycloak-Integrationsarchitektur“, `ARC-045` bis `ARC-048` in „Open IAM Library-First“ definiert, jeweils an der Überschrift; `ARC-059` und `ARC-060` sind in „Lebenszyklus der Identität“ ergänzt, `ARC-061` und `ARC-062` in „Pseudonymisierung“, `ARC-063` bis `ARC-065` in „Typregistrierung und Persistenzschema“.

`ARC-001` bis `ARC-006` sind **logische** Komponenten (SPEC-122): Embedded betreibt sie im selben Prozess; die Aufteilung auf Services ist in der Distributed Runtime Sache des Betriebs.

## 2. Schichten und Constraints

| Komponente(n) | Schicht     | Verantwortlichkeit          | Darf importieren                  | Darf NICHT importieren                |
| ------------- | ----------- | --------------------------- | --------------------------------- | ------------------------------------- |
| `ARC-008`     | Domain      | Reine Kotlin-Fachregeln     | Kotlin/JDK, eigene Domain-Typen   | Framework, Datenbank, Transport, OTel |
| `ARC-008`     | Application | Use Cases und Port-Verträge | Domain                            | Konkrete Adapter, Framework           |
| `ARC-007`     | Driving     | Transport zu Use Case       | Driving Ports, DTO-Mapping        | Persistenzadapter direkt              |
| `ARC-009`     | Driven      | Implementiert Driven Ports  | Ports, Domain, Technik            | Driving Adapter                       |
| `ARC-050` bis `ARC-054` | Driven (Connector) | Implementiert `ARC-049` für genau ein Ziel | `ARC-049`, veröffentlichte Ports, Client-Bibliothek des eigenen Ziels | Kern-Interna, Driving Adapter, Client-Bibliotheken anderer Zielfamilien (SPEC-150) |
| `ARC-010`     | Bootstrap   | Verdrahtung                 | Alle für DI erforderlichen Module | Fachregeln implementieren             |
| `ARC-059`     | Application (IAM-Modul) | Lebenszyklus-Use-Cases der Identität | Domain, Driven Ports (Persistenz, Audit, Outbox) | Connectoren und Client-Bibliotheken der Ziele (SPEC-150) |
| `ARC-060`     | Driving (Worker) | Ruft `ARC-059` im Auslöser System auf | Driving Ports, Uhr des Hosts | Persistenzadapter direkt |
| `ARC-061`     | Application (BLF-Kern) | Pseudonymisieren, Gleichheitsformen, Rückführung, Läufe | Domain, Port `PseudonymKeyProvider`, Driven Port `PseudonymVault`, Kryptographie des JDK | Konkrete Adapter, Connectoren, IAM-Module (SPEC-107, `ARCH-NEG-09`) |

`ARC-018` importiert nur Kotlin/JDK und interne generische Domain-Module (SPEC-061, SPEC-107). `ARC-019` definiert Ports und Snapshots, aber keinen verpflichtenden zentralen Remote-Service. `ARC-020` und `ARC-021` sind Kompositionen **derselben** fachlichen Engine, nicht zwei Implementierungen der Geschäftsregeln.

Abhängigkeiten sind compile-time nach innen gerichtet. Ein Temporal Worker kann Driving Adapter sein, ein Temporal Client Driven Adapter. Gleiches gilt für Kafka Consumer/Producer. Die Object-Komponente ist der einzige autoritative Writer für Objekt- und Relationszustand (SPEC-034); im Monolithen besitzt sie die Mutation innerhalb einer lokalen UnitOfWork.

## 3. Externe Abhängigkeiten

| ID        | System/Schnittstelle                         | Rolle                                                      | Substituierbarkeit                                       |
| --------- | -------------------------------------------- | ---------------------------------------------------------- | -------------------------------------------------------- |
| `ARC-011` | Kubernetes                                   | Deployment und Skalierung **nur der Distributed Runtime**  | Nicht erforderlich für Embedded Runtime                  |
| `ARC-012` | OpenTelemetry Collector                      | OTLP-Empfänger für Telemetrie                              | Exportziele konfigurierbar                               |
| `ARC-013` | Relationale Persistenz (PostgreSQL)          | Transaktionale Objekt- und Outbox-Speicherung              | Adapter austauschbar, Migration aufwendig                |
| `ARC-014` | Messaging (Kafka)                            | Asynchrone Eventverteilung in Distributed Runtime          | Im Monolithen persistente lokale Queue; kein Brokerzwang |
| `ARC-015` | Workflow Engine (Temporal)                   | Optionale Durable-Prozessausführung in Distributed Runtime | Embedded: persistenter lokaler Prozessadapter            |
| `ARC-016` | Identity Provider (OIDC)                     | Authentifizierung                                          | Standardprotokoll                                        |
| `ARC-017` | Provisionierungs-Zielsysteme (optional: Keycloak, SCIM-Dienste, LDAP-Verzeichnisse, Cloud-/Infrastruktur-Ziele, relationale Datenbanken) | Provisionierungsziele; das System ist nur Client | Je Ziel ein Connector, nach Zielfamilie gegliedert (`ARC-050` bis `ARC-054`) |
| `ARC-062` | Schlüsselverwaltung des Hosts (KMS, HSM oder gleichwertige Verwahrung) | Verwahrt die Pseudonymisierungsschlüssel und führt MAC, Siegelung und Öffnung aus; Schlüsselmaterial verlässt sie nicht | Hinter dem Port `PseudonymKeyProvider` austauschbar; ohne sie keine Pseudonymisierung (fail-closed) |
| `ARC-065` | Migrationswerkzeug (Container-Image) | Erzeugt DDL aus der Schemadatei, plant und führt Migrationen aus, vergleicht Schema und Datenbank; läuft im Build und im Betrieb, nie im Prozess der Anwendung | Austauschbar, solange die Schemadatei im neutralen Format ableitbar bleibt; ohne es keine Migration, die Anwendung startet nur bei passendem Versionszeichen |

## Betriebsmodelle und Datenbesitz

| Merkmal               | Embedded Runtime (`ARC-020`)         | Distributed Runtime (`ARC-021`)                                      |
| --------------------- | ------------------------------------ | -------------------------------------------------------------------- |
| Lieferung             | In jedem Release                     | Optionales Betriebsadapter-Artefakt; ohne ein solches Artefakt entfallen die Läufe gegen einen Betriebsadapter (SPEC-121 Nr. 3) |
| Framework             | JVM-Bibliothek im Host               | Dieselbe JVM-Bibliothek in fachlichen Services                       |
| Driving               | In-Process-API; REST optional        | REST/gRPC/Consumer als Driving Adapter                               |
| Driven                | Lokale UnitOfWork, persistente Queue | Transaktionale Outbox, Broker/Worker                                 |
| Schema/Regeln         | Aus den Typmodulen abgeleiteter, gepinnter lokaler Snapshot | Identischer gepinnter Snapshot pro Auswertung (gleiche Versionskennung bei gleichem Typmodul) |
| Anlage der Recalculation-Aufträge | Im selben Commit wie die Mutation | Durch den Calculation-Consumer aus dem Ereignis `ObjectChanged.v1`, dedupliziert (SPEC-026) |
| Konsistenz            | Lokale ACID-Transaktion je Installation: Mutation, Audit-Append (`ARC-056`), Outbox und Auftragsanlage | Dieselbe Transaktion der gemeinsamen Datenbank der Installation für Mutation, Audit-Append, Outbox und Auftragsanlage, auch bei aufgeteilten Services (SPEC-122, SPEC-222); zwischen Services und zum Broker eventual consistency |
| Deployment            | Eine JVM ohne Kubernetes             | Kubernetes-Deployments                                               |
| Fachliche Konformität | `ARC-022`                            | `ARC-022`                                                            |

**Kein Verteilen fachlicher Entscheidungen:** Prozess- und Connector-Adapter setzen ausschließlich zentral entschiedene Effekte um. `ARC-023` erklärt Entscheidungen anhand derselben Regelversion; keine zweite Rule Engine.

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

Die Berechtigung wird vor der Versionsprüfung entschieden; ein nicht Berechtigter erhält nie einen Versionskonflikt (SPEC-009, SPEC-126).

### Use-Case: LH-FA-03 — Berechnung (Distributed: Auftrag aus dem Ereignis)
```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant E as Event Consumer
  participant Q as Calculation Use Case
  participant J as Job Repository
  participant O as Object Command API
  rect rgb(241,245,255)
    E->>Q: ObjectChanged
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
  participant H as Host-Anwendung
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
  participant K as Distributed Runner (je ausgeliefertem Betriebsadapter-Artefakt)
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

Zustände und Übergänge: SPEC-119 Nr. 3; Fehlerklassen und Ursachencodes: SPEC-139. Die manuelle Entscheidung über einen quarantänierten Auftrag (Wiederaufnahme oder Verwerfen) entscheidet die Policy-Komponente `ARC-006`; sie wird als Audit-Ereignis erfasst (SPEC-119 Nr. 3, SPEC-123).

## Security Architecture und Threat Modeling

Assets (A-01 bis A-10), Trust Boundaries (TB-01 bis TB-11) und Datenflüsse (DF-01 bis DF-18) sind in SPEC-112 und SPEC-115 definiert; diese Sicht führt sie nicht ein, sondern zeigt die Flüsse und nennt je Fluss die Boundary der Spezifikation. TB-07 ist keine Prozessisolierung (SPEC-112).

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
    PS -->|"DF-18 (TB-11)"| KM["ARC-062 Schlüsselverwaltung des Hosts"]
    PS -->|"DF-05 (TB-04)"| D
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Das Diagramm zeigt **logische** Flüsse; im Monolithen laufen B/C/E im selben Prozess, Distributed nutzt zusätzlich TB-06 für Netzwerk- und Brokergrenzen.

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

Die Invarianten sind keine eigenen Anforderungen der Sicht; die Tabelle ordnet jeder die Komponente und die Festlegung zu ([`LH-FA-14`](lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), [`LH-FA-15`](lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)).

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
| Ein Typmodul enthält nur Daten und keine Logik; Typen entstehen nicht zur Laufzeit | `ARC-063`, `ARC-001` | SPEC-253 Nr. 1 und Nr. 4, SPEC-019 |
| Das Schema ändert nur ein Migrationslauf des Betreibers mit eigener Rolle; ohne passendes Versionszeichen startet die Anwendung nicht | `ARC-064`, `ARC-065` | SPEC-257 Nr. 3 und Nr. 5 |

Risikokatalog: SPEC-113, SPEC-115 und SPEC-156.

### Security-Verifikationsarchitektur

`Threat Registry → Security Impact Review → Fixture Validator → Embedded/Distributed Runner → State/Audit/Outbox/Telemetry Oracles → JUnit + JSON Report → Release Gate`. Der JSON-Report ist autoritativ und bindet Commit und Artefakt-Digest; bei fehlendem Runner oder fehlenden Ergebnissen wird nicht freigegeben. Verträge: SPEC-051 bis SPEC-058.

## Maven-Modularisierung, BOM und Release-Architektur

Die Modulmatrix und die Abhängigkeitsrichtung je Artefakt legt SPEC-107 fest; welche Artefakte ein Release veröffentlicht, weist sein Release-Manifest aus (SPEC-059).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    BOM["ARC-028 blf-bom: Versionen veröffentlichter BLF-Artefakte"]
    EMB["ARC-020 blf-runtime-embedded"] --> CORE["ARC-018 gemeinsamer Engine-Kern"]
    DIST["ARC-021 blf-runtime-distributed (optional)"] --> CORE
    JDBC["ARC-027 blf-persistence-jdbc: optional"] --> API["BLF Ports / API"]
    KAFKA["ARC-027 blf-messaging-kafka: optional"] --> API
    CORE --> API
    BOM -.-> EMB
    BOM -.-> DIST
    BOM -.-> JDBC
    BOM -.-> KAFKA
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

**Gestrichelte BOM-Kanten sind ausschließlich Versionsverwaltung, keine Laufzeit- oder transitiven Modulabhängigkeiten.** Die Dependency-Richtung von Kern und Adaptern ist ausschließlich nach innen gerichtet. Consumer-Smoke und API-Kompatibilität: SPEC-063, SPEC-064; das BOM steuert nur BLF-Artefakte (SPEC-060).

## Software Supply Chain und Release-Vertrauensgrenze

Der Release-Prozess ist **Build/CI → aufgelöste Dependencies → JAR/POM → SBOM und Release-Manifest → Vulnerability-/Lizenzbewertung → Provenance/Signaturprüfung → Maven-Publikation**. `TB-08` und `TB-09` (SPEC-115) begrenzen ihn nach außen. Die Build-Pipeline gehört nicht zur Rule-Engine-Runtime; `ARC-030` bis `ARC-032` sind Build-/Release-Komponenten und koppeln den Framework-Kern nicht mit Scanner- oder Signatur-Abhängigkeiten.

Das Gate ist fail-closed (SPEC-073). Die Nachbewertung bereits veröffentlichter Releases nach späteren Advisories führt SPEC-115. Orakel: SPEC-116.

## SOLID und Architecture Fitness Functions

`ARC-033` bis `ARC-036` (§1) werden durch die Regelmatrix SPEC-111, die Modul-Abhängigkeitsregeln SPEC-061 und SPEC-076 sowie die Negativfixtures SPEC-082 geprüft. Statische Metriken ersetzen kein fachliches Designreview. Kundenspezifische Entscheidungen bleiben im autoritativen Business Logic Catalog; Connectoren bilden keine zweite Regel-Engine.

## E2E-Verifikationsarchitektur

`ARC-037` bis `ARC-040` (§1) bilden die Verifikationskette: einmal definierte Szenarien (`tests/e2e/`), zwei Runtime-Harnesses, ein kanonisches Orakel und das Gate. Verträge: SPEC-083 bis SPEC-090; E2E-010 prüft die Mandantentrennung der Single-Tenant-Installation (SPEC-085).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    F["ARC-037 Gemeinsame E2E-Fixtures"] --> E["ARC-038 Embedded Harness: JVM + DB + lokaler Worker"]
    F --> D["ARC-038 Distributed Harness: Services + DB + Broker (je ausgeliefertem Betriebsadapter-Artefakt)"]
    E --> O["ARC-039 Normalisierte fachliche Orakel"]
    D --> O
    O --> G["ARC-040 Paritätsvergleich + CI-Gate"]
    X["Kontrolliertes externes Zielsystem"] --> O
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

Inbound OIDC-Authentisierung (`Keycloak IdP → ARC-055 OIDC Adapter → SecurityContext → Host-Autorisierung`; der Abruf von Discovery und JWKS ist der Fluss DF-17 über TB-10, SPEC-091) und Outbound Provisionierung (`BLF-Auftrag/Outbox → ARC-050 Keycloak-Connector → Keycloak Admin API`) sind getrennte Vertrauensgrenzen mit separaten Credentials, Ports und Verantwortlichkeiten. Die BLF-Engine kennt keine Keycloak-REST- oder Realm-Modelle.

### ARC-042 — Modulgrenzen und Dependency Inversion

`blf-security-oidc` ist ein optionales Artefakt (generischer OIDC-Adapter); der Keycloak-Connector ist das Connector-Artefakt `open-iam-connector-keycloak` (SPEC-110) und gehört nicht in den BLF-BOM. Adapter hängen von generischen Ports ab, und vom Kern führt keine Kante zum Keycloak-Adapter; die Engine trägt kein Keycloak-SDK als transitive Pflichtabhängigkeit (SPEC-061, SPEC-137).

### ARC-043 — Provisionierungszustandsmaschine

Die Provisioning-Komponente (`ARC-005`) führt Zustände, Übergänge und persistierte Felder nach SPEC-119 Nr. 3 für alle Zielfamilien gleichermaßen.

### ARC-044 — Testgrenzen und Runtime-Parität

Generische Framework-E2E bleiben von Keycloak und den übrigen Zielfamilien unabhängig. Die IAM-/IGA-Host-E2E gegen echte Zielinstanzen (SPEC-117, SPEC-151 bis SPEC-154) prüfen jede ausgelieferte Runtime-Komposition, Negativfälle und Recovery. Reale Secrets erscheinen weder in JUnit-XML noch in JSON-Evidenz.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    KC["ARC-016 Keycloak IdP"] --> OIDC["ARC-055 Optionaler OIDC Adapter"]
    OIDC --> HOST["ARC-046 IAM-/IGA-Host + Fachautorisierung"]
    HOST --> BLF["ARC-018 Generische BLF Engine"]
    BLF --> OUT["ARC-005 Outbox + Provisionierungsauftrag"]
    OUT --> PRT["ARC-049 Provisionierungs-Port"]
    PRT --> CON["ARC-050 Keycloak-Connector"]
    CON --> API["ARC-017 Keycloak Admin REST API"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

## Provisionierungsziele — Connector-Familien (ARC-049 bis ARC-054)

Alle Connectoren erfüllen denselben Vertrag am Port `ARC-049` (SPEC-137) und durchlaufen dieselbe Sequenz (§4, Provisionierung) und dieselbe Zustandsmaschine (`ARC-043`). Je Ziel gibt es einen Connector als optionalen Driven Adapter, nach Zielfamilie gegliedert (bei Cloud und Infrastruktur sechs Connectoren, je Ziel ein Connector-Artefakt, `ARC-053` bezeichnet die Familie; ein Artefakt kann mehrere Ausprägungen eines Ziels tragen, etwa `jdbc:<Produkt>`); das System ist ausschließlich Client des Ziels. Die Familien-Festlegungen stehen in SPEC-142 bis SPEC-149, die Artefaktkandidaten und Abhängigkeitsregeln in SPEC-150.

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

Die Richtung ist nach innen: Connectoren kennen den Port, der Port kennt keinen Connector; Client-Bibliotheken der Ziele liegen allein im jeweiligen Connector-Artefakt (SPEC-150). Entscheidungslogik gehört in den Katalog, nicht in einen Connector (SPEC-137).

## Lebenszyklus der Identität — ARC-059 und ARC-060

Eine Identität hat den Zustand `ACTIVE`, `DISABLED` (mit Grund der Deaktivierung) oder `DELETED`; `ARC-059` führt Zustand und Übergänge, `ARC-060` löst die zeitgesteuerten Übergänge aus. Zustand und Grund bestimmen den Sollzustand der Konten in den Zielen; die Connectoren erhalten nur den Sollzustand, nie den Grund (SPEC-225). Die Übergänge und ihre Berechtigungen stehen in SPEC-224 Nr. 3, die Zeitsteuerung in SPEC-226.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
stateDiagram-v2
  [*] --> ACTIVE
  state "DISABLED mit LEFT" as DLEFT
  state "DISABLED mit TEMPORARY_ABSENCE" as DTEMP
  state "DISABLED mit SECURITY_HOLD" as DHOLD
  ACTIVE --> DLEFT : Deaktivieren
  ACTIVE --> DTEMP : Deaktivieren
  ACTIVE --> DHOLD : Deaktivieren
  DTEMP --> DLEFT : Grund wechseln
  DTEMP --> DHOLD : Grund wechseln
  DHOLD --> DLEFT : Grund wechseln (Security Owner)
  DLEFT --> ACTIVE : Reaktivieren
  DTEMP --> ACTIVE : Reaktivieren, Rückkehrdatum (System)
  DHOLD --> ACTIVE : Aufheben (Security Owner)
  DLEFT --> DELETED : Löschfrist abgelaufen (System)
  DELETED --> ACTIVE : Reaktivieren (neue Konten)
```

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    LSC["ARC-060 Zeitsteuerung"] -->|"fälliger Übergang, Auslöser System"| LCY["ARC-059 Lebenszyklus der Identität"]
    HOSTC["ARC-007 Driving Adapter: Befehl eines Principals"] --> LCY
    LCY -->|"Datensatz, Audit, Outbox, Aufträge in einer Transaktion"| D[("ARC-013 Persistenz")]
    LCY --> AUD["ARC-056 Audit-Komponente"]
    D --> RLY["ARC-057 Outbox-Relay"]
    RLY --> PROV["ARC-005 Provisioning-Komponente: Sollzustand aus Zustand und Grund"]
    PROV --> PORT["ARC-049 Provisionierungs-Port: nur Sollzustand"]
    PORT --> CON["ARC-050 bis ARC-054 Connector"]
    CON --> T["ARC-017 Zielsystem"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

## Pseudonymisierung — ARC-061 und ARC-062

Die Deklaration am Typ (`ARC-063`) legt fest, ob ein Textattribut pseudonymisiert wird (stabil oder rückführbar); `ARC-061` ersetzt den Klartext in der Transaktion der Mutation durch eine Form und ruft dafür die Schlüsselverwaltung des Hosts (`ARC-062`) und, bei rückführbaren Pseudonymen, den Tresor in derselben Datenhaltung auf. Die Schlüssel verlassen `ARC-062` nicht; Verfahren, Formen und Parameter stehen in SPEC-235 bis SPEC-237, die Grenzen für Regeln und Abfragen in SPEC-238. Die Komponente gehört zum generischen Kern und kennt keine IAM-Module (SPEC-107).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    V["ARC-008 Use Case: Schema-Validierung am Klartext"] -->|"pseudonymize"| PSY["ARC-061 Pseudonymisierung"]
    PSY -->|"MAC, Siegelung, Zufall"| KMS["ARC-062 Schlüsselverwaltung des Hosts"]
    PSY -->|"Tresoreintrag (rückführbar)"| D[("ARC-013 Persistenz: Objektzustand und Tresor")]
    PSY --> E["ARC-018 Business Logic Engine: Regeln auf dem Zustand mit Formen"]
    E -->|"Objekt, Audit, Outbox, Aufträge nur mit Formen"| D
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Die Rückführung auf Anforderung braucht zwei verschiedene Principals; im Pfad des Auftrags löst die Provisioning-Komponente die Attribute der Abbildung im Speicher des Versuchs auf, der Connector erhält nur den Klartext des Aufrufs und hat weder Schlüssel noch Tresor (SPEC-239).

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

## Typregistrierung und Persistenzschema — ARC-063 bis ARC-065

Der Host deklariert Objekttypen und Felder typisiert in einem Typmodul (`ARC-063`). Beim Start registriert die
Typregistratur (`ARC-001`) die Typen, leitet daraus je Typ einen unveränderlichen Snapshot ab und vergleicht ihn mit dem
aktiven; der Persistenzadapter (`ARC-064`) leitet aus den Snapshots die Schemadatei ab und prüft das Versionszeichen der
Datenbank. Das Migrationswerkzeug (`ARC-065`) ändert das Schema nur im Betrieb und im Build, nie im Prozess der
Anwendung. Verfahren, Typabbildung und Kompatibilitätsklassen stehen in SPEC-253 bis SPEC-257; Typen zur Laufzeit
anzulegen oder zu ändern ist nicht vorgesehen, die Typregistratur ist nur lesend einsehbar (SPEC-019).

Der zeitliche Ablauf hat drei Phasen mit je einem eigenen Akteur. Im Build leitet der Build die Schemadatei und die
Snapshots ab und prüft sie ohne Datenbank; im Release oder Deployment führt der Betreiber, in der Regel über seine
Pipeline, mit der Migrationsrolle die Änderung aus und schreibt das Versionszeichen; beim Start liest die Anwendung mit
ihrer Betriebsrolle nur dieses Zeichen. Die Anwendung erzeugt die Schemadatei nie selbst und führt sie nie aus; sie
besitzt keine DDL-Rechte. Die Schritte stehen in SPEC-256 (Ableitung der Schemadatei) und SPEC-257 (Migrationsablauf,
Rollen und Nachweise).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant T as ARC-063 Typmodule
  participant B as Build
  participant P as Betreiber / Pipeline (DDL-Rolle)
  participant W as ARC-065 Migrationswerkzeug
  participant D as ARC-013 Persistenz
  participant A as Anwendung (Betriebsrolle)
  rect rgb(241,245,255)
    Note over T,B: Phase 1 - Build
    B->>T: Typmodule lesen
    B->>B: make schema-derive: Snapshots, Digest und Schemadatei (d-migrate) ableiten
    B->>B: make schema-check: Prüfung ohne Datenbank
  end
  rect rgb(255,247,214)
    Note over P,D: Phase 2 - Release und Deployment
    P->>W: make schema-plan: Plan und Rollback erzeugen
    P->>W: make schema-migrate: Migration ausführen, danach Vergleich
    W->>D: DDL mit der Migrationsrolle
    P->>D: Versionszeichen in blf_schema_state schreiben
    P->>P: Schemadatei, Plan-Artefakt und Bericht in den Release-Nachweis
  end
  rect rgb(232,245,233)
    Note over A,D: Phase 3 - Start der Anwendung
    A->>T: Typmodule registrieren, Snapshots ableiten
    A->>D: nur das Versionszeichen lesen (kein DDL, kein Schreibzugriff)
    alt Zeichen fehlt oder weicht vom abgeleiteten Digest ab
      A-->>A: Bootstrap-Fehler, fail-closed
    else passend
      A->>A: Typen aktiv, Betrieb mit Betriebsrolle
    end
  end
```

Die Registrierung beim Start (dritte Phase) im Einzelnen:

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant B as Betrieb
  participant W as ARC-065 Migrationswerkzeug
  participant D as ARC-013 Persistenz
  participant H as Host-Start (Bootstrap)
  participant R as ARC-001 Typregistratur
  participant S as ARC-064 Schemaprüfung
  rect rgb(241,245,255)
    B->>W: Plan, Migration und Vergleich mit der Schemadatei
    W->>D: DDL mit der Migrationsrolle
    B->>D: Versionszeichen schreiben
    H->>R: Typmodule (ARC-063) laden und registrieren
    R->>R: Deklaration prüfen, Snapshots und Versionen ableiten
    R->>S: Schemadatei ableiten, Versionszeichen prüfen
    S->>D: Versionszeichen lesen (ohne DDL)
    alt Versionszeichen fehlt oder weicht ab
      S-->>H: Bootstrap-Fehler, keine Schreibzugriffe
    else passend
      R->>R: gegen aktiven Snapshot klassifizieren
      alt inkompatibel ohne Strategie oder früherer Stand
        R-->>H: Registrierung abgewiesen (fail-closed)
      else kompatibel oder mit Strategie und Freigabe
        R->>D: Snapshots veröffentlichen (eine Transaktion)
        R-->>H: Typen aktiv
      end
    end
  end
```

## Open IAM Library-First — ARC-045 bis ARC-048

### ARC-045 — Produkt- und Modulgrenze

`open-iam` ist das **einbettbare IAM-/IGA-Framework** als Hauptprodukt. Der generische BLF-Kern ist eine wiederverwendbare interne Architekturschicht mit eigenständig veröffentlichbaren Artefakten; IAM-/IGA-Libraries sind ebenfalls eigenständig konsumierbar. Eine Rückabhängigkeit von BLF auf IAM gibt es nicht (SPEC-061, SPEC-106).

### ARC-046 — Host-owned Embedded Composition

Die Hostanwendung besitzt Prozess, Lebenszyklus, Transaktions-/UoW-Einbindung und technische Adapter. IAM-Libraries exponieren typisierte Ports und Use Cases. Embedded setzt weder einen zentralen IAM-Server noch HTTP-Loopback, Spring, Kafka, Kubernetes, Temporal oder Keycloak voraus (SPEC-101).

### ARC-047 — Server und Distributed als Adapter

Ein optionaler Betriebsadapter (`open-iam-server` bzw. Distributed Runtime) exponiert dieselben IAM-Use-Cases. Er setzt die Use-Cases um; die Geschäftslogik liegt im Katalog (SPEC-102). Konforme Runtime-Kompositionen teilen die Rule-/Process-Engine und IAM-Fachverträge.

### ARC-048 — Publikations- und Testgrenze

IAM-BOM und BLF-BOM sind getrennte Versionierungskataloge mit expliziter Kompatibilitätspolitik. Externe Kotlin-/Java-Consumer, ABI-/Dependency-Gates und die E2E jeder ausgelieferten Runtime prüfen die Produktgrenze. `open-iam-server` ist keine zwingende Abhängigkeit der Libraries.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    HOST["ARC-046 Kotlin/Java Host Application"] --> IAM["ARC-045 Open IAM Library API"]
    IAM --> DOMAIN["Identity / Access / Governance / Provisioning"]
    DOMAIN --> BLF["ARC-018 Generic BLF Engine / Catalog (ARC-019)"]
    IAM -. optional .-> SERVER["ARC-047 Server / Distributed Adapter"]
    DOMAIN --> PORTS["Persistence / Audit Ports und ARC-049 Connector-Port"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

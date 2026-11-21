# Architektur — Business Logic Framework mit Embedded und Distributed Runtime

**Status:** Aktiv. **Letzte Änderung:** 2026-11-21.

**Rolle:** Sicht-Stratum — *keine* eigenen Anforderungen, derivativ. Regeln:
Baseline-Regelwerk `modul-03-spec.md` §Ziel-Form: Architektur-Sicht.

**Hard Rule:** Diese Datei enthält *keine* Wellen, Slices, Commit-Hashes
oder Closure-Daten, **keine ADR-Bezüge** und **keine Historie**: `Letzte Änderung`
oben ist ein Frische-Marker, kein Protokoll.

---

## Architekturgrundsatz

Der **Kotlin/JVM-Framework-Kern** ist unabhängig von IAM, Spring Boot/Ktor, Persistenz, OTel, Kubernetes und Netzwerktransport. Er enthält deklaratives Objekt-/Regelmodell und gemeinsame Auswertungssemantik. **Embedded** (vollwertiger modularer Monolith) und **Distributed** (Microservices auf Kubernetes) sind gleichwertige Betriebsmodelle. Ein logisch zentraler Regelkatalog veröffentlicht unveränderliche Snapshots; lokale Auswertung ist zulässig. Kundenspezifische Entscheidungen werden nicht in Connectoren oder externen Business-Services implementiert.

## 1. Komponenten-Übersicht

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TB
  subgraph BGBOX[" "]
    API[Driving Adapter: REST / Kafka- und Temporal-Kandidaten / Worker]
    UC[Application: Driving Ports und Use Cases]
    DOM[Domain: Objekte, Regeln, Invarianten]
    DP[Driven Ports]
    PG[Driven Adapter: Persistenz / Outbox]
    EXT[Driven Adapter: Connector / Workflow Client]
    API --> UC
    UC --> DOM
    UC --> DP
    PG --> DP
    EXT --> DP
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

| ID        | Komponente                                                      | Rolle                                                     |
| --------- | --------------------------------------------------------------- | --------------------------------------------------------- |
| `ARC-001` | Metadata-Komponente (embedded) / Metadata Service (distributed) | Schemaentwurf, Validierung, unveränderliche Snapshots     |
| `ARC-002` | Object-Komponente / Object Service                              | Autoritative Objekt-/Relationsmutation und Outbox         |
| `ARC-003` | Calculation-Komponente / Calculation Service                    | Abhängigkeitsgraph, persistente Recalculation Jobs        |
| `ARC-004` | Process-Komponente / Process Service                            | Deklarative Prozesse und langlebige Ausführung            |
| `ARC-005` | Provisioning-Komponente / Provisioning Service                  | Soll-/Ist-Abgleich und Connector-Steuerung                |
| `ARC-006` | Policy-Komponente / Policy Service                              | Fachliche Autorisierung                                   |
| `ARC-007` | Driving Adapter                                                 | REST, Consumer, Worker ruft Driving Ports auf             |
| `ARC-008` | Application/Domain                                              | Use Cases, Invarianten und fachliche Modelle              |
| `ARC-009` | Driven Adapter                                                  | Implementiert Persistenz-, Messaging- und Connector-Ports |
| `ARC-010` | Bootstrap                                                       | Dependency Injection und technische Konfiguration         |
| `ARC-018` | Business Logic Framework Core | IAM-unabhängige Kotlin-Bibliothek, Domain/Rules/Dependencies |
| `ARC-019` | Business Logic Catalog | Autoritative Regeldefinitionen, atomare Veröffentlichung, lokale Snapshots |
| `ARC-020` | Embedded Runtime | In-Process-Driving-Ports, lokale Worker, UnitOfWork und Persistenzadapter |
| `ARC-021` | Distributed Runtime | Service-Bootstrap, Remote-Adapter, Messaging, verteilte Worker |
| `ARC-022` | Conformance Suite | Gemeinsame Fixtures und Vergleich kanonischer fachlicher Ergebnisse |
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
| `ARC-034` | Port Contracts | Versionierte Port-Contracts mit identischen fachlichen Invarianten und gemeinsamen Tests für Embedded und Distributed |
| `ARC-035` | Architecture Fitness Functions | CI-Gates für Modulgraph, SOLID-Heuristiken, Port-Contracts und ABI-Kompatibilität |
| `ARC-036` | Designreview und Ausnahmen | Fachliche SOLID-Beurteilung und befristete, begründete Ausnahmen |
| `ARC-037` | E2E-Szenariokatalog | Generische, einmal definierte fachliche Abläufe und Assertions ohne IAM-Domänenobjekte |
| `ARC-038` | E2E-Runtime-Harness | Zwei Adapter: Embedded mit lokaler Transaktion/Outbox, Distributed mit Services, Broker und Worker |
| `ARC-039` | Kanonisches fachliches Orakel | Objektzustand, Regelentscheidung, Audit, Outbox, Prozessstatus, Snapshot und externe Effekte |
| `ARC-040` | E2E-Gate | JUnit-/JSON-Nachweise, Runtime-Paritätsvergleich, Fail-Closed bei fehlender Abdeckung |

## 2. Schichten und Constraints

| Komponente(n) | Schicht     | Verantwortlichkeit          | Darf importieren                  | Darf NICHT importieren                |
| ------------- | ----------- | --------------------------- | --------------------------------- | ------------------------------------- |
| `ARC-008`     | Domain      | Reine Kotlin-Fachregeln     | Kotlin/JDK, eigene Domain-Typen   | Framework, Datenbank, Transport, OTel |
| `ARC-008`     | Application | Use Cases und Port-Verträge | Domain                            | Konkrete Adapter, Framework           |
| `ARC-007`     | Driving     | Transport zu Use Case       | Driving Ports, DTO-Mapping        | Persistenzadapter direkt              |
| `ARC-009`     | Driven      | Implementiert Driven Ports  | Ports, Domain, Technik            | Driving Adapter                       |
| `ARC-010`     | Bootstrap   | Verdrahtung                 | Alle für DI erforderlichen Module | Fachregeln implementieren             |

`ARC-018` darf ausschließlich Kotlin/JDK und interne generische Domain-Module importieren; keine IAM-Modelle, DI-Frameworks, HTTP-Clients, Datenbank- oder OTel-Bibliotheken. `ARC-019` definiert Ports und Snapshots, aber keinen verpflichtenden zentralen Remote-Service. `ARC-020` und `ARC-021` sind Kompositionen **derselben** fachlichen Engine, nicht zwei Implementierungen der Geschäftsregeln.

Abhängigkeiten sind compile-time nach innen gerichtet. Ein Temporal Worker kann Driving Adapter sein, ein Temporal Client Driven Adapter. Gleiches gilt für Kafka Consumer/Producer. Im Distributed-Modus besitzen Services eigene Transaktionsgrenzen; die Object-Komponente ist der einzige autoritative Writer für Objekt- und Relationszustand (SPEC-034). Im Monolithen besitzt dieselbe Komponente die Mutation innerhalb einer lokalen UnitOfWork.

## 3. Externe Abhängigkeiten

| ID        | System/Schnittstelle                         | Rolle                                                      | Substituierbarkeit                                       |
| --------- | -------------------------------------------- | ---------------------------------------------------------- | -------------------------------------------------------- |
| `ARC-011` | Kubernetes                                   | Deployment und Skalierung **nur der Distributed Runtime**  | Nicht erforderlich für Embedded Runtime                  |
| `ARC-012` | OpenTelemetry Collector                      | OTLP-Empfänger für Telemetrie                              | Exportziele konfigurierbar                               |
| `ARC-013` | Relationale Persistenz (PostgreSQL Kandidat) | Transaktionale Objekt- und Outbox-Speicherung              | Adapter austauschbar, Migration aufwendig                |
| `ARC-014` | Messaging (Kafka Kandidat)                   | Asynchrone Eventverteilung in Distributed Runtime          | Im Monolithen persistente lokale Queue; kein Brokerzwang |
| `ARC-015` | Workflow Engine (Temporal Kandidat)          | Optionale Durable-Prozessausführung in Distributed Runtime | Embedded: persistenter lokaler Prozessadapter            |
| `ARC-016` | Identity Provider (OIDC)                     | Authentifizierung                                          | Standardprotokoll                                        |
| `ARC-017` | Provisionierungs-Zielsysteme (Umfang offen)  | Provisionierungsziele                                      | Connector-spezifisch                                     |

## Betriebsmodelle und Datenbesitz

| Merkmal               | Embedded Runtime (`ARC-020`)         | Distributed Runtime (`ARC-021`)                                      |
| --------------------- | ------------------------------------ | -------------------------------------------------------------------- |
| Framework             | JVM-Bibliothek im Host               | Dieselbe JVM-Bibliothek in fachlichen Services                       |
| Driving               | In-Process-API; REST optional        | REST/gRPC/Consumer als Driving Adapter                               |
| Driven                | Lokale UnitOfWork, persistente Queue | Transaktionale Outbox, Broker/Worker                                 |
| Schema/Regeln         | Gepinnter lokaler Snapshot           | Identischer gepinnter Snapshot pro Auswertung                        |
| Konsistenz            | Lokale ACID-Transaktion              | ACID nur innerhalb Object-Service-Grenze, sonst eventual consistency |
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
  participant P as Driven Repository Port
  participant O as Driven Outbox Port
  rect rgb(241,245,255)
    C->>D: PATCH /v1/objects/{id} + If-Match
    D->>U: UpdateObject(command)
    U->>P: load + optimistic version check
    U->>U: policy, schema, invariants
    U->>P: save(object) + audit
    U->>O: append(ObjectChanged)
    Note over P,O: Gleiche lokale Transaktion
    U-->>D: updated version
    D-->>C: 200 / 409
  end
```

### Use-Case: LH-FA-03 — Berechnung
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

### Use-Case: LH-FA-09 / LH-FA-10 — Embedded Runtime
```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant H as Host-Anwendung
  participant D as Driving In-Process Port
  participant U as Application Use Case
  participant E as Business Logic Engine
  participant T as UnitOfWork Driven Port
  participant Q as Persistente lokale Queue
  rect rgb(241,245,255)
    H->>D: updateObject(command)
    D->>U: execute(command, pinnedSnapshot)
    U->>E: validate and decide
    E-->>U: decision + effects
    U->>T: begin transaction
    U->>T: save object + audit + outbox + queue task
    U->>T: commit
    T-->>U: committed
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
  participant K as Distributed Runner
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

## Security Architecture und Threat Modeling

**Assets:** Identitäts-/Berechtigungsdaten (A-01), Regelpakete und Metadaten (A-02), Connector-Credentials (A-03), Provisionierungsaufträge (A-04), fachlicher Audit (A-05), Service-Identitäten (A-06).

**Trust Boundaries:** TB-01 Anwender/Studio → API; TB-02 Host/Driving Adapter → Framework Use Case; TB-03 Rule Catalog → Runtime Snapshot; TB-04 Object-Komponente → persistente Daten/Outbox; TB-05 Provisioning Adapter → externe Zielsysteme; TB-06 (nur Distributed) Service → Service/Broker; TB-07 (nur Embedded) untrusted Integrationscode → gemeinsame JVM. **TB-07 ist keine echte Prozessisolierung:** Gradle-Module und hexagonale Ports sind keine Sandbox.

### Data Flow Diagram — gemeinsamer fachlicher Datenfluss

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    A["Anwender / Konfigurationsstudio"] -->|"DF-01: authentisierter Command"| B["Driving Adapter"]
    B -->|"DF-02: verifizierter Kontext"| C["Application Use Case"]
    P["Rule Catalog / Freigabe"] -->|"DF-03: freigegebener Snapshot + Digest"| E["Business Logic Engine"]
    C -->|"DF-04: Auswertung"| E
    C -->|"DF-05: atomare Mutation / Audit / Outbox"| D[("Persistenz")]
    D -->|"DF-06: persistenter Auftrag"| W["Prozess- / Connector-Adapter"]
    W -->|"DF-07: minimal berechtigte Aktion"| T["Externes Zielsystem"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Trust Boundaries werden in SPEC-112 den DF-IDs explizit zugeordnet. Das Diagramm zeigt **logische** Flüsse; im Monolithen laufen B/C/E im selben Prozess, Distributed nutzt zusätzlich TB-06 für Netzwerk-/Brokergrenzen.

### Data Flow Diagram — Distributed Runtime

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    S1["Object Service"] -->|"DF-08: Outbox-Event"| M["Broker"]
    M -->|"DF-09: Event"| S2["Worker Service"]
    K["Katalog / Snapshot Distribution"] -->|"DF-10: versionierter Snapshot"| S2
    S2 -->|"DF-11: idempotente technische Aktion"| X["Zielsystem"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

### Security Invariants

Die Invarianten sind keine eigenen Anforderungen der Sicht; sie stellen die Festlegungen aus [`LH-FA-14`](lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), [`LH-FA-15`](lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), `SPEC-040` bis `SPEC-043` und `SPEC-119` dar.

1. `ARC-025` setzt `SPEC-041` um: Aktivierung erfolgt erst nach validierter Version, unveränderlichem Digest und berechtigter Freigabe durch einen vom Ersteller getrennten Freigeber.
2. `ARC-026` setzt `SPEC-042` um: Mutationen laufen mit verifiziertem Principal-Kontext und Autorisierung im Use Case; ein Driving Adapter reicht keine ungeprüften Claims durch.
3. Deklarative Regeln führen weder Kunden-Kotlin, SQL, Shell, Reflection noch Netzwerk-I/O aus, und die Evaluierung läuft unter Budget (`SPEC-119`, `SPEC-043`).
4. Connectoren erhalten nur die notwendigen Rechte und Secrets, und eingehende Daten gelten als unvertrauenswürdig (`SPEC-119`).
5. Audit und OTLP-Telemetrie sind getrennt; Secrets und Token erscheinen nicht in Logs, Traces oder Decision Traces (`SPEC-029`).
6. Replay und Duplikate bewirken keine zusätzlichen fachlichen Berechtigungen, und die Distributed Runtime authentisiert Service-Identitäten (`SPEC-053`, `SPEC-057`).
7. Neue Datenflüsse, Berechtigungen, Regeloperatoren oder Trust Boundaries lösen einen Threat-Model-Review aus, und hohe/kritische Restrisiken brauchen eine genehmigte, befristete Ausnahme (`SPEC-040`, `SPEC-056`, `SPEC-114`).

**Risikokatalog und Kontrollen:** SPEC-113 ist die nachvollziehbare Quelle der Threat-IDs. Konkrete Ressourcenbudgets, kryptografische Vertrauensanker und Freigabe-Workflows sind vor Implementierungsabnahme festzulegen.

### Security-Verifikationsarchitektur

`Threat Registry → Security Impact Review → Fixture Validator → Embedded/Distributed Runner → State/Audit/Outbox/Telemetry Oracles → JUnit + JSON Report → Release Gate`. Der JSON-Report ist autoritativ, bindet Commit und Artefakt-Digest und wird auf Vollständigkeit sowie `PASS` je Pflichtfall geprüft. Bei fehlendem Runner oder fehlenden Ergebnissen wird nicht freigegeben. Die exakten Verträge stehen in `SPEC-051` bis `SPEC-058`.

## Maven-Modularisierung, BOM und Release-Architektur

Die **Maven-Publikationsstruktur ist ein Vorschlag**. Die detaillierte, maschinenprüfbare Zielmatrix steht in SPEC-107.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    BOM["blf-bom: Versionen veröffentlichter BLF-Artefakte"]
    EMB["blf-runtime-embedded"] --> CORE["gemeinsamer Engine-Kern"]
    DIST["blf-runtime-distributed"] --> CORE
    JDBC["blf-persistence-jdbc: optional"] --> API["BLF Ports / API"]
    KAFKA["blf-messaging-kafka: optional"] --> API
    CORE --> API
    BOM -.-> EMB
    BOM -.-> DIST
    BOM -.-> JDBC
    BOM -.-> KAFKA
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

**Gestrichelte BOM-Kanten sind ausschließlich Versionsverwaltung, keine Laufzeit- oder transitiven Modulabhängigkeiten.** Die reale Kern- und Adapter-Dependency-Richtung ist ausschließlich nach innen gerichtet; keine technische Integration darf in den generischen Kern zurückreferenziert werden. Vor der Veröffentlichung laufen externe Maven-/Gradle-Consumer-Smoke-Tests (`SPEC-064`) und eine API-Kompatibilitätsprüfung (`SPEC-063`). Das BOM steuert nur BLF-Artefakte und ersetzt keine fremden BOMs.

## Software Supply Chain und Release-Vertrauensgrenze

Der Release-Prozess ist **Build/CI → aufgelöste Dependencies → JAR/POM → SBOM und Release-Manifest → Vulnerability-/Lizenzbewertung → Provenance/Signaturprüfung → Maven-Publikation**. `TB-08` trennt Build-/CI-Identität und externes Artefakt-Repository; `TB-09` trennt fremde Dependency-Repositories/Advisory-Daten vom vertrauenswürdigen Release-Gate. Die Build-Pipeline gehört nicht zur Rule-Engine-Runtime. `ARC-030` bis `ARC-032` sind Build-/Release-Komponenten und dürfen den Framework-Kern nicht mit Scanner- oder Signatur-Abhängigkeiten koppeln.

**Fail-closed:** Unvollständige SBOM, nicht zuordenbare Digests, fehlende/ungültige Provenance, ungeklärte Lizenz-/Schwachstellenverstöße oder abgelaufene Ausnahmen blockieren die Veröffentlichung (SPEC-073). Release-Scanergebnisse sind Momentaufnahmen; spätere Advisories erfordern erneute Bewertung. Siehe SPEC-115 und SPEC-116.


## SOLID und Architecture Fitness Functions

`ARC-033` definiert den **gerichteten Modulgraphen**: `blf-api` und generische Domain-Module dürfen keine Adapter-, Spring-, Kafka-, Kubernetes- oder IAM-Abhängigkeiten besitzen; Runtimes und Adapter hängen von Ports ab, nicht umgekehrt. `ARC-034` definiert **versionierte Port-Contracts** mit identischen fachlichen Invarianten und gemeinsamen Tests für Embedded und Distributed. `ARC-035` definiert **Architecture Fitness Functions** und CI-Gates für Modulgraph, SOLID-Heuristiken, Port-Contracts und ABI-Kompatibilität. `ARC-036` definiert **Designreview und befristete Ausnahmen**; statische Metriken sind kein Ersatz für fachliche SOLID-Beurteilung.

Die verbindliche Matrix steht in SPEC-111. Kundenspezifische fachliche Entscheidungen bleiben im autoritativen Business Logic Catalog; Connectoren dürfen keine zweite Regel-Engine bilden.


## E2E-Verifikationsarchitektur

`ARC-037` ist der **generische Szenariokatalog** (`tests/e2e/`): einmal definierte fachliche Abläufe und Assertions, ohne IAM-Domänenobjekte. `ARC-038` sind zwei Runtime-Harness-Adapter: Embedded mit echter lokaler Transaktion/Outbox ohne Clusterpflicht und Distributed mit Services, Broker, Worker und optionalem Kubernetes-Deployment-Smoke. `ARC-039` ist das **kanonische fachliche Orakel** für Objektzustand, Regelentscheidung, Audit, Outbox, Prozessstatus, Snapshot und externe Effekte; technische Event-Reihenfolgen werden nicht fälschlich gleichgesetzt. `ARC-040` ist das **E2E-Gate** mit JUnit-/JSON-Nachweisen, Runtime-Paritätsvergleich und Fail-Closed bei fehlender Abdeckung.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    F["Gemeinsame E2E-Fixtures"] --> E["Embedded Harness: JVM + DB + lokaler Worker"]
    F --> D["Distributed Harness: Services + DB + Broker"]
    E --> O["Normalisierte fachliche Orakel"]
    D --> O
    O --> G["Paritätsvergleich + CI-Gate"]
    X["Kontrolliertes externes Zielsystem"] --> O
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Die E2E-Harnesses nutzen dieselben Rule-Package-Versionen und initialen Daten; sie prüfen fachliche Parität, nicht identische technische Laufzeiten. IAM-spezifische JML-/UI-Tests gehören in die Host-Anwendung. E2E-010 bleibt bis zur Entscheidung des Mandantenmodells `BLOCKED`. Details: `SPEC-083` bis `SPEC-090`.


## 5. Fehlermodelle und Resilienz

Die Sicht stellt die Festlegungen aus `SPEC-026`, `SPEC-094` und `SPEC-119` dar.

- Lokale Datenbanktransaktion für Objektzustand, Relationsänderung, fachlichen Audit und Outbox.
- Asynchrone Zustellung mindestens einmal; Consumer sind idempotent (`SPEC-094`).
- Optimistic Locking bei konkurrierenden Commands; fachlicher Konflikt statt Last-Write-Wins.
- Backoff, Dead-Letter-/Quarantäne-Zustand und manuelle Wiederaufnahme für dauerhafte Fehler.
- Schema-Snapshots versioniert und lokal verfügbar; keine synchrone Metadata-Service-Abhängigkeit pro Schreibzugriff.
- OTel-Collector-Ausfall darf fachliche Transaktionen nicht blockieren.
- Kundendefinierte Ausdrücke haben strenge Typ-, Tiefen- und Laufzeitlimits.

- Fehlender gepinnter Regel-Snapshot: keine fachliche Mutation, expliziter Fehler; kein stiller Wechsel auf neueste Version.
- Embedded Runtime: Der Persistenzadapter committet Mutation, Audit, Outbox und Auftrag atomar (`SPEC-026`); der Wiederanlauf erzeugt keine doppelte fachliche Wirkung.
- Distributed Runtime: Keine globale ACID-Garantie; fachliche Konvergenz durch versionierte Commands und idempotente Consumer.
- Regelveröffentlichung: atomarer Snapshot; laufende Auswertungen behalten ihre Version.
- Konformitätslauf: Zeitüberschreitung oder fachlicher Diff führt zu fehlgeschlagenem Gate.

## OIDC- und Keycloak-Integrationsarchitektur

### ARC-041 — Zwei unabhängige Trust Boundaries

Inbound OIDC-Authentisierung (`Keycloak IdP → OIDC Adapter → SecurityContext → Host-Autorisierung`) und Outbound Provisionierung (`BLF-Auftrag/Outbox → IAM-Keycloak-Connector → Keycloak Admin API`) sind getrennte Vertrauensgrenzen mit separaten Credentials, Ports und Verantwortlichkeiten. Die BLF-Engine kennt keine Keycloak-REST- oder Realm-Modelle.

### ARC-042 — Modulgrenzen und Dependency Inversion

`blf-security-oidc` ist ein optionaler generischer Kandidat; `iam-connector-keycloak` gehört zur Host-Anwendung, nicht in den BLF-BOM. Adapter hängen von generischen Ports ab; keine Rückkante vom Kern zum Keycloak-Adapter. Kein Keycloak-SDK als transitive Pflichtabhängigkeit der Engine.

### ARC-043 — Provisionierungszustandsmaschine

Zustände, Übergänge und die persistierten Felder legt `SPEC-119` fest; die Sicht zeigt die Komponente, die sie führt.

### ARC-044 — Testgrenzen und Runtime-Parität

Generische Framework-E2E bleiben Keycloak-unabhängig. IAM-/IGA-Host-E2E gegen echte Keycloak-Testinstanz prüfen beide Runtime-Kompositionen, Token-Negativfälle und Recovery. Reale Secrets dürfen weder in JUnit-XML noch JSON-Evidenz erscheinen.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    KC[Keycloak IdP] --> OIDC[Optionaler OIDC Adapter]
    OIDC --> HOST[IAM-/IGA-Host + Fachautorisierung]
    HOST --> BLF[Generische BLF Engine]
    BLF --> OUT[Outbox + Provisionierungsauftrag]
    OUT --> CON[IAM Keycloak Connector]
    CON --> API[Keycloak Admin REST API]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```


## Open IAM Library-First — ARC-045 bis ARC-048

### ARC-045 — Produkt- und Modulgrenze

`open-iam` ist das **einbettbare IAM-/IGA-Framework** als Hauptprodukt. Der generische BLF-Kern ist eine wiederverwendbare interne Architekturschicht mit eigenständig veröffentlichbaren Artefakten; IAM-/IGA-Libraries sind ebenfalls eigenständig konsumierbar. Keine BLF→IAM-Rückabhängigkeit.

### ARC-046 — Host-owned Embedded Composition

Die Hostanwendung besitzt Prozess, Lebenszyklus, Transaktions-/UoW-Einbindung und technische Adapter. IAM-Libraries exponieren typisierte Ports und Use Cases. Embedded darf keinen zentralen IAM-Server, HTTP-Loopback, Spring, Kafka, Kubernetes, Temporal oder Keycloak voraussetzen.

### ARC-047 — Server und Distributed als Adapter

Ein optionaler `open-iam-server` bzw. Distributed-Adapter exponiert dieselben IAM-Use-Cases. Er enthält keine parallele Geschäftslogik. Konforme Runtime-Kompositionen teilen die Rule-/Process-Engine und IAM-Fachverträge.

### ARC-048 — Publikations- und Testgrenze

IAM-BOM und BLF-BOM sind getrennte Versionierungskataloge mit expliziter Kompatibilitätspolitik. Externe Kotlin-/Java-Consumer, ABI-/Dependency-Gates und Embedded-/Distributed-E2E prüfen die Produktgrenze. `open-iam-server` ist keine zwingende Abhängigkeit der Libraries.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    HOST[Kotlin/Java Host Application] --> IAM[Open IAM Library API]
    IAM --> DOMAIN[Identity / Access / Governance / Provisioning]
    DOMAIN --> BLF[Generic BLF Engine / Catalog]
    IAM -. optional .-> SERVER[Server / Distributed Adapter]
    DOMAIN --> PORTS[Persistence / Audit / Connector Ports]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

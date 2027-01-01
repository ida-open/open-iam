# Architektur — Business Logic Framework und die Kompositionen der Anwendung

**Status:** Aktiv. **Letzte Änderung:** 2027-01-01.

**Rolle:** Sicht-Stratum — *keine* eigenen Anforderungen, derivativ. Regeln:
Baseline-Regelwerk `modul-03-spec.md` §Ziel-Form: Architektur-Sicht.

**Hard Rule:** Diese Datei enthält *keine* Wellen, Slices, Commit-Hashes
oder Closure-Daten, **keine Bezüge auf Architekturentscheidungen** und **keine Historie**: `Letzte Änderung`
oben ist ein Frische-Marker, kein Protokoll.

---

## Architekturgrundsatz

Der **Kotlin/JVM-Kern** (BLF-Kern) ist unabhängig von IAM, Spring Boot, Micronaut, Ktor, Persistenz, Messaging, OTel,
Kubernetes und Netzwerktransport. Er enthält das im Code typisiert deklarierte Objektmodell, das deklarative Regelmodell
und die gemeinsame Auswertungssemantik. Das **Framework** besteht aus allem, was die hexagonale Architektur ausmacht:
dem Kern, der Anwendungsschicht (den IAM-/IGA-Modulen), den Ports (Driving und Driven) und den Adaptern, dazu dem
Testkit als Werkzeug. Kern und Anwendungsschicht bilden das Hexagon und enthalten kein Produkt; jedes Produkt steht in
einem Adapter hinter einem Port. Die **Komposition**, die Ports und Adapter verdrahtet, bildet die Anwendung; die
Anwenderdokumentation beschreibt, wie. Komposition und Referenzanwendung gehören nicht zum Framework. Die Bibliotheken
starten nicht selbst: Eine Komposition ruft die Initialisierung ausdrücklich auf ([`ARC-103`](#arc-103)). Das Framework
ist ohne Broker, Workflow-Server und Kubernetes in einer JVM betreibbar und lässt sich auf mehrere Services verteilen.
Ohne Netzwerk nutzbar ist der Kern; dauerhafte Speicherung braucht eine Persistenzumsetzung, der mitgelieferte Adapter
eine Datenbank. Das Verhalten hängt an den gebundenen Adaptern, die fachliche Semantik ist in jeder Bindung dieselbe.
Jedes Release liefert alle Adapter, Connectoren und das Testkit des Frameworks; die Einbindung ist optional, ein
Anwender bindet nur ein, was seine Anwendung nutzt. Die Referenzanwendung bildet in jedem Release die Basiskomposition
und die weitere Komposition. Ein logisch zentraler Regelkatalog veröffentlicht unveränderliche Snapshots; lokale
Auswertung ist zulässig. Kundenspezifische Entscheidungen werden nicht in Connectoren oder externen Business-Services
implementiert.

Eine **Installation** (Datenhaltung und Prozesse einer Anwendung) hält **mehrere Mandanten** in einer gemeinsamen
Datenbank mit gemeinsamen Tabellen; jede mandantengebundene Zeile trägt die Mandantenkennung `tenantId`. Aufrufe der
Ports tragen den **Mandantenkontext**
([`LH-FA-36`](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)), mit den Ausnahmen nach
[SPEC-300](specification.md#spec-300--mandantenkontext-und-isolation) Nr. 3 f); der Persistenzadapter erzwingt ihn in
jeder Abfrage und jeder Mutation. Die Mandanten einer Installation teilen sich den Typbestand und unterscheiden sich in
Daten, Regelpaketen, Konfiguration, Policies und Provisionierungszielen. Anlegen, Sperren, Aufheben und Löschen eines
Mandanten ist ein Anwendungsfall der IAM-Module ([`LH-FA-37`](lastenheft.md#lh-fa-37--mandantenverwaltung)); das
Sperren des eigenen Mandanten steht zusätzlich einem Principal im Mandantenkontext offen, alle anderen Übergänge dem
Installationsverwalter.

Zu den IAM-/IGA-Modulen gehört die **Governance** je Mandant: Rollenkatalog, Zuweisungen mit Gültigkeit,
Zugriffsanfragen mit Genehmigung, Funktionstrennung, Rezertifizierung und Berechtigungsberichte
([`LH-FA-38`](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) bis
[`LH-FA-43`](lastenheft.md#lh-fa-43--berechtigungsberichte); Abschnitt „Governance“), dazu Zugriffsangebote auf einzelne
Objekte ([`LH-FA-52`](lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)), Bestellkatalog und
Vertretung ([`ARC-109`](#arc-109) bis [`ARC-111`](#arc-111)). Eine eigene Anmeldung hat das Framework nicht: Aufrufer
authentisiert ein Identity Provider außerhalb ([`ARC-016`](#arc-016)). Die Autorisierung gehört dagegen zum Framework:
Über Zugriffe entscheidet der Policy-Port ([`ARC-082`](#arc-082);
[`LH-FA-50`](lastenheft.md#lh-fa-50--berechtigungsmodell)), mit den Ausnahmen nach
[SPEC-382](specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 5, und welche Identität ein Principal
ist, bestimmt allein die Zuordnung des Frameworks ([`ARC-089`](#arc-089);
[`LH-FA-24`](lastenheft.md#lh-fa-24--providerneutrale-authentisierung)).

Weiter gehören zu den IAM-/IGA-Modulen Organisation, Dienstidentitäten und ruhende Beziehungen ([`ARC-091`](#arc-091),
[`ARC-092`](#arc-092)), die Übernahme aus führenden Quellen ([`ARC-093`](#arc-093)) sowie Bestandsaufnahme und
Zielkonfiguration ([`ARC-095`](#arc-095), [`ARC-096`](#arc-096)).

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
    MOD["ARC-063 Typmodule: Anwendung, IAM-Module, Entscheidungskomponente und fachliche Module außerhalb des Frameworks"]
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
    SFS["ARC-113 Quell-Adapter SAP SuccessFactors"]
    INV["ARC-095 Bestandsaufnahme, ARC-096 Zielkonfiguration"]
    MRK["ARC-097 Dauerhafte Vermerke und Löschprotokoll"]
    ADB["ARC-102 PostgreSQL-Adapter der Ablage"]
    INI["ARC-103 Initialisierung und Abschalten"]
    MSG["ARC-104 Messaging-Port"]
    MSGA["ARC-105 Kafka-Adapter, ARC-106 NATS-Adapter"]
    ITG["ARC-107 Integration für Spring Boot, ARC-108 Integration für Micronaut"]
    OFF["ARC-109 Zugriffsangebote, Zugriffe und Zugriffsschranke"]
    CTL["ARC-110 Bestellkatalog, ARC-111 Vertretung"]
    DEC["ARC-215 bis ARC-219 Externe Entscheidung, Informationen, Durchsetzung, Invalidierung, Schutzoperation"]
    PEP["ARC-220 Enforcement Point der Anwendung"]
    SIQ["ARC-221 Quelle von Sicherheitsinformationen"]
    PRV["ARC-005 Provisioning-Komponente (Fachdomäne iam)"]
    PLB["ARC-222 Provisionierungsbibliothek"]
    PLP["ARC-223 Ports der Provisionierungsbibliothek"]
    PEP -->|"AccessDecisionPort, EnforcementPort"| DEC
    SIQ -->|"SignalIntakePort"| DEC
    DEC -->|"SignalSource"| SIQ
    DEC -->|"EnforcementPointNotifier"| PEP
    DEC -->|"DecisionSubjectGuard"| LCY
    UC -->|"MutationGuard, MutationParticipant"| DEC
    LCY -->|"DecisionInvalidation"| DEC
    ACC -->|"DecisionInvalidation"| DEC
    OFF -->|"DecisionInvalidation"| DEC
    DEC -->|"Audit je Entscheidung, Invalidierung, Nachweis"| AUD
    DEC -->|"Epoche, Modellstand, Sperren"| MRK
    DEC --> DP
    INI -->|"Sperre externer Freigaben, Epoche"| DEC
    PRV -->|"Fachdomäne iam"| PLB
    PLB -->|"hängt ab"| PLP
    PRV -->|"IamTargetConnector, ReleaseCheck, OrderStore, RestoreHold, AttemptValues"| PLP
    PLB -->|"TargetConnector, nach Zulassung"| EXT
    PLB --> AUD
    PLB --> DP
    INI -->|"Restore-Sperre je Fachdomäne außer iam"| PLB
    DEC -->|"TrustStatePort, TrustProtection"| TRS
    TRS -->|"DecisionInvalidation"| DEC
    PRF["ARC-115 Nachweisprüfung der Profile"]
    TRS["ARC-116 Vertrauenskonfiguration und Sperren"]
    EMR["ARC-117 Notfallentzug"]
    PRF -->|"liefert den Kontext"| TCX
    PRF -->|"TrustStatePort"| TRS
    UC --> TRS
    UC --> EMR
    EMR -->|"schreibt Sperren"| TRS
    TRS --> AUD
    TRS --> MRK
    INI -->|"Vertrauensstände abgleichen"| TRS
    ADB -->|"implementiert"| MRK
    ITG -->|"initialize, shutdown"| INI
    INI -->|"Ablage anwenden"| MRK
    RLG["ARC-523 Einschränkungsprotokoll"]
    HLD["ARC-524 Wiederanlaufsperre"]
    FMK["ARC-525 Fehlerhafte Vermerke der Ablage"]
    FMK -->|"lesen, Übergabe anhängen"| MRK
    INI -->|"Übergaben zuerst anwenden"| FMK
    ADB -->|"implementiert"| RLG
    INI -->|"Einschränkungsprotokoll anwenden"| RLG
    INI -->|"mit Restore-Angabe setzen"| HLD
    LCY -->|"Sperre, Aufheben, Austritt"| RLG
    PRI -->|"gelöste und geänderte Zuordnung"| RLG
    ACC -->|"beendete Zuweisung"| RLG
    OFF -->|"beendeter Zugriff"| RLG
    RLG -->|"Angabe zum Auslöser"| KMS
    HLD --> DP
    PLB -->|"RestoreHold: Sperre lesen, Entzüge zuerst, dann HELD"| HLD
    INI -->|"startet nach READY"| WRK
    INI -->|"startet nach READY"| RLY
    MSGA -->|"implementiert den Versand, ruft den Empfang"| MSG
    UC --> OFF
    GOV --> OFF
    CTL --> OFF
    CTL --> ACC
    OFF --> AUD
    OFF --> DP
    WRK["ARC-098 Worker der Zuordnung, Quellen und Bestandsaufnahme"]
    UC --> AUZ
    AUZ -->|"Policy-Port"| POL
    UC --> PRI
    UC --> CAU
    UC --> ORG
    UC --> SRC
    UC --> INV
    CSV --> SRC
    SFS --> SRC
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
    RLY --> MSG
    PG --> DP
    EXT --> DP
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

| ID        | Komponente                                                      | Rolle                                                     |
| --------- | --------------------------------------------------------------- | --------------------------------------------------------- |
| <a id="arc-001"></a>`ARC-001` | Typregistratur (Metadata-Komponente)                            | Registrierung der Typmodule in der Initialisierung ([`ARC-103`](#arc-103)), Ableitung unveränderlicher Snapshots mit ihrer Versionskennung, Vergleich zweier Snapshots, lesende Introspection; ein gemeinsamer Typbestand und ein Snapshot je Installation, für alle Mandanten; Introspection über den Driving Port `SchemaQueryPort`, Vergleich als Funktion `SnapshotComparator` ([SPEC-255](specification.md#spec-255--snapshot-ableitung-version-und-vergleich)) |
| <a id="arc-002"></a>`ARC-002` | Object-Komponente                                               | Autoritative Objekt-/Relationsmutation und Outbox; Driving Ports `ObjectCommandPort` und `ObjectQueryPort`, führt das Transaktionsskript ([SPEC-440](specification.md#spec-440--objekt--und-relationsports)); Objekte und Relationen gehören genau einem Mandanten, eine Relation verbindet nur Objekte desselben Mandanten; ruft in der Transaktion die Verträge der IAM-Module auf (§2, „Verträge zwischen den Modulen“); beim Löschen eines Objekts eines teilnehmerpflichtigen Typs entfernt sie auch die Objekte und Relationen, die die Teilnehmer als Wirkung nennen, prüft die ganze Änderung einmal und schreibt die Audit-Ereignisse der Teilnehmer mit ihren eigenen; beim Anwenden des Löschprotokolls ruft sie je Eintrag in derselben Transaktion die Teilnehmer jedes Typs und entfernt danach Objekt und Relationen ([SPEC-125](specification.md#spec-125--relationen-und-löschen) g)); gingen Attribute eines gelöschten Objekts in berechnete Werte anderer ein, legt sie in derselben Transaktion eine Tilgung an ([SPEC-998](specification.md#spec-998--tilgung-berechneter-werte-nach-dem-löschen)) |
| <a id="arc-003"></a>`ARC-003` | Calculation-Komponente                                          | Abhängigkeitsgraph, persistente Recalculation Jobs; jeder Auftrag gehört einem Mandanten und läuft in dessen Kontext; Driving Port `RecalculationJobPort` zum Lesen, Wiederaufnehmen und Verwerfen ([SPEC-489](specification.md#spec-489--port-der-neuberechnungsaufträge)); kann das Ereignis einer Änderung nicht mehr wirken, entstehen die Aufgaben aus den offenen Urhebern; führt je berechnetem Wert und Version die Objekte, aus deren Attributen er entstand (Driven Port `DerivationStore`, [SPEC-997](specification.md#spec-997--herkunft-berechneter-werte)), und entfernt nach dem Löschen eines davon die Werte mit dem Ende ihrer Neuberechnung, auch aus früheren Versionen ([SPEC-998](specification.md#spec-998--tilgung-berechneter-werte-nach-dem-löschen)) |
| <a id="arc-004"></a>`ARC-004` | Process-Komponente                                              | Deklarative Prozesse und langlebige Ausführung; Definitionen sind Inhalt freigegebener Regelpakete, eine Instanz bindet ihren Stand, Befehle nur über [`ARC-087`](#arc-087); das Framework führt jeden Schritt, ein Prozess-Adapter weckt nur: Driving Port `ProcessStepPort` (Umsetzung `blf-process`) und Driven Port `ProcessExecution` ([SPEC-454](specification.md#spec-454--prozess-port)); Ausdrücke wertet die Engine über einen Vertrag aus ([SPEC-457](specification.md#spec-457--verträge-zwischen-prozesskern-katalog-und-auswertung)); die Ereignistypen sind geschlossen, und keine Instanz beginnt für ein Ereignis von vor dem Wirkbeginn ihrer Definition ([SPEC-005](specification.md#spec-005--prozessdefinition)); jedes verarbeitete Ereignis wird für die Dauer der Aufbewahrungsfrist festgehalten, sodass eine später angelegte Instanz es vorfindet ([SPEC-462](specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities) Nr. 6); Status über den Driving Port `ProcessInstanceQueryPort` ([SPEC-491](specification.md#spec-491--port-zum-lesen-der-prozessinstanzen)); jeder Wert, den ein Schritt liest, und jede Prüfung seines Befehls bringen die Urhebermenge ihres Stands mit; `StandCauseStore` in `blf-api` führt sie je Position, Kantenmenge, Zuweisungslage, Verknüpfungslage, Angebotslage und Schutzlage, und jeder Schreibweg vereinigt sie im selben Commit ([SPEC-402](specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 7, [SPEC-441](specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 4 g)) |
| <a id="arc-005"></a>`ARC-005` | Provisioning-Komponente                                         | Fachdomäne `iam` der Provisionierungsbibliothek: Sollzustand, Soll-/Ist-Abgleich und Anbindung der Connectoren; IAM-Modul `open-iam-provisioning` ([SPEC-110](specification.md#spec-110--iam-artefaktmatrix)); der Sollzustand folgt aus den wirksamen Zuweisungen mit den Berechtigungen ihrer Rollen ([`ARC-076`](#arc-076)), auch denen aus dem Regelkatalog, den berechneten Attributen, die die Abbildung liest, Lebenszyklus ([`ARC-059`](#arc-059)) und freigegebener Zielkonfiguration ([`ARC-096`](#arc-096)); Ziele, Abbildungen und Aufträge gehören einem Mandanten; Aufträge lesen und entscheiden über den Driving Port `ProvisioningOrderPort` ([SPEC-483](specification.md#spec-483--port-der-provisionierungsaufträge)), über ihn auch die Freigabe zum Löschen einer Identität bei entferntem Ziel ([SPEC-125](specification.md#spec-125--relationen-und-löschen) i)); Zustandsmaschine, Worker, Sperren und Prüfungen vor dem Schreiben kommen aus der Provisionierungsbibliothek ([`ARC-222`](#arc-222)), deren Verträge sie umsetzt; berechnete Werte aus gelöschten Objekten entfernt sie aus ihren Aufträgen, soweit kein Entzug sie braucht ([SPEC-999](specification.md#spec-999--berechnete-werte-gelöschter-objekte-in-provisionierungsaufträgen)) |
| <a id="arc-006"></a>`ARC-006` | Policy-Komponente                                               | Logische Komponente der Autorisierung im Mandantenkontext: Autorisierungsschritt und Policy-Port ([`ARC-082`](#arc-082)) mit der ausgelieferten ([`ARC-083`](#arc-083)) oder einer eigenen Umsetzung; die Berechtigung zur Mandantenverwaltung gibt keinen Zugriff auf Mandantendaten |
| <a id="arc-007"></a>`ARC-007` | Driving Adapter                                                 | REST, Consumer, Worker ruft Driving Ports auf und legt den Mandantenkontext des Aufrufs fest (Token-Claim, Pfad, Header, Auftrag: Sache des Adapters; ohne verifizierten Claim allein für einen dafür ausgewiesenen Principal, [SPEC-300](specification.md#spec-300--mandantenkontext-und-isolation) Nr. 2 c)); zu jedem Driving Port kann ein Anwender einen eigenen Adapter schreiben (Abschnitt „Eigene Adapter“) |
| <a id="arc-008"></a>`ARC-008` | Application/Domain                                              | Use Cases, Invarianten und fachliche Modelle              |
| <a id="arc-009"></a>`ARC-009` | Driven Adapter                                                  | Implementiert Persistenz-, Messaging- und Connector-Ports; der mitgelieferte Persistenzadapter `blf-persistence-postgresql` bedient PostgreSQL, ein anderes Datenbankprodukt bedient ein weiterer Adapter, den ein Anwender selbst schreibt; jeder Persistenzadapter erzwingt die Mandantengrenze ([`ARC-072`](#arc-072)); zu jedem Driven Port kann ein Anwender einen eigenen Adapter schreiben (Abschnitt „Eigene Adapter“) |
| <a id="arc-010"></a>`ARC-010` | Bootstrap                                                       | Dependency Injection und technische Konfiguration; Teil der Komposition der Anwendung, das Framework liefert die Ports dafür; ruft nach der Verdrahtung die Initialisierung auf; fehlt ein Pflichtport oder Pflichtvertrag, scheitert sie ([`ARC-103`](#arc-103); [SPEC-101](specification.md#spec-101--bootstrap-in-der-jvm-der-anwendung), [SPEC-428](specification.md#spec-428--initialisierung-und-abschalten)) |
| <a id="arc-018"></a>`ARC-018` | BLF-Kern (Business Logic Framework Core) | IAM-unabhängige Kotlin-Bibliothek, Domain/Rules/Dependencies; kennt kein Produkt |
| <a id="arc-019"></a>`ARC-019` | Business Logic Catalog | Autoritative Regeldefinitionen, atomare Veröffentlichung, lokale Snapshots; Regelpakete gehören genau einem Mandanten; dazu zählen Funktionstrennungsregeln ([`ARC-078`](#arc-078)), Prozessdefinitionen ([`ARC-004`](#arc-004)) und das Berechtigungsmodell ([`ARC-083`](#arc-083)), das es je Mandant und für die Installation gibt ([SPEC-027](specification.md#spec-027--regelpaket), [SPEC-384](specification.md#spec-384--berechtigungsmodell-struktur-prüffälle-und-aktivierung)) |
| <a id="arc-022"></a>`ARC-022` | Conformance Suite | Gemeinsame Fixtures und Vergleich kanonischer fachlicher Ergebnisse je Komposition der Referenzanwendung |
| <a id="arc-023"></a>`ARC-023` | Business Logic Explorer | Simulation, Entscheidungsbegründung und Abhängigkeitsanalyse (`analyzeDependencies`, [SPEC-456](specification.md#spec-456--eingaben-und-ergebnisse-der-laufzeit-decision-trace)) |
| <a id="arc-024"></a>`ARC-024` | Threat Model Registry | STRIDE-Bedrohungen, Risiko-Owner, Kontrollen, Verifikationsnachweise |
| <a id="arc-025"></a>`ARC-025` | Rule Package Approval Boundary | Entgegennahme, Prüfung und Aktivierung eines Stands über den Driving Port `RuleCatalogPort`: zwei Unterschriften verschiedener Personen, gebunden an Installation und Mandant, Reihenfolge der Stände durch das Framework, übernommene Allowlist, Audit je Mandant bzw. Installation ([SPEC-041](specification.md#spec-041--regelpaket-freigabenachweis), [SPEC-336](specification.md#spec-336--übernahme-der-freigeberschlüssel)) |
| <a id="arc-026"></a>`ARC-026` | Security Enforcement | Principal-Kontext (mit dem Mandantenkontext [`ARC-071`](#arc-071) und der Identität aus der Zuordnung [`ARC-089`](#arc-089)), Autorisierungsschritt ([`ARC-082`](#arc-082)), Ressourcenlimits und Secret-Redaction |
| <a id="arc-027"></a>`ARC-027` | Maven Module Boundary | Module des Frameworks (Kern einschließlich des optionalen `blf-policy`, Anwendungsschicht, Ports, einzeln einzubindende Adapter, Werkzeuge) mit gerichteten Abhängigkeiten; je Datenbankprodukt ein Persistenzadapter: mitgeliefert ist `blf-persistence-postgresql`, ein weiteres Produkt bedient ein Adapter, den ein Anwender selbst schreibt |
| <a id="arc-028"></a>`ARC-028` | BLF BOM / Release Train | Ein versionskonsistenter Satz tatsächlich publizierter Framework-Artefakte |
| <a id="arc-029"></a>`ARC-029` | Publication Verification | ABI-, Metadaten-, Consumer- und Runtime-Conformance-Gates |
| <a id="arc-030"></a>`ARC-030` | SBOM Generator / Release Manifest | Erzeugt Artefakt-SBOMs und aggregierte Release-SBOM auf Basis aufgelöster Build-Abhängigkeiten |
| <a id="arc-031"></a>`ARC-031` | Supply Chain Verification Gate | Validiert SBOM/Artefakt-Digests, Vulnerability-/Lizenzpolicy, Ausnahmen mit ihren Unterschriften, Herkunft und Unversehrtheit des Advisory-Snapshots und Provenance |
| <a id="arc-032"></a>`ARC-032` | Attestation / Publication Boundary | Verknüpft Build-Identität, Artefakte und SBOMs kryptografisch und blockiert unsichere Publikation |
| <a id="arc-033"></a>`ARC-033` | Modulgraph | Gerichteter Modulgraph: Kern und Domain-Module ohne Adapter-, Spring-/Ktor- oder IAM-Abhängigkeit; Adapter hängen von Ports ab |
| <a id="arc-034"></a>`ARC-034` | Port Contracts | Öffentliche, versionierte Port-Contracts mit identischen fachlichen Invarianten; ihre Vertragsfälle liegen als Testkit vor, für jeden mitgelieferten und jeden eigenen Adapter, und laufen für jede Komposition der Referenzanwendung; die Fixtures aller Ports prüfen die Mandantentrennung, und jeder Adapter besteht sie ([`LH-FA-21`](lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)) |
| <a id="arc-035"></a>`ARC-035` | Architecture Fitness Functions | CI-Gates für Modulgraph, SOLID-Heuristiken, Port-Contracts und ABI-Kompatibilität |
| <a id="arc-036"></a>`ARC-036` | Designreview und Ausnahmen | Fachliche SOLID-Beurteilung und befristete, begründete Ausnahmen |
| <a id="arc-037"></a>`ARC-037` | E2E-Szenariokatalog | Generische, einmal definierte fachliche Abläufe und Assertions ohne IAM-Domänenobjekte |
| <a id="arc-038"></a>`ARC-038` | E2E-Kompositions-Harness | Läufe der Basiskomposition mit lokaler Transaktion/Outbox und lokalem Worker; Läufe der weiteren Komposition mit Services, Broker, Workflow-Engine und Worker; beide in jedem Release |
| <a id="arc-039"></a>`ARC-039` | Kanonisches fachliches Orakel | Objektzustand, Regelentscheidung, Audit, Outbox, Prozessstatus, Snapshot und externe Effekte |
| <a id="arc-040"></a>`ARC-040` | E2E-Gate | JUnit-/JSON-Nachweise, Paritätsvergleich der Kompositionen, Fail-Closed bei fehlender Abdeckung |
| <a id="arc-049"></a>`ARC-049` | Provisionierungs-Port | `ProvisioningTarget` mit `checkMapping`, `readState`, `apply` und dem rein lesenden `listAccounts`; das Framework bildet die Zielvorgabe aus Sollzustand und Abbildung, der Connector vergleicht und schreibt sie ([SPEC-450](specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen)): gemeinsamer Vertrag aller Connectoren (Driven Port im Port-Modul `open-iam-api`, genutzt von `open-iam-provisioning`) |
| <a id="arc-050"></a>`ARC-050` | Keycloak-Connector | Connector für Keycloak (Driven Adapter), Einbindung optional; verwaltet Benutzer und gibt Rollen und Gruppen auch an vorhandene Service-Accounts, schreibt nie an Clients, legt keine Schlüssel an, arbeitet mit den Rechten der Pflichteinrichtung und prüft vor seiner Arbeit seine eigenen Verwaltungsrollen ([SPEC-212](specification.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers), [SPEC-220](specification.md#spec-220--keycloak-gegenstand-operationen-und-abgleich); [`LH-FA-25`](lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel)) |
| <a id="arc-051"></a>`ARC-051` | SCIM-Connector | Connector für SCIM-2.0-Zielsysteme, nur Client (Driven Adapter), Einbindung optional |
| <a id="arc-052"></a>`ARC-052` | LDAP-Connector | Connector für LDAP-v3-Verzeichnisse, nur Client (Driven Adapter), Einbindung optional |
| <a id="arc-053"></a>`ARC-053` | Cloud-/Infrastruktur-Connector | Connectoren für die Cloud- und Infrastruktur-Ziele, je Ziel eine Ausprägung (Driven Adapter), Einbindung optional |
| <a id="arc-054"></a>`ARC-054` | JDBC-Connector | Connector für relationale Datenbanken über JDBC (Driven Adapter), Einbindung optional |
| <a id="arc-055"></a>`ARC-055` | OIDC-Adapter | Generischer Adapter, der Access Tokens in einen `SecurityContext` übersetzt (Driving-Seite), Einbindung optional; kann den Mandanten aus einem konfigurierten Claim lesen und einen Identitätsclaim höchstens als Angabe weitergeben, maßgeblich ist die Zuordnung [`ARC-089`](#arc-089) ([SPEC-092](specification.md#spec-092--providerneutraler-securitycontext)); `permissions` stammen allein aus einem konfigurierten Claim ([SPEC-480](specification.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext)); je Aussteller sind die Mandanten, für die er gilt, ausdrücklich konfiguriert, und für einen anderen weist er ab, bevor Daten berührt werden; für RSA-Signaturschlüssel gilt eine Mindestlänge, je Aussteller ausdrücklich einstellbar; bis die Initialisierung eine Abweichung erfasst hat, nimmt er kein Token dieses Ausstellers an, und für einen Mandanten erst, wenn dessen Kette sie trägt, was er über `IssuerKeyRecordPort` liest ([SPEC-480](specification.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext) Nr. 6); eine Abweisung am Aussteller erfasst er über `IssuerRejectionPort` |
| <a id="arc-056"></a>`ARC-056` | Audit-Komponente | Append-only-Audit-Port, Archiv, Aufbewahrungsverfahren, eine Hash-Kette je Mandant mit eigener Kettenwurzel und eine Kette der Installation, die keinem Mandanten gehört, Prüfpunkte mit je eigenem Signaturschlüssel, Prüfoperation mit dem zugehörigen Verifikationsschlüssel, Restore-Erfassung und Löschprotokoll je Mandant; Ereignisse tragen Kennungen und codierte Werte, zu Konten im Zielsystem und Verweisen darauf auch Kontosuchwerte, die mit dem Schlüssel des Mandanten gebildet und nicht anonym sind ([SPEC-123](specification.md#spec-123--audit-ereignis) f)); die Kette der Installation führt auch globale und verbindungsbezogene Abweichungen der Transportabsicherung, abweichende Mindestlängen der Token-Schlüssel, Abweisungen am Aussteller (je Aussteller und Zeitfenster einzeln bis zur Obergrenze, darüber nur im Sammelereignis) und das Entfernen der Kette eines gelöschten Mandanten ([SPEC-123](specification.md#spec-123--audit-ereignis), [SPEC-267](specification.md#spec-267--tls-profil-der-transportabsicherung) Nr. 11 i)); die Schlüsselhaltung liegt außerhalb der Audit-Datenhaltung hinter dem Driven Port `AuditKeyProvider` ([SPEC-458](specification.md#spec-458--port-des-schlüsselbestands-der-audit-prüfpunkte)); Append in der Transaktion des Schreibers ([SPEC-123](specification.md#spec-123--audit-ereignis), [SPEC-222](specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel), [SPEC-352](specification.md#spec-352--audit-der-installation)); Driving Ports `AuditQueryPort` zum Lesen mit Berechtigung ([SPEC-481](specification.md#spec-481--port-zum-lesen-der-audit-ereignisse)) sowie `AuditVerifier` und `AuditRetention` für den Betreiber ([SPEC-482](specification.md#spec-482--ports-der-prüfung-und-aufbewahrung-des-audits)) |
| <a id="arc-057"></a>`ARC-057` | Outbox-Relay | `OutboxPublisher`: liest die Outbox nach dem Commit und veröffentlicht mindestens einmal, mit Messaging-Adapter über `MessagePublisher` ([`ARC-104`](#arc-104)); die Zeile führt die Nachricht, wie sie versandt wird, und ihren Prüfwert; `sentAt` entsteht erst mit der ersten Bestätigung, danach bleiben Kennung, Zeitpunkt des Entstehens, Urheber und Prüfwert bis zum Ende der Aufbewahrungsfrist ([SPEC-402](specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 3); jedes Ereignis (`ObjectChanged.v2`, `RelationChanged.v2`) trägt die Mandantenkennung als Pflichtfeld und keine Attributwerte ([SPEC-465](specification.md#spec-465--domain-events-umschlag-und-inhalt)), der Nachrichtenschlüssel bleibt die Objektkennung ([SPEC-026](specification.md#spec-026--unitofwork-und-outbox), [SPEC-094](specification.md#spec-094--outbox-wiederholung-und-konvergenz)); ohne Messaging-Adapter stellt er im Prozess an angemeldete Verbraucher und, davon unabhängig, an wartende Prozessinstanzen zu, nicht in einer Installation, die einen Broker nutzt; ein ausdrücklich erklärter Verbraucher neben dem Broker erhält die Nachricht erst über den Broker, und `sentAt` hängt nicht an ihm ([SPEC-492](specification.md#spec-492--zustellung-ohne-messaging-adapter)) |
| <a id="arc-058"></a>`ARC-058` | Observability-Port | `ObservabilityPort`, Telemetrie-Port des Kerns, ohne Wirkung auf fachliche Ergebnisse ([SPEC-455](specification.md#spec-455--observability-port)); der OTLP-Adapter zum Collector wird nach Bedarf eingebunden ([SPEC-132](specification.md#spec-132--telemetrie-export)) |
| <a id="arc-059"></a>`ARC-059` | Lebenszyklus der Identität | Zustand, Grund der Deaktivierung, Daten für Eintritt, Rückkehr, Austritt und Wiedereintritt und Übergänge einer Identität im IAM-Modul `open-iam-identity`; schreibt Zustand, Audit-Ereignis, Outbox-Eintrag und Aufträge in einer Transaktion und liefert der Provisioning-Komponente den Zustand für die Sollzustandsberechnung ([SPEC-224](specification.md#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge), [SPEC-225](specification.md#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund), [SPEC-339](specification.md#spec-339--datierter-eintritt-austritt-und-wiedereintritt)) |
| <a id="arc-060"></a>`ARC-060` | Zeitsteuerung des Lebenszyklus | Worker (Driving Adapter), der fällige Daten und Löschfristen prüft und die zeitgesteuerten Übergänge von [`ARC-059`](#arc-059) im Auslöser System ausführt, je Mandant im Kontext dieses Mandanten; führt auch den Löschlauf der Mandanten aus ([SPEC-226](specification.md#spec-226--zeitgesteuerte-übergänge-und-löschfrist), [SPEC-301](specification.md#spec-301--mandantenverwaltung)) |
| <a id="arc-061"></a>`ARC-061` | Pseudonymisierung | Port `Pseudonymizer` des BLF-Kerns (`blf-api`, Umsetzung `blf-security`): ersetzt Werte pseudonymisierter Attribute in der Transaktion der Mutation durch Formen, führt Gleichheitsformen, Rückführung (auf Anforderung mit Freigabe durch eine zweite Person, [`ARC-089`](#arc-089), und im Auftrag) und die Läufe für Migration und Schlüsselwechsel aus; hält den Tresor der rückführbaren Pseudonyme über einen Driven Port und erkennt Änderungen am Schlüsselbestand, den der Port der Schlüssel nennt, in einem Stand, der nur wächst, und siegelt allein unter dem darin erfassten Siegelschlüssel ([SPEC-236](specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor) Nr. 7); begrenzt in einem Dekorator um die `PolicyDataSource` der Policy ([`ARC-083`](#arc-083)) und der Auswertung von Regeln in der Engine ([SPEC-238](specification.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen) Nr. 1) die Gleichheitsformen der Lesesicht auf Schlüssel, die der Port der Schlüssel nicht als vernichtet nennt, und ist damit die einzige Stelle beider Lesepfade, die den Schlüsselbestand liest, aufgerufen über das Paket `frist` von `blf-security` mit der Frist der Policy ([SPEC-388](specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz) Nr. 7 b)); Schlüsselsatz (MAC, VAULT) und Tresor gehören je einem Mandanten, dasselbe Klartext-Pseudonym unterscheidet sich zwischen Mandanten ([SPEC-235](specification.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge) bis [SPEC-241](specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung)); Rückführung und Läufe über die Driving Ports `ReidentificationPort` und `PseudonymizationRunPort` ([SPEC-484](specification.md#spec-484--ports-der-rückführung-und-der-läufe-der-pseudonymisierung)) |
| <a id="arc-063"></a>`ARC-063` | Typmodul | Eigene Bibliothek mit Typdeklarationen, Ergänzungen und reinen Datenklassen, ohne Logik: je eines der Anwendung, der IAM-Module mit Typen, der Entscheidungskomponente (Typartefakte) und fachlicher Module außerhalb des Frameworks; ein Typmodul kann freigegebene Typen eines anderen erweitern; trägt die beim Übersetzen erzeugte Beschreibung seiner Typen, aus der die Typregistratur ohne Reflection liest; wird zur Buildzeit in den Classpath der Anwendung aufgenommen und in der Initialisierung registriert ([`LH-FA-01`](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code)) |
| <a id="arc-064"></a>`ARC-064` | Persistenzschema | Im Persistenzadapter `blf-persistence-postgresql`: leitet aus den registrierten Typen die neutrale Schemadatei ab, reproduzierbar und mit demselben Digest bei gleichen Typen, und hält das Grundschema des Adapters; die Tabellen der übrigen Datensätze liefern die Module als Ressourcen ([SPEC-446](specification.md#spec-446--datensätze-und-recordstore)); eine Schemadatei je Installation, jede mandantengebundene Tabelle mit der Spalte `tenant_id` in Primärschlüssel und Indizes (Eindeutigkeit je Mandant); führt kein DDL aus; die Datei liegt als Hilfsartefakt vor, ihre Verwendung ist Sache der Anwendung; ein weiterer Adapter leitet sein Schema für sein Produkt selbst ab, und das Framework legt es für ihn nicht fest ([`LH-FA-34`](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)) |
| <a id="arc-071"></a>`ARC-071` | Mandantenkontext | Der Mandant, in dessen Datenraum ein Aufruf wirkt: Eingabe der Driving Ports und Teil des Sicherheitskontexts, an die Driven Ports mit mandantengebundenen Daten weitergegeben; ausgenommen sind Betreiber-Eingänge (Mandant als Parameter, ohne Sicherheitskontext), die Fortsetzung eines Prozesses (`ProcessStepPort`, Mandant der Instanz), Mandantenverwaltung und Operationen der Installation ([SPEC-300](specification.md#spec-300--mandantenkontext-und-isolation) Nr. 3 f); ein fehlender oder mehrdeutiger Kontext wird vor jedem Zugriff mit eindeutigem Fehlercode abgewiesen, ebenso der eines gesperrten Mandanten, auch für das Aufheben durch einen Principal des Mandanten; die Verwaltung der Installation läuft in einem Kontext ohne Mandant ([SPEC-300](specification.md#spec-300--mandantenkontext-und-isolation), [SPEC-302](specification.md#spec-302--fehlercodes-des-mandantenkontexts-und-der-mandantenverwaltung); [`LH-FA-36`](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)) |
| <a id="arc-072"></a>`ARC-072` | Mandantenisolation im Persistenzadapter | In jedem Persistenzadapter: erzwingt die Mandantenkennung in jeder Abfrage und jeder Mutation von Objekten, Relationen, Ereignissen, Aufträgen, Audit und Tresor; ein Objekt eines anderen Mandanten verhält sich wie nicht vorhanden; keine mandantenübergreifende Abfrage ([SPEC-300](specification.md#spec-300--mandantenkontext-und-isolation); [`LH-FA-36`](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)) |
| <a id="arc-073"></a>`ARC-073` | Mandantenverwaltung | Use Cases der IAM-Module: Mandant anlegen, sperren, aufheben, löschen mit Frist; der Mandantensatz liegt hinter dem Driven Port `TenantRegistry` im Grundschema, kein Typ eines Typmoduls, und führt die Zeiträume der Sperren; berechtigt und auditiert, ohne Zugriff auf Mandantendaten; die Liste der Mandanten nennt allein die, für die der Aussteller des Principals gilt; der Installationsverwalter führt alle Übergänge im Kontext ohne Mandant aus, ein Principal im Mandantenkontext mit der Berechtigung zum Sperren des eigenen Mandanten nur dieses Sperren ([SPEC-301](specification.md#spec-301--mandantenverwaltung), [SPEC-302](specification.md#spec-302--fehlercodes-des-mandantenkontexts-und-der-mandantenverwaltung); [`LH-FA-37`](lastenheft.md#lh-fa-37--mandantenverwaltung)) |
| <a id="arc-074"></a>`ARC-074` | Active-Directory-Connector | Connector für Active Directory über LDAP mit Transportabsicherung, nur Client (Driven Adapter), Artefakt `open-iam-connector-active-directory`, getrennt vom LDAP-Connector ([`ARC-052`](#arc-052)), Einbindung optional; legt Konten deaktiviert an, setzt kein Passwort und aktiviert kein Konto ohne Passwort; das erste Aktivieren im Verzeichnis ist keine Abweichung ([`LH-FA-44`](lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel)) |
| <a id="arc-075"></a>`ARC-075` | Rollenkatalog | IAM-Modul `open-iam-access`: Rollen mit Berechtigungen, verantwortlichen Principals, Genehmigungskennzeichen, bis zu drei Genehmigungsstufen, zulässigen Identitätsarten und Höchstdauer je Mandant, versioniert; jede Änderung der Rollendefinition wird erst mit der Freigabe eines anderen Principals wirksam, der nicht dieselbe Person wie der Vorschlagende ist und dessen Person die Rolle weder trägt noch offen angefragt hat; das Audit nennt nur Kennungen, Berechtigungsnamen und Kennzeichen; einziger Schreibweg für Rollen ([`LH-FA-38`](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog)) |
| <a id="arc-076"></a>`ARC-076` | Zuweisungen und Zuweisungsschranke | IAM-Modul `open-iam-access`: einziger Schreibweg für Zuweisungen mit Beginn, Ende und Herkunft, geschrieben über [`ARC-002`](#arc-002); prüft in der Transaktion die Genehmigungspflicht (Genehmigungskennzeichen, Rechte in einem Ziel mit Identitäten auf einer Mehrnutzerklasse oder an einen Service-Account der Identität), Höchstdauer, Zustand und Art der Identität, Selbstzuweisung, auslösende Personen und Funktionstrennung je Person mit gültigen Ausnahmen, auch beim Benennen einer Verantwortlichen aus [`ARC-091`](#arc-091) ([`LH-FA-41`](lastenheft.md#lh-fa-41--befristete-zuweisungen), [SPEC-309](specification.md#spec-309--zuweisungen-und-zuweisungsschranke)) |
| <a id="arc-077"></a>`ARC-077` | Zugriffsanfragen und Genehmigung | IAM-Modul `open-iam-governance`: Zustandsmaschine der Anfrage auf eine Rolle oder auf den Zugriff auf ein einzelnes Objekt, Sammelanfragen als gemeinsam geprüfte und eingereichte Einzelanfragen ([SPEC-436](specification.md#spec-436--sammelanfrage)), Entscheidung in Stufen durch Verantwortliche, benannte Genehmigende, die Vorgesetzte des Begünstigten ([`ARC-091`](#arc-091)) oder eine Vertretung ([`ARC-111`](#arc-111)) mit ausdrücklicher Erlaubnis der Policy, Vier-Augen-Regel, Entfall von Zustimmungen, Ausführung über [`ARC-076`](#arc-076) bzw. [`ARC-109`](#arc-109), Scheitern offener Anfragen beim Austritt und Löschen des Begünstigten und beim Löschen des Zielobjekts ([`LH-FA-39`](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [`LH-FA-52`](lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)) |
| <a id="arc-078"></a>`ARC-078` | Funktionstrennung | Regeln als Teil des Regelkatalogs ([`ARC-019`](#arc-019), Freigabe wie Regelpakete, [`ARC-025`](#arc-025)); IAM-Modul `open-iam-governance`: Genehmigung befristeter Ausnahmen und Meldung bestehender Konflikte; die Prüfung je Person selbst liegt in [`ARC-076`](#arc-076) ([`LH-FA-40`](lastenheft.md#lh-fa-40--funktionstrennung-sod)) |
| <a id="arc-079"></a>`ARC-079` | Rezertifizierung | IAM-Modul `open-iam-governance`: Kampagnen je Mandant mit Umfang, Prüfenden und Frist, angelegt nur mit Prüfenden, denen die Policy das Entscheiden erlaubt; mit automatischem Entzug gestartet erst mit Zustimmung einer zweiten Person zu einem vorher gezeigten Umfang mit Prüfsumme und nur, wenn über jede Position ein Prüfender entscheiden darf; kein automatischer Entzug, wenn die Frist in einer Mandantensperre lag oder die Kampagne im Stand eines angegebenen Restores bestand; auch über Zugriffe aus Zugriffsangeboten; Bestätigen und Entziehen über [`ARC-076`](#arc-076) bzw. [`ARC-109`](#arc-109), Entscheidung auch in Vertretung ([`ARC-111`](#arc-111)), Entscheiden und Lesen durch Prüfende und Security Officer nur mit ausdrücklicher Erlaubnis der Policy, Eskalation an den Security Officer, Ergebnisbericht, pseudonymisierte Attribute nur als Pseudonym ([`LH-FA-42`](lastenheft.md#lh-fa-42--rezertifizierung)) |
| <a id="arc-080"></a>`ARC-080` | Berechtigungsberichte | IAM-Modul `open-iam-governance`: lesender Use Case nach Identität, Rolle und Zugriffsangebot mit Herkunft, maschinenlesbarer Export; pseudonymisierte Attribute nur als Pseudonym; je Identität die Person und weitere Identitäten der Person, die der Aufrufer lesen darf, mit Leserecht auf die Zuordnungen auch deren Principals, gelesen über den Driving Port `PrincipalLinkPort` von [`ARC-089`](#arc-089) ([SPEC-313](specification.md#spec-313--berechtigungsberichte) Nr. 8) ([`LH-FA-43`](lastenheft.md#lh-fa-43--berechtigungsberichte)) |
| <a id="arc-081"></a>`ARC-081` | Zeitsteuerung der Governance | Worker (Driving Adapter, Paket `adapter.driving` in `open-iam-access` und `open-iam-governance`): Beginn und Ende von Zuweisungen und Zugriffen, Antragsfrist und Ausführung genehmigter Anfragen, Ablauf von Ausnahmen und Vertretungen, Fristende von Kampagnen und Verfall ihrer nicht zugestimmten Starts, je Mandant in dessen Kontext, idempotent und nachholend ([SPEC-315](specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung)) |
| <a id="arc-082"></a>`ARC-082` | Autorisierungsschritt und Policy-Port | Kern: Der Schritt (`blf-security`) prüft vor jedem Zugriff Mandant, Identität und Systemrolle (Port `SystemRoleProvider`) und fragt den Driven Port `PolicyPort` (`blf-api`); Bedingungen des Frameworks gelten neben jeder Erlaubnis; bei einer Entscheidung in Vertretung fragt der Use Case den Port auch über die vertretene Person ([SPEC-382](specification.md#spec-382--policy-port-und-autorisierungsschritt), [SPEC-383](specification.md#spec-383--aktionen)) |
| <a id="arc-083"></a>`ARC-083` | Ausgelieferte Policy | Kern, optionales Modul `blf-policy`: Umsetzung des `PolicyPort` im Prozess ohne eigenen Datenbestand, wertet das aktivierte Berechtigungsmodell mit Prüffällen über `PolicyDataSource` aus, deren Gleichheitsformen [`ARC-061`](#arc-061) begrenzt ([SPEC-384](specification.md#spec-384--berechtigungsmodell-struktur-prüffälle-und-aktivierung), [SPEC-385](specification.md#spec-385--auswertung-der-ausgelieferten-policy)) |
| <a id="arc-084"></a>`ARC-084` | Berechtigungsabfragen | Driving Port `PolicyQueryPort` (`blf-api`, Umsetzung `blf-policy`): Prüfen, Erklären, Auflisten, Modell prüfen und simulieren ([`LH-FA-51`](lastenheft.md#lh-fa-51--berechtigungsabfragen), [SPEC-387](specification.md#spec-387--berechtigungsabfragen)) |
| <a id="arc-085"></a>`ARC-085` | Prüfung auf eigene Vorteile | Verträge `RightsChangeGuard` (`blf-policy`), `DerivedEffectGuard` (`open-iam-provisioning`) und `CalculatedValuePreview` (`blf-engine`) mit dem Rechtezähler je Mandant und der eng begrenzten Ausnahme für Zustimmende und Vertretene bei Zugriffen ([SPEC-386](specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute), [SPEC-404](specification.md#spec-404--eigene-vorteile-durch-konten-und-zuordnungen-in-zielen), [SPEC-425](specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte) Nr. 3 f)) |
| <a id="arc-086"></a>`ARC-086` | Urheberführung | Kern: Jeder Outbox-Eintrag und Auftrag führt die Urheber (`causes`) und gibt sie über alle Verarbeitungsschritte weiter ([SPEC-402](specification.md#spec-402--urheber-erzeuger-causes-und-träger)); eine Funktion in `blf-api` wählt die auslösenden Urheber und liest die Bedingung eines `onlyBy` über `OnlyByCondition` bei seinem Bezug (Nr. 9 k) und l)) |
| <a id="arc-087"></a>`ARC-087` | Befehle eines Prozesses | Abschließende Menge von Befehlen; `ProcessCommands` für die Activity, intern `ProcessCommandHandler`, gestellt von Objektkomponente, `open-iam-access` und `open-iam-governance` ([SPEC-401](specification.md#spec-401--befehle-eines-prozesses)) |
| <a id="arc-088"></a>`ARC-088` | Bestätigen unbestimmter Werte | Driving Port `UndeterminedValuePort` (`blf-api`, Umsetzung `blf-engine`): unbestimmte berechnete Werte auflisten, Vorschau, Bestätigen ([SPEC-403](specification.md#spec-403--bestätigen-unbestimmter-berechneter-werte)); Driving Port `UnknownCausesPort` (`blf-api`, Umsetzung `blf-engine`): Stände mit unbekannten Urhebern auflisten, Vorschau, Vorlage und Freigabe durch zwei Personen ([SPEC-994](specification.md#spec-994--bestätigen-von-ständen-mit-unbekannten-urhebern)) |
| <a id="arc-089"></a>`ARC-089` | Principal-Zuordnung und entscheidende Handlungen | `open-iam-identity`: Zuordnung Principal zu Identität mit zweiter Person und Startzustand (`PrincipalLinkPort`), Vertrag `PrincipalIdentity` für Auflösung und Vergleich der Person, Port `LookupKeyProvider` ([SPEC-346](specification.md#spec-346--zuordnung-der-principals) bis [SPEC-349](specification.md#spec-349--principal-zuordnung-ports-berechtigungen-audit-und-datensätze)) |
| <a id="arc-090"></a>`ARC-090` | Betreiber-Eingänge | Driving Ports ohne Sicherheitskontext: `PrincipalBootstrapPort` (Startzustand öffnen und schließen) und `OperatorBindingPort` (Bindungen von Quellen und Zielen, mit den Erklärungen zur Eindeutigkeit, und die Zuordnung von Zugangsdaten zu Zielbindungen anderer Fachdomänen); daneben `AllowlistPort` für die Freigeber-Schlüssel ([SPEC-336](specification.md#spec-336--übernahme-der-freigeberschlüssel), [SPEC-347](specification.md#spec-347--wiederöffnen-des-startzustands-durch-den-betreiber), [SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber)); ebenso `AuditVerifier` und `AuditRetention` ([SPEC-482](specification.md#spec-482--ports-der-prüfung-und-aufbewahrung-des-audits)); der Notfallentzug des Betreibers in mehreren Mandanten liegt bei [`ARC-117`](#arc-117) |
| <a id="arc-091"></a>`ARC-091` | Organisation und Dienstidentitäten | `open-iam-identity`: Einheiten, Zugehörigkeit und Vorgesetzte (`OrganisationPort`), Identitätsart und Verantwortliche (`IdentityPort`) ([`LH-FA-47`](lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte), [`LH-FA-49`](lastenheft.md#lh-fa-49--nicht-menschliche-identitäten); [SPEC-337](specification.md#spec-337--organisationsstruktur-und-vorgesetzte), [SPEC-338](specification.md#spec-338--identitätsart-dienstidentität-und-verantwortliche)) |
| <a id="arc-092"></a>`ARC-092` | Ruhende Beziehungen | `open-iam-identity` mit Meldungen aus `open-iam-access` und `open-iam-governance`: Ruheeinträge ab dem Austritt, Bestätigen (`DormancyPort`), Auswertung mit und ohne ruhende Relationen ([SPEC-340](specification.md#spec-340--ruhende-beziehungen)) |
| <a id="arc-093"></a>`ARC-093` | Führende Quellen | `open-iam-identity`: Konfiguration mit Freigabe, Lauf mit Schutzschwellen, Zurückhaltung für Beteiligte, Verknüpfungen und Sperren (`SourcePort`; [`LH-FA-45`](lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen); [SPEC-356](specification.md#spec-356--führende-quelle-konfiguration-abbildung-und-freigabe) bis [SPEC-362](specification.md#spec-362--verknüpfungen-sperren-und-vermerke-außerhalb-der-datenhaltung)) |
| <a id="arc-094"></a>`ARC-094` | CSV-Adapter der führenden Quelle | Driven Adapter `open-iam-source-csv` zum Driven Port `IdentitySource`, Einbindung optional ([SPEC-358](specification.md#spec-358--port-der-führenden-quelle-und-csv-adapter)) |
| <a id="arc-095"></a>`ARC-095` | Bestandsaufnahme und Kontohandlungen | `open-iam-provisioning`: Konten je Ziel lesen und einstufen, Zuordnen, Ausnehmen, Erstübernahme, Eigentumsnachweis, Schutz des Abgleichsmerkmals (`InventoryPort`; [`LH-FA-46`](lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten); [SPEC-363](specification.md#spec-363--bestandsaufnahme-der-zielsysteme) bis [SPEC-365](specification.md#spec-365--erstübernahme-und-schutz-des-abgleichsmerkmals)) |
| <a id="arc-096"></a>`ARC-096` | Zielkonfiguration mit Freigabe | `open-iam-provisioning`: Abbildung und automatische Erstübernahme (`TargetMappingPort`, `TargetAdoptionPort`), Freigabe durch eine zweite Person, abgewiesen bei Mehrnutzerrechten über nicht genehmigte Zuweisungen ([SPEC-309](specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 8), Neuableitung des Sollzustands ([SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme)); das Entfernen eines Ziels durch den Betreiber lässt die Abbildung entfallen ([SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 4) |
| <a id="arc-097"></a>`ARC-097` | Dauerhafte Vermerke und Löschprotokoll | Driven Ports `DurableMarkArchive` und `DeletionLogArchive`, dazu `RestrictionLogArchive` des Einschränkungsprotokolls ([`ARC-523`](#arc-523)) und `DomainRestrictionArchive` für die Einschränkungen externer Fachdomänen ([SPEC-1013](specification.md#spec-1013--einschränkungen-einer-externen-fachdomäne-in-der-ablage)), zu einem Ablageort außerhalb der wiederherzustellenden Datenhaltung mit ausstehenden Einträgen in der Datenhaltung; mitgeliefert ist [`ARC-102`](#arc-102), abschaltbar nur ausdrücklich mit Begründung ([SPEC-125](specification.md#spec-125--relationen-und-löschen), [SPEC-362](specification.md#spec-362--verknüpfungen-sperren-und-vermerke-außerhalb-der-datenhaltung), [SPEC-411](specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter)) |
| <a id="arc-098"></a>`ARC-098` | Worker der Zuordnung, Quellen und Bestandsaufnahme | Driving Adapter im Paket `adapter.driving` von `open-iam-identity` und `open-iam-provisioning`: Verfall von Anforderungen, Quellenläufe, Bestandsaufnahmen, Ende von Ausnehmungen, Neuableitung nach einer Zielfreigabe ([SPEC-279](specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2) |
| <a id="arc-101"></a>`ARC-101` | Worker des Kerns | Driving Adapter im Paket `adapter.driving` von `blf-engine` (Neuberechnung und ihr Nachholen, Aktivierungsauftrag, Zustellung ohne Messaging-Adapter an wartende Instanzen und an Verbraucher, Entfernen abgelaufener Zeilen versandter Ereignisse) und `blf-process` (Abbruch von Prozessinstanzen, Ausführen bzw. Wecken der Instanzen, Verarbeiten ruhender Ereignisse nach dem Aufheben einer Sperre des Mandanten, Entfernen erwarteter Ereignisse), allein über `BackgroundWorkPort`, im Prozess der Anwendung, auch ohne Messaging- und Prozess-Adapter ([SPEC-279](specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2); ebenso von `blf-security` (Prüfpunkte der Audit-Ketten, Läufe der Pseudonymisierung, Sammelereignis der Abweisungen je Aussteller) und `blf-provisioning` (Aufträge und Bestandsaufnahmen der Fachdomänen außer `iam`) |
| <a id="arc-102"></a>`ARC-102` | PostgreSQL-Adapter der Ablage | Driven Adapter `blf-archive-postgresql` zu `DeletionLogArchive`, `DurableMarkArchive`, `RestrictionLogArchive` und `DomainRestrictionArchive`: eigene Datenbank, nicht die Datenhaltung der Installation, nur anhängend, mit eigener löschender Rolle für `purge`; Einträge der Installation in einer eigenen Tabelle ohne Mandant, die `purge` nicht berührt; gibt seine Schemadatei aus und führt kein DDL aus; Einbindung optional ([SPEC-411](specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter); [`LH-FA-02`](lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)) |
| <a id="arc-103"></a>`ARC-103` | Initialisierung und Abschalten | Driving Port `FrameworkLifecycle` (`blf-api`, Umsetzung `blf-engine`) mit dem Vertrag `InitializationParticipant` für Module und Adapter; vor `READY` weist jede andere Operation eines Driving Ports ab, außer am Port des Betreibers für fehlerhafte Vermerke ([`ARC-525`](#arc-525)), und keine Hintergrundarbeit läuft ([SPEC-428](specification.md#spec-428--initialisierung-und-abschalten); [`LH-FA-09`](lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)); autoritativer Driven Port `InstallationManifestStore` für das gesperrte Modulverzeichnis, verpflichtende Bindungs- und Registrierungsnachweise vor dem tatsächlichen Start (SPEC-428 Nr. 8); der Bericht nennt Zielbindungen mit Sperrgrund oder Befund |
| <a id="arc-104"></a>`ARC-104` | Messaging-Port | Produktneutrale Ports in `blf-api`: Driven Port `MessagePublisher` und Driving Port `MessageIntakePort` (Umsetzung `blf-engine`) mit dem Vertrag zu Bestätigung, Quittieren, Abonnements und Aufbewahrung im Broker; der Empfang vergleicht jede Nachricht mit dem Prüfwert der Outbox-Zeile ([SPEC-402](specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 3); mit der Dauerhaftigkeit im Broker (mindestens drei Kopien, Bestätigung ab zwei, keine Führung ohne bestätigten Stand), geprüft über die Prüfoperation des Ports, abweichbar allein ausdrücklich und mit Begründung ([SPEC-429](specification.md#spec-429--messaging-port-vertrag-und-adapter) Nr. 12 und Nr. 13); je Prozess höchstens ein Messaging-Adapter ([SPEC-429](specification.md#spec-429--messaging-port-vertrag-und-adapter); [`LH-FA-16`](lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom)) |
| <a id="arc-105"></a>`ARC-105` | Messaging-Adapter für Apache Kafka | `blf-messaging-kafka`: Umsetzung von [`ARC-104`](#arc-104) für [`ARC-014`](#arc-014), Consumer im Paket `adapter.driving`; prüft Kopien, Mindestzahl aktueller Kopien und Führungswahl je Topic; Einbindung optional ([SPEC-430](specification.md#spec-430--messaging-adapter-für-apache-kafka)) |
| <a id="arc-106"></a>`ARC-106` | Messaging-Adapter für NATS | `blf-messaging-nats`: Umsetzung von [`ARC-104`](#arc-104) für [`ARC-014`](#arc-014) mit JetStream, Consumer im Paket `adapter.driving`; prüft Kopien und Speicherart je Stream; Einbindung optional ([SPEC-431](specification.md#spec-431--messaging-adapter-für-nats)) |
| <a id="arc-107"></a>`ARC-107` | Integration für Spring Boot | `blf-spring-boot-starter`: bildet `FrameworkLifecycle` aus den Beans der Ports und ruft Initialisierung und Abschalten mit dem Container auf; Adapter ohne Fachlogik, keine Komposition; Einbindung optional ([SPEC-432](specification.md#spec-432--integrationen-für-spring-boot-und-micronaut)) |
| <a id="arc-108"></a>`ARC-108` | Integration für Micronaut | `blf-micronaut`: wie [`ARC-107`](#arc-107), mit Verdrahtung zur Übersetzungszeit; Einbindung optional ([SPEC-432](specification.md#spec-432--integrationen-für-spring-boot-und-micronaut)) |
| <a id="arc-109"></a>`ARC-109` | Zugriffsangebote, Zugriffe und Zugriffsschranke | IAM-Modul `open-iam-access`: Angebote als verwaltete Objekte mit Freigabe durch eine zweite Person (`AccessOfferPort`), Zugriffe mit Gültigkeit und Herkunft (`AccessGrantPort`), Zugriffsschranke auf jedem Weg, Verantwortliche des Zielobjekts ([SPEC-423](specification.md#spec-423--zugriffsangebote-definition-und-freigabe), [SPEC-424](specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung); [`LH-FA-52`](lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)) |
| <a id="arc-110"></a>`ARC-110` | Bestellkatalog | IAM-Modul `open-iam-governance` am `AccessRequestPort`: lesende Auswahl beantragbarer Rollen, Zugriffsangebote und Zielobjekte mit Suche und Filter, mit derselben Prüfung wie der Antrag ([SPEC-413](specification.md#spec-413--auswahl-der-beantragbaren-rollen); [`LH-FA-39`](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung)) |
| <a id="arc-111"></a>`ARC-111` | Vertretung | IAM-Modul `open-iam-governance`, Driving Port `DeputyPort`: befristete, nicht weitergebbare Vertretung beim Genehmigen und Rezertifizieren mit Höchstdauer; endet auch durch Lebenszyklus, Wechsel der Vorgesetzten und Sicherheitssperre der Identität der festlegenden Person selbst ([SPEC-412](specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren)) |
| <a id="arc-112"></a>`ARC-112` | Verweise auf ehemalige Konten | `open-iam-provisioning`: Driving Port `TargetReferencePort` mit Berechtigung, den Basen aus der Betreiberbindung und Audit; Driven Port `TargetReferences` (`open-iam-api`), den der LDAP-Connector ([`ARC-052`](#arc-052)) umsetzt; Finden ohne Wirkung, Entfernen allein auf ausdrücklichen Aufruf mit eigener Anmeldung, nichts selbsttätig ([SPEC-501](specification.md#spec-501--ldap-verweise-auf-ehemalige-konten-finden-und-entfernen)) |
| <a id="arc-113"></a>`ARC-113` | Quell-Adapter SAP SuccessFactors | Driven Adapter `open-iam-source-successfactors` zum Driven Port `IdentitySource`, nur lesend über die OData-Schnittstelle, Einbindung optional ([SPEC-505](specification.md#spec-505--sap-successfactors-zugang-feldadressen-abruf-und-grenzen), [SPEC-506](specification.md#spec-506--quell-adapter-für-sap-successfactors)) |
| <a id="arc-114"></a>`ARC-114` | SuccessFactors-Connector | Connector für SAP SuccessFactors (Driven Adapter), ändert allein Angaben vorhandener Personen und Benutzer, Einbindung optional ([SPEC-507](specification.md#spec-507--connector-für-sap-successfactors)) |
| <a id="arc-115"></a>`ARC-115` | Nachweisprüfung der Profile | Driving Adapter `blf-security-proof`: prüft das Ergebnis des Handshakes, X.509-SVID, JWT-SVID, Assertion eines Proxys und Attestierung und bildet den `SecurityContext` mit `proof`; terminiert kein TLS, fragt Statusquellen ab ([SPEC-547](specification.md#spec-547--nachweismerkmale-im-sicherheitskontext-und-in-call) bis [SPEC-553](specification.md#spec-553--proxy-weiterleitung-und-attestierung)) |
| <a id="arc-116"></a>`ARC-116` | Vertrauenskonfiguration und Sperren | In `blf-security`: Driving Ports `TrustConfigurationPort` (Vorschlag und Freigabe je Mandant) und `TrustStatePort` (Einträge, Sperren, Bestätigung und Replay-Schutz für die Adapter und die Prüfung jedes Kontexts mit `proof`), Übernahme der Konfiguration der Installation, Sperren je Ebene, Abgleich mit der Ablage ([SPEC-554](specification.md#spec-554--vertrauenskonfiguration), [SPEC-555](specification.md#spec-555--widerruf-status-und-zeitgrenzen), [SPEC-557](specification.md#spec-557--vertrauens--und-sperrstände-in-der-ablage-und-bestätigung-nach-restore)) |
| <a id="arc-117"></a>`ARC-117` | Notfallentzug | In `blf-security`: `EmergencyRevocationPort` für den Security Officer im eigenen Mandanten und `OperatorEmergencyRevocationPort` für den Betreiber über die Mandanten eines Eintrags der Installation, beide ohne Policy ([SPEC-556](specification.md#spec-556--notfallentzug)) |
| <a id="arc-215"></a>`ARC-215` | Entscheidungskomponente | Optionales Modul `blf-decision` des BLF-Kerns ohne IAM-Typen, den Typ der Stellvertretungen führt ein eigenes Typartefakt ([`ARC-063`](#arc-063)): Driving Port `AccessDecisionPort` für die externe Entscheidung, Simulation und Erklärung; das Entscheidungsmodell steht im signierten Regelpaket ([`ARC-019`](#arc-019)); Grenzen vor Verboten vor Erlaubnissen; die Prüfungen der IAM-Komposition kommen über den Vertrag `DecisionSubjectGuard`; jede Entscheidung ist an Enforcement Point, Zugriff, Subjekt, Ressource und Aktion gebunden, steht als Ereignis in der Audit-Kette des Mandanten ([`ARC-056`](#arc-056)) und zusätzlich mit Modellstand und Eingaben im Entscheidungssatz; eine eigene Auswertung ersetzt allein die Regelauswertung über `DecisionEvaluator`; der `MutationGuard` des Moduls weist Änderungen entscheidungsrelevanter Werte zu eigenen Gunsten ab ([SPEC-646](specification.md#spec-646--modul-blf-decision-ports-und-abhängigkeiten), [SPEC-647](specification.md#spec-647--entscheidungsanfrage-und-entscheidung), [SPEC-648](specification.md#spec-648--entscheidungsmodell-und-auswertung), [SPEC-656](specification.md#spec-656--entscheidungssatz-erklärung-und-datenschutz)) |
| <a id="arc-216"></a>`ARC-216` | Sicherheitsinformationen und Quellenbindungen | In `blf-decision`: Driving Ports `SignalIntakePort` (Push) und `SecuritySourcePort`, Abruf über den Driven Port `SignalSource` (Pull); eine Quelle gilt je Mandant über eine von einer anderen Person freigegebene Bindung; jede Aussage wird vor der Übernahme auf Bindung, Integrität, Zeit, Wiederholung und Reihenfolge geprüft ([SPEC-649](specification.md#spec-649--quellen-und-sicherheitsinformationen)) |
| <a id="arc-217"></a>`ARC-217` | Durchsetzung | In `blf-decision`: Driving Ports `EnforcementPort` (Eröffnung, Nachweise, Wirkungen, Bestand) und `EnforcementPointPort` (Register der Enforcement Points mit Bereich und nachgewiesenen Fähigkeiten); Auflagen mit Phase; Lebenszyklus eines Zugriffs mit monotoner `sequence` ([SPEC-650](specification.md#spec-650--auflagen), [SPEC-651](specification.md#spec-651--gültigkeitsgrenze), [SPEC-652](specification.md#spec-652--enforcement-points-und-lebenszyklus-des-zugriffs)) |
| <a id="arc-218"></a>`ARC-218` | Invalidierung und Neubewertung | In `blf-decision`: Abhängigkeitsindex mit Sperre je Schlüssel, Invalidierung in der Transaktion des Anlasses über `MutationParticipant` und den Vertrag `DecisionInvalidation`, den Lebenszyklus, Zuweisungen und Zugriffe der IAM-Komposition rufen; dauerhafte Mitteilungen über den Driven Port `EnforcementPointNotifier`, Maßnahmen über den Driven Port `RevocationHandler`, Fristprüfung; ein Worker im Paket `adapter.driving` ([SPEC-653](specification.md#spec-653--invalidierung-neubewertung-und-maßnahmen)) |
| <a id="arc-219"></a>`ARC-219` | Schutzoperation und Wiederanlaufschutz | In `blf-decision`: Driving Port `DecisionAdminPort` für Schutzoperation, Freigabe der Sperre externer Freigaben und Entscheidung über Maßnahmen; Vermerke der Epoche, des Modellstands, der Sperren und der Widerrufe von Aussagen in der Ablage ([`ARC-097`](#arc-097)); Aussagen einer älteren Epoche gelten nicht; Teilnehmer der Initialisierung ([`ARC-103`](#arc-103)) ([SPEC-654](specification.md#spec-654--schutzoperation), [SPEC-655](specification.md#spec-655--ablage-neustart-restore-und-sperre-externer-freigaben)) |
| <a id="arc-220"></a>`ARC-220` | Enforcement Point | Komponente der Anwendung außerhalb des Frameworks: fragt an, setzt Erlaubnis und Auflagen durch, meldet Nachweise und Wirkungen, beendet Zugriffe; im Mandanten registriert, mit eigenem Principal ([SPEC-652](specification.md#spec-652--enforcement-points-und-lebenszyklus-des-zugriffs) Nr. 1) |
| <a id="arc-221"></a>`ARC-221` | Quelle von Sicherheitsinformationen | Fremdes System außerhalb des Frameworks, etwa Geräteverwaltung oder Risikodienst; liefert Aussagen mit Herkunft und Gültigkeit, nur über eine freigegebene Bindung ([SPEC-649](specification.md#spec-649--quellen-und-sicherheitsinformationen) Nr. 1) |
| <a id="arc-222"></a>`ARC-222` | Provisionierungsbibliothek | Optionales Modul `blf-provisioning` des BLF-Kerns ohne IAM-Typen: Ressourcen und Bedarfe einer Fachdomäne, Sollzustand, interne Situationsklassifikation und Mindestaktionen, Konflikt- und Schreibsperre, Prüfungen vor jedem Schreibaufruf einschließlich der freigegebenen Connector-Identität und -Version, Verifikation durch Lesen, Bestandsaufnahme, Restore-Sperre je Fachdomäne; eine Zielbindung umfasst benannte Teile ihres Ziels, und eine vorgelegte Fassung steht bis zur Freigabe neben der geltenden; ein Verzeichnis der Installation führt die belegten Bereiche der Zielbindungen aller Mandanten; die IAM-Provisionierung ([`ARC-005`](#arc-005)) ist die Fachdomäne `iam`. Führt ein Auftrag Werte allein als Pseudonym, stellt die Fachdomäne sie je Versuch ihrem Connector bereit; die Bibliothek erfährt allein, ob sie bereitstehen, und setzt danach Zustand und Zähler. Vor jedem schreibenden Zielaufruf fragt der Connector die Bibliothek; sein Ergebnis nennt einen Grund aus einer deklarierten Menge, nie einen Wert des Ziels ([SPEC-674](specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration), [SPEC-675](specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche), [SPEC-676](specification.md#spec-676--sollzustand-konflikte-und-schutzmaßnahmen), [SPEC-677](specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre), [SPEC-678](specification.md#spec-678--connector-vertrag-der-bibliothek), [SPEC-679](specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek), [SPEC-680](specification.md#spec-680--restore-sperre-je-fachdomäne)) |
| <a id="arc-223"></a>`ARC-223` | Ports der Provisionierungsbibliothek | Port-Modul `blf-provisioning-api`: Driven Port `TargetConnector` mit stabiler Identität, Version und Beschreibung der nachgewiesenen Garantien; die Komposition bindet ihn je Fachdomäne und Zielart eindeutig, bei umgesetztem `ConnectorAdmission` als `DeferredConnector`, der ihn erst nach der Zulassung erzeugt, jede Zielbindung hält ihren Umfang aus Teilen und, wenn sie Ressourcenklassen führt, die freigegebene Umsetzung und den Prüfwert ihrer Konfiguration und nennt gegebenenfalls ihre Vorgängerin, die Lesesicht zeigt eine vorgelegte Fassung neben der geltenden; Verträge `OrderStore`, `ReleaseCheck`, `RestrictionLedger`, `RestoreHold`, `InitializationHoldCheck`, `AttemptValues`, `ConnectorAdmission`, `DesiredStateRecorder`, `DriftHandler`, `ProvisioningAuthority`, Driving Ports `DomainProvisioningPort`, auch mit den Lesesichten auf Zielbindungen und ihren Bestand und den Prüfobjekten für eine eigene Lesung der Fachdomäne, `DomainInventoryPort`, auch mit der Lesesicht auf nicht geführte Objekte, `ProvisioningOrderDecisionPort`, `ProvisioningRestorePort`; Zielbindungen aller Fachdomänen, auch `iam`, in einem Bestand; Connectoren einer Fachdomäne hängen vom Framework allein davon ab und daneben höchstens von der Client-Bibliothek ihres Ziels und einem Vertragsmodul ihrer Fachdomäne; die Klassifikation wertet ausschließlich vorhandene nachgewiesene Ergebnisfakten und fachliche Bedarfe aus, ohne neue öffentliche Portform ([SPEC-674](specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration), [SPEC-678](specification.md#spec-678--connector-vertrag-der-bibliothek)) |
| <a id="arc-523"></a>`ARC-523` | Einschränkungsprotokoll | Driven Port `RestrictionLogArchive` (`blf-api`) der Ablage ([`ARC-097`](#arc-097)) und Vertrag `IamRestrictionLedger` (`open-iam-api`, Umsetzung `open-iam-identity`, Aufrufer auch `open-iam-access`): Einträge zu Sicherheitssperre, ihrem Aufheben, Austritt, gelöster und geänderter Zuordnung, beendeter Zuweisung und beendetem Zugriff in der Transaktion der Einschränkung, Markierung in der Datenhaltung, Anwenden bei jeder Initialisierung; Angabe zum Auslöser über `LookupKeyProvider` mit dem Zweck `HOLD_TRIGGER` und gemeinsames Aufheben einer angewendeten Sperre ([SPEC-982](specification.md#spec-982--einschränkungsprotokoll-einträge-port-und-ablage) bis [SPEC-986](specification.md#spec-986--gemeinsames-aufheben-einer-angewendeten-sicherheitssperre); [`LH-FA-55`](lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore)) |
| <a id="arc-524"></a>`ARC-524` | Wiederanlaufsperre | `open-iam-provisioning`: hält nach einem Restore mit Angabe je Mandant jeden erlaubenden Auftrag in `HELD`, bis der Security Officer einer anderen Person über `ProvisioningOrderPort` freigibt, für das Paar einer Person des Freigebenden über das Ende der Sperre hinaus; für die Fachdomäne `iam` ist sie die Restore-Sperre der Provisionierungsbibliothek ([`ARC-222`](#arc-222)), deren Worker sie über den Vertrag `RestoreHold` liest; Entzüge laufen sofort ([SPEC-988](specification.md#spec-988--wiederanlaufsperre-und-zustand-held), [SPEC-989](specification.md#spec-989--abfrage-und-freigabe-zurückgehaltener-aufträge)) |
| <a id="arc-525"></a>`ARC-525` | Fehlerhafte Vermerke der Ablage | In `open-iam-identity`: Driving Port `ArchiveMarkRepairPort` des Betreibers ohne Sicherheitskontext, nutzbar auch ohne gelungene Initialisierung, zum Anzeigen, Berichtigen und Beenden; Driving Port `ArchiveMarkConfirmationPort` des Security Officers; hält bis zur Bestätigung die Läufe der Quellen ([`ARC-093`](#arc-093)) bzw. Erstübernahme und Zuordnen ([`ARC-095`](#arc-095), [`ARC-096`](#arc-096)) zurück ([SPEC-978](specification.md#spec-978--fehlerhafte-vermerke-der-ablage-anzeigen-übergabe-und-wirkung), [SPEC-979](specification.md#spec-979--bestätigung-der-übergabe-zu-einem-fehlerhaften-vermerk); [`LH-FA-64`](lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage)) |

[`ARC-041`](#arc-041) bis [`ARC-044`](#arc-044) sind in „OIDC- und Keycloak-Integrationsarchitektur“,
[`ARC-045`](#arc-045) bis [`ARC-048`](#arc-048) in „Open IAM Library-First“ und [`ARC-069`](#arc-069) in
„Referenzanwendung“ definiert, jeweils an der Überschrift; [`ARC-062`](#arc-062) und [`ARC-070`](#arc-070) stehen in §3.
Die Abschnitte „Lebenszyklus der Identität“, „Pseudonymisierung“ und „Typregistrierung und Persistenzschema“ beschreiben
[`ARC-059`](#arc-059) bis [`ARC-062`](#arc-062) bzw. [`ARC-063`](#arc-063) und [`ARC-064`](#arc-064); der Abschnitt
„Mandantenfähigkeit“ beschreibt [`ARC-071`](#arc-071) bis [`ARC-073`](#arc-073), der Abschnitt „Governance“
[`ARC-075`](#arc-075) bis [`ARC-081`](#arc-081), und der Abschnitt „Provisionierungsziele“ führt [`ARC-074`](#arc-074)
und [`ARC-114`](#arc-114) mit den Connectoren, „Führende Quellen“ [`ARC-113`](#arc-113). Die Abschnitte „Autorisierung“,
„Identitäten“, „Führende Quellen“, „Bestandsaufnahme und Zielkonfiguration“ und „Dauerhafte Vermerke und Restore“
beschreiben [`ARC-082`](#arc-082) bis [`ARC-097`](#arc-097) und [`ARC-102`](#arc-102); [`ARC-099`](#arc-099) und
[`ARC-100`](#arc-100) stehen in §3. [`ARC-103`](#arc-103) beschreibt „Initialisierung und Abschalten“, „Messaging“
[`ARC-104`](#arc-104) bis [`ARC-106`](#arc-106), „Integrationen“ [`ARC-107`](#arc-107) und [`ARC-108`](#arc-108),
„Zugriffsangebote, Bestellkatalog und Vertretung“ [`ARC-109`](#arc-109) bis [`ARC-111`](#arc-111); [`ARC-112`](#arc-112)
beschreibt der Abschnitt „Provisionierungsziele“, „Nachweisprofile, Vertrauensanker und Notfallentzug“
[`ARC-115`](#arc-115) bis [`ARC-117`](#arc-117), „Dauerhafte Vermerke und Restore“ [`ARC-523`](#arc-523) bis
[`ARC-525`](#arc-525); [`ARC-118`](#arc-118) und [`ARC-119`](#arc-119) stehen in §3.
[`ARC-215`](#arc-215) bis [`ARC-223`](#arc-223) stehen in §1, ihre Abläufe in §4 und ihre Vertrauensgrenzen in
„Security Architecture und Threat Modeling“. Die Kennungen `ARC-020`, `ARC-021` und `ARC-065` bis `ARC-068` sind nicht
vergeben.

[`ARC-001`](#arc-001) bis [`ARC-006`](#arc-006) sind **logische** Komponenten
([SPEC-122](specification.md#spec-122--logische-komponenten)): Ohne Aufteilung laufen sie im selben Prozess; die
Aufteilung auf Services ist Sache der Anwendung und des Betriebs.

## 2. Schichten und Constraints

| Komponente(n) | Schicht     | Verantwortlichkeit          | Darf importieren                  | Darf NICHT importieren                |
| ------------- | ----------- | --------------------------- | --------------------------------- | ------------------------------------- |
| [`ARC-008`](#arc-008)     | Domain      | Reine Kotlin-Fachregeln     | Kotlin/JDK, eigene Domain-Typen   | Spring, Micronaut, Ktor, Datenbank, Transport, OTel |
| [`ARC-008`](#arc-008)     | Application | Use Cases und Port-Verträge | Domain                            | Konkrete Adapter, Spring, Micronaut, Ktor |
| [`ARC-007`](#arc-007)     | Driving     | Transport zu Use Case; mitgeliefert oder vom Anwender geschrieben | Driving Ports, DTO-Mapping | Persistenzadapter direkt |
| [`ARC-009`](#arc-009)     | Driven      | Implementiert Driven Ports; mitgeliefert oder vom Anwender geschrieben | Ports, Domain, Technik | Driving Adapter |
| [`ARC-050`](#arc-050) bis [`ARC-054`](#arc-054), [`ARC-074`](#arc-074), [`ARC-114`](#arc-114) | Driven (Connector) | Implementiert [`ARC-049`](#arc-049) für genau ein Ziel | [`ARC-049`](#arc-049), veröffentlichte Ports, Client-Bibliothek des eigenen Ziels | Kern-Interna, Driving Adapter, Client-Bibliotheken anderer Zielfamilien ([SPEC-150](specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien)) |
| [`ARC-010`](#arc-010)     | Bootstrap   | Verdrahtung                 | Alle für DI erforderlichen Module | Fachregeln implementieren             |
| [`ARC-115`](#arc-115)     | Driving (`blf-security-proof`) | Nachweise prüfen, Kontext bilden | `blf-api`, Kryptographie des JDK | Kern-Module außer `blf-api`, IAM-, NET- und PAM-Module, `blf-security-oidc`, Bibliotheken außerhalb des JDK |
| [`ARC-116`](#arc-116), [`ARC-117`](#arc-117) | Application (`blf-security`) | Vertrauenskonfiguration, Sperren, Notfallentzug | Domain, Driven Ports (Persistenz, Audit, Outbox, Ablage) | Konkrete Adapter, [`ARC-115`](#arc-115), IAM-Module |
| [`ARC-059`](#arc-059)     | Application (IAM-Modul) | Lebenszyklus-Use-Cases der Identität | Domain, Driven Ports (Persistenz, Audit, Outbox) | Connectoren und Client-Bibliotheken der Ziele ([SPEC-150](specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien)) |
| [`ARC-060`](#arc-060)     | Driving (Worker, Paket `adapter.driving` in `open-iam-identity`, [SPEC-279](specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2) | Ruft [`ARC-059`](#arc-059) im Auslöser System auf | Driving Ports, Port `Clock` | Persistenzadapter direkt |
| [`ARC-061`](#arc-061)     | Application (BLF-Kern) | Pseudonymisieren, Gleichheitsformen, Rückführung, Läufe | Domain, Port `PseudonymKeyProvider`, Driven Port `PseudonymVault`, Kryptographie des JDK | Konkrete Adapter, Connectoren, IAM-Module ([SPEC-107](specification.md#spec-107--blf-modulmatrix), `ARCH-NEG-09`) |
| [`ARC-071`](#arc-071)     | Application (BLF-Kern) | Mandantenkontext als Eingabe der Driving Ports und Teil des Sicherheitskontexts; Prüfung vor jedem Zugriff | Domain, Principal-Kontext | Konkrete Adapter, Wahl der Quelle des Kontexts (Token, Pfad, Header: Sache des Driving Adapters) |
| [`ARC-072`](#arc-072)     | Driven (Persistenzadapter) | Mandantengrenze in jeder Abfrage und Mutation der Persistenz | Driven Ports, Domain, Technik des Produkts | Zugriff ohne Mandantenkontext, mandantenübergreifende Abfrage, Driving Adapter |
| [`ARC-073`](#arc-073)     | Application (IAM-Modul) | Use Cases der Mandantenverwaltung | Domain, Driven Ports (Persistenz, Audit, Outbox) | Zugriff auf Mandantendaten, Connectoren und Client-Bibliotheken der Ziele ([SPEC-150](specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien)) |
| [`ARC-075`](#arc-075), [`ARC-076`](#arc-076) | Application (IAM-Modul `open-iam-access`) | Rollenkatalog, Zuweisungen und Zuweisungsschranke | Domain, Driven Ports (Persistenz, Audit, Outbox), Snapshot des Regelkatalogs | `open-iam-governance`, Connectoren und Client-Bibliotheken der Ziele ([SPEC-150](specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien)) |
| [`ARC-077`](#arc-077) bis [`ARC-080`](#arc-080) | Application (IAM-Modul `open-iam-governance`) | Anfragen, Ausnahmen, Rezertifizierung, Berichte | Domain, Use-Case-Verträge von `open-iam-access`, `PrincipalLinkPort` für Zuordnungen im Bericht, Driven Ports | Schreiben von Zuweisungen an [`ARC-076`](#arc-076) vorbei, Connectoren und Client-Bibliotheken der Ziele ([SPEC-150](specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien)) |
| [`ARC-081`](#arc-081)     | Driving (Worker, Paket `adapter.driving` in `open-iam-access` und `open-iam-governance`) | Ruft [`ARC-076`](#arc-076), [`ARC-077`](#arc-077) und [`ARC-079`](#arc-079) im Auslöser System auf | Driving Ports, Port `Clock` | Persistenzadapter direkt |
| [`ARC-082`](#arc-082)     | Application (BLF-Kern: `blf-security`, Port in `blf-api`) | Autorisierungsschritt, einziger Aufrufer des Policy-Ports neben den Abfragen | Domain, `PolicyPort`, `SystemRoleProvider`, `PrincipalIdentity` | Konkrete Adapter, IAM-Module |
| [`ARC-083`](#arc-083), [`ARC-084`](#arc-084) | Application (BLF-Kern: `blf-policy`, optional) | Berechtigungsmodell auswerten, Berechtigungsabfragen | `blf-api`, `blf-model`, `blf-rules`, `blf-engine` | IAM-Module, Adapter, eigener Datenbestand ([SPEC-107](specification.md#spec-107--blf-modulmatrix)) |
| [`ARC-085`](#arc-085) bis [`ARC-088`](#arc-088) | Application (BLF-Kern; `DerivedEffectGuard` in `open-iam-provisioning`) | Prüfung auf eigene Vorteile, Urheber, Prozessbefehle, Bestätigen | Verträge in `blf-api`, Domain, Driven Ports | Kern-Kante zu IAM-Modulen ([SPEC-401](specification.md#spec-401--befehle-eines-prozesses) Nr. 3 b), [SPEC-061](specification.md#spec-061--modul-abhängigkeitsregeln)) |
| [`ARC-089`](#arc-089), [`ARC-091`](#arc-091) bis [`ARC-093`](#arc-093) | Application (IAM-Modul `open-iam-identity`) | Zuordnung, Organisation, Dienstidentitäten, ruhende Beziehungen, Quellen | Domain, Driven Ports, Verträge in `blf-api` und `open-iam-api` | Connectoren und Client-Bibliotheken der Ziele ([SPEC-150](specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien)) |
| [`ARC-090`](#arc-090)     | Driving Ports (`blf-api` mit Umsetzung in `blf-security`; `open-iam-api` mit Umsetzung in `open-iam-identity`) | Übergaben des Betreibers entgegennehmen | Domain, Driven Ports | Sicherheitskontext oder Policy-Erlaubnis als Zugang ([SPEC-347](specification.md#spec-347--wiederöffnen-des-startzustands-durch-den-betreiber), [SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber)) |
| [`ARC-095`](#arc-095), [`ARC-096`](#arc-096) | Application (IAM-Modul `open-iam-provisioning`) | Bestandsaufnahme, Kontohandlungen, Zielkonfiguration | Domain, [`ARC-049`](#arc-049), Driven Ports, Verträge in `blf-api` und `open-iam-api` | Konkrete Connectoren |
| [`ARC-094`](#arc-094)     | Driven (Adapter `open-iam-source-csv`) | Implementiert `IdentitySource` | IAM-API (Port), BLF-Ports ([SPEC-110](specification.md#spec-110--iam-artefaktmatrix)) | Driving Adapter, fachliche Prüfung der Werte ([SPEC-358](specification.md#spec-358--port-der-führenden-quelle-und-csv-adapter) Nr. 1) |
| [`ARC-113`](#arc-113)     | Driven (Adapter `open-iam-source-successfactors`) | Implementiert `IdentitySource` | IAM-API (Port), BLF-Ports ([SPEC-110](specification.md#spec-110--iam-artefaktmatrix)) | Driving Adapter, schreibende Aufrufe, fachliche Prüfung der Werte |
| [`ARC-098`](#arc-098)     | Driving (Worker, Paket `adapter.driving` in `open-iam-identity` und `open-iam-provisioning`) | Führt fällige Läufe und Fristen im Systemkontext aus | Driving Ports, Port `Clock` | Persistenzadapter direkt |
| [`ARC-101`](#arc-101)     | Driving (Worker, Paket `adapter.driving` in `blf-engine`, `blf-process`, `blf-security` und `blf-provisioning`) | Führt Aufträge des Kerns nach dem Commit und nach der Initialisierung im Systemkontext aus | Driving Ports, Port `Clock` | Persistenzadapter direkt, IAM-Module |
| [`ARC-102`](#arc-102)     | Driven (Adapter `blf-archive-postgresql`) | Implementiert `DeletionLogArchive`, `DurableMarkArchive`, `RestrictionLogArchive` und `DomainRestrictionArchive` | Driven Ports, JDBC ([SPEC-107](specification.md#spec-107--blf-modulmatrix)) | `blf-persistence-postgresql`, DDL, Rückabhängigkeit des Kerns |
| [`ARC-103`](#arc-103)     | Application (BLF-Kern: Port in `blf-api`, Umsetzung `blf-engine`) | Initialisierung und Abschalten in fester Reihenfolge | Verträge in `blf-api`, Driven Ports | IAM-Module (die Teilnahme läuft über `InitializationParticipant`), konkrete Adapter |
| [`ARC-104`](#arc-104)     | Ports (`blf-api`; Umsetzung des Empfangs in `blf-engine`) | Produktneutraler Vertrag für Versand und Empfang | Domain | Broker-Client, produktspezifische Begriffe |
| [`ARC-105`](#arc-105), [`ARC-106`](#arc-106) | Driven (Adapter), Consumer als Driving Adapter im Paket `adapter.driving` | Setzen [`ARC-104`](#arc-104) für ein Broker-Produkt um | Messaging-Ports, Client des eigenen Brokers ([SPEC-107](specification.md#spec-107--blf-modulmatrix)) | Rückabhängigkeit des Kerns, Fachentscheidungen (`HEX-06`) |
| [`ARC-107`](#arc-107), [`ARC-108`](#arc-108) | Driving (Adapter, Paket `adapter.driving`, [SPEC-279](specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2) | Verbinden [`ARC-103`](#arc-103) mit dem Container | Publizierte BLF-API, ihr jeweiliges Framework | Andere Adapter-Module, Fachlogik, Rückabhängigkeit des Kerns |
| [`ARC-109`](#arc-109)     | Application (IAM-Modul `open-iam-access`) | Zugriffsangebote, Zugriffe, Zugriffsschranke | Domain, Driven Ports, Verträge in `blf-api` und `open-iam-api` | `open-iam-governance`, Connectoren und Client-Bibliotheken der Ziele ([SPEC-150](specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien)) |
| [`ARC-110`](#arc-110), [`ARC-111`](#arc-111) | Application (IAM-Modul `open-iam-governance`) | Bestellkatalog, Vertretung | Domain, Use-Case-Verträge von `open-iam-access`, Driven Ports | Schreiben von Zugriffen oder Zuweisungen an den Schranken vorbei |
| [`ARC-112`](#arc-112) | Application (IAM-Modul `open-iam-provisioning`) | Verweise auf ehemalige Konten finden und entfernen | Domain, Driven Port `TargetReferences`, [`ARC-090`](#arc-090), Audit-Port | Konkrete Connectoren, Aufträge, Worker |
| [`ARC-215`](#arc-215) bis [`ARC-219`](#arc-219) | Application (BLF-Kern, Modul `blf-decision`) | Externe Entscheidung, Informationen, Durchsetzung, Invalidierung, Schutzoperation | `blf-api`, `blf-model`, `blf-rules`, `blf-engine` | IAM-Module und IAM-Typen, `blf-policy`, Adapter; Abhängigkeit eines veröffentlichten Moduls auf `blf-decision` ([SPEC-646](specification.md#spec-646--modul-blf-decision-ports-und-abhängigkeiten) Nr. 1, [SPEC-107](specification.md#spec-107--blf-modulmatrix)) |
| [`ARC-222`](#arc-222) | Application (BLF-Kern, Modul `blf-provisioning`) | Fachdomänenunabhängige Provisionierung | `blf-api`, `blf-model`, `blf-rules`, `blf-engine`, `blf-provisioning-api` | IAM-Module, Adapter, Netzwerk- und Client-Bibliotheken, `blf-decision`, `blf-policy`; Abhängigkeit eines Kern-Moduls auf die Bibliothek ([SPEC-674](specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration) Nr. 1) |
| [`ARC-223`](#arc-223) | Ports (Modul `blf-provisioning-api`) | Port und Verträge der Bibliothek | `blf-api` | IAM-Module, Adapter, Client-Bibliotheken ([SPEC-674](specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration) Nr. 1) |
| [`ARC-523`](#arc-523) | Application (Port in `blf-api`; Vertrag in `open-iam-api`, Umsetzung in `open-iam-identity`, Aufrufer auch `open-iam-access`) | Einschränkungen festhalten und bei der Initialisierung anwenden | Domain, Driven Ports, Verträge in `blf-api` und `open-iam-api` | Konkrete Adapter der Ablage, Policy beim Anwenden, Kante von `open-iam-identity` zu `open-iam-access` |
| [`ARC-524`](#arc-524) | Application (IAM-Modul `open-iam-provisioning`) | Erlaubende Aufträge zurückhalten, abfragen und freigeben | Domain, [`ARC-049`](#arc-049), Driven Ports, Verträge in `blf-api` und `open-iam-api` | Konkrete Connectoren, Ports der Ablage |
| [`ARC-525`](#arc-525) | Application (IAM-Modul `open-iam-identity`) | Fehlerhafte Vermerke anzeigen, Übergaben anhängen und anwenden, bestätigen | Domain, [`ARC-089`](#arc-089), [`ARC-097`](#arc-097), Driven Ports, Vertrag `ArchivedMarkHandler` in `open-iam-api` | `open-iam-provisioning`, konkrete Adapter; beim Port des Betreibers Sicherheitskontext oder Policy-Erlaubnis als Zugang |
| [`ARC-069`](#arc-069)     | Komposition (Anwendung des Projekts) | Verdrahtet Kern, IAM-Module, Typmodule und die Adapter der Bestückung; trägt die Szenarien des Funktionsnachweises | Alle Module der Bestückung ([SPEC-187](specification.md#spec-187--referenzbestückung-der-referenzanwendung)) | Fachregeln (`HEX-06`), Eintrag im BOM |

[`ARC-018`](#arc-018) importiert nur Kotlin/JDK und interne generische Domain-Module
([SPEC-061](specification.md#spec-061--modul-abhängigkeitsregeln),
[SPEC-107](specification.md#spec-107--blf-modulmatrix)). [`ARC-019`](#arc-019) definiert Ports und Snapshots, aber
keinen verpflichtenden zentralen Remote-Service. Jede Komposition verdrahtet **dieselbe** fachliche Engine, es gibt
nicht zwei Implementierungen der Geschäftsregeln; die Anwendung bildet die Komposition, das Framework liefert sie nicht.
Zwischen den IAM-Modulen der Governance zeigt die Kante nur von `open-iam-governance` auf `open-iam-access`. Das
optionale `blf-policy` gehört zum Kern, und kein anderes Modul hängt zwingend davon ab
([SPEC-107](specification.md#spec-107--blf-modulmatrix)).

Abhängigkeiten sind compile-time nach innen gerichtet. Der Temporal-Adapter ist das eigene, einzeln einzubindende
Adapter-Modul `blf-process-temporal` mit der Hauptrolle `adapter.driven` und seinem Worker als Driving Adapter, die
Messaging-Adapter `blf-messaging-kafka` und `blf-messaging-nats` ebenso mit ihren Consumern; der Consumer eines Brokers
ist Driving Adapter, der Producer Driven Adapter, und der Worker ruft die Prozessausführung allein über ihren Driving
Port auf. Der mitgelieferte Persistenzadapter ist das Adapter-Modul `blf-persistence-postgresql` mit derselben Rolle und
bedient PostgreSQL; jedes weitere Datenbankprodukt bedient ein weiterer Adapter, den ein Anwender nach „Eigene Adapter“
selbst schreibt. Der Adapter der Ablage ([`ARC-102`](#arc-102)) hängt nicht vom Persistenzadapter ab. Die
Object-Komponente ist der einzige autoritative Writer für Objekt- und Relationszustand
([SPEC-034](specification.md#spec-034--externe-commands-über-driving-adapter)); in einer JVM besitzt sie die Mutation
innerhalb einer lokalen UnitOfWork.

### Verträge zwischen den Modulen

Braucht ein Modul, etwa die Object-Komponente oder `open-iam-identity`, eine Leistung eines Moduls, von dem es nicht
abhängen darf, ruft es einen Vertrag auf, den jenes Modul implementiert; so bleibt die Compile-Richtung erhalten. Diese
Verträge sind keine Driving Ports. Welche Pflicht sind, steht in
[SPEC-309](specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 8,
[SPEC-341](specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze) Nr. 1, [SPEC-366](specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze) Nr. 1, [SPEC-388](specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz) Nr. 1, [SPEC-402](specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 9 k) (`OnlyByCondition`), [SPEC-440](specification.md#spec-440--objekt--und-relationsports) Nr. 6 und [SPEC-646](specification.md#spec-646--modul-blf-decision-ports-und-abhängigkeiten) Nr. 3.

| Vertrag | Deklariert in | Implementiert von | Aufgerufen von |
| --- | --- | --- | --- |
| `PrincipalIdentity` | `blf-api` | `open-iam-identity` | Driving Ports von Kern und IAM-Modulen, Rückführung ([`ARC-061`](#arc-061)) |
| `MutationParticipant` | `blf-api` | `open-iam-identity`, `open-iam-access`, `open-iam-governance`, `open-iam-provisioning`, `blf-provisioning`, `blf-decision`, externe Fachdomänen mit geschützten Typen | Object-Komponente |
| `RestrictedRelationSource` | `blf-api` | `open-iam-identity` | Auswertung der Engine |
| `RestrictionRecalculation` | `blf-api` | BLF-Kern | `open-iam-identity` |
| `MutationGuard` | `blf-api` | `open-iam-identity`, `open-iam-provisioning`, `open-iam-access` (Zugriffsschranke), `blf-decision`, externe Fachdomänen mit geschützten Typen | Object-Komponente |
| `DerivedEffectGuard` | `blf-api` | `open-iam-provisioning` | Object-Komponente, Rollenänderung, Lebenszyklus, Bestätigen |
| `ProcessCommandHandler` | `blf-api` | Object-Komponente, `open-iam-access`, `open-iam-governance` | Prozesskomponente |
| `PolicyDataSource` | `blf-api` | Persistenzadapter, umschlossen vom Dekorator aus [`ARC-061`](#arc-061) | `blf-policy`; Engine (Vorschau; in Regeln allein die Gleichheitsformen, auch ohne `blf-policy`) |
| `PlannedRelationSource` | `blf-api` | `open-iam-access` | Prüfung auf eigene Vorteile ([`ARC-085`](#arc-085)) |
| `InitializationParticipant` | `blf-api` | teilnehmende Module und Adapter, auch [`ARC-055`](#arc-055) mit den Mindestlängen je Aussteller, [`ARC-115`](#arc-115) mit den Einträgen der Installation und [`ARC-116`](#arc-116) mit dem Abgleich der Vertrauensstände | Initialisierung ([`ARC-103`](#arc-103)) |
| `TransportSecurity`, `SshSecurity`, `TransportSecurityFactory` | `blf-api` | `blf-security` | `blf-provisioning` ([`ARC-222`](#arc-222)), Connectoren ([`ARC-223`](#arc-223), [`ARC-049`](#arc-049)), externe Fachdomänen für eigene Lesungen über `DomainProvisioningPort` ([`ARC-223`](#arc-223)) |
| `EffectiveRoleSource`, `ResponsibilitySource` | `blf-api` | `open-iam-access` | Autorisierung und Prüfung ([`ARC-082`](#arc-082) bis [`ARC-085`](#arc-085)) |
| `RightsChangeGuard`, `PolicyModelCompiler` | `blf-api` | `blf-policy` | Mutationen bzw. Regelkatalog |
| `DerivedValueParticipant` | `blf-api` | `open-iam-provisioning` | Neuberechnung am Ende einer Tilgung ([`ARC-003`](#arc-003)) |
| `CalculatedValuePreview` | `blf-api` | `blf-engine` | Prüfung auf eigene Vorteile ([`ARC-085`](#arc-085)) |
| `OnlyByCondition` | `blf-api` | `blf-catalog`, `open-iam-provisioning`, `open-iam-governance` | Auswahl der auslösenden Urheber in `blf-api` ([`ARC-086`](#arc-086)) für jede Regel, die einen Handelnden ausschließt: Prozessbefehle, `AssignmentGate`, Anfrage der Verarbeitung, Zugriffsschranke, Abgleichsmerkmal, `RightsChangeGuard` samt Zurückschreiben und `DerivedEffectGuard` |
| `IdentityDirectory`, `AssignmentRevision`, `DormancyRecorder` | `open-iam-api` | `open-iam-identity` | `open-iam-access`, `open-iam-governance`, `open-iam-provisioning` |
| `IdentityLifecycleParticipant` | `open-iam-api` | `open-iam-access`, `open-iam-governance` | `open-iam-identity` |
| `IdentityRemovalParticipant` | `open-iam-api` | `open-iam-access`, `open-iam-governance`, `open-iam-provisioning` | `open-iam-identity` |
| `MatchAttributeDirectory` | `open-iam-api` | `open-iam-provisioning` | `open-iam-identity` |
| `AssignmentGate` | `open-iam-access` | `open-iam-access` | `open-iam-governance` |
| `AccessGate` | `open-iam-access` | `open-iam-access` | `open-iam-governance` |
| `AuthorizationStep` | `blf-api` | `blf-security` | Object-Komponente, Use Cases der IAM-Module |
| `CatalogView` | `blf-api` | `blf-catalog` | Object-Komponente, Prozesskomponente, `blf-policy`, IAM-Module |
| `ObjectWriter` | `blf-api` | `blf-engine` | Use Cases der IAM-Module, Neuberechnung, Bestätigen, Prozessbefehle |
| `AuditWriter`, `CommandLedger` | `blf-api` | `blf-security` | Use Cases von Kern und IAM-Modulen |
| `ActivationParticipant` | `blf-api` | Prozesskomponente | Regelkatalog bei der Aktivierung |
| `StepEvaluation` | `blf-api` | `blf-engine` | Prozesskomponente |
| `ProcessActivity` | `blf-api` | Anwendung | Prozesskomponente |
| `DesiredStateParticipant` | `open-iam-api` | `open-iam-provisioning` | `open-iam-identity`, `open-iam-access` |
| `DurableMarkLedger` | `open-iam-api` | `open-iam-identity` | `open-iam-provisioning` |
| `MultiUserTargetPermissions` | `open-iam-api` | `open-iam-provisioning` | `open-iam-access` |
| `UnapprovedAssignments` | `open-iam-api` | `open-iam-access` | `open-iam-provisioning` |
| `TargetRemovalParticipant` | `blf-api` | `open-iam-provisioning` | `blf-security` bei der Übernahme der Bindungen |
| `TargetBindingParticipant` | `blf-api` | `open-iam-provisioning` | `blf-security` bei jeder Übergabe der Bindungen |
| `TenantErasureParticipant` | `blf-api` | `blf-security`, `blf-provisioning` | `open-iam-identity` im Löschlauf eines Mandanten |
| `TenantRejectionRecorder` | `blf-api` | `blf-security` | `open-iam-identity` bei einer abgewiesenen Aktion der Mandantenverwaltung ohne vorhandenen Mandanten |
| `OperatorDeclarations` | `blf-api` | `blf-security` | `open-iam-provisioning` |
| `DecisionInvalidation` | `blf-api` | `blf-decision` | Regelkatalog bei der Aktivierung eines Modellstands, `open-iam-identity`, `open-iam-access`, `blf-security`, Module, die Objekte oder Relationen ohne die Object-Komponente schreiben |
| `ActorSubjects` | `blf-api` | `blf-decision`, `open-iam-identity` | `blf-decision` |
| `ModuleWorkspace` | `blf-api` | BLF-Kern | externe Fachdomänen, für eigene Datensätze und Einträge zu ihren Einschränkungen in der Ablage |
| `AuditRecovery` | `blf-api` | `blf-security` | Initialisierung ([`ARC-103`](#arc-103)) |
| `RestoreRecorder` | `blf-api` | `blf-engine` | `blf-security` beim Erfassen eines Restores |

## Hexagonale Struktur — Abbildung von LH-QA-04

Die Sicht bildet die Anforderung
[LH-QA-04](lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) ab: hexagonale
Architektur mit expliziten Driving und Driven Ports und Adaptern. Sie führt keinen eigenen Anspruch ein, sondern
ordnet die Komponenten aus §1 und §2 den Rollen des Hexagons zu. Der Nachweis ist die Prüfung nach
[LH-QA-04](lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung); die Regeln und ihre
Prüfung stehen in [SPEC-279](specification.md#spec-279--hexagonale-struktur-und-nachweis).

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
      DA4["ARC-107 und ARC-108 Integrationen (Paket adapter.driving)"]
      DA5["ARC-115 Nachweisprüfung (X.509, SPIFFE)"]
    end
    subgraph HEX["Hexagon: Kern und Anwendungsschicht"]
      DPI["ARC-008 Driving Ports, darunter ARC-103 und der Empfang von ARC-104"]
      APP["ARC-008 Application: Use Cases, dazu ARC-001 bis ARC-006, ARC-059, ARC-061, ARC-071, ARC-073, ARC-075 bis ARC-080, ARC-082 bis ARC-093, ARC-095, ARC-096, ARC-103, ARC-109 bis ARC-112, ARC-116, ARC-117"]
      DOM["ARC-018 Kern und ARC-008 Domain: Objekte, Regeln, Invarianten"]
      DPO["ARC-008 Driven Ports: ARC-049, ARC-056 Audit-Port, ARC-058, ARC-097, ARC-104 Versand, Persistenz-, Policy- und Quellen-Port"]
    end
    subgraph DRN["Driven Adapter (Austritt)"]
      VA1["ARC-009 Persistenzadapter für PostgreSQL und Outbox, ARC-064 Ableitung der Schemadatei, ARC-072 Mandantenisolation"]
      VA2["ARC-105 und ARC-106 Messaging-Adapter, ARC-009 Workflow Client"]
      VA3["ARC-050 bis ARC-054, ARC-074 und ARC-114 Connectoren"]
      VA4["ARC-009 OTLP-Adapter"]
      VA5["ARC-094 CSV-Adapter und ARC-113 SuccessFactors-Adapter der führenden Quellen"]
      VA6["ARC-102 PostgreSQL-Adapter der Ablage"]
    end
    IDP["ARC-016 Identity Provider"]
    E1["ARC-013 Relationale Persistenz (PostgreSQL)"]
    E2["ARC-014 Messaging-Broker, ARC-015 Workflow Engine"]
    E3["ARC-017 Provisionierungs-Zielsysteme"]
    E4["ARC-012 OpenTelemetry Collector"]
    E5["ARC-099 Führende Quelle"]
    E6["ARC-100 Ablageort: eigene Datenbank"]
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
    DA4 --> DPI
    VA6 --> DPO
    VA6 --> E6
    DOM -.->|"verboten"| VA1
    APP -.->|"verboten"| VA3
    DA1 -.->|"verboten"| VA1
    VA1 -.->|"verboten"| DA1
    DA5 --> DPI
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
  style HEX fill:#fff7d6,stroke:#3730a3,color:#0b1220
  linkStyle 21,22,23,24 stroke:#b91c1c,stroke-width:2px,stroke-dasharray:6 4
```

Legende: Ein durchgezogener Pfeil ist eine erlaubte Abhängigkeit (Aufruf eines Ports oder Implementierung eines Ports)
bzw. ein Aufruf nach außen. Ein gestrichelter roter Pfeil mit der Beschriftung „verboten“ ist eine Kante, die der
`architecture-check` abweist: Kern oder Anwendungsschicht zu einem Adapter, ein Driving Adapter zu einem Driven
Adapter und ein Driven Adapter zu einem Driving Adapter
([SPEC-279](specification.md#spec-279--hexagonale-struktur-und-nachweis)). Die Pfeile zwischen Adapter und Port zeigen
die Abhängigkeit, nicht den Datenfluss.

| Rolle | Komponenten | Hinweis |
| ----- | ----------- | ------- |
| Kern (Domain) | [`ARC-018`](#arc-018), [`ARC-008`](#arc-008) Domain; `blf-policy` ([`ARC-083`](#arc-083)) | Reine Fachregeln, kein IAM, keine Technik (Schichtentabelle in §2) |
| Anwendungsschicht | [`ARC-008`](#arc-008) Application, [`ARC-001`](#arc-001), [`ARC-002`](#arc-002) bis [`ARC-004`](#arc-004), [`ARC-006`](#arc-006), [`ARC-061`](#arc-061), [`ARC-071`](#arc-071), [`ARC-082`](#arc-082) bis [`ARC-088`](#arc-088), [`ARC-090`](#arc-090) (`OperatorBindingPort`, `AllowlistPort`), [`ARC-103`](#arc-103), [`ARC-104`](#arc-104), [`ARC-222`](#arc-222), [`ARC-223`](#arc-223) im BLF; [`ARC-005`](#arc-005), [`ARC-059`](#arc-059), [`ARC-073`](#arc-073), [`ARC-075`](#arc-075) bis [`ARC-080`](#arc-080), [`ARC-089`](#arc-089), [`ARC-090`](#arc-090) (`PrincipalBootstrapPort`), [`ARC-525`](#arc-525), [`ARC-091`](#arc-091) bis [`ARC-093`](#arc-093), [`ARC-095`](#arc-095), [`ARC-096`](#arc-096), [`ARC-109`](#arc-109) bis [`ARC-112`](#arc-112) in IAM-Modulen | Use Cases und Port-Verträge; kennt Domain und Driven Ports, keinen Adapter |
| Driving Ports | [`ARC-008`](#arc-008) Application: lokale API (`BusinessLogicRuntime`), Objekte und Relationen (`ObjectCommandPort`, `ObjectQueryPort`), `FrameworkLifecycle` ([`ARC-103`](#arc-103)), `MessageIntakePort` ([`ARC-104`](#arc-104)), `RuleCatalogPort`, `AllowlistPort` ([`ARC-090`](#arc-090)), `BackgroundWorkPort` ([SPEC-486](specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns)), `RecalculationJobPort` ([`ARC-003`](#arc-003)), `ProcessInstanceQueryPort` ([`ARC-004`](#arc-004)), `SchemaQueryPort` ([`ARC-001`](#arc-001)), `PolicyQueryPort` ([`ARC-084`](#arc-084)), `UndeterminedValuePort` ([`ARC-088`](#arc-088)), `OperatorBindingPort` ([`ARC-090`](#arc-090)), `ProcessStepPort` ([`ARC-004`](#arc-004)), `AuditQueryPort`, `AuditVerifier` und `AuditRetention` ([`ARC-056`](#arc-056)), `ReidentificationPort` und `PseudonymizationRunPort` ([`ARC-061`](#arc-061)), `IssuerRejectionPort` ([`ARC-056`](#arc-056)), `IssuerKeyRecordPort` ([`ARC-055`](#arc-055)), die Driving Ports der Provisionierungsbibliothek ([`ARC-223`](#arc-223)), Use-Case-Verträge von `open-iam-api` | Eintritt der Aufrufer; Eingaben tragen den Mandantenkontext ([`ARC-071`](#arc-071)), die Betreiber-Eingänge den Mandanten als Parameter oder keinen (Installation), `ProcessStepPort` den der Instanz, Mandantenverwaltung und Operationen der Installation ausgenommen ([SPEC-300](specification.md#spec-300--mandantenkontext-und-isolation) Nr. 3 f)); öffentlich und versioniert |
| Driven Ports | [`ARC-008`](#arc-008) Application, darunter [`ARC-049`](#arc-049) (im Port-Modul `open-iam-api` der IAM-Module, nicht im Kern), Audit-Port von [`ARC-056`](#arc-056), `UnitOfWork`, `ModuleUseStore`, die Speicher der Persistenz und `RecordStore` ([SPEC-441](specification.md#spec-441--persistenz-ports-sperren-und-zähler), [SPEC-446](specification.md#spec-446--datensätze-und-recordstore)), [`ARC-058`](#arc-058), Ports von [`ARC-061`](#arc-061), `MessagePublisher` ([`ARC-104`](#arc-104)), `SecretProvider` zu [`ARC-070`](#arc-070), `PolicyPort`, `PolicyDataSource`, `SystemRoleProvider`, `CursorKeyProvider`, `LookupKeyProvider`, `TenantRegistry`, `IdentitySource`, `DurableMarkArchive`, `DeletionLogArchive`, `RestrictionLogArchive`, `ProcessExecution` ([`ARC-004`](#arc-004)), `AuditKeyProvider` ([`ARC-056`](#arc-056)), `TargetConnector` ([`ARC-223`](#arc-223), im Port-Modul `blf-provisioning-api`) | Austritt zu Technik und Zielsystemen; gehören der Innenseite; öffentlich und versioniert; mandantengebundene Operationen geben den Mandanten mit ([SPEC-279](specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 1) |
| Driving Adapter | [`ARC-007`](#arc-007) (REST, Consumer, Worker), [`ARC-055`](#arc-055) (OIDC-Adapter), [`ARC-115`](#arc-115) (Nachweisprüfung), [`ARC-060`](#arc-060), [`ARC-081`](#arc-081), [`ARC-098`](#arc-098) und [`ARC-101`](#arc-101) (Worker), Consumer von [`ARC-105`](#arc-105) und [`ARC-106`](#arc-106), der Worker von `blf-process-temporal`, Integrationen [`ARC-107`](#arc-107) und [`ARC-108`](#arc-108) | Übersetzen einen Transport in den Aufruf eines Driving Ports und bestimmen dabei den Mandantenkontext; je Technik ein Adapter des Frameworks, den ein Anwender nach Bedarf einbindet; weitere schreibt er selbst |
| Driven Adapter | [`ARC-009`](#arc-009) (Persistenz für PostgreSQL, Outbox, Workflow Client, OTLP), `blf-process-temporal` (Hauptrolle), [`ARC-102`](#arc-102) (Ablage), [`ARC-105`](#arc-105) und [`ARC-106`](#arc-106) (Hauptrolle der Messaging-Adapter), [`ARC-064`](#arc-064) und [`ARC-072`](#arc-072) im Persistenzadapter, [`ARC-050`](#arc-050) bis [`ARC-054`](#arc-054), [`ARC-074`](#arc-074) und [`ARC-114`](#arc-114) (Connectoren), [`ARC-094`](#arc-094) (CSV), [`ARC-113`](#arc-113) (SuccessFactors) | Implementieren Driven Ports; ein Connector implementiert [`ARC-049`](#arc-049) für genau ein Ziel; je Technik ein Adapter des Frameworks, den ein Anwender nach Bedarf einbindet; weitere schreibt er selbst |
| Komposition (Sache der Anwendung) | [`ARC-010`](#arc-010) (Bootstrap), [`ARC-069`](#arc-069) (Referenzanwendung: bildet die Basiskomposition und die weitere Komposition) | Verdrahtet Adapter mit Ports; enthält keine Fachregel; dieselbe Engine in jeder Komposition; das Framework liefert die Bausteine und beschreibt in der Anwenderdokumentation, wie die Anwendung sie bildet, aber keine Komposition |
| Werkzeug des Frameworks außerhalb des Hexagons | Testkit (`blf-testing` für die Ports des Kerns, `open-iam-testing` für die der IAM-Module) mit den Vertragsfällen der Ports ([`ARC-034`](#arc-034)) | Kein Adapter und kein Teil des Hexagons; das Framework liefert es |
| Deklaration ohne Rolle im Hexagon | [`ARC-063`](#arc-063) | Typmodule: Daten ohne Logik, Eingabe der Typregistratur in der Initialisierung |
| Außenwelt | [`ARC-011`](#arc-011) bis [`ARC-017`](#arc-017), [`ARC-062`](#arc-062), [`ARC-070`](#arc-070), [`ARC-099`](#arc-099), [`ARC-100`](#arc-100) | Systeme hinter den Driven Adaptern bzw. Aufrufer vor den Driving Adaptern |
| Prüfung der Struktur | [`ARC-033`](#arc-033), [`ARC-034`](#arc-034), [`ARC-035`](#arc-035) | Modulgraph, Port-Contracts und Fitness Functions halten die Rollen und Richtungen |

Jede Komposition verdrahtet **dasselbe** Hexagon: Eine Anwendung hängt je nach Bedarf unterschiedliche Adapter an
dieselben Ports, die fachliche Engine ist dieselbe. Der Consumer eines Brokers ist ein Driving Adapter, der Producer
ein Driven Adapter; beim Temporal-Adapter (`blf-process-temporal`) ist die Ausführung Driven und der Worker Driving
Adapter. Liegt ein Adapter in
einem Modul mit einer anderen Hauptrolle, steht er dort in einem eigenen Paket der zweiten Rolle
([SPEC-279](specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2).

Kern und Anwendungsschicht teilen sich je in Port-Modul, Domain-Modell und Anwendungsfälle
([SPEC-279](specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2 e)): Die Ports beider Seiten deklarieren
`blf-api`, für die Provisionierungsbibliothek `blf-provisioning-api`, und `open-iam-api` (Verzeichnisse `blf/ports/`
und `iam/ports/`), die Domain-Modelle sind `blf-model` und
`open-iam-domain` (Verzeichnisse `blf/domain/` und `iam/domain/`); die übrigen Module beider Rollen setzen die
Anwendungsfälle um.

### Eigene Adapter

Ein Anwender kann zu jedem Driving Port und zu jedem Driven Port einen eigenen Adapter schreiben. Die Ports sind
öffentlich, dokumentiert und versioniert, und ihre Vertragsfälle liegen im Testkit vor; der Anwender weist die
Konformität seines Adapters damit nach, ohne ein internes Paket des Frameworks zu nutzen
([`LH-FA-21`](lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)). Ein eigener Adapter steht neben den
mitgelieferten, hängt wie sie nur von Ports ab und wird in der Komposition der Anwendung verdrahtet. Die Sicht führt
dazu keine Anforderung ein (Festlegung:
[`SPEC-299`](specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)); sie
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
| Driving Ports: lokale API und Use-Case-Verträge ([`ARC-008`](#arc-008)), darunter `FrameworkLifecycle` und `MessageIntakePort` | OIDC-Adapter [`ARC-055`](#arc-055) (`blf-security-oidc`), Nachweisprüfung [`ARC-115`](#arc-115) (`blf-security-proof`), Worker [`ARC-060`](#arc-060), [`ARC-081`](#arc-081), [`ARC-098`](#arc-098), [`ARC-101`](#arc-101), Integrationen [`ARC-107`](#arc-107) und [`ARC-108`](#arc-108) | Driving Adapter für einen weiteren Transport oder Aufrufer; er entscheidet selbst, woher er den Mandantenkontext nimmt, bindet einen nicht aus einem verifizierten Claim genommenen an die Authentisierung und jeden Aussteller an seine Mandanten | Vertragsfälle der Driving Ports, darunter die Abweisung bei fehlendem Kontext (außer `FrameworkLifecycle` und `MessageIntakePort`, die keinen nehmen) eines nicht ausgewiesenen Mandanten und eines Mandanten, für den der Aussteller nicht gilt |
| Driven Ports `UnitOfWork`, `ModuleUseStore`, Speicher der Persistenz und `RecordStore` ([SPEC-441](specification.md#spec-441--persistenz-ports-sperren-und-zähler), [SPEC-446](specification.md#spec-446--datensätze-und-recordstore)), `TenantRegistry`, `PolicyDataSource` | Persistenzadapter `blf-persistence-postgresql` ([`ARC-009`](#arc-009), mit [`ARC-064`](#arc-064)) bedient PostgreSQL | Adapter für ein anderes Datenbankprodukt; sein Schema leitet er selbst ab, das Framework legt es nicht fest ([`LH-FA-34`](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)); er erzwingt die Mandantengrenze wie [`ARC-072`](#arc-072) | Port-Contract-Fixtures der Persistenz ([`ARC-034`](#arc-034)), darunter die Isolations-Fixtures: Zugriff über die Mandantengrenze liefert nichts, ändert nichts und verrät nichts |
| Messaging-Port [`ARC-104`](#arc-104) | `blf-messaging-kafka` ([`ARC-105`](#arc-105)), `blf-messaging-nats` ([`ARC-106`](#arc-106)) | Adapter für einen anderen Broker nach demselben Vertrag | `MSG-CT` ([SPEC-429](specification.md#spec-429--messaging-port-vertrag-und-adapter) Nr. 11) |
| Driven Port Prozessausführung | `blf-process-temporal` ([`ARC-015`](#arc-015)) | Adapter für eine andere Workflow-Engine | Vertragsfälle des Prozess-Ports |
| Driven Port Observability ([`ARC-058`](#arc-058)) | OTLP-Adapter `blf-observability-otel` ([`ARC-012`](#arc-012)) | Adapter für ein anderes Telemetrieziel | Vertragsfälle des Observability-Ports |
| Provisionierungs-Port [`ARC-049`](#arc-049) | Connectoren [`ARC-050`](#arc-050) bis [`ARC-054`](#arc-054), [`ARC-074`](#arc-074) und [`ARC-114`](#arc-114) ([`ARC-017`](#arc-017)) | Connector für ein weiteres Zielsystem | Vertragsfälle des Provisionierungs-Ports |
| Driven Port `TargetReferences` ([`ARC-112`](#arc-112)) | LDAP-Connector [`ARC-052`](#arc-052) | Umsetzung für ein weiteres Ziel, dessen Objekte einander per Name oder Kennung nennen | Vertragsfälle des Ports ([SPEC-501](specification.md#spec-501--ldap-verweise-auf-ehemalige-konten-finden-und-entfernen)) |
| Ports `SecretProvider` ([`ARC-070`](#arc-070)), `PseudonymKeyProvider` ([`ARC-062`](#arc-062)), `PseudonymVault`, `LookupKeyProvider`, `CursorKeyProvider`, `SystemRoleProvider`, `AuditKeyProvider` | Der Tresor der Pseudonyme liegt im Persistenzadapter, je Mandant getrennt; für die übrigen führt die Modulmatrix kein Adapter-Artefakt; die Schlüsselverwaltung führt je Mandant eigene Schlüssel | Adapter zur Secret- bzw. Schlüsselverwaltung der Plattform und zur Zuteilung der Systemrolle | Vertragsfälle des jeweiligen Ports |
| Policy-Port ([`ARC-082`](#arc-082)) | Ausgelieferte Umsetzung `blf-policy` ([`ARC-083`](#arc-083)), Modul des Kerns, optional | Eigene Umsetzung, auch außerhalb des Prozesses; mit ihr sind die Berechtigungsabfragen ([`ARC-084`](#arc-084)) nicht angebunden | Fälle `POL-CT` ([SPEC-382](specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 8) |
| Port `IdentitySource` | `open-iam-source-csv` ([`ARC-094`](#arc-094)), `open-iam-source-successfactors` ([`ARC-113`](#arc-113)), je zu [`ARC-099`](#arc-099) | Adapter für eine andere führende Quelle | Port-Contract-Fixtures der Quelle |
| Ports `DurableMarkArchive`, `DeletionLogArchive` ([`ARC-097`](#arc-097)), `RestrictionLogArchive` ([`ARC-523`](#arc-523)), `DomainRestrictionArchive` | `blf-archive-postgresql` ([`ARC-102`](#arc-102)) | Adapter zu einem anderen Ablageort außerhalb der wiederherzustellenden Datenhaltung ([`ARC-100`](#arc-100)); er setzt die ersten drei Ports um und den vierten, sobald eine externe Fachdomäne ihn braucht | Port-Contract-Fixtures der umgesetzten Ports, darunter die Isolationsfälle |

## 3. Externe Abhängigkeiten

| ID        | System/Schnittstelle                         | Rolle                                                      | Substituierbarkeit                                       |
| --------- | -------------------------------------------- | ---------------------------------------------------------- | -------------------------------------------------------- |
| <a id="arc-011"></a>`ARC-011` | Kubernetes                                   | Deployment und Skalierung einer auf Services verteilten Anwendung | Nicht erforderlich: das Framework läuft in einer JVM ohne Kubernetes |
| <a id="arc-012"></a>`ARC-012` | OpenTelemetry Collector                      | OTLP-Empfänger für Telemetrie                              | Exportziele konfigurierbar                               |
| <a id="arc-013"></a>`ARC-013` | Relationale Persistenz                       | Transaktionale Objekt- und Outbox-Speicherung in gemeinsamen Tabellen aller Mandanten einer Installation; der mitgelieferte Adapter bedient PostgreSQL | Adapter austauschbar: ein anderes Datenbankprodukt bedient ein Adapter des Anwenders; Migration aufwendig |
| <a id="arc-014"></a>`ARC-014` | Messaging-Broker (mit Adapter: Apache Kafka oder NATS) | Asynchrone Eventverteilung, wenn ein Messaging-Adapter gebunden ist; Ziele und Speicher legt der Betreiber an, in der Regel mit mindestens drei Knoten ([SPEC-429](specification.md#spec-429--messaging-port-vertrag-und-adapter) Nr. 12); den Schreibzeitpunkt und den Stand der Zustellung, den der Adapter nicht anlegt, verantwortet der Betreiber | Hinter [`ARC-104`](#arc-104) austauschbar; ohne Messaging-Adapter persistente lokale Queue; kein Brokerzwang |
| <a id="arc-015"></a>`ARC-015` | Workflow Engine (Temporal)                   | Durable-Prozessausführung, angebunden über den Adapter `blf-process-temporal`; Einbindung optional | Ohne Prozess-Adapter: persistente lokale Prozessausführung des Frameworks |
| <a id="arc-016"></a>`ARC-016` | Identity Provider (OIDC)                     | Authentifizierung außerhalb des Frameworks, mit Anmeldung, Mehr-Faktor-Anmeldung und Single Sign-on beim Identity Provider; der Mandant kann aus einem Claim des Tokens kommen, das legt der Driving Adapter fest; welche Identität der Principal ist, bestimmt dagegen allein die Zuordnung des Frameworks ([`ARC-089`](#arc-089)) | Standardprotokoll                                        |
| <a id="arc-017"></a>`ARC-017` | Provisionierungs-Zielsysteme (Keycloak, SCIM-Dienste, LDAP-Verzeichnisse, Active Directory, Cloud-/Infrastruktur-Ziele, relationale Datenbanken, SAP SuccessFactors) | Provisionierungsziele eines Mandanten; das System ist nur Client; ein Mandant kann einen oder mehrere externe Identitätsbereiche eines Zielsystems verwenden | Je Ziel ein Connector, nach Zielfamilie gegliedert ([`ARC-050`](#arc-050) bis [`ARC-054`](#arc-054), [`ARC-074`](#arc-074), [`ARC-114`](#arc-114)); welche eingebunden werden, entscheidet die Anwendung |
| <a id="arc-062"></a>`ARC-062` | Schlüsselverwaltung außerhalb des Frameworks (KMS, HSM oder gleichwertige Verwahrung) | Verwahrt die Pseudonymisierungsschlüssel, je Mandant einen Schlüsselsatz (MAC, VAULT), und führt MAC, Siegelung und Öffnung aus; Schlüsselmaterial verlässt sie nicht. Sie nennt Bestand und Zustand der Schlüssel eines Mandanten und vernichtet sie beim Löschen des Mandanten, oder der Betreiber vernichtet und bestätigt. Auch die Schlüssel hinter `LookupKeyProvider` und `CursorKeyProvider` verantwortet der Betreiber ([SPEC-202](specification.md#spec-202--rollen-und-freigaben) Nr. 6) | Hinter den Ports austauschbar; ohne `PseudonymKeyProvider` keine Pseudonymisierung (fail-closed) |
| <a id="arc-070"></a>`ARC-070` | Secret-Verwaltung außerhalb des Frameworks (Secret-Manager der Plattform, Tresor des Betreibers oder gleichwertig) | Hält Zugangsdaten, private Schlüssel und Client-Zertifikate, die das Framework nur über eine Referenz bezieht, bei Zielen und Quellen aus der Bindung des Betreibers ([`ARC-090`](#arc-090); [SPEC-095](specification.md#spec-095--berechtigungs--und-mandantengrenzen) f)) | Hinter dem Port `SecretProvider` austauschbar; nennt eine Konfiguration eine Referenz und ist der Port nicht angebunden, scheitert die Initialisierung mit `PORT_NOT_CONFIGURED`, eine gescheiterte Auflösung baut keine Verbindung auf |
| <a id="arc-099"></a>`ARC-099` | Führende Quelle (CSV-Datei, SAP SuccessFactors oder anderes System eines Mandanten) | Liefert Datensätze zu Identitäten; die Daten sind unvertrauenswürdig | Hinter dem Port `IdentitySource`; ohne Quelle kein Lauf |
| <a id="arc-118"></a>`ARC-118` | Aussteller der Nachweise (CA, SPIFFE-Vertrauensdomäne, Proxy, Attestierungsinstanz) | Stellt Zertifikate, SVIDs, Assertionen und Attestierungen aus; das Framework vertraut allein den Ankern und Bündeln einer freigegebenen Fassung und lädt keine nach | Austauschbar je Eintrag der Vertrauenskonfiguration; außerhalb der Lieferung |
| <a id="arc-119"></a>`ARC-119` | Statusquellen (OCSP-Responder, CRL-Verteilpunkt) | Liefern den Widerrufsstatus von Zertifikaten; unvertrauenswürdig bis zur Prüfung von Signatur und Frische | Je Eintrag `CRL`, `OCSP` oder keiner; ohne Antwort bei Pflichtstatus keine Annahme |
| <a id="arc-100"></a>`ARC-100` | Ablageort außerhalb der wiederherzustellenden Datenhaltung (mit [`ARC-102`](#arc-102) eine eigene PostgreSQL-Datenbank) | Hält append-only Löschprotokoll, Einschränkungsprotokoll und dauerhafte Vermerke, unabhängig vom Backup; Trennung, Sicherung und Rollen verantwortet der Betreiber | Hinter `DeletionLogArchive`, `DurableMarkArchive`, `RestrictionLogArchive` und `DomainRestrictionArchive`; ist er bei der Initialisierung nicht lesbar, bedient die Instanz nichts; die Ablage ist nur ausdrücklich abschaltbar |

## Betriebsmodelle und Datenbesitz

| Merkmal               | Ohne Messaging-Adapter, ohne Prozess-Adapter (Installation ohne Broker) | Mit Messaging-Adapter, auf Services verteilt |
| --------------------- | ------------------------------------ | -------------------------------------------------------------------- |
| Nachweis              | Die Basiskomposition der Referenzanwendung bildet diese Bindung in jedem Release | Die weitere Komposition der Referenzanwendung bildet diese Bindung in jedem Release, mit Kubernetes-Testbereitstellung ([`LH-RB-01`](lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle)) |
| Framework             | JVM-Bibliothek in der Anwendung      | Dieselbe JVM-Bibliothek in den fachlichen Services der Anwendung     |
| Initialisierung       | Ausdrücklich je Prozess vor der ersten Operation ([`ARC-103`](#arc-103)) | Jeder Prozess initialisiert seine Komposition; ein nicht erreichbarer Broker oder eine nicht erreichbare Workflow-Engine lässt sie nicht scheitern |
| Driving               | In-Process-API; REST nach Wahl       | REST/gRPC/Consumer als Driving Adapter                               |
| Driven                | Lokale UnitOfWork, persistente Queue, Prozessausführung des Frameworks | Transaktionale Outbox, Broker (Messaging-Adapter), Worker, auf Wunsch Workflow-Engine (Prozess-Adapter) |
| Schema/Regeln         | Aus den Typmodulen abgeleiteter, gepinnter lokaler Snapshot | Identischer gepinnter Snapshot pro Auswertung (gleiche Versionskennung bei gleichem Typmodul) |
| Anlage der Recalculation-Aufträge | Im selben Commit wie die Mutation | Durch den Calculation-Consumer aus den Ereignissen `ObjectChanged.v2` und `RelationChanged.v2`, dedupliziert ([SPEC-026](specification.md#spec-026--unitofwork-und-outbox)); kann ein Ereignis nicht mehr wirken, aus den offenen Urhebern |
| Zustellung der Ereignisse | Nach dem Commit im Prozess an angemeldete Verbraucher und wartende Instanzen, nicht in einer Installation mit Broker ([SPEC-492](specification.md#spec-492--zustellung-ohne-messaging-adapter)) | Über den Broker an die Verbraucherrollen, an ausdrücklich erklärte Verbraucher der Komposition und an Verbraucher außerhalb des Frameworks ([SPEC-429](specification.md#spec-429--messaging-port-vertrag-und-adapter)) |
| Policy und Urheber | `blf-policy` im Prozess; Aufträge führen ihre Urheber ([`ARC-086`](#arc-086)) | Dieselbe Umsetzung in jedem Service, aus derselben Datenhaltung ohne verzögerte Kopie; veröffentlichte Ereignisse tragen die Urheber nicht, die Zeile der Outbox führt sie ([SPEC-382](specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 6, [SPEC-402](specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 1) |
| Mandanten             | Mehrere Mandanten in einer Installation, gemeinsame Tabellen mit `tenant_id`, Mandantenkontext in jedem Aufruf ([`ARC-071`](#arc-071), [`ARC-072`](#arc-072)) | Dieselbe gemeinsame Datenbank für alle Mandanten; der Mandantenkontext reist mit Auftrag und Ereignis zu den Services |
| Konsistenz            | Lokale ACID-Transaktion je Installation: Mutation, Audit-Append ([`ARC-056`](#arc-056)) in der Kette des Mandanten, Outbox und Auftragsanlage | Dieselbe Transaktion der gemeinsamen Datenbank der Installation für Mutation, Audit-Append in der Kette des Mandanten, Outbox und Auftragsanlage, auch bei aufgeteilten Services ([SPEC-122](specification.md#spec-122--logische-komponenten), [SPEC-222](specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel)); zwischen Services und zum Broker eventual consistency |
| Ablage                | Dieselbe Pflicht in beiden Bindungen, außer ausdrücklich abgeschaltet ([`ARC-097`](#arc-097)) | Alle Instanzen führen dieselbe Einstellung; mehrere dürfen denselben Eintrag schreiben |
| Deployment            | Eine JVM ohne Kubernetes             | Deployments der Services, etwa auf Kubernetes                        |
| Fachliche Konformität | [`ARC-022`](#arc-022)                            | [`ARC-022`](#arc-022)                                                            |

Die Spalten beschreiben, was die gebundenen Adapter bewirken, und keine Produktvarianten des Frameworks: Eine Anwendung
bindet Adapter nach Bedarf, die fachliche Semantik bleibt dieselbe.

**Kein Verteilen fachlicher Entscheidungen:** Prozess- und Connector-Adapter setzen ausschließlich zentral entschiedene
Effekte um. [`ARC-023`](#arc-023) erklärt Entscheidungen anhand derselben Regelversion; keine zweite Rule Engine.

## 4. Sequenz-Diagramme

### Use-Case: LH-FA-02 — Objekt aktualisieren
```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant C as Client
  participant D as Driving REST Adapter
  participant U as ARC-002 Object-Komponente (ObjectCommandPort)
  participant T as UnitOfWork Driven Port
  participant Y as ARC-082 Autorisierungsschritt
  participant S as Persistenz-Ports
  participant A as ARC-056 Audit
  rect rgb(241,245,255)
    C->>D: PATCH /v1/objects/{id} + If-Match + commandId
    D->>U: update(Mandantenkontext, command)
    Note over U: ohne Mandantenkontext Abweisung vor jedem Zugriff
    Note over U,Y: Folgt die Sperrart aus aktiven Ständen, zuvor Mandant ohne Sperre prüfen
    U->>T: execute(Mandant)
    U->>S: Rechtezähler sperren
    U->>Y: Mandant, Identität des Principals
    U->>S: Aufzeichnung der commandId suchen
    alt Wiederholung
      U->>Y: dieselben Fragen erneut
      U->>T: zurückrollen
      U-->>D: früheres Ergebnis oder Abweisung, keine Wirkung
    else neuer Aufruf
      U->>Y: authorize(Fragen des Commands)
      alt abgewiesen
        U->>T: zurückrollen
        U->>A: Ereignis in eigener Transaktion, wo verlangt
        U-->>D: Fehlercode
      else berechtigt
        U->>S: Objekt sperren und laden, Version vergleichen
        U->>U: Schema, Wächter, Regeln, Prüfung auf eigene Vorteile
        U->>S: Objekt, Outbox mit Urhebern, Aufträge, commandId
        U->>A: Audit als letzter Schritt
        T-->>U: Commit
        U-->>D: neue Version
        D-->>C: 200
      end
    end
  end
```

Der Mandantenkontext wird vor jedem Zugriff geprüft; ein Objekt eines anderen Mandanten verhält sich beim Laden wie
nicht vorhanden. Die Berechtigung wird vor der Versionsprüfung entschieden; ein nicht Berechtigter erhält nie einen
Versionskonflikt ([SPEC-009](specification.md#4-fehler-codes-und-logging-felder),
[SPEC-126](specification.md#spec-126--zugriffsentscheidung-und-geschützte-attribute)). Die Identität folgt aus der
Zuordnung ([SPEC-346](specification.md#spec-346--zuordnung-der-principals) Nr. 3), Wächter und Prüfung auf Vorteile
laufen vor dem Commit
([SPEC-366](specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze) Nr. 1, [SPEC-386](specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute), [SPEC-404](specification.md#spec-404--eigene-vorteile-durch-konten-und-zuordnungen-in-zielen)). Der Anwendungsfall führt die Transaktion; der Adapter hinter `UnitOfWork` entscheidet nichts ([SPEC-440](specification.md#spec-440--objekt--und-relationsports), [SPEC-441](specification.md#spec-441--persistenz-ports-sperren-und-zähler)). Objekt, Outbox, Aufträge und Audit entstehen in einer Transaktion ([SPEC-026](specification.md#spec-026--unitofwork-und-outbox)). Wiederholung und Abweisung: [SPEC-443](specification.md#spec-443--idempotenz-über-commandid), [SPEC-442](specification.md#spec-442--audit-einer-abweisung).

### Use-Case: LH-FA-03 — Berechnung (mit Messaging-Adapter: Auftrag aus dem Ereignis)
```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant E as Consumer des Messaging-Adapters
  participant Q as Calculation Use Case (hinter MessageIntakePort)
  participant J as Job Repository
  participant O as ARC-002 Object-Komponente (Vertrag ObjectWriter)
  rect rgb(241,245,255)
    E->>Q: ObjectChanged.v2 oder RelationChanged.v2 (mit Mandantenkennung)
    Q->>Q: Mandantenkontext aus dem Ereignis setzen, Urheber aus der Zeile der Outbox lesen, Prüfwert vergleichen
    Q->>J: enqueue deduplicated job (des Mandanten)
    Q-->>E: ACKNOWLEDGE nach dem Commit, sonst RETRY
    Q->>J: claim due job
    Q->>Q: evaluate bounded DSL
    Q->>O: versioned update command
    Q->>J: mark completed / retry
  end
```

Ohne Messaging-Adapter entsteht der Auftrag im Commit der Mutation (nächste Sequenz); die Festlegung steht in
[SPEC-026](specification.md#spec-026--unitofwork-und-outbox). Ein Auftrag gehört dem Mandanten des Ereignisses und läuft
nur in dessen Kontext. Er führt die Urheber ([`ARC-086`](#arc-086)); beim Zurückschreiben prüft [`ARC-085`](#arc-085),
und wirkt der Wert zu Gunsten eines Urhebers, bleibt er unbestimmt ([`ARC-088`](#arc-088)). Nach der Aktivierung eines
Regelpakets mit neuen Regeln legt ein Aktivierungsauftrag die Aufgaben ohne Ereignis an
([SPEC-402](specification.md#spec-402--urheber-erzeuger-causes-und-träger),
[LH-FA-03](lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)).

Ein Ereignis trägt weder Attributwerte noch Urheber; die Verarbeitung liest die Urheber aus der Zeile der Outbox des
Mandanten und weist eine Nachricht ab, deren Typ, Mandant, Ereigniskennung oder Inhalt nicht zum Prüfwert der Zeile
passt. Von einer versandten Zeile bleiben nur Mandant, Ereigniskennung, Zeitpunkt des Entstehens, Urheber,
Versandzeitpunkt und Prüfwert bis zum Ende der Aufbewahrungsfrist; dann entfernt ein Worker des Kerns
([`ARC-101`](#arc-101)) die Zeile, und ein später zugestelltes Ereignis wird ohne Wirkung abgewiesen
([SPEC-402](specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 3;
[`LH-FA-04`](lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)). Die Neuberechnung unterbleibt dadurch nicht:
Der Worker legt ihre Aufgaben aus den offenen Urhebern an, die die Mutation festgehalten hat
([`LH-FA-03.a`](specification.md#lh-fa-03a--recalculation) Nr. 5).

### [ARC-003](#arc-003) — Zustandsmaschine des Neuberechnungsauftrags

Ein Auftrag der Neuberechnung ([`ARC-003`](#arc-003)) trägt genau einen Zustand aus `PENDING`, `IN_PROGRESS`,
`COMPLETED`, `QUARANTINED` und `DISCARDED`; ein Auftrag entsteht allein in `PENDING`
([SPEC-004](specification.md#spec-004--recalculation-job) k)). Übergänge, Lease, Backoff und Wiederaufnahme legt
[SPEC-004](specification.md#spec-004--recalculation-job) fest.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> PENDING : Anlage
    PENDING --> IN_PROGRESS : Worker übernimmt den fälligen Auftrag mit Lease
    IN_PROGRESS --> COMPLETED : Werte zurückgeschrieben
    IN_PROGRESS --> PENDING : Fehler mit Backoff, oder Lease nach Worker-Absturz abgelaufen
    PENDING --> QUARANTINED : MAX_RECALC_ATTEMPTS erreicht
    IN_PROGRESS --> QUARANTINED : MAX_RECALC_ATTEMPTS erreicht
    QUARANTINED --> PENDING : ResumeRecalculationJob, auditiert
    QUARANTINED --> DISCARDED : DiscardRecalculationJob, auditiert
  }
```

Die Übernahme erhöht `leaseVersion` und `attempts`; `attempts` wird vor der Verarbeitung festgeschrieben, sodass auch
ein Absturz oder ein Lease-Ablauf einen Versuch zählt ([SPEC-004](specification.md#spec-004--recalculation-job) b)).
`COMPLETED` setzt eine eigene Transaktion je Auftrag per Compare-and-Set auf die `leaseVersion` der Übernahme
([SPEC-004](specification.md#spec-004--recalculation-job) j), [SPEC-213](specification.md#3-defaults-und-konstanten)).
Die Wiederaufnahme aus `QUARANTINED` verlangt die Berechtigung `recalculation.resume` zusätzlich zu `object.read`,
wird als `RECALCULATION_DECISION` auditiert und setzt den Versuchszähler zurück; der Driving Port
`RecalculationJobPort` führt sie aus
([SPEC-004](specification.md#spec-004--recalculation-job) f),
[SPEC-489](specification.md#spec-489--port-der-neuberechnungsaufträge)). Das Verwerfen aus `QUARANTINED` verlangt
dieselbe Berechtigung und ist ebenfalls eine auditierte `RECALCULATION_DECISION`; `DISCARDED` ist endgültig. Der Wert
der berechneten Attribute des Auftrags ist danach unbestimmt, soweit er noch aus dem verworfenen Stand stammt (was ein
Auftrag mit gleicher Ursache und nicht älterer Version der Ursache schon geschrieben hat, bleibt), bis die nächste
Berechnung ihn schreibt oder eine berechtigte Person ihn bestätigt
([SPEC-004](specification.md#spec-004--recalculation-job) l),
[SPEC-386](specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 9). Verwerfen und
Audit-Ereignis gelingen gemeinsam oder gar nicht.
`POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED` erhöhen `attempts` nicht
([SPEC-004](specification.md#spec-004--recalculation-job) h)).

### Use-Case: LH-FA-09 / LH-FA-10 — Betrieb in einer JVM
```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant H as Anwendung (Framework eingebettet)
  participant D as ObjectCommandPort
  participant U as ARC-002 Object-Komponente
  participant Y as ARC-082 Autorisierungsschritt
  participant E as Business Logic Engine
  participant T as UnitOfWork Driven Port
  participant S as Persistenz-Ports
  participant Q as Persistente lokale Queue
  rect rgb(241,245,255)
    Note over H,Q: nach der Initialisierung (ARC-103), davor NOT_INITIALIZED
    H->>D: update(Mandantenkontext, command mit commandId und expectedVersion)
    D->>U: update
    U->>T: execute(Mandant)
    U->>Y: Mandant und Identität prüfen, dann authorize
    U->>S: laden, expectedVersion prüfen (nach der Berechtigung)
    U->>E: validate and decide
    E-->>U: decision + effects
    U->>S: Objekt, Outbox, Auftrag der Neuberechnung mit Urhebern, Audit zuletzt
    T-->>U: committed (ein lokaler Commit)
    U-->>H: version + decision reference
    Q-->>U: later: recalculate via same engine
  end
```

Mutation, Outbox, Auftrag der Neuberechnung und Audit entstehen in einem lokalen Commit
([SPEC-026](specification.md#spec-026--unitofwork-und-outbox)).

### Use-Case: LH-FA-10 — Zustellung ohne Messaging-Adapter
```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant O as ARC-002 Object-Komponente
  participant D as ARC-013 Datenhaltung (Outbox)
  participant R as ARC-057 Outbox-Relay (Worker ARC-101)
  participant P as ARC-004 wartende Instanzen
  participant C as Verbraucher der Komposition (LocalEventConsumer)
  rect rgb(241,245,255)
    O->>D: im Commit der Mutation: Zeile der Outbox, Aufträge der Neuberechnung, neue Instanzen
    Note over R,D: nach dem Commit, nach der Initialisierung und nach dem Backoff eines Versuchs
    alt Datensatz der Installation mit Broker besteht (blf_installation_messaging)
      Note over R,D: EVENT_PROCESSING und EVENT_DELIVERY ohne Wirkung, die Zeilen bleiben für den Broker
    else Installation ohne Broker
      par EVENT_PROCESSING für wartende Instanzen
        R->>D: Zeilen ohne handledAt und sentAt lesen
        R->>P: Zeile verarbeiten
        P->>D: handledAt setzen, dieselbe Transaktion
      and EVENT_DELIVERY für Verbraucher
        R->>D: Zeilen ohne sentAt gruppenweise lesen
        R->>C: receive an jeden Verbraucher des Typs
        alt ACKNOWLEDGE
          C-->>R: ACKNOWLEDGE
        else RETRY, Ausnahme oder Abbruch
          C-->>R: RETRY
          Note over R,C: Zähler und WARN-Eintrag, erneut mit Backoff, ohne Höchstzahl
        end
      end
      R->>D: sentAt setzen und Inhalt entfernen, wenn handledAt gesetzt und alle Verbraucher quittiert haben
    end
  end
```

Ohne Messaging-Adapter stellt [`ARC-057`](#arc-057) die Ereignisse nach dem Commit im Prozess zu, in zwei voneinander
unabhängigen Teilen ([SPEC-492](specification.md#spec-492--zustellung-ohne-messaging-adapter) Nr. 3). Aufträge der
Neuberechnung und neue Instanzen entstehen weiter im Commit der Mutation
([SPEC-026](specification.md#spec-026--unitofwork-und-outbox), [SPEC-454](specification.md#spec-454--prozess-port) Nr.
7). `EVENT_PROCESSING` verarbeitet jede Zeile ohne `handledAt` und `sentAt` für die wartenden Instanzen;
`EVENT_DELIVERY` stellt jede Zeile ohne `sentAt` jedem Verbraucher ihres Typs zu. `sentAt` entsteht, und der Inhalt
entfällt, erst wenn `handledAt` gesetzt ist und jeder Verbraucher des Typs `ACKNOWLEDGE` geliefert hat; ohne Verbraucher
des Typs genügt `handledAt`. Zugestellt wird mindestens einmal und ohne zugesagte Reihenfolge; bei `RETRY`, einer
Ausnahme und einem Abbruch wiederholt der Worker mit dem Backoff nach
[SPEC-166](specification.md#3-defaults-und-konstanten) ohne Höchstzahl, und nichts wird verworfen. Eine dauerhaft
scheiternde Zustellung hält höchstens spätere an denselben Verbraucher auf, weder andere Verbraucher noch die wartenden
Instanzen. Jeder gescheiterte Zustellversuch zählt in `blf.events.delivery.failed`, jede gescheiterte Verarbeitung
für die wartenden Instanzen in `blf.events.processing.failed`; beide erzeugen einen Logeintrag der Stufe `WARN`
([SPEC-492](specification.md#spec-492--zustellung-ohne-messaging-adapter) Nr. 3 e)).

Nutzt die Installation einen Broker, hält sie das fest: Beide Arbeiten sind dann ohne Wirkung, bis der Betreiber sie
ausdrücklich wieder auf die Zustellung im Prozess stellt
([SPEC-492](specification.md#spec-492--zustellung-ohne-messaging-adapter) Nr. 7 e)); von selbst kehrt sie nie zurück.
Das Merkmal legt die Initialisierung eines Prozesses mit Messaging-Adapter an, mit Restore-Angabe vor dem Anwenden der
Ablage, sonst als letzten Schritt ([SPEC-428](specification.md#spec-428--initialisierung-und-abschalten) Nr. 3 d) und
h)); so stellt kein Prozess ohne Adapter eine Zeile im Prozess zu, die dieses Anwenden erzeugt. Scheitert oder bricht
die Initialisierung danach ab, nimmt sie das Merkmal zurück, das sie angelegt hat. Geben Restore und Rückkehr dieselbe
Anfrage, wirkt die Rückkehr nach den Schritten des Restores.
Mit Messaging-Adapter läuft ein angemeldeter Verbraucher allein, wenn die Komposition ihn bei der Initialisierung
ausdrücklich erklärt; er empfängt dann über die Rolle `consumer` nach der Bestätigung des Brokers, ohne dass der
Versand von ihm abhängt ([SPEC-492](specification.md#spec-492--zustellung-ohne-messaging-adapter) Nr. 8).
Beide Teile sind Hintergrundarbeit über `BackgroundWorkPort`
([SPEC-492](specification.md#spec-492--zustellung-ohne-messaging-adapter) Nr. 6,
[SPEC-486](specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns)).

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
  participant C as Connector ARC-050 bis ARC-054, ARC-074, ARC-114
  participant T as Zielsystem ARC-017
  rect rgb(241,245,255)
    W->>W: Auftrag aus Outbox übernehmen (nach Commit), Mandantenkontext des Auftrags setzen
    W->>P: readState (Vorab-Abgleich vor jeder anlegenden Operation)
    P->>C: readState
    C->>T: Lesen über Abgleichsmerkmal
    W->>P: apply(command, stabile Command-ID)
    P->>C: apply
    C->>W: lockShared (nur gemeinsames Zielobjekt)
    C->>T: Entzüge, danach übrige Operationen
    W->>P: readState (Verifikation)
    P->>C: readState
    C->>T: Lesen
    C->>C: Istzustand mit Sollzustand der Abbildung vergleichen
    C-->>W: Ergebnis (Übereinstimmung, Abweichung oder Fehlerklasse)
    alt Istzustand = Sollzustand, keine nötige Auflösung offen
      W->>W: VERIFIED
    else Ausgang unbekannt oder Abweichung
      W->>W: RECONCILING
    else temporärer Fehler oder nötige Auflösung offen, Zielwirkung allein ausgeführter Entzüge
      W->>W: RETRYABLE
    else dauerhafter Fehler oder erschöpfte Versuche
      W->>W: QUARANTINED
    end
  end
```

Das Zielsystem gehört zum Mandanten des Auftrags; Ziele und Abbildungen eines anderen Mandanten sind nicht erreichbar.
Entzüge laufen vor den übrigen Änderungen und hängen nicht an deren Gelingen; Änderungen an einem Zielobjekt, das
Aufträge verschiedener Paare ändern, ordnet eine Sperre in der gemeinsamen Datenhaltung der Installation, auch über
Prozesse und Mandanten hinweg ([SPEC-137](specification.md#spec-137--gemeinsamer-connector-vertrag) Nr. 11 und Nr. 12).
Zustände und Übergänge:
[SPEC-119](specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 3; Fehlerklassen
und Ursachencodes: [SPEC-139](specification.md#spec-139--fehlerklassen-und-ursachencodes-der-connectoren). Die manuelle
Entscheidung über einen quarantänierten Auftrag (Wiederaufnahme oder Verwerfen) und das Neustellen eines verworfenen
entscheidet die Policy-Komponente [`ARC-006`](#arc-006); sie wird als Audit-Ereignis erfasst
([SPEC-119](specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 3,
[SPEC-123](specification.md#spec-123--audit-ereignis)). Eine Identität wird erst gelöscht, wenn je Ziel der jüngste
Auftrag verifiziert und das Konto deaktiviert ist, sonst bei entferntem Ziel oder einem Ziel, in dem belegt nie ein
verwaltetes Konto bestand, nach einer auditierten Freigabe
([SPEC-125](specification.md#spec-125--relationen-und-löschen) i),
[SPEC-483](specification.md#spec-483--port-der-provisionierungsaufträge) Nr. 9 und Nr. 10). Vor jedem Verbindungsaufbau
prüft das Framework die Bindung des Betreibers ([`ARC-090`](#arc-090),
[SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber)). Ein gefundenes, nicht
verwaltetes Objekt übernimmt ein Auftrag nur nach den Regeln von [`ARC-095`](#arc-095); vor dem ersten anlegenden Aufruf
hält er den Eigentumsnachweis fest
([SPEC-365](specification.md#spec-365--erstübernahme-und-schutz-des-abgleichsmerkmals)).

### Use-Case: LH-FA-05 — Drift-Prüfung und Drift-Policy

Die Drift-Prüfung führt die Provisioning-Komponente ([`ARC-005`](#arc-005)) als Arbeit `DRIFT_CHECK` des Workers von
`open-iam-provisioning` aus ([`ARC-008`](#arc-008),
[SPEC-531](specification.md#spec-531--driving-port-der-hintergrundarbeit-der-iam-module)). Sie liest den Zielbestand
und weist je nach `DRIFT_POLICY` ([SPEC-182](specification.md#3-defaults-und-konstanten)) einen Auftrag an oder
meldet nur:

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant W as ARC-098 Worker von open-iam-provisioning
  participant V as ARC-005 Provisioning-Komponente
  participant P as ARC-049 Provisionierungs-Port und Connector
  participant T as ARC-017 Zielsystem
  participant U as ARC-056 Audit-Komponente
  rect rgb(241,245,255)
    W->>V: IamBackgroundWorkPort runDue DRIFT_CHECK, fällige Prüfung eines Ziels mit seiner Abbildung
    V->>P: readState je Paar mit verifiziertem Auftrag
    V->>P: listAccounts ohne serviceMatchValues und serviceExternalIds, Vollinventar
    P->>T: Lesen
    Note over V,T: Zielobjekte ohne Konto und ohne Auftrag, etwa fremde Gruppen, bleiben ungelesen
    alt Lesen einer Seite scheitert
      Note over V,T: eine Teilmenge gilt nie als Istzustand, für kein Paar ein Auftrag oder Ereignis, kein Fehlercode
    else Lesen vollständig
      V->>V: Istzustand mit Sollzustand vergleichen
      opt Konten oder Zuordnungen außerhalb der Abbildung, bei jeder DRIFT_POLICY
        V->>U: DRIFT_REPORTED, Zielobjekte bleiben unverändert
      end
      opt Abweichung bei einem verwalteten Zielobjekt
        alt DRIFT_POLICY RECONCILE_MANAGED
          Note over V,U: eine Transaktion
          V->>V: neuer Auftrag in PENDING mit neuer Command-ID
          V->>U: DRIFT_DETECTED je Abweichung mit dem neuen Auftrag
          Note over V,T: die Bearbeitung liest den Istzustand und führt ihn über RECONCILING mit apply zurück
        else DRIFT_POLICY REPORT_ONLY
          V->>U: DRIFT_DETECTED je Abweichung mit der Abbildung, kein Auftrag
        end
      end
    end
  end
```

`DRIFT_CHECK` wird je Ziel und Abbildung im Abstand `DRIFT_CHECK_INTERVAL` fällig
([SPEC-183](specification.md#3-defaults-und-konstanten)); ein Aufruf prüft für einen Mandanten ein Ziel mit seiner
Abbildung, im Systemkontext und ohne Frage an die Policy
([SPEC-531](specification.md#spec-531--driving-port-der-hintergrundarbeit-der-iam-module) Nr. 1 und Nr. 2). Ein
Ziel ohne freigegebene Abbildung hat keine Drift-Prüfung
([SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme) Nr. 1). Die Prüfung
liest je Paar mit verifiziertem Auftrag `readState` und den übrigen Bestand über `listAccounts`; das ist das
Vollinventar des Zielbestands im Geltungsbereich der Abbildung, und eine Teilmenge gilt nie als Istzustand
([SPEC-450](specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) Nr. 8,
[SPEC-140](specification.md#spec-140--paginierung-des-zielbestands) c)). Verglichen werden nur die Attribute der
Abbildung ([SPEC-138](specification.md#spec-138--externe-kennung-abgleichsmerkmal-vorab-abgleich-und-verifikation)
Nr. 7).

Ein Konto oder eine Zuordnung außerhalb der Abbildung ändert die Prüfung in keiner Ausprägung; sie meldet es als
`DRIFT_REPORTED` mit `finding` `OUTSIDE_MAPPING` und der Zahl der Konten und Zuordnungen, `objectRef` ist die
abgeglichene Abbildung. Ein Zielobjekt, das weder ein Konto ist noch ein Auftrag führt, etwa eine fremde Gruppe als
Objekt, liest die Prüfung nicht und meldet es nicht
([SPEC-138](specification.md#spec-138--externe-kennung-abgleichsmerkmal-vorab-abgleich-und-verifikation) Nr. 6,
[SPEC-123](specification.md#spec-123--audit-ereignis) g)). Scheitert das Lesen des Vollinventars, entsteht für kein Paar
ein Auftrag oder Ereignis; der Aufruf von `DRIFT_CHECK` endet ohne Fehlercode und zählt die Prüfung nicht in
`processed`; ob und wann sie erneut liest und wie der Fehler im Betrieb sichtbar wird, legt die Spezifikation nicht fest
([SPEC-450](specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) Nr. 8). Bei
`RECONCILE_MANAGED`, der Voreinstellung, entsteht für ein verwaltetes Zielobjekt mit Abweichung ein neuer Auftrag in
`PENDING` mit neuer Command-ID und, in derselben Transaktion, je Abweichung (Befund je Objekt und Attribut bzw.
Zuordnung) ein `DRIFT_DETECTED` mit `objectRef` auf diesen Auftrag; `actor` ist wie bei jedem Ereignis der
Provisionierung ohne Entscheidung der Systemkontext. Seine Bearbeitung liest den Istzustand und führt ihn bei
abweichendem Istzustand über `RECONCILING` mit einem `apply` auf den Sollzustand zurück, die Zustände zeigt
[`ARC-043`](#arc-043). Bei `REPORT_ONLY` bleibt es bei der Auditierung: `DRIFT_DETECTED` ohne Auftrag, mit der Abbildung
als `objectRef` und ohne `drift` ([SPEC-182](specification.md#3-defaults-und-konstanten),
[SPEC-119](specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 3). Daneben
meldet die Prüfung ein verwaltetes Konto mit Verwaltungsrechten bei jeder Ausprägung als `DRIFT_REPORTED` und ein
verschwundenes verwaltetes Konto als `DRIFT_REPORTED`; welche weiteren Ereignisse und Aufträge je Sollzustand und
Ausprägung neben ihnen entstehen, legt die Tabelle in
[SPEC-450](specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) Nr. 8 fest (dazu Nr. 2 f)
und g)).

Spezifikation zum Diagramm:
[SPEC-182](specification.md#3-defaults-und-konstanten),
[SPEC-183](specification.md#3-defaults-und-konstanten),
[SPEC-531](specification.md#spec-531--driving-port-der-hintergrundarbeit-der-iam-module),
[SPEC-119](specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen),
[SPEC-138](specification.md#spec-138--externe-kennung-abgleichsmerkmal-vorab-abgleich-und-verifikation),
[SPEC-450](specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen),
[SPEC-123](specification.md#spec-123--audit-ereignis).

### Use-Case: LH-FA-05 — Entscheidung über einen quarantänierten Auftrag

Die manuelle Entscheidung über einen Provisionierungsauftrag läuft über den Driving Port `ProvisioningOrderPort` der
Provisioning-Komponente ([`ARC-005`](#arc-005),
[SPEC-483](specification.md#spec-483--port-der-provisionierungsaufträge)); die Policy-Komponente
([`ARC-006`](#arc-006)) entscheidet nach Deny-by-default. Wiederaufnahme, Verwerfen und Neustellen gehen über
`decide`, die Sammel-Wiederaufnahme über `resumeTarget`:

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant C as Aufrufer (Principal)
  participant V as ARC-005 Provisioning-Komponente
  participant Y as ARC-006 Policy-Komponente
  participant I as ARC-089 Principal-Zuordnung (PrincipalIdentity)
  participant U as ARC-056 Audit-Komponente
  rect rgb(241,245,255)
    C->>V: decide mit RESUME, DISCARD oder RENEW, expectedVersion, commandId
    V->>Y: provisioning.order.decide je Auftrag
    alt ohne ausdrückliche Berechtigung
      V->>U: PROVISIONING_DECISION mit REJECTED, bei vorhandenem Auftrag
      V-->>C: ACCESS_DENIED, Auftrag unverändert
    else berechtigt
      V->>V: erwartete Version, danach Zustand prüfen
      alt Version oder Zustand passt nicht
        V-->>C: OBJECT_VERSION_CONFLICT oder PROVISIONING_ORDER_STATE_INVALID, ohne Audit-Ereignis
      else Version und Zustand passen
        opt Identitätsverwaltung eingebunden
          V->>I: Bedingung entscheidender Handlungen des Principals
          V->>I: Auftrag betrifft die eigene Person
        end
        alt Bedingung verfehlt, eigene Person oder bei RESUME unzulässiger Auftrag
          V->>U: PROVISIONING_DECISION mit REJECTED
          V-->>C: Fehlercode der Abweisung, Auftrag unverändert
        else RESUME
          Note over V,U: eine Transaktion
          V->>V: beide Zähler zurücksetzen, QUARANTINED nach RECONCILING
          V->>U: PROVISIONING_DECISION mit RESUMED
          Note over V: zuerst wird der Istzustand gelesen
        else DISCARD
          Note over V,U: eine Transaktion
          V->>V: QUARANTINED nach DISCARDED, danach kein Zielaufruf
          V->>U: PROVISIONING_DECISION mit DISCARDED
        else RENEW
          Note over V,U: eine Transaktion
          V->>V: desiredVersion plus 1, neuer Auftrag in PENDING, der verworfene bleibt DISCARDED
          V->>U: PROVISIONING_DECISION mit RESUMED und reasonCode RENEWED zum verworfenen Auftrag
        end
      end
    end
  end
  rect rgb(241,245,255)
    C->>V: resumeTarget mit targetId und commandId
    V->>Y: provisioning.order.decide als ANY_OF_TYPE für einen Quelltyp einer Abbildung des Ziels
    alt ohne diese Berechtigung
      V-->>C: ACCESS_DENIED
    else berechtigt
      V->>V: Aufträge des Ziels in QUARANTINED mit RETRIES_EXHAUSTED oder TRANSPORT_NOT_SECURED
      loop je Auftrag
        V->>Y: provisioning.order.decide für diesen Auftrag
        opt Identitätsverwaltung eingebunden
          V->>I: Bedingung des Principals, eigene Person
        end
        alt aufgenommen
          V->>V: beide Zähler zurücksetzen, QUARANTINED nach RECONCILING
          V->>U: PROVISIONING_DECISION mit RESUMED
        else nicht berechtigt, Bedingung verfehlt, eigene Person oder überholter Auftrag
          V->>U: PROVISIONING_DECISION mit REJECTED, der Auftrag bleibt QUARANTINED
        end
      end
      alt für keinen Auftrag berechtigt
        V-->>C: ACCESS_DENIED
      else Bedingung des Principals nach der Berechtigung verfehlt
        V-->>C: IDENTITY_CONTEXT_MISSING oder ACCESS_DENIED ohne ResumeResult
      else alle Aufträge zur eigenen Person
        V-->>C: FOUR_EYES_VIOLATION
      else
        V-->>C: ResumeResult mit RESUMED oder REJECTED je lesbarem Auftrag
      end
    end
  end
```

`decide` prüft in dieser Reihenfolge die Berechtigung `provisioning.order.decide` (`ACCESS_DENIED`, bei einem
vorhandenen Auftrag als `PROVISIONING_DECISION` mit `REJECTED` erfasst), die erwartete Version
(`OBJECT_VERSION_CONFLICT`) und den Zustand (`PROVISIONING_ORDER_STATE_INVALID`): `QUARANTINED` bei `RESUME` und
`DISCARD`, bei `RENEW` ein verworfener Auftrag, der der jüngste seines Paars ist, dessen Quellobjekt besteht und dessen
Ziel nicht entfernt ist. Eine Abweisung wegen Version oder Zustand ist kein Audit-Ereignis. Danach gelten bei
eingebundener Identitätsverwaltung die Bedingung entscheidender Handlungen (`IDENTITY_CONTEXT_MISSING` bzw.
`ACCESS_DENIED`) und der Ausschluss der eigenen Person (`FOUR_EYES_VIOLATION`), bei `RESUME` zuletzt die Abweisung eines
Auftrags mit `reasonCode` `PRIVILEGE_EXCEEDED` oder `SCOPE_VIOLATION`, eines überholten und eines mit entfallener
Zuordnung (`PROVISIONING_RESUME_REJECTED`); jede dieser Abweisungen lässt den Auftrag unverändert und wird als
`PROVISIONING_DECISION` mit `REJECTED` erfasst. Ohne Identitätsverwaltung entfallen die Bedingung und der Ausschluss
der eigenen Person; die Abweisung bei `RESUME` gilt in jeder Konfiguration. Der Aufruf kann außerdem mit
`POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED` und `COMMAND_ID_CONFLICT` enden
([SPEC-483](specification.md#spec-483--port-der-provisionierungsaufträge) Nr. 1 und Nr. 5,
[SPEC-119](specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 3 a) bis c) und
e), [SPEC-348](specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 2 und Nr. 3).

Die Wiederaufnahme setzt den Versuchszähler und den Zähler der lesenden Wiederholungen zurück und führt über
`RECONCILING`: Zuerst wird der Istzustand gelesen, ein `apply` folgt nur bei Abweichung. Das Verwerfen beendet den
Auftrag; danach findet kein Zielaufruf für ihn mehr statt. Zustandswechsel und `PROVISIONING_DECISION` entstehen bei
beiden in einer Transaktion und gelingen gemeinsam oder gar nicht. Das Neustellen legt in einer Transaktion
`desiredVersion` plus 1, einen Auftrag in `PENDING` mit der heute geltenden Zielvorgabe und `PROVISIONING_DECISION` mit
`RESUMED` und `reasonCode` `RENEWED` an; der verworfene Auftrag bleibt `DISCARDED`. Der neue Auftrag liest zuerst den
Istzustand und endet ohne schreibenden Aufruf `VERIFIED`, wenn dieser der Vorgabe entspricht und keine nötige Auflösung
offen ist ([SPEC-119](specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 3 b)
und f)). Die Übergänge zeigt [`ARC-043`](#arc-043).

`resumeTarget` verlangt zuerst, auch bei leerer Menge, `provisioning.order.decide` als `ANY_OF_TYPE` für wenigstens
einen `sourceTypeId` einer gespeicherten Abbildung des Ziels, sonst `ACCESS_DENIED`. Es wirkt auf die Aufträge des Ziels
in `QUARANTINED` mit `RETRIES_EXHAUSTED` oder `TRANSPORT_NOT_SECURED`; die Berechtigung gilt je Auftrag. Ein Auftrag,
für den sie fehlt, ein überholter und einer zu einer Identität der eigenen Person bleiben `QUARANTINED`, sind `REJECTED`
(`ACCESS_DENIED`, `PROVISIONING_RESUME_REJECTED`, `FOUR_EYES_VIOLATION`) und tragen `PROVISIONING_DECISION` mit
`REJECTED`; jeder aufgenommene verhält sich wie bei der Einzel-Wiederaufnahme. Ist die Berechtigung für keinen Auftrag
einer nicht leeren Menge erteilt, lautet das Ergebnis `ACCESS_DENIED`; betreffen alle die eigene Person,
`FOUR_EYES_VIOLATION`. Verfehlt der Principal bei eingebundener Identitätsverwaltung die Bedingung entscheidender
Handlungen, endet der Aufruf mit `IDENTITY_CONTEXT_MISSING` bzw. `ACCESS_DENIED` ohne `ResumeResult`, und alle Aufträge
bleiben unverändert. `ResumeResult` nennt je lesbarem Auftrag `RESUMED` oder `REJECTED` und bei `REJECTED` den
Fehlercode ([SPEC-483](specification.md#spec-483--port-der-provisionierungsaufträge) Nr. 6,
[SPEC-119](specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 3 b) und d),
[SPEC-219](specification.md#6-externe-verträge)). Die Entscheidung über einen quarantänierten Neuberechnungsauftrag
zeigt [`ARC-003`](#arc-003).

Spezifikation zum Diagramm:
[SPEC-483](specification.md#spec-483--port-der-provisionierungsaufträge),
[SPEC-119](specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen),
[SPEC-348](specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person),
[SPEC-219](specification.md#6-externe-verträge),
[SPEC-123](specification.md#spec-123--audit-ereignis).

### [ARC-004](#arc-004) — Prozessinstanz: Zustände, Start, Warten und Wecken

Eine Prozessinstanz ([`ARC-004`](#arc-004)) trägt genau einen Zustand aus `RUNNING`, `COMPLETED`, `FAILED` und
`ABORTED`; Wiederholungen und Timeouts nach Retry- und Timeout-Policy laufen innerhalb von `RUNNING`
([SPEC-124](specification.md#spec-124--prozessinstanz)). Sie entsteht allein in `RUNNING` und aus dem Stand der
Definition, der bei ihrer Anlage aktiv ist, und bindet ihn
([SPEC-005](specification.md#spec-005--prozessdefinition) Nr. 3).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> RUNNING : Anlage mit dem ersten Schritt
    RUNNING --> RUNNING : Schritt, Wiederholung nach Policy, Warten
    RUNNING --> COMPLETED : END erreicht
    RUNNING --> FAILED : Policy erschöpft, Timeout oder Befehl zu Gunsten eines Urhebers ohne späteren Entzug
    RUNNING --> ABORTED : Abbruch durch einen Stand des Pakets
    COMPLETED --> [*]
    FAILED --> [*]
    ABORTED --> [*]
  }
```

Den Abbruch legt ein Stand des Pakets in `processAborts` fest; jede betroffene Instanz geht genau einmal nach
`ABORTED`, und `PROCESS_INSTANCE_ABORT` hält es fest. Das geschieht durch einen Worker in `blf-process` oder spätestens
durch den nächsten Schritt, Timer oder das nächste Ereignis, das die Instanz träfe
([SPEC-005](specification.md#spec-005--prozessdefinition) Nr. 4). Je Mandant und `(definitionId, triggerEventId)`
entsteht genau eine Instanz; nach einem Absturz läuft sie aus `currentStep` und dem persistierten Zustand weiter
([SPEC-124](specification.md#spec-124--prozessinstanz)).

Das Framework führt Auslöser, Anlage, jeden Schritt, Versuche, Fristen, Abbruch und Audit; ein Prozess-Adapter sorgt
allein dafür, dass `advance` dauerhaft wieder aufgerufen wird ([SPEC-454](specification.md#spec-454--prozess-port) Nr.
2):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant S as Modul, das ein Ereignis schreibt (EventWriter)
  participant P as ARC-004 Process-Komponente
  participant D as ARC-013 Datenhaltung
  participant X as Prozess-Adapter (ProcessExecution)
  participant E as ARC-015 Workflow-Engine
  participant V as Worker des Prozess-Adapters
  participant W as ARC-101 Worker des Kerns
  rect rgb(241,245,255)
    Note over S,D: Start ohne Messaging-Adapter im Commit des Auslösers
    S->>P: ProcessStarter mit der Zeile der Outbox
    P->>D: Instanz anlegen, an den aktiven Stand gebunden
    Note over S,P: mit Messaging-Adapter ruft ihn die Verarbeitung der Rolle process
    Note over P,W: Ausführen
    alt mit Prozess-Adapter
      P->>X: wake nach dem Commit
      X->>E: Ausführung dauerhaft annehmen
      E->>V: Aufruf, bei Fehler ohne Höchstzahl wiederholt
      V->>P: advance (ProcessStepPort)
    else ohne Prozess-Adapter
      W->>P: runDue PROCESS_STEP für fällige Instanzen
    end
    P->>D: Lease per Compare-and-Set, Versuch festhalten, höchstens ein Schritt
    Note over P,W: CONTINUE ruft sofort wieder auf, WAIT nach delay oder früher nach wake, DONE beendet
    Note over P,D: Warten und Wecken
    P->>D: Warteschritt festhalten, nextRunAt und waitUntil setzen
    S->>P: erwartetes Ereignis verarbeiten
    P->>D: Ereignis an jeder laufenden Instanz vormerken, die darauf wartet
    alt mit Prozess-Adapter
      P->>X: wake nach dem Commit
      X->>E: Aufruf ohne Verzögerung
    else ohne Prozess-Adapter
      W->>P: Instanz führen, sobald nextRunAt erreicht ist
    end
    Note over P,D: Ohne passendes Ereignis führt der Ablauf von timeoutSeconds nach FAILED
  end
```

`advance` führt höchstens einen Schritt aus; `wake` sichert, dass zur Instanz eine Ausführung besteht, und das
Framework ruft es nach der Anlage, nach dem Eintreffen eines erwarteten Ereignisses und nach jeder Initialisierung für
jede Instanz in `RUNNING`; `cancel` ruft es nach dem Abbruch. Die Instanz hält den offenen Aufruf in
`executionPending`, und ein Worker in `blf-process` wiederholt ihn über `BackgroundWorkPort` mit `PROCESS_WAKE`
([SPEC-454](specification.md#spec-454--prozess-port) Nr. 3 und Nr. 4). Ohne Prozess-Adapter führt ein Worker in
`blf-process` die fälligen Instanzen mit `PROCESS_STEP`; die Instanz mit `nextRunAt` ist der persistente Auftrag
([SPEC-454](specification.md#spec-454--prozess-port) Nr. 7). Ein Ereignis, das eine Instanz erwartet, merkt die
Verarbeitung vor, auch bevor die Instanz den Warteschritt erreicht
([SPEC-462](specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities) Nr. 6). Das
Vormerken setzt `nextRunAt` einer Instanz auf `now`, die an einem Schritt `WAIT_FOR_EVENT` auf den Typ wartet, auch
ohne Prozess-Adapter; der Worker nimmt sie beim nächsten Lauf auf, andere Instanzen behalten ihr `nextRunAt`
([SPEC-454](specification.md#spec-454--prozess-port) Nr. 7).
Den Status liest der Driving Port `ProcessInstanceQueryPort` mit `get` und `list`
([SPEC-491](specification.md#spec-491--port-zum-lesen-der-prozessinstanzen)).

### [ARC-008](#arc-008) — Hintergrundarbeit der Worker

Die Worker des Kerns lösen ihre Arbeit allein über den Driving Port `BackgroundWorkPort` aus, die Worker der
IAM-Module allein über `IamBackgroundWorkPort`; `ProcessStepPort` ruft allein der Worker eines Prozess-Adapters
([SPEC-279](specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2 d)). Welche Arbeit ein Worker auslöst,
legen [SPEC-486](specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns) für den Kern und
[SPEC-531](specification.md#spec-531--driving-port-der-hintergrundarbeit-der-iam-module) für die IAM-Module fest.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    subgraph KW["Worker des Kerns, Paket adapter.driving (ARC-101)"]
      WE["blf-engine"]
      WP["blf-process"]
      WS["blf-security"]
      WL["blf-provisioning (ARC-222)"]
    end
    KP["ARC-008 BackgroundWorkPort: runDue(work, scope)"]
    WE -->|"RECALCULATION, RECALCULATION_CATCHUP,<br/>DERIVED_VALUE_ERASURE, RULE_ACTIVATION, CLEANUP"| KP
    WE -->|"EVENT_PROCESSING, EVENT_DELIVERY:<br/>ohne Messaging-Adapter und Broker"| KP
    WP -->|"PROCESS_STEP: ohne Prozess-Adapter<br/>PROCESS_WAKE: mit Prozess-Adapter<br/>PROCESS_ABORT, PROCESS_CLEANUP,<br/>PROCESS_RESTING_EVENT"| KP
    WS -->|"AUDIT_CHECKPOINT, PSEUDONYMIZATION_RUN,<br/>ISSUER_REJECTION_SUMMARY"| KP
    WL -->|"DOMAIN_PROVISIONING_ORDER, DOMAIN_INVENTORY_RUN:<br/>Fachdomänen außer iam"| KP
    KP -->|"Umsetzung im Modul des Workers"| KU["Arbeit im Systemkontext, je Mandant"]
    subgraph IW["Worker der IAM-Module, Paket adapter.driving"]
      WI["open-iam-identity (ARC-060, ARC-098)"]
      WA["open-iam-access (ARC-081)"]
      WG["open-iam-governance (ARC-081)"]
      WV["open-iam-provisioning (ARC-098)"]
    end
    IP["IamBackgroundWorkPort (open-iam-api): runDue(work, scope)"]
    WI -->|"LIFECYCLE_DUE, TENANT_ERASURE, PRINCIPAL_LINK_EXPIRY,<br/>SOURCE_RUN, SOURCE_HOLD_EXPIRY,<br/>SOURCE_REPORT_CLEANUP"| IP
    WA -->|"ASSIGNMENT_DUE, ROLE_RECALCULATION"| IP
    WG -->|"GOVERNANCE_DUE, REQUEST_EXECUTION"| IP
    WV -->|"PROVISIONING_ORDER, TARGET_DERIVATION,<br/>INVENTORY_RUN, DRIFT_CHECK, EXEMPTION_EXPIRY"| IP
    IP -->|"Umsetzung im Modul des Workers"| IU["Arbeit im Systemkontext, je Mandant"]
    ENG["ARC-015 Workflow-Engine"] -->|"Aufruf"| PW["blf-process-temporal: Worker"]
    PW -->|"advance"| PSP["ARC-004 ProcessStepPort"]
    BRK["ARC-014 Broker"] -->|"Zustellung"| MC["blf-messaging-kafka, blf-messaging-nats: Consumer"]
    MC -->|"receive"| MIP["ARC-104 MessageIntakePort"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Ein Aufruf `runDue` führt allein aus, was fällig ist, höchstens eine Gruppe; der Bereich ist ein Mandant (`TENANT`)
oder alle Mandanten (`ALL_TENANTS`), beim Prüfpunkt der Audit-Kette und beim Sammelereignis der Abweisungen je
Aussteller auch die Installation (`INSTALLATION`). Die Ports
nehmen keinen Sicherheitskontext und fragen keine Policy; die Arbeit läuft im Systemkontext. Ein gesperrter Mandant
ist kein Fehler ([SPEC-486](specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns) Nr. 1 bis Nr. 3,
[SPEC-531](specification.md#spec-531--driving-port-der-hintergrundarbeit-der-iam-module) Nr. 1 bis Nr. 3). Jedes
IAM-Modul setzt den Port für seine Arbeiten um und weist die Arbeit eines anderen Moduls ab
([SPEC-531](specification.md#spec-531--driving-port-der-hintergrundarbeit-der-iam-module) Nr. 3). Die Worker der
Zeitsteuerung und der Läufe gehören zu [`ARC-060`](#arc-060), [`ARC-081`](#arc-081) und [`ARC-098`](#arc-098).
Ein `java.lang.Error` aus `runDue` erreicht den Worker: Bei einem `VirtualMachineError` endet er und übergibt den Fehler
einem Rückruf, den ihm die Komposition reicht; die Referenzanwendung beendet darin die JVM. Bei jedem anderen `Error`
setzt er die Arbeit einer Einheit mit Zählung in einem neuen Faden fort und hält sie bei jeder anderen Einheit im
Replikat an; die übrigen Mandanten bearbeitet der Aufruf noch. Eine Einheit, deren Lease ohne Ausgang ablief, übernimmt
ein Aufruf danach allein ([SPEC-486](specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns) Nr. 1 b)
und Nr. 5).
Den Ablauf von `DRIFT_CHECK` zeigt die Sequenz
[Drift-Prüfung und Drift-Policy](#use-case-lh-fa-05--drift-prüfung-und-drift-policy).

### [ARC-025](#arc-025) — Lebenszyklus eines Regelpakets

Der Katalog ([`ARC-025`](#arc-025)) führt je Stand eines Regelpakets einen Lifecycle-Status aus `DRAFT`, `PUBLISHED`
und `RETIRED`, getrennt vom Inhalt; er wird nur vorwärts fortgeschrieben
([SPEC-027](specification.md#spec-027--regelpaket), [SPEC-008](specification.md#3-defaults-und-konstanten)).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> DRAFT : Entgegennahme mit gültiger Unterschrift des Erstellers
    DRAFT --> PUBLISHED : activate nach Prüfung beider Unterschriften
    PUBLISHED --> RETIRED : Aktivierung eines späteren Stands, in derselben Transaktion
  }
```

`PUBLISHED` entsteht allein mit `activate`, `RETIRED` allein durch die Aktivierung eines späteren Stands; eine
Operation, die einen Stand zurückzieht oder beendet, gibt es nicht. Ab `PUBLISHED` ist der Inhalt unveränderlich. Ein
Stand, dessen `sequence` nicht größer ist als die jedes je aktivierten Stands, wird nicht aktiviert
([SPEC-041](specification.md#spec-041--regelpaket-freigabenachweis) f) und g)). Beim Berechtigungsmodell löst auch ein
späterer Stand mit anderem `packageId` den aktiven ab
([SPEC-041](specification.md#spec-041--regelpaket-freigabenachweis) f) (2)).

Die Aktivierung eines Stands eines Regelpakets eines Mandanten läuft über den Driving Port `RuleCatalogPort`
([SPEC-041](specification.md#spec-041--regelpaket-freigabenachweis) g)). Ihre Folgen für Instanzen und berechnete
Attribute entstehen in ihrer Transaktion und wirken über Worker nach dem Commit:

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant C as Aufrufer (Anwendung)
  participant K as ARC-025 Katalog (RuleCatalogPort)
  participant Y as ARC-082 Autorisierungsschritt
  participant P as ARC-004 Process-Komponente (ActivationParticipant)
  participant U as ARC-056 Audit
  participant W as ARC-101 Worker des Kerns
  participant J as ARC-003 Calculation-Komponente
  rect rgb(241,245,255)
    C->>K: activate(Kontext, packageId, version, digest)
    K->>Y: rulepackage.activate, geprüft vor den Inhalten
    K->>K: Digest, Installation, scope, Unterschriften gegen die Allowlist, Ersteller und Freigebender, sequence
    alt berechtigt und Prüfung bestanden
      Note over K,U: Transaktion der Aktivierung, Rechtezähler zuerst, Audit zuletzt, dazwischen ohne Reihenfolge
      K->>K: aktiven Stand und höchste sequence per Compare-and-Set setzen, bisherigen Stand auf RETIRED
      K->>P: activated(geprüfter Publikationskontext), Abbrüche und Wirkbeginn festhalten
      Note over K,P: je betroffenem Typ ein Aktivierungsauftrag, wenn neue oder geänderte Regeln berechneter Attribute
      K->>U: RULE_PACKAGE_CHANGE mit ACTIVATED
      K-->>C: aktiviert
      Note over P,J: ab dem Commit kein Schritt der abzubrechenden Instanzen festgeschrieben, keine Activity gestartet
      W->>P: runDue PROCESS_ABORT, betroffene Instanzen in Gruppen
      P->>U: PROCESS_INSTANCE_ABORT je Instanz einmal, Instanz nach ABORTED
      W->>J: runDue RULE_ACTIVATION, Aufgaben je Objekt seines Typs in Gruppen anlegen
    else abgewiesen
      K->>U: RULE_PACKAGE_CHANGE mit REJECTED
      K-->>C: Fehlercode, aktiver Stand unverändert
    end
  end
```

`activate` verlangt `rulepackage.activate`, geprüft vor den Inhalten
([SPEC-041](specification.md#spec-041--regelpaket-freigabenachweis) g) (4)). Die Prüfung von Digest, Installation,
`scope`, beiden Unterschriften gegen die übernommene Allowlist und der Bedingungen an Ersteller und Freigebenden sowie
die Reihenfolge der `sequence` weisen mit den Codes von e) ab; jede Abweisung lässt den aktiven Stand unverändert und
wird als `RULE_PACKAGE_CHANGE` mit `REJECTED` erfasst
([SPEC-041](specification.md#spec-041--regelpaket-freigabenachweis) d) bis f) und h)). Die Aktivierung des schon
aktiven Stands hat keine Wirkung ([SPEC-041](specification.md#spec-041--regelpaket-freigabenachweis) f)). Für das
Berechtigungsmodell gilt die Berechtigung nicht in dieser Form, und Pakete der Installation sind allein ihr Modell
([SPEC-041](specification.md#spec-041--regelpaket-freigabenachweis) g) (4)); beide führen keine Prozessdefinitionen
([SPEC-005](specification.md#spec-005--prozessdefinition) Nr. 1).

In der Transaktion der Aktivierung erhöht die Aktivierung den Rechtezähler als erste Anweisung, und der Kettenkopf des
Audits wird zuletzt gesperrt
([SPEC-386](specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 6); die Kanten
dazwischen zeigen keine Reihenfolge. Der Katalog setzt den aktiven Stand und die höchste je aktivierte `sequence` per
Compare-and-Set und den bisher aktiven Stand auf `RETIRED`
([SPEC-041](specification.md#spec-041--regelpaket-freigabenachweis) f) (2)). `ActivationParticipant` ruft
`blf-catalog` in der Transaktion der Aktivierung eines Pakets eines Mandanten, und `blf-process` hält darin die
Abbrüche und den Wirkbeginn fest. Der Katalog übergibt den vollständig geprüften Publikationskontext
mit Stand, gehaltener Paketsperre, gebundenem Teilnehmer samt geprüfter Deklaration, Zeitpunkt der Aktivierung,
aktivierendem Principal und Urhebern
([SPEC-440](specification.md#spec-440--objekt--und-relationsports) Nr. 6 g),
[SPEC-005](specification.md#spec-005--prozessdefinition) Nr. 4 a), Nr. 6 und 7). Aktiviert ein Regelpaket neue oder
geänderte Regeln berechneter Attribute, legt dieselbe Transaktion je betroffenem Typ einen Aktivierungsauftrag an
([`LH-FA-03.a`](specification.md#lh-fa-03a--recalculation) Nr. 4). Lädt der abgelöste Stand nicht, gelten alle diese
Regeln als geändert, und offene Aktivierungsaufträge früherer Stände des Pakets schließen ab; lädt der aktive Stand
eines anderen Pakets nicht, wird die Aktivierung abgewiesen
([SPEC-041](specification.md#spec-041--regelpaket-freigabenachweis) f) (4) und (5)).

Ab dem Commit wird keine Transaktion eines Schritts der abzubrechenden Instanzen festgeschrieben und keine ihrer
Activities gestartet; die Instanz geht durch einen Worker in Gruppen und spätestens durch den nächsten Schritt, Timer
oder das nächste Ereignis, das sie träfe, genau einmal nach `ABORTED`, mit dem Ereignis `PROCESS_INSTANCE_ABORT`,
dessen `actor` der Principal der ersten die Instanz erfassenden Abbruchfestlegung ist
([SPEC-005](specification.md#spec-005--prozessdefinition) Nr. 4 b) und
c)). Die Prozesskomponente bestimmt die gebundene Sequenz über die Metadatensicht des Katalogs; der Abbruch
benötigt den Inhalt des gebundenen Pakets nicht. Die reguläre Schrittausführung lädt weiterhin den gebundenen
Paketinhalt nach [SPEC-005](specification.md#spec-005--prozessdefinition) Nr. 3 und 4. Die Prozesskomponente
konstruiert aus den wirklichen gespeicherten Zustandswerten, der Ereigniszeit und den tatsächlich gehaltenen
Sperren die gebundenen Start-, Fortsetzungs-, Fehler- und Abbruchkontexte. Der Wirkungseingang konsumiert
seinen Kontext mit derselben Transaktion und Schlüsselbindung; auch die Kandidaten- und Folgeinstanzwirkung
bindet den gültigen Elternvorgang. Der Beginn- und Markierungsbestand wird in derselben Publikation gegen
den konstruierten Nachzustand geprüft. Die Prozessrolle des Brokers erwirbt die Rechtesperre vor der
Nachrichtenprüfung und bindet am eigentlichen Prozesseingang die gehaltene Sperre erneut. Die spätere
Abort-Actor-Angabe stammt aus der maßgeblichen gespeicherten Festlegung, der Auditzeitpunkt aus dem
wirklichen Abbruchvorgang ([SPEC-005](specification.md#spec-005--prozessdefinition) Nr. 7).
Der Worker des Aktivierungsauftrags legt aus ihm in Gruppen je Objekt seines Typs Aufgaben mit `causeId` gleich
`packageId` und `causeVersion` gleich `sequence` an, idempotent und nach einem Abbruch fortgesetzt; der Auftrag ist
abgeschlossen, wenn für jedes Objekt seines Typs die Aufgabe angelegt ist oder die Ablösung eines nicht ladenden Stands
ihn abschließt ([`LH-FA-03.a`](specification.md#lh-fa-03a--recalculation) Nr. 4). Beide Worker laufen im
Prozess der Anwendung, im Systemkontext des Mandanten, nach dem Commit und nach der Initialisierung für jeden offenen
Auftrag bzw. jeden Abbruch
mit noch nicht beendeten Instanzen; in einem gesperrten Mandanten ruhen sie
([SPEC-486](specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns)). Mit einem Prozess-Adapter
beendet das Framework die Ausführung in der Engine; maßgeblich ist der Datensatz
([SPEC-005](specification.md#spec-005--prozessdefinition) Nr. 4 c)).

Spezifikation zum Diagramm: [SPEC-041](specification.md#spec-041--regelpaket-freigabenachweis),
[SPEC-005](specification.md#spec-005--prozessdefinition),
[SPEC-440](specification.md#spec-440--objekt--und-relationsports),
[SPEC-386](specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute),
[`LH-FA-03.a`](specification.md#lh-fa-03a--recalculation).

### [ARC-056](#arc-056) — Prüfpunkt der Audit-Kette

Die Audit-Komponente ([`ARC-056`](#arc-056)) hängt Ereignisse in einer Hash-Kette je Mandant und in einer Kette der
Installation an und sichert den Kopf der Kette mit signierten Prüfpunkten. Den Signaturschlüssel erreicht sie über den
Driven Port `AuditKeyProvider`; die privaten Schlüssel liegen außerhalb der Audit-Datenhaltung
([SPEC-222](specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel) Nr. 6,
[SPEC-458](specification.md#spec-458--port-des-schlüsselbestands-der-audit-prüfpunkte)). Der Prüfpunkt entsteht so:

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant W as ARC-101 Worker des Kerns
  participant A as ARC-056 Audit-Komponente
  participant K as Schlüsselverwaltung der Prüfpunkte (AuditKeyProvider)
  participant O as ARC-058 ObservabilityPort
  rect rgb(241,245,255)
    Note over W,A: fällig sind Abstand und Aufbewahrungsverfahren, ohne runDue entstehen Restore, Löschlauf und compromisedFrom
    W->>A: runDue AUDIT_CHECKPOINT, fälliger Prüfpunkt eines Mandanten oder der Installation
    loop je Versuch, bei Ausfall im Abstand AUDIT_CHECKPOINT_RETRY, bis die Signatur gelingt
      A->>A: Kettenkopf sperren, Kopf lesen
      A->>K: keys, vor jedem Signieren
      A->>K: sign mit dem gewählten Schlüssel des Bereichs
      alt Schlüssel erreichbar, Signatur gelungen
        A->>A: Prüfpunkt speichern, Ereignis AUDIT_CHECKPOINT anfügen, Sperre fällt mit dem Commit
        A->>O: Metrik blf.audit.checkpoint, Logeintrag INFO
      else Schlüssel nicht erreichbar
        A->>A: Versuch endet, Sperre fällt
        A->>O: Ausfall als Befund, Metrik blf.audit.checkpoint.age, Logeintrag WARN je Versuch
        Note over A: zwischen den Versuchen keine Sperre, die Appends laufen weiter
        Note over A: gelingt ein späterer Versuch, deckt der nachgeholte Prüfpunkt das Fenster ab, CHECKPOINT_OVERDUE
      end
    end
  end
```

Der Worker führt den Prüfpunkt als fällig aus, im Abstand `AUDIT_CHAIN_SIGNING_INTERVAL` (höchstens 24 Stunden) und bei
jedem Lauf des Aufbewahrungsverfahrens
([SPEC-222](specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel) Nr. 3). Drei
Anlässe sind keine Fälligkeit von `runDue`: Der erste Prüfpunkt nach einem Restore entsteht sofort in der
Wiederherstellung und trägt das Feld `gap`
([SPEC-222](specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel) Nr. 5 (d), Nr. 2 c));
der letzte Prüfpunkt eines Mandanten entsteht mit dem Löschlauf (Nr. 3); und sieht das Framework beim Lesen von `keys`
ein `compromisedFrom` ohne folgenden Prüfpunkt, erzeugt es einen
([SPEC-458](specification.md#spec-458--port-des-schlüsselbestands-der-audit-prüfpunkte) Nr. 3, dazu
[SPEC-222](specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel) Nr. 6 a)).
Der Worker führt mit `AUDIT_CHECKPOINT` den fälligen Prüfpunkt aus, je Mandant oder für die Installation
([SPEC-486](specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns)). Die Erzeugung sperrt den
Kettenkopf, liest den Kopf, signiert, speichert den Prüfpunkt und fügt das Ereignis `AUDIT_CHECKPOINT` an; sie ist damit
selbst eine Audit-Aktion
([SPEC-222](specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel) Nr. 2 d)). Das
Framework liest `keys` vor jedem Signieren und signiert mit dem Schlüssel ohne `revokedAt` und `compromisedFrom`, dessen
Gültigkeit `now` enthält, unter mehreren mit dem spätesten `validFrom`; gibt es keinen oder wirft `sign`, ist der
Schlüssel nicht erreichbar ([SPEC-458](specification.md#spec-458--port-des-schlüsselbestands-der-audit-prüfpunkte) Nr. 2
und Nr. 3). Jeden Prüfpunkt meldet es zusätzlich über die Metrik `blf.audit.checkpoint` und einen Logeintrag der Stufe
`INFO`; diese Meldung liegt außerhalb der Audit-Datenhaltung
([SPEC-222](specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel) Nr. 2 e)).

Fällt die Signatur zum Fälligkeitszeitpunkt aus, laufen die Appends weiter; das Framework wiederholt die Signatur im
Abstand `AUDIT_CHECKPOINT_RETRY`, bis sie gelingt, meldet den Ausfall als Befund und über die Metrik
`blf.audit.checkpoint.age` und, je gescheitertem Versuch, über einen Logeintrag der Stufe `WARN`; der nachgeholte
Prüfpunkt deckt das Fenster ab, das die Prüfung als `CHECKPOINT_OVERDUE` ausweist. Die Sperre des Kettenkopfs gilt je
Versuch und fällt mit seinem Ende; zwischen den Versuchen hält die Erzeugung keine. Nicht erreichbar ist auch der
Schlüssel eines Mandanten, den der Betreiber noch nicht angelegt hat; die Schlüssel anderer Mandanten ersetzen ihn
nie. Ein Lauf des Aufbewahrungsverfahrens entfernt bei nicht erreichbarem Schlüssel nichts und endet mit dem Befund
`CHECKPOINT_SIGNING_UNAVAILABLE`
([SPEC-222](specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel) Nr. 3).

Spezifikation zum Diagramm:
[SPEC-222](specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel),
[SPEC-458](specification.md#spec-458--port-des-schlüsselbestands-der-audit-prüfpunkte),
[SPEC-486](specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns).

### [ARC-058](#arc-058) — Weg der Telemetrie

Der Kern meldet Telemetrie allein über den Driven Port `ObservabilityPort` ([`ARC-058`](#arc-058)); der OTLP-Adapter
`blf-observability-otel` setzt ihn um und exportiert zum Collector
([SPEC-455](specification.md#spec-455--observability-port) Nr. 1 und Nr. 6,
[SPEC-132](specification.md#spec-132--telemetrie-export)).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    K["Kern und IAM-Module:<br/>Command, Versand und Verarbeitung eines Ereignisses,<br/>Durchlauf eines Worker-Auftrags oder Prozessschritts"]
    K -->|"startSpan, count, record, gauge, log"| OP["ARC-058 ObservabilityPort (Driven Port, blf-api)"]
    K -->|"traceContext mitführen"| TC["Zeile der Outbox, Aufträge, Prozessinstanz<br/>Nachricht: Header"]
    OP -->|"Adapter gebunden"| AD["blf-observability-otel (OTLP-Adapter)"]
    AD -->|"OTLP: Traces, Metriken, Logs"| COL["ARC-012 OpenTelemetry Collector"]
    OP -->|"kein Adapter"| LG["Logeinträge an System.Logger des JDK<br/>Metriken und Spans entfallen<br/>Trace-Kontext wird unverändert weitergegeben"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Der Port hat keine Wirkung auf fachliche Ergebnisse: Keine Operation wirft, wartet auf den Empfänger oder verändert
ein Ergebnis; der Adapter puffert begrenzt und verwirft bei Überlauf, und das Framework verwirft auch eine Ausnahme
eines eigenen Adapters. Ein nicht erreichbarer Collector blockiert deshalb keine fachliche Transaktion, und die
Initialisierung prüft ihn nicht. Audit-Ereignisse laufen nie über diesen Port. Ohne gebundenen Adapter ist der Port
nicht verlangt ([SPEC-455](specification.md#spec-455--observability-port) Nr. 4 und Nr. 5,
[SPEC-132](specification.md#spec-132--telemetrie-export)). Namen und Attribute der Signale legt
[SPEC-455](specification.md#spec-455--observability-port) Nr. 2 fest; weder Framework noch Adapter fügen Attributwerte,
Tokens oder Secrets hinzu ([SPEC-029](specification.md#spec-029--decision-trace)). Ein Span entsteht je Command, je
Versand und Verarbeitung eines Ereignisses und je Durchlauf eines Worker-Auftrags bzw. Prozessschritts; Zeile der
Outbox, Aufträge und Prozessinstanz führen `traceContext` mit, eine Nachricht trägt ihn im Header
([SPEC-455](specification.md#spec-455--observability-port) Nr. 3,
[SPEC-131](specification.md#spec-131--trace--und-span-felder)).

### [ARC-215](#arc-215) — Externe Entscheidung und Eröffnung eines Zugriffs

Ein Enforcement Point ([`ARC-220`](#arc-220)) fragt an, das Framework entscheidet und bindet die Entscheidung an
Enforcement Point, Zugriff, Subjekt, Ressource und Aktion; eröffnet wird erst nach der Prüfung bei `open`
([SPEC-647](specification.md#spec-647--entscheidungsanfrage-und-entscheidung) Nr. 2 und 4,
[SPEC-652](specification.md#spec-652--enforcement-points-und-lebenszyklus-des-zugriffs) Nr. 3).

```mermaid
sequenceDiagram
  autonumber
  participant PEP as ARC-220 Enforcement Point
  participant DEC as ARC-215 Entscheidungskomponente
  participant G as DecisionSubjectGuard (IAM-Komposition)
  participant SIG as ARC-216 Sicherheitsinformationen
  participant ENF as ARC-217 Durchsetzung
  participant DB as ARC-013 Persistenz
  participant AU as ARC-056 Audit-Komponente
  PEP->>DEC: decide(DecisionRequest)
  DEC->>DEC: Mandant, Enforcement Point, Bereich, Stellvertretung prüfen
  DEC->>DEC: Sperre externer Freigaben, Rückfall des Modellstands, aktives Modell prüfen
  DEC->>G: check(Subjekt, Aktion, Ressource)
  G-->>DEC: PASS mit notAfter oder DENY
  DEC->>SIG: Zustand der verlangten Informationen
  SIG-->>DEC: VALID oder anderer Zustand
  DEC->>DEC: Grenzen, Verbote, Erlaubnisse, Auflagen, Gültigkeit
  DEC->>DB: Entscheidungssatz und Abhängigkeiten im Lesestand, Köpfe geteilt gesperrt
  DEC->>AU: ACCESS_DECISION in derselben Transaktion
  DEC-->>PEP: Decision mit Auflagen und bindingDigest, ohne Audit PERSISTENCE_UNAVAILABLE
  PEP->>ENF: open(decisionId, accessId, bindingDigest)
  ENF->>DB: Bindung, Gültigkeit, Epoche, Zustand prüfen
  ENF->>AU: ENFORCEMENT_EVIDENCE in derselben Transaktion
  ENF-->>PEP: ALLOWED mit sequence oder REFUSED
```

### [ARC-218](#arc-218) — Invalidierung, Neubewertung und Beendigung

Eine Änderung invalidiert in ihrer Transaktion vor dem Commit; einen Weg nach dem Commit gibt es nicht. Die Mitteilung
an den Enforcement Point und die Maßnahme laufen danach dauerhaft und wiederholt; ein `open` vor der Zustellung ist
schon abgewiesen ([SPEC-653](specification.md#spec-653--invalidierung-neubewertung-und-maßnahmen)).

```mermaid
sequenceDiagram
  autonumber
  participant SRC as Anlass: Objektkomponente, Lebenszyklus, Zuweisung, Information, Modell
  participant INV as ARC-218 Invalidierung
  participant DB as ARC-013 Persistenz
  participant AU as ARC-056 Audit-Komponente
  participant W as ARC-218 Worker
  participant N as EnforcementPointNotifier
  participant PEP as ARC-220 Enforcement Point
  participant RH as RevocationHandler
  participant ENF as ARC-217 Durchsetzung
  SRC->>INV: MutationParticipant.applied (Delta, Urheber, Korrelation) bzw. DecisionInvalidation in der Transaktion
  INV->>DB: Köpfe exklusiv sperren, Zugriffe nach INVALIDATED, sequence erhöhen, Mitteilung schreiben
  INV->>AU: ACCESS_INVALIDATION in derselben Transaktion
  SRC->>DB: Commit, ohne Invalidierung kein Commit
  PEP->>ENF: open vor Zustellung
  ENF-->>PEP: REFUSED DECISION_INVALIDATED
  W->>DB: offene Mitteilungen und Zugriffe lesen
  W->>N: notify(Invalidierung mit sequence)
  N->>PEP: Invalidierung zustellen
  PEP->>PEP: Zugriff beenden oder einschränken
  PEP->>ENF: report(TERMINATION_VERIFIED)
  ENF->>DB: TERMINATED_VERIFIED nach Prüfung von sequence
  W->>RH: request(Maßnahme) bei dauerhafter Maßnahme
  RH-->>W: ACCEPTED, RETRYABLE, REJECTED oder UNKNOWN
```

### [ARC-219](#arc-219) — Restore und Sperre externer Freigaben

Mit Angabe eines Restores sperrt die Initialisierung in jedem Mandanten externe Freigaben; Epoche und Modellstand aus
der Ablage verhindern den Rückfall auch ohne Angabe
([SPEC-655](specification.md#spec-655--ablage-neustart-restore-und-sperre-externer-freigaben)).

```mermaid
sequenceDiagram
  autonumber
  participant OP as Anwendung
  participant INI as ARC-103 Initialisierung
  participant DEC as ARC-219 Wiederanlaufschutz
  participant AB as ARC-102 Adapter der Ablage
  participant SO as Security Officer
  participant PEP as ARC-220 Enforcement Point
  OP->>INI: initialize(RestoreNotice)
  INI->>DEC: applyRestore: Sperre externer Freigaben je Mandant
  INI->>AB: Vermerke lesen
  AB-->>INI: Epoche, Modellstand, Sperren
  INI->>DEC: Sperren und Widerrufe von Aussagen setzen, Epoche erhöhen
  DEC->>DEC: Aussagen älterer Epoche UNTRUSTED
  INI-->>OP: READY
  DEC->>DEC: Pull-Quellen sofort abrufen
  DEC->>AB: Epoche schreiben
  DEC->>PEP: requestInventory
  PEP->>DEC: decide
  DEC-->>PEP: DENY EXTERNAL_RELEASE_LOCKED
  SO->>DEC: releaseRestoreLock
  DEC->>DEC: Systemrolle, Erlaubnis der Policy, Bedingung der entscheidenden Handlung
  DEC-->>SO: freigegeben, auditiert
```

### [ARC-219](#arc-219) — Schutzoperation

Die Schutzoperation fragt keine Policy, wirkt allein einschränkend und allein im Mandanten des Aufrufs
([SPEC-654](specification.md#spec-654--schutzoperation)).

```mermaid
sequenceDiagram
  autonumber
  participant SO as Security Officer
  participant ADM as ARC-219 DecisionAdminPort
  participant DB as ARC-013 Persistenz
  participant AU as ARC-056 Audit-Komponente
  participant AB as ARC-102 Adapter der Ablage
  SO->>ADM: protect(Art, Ziel, Mandanten)
  ADM->>ADM: anderer Mandant genannt: ACCESS_DENIED
  ADM->>ADM: Systemrolle, Bedingung der entscheidenden Handlung, Art im Modell
  ADM->>DB: Wirkung und Mitteilungen im Mandanten des Aufrufs
  ADM->>AU: PROTECTIVE_OPERATION
  ADM->>AB: Vermerk bei Sperre einer Quelle
  ADM->>ADM: Anker im Mandanten über TrustProtection sperren (ARC-116), als TRUST_BLOCK in der Ablage
  ADM-->>SO: Ergebnis
```

### [ARC-222](#arc-222) — Auftrag der Provisionierungsbibliothek

Vor jedem Schreibaufruf prüft die Bibliothek Mandant, Zielbindung mit freigegebener Connector-Identität und -Version,
Aktualität, Freigabe, Sperren, Operation, Fähigkeit und Eigentum. Der reguläre Vorab-Abgleich liefert die tatsächlich
belegbaren Zielbestands-, Verwaltungs- und Eigentumsfakten. Aus ihnen und dem tatsächlichen Bedarf bestimmt die
Bibliothek intern die Situation und erzwingt ihre Mindestaktion nach
[SPEC-675](specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 6. Die fachliche Behandlung bleibt
durch die Fachdomäne bestimmt. Ihre autoritative Bedarfsermittlung und die private Kompositionsbindung an die jeweilige
vorhandene `DesiredStateRecorder`-Form tragen die tatsächlich vollständige oder unvollständige Erfassungsgrundlage. Den
Vollständigkeitsbeleg führt die Bibliothek je Ressource; für die Fachdomäne `iam` trägt ihn die Ableitung des Paars, und
ein Restore entzieht keinen ([SPEC-676](specification.md#spec-676--sollzustand-konflikte-und-schutzmaßnahmen) Nr. 1).
Ihre individuelle Erstübernahmefreigabe liegt im autoritativen Fachdomänenbestand und wird über die fachdomänenseitig
gebundene bestehende `DomainProvisioningPort`-Form und den vorhandenen `OrderStore`-Adapter mit der tatsächlichen
Auftragsaufnahme verglichen. Die Bibliothek verknüpft die reguläre Übernahme mit dem belegten aktuellen Ziel-, Soll- und
Verwaltungsbezug und verifiziert sie vollständig. Die bestehende `ProvisioningAuthority` und `ReleaseCheck` tragen die
konkrete fachliche Freigabe und den aufgenommenen Auftragsbezug; die technische Ausführungsprüfung bleibt in der
Bibliothek. Ein unbekannter Ausgang und sein Aufrufkontext bleiben auch beim Wechsel der Umsetzung an die Sperre der
Ressource gebunden ([SPEC-677](specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre)). Die
Sperre führt jeden offenen Aufruf, bis er nicht mehr wirken kann. Ein Entzug, dessen Wiederholung belegt wirkungsgleich
ist, und die Wiederholung desselben Auftrags laufen trotz der Sperre; jede andere Änderung wartet. Kann ein offener
Aufruf den Entzug noch zurücknehmen, liest die Bibliothek erneut, bevor er als bestätigt gilt. Fehlt die Umsetzung einer
Zielbindung einer anderen Fachdomäne als `iam`, schreibt allein diese Bindung nicht; die Installation startet und nennt
sie im Bericht. Der Umfang einer Zielbindung ist eine abschließende Liste benannter Teile ihres Ziels; die Bibliothek
schreibt eine Ressource nur, wenn jeder Teil, den sie im Sollzustand und im Ziel betrifft, dazugehört. Eine Zielbindung
ohne Ressourcenklassen belegt allein ihren Umfang; die Bibliothek ruft ihr Ziel nicht auf. Kann ein Connector nicht
ausschließen, dass sich die betroffenen Teile einer Ressource zwischen Prüfung und Schreibaufruf ändern, nennt die
Zielbindung die Klasse, und es laufen dort allein Entzüge. Ob sich Bereiche überschneiden, prüft jede Freigabe und jede
Übergabe des Betreibers in ihrer Transaktion gegen das Verzeichnis der Installation, nacheinander unter einer
gemeinsamen Sperre; die andere Bindung erfährt allein der Betreiber. Eine neue Fassung einer Zielbindung steht bis zur
Freigabe neben der geltenden, die so lange weiterläuft. Eine Zielbindung kann eine andere am selben Ziel ablösen. Die
Freigabe übernimmt Ressourcen, Bedarfe, Eigentum, Aufträge und Sperren in einer Transaktion und legt die Vorgängerin
still. Zugangsdaten und Gegenstellen einer Zielbindung ordnet allein der Betreiber zu; die Bibliothek liest sie über
`OperatorDeclarations`. Die Bibliothek fragt vor jedem Aufruf eines Connectors dessen Fachdomäne, wenn sie
`ConnectorAdmission` umsetzt; gesperrt läuft auch kein Entzug. Erweitert das Entfernen einer Ressource nach Angabe der
Fachdomäne einen Zugang, entfernt die Bibliothek zuerst, was die Ressource gewährt, und behandelt das Löschen als
Erweiterung. Eine Fachdomäne kann Erweiterungen einer Zielbindung zurückhalten oder von einer regelmäßigen Bestätigung
der Zielumgebung abhängig machen, das Zurückhalten auch schon bei der Initialisierung, bevor ein Worker startet; Entzüge
laufen dabei weiter. Ein Auftrag führt allein aus, was die Fachdomäne geändert hat; was im Ziel davon unabhängig
abweicht, legt die Bibliothek ihr zur Entscheidung vor. Für die Fachdomäne `iam` stellt jeder Auftrag den ganzen
Sollzustand her.

```mermaid
sequenceDiagram
  autonumber
  participant FD as Fachdomäne
  participant LIB as ARC-222 Provisionierungsbibliothek
  participant DB as ARC-013 Persistenz
  participant TC as TargetConnector
  participant T as ARC-017 Zielsystem
  FD->>LIB: record(Bedarfe) in der fachlichen Transaktion
  LIB->>DB: Bedarfe, tatsächlicher Vollständigkeitsbeleg, Sollzustand, Auftrag
  LIB->>DB: Auftrag übernehmen mit Lease
  LIB->>DB: freigegebene Bindung und Connector-Version prüfen
  LIB->>FD: ReleaseCheck.current
  FD-->>LIB: RELEASED, SUPERSEDED oder WITHDRAWN
  LIB->>DB: Eigentums- und Bedarfsbelege, offene Sperrgründe
  LIB->>TC: regulärer autorisierter Vorab-Abgleich
  TC-->>LIB: FOUND, ABSENT oder UNREADABLE
  LIB->>LIB: Situation aus aktuellen Fakten und Bedarf bestimmen
  LIB->>LIB: Mindestaktion und reguläre Schreibprüfungen einschließlich Restore-Sperre
  alt zulässige erforderliche Schreibwirkung
    LIB->>DB: offenen Aufruf samt Aufrufkontext an der Schreibsperre der Ressource speichern
    LIB->>TC: apply(WriteOperation)
    TC->>T: Schreibaufruf
    TC-->>LIB: APPLIED, REJECTED, RETRYABLE oder UNKNOWN
    LIB->>DB: offenen Aufruf entfernen, außer bei UNKNOWN
    LIB->>TC: read zur Verifikation oder sicheren Wiederaufnahme
    TC-->>LIB: FOUND, ABSENT oder UNREADABLE
    LIB->>DB: VERIFIED allein bei nachgewiesenem Teil des Auftrags, für iam beim ganzen Sollzustand
  else Situation verweigert Wirkung oder Teil des Auftrags bereits erfüllt
    LIB->>DB: Meldung, Sperre oder VERIFIED ohne Schreiben
  end
```

## Initialisierung und Abschalten — [ARC-103](#arc-103)

Die Bibliotheken starten nicht selbst
([`LH-FA-09`](lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)).
Die Komposition verdrahtet Ports, Typmodule und Konfiguration und ruft dann je Prozess `initialize` ausdrücklich auf;
Konstruktion und Verdrahtung initialisieren nichts, eine Integration ([`ARC-107`](#arc-107), [`ARC-108`](#arc-108)) ruft
den Aufruf beim Start ihres Containers selbst. Vor `READY` weist jede Operation eines Driving Ports außer
`FrameworkLifecycle` und dem Port des Betreibers für fehlerhafte Vermerke ([`ARC-525`](#arc-525)) als erste Prüfung ab,
der Empfang eines Ereignisses antwortet mit Wiederholung, und kein Worker,
Consumer, Versand und kein Schreiben in die Ablage läuft, außer dem Anhängen einer Übergabe durch diesen Port. Module
und Adapter nehmen über `InitializationParticipant` teil, sodass der Kern kein IAM-Modul kennt. Anfrage, Bericht,
Fehlercodes und Fristen stehen in [SPEC-428](specification.md#spec-428--initialisierung-und-abschalten).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> CREATED
    CREATED --> INITIALIZING : initialize
    INITIALIZING --> READY : alle Schritte gelungen
    INITIALIZING --> CREATED : Fehler, nichts wird bedient
    INITIALIZING --> SHUTTING_DOWN : shutdown, nach dem laufenden Schritt
    READY --> SHUTTING_DOWN : shutdown oder erkannter Verlust der Modulbindung
    SHUTTING_DOWN --> CLOSED : laufende Aufrufe beendet oder Frist abgelaufen
  }
```

Spezifikation zum Diagramm: [SPEC-428](specification.md#spec-428--initialisierung-und-abschalten).

Die Schritte laufen in fester Reihenfolge, und der erste Fehler beendet den Aufruf:

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant K as Komposition der Anwendung
  participant L as ARC-103 FrameworkLifecycle
  participant T as Teilnehmer (Module und Adapter)
  participant D as ARC-013 Datenhaltung
  participant A as ARC-097 Ablage (ARC-100)
  participant B as Broker und Workflow-Engine
  participant W as Worker, Versand, Consumer
  rect rgb(241,245,255)
    K->>L: initialize (wahlweise mit Restore-Angabe)
    L->>T: a) Ports und Konfiguration prüfen, ohne Zugriff auf die Datenhaltung
    L->>L: b) Typen registrieren (ARC-001)
    L->>D: c) erreichbar und abgesichert
    L->>A: c) erreichbar, außer abgeschaltet
    opt nichtleere Modulmenge
      L->>D: c) Module binden und unter Transaktionsschutz eintragen
    end
    L-)B: c) verbinden, nicht erreichbar ist kein Fehler
    L->>D: d) nur mit Restore-Angabe: zuerst Merkmal des Brokers (mit Adapter), dann die Schritte des Restores
    L->>D: e) Einstellungen der Installation erfassen
    T->>D: e) Zielbindungen prüfen (Teilnehmer blf-provisioning)
    A->>L: f) Einträge ohne Mandant, dann je Mandant das Löschprotokoll lesen
    L->>D: f) Löschungen anwenden
    L->>T: f) je Mandant das Einschränkungsprotokoll anwenden lassen
    T->>A: f) Einschränkungsprotokoll lesen
    T->>D: f) in Zeitordnung anwenden, ohne Policy
    A->>L: f) Vermerke lesen
    L->>D: f) Übergaben des Betreibers, dann Vermerke anwenden
    T->>D: f) Vertrauensstände abgleichen (Teilnehmer von blf-security)
    L->>D: g) nur mit Restore-Angabe: Prüfoperation der Audit-Ketten
    L->>D: h) Merkmal des Brokers anlegen (mit Restore-Angabe: wenn es fehlt) oder bei der Rückkehr entfernen
    alt Fehler in a) bis h)
      L->>D: eigene Modulbindung nach Rücknahmen freigeben, falls erworben
      L-->>K: InitializationFailed mit Code und Ursache, Zustand CREATED
    else gelungen
      L->>W: danach READY, dann starten und offene Arbeit aufnehmen
      L-->>K: InitializationReport (Ablage, Offenes, Befunde der Restore-Prüfung und der Zielbindungen, Abweichungen, Mandantenlöschungen)
    end
  end
```

- a) **Fehlerfälle.** Fehlende Ports, ungültige Konfiguration, nicht erreichbare Datenhaltung oder Ablage und eine nicht
  absicherbare Verbindung lassen die Initialisierung scheitern. Bereits festgeschriebene, idempotente Schritte bleiben;
  das in ihr angelegte Merkmal des Brokers nimmt die Initialisierung zurück. Das Framework wiederholt nicht selbst und
  beendet den Prozess nicht. Dieselbe Komposition darf erneut aufrufen. Ein
  Befund der Restore-Prüfung ist kein Fehler; er steht im Bericht und im Log
  ([SPEC-482](specification.md#spec-482--ports-der-prüfung-und-aufbewahrung-des-audits) Nr. 5). Nennt die
  Zielkonfiguration ein Ziel mit wirksamer Abbildung nicht, scheitert die Initialisierung
  ([SPEC-453](specification.md#spec-453--zielkonfiguration-und-wahl-des-connectors) Nr. 2). Der Bericht nennt die
  wirksamen Abweichungen der Transportabsicherung, die abweichenden Mindestlängen der Token-Schlüssel und die Mandanten,
  deren Löschung nach einem Restore noch aussteht, und Zielbindungen mit Sperrgrund oder Befund
  ([SPEC-428](specification.md#spec-428--initialisierung-und-abschalten) Nr. 1). Eine fehlende Umsetzung des Connectors
  außerhalb der Fachdomäne `iam` ist ein solcher Befund, kein Fehler
  ([SPEC-675](specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3 b)).
- b) **Broker und Workflow-Engine.** Sind sie nicht erreichbar, wird die Initialisierung dennoch `READY`; Verbindung und
  Prüfung werden nachgeholt, die Outbox puffert, und Prozessinstanzen warten. Zielsysteme, führende Quellen, Aussteller
  und Telemetrie prüft die Initialisierung nicht. Erfüllt ein erreichbarer Broker die Dauerhaftigkeit nicht und ist
  keine Abweichung erklärt, scheitert die Initialisierung; wird die Prüfung nachgeholt, wird bis zu ihrem Gelingen
  nichts versandt oder empfangen. Eine erklärte Abweichung wird bei jeder Initialisierung gemeldet und im Audit der
  Installation erfasst.
- c) **Mehrere Prozesse und Instanzen.** Jeder Prozess wendet an, was seine registrierten Typen und Module verlangen;
  der Kern bindet über den Persistenzport `ModuleUseStore` die deklarierten Artefakte dieser Instanz bis zum
  Abschalten. Im Fehlerfall gibt er die Bindung nach seinen Rücknahmen frei. Jeder schreibfähige Transaktionseinstieg
  prüft seine eigene Bindung und hält den Schutz bis Commit oder Rollback. Ein Betreiberwerkzeug mit der
  Moduldeklaration kann ein Artefakt allein unter ausschließlichem Schutz austragen, wenn der installierte Stand
  seine Tabellen einschließlich Altlayouts vollständig zuordnet und alle leer sind. Bei fehlender Zuordnung bleibt
  das Modul eingetragen. Mit leerer Modulmenge entfällt die Bindung. Ein gescheiterter Start darf aus `CREATED`
  erneut binden. Ein erkannter Bindungsverlust nach `READY` leitet das Abschalten ein. Gleichzeitige Initialisierungen
  wirken je Datensatz einmal
  ([SPEC-428](specification.md#spec-428--initialisierung-und-abschalten) Nr. 5 und Nr. 8).
- d) **Abschalten.** `shutdown` nimmt keine neuen Aufrufe und keine neue Arbeit an und lässt Laufendes bis zur Frist
  enden; Offenes wird später erneut aufgenommen. Erneut initialisiert wird nur eine neue Komposition.

## Security Architecture und Threat Modeling

Assets (A-01 bis A-20), Trust Boundaries (TB-01 bis TB-18) und Datenflüsse (DF-01 bis DF-29) sind in
[SPEC-112](specification.md#spec-112--threat-model-scope-assets-datenflüsse-und-trust-boundaries) und
[SPEC-115](specification.md#spec-115--supply-chain-flüsse-und-risikoregister) definiert; diese Sicht führt sie nicht
ein, sondern zeigt die Flüsse und nennt je Fluss die Boundary der Spezifikation. TB-07 ist keine Prozessisolierung
([SPEC-112](specification.md#spec-112--threat-model-scope-assets-datenflüsse-und-trust-boundaries)).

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
    AU -->|"DF-29 (TB-18)"| KP["Schlüsselverwaltung der Prüfpunkte (AuditKeyProvider)"]
    C -->|"DF-28 (TB-17)"| OT["ARC-058 Observability-Port, Adapter zum ARC-012 Collector"]
    D -->|"DF-06 (TB-04)"| WK["ARC-007 Worker"]
    D -->|"DF-06 (TB-04)"| RLY["ARC-057 Outbox-Relay"]
    RLY -->|"DF-26 (TB-07), nur ohne Messaging-Adapter"| LC["Verbraucher der Komposition (LocalEventConsumer)"]
    WK --> W["ARC-004 Prozess, ARC-005 Provisioning"]
    W <-->|"DF-27 (TB-16)"| WE["ARC-015 Workflow Engine"]
    W --> PT["ARC-049 Provisionierungs-Port"]
    PT --> CN["ARC-050 bis ARC-054, ARC-074, ARC-114 Connector"]
    CN -->|"DF-07 (TB-05)"| T["ARC-017 Zielsystem"]
    OA["ARC-055 OIDC-Adapter"] -->|"DF-17 (TB-10)"| IP["ARC-016 Identity Provider: Discovery, JWKS"]
    C -->|"DF-18 (TB-11)"| PS["ARC-061 Pseudonymisierung"]
    PS -->|"DF-18 (TB-11), Schlüsselsatz des Mandanten"| KM["ARC-062 Schlüsselverwaltung (hinter dem Port)"]
    PS -->|"DF-05 (TB-04)"| D
    C -->|"DF-19 (TB-11), Suchschlüssel"| KM
    BT["Betreiber über die Anwendung"] -->|"DF-20, DF-22 (TB-12)"| OPS["ARC-090 Betreiber-Eingänge"]
    BT -->|"DF-33 (TB-12)"| EM["ARC-117 Notfallentzug des Betreibers"]
    CL["Client oder Proxy über die TLS-Terminierung der Anwendung"] -->|"DF-31 (TB-20)"| PV["ARC-115 Nachweisprüfung"]
    PV -->|"DF-32 (TB-21)"| SQ["ARC-119 Statusquelle"]
    PV --> C
    FQ["ARC-099 Führende Quelle"] -->|"DF-21 (TB-13)"| QA["ARC-094 CSV-Adapter, ARC-113 SuccessFactors-Adapter"]
    QA --> QL["ARC-093 Lauf der Quelle"]
    C -->|"DF-23 (TB-14)"| PO["ARC-082 Policy-Port: Umsetzung der Policy"]
    C -->|"DF-24 (TB-15), auch zurück beim Restore"| AA["ARC-102 Adapter der Ablage (hinter ARC-097)"]
    AA -->|"DF-24 (TB-15)"| AX["ARC-100 Datenbank der Ablage"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Spezifikation zum Diagramm:
[SPEC-112](specification.md#spec-112--threat-model-scope-assets-datenflüsse-und-trust-boundaries).

Das Diagramm zeigt **logische** Flüsse; in einer JVM laufen B/C/E im selben Prozess, bei auf Services verteilter
Anwendung kommt TB-06 für Netzwerk- und Brokergrenzen hinzu. Die Mandantengrenze ist keine Trust Boundary des Netzes,
sondern eine Prüfung im Use Case ([`ARC-071`](#arc-071)) und eine Bedingung in jedem Zugriff der Persistenz
([`ARC-072`](#arc-072)); sie liegt innerhalb von TB-04. DF-21 trägt Personendaten, deren Werte das Framework als
unvertraut prüft. TB-14 betrifft eine eigene Umsetzung der Policy, auch außerhalb des Prozesses.

DF-26 gibt es nur ohne Messaging-Adapter: Der Verbraucher ist Code der Anwendung in der gemeinsamen JVM (TB-07), die
Hülle trägt die Mandantenkennung, keine Attributwerte und keine Urheber, einen Sicherheitskontext trägt sie nicht.
DF-27 bis DF-29 führen aus dem Framework zu Systemen des Betreibers (Workflow-Engine, Collector, Schlüsselverwaltung der
Prüfpunkte); an die Engine gehen allein Kennungen (`ProcessExecutionRef`), an den Collector Signale mit Kennungen und
an die Schlüsselverwaltung die zu signierenden Bytes.

### Data Flow Diagram — Betrieb mit Messaging-Adapter

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    S1["ARC-002 Object-Komponente"] --> RLY2["ARC-057 Outbox-Relay"]
    RLY2 -->|"MessagePublisher (ARC-104)"| MA1["ARC-105 oder ARC-106 Messaging-Adapter"]
    MA1 -->|"DF-08 (TB-06), Ereignis mit Mandantenkennung, ohne Urheber"| M["ARC-014 Broker"]
    S1 --> AU2["ARC-056 Audit-Komponente"]
    M -->|"DF-09 (TB-06)"| MA2["Consumer in ARC-105 oder ARC-106"]
    MA2 -->|"MessageIntakePort"| S2["Verarbeitung: setzt den Mandantenkontext aus dem Ereignis"]
    K["ARC-019 Katalog / Snapshot-Abruf"] -->|"DF-10 (TB-03/TB-06)"| S2
    S2 -->|"Rolle recalculation"| CA2["ARC-003 Calculation-Komponente"]
    S2 -->|"Rolle process"| PR2["ARC-004 Process-Komponente: Auslöser und Warten"]
    S1 -->|"Auftrag im Commit, nicht über den Broker"| PV2["ARC-005 Provisioning-Komponente"]
    PV2 --> PT2["ARC-049 Provisionierungs-Port"]
    PT2 --> CN2["ARC-050 bis ARC-054, ARC-074, ARC-114 Connector"]
    CN2 -->|"DF-11 (TB-05)"| X["ARC-017 Zielsystem"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Der Empfang führt allein zu den Verbraucherrollen `recalculation` und `process` und, wenn die Komposition Verbraucher
ausdrücklich erklärt, `consumer`
([SPEC-429](specification.md#spec-429--messaging-port-vertrag-und-adapter) Nr. 5 d),
[SPEC-492](specification.md#spec-492--zustellung-ohne-messaging-adapter) Nr. 8). Provisionierungsaufträge entstehen
im Commit der Änderung, nicht aus einer Nachricht.

### Data Flow Diagram — Externe Entscheidung und Provisionierungsbibliothek

Vertrauensgrenzen liegen an den Ports zu [`ARC-220`](#arc-220) und [`ARC-221`](#arc-221) und am Connector-Vertrag von
[`ARC-223`](#arc-223). An `ConnectorAdmission` liegt eine Vertrauensgrenze zur Quelle des Betreibers: Wer sie ändert,
kann einen gesperrten Connector zulassen. Eine Zielbindung erhält er dadurch nicht; sie braucht weiter die Freigabe
durch zwei Personen. Die Flüsse und Grenzen führt
[SPEC-112](specification.md#spec-112--threat-model-scope-assets-datenflüsse-und-trust-boundaries).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    PEP["ARC-220 Enforcement Point"] -->|"DF-131 (TB-120)"| DEC["ARC-215 Entscheidungskomponente"]
    PEP -->|"DF-134 (TB-120)"| ENF["ARC-217 Durchsetzung"]
    SQ["ARC-221 Quelle"] -->|"DF-132 (TB-121)"| SIG["ARC-216 Sicherheitsinformationen"]
    SIG --> DEC
    INV["ARC-218 Invalidierung"] -->|"DF-133 (TB-122)"| PEP
    DEC -->|"DF-05 (TB-04)"| D[("ARC-013 Persistenz")]
    ENF -->|"DF-05 (TB-04)"| D
    INV -->|"DF-05 (TB-04)"| D
    WS["ARC-219 Wiederanlaufschutz"] -->|"DF-24 (TB-15)"| AA["ARC-102 Adapter der Ablage"]
    LIB["ARC-222 Provisionierungsbibliothek"] -->|"DF-05 (TB-04)"| D
    LIB --> TC["ARC-223 TargetConnector"]
    LIB -->|"DF-136 (TB-124)"| ADM["Quelle des Betreibers: Zulassung (ARC-223)"]
    TC -->|"DF-135 (TB-123)"| T["ARC-017 Zielsystem"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

### Security Invariants

Die Invarianten sind keine eigenen Anforderungen der Sicht; die Tabelle ordnet jeder die Komponente und die Festlegung
zu ([`LH-FA-14`](lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[`LH-FA-15`](lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)).

| Invariante | Komponente | Festlegung |
| --- | --- | --- |
| Aktivierung eines Regelpakets nur nach Digest-Prüfung und zwei Unterschriften verschiedener Personen, gebunden an Installation und Mandant; kein früherer Stand wird erneut aktiv | [`ARC-025`](#arc-025) | [SPEC-041](specification.md#spec-041--regelpaket-freigabenachweis), [SPEC-044](specification.md#4-fehler-codes-und-logging-felder), [SPEC-045](specification.md#4-fehler-codes-und-logging-felder) |
| Freigaben werden nur gegen einen im Audit erfassten Stand der Freigeberschlüssel geprüft | [`ARC-025`](#arc-025) | [SPEC-336](specification.md#spec-336--übernahme-der-freigeberschlüssel) |
| Ein Nachweis außer OIDC gilt allein mit Besitznachweis an der Verbindung, mit einer an den Aufruf gebundenen Assertion eines Proxys oder als Bearer gekennzeichnet; ein Zertifikat aus einem Header allein gilt nie | [`ARC-115`](#arc-115) | [SPEC-549](specification.md#spec-549--gemeinsamer-prüfweg-der-nachweisprofile), [SPEC-550](specification.md#spec-550--profil-x509-mit-mtls), [SPEC-553](specification.md#spec-553--proxy-weiterleitung-und-attestierung) |
| Anker und Bündel gelten allein aus einer freigegebenen Fassung: im Mandanten mit Vorschlag und Freigabe verschiedener Personen, in der Installation mit der Freigabe eines anderen Principals über einen Schlüssel der Allowlist; Restore, Cache und eine ältere Konfiguration machen keinen entfernten Anker wieder gültig | [`ARC-116`](#arc-116) | [SPEC-554](specification.md#spec-554--vertrauenskonfiguration), [SPEC-557](specification.md#spec-557--vertrauens--und-sperrstände-in-der-ablage-und-bestätigung-nach-restore) |
| Ein Notfallentzug des Security Officers wirkt allein in seinem Mandanten, über mehrere Mandanten wirkt allein der des Betreibers; ein Notfallentzug sperrt und hebt nichts auf | [`ARC-117`](#arc-117) | [SPEC-556](specification.md#spec-556--notfallentzug) |
| Ein Kontext mit `proof` gilt an jedem Driving Port allein, solange er jünger als die Grenze der Neubewertung ist und keine Sperre trifft; eine Sperre wirkt auf den nächsten Aufruf einer bestehenden Verbindung | [`ARC-115`](#arc-115), [`ARC-116`](#arc-116) | [SPEC-555](specification.md#spec-555--widerruf-status-und-zeitgrenzen) |
| Verifizierter Principal-Kontext; jeder Zugriff wird im Use Case über den Policy-Port entschieden, außer in den Ausnahmen nach [SPEC-382](specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 5; sonst wird ohne Erlaubnis und bei nicht auswertbarer Policy verweigert | [`ARC-026`](#arc-026), [`ARC-082`](#arc-082) | [SPEC-042](specification.md#spec-042--security-context), [SPEC-126](specification.md#spec-126--zugriffsentscheidung-und-geschützte-attribute), [SPEC-382](specification.md#spec-382--policy-port-und-autorisierungsschritt) |
| Deklarative Regeln ohne Kundencode, unter Budget | [`ARC-026`](#arc-026) | [SPEC-043](specification.md#spec-043--engine-limits), [SPEC-119](specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 4 |
| Connectoren mit minimalen Rechten, Zieldaten unvertraut; die technische Identität gilt als Administrator ihres Bereichs ([SPEC-212](specification.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers)) | [`ARC-049`](#arc-049) bis [`ARC-054`](#arc-054), [`ARC-074`](#arc-074) | [SPEC-119](specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 5, [SPEC-137](specification.md#spec-137--gemeinsamer-connector-vertrag), [SPEC-141](specification.md#spec-141--zugangsdaten-transportabsicherung-und-redaction), [SPEC-212](specification.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers) |
| Verweise auf ehemalige Konten werden allein auf ausdrücklichen, erlaubten Aufruf entfernt, mit Zugangsdaten, die von denen der Provisionierung getrennt sind, allein in den vom Betreiber festgelegten Basen und auditiert | [`ARC-112`](#arc-112), [`ARC-052`](#arc-052) | [SPEC-501](specification.md#spec-501--ldap-verweise-auf-ehemalige-konten-finden-und-entfernen) |
| Audit und Telemetrie getrennt, keine Secrets in Logs, Traces, Decision Traces | [`ARC-026`](#arc-026), [`ARC-056`](#arc-056), [`ARC-058`](#arc-058) | [SPEC-029](specification.md#spec-029--decision-trace), [SPEC-123](specification.md#spec-123--audit-ereignis), [SPEC-132](specification.md#spec-132--telemetrie-export) |
| Manipulation am Audit-Speicher wird über die Kette und signierte Prüfpunkte erkannt; ein Restore wird als ausgewiesene Lücke von Manipulation unterschieden | [`ARC-056`](#arc-056) | [SPEC-123](specification.md#spec-123--audit-ereignis), [SPEC-207](specification.md#3-defaults-und-konstanten), [SPEC-222](specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel) |
| Replay ohne zusätzliche Berechtigung, authentisierte Service-Identitäten | [`ARC-026`](#arc-026) | [SPEC-053](specification.md#spec-053--abdeckungsmatrix-der-kompositionen), [SPEC-057](specification.md#spec-057--security-testkatalog-und-erwartete-orakel) |
| Threat-Model-Review bei neuen Flüssen, Rechten, Operatoren oder Boundaries | [`ARC-024`](#arc-024) | [SPEC-040](specification.md#spec-040--security-impact-record), [SPEC-056](specification.md#spec-056--risikoakzeptanz-und-ausnahmeregel), [SPEC-114](specification.md#spec-114--security-review-prozess) |
| Discovery und JWKS nur vom konfigurierten Issuer, Tokens ohne verifizierten Schlüssel abgewiesen | [`ARC-055`](#arc-055) | [SPEC-091](specification.md#spec-091--inbound-oidc-vertrauensgrenze), [SPEC-112](specification.md#spec-112--threat-model-scope-assets-datenflüsse-und-trust-boundaries) |
| Entscheidung über quarantänierte und verworfene Aufträge nur mit ausdrücklicher Berechtigung, auditiert | [`ARC-005`](#arc-005), [`ARC-006`](#arc-006) | [SPEC-119](specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 3, [SPEC-123](specification.md#spec-123--audit-ereignis), [SPEC-126](specification.md#spec-126--zugriffsentscheidung-und-geschützte-attribute) |
| Eine Sicherheitssperre hebt nur der Security Officer auf, und weder der auslösende Principal noch dieselbe Person noch die gesperrte Identität selbst, auch nicht über eine verantwortete Dienstidentität | [`ARC-059`](#arc-059), [`ARC-006`](#arc-006), [`ARC-089`](#arc-089) | [SPEC-202](specification.md#spec-202--rollen-und-freigaben) Nr. 8, [SPEC-224](specification.md#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge) Nr. 4 |
| Der Grund der Deaktivierung erreicht kein Zielsystem, kein Log und keine Fehlermeldung | [`ARC-059`](#arc-059), [`ARC-049`](#arc-049), [`ARC-058`](#arc-058) | [SPEC-225](specification.md#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund) Nr. 5, [SPEC-227](specification.md#spec-227--audit-datenschutz-und-fehlerklassen-des-lebenszyklus) Nr. 2 |
| Der Klartext eines pseudonymisierten Attributs steht nur im Speicher der Operation und im gesiegelten Tresor, nie in Objektzustand, Version, Ereignis, Auftrag, Export, Audit, Log oder Fehlerantwort | [`ARC-061`](#arc-061), [`ARC-056`](#arc-056), [`ARC-058`](#arc-058) | [SPEC-235](specification.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge) Nr. 5, [SPEC-123](specification.md#spec-123--audit-ereignis), [SPEC-128](specification.md#spec-128--logfelder) |
| Die Rückführung geschieht nur berechtigt, auf Anforderung mit Freigabe durch einen anderen Principal, mit Identitätsverwaltung eine zweite Person, im Auftrag nur für Attribute der Abbildung, im Migrationsauftrag eines Wechsels des Schlüssels, und ist immer auditiert | [`ARC-061`](#arc-061), [`ARC-006`](#arc-006), [`ARC-005`](#arc-005) | [SPEC-239](specification.md#spec-239--rückführung), [SPEC-123](specification.md#spec-123--audit-ereignis), [SPEC-348](specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 3 |
| Werte berechneter Attribute, in die ein Attribut eines gelöschten Objekts allein über Berechnungen einging, stehen nach dem Ende ihrer Neuberechnung in keiner Version und in Aufträgen nur, solange ein Entzug sie braucht | [`ARC-003`](#arc-003), [`ARC-002`](#arc-002), [`ARC-005`](#arc-005) | [SPEC-998](specification.md#spec-998--tilgung-berechneter-werte-nach-dem-löschen), [SPEC-999](specification.md#spec-999--berechnete-werte-gelöschter-objekte-in-provisionierungsaufträgen) Nr. 3 |
| Ohne Schlüssel oder Tresor scheitert die Mutation, ohne Klartext-Fallback | [`ARC-061`](#arc-061), [`ARC-062`](#arc-062) | [SPEC-236](specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor) Nr. 5 |
| Ein Typmodul enthält nur Daten und keine Logik, außer der beim Übersetzen erzeugten Beschreibung seiner Typen; Typen entstehen nicht zur Laufzeit; ein freigegebener Typ wird nur erweitert, nie verändert | [`ARC-063`](#arc-063), [`ARC-001`](#arc-001) | [SPEC-253](specification.md#spec-253--typdeklaration-und-registrierung) Nr. 1, Nr. 4, Nr. 8 und Nr. 13, [SPEC-019](specification.md#6-externe-verträge) |
| Der Persistenzadapter führt nie DDL aus; die abgeleitete Schemadatei ist ein Artefakt, kein Eingriff in die Datenbank | [`ARC-064`](#arc-064) | [SPEC-256](specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) |
| Aufrufe der Ports tragen den Mandantenkontext, mit den Ausnahmen für Betreiber-Eingänge, Mandantenverwaltung, Installation, Initialisierung, die Fortsetzung eines Prozesses und den Empfang von Nachrichten; fehlt ein verlangter Kontext oder ist er mehrdeutig, wird der Aufruf vor jedem Zugriff abgewiesen; ein nicht aus einem verifizierten Claim genommener Mandant gilt allein für einen dafür ausgewiesenen Principal | [`ARC-071`](#arc-071), [`ARC-026`](#arc-026) | [SPEC-042](specification.md#spec-042--security-context), [SPEC-126](specification.md#spec-126--zugriffsentscheidung-und-geschützte-attribute), [SPEC-300](specification.md#spec-300--mandantenkontext-und-isolation) Nr. 3 |
| Jede Abfrage und Mutation der Persistenz ist auf den Mandanten des Aufrufs beschränkt; ein Objekt eines anderen Mandanten verhält sich wie nicht vorhanden, eine mandantenübergreifende Abfrage oder Relation gibt es nicht | [`ARC-072`](#arc-072), [`ARC-002`](#arc-002) | [SPEC-078](specification.md#spec-078--port-contract-fixture) |
| Audit-Kette, Prüfpunkte, Signaturschlüssel der Prüfpunkte, Löschprotokoll, Schlüsselsatz und Tresor gehören je einem Mandanten; ein Mandant verändert die Kette eines anderen nicht | [`ARC-056`](#arc-056), [`ARC-061`](#arc-061), [`ARC-062`](#arc-062) | [SPEC-123](specification.md#spec-123--audit-ereignis), [SPEC-222](specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel), [SPEC-235](specification.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge) Nr. 5 |
| Beim Löschen eines Mandanten werden die Schlüssel der Pseudonymisierung vernichtet, bevor er als gelöscht gilt; der Schlüssel zur Prüfung seiner Prüfpunkte bleibt bis zum Ablauf der Audit-Aufbewahrung seiner Ereignisse erhalten | [`ARC-056`](#arc-056), [`ARC-062`](#arc-062), [`ARC-073`](#arc-073) | [SPEC-222](specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel), [SPEC-235](specification.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge) Nr. 5, [SPEC-301](specification.md#spec-301--mandantenverwaltung) |
| Die Berechtigung zur Mandantenverwaltung gibt keinen Zugriff auf Mandantendaten; ein gesperrter Mandant weist alle Aufrufe in ihm ab; jede Verwaltungsoperation ist auditiert | [`ARC-073`](#arc-073), [`ARC-006`](#arc-006), [`ARC-056`](#arc-056) | [SPEC-123](specification.md#spec-123--audit-ereignis), [SPEC-126](specification.md#spec-126--zugriffsentscheidung-und-geschützte-attribute), [SPEC-301](specification.md#spec-301--mandantenverwaltung) |
| Ein Principal im Mandantenkontext kann nur den eigenen Mandanten sperren, kein anderer Übergang steht ihm offen; die Berechtigung teilt die Policy des Mandanten zu, Deny-by-default | [`ARC-073`](#arc-073), [`ARC-006`](#arc-006), [`ARC-071`](#arc-071) | [SPEC-301](specification.md#spec-301--mandantenverwaltung), [SPEC-302](specification.md#spec-302--fehlercodes-des-mandantenkontexts-und-der-mandantenverwaltung) |
| Eine Zuweisung entsteht nur über die Zuweisungsschranke; bei genehmigungspflichtiger Rolle nur aus einer genehmigten Anfrage, auch für den Regelkatalog | [`ARC-076`](#arc-076) | [`LH-FA-39`](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) |
| Eine Rolle mit Rechten in einem Ziel mit Identitäten auf einer Mehrnutzerklasse ([SPEC-452](specification.md#spec-452--abbildung-eines-ziels-schema)) oder an einen Service-Account der Identität ist genehmigungspflichtig; weder die Freigabe von Rollenänderung oder Abbildung noch das Zuordnen eines Service-Accounts lässt eine solche Rolle mit nicht genehmigter Zuweisung entstehen | [`ARC-076`](#arc-076), [`ARC-075`](#arc-075), [`ARC-095`](#arc-095), [`ARC-096`](#arc-096) | [`LH-FA-39`](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [SPEC-309](specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 8 |
| Allein der Betreiber erklärt, dass an einem Ziel jeder Kubernetes-Benutzer bzw. jede Vault-Entity genau einer Person oder einem Programm gehört; ohne Erklärung gilt die Genehmigungspflicht | [`ARC-090`](#arc-090), [`ARC-096`](#arc-096) | [`LH-FA-05`](lastenheft.md#lh-fa-05--provisionierung), [SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 7 |
| Einem Konto eines Programms mit Verwaltungsrechten wird weder zugeordnet noch wird es aktiviert; Entzug und Deaktivieren wirken, soweit das Ziel sie nicht verweigert ([SPEC-212](specification.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers)) | [`ARC-095`](#arc-095), [`ARC-005`](#arc-005) | [`LH-FA-25`](lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), [SPEC-450](specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) Nr. 2 f) |
| Eine Beziehung der Art eines wirksamen Angebots entsteht auf jedem Weg nur nach der Zugriffsschranke; ein Angebot ändert sich nur mit einer zweiten Person | [`ARC-109`](#arc-109) | [SPEC-423](specification.md#spec-423--zugriffsangebote-definition-und-freigabe), [SPEC-424](specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung) |
| Der Bestellkatalog zeigt nur Zulässiges mit festen Feldern und sagt ohne Leserecht nichts über den Stand anderer | [`ARC-110`](#arc-110) | [SPEC-413](specification.md#spec-413--auswahl-der-beantragbaren-rollen) |
| Eine Vertretung ist befristet, nicht weitergebbar, gibt Leserecht allein für Anfragen, die gerade in Vertretung entschieden werden dürfen, und braucht eine eigene Erlaubnis; niemand zählt in einer Anfrage doppelt | [`ARC-111`](#arc-111), [`ARC-077`](#arc-077) | [SPEC-412](specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren), [SPEC-310](specification.md#spec-310--zugriffsanfragen-und-genehmigung) Nr. 4 c) |
| Eine Zugriffsanfrage entscheidet nur, wer für die offene Stufe bestimmt ist oder eine solche Person vertritt und wem die Policy es ausdrücklich erlaubt, und weder Antragsteller noch Begünstigter, auch nicht über einen anderen Principal derselben Person; ohne Zustimmungen aller Stufen wird keine Anfrage ausgeführt | [`ARC-077`](#arc-077), [`ARC-089`](#arc-089), [`ARC-111`](#arc-111) | [`LH-FA-39`](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [`LH-FA-24`](lastenheft.md#lh-fa-24--providerneutrale-authentisierung), [SPEC-348](specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) |
| Benennung als Prüfender, Verantwortung für eine Rolle, Vorgesetztenverhältnis und Systemrolle allein berechtigen weder zum Handeln noch zum Lesen; ohne Erlaubnis der Policy liest und zieht nur der Antragsteller die eigene Anfrage zurück | [`ARC-006`](#arc-006), [`ARC-077`](#arc-077) bis [`ARC-079`](#arc-079) | [`LH-FA-06`](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [`LH-FA-39`](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [`LH-FA-42`](lastenheft.md#lh-fa-42--rezertifizierung) |
| Eine Änderung der Rollendefinition wirkt erst nach der Freigabe durch eine zweite Person, deren Identitäten die Rolle weder tragen noch offen angefragt haben | [`ARC-075`](#arc-075), [`ARC-076`](#arc-076), [`ARC-089`](#arc-089) | [`LH-FA-38`](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) |
| Eine Rezertifizierungskampagne mit automatischem Entzug startet erst mit Zustimmung einer zweiten Person zu genau dem Umfang, dessen Prüfsumme sie aus der Vorschau nennt, nur wenn bei der Zustimmung über jede Position ein benannter Prüfender entscheiden darf, und eine angelegte Kampagne wird nicht geändert | [`ARC-079`](#arc-079), [`ARC-089`](#arc-089) | [`LH-FA-42`](lastenheft.md#lh-fa-42--rezertifizierung), [SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 7 |
| Eine Kampagne, deren Frist in einer Mandantensperre lag oder die im Stand eines angegebenen Restores bestand, entzieht nicht automatisch; danach angelegte entziehen, und eine gleichzeitig ohne Angabe gestartete Instanz kann vorher entziehen | [`ARC-079`](#arc-079), [`ARC-081`](#arc-081), [`ARC-073`](#arc-073) | [`LH-FA-42`](lastenheft.md#lh-fa-42--rezertifizierung), [SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 8 |
| Funktionstrennung gilt je Person; gleichzeitige Zuweisungen unverträglicher Rollen und Benennungen umgehen die Prüfung nicht; eine Ausnahme ist befristet, nicht vom Begünstigten genehmigt, und wer sie genehmigt, weist die Rolle nicht zu | [`ARC-076`](#arc-076), [`ARC-078`](#arc-078) | [`LH-FA-40`](lastenheft.md#lh-fa-40--funktionstrennung-sod) |
| Berechtigungsberichte enthalten nur Daten des Mandanten des Aufrufs; Berichte und Prüfende einer Rezertifizierung sehen bei pseudonymisierten Attributen nur Pseudonyme; Principals erscheinen nur mit Leserecht auf die Zuordnungen, eine weitere Identität der Person nur mit Leserecht auf ihren Bericht | [`ARC-079`](#arc-079), [`ARC-080`](#arc-080), [`ARC-072`](#arc-072), [`ARC-061`](#arc-061) | [`LH-FA-42`](lastenheft.md#lh-fa-42--rezertifizierung), [`LH-FA-43`](lastenheft.md#lh-fa-43--berechtigungsberichte) |
| Eine externe Entscheidung gilt allein für den registrierten Enforcement Point, Zugriff, Subjekt, Ressource und Aktion, für die sie ausgestellt ist; eine Information außer `VALID`, eine nicht unterstützte Pflichtauflage und eine nicht auswertbare Policy ergeben keine Erlaubnis | [`ARC-215`](#arc-215), [`ARC-216`](#arc-216), [`ARC-217`](#arc-217) | [SPEC-647](specification.md#spec-647--entscheidungsanfrage-und-entscheidung), [SPEC-648](specification.md#spec-648--entscheidungsmodell-und-auswertung), [SPEC-650](specification.md#spec-650--auflagen) |
| Eine Änderung, die eine Erlaubnis tragen könnte, invalidiert sie vor ihrem Commit; kein älterer Bericht hebt eine Invalidierung auf, und eine Erlaubnis wirkt spätestens bis zu ihrer Gültigkeitsgrenze | [`ARC-217`](#arc-217), [`ARC-218`](#arc-218) | [SPEC-652](specification.md#spec-652--enforcement-points-und-lebenszyklus-des-zugriffs), [SPEC-653](specification.md#spec-653--invalidierung-neubewertung-und-maßnahmen) |
| Nach einem angegebenen Restore entsteht keine externe Freigabe vor der Freigabe der Sperre; Epoche und Modellstand der Ablage verhindern den Rückfall | [`ARC-219`](#arc-219), [`ARC-103`](#arc-103) | [SPEC-655](specification.md#spec-655--ablage-neustart-restore-und-sperre-externer-freigaben) |
| Eine Schutzoperation wirkt allein einschränkend und allein im Mandanten des Aufrufs | [`ARC-219`](#arc-219) | [SPEC-654](specification.md#spec-654--schutzoperation), [`LH-FA-61`](lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) |
| Eine Quelle erweitert nie ihre eigene Bindung | [`ARC-216`](#arc-216), [`ARC-221`](#arc-221) | [SPEC-649](specification.md#spec-649--quellen-und-sicherheitsinformationen), [`LH-FA-60`](lastenheft.md#lh-fa-60--generische-trust-infrastruktur) |
| Die Provisionierungsbibliothek erzwingt die Mindestaktion der aktuellen belegten Situation. Freigegebene Connector-Identität und -Version, Verwaltungsbereich, Eigentum bzw. die ausdrücklich zulässige Erstübernahme und verwaltete Felder begrenzen jede Schreibwirkung; nach unbekanntem Ausgang ist der Nachweis sicherer Fortsetzung erforderlich, für einen Entzug der Beleg, dass seine Wiederholung wirkungsgleich ist | [`ARC-222`](#arc-222), [`ARC-223`](#arc-223) | [SPEC-675](specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche), [SPEC-677](specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre), [`LH-FA-62`](lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) |
| Eine Gleichheitsauswahl über ein pseudonymisiertes Attribut braucht eine eigene Berechtigung, jeder Aufruf, auch ein abgewiesener, ist ohne den gesuchten Wert auditiert, und der Suchwert steht nie in der Adresse einer Anfrage | [`ARC-006`](#arc-006), [`ARC-061`](#arc-061), [`ARC-056`](#arc-056), [`ARC-007`](#arc-007) | [SPEC-238](specification.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen) Nr. 3 a) und e) |
| Kein Abgleichsmerkmal, keine externe Kennung und kein Name eines Zielobjekts entsteht aus einem pseudonymisierten Attribut, und die Policy erhält vor dem Speichern weder dessen Klartext noch seine Form | [`ARC-005`](#arc-005), [`ARC-006`](#arc-006), [`ARC-061`](#arc-061) | [`LH-FA-33`](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [SPEC-382](specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 1 h), [SPEC-452](specification.md#spec-452--abbildung-eines-ziels-schema) Nr. 2 j) |
| Nach einem Restore ist ein wiedergekehrter gelöschter Mandant vor der ersten Anfrage gesperrt und bleibt es, bis er entfernt ist; die übrigen werden bedient | [`ARC-073`](#arc-073), [`ARC-097`](#arc-097), [`ARC-103`](#arc-103) | [`LH-FA-37`](lastenheft.md#lh-fa-37--mandantenverwaltung), [SPEC-301](specification.md#spec-301--mandantenverwaltung) Nr. 7 |
| Über einen Auftrag zu einer Identität der eigenen Person entscheidet niemand selbst; eine offene Änderung Gesperrter oder Ausgetretener wird nicht freigegeben | [`ARC-089`](#arc-089) | [SPEC-119](specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 3 e), [SPEC-348](specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 12 |
| Zum Active Directory nur Verbindungen mit Transportabsicherung; das Framework setzt dort kein Passwort | [`ARC-074`](#arc-074) | [`LH-RB-16`](lastenheft.md#lh-rb-16--active-directory-zugriff), [`LH-FA-44`](lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel) |
| Welche Identität ein Principal ist, bestimmt allein die Zuordnung des Frameworks; mit eingebundener Identitätsverwaltung verlangen entscheidende Handlungen eine aktive Identität einer Person, ohne sie entfällt das bei Aufträgen, Rückführung und Zielkonfiguration | [`ARC-089`](#arc-089) | [SPEC-346](specification.md#spec-346--zuordnung-der-principals) Nr. 3, [SPEC-348](specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 2 und Nr. 3 |
| Änderungen zu Gunsten der eigenen Person werden abgewiesen, auch über die Urheber einer Verarbeitung, im Umfang der jeweiligen Umsetzung; Ausnahmen, darunter eine von anderen genehmigte Zuweisung und die Freigabe eines Regelpakets oder einer Zieländerung mit einer zweiten Person und für Zustimmende die Rechte allein an der begünstigten Identität und der beantragten Beziehung, lassen eine Begünstigung zu | [`ARC-085`](#arc-085), [`ARC-086`](#arc-086), [`ARC-076`](#arc-076) | [`LH-FA-50`](lastenheft.md#lh-fa-50--berechtigungsmodell), [SPEC-309](specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 3, [SPEC-386](specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute), [SPEC-402](specification.md#spec-402--urheber-erzeuger-causes-und-träger), [SPEC-404](specification.md#spec-404--eigene-vorteile-durch-konten-und-zuordnungen-in-zielen) Nr. 2 und Nr. 10, [SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme) Nr. 10, [SPEC-425](specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte) Nr. 3 f) bis h) |
| Ein Prozess wirkt nur mit der abschließenden Befehlsmenge eines freigegebenen Stands und handelt nicht als eigener Principal | [`ARC-087`](#arc-087), [`ARC-004`](#arc-004) | [SPEC-005](specification.md#spec-005--prozessdefinition), [SPEC-401](specification.md#spec-401--befehle-eines-prozesses) |
| Konfiguration und angehaltener Lauf einer führenden Quelle wirken erst mit Freigabe; Beteiligte erhalten keine Werte zu eigenen Gunsten | [`ARC-093`](#arc-093) | [SPEC-356](specification.md#spec-356--führende-quelle-konfiguration-abbildung-und-freigabe), [SPEC-360](specification.md#spec-360--schutzschwellen-angehaltene-läufe-freigabe-und-verfall), [SPEC-361](specification.md#spec-361--beteiligte-und-zurückgehaltene-werte) |
| Orte, Gegenstellen und Zugangsdaten legt allein der Betreiber fest; abweichende Gegenstellen erhalten weder Verbindung noch Zugangsdaten | [`ARC-090`](#arc-090), [`ARC-070`](#arc-070) | [SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) |
| Abbildung und Einschalten der Erstübernahme wirken erst mit Freigabe durch einen anderen Principal, mit Identitätsverwaltung eine zweite Person | [`ARC-096`](#arc-096) | [SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme) Nr. 6 |
| Ein nicht verwaltetes Zielobjekt ändert ein Auftrag nur nach Zuordnung, Erstübernahme oder Nachweis der eigenen Anlage | [`ARC-095`](#arc-095), [`ARC-005`](#arc-005) | [SPEC-364](specification.md#spec-364--zuordnen-ausnehmen-und-aufheben), [SPEC-365](specification.md#spec-365--erstübernahme-und-schutz-des-abgleichsmerkmals) |
| Aus ruhenden Beziehungen folgt nichts Gewährendes, Verbote wirken weiter | [`ARC-092`](#arc-092) | [SPEC-340](specification.md#spec-340--ruhende-beziehungen) |
| Löschungen, Sperrvermerke und Ausnehmungen, die in der Ablage stehen, überstehen einen Restore, solange sie angebunden ist; ein Eintrag, der beim Zurücksetzen oder Verlust der Datenhaltung noch nicht darin steht, auch bei angebundener, aber nicht erreichbarer Ablage, wird danach nicht angewendet; abgeschaltet wird sie nur ausdrücklich, mit Meldung und Audit | [`ARC-097`](#arc-097), [`ARC-102`](#arc-102), [`ARC-103`](#arc-103) | [SPEC-125](specification.md#spec-125--relationen-und-löschen), [SPEC-362](specification.md#spec-362--verknüpfungen-sperren-und-vermerke-außerhalb-der-datenhaltung), [SPEC-411](specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter) |
| Die Ablage ist eine eigene, nur anhängende Datenbank mit getrennter löschender Rolle | [`ARC-102`](#arc-102) | [SPEC-411](specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter) Nr. 3 und Nr. 6 |
| Eine bestätigte Einschränkung, deren Eintrag in der Ablage steht, gilt nach dem Restore vor jeder Anfrage, jedem Lauf und jedem Auftrag; ein enthaltener Eintrag wird nicht erneut angewendet | [`ARC-523`](#arc-523), [`ARC-103`](#arc-103) | [SPEC-983](specification.md#spec-983--einschränkungsprotokoll-führen-in-der-datenhaltung) Nr. 2, [SPEC-984](specification.md#spec-984--einschränkungsprotokoll-anwenden-bei-der-initialisierung) |
| Eine angewendete Sicherheitssperre heben weder ihr Auslöser noch dieselbe Person auf; ist die Angabe nicht prüfbar, heben sie allein zwei Security Officer verschiedener Personen gemeinsam auf, und bei nicht erreichbarer Schlüsselverwaltung niemand | [`ARC-523`](#arc-523), [`ARC-059`](#arc-059), [`ARC-062`](#arc-062) | [SPEC-985](specification.md#spec-985--angabe-zum-auslöser-einer-angewendeten-sicherheitssperre), [SPEC-986](specification.md#spec-986--gemeinsames-aufheben-einer-angewendeten-sicherheitssperre), [SPEC-224](specification.md#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge) Nr. 3 |
| Nach einem Restore mit Angabe erreicht kein erlaubender Auftrag ein Ziel vor der Freigabe durch den Security Officer, und keiner der eigenen Person durch ihn | [`ARC-524`](#arc-524), [`ARC-005`](#arc-005) | [SPEC-988](specification.md#spec-988--wiederanlaufsperre-und-zustand-held), [SPEC-989](specification.md#spec-989--abfrage-und-freigabe-zurückgehaltener-aufträge) |
| Vor und während der Initialisierung wirkt kein Aufruf auf die Datenhaltung | [`ARC-103`](#arc-103) | [SPEC-428](specification.md#spec-428--initialisierung-und-abschalten) Nr. 2 |
| Ein fehlerhafter Vermerk der Ablage wirkt nicht und hält die Initialisierung an; allein der Betreiber macht das System wieder startfähig, nur anhängend, mit Audit vor der Wirkung, und bis zur Bestätigung durch den Security Officer einer anderen Person, bei nicht feststellbarer Person durch zwei, wendet kein Lauf einer Quelle etwas an bzw. wird kein Konto übernommen oder zugeordnet | [`ARC-525`](#arc-525), [`ARC-097`](#arc-097), [`ARC-103`](#arc-103) | [SPEC-978](specification.md#spec-978--fehlerhafte-vermerke-der-ablage-anzeigen-übergabe-und-wirkung), [SPEC-979](specification.md#spec-979--bestätigung-der-übergabe-zu-einem-fehlerhaften-vermerk) |
| Ein Ereignis wird erst nach dem Commit seiner Verarbeitung oder einer endgültigen Abweisung quittiert, vom Broker nicht unbestätigt verworfen und trägt keine Urheber; eine von der versandten abweichende Nachricht wirkt nicht; jeder Dienst hat am Broker eine eigene Identität mit begrenzten Rechten | [`ARC-104`](#arc-104) bis [`ARC-106`](#arc-106) | [SPEC-429](specification.md#spec-429--messaging-port-vertrag-und-adapter), [SPEC-402](specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 3 |
| Als versandt gilt ein Ereignis erst, wenn der Broker die Speicherung bestätigt hat; versandt wird nur über einen Broker, dessen Einstellungen die Dauerhaftigkeit erfüllen, oder mit ausdrücklicher, auditierter Abweichung | [`ARC-104`](#arc-104) bis [`ARC-106`](#arc-106) | [SPEC-429](specification.md#spec-429--messaging-port-vertrag-und-adapter) Nr. 2, Nr. 12 und Nr. 13 |
| Die Übergaben zum Berechtigungsmodell der Installation stehen in einer eigenen Audit-Kette, die kein Mandant ändert oder liest | [`ARC-056`](#arc-056) | [SPEC-352](specification.md#spec-352--audit-der-installation) |
| Die Referenzanwendung belegt die Funktionen des Frameworks im E2E und ist keine veröffentlichte Library-API | [`ARC-069`](#arc-069) | [SPEC-283](specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung), [SPEC-187](specification.md#spec-187--referenzbestückung-der-referenzanwendung) Nr. 5 |

Risikokatalog: [SPEC-113](specification.md#spec-113--stride-risikoregister),
[SPEC-115](specification.md#spec-115--supply-chain-flüsse-und-risikoregister) und
[SPEC-156](specification.md#spec-156--bedrohungsregister-der-provisionierungsziele).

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
wird nicht freigegeben. Verträge: [SPEC-051](specification.md#spec-051--gemeinsamer-security-fixture-vertrag) bis
[SPEC-058](specification.md#spec-058--abnahmekriterien-und-review-grenzen). Dazu kommen die Vertragsfälle des
Policy-Ports im Testkit ([SPEC-382](specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 8) und des
Messaging-Ports ([SPEC-429](specification.md#spec-429--messaging-port-vertrag-und-adapter) Nr. 11), die Szenarien und
Messungen der Autorisierung ([SPEC-399](specification.md#spec-399--autorisierung-e2e-szenarien-messung-und-gates)) und
die Nachweise zu Organisation, Datierung, Dienstidentitäten, Quellen, Bestandsaufnahme und Governance
([SPEC-317](specification.md#spec-317--governance-e2e-szenarien-und-gates),
[SPEC-344](specification.md#spec-344--organisation-datierung-und-dienstidentitäten-e2e-szenarien-und-gates),
[SPEC-367](specification.md#spec-367--quellen-und-bestandsaufnahme-e2e-szenarien-und-gates)). Zu Initialisierung,
Ablage, Zugriffsangeboten, Vertretung und Messaging gehören eigene Sicherheitsfälle
([SPEC-057](specification.md#spec-057--security-testkatalog-und-erwartete-orakel)).

## Maven-Modularisierung, BOM und Release-Architektur

Die Modulmatrix und die Abhängigkeitsrichtung je Artefakt legt [SPEC-107](specification.md#spec-107--blf-modulmatrix)
fest; jedes Release veröffentlicht alle Artefakte, und sein Release-Manifest weist sie aus
([SPEC-059](specification.md#spec-059--maven-artefaktkatalog-und-publikationsstatus)).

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
    ARCHV["ARC-102 blf-archive-postgresql"] --> API
    KAFKA["ARC-105 blf-messaging-kafka"] --> API
    NATS["ARC-106 blf-messaging-nats"] --> API
    SPR["ARC-107 blf-spring-boot-starter"] --> API
    MIC["ARC-108 blf-micronaut"] --> API
    TEMP["ARC-027 blf-process-temporal"] --> API
    PLC["ARC-083 blf-policy (optional)"] --> API
    CORE --> API
    REF -->|"bildet"| EMB
    REF -->|"bildet"| DIST
    EMB --> CORE
    DIST --> CORE
    EMB --> JDBC
    DIST --> JDBC
    EMB --> ARCHV
    DIST --> ARCHV
    DIST --> KAFKA
    DIST --> TEMP
    EMB --> PLC
    DIST --> PLC
    BOM -.-> PLC
    BOM -.-> CORE
    BOM -.-> JDBC
    BOM -.-> KAFKA
    BOM -.-> ARCHV
    BOM -.-> NATS
    BOM -.-> SPR
    BOM -.-> MIC
    BOM -.-> TEMP
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

**Gestrichelte BOM-Kanten sind ausschließlich Versionsverwaltung, keine Laufzeit- oder transitiven
Modulabhängigkeiten.** Die Dependency-Richtung von Kern und Adaptern ist ausschließlich nach innen gerichtet. Die
Kompositionen stehen oberhalb der Adapter und hängen von ihnen ab; kein Modul des Frameworks hängt von einer Komposition
ab, und keine Komposition steht im BOM. Kein Messaging-Adapter und keine Integration ist Pflichtabhängigkeit eines
anderen Moduls ([SPEC-106](specification.md#spec-106--dependency--sbom--und-security-gates),
[SPEC-107](specification.md#spec-107--blf-modulmatrix)). Consumer-Smoke und API-Kompatibilität:
[SPEC-063](specification.md#spec-063--abi--und-versionierungsvertrag),
[SPEC-064](specification.md#spec-064--isolierte-verbraucher--und-conformance-tests); das BOM steuert nur BLF-Artefakte
([SPEC-060](specification.md#spec-060--bom-inhalt-und-auflösungsregeln)). Die Quell-Adapter ([`ARC-094`](#arc-094),
[`ARC-113`](#arc-113)) und die IAM-Module stehen in der IAM-Matrix und im `open-iam-bom`
([SPEC-110](specification.md#spec-110--iam-artefaktmatrix)).

## Software Supply Chain und Release-Vertrauensgrenze

Der Release-Prozess ist **Build/CI → aufgelöste Dependencies → JAR/POM → SBOM und Release-Manifest →
Vulnerability-/Lizenzbewertung → Provenance/Signaturprüfung → Maven-Publikation**. `TB-08` und `TB-09`
([SPEC-115](specification.md#spec-115--supply-chain-flüsse-und-risikoregister)) begrenzen ihn nach außen. Die
Build-Pipeline gehört nicht zur Rule-Engine-Runtime; [`ARC-030`](#arc-030) bis [`ARC-032`](#arc-032) sind
Build-/Release-Komponenten und koppeln den BLF-Kern nicht mit Scanner- oder Signatur-Abhängigkeiten.

In das Gate kreuzen drei Eingaben eine Vertrauensgrenze: der Advisory-Snapshot fremder Quellen (`TB-09`, mit
attestiertem Manifest, [SPEC-073](specification.md#spec-073--sbom-supply-chain-gates)), die Genehmigungen mit ihrem
eigenen Vertrauensanker (`TB-08`, [SPEC-498](specification.md#spec-498--nachweis-von-genehmigungen)) und nach der
Veröffentlichung die aus dem Repository bezogenen Dateien (`TB-08`,
[SPEC-064](specification.md#spec-064--isolierte-verbraucher--und-conformance-tests)). Anker und Betriebsart der
Genehmigungen kommen aus derselben geschützten Einstellung des Release-Prozesses, nicht aus dem geprüften Stand
([SPEC-498](specification.md#spec-498--nachweis-von-genehmigungen) Nr. 7).

Das Gate ist fail-closed ([SPEC-073](specification.md#spec-073--sbom-supply-chain-gates)). Die Nachbewertung bereits
veröffentlichter Releases nach späteren Advisories führt
[SPEC-115](specification.md#spec-115--supply-chain-flüsse-und-risikoregister). Orakel:
[SPEC-116](specification.md#spec-116--supply-chain-negativtestorakel).

## SOLID und Architecture Fitness Functions

[`ARC-033`](#arc-033) bis [`ARC-036`](#arc-036) (§1) werden durch die Regelmatrix
[SPEC-111](specification.md#spec-111--solid-regelmatrix), die Modul-Abhängigkeitsregeln
[SPEC-061](specification.md#spec-061--modul-abhängigkeitsregeln) und
[SPEC-076](specification.md#spec-076--modulgraph--und-dependency-inversion-check) sowie die Negativfixtures
[SPEC-082](specification.md#spec-082--negative-architecture-fixtures) geprüft. Statische Metriken ersetzen kein
fachliches Designreview. Kundenspezifische Entscheidungen bleiben im autoritativen Business Logic Catalog; Connectoren
bilden keine zweite Regel-Engine.

## E2E-Verifikationsarchitektur

[`ARC-037`](#arc-037) bis [`ARC-040`](#arc-040) (§1) bilden die Verifikationskette: einmal definierte Szenarien
(`tests/e2e/`), zwei Harnesses (Basiskomposition, weitere Komposition), ein kanonisches Orakel und das Gate. Verträge:
[SPEC-083](specification.md#spec-083--e2e-szenarioformat) bis
[SPEC-090](specification.md#spec-090--abgrenzung-und-abnahme); E2E-010 prüft die Mandantentrennung zweier Mandanten
einer Installation ([SPEC-085](specification.md#spec-085--verbindlicher-framework-e2e-katalog)). Die IAM-Szenarien zu
Identitäten, Quellen, Bestandsaufnahme und Autorisierung laufen in denselben Kompositionen
([SPEC-344](specification.md#spec-344--organisation-datierung-und-dienstidentitäten-e2e-szenarien-und-gates),
[SPEC-367](specification.md#spec-367--quellen-und-bestandsaufnahme-e2e-szenarien-und-gates),
[SPEC-399](specification.md#spec-399--autorisierung-e2e-szenarien-messung-und-gates)). Beide Läufe führen für die Ablage
eine zweite, getrennt zurücksetzbare Datenbank
([SPEC-086](specification.md#spec-086--testumgebung-und-kompositionsmatrix)). Gegen die weitere Komposition prüft
[`ARC-038`](#arc-038) zusätzlich Ausfall und Wiederanlauf von Instanzen und Nachbardiensten
([SPEC-488](specification.md#spec-488--ausfall-und-wiederanlauf-der-weiteren-kompositionen)). Jeder Baustein hat seinen
Nachweis ([SPEC-307](specification.md#spec-307--nachweis-je-baustein)): Der NATS-Adapter ([`ARC-106`](#arc-106)) und die
Integrationen ([`ARC-107`](#arc-107), [`ARC-108`](#arc-108)) laufen an eigenen Testaufbauten außerhalb der
Referenzanwendung.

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
    TA["Eigene Testaufbauten je Baustein: Messaging-Adapter, Integrationen (SPEC-307)"] --> G
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Spezifikation zum Diagramm: [SPEC-083](specification.md#spec-083--e2e-szenarioformat),
[SPEC-090](specification.md#spec-090--abgrenzung-und-abnahme),
[SPEC-085](specification.md#spec-085--verbindlicher-framework-e2e-katalog),
[SPEC-344](specification.md#spec-344--organisation-datierung-und-dienstidentitäten-e2e-szenarien-und-gates),
[SPEC-367](specification.md#spec-367--quellen-und-bestandsaufnahme-e2e-szenarien-und-gates),
[SPEC-399](specification.md#spec-399--autorisierung-e2e-szenarien-messung-und-gates),
[SPEC-086](specification.md#spec-086--testumgebung-und-kompositionsmatrix),
[SPEC-488](specification.md#spec-488--ausfall-und-wiederanlauf-der-weiteren-kompositionen),
[SPEC-307](specification.md#spec-307--nachweis-je-baustein).

## Referenzanwendung — [ARC-069](#arc-069)

Die Referenzanwendung ist Nachweisträger und nicht Teil des Frameworks; dieser Abschnitt zeigt ihre Komposition, die
übrigen Abschnitte zeigen das Framework.

<a id="arc-069"></a>

### ARC-069 — Referenzanwendung und Funktionsnachweis

Die Referenzanwendung ist die vom Projekt bereitgestellte Anwendung. Sie bildet in jedem Release die
**Basiskomposition** (alles in einem JVM-Prozess, ohne Broker und Workflow-Server) und die **weitere Komposition** (mit
Broker, Workflow-Engine und mehreren Services, mit der Kubernetes-Testbereitstellung nach
[`LH-RB-01`](lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle)): Sie komponiert Kern, IAM-Module,
Typmodule und die Adapter der Bestückung
([SPEC-187](specification.md#spec-187--referenzbestückung-der-referenzanwendung)); zu ihrer Bestückung gehört ein
Migrationsschritt, der ihr Schema aktuell hält, auch das der Ablage
([SPEC-282](specification.md#spec-282--migrationsschritt-der-referenzanwendung)). Sie ruft die Initialisierung selbst
auf und bindet keine Integration ([`ARC-103`](#arc-103)). Die Basiskomposition startet als eigenständiger IAM-Dienst.
In beiden Kompositionen nimmt der REST-Adapter der Anwendung ([`ARC-007`](#arc-007)) nach erfolgreicher Initialisierung
Anfragen an und ruft mit dem geprüften Sicherheitskontext die öffentlichen Driving Ports auf. Der E2E-Runner steht
außerhalb des Dienstes und nutzt für die Außenabnahme dessen regulären Zugang
([SPEC-283](specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) Nr. 2).
In beiden Kompositionen führt sie die Ablage mit
[`ARC-102`](#arc-102) in einer eigenen PostgreSQL-Instanz; ihre weitere Komposition bindet als Messaging-Adapter
[`ARC-105`](#arc-105), den NATS-Adapter nicht
([SPEC-187](specification.md#spec-187--referenzbestückung-der-referenzanwendung)). In der Verifikationskette ist sie mit
beiden Kompositionen der Prüfling ([`ARC-038`](#arc-038)); beide durchlaufen dieselben Szenarien in jedem Release, und
ein fehlender, nicht ausgeführter oder fehlgeschlagener Lauf blockiert das Gate
([SPEC-089](specification.md#spec-089--e2e-reportvertrag)). Welche Funktion des Frameworks durch welches Szenario belegt
ist, steht in der Spalte „Referenzanwendung“ der Rückverfolgbarkeitstabelle
([SPEC-280](specification.md#spec-280--rückverfolgbarkeit-lastenheft--spezifikation),
[SPEC-283](specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung)); das Gate ([`ARC-040`](#arc-040))
bildet sie im Bericht ab. Die Referenzanwendung ist ein Nachweis und kein veröffentlichtes Artefakt der Library: Sie
steht nicht im BOM und trägt keine Kompatibilitätszusage; ihre Kompositionen sind keine Module des Frameworks. Das
Framework kennt keine Wahl ihrer Bestückung. Die Szenarien der Mandantentrennung laufen in der Referenzanwendung mit
mindestens zwei Mandanten einer Installation.

Als Identity Provider setzt die Referenzanwendung Keycloak ein: Anmeldung, Mehr-Faktor-Anmeldung und Single Sign-on
liegen dort, die Referenzanwendung nimmt die Tokens über den OIDC-Adapter ([`ARC-055`](#arc-055)) an, und aus deren
Claims kommt der Mandant. Ein Identitätsclaim ist nicht konfiguriert: Die Zuordnung führt die Referenzanwendung über
`PrincipalLinkPort` ([`ARC-089`](#arc-089),
[SPEC-335](specification.md#spec-335--identity-provider-der-referenzanwendung)). Realm-Rollen sind keine Berechtigungen;
über Berechtigungen und die Systemrolle `security-officer` entscheidet ihre Policy. Der Realm der Anmeldung ist von den
Realms getrennt, die der Keycloak-Connector ([`ARC-050`](#arc-050)) provisioniert ([`ARC-041`](#arc-041)). Das Framework
bleibt providerneutral. Der Lauf zeigt damit den Einsatz des Frameworks: Anmeldung außerhalb, Governance und
Provisionierung im Framework.

Weiter nutzt sie die ausgelieferte Policy `blf-policy` ([`ARC-083`](#arc-083)) mit Berechtigungsmodellen aus den
Fixtures und `open-iam-source-csv` ([`ARC-094`](#arc-094)) mit CSV-Dateien je Mandant. Systemrolle, Schlüssel der Cursor
und Bindungen von Quellen und Zielen kommen aus ihrer Betriebskonfiguration, die kein Principal ihrer Schnittstellen
ändert ([SPEC-187](specification.md#spec-187--referenzbestückung-der-referenzanwendung)).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    REF["ARC-069 Referenzanwendung: Basiskomposition aus Kern, IAM-Modulen, Typmodulen, Adaptern der Bestückung"]
    MIG["Migrationsschritt der Referenzanwendung (Bestückung)"]
    ABL["ARC-100 Eigene PostgreSQL-Instanz der Ablage (Bestückung)"]
    KAF["ARC-014 Apache Kafka der weiteren Komposition (Bestückung)"]
    KC["ARC-016 Keycloak als Identity Provider (Bestückung)"]
    CFG["Betriebskonfiguration der Referenzanwendung (Bestückung)"]
    CSVF["ARC-099 CSV-Dateien je Mandant (Bestückung)"]
    SZ["ARC-037 Szenarien: E2E, Lebenszyklus-, Pseudonymisierungs-, Governance-, Identitäts-, Autorisierungs- und Connector-E2E"]
    ADP["Weitere Komposition der Referenzanwendung"]
    ARCH["ARC-035 architecture-check über die Komposition"]
    ORA["ARC-039 Orakel und Bericht je Funktion"]
    GATE["ARC-040 E2E-Gate"]
    REF -.->|"Bestückung"| MIG
    REF -->|"Ablage über ARC-102"| ABL
    ADP -->|"Ablage über ARC-102"| ABL
    ADP -->|"über ARC-105"| KAF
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

Spezifikation zum Diagramm: [SPEC-187](specification.md#spec-187--referenzbestückung-der-referenzanwendung),
[SPEC-282](specification.md#spec-282--migrationsschritt-der-referenzanwendung),
[SPEC-089](specification.md#spec-089--e2e-reportvertrag),
[SPEC-280](specification.md#spec-280--rückverfolgbarkeit-lastenheft--spezifikation),
[SPEC-283](specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung),
[SPEC-335](specification.md#spec-335--identity-provider-der-referenzanwendung).

## 5. Fehlermodelle und Resilienz

| Fehlerquelle | Behandlung | Festlegung |
| --- | --- | --- |
| Mandantenkontext fehlt, ist mehrdeutig oder gehört einem gesperrten Mandanten | Abweisung mit eindeutigem Fehlercode vor jedem Zugriff, keine Mutation; beim gesperrten Mandanten liest die Prüfung allein Mandantensatz und Rechtezähler | [SPEC-126](specification.md#spec-126--zugriffsentscheidung-und-geschützte-attribute), [SPEC-300](specification.md#spec-300--mandantenkontext-und-isolation) Nr. 3 |
| Zugriff auf ein Objekt eines anderen Mandanten | Verhalten wie bei einem fehlenden Objekt, kein Hinweis auf dessen Existenz | [SPEC-078](specification.md#spec-078--port-contract-fixture) |
| Nicht berechtigter Command | Ablehnung vor Versionsprüfung, keine Mutation | [SPEC-009](specification.md#4-fehler-codes-und-logging-felder), [SPEC-126](specification.md#spec-126--zugriffsentscheidung-und-geschützte-attribute) |
| Konkurrierende Commands | Optimistic Locking, Konflikt statt Last-Write-Wins | [SPEC-009](specification.md#4-fehler-codes-und-logging-felder) |
| Fehlgeschlagener Commit | Rollback von Mutation, Audit, Outbox und Auftrag | [SPEC-026](specification.md#spec-026--unitofwork-und-outbox) |
| Datenhaltung nicht erreichbar, Konflikte erschöpft oder Ausgang des Commits unbekannt | Begrenzte Wiederholung bei Konflikt, sonst Fehler; die Wiederholung mit derselben `commandId` klärt den Ausgang | [SPEC-441](specification.md#spec-441--persistenz-ports-sperren-und-zähler), [SPEC-443](specification.md#spec-443--idempotenz-über-commandid) |
| Audit einer Abweisung nicht schreibbar | Antwort ist ein Fehler der Datenhaltung statt des Codes der Abweisung, keine Wirkung | [SPEC-442](specification.md#spec-442--audit-einer-abweisung) |
| Zustellung und Wiederanlauf | Mindestens einmal über den Outbox-Relay ([`ARC-057`](#arc-057)), ohne zugesagte Reihenfolge, idempotente Consumer, keine doppelte fachliche Wirkung | [SPEC-094](specification.md#spec-094--outbox-wiederholung-und-konvergenz), [SPEC-087](specification.md#spec-087--asynchronität-fehler-und-recovery), [SPEC-429](specification.md#spec-429--messaging-port-vertrag-und-adapter) Nr. 3 |
| Aufruf vor oder während der Initialisierung oder nach dem Abschalten | Abweisung ohne jede Wirkung; der Empfang eines Ereignisses verlangt Wiederholung | [SPEC-428](specification.md#spec-428--initialisierung-und-abschalten) Nr. 2 |
| Initialisierung scheitert (Port, Konfiguration, Datenhaltung, Ablage, Absicherung) | Nichts wird bedient, kein Worker läuft, Zustand wie vor dem Aufruf; Wiederholung durch die Komposition | [SPEC-428](specification.md#spec-428--initialisierung-und-abschalten) Nr. 3 bis Nr. 5 |
| Broker oder Workflow-Engine bei der Initialisierung nicht erreichbar | Initialisierung gelingt; Outbox puffert, Instanzen warten, Verbindung wird nachgeholt | [SPEC-428](specification.md#spec-428--initialisierung-und-abschalten) Nr. 3 c) |
| Broker nimmt eine Nachricht nicht an oder ist ungeeignet konfiguriert | Zeile der Outbox bleibt, Wiederholung; ungeeignete Konfiguration versendet und empfängt nichts | [SPEC-429](specification.md#spec-429--messaging-port-vertrag-und-adapter) Nr. 2 und Nr. 9 |
| Verarbeitung einer Nachricht scheitert | Keine Quittung, erneute Zustellung; nichts wird verworfen oder verschoben | [SPEC-429](specification.md#spec-429--messaging-port-vertrag-und-adapter) Nr. 6 |
| Nachricht eines gesperrten Mandanten | Quittiert, ohne andere Mandanten aufzuhalten; Aufträge der Neuberechnung ruhen, Ereignisse für Prozesse ruhen ohne Inhalt beim Mandanten und wirken nach dem Aufheben | [SPEC-301](specification.md#spec-301--mandantenverwaltung) Nr. 6 c), [SPEC-462](specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities) Nr. 6 g) |
| Ereignis nach der Aufbewahrungsfrist, ohne Urheber oder abweichend vom Prüfwert | Endgültige Abweisung ohne Wirkung, quittiert und gezählt; die Aufgaben der Neuberechnung eines abgelaufenen Ereignisses entstehen aus den offenen Urhebern | [SPEC-402](specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 3 e) und h), [`LH-FA-03.a`](specification.md#lh-fa-03a--recalculation) Nr. 5 |
| Ablage im Betrieb nicht erreichbar | Anfragen laufen weiter, Einträge stehen aus und werden nachgeschrieben, Rückstand gemeldet | [SPEC-411](specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter) Nr. 2 |
| Ausfall einer Instanz oder eines Nachbardienstes der weiteren Komposition (Datenhaltung ausgenommen) | Nach der Rückkehr arbeitet die Komposition ohne Eingriff weiter; bestätigte Commands und Ereignisse bleiben, erschöpfte Wiederholungen bleiben stehen | [`LH-QA-08`](lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit), [SPEC-488](specification.md#spec-488--ausfall-und-wiederanlauf-der-weiteren-kompositionen) |
| Fehlender gepinnter Snapshot | Abbruch vor jeder Mutation, kein Wechsel auf die neueste Version | [SPEC-027](specification.md#spec-027--regelpaket), [SPEC-030](specification.md#4-fehler-codes-und-logging-felder) |
| Regelveröffentlichung während Auswertung | Atomarer Snapshot, laufende Auswertung behält ihre Version | [SPEC-119](specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 2 |
| Ressourcenlimit der Regel-Engine | Sicherer Abbruch ohne Teilmutation | [SPEC-043](specification.md#spec-043--engine-limits), [SPEC-047](specification.md#4-fehler-codes-und-logging-felder) |
| Erschöpfte Wiederholungen bzw. dauerhafter Fehler asynchroner Aufträge | Quarantäne nach Backoff, bei einem dauerhaften Fehler eines Provisionierungsauftrags ohne Wiederholung, manuelle Entscheidung: ein Provisionierungsauftrag wird wiederaufgenommen oder verworfen, ein Neuberechnungsauftrag wiederaufgenommen | [SPEC-119](specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 1 und Nr. 3, [SPEC-489](specification.md#spec-489--port-der-neuberechnungsaufträge) |
| Zielsystem-Fehler | Fehlerklasse, Zustand des Auftrags, Reconciliation, Ergebnis-Audit | [SPEC-119](specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 3, [SPEC-123](specification.md#spec-123--audit-ereignis), [SPEC-135](specification.md#spec-135--fehlerklassen-der-keycloak-admin-api), [SPEC-139](specification.md#spec-139--fehlerklassen-und-ursachencodes-der-connectoren) |
| Begünstigter einer offenen Anfrage tritt aus oder wird gelöscht, oder ihr Zielobjekt wird gelöscht | Die offene Anfrage endet in derselben Transaktion im Zustand „gescheitert“ mit codiertem Grund, auditiert | [`LH-FA-39`](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [SPEC-425](specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte) Nr. 4 |
| Genehmigte Anfrage nicht ausführbar (Begünstigter nicht zuweisbar, Funktionstrennung, Rolle geändert, beantragtes Ende vergangen, Zuweisungsstand geändert, Zielobjekt gelöscht, Angebot geändert, Änderung zu eigenen Gunsten) | Anfrage endet im Zustand „gescheitert“ mit codiertem Grund, auditiert, keine Teilwirkung | [`LH-FA-39`](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) |
| Direktes Anlegen einer angebotenen Beziehung, wo es nicht zulässig ist | Abweisung durch die Zugriffsschranke ohne Änderung, auditiert | [SPEC-424](specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung) Nr. 2 |
| Vertretung beendet, abgelaufen oder durch eine Sperre beendet bzw. unwirksam | Danach zählt keine neue Entscheidung aus ihr; früher gegebene Zustimmungen bleiben, bei einer Sicherheitssperre der Identität der vertretenen oder festlegenden Person selbst entfallen noch nicht ausgeführte | [SPEC-412](specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren) Nr. 5, Nr. 6 f) und Nr. 8 |
| Abbruch zwischen Genehmigung und Ausführung | Ausführung genau einmal nachgeholt | [`LH-FA-39`](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [`LH-QA-02`](lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) |
| Konflikt der Funktionstrennung ohne gültige Ausnahme | Anfrage, Genehmigung, Ausführung, direkte Zuweisung, Bestätigung oder Benennung einer Verantwortlichen wird abgewiesen; bestehende Zuweisungen bleiben | [`LH-FA-40`](lastenheft.md#lh-fa-40--funktionstrennung-sod) |
| Ausfall der Zeitsteuerung der Governance | Fällige Übergänge werden nachgeholt, je genau einmal; sie ruhen bei gesperrtem Mandanten, und eine in der Sperre erreichte Kampagnenfrist entzieht nicht automatisch | [`LH-FA-41`](lastenheft.md#lh-fa-41--befristete-zuweisungen), [`LH-FA-42`](lastenheft.md#lh-fa-42--rezertifizierung) |
| Reaktivierung eines Active-Directory-Kontos ohne Passwort oder vom Verzeichnis abgelehnt | Ohne Passwort aktiviert der Connector nicht; Auftrag endet im dauerhaften Fehler, nie in stillschweigendem Erfolg | [`LH-FA-44`](lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel), [SPEC-319](specification.md#spec-319--active-directory-gegenstand-operationen-abgleich-und-aktivierung) Nr. 6 |
| Ausfall der Zeitsteuerung des Lebenszyklus | Fällige Übergänge werden beim nächsten Lauf nachgeholt, je genau einmal (Compare-and-Set) | [SPEC-226](specification.md#spec-226--zeitgesteuerte-übergänge-und-löschfrist) |
| Schlüsselverwaltung oder Tresor nicht verfügbar | Mutation scheitert fail-closed, kein Klartext-Fallback; im Auftrag temporärer Fehler; wirksam allein Entzüge, die ohne Auflösung auskommen | [SPEC-236](specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor) Nr. 5, [SPEC-239](specification.md#spec-239--rückführung) Nr. 2 |
| Vernichtung der Schlüssel eines zu löschenden Mandanten nicht bestätigt oder gescheitert | Der Mandant bleibt zur Löschung vorgemerkt und gesperrt, der Löschlauf wiederholt, Metrik und Log melden es; übrige Mandanten unberührt | [SPEC-301](specification.md#spec-301--mandantenverwaltung) Nr. 5 e) und f) |
| Verteilte Services und Broker ohne globale ACID-Garantie | Konvergenz durch versionierte Commands und idempotente Consumer | [SPEC-034](specification.md#spec-034--externe-commands-über-driving-adapter) |
| Konformitätslauf mit Diff oder Zeitüberschreitung | Gate schlägt fehl | [SPEC-031](specification.md#4-fehler-codes-und-logging-felder), [SPEC-036](specification.md#7-festlegungen-der-harness-werkzeuge) |
| Policy nicht auswertbar oder Grenze überschritten | Abweisung ohne Zustandsänderung; in der Verarbeitung Wiederholung, der Fehler zählt nicht als Versuch; ein zuvor ausgeführter Entzug eines Auftrags zählt | [SPEC-382](specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 2 und Nr. 7 |
| Änderung wirkt zu eigenen Gunsten | Abweisung und Audit; beim Zurückschreiben bleibt der Wert unbestimmt, ein Prozessschritt endet ohne Wirkung | [SPEC-386](specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 5 und Nr. 9 |
| Urheber fehlen | Ein Eintrag ohne gültige Urheber lässt sich nicht bilden, die Transaktion wird zurückgerollt; Entzüge, zeitgesteuerte Übergänge, das Wiederanwenden der Ablage nach einem Restore und das Ende des Schutzes eines Merkmals durch eine Initialisierung mit geändertem Schema wirken mit dem Kennzeichen „unbekannt“; ein Entfernen eines Ziels ohne handelnden Principal wird ohne Wirkung abgewiesen | [SPEC-402](specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 2, Nr. 5, Nr. 7 i) und Nr. 8, [SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 2 |
| Führende Quelle nicht lesbar oder fehlerhaft | Lauf endet ohne Änderung | [SPEC-359](specification.md#spec-359--lauf-einer-führenden-quelle) Nr. 5 a) |
| Schutzschwelle einer Quelle überschritten | Lauf angehalten, nichts angewandt, Freigabe durch eine andere Person oder Verfall | [SPEC-360](specification.md#spec-360--schutzschwellen-angehaltene-läufe-freigabe-und-verfall) |
| Bindung des Betreibers fehlt oder Gegenstelle weicht ab | Quellenlauf scheitert; Auftrag wartet bzw. endet dauerhaft, ohne Verbindung zur abweichenden Gegenstelle | [SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 5 |
| Neuableitung nach einer Zielfreigabe scheitert für einzelne Subjekte | Fehleintrag mit Wiederholung und Quarantäne, andere Subjekte warten nicht, Wiederaufnahme möglich | [SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme) Nr. 7 |
| Schlüssel der Principal-Zuordnung nicht verfügbar | Operationen, die ihn brauchen, scheitern fail-closed | [SPEC-346](specification.md#spec-346--zuordnung-der-principals) Nr. 2 |
| Ablage bei der Initialisierung nicht lesbar | Initialisierung scheitert, die Instanz bedient nichts | [SPEC-411](specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter) Nr. 8, [SPEC-362](specification.md#spec-362--verknüpfungen-sperren-und-vermerke-außerhalb-der-datenhaltung) Nr. 6 |
| Fehlerhafter Vermerk in der Ablage | Initialisierung scheitert und nennt Mandant und Kategorie; der Betreiber zeigt ihn an und berichtigt oder beendet ihn | [SPEC-978](specification.md#spec-978--fehlerhafte-vermerke-der-ablage-anzeigen-übergabe-und-wirkung) Nr. 1 und Nr. 4 |
| Zustimmender unter Sicherheitssperre oder neue Vorgesetzte durch ihn | Zustimmung samt denen höherer Stufen entfällt, die Anfrage ist wieder beantragt | [SPEC-310](specification.md#spec-310--zugriffsanfragen-und-genehmigung) Nr. 9 |
| Ausfall der Worker für Zuordnung, Quellen und Bestandsaufnahme | Fällige Anforderungen und Ausnehmungen werden nachgeholt, versäumte Zeitpunkte eines Quellenzeitplans führen zu höchstens einem Lauf | [SPEC-346](specification.md#spec-346--zuordnung-der-principals) Nr. 5 f), [SPEC-359](specification.md#spec-359--lauf-einer-führenden-quelle) Nr. 4, [SPEC-364](specification.md#spec-364--zuordnen-ausnehmen-und-aufheben) Nr. 6 |
| OTel-Collector nicht erreichbar | Keine Blockade fachlicher Transaktionen (Observability-Port [`ARC-058`](#arc-058)) | [SPEC-132](specification.md#spec-132--telemetrie-export) |

## OIDC- und Keycloak-Integrationsarchitektur

<a id="arc-041"></a>

### ARC-041 — Zwei unabhängige Trust Boundaries

Inbound OIDC-Authentisierung
(`Identity Provider → ARC-055 OIDC Adapter → SecurityContext → ARC-089 Zuordnung → ARC-082 Autorisierung`;
der Abruf von Discovery und JWKS ist der Fluss DF-17 über TB-10,
[SPEC-091](specification.md#spec-091--inbound-oidc-vertrauensgrenze)) und Outbound Provisionierung
(`BLF-Auftrag/Outbox → ARC-050 Keycloak-Connector → Keycloak Admin API`) sind getrennte Vertrauensgrenzen mit separaten
Credentials, Ports und Verantwortlichkeiten. Die BLF-Engine kennt keine Keycloak-REST- oder Realm-Modelle. Ein Programm
ist inbound ein Principal wie eine Person; outbound erhält sein Service-Account Rechte über eine Dienstidentität
([`ARC-091`](#arc-091)), allein aus genehmigten Anfragen ([`ARC-076`](#arc-076)), und [`ARC-050`](#arc-050).
Zugangsdaten stellt keine Komponente aus.

<a id="arc-042"></a>

### ARC-042 — Modulgrenzen und Dependency Inversion

`blf-security-oidc` ist das einzeln einzubindende Artefakt des generischen OIDC-Adapters; der Keycloak-Connector ist das
Connector-Artefakt `open-iam-connector-keycloak` ([SPEC-110](specification.md#spec-110--iam-artefaktmatrix)) und gehört
nicht in den BLF-BOM. Adapter hängen von generischen Ports ab, und vom Kern führt keine Kante zum Keycloak-Adapter; die
Engine trägt kein Keycloak-SDK als transitive Pflichtabhängigkeit
([SPEC-061](specification.md#spec-061--modul-abhängigkeitsregeln),
[SPEC-137](specification.md#spec-137--gemeinsamer-connector-vertrag)).

<a id="arc-043"></a>

### ARC-043 — Provisionierungszustandsmaschine

Die Provisioning-Komponente ([`ARC-005`](#arc-005)) führt Zustände, Übergänge und persistierte Felder nach
[SPEC-119](specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 3 für alle
Zielfamilien gleichermaßen; die Zustandsmaschine kommt aus der Provisionierungsbibliothek ([`ARC-222`](#arc-222)).


```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> PENDING : Auftrag angelegt
    PENDING --> IN_PROGRESS : Worker übernimmt den Auftrag mit Lease
    IN_PROGRESS --> VERIFIED : Istzustand entspricht dem Sollzustand, keine nötige Auflösung offen
    IN_PROGRESS --> RETRYABLE : temporärer Fehler, Zielwirkung allein ausgeführter Entzüge
    IN_PROGRESS --> RECONCILING : Ausgang unbekannt, Istzustand weicht ab oder Lease abgelaufen
    RETRYABLE --> IN_PROGRESS : Backoff abgelaufen
    RETRYABLE --> RECONCILING : überholter Auftrag mit unbekanntem Ausgang
    RECONCILING --> VERIFIED : Istzustand entspricht dem Sollzustand, keine nötige Auflösung offen
    RECONCILING --> IN_PROGRESS : Istzustand weicht ab, erneutes apply mit derselben Command-ID
    RECONCILING --> RECONCILING : Sichtbarkeitsfenster läuft, Lease des Lesenden abgelaufen oder offener Aufruf kann Entzug zurücknehmen
    RECONCILING --> RETRYABLE : Istzustand wegen eines temporären Fehlers nicht lesbar
    IN_PROGRESS --> QUARANTINED : dauerhafter Fehler, Wiederholungen erschöpft oder Abweichung
    RETRYABLE --> QUARANTINED : dauerhafter Fehler, Wiederholungen erschöpft oder Abweichung
    RECONCILING --> QUARANTINED : dauerhafter Fehler, Wiederholungen erschöpft oder Abweichung
    QUARANTINED --> RECONCILING : Wiederaufnahme durch manuelle Entscheidung
    QUARANTINED --> DISCARDED : Verwerfen durch manuelle Entscheidung, Quellobjekt gelöscht oder Ziel entfernt
    PENDING --> DISCARDED : Auftrag überholt, Quellobjekt gelöscht oder Ziel entfernt
    RETRYABLE --> DISCARDED : Auftrag überholt, Quellobjekt gelöscht oder Ziel entfernt
    IN_PROGRESS --> DISCARDED : Auftrag überholt, Quellobjekt gelöscht oder Ziel entfernt
    RECONCILING --> DISCARDED : Auftrag überholt, Quellobjekt gelöscht oder Ziel entfernt
    IN_PROGRESS --> HELD : Wiederanlaufsperre aktiv oder Paar zurückbehalten, erlaubende Operation, kein Entzug offen
    IN_PROGRESS --> PENDING : Wiederanlaufsperre vor dem Compare-and-Set beendet, Paar nicht zurückbehalten
    HELD --> PENDING : Freigabe durch den Security Officer
    HELD --> DISCARDED : Auftrag überholt, Quellobjekt gelöscht oder Ziel entfernt
    VERIFIED --> [*]
    DISCARDED --> [*]
  }
```

Nach einem Restore mit Angabe hält die Wiederanlaufsperre ([`ARC-524`](#arc-524)) jeden erlaubenden Auftrag in `HELD`
bis zur Freigabe durch den Security Officer einer anderen Person
([`LH-FA-55`](lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g) und h));
die Entzüge eines gemischten Auftrags laufen vorher. Ein Paar einer Person des Freigebenden mit einem nicht
abgeschlossenen Auftrag bleibt über das Ende der Sperre hinaus zurückbehalten, auch für einen Auftrag, der diesen
überholt. Einen Auftrag in `HELD` übernimmt kein Worker, er verbraucht keinen Versuch und wird nicht `QUARANTINED`
([SPEC-988](specification.md#spec-988--wiederanlaufsperre-und-zustand-held)).

Der Worker der Provisionierungsbibliothek ([`ARC-222`](#arc-222)), für `iam` angestoßen durch `PROVISIONING_ORDER`,
übernimmt den Auftrag mit einer Lease der Dauer `ORDER_LEASE_DURATION`; Zustand, Versuchszähler und Ergebnis schreibt er
allein per Compare-and-Set auf die `leaseVersion` (Fencing). Jede Wiederaufnahme nach Timeout, Absturz, abgelaufener
Lease oder aus der Quarantäne läuft über `RECONCILING`; ein `apply` folgt nur, wenn der gelesene Istzustand vom
Sollzustand abweicht, nie direkt aus dem unbekannten Ausgang. Ein Fehler vor dem ersten schreibenden Aufruf führt nie
nach `RECONCILING`. Wird ein Auftrag `QUARANTINED`, entscheidet die Policy-Komponente [`ARC-006`](#arc-006) über
Wiederaufnahme oder Verwerfen, auditiert (Ablauf:
[Entscheidung über einen quarantänierten Auftrag](#use-case-lh-fa-05--entscheidung-über-einen-quarantänierten-auftrag));
ein gelöschtes Quellobjekt oder ein entferntes Ziel verwirft den Auftrag auch in `QUARANTINED` ohne Entscheidung;
`VERIFIED` und `DISCARDED` sind terminal. Bei nicht verfügbarem Tresor und bei
verweigerter oder nicht auswertbarer Policy gilt [SPEC-239](specification.md#spec-239--rückführung) Nr. 2 c) bis e):
`VERIFIED` nie, solange eine nötige Auflösung fehlt; eine verweigerte oder nicht mögliche Auflösung beendet den Auftrag
nach den Entzügen dauerhaft, eine nicht auswertbare Policy wird wiederholt. Zustände, Übergänge, Fencing und Versuche:
[SPEC-119](specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 3.

<a id="arc-044"></a>

### ARC-044 — Testgrenzen und Parität der Kompositionen

Generische Framework-E2E bleiben von Keycloak und den übrigen Zielfamilien unabhängig. Die IAM-/IGA-E2E der Anwendung
gegen echte Zielinstanzen ([SPEC-117](specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness),
[SPEC-151](specification.md#spec-151--scim-integrations-e2e-szenarien) bis
[SPEC-154](specification.md#spec-154--jdbc-integrations-e2e-szenarien)) prüfen jede Komposition der Referenzanwendung,
Negativfälle und Recovery. Reale Secrets erscheinen weder in JUnit-XML noch in JSON-Evidenz.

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

Spezifikation zum Diagramm: [SPEC-117](specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness),
[SPEC-151](specification.md#spec-151--scim-integrations-e2e-szenarien),
[SPEC-154](specification.md#spec-154--jdbc-integrations-e2e-szenarien).

## Provisionierungsziele — Connector-Familien ([ARC-049](#arc-049) bis [ARC-054](#arc-054), [ARC-074](#arc-074))

Alle Connectoren erfüllen denselben Vertrag am Port [`ARC-049`](#arc-049)
([SPEC-137](specification.md#spec-137--gemeinsamer-connector-vertrag)) und durchlaufen dieselbe Sequenz (§4,
Provisionierung) und dieselbe Zustandsmaschine ([`ARC-043`](#arc-043)). Je Ziel gibt es einen Connector als Driven
Adapter, den jedes Release liefert und den nur einbindet, wer das Ziel nutzt, nach Zielfamilie gegliedert (Active
Directory ist mit [`ARC-074`](#arc-074) ein eigenes Ziel neben LDAP; bei Cloud und Infrastruktur sechs Connectoren, je
Ziel ein Connector-Artefakt, [`ARC-053`](#arc-053) bezeichnet die Familie; ein Artefakt kann mehrere Ausprägungen eines
Ziels tragen, etwa `jdbc:<Produkt>`); das System ist ausschließlich Client des Ziels. Die Familien-Festlegungen stehen
in [SPEC-142](specification.md#spec-142--scim-operationen-abgleich-und-paginierung) bis
[SPEC-149](specification.md#spec-149--jdbc-fehlerklassen), die Artefaktkandidaten und Abhängigkeitsregeln in
[SPEC-150](specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien).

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
    PORT --> SF["ARC-114 SuccessFactors-Connector"]
    SF --> T
    AD --> T
    KCC --> T["ARC-017 Zielsysteme"]
    SCIM --> T
    LDAP --> T
    CLOUD --> T
    JDBC --> T
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Der Active-Directory-Connector ([`ARC-074`](#arc-074)) legt Konten deaktiviert an und setzt kein Passwort; Passwort und
erstes Aktivieren übernimmt der Betrieb des Verzeichnisses. Solange das System ein neu angelegtes Konto nicht selbst
deaktiviert hat, verlangt sein Sollzustand weder aktiv noch deaktiviert. Späteres Deaktivieren und Reaktivieren folgt
dem Sollzustand; lehnt das Verzeichnis eine Reaktivierung ab, endet der Auftrag im dauerhaften Fehler.

Kein Connector löscht eine Gruppe. Eine Abbildung, die Identitäten auf eine Gruppenklasse legt, weisen die Connectoren
für SCIM, LDAP und Active Directory bei ihrer Prüfung ab; bei den Cloud- und Infrastruktur-Zielen ist sie zulässig, und
Verlassen und Deaktivieren entziehen dort die Zuordnungen der Gruppe
([SPEC-137](specification.md#spec-137--gemeinsamer-connector-vertrag)). Jeder Connector meldet, ob die Abbildung
Identitäten auf eine Mehrnutzerklasse legt, eine Klasse, deren Rechte mehrere nutzen können
([SPEC-452](specification.md#spec-452--abbildung-eines-ziels-schema)); Rollen mit Rechten dort sind
genehmigungspflichtig, außer eine Erklärung des Betreibers ([`ARC-090`](#arc-090)) nimmt das Ziel davon aus
([SPEC-309](specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 8,
[SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 7). Die Richtung ist nach
innen: Connectoren kennen den Port, der Port kennt keinen Connector; Client-Bibliotheken der Ziele liegen allein im
jeweiligen Connector-Artefakt
([SPEC-150](specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien)).
Entscheidungslogik gehört in den Katalog, nicht in einen Connector
([SPEC-137](specification.md#spec-137--gemeinsamer-connector-vertrag)).

**Ziel, das allein ändert ([`ARC-114`](#arc-114)).** Der SuccessFactors-Connector ändert Angaben vorhandener Personen
und Benutzer; er legt keine an, deaktiviert und löscht keine, und der Lebenszyklus bewirkt dort nichts. Welche Felder er
schreibt, nennt allein die freigegebene Abbildung; vor dem Schreiben prüft er sie gegen die Metadaten des Ziels. Er
teilt eine Vertrauensgrenze mit [`ARC-017`](#arc-017) (TB-05): Antworten des Ziels sind unvertrauenswürdig, und das
Zugriffstoken geht allein an die gebundenen Gegenstellen
([SPEC-505](specification.md#spec-505--sap-successfactors-zugang-feldadressen-abruf-und-grenzen),
[SPEC-507](specification.md#spec-507--connector-für-sap-successfactors)).

**Verweise auf ehemalige Konten ([`ARC-112`](#arc-112)).** Neben den Aufträgen kann ein berechtigter Principal Verweise
auf ein ehemaliges Konto finden und entfernen. Der Weg führt über einen eigenen Driving Port zur Anwendungsschicht und
über einen eigenen Driven Port zum LDAP-Connector ([`ARC-052`](#arc-052)), mit Zugangsdaten, die die Betreiberbindung
([`ARC-090`](#arc-090)) getrennt von denen der Provisionierung führt; er ist damit eine weitere Vertrauensgrenze zum
Zielsystem. In welchen Basen er je Mandant wirkt, führt allein die Betreiberbindung; ob eine Angabe des Aufrufers darin
liegt, beantwortet der Driven Port, und die Anwendungsschicht prüft es vor jedem Aufruf. Kein Auftrag und kein Worker
nutzt ihn ([SPEC-501](specification.md#spec-501--ldap-verweise-auf-ehemalige-konten-finden-und-entfernen)).

## Messaging — [ARC-104](#arc-104) bis [ARC-106](#arc-106)

Der Messaging-Port ist produktneutral ([`LH-FA-16`](lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom);
[`LH-FA-04`](lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)).
[`ARC-104`](#arc-104) besteht aus dem Driven Port für den Versand und dem Driving Port für den Empfang; was ein Produkt
braucht, steht allein bei seinem Adapter. [`ARC-105`](#arc-105) (Apache Kafka) und [`ARC-106`](#arc-106) (NATS) sind
gleichrangig, und ein eigener Adapter erfüllt denselben Vertrag. Ein Prozess bindet höchstens einen, alle Prozesse einer
Installation verwenden denselben Broker. Ohne Messaging-Adapter arbeitet die persistente lokale Queue, und
[`ARC-057`](#arc-057) stellt die Ereignisse im Prozess zu, außer die Installation nutzt einen Broker
([SPEC-492](specification.md#spec-492--zustellung-ohne-messaging-adapter) Nr. 7).

- a) **Versand.** [`ARC-057`](#arc-057) versendet nach dem Commit; erst die Bestätigung des Brokers zur Nachricht der
  Zeile schließt den Versand ab.
- b) **Empfang.** Jede Verbraucherrolle hat ein dauerhaftes Abonnement, das ihre Instanzen teilen; sein Name besteht aus
  der Kennung der Installation und der Rolle ([SPEC-429](specification.md#spec-429--messaging-port-vertrag-und-adapter)
  Nr. 5). Der Consumer quittiert erst nach der Antwort des Empfangs-Ports; der Port vergleicht die Nachricht mit dem
  Prüfwert ihrer Zeile.
- c) **Betrieb.** Ziele und Speicher legt der Betreiber an; der Adapter prüft sie und ändert sie nicht. Bestätigung,
  Prüfung, Aufbewahrung und Zugang stehen in [SPEC-429](specification.md#spec-429--messaging-port-vertrag-und-adapter)
  bis [SPEC-431](specification.md#spec-431--messaging-adapter-für-nats).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant R as ARC-057 Outbox-Relay
  participant P as Messaging-Adapter (ARC-105 oder ARC-106)
  participant B as ARC-014 Broker
  participant I as MessageIntakePort (ARC-104)
  rect rgb(241,245,255)
    R->>P: publish (nach dem Commit)
    P->>B: Nachricht versenden
    B-->>P: dauerhaft angenommen
    P-->>R: gelungen, Versandzeitpunkt festhalten
    B->>P: Zustellung an das Abonnement der Rolle
    P->>I: receive
    alt verarbeitet oder endgültig abgewiesen
      I-->>P: ACKNOWLEDGE
      P->>B: quittieren
    else Fehler oder noch nicht möglich
      I-->>P: RETRY
      P->>B: erneute Zustellung, nichts verwerfen
    end
  end
```

Die Zeile der Outbox, die [`ARC-057`](#arc-057) versendet, entsteht im Commit der Mutation
([SPEC-026](specification.md#spec-026--unitofwork-und-outbox)).

## Integrationen — [ARC-107](#arc-107) und [ARC-108](#arc-108)

Die Integrationen für Spring Boot ([`ARC-107`](#arc-107)) und Micronaut ([`ARC-108`](#arc-108)) sind optionale Adapter,
keine ist bevorzugt, und das Framework ist ohne jede nutzbar
([`LH-FA-16`](lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom)).
Sie bilden `FrameworkLifecycle` aus den Ports, die als Beans bereitstehen, reichen Konfiguration und Restore-Angabe
durch, binden von sich aus keinen anderen Adapter und enthalten keine Fachlogik. Die Initialisierung läuft beim Start
des Containers, bevor er sich als bereit meldet; ein Fehler bricht den Start ab. Micronaut verdrahtet zur
Übersetzungszeit. Versionen und die Nachweise vor der Umsetzung stehen in
[SPEC-432](specification.md#spec-432--integrationen-für-spring-boot-und-micronaut).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    APP["Anwendung: Container mit Beans der Ports"] --> ITG["ARC-107 oder ARC-108 Integration"]
    ITG -->|"initialize, shutdown"| LC["ARC-103 FrameworkLifecycle"]
    ITG -->|"Beans als Umsetzungen"| PT["Driven Ports"]
    LC --> PT
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Spezifikation zum Diagramm: [SPEC-432](specification.md#spec-432--integrationen-für-spring-boot-und-micronaut).

## Lebenszyklus der Identität — [ARC-059](#arc-059) und [ARC-060](#arc-060)

Eine Identität hat den Zustand `PLANNED` (Eintritt steht bevor), `ACTIVE`, `DISABLED` (mit Grund der Deaktivierung)
oder `DELETED`. [`ARC-059`](#arc-059) führt Zustand, Übergänge und die Daten für Eintritt, Rückkehr, Austritt und
Wiedereintritt ([`LH-FA-48`](lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt)); [`ARC-060`](#arc-060) löst
die fälligen Übergänge aus, je Mandant in dessen Kontext. Zustand und Grund bestimmen den Sollzustand der Konten in den
Zielen; für `PLANNED` entsteht weder Konto noch Auftrag, und die Connectoren erhalten nur den Sollzustand, nie Zustand,
Grund oder Datum ([SPEC-225](specification.md#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund)). Die Übergänge
und ihre Berechtigungen stehen in
[SPEC-224](specification.md#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge) Nr. 3, Daten und
Zeitzone in [SPEC-339](specification.md#spec-339--datierter-eintritt-austritt-und-wiedereintritt), die Zeitsteuerung in
[SPEC-226](specification.md#spec-226--zeitgesteuerte-übergänge-und-löschfrist); eine Genehmigung für Übergänge des
Lebenszyklus gibt es nicht.

In der Transaktion eines Übergangs melden sich die abhängigen Module über Verträge, ohne dass `open-iam-identity` von
ihnen abhängt: Beim Austritt entzieht [`ARC-076`](#arc-076) die Zuweisungen, auch noch nicht begonnene, beendet gültige
Ausnahmen und weist danach neue Zuweisungen ab; offene Zugriffsanfragen scheitern ([`ARC-077`](#arc-077)), auch beim
Löschen; Ruheeinträge entstehen ([`ARC-092`](#arc-092)), und eine wirksame Verantwortung für Dienstidentitäten fällt weg
([`ARC-091`](#arc-091)). Beim Austritt beendet [`ARC-109`](#arc-109) außerdem die Zugriffe aus Anfragen, und die
Vertretungen der Identität enden ([`ARC-111`](#arc-111)). Bei einer Sicherheitssperre entfallen Zustimmungen der
Identität und ihre offenen Anforderungen der Principal-Zuordnung; bei der Sperre einer Identität der Art `PERSON`, nicht
bei der einer verantworteten Dienstidentität, enden die von ihrer Person festgelegten Vertretungen
([`ARC-111`](#arc-111)). Das Entfernen von Beziehungen beim Austritt, zum Fristende, durch Widerruf und aus der
Rezertifizierung prüft keine Validierungsregel, ebenso wenig das Zurückschreiben berechneter Werte
([SPEC-461](specification.md#spec-461--regeln-und-wirkungen) Nr. 3 d) und e)); eine Regel kann danach verletzt sein.

Gelöscht wird eine Identität mit Konten in Zielen erst in `DELETED`, wenn für jedes Ziel entweder der jüngste Auftrag
verifiziert und das Konto deaktiviert ist oder eine auditierte Freigabe gilt: weil das Ziel entfernt ist oder dort
belegt nie ein verwaltetes Konto bestand. `open-iam-provisioning` entfernt dann die Aufzeichnungen der Konten, ohne die
Ziele aufzurufen ([SPEC-125](specification.md#spec-125--relationen-und-löschen) i)).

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

Spezifikation zum Diagramm: [SPEC-225](specification.md#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund),
[SPEC-224](specification.md#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge),
[SPEC-339](specification.md#spec-339--datierter-eintritt-austritt-und-wiedereintritt),
[SPEC-226](specification.md#spec-226--zeitgesteuerte-übergänge-und-löschfrist),
[SPEC-461](specification.md#spec-461--regeln-und-wirkungen),
[SPEC-125](specification.md#spec-125--relationen-und-löschen).

War eine Identität nie `ACTIVE` und ist ihr Eintritt noch künftig, führt das Reaktivieren oder Aufheben einer Sperre
nach `PLANNED` statt nach `ACTIVE`.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    LSC["ARC-060 Zeitsteuerung"] -->|"fälliger Übergang, Auslöser System"| LCY["ARC-059 Lebenszyklus der Identität"]
    CMD["ARC-007 Driving Adapter: Befehl eines Principals"] --> LCY
    RUN["ARC-093 Lauf einer führenden Quelle"] -->|"Daten, Austritt"| LCY
    LCY -->|"Verträge in derselben Transaktion"| PART["ARC-076, ARC-077, ARC-091, ARC-092, ARC-109, ARC-111"]
    LCY -->|"Zustand und Grund"| PROV["ARC-005 Provisioning-Komponente: Sollzustand aus Zustand und Grund"]
    LCY -->|"Datensatz, Audit, Outbox in einer Transaktion"| D[("ARC-013 Persistenz")]
    PROV -->|"Aufträge je Ziel in derselben Transaktion; ältere Aufträge des Paars sind überholt; nach DELETED anlegend"| D
    LCY --> AUD["ARC-056 Audit-Komponente"]
    D --> RLY["ARC-057 Outbox-Relay"]
    RLY --> SUB["Empfänger von IdentityLifecycleChanged.v1"]
    D -->|"wartender Auftrag"| PROV
    PROV --> PORT["ARC-049 Provisionierungs-Port: nur Sollzustand"]
    PORT --> CON["ARC-050 bis ARC-054, ARC-074, ARC-114 Connector"]
    CON --> T["ARC-017 Zielsystem"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Spezifikation zum Diagramm:
[SPEC-224](specification.md#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge),
[SPEC-225](specification.md#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund),
[SPEC-226](specification.md#spec-226--zeitgesteuerte-übergänge-und-löschfrist).

## Governance — [ARC-075](#arc-075) bis [ARC-081](#arc-081)

Die Governance ist je Mandant geführt und liegt in zwei IAM-Modulen: `open-iam-access` hält, was eine Zuweisung oder
einen Zugriff gültig macht (Rollenkatalog, Zuweisungen, Zugriffsangebote, Zugriffe, Schranken), `open-iam-governance`
die Verfahren darum (Anfragen, Bestellkatalog, Vertretungen, Ausnahmen, Rezertifizierung, Berichte).
`open-iam-governance` hängt von `open-iam-access` ab, nie umgekehrt. Die Übergänge, ihre Berechtigungen und Grenzwerte
stehen in der Spezifikation; die Sicht zeigt nur, wo sie stecken.

- a) **Rollenkatalog ([`ARC-075`](#arc-075)).** Eine Rolle ist ein Objekt eines Framework-Typs in genau einem Mandanten.
  Jede Änderung der Rollendefinition, vom Anlegen bis zum Löschen, ist bis zur Freigabe durch eine zweite Person ein
  offener Vorschlag, höchstens einer je Rolle; erst die Freigabe ändert die Rolle und löst die Neuberechnung des
  Sollzustands aus. Nicht freigeben kann, wessen Person die Rolle trägt oder offen angefragt hat, und niemand benennt
  sich selbst als verantwortlich ([`ARC-089`](#arc-089)). Das Audit nennt Kennungen, Berechtigungsnamen und Kennzeichen,
  keine Namen und Beschreibungen. Eine Änderung braucht zwei Personen mit Identität, das Anlegen eine dritte als
  verantwortliche; welche Principals das sind und wie ihre Berechtigungen entstehen, liegt bei der Anwendung
  ([SPEC-308](specification.md#spec-308--rollenkatalog-und-freigabe-der-rollenänderung) Nr. 8). Rollen und Zuweisungen
  sind über die allgemeine Objekt- und Relationsverwaltung ([`ARC-002`](#arc-002)) nicht schreibbar, nur über diese Use
  Cases.
- b) **Zuweisungsschranke ([`ARC-076`](#arc-076)).** Jede Zuweisung entsteht auf diesem einen Weg, gleich ob aus einer
  genehmigten Anfrage, direkt, aus einem Prozess des Regelkatalogs ([`ARC-087`](#arc-087)) oder als Verlängerung. Die
  Schranke prüft in der Transaktion des Schreibens die Genehmigungspflicht aus Kennzeichen, Mehrnutzer- und
  Service-Account-Rechten, Höchstdauer, Zustand und Art der Identität und Funktionstrennung je Person mit gültigen
  Ausnahmen; sie weist eine direkte Zuweisung an die eigene Person und eine Zuweisung an auslösende Personen einer
  Verarbeitung ab ([SPEC-309](specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 3). Zuweisungen an die
  Identitäten derselben Person und das Benennen ihrer Verantwortlichen werden dabei gegeneinander serialisiert. Die
  Sollzustandsberechnung ([`ARC-005`](#arc-005)) liest nur wirksame Zuweisungen.
- c) **Anfragen ([`ARC-077`](#arc-077)).** Eine Anfrage hat sieben Zustände (Diagramm). Rolle bzw. Zugriffsangebot legen
  bis zu drei Genehmigungsstufen fest, die nacheinander entschieden werden: Vorgesetzte des Begünstigten
  ([`ARC-091`](#arc-091)), Verantwortliche (der Rolle bzw. des Zielobjekts) oder benannte Genehmigende. Statt selbst
  bestimmt zu sein, kann jemand eine bestimmte Person vertreten ([`ARC-111`](#arc-111)). Jede Zustimmung braucht die
  ausdrückliche Erlaubnis der Policy ([`ARC-006`](#arc-006)) und folgt der Vier-Augen-Regel über Identität und Person
  aus der Zuordnung ([`ARC-089`](#arc-089)); die Zuordnung der Zustimmungen zu den Stufen steht in
  [SPEC-310](specification.md#spec-310--zugriffsanfragen-und-genehmigung) Nr. 4. Verantwortliche und Vorgesetzte lesen
  Anfragen, auch beendete, nur mit dieser Erlaubnis, der Antragsteller seine eigene ohne weitere. Wer eine Anfrage in
  diesem Zeitpunkt entscheiden darf, liest sie, solange er das darf; sonst geben Benennung und Vertretung kein
  Leserecht. Unter den Bedingungen von [SPEC-310](specification.md#spec-310--zugriffsanfragen-und-genehmigung) Nr. 9 und
  [SPEC-425](specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte) Nr. 5 entfällt eine Zustimmung wieder,
  samt denen höherer Stufen. Genehmigung und Ausführung sind getrennte Schritte; die Ausführung wird nach einem Abbruch
  genau einmal nachgeholt, und ein vorübergehender technischer Fehler oder die Sperre des Mandanten lassen die Anfrage
  nicht scheitern.
- d) **Funktionstrennung ([`ARC-078`](#arc-078)).** Geprüft wird je Person, auch beim Benennen einer Verantwortlichen.
  Die Regeln gehören zum Regelkatalog ([`ARC-019`](#arc-019)) und werden wie Regelpakete freigegeben
  ([`ARC-025`](#arc-025)). Ausnahmen sind befristet, vom Security Officer mit Erlaubnis der Policy genehmigt und nicht
  vom Begünstigten; wer die Ausnahme genehmigt, genehmigt nicht die zugehörige Anfrage und weist die nur durch sie
  zulässige Rolle weder selbst noch durch eine Verarbeitung zu. Eine Ausnahme deckt die Identitäten, an denen die Policy
  sie bei der Genehmigung erlaubt hat ([SPEC-311](specification.md#spec-311--funktionstrennung-und-ausnahmen) Nr. 4).
  Eine neue Regel meldet Konflikte und entzieht nichts.
- e) **Rezertifizierung und Berichte ([`ARC-079`](#arc-079), [`ARC-080`](#arc-080)).** Eine Kampagne umfasst Rollen,
  Zugriffsangebote oder Identitäten und entzieht über [`ARC-076`](#arc-076) bzw. [`ARC-109`](#arc-109); Berichte führen
  auch Zugriffe; ohne ausdrückliche Festlegung der Kampagne eskaliert das Fristende nur. Eine Kampagne entsteht nur,
  wenn die Policy ([`ARC-006`](#arc-006)) jedem benannten Prüfenden das Entscheiden erlaubt und niemand sich selbst
  benennt. Eine angelegte Kampagne wird nicht geändert. Legt sie den automatischen Entzug fest, wird ihr Start
  vorgelegt, und sie startet erst mit der Zustimmung einer zweiten Person ([`ARC-089`](#arc-089)), nicht der anlegenden
  oder vorlegenden; ein Restore und das Fristende lassen eine offene Vorlage verfallen. Die Zustimmende ruft vorher den
  Umfang ab, gefiltert auf das, was sie lesen darf, und nennt dessen Prüfsumme, die auch das Verborgene erfasst; bei
  geändertem Umfang, fehlendem Leserecht oder einer Position, über die kein benannter Prüfender entscheiden darf, wird
  abgewiesen ([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 7). Liegt die Frist in einem Sperrzeitraum des
  Mandanten ([`ARC-073`](#arc-073)) oder bestand die Kampagne im Stand eines angegebenen Restores, entzieht das
  Fristende dauerhaft nicht, sondern eskaliert ([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 8). Prüfende
  und der Security Officer entscheiden und lesen nur mit ausdrücklicher Erlaubnis der Policy. Der Bericht liest den
  aktuellen Stand und löst keine Rückführung aus.
- f) **Zeitsteuerung ([`ARC-081`](#arc-081)).** Ein Worker je Modul führt die zeitgesteuerten Übergänge als Auslöser
  System aus, nach dem Muster von [`ARC-060`](#arc-060), darunter Beginn und Ende von Zugriffen und den Ablauf von
  Vertretungen.

Der Security Officer ist eine feste Systemrolle `security-officer` außerhalb des Rollenkatalogs; wer sie wem zuteilt,
entscheidet die Anwendung, und das Framework erfährt es über den Port `SystemRoleProvider` ([`ARC-082`](#arc-082)). Die
Rolle allein berechtigt zu nichts, die Policy ([`ARC-006`](#arc-006)) teilt ihm jede Berechtigung ausdrücklich zu. Er
verantwortet je Mandant, wer Regelpakete freigeben darf ([`ARC-025`](#arc-025)), und die Policy der Keycloak-Anbindung
([`ARC-050`](#arc-050)). Für beides hat das Framework keine Berechtigung: Die Liste übernimmt `AllowlistPort`
([`ARC-090`](#arc-090)) ohne Sicherheitskontext; Weg und Zugriffsprüfung liegen bei der Anwendung. Eine geänderte Liste
der Freigeberschlüssel erfasst [`ARC-025`](#arc-025) beim Übernehmen im Audit; ohne Erfassung gilt sie nicht. Er ist
nicht der Security Owner des Projekts. Eine Genehmigung ist keine Aufgabe der Prozessausführung ([`ARC-004`](#arc-004))
und keines externen Workflow-Systems.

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
    DEP["ARC-111 Vertretung"] --> REQ
    DEP --> REC
    CATL["ARC-110 Bestellkatalog (liest)"] -->|"dieselbe Prüfung wie der Antrag"| REQ
    DRV --> DEP
    DRV --> CATL
    DRV -->|"Angebot mit Freigabe, direkt, soweit zulässig"| ACG["ARC-109 Zugriffsangebote und Zugriffsschranke"]
    REQ -->|"Zugriff nach der Genehmigung"| ACG
    REC -->|"Entzug eines Zugriffs"| ACG
    SCH --> ACG
    ACG --> OBJ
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

Spezifikation zum Diagramm: [SPEC-308](specification.md#spec-308--rollenkatalog-und-freigabe-der-rollenänderung),
[SPEC-309](specification.md#spec-309--zuweisungen-und-zuweisungsschranke),
[SPEC-310](specification.md#spec-310--zugriffsanfragen-und-genehmigung),
[SPEC-425](specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte),
[SPEC-311](specification.md#spec-311--funktionstrennung-und-ausnahmen),
[SPEC-312](specification.md#spec-312--rezertifizierung).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    state "zurückgezogen" as zurueckgezogen
    state "ausgeführt" as ausgefuehrt
    [*] --> beantragt
    beantragt --> beantragt : Zustimmung, weitere Stufe offen
    beantragt --> genehmigt : Zustimmung, die die letzte Stufe erfüllt
    genehmigt --> beantragt : Entfall einer Zustimmung (System)
    beantragt --> beantragt : Entfall einer Zustimmung (System)
    beantragt --> abgelehnt : Ablehnung mit Begründung
    beantragt --> zurueckgezogen : Antragsteller
    beantragt --> verfallen : Antragsfrist (System)
    genehmigt --> ausgefuehrt : Zuweisung bzw. Entzug gespeichert
    genehmigt --> gescheitert : nicht ausführbar, Austritt oder Löschen (codierter Grund)
    beantragt --> gescheitert : Austritt oder Löschen, auch des Zielobjekts (codierter Grund)
  }
```

Spezifikation zum Diagramm: [SPEC-310](specification.md#spec-310--zugriffsanfragen-und-genehmigung),
[SPEC-425](specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte).

Eine Änderung der Rollendefinition ([`ARC-075`](#arc-075)) trägt genau einen Zustand aus `PENDING`, `APPLIED`,
`REJECTED` und `WITHDRAWN`. Der Vorschlag entsteht in `PENDING`, jeder Übergang außerhalb des Diagramms ist
`ROLE_CHANGE_STATE_INVALID`, und je Rolle ist höchstens ein Vorschlag `PENDING`
([SPEC-308](specification.md#spec-308--rollenkatalog-und-freigabe-der-rollenänderung) Nr. 2):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> PENDING : PROPOSE, Anlegen, Ändern oder Löschen der Rolle
    PENDING --> APPLIED : APPROVE durch eine zweite Person
    PENDING --> REJECTED : REJECT
    PENDING --> WITHDRAWN : WITHDRAW, nur der Vorschlagende
  }
```

Das Rollenobjekt entsteht, ändert sich oder entfällt erst mit `APPLIED`; bis dahin gilt die bisherige Definition, und
eine neu vorgeschlagene Rolle verhält sich wie nicht vorhanden
([SPEC-308](specification.md#spec-308--rollenkatalog-und-freigabe-der-rollenänderung)
Nr. 2 b) und Nr. 5). Die Abweisungen der Freigabe lassen den Vorschlag `PENDING`
([SPEC-308](specification.md#spec-308--rollenkatalog-und-freigabe-der-rollenänderung)
Nr. 3 c) und e),
[SPEC-348](specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 12); `REJECT` und `WITHDRAW`
prüfen die vorlegende Person nicht.

Spezifikation zum Diagramm: [SPEC-308](specification.md#spec-308--rollenkatalog-und-freigabe-der-rollenänderung),
[SPEC-348](specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person).

Eine Zuweisung ([`ARC-076`](#arc-076)) trägt genau einen Zustand aus `SCHEDULED`, `ACTIVE` und `ENDED`; `ENDED` ist
terminal, und je Mandant, Identität und Rolle ist höchstens eine Zuweisung nicht `ENDED`
([SPEC-309](specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 1 b) und Nr. 2):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> SCHEDULED : neue Zuweisung, validFrom nach now oder Identität noch nie ACTIVE
    [*] --> ACTIVE : neue Zuweisung sonst
    SCHEDULED --> ACTIVE : Beginn, ohne everActive mit der ersten Aktivierung (System)
    SCHEDULED --> ENDED : REVOKED, Entzug über die Schranke, direkt, auf Anfrage oder durch einen Prozess
    SCHEDULED --> ENDED : EXPIRED, validTo erreicht (System)
    SCHEDULED --> ENDED : LIFECYCLE, Identität nach DISABLED mit LEFT oder Löschen der Identität (System)
    SCHEDULED --> ENDED : RECERTIFICATION, Entscheidung REVOKE der Kampagne
    ACTIVE --> ENDED : REVOKED, Entzug über die Schranke, direkt, auf Anfrage oder durch einen Prozess
    ACTIVE --> ENDED : EXPIRED, validTo erreicht (System)
    ACTIVE --> ENDED : LIFECYCLE, Identität nach DISABLED mit LEFT (System)
    ACTIVE --> ENDED : RECERTIFICATION, Entscheidung REVOKE der Kampagne
  }
```

Die Relation `role_assignment` besteht genau, solange die Zuweisung `ACTIVE` ist; eine Verlängerung ersetzt nur
`validTo` und ändert den Zustand nicht
([SPEC-309](specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 1 c) und Nr. 2,
[SPEC-315](specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung) Nr. 3). Der direkte Entzug beendet eine
Zuweisung in `SCHEDULED` oder `ACTIVE` mit `REVOKED`; Entzüge durch Anfrage, Lebenszyklus, Fristende, Rezertifizierung
und Prozesse laufen über dieselbe Schranke, und der Austritt beendet auch noch nicht begonnene Zuweisungen
([SPEC-309](specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 5 und Nr. 6). Das Ende nach `validTo`
setzt die Zeitsteuerung; Berichte und Prüfungen behandeln eine Zuweisung mit `validTo` ≤ `now` schon vorher als beendet
([SPEC-315](specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung) Nr. 4, Nr. 5 c) und Nr. 6). Die
Entscheidung `REVOKE` einer Kampagne beendet sie mit `RECERTIFICATION`
([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 3 b)).

Spezifikation zum Diagramm: [SPEC-309](specification.md#spec-309--zuweisungen-und-zuweisungsschranke),
[SPEC-315](specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung),
[SPEC-312](specification.md#spec-312--rezertifizierung).

Eine Ausnahme der Funktionstrennung ([`ARC-078`](#arc-078)) trägt genau einen Zustand aus `ACTIVE`, `EXPIRED` und
`ENDED`; gültig ist sie nur in `ACTIVE`
([SPEC-311](specification.md#spec-311--funktionstrennung-und-ausnahmen) Nr. 4 und Nr. 4 e)):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> ACTIVE : Genehmigung durch den Security Officer
    ACTIVE --> EXPIRED : validUntil erreicht (System)
    ACTIVE --> ENDED : genannte Identität oder Identität der Person nach DISABLED mit LEFT (System)
    ACTIVE --> ENDED : Person der genannten Identität nicht mehr personId (System)
  }
```

Gültig ist die Ausnahme, solange `now` < `validUntil` und die Person der genannten Identität `personId` ist; danach
setzt die Zeitsteuerung sie auf `EXPIRED`; Widerruf und Verlängerung gibt es nicht. Eine beendete
Ausnahme lebt bei einer Rückkehr nicht auf
([SPEC-311](specification.md#spec-311--funktionstrennung-und-ausnahmen) Nr. 4 c) und e)). Nach dem Ablauf einer
Ausnahme meldet `open-iam-governance` die bestehenden Konflikte und entzieht nichts
([SPEC-311](specification.md#spec-311--funktionstrennung-und-ausnahmen) Nr. 6).

Spezifikation zum Diagramm: [SPEC-311](specification.md#spec-311--funktionstrennung-und-ausnahmen),
[SPEC-315](specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung).

Eine Kampagne der Rezertifizierung ([`ARC-079`](#arc-079)) trägt genau einen Zustand aus `DRAFT`, `PENDING`, `RUNNING`,
`ESCALATED` und `CLOSED`; in der Tabelle der Vorlage für den Start mit automatischem Entzug ist jeder andere Übergang
`CAMPAIGN_STATE_INVALID` ([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 1, Nr. 4 und Nr. 7):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> DRAFT : Anlegen
    DRAFT --> RUNNING : START ohne autoRevoke, je Position des Umfangs OPEN
    DRAFT --> CLOSED : START ohne autoRevoke und ohne Position
    DRAFT --> PENDING : START mit autoRevoke, Vorlage
    PENDING --> RUNNING : APPROVE durch eine zweite Person, je Position des Umfangs OPEN
    PENDING --> CLOSED : APPROVE ohne Position
    PENDING --> DRAFT : REJECT
    PENDING --> DRAFT : WITHDRAW, nur der Principal in startedBy
    PENDING --> DRAFT : Verfall am Fristende (System)
    PENDING --> DRAFT : Verfall nach einem Restore (System)
    RUNNING --> ESCALATED : Fristende, eine Position bleibt OVERDUE (System)
    RUNNING --> CLOSED : Fristende ohne Position OVERDUE (System)
    RUNNING --> CLOSED : keine Position OPEN oder OVERDUE, auch vor deadline
    ESCALATED --> CLOSED : keine Position OVERDUE mehr
  }
```

Der Übergang nach `RUNNING` legt je Zuweisung und je Zugriff des Umfangs, die dann bestehen oder vorgemerkt sind, eine
Position an; später entstehende gehören nicht dazu
([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 2 b)). In `PENDING` gibt es keine Position und keine
Entscheidung, und der Rückweg nach `DRAFT` erlaubt ein erneutes `START`, solange `deadline` in der Zukunft liegt
([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 7 a)). Ein Restore mit `RestoreNotice` führt jede Kampagne
in `PENDING` nach `DRAFT`
([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 7 e)). `autoRevokeBlocked` ist ein Feld der Kampagne, das
nie entfernt wird; mit ihm entzieht das Fristende nicht, sondern eskaliert
([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 8 c)).

Eine Position der Kampagne trägt genau einen Zustand aus `OPEN`, `CONFIRMED`, `REVOKED`, `OVERDUE` und `LAPSED`
([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 1):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> OPEN : Übergang der Kampagne nach RUNNING
    OPEN --> CONFIRMED : CONFIRM durch eine Prüfende, vor deadline
    OPEN --> REVOKED : REVOKE durch eine Prüfende, vor deadline
    OPEN --> REVOKED : Fristende mit autoRevoke ohne autoRevokeBlocked, decidedBy System
    OPEN --> OVERDUE : Fristende sonst, overdueAt gesetzt (System)
    OPEN --> LAPSED : Zuweisung bzw. Zugriff anderweitig beendet, bei Ereignis, Entscheidung, Fristende oder Bericht
    OVERDUE --> CONFIRMED : CONFIRM durch den Security Officer
    OVERDUE --> REVOKED : REVOKE durch den Security Officer
    OVERDUE --> LAPSED : Zuweisung bzw. Zugriff anderweitig beendet, bei Ereignis, Entscheidung oder Bericht
    CONFIRMED --> LAPSED : Zuweisung bzw. Zugriff anderweitig beendet, Kampagne nicht CLOSED, Entscheidung bleibt im Bericht
  }
```

Die erste Entscheidung gilt, und die zweite über dieselbe Position ist `RECERTIFICATION_ITEM_DECIDED`
([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 3 a) und c)). Endet die Zuweisung bzw. der Zugriff einer
Position anderweitig, nicht durch den Entzug der Kampagne selbst, wird sie `LAPSED`, auch eine `CONFIRMED`, deren
Entscheidung im Bericht bleibt; eine `REVOKED` bleibt `REVOKED`, in einer `CLOSED` Kampagne bleibt eine `CONFIRMED`
`CONFIRMED`, und der Bestand wird bei Ereignis, Entscheidung, Fristende und Bericht geprüft
([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 5). Vor `deadline` entscheidet in `RUNNING` eine Position
`OPEN` nur, wer in `reviewers` steht und dem die Policy `recertification.decide` ausdrücklich erlaubt; in
`ESCALATED` entscheidet eine Position `OVERDUE` allein der Security Officer
([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 3). `CONFIRM` ändert die Gültigkeit nicht, `REVOKE` beendet
die Zuweisung bzw. den Zugriff mit `RECERTIFICATION` ([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 3 b)),
und eine Position `LAPSED` zählt ab dem Entfall nie als überfällig, ein vorher gesetztes `overdueAt` bleibt als Beleg
([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 4 und Nr. 5).

Spezifikation zum Diagramm: [SPEC-312](specification.md#spec-312--rezertifizierung),
[SPEC-424](specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung).

Anlegen und Start einer Kampagne ([`ARC-079`](#arc-079)); eine angelegte Kampagne wird nicht geändert
([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 2 und Nr. 7):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant M as Anlegende und Vorlegende (recertification.manage)
  participant Z as Zustimmende (recertification.approve)
  participant R as ARC-079 Rezertifizierung
  participant Y as ARC-006 Policy
  participant U as ARC-056 Audit
  rect rgb(241,245,255)
    M->>R: Kampagne anlegen
    R->>R: Eingaben prüfen, danach prüfen, dass kein Prüfender der Anlegende selbst ist und keiner eine Dienstidentität hat
    R->>Y: je Prüfendem recertification.decide ausdrücklich erlaubt?
    alt Eingaben, Benennung und Erlaubnis in Ordnung
      R->>R: Kampagne in DRAFT anlegen
      R->>U: RECERTIFICATION_CHANGE, Anlage
    else abgewiesen
      R->>U: RECERTIFICATION_CHANGE, abgewiesene Anlage
    end
    M->>R: start
    alt autoRevoke nicht festgelegt
      R->>R: DRAFT nach RUNNING, je Zuweisung und Zugriff des Umfangs eine Position OPEN, ohne Position nach CLOSED
      R->>U: RECERTIFICATION_CHANGE, Start
    else autoRevoke festgelegt
      R->>R: DRAFT nach PENDING, Vorlage mit startedBy
      R->>U: RECERTIFICATION_CHANGE, Vorlage
      Z->>R: previewStart
      R-->>Z: gezeigter Umfang, previewDigest über den ganzen Umfang
      alt APPROVE mit dem Digest dieses Stands
        Z->>R: decideStart APPROVE mit previewDigest
        R->>R: in einer Transaktion approvedBy setzen, Positionen anlegen, nach RUNNING, ohne Position nach CLOSED
        R->>U: RECERTIFICATION_CHANGE, Zustimmung
      else Zustimmung abgewiesen
        R->>U: RECERTIFICATION_CHANGE, abgewiesene Zustimmung, Kampagne bleibt PENDING
      else Ablehnung
        Z->>R: decideStart REJECT
        R->>R: PENDING nach DRAFT
        R->>U: RECERTIFICATION_CHANGE, Ablehnung
      else Rücknahme
        M->>R: withdrawStart, nur der Principal in startedBy
        R->>R: PENDING nach DRAFT
        R->>U: RECERTIFICATION_CHANGE, Rücknahme
      else Fristende oder Restore
        Note over R,U: durch das System PENDING nach DRAFT, Verfall der Vorlage, auditiert
      end
    end
  end
```

Das Anlegen verlangt `recertification.manage` und erzeugt die Kampagne in `DRAFT`. Geprüft werden zuerst die Eingaben
(`CAMPAIGN_INVALID`), danach, dass kein Prüfender der Anlegende selbst ist (`SELF_APPOINTMENT_REJECTED`), dass kein
Prüfender eine Dienstidentität hat (`ACCESS_DENIED`), und zuletzt, dass die Policy jedem Prüfenden
`recertification.decide` ausdrücklich erlaubt (`CAMPAIGN_INVALID` ohne Datensatz); eine abgewiesene Anlage ist
auditiert ([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 2 a), c) und d),
[SPEC-314](specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz) Nr. 4 a)). Der
Start ohne `autoRevoke` führt von `DRAFT` nach `RUNNING` und legt je Zuweisung des Umfangs, die dann `SCHEDULED` oder
`ACTIVE` ist, und je Zugriff des Umfangs, der dann besteht oder vorgemerkt ist, eine Position `OPEN` an; ohne Position
ist die Kampagne `CLOSED` ([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 2 b)).

Mit `autoRevoke` führt der Start von `DRAFT` nach `PENDING`; die Zustimmende ruft vorher den Umfang ab, gefiltert auf
das, was sie lesen darf, mit einer Prüfsumme über den ganzen Umfang
([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 7 g)). `APPROVE` setzt in einer Transaktion `approvedBy`,
legt die Positionen an und führt die Kampagne nach `RUNNING`, ohne Position nach `CLOSED`; von gleichzeitiger
Zustimmung, Ablehnung, Rücknahme und Verfall, auch dem am Fristende, wirkt genau einer (Compare-and-Set auf `version`).
Eine abgewiesene Zustimmung, Ablehnung oder Rücknahme lässt den Zustand der Kampagne unverändert; die Rücknahme gehört
allein dem Principal in `startedBy`. Der Verfall nach einem Restore führt `open-iam-governance` über
`InitializationParticipant` aus, der Verfall am Fristende die Zeitsteuerung
([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 7 a), b), c) und e),
[SPEC-315](specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung) Nr. 4).

Entscheidung und Fristende einer laufenden Kampagne ([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 3,
Nr. 4 und Nr. 8):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant P as Prüfende (recertification.decide)
  participant S as Security Officer (recertification.escalation.decide)
  participant R as ARC-079 Rezertifizierung
  participant G as ARC-076 Zuweisungsschranke bzw. ARC-109 Zugriffsschranke
  participant T as ARC-081 Zeitsteuerung der Governance
  participant U as ARC-056 Audit
  rect rgb(241,245,255)
    P->>R: decide CONFIRM oder REVOKE über eine Position OPEN, vor deadline
    R->>R: Prüfreihenfolge der Entscheidung, die erste Entscheidung gilt
    alt CONFIRM
      R->>R: Position CONFIRMED, Gültigkeit unverändert
    else REVOKE
      Note over R,G: Entzug und Position REVOKED in derselben Transaktion, Reihenfolge der Kanten nicht festgelegt
      R->>G: Zuweisung bzw. Zugriff beenden mit RECERTIFICATION, mit Provisionierung
      R->>R: Position REVOKED
    end
    R->>U: RECERTIFICATION_CHANGE, Entscheidung
    R->>R: Kampagne CLOSED, sobald keine Position OPEN oder OVERDUE ist, auch vor deadline
    T->>R: Fristende einer Kampagne in RUNNING, now ab deadline
    Note over R,G: mit autoRevoke vorher Sperre des Mandanten und Restore prüfen
    loop je Position OPEN
      alt Zuweisung bzw. Zugriff beendet
        R->>R: Position LAPSED
      else autoRevoke ohne autoRevokeBlocked
        R->>R: overdueAt setzen
        R->>G: Entzug mit RECERTIFICATION
        R->>R: Position REVOKED, decidedBy System
      else
        R->>R: overdueAt setzen, Position OVERDUE
      end
    end
    alt keine Position OVERDUE
      R->>R: Kampagne CLOSED
    else eine Position bleibt OVERDUE
      R->>R: Kampagne ESCALATED
      R->>U: Audit-Ereignis der Eskalation
      R->>R: RecertificationEscalated.v1 in die Outbox, atomar mit der Änderung
      S->>R: decide über eine Position OVERDUE, nicht über die eigene
      R->>R: Kampagne CLOSED, sobald keine Position OPEN oder OVERDUE ist
    end
  end
```

Vor `deadline` entscheidet in `RUNNING` eine Position `OPEN` nur, wer in `reviewers` steht und dem die Policy
`recertification.decide` ausdrücklich erlaubt; in `ESCALATED` entscheidet eine Position `OVERDUE` allein, wem die
Policy `recertification.escalation.decide` ausdrücklich erlaubt. Die erste Entscheidung gilt (Compare-and-Set), und
eine abgewiesene Entscheidung ist auditiert; `REVOKE` beendet die Zuweisung über die Schranke bzw. den Zugriff über
`AccessGate` mit `RECERTIFICATION` in derselben Transaktion, mit Provisionierung und ohne Anfrage
([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 3 a) bis c)).

Ab `deadline` bearbeitet die Zeitsteuerung jede Kampagne in `RUNNING`: Eine Position `OPEN`, deren Zuweisung beendet
ist, wird `LAPSED`; die übrigen erhalten `overdueAt` und werden bei `autoRevoke` ohne `autoRevokeBlocked` entzogen
(`REVOKED`, `decidedBy` System), sonst `OVERDUE`. Bleibt eine Position `OVERDUE`, ist die Kampagne `ESCALATED`, mit
dem Audit-Ereignis der Eskalation und `RecertificationEscalated.v1`; sonst ist sie `CLOSED`. Der zeitgesteuerte
Fristablauf wird nach einem Ausfall nachgeholt und ruht, solange der Mandant gesperrt ist
([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 4,
[SPEC-315](specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung) Nr. 4 und Nr. 5). Jede Transaktion des
Laufs an einer Kampagne mit `autoRevoke` sperrt zuerst den Rechtezähler und liest danach den Mandantensatz; ist der
Mandant nicht `ACTIVE`, schreibt sie nichts, und liegt `deadline` in einer Sperre des Mandanten und fehlt
`autoRevokeBlocked`, setzt sie es vor dem ersten Entzug. Bei einem Restore mit `RestoreNotice` setzt
`open-iam-governance` es an jeder Kampagne mit `autoRevoke`, die nicht `CLOSED` ist; mit `autoRevokeBlocked` behandelt
der Lauf die Kampagne wie ohne `autoRevoke` ([SPEC-312](specification.md#spec-312--rezertifizierung) Nr. 8 a) bis c)).

Spezifikation zu den Diagrammen: [SPEC-312](specification.md#spec-312--rezertifizierung),
[SPEC-314](specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz),
[SPEC-315](specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung).

### Use-Case: LH-FA-39 — Zugriffsanfrage

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant P as Antragsteller
  participant A as Genehmigende je Stufe
  participant R as ARC-077 Zugriffsanfragen
  participant G as ARC-076 bzw. ARC-109
  participant W as ARC-005 Provisioning
  participant U as ARC-056 Audit
  rect rgb(241,245,255)
    P->>R: Antrag (Begünstigter, Rolle oder Angebot mit Zielobjekt, Art, Begründung, Gültigkeit)
    R->>G: Bedingungen des Antrags prüfen, bei Rollen auch Funktionstrennung
    R->>U: Ereignis Antrag ohne Begründungstext
    loop je offene Stufe, bis die letzte erfüllt ist
      A->>R: Zustimmung, selbst oder in Vertretung
      R->>R: Stufe, Erlaubnis und Vier-Augen-Regel (keine Person von Antragsteller oder Begünstigtem)
      R->>G: Bedingungen auf dem aktuellen Stand prüfen
      R->>U: Ereignis Zustimmung
    end
    R->>G: Ausführung
    alt Schranke lässt zu
      G->>W: Zuweisung bzw. Zugriff und Provisionierungsaufträge in einer Transaktion
      G-->>R: ausgeführt
    else nicht ausführbar
      G-->>R: gescheitert, codierter Grund
    end
    R->>U: Ereignis Ausführung bzw. Scheitern
  end
```

Spezifikation zum Diagramm: [SPEC-310](specification.md#spec-310--zugriffsanfragen-und-genehmigung),
[SPEC-425](specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte).

## Zugriffsangebote, Bestellkatalog und Vertretung — [ARC-109](#arc-109) bis [ARC-111](#arc-111)

- a) **Zugriffsangebote und Zugriffe ([`ARC-109`](#arc-109)).** Ein Angebot macht eine deklarierte Beziehungsart
  zwischen Identität und Zielobjekt beantragbar und wirkt erst mit der Freigabe durch eine zweite Person
  ([`LH-FA-52`](lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)). Der Zugriff ist die Beziehung
  selbst; Herkunft, Gültigkeit und wer die Verantwortlichen eines Zielobjekts gesetzt hat, führt `open-iam-access`. Die
  Zugriffsschranke hängt als `MutationGuard` an der Object-Komponente ([`ARC-002`](#arc-002)), sodass Relationsports,
  Objektänderung, Prozess und Lauf dieselbe Prüfung treffen. `open-iam-governance` schreibt Zugriffe nur über
  `AccessGate`.
- b) **Bestellkatalog ([`ARC-110`](#arc-110)).** Er prüft je Eintrag mit derselben Funktion wie der Antrag, ändert
  nichts und verlangt keine Leseberechtigung auf Rolle, Angebot oder Zielobjekt; was er je Aufrufer zeigt, steht in
  [SPEC-413](specification.md#spec-413--auswahl-der-beantragbaren-rollen).
- c) **Vertretung ([`ARC-111`](#arc-111)).** Die vertretene Person oder ihre Vorgesetzte legt sie befristet fest,
  höchstens für die konfigurierte Höchstdauer. Der Vertretende handelt im eigenen Namen, braucht eigene Erlaubnisse, und
  die vertretene Person müsste selbst entscheiden dürfen; die Eskalation einer Kampagne vertritt niemand
  ([`LH-FA-39`](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
  [SPEC-412](specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren)).
- d) **Ausnahme für Zustimmende.** Aus der Genehmigung eines Zugriffs darf Zustimmenden und Vertretenen allein eine
  Erlaubnis an der begünstigten Identität selbst oder an genau dieser Beziehung zuwachsen. [`ARC-085`](#arc-085) prüft
  mit dieser Ausnahme; die Urheber ([`ARC-086`](#arc-086)) tragen sie in die Verarbeitung weiter. Jeder andere Vorteil
  weist ab, und der Antragsteller ist nicht ausgenommen; beim Antrag auf Entzug eines eigenen Zugriffs zählt er wie beim
  direkten Entfernen ([SPEC-425](specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte) Nr. 3 d) und f) bis
  h), [SPEC-402](specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 9 j)). Jede Anfrage braucht die
  Zustimmungen aller Stufen, auch auf ein Angebot ohne Genehmigungskennzeichen
  ([SPEC-425](specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte) Nr. 3).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant P as Antragsteller
  participant C as ARC-110 Bestellkatalog
  participant R as ARC-077 Zugriffsanfragen
  participant A as Verantwortliche des Zielobjekts
  participant G as ARC-109 Zugriffsschranke (AccessGate)
  participant O as ARC-002 Object-Komponente
  rect rgb(241,245,255)
    P->>C: Auswahl für eine Identität
    C->>R: dieselbe Prüfung wie der Antrag, ohne zu schreiben
    C-->>P: Rollen, Angebote, Zielobjekte
    P->>R: Antrag auf Angebot und Zielobjekt
    A->>R: Zustimmung, geprüft auch auf eigene Vorteile (ARC-085)
    R->>G: Ausführung allein nach der letzten Stufe, auch ohne Genehmigungskennzeichen
    G->>O: Beziehung und Zugriffsdatensatz in einer Transaktion
    Note over G,O: mit künftigem Beginn legt die Zeitsteuerung die Beziehung später an
  end
```

Spezifikation zum Diagramm: [SPEC-413](specification.md#spec-413--auswahl-der-beantragbaren-rollen),
[SPEC-412](specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren),
[SPEC-425](specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte),
[SPEC-402](specification.md#spec-402--urheber-erzeuger-causes-und-träger).

Die Änderung eines Zugriffsangebots ([`ARC-109`](#arc-109)) trägt dieselben Zustände und Übergänge wie die einer
Rolle; je Angebot ist höchstens ein Vorschlag `PENDING`, und jeder Übergang außerhalb des Diagramms ist
`ACCESS_OFFER_CHANGE_STATE_INVALID`
([SPEC-423](specification.md#spec-423--zugriffsangebote-definition-und-freigabe)
Nr. 2):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> PENDING : PROPOSE, Anlegen, Ändern oder Löschen des Angebots
    PENDING --> APPLIED : APPROVE durch eine zweite Person
    PENDING --> REJECTED : REJECT
    PENDING --> WITHDRAWN : WITHDRAW, nur der Vorschlagende
  }
```

Das Angebot entsteht, ändert sich oder entfällt erst mit `APPLIED`: Vor der Freigabe eines `CREATE` verhält es sich
wie nicht vorhanden, bis zur Freigabe eines `UPDATE` oder `DELETE` gilt die bisherige Definition
([SPEC-423](specification.md#spec-423--zugriffsangebote-definition-und-freigabe)
Nr. 4). Die Abweisungen der Freigabe lassen den Vorschlag `PENDING`
([SPEC-423](specification.md#spec-423--zugriffsangebote-definition-und-freigabe)
Nr. 3 c), [SPEC-348](specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 12).

Spezifikation zum Diagramm: [SPEC-423](specification.md#spec-423--zugriffsangebote-definition-und-freigabe),
[SPEC-348](specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person).

Ein Zugriff ([`ARC-109`](#arc-109), `AccessGrantPort`) trägt genau einen Zustand aus `SCHEDULED`, `ACTIVE` und `ENDED`;
bei `ACTIVE` besteht die Beziehung, bei `SCHEDULED` nicht, und je Mandant, Beziehungsart, Identität und Zielobjekt ist
höchstens ein Datensatz nicht `ENDED`
([SPEC-424](specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung)
Nr. 1 b)):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> SCHEDULED : Ausführung der Anfrage, validFrom nach now oder Identität noch nie ACTIVE
    [*] --> ACTIVE : Ausführung der Anfrage sonst, mit der Beziehung
    [*] --> ACTIVE : direkt angelegte Beziehung unter einem wirksamen Angebot
    SCHEDULED --> ACTIVE : Beginn, ohne everActive mit der ersten Aktivierung (System)
    SCHEDULED --> ENDED : REVOKED, AccessGrantPort.revoke oder Entzug auf Anfrage
    SCHEDULED --> ENDED : EXPIRED, validTo erreicht (System)
    SCHEDULED --> ENDED : LIFECYCLE, Identität nach DISABLED mit LEFT, nur origin REQUEST (System)
    SCHEDULED --> ENDED : TARGET_DELETED, Löschen des Zielobjekts
    SCHEDULED --> ENDED : RECERTIFICATION, Entscheidung REVOKE der Kampagne
    ACTIVE --> ENDED : REVOKED, revoke oder Entfernen der letzten Relationsinstanz
    ACTIVE --> ENDED : EXPIRED, validTo erreicht (System)
    ACTIVE --> ENDED : LIFECYCLE, Identität nach DISABLED mit LEFT, nur origin REQUEST (System)
    ACTIVE --> ENDED : TARGET_DELETED, Löschen des Zielobjekts
    ACTIVE --> ENDED : RECERTIFICATION, Entscheidung REVOKE der Kampagne
  }
```

Zu jedem Zugriff, der entsteht, während ein wirksames Angebot seine Art nennt, führt das Framework einen Datensatz;
vor dem Angebot entstandene Beziehungen haben keinen
([SPEC-424](specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung)
Nr. 1 c)). Beginn ist fällig bei `now` ≥ `validFrom` an einer Identität mit `everActive`; ohne `everActive` entsteht die
Beziehung nie vor der ersten Aktivierung, und `AccessGrantPort.revoke` beendet auch einen vorgemerkten Datensatz mit
`REVOKED` (Nr. 4 und Nr. 4 a)). Der Austritt beendet allein Datensätze mit `origin.kind` `REQUEST`, andere Beziehungen
bleiben und ruhen, und das Löschen des Zielobjekts beendet alle nicht beendeten Datensätze zu ihm (Nr. 6 a) und c)).
Das Ende nach `validTo` setzt die Zeitsteuerung; Berichte, Katalog und Prüfungen behandeln einen Datensatz mit `validTo`
≤ `now` schon vorher als beendet (Nr. 4).

Spezifikation zum Diagramm:
[SPEC-424](specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung),
[SPEC-315](specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung),
[SPEC-312](specification.md#spec-312--rezertifizierung).

Eine Vertretung ([`ARC-111`](#arc-111)) trägt genau einen Zustand aus `ACTIVE`, `EXPIRED` und `ENDED`; `endReason` ist
`TERMINATED`, `LIFECYCLE` oder `MANAGER_CHANGED`
([SPEC-412](specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren) Nr. 1):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> ACTIVE : appoint, durch die vertretene Person oder ihre Vorgesetzte
    ACTIVE --> EXPIRED : validTo erreicht (System)
    ACTIVE --> ENDED : TERMINATED, end durch die Beteiligten oder die Vorgesetzte
    ACTIVE --> ENDED : LIFECYCLE, eine der beiden Identitäten nach DISABLED mit LEFT oder DELETED, gelöscht (System)
    ACTIVE --> ENDED : LIFECYCLE, Sicherheitssperre der Person, die festgelegt hat (System)
    ACTIVE --> ENDED : MANAGER_CHANGED, nur MANAGER, Wechsel der Vorgesetzten, Austritt oder Löschen der Festlegenden
  }
```

Beenden darf, wem die vertretene oder die vertretende Identität zugeordnet ist, und die wirksame Vorgesetzte der
vertretenen mit `deputy.end`; an einer nicht `ACTIVE` Vertretung ist es `DEPUTYSHIP_STATE_INVALID`
([SPEC-412](specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren) Nr. 4 a)). Die Wirkung endet mit
`validTo`, auch vor dem Lauf, und eine durch Lebenszyklus, Wechsel der Vorgesetzten oder Sicherheitssperre beendete
Vertretung lebt nicht wieder auf; die Sperre einer Dienstidentität beendet keine
([SPEC-412](specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren) Nr. 4 b) bis e)). Je vertretener
Identität überschneiden sich die Gültigkeiten ihrer Vertretungen im Zustand `ACTIVE` nicht, und wirksam ist eine
Vertretung nur in `ACTIVE` mit `validFrom` ≤ `now` < `validTo`
([SPEC-412](specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren) Nr. 3 c) und Nr. 5).

Spezifikation zum Diagramm: [SPEC-412](specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren),
[SPEC-315](specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung).

## Autorisierung — [ARC-082](#arc-082) bis [ARC-088](#arc-088)

Die eigene Autorisierung folgt [`LH-FA-50`](lastenheft.md#lh-fa-50--berechtigungsmodell) und
[`LH-FA-51`](lastenheft.md#lh-fa-51--berechtigungsabfragen). Die Sicht zeigt, wer wen fragt; Regeln, Aktionen,
Grenzen und Fehlercodes stehen in [SPEC-382](specification.md#spec-382--policy-port-und-autorisierungsschritt) bis
[SPEC-404](specification.md#spec-404--eigene-vorteile-durch-konten-und-zuordnungen-in-zielen).

- a) **Schritt und Port ([`ARC-082`](#arc-082)).** Jeder Use Case, der den Zugriff eines Principals prüft, geht durch
  den Autorisierungsschritt: Mandant, Identität ([`ARC-089`](#arc-089)) und ihr Zustand, Systemrolle, dann der
  `PolicyPort` mit der Lesesicht der Operation. Außer ihm und den Abfragen ruft niemand den Port. Die Bedingungen des
  Frameworks (Vier-Augen-Regeln, Zuweisungsschranke, Rechtegrenze, Mandantentrennung) gelten auch neben einer Erlaubnis.
  Worker, Zeitsteuerung, Prozesse und Neuberechnung handeln in einem Systemkontext, den allein das Framework erzeugt;
  welche Wege ohne Frage an den Port wirken, legt
  [SPEC-382](specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 5 fest. Die Mandantenverwaltung fragt
  die Policy der Installation, das Sperren des eigenen Mandanten die Policy des Mandanten
  ([SPEC-301](specification.md#spec-301--mandantenverwaltung) Nr. 3). Zum Anlegen erhält der Port für pseudonymisierte
  Attribute allein, dass ein Wert vorgeschlagen ist, weder Klartext noch Form
  ([SPEC-382](specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 1 h)). Ein Principal mit nicht
  aktiver Identität wird vor dem Port abgewiesen, auch bei der Aktivierung eines Berechtigungsmodells
  ([SPEC-382](specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 2 c)).
- b) **Ausgelieferte Policy ([`ARC-083`](#arc-083)).** `blf-policy` läuft im Prozess, ist kein Dienst und hat keinen
  eigenen Datenbestand: Sie liest über `PolicyDataSource` aus der Datenhaltung der Installation, und eine Änderung wirkt
  ohne verzögernden Zwischenspeicher. Das Berechtigungsmodell ist ein Regelpaket ([`ARC-019`](#arc-019)) mit Prüffällen,
  je Mandant und für die Installation, freigegeben und geordnet wie andere Regelpakete ([`ARC-025`](#arc-025)).
  Der Regelkatalog und die Modellprüfung verwenden `PolicyModelCompiler` im Geltungsraum des jeweiligen Pakets.
  Eine eigene Umsetzung kann die ausgelieferte Policy hinter dem Port ersetzen. Die Initialisierung verlangt
  eine angebundene Umsetzung
  ([`ARC-103`](#arc-103)).
- c) **Berechtigungsabfragen ([`ARC-084`](#arc-084)).** `PolicyQueryPort` wertet wie die Einzelentscheidung aus und
  simuliert Modellstände, ohne sie wirksam zu machen; er gilt für die ausgelieferte Policy.
- d) **Eigene Vorteile ([`ARC-085`](#arc-085)).** Ein Rechtezähler je Mandant im Grundschema serialisiert
  die Änderungen und die Aktivierung. Der Anwendungsfall hält die Mandantensicht für die Rechteprüfung
  vor dem ersten Lesen von Objekten und Relationen über `RightsChangeGuard` fest. Vor dem Schreiben vergleicht
  das Framework die Wirkung der bestimmten Änderung für die Handelnden, beim Zurückschreiben eines berechneten Werts
  mit unbekannten Urhebern für jede Identität des Mandanten. Bei Rechten prüft der Guard, bei
  Konten und Zuordnungen in Zielen der `DerivedEffectGuard`. `CalculatedValuePreview` bestimmt dafür berechnete
  Werte im Speicher derselben Transaktion. Mit einer eigenen Umsetzung
  entfällt die Prüfung der Rechte; was dann gilt, steht in
  [SPEC-386](specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) und
  [SPEC-404](specification.md#spec-404--eigene-vorteile-durch-konten-und-zuordnungen-in-zielen). Nicht jede Begünstigung
  wird abgewiesen: Wer ein Regelpaket oder eine Zieländerung mit einer zweiten Person freigibt, kann sich darin
  begünstigen, und beide stehen dafür ein ([`LH-FA-50`](lastenheft.md#lh-fa-50--berechtigungsmodell);
  [SPEC-404](specification.md#spec-404--eigene-vorteile-durch-konten-und-zuordnungen-in-zielen) Nr. 2 und Nr. 10,
  [SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme) Nr. 10). Zieländerungen
  prüft das Framework gar nicht auf eigene Vorteile; weitere Ausnahmen, etwa für eine von anderen genehmigte Zuweisung,
  stehen in [SPEC-402](specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 9, die für Zustimmende zu
  Zugriffen in [SPEC-425](specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte) Nr. 3 f).
- e) **Urheber ([`ARC-086`](#arc-086)).** Jeder Outbox-Eintrag, Auftrag und jede Prozessinstanz führt, wer die Wirkung
  ausgelöst hat; die Verarbeitung gibt die Urheber weiter, und Outbox- und Auftragsspeicher nehmen keinen Eintrag ohne
  sie an. Prüfungen gegen Selbstbegünstigung greifen damit auch hinter asynchronen Schritten. Veröffentlichte Ereignisse
  tragen die Urheber nicht; die Zeile der Outbox führt sie nach dem Versand bis zum Ende der Aufbewahrungsfrist
  ([SPEC-402](specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 3), ein ruhendes Ereignis eines
  gesperrten Mandanten bis zu seiner Verarbeitung
  ([SPEC-462](specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities) Nr. 6 g)).
- f) **Befehle eines Prozesses ([`ARC-087`](#arc-087)).** Ein Prozess wirkt nur über die abschließende Befehlsmenge;
  eine Activity gibt sie über `ProcessCommands`, und sie wirken nach ihrer Rückkehr gemeinsam mit dem Ende des Schritts.
  Während sie läuft, hält das Framework weder Transaktion noch Sperre
  ([SPEC-462](specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities) Nr. 5). Die Handler
  stellen Object-Komponente, `open-iam-access` und `open-iam-governance`; der Kern kennt von IAM nur Befehlsnamen und
  Feldwerte. Während einer Activity weisen die Driving Ports ändernde Aufrufe aus ihrem Ausführungskontext ab.
- g) **Unbestimmte Werte ([`ARC-088`](#arc-088)).** Wirkt eine Neuberechnung zu Gunsten eines Urhebers, bleibt der Wert
  unbestimmt; aus ihm folgt keine Erlaubnis. Dasselbe gilt, wenn die Neuberechnung nach dem Löschen eines Objekts, aus
  dem der Wert entstand, nicht gelingt. Über `UndeterminedValuePort` bestätigt ihn eine unbeteiligte Person nach
  einer Vorschau.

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
    UC --> UOW["Transaktion des Use Case (UnitOfWork): Mutation, Audit, Outbox, Aufträge mit Urhebern ARC-086"]
    UOW --> DB
    UOW --> WK["Verarbeitung: ARC-003 Neuberechnung, ARC-004 Prozess"]
    WK -->|"Befehle über ARC-087"| UC
    WK --> GUARD
    GUARD -->|"zu Gunsten beim Zurückschreiben"| UND["ARC-088 unbestimmter Wert, Bestätigen"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Spezifikation zum Diagramm: [SPEC-382](specification.md#spec-382--policy-port-und-autorisierungsschritt),
[SPEC-404](specification.md#spec-404--eigene-vorteile-durch-konten-und-zuordnungen-in-zielen),
[SPEC-301](specification.md#spec-301--mandantenverwaltung),
[SPEC-386](specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute),
[SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme),
[SPEC-402](specification.md#spec-402--urheber-erzeuger-causes-und-träger),
[SPEC-425](specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte).

## Identitäten — [ARC-089](#arc-089) bis [ARC-092](#arc-092)

- a) **Zuordnung der Principals ([`ARC-089`](#arc-089)).** Welche Identität ein Principal ist, bestimmt allein die
  Zuordnung des Frameworks ([`LH-FA-24`](lastenheft.md#lh-fa-24--providerneutrale-authentisierung)); sie wird bei jedem
  Aufruf vor der Berechtigung bestimmt, und eine Angabe des Driving Adapters, die abweicht, wird abgewiesen. Ein neuer
  Mandant ist im Startzustand, in dem ein berechtigter Principal direkt zuordnet; sobald zwei Personen eine Zuordnung
  haben oder hatten, braucht jede Änderung die Zustimmung einer zweiten Person. Nach dem Löschen einer Identität hält
  die Zuordnung den Principal nur noch als Suchschlüssel, den der Port `LookupKeyProvider` bildet. Der Vertrag
  `PrincipalIdentity` liefert allen Modulen Identität, Person und den Vergleich „dieselbe Person“ für entscheidende
  Handlungen ([SPEC-348](specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person)).
- b) **Betreiber-Eingänge ([`ARC-090`](#arc-090)).** Das Wiederöffnen des Startzustands (`PrincipalBootstrapPort`), die
  Bindungen von Quellen und Zielen (`OperatorBindingPort`) und die Freigeber-Schlüssel erreichen das Framework über die
  Anwendung. Die beiden Ports nehmen keinen Sicherheitskontext; kein Principal und keine Konfiguration eines Mandanten
  öffnet den Startzustand oder ändert Bindungen
  ([SPEC-347](specification.md#spec-347--wiederöffnen-des-startzustands-durch-den-betreiber),
  [SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber)). Bei den
  Freigeber-Schlüsseln prüft das Framework nicht, wer sie übergeben darf; im Mandanten verantwortet sie der Security
  Officer, Weg und Zugriffsprüfung liegen bei der Anwendung
  ([SPEC-336](specification.md#spec-336--übernahme-der-freigeberschlüssel),
  [SPEC-202](specification.md#spec-202--rollen-und-freigaben) Nr. 12). Ebenso ohne Sicherheitskontext behandelt der
  Betreiber fehlerhafte Vermerke der Ablage ([`ARC-525`](#arc-525)).
- c) **Organisation und Dienstidentitäten ([`ARC-091`](#arc-091)).** Einheiten bilden Bäume; Zugehörigkeit und
  Vorgesetzte sind verwaltete Relationen. Eine Identität ist Person oder Dienstidentität, die Dienstidentität mit
  verantwortlicher Person; fällt sie weg, entstehen Ereignis und Eintrag, und neue Zuweisungen scheitern bis zur
  Benennung. Die Vorgesetzte dient der Genehmigung ([`ARC-077`](#arc-077))
  ([`LH-FA-47`](lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte),
  [`LH-FA-49`](lastenheft.md#lh-fa-49--nicht-menschliche-identitäten)).
- d) **Ruhende Beziehungen ([`ARC-092`](#arc-092)).** Beim Austritt ruhen Beziehungen und Stellungen einer Identität,
  bis eine andere Person sie bestätigt ([`LH-FA-32`](lastenheft.md#lh-fa-32--lebenszyklus-der-identität)). Die
  Auswertung erfährt die ruhenden Relationen über `RestrictedRelationSource`, läuft mit und ohne sie und liefert bei
  Abweichung einen unbestimmten Wert; Berechtigungsmodell und Zielabbildungen leiten daraus nichts Gewährendes ab
  ([SPEC-340](specification.md#spec-340--ruhende-beziehungen)).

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

Die Anforderung einer Zuordnung ([`ARC-089`](#arc-089), `PrincipalLinkPort`) trägt genau einen Zustand aus `OPEN`,
`APPLIED`, `REJECTED`, `WITHDRAWN`, `EXPIRED` und `LAPSED`. Jeder Übergang außerhalb des Diagramms ist
`PRINCIPAL_REQUEST_STATE_INVALID`, und alle Endzustände sind endgültig
([SPEC-346](specification.md#spec-346--zuordnung-der-principals)
Nr. 5):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> OPEN : REQUEST durch den Anfordernden
    OPEN --> APPLIED : APPROVE durch eine zweite Person, alle Einträge in einer Transaktion
    OPEN --> REJECTED : REJECT durch einen Principal, der zustimmen dürfte
    OPEN --> WITHDRAWN : WITHDRAW, nur der Anfordernde
    OPEN --> EXPIRED : EXPIRE, dueAt erreicht (System)
    OPEN --> LAPSED : LAPSE, Sicherheitssperre der Identität des Anfordernden (System)
    OPEN --> LAPSED : LAPSE, Löschen einer betroffenen Identität (System)
    OPEN --> LAPSED : LAPSE, Restore, vor der Annahme von Schreibzugriffen (System)
    OPEN --> LAPSED : LAPSE, Änderung der Zuordnung des Principals oder der Zeile (System)
  }
```

`dueAt` ist der Zeitpunkt der Anforderung plus `ACCESS_REQUEST_PERIOD`. Zustimmen, Ablehnen und Zurückziehen setzen
`OPEN` und `now` < `dueAt` voraus; eine fällige, noch nicht verfallene Anforderung lässt sich bis zum Übergang nach
`EXPIRED` durch den Worker weder zustimmen noch ablehnen noch zurückziehen
([SPEC-346](specification.md#spec-346--zuordnung-der-principals)
Nr. 5 a), c), d) und f)). Findet eine Zustimmung einen Eintrag unzulässig, weist sie ab und ändert nichts; die
Anforderung bleibt `OPEN` ([SPEC-346](specification.md#spec-346--zuordnung-der-principals)
Nr. 5 e)). Das Aufheben der Sicherheitssperre belebt eine entfallene Anforderung nicht
([SPEC-346](specification.md#spec-346--zuordnung-der-principals)
Nr. 5 g), zu Löschen und Restore Nr. 7 und Nr. 8).

Die Öffnung des Startzustands durch den Betreiber ([`ARC-090`](#arc-090), `PrincipalBootstrapPort`) trägt je
`openingId` genau einen Zustand aus `OPEN` und `CLOSED`
([SPEC-347](specification.md#spec-347--wiederöffnen-des-startzustands-durch-den-betreiber) Nr. 2 d)):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> OPEN : open, Mandant aktiv und until innerhalb der Höchstdauer
    OPEN --> CLOSED : close(tenantId), erfasst je Öffnung
    OPEN --> CLOSED : Restore mit RestoreNotice, vor der Annahme von Anfragen
  }
```

Eine Öffnung wirkt, solange sie `OPEN` ist und `until` nicht erreicht ist; nach `until` und nach `close` wirkt sie
nicht wieder, auch nicht nach einem Neustart. Der Datensatz einer abgelaufenen Öffnung bleibt `OPEN`, bis `close` oder
ein Restore ihn auf `CLOSED` setzt. Ein erneutes `open` mit derselben `openingId` und demselben `until` ändert nichts,
`close` wirkt auch in einem gesperrten Mandanten, und das Framework öffnet nie selbst
([SPEC-347](specification.md#spec-347--wiederöffnen-des-startzustands-durch-den-betreiber) Nr. 2 bis Nr. 6).

Spezifikation zum Diagramm: [SPEC-348](specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person),
[SPEC-346](specification.md#spec-346--zuordnung-der-principals),
[SPEC-347](specification.md#spec-347--wiederöffnen-des-startzustands-durch-den-betreiber),
[SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber),
[SPEC-336](specification.md#spec-336--übernahme-der-freigeberschlüssel),
[SPEC-202](specification.md#spec-202--rollen-und-freigaben), [SPEC-340](specification.md#spec-340--ruhende-beziehungen).

## Führende Quellen — [ARC-093](#arc-093) und [ARC-094](#arc-094)

Eine führende Quelle liefert Identitäten eines Mandanten
([`LH-FA-45`](lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)). [`ARC-093`](#arc-093) besitzt
den Port `IdentitySource`; [`ARC-094`](#arc-094) setzt ihn für CSV-Dateien und [`ARC-113`](#arc-113) für SAP
SuccessFactors um, weitere Quellen sind eigene Adapter. [`ARC-113`](#arc-113) liest über ein Netz eines fremden Systems
(TB-13): Seiten, Werte und Verweise auf Folgeseiten sind unvertrauenswürdig. Damit zwischen Quelle und Ziel kein
Kreislauf entsteht, nennen Adapter und Connectoren die Angaben, die sie lesen bzw. schreiben, und [`ARC-093`](#arc-093)
und [`ARC-096`](#arc-096) weisen eine Überschneidung bei Vorschlag und Freigabe ab
([SPEC-509](specification.md#spec-509--kein-kreislauf-zwischen-führender-quelle-und-ziel)).

- a) Eine Konfiguration nennt für Ort und Zugang nur eine Bindung des Betreibers ([`ARC-090`](#arc-090)); sie trägt die
  deklarative Abbildung, die Schutzschwellen, den Zeitplan und das Verhalten beim Verschwinden und wirkt erst mit der
  Freigabe durch eine zweite Person
  ([SPEC-356](specification.md#spec-356--führende-quelle-konfiguration-abbildung-und-freigabe)).
- b) Ein Lauf, angefordert oder zeitgesteuert ([`ARC-098`](#arc-098)), liest die Quelle als Ganzes, bildet den Plan und
  prüft vor der ersten Änderung die Schutzschwellen. Er wendet an oder hält an; den angehaltenen Lauf gibt eine andere
  Person frei, oder er verfällt.
- c) Angewandt wird je Identität in eigener Transaktion über die Use Cases ([`ARC-002`](#arc-002),
  [`ARC-059`](#arc-059), [`ARC-091`](#arc-091)); der Lauf wirkt kraft der freigegebenen Konfiguration, ohne Erlaubnis je
  Änderung. Werte zu Gunsten Beteiligter hält er zurück.
- d) Verknüpfte, geführte Attribute ändert sonst niemand (`MutationGuard`). Entknüpfte und gelöschte Identitäten
  hinterlassen Sperren, die außerhalb der wiederherzustellenden Datenhaltung mitgeführt werden ([`ARC-097`](#arc-097)).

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

Spezifikation zum Diagramm: [SPEC-509](specification.md#spec-509--kein-kreislauf-zwischen-führender-quelle-und-ziel),
[SPEC-356](specification.md#spec-356--führende-quelle-konfiguration-abbildung-und-freigabe).

Der Vorschlag einer Konfiguration ([`ARC-093`](#arc-093)) trägt genau einen Zustand aus `PENDING`, `APPROVED`,
`REJECTED`, `WITHDRAWN` und `LAPSED`; je Quelle ist höchstens ein Vorschlag `PENDING`
([SPEC-356](specification.md#spec-356--führende-quelle-konfiguration-abbildung-und-freigabe)
Nr. 1 und Nr. 4):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> PENDING : Vorlegen der Konfiguration
    PENDING --> APPROVED : Freigabe durch eine zweite Person
    PENDING --> REJECTED : Ablehnung durch eine zweite Person
    PENDING --> WITHDRAWN : Rücknahme durch den Vorschlagenden
    PENDING --> LAPSED : Entfernen der Quelle
  }
```

Freigabe und Ablehnung setzen `PENDING` voraus und sind entscheidende Handlungen; der Entscheidende ist weder
derselbe Principal noch dieselbe Person wie der Vorschlagende
([SPEC-356](specification.md#spec-356--führende-quelle-konfiguration-abbildung-und-freigabe)
Nr. 4 a) und b)). Eine Freigabe, die wegen der vorlegenden Person abgewiesen wird, lässt den Vorschlag offen
([SPEC-348](specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person)
Nr. 12). Die Freigabe schreibt die nächste Version der Konfiguration und setzt die wirksame Version; bis dahin
gilt die bisherige Version unverändert
([SPEC-356](specification.md#spec-356--führende-quelle-konfiguration-abbildung-und-freigabe)
Nr. 4 c) und Nr. 5). Das Entfernen der Quelle lässt einen offenen Vorschlag `LAPSED` werden, und eine entfernte Quelle
wird nicht wieder aktiviert
([SPEC-356](specification.md#spec-356--führende-quelle-konfiguration-abbildung-und-freigabe)
Nr. 6).

Spezifikation zum Diagramm: [SPEC-356](specification.md#spec-356--führende-quelle-konfiguration-abbildung-und-freigabe),
[SPEC-348](specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person).

Ein Lauf einer Quelle ([`ARC-093`](#arc-093)) trägt genau einen Zustand aus `RUNNING`, `HELD`, `APPLYING`, `APPLIED`,
`PROBED`, `FAILED`, `EXPIRED` und `SUPERSEDED`; er entsteht in `RUNNING`, gleich ob angefordert, zeitgesteuert oder als
Probelauf ([SPEC-359](specification.md#spec-359--lauf-einer-führenden-quelle) Nr. 1 und Nr. 2):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> RUNNING : angefordert, zeitgesteuert oder Probelauf
    RUNNING --> HELD : ein Grund zum Anhalten trifft zu, kein Probelauf
    RUNNING --> APPLYING : kein Grund zum Anhalten, kein Probelauf
    RUNNING --> PROBED : Probelauf, Bericht ohne Wirkung
    RUNNING --> FAILED : Fehler des ganzen Laufs
    RUNNING --> EXPIRED : Restore (RESTORE)
    RUNNING --> EXPIRED : Entfernen der Quelle, nur Probelauf (SOURCE_REMOVED)
    HELD --> APPLYING : Freigabe nach der Vier-Augen-Regel vor dueAt
    HELD --> EXPIRED : dueAt erreicht (HOLD_PERIOD, System)
    HELD --> EXPIRED : Löschen einer Identität des Laufs (DATA_DELETED)
    HELD --> EXPIRED : Entfernen der Quelle (SOURCE_REMOVED)
    HELD --> EXPIRED : Restore (RESTORE)
    HELD --> SUPERSEDED : angeforderter Lauf derselben Quelle
    APPLYING --> APPLIED : alle Einträge angewandt oder mit CONFLICT ausgewiesen
    APPLYING --> FAILED : Quelle geändert oder Versuche erschöpft (SOURCE_APPLY_INCOMPLETE)
    APPLYING --> EXPIRED : Restore (RESTORE)
  }
```

Je Quelle läuft höchstens ein Lauf in `RUNNING` oder `APPLYING`; ein Probelauf zählt dabei nicht und läuft ohne Wirkung
daneben ([SPEC-359](specification.md#spec-359--lauf-einer-führenden-quelle) Nr. 3). Ein Lauf in `RUNNING`, der kein
Probelauf ist, plant nach abgelaufener Lease erneut; ein Probelauf führt keine Lease und plant nicht erneut, bricht
sein Worker ab, bleibt er ohne Wirkung in `RUNNING` und blockiert nichts; ein Lauf in `APPLYING` liest die Quelle
erneut und setzt die offenen Einträge fort, wenn der Stand der Quelle derselbe ist
([SPEC-359](specification.md#spec-359--lauf-einer-führenden-quelle) Nr. 8). Die Gründe zum Anhalten nennt
[SPEC-360](specification.md#spec-360--schutzschwellen-angehaltene-läufe-freigabe-und-verfall) Nr. 4; trifft einer zu,
ist der Lauf `HELD` ([SPEC-360](specification.md#spec-360--schutzschwellen-angehaltene-läufe-freigabe-und-verfall) Nr.
5). Die Transaktion, die den geplanten Lauf auf `HELD` oder `APPLYING` setzt, prüft die Schwellen über das Zeitfenster
([SPEC-360](specification.md#spec-360--schutzschwellen-angehaltene-läufe-freigabe-und-verfall) Nr. 3 d)); ein Probelauf
rechnet ebenso und endet in `PROBED` ([SPEC-359](specification.md#spec-359--lauf-einer-führenden-quelle) Nr. 9).

Die Freigabe setzt `HELD` und `now` vor `dueAt` voraus, ist eine entscheidende Handlung mit Vier-Augen-Regel und setzt
den Lauf per Compare-and-Set auf `APPLYING`; jede Abweisung lässt ihn `HELD`
([SPEC-360](specification.md#spec-360--schutzschwellen-angehaltene-läufe-freigabe-und-verfall) Nr. 7). Ein angeforderter
Lauf setzt den angehaltenen auf `SUPERSEDED`, ein Probelauf nicht
([SPEC-359](specification.md#spec-359--lauf-einer-führenden-quelle) Nr. 3 und Nr. 9). Der Worker setzt einen
angehaltenen Lauf nach `dueAt` auf `EXPIRED`
([SPEC-360](specification.md#spec-360--schutzschwellen-angehaltene-läufe-freigabe-und-verfall) Nr. 8); ebenso enden das
Löschen einer Identität des Laufs
([SPEC-360](specification.md#spec-360--schutzschwellen-angehaltene-läufe-freigabe-und-verfall) Nr. 10) und das Entfernen
der Quelle ([SPEC-356](specification.md#spec-356--führende-quelle-konfiguration-abbildung-und-freigabe) Nr. 6) einen
angehaltenen Lauf und einen Probelauf in `RUNNING` in `EXPIRED`, ein Restore
([SPEC-366](specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze)
Nr. 8) einen Lauf in `RUNNING`, `HELD` oder `APPLYING`. Aus `APPLIED`, `PROBED`, `FAILED`, `EXPIRED` und `SUPERSEDED`
nennt die Spezifikation keinen Übergang.

Spezifikation zum Diagramm: [SPEC-359](specification.md#spec-359--lauf-einer-führenden-quelle),
[SPEC-360](specification.md#spec-360--schutzschwellen-angehaltene-läufe-freigabe-und-verfall),
[SPEC-356](specification.md#spec-356--führende-quelle-konfiguration-abbildung-und-freigabe),
[SPEC-366](specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze).

## Bestandsaufnahme und Zielkonfiguration — [ARC-095](#arc-095) und [ARC-096](#arc-096)

- a) **Bestandsaufnahme ([`ARC-095`](#arc-095)).** Sie liest die Konten eines Ziels allein über `listAccounts`
  ([`ARC-049`](#arc-049)), stuft sie ein und hält nur den jüngsten Bericht. Konten, die ein Ziel nicht aufzählt, etwa
  Service-Accounts bei Keycloak, sucht der Connector zu den Abgleichswerten der Dienstidentitäten, die sie ihm nennt,
  verwaltete über ihre externe Kennung
  ([SPEC-450](specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen)). Zuordnen bestätigt genau
  die in der Vorschau gezeigten Änderungen, Ausnehmen verhindert die Übernahme; beides sind entscheidende Handlungen
  ([`LH-FA-46`](lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten)).
- b) **Erstübernahme und Eigentum.** Ein gefundenes, nicht verwaltetes Objekt übernimmt ein Auftrag nur bei bestätigter
  Zuordnung, eingeschalteter Automatik oder Nachweis der eigenen Anlage. Die Attribute des Abgleichsmerkmals sind über
  `MutationGuard` und `MatchAttributeDirectory` geschützt
  ([SPEC-365](specification.md#spec-365--erstübernahme-und-schutz-des-abgleichsmerkmals)). Das Konto eines Programms
  nimmt allein eine Dienstidentität nach Bestätigung auf, nie die Automatik, und es wird nie gelöscht
  ([SPEC-450](specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen)). Mit Verwaltungsrechten
  wird es nicht zugeordnet, und das Zuordnen wird abgewiesen, solange nicht genehmigte Zuweisungen dadurch
  genehmigungspflichtig würden ([SPEC-364](specification.md#spec-364--zuordnen-ausnehmen-und-aufheben)). Findet ein Ziel
  ein verwaltetes Konto nicht mehr, gelten Deaktivieren und Löschen als erreicht, und allein die bestätigte Zuordnung
  eines neuen löst die Aufzeichnung ab
  ([SPEC-450](specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen),
  [SPEC-365](specification.md#spec-365--erstübernahme-und-schutz-des-abgleichsmerkmals)).
- c) **Zielkonfiguration ([`ARC-096`](#arc-096)).** Abbildung mit Geltungsbereich und Positivliste und das Einschalten
  der Erstübernahme werden vorgelegt und erst mit der Freigabe durch eine zweite Person wirksam, ohne
  Identitätsverwaltung durch einen anderen Principal; das Ausschalten wirkt sofort
  ([`LH-FA-05`](lastenheft.md#lh-fa-05--provisionierung)). Ein Ziel ohne freigegebene Abbildung erhält keine Aufträge.
  Die Objektklasse der Identitäten wechselt nicht, solange Konten oder offene Aufträge bestehen
  ([SPEC-452](specification.md#spec-452--abbildung-eines-ziels-schema)). Entfernt der Betreiber ein Ziel, werden seine
  offenen Aufträge verworfen und seine Abbildung entfällt; Konten und ihre Aufzeichnungen bleiben
  ([SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 4). Die Freigabe legt
  eine Neuableitung an, die den Sollzustand aller betroffenen Identitäten in Gruppen nachzieht
  ([SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme)).
- d) **Übrige Connector-Konfiguration.** Sie und die Bindungen legt allein der Betreiber fest ([`ARC-090`](#arc-090),
  [SPEC-404](specification.md#spec-404--eigene-vorteile-durch-konten-und-zuordnungen-in-zielen) Nr. 10), in der Bindung
  auch die Erklärung zur Eindeutigkeit der Benutzer bzw. Entities eines Ziels
  ([SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 7).

Ein Lauf der Bestandsaufnahme ([`ARC-095`](#arc-095)) trägt genau einen Zustand aus `RUNNING`, `COMPLETED` und `FAILED`;
die Anforderung legt ihn in `RUNNING` an, und je Ziel ist höchstens ein Lauf `RUNNING`
([SPEC-363](specification.md#spec-363--bestandsaufnahme-der-zielsysteme) Nr. 1 und Nr. 2):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> RUNNING : Anforderung (InventoryPort)
    RUNNING --> COMPLETED : alle Seiten gelesen, Bericht des Ziels ersetzt
    RUNNING --> FAILED : Seitenfehler, erschöpfte Wiederholungen oder mehr als INVENTORY_MAX_ACCOUNTS Konten
    RUNNING --> FAILED : Restore
    RUNNING --> FAILED : Entfernen des Ziels durch den Betreiber
  }
```

Mit `FAILED` wird kein Eintrag gespeichert, und der frühere Bericht bleibt; `COMPLETED` ersetzt ihn als Ganzes, es gibt
nur den jüngsten ([SPEC-363](specification.md#spec-363--bestandsaufnahme-der-zielsysteme) Nr. 3 und Nr. 8). In einem
gesperrten Mandanten ruht der Lauf ([SPEC-363](specification.md#spec-363--bestandsaufnahme-der-zielsysteme) Nr. 2). Ein
Restore setzt Läufe in `RUNNING` auf `FAILED`
([SPEC-366](specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze)
Nr. 8). Entfernt der Betreiber das Ziel, wird ein Lauf in `RUNNING` in derselben Transaktion `FAILED`
([SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 4 d)); ein Lauf, der
danach fertig wird, schreibt keinen Bericht
([SPEC-363](specification.md#spec-363--bestandsaufnahme-der-zielsysteme) Nr. 8). Aus `COMPLETED` und `FAILED` nennt die
Spezifikation keinen Übergang.

Spezifikation zum Diagramm: [SPEC-363](specification.md#spec-363--bestandsaufnahme-der-zielsysteme),
[SPEC-366](specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze),
[SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber).

Die Anforderung und der Lauf einer Bestandsaufnahme ([`ARC-095`](#arc-095), [`ARC-098`](#arc-098)); der Lauf liest und
schreibt nie ins Ziel ([SPEC-363](specification.md#spec-363--bestandsaufnahme-der-zielsysteme) Nr. 2 und Nr. 3):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant A as Anfordernder (inventory.run)
  participant I as ARC-095 Bestandsaufnahme (InventoryPort)
  participant D as ARC-013 Datenhaltung
  participant U as ARC-056 Audit
  participant W as ARC-098 Worker der Bestandsaufnahme
  participant C as ARC-049 Provisionierungs-Port (ProvisioningTarget)
  participant T as ARC-017 Zielsystem
  rect rgb(241,245,255)
    A->>I: request(targetId, commandId)
    alt angenommen
      I->>D: Lauf in RUNNING anlegen
      I->>U: INVENTORY_RUN, Anforderung
    else abgewiesen
      I-->>A: Fehlercode, kein Lauf
    end
    W->>I: runDue INVENTORY_RUN, angeforderte Läufe, ruht im gesperrten Mandanten
    loop alle Seiten des Ziels
      I->>C: listAccounts mit serviceMatchValues und serviceExternalIds
      C->>T: lesende Aufrufe
      C-->>I: AccountPage
    end
    alt alle Seiten gelesen
      I->>I: Konten einstufen
      I->>D: in einer Transaktion Bericht des Ziels als Ganzes ersetzen, Lauf aus RUNNING nach COMPLETED
      I->>U: INVENTORY_RUN, Abschluss
    else Seitenfehler, erschöpfte Wiederholungen oder mehr als INVENTORY_MAX_ACCOUNTS Konten
      I->>D: Lauf nach FAILED mit INVENTORY_FAILED, kein Eintrag, früherer Bericht bleibt
      I->>U: INVENTORY_RUN, Scheitern
    end
  end
```

Die Anforderung verlangt `inventory.run`; ein Ziel eines anderen Mandanten ist `OBJECT_NOT_FOUND`, ein Ziel ohne
freigegebene Abbildung `CONNECTOR_CONFIGURATION_INVALID`, und je Ziel ist höchstens ein Lauf `RUNNING`
(`INVENTORY_RUN_ACTIVE`); die Anforderung legt den Lauf in `RUNNING` an, und ein Worker führt ihn aus, in einem
gesperrten Mandanten ruht er ([SPEC-363](specification.md#spec-363--bestandsaufnahme-der-zielsysteme) Nr. 2); er ruft
dafür `INVENTORY_RUN` über `IamBackgroundWorkPort`
([SPEC-531](specification.md#spec-531--driving-port-der-hintergrundarbeit-der-iam-module)). Gelesen
wird allein mit `listAccounts` und lesenden Operationen, alle Seiten; ein Seitenfehler, erschöpfte Wiederholungen oder
mehr als `INVENTORY_MAX_ACCOUNTS` Konten enden in `FAILED` mit `INVENTORY_FAILED`, ohne dass ein Eintrag gespeichert
wird, und der frühere Bericht bleibt ([SPEC-363](specification.md#spec-363--bestandsaufnahme-der-zielsysteme) Nr. 3,
[SPEC-140](specification.md#spec-140--paginierung-des-zielbestands) c)). Mit `COMPLETED` ersetzt eine Transaktion den
Bericht des Ziels als Ganzes und setzt den Lauf nur aus `RUNNING` unter seiner `version` um
([SPEC-363](specification.md#spec-363--bestandsaufnahme-der-zielsysteme) Nr. 8). Anforderung, Abschluss und Scheitern
sind als `INVENTORY_RUN` auditiert, jede Änderung in ihrer Transaktion
([SPEC-366](specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze)
Nr. 3). Restore und das Entfernen des Ziels setzen einen Lauf in `RUNNING` auf `FAILED`; beides zeigt das
Zustandsdiagramm oben. Einen Lauf in `RUNNING`, den kein Worker mehr führt, beginnt der nächste Aufruf von
`INVENTORY_RUN` von vorn ([SPEC-363](specification.md#spec-363--bestandsaufnahme-der-zielsysteme) Nr. 2).

Spezifikation zum Diagramm: [SPEC-363](specification.md#spec-363--bestandsaufnahme-der-zielsysteme),
[SPEC-140](specification.md#spec-140--paginierung-des-zielbestands),
[SPEC-366](specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze),
[SPEC-531](specification.md#spec-531--driving-port-der-hintergrundarbeit-der-iam-module).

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

Spezifikation zum Diagramm: [SPEC-450](specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen),
[SPEC-365](specification.md#spec-365--erstübernahme-und-schutz-des-abgleichsmerkmals),
[SPEC-364](specification.md#spec-364--zuordnen-ausnehmen-und-aufheben),
[SPEC-452](specification.md#spec-452--abbildung-eines-ziels-schema),
[SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber),
[SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme),
[SPEC-404](specification.md#spec-404--eigene-vorteile-durch-konten-und-zuordnungen-in-zielen).

Die Änderung der Zielkonfiguration ([`ARC-096`](#arc-096), `TargetMappingPort` und `TargetAdoptionPort`) trägt genau
einen Zustand aus `PENDING`, `APPLIED`, `REJECTED`, `WITHDRAWN` und `EXPIRED`; je Ziel ist höchstens eine Änderung
`PENDING`, über beide Arten
([SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme)
Nr. 2 und Nr. 4):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> PENDING : PROPOSE, Abbildung oder Einschalten der Erstübernahme
    PENDING --> APPLIED : APPROVE durch einen anderen Principal
    PENDING --> REJECTED : REJECT
    PENDING --> WITHDRAWN : WITHDRAW, nur der Vorlegende
    PENDING --> EXPIRED : Ausschalten der Erstübernahme (DISABLE), nur die Art AUTO_ADOPT
    PENDING --> EXPIRED : Entfernen des Ziels durch den Betreiber (TARGET_REMOVED)
    PENDING --> EXPIRED : Restore (RESTORE)
  }
```

Die Übergänge der Handlungen stehen in Nr. 4, der Verfall in Nr. 4 a) und Nr. 8; jeder andere Übergang einer Handlung
ist `TARGET_CHANGE_STATE_INVALID`. Die Abbildung und das Einschalten der Erstübernahme wirken erst mit `APPLIED`, bis
dahin gilt der wirksame Stand
([SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme)
Nr. 1). Jede Abweisung lässt Stand und Änderung unverändert, auch die einer Freigabe, die dann `PENDING` bleibt
([SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme)
Nr. 5). Das Ausschalten braucht keine Freigabe; das Entfernen des Ziels und der Restore sind keine Handlung eines
Mandanten
([SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme)
Nr. 4 a) und Nr. 8,
[SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber)
Nr. 4 b),
[SPEC-366](specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze)
Nr. 8). Die Freigabe legt in ihrer Transaktion die Neuableitung des Sollzustands an
([SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme)
Nr. 7 d)).

Spezifikation zum Diagramm:
[SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme),
[SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber),
[SPEC-366](specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze).

Die Neuableitung ([`ARC-096`](#arc-096)) trägt genau einen Zustand aus `RUNNING`, `COMPLETED`, `INCOMPLETE` und
`SUPERSEDED`; die Freigabe legt sie in ihrer Transaktion in `RUNNING` an
([SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme) Nr. 7 d)):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> RUNNING : Freigabe (APPROVE), auch der ersten Abbildung
    RUNNING --> COMPLETED : cursor am Ende, kein Fehleintrag
    RUNNING --> INCOMPLETE : cursor am Ende, jeder verbliebene Fehleintrag QUARANTINED
    INCOMPLETE --> RUNNING : Wiederaufnahme (resumeDerivation)
    RUNNING --> SUPERSEDED : spätere Freigabe derselben Art für das Ziel
    INCOMPLETE --> SUPERSEDED : spätere Freigabe derselben Art für das Ziel
    RUNNING --> SUPERSEDED : Entfernen des Ziels durch den Betreiber
    INCOMPLETE --> SUPERSEDED : Entfernen des Ziels durch den Betreiber
    RUNNING --> SUPERSEDED : Ausschalten der Erstübernahme, auch durch Restore, nur die Art AUTO_ADOPT
    INCOMPLETE --> SUPERSEDED : Ausschalten der Erstübernahme, auch durch Restore, nur die Art AUTO_ADOPT
  }
```

Die Neuableitung arbeitet in Gruppen und setzt nach einem Abbruch oder Restore am `cursor` fort; in einem gesperrten
Mandanten ruht sie ([SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme) Nr. 7
d) (3)). Setzt eine spätere Freigabe, das Entfernen des Ziels oder das Ausschalten sie auf `SUPERSEDED`, entfernt
dieselbe Transaktion ihre Fehleinträge
([SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme) Nr. 7 d) (4)).
`resumeDerivation` setzt sie von `INCOMPLETE` auf `RUNNING`; ohne einen Fehleintrag in `QUARANTINED` oder bei
`SUPERSEDED` ist der Aufruf `TARGET_CHANGE_STATE_INVALID`
([SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme) Nr. 7 d) (6)). Aus
`COMPLETED` und `SUPERSEDED` nennt die Spezifikation keinen Übergang.

Der Fehleintrag eines Paars (`TargetDerivationFailure`) trägt genau einen Zustand aus `PENDING` und `QUARANTINED`; er
entsteht in `PENDING`, wenn die Ableitung des Paars scheitert
([SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme) Nr. 7 d) (5)):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> PENDING : Ableitung eines Paars scheitert
    PENDING --> QUARANTINED : MAX_RECALC_ATTEMPTS erreicht (TARGET_DERIVATION_FAILED)
    QUARANTINED --> PENDING : Wiederaufnahme (resumeDerivation), Zähler zurückgesetzt
    PENDING --> [*] : Wiederholung gelingt, der Fehleintrag entfällt
    PENDING --> [*] : Neuableitung SUPERSEDED, Fehleinträge entfernt
    QUARANTINED --> [*] : Neuableitung SUPERSEDED, Fehleinträge entfernt
  }
```

Ein Fehleintrag wird mit dem Backoff wiederholt; ein Ausfall der Datenhaltung und ein verlorenes Compare-and-Set zählen
nicht als Versuch, und der `cursor` rückt über das Paar hinweg, sodass kein anderes Paar wartet
([SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme) Nr. 7 d) (5)). Ist die
Identitätsverwaltung eingebunden, setzt `resumeDerivation` keinen Fehleintrag zurück, dessen Subjekt eine Identität der
Person des Aufrufers ist; er bleibt `QUARANTINED`
([SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme) Nr. 7 d) (6)).

Spezifikation zum Diagramm:
[SPEC-408](specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme).

## Nachweisprofile, Vertrauensanker und Notfallentzug — [ARC-115](#arc-115) bis [ARC-117](#arc-117)

Die Sicht ordnet die Festlegungen von
[SPEC-547](specification.md#spec-547--nachweismerkmale-im-sicherheitskontext-und-in-call) bis
[SPEC-558](specification.md#spec-558--fehlercodes-und-gründe-der-nachweisprofile) den Komponenten zu; sie fügt keine
Anforderung hinzu.

- a) **Vertrauensgrenzen.** TB-20 liegt am Eingang von [`ARC-115`](#arc-115): Die Anwendung bzw. ihr Driving Adapter
  terminiert TLS und übergibt das Ergebnis des Handshakes; ein Proxy kreuzt die Grenze allein mit einer an den Aufruf
  gebundenen Assertion. TB-21 liegt zwischen [`ARC-115`](#arc-115) und den Statusquellen [`ARC-119`](#arc-119). TB-12
  trägt neben den übrigen Übergaben den Notfallentzug des Betreibers an [`ARC-117`](#arc-117). Der Ablageort
  [`ARC-100`](#arc-100) hinter TB-15, erreicht über den Port [`ARC-097`](#arc-097) und den Adapter
  [`ARC-102`](#arc-102), hält Fassungen und Sperren außerhalb der wiederherzustellenden Datenhaltung: die eines
  Mandanten unter ihm, die der Installation einmal ohne Mandant.
- b) **Zuständigkeit.** [`ARC-115`](#arc-115) prüft kryptographisch und bildet den Kontext; was als Anker, Bündel und
  Sperre gilt, liest es allein über `TrustStatePort` aus [`ARC-116`](#arc-116). Das OIDC-Profil bleibt bei
  [`ARC-055`](#arc-055), das dieselben Sperren über denselben Port liest. `TrustStatePort` ist ein Driving Port von
  [`ARC-116`](#arc-116), über den [`ARC-115`](#arc-115) auch die Assertionen eines Proxys festhält, die alle Instanzen
  teilen. Jeder Driving Port des Kerns prüft einen Kontext mit `proof` vor jedem anderen Schritt erneut: Alter und
  Sperren über denselben Port. Die Autorisierung ([`ARC-082`](#arc-082)) liest die Merkmale aus `call.proof`; eine
  Authentisierung allein erlaubt nichts.
- c) **Änderungen des Vertrauensstatus** gehen als Ereignis über die Outbox ([`ARC-057`](#arc-057)) an die Verbraucher
  der Komposition, darunter die dynamische Policy; eine bestehende Verbindung beendet der Driving Adapter, nicht das
  Framework.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","fontFamily":"Inter, Arial, sans-serif"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    CLT["Client, Workload oder Proxy"] -->|"TLS-Handshake, Token, Assertion"| DA["Driving Adapter der Anwendung (TLS-Terminierung)"]
    DA -->|"DF-31 (TB-20): ProofPresentation"| PV["ARC-115 Nachweisprüfung"]
    PV -->|"DF-32 (TB-21)"| SQ["ARC-119 Statusquelle"]
    PV -->|"TrustStatePort"| TS["ARC-116 Vertrauenskonfiguration und Sperren"]
    OA["ARC-055 OIDC-Adapter"] -->|"TrustStatePort"| TS
    PV -->|"SecurityContext mit proof"| DA
    DA --> UC["ARC-008 Driving Ports"]
    UC -->|"TrustStatePort: Alter und Sperren des Kontexts"| TS
    UC -->|"TrustConfigurationPort"| TS
    UC -->|"EmergencyRevocationPort"| EM["ARC-117 Notfallentzug"]
    BT["Betreiber über die Anwendung"] -->|"DF-33 (TB-12): OperatorEmergencyRevocationPort"| EM
    EM -->|"Sperren"| TS
    TS -->|"Fassungen, Sperren, trustRevision"| DB[("ARC-013 Persistenz")]
    TS -->|"Audit je Mandant und der Installation"| AU["ARC-056 Audit-Komponente"]
    TS -->|"blf.trust.status-changed"| RL["ARC-057 Outbox-Relay"]
    TS -->|"DF-24 (TB-15): zuerst Fassungen und Sperren, zurück bei der Initialisierung"| AR["ARC-097 Ablage (ARC-100)"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

**Prüfung eines Nachweises.** Die Reihenfolge ist die von
[SPEC-549](specification.md#spec-549--gemeinsamer-prüfweg-der-nachweisprofile) Nr. 2; jeder Schritt bricht beim ersten
Fehler ab.

```mermaid
sequenceDiagram
  participant CL as Client oder Proxy
  participant DA as Driving Adapter der Anwendung
  participant PV as ARC-115 Nachweisprüfung
  participant TS as ARC-116 TrustStatePort
  participant SQ as ARC-119 Statusquelle
  participant UC as ARC-008 Driving Port
  CL->>DA: TLS-Handshake mit Client-Zertifikat, ggf. Token oder Assertion
  DA->>PV: verify(ProofPresentation, correlationId)
  PV->>PV: Grenzen, Profil bestimmen
  PV->>TS: entries(profile, authority, tenantId)
  TS-->>PV: Einträge
  PV->>PV: Profilprüfung: Pfad, Identität, Algorithmen, Schlüssellänge
  PV->>SQ: OCSP bzw. CRL, höchstens PROOF_STATUS_QUERY_MAX
  SQ-->>PV: Statusnachweis
  PV->>TS: check(tenantId, entryId, refs)
  TS-->>PV: Usable, Unconfirmed, Blocked oder NotPermitted
  PV->>PV: Mandant, weitere Nachweise, Proxy, Attestierung
  opt Assertion eines Proxys
    PV->>TS: recordAssertion(entryId, jti, iat, expiresAt)
    TS-->>PV: neu oder schon festgehalten
  end
  alt alle Schritte bestanden
    PV-->>DA: Verified(SecurityContext mit proof)
    DA->>UC: Aufruf mit Kontext
    UC->>TS: check(tenantId, entryId, trustRefs) nach der Prüfung des Alters
    TS-->>UC: Usable, sonst PROOF_REJECTED
  else ein Schritt scheitert
    PV-->>DA: Rejected(reason)
    DA-->>CL: PROOF_REJECTED
  end
```

**Notfallentzug durch den Security Officer.** Er wirkt allein im Mandanten des Aufrufs und fragt keine Policy
([SPEC-556](specification.md#spec-556--notfallentzug) Nr. 2).

```mermaid
sequenceDiagram
  participant SO as Security Officer (Mandant A)
  participant EM as ARC-117 EmergencyRevocationPort
  participant TS as ARC-116 Sperren
  participant AU as ARC-056 Audit (Mandant A)
  participant AR as ARC-097 Ablage
  SO->>EM: revoke(ctx, EmergencyRevocation)
  EM->>EM: Systemrolle security-officer, Bedingung der entscheidenden Handlung
  alt tenants nennt einen anderen Mandanten oder alle
    EM->>AU: TRUST_EMERGENCY_REVOCATION, ACCESS_DENIED
    EM-->>SO: ACCESS_DENIED
  else allein Mandant A
    EM->>AR: TRUST_BLOCK mit Mandant A, vor dem Commit (nicht erreichbar: ausstehend)
    EM->>TS: Sperre scope TENANT, Ereignis in die Outbox (eine Transaktion)
    EM->>AU: TRUST_EMERGENCY_REVOCATION (dieselbe Transaktion)
    EM-->>SO: EmergencyRevocationResult (archived)
  end
```

**Notfallentzug durch den Betreiber in mehreren Mandanten.** Er gilt für einen Eintrag der Installation in jedem
Mandanten, für den der Eintrag gilt; ein anderer Mandant bleibt unberührt
([SPEC-556](specification.md#spec-556--notfallentzug) Nr. 3).

```mermaid
sequenceDiagram
  participant BT as Betreiber über die Anwendung
  participant EM as ARC-117 OperatorEmergencyRevocationPort
  participant TS as ARC-116 Sperren
  participant AU as ARC-056 Audit der Mandanten des Eintrags
  participant AI as ARC-056 Audit der Installation
  participant AR as ARC-097 Ablage
  BT->>EM: revoke(EmergencyRevocation), ohne Sicherheitskontext
  EM->>TS: Eintrag der Installation mit Notfallentzug?
  alt kein solcher Eintrag
    EM-->>BT: EMERGENCY_REVOCATION_NOT_PERMITTED
  else Eintrag gilt für A und B
    EM->>AR: TRUST_BLOCK einmal ohne Mandant, vor dem Commit (nicht erreichbar: ausstehend)
    EM->>TS: Sperre scope INSTALLATION ohne Mandant (eine Transaktion)
    loop je Mandant, für den der Eintrag gilt, in derselben Transaktion
      EM->>AU: TRUST_EMERGENCY_REVOCATION, Ereignis in die Outbox
    end
    EM->>AI: TRUST_EMERGENCY_REVOCATION
    EM-->>BT: EmergencyRevocationResult (archived)
  end
```

**Abgleich bei der Initialisierung.** Er läuft bei jeder Initialisierung im Schritt „Ablage anwenden“ von
[`ARC-103`](#arc-103), mit Restore-Angabe vor jeder neuen Freigabe
([SPEC-557](specification.md#spec-557--vertrauens--und-sperrstände-in-der-ablage-und-bestätigung-nach-restore)).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","fontFamily":"Inter, Arial, sans-serif"}}}%%
flowchart TB
  subgraph BGBOX[" "]
    T0{"Ablage abgeschaltet?"} -->|"ja"| T5
    T0 -->|"nein"| T2{"Ablage lesbar?"}
    T2 -->|"nein"| TF1["ARCHIVE_UNAVAILABLE, Initialisierung scheitert"]
    T2 -->|"ja"| T3{"Version der Installation unter der höchsten der Ablage?"}
    T3 -->|"ja"| TF2["TRUST_CONFIGURATION_SUPERSEDED, Initialisierung scheitert"]
    T3 -->|"nein"| T4["ohne Mandant: Fassung und Sperren der Installation; dann je Mandant: höhere Fassung der Ablage übernehmen, fehlende Sperren anlegen, je Übernahme ein Audit-Ereignis, Fassung ohne Eintrag in der Ablage verwerfen"]
    T4 --> T5{"Freigabe der Konfiguration der Installation gegen den übernommenen Stand der Allowlist"}
    T5 -->|"ungültig"| TF3["TRUST_CONFIGURATION_NOT_APPROVED, Initialisierung scheitert"]
    T5 -->|"Schlüssel dort nicht geführt"| T6["ausstehend: Einträge der Installation Unconfirmed"]
    T5 -->|"gültig"| T7["Mandanten bestätigt; Bericht trustConfirmation"]
    T6 --> T7
    T7 --> T8["READY"]
    T8 --> T9["Übernahme der Allowlist der Installation: Freigabe erneut prüfen, gültig zuerst in die Ablage, dann wirksam"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

## Dauerhafte Vermerke und Restore — [ARC-097](#arc-097)

Löschprotokoll (`DeletionLogArchive`) und dauerhafte Vermerke (`DurableMarkArchive`: Sperrvermerke und Sperren,
Zurückhaltungen, Ausnehmungen) schreibt das Framework nach dem Commit an einen Ablageort außerhalb der
wiederherzustellenden Datenhaltung ([`ARC-100`](#arc-100)), mindestens einmal und idempotent; was noch aussteht, steht
ab der Transaktion der Änderung in der Datenhaltung. Die Einträge tragen keine Attributwerte
([SPEC-125](specification.md#spec-125--relationen-und-löschen),
[SPEC-362](specification.md#spec-362--verknüpfungen-sperren-und-vermerke-außerhalb-der-datenhaltung)). Der Anlass wartet
nicht auf die Ablage und scheitert nicht an ihr.

- a) **Adapter ([`ARC-102`](#arc-102)).** Mitgeliefert ist ein Adapter für eine eigene PostgreSQL-Datenbank
  ([`LH-FA-02`](lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)); er ist nur anhängend, führt kein DDL aus, und
  `purge` beim Löschen eines Mandanten entfernt dessen Vermerke, nicht sein Löschprotokoll. Ein anderer Ablageort ist
  ein eigener Adapter. Konfiguration, Rollen und Absicherung stehen in
  [SPEC-411](specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter).
- b) **Abschalten.** Die Ablage lässt sich nur ausdrücklich, mit Begründung und für die ganze Installation abschalten;
  jede Initialisierung meldet und auditiert das ([`ARC-056`](#arc-056), Kette der Installation). Löschprotokoll und
  Vermerke bleiben als ausstehende Einträge in der Datenhaltung und werden nach dem Wiedereinschalten geschrieben.
  Während der Abschaltung übersteht nichts davon sicher einen Restore
  ([SPEC-411](specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter) Nr. 10).
- c) **Anwenden.** Jede Initialisierung ([`ARC-103`](#arc-103)) wendet je Mandant erst das Löschprotokoll, dann das
  Einschränkungsprotokoll und die Vermerke an, auch ohne Restore. Führt das Löschprotokoll einen Mandanten als gelöscht,
  den der Stand noch führt, sperrt das Anwenden allein ihn dauerhaft bis zu seinem Entfernen durch den Löschlauf
  ([`ARC-073`](#arc-073)); die übrigen werden bedient. Ausnehmungen, die allein in der Ablage vorliegen, übernimmt
  das Framework mit fehlender ursprünglicher Handelnden-Angabe und unbekannten Urhebern. Die geltende Ausnehmung
  schützt weiterhin (SPEC-364 Nr. 7). Dass ein Restore stattfand, nennt der Betreiber; ohne diese
  Angabe entstehen keine Audit-Lücke, kein Verwerfen offener Vorgänge, kein Aufschub zeitgesteuerter Übergänge und keine
  Wiederanlaufsperre. Die Einschränkungen des Protokolls aus dem Verlustfenster (Sicherheitssperre, Austritt, gelöste
  und geänderte Zuordnung, beendete Zuweisung und beendeter Zugriff) gelten nach dem Restore, wenn ihr Eintrag in der
  Ablage steht ([`ARC-523`](#arc-523)); mit Restore-Angabe hält die Wiederanlaufsperre ([`ARC-524`](#arc-524)) jeden
  erlaubenden Auftrag bis zur Freigabe zurück
  ([`LH-FA-55`](lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore)).
- d) **Die Löschung gewinnt.** Beziehungen und Zuweisungen, die der wiederhergestellte Stand noch auf ein gelöschtes
  Objekt oder von ihm führt, entfernt bzw. beendet das Anwenden auditiert
  ([SPEC-125](specification.md#spec-125--relationen-und-löschen) g)). Ein im Verlustfenster entferntes Ziel entfernt der
  Betreiber ohne neue Bindung erneut ([`ARC-090`](#arc-090),
  [SPEC-357](specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 4 i)).

Mit Restore-Angabe laufen die Schritte in dieser Reihenfolge
([SPEC-428](specification.md#spec-428--initialisierung-und-abschalten) Nr. 3 d) bis h),
[SPEC-222](specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel) Nr. 5,
[SPEC-366](specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze)
Nr. 8):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    R1["Datenhaltung wiederhergestellt, Initialisierung mit Restore-Angabe (ARC-103)"] --> R2["ARC-056 Restore je Mandant im Audit erfassen, neuer Prüfpunkt, danach Kette der Installation"]
    R2 --> R3["offene Anforderungen der Zuordnung entfallen, Öffnungen schließen (ARC-089)"]
    R3 --> R4["Läufe, Zuordnungen, Zieländerungen, Kampagnenstarts, Bindung verwerfen, Erstübernahme, Auto-Entzug aus"]
    R4 --> R4b["Wiederanlaufsperre je Mandant setzen (ARC-524), Zustimmungen zum gemeinsamen Aufheben entfallen (ARC-523)"]
    R4b --> R5["Einstellungen der Installation erfassen"]
    R5 --> R6["Löschprotokoll anwenden (ARC-097), wiedergekehrte gelöschte Mandanten sperren (ARC-073)"]
    R6 --> R7a["Einschränkungsprotokoll anwenden, je Teilnehmer in Zeitordnung, ohne Policy (ARC-523)"]
    R7a --> R7["dauerhafte Vermerke anwenden (ARC-097)"]
    R7 --> R8["Prüfoperation der Audit-Ketten"]
    R8 --> R9["READY; Bindungen gelten erst nach erneuter Übergabe (ARC-090), erlaubende Aufträge erst nach Freigabe"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Ist die Ablage bei der Initialisierung nicht lesbar, scheitert sie, und die Instanz bedient nichts (fail-closed).
Aktivierende und löschende Übergänge des Lebenszyklus führt [`ARC-060`](#arc-060) erst nach einem Aufschub aus
([SPEC-226](specification.md#spec-226--zeitgesteuerte-übergänge-und-löschfrist) Nr. 6).

### [ARC-523](#arc-523) — Einschränkungsprotokoll und Aufheben einer angewendeten Sperre

Jede Einschränkung schreibt in ihrer Transaktion eine Markierung und einen ausstehenden Eintrag in die Datenhaltung;
nach dem Commit gelangt der Eintrag in die Ablage, bei einer Sicherheitssperre erst mit der Angabe zum Auslöser, die
[`ARC-062`](#arc-062) unter dem Zweck `HOLD_TRIGGER` bildet. Der Befehl antwortet nach einem Versuch oder dem gemeldeten
Rückstand und scheitert an keinem der beiden
([SPEC-983](specification.md#spec-983--einschränkungsprotokoll-führen-in-der-datenhaltung)).
Die Initialisierung wendet die Einträge an, die die Markierung nicht als enthalten führt
([SPEC-984](specification.md#spec-984--einschränkungsprotokoll-anwenden-bei-der-initialisierung)).

Vertrauensgrenzen: Die Einträge kreuzen die Grenze zur Ablage bei [`ARC-102`](#arc-102) (TB-15, DF-24), die Angabe zum
Auslöser die zur Schlüsselverwaltung bei [`ARC-062`](#arc-062) (TB-11, DF-19). Ein Eintrag aus der Ablage gilt nicht als
vertraut: Eine unbekannte Art beendet die Initialisierung, und eine nicht prüfbare Angabe öffnet allein das gemeinsame
Aufheben durch zwei Personen.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant P as Principal (Auslöser bzw. Security Officer)
  participant L as ARC-059 Lebenszyklus mit ARC-523
  participant I as ARC-089 PrincipalIdentity
  participant K as ARC-062 Schlüsselverwaltung (LookupKeyProvider, HOLD_TRIGGER)
  participant D as ARC-013 Datenhaltung
  participant A as ARC-102 Ablage
  rect rgb(241,245,255)
    P->>L: DEACTIVATE mit SECURITY_HOLD
    L->>D: Übergang, Markierung und ausstehender Eintrag mit Auslöser, eine Transaktion
    L->>K: mac für Principal und Person des Auslösers unter dem aktiven Schlüssel
    L->>A: append nach dem Commit
    L-->>P: Erfolg, bei gescheitertem Versuch nach gemeldetem Rückstand
  end
  Note over L,A: Restore und Initialisierung wenden die Sperre an (SECURITY_HOLD mit appliedHold)
  rect rgb(241,245,255)
    P->>L: REACTIVATE bzw. CHANGE_REASON nach LEFT
    L->>I: Bedingung entscheidender Handlungen
    alt Form der Angabe ungültig
      L-->>P: LIFECYCLE_HOLD_RELEASE_REJECTED, nur gemeinsames Aufheben
    else Form gültig
      L->>K: Bestand des Zwecks, Frist je Aufruf
      alt Schlüssel geführt
        L->>K: mac für Principal und Personen des Befehlenden
        L-->>P: Treffer oder eigene Person der Identität: LIFECYCLE_HOLD_RELEASE_REJECTED, sonst Übergang
      else Schlüssel endgültig fehlend
        L-->>P: LIFECYCLE_HOLD_RELEASE_REJECTED, nur gemeinsames Aufheben
      else nicht erreichbar
        L-->>P: HOLD_TRIGGER_KEY_UNAVAILABLE ohne Zustandsänderung, wiederholbar
      end
    end
  end
  rect rgb(241,245,255)
    P->>L: CONSENT_HOLD_RELEASE (erster Security Officer)
    L->>I: Bedingung, Person der gesperrten Identität
    L->>K: Fall feststellen wie beim Aufheben
    L->>D: erste Zustimmung erfassen, Version unverändert
    P->>L: CONSENT_HOLD_RELEASE (zweiter Security Officer)
    L->>I: Bedingung, Person der gesperrten Identität, andere Person als der erste
    L->>K: Fall feststellen und mit dem der ersten abgleichen
    L->>D: Übergang, Zustimmung entfernt, Einträge HOLD_RELEASE und gegebenenfalls LEFT
  end
```

Spezifikation zum Diagramm: [SPEC-983](specification.md#spec-983--einschränkungsprotokoll-führen-in-der-datenhaltung),
[SPEC-985](specification.md#spec-985--angabe-zum-auslöser-einer-angewendeten-sicherheitssperre),
[SPEC-986](specification.md#spec-986--gemeinsames-aufheben-einer-angewendeten-sicherheitssperre),
[SPEC-224](specification.md#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge) Nr. 3 und Nr. 4.

### [ARC-524](#arc-524) — Wiederanlaufsperre

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant N as ARC-103 Initialisierung mit Restore-Angabe
  participant H as ARC-524 Wiederanlaufsperre
  participant W as ARC-222 Worker der Provisionierungsbibliothek
  participant T as ARC-049 Provisionierungs-Port
  participant S as Security Officer
  rect rgb(241,245,255)
    N->>H: d) Sperre je Mandant setzen, je restoreId einmal
    W->>T: Vorab-Abgleich und Istzustand lesen
    W->>H: RestoreHold: Zustand der Sperre und Teilung des Auftrags
    alt keine erlaubende Operation
      W->>T: apply wie sonst
    else erlaubende Operation, Sperre aktiv oder Paar zurückbehalten
      W->>T: allein die Entzüge, durch Lesen verifiziert
      W->>H: Compare-and-Set nach HELD, liest die Sperre erneut
    end
    S->>H: listHeld
    S->>H: releaseHeld
    H->>H: Berechtigung, Bedingung, Paare der eigenen Person mit offenem Auftrag zurückbehalten
    H->>W: Sperre beendet, übrige Aufträge von HELD nach PENDING, übrige Paare frei
  end
```

Spezifikation zum Diagramm: [SPEC-988](specification.md#spec-988--wiederanlaufsperre-und-zustand-held),
[SPEC-989](specification.md#spec-989--abfrage-und-freigabe-zurückgehaltener-aufträge),
[SPEC-428](specification.md#spec-428--initialisierung-und-abschalten) Nr. 3 d).

### [ARC-525](#arc-525) — Fehlerhafte Vermerke der Ablage

Initialisierung und Werkzeug beurteilen einen Vermerk mit derselben Funktion des Moduls, das ihn anwendet; für
Ausnehmungen erreicht `open-iam-identity` sie über den Vertrag `ArchivedMarkHandler`. Das Werkzeug läuft ohne gelungene
Initialisierung und schreibt nichts in die Datenhaltung.

Vertrauensgrenzen: Aufruf und Anzeige kreuzen die Grenze zur Anwendung des Betreibers (TB-12, DF-34), Einträge und
Übergabe die zur Ablage bei [`ARC-102`](#arc-102) (TB-15, DF-24). Kein Driving Adapter führt zum Port des Betreibers;
die Bestätigung geht den Weg jeder Anfrage eines Principals.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant B as Betreiber
  participant R as ARC-525 Fehlerhafte Vermerke
  participant A as ARC-097 Ablage (ARC-100)
  participant N as ARC-103 Initialisierung
  participant D as ARC-013 Datenhaltung
  participant S as Security Officer
  rect rgb(241,245,255)
    N->>A: Vermerke lesen und beurteilen
    N-->>B: gescheitert mit Mandant und Kategorie, der Vermerk wirkt nicht
    B->>R: inspect
    R->>A: lesen
    R->>D: lesen
    R-->>B: Gründe und gültige Stände, ohne Personendaten
    B->>R: correct oder end mit Begründung und gezeigtem Stand
    R->>A: Übergabe anhängen, fehlerhafter Eintrag bleibt
  end
  rect rgb(241,245,255)
    B->>N: initialize
    N->>D: je Übergabe Wirkung, Vorbehalt und Audit in einer Transaktion
    N-->>B: READY, Bericht nennt den Vorbehalt
  end
  Note over R,D: Vorbehalt: kein Lauf wendet an bzw. keine Erstübernahme und kein Zuordnen, Entzüge laufen
  rect rgb(241,245,255)
    S->>R: pending, confirm
    R->>D: Berechtigung, Bedingung und eigene Person prüfen
    alt Person feststellbar
      R->>D: Bestätigung wirkt, Audit
    else nicht feststellbar
      R->>D: erste erfassen, die einer zweiten Person wirkt, Audit
    end
  end
```

Spezifikation zum Diagramm:
[SPEC-978](specification.md#spec-978--fehlerhafte-vermerke-der-ablage-anzeigen-übergabe-und-wirkung),
[SPEC-979](specification.md#spec-979--bestätigung-der-übergabe-zu-einem-fehlerhaften-vermerk),
[SPEC-428](specification.md#spec-428--initialisierung-und-abschalten) Nr. 2 und Nr. 3 f).

## Pseudonymisierung — [ARC-061](#arc-061) und [ARC-062](#arc-062)

Die Deklaration am Typ ([`ARC-063`](#arc-063), auch in einer Erweiterung) legt fest, ob ein Textattribut pseudonymisiert
wird (stabil oder rückführbar); [`ARC-061`](#arc-061) ersetzt den Klartext in der Transaktion der Mutation durch eine
Form und ruft dafür die Schlüsselverwaltung ([`ARC-062`](#arc-062), hinter dem Port `PseudonymKeyProvider`) und, bei
rückführbaren Pseudonymen, den Tresor in derselben Datenhaltung auf, jeweils mit dem Schlüsselsatz und dem Tresor des
Mandanten des Aufrufs. Die Schlüssel verlassen [`ARC-062`](#arc-062) nicht. Welche Schlüssel es gibt und in welchem
Zustand, liest [`ARC-061`](#arc-061) über den Port und erfasst jede Änderung selbst; Gleichheitsformen und die
Suchschlüssel des Tresors entstehen unter jedem lesbaren Schlüssel. Die erneute Verwendung eines vorhandenen
Tresoreintrags bindet seinen aktuellen Stand in der Mutation bis zum Transaktionsende
([SPEC-236](specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor) Nr. 8 j)). Verfahren, Formen und
Parameter stehen in
[SPEC-235](specification.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge) bis
[SPEC-237](specification.md#spec-237--verfahren-stabiles-und-rückführbares-pseudonym), die Grenzen für Regeln und
Abfragen in [SPEC-238](specification.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen). Vergleicht eine
Regel zwei gespeicherte stabile Pseudonyme, liest die Engine die Gleichheitsformen der gelesenen Werte, auch früherer
Versionen, in der Transaktion der Auswertung über die Lesesicht, die
[`ARC-061`](#arc-061) umschließt, auch ohne [`ARC-083`](#arc-083). Die Komponente
gehört zum generischen Kern und kennt keine IAM-Module ([SPEC-107](specification.md#spec-107--blf-modulmatrix)).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TD
  subgraph BGBOX[" "]
    V["ARC-008 Use Case: Schema-Validierung am Klartext"] -->|"pseudonymize"| PSY["ARC-061 Pseudonymisierung"]
    PSY -->|"Bestand, MAC, Siegelung, Zufall, Vernichten"| KMS["ARC-062 Schlüsselverwaltung (hinter dem Port)"]
    PSY -->|"Tresoreintrag (rückführbar)"| D[("ARC-013 Persistenz: Objektzustand und Tresor")]
    PSY --> E["ARC-018 Business Logic Engine: Regeln auf dem Zustand mit Formen"]
    E -->|"Gleichheitsformen für den Vergleich über die umschlossene Lesesicht"| PSY
    PSY -->|"liest Gleichheitsformen über PolicyDataSource"| D
    E -->|"Objekt und Aufträge nur mit Formen, Audit und Outbox ohne Werte"| D
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Die Rückführung auf Anforderung braucht zwei verschiedene Principals, mit Identitätsverwaltung zwei Personen
([`ARC-089`](#arc-089)); den Vergleich führt das Framework über `PrincipalIdentity`, nicht die Policy. Im Pfad des
Auftrags löst die Provisioning-Komponente die Attribute der Abbildung im Speicher des Versuchs auf, der Connector erhält
nur den Klartext des Aufrufs und hat weder Schlüssel noch Tresor ([SPEC-239](specification.md#spec-239--rückführung)).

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

Die Freigabe einer Rückführung (`ReidentificationGrant`) trägt genau einen Zustand aus `REQUESTED`, `APPROVED`,
`REJECTED`, `USED` und `EXPIRED`; zulässig sind nur die Übergänge des Diagramms
([SPEC-239](specification.md#spec-239--rückführung) Nr. 3); eine Freigabe entsteht allein in `REQUESTED`
([SPEC-239](specification.md#spec-239--rückführung) Nr. 3 f)):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> REQUESTED : Anforderung
    REQUESTED --> APPROVED : Freigabe, Vier-Augen-Regel
    REQUESTED --> REJECTED : Ablehnung
    APPROVED --> USED : Ausführung durch den Anfordernden vor expiresAt
    REQUESTED --> EXPIRED : expiresAt verstrichen
    APPROVED --> EXPIRED : expiresAt verstrichen
  }
```

`expiresAt` ist bei `REQUESTED` der Zeitpunkt der Anforderung plus `REIDENTIFICATION_GRANT_TTL`, nach der Freigabe der
Zeitpunkt der Freigabe plus diese Dauer ([SPEC-247](specification.md#3-defaults-und-konstanten)). Die Ausführung setzt
`USED` per Compare-and-Set auf `APPROVED` und liefert den Klartext genau einmal; eine Wiederholung ist
`REIDENTIFICATION_GRANT_INVALID`. Jede Abweisung lässt Zustand und Freigabe unverändert, außer dem Übergang nach
`EXPIRED` ([SPEC-239](specification.md#spec-239--rückführung) Nr. 3 d) und Nr. 4).

Ein Lauf der Pseudonymisierung (`PseudonymizationRun`, [`ARC-061`](#arc-061)) mit der Art `REKEY_VAULT` oder
`PURGE_KEY_FORMS` trägt genau einen Zustand aus `PENDING`, `RUNNING`, `COMPLETED` und `QUARANTINED` und entsteht in
`PENDING`; für seine Übergänge steht `RUNNING` für `IN_PROGRESS` des Auftrags der Neuberechnung
([SPEC-241](specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung) Nr. 2,
[SPEC-004](specification.md#spec-004--recalculation-job) b) bis f)):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> PENDING : Erfassung einer Änderung der Schlüssel
    PENDING --> RUNNING : Worker übernimmt den fälligen Lauf mit Lease
    RUNNING --> COMPLETED : Lauf abgeschlossen
    RUNNING --> PENDING : Fehler mit Backoff oder Lease abgelaufen
    RUNNING --> PENDING : kein gebrauchter Schlüssel fehlt, Instanz nennt den aktiven nicht, kein Versuch
    PENDING --> QUARANTINED : MAX_RECALC_ATTEMPTS erreicht
    RUNNING --> QUARANTINED : MAX_RECALC_ATTEMPTS erreicht
    QUARANTINED --> PENDING : Wiederaufnahme (resume), Versuchszähler zurückgesetzt
  }
```

Der Lauf arbeitet in Gruppen, je Gruppe in einer Transaktion, und ist idempotent: `REKEY_VAULT` verarbeitet Objekte,
`PURGE_KEY_FORMS` entfernt Gleichheitsformen. Sein Fortschritt ist abfragbar, und er wird am Anfang und am Ende erfasst
([SPEC-241](specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung) Nr. 2 a), c) und d)). Bei
`REKEY_VAULT` gilt: Fehlt kein als gebraucht erfasster Schlüssel und nennt eine Instanz den erfassten aktiven Schlüssel
nicht, zählt der Versuch nicht gegen `MAX_RECALC_ATTEMPTS`; fehlt ein als gebraucht erfasster Schlüssel, zählt er
([SPEC-241](specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung) Nr. 2 b)). Die Wiederaufnahme
verlangt `pseudonymization.run.resume`, ist keine entscheidende Handlung und setzt `QUARANTINED` voraus, sonst ist der
Aufruf `PSEUDONYMIZATION_RUN_STATE_INVALID`
([SPEC-484](specification.md#spec-484--ports-der-rückführung-und-der-läufe-der-pseudonymisierung) Nr. 3 und Nr. 4). Aus
`COMPLETED` nennt die Spezifikation keinen Übergang.

Spezifikation zum Diagramm: [SPEC-241](specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung),
[SPEC-484](specification.md#spec-484--ports-der-rückführung-und-der-läufe-der-pseudonymisierung).

Ein neuer Schlüssel steht in `keys` jeder Instanz, bevor `activeKeyId` auf einer ihn nennt: Der Betreiber führt ihn in
der Schlüsselverwaltung ([`ARC-062`](#arc-062)) zuerst ein und aktiviert ihn in einem zweiten Schritt
([SPEC-236](specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor) Nr. 3 d)). Das Framework erkennt
jede Änderung am Bestand, den `keys` und `activeKeyId` nennen, und erfasst sie allein im Abgleich nach der
Initialisierung und im Abstand `PSEUDONYM_KEY_CHECK_INTERVAL`; der Abgleich legt die Läufe an, die der Wechsel
verlangt:

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant B as Betreiber
  participant K as ARC-062 Schlüsselverwaltung (PseudonymKeyProvider)
  participant W as ARC-101 Worker des Kerns
  participant R as ARC-061 Pseudonymisierung
  participant D as ARC-013 Datenhaltung
  participant U as ARC-056 Audit
  rect rgb(241,245,255)
    B->>K: neuen Schlüssel einführen, in keys jeder Instanz
    B->>K: Schlüssel aktivieren, zweiter Schritt
    W->>R: runDue PSEUDONYMIZATION_RUN, Abgleich des Schlüsselbestands
    Note over R,D: je Mandant eine eigene Transaktion, Mandantensatz geteilt gesperrt
    Note over R,D: Reihenfolge der Kanten nur zu Teilen festgelegt, die Siegelzeile vor dem Kettenkopf des Audits
    R->>K: keys und activeKeyId
    R->>D: erfassten Stand fortschreiben, Compare-and-Set auf version
    R->>D: Siegelzeile ändern oder anlegen, soweit nötig, unter ausschließlicher Sperre
    R->>D: Läufe in PENDING anlegen, soweit die Änderung sie verlangt
    R->>U: PSEUDONYM_KEY_CHANGE je Änderung
    W->>R: runDue PSEUDONYMIZATION_RUN, fälliger Lauf
    R->>D: Lauf mit Lease übernehmen, PENDING nach RUNNING
    R->>U: PSEUDONYMIZATION_RUN, Anfang des Laufs
    loop je Gruppe von PSEUDONYM_REKEY_BATCH_SIZE Objekten, je Gruppe eine Transaktion
      R->>K: keys und activeKeyId
      alt ein als gebraucht erfasster Schlüssel fehlt
        R->>D: Versuch endet mit PSEUDONYMIZATION_UNAVAILABLE und zählt
      else die Instanz nennt den erfassten aktiven Schlüssel nicht
        R->>D: Gruppe freigeben, Lauf nach PENDING, der Versuch zählt nicht
      else Bestand der Instanz passt
        R->>D: Aktuellen Tresoreintrag bis Transaktionsende binden
        R->>K: Eintrag mit dem alten Schlüssel öffnen, mit dem aktiven VAULT-Schlüssel siegeln
        R->>K: Suchschlüssel je lesbarem MAC-Schlüssel bilden
        R->>D: reseal, Siegelung und Suchschlüssel des Eintrags ersetzen
      end
    end
    R->>D: nach der letzten Gruppe Lauf COMPLETED
    R->>U: PSEUDONYMIZATION_RUN, Ende, und REIDENTIFICATION mit objectCount
  end
```

Der Abgleich läuft je Mandant in eigener Transaktion, die den Mandantensatz geteilt sperrt; von gleichzeitigen
Abgleichen eines Mandanten wirkt je Änderung einer (Compare-and-Set auf `version`). Dieselbe Transaktion schreibt den
Stand fort, legt die Läufe nach
[SPEC-241](specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung) Nr. 2 a) an und erfasst jede
Änderung als `PSEUDONYM_KEY_CHANGE`; die Aktivierung allein ist kein Ereignis
([SPEC-236](specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor) Nr. 4 a) und c)). Die Zeile des
Siegelschlüssels ändert allein der Abgleich, unter ausschließlicher Sperre und nur auf den Schlüssel, den seine Sicht
als aktiven nennt, mit späterem `validFrom` als dem der Zeile und ohne erfasstes `retiredAt`, `revokedAt`,
`compromisedFrom` oder `destroyedAt`; fehlt sie, legt er sie an
([SPEC-236](specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor) Nr. 7 d)).

Das Diagramm zeigt den Lauf `REKEY_VAULT`; `PURGE_KEY_FORMS` löscht die Gleichheitsformen eines vernichteten
`MAC`-Schlüssels ([SPEC-241](specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung) Nr. 2 a),
b) und d)). `REKEY_VAULT` entsteht in `PENDING` und verarbeitet die Objekte aufsteigend nach Kennung in Gruppen von
`PSEUDONYM_REKEY_BATCH_SIZE`, je Gruppe in einer Transaktion; die Objekte des Typs zählt er vor der ersten Gruppe in
einer eigenen Lesetransaktion ohne Sperre. Nach der Bindung der Siegelschlüsselzeile bindet er
den aktuellen Tresoreintrag
bis zum Transaktionsende, öffnet ihn mit dem alten Schlüssel und siegelt
ihn mit dem aktiven `VAULT`-Schlüssel neu und ergänzt seine Suchschlüssel um die aller lesbaren `MAC`-Schlüssel, ohne
den Objektzustand zu berühren. Einen Eintrag, dessen `VAULT`-Schlüssel vernichtet ist, öffnet er nicht; er zählt das
Objekt in `unreadable` und setzt fort
([SPEC-241](specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung) Nr. 2 f)). Eine Gruppe
läuft nur, wenn `activeKeyId` den erfassten aktiven `MAC`-Schlüssel nennt und kein als gebraucht erfasster
Schlüssel fehlt. Fehlt ein als gebraucht erfasster Schlüssel, endet der Versuch mit
`PSEUDONYMIZATION_UNAVAILABLE` und zählt; fehlt keiner und nennt die Instanz den erfassten aktiven Schlüssel nicht,
geht der Lauf nach `PENDING` zurück, ohne gegen `MAX_RECALC_ATTEMPTS` zu zählen
([SPEC-241](specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung) Nr. 2 a) und b)). Ein Lauf
wird als `PSEUDONYMIZATION_RUN` am Anfang und am Ende erfasst; in der Transaktion, in der er endet, entsteht genau ein
Ereignis `REIDENTIFICATION` mit `objectCount`
([SPEC-241](specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung) Nr. 2 c),
[SPEC-239](specification.md#spec-239--rückführung) Nr. 7 b)). Ein `MAC`-Schlüssel darf erst nach `COMPLETED`
vernichtet werden ([SPEC-241](specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung) Nr. 3).

Spezifikation zum Diagramm: [SPEC-236](specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor),
[SPEC-241](specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung),
[SPEC-239](specification.md#spec-239--rückführung),
[SPEC-486](specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns).

## Mandantenfähigkeit — [ARC-071](#arc-071) bis [ARC-073](#arc-073)

Eine Installation hält mehrere Mandanten in einer gemeinsamen Datenbank; ein Mandant ist ein Datenraum darin
([`LH-FA-36`](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)). Objekte, Relationen, Ereignisse,
Aufträge, Audit, Löschprotokoll, Pseudonym-Tresor, Regelpakete mit Berechtigungsmodell und die Datensätze der IAM-Module
gehören genau einem Mandanten; die Typen sind für alle Mandanten einer Installation dieselben, und allein die
Mandantensätze und die Datensätze der Installation (etwa Audit, Freigeber-Schlüssel, Modell, belegte Zugänge und
Bereiche der Ziele) gehören keinem ([SPEC-300](specification.md#spec-300--mandantenkontext-und-isolation) Nr. 4). Die
Sicht zeigt, wo der Mandant in der Struktur steckt:

- a) **Mandantenkontext ([`ARC-071`](#arc-071)).** Ein Aufruf eines Driving Ports trägt den Mandanten als Eingabe und im
  Sicherheitskontext ([`ARC-026`](#arc-026)); Driven Ports erhalten ihn mit. Ausgenommen sind die Mandantenverwaltung
  (Kontext ohne Mandant, außer beim Sperren des eigenen Mandanten), Operationen der Installation, die
  Betreiber-Eingänge, die den Mandanten ohne Sicherheitskontext als Parameter tragen, die Initialisierung
  ([`ARC-103`](#arc-103)), die Fortsetzung eines Prozesses ([`ARC-004`](#arc-004)) mit dem Mandanten der Instanz, der
  Empfang einer Nachricht ([`ARC-104`](#arc-104)), der den Mandanten der Nachricht verwendet, und die fällige
  Hintergrundarbeit des Kerns (`BackgroundWorkPort`,
  [SPEC-486](specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns)), die den Mandanten, alle
  Mandanten oder die Installation betrifft ([SPEC-300](specification.md#spec-300--mandantenkontext-und-isolation) Nr. 3
  f)). Woher der Driving Adapter ihn nimmt (Token-Claim, Pfad, Header, Auftrag), entscheidet der Adapter; der
  OIDC-Adapter ([`ARC-055`](#arc-055)) kann einen konfigurierbaren Claim lesen. Ohne verifizierten Claim gilt der
  Mandant eines Principals allein, wenn die Authentisierung ihn dafür ausweist. Jeder Aussteller gilt allein für die
  ausdrücklich genannten Mandanten oder, mit Begründung, für alle
  ([SPEC-300](specification.md#spec-300--mandantenkontext-und-isolation) Nr. 2 e)); die Liste der Mandanten nennt allein
  diese. Worker und Consumer setzen den Kontext aus dem Auftrag oder dem Ereignis. Der Use Case prüft ihn vor jedem
  Zugriff; fehlt er, ist er mehrdeutig oder gehört er einem gesperrten Mandanten, endet der Aufruf mit einem eindeutigen
  Fehlercode.
- b) **Isolation im Persistenzadapter ([`ARC-072`](#arc-072)).** Der Adapter beschränkt jede Abfrage und jede Mutation
  auf den Mandanten des Aufrufs. Die abgeleitete Schemadatei ([`ARC-064`](#arc-064)) führt an jeder mandantengebundenen
  Tabelle die Spalte `tenant_id`;
  Primärschlüssel und Indizes berücksichtigen sie, Eindeutigkeitsindizes gelten je Mandant. Objektkennungen bleiben
  global eindeutig. Ein Objekt eines anderen Mandanten verhält sich wie nicht vorhanden; eine mandantenübergreifende
  Abfrage, Auswertung oder Relation und das Verschieben eines Objekts zwischen Mandanten gibt es nicht. Die Fixtures der
  Port-Contracts ([`ARC-034`](#arc-034)) prüfen das für jeden Adapter.
- c) **Audit und Schlüssel je Mandant.** Die Audit-Komponente ([`ARC-056`](#arc-056)) führt eine Kette je Mandant; die
  Kettenwurzel folgt aus der Mandantenkennung, Prüfpunkte, Restore-Erfassung und Löschprotokoll sind je Mandant, und
  Appends serialisieren nur je Mandant. Die Pseudonymisierung ([`ARC-061`](#arc-061)) nutzt je Mandant einen
  Schlüsselsatz (MAC, VAULT) der Schlüsselverwaltung ([`ARC-062`](#arc-062)) und einen Tresor; dasselbe
  Klartext-Pseudonym unterscheidet sich zwischen Mandanten. Auch der Schlüssel, der die Prüfpunkte der Kette signiert,
  und der Verifikationsschlüssel gehören genau einem Mandanten; ihre Haltung liegt außerhalb der Audit-Datenhaltung, die
  Prüfoperation eines Mandanten verwendet nur dessen Verifikationsschlüssel. Beim Löschen eines Mandanten entfällt der
  Tresor, und der Schlüsselsatz der Pseudonymisierung wird über den Port vernichtet; der Schlüssel zur Prüfung der
  Prüfpunkte bleibt bis zum Ablauf der Audit-Aufbewahrung der Ereignisse des Mandanten erhalten, damit ihre Kette
  prüfbar bleibt.
- d) **Mandantenverwaltung ([`ARC-073`](#arc-073)).** Mandant anlegen, sperren, aufheben und löschen mit Frist sind Use
  Cases der IAM-Module ([`LH-FA-37`](lastenheft.md#lh-fa-37--mandantenverwaltung)); die Fristen folgen dem Muster der
  Lebenszyklus-Fristen der Identität ([`ARC-059`](#arc-059), [`ARC-060`](#arc-060)), und der Löschlauf ruft auch
  `PolicyPort.deleteTenant` und entfernt die Vermerke des Mandanten aus der Ablage ([`ARC-097`](#arc-097)); sein
  Löschprotokoll bleibt dort und entsteht mit dem Beginn des Laufs. Der Mandant gilt erst als gelöscht, wenn die
  Schlüssel der Pseudonymisierung vernichtet sind. Der Mandantensatz liegt hinter dem Port `TenantRegistry` im
  Grundschema ([`ARC-064`](#arc-064)), kein Typ eines Typmoduls. Zwei Berechtigungen stehen nebeneinander: Die
  Berechtigung des Installationsverwalters gilt in einem Kontext ohne Mandant und umfasst alle Übergänge; die
  Berechtigung zum Sperren des eigenen Mandanten gilt im Mandantenkontext und umfasst nur das Sperren dieses Mandanten.
  Beide geben keinen Zugriff auf Mandantendaten, und einen Principal mit Datenzugriff über Mandanten hinweg gibt es
  nicht. Ein gesperrter Mandant weist alle Aufrufe in ihm ab ([`ARC-071`](#arc-071)), auch das Aufheben durch einen
  Principal des Mandanten; aufheben kann nur der Installationsverwalter. Jede Operation ist auditiert, die des
  Installationsverwalters und das Sperren in der Kette des betroffenen Mandanten; eine abgewiesene Aktion gegen einen
  nicht vorhandenen Mandanten steht in der Kette der Installation, je Aussteller und Zeitfenster einzeln bis zur
  Obergrenze, darüber nur im Sammelereignis des Ausstellers. Das Anlegen nimmt nur die Kennung des Mandanten und
  teilt keine Berechtigung zu: Mit der ausgelieferten Policy entstehen sie aus dem ersten Berechtigungsmodell
  ([`ARC-083`](#arc-083)), die ersten Identitäten und Zuordnungen im Startzustand ([`ARC-089`](#arc-089)).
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

Spezifikation zum Diagramm: [SPEC-300](specification.md#spec-300--mandantenkontext-und-isolation),
[SPEC-486](specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns).

Ein Mandant ([`ARC-073`](#arc-073)) trägt genau einen Zustand aus `ACTIVE`, `SUSPENDED`, `DELETION_PENDING` und
`DELETED`; zulässig sind nur die Übergänge des Diagramms ([SPEC-301](specification.md#spec-301--mandantenverwaltung)
Nr. 2) und einer: Nach einem Restore setzt das Framework einen Mandanten, den das Löschprotokoll als gelöscht ausweist
und den der wiederhergestellte Stand nicht als `DELETED` führt, nach `DELETION_PENDING` (Nr. 7). Gesperrt ist der
Mandant in `SUSPENDED` und `DELETION_PENDING`, und `DELETED` ist der Endzustand; der Mandantensatz bleibt bestehen.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> ACTIVE : CREATE
    ACTIVE --> SUSPENDED : SUSPEND
    SUSPENDED --> ACTIVE : RESUME
    ACTIVE --> DELETION_PENDING : REQUEST_DELETION, Frist beginnt
    SUSPENDED --> DELETION_PENDING : REQUEST_DELETION, Frist beginnt
    DELETION_PENDING --> ACTIVE : CANCEL_DELETION vor Fristende und vor Beginn des Löschlaufs
    DELETION_PENDING --> DELETED : DELETE_DUE nach Fristende, Löschlauf und vernichteten Schlüsseln
  }
```

`DELETE_DUE` löst allein das System aus; bei einem Schlüssel, der noch nicht vernichtet ist, bleibt der Mandant
`DELETION_PENDING` ([SPEC-301](specification.md#spec-301--mandantenverwaltung) Nr. 5). Den eigenen Mandanten sperrt
auch ein Principal im Mandantenkontext, alle anderen Übergänge der Installationsverwalter
([SPEC-301](specification.md#spec-301--mandantenverwaltung) Nr. 2 und Nr. 3 d)). Die Reihenfolge der Aufrufe der
Mandantenverwaltung zeigt das folgende Sequenzdiagramm.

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
            T->>P: Mandantensatz ausschließlich sperren und ändern, nach dem Rechtezähler
      T->>U: Ereignis in der Kette des Mandanten, in derselben Transaktion
      T-->>V: Ergebnis
    end
    M->>T: eigenen Mandanten sperren (Kontext des Mandanten)
        T->>Y: Zustand und Berechtigung zum Sperren des eigenen Mandanten prüfen, ohne Sperre
    alt Mandant gesperrt, nicht berechtigt oder anderer Übergang
      T-->>M: Abweisung, keine Änderung
    else berechtigt
            T->>P: Rechtezähler und Satz sperren, Zustand und Berechtigung erneut prüfen, Mandant sperren

      T->>U: Ereignis in der Kette des Mandanten, in derselben Transaktion
      T-->>M: Ergebnis
    end
    Note over T,P: Die Berechtigungen öffnen keinen Zugriff auf Objekte, Relationen oder Audit eines Mandanten
  end
```

Der Löschlauf eines fälligen Mandanten läuft ohne Aufrufer ([SPEC-301](specification.md#spec-301--mandantenverwaltung)
Nr. 5):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  participant T as ARC-073 Mandantenverwaltung
  participant D as ARC-013 Datenhaltung
  participant A as ARC-097 Ablage
  participant K as ARC-062 Schlüsselverwaltung
  participant U as ARC-056 Audit
  rect rgb(241,245,255)
    T->>D: Beginn festschreiben (nicht mehr zurücknehmbar), Eintrag des Löschprotokolls
    D-->>A: Löschprotokoll nachschreiben
    T->>D: Daten in Gruppen entfernen
    T->>K: Schlüssel des Mandanten vernichten
    alt vernichtet und kein Schlüssel übrig
      T->>D: Mandant gelöscht
      T->>U: Ereignis in der Kette des Mandanten, in derselben Transaktion
    else ausstehend oder gescheitert
      Note over T,K: Mandant bleibt vorgemerkt und gesperrt, Signal, nächster Lauf wiederholt
    end
  end
```

Spezifikation zum Diagramm: [SPEC-301](specification.md#spec-301--mandantenverwaltung).

## Typregistrierung und Persistenzschema — [ARC-063](#arc-063) und [ARC-064](#arc-064)

Typen werden im Typmodul der Anwendung und in den Typmodulen der IAM-Module, der Entscheidungskomponente und fachlicher
Module außerhalb des Frameworks deklariert ([`ARC-063`](#arc-063)), je einer eigenen Bibliothek.

- a) Einen freigegebenen Typ, etwa die Identität, kann ein anderes Typmodul um eigene Felder erweitern; die Ableitung
  führt die Felder des Typs und die Erweiterungen zu einem Snapshot und einer Tabelle zusammen.
- b) Das Framework registriert die Typmodule in der Initialisierung ([`ARC-103`](#arc-103), [`ARC-001`](#arc-001)) aus
  der beim Übersetzen erzeugten Beschreibung ihrer Typen, auf der JVM und im nativen Image auf demselben Weg, und
  leitet daraus Validierung und einen unveränderlichen Snapshot ab, dessen Versionskennung aus dem Inhalt folgt; gleiche
  Typen ergeben dieselbe Versionskennung. Der Typbestand ist je Installation einer und gilt für alle Mandanten; ein
  Mandant hat keine eigenen Typen. Eine Änderung der Typen ist ein neues Release der Anwendung und gilt ab der
  Initialisierung mit diesem Release. Der Vergleich zweier Snapshots ist eine Funktion des Frameworks; was die Anwendung
  mit dem Ergebnis tut, ist ihre Sache.
- c) Der Persistenzadapter ([`ARC-064`](#arc-064)) leitet aus den registrierten Typen die neutrale Schemadatei ab;
  gleiche Typen ergeben dieselbe Datei und denselben Digest; jede mandantengebundene Tabelle trägt `tenant_id`
  ([`ARC-072`](#arc-072)). Er führt nie DDL aus und braucht keine DDL-Rechte. Die Datei liegt als Artefakt vor, ihre
  Verwendung ist Hilfe, kein Zwang: Wie die Anwendung ihr Schema aktuell hält, ist ihre Sache.
- d) Typen zur Laufzeit anzulegen oder zu ändern ist nicht vorgesehen, die Typregistratur ist nur lesend einsehbar
  ([SPEC-019](specification.md#6-externe-verträge)).
- e) Verfahren, Typabbildung, Snapshot und Vergleich, Schemadatei und Digest stehen in
  [SPEC-253](specification.md#spec-253--typdeklaration-und-registrierung) bis
  [SPEC-256](specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) und
  [SPEC-259](specification.md#3-defaults-und-konstanten).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    MOD["ARC-063 Typmodule: Anwendung, IAM-Module, Entscheidungskomponente und fachliche Module außerhalb des Frameworks"]
    REG["ARC-001 Typregistratur: Registrierung in der Initialisierung"]
    SNP["Unveränderlicher Snapshot mit Versionskennung"]
    PER["ARC-064 Persistenzadapter: Ableitung der Schemadatei"]
    DAT["Schemadatei (Artefakt, kein DDL)"]
    MOD -->|"Initialisierung (ARC-103)"| REG
    REG --> SNP
    REG --> PER
    PER --> DAT
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Spezifikation zum Diagramm: [SPEC-019](specification.md#6-externe-verträge),
[SPEC-253](specification.md#spec-253--typdeklaration-und-registrierung),
[SPEC-256](specification.md#spec-256--persistenzschema-ableitung-der-schemadatei),
[SPEC-259](specification.md#3-defaults-und-konstanten).

## Open IAM Library-First — [ARC-045](#arc-045) bis [ARC-048](#arc-048)

<a id="arc-045"></a>

### ARC-045 — Produkt- und Modulgrenze

`open-iam` ist das **einbettbare IAM-/IGA-Framework** als Hauptprodukt. Der generische BLF-Kern ist eine
wiederverwendbare interne Architekturschicht mit eigenständig veröffentlichbaren Artefakten; IAM-/IGA-Libraries sind
ebenfalls eigenständig konsumierbar. Eine Rückabhängigkeit von BLF auf IAM gibt es nicht
([SPEC-061](specification.md#spec-061--modul-abhängigkeitsregeln),
[SPEC-106](specification.md#spec-106--dependency--sbom--und-security-gates)).

<a id="arc-046"></a>

### ARC-046 — Einbettung des Frameworks in der Anwendung

Die Komposition bildet die Anwendung; das Framework liefert Bausteine und beschreibt in der Anwenderdokumentation, wie
man sie bildet. Prozess, Lebenszyklus und technische Adapter liegen außerhalb der Libraries; Bootstrap, Lebenszyklus und
Transaktion (UoW) beziehen sie über dokumentierte Ports
([SPEC-099](specification.md#spec-099--primärer-consumer-vertrag),
[SPEC-026](specification.md#spec-026--unitofwork-und-outbox)). Ohne Umsetzung des Policy-Ports oder eines
Pflichtvertrags scheitert die Initialisierung ([`ARC-103`](#arc-103);
[SPEC-101](specification.md#spec-101--bootstrap-in-der-jvm-der-anwendung),
[SPEC-388](specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz)). IAM-Libraries
exponieren typisierte Ports und Use Cases. Die Einbettung setzt weder einen zentralen IAM-Dienst noch HTTP-Loopback,
Spring, Micronaut, einen Messaging-Broker, Kubernetes, Temporal oder Keycloak voraus
([SPEC-101](specification.md#spec-101--bootstrap-in-der-jvm-der-anwendung)).

<a id="arc-047"></a>

### ARC-047 — Weitere Komposition der Referenzanwendung

Die weitere Komposition der Referenzanwendung exponiert dieselben IAM-Use-Cases, etwa über REST und Messaging. Sie setzt
die Use-Cases um; die Geschäftslogik liegt im Katalog
([SPEC-102](specification.md#spec-102--weitere-komposition-und-remote-api)). Konforme Kompositionen teilen die
Rule-/Process-Engine und IAM-Fachverträge. Eine Anwendung kann denselben Weg gehen; das Framework liefert dafür nur
Bausteine.

<a id="arc-048"></a>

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

Spezifikation zum Diagramm: [SPEC-102](specification.md#spec-102--weitere-komposition-und-remote-api).

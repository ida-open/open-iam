# Spezifikation — Deploymentunabhängiges Business Logic Framework und IAM/IGA

**Bezug zum Lastenheft:** Diese Spezifikation präzisiert die in `spec/lastenheft.md` formulierten Anforderungen (`LH-*`-IDs). Bei Konflikt gewinnt das Lastenheft — präzisieren ja, erweitern nie.


---

## 1. Algorithmen und Datenflüsse

### LH-FA-01.a — Schema-Publish
1. Entwurf erzeugen und typisieren. 2. Referenzen, Kardinalitäten und erlaubte Ausdrucksfunktionen validieren. 3. Abhängigkeitsgraph auf Zyklen prüfen. 4. Migrations-/Kompatibilitätsprüfung ausführen. 5. Unveränderlichen Snapshot mit Versionskennung veröffentlichen.

### LH-FA-02.a — Objektänderung
Command mit erwarteter Version empfangen; Berechtigung und Schema-Snapshot prüfen; synchrone Invarianten auswerten; Objekt und Outbox-Eintrag atomar speichern; neue Version zurückgeben. Bei Versionskonflikt `OBJECT_VERSION_CONFLICT`.

### LH-FA-03.a — Recalculation
Änderungsereignisse erzeugen deduplizierbare Aufgaben `(objectId, ruleVersion, causeVersion)`; Worker wertet den azyklischen Graph aus; Ergebnisse werden als versionierte Commands zurückgeschrieben. Wiederholung ist idempotent.

### LH-FA-04.a — Prozessausführung
Veröffentlichte Definition referenzieren; Trigger mit eindeutiger Event-ID konsumieren; Instanzzustand persistieren; Retry-/Timeout-Regeln anwenden; externe Effekte über idempotente Activities ausführen.

### LH-FA-05.a — Provisionierung
Sollzustand ableiten; Connector-Operation planen; Zielsystem mit stabiler Korrelationskennung aufrufen; Ergebnis, Fehler und Wiederholungen persistieren.

### LH-FA-06.a — Autorisierung und Audit
Vor Mutation Policy prüfen; erfolgreiche Mutation und fachliches Audit atomar persistieren. Ablehnungen ohne sensitive Payload protokollieren.

### LH-FA-07.a — Schema-Migration
Änderung klassifizieren (kompatibel/inkompatibel); inkompatible Aktivierung ohne explizite Migrationsstrategie verweigern.

### LH-FA-08.a — API-Versionierung
Schema- und API-Version in Verträgen explizit; inkompatible Änderungen nur mit neuer Vertragsversion.

### LH-FA-09.a — Framework als Embedded Library
1. Host bindet reine Kotlin/JVM-Module und den gewählten Driven-Persistenzadapter ein. 2. Bootstrap verbindet Driving-/Driven-Ports in-process. 3. Host veröffentlicht einen typisierten Schema-/Regel-Snapshot. 4. Host ruft `evaluate`/`validate` ohne Netzwerk auf. 5. Ergebnis und verwendete Snapshot-Version werden zurückgegeben. Keine IAM-spezifischen Imports im generischen Kern.

### LH-FA-10.a — Transaktionaler Monolith
Der Host stellt `UnitOfWork` bereit: Version prüfen, synchron validieren, Objekt-/Relationsänderung, Audit und Outbox in **einem** lokalen Commit persistieren. Recalculation wird als persistenter Auftrag im selben Commit erfasst, erst nach Commit ausgeführt und nach Crash wieder aufgenommen. Ohne Kafka, Temporal oder Kubernetes startbar.

### LH-FA-11.a — Betriebsmodell-Konformität
Ein Test-Fixture definiert Regel-Snapshot, initialen Objektzustand, Commands, erwartete Entscheidungen und kanonischen Endzustand. Embedded- und Distributed-Runner führen dasselbe Fixture aus. Distributed-Runner wartet bis Queue-Leerlauf oder explizitem Timeout; verglichen werden fachliche Werte, Fehlercodes und Regelversionen, nicht technische IDs, Uhrzeiten oder Reihenfolgen unabhängiger Events. Timeout ist ein Testfehler, keine erlaubte Abweichung.

### LH-FA-12.a — Autoritativer Business Logic Catalog
Entwürfe werden typgeprüft, auf Zyklen und unerlaubte Operationen geprüft, als unveränderliche Paketversion atomar veröffentlicht und für eine Auswertung fixiert. Ein logischer Katalog ist autoritativ; Embedded- und Distributed-Runtimes dürfen denselben Snapshot lokal auswerten. Entscheidungen tragen `rulePackageVersion`, `decisionId` und eine auditierbare Erklärung ohne geheime Attribute. Simulation ist read-only. Externe Business-Services und Connectoren dürfen keine eigene kundenspezifische Entscheidungslogik enthalten.


### LH-FA-13.a — Versioniertes Threat Model und Review-Gate
Jeder DFD-Datenfluss trägt eine ID, Source, Destination, Datenklassifikation und Trust-Boundary-Referenz. Für jede Bedrohung sind STRIDE-Kategorie, Angriffsweg, Risiko, Owner, Gegenmaßnahme, Testreferenz und Status dokumentiert. Der Review-Gate verlangt eine explizite Security-Impact-Bewertung bei Änderungen an Schnittstellen, Rollen, Rule-Operatoren, Trust Boundaries oder Datenklassifikation. Ein automatischer Check prüft nur formale Vollständigkeit; Risikobewertung erfordert menschliches Review.

### LH-FA-14.a — Sicherer Regelpaket-Lifecycle
Entwurf → statische Validierung → Security-Review → getrennte Freigabe → atomare Veröffentlichung → Laufzeit-Digest-Prüfung → Aktivierung. Freigeber und Ersteller müssen für privilegierte Änderungen verschiedene Principals sein. Signatur/Vertrauensanker werden als Adapter-Policy spezifiziert; der Mindestnachweis besteht aus Digest, Freigabeidentität und autorisiertem Herkunftskanal. Bei ungültigem Paket fail-closed ohne Fallback auf eine unbestätigte Version.

### LH-FA-15.a — Security Enforcement
Die Host-Anwendung übergibt einen verifizierten Principal-/Service-Kontext; der Use Case prüft Berechtigungen unmittelbar vor Mutation. Eingehende Connector-Daten werden gegen das veröffentlichte Schema geprüft. Replay wird über Command-ID, Objektversion und idempotente Effekte behandelt. Die deklarative Engine nutzt deterministische Operatoren, Schritt-/Zeit-/Speicherlimits und verbietet I/O, Reflection und Kundencode.

### LH-FA-16.a — Maven-Modul- und Publikationsmodell

Die Maven-Publikation trennt **fachliche Module**, **Runtimes**, **optionale Adapter** und **Testhilfen**. Ein Gradle-Modul ist nicht automatisch ein veröffentlichtes Maven-Artefakt. `blf-bom` ist ein reines Maven-POM (`packaging=pom`) mit `dependencyManagement`-Einträgen für alle und nur die im Release tatsächlich veröffentlichten BLF-Module. Ein Release-Train vergibt dieselbe Framework-Version an alle in diesem Train publizierten BLF-Artefakte. Das BOM verwaltet zunächst ausschließlich eigene `groupId`-Koordinaten und ersetzt keine fremden BOMs.

### LH-FA-17.a — Reproduzierbare Publikation und API-Politik

Ein Release-Kandidat erzeugt JARs, POMs, Gradle Module Metadata, Sources-/Javadoc-Artefakte soweit vorgesehen, BOM und Prüfnachweise. Er wird in ein isoliertes Test-Repository veröffentlicht; erst danach prüfen unabhängige Gradle- und Maven-Verbraucher die Auflösung und die Embedded Runtime. Das API-Diff gegen den letzten freigegebenen Release prüft JVM-Binärsignaturen einschließlich Kotlin-spezifischer ABI-Aspekte. Eine inkompatible Änderung erfordert eine dokumentierte Versions-/Migrationsentscheidung. Die konkrete SemVer-/Pre-1.0-Politik ist vor dem ersten öffentlichen Release festzulegen.

### LH-FA-18.a — SBOM-Release-Vertrag

Pro publiziertem JAR wird aus den **für dieses Artefakt tatsächlich aufgelösten** Abhängigkeiten eine CycloneDX-JSON-SBOM erzeugt; direkte und transitive Komponenten sowie ihre Beziehungen werden soweit vom Build-Tool auflösbar erfasst. Der Build erzeugt ein unveränderliches Release-Manifest mit Artefakt-Koordinaten, Dateinamen, SHA-256, SBOM-Datei, SBOM-SHA-256 und Build-ID. Die aggregierte SBOM deckt die tatsächlich publizierten Komponenten ab und darf optionale, nicht publizierte Adapter nicht als veröffentlichte Artefakte ausgeben. Für `blf-bom` (`packaging=pom`) gilt ein separater Metadaten-/SBOM-Nachweis, kein erfundenes JAR.

### LH-FA-19.a — Schwachstellen-, Lizenz- und Provenance-Vertrag

Ein freigabefähiger Release hat einen versionierten Scan- und Lizenzbericht, eine nachvollziehbare Build-Provenance sowie Signatur-/Digest-Prüfung für veröffentlichte Artefakte und ihre SBOMs. Kritische/hohe Findings werden nach definierter Policy unter Berücksichtigung von Erreichbarkeit, Exploit-Signalen und Kontext bewertet; automatische Scanner sind nicht alleinige Freigabeinstanz. Ausnahmen referenzieren Komponente, Version, Befund, Owner, Begründung, Freigeber und Ablaufdatum. Unbewertete Verstöße und ungültige Provenance blockieren den Release.


### LH-FA-20.a — Architecture Fitness Functions

Ein CI-Runner prüft die gerichtete Gradle-Modulgraphstruktur, verbotene Paketimporte, Adapter-zu-Kern-Abhängigkeitsrichtung, zyklische Abhängigkeiten und die Zentralität der Geschäftslogik. Statische SOLID-Heuristiken (Komplexität, Größe, Interface-Breite) erzeugen reproduzierbare Befunde, ersetzen aber kein Designreview. Die verbindliche Regelmatrix steht in SPEC-111.

### LH-FA-21.a — Gemeinsame Port-Contracts und ABI-Gate

Jeder Port erhält einen Contract mit Vorbedingungen, Nachbedingungen, Fehlercode-Mapping, Idempotenz, Transaktionsgrenzen und Negativfällen. Ein Adapter-Runner führt identische Fixtures gegen Embedded-/Distributed-Implementierungen aus, soweit der Port in beiden Betriebsmodellen existiert. Ein ABI-Diff vergleicht öffentliche Maven-APIs mit dem letzten freigegebenen Release; Breaking Changes benötigen eine dokumentierte Versionierungsentscheidung. Technische Unterschiede bei Retry, Netzwerk und Queue sind zulässig, nicht jedoch fachliche Ergebnisabweichungen.


## 2. Datenstrukturen und Schemas

### SPEC-001 — Objektinstanz
`ObjectInstance { id: UUID, typeId: String, schemaVersion: String, version: Long, properties: Map<String, TypedValue> }`; Beziehungen werden gesondert mit eigener Identität und Kardinalitätsvalidierung modelliert.

### SPEC-002 — Schema-Snapshot
`SchemaSnapshot { typeId, version, propertyDefinitions, relationDefinitions, validationRules, calculatedRules, status }`; veröffentlichte Snapshots sind unveränderlich.

### SPEC-003 — Domain Event
`DomainEvent { eventId, aggregateId, aggregateVersion, type, schemaVersion, occurredAt, correlationId, payloadRef }`.

### SPEC-004 — Recalculation Job
`RecalculationJob { jobId, objectId, ruleVersion, causeVersion, status, attempts, nextRunAt }`.

### SPEC-005 — Prozessdefinition
`ProcessDefinition { id, version, trigger, steps, retryPolicy, timeoutPolicy }` mit geschlossener Menge erlaubter Step-Typen.

### SPEC-025 — Framework API und Runtime
`BusinessLogicRuntime { validate(ValidationRequest): ValidationResult, evaluate(EvaluationRequest): EvaluationResult, analyzeDependencies(DependencyRequest): DependencyGraph }`. Eingaben tragen `rulePackageVersion`, `schemaVersion` und `correlationId`; keine Transport- oder IAM-spezifischen Typen im API-Modul.

### SPEC-026 — UnitOfWork und Outbox
`UnitOfWork.execute(command, expectedVersion, operation)` führt Schema-/Policy-/Regelprüfung und Objekt-/Relationsmutation, fachlichen Audit, Outbox-Append und die Anlage der Recalculation-Aufträge (SPEC-004) atomar aus. Adapter müssen Rollback aller Teile garantieren; `OutboxPublisher` versendet erst nach Commit und darf Duplikate erzeugen. Ein fehlgeschlagener Commit erzeugt keinen bestätigten Event.

### SPEC-027 — Regelpaket
`RulePackage { packageId, version, schemaRefs, rules, dependencyGraph, digest, status }`; `status = DRAFT | PUBLISHED | RETIRED`. Veröffentlichte Pakete sind unveränderlich. Auswertung pinnt genau eine veröffentlichte Version; bei fehlendem Snapshot wird vor fachlicher Mutation mit `RULE_SNAPSHOT_UNAVAILABLE` abgebrochen. Offen: der Mechanismus, der Snapshots zu Embedded-Hosts und Distributed-Services bringt.

### SPEC-028 — Konformitätsfixture
`ConformanceFixture { fixtureId, rulePackageDigest, initialState, commands, expectedDecisions, expectedCanonicalState, timeout }`. Kanonisierung entfernt ausschließlich dokumentierte technische Metadaten; fachliche IDs und Werte bleiben erhalten. Gleichheit wird erst nach nachgewiesener Abarbeitung aller abhängigen Aufträge geprüft.

### SPEC-029 — Decision Trace
`DecisionTrace { decisionId, rulePackageVersion, inputObjectVersion, matchedRuleIds, effects, correlationId }`; für Simulation `persisted=false`. Sensitive Attribute werden in Telemetrie und Debug-Ausgabe nicht ausgegeben; fachlicher Audit verwendet ein getrenntes Berechtigungskonzept.

### SPEC-039 — Threat Record
`ThreatRecord { threatId, dfdFlowIds, boundaryIds, strideCategory, assetIds, attackScenario, likelihood, impact, riskLevel, owner, controls, testIds, status, reviewDate }`. Pflichtfelder dürfen nicht fehlen; Risikoakzeptanz benötigt genehmigenden Principal, Begründung und Ablaufdatum.

### SPEC-040 — Security Impact Record
`SecurityImpact { changeId, changedFlows, changedBoundaries, changedPermissions, modelUpdateRequired, rationale, reviewer, reviewedAt }`. Ohne Review kein Freigabestatus.

### SPEC-041 — Regelpaket-Freigabenachweis
`PackageApproval { packageId, version, digest, authorPrincipal, approverPrincipal, approvedAt, approvalPolicyVersion }`. Bei privilegierten Änderungen `authorPrincipal != approverPrincipal`; Digest-Prüfung vor Aktivierung.

### SPEC-042 — Security Context
`SecurityContext { principalId, principalType, tenantScope, permissions, authenticatedAt, correlationId }`. Der Kontext muss von einem vertrauenswürdigen Driving Adapter verifiziert sein; vom Client gelieferte Identitätsclaims gelten nicht ungeprüft.

### SPEC-043 — Engine Limits
`EvaluationBudget { maxSteps, maxDepth, maxDuration, maxInputBytes }`. Die Engine bricht bei Überschreitung mit einem strukturierten Fehler ab; keine partielle Mutation. Konkrete Standardwerte sind vor Implementierungsabnahme zu entscheiden.

## 3. Defaults und Konstanten

| ID | Konstante | Default | Zweck |
|---|---|---|---|
| `SPEC-006` | `MAX_EXPRESSION_DEPTH` | 32 (Vorschlag) | Ressourcenbegrenzung |
| `SPEC-007` | `MAX_RECALC_ATTEMPTS` | 8 (Vorschlag) | Begrenzte Wiederholungen |
| `SPEC-008` | `SCHEMA_STATUS` | `DRAFT/PUBLISHED/RETIRED` | Lebenszyklus |

Alle Zahlen sind vor Implementierung durch Lasttests und Bedrohungsanalyse zu bestätigen.

## 4. Fehler-Codes und Logging-Felder

| ID | Code | Auslöser | Verhalten |
|---|---|---|---|
| `SPEC-009` | `OBJECT_VERSION_CONFLICT` | Erwartete Version veraltet | HTTP 409, keine Mutation |
| `SPEC-010` | `SCHEMA_VALIDATION_FAILED` | Ungültige Metadaten | HTTP 422, Feldpfade |
| `SPEC-011` | `RULE_CYCLE_DETECTED` | Zyklischer Graph | Publish verweigert |
| `SPEC-012` | `ACCESS_DENIED` | Policy verweigert | HTTP 403, keine sensiblen Details |
| `SPEC-013` | `CONNECTOR_RETRYABLE` | Temporärer Zielsystemfehler | Retry nach Policy |

Logfelder: `correlation_id`, `operation`, `result`, `duration_ms`; keine sensitiven Attributwerte.

| ID | Code | Auslöser | Verhalten |
|---|---|---|---|
| `SPEC-030` | `RULE_SNAPSHOT_UNAVAILABLE` | Gepinnter Snapshot fehlt | Keine Mutation, expliziter Fehler; bei HTTP 503 |
| `SPEC-031` | `CONFORMANCE_TIMEOUT` | Abhängige Jobs nicht fristgerecht abgeschlossen | Test-Gate schlägt fehl, kein fachliches Erfolgsergebnis |
| `SPEC-032` | `RULE_PACKAGE_REJECTED` | Ungültige oder ausführbare Kundenlogik | Veröffentlichung verweigert, validierte Fehlerpfade |
| `SPEC-044` | `RULE_PACKAGE_INTEGRITY_FAILED` | Digest/Herkunft nicht verifiziert | Keine Aktivierung, Security Audit |
| `SPEC-045` | `RULE_PACKAGE_NOT_APPROVED` | Freigabe fehlt oder SoD verletzt | Keine Veröffentlichung |
| `SPEC-046` | `ACCESS_DENIED` | Principal nicht berechtigt (Security Context, SPEC-042) | Keine Mutation; Code und Status wie SPEC-012 |
| `SPEC-047` | `EVALUATION_BUDGET_EXCEEDED` | Ressourcenlimit erreicht | Sicherer Abbruch, kein Commit |
| `SPEC-048` | `THREAT_MODEL_REVIEW_REQUIRED` | Pflichtanalyse fehlt | Release-Gate blockiert |

## 5. Metriken und Tracing-Felder

| ID | Signal | Attribute | Grenze |
|---|---|---|---|
| `SPEC-014` | `blf.object.command.duration` | service, operation, result | Keine Objektattribute |
| `SPEC-015` | `blf.recalculation.pending` | queue, rule_class | Keine Personenkennungen |
| `SPEC-016` | `blf.connector.operation` | connector_type, outcome | Keine Credentials |

Metriknamen des IAM-unabhängigen Kerns tragen das Präfix `blf.`; das Präfix `iam.` ist Metriken von IAM-Adaptern vorbehalten.

Export der Host-Anwendung (Monolith oder Service) ausschließlich via OTLP zum OpenTelemetry Collector; Audit-Ereignisse separat. Der reine Framework-Kern verlangt keinen laufenden Collector und blockiert keine fachlichen Transaktionen bei Exportfehlern.

## 6. Externe Verträge

| ID | Vertrag | Beschreibung | Status |
|---|---|---|---|
| `SPEC-017` | `POST /v1/objects` | Objekt anlegen | Entwurf |
| `SPEC-018` | `PATCH /v1/objects/{id}` | Versionierte Mutation mit `If-Match` | Entwurf |
| `SPEC-019` | `POST /v1/schemas/{type}/publish` | Schema veröffentlichen | Entwurf |
| `SPEC-020` | `ObjectChanged.v1` | Outbox-Event | Entwurf |
| `SPEC-021` | `RecalculateObject.v1` | Interner Command | Entwurf |

Konkrete OpenAPI-/AsyncAPI-Schemas werden gesondert festgelegt.

### SPEC-033 — Embedded Driving Port
`BusinessLogicRuntime` wird als lokale JVM-API bereitgestellt. REST/gRPC und Messaging sind optionale Driving Adapter und keine Voraussetzung für `evaluate` oder `validate`.

### SPEC-034 — Distributed Driving Port
Externe Commands werden über versionierte Driving Adapter in dieselben Application-Use-Cases übersetzt. Ein fachlicher Objektzustand besitzt genau einen autoritativen Writer; andere Services dürfen ihn nicht direkt ändern.

### SPEC-035 — Geschäftslogik-Verbot in Adaptern
Driven Adapter implementieren technische Effekte und Mapping, keine kundenspezifischen fachlichen Entscheidungen. Architekturprüfungen prüfen Imports und verbotene Abhängigkeiten; fachliche Code-Reviews ergänzen die nicht vollständig automatisierbare Kontrolle.

### SPEC-049 — Security-Review-Gate
`make threat-model-check`: prüft DFD- und Threat-IDs, gültige Referenzen, Pflichtfelder, dokumentierte Review-Entscheidung und nicht akzeptierte hohe/kritische Risiken. Die maschinelle Prüfung ersetzt keine fachliche Risikoentscheidung.

## 7. Festlegungen der Harness-Werkzeuge

| ID | Werkzeug | Prüfkriterium |
|---|---|---|
| `SPEC-022` | `make architecture-check` | Domain importiert keine Adapter-/Frameworkmodule; Application kennt keine Adapter |
| `SPEC-023` | `make docs-check` | LH-, SPEC-, ARC-Referenzen und Pflichtabschnitte konsistent |
| `SPEC-024` | `make test` | Unit- und Integrationstests einschließlich Konflikt-, Retry- und Zyklusfällen |

Tooling und genaue Gate-Semantik werden erst mit dem Repository-Bootstrap implementiert; keine Behauptung bereits funktionierender Gates.

| ID | Werkzeug | Prüfkriterium |
|---|---|---|
| `SPEC-036` | `make conformance-check` | Gleiche Fixtures in Embedded und Distributed Runtime; kanonische fachliche Ergebnisse identisch; Timeout und Diff als Fehler |
| `SPEC-037` | `make embedded-smoke` | Monolith ohne Kubernetes/Kafka/Temporal starten, Commit/Crash-Recovery und lokale Port-Aufrufe prüfen |
| `SPEC-038` | `make rule-package-check` | Typsicherheit, Zyklusfreiheit, erlaubte Operationen, unveränderliche Snapshots und Simulation ohne Persistenz |

### SPEC-059 — Maven-Artefaktkatalog und Publikationsstatus

Der Vorschlagskatalog lautet: `blf-api`, `blf-model`, `blf-rules`, `blf-engine`, `blf-process`, `blf-catalog`, `blf-security`, `blf-runtime-embedded`, `blf-runtime-distributed`, `blf-testing`; optional `blf-persistence-jdbc`, `blf-observability-otel`, `blf-messaging-kafka`, `blf-spring-boot-starter`; zusätzlich `blf-bom`. **14 funktionale Kandidaten + ein BOM, nicht 15 zugesagte Releases;** dazu kommt der optionale Kandidat `blf-security-oidc` (SPEC-109). Der Katalog in SPEC-107 führt für jedes Modul `proposed|published|internal`, öffentliche API, Abhängigkeitsregeln und optionale Technologie. Group-ID und Artefaktversion sind vor der ersten Publikation verbindlich festzulegen; `org.example.blf` ist nur ein Platzhalter.

### SPEC-060 — BOM-Inhalt und Auflösungsregeln

`blf-bom` besitzt `packaging=pom`, eine eigene Maven-Koordinate und in `dependencyManagement` exakt einen Eintrag je im Release veröffentlichtem BLF-JAR. Versionen entsprechen der BOM-Version; keine nicht veröffentlichten BLF-Module und keine Drittanbieter-Artefakte werden erzwungen. Das BOM ist **keine Dependency**, die alle BLF-JARs transitiv einbindet. Gradle-Verbraucher verwenden `platform(...)`, Maven-Verbraucher `dependencyManagement` mit `scope=import` und `type=pom`. Normale Gradle-Plattformen sind keine strikt erzwungenen Versionen; Konflikte und Overrides müssen zusätzlich geprüft werden.

### SPEC-061 — Modul-Abhängigkeitsregeln

Der generische Kern (`blf-api`, `blf-model`, `blf-rules`, `blf-engine`, `blf-process`, `blf-catalog`, `blf-security`) darf keine IAM-spezifischen, Spring-, Kafka-, Kubernetes-, Datenbanktreiber- oder konkreten OTel-Adapter-Abhängigkeiten besitzen. Technische Adapter hängen nur **nach innen** auf veröffentlichte Ports/Modelle; `blf-runtime-embedded` und `blf-runtime-distributed` verwenden dieselbe Engine-Version. Keine Zyklen zwischen Gradle-Projekten; Test-Fixtures dürfen keine produktiven Abhängigkeitskanten einschleusen. Die Matrix in SPEC-107 ist normativ für Architektur-Gates.

### SPEC-062 — Publikationsmetadaten und Supply Chain

Jedes veröffentlichte JAR enthält korrekte Maven-Koordinaten, transitive POM-Abhängigkeiten und Gradle Module Metadata, Lizenz-/SCM-/Entwicklerinformationen gemäß Repository-Policy, Checksums und einen zum Build gehörenden Provenienz-Nachweis. Veröffentlichte Koordinaten dürfen nicht überschrieben werden. Signaturformat, Repository und Trust Anchors werden vor dem ersten öffentlichen Release entschieden; fehlende Entscheidung blockiert die öffentliche Veröffentlichung, nicht lokale Entwicklung.

### SPEC-063 — ABI- und Versionierungsvertrag

Ein ABI-Checker vergleicht alle öffentlichen JVM-Signaturen mit der letzten freigegebenen Version. Kotlin-Metadaten, Inline-Funktionen, Default-Argumente und Java-Interoperabilität müssen im API-Review berücksichtigt werden. Unbeabsichtigte Breaking Changes blockieren. Bewusste Brüche erfordern dokumentierte Versionspolitik, Release Notes und Migrationshinweise; keine stillschweigende Änderung einer bereits publizierten Version.

### SPEC-064 — Isolierte Verbraucher- und Conformance-Tests

Ein Maven- und ein Gradle-Kotlin-DSL-Consumer lösen `blf-bom` und veröffentlichte Runtime-/Adapter-Artefakte ausschließlich aus dem isolierten Release-Kandidaten-Repository auf. Testorakel: keine manuell gesetzten BLF-Einzelversionen; BOM-Versionen stimmen mit JARs/POMs überein; transitive Auflösung erfolgreich; Embedded-Smoke ohne Kafka/Kubernetes/Spring; identische fachliche Engine-Ergebnisse in beiden Runtimes, soweit Distributed im Release enthalten ist. Maven- und Gradle-Dependency-Trees werden als Nachweise archiviert.

### SPEC-065 — Publikations- und BOM-Gates

Geplante Targets: `make module-boundary-check`, `make bom-check`, `make api-compatibility-check`, `make consumer-smoke`, `make publication-check`. Ein Gate ist nur grün, wenn der Check **tatsächlich ausgeführt** wurde und für denselben Commit/Release-Kandidaten gilt. Exit-Code `0` = bestanden, `1` = Regelverletzung, `2` = fehlender/ungültiger Prüfaufbau; fehlende oder übersprungene Pflichtchecks blockieren den Release. Die Implementierung dieser Targets ist **noch ausstehend**.

### SPEC-066 — Negative Publikationsfixtures

Die Prüfsuite enthält mindestens: (P-01) absichtlich fehlender BOM-Eintrag, (P-02) BOM referenziert nicht veröffentlichtes JAR, (P-03) Modulzyklus, (P-04) verbotene Spring-/Kafka-Abhängigkeit im Kern, (P-05) unbeabsichtigter API-Bruch, (P-06) abweichende Engine-Version zwischen Runtimes (geprüft durch `conformance-check`), (P-07) überschreibbarer Release und (P-08) fehlerhafte transitive POM-Auflösung. Jedes Fixture muss das zugehörige Gate erwartungsgemäß scheitern lassen; ein nicht ausgeführtes Fixture ist kein PASS.

### SPEC-067 — SBOM-Manifest und Artefaktzuordnung

`ReleaseArtifact { coordinates, packaging, sha256, buildId, sbomPath?, sbomSha256?, metadataEvidencePath? }`. `packaging=jar` verlangt eine CycloneDX-SBOM; `packaging=pom` verlangt einen dokumentierten Metadaten-/SBOM-Nachweis. Die Artefaktliste muss exakt mit dem Publikationsmanifest übereinstimmen. Für jedes JAR ist die eindeutige Zuordnung SBOM → Artefakt über Manifest und Digest zu verifizieren. Eine SBOM ist kein signierter Build-Nachweis.

### SPEC-068 — CycloneDX-SBOM-Vertrag

Primärformat CycloneDX JSON, Schema-Version als Release-Policy-Parameter gepinnt. `metadata.component`, `components`, `dependencies` und verfügbare Paket-IDs/Hashes werden validiert; fehlende Herkunftsdaten werden als `unknown` gekennzeichnet statt erfunden. Ein Format-/Schema-Upgrade erfordert Consumer-Kompatibilitätsprüfung. SPDX-Export ist optional und nicht Release-Voraussetzung.

### SPEC-069 — Aggregierte Release-SBOM

Aggregat referenziert den vollständigen veröffentlichten Artefaktsatz einschließlich optional publizierter Adapter, dedupliziert Komponenten anhand stabiler Identifikatoren und erhält Abhängigkeitskanten. Es ersetzt nicht die individuellen JAR-SBOMs. Eine reine BOM-POM-Datei darf nicht als ausführbare Komponente dargestellt werden.

### SPEC-070 — Vulnerability-/License-Policy

`SupplyChainFinding { findingId, componentPurl, version, advisoryId?, licenseId?, severity?, exploitEvidence?, reachability?, disposition, evidence, reviewedBy }`. Scanresultate werden gegen die zum Scanzeitpunkt verwendete Datenbasis versioniert. Nicht eindeutig zuordenbare Lizenz-/Advisory-Befunde werden zur manuellen Klärung markiert. Spätere Advisories erfordern eine erneute Bewertung bereits veröffentlichter Releases. Freigabeschwellen und zulässige Lizenzen sind offene Policyentscheidungen; bis dahin ist kein produktiver Release freigabefähig.

### SPEC-071 — Ausnahme- und Risikoakzeptanzvertrag

`SupplyChainException { exceptionId, artifact, component, version, findingId, justification, approver, approvedAt, expiresAt, compensatingControls }`. Ablauf, Scope-Abweichung, fehlende Freigabe oder nachträgliche Manipulation führen zu `DENY`. Ausnahmen dürfen ungültige Signaturen, fehlende SBOMs oder ungesicherte Herkunft nicht stillschweigend legitimieren.

### SPEC-072 — Provenance und Signatur

`ReleaseProvenance { buildId, sourceRevision, builderIdentity, buildWorkflow, artifactDigests, sbomDigests, generatedAt, attestationRef }`. Attestation und Signaturen werden gegen projektseitig definierte Vertrauensanker geprüft; die konkrete Signaturtechnik ist vor der Implementierung zu entscheiden. Keine Veröffentlichung bei nicht verifizierbarem Nachweis. Reproduzierbarkeit ist ein separates Prüfkriterium und wird nicht aus einer Signatur abgeleitet.

### SPEC-073 — SBOM-/Supply-Chain-Gates

Geplante Targets: `make sbom-check` prüft Schema, Komponenten-/Dependency-Referenzen, Publikationsmanifest, Digests und Vollständigkeit; `make supply-chain-check` prüft Scans, Lizenzpolicy, Ausnahmen und Provenance. Exit `0` = bestanden, `1` = Policy-/Testfehler, `2` = Infrastruktur-/Konfigurationsfehler; Exit `2` ist **nicht** bestanden. Für Releases sind beide Targets verpflichtend, inklusive Negativfixtures. Kein stilles `warn-only` bei fehlenden Scandaten.

### SPEC-074 — Testorakel und maschinenlesbarer Bericht

`SupplyChainGateResult { releaseId, gateId, status, artifact, findingIds, exceptionIds, evidencePaths, policyVersion, toolVersions, timestamp }`, Status `PASS|FAIL|ERROR`. Negativtests: fehlende SBOM, falscher JAR-Digest, ungültiges CycloneDX-Schema, fehlende transitive Dependency, abgelaufene Ausnahme, Lizenzkonflikt, Advisory ohne Entscheidung, manipulierte Attestation, falsch zugeordnete SBOM, nicht publizierter Adapter im Aggregat. Das Orakel prüft sowohl den Gate-Exit-Code als auch, dass keine Publikation stattfand.


### SPEC-075 — Architecture Rule Record

`ArchitectureRule { ruleId, principle, scope, prohibitedDependencies, severity, automatedCheck, reviewerGuidance }`. Jede Regel hat eine stabile ID; ein Tool-Befund nennt Regel-ID, Modul, Datei und verletzte Abhängigkeit.

### SPEC-076 — Modulgraph- und Dependency-Inversion-Check

`architecture-check` prüft alle Gradle-Projektkanten und Bytecode-/Import-Abhängigkeiten. Der fachliche Kern darf nicht von Spring, Kafka, JPA, Kubernetes, IAM-Modulen oder Runtime-Adaptern abhängen; zyklische Gradle-Modulabhängigkeiten sind verboten. Ausnahmen für Drittanbieter dürfen keine fachliche Kernabhängigkeit legitimieren. Fachmodule und Services dürfen keine Abhängigkeit auf Vendor-Exporter oder Anbieter-Clients für Telemetrie tragen; der Export erfolgt ausschließlich über den Observability-Port und den OTLP-Adapter zum Collector ([`LH-RB-03`](lastenheft.md#lh-rb-03--randbedingung)).

### SPEC-077 — SOLID-Heuristik und Review-Record

`solid-check` führt statische Heuristiken für Komplexität, Größe und Interface-Breite sowie projektspezifische Architekturregeln aus; Kandidaten für die Werkzeuge sind Detekt und Konsist. `DesignReview { changeId, affectedModules, srpRationale, extensionPoint, portSegregation, dependencyDirection, reviewer, reviewedAt }` wird bei neuen öffentlichen Ports, Modulen oder komplexen Komponenten verpflichtend. Schwellwerte werden versioniert in Toolkonfigurationen festgelegt, nicht hier erfunden.

### SPEC-078 — Port Contract Fixture

`PortContractFixture { portId, adapterId, initialState, command, expectedResult, expectedError, expectedState, expectedAudit, expectedOutboxEffects, retryScenario }`. Für identische fachliche Eingaben gelten identische Invarianten; Unterschiede bei technischen IDs/Uhrzeiten werden kanonisiert.

### SPEC-079 — API-/ABI-Kompatibilitätsvertrag

`ApiCompatibilityReport { artifact, previousVersion, candidateVersion, breakingChanges, decisionId, approvedBy, status }`. Ein nicht genehmigter ABI-Bruch blockiert Release; Kotlin-Metadaten und Java-Nutzbarkeit werden berücksichtigt. Noch nicht freigegebene Erstversionen besitzen keine fiktive Referenzversion.

### SPEC-080 — Architektur-Ausnahmevertrag

`ArchitectureException { exceptionId, ruleId, scope, owner, rationale, approvedBy, expiresAt, reviewIssue }`. Eine abgelaufene, unvollständige oder scope-fremde Ausnahme blockiert das Gate. Keine Ausnahme erlaubt verstreute kundenspezifische Geschäftslogik oder eine unautorisierte Privilegienentscheidung.

### SPEC-081 — CI-Gates und Reports

`make architecture-check`, `make solid-check`, `make contract-test`, `make api-compatibility-check` liefern deterministische Exit-Codes (0 = bestanden, ungleich 0 = Fehler), JUnit XML sowie maschinenlesbaren JSON-Report mit Regel-/Fixture-ID, betroffener Komponente, Ergebnis und Ausnahme-ID. PR: Architektur, SOLID und betroffene Contracts; Release: vollständige Contracts, Conformance und ABI. Die Ausnahme-ID im Bericht ist die `exceptionId` der Ausnahme nach SPEC-080. Fehlende Tools, fehlende Referenzartefakte bei bestehenden Releases oder nicht ausführbare Tests dürfen nicht als Erfolg gelten.

### SPEC-082 — Negative Architecture Fixtures

`ARCH-NEG-01` verbotener Spring-Import im Core; `ARCH-NEG-02` zyklische Gradle-Abhängigkeit; `ARCH-NEG-03` Adapter verletzt Port-Fehlervertrag; `ARCH-NEG-04` Adapter erzeugt doppelten fachlichen Effekt bei Retry; `ARCH-NEG-05` ungenehmigter ABI-Bruch; `ARCH-NEG-06` abgelaufene Ausnahme; `ARCH-NEG-07` kundenspezifische Entscheidung im Connector; `ARCH-NEG-08` Vendor-Exporter-Abhängigkeit in einem Fachmodul oder Service; `ARCH-NEG-09` Import eines IAM-Moduls im generischen Kern. Alle Fixtures müssen den vorgesehenen Gate-Fehler nachweisen.

## 8. Security-Gates und Negativtests – verbindlicher Implementierungsvertrag

### SPEC-050 — Security-Negativtests
`make security-negative-test`: ungültige Regelpakete, SoD-Verletzungen, unautorisierte Mutationen, Replay, manipulierte Connector-Daten, Ressourcenerschöpfung und Secret-Redaction. Beide Runtimes werden mit denselben fachlichen Fixtures getestet; netzwerkbezogene Tests gelten zusätzlich für Distributed.

### SPEC-051 — Gemeinsamer Security-Fixture-Vertrag

Ein maschinenlesbares Fixture enthält mindestens `schemaVersion`, `testId`, `threatIds`, `requirementIds`, `runtimeScope`, `preconditions`, `attack`, `expected`, `evidence`. `expected` beschreibt `errorCode`, `mutationCountDelta`, `outboxCountDelta`, `auditExpectation`, `snapshotDigestUnchanged` und gegebenenfalls `externalEffectCountDelta`. Unzutreffende Felder müssen explizit als `notApplicable` begründet werden; `null` darf einen erwarteten Sicherheitsnachweis nicht ersetzen. Fixtures werden vor der Ausführung gegen ein versioniertes Schema validiert; unbekannte Felder werden abgelehnt. Beispiel-Fixtures werden unter `tests/security/fixtures/` abgelegt; sie sind **Spezifikationsfixtures**, keine ausführbaren Tests.

### SPEC-052 — Security-Test-Harness und Orakel

Der Runner erzeugt pro Test eine isolierte, reproduzierbare Ausgangslage mit festen IDs, fixierter Clock und deterministischem Rule-Snapshot; startet den Angriff über einen öffentlichen Driving Port beziehungsweise die echte Broker-/Servicegrenze; liest danach den autoritativen Objektzustand, Audit, Outbox, Snapshot und beobachtete Zielsystemeffekte. **Ein Fehlercode allein gilt nicht als bestanden.** Assertions prüfen alle angegebenen Zustandsdeltas, fehlende Teilmutationen, unveränderte Berechtigungen, unveränderte Snapshot-Version und Redaction. Ein nicht erreichbarer Testaufbau ist `ERROR`, kein `PASS`. Replays verwenden dieselbe Command-/Event-ID. Tests dürfen keine echten Secrets oder produktiven Zielsysteme verwenden.

### SPEC-053 — Runtime-Abdeckungsmatrix

`embedded` und `distributed` führen `SEC-01` bis `SEC-06`, `SEC-09`, `SEC-11`, `SEC-12` jeweils gegen ihre echten Adapter aus. `SEC-07` und `SEC-08` sind verpflichtend für `distributed`; `SEC-10` ist ein Embedded-Supply-Chain-/Architekturreview mit prüfbarem Nachweis, **kein technisch durchführbarer Sandbox-Escape-Test**. Für Embedded wird Replay/Idempotenz zusätzlich im Rahmen von `SEC-07E` auf lokaler Outbox/Worker-Ebene geprüft. `SEC-12` bleibt bis zur Entscheidung des Mandantenmodells `BLOCKED` und darf nicht als `SKIPPED` oder `PASS` in eine Release-Freigabe eingehen. Gemeinsame fachliche Fixtures dürfen keine Infrastrukturunterschiede verdecken.

### SPEC-054 — Gate-Stufen und Exit-Codes

| Stufe | Verbindliche Prüfung | Ergebnis bei Fehler |
|---|---|---|
| Pull Request | Threat-Model-Referenzen, Security-Impact-Record, Fixture-Schema, statische Regelpaketprüfung, schnelle Negativtests Embedded | Blockiert Merge |
| Main / Integration | Vollständige Embedded- und Distributed-Security-Negativtests inklusive Replay, Broker-AuthN, Persistenz und Redaction | Blockiert Release-Kandidat |
| Release | Alle Pflichtprüfungen aus Main, Risikoregister/Owner/Review aktuell, signierte oder anderweitig authentisierte Artefakt-Provenienz gemäß gewählter Policy, Nachweise archiviert | Blockiert Freigabe |

`make threat-model-check`, `make security-negative-test`, `make security-report-check` liefern **0** nur bei vollständig bestandenen, anwendbaren Checks; **1** bei verletzter Sicherheitsregel/Assertion; **2** bei ungültiger Konfiguration, fehlenden Fixtures, fehlendem Runner, Infrastrukturfehler oder unvollständigen Nachweisen. Andere Exit-Codes gelten als Gate-Fehler. Ein `SKIPPED`, `BLOCKED`, `ERROR`, `UNKNOWN` oder fehlendes Resultat eines Pflichtchecks blockiert; optionale Checks müssen vorab explizit als optional definiert sein. Eine befristete Risikoakzeptanz ist **keine** automatische Umwandlung fehlgeschlagener Tests in `PASS`.

### SPEC-055 — Security-Report und Provenienz

Pro Test erzeugt der Runner JUnit XML **und** einen JSON-Bericht nach `tests/security/report.schema.json`. Pflichtfelder: `schemaVersion`, `runId`, `commit`, `artifactDigest`, `runtime`, `testId`, `threatIds`, `status`, `startedAt`, `durationMs`, `assertions`, `evidenceRefs`, `toolVersion`. Zulässige Status: `PASS`, `FAIL`, `ERROR`, `BLOCKED`, `SKIPPED`. Der Report-Checker validiert Schema, Testvollständigkeit, referenzierte Bedrohungen, zu erwartende Runtime-Abdeckung, Duplikate und Artefaktbindung. Belege enthalten keine Secrets; die CI archiviert Reports mit unveränderlicher Build-ID. JUnit-XML ist für Anzeige/CI-Integration, JSON ist der autoritative Maschinenvertrag.

### SPEC-056 — Risikoakzeptanz und Ausnahmeregel

Eine Ausnahme ist ein versionierter `RiskAcceptance`-Record mit `threatId`, `scope`, `reason`, `approver`, `approvedAt`, `expiresAt`, `compensatingControls`, `evidenceRefs` und `reviewId`. Der Genehmiger muss unabhängig vom Autor der betroffenen Änderung sein und die noch festzulegende Freigaberolle besitzen. Abgelaufene, nicht signierte/nicht authentisierte oder nicht zuordenbare Ausnahmen blockieren. Eine Ausnahme kann **nur** einen ausdrücklich akzeptierten Restrisikobefund behandeln, nicht fehlende Tests, Schemafehler oder eine fehlende Security-Impact-Prüfung. Die konkrete Genehmigungsrolle und maximale Gültigkeit sind vor Release festzulegen; bis dahin sind Ausnahmen nicht freigabefähig.

### SPEC-057 — Security-Testkatalog und erwartete Orakel

| Test | Threat | Angriff / Fixture | Erforderliches Orakel | Runtime |
|---|---|---|---|---|
| SEC-01 | THR-001 | Gefälschter Principal/fehlende AuthN | `ACCESS_DENIED` oder dokumentierter AuthN-Deny; Objekt/Audit-Mutationszustand unverändert, keine Outbox | beide |
| SEC-02 | THR-002 | Ein Byte am veröffentlichten Paket ändern | `RULE_PACKAGE_INTEGRITY_FAILED`, aktiver Digest unverändert, keine Auswertung des Pakets | beide |
| SEC-03 | THR-003 | Privilegierte Änderung mit anschließendem Audit-Fehler | gesamter Commit scheitert; Objekt/Outbox unverändert; erfolgreicher Pfad besitzt korrelierbaren Audit | beide |
| SEC-04 | THR-004 | Test-Canary als Secret in Eingabe | Canary fehlt in Logs/Traces/Decision Traces/Reports, fachlicher Audit nur autorisiert lesbar | beide |
| SEC-05 | THR-005 | Regel überschreitet festgelegtes Budget | `EVALUATION_BUDGET_EXCEEDED`, keine Teilmutation, kein Outbox-Effekt | beide |
| SEC-06 | THR-006 | Ersteller versucht eigene privilegierte Freigabe | `RULE_PACKAGE_NOT_APPROVED`, kein veröffentlichter Digest-Wechsel | beide |
| SEC-07 | THR-007 | Dasselbe Event doppelt zustellen | genau ein fachlicher Effekt und eine logisch eindeutige Verarbeitung | distributed |
| SEC-07E | THR-007 | Lokalen Outbox-Auftrag nach Crash erneut ausführen | genau ein fachlicher Effekt trotz Wiederaufnahme | embedded |
| SEC-08 | THR-008 | Service ohne gültige Identität am Broker | Deny vor Verarbeitung; kein fachlicher Effekt | distributed |
| SEC-09 | THR-009 | Ungültiges Connector-Attribut einschleusen | Schemafehler, keine unerlaubte Mutation oder Folgeprovisionierung | beide |
| SEC-10 | THR-010 | Untrusted Dependency im Embedded Host nachweisen | Supply-Chain-/Dependency-Gate verweigert Freigabe; keine JVM-Sandbox behauptet | embedded (Review/Gate) |
| SEC-11 | THR-011 | Schreibversuch außerhalb autoritativer UnitOfWork | DB-Rechte verweigern Write oder Architektur-Gate weist Umgehung nach | beide |
| SEC-12 | THR-012 | Fremdmandanten-Zugriff | Deny ohne Datenleck, Mutation oder Event; Testdetails nach Mandantenentscheidung | beide (`BLOCKED` bis entschieden) |

`SEC-03` benötigt getrennte Nachweise für erfolgreichen Audit-Pfad und Rollback bei Audit-Persistenzfehler. `SEC-04` sucht Canary in **allen** gesammelten Exporten, auch Fehlerlogs. `SEC-10` ist eine Policy-Prüfung und kann die Sicherheit beliebigen JVM-Codes nicht garantieren. Als Beispiele unter `tests/security/fixtures/` sind vorzusehen und konkretisieren `SEC-01`, `SEC-02`, `SEC-06` und `SEC-07` exemplarisch; die restlichen Testfälle sind vor Release zu implementieren und dürfen nicht als abgedeckt markiert werden.

### SPEC-058 — Abnahmekriterien und Review-Grenzen

Ein Security-Gate gilt nur dann als technisch nachgewiesen, wenn die ausführbare Implementierung, ein reproduzierbarer CI-Lauf und ein schema-validierter Report für denselben Commit/Artefakt-Digest vorliegen. Dokumentenchecks prüfen nur die **Konsistenz der Spezifikation**. Bis zur Implementierung sind alle technischen Security-Gates `NOT_IMPLEMENTED` und nicht grün. Hohe/kritische offene Bedrohungen dürfen nicht stillschweigend als mitigiert gelten. Der endgültige Gate-Schwellenwert wird vor Implementierungsabnahme auf Grundlage der Risiko-Matrix freigegeben.

## 9. End-to-End-Teststrategie und ausführbare Verträge

Technische Ausführung von [`LH-FA-22`](lastenheft.md#lh-fa-22--end-to-end-tests-für-beide-framework-runtimes) und [`LH-FA-23`](lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--und-release-e2e).

### SPEC-083 — E2E-Szenarioformat

Ein versioniertes JSON-Fixture enthält `schemaVersion`, `scenarioId`, `requirementIds`, `runtimeScope`, `setup`, `steps`, `expected`, `timeoutMs` und `evidence`. Jeder Schritt nennt einen öffentlichen Driving-Port-Command oder eine kontrollierte Fault-Injection-Aktion. `expected` enthält mindestens `objectState`, `decisionTrace`, `processState`, `audit`, `outbox`, `snapshotVersion` und `externalEffects`; unzutreffende Felder müssen begründet als `notApplicable` markiert sein. Fixture-Schema und Beispiele sind unter `tests/e2e/` abzulegen. Testfälle dürfen keine IAM-Fachobjekte voraussetzen.

### SPEC-084 — E2E-Runner und Orakel

Ein gemeinsamer Runner lädt **dasselbe** Fixture in `embedded` und `distributed`; Runtime-Adapter starten reale Framework-Komponenten und kontrollierte Testdoubles nur an externen Systemgrenzen. Der Runner vergleicht kanonisierte fachliche Zustände, stabile Decision-Trace-Felder, Audit-Korrelation, Outbox-/Prozesszustände und externe Effektjournale. Nicht verglichen werden technische IDs, Uhrzeiten, interne Nachrichtenreihenfolgen oder Transportdetails, sofern sie keine fachliche Invariante darstellen. Jeder Test startet aus isoliertem Seed-Zustand mit fixierter Clock und gepinnter Regelversion.

### SPEC-085 — Verbindlicher Framework-E2E-Katalog

| ID | Ablauf | Fachliches Orakel | Runtimes |
|---|---|---|---|
| E2E-001 | Objekttyp als Metadaten veröffentlichen, dann generisches Objekt anlegen | Ohne Neubau oder Neustart der Host-Anwendung: Instanz gegen den Snapshot validiert, mit Schema-Version gespeichert; Zustand, Audit und Outbox konsistent | beide |
| E2E-002 | Abhängiges Attribut ändern | Deterministische Neuberechnung und Decision Trace | beide |
| E2E-003 | Regelpaket veröffentlichen | SoD, Digest, atomare Aktivierung, Ablehnung bei Manipulation | beide |
| E2E-004 | Prozess und Connector ausführen | Statusübergänge und genau erwartete Zielsystemwirkung | beide |
| E2E-005 | Crash nach Commit, Wiederanlauf und Replay | Keine verlorene oder doppelte fachliche Wirkung | beide |
| E2E-006 | Unberechtigter Command | Deny, keine Mutation, keine Outbox, keine Zielwirkung | beide |
| E2E-007 | Konkurrierende Objektversionen | Konflikt statt stillem Lost Update | beide |
| E2E-008 | Snapshot-Wechsel während Auswertung; gepinnter Snapshot fehlt lokal | Laufender Request bleibt an alte Version gebunden; fehlt der Snapshot, Abbruch mit `RULE_SNAPSHOT_UNAVAILABLE` vor jeder Mutation | beide |
| E2E-009 | Audit und Telemetrie | Audit vollständig, keine Secrets in Traces/Logs | beide |
| E2E-010 | Mandantenübergreifender Zugriff | Isolation gemäß noch festzulegendem Mandantenmodell | beide, bis Entscheidung `BLOCKED` |

Die Szenarien E2E-001 bis E2E-009 sind verbindliche Zielabdeckung. E2E-010 darf ohne Mandantenentscheidung nicht als bestanden gelten. Die Szenarien laufen mit mindestens einer Beispieldomäne ohne IAM-Bezug; sie trägt den Nachweis der zweiten Beispieldomäne ([`LH-RB-04`](lastenheft.md#lh-rb-04--randbedingung)). UI-/IAM-JML-Szenarien werden separat in der Host-Anwendung gepflegt.

### SPEC-086 — Testumgebung und Runtime-Matrix

`embedded`: Host-Testanwendung in einer JVM, echte Testdatenbank/Transaktion, lokaler Outbox-Worker und kontrolliertes Connector-Zielsystem; **kein** Kubernetes, Kafka oder Temporal. `distributed`: echte Services mit Broker, Datenbank und Worker in reproduzierbarer Containerumgebung; Kubernetes-Deployment zusätzlich mit Kind/k3d oder gleichwertiger Umgebung. Externe Systeme werden über kontrollierte HTTP-/Event-Testdoubles mit Effektjournal abgebildet. Tests isolieren Schemas/Topics/Namespaces und löschen Daten nach Lauf; produktive Credentials/Zielsysteme sind ausgeschlossen.

### SPEC-087 — Asynchronität, Fehler und Recovery

Der Runner pollt fachliche Zustände mit monotoner Deadline und konfigurierbarem Backoff; keine fixen `sleep()`-Wartezeiten als Synchronisationsmechanismus. Crash-Fixtures definieren exakt den Fehlerpunkt (vor Commit, nach Commit/vor Zustellung, während Consumer-Verarbeitung). Ein Timeout, nicht erreichbare Infrastruktur oder nicht beobachtbarer Zustand ist `ERROR`, nicht `PASS`. Wiederholungen dürfen fachliche Effekte nicht verdoppeln. Fault Injection muss reproduzierbar und vom Test orchestriert sein.

### SPEC-088 — CI-Stufen, Make-Targets und Exit-Codes

| Stufe | Verpflichtende Tests | Gate |
|---|---|---|
| Pull Request | `make e2e-embedded` mit gekennzeichnetem Smoke-Subset | Merge blockieren bei Fehler |
| Main/Integration | `make e2e-embedded`, `make e2e-distributed`, `make e2e-conformance` vollständige Pflichtfälle | Release-Kandidat blockiert |
| Release | Vollständige Dual-Runtime-E2E inklusive Crash/Replay, Security-Assertions, Kubernetes-Deployment-Smoke, Reportprüfung | Veröffentlichung blockiert |
| Nightly | Längere Chaos-/Last-/Resilienzläufe | Nicht automatisch grün; Eskalation und Blockierpolicy vor Inbetriebnahme festlegen |

Die Targets `make e2e-embedded`, `make e2e-distributed`, `make e2e-conformance` und `make e2e-report` sind geplant. `make e2e-report` validiert Berichte und Abdeckungsmatrix. `make e2e-conformance` vergleicht ganze Szenarioläufe beider Runtimes über den normalisierten Ergebnis-Digest (SPEC-089); `make conformance-check` (SPEC-036) vergleicht dagegen Port-Contract- und Konformitätsfixtures und bleibt ein eigenes Gate. Der Kubernetes-Deployment-Smoke läuft in der Release-Stufe als Teil von `make e2e-distributed` und wird im Bericht getrennt ausgewiesen. Exit `0` nur bei vollständig bestandenen Pflichtprüfungen, `1` bei Assertion-/Parity-Fehler, `2` bei Konfiguration, Infrastruktur, fehlendem Runner oder Nachweis. Sonstige Exit-Codes sind Fehler. `BLOCKED`, `SKIPPED`, `ERROR`, `UNKNOWN` oder fehlende Pflichtresultate blockieren; dokumentierte Risikoakzeptanz wandelt keinen fehlenden Test in `PASS` um.

### SPEC-089 — E2E-Reportvertrag

Pro Test und Runtime: JUnit XML sowie JSON nach `tests/e2e/report.schema.json` mit `schemaVersion`, `runId`, `commit`, `artifactDigest`, `scenarioId`, `runtime`, `status`, `durationMs`, `assertions`, `evidenceRefs`, `toolVersion`, `normalizedResultDigest`. Der Paritätsreport vergleicht `normalizedResultDigest` und dokumentiert bei Abweichungen einen strukturierten Diff. Reports werden mit Build-ID archiviert; fehlende, doppelte oder nicht zugeordnete Resultate blockieren. Keine Secrets in Belegen.

### SPEC-090 — Abgrenzung und Abnahme

Framework-E2E prüfen nur generische fachliche Workflows. IAM-/IGA-spezifische Joiner-Mover-Leaver-, Antrags-, Rezertifizierungs- und UI-E2E liegen in der Host-Anwendung; sie dürfen Framework-E2E nicht ersetzen. Conformance- und Port-Contract-Tests bleiben separate Gates; E2E ersetzt weder Unit-, Port-Contract-, Security-Negativ-, ABI-, SBOM- noch Architekturprüfungen. Ein Gate ist erst **technisch nachgewiesen**, wenn Runner, isolierte Umgebung, Testdaten, Reports und reproduzierbare CI-Läufe für denselben Commit/Artefakt-Digest vorliegen. Bis dahin Status `NOT_IMPLEMENTED`.

## 10. OIDC und Keycloak-Referenzintegration

Technische Ausführung von [`LH-FA-24`](lastenheft.md#lh-fa-24--providerneutrale-authentisierung) und [`LH-FA-25`](lastenheft.md#lh-fa-25--keycloak-als-optionales-provisionierungsziel).

### SPEC-091 — Inbound OIDC-Vertrauensgrenze

Nur validierte Access Tokens dürfen einen `SecurityContext` erzeugen: Discovery/JWKS über zugelassene Issuer, kryptographische Signatur mit Algorithmus-Allowlist, `iss`, `aud`, `exp`, `nbf`, sichere Key-Rotation und definierte Clock-Skew-Policy. Keine Akzeptanz von `alg=none`, ungeprüften Claims oder ID-Tokens als API-Bearer. Fehlende oder unpassende Claims blockieren vor fachlicher Mutation. Browser-Clients nutzen Authorization Code mit PKCE; Service-Clients nutzen Client Credentials nur nach ausdrücklicher Policy. Zugelassene Issuer und Endpunkte sind fest konfiguriert.

### SPEC-092 — Providerneutraler SecurityContext

Der Adapter liefert `principalId`, `issuer`, optionalen expliziten `tenantScope`, normalisierte Berechtigungsclaims und `correlationId`; `issuer + sub` identifiziert den externen Principal. IAM-Fachautorisierung ist Aufgabe der Host-Anwendung/Policy-Ports und wird nicht aus Keycloak-Adminrollen implizit abgeleitet. Token und Secrets werden nicht persistiert oder geloggt.

### SPEC-093 — Provisioning Port und Mapping

Ein generischer `ProvisioningTarget` unterstützt `readState(target)` und `apply(command)` mit typisierten, versionierten Commands/Results. Der IAM-Keycloak-Adapter mappt fachliche Entitlements explizit auf Realm-/Clientrollen und Gruppen. Mapping ist versioniert, validiert und außerhalb der Connector-Implementierung gepflegt. Kein beliebiges Kundenscripting. Der Port-Vertrag ist `readState(target: TargetRef): TargetState` und `apply(command: ProvisioningCommand): ProvisioningResult`. Ein Zielsystemkonto trägt eine eigene, korrelierte Identität mit expliziter Realm- und Client-Referenz; Änderungen der freigegebenen Mappingdefinitionen sind auditiert.

### SPEC-094 — Outbox, Wiederholung und Konvergenz

Mutation, Audit, Auftrag und Outbox müssen lokal atomar committen. Keycloak-API-Aufrufe finden erst danach statt. At-least-once-Verarbeitung, stabile Command-IDs, begrenzte Retries/Backoff, Rate-Limit-Behandlung, Read-after-write, Reconciliation und Quarantäne für permanente Fehler. Nach unbekanntem API-Ausgang zuerst Istzustand lesen; HTTP-2xx allein genügt nicht als fachlicher Erfolg. `apply` ist nicht garantiert genau einmal wirksam: Fachliche Idempotenz entsteht aus stabilen Command-IDs, Zustandsermittlung und deterministischer Konvergenz. Zwischen der BLF-Datenbank und Keycloak gibt es keine globale Transaktion.

### SPEC-095 — Berechtigungs- und Mandantengrenzen

Separate minimal privilegierte technische Identitäten für Provisionierung; TLS, Secret-Management und sichere Endpunktkonfiguration. Realm-/Mandantenmapping ist explizit, nicht aus Hostnamen oder Tokenclaims stillschweigend abzuleiten. Bei fehlender Mappingentscheidung fail-closed. Das noch offene Mandantenmodell bleibt ein offener Architekturentscheid. Ein Realm ist nicht automatisch ein Mandant.

### SPEC-096 — Authentisierungs- und Connector-Negativtests

Pflichtfälle: falscher Issuer/Audience, manipulierte Signatur, abgelaufenes Token, unzulässiger Algorithmus, fremder Realm, unzureichende Adminrechte, 401/403/429/5xx, Timeout nach tatsächlicher Zielwirkung, Replay, Drift und Secrets in Logs/Reports. Jede negative Assertion prüft fehlende unautorisierte Wirkung und Audit-Evidenz.

### SPEC-097 — Keycloak-Integrations-E2E

Host-spezifische Keycloak-E2E verwenden echte, isolierte Keycloak-Testinstanz und identische fachliche Fixtures für Embedded und Distributed. Prüfen Token-Validierung, autorisierte Gruppen-/Rollenzuweisung, Entzug, Wiederholung, Recovery, Reconciliation und Zielzustand. Keine Abhängigkeit der Embedded Suite von Kubernetes/Kafka/Temporal. Szenarien `KC-E2E-001–006` stehen in SPEC-117; zunächst `NOT_IMPLEMENTED`.

### SPEC-098 — Veröffentlichung und Nachweise

`make oidc-security-check` und `make keycloak-e2e-embedded`, `make keycloak-e2e-distributed`, `make keycloak-e2e-report` sind geplante Host-/Adapter-Gates, nicht existierende Kommandos. Exit 0 ausschließlich bei vollständigen PASS-Nachweisen, 1 bei Assertion-Fehler, 2 bei Infrastruktur/fehlenden Belegen; jede andere Rückgabe blockiert. Die Keycloak-Host-Gates ergänzen BLF-Conformance und Framework-E2E, ersetzen sie nicht. Tool-/Versions-/Realm-Policy und Eigentümer sind vor Aktivierung festzulegen.


**Offen (§10):** unterstützte Keycloak-Versionen, OIDC-Clientbibliothek, Credential-Verfahren, Rollen-/Scope-Matrix, Realm-/Mandantenmodell, Provisionierungsumfang, Drift-Policy, Event-Schnittstelle, SLO- und Timeout-Budgets und Verantwortliche.

## 11. Open IAM Library-First — SPEC-099 bis SPEC-106

Technische Ausführung von [`LH-FA-26`](lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) und [`LH-FA-27`](lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-optionale-betriebsadapter).

### SPEC-099 — Primärer Consumer-Vertrag

Die IAM-/IGA-Library stellt versionierte Kotlin- und Java-verwendbare In-Process-APIs bereit. Hostanwendungen kontrollieren Bootstrap, Lifecycle, Transaktionsgrenzen und Dependency Injection. Netzwerkzugriffe sind keine Voraussetzung für den API-Einstieg.

### SPEC-100 — IAM-Modulgrenzen

Kandidaten: `open-iam-api`, `open-iam-identity`, `open-iam-access`, `open-iam-governance`, `open-iam-provisioning`, `open-iam-runtime-embedded`, `open-iam-runtime-distributed` sowie optionale Adapter. IAM-Domänenmodule dürfen auf generische BLF-Ports zugreifen, nicht umgekehrt. Finale Aufteilung ist Proposed.

### SPEC-101 — Embedded Bootstrap

Eine externe Hostanwendung verdrahtet IAM-Ports, BLF-Kern, Persistenz und Audit lokal; kein IAM-Server, HTTP, Kubernetes, Kafka, Temporal, Keycloak oder Spring ist obligatorisch. Fehlende Ports müssen mit typisiertem Fehler sichtbar werden. Embedded unterstützt dieselben fachlichen Invarianten wie Distributed.

### SPEC-102 — Optionale Server-/Distributed-Komposition

REST und Kubernetes sind Adapter/Deployment-Varianten über denselben IAM-Anwendungsfall-Ports, keine zweite fachliche Implementierung. Host-API und Remote-API müssen anhand gemeinsamer Contract-Szenarien fachlich übereinstimmen.

### SPEC-103 — IAM-BOM und Publikation

`open-iam-bom` (`packaging=pom`) verwaltet nur tatsächlich veröffentlichte eigene IAM-Artefakte eines gemeinsamen IAM-Release-Trains; kein automatisches Einbringen von Dependencies. BLF-BOM bleibt separat, IAM-BOM referenziert bzw. dokumentiert eine kompatible BLF-Version nach festzulegender Policy. Group-ID, Version und Repository sind offen.

### SPEC-104 — API-, ABI- und Consumer-Gates

Kotlin- und Java-Consumer kompilieren gegen veröffentlichte Release-Kandidaten. Öffentliche APIs und binäre Kompatibilität werden gegen festgelegte Baselines geprüft; Fehler blockieren den Release. Einfache Source-Compile-Proben ersetzen keine ABI-Prüfung.

### SPEC-105 — Library-First E2E-Oracle

E2E startet eine fremde Kotlin-/Java-Hostanwendung mit IAM-Libraries und echter Testpersistenz, führt Identity-, Access- und Governance-Szenarien ohne separaten Server aus und vergleicht mit optionaler Distributed-Komposition. Sicherheit, Audit, Outbox und Fehlerwiederanlauf werden überprüft.

### SPEC-106 — Dependency-, SBOM- und Security-Gates

Für IAM-JARs gelten die vorhandenen Supply-Chain-Gates sinngemäß. Dependency-Gates untersagen Rückkanten BLF→IAM und unbeabsichtigte Pflichtadapter. OIDC/Keycloak sind optional; Autorisierung verbleibt in der IAM-Anwendung. `NOT_IMPLEMENTED` ist kein PASS.

## 12. Modulmatrix, Fitness-Regeln, Threat-Register und Supply-Chain-Orakel

### SPEC-107 — BLF-Modulmatrix

Die Tabelle ist eine **Kandidatenliste**, keine Zusage, dass jedes Modul ein eigenes öffentliches JAR erhält. Die endgültigen Abhängigkeitskanten werden vor Implementierung als Build-Regeln festgelegt; die Spalte „Erlaubte Abhängigkeit“ ist für die Architektur-Gates (SPEC-076) maßgeblich. `groupId` ist offen.

| Artefaktkandidat | Schicht / Rolle | Erlaubte Abhängigkeit (Richtung) | Verboten / Bedingung | Publikationsstatus |
|---|---|---|---|---|
| `blf-api` | Öffentliche Ports/Contracts | JDK/Kotlin Standardbibliothek | Technische Adapter, IAM | proposed |
| `blf-model` | Domänenneutrale Typen | `blf-api` soweit erforderlich | IAM, Framework-Adapter | proposed |
| `blf-rules` | Deklarative Syntax/Validierung | `blf-api`, `blf-model` | Beliebiger Kunden-Code, I/O | proposed |
| `blf-engine` | Auswertung/Dependencies | `blf-rules`, `blf-model`, `blf-api` | Kafka, Spring, DB-Treiber | proposed |
| `blf-process` | Generischer Prozesskern | `blf-api`, `blf-model` | Konkrete Workflow-Engine | proposed |
| `blf-catalog` | Paket-/Snapshot-Verträge | `blf-api`, `blf-model`, `blf-rules` | Remote-Transport im Kern | proposed |
| `blf-security` | Security-Kontext/Policies | `blf-api`, `blf-model` | IAM-Policy-Implementierung | proposed |
| `blf-runtime-embedded` | JVM-In-Process-Komposition | Gemeinsamer Kern, Ports | Pflicht-Kafka/Spring/Kubernetes | proposed |
| `blf-runtime-distributed` | Verteilte Komposition | Gemeinsamer Kern, Ports | Eigene fachliche Engine | proposed |
| `blf-testing` | Testkit/Conformance | Öffentliche Test-/Runtime-APIs | Produktive Abhängigkeit auf das Testkit | proposed |
| `blf-persistence-jdbc` | Optionaler DB-Adapter | Outbound-Ports und JDBC | Rückabhängigkeit des Kerns | proposed |
| `blf-observability-otel` | Optionaler OTel-Adapter | Observability-Port und OTel | Pflicht für reine Kern-Auswertung | proposed |
| `blf-messaging-kafka` | Optionaler Broker-Adapter | Messaging-Port und Kafka | Pflicht für Embedded | proposed |
| `blf-spring-boot-starter` | Optionaler Boot-Adapter | BLF-Publikations-API und Spring | Rückabhängigkeit des Kerns | proposed |
| `blf-security-oidc` | Optionaler generischer OIDC-Adapter (SPEC-109) | Security-Port und OIDC | Pflicht für den Kern; Rückabhängigkeit des Kerns | proposed (optional) |
| `blf-bom` | Maven POM / Versionskatalog | Nur `dependencyManagement` | Runtime-Dependency, Drittanbieter-Pins | proposed |

Die Maven-Artefakte sind **mögliche Publikationsmodule**, nicht automatisch 1:1 Gradle-Projekte. Der generische Kern erhält keine Abhängigkeit auf IAM/IGA, Spring, Kafka, JPA oder Kubernetes; Embedded und Distributed verwenden dieselben fachlichen Port-Contracts. Der Publikationsstatus je Kandidat ist `proposed|published|internal` (SPEC-059). Offen: finale Group-ID, Paketnamenskonventionen und Ziel-Repository; öffentliche API-Grenzen und welche Kandidaten zusammengelegt werden oder intern bleiben; SemVer-Politik vor 1.0, Kotlin-/JDK-Supportmatrix und ABI-Werkzeug; Signaturen, Provenienz, Trust Anchors und Veröffentlichungsberechtigungen; Umfang der ersten veröffentlichten Adapter.

### SPEC-108 — Publikationsinvarianten

1. **Ein gemeinsamer Release-Train:** Für alle in einem Release tatsächlich veröffentlichten BLF-Artefakte gilt dieselbe Version; optionale nicht veröffentlichte Artefakte stehen nicht im BOM.
2. **Ein BOM:** `blf-bom` wird als `pom` veröffentlicht und verwaltet nur eigene BLF-Koordinaten. Ein BOM allein erzwingt keine Laufzeitkompatibilität.
3. **Kein Zyklus:** Jede Build-Dependency ist gerichtet; Runtime-Module teilen dieselbe fachliche Engine.
4. **Keine Technologiekopplung:** Embedded läuft ohne Spring, Kafka, Kubernetes und separaten Service.
5. **Consumer-Probe:** Externe Gradle-/Maven-Projekte lösen den publizierten Release-Kandidaten auf und kompilieren.
6. **Release-Integrität:** Bereits publizierte Versionen werden nicht überschrieben; ABI und POM-Metadaten werden geprüft.

Einbindung (illustrativ; `groupId` und Version sind Platzhalter, keine veröffentlichte Koordinate). Gradle:

```kotlin
dependencies {
    implementation(platform("org.example.blf:blf-bom:1.0.0"))
    implementation("org.example.blf:blf-runtime-embedded")
    implementation("org.example.blf:blf-persistence-jdbc")
    testImplementation("org.example.blf:blf-testing")
}
```

Maven:

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>org.example.blf</groupId>
      <artifactId>blf-bom</artifactId>
      <version>1.0.0</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
```

Für Maven wird die benötigte Runtime zusätzlich in `<dependencies>` deklariert.

`blf-bom` ist Maven-Dependency-Management, **keine SBOM**. Alle tatsächlich veröffentlichten Framework-JARs erhalten eine CycloneDX-SBOM (SPEC-067–074); `blf-bom` erhält einen eigenen Metadaten-/SBOM-Nachweis. SBOM-Generator, Scanner und Signing gehören zum Build-/Release-Prozess und sind keine Maven-Runtime-Libraries des Frameworks.

### SPEC-109 — Optionale OIDC- und Keycloak-Artefakte

`blf-security-oidc` ist ein **optionaler Kandidat** für einen generischen OIDC-Adapter; er wird nur veröffentlicht, wenn API/ABI- und Release-Gates erfüllt sind, und dann nach der Release-Train-Policy in den BLF-BOM aufgenommen. `iam-connector-keycloak` ist ein **Host-Anwendungsartefakt**, kein generisches BLF-JAR und **nicht** im BLF-BOM; es implementiert Provisionierungsports, und die BLF-Engine hängt nicht von Keycloak ab. Die Kandidatenmatrix (SPEC-107) wird nicht rückwirkend als Liste veröffentlichter Artefakte interpretiert. Externe Keycloak-/OIDC-Bibliotheken verwaltet der BLF-BOM nicht als Drittanbieter-Dependencies.

### SPEC-110 — IAM-Artefaktmatrix

Die BLF-Matrix (SPEC-107) bleibt gültig, ist aber nicht die vollständige Produktmatrix: `open-iam` stellt IAM-Fachlibraries als primäres Produkt bereit. Kein IAM-Artefakt ist ein Pflichtadapter.

| IAM-Artefaktkandidat | Zweck | Zulässige Richtung | Pflichtadapter? |
|---|---|---|---|
| `open-iam-api` | Öffentliche IAM-Ports/Use-Case-Verträge | BLF-API/Model soweit erforderlich | Nein |
| `open-iam-identity` | Identitäten/Lifecycle | IAM-API, BLF-Ports | Nein |
| `open-iam-access` | Rollen/Berechtigungen | IAM-API, BLF-Ports | Nein |
| `open-iam-governance` | Genehmigung/Rezertifizierung | IAM-API, BLF-Prozessports | Nein |
| `open-iam-provisioning` | Sollzustand/Provisionierungsports | IAM-API, BLF-Ports | Nein |
| `open-iam-runtime-embedded` | In-Process-Komposition | IAM-Fachmodule und Embedded-BLF | Nein |
| `open-iam-runtime-distributed` | Optionale verteilte Komposition | IAM-Fachmodule und Distributed-BLF | Nein |
| `open-iam-server` | Optionale REST-Distribution | IAM-APIs, Adapter | Nein |
| `open-iam-connector-keycloak` | Optionales Provisionierungsziel | IAM-Provisionierungsports | Nein |
| `open-iam-bom` | IAM-Versionskatalog (`pom`) | Eigene veröffentlichte IAM-Artefakte | Nein |

`iam-connector-keycloak` (SPEC-109) ist der fachliche Platzhalter; `open-iam-connector-keycloak` ist der vorgeschlagene Publikationsname. `blf-bom` verwaltet BLF-Artefakte, `open-iam-bom` IAM-Artefakte. Die Kompositionsrichtung ist `Host → open-iam-api → IAM-Domänenmodule → BLF-Ports/Engine → technische Driven Ports`; die Hostanwendung besitzt Lifecycle, Konfiguration, Persistenzintegration und Sicherheitskontext, und optionale REST-, Distributed-, OIDC- und Keycloak-Adapter hängen an Ports, nicht umgekehrt. Offen: finale Koordinaten und die BLF/IAM-Versionierungspolitik; alle Modulnamen sind Kandidaten.

### SPEC-111 — SOLID-Regelmatrix

| ID | Prinzip | Verbindliche Invariante | Nachweis | Gate |
|---|---|---|---|---|
| SOLID-SRP-01 | SRP | Modul-/Komponentenverantwortung ist dokumentiert; neue große Komponenten benötigen Designreview | DesignReview, statische Heuristiken (Kandidat Detekt) | `solid-check` + Review |
| SOLID-OCP-01 | OCP | Neue Kundenlogik wird deklarativ über Katalog/Ports ergänzt, nicht durch Connector-Entscheidungen | ARCH-NEG-07, Erweiterungsfixture | `architecture-check` |
| SOLID-LSP-01 | LSP | Adapter erfüllen denselben Port-Contract samt Fehlern, Retry und Idempotenz | ARCH-NEG-03/04, Contract-Fixtures | `contract-test` |
| SOLID-ISP-01 | ISP | Öffentliche Ports sind use-case-orientiert; breite Universal-Interfaces brauchen Review | API-Review, Kotlin-Strukturregeln | `solid-check` + Review |
| SOLID-DIP-01 | DIP | Core kennt keine konkreten Adapter/Frameworks | ARCH-NEG-01/02/09, Gradle-Graph, Bytecode-Prüfung (Kandidat ArchUnit) | `architecture-check` |
| SOLID-API-01 | API | Kein unautorisierter ABI-Bruch veröffentlichter Maven-Artefakte | ARCH-NEG-05, ABI-Diff | `api-compatibility-check` |
| SOLID-EXC-01 | Ausnahme | Scope, Owner, Genehmigung und Ablaufdatum vorhanden | ARCH-NEG-06 | Alle betroffenen Gates |

Pull Request: `architecture-check`, `solid-check` und die betroffenen `contract-test`-Fixtures; Reviewpflicht bei neuen Ports, Modulen und Architektur-Ausnahmen. Release: vollständige Contracts, Embedded/Distributed-Conformance, `api-compatibility-check` sowie die Security-, SBOM- und Supply-Chain-Gates. Ein fehlender Runner, eine fehlerhafte Toolkonfiguration, eine ungültige Ausnahme oder ein nicht ausführbarer Pflicht-Test blockiert; es gibt keine grünen Platzhalter. Berichte sind JUnit XML und JSON mit Rule-ID, Fixture-ID, Modul, Status, Ausnahme und Artefaktversion.

SRP, OCP und ISP sind fachliche Entwurfsprinzipien; Größen- und Komplexitätsgrenzen sind nur Indikatoren, und die Entscheidung über fachliche Verantwortlichkeiten fällt im Review. Eine einzelne Klasse darf mehrere technische Methoden besitzen, ohne SRP zu verletzen. Kotlin-spezifische API-Änderungen berücksichtigen neben JVM-Signaturen auch Kotlin-Metadaten. Offen: Auswahl und Versionen der Werkzeuge (Kandidaten Detekt, Konsist, ArchUnit), Schwellwerte, konkrete Gradle-Module, ABI-Toolchain, Baseline-Artefakte und CI-Plattform.

### SPEC-112 — Threat Model: Scope, Assets, Datenflüsse und Trust Boundaries

Methode ist STRIDE je Datenfluss und Trust Boundary. Die Einstufungen sind vorläufige Architekturannahmen, keine gemessenen Risiken; Security Owner und finale Grenzwerte sind zu benennen. Geltungsbereich: Embedded Runtime (ein JVM-Prozess, lokale UnitOfWork/Outbox, lokale Snapshots, keine Prozessisolation zwischen eingebundenen Modulen) und Distributed Runtime (dieselbe Engine in Services, zusätzlich Broker-, Service-Identitäts- und Snapshot-Verteilungsgrenzen). Kundenregeln sind ausschließlich deklarativ, nicht ausführbarer Kundencode.

| Asset | Schutzbedarf |
|---|---|
| A-01 Identitäten/Berechtigungen | Vertraulichkeit, Integrität |
| A-02 Regelpakete/Metadaten | Integrität, Authentizität |
| A-03 Connector-Secrets | Vertraulichkeit |
| A-04 Provisionierungsaufträge | Integrität, Verfügbarkeit |
| A-05 Fachlicher Audit | Integrität, Nachvollziehbarkeit |
| A-06 Service-Identitäten | Authentizität |

| Flow | Quelle → Ziel | Boundary | Daten |
|---|---|---|---|
| DF-01 | Anwender/Studio → Driving Adapter | TB-01 | Commands, Regelentwürfe |
| DF-02 | Driving Adapter → Use Case | TB-02 | Verifizierter Principal-Kontext |
| DF-03 | Catalog → Engine | TB-03 | Snapshot, Digest, Freigabe |
| DF-04 | Use Case → Engine | TB-02 | Evaluierungsanfrage |
| DF-05 | Use Case → Persistenz | TB-04 | Objektmutation, Audit, Outbox |
| DF-06 | Persistenz → Worker | TB-04 | persistenter Auftrag |
| DF-07 | Connector → Zielsystem | TB-05 | technische Aktion, Credentials |
| DF-08 | Object Service → Broker | TB-06 | Event |
| DF-09 | Broker → Worker | TB-06 | Event |
| DF-10 | Catalog → Distributed Worker | TB-03/TB-06 | Snapshot |
| DF-11 | Worker → Zielsystem | TB-05 | idempotente Aktion |

`TB-07` (Embedded-JVM) ist die gemeinsame Prozessgrenze zwischen Host, Integrationscode und Framework; sie lässt sich nicht durch Gradle-Modulgrenzen absichern.

### SPEC-113 — STRIDE-Risikoregister

Der Owner aller Einträge ist der noch zu benennende Security Owner. Der Status sämtlicher Risiken ist `Open / Mitigation proposed`; eine Wirksamkeit der Gegenmaßnahmen ist nicht nachgewiesen, und kritische Risiken sind nicht stillschweigend akzeptiert. Die Negativtests stehen in SPEC-057.

| ID | STRIDE | Angriffsweg / Asset | Scope | Vorläufiges Risiko | Gegenmaßnahme | Negativtest |
|---|---|---|---|---|---|---|
| THR-001 | S | Gefälschter Principal bei DF-01/02; A-01 | Beide | Hoch | Verifizierter Kontext, Autorisierung im Use Case | SEC-01 |
| THR-002 | T | Manipulierter Snapshot bei DF-03/10; A-02 | Beide | Kritisch | Digest, autorisierte Freigabe, immutable Snapshot | SEC-02 |
| THR-003 | R | Bestreiten privilegierter Änderung; A-05 | Beide | Hoch | Getrennter, manipulationsgeschützter Audit, Korrelation | SEC-03 |
| THR-004 | I | Secrets in OTLP/Decision Trace; A-03 | Beide | Hoch | Redaction, Zugriffskontrolle, separater Audit | SEC-04 |
| THR-005 | D | Ressourcenerschöpfung durch komplexe Regeln; A-04 | Beide | Hoch | MaxSteps/Depth/Duration/InputBytes, sicherer Abbruch | SEC-05 |
| THR-006 | E | Selbstfreigabe privilegierter Regel; A-01/02 | Beide | Kritisch | SoD, explizite Freigaberechte, Audit | SEC-06 |
| THR-007 | T/E | Replay/Duplikat von Provisionierungs-Events; A-04 | Distributed | Hoch | Event-Authentizität, Objektversion, Idempotenz | SEC-07 |
| THR-008 | S | Gefälschte Service-Identität am Broker; A-06 | Distributed | Hoch | mTLS oder äquivalente Service-Authentisierung, ACLs | SEC-08 |
| THR-009 | T | Manipulierte Connector-Antwort; A-01 | Beide | Hoch | Eingabevalidierung, Schema-/Typprüfung, minimale Rechte | SEC-09 |
| THR-010 | E | Bösartiger Host-Integrationscode innerhalb derselben JVM; A-01/03 | Embedded | Kritisch | Vertrauenswürdige Adapter, Supply-Chain-Kontrollen; **keine JVM-Sandbox-Garantie** | SEC-10 |
| THR-011 | T | Objektänderung außerhalb der autoritativen UnitOfWork; A-01/05 | Beide | Hoch | DB-Rollen, alleiniger Writer, Audit/Outbox-Transaktion | SEC-11 |
| THR-012 | I | Unbefugtes Lesen fremder Mandanten; A-01 | Beide | Kritisch | Mandantenmodell entscheiden, Autorisierung und Isolation testen | SEC-12 |

### SPEC-114 — Security-Review-Prozess

1. Der Änderungsantrag nennt geänderte Assets, Datenflüsse, Rollen, Operatoren und Trust Boundaries (SPEC-040).
2. Der Security Owner bewertet STRIDE-Szenarien, Eintrittswahrscheinlichkeit, Auswirkung und Risiko.
3. Kontrollen werden auf SPEC- und SEC-Tests abgebildet.
4. Das Release-Gate blockiert fehlende Analysen sowie hohe/kritische Restrisiken ohne autorisierte, befristete Risikoakzeptanz (SPEC-056).
5. Nach der Implementierung werden die Negativtests ausgeführt und die Ergebnisse versioniert dokumentiert.

Offen: Benennung des Security Owners und der Verantwortlichen für Risikoakzeptanz; verbindliche Risiko-Matrix, Freigabeschwellen und Ablauf von Ausnahmen; konkrete Rule-Engine-Budgets (SPEC-043), kryptografische Vertrauensanker und Paket-Freigabetechnik; Mandantenmodell und Isolation; technische Umsetzung der manipulationsgeschützten Audit-Aufbewahrung.

### SPEC-115 — Supply-Chain-Flüsse und Risikoregister

`TB-08` trennt Build-/CI-Identität und externes Artefakt-Repository, `TB-09` fremde Dependency-Repositories und Advisory-Daten vom vertrauenswürdigen Release-Gate.

| ID | Fluss | Trust Boundary | Angriff |
|---|---|---|---|
| DF-12 | Fremdes Dependency-Repository → Build | TB-09 | Dependency Confusion, manipuliertes Package |
| DF-13 | CI/Builder → Release-Manifest/SBOM | TB-08 | Falsche Komponentenliste oder Artefaktzuordnung |
| DF-14 | Scanner/Advisory-Quelle → Release-Gate | TB-09 | Veraltete oder manipulierte Advisory-Daten |
| DF-15 | Signatur-/Attestation-Service → Gate | TB-08 | Gefälschte Herkunft/Schlüsselkompromittierung |
| DF-16 | Gate → Maven-Repository | TB-08 | Publikation trotz FAIL, Artefakt-Austausch |

| ID | STRIDE | Angriffsweg / Asset | Scope | Vorläufiges Risiko | Gegenmaßnahme | Negativtest |
|---|---|---|---|---|---|---|
| THR-013 | T | Manipulierte transitive Dependency; A-02 | Beide | nicht eingestuft | Repository-Policy, Checksums, Dependency-Verification | SC-01 |
| THR-014 | T/R | SBOM passt nicht zum JAR; A-02 | Beide | nicht eingestuft | Digest-gebundenes Manifest, SBOM-Validierung | SC-02 |
| THR-015 | I/T | Unbewertete verwundbare oder lizenzwidrige Komponente; A-02 | Beide | nicht eingestuft | Scan, Lizenzpolicy, Review und Ausnahme | SC-03 |
| THR-016 | S/T | Gefälschte Build-Provenance oder Signatur; A-02 | Beide | nicht eingestuft | Verifizierte Attestation, Vertrauensanker | SC-04 |
| THR-017 | E/T | Bypass des Release-Gates oder abgelaufene Ausnahme; A-02 | Beide | nicht eingestuft | Fail-closed Publish-Rechte und Ausnahmeprüfung | SC-05 |
| THR-018 | D | Advisory-Feed/Scanner nicht erreichbar; A-02 | Beide | nicht eingestuft | ERROR statt PASS, keine Publikation | SC-06 |

Owner aller Einträge ist der noch zu benennende Security Owner; der Status sämtlicher Risiken ist `Open / Mitigation proposed`. Bis zur Einstufung durch den Security Owner gilt jedes dieser Risiken als hoch und fällt unter die Release-Sperre für hohe/kritische Restrisiken (SPEC-114).

Ein Framework-Release ersetzt keine SBOM einer kundenseitigen Anwendung oder ihres Containerimages. Offen: SBOM-Schema-Version, Signing-Technik, Vertrauensanker, Policy für Lizenzen und Schwachstellen, Verantwortliche für Ausnahmefreigaben, Repository- und Provenance-Verfahren.

### SPEC-116 — Supply-Chain-Negativtestorakel

Die Tests sind verpflichtende Release-Gates; die Verfahren stehen in SPEC-073 und SPEC-074.

| Test | Manipulation | Erwartetes Ergebnis |
|---|---|---|
| SC-01 | Dependency-Checksum falsch | FAIL, keine Publikation |
| SC-02 | JAR-Digest geändert oder Dependency-Graph unvollständig | FAIL, keine Publikation |
| SC-03 | Nicht akzeptierter Lizenz-/Advisory-Befund | FAIL, keine Publikation |
| SC-04 | Ungültige Attestation/Signatur | FAIL, keine Publikation |
| SC-05 | Ausnahme abgelaufen oder Gate umgangen | FAIL, keine Publikation |
| SC-06 | Scanner/Advisory-Quelle nicht erreichbar | ERROR, keine Publikation |

### SPEC-117 — Keycloak-Integrations-E2E: Szenarien und Harness

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| KC-E2E-001 | Gültiges Access Token, erlaubte Host-Operation | SecurityContext korrekt; genau eine autorisierte Mutation |
| KC-E2E-002 | Ungültige Signatur, Issuer/Audience, Ablauf, ID-Token | 401/403 nach API-Vertrag; keine Mutation/Provisionierung |
| KC-E2E-003 | Berechtigung zuweisen und entziehen | Keycloak-Istzustand stimmt mit genehmigtem Sollzustand überein; Audit vorhanden |
| KC-E2E-004 | Timeout nach Zielwirkung und Replay | Konvergenz ohne doppelte fachliche Wirkung; Command-ID nachweisbar |
| KC-E2E-005 | 403, 429, 5xx, Ausfall und Wiederanlauf | Keine stille Erfolgsmeldung; Retry/Quarantäne und Recovery korrekt |
| KC-E2E-006 | Falsches Realm-Mapping, fremder Mandant, Drift | Fail-closed bzw. Reconciliation; keine Cross-Realm-Wirkung |

Harness: Keycloak läuft als echter isolierter Container mit fixierter Version und deterministischer Realm-/Client-/Rollen-Konfiguration, ohne Produktivcredentials. Embedded nutzt lokale JVM, Datenbank, Outbox und Worker ohne Kubernetes/Kafka/Temporal; Distributed nutzt Services, Datenbank und Broker, der Kubernetes-Deployment-Smoke ist getrennt ausweisbar. Beide Runtimes verwenden dieselben fachlichen Testdaten und Assertions und vergleichen normalisierte Endzustände, Audit, Outbox und externe Wirkung. Polling arbeitet mit Deadline statt festen Sleeps; der Report ist JUnit XML plus strukturiertes JSON mit Runtime, Commit, Artefakt-Digest, geprüfter Keycloak-Version, Digest des Keycloak-Images und Evidence-Referenzen. Ein fehlender Runner, übersprungene Pflichtfälle, fehlende Belege oder eine nicht verfügbare Testumgebung blockieren den Release (Targets: SPEC-098). Offen: ausführbare Fixtures, Testcontainer/Realm-Seed, konkrete API-Kontrakte, Assertion-Schemas, Timeouts, CI-Jobs und Toolversionsmatrix.

### SPEC-118 — Library-First-Verifikation und IAM-Consumer-E2E

Die Library-First-Verifikation prüft: Architektur-Gate ohne BLF→IAM-Abhängigkeit und ohne technische Pflichtadapter in IAM-Kernmodulen; Embedded-E2E, in dem ein Host IAM-Funktionen ohne Netzwerk und ohne IAM-Server nutzt; Distributed-Parität mit identischen fachlichen Orakeln; Release-Gates für IAM-BOM, ABI, SBOM, Consumer-Smoke und Security. Das Framework-E2E (SPEC-083–090) wird um Library-First-IAM-E2E erweitert: eine externe Kotlin- und eine externe Java-Hostanwendung binden veröffentlichte IAM-JARs und das BOM ein, starten ohne IAM-Server und führen Identity-, Access-, Governance- und Provisioning-Anwendungsfälle über In-Process-APIs aus. Die Assertions prüfen Persistenz, Audit, AuthZ, Fehler und Wiederanlauf; ein optionaler Server-/Distributed-Lauf nutzt dieselben Orakel. Ein fehlender Runner gilt als `NOT_IMPLEMENTED`, niemals als bestanden.

### SPEC-119 — Resilienz-, Provisionierungszustands- und Ausführungsgrenzen

1. **Dauerhafte Fehler:** Asynchrone Aufträge werden mit begrenzten Wiederholungen und Backoff verarbeitet; danach gehen sie in einen Dead-Letter-/Quarantäne-Zustand und werden nur manuell wieder aufgenommen.
2. **Kein synchroner Metadata-Aufruf je Schreibzugriff:** Schreibzugriffe lesen den gepinnten Schema-Snapshot lokal (SPEC-027); sie rufen keinen Metadata Service synchron auf.
3. **Provisionierungszustand:** Ein Auftrag durchläuft `PENDING → IN_PROGRESS → VERIFIED`. Ein temporärer Fehler führt von `IN_PROGRESS` nach `RETRYABLE` und nach Ablauf des Backoffs zurück nach `IN_PROGRESS`; ein dauerhafter Fehler (`CONNECTOR_PERMANENT_FAILURE`, SPEC-120) und erschöpfte Wiederholungen führen nach `QUARANTINED`. Der Auftrag trägt persistiert Command-ID, Versuchszahl, Zielreferenz, versioniertes Mapping und den Nachweis des Zielzustands (SPEC-094). Nichtatomare Remote-Wirkung wird durch Istzustandsprüfung und Reconciliation behandelt.
4. **Ausführungsgrenzen deklarativer Regeln:** Regeln führen keinen Kunden-Kotlin, kein SQL, keine Shell, keine Reflection und keinen Netzwerk-I/O aus; die Evaluierung läuft unter dem Budget aus SPEC-043.
5. **Connectoren:** Sie erhalten nur die notwendigen Rechte und Secrets, und eingehende Daten gelten als unvertrauenswürdig und werden validiert.
6. **Telemetrie und Audit:** Fachlicher Audit und OTLP-Telemetrie sind getrennt; Secrets und Token erscheinen weder in Logs noch in Traces noch in Decision Traces (SPEC-029).

### SPEC-120 — Fehlercodes zu den Negative-Kriterien des Lastenhefts

Die Codes ergänzen die Tabelle in §4 für Negative-Kriterien, die eine eindeutige Fehlerkennung verlangen.

| Code | Bezug | Auslöser | Verhalten |
|---|---|---|---|
| `UNSUPPORTED_CONTRACT_VERSION` | [LH-FA-08](lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) | Unbekannte oder nicht unterstützte Vertragsversion | HTTP 400, keine Mutation |
| `PROCESS_DEFINITION_INVALID` | [LH-FA-04](lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | Unbekannter Step-Typ oder nicht erlaubte Aktion (SPEC-121) | Veröffentlichung verweigert, Fehlerpfad der Definition |
| `CONNECTOR_PERMANENT_FAILURE` | [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) | Ungültige Zugangsdaten oder dauerhafter Validierungsfehler des Zielsystems | Auftrag dauerhaft fehlgeschlagen, keine Wiederholung (SPEC-119) |
| `MIGRATION_INCOMPATIBLE` | [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration) | Schemamigration nicht abwärtskompatibel oder Objekte nicht migrierbar | Migration verweigert, kein Zwischenzustand |
| `TOKEN_REJECTED` | [LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung) | Ungültige Signatur, falscher Issuer/Audience, abgelaufenes Token, unzulässiger Algorithmus (SPEC-091) | HTTP 401, keine Mutation, keine Provisionierung |
| `PORT_NOT_CONFIGURED` | [LH-FA-26](lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) | Erforderliche Port-Implementierung fehlt oder Modulversionen sind inkompatibel | Bootstrap-Fehler, kein stiller Remote-Fallback (SPEC-101) |

### SPEC-121 — Geschlossene Mengen und Ergebnisstatus

1. **Positivlisten:** Die erlaubten Step-Typen (SPEC-005), Ausdrucksfunktionen und Regeloperatoren sowie die erlaubten Operationen eines Regelpakets (SPEC-049) sind geschlossene Mengen. Ihre Elemente werden vor der Implementierungsabnahme festgelegt; bis dahin gilt jede nicht ausdrücklich zugelassene Variante als nicht erlaubt.
2. **Ergebnisstatus:** Ein Gate-Resultat trägt genau einen Wert aus `PASS`, `FAIL`, `ERROR`, `BLOCKED`, `SKIPPED`, `UNKNOWN`. `NOT_IMPLEMENTED` bezeichnet ein Gate ohne ausführbare Implementierung und zählt wie `ERROR`. Nur `PASS` ist grün; alles andere blockiert einen Pflichtcheck (SPEC-054, SPEC-088). Die Berichte aus SPEC-055, SPEC-074 und SPEC-089 verwenden diese Menge, soweit ein Wert für ihr Gate anwendbar ist.

### SPEC-122 — Logische Komponenten

Die Komponenten Metadata, Object, Calculation, Process, Provisioning und Policy sind **logische** Komponenten. Embedded betreibt sie im selben Prozess; wie Distributed sie auf Services verteilt, ist nicht festgelegt. Fachliche Autorisierung ist Aufgabe der Policy-Ports (SPEC-092). Das Spektrum der Provisionierungsziele ist offen ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung), [LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-optionales-provisionierungsziel)); Zielsysteme sind Connector-spezifisch.

## 13. Historie

| Datum | Änderung |
|---|---|
| 2026-10-23 | Erster technischer Entwurf auf Originalvorlage |
| 2026-11-20 | [LH-FA-09](lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)–12 und [LH-QA-09](lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur)–11 konkretisiert; Embedded/Distributed Runtime, UnitOfWork, Konformität und Rule Catalog ergänzt |
| 2026-11-20 | [LH-FA-13](lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling)–15 und [LH-QA-12](lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates)–14: Threat Records, Approval, Security Context, Engine Limits und Security-Gates ergänzt |
| 2026-11-20 | SPEC-051 bis SPEC-058: Security-Testverträge, Gate-Stufen, Exit-Codes, Reports, Ausnahmen, Runtime-Matrix und Testorakel |
| 2026-11-20 | [LH-FA-16](lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom)–17, [LH-QA-15](lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)–16 und SPEC-059–066: Maven-Modularisierung, BOM, API-/Release- und Consumer-Gates |
| 2026-11-20 | [LH-FA-18](lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release)–19, [LH-QA-17](lastenheft.md#lh-qa-17--sbom-vollständigkeit-und-rückverfolgbarkeit)–18, SPEC-067–074: SBOM, Scan-/Lizenzpolicy, Provenance und Release-Gates |
| 2026-11-20 | [LH-FA-20](lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)–21, [LH-QA-19](lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)–20, SPEC-075–082: SOLID- und Architektur-Gates, Port-Contracts, ABI und Negativfixtures |
| 2026-11-20 | SPEC-083–090: Framework-E2E, gemeinsame Fixtures, Runtime-Matrix, Fehlerorakel, CI-Stufen und Reports |
| 2026-11-20 | SPEC-091–098: OIDC- und Keycloak-Referenzintegration; SPEC-099–106: Open IAM Library-First |
| 2026-11-21 | SPEC-107–118: Modulmatrix, Publikationsinvarianten, SOLID-Regelmatrix, Threat-Register, Supply-Chain-Orakel und Keycloak-E2E-Szenarien in die Spezifikation übernommen; SPEC-119: Resilienz- und Zustandsfestlegungen |
| 2026-11-21 | SPEC-120–122: Fehlercodes zu den Negative-Kriterien, geschlossene Mengen und Ergebnisstatus, logische Komponenten |
| 2026-11-21 | SPEC-050 und SPEC-059–082 in die Abschnitte der Gates verschoben; Kernmetriken auf das Präfix `blf.` umgestellt |
| 2026-11-21 | SPEC-091, SPEC-093–095: PKCE und Client-Credentials-Policy, Port-Signatur, Idempotenz ohne globale Transaktion, Realm ist nicht Mandant; offene Entscheidungen der Keycloak-Integration |
| 2026-11-21 | SPEC-076, SPEC-082, SPEC-085: Verbot von Vendor-Exportern in Fachmodulen und Services (`ARCH-NEG-08`); E2E-001 prüft Schemaveröffentlichung ohne Deployment |
| 2026-11-21 | SPEC-027, SPEC-066, SPEC-076, SPEC-077, SPEC-082, SPEC-085, SPEC-111: Werkzeuge als Kandidaten geführt, `ARCH-NEG-09` (IAM-Import im Kern), E2E-008 mit fehlendem Snapshot, Beispieldomäne ohne IAM-Bezug, Prüfung von P-06, offener Snapshot-Verteilmechanismus |
| 2026-11-21 | SPEC-081, SPEC-088: Ausnahme-ID im Bericht, Abgrenzung `e2e-conformance` zu `conformance-check`, Kubernetes-Deployment-Smoke unter `e2e-distributed` |
| 2026-11-21 | SPEC-117: Bericht der Keycloak-Integrations-E2E trägt Keycloak-Version und Image-Digest |

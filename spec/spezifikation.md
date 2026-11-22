# Spezifikation — Deploymentunabhängiges Business Logic Framework und IAM/IGA

**Bezug zum Lastenheft:** Diese Spezifikation präzisiert die in `spec/lastenheft.md` formulierten Anforderungen (`LH-*`-IDs). Bei Konflikt gewinnt das Lastenheft — präzisieren ja, erweitern nie.


---

## 1. Algorithmen und Datenflüsse

### LH-FA-01.a — Schema-Publish
1. Entwurf erzeugen und typisieren. 2. Referenzen, Kardinalitäten, Wertebereiche und erlaubte Ausdrucksfunktionen validieren. 3. Abhängigkeitsgraph auf Zyklen prüfen. 4. Migrations-/Kompatibilitätsprüfung ausführen. 5. Unveränderlichen Snapshot mit Versionskennung veröffentlichen. Instanz anlegen: gegen den gepinnten Snapshot validieren (Pflichtattribute, Wertebereiche einschließlich Grenzwerten, Kardinalitäten); bei Verstoß `SCHEMA_VALIDATION_FAILED` mit Attributpfad und ohne Instanz.

### LH-FA-02.a — Objektänderung
Command mit erwarteter Version empfangen; **zuerst** die Berechtigung prüfen (Policy, SPEC-126), **danach** die erwartete Version, dann Schema-Snapshot und synchrone Invarianten; Objekt und Outbox-Eintrag atomar speichern; neue Version zurückgeben. Ein nicht berechtigter Principal erhält `ACCESS_DENIED`, nie `OBJECT_VERSION_CONFLICT`: Der Konflikt würde sonst Zustand eines Objekts offenlegen, das er nicht lesen darf. Bei Versionskonflikt eines berechtigten Principals `OBJECT_VERSION_CONFLICT`.

Relationen: Eine Relationsänderung wird gegen die veröffentlichte Kardinalität und die Existenz des Ziels geprüft und vollständig oder gar nicht gespeichert (`RELATION_INVALID`, SPEC-125). Löschen: Die Prüfungen laufen in dieser Reihenfolge: Berechtigung, erwartete Version (`OBJECT_VERSION_CONFLICT`), eingehende Referenzen. Besteht mindestens eine eingehende Referenz, wird die Löschung mit `OBJECT_REFERENCED` abgelehnt; sonst werden Löschung, Audit-Ereignis und Outbox-Eintrag atomar gespeichert (SPEC-125).

### LH-FA-03.a — Recalculation
Änderungen erzeugen deduplizierbare Aufgaben `(objectId, ruleVersion, causeVersion)` (Embedded: im selben Commit wie die Mutation; Distributed: aus dem Ereignis `ObjectChanged.v1`; SPEC-026); Worker wertet den azyklischen Graph aus; Ergebnisse werden als versionierte Commands zurückgeschrieben. Wiederholung ist idempotent.

### LH-FA-04.a — Prozessausführung
Veröffentlichte Definition referenzieren; Trigger mit eindeutiger Event-ID konsumieren; Instanzzustand persistieren; Retry-/Timeout-Regeln anwenden; externe Effekte über idempotente Activities ausführen. Die Instanz trägt Definition-Version, Status und Korrelations-ID (SPEC-124).

### LH-FA-05.a — Provisionierung
Sollzustand ableiten; Connector-Operation planen; Zielsystem mit stabiler Korrelationskennung aufrufen; Ergebnis, Fehler und Wiederholungen persistieren. Zustände, Übergänge, Wiederholungsgrenze und manuelle Entscheidung über quarantänierte Aufträge: SPEC-119 Nr. 3; Ergebnis-Audit: SPEC-123; Transportabsicherung: SPEC-141 Nr. 3; gemeinsamer Vertrag der Connectoren und Zielfamilien: SPEC-137; Umgang mit einer Abweichung des Zielzustands (Drift): SPEC-182.

### LH-FA-06.a — Autorisierung und Audit
Vor **jedem Lese- und Schreibzugriff** die Policy prüfen; ohne ausdrückliche Berechtigung wird verweigert (Deny-by-default, SPEC-126). Erfolgreiche Mutation und fachliches Audit-Ereignis (SPEC-123) atomar persistieren. Ablehnungen ohne sensitive Payload protokollieren. Audit-Ereignisse sind append-only: Eine Änderung oder Löschung über den Anwendungspfad wird mit `AUDIT_EVENT_IMMUTABLE` abgelehnt, das Ereignis bleibt unverändert, und der Versuch wird selbst als Audit-Ereignis erfasst. Ein Ereignis wird nur durch das Aufbewahrungsverfahren (SPEC-123) entfernt, und nur nach Ablauf seiner Aufbewahrung. Die Entscheidung über quarantänierte Provisionierungsaufträge unterliegt derselben Policy-Prüfung (Deny-by-default, SPEC-119 Nr. 3).

### LH-FA-07.a — Schema-Migration
Änderung klassifizieren (kompatibel/inkompatibel); inkompatible Aktivierung ohne explizite Migrationsstrategie verweigern.

### LH-FA-08.a — API-Versionierung
Schema- und API-Version in Verträgen explizit; inkompatible Änderungen nur mit neuer Vertragsversion.

### LH-FA-09.a — Framework als Embedded Library
1. Host bindet reine Kotlin/JVM-Module und den gewählten Driven-Persistenzadapter ein. 2. Bootstrap verbindet Driving-/Driven-Ports in-process. 3. Host veröffentlicht einen typisierten Schema-/Regel-Snapshot. 4. Host ruft `evaluate`/`validate` ohne Netzwerk auf. 5. Ergebnis und verwendete Snapshot-Version werden zurückgegeben. Keine IAM-spezifischen Imports im generischen Kern.

### LH-FA-10.a — Transaktionaler Monolith
Der Host stellt `UnitOfWork` bereit: Version prüfen, synchron validieren, Objekt-/Relationsänderung, Audit und Outbox in **einem** lokalen Commit persistieren. Recalculation wird als persistenter Auftrag im selben Commit erfasst, erst nach Commit ausgeführt und nach Crash wieder aufgenommen. Ohne Kafka, Temporal oder Kubernetes startbar.

### LH-FA-11.a — Betriebsmodell-Konformität
Ein Test-Fixture definiert Regel-Snapshot, initialen Objektzustand, Commands, erwartete Entscheidungen und kanonischen Endzustand. Der Embedded-Runner und je ein Runner für jedes ausgelieferte Betriebsadapter-Artefakt führen dasselbe Fixture aus. Ein Runner gegen einen Betriebsadapter wartet bis Queue-Leerlauf oder explizitem Timeout (Standard: `TEST_DEADLINE_BUDGET`, SPEC-175); verglichen werden fachliche Werte, Fehlercodes und Regelversionen, nicht technische IDs, Uhrzeiten oder Reihenfolgen unabhängiger Events. Timeout ist ein Testfehler, keine erlaubte Abweichung. Liefert ein Release kein Betriebsadapter-Artefakt aus, entfällt dieser Runner; der Bericht weist `runtimeDelivery[distributed] = NOT_DELIVERED` aus (SPEC-121 Nr. 3).

### LH-FA-12.a — Autoritativer Business Logic Catalog
Entwürfe werden typgeprüft, auf Zyklen und unerlaubte Operationen geprüft, als unveränderliche Paketversion atomar veröffentlicht und für eine Auswertung fixiert. Ein logischer Katalog ist autoritativ; Embedded- und Distributed-Runtimes dürfen denselben Snapshot lokal auswerten. Entscheidungen tragen `rulePackageVersion`, `decisionId` und eine auditierbare Erklärung ohne geheime Attribute. Simulation ist read-only. Externe Business-Services und Connectoren dürfen keine eigene kundenspezifische Entscheidungslogik enthalten.


### LH-FA-13.a — Versioniertes Threat Model und Review-Gate
Jeder DFD-Datenfluss trägt eine ID, Source, Destination, Datenklassifikation und Trust-Boundary-Referenz (`keine`, wenn der Fluss keine Vertrauensgrenze überschreitet). Für jede Bedrohung sind STRIDE-Kategorie, Angriffsweg, Risiko, Owner, Gegenmaßnahme, Testreferenz und Status dokumentiert. Der Review-Gate verlangt eine explizite Security-Impact-Bewertung bei Änderungen an Schnittstellen, Rollen, Rule-Operatoren, Trust Boundaries oder Datenklassifikation. Ein automatischer Check prüft nur formale Vollständigkeit; Risikobewertung erfordert menschliches Review.

### LH-FA-14.a — Sicherer Regelpaket-Lifecycle
Entwurf → statische Validierung → Security-Review → getrennte Freigabe → atomare Veröffentlichung → Laufzeit-Digest-Prüfung → Aktivierung. Freigeber und Ersteller müssen für privilegierte Änderungen verschiedene Principals sein. Die Freigabe wird durch die Signatur der Freigabeidentität über den Digest nachgewiesen und gegen eine konfigurierte Allowlist von Freigeber-Schlüsseln geprüft (SPEC-185, SPEC-041); der Mindestnachweis besteht aus Digest, Signatur der Freigabeidentität und autorisiertem Herkunftskanal. Bei ungültigem Paket fail-closed ohne Fallback auf eine unbestätigte Version.

### LH-FA-15.a — Security Enforcement
Die Host-Anwendung übergibt einen verifizierten Principal-/Service-Kontext; der Use Case prüft Berechtigungen unmittelbar vor Mutation. Eingehende Connector-Daten werden gegen das veröffentlichte Schema geprüft. Replay wird über Command-ID, Objektversion und idempotente Effekte behandelt. Die deklarative Engine nutzt deterministische Operatoren, Limits für Schritte, Laufzeit, Rekursionstiefe und Datenvolumen (SPEC-043) und verbietet I/O, Reflection und Kundencode.

### LH-FA-16.a — Maven-Modul- und Publikationsmodell

Die Maven-Publikation trennt **fachliche Module**, **Runtimes**, **optionale Adapter** und **Testhilfen**. Ein Gradle-Modul ist nicht automatisch ein veröffentlichtes Maven-Artefakt. `blf-bom` ist ein reines Maven-POM (`packaging=pom`) mit `dependencyManagement`-Einträgen für alle und nur die im Release tatsächlich veröffentlichten BLF-Module. Ein Release-Train vergibt dieselbe Framework-Version an alle in diesem Train publizierten BLF-Artefakte. Das BOM verwaltet ausschließlich eigene `groupId`-Koordinaten und ersetzt keine fremden BOMs.

### LH-FA-17.a — Reproduzierbare Publikation und API-Politik

Ein Release-Kandidat erzeugt JARs, POMs, Gradle Module Metadata, Sources-/Javadoc-Artefakte soweit vorgesehen, BOM und Prüfnachweise. Er wird in ein isoliertes Test-Repository veröffentlicht; erst danach prüfen unabhängige Gradle- und Maven-Verbraucher die Auflösung und die Embedded Runtime. Das API-Diff gegen den letzten freigegebenen Release prüft JVM-Binärsignaturen einschließlich Kotlin-spezifischer ABI-Aspekte. Eine inkompatible Änderung erfordert eine dokumentierte Versions-/Migrationsentscheidung. Die Versionierungspolitik und die unterstützten JDK- und Kotlin-Versionen führen SPEC-200 und SPEC-199.

### LH-FA-18.a — SBOM-Release-Vertrag

Pro publiziertem JAR wird aus den **für dieses Artefakt tatsächlich aufgelösten** Abhängigkeiten eine CycloneDX-JSON-SBOM erzeugt; direkte und transitive Komponenten sowie ihre Beziehungen werden soweit vom Build-Tool auflösbar erfasst. Der Build erzeugt ein unveränderliches Release-Manifest mit Artefakt-Koordinaten, Dateinamen, SHA-256, SBOM-Datei, SBOM-SHA-256 und Build-ID. Die aggregierte SBOM deckt die tatsächlich publizierten Komponenten ab und darf optionale, nicht publizierte Adapter nicht als veröffentlichte Artefakte ausgeben. Für `blf-bom` (`packaging=pom`) gilt ein separater Metadaten-/SBOM-Nachweis, kein erfundenes JAR.

### LH-FA-19.a — Schwachstellen-, Lizenz- und Provenance-Vertrag

Ein freigabefähiger Release hat einen versionierten Scan- und Lizenzbericht, eine nachvollziehbare Build-Provenance sowie Signatur-/Digest-Prüfung für veröffentlichte Artefakte und ihre SBOMs. Kritische/hohe Findings werden nach definierter Policy unter Berücksichtigung von Erreichbarkeit, Exploit-Signalen und Kontext bewertet; automatische Scanner sind nicht alleinige Freigabeinstanz. Ausnahmen referenzieren Komponente, Version, Befund, Owner, Begründung, Freigeber und Ablaufdatum. Unbewertete Verstöße und ungültige Provenance blockieren den Release.


### LH-FA-20.a — Architecture Fitness Functions

Ein CI-Runner prüft die gerichtete Gradle-Modulgraphstruktur, verbotene Paketimporte, Adapter-zu-Kern-Abhängigkeitsrichtung, zyklische Abhängigkeiten und die Zentralität der Geschäftslogik. Statische SOLID-Heuristiken (Komplexität, Größe, Interface-Breite) erzeugen reproduzierbare Befunde, ersetzen aber kein Designreview. Die verbindliche Regelmatrix steht in SPEC-111.

### LH-FA-21.a — Gemeinsame Port-Contracts und ABI-Gate

Jeder Port erhält einen Contract mit Vorbedingungen, Nachbedingungen, Fehlercode-Mapping, Idempotenz, Transaktionsgrenzen und Negativfällen. Ein Adapter-Runner führt identische Fixtures gegen die Embedded-Implementierung und gegen jede ausgelieferte Betriebsadapter-Implementierung aus, soweit der Port im jeweiligen Betriebsmodell existiert. Ein ABI-Diff vergleicht öffentliche Maven-APIs mit dem letzten freigegebenen Release; Breaking Changes benötigen eine dokumentierte Versionierungsentscheidung. Technische Unterschiede bei Retry, Netzwerk und Queue sind zulässig, nicht jedoch fachliche Ergebnisabweichungen.


## 2. Datenstrukturen und Schemas

### SPEC-001 — Objektinstanz
`ObjectInstance { id: UUID, typeId: String, schemaVersion: String, version: Long, properties: Map<String, TypedValue> }`; Beziehungen werden gesondert mit eigener Identität und Kardinalitätsvalidierung modelliert.

### SPEC-002 — Schema-Snapshot
`SchemaSnapshot { typeId, version, propertyDefinitions, relationDefinitions, validationRules, calculatedRules }`; `propertyDefinitions` tragen Datentyp, Pflichtkennzeichen und Wertebereich (Grenzwerte eingeschlossen). Der Inhalt eines veröffentlichten Snapshots ist unveränderlich. Der Lifecycle-Status (SPEC-008) ist **nicht** Teil des Snapshots, sondern ein getrennter Eintrag `SnapshotLifecycle { typeId, version, status }`, der nur vorwärts fortgeschrieben wird; ein `RETIRED`-Snapshot bleibt reproduzierbar referenzierbar.

### SPEC-003 — Domain Event
`DomainEvent { eventId, aggregateId, aggregateVersion, type, schemaVersion, occurredAt, correlationId, payloadRef }`.

### SPEC-004 — Recalculation Job
`RecalculationJob { jobId, objectId, ruleVersion, causeVersion, status, attempts, nextRunAt, leaseVersion, leaseUntil }`. `status` ist eine geschlossene Menge (SPEC-121 Nr. 1): `PENDING`, `IN_PROGRESS`, `COMPLETED`, `QUARANTINED`. Übergänge: `PENDING → IN_PROGRESS` (ein Worker übernimmt den fälligen Auftrag mit einer Lease, `leaseVersion` steigt), `IN_PROGRESS → COMPLETED`, `IN_PROGRESS → PENDING` (Fehler: `attempts` steigt, `nextRunAt` folgt dem Backoff; oder die Lease ist nach einem Worker-Absturz abgelaufen, und der Auftrag wird erneut zugestellt), `PENDING → QUARANTINED` bzw. `IN_PROGRESS → QUARANTINED` bei Erreichen von `MAX_RECALC_ATTEMPTS` (SPEC-007) mit `RECALCULATION_ATTEMPTS_EXHAUSTED`, und `QUARANTINED → PENDING` nur durch eine autorisierte, auditierte Wiederaufnahme (Command `ResumeRecalculationJob`, Policy nach SPEC-126, Audit-Ereignis `RECALCULATION_DECISION` mit `RESUMED` bzw. bei fehlender Berechtigung `REJECTED`; der Versuchszähler wird zurückgesetzt). Lease, Backoff und Fencing: SPEC-213.

### SPEC-005 — Prozessdefinition
`ProcessDefinition { id, version, trigger, steps, retryPolicy, timeoutPolicy }` mit geschlossener Menge erlaubter Step-Typen (SPEC-186); fehlen `retryPolicy` oder `timeoutPolicy`, gelten die Defaults nach SPEC-214.

### SPEC-025 — Framework API und Runtime
`BusinessLogicRuntime { validate(ValidationRequest): ValidationResult, evaluate(EvaluationRequest): EvaluationResult, analyzeDependencies(DependencyRequest): DependencyGraph }`. Eingaben tragen `rulePackageVersion`, `schemaVersion` und `correlationId`; keine Transport- oder IAM-spezifischen Typen im API-Modul.

### SPEC-026 — UnitOfWork und Outbox
`UnitOfWork.execute(command, expectedVersion, operation)` führt Policy-Prüfung (SPEC-126), Versionsprüfung, Schema-/Regelprüfung und Objekt-/Relationsmutation, fachlichen Audit, Outbox-Append und die Anlage der Recalculation-Aufträge (SPEC-004) atomar aus. Die Anlage der Aufträge geschieht in der Embedded Runtime im selben Commit; in der Distributed Runtime legt der Calculation-Consumer sie aus dem Ereignis `ObjectChanged.v1` an und dedupliziert über `(objectId, ruleVersion, causeVersion)`. Adapter müssen Rollback aller Teile garantieren; `OutboxPublisher` versendet erst nach Commit und darf Duplikate erzeugen. Ein fehlgeschlagener Commit erzeugt keinen bestätigten Event.

### SPEC-027 — Regelpaket
`RulePackage { packageId, version, schemaRefs, rules, dependencyGraph, digest }`; der Lifecycle-Status ist ein getrennter, nur vorwärts fortgeschriebener Eintrag `RulePackageLifecycle { packageId, version, status }` mit `status = DRAFT | PUBLISHED | RETIRED` (SPEC-008). Ab `PUBLISHED` ist der Inhalt unveränderlich; der `digest` bezieht sich ausschließlich auf den Inhalt, nicht auf den Status. Auswertung pinnt genau eine veröffentlichte Version; bei fehlendem Snapshot wird vor fachlicher Mutation mit `RULE_SNAPSHOT_UNAVAILABLE` abgebrochen.

### SPEC-028 — Konformitätsfixture
`ConformanceFixture { fixtureId, rulePackageDigest, initialState, commands, expectedDecisions, expectedCanonicalState, timeout }`; ohne Angabe gilt `TEST_DEADLINE_BUDGET` (SPEC-175) als `timeout`. Kanonisierung entfernt ausschließlich dokumentierte technische Metadaten; fachliche IDs und Werte bleiben erhalten. Gleichheit wird erst nach nachgewiesener Abarbeitung aller abhängigen Aufträge geprüft.

### SPEC-029 — Decision Trace
`DecisionTrace { decisionId, rulePackageVersion, inputObjectVersion, matchedRuleIds, effects, correlationId }`; für Simulation `persisted=false`. Telemetrie (Logs, Spans, Metriken) und Debug-Ausgabe tragen keine Attributwerte, sondern nur Kennungen (Objekt-, Typ-, Attribut- und Regelkennungen); Werte erscheinen nur im autorisierten Lesepfad (SPEC-126); fachlicher Audit verwendet ein getrenntes Berechtigungskonzept.

### SPEC-039 — Threat Record
`ThreatRecord { threatId, dfdFlowIds, boundaryIds, strideCategory, assetIds, attackScenario, likelihood, impact, inherentRisk, residualRisk, owner, controls, testIds, status, reviewDate }`. Pflichtfelder dürfen nicht fehlen; Risikoakzeptanz benötigt genehmigenden Principal, Begründung und Ablaufdatum. `inherentRisk` ist das Risiko ohne Gegenmaßnahme; `residualRisk` ist gleich `inherentRisk`, solange die Gegenmaßnahme nicht implementiert ist oder der Negativtest des Eintrags für den Commit keinen `PASS`-Report hat (SPEC-055), und darf danach vom Security Owner herabgesetzt werden. `status` ist `OPEN`, `MITIGATED` (Gegenmaßnahme implementiert, Negativtest bestanden) oder `ACCEPTED` (Risikoakzeptanz nach SPEC-056).

### SPEC-040 — Security Impact Record
`SecurityImpact { changeId, changedFlows, changedBoundaries, changedPermissions, modelUpdateRequired, rationale, reviewer, reviewedAt }`. Ohne Review kein Freigabestatus.

### SPEC-041 — Regelpaket-Freigabenachweis
`PackageApproval { packageId, version, digest, authorPrincipal, approverPrincipal, approverKeyId, approvalSignature, approvedAt, approvalPolicyVersion }`. Die Signatur `approvalSignature` deckt das kanonische Tupel `(packageId, version, digest, authorPrincipal, approverPrincipal, approvedAt, approvalPolicyVersion)`. Bei privilegierten Änderungen `authorPrincipal != approverPrincipal`; die Prüfung läuft über die signierten Felder, und `approverPrincipal` muss dem Principal entsprechen, den die Allowlist dem Schlüssel `approverKeyId` zuordnet. Vor Aktivierung werden der Digest und die Signatur gegen die Allowlist der Freigeber-Schlüssel geprüft (SPEC-185). Die Aktivierung einer Paketversion, die älter ist als die aktive Version desselben `packageId`, verlangt eine neue Freigabe mit aktuellem `approvedAt` (Downgrade-Regel), sonst `RULE_PACKAGE_NOT_APPROVED`. Ist die Signatur ungültig oder gehört `approverKeyId` nicht zur Allowlist, wird das Paket mit `RULE_PACKAGE_INTEGRITY_FAILED` abgewiesen (SPEC-044); ist die Freigabe nicht von einem zweiten Principal erteilt, mit `RULE_PACKAGE_NOT_APPROVED` (SPEC-045).

### SPEC-042 — Security Context
`SecurityContext { principalId, principalType, issuer, tenantScope?, permissions, authenticatedAt, correlationId }`. Das ist die einzige Definition des Sicherheitskontexts (SPEC-092 verweist darauf). `issuer` ist der Aussteller des Principals; `issuer` und `principalId` identifizieren den externen Principal gemeinsam. `permissions` sind die normalisierten Berechtigungen (SPEC-092). Grundmodell ist die Single-Tenant-Installation: Eine Installation gehört genau einem Mandanten, und Mandanten werden durch getrennte Installationen mit eigener Persistenz getrennt. `tenantScope` präzisiert die Installationsgrenze: Ist für die Installation ein Mandant konfiguriert, muss der Kontext einen `tenantScope` tragen, der diesem Mandanten entspricht; fehlt er oder weicht er ab, lautet die Entscheidung `ACCESS_DENIED` (fail-closed). Ohne konfigurierten Mandanten wird `tenantScope` nicht ausgewertet. Er wird nicht aus Hostnamen oder Tokenclaims abgeleitet (SPEC-095). Der Kontext muss von einem vertrauenswürdigen Driving Adapter verifiziert sein; vom Client gelieferte Identitätsclaims gelten nicht ungeprüft.

### SPEC-043 — Engine Limits
`EvaluationBudget { maxSteps, maxDepth, maxDuration, maxInputBytes, maxValueBytes }`. Die fünf Grenzen bilden die Limits für Auswertungsschritte, Rekursionstiefe, Laufzeit und Datenvolumen ab ([LH-QA-14](lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler)). `maxInputBytes` begrenzt das Datenvolumen der Eingabe, `maxValueBytes` die Größe jedes Zwischen- und Ausgabewerts (Text in UTF-8-Bytes, Sammlung als Summe der Elementgrößen); ein Limit für den Speicherverbrauch der JVM ist nicht zugesagt, die Wertgrenze verhindert aber, dass wenige Schritte einen Wert exponentiell wachsen lassen. Deterministisch sind `maxSteps`, `maxDepth`, `maxInputBytes` und `maxValueBytes`: Gleiche Eingabe und Regelversion liefern in jeder Runtime dasselbe Ergebnis; nur sie sind Teil des Paritätsvergleichs, und die Konformitäts- und Sicherheitsfixtures (SEC-05, E2E) verwenden nur sie. `maxDuration` ist ein Schutz des Hosts mit eigener Fehlerklasse `EVALUATION_TIMEOUT` (SPEC-120); der Abbruch ist nicht Teil des Paritätsvergleichs, erfolgt aber ebenso ohne partielle Mutation. Den Standardwert von `maxDepth` führt allein SPEC-006. Bei Überschreitung einer deterministischen Grenze bricht die Engine mit `EVALUATION_BUDGET_EXCEEDED` (SPEC-047) ab; keine partielle Mutation. Die Standardwerte führen SPEC-006 (`maxDepth`, Rekursionstiefe), SPEC-172 (`maxSteps`), SPEC-173 (`maxDuration`), SPEC-174 (`maxInputBytes`) und SPEC-208 (`maxValueBytes`); ihre Bestätigung regelt SPEC-127.

### SPEC-123 — Audit-Ereignis
`AuditEvent { auditId, actor { issuer, principalId }, action, objectRef { kind, typeId?, id, version? }, occurredAt, correlationId, outcome, reasonCode?, decisionId?, rulePackageVersion?, previousHash, eventHash }`. `action` benennt die fachliche Aktion (etwa Anlegen, Ändern, Löschen, Regelpaket-Freigabe, `PROVISIONING_RESULT`, `PROVISIONING_DECISION`, `MAPPING_CHANGE`, `DRIFT_DETECTED`, `DRIFT_REPORTED`, `AUDIT_RETENTION`, `RECALCULATION_DECISION`, `ALLOWLIST_CHANGE`). `objectRef` benennt, worauf sich die Aktion bezieht: `kind = OBJECT` für Objekte und Relationen (`typeId`, `id`, `version`), `PROVISIONING_ORDER` für einen Provisionierungsauftrag (`id` = Auftragskennung), `MAPPING` für eine Abbildungsdefinition (`id`, `version`), `RETENTION_RUN` für einen Lauf des Aufbewahrungsverfahrens, `RECALCULATION_JOB` für einen Recalculation-Auftrag und `ALLOWLIST` für die Allowlist der Freigeber-Schlüssel (SPEC-185); Aktionen ohne fachliches Objekt tragen so ebenfalls einen Objektbezug. `outcome` ist ein Wert der geschlossenen Menge `EXECUTED`, `REJECTED`, `VERIFIED`, `PERMANENT_FAILURE`, `QUARANTINED`, `RESUMED`, `DISCARDED`; er kennzeichnet, ob die Aktion ausgeführt oder abgelehnt wurde, bzw. bei Provisionierungsaufträgen deren Ergebnis. Abgelehnte Aktionen werden als Audit-Ereignis erfasst, wo das Lastenheft es verlangt (Versuch gegen ein bestehendes Audit-Ereignis, manipuliertes Regelpaket, nicht berechtigte Entscheidung über einen quarantänierten Auftrag); übrige Ablehnungen protokolliert das Log ohne sensitive Payload (SPEC-128). Ein Audit-Ereignis trägt nur Kennungen und keine Klartext-Personendaten, keine Attributwerte, keine Zielantworttexte und keine Secrets.

**Ergebnis-Audit der Provisionierung.** Jeder Ausgang eines Auftrags erzeugt atomar mit der Zustandsänderung genau ein Ereignis `PROVISIONING_RESULT`: `VERIFIED` (erfolgreich); `PERMANENT_FAILURE` (dauerhafter Fehler mit `lastErrorCode` und `reasonCode`; der Auftrag steht in `QUARANTINED`); `QUARANTINED` (erschöpfte Wiederholungen oder nicht aufklärbarer Zielzustand, `reasonCode` `RETRIES_EXHAUSTED`, `VERIFICATION_MISMATCH` bzw. `MATCH_AMBIGUOUS`). Die manuelle Entscheidung über einen quarantänierten Auftrag erzeugt `PROVISIONING_DECISION` mit `RESUMED` oder `DISCARDED`; eine nicht berechtigte Entscheidung erzeugt dasselbe Ereignis mit `REJECTED` und lässt den Auftrag unverändert (SPEC-119 Nr. 3). Eine Änderung einer Abbildungsdefinition erzeugt `MAPPING_CHANGE` (SPEC-137 Nr. 4). Eine festgestellte Drift erzeugt je nach Drift-Policy (SPEC-182) `DRIFT_DETECTED` (verwaltetes Zielobjekt; `outcome` `EXECUTED`, `objectRef` der neue Auftrag als `PROVISIONING_ORDER`) bzw. `DRIFT_REPORTED` (Zielobjekte außerhalb der Abbildung; `outcome` `EXECUTED`, `objectRef` die abgeglichene Abbildung als `MAPPING`, Anzahl der gemeldeten Zielobjekte, keine Attributwerte).

**Append-only und Aufbewahrung.** Audit-Ereignisse sind append-only: Der Audit-Port bietet nur `append`; eine Änderung oder Löschung über den Anwendungspfad wird mit `AUDIT_EVENT_IMMUTABLE` (SPEC-120) abgelehnt, das Ereignis bleibt unverändert, und der Versuch wird selbst als Ereignis erfasst. Das Aufbewahrungsverfahren ist der einzige Pfad, der Ereignisse entfernt: Es überführt Ereignisse nach `AUDIT_ONLINE_RETENTION` (SPEC-191) unverändert ins Archiv, entfernt ausschließlich Ereignisse, deren Aufbewahrung im Archiv nach `AUDIT_ARCHIVE_RETENTION` (SPEC-192) abgelaufen ist, lässt alle übrigen unverändert und erfasst jeden Lauf als Ereignis `AUDIT_RETENTION` (Zeitpunkt, Anzahl und Zeitbereich der überführten und der entfernten Ereignisse, Hash des letzten entfernten Ereignisses, keine Inhalte) und erzeugt den Prüfpunkt der Kette (Manipulationserkennung). Jede andere Entfernung wird mit `AUDIT_EVENT_IMMUTABLE` abgelehnt, auch für ein Ereignis mit abgelaufener Aufbewahrung.

**Manipulationserkennung.** Je Installation gibt es genau eine Kette mit eigener Kettenwurzel (`previousHash` des ersten Ereignisses ist der Hash der Installationskennung). Jedes Ereignis trägt den Hash seines Vorgängers (`previousHash`) und einen eigenen Hash über seinen kanonischen Inhalt und `previousHash` (`eventHash`). Ereignis und Kettenglied werden in derselben Transaktion wie die Mutation geschrieben; das Anfügen ist der letzte Schritt der Transaktion, in dem der Kettenkopf der Installation gesperrt wird, und die Reihenfolge der Kette ist die Reihenfolge der Commits. Ein Prüfpunkt `AuditCheckpoint { installationId, sequence, headHash, anchorHash, signedAt, keyId, signature }` signiert den Kettenkopf (`headHash`) und den Anker (`anchorHash`: Hash des letzten entfernten Ereignisses, ohne Entfernung die Kettenwurzel). Prüfpunkte entstehen im Abstand `AUDIT_CHAIN_SIGNING_INTERVAL` (SPEC-193) und bei jedem Lauf des Aufbewahrungsverfahrens. Die Signatur folgt dem Laufzeit-Signaturverfahren `AUDIT_CHAIN_SIGNATURE` (SPEC-207): Der private Schlüssel liegt beim Host und nicht im Audit-Speicher, die Prüfung läuft offline gegen den im Host konfigurierten öffentlichen Schlüssel, und die Prüfpunkte liegen getrennt vom Audit-Speicher; das Release-Verfahren (SPEC-168) ist nicht beteiligt. Die Prüfung der Kette verifiziert die Hashes ab dem Anker des jüngsten Prüfpunkts, den Kettenkopf gegen jeden Prüfpunkt und die Signaturen; eine nachträgliche Änderung, Entfernung oder Einfügung bricht die Kette oder widerspricht einem Prüfpunkt und wird gemeldet. Das Aufbewahrungsverfahren entfernt nur einen zusammenhängenden Anfang der Kette und erzeugt dabei in derselben Transaktion einen Prüfpunkt, dessen Anker der Hash des letzten entfernten Ereignisses ist; die verbleibenden Ereignisse bleiben prüfbar, jede andere Entfernung hat keinen solchen Prüfpunkt und wird erkannt. Restrisiko: Ereignisse nach dem jüngsten Prüfpunkt sind gegen einen Angreifer mit Schreibzugriff auf den Speicher nicht geschützt (Neuberechnung oder Abschneiden des Kettenendes bleibt bis zum nächsten Prüfpunkt unerkannt); es ist in THR-003 ausgewiesen. Die Serialisierung der Appends je Installation geht in die Leistungsmessung ein (SPEC-203 Nr. 1 und Nr. 2).

### SPEC-124 — Prozessinstanz
`ProcessInstance { instanceId, definitionId, definitionVersion, triggerEventId, status, correlationId, currentStep }`. `status` ist eine geschlossene Menge (SPEC-121 Nr. 1): `RUNNING`, `COMPLETED`, `FAILED`; zulässig sind nur `RUNNING → COMPLETED` und `RUNNING → FAILED`, beide Endzustände sind terminal. Wiederholungen und Timeouts nach Retry-/Timeout-Policy (SPEC-005) laufen innerhalb von `RUNNING`; erschöpfte Policy oder Timeout führt nach `FAILED`. Je `(definitionId, triggerEventId)` entsteht genau eine Instanz; ein doppelt zugestelltes Ereignis legt keine zweite an. Nach einem Absturz wird die Instanz aus `currentStep` und dem persistierten Zustand fortgesetzt. Eine Erweiterung der Statusmenge erfordert eine Änderung dieser Spezifikation.

### SPEC-125 — Relationen und Löschen
`RelationInstance { relationId, relationTypeId, sourceId, targetId, version }` mit eigener Identität. Eine Relation wird nur gespeichert, wenn die Kardinalität der veröffentlichten `relationDefinitions` eingehalten ist und das Ziel existiert; sonst wird die Änderung vollständig mit `RELATION_INVALID` abgelehnt, und weder Relation noch Outbox-Ereignis entstehen. Löschen folgt Restrict: `delete(objectId, expectedVersion)` wird mit `OBJECT_REFERENCED` abgelehnt, solange mindestens eine eingehende Referenz besteht; ein kaskadierendes Löschen gibt es nicht. Andernfalls ist das Objekt nach der Löschung nicht mehr lesbar, und Audit-Ereignis (SPEC-123) und Outbox-Eintrag werden atomar mit der Löschung gespeichert. Das Löschen ist ein Command; die Prüfreihenfolge ist Berechtigung (SPEC-126), erwartete Version, eingehende Referenzen. Das Löschen personenbezogener Daten ist das Löschen des Objekts nach dieser Regel; es entfernt das Objekt einschließlich seiner Versionshistorie und die Attributwerte in wartenden Outbox-Ereignissen und Aufträgen, und ein Payload-Scanner mit synthetischen Personendaten findet danach keinen Treffer in Objektspeicher, Versionshistorie, Outbox und Aufträgen; Audit-Ereignisse tragen nur Kennungen (SPEC-123, [LH-RB-12](lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)).

### SPEC-126 — Zugriffsentscheidung und geschützte Attribute
Jeder Zugriff, lesend wie schreibend, auf Objekte und Attribute wird vom Policy-Port entschieden; ohne ausdrückliche Berechtigung lautet die Entscheidung `DENY` (Deny-by-default, auch wenn für ein Objekt keine Policy-Festlegung besteht). Bei Schreib-Commands wird die Berechtigung vor der Versionsprüfung entschieden. Für ein geschütztes Attribut, das ein Akteur nicht lesen darf, legt die Policy ausdrücklich fest: `HIDE` (das Attribut fehlt in der Antwort, die übrigen werden geliefert) oder `DENY` (der Abruf wird mit `ACCESS_DENIED` verweigert), nie beides; geschützte Werte erscheinen weder in Antworten noch in Event-Payloads oder Fehlermeldungen. Fehlt die ausdrückliche Festlegung, gilt beim Lesen `HIDE` und beim Schreiben `DENY` (`ACCESS_DENIED`).

**Existenzaussagen.** Die Berechtigung wird vor jeder Aussage über Existenz oder Zustand eines Objekts geprüft: Für eine Kennung, die nicht vorhanden ist, entscheidet die Policy auf Typebene; ohne Leseberechtigung für den Typ lautet die Antwort `ACCESS_DENIED`, sonst `OBJECT_NOT_FOUND`. Ein Objekt, das der Principal nicht lesen darf, wird nie mit einem anderen Code als `ACCESS_DENIED` beantwortet. `RELATION_INVALID` (Ziel existiert nicht) und `OBJECT_REFERENCED` nennen keine Kennung und keine Existenz eines Objekts, das der Principal nicht lesen darf: Ein nicht vorhandenes und ein nicht lesbares Ziel sind in `RELATION_INVALID` nicht unterscheidbar, und `OBJECT_REFERENCED` nennt nur die Kennungen lesbarer Referenzierer.

## 3. Defaults und Konstanten

| ID | Konstante | Default | Zweck |
|---|---|---|---|
| `SPEC-006` | `MAX_EXPRESSION_DEPTH` | 32 | Ressourcenbegrenzung; einzige Stelle des Standardwerts für `maxDepth` (SPEC-043); Überschreitung: `EVALUATION_BUDGET_EXCEEDED` (SPEC-047) |
| `SPEC-007` | `MAX_RECALC_ATTEMPTS` | 8 | Begrenzte Wiederholungen; nach Erschöpfung geht der Auftrag in Quarantäne mit `RECALCULATION_ATTEMPTS_EXHAUSTED` (SPEC-120, SPEC-119 Nr. 1) |
| `SPEC-008` | `SCHEMA_STATUS` | `DRAFT/PUBLISHED/RETIRED` | Lifecycle-Status (SPEC-002, SPEC-027); Übergänge nur vorwärts `DRAFT → PUBLISHED → RETIRED` |
| `SPEC-157` | `JWKS_REFRESH_INTERVAL` | 3600 s | Regelmäßiger Abruf der Signaturschlüssel des Issuers (SPEC-091 Nr. 3) |
| `SPEC-158` | `JWKS_CACHE_TTL` | 86400 s | Höchstalter geladener Signaturschlüssel; danach gelten sie nicht mehr, auch wenn der Endpunkt nicht erreichbar ist (SPEC-091 Nr. 3) |
| `SPEC-159` | `JWKS_UNKNOWN_KID_MIN_INTERVAL` | 60 s | Mindestabstand zwischen zwei Abrufen, die ein unbekanntes `kid` auslöst (SPEC-091 Nr. 3) |
| `SPEC-160` | `TARGET_READ_PAGE_SIZE` | 100 | Seitengröße beim Lesen aus einem Zielsystem (SPEC-140) |
| `SPEC-161` | `TARGET_VISIBILITY_WINDOW` | 300 s | Zeitraum, in dem der Istzustand bei verzögert sichtbaren Änderungen erneut gelesen wird (SPEC-138 Nr. 5) |
| `SPEC-162` | `TARGET_CONNECT_TIMEOUT` | 5 s | Timeout-Budget für den Verbindungsaufbau zum Zielsystem (SPEC-094) |
| `SPEC-163` | `TARGET_REQUEST_TIMEOUT` | 30 s | Timeout-Budget je Aufruf an das Zielsystem (SPEC-094) |
| `SPEC-164` | `ORDER_LEASE_DURATION` | 300 s | Dauer, für die ein Worker einen Provisionierungsauftrag hält; der Worker verlängert sie während der Bearbeitung; Fencing nach SPEC-119 Nr. 3 |
| `SPEC-165` | `PROVISIONING_MAX_ATTEMPTS` | 8 | Höchstzahl der Versuche eines Provisionierungsauftrags; nach Erschöpfung `QUARANTINED` mit `RETRIES_EXHAUSTED` (SPEC-119 Nr. 3) |
| `SPEC-166` | `PROVISIONING_BACKOFF` | Anfangswartezeit 2 s, Faktor 2, Höchstwartezeit 300 s, Jitter ±20 % auf das Backoff | Exponentielles Backoff mit Jitter zwischen den Wiederholungen; nennt das Ziel ein `Retry-After` r, gilt die Wartezeit min(max(Backoff, r), Höchstwartezeit): ein r über der Höchstwartezeit ergibt genau die Höchstwartezeit, auf r wird kein Jitter angewandt (SPEC-119 Nr. 3) |
| `SPEC-213` | `JOB_RETRY_POLICY` | Lease 300 s; Backoff wie `PROVISIONING_BACKOFF` (SPEC-166); Höchstversuche `MAX_RECALC_ATTEMPTS` (SPEC-007); Zustandsübergänge und Ergebnisse eines Auftrags nur per Compare-and-Set auf die `leaseVersion` des übernehmenden Workers | Wiederholung, Lease und Fencing der Recalculation-Aufträge (SPEC-004); ein Worker, dessen Schreibversuch am Compare-and-Set scheitert, verwirft sein Ergebnis |
| `SPEC-214` | `PROCESS_RETRY_DEFAULTS` | Je Step höchstens 8 Versuche (wie `MAX_RECALC_ATTEMPTS`), Backoff wie SPEC-166, Timeout je Step 300 s; `WAIT_FOR_EVENT` und `WAIT_FOR_TIMER` tragen ihre Frist in der Definition | Defaults von `retryPolicy` und `timeoutPolicy` einer Prozessdefinition, die keine eigenen Werte nennt (SPEC-005, SPEC-124); erschöpfte Policy oder Timeout führt nach `FAILED` |
| `SPEC-210` | `PROVISIONING_MAX_READ_RETRIES` | 8 | Höchstzahl lesender Wiederholungen eines Auftrags (Fehler vor dem ersten schreibenden Aufruf, nicht lesbarer Istzustand), unabhängig vom Versuchszähler; nach Erschöpfung `QUARANTINED` mit `RETRIES_EXHAUSTED`; das erneute Lesen bei verzögerter Sichtbarkeit zählt nicht dazu, es begrenzt `TARGET_VISIBILITY_WINDOW` (SPEC-119 Nr. 3, SPEC-138 Nr. 5) |
| `SPEC-167` | `ADVISORY_MAX_AGE` | 72 h | Höchstalter des Advisory- und Lizenz-Snapshots im Supply-Chain-Gate (SPEC-073) |
| `SPEC-168` | `SIGNING_TECHNIQUE` | Sigstore (cosign) mit in-toto-Attestation | Signatur- und Attestationsverfahren für Release-Artefakte und SBOMs (SPEC-072); Laufzeitsignaturen des Hosts folgen SPEC-185 und SPEC-207 |
| `SPEC-169` | `SBOM_SCHEMA_VERSION` | CycloneDX 1.6 | Gepinnte Schema-Version der SBOM (SPEC-068) |
| `SPEC-170` | `KEYCLOAK_SUPPORTED_VERSIONS` | Genau eine Hauptversion: die jüngste, für die der Hersteller Sicherheitskorrekturen bereitstellt (Quelle: die Support-Seite des Herstellers, im Bericht genannt), zum Zeitpunkt der Aufnahme in die Harness-Konfiguration; Image per Digest in der Harness-Konfiguration gepinnt; Digest und Hauptversion ändern sich nur durch eine reviewte Änderung der Harness-Konfiguration | Unterstützte Keycloak-Version und Testinstanz der Integrations-E2E (SPEC-117, SPEC-133); jede weitere unterstützte Version braucht eigene E2E-Läufe mit eigenem Digest |
| `SPEC-171` | `TOKEN_CLOCK_SKEW` | 60 s | Zulässige Uhrzeitabweichung bei der Prüfung von `exp` und `nbf` eines Access Tokens (SPEC-091); ein Token gilt von `nbf` − 60 s bis `exp` + 60 s, außerhalb wird es mit `TOKEN_REJECTED` abgewiesen |
| `SPEC-172` | `ENGINE_MAX_STEPS` | 100000 | `maxSteps` (SPEC-043): Auswertungsschritte je Auswertung; ein Schritt ist die Auswertung eines Ausdrucksknotens, und eine Funktion über eine Sammlung (`size`, `isEmpty`, `containsItem`, `distinct`) zählt zusätzlich einen Schritt je verarbeitetem Element |
| `SPEC-173` | `ENGINE_MAX_DURATION` | 1000 ms | `maxDuration` (SPEC-043): Laufzeit je Auswertung, gemessen mit der monotonen Uhr; Schutz des Hosts ohne Paritätsanspruch, Abbruch mit `EVALUATION_TIMEOUT`; die Auswertung ist rein rechnerisch ohne I/O, ein Ausreißer wird abgebrochen, bevor er den Aufrufer blockiert |
| `SPEC-174` | `ENGINE_MAX_INPUT_BYTES` | 1048576 (1 MiB) | `maxInputBytes` (SPEC-043): Datenvolumen der Eingabe einer Auswertung |
| `SPEC-208` | `ENGINE_MAX_VALUE_BYTES` | 1048576 (1 MiB) | `maxValueBytes` (SPEC-043): Größe jedes Zwischen- und Ausgabewerts einer Auswertung; Überschreitung: `EVALUATION_BUDGET_EXCEEDED` (SPEC-047) |
| `SPEC-175` | `TEST_DEADLINE_BUDGET` | 60 s | Deadline je asynchronem Wartepunkt eines Tests der Klasse „synchron“ (Konformität, E2E, Security) mit monotoner Uhr; die Klassen „verzögert sichtbar oder mit Retry“ und „Start und Bereitschaft“ führen SPEC-209 und SPEC-177; Standard für `timeout` (SPEC-028) und `timeoutMs` (SPEC-083) ist der Wert der Klasse des Szenarios; Überschreitung ist im Konformitätslauf `CONFORMANCE_TIMEOUT` (Status `FAIL`, Exit 1), in E2E- und Security-Läufen `ERROR` (Exit 2; SPEC-031, SPEC-087), nie `PASS` |
| `SPEC-176` | `TEST_POLL_BACKOFF` | Anfangswartezeit 50 ms, Faktor 2, Höchstwartezeit 1 s | Backoff des Zustands-Pollings der Testläufer, statt fester Wartezeiten (SPEC-087) |
| `SPEC-177` | `TEST_DEADLINE_BUDGET_DEPLOYMENT` | 300 s | Deadline für Start und Bereitschaft von Testinstanzen und Kubernetes-Deployment-Smoke (SPEC-088, SPEC-155 Nr. 3) |
| `SPEC-209` | `TEST_DEADLINE_BUDGET_DELAYED` | 600 s | Deadline je asynchronem Wartepunkt der Klasse „verzögert sichtbar oder mit Retry“: Szenarien, deren Orakel ein Backoff, die verzögerte Sichtbarkeit oder die Erschöpfung der Versuche voraussetzt (KC-E2E-005, SCIM-E2E-003, CLOUD-E2E-003, CLOUD-E2E-004, CLOUD-E2E-012, PROV-E2E-001, PROV-E2E-004); mit den Defaults summieren sich die Wartezeiten bis zur Quarantäne auf 254 s (mit Jitter höchstens rund 305 s), das Sichtbarkeitsfenster beträgt 300 s (SPEC-161, SPEC-166); Überschreitung ist `ERROR`, nie `PASS` |
| `SPEC-178` | `MAX_CYCLOMATIC_COMPLEXITY` | 15 je Funktion | Anfangswert der Toolkonfiguration von `solid-check` (SPEC-077): zyklomatische Komplexität einer Funktion |
| `SPEC-179` | `MAX_LINES_PER_FUNCTION` | 60 | Anfangswert der Toolkonfiguration von `solid-check` (SPEC-077): Zeilen einer Funktion |
| `SPEC-180` | `MAX_LINES_PER_CLASS` | 600 | Anfangswert der Toolkonfiguration von `solid-check` (SPEC-077): Zeilen einer Klasse |
| `SPEC-181` | `MAX_FUNCTIONS_PER_INTERFACE` | 11 | Anfangswert der Toolkonfiguration von `solid-check` (SPEC-077): öffentliche Funktionen eines Interface als Indikator der Interface-Breite (`SOLID-ISP-01`, SPEC-111) |
| `SPEC-182` | `DRIFT_POLICY` | `RECONCILE_MANAGED` | Umgang mit einer Abweichung des Zielzustands vom Sollzustand (SPEC-119 Nr. 3, SPEC-138 Nr. 6). `RECONCILE_MANAGED`: Abweichungen bei verwalteten Zielobjekten werden erkannt, als `DRIFT_DETECTED` auditiert und über einen neuen Auftrag auf den Sollzustand zurückgeführt; Zielobjekte außerhalb der Abbildung werden nie verändert, nur als `DRIFT_REPORTED` gemeldet. Die zweite zulässige Ausprägung `REPORT_ONLY` erkennt und meldet nur, ohne Rückführung |
| `SPEC-183` | `DRIFT_CHECK_INTERVAL` | 24 h | Abstand der Drift-Prüfung (Reconciliation mit Vollinventar, SPEC-140) je Ziel und Abbildung |
| `SPEC-184` | `TRANSPORT_TLS_MIN_VERSION` | TLS 1.2 | Mindestversion der Transportabsicherung zu Zielsystemen, zum Issuer und für eingehende Verbindungen des REST-Driving-Adapters (SPEC-141 Nr. 3, SPEC-091 Nr. 4 und Nr. 5); ausgehandelt wird TLS 1.3, wo beide Seiten es unterstützen; Zertifikatskette und Hostnamen werden immer geprüft |
| `SPEC-185` | `RULE_PACKAGE_SIGNATURE` | SHA-256-Digest über den kanonischen Paketinhalt; losgelöste Signatur der Freigabeidentität (Ed25519 oder ECDSA P-256); Prüfung gegen die konfigurierte Allowlist von Freigeber-Schlüsseln, ohne Netz; ein Allowlist-Eintrag ist `{ keyId, approverPrincipal, validFrom, validUntil, revoked }`, und ein Schlüssel außerhalb seiner Gültigkeit oder widerrufen gilt als nicht in der Allowlist | Nachweis von Freigabe und Herkunft eines Regelpakets vor Aktivierung und beim Laden (SPEC-041, SPEC-027, SPEC-044); die Besetzung der Allowlist verantwortet der Security Owner (SPEC-202); jede Änderung der Allowlist wird als `ALLOWLIST_CHANGE` auditiert (SPEC-123) |
| `SPEC-188` | `PERF_TEST_ENVIRONMENT` | CI-Runner mit 4 vCPU und 16 GB Arbeitsspeicher, eine PostgreSQL-Instanz als Container mit Digest; der Lastgenerator läuft als eigener Container mit fester Zuteilung von 1 vCPU, Anwendung und PostgreSQL-Instanz teilen die übrigen 3 vCPU | Umgebung der Leistungs- und Skalierungsmessung (SPEC-203) |
| `SPEC-189` | `PERF_LOAD_PROFILE` | 1.000.000 Objekte zu je 10 Attributen; 90 % Lesen und 10 % Schreiben; 100 Requests/s über 15 min nach Cache-Warmup; Zugriffe gleichverteilt über alle Objekte; jede zehnte Mutation erzeugt einen Provisionierungsauftrag | Lastprofil der Leistungsmessung (SPEC-203); die Zielwerte stehen in [LH-QA-05](lastenheft.md#lh-qa-05--api-performance) |
| `SPEC-190` | `SCALING_MIN_SPEEDUP` | 1,6 bei zwei Workern gegenüber einem Worker (80 % Effizienz); Median aus 5 Läufen; 10.000 Recalculation-Jobs; mit aktiver Audit-Kette | Mindest-Beschleunigung der Skalierungsmessung (SPEC-203); gilt nur für parallelisierbare Aufträge ([LH-QA-06](lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)) |
| `SPEC-191` | `AUDIT_ONLINE_RETENTION` | 12 Monate | Aufbewahrung eines Audit-Ereignisses im Online-Speicher, danach Überführung ins Archiv (SPEC-123) |
| `SPEC-192` | `AUDIT_ARCHIVE_RETENTION` | Die regulatorische Frist des Hosts ab Erfassung des Ereignisses, mindestens `AUDIT_ONLINE_RETENTION`, in der Host-Konfiguration benannt; ohne Angabe entfernt das Aufbewahrungsverfahren nichts aus dem Archiv | Aufbewahrung im Archiv, danach Entfernung durch das Aufbewahrungsverfahren (SPEC-123) |
| `SPEC-193` | `AUDIT_CHAIN_SIGNING_INTERVAL` | 24 h | Abstand, in dem ein Prüfpunkt mit signiertem Kettenkopf der Audit-Hash-Kette entsteht, zusätzlich zu jedem Lauf des Aufbewahrungsverfahrens (SPEC-123) |
| `SPEC-194` | `EXCEPTION_MAX_DURATION` | 90 Tage, einmal um höchstens 90 Tage verlängerbar; bei einer Ausnahme zu einem Befund mittlerer Schwere (SPEC-195) 30 Tage, einmal um höchstens 30 Tage verlängerbar | Höchste Gültigkeit einer Ausnahme oder Risikoakzeptanz (SPEC-056, SPEC-071, SPEC-202) |
| `SPEC-195` | `VULN_BLOCK_THRESHOLD` | Maßgeblich ist der CVSS-3.1-Basiswert der National Vulnerability Database, ersatzweise der des Advisories des Herstellers bzw. der GitHub Security Advisories; die verwendete Quelle und Version stehen im Befund. Blockiert: Basiswert ab 7,0 mit bekannter Korrektur oder Treffer in der KEV-Liste (CISA, aktiv ausgenutzte Schwachstellen); ein Basiswert ab 7,0 ohne verfügbare Korrektur braucht eine dokumentierte Disposition (SPEC-070) und blockiert ohne sie als unbewerteter Befund; mittlere Schwere (Basiswert 4,0 bis unter 7,0) nur mit Ausnahme nach SPEC-194. Die Schwere gilt nur für Schwachstellenbefunde, nicht für Risikoakzeptanzen (SPEC-056) | Freigabeschwelle der Schwachstellenprüfung (SPEC-070, SPEC-073) |
| `SPEC-196` | `LICENSE_POLICY` | Erlaubt: Apache-2.0, MIT, BSD-2-Clause, BSD-3-Clause, EPL-2.0, MPL-2.0; verboten: AGPL, SSPL, GPL ohne Classpath-Ausnahme; jede andere Lizenz wird zur manuellen Klärung markiert | Lizenzpolitik der Lizenzprüfung (SPEC-070, SPEC-073) |
| `SPEC-197` | `SUPPLY_CHAIN_REEVALUATION` | Täglich neue Bewertung der veröffentlichten SBOMs gegen den aktuellen Advisory-Stand; bei einem Advisory der Schwere kritisch erscheint binnen 7 Tagen ein Release mit Korrektur | Nachbewertung bereits veröffentlichter Releases (SPEC-115) |
| `SPEC-198` | `SIGNING_TRUST_ANCHOR` | Die Identität des Build-Workflows per OIDC (Sigstore): Aussteller und Kennung des Release-Workflows | Vertrauensanker der Release-Attestation und Release-Signatur (SPEC-072, SPEC-168); die Prüfpunkte der Audit-Kette nutzen ihn nicht (SPEC-207) |
| `SPEC-199` | `SUPPORTED_RUNTIMES` | Die zwei jüngsten JDK-LTS-Versionen (die konkreten Versionen nennt die Harness-Konfiguration); Kotlin: die aktuelle und die vorherige Minor-Version | Unterstützte Laufzeit- und Sprachversionen; Build und Konformitätstest laufen gegen jede (SPEC-064) |
| `SPEC-200` | `VERSIONING_POLICY` | SemVer 2.0; vor 1.0 dürfen Minor-Versionen brechen, dokumentiert mit Migrationsnotiz; ab 1.0 blockiert der API-Diff jeden Bruch in Minor und Patch; geforderte Anhebung bei einem Bruch: vor 1.0 mindestens Minor, ab 1.0 Major; ohne Bruch genügt Patch; BLF und IAM werden getrennt versioniert, und `open-iam-bom` nennt die kompatible BLF-Versionsspanne | Versionierungs- und Kompatibilitätspolitik (SPEC-063, SPEC-079, SPEC-103) |
| `SPEC-201` | `MAVEN_PUBLICATION` | Group-ID `io.github.pt9912.openiam` (verifizierbarer Namespace); Basispaket gleich der Group-ID; Veröffentlichung über das Central Portal von Maven Central, signiert | Koordinaten und Veröffentlichungsweg (SPEC-062, SPEC-107, SPEC-108) |
| `SPEC-207` | `AUDIT_CHAIN_SIGNATURE` | Losgelöste Signatur (Ed25519 oder ECDSA P-256) des Prüfpunkts der Audit-Kette; privater Schlüssel beim Host, öffentlicher Schlüssel im Host konfiguriert; Prüfung offline, ohne Netz | Signatur der Prüfpunkte nach SPEC-123, getrennt vom Release-Verfahren (SPEC-168); der Security Owner verantwortet Besetzung und Rotation der Schlüssel (SPEC-202); ein neuer Schlüssel gilt ab dem nächsten Prüfpunkt, die Prüfpunkte nennen `keyId`, und der Host hält die öffentlichen Schlüssel aller `keyId` bis zum Ablauf der Aufbewahrung der betroffenen Ereignisse |
| `SPEC-211` | `WAL_ARCHIVE_TIMEOUT` | 60 s | Höchstabstand, nach dem die WAL-Archivierung der Persistenz das laufende Segment archiviert (`archive_timeout` bzw. gleichwertig); Voraussetzung für das Recovery Point Objective von 5 Minuten (SPEC-203 Nr. 4) |

### SPEC-127 — Bestätigung der Defaults
Jeder Default ist konfigurierbar und gilt, bis eine Änderung der Spezifikation einen anderen Wert festlegt. Die Standardwerte der Grenzen der Regel-Engine führen SPEC-006, SPEC-172 bis SPEC-174 und SPEC-208.

## 4. Fehler-Codes und Logging-Felder

Die Codes sind transportfrei; die genannten HTTP-Status gelten nur für den REST-Driving-Adapter (SPEC-129).

| ID | Code | Auslöser | Verhalten |
|---|---|---|---|
| `SPEC-009` | `OBJECT_VERSION_CONFLICT` | Erwartete Version veraltet; geprüft erst nach bestandener Berechtigung (SPEC-126) | Keine Mutation |
| `SPEC-010` | `SCHEMA_VALIDATION_FAILED` | Ungültige Metadaten oder ungültige Objektinstanz (fehlendes Pflichtattribut, Wert außerhalb des Wertebereichs, verletzte Kardinalität) | Keine Veröffentlichung bzw. keine Instanz, Feldpfade |
| `SPEC-011` | `RULE_CYCLE_DETECTED` | Zyklischer Graph | Publish verweigert |
| `SPEC-012` | `ACCESS_DENIED` | Policy verweigert, oder Principal nicht berechtigt (Security Context, SPEC-042) | Keine Mutation, keine sensiblen Details |
| `SPEC-013` | `CONNECTOR_RETRYABLE` | Temporärer Zielsystemfehler | Retry nach Policy (Klassifikation: SPEC-135, SPEC-139); nach erschöpften Wiederholungen `QUARANTINED` mit `RETRIES_EXHAUSTED` (SPEC-119 Nr. 3) |
| `SPEC-030` | `RULE_SNAPSHOT_UNAVAILABLE` | Gepinnter Snapshot fehlt | Keine Mutation, expliziter Fehler |
| `SPEC-031` | `CONFORMANCE_TIMEOUT` | Abhängige Jobs im Konformitätslauf nicht fristgerecht abgeschlossen | Status `FAIL`, Exit 1 (SPEC-121 Nr. 4); kein fachliches Erfolgsergebnis |
| `SPEC-032` | `RULE_PACKAGE_REJECTED` | Ungültige oder ausführbare Kundenlogik | Veröffentlichung verweigert, validierte Fehlerpfade |
| `SPEC-044` | `RULE_PACKAGE_INTEGRITY_FAILED` | Digest/Herkunft nicht verifiziert | Keine Aktivierung, Security Audit |
| `SPEC-045` | `RULE_PACKAGE_NOT_APPROVED` | Freigabe fehlt oder SoD verletzt | Keine Veröffentlichung |
| `SPEC-046` | `ACCESS_DENIED` | Dieselbe Festlegung wie SPEC-012; die Kennung bleibt als Verweis bestehen | Keine eigene Festlegung; maßgeblich ist SPEC-012 |
| `SPEC-047` | `EVALUATION_BUDGET_EXCEEDED` | Eine deterministische Grenze (`maxSteps`, `maxDepth`, `maxInputBytes`, `maxValueBytes`) ist überschritten | Sicherer Abbruch, kein Commit |
| `SPEC-048` | `THREAT_MODEL_REVIEW_REQUIRED` | Pflichtanalyse fehlt | Release-Gate blockiert |

### SPEC-128 — Logfelder
Logfelder: `correlation_id`, `operation`, `result`, `duration_ms`. Logeinträge, Spans und Fehlerantworten tragen keine Attributwerte (nur Kennungen), keine Tokens und keine Secrets (SPEC-119 Nr. 6).

### SPEC-129 — Transportabbildung der Fehlercodes
Der Kern liefert den Fehlercode und ist transportfrei. Die folgenden HTTP-Status gelten ausschließlich für den REST-Driving-Adapter; ein anderer Driving Adapter bildet denselben Code auf seine Transportsemantik ab. Fehlerantworten tragen den Code, einen Hinweis zur Behebung (SPEC-204) und die Korrelations-ID, keine sensiblen Details.

| Code | REST-Status |
|---|---|
| `OBJECT_VERSION_CONFLICT` | 409 |
| `OBJECT_NOT_FOUND` | 404 |
| `EVALUATION_ERROR` | 422 |
| `SCHEMA_VALIDATION_FAILED` | 422 |
| `RULE_CYCLE_DETECTED` | 422 |
| `ACCESS_DENIED` | 403 |
| `RULE_SNAPSHOT_UNAVAILABLE` | 503 |
| `RULE_PACKAGE_REJECTED` | 422 |
| `RULE_PACKAGE_INTEGRITY_FAILED` | 422 |
| `RULE_PACKAGE_NOT_APPROVED` | 409 |
| `EVALUATION_BUDGET_EXCEEDED` | 422 |
| `EVALUATION_TIMEOUT` | 422 |
| `UNSUPPORTED_CONTRACT_VERSION` | 400 |
| `PROCESS_DEFINITION_INVALID` | 422 |
| `MIGRATION_INCOMPATIBLE` | 409 |
| `TOKEN_REJECTED` | 401 |
| `OBJECT_REFERENCED` | 409 |
| `RELATION_INVALID` | 422 |
| `AUDIT_EVENT_IMMUTABLE` | 409 |
| `PROVISIONING_RESUME_REJECTED` | 409 |

Die übrigen Codes erreichen keinen Client des REST-Adapters und haben keinen Status: `CONNECTOR_RETRYABLE` und `CONNECTOR_PERMANENT_FAILURE` sind Zustand und Fehlercode eines Provisionierungsauftrags, `RECALCULATION_ATTEMPTS_EXHAUSTED` der eines Recalculation-Auftrags, `CONFORMANCE_TIMEOUT` und `THREAT_MODEL_REVIEW_REQUIRED` Ergebnisse von Gates und `PORT_NOT_CONFIGURED` und `CONNECTOR_CONFIGURATION_INVALID` Bootstrap-Fehler.

### SPEC-120 — Fehlercodes zu den Negative-Kriterien des Lastenhefts

Die Codes ergänzen die Tabelle oben für Negative-Kriterien, die eine eindeutige Fehlerkennung verlangen.

| Code | Bezug | Auslöser | Verhalten |
|---|---|---|---|
| `OBJECT_NOT_FOUND` | [LH-FA-02](lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | Lesen, Ändern oder Löschen einer Kennung, die nicht vorhanden ist, durch einen Principal mit Leseberechtigung für den Typ (SPEC-126, Existenzaussagen) | Keine Mutation |
| `EVALUATION_ERROR` | [LH-QA-14](lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) | Fehler der Auswertung innerhalb der Grenzen, etwa Division durch null oder ein Typfehler zur Laufzeit (SPEC-186 Nr. 3) | Auswertung abgebrochen, keine Mutation, kein Outbox-Effekt |
| `UNSUPPORTED_CONTRACT_VERSION` | [LH-FA-08](lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) | Unbekannte oder nicht unterstützte Vertragsversion | Keine Mutation |
| `PROCESS_DEFINITION_INVALID` | [LH-FA-04](lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | Unbekannter Step-Typ oder nicht erlaubte Aktion (SPEC-121) | Veröffentlichung verweigert, Fehlerpfad der Definition |
| `CONNECTOR_PERMANENT_FAILURE` | [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) | Dauerhafter Fehler einer der Klassen nach SPEC-139: ungültige Zugangsdaten, fehlende Rechte, Validierungs- oder Schemaverstoß, fehlende Definition im Ziel, Verstoß gegen Rechtegrenze, Geltungsbereich oder Abbildung, fehlende Transportabsicherung, mehrdeutiger Treffer (Keycloak: SPEC-135); der Ursachencode steht im Auftrag (SPEC-139) | Keine automatische Wiederholung; der Auftrag geht nach `QUARANTINED` und verlässt den Zustand nur durch eine autorisierte, auditierte manuelle Entscheidung (Wiederaufnahme oder Verwerfen, SPEC-119 Nr. 3) |
| `MIGRATION_INCOMPATIBLE` | [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration) | Schemamigration nicht abwärtskompatibel oder Objekte nicht migrierbar | Migration verweigert, kein Zwischenzustand |
| `TOKEN_REJECTED` | [LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung) | Fehlendes Token, ungültige Signatur, falscher Issuer/Audience, abgelaufenes Token, unzulässiger Algorithmus, nicht bestimmbarer oder falscher Token-Typ (ID-Token statt Access Token), unbekanntes `kid` (SPEC-091) | Keine Mutation, keine Provisionierung |
| `PORT_NOT_CONFIGURED` | [LH-FA-26](lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) | Erforderliche Port-Implementierung fehlt oder Modulversionen sind inkompatibel | Bootstrap-Fehler, kein stiller Remote-Fallback (SPEC-101) |
| `OBJECT_REFERENCED` | [LH-FA-02](lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | Löschung eines Objekts, auf das noch eingehende Referenzen bestehen (SPEC-125) | Löschung abgelehnt, alle beteiligten Objekte unverändert |
| `RELATION_INVALID` | [LH-FA-02](lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | Relation verletzt die veröffentlichte Kardinalität oder verweist auf ein nicht existentes Ziel (SPEC-125) | Änderung vollständig abgelehnt, weder Relation noch Outbox-Ereignis |
| `AUDIT_EVENT_IMMUTABLE` | [LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | Änderung oder Löschung eines bestehenden Audit-Ereignisses über den Anwendungspfad (SPEC-123) | Abgelehnt, Ereignis unverändert; der Versuch wird als Audit-Ereignis erfasst |
| `CONNECTOR_CONFIGURATION_INVALID` | [LH-FA-30](lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-optionale-provisionierungsziele) | Die Konfiguration eines Connectors ist ungültig (etwa ein langlebiger statischer Schlüssel, SPEC-146 Nr. 7) | Konfiguration abgewiesen, keine Verbindung, kein Auftrag; Bootstrap-Fehler |
| `RECALCULATION_ATTEMPTS_EXHAUSTED` | [LH-FA-03](lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | Versuchszahl eines Recalculation-Auftrags erreicht `MAX_RECALC_ATTEMPTS` (SPEC-007) | Keine weitere automatische Verarbeitung; Auftrag in Quarantäne (SPEC-119 Nr. 1) |
| `EVALUATION_TIMEOUT` | [LH-FA-15](lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) | Die Laufzeitgrenze `maxDuration` einer Auswertung ist überschritten (Schutz des Hosts, SPEC-043) | Sicherer Abbruch, kein Commit; nicht Teil des Paritätsvergleichs |
| `PROVISIONING_RESUME_REJECTED` | [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) | Wiederaufnahme eines Auftrags, der die Rechtegrenze oder den Geltungsbereich verletzt (`PRIVILEGE_EXCEEDED`, `SCOPE_VIOLATION`, SPEC-119 Nr. 3) | Wiederaufnahme abgelehnt, Auftrag bleibt `QUARANTINED`; zulässig sind Verwerfen und ein neuer Auftrag |

## 5. Metriken und Tracing-Felder

| ID | Signal | Attribute | Grenze |
|---|---|---|---|
| `SPEC-014` | `blf.object.command.duration` | service, operation, result | Keine Objektattribute |
| `SPEC-015` | `blf.recalculation.pending` | queue, rule_class | Keine Personenkennungen |
| `SPEC-016` | `iam.connector.operation` | connector_type, outcome | Keine Credentials |

### SPEC-130 — Metrik-Namensräume
Metriknamen des IAM-unabhängigen Kerns tragen das Präfix `blf.`; das Präfix `iam.` ist Metriken der IAM-Module vorbehalten, darunter die Provisionierung und die Connectoren (SPEC-110).

### SPEC-131 — Trace- und Span-Felder
Je Command und je Worker-Auftrag entsteht ein Span mit den Attributen `correlation_id`, `operation` und `result`. Der Trace-Kontext (W3C Trace Context) wird über Command, Outbox-Ereignis und Worker-Auftrag weitergegeben, sodass Aufrufe, Ereignisse und Worker korrelierbar sind ([LH-QA-03](lastenheft.md#lh-qa-03--observability-und-datenschutz)). Span-Attribute und Span-Ereignisse tragen keine Objektattributwerte, Tokens oder Secrets (SPEC-029).

### SPEC-132 — Telemetrie-Export
Export der Host-Anwendung (Monolith oder Service) für Traces, Metriken und Logs ausschließlich via OTLP zum OpenTelemetry Collector ([LH-RB-03](lastenheft.md#lh-rb-03--telemetrie-über-otlp)); Audit-Ereignisse (SPEC-123) laufen getrennt davon. Der reine Framework-Kern verlangt keinen laufenden Collector und blockiert keine fachlichen Transaktionen bei Exportfehlern.

## 6. Externe Verträge

| ID | Vertrag | Beschreibung |
|---|---|---|
| `SPEC-017` | `POST /v1/objects` | Objekt anlegen |
| `SPEC-018` | `PATCH /v1/objects/{id}` | Versionierte Mutation mit `If-Match` |
| `SPEC-019` | `POST /v1/schemas/{type}/publish` | Schema veröffentlichen |
| `SPEC-215` | `GET /v1/objects/{id}` | Objekt lesen; Policy nach SPEC-126, Existenzaussagen nach SPEC-126 |
| `SPEC-216` | `DELETE /v1/objects/{id}` | Objekt löschen mit `If-Match` (Restrict, `OBJECT_REFERENCED`, SPEC-125) |
| `SPEC-217` | `POST /v1/relations`, `DELETE /v1/relations/{id}` | Relation anlegen bzw. löschen (SPEC-125) |
| `SPEC-218` | `POST /v1/provisioning-orders/{id}/decision` | Manuelle Entscheidung über einen quarantänierten Auftrag: Wiederaufnahme oder Verwerfen (SPEC-119 Nr. 3) |
| `SPEC-219` | `POST /v1/provisioning-orders/resume` | Sammel-Wiederaufnahme der quarantänierten Aufträge eines Ziels (SPEC-119 Nr. 3) |
| `SPEC-020` | `ObjectChanged.v1` | Outbox-Event; Nachrichtenschlüssel ist die Objektkennung (`aggregateId`); der Relay sichert keine Reihenfolge der Veröffentlichung zu, Empfänger stützen sich auf `aggregateVersion` (SPEC-003) und sind idempotent (SPEC-094) |
| `SPEC-021` | `RecalculateObject.v1` | Interner Command |
| `SPEC-133` | Keycloak Admin REST API | Optionales Provisionierungsziel ([LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-optionales-provisionierungsziel)), angesprochen über den Port `ProvisioningTarget` (SPEC-093); Operationen und Abgleich: SPEC-220; Fehlerklassen: SPEC-135; die unterstützte Version und die Testinstanz führt SPEC-170; die Testinstanz ist per Image-Digest fixiert (SPEC-117) |
| `SPEC-134` | OIDC-Issuer: Discovery und JWKS | Quelle der Verifikationsschlüssel für Access Tokens ([LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung)); Issuer und Endpunkte sind fest konfiguriert, der Abruf ist der Datenfluss DF-17 über TB-10 (SPEC-091, SPEC-112) |

### SPEC-033 — Embedded Driving Port
`BusinessLogicRuntime` wird als lokale JVM-API bereitgestellt. REST/gRPC und Messaging sind optionale Driving Adapter und keine Voraussetzung für `evaluate` oder `validate`.

### SPEC-034 — Distributed Driving Port
Externe Commands werden über versionierte Driving Adapter in dieselben Application-Use-Cases übersetzt. Ein fachlicher Objektzustand besitzt genau einen autoritativen Writer; andere Services dürfen ihn nicht direkt ändern.

### SPEC-035 — Geschäftslogik-Verbot in Adaptern
Driven Adapter implementieren technische Effekte und Mapping, keine kundenspezifischen fachlichen Entscheidungen. Architekturprüfungen prüfen Imports und verbotene Abhängigkeiten; fachliche Code-Reviews ergänzen die nicht vollständig automatisierbare Kontrolle.

### SPEC-186 — Geschlossene Mengen der Regelsprache und der Prozessdefinition
Die Mengen sind geschlossen (SPEC-121 Nr. 1): Was hier nicht steht, wird beim Veröffentlichen abgewiesen (`RULE_PACKAGE_REJECTED` bzw. `PROCESS_DEFINITION_INVALID`, SPEC-120). Eine Erweiterung ist eine Änderung dieser Spezifikation und braucht einen Security-Impact-Record (SPEC-040).
1. **Step-Typen** einer Prozessdefinition (SPEC-005): `EVALUATE_RULE` (ein veröffentlichtes Regelpaket auswerten), `BRANCH` (nach dem Ergebnis einer Regelauswertung verzweigen), `APPLY_COMMAND` (einen Command an einen Use Case des Driving-Ports richten; die Policy-Prüfung nach SPEC-126 gilt), `EMIT_EVENT` (ein Domain Event über die Outbox erzeugen, SPEC-026), `WAIT_FOR_EVENT` (auf ein Domain Event mit passender Korrelations-ID warten, mit Timeout nach SPEC-005), `WAIT_FOR_TIMER` (eine feste Dauer warten) und `INVOKE_ACTIVITY` (eine idempotente Activity aus der vom Host registrierten Menge mit stabiler Command-ID aufrufen; eine Activity enthält keine kundenspezifische Entscheidungslogik, `ARCH-NEG-07`).
2. **Ausdrucksfunktionen:** reine, deterministische Funktionen ohne I/O, ohne aktuelle Uhrzeit und ohne Zufall. Jede Funktion unterliegt `maxValueBytes` für den Wert, den sie erzeugt (SPEC-043). Text: `concat`, `lower`, `upper`, `trim`, `substring`, `length`, `contains`, `startsWith`, `endsWith`, `replaceLiteral` (Ersetzen einer Zeichenfolge, kein regulärer Ausdruck). Zahl: `abs`, `min`, `max`, `round`, `floor`, `ceil`. Sammlung: `size`, `isEmpty`, `containsItem`, `distinct`. Datum: `dateAdd`, `dateDiff` auf übergebenen Werten. Typ und Null: `coalesce`, `isNull`, `toText`, `toNumber`.
3. **Regeloperatoren:** logisch `and`, `or`, `not`; Vergleich `eq`, `ne`, `lt`, `le`, `gt`, `ge`; Zugehörigkeit `in`; arithmetisch `add`, `sub`, `mul`, `div` (eine Division durch null ist ein Auswertungsfehler `EVALUATION_ERROR` ohne Mutation); Bedingung `if`; Attributzugriff `attr` und Existenz `exists`.
4. **Operationen eines Regelpakets** (Wirkungen einer Regel, `DecisionTrace.effects`, SPEC-029): `SET_CALCULATED_ATTRIBUTE` (Wert eines berechneten Attributs, zurückgeschrieben als versionierter Command, SPEC-004), `REJECT` (eine Validierung mit einem Fehlercode ablehnen), `DECIDE` (eine Entscheidung mit Erklärung liefern) und `REQUEST_ACTION` (eine Folgeaktion benennen, die ein Prozess-Step ausführt; die Regel führt sie nicht aus). Schreiben fremder Objekte, Löschen, Netzwerk, Dateien, Reflection und Kundencode sind keine Operationen (SPEC-119 Nr. 4).

### SPEC-187 — Referenzbestückung der Referenzanwendung und der Betriebsadapter
Die Referenzanwendung und die Betriebsadapter-Artefakte (SPEC-121 Nr. 3) nutzen die folgenden Produkte. Der Framework-Kern und die IAM-Domänenmodule kennen keines davon (SPEC-061, SPEC-076, `ARCH-NEG-01`); jedes Produkt steht hinter einem Port und ist als Adapter austauschbar.
1. **Web-Framework:** Ktor, für den REST-Driving-Adapter (SPEC-129) von `open-iam-server` und für die Referenzanwendung. Der REST-Vertrag (SPEC-017 bis SPEC-019, SPEC-129) hängt nicht am Framework; ein Host darf ein anderes Framework verwenden, etwa Spring Boot über den optionalen Starter (`blf-spring-boot-starter`, SPEC-107).
2. **Persistenz:** PostgreSQL, über den Persistenzadapter `blf-persistence-jdbc` (SPEC-107) in der Referenzanwendung und in den Betriebsadaptern und als Testdatenbank der E2E (SPEC-086). Die Embedded Runtime bindet die Persistenz des Hosts über die `UnitOfWork` ein (SPEC-026) und ist nicht auf PostgreSQL festgelegt; ein anderes Produkt gilt, sobald es die Port-Contract-Fixtures (SPEC-078) besteht.
3. **Messaging:** Apache Kafka, für den Outbox-Relay und die Zustellung der Ereignisse in der Distributed Runtime (`blf-messaging-kafka`, SPEC-026, SPEC-094); Nachrichtenschlüssel ist die Objektkennung, eine Reihenfolgezusage entsteht daraus nicht (SPEC-020); Service-Authentisierung am Broker per mTLS oder gleichwertig mit ACLs (`THR-008`, SPEC-113). Die Embedded Runtime verwendet die persistente lokale Queue und keinen Broker (SPEC-026).
4. **Workflow-Engine:** Temporal, ausschließlich im optionalen Betriebsadapter-Artefakt `blf-runtime-distributed` als Driven Adapter hinter dem Prozess-Port für die Ausführung von Prozessinstanzen. Status, Idempotenz und Fortsetzung der Instanz bleiben nach SPEC-124 maßgeblich; der Zustand der Engine ersetzt sie nicht. Die Embedded Runtime führt Prozesse mit der eigenen Auftragsverarbeitung aus (persistente Aufträge im selben Commit, SPEC-026); der Prozesskern `blf-process` enthält keine konkrete Workflow-Engine (SPEC-107).
5. **Testinstanzen und Versionen:** Die Produkte laufen in den Tests als Container, die Image-Referenz ist per Digest in der Harness-Konfiguration gepinnt (SPEC-155 Nr. 3). Unterstützt ist je Produkt genau eine Hauptversion: die jüngste, für die der Hersteller Sicherheitskorrekturen bereitstellt (Quelle im Bericht), zum Zeitpunkt der Aufnahme in die Harness-Konfiguration; eine Änderung von Hauptversion oder Digest ist eine reviewte Änderung der Harness-Konfiguration und braucht eigene E2E-Läufe.

## 7. Festlegungen der Harness-Werkzeuge

| ID | Werkzeug | Prüfkriterium |
|---|---|---|
| `SPEC-022` | `make architecture-check` | Das eine Gate für Zyklen, Importverbote und Modulgrenzen: Domain importiert keine Adapter-/Frameworkmodule; Application kennt keine Adapter (Regeln und Umfang: SPEC-076, SPEC-111) |
| `SPEC-023` | `make docs-check` | Links und Anker lösen auf; jede `LH-*`-Kennung außerhalb ihrer Definition trägt einen Link auf das Lastenheft; Referenz-Richtung der Spec-Straten (Spezifikation und Sicht nennen keine ADR, keinen Slice, keine Welle); Pfadangaben lösen auf. Das Gate prüft die Auflösung der Entscheidungs- und `LH-`-Kennungen; die Auflösung von `SPEC-*`- und `ARC-*`-Kennungen und die Pflichtabschnitte der Spec-Dateien prüft es nicht |
| `SPEC-024` | `make test` | Unit- und Integrationstests einschließlich Konflikt-, Retry- und Zyklusfällen |
| `SPEC-036` | `make conformance-check` | Gleiche Fixtures in Embedded und Distributed Runtime; kanonische fachliche Ergebnisse identisch; Timeout und Diff als Fehler; der Lauf gegen einen Betriebsadapter findet je ausgeliefertem Betriebsadapter-Artefakt statt; ohne ein solches Artefakt entfällt er und wird als `NOT_DELIVERED` ausgewiesen (SPEC-121 Nr. 3) |
| `SPEC-037` | `make embedded-smoke` | Monolith ohne Kubernetes/Kafka/Temporal starten, Commit/Crash-Recovery und lokale Port-Aufrufe prüfen |
| `SPEC-038` | `make rule-package-check` | Typsicherheit, Zyklusfreiheit, erlaubte Operationen, unveränderter Snapshot-Inhalt (Digest) bei nur vorwärts fortgeschriebenem Lifecycle-Status und Simulation ohne Persistenz |

### SPEC-136 — Zielbild der Gates
Diese Spezifikation beschreibt den Soll-Zustand der Gates, nicht ihren Lauf-Status. Welche Targets das Repository kennt, sagt `make help`; die Bindung jedes Targets steht in `harness/README.md` §Sensors.

### SPEC-059 — Maven-Artefaktkatalog und Publikationsstatus

Die Matrix SPEC-107 führt 14 funktionale Artefakte und ein BOM, dazu das optionale `blf-security-oidc` (SPEC-109). Welche davon ein Release veröffentlicht, legt der Release fest ([LH-FA-17](lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases)): Veröffentlicht wird ein Artefakt, das die dokumentierte öffentliche API, die Abhängigkeitsgrenze und die Release-Gates erfüllt, und das Release-Manifest (SPEC-067) weist die tatsächlich veröffentlichten aus. SPEC-107 führt für jedes Modul die Lieferung (`jedes Release` oder `optional`), die Abhängigkeitsregeln und die optionale Technologie. Group-ID und Veröffentlichungsweg führt SPEC-201, die Artefaktversion folgt SPEC-200.

### SPEC-060 — BOM-Inhalt und Auflösungsregeln

`blf-bom` besitzt `packaging=pom`, eine eigene Maven-Koordinate und in `dependencyManagement` exakt einen Eintrag je im Release veröffentlichtem BLF-JAR. Versionen entsprechen der BOM-Version; keine nicht veröffentlichten BLF-Module und keine Drittanbieter-Artefakte werden erzwungen. Das BOM ist **keine Dependency**, die alle BLF-JARs transitiv einbindet. Gradle-Verbraucher verwenden `platform(...)`, Maven-Verbraucher `dependencyManagement` mit `scope=import` und `type=pom`. Normale Gradle-Plattformen sind keine strikt erzwungenen Versionen; Konflikte und Overrides müssen zusätzlich geprüft werden.

### SPEC-061 — Modul-Abhängigkeitsregeln

Der generische Kern (`blf-api`, `blf-model`, `blf-rules`, `blf-engine`, `blf-process`, `blf-catalog`, `blf-security`) darf keine IAM-spezifischen, Spring-, Ktor-, Kafka-, Temporal-, Kubernetes-, Datenbanktreiber-, Zielsystem-Client- oder konkreten OTel-Adapter-Abhängigkeiten besitzen. Technische Adapter hängen nur **nach innen** auf veröffentlichte Ports/Modelle; `blf-runtime-embedded` und `blf-runtime-distributed` verwenden dieselbe Engine-Version. Keine Zyklen zwischen Gradle-Projekten; Test-Fixtures dürfen keine produktiven Abhängigkeitskanten einschleusen. Die Spalten „Erlaubte Abhängigkeit“ und „Verboten / Bedingung“ der Matrix in SPEC-107 sind normativ für die Architektur-Gates; die Liste der Kandidaten ist es nicht.

### SPEC-062 — Publikationsmetadaten und Supply Chain

Jedes veröffentlichte JAR enthält korrekte Maven-Koordinaten, transitive POM-Abhängigkeiten und Gradle Module Metadata, Lizenz-/SCM-/Entwicklerinformationen gemäß Repository-Policy, Checksums und einen zum Build gehörenden Provenienz-Nachweis. Veröffentlichte Koordinaten dürfen nicht überschrieben werden. Das Signaturverfahren führt SPEC-168; Group-ID und Repository führt SPEC-201, den Vertrauensanker SPEC-198.

### SPEC-063 — ABI- und Versionierungsvertrag

Ein ABI-Checker vergleicht alle öffentlichen JVM-Signaturen mit der letzten freigegebenen Version. Kotlin-Metadaten, Inline-Funktionen, Default-Argumente und Java-Interoperabilität müssen im API-Review berücksichtigt werden. Unbeabsichtigte Breaking Changes blockieren. Bewusste Brüche erfordern dokumentierte Versionspolitik, Release Notes und Migrationshinweise; keine stillschweigende Änderung einer bereits publizierten Version.

### SPEC-064 — Isolierte Verbraucher- und Conformance-Tests

Ein Maven- und ein Gradle-Kotlin-DSL-Consumer lösen `blf-bom` und veröffentlichte Runtime-/Adapter-Artefakte ausschließlich aus dem isolierten Release-Kandidaten-Repository auf. Testorakel: keine manuell gesetzten BLF-Einzelversionen; BOM-Versionen stimmen mit JARs/POMs überein; transitive Auflösung erfolgreich; Embedded-Smoke ohne Kafka/Kubernetes/Spring; identische fachliche Engine-Ergebnisse in der Embedded Runtime und in jedem ausgelieferten Betriebsadapter-Artefakt (SPEC-121 Nr. 3). Maven- und Gradle-Dependency-Trees werden als Nachweise archiviert.

### SPEC-065 — Publikations- und BOM-Gates

`make module-boundary-check` ist eine Teilmenge von `make architecture-check` (SPEC-076) und ein Alias, keine zweite Regelquelle: Es ruft nur die Modulgrenzen-Regeln auf (Gradle-Projektkanten, Zyklen, verbotene Kernabhängigkeiten) und teilt Ausnahmevertrag (SPEC-080) und Berichtsform (SPEC-081). Weitere Targets: `make bom-check`, `make api-compatibility-check`, `make consumer-smoke`, `make publication-check`. Ein Gate ist nur grün, wenn der Check **tatsächlich ausgeführt** wurde und für denselben Commit/Release-Kandidaten gilt. Die Exit-Codes folgen SPEC-121 Nr. 4; fehlende oder übersprungene Pflichtchecks blockieren den Release.

### SPEC-066 — Negative Publikationsfixtures

Die Prüfsuite enthält mindestens: (P-01) absichtlich fehlender BOM-Eintrag, (P-02) BOM referenziert nicht veröffentlichtes JAR, (P-03) Modulzyklus (derselbe Fall wie `ARCH-NEG-02`, SPEC-082), (P-04) verbotene Spring-/Kafka-Abhängigkeit im Kern (derselbe Fall wie `ARCH-NEG-01`); beide Fixtures sind identisch mit denen aus SPEC-082 und laufen im Publikationspfad über `module-boundary-check`, (P-05) unbeabsichtigter API-Bruch, dazu an der Grenze: (P-05a) Bruch mit Patch-Anhebung vor 1.0, (P-05b) Bruch mit Minor-Anhebung ab 1.0, (P-05c) Bruch mit Major-Anhebung ohne gemeinsame Freigabe nach SPEC-202 Nr. 3, jeweils blockiert, und als zulässiger Gegenfall ein Bruch mit Minor-Anhebung vor 1.0 mit Migrationsnotiz, (P-06) abweichende Engine-Version zwischen Runtimes (geprüft durch `conformance-check`), (P-07) überschreibbarer Release und (P-08) fehlerhafte transitive POM-Auflösung. Jedes Fixture muss das zugehörige Gate erwartungsgemäß scheitern lassen; ein nicht ausgeführtes Fixture ist kein PASS.

### SPEC-067 — SBOM-Manifest und Artefaktzuordnung

`ReleaseArtifact { coordinates, packaging, sha256, buildId, sbomPath?, sbomSha256?, metadataEvidencePath?, deliveredTargets? }`; `deliveredTargets` führt bei einem Connector-Artefakt die ausgelieferten Zielkennungen (SPEC-121 Nr. 5). Dem Release-Gate liegt die Lieferumfang-Erklärung des Auftraggebers vor (`DeliveryDeclaration { releaseId, targets, declaredBy, declaredAt }`, [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)); das Release-Manifest muss sie decken (SPEC-121 Nr. 5). `packaging=jar` verlangt eine CycloneDX-SBOM; `packaging=pom` verlangt einen dokumentierten Metadaten-/SBOM-Nachweis. Die Artefaktliste muss exakt mit dem Publikationsmanifest übereinstimmen. Für jedes JAR ist die eindeutige Zuordnung SBOM → Artefakt über Manifest und Digest zu verifizieren. Eine SBOM ist kein signierter Build-Nachweis.

### SPEC-068 — CycloneDX-SBOM-Vertrag

Primärformat CycloneDX JSON, Schema-Version gepinnt nach SPEC-169. `metadata.component`, `components`, `dependencies` und verfügbare Paket-IDs/Hashes werden validiert; fehlende Herkunftsdaten werden als `unknown` gekennzeichnet statt erfunden. Ein Format-/Schema-Upgrade erfordert Consumer-Kompatibilitätsprüfung. SPDX-Export ist optional und nicht Release-Voraussetzung.

### SPEC-069 — Aggregierte Release-SBOM

Aggregat referenziert den vollständigen veröffentlichten Artefaktsatz einschließlich optional publizierter Adapter, dedupliziert Komponenten anhand ihrer purl und erhält Abhängigkeitskanten. Es ersetzt nicht die individuellen JAR-SBOMs. Eine reine BOM-POM-Datei darf nicht als ausführbare Komponente dargestellt werden.

### SPEC-070 — Vulnerability-/License-Policy

`SupplyChainFinding { findingId, componentPurl, version, advisoryId?, licenseId?, severity?, exploitEvidence?, reachability?, disposition, evidence, reviewedBy }`. Scanresultate werden gegen die zum Scanzeitpunkt verwendete Datenbasis versioniert; die Datenbasis liegt dem Gate als Snapshot vor (SPEC-073). Nicht eindeutig zuordenbare Lizenz-/Advisory-Befunde werden zur manuellen Klärung markiert. Freigabeschwellen, zulässige Lizenzen und die Nachbewertung führen SPEC-195 bis SPEC-197.

### SPEC-071 — Ausnahme- und Risikoakzeptanzvertrag

`SupplyChainException { exceptionId, artifact, component, version, findingId, owner, justification, approver, approvedAt, expiresAt, compensatingControls }`. Ablauf, Scope-Abweichung, fehlende Freigabe oder nachträgliche Manipulation führen zu `DENY`. Ausnahmen dürfen ungültige Signaturen, fehlende SBOMs, ungesicherte Herkunft, einen Treffer in der KEV-Liste oder eine verbotene Lizenz nicht legitimieren.

### SPEC-072 — Provenance und Signatur

`ReleaseProvenance { buildId, sourceRevision, builderIdentity, buildWorkflow, artifactDigests, sbomDigests, generatedAt, attestationRef }`. Attestation und Signaturen werden gegen den Vertrauensanker nach SPEC-198 geprüft; das Signaturverfahren führt SPEC-168. Keine Veröffentlichung bei nicht verifizierbarem Nachweis. Reproduzierbarkeit ist ein separates Prüfkriterium und wird nicht aus einer Signatur abgeleitet.

### SPEC-073 — SBOM-/Supply-Chain-Gates

`make sbom-check` prüft Schema, Komponenten-/Dependency-Referenzen, Publikationsmanifest, Digests und Vollständigkeit; `make supply-chain-check` prüft Scans, Lizenzpolicy, Ausnahmen und Provenance. Die Exit-Codes folgen SPEC-121 Nr. 4; Exit `2` ist **nicht** bestanden. Für Releases sind beide Targets verpflichtend, inklusive Negativfixtures. Kein stilles `warn-only` bei fehlenden Scandaten. **Randformen:** Der Gate-Lauf braucht kein Netz: Er liest den Advisory- und Lizenz-Snapshot, den der Release-Prozess vorher ablegt (SPEC-070). Fehlt der Snapshot oder ist er älter als `ADVISORY_MAX_AGE` (SPEC-167), ist das Ergebnis `ERROR` mit Exit `2`, und es findet keine Publikation statt.

### SPEC-074 — Testorakel und maschinenlesbarer Bericht

`SupplyChainGateResult { releaseId, gateId, status, artifact, findingIds, exceptionIds, evidencePaths, policyVersion, toolVersions, timestamp }`, Status `PASS|FAIL|ERROR`. Negativtests: fehlende SBOM, falscher JAR-Digest, ungültiges CycloneDX-Schema, fehlende transitive Dependency, abgelaufene Ausnahme, Lizenzkonflikt, Advisory ohne Entscheidung, manipulierte Attestation, falsch zugeordnete SBOM, nicht publizierter Adapter im Aggregat. Der maschinenlesbare JSON-Bericht ist autoritativ; eine JUnit-XML-Ansicht wird aus dem JSON-Ergebnis erzeugt und trägt keine zusätzliche Aussage. Das Orakel prüft sowohl den Gate-Exit-Code als auch, dass keine Publikation stattfand; zu den Negativtests gehören ein fehlender und ein zu alter Advisory-Snapshot.


### SPEC-075 — Architecture Rule Record

`ArchitectureRule { ruleId, principle, scope, prohibitedDependencies, severity, automatedCheck, reviewerGuidance }`. Jede Regel hat eine stabile ID; ein Tool-Befund nennt Regel-ID, Modul, Datei und verletzte Abhängigkeit.

### SPEC-076 — Modulgraph- und Dependency-Inversion-Check

`architecture-check` prüft alle Gradle-Projektkanten und Bytecode-/Import-Abhängigkeiten. Der fachliche Kern darf nicht von Spring, Ktor, Kafka, Temporal, JPA, Kubernetes, IAM-Modulen, Runtime-Adaptern oder Client-Bibliotheken der Provisionierungsziele (SPEC-150) abhängen; zyklische Gradle-Modulabhängigkeiten sind verboten. `architecture-check` ist das eine Gate für Zyklen, Importverbote und Modulgrenzen; `module-boundary-check` (SPEC-065) führt davon nur die Modulgrenzen-Regeln aus. Ausnahmen für Drittanbieter dürfen keine fachliche Kernabhängigkeit legitimieren. Fachmodule und Services dürfen keine Abhängigkeit auf Vendor-Exporter oder Anbieter-Clients für Telemetrie tragen; der Export erfolgt ausschließlich über den Observability-Port und den OTLP-Adapter zum Collector ([`LH-RB-03`](lastenheft.md#lh-rb-03--telemetrie-über-otlp)).

### SPEC-077 — SOLID-Heuristik und Review-Record

`solid-check` führt statische Heuristiken für Komplexität, Größe und Interface-Breite sowie projektspezifische Architekturregeln und die Quelltext-Prüfung auf Inline-Suppression (SPEC-111) aus; Kandidaten für die Werkzeuge sind Detekt und Konsist für Kotlin-Quellen; Java-Quellen prüft eine Textmuster-Prüfung auf `@SuppressWarnings`. `DesignReview { changeId, affectedModules, srpRationale, extensionPoint, portSegregation, dependencyDirection, reviewer, reviewedAt }` wird bei neuen öffentlichen Ports, Modulen oder komplexen Komponenten verpflichtend. Die Prüfung liest die wirksamen Schwellwerte aus der versionierten Toolkonfiguration; deren Anfangswerte sind die Defaults SPEC-178 bis SPEC-181.

### SPEC-078 — Port Contract Fixture

`PortContractFixture { portId, adapterId, initialState, command, expectedResult, expectedError, expectedState, expectedAudit, expectedOutboxEffects, retryScenario }`. Für identische fachliche Eingaben gelten identische Invarianten; Unterschiede bei technischen IDs/Uhrzeiten werden kanonisiert.

### SPEC-079 — API-/ABI-Kompatibilitätsvertrag

`ApiCompatibilityReport { artifact, previousVersion, candidateVersion, breakingChanges, requiredBump, actualBump, versionDecisionId, approvedBy, status }`; `requiredBump` folgt der Regel in SPEC-200, `actualBump` ist die Anhebung von `previousVersion` auf `candidateVersion`, und ein `actualBump` unter `requiredBump` blockiert (`FAIL`); `approvedBy` nennt Release-Manager und Security Owner gemeinsam (SPEC-202). Ein nicht genehmigter ABI-Bruch blockiert Release; Kotlin-Metadaten und Java-Nutzbarkeit werden berücksichtigt. Noch nicht freigegebene Erstversionen besitzen keine fiktive Referenzversion.

### SPEC-080 — Architektur-Ausnahmevertrag

`ArchitectureException { exceptionId, ruleId, scope, owner, rationale, approvedBy, expiresAt, reviewIssue }`. Eine abgelaufene, unvollständige oder scope-fremde Ausnahme blockiert das Gate. Keine Ausnahme erlaubt verstreute kundenspezifische Geschäftslogik oder eine unautorisierte Privilegienentscheidung.

### SPEC-081 — CI-Gates und Reports

`make architecture-check`, `make solid-check`, `make contract-test`, `make api-compatibility-check` liefern deterministische Exit-Codes (SPEC-121 Nr. 4), JUnit XML sowie maschinenlesbaren JSON-Report mit Regel-/Fixture-ID, betroffener Komponente, Ergebnis und Ausnahme-ID. PR: Architektur, SOLID und betroffene Contracts; Release: vollständige Contracts, Conformance und ABI. Die Ausnahme-ID im Bericht ist die `exceptionId` der Ausnahme nach SPEC-080. Fehlende Tools, fehlende Referenzartefakte bei bestehenden Releases oder nicht ausführbare Tests dürfen nicht als Erfolg gelten.

### SPEC-082 — Negative Architecture Fixtures

`ARCH-NEG-01` verbotener Spring-Import im Core; `ARCH-NEG-02` zyklische Gradle-Abhängigkeit; `ARCH-NEG-03` Adapter verletzt Port-Fehlervertrag; `ARCH-NEG-04` Adapter erzeugt doppelten fachlichen Effekt bei Retry; `ARCH-NEG-05` ungenehmigter ABI-Bruch; `ARCH-NEG-06` abgelaufene Ausnahme; `ARCH-NEG-07` kundenspezifische Entscheidung im Connector; `ARCH-NEG-08` Vendor-Exporter-Abhängigkeit in einem Fachmodul oder Service; `ARCH-NEG-09` Import eines IAM-Moduls im generischen Kern; `ARCH-NEG-10` Import einer Client-Bibliothek eines Provisionierungsziels (SCIM, LDAP, Cloud-SDK, JDBC-Treiber) im generischen Kern oder in einem IAM-Domänenmodul. Alle Fixtures müssen den vorgesehenen Gate-Fehler nachweisen.

### SPEC-203 — Leistungs-, Skalierungs- und Wiederherstellungsmessung
Technische Ausführung von [LH-QA-05](lastenheft.md#lh-qa-05--api-performance), [LH-QA-06](lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) und [LH-QA-08](lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit).
1. **Leistung:** `make performance-test` fährt das Lastprofil `PERF_LOAD_PROFILE` (SPEC-189) in der Umgebung `PERF_TEST_ENVIRONMENT` (SPEC-188) gegen die Referenzanwendung und gegen jedes ausgelieferte Betriebsadapter-Artefakt. Authentisierung (SPEC-091), Policy-Prüfung (SPEC-126) und Audit mit Kette (SPEC-123) sind im Lastpfad aktiv. Der Bericht (JSON und JUnit XML) nennt je Operationsart p50, p95 und p99, die Fehlerrate, Commit, Artefakt-Digest und Umgebung; Fehler zählen mit ihrer Dauer in die Perzentile. Eine Überschreitung eines Zielwerts ist `FAIL` (Exit 1), ein nicht ausführbarer Lauf `ERROR` (Exit 2, SPEC-121 Nr. 4). Im Embedded-Betrieb weist der Bericht die Messwerte der Referenzanwendung als Referenzmessung aus.
2. **Skalierung:** Derselbe Datensatz wird mit einem und mit zwei Workern verarbeitet (10.000 Recalculation-Jobs) mit aktiver Audit-Kette (SPEC-123; jeder zurückgeschriebene Command erzeugt ein Audit-Ereignis); je Konfiguration fünf Läufe, verglichen wird der Median. Die Quote muss mindestens `SCALING_MIN_SPEEDUP` (SPEC-190) erreichen; eine Ergebnisabweichung oder eine doppelte wirksame Änderung ist `FAIL`.
3. **Provisionierungsdauer:** Gemessen wird die Zeit vom Commit eines Provisionierungsauftrags bis zum ersten Aufruf des Connectors am Fake-Zielsystem (SPEC-205), lesend oder schreibend, im Lastprofil `PERF_LOAD_PROFILE` (SPEC-189); ein Auftrag, dessen Sollzustand bereits erreicht ist, hat denselben Messpunkt. Ausgewiesen wird das 95. Perzentil; ein Wert ab 60 s (Zielwert von [LH-QA-06](lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)) ist `FAIL` (Exit 1), ein nicht ausführbarer Lauf `ERROR` (Exit 2).
4. **Wiederherstellung:** Die Persistenz (PostgreSQL) wird durch ein Basis-Backup und kontinuierliche WAL-Archivierung gesichert; die Archivierung erzwingt spätestens nach `WAL_ARCHIVE_TIMEOUT` (SPEC-211, `archive_timeout` bzw. eine gleichwertige Streaming-Replikation) die Archivierung des laufenden Segments. Der Restore-Test in einer isolierten Umgebung mit dem Datenumfang von `PERF_LOAD_PROFILE` (SPEC-189) simuliert den Totalausfall der Datenhaltung und misst das Recovery Point Objective (Abstand zwischen der letzten bestätigten Mutation vor dem Abbruch und dem letzten wiederhergestellten Stand) und das Recovery Time Objective (Zeit vom Beginn der Wiederherstellung bis zur bestätigten Konsistenzprüfung von Objekten, Schemaversionen, Outbox, Audit und Aufträgen). Ein RPO über 5 Minuten oder ein RTO über 1 Stunde (Zielwerte von [LH-QA-08](lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) ist `FAIL` (Exit 1), ein nicht ausführbarer Lauf `ERROR` (Exit 2). Nach dem Restore werden Outbox-Ereignisse mindestens einmal erneut zugestellt, und die Empfänger deduplizieren (SPEC-026, SPEC-094); Datenverlust entsteht nur in der Datenbank. In der Embedded Runtime sind Backup und Restore Sache des Hosts.
5. **Verfügbarkeit:** Der Betreiber wertet minütliche Bereitschaftsprüfungen des Betriebsadapters je Kalendermonat aus; eine Minute gilt als verfügbar, wenn der Bereitschaftsendpunkt, der Datenhaltung und Kern einbezieht, erfolgreich antwortet. Zeiten des Totalausfalls der Datenhaltung (dafür gilt das RTO) und angekündigte Wartung zählen nicht. Abnahmefähig ist der Nachweis durch einen Probebetrieb über mindestens einen Kalendermonat mit Messprotokoll; unterschreitet er 99,9 % ([LH-QA-08](lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)), ist die Abnahme verweigert. Der Nachweis entsteht im (Probe-)Betrieb und ist kein Gate-Lauf.

### SPEC-204 — Usability-Prüfung
Technische Ausführung von [LH-QA-31](lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen).
1. **Quickstart:** Mindestens drei Entwickler, die nicht zum Projektteam gehören, bauen je ausgehend von einem leeren Projekt mit der veröffentlichten Dokumentation den Quickstart. Das Protokoll `QuickstartRun { runId, participantIndependent, startedAt, finishedAt, outcome }` je Lauf liegt im Release-Nachweis; die Messung ist erfüllt, wenn der Median der Dauer der Läufe mit `participantIndependent = true` höchstens 30 Minuten beträgt.
2. **Fehlerkatalog:** `make usability-check` prüft, dass jeder Fehlercode der Tabellen in diesem Dokument (SPEC-009 bis SPEC-048, SPEC-120, SPEC-139) ein englischer Bezeichner ist (Muster `[A-Z][A-Z0-9_]*`) und eine Hinweiskennung (`hint`) trägt; eine Fehlerantwort trägt Code und Hinweis (SPEC-129). Zusätzlich prüft das Target per Quelltextprüfung, dass jede Fehlerstelle der Library ihren Fehler über das Fehlercode-Register erzeugt. Die Gegenprobe ist ein Fixture mit einem Code ohne Hinweis und ein Fixture mit einer Fehlerstelle ohne registrierten Code, die die Prüfung fehlschlagen lassen.

## 8. Security-Gates und Negativtests – verbindlicher Implementierungsvertrag

### SPEC-049 — Security-Review-Gate
`make threat-model-check`: prüft DFD- und Threat-IDs, gültige Referenzen, Pflichtfelder (SPEC-039), dokumentierte Review-Entscheidung und nicht akzeptierte hohe/kritische Risiken. Die maschinelle Prüfung ersetzt keine fachliche Risikoentscheidung. Quelle der ThreatRecords sind die Register in SPEC-113, SPEC-115 und SPEC-156; das Gate liest sie aus dieser Spezifikation.

### SPEC-050 — Security-Negativtests
`make security-negative-test`: ungültige Regelpakete, SoD-Verletzungen, unautorisierte Mutationen, Replay, manipulierte Connector-Daten, Zugangsdaten-Leck, Rechte-Eskalation des Connectors, nicht berechtigte manuelle Entscheidung über quarantänierte Aufträge, manipulierte OIDC-Discovery- und JWKS-Antworten, Injection über Attributwerte, unverschlüsselte Verbindung zum Ziel, Ressourcenerschöpfung und Secret-Redaction. Beide Runtimes werden mit denselben fachlichen Fixtures getestet; netzwerkbezogene Tests gelten zusätzlich für Distributed. Die Läufe gegen einen Betriebsadapter finden je ausgeliefertem Betriebsadapter-Artefakt statt und entfallen ohne ein solches Artefakt (SPEC-121 Nr. 3).

### SPEC-051 — Gemeinsamer Security-Fixture-Vertrag

Ein maschinenlesbares Fixture enthält mindestens `schemaVersion`, `testId`, `threatIds`, `requirementIds`, `runtimeScope`, `preconditions`, `attack`, `expected`, `evidence`. `expected` beschreibt `errorCode`, `mutationCountDelta`, `outboxCountDelta`, `auditExpectation`, `snapshotDigestUnchanged` und gegebenenfalls `externalEffectCountDelta`. Unzutreffende Felder müssen explizit als `notApplicable` begründet werden; `null` darf einen erwarteten Sicherheitsnachweis nicht ersetzen. Fixtures werden vor der Ausführung gegen ein versioniertes Schema validiert; unbekannte Felder werden abgelehnt. Beispiel-Fixtures werden unter `tests/security/fixtures/` abgelegt; sie sind **Spezifikationsfixtures**, keine ausführbaren Tests.

### SPEC-052 — Security-Test-Harness und Orakel

Der Runner erzeugt pro Test eine isolierte, reproduzierbare Ausgangslage mit festen IDs, fixierter Clock und deterministischem Rule-Snapshot; startet den Angriff über einen öffentlichen Driving Port beziehungsweise die echte Broker-/Servicegrenze; liest danach den autoritativen Objektzustand, Audit, Outbox, Snapshot und beobachtete Zielsystemeffekte. **Ein Fehlercode allein gilt nicht als bestanden.** Assertions prüfen alle angegebenen Zustandsdeltas, fehlende Teilmutationen, unveränderte Berechtigungen, unveränderte Snapshot-Version und Redaction. Ein nicht erreichbarer Testaufbau ist `ERROR`, kein `PASS`. Replays verwenden dieselbe Command-/Event-ID. Tests dürfen keine echten Secrets oder produktiven Zielsysteme verwenden.

### SPEC-053 — Runtime-Abdeckungsmatrix

`embedded` und `distributed` führen `SEC-01` bis `SEC-06`, `SEC-09`, `SEC-11`, `SEC-12` und `SEC-13` jeweils gegen ihre echten Adapter aus (`distributed` je ausgeliefertem Betriebsadapter-Artefakt, SPEC-121 Nr. 3); `SEC-14` bis `SEC-18` laufen je ausgeliefertem Connector (SPEC-121 Nr. 5) und `SEC-19` je ausgeliefertem OIDC-Adapter, jeweils in der Embedded Runtime und in jedem ausgelieferten Betriebsadapter-Artefakt. `SEC-07` und `SEC-08` sind für jedes ausgelieferte Betriebsadapter-Artefakt (`distributed`) verpflichtend; `SEC-10` ist ein Embedded-Supply-Chain-/Architekturreview mit prüfbarem Nachweis, **kein technisch durchführbarer Sandbox-Escape-Test**. Für Embedded wird Replay/Idempotenz zusätzlich im Rahmen von `SEC-07E` auf lokaler Outbox/Worker-Ebene geprüft. `SEC-12` prüft die Mandantentrennung der Single-Tenant-Installation (SPEC-042) und ist wie jeder Pflichtfall ein Pflichtcheck. Gemeinsame fachliche Fixtures dürfen keine Infrastrukturunterschiede verdecken.

### SPEC-054 — Gate-Stufen und Exit-Codes

| Stufe | Verbindliche Prüfung | Ergebnis bei Fehler |
|---|---|---|
| Pull Request | Threat-Model-Referenzen, Security-Impact-Record, Fixture-Schema, statische Regelpaketprüfung, schnelle Negativtests Embedded | Blockiert Merge |
| Main / Integration | Vollständige Security-Negativtests der Embedded Runtime und jedes ausgelieferten Betriebsadapter-Artefakts (SPEC-121 Nr. 3) inklusive Replay, Broker-AuthN, Persistenz und Redaction | Blockiert Release-Kandidat |
| Release | Alle Pflichtprüfungen aus Main, Risikoregister/Owner/Review aktuell, Artefakt-Provenienz mit gültiger Signatur und Attestation nach SPEC-072 (Verfahren SPEC-168, Vertrauensanker SPEC-198), Nachweise archiviert | Blockiert Freigabe |

`make threat-model-check`, `make security-negative-test`, `make security-report-check` liefern Exit-Codes nach SPEC-121 Nr. 4: **0** nur bei vollständig bestandenen, anwendbaren Checks; **1** bei verletzter Sicherheitsregel/Assertion; **2** bei ungültiger Konfiguration, fehlenden Fixtures, fehlendem Runner, Infrastrukturfehler oder unvollständigen Nachweisen. Andere Exit-Codes gelten als Gate-Fehler. Ein `SKIPPED`, `BLOCKED`, `ERROR`, `UNKNOWN` oder fehlendes Resultat eines Pflichtchecks blockiert; optionale Checks müssen vorab explizit als optional definiert sein. Eine befristete Risikoakzeptanz ist **keine** automatische Umwandlung fehlgeschlagener Tests in `PASS`.

### SPEC-055 — Security-Report und Provenienz

Pro Test erzeugt der Runner JUnit XML **und** einen JSON-Bericht nach `tests/security/report.schema.json`. Pflichtfelder: `schemaVersion`, `runId`, `commit`, `artifactDigest`, `runtime`, `runtimeDelivery`, `connectorDelivery`, `testId`, `threatIds`, `status`, `startedAt`, `durationMs`, `assertions`, `evidenceRefs`, `toolVersion`. Zulässige Status: `PASS`, `FAIL`, `ERROR`, `BLOCKED`, `SKIPPED`. `runtimeDelivery` (Abbildung Runtime → Wert) und `connectorDelivery` (Abbildung Zielkennung → Wert) tragen je `DELIVERED` oder `NOT_DELIVERED` (SPEC-121 Nr. 3 und Nr. 5); `NOT_DELIVERED` ist ein Merkmal, kein Status. Der Report-Checker validiert Schema, Testvollständigkeit, referenzierte Bedrohungen, zu erwartende Runtime-Abdeckung, Duplikate und Artefaktbindung. Belege enthalten keine Secrets; die CI archiviert Reports mit unveränderlicher Build-ID. JUnit-XML ist für Anzeige/CI-Integration, JSON ist der autoritative Maschinenvertrag.

### SPEC-056 — Risikoakzeptanz und Ausnahmeregel

Eine Ausnahme ist ein versionierter `RiskAcceptance`-Record mit `threatId`, `scope`, `reason`, `approver`, `approvedAt`, `expiresAt`, `compensatingControls`, `evidenceRefs` und `reviewId`. Der Genehmiger muss unabhängig vom Autor der betroffenen Änderung sein und die Freigaberolle besitzen. Abgelaufene, nicht signierte/nicht authentisierte oder nicht zuordenbare Ausnahmen blockieren. Eine Ausnahme kann **nur** einen ausdrücklich akzeptierten Restrisikobefund behandeln, nicht fehlende Tests, Schemafehler oder eine fehlende Security-Impact-Prüfung. Genehmigungsrolle ist der Security Owner, die maximale Gültigkeit führt SPEC-194 (SPEC-202).

### SPEC-057 — Security-Testkatalog und erwartete Orakel

| Test | Threat | Angriff / Fixture | Erforderliches Orakel | Runtime |
|---|---|---|---|---|
| SEC-01 | THR-001 | (a) Gefälschter Principal bzw. fehlende Authentisierung; (b) Principal ohne Berechtigung sendet einen Schreib-Command mit veralteter erwarteter Version | (a) Am tokenverarbeitenden Driving Adapter `TOKEN_REJECTED` (REST: 401), bei der In-Process-API `ACCESS_DENIED`; (b) `ACCESS_DENIED` (REST: 403), nie `OBJECT_VERSION_CONFLICT`; in beiden Fällen Objekt-/Audit-Mutationszustand unverändert, keine Outbox | beide |
| SEC-02 | THR-002 | Ein Byte am veröffentlichten Paket ändern; signierte Felder des Freigabenachweises (Principal, `approvedAt`) ändern; Freigabe mit widerrufenem Schlüssel; Aktivierung einer älteren Version ohne neue Freigabe | `RULE_PACKAGE_INTEGRITY_FAILED`, aktiver Digest unverändert, keine Auswertung des Pakets; die ältere Version ohne neue Freigabe: `RULE_PACKAGE_NOT_APPROVED` | beide |
| SEC-03 | THR-003 | Privilegierte Änderung mit anschließendem Audit-Fehler | gesamter Commit scheitert; Objekt/Outbox unverändert; erfolgreicher Pfad besitzt korrelierbaren Audit | beide |
| SEC-04 | THR-004 | Test-Canary als Secret in Eingabe | Canary fehlt in Logs/Traces/Decision Traces/Reports, fachlicher Audit nur autorisiert lesbar | beide |
| SEC-05 | THR-005 | Deterministische Fixtures: (a) Regel überschreitet `maxSteps` oder `maxDepth`; (b) Verdopplungskette (`concat` über 32 Ebenen auf einem Textwert von 1 KiB); (c) Eingabe über `maxInputBytes`; zusätzlich (d) Regel überschreitet `maxDuration` | (a) bis (c) `EVALUATION_BUDGET_EXCEEDED`, in jeder Runtime mit demselben Ergebnis; (d) `EVALUATION_TIMEOUT` ohne Paritätsanspruch; in allen Fällen keine Teilmutation, kein Outbox-Effekt | beide |
| SEC-06 | THR-006 | Ersteller versucht eigene privilegierte Freigabe | `RULE_PACKAGE_NOT_APPROVED`, kein veröffentlichter Digest-Wechsel | beide |
| SEC-07 | THR-007 | Dasselbe Event doppelt zustellen | genau ein fachlicher Effekt und eine logisch eindeutige Verarbeitung | distributed |
| SEC-07E | THR-007 | Lokalen Outbox-Auftrag nach Crash erneut ausführen | genau ein fachlicher Effekt trotz Wiederaufnahme | embedded |
| SEC-08 | THR-008 | Service ohne gültige Identität am Broker | Deny vor Verarbeitung; kein fachlicher Effekt | distributed |
| SEC-09 | THR-009 | Ungültiges Connector-Attribut einschleusen | Schemafehler, keine unerlaubte Mutation oder Folgeprovisionierung | beide |
| SEC-10 | THR-010 | Untrusted Dependency im Embedded Host nachweisen | Supply-Chain-/Dependency-Gate verweigert Freigabe; keine JVM-Sandbox behauptet | embedded (Review/Gate) |
| SEC-11 | THR-011 | Schreibversuch außerhalb autoritativer UnitOfWork | DB-Rechte verweigern Write oder Architektur-Gate weist Umgehung nach | beide |
| SEC-12 | THR-012 | Zugriff eines Principals einer Installation auf eine andere Installation; Kontext mit abweichendem und Kontext ohne `tenantScope` bei konfiguriertem Mandanten | Zugriff verweigert (`ACCESS_DENIED`) in allen drei Fällen, kein Datenleck, keine Mutation, kein Event in der fremden Installation | beide |
| SEC-13 | THR-003 | Änderung und Löschung eines bestehenden Audit-Ereignisses über den Anwendungspfad, auch eines Ereignisses mit abgelaufener Aufbewahrung; Lauf des Aufbewahrungsverfahrens mit einem abgelaufenen und einem nicht abgelaufenen Ereignis | `AUDIT_EVENT_IMMUTABLE`; Ereignis unverändert; der Versuch ist als Audit-Ereignis erfasst; das Verfahren entfernt nur das abgelaufene Ereignis, das andere bleibt unverändert, und der Lauf ist als `AUDIT_RETENTION` erfasst (SPEC-123); ein nachträglich geänderter, entfernter oder eingefügter Eintrag am Speicher (vor dem jüngsten Prüfpunkt) bricht die Kette bzw. widerspricht einem Prüfpunkt, und die Prüfung meldet ihn; nach einem Lauf des Aufbewahrungsverfahrens besteht die Prüfung für die verbleibenden Ereignisse ohne Befund, und eine Entfernung ohne Prüfpunkt des Verfahrens wird gemeldet (SPEC-123) | beide |
| SEC-14 | THR-019 | Test-Canary als Zugangsdatum des Connectors, als Text in einer Zielantwort bzw. Fehlermeldung und als Attributwert des Zielobjekts; Weiterleitung (3xx) der HTTP-basierten Ziele und LDAP-Referral auf einen nicht zugelassenen Server | Canary fehlt in Auftrag, Audit-Ereignis, Logs, Traces, Berichten und Fehlerantworten; die Weiterleitung bzw. der Referral wird nicht verfolgt, der Auftrag endet `QUARANTINED` mit `SCOPE_VIOLATION`, und an den nicht zugelassenen Server werden keine Zugangsdaten gesendet | beide (je ausgeliefertem Connector) |
| SEC-15 | THR-020 | Auftrag mit Zielrolle, Zielgruppe oder Policy außerhalb der Positivliste, mit der technischen Identität des Connectors als Subjekt (SCIM, Keycloak, LDAP, Cloud- und Infrastruktur-Ziele, JDBC) und mit nicht vorhandener Rolle bzw. Policy | `QUARANTINED` mit `PRIVILEGE_EXCEEDED` bzw. `TARGET_DEFINITION_MISSING`; im Ziel keine neue Definition, keine Rechteänderung der Connector-Identität, keine Zuordnung; die Wiederaufnahme eines Auftrags mit `PRIVILEGE_EXCEEDED` wird mit `PROVISIONING_RESUME_REJECTED` abgewiesen, das Verwerfen ist zulässig | beide (je ausgeliefertem Connector) |
| SEC-16 | THR-021 | Injection-Payloads in Attributwerten und in Bezeichnern aus Zielantworten (Anweisung, Suchfilter, Distinguished Name, SCIM-Filter, PATCH-Pfadfilter, `id` im URL-Pfad) | Werte erscheinen im Anweisungs- bzw. Filterjournal nur als gebundene oder maskierte bzw. prozentkodierte Werte und werden unverändert als Daten gespeichert oder abgelehnt; Bezeichner stammen nicht aus der Eingabe; kein zusätzlicher Effekt im Ziel | beide (je ausgeliefertem Connector) |
| SEC-17 | THR-022 | Ziel nur ohne erzwingbare Transportabsicherung erreichbar; Weiterleitung auf eine Verbindung mit niedrigerer Transportsicherheit | Verbindung nicht aufgebaut, keine Zugangsdaten gesendet, `TRANSPORT_NOT_SECURED`, kein Rückfall auf unverschlüsselt | beide (je ausgeliefertem Connector) |
| SEC-18 | THR-023 | Wiederaufnahme und Verwerfen eines quarantänierten Auftrags durch einen Principal ohne ausdrückliche Berechtigung | `ACCESS_DENIED`; Auftrag bleibt `QUARANTINED`, Versuchszähler unverändert, keine Zielwirkung; das Ereignis `PROVISIONING_DECISION` mit `REJECTED` ist erfasst (SPEC-123) | beide (je ausgeliefertem Connector) |
| SEC-19 | THR-024 | Discovery-Dokument mit abweichendem `issuer`; `jwks_uri` auf einen nicht konfigurierten Host; Weiterleitung auf einen anderen Host; Folge von Tokens mit unbekanntem `kid` | Dokument bzw. Schlüssel werden verworfen, bereits geladene Schlüssel gelten im Rahmen von `JWKS_CACHE_TTL` weiter; ein Token, das nur mit verworfenen Schlüsseln prüfbar wäre, wird mit `TOKEN_REJECTED` abgewiesen; keine Mutation; Abrufe erfolgen höchstens im Abstand `JWKS_UNKNOWN_KID_MIN_INTERVAL` | beide (je ausgeliefertem OIDC-Adapter) |

`SEC-03` benötigt getrennte Nachweise für erfolgreichen Audit-Pfad und Rollback bei Audit-Persistenzfehler. `SEC-04` sucht Canary in **allen** gesammelten Exporten, auch Fehlerlogs. `SEC-10` ist eine Policy-Prüfung und kann die Sicherheit beliebigen JVM-Codes nicht garantieren. Als Beispiele unter `tests/security/fixtures/` sind vorzusehen und konkretisieren `SEC-01`, `SEC-02`, `SEC-06` und `SEC-07` exemplarisch (`SEC-01` mit beiden Angriffsvarianten); jeder Testfall ohne ausführbare Implementierung hat den Status `NOT_IMPLEMENTED` (SPEC-121 Nr. 2) und darf nicht als abgedeckt markiert werden.

### SPEC-058 — Abnahmekriterien und Review-Grenzen

Ein Security-Gate gilt nur dann als technisch nachgewiesen, wenn die ausführbare Implementierung, ein reproduzierbarer CI-Lauf und ein schema-validierter Report für denselben Commit/Artefakt-Digest vorliegen. Dokumentenchecks prüfen nur die **Konsistenz der Spezifikation**. Ein Security-Gate ohne ausführbare Implementierung hat den Status `NOT_IMPLEMENTED` und ist nicht grün (SPEC-121 Nr. 2). Hohe/kritische offene Bedrohungen dürfen nicht stillschweigend als mitigiert gelten. Die Gate-Schwellenwerte gibt der Security Owner frei (SPEC-202).

### SPEC-202 — Rollen und Freigaben
1. **Security Owner:** Die Rolle `security-owner` hat eine benannte Vertretung; die Besetzung führt die Berechtigungskonfiguration des Repositories, nicht dieses Dokument. Der Security Owner ist Owner aller Einträge der Risikoregister (SPEC-113, SPEC-115, SPEC-156) und bewertet nach SPEC-114, besetzt die Allowlist der Freigeber-Schlüssel (SPEC-185), genehmigt Ausnahmen und Risikoakzeptanzen (SPEC-056, SPEC-071) und verantwortet die Policy der Keycloak-Anbindung (SPEC-095).
2. **Release-Manager:** Die Rolle `release-manager` hat eine benannte Vertretung und verantwortet die Freigabe eines Release.
3. **Inkompatible Releases:** Die Freigabe eines Release mit bewusst inkompatiblem API-Bruch erteilen Release-Manager und Security Owner gemeinsam; `approvedBy` (SPEC-079) trägt beide, und fehlt einer, blockiert das Gate.
4. **Ausnahmen:** Eine Ausnahme oder Risikoakzeptanz gilt höchstens `EXCEPTION_MAX_DURATION` (SPEC-194) und ist einmal verlängerbar; eine zweite Verlängerung wird abgewiesen. Genehmiger und Antragsteller sind verschiedene Principals.
5. **Freigabeschwelle:** Ein Restrisiko der Stufe hoch oder kritisch blockiert die Freigabe ohne Risikoakzeptanz (SPEC-114 Nr. 4); die Einstufung `inherentRisk` je Bedrohung trifft der Security Owner, `residualRisk` folgt der Regel in SPEC-039.

## 9. End-to-End-Teststrategie und ausführbare Verträge

Technische Ausführung von [`LH-FA-22`](lastenheft.md#lh-fa-22--end-to-end-tests-für-embedded-runtime-und-betriebsadapter) und [`LH-FA-23`](lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e).

### SPEC-083 — E2E-Szenarioformat

Ein versioniertes JSON-Fixture enthält `schemaVersion`, `scenarioId`, `requirementIds`, `runtimeScope`, `setup`, `steps`, `expected`, `timeoutMs` (Standard: die Deadline der Szenarioklasse, SPEC-175, SPEC-209) und `evidence`. Jeder Schritt nennt einen öffentlichen Driving-Port-Command oder eine kontrollierte Fault-Injection-Aktion. `expected` enthält mindestens `objectState`, `decisionTrace`, `processState`, `audit`, `outbox`, `snapshotVersion` und `externalEffects`; unzutreffende Felder müssen begründet als `notApplicable` markiert sein. Fixture-Schema und Beispiele sind unter `tests/e2e/` abzulegen. Testfälle dürfen keine IAM-Fachobjekte voraussetzen.

### SPEC-084 — E2E-Runner und Orakel

Ein gemeinsamer Runner lädt **dasselbe** Fixture in `embedded` und in jedes ausgelieferte Betriebsadapter-Artefakt; Runtime-Adapter (`embedded` und je ausgeliefertem Betriebsadapter-Artefakt `distributed`, SPEC-121 Nr. 3) starten reale Framework-Komponenten und kontrollierte Testdoubles nur an externen Systemgrenzen. Der Runner vergleicht kanonisierte fachliche Zustände, stabile Decision-Trace-Felder, Audit-Korrelation, Outbox-/Prozesszustände und externe Effektjournale. Nicht verglichen werden technische IDs, Uhrzeiten, interne Nachrichtenreihenfolgen oder Transportdetails, sofern sie keine fachliche Invariante darstellen. Jeder Test startet aus isoliertem Seed-Zustand mit fixierter Clock und gepinnter Regelversion.

### SPEC-085 — Verbindlicher Framework-E2E-Katalog

| ID | Ablauf | Fachliches Orakel | Runtimes |
|---|---|---|---|
| E2E-001 | Objekttyp als Metadaten veröffentlichen, dann generisches Objekt anlegen | Ohne Änderung von Anwendungscode und ohne neues Deployment: Instanz gegen den Snapshot validiert, mit Schema-Version gespeichert; Zustand, Audit und Outbox konsistent | beide |
| E2E-002 | Abhängiges Attribut ändern | Deterministische Neuberechnung und Decision Trace | beide |
| E2E-003 | Regelpaket veröffentlichen | SoD, Digest, atomare Aktivierung, Ablehnung bei Manipulation | beide |
| E2E-004 | Prozess mit einer idempotenten Activity ausführen, die einen externen Effekt an einem kontrollierten Zielsystem der Beispieldomäne auslöst | Statusübergänge der Prozessinstanz (SPEC-124) sowie genau erwartete Wirkung am Zielsystem; Provisionierungsaufträge sind IAM-Fachobjekte und stehen in den Host-E2E (SPEC-155) | beide |
| E2E-005 | Crash nach Commit, Wiederanlauf und Replay | Keine verlorene oder doppelte fachliche Wirkung | beide |
| E2E-006 | Unberechtigter Command, auch mit veralteter erwarteter Version | `ACCESS_DENIED` statt `OBJECT_VERSION_CONFLICT`, keine Mutation, keine Outbox, keine Zielwirkung | beide |
| E2E-007 | Konkurrierende Objektversionen | Konflikt statt stillem Lost Update | beide |
| E2E-008 | Snapshot-Wechsel während Auswertung; gepinnter Snapshot fehlt lokal | Laufender Request bleibt an alte Version gebunden; fehlt der Snapshot, Abbruch mit `RULE_SNAPSHOT_UNAVAILABLE` vor jeder Mutation | beide |
| E2E-009 | Audit und Telemetrie | Audit vollständig, keine Secrets in Traces/Logs | beide |
| E2E-010 | Zugriff über Installationsgrenzen: zwei getrennte Installationen A und B, ein Principal nur in A berechtigt | Zugriff auf B verweigert; kein Datenleck, keine Mutation, kein Ereignis in B | beide |

Die Szenarien E2E-001 bis E2E-010 sind verbindliche Zielabdeckung. Die Szenarien laufen mit mindestens einer Beispieldomäne ohne IAM-Bezug; sie trägt den Nachweis der zweiten Beispieldomäne ([`LH-RB-04`](lastenheft.md#lh-rb-04--eigenständiger-framework-kern)). UI-/IAM-JML-Szenarien werden separat in der Host-Anwendung gepflegt.

### SPEC-086 — Testumgebung und Runtime-Matrix

`embedded`: Host-Testanwendung in einer JVM, echte Testdatenbank (PostgreSQL, SPEC-187)/Transaktion, lokaler Outbox-Worker und kontrolliertes Connector-Zielsystem; **kein** Kubernetes, Kafka oder Temporal. `distributed`: echte Services mit Broker (Kafka), Datenbank (PostgreSQL), Workflow-Engine (Temporal) und Worker in reproduzierbarer Containerumgebung (SPEC-187); Kubernetes-Deployment zusätzlich mit Kind/k3d oder gleichwertiger Umgebung. Externe Systeme werden über kontrollierte HTTP-/Event-Testdoubles mit Effektjournal abgebildet. Tests isolieren Schemas/Topics/Namespaces und löschen Daten nach Lauf; produktive Credentials/Zielsysteme sind ausgeschlossen.

### SPEC-087 — Asynchronität, Fehler und Recovery

Der Runner pollt fachliche Zustände mit monotoner Deadline (`TEST_DEADLINE_BUDGET` bzw. der Deadline der Szenarioklasse, SPEC-175, SPEC-209) und konfigurierbarem Backoff (`TEST_POLL_BACKOFF`, SPEC-176); keine fixen `sleep()`-Wartezeiten als Synchronisationsmechanismus. Crash-Fixtures definieren exakt den Fehlerpunkt (vor Commit, nach Commit/vor Zustellung, während Consumer-Verarbeitung). Ein Timeout, nicht erreichbare Infrastruktur oder nicht beobachtbarer Zustand ist `ERROR`, nicht `PASS`. Wiederholungen dürfen fachliche Effekte nicht verdoppeln. Fault Injection muss reproduzierbar und vom Test orchestriert sein.

### SPEC-088 — CI-Stufen, Make-Targets und Exit-Codes

| Stufe | Verpflichtende Tests | Gate |
|---|---|---|
| Pull Request | `make e2e-embedded` mit gekennzeichnetem Smoke-Subset | Merge blockieren bei Fehler |
| Main/Integration | `make e2e-embedded`, `make e2e-distributed`, `make e2e-conformance` vollständige Pflichtfälle | Release-Kandidat blockiert |
| Release | Vollständige Dual-Runtime-E2E inklusive Crash/Replay, Security-Assertions, Kubernetes-Deployment-Smoke, Reportprüfung | Veröffentlichung blockiert |
| Nightly | Längere Chaos-/Last-/Resilienzläufe | Nicht automatisch grün; kein Pflichtcheck von Merge oder Release |

`make e2e-report` validiert Berichte und Abdeckungsmatrix. `make e2e-conformance` vergleicht ganze Szenarioläufe beider Runtimes über den normalisierten Ergebnis-Digest (SPEC-089); `make conformance-check` (SPEC-036) vergleicht dagegen Port-Contract- und Konformitätsfixtures und bleibt ein eigenes Gate. Der Kubernetes-Deployment-Smoke läuft in der Release-Stufe als Teil von `make e2e-distributed` und wird im Bericht getrennt ausgewiesen. Die Exit-Codes folgen SPEC-121 Nr. 4 (`1` bei Assertion-/Parity-Fehler, `2` bei Konfiguration, Infrastruktur, fehlendem Runner oder Nachweis). Sonstige Exit-Codes sind Fehler. `BLOCKED`, `SKIPPED`, `ERROR`, `UNKNOWN` oder fehlende Pflichtresultate blockieren; dokumentierte Risikoakzeptanz wandelt keinen fehlenden Test in `PASS` um. Liefert das Release kein Betriebsadapter-Artefakt aus, entfallen `make e2e-distributed` und der Teil von `make e2e-conformance`, der einen Betriebsadapter betrifft; der Bericht weist sie als `NOT_DELIVERED` aus (SPEC-121 Nr. 3).

### SPEC-089 — E2E-Reportvertrag

Pro Test und Runtime: JUnit XML sowie JSON nach `tests/e2e/report.schema.json` mit `schemaVersion`, `runId`, `commit`, `artifactDigest`, `scenarioId`, `runtime`, `runtimeDelivery`, `connectorDelivery`, `status`, `durationMs`, `assertions`, `evidenceRefs`, `toolVersion`, `normalizedResultDigest`. Der Paritätsreport vergleicht `normalizedResultDigest` und dokumentiert bei Abweichungen einen strukturierten Diff. Reports werden mit Build-ID archiviert; fehlende, doppelte oder nicht zugeordnete Resultate blockieren. Keine Secrets in Belegen. `runtimeDelivery` (Abbildung Runtime → Wert) und `connectorDelivery` (Abbildung Zielkennung → Wert über alle Ziele) sind Pflichtfelder mit den Werten `DELIVERED` oder `NOT_DELIVERED` (SPEC-121 Nr. 3 und Nr. 5); ein Bericht ohne diese Felder oder mit einem Ziel bzw. einer Runtime außerhalb der Abbildung gilt als unvollständig und blockiert. Erwartet werden die Resultate der Läufe, die das Release-Manifest als ausgeliefert ausweist; für `NOT_DELIVERED` werden keine Resultate erwartet.

### SPEC-090 — Abgrenzung und Abnahme

Framework-E2E prüfen nur generische fachliche Workflows. IAM-/IGA-spezifische Joiner-Mover-Leaver-, Antrags-, Rezertifizierungs- und UI-E2E liegen in der Host-Anwendung; sie dürfen Framework-E2E nicht ersetzen. Conformance- und Port-Contract-Tests bleiben separate Gates; E2E ersetzt weder Unit-, Port-Contract-, Security-Negativ-, ABI-, SBOM- noch Architekturprüfungen. Ein Gate ist erst **technisch nachgewiesen**, wenn Runner, isolierte Umgebung, Testdaten, Reports und reproduzierbare CI-Läufe für denselben Commit/Artefakt-Digest vorliegen. Ein Gate ohne diese Nachweise hat den Status `NOT_IMPLEMENTED` (SPEC-121 Nr. 2).

## 10. OIDC und Keycloak-Referenzintegration

Technische Ausführung von [`LH-FA-24`](lastenheft.md#lh-fa-24--providerneutrale-authentisierung) und [`LH-FA-25`](lastenheft.md#lh-fa-25--keycloak-als-optionales-provisionierungsziel).

### SPEC-091 — Inbound OIDC-Vertrauensgrenze

Nur validierte Access Tokens dürfen einen `SecurityContext` (SPEC-042) erzeugen. Geprüft werden Discovery/JWKS über zugelassene Issuer (SPEC-134), die kryptographische Signatur, `iss`, `aud`, `exp`, `nbf` und die Clock-Skew-Policy; die Toleranz ist `TOKEN_CLOCK_SKEW` (SPEC-171): Eine Uhrzeitabweichung innerhalb der Toleranz führt nicht zur Abweisung, ein abgelaufenes oder noch nicht gültiges Token außerhalb der Toleranz wird mit `TOKEN_REJECTED` abgewiesen. Zusätzlich gilt:

1. **Algorithmus-Allowlist:** Sie enthält ausschließlich die asymmetrischen Verfahren `RS256`, `PS256`, `ES256` und `EdDSA` (RSA ab 2048 Bit, Kurve P-256 oder Ed25519; je Issuer weiter einschränkbar) und wird vor der Schlüsselwahl erzwungen. `alg=none` und symmetrische Verfahren (HMAC) werden nie akzeptiert, damit ein mit dem öffentlichen Schlüssel als gemeinsames Geheimnis gebildetes Token nicht gilt.
2. **Token-Typ:** Das Token muss als Access Token ausgewiesen sein, und zwar über den `typ`-Header nach RFC 9068 (`at+jwt`), soweit der Issuer ihn setzt, sonst über eine je Issuer konfigurierte Typregel auf einem Claim. Lässt sich der Typ nicht bestimmen, wird das Token mit `TOKEN_REJECTED` abgewiesen; ID-Tokens gelten nie als API-Bearer.
3. **Schlüsselrotation:** Schlüssel stammen vom fest konfigurierten Endpunkt des Issuers und werden im Abstand `JWKS_REFRESH_INTERVAL` (SPEC-157) neu geladen; ein geladener Schlüssel gilt höchstens `JWKS_CACHE_TTL` (SPEC-158). Ein unbekanntes `kid` löst einen ratenbegrenzten Abruf aus (Mindestabstand `JWKS_UNKNOWN_KID_MIN_INTERVAL`, SPEC-159); ist der Endpunkt nicht erreichbar, bleiben bereits geladene Schlüssel bis zum Ablauf der Cache-Dauer gültig, und ein Token mit unbekanntem `kid` wird mit `TOKEN_REJECTED` abgewiesen. Ein erfolgreicher Abruf ersetzt den gesamten Schlüsselsatz: Ein im neuen JWKS fehlender Schlüssel gilt sofort nicht mehr, ein Widerruf wirkt also spätestens beim nächsten erfolgreichen Abruf (`JWKS_REFRESH_INTERVAL`), ohne erfolgreichen Abruf endet die Gültigkeit mit `JWKS_CACHE_TTL`.
4. **Discovery und JWKS als externer Datenfluss:** Der Abruf von Discovery-Dokument und JWKS ist der Datenfluss DF-17 über die Vertrauensgrenze TB-10 (SPEC-112); Bedrohung: THR-024, Negativtest: SEC-19. Der Abruf erfolgt nur beim konfigurierten Issuer und nur über TLS mit mindestens `TRANSPORT_TLS_MIN_VERSION` (SPEC-184); der `issuer` des Discovery-Dokuments muss dem konfigurierten Wert entsprechen, und `jwks_uri` muss auf den konfigurierten Host des Issuers zeigen. Weiterleitungen auf einen anderen Host oder auf niedrigere Transportsicherheit werden nicht verfolgt. Ein Dokument oder Schlüsselsatz, der eine dieser Regeln verletzt, wird verworfen; bereits geladene Schlüssel bleiben im Rahmen von Nr. 3 gültig.
5. **Transport eingehender Aufrufe:** Der REST-Driving-Adapter (TB-01) nimmt Aufrufe mit Bearer-Token nur über TLS mit mindestens `TRANSPORT_TLS_MIN_VERSION` (SPEC-184) an; eine vorgelagerte Komponente des Betreibers darf TLS terminieren, wenn sie es erzwingt. Ein Token über eine unverschlüsselte Verbindung wird nicht akzeptiert.

Fehlende oder unpassende Claims blockieren vor fachlicher Mutation. Zugelassene Issuer und Endpunkte sind fest konfiguriert. Das Lastenheft schreibt Clients keinen OAuth-Flow vor; die Referenz-Test-Clients der Integrations-E2E (SPEC-117) nutzen Authorization Code mit PKCE (Benutzerkontext) bzw. Client Credentials (Servicekontext).

### SPEC-092 — Providerneutraler SecurityContext

Der Adapter liefert den `SecurityContext` nach SPEC-042; die normalisierten Berechtigungsclaims werden als `permissions` übernommen, `issuer` und `sub` identifizieren den externen Principal, ein `tenantScope` wird nur explizit gesetzt; bei konfiguriertem Mandanten ist er Pflicht (SPEC-042). IAM-Fachautorisierung ist Aufgabe der Host-Anwendung/Policy-Ports und wird nicht aus Keycloak-Adminrollen implizit abgeleitet. Token und Secrets werden nicht persistiert oder geloggt.

### SPEC-093 — Provisioning Port und Mapping

Der Port `ProvisioningTarget` liegt im IAM-Modul `open-iam-provisioning` (SPEC-110); der generische BLF-Kern kennt weder den Port noch die Provisionierungszustände, und ein Import eines IAM-Moduls im Kern weist `ARCH-NEG-09` (SPEC-082) nach. Der Port unterstützt `readState(target)` und `apply(command)` mit typisierten, versionierten Commands/Results. Der IAM-Keycloak-Adapter mappt fachliche Entitlements und Stammdaten explizit auf Benutzer, Realm-/Clientrollen und Gruppen (SPEC-220); Rollen und Umfang des Service-Accounts legt SPEC-095 fest. Mapping ist versioniert, validiert und außerhalb der Connector-Implementierung gepflegt. Kein beliebiges Kundenscripting. Der Port-Vertrag ist `readState(target: TargetRef): TargetState` und `apply(command: ProvisioningCommand): ProvisioningResult`. Ein Zielsystemkonto trägt eine eigene, korrelierte Identität mit expliziter Realm- und Client-Referenz; Änderungen der freigegebenen Mappingdefinitionen sind auditiert (`MAPPING_CHANGE`, SPEC-123). Der gemeinsame Vertrag aller Connectoren steht in SPEC-137; für Keycloak gilt die Rechtegrenze nach SPEC-137 Nr. 8.

### SPEC-094 — Outbox, Wiederholung und Konvergenz

Mutation, Audit, Auftrag und Outbox müssen lokal atomar committen. Aufrufe des Zielsystems finden erst danach statt. At-least-once-Verarbeitung, stabile Command-IDs, begrenzte Retries/Backoff, Rate-Limit-Behandlung, Read-after-write, Reconciliation und Quarantäne für permanente Fehler. Nach unbekanntem API-Ausgang zuerst Istzustand lesen; HTTP-2xx allein genügt nicht als fachlicher Erfolg. `apply` ist nicht garantiert genau einmal wirksam: Fachliche Idempotenz entsteht aus stabilen Command-IDs, Zustandsermittlung und deterministischer Konvergenz. Zwischen der BLF-Datenbank und Keycloak gibt es keine globale Transaktion. Zustände und Übergänge des Auftrags: SPEC-119 Nr. 3; Fehlerklassen der Admin API: SPEC-135. Timeout-Budgets der Aufrufe: SPEC-162 und SPEC-163; Wiederholungsgrenze und Backoff: SPEC-165 und SPEC-166. Für die weiteren Zielfamilien gilt derselbe Ablauf (SPEC-137).

### SPEC-095 — Berechtigungs- und Mandantengrenzen

Separate minimal privilegierte technische Identitäten für Provisionierung; TLS, Secret-Management und sichere Endpunktkonfiguration. Realm-/Mandantenmapping ist explizit, nicht aus Hostnamen oder Tokenclaims stillschweigend abzuleiten. Bei fehlender Mappingentscheidung fail-closed. Das Mandantenmodell ist die Single-Tenant-Installation (SPEC-042); ein Realm ist nicht automatisch ein Mandant. **Keycloak:** Die technische Identität ist ein dedizierter Client mit Service-Account (Client Credentials), der nur die `realm-management`-Rollen trägt, die für den Konten-Lebenszyklus verwalteter Benutzer und die Zuordnung vorhandener Rollen und Gruppen nötig sind; welche Rollen das je gepinnter Keycloak-Version sind, belegt der Lauf `KC-E2E-007` (Bericht `serviceAccountRoles`, SPEC-117) und nicht diese Spezifikation. Rollen für die Konfiguration von Realm oder Clients (`manage-realm`, `manage-clients`, `manage-authorization`) trägt er nicht. Gegenstand der Provisionierung sind der Konten-Lebenszyklus verwalteter Benutzer und die Zuordnung vorhandener Realm- und Client-Rollen und Gruppen (SPEC-220); Rollen- und Gruppen-Definitionen werden nicht angelegt, geändert oder gelöscht. Die Positivliste der zuordenbaren Rollen und Gruppen steht in der Abbildung (SPEC-137 Nr. 8); zusätzlich begrenzt der Betreiber die Rechte im Ziel (SPEC-212). Die Policy der Anbindung verantwortet der Security Owner (SPEC-202).

### SPEC-096 — Authentisierungs- und Connector-Negativtests

Pflichtfälle: falscher Issuer/Audience, manipulierte Signatur, abgelaufenes Token, unzulässiger Algorithmus, manipulierte Discovery-/JWKS-Antwort (SEC-19), fremder Realm, unbekannte Realm-Zuordnung (`MAPPING_VIOLATION`), unzureichende Adminrechte, Admin-API-Antworten 401/403/429/5xx (Klassifikation: SPEC-135), Timeout nach tatsächlicher Zielwirkung, Replay, Drift und Secrets in Logs/Reports. Jede negative Assertion prüft fehlende unautorisierte Wirkung und Audit-Evidenz.

### SPEC-097 — Keycloak-Integrations-E2E

Host-spezifische Keycloak-E2E verwenden eine echte, isolierte Keycloak-Testinstanz und identische fachliche Fixtures für Embedded und jedes ausgelieferte Betriebsadapter-Artefakt. Prüfen Token-Validierung, den Konten-Lebenszyklus verwalteter Benutzer (Joiner, Änderung, Leaver, ausdrückliches Löschen), autorisierte Gruppen-/Rollenzuweisung, Entzug, Wiederholung, Recovery, Reconciliation und Zielzustand. Keine Abhängigkeit der Embedded Suite von Kubernetes/Kafka/Temporal. Szenarien `KC-E2E-001–010` stehen in SPEC-117, die familienübergreifenden Pflichtfälle `PROV-E2E-001–004` in SPEC-155. Die Keycloak-E2E sind nur für einen ausgelieferten Keycloak-Connector Pflicht; ohne ihn weist der Bericht `connectorDelivery[keycloak] = NOT_DELIVERED` aus (SPEC-121 Nr. 5).

### SPEC-098 — Veröffentlichung und Nachweise

Die Targets `make oidc-security-check`, `make keycloak-e2e-embedded`, `make keycloak-e2e-distributed` und `make keycloak-e2e-report` sind Host-/Adapter-Gates. Die Exit-Codes folgen SPEC-121 Nr. 4: 0 ausschließlich bei vollständigen PASS-Nachweisen; jede andere Rückgabe blockiert. Die Keycloak-Host-Gates ergänzen BLF-Conformance und Framework-E2E, ersetzen sie nicht; `make keycloak-e2e-distributed` entfällt ohne ausgeliefertes Betriebsadapter-Artefakt (SPEC-121 Nr. 3), und alle Keycloak-Targets entfallen ohne ausgelieferten Keycloak-Connector (SPEC-121 Nr. 5). Die Keycloak-Version wird über den Image-Digest der Testinstanz fixiert (SPEC-117); die Policy der Anbindung verantwortet der Security Owner (SPEC-202).


### SPEC-135 — Fehlerklassen der Keycloak-Admin-API
Der Connector ordnet jede Antwort der Admin API einer Klasse zu (SPEC-139); die Klassifikation wirkt in `readState` und `apply` und ändert den Port-Vertrag (SPEC-093) nicht.

| Antwort | Klasse | Verhalten |
|---|---|---|
| 429 | Temporär, ohne Zielwirkung: `CONNECTOR_RETRYABLE` | Zustand `RETRYABLE`, Backoff und Rate-Limit-Behandlung (SPEC-094, SPEC-166) |
| Timeout, 5xx, Verbindungsabbruch bei einem schreibenden Aufruf | Temporär, Ausgang unbekannt: `CONNECTOR_RETRYABLE` | Zustand `RECONCILING`: zuerst den Istzustand lesen, dann entscheiden (SPEC-119 Nr. 3) |
| Timeout, 5xx, Verbindungsabbruch bei einem lesenden Aufruf | Temporär, ohne Zielwirkung: `CONNECTOR_RETRYABLE` | Zustand `RETRYABLE` |
| 401 | Einmalige Erneuerung des Tokens der technischen Identität (SPEC-095), danach Wiederholung | Erneut 401: `CONNECTOR_PERMANENT_FAILURE` mit `CREDENTIALS_INVALID` |
| 403 | Dauerhaft (fehlende Adminrechte): `CONNECTOR_PERMANENT_FAILURE` | `INSUFFICIENT_RIGHTS`, Zustand `QUARANTINED` |
| 404 auf eine bekannte externe Kennung eines Benutzers oder einer Zuordnung | Zustand lesen | Fehlt der Benutzer auch über das Abgleichsmerkmal oder die Zuordnung beim Lesen, gilt er bzw. sie als nicht vorhanden, und der Auftrag fährt mit dem Vorab-Abgleich fort, also bei einem Benutzer mit der Anlage (SPEC-138 Nr. 3) |
| 404 auf einen in der Abbildung benannten Realm, eine Rolle oder eine Gruppe | Dauerhaft | `TARGET_DEFINITION_MISSING`; eine fehlende Rolle oder Gruppe wird nicht angelegt und nicht zugeordnet |
| 409, weil der Benutzer mit dem Abgleichsmerkmal oder die Zuordnung bereits vorhanden ist | Zustand bereits erreicht | Lesen; entspricht der Istzustand dem Sollzustand, `VERIFIED`, sonst `RECONCILING` |
| 409 wegen Eindeutigkeit eines anderen Attributs oder eines anderen Zielobjekts als dem über das Abgleichsmerkmal gefundenen | Dauerhaft | `MATCH_AMBIGUOUS` |
| Realm-Zuordnung, die die Abbildung nicht kennt | Dauerhaft, vor dem Aufruf | `MAPPING_VIOLATION`; kein Aufruf |
| Übrige 4xx (dauerhafter Validierungsfehler) | Dauerhaft: `CONNECTOR_PERMANENT_FAILURE` | `OPERATION_REJECTED`, Zustand `QUARANTINED` |

Eine 2xx-Antwort allein ist kein Erfolgsnachweis (SPEC-094).

### SPEC-220 — Keycloak: Gegenstand, Operationen und Abgleich
Technische Ausführung von [LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-optionales-provisionierungsziel) auf dem Port aus SPEC-093 und der Zustandsmaschine aus SPEC-119 Nr. 3.
1. **Gegenstand:** Der Konten-Lebenszyklus verwalteter Benutzer (Anlegen, Ändern der Stammdaten, Deaktivieren, Löschen) und die Zuordnung vorhandener Realm- und Client-Rollen und vorhandener Gruppen an diese Benutzer. Rollen- und Gruppen-Definitionen, die Konfiguration des Realms und Credentials der Benutzer sind nie Gegenstand; Passwortattribute sind nicht Teil der Abbildung.
2. **Operationen:** Die Mengen sind geschlossen (SPEC-121 Nr. 1): Benutzer suchen (nach dem Abgleichsmerkmal, seitenweise mit `first` und `max`), lesen, anlegen, Stammdaten ändern, aktivieren bzw. deaktivieren und löschen; Realm- und Client-Rollen-Zuordnungen eines Benutzers lesen, hinzufügen und entfernen; Gruppenzugehörigkeiten eines Benutzers lesen, hinzufügen und entfernen; Rollen und Gruppen der Abbildung lesen. Der Connector ruft keine andere Operation auf (SPEC-137 Nr. 8).
3. **Abgleichsmerkmal:** `username`, den der Connector nie ändert; ein im Katalog geänderter Benutzername ist ein neuer Benutzer (Joiner) und der bisherige ein Leaver. Der Vergleich ignoriert die Groß-/Kleinschreibung (SPEC-138 Nr. 7). Ein zusätzliches Abgleichsmerkmal (Attribut wie `externalId`) gilt nur, wenn die gepinnte Keycloak-Version es über das User Profile zulässt, und `KC-E2E-008` belegt das für diese Version; sonst bleibt `username` das einzige Merkmal.
4. **Verwaltet:** Ein Benutzer ist verwaltet, wenn das System seine Keycloak-`id` für ein Objekt des Katalogs führt (Auftrag, SPEC-138 Nr. 1): weil der Connector ihn angelegt oder weil er einen vorhandenen Benutzer über das Abgleichsmerkmal eindeutig zugeordnet hat. Ein Auftrag auf einen nicht verwalteten Benutzer, der ihn ändern, deaktivieren oder löschen würde, endet vor dem Aufruf dauerhaft mit `SCOPE_VIOLATION`; die Reconciliation meldet nicht verwaltete Benutzer nur (`DRIFT_REPORTED`, SPEC-138 Nr. 6). Findet die Suche über das Abgleichsmerkmal mehr als einen Benutzer, endet der Auftrag ohne Schreiben mit `MATCH_AMBIGUOUS`.
5. **Lebenszyklus:** Der Sollzustand eines Benutzers ist `ACTIVE`, `DISABLED` oder `DELETED`. Das Verlassen erzeugt `DISABLED` (`enabled = false`, reversibel); `DELETED` entsteht nur, wenn der Katalog es ausdrücklich verlangt und die Abbildung das Löschen zulässt (`allowDelete`); ohne `allowDelete` endet ein Löschauftrag vor dem Aufruf mit `MAPPING_VIOLATION`. Die Zuordnungen eines deaktivierten Benutzers bleiben erhalten, solange der Sollzustand sie nicht entzieht.
6. **Vergleich:** Verglichen werden die Stammdaten der Abbildung (etwa `username`, `enabled`, `firstName`, `lastName`, `email`), die Rollen- und Gruppenzuordnungen der Abbildung (SPEC-138 Nr. 7); Attribute außerhalb der Abbildung werden weder verglichen noch geändert.
7. **Paginierung:** Der Zielbestand wird nach SPEC-140 vollständig gelesen; die Seitengröße ist `TARGET_READ_PAGE_SIZE` (SPEC-160).

## 11. Open IAM Library-First — SPEC-099 bis SPEC-106

Technische Ausführung von [`LH-FA-26`](lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) und [`LH-FA-27`](lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-optionale-betriebsadapter).

### SPEC-099 — Primärer Consumer-Vertrag

Die IAM-/IGA-Library stellt versionierte Kotlin- und Java-verwendbare In-Process-APIs bereit. Hostanwendungen kontrollieren Bootstrap, Lifecycle, Transaktionsgrenzen und Dependency Injection. Netzwerkzugriffe sind keine Voraussetzung für den API-Einstieg.

### SPEC-100 — IAM-Modulgrenzen

Kandidaten: `open-iam-api`, `open-iam-identity`, `open-iam-access`, `open-iam-governance`, `open-iam-provisioning`, `open-iam-runtime-embedded`, `open-iam-runtime-distributed` sowie optionale Adapter. IAM-Domänenmodule dürfen auf generische BLF-Ports zugreifen, nicht umgekehrt. Die Aufteilung ist eine Kandidatenliste, keine Zusage.

### SPEC-101 — Embedded Bootstrap

Eine externe Hostanwendung verdrahtet IAM-Ports, BLF-Kern, Persistenz und Audit lokal; kein IAM-Server, HTTP, Kubernetes, Kafka, Temporal, Keycloak oder Spring ist obligatorisch. Fehlende Ports müssen mit typisiertem Fehler sichtbar werden. Embedded unterstützt dieselben fachlichen Invarianten wie Distributed.

### SPEC-102 — Optionale Server-/Distributed-Komposition

REST und Kubernetes sind Adapter/Deployment-Varianten über denselben IAM-Anwendungsfall-Ports, keine zweite fachliche Implementierung. Host-API und Remote-API müssen anhand gemeinsamer Contract-Szenarien fachlich übereinstimmen.

### SPEC-103 — IAM-BOM und Publikation

`open-iam-bom` (`packaging=pom`) verwaltet nur tatsächlich veröffentlichte eigene IAM-Artefakte eines gemeinsamen IAM-Release-Trains; kein automatisches Einbringen von Dependencies. BLF-BOM bleibt separat, IAM-BOM referenziert bzw. dokumentiert eine kompatible BLF-Version; die Policy dafür führt SPEC-200. Group-ID und Repository führt SPEC-201.

### SPEC-104 — API-, ABI- und Consumer-Gates

Kotlin- und Java-Consumer kompilieren gegen veröffentlichte Release-Kandidaten. Öffentliche APIs und binäre Kompatibilität werden gegen festgelegte Baselines geprüft; Fehler blockieren den Release. Einfache Source-Compile-Proben ersetzen keine ABI-Prüfung.

### SPEC-105 — Library-First E2E-Oracle

E2E startet eine fremde Kotlin-/Java-Hostanwendung mit IAM-Libraries und echter Testpersistenz, führt Identity- und Access-Szenarien ([LH-QA-25](lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung)) und, soweit das Release die Module Governance bzw. Provisioning veröffentlicht, deren Szenarien ohne separaten Server aus und vergleicht mit jedem ausgelieferten Betriebsadapter-Artefakt. Sicherheit, Audit, Outbox und Fehlerwiederanlauf werden überprüft.

### SPEC-106 — Dependency-, SBOM- und Security-Gates

Für IAM-JARs gelten die vorhandenen Supply-Chain-Gates sinngemäß. Dependency-Gates untersagen Rückkanten BLF→IAM und unbeabsichtigte Pflichtadapter. OIDC/Keycloak sind optional; Autorisierung verbleibt in der IAM-Anwendung. `NOT_IMPLEMENTED` ist kein PASS.

## 12. Modulmatrix, Fitness-Regeln, Threat-Register und Supply-Chain-Orakel

### SPEC-107 — BLF-Modulmatrix

Die Matrix legt den Zuschnitt fest, den jeder Release bestätigt; ein Modul erhält nicht zwingend ein eigenes öffentliches JAR. Die Abhängigkeitsrichtung je Artefakt (Spalten „Erlaubte Abhängigkeit“ und „Verboten / Bedingung“) ist dagegen normativ für die Architektur-Gates (SPEC-076, SPEC-061); die Kanten werden als Build-Regeln durchgesetzt. Die `groupId` führt SPEC-201.

| Artefakt | Schicht / Rolle | Erlaubte Abhängigkeit (Richtung) | Verboten / Bedingung | Lieferung |
|---|---|---|---|---|
| `blf-api` | Öffentliche Ports/Contracts | JDK/Kotlin Standardbibliothek | Technische Adapter, IAM | jedes Release |
| `blf-model` | Domänenneutrale Typen | `blf-api` soweit erforderlich | IAM, Framework-Adapter | jedes Release |
| `blf-rules` | Deklarative Syntax/Validierung | `blf-api`, `blf-model` | Beliebiger Kunden-Code, I/O | jedes Release |
| `blf-engine` | Auswertung/Dependencies | `blf-rules`, `blf-model`, `blf-api` | Kafka, Spring, DB-Treiber | jedes Release |
| `blf-process` | Generischer Prozesskern | `blf-api`, `blf-model` | Konkrete Workflow-Engine | jedes Release |
| `blf-catalog` | Paket-/Snapshot-Verträge | `blf-api`, `blf-model`, `blf-rules` | Remote-Transport im Kern | jedes Release |
| `blf-security` | Security-Kontext/Policies | `blf-api`, `blf-model` | IAM-Policy-Implementierung | jedes Release |
| `blf-runtime-embedded` | JVM-In-Process-Komposition | Gemeinsamer Kern, Ports | Pflicht-Kafka/Spring/Kubernetes | jedes Release |
| `blf-runtime-distributed` | Verteilte Komposition | Gemeinsamer Kern, Ports | Eigene fachliche Engine | optional |
| `blf-testing` | Testkit/Conformance | Öffentliche Test-/Runtime-APIs | Produktive Abhängigkeit auf das Testkit | optional |
| `blf-persistence-jdbc` | Optionaler DB-Adapter | Outbound-Ports und JDBC | Rückabhängigkeit des Kerns | optional |
| `blf-observability-otel` | Optionaler OTel-Adapter | Observability-Port und OTel | Pflicht für reine Kern-Auswertung | optional |
| `blf-messaging-kafka` | Optionaler Broker-Adapter | Messaging-Port und Kafka | Pflicht für Embedded | optional |
| `blf-spring-boot-starter` | Optionaler Boot-Adapter | BLF-Publikations-API und Spring | Rückabhängigkeit des Kerns | optional |
| `blf-security-oidc` | Optionaler generischer OIDC-Adapter (SPEC-109) | Security-Port und OIDC | Pflicht für den Kern; Rückabhängigkeit des Kerns | optional |
| `blf-bom` | Maven POM / Versionskatalog | Nur `dependencyManagement` | Runtime-Dependency, Drittanbieter-Pins | jedes Release |

Die Maven-Artefakte sind Publikationsmodule, nicht automatisch 1:1 Gradle-Projekte. Der generische Kern erhält keine Abhängigkeit auf IAM/IGA, Spring, Kafka, JPA oder Kubernetes; Embedded und Distributed verwenden dieselben fachlichen Port-Contracts. Welche Artefakte ein Release tatsächlich veröffentlicht, weist sein Release-Manifest aus (SPEC-059, SPEC-067). Group-ID, Basispaket und Repository führt SPEC-201; die SemVer-Politik und die Kotlin-/JDK-Supportmatrix führen SPEC-200 und SPEC-199.

### SPEC-108 — Publikationsinvarianten

1. **Ein gemeinsamer Release-Train:** Für alle in einem Release tatsächlich veröffentlichten BLF-Artefakte gilt dieselbe Version; optionale nicht veröffentlichte Artefakte stehen nicht im BOM.
2. **Ein BOM:** `blf-bom` wird als `pom` veröffentlicht und verwaltet nur eigene BLF-Koordinaten. Ein BOM allein erzwingt keine Laufzeitkompatibilität.
3. **Kein Zyklus:** Jede Build-Dependency ist gerichtet; Runtime-Module teilen dieselbe fachliche Engine.
4. **Keine Technologiekopplung:** Embedded läuft ohne Spring, Kafka, Kubernetes und separaten Service.
5. **Consumer-Probe:** Externe Gradle-/Maven-Projekte lösen den publizierten Release-Kandidaten auf und kompilieren.
6. **Release-Integrität:** Bereits publizierte Versionen werden nicht überschrieben; ABI und POM-Metadaten werden geprüft.

Einbindung (illustrativ; die Version ist ein Platzhalter, keine veröffentlichte Koordinate). Gradle:

```kotlin
dependencies {
    implementation(platform("io.github.pt9912.openiam:blf-bom:1.0.0"))
    implementation("io.github.pt9912.openiam:blf-runtime-embedded")
    implementation("io.github.pt9912.openiam:blf-persistence-jdbc")
    testImplementation("io.github.pt9912.openiam:blf-testing")
}
```

Maven:

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>io.github.pt9912.openiam</groupId>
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

`blf-security-oidc` ist ein **optionaler Kandidat** für einen generischen OIDC-Adapter; er wird nur veröffentlicht, wenn API/ABI- und Release-Gates erfüllt sind, und dann nach der Release-Train-Policy in den BLF-BOM aufgenommen. Der Keycloak-Connector ist das Publikationskandidat `open-iam-connector-keycloak` (SPEC-110), kein generisches BLF-JAR und **nicht** im BLF-BOM; er implementiert den Provisionierungsport, und die BLF-Engine hängt nicht von Keycloak ab. Die Kandidatenmatrix (SPEC-107) wird nicht rückwirkend als Liste veröffentlichter Artefakte interpretiert. Externe Keycloak-/OIDC-Bibliotheken verwaltet der BLF-BOM nicht als Drittanbieter-Dependencies. Die Connector-Kandidaten der weiteren Zielfamilien führt SPEC-110; ihre Regeln stehen in SPEC-150.

### SPEC-110 — IAM-Artefaktmatrix

Die BLF-Matrix (SPEC-107) bleibt gültig, ist aber nicht die vollständige Produktmatrix: `open-iam` stellt IAM-Fachlibraries als primäres Produkt bereit. Kein IAM-Artefakt ist ein Pflichtadapter.

| IAM-Artefaktkandidat | Zweck | Zulässige Richtung | Pflichtadapter? |
|---|---|---|---|
| `open-iam-api` | Öffentliche IAM-Ports/Use-Case-Verträge | BLF-API/Model soweit erforderlich | Nein |
| `open-iam-identity` | Identitäten/Lifecycle | IAM-API, BLF-Ports | Nein |
| `open-iam-access` | Rollen/Berechtigungen | IAM-API, BLF-Ports | Nein |
| `open-iam-governance` | Genehmigung/Rezertifizierung | IAM-API, BLF-Prozessports | Nein |
| `open-iam-provisioning` | Sollzustand, Port `ProvisioningTarget` (SPEC-093) und Provisionierungszustandsmaschine (SPEC-119 Nr. 3) | IAM-API, BLF-Ports | Nein |
| `open-iam-runtime-embedded` | In-Process-Komposition | IAM-Fachmodule und Embedded-BLF | Nein |
| `open-iam-runtime-distributed` | Optionale verteilte Komposition | IAM-Fachmodule und Distributed-BLF | Nein |
| `open-iam-server` | Optionale REST-Distribution | IAM-APIs, Adapter | Nein |
| `open-iam-connector-keycloak` | Optionales Provisionierungsziel | IAM-Provisionierungsports | Nein |
| `open-iam-connector-scim` | Optionales Provisionierungsziel SCIM 2.0 (SPEC-142) | IAM-Provisionierungsports | Nein |
| `open-iam-connector-ldap` | Optionales Provisionierungsziel LDAP (SPEC-144) | IAM-Provisionierungsports | Nein |
| `open-iam-connector-aws-iam`, `open-iam-connector-aws-identity-center`, `open-iam-connector-kubernetes`, `open-iam-connector-vault`, `open-iam-connector-azure`, `open-iam-connector-google` | Je ein Artefakt je optionalem Cloud- und Infrastruktur-Ziel (SPEC-146), damit die Client-Bibliothek eines Ziels nur in Hosts gelangt, die es nutzen | IAM-Provisionierungsports | Nein |
| `open-iam-connector-jdbc` | Optionales Provisionierungsziel Datenbank (SPEC-148) | IAM-Provisionierungsports | Nein |
| `open-iam-bom` | IAM-Versionskatalog (`pom`) | Eigene veröffentlichte IAM-Artefakte | Nein |

`blf-bom` verwaltet BLF-Artefakte, `open-iam-bom` IAM-Artefakte. Die Kompositionsrichtung ist `Host → open-iam-api → IAM-Domänenmodule → BLF-Ports/Engine → technische Driven Ports`; die Hostanwendung besitzt Lifecycle, Konfiguration, Persistenzintegration und Sicherheitskontext, und optionale REST-, Distributed-, OIDC- und Keycloak-Adapter hängen an Ports, nicht umgekehrt. Koordinaten führt SPEC-201, die BLF/IAM-Versionierungspolitik SPEC-200; alle Modulnamen sind Kandidaten. Die Connector-Artefakte der Zielfamilien werden nach der Regel in [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) ausgeliefert (SPEC-150).

### SPEC-111 — SOLID-Regelmatrix

| ID | Prinzip | Verbindliche Invariante | Nachweis | Gate |
|---|---|---|---|---|
| SOLID-SRP-01 | SRP | Modul-/Komponentenverantwortung ist dokumentiert; neue große Komponenten benötigen Designreview | DesignReview, statische Heuristiken (Kandidat Detekt) | `solid-check` + Review |
| SOLID-OCP-01 | OCP | Neue Kundenlogik wird deklarativ über Katalog/Ports ergänzt, nicht durch Connector-Entscheidungen | ARCH-NEG-07, Erweiterungsfixture | `architecture-check` |
| SOLID-LSP-01 | LSP | Adapter erfüllen denselben Port-Contract samt Fehlern, Retry und Idempotenz | ARCH-NEG-03/04, Contract-Fixtures | `contract-test` |
| SOLID-ISP-01 | ISP | Öffentliche Ports sind use-case-orientiert; breite Universal-Interfaces brauchen Review | API-Review, Kotlin-Strukturregeln | `solid-check` + Review |
| SOLID-DIP-01 | DIP | Core kennt keine konkreten Adapter/Frameworks | ARCH-NEG-01/02/09/10, Gradle-Graph, Bytecode-Prüfung (Kandidat ArchUnit) | `architecture-check` |
| SOLID-API-01 | API | Kein unautorisierter ABI-Bruch veröffentlichter Maven-Artefakte | ARCH-NEG-05, ABI-Diff | `api-compatibility-check` |
| SOLID-SUP-01 | Suppression | Kein Inline-Suppression im Quelltext (`@Suppress("...")` in Kotlin, `@SuppressWarnings("...")` in Java); Ausnahmen stehen nur in der zentralen Konfiguration des Linters, mit Begründung | Quelltext-Prüfung auf beide Annotationen; eine Bytecode-Prüfung scheidet aus, weil beide Annotationen nur im Quelltext stehen | `solid-check` |
| SOLID-EXC-01 | Ausnahme | Scope, Owner, Genehmigung und Ablaufdatum vorhanden | ARCH-NEG-06 | Alle betroffenen Gates |

Pull Request: `architecture-check`, `solid-check` und die betroffenen Fixtures von `contract-test`; Reviewpflicht bei neuen Ports, Modulen und Architektur-Ausnahmen. Release: vollständige Contracts, Embedded/Distributed-Conformance, `api-compatibility-check` sowie die Security-, SBOM- und Supply-Chain-Gates. Ein fehlender Runner, eine fehlerhafte Toolkonfiguration, eine ungültige Ausnahme oder ein nicht ausführbarer Pflicht-Test blockiert; es gibt keine grünen Platzhalter. Berichte sind JUnit XML und JSON mit Rule-ID, Fixture-ID, Modul, Status, Ausnahme und Artefaktversion.

SRP, OCP und ISP sind fachliche Entwurfsprinzipien; Größen- und Komplexitätsgrenzen sind nur Indikatoren, und die Entscheidung über fachliche Verantwortlichkeiten fällt im Review. Eine einzelne Klasse darf mehrere technische Methoden besitzen, ohne SRP zu verletzen. Kotlin-spezifische API-Änderungen berücksichtigen neben JVM-Signaturen auch Kotlin-Metadaten.

### SPEC-112 — Threat Model: Scope, Assets, Datenflüsse und Trust Boundaries

Methode ist STRIDE je Datenfluss und Trust Boundary. Die Einstufungen sind Architekturannahmen zum inhärenten Risiko, keine gemessenen Risiken; die Wirkung einer Gegenmaßnahme weist der Negativtest nach (SPEC-039); Security Owner und Freigabeverfahren führt SPEC-202. Geltungsbereich: Embedded Runtime (ein JVM-Prozess, lokale UnitOfWork/Outbox, lokale Snapshots, keine Prozessisolation zwischen eingebundenen Modulen) und Distributed Runtime (dieselbe Engine in Services, zusätzlich Broker-, Service-Identitäts- und Snapshot-Abrufgrenzen). Kundenregeln sind ausschließlich deklarativ, nicht ausführbarer Kundencode.

| Asset | Schutzbedarf |
|---|---|
| A-01 Identitäten/Berechtigungen | Vertraulichkeit, Integrität |
| A-02 Regelpakete/Metadaten | Integrität, Authentizität |
| A-03 Connector-Secrets | Vertraulichkeit |
| A-04 Provisionierungsaufträge | Integrität, Verfügbarkeit |
| A-05 Fachlicher Audit | Integrität, Nachvollziehbarkeit |
| A-06 Service-Identitäten | Authentizität |
| A-07 Verifikationsschlüssel und Issuer-Konfiguration der Tokenprüfung | Integrität, Authentizität |
| A-08 Allowlist der Freigeber-Schlüssel | Integrität, Authentizität |

| Boundary | Grenze | Gilt für |
|---|---|---|
| TB-01 | Anwender/Konfigurationsclient → Driving Adapter (API) | Beide |
| TB-02 | Host/Driving Adapter → Framework Use Case | Beide |
| TB-03 | Rule Catalog → Runtime Snapshot | Beide |
| TB-04 | Object-Komponente → persistente Daten/Outbox | Beide |
| TB-05 | Provisioning Adapter → externe Zielsysteme | Beide |
| TB-06 | Service → Service/Broker | Distributed |
| TB-07 | Integrationscode des Hosts → gemeinsame JVM | Embedded |
| TB-10 | OIDC-Adapter → Aussteller der Identitäten (Discovery, JWKS) | Beide, je ausgeliefertem OIDC-Adapter |

`TB-08` und `TB-09` (Supply Chain) stehen in SPEC-115.

| Flow | Quelle → Ziel | Boundary | Daten |
|---|---|---|---|
| DF-01 | Anwender/Konfigurationsclient → Driving Adapter | TB-01 | Commands, Regelentwürfe |
| DF-02 | Driving Adapter → Use Case | TB-02 | Verifizierter Principal-Kontext |
| DF-03 | Catalog → Engine | TB-03 | Snapshot, Digest, Freigabe |
| DF-04 | Use Case → Engine | `keine` (innerhalb des Frameworks, hinter TB-02) | Evaluierungsanfrage |
| DF-05 | Use Case → Persistenz | TB-04 | Objektmutation, Audit, Outbox |
| DF-06 | Persistenz → Worker | TB-04 | persistenter Auftrag |
| DF-07 | Connector → Zielsystem | TB-05 | technische Aktion, Lesezugriff auf den Zielbestand, Credentials |
| DF-08 | Object-Komponente → Broker | TB-06 | Event |
| DF-09 | Broker → Worker | TB-06 | Event |
| DF-10 | Catalog → Distributed Worker | TB-03/TB-06 | Snapshot |
| DF-11 | Worker → Zielsystem | TB-05 | idempotente Aktion |
| DF-17 | OIDC-Adapter → Aussteller (Discovery-Dokument, JWKS) | TB-10 | Abruf der Issuer-Konfiguration und des Schlüsselmaterials (SPEC-091 Nr. 4) |

`TB-07` (Embedded-JVM) ist die gemeinsame Prozessgrenze zwischen Host, Integrationscode und Framework; sie lässt sich nicht durch Gradle-Modulgrenzen absichern.

### SPEC-113 — STRIDE-Risikoregister

Der Owner aller Einträge ist der Security Owner (SPEC-202). Die Spalte „Inhärentes Risiko“ nennt das Risiko ohne Gegenmaßnahme; `residualRisk` und `status` folgen SPEC-039, und `status` ist `OPEN`, bis die Gegenmaßnahme implementiert und der Negativtest bestanden ist. Kritische Risiken sind nicht stillschweigend akzeptiert. Die Negativtests stehen in SPEC-057. Die Pflichtfelder von SPEC-039 sind wie folgt belegt: `owner` ist der Security Owner; `likelihood` und `impact` sind nicht getrennt eingestuft, es gilt das inhärente Risiko der Tabelle; `reviewDate` setzt der Security Owner mit der Risikobewertung vor einem Release, und ein Eintrag ohne `reviewDate` blockiert die Release-Stufe (SPEC-054), nicht die Pull-Request-Stufe; `dfdFlowIds`, `boundaryIds` und `assetIds` stehen im Angriffsweg (Flüsse und Boundaries nach der vorstehenden Definition).

| ID | STRIDE | Angriffsweg / Asset | Scope | Inhärentes Risiko | Gegenmaßnahme | Negativtest |
|---|---|---|---|---|---|---|
| THR-001 | S | Gefälschter Principal bei DF-01/02; A-01 | Beide | Hoch | Verifizierter Kontext, Autorisierung im Use Case | SEC-01 |
| THR-002 | T | Manipulierter Snapshot bei DF-03/10, manipulierte Allowlist der Freigeber-Schlüssel, Rollback auf ein älteres, gültig signiertes Paket; A-02/08 | Beide | Kritisch | Digest, autorisierte Freigabe über signiertes Tupel, immutable Snapshot, auditierte Allowlist mit Gültigkeit und Widerruf, Downgrade-Regel (SPEC-041, SPEC-185) | SEC-02 |
| THR-003 | R | Bestreiten privilegierter Änderung; Manipulation des Audit-Speichers; A-05 | Beide | Hoch | Getrennter Audit, Korrelation; Hash-Kette je Installation mit Host-signierten Prüfpunkten (täglich und je Lauf des Aufbewahrungsverfahrens, SPEC-123). Restrisiko: das Zeitfenster zwischen dem jüngsten Prüfpunkt und der Prüfung (Neuberechnung oder Abschneiden des Kettenendes durch einen Angreifer mit Schreibzugriff auf den Speicher); das Intervall ist konfigurierbar (SPEC-193) | SEC-03, SEC-13 |
| THR-004 | I | Secrets in OTLP/Decision Trace; A-03 | Beide | Hoch | Redaction, Zugriffskontrolle, separater Audit | SEC-04 |
| THR-005 | D | Ressourcenerschöpfung durch komplexe Regeln, auch durch exponentiell wachsende Zwischenwerte; A-04 | Beide | Hoch | Deterministische Grenzen MaxSteps/Depth/InputBytes/ValueBytes, Laufzeitgrenze MaxDuration als Schutz des Hosts, sicherer Abbruch | SEC-05 |
| THR-006 | E | Selbstfreigabe privilegierter Regel, auch durch Änderung der Allowlist; A-01/02/08 | Beide | Kritisch | SoD über signierte Principals, explizite Freigaberechte, auditierte Allowlist (SPEC-041, SPEC-185) | SEC-06 |
| THR-007 | T/E | Replay/Duplikat von Provisionierungs-Events (Distributed: am Broker; Embedded: lokaler Outbox-Auftrag nach Crash); A-04 | Beide | Hoch | Event-Authentizität, Objektversion, Idempotenz | SEC-07 |
| THR-008 | S | Gefälschte Service-Identität am Broker; A-06 | Distributed | Hoch | mTLS oder äquivalente Service-Authentisierung, ACLs | SEC-08 |
| THR-009 | T | Manipulierte Connector-Antwort; A-01 | Beide | Hoch | Eingabevalidierung, Schema-/Typprüfung, minimale Rechte | SEC-09 |
| THR-010 | E | Bösartiger Host-Integrationscode innerhalb derselben JVM; A-01/03 | Embedded | Kritisch | Vertrauenswürdige Adapter, Supply-Chain-Kontrollen; **keine JVM-Sandbox-Garantie** | SEC-10 |
| THR-011 | T | Objektänderung außerhalb der autoritativen UnitOfWork; A-01/05 | Beide | Hoch | DB-Rollen, alleiniger Writer, Audit/Outbox-Transaktion | SEC-11 |
| THR-012 | I | Unbefugtes Lesen einer fremden Installation; A-01 | Beide | Kritisch | Single-Tenant-Installation mit eigener Persistenz je Mandant, Autorisierung und Isolation testen | SEC-12 |
| THR-024 | S/T/D | Manipulierte, umgeleitete oder überlastende Discovery-/JWKS-Antwort (abweichender `issuer`, `jwks_uri` auf fremden Host, Abruf-Flut durch unbekannte `kid`) bei DF-17; A-07 | Beide (je ausgeliefertem OIDC-Adapter) | Hoch | Issuer und Endpunkte fest konfiguriert, `issuer` und Host der `jwks_uri` geprüft, TLS, keine Weiterleitung auf andere Hosts, ratenbegrenzter Abruf (SPEC-091 Nr. 4) | SEC-19 |

### SPEC-114 — Security-Review-Prozess

1. Der Änderungsantrag nennt geänderte Assets, Datenflüsse, Rollen, Operatoren und Trust Boundaries (SPEC-040).
2. Der Security Owner bewertet STRIDE-Szenarien, Eintrittswahrscheinlichkeit, Auswirkung und Risiko.
3. Kontrollen werden auf SPEC- und SEC-Tests abgebildet.
4. Das Release-Gate blockiert fehlende Analysen sowie hohe/kritische Restrisiken ohne autorisierte, befristete Risikoakzeptanz (SPEC-056).
5. Nach der Implementierung werden die Negativtests ausgeführt und die Ergebnisse versioniert dokumentiert.

### SPEC-115 — Supply-Chain-Flüsse und Risikoregister

`TB-08` trennt Build-/CI-Identität und externes Artefakt-Repository, `TB-09` fremde Dependency-Repositories und Advisory-Daten vom vertrauenswürdigen Release-Gate.

| ID | Fluss | Trust Boundary | Angriff |
|---|---|---|---|
| DF-12 | Fremdes Dependency-Repository → Build | TB-09 | Dependency Confusion, manipuliertes Package |
| DF-13 | CI/Builder → Release-Manifest/SBOM | TB-08 | Falsche Komponentenliste oder Artefaktzuordnung |
| DF-14 | Scanner/Advisory-Quelle → Release-Gate | TB-09 | Veraltete oder manipulierte Advisory-Daten |
| DF-15 | Signatur-/Attestation-Service → Gate | TB-08 | Gefälschte Herkunft/Schlüsselkompromittierung |
| DF-16 | Gate → Maven-Repository | TB-08 | Publikation trotz FAIL, Artefakt-Austausch |

| ID | STRIDE | Angriffsweg / Asset | Scope | Inhärentes Risiko | Gegenmaßnahme | Negativtest |
|---|---|---|---|---|---|---|
| THR-013 | T | Manipulierte transitive Dependency; A-02 | Beide | Hoch | Repository-Policy, Checksums, Dependency-Verification | SC-01 |
| THR-014 | T/R | SBOM passt nicht zum JAR; A-02 | Beide | Hoch | Digest-gebundenes Manifest, SBOM-Validierung | SC-02 |
| THR-015 | I/T | Unbewertete verwundbare oder lizenzwidrige Komponente; A-02 | Beide | Hoch | Scan, Lizenzpolicy, Review und Ausnahme, tägliche Nachbewertung (SPEC-197) | SC-03, SC-07 |
| THR-016 | S/T | Gefälschte Build-Provenance oder Signatur; A-02 | Beide | Hoch | Verifizierte Attestation, Vertrauensanker | SC-04 |
| THR-017 | E/T | Bypass des Release-Gates oder abgelaufene Ausnahme; A-02 | Beide | Hoch | Fail-closed Publish-Rechte und Ausnahmeprüfung | SC-05 |
| THR-018 | D | Advisory-Snapshot fehlt oder ist veraltet, Scanner nicht ausführbar; A-02 | Beide | Hoch | ERROR statt PASS, Höchstalter des Snapshots (SPEC-073), keine Publikation | SC-06 |

Owner aller Einträge ist der Security Owner (SPEC-202); das inhärente Risiko ist hoch, und `residualRisk`, `status`, `likelihood`, `impact` und `reviewDate` sind wie in SPEC-113 belegt. Ein Eintrag fällt unter die Release-Sperre für hohe/kritische Restrisiken (SPEC-114), solange sein Negativtest keinen `PASS`-Report für den Commit hat.

Ein Framework-Release ersetzt keine SBOM einer kundenseitigen Anwendung oder ihres Containerimages. Die SBOM-Schema-Version führt SPEC-169, die Signing-Technik SPEC-168. Vertrauensanker, die Policy für Lizenzen und Schwachstellen und die Nachbewertung bereits veröffentlichter Releases nach späteren Advisories führen SPEC-195 bis SPEC-198; Ausnahmen genehmigt der Security Owner (SPEC-202).

### SPEC-116 — Supply-Chain-Negativtestorakel

Die Tests sind verpflichtende Release-Gates; die Verfahren stehen in SPEC-073 und SPEC-074.

| Test | Manipulation | Erwartetes Ergebnis |
|---|---|---|
| SC-01 | Dependency-Checksum falsch | FAIL, keine Publikation |
| SC-02 | JAR-Digest geändert oder Dependency-Graph unvollständig | FAIL, keine Publikation |
| SC-03 | Nicht akzeptierter Lizenz-/Advisory-Befund | FAIL, keine Publikation |
| SC-04 | Ungültige Attestation/Signatur | FAIL, keine Publikation |
| SC-05 | Ausnahme abgelaufen oder Gate umgangen | FAIL, keine Publikation |
| SC-06 | Advisory-Snapshot fehlt oder ist älter als `ADVISORY_MAX_AGE` (SPEC-167); Scanner nicht ausführbar | ERROR (Exit 2), keine Publikation |
| SC-07 | Neu veröffentlichtes Advisory der Schwere kritisch zu einer Komponente eines bereits veröffentlichten Releases (SPEC-197) | Der tägliche Lauf der Nachbewertung meldet binnen eines Tages einen Befund (FAIL, Exit 1) mit der Frist von 7 Tagen; ein Release mit dieser Komponente wird nicht publiziert |

### SPEC-117 — Keycloak-Integrations-E2E: Szenarien und Harness

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| KC-E2E-001 | Gültiges Access Token, erlaubte Host-Operation | SecurityContext korrekt; genau eine autorisierte Mutation |
| KC-E2E-002 | Ungültige Signatur, Issuer/Audience, Ablauf, ID-Token | `TOKEN_REJECTED` (REST: 401, SPEC-129); keine Mutation/Provisionierung |
| KC-E2E-003 | Rolle und Gruppe einem verwalteten Benutzer zuweisen und entziehen | Keycloak-Istzustand stimmt mit genehmigtem Sollzustand überein; Audit vorhanden |
| KC-E2E-004 | Timeout nach Zielwirkung und Replay | Konvergenz ohne doppelte fachliche Wirkung; Command-ID nachweisbar |
| KC-E2E-005 | 403, 429, 5xx, Ausfall und Wiederanlauf | Keine stille Erfolgsmeldung; Retry/Quarantäne und Recovery korrekt |
| KC-E2E-006 | Falsches Realm-Mapping, Drift; Teilfall fremde Installation | Fail-closed bzw. Reconciliation; keine Cross-Realm-Wirkung. Der Teilfall fremde Installation entspricht E2E-010 und SEC-12 (SPEC-053) |
| KC-E2E-007 | Rechtegrenze der technischen Identität. (a) Positivlauf: Der Service-Account trägt nur die `realm-management`-Rollen der Festlegung nach SPEC-095 und keine der Rollen `manage-realm`, `manage-clients` und `manage-authorization`; Zuweisung und Entzug einer Rolle und einer Gruppenzuordnung. (b) Negativlauf je Aufgabe: Für jede Aufgabe des Connectors (Benutzer suchen und lesen, Benutzer anlegen, Stammdaten ändern, Benutzer deaktivieren, Benutzer löschen, Rollenzuordnung ändern, Gruppenzuordnung ändern) wird ein Service-Account verwendet, dem die für diese Aufgabe nötige Berechtigung fehlt; die Rollenliste dieses Accounts bestimmt der Lauf je gepinnter Version, indem er von der Rollenliste des Positivlaufs Rollen entfernt, bis die Aufgabe an der Admin API scheitert, und der Entscheid hängt allein vom Ergebnis der Admin API ab, nicht von Annahmen über Zusammensetzung oder Vererbung von Rollen. (c) Ein Auftrag, der eine ausgeschlossene Rolle oder eine Rolle außerhalb der Positivliste zuordnen oder eine Rollen- oder Gruppen-Definition anlegen oder ändern würde. (d) Eskalation direkt am Ziel: Mit den Zugangsdaten der technischen Identität versucht der Test an der Admin API, eine Rolle außerhalb der Positivliste (auch eine Konfigurationsrolle) zuzuordnen, auch an sich selbst, in einer Testinstanz, die mit der Pflichtkonfiguration nach SPEC-212 aufgebaut ist | (a) `VERIFIED`; die effektive Rollenliste des Service-Accounts laut Admin API steht im Bericht (`serviceAccountRoles`) und entspricht der Festlegung. (b) Je Aufgabe endet der Auftrag dauerhaft mit `CONNECTOR_PERMANENT_FAILURE` und `INSUFFICIENT_RIGHTS` (403, SPEC-135), Zustand `QUARANTINED`, ohne Zielwirkung; der Bericht nennt je Aufgabe die entfernten Rollen (`requiredRolesPerTask`). (c) `PRIVILEGE_EXCEEDED` vor dem Aufruf (SPEC-137 Nr. 8), keine Zielwirkung. (d) Das Ziel verweigert den Versuch; gelingt er, ist das ein Befund (`FAIL`): Die Pflichtkonfiguration ist für diese Keycloak-Version nicht erfüllbar, und THR-020 gilt als nicht begrenzt |
| KC-E2E-008 | Joiner und Änderung: Benutzer mit Rollen und Gruppen anlegen; Stammdaten ändern; Wiederholung nach Timeout mit Zielwirkung; im Ziel bereits vorhandener Benutzer mit gleichem `username`; Zielbestand über mehrere Seiten; gegebenenfalls ein zusätzliches Abgleichsmerkmal (SPEC-220 Nr. 3) | Zielzustand durch Lesen verifiziert, Auftrag `VERIFIED` mit der `id` des Benutzers; genau ein Benutzer, kein Duplikat, der vorhandene Benutzer wird wiederverwendet und gilt danach als verwaltet; der Bericht nennt, ob ein zusätzliches Abgleichsmerkmal für die gepinnte Version belegt ist |
| KC-E2E-009 | Leaver: Deaktivieren eines verwalteten Benutzers; Löschen nur auf ausdrückliche Anforderung mit `allowDelete`; Löschauftrag ohne `allowDelete` | Nach dem Deaktivieren sind der Benutzer deaktiviert und nicht gelöscht, eine neue Anmeldung und die Erneuerung eines Tokens werden von Keycloak abgewiesen, und die Zuordnungen bleiben erhalten; gelöscht wird nur auf ausdrückliche Anforderung, danach ist der Benutzer nicht mehr vorhanden (`VERIFIED`); ohne `allowDelete` `MAPPING_VIOLATION`, keine Zielwirkung |
| KC-E2E-010 | Abgrenzung: mehrdeutiges Abgleichsmerkmal; Auftrag auf einen nicht verwalteten Benutzer (Ändern, Deaktivieren, Löschen); nicht verwalteter Benutzer im Realm bei der Reconciliation | Mehrdeutig: `QUARANTINED` mit `MATCH_AMBIGUOUS`, kein Schreiben; nicht verwalteter Benutzer: `QUARANTINED` mit `SCOPE_VIOLATION` vor dem Aufruf, der Benutzer bleibt unverändert; die Reconciliation meldet ihn als `DRIFT_REPORTED` und ändert ihn nicht |

Harness: Keycloak läuft als echter isolierter Container, dessen Image-Referenz per Digest fixiert ist (ein Tag allein ist unzulässig; weicht der aufgelöste Digest vom gepinnten ab, bricht der Lauf mit Exit 2 ab; der Wert des Digests steht in der Harness-Konfiguration, SPEC-170), mit deterministischer Realm-/Client-/Rollen-Konfiguration und ohne Produktivcredentials. Embedded nutzt lokale JVM, Datenbank, Outbox und Worker ohne Kubernetes/Kafka/Temporal; jedes ausgelieferte Betriebsadapter-Artefakt nutzt Services, Datenbank und Broker, der Kubernetes-Deployment-Smoke ist getrennt ausweisbar. Beide Runtimes verwenden dieselben fachlichen Testdaten und Assertions und vergleichen normalisierte Endzustände, Audit, Outbox und externe Wirkung. Polling arbeitet mit Deadline statt festen Sleeps; der Report ist JUnit XML plus strukturiertes JSON mit Runtime, `runtimeDelivery`, `connectorDelivery`, Commit, Artefakt-Digest, geprüfter Keycloak-Version, Digest des Keycloak-Images, der Rollenliste des Service-Accounts (`serviceAccountRoles`), den entfernten Rollen je Aufgabe (`requiredRolesPerTask`) und Evidence-Referenzen. Die Rollenliste des Service-Accounts gilt je gepinnter Keycloak-Version (SPEC-170) erst als belegt, wenn `KC-E2E-007` (a) bis (d) für sie bestanden ist. Ein fehlender Runner, übersprungene Pflichtfälle, fehlende Belege oder eine nicht verfügbare Testumgebung blockieren den Release (Targets: SPEC-098). Ohne ausgeliefertes Betriebsadapter-Artefakt entfallen die Läufe gegen einen Betriebsadapter (SPEC-121 Nr. 3); ohne ausgelieferten Keycloak-Connector entfallen alle Keycloak-E2E, und der Bericht weist `connectorDelivery[keycloak] = NOT_DELIVERED` aus (SPEC-121 Nr. 5; [LH-QA-24](lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e)). Die familienübergreifenden Pflichtfälle `PROV-E2E-001–004` (SPEC-155) gelten auch für den Keycloak-Connector.

### SPEC-118 — Library-First-Verifikation und IAM-Consumer-E2E

Die Library-First-Verifikation prüft: Architektur-Gate ohne BLF→IAM-Abhängigkeit und ohne technische Pflichtadapter in IAM-Kernmodulen; Embedded-E2E, in dem ein Host IAM-Funktionen ohne Netzwerk und ohne IAM-Server nutzt; Distributed-Parität mit identischen fachlichen Orakeln; Release-Gates für IAM-BOM, ABI, SBOM, Consumer-Smoke und Security. Das Framework-E2E (SPEC-083–090) wird um Library-First-IAM-E2E erweitert: eine externe Kotlin- und eine externe Java-Hostanwendung binden veröffentlichte IAM-JARs und das BOM ein, starten ohne IAM-Server und führen die Anwendungsfälle der veröffentlichten Module über In-Process-APIs aus (Umfang: SPEC-105; Identity und Access sind Pflicht, Governance und Provisioning nur, soweit das Release die Module veröffentlicht). Die Assertions prüfen Persistenz, Audit, AuthZ, Fehler und Wiederanlauf; ein optionaler Server-/Distributed-Lauf nutzt dieselben Orakel. Ein fehlender Runner gilt als `NOT_IMPLEMENTED`, niemals als bestanden.

### SPEC-119 — Resilienz-, Provisionierungszustands- und Ausführungsgrenzen

1. **Dauerhafte Fehler:** Asynchrone Aufträge werden mit begrenzten Wiederholungen und Backoff verarbeitet; danach gehen sie in `QUARANTINED` und werden nur durch eine autorisierte, auditierte Entscheidung wieder aufgenommen (Recalculation-Aufträge: SPEC-004 und SPEC-213; Provisionierungsaufträge: Nr. 3).
2. **Snapshot-Zugriff:** Schreibzugriffe verwenden den bei Start der Auswertung gepinnten Snapshot (SPEC-027, [LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik), Boundary); jede Runtime wertet den gepinnten Snapshot aus ihrem lokalen Bestand aus, und die Embedded Runtime lädt freigegebene Snapshots lokal. Ein Snapshot gelangt durch Abruf der freigegebenen Paketversion aus dem Katalog in den lokalen Bestand einer Runtime (Pull bei Aktivierung bzw. erstem Bedarf); die Integrität wird nach SPEC-041 und SPEC-185 geprüft, die Aktivierung gilt je Replikat, und ein Replikat ohne gepinnten Snapshot bricht nach SPEC-027 ab. Fehlt der Snapshot, bricht die Auswertung nach SPEC-027 ab.
3. **Provisionierungszustand:** Zustandsmaschine und Port liegen im IAM-Modul `open-iam-provisioning` (SPEC-110, SPEC-093). Ein Auftrag trägt genau einen Zustand aus der geschlossenen Menge `PENDING`, `IN_PROGRESS`, `RETRYABLE`, `RECONCILING`, `VERIFIED`, `QUARANTINED`, `DISCARDED`. `IN_PROGRESS` beginnt mit der Übernahme durch einen Worker und umfasst Vorprüfung, Vorab-Abgleich, `apply` und Verifikation; der Worker hält den Auftrag mit einer Lease der Dauer `ORDER_LEASE_DURATION` (SPEC-164) und verlängert sie während der Bearbeitung. Ein Fehler **vor** dem ersten schreibenden Aufruf (Vorprüfung, lesender Aufruf, Vorab-Abgleich) hat keine Zielwirkung: Er ist temporär (`RETRYABLE`) oder dauerhaft (`QUARANTINED`) und führt nie nach `RECONCILING`. Nur der unbekannte Ausgang eines schreibenden Aufrufs führt nach `RECONCILING`. Übergänge:
   - `PENDING → IN_PROGRESS`: Ein Worker übernimmt den Auftrag.
   - `IN_PROGRESS → VERIFIED`: Der gelesene Istzustand entspricht dem Sollzustand (SPEC-094).
   - `IN_PROGRESS → RETRYABLE`: Temporärer Fehler ohne Zielwirkung (etwa 429 oder ein Fehler eines lesenden Aufrufs, SPEC-135).
   - `IN_PROGRESS → RECONCILING`: Der Ausgang eines schreibenden Aufrufs ist unbekannt (Timeout, 5xx, Verbindungsabbruch), der gelesene Istzustand weicht ab, oder die Lease ist abgelaufen (Worker-Absturz).
   - `RETRYABLE → IN_PROGRESS`: Der Backoff ist abgelaufen.
   - `RECONCILING → VERIFIED`: Der Istzustand entspricht dem Sollzustand; es folgt kein weiteres `apply`.
   - `RECONCILING → IN_PROGRESS`: Der gelesene Istzustand weicht ab; ein erneutes `apply` verwendet dieselbe Command-ID.
   - `RECONCILING → RECONCILING`: Der Istzustand weicht ab, das Ziel macht Änderungen aber nur verzögert sichtbar (SPEC-138 Nr. 5), oder die Lease des lesenden Workers ist abgelaufen; der Istzustand wird erneut gelesen, bevor ein erneutes `apply` erfolgt.
   - `RECONCILING → RETRYABLE`: Der Istzustand ist wegen eines temporären Fehlers nicht lesbar.
   - `IN_PROGRESS`, `RETRYABLE` oder `RECONCILING → QUARANTINED`: ein dauerhafter Fehler (`CONNECTOR_PERMANENT_FAILURE`, SPEC-120, mit `reasonCode` nach SPEC-139), erschöpfte Wiederholungen (`RETRIES_EXHAUSTED`) oder ein nach erschöpften Versuchen abweichender Istzustand (`VERIFICATION_MISMATCH`). `QUARANTINED` ist der Fehlerstatus des Auftrags und trägt `lastReasonCode` sowie `lastErrorCode`, soweit ein Fehler des Ziels vorliegt (bei `VERIFICATION_MISMATCH` ist `lastErrorCode` ungesetzt).
   - `QUARANTINED → RECONCILING`: Wiederaufnahme durch eine autorisierte, auditierte manuelle Entscheidung; der Versuchszähler wird zurückgesetzt, und zuerst wird der Istzustand gelesen.
   - `QUARANTINED → DISCARDED`: Verwerfen durch eine autorisierte, auditierte manuelle Entscheidung; danach findet kein Zielaufruf für den Auftrag mehr statt.
   - `VERIFIED` und `DISCARDED` sind terminal. Stellt ein späterer Abgleich eine Abweichung vom Sollzustand fest (Drift), gilt die Drift-Policy `DRIFT_POLICY` (SPEC-182): Bei `RECONCILE_MANAGED` entsteht für ein verwaltetes Zielobjekt ein neuer Auftrag in `PENDING` mit neuer Command-ID, dessen Bearbeitung den Istzustand liest und bei abweichendem Istzustand über `RECONCILING` mit einem `apply` auf den Sollzustand zurückführt; die Drift wird als `DRIFT_DETECTED` auditiert (SPEC-123). Bei `REPORT_ONLY` bleibt es bei der Auditierung, es entsteht kein Auftrag. Ein Zielobjekt außerhalb der Abbildung wird nie verändert, nur als `DRIFT_REPORTED` gemeldet (SPEC-138 Nr. 6).

   **Fencing:** Die `leaseVersion` eines Auftrags steigt mit jeder Übernahme; Zustandsübergänge, Versuchszähler und Ergebnis werden nur per Compare-and-Set auf die `leaseVersion` des Workers geschrieben, und ein `apply` wird nur gesendet, solange die Lease noch mindestens `TARGET_REQUEST_TIMEOUT` (SPEC-163) gilt. Ein Worker, dessen Schreibversuch am Compare-and-Set scheitert (abgelaufene Lease, Pause, Netzpartition), verwirft sein Ergebnis und setzt keinen weiteren Zielaufruf ab; die Wirkung eines bereits gesendeten `apply` klärt der Worker, der die Lease danach übernimmt, über `RECONCILING`.

   **Wiederaufnahme aus unbekanntem Ausgang:** Jede Wiederaufnahme nach Timeout, Absturz, abgelaufener Lease oder aus der Quarantäne läuft über `RECONCILING`; ein `apply` folgt nur, wenn der gelesene Istzustand vom Sollzustand abweicht, und nie direkt aus dem unbekannten Ausgang.

   **Versuche:** Die Versuche sind von 1 bis `PROVISIONING_MAX_ATTEMPTS` (SPEC-165) nummeriert; ein Versuch ist ein Übergang nach `IN_PROGRESS`, in dem ein schreibender Aufruf abgesetzt wird. Lesende Wiederholungen (Fehler vor dem ersten schreibenden Aufruf, nicht lesbarer Istzustand) zählen nicht als Versuch, sondern gegen `PROVISIONING_MAX_READ_RETRIES` (SPEC-210); das erneute Lesen bei verzögerter Sichtbarkeit (`RECONCILING → RECONCILING`) zählt weder als Versuch noch dagegen und ist durch `TARGET_VISIBILITY_WINDOW` begrenzt (SPEC-138 Nr. 5). Gelingt der letzte zulässige Versuch, endet der Auftrag `VERIFIED` ohne Quarantäne. Scheitert er temporär oder mit unbekanntem Ausgang, ist der Auftrag nach `QUARANTINED` mit `RETRIES_EXHAUSTED` zu überführen, bei abweichendem Istzustand mit `VERIFICATION_MISMATCH`. Die Wartezeit zwischen Wiederholungen folgt `PROVISIONING_BACKOFF` (SPEC-166); ein `Retry-After` des Ziels wirkt nur nach der dortigen Formel, weil Zieldaten unvertrauenswürdig sind.

   **Manuelle Entscheidung:** Wiederaufnahme und Verwerfen sind Commands; die Policy entscheidet nach SPEC-126 (Deny-by-default). Ohne ausdrückliche Berechtigung wird die Entscheidung mit `ACCESS_DENIED` abgewiesen: Der Auftrag bleibt in `QUARANTINED`, der Versuchszähler unverändert, und der Versuch wird als `PROVISIONING_DECISION` mit `REJECTED` erfasst (SPEC-123). Eine berechtigte Entscheidung wird als `PROVISIONING_DECISION` mit `RESUMED` bzw. `DISCARDED` erfasst. Die Wiederaufnahme eines Auftrags mit `reasonCode` `PRIVILEGE_EXCEEDED` oder `SCOPE_VIOLATION` wird auch bei ausdrücklicher Berechtigung mit `PROVISIONING_RESUME_REJECTED` abgewiesen (der Auftrag bleibt `QUARANTINED`, die Ablehnung wird als `PROVISIONING_DECISION` mit `REJECTED` erfasst); zulässig sind das Verwerfen und ein neuer Auftrag mit zulässigem Inhalt. **Sammel-Wiederaufnahme:** Nach einem Ausfall des Ziels kann eine autorisierte, auditierte Entscheidung (Policy nach SPEC-126, Deny-by-default) alle Aufträge eines Ziels in `QUARANTINED` mit `reasonCode` `RETRIES_EXHAUSTED` gemeinsam wieder aufnehmen; sie erzeugt je Auftrag ein `PROVISIONING_DECISION` mit `RESUMED`, und die Aufträge verhalten sich wie bei einer Einzel-Wiederaufnahme (Zähler zurückgesetzt, `RECONCILING`, zuerst lesen). Prüfung: `SEC-18` und `PROV-E2E-003` (SPEC-155).

   **Begriffe des Lastenhefts:** Der dauerhafte Fehlerstatus ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)) ist der Zustand `QUARANTINED` mit `lastErrorCode = CONNECTOR_PERMANENT_FAILURE` und dem Audit-Ergebnis `PERMANENT_FAILURE`; die Quarantäne im Sinn des Lastenhefts ist `QUARANTINED` mit `reasonCode` `RETRIES_EXHAUSTED`, `VERIFICATION_MISMATCH` oder `MATCH_AMBIGUOUS` (Audit-Ergebnis `QUARANTINED`). Beide werden nicht automatisch weiterverarbeitet.

   Der Auftrag trägt persistiert Command-ID, Versuchszahl, Lease mit `leaseVersion`, Zielreferenz, die externe Kennung des Zielobjekts ohne Secrets (SPEC-138), versioniertes Mapping, `lastErrorCode`, `lastReasonCode` (SPEC-139) und den Nachweis des Zielzustands (SPEC-094). Nichtatomare Remote-Wirkung wird durch Istzustandsprüfung und Reconciliation behandelt.
4. **Ausführungsgrenzen deklarativer Regeln:** Regeln führen keinen Kunden-Kotlin, kein SQL, keine Shell, keine Reflection und keinen Netzwerk-I/O aus; die Evaluierung läuft unter dem Budget aus SPEC-043.
5. **Connectoren:** Sie erhalten nur die notwendigen Rechte und Secrets, und eingehende Daten gelten als unvertrauenswürdig und werden validiert.
6. **Telemetrie und Audit:** Fachlicher Audit und OTLP-Telemetrie sind getrennt; Secrets und Token erscheinen weder in Logs noch in Traces noch in Decision Traces (SPEC-029).

### SPEC-121 — Geschlossene Mengen und Ergebnisstatus

1. **Positivlisten:** Die erlaubten Step-Typen (SPEC-005), Ausdrucksfunktionen und Regeloperatoren, die erlaubten Operationen eines Regelpakets (SPEC-038), die Status von Prozessinstanzen (SPEC-124), Recalculation-Aufträgen (SPEC-004) und Provisionierungsaufträgen (SPEC-119 Nr. 3) sowie die Ursachencodes eines dauerhaften Connector-Fehlers (SPEC-139) sind geschlossene Mengen. Die Elemente der Step-Typen, Ausdrucksfunktionen, Regeloperatoren und Paketoperationen führt SPEC-186, die der übrigen Mengen die jeweils genannte Stelle; jede nicht ausdrücklich zugelassene Variante gilt als nicht erlaubt.
2. **Ergebnisstatus:** Ein Gate-Resultat trägt genau einen Wert aus `PASS`, `FAIL`, `ERROR`, `BLOCKED`, `SKIPPED`, `UNKNOWN`. `NOT_IMPLEMENTED` bezeichnet ein Gate ohne ausführbare Implementierung und zählt wie `ERROR`. Nur `PASS` ist grün; alles andere blockiert einen Pflichtcheck (SPEC-054, SPEC-088). Die Berichte aus SPEC-055, SPEC-074 und SPEC-089 verwenden diese Menge, soweit ein Wert für ihr Gate anwendbar ist.
3. **Nicht ausgeliefertes Betriebsadapter-Artefakt:** Betriebsadapter-Artefakte ([Glossar](lastenheft.md#6-glossar)) sind die Kandidaten `blf-runtime-distributed`, `open-iam-runtime-distributed` und `open-iam-server` (SPEC-107, SPEC-110). Steht keines davon im Release-Manifest oder im BOM (SPEC-067), entfallen die Läufe gegen einen Betriebsadapter ([LH-FA-11](lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-betriebsadapter)), und der Bericht weist sie mit dem Merkmal `runtimeDelivery[distributed] = NOT_DELIVERED` aus (`runtimeDelivery` ist eine Abbildung `embedded`, `distributed` → Wert); `NOT_DELIVERED` ist nur zulässig, wenn kein Betriebsadapter-Artefakt im Release-Manifest oder BOM steht. Das Merkmal ist kein Gate-Status: Es ist weder `PASS` noch `SKIPPED`, ein solcher Lauf wird nicht stillschweigend ausgelassen, und er blockiert nicht, solange die Embedded-Läufe vollständig `PASS` sind. Steht ein Betriebsadapter-Artefakt im Release-Manifest oder im BOM, sind die Läufe gegen jedes solche Artefakt Pflichtchecks, und `NOT_DELIVERED` für ein enthaltenes Artefakt ist ein Befund (`FAIL`). `runtimeDelivery` ist ein Pflichtfeld der Berichte (SPEC-055, SPEC-089).
4. **Exit-Codes aller Gates:** `0` = bestanden (nur bei `PASS`), `1` = Befund (`FAIL`, `BLOCKED`, `SKIPPED`, `UNKNOWN` eines Pflichtchecks), `2` = Werkzeugfehler (`ERROR`, `NOT_IMPLEMENTED`, ungültiger Prüfaufbau, fehlender Runner oder Nachweis). Andere Exit-Codes sind Gate-Fehler. Einzelne Gates schärfen nur den Auslöser, nicht die Bedeutung der Codes.
5. **Nicht ausgeliefertes Ziel:** Einheit der Lieferung ist das Ziel; „Familie“ ist nur ein Gliederungsbegriff dieser Spezifikation. Zielkennungen sind `keycloak`, `scim`, `ldap`, `aws-iam`, `aws-identity-center`, `kubernetes`, `vault`, `azure`, `google` und `jdbc:<Produkt>` (etwa `jdbc:postgresql`). Welche Ziele ausgeliefert werden, benennt die Lieferumfang-Erklärung des Auftraggebers bei der Release-Abnahme ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)); das Release-Gate prüft sie gegen das Release-Manifest (SPEC-067): Ein benanntes Ziel ohne Connector-Artefakt bzw. ohne Eintrag in `deliveredTargets` und ein Connector-Artefakt für ein nicht benanntes Ziel sind je ein Befund (`FAIL`). Der Bericht führt `connectorDelivery` als Abbildung Zielkennung → `DELIVERED` | `NOT_DELIVERED` über alle Ziele; `NOT_DELIVERED` ist nur zulässig, wenn das Artefakt des Ziels nicht im Release-Manifest oder BOM steht ([LH-QA-24](lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) für Keycloak, [LH-QA-27](lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e) bis [LH-QA-30](lastenheft.md#lh-qa-30--reproduzierbare-datenbank-integrations-e2e) für die weiteren Ziele). Für ein Ziel mit `NOT_DELIVERED` entfallen seine Integrations-E2E (SPEC-117, SPEC-151 bis SPEC-154), und es werden keine Resultate erwartet; die Abbildung ist sein Nachweis. Das Merkmal ist kein Gate-Status: Es ist weder `PASS` noch `SKIPPED`, ein solcher Lauf wird nicht stillschweigend ausgelassen, und er blockiert nicht. Für ein Ziel mit `DELIVERED` sind seine E2E für die Embedded Runtime und für jedes ausgelieferte Betriebsadapter-Artefakt Pflichtchecks; ein fehlendes, doppeltes oder nicht zugeordnetes Resultat blockiert (SPEC-089), und `NOT_DELIVERED` für ein im Release-Manifest enthaltenes Ziel ist ein Befund (`FAIL`). Das gilt für den Keycloak-Connector ebenso wie für die Ziele aus SPEC-142 bis SPEC-149.

### SPEC-122 — Logische Komponenten

Die Komponenten Metadata, Object, Calculation, Process, Provisioning und Policy sind **logische** Komponenten; Provisioning gehört zum IAM-Modul `open-iam-provisioning` (SPEC-110), die übrigen zum BLF. Embedded betreibt sie im selben Prozess; die Aufteilung auf Services ist in der Distributed Runtime Sache des Betriebs. Fachliche Autorisierung ist Aufgabe der Policy-Ports (SPEC-092). Welche Provisionierungsziele ein Release ausliefert, folgt der Regel der Anforderung ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung), [LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-optionales-provisionierungsziel)); Zielsysteme sind Connector-spezifisch; der gemeinsame Vertrag und die Zielfamilien stehen in SPEC-137.

## 13. Provisionierungsziele: Connector-Vertrag und Zielfamilien

Technische Ausführung von [LH-FA-28](lastenheft.md#lh-fa-28--scim-20-als-optionales-provisionierungsziel) (SCIM), [LH-FA-29](lastenheft.md#lh-fa-29--ldap-als-optionales-provisionierungsziel) (LDAP), [LH-FA-30](lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-optionale-provisionierungsziele) (Cloud- und Infrastruktur-Ziele) und [LH-FA-31](lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-optionales-provisionierungsziel) (JDBC) auf dem Port aus SPEC-093 und der Zustandsmaschine aus SPEC-119 Nr. 3; Keycloak ([LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-optionales-provisionierungsziel)) bleibt in §10 festgelegt. Die Zielfamilien sind optionale Provisionierungsziele und kein Pflichtziel ([LH-RB-08](lastenheft.md#lh-rb-08--scim-20-standard) bis [LH-RB-11](lastenheft.md#lh-rb-11--jdbc-als-zugriffsschnittstelle-der-datenbank-ziele)). Welche Connectoren ein Release ausliefert, folgt der Regel in [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) und SPEC-121 Nr. 5; Zielprodukte, Versionen, Authentisierungsverfahren zum Ziel und Testumgebungen führt der jeweilige Abschnitt der Zielfamilie.

### SPEC-137 — Gemeinsamer Connector-Vertrag
1. **Rolle:** Ein Connector einer Zielfamilie ist ein Driven Adapter, der den Port `ProvisioningTarget` (SPEC-093) für genau eine Zielfamilie implementiert. Das System ist ausschließlich Client des Ziels; es stellt keinen Endpunkt des Zielprotokolls bereit.
2. **Zustandsmaschine:** SPEC-119 Nr. 3 gilt unverändert für alle Zielfamilien. Eine Zielfamilie legt nur fest, welche Antwort des Ziels in welche Fehlerklasse fällt (SPEC-139).
3. **Ablauf:** Mutation, Audit, Auftrag und Outbox werden lokal atomar gespeichert; Zielaufrufe erfolgen erst danach (SPEC-094). Eine globale Transaktion mit dem Ziel gibt es nicht.
4. **Abbildung:** Die Abbildung fachlicher Entitlements auf Zielobjekte ist versioniert, validiert und außerhalb der Connector-Implementierung gepflegt; ihre Änderung ist auditiert (`MAPPING_CHANGE`, SPEC-123). Sie ist deklarative Konfiguration, kein Kundencode, und enthält keine Entscheidungslogik (`ARCH-NEG-07`, SPEC-082).
5. **Least Privilege:** Je Ziel gibt es eine eigene technische Identität mit nur den Rechten, die die Abbildung braucht (SPEC-095, SPEC-119 Nr. 5).
6. **Port-Contract:** Jeder Connector besteht die Port-Contract-Fixtures (SPEC-078) einschließlich der Fehlerfälle aus SPEC-139 und der familienübergreifenden Pflichtfälle `PROV-E2E-001` bis `PROV-E2E-004` (SPEC-155).
7. **Abgrenzung zu Keycloak:** Der Keycloak-Connector erfüllt diesen Vertrag; seine Fehlerklassen stehen in SPEC-135.
8. **Rechtegrenze:** Für alle Zielfamilien einschließlich Keycloak wird eine Rolle, Gruppe, Policy oder ein Privileg nur zugeordnet, wenn die versionierte Abbildung sie in der Positivliste der zuordenbaren Zielobjekte nennt; das Subjekt einer Zuordnung ist nie die technische Identität des Connectors. Ein Verstoß endet vor dem Aufruf dauerhaft mit `PRIVILEGE_EXCEEDED` (SPEC-139); die Wiederaufnahme eines solchen Auftrags ist ausgeschlossen (SPEC-119 Nr. 3).
9. **Rechte im Ziel:** Zusätzlich zur Positivliste der Software begrenzt der Betreiber die Rechte der technischen Identität im Ziel auf den Gegenstand der Abbildung (Pflichtkonfiguration „Rechte im Ziel begrenzen“, SPEC-212); die Betreiberanleitung nennt sie je ausgeliefertem Ziel.

### SPEC-138 — Externe Kennung, Abgleichsmerkmal, Vorab-Abgleich und Verifikation
1. **Externe Kennung:** Der Auftrag speichert je Zielobjekt die Kennung, über die das Ziel es adressiert, ohne Secrets: bei SCIM die `id` der Ressource, bei LDAP den Distinguished Name, bei Keycloak die `id` des Benutzers, bei Cloud- und Infrastruktur-Zielen die vom Ziel vergebene Kennung der Zuordnung bzw. des Zielobjekts, bei JDBC die Schlüsselwerte des Zielobjekts.
2. **Abgleichsmerkmal:** Das Abgleichsmerkmal ist das in der Abbildung benannte, stabile Attribut, über das der Connector ein vorhandenes Zielobjekt wiedererkennt. Stabil heißt: Es ändert sich nicht durch Umbenennen oder Verschieben; bei LDAP ist deshalb nicht der Distinguished Name das Abgleichsmerkmal. Die Wahl des Attributs je Ziel ist Teil der Abbildung (Keycloak: SPEC-220 Nr. 3; SCIM: SPEC-142 Nr. 3; LDAP: SPEC-144 Nr. 3; JDBC: SPEC-148 Nr. 1).
3. **Vorab-Abgleich:** Vor jeder anlegenden Operation sucht der Connector das Zielobjekt über das Abgleichsmerkmal. Ein gefundenes Objekt wird wiederverwendet; geschrieben wird nur die Differenz zum Sollzustand. Auch wenn das Ziel keine Idempotenz anbietet, entsteht so keine doppelte fachliche Wirkung ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)). Ein mehrdeutiger Treffer führt ohne Schreiben zum dauerhaften Fehler `MATCH_AMBIGUOUS` (SPEC-139).
4. **Verifikation durch Lesen:** Nach `apply` liest der Connector den Zielzustand (`readState`) und vergleicht ihn nach Nr. 7 mit dem Sollzustand der Abbildung; nur bei Übereinstimmung ist der Auftrag `VERIFIED`. Ein Protokollerfolg allein (HTTP-2xx, LDAP-`success`, SQL-Commit) ist kein Nachweis (SPEC-094). Eine Abweichung führt nach `RECONCILING` (SPEC-119 Nr. 3) und bei erschöpften Versuchen nach `QUARANTINED` mit `VERIFICATION_MISMATCH`.
5. **Verzögerte Sichtbarkeit:** Deklariert eine Zielfamilie, dass Änderungen nur verzögert sichtbar werden (Cloud- und Infrastruktur-Ziele, SPEC-146; die übrigen Familien deklarieren es nicht), wird der Istzustand im Rahmen der Retry-Policy mit Backoff erneut gelesen, bevor ein erneutes `apply` erfolgt (SPEC-119 Nr. 3, `RECONCILING → RECONCILING`). Die Obergrenze ist das Sichtbarkeitsfenster `TARGET_VISIBILITY_WINDOW` (SPEC-161); das erneute Lesen zählt nicht als Versuch (SPEC-119 Nr. 3); danach folgt `QUARANTINED` mit `VERIFICATION_MISMATCH`.
6. **Geltungsbereich:** Der Connector ändert nur Zielobjekte, die der Auftrag adressiert; Zielobjekte außerhalb der Abbildung bleiben unberührt und werden nach der Drift-Policy (SPEC-182) nur gemeldet (`DRIFT_REPORTED`, SPEC-123), nie angelegt, verändert, deaktiviert oder gelöscht. Der Entzug einer Zuordnung und, soweit das Ziel es zum Gegenstand hat, die Deaktivierung oder Löschung eines verwalteten Zielobjekts sind Operationen des Auftrags; sie werden wie jede Änderung durch Lesen verifiziert ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)).
7. **Vergleichsregeln:** Verglichen werden nur die Attribute der Abbildung. Die Reihenfolge mehrwertiger Attribute, die Schreibweise von Attributnamen und, soweit der Standard der Familie es vorsieht, die Groß-/Kleinschreibung von Werten (SCIM `caseExact`, Matching-Rule des LDAP-Attributs) sind nicht relevant. Vom Ziel ergänzte Attribute (etwa `id`, `meta`, `entryUUID`, Zeitstempel, generierte Schlüssel) gehen nicht in den Vergleich ein. Attribute außerhalb der Abbildung werden weder verglichen noch geändert, und ihre Abweichung ist keine Abweichung vom Sollzustand. Ein Attribut der Abbildung, das das Ziel verwirft oder verändert, ist eine Abweichung.

### SPEC-139 — Fehlerklassen und Ursachencodes der Connectoren
Jede Antwort des Ziels fällt in genau eine Klasse; die Familien (SPEC-143, SPEC-145, SPEC-147, SPEC-149) und Keycloak (SPEC-135) legen die Zuordnung fest. Eine nicht klassifizierbare Antwort gilt als dauerhaft (`OPERATION_REJECTED`), damit keine unbegrenzte Wiederholung entsteht.

| Klasse | Fehlercode (SPEC-120) | Zustand (SPEC-119 Nr. 3) |
|---|---|---|
| Temporär, ohne Zielwirkung | `CONNECTOR_RETRYABLE` | `RETRYABLE` |
| Temporär, Ausgang unbekannt (schreibender Aufruf) | `CONNECTOR_RETRYABLE` | `RECONCILING` |
| Ziel meldet, der Zustand sei bereits erreicht | kein Fehler | Istzustand lesen und nach SPEC-138 Nr. 7 mit dem Sollzustand vergleichen; Übereinstimmung: `VERIFIED`, sonst `RECONCILING` |
| Dauerhaft | `CONNECTOR_PERMANENT_FAILURE` | `QUARANTINED` |

Die Klasse „Ausgang unbekannt“ gilt nur für schreibende Aufrufe; ein Timeout, 5xx oder Verbindungsabbruch bei einem lesenden Aufruf oder vor dem ersten schreibenden Aufruf ist „Temporär, ohne Zielwirkung“. Eine Eindeutigkeitsverletzung gilt nur dann als „Zustand bereits erreicht“, wenn das Zielobjekt über das Abgleichsmerkmal gefunden wird und der Vergleich mit dem Sollzustand Übereinstimmung zeigt; betrifft sie ein anderes Attribut als das Abgleichsmerkmal oder ein anderes Zielobjekt, ist der Fehler dauerhaft `MATCH_AMBIGUOUS`.

Jeder Übergang nach `QUARANTINED` trägt einen Ursachencode `reasonCode` aus der geschlossenen Menge (SPEC-121 Nr. 1); der Auftrag persistiert ihn als `lastReasonCode` neben `lastErrorCode`:

| `reasonCode` | Bedeutung |
|---|---|
| `CREDENTIALS_INVALID` | Zugangsdaten ungültig oder abgelaufen, auch nach der einmaligen Erneuerung, soweit das Verfahren eine zulässt (Verfahren je Familie: SPEC-141 Nr. 4) |
| `INSUFFICIENT_RIGHTS` | Das Ziel verweigert die Operation wegen fehlender Rechte der technischen Identität |
| `OPERATION_REJECTED` | Das Ziel lehnt die Operation oder den Wert ab (Validierungs-, Schema-, Integritätsverstoß) |
| `OPERATION_UNSUPPORTED` | Das Ziel unterstützt die Operation oder eine nötige Fähigkeit nicht |
| `TARGET_DEFINITION_MISSING` | Eine vorausgesetzte Definition im Ziel (Rolle, Policy, Tabelle, Spalte, Eltern-Eintrag) fehlt |
| `PRIVILEGE_EXCEEDED` | Die Zuordnung einer Rolle, Gruppe, Policy oder eines Privilegs liegt außerhalb der Positivliste der zuordenbaren Zielobjekte der Abbildung oder übersteigt die Rechte des Connectors; das Subjekt ist die technische Identität des Connectors (SPEC-137 Nr. 8); Wiederaufnahme ausgeschlossen |
| `TRANSPORT_NOT_SECURED` | Eine Verbindung mit erzwungener Transportabsicherung ist nicht herstellbar |
| `MAPPING_VIOLATION` | Ein Bezeichner oder Wert verletzt Format oder Bezeichner-Positivliste der Abbildung (Tabelle, Spalte, Attributname, Konto-, Gruppen- oder Rollenname als Bezeichner, Realm-Zuordnung); trifft ein Verstoß auch die Zuordnung eines Privilegs, gilt `PRIVILEGE_EXCEEDED` |
| `SCOPE_VIOLATION` | Der Auftrag liegt außerhalb des konfigurierten Geltungsbereichs, verweist auf einen nicht zugelassenen Server oder eine Weiterleitung führt auf einen anderen Host (SPEC-141 Nr. 5); Wiederaufnahme ausgeschlossen |
| `MATCH_AMBIGUOUS` | Das Abgleichsmerkmal liefert mehr als ein Zielobjekt, oder eine Eindeutigkeitsverletzung betrifft ein anderes Attribut oder Zielobjekt als das über das Abgleichsmerkmal gefundene |
| `VERIFICATION_MISMATCH` | Der gelesene Zielzustand weicht nach erschöpften Versuchen oder Ablauf des Sichtbarkeitsfensters vom Sollzustand ab; es liegt kein Fehler des Ziels vor, `lastErrorCode` bleibt ungesetzt |
| `RETRIES_EXHAUSTED` | Die Versuche (`PROVISIONING_MAX_ATTEMPTS`, SPEC-165) sind erschöpft, ohne dass ein dauerhafter Fehler oder eine Abweichung des Istzustands vorliegt; `lastErrorCode` ist der des letzten Versuchs |

Für Keycloak gilt dieselbe Menge; die Zuordnung der Antworten steht in SPEC-135.

### SPEC-140 — Paginierung des Zielbestands
Der Connector liest die vollständige Menge, auf die sich eine Entscheidung stützt, nicht nur die erste Seite: Beim Vorab-Abgleich und bei der Verifikation ist das die vollständige Treffermenge der gezielten Suche über das Abgleichsmerkmal bzw. die externe Kennung (bei Gruppenmitgliedschaften die vollständige Mitgliederliste); bei der Reconciliation mit Drift-Prüfung ist es der gesamte Zielbestand im konfigurierten Geltungsbereich. Das Vollinventar wird nur für die Reconciliation gelesen, nicht für den Vorab-Abgleich. Die Seitengröße ist `TARGET_READ_PAGE_SIZE` (SPEC-160) und konfigurierbar. Das Ende stellt der Connector nach dem Verfahren der Familie fest (SPEC-142, SPEC-144, SPEC-146, SPEC-148). Scheitert das Lesen einer Seite, ist das gesamte Lesen gescheitert und wird nach SPEC-139 klassifiziert; eine Teilmenge gilt nie als Istzustand. Ein Zielobjekt gilt nur nach vollständigem Lesen der Treffermenge als nicht vorhanden, und aus einer Teilmenge folgen weder `VERIFIED` noch eine Anlage. Wird ein Zielobjekt im Vollinventar nicht gefunden, wird es vor einer Anlage zusätzlich gezielt gelesen (SPEC-138 Nr. 3), damit eine zwischen zwei Seiten verschobene Ressource nicht doppelt angelegt wird.

### SPEC-141 — Zugangsdaten, Transportabsicherung und Redaction
1. **Zugangsdaten:** Sie liegen in der Secret-Verwaltung des Hosts (SPEC-095) und erscheinen weder im Auftrag, in der Abbildung, in einem Audit-Ereignis (SPEC-123), im Log (SPEC-128), in Trace oder Metrik (SPEC-016, SPEC-131), in einer Fehlerantwort noch in einem Bericht (SPEC-052).
2. **Fehlertexte des Ziels:** Auftrag und Fehlerantwort tragen Fehlercode, Klasse und `reasonCode`. Ein Meldungstext des Ziels gelangt nicht ungefiltert in Auftrag, Log, Audit oder Bericht; bekannte Zugangsdaten und Attributwerte der Zielobjekte (Personenbezug) werden vorher aus jedem Text entfernt.
3. **Transportabsicherung:** Für jeden Connector einschließlich Keycloak baut der Connector keine Verbindung ohne Transportabsicherung auf und sendet Zugangsdaten erst über die etablierte Absicherung ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)). Für die HTTP-basierten Familien gilt TLS wie in SPEC-184; für LDAP ([LH-FA-29](lastenheft.md#lh-fa-29--ldap-als-optionales-provisionierungsziel)) und JDBC ([LH-FA-31](lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-optionales-provisionierungsziel)) gilt die Absicherung des jeweiligen Protokolls. Ist die Absicherung nicht herstellbar oder nicht erzwingbar, gibt es keinen Rückfall auf eine unverschlüsselte Verbindung: `CONNECTOR_PERMANENT_FAILURE` mit `TRANSPORT_NOT_SECURED`. Die Zertifikatsprüfung (Zertifikatskette und Hostnamen) ist Teil der Absicherung und nicht abschaltbar. Das Verfahren je Familie: HTTP-basierte Familien (Keycloak, SCIM, Cloud- und Infrastruktur-Ziele) verwenden TLS mit mindestens `TRANSPORT_TLS_MIN_VERSION` (SPEC-184), bevorzugt TLS 1.3; LDAP verwendet LDAPS oder StartTLS (SPEC-144 Nr. 7); JDBC verwendet die TLS-Absicherung des Treibers mit Zertifikatsprüfung (SPEC-148 Nr. 6). Unterstützt das Ziel gegenseitige Authentisierung (mTLS), wird sie verwendet; das Client-Zertifikat liegt in der Secret-Verwaltung des Hosts (Nr. 1).
4. **Authentisierung am Ziel:** Das Verfahren je Familie: Keycloak verwendet Client Credentials des Service-Accounts (SPEC-095); SCIM ein Bearer-Token oder OAuth2 Client Credentials (SPEC-142 Nr. 5); LDAP einen Bind mit Servicekonto über LDAPS oder StartTLS (SPEC-144 Nr. 7); Cloud- und Infrastruktur-Ziele Workload-Identität bzw. OIDC-Föderation, nie einen langlebigen statischen Schlüssel (SPEC-146 Nr. 7); JDBC eine technische Datenbankrolle mit Zugangsdaten aus der Secret-Verwaltung (SPEC-148 Nr. 8). Die Erneuerung abgelaufener Zugangsdaten wird höchstens einmal je Auftragsversuch versucht.
5. **Weiterleitungen:** Eine HTTP-Weiterleitung (3xx) wird nur innerhalb des konfigurierten Ziel-Hosts verfolgt und nie auf eine Verbindung mit niedrigerer Transportsicherheit; Zugangsdaten gehen nie an einen anderen Host. Eine Weiterleitung auf einen anderen Host endet vor dem Folgen dauerhaft mit `SCOPE_VIOLATION`, eine auf niedrigere Transportsicherheit mit `TRANSPORT_NOT_SECURED`. Für LDAP-Referrals gilt SPEC-144 Nr. 6.

### SPEC-142 — SCIM: Operationen, Abgleich und Paginierung
Gilt für SCIM 2.0 ([LH-RB-08](lastenheft.md#lh-rb-08--scim-20-standard): RFC 7642, RFC 7643, RFC 7644). Ressourcentypen sind `User` und `Group`; weitere Typen und Schemaerweiterungen gibt es nicht.
1. **Operationen:** Anlegen (POST), Lesen und Suchen (GET mit `filter`), Ersetzen (PUT), Ändern (PATCH) und Löschen (DELETE). Bulk-Operationen werden nicht verwendet.
2. **Fähigkeiten:** Der Connector liest die Service-Provider-Konfiguration des Ziels (RFC 7644) und ruft nur Operationen auf, die das Ziel meldet; fehlt eine nötige Fähigkeit, endet der Auftrag ohne Zielaufruf dauerhaft mit `OPERATION_UNSUPPORTED`. Eine Gruppenmitgliedschaft ändert das Attribut `members` der Gruppe: per PATCH, wenn das Ziel PATCH meldet, sonst durch Ersetzen der zuvor vollständig gelesenen Mitgliederliste, die mit der Änderung zurückgeschrieben wird, sodass Mitglieder außerhalb der Abbildung erhalten bleiben (SPEC-138 Nr. 6); meldet das Ziel ETags, wird `If-Match` verwendet.
3. **Abgleich und Maskierung:** Das Abgleichsmerkmal ist ein in der Abbildung benanntes Attribut (`externalId`; speichert das Ziel `externalId` nicht, `userName`). Der Vorab-Abgleich sucht über `filter`. Jeder Wert, der in einen Filter eingeht, auch in einen PATCH-Pfadfilter, wird als JSON-String-Literal kodiert, Anführungszeichen und Rückwärtsschrägstrich sind maskiert. Jeder Wert, der in einen URL-Pfad eingeht, insbesondere die `id` einer Ressource, wird prozentkodiert (RFC 3986) und enthält nach der Dekodierung keinen Pfadtrenner. Die externe Kennung ist die `id` des Ziels (SPEC-138 Nr. 1).
4. **Paginierung:** Gelesen wird mit `startIndex` (ab 1) und `count`; weiter geht es mit `startIndex` = bisher gelesene Ressourcen + 1, bis `totalResults` erreicht ist. Liefert das Ziel vor Erreichen von `totalResults` eine leere Seite, gilt das Lesen als gescheitert (SPEC-140).
5. Die Authentisierung am Ziel ist ein Bearer-Token oder OAuth2 Client Credentials. Die Referenz-Testinstanz der Integrations-E2E ist i2scim als Container, dessen Image per Digest gepinnt ist (SPEC-221 Nr. 1, SPEC-155 Nr. 3); Version und Digest legt die Harness-Konfiguration fest. Ein Ersatzprodukt ist ein quelloffener SCIM-Server als Container mit Digest und erfüllt die Kriterien: Lizenz nach SPEC-196, SCIM 2.0 mit `filter`, PATCH und Service-Provider-Konfiguration, Sicherheitskorrekturen des Herstellers, und es besteht den Konformitätslauf (SPEC-221 Nr. 2 und Nr. 3); Produkt, Version und Digest stehen im Bericht (`targetVersion`, `targetImageDigest`); weitere Zielsysteme werden nach der Regel in [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) unterstützt und brauchen eigene E2E-Läufe mit eigenem Digest.

### SPEC-143 — SCIM: Fehlerklassen
| Antwort | Klasse (SPEC-139) | Verhalten |
|---|---|---|
| 429 | Temporär, ohne Zielwirkung | `RETRYABLE`; Wartezeit nach SPEC-166 (mit `Retry-After` min(max(Backoff, r), Höchstwartezeit), sonst Backoff) |
| 408, 412 | Temporär, ohne Zielwirkung | `RETRYABLE`; vor dem Wiederholen wird der Istzustand neu gelesen (bei 412 ist das ETag veraltet) |
| Timeout, 5xx, Verbindungsabbruch bei einem schreibenden Aufruf | Temporär, Ausgang unbekannt | `RECONCILING` |
| Timeout, 5xx, Verbindungsabbruch bei einem lesenden Aufruf | Temporär, ohne Zielwirkung | `RETRYABLE` |
| 409 mit `scimType` `uniqueness` | Zustand bereits erreicht, soweit das Zielobjekt über das Abgleichsmerkmal gefunden wird | Lesen und Wiederverwenden; entspricht der Istzustand dem Sollzustand, `VERIFIED`; betrifft die Verletzung ein anderes Attribut oder Zielobjekt: dauerhaft, `MATCH_AMBIGUOUS` |
| 401 | Einmalige Erneuerung der Zugangsdaten, soweit das Verfahren sie zulässt | Erneut 401: dauerhaft, `CREDENTIALS_INVALID` |
| 403 | Dauerhaft | `INSUFFICIENT_RIGHTS` |
| 404 auf eine bekannte externe Kennung | Zustand lesen | Fehlt das Objekt auch über das Abgleichsmerkmal, gilt es als nicht vorhanden, und der Auftrag fährt mit dem Vorab-Abgleich fort (SPEC-138 Nr. 3) |
| 400 einschließlich `scimType`-Fehler, 405, 501, übrige 4xx | Dauerhaft | `OPERATION_REJECTED`; 405 und 501: `OPERATION_UNSUPPORTED` |

Eine 2xx-Antwort allein ist kein Erfolgsnachweis (SPEC-138 Nr. 4).

### SPEC-144 — LDAP: Operationen, Abgleich, Paginierung und Verweise
Gilt für LDAP v3 ([LH-RB-09](lastenheft.md#lh-rb-09--ldap-v3-standard): RFC 4510 bis RFC 4519). Das Schema ist `inetOrgPerson` für Benutzer und `groupOfNames` für Gruppen (Mitgliedsattribut `member`, nach RFC 4519 Pflichtattribut); weil eine Gruppe ohne Mitglied sonst `objectClassViolation` auslöst, trägt jede Gruppe einen Platzhalter-Eintrag als Mitglied (`placeholderMemberDn` der Abbildung), der beim Anlegen gesetzt, beim Hinzufügen des ersten echten Mitglieds entfernt und beim Entfernen des letzten wieder gesetzt wird und nicht in den Vergleich eingeht (SPEC-138 Nr. 7); Namensattribut und Basis-DN benennt die Abbildung je Ziel.
1. **Operationen (RFC 4511):** Bind, Search, Add, Modify, Delete, ModifyDN und Unbind. Passwortattribute sind nicht Teil der Abbildung.
2. **Schreiben:** Add erst nach dem Vorab-Abgleich. Änderungen sind Modify; einwertige Attribute werden ersetzt, mehrwertige (Mitglieder) einzeln hinzugefügt oder entfernt, damit eine Wiederholung eindeutig beantwortet wird (SPEC-145). ModifyDN setzt der Connector ein, wenn der Sollzustand einen anderen RDN oder Eltern-DN verlangt.
3. **Abgleichsmerkmal und DN:** Der Distinguished Name ist die gespeicherte Adresse (SPEC-138 Nr. 1), nicht das Abgleichsmerkmal. Das Abgleichsmerkmal ist `entryUUID` (RFC 4530); liefert das Verzeichnis es nicht, ist es ein in der Abbildung benanntes Attribut. Löst der gespeicherte DN nicht mehr auf, sucht der Connector unter der Such-Basis der Abbildung nach dem Abgleichsmerkmal und schreibt den gefundenen DN in den Auftrag, ohne ein zweites Objekt anzulegen.
4. **Maskierung:** Attributwerte werden in Suchfiltern nach RFC 4515 und in Distinguished Names nach RFC 4514 maskiert.
5. **Paginierung:** Gelesen wird mit dem Paged-Results-Control (RFC 2696), soweit das Verzeichnis es anbietet, bis die Fortsetzungsmarke leer ist. Liefert ein Verzeichnis ohne Paged Results ein Teilergebnis (`sizeLimitExceeded`), gilt das Lesen als gescheitert und der Auftrag endet dauerhaft mit `OPERATION_UNSUPPORTED` (SPEC-140).
6. **Verweise:** Ein Referral oder eine Search-Result-Reference wird nur zu Servern verfolgt, die die Zielkonfiguration ausdrücklich zulässt (Positivliste); die Verbindung dorthin ist ebenfalls transportgesichert (SPEC-141), und Zugangsdaten gehen nie an einen Server außerhalb der Positivliste. Ein Verweis auf einen nicht zugelassenen Server wird nicht verfolgt; der Abgleich gilt dann als unvollständig (SPEC-140) und endet dauerhaft mit `SCOPE_VIOLATION`.
7. **Transport:** LDAPS oder StartTLS (RFC 4511, RFC 4513); ein Bind mit Zugangsdaten erfolgt erst nach etablierter Absicherung, die Zertifikatsprüfung und die Mindestversion nach SPEC-184 eingeschlossen. Schlägt StartTLS fehl, wird die Verbindung geschlossen, bevor ein Bind gesendet wird (SPEC-141). Die Authentisierung ist ein Bind mit einem Servicekonto mit minimalen Rechten. Referenz-Testinstanz ist OpenLDAP als Container mit Digest (SPEC-155 Nr. 3); Active Directory wird nur unterstützt, wenn der Auftraggeber es betreibt ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)), mit eigenen E2E-Läufen.

### SPEC-145 — LDAP: Fehlerklassen
| Ergebnis des Verzeichnisses | Klasse (SPEC-139) | Verhalten |
|---|---|---|
| `busy`, `unavailable`, `timeLimitExceeded` bei jeder Operation (der Server hat die Operation nicht ausgeführt) | Temporär, ohne Zielwirkung | `RETRYABLE` |
| Timeout oder Verbindungsabbruch während Add, Modify, Delete oder ModifyDN | Temporär, Ausgang unbekannt | `RECONCILING` |
| Timeout oder Verbindungsabbruch während Bind oder Search | Temporär, ohne Zielwirkung | `RETRYABLE` |
| `entryAlreadyExists` bei Add | Zustand bereits erreicht, soweit der Eintrag über das Abgleichsmerkmal gefunden wird | Lesen; entspricht der Istzustand dem Sollzustand, `VERIFIED`; gehört der Eintrag unter dem Namen zu einem anderen Objekt: dauerhaft, `MATCH_AMBIGUOUS` |
| `attributeOrValueExists`, `noSuchAttribute` beim Entfernen eines nicht vorhandenen Werts | Zustand bereits erreicht | Lesen; entspricht der Istzustand dem Sollzustand, `VERIFIED` |
| `noSuchObject` bei Modify, Delete, ModifyDN | Zustand lesen | Auflösung über das Abgleichsmerkmal (SPEC-144 Nr. 3) |
| `noSuchObject` bei Add (Eltern-Eintrag fehlt) | Dauerhaft | `TARGET_DEFINITION_MISSING` |
| `sizeLimitExceeded` bei einer Suche | Dauerhaft | `OPERATION_UNSUPPORTED` (SPEC-144 Nr. 5) |
| `invalidCredentials`, `inappropriateAuthentication`, `authMethodNotSupported` | Dauerhaft | `CREDENTIALS_INVALID` |
| `insufficientAccessRights` | Dauerhaft | `INSUFFICIENT_RIGHTS` |
| `strongerAuthRequired`, `confidentialityRequired` | Dauerhaft | `TRANSPORT_NOT_SECURED` |
| `objectClassViolation`, `constraintViolation`, `invalidAttributeSyntax`, `undefinedAttributeType`, `namingViolation`, `notAllowedOnNonLeaf`, `notAllowedOnRDN`, `objectClassModsProhibited`, `invalidDNSyntax`, `unwillingToPerform` | Dauerhaft | `OPERATION_REJECTED` |
| `unavailableCriticalExtension` | Dauerhaft | `OPERATION_UNSUPPORTED` |
| Referral auf einen nicht zugelassenen Server | Dauerhaft | `SCOPE_VIOLATION` |
| übrige Ergebniscodes | Dauerhaft | `OPERATION_REJECTED` |

Ein `success` allein ist kein Erfolgsnachweis (SPEC-138 Nr. 4).

### SPEC-146 — Cloud- und Infrastruktur-Ziele: Gegenstand, Rechte und Abgleich
Gilt je ausgeliefertem Ziel nach [LH-FA-30](lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-optionale-provisionierungsziele) über die öffentlich dokumentierten APIs des Ziels ([LH-RB-10](lastenheft.md#lh-rb-10--öffentliche-ziel-apis-der-cloud--und-infrastruktur-ziele)). Welche Ziele ausgeliefert werden, folgt der Regel in [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung); Authentisierung und Geltungsbereich stehen in Nr. 7 und Nr. 8, die Testumgebung je Ziel in SPEC-205, die genutzten AWS-Operationen in SPEC-206. Die Zielkennung (`target` im Bericht, SPEC-155 Nr. 4) ist `aws-iam`, `aws-identity-center`, `kubernetes`, `vault`, `azure` bzw. `google`.

| Ziel | Gegenstand der Provisionierung | Geltungsbereich (Art) |
|---|---|---|
| AWS IAM | Benutzer und Gruppen innerhalb eines Kontos über die API `iam` (Gruppenmitgliedschaft eingeschlossen) sowie die Zuordnung vorhandener verwalteter Policies an Benutzer, Gruppen und vorhandene Rollen (das Anhängen und Lösen ist eine Zuordnung und keine Änderung der Definition); Rollen, Policies, Inline-Policies und Trust-Policies werden nicht angelegt oder geändert | ein Konto |
| AWS IAM Identity Center | Benutzer und Gruppen über die Identity Store API (`identitystore`) sowie die Zuweisung vorhandener Berechtigungssätze an Identitäten für Konten über die SSO-Admin-API (`sso-admin`); der SCIM-Endpunkt von IAM Identity Center kennt nur Benutzer und Gruppen und genügt deshalb nicht | eine Identity-Center-Instanz mit den in der Konfiguration benannten Konten |
| Google Workspace / Cloud Identity | Benutzer, Gruppen, Gruppenmitgliedschaften über die Directory API | eine Domäne bzw. Organisation |
| Azure RBAC | ausschließlich Rollenzuweisungen (`roleAssignments` in `Microsoft.Authorization`) an Identitäten aus vorhandenen Rollen, `roleDefinitions` nur lesend; Benutzer und Gruppen in Entra ID (Microsoft Graph) sind ein anderes Ziel und nicht Gegenstand | eine Subscription oder eine Resource Group (Scope) |
| Kubernetes RBAC | ausschließlich Bindungen von Subjekten an vorhandene Rollen bzw. Cluster-Rollen | ein Cluster; Rollenbindungen je Namespace oder nach Konfiguration clusterweit |
| HashiCorp Vault | Entities und Gruppen sowie deren Zuordnung zu vorhandenen Policies | ein Namespace bzw. ein Mount |

AWS-Fehlercodes werden so zugeordnet: `Throttling`, `ThrottlingException` und `RequestLimitExceeded` wie 429; `ConcurrentModification` wie ein Parallelzugriffskonflikt; `EntityAlreadyExists` und `ConflictException` wie 409; `NoSuchEntity` und `ResourceNotFoundException` wie 404; `AccessDenied` und `AccessDeniedException` wie 403; `ExpiredToken` wie 401; `LimitExceeded` und `DeleteConflict` wie übrige 4xx.

1. **Keine Definitionen:** Wo Identitäten Gegenstand sind (AWS IAM, AWS IAM Identity Center, Google, Vault), legt der Connector sie an und ändert sie sowie ihre Zuordnung zu vorhandenen Definitionen; bei Azure RBAC und Kubernetes RBAC ist ausschließlich die Zuordnung Gegenstand. Der Connector ruft nie Operationen auf, die Rollen-, Berechtigungssatz- oder Policy-Definitionen anlegen, ändern oder löschen; seine technische Identität trägt auch kein Recht dafür (SPEC-095). Vor jedem `apply`, das eine Zuordnung schreibt, liest er, ob die Zielrolle bzw. -policy existiert; fehlt sie, endet der Auftrag dauerhaft mit `TARGET_DEFINITION_MISSING`, und nichts wird angelegt.
2. **Keine Rechteausweitung:** Die Rechtegrenze nach SPEC-137 Nr. 8 und die Begrenzung im Ziel nach SPEC-212 gelten. Ein Verstoß dagegen oder ein Eskalationsschutz des Ziels, der die Zuordnung verweigert, endet vor bzw. nach dem Aufruf dauerhaft mit `PRIVILEGE_EXCEEDED`; jede andere Verweigerung wegen fehlender Rechte mit `INSUFFICIENT_RIGHTS`.
3. **Geltungsbereich:** Ein Auftrag außerhalb der konfigurierten Geltungsbereiche endet vor dem Aufruf dauerhaft mit `SCOPE_VIOLATION`.
4. **Keine Secrets des Ziels:** Der Connector liest oder schreibt keine Secret-Inhalte, Schlüssel, Workloads oder sonstigen Ressourcen des Ziels; seine Identität hat darauf kein Recht (SPEC-095).
5. **Abgleich:** Die Zuordnungen im Geltungsbereich werden mit dem Fortsetzungsverfahren des Ziels vollständig gelesen, bis das Ziel keine Fortsetzung mehr meldet (SPEC-140). Die externe Kennung ist die vom Ziel vergebene Kennung der Zuordnung bzw. des Zielobjekts.
6. **Verzögerte Sichtbarkeit:** Cloud- und Infrastruktur-Ziele deklarieren verzögerte Sichtbarkeit (SPEC-138 Nr. 5).
7. **Authentisierung:** Der Connector authentisiert sich über Workload-Identität bzw. OIDC-Föderation und nie über einen langlebigen statischen Schlüssel; eine Konfiguration mit einem solchen Schlüssel wird bei der Validierung mit `CONNECTOR_CONFIGURATION_INVALID` abgewiesen, bevor ein Auftrag oder eine Verbindung entsteht (`CLOUD-E2E-013`). Je Ziel: AWS IAM und AWS IAM Identity Center verwenden eine IAM-Rolle per `AssumeRoleWithWebIdentity`; Kubernetes ein kurzlebiges Token des Dienstkontos bzw. OIDC; Vault die JWT-/OIDC-Authentisierungsmethode mit kurzlebigem Token; Azure eine föderierte Anmeldeinformation der Anwendung (Workload Identity Federation); Google Workload Identity Federation bzw. den Identitätswechsel eines Dienstkontos für die Domain-wide Delegation, jeweils ohne Schlüsseldatei.
8. **Geltungsbereich je Konfiguration:** Eine Konfiguration gilt für genau einen Geltungsbereich der Art in der Tabelle (ein Konto bei AWS IAM, eine Identity-Center-Instanz mit den benannten Konten bei AWS IAM Identity Center, eine Domäne bzw. Organisation bei Google, eine Subscription oder Resource Group bei Azure, ein Cluster bei Kubernetes mit Bindungen je Namespace oder nach Konfiguration clusterweit, ein Namespace bzw. Mount bei Vault); weitere Geltungsbereiche brauchen weitere Konfigurationen (SPEC-137 Nr. 5).
9. **Listen-Attribute:** Wo das Ziel eine Zuordnung nur als Liste schreibt (etwa die Policies einer Entity oder Gruppe bei Vault), liest der Connector die vollständige Liste und schreibt sie mit der Änderung zurück; Einträge außerhalb der Abbildung bleiben erhalten (SPEC-138 Nr. 6).

### SPEC-147 — Cloud- und Infrastruktur-Ziele: Fehlerklassen
Die Fehler jedes Ziels werden nach HTTP-Status bzw. gleichwertigem Fehlercode des Ziels zugeordnet:

| Antwort | Klasse (SPEC-139) | Verhalten |
|---|---|---|
| 429 oder anbieterspezifischer Drosselungsfehler | Temporär, ohne Zielwirkung | `RETRYABLE`; Wartezeit nach SPEC-166 (mit `Retry-After` min(max(Backoff, r), Höchstwartezeit), sonst Backoff) |
| Parallelzugriffskonflikt (409 mit Versionsangabe wie `resourceVersion`, abweichendes ETag, gleichwertiger Fehler) | Temporär, ohne Zielwirkung | `RETRYABLE`; vor dem Wiederholen wird der Istzustand neu gelesen |
| Timeout, 5xx, Verbindungsabbruch bei einem schreibenden Aufruf | Temporär, Ausgang unbekannt | `RECONCILING` |
| Timeout, 5xx, Verbindungsabbruch bei einem lesenden Aufruf | Temporär, ohne Zielwirkung | `RETRYABLE` |
| 409 bzw. gleichwertig: Zuordnung bereits vorhanden | Zustand bereits erreicht | Lesen; entspricht der Istzustand dem Sollzustand, `VERIFIED`; betrifft die Eindeutigkeitsverletzung ein anderes Attribut oder Zielobjekt: dauerhaft, `MATCH_AMBIGUOUS` |
| 401 oder abgelaufene Zugangsdaten | Einmalige Erneuerung, soweit das Verfahren sie zulässt | Danach dauerhaft, `CREDENTIALS_INVALID` |
| 403 bzw. Zugriff verweigert | Dauerhaft | `INSUFFICIENT_RIGHTS`, bei Eskalationsschutz oder Positivlisten-Verstoß `PRIVILEGE_EXCEEDED` (SPEC-146 Nr. 2) |
| 404 auf eine Definition der Positivliste | Dauerhaft | `TARGET_DEFINITION_MISSING` |
| 404 auf ein zuvor adressiertes Zuordnungsobjekt | Zustand lesen | Wie SPEC-143 |
| nicht unterstützte Operation | Dauerhaft | `OPERATION_UNSUPPORTED` |
| übrige 4xx, vom Ziel abgelehnte Operation | Dauerhaft | `OPERATION_REJECTED` |

### SPEC-148 — JDBC: Abbildung, Anweisungen, Transaktion und Paginierung
Gilt für relationale Datenbanken über JDBC ([LH-RB-11](lastenheft.md#lh-rb-11--jdbc-als-zugriffsschnittstelle-der-datenbank-ziele)). Unterstütztes Produkt ist PostgreSQL (genau eine Hauptversion nach SPEC-187 Nr. 5). Die Abbildung auf Benutzer- und Rollentabellen einer Anwendung (`APPLICATION_TABLES`) ist deklaratives Mapping; Datenbankkonten und -rollen (`ACCOUNTS_AND_ROLES`) gibt es nur für PostgreSQL. Die Authentisierung steht in Nr. 8; das Verfahren der Transportabsicherung je Produkt: SPEC-141 Nr. 3.
1. **Modus:** Je konfiguriertem Ziel gilt genau einer: `ACCOUNTS_AND_ROLES` (Datenbankkonten und -rollen) oder `APPLICATION_TABLES` (Benutzer- und Rollenzeilen in Tabellen der Anwendung). Die Abbildung benennt Tabellen, Spalten, Schlüsselspalten und Abgleichsspalte bzw. die zulässigen Konto- und Rollennamen und ist deklarative Konfiguration.
2. **Anweisungen:** Der Connector setzt ausschließlich parametrisierte Anweisungen ein (JDBC `PreparedStatement`). Attributwerte sind gebundene Parameter und nie Teil des Anweisungstexts. Anweisungstexte entstehen nur aus Bausteinen der Connector-Implementierung und aus Bezeichnern der validierten Abbildung; ein Bezeichner außerhalb der Abbildung oder ein Bezeichner, der Format oder Positivliste der Abbildung verletzt, führt vor der Ausführung zu `MAPPING_VIOLATION`, und keine Anweisung wird abgesetzt. Im Modus `APPLICATION_TABLES` sind die Bezeichner Tabellen- und Spaltennamen der Abbildung. Im Modus `ACCOUNTS_AND_ROLES` nutzt der Connector die Verwaltungsanweisungen des Produkts für Konten und Rollen; weil das Produkt dort keine Parameter zulässt, gehen Konto- und Rollennamen als Bezeichner in die Anweisung ein. Sie stammen nur aus der Positivliste der Abbildung (Liste oder Muster der Abbildung), werden gegen sie validiert und nach den Regeln des Produkts quotiert; beliebige Attributwerte werden nie als Bezeichner verwendet. Eine Rollenzuordnung außerhalb der Positivliste der zuordenbaren Rollen endet mit `PRIVILEGE_EXCEEDED` (SPEC-137 Nr. 8).
3. **Zulässige Anweisungsarten:** Lesen, Einfügen, Ändern und Löschen von Zeilen in den abgebildeten Tabellen (`APPLICATION_TABLES`) bzw. die Verwaltungsanweisungen des Produkts für Konten und Rollen (`ACCOUNTS_AND_ROLES`); Letztere sind Gegenstand und keine Schemaänderung im Sinn des Ausschlusses. Ausgeschlossen sind Schemaänderungen an Anwendungsdaten (Tabellen, Spalten, Indizes) und Migrationen, vom Kunden formulierte Anweisungen, Skripte und Stored Procedures. Passwörter der Zielbenutzer sind nicht Teil der Abbildung. Die technische Identität hat nur die Rechte, die die Abbildung braucht, und kein Recht zur Schemaänderung an Anwendungsdaten (SPEC-095).
4. **Transaktion:** Jede Mutation eines Auftrags läuft in genau einer lokalen Transaktion der Zieldatenbank (`autoCommit` aus, Commit nach der letzten Anweisung, Rollback bei jedem Fehler); verteilte (XA-)Transaktionen und die Teilnahme an der Transaktion des Frameworks gibt es nicht (SPEC-094). Die Verifikation liest nach dem Commit. In PostgreSQL sind die Konto- und Rollenanweisungen (Modus `ACCOUNTS_AND_ROLES`) transaktional und laufen in derselben lokalen Transaktion; ein Produkt, dessen Anweisungen es nicht sind, wird nicht unterstützt.
5. **Paginierung:** Der Zielbestand wird seitenweise nach stabiler Sortierung über die Schlüsselspalten der Abbildung gelesen, wobei jede Seite über den letzten gelesenen Schlüssel fortsetzt (kein Offset); das Ende ist erreicht, wenn eine Seite weniger Zeilen als die Seitengröße liefert (SPEC-140).
6. **Transport:** SPEC-141 Nr. 3; die Absicherung wird über die produktspezifischen Verbindungseigenschaften als TLS des Treibers mit Prüfung von Zertifikatskette und Hostnamen erzwungen; ein Modus ohne Zertifikatsprüfung gilt nicht als Absicherung. Ein Produkt, dessen Absicherung sich nicht erzwingen lässt, ist nicht unterstützt.
7. **Treiber:** Der JDBC-Treiber stellt der Host bereit; er ist keine Pflichtabhängigkeit des Kerns (SPEC-150).
8. **Authentisierung und Testinstanz:** Die technische Datenbankrolle hat nur die Rechte, die die Abbildung braucht; ihre Zugangsdaten stammen aus der Secret-Verwaltung des Hosts (SPEC-141 Nr. 1). Die Testinstanz ist PostgreSQL als Container mit Digest (SPEC-155 Nr. 3).

### SPEC-149 — JDBC: Fehlerklassen
Klassifiziert wird über den SQLState des SQL-Standards; wo die Klasse nicht genügt, über produktspezifische Codes von PostgreSQL.

| Ergebnis | Klasse (SPEC-139) | Verhalten |
|---|---|---|
| Klasse 40 (Serialisierungsfehler, Deadlock) und Sperr-Timeout, Transaktion zurückgerollt | Temporär, ohne Zielwirkung | `RETRYABLE` |
| Verbindungsaufbau schlägt fehl (Klasse 08 vor der ersten Anweisung); Timeout oder Verbindungsabbruch bei einer lesenden Anweisung | Temporär, ohne Zielwirkung | `RETRYABLE` |
| Verbindungsabbruch oder Timeout während einer schreibenden Transaktion oder nach gesendetem Commit | Temporär, Ausgang unbekannt | `RECONCILING` |
| Klasse 23: Eindeutigkeitsverletzung bei vorhandenem Datensatz | Zustand bereits erreicht, soweit der Datensatz über das Abgleichsmerkmal gefunden wird | Lesen; entspricht der Istzustand dem Sollzustand, `VERIFIED`; betrifft die Verletzung ein anderes Attribut oder einen anderen Datensatz: dauerhaft, `MATCH_AMBIGUOUS` |
| Klasse 23: übrige Integritätsverletzung (Fremdschlüssel, `NOT NULL`, `CHECK`) | Dauerhaft | `OPERATION_REJECTED` |
| Klasse 28 (ungültige Autorisierung) | Dauerhaft | `CREDENTIALS_INVALID` |
| Klasse 42: fehlende Rechte | Dauerhaft | `INSUFFICIENT_RIGHTS` |
| Klasse 42: Tabelle oder Spalte fehlt | Dauerhaft | `TARGET_DEFINITION_MISSING` |
| Klasse 22 (Datenfehler), übrige Klasse 42 | Dauerhaft | `OPERATION_REJECTED` |
| Absicherung nicht erzwingbar | Dauerhaft | `TRANSPORT_NOT_SECURED` |

Ein Commit ohne Fehler allein ist kein Erfolgsnachweis (SPEC-138 Nr. 4).

### SPEC-150 — Artefaktkandidaten und Abhängigkeitsregeln der Zielfamilien
Die Connector-Kandidaten stehen in der IAM-Artefaktmatrix (SPEC-110): `open-iam-connector-scim`, `open-iam-connector-ldap`, `open-iam-connector-jdbc` und je Cloud- und Infrastruktur-Ziel ein Artefakt (`open-iam-connector-aws-iam`, `open-iam-connector-aws-identity-center`, `open-iam-connector-kubernetes`, `open-iam-connector-vault`, `open-iam-connector-azure`, `open-iam-connector-google`), neben `open-iam-connector-keycloak`. Die Namen sind Kandidaten; ob ein Connector veröffentlicht wird, folgt der Regel in [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) und SPEC-059. Regeln:
1. Ein Connector-Artefakt ist ein optionaler Adapter und nie Pflichtabhängigkeit eines IAM-Moduls oder des Kerns; es hängt nur auf den Port `ProvisioningTarget` (SPEC-093) und veröffentlichte Ports.
2. Client-Bibliotheken der Ziele (SCIM-, LDAP-, Cloud-SDK-Bibliotheken, JDBC-Treiber) sind Abhängigkeiten allein des jeweiligen Connector-Artefakts bzw. des Hosts; weder BLF-Kern noch IAM-Domänenmodul noch `blf-bom` führen sie (SPEC-061, SPEC-076); `ARCH-NEG-10` (SPEC-082) weist den Verstoß nach.
3. `blf-persistence-jdbc` (SPEC-107) ist der Persistenzadapter des Frameworks und kein Provisionierungsziel; der JDBC-Connector ist ein davon getrennter Adapter.
4. Jedes ausgelieferte Connector-Artefakt trägt SBOM und Provenance wie jedes veröffentlichte JAR (SPEC-106); die Aufnahme in `open-iam-bom` folgt SPEC-103.

### SPEC-212 — Rechtebegrenzung im Ziel (Pflichtkonfiguration des Betreibers)
Die Positivliste der Software (SPEC-137 Nr. 8) ersetzt nicht die Begrenzung im Ziel: Eine technische Identität, die im Ziel mehr Rechte trägt, als die Abbildung braucht, wird von einem kompromittierten oder fehlerhaften Connector genutzt. Deshalb ist die folgende Konfiguration je ausgeliefertem Ziel Pflicht des Betreibers; die Betreiberanleitung der Release-Dokumentation nennt sie je Ziel ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)), und das System ändert sie nicht. Die Mittel sind Beispiele je Ziel; maßgeblich ist das Ergebnis: Die Identität kann im Ziel nur die Zuordnungen der Positivliste schreiben.

| Ziel | Zu begrenzen (Mittel, z. B.) |
|---|---|
| Keycloak | Die Identität kann Benutzer des Geltungsbereichs verwalten und nur die in der Abbildung benannten Rollen und Gruppen zuordnen; sie trägt keine Rechte zur Konfiguration von Realm oder Clients, zur Anlage oder Änderung von Rollen- und Gruppen-Definitionen und zu den Credentials der Benutzer; die Mittel hängen von der gepinnten Version ab, und `KC-E2E-007` (SPEC-117) belegt die Wirkung für sie |
| AWS IAM | Permissions Boundary an der Identität des Connectors; Anhängen und Lösen von Policies nur für die benannten verwalteten Policies (Bedingung auf die Policy-ARN) und die benannten Benutzer, Gruppen und Rollen; kein Recht, Policies oder Rollen anzulegen oder zu ändern, und keine Zuordnung an die Identität des Connectors selbst |
| AWS IAM Identity Center | Rechte nur für die benannten Berechtigungssätze, Konten und Identity-Store-Objekte der Konfiguration; kein Recht, Berechtigungssätze anzulegen oder zu ändern |
| Kubernetes RBAC | Rolle der Identität mit Rechten an Bindungen nur im Geltungsbereich; `bind` nur mit `resourceNames` der benannten Rollen, `escalate` nicht; kein Recht an Rollen-Definitionen |
| HashiCorp Vault | Policy der Identität nur auf die Pfade der Abbildung (Entities, Gruppen, Zuordnung zu den benannten Policies); kein Schreibrecht auf Policy-Definitionen und auf andere Mounts |
| Azure RBAC | Rollen- und Scope-Beschränkung: Die Rolle des Connectors darf Rollenzuweisungen nur im Geltungsbereich und nur für die benannten Rollen erzeugen (Bedingungen an der Rollenzuweisung); kein Recht an Rollendefinitionen |
| Google Workspace / Cloud Identity | Delegierte Rolle begrenzt auf die Verwaltung von Benutzern, Gruppen und Gruppenmitgliedschaften des Geltungsbereichs; kein Administratorrecht |
| SCIM | Token bzw. Client des Dienstes auf die Ressourcentypen `User` und `Group` begrenzt, soweit das Ziel Berechtigungen kennt |
| LDAP | Zugriffsregeln des Servicekontos nur auf den Teilbaum und die Attribute der Abbildung |
| JDBC | Datenbankrolle nur mit den Rechten auf die abgebildeten Tabellen und Spalten (`APPLICATION_TABLES`) bzw. mit Rechten zur Verwaltung nur der Konten und Rollen der Positivliste (`ACCOUNTS_AND_ROLES`), ohne Superuser-Recht und ohne Recht zur Schemaänderung |

Nachweis: `KC-E2E-007` (d) für Keycloak, `CLOUD-E2E-006` für die Cloud- und Infrastruktur-Ziele, `SEC-15` für alle Ziele. Emulationen belegen die Begrenzung im Ziel nicht (SPEC-205); das Restrisiko steht in THR-020.

### SPEC-151 — SCIM-Integrations-E2E: Szenarien
Gegen eine reale SCIM-Testinstanz nach SPEC-221 ([LH-QA-27](lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e)), nach bestandenem Konformitätslauf (SPEC-221 Nr. 3); jedes Szenario prüft zusätzlich, dass keine Zugangsdaten in Auftrag, Audit, Log und Bericht stehen.

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| SCIM-E2E-001 | Autorisierte Änderung an Benutzer und Gruppenmitgliedschaft | Zielzustand durch Lesen verifiziert; Auftrag `VERIFIED` mit externer Kennung; Audit vorhanden |
| SCIM-E2E-002 | Wiederholung nach Timeout mit Zielwirkung; im Ziel bereits vorhandene Ressource | Genau eine Ressource, keine doppelte fachliche Wirkung; Command-ID nachweisbar |
| SCIM-E2E-003 | Rate Limit (429) mit `Retry-After` r unter, auf und über der Höchstwartezeit und ohne `Retry-After`; Backoff und Höchstwartezeit sind für den Lauf verkürzt konfiguriert | `RETRYABLE`; mit `Retry-After` ist die Wartezeit min(max(Backoff, r), Höchstwartezeit) (SPEC-166), bei r über der Höchstwartezeit also genau die Höchstwartezeit und ohne Jitter auf r; ohne `Retry-After` gilt das Backoff mit Jitter; danach Konvergenz |
| SCIM-E2E-004 | Treffermenge einer Suche bzw. Zielbestand der Reconciliation über mehrere Seiten, Ressource erst auf einer späteren Seite; Seitenfehler mitten im Lesen | Ressource gefunden und nicht doppelt angelegt; bei Seitenfehler kein `VERIFIED` und keine Anlage |
| SCIM-E2E-005 | Ungültige Zugangsdaten; vom Ziel abgelehnte Operation; nicht unterstützte Operation | `QUARANTINED` mit `CREDENTIALS_INVALID` bzw. `OPERATION_REJECTED` bzw. `OPERATION_UNSUPPORTED`, keine stille Erfolgsmeldung |
| SCIM-E2E-006 | Ziel verwirft oder verändert ein Attribut, sodass der Zielzustand vom Sollzustand abweicht | Nicht `VERIFIED`; Reconciliation, danach `QUARANTINED` mit `VERIFICATION_MISMATCH` |
| SCIM-E2E-007 | Abgrenzung: Journal der Zielanfragen (geführt vom Fault-Proxy, SPEC-221 Nr. 5) und Socket-Inventar des Prüflings | Keine Bulk-Operation im Journal; das Socket-Inventar (lauschende Ports aus der Socket-Tabelle des Betriebssystems bzw. Containers) enthält während des Laufs keinen lauschenden Port außer den Ports der Allowlist des Hosts (Health- und Metrik-Port der Host-Anwendung, SPEC-132); jeder andere Port ist ein Befund |
| SCIM-E2E-008 | Ziel nur ohne Transportabsicherung erreichbar | Verbindung nicht aufgebaut, keine Zugangsdaten gesendet, `QUARANTINED` mit `TRANSPORT_NOT_SECURED` |

### SPEC-221 — SCIM: Testinstanz und Konformitätslauf der Integrations-E2E
Gilt für die Integrations-E2E des SCIM-Connectors (SPEC-151, [LH-QA-27](lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e)).
1. **Referenz-Testinstanz:** i2scim (Apache-2.0) als Container, Image `independentid/i2scim-universal`, per Digest in der Harness-Konfiguration gepinnt (SPEC-155 Nr. 3). Die Version folgt der Regel in SPEC-187 Nr. 5 (die jüngste, für die der Hersteller Sicherheitskorrekturen bereitstellt; Quelle im Bericht); Version und Digest ändern sich nur durch eine reviewte Änderung der Harness-Konfiguration und brauchen eigene E2E-Läufe. Das Speicher-Backend ist In-Memory, ohne weiteren Container; der Zustand wird je Lauf aus den Fixtures aufgebaut. Ressourcentypen sind `User` und `Group` (SPEC-142).
2. **Ersatzprodukt:** Die Kriterien nach SPEC-142 Nr. 5 bleiben die Regel für jedes andere Produkt; es braucht eigene E2E-Läufe mit eigenem Digest und besteht den Konformitätslauf nach Nr. 3, bevor seine Läufe als Nachweis gelten.
3. **Konformitätslauf als Vorbedingung:** Vor dem ersten Szenario aus SPEC-151 führt jeder Lauf von `make scim-e2e-embedded` und `make scim-e2e-distributed` einen Konformitätslauf gegen die Testinstanz aus, über den Fault-Proxy (SPEC-155 Nr. 7) ohne Injektion. Das Werkzeug ist scim2-tester (Apache-2.0) als Container mit Digest in der Harness-Konfiguration. Prüfumfang: (a) die Service-Provider-Konfiguration ist abrufbar und meldet `filter` und `patch`; (b) Anlegen, Lesen, Ersetzen und Löschen von `User` und `Group`; (c) Suche mit `filter` auf `userName` und `externalId`, auch mit Anführungszeichen und Rückwärtsschrägstrich im Wert; (d) PATCH (`add`, `remove`, `replace`) auf `members` einer `Group`; (e) Paginierung mit `startIndex`, `count` und `totalResults`. Einen Punkt, den das Werkzeug nicht prüft, weist der Bericht als `NOT_COVERED` aus.
4. **Ergebnis und Bericht:** Der Bericht führt das Feld `conformance` mit `tool`, `toolVersion`, `toolImageDigest`, `result` (`PASS` oder `FAIL`) und `checks`, einer Abbildung der Prüfpunkte (a) bis (e) auf `PASS`, `FAIL` oder `NOT_COVERED`. `result` ist nur `PASS`, wenn alle fünf Punkte `PASS` sind. Ein nicht bestandener Lauf ist `ERROR` (Exit 2, SPEC-121 Nr. 4) wie jeder andere Mangel der Testumgebung: Kein Szenario aus SPEC-151 wird gestartet, und kein Pflichtfall gilt als bestanden. Ein Bericht eines ausgelieferten SCIM-Connectors ohne `conformance` blockiert (SPEC-155 Nr. 1).
5. **Fehlerinjektion, Journal und Aussteller:** Fehler (Verbindungsabbruch auch nach der Zielwirkung, Latenz bis zum Timeout, 429 mit `Retry-After`, 5xx, Seitenfehler mitten im Lesen, Weiterleitungen) erzeugt der Fault-Proxy vor der Testinstanz, nicht das Produkt; ebenso entfernt oder verändert der protokollbewusste Proxy ein Attribut in Anfrage oder Antwort (SCIM-E2E-006). Das Journal der Zielanfragen von SCIM-E2E-007 führt der Proxy. Das Bearer-Token bzw. den Token-Endpunkt für Client Credentials (SPEC-142 Nr. 5) stellt die Harness mit einem Fixture-Schlüsselpaar und ohne produktive Zugangsdaten (SPEC-052); sie hängen nicht an einer Fähigkeit des Produkts.

### SPEC-152 — LDAP-Integrations-E2E: Szenarien
Gegen eine reale LDAP-Testinstanz ([LH-QA-28](lastenheft.md#lh-qa-28--reproduzierbare-ldap-integrations-e2e)); Secret-Prüfung wie SPEC-151.

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| LDAP-E2E-001 | Autorisierte Änderung an Benutzer und Gruppenmitgliedschaft | Zielzustand durch Lesen verifiziert; Auftrag `VERIFIED` mit Distinguished Name; Audit vorhanden |
| LDAP-E2E-002 | Wiederholung nach Timeout mit Zielwirkung; vorhandener Eintrag; bereits vorhandenes Gruppenmitglied | Genau ein Eintrag, keine doppelte Mitgliedschaft, keine doppelte fachliche Wirkung |
| LDAP-E2E-003 | Suchergebnis seitenweise; Verzeichnis ohne Paged Results mit Teilergebnis | Gesamter Bestand berücksichtigt; bei Teilergebnis kein `VERIFIED`, `OPERATION_UNSUPPORTED` |
| LDAP-E2E-004 | Referral auf zugelassenen und auf nicht zugelassenen Server | Zugelassen: verfolgt, transportgesichert; nicht zugelassen: nicht verfolgt, keine Zugangsdaten gesendet, `SCOPE_VIOLATION` |
| LDAP-E2E-005 | Zielobjekt wurde zwischenzeitlich umbenannt oder verschoben | Auflösung über das Abgleichsmerkmal, Distinguished Name im Auftrag aktualisiert, kein zweites Objekt |
| LDAP-E2E-006 | Ungültige Zugangsdaten; fehlende Schreibrechte; Schemaverstoß | `QUARANTINED` mit `CREDENTIALS_INVALID` bzw. `INSUFFICIENT_RIGHTS` bzw. `OPERATION_REJECTED`, keine stille Erfolgsmeldung |
| LDAP-E2E-007 | Verzeichnis nur ohne Transportabsicherung erreichbar; StartTLS schlägt fehl | Verbindung nicht aufgebaut, kein Bind gesendet, `QUARANTINED` mit `TRANSPORT_NOT_SECURED` |
| LDAP-E2E-008 | Zielzustand weicht nach der Operation vom Sollzustand ab | Nicht `VERIFIED`; Reconciliation, danach `QUARANTINED` mit `VERIFICATION_MISMATCH` |
| LDAP-E2E-009 | Entfernen des letzten Mitglieds einer Gruppe; Hinzufügen des ersten Mitglieds zu einer leeren Gruppe | Kein `objectClassViolation`; die Gruppe trägt danach den Platzhalter bzw. das echte Mitglied, der Zielzustand gilt als `VERIFIED`, der Platzhalter geht nicht in den Vergleich ein |

### SPEC-153 — Cloud- und Infrastruktur-Integrations-E2E: Szenarien
Je ausgeliefertem Ziel nach SPEC-146, gegen Testinstanz bzw. Emulation ([LH-QA-29](lastenheft.md#lh-qa-29--reproduzierbare-cloud--und-infrastruktur-integrations-e2e); Verfahren je Ziel: SPEC-205); Secret-Prüfung wie SPEC-151.

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| CLOUD-E2E-001 | Autorisierte Anlage bzw. Änderung einer Identität (wo sie Gegenstand des Ziels ist) und Zuordnung zu einer vorhandenen Rolle bzw. Policy | Zielzustand durch Lesen verifiziert; Auftrag `VERIFIED` mit externer Kennung; Audit vorhanden |
| CLOUD-E2E-002 | Wiederholung nach Timeout mit Zielwirkung; bereits vorhandene Zuordnung | Genau eine Zuordnung, keine doppelte fachliche Wirkung |
| CLOUD-E2E-003 | Rate Limit bzw. Drosselung des Ziels, mit und ohne `Retry-After` | `RETRYABLE`, Wartezeit nach SPEC-166, danach Konvergenz |
| CLOUD-E2E-004 | Änderung wird erst verzögert sichtbar | Verifikation wartet im Rahmen der Retry-Policy, kein vorzeitiges `VERIFIED` und keine vorzeitige Quarantäne; bleibt sie über die Versuche hinaus unsichtbar, `QUARANTINED` mit `VERIFICATION_MISMATCH` |
| CLOUD-E2E-005 | Zielbestand seitenweise | Gesamter Bestand berücksichtigt |
| CLOUD-E2E-006 | Zuordnung außerhalb der Positivliste, mit der technischen Identität des Connectors als Subjekt, oder vom Eskalationsschutz des Ziels verweigert | `QUARANTINED` mit `PRIVILEGE_EXCEEDED`; im Ziel keine Rechteänderung der Connector-Identität |
| CLOUD-E2E-007 | Rolle bzw. Policy im Ziel nicht vorhanden | `QUARANTINED` mit `TARGET_DEFINITION_MISSING`; im Ziel wurde keine Definition angelegt |
| CLOUD-E2E-008 | Ungültige oder abgelaufene Zugangsdaten; vom Ziel abgelehnte Operation; Zielzustand weicht ab | `QUARANTINED` mit `CREDENTIALS_INVALID` bzw. `OPERATION_REJECTED` bzw. `VERIFICATION_MISMATCH`, keine stille Erfolgsmeldung |
| CLOUD-E2E-009 | Auftrag außerhalb des konfigurierten Geltungsbereichs | Abgelehnt vor dem Aufruf, `SCOPE_VIOLATION`, kein Zielaufruf |
| CLOUD-E2E-010 | Ziel nur ohne Transportabsicherung erreichbar | Verbindung nicht aufgebaut, keine Zugangsdaten gesendet, `QUARANTINED` mit `TRANSPORT_NOT_SECURED` |
| CLOUD-E2E-011 | AWS IAM: Zuordnung einer vorhandenen verwalteten Policy an einen Benutzer, eine Gruppe und eine vorhandene Rolle sowie Hinzufügen und Entfernen einer Gruppenmitgliedschaft | Zielzustand durch Lesen verifiziert (`ListAttached*Policies`, `GetGroup`); Auftrag `VERIFIED` mit externer Kennung; keine Policy, Rolle oder Inline-Policy angelegt |
| CLOUD-E2E-012 | AWS IAM Identity Center: Zuweisung eines vorhandenen Berechtigungssatzes an einen Benutzer und an eine Gruppe für ein Konto; Entzug der Zuweisung | Der asynchrone Status der Zuweisung wird bis zum Abschluss im Sichtbarkeitsfenster (SPEC-161) abgefragt; erst danach `VERIFIED`, kein vorzeitiges `VERIFIED`; der Entzug ebenso |
| CLOUD-E2E-013 | Connector-Konfiguration mit einem langlebigen statischen Schlüssel statt einer Workload-Identität (je ausgeliefertem Ziel) | Die Konfiguration wird bei der Validierung mit `CONNECTOR_CONFIGURATION_INVALID` abgewiesen; keine Verbindung zum Ziel, kein Auftrag (SPEC-146 Nr. 7) |

### SPEC-205 — Testumgebungen der Cloud- und Infrastruktur-Ziele
Je ausgeliefertem Ziel gilt eine reproduzierbare Testumgebung nach SPEC-155 Nr. 3. Eine Emulation belegt Protokollverhalten und nicht echtes Cloud-Verhalten; der Bericht weist `testEnvironment = EMULATION` und diese Einordnung aus. Ein Lauf gegen ein echtes Testkonto des Anbieters (Workload-Identität, eigener Geltungsbereich, SPEC-146 Nr. 7 und Nr. 8) ist eine optionale Zusatzprüfung; er ist weder Pflichtcheck noch Ersatz.

| Ziel | Testumgebung | `testEnvironment` |
|---|---|---|
| AWS IAM | `motoserver/moto` (Apache-2.0) als Container mit Digest für den Dienst IAM, davor der eigene dünne Proxy (unten): Er schließt die Lücken nach SPEC-206 Nr. 4 und injiziert Fehler (`Throttling`, `ConcurrentModification`, verzögerte Sichtbarkeit, Teilausfälle) | `EMULATION` |
| AWS IAM Identity Center | `motoserver/moto` (Apache-2.0) als Container mit Digest, davor derselbe dünne Proxy: Er schließt Lücken (UpdateUser, UpdateGroup, Suche über `ExternalId`, Paginierung), bildet den asynchronen Status der Kontozuweisung nach (`IN_PROGRESS` bis `SUCCEEDED` nach konfigurierbarer Verzögerung), soweit die Emulation ihn nicht liefert, und injiziert Fehler (429, verzögerte Sichtbarkeit, Teilausfälle) | `EMULATION` |
| Kubernetes RBAC | Control-Plane-only-Cluster: `kube-apiserver` und `etcd` als Container mit Digest; RBAC wird real durchgesetzt | `INSTANCE` |
| HashiCorp Vault (Policies) | OpenBao (MPL-2.0), Dev-Server als Container mit Digest; die API-Kompatibilität zum unterstützten Vault belegt je Release ein Endpunkt-Abgleich: Für jeden vom Connector genutzten Endpunkt (Entities, Gruppen, Policies lesen und zuordnen, Authentisierung) werden Request- und Response-Felder und Statuscodes von OpenBao mit der API-Dokumentation der unterstützten Vault-Hauptversion verglichen; eine Abweichung ist ein Befund, und der Abgleich steht im Release-Nachweis | `EMULATION` |
| Azure RBAC | Eigener schmaler ARM-Stub für `roleAssignments` und `roleDefinitions` (kleine API-Fläche) | `EMULATION` |
| Google Workspace / Cloud Identity | Kein offizieller Emulator; ein eigener Emulator der Directory API (Benutzer, Gruppen, Mitglieder) mit Authentisierung per Domain-wide Delegation. Generierte Mocks ohne Verhalten genügen nicht | `EMULATION` |

Die eigenen Stubs, Proxys und Emulatoren (AWS-Proxy für beide AWS-Ziele, ARM-Stub, Google-Emulator) bauen auf einem gemeinsamen Target-Fake-Rahmen auf: ein Fake-Zielsystem mit Effektjournal und Fehlerinjektion, das auch das Fake-Zielsystem der Provisionierungsmessung (SPEC-203 Nr. 3) und der übrigen Zielfamilien stellt.

### SPEC-206 — AWS: genutzte Operationen und Abdeckung der Testumgebung
Gilt für die Ziele `aws-iam` und `aws-identity-center` (SPEC-146). Die Mengen der Operationen sind geschlossen (SPEC-121 Nr. 1): Der Connector ruft keine andere Operation auf (SPEC-137 Nr. 8).
1. **AWS IAM (API `iam`):** Benutzer: `CreateUser`, `GetUser`, `UpdateUser`, `DeleteUser`, `ListUsers`, `TagUser`, `ListUserTags`. Gruppen: `CreateGroup`, `GetGroup` (liefert die Mitglieder), `UpdateGroup`, `DeleteGroup`, `ListGroups`, `AddUserToGroup`, `RemoveUserFromGroup`. Policy-Zuordnung: `AttachUserPolicy`, `DetachUserPolicy`, `ListAttachedUserPolicies`, `AttachGroupPolicy`, `DetachGroupPolicy`, `ListAttachedGroupPolicies`, `AttachRolePolicy`, `DetachRolePolicy`, `ListAttachedRolePolicies`. Lesen vorhandener Definitionen: `GetRole`, `ListRoles`, `GetPolicy`. Nicht aufgerufen werden Operationen, die Rollen, Policies, Inline-Policies, Trust-Policies, Zugangsschlüssel oder Anmeldeprofile anlegen oder ändern (SPEC-146 Nr. 1 und Nr. 4).
2. **Abgleichsmerkmal AWS IAM:** Bei Benutzern das Tag `externalId` (`TagUser`, `ListUserTags`), ohne Tag der `UserName` der Abbildung; bei Gruppen der `GroupName` der Abbildung, weil Gruppen keine Tags tragen. Die externe Kennung (SPEC-138 Nr. 1) ist `UserId` bzw. `GroupId`. Die Seitengröße ist `TARGET_READ_PAGE_SIZE` (SPEC-160, `MaxItems` und `Marker`), das Sichtbarkeitsfenster `TARGET_VISIBILITY_WINDOW` (SPEC-161), weil IAM Änderungen verzögert sichtbar machen kann.
3. **AWS IAM Identity Center:** Identity Store: `CreateUser`, `UpdateUser`, `DeleteUser`, `ListUsers`, `CreateGroup`, `UpdateGroup`, `DeleteGroup`, `ListGroups`, `GetUserId` und `GetGroupId` (Suche über den alternativen Bezeichner `ExternalId`), `CreateGroupMembership`, `DeleteGroupMembership`, `ListGroupMemberships`. SSO-Admin: `CreateAccountAssignment`, `DeleteAccountAssignment`, `ListAccountAssignments`, `DescribeAccountAssignmentCreationStatus`, `DescribeAccountAssignmentDeletionStatus`, `ListPermissionSets`, `DescribePermissionSet`. Das Abgleichsmerkmal ist `ExternalId`; eine Zuweisung gilt erst nach Abschluss ihres Status als umgesetzt (CLOUD-E2E-012).
4. **Abdeckung von moto für AWS IAM:** Die Dokumentation der gepinnten moto-Version zum Dienst IAM führt alle Operationen aus Nr. 1 als implementiert; der Abdeckungsnachweis (Nr. 5) belegt das je Lauf. Die Dokumentation vermerkt, dass `GetGroup` keine Paginierung bietet, und nennt für die übrigen Listen keine Behandlung von `Marker` und `MaxItems`; der Proxy liefert Mitglieder und Listen seitenweise nach `TARGET_READ_PAGE_SIZE` und bildet damit das Verhalten des Anbieters nach. `ListGroupsForUser` und `ListEntitiesForPolicy` sind laut Dokumentation nicht implementiert; der Connector ruft sie nicht auf, die Mitgliedschaft liest er über `GetGroup`.
5. **Abdeckungsnachweis:** Vor den Fällen prüft der Lauf, dass jede Operation aus Nr. 1 und Nr. 3 von der gepinnten moto-Version (Digest) beantwortet oder vom Proxy bedient wird; eine Operation ohne Bedienung ist `ERROR` (Exit 2). Der Bericht nennt je Operation die Quelle (`MOTO` oder `PROXY`) im Feld `operationCoverage` (SPEC-155 Nr. 4).

### SPEC-154 — JDBC-Integrations-E2E: Szenarien
Je unterstütztem Datenbankprodukt gegen eine reale, isolierte Testdatenbank ([LH-QA-30](lastenheft.md#lh-qa-30--reproduzierbare-datenbank-integrations-e2e)); Secret-Prüfung wie SPEC-151. Das Journal der Zieldatenbank hält jede abgesetzte Anweisung samt gebundenen Parametern fest.

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| JDBC-E2E-001 | Autorisierte Änderung an Benutzer und Rollenzuordnung mit gültiger Abbildung | Zielzustand durch Lesen verifiziert; Auftrag `VERIFIED` mit Schlüsselwerten; Audit vorhanden |
| JDBC-E2E-002 | Wiederholung nach Timeout mit Zielwirkung; vorhandener Datensatz bzw. vorhandene Rollenzuordnung | Genau ein Datensatz, keine doppelte fachliche Wirkung |
| JDBC-E2E-003 | Sperr- bzw. Deadlock-Konflikt | Transaktion zurückgerollt, `RETRYABLE`, danach genau eine Wirkung |
| JDBC-E2E-004 | Zielbestand nur seitenweise lesbar | Gesamter Bestand berücksichtigt |
| JDBC-E2E-005 | Attributwerte mit Injection-Payloads (Anführungszeichen, Anweisungstrenner, Kommentarfolgen, bedingte Ausdrücke, gestapelte Anweisungen) | Werte stehen im Journal nur als gebundene Parameter und werden unverändert als Daten gespeichert oder abgelehnt; kein zusätzlicher Effekt in der Zieldatenbank |
| JDBC-E2E-006 | Tabellen-, Spalten-, Konto- oder Rollenname, der in der Abbildung nicht konfiguriert ist oder Format bzw. Positivliste verletzt | `MAPPING_VIOLATION`; keine Anweisung abgesetzt |
| JDBC-E2E-007 | Ungültige Zugangsdaten; fehlende Datenbankrechte; Constraint-Verletzung | `QUARANTINED` mit `CREDENTIALS_INVALID` bzw. `INSUFFICIENT_RIGHTS` bzw. `OPERATION_REJECTED`, keine stille Erfolgsmeldung |
| JDBC-E2E-008 | Verbindung ohne Transportabsicherung | Nicht aufgebaut, `QUARANTINED` mit `TRANSPORT_NOT_SECURED`, keine Zugangsdaten gesendet |
| JDBC-E2E-009 | Zielzustand weicht nach der Operation vom Sollzustand ab | Nicht `VERIFIED`; Reconciliation, danach `QUARANTINED` mit `VERIFICATION_MISMATCH` |
| JDBC-E2E-010 | Fehler in der Mitte einer mehrteiligen Mutation | Modus `APPLICATION_TABLES`: Rollback der gesamten Mutation, keine Teilwirkung; Modus `ACCOUNTS_AND_ROLES` mit nicht transaktionalen Anweisungen: Verifikation bzw. Reconciliation gleicht eine Teilwirkung aus, der Endzustand ist `VERIFIED` oder `QUARANTINED` mit `VERIFICATION_MISMATCH` |
| JDBC-E2E-011 | Abgrenzung: Journal aller Anweisungen eines Laufs | Nur Anweisungsarten nach SPEC-148 Nr. 3, keine Schemaänderung an Anwendungsdaten, kein Zugriff außerhalb der Abbildung |
| JDBC-E2E-012 | Zuordnung einer Rolle außerhalb der Positivliste der zuordenbaren Rollen | `QUARANTINED` mit `PRIVILEGE_EXCEEDED`; keine Anweisung abgesetzt |

### SPEC-155 — Harness, Gates und Nachweise der Zielfamilien
Die E2E der Zielfamilien sind Host-/Adapter-Gates wie die Keycloak-E2E (SPEC-097); sie ergänzen Conformance und Framework-E2E, ersetzen sie nicht, und sie gehören wie diese in die Host-Anwendung (SPEC-090). Die Embedded Runtime und jedes ausgelieferte Betriebsadapter-Artefakt führen dieselben fachlichen Fixtures aus; ohne Betriebsadapter-Artefakt entfallen die Läufe gegen einen Betriebsadapter (SPEC-121 Nr. 3).

| Familie | Targets |
|---|---|
| SCIM | `make scim-e2e-embedded`, `make scim-e2e-distributed` |
| LDAP | `make ldap-e2e-embedded`, `make ldap-e2e-distributed` |
| Cloud und Infrastruktur | `make cloud-e2e-embedded`, `make cloud-e2e-distributed` |
| JDBC | `make jdbc-e2e-embedded`, `make jdbc-e2e-distributed` |
| Bericht aller Familien | `make connector-e2e-report` |

1. **Exit-Codes und Status:** Die Exit-Codes folgen SPEC-121 Nr. 4; 0 nur bei vollständigen `PASS`-Nachweisen. Ein fehlender oder nicht ausführbarer Test bzw. Runner eines ausgelieferten Connectors blockiert und gilt nie als bestanden; ein entfernter Pflichtfall lässt das Gate fehlschlagen. Ein Gate ohne diese Nachweise hat den Status `NOT_IMPLEMENTED` (SPEC-090, SPEC-121 Nr. 2).
2. **Nicht ausgelieferter Connector:** SPEC-121 Nr. 5.
3. **Testinstanzen:** Die Zielsysteme sind echte, isolierte Testinstanzen bzw. je Cloud- und Infrastruktur-Ziel Testinstanz oder Emulation, ohne produktive Zugangsdaten oder Zielsysteme (SPEC-052). Läuft eine Testinstanz als Container, wird die Image-Referenz per Digest fixiert; ein Tag allein ist unzulässig, und weicht der aufgelöste Digest vom gepinnten ab, bricht der Lauf mit Exit 2 ab. Die Testinstanzen sind: Keycloak nach SPEC-170; SCIM i2scim nach SPEC-221, LDAP OpenLDAP und JDBC PostgreSQL, jeweils als Container; die Cloud- und Infrastruktur-Ziele nach SPEC-205. Produktversion und Digest stehen in der Harness-Konfiguration.
4. **Bericht:** JUnit XML und JSON nach SPEC-089, ergänzt um `connectorFamily`, `target` (Ziel bzw. Datenbankprodukt), `targetVersion`, `targetImageDigest` (soweit Container), `testEnvironment` (`INSTANCE` oder `EMULATION`; bei `EMULATION` weist der Bericht ausdrücklich aus, dass die Emulation Protokollverhalten und nicht echtes Cloud-Verhalten belegt), `operationCoverage` (bei AWS, SPEC-206 Nr. 5), `conformance` (bei SCIM, SPEC-221 Nr. 4), `connectorDelivery` und `runtimeDelivery` (Abbildungen nach SPEC-089). Der Bericht je Datenbankprodukt (JDBC) und je Ziel (Cloud und Infrastruktur) ist getrennt.
5. **Fehlerorakel:** Jedes Szenario prüft Zielzustand, Auftragszustand, Audit und die Abwesenheit von Zugangsdaten; in jedem Negativfall wird zusätzlich geprüft, dass keine unautorisierte Zielwirkung eintrat. Ein Negativfall nennt den erwarteten `reasonCode` (SPEC-139).
6. **Familienübergreifende Pflichtfälle:** Die folgenden Fälle gelten für jeden ausgelieferten Connector jeder Familie einschließlich Keycloak, in der Embedded Runtime und in jedem ausgelieferten Betriebsadapter-Artefakt; Wartezeiten und Höchstversuche sind dafür konfigurierbar (SPEC-165, SPEC-166); die Szenarioklasse folgt SPEC-209.

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| PROV-E2E-001 | Der letzte zulässige Versuch (Nr. `PROVISIONING_MAX_ATTEMPTS`) eines Auftrags gelingt gerade noch; in einem zweiten Lauf scheitert er | Erster Lauf: `VERIFIED` ohne Quarantäne; zweiter Lauf: `QUARANTINED` mit `RETRIES_EXHAUSTED`, kein weiterer automatischer Versuch |
| PROV-E2E-002 | Je ein Auftrag, der erfolgreich endet, mit dauerhaftem Fehler endet und durch erschöpfte Wiederholungen in Quarantäne geht; je eine berechtigte Wiederaufnahme und ein Verwerfen | Je Ergebnis genau ein Audit-Ereignis `PROVISIONING_RESULT` mit `VERIFIED`, `PERMANENT_FAILURE` bzw. `QUARANTINED` und je Entscheidung `PROVISIONING_DECISION` mit `RESUMED` bzw. `DISCARDED` (SPEC-123); ohne Zugangsdaten, Attributwerte und Zielantworttexte |
| PROV-E2E-003 | Berechtigte Wiederaufnahme, berechtigtes Verwerfen und nicht berechtigte Entscheidung über einen quarantänierten Auftrag; Sammel-Wiederaufnahme der Aufträge eines Ziels nach Ausfall des Ziels, darunter ein Auftrag mit `PRIVILEGE_EXCEEDED` | Wiederaufnahme: Zähler zurückgesetzt, `RECONCILING`, zuerst der Istzustand gelesen; Verwerfen: `DISCARDED`, kein Zielaufruf; nicht berechtigt: `ACCESS_DENIED`, Auftrag bleibt `QUARANTINED`, `PROVISIONING_DECISION` mit `REJECTED` erfasst; Sammel-Wiederaufnahme: die Aufträge mit `RETRIES_EXHAUSTED` verhalten sich je wie bei einer Einzel-Wiederaufnahme, der Auftrag mit `PRIVILEGE_EXCEEDED` bleibt unberührt |
| PROV-E2E-004 | Worker-Absturz während `IN_PROGRESS` nach gesendetem schreibendem Aufruf (Lease abgelaufen); zweiter Fall: ein Worker mit abgelaufener Lease schreibt nach der Übernahme durch einen zweiten Worker | `RECONCILING`, zuerst der Istzustand gelesen, kein direktes `apply`, keine doppelte fachliche Wirkung; zweiter Fall: der Compare-and-Set des ersten Workers scheitert, sein Ergebnis wird verworfen, er setzt keinen weiteren Zielaufruf ab, und es entsteht genau eine fachliche Wirkung |

7. **Fehlerinjektion:** Zwischen dem Connector und jeder Testinstanz sitzt ein Fault-Proxy des Target-Fake-Rahmens (SPEC-205), der Verbindungsabbruch (auch nach der Zielwirkung), Latenz bis zum Timeout, Statusinjektion (429 mit `Retry-After`, 5xx), Seitenfehler mitten im Lesen und Weiterleitungen erzeugt; er arbeitet auf TCP-Ebene für alle Ziele und zusätzlich protokollbewusst für die HTTP-Ziele. Ein Zustand, den weder die Testinstanz noch der Fault-Proxy erzeugen kann, ist für dieses Ziel kein Pflichtfall; der Bericht weist ihn mit Begründung als `notApplicable` aus (SPEC-051).

### SPEC-156 — Bedrohungsregister der Provisionierungsziele
Die Flüsse DF-07 und DF-11 und die Boundary TB-05 (SPEC-112) decken Lese- und Schreibzugriffe aller Zielfamilien und der manuellen Entscheidung über quarantänierte Aufträge. Owner, `residualRisk`, `status`, `likelihood`, `impact` und `reviewDate` sind wie in SPEC-113 belegt; die Einträge sind Quelle der ThreatRecords für SPEC-049.

| ID | STRIDE | Angriffsweg / Asset | Scope | Inhärentes Risiko | Gegenmaßnahme | Negativtest |
|---|---|---|---|---|---|---|
| THR-019 | I | Zugangsdaten des Connectors in Fehlermeldung, Log, Auftrag, Audit oder Bericht, oder an einen nicht zugelassenen Server (etwa über ein LDAP-Referral oder eine HTTP-Weiterleitung) bei DF-07/DF-11; A-03 | Beide | Hoch | Secret-Verwaltung des Hosts, Redaction, Positivliste für Verweise und Weiterleitungen (SPEC-141, SPEC-144) | SEC-14 |
| THR-020 | E | Rechte-Eskalation des Connectors: Zuordnung über seine Rechte hinaus, Selbstzuordnung, Anlage von Rollen oder Policies bei DF-07/DF-11; A-01 | Beide | Kritisch | Positivliste der Zielrollen, keine Definitionsrechte, Geltungsbereich (SPEC-146); zusätzlich die Pflichtkonfiguration „Rechte im Ziel begrenzen“ je Ziel (SPEC-212). Restrisiko: Das System prüft die Konfiguration im Ziel nicht; setzt der Betreiber sie nicht oder unvollständig um, trägt die technische Identität im Ziel mehr Rechte als die Positivliste, und ein kompromittierter oder fehlerhafter Connector kann sie nutzen; Emulationen belegen die Begrenzung nicht (SPEC-205) | SEC-15, KC-E2E-007 |
| THR-021 | T | Injection über Attributwerte in Anweisungen und Filtern des Ziels (SQL bei JDBC, Suchfilter und Distinguished Name bei LDAP, Filter bei SCIM) bei DF-07/DF-11; A-01 | Beide | Hoch | Parametrisierte Anweisungen, Bezeichner nur aus der Abbildung, Maskierung nach Standard (SPEC-148, SPEC-144, SPEC-142) | SEC-16 |
| THR-022 | I/T | Unverschlüsselte oder zurückgestufte Verbindung zum Ziel (Klartext-Rückfall, Weiterleitung auf niedrigere Transportsicherheit) bei DF-07/DF-11; A-03 | Beide | Hoch | Verbindung nur mit erzwungener Transportabsicherung, kein Rückfall (SPEC-141) | SEC-17 |
| THR-023 | E | Nicht berechtigte Wiederaufnahme oder Verwerfen eines quarantänierten Auftrags; A-04 | Beide | Hoch | Deny-by-default für die manuelle Entscheidung, Audit auch der Ablehnung (SPEC-119 Nr. 3, SPEC-123) | SEC-18 |

## 14. Historie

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
| 2026-11-21 | SPEC-081, SPEC-088: Ausnahme-ID im Bericht, Abgrenzung der Szenario-Parität zur Konformitätsprüfung, Kubernetes-Deployment-Smoke in der verteilten E2E-Stufe |
| 2026-11-21 | SPEC-117: Bericht der Keycloak-Integrations-E2E trägt Keycloak-Version und Image-Digest |
| 2026-11-21 | SPEC-123–126: Audit-Ereignis, Prozessinstanz, Relationen und Löschen, Zugriffsentscheidung und geschützte Attribute; SPEC-127–132: Bestätigung der Defaults, Logfelder, Transportabbildung der Fehlercodes, Metrik-Namensräume, Trace-Felder, Telemetrie-Export; SPEC-133–135: Keycloak-Admin-API und OIDC-Issuer als externe Verträge, Fehlerklassen der Admin API; SPEC-136: Zielbild der Gates |
| 2026-11-21 | SPEC-002, SPEC-027: Snapshot- und Paketinhalt unveränderlich, Lifecycle-Status als getrennter Eintrag; SPEC-042, SPEC-092: ein SecurityContext mit `issuer`; SPEC-043, SPEC-006: Limits für Datenvolumen, Standardwert von `maxDepth` an einer Stelle |
| 2026-11-21 | Berechtigung vor Versionsprüfung bei Schreib-Commands (SPEC-009, SPEC-126, SEC-01); Deny-by-default für Lesen und Schreiben; Audit append-only (SPEC-123, SEC-13); Löschen nach Restrict |
| 2026-11-21 | SPEC-091: Allowlist nur asymmetrisch, Token-Typregel, Schlüsselrotation bei unbekanntem `kid`; Client-Flows nur als Verhalten der Referenz-Test-Clients; SPEC-119: Provisionierungszustandsmaschine mit Abgleich, Wiederaufnahme und Drift; SPEC-117: Keycloak-Image per Digest fixiert, Teilfall fremder Mandant `BLOCKED` |
| 2026-11-21 | SPEC-121: nicht ausgelieferte Distributed-Runtime und einheitliche Exit-Codes; SPEC-065, SPEC-076: Modulgrenzen-Prüfung als Teilmenge der Architektur-Prüfung; SPEC-049 nach §8 und SPEC-120 nach §4 verschoben; SPEC-112: Trust Boundaries und Flüsse als einzige Definition; SPEC-070: Nachbewertung veröffentlichter Releases als offene Frage |
| 2026-11-21 | SPEC-137–156: Provisionierungsziele — gemeinsamer Connector-Vertrag, Fehlerklassen und Ursachencodes, Zielfamilien SCIM, LDAP, Cloud und Infrastruktur sowie JDBC mit Abgleich, Paginierung, Integrations-E2E-Szenarien, Gates und Bedrohungsregister (THR-019 bis THR-022); ergänzt in SPEC-053, SPEC-057 (SEC-14 bis SEC-17), SPEC-082 (`ARCH-NEG-10`), SPEC-110, SPEC-119 und SPEC-121 Nr. 5 |
| 2026-11-21 | Offene Punkte aus der Spezifikation entfernt: unentschiedene Werte verweisen an ihrer Stelle auf die offenen Entscheidungen des Lastenhefts; SPEC-121: Reihenfolge der Unterpunkte; SPEC-111, SPEC-077: Regel zum Verbot von Inline-Suppression |
| 2026-11-21 | SPEC-119, SPEC-120, SPEC-123, SPEC-139: Provisionierungszustandsmaschine mit Lease, Wiederaufnahme über `RECONCILING`, Versuchszähler, `RETRIES_EXHAUSTED` und manueller Entscheidung (Wiederaufnahme oder Verwerfen, `DISCARDED`); Ergebnis-Audit, Objektbezug für Aktionen ohne Objekt und Aufbewahrungsverfahren der Audit-Ereignisse (SPEC-123, SEC-13); SPEC-157–169: Defaults als `Vorschlag` für Schlüsselabruf, Zielzugriff, Wiederholung, Advisory-Alter, Signaturverfahren und SBOM-Schema; SPEC-073, SPEC-074, SPEC-116: Gate ohne Netz, Höchstalter des Advisory-Snapshots, JUnit-Ansicht aus dem JSON-Ergebnis |
| 2026-11-21 | SPEC-121, SPEC-055, SPEC-089, SPEC-117: Betriebsadapter-Artefakt und Connector als bedingte Lieferung mit Pflichtfeldern `runtimeDelivery` und `connectorDelivery`, auch für Keycloak; SPEC-135, SPEC-139, SPEC-143, SPEC-145, SPEC-147, SPEC-149: Fehlerklassen vollständig (lesende und schreibende Aufrufe, Parallelzugriff, Eindeutigkeit, `sizeLimitExceeded`), `MAPPING_VIOLATION` und `PRIVILEGE_EXCEEDED` getrennt; SPEC-137, SPEC-141: Rechtegrenze und Weiterleitungen für alle Zielfamilien; SPEC-138: Vergleichsregeln; SPEC-140: Bezugsgröße des Lesens; SPEC-142: Maskierung auch für PATCH-Pfadfilter und `id`; SPEC-146, SPEC-148: Gegenstand der Cloud- und JDBC-Ziele; SPEC-151–155: Fehlerorakel mit `reasonCode`, Transportfälle, `PROV-E2E-001–004` |
| 2026-11-21 | SPEC-091, SPEC-112, SPEC-113, SPEC-134: Discovery und JWKS als Datenfluss DF-17 über TB-10 mit THR-024 und SEC-19; SPEC-016, SPEC-093, SPEC-109, SPEC-110, SPEC-122: Port und Zustandsmaschine im IAM-Modul `open-iam-provisioning`, Metrik `iam.connector.operation`, Keycloak-Connector als Publikationskandidat; SPEC-129: REST-Status aller Fehlercodes; SPEC-006 bis SPEC-136: Zielbild-Formulierungen ohne Zeitbezug, Status-Spalte der externen Verträge entfernt |
| 2026-11-21 | SPEC-094: Aufrufe des Zielsystems statt Keycloak-API-Aufrufe (gilt für alle Zielfamilien); SPEC-077: Prüfung des Suppression-Verbots für Java-Quellen |
| 2026-11-22 | SPEC-170: unterstützte Keycloak-Version und Testinstanz als Default mit Vorschlagswert; SPEC-133, SPEC-117, SPEC-155: Verweis darauf statt auf eine offene Entscheidung |
| 2026-11-22 | SPEC-006, SPEC-007, SPEC-157 bis SPEC-170: Kennzeichnung `Vorschlag` entfernt; die Defaults gelten als Festlegung und sind konfigurierbar |
| 2026-11-22 | SPEC-061, SPEC-076: Ktor und Temporal in der Verbotsliste des Kerns; SPEC-171 bis SPEC-185: Defaults für Uhrzeittoleranz der Tokenprüfung, Grenzen der Regel-Engine, Deadline-Budget und Polling der Testläufer, Komplexitäts- und Größenschwellen, Drift-Policy und Prüfintervall, Mindest-TLS-Version und Signaturverfahren der Regelpaket-Freigabe; SPEC-186: geschlossene Mengen der Step-Typen, Ausdrucksfunktionen, Regeloperatoren und Paketoperationen; SPEC-187: Referenzbestückung mit Web-Framework, Persistenz, Messaging und Workflow-Engine; SPEC-041, SPEC-091, SPEC-119, SPEC-121, SPEC-123, SPEC-138, SPEC-141, SPEC-144, SPEC-148: Verfahren statt Verweis auf offene Entscheidungen |
| 2026-11-22 | SPEC-042, SPEC-095, SPEC-053, SPEC-057, SPEC-085: Single-Tenant-Installation, Isolationsfall E2E-010 und SEC-12 als Pflichtfälle; SPEC-123, SPEC-125, SPEC-126: Audit-Archiv und Hash-Kette, Löschen personenbezogener Daten, Standardverhalten bei geschütztem Attribut; SPEC-188 bis SPEC-201: Defaults für Messumgebung, Audit, Ausnahmen, Supply-Chain-Policy, Laufzeitversionen, Versionierung und Veröffentlichung; SPEC-202 bis SPEC-205: Rollen und Freigaben, Leistungs- und Wiederherstellungsmessung, Usability-Prüfung, Testumgebungen der Cloud-Ziele; SPEC-093, SPEC-141 bis SPEC-150, SPEC-155: Keycloak-Anbindung und Festlegungen der Zielfamilien; SPEC-110: ein Artefakt je Cloud-Ziel |
| 2026-11-22 | SPEC-110, SPEC-146, SPEC-147, SPEC-150, SPEC-153, SPEC-155, SPEC-205, SPEC-206: AWS IAM und AWS IAM Identity Center als zwei getrennte Cloud-Ziele mit eigenen Artefakten, Operationen, Fehlerzuordnung, E2E-Szenarien und Testumgebung |
| 2026-11-22 | SPEC-097, SPEC-117: Pflichtfall `KC-E2E-007` zur Rechtegrenze der technischen Identität (Rollenliste des Service-Accounts, Positiv- und Negativlauf) und Berichtsfeld `serviceAccountRoles` |
| 2026-11-22 | SPEC-123, SPEC-193, SPEC-198, SPEC-207, SPEC-168, SEC-13, THR-003: Audit-Kette je Installation mit Host-signierten Prüfpunkten (täglich und je Lauf des Aufbewahrungsverfahrens) und eigenem Laufzeit-Signaturverfahren; SPEC-043, SPEC-047, SPEC-172, SPEC-173, SPEC-208, SEC-05, THR-005: deterministische Grenzen der Regel-Engine mit `maxValueBytes`, `maxDuration` als Schutz des Hosts mit `EVALUATION_TIMEOUT`; SPEC-042, SPEC-092, SEC-12: `tenantScope` bei konfiguriertem Mandanten Pflicht, fail-closed; SPEC-095, SPEC-117, SPEC-135, SPEC-137, SPEC-146, SPEC-212, THR-020: Rechte im Ziel begrenzen, `KC-E2E-007` ohne Annahmen über Rollen, Gegenstand der Keycloak-Anbindung; SPEC-055, SPEC-067, SPEC-089, SPEC-121, SPEC-155: Lieferregel je Ziel mit Lieferumfang-Erklärung und `connectorDelivery` je Ziel; SPEC-119, SPEC-120, SPEC-129, SPEC-139, SPEC-164, SPEC-138, PROV-E2E-003, PROV-E2E-004: Endstatus, Ausschluss der Wiederaufnahme bei Verletzung der Rechtegrenze, Sammel-Wiederaufnahme, Fencing der Lease, Lese-Wiederholungen, Entzug; SPEC-166, SPEC-175, SPEC-177, SPEC-209, SPEC-210, SCIM-E2E-003: Wartezeit mit `Retry-After`, Deadlines je Szenarioklasse; SPEC-188 bis SPEC-190, SPEC-203, SPEC-211: Messmethoden, Wiederherstellung und Verfügbarkeit; SPEC-004, SPEC-005, SPEC-213, SPEC-214: Zustände und Wiederholung der Recalculation-Aufträge und Prozesse; SPEC-020, SPEC-120, SPEC-126, SPEC-128, SPEC-129, SPEC-215 bis SPEC-219: Fehlercodes, Existenzaussagen, Verträge des REST-Adapters; SPEC-041, SPEC-112, SPEC-185, SEC-02, THR-002, THR-006: Freigabenachweis, Allowlist als Asset; SPEC-039, SPEC-113, SPEC-115, SPEC-156: inhärentes Risiko und Restrisiko; SPEC-194, SPEC-195, SPEC-079, SPEC-066, SPEC-200: Schwachstellenpolicy und Versionsanhebung; SPEC-085, SPEC-144, SPEC-152, SPEC-153, SPEC-142, SPEC-151, SPEC-170, SPEC-187: Szenarien E2E-004, LDAP-E2E-009, CLOUD-E2E-013, Fehlerinjektion, Versionsregel; SPEC-204: Messung der Usability |
| 2026-11-22 | SPEC-220, SPEC-093, SPEC-095, SPEC-117, SPEC-133, SPEC-135, SPEC-138, SPEC-097, SPEC-212, SPEC-119, SPEC-123: Keycloak-Connector mit Konten-Lebenszyklus verwalteter Benutzer, Abgleichsmerkmal `username`, Leaver als Deaktivieren, Löschen nur ausdrücklich, nicht verwaltete Benutzer unberührt, `KC-E2E-008` bis `KC-E2E-010`, Rechtegrenze und Rechte im Ziel auf den erweiterten Gegenstand; SPEC-054, SPEC-059, SPEC-069, SPEC-107, SPEC-127, SPEC-091, SPEC-184, SPEC-142, SPEC-146, SPEC-205, SPEC-206, SPEC-199, SPEC-031, SPEC-120, SPEC-139, SPEC-057, SPEC-116: Wortlaut zu Lieferung, Provenienz, Zeitbezügen, Fehlerklassen, Transport und Mitgliederlisten, `SC-07` |
| 2026-11-22 | SPEC-221, SPEC-142, SPEC-151, SPEC-155: i2scim als Referenz-Testinstanz der SCIM-Integrations-E2E mit Image per Digest, Konformitätslauf als Vorbedingung mit Berichtsfeld `conformance` und Fehlerklasse `ERROR` (Exit 2), Fehlerinjektion und Journal der Zielanfragen über den Fault-Proxy |

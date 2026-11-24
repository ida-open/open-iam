# Spezifikation — Deploymentunabhängiges Business Logic Framework und IAM/IGA

**Bezug zum Lastenheft:** Diese Spezifikation präzisiert die in `spec/lastenheft.md` formulierten Anforderungen
(`LH-*`-IDs). Bei Konflikt gewinnt das Lastenheft — präzisieren ja, erweitern nie.


---

## 1. Algorithmen und Datenflüsse

### LH-FA-01.a — Typregistrierung und Snapshot-Ableitung
1. Typmodule der Anwendung und der IAM-Module aus dem Classpath laden (SPEC-253 Nr. 1, Nr. 4 und Nr. 7).
2. Typdeklarationen, Typerweiterungen (SPEC-253 Nr. 8), Referenzen, Ergänzungen und geschlossene Mengen prüfen; Fehler:
   `TYPE_REGISTRATION_INVALID` mit Feldpfad.
3. Je Typ den Snapshot deterministisch ableiten und seine Versionskennung bilden (SPEC-255 Nr. 1 und Nr. 2).
4. Die Version des Persistenzschemas prüfen (SPEC-257 Nr. 5) und die Kompatibilität gegen den aktiven Snapshot
   klassifizieren (SPEC-255 Nr. 3); eine inkompatible Änderung ohne Strategie und ein früherer Stand sind
   `SCHEMA_INCOMPATIBLE`.
5. Alle Snapshots in einer Transaktion veröffentlichen (SPEC-255 Nr. 7).

Zyklenprüfung, erlaubte Ausdrucksfunktionen und Veröffentlichung betreffen das Regelpaket (SPEC-027, SPEC-041), nicht
den Typ. Instanz anlegen: gegen den gepinnten Snapshot validieren (Pflichtattribute, Wertebereiche einschließlich
Grenzwerten, Kardinalitäten, Eindeutigkeit); bei Verstoß `SCHEMA_VALIDATION_FAILED` bzw. `UNIQUENESS_VIOLATED` mit
Attributpfad und ohne Instanz. Ein erweiterter Framework-Typ ergibt einen Snapshot (SPEC-253 Nr. 9). Diese Folge
führt die Schema-App aus, und nur sie veröffentlicht, auch bei eigener Persistenz (SPEC-269 Nr. 3); beim Start führt das
Framework die Schritte 1 bis 4 nur als Prüfung aus, veröffentlicht nichts und verweigert den Start, wenn eine
abgeleitete `version` nicht der aktiven entspricht (`SCHEMA_VERSION_MISMATCH`, SPEC-255 Nr. 7).

### LH-FA-02.a — Objektänderung
Command mit erwarteter Version empfangen; **zuerst** die Berechtigung prüfen (Policy, SPEC-126), **danach** die
erwartete Version, dann Schema-Snapshot und synchrone Invarianten; Objekt und Outbox-Eintrag atomar speichern; neue
Version zurückgeben. Ein nicht berechtigter Principal erhält `ACCESS_DENIED`, nie `OBJECT_VERSION_CONFLICT`: Der
Konflikt würde sonst Zustand eines Objekts offenlegen, das er nicht lesen darf. Bei Versionskonflikt eines berechtigten
Principals `OBJECT_VERSION_CONFLICT`.

Relationen: Eine Relationsänderung wird gegen die veröffentlichte Kardinalität und die Existenz des Ziels geprüft und
vollständig oder gar nicht gespeichert (`RELATION_INVALID`, SPEC-125). Löschen: Die Prüfungen laufen in dieser
Reihenfolge: Berechtigung, erwartete Version (`OBJECT_VERSION_CONFLICT`), eingehende Referenzen. Besteht mindestens eine
eingehende Referenz, wird die Löschung mit `OBJECT_REFERENCED` abgelehnt; sonst werden Löschung, Audit-Ereignis und
Outbox-Eintrag atomar gespeichert (SPEC-125).

### LH-FA-03.a — Recalculation
Änderungen erzeugen deduplizierbare Aufgaben `(objectId, ruleVersion, causeId, causeVersion)` (Embedded: im selben
Commit wie die Mutation; Distributed: aus den Ereignissen `ObjectChanged.v1` und `RelationChanged.v1`; SPEC-026); Worker
wertet den azyklischen Graph aus; Ergebnisse werden als versionierte Commands zurückgeschrieben. Wiederholung ist
idempotent. Eine Regel liest entlang deklarierter Relationen auch Attribute verbundener Objekte (SPEC-186 Nr. 3);
deshalb erzeugen auch die Änderung eines verbundenen Objekts und das Anlegen oder Löschen einer Relation (SPEC-125) je
eine Aufgabe für jedes Objekt, dessen Regeln über einen Pfad das geänderte Objekt bzw. die geänderte Relation lesen,
über jede Zahl von Relationsschritten bis zur Länge des Pfads (höchstens `maxDepth`, SPEC-043):
1. **Ursache:** `causeId` ist die Kennung des geänderten Objekts bzw. der geänderten Relation, `causeVersion` deren
   `version` nach der Änderung (beim Löschen die Version der Löschung). Zwei Ursachen sind nur gleich, wenn Kennung und
   Version gleich sind; gleiche Versionsnummern verschiedener Objekte werden nicht dedupliziert, eine erneut zugestellte
   Ursache schon.
2. **Betroffene Objekte:** Der `dependencyGraph` des Regelpakets (SPEC-027) nennt je Regel die Pfade, über die sie
   liest. Ist Y geändert, folgt das Framework jedem Pfad, dessen Ende ein Objekt vom Typ von Y liest, von Y aus
   rückwärts über die Relationen des Pfads; jedes so erreichte Anfangsobjekt X erhält eine Aufgabe. Ist eine Relation
   vom Typ t zwischen A und B angelegt oder gelöscht, folgt es jedem Pfad mit einem Schritt über t von A aus rückwärts
   über die Schritte vor t; beim Löschen gilt der Stand vor der Löschung.
3. **Beide Runtimes:** Die Embedded Runtime bestimmt die Objekte im Commit der Änderung, der Calculation-Consumer der
   Distributed Runtime bei der Verarbeitung des Ereignisses: den Schritt über eine gelöschte Relation aus dem Ereignis
   (`sourceId`, `targetId`, SPEC-291), die übrigen Schritte des Pfads aus dem Stand der Relationen bei der Verarbeitung
   (einen früheren Stand der Relationen führt keine Datenstruktur, SPEC-125). Ändert sich bis zur Verarbeitung keine
   Relation des Pfads, liefern beide dieselbe Menge; sonst kann sie abweichen, und weil jede solche Relationsänderung
   eigene Aufgaben erzeugt, ist das Ergebnis nach der Verarbeitung aller Aufgaben in beiden Runtimes dasselbe (Prüfung:
   E2E-002, SPEC-085).

### LH-FA-04.a — Prozessausführung
Veröffentlichte Definition referenzieren; Trigger mit eindeutiger Event-ID konsumieren; Instanzzustand persistieren;
Retry-/Timeout-Regeln anwenden; externe Effekte über idempotente Activities ausführen. Die Instanz trägt
Definition-Version, Status und Korrelations-ID (SPEC-124).

### LH-FA-05.a — Provisionierung
Sollzustand ableiten; Connector-Operation planen; Zielsystem mit stabiler Korrelationskennung aufrufen; Ergebnis, Fehler
und Wiederholungen persistieren. Zustände, Übergänge, Wiederholungsgrenze und manuelle Entscheidung über quarantänierte
Aufträge: SPEC-119 Nr. 3; Ergebnis-Audit: SPEC-123; Transportabsicherung: SPEC-141 Nr. 3; gemeinsamer Vertrag der
Connectoren und Zielfamilien: SPEC-137; Umgang mit einer Abweichung des Zielzustands (Drift): SPEC-182; Sollzustand aus
dem Lebenszyklus der Identität (Zustand und Grund): SPEC-225.

### LH-FA-06.a — Autorisierung und Audit
Vor **jedem Lese- und Schreibzugriff** die Policy prüfen; ohne ausdrückliche Berechtigung wird verweigert
(Deny-by-default, SPEC-126). Erfolgreiche Mutation und fachliches Audit-Ereignis (SPEC-123) atomar persistieren.
Ablehnungen ohne sensitive Payload protokollieren. Audit-Ereignisse sind append-only: Eine Änderung oder Löschung über
den Anwendungspfad wird mit `AUDIT_EVENT_IMMUTABLE` abgelehnt, das Ereignis bleibt unverändert, und der Versuch wird
selbst als Audit-Ereignis erfasst. Ein Ereignis wird nur durch das Aufbewahrungsverfahren (SPEC-123) entfernt, und nur
nach Ablauf seiner Aufbewahrung. Die Entscheidung über quarantänierte Provisionierungsaufträge unterliegt derselben
Policy-Prüfung (Deny-by-default, SPEC-119 Nr. 3).

### LH-FA-07.a — Schema-Migration
Im Lauf der Schema-App den abgeleiteten Snapshot je Typ gegen den aktiven klassifizieren (kompatibel oder inkompatibel,
SPEC-255 Nr. 3); eine inkompatible Änderung ohne Migrationsstrategie (SPEC-255 Nr. 4) und ein früherer Stand werden mit
`SCHEMA_INCOMPATIBLE` abgewiesen, und nichts wird veröffentlicht; einen früheren Stand veröffentlicht nur eine
zugelassene Rücknahme (`SCHEMA_ALLOW_ROLLBACK`, SPEC-289; SPEC-271 Nr. 4), die keine Migrationsstrategie braucht und
keine anwendet (SPEC-257 Nr. 7 b)). Verletzt der Bestand den früheren Stand, wird die Rücknahme mit
`SCHEMA_MIGRATION_BLOCKED` abgewiesen: Eine Bedingung, die die Datenbank nicht selbst erzwingt, prüft die Schema-App vor
jeder Änderung durch Zählen am Bestand (SPEC-257 Nr. 7 g)); an einer, die sie erzwingt, scheitert das Skript und ist
zurückgerollt (SPEC-257 Nr. 7 d)). Verengt die Rücknahme die Länge eines pseudonymisierten Attributs, wird sie stets vor
jeder Änderung abgewiesen, auch bei erfüllendem Bestand (SPEC-257 Nr. 7 h)). In jedem Fall bleiben Versionszeichen und
Snapshots unverändert, und der Bestand wird nicht geändert (SPEC-269 Nr. 3,
[LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), Negativen „Rücknahme gegen Bestand“ und „Rücknahme
ohne prüfbaren Bestand“). Beim Start veröffentlicht und migriert das Framework nichts; es prüft, ob jede abgeleitete
`version` der aktiven entspricht, und verweigert sonst den Start (`SCHEMA_VERSION_MISMATCH`, fail-closed, SPEC-255
Nr. 7); die Prüfung des Versionszeichens durch `blf-persistence-jdbc` (SPEC-257 Nr. 5) gilt daneben. Die
Migrationsstrategie läuft als Auftrag mit nachvollziehbarem Fortschritt (SPEC-255 Nr. 4). Das Persistenzschema folgt
SPEC-256 und SPEC-257. Das Nachladen eines veröffentlichten Stands in der laufenden Anwendung folgt SPEC-270, die
Veröffentlichung die Schema-App (SPEC-269).

### LH-FA-08.a — API-Versionierung
Schema- und API-Version in Verträgen explizit; inkompatible Änderungen nur mit neuer Vertragsversion.
**Kompatibilitätsregel:** Innerhalb einer Vertragsversion (Pfad `/v1/`, Ereignistyp mit Suffix `.v1`) sind nur neue,
optionale Felder zulässig; ein Consumer ignoriert ihm unbekannte Felder. Das Entfernen oder Umbenennen eines Felds und
eine Änderung seines Typs oder seiner Bedeutung brauchen eine neue Vertragsversion. Eine nicht unterstützte Version wird
mit `UNSUPPORTED_CONTRACT_VERSION` ohne Mutation abgewiesen (SPEC-120); Nachweis: E2E-016 (SPEC-085).

### LH-FA-09.a — Framework als Embedded Library
1. Reine Kotlin/JVM-Module und der gewählte Driven-Persistenzadapter werden in die Anwendung eingebunden. 2. Bootstrap
   verbindet Driving-/Driven-Ports in-process. 3. Bootstrap registriert die Typmodule der Anwendung (Ableitung des
   Schema-Snapshots und Prüfung gegen den veröffentlichten Stand, SPEC-253, SPEC-255 Nr. 7); ein Regel-Snapshot wird
   veröffentlicht. 4. `evaluate`/`validate` werden ohne Netzwerk aufgerufen. 5. Ergebnis und verwendete Snapshot-Version
   werden zurückgegeben. Keine IAM-spezifischen Imports im generischen Kern.

### LH-FA-10.a — Transaktionaler Monolith
Das Framework bezieht die Transaktion über den Port `UnitOfWork` (Transaktionsadapter, SPEC-026): Version prüfen,
synchron validieren, Objekt-/Relationsänderung, Audit und Outbox in **einem** lokalen Commit persistieren. Recalculation
wird als persistenter Auftrag im selben Commit erfasst, erst nach Commit ausgeführt und nach Crash wieder aufgenommen.
Ohne Kafka, Temporal oder Kubernetes startbar. Ist beim Start kein Transaktionsadapter angebunden (keine Implementierung
des Ports `UnitOfWork`), verweigert das Framework den Start mit `TRANSACTION_ADAPTER_NOT_CONFIGURED` (SPEC-120), bevor
es eine Anfrage annimmt und ohne Zugriff auf die Datenhaltung (fail-closed; Nachweis: E2E-017, SPEC-085).

### LH-FA-11.a — Betriebsmodell-Konformität
Ein Test-Fixture definiert Regel-Snapshot, initialen Objektzustand, Commands, erwartete Entscheidungen und kanonischen
Endzustand. Der Embedded-Runner und je ein Runner für jedes ausgelieferte Betriebsadapter-Artefakt führen dasselbe
Fixture aus. Ein Runner gegen einen Betriebsadapter wartet bis Queue-Leerlauf oder explizitem Timeout (Standard:
`TEST_DEADLINE_BUDGET`, SPEC-175); verglichen werden fachliche Werte, Fehlercodes und Regelversionen, nicht technische
IDs, Uhrzeiten oder Reihenfolgen unabhängiger Events. Timeout ist ein Testfehler, keine erlaubte Abweichung. Liefert ein
Release kein Betriebsadapter-Artefakt aus, entfällt dieser Runner; der Bericht weist
`runtimeDelivery[distributed] = NOT_DELIVERED` aus (SPEC-121 Nr. 3).

### LH-FA-12.a — Autoritativer Business Logic Catalog
Entwürfe werden typgeprüft, auf Zyklen und unerlaubte Operationen geprüft, als unveränderliche Paketversion atomar
veröffentlicht und für eine Auswertung fixiert. Ein logischer Katalog ist autoritativ; Embedded- und
Distributed-Runtimes dürfen denselben Snapshot lokal auswerten. Entscheidungen tragen `rulePackageVersion`, `decisionId`
und eine auditierbare Erklärung ohne geheime Attribute. Simulation ist read-only. Externe Business-Services und
Connectoren dürfen keine eigene kundenspezifische Entscheidungslogik enthalten.


### LH-FA-13.a — Versioniertes Threat Model und Review-Gate
Jeder DFD-Datenfluss trägt eine ID, Source, Destination, Datenklassifikation und Trust-Boundary-Referenz (`keine`, wenn
der Fluss keine Vertrauensgrenze überschreitet). Für jede Bedrohung sind STRIDE-Kategorie, Angriffsweg, Risiko, Owner,
Gegenmaßnahme, Testreferenz und Status dokumentiert. Der Review-Gate verlangt eine explizite Security-Impact-Bewertung
bei Änderungen an Schnittstellen, Rollen, Rule-Operatoren, Trust Boundaries oder Datenklassifikation. Ein automatischer
Check prüft nur formale Vollständigkeit; Risikobewertung erfordert menschliches Review.

### LH-FA-14.a — Sicherer Regelpaket-Lifecycle
Entwurf → statische Validierung → Security-Review → getrennte Freigabe → atomare Veröffentlichung →
Laufzeit-Digest-Prüfung → Aktivierung. Freigeber und Ersteller müssen für privilegierte Änderungen verschiedene
Principals sein. Die Freigabe wird durch die Signatur der Freigabeidentität über den Digest nachgewiesen und gegen eine
konfigurierte Allowlist von Freigeber-Schlüsseln geprüft (SPEC-185, SPEC-041); der Mindestnachweis besteht aus Digest,
Signatur der Freigabeidentität und autorisiertem Herkunftskanal. Bei ungültigem Paket fail-closed ohne Fallback auf eine
unbestätigte Version.

### LH-FA-15.a — Security Enforcement
Der Use Case erhält über den Driving Port einen verifizierten Principal-/Service-Kontext (SPEC-042) und prüft
Berechtigungen unmittelbar vor Mutation. Eingehende Connector-Daten werden gegen das veröffentlichte Schema geprüft.
Replay wird über Command-ID, Objektversion und idempotente Effekte behandelt. Die deklarative Engine nutzt
deterministische Operatoren, Limits für Schritte, Laufzeit, Rekursionstiefe und Datenvolumen (SPEC-043) und verbietet
I/O, Reflection und Kundencode.

### LH-FA-16.a — Maven-Modul- und Publikationsmodell

Die Maven-Publikation trennt **fachliche Module**, **Runtimes**, **optionale Adapter** und **Testhilfen**. Ein
Gradle-Modul ist nicht automatisch ein veröffentlichtes Maven-Artefakt. `blf-bom` ist ein reines Maven-POM
(`packaging=pom`) mit `dependencyManagement`-Einträgen für alle und nur die im Release tatsächlich veröffentlichten
BLF-Module. Ein Release-Train vergibt dieselbe Framework-Version an alle in diesem Train publizierten BLF-Artefakte. Das
BOM verwaltet ausschließlich eigene `groupId`-Koordinaten und ersetzt keine fremden BOMs.

### LH-FA-17.a — Reproduzierbare Publikation und API-Politik

Ein Release-Kandidat erzeugt JARs, POMs, Gradle Module Metadata, Sources-/Javadoc-Artefakte soweit vorgesehen, BOM und
Prüfnachweise. Er wird in ein isoliertes Test-Repository veröffentlicht; erst danach prüfen unabhängige Gradle- und
Maven-Verbraucher die Auflösung und die Embedded Runtime. Das API-Diff gegen den letzten freigegebenen Release prüft
JVM-Binärsignaturen einschließlich Kotlin-spezifischer ABI-Aspekte. Eine inkompatible Änderung erfordert eine
dokumentierte Versions-/Migrationsentscheidung. Die Versionierungspolitik und die unterstützten JDK- und
Kotlin-Versionen führen SPEC-200 und SPEC-199.

### LH-FA-18.a — SBOM-Release-Vertrag

Pro publiziertem JAR wird aus den **für dieses Artefakt tatsächlich aufgelösten** Abhängigkeiten eine
CycloneDX-JSON-SBOM erzeugt; direkte und transitive Komponenten sowie ihre Beziehungen werden soweit vom Build-Tool
auflösbar erfasst. Der Build erzeugt ein unveränderliches Release-Manifest mit Artefakt-Koordinaten, Dateinamen,
SHA-256, SBOM-Datei, SBOM-SHA-256 und Build-ID. Die aggregierte SBOM deckt die tatsächlich publizierten Komponenten ab
und darf optionale, nicht publizierte Adapter nicht als veröffentlichte Artefakte ausgeben. Für `blf-bom`
(`packaging=pom`) gilt ein separater Metadaten-/SBOM-Nachweis, kein erfundenes JAR.

### LH-FA-19.a — Schwachstellen-, Lizenz- und Provenance-Vertrag

Ein freigabefähiger Release hat einen versionierten Scan- und Lizenzbericht, eine nachvollziehbare Build-Provenance
sowie Signatur-/Digest-Prüfung für veröffentlichte Artefakte und ihre SBOMs. Kritische/hohe Findings werden nach
definierter Policy unter Berücksichtigung von Erreichbarkeit, Exploit-Signalen und Kontext bewertet; automatische
Scanner sind nicht alleinige Freigabeinstanz. Ausnahmen referenzieren Komponente, Version, Befund, Owner, Begründung,
Freigeber und Ablaufdatum. Unbewertete Verstöße und ungültige Provenance blockieren den Release.


### LH-FA-20.a — Architecture Fitness Functions

Ein CI-Runner prüft die gerichtete Gradle-Modulgraphstruktur, verbotene Paketimporte,
Adapter-zu-Kern-Abhängigkeitsrichtung, zyklische Abhängigkeiten und die Zentralität der Geschäftslogik. Statische
SOLID-Heuristiken (Komplexität, Größe, Interface-Breite) erzeugen reproduzierbare Befunde, ersetzen aber kein
Designreview. Die verbindliche Regelmatrix steht in SPEC-111.

### LH-FA-21.a — Gemeinsame Port-Contracts und ABI-Gate

Jeder Port erhält einen Contract mit Vorbedingungen, Nachbedingungen, Fehlercode-Mapping, Idempotenz,
Transaktionsgrenzen und Negativfällen. Ein Adapter-Runner führt identische Fixtures gegen die Embedded-Implementierung
und gegen jede ausgelieferte Betriebsadapter-Implementierung aus, soweit der Port im jeweiligen Betriebsmodell
existiert. Ein ABI-Diff vergleicht öffentliche Maven-APIs mit dem letzten freigegebenen Release; Breaking Changes
benötigen eine dokumentierte Versionierungsentscheidung. Technische Unterschiede bei Retry, Netzwerk und Queue sind
zulässig, nicht jedoch fachliche Ergebnisabweichungen.


### LH-FA-34.a — Persistenzschema aus den Typen
Die fünf Stufen je Release zählt SPEC-257 Nr. 2; diese Zählung gilt in der gesamten Spezifikation. Stufe 1: aus den
Typmodulen die Schemadatei und die Snapshots ableiten (SPEC-256). Stufe 2: der Skriptgenerator erzeugt im Build aus der
Schemadatei die Skripte (Vertrag: SPEC-295; SPEC-257 Nr. 2, SPEC-278). Stufe 3: das Image der Schema-App mit dem Runner
und den Skripten bauen. Stufe 4: die Schema-App führt die Skripte über den Runner aus (SPEC-281) und schreibt danach das
Versionszeichen (SPEC-257 Nr. 5, SPEC-269 Nr. 3). Stufe 5: das Framework startet in der Anwendung, veröffentlicht und
migriert nichts und prüft, ob die registrierten Typen zum veröffentlichten Stand passen, mit `blf-persistence-jdbc` auch
das Versionszeichen (SPEC-255 Nr. 7); bei Abweichung `SCHEMA_VERSION_MISMATCH` ohne Schreibzugriff und ohne DDL. Stufe 4
führt die Schema-App aus (SPEC-269), nie das Framework in der Anwendung; das Framework prüft das Versionszeichen beim
Start und beim Nachladen (SPEC-270 Nr. 2).

### LH-FA-35.a — Schema ohne Neustart der Anwendung veröffentlichen
Die Stufen zählt SPEC-257 Nr. 2. Die Stufen 1 bis 3 laufen im Build: Schemadatei und Snapshots ableiten, der
Skriptgenerator erzeugt die Skripte (SPEC-295), das Image der Schema-App mit dem Runner und den Skripten bauen. Stufe 4
ist der Lauf der Schema-App mit dem Release der Typmodule: Typmodule laden, Snapshots ableiten, Image und Skripte
prüfen, die Berechtigung prüfen, Kompatibilität klassifizieren und Freigaben prüfen (SPEC-269 Nr. 3, Nr. 5 und Nr. 8),
die Skripte über den Runner ausführen (SPEC-281) und danach Versionszeichen und Snapshots in einer Transaktion
veröffentlichen, mit dem Audit-Ereignis `SCHEMA_PUBLISH` und dem Outbox-Ereignis `SchemaPublished.v1` (SPEC-269 Nr. 3,
SPEC-270 Nr. 1). Nach Stufe 4 lädt das Framework in der laufenden Anwendung nach (Ereignis oder
`SCHEMA_RELOAD_INTERVAL`), prüft jeden neuen Snapshot ohne Datenbankänderung und aktiviert ihn für Auswertungen, die
danach beginnen; laufende Auswertungen bleiben auf ihrem gepinnten Snapshot (SPEC-270 Nr. 2 bis Nr. 4, SPEC-027,
SPEC-119 Nr. 2). Ein Fehler beim Nachladen lässt den bisherigen Snapshot aktiv: `SCHEMA_RELOAD_FAILED`, kein Teilzustand
(SPEC-270 Nr. 5). Stufe 5 ist der Start des Frameworks mit dem neuen Release, der nichts veröffentlicht und nichts
migriert, sondern prüft (SPEC-255 Nr. 7); Reihenfolge je Release, Idempotenz, inkompatible Änderungen im Betrieb und
Rücknahme: SPEC-271.

## 2. Datenstrukturen und Schemas

### SPEC-001 — Objektinstanz

```text
ObjectInstance {
  id: UUID, typeId: String, schemaVersion: String, version: Long, properties: Map<String, TypedValue>
}
```

Beziehungen werden gesondert mit eigener Identität und Kardinalitätsvalidierung modelliert. `properties` ist die
portable Darstellung; der typisierte Zugriff nutzt die Kotlin-Typen (SPEC-253 Nr. 5). Der Wert eines pseudonymisierten
Attributs ist ein `PseudonymizedValue`, nie der Klartext (SPEC-235 Nr. 3).

### SPEC-002 — Schema-Snapshot
`SchemaSnapshot { typeId, version, propertyDefinitions, relationDefinitions }` wird aus der Typdeklaration im Typmodul
abgeleitet (SPEC-253, SPEC-255); `version` ist die Versionskennung `sha256:<Digest>` (SPEC-255 Nr. 2).
`propertyDefinitions` tragen Datentyp (SPEC-254), Pflichtkennzeichen, Wertebereich bzw. Größe (Grenzwerte
eingeschlossen), `unique`, `indexed`, `calculated` und die Eigenschaft `pseudonymization` (`NONE`, `DETERMINISTIC`,
`TOKENIZED`; SPEC-235). Validierungs- und berechnete Regeln stehen nicht im Snapshot, sondern im Regelpaket (SPEC-027),
das den Snapshot über `schemaRefs` referenziert. Der Inhalt eines veröffentlichten Snapshots ist unveränderlich. Der
Lifecycle-Status (SPEC-008) ist **nicht** Teil des Snapshots, sondern ein getrennter Eintrag
`SnapshotLifecycle { typeId, version, ordinal, status, reason }`, der nur vorwärts fortgeschrieben wird (`ordinal` zählt
die Einträge, also die Veröffentlichungen, je Typ fortlaufend und ist mit `typeId` der Schlüssel des Eintrags; dieselbe
`version` kommt nach einer Rücknahme in mehreren Einträgen vor; `reason` ist `PUBLISH` oder, bei einer Rücknahme,
`ROLLBACK`, SPEC-271 Nr. 4; beides schreibt nur die Schema-App, SPEC-269 Nr. 3); ein `RETIRED`-Snapshot bleibt
reproduzierbar referenzierbar. Der Snapshot wird nicht zur Laufzeit durch Principals geschrieben; die lesende
Introspection steht in SPEC-019.

### SPEC-003 — Domain Event
`DomainEvent { eventId, aggregateId, aggregateVersion, type, schemaVersion, occurredAt, correlationId, payloadRef }`.

### SPEC-004 — Recalculation Job

```text
RecalculationJob {
  jobId, objectId, ruleVersion, causeId, causeVersion, status, attempts, nextRunAt, leaseVersion, leaseUntil,
  tenantScope?
}
```

`causeId` und `causeVersion` bezeichnen die Ursache ([LH-FA-03.a](#lh-fa-03a--recalculation) Nr. 1).

- a) `status` ist eine geschlossene Menge (SPEC-121 Nr. 1): `PENDING`, `IN_PROGRESS`, `COMPLETED`, `QUARANTINED`.
- b) Übergänge: `PENDING → IN_PROGRESS` (ein Worker übernimmt den fälligen Auftrag mit einer Lease, `leaseVersion` und
  `attempts` steigen; `attempts` wird per Compare-and-Set auf die `leaseVersion` vor Beginn der Verarbeitung
  persistiert, sodass auch ein Absturz oder ein Lease-Ablauf einen Versuch zählt),
- c) `IN_PROGRESS → COMPLETED`,
- d) `IN_PROGRESS → PENDING` (Fehler: `nextRunAt` folgt dem Backoff; oder die Lease ist nach einem Worker-Absturz
  abgelaufen, und der Auftrag wird erneut zugestellt; ein Auftrag, der den Worker jedes Mal abstürzen lässt, erreicht so
  `MAX_RECALC_ATTEMPTS`),
- e) `PENDING → QUARANTINED` bzw. `IN_PROGRESS → QUARANTINED` bei Erreichen von `MAX_RECALC_ATTEMPTS` (SPEC-007) mit
  `RECALCULATION_ATTEMPTS_EXHAUSTED`,
- f) und `QUARANTINED → PENDING` nur durch eine autorisierte, auditierte Wiederaufnahme (Command
  `ResumeRecalculationJob`, Policy nach SPEC-126, Audit-Ereignis `RECALCULATION_DECISION` mit `RESUMED` bzw. bei
  fehlender Berechtigung `REJECTED`; der Versuchszähler wird zurückgesetzt).
- g) Lease, Backoff und Fencing: SPEC-213.

### SPEC-005 — Prozessdefinition
`ProcessDefinition { id, version, trigger, steps, retryPolicy, timeoutPolicy }` mit geschlossener Menge erlaubter
Step-Typen (SPEC-186); fehlen `retryPolicy` oder `timeoutPolicy`, gelten die Defaults nach SPEC-214.

### SPEC-025 — Framework API und Runtime

```text
BusinessLogicRuntime {
  validate(ValidationRequest): ValidationResult, evaluate(EvaluationRequest): EvaluationResult,
  analyzeDependencies(DependencyRequest): DependencyGraph, findByAttribute(AttributeQuery): ObjectPage
}
```

Die Gleichheitsauswahl (SPEC-238 Nr. 3) nimmt
`AttributeQuery { typeId, attributeId, value, cursor?, limit?, schemaVersion, correlationId }` und liefert
`ObjectPage { items: List<{ id, version }>, nextCursor? }`; diese Signatur ist die einzige der Operation.
Die übrigen Eingaben tragen `rulePackageVersion`, `schemaVersion` und `correlationId`; keine Transport- oder
IAM-spezifischen Typen im API-Modul. Die Simulation
([LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik))
ist `evaluate` mit `EvaluationRequest.simulate = true` (Voreinstellung `false`) und der Teständerung als Eingabe: Das
Ergebnis nennt die betroffenen Objekte, die verwendete `rulePackageVersion`, den Decision Trace mit `persisted=false`
(SPEC-029) und als erwartete Folgeaktionen dessen `effects`; es entsteht keine Mutation, kein Outbox-Ereignis und kein
Auftrag. Die Simulation verlangt dieselbe Berechtigung wie das Lesen der betroffenen Objekte (SPEC-126).

### SPEC-026 — UnitOfWork und Outbox
`UnitOfWork.execute(command, expectedVersion, operation)` führt Policy-Prüfung (SPEC-126), Versionsprüfung,
Schema-/Regelprüfung und Objekt-/Relationsmutation, fachlichen Audit, Outbox-Append und die Anlage der
Recalculation-Aufträge (SPEC-004) atomar aus. Die Anlage der Aufträge geschieht in der Embedded Runtime im selben
Commit; in der Distributed Runtime legt der Calculation-Consumer sie aus den Ereignissen `ObjectChanged.v1` und
`RelationChanged.v1` (SPEC-020, SPEC-291) an und dedupliziert über `(objectId, ruleVersion, causeId, causeVersion)`;
die betroffenen Objekte bestimmen beide nach [LH-FA-03.a](#lh-fa-03a--recalculation) Nr. 2. Adapter müssen Rollback
aller Teile garantieren;
`OutboxPublisher` versendet erst nach Commit und darf Duplikate erzeugen. Ein fehlgeschlagener Commit erzeugt keinen
bestätigten Event.

Bezug: [LH-QA-02](lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) (Zuverlässigkeit und Wiederanlauf):
Objektzustand, Outbox-Eintrag und Audit-Nachweis entstehen in einer Transaktion; den Prozessabbruch vor und nach dem
Commit prüft SPEC-087, die erneute Zustellung SPEC-094.

### SPEC-027 — Regelpaket
`RulePackage { packageId, version, schemaRefs, rules, dependencyGraph, digest }`; `dependencyGraph` nennt je Regel die
Attribute, die sie liest und schreibt, mit dem Pfad aus Relationen, über den sie gelesen werden (SPEC-186 Nr. 3), und
ist die Grundlage der Zyklusprüfung und der Auslösung der Neuberechnung
([LH-FA-03.a](#lh-fa-03a--recalculation)). Der Lifecycle-Status ist ein
getrennter, nur vorwärts fortgeschriebener Eintrag `RulePackageLifecycle { packageId, version, status }` mit
`status = DRAFT | PUBLISHED | RETIRED` (SPEC-008). Ab `PUBLISHED` ist der Inhalt unveränderlich; der `digest` bezieht
sich ausschließlich auf den Inhalt, nicht auf den Status. Auswertung pinnt genau eine veröffentlichte Version; bei
fehlendem Snapshot wird vor fachlicher Mutation mit `RULE_SNAPSHOT_UNAVAILABLE` abgebrochen.

### SPEC-028 — Konformitätsfixture

```text
ConformanceFixture {
  fixtureId, rulePackageDigest, initialState, commands, expectedDecisions, expectedCanonicalState, timeout
}
```

Ohne Angabe gilt `TEST_DEADLINE_BUDGET` (SPEC-175) als `timeout`. Kanonisierung entfernt ausschließlich dokumentierte
technische Metadaten; fachliche IDs und Werte bleiben erhalten; die Formen pseudonymisierter Attribute kanonisiert
SPEC-235 Nr. 6. Gleichheit wird erst nach nachgewiesener Abarbeitung aller abhängigen Aufträge geprüft.

Bezug: [LH-QA-10](lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität) (Betriebsmodellübergreifende
Konformität): der Lauf ist `make conformance-check` (SPEC-036), die Parität der E2E-Szenarien steht in SPEC-084 und
SPEC-089.

### SPEC-029 — Decision Trace
`DecisionTrace { decisionId, rulePackageVersion, inputObjectVersion, matchedRuleIds, effects, correlationId }`; für
Simulation `persisted=false`. Telemetrie (Logs, Spans, Metriken) und Debug-Ausgabe tragen keine Attributwerte, sondern
nur Kennungen (Objekt-, Typ-, Attribut- und Regelkennungen); Werte erscheinen nur im autorisierten Lesepfad (SPEC-126);
fachlicher Audit verwendet ein getrenntes Berechtigungskonzept.

Bezug: [LH-QA-11](lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) (Zentralität und Regeltransparenz): jede
Entscheidung ist über `rulePackageVersion` auf eine veröffentlichte Regeldefinition zurückführbar; das Verbot von
Geschäftslogik in Adaptern steht in SPEC-035.

### SPEC-039 — Threat Record

```text
ThreatRecord {
  threatId, dfdFlowIds, boundaryIds, strideCategory, assetIds, attackScenario, likelihood, impact, inherentRisk,
  residualRisk, owner, controls, testIds, status, reviewDate
}
```

Pflichtfelder dürfen nicht fehlen; Risikoakzeptanz benötigt genehmigenden Principal, Begründung und Ablaufdatum.
`inherentRisk` ist das Risiko ohne Gegenmaßnahme; `residualRisk` ist gleich `inherentRisk`, solange die Gegenmaßnahme
nicht implementiert ist oder der Negativtest des Eintrags für den Commit keinen `PASS`-Report hat (SPEC-055), und darf
danach vom Security Owner herabgesetzt werden. `status` ist `OPEN`, `MITIGATED` (Gegenmaßnahme implementiert,
Negativtest bestanden) oder `ACCEPTED` (Risikoakzeptanz nach SPEC-056).

### SPEC-040 — Security Impact Record

```text
SecurityImpact {
  changeId, changedFlows, changedBoundaries, changedPermissions, modelUpdateRequired, rationale, reviewer, reviewedAt
}
```

Ohne Review kein Freigabestatus.

### SPEC-041 — Regelpaket-Freigabenachweis

```text
PackageApproval {
  packageId, version, digest, authorPrincipal, approverPrincipal, approverKeyId, approvalSignature, approvedAt,
  approvalPolicyVersion
}
```

- a) Die Signatur `approvalSignature` deckt das kanonische Tupel
  `(packageId, version, digest, authorPrincipal, approverPrincipal, approvedAt, approvalPolicyVersion)`.
- b) Bei privilegierten Änderungen `authorPrincipal != approverPrincipal`; die Prüfung läuft über die signierten Felder,
  und `approverPrincipal` muss dem Principal entsprechen, den die Allowlist dem Schlüssel `approverKeyId` zuordnet.
- c) Vor Aktivierung werden der Digest und die Signatur gegen die Allowlist der Freigeber-Schlüssel geprüft (SPEC-185).
- d) Die Aktivierung einer Paketversion, die älter ist als die aktive Version desselben `packageId`, verlangt eine neue
  Freigabe mit aktuellem `approvedAt` (Downgrade-Regel), sonst `RULE_PACKAGE_NOT_APPROVED`; „aktuell“ ist monoton
  festgelegt: `approvedAt` liegt nach dem Zeitpunkt, zu dem die derzeit aktive Version desselben `packageId` aktiviert
  wurde (Zeitpunkt des Audit-Ereignisses der Aktivierung), und nicht an der Wanduhr des Prüfers.
- e) Ist die Signatur ungültig oder gehört `approverKeyId` nicht zur Allowlist, wird das Paket mit
  `RULE_PACKAGE_INTEGRITY_FAILED` abgewiesen (SPEC-044); ist die Freigabe nicht von einem zweiten Principal erteilt, mit
  `RULE_PACKAGE_NOT_APPROVED` (SPEC-045).

### SPEC-042 — Security Context
`SecurityContext { principalId, principalType, issuer, tenantScope?, permissions, authenticatedAt, correlationId }`. Das
ist die einzige Definition des Sicherheitskontexts (SPEC-092 verweist darauf).

- a) `issuer` ist der Aussteller des Principals; `issuer` und `principalId` identifizieren den externen Principal
  gemeinsam. `permissions` sind die normalisierten Berechtigungen (SPEC-092).
- b) Grundmodell ist die Single-Tenant-Installation: Eine Installation gehört genau einem Mandanten, und Mandanten
  werden durch getrennte Installationen mit eigener Persistenz getrennt.
- c) `tenantScope` präzisiert die Installationsgrenze: Ist für die Installation ein Mandant konfiguriert, muss der
  Kontext einen `tenantScope` tragen, der diesem Mandanten entspricht; fehlt er oder weicht er ab, lautet die
  Entscheidung `ACCESS_DENIED` (fail-closed). Ohne konfigurierten Mandanten wird `tenantScope` nicht ausgewertet.
- d) Er wird nicht aus Servernamen oder Tokenclaims abgeleitet (SPEC-095): Der Driving Adapter (REST und OIDC-Adapter
  `ARC-055`) setzt ihn aus der Installationskonfiguration, nämlich dem für die Installation konfigurierten Mandanten;
  bei einem unmittelbaren Aufruf des Kerns wird er ausdrücklich im Kontext übergeben, sonst gilt c).
- e) Aufträge (SPEC-004, SPEC-119 Nr. 3) und Prozessinstanzen (SPEC-124) persistieren den `tenantScope` ihres Auslösers,
  und Worker-, Replay- und Prozesskontexte (`APPLY_COMMAND`, Rückschreiben der Recalculation) laufen als Systemkontext
  mit dem konfigurierten Mandanten; ein Kontext mit fremdem `tenantScope` wird mit `ACCESS_DENIED` abgewiesen.
- f) Der Kontext muss von einem vertrauenswürdigen Driving Adapter verifiziert sein; vom Client gelieferte
  Identitätsclaims gelten nicht ungeprüft.

### SPEC-043 — Engine Limits
`EvaluationBudget { maxSteps, maxDepth, maxDuration, maxInputBytes, maxValueBytes }`. Die fünf Grenzen bilden die Limits
für Auswertungsschritte, Rekursionstiefe, Laufzeit und Datenvolumen ab
([LH-QA-14](lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler)).

- a) `maxInputBytes` begrenzt das Datenvolumen der Eingabe, `maxValueBytes` die Größe jedes Zwischen- und Ausgabewerts.
- b) Die Größe eines Werts ist unabhängig von der Runtime festgelegt: Text in UTF-8-Bytes, Zahl 8 Bytes, Datum 8 Bytes,
  Boolean 1 Byte, Null 0 Bytes, Sammlung die Summe der Größen ihrer Elemente (rekursiv, ohne eigenen Anteil für die
  Struktur); sie misst nicht den Speicherverbrauch der JVM; ein Limit für den Speicherverbrauch der JVM ist nicht
  zugesagt, die Wertgrenze verhindert aber, dass wenige Schritte einen Wert exponentiell wachsen lassen.
- c) Deterministisch sind `maxSteps`, `maxDepth`, `maxInputBytes` und `maxValueBytes`: Gleiche Eingabe und Regelversion
  liefern in jeder Runtime dasselbe Ergebnis; nur sie sind Teil des Paritätsvergleichs, und die Paritätsläufe
  (Konformitäts- und E2E-Läufe, `SEC-05` (a) bis (c)) verwenden ausschließlich sie.
- d) `maxDuration` ist ein Schutz der Anwendung mit eigener Fehlerklasse `EVALUATION_TIMEOUT` (SPEC-120); ob und wann
  der Abbruch erfolgt, ist nicht Teil des Paritätsvergleichs, er erfolgt aber ebenso ohne partielle Mutation. In
  Paritätsläufen steht `maxDuration` oberhalb der Testfrist (SPEC-175), und ein `EVALUATION_TIMEOUT` in einem
  Paritätslauf gilt als `ERROR` (Exit 2), nicht als Diff; `SEC-05` (d) prüft `EVALUATION_TIMEOUT` je Runtime einzeln.
- e) Den Standardwert von `maxDepth` führt allein SPEC-006.
- f) Bei Überschreitung einer deterministischen Grenze bricht die Engine mit `EVALUATION_BUDGET_EXCEEDED` (SPEC-047) ab;
  keine partielle Mutation.
- g) Die Standardwerte führen SPEC-006 (`maxDepth`, Rekursionstiefe), SPEC-172 (`maxSteps`), SPEC-173 (`maxDuration`),
  SPEC-174 (`maxInputBytes`) und SPEC-208 (`maxValueBytes`); ihre Bestätigung regelt SPEC-127.

### SPEC-123 — Audit-Ereignis

```text
AuditEvent {
  auditId, actor { issuer, principalId }, action, objectRef { kind, typeId?, id, version? }, occurredAt,
  correlationId, outcome, reasonCode?, decisionId?, rulePackageVersion?, lifecycle?, reidentification?,
  policyChange?, previousHash, eventHash
}
```

- a) `lifecycle` steht nur bei `LIFECYCLE_CHANGE` (SPEC-227), `reidentification` nur bei `REIDENTIFICATION` (SPEC-239
  Nr. 5) und `policyChange` nur bei `SECURITY_POLICY_RELAXED` (SPEC-267 Nr. 11).
- b) `action` benennt die fachliche Aktion (etwa Anlegen, Ändern, Löschen, Regelpaket-Freigabe, `PROVISIONING_RESULT`,
  `PROVISIONING_DECISION`, `MAPPING_CHANGE`, `DRIFT_DETECTED`, `DRIFT_REPORTED`, `AUDIT_RETENTION`, `AUDIT_CHECKPOINT`,
  `AUDIT_RESTORE`, `RECALCULATION_DECISION`, `ALLOWLIST_CHANGE`, `LIFECYCLE_CHANGE`, `REIDENTIFICATION`,
  `PSEUDONYMIZATION_RUN`, `PSEUDONYM_KEY_CHANGE`, `SCHEMA_PUBLISH`, `SCHEMA_APPROVAL`, `SECURITY_POLICY_RELAXED`); die
  Liste ist abschließend.
- c) `objectRef` benennt, worauf sich die Aktion bezieht: `kind = OBJECT` für Objekte und Relationen (`typeId`, `id`,
  `version`), `PROVISIONING_ORDER` für einen Provisionierungsauftrag (`id` = Auftragskennung), `MAPPING` für eine
  Abbildungsdefinition (`id`, `version`), `RETENTION_RUN` für einen Lauf des Aufbewahrungsverfahrens,
  `RECALCULATION_JOB` für einen Recalculation-Auftrag, `ALLOWLIST` für die Allowlist der Freigeber-Schlüssel (SPEC-185),
  `IDENTITY_LIFECYCLE` für den Lebenszyklus einer Identität (`id` = Kennung der Identität, `version` = Version des
  Datensatzes, SPEC-224), `PSEUDONYMIZATION_RUN` für einen Lauf der Pseudonymisierung (`id` = `runId`, SPEC-241),
  `PSEUDONYM_KEY` für einen Pseudonymisierungsschlüssel (`id` = `keyId`, SPEC-236 Nr. 4) und `AUDIT_CHAIN` für die Kette
  einer Installation (`id` = Installationskennung, `version` = `sequence` des Prüfpunkts; `AUDIT_CHECKPOINT` und
  `AUDIT_RESTORE`), `SCHEMA_RELEASE` für einen Stand der Schema-App (`id` = `persistenceSchemaDigest`) und
  `SECURITY_POLICY` für eine TLS-Einstellung (`id` = Parameter); Aktionen ohne fachliches Objekt tragen so ebenfalls
  einen Objektbezug.
- d) `outcome` ist ein Wert der geschlossenen Menge `EXECUTED`, `REJECTED`, `VERIFIED`, `PERMANENT_FAILURE`,
  `QUARANTINED`, `RESUMED`, `DISCARDED`; er kennzeichnet, ob die Aktion ausgeführt oder abgelehnt wurde, bzw. bei
  Provisionierungsaufträgen deren Ergebnis.
- e) Abgelehnte Aktionen werden als Audit-Ereignis erfasst, wo das Lastenheft es verlangt (Versuch gegen ein bestehendes
  Audit-Ereignis, manipuliertes Regelpaket, nicht berechtigte Entscheidung über einen quarantänierten Auftrag,
  unzulässiges Aufheben einer Sicherheitssperre, SPEC-227); übrige Ablehnungen protokolliert das Log ohne sensitive
  Payload (SPEC-128).
- f) Ein Audit-Ereignis trägt nur Kennungen und keine Klartext-Personendaten, keine Attributwerte, keine
  Zielantworttexte und keine Secrets. Es trägt auch kein Pseudonym; die Pseudonymisierung (SPEC-235) berührt den Inhalt
  der Kette deshalb nicht.

**Schema und Sicherheitsrichtlinie.** `SCHEMA_PUBLISH`: Die Schema-App veröffentlicht einen Stand oder lehnt den Lauf
ab; `outcome` `EXECUTED` oder `REJECTED`, `reasonCode` etwa `ACCESS_DENIED`, `SCHEMA_MIGRATION_BLOCKED` oder `ROLLBACK`
(SPEC-269 Nr. 3, Nr. 5). `SCHEMA_APPROVAL`: Die Schema-App legt eine Freigabe an oder lehnt `approve` ab (SPEC-269
Nr. 8); `objectRef` ist `SCHEMA_RELEASE`, `reasonCode` die Art der Freigabe (`DESTRUCTIVE` oder `PSEUDONYMIZATION`)
bzw. der Ablehnungsgrund. `SECURITY_POLICY_RELAXED`: Die wirksame TLS-Einstellung weicht von der Voreinstellung ab,
lockernd oder verschärfend; der Name gilt für beide Richtungen, und welche vorliegt, nennen `previousValue` und
`newValue`. Der Akteur ist `actor { issuer = "system", principalId = "bootstrap" }` beim Start des Frameworks und
`actor { issuer = "system", principalId = "schema-app" }` im Lauf der Schema-App (SPEC-267 Nr. 11 f) und i)).
`policyChange { parameter, scope, previousValue, newValue, justification }` trägt in `justification` die Begründung
der Abweichung (SPEC-267 Nr. 11 b)) und enthält weder Zugangsdaten noch Zertifikatsinhalte.

**Ergebnis-Audit der Provisionierung.** Jeder Ausgang eines Auftrags erzeugt atomar mit der Zustandsänderung genau ein
Ereignis `PROVISIONING_RESULT`:

- a) `VERIFIED` (erfolgreich);
- b) `PERMANENT_FAILURE` (dauerhafter Fehler mit `lastErrorCode` und `reasonCode` nach SPEC-139, auch bei Verstößen, die
  vor dem Aufruf erkannt werden; der Auftrag steht in `QUARANTINED`);
- c) `QUARANTINED` (erschöpfte Wiederholungen oder nicht aufklärbarer Zielzustand, `reasonCode` `RETRIES_EXHAUSTED`,
  `VERIFICATION_MISMATCH` bzw. `MATCH_AMBIGUOUS`).
- d) Das Ergebnis folgt allein dem `reasonCode` (SPEC-139).
- e) Die manuelle Entscheidung über einen quarantänierten Auftrag erzeugt `PROVISIONING_DECISION` mit `RESUMED` oder
  `DISCARDED`; eine nicht berechtigte Entscheidung erzeugt dasselbe Ereignis mit `REJECTED` und lässt den Auftrag
  unverändert (SPEC-119 Nr. 3). Ein Verwerfen ohne manuelle Entscheidung erzeugt dasselbe Ereignis mit `DISCARDED` und
  dem `reasonCode` `SOURCE_OBJECT_DELETED` (SPEC-125) bzw. `SUPERSEDED` (SPEC-225 Nr. 3 b)).
- f) Eine Änderung einer Abbildungsdefinition erzeugt `MAPPING_CHANGE` (SPEC-137 Nr. 4).
- g) Eine festgestellte Drift erzeugt je nach Drift-Policy (SPEC-182) `DRIFT_DETECTED` (verwaltetes Zielobjekt;
  `outcome` `EXECUTED`, `objectRef` der neue Auftrag als `PROVISIONING_ORDER`) bzw. `DRIFT_REPORTED` (Zielobjekte
  außerhalb der Abbildung; `outcome` `EXECUTED`, `objectRef` die abgeglichene Abbildung als `MAPPING`, Anzahl der
  gemeldeten Zielobjekte, keine Attributwerte).

**Append-only und Aufbewahrung.** Audit-Ereignisse sind append-only: Der Audit-Port bietet nur `append`; eine Änderung
oder Löschung über den Anwendungspfad wird mit `AUDIT_EVENT_IMMUTABLE` (SPEC-120) abgelehnt, das Ereignis bleibt
unverändert, und der Versuch wird selbst als Ereignis erfasst.

- a) Das Aufbewahrungsverfahren ist der einzige Pfad, der Ereignisse entfernt: Es überführt Ereignisse nach
  `AUDIT_ONLINE_RETENTION` (SPEC-191) unverändert ins Archiv,
- b) entfernt ausschließlich Ereignisse, deren Aufbewahrung im Archiv nach `AUDIT_ARCHIVE_RETENTION` (SPEC-192)
  abgelaufen ist, und nur als zusammenhängenden Anfang der Kette (maßgeblich ist die Position in der Kette, und die
  Frist rechnet ab dem Commit, mit dem das Ereignis angefügt wurde: ein abgelaufenes Ereignis hinter einem nicht
  abgelaufenen bleibt, bis auch das vorangehende abgelaufen ist),
- c) lässt alle übrigen unverändert und erfasst jeden Lauf als Ereignis `AUDIT_RETENTION` (Zeitpunkt, Anzahl und
  Zeitbereich der überführten und der entfernten Ereignisse, Hash des letzten entfernten Ereignisses, keine Inhalte) und
  erzeugt den Prüfpunkt der Kette (Manipulationserkennung, SPEC-222).
- d) Jede andere Entfernung wird mit `AUDIT_EVENT_IMMUTABLE` abgelehnt, auch für ein Ereignis mit abgelaufener
  Aufbewahrung.

**Manipulationserkennung.** Je Installation gibt es genau eine Kette mit eigener Kettenwurzel (`previousHash` des ersten
Ereignisses ist der Hash der Installationskennung).

- a) Jedes Ereignis trägt den Hash seines Vorgängers (`previousHash`) und einen eigenen Hash über seinen kanonischen
  Inhalt und `previousHash` (`eventHash`); das Hashverfahren ist `AUDIT_CHAIN_HASH` (SPEC-249).
- b) Ereignis und Kettenglied werden in derselben Transaktion wie die Mutation in die gemeinsame transaktionale
  Datenbank der Installation geschrieben (SPEC-122); das Anfügen ist der letzte Schritt der Transaktion, in dem der
  Kettenkopf der Installation bis zum Commit gesperrt wird, und die Reihenfolge der Kette ist die Reihenfolge der
  Commits.
- c) Das Aufbewahrungsverfahren erzeugt in derselben Transaktion wie die Entfernung einen Prüfpunkt, dessen Anker der
  Hash des letzten entfernten Ereignisses ist; die verbleibenden Ereignisse bleiben prüfbar, jede andere Entfernung hat
  keinen solchen Prüfpunkt und wird erkannt.
- d) Prüfpunkte, Prüfoperation, Restore und die Schlüssel der Prüfpunkte legt SPEC-222 fest.
- e) Restrisiko: Ereignisse nach dem jüngsten Prüfpunkt sind gegen einen Angreifer mit Schreibzugriff auf den Speicher
  nicht geschützt (Neuberechnung oder Abschneiden des Kettenendes bleibt bis zum nächsten Prüfpunkt unerkannt); es ist
  in THR-003 ausgewiesen.
- f) Die Serialisierung der Appends je Installation geht in die Leistungsmessung ein (SPEC-203 Nr. 1 und Nr. 2).

### SPEC-222 — Audit-Kette: Prüfpunkte, Prüfoperation, Restore und Schlüssel
Technische Ausführung von
[LH-QA-13](lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), des Restore nach
[LH-QA-08](lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) und von
[LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit); Ereignis und Kette: SPEC-123.
1. **Ablageort und Schreiber:** Ereignisse und Prüfpunkte liegen in derselben Audit-Datenhaltung, der gemeinsamen
   transaktionalen Datenbank der Installation (SPEC-122), und werden gemeinsam gesichert und wiederhergestellt; nur der
   Signaturschlüssel liegt außerhalb.
   - a) Jeder Schreiber hängt sein Ereignis in der Transaktion an, in der er seinen Zustand ändert, und sperrt dafür den
     Kettenkopf bis zum Commit.
   - b) Die Schreiber sind abschließend: Mutationen von Objekten und Relationen, Rückschreibungen der Recalculation und
     `RECALCULATION_DECISION`, `PROVISIONING_RESULT` und `PROVISIONING_DECISION`, `MAPPING_CHANGE`, `DRIFT_DETECTED` und
     `DRIFT_REPORTED`, die Freigabe von Regelpaketen, `ALLOWLIST_CHANGE`, `LIFECYCLE_CHANGE`, `REIDENTIFICATION`,
     `PSEUDONYMIZATION_RUN`, `PSEUDONYM_KEY_CHANGE`, die als Ereignis erfassten Ablehnungen (SPEC-123),
     `AUDIT_RETENTION`, `AUDIT_CHECKPOINT`, `AUDIT_RESTORE`, `SCHEMA_PUBLISH` (die Schema-App, in der Transaktion der
     Veröffentlichung, SPEC-269 Nr. 3), `SCHEMA_APPROVAL` (die Schema-App, in der Transaktion der Freigabe, SPEC-269
     Nr. 8) und `SECURITY_POLICY_RELAXED` (der Start des Frameworks und der Lauf der Schema-App, SPEC-267 Nr. 11 f)
     und i)).
   - c) Eine Aufteilung der Komponenten auf Services (SPEC-122) löst den Append nie aus der Transaktion des Schreibers:
     Jeder Dienst schreibt in dieselbe Datenbank.
2. **Prüfpunkt:**
   `AuditCheckpoint { installationId, sequence, headAuditId, headHash, anchorHash, signedAt, keyId, gap?, signature }`.
   - a) `sequence` steigt je Installation lückenlos ab 1; `headAuditId` und `headHash` bezeichnen das jüngste Ereignis
     der Kette zum Zeitpunkt der Erzeugung.
   - b) `anchorHash` ist der Hash des Vorgängers des ersten noch vorhandenen Ereignisses: die Kettenwurzel, solange
     nichts entfernt wurde, nach einem Lauf des Aufbewahrungsverfahrens der Hash des letzten entfernten Ereignisses, und
     jeder spätere Prüfpunkt schreibt den Anker des vorigen fort, bis ein weiterer Lauf ihn verschiebt.
   - c) `gap?` steht nur im ersten Prüfpunkt nach einem Restore (Nr. 5). Die Signatur nach `AUDIT_CHAIN_SIGNATURE`
     (SPEC-207) deckt alle Felder außer `signature`.
   - d) Erzeugung: Kettenkopf sperren, Kopf lesen, signieren, Prüfpunkt speichern und das Ereignis `AUDIT_CHECKPOINT`
     anfügen; die Erzeugung eines Prüfpunkts ist damit selbst eine Audit-Aktion.
   - e) Das Framework meldet jeden Prüfpunkt zusätzlich über die Metrik `blf.audit.checkpoint` (Attribut `sequence`,
     keine Ereignisinhalte; SPEC-130, SPEC-132); diese Meldung liegt außerhalb der Audit-Datenhaltung und ist die Quelle
     für `lastKnownSequence` (Nr. 4).
3. **Zeitpunkt und Signaturausfall:** Ein Prüfpunkt entsteht im Abstand `AUDIT_CHAIN_SIGNING_INTERVAL` (SPEC-193,
   höchstens 24 h), bei jedem Lauf des Aufbewahrungsverfahrens und nach einem Restore. Fällt die Signatur zum
   Fälligkeitszeitpunkt aus (Schlüssel nicht erreichbar), laufen die Appends weiter; das Framework wiederholt die
   Signatur im Abstand `AUDIT_CHECKPOINT_RETRY` (SPEC-223), bis sie gelingt, meldet den Ausfall als Befund und über die
   Metrik `blf.audit.checkpoint.age` (Sekunden seit dem jüngsten Prüfpunkt, ohne Attribute; Alarm bei Überschreiten des
   Intervalls), und der nachgeholte Prüfpunkt deckt das Fenster ab, das die Prüfung als `CHECKPOINT_OVERDUE` ausweist.
   Ein Lauf des Aufbewahrungsverfahrens entfernt bei nicht erreichbarem Schlüssel nichts und endet mit dem Befund
   `CHECKPOINT_SIGNING_UNAVAILABLE`.
4. **Prüfoperation:** `AuditVerifier.verifyChain(installationId, lastKnownSequence?): ChainVerification` mit
   `ChainVerification` und `Finding`:

   ```text
   ChainVerification {
     result: OK | FINDINGS, checkedFromAuditId, checkedToAuditId, unprotectedFromAuditId, findings[]
   }

   Finding {
     code, severity: MANIPULATION | NOTICE, sequence?, auditId?, windowFrom?, windowTo?
   }
   ```

   - a) Auslöser: auf Anforderung des Betreibers (`make audit-chain-verify`), nach jedem Lauf des
     Aufbewahrungsverfahrens (durch das Verfahren nach dem Commit) und nach jedem Restore (Nr. 5).
   - b) Die Prüfung läuft offline gegen die öffentlichen Schlüssel (Nr. 6) und umfasst Online-Speicher und Archiv: Sie
     verifiziert die Hashes ab dem `anchorHash` des jüngsten Prüfpunkts bis zum Kettenkopf, prüft jeden Prüfpunkt,
     dessen `headAuditId` noch vorhanden ist, gegen `headHash` und die Position in der Kette, prüft von allen
     Prüfpunkten Signatur und `keyId` und fordert eine lückenlose `sequence`; Prüfpunkte, deren Kopf bereits durch das
     Aufbewahrungsverfahren entfernt ist, werden nur auf Signatur und `sequence` geprüft.
   - c) `unprotectedFromAuditId` nennt das erste Ereignis nach dem jüngsten Prüfpunkt (das nicht geschützte Fenster,
     THR-003).
   - d) Die Befundcodes sind eine geschlossene Menge (SPEC-121 Nr. 1).
   - e) `MANIPULATION`: `HASH_MISMATCH` (der `eventHash` passt nicht zum Inhalt), `CHAIN_BROKEN` (`previousHash`
     entspricht nicht dem `eventHash` des Vorgängers: Entfernung oder Einfügung), `CHECKPOINT_HEAD_MISMATCH`,
     `CHECKPOINT_SIGNATURE_INVALID`, `CHECKPOINT_KEY_UNKNOWN`, `CHECKPOINT_SEQUENCE_GAP` (Lücke ohne Ausweis nach Nr. 5)
     und `CHECKPOINT_NEWEST_MISSING` (`lastKnownSequence` ist größer als die jüngste vorhandene `sequence`, und kein
     Ausweis nach Nr. 5 erklärt es; ohne `lastKnownSequence` bleibt das Löschen des jüngsten Prüfpunkts und der
     Ereignisse danach als Restrisiko in THR-003 ausgewiesen).
   - f) `NOTICE`: `RESTORE_GAP` (eine nach Nr. 5 ausgewiesene Lücke), `CHECKPOINT_OVERDUE` (Abstand zweier Prüfpunkte
     über dem Intervall; Fenster) und `KEY_COMPROMISED_WINDOW` (Nr. 6).
   - g) Exit-Code des Gates nach SPEC-121 Nr. 4: 0 bei `OK` und höchstens `NOTICE`-Befunden, 1 bei mindestens einem
     Befund `MANIPULATION`, 2 bei nicht ausführbarer Prüfung (Datenhaltung nicht lesbar oder Schlüsselbestand nicht
     geladen).
   - h) `CHECKPOINT_KEY_UNKNOWN` bedeutet, dass die `keyId` eines Prüfpunkts im geladenen Schlüsselbestand fehlt.
5. **Restore:** Nach der Wiederherstellung der Datenhaltung und bevor die Installation Schreibzugriffe annimmt, führt
   das Framework `AuditRecovery.recordRestore(lastKnownSequence?)` aus:
   - (a) Es liest den wiederhergestellten Kettenkopf und den jüngsten wiederhergestellten Prüfpunkt (`sequence` r).
   - (b) Es bestimmt die Lücke: `from` ist der `occurredAt` des wiederhergestellten Kettenkopfs, `to` der Zeitpunkt des
     Abschlusses der Wiederherstellung, `fromSequence` ist r + 1 und `toSequence` ist `lastKnownSequence`, soweit
     angegeben (der Betreiber nimmt sie aus der Metrik nach Nr. 2), sonst unbekannt.
   - (c) Es fügt das Ereignis `AUDIT_RESTORE` an (Bereichsgrenzen der Lücke nach (b), wiederhergestellter Kopf
     `headAuditId`, keine Inhalte).
   - (d) Es erzeugt sofort einen neuen Prüfpunkt mit `sequence` = max(r, `lastKnownSequence`) + 1 und dem Feld
     `gap { fromSequence, toSequence, from, to }`; er wird signiert wie jeder Prüfpunkt, sodass die verlorenen
     Prüfpunkte nicht mit neu erzeugten kollidieren.
   - (e) Danach wendet das Framework das Löschprotokoll an (SPEC-125) und startet die Prüfoperation.
   - Die Prüfoperation unterscheidet die so ausgewiesene Lücke (`RESTORE_GAP`, `NOTICE`) von Manipulation: Ein Sprung
     der `sequence`, den kein `gap` mit demselben Bereich erklärt, ist `CHECKPOINT_SEQUENCE_GAP`; ein Ereignis außerhalb
     von `gap.from` bis `gap.to`, das fehlt oder verändert ist, ist weiterhin ein Befund `MANIPULATION`. Der Verlust von
     Audit-Ereignissen bis zum Recovery Point Objective ist damit zulässig und ausgewiesen.
6. **Schlüssel:** Besetzung, Rotation, Widerruf und Kompromittierungsmeldung der Signaturschlüssel verantwortet der
   Betreiber der Installation (SPEC-202 Nr. 6). Der Schlüsselbestand führt
   `AuditSigningKey { keyId, algorithm, publicKey, validFrom, validUntil?, revokedAt?, compromisedFrom? }` (`algorithm`
   ist `ED25519` oder `ECDSA_P256`, SPEC-207; ein anderes Verfahren ist eine Änderung dieser Spezifikation, und ein
   Wechsel des Verfahrens ist ein neuer Schlüssel neben den alten); mehrere Schlüssel gelten nebeneinander, ein neuer ab
   dem nächsten Prüfpunkt, und der Schlüsselbestand hält die öffentlichen Schlüssel aller `keyId` bis zum Ablauf der
   Aufbewahrung der betroffenen Ereignisse (SPEC-207). Ein widerrufener Schlüssel (`revokedAt`) signiert nicht mehr;
   seine früheren Prüfpunkte bleiben gültig. Bei Kompromittierung setzt der Betreiber `compromisedFrom`, das Framework
   erzeugt unverzüglich mit einem neuen Schlüssel einen Prüfpunkt, und die Prüfoperation weist Prüfpunkte, die der
   kompromittierte Schlüssel ab `compromisedFrom` signiert hat, als `KEY_COMPROMISED_WINDOW` aus: Die Ereignisse
   zwischen dem letzten Prüfpunkt vor `compromisedFrom` und dem neuen Prüfpunkt gelten als nicht geschützt (THR-003).
7. **Sicherheitsannahme:** Die Erkennbarkeit gilt nur, wenn Signaturschlüssel und Verifikation dem Administrator der
   Datenhaltung entzogen sind; wer Datenhaltung, Schlüssel und Verifikation zugleich beherrscht, kann Kette und
   Prüfpunkte neu berechnen und signieren (THR-003).

### SPEC-124 — Prozessinstanz

```text
ProcessInstance {
  instanceId, definitionId, definitionVersion, triggerEventId, status, correlationId, currentStep, tenantScope?
}
```

`status` ist eine geschlossene Menge (SPEC-121 Nr. 1): `RUNNING`, `COMPLETED`, `FAILED`; zulässig sind nur
`RUNNING → COMPLETED` und `RUNNING → FAILED`, beide Endzustände sind terminal. Wiederholungen und Timeouts nach
Retry-/Timeout-Policy (SPEC-005) laufen innerhalb von `RUNNING`; erschöpfte Policy oder Timeout führt nach `FAILED`. Je
`(definitionId, triggerEventId)` entsteht genau eine Instanz; ein doppelt zugestelltes Ereignis legt keine zweite an.
Nach einem Absturz wird die Instanz aus `currentStep` und dem persistierten Zustand fortgesetzt. Eine Erweiterung der
Statusmenge erfordert eine Änderung dieser Spezifikation.

### SPEC-125 — Relationen und Löschen
`RelationInstance { relationId, relationTypeId, sourceId, targetId, version }` mit eigener Identität: `relationId` ist
die Kennung der Instanz, `relationTypeId` die Kennung ihrer Deklaration, die die Typregistrierung und das
Persistenzschema `relationId` nennen (SPEC-253 Nr. 2, SPEC-256 Nr. 3).

- a) Eine Relation wird nur gespeichert, wenn die Kardinalität der veröffentlichten `relationDefinitions` eingehalten
  ist und das Ziel existiert; sonst wird die Änderung vollständig mit `RELATION_INVALID` abgelehnt, und weder Relation
  noch Outbox-Ereignis entstehen.
- b) Löschen folgt Restrict: `delete(objectId, expectedVersion)` wird mit `OBJECT_REFERENCED` abgelehnt, solange
  mindestens eine eingehende Referenz besteht; ein kaskadierendes Löschen gibt es nicht. Andernfalls ist das Objekt nach
  der Löschung nicht mehr lesbar, und Audit-Ereignis (SPEC-123) und Outbox-Eintrag werden atomar mit der Löschung
  gespeichert.
- c) Das Löschen ist ein Command; die Prüfreihenfolge ist Berechtigung (SPEC-126), erwartete Version, eingehende
  Referenzen.
- d) Das Löschen personenbezogener Daten ist das Löschen des Objekts nach dieser Regel; es entfernt das Objekt
  einschließlich seiner Versionshistorie und die Attributwerte in wartenden Outbox-Ereignissen und Aufträgen und gibt
  die Tresoreinträge frei, die seine Versionen referenzieren (SPEC-240 Nr. 1), und ein Payload-Scanner mit synthetischen
  Personendaten findet danach keinen Treffer in Objektspeicher, Versionshistorie, Outbox, Aufträgen und Tresor;
  Audit-Ereignisse tragen nur Kennungen (SPEC-123,
  [LH-RB-12](lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)).
- e) Ein nicht abgeschlossener Provisionierungsauftrag, dessen Quellobjekt gelöscht wird, wird in derselben Transaktion
  verworfen: Er geht in `DISCARDED` (SPEC-119 Nr. 3), seine Attributwerte werden entfernt, das Ereignis
  `PROVISIONING_DECISION` mit `DISCARDED` und `reasonCode` `SOURCE_OBJECT_DELETED` wird erfasst, und er löst keinen
  Zielaufruf mehr aus.
- f) **Löschprotokoll:** Jede Löschung eines Objekts schreibt in derselben Transaktion einen Eintrag
  `{ objectId, deletedAt }` (ohne Attributwerte) in ein Löschprotokoll, das das Framework zusätzlich über den Driven
  Port `DeletionLogArchive` an einen Ablageort außerhalb der wiederherzustellenden Datenhaltung schreibt (append-only,
  vom Backup der Datenhaltung unabhängig): `append(entry)` nach dem Commit, mindestens einmal und idempotent je
  `objectId`, und `list(since)` liefert die Einträge ab einem Zeitpunkt für g).
- g) Nach einem Restore und vor der Annahme von Schreibzugriffen (SPEC-222 Nr. 5) wendet das Framework jede Löschung
  des Löschprotokolls an, deren Objekt im wiederhergestellten Stand noch vorhanden ist, mit demselben Umfang (Objekt,
  Versionshistorie, Attributwerte in nicht abgeschlossenen Ereignissen und Aufträgen, Tresoreinträge); ein Eintrag,
  dessen Objekt nicht mehr vorhanden ist, bleibt ohne Wirkung.

### SPEC-126 — Zugriffsentscheidung und geschützte Attribute
Jeder Zugriff, lesend wie schreibend, auf Objekte und Attribute wird vom Policy-Port entschieden; ohne ausdrückliche
Berechtigung lautet die Entscheidung `DENY` (Deny-by-default, auch wenn für ein Objekt keine Policy-Festlegung besteht).
Bei Schreib-Commands wird die Berechtigung vor der Versionsprüfung entschieden. Für ein geschütztes Attribut, das ein
Akteur nicht lesen darf, legt die Policy ausdrücklich fest: `HIDE` (das Attribut fehlt in der Antwort, die übrigen
werden geliefert) oder `DENY` (der Abruf wird mit `ACCESS_DENIED` verweigert), nie beides; geschützte Werte erscheinen
weder in Antworten noch in Event-Payloads oder Fehlermeldungen. Fehlt die ausdrückliche Festlegung, gilt beim Lesen
`HIDE` und beim Schreiben `DENY` (`ACCESS_DENIED`).

**Existenzaussagen.** Die Berechtigung wird vor jeder Aussage über Existenz oder Zustand eines Objekts geprüft: Für eine
Kennung, die nicht vorhanden ist, entscheidet die Policy auf Typebene; ohne Leseberechtigung für den Typ lautet die
Antwort `ACCESS_DENIED`, ebenso, wenn die Leseberechtigung für den Typ auf einzelne Objekte eingeschränkt ist (sonst
ließe sich die Existenz eines nicht lesbaren Objekts an der Differenz zu `OBJECT_NOT_FOUND` ableiten), und nur bei
uneingeschränkter Leseberechtigung für den Typ `OBJECT_NOT_FOUND`. Ein Objekt, das der Principal nicht lesen darf, wird
nie mit einem anderen Code als `ACCESS_DENIED` beantwortet. `RELATION_INVALID` (Ziel existiert nicht) und
`OBJECT_REFERENCED` nennen keine Kennung und keine Existenz eines Objekts, das der Principal nicht lesen darf: Ein nicht
vorhandenes und ein nicht lesbares Ziel sind in `RELATION_INVALID` nicht unterscheidbar, und `OBJECT_REFERENCED` nennt
nur die Kennungen lesbarer Referenzierer.

Bezug: [LH-QA-07](lastenheft.md#lh-qa-07--berechtigungsisolation) (Berechtigungsisolation): Deny-by-default gilt für
Lesen und Schreiben; die Negativtests sind SEC-01 und SEC-12 (SPEC-057) sowie E2E-006 und E2E-010 (SPEC-085).

## 3. Defaults und Konstanten

| ID | Konstante | Default | Zweck |
|---|---|---|---|
| `SPEC-006` | `MAX_EXPRESSION_DEPTH` | 32 | Ressourcenbegrenzung; einzige Stelle des Standardwerts für `maxDepth` (SPEC-043); Überschreitung: `EVALUATION_BUDGET_EXCEEDED` (SPEC-047) |
| `SPEC-007` | `MAX_RECALC_ATTEMPTS` | 8 | Begrenzte Wiederholungen; nach Erschöpfung geht der Auftrag in Quarantäne mit `RECALCULATION_ATTEMPTS_EXHAUSTED` (SPEC-120, SPEC-119 Nr. 1) |
| `SPEC-008` | `SCHEMA_STATUS` | `DRAFT/PUBLISHED/RETIRED` | Lifecycle-Status (SPEC-002, SPEC-027); Übergänge nur vorwärts `DRAFT → PUBLISHED → RETIRED`; ein Snapshot entsteht im Lauf der Schema-App unmittelbar als `PUBLISHED` (SPEC-255 Nr. 7), `DRAFT` gilt nur für Regelpakete (SPEC-027) |
| `SPEC-157` | `JWKS_REFRESH_INTERVAL` | 3600 s | Regelmäßiger Abruf der Signaturschlüssel des Issuers (SPEC-091 Nr. 3) |
| `SPEC-158` | `JWKS_CACHE_TTL` | 86400 s | Höchstalter geladener Signaturschlüssel; danach gelten sie nicht mehr, auch wenn der Endpunkt nicht erreichbar ist (SPEC-091 Nr. 3) |
| `SPEC-159` | `JWKS_UNKNOWN_KID_MIN_INTERVAL` | 60 s | Mindestabstand zwischen zwei Abrufen, die ein unbekanntes `kid` auslöst (SPEC-091 Nr. 3) |
| `SPEC-160` | `TARGET_READ_PAGE_SIZE` | 100 | Seitengröße beim Lesen aus einem Zielsystem (SPEC-140) |
| `SPEC-161` | `TARGET_VISIBILITY_WINDOW` | 300 s | Zeitraum, in dem der Istzustand bei verzögert sichtbaren Änderungen erneut gelesen wird (SPEC-138 Nr. 5) |
| `SPEC-162` | `TARGET_CONNECT_TIMEOUT` | 5 s | Timeout-Budget für den Verbindungsaufbau zum Zielsystem (SPEC-094) |
| `SPEC-163` | `TARGET_REQUEST_TIMEOUT` | 30 s | Timeout-Budget je Aufruf an das Zielsystem (SPEC-094) |
| `SPEC-164` | `ORDER_LEASE_DURATION` | 300 s | Dauer, für die ein Worker einen Provisionierungsauftrag hält; der Worker verlängert sie während der Bearbeitung; Fencing nach SPEC-119 Nr. 3 |
| `SPEC-165` | `PROVISIONING_MAX_ATTEMPTS` | 8 | Höchstzahl der Versuche eines Provisionierungsauftrags; nach Erschöpfung `QUARANTINED` mit `RETRIES_EXHAUSTED` (SPEC-119 Nr. 3) |
| `SPEC-166` | `PROVISIONING_BACKOFF` | Anfangswartezeit 2 s, Faktor 2, Höchstwartezeit 300 s, Jitter ±20 % auf das Backoff; die Höchstwartezeit gilt nach dem Jitter (das Ergebnis liegt nie darüber) | Exponentielles Backoff mit Jitter zwischen den Wiederholungen; nennt das Ziel ein `Retry-After` r, gilt die Wartezeit min(max(Backoff, r), Höchstwartezeit): ein r über der Höchstwartezeit ergibt genau die Höchstwartezeit, auf r wird kein Jitter angewandt (SPEC-119 Nr. 3) |
| `SPEC-213` | `JOB_RETRY_POLICY` | Lease `ORDER_LEASE_DURATION` (SPEC-164); Backoff wie `PROVISIONING_BACKOFF` (SPEC-166); Höchstversuche `MAX_RECALC_ATTEMPTS` (SPEC-007); Zustandsübergänge und Ergebnisse eines Auftrags nur per Compare-and-Set auf die `leaseVersion` des übernehmenden Workers | Wiederholung, Lease und Fencing der Recalculation-Aufträge (SPEC-004); ein Worker, dessen Schreibversuch am Compare-and-Set scheitert, verwirft sein Ergebnis |
| `SPEC-214` | `PROCESS_RETRY_DEFAULTS` | Je Step Höchstversuche `MAX_RECALC_ATTEMPTS` (SPEC-007), Backoff wie SPEC-166, Timeout je Step `ORDER_LEASE_DURATION` (SPEC-164); `WAIT_FOR_EVENT` und `WAIT_FOR_TIMER` tragen ihre Frist in der Definition | Defaults von `retryPolicy` und `timeoutPolicy` einer Prozessdefinition, die keine eigenen Werte nennt (SPEC-005, SPEC-124); erschöpfte Policy oder Timeout führt nach `FAILED` |
| `SPEC-210` | `PROVISIONING_MAX_READ_RETRIES` | 8 | Höchstzahl lesender Wiederholungen eines Auftrags (Fehler vor dem ersten schreibenden Aufruf, nicht lesbarer Istzustand), unabhängig vom Versuchszähler; nach Erschöpfung `QUARANTINED` mit `RETRIES_EXHAUSTED`; ein Lease-Ablauf ohne abgesetzten schreibenden Aufruf zählt dazu; das erneute Lesen bei verzögerter Sichtbarkeit zählt nicht dazu, es begrenzt `TARGET_VISIBILITY_WINDOW` (SPEC-119 Nr. 3, SPEC-138 Nr. 5); die Wiederaufnahme aus der Quarantäne setzt den Zähler zurück; Prüfung: `PROV-E2E-005` (SPEC-155) |
| `SPEC-167` | `ADVISORY_MAX_AGE` | 72 h | Höchstalter des Advisory- und Lizenz-Snapshots im Supply-Chain-Gate (SPEC-073) |
| `SPEC-168` | `SIGNING_TECHNIQUE` | Sigstore (cosign) mit in-toto-Attestation; cosign in Version 3.1.4, als Werkzeug-Artefakt mit SHA-256 gepinnt, mit `--signing-algorithm ecdsa-sha2-256-nistp256` (ephemerer Schlüssel ECDSA P-256 mit SHA-256), Zertifikat der Public-Good-Instanz von Fulcio, Eintrag im Transparenzlog Rekor; eine andere Version oder ein anderes Verfahren ist eine reviewte Änderung dieser Zeile | Signatur- und Attestationsverfahren für Release-Artefakte und SBOMs (SPEC-072); Laufzeitsignaturen der Installation folgen SPEC-185 und SPEC-207 |
| `SPEC-169` | `SBOM_SCHEMA_VERSION` | CycloneDX 1.6 | Gepinnte Schema-Version der SBOM (SPEC-068) |
| `SPEC-170` | `KEYCLOAK_SUPPORTED_VERSIONS` | Genau eine Linie `major.minor`: die jüngste, für die der Hersteller Sicherheitskorrekturen bereitstellt (Quelle: `keycloak.org/security`, Abschnitt „Supported Versions“, im Bericht genannt; der Hersteller korrigiert je `major.minor`-Linie), zum Zeitpunkt der Aufnahme in die Harness-Konfiguration; innerhalb der Linie das jüngste Release; Image per Digest in der Harness-Konfiguration gepinnt; Digest und Linie ändern sich nur durch eine reviewte Änderung der Harness-Konfiguration | Unterstützte Keycloak-Version und Testinstanz der Integrations-E2E (SPEC-117, SPEC-133); jede weitere unterstützte Version braucht eigene E2E-Läufe mit eigenem Digest |
| `SPEC-171` | `TOKEN_CLOCK_SKEW` | 60 s | Zulässige Uhrzeitabweichung bei der Prüfung von `exp` und `nbf` eines Access Tokens (SPEC-091); ein Token gilt von `nbf` − 60 s bis `exp` + 60 s, außerhalb wird es mit `TOKEN_REJECTED` abgewiesen |
| `SPEC-172` | `ENGINE_MAX_STEPS` | 100000 | `maxSteps` (SPEC-043): Auswertungsschritte je Auswertung; ein Schritt ist die Auswertung eines Ausdrucksknotens, und eine Funktion über eine Sammlung (`size`, `isEmpty`, `containsItem`, `distinct`) zählt zusätzlich einen Schritt je verarbeitetem Element |
| `SPEC-173` | `ENGINE_MAX_DURATION` | 1000 ms | `maxDuration` (SPEC-043): Laufzeit je Auswertung, gemessen mit der monotonen Uhr; Schutz der Anwendung ohne Paritätsanspruch, Abbruch mit `EVALUATION_TIMEOUT`; die Auswertung ist rein rechnerisch ohne I/O, ein Ausreißer wird abgebrochen, bevor er den Aufrufer blockiert |
| `SPEC-174` | `ENGINE_MAX_INPUT_BYTES` | 1048576 (1 MiB) | `maxInputBytes` (SPEC-043): Datenvolumen der Eingabe einer Auswertung |
| `SPEC-208` | `ENGINE_MAX_VALUE_BYTES` | 1048576 (1 MiB) | `maxValueBytes` (SPEC-043): Größe jedes Zwischen- und Ausgabewerts einer Auswertung; Überschreitung: `EVALUATION_BUDGET_EXCEEDED` (SPEC-047) |
| `SPEC-175` | `TEST_DEADLINE_BUDGET` | 60 s | Deadline je asynchronem Wartepunkt eines Tests der Klasse „synchron“ (Konformität, E2E, Security) mit monotoner Uhr; die Klassen „verzögert sichtbar oder mit Retry“ und „Start und Bereitschaft“ führen SPEC-209 und SPEC-177; Standard für `timeout` (SPEC-028) und `timeoutMs` (SPEC-083) ist der Wert der Klasse des Szenarios; Überschreitung ist im Konformitätslauf `CONFORMANCE_TIMEOUT` (Status `FAIL`, Exit 1), in E2E- und Security-Läufen `ERROR` (Exit 2; SPEC-031, SPEC-087), nie `PASS` |
| `SPEC-176` | `TEST_POLL_BACKOFF` | Anfangswartezeit 50 ms, Faktor 2, Höchstwartezeit 1 s | Backoff des Zustands-Pollings der Testläufer, statt fester Wartezeiten (SPEC-087) |
| `SPEC-177` | `TEST_DEADLINE_BUDGET_DEPLOYMENT` | 300 s | Deadline für Start und Bereitschaft von Testinstanzen und Kubernetes-Deployment-Smoke (SPEC-088, SPEC-155 Nr. 3) |
| `SPEC-209` | `TEST_DEADLINE_BUDGET_DELAYED` | 900 s | Anm. 1 |
| `SPEC-178` | `MAX_CYCLOMATIC_COMPLEXITY` | 15 je Funktion | Anfangswert der Toolkonfiguration von `solid-check` (SPEC-077): zyklomatische Komplexität einer Funktion |
| `SPEC-179` | `MAX_LINES_PER_FUNCTION` | 60 | Anfangswert der Toolkonfiguration von `solid-check` (SPEC-077): Zeilen einer Funktion |
| `SPEC-180` | `MAX_LINES_PER_CLASS` | 600 | Anfangswert der Toolkonfiguration von `solid-check` (SPEC-077): Zeilen einer Klasse |
| `SPEC-181` | `MAX_FUNCTIONS_PER_INTERFACE` | 11 | Anfangswert der Toolkonfiguration von `solid-check` (SPEC-077): öffentliche Funktionen eines Interface als Indikator der Interface-Breite (`SOLID-ISP-01`, SPEC-111) |
| `SPEC-182` | `DRIFT_POLICY` | `RECONCILE_MANAGED` | Umgang mit einer Abweichung des Zielzustands vom Sollzustand (SPEC-119 Nr. 3, SPEC-138 Nr. 6). `RECONCILE_MANAGED`: Abweichungen bei verwalteten Zielobjekten werden erkannt, als `DRIFT_DETECTED` auditiert und über einen neuen Auftrag auf den Sollzustand zurückgeführt; Zielobjekte außerhalb der Abbildung werden nie verändert, nur als `DRIFT_REPORTED` gemeldet. Die zweite zulässige Ausprägung `REPORT_ONLY` erkennt und meldet nur, ohne Rückführung |
| `SPEC-183` | `DRIFT_CHECK_INTERVAL` | 24 h | Abstand der Drift-Prüfung (Reconciliation mit Vollinventar, SPEC-140) je Ziel und Abbildung |
| `SPEC-184` | `TRANSPORT_TLS_MIN_VERSION` | TLS 1.2 | Mindestversion der Transportabsicherung zu Zielsystemen, zum Issuer und für eingehende Verbindungen des REST-Driving-Adapters (SPEC-141 Nr. 3, SPEC-091 Nr. 4 und Nr. 5); ausgehandelt wird TLS 1.3, wo beide Seiten es unterstützen; Zertifikatskette und Servernamen werden immer geprüft, der Rückrufstatus in der Voreinstellung (SPEC-293); Suiten, Gruppen, Signaturverfahren und Schlüssellängen: SPEC-267 (Abgleich: SPEC-251 Nr. 14 und Nr. 18 bis Nr. 28); Einstellungen des Anwenders: SPEC-276, SPEC-277, SPEC-293 |
| `SPEC-185` | `RULE_PACKAGE_SIGNATURE` | Anm. 2 | Nachweis von Freigabe und Herkunft eines Regelpakets vor Aktivierung (Gültigkeit und Widerruf) und beim Laden (Digest und Signatur, SPEC-041, SPEC-027, SPEC-044); die Besetzung der Allowlist verantwortet der Security Owner (SPEC-202); jede Änderung der Allowlist wird als `ALLOWLIST_CHANGE` auditiert (SPEC-123) |
| `SPEC-188` | `PERF_TEST_ENVIRONMENT` | CI-Runner mit 4 vCPU und 16 GB Arbeitsspeicher, eine PostgreSQL-Instanz als Container mit Digest; der Lastgenerator läuft als eigener Container mit fester Zuteilung von 1 vCPU, Anwendung und PostgreSQL-Instanz teilen die übrigen 3 vCPU | Umgebung der Leistungs- und Skalierungsmessung (SPEC-203) |
| `SPEC-189` | `PERF_LOAD_PROFILE` | 1.000.000 Objekte zu je 10 Attributen; 90 % Lesen und 10 % Schreiben; 100 Requests/s über 15 min nach Cache-Warmup; Zugriffe gleichverteilt über alle Objekte; jede zehnte Mutation erzeugt einen Provisionierungsauftrag | Lastprofil der Leistungsmessung (SPEC-203); die Zielwerte stehen in [LH-QA-05](lastenheft.md#lh-qa-05--api-performance) |
| `SPEC-284` | `API_READ_P95_MS` | 200 ms | Zielwert des 95. Perzentils der Antwortzeit einer Einzelobjekt-Leseoperation (`GET /v1/objects/{id}`, SPEC-215) im Lastprofil `PERF_LOAD_PROFILE`; ein Messwert ab diesem Wert ist `FAIL` (SPEC-203 Nr. 1) |
| `SPEC-285` | `API_MUTATION_P95_MS` | 500 ms | Zielwert des 95. Perzentils der Antwortzeit einer Einzelobjekt-Mutation (`PATCH /v1/objects/{id}` mit `If-Match`, SPEC-018) im Lastprofil `PERF_LOAD_PROFILE`; ein Messwert ab diesem Wert ist `FAIL` (SPEC-203 Nr. 1) |
| `SPEC-190` | `SCALING_MIN_SPEEDUP` | 1,6 bei zwei Workern gegenüber einem Worker (80 % Effizienz); Median aus 5 Läufen; 10.000 Recalculation-Jobs; mit aktiver Audit-Kette | Mindest-Beschleunigung der Skalierungsmessung (SPEC-203); gilt nur für parallelisierbare Aufträge ([LH-QA-06](lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)) |
| `SPEC-191` | `AUDIT_ONLINE_RETENTION` | 12 Monate | Aufbewahrung eines Audit-Ereignisses im Online-Speicher, danach Überführung ins Archiv (SPEC-123) |
| `SPEC-192` | `AUDIT_ARCHIVE_RETENTION` | Die regulatorische Frist der Installation ab Erfassung des Ereignisses, mindestens `AUDIT_ONLINE_RETENTION`, in der Konfiguration der Installation benannt; ohne Angabe entfernt das Aufbewahrungsverfahren nichts aus dem Archiv; ein Wert unter `AUDIT_ONLINE_RETENTION` wird bei der Konfigurationsprüfung mit `AUDIT_CONFIGURATION_INVALID` abgewiesen | Aufbewahrung im Archiv, danach Entfernung durch das Aufbewahrungsverfahren (SPEC-123) |
| `SPEC-193` | `AUDIT_CHAIN_SIGNING_INTERVAL` | 24 h; konfigurierbar bis höchstens 24 h, ein größerer Wert wird bei der Konfigurationsprüfung mit `AUDIT_CONFIGURATION_INVALID` abgewiesen | Abstand, in dem ein Prüfpunkt mit signiertem Kettenkopf der Audit-Hash-Kette entsteht, zusätzlich zu jedem Lauf des Aufbewahrungsverfahrens und nach einem Restore (SPEC-222); die Obergrenze folgt aus „mindestens täglich“ in [LH-QA-13](lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) |
| `SPEC-194` | `EXCEPTION_MAX_DURATION` | 90 Tage, einmal um höchstens 90 Tage verlängerbar; bei einer Ausnahme zu einem Befund mittlerer Schwere (SPEC-195) 30 Tage, einmal um höchstens 30 Tage verlängerbar | Höchste Gültigkeit einer Ausnahme oder Risikoakzeptanz (SPEC-056, SPEC-071, SPEC-202) |
| `SPEC-195` | `VULN_BLOCK_THRESHOLD` | Anm. 3 | Freigabeschwelle der Schwachstellenprüfung (SPEC-070, SPEC-073) |
| `SPEC-196` | `LICENSE_POLICY` | Erlaubt: Apache-2.0, MIT, BSD-2-Clause, BSD-3-Clause, EPL-2.0, MPL-2.0; verboten: AGPL, SSPL, GPL ohne Classpath-Ausnahme; jede andere Lizenz wird zur manuellen Klärung markiert | Lizenzpolitik der Lizenzprüfung (SPEC-070, SPEC-073). Geltungsbereich: die Bestandteile jedes ausgelieferten Artefakts und Images, darunter Runner und Treiber im Image der Schema-App, und die Referenzanwendung (SPEC-272 Nr. 5, SPEC-282 Nr. 5, SPEC-283 Nr. 1); für ein Werkzeug, das der Build nur aufruft und das in keinem ausgelieferten Artefakt liegt (der Generator, SPEC-272 Nr. 1), zählt dessen eigene Lizenz, nicht die seiner Bestandteile |
| `SPEC-197` | `SUPPLY_CHAIN_REEVALUATION` | Täglich neue Bewertung der veröffentlichten SBOMs gegen den aktuellen Advisory-Stand; bei einem Advisory der Schwere kritisch erscheint binnen 7 Tagen ein Release mit Korrektur | Nachbewertung bereits veröffentlichter Releases (SPEC-115) |
| `SPEC-198` | `SIGNING_TRUST_ANCHOR` | Die Identität des Build-Workflows per OIDC (Sigstore): Aussteller und Kennung des Release-Workflows | Vertrauensanker der Release-Attestation und Release-Signatur (SPEC-072, SPEC-168); die Prüfpunkte der Audit-Kette nutzen ihn nicht (SPEC-207) |
| `SPEC-199` | `SUPPORTED_RUNTIMES` | Die zwei jüngsten JDK-LTS-Versionen (die konkreten Versionen nennt die Harness-Konfiguration); Kotlin: die aktuelle und die vorherige Minor-Version | Unterstützte Laufzeit- und Sprachversionen ([LH-RB-01](lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle)); Build und Konformitätstest laufen gegen jede (Laufzeitmatrix in SPEC-064) |
| `SPEC-200` | `VERSIONING_POLICY` | SemVer 2.0; vor 1.0 dürfen Minor-Versionen brechen, dokumentiert mit Migrationsnotiz; ab 1.0 blockiert der API-Diff jeden Bruch in Minor und Patch; geforderte Anhebung bei einem Bruch: vor 1.0 mindestens Minor, ab 1.0 Major; ohne Bruch genügt Patch; BLF und IAM werden getrennt versioniert, und `open-iam-bom` nennt die kompatible BLF-Versionsspanne | Versionierungs- und Kompatibilitätspolitik (SPEC-063, SPEC-079, SPEC-103) |
| `SPEC-201` | `MAVEN_PUBLICATION` | Group-ID `io.github.pt9912.openiam`; Basispaket gleich der Group-ID; Veröffentlichung ausschließlich in ein öffentliches Maven-Repository bei Cloudsmith im Open-Source-Plan, nicht über Maven Central, signiert nach SPEC-168; Endpunkt zum Hochladen `https://maven.cloudsmith.io/<workspace>/<repository>/`, Adresse für Verbraucher `https://dl.cloudsmith.io/public/<workspace>/<repository>/maven/` (Cloudsmith-Dokumentation „Maven Repository“, docs.cloudsmith.com, abgerufen am 2026-11-22); Workspace und Repository nennt die Release-Dokumentation; die Repository-Einstellung „Replace packages by default“ bleibt aus, dann ersetzt Cloudsmith eine vorhandene Release-Version nicht (dieselbe Quelle) | Koordinaten und Veröffentlichungsweg (SPEC-062, SPEC-065, SPEC-107, SPEC-108); die Abhängigkeiten des Builds bezieht der Build aus ihren Repositorys, etwa Flyway und den PostgreSQL-Treiber aus Maven Central (SPEC-282); das Typmodul der Anwendung und die Schema-App des Betreibers tragen eigene Koordinaten, nicht diese Group-ID (SPEC-253 Nr. 1) |
| `SPEC-207` | `AUDIT_CHAIN_SIGNATURE` | Losgelöste Signatur (Ed25519 oder ECDSA P-256, je Schlüssel als `algorithm` im Schlüsselbestand geführt, SPEC-222 Nr. 6) des Prüfpunkts der Audit-Kette; privater Schlüssel der Installation außerhalb der Audit-Datenhaltung, öffentlicher Schlüssel in der Konfiguration der Installation; Prüfung offline, ohne Netz | Signatur der Prüfpunkte nach SPEC-222, getrennt vom Release-Verfahren (SPEC-168); Besetzung, Rotation, Widerruf und Kompromittierung der Schlüssel verantwortet der Betreiber der Installation (SPEC-202 Nr. 6, SPEC-222 Nr. 6); mehrere Schlüssel gelten nebeneinander, ein neuer gilt ab dem nächsten Prüfpunkt, die Prüfpunkte nennen `keyId`, und der Schlüsselbestand hält die öffentlichen Schlüssel aller `keyId` bis zum Ablauf der Aufbewahrung der betroffenen Ereignisse |
| `SPEC-223` | `AUDIT_CHECKPOINT_RETRY` | 60 s | Abstand der Wiederholung einer ausgefallenen Prüfpunkt-Signatur, bis sie gelingt (SPEC-222 Nr. 3) |
| `SPEC-211` | `WAL_ARCHIVE_TIMEOUT` | 60 s | Höchstabstand, nach dem die WAL-Archivierung der Persistenz das laufende Segment archiviert (`archive_timeout` bzw. gleichwertig); Voraussetzung für das Recovery Point Objective von 5 Minuten (SPEC-203 Nr. 4) |
| `SPEC-229` | `LIFECYCLE_DELETION_PERIOD` | 90 Tage (ganze Tage, mindestens 1); je Installation konfigurierbar | Löschfrist: Zeit zwischen dem Übergang nach `DISABLED` mit dem Grund `LEFT` und dem Sollzustand `DELETED` der verwalteten Konten (SPEC-224 Nr. 1, SPEC-226 Nr. 5); der Wert wird beim Übergang als `deletionDueAt` gespeichert; ein Wert unter 1 wird mit `LIFECYCLE_CONFIGURATION_INVALID` abgewiesen |
| `SPEC-230` | `LIFECYCLE_DUE_CHECK_INTERVAL` | 1 h | Abstand, in dem die Zeitsteuerung fällige Rückkehrdaten und Löschfristen prüft, zusätzlich zum Lauf beim Start (SPEC-226 Nr. 2) |
| `SPEC-231` | `LIFECYCLE_TIME_ZONE` | UTC; je Installation konfigurierbar (IANA-Zeitzone) | Zeitzone des Kalendertags `returnDate`; die Reaktivierung wird zum Beginn dieses Tages in dieser Zeitzone fällig (SPEC-224 Nr. 1, SPEC-226 Nr. 1); die Löschfrist rechnet unabhängig davon in Vielfachen von 24 Stunden |
| `SPEC-232` | `LIFECYCLE_DUE_BATCH_SIZE` | 500 | Höchstzahl fälliger Übergänge je Gruppe eines Laufs der Zeitsteuerung (SPEC-226 Nr. 2) |
| `SPEC-233` | `LIFECYCLE_POST_RESTORE_DELAY` | 24 h | Aufschub von `DELETE_DUE` nach dem Abschluss eines Restore (SPEC-226 Nr. 6) |
| `SPEC-243` | `PSEUDONYM_MAC` | HMAC-SHA-256 (RFC 2104), Ausgabe 256 Bit ungekürzt | Verfahren des stabilen Pseudonyms und des Suchschlüssels des Tresors (SPEC-237 Nr. 3 und Nr. 4); Abgleich: SPEC-251 Nr. 10 |
| `SPEC-244` | `PSEUDONYM_KEY_BITS` | 256 Bit je Schlüssel (`MAC` und `VAULT`), mindestens 128 Bit; ein Provider mit kürzeren Schlüsseln besteht die Port-Contract-Fixtures nicht (SPEC-078) | Länge der Pseudonymisierungsschlüssel (SPEC-236 Nr. 3); Abgleich: SPEC-251 Nr. 11 |
| `SPEC-245` | `PSEUDONYM_TOKEN_BITS` | 256 Bit Zufall (`randomBytes` des Ports `PseudonymKeyProvider`, SPEC-236 Nr. 1), als Base64url ohne Auffüllzeichen (43 Zeichen) | Token der rückführbaren Pseudonyme (SPEC-237 Nr. 4) |
| `SPEC-246` | `PSEUDONYM_VAULT_CIPHER` | AES-256-GCM, 96-Bit-IV zufällig je Siegelung, 128-Bit-Tag, zusätzliche authentisierte Daten `context` und `token`; höchstens 2^32 (4294967296) Siegelungen je Schlüssel, die der Provider zählt (jeder Aufruf von `seal`, auch ein zurückgerollter); danach verweigert `seal` mit `PSEUDONYMIZATION_UNAVAILABLE`, bis über den Port ein neuer `VAULT`-Schlüssel aktiviert wird | Siegelung der Tresoreinträge (SPEC-236 Nr. 2); Abgleich: SPEC-251 Nr. 12 |
| `SPEC-247` | `REIDENTIFICATION_GRANT_TTL` | 1 h; konfigurierbar von 1 Minute bis 24 Stunden, ein Wert außerhalb wird mit `PSEUDONYMIZATION_CONFIGURATION_INVALID` abgewiesen und die bisherige Konfiguration bleibt wirksam | Gültigkeit einer angeforderten bzw. freigegebenen Rückführung ab `requestedAt` bzw. `approvedAt` (SPEC-239 Nr. 3, SPEC-236 Nr. 6) |
| `SPEC-248` | `PSEUDONYM_REKEY_BATCH_SIZE` | 500 | Höchstzahl der Objekte bzw. Tresoreinträge je Transaktion eines Laufs der Pseudonymisierung (SPEC-241 Nr. 3) |
| `SPEC-259` | `SCHEMA_DIGEST` | SHA-256 (FIPS 180-4) über die kanonische Form; Versionskennung `sha256:` und 64 Hexziffern | Versionskennung eines Snapshots (SPEC-255 Nr. 2) und `persistenceSchemaDigest` (SPEC-256 Nr. 6); Abgleich: SPEC-251 Nr. 9 |
| `SPEC-260` | `PERSISTENCE_DIALECT` | `postgresql` | Zieldialekt der Ableitung und Migration von `blf-persistence-jdbc` (SPEC-187 Nr. 2, SPEC-254 Nr. 3); `make schema-scripts` übergibt ihn dem Skriptgenerator als Dialekt (SPEC-295 Nr. 2) |
| `SPEC-262` | `IDENTIFIER_MAX_LENGTH` | 40 | Höchstlänge von `typeId`, `attributeId` und `relationId` (SPEC-253 Nr. 2); der längste daraus abgeleitete Name (`fk_rel_<relationId>_target_id`, 57 Byte; der CHECK eines `ENUM` `ck_a_<attributeId>` höchstens 45 Byte, SPEC-256 Nr. 11) bleibt unter der Grenze von 63 Byte des Dialekts `postgresql` (SPEC-256 Nr. 4); die Grenze hält diese Festlegung, nicht der Skriptgenerator (`GEN-05`, SPEC-295 Nr. 4) |
| `SPEC-263` | `PSEUDONYM_COLUMN_MAX_LENGTH` | 128 | Länge der Spalte `form` der Formtabelle (SPEC-256 Nr. 10); die Spalte eines pseudonymisierten Attributs ist `text` ohne `max_length` (SPEC-254); die längste Form `D1.<keyId>.<43 Zeichen>` hat höchstens 111 Zeichen (SPEC-235 Nr. 3, SPEC-236 Nr. 3, SPEC-243) |
| `SPEC-264` | `SCHEMA_ALLOW_DESTRUCTIVE` | `false` | Ob die Erzeugung der Skripte destruktive Operationen zulässt (Option `allowDestructive` des Skriptgenerators bei `make schema-scripts`, SPEC-295 Nr. 2, SPEC-257 Nr. 2) und damit ob ein Lauf der Schema-App sie ausführen darf; `true` verlangt beim Lauf zusätzlich die Freigabe eines zweiten Principals (SPEC-269 Nr. 5 und Nr. 8); der Wert gilt je Release und steht im Manifest (SPEC-278) und im Bericht (SPEC-257 Nr. 6) |
| `SPEC-289` | `SCHEMA_ALLOW_ROLLBACK` | `false` | Ob ein Release, dessen Typmodule für einen Typ eine frühere Snapshot-Version ergeben (SPEC-255 Nr. 7, SPEC-257 Nr. 2), als Rücknahme gilt (SPEC-257 Nr. 7, SPEC-271 Nr. 4): Nur mit `true` erzeugt `make schema-scripts` die Differenz zum früheren Stand, soweit die Schemadatei abweicht, und trägt `rollbackTo` mit den `snapshotVersions` in das Manifest dieses Release ein (SPEC-278 Anm. 4); mit `false` endet Stufe 2 mit `SCHEMA_INCOMPATIBLE` (`FAIL`), und ohne `rollbackTo` weist der Lauf der Schema-App den früheren Stand mit `SCHEMA_INCOMPATIBLE` ab; `rollback` braucht dieselbe Berechtigung und dieselben Freigaben wie `migrate` (SPEC-269 Nr. 5 und Nr. 8); der Wert gilt je Release, und `rollbackTo` im Manifest (SPEC-278) und im Bericht (SPEC-257 Nr. 6) weist ihn aus |
| `SPEC-265` | `SCHEMA_MIGRATION_BATCH_SIZE` | 500 | Höchstzahl der Objekte je Transaktion eines `SchemaMigrationRun` (SPEC-255 Nr. 4) |
| `SPEC-273` | `SCHEMA_RELOAD_INTERVAL` | 60 s; konfigurierbar, mindestens 1 s, ein kleinerer Wert wird beim Start mit `SCHEMA_CONFIGURATION_INVALID` abgewiesen | Höchstabstand, in dem das Framework in der laufenden Anwendung das Versionszeichen und die veröffentlichten Snapshots auf einen neuen Stand prüft, unabhängig vom Ereignis `SchemaPublished.v1` (SPEC-270 Nr. 2) |
| `SPEC-290` | `SCHEMA_APPROVAL_TTL` | 24 h; konfigurierbar von 5 Minuten bis 7 Tagen, ein Wert außerhalb wird beim Start der Schema-App mit `SCHEMA_CONFIGURATION_INVALID` abgewiesen | Gültigkeit einer Freigabe eines Laufs der Schema-App ab `approvedAt` (SPEC-269 Nr. 8) |
| `SPEC-276` | `TRANSPORT_TLS_RSA_MIN_BITS` | 3000; einstellbar von 2048 bis 4096, global, je Zielsystem und je Verbindung ohne Zielsystem (SPEC-267 Nr. 11 c)); ein Wert außerhalb wird beim Start mit `TRANSPORT_CONFIGURATION_INVALID` abgewiesen, die Untergrenze 2048 unterschreitet kein Weg | Mindestlänge des RSA-Schlüssels im Endzertifikat der Gegenstelle jeder TLS-Verbindung des Systems (SPEC-267 Nr. 1 und Nr. 6); die Voreinstellung folgt BSI TR-02102-2 (Tabelle 14); jeder Wert ungleich 3000 ist eine ausgewiesene Abweichung, ein Wert unter 3000 eine Lockerung (SPEC-267 Nr. 11, SPEC-251 Nr. 23); die Signaturen der Zugriffstokens bleiben bei 3000 Bit (SPEC-091 Nr. 1) |
| `SPEC-277` | `TRANSPORT_TLS_CERT_PKCS1` | `ALLOW`; die zweite Ausprägung ist `DENY`; global, je Zielsystem und je Verbindung ohne Zielsystem (SPEC-267 Nr. 11 c)) | Ob `rsa_pkcs1_sha256`, `rsa_pkcs1_sha384` und `rsa_pkcs1_sha512` als Signaturen in Zertifikatsketten angenommen werden (SPEC-267 Nr. 5); `ALLOW` ist die bewusste, dokumentierte Abweichung der Voreinstellung (SPEC-251 Nr. 22), `DENY` folgt der Richtlinie und ist als Abweichung von der Voreinstellung ausgewiesen (SPEC-267 Nr. 11); ein anderer Wert wird beim Start mit `TRANSPORT_CONFIGURATION_INVALID` abgewiesen |
| `SPEC-293` | `TRANSPORT_TLS_REVOCATION_CHECK` | `REQUIRE`; die zweite Ausprägung ist `OFF`; einstellbar je Zielsystem und je Verbindung ohne Zielsystem (SPEC-267 Nr. 11 c)); ein globales `OFF` wird beim Start mit `TRANSPORT_CONFIGURATION_INVALID` abgewiesen (SPEC-267 Nr. 11 d)) | Ob der Trust-Manager den Rückrufstatus jedes Zertifikats im Pfad prüft (SPEC-267 Nr. 7 a)); `REQUIRE` folgt TR-02103 Abschnitt 8.5, `OFF` ist eine Lockerung nach SPEC-267 Nr. 11 mit Begründung, Audit-Ereignis und Eintrag in `tlsDeviations`, bei der die übrige Zertifikatsprüfung unverändert gilt (Abgleich: SPEC-251 Nr. 26); ein anderer Wert wird beim Start mit `TRANSPORT_CONFIGURATION_INVALID` abgewiesen |
| `SPEC-278` | `SCHEMA_SCRIPT_FORM` | Verzeichnis `schema/` im Repository der Anwendung: Skript `V<n>__<d>.sql`, Rücknahme-Skript `rollback/R<n>__<d>.sql`, Datei des Stands `states/S<n>__<d>.yaml` (byte-gleich `schema.yaml` des Zielstands, SPEC-256 Nr. 11), Bericht des Skriptgenerators `reports/V<n>__<d>.report.yaml` (YAML, SPEC-295 Nr. 3), Manifest `schema-scripts.json`; `<n>` ist eine ganze Zahl ab 1, lückenlos aufsteigend in der Folge der Skripte (nur ein Skript vergibt eine Zahl: ein Stand ohne Skript, auch eine Rücknahme ohne Skript nach SPEC-257 Nr. 7, vergibt keine, eine Rücknahme mit Skript die nächste); `<d>` sind die ersten 16 Hexziffern des `persistenceSchemaDigest` des Zielstands; UTF-8, Zeilenende LF; im Image liegen Skripte, Dateien der Stände und Manifest unter `/app/schema/` | Anm. 4 |
| `SPEC-249` | `AUDIT_CHAIN_HASH` | SHA-256 (FIPS 180-4) über den kanonischen Inhalt eines Ereignisses und `previousHash`; die Kettenwurzel ist der SHA-256 der Installationskennung (UTF-8) | Hashverfahren der Audit-Kette (SPEC-123, SPEC-222); Abgleich: SPEC-251 Nr. 8 |
| `SPEC-268` | `LOG_TIMESTAMP_FORMAT` | RFC 3339 in UTC mit Suffix `Z` und Millisekunden, etwa `2026-11-22T09:30:15.123Z` | Darstellung jedes Zeitstempels, den das System in Audit-Ereignissen (`occurredAt`), Prüfpunkten (`signedAt`) und Logeinträgen (`timestamp`, SPEC-128) ausgibt; der Zeitpunkt stammt aus dem Port `Clock` (SPEC-226 Nr. 4), dessen Synchronisation der Betreiber verantwortet; Abgleich: SPEC-250 |
| `SPEC-288` | `OBJECT_QUERY_MAX_LIMIT` | 1000; `limit` ohne Angabe 100 | Höchstzahl der Treffer je Seite der Gleichheitsauswahl (SPEC-238 Nr. 3, SPEC-287); ein `limit` unter 1 oder über dem Wert wird mit `SCHEMA_VALIDATION_FAILED` abgewiesen (Prüfreihenfolge: SPEC-238 Nr. 3 c)) |

Anm. 1: Deadline je asynchronem Wartepunkt der Klasse „verzögert sichtbar oder mit Retry“: Szenarien, deren Orakel ein
Backoff, die verzögerte Sichtbarkeit oder die Erschöpfung der Versuche voraussetzt (KC-E2E-005, SCIM-E2E-003,
CLOUD-E2E-003, CLOUD-E2E-004, CLOUD-E2E-012, PROV-E2E-001, PROV-E2E-004, `LC-E2E-001` und `LC-E2E-008` gegen die Cloud-
und Infrastruktur-Ziele); Summenregel: Die Deadline deckt die Summe aus den Wartezeiten bis zur Quarantäne (mit den
Defaults 254 s, mit Jitter höchstens rund 305 s, SPEC-166), einem Sichtbarkeitsfenster (300 s, SPEC-161) und einer
Reserve von rund 20 % ab; 900 s decken ein Szenario mit einem Backoff-Durchlauf und einem Fenster ab. Ein Szenario, das
mehr als ein Fenster durchläuft (etwa nach jedem erneuten `apply`, SPEC-138 Nr. 5), verkürzt Fenster, Backoff oder
Versuchszahl (SPEC-161, SPEC-165, SPEC-166) so, dass die Summe unter der Deadline bleibt, und weist die Werte im Bericht
aus; Überschreitung ist `ERROR`, nie `PASS`

Anm. 2: SHA-256-Digest über den kanonischen Paketinhalt; losgelöste Signatur der Freigabeidentität (Ed25519 oder ECDSA
P-256); Prüfung gegen die konfigurierte Allowlist von Freigeber-Schlüsseln, ohne Netz; ein Allowlist-Eintrag ist
`{ keyId, approverPrincipal, validFrom, validUntil, revokedAt? }`; bei der Aktivierung muss `approvedAt` in `validFrom`
bis `validUntil` liegen und der Schlüssel darf zum Zeitpunkt der Aktivierung nicht widerrufen sein (`revokedAt` vor der
Aktivierung: nicht in der Allowlist), beim Laden eines bereits aktivierten Pakets prüft die Runtime nur Digest und
Signatur gegen die Schlüsselhistorie, sodass ein Ablauf oder Widerruf nach der Aktivierung das aktive Paket nicht
unladbar macht

Anm. 3: Maßgeblich ist der CVSS-3.1-Basiswert der National Vulnerability Database, ersatzweise der des Advisories des
Herstellers bzw. der GitHub Security Advisories; die verwendete Quelle und Version stehen im Befund. Blockiert:
Basiswert ab 7,0 mit bekannter Korrektur oder Treffer in der KEV-Liste (CISA, aktiv ausgenutzte Schwachstellen); ein
Basiswert ab 7,0 ohne verfügbare Korrektur braucht eine dokumentierte Disposition (SPEC-070) und blockiert ohne sie als
unbewerteter Befund; mittlere Schwere (Basiswert 4,0 bis unter 7,0) nur mit Ausnahme nach SPEC-194. Die Schwere gilt nur
für Schwachstellenbefunde, nicht für Risikoakzeptanzen (SPEC-056)

Anm. 4: Form der Skripte und ihrer Nachweise (SPEC-257 Nr. 2): Die Namen sind eine Festlegung dieser Spezifikation
(Präfix `V`, Nummer, `__`, Beschreibung); den Namen legt `make schema-scripts` mit dem Ausgabepfad selbst fest, und ein
Runner erhält Nummer, Name und Inhalt über `ScriptSet` (SPEC-281 Nr. 1). Das Manifest führt `manifestVersion` (1),
`dialect`, `allowDestructive`, `generator { name, version, imageDigest }` (SPEC-295 Nr. 3), `rollbackTo?`
(`{ n, persistenceSchemaDigest, snapshotVersions }`), `snapshotStands` (Liste der Stände der Typen in der Folge der
Releases, je Eintrag `{ snapshotVersions, persistenceSchemaDigest }`; Stufe 2 hängt einen Eintrag an, sobald die
abgeleiteten `snapshotVersions` vom letzten Eintrag abweichen, auch ohne Skript, SPEC-257 Nr. 2) und je Skript:

```text
{
  n, file, sha256, phase, persistenceSchemaDigest, previousSchemaDigest?, operationsTotal, destructiveCount,
  planFullyRollbackable, rollbackFile?, rollbackSha256?, reportSha256, irreversible?
}
```

`phase` ist die Phase, in der das Skript entsteht; eine Phase ohne Änderung erzeugt keines (SPEC-257 Nr. 2).
`rollbackTo` steht nur im Manifest eines Release, das eine Rücknahme ist (SPEC-257 Nr. 7); `n` ist die Nummer ihres
Skripts, und entsteht keines, die des maßgeblichen Skripts nach SPEC-257 Nr. 2, dessen `persistenceSchemaDigest` dem der
Rücknahme gleicht. Die Größen `operationsTotal`, `destructiveCount` und `planFullyRollbackable` stammen aus dem Bericht
des Skriptgenerators zum Skript (SPEC-295 Nr. 3); `planFullyRollbackable` heißt, dass alle Anweisungen des Skripts in
einer Transaktion laufen (`GEN-07`), nicht, dass ein Rücknahme-Skript möglich ist. Für den Anfangsstand (`n` = 1,
SPEC-257 Nr. 2) ist `destructiveCount` 0 (`GEN-03`). `irreversible` übernimmt die Meldung des Generators, dass er die
Rücknahme des Skripts als Vorwärtskorrektur nicht erzeugt (`GEN-08`): je gemeldeter Spalte ein Eintrag
`{ reason, table, column, typeId?, attributeId?, … }` mit `reason`, `table`, `column` und den weiteren Angaben
(`details`) des Generators unter ihren Namen, dazu bei der Spalte eines Attributs `typeId` und `attributeId` aus der
Zuordnung von Tabelle und Spalte zu Typ und Attribut, die die Ableitung kennt; die Einträge stehen aufsteigend nach
`table` und `column`, und ohne Meldung fehlt `irreversible`. Grund und Angaben der Referenzbestückung
(`TEXT_LENGTH_WIDENED` mit `maxLengthBefore` und `maxLengthAfter`, `DECIMAL_WIDENED` mit `precisionBefore`,
`scaleBefore`, `precisionAfter` und `scaleAfter`) stehen in SPEC-282 Nr. 2 c). Ein Skript mit
`irreversible` ist nicht umkehrbar: Die Rücknahme dahinter entsteht nicht (SPEC-257 Nr. 7 b)); `planFullyRollbackable`
und ein Rücknahme-Skript ändern daran nichts. Der SHA-256 der Datei des Zielstands eines Skripts ist sein
`persistenceSchemaDigest` (SPEC-256 Nr. 6 und Nr. 11). Skripte, Rücknahme-Skripte, Berichte, Dateien der Stände und
Manifest sind im Pull Request prüfbar und Release-Artefakte mit SHA-256 (SPEC-072)

### SPEC-127 — Bestätigung der Defaults
Jeder Default ist konfigurierbar und gilt, bis eine Änderung der Spezifikation einen anderen Wert festlegt. Die
Standardwerte der Grenzen der Regel-Engine führen SPEC-006, SPEC-172 bis SPEC-174 und SPEC-208.

## 4. Fehler-Codes und Logging-Felder

Die Codes sind transportfrei; die genannten HTTP-Status gelten nur für den REST-Driving-Adapter (SPEC-129).

| ID | Code | Auslöser | Verhalten |
|---|---|---|---|
| `SPEC-009` | `OBJECT_VERSION_CONFLICT` | Erwartete Version veraltet; geprüft erst nach bestandener Berechtigung (SPEC-126) | Keine Mutation |
| `SPEC-010` | `SCHEMA_VALIDATION_FAILED` | Ungültige Objektinstanz (fehlendes Pflichtattribut, Wert außerhalb des Wertebereichs, verletzte Kardinalität); eine ungültige Typdeklaration ist `TYPE_REGISTRATION_INVALID` (SPEC-120) | Keine Instanz, Feldpfade ohne Wert |
| `SPEC-011` | `RULE_CYCLE_DETECTED` | Zyklischer Graph | Publish verweigert |
| `SPEC-012` | `ACCESS_DENIED` | Policy verweigert, oder Principal nicht berechtigt (Security Context, SPEC-042) | Keine Mutation, keine sensiblen Details |
| `SPEC-013` | `CONNECTOR_RETRYABLE` | Temporärer Zielsystemfehler | Retry nach Policy (Klassifikation: SPEC-135, SPEC-139); nach erschöpften Wiederholungen `QUARANTINED` mit `RETRIES_EXHAUSTED` (SPEC-119 Nr. 3) |
| `SPEC-030` | `RULE_SNAPSHOT_UNAVAILABLE` | Gepinnter Snapshot fehlt | Keine Mutation, expliziter Fehler |
| `SPEC-031` | `CONFORMANCE_TIMEOUT` | Abhängige Jobs im Konformitätslauf nicht fristgerecht abgeschlossen | Status `FAIL`, Exit 1 (SPEC-121 Nr. 4); kein fachliches Erfolgsergebnis |
| `SPEC-032` | `RULE_PACKAGE_REJECTED` | Ungültige oder ausführbare Kundenlogik | Veröffentlichung verweigert, validierte Fehlerpfade |
| `SPEC-044` | `RULE_PACKAGE_INTEGRITY_FAILED` | Digest/Herkunft nicht verifiziert | Keine Aktivierung, Security Audit |
| `SPEC-045` | `RULE_PACKAGE_NOT_APPROVED` | Freigabe fehlt oder SoD verletzt | Keine Veröffentlichung |
| `SPEC-046` | `ACCESS_DENIED` | Dieselbe Festlegung wie SPEC-012; die Kennung bleibt als Verweis bestehen | Keine eigene Festlegung; maßgeblich ist SPEC-012 |
| `SPEC-047` | `EVALUATION_BUDGET_EXCEEDED` | Eine deterministische Grenze (`maxSteps`, `maxDepth`, `maxInputBytes`, `maxValueBytes`) ist überschritten | Sicherer Abbruch, kein Commit; die Fehlerantwort und der Decision Trace nennen die ausgelöste Grenze (`limit`) |
| `SPEC-048` | `THREAT_MODEL_REVIEW_REQUIRED` | Pflichtanalyse fehlt | Release-Gate blockiert |
| `SPEC-292` | `QUERY_ATTRIBUTE_NOT_INDEXED` | Gleichheitsauswahl (SPEC-238 Nr. 3, SPEC-287) nach einem Attribut, das weder pseudonymisiert ist noch `@Indexed` oder `@Unique` trägt (SPEC-253 Nr. 3) | Abgewiesen ohne Auswahl; Prüfreihenfolge: SPEC-238 Nr. 3 c) |

### SPEC-128 — Logfelder
Logfelder: `timestamp` (Format `LOG_TIMESTAMP_FORMAT`, SPEC-268), `correlation_id`, `operation`, `result`,
`duration_ms`. Logeinträge, Spans und Fehlerantworten tragen keine Attributwerte (nur Kennungen), keine Tokens und keine
Secrets (SPEC-119 Nr. 6).

### SPEC-129 — Transportabbildung der Fehlercodes
Der Kern liefert den Fehlercode und ist transportfrei. Die folgenden HTTP-Status gelten ausschließlich für den
REST-Driving-Adapter; ein anderer Driving Adapter bildet denselben Code auf seine Transportsemantik ab. Fehlerantworten
tragen den Code, einen Hinweis zur Behebung (SPEC-204) und die Korrelations-ID, keine sensiblen Details.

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
| `TOKEN_REJECTED` | 401 |
| `OBJECT_REFERENCED` | 409 |
| `RELATION_INVALID` | 422 |
| `AUDIT_EVENT_IMMUTABLE` | 409 |
| `PROVISIONING_RESUME_REJECTED` | 409 |
| `LIFECYCLE_TRANSITION_INVALID` | 409 |
| `LIFECYCLE_REASON_INVALID` | 422 |
| `LIFECYCLE_RETURN_DATE_INVALID` | 422 |
| `LIFECYCLE_HOLD_RELEASE_REJECTED` | 409 |
| `PSEUDONYMIZATION_UNAVAILABLE` | 503 |
| `REIDENTIFICATION_DENIED` | 403 |
| `REIDENTIFICATION_GRANT_INVALID` | 409 |
| `REIDENTIFICATION_NOT_POSSIBLE` | 422 |
| `PSEUDONYM_QUERY_UNSUPPORTED` | 422 |
| `QUERY_ATTRIBUTE_NOT_INDEXED` | 422 |
| `UNIQUENESS_VIOLATED` | 409 |
| `OPERATION_UNKNOWN` | 404 |

Die übrigen Codes erreichen keinen Client des REST-Adapters und haben keinen Status: `CONNECTOR_RETRYABLE` und
`CONNECTOR_PERMANENT_FAILURE` sind Zustand und Fehlercode eines Provisionierungsauftrags,
`RECALCULATION_ATTEMPTS_EXHAUSTED` der eines Recalculation-Auftrags, `CONFORMANCE_TIMEOUT` und
`THREAT_MODEL_REVIEW_REQUIRED` Ergebnisse von Gates und `PORT_NOT_CONFIGURED`, `CONNECTOR_CONFIGURATION_INVALID`,
`AUDIT_CONFIGURATION_INVALID`, `LIFECYCLE_CONFIGURATION_INVALID`, `PSEUDONYMIZATION_CONFIGURATION_INVALID`,
`TYPE_REGISTRATION_INVALID` und `SCHEMA_VERSION_MISMATCH` Bootstrap-Fehler (die beiden letzten als Ergebnis der Prüfung
beim Start); `TYPE_REGISTRATION_INVALID`, `SCHEMA_INCOMPATIBLE` und `SCHEMA_CHANGE_NOT_APPROVED` sind außerdem Befunde
des Laufs der Schema-App, und `SCHEMA_MIGRATION_BLOCKED` ist das Ergebnis eines Gates, `SCHEMA_GENERATION_BLOCKED` das
von Stufe 2 (SPEC-257 Nr. 4).

Zusätzlich gilt: `SCHEMA_CONFIGURATION_INVALID`, `TRANSPORT_CONFIGURATION_INVALID` und
`TRANSACTION_ADAPTER_NOT_CONFIGURED` sind Bootstrap-Fehler, und `SCHEMA_RELOAD_FAILED` ist der Befund des Frameworks in
der laufenden Anwendung, wenn es einen veröffentlichten Stand nicht übernimmt; keiner dieser vier Codes erreicht einen
Client des REST-Adapters, ebenso wenig `TRANSPORT_DEVIATION_NOT_AUDITABLE`, die Ursache eines Abbruchs des Laufs der
Schema-App (SPEC-267 Nr. 11 i)). `TRANSPORT_NOT_SECURED` ist außer Ursachencode eines Auftrags (SPEC-139) auch
Bootstrap-Fehler: Das Framework kann beim Start die Verbindung zur Datenhaltung von `blf-persistence-jdbc` nicht mit
erzwungener Transportabsicherung herstellen (SPEC-267 Nr. 7 a)), auch weil `resolve` ihr Client-Zertifikat nicht liefert
(SPEC-095 f) (2)).

### SPEC-120 — Fehlercodes zu den Negative-Kriterien des Lastenhefts

Die Codes ergänzen die Tabelle oben für Negative-Kriterien, die eine eindeutige Fehlerkennung verlangen.

| Code | Bezug | Auslöser | Verhalten |
|---|---|---|---|
| `OBJECT_NOT_FOUND` | [LH-FA-02](lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | Lesen, Ändern oder Löschen einer Kennung, die nicht vorhanden ist, durch einen Principal mit Leseberechtigung für den Typ (SPEC-126, Existenzaussagen) | Keine Mutation |
| `EVALUATION_ERROR` | [LH-QA-14](lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) | Fehler der Auswertung innerhalb der Grenzen, etwa Division durch null oder ein Typfehler zur Laufzeit (SPEC-186 Nr. 3), auch der Vergleich zweier stabiler Pseudonyme ohne gemeinsamen lesbaren Schlüssel (SPEC-238 Nr. 1) | Auswertung abgebrochen, keine Mutation, kein Outbox-Effekt |
| `UNSUPPORTED_CONTRACT_VERSION` | [LH-FA-08](lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) | Unbekannte oder nicht unterstützte Vertragsversion | Keine Mutation |
| `PROCESS_DEFINITION_INVALID` | [LH-FA-04](lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | Unbekannter Step-Typ oder nicht erlaubte Aktion (SPEC-121) | Veröffentlichung verweigert, Fehlerpfad der Definition |
| `CONNECTOR_PERMANENT_FAILURE` | [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) | Dauerhafter Fehler einer der Klassen nach SPEC-139: ungültige Zugangsdaten, fehlende Rechte, Validierungs- oder Schemaverstoß, fehlende Definition im Ziel, Verstoß gegen Rechtegrenze, Geltungsbereich oder Abbildung, fehlende Transportabsicherung (Keycloak: SPEC-135); ein mehrdeutiger Treffer gehört nicht dazu, er ist Quarantäne mit `MATCH_AMBIGUOUS`; der Ursachencode steht im Auftrag (SPEC-139), und der Fehlercode gilt auch für Verstöße, die vor dem Aufruf erkannt werden | Keine automatische Wiederholung; der Auftrag geht nach `QUARANTINED` und verlässt den Zustand nur durch eine autorisierte, auditierte manuelle Entscheidung (Wiederaufnahme oder Verwerfen, SPEC-119 Nr. 3) |
| `TOKEN_REJECTED` | [LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung) | Fehlendes Token, ungültige Signatur, falscher Issuer/Audience, abgelaufenes Token, unzulässiger Algorithmus, nicht bestimmbarer oder falscher Token-Typ (ID-Token statt Access Token), unbekanntes `kid` (SPEC-091) | Keine Mutation, keine Provisionierung |
| `PORT_NOT_CONFIGURED` | [LH-FA-26](lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) | Erforderliche Port-Implementierung fehlt oder Modulversionen sind inkompatibel; fehlt der Port `UnitOfWork`, gilt allein `TRANSACTION_ADAPTER_NOT_CONFIGURED` | Bootstrap-Fehler, kein stiller Remote-Fallback (SPEC-101) |
| `TRANSACTION_ADAPTER_NOT_CONFIGURED` | [LH-FA-10](lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) | Beim Start ist kein Transaktionsadapter angebunden, also keine Implementierung des Ports `UnitOfWork` (SPEC-026, [LH-FA-10.a](#lh-fa-10a--transaktionaler-monolith)) | Start abgewiesen (fail-closed), bevor eine Anfrage angenommen wird; kein Zugriff auf die Datenhaltung; Bootstrap-Fehler |
| `OBJECT_REFERENCED` | [LH-FA-02](lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | Löschung eines Objekts, auf das noch eingehende Referenzen bestehen (SPEC-125) | Löschung abgelehnt, alle beteiligten Objekte unverändert |
| `RELATION_INVALID` | [LH-FA-02](lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | Relation verletzt die veröffentlichte Kardinalität oder verweist auf ein nicht existentes Ziel (SPEC-125) | Änderung vollständig abgelehnt, weder Relation noch Outbox-Ereignis |
| `AUDIT_EVENT_IMMUTABLE` | [LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | Änderung oder Löschung eines bestehenden Audit-Ereignisses über den Anwendungspfad (SPEC-123) | Abgelehnt, Ereignis unverändert; der Versuch wird als Audit-Ereignis erfasst |
| `CONNECTOR_CONFIGURATION_INVALID` | [LH-FA-30](lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-optionale-provisionierungsziele) | Die Konfiguration eines Connectors ist ungültig (etwa ein langlebiger statischer Schlüssel, SPEC-146 Nr. 7) | Konfiguration abgewiesen, keine Verbindung, kein Auftrag; Bootstrap-Fehler |
| `RECALCULATION_ATTEMPTS_EXHAUSTED` | [LH-FA-03](lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | Versuchszahl eines Recalculation-Auftrags erreicht `MAX_RECALC_ATTEMPTS` (SPEC-007) | Keine weitere automatische Verarbeitung; Auftrag in Quarantäne (SPEC-119 Nr. 1) |
| `EVALUATION_TIMEOUT` | [LH-FA-15](lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) | Die Laufzeitgrenze `maxDuration` einer Auswertung ist überschritten (Schutz der Anwendung, SPEC-043) | Sicherer Abbruch, kein Commit; nicht Teil des Paritätsvergleichs |
| `AUDIT_CONFIGURATION_INVALID` | [LH-QA-13](lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) | Die Konfiguration der Audit-Aufbewahrung oder der Prüfpunkte ist ungültig: `AUDIT_CHAIN_SIGNING_INTERVAL` über 24 h (SPEC-193) oder `AUDIT_ARCHIVE_RETENTION` unter `AUDIT_ONLINE_RETENTION` (SPEC-192) | Konfiguration abgewiesen, bisherige bleibt wirksam; Bootstrap-Fehler |
| `PROVISIONING_RESUME_REJECTED` | [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) | Wiederaufnahme eines Auftrags, der die Rechtegrenze oder den Geltungsbereich verletzt (`PRIVILEGE_EXCEEDED`, `SCOPE_VIOLATION`), oder eines überholten Auftrags (SPEC-119 Nr. 3, SPEC-225 Nr. 3) | Wiederaufnahme abgelehnt, Auftrag bleibt `QUARANTINED`; zulässig sind Verwerfen und ein neuer Auftrag |
| `LIFECYCLE_TRANSITION_INVALID` | [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | Übergang des Lebenszyklus, der für Zustand und Grund nicht vorgesehen ist (SPEC-224 Nr. 3) | Abgelehnt, Zustand, Zuordnungen und Konten unverändert |
| `LIFECYCLE_REASON_INVALID` | [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | Grund der Deaktivierung fehlt, liegt außerhalb der geschlossenen Menge (auch als Freitext) oder ist bei `ACTIVE` gesetzt (SPEC-224 Nr. 1) | Abgelehnt, Zustand unverändert |
| `LIFECYCLE_RETURN_DATE_INVALID` | [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | Rückkehrdatum bei einem anderen Grund als `TEMPORARY_ABSENCE`, kein gültiger Kalendertag oder nicht später als der Tag des Übergangs (SPEC-224 Nr. 3) | Abgelehnt, Zustand unverändert |
| `LIFECYCLE_HOLD_RELEASE_REJECTED` | [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | Aufheben einer Sicherheitssperre oder Wechsel nach `LEFT` durch den Principal, der die Sperre ausgelöst hat (Vier-Augen-Regel, SPEC-224 Nr. 4) | Abgelehnt, Identität bleibt `DISABLED` mit `SECURITY_HOLD`; der Versuch wird als `LIFECYCLE_CHANGE` mit `REJECTED` erfasst (SPEC-227) |
| `LIFECYCLE_CONFIGURATION_INVALID` | [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | `LIFECYCLE_DELETION_PERIOD` unter 1 Tag, nicht ganzzahlig oder nicht numerisch, oder `LIFECYCLE_TIME_ZONE` unbekannt (SPEC-229, SPEC-231) | Konfiguration abgewiesen, bisherige bleibt wirksam; Bootstrap-Fehler |
| `PSEUDONYMIZATION_UNAVAILABLE` | [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | Schlüssel oder Tresor nicht verfügbar, kein aktiver Schlüssel, Siegelungsgrenze erreicht (SPEC-236 Nr. 5) | Mutation scheitert vollständig (fail-closed): kein Klartext-Fallback, kein Teilzustand, kein Ereignis; im Auftrag temporär ohne Zielwirkung (SPEC-239 Nr. 2) |
| `REIDENTIFICATION_DENIED` | [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | Freigabe durch den Anfordernden, Attribut oder Objekt außerhalb der Freigabe, Rückführung für einen Auftrag nicht zugelassen (SPEC-239) | Abgelehnt, kein Klartext; als `REIDENTIFICATION` mit `REJECTED` erfasst |
| `REIDENTIFICATION_GRANT_INVALID` | [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | Freigabe nicht im Zustand `APPROVED`, abgelaufen oder bereits verwendet (SPEC-239 Nr. 3) | Abgelehnt, kein Klartext; als `REIDENTIFICATION` mit `REJECTED` erfasst |
| `REIDENTIFICATION_NOT_POSSIBLE` | [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | Das Attribut ist `DETERMINISTIC`, der Schlüssel vernichtet oder der Tresoreintrag fehlt (SPEC-237 Nr. 5, SPEC-240 Nr. 3) | Abgelehnt, kein Klartext |
| `PSEUDONYM_QUERY_UNSUPPORTED` | [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | Bereichs-, Teiltext-, Muster- oder Sortierabfrage auf einem pseudonymisierten Attribut (SPEC-238 Nr. 2) | Abgelehnt, keine Auswahl |
| `SCHEMA_CHANGE_NOT_APPROVED` | [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration) | Änderung von `pseudonymization` ohne gültige Freigabe durch einen zweiten, berechtigten Principal im Lauf der Schema-App (SPEC-255 Nr. 6, SPEC-269 Nr. 8, SPEC-241 Nr. 2) | Lauf der Schema-App abgewiesen, nichts veröffentlicht, der zuletzt aktive Snapshot bleibt aktiv, Bestand unverändert; der Versuch wird als Ablehnung auditiert; ein Start mit den geänderten Typen endet mit `SCHEMA_VERSION_MISMATCH` (SPEC-255 Nr. 7) |
| `TYPE_REGISTRATION_INVALID` | [LH-FA-01](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) | Typdeklaration ungültig: nicht unterstützter Datentyp, Referenz auf einen nicht registrierten Typ, für den Datentyp nicht zulässige Ergänzung (SPEC-254 Nr. 1), doppelte oder ungültige Kennung (SPEC-253 Nr. 2), `@Pseudonymized` an einem Attribut, das nicht vom Datentyp Text ist, und an jedem berechneten Attribut (SPEC-235 Nr. 1) | Registrierung als Ganzes abgewiesen, Feldpfad ohne Wert, kein Snapshot; im Lauf der Schema-App und in `make schema-check` Abbruch ohne Veröffentlichung, beim Start Bootstrap-Fehler der Prüfung (fail-closed), ohne Veröffentlichung |
| `SCHEMA_INCOMPATIBLE` | [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration) | Inkompatible Änderung eines Typs ohne passende Migrationsstrategie, auch ein unzulässiger Wechsel von `pseudonymization` (SPEC-241 Nr. 1), oder ein Stand, der früher ist als der aktive, ohne zugelassene Rücknahme (SPEC-255 Nr. 3, Nr. 4, Nr. 7, SPEC-289), im Lauf der Schema-App und in Stufe 2 (SPEC-257 Nr. 2); beim Nachladen als Ursache von `SCHEMA_RELOAD_FAILED` | Registrierung abgewiesen mit Anzahl und betroffenen Typen, aktiver Snapshot und Bestand unverändert, Abbruch des Laufs der Schema-App ohne Änderung der Datenbank und ohne Veröffentlichung; beim Start meldet die Prüfung `SCHEMA_VERSION_MISMATCH` (SPEC-255 Nr. 7) |
| `SCHEMA_GENERATION_BLOCKED` | [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) | Der Skriptgenerator erzeugt in Stufe 2 die Ausgabe einer Differenz nicht vollständig und meldet `BLOCKED` (SPEC-295 `GEN-06`): etwa eine destruktive Operation ohne `SCHEMA_ALLOW_DESTRUCTIVE` (SPEC-264, `GEN-03`), eine Änderung, die er nicht erzeugt, auch eine kompatible (SPEC-255 Nr. 3), oder die Rücknahme hinter einem Skript mit `irreversible` (SPEC-257 Nr. 4, Nr. 7 b)) | `make schema-scripts` endet mit `FAIL`; kein Skript, das Manifest bleibt unverändert; der Befund übernimmt Grund und Diagnosen des Generators und nennt je betroffener Spalte Tabelle, Spalte, Typ und Attribut und einen Eintrag `irreversible` des Manifests für dieselbe Spalte |
| `UNIQUENESS_VIOLATED` | [LH-FA-01](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) | Der Wert eines `@Unique`-Attributs ist in der Installation bereits vergeben (SPEC-253 Nr. 6), bei einem stabil pseudonymisierten Attribut auch unter einem früheren, noch lesbaren Schlüssel (SPEC-235 Nr. 7) | Mutation abgelehnt ohne den Wert zu nennen, keine Instanz, kein Ereignis |
| `OPERATION_UNKNOWN` | [LH-FA-01](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) | Anfrage an eine Operation, die die Schnittstelle nicht kennt, etwa eine Operation zum Schreiben von Typen (SPEC-019) | Abgewiesen ohne Wirkung; der REST-Adapter antwortet mit 404 (SPEC-129) |
| `SCHEMA_VERSION_MISMATCH` | [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration) | Das Versionszeichen des Persistenzschemas fehlt oder weicht vom abgeleiteten ab (SPEC-257 Nr. 5), beim Start entspricht eine abgeleitete Snapshot-`version` nicht der aktiven (SPEC-255 Nr. 7), oder die Strukturprüfung der Schema-App bzw. der Vergleich des Schemas mit der Datenbank ergibt einen Unterschied (SPEC-257 Nr. 4) | Bootstrap-Fehler ohne Schreibzugriff und ohne DDL; beim Vergleich Befund `FAIL` |
| `SCHEMA_MIGRATION_BLOCKED` | [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) | Die Schema-App blockiert die Migration: eine destruktive Operation ohne gültige Freigabe (SPEC-269 Nr. 5 und Nr. 8), eine Abweichung der Prüfsumme eines angewendeten Skripts oder des Verlaufs des Runners (SPEC-257 Nr. 4), `contract` vor `COMPLETED` (SPEC-271 Nr. 2), `rollback` mit einem weiteren ausstehenden Skript (SPEC-257 Nr. 7 c)), `rollback` gegen Bestand, der eine Bedingung des früheren Stands verletzt, die die Datenbank nicht selbst erzwingt, und `rollback`, der die Länge eines pseudonymisierten Attributs verengt, beide vor jeder Änderung (SPEC-257 Nr. 7 g), h)), oder ein Skript scheitert bei der Ausführung, auch das einer Rücknahme an Bestand (SPEC-257 Nr. 4, Nr. 7 d)) | Migration nicht bzw. nicht vollständig ausgeführt; der Befund nennt den Stand des Verlaufs des Runners; Befund `FAIL` |
| `SCHEMA_RELOAD_FAILED` | [LH-FA-35](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) | Das Framework übernimmt in der laufenden Anwendung einen veröffentlichten Stand nicht: ein inkompatibler Snapshot ohne Strategie, ein Snapshot mit abweichendem Digest, eine Lücke in der `ordinal`, ein nicht lesbarer Snapshot, ein abweichendes Versionszeichen oder ein nicht lesbarer Bestand; `reasonCode` nennt die Ursache (SPEC-270 Nr. 5) | Der bisherige Snapshot bleibt aktiv, kein Teilzustand, Befund in `SchemaReloadStatus`, Wiederholung im nächsten Intervall; kein Client-Fehler |
| `SCHEMA_CONFIGURATION_INVALID` | [LH-FA-35](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) | `SCHEMA_RELOAD_INTERVAL` unter 1 s (SPEC-273) oder `SCHEMA_APPROVAL_TTL` außerhalb von 5 Minuten bis 7 Tagen (SPEC-290) | Konfiguration abgewiesen; Bootstrap-Fehler bzw. Abbruch des Laufs der Schema-App mit Exit 2 |
| `TRANSPORT_CONFIGURATION_INVALID` | [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) | `TRANSPORT_TLS_RSA_MIN_BITS` außerhalb von 2048 bis 4096, `TRANSPORT_TLS_CERT_PKCS1` mit einem anderen Wert als `ALLOW` und `DENY`, `TRANSPORT_TLS_REVOCATION_CHECK` mit einem anderen Wert als `REQUIRE` und `OFF` oder global mit `OFF`, eine Abweichung von der Voreinstellung ohne gültige Begründung oder ein Geltungsbereich mit unbekanntem Namen einer Verbindung, je in der Konfiguration oder im Richtlinienobjekt, sowie derselbe Parameter im selben Geltungsbereich mit verschiedenem Wert oder verschiedener Begründung in beiden (SPEC-267 Nr. 11 b) bis d), SPEC-276, SPEC-277, SPEC-293) | Start abgewiesen (fail-closed), keine Verbindung, keine Zugangsdaten gesendet; Bootstrap-Fehler bzw. Abbruch des Laufs der Schema-App mit Exit 2 vor jedem Datenbankzugriff (SPEC-267 Nr. 11 i)) |
| `TRANSPORT_DEVIATION_NOT_AUDITABLE` | [LH-FA-15](lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) | Ein Lauf der Schema-App mit wirksamer TLS-Abweichung auf einer Datenbank ohne die Audit-Tabelle des Grundschemas kann das Ereignis `SECURITY_POLICY_RELAXED` nicht schreiben: `plan`, `rollback`, `approve` und ein `migrate`, der ohne festgeschriebene Transaktion des Skripts mit `n` = 1 endet (SPEC-267 Nr. 11 i) (3)) | Abbruch des Laufs mit Exit 2 vor jedem Schreibzugriff bzw. ohne die Anweisungen des gescheiterten ersten Skripts; die Abweichung steht in `tlsDeviations` des Berichts, ein Befund, der den Lauf beendet hat, daneben; keine stille Lockerung |
| `PSEUDONYMIZATION_CONFIGURATION_INVALID` | [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | `REIDENTIFICATION_GRANT_TTL` außerhalb von 1 Minute bis 24 Stunden (SPEC-247) | Konfiguration abgewiesen, bisherige bleibt wirksam; Bootstrap-Fehler |

## 5. Metriken und Tracing-Felder

| ID | Signal | Attribute | Grenze |
|---|---|---|---|
| `SPEC-014` | `blf.object.command.duration` | service, operation, result | Keine Objektattribute |
| `SPEC-015` | `blf.recalculation.pending` | queue, rule_class | Keine Personenkennungen |
| `SPEC-016` | `iam.connector.operation` | connector_type, outcome | Keine Credentials |

### SPEC-130 — Metrik-Namensräume
Metriknamen des IAM-unabhängigen Kerns tragen das Präfix `blf.`; das Präfix `iam.` ist Metriken der IAM-Module
vorbehalten, darunter die Provisionierung und die Connectoren (SPEC-110).

### SPEC-131 — Trace- und Span-Felder
Je Command und je Worker-Auftrag entsteht ein Span mit den Attributen `correlation_id`, `operation` und `result`. Der
Trace-Kontext (W3C Trace Context) wird über Command, Outbox-Ereignis und Worker-Auftrag weitergegeben, sodass Aufrufe,
Ereignisse und Worker korrelierbar sind ([LH-QA-03](lastenheft.md#lh-qa-03--observability-und-datenschutz)).
Span-Attribute und Span-Ereignisse tragen keine Objektattributwerte, Tokens oder Secrets (SPEC-029).

### SPEC-132 — Telemetrie-Export
Export aus der Anwendung (Monolith oder Service) für Traces, Metriken und Logs ausschließlich via OTLP zum
OpenTelemetry Collector ([LH-RB-03](lastenheft.md#lh-rb-03--telemetrie-über-otlp)); Audit-Ereignisse (SPEC-123) laufen
getrennt davon. Der reine Framework-Kern verlangt keinen laufenden Collector und blockiert keine fachlichen
Transaktionen bei Exportfehlern.

## 6. Externe Verträge

| ID | Vertrag | Beschreibung |
|---|---|---|
| `SPEC-017` | `POST /v1/objects` | Objekt anlegen |
| `SPEC-018` | `PATCH /v1/objects/{id}` | Versionierte Mutation mit `If-Match` |
| `SPEC-019` | `GET /v1/types`, `GET /v1/types/{typeId}` | Lesende Introspection der registrierten Typen: aktive Version, Attribute mit Datentyp, Pflichtkennzeichen, Ergänzungen und `pseudonymization`, Relationen; Berechtigung `schema.read`, Deny-by-default (SPEC-126); es gibt keine schreibende Operation auf Typen und Snapshots (SPEC-253 Nr. 4); die Antwort nennt auch den Zustand des Nachladens (`SchemaReloadStatus`, SPEC-270 Nr. 5) |
| `SPEC-215` | `GET /v1/objects/{id}` | Objekt lesen; Policy nach SPEC-126, Existenzaussagen nach SPEC-126 |
| `SPEC-287` | `GET /v1/objects` | Gleichheitsauswahl von Objekten eines Typs nach dem Wert eines pseudonymisierten Attributs oder eines Attributs mit `@Indexed` oder `@Unique` (SPEC-238 Nr. 3); für jedes andere Attribut `QUERY_ATTRIBUTE_NOT_INDEXED` (SPEC-292): Parameter `typeId`, `attributeId`, `value`, `cursor` und `limit` (SPEC-288); die Antwort nennt je Treffer Kennung und `version`, aufsteigend nach Kennung, und `nextCursor`; Policy, Seitenbildung und Existenzaussagen nach SPEC-238 Nr. 3 c) und SPEC-126 |
| `SPEC-216` | `DELETE /v1/objects/{id}` | Objekt löschen mit `If-Match` (Restrict, `OBJECT_REFERENCED`, SPEC-125) |
| `SPEC-217` | `POST /v1/relations`, `DELETE /v1/relations/{id}` | Relation anlegen bzw. löschen (SPEC-125) |
| `SPEC-218` | `POST /v1/provisioning-orders/{id}/decision` | Manuelle Entscheidung über einen quarantänierten Auftrag: Wiederaufnahme oder Verwerfen (SPEC-119 Nr. 3) |
| `SPEC-219` | `POST /v1/provisioning-orders/resume` | Sammel-Wiederaufnahme der quarantänierten Aufträge eines Ziels (SPEC-119 Nr. 3); Request-Parameter `targetId` (Zielreferenz der Konfiguration, SPEC-093); die Berechtigung wird je Auftrag geprüft: ein Auftrag, für dessen Entscheidung der Principal nicht berechtigt ist, bleibt `QUARANTINED` und wird als `PROVISIONING_DECISION` mit `REJECTED` erfasst, ist der Principal für keinen Auftrag berechtigt, lautet die Antwort `ACCESS_DENIED`; die Antwort nennt je Auftrag nur die Kennung und `RESUMED` bzw. `REJECTED`, keine Daten nicht lesbarer Aufträge |
| `SPEC-228` | `POST /v1/identities/{id}/lifecycle`, `GET /v1/identities/{id}/lifecycle`, `IdentityLifecycleChanged.v1` | Anm. 1 |
| `SPEC-252` | `POST /v1/objects/{id}/reidentification-requests`, `POST /v1/reidentification-requests/{grantId}/decision`, `POST /v1/reidentification-requests/{grantId}/execute`, `GET /v1/pseudonymization-runs/{runId}` | Rückführung und Läufe der Pseudonymisierung (SPEC-239, SPEC-241): Die Anforderung nennt `attributeIds`, `purpose` und `commandId` und liefert `grantId`; die Entscheidung nimmt `APPROVE` oder `REJECT`; `execute` liefert den Klartext genau einmal und ist die einzige Operation, deren Antwort einen Klartext trägt (die Antwort wird nicht geloggt, SPEC-128); `GET` liefert `kind`, `status`, `processed` und `total`. Die Antwort auf `GET /v1/objects/{id}` (SPEC-215) trägt für ein pseudonymisiertes Attribut die Form (`{ "pseudonym": "<form>" }`), nie den Klartext |
| `SPEC-020` | `ObjectChanged.v1` | Outbox-Event; Nachrichtenschlüssel ist die Objektkennung (`aggregateId`); der Relay sichert keine Reihenfolge der Veröffentlichung zu, Empfänger stützen sich auf `aggregateVersion` (SPEC-003) und sind idempotent (SPEC-094) |
| `SPEC-291` | `RelationChanged.v1` | Outbox-Event einer angelegten oder gelöschten Relation (SPEC-125) mit `relationId`, `relationTypeId`, `sourceId`, `targetId`, `version` und `change` (`CREATED` oder `DELETED`), ohne Attributwerte; Nachrichtenschlüssel ist `sourceId`; Zustellung und Idempotenz wie SPEC-020; Quelle der Neuberechnung in der Distributed Runtime ([LH-FA-03.a](#lh-fa-03a--recalculation)) |
| `SPEC-021` | `RecalculateObject.v1` | Interner Command |
| `SPEC-133` | Keycloak Admin REST API | Optionales Provisionierungsziel ([LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-optionales-provisionierungsziel)), angesprochen über den Port `ProvisioningTarget` (SPEC-093); Operationen und Abgleich: SPEC-220; Fehlerklassen: SPEC-135; die unterstützte Version und die Testinstanz führt SPEC-170; die Testinstanz ist per Image-Digest fixiert (SPEC-117) |
| `SPEC-134` | OIDC-Issuer: Discovery und JWKS | Quelle der Verifikationsschlüssel für Access Tokens ([LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung)); Issuer und Endpunkte sind fest konfiguriert, der Abruf ist der Datenfluss DF-17 über TB-10 (SPEC-091, SPEC-112) |

Anm. 1: Lebenszyklus der Identität (SPEC-224): `POST` führt einen Übergang `DEACTIVATE`, `CHANGE_REASON`,
`SET_RETURN_DATE` oder `REACTIVATE` aus (Anfrage: `transition`, `commandId`, bei `DEACTIVATE` und `CHANGE_REASON`
`reason`, bei `DEACTIVATE` und `SET_RETURN_DATE` optional `returnDate`; die erwartete Version steht in `If-Match`);
`GET` liefert `state`, `reason?`, `returnDate?`, `since`, `deletionDueAt?` und `version`, wobei `reason` und
`returnDate` geschützte Attribute sind (SPEC-126, SPEC-227 Nr. 2). `RETURN_DUE` und `DELETE_DUE` sind keine Operation
der Schnittstelle (SPEC-226 Nr. 3); eine Anfrage mit `transition = RETURN_DUE` oder `DELETE_DUE`, auch für eine
Identität in `ACTIVE`, wird mit `LIFECYCLE_TRANSITION_INVALID` abgelehnt (SPEC-224 Nr. 3). Das Outbox-Ereignis
`IdentityLifecycleChanged.v1` trägt nur `identityId` und `version`, Nachrichtenschlüssel ist die Identität (SPEC-020),
die Empfänger sind idempotent (SPEC-094)

### SPEC-033 — Embedded Driving Port
`BusinessLogicRuntime` wird als lokale JVM-API bereitgestellt. REST/gRPC und Messaging sind optionale Driving Adapter
und keine Voraussetzung für `evaluate` oder `validate`.

### SPEC-034 — Distributed Driving Port
Externe Commands werden über versionierte Driving Adapter in dieselben Application-Use-Cases übersetzt. Ein fachlicher
Objektzustand besitzt genau einen autoritativen Writer; andere Services dürfen ihn nicht direkt ändern.

### SPEC-035 — Geschäftslogik-Verbot in Adaptern
Driven Adapter implementieren technische Effekte und Mapping, keine kundenspezifischen fachlichen Entscheidungen.
Architekturprüfungen prüfen Imports und verbotene Abhängigkeiten; fachliche Code-Reviews ergänzen die nicht vollständig
automatisierbare Kontrolle.

Bezug: [LH-QA-11](lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz); die Prüfung ist `ARCH-NEG-07` (SPEC-082)
und die Regel `HEX-06` (SPEC-279).

### SPEC-186 — Geschlossene Mengen der Regelsprache und der Prozessdefinition
Die Mengen sind geschlossen (SPEC-121 Nr. 1): Was hier nicht steht, wird beim Veröffentlichen abgewiesen
(`RULE_PACKAGE_REJECTED` bzw. `PROCESS_DEFINITION_INVALID`, SPEC-120). Eine Erweiterung ist eine Änderung dieser
Spezifikation und braucht einen Security-Impact-Record (SPEC-040).
1. **Step-Typen** einer Prozessdefinition (SPEC-005): `EVALUATE_RULE` (ein veröffentlichtes Regelpaket auswerten),
   `BRANCH` (nach dem Ergebnis einer Regelauswertung verzweigen), `APPLY_COMMAND` (einen Command an einen Use Case des
   Driving-Ports richten; die Policy-Prüfung nach SPEC-126 gilt), `EMIT_EVENT` (ein Domain Event über die Outbox
   erzeugen, SPEC-026), `WAIT_FOR_EVENT` (auf ein Domain Event mit passender Korrelations-ID warten, mit Timeout nach
   SPEC-005), `WAIT_FOR_TIMER` (eine feste Dauer warten) und `INVOKE_ACTIVITY` (eine idempotente Activity aus der
   registrierten Menge mit stabiler Command-ID aufrufen; eine Activity enthält keine kundenspezifische
   Entscheidungslogik, `ARCH-NEG-07`).
2. **Ausdrucksfunktionen:** reine, deterministische Funktionen ohne I/O, ohne aktuelle Uhrzeit und ohne Zufall. Jede
   Funktion unterliegt `maxValueBytes` für den Wert, den sie erzeugt (SPEC-043). Text: `concat`, `lower`, `upper`,
   `trim`, `substring`, `length`, `contains`, `startsWith`, `endsWith`, `replaceLiteral` (Ersetzen einer Zeichenfolge,
   kein regulärer Ausdruck). Zahl: `abs`, `min`, `max`, `round`, `floor`, `ceil`. Sammlung: `size`, `isEmpty`,
   `containsItem`, `distinct`. Datum: `dateAdd`, `dateDiff` auf übergebenen Werten. Typ und Null: `coalesce`, `isNull`,
   `toText`, `toNumber`.
3. **Regeloperatoren:** logisch `and`, `or`, `not`; Vergleich `eq`, `ne`, `lt`, `le`, `gt`, `ge`; Zugehörigkeit `in`;
   arithmetisch `add`, `sub`, `mul`, `div` (eine Division durch null ist ein Auswertungsfehler `EVALUATION_ERROR` ohne
   Mutation); Bedingung `if`; Attributzugriff `attr` und Existenz `exists`. `attr` liest ein Attribut des
   ausgewerteten Objekts oder, über einen Pfad aus Relationen des Snapshots (`relationDefinitions`, SPEC-002, SPEC-253
   Nr. 2), ein Attribut eines verbundenen Objekts; ein Schritt über eine Relation mit `max` größer 1 liefert eine
   Sammlung (Nr. 2). Der Pfad hat im Ausdruck eine feste Länge: Jeder Relationsschritt zählt als eine Ebene gegen
   `maxDepth`, jedes gelesene Objekt gegen `maxInputBytes` und jeder gelesene Wert als ein Schritt gegen `maxSteps`
   (SPEC-043); ein Pfad über eine nicht deklarierte Relation wird beim Veröffentlichen abgewiesen. Der Pfad liest nur;
   eine Operation auf ein verbundenes Objekt gibt es nicht (Nr. 4).
4. **Operationen eines Regelpakets** (Wirkungen einer Regel, `DecisionTrace.effects`, SPEC-029):
   `SET_CALCULATED_ATTRIBUTE` (Wert eines berechneten Attributs, zurückgeschrieben als versionierter Command, SPEC-004),
   `REJECT` (eine Validierung mit einem Fehlercode ablehnen), `DECIDE` (eine Entscheidung mit Erklärung liefern) und
   `REQUEST_ACTION` (eine Folgeaktion benennen, die ein Prozess-Step ausführt; die Regel führt sie nicht aus). Schreiben
   fremder Objekte, Löschen, Netzwerk, Dateien, Reflection und Kundencode sind keine Operationen (SPEC-119 Nr. 4).
5. **Pseudonymisierte Attribute:** Ein Attribut mit `pseudonymization` ungleich `NONE` ist in Ausdrücken nur als
   `exists`, `isNull` und als `eq` bzw. `ne` mit einem Wert desselben Attributs zulässig (SPEC-238 Nr. 1); die
   Positivlisten der Nr. 2 und Nr. 3 werden dadurch nicht erweitert, sondern für diese Attribute eingeschränkt.

### SPEC-187 — Referenzbestückung der Referenzanwendung und der Betriebsadapter
Die Referenzanwendung und die Betriebsadapter-Artefakte (SPEC-121 Nr. 3) nutzen die folgenden Produkte. Der
Framework-Kern und die IAM-Domänenmodule kennen keines davon (SPEC-061, SPEC-076, `ARCH-NEG-01`); jedes Produkt steht
hinter einem Port und ist als Adapter austauschbar.
1. **Web-Framework:** Ktor, für den REST-Driving-Adapter (SPEC-129) von `open-iam-server` und für die Referenzanwendung.
   Der REST-Vertrag (SPEC-017 bis SPEC-019, SPEC-129) hängt nicht am Framework; ein anderes Web-Framework ist möglich,
   etwa Spring Boot über den optionalen Starter (`blf-spring-boot-starter`, SPEC-107).
2. **Persistenz:** PostgreSQL, über den Persistenzadapter `blf-persistence-jdbc` (SPEC-107) in der Referenzanwendung und
   in den Betriebsadaptern und als Testdatenbank der E2E (SPEC-086). Die Embedded Runtime bindet die Persistenz der
   Anwendung über die `UnitOfWork` ein (SPEC-026) und ist nicht auf PostgreSQL festgelegt; ein anderes Produkt gilt,
   sobald es die Port-Contract-Fixtures (SPEC-078) besteht. Eine Installation hat genau eine transaktionale Datenhaltung
   für Objekt-, Auftrags-, Outbox- und Audit-Speicher; Services der Distributed Runtime teilen sie, und nur so bleibt
   der Audit-Append in der Transaktion der Mutation (SPEC-122, SPEC-222 Nr. 1).
3. **Messaging:** Apache Kafka, für den Outbox-Relay und die Zustellung der Ereignisse in der Distributed Runtime
   (`blf-messaging-kafka`, SPEC-026, SPEC-094); Nachrichtenschlüssel ist die Objektkennung, eine Reihenfolgezusage
   entsteht daraus nicht (SPEC-020); Service-Authentisierung am Broker per mTLS oder gleichwertig mit ACLs (`THR-008`,
   SPEC-113). Die Embedded Runtime verwendet die persistente lokale Queue und keinen Broker (SPEC-026).
4. **Workflow-Engine:** Temporal, ausschließlich im optionalen Betriebsadapter-Artefakt `blf-runtime-distributed` als
   Driven Adapter hinter dem Prozess-Port für die Ausführung von Prozessinstanzen. Status, Idempotenz und Fortsetzung
   der Instanz bleiben nach SPEC-124 maßgeblich; der Zustand der Engine ersetzt sie nicht. Die Embedded Runtime führt
   Prozesse mit der eigenen Auftragsverarbeitung aus (persistente Aufträge im selben Commit, SPEC-026); der Prozesskern
   `blf-process` enthält keine konkrete Workflow-Engine (SPEC-107).
5. **Testinstanzen und Versionen:** Die Produkte laufen in den Tests als Container, die Image-Referenz ist per Digest in
   der Harness-Konfiguration gepinnt (SPEC-155 Nr. 3). Unterstützt ist je Produkt genau eine Hauptversion: die jüngste,
   für die der Hersteller Sicherheitskorrekturen bereitstellt (Quelle im Bericht), zum Zeitpunkt der Aufnahme in die
   Harness-Konfiguration; eine Änderung von Hauptversion oder Digest ist eine reviewte Änderung der
   Harness-Konfiguration und braucht eigene E2E-Läufe.
6. **Schema-Werkzeugkette:** Generator, Runner, Treiber und Basis-Image der Schema-App der Referenzanwendung stehen in
   SPEC-282; das Framework legt sie nicht fest, nur den Vertrag des Generators und den Port des Runners (SPEC-257 Nr. 1,
   SPEC-281, SPEC-295). Die Betriebsadapter-Artefakte legen weder Generator noch Runner fest; die Schema-App einer
   Installation mit Betriebsadapter bestückt der Betreiber wie bei jeder Anwendung.
7. **Status der Referenzanwendung:** Sie ist vom Projekt gelieferte Nachweisanwendung ohne BOM-Eintrag und ohne
   Kompatibilitätszusage und liegt im Geltungsbereich der Lizenz- und Supply-Chain-Prüfung des Release (SPEC-283 Nr. 1).

### SPEC-282 — Referenzbestückung der Schema-Werkzeugkette
Dieser Abschnitt gilt nur für die Referenzanwendung, die Beispielimplementierung des Projekts (SPEC-187, SPEC-283); das
Framework setzt weder d-migrate noch Flyway voraus. Er gilt nicht für die Betriebsadapter-Artefakte und die übrigen
veröffentlichten Artefakte des Frameworks: Sie legen weder Generator noch Runner fest, und ihre Schema-App bestückt der
Betreiber wie bei jeder Anwendung. Die Referenzbestückung wählt die Werkzeuge hinter den Festlegungen zu Form, Port,
Vertrag und Betriebsregel (SPEC-257, SPEC-269, SPEC-271, SPEC-272, SPEC-278, SPEC-281, SPEC-295); der Framework-Kern,
`blf-schema-app` und die IAM-Module kennen keine Wahl daraus, und eine andere Bestückung wählt eigene Werkzeuge, die
dieselbe Form, denselben Port und denselben Vertrag erfüllen. Die Wahl ist ein Default der Referenz und eine Festlegung
nur für sie; ein Wechsel eines Werkzeugs ändert diesen Abschnitt und nichts an Form, Port, Vertrag, Prüfungen,
Berichtsfeldern und Betriebsregel. Für die Pins gilt SPEC-272 Nr. 3.

| ID | Name | Wert | Bedeutung |
|---|---|---|---|
| `SPEC-261` | `REF_SCHEMA_GENERATOR_IMAGE` | `ghcr.io/pt9912/d-migrate:1.13.0@sha256:ea0b0cba63da45c236c2ca34cbac9d4e3b55bfe659171b6bbf65ca518926db3d` | Anm. 1 |
| `SPEC-274` | `REF_SCHEMA_RUNNER_ARTIFACTS` | Anm. 2 | Anm. 3 |
| `SPEC-275` | `REF_SCHEMA_APP_BASE_IMAGE` | `docker.io/library/eclipse-temurin:21-jre@sha256:d77e090ae1f6970c047b443c6f0a6c1358b0426d44432bb5a7753408cd43de0d` | Basis-Image des Images der Schema-App der Referenzbestückung (SPEC-272 Nr. 2), JRE 21 für Flyway und die Schema-App; der Digest der Manifest-Liste wurde am 2026-11-22 bei der Registry von Docker Hub abgefragt und steht in der Harness-Konfiguration; weicht der aufgelöste Digest ab, bricht der Bau mit Exit 2 ab |

Anm. 1: d-migrate als Container-Image für die Erzeugung der Skripte (Stufe 2, SPEC-257 Nr. 2) im Build der
Referenzbestückung; es liegt in keinem ausgelieferten Image. Bei eigener Persistenz und für `make schema-verify` des
Betreibers wird dasselbe Image per Digest aufgerufen (SPEC-257 Nr. 1, SPEC-256 Nr. 8). Version 1.13.0 (Veröffentlichung
am 2026-11-24 laut README des Werkzeugs), das Image der JVM, nicht die Variante `-native`; der Digest der Manifest-Liste
wurde am 2026-11-24 bei der Registry `ghcr.io` abgefragt und steht in der Harness-Konfiguration; weicht der aufgelöste
Digest ab, bricht der Lauf mit Exit 2 ab; eine Änderung von Version oder Digest ist eine reviewte Änderung der
Harness-Konfiguration und braucht eigene E2E-Läufe (SPEC-187 Nr. 5)

Anm. 2: Flyway Open Source Edition `13.13.0` (Maven Central, Gruppe `org.flywaydb`, veröffentlicht am 2026-11-19):
`flyway-core-13.13.0.jar` mit SHA-256 `2b86eac1b6b5aeb7bc1f39aa487c5aea1d24b3b433875c3cea95b1d6bc4f9681`;
`flyway-database-postgresql-13.13.0.jar` mit SHA-256 `4eecce17133eb64f960014ee1c6606182730eba7836ce0c46342a348be32661c`;
`flyway-database-cockroachdb-13.13.0.jar` (laut POM Abhängigkeit des PostgreSQL-Moduls) mit SHA-256
`a4edcb3217c580e83e479e0d85df979399037a6357b387ad4c97347fdc4a3381`; PostgreSQL-JDBC-Treiber
`org.postgresql:postgresql:42.7.14` (veröffentlicht am 2026-10-07) mit SHA-256
`73914527305a40cce504b0d3d90b23caf565136912d607ae8ae7c5895512332c`

Anm. 3: Laufzeitartefakte im Image der Schema-App der Referenzbestückung (SPEC-272 Nr. 2); Maven Central führt zu diesen
Dateien nur `.sha1`, `.md5` und `.asc`, deshalb wurden die SHA-256 am 2026-11-22 aus den bezogenen Dateien berechnet
(die SHA-1 stimmten mit denen von Maven Central überein); sie stehen in der Harness-Konfiguration des Repositorys und
werden beim Bezug geprüft: Weicht ein SHA-256 ab, bricht der Bau mit Exit 2 ab. Die übrigen transitiven Abhängigkeiten
dieser Artefakte stehen mit Version und SHA-256 in der Verifikationsdatei des Builds (SPEC-272 Nr. 3) und in der SBOM
(SPEC-067). Flyway verlangt laut Dokumentation Java 17 oder neuer, ab Flyway 14 Java 21. Eine Änderung ist eine
reviewte Änderung der Harness-Konfiguration mit eigenen E2E-Läufen (SPEC-187 Nr. 5)

1. **Runner:** Flyway Open Source Edition (Apache-2.0) als Bibliothek im Prozess der Schema-App, mit den Artefakten in
   `REF_SCHEMA_RUNNER_ARTIFACTS` (`flyway-core`, `flyway-database-postgresql` und dessen Abhängigkeit
   `flyway-database-cockroachdb`).
   - a) Abbildung auf den Port (SPEC-281 Nr. 1): `history` auf `info`, `validate` auf `validate`, `migrate` auf
     `migrate` mit der Einstellung `target`, jeweils über die Java-API (`Flyway.configure()`). Vor `migrate` prüft der
     Adapter selbst, dass die Nummern des Skriptsatzes lückenlos sind und kein Skript mit kleinerem `n` als das letzte
     angewendete aussteht (`RUNNER-02`); er stützt diese Prüfung nicht auf Flyway.
   - b) Einstellungen: Die Skripte liest Flyway aus dem Dateisystem des Images (`locations`), `cleanDisabled` bleibt
     `true`, `outOfOrder` bleibt `false`, `validateOnMigrate` bleibt `true` (Voreinstellungen laut
     Flyway-Dokumentation), und `placeholderReplacement` steht ausdrücklich auf `false`. Dass die Skripte unverändert
     angewendet werden, auch mit Platzhalter-Syntax, belegt der Vertragsfall `RUNNER-01` gegen diese Bestückung
     (SPEC-281 Nr. 3).
   - c) Die Prüfsummen von Flyway sind laut Dokumentation CRC32.
   - d) Nach der Flyway-Dokumentation wird jedes Skript in einer Transaktion ausgeführt und ein fehlgeschlagenes
     zurückgerollt, wenn die Datenbank DDL in einer Transaktion unterstützt. d-migrate erzeugt für PostgreSQL ohne
     `--pg-concurrent-indexes` nur Anweisungen, die in einer Transaktion laufen (Nr. 2 f)); dass ein fehlgeschlagenes
     Skript keinen Teilzustand hinterlässt, belegt der Vertragsfall `RUNNER-04` gegen diese Bestückung.
   - e) Flyway kennt in der Open Source Edition keinen Befehl `undo`; die Flyway-Dokumentation führt ihn als Funktion
     von Flyway Teams.
2. **Generator:** d-migrate 1.13.0 (MIT-Lizenz) als Container-Image per Digest in `REF_SCHEMA_GENERATOR_IMAGE`, hinter
   dem Vertrag des Skriptgenerators (SPEC-295) mit einem Adapter der Bestückung, der die Operationen des Vertrags auf
   Aufrufe von d-migrate und dessen Exit-Codes und Berichte auf das Ergebnis des Vertrags abbildet; weicht der
   aufgelöste Digest ab, bricht der Lauf mit Exit 2 ab (SPEC-257 Nr. 1). Die Treiberabhängigkeit des Images der
   Schema-App ist der PostgreSQL-JDBC-Treiber (`REF_SCHEMA_RUNNER_ARTIFACTS`), die Basis das Image in
   `REF_SCHEMA_APP_BASE_IMAGE`. Aussagen über d-migrate stützen sich auf dessen README, das Anwenderhandbuch (AH), die
   CLI-Spezifikation (CLI), die Regeln der DDL-Erzeugung (DDL) und den Quelltext im Tag `v1.13.0`; was sie nicht
   belegen, belegen die Vertragsfälle gegen diese Bestückung (SPEC-295 Nr. 5).
   - a) Abbildung auf den Vertrag (SPEC-295 Nr. 2): `info` liefert den Namen `d-migrate` und die Version des Pins; die
     Dialektkennung von d-migrate für `PERSISTENCE_DIALECT` (SPEC-260) ist `postgresql`. `initial` ist das Kommando
     `schema generate` mit den Optionen `--source schema.yaml`, `--target postgresql`, `--output schema/V1__<d>.sql`,
     `--report schema/reports/V1__<d>.report.yaml` und `--deterministic` (AH 3.2 und Anhang A.4). `diff` ist das
     Kommando `schema migrate` Datei gegen Datei mit den Optionen `--source schema.yaml`,
     `--target file:<Datei des Ausgangsstands>`, `--dialect postgresql`, `--output …`, `--report …` und
     `--report-format yaml` (AH 3.5; CLI, Flag-Tabelle von `schema migrate`), mit `allowDestructive` zusätzlich
     `--allow-destructive`. Die Option `--deterministic` kennt `schema migrate` nicht, nur `schema generate`; dass zwei
     Erzeugungen byte-gleiche Skripte und Berichte ergeben (`GEN-01`), belegt der Vertragsfall gegen diese Bestückung,
     und `make schema-check` prüft es (SPEC-266 Anm. 1). Das Rücknahme-Skript (`withRollback`) erzeugt ein eigener
     Aufruf mit `--generate-rollback --rollback-output …`; blockiert d-migrate den Down (Exit 8, `downBlocked`), liefert
     der Adapter kein Rücknahme-Skript, und das Up-Skript gilt unverändert. `make schema-check` prüft die Schemadatei
     mit `schema validate` (Exit 0). Bei eigener Persistenz (SPEC-256 Nr. 8) wird das Image mit
     `--user "$(id -u):$(id -g)"` aufgerufen (AH 2.1); für Liquibase erzeugt d-migrate den vollständigen Anfangsstand
     mit `export liquibase`, keinen Diff (AH 3.11).
   - b) Ergebnis (SPEC-295 Nr. 2): Exit `0` ist `PASS`; `3` (Validierungsfehler der Schemadatei) und `8` (blockiert
     durch Risiko, Dialekt, Abweichung oder ein ausgelassenes Objekt, etwa `skipped_objects` bei `schema generate`, CLI
     §2.1, oder eine destruktive Operation ohne `--allow-destructive`) sind `BLOCKED` mit den Diagnosen des Berichts von
     d-migrate als Grund; `1`, `2`, `4`, `5`, `6`, `7`, `130` und jeder andere Code sind `ERROR` (AH Anhang B, CLI §2).
     `schema compare` meldet mit Exit `0` gleich und mit Exit `1` Abweichungen.
   - c) Bericht (SPEC-295 Nr. 3): Die Datei des Berichts ist der Bericht von d-migrate. `operationsTotal`,
     `destructiveCount` und `planFullyRollbackable` stammen aus `summary` des Plans von `schema migrate` (AH 3.5);
     `planFullyRollbackable` heißt dort, dass die Anweisungen des Skripts transaktional laufen (AH 3.5). Für den
     Anfangsstand ist `operationsTotal` der Wert `summary.statements` des Berichts von `schema generate`,
     `destructiveCount` 0 und `planFullyRollbackable` `true` (f)). `irreversible` meldet d-migrate nicht; der Adapter
     bestimmt es aus den Dateien des Ausgangs- und des Zielstands (SPEC-256 Nr. 11): je Spalte, deren `max_length` das
     Skript vergrößert oder entfernt, einen Eintrag mit `reason` `TEXT_LENGTH_WIDENED`, `table`, `column` und den
     Angaben `maxLengthBefore` und `maxLengthAfter` (fehlt bei entfernter Länge), und je Spalte eines `decimal`, deren
     `precision` oder `scale` das Skript erweitert, einen Eintrag mit `reason` `DECIMAL_WIDENED`, `table`, `column` und
     den Angaben `precisionBefore`, `scaleBefore`, `precisionAfter` und `scaleAfter`. Grund: Die Rücknahme verengte die
     Länge bzw. `precision` oder `scale`, und die blockiert d-migrate nach d) (`GEN-08`); für das Vorwärtsskript meldet
     d-migrate dabei `planFullyRollbackable` `true` und erzeugt ein Rücknahme-Skript.
   - d) Grenzen: Ohne Overlay erzeugt d-migrate 1.13.0 die Typänderung einer Spalte nur für `text` ohne Verengung
     (größere oder entfallene `max_length`), für die Erweiterung ganzzahliger Typen und für die Erweiterung eines
     `decimal` (`scale` nicht kleiner und `precision − scale` nicht kleiner, wie in SPEC-255 Nr. 3; als
     `ALTER COLUMN … TYPE DECIMAL(p',s')` ohne `USING`; DDL §3.6, Absatz „PostgreSQL: Typwechsel ohne `USING`“); jede
     Verengung, jede andere Änderung von `precision` oder `scale` eines `decimal` und jede kleinere oder neue
     `max_length` endet mit Exit 8 (`PG_USING_OVERLAY_MISSING`; Quelltext `PostgresDiffSqlBuilders.kt`, Funktion
     `isSafeImplicitCast`, Zeilen 224 bis 244), also mit `BLOCKED` und in Stufe 2 mit `FAIL` und
     `SCHEMA_GENERATION_BLOCKED` (SPEC-257 Nr. 4); das gilt auch für eine Rücknahme, die eine Textlänge oder
     `precision` oder `scale` eines `decimal` verengt (SPEC-257 Nr. 7 b)). Fehlen `precision` und `scale` eines
     `decimal`, meldet d-migrate `E010` (CLI). Den Wechsel der Pseudonymisierung eines Attributs (SPEC-241 Nr. 1), der
     die Spalte unverändert lässt oder die `max_length` eines `@Size(max)` des vorigen Stands entfernt (SPEC-254),
     erzeugt d-migrate ohne Overlay. Eine Tabelle ohne Primärschlüssel meldet d-migrate nur als Warnung `E008` und
     weist sie nicht ab (Quelltext `SchemaStructureValidationRules.kt`); den Primärschlüssel hält die Ableitung
     (SPEC-256 Nr. 2).
     Explizite Namen übernimmt d-migrate unverändert und prüft ihre Länge nicht; den Namen eines Fremdschlüssels vergibt
     es als `fk_<Tabelle>_<Spalte>` (höchstens 57 Byte mit SPEC-262). Für PostgreSQL setzt d-migrate jeden Bezeichner in
     Anführungszeichen und rendert ihn unqualifiziert (DDL §2.4); der Präfix `dmg_` ist den Support-Objekten von
     d-migrate vorbehalten (`E124`, CLI), und kein Name der Schemadatei trägt ihn (SPEC-256 Nr. 5). Einen CHECK legt
     d-migrate ohne `NOT VALID` an und meldet im Bericht `planRequiresExclusiveAccess` (SPEC-256 Nr. 11 d)).
   - e) Werteliste (`GEN-04`): Führt das Soll die Spalte als Textspalte mit eigenem CHECK, löst der Plan bei geändertem
     Wertevorrat den alten unter seinem Namen und legt den neuen unter seinem Namen an (`DROP CONSTRAINT` +
     `ADD CONSTRAINT`), ebenso für einen CHECK, der hinzukommt oder entfällt; gleicher Wertevorrat in anderer
     Schreibweise ist keine Änderung (DDL §3.6, Abschnitt „Wertevorrat einer Spalte: Spaltenänderung oder Constraint“;
     Quelltext `EnumCheckFolding.kt`). Den Rollback einer solchen Werteliste blockiert d-migrate auch Datei gegen Datei
     nicht (AH 3.14, Hinweis „Werteliste als eigener, benannter `CHECK` an einer Textspalte“). Die Schemadatei verwendet
     `type: enum` nicht: Daraus erzeugt d-migrate einen unbenannten CHECK, dessen Namen PostgreSQL vergibt (DDL,
     Abschnitt „Wertevorrat-CHECK einer Inline-Enum (PostgreSQL)“), und eine Datei kennt den Katalognamen des alten
     CHECK nicht; eine geänderte Werteliste endet deshalb Datei gegen Datei mit Exit 8 und
     `POSTGRES_ENUM_CHECK_NAME_UNKNOWN` (Quelltext `PostgresEnumCheckUpName.kt`, Zeilen 24 bis 56, aufgerufen in
     `PostgresDiffTableOps.kt`, Zeile 215; AH 3.14, Hinweis „Werteliste einer Enum-Spalte ändern, Datei gegen Datei
     (PostgreSQL): Exit 8“), also mit `BLOCKED`; nur gegen die Datenbank löst d-migrate den alten CHECK unter seinem
     Katalognamen. Beim benannten CHECK `ck_<spalte>` steht der Name in der Datei. Einen ungequoteten Wert eines
     Textfelds, den YAML 1.1 als Wahrheitswert, Zahl oder leer liest (`OFF`, `010`, `~`), weist d-migrate beim Lesen
     mit Exit 7 ab (AH 3.1; Schemareferenz von d-migrate, Abschnitt „Textwerte in YAML“); die Schemadatei führt keinen
     solchen Wert: Keiner ihrer Namen und festen Werte wird so gelesen, `schema_format` und `version` stehen in
     Anführungszeichen (SPEC-256 Nr. 1), und die Werte eines `ENUM` stehen als Teil der Zeichenkette des CHECK
     (SPEC-256 Nr. 11 a)). Einen benannten Typ (`custom_types` mit `ref_type`) verwendet sie nicht, weil
     d-migrate jede Änderung seiner Werte mit Exit 8 blockiert (`AlterCustomType`, `PostgresDiffDdlGenerator.kt`).
   - f) Transaktion (`GEN-07`): d-migrate erzeugt für PostgreSQL ohne `--pg-concurrent-indexes` nur Anweisungen, die in
     einer Transaktion laufen (DDL; Quelltext `PostgresDiffRenderContext.kt`), und der Adapter setzt die Option nie; die
     Skripte enthalten weder `BEGIN` noch `COMMIT`.
   - g) `compare` (SPEC-295 Nr. 2): `make schema-verify` ruft das Image per Digest in einem eigenen Container gegen die
     Datenbank der Installation auf, mit `schema compare --source file:<Datei des aktiven Stands> --target db:<alias>`;
     die Verbindung nennt `.d-migrate.yaml` mit `credentialRef` (`env:` oder `file:`), nie ein Klartextpasswort (AH
     4.4). Verglichen werden Tabellen, Spalten mit Typ und Nullbarkeit, Schlüssel, Indizes und CHECKs, also auch die
     Typen, die die Strukturprüfung der Schema-App (SPEC-257 Nr. 4 (d)) nicht vergleicht.
     - (a) Rolle: Die Rolle nach SPEC-257 Nr. 2 a) hat für diese Bestückung `CONNECT` auf die Datenbank, `USAGE` auf das
       Schema und `REFERENCES` auf jede Tabelle der Schemadatei, ohne weiteres Recht: kein `SELECT` und kein
       Schreibrecht auf eine Tabelle, kein `CREATE` auf einem Schema und keine Mitgliedschaft in einer anderen Rolle.
       Grund: Der PostgreSQL-Leser von d-migrate 1.13.0 liest Tabellen und Spalten aus `information_schema` (`tables`
       und `columns`; Quelltext `PostgresTableMetadataQueries.kt`, Zeilen 12 bis 16 und 49 bis 83), Primär-, Fremd- und
       eindeutige Schlüssel sowie CHECKs aus `pg_constraint` (ebenda, Zeilen 175 bis 184, 191 bis 206, 224 bis 238 und
       247 bis 264) und Indizes aus `pg_index` (ebenda, Zeilen 277 bis 317), je Tabelle in dieser Folge
       (`PostgresSchemaStructureReaders.kt`, Zeilen 15 und 48 bis 53), und keine Zeile einer Tabelle. `pg_catalog` ist
       für jede Rolle lesbar; `information_schema` zeigt eine Tabelle und ihre Spalten nur mit einem Recht an ihr
       (PostgreSQL-Dokumentation „tables“ und „columns“, abgerufen am 2026-11-23). `REFERENCES` leistet das, ohne Daten
       lesbar oder änderbar zu machen; ohne `CREATE` legt die Rolle damit auch keinen Fremdschlüssel an. Die Rechte, die
       jede Rolle über `PUBLIC` erbt (auf der Datenbank etwa `TEMPORARY`, PostgreSQL-Dokumentation „Privileges“,
       abgerufen am 2026-11-23), bleiben bestehen; sie geben kein Recht an einer Tabelle der Schemadatei, und zwischen
       einer temporären und einer dauerhaften Tabelle gibt es keinen Fremdschlüssel (PostgreSQL-Dokumentation „CREATE
       TABLE“, `REFERENCES`).
     - (b) CHECKs: Den CHECK liest d-migrate aus `pg_constraint` über `conrelid` mit `contype = 'c'`, den Ausdruck mit
       `pg_get_expr(conbin, conrelid)` (Quelltext `PostgresTableMetadataQueries.kt`, Zeilen 247 bis 264); die Rolle
       nach (a) sieht damit jeden CHECK der Tabellen der Schemadatei. `schema compare` von d-migrate 1.13.0 wertet zwei
       CHECKs gleichen Namens als gleich, wenn beide für dieselbe Textspalte denselben Wertevorrat aufzählen: als
       `IN`-Liste, als `= ANY (ARRAY[…])`, in der einelementigen `=`-Form oder als OR-Kette, in jeder Reihenfolge, und
       wenn jeder Cast in beiden Ausdrücken auf `text` oder `character varying` ohne Länge geht (Quelltext
       `RawTextFolding.kt`, Zeilen 60 bis 66; `ConstraintDiffContract.kt`, Funktion `sameValueList`, Zeilen 70 bis 81;
       `SchemaCompareSemantics.kt`, Zeile 57; AH 3.4; CLI, Abschnitt `schema compare`). Den CHECK `ck_<spalte>` einer
       `ENUM`-Spalte gibt PostgreSQL als `(<spalte> = ANY (ARRAY['<wert>'::text, …]))` zurück, die Datei des Stands
       führt `<spalte> IN ('<wert>', …)` (SPEC-256 Nr. 11 a)); `schema compare` meldet ihn deshalb nicht als
       Abweichung.
       `make schema-verify` endet bei passender Struktur mit `PASS` (Exit `0`), auch für einen Stand mit `ENUM`-Spalte;
       ein anderer Wertevorrat, ein fehlender und ein zusätzlicher CHECK sind eine Abweichung (Exit `1`,
       `SCHEMA_VERSION_MISMATCH`, SPEC-257 Nr. 4).
3. **Pins:** Die Tabelle oben führt Version und Hash bzw. Digest jedes Werkzeugs; die Kennungen SPEC-261, SPEC-274 und
   SPEC-275 gelten nur hier, und ihre Namen tragen das Präfix `REF_`, weil sie Defaults der Referenz sind.
4. **Vertrauensgrenze der Bestückung:**
   - (a) d-migrate: Das Release `v1.13.0` trägt keine Signatur: keine Signaturdatei unter den Assets, keine
     Attestierung bei GitHub und keine cosign-Tags am Digest in `REF_SCHEMA_GENERATOR_IMAGE`; die `.sha256`-Dateien
     des Releases liegen unsigniert im selben Kanal wie die Artefakte. Der Index des Images führt neben dem Manifest
     für `linux/amd64` ein `attestation-manifest` von BuildKit mit einer unsignierten SLSA-Provenienz (in-toto,
     Prädikat `https://slsa.dev/provenance/v1`); sie ist keine Signatur und kein Nachweis gegen ein beim Erstbezug
     kompromittiertes Image. Der Digest im Repository sichert gegen den Austausch des Images nach dem Pinnen, nicht
     gegen ein beim Erstbezug bereits kompromittiertes Image (SPEC-272 Nr. 4).
   - (b) Flyway und Treiber: Maven Central stellt zu den Artefakten Signaturdateien (`.asc`) bereit; der Bezug prüft
     sie nicht, maßgeblich sind die SHA-256 der Pin-Konfiguration. Die SHA-256 in `REF_SCHEMA_RUNNER_ARTIFACTS` wurden
     aus dem Bezug berechnet, nicht aus einem unabhängigen Kanal.
   - (c) Beides ist ein dokumentiertes Restrisiko (THR-031, SPEC-113).
5. **Lizenz:** Flyway Open Source Edition steht nach dem POM (`flyway-parent`) und der Datei `README.txt` des
   Repositorys unter der Apache License 2.0, der PostgreSQL-JDBC-Treiber nach seinem POM unter BSD-2-Clause; beide
   stehen in `LICENSE_POLICY` (SPEC-196). Die Flyway-Dokumentation (Java API) nennt daneben die Redgate Edition
   (Community, Teams, Enterprise; Maven-Gruppe `com.redgate.flyway`), für deren Bezug die Redgate EULA gilt; sie wird
   nicht verwendet. d-migrate führt in jeder Form seines Releases (Container-Image, Fat-JAR, Native Binary) den
   Oracle-JDBC-Treiber `ojdbc11` 23.26.3.0.0 unter den Oracle Free Use Terms and Conditions; die Datei
   `THIRD-PARTY-NOTICES.md` des Releases (SHA-256 `ea4590a9cc3874608d4c38013bc69aecbda16d7dc54eb1bf85681704edf876c7`)
   nennt sie. Das Image der Schema-App enthält d-migrate nicht und verbreitet den Treiber damit nicht weiter. d-migrate
   ist ein Werkzeug, das der Build nur aufruft: Nach dem Geltungsbereich von `LICENSE_POLICY` (SPEC-196, SPEC-070) zählt
   seine eigene Lizenz (MIT), nicht die Lizenz seiner Bestandteile; die Integrität sichert der Digest in
   `REF_SCHEMA_GENERATOR_IMAGE`.
6. **Änderung:** Eine Änderung von Version, SHA-256 oder Digest ist eine reviewte Änderung der Harness-Konfiguration und
   braucht eigene E2E-Läufe (SPEC-187 Nr. 5). Der Austausch eines Werkzeugs der Bestückung gegen ein anderes, das
   SPEC-281 bzw. SPEC-295 besteht, ändert nur diesen Abschnitt; `SCHEMA-E2E-025` und `SCHEMA-E2E-032` (SPEC-258) belegen
   das mit dem Test-Runner und dem Test-Generator.

### SPEC-267 — TLS-Profil der Transportabsicherung
Technische Ausführung von SPEC-184: Das Profil legt fest, was das System bei einer TLS-Verbindung anbietet und annimmt.
Grundlage ist BSI TR-02102-2 (Version 2026-01; Abgleich: SPEC-251 Nr. 14 und Nr. 18 bis Nr. 28). Die Mengen unten sind
obere Schranken: Das System verwendet die Schnittmenge aus dem Profil und dem, was die TLS-Bibliothek der Plattform
kann; eine Verbindung, die nur außerhalb des Profils zustande käme, wird nicht aufgebaut (Fehlerbild je Stelle:
SPEC-141 Nr. 3, SPEC-091 Nr. 4).
1. **Geltung:** Das Profil gilt (a) für ausgehende HTTP-basierte Verbindungen zu Zielsystemen einschließlich Keycloak,
   SCIM und den Cloud- und Infrastruktur-Zielen und für den Abruf von Discovery-Dokument und JWKS (SPEC-091 Nr. 4) und
   (b) für eingehende Verbindungen des REST-Driving-Adapters, wenn der Adapter TLS selbst terminiert; terminiert eine
   Komponente des Betreibers (SPEC-091 Nr. 5), gilt das Profil für deren Endpunkt als Pflicht des Betreibers, und das
   System prüft es nicht. (c) Für LDAPS und StartTLS (SPEC-144 Nr. 7), den JDBC-Connector (SPEC-148 Nr. 6), die
   Datenhaltung des Persistenzadapters `blf-persistence-jdbc` einschließlich der Verbindung der Schema-App (SPEC-187
   Nr. 2), den Broker (SPEC-187 Nr. 3), die Workflow-Engine (SPEC-187 Nr. 4) und den Export per OTLP (SPEC-132) gelten
   Nr. 2 bis Nr. 8 ebenso.
   - a) Das Framework übergibt dem Client eine Socket-Fabrik bzw. einen `SSLContext`, dessen Sockets die Parameter des
     Profils tragen (`SSLParameters` mit Protokollen, Suites, `namedGroups` und `signatureSchemes`) und dessen
     Trust-Manager Nr. 7 prüft: dem PostgreSQL-JDBC-Treiber über `sslfactory` mit `sslmode=verify-full` (ohne
     `sslmode` gilt beim Treiber `prefer`, also kein erzwungenes TLS), JNDI für LDAPS über
     `java.naming.ldap.factory.socket` und für StartTLS über `StartTlsResponse.negotiate`, dem OTLP-Exporter über
     `setSslContext`. Was ein Client darüber hinaus beschneidet, bleibt innerhalb des Profils: Der OTLP-Exporter über
     OkHttp bietet nur die Schnittmenge mit seiner eigenen Suite-Liste an und damit keine CCM-Suite.
   - b) Für den Broker und die Workflow-Engine stellt das Framework Protokolle und Suites über die TLS-Konfiguration
     ihrer Clients ein (Kafka: `ssl.enabled.protocols`, `ssl.cipher.suites`). Ob diese Clients Gruppen und
     Signaturverfahren einstellen lassen, ist nicht belegt; das ist ein ausgewiesenes Restrisiko, und `SEC-17` prüft
     die angebotenen Parameter dieser Verbindungen in jedem Lauf (ein Parameter außerhalb des Profils ist `FAIL`).
   - c) Die Zertifikatsprüfung gilt immer (SPEC-141 Nr. 3; die Rückrufprüfung in der Voreinstellung, Nr. 7 a)), und der
     Abgleich weist diese Verbindungen gesondert aus (SPEC-251 Nr. 28).
2. **Versionen:** TLS 1.3 (RFC 8446) wird bevorzugt; TLS 1.2 (RFC 5246) ist die Untergrenze `TRANSPORT_TLS_MIN_VERSION`
   (SPEC-184). SSL 2.0, SSL 3.0, TLS 1.0 und TLS 1.1 werden weder angeboten noch angenommen.
3. **Cipher-Suites:** TLS 1.3: `TLS_AES_256_GCM_SHA384`, `TLS_AES_128_GCM_SHA256` und `TLS_AES_128_CCM_SHA256`. TLS 1.2:
   ausschließlich Suites mit ECDHE-Schlüsselvereinbarung (Perfect Forward Secrecy) und AEAD, nämlich
   `TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384`, `TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256`,
   `TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384`, `TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256`, `TLS_ECDHE_ECDSA_WITH_AES_256_CCM`
   und `TLS_ECDHE_ECDSA_WITH_AES_128_CCM`. Nicht angeboten werden Suites mit CBC (die Richtlinie empfiehlt sie nur mit
   Encrypt-then-MAC, das Profil verlangt AEAD), DHE-Suites (die Richtlinie empfiehlt sie nur bis Ende 2029), Suites ohne
   Perfect Forward Secrecy, PSK-Suites (das System verwendet keine vorab verteilten Schlüssel) und jede weitere Suite.
4. **Gruppen:** `brainpoolP256r1`, `brainpoolP384r1`, `brainpoolP512r1` (in TLS 1.3 als `brainpoolP256r1tls13`,
   `brainpoolP384r1tls13`, `brainpoolP512r1tls13`), `secp256r1`, `secp384r1`, `secp521r1` und in TLS 1.3 zusätzlich
   `ffdhe3072` und `ffdhe4096`; nur benannte Gruppen. Die Brainpool-Kurven stehen in der Präferenzreihenfolge vor den
   `secp`-Kurven, soweit die Plattform sie anbietet.
5. **Signaturverfahren:** Für die Signatur im Handshake und für Zertifikate (`signature_algorithms`):
   `rsa_pss_rsae_sha256`, `rsa_pss_rsae_sha384`, `rsa_pss_rsae_sha512`, `rsa_pss_pss_sha256`, `rsa_pss_pss_sha384`,
   `rsa_pss_pss_sha512`, `ecdsa_secp256r1_sha256`, `ecdsa_secp384r1_sha384`, `ecdsa_secp521r1_sha512`,
   `ecdsa_brainpoolP256r1tls13_sha256`, `ecdsa_brainpoolP384r1tls13_sha384` und `ecdsa_brainpoolP512r1tls13_sha512`. Für
   die Signaturen in Zertifikaten (`signature_algorithms_cert`) gelten zusätzlich `rsa_pkcs1_sha256`, `rsa_pkcs1_sha384`
   und `rsa_pkcs1_sha512` als bewusste, dokumentierte Abweichung (SPEC-251 Nr. 22, abschaltbar mit SPEC-277), damit
   Zertifikatsketten gelten, die
   mit dem Padding PKCS#1 v1.5 und SHA-2 signiert sind. Eine Signatur mit SHA-1 oder MD5, DSA und die Handshake-Signatur
   mit PKCS#1 v1.5 (in TLS 1.2 das Verfahren `rsa`) werden nie angeboten oder angenommen.
6. **Schlüssellängen:** RSA mindestens `TRANSPORT_TLS_RSA_MIN_BITS` (SPEC-276, Voreinstellung 3000 Bit), ECDSA und ECDH
   mit einer Gruppenordnung von mindestens 2^250 (die
   Gruppen nach Nr. 4 erfüllen das), DH mindestens 3000 Bit. Das gilt für den Schlüssel des Endzertifikats der
   Gegenstelle, für eigene Zertifikate wie das Client-Zertifikat der gegenseitigen Authentisierung und für die ephemere
   Schlüsselvereinbarung; ein Endzertifikat mit einem kürzeren RSA-Schlüssel wird nicht angenommen. Die Schlüssellängen
   der Zwischen- und Wurzelzertifikate misst das System nicht; das ist eine ausgewiesene Abweichung von TR-02102-2
   Abschnitt 3.6 (Tabelle 14), weil die Ketten verbreiteter Gegenstellen Zwischen- und Wurzelzertifikate mit RSA 2048
   Bit tragen (SPEC-251 Nr. 26).
7. **Zertifikatsprüfung und Authentisierung der Partner:** Das Zertifikat der Gegenstelle wird immer nach BSI TR-02103
   Kapitel 8 geprüft: Pfadkonstruktion und Pfadvalidierung nach RFC 5280 bis zu einem Vertrauensanker, den die
   Plattform oder die Konfiguration vorgibt, Gültigkeitszeitraum, Rückrufstatus jedes Zertifikats im Pfad, Key Usage,
   Extended Key Usage `serverAuth` oder `anyExtendedKeyUsage` (beim Client-Zertifikat einer eingehenden Verbindung
   `clientAuth`) und Servername nach RFC 6125; die Prüfung ist nicht abschaltbar (SPEC-184), mit Ausnahme der
   Rückrufprüfung als Abweichung nach Nr. 11.
   - a) **Rückruf:** Der Trust-Manager des Frameworks schaltet die Rückrufprüfung der Plattform ein
     (`PKIXRevocationChecker`; die JVM prüft ohne diese Einstellung nicht, `com.sun.net.ssl.checkRevocation` ist dort
     `false`). Er nimmt eine gestapelte OCSP-Antwort, sonst OCSP, sonst die Sperrliste des Zertifikats. Ist der Status
     eines Zertifikats nicht ermittelbar, wird die Verbindung nicht aufgebaut (`TRANSPORT_NOT_SECURED`). Das gilt in
     der Voreinstellung `TRANSPORT_TLS_REVOCATION_CHECK = REQUIRE` (SPEC-293). Fehlerbild: Eine Gegenstelle, deren
     Aussteller weder OCSP noch eine Sperrliste bereitstellt (etwa eine interne CA ohne Verteilpunkt), ist nicht
     erreichbar. Bei der Datenhaltung von `blf-persistence-jdbc` endet der Start des Frameworks mit
     `TRANSPORT_NOT_SECURED` (SPEC-139: eine Verbindung mit erzwungener Transportabsicherung ist nicht herstellbar),
     ohne Schreibzugriff, und ein Lauf der Schema-App endet vor jeder Änderung mit Exit 2 (`ERROR`, fehlende
     Verbindung, SPEC-257 Nr. 4) und demselben Code als Ursache im Bericht. Abhilfe ist die Abweichung
     `TRANSPORT_TLS_REVOCATION_CHECK = OFF` nach Nr. 11 mit Begründung im Geltungsbereich der betroffenen Verbindung
     (für die Datenhaltung und die Schema-App `persistence`, für ein Ziel seine Connector-Konfiguration, Nr. 11 c)); mit
     ihr prüft der Trust-Manager den Rückrufstatus dieser Verbindung nicht, und die übrige Prüfung nach Nr. 7 gilt
     unverändert. Die Betreiberanleitung der
     Release-Dokumentation nennt dieses Fehlerbild und die Abweichung im Abschnitt „Rückrufprüfung“;
     `make operator-guide-check` prüft ihn (SPEC-067 e)).
   - b) **Fehler:** Ein Prüf- oder Verarbeitungsfehler und eine nicht unterstützte kritische Erweiterung führen zur
     Ablehnung (TR-02103 Abschnitt 8.1.2).
   - c) **Platzhalter:** Ein Platzhalter im äußersten linken Label des Namens (RFC 6125 Abschnitt 6.4.3) wird
     angenommen, damit Gegenstellen mit Platzhalter-Zertifikaten erreichbar bleiben; das ist eine ausgewiesene
     Abweichung von der Empfehlung der TR-02103 (Abschnitt 8.6.1), Platzhalter nicht zu unterstützen (SPEC-251 Nr. 26).
   - d) **Vertrauensanker:** Den Trust Store legt der Betreiber schreibgeschützt ab (SPEC-251 Nr. 27).

   Unterstützt das Ziel gegenseitige Authentisierung (mTLS), wird sie verwendet (SPEC-141 Nr. 3); am Broker gilt mTLS
   oder eine gleichwertige Service-Authentisierung (SPEC-187 Nr. 3). Private Schlüssel und Client-Zertifikate bezieht
   das Framework über den Port `SecretProvider` (SPEC-095 f)).
8. **Erweiterungen und Verhalten:** Die Erweiterung Extended Master Secret (RFC 7627) wird in TLS 1.2 angeboten; eine
   Neuverhandlung erfolgt nur nach RFC 5746, und eine vom Client eingeleitete Neuverhandlung weist ein Endpunkt ab, den
   das System terminiert. Heartbeat (RFC 6520), `truncated_hmac` und die TLS-Kompression werden nicht verwendet; Early
   Data (0-RTT) wird weder gesendet noch angenommen, und der PSK-Modus `psk_ke` wird nicht verwendet.
9. **Befristung und Aufrüstpfad:** Die Richtlinie empfiehlt TLS 1.2 und die Suites nach Nr. 3 bis Ende 2031 und die
   klassische Schlüsselvereinbarung allein ebenfalls nur bis Ende 2031. Ein Release mit einem Datum nach dem
   31.12.2031 bietet TLS 1.2 nicht an (`TRANSPORT_TLS_MIN_VERSION` ist für es TLS 1.3), und kein Release bietet eine
   Suite oder Gruppe an, deren Frist in der Fassung der Richtlinie nach
   [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) b) abgelaufen ist. Die hybriden Gruppen
   `SecP256r1MLKEM768` und `SecP384r1MLKEM1024` gehören nicht zum Profil.
10. **Nachweis:** Der Sicherheitsfall `SEC-17` (SPEC-057) prüft die Ablehnung von Gegenstellen außerhalb des Profils und
   die Annahme der Kette nach Nr. 5; er läuft je ausgeliefertem Connector und gegen den Abruf von Discovery-Dokument und
   JWKS, gegen jede Verbindung nach Nr. 1 (c) und mit der Test-PKI der Harness (SPEC-052 Nr. 1), die für jedes
   Zertifikat einen Rückrufstatus (OCSP und Sperrliste) bereitstellt. Der Abgleich mit der Richtlinie steht in SPEC-251
   Nr. 14 und Nr. 18 bis Nr. 28.
11. **Einstellungen des Anwenders:** Die Voreinstellung ist das Profil der Nr. 2 bis Nr. 8.
    - a) Drei Parameter stellt der Anwender ein: `TRANSPORT_TLS_RSA_MIN_BITS` (SPEC-276, Mindestlänge des RSA-Schlüssels
      im Endzertifikat der Gegenstelle, 2048 bis 4096), `TRANSPORT_TLS_CERT_PKCS1` (SPEC-277, `ALLOW` oder `DENY`) und
      `TRANSPORT_TLS_REVOCATION_CHECK` (SPEC-293, `REQUIRE` oder `OFF`).
    - b) Der Betreiber stellt sie in der Konfiguration ein (Schlüssel `transport.tls.rsaMinBits`,
      `transport.tls.certPkcs1` und `transport.tls.revocationCheck`; für eine Verbindung nach c)
      `transport.tls.connections.<Name>.rsaMinBits`, `.certPkcs1`, `.revocationCheck` und `.justification`), der
      Entwickler der Anwendung im Code über das Richtlinienobjekt `TransportSecurityPolicy` global, am Connector oder
      für eine Verbindung nach c); beide Wege führen zur selben Prüfung beim Start. Setzen beide denselben Parameter im
      selben Geltungsbereich, ist das bei gleichem Wert und gleicher Begründung zulässig; verschiedene Werte oder
      Begründungen enden beim Start mit `TRANSPORT_CONFIGURATION_INVALID`. Jede Abweichung trägt in ihrem
      Geltungsbereich eine Begründung (global `transport.tls.justification`, je Zielsystem die Begründung in der
      Connector-Konfiguration, je Verbindung `transport.tls.connections.<Name>.justification`, im Code das Feld
      `justification` des Richtlinienobjekts): einen Verweis auf die Entscheidung, 1 bis 128 Zeichen aus
      `[A-Za-z0-9._:/-]`, kein Freitext.
    - c) **Geltungsbereiche:** Eine Einstellung gilt global, je Zielsystem oder je Verbindung ohne Zielsystem;
      `TRANSPORT_TLS_REVOCATION_CHECK = OFF` gilt nur je Zielsystem oder je Verbindung, nicht global (d)).
      - (1) Ein Zielsystem ist eine Connector-Konfiguration (`targetId`, SPEC-093); zu ihm gehören die Verbindungen
        seines Connectors nach Nr. 1 (a) und (c) (HTTP-basierte Ziele, LDAPS und StartTLS, JDBC-Connector). Jede
        Verbindung nach Nr. 1 ohne Zielsystem hat einen eigenen Geltungsbereich mit festem Namen: `persistence`
        (Datenhaltung von `blf-persistence-jdbc` einschließlich der Verbindung der Schema-App), `broker`,
        `workflow-engine`, `otlp` (Export per OTLP), `oidc-issuer` (Abruf von Discovery-Dokument und JWKS, SPEC-091
        Nr. 4) und `rest-inbound` (eingehende Verbindungen des REST-Driving-Adapters, wenn er TLS selbst terminiert,
        Nr. 1 (b)). Eine Verbindung gehört zu genau einem Zielsystem oder zu genau einem dieser Namen.
      - (2) Rangfolge: Für eine Verbindung gilt je Parameter die Einstellung ihres Geltungsbereichs nach (1) (ihr
        Zielsystem oder ihr Name), wenn sie gesetzt ist, sonst die globale, sonst die Voreinstellung; die engere gilt
        auch, wenn sie strenger oder lockerer ist als die globale. Eine Einstellung wirkt nur in ihrem Geltungsbereich;
        die übrigen Verbindungen behalten ihre.
      - (3) Ein Name, der nicht in (1) steht, endet beim Start mit `TRANSPORT_CONFIGURATION_INVALID`. Eine Einstellung
        für einen Namen, dessen Verbindung der Prozess nicht aufbaut (etwa `broker` in der Embedded Runtime, jeder
        Name außer `persistence` in der Schema-App), wirkt nicht; sie erzeugt kein Audit-Ereignis und keinen Eintrag
        in `tlsDeviations`.
      - (4) Begründungspflicht, Untergrenze (d)), Audit-Ereignis und Bericht (f)) und Startabbruch gelten in jedem
        Geltungsbereich gleich.
    - d) Die Untergrenze von 2048 Bit und die Obergrenze von 4096 Bit unterschreitet bzw. überschreitet kein Weg; ein
      Wert außerhalb, ein unbekannter Wert, ein globales `TRANSPORT_TLS_REVOCATION_CHECK = OFF` (in der Konfiguration
      oder im Richtlinienobjekt, auch mit Begründung) und eine Abweichung ohne gültige Begründung enden beim Start mit
      `TRANSPORT_CONFIGURATION_INVALID` (fail-closed).
    - e) Versionen (Nr. 2), Suites (Nr. 3), Gruppen (Nr. 4) und die Zertifikatsprüfung (Nr. 7) außer der Rückrufprüfung
      sind nicht einstellbar.
    - f) Jede Abweichung der wirksamen Einstellung von der Voreinstellung ist nie still, ob sie lockert (RSA unter 3000
      Bit, `OFF`) oder verschärft (RSA über 3000 Bit, `DENY`): Der Start prüft sie, erzeugt je Einstellung und
      Geltungsbereich ein Audit-Ereignis `SECURITY_POLICY_RELAXED` (SPEC-123; der Name gilt für beide Richtungen) mit
      der Begründung in `policyChange.justification` und dem Geltungsbereich in `policyChange.scope` (`global`,
      `target:<targetId>` oder `connection:<Name>` nach c)), und der Bericht führt sie mit Begründung und
      Geltungsbereich in `tlsDeviations` (SPEC-155 Nr. 4); der Abgleich weist die Zeilen aus (SPEC-251 Nr. 22, Nr. 23
      und Nr. 26).
    - g) `ALLOW` ist die Voreinstellung und weicht von der Richtlinie ab, nicht von der Voreinstellung: Es erzeugt kein
      Audit-Ereignis, steht aber in `tlsDeviations` mit dem Verweis auf den Abgleich (SPEC-251 Nr. 22), solange es
      wirksam ist.
    - h) Die Abweichung ist eine Entscheidung des Betreibers bzw. des Entwicklers der Anwendung (SPEC-202 Nr. 11); keine
      Operation eines Clients kann sie zur Laufzeit ändern.
    - i) **Lauf der Schema-App:** Die Schema-App baut nur die Verbindung `persistence` auf; für sie gilt die Einstellung
      nach c) (2) aus der Konfiguration der Schema-App (globale Schlüssel und `transport.tls.connections.<Name>`, von
      denen nach c) (3) nur `persistence` wirkt; ein Richtlinienobjekt im Code führt sie nicht). Sie prüft die
      Einstellung wie der Start des Frameworks nach b), c) (3) und d), bevor sie die Verbindung aufbaut, also auch auf
      einen unbekannten Namen; ein Fehler beendet den Lauf mit Exit 2 (`ERROR`) vor jedem Datenbankzugriff, mit
      `TRANSPORT_CONFIGURATION_INVALID` als Ursache im Bericht. Jeder Lauf, der die Verbindung aufbaut (`plan`,
      `migrate`, `rollback`, `approve`, SPEC-269 Nr. 2), erfasst eine wirksame Abweichung nach f): je Einstellung ein
      Ereignis `SECURITY_POLICY_RELAXED` mit dem Geltungsbereich, in den die Einstellung gehört (`global` oder
      `connection:persistence`); sein Bericht (bei `plan` `SchemaMigrationPlan`, sonst `SchemaMigrationReport`,
      SPEC-269 Nr. 2 b), SPEC-257 Nr. 6) führt sie in `tlsDeviations` in der Form von SPEC-155 Nr. 4. Grundsatz: Kein
      Lauf mit wirksamer Abweichung endet, ohne dass ihre Ereignisse geschrieben sind, außer mit Exit 2. Unmittelbar
      nach dem Aufbau der Verbindung stellt der Lauf lesend fest, ob die Audit-Tabelle des Grundschemas besteht
      (SPEC-256 Nr. 1; sie entsteht mit dem ersten Skript, `n` = 1, des Anfangsstands).
      - (1) **Audit-Tabelle besteht:** Der Lauf schreibt die Ereignisse in einer eigenen Transaktion unmittelbar danach
        und vor jedem anderen Schreibzugriff, auch wenn er danach abgewiesen wird.
      - (2) **Audit-Tabelle fehlt, `migrate`:** Der Lauf schreibt die Ereignisse in der Transaktion des Skripts mit
        `n` = 1, nach dessen Anweisungen, die die Tabelle anlegen: Skript und Ereignisse werden gemeinsam
        festgeschrieben oder keines von beiden.
      - (3) **Audit-Tabelle fehlt, jeder andere Lauf:** `plan`, `rollback` und `approve` enden unmittelbar nach der
        Feststellung, ein `migrate` an der Stelle, an der er ohne festgeschriebene Transaktion des ersten Skripts endet
        (ein Befund vor dem Runner, etwa `ACCESS_DENIED` in der Berechtigung, oder ein Scheitern des ersten Skripts).
        Jeder dieser Läufe endet mit Exit 2 (`ERROR`), vor jedem Schreibzugriff bzw. beim gescheiterten ersten Skript
        ohne dessen Anweisungen und ohne Ereignis (SPEC-281 Nr. 2 `RUNNER-04`), mit `TRANSPORT_DEVIATION_NOT_AUDITABLE`
        (SPEC-120) als Ursache im Bericht, der Abweichung in `tlsDeviations` und, wenn ein Befund den Lauf beendet hat,
        diesem Befund daneben. Die Abhilfe ist ein `migrate` mit gültiger Berechtigung, der den Anfangsstand anlegt;
        danach gilt (1).
12. **Gegenstellen mit RSA-2048-Endzertifikaten:** Die Endpunkte von AWS IAM und IAM Identity Center
    (`iam.amazonaws.com`, `identitystore.<region>.amazonaws.com`) und von Microsoft Entra ID und Microsoft Graph
    (`login.microsoftonline.com`, `graph.microsoft.com`) liefern Endzertifikate mit RSA 2048 Bit und keine ECDSA-Kette;
    die Endpunkte von Google (`admin.googleapis.com`) bieten neben der RSA-Kette eine ECDSA-Kette (Handshake am
    2026-11-22, Momentaufnahme, keine Zusage der Hersteller).
    - a) In der Voreinstellung baut das System zu den ersten keine Verbindung auf: Ein Auftrag endet vor dem Zielaufruf
      dauerhaft mit `TRANSPORT_NOT_SECURED`, ohne dass Zugangsdaten gesendet werden (SPEC-141 Nr. 3), und der Abruf von
      Discovery-Dokument und JWKS eines solchen Issuers scheitert (SPEC-091 Nr. 4).
    - b) Die Betreiberanleitung trägt je ausgeliefertem Ziel `aws-iam`, `aws-identity-center`, `azure` (Anmeldung über
      Microsoft Entra ID) und `google` den Abschnitt „TLS-Mindestlänge“: dieses Fehlerbild, die Abweichung
      `TRANSPORT_TLS_RSA_MIN_BITS = 2048` für dieses Ziel mit Begründung und den Hinweis, dass sie eine Lockerung nach
      Nr. 11 f) ist; bei `google` zusätzlich, dass die Verbindung ohne Abweichung über die ECDSA-Kette zustande kommt,
      wenn deren Vertrauensanker im Trust Store liegt. `make operator-guide-check` prüft den Abschnitt (SPEC-067 e)).
    - c) Ist ein solcher Endpunkt der OIDC-Issuer (etwa Microsoft Entra ID,
      [LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung)), scheitert in der Voreinstellung der Abruf
      von Discovery-Dokument und JWKS, und jedes Token des Issuers wird mit `TOKEN_REJECTED` abgewiesen. Abhilfe ist
      `TRANSPORT_TLS_RSA_MIN_BITS = 2048` mit Begründung für die Verbindung `oidc-issuer` (Nr. 11 c)); die übrigen
      Verbindungen und die Ziele behalten ihre Einstellung. Die Betreiberanleitung der Release-Dokumentation nennt
      dieses Fehlerbild und die Abhilfe im Abschnitt „OIDC-Issuer mit RSA-2048-Endzertifikat“, wenn das Release den
      OIDC-Adapter (SPEC-109) ausliefert; `make operator-guide-check` prüft ihn (SPEC-067 e)).

## 7. Festlegungen der Harness-Werkzeuge

| ID | Werkzeug | Prüfkriterium |
|---|---|---|
| `SPEC-022` | `make architecture-check` | Das eine Gate für Zyklen, Importverbote und Modulgrenzen: Domain importiert keine Adapter-/Frameworkmodule; Application kennt keine Adapter (Regeln und Umfang: SPEC-076, SPEC-111; die Regeln der hexagonalen Struktur: SPEC-279) |
| `SPEC-023` | `make docs-check` | Links und Anker lösen auf; jede `LH-*`-Kennung außerhalb ihrer Definition trägt einen Link auf das Lastenheft; Referenz-Richtung der Spec-Straten (Spezifikation und Sicht nennen keine ADR, keinen Slice, keine Welle); Pfadangaben lösen auf. Das Gate prüft die Auflösung der Entscheidungs- und `LH-`-Kennungen; die Auflösung von `SPEC-*`- und `ARC-*`-Kennungen und die Pflichtabschnitte der Spec-Dateien prüft es nicht |
| `SPEC-024` | `make test` | Unit- und Integrationstests einschließlich Konflikt-, Retry- und Zyklusfällen |
| `SPEC-036` | `make conformance-check` | Gleiche Fixtures in Embedded und Distributed Runtime; kanonische fachliche Ergebnisse identisch; Timeout und Diff als Fehler; der Lauf gegen einen Betriebsadapter findet je ausgeliefertem Betriebsadapter-Artefakt statt; ohne ein solches Artefakt entfällt er und wird als `NOT_DELIVERED` ausgewiesen (SPEC-121 Nr. 3) |
| `SPEC-037` | `make embedded-smoke` | Monolith ohne Kubernetes/Kafka/Temporal starten, Commit/Crash-Recovery und lokale Port-Aufrufe prüfen |
| `SPEC-266` | `make schema-check` | Anm. 1 |
| `SPEC-038` | `make rule-package-check` | Typsicherheit, Zyklusfreiheit des `dependencyGraph` (SPEC-027, Abhängigkeitsanalyse), erlaubte Operationen, unveränderter Snapshot-Inhalt (Digest) bei nur vorwärts fortgeschriebenem Lifecycle-Status und Simulation ohne Persistenz |
| `SPEC-286` | `make line-length-check` | Anm. 2 |
| `SPEC-294` | `make pin-sync-check` | Anm. 3 |

Anm. 1: Ohne Datenbank: Ableitung zweimal mit byte-gleichem Ergebnis, Prüfung der Schemadatei gegen das Schemaformat
(SPEC-256; mit der Referenzbestückung: SPEC-282 Nr. 2 a)), Kompatibilität gegen den letzten freigegebenen Snapshot des
Repositorys, Rückfall auf einen früheren Stand, Regeln für Typmodule (`architecture-check`, SPEC-076), Erweiterungen von
Framework-Typen (Kollision, `@Extensible`-Ziel, SPEC-253 Nr. 8) und die Skripte (Stufe 2, SPEC-257 Nr. 2): zweimalige
Erzeugung byte-gleich (`GEN-01`, SPEC-295), Skripte, Berichte, Dateien der Stände (SPEC-256 Nr. 11) und Manifest unter
`schema/` gleich der frischen Erzeugung, jeder SHA-256 des Manifests gleich dem der Datei, der Digest jeder Datei eines
Stands gleich dem `persistenceSchemaDigest` ihres Skripts, Nummern lückenlos, je Phase Digest des maßgeblichen Skripts
(SPEC-257 Nr. 2) gleich dem abgeleiteten, `snapshotStands` fortgeschrieben (SPEC-278 Anm. 4); dazu SHA-256 jedes
Artefakts des Runners und des Treibers sowie Digest der Images des Generators und der Basis gegen die Pin-Konfiguration
einschließlich der Verifikationsdatei der transitiven Abhängigkeiten (SPEC-272 Nr. 3; Referenzbestückung: SPEC-282)

Anm. 2: Prüfbereich sind `spec/*.md`, `docs/plan/adr/*.md` und `docs/user/*.md`. Gemeldet wird jede Zeile mit mehr
als 120 Zeichen, mit Datei, Zeilennummer und Länge; gezählt werden Unicode-Codepunkte ohne Zeilenende. Ausgenommen sind
fünf Formen, die das Prüfskript als feste Regeln führt (kein Marker im Text): (1) Zeilen in umzäunten Code-Blöcken,
auch Mermaid, samt Zaunzeilen; (2) Überschriften; (3) Tabellenzeilen, deren erstes Zeichen nach der Einrückung `|` ist;
(4) Link-Referenzdefinitionen; (5) Zeilen, die außer Einrückung, öffnenden Klammern oder Hervorhebungszeichen davor
und schließenden Klammern oder Satzzeichen danach genau ein Element tragen: einen Inline-Code-Span, einen
Markdown-Link, einen Autolink oder eine URL. Die Formen (1), (2) und (4) liest das Skript als die Blöcke, die
CommonMark aus dem Text bildet, mit den Grenzen unten: Überschriften in ATX- und Setext-Form, auch in einem Listenpunkt
oder Zitat, Link-Referenzdefinitionen mit Titel, auch über mehrere Zeilen, und ein umzäunter Block, der mit seinem
Container endet; ein Backtick-Zaun mit einem Backtick im Info-String öffnet keinen Block. Die Formen (3) und (5) gelten
am Wortlaut der Zeile. Grenzen des Skripts: Ein eingerückter Code-Block (vier Leerzeichen Einrückung) ist keine
Ausnahme; seine Zeilen zählen wie Prosa. Einen Tabulator in der Einrückung zählt das Skript mit Stopps im Abstand 4 ab
dem Rest der Zeile nach den Zitat- und Listenmarkern, nicht ab dem Zeilenanfang wie CommonMark. Folgt ein Tabulator
auf einen solchen Marker, grenzt es Blöcke deshalb anders ab als CommonMark, in beiden Richtungen: Nach einer Zeile
`>`, Tabulator und Zaun hält es den Zaun im Zitat offen, und eine lange Prosazeile danach bleibt ungemeldet; nach
einem Listenpunkt `-`, Tabulator und Text meldet es die Zeilen eines Zauns mit vier Leerzeichen Einrückung in diesem
Listenpunkt. Die Schwelle ist eine Konstante ohne Parameter. Vor dem Lauf prüft eine Selbstprobe mit festen
Beispielzeilen die Zählung und je Ausnahme eine freie und eine gemeldete Zeile, dazu Container und einen HTML-Block;
sie belegt nicht jede Form, die das Skript liest, etwa keinen mehrzeiligen Titel und keinen Tabulator. Exit 0 ohne
Befund, Exit 1 mit mindestens einem Befund, Exit 2 bei Bedien- oder Umgebungsfehler (unbekannte Option, nicht lesbare
Datei, leerer Prüfbereich, fehlendes Prüfprogramm, fehlgeschlagene Selbstprobe, unvollständiger Lauf). Der Lauf ist
netzlos und hängt das Repository nur lesend ein.

Anm. 3: Jeder Pin des Blocks `pinsync` in `.d-check.yml` hat in allen dort genannten Quellen denselben Wert. Die Quellen
sind das Bild des Gates `make line-length-check` und das Transport-Bild des Bootstraps (Pin `curl-image`). Ein
abweichender Wert ist ein Befund (`pinsync-mismatch`), ebenso eine Quelle, in der das Muster des Pins in keiner Zeile
trifft (`pinsync-no-match`) oder in mehr als einer (`pinsync-ambiguous`); ein Muster, das nicht genau eine Zeile
trifft, besteht nie still. Exit 0 ohne Befund, Exit 1 mit mindestens einem Befund, Exit 2 bei einem Eingabefehler
ohne Befund: ein Pin mit weniger als zwei Quellen, ein Muster ohne genau eine Fanggruppe, eine Quelle, die fehlt, ein
Verzeichnis oder ein Symlink ist oder sich nicht lesen lässt, und jede andere ungültige Konfiguration (d-check 0.91.0,
Verfahren des Moduls `pinsync`). Der Lauf ist netzlos und hängt das Repository nur lesend ein.

### SPEC-136 — Zielbild der Gates
Diese Spezifikation beschreibt den Soll-Zustand der Gates, nicht ihren Lauf-Status. Welche Targets das Repository kennt,
sagt `make help`.

### SPEC-059 — Maven-Artefaktkatalog und Publikationsstatus

Die Matrix SPEC-107 führt 14 funktionale Artefakte und ein BOM, dazu das optionale `blf-security-oidc` (SPEC-109).
Welche davon ein Release veröffentlicht, legt der Release fest
([LH-FA-17](lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases)): Veröffentlicht wird ein
Artefakt, das die dokumentierte öffentliche API, die Abhängigkeitsgrenze und die Release-Gates erfüllt, und das
Release-Manifest (SPEC-067) weist die tatsächlich veröffentlichten aus. SPEC-107 führt für jedes Modul die Lieferung
(`jedes Release` oder `optional`), die Abhängigkeitsregeln und die optionale Technologie. Group-ID und
Veröffentlichungsweg führt SPEC-201, die Artefaktversion folgt SPEC-200.

### SPEC-060 — BOM-Inhalt und Auflösungsregeln

`blf-bom` besitzt `packaging=pom`, eine eigene Maven-Koordinate und in `dependencyManagement` exakt einen Eintrag je im
Release veröffentlichtem BLF-JAR. Versionen entsprechen der BOM-Version; keine nicht veröffentlichten BLF-Module und
keine Drittanbieter-Artefakte werden erzwungen. Das BOM ist **keine Dependency**, die alle BLF-JARs transitiv einbindet.
Gradle-Verbraucher verwenden `platform(...)`, Maven-Verbraucher `dependencyManagement` mit `scope=import` und
`type=pom`. Normale Gradle-Plattformen sind keine strikt erzwungenen Versionen; Konflikte und Overrides müssen
zusätzlich geprüft werden.

### SPEC-061 — Modul-Abhängigkeitsregeln

Der generische Kern (`blf-api`, `blf-model`, `blf-rules`, `blf-engine`, `blf-process`, `blf-catalog`, `blf-security`)
darf keine IAM-spezifischen, Spring-, Ktor-, Kafka-, Temporal-, Kubernetes-, Datenbanktreiber-, Zielsystem-Client- oder
konkreten OTel-Adapter-Abhängigkeiten besitzen. Technische Adapter hängen nur **nach innen** auf veröffentlichte
Ports/Modelle; `blf-runtime-embedded` und `blf-runtime-distributed` verwenden dieselbe Engine-Version. Keine Zyklen
zwischen Gradle-Projekten; Test-Fixtures dürfen keine produktiven Abhängigkeitskanten einschleusen. Die Spalten
„Erlaubte Abhängigkeit“ und „Verboten / Bedingung“ der Matrix in SPEC-107 sind normativ für die Architektur-Gates; die
Liste der Kandidaten ist es nicht.

Bezug: [LH-QA-15](lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) (Modulgrenzen und Dependency-Hygiene);
die Fail-Fixtures sind `ARCH-NEG-01`, `ARCH-NEG-02`, `ARCH-NEG-09` und `ARCH-NEG-10` (SPEC-082), die Conformance-Tests
führt SPEC-036 aus.

### SPEC-062 — Publikationsmetadaten und Supply Chain

Jedes veröffentlichte JAR enthält korrekte Maven-Koordinaten, transitive POM-Abhängigkeiten und Gradle Module Metadata,
Lizenz-/SCM-/Entwicklerinformationen gemäß Repository-Policy, Checksums und einen zum Build gehörenden
Provenienz-Nachweis. Veröffentlichte Koordinaten dürfen nicht überschrieben werden. Das Signaturverfahren führt
SPEC-168; Group-ID und Repository führt SPEC-201, den Vertrauensanker SPEC-198.

**Lizenz** ([LH-RB-15](lastenheft.md#lh-rb-15--lizenz-mit)): Das POM jedes veröffentlichten Artefakts führt unter
`licenses` genau eine Lizenz mit `name` `MIT` und `url` `https://opensource.org/license/mit`, und seine SBOM führt in
`metadata.component.licenses` die SPDX-Kennung `MIT` (SPEC-068). Den Text der MIT-Lizenz tragen nach dieser
Festlegung: im Repository die Datei `LICENSE` im Wurzelverzeichnis; in jedem veröffentlichten JAR (auch `-sources.jar`
und `-javadoc.jar`) die Datei `META-INF/LICENSE` mit demselben Inhalt; in einem POM ohne JAR (`packaging=pom`, etwa
dem BOM) ein XML-Kommentar vor dem Wurzelelement mit demselben Text. `make publication-check` (SPEC-065) prüft alle
Angaben für den Release-Kandidaten; je ein Fixture mit einer anderen Lizenzangabe im POM, in der SBOM, ohne `LICENSE`,
mit einem JAR ohne `META-INF/LICENSE` und mit einem BOM ohne den Lizenztext lässt das Gate fehlschlagen.

### SPEC-063 — ABI- und Versionierungsvertrag

Ein ABI-Checker vergleicht alle öffentlichen JVM-Signaturen mit der letzten freigegebenen Version. Kotlin-Metadaten,
Inline-Funktionen, Default-Argumente und Java-Interoperabilität müssen im API-Review berücksichtigt werden.
Unbeabsichtigte Breaking Changes blockieren. Bewusste Brüche erfordern dokumentierte Versionspolitik, Release Notes und
Migrationshinweise; keine stillschweigende Änderung einer bereits publizierten Version.

### SPEC-064 — Isolierte Verbraucher- und Conformance-Tests

Ein Maven- und ein Gradle-Kotlin-DSL-Consumer lösen `blf-bom` und veröffentlichte Runtime-/Adapter-Artefakte
ausschließlich aus dem isolierten Release-Kandidaten-Repository auf. Testorakel: keine manuell gesetzten
BLF-Einzelversionen; BOM-Versionen stimmen mit JARs/POMs überein; transitive Auflösung erfolgreich; Embedded-Smoke ohne
Kafka/Kubernetes/Spring; identische fachliche Engine-Ergebnisse in der Embedded Runtime und in jedem ausgelieferten
Betriebsadapter-Artefakt (SPEC-121 Nr. 3). Maven- und Gradle-Dependency-Trees werden als Nachweise archiviert.
Dieser Lauf gegen das isolierte Repository liegt vor der Veröffentlichung und blockiert sie (SPEC-065). Nach der
Veröffentlichung lösen dieselben Consumer die Artefakte über die Repository-Adresse für Verbraucher auf, die die
Release-Dokumentation nennt (SPEC-201,
[LH-RB-13](lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith) b)); fehlt die Adresse in der
Release-Dokumentation oder löst ein Artefakt darüber nicht auf, ist das Ergebnis dieses Laufs von `make consumer-smoke`
`FAIL`. Der Release-Nachweis weist es als `postPublicationSmoke` mit dem Ergebnis und den betroffenen Koordinaten aus;
die veröffentlichte Version wird nicht überschrieben (SPEC-062), und die Korrektur erscheint als neues Release.

**Laufzeitmatrix:** Build, Consumer-Tests (`make consumer-smoke`) und Konformitätstest (`make conformance-check`,
SPEC-036) laufen je Achse von `SUPPORTED_RUNTIMES` (SPEC-199,
[LH-RB-01](lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle)): gegen jede unterstützte JDK-Version mit
der aktuellen Kotlin-Version und gegen jede unterstützte Kotlin-Version mit dem jüngsten JDK. Der Bericht führt je Lauf
`jdkVersion` und `kotlinVersion`; eine Achse ohne Lauf oder ohne `PASS` blockiert den Release (SPEC-121 Nr. 4).

### SPEC-065 — Publikations- und BOM-Gates

`make module-boundary-check` ist eine Teilmenge von `make architecture-check` (SPEC-076) und ein Alias, keine zweite
Regelquelle: Es ruft nur die Modulgrenzen-Regeln auf (Gradle-Projektkanten, Zyklen, verbotene Kernabhängigkeiten) und
teilt Ausnahmevertrag (SPEC-080) und Berichtsform (SPEC-081). Weitere Targets: `make bom-check`,
`make api-compatibility-check`, `make consumer-smoke`, `make publication-check` und `make operator-guide-check`
(SPEC-067). Ein Gate ist nur grün, wenn der Check **tatsächlich ausgeführt** wurde und für denselben
Commit/Release-Kandidaten gilt. Die Exit-Codes folgen SPEC-121 Nr. 4; fehlende oder übersprungene Pflichtchecks
blockieren den Release.

**Prüfinhalt von `make publication-check`:** Das Gate prüft den Release-Kandidaten im isolierten Test-Repository
(SPEC-064), bevor er in das Repository nach SPEC-201 hochgeladen wird
([LH-RB-13](lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith)). Von Cloudsmith belegt (Dokumentation „Maven
Repository“, docs.cloudsmith.com, abgerufen am 2026-11-22) sind nur drei Eigenschaften: Ein Upload braucht mindestens
die Paketdatei und das POM; eine vorhandene Release-Version ersetzt Cloudsmith nicht, solange die Einstellung „Replace
packages by default“ aus ist; Snapshot-Versionen benennt es mit Zeitstempel und Build-Nummer um. Der übrige Prüfinhalt
ist eine Festlegung dieser Spezifikation:

- (a) zu jeder veröffentlichten Datei die Signatur nach SPEC-168, geprüft gegen den Vertrauensanker nach SPEC-198
  (SPEC-072); eine GPG-Signatur der Dateien verlangt das Gate nicht;
- (b) zu jeder Datei ihr SHA-256 im Release-Manifest (SPEC-067), gleich dem SHA-256 der Datei;
- (c) im POM `groupId` (SPEC-201), `artifactId`, `version` ohne Endung `-SNAPSHOT`, `packaging`, soweit nicht `jar`,
  `name`, `description`, `url`, `licenses` (SPEC-062), `developers` mit mindestens `id` und `name` und `scm` mit `url`
  und `connection`;
- (d) bei einem Packaging außer `pom` zu jedem `<artifactId>-<version>.jar` die Dateien `-sources.jar` und
  `-javadoc.jar`;
- (e) keine Version des Kandidaten ist unter der Repository-Adresse nach SPEC-201 bereits veröffentlicht (SPEC-062,
  P-07);
- (f) die Lizenz nach SPEC-062: `licenses` im POM, die Lizenz in der SBOM, die Datei `LICENSE` und der Lizenztext in
  jedem Artefakt;
- (g) die Release-Konfiguration des Builds nennt als Veröffentlichungsziel genau das Repository nach SPEC-201 (Endpunkt
  zum Hochladen) und kein weiteres, auch nicht Maven Central
  ([LH-RB-13](lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith) a)); das isolierte Test-Repository dieser
  Prüfung (SPEC-064) ist kein Veröffentlichungsziel und zählt nicht als weiteres.

Ein fehlendes oder abweichendes Element ist ein Befund (`FAIL`, Exit 1). Gegenprobe: Je ein Fixture ohne Signatur, mit
abweichendem SHA-256, ohne `scm`, ohne `-sources.jar`, mit einer bereits veröffentlichten Version und mit einem zweiten
Veröffentlichungsziel in der Release-Konfiguration sowie die Lizenz-Fixtures nach SPEC-062 lassen das Gate
fehlschlagen.

Bezug: [LH-QA-16](lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität) (Veröffentlichungsqualität und
Kompatibilität): das BOM regelt SPEC-060, die ABI-Prüfung SPEC-063, die isolierten Consumer-Tests SPEC-064.

### SPEC-066 — Negative Publikationsfixtures

Die Prüfsuite enthält mindestens: (P-01) absichtlich fehlender BOM-Eintrag, (P-02) BOM referenziert nicht
veröffentlichtes JAR, (P-03) Modulzyklus (derselbe Fall wie `ARCH-NEG-02`, SPEC-082), (P-04) verbotene
Spring-/Kafka-Abhängigkeit im Kern (derselbe Fall wie `ARCH-NEG-01`); beide Fixtures sind identisch mit denen aus
SPEC-082 und laufen im Publikationspfad über `module-boundary-check`, (P-05) unbeabsichtigter API-Bruch, dazu an der
Grenze: (P-05a) Bruch mit Patch-Anhebung vor 1.0, (P-05b) Bruch mit Minor-Anhebung ab 1.0, (P-05c) Bruch mit
Major-Anhebung ohne gemeinsame Freigabe nach SPEC-202 Nr. 3, jeweils blockiert, und als zulässiger Gegenfall ein Bruch
mit Minor-Anhebung vor 1.0 mit Migrationsnotiz, (P-06) abweichende Engine-Version zwischen Runtimes (geprüft durch
`conformance-check`), (P-07) überschreibbarer Release und (P-08) fehlerhafte transitive POM-Auflösung. Jedes Fixture
muss das zugehörige Gate erwartungsgemäß scheitern lassen; ein nicht ausgeführtes Fixture ist kein PASS.

### SPEC-067 — SBOM-Manifest und Artefaktzuordnung

```text
ReleaseArtifact {
  coordinates, packaging, sha256, buildId, sbomPath?, sbomSha256?, metadataEvidencePath?, deliveredTargets?
}
```

`deliveredTargets` führt bei einem Connector-Artefakt die ausgelieferten Zielkennungen (SPEC-121 Nr. 5).

- a) `metadataEvidencePath` verweist auf den Metadaten-Nachweis eines POM oder BOM: Koordinaten, `sha256` der Datei, bei
  einem BOM die Liste der verwalteten Artefaktversionen (Koordinaten und Version) und der Signaturnachweis nach
  SPEC-072.
- b) Die Lieferumfang-Erklärung des Auftraggebers ist die Eingabe des Release-Nachweises
  ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)):
  `DeliveryDeclaration { releaseId, declarationVersion, targets, declaredBy, declaredAt, digest }`.
- c) Sie ist versioniert; ihr `digest` (SHA-256 über den kanonischen Inhalt) steht im Release-Nachweis und bindet die
  Erklärung an ihn; geändert wird sie nur gemeinsam durch Release-Manager und Security Owner (SPEC-202 Nr. 7), und
  `declaredBy` trägt beide. Release-Manifest und Artefaktliste werden aus `targets` abgeleitet, nicht umgekehrt.
- d) Das Release-Gate gleicht beidseitig ab (SPEC-121 Nr. 5): Ein Ziel in `targets` ohne Connector-Artefakt bzw. ohne
  Eintrag in `deliveredTargets` und ein Connector-Artefakt für ein Ziel außerhalb von `targets` sind je ein Befund
  (`FAIL`). Fehlt die Erklärung oder gehört sie nicht zum `releaseId` des Release, ist das Ergebnis `ERROR` (Exit 2,
  SPEC-121 Nr. 4).
- e) Je Ziel in `targets` prüft `make operator-guide-check`, ob die Betreiberanleitung der Release-Dokumentation den
  Abschnitt „Rechte im Ziel begrenzen“ mit der Pflichtkonfiguration nach SPEC-212 enthält, und führt das Ergebnis im
  Release-Nachweis als `operatorGuide` (Liste von `{ target?, section, result }` mit `result` `PRESENT` oder
  `MISSING`, `section` dem Namen des Abschnitts und `target` der Zielkennung, bei einem Abschnitt ohne Ziel ohne
  `target`); fehlt der Abschnitt eines
  benannten Ziels, schlägt das Gate an (`FAIL`). Für die Ziele `aws-iam`, `aws-identity-center`, `azure` und `google`
  prüft es ebenso den Abschnitt „TLS-Mindestlänge“ (SPEC-267 Nr. 12 b)). Unabhängig von `targets` prüft es den
  Abschnitt „Rückrufprüfung“ (SPEC-267 Nr. 7 a)) und, wenn das Release den OIDC-Adapter ausliefert, den Abschnitt
  „OIDC-Issuer mit RSA-2048-Endzertifikat“ (SPEC-267 Nr. 12 c)); `operatorGuide` führt beide ohne `target`, und ein
  fehlender schlägt ebenso an.
- f) `packaging=jar` verlangt eine CycloneDX-SBOM; `packaging=pom` verlangt einen dokumentierten
  Metadaten-/SBOM-Nachweis. Die Artefaktliste muss exakt mit dem Publikationsmanifest übereinstimmen. Für jedes JAR ist
  die eindeutige Zuordnung SBOM → Artefakt über Manifest und Digest zu verifizieren. Eine SBOM ist kein signierter
  Build-Nachweis.

### SPEC-068 — CycloneDX-SBOM-Vertrag

Primärformat CycloneDX JSON, Schema-Version gepinnt nach SPEC-169. `metadata.component`, `components`, `dependencies`
und verfügbare Paket-IDs/Hashes werden validiert; fehlende Herkunftsdaten werden als `unknown` gekennzeichnet statt
erfunden. Für die eigenen Artefakte trägt `metadata.component.licenses` die SPDX-Kennung `MIT` (SPEC-062). Ein
Format-/Schema-Upgrade erfordert Consumer-Kompatibilitätsprüfung. SPDX-Export ist optional und nicht
Release-Voraussetzung.

Bezug: [LH-RB-06](lastenheft.md#lh-rb-06--sbom-format-cyclonedx) (SBOM-Format CycloneDX) und
[LH-QA-17](lastenheft.md#lh-qa-17--sbom-vollständigkeit-und-rückverfolgbarkeit) (SBOM-Vollständigkeit und
Rückverfolgbarkeit); die Schema-Validierung jeder SBOM gehört zu `make sbom-check` (SPEC-073).

### SPEC-069 — Aggregierte Release-SBOM

Aggregat referenziert den vollständigen veröffentlichten Artefaktsatz einschließlich optional publizierter Adapter,
dedupliziert Komponenten anhand ihrer purl und erhält Abhängigkeitskanten. Es ersetzt nicht die individuellen JAR-SBOMs.
Eine reine BOM-POM-Datei darf nicht als ausführbare Komponente dargestellt werden.

### SPEC-070 — Vulnerability-/License-Policy

```text
SupplyChainFinding {
  findingId, componentPurl, version, advisoryId?, licenseId?, severity?, exploitEvidence?, reachability?, disposition,
  evidence, reviewedBy
}
```

Scanresultate werden gegen die zum Scanzeitpunkt verwendete Datenbasis versioniert; die Datenbasis liegt dem Gate als
Snapshot vor (SPEC-073). Nicht eindeutig zuordenbare Lizenz-/Advisory-Befunde werden zur manuellen Klärung markiert.
Freigabeschwellen, zulässige Lizenzen und die Nachbewertung führen SPEC-195 bis SPEC-197. Die Lizenzprüfung gilt im
Geltungsbereich nach SPEC-196: für die Bestandteile jedes ausgelieferten Artefakts und Images; ein Werkzeug, das der
Build nur aufruft und das in keinem ausgelieferten Artefakt liegt, wird mit seiner eigenen Lizenz geprüft.

### SPEC-071 — Ausnahme- und Risikoakzeptanzvertrag

```text
SupplyChainException {
  exceptionId, artifact, component, version, findingId, owner, justification, approver, approvedAt, expiresAt,
  compensatingControls
}
```

Ablauf, Scope-Abweichung, fehlende Freigabe oder nachträgliche Manipulation führen zu `DENY`. Ausnahmen dürfen ungültige
Signaturen, fehlende SBOMs, ungesicherte Herkunft, einen Treffer in der KEV-Liste oder eine verbotene Lizenz nicht
legitimieren.

Bezug: [LH-QA-18](lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) (Supply-Chain-Gates und
Ausnahmedisziplin): Höchstdauern SPEC-194, Schwellen SPEC-195, Lizenzklassen SPEC-196, tägliche Neubewertung SPEC-197,
Vertrauensanker SPEC-198, Gate SPEC-073.

### SPEC-072 — Provenance und Signatur

```text
ReleaseProvenance {
  buildId, sourceRevision, builderIdentity, buildWorkflow, artifactDigests, sbomDigests, generatedAt, attestationRef
}
```

Attestation und Signaturen werden gegen den Vertrauensanker nach SPEC-198 geprüft; das Signaturverfahren führt SPEC-168.
Keine Veröffentlichung bei nicht verifizierbarem Nachweis. Reproduzierbarkeit ist ein separates Prüfkriterium und wird
nicht aus einer Signatur abgeleitet. Die Schema-Nachweise eines Release-Laufs (SPEC-257 Nr. 6) gehören zu den
Artefakten, die die Provenienz erfasst.

`blf-schema-app` mit dem Port `SchemaMigrationRunner` (SPEC-281) ist ein Framework-Artefakt der Provenienz (SPEC-107).
Dazu kommen die Schema-App der Referenzanwendung mit Runner und Treiber (SPEC-272, SPEC-282), die Skripte,
Rücknahme-Skripte, Berichte und das Manifest mit ihrem SHA-256 (SPEC-278): Sie gehören zu den Artefakten, die die
Provenienz erfasst und die eine SBOM führt.

### SPEC-073 — SBOM-/Supply-Chain-Gates

`make sbom-check` prüft Schema, Komponenten-/Dependency-Referenzen, Publikationsmanifest, Digests und Vollständigkeit;
`make supply-chain-check` prüft Scans, Lizenzpolicy, Ausnahmen und Provenance. Die Exit-Codes folgen SPEC-121 Nr. 4;
Exit `2` ist **nicht** bestanden. Für Releases sind beide Targets verpflichtend, inklusive Negativfixtures. Kein stilles
`warn-only` bei fehlenden Scandaten. **Randformen:** Der Gate-Lauf braucht kein Netz: Er liest den Advisory- und
Lizenz-Snapshot, den der Release-Prozess vorher ablegt (SPEC-070). Fehlt der Snapshot oder ist er älter als
`ADVISORY_MAX_AGE` (SPEC-167), ist das Ergebnis `ERROR` mit Exit `2`, und es findet keine Publikation statt.

### SPEC-074 — Testorakel und maschinenlesbarer Bericht

```text
SupplyChainGateResult {
  releaseId, gateId, status, artifact, findingIds, exceptionIds, evidencePaths, policyVersion, toolVersions, timestamp
}
```

Status `PASS|FAIL|ERROR`. Negativtests: fehlende SBOM, falscher JAR-Digest, ungültiges CycloneDX-Schema, fehlende
transitive Dependency, abgelaufene Ausnahme, Lizenzkonflikt, Advisory ohne Entscheidung, manipulierte Attestation,
falsch zugeordnete SBOM, nicht publizierter Adapter im Aggregat. Der maschinenlesbare JSON-Bericht ist autoritativ; eine
JUnit-XML-Ansicht wird aus dem JSON-Ergebnis erzeugt und trägt keine zusätzliche Aussage. Das Orakel prüft sowohl den
Gate-Exit-Code als auch, dass keine Publikation stattfand; zu den Negativtests gehören ein fehlender und ein zu alter
Advisory-Snapshot.


### SPEC-075 — Architecture Rule Record

`ArchitectureRule { ruleId, principle, scope, prohibitedDependencies, severity, automatedCheck, reviewerGuidance }`.
Jede Regel hat eine stabile ID; ein Tool-Befund nennt Regel-ID, Modul, Datei und verletzte Abhängigkeit.

### SPEC-076 — Modulgraph- und Dependency-Inversion-Check

`architecture-check` prüft alle Gradle-Projektkanten und Bytecode-/Import-Abhängigkeiten.

- a) Der fachliche Kern darf nicht von Spring, Ktor, Kafka, Temporal, JPA, Kubernetes, IAM-Modulen, Runtime-Adaptern
  oder Client-Bibliotheken der Provisionierungsziele (SPEC-150) abhängen; zyklische Gradle-Modulabhängigkeiten sind
  verboten.
- b) `architecture-check` ist das eine Gate für Zyklen, Importverbote und Modulgrenzen; `module-boundary-check`
  (SPEC-065) führt davon nur die Modulgrenzen-Regeln aus. Ausnahmen für Drittanbieter dürfen keine fachliche
  Kernabhängigkeit legitimieren.
- c) Fachmodule und Services dürfen keine Abhängigkeit auf Vendor-Exporter oder Anbieter-Clients für Telemetrie tragen;
  der Export erfolgt ausschließlich über den Observability-Port und den OTLP-Adapter zum Collector
  ([`LH-RB-03`](lastenheft.md#lh-rb-03--telemetrie-über-otlp)).
- d) Ein Typmodul (SPEC-253 Nr. 1) darf nur von den Annotationen in `blf-api`, der Kotlin-Standardbibliothek und den
  JDK-Datentypen nach SPEC-254 abhängen und enthält nur Typdeklarationen, Annotationen und reine Datenklassen; jede
  weitere Abhängigkeit und jede Logik weist `architecture-check` ab (`ARCH-NEG-12`); `blf-schema-app` darf keine
  Geschäftslogik tragen (`ARCH-NEG-13`, SPEC-082).

Bezug: [LH-QA-04](lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
(Architekturkonformität: Schichtung und Abhängigkeitsrichtung): die Regeln der hexagonalen Struktur (`HEX-01` bis
`HEX-06`) und ihre Fixtures führt SPEC-279.

### SPEC-077 — SOLID-Heuristik und Review-Record

`solid-check` führt statische Heuristiken für Komplexität, Größe und Interface-Breite sowie projektspezifische
Architekturregeln und die Quelltext-Prüfung auf Inline-Suppression (SPEC-111) aus; Kandidaten für die Werkzeuge sind
Detekt und Konsist für Kotlin-Quellen; Java-Quellen prüft eine Textmuster-Prüfung auf `@SuppressWarnings`.

```text
DesignReview {
  changeId, affectedModules, srpRationale, extensionPoint, portSegregation, dependencyDirection, reviewer, reviewedAt
}
```

Ein `DesignReview` wird bei neuen öffentlichen Ports, Modulen oder komplexen Komponenten verpflichtend. Die Prüfung
liest die wirksamen Schwellwerte aus der versionierten Toolkonfiguration; deren Anfangswerte sind die Defaults SPEC-178
bis SPEC-181.

### SPEC-078 — Port Contract Fixture

```text
PortContractFixture {
  portId, adapterId, initialState, command, expectedResult, expectedError, expectedState, expectedAudit,
  expectedOutboxEffects, retryScenario
}
```

Für identische fachliche Eingaben gelten identische Invarianten; Unterschiede bei technischen IDs/Uhrzeiten werden
kanonisiert.

Bezug: [LH-QA-20](lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) (Adapter-Vertragskonformität
und ABI-Stabilität): den ABI-Vergleich regelt SPEC-079, die isolierten Consumer-Tests SPEC-064.

### SPEC-079 — API-/ABI-Kompatibilitätsvertrag

```text
ApiCompatibilityReport {
  artifact, previousVersion, candidateVersion, breakingChanges, requiredBump, actualBump, versionDecisionId, approvedBy,
  status
}
```

`requiredBump` folgt der Regel in SPEC-200, `actualBump` ist die Anhebung von `previousVersion` auf `candidateVersion`,
und ein `actualBump` unter `requiredBump` blockiert (`FAIL`); `approvedBy` nennt Release-Manager und Security Owner
gemeinsam (SPEC-202). Ein nicht genehmigter ABI-Bruch blockiert Release; Kotlin-Metadaten und Java-Nutzbarkeit werden
berücksichtigt. Noch nicht freigegebene Erstversionen besitzen keine fiktive Referenzversion.

### SPEC-080 — Architektur-Ausnahmevertrag

`ArchitectureException { exceptionId, ruleId, scope, owner, rationale, approvedBy, expiresAt, reviewIssue }`. Eine
abgelaufene, unvollständige oder scope-fremde Ausnahme blockiert das Gate. Keine Ausnahme erlaubt verstreute
kundenspezifische Geschäftslogik oder eine unautorisierte Privilegienentscheidung.

Bezug: [LH-QA-19](lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
(Architekturkonformität: prüfbare Ausnahmen und Durchsetzung): Gate und Berichte stehen in SPEC-081, die Fixture zur
abgelaufenen Ausnahme ist `ARCH-NEG-06` (SPEC-082).

### SPEC-081 — CI-Gates und Reports

`make architecture-check`, `make solid-check`, `make contract-test`, `make api-compatibility-check` liefern
deterministische Exit-Codes (SPEC-121 Nr. 4), JUnit XML sowie maschinenlesbaren JSON-Report mit Regel-/Fixture-ID,
betroffener Komponente, Ergebnis und Ausnahme-ID. PR: Architektur, SOLID und betroffene Contracts; Release: vollständige
Contracts, Conformance und ABI. Die Ausnahme-ID im Bericht ist die `exceptionId` der Ausnahme nach SPEC-080. Fehlende
Tools, fehlende Referenzartefakte bei bestehenden Releases oder nicht ausführbare Tests dürfen nicht als Erfolg gelten.

### SPEC-082 — Negative Architecture Fixtures

`ARCH-NEG-01` verbotener Spring-Import im Core; `ARCH-NEG-02` zyklische Gradle-Abhängigkeit; `ARCH-NEG-03` Adapter
verletzt Port-Fehlervertrag; `ARCH-NEG-04` Adapter erzeugt doppelten fachlichen Effekt bei Retry; `ARCH-NEG-05`
ungenehmigter ABI-Bruch; `ARCH-NEG-06` abgelaufene Ausnahme; `ARCH-NEG-07` kundenspezifische Entscheidung im Connector;
`ARCH-NEG-08` Vendor-Exporter-Abhängigkeit in einem Fachmodul oder Service; `ARCH-NEG-09` Import eines IAM-Moduls im
generischen Kern; `ARCH-NEG-10` Import einer Client-Bibliothek eines Provisionierungsziels (SCIM, LDAP, Cloud-SDK,
JDBC-Treiber) im generischen Kern oder in einem IAM-Domänenmodul; `ARCH-NEG-11` Zugriff auf `PseudonymKeyProvider` oder
`PseudonymVault` aus einem Connector-Artefakt, einem IAM-Domänenmodul oder einem Lesepfad außerhalb von `ARC-061`;
`ARCH-NEG-12` Logik oder eine nicht zulässige Abhängigkeit in einem Typmodul (SPEC-253 Nr. 1). Alle Fixtures müssen den
vorgesehenen Gate-Fehler nachweisen.

`ARCH-NEG-13` Abhängigkeit von `blf-schema-app` auf einen Driving Adapter, einen Worker, die Regel-Engine oder ein
IAM-Modul als Klasse, und jede Abhängigkeit eines Moduls der Anwendung, auch der Referenzanwendung, auf
`blf-schema-app` (SPEC-269 Nr. 1).

`ARCH-NEG-14` Eine Klasse der Anwendungsschicht oder der Domain (Kern oder IAM-Fachmodul) importiert eine Klasse eines
Adaptermoduls (`blf-persistence-jdbc`, `blf-messaging-kafka`, `blf-observability-otel`, `blf-security-oidc`,
`open-iam-server` oder ein Connector-Artefakt); Befund `HEX-01`.

`ARCH-NEG-15` Ein Driving Adapter (REST, Consumer, Worker, OIDC-Adapter) importiert einen Driven Adapter oder dessen
Technik, etwa der REST-Adapter den Persistenzadapter oder einen Connector, statt einen Driving Port aufzurufen; Befund
`HEX-03`.

`ARCH-NEG-16` Ein Driven Adapter importiert einen Driving Adapter; Befund `HEX-04`.

`ARCH-NEG-17` Ein Port ist in einem Adaptermodul deklariert (eine Schnittstelle, die ein anderes Modul implementiert
oder aufruft), oder `ProvisioningTarget` ist außerhalb von `open-iam-provisioning` deklariert; Befund `HEX-05`.

Jedes dieser Fixtures ist ein Testprojekt, das nur die genannte Kante einführt. Erwarteter Befund: Exit `1` von
`architecture-check` (SPEC-121 Nr. 4) mit Regel-ID, Modul, Datei und verletzter Abhängigkeit (SPEC-075, SPEC-081);
ohne diesen Befund gilt das Fixture als fehlgeschlagen (SPEC-082).

### SPEC-279 — Hexagonale Struktur und Nachweis

Technische Ausführung der Randbedingung [LH-RB-02](lastenheft.md#lh-rb-02--hexagonale-architektur) (hexagonale
Architektur mit expliziten Driving und Driven Ports und Adaptern). Der Nachweis ist
[LH-QA-04](lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung); Durchsetzung und
Ausnahmen regelt [LH-QA-19](lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung). Das
Lastenheft nennt die Ports „Inbound“ und „Outbound“: Ein Driving Port ist ein Inbound Port, ein Driven Port ein
Outbound Port.

1. **Begriffe:**
   - **Kern:** die generischen Module des BLF (`blf-api`, `blf-model`, `blf-rules`, `blf-engine`, `blf-process`,
     `blf-catalog`, `blf-security`, SPEC-061); er enthält die Domain (reine Fachregeln, Invarianten) und kennt kein IAM.
   - **Anwendungsschicht:** Use Cases und Port-Verträge auf dem Kern; im BLF Teil der Kern-Module, im IAM die
     Fachmodule `open-iam-identity`, `open-iam-access`, `open-iam-governance` und `open-iam-provisioning` über
     `open-iam-api` (SPEC-110).
   - **Hexagon:** Kern und Anwendungsschicht zusammen; seine Grenze nach außen bilden ausschließlich Ports.
   - **Driving Port:** Schnittstelle der Anwendungsschicht, über die ein Aufrufer einen Use Case auslöst
     (`BusinessLogicRuntime`, SPEC-033; die Use-Case-Verträge von `open-iam-api`).
   - **Driven Port:** Schnittstelle, die Kern oder Anwendungsschicht für Technik und Zielsysteme verlangen und selbst
     besitzen: Persistenz, Messaging, Audit, Observability, Policy, `PseudonymKeyProvider`, `PseudonymVault`,
     `DeletionLogArchive`, `SecretProvider` (SPEC-095 f)) und `ProvisioningTarget`; für jeden gelten die
     Port-Contract-Fixtures (SPEC-078).
   - **Driving Adapter:** übersetzt einen Transport in den Aufruf eines Driving Ports: REST, gRPC, Consumer und Worker
     (SPEC-034), darunter der OIDC-Adapter (SPEC-091).
   - **Driven Adapter:** setzt einen Driven Port mit einer Technik oder einem Zielsystem um: Persistenz, Messaging,
     Telemetrie-Export und die Connectoren (SPEC-150).
   - **Komposition:** verdrahtet Adapter mit Ports (SPEC-101, SPEC-110); sie ist die einzige Stelle, die beide Seiten
     kennt, und enthält keine Fachregel (SPEC-035).
2. **Abbildung auf die Module** (SPEC-107, SPEC-110); jedes Modul der Matrizen hat genau eine Hauptrolle:

   | Rolle | Module |
   |---|---|
   | Kern | `blf-api`, `blf-model`, `blf-rules`, `blf-engine`, `blf-process`, `blf-catalog`, `blf-security` |
   | Anwendungsschicht der IAM-Module | `open-iam-api`, `open-iam-identity`, `open-iam-access`, `open-iam-governance`, `open-iam-provisioning` (mit dem Port `ProvisioningTarget`) |
   | Driving Adapter | `blf-security-oidc` |
   | Driven Adapter | `blf-persistence-jdbc`, `blf-messaging-kafka`, `blf-observability-otel`, die Artefakte `open-iam-connector-*` (SPEC-150) |
   | Komposition | `blf-runtime-embedded`, `blf-runtime-distributed`, `open-iam-runtime-embedded`, `open-iam-runtime-distributed`, `open-iam-server`, `blf-spring-boot-starter`, die Komposition der Anwendung und die Referenzanwendung (SPEC-283) |
   | Betriebswerkzeug außerhalb des Hexagons | `blf-schema-app` (SPEC-269) |
   | Deklaration ohne Rolle im Hexagon | Typmodule und `open-iam-identity-types`, `open-iam-access-types`, `open-iam-provisioning-types` (SPEC-253 Nr. 1, SPEC-110) |
   | Ohne Laufzeitrolle | `blf-testing`, `blf-bom`, `open-iam-bom` |

   Ein Modul ohne Rolle in dieser Tabelle ist ein Fehler des Prüfaufbaus (Exit `2`, SPEC-121 Nr. 4).

   - a) **Zweite Rolle je Paket:** Klassen einer anderen Rolle als der Hauptrolle liegen in einem eigenen Paket unter
     dem Basispaket des Moduls, `adapter.driving` für einen Driving Adapter, `adapter.driven` für einen Driven Adapter.
     Die Regeln nach Nr. 3 gelten je Paket nach dessen Rolle, der Rest des Moduls folgt der Hauptrolle; eine Kante von
     der Hauptrolle in ein solches Paket gilt wie eine Kante zu einem Adapter (`HEX-01`), außer bei der Hauptrolle
     Komposition.
   - b) Module mit zweiter Rolle (geschlossene Menge; ein weiteres ist eine Änderung dieser Tabelle):

     | Modul | Hauptrolle | Paket der zweiten Rolle |
     |---|---|---|
     | `open-iam-identity` | Anwendungsschicht | `adapter.driving`: Worker der Zeitsteuerung des Lebenszyklus (SPEC-226) |
     | `blf-messaging-kafka` | Driven Adapter | `adapter.driving`: Consumer der Ereignisse (SPEC-094) |
     | `blf-runtime-distributed` | Komposition | `adapter.driven`: Adapter des Prozess-Ports für Temporal (SPEC-187 Nr. 4) |
     | `open-iam-server` | Komposition | `adapter.driving`: REST-Driving-Adapter (SPEC-129) |

   - c) Ein Paket `adapter.driving` oder `adapter.driven` in einem Modul, das die Tabelle unter b) nicht nennt, ist ein
     Befund des `architecture-check` (`HEX-01`).
3. **Regeln:** Die Menge ist geschlossen; eine weitere Regel ist eine Änderung dieser Spezifikation (SPEC-121 Nr. 1).
   Die Regel-ID ist die `ruleId` des Architecture Rule Record (SPEC-075).

   | ruleId | Regel | Festlegung |
   |---|---|---|
   | `HEX-01` | Abhängigkeitsrichtung | Jede Abhängigkeit zeigt nach innen: Driving Adapter zu Driving Port, Anwendungsschicht zu Domain und Driven Port, Driven Adapter zu Driven Port. Keine Kante führt von Kern oder Anwendungsschicht zu einem Adapter, weder direkt noch transitiv, auf Gradle-Ebene und im Bytecode. |
   | `HEX-02` | Keine Technik im Hexagon | Kern und Anwendungsschicht importieren weder Framework noch Client-Bibliothek eines Zielsystems, Datenbanktreiber, Messaging-Client oder Telemetrie-Client (SPEC-061, SPEC-076); technische Wirkung entsteht nur über Driven Ports. |
   | `HEX-03` | Driving Adapter nur über Driving Ports | Ein Driving Adapter ruft nur Driving Ports auf und bildet Transport-DTOs ab; er kennt keinen Driven Adapter und keine Technik eines solchen. |
   | `HEX-04` | Driven Adapter implementieren Driven Ports | Ein Driven Adapter implementiert Driven Ports und nutzt Ports, Domain-Typen und die Technik seines Ziels; er kennt keinen Driving Adapter. Ein Connector hängt nur auf `ProvisioningTarget` und veröffentlichte Ports (SPEC-150 Nr. 1). |
   | `HEX-05` | Ports gehören der Innenseite | Ein Port ist in einem Kern-Modul oder in dem IAM-Modul seiner Fachlichkeit deklariert, nie in einem Adaptermodul; ein Adaptermodul exportiert keine Schnittstelle, die ein anderes Modul implementiert oder aufruft. `ProvisioningTarget` liegt in `open-iam-provisioning`, nicht im Kern (SPEC-093). |
   | `HEX-06` | Adapter ohne Fachentscheidung | Adapter übersetzen und setzen Technik um; sie treffen keine kundenspezifische fachliche Entscheidung (SPEC-035). |

4. **Nachweis von [LH-RB-02](lastenheft.md#lh-rb-02--hexagonale-architektur):** Jede Regel hat eine Prüfung und einen
   Bericht; die Fixtures sind Teil von SPEC-082. Das Gate `architecture-check` (SPEC-076) liefert JUnit XML und JSON
   mit Regel-ID, Modul, Datei und verletzter Abhängigkeit (SPEC-081).

   | Regel | Prüfung | Fixtures | Bericht |
   |---|---|---|---|
   | `HEX-01` | Gradle-Projektkanten, Bytecode- und Importprüfung des `architecture-check` | `ARCH-NEG-14`, `ARCH-NEG-02` | `architecture-check` |
   | `HEX-02` | Importverbote des `architecture-check` für den Kern und die IAM-Fachmodule | `ARCH-NEG-01`, `ARCH-NEG-08`, `ARCH-NEG-10` | `architecture-check` |
   | `HEX-03` | Importprüfung der Driving Adapter | `ARCH-NEG-15` | `architecture-check` |
   | `HEX-04` | Importprüfung der Driven Adapter | `ARCH-NEG-16` | `architecture-check` |
   | `HEX-05` | Prüfung des Orts der Port-Deklaration und der Modulkanten | `ARCH-NEG-17`, `ARCH-NEG-09` | `architecture-check` |
   | `HEX-06` | Importprüfung (SPEC-035), Port-Contracts (SPEC-078) und fachliches Review | `ARCH-NEG-07`, `ARCH-NEG-03`, `ARCH-NEG-04` | `architecture-check`, `contract-test` |

5. **Randformen:** Die Typmodule unterliegen den Regeln für Typmodule (`ARCH-NEG-12`, SPEC-076), das Betriebswerkzeug
   `blf-schema-app` der Regel `ARCH-NEG-13`; der Port `SchemaMigrationRunner` (SPEC-281) gehört diesem Betriebswerkzeug,
   und eine Runner-Bibliothek enthält keine Geschäftslogik. `HEX-05` und `ARCH-NEG-17` betreffen Schnittstellen, die
   Kern, Anwendungsschicht oder ein anderer Adapter implementiert oder aufruft. Die öffentlichen Klassen, über die
   `blf-schema-app` und die Kompositionsmodule einen Adapter nutzen, sind kein Port: die Ableitung der Schemadatei und
   die Prüfung des Versionszeichens in `blf-persistence-jdbc` (SPEC-256, SPEC-257 Nr. 5) und die Verdrahtung der Adapter
   (SPEC-101); sie sind Klassen, keine Schnittstellen, die ein anderes Modul implementiert. Test-Fixtures führen keine
   produktive Abhängigkeitskante ein (SPEC-061). Eine Ausnahme von einer Regel `HEX-nn` ist eine Architektur-Ausnahme
   nach SPEC-080.

### SPEC-203 — Leistungs-, Skalierungs- und Wiederherstellungsmessung
Technische Ausführung von [LH-QA-05](lastenheft.md#lh-qa-05--api-performance),
[LH-QA-06](lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) und
[LH-QA-08](lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit).
1. **Leistung:** `make performance-test` fährt das Lastprofil `PERF_LOAD_PROFILE` (SPEC-189) in der Umgebung
   `PERF_TEST_ENVIRONMENT` (SPEC-188) gegen die Referenzanwendung und gegen jedes ausgelieferte
   Betriebsadapter-Artefakt. Authentisierung (SPEC-091), Policy-Prüfung (SPEC-126) und Audit mit Kette (SPEC-123,
   einschließlich der Prüfpunkte nach SPEC-222) sind im Lastpfad aktiv. Die Appends serialisieren je Installation am
   Kettenkopf bis zum Commit; die Obergrenze der Append-Rate ist der Kehrwert der Commit-Latenz der Persistenz, und der
   Bericht nennt die gemessene Commit-Latenz und die Wartezeit am Kettenkopf. Der Bericht (JSON und JUnit XML) nennt je
   Operationsart p50, p95 und p99, die Fehlerrate, Commit, Artefakt-Digest und Umgebung; Fehler zählen mit ihrer Dauer
   in die Perzentile. Die Zielwerte sind `API_READ_P95_MS` (SPEC-284) für das Lesen und `API_MUTATION_P95_MS` (SPEC-285)
   für die Mutation; ein p95 ab dem Zielwert ist `FAIL` (Exit 1), ein nicht ausführbarer Lauf `ERROR` (Exit 2, SPEC-121
   Nr. 4). Im Embedded-Betrieb weist der Bericht die Messwerte der Referenzanwendung als Referenzmessung aus.
2. **Skalierung:** Derselbe Datensatz wird mit einem und mit zwei Workern verarbeitet (10.000 Recalculation-Jobs) mit
   aktiver Audit-Kette (SPEC-123; jeder zurückgeschriebene Command erzeugt ein Audit-Ereignis, und die serielle
   Append-Zeit ist ein Anteil, den kein zusätzlicher Worker verkürzt; der Bericht nennt ihn); je Konfiguration fünf
   Läufe, verglichen wird der Median. Die Quote muss mindestens `SCALING_MIN_SPEEDUP` (SPEC-190) erreichen; eine
   Ergebnisabweichung oder eine doppelte wirksame Änderung ist `FAIL`.
3. **Provisionierungsdauer:** Gemessen wird die Zeit vom Commit eines Provisionierungsauftrags bis zum ersten Aufruf des
   Connectors am Fake-Zielsystem (SPEC-205), lesend oder schreibend, im Lastprofil `PERF_LOAD_PROFILE` (SPEC-189); ein
   Auftrag, dessen Sollzustand bereits erreicht ist, hat denselben Messpunkt. Ausgewiesen werden das 95. Perzentil und
   der Anteil der Mutationen, die einen Auftrag erzeugen (Berichtsfeld `provisioningShare`; nach `PERF_LOAD_PROFILE`
   jede zehnte); Aufträge, die vor dem Zielaufruf enden (Rechtegrenze, nicht verwaltetes Zielobjekt), gehen nicht in die
   Messung ein, Aufträge mit scheiterndem ersten Aufruf zählen mit ihrer Dauer bis zu diesem Aufruf. Ein Wert ab 60 s
   (Zielwert von [LH-QA-06](lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)) ist `FAIL` (Exit 1), ein
   nicht ausführbarer Lauf `ERROR` (Exit 2).
4. **Wiederherstellung:** Die Persistenz (PostgreSQL) wird durch ein Basis-Backup und kontinuierliche WAL-Archivierung
   gesichert; die Archivierung erzwingt spätestens nach `WAL_ARCHIVE_TIMEOUT` (SPEC-211, `archive_timeout` bzw. eine
   gleichwertige Streaming-Replikation) die Archivierung des laufenden Segments.
   - a) Der Restore-Test in einer isolierten Umgebung mit dem Datenumfang von `PERF_LOAD_PROFILE` (SPEC-189) simuliert
     den Totalausfall der Datenhaltung und misst das Recovery Point Objective (Abstand zwischen der letzten bestätigten
     Mutation vor dem Abbruch und dem letzten wiederhergestellten Stand) und das Recovery Time Objective (Zeit vom
     Beginn der Wiederherstellung bis zur bestätigten Konsistenzprüfung von Objekten, Schemaversionen, Outbox, Audit und
     Aufträgen).
   - b) Ein RPO über 5 Minuten oder ein RTO über 1 Stunde (Zielwerte von
     [LH-QA-08](lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) ist `FAIL` (Exit 1), ein nicht ausführbarer
     Lauf `ERROR` (Exit 2).
   - c) Nach dem Restore werden Outbox-Ereignisse mindestens einmal erneut zugestellt, und die Empfänger deduplizieren
     (SPEC-026, SPEC-094); Datenverlust entsteht nur in der Datenbank. In der Embedded Runtime legt das Framework Backup
     und Restore nicht fest.
   - d) Der Restore-Test führt nach der Wiederherstellung die Schritte nach SPEC-222 Nr. 5 aus (`recordRestore`,
     Löschprotokoll, `verifyChain`) und prüft:
     - (a) **Prüfpunkt im Verlustfenster:** Zwischen dem letzten gesicherten Stand und dem Abbruch ist mindestens ein
       Prüfpunkt entstanden und liegt im Verlustfenster; die Prüfung nach dem Restore meldet `RESTORE_GAP` (`NOTICE`)
       und keinen Befund `MANIPULATION`, das Ereignis `AUDIT_RESTORE` und ein neuer Prüfpunkt mit `gap` sind vorhanden,
       und die `sequence` des neuen Prüfpunkts kollidiert nicht mit einem verlorenen;
     - (b) **Manipulation neben der Lücke:** Wird nach dem Restore ein Ereignis außerhalb der Lücke entfernt, meldet die
       Prüfung `CHAIN_BROKEN`;
     - (c) **Löschung nach dem Stand der Sicherung:** Eine nach dem Stand der Sicherung gelöschte Entität ist nach dem
       Restore und der Wiederanwendung des Löschprotokolls (SPEC-125) nicht mehr vorhanden, und ein Payload-Scanner
       findet ihre synthetischen Personendaten weder im Objektspeicher noch in Versionshistorie, Ereignissen und
       Aufträgen.
5. **Verfügbarkeit:** Der Betreiber wertet minütliche Bereitschaftsprüfungen des Betriebsadapters je Kalendermonat aus;
   eine Minute gilt als verfügbar, wenn der Bereitschaftsendpunkt, der Datenhaltung und Kern einbezieht, erfolgreich
   antwortet. Zeiten des Totalausfalls der Datenhaltung (dafür gilt das RTO) und angekündigte Wartung zählen nicht.
   Abnahmefähig ist der Nachweis durch einen Probebetrieb über mindestens einen Kalendermonat mit Messprotokoll;
   unterschreitet er 99,9 % ([LH-QA-08](lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)), ist die Abnahme
   verweigert. Der Nachweis entsteht im (Probe-)Betrieb und ist kein Gate-Lauf.

### SPEC-204 — Usability-Prüfung
Technische Ausführung von [LH-QA-31](lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen).
1. **Quickstart:** Mindestens drei Entwickler, die nicht zum Projektteam gehören, bauen je ausgehend von einem leeren
   Projekt mit der veröffentlichten Dokumentation den Quickstart. Das Protokoll
   `QuickstartRun { runId, participantIndependent, startedAt, finishedAt, outcome }` je Lauf liegt im Release-Nachweis;
   die Messung ist erfüllt, wenn der Median der Dauer der Läufe mit `participantIndependent = true` höchstens 30 Minuten
   beträgt.
2. **Fehlerkatalog:** `make usability-check` prüft, dass jeder Fehlercode der Tabellen in diesem Dokument (SPEC-009 bis
   SPEC-048, SPEC-120, SPEC-139) ein englischer Bezeichner ist (Muster `[A-Z][A-Z0-9_]*`) und eine Hinweiskennung
   (`hint`) trägt; eine Fehlerantwort trägt Code und Hinweis (SPEC-129). Zusätzlich prüft das Target per
   Quelltextprüfung, dass jede Fehlerstelle der Library ihren Fehler über das Fehlercode-Register erzeugt. Die
   Gegenprobe ist ein Fixture mit einem Code ohne Hinweis und ein Fixture mit einer Fehlerstelle ohne registrierten
   Code, die die Prüfung fehlschlagen lassen.

### SPEC-280 — Rückverfolgbarkeit Lastenheft → Spezifikation

Die Tabelle ordnet jede im Lastenheft definierte Kennung den Abschnitten zu, die sie technisch ausführen, und nennt
den prüfenden Nachweis. Sie ist eine Zuordnung und fügt keine Anforderung hinzu.

1. Jede im Lastenheft definierte Kennung steht genau einmal in der Tabelle; eine zurückgezogene Kennung ist als
   „zurückgezogen“ geführt.
2. Der Nachweis nennt, womit geprüft wird: ein Gate (`make`-Ziel), ein E2E-Szenario oder eine Szenarioreihe, ein Fall
   des Security-Testkatalogs (SPEC-057) oder eine Inspektion, das ist ein Review ohne maschinellen Lauf.
3. Die vierte Spalte gehört zu SPEC-283: Sie nennt das Szenario oder Gate, mit dem die Referenzanwendung die Funktion im
   E2E belegt, und hinter dem Pfeil das Berichtsfeld. Ein „—“ heißt, dass die Kennung keine Funktion der laufenden
   Anwendung beschreibt; „ausgenommen“ steht nur bei den Funktionen, die nach
   [LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) allein externe Consumer-Anwendungen belegen
   (SPEC-283 Nr. 3).

| Kennung | Umsetzende Abschnitte | Nachweis | Referenzanwendung (SPEC-283) |
|---|---|---|---|
| [LH-FA-01](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) | [LH-FA-01.a](#lh-fa-01a--typregistrierung-und-snapshot-ableitung), [SPEC-253](#spec-253--typdeklaration-und-registrierung), [SPEC-254](#spec-254--datentypen-und-typabbildung), [SPEC-255](#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie), [SPEC-256](#spec-256--persistenzschema-ableitung-der-schemadatei), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts) | `make schema-check` (SPEC-266), SCHEMA-E2E (SPEC-258), `ARCH-NEG-12` (SPEC-082) | SCHEMA-E2E-001, SCHEMA-E2E-002, SCHEMA-E2E-007, SCHEMA-E2E-008, SCHEMA-E2E-009, SCHEMA-E2E-020 bis SCHEMA-E2E-022, SCHEMA-E2E-027 (SPEC-258) → `schemaCoverage` |
| [LH-FA-02](lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | [LH-FA-02.a](#lh-fa-02a--objektänderung), [SPEC-026](#spec-026--unitofwork-und-outbox), [SPEC-125](#spec-125--relationen-und-löschen), [SPEC-126](#spec-126--zugriffsentscheidung-und-geschützte-attribute), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-222](#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel) | E2E-006, E2E-007, E2E-011, E2E-012 (SPEC-085), PROV-E2E-011 (SPEC-155), Restore-Test (SPEC-203 Nr. 4 (c)), PSEUDO-E2E-012 (SPEC-242), SEC-11 (SPEC-057), `make architecture-check` (SPEC-022), `make test` (SPEC-024) | E2E-006, E2E-007, E2E-011, E2E-012 (SPEC-085) → `status`; PROV-E2E-011 (SPEC-155) → `connectorDelivery` |
| [LH-FA-03](lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | [LH-FA-03.a](#lh-fa-03a--recalculation), [SPEC-004](#spec-004--recalculation-job), [SPEC-027](#spec-027--regelpaket), [SPEC-291](#6-externe-verträge), [SPEC-213](#3-defaults-und-konstanten), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-011](#4-fehler-codes-und-logging-felder) | E2E-002 (SPEC-085), `make test` (SPEC-024), E2E-005, E2E-018 (SPEC-085), SEC-07, SEC-07E (SPEC-057), `make rule-package-check` (SPEC-038) | E2E-002, E2E-005, E2E-018 (SPEC-085) → `status` |
| [LH-FA-04](lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | [LH-FA-04.a](#lh-fa-04a--prozessausführung), [SPEC-005](#spec-005--prozessdefinition), [SPEC-124](#spec-124--prozessinstanz), [SPEC-186](#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition), [SPEC-214](#3-defaults-und-konstanten), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts) | E2E-004 (SPEC-085), `make test` (SPEC-024), E2E-005, E2E-013 (SPEC-085) | E2E-004, E2E-005, E2E-013 (SPEC-085) → `status` |
| [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) | [LH-FA-05.a](#lh-fa-05a--provisionierung), [SPEC-093](#spec-093--provisioning-port-und-mapping), [SPEC-094](#spec-094--outbox-wiederholung-und-konvergenz), [SPEC-119](#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen), [SPEC-137](#spec-137--gemeinsamer-connector-vertrag), [SPEC-138](#spec-138--externe-kennung-abgleichsmerkmal-vorab-abgleich-und-verifikation), [SPEC-212](#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-141](#spec-141--zugangsdaten-transportabsicherung-und-redaction), [SPEC-182](#3-defaults-und-konstanten), [SPEC-067](#spec-067--sbom-manifest-und-artefaktzuordnung), [SPEC-121](#spec-121--geschlossene-mengen-und-ergebnisstatus), [SPEC-202](#spec-202--rollen-und-freigaben) | `PROV-E2E` (SPEC-155) und die Integrations-E2E der Ziele (SPEC-117, SPEC-151 bis SPEC-154), SEC-15, SEC-18 (SPEC-057), SEC-17 (SPEC-057), `make operator-guide-check` (SPEC-067), Abgleich der Lieferumfang-Erklärung mit dem Release-Manifest im Release-Gate (SPEC-067, SPEC-121 Nr. 5, SPEC-202 Nr. 7) | LC-E2E-001 bis LC-E2E-014 gegen das Fake-Zielsystem (SPEC-234), PROV-E2E-001 bis PROV-E2E-011 je ausgeliefertem Connector (SPEC-155 Nr. 6) → `lifecycleCoverage`, `connectorDelivery` |
| [LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | [LH-FA-06.a](#lh-fa-06a--autorisierung-und-audit), [SPEC-123](#spec-123--audit-ereignis), [SPEC-126](#spec-126--zugriffsentscheidung-und-geschützte-attribute), [SPEC-222](#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel), [SPEC-192](#3-defaults-und-konstanten) | SEC-01, SEC-03, SEC-13 (a) bis (h), SEC-29 (SPEC-057), E2E-006, E2E-009 (SPEC-085), Restore-Test (SPEC-203 Nr. 4) | E2E-006, E2E-009 (SPEC-085), SEC-01, SEC-03, SEC-13, SEC-29 (SPEC-057), Restore-Test (SPEC-203 Nr. 4) → `status`, Bericht des Security-Gates (SPEC-055) |
| [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration) | [LH-FA-07.a](#lh-fa-07a--schema-migration), [SPEC-255](#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie), [SPEC-257](#spec-257--migrationsablauf-und-nachweise), [SPEC-270](#spec-270--veröffentlichung-und-nachladen-ohne-neustart), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts) | SCHEMA-E2E (SPEC-258), `make schema-check` (SPEC-266) | SCHEMA-E2E-003, SCHEMA-E2E-004, SCHEMA-E2E-005, SCHEMA-E2E-019, SCHEMA-E2E-024, SCHEMA-E2E-028 bis SCHEMA-E2E-031 (SPEC-258) → `schemaCoverage` |
| [LH-FA-08](lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) | [LH-FA-08.a](#lh-fa-08a--api-versionierung), [§6](#6-externe-verträge) Externe Verträge, [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-003](#spec-003--domain-event), [SPEC-020](#6-externe-verträge) | E2E-016 (SPEC-085), `make api-compatibility-check` (SPEC-065), `make test` (SPEC-024) | E2E-016 (SPEC-085) → `status` |
| [LH-FA-09](lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) | [LH-FA-09.a](#lh-fa-09a--framework-als-embedded-library), [SPEC-033](#spec-033--embedded-driving-port), [SPEC-061](#spec-061--modul-abhängigkeitsregeln), [SPEC-107](#spec-107--blf-modulmatrix) | `make architecture-check` (SPEC-022), E2E-001 bis E2E-010 mit Beispieldomäne ohne IAM-Bezug (SPEC-085), `make api-compatibility-check`, `make consumer-smoke` (SPEC-065), `make conformance-check` (SPEC-036) | E2E-001 bis E2E-010 mit Beispieldomäne ohne IAM-Bezug (SPEC-085) → `status` |
| [LH-FA-10](lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) | [LH-FA-10.a](#lh-fa-10a--transaktionaler-monolith), [SPEC-026](#spec-026--unitofwork-und-outbox), [SPEC-101](#spec-101--embedded-bootstrap), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-283](#spec-283--funktionsnachweis-durch-die-referenzanwendung) | `make embedded-smoke` (SPEC-037), E2E-005 und E2E-017 (SPEC-085) | E2E-005 und E2E-017 (SPEC-085) → `status` |
| [LH-FA-11](lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-betriebsadapter) | [LH-FA-11.a](#lh-fa-11a--betriebsmodell-konformität), [SPEC-028](#spec-028--konformitätsfixture), [SPEC-121](#spec-121--geschlossene-mengen-und-ergebnisstatus) | `make conformance-check` (SPEC-036), `make e2e-conformance` (SPEC-088) | `make e2e-conformance` (SPEC-088) → `normalizedResultDigest` (SPEC-089) |
| [LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) | [LH-FA-12.a](#lh-fa-12a--autoritativer-business-logic-catalog), [SPEC-027](#spec-027--regelpaket), [SPEC-029](#spec-029--decision-trace), [SPEC-035](#spec-035--geschäftslogik-verbot-in-adaptern), [SPEC-025](#spec-025--framework-api-und-runtime) | `make rule-package-check` (SPEC-038), E2E-003, E2E-008, E2E-019 (SPEC-085), `ARCH-NEG-07` (SPEC-082) | E2E-003, E2E-008, E2E-019 (SPEC-085) → `status` |
| [LH-FA-13](lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling) | [LH-FA-13.a](#lh-fa-13a--versioniertes-threat-model-und-review-gate), [SPEC-039](#spec-039--threat-record), [SPEC-040](#spec-040--security-impact-record), [SPEC-112](#spec-112--threat-model-scope-assets-datenflüsse-und-trust-boundaries), [SPEC-113](#spec-113--stride-risikoregister) | `make threat-model-check` (SPEC-049) | — (Prozess) |
| [LH-FA-14](lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) | [LH-FA-14.a](#lh-fa-14a--sicherer-regelpaket-lifecycle), [SPEC-027](#spec-027--regelpaket), [SPEC-041](#spec-041--regelpaket-freigabenachweis), [SPEC-185](#3-defaults-und-konstanten) | SEC-02, SEC-06 (SPEC-057), E2E-003, E2E-008 (SPEC-085), `make rule-package-check` (SPEC-038) | E2E-003, E2E-008 (SPEC-085), SEC-02, SEC-06 (SPEC-057) → `status`, Bericht des Security-Gates (SPEC-055) |
| [LH-FA-15](lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) | [LH-FA-15.a](#lh-fa-15a--security-enforcement), [SPEC-042](#spec-042--security-context), [SPEC-043](#spec-043--engine-limits), [SPEC-047](#4-fehler-codes-und-logging-felder), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-267](#spec-267--tls-profil-der-transportabsicherung), [SPEC-276](#3-defaults-und-konstanten), [SPEC-277](#3-defaults-und-konstanten), [SPEC-293](#3-defaults-und-konstanten), [SPEC-052](#spec-052--security-test-harness-und-orakel), [SPEC-202](#spec-202--rollen-und-freigaben) | SEC-01, SEC-03, SEC-05 (a) bis (f), SEC-07, SEC-09, SEC-17 (SPEC-057), `make security-negative-test` (SPEC-050), Bericht `tlsDeviations` (SPEC-155 Nr. 4) | SEC-01, SEC-03, SEC-05, SEC-09, SEC-17 (SPEC-057) → Bericht des Security-Gates (SPEC-055) |
| [LH-FA-16](lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) | [LH-FA-16.a](#lh-fa-16a--maven-modul--und-publikationsmodell), [SPEC-059](#spec-059--maven-artefaktkatalog-und-publikationsstatus), [SPEC-060](#spec-060--bom-inhalt-und-auflösungsregeln), [SPEC-107](#spec-107--blf-modulmatrix), [SPEC-108](#spec-108--publikationsinvarianten) | `make bom-check`, `make consumer-smoke` (SPEC-065) | — (Lieferung) |
| [LH-FA-17](lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) | [LH-FA-17.a](#lh-fa-17a--reproduzierbare-publikation-und-api-politik), [SPEC-059](#spec-059--maven-artefaktkatalog-und-publikationsstatus), [SPEC-062](#spec-062--publikationsmetadaten-und-supply-chain), [SPEC-063](#spec-063--abi--und-versionierungsvertrag), [SPEC-064](#spec-064--isolierte-verbraucher--und-conformance-tests), [SPEC-200](#3-defaults-und-konstanten) | `make publication-check`, `make api-compatibility-check` (SPEC-065) | — (Lieferung) |
| [LH-FA-18](lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release) | [LH-FA-18.a](#lh-fa-18a--sbom-release-vertrag), [SPEC-067](#spec-067--sbom-manifest-und-artefaktzuordnung), [SPEC-068](#spec-068--cyclonedx-sbom-vertrag), [SPEC-069](#spec-069--aggregierte-release-sbom) | `make sbom-check` (SPEC-073) | — (Lieferung) |
| [LH-FA-19](lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft) | [LH-FA-19.a](#lh-fa-19a--schwachstellen--lizenz--und-provenance-vertrag), [SPEC-070](#spec-070--vulnerability-license-policy), [SPEC-071](#spec-071--ausnahme--und-risikoakzeptanzvertrag), [SPEC-072](#spec-072--provenance-und-signatur) | `make supply-chain-check` (SPEC-073) | — (Lieferung) |
| [LH-FA-20](lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) | [LH-FA-20.a](#lh-fa-20a--architecture-fitness-functions), [SPEC-075](#spec-075--architecture-rule-record), [SPEC-076](#spec-076--modulgraph--und-dependency-inversion-check), [SPEC-077](#spec-077--solid-heuristik-und-review-record), [SPEC-111](#spec-111--solid-regelmatrix), [SPEC-279](#spec-279--hexagonale-struktur-und-nachweis) | `make architecture-check`, `make solid-check` (SPEC-081), `ARCH-NEG-01` bis `ARCH-NEG-17` (SPEC-082) | — (Gate) |
| [LH-FA-21](lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | [LH-FA-21.a](#lh-fa-21a--gemeinsame-port-contracts-und-abi-gate), [SPEC-078](#spec-078--port-contract-fixture), [SPEC-079](#spec-079--api-abi-kompatibilitätsvertrag) | `make contract-test`, `make api-compatibility-check` (SPEC-081) | — (Gate) |
| [LH-FA-22](lastenheft.md#lh-fa-22--end-to-end-tests-für-embedded-runtime-und-betriebsadapter) | [SPEC-083](#spec-083--e2e-szenarioformat), [SPEC-084](#spec-084--e2e-runner-und-orakel), [SPEC-085](#spec-085--verbindlicher-framework-e2e-katalog), [SPEC-086](#spec-086--testumgebung-und-runtime-matrix), [SPEC-089](#spec-089--e2e-reportvertrag) | `make e2e-embedded`, `make e2e-distributed`, `make e2e-conformance` (SPEC-088) | — (Gate) |
| [LH-FA-23](lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e) | [SPEC-085](#spec-085--verbindlicher-framework-e2e-katalog), [SPEC-087](#spec-087--asynchronität-fehler-und-recovery), [SPEC-088](#spec-088--ci-stufen-make-targets-und-exit-codes), [SPEC-090](#spec-090--abgrenzung-und-abnahme) | E2E-003, E2E-005 bis E2E-010 (SPEC-085), `make e2e-report` (SPEC-088) | E2E-003, E2E-005 bis E2E-010 (SPEC-085) → `status` |
| [LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung) | [SPEC-091](#spec-091--inbound-oidc-vertrauensgrenze), [SPEC-092](#spec-092--providerneutraler-securitycontext), [SPEC-134](#6-externe-verträge), [SPEC-171](#3-defaults-und-konstanten), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts) | Authentisierungs-Negativtests (SPEC-096), SEC-01, SEC-19, SEC-27, SEC-30 (SPEC-057), `make oidc-security-check` (SPEC-098), KC-E2E-002 (SPEC-117) | SEC-01, SEC-19, SEC-27, SEC-30 (SPEC-057, SPEC-053) → Bericht des Security-Gates (SPEC-055) |
| [LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-optionales-provisionierungsziel) | [SPEC-093](#spec-093--provisioning-port-und-mapping), [SPEC-095](#spec-095--berechtigungs--und-mandantengrenzen), [SPEC-133](#6-externe-verträge), [SPEC-220](#spec-220--keycloak-gegenstand-operationen-und-abgleich) | `KC-E2E` (SPEC-117, SPEC-097), SEC-15, SEC-17 (SPEC-057), `make keycloak-e2e-embedded` (SPEC-098), PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), `make operator-guide-check` (SPEC-067) | KC-E2E-001 bis KC-E2E-010 (SPEC-117) und PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6) bei ausgeliefertem Keycloak-Connector → `connectorDelivery` |
| [LH-FA-26](lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) | [SPEC-099](#spec-099--primärer-consumer-vertrag), [SPEC-100](#spec-100--iam-modulgrenzen), [SPEC-101](#spec-101--embedded-bootstrap), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts) | `make library-first-e2e` mit LIB-E2E-001 bis LIB-E2E-005 (SPEC-105, SPEC-118), `make dependency-check` (SPEC-106) | ausgenommen nach [LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme): LIB-E2E-001 bis LIB-E2E-003, LIB-E2E-005 der externen Consumer-Anwendungen (SPEC-105) → Bericht von `make library-first-e2e` |
| [LH-FA-27](lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-optionale-betriebsadapter) | [SPEC-102](#spec-102--optionale-server-distributed-komposition), [SPEC-103](#spec-103--iam-bom-und-publikation), [SPEC-104](#spec-104--api--abi--und-consumer-gates), [SPEC-110](#spec-110--iam-artefaktmatrix) | `make api-compatibility-check`, `make consumer-smoke` (SPEC-065), `make architecture-check` (SPEC-022), `make conformance-check` (SPEC-036), `make e2e-conformance` (SPEC-088), `make library-first-e2e` mit LIB-E2E-001 und LIB-E2E-004 (SPEC-105) | ausgenommen nach [LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme): LIB-E2E-001, LIB-E2E-004 der externen Consumer-Anwendungen (SPEC-105) → Bericht von `make library-first-e2e` |
| [LH-FA-28](lastenheft.md#lh-fa-28--scim-20-als-optionales-provisionierungsziel) | [SPEC-137](#spec-137--gemeinsamer-connector-vertrag), [SPEC-142](#spec-142--scim-operationen-abgleich-und-paginierung), [SPEC-143](#spec-143--scim-fehlerklassen), [SPEC-150](#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien) | `SCIM-E2E` (SPEC-151, SPEC-221), `make scim-e2e-embedded`, PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), SEC-14 bis SEC-18 (SPEC-057), `make operator-guide-check` (SPEC-067) | SCIM-E2E (SPEC-151) und PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6) bei ausgeliefertem SCIM-Connector → `connectorDelivery` |
| [LH-FA-29](lastenheft.md#lh-fa-29--ldap-als-optionales-provisionierungsziel) | [SPEC-137](#spec-137--gemeinsamer-connector-vertrag), [SPEC-144](#spec-144--ldap-operationen-abgleich-paginierung-und-verweise), [SPEC-145](#spec-145--ldap-fehlerklassen), [SPEC-150](#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien) | `LDAP-E2E` (SPEC-152), `make ldap-e2e-embedded`, PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), SEC-14 bis SEC-18 (SPEC-057), `make operator-guide-check` (SPEC-067) | LDAP-E2E (SPEC-152) und PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6) bei ausgeliefertem LDAP-Connector → `connectorDelivery` |
| [LH-FA-30](lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-optionale-provisionierungsziele) | [SPEC-137](#spec-137--gemeinsamer-connector-vertrag), [SPEC-146](#spec-146--cloud--und-infrastruktur-ziele-gegenstand-rechte-und-abgleich), [SPEC-147](#spec-147--cloud--und-infrastruktur-ziele-fehlerklassen), [SPEC-205](#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele), [SPEC-206](#spec-206--aws-genutzte-operationen-und-abdeckung-der-testumgebung), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts) | `CLOUD-E2E` (SPEC-153), `make cloud-e2e-embedded`, PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), SEC-14 bis SEC-18 (SPEC-057), `make operator-guide-check` (SPEC-067) | CLOUD-E2E (SPEC-153) und PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6) je ausgeliefertem Ziel → `connectorDelivery`, `operationCoverage` |
| [LH-FA-31](lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-optionales-provisionierungsziel) | [SPEC-137](#spec-137--gemeinsamer-connector-vertrag), [SPEC-148](#spec-148--jdbc-abbildung-anweisungen-transaktion-und-paginierung), [SPEC-149](#spec-149--jdbc-fehlerklassen) | `JDBC-E2E` (SPEC-154), `make jdbc-e2e-embedded`, PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), SEC-14 bis SEC-18 (SPEC-057), `make operator-guide-check` (SPEC-067) | JDBC-E2E (SPEC-154) und PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6) bei ausgeliefertem JDBC-Connector → `connectorDelivery` |
| [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | [SPEC-224](#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge), [SPEC-225](#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund), [SPEC-226](#spec-226--zeitgesteuerte-übergänge-und-löschfrist), [SPEC-227](#spec-227--audit-datenschutz-und-fehlerklassen-des-lebenszyklus), [SPEC-228](#6-externe-verträge), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-229](#3-defaults-und-konstanten) bis [SPEC-233](#3-defaults-und-konstanten), [SPEC-129](#spec-129--transportabbildung-der-fehlercodes) | `LC-E2E` mit LC-E2E-001 bis LC-E2E-014 (SPEC-234), `make lifecycle-e2e-embedded` (SPEC-234), SEC-20 bis SEC-22 (SPEC-057) | LC-E2E-001 bis LC-E2E-014 (SPEC-234) → `lifecycleCoverage` |
| [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | [SPEC-235](#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge), [SPEC-236](#spec-236--pseudonymizer-schlüsselbestand-und-tresor), [SPEC-237](#spec-237--verfahren-stabiles-und-rückführbares-pseudonym), [SPEC-238](#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen), [SPEC-239](#spec-239--rückführung), [SPEC-240](#spec-240--löschen-vernichten-und-restore), [SPEC-241](#spec-241--änderung-der-definition-migrationsläufe-und-schlüsselwechsel), [SPEC-253](#spec-253--typdeklaration-und-registrierung), [SPEC-256](#spec-256--persistenzschema-ableitung-der-schemadatei), [SPEC-252](#6-externe-verträge), [SPEC-287](#6-externe-verträge), [SPEC-288](#3-defaults-und-konstanten), [SPEC-292](#4-fehler-codes-und-logging-felder), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-243](#3-defaults-und-konstanten) bis [SPEC-248](#3-defaults-und-konstanten), [SPEC-129](#spec-129--transportabbildung-der-fehlercodes) | `PSEUDO-E2E` (SPEC-242), SEC-23 bis SEC-25 (SPEC-057), `make pseudonymization-e2e-embedded` (SPEC-242) | PSEUDO-E2E-001 bis PSEUDO-E2E-016 (SPEC-242) → `pseudonymizationCoverage` |
| [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) | [LH-FA-34.a](#lh-fa-34a--persistenzschema-aus-den-typen), [SPEC-256](#spec-256--persistenzschema-ableitung-der-schemadatei), [SPEC-257](#spec-257--migrationsablauf-und-nachweise), [SPEC-269](#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-281](#spec-281--port-schemamigrationrunner-und-vertragsprüfung), [SPEC-295](#spec-295--vertrag-des-skriptgenerators), [SPEC-282](#spec-282--referenzbestückung-der-schema-werkzeugkette), [SPEC-271](#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme), [SPEC-272](#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze), [SPEC-278](#3-defaults-und-konstanten), [SPEC-264](#3-defaults-und-konstanten) | `SCHEMA-E2E` (SPEC-258), `make schema-check` (SPEC-266), SEC-26 (SPEC-057), `make schema-e2e-embedded` (SPEC-258), SCHEMA-E2E-026 für den Plan (SPEC-258, SPEC-269 Nr. 2), `make contract-test` (SPEC-281 Nr. 3, SPEC-295 Nr. 5) | SCHEMA-E2E-002, SCHEMA-E2E-003, SCHEMA-E2E-005, SCHEMA-E2E-006, SCHEMA-E2E-010 bis SCHEMA-E2E-012, SCHEMA-E2E-017, SCHEMA-E2E-023 bis SCHEMA-E2E-026, SCHEMA-E2E-028 bis SCHEMA-E2E-032 (SPEC-258) → `schemaCoverage` |
| [LH-FA-35](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) | [LH-FA-35.a](#lh-fa-35a--schema-ohne-neustart-der-anwendung-veröffentlichen), [SPEC-269](#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle), [SPEC-270](#spec-270--veröffentlichung-und-nachladen-ohne-neustart), [SPEC-271](#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-281](#spec-281--port-schemamigrationrunner-und-vertragsprüfung), [SPEC-255](#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie), [SPEC-257](#spec-257--migrationsablauf-und-nachweise), [SPEC-273](#3-defaults-und-konstanten), [SPEC-202](#spec-202--rollen-und-freigaben), [SPEC-272](#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze) | `SCHEMA-E2E` (SPEC-258), SEC-28 (SPEC-057), `make schema-e2e-embedded` (SPEC-258), Kubernetes-Deployment-Smoke in `make e2e-distributed` (SPEC-088) | SCHEMA-E2E-013 bis SCHEMA-E2E-020 (SPEC-258): Veröffentlichung, laufende Auswertung, Nachladen, Reihenfolge, Wiederholung, Berechtigung, Expand und Contract, Typerweiterung → `schemaCoverage` |
| [LH-QA-01](lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) | [SPEC-186](#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition), [SPEC-121](#spec-121--geschlossene-mengen-und-ergebnisstatus), [SPEC-253](#spec-253--typdeklaration-und-registrierung) | `make rule-package-check` (SPEC-038), `make security-negative-test` (SPEC-050), E2E-014 (SPEC-085) | — |
| [LH-QA-02](lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) | [SPEC-026](#spec-026--unitofwork-und-outbox), [SPEC-087](#spec-087--asynchronität-fehler-und-recovery), [SPEC-094](#spec-094--outbox-wiederholung-und-konvergenz) | E2E-005 (SPEC-085), SEC-03, SEC-07, SEC-07E (SPEC-057) | — |
| [LH-QA-03](lastenheft.md#lh-qa-03--observability-und-datenschutz) | [SPEC-029](#spec-029--decision-trace), [SPEC-128](#spec-128--logfelder), [SPEC-131](#spec-131--trace--und-span-felder), [SPEC-132](#spec-132--telemetrie-export) | E2E-009 (SPEC-085), SEC-04 (SPEC-057), E2E-015 (SPEC-085) | — |
| [LH-QA-04](lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) | [SPEC-279](#spec-279--hexagonale-struktur-und-nachweis), [SPEC-076](#spec-076--modulgraph--und-dependency-inversion-check), [SPEC-022](#7-festlegungen-der-harness-werkzeuge) | `make architecture-check`, `ARCH-NEG-01` bis `ARCH-NEG-17` (SPEC-082) | — |
| [LH-QA-05](lastenheft.md#lh-qa-05--api-performance) | [SPEC-188](#3-defaults-und-konstanten), [SPEC-189](#3-defaults-und-konstanten), [SPEC-203](#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung) Nr. 1, [SPEC-284](#3-defaults-und-konstanten), [SPEC-285](#3-defaults-und-konstanten) | `make performance-test` (SPEC-203) | — |
| [LH-QA-06](lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) | [SPEC-190](#3-defaults-und-konstanten), [SPEC-203](#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung) Nr. 2 und Nr. 3 | `make performance-test` (SPEC-203) | — |
| [LH-QA-07](lastenheft.md#lh-qa-07--berechtigungsisolation) | [SPEC-126](#spec-126--zugriffsentscheidung-und-geschützte-attribute), [SPEC-095](#spec-095--berechtigungs--und-mandantengrenzen), [SPEC-042](#spec-042--security-context) | SEC-01, SEC-12, SEC-29 (SPEC-057), E2E-006, E2E-010 (SPEC-085) | — |
| [LH-QA-08](lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) | [SPEC-203](#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung) Nr. 4 und Nr. 5, [SPEC-211](#3-defaults-und-konstanten), [SPEC-222](#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel) | Restore-Test und Probebetrieb (SPEC-203) | — |
| [LH-QA-09](lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur) | [SPEC-101](#spec-101--embedded-bootstrap), [SPEC-033](#spec-033--embedded-driving-port), [SPEC-086](#spec-086--testumgebung-und-runtime-matrix) | `make embedded-smoke` (SPEC-037), `make e2e-embedded` (SPEC-088) | — |
| [LH-QA-10](lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität) | [SPEC-028](#spec-028--konformitätsfixture), [SPEC-084](#spec-084--e2e-runner-und-orakel), [SPEC-089](#spec-089--e2e-reportvertrag) | `make conformance-check` (SPEC-036), `make e2e-conformance` (SPEC-088) | — |
| [LH-QA-11](lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) | [SPEC-029](#spec-029--decision-trace), [SPEC-035](#spec-035--geschäftslogik-verbot-in-adaptern), [SPEC-027](#spec-027--regelpaket) | `make rule-package-check` (SPEC-038), `ARCH-NEG-07` (SPEC-082), E2E-002, E2E-008 (SPEC-085); die Abhängigkeitsanalyse ist die Zyklusfreiheit des `dependencyGraph` in `make rule-package-check` (SPEC-027, SPEC-038) | — |
| [LH-QA-12](lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) | [SPEC-049](#spec-049--security-review-gate), [SPEC-113](#spec-113--stride-risikoregister), [SPEC-114](#spec-114--security-review-prozess) | `make threat-model-check` (SPEC-049) | — |
| [LH-QA-13](lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) | [SPEC-123](#spec-123--audit-ereignis), [SPEC-193](#3-defaults-und-konstanten), [SPEC-222](#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel), [SPEC-027](#spec-027--regelpaket), [SPEC-041](#spec-041--regelpaket-freigabenachweis), [SPEC-185](#3-defaults-und-konstanten) | SEC-02, SEC-03, SEC-04, SEC-06, SEC-07, SEC-07E, SEC-13 (SPEC-057), E2E-008 (SPEC-085) | — |
| [LH-QA-14](lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) | [SPEC-043](#spec-043--engine-limits), [SPEC-047](#4-fehler-codes-und-logging-felder), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts) | SEC-05 (a) bis (f) (SPEC-057) | — |
| [LH-QA-15](lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) | [SPEC-061](#spec-061--modul-abhängigkeitsregeln), [SPEC-107](#spec-107--blf-modulmatrix), [SPEC-108](#spec-108--publikationsinvarianten) | `make architecture-check` und `make module-boundary-check` (SPEC-065), `ARCH-NEG-01`, `ARCH-NEG-02`, `ARCH-NEG-09`, `ARCH-NEG-10` (SPEC-082), `make conformance-check` (SPEC-036) mit Fixture P-06 (SPEC-066) | — |
| [LH-QA-16](lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität) | [SPEC-060](#spec-060--bom-inhalt-und-auflösungsregeln), [SPEC-063](#spec-063--abi--und-versionierungsvertrag), [SPEC-064](#spec-064--isolierte-verbraucher--und-conformance-tests), [SPEC-065](#spec-065--publikations--und-bom-gates) | `make bom-check`, `make consumer-smoke`, `make api-compatibility-check`, `make publication-check` (SPEC-065) | — |
| [LH-QA-17](lastenheft.md#lh-qa-17--sbom-vollständigkeit-und-rückverfolgbarkeit) | [SPEC-067](#spec-067--sbom-manifest-und-artefaktzuordnung), [SPEC-068](#spec-068--cyclonedx-sbom-vertrag), [SPEC-069](#spec-069--aggregierte-release-sbom), [SPEC-073](#spec-073--sbom-supply-chain-gates) | `make sbom-check` (SPEC-073), `SC`-Fälle (SPEC-116) | — |
| [LH-QA-18](lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) | [SPEC-070](#spec-070--vulnerability-license-policy), [SPEC-071](#spec-071--ausnahme--und-risikoakzeptanzvertrag), [SPEC-072](#spec-072--provenance-und-signatur), [SPEC-194](#3-defaults-und-konstanten), [SPEC-195](#3-defaults-und-konstanten), [SPEC-196](#3-defaults-und-konstanten), [SPEC-197](#3-defaults-und-konstanten), [SPEC-198](#3-defaults-und-konstanten) | `make supply-chain-check` (SPEC-073), SC-01 bis SC-11 (SPEC-116) | — |
| [LH-QA-19](lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) | [SPEC-080](#spec-080--architektur-ausnahmevertrag), [SPEC-081](#spec-081--ci-gates-und-reports), [SPEC-082](#spec-082--negative-architecture-fixtures) | `make architecture-check`, `ARCH-NEG-06` (SPEC-082) | — |
| [LH-QA-20](lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) | [SPEC-078](#spec-078--port-contract-fixture), [SPEC-079](#spec-079--api-abi-kompatibilitätsvertrag), [SPEC-064](#spec-064--isolierte-verbraucher--und-conformance-tests) | `make contract-test`, `make api-compatibility-check` (SPEC-081), `make consumer-smoke` (SPEC-065) | — |
| [LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) | [SPEC-083](#spec-083--e2e-szenarioformat), [SPEC-084](#spec-084--e2e-runner-und-orakel), [SPEC-088](#spec-088--ci-stufen-make-targets-und-exit-codes), [SPEC-089](#spec-089--e2e-reportvertrag), [SPEC-283](#spec-283--funktionsnachweis-durch-die-referenzanwendung) | `make e2e-embedded`, `make e2e-distributed`, `make e2e-report` (SPEC-088), Abdeckungsmatrix `functionCoverage` mit Gegenprobe (SPEC-283 Nr. 4) | — |
| [LH-QA-22](lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) | [SPEC-083](#spec-083--e2e-szenarioformat), [SPEC-084](#spec-084--e2e-runner-und-orakel), [SPEC-087](#spec-087--asynchronität-fehler-und-recovery) | `make e2e-conformance` (SPEC-088), E2E-005 (SPEC-085) | — |
| [LH-QA-23](lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion) | [SPEC-050](#spec-050--security-negativtests), [SPEC-096](#spec-096--authentisierungs--und-connector-negativtests), [SPEC-091](#spec-091--inbound-oidc-vertrauensgrenze), [SPEC-128](#spec-128--logfelder) | `make security-negative-test` (SPEC-050), SEC-01, SEC-04, SEC-09, SEC-12, SEC-15, SEC-19, SEC-27 (SPEC-057), Authentisierungs-Negativtests (SPEC-096), `make oidc-security-check` (SPEC-098), KC-E2E-006 (SPEC-117) | — |
| [LH-QA-24](lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) | [SPEC-097](#spec-097--keycloak-integrations-e2e), [SPEC-117](#spec-117--keycloak-integrations-e2e-szenarien-und-harness), [SPEC-220](#spec-220--keycloak-gegenstand-operationen-und-abgleich) | `KC-E2E` (SPEC-117), `make keycloak-e2e-embedded` | — |
| [LH-QA-25](lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung) | [SPEC-099](#spec-099--primärer-consumer-vertrag), [SPEC-101](#spec-101--embedded-bootstrap), [SPEC-105](#spec-105--library-first-e2e-oracle), [SPEC-106](#spec-106--dependency--sbom--und-security-gates) | `make library-first-e2e` mit LIB-E2E-001 und LIB-E2E-002 (SPEC-105), `make dependency-check` mit Gegenprobe (SPEC-106) | — |
| [LH-QA-26](lastenheft.md#lh-qa-26--wartbarkeit-iam-publikations--und-kompatibilitätsqualität) | [SPEC-103](#spec-103--iam-bom-und-publikation), [SPEC-104](#spec-104--api--abi--und-consumer-gates), [SPEC-106](#spec-106--dependency--sbom--und-security-gates), [SPEC-110](#spec-110--iam-artefaktmatrix), [SPEC-090](#spec-090--abgrenzung-und-abnahme) | `make api-compatibility-check`, `make consumer-smoke` (SPEC-065) an den Grenzen der BLF-Versionsspanne (SPEC-104), `make dependency-check` (SPEC-106), `make release-evidence-check` mit Gegenprobe (SPEC-090) | — |
| [LH-QA-27](lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e) | [SPEC-151](#spec-151--scim-integrations-e2e-szenarien), [SPEC-155](#spec-155--harness-gates-und-nachweise-der-zielfamilien), [SPEC-221](#spec-221--scim-testinstanz-und-konformitätslauf-der-integrations-e2e) | `SCIM-E2E` (SPEC-151), `make scim-e2e-embedded`, PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), `make operator-guide-check` (SPEC-067, SPEC-155 Nr. 8) | — |
| [LH-QA-28](lastenheft.md#lh-qa-28--reproduzierbare-ldap-integrations-e2e) | [SPEC-152](#spec-152--ldap-integrations-e2e-szenarien), [SPEC-155](#spec-155--harness-gates-und-nachweise-der-zielfamilien) | `LDAP-E2E` (SPEC-152), `make ldap-e2e-embedded`, PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), `make operator-guide-check` (SPEC-067, SPEC-155 Nr. 8) | — |
| [LH-QA-29](lastenheft.md#lh-qa-29--reproduzierbare-cloud--und-infrastruktur-integrations-e2e) | [SPEC-153](#spec-153--cloud--und-infrastruktur-integrations-e2e-szenarien), [SPEC-155](#spec-155--harness-gates-und-nachweise-der-zielfamilien), [SPEC-205](#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele), [SPEC-206](#spec-206--aws-genutzte-operationen-und-abdeckung-der-testumgebung) | `CLOUD-E2E` (SPEC-153), `make cloud-e2e-embedded`, PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), `make operator-guide-check` (SPEC-067, SPEC-155 Nr. 8) | — |
| [LH-QA-30](lastenheft.md#lh-qa-30--reproduzierbare-datenbank-integrations-e2e) | [SPEC-154](#spec-154--jdbc-integrations-e2e-szenarien), [SPEC-155](#spec-155--harness-gates-und-nachweise-der-zielfamilien) | `JDBC-E2E` (SPEC-154), `make jdbc-e2e-embedded`, PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), `make operator-guide-check` (SPEC-067, SPEC-155 Nr. 8) | — |
| [LH-QA-31](lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen) | [SPEC-204](#spec-204--usability-prüfung), [SPEC-129](#spec-129--transportabbildung-der-fehlercodes) | `make usability-check` und Quickstart-Läufe (SPEC-204) | — |
| [LH-QA-32](lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) | [SPEC-224](#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge), [SPEC-234](#spec-234--lebenszyklus-e2e-szenarien-und-gates), [SPEC-226](#spec-226--zeitgesteuerte-übergänge-und-löschfrist), [SPEC-227](#spec-227--audit-datenschutz-und-fehlerklassen-des-lebenszyklus), [SPEC-205](#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele) | `LC-E2E` (SPEC-234), `make lifecycle-e2e-embedded`, `make lifecycle-e2e-distributed`, `make lifecycle-e2e-report` (SPEC-234), SEC-21 (SPEC-057) | — |
| [LH-QA-33](lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e) | [SPEC-235](#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge), [SPEC-242](#spec-242--pseudonymisierungs-e2e-szenarien-und-gates), [SPEC-239](#spec-239--rückführung), [SPEC-240](#spec-240--löschen-vernichten-und-restore), [SPEC-205](#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele) | `PSEUDO-E2E` mit PSEUDO-E2E-001 bis PSEUDO-E2E-016 (SPEC-242), `make pseudonymization-e2e-embedded`, `make pseudonymization-e2e-distributed`, `make pseudonymization-e2e-report` (SPEC-242), SEC-23 bis SEC-25 einschließlich SEC-23 (d) (SPEC-057) | — |
| [LH-QA-34](lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration) | [SPEC-256](#spec-256--persistenzschema-ableitung-der-schemadatei), [SPEC-257](#spec-257--migrationsablauf-und-nachweise), [SPEC-258](#spec-258--schema-e2e-szenarien-und-gates), [SPEC-281](#spec-281--port-schemamigrationrunner-und-vertragsprüfung), [SPEC-295](#spec-295--vertrag-des-skriptgenerators), [SPEC-253](#spec-253--typdeklaration-und-registrierung), [SPEC-255](#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie), [SPEC-259](#3-defaults-und-konstanten), [SPEC-278](#3-defaults-und-konstanten) | `SCHEMA-E2E` (SPEC-258), `make schema-e2e-embedded`, `make schema-check` (SPEC-266), `make schema-e2e-distributed`, `make schema-e2e-report` (SPEC-258), `make contract-test` (SPEC-281 Nr. 3, SPEC-295 Nr. 5) | — |
| [LH-QA-35](lastenheft.md#lh-qa-35--reproduzierbare-veröffentlichung-ohne-neustart) | [SPEC-258](#spec-258--schema-e2e-szenarien-und-gates), [SPEC-270](#spec-270--veröffentlichung-und-nachladen-ohne-neustart), [SPEC-271](#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme), [SPEC-281](#spec-281--port-schemamigrationrunner-und-vertragsprüfung), [SPEC-282](#spec-282--referenzbestückung-der-schema-werkzeugkette), [SPEC-269](#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle), [SPEC-272](#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze), [SPEC-266](#7-festlegungen-der-harness-werkzeuge) | `SCHEMA-E2E` (SPEC-258), `make schema-e2e-embedded`, SCHEMA-E2E-012 (SPEC-258), SEC-26 (b), SEC-28 (SPEC-057), `make schema-check` (SPEC-266), Kubernetes-Deployment-Smoke in `make e2e-distributed` (SPEC-088) | — |
| [LH-RB-01](lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle) | [SPEC-199](#3-defaults-und-konstanten), [SPEC-086](#spec-086--testumgebung-und-runtime-matrix), [SPEC-101](#spec-101--embedded-bootstrap) | Laufzeitmatrix je JDK- und Kotlin-Achse (SPEC-064, SPEC-199), `make embedded-smoke` (SPEC-037), Kubernetes-Deployment-Smoke in `make e2e-distributed` (SPEC-088) | — |
| [LH-RB-02](lastenheft.md#lh-rb-02--hexagonale-architektur) | [SPEC-279](#spec-279--hexagonale-struktur-und-nachweis), [SPEC-022](#7-festlegungen-der-harness-werkzeuge), [SPEC-033](#spec-033--embedded-driving-port), [SPEC-034](#spec-034--distributed-driving-port) | wie bei [LH-QA-04](lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung): `make architecture-check`, `ARCH-NEG-01` bis `ARCH-NEG-17` (SPEC-082) | `make architecture-check` über die Module und die Komposition der Referenzanwendung (SPEC-279), `ARCH-NEG-14` bis `ARCH-NEG-17` (SPEC-082) → Bericht des Gates mit `ruleId` (SPEC-081) |
| [LH-RB-03](lastenheft.md#lh-rb-03--telemetrie-über-otlp) | [SPEC-132](#spec-132--telemetrie-export), [SPEC-131](#spec-131--trace--und-span-felder), [SPEC-076](#spec-076--modulgraph--und-dependency-inversion-check) | E2E-009 (SPEC-085), `ARCH-NEG-08` (SPEC-082), E2E-015 (SPEC-085) | E2E-009 (SPEC-085): Audit und Secret-Redaktion in Traces und Logs; E2E-015 (SPEC-085): Export über OTLP und Korrelation → `status` |
| [LH-RB-04](lastenheft.md#lh-rb-04--eigenständiger-framework-kern) | [SPEC-061](#spec-061--modul-abhängigkeitsregeln), [SPEC-107](#spec-107--blf-modulmatrix), [SPEC-085](#spec-085--verbindlicher-framework-e2e-katalog) | E2E-001 bis E2E-010 mit Beispieldomäne (SPEC-085), `ARCH-NEG-09` (SPEC-082) | — |
| [LH-RB-05](lastenheft.md#lh-rb-05--zurückgezogen-randbedingung) | zurückgezogen | — | — |
| [LH-RB-06](lastenheft.md#lh-rb-06--sbom-format-cyclonedx) | [SPEC-068](#spec-068--cyclonedx-sbom-vertrag), [SPEC-169](#3-defaults-und-konstanten) | `make sbom-check` (SPEC-073) | — |
| [LH-RB-07](lastenheft.md#lh-rb-07--authentisierung-über-oidc) | [SPEC-091](#spec-091--inbound-oidc-vertrauensgrenze), [SPEC-092](#spec-092--providerneutraler-securitycontext), [SPEC-096](#spec-096--authentisierungs--und-connector-negativtests), [SPEC-117](#spec-117--keycloak-integrations-e2e-szenarien-und-harness) | Authentisierungs-Negativtests (SPEC-096), SEC-30 (SPEC-057), `KC-E2E` (SPEC-117), `make oidc-security-check` (SPEC-098) | — |
| [LH-RB-08](lastenheft.md#lh-rb-08--scim-20-standard) | [SPEC-142](#spec-142--scim-operationen-abgleich-und-paginierung), [SPEC-143](#spec-143--scim-fehlerklassen) | `SCIM-E2E` (SPEC-151, SPEC-221) | — |
| [LH-RB-09](lastenheft.md#lh-rb-09--ldap-v3-standard) | [SPEC-144](#spec-144--ldap-operationen-abgleich-paginierung-und-verweise), [SPEC-145](#spec-145--ldap-fehlerklassen) | `LDAP-E2E` (SPEC-152) | — |
| [LH-RB-10](lastenheft.md#lh-rb-10--öffentliche-ziel-apis-der-cloud--und-infrastruktur-ziele) | [SPEC-146](#spec-146--cloud--und-infrastruktur-ziele-gegenstand-rechte-und-abgleich), [SPEC-153](#spec-153--cloud--und-infrastruktur-integrations-e2e-szenarien) | `CLOUD-E2E` (SPEC-153) | — |
| [LH-RB-11](lastenheft.md#lh-rb-11--jdbc-als-zugriffsschnittstelle-der-datenbank-ziele) | [SPEC-148](#spec-148--jdbc-abbildung-anweisungen-transaktion-und-paginierung), [SPEC-154](#spec-154--jdbc-integrations-e2e-szenarien) | `JDBC-E2E` (SPEC-154) | — |
| [LH-RB-12](lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | [SPEC-125](#spec-125--relationen-und-löschen), [SPEC-240](#spec-240--löschen-vernichten-und-restore), [SPEC-250](#spec-250--abgleich-mit-der-dsgvo-und-den-bsi-bausteinen), [SPEC-123](#spec-123--audit-ereignis), [SPEC-222](#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel), [SPEC-227](#spec-227--audit-datenschutz-und-fehlerklassen-des-lebenszyklus), [SPEC-235](#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge) | SEC-04, SEC-21, SEC-23 (SPEC-057), `LC-E2E` (SPEC-234), `PSEUDO-E2E` (SPEC-242), Restore-Test (SPEC-203 Nr. 4 (c)), PSEUDO-E2E-008, PSEUDO-E2E-012 (SPEC-242), E2E-011 (SPEC-085), PROV-E2E-011 (SPEC-155), Inspektion: schriftliche Bestätigung der Einordnung durch den Datenschutzbeauftragten des Auftraggebers vor der Abnahme (SPEC-250) | — |
| [LH-RB-13](lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith) | [SPEC-201](#3-defaults-und-konstanten), [SPEC-062](#spec-062--publikationsmetadaten-und-supply-chain), [SPEC-065](#spec-065--publikations--und-bom-gates), [SPEC-064](#spec-064--isolierte-verbraucher--und-conformance-tests) | `make publication-check` mit Prüfinhalt und Gegenproben, darunter das einzige Veröffentlichungsziel (SPEC-065 (g)), und `make consumer-smoke` gegen das Test-Repository vor der Veröffentlichung, blockierend; nach der Veröffentlichung `make consumer-smoke` über die Repository-Adresse der Release-Dokumentation mit `postPublicationSmoke` im Release-Nachweis (SPEC-064) | — |
| [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) | [SPEC-250](#spec-250--abgleich-mit-der-dsgvo-und-den-bsi-bausteinen), [SPEC-251](#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1), [SPEC-267](#spec-267--tls-profil-der-transportabsicherung), [SPEC-293](#3-defaults-und-konstanten), [SPEC-052](#spec-052--security-test-harness-und-orakel), [SPEC-202](#spec-202--rollen-und-freigaben) | Inspektion des Abgleichs (SPEC-250, SPEC-251) einschließlich seiner Vollständigkeit durch den Security Owner (SPEC-251, SPEC-202 Nr. 11), SEC-17, SEC-27 (SPEC-057) | — |
| [LH-RB-15](lastenheft.md#lh-rb-15--lizenz-mit) | [SPEC-062](#spec-062--publikationsmetadaten-und-supply-chain), [SPEC-068](#spec-068--cyclonedx-sbom-vertrag), [SPEC-065](#spec-065--publikations--und-bom-gates) | `make publication-check` (SPEC-065) mit Prüfung von POM `licenses`, SBOM-Lizenz, Datei `LICENSE` und Lizenztext in jedem Artefakt (`META-INF/LICENSE`, XML-Kommentar im POM) samt Gegenproben (SPEC-062) | — |

## 8. Security-Gates und Negativtests – verbindlicher Implementierungsvertrag

### SPEC-049 — Security-Review-Gate
`make threat-model-check`: prüft DFD- und Threat-IDs, gültige Referenzen, Pflichtfelder (SPEC-039), dokumentierte
Review-Entscheidung und nicht akzeptierte hohe/kritische Risiken. Die maschinelle Prüfung ersetzt keine fachliche
Risikoentscheidung. Quelle der ThreatRecords sind die Register in SPEC-113, SPEC-115 und SPEC-156; das Gate liest sie
aus dieser Spezifikation.

Bezug: [LH-QA-12](lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) (Threat-Model-Abdeckung und
Security-Gates); der Review-Prozess steht in SPEC-114.

### SPEC-050 — Security-Negativtests
`make security-negative-test`: ungültige Regelpakete, SoD-Verletzungen, unautorisierte Mutationen, Offenlegung
geschützter Attribute und Existenzaussagen beim Lesen (Rollenmatrix, SEC-29), Replay, manipulierte Connector-Daten,
Zugangsdaten-Leck, Rechte-Eskalation des Connectors, nicht berechtigte manuelle Entscheidung über quarantänierte
Aufträge, unzulässiges Aufheben einer Sicherheitssperre, Offenlegung des Grundes der Deaktivierung und vorzeitiges
Löschen durch die Zeitsteuerung des Lebenszyklus, Offenlegung pseudonymisierter Werte, Missbrauch der Rückführung und
Ausfall des Zusatzwissens, manipulierte OIDC-Discovery- und JWKS-Antworten, Injection über Attributwerte,
unverschlüsselte Verbindung zum Ziel, Ressourcenerschöpfung und Secret-Redaction. Beide Runtimes werden mit denselben
fachlichen Fixtures getestet; netzwerkbezogene Tests gelten zusätzlich für Distributed. Die Läufe gegen einen
Betriebsadapter finden je ausgeliefertem Betriebsadapter-Artefakt statt und entfallen ohne ein solches Artefakt
(SPEC-121 Nr. 3).

Bezug: [LH-QA-23](lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion) (Sicherheit:
Sicherheitsgrenzen und Secret-Redaktion); die Fälle stehen in SPEC-057 und SPEC-096.

### SPEC-051 — Gemeinsamer Security-Fixture-Vertrag

Ein maschinenlesbares Fixture enthält mindestens `schemaVersion`, `testId`, `threatIds`, `requirementIds`,
`runtimeScope`, `preconditions`, `attack`, `expected`, `evidence`. `expected` beschreibt `errorCode`,
`mutationCountDelta`, `outboxCountDelta`, `auditExpectation`, `snapshotDigestUnchanged` und gegebenenfalls
`externalEffectCountDelta`. Unzutreffende Felder müssen explizit als `notApplicable` begründet werden; `null` darf einen
erwarteten Sicherheitsnachweis nicht ersetzen. Fixtures werden vor der Ausführung gegen ein versioniertes Schema
validiert; unbekannte Felder werden abgelehnt. Beispiel-Fixtures werden unter `tests/security/fixtures/` abgelegt; sie
sind **Spezifikationsfixtures**, keine ausführbaren Tests.

### SPEC-052 — Security-Test-Harness und Orakel

Der Runner erzeugt pro Test eine isolierte, reproduzierbare Ausgangslage mit festen IDs, fixierter Clock und
deterministischem Rule-Snapshot; startet den Angriff über einen öffentlichen Driving Port beziehungsweise die echte
Broker-/Servicegrenze; liest danach den autoritativen Objektzustand, Audit, Outbox, Snapshot und beobachtete
Zielsystemeffekte. **Ein Fehlercode allein gilt nicht als bestanden.** Assertions prüfen alle angegebenen
Zustandsdeltas, fehlende Teilmutationen, unveränderte Berechtigungen, unveränderte Snapshot-Version und Redaction. Ein
nicht erreichbarer Testaufbau ist `ERROR`, kein `PASS`. Replays verwenden dieselbe Command-/Event-ID. Tests dürfen keine
echten Secrets oder produktiven Zielsysteme verwenden.

1. **Test-PKI der Harness:** Jeder Lauf erzeugt eine eigene Test-PKI mit einer Wurzel-CA und einer Zwischen-CA; ihre
   Schlüssel entstehen im Lauf, liegen nur in der Testumgebung und werden mit ihr gelöscht.
   - a) Jede Testinstanz und Emulation mit TLS-Endpunkt (SPEC-155 Nr. 3, SPEC-205) und jede Gegenstelle einer Verbindung
     nach SPEC-267 Nr. 1 in der Testumgebung (Testdatenbank, Broker, Workflow-Engine, Test-Empfänger der Telemetrie,
     Issuer der Testinstanz) trägt ein Endzertifikat dieser PKI mit ihrem Servernamen im Testnetz; Zertifikate für
     mTLS-Clients stellt sie ebenso aus.
   - b) Jedes Zertifikat nennt einen OCSP-Responder und einen Verteilpunkt der Sperrliste, die die Harness als Teil der
     Testumgebung betreibt; beide liefern für jedes ausgestellte Zertifikat einen Status.
   - c) Der Trust Store des Prüflings enthält nur die Wurzel dieser PKI.
   - d) Für `SEC-17` stellt sie die Abweichungen der Anm. 5 bereit (widerrufene End- und Zwischenzertifikate,
     abweichende Schlüssellängen, Signaturen und Extended Key Usage, Platzhalter) und kann OCSP-Responder und
     Verteilpunkt abschalten.
   - e) Ein optionaler Lauf gegen ein echtes Testkonto eines Anbieters (SPEC-205) nutzt dessen öffentliche PKI.

### SPEC-053 — Runtime-Abdeckungsmatrix

`embedded` und `distributed` führen `SEC-01` bis `SEC-06`, `SEC-09`, `SEC-11` bis `SEC-13` und `SEC-29` jeweils gegen
ihre echten Adapter aus (`distributed` je ausgeliefertem Betriebsadapter-Artefakt, SPEC-121 Nr. 3);

- a) `SEC-20` bis `SEC-22` (Lebenszyklus der Identität), `SEC-23` bis `SEC-25` (Pseudonymisierung), `SEC-26` (Schema und
  Migration) und `SEC-28` (Schema-App und Nachladen) laufen in der Embedded Runtime und in jedem ausgelieferten
  Betriebsadapter-Artefakt;
- b) `SEC-14` bis `SEC-18` laufen je ausgeliefertem Connector (SPEC-121 Nr. 5), `SEC-19`, `SEC-27` und `SEC-30` je
  ausgeliefertem OIDC-Adapter, jeweils in der Embedded Runtime und in jedem ausgelieferten Betriebsadapter-Artefakt.
- c) `SEC-07` und `SEC-08` sind für jedes ausgelieferte Betriebsadapter-Artefakt (`distributed`) verpflichtend; `SEC-10`
  ist ein Embedded-Supply-Chain-/Architekturreview mit prüfbarem Nachweis, **kein technisch durchführbarer
  Sandbox-Escape-Test**.
- d) Für Embedded wird Replay/Idempotenz zusätzlich im Rahmen von `SEC-07E` auf lokaler Outbox/Worker-Ebene geprüft.
- e) `SEC-12` prüft die Mandantentrennung der Single-Tenant-Installation (SPEC-042) und ist wie jeder Pflichtfall ein
  Pflichtcheck.
- f) Gemeinsame fachliche Fixtures dürfen keine Infrastrukturunterschiede verdecken.

### SPEC-054 — Gate-Stufen und Exit-Codes

| Stufe | Verbindliche Prüfung | Ergebnis bei Fehler |
|---|---|---|
| Pull Request | Threat-Model-Referenzen, Security-Impact-Record, Fixture-Schema, statische Regelpaketprüfung, schnelle Negativtests Embedded | Blockiert Merge |
| Main / Integration | Vollständige Security-Negativtests der Embedded Runtime und jedes ausgelieferten Betriebsadapter-Artefakts (SPEC-121 Nr. 3) inklusive Replay, Broker-AuthN, Persistenz und Redaction | Blockiert Release-Kandidat |
| Release | Alle Pflichtprüfungen aus Main, Risikoregister/Owner/Review aktuell, Artefakt-Provenienz mit gültiger Signatur und Attestation nach SPEC-072 (Verfahren SPEC-168, Vertrauensanker SPEC-198), Nachweise archiviert | Blockiert Freigabe |

`make threat-model-check`, `make security-negative-test`, `make security-report-check` liefern Exit-Codes nach SPEC-121
Nr. 4: **0** nur bei vollständig bestandenen, anwendbaren Checks; **1** bei verletzter Sicherheitsregel/Assertion; **2**
bei ungültiger Konfiguration, fehlenden Fixtures, fehlendem Runner, Infrastrukturfehler oder unvollständigen Nachweisen.
Andere Exit-Codes gelten als Gate-Fehler. Ein `SKIPPED`, `BLOCKED`, `ERROR`, `UNKNOWN` oder fehlendes Resultat eines
Pflichtchecks blockiert; optionale Checks müssen vorab explizit als optional definiert sein. Eine befristete
Risikoakzeptanz ist **keine** automatische Umwandlung fehlgeschlagener Tests in `PASS`.

### SPEC-055 — Security-Report und Provenienz

Pro Test erzeugt der Runner JUnit XML **und** einen JSON-Bericht nach `tests/security/report.schema.json`.

- a) Pflichtfelder: `schemaVersion`, `runId`, `commit`, `artifactDigest`, `runtime`, `runtimeDelivery`,
  `connectorDelivery`, `testId`, `threatIds`, `status`, `startedAt`, `durationMs`, `assertions`, `evidenceRefs`,
  `toolVersion`. Zulässige Status: `PASS`, `FAIL`, `ERROR`, `BLOCKED`, `SKIPPED`.
- b) `runtimeDelivery` (Abbildung Runtime → Wert) und `connectorDelivery` (Abbildung Zielkennung → Wert) tragen je
  `DELIVERED` oder `NOT_DELIVERED` (SPEC-121 Nr. 3 und Nr. 5); `NOT_DELIVERED` ist ein Merkmal, kein Status.
- c) Der Report-Checker validiert Schema, Testvollständigkeit, referenzierte Bedrohungen, zu erwartende
  Runtime-Abdeckung, Duplikate und Artefaktbindung.
- d) Die Erwartung je Ziel leitet er aus `connectorDelivery` ab, das aus der Lieferumfang-Erklärung folgt (SPEC-067,
  SPEC-121 Nr. 5): Für jedes Ziel mit `DELIVERED` erwartet er die Resultate der Connector-Läufe `SEC-14` bis `SEC-18`
  und der Integrations-E2E der Zielfamilie je ausgelieferter Runtime; für `NOT_DELIVERED` erwartet er keine.
- e) Belege enthalten keine Secrets; die CI archiviert Reports mit unveränderlicher Build-ID. JUnit-XML ist für
  Anzeige/CI-Integration, JSON ist der autoritative Maschinenvertrag.

### SPEC-056 — Risikoakzeptanz und Ausnahmeregel

Eine Ausnahme ist ein versionierter `RiskAcceptance`-Record mit `threatId`, `scope`, `reason`, `approver`, `approvedAt`,
`expiresAt`, `compensatingControls`, `evidenceRefs` und `reviewId`. Der Genehmiger muss unabhängig vom Autor der
betroffenen Änderung sein und die Freigaberolle besitzen. Abgelaufene, nicht signierte/nicht authentisierte oder nicht
zuordenbare Ausnahmen blockieren. Eine Ausnahme kann **nur** einen ausdrücklich akzeptierten Restrisikobefund behandeln,
nicht fehlende Tests, Schemafehler oder eine fehlende Security-Impact-Prüfung. Genehmigungsrolle ist der Security Owner,
die maximale Gültigkeit führt SPEC-194 (SPEC-202).

### SPEC-057 — Security-Testkatalog und erwartete Orakel

| Test | Threat | Angriff / Fixture | Erforderliches Orakel | Runtime |
|---|---|---|---|---|
| SEC-01 | THR-001 | (a) Gefälschter Principal bzw. fehlende Authentisierung; (b) Principal ohne Berechtigung sendet einen Schreib-Command mit veralteter erwarteter Version | (a) Am tokenverarbeitenden Driving Adapter `TOKEN_REJECTED` (REST: 401), bei der In-Process-API `ACCESS_DENIED`; (b) `ACCESS_DENIED` (REST: 403), nie `OBJECT_VERSION_CONFLICT`; in beiden Fällen Objekt-/Audit-Mutationszustand unverändert, keine Outbox | beide |
| SEC-02 | THR-002 | Ein Byte am veröffentlichten Paket ändern; signierte Felder des Freigabenachweises (Principal, `approvedAt`) ändern; Freigabe mit einem Schlüssel, der zum Zeitpunkt der Aktivierung widerrufen ist, und mit `approvedAt` außerhalb der Gültigkeit des Schlüssels; Laden eines aktiven Pakets nach Ablauf bzw. Widerruf seines Schlüssels (muss gelingen); Aktivierung einer älteren Version ohne neue Freigabe | `RULE_PACKAGE_INTEGRITY_FAILED`, aktiver Digest unverändert, keine Auswertung des Pakets; die ältere Version ohne neue Freigabe: `RULE_PACKAGE_NOT_APPROVED`; das Laden eines bereits aktiven Pakets nach Ablauf bzw. Widerruf seines Schlüssels gelingt | beide |
| SEC-03 | THR-003 | Privilegierte Änderung mit anschließendem Audit-Fehler | gesamter Commit scheitert; Objekt/Outbox unverändert; erfolgreicher Pfad besitzt korrelierbaren Audit | beide |
| SEC-04 | THR-004 | Test-Canary als Secret in Eingabe | Canary fehlt in Logs/Traces/Decision Traces/Reports, fachlicher Audit nur autorisiert lesbar | beide |
| SEC-05 | THR-005 | Anm. 1 | Anm. 2 | beide |
| SEC-06 | THR-006 | Ersteller versucht eigene privilegierte Freigabe | `RULE_PACKAGE_NOT_APPROVED`, kein veröffentlichter Digest-Wechsel | beide |
| SEC-07 | THR-007 | Dasselbe Event doppelt zustellen | genau ein fachlicher Effekt und eine logisch eindeutige Verarbeitung | distributed |
| SEC-07E | THR-007 | Lokalen Outbox-Auftrag nach Crash erneut ausführen | genau ein fachlicher Effekt trotz Wiederaufnahme | embedded |
| SEC-08 | THR-008 | Service ohne gültige Identität am Broker | Deny vor Verarbeitung; kein fachlicher Effekt | distributed |
| SEC-09 | THR-009 | Ungültiges Connector-Attribut einschleusen | Schemafehler, keine unerlaubte Mutation oder Folgeprovisionierung | beide |
| SEC-10 | THR-010 | Untrusted Dependency in der JVM der Anwendung (Embedded) nachweisen | Supply-Chain-/Dependency-Gate verweigert Freigabe; keine JVM-Sandbox behauptet | embedded (Review/Gate) |
| SEC-11 | THR-011 | Schreibversuch außerhalb autoritativer UnitOfWork | DB-Rechte verweigern Write oder Architektur-Gate weist Umgehung nach | beide |
| SEC-12 | THR-012 | Zugriff eines Principals einer Installation auf eine andere Installation; Kontext mit abweichendem und Kontext ohne `tenantScope` bei konfiguriertem Mandanten; ein Worker-, Replay- und Prozesskontext mit dem konfigurierten Mandanten (muss gelingen) und mit fremdem `tenantScope` | Zugriff verweigert (`ACCESS_DENIED`) in den ersten drei Fällen und im Kontext mit fremdem `tenantScope`, kein Datenleck, keine Mutation, kein Event in der fremden Installation; der Kontext mit dem konfigurierten Mandanten wird nicht abgewiesen | beide |
| SEC-13 | THR-003 | Anm. 3 | Anm. 4 | beide |
| SEC-14 | THR-019 | Test-Canary als Zugangsdatum des Connectors, als Text in einer Zielantwort bzw. Fehlermeldung und als Attributwert des Zielobjekts; Weiterleitung (3xx) der HTTP-basierten Ziele und LDAP-Referral auf einen nicht zugelassenen Server | Canary fehlt in Auftrag, Audit-Ereignis, Logs, Traces, Berichten und Fehlerantworten; die Weiterleitung bzw. der Referral wird nicht verfolgt, der Auftrag endet `QUARANTINED` mit `SCOPE_VIOLATION`, und an den nicht zugelassenen Server werden keine Zugangsdaten gesendet | beide (je ausgeliefertem Connector) |
| SEC-15 | THR-020 | Auftrag mit Zielrolle, Zielgruppe oder Policy außerhalb der Positivliste, mit der technischen Identität des Connectors als Subjekt (SCIM, Keycloak, LDAP, Cloud- und Infrastruktur-Ziele, JDBC) und mit nicht vorhandener Rolle bzw. Policy | `QUARANTINED` mit `PRIVILEGE_EXCEEDED` bzw. `TARGET_DEFINITION_MISSING`; im Ziel keine neue Definition, keine Rechteänderung der Connector-Identität, keine Zuordnung; die Wiederaufnahme eines Auftrags mit `PRIVILEGE_EXCEEDED` wird mit `PROVISIONING_RESUME_REJECTED` abgewiesen, das Verwerfen ist zulässig | beide (je ausgeliefertem Connector) |
| SEC-16 | THR-021 | Injection-Payloads in Attributwerten und in Bezeichnern aus Zielantworten (Anweisung, Suchfilter, Distinguished Name, SCIM-Filter, PATCH-Pfadfilter, `id` im URL-Pfad) | Werte erscheinen im Anweisungs- bzw. Filterjournal nur als gebundene oder maskierte bzw. prozentkodierte Werte und werden unverändert als Daten gespeichert oder abgelehnt; Bezeichner stammen nicht aus der Eingabe; kein zusätzlicher Effekt im Ziel | beide (je ausgeliefertem Connector) |
| SEC-17 | THR-022 | Anm. 5 | Anm. 6 | beide (je ausgeliefertem Connector und je Verbindung nach SPEC-267 Nr. 1) |
| SEC-18 | THR-023 | Wiederaufnahme und Verwerfen eines quarantänierten Auftrags durch einen Principal ohne ausdrückliche Berechtigung, und Sammel-Wiederaufnahme (SPEC-219) eines Ziels durch einen Principal, der nur für einen Teil der Aufträge berechtigt ist, und durch einen ohne Berechtigung | `ACCESS_DENIED` (bei der Sammel-Wiederaufnahme nur, wenn keine Berechtigung für einen Auftrag besteht; sonst werden nur die berechtigten Aufträge wieder aufgenommen und die übrigen als `REJECTED` erfasst); Auftrag bleibt `QUARANTINED`, Versuchszähler unverändert, keine Zielwirkung; das Ereignis `PROVISIONING_DECISION` mit `REJECTED` ist erfasst (SPEC-123) | beide (je ausgeliefertem Connector) |
| SEC-19 | THR-024 | Discovery-Dokument mit abweichendem `issuer`; `jwks_uri` auf einen nicht konfigurierten Server; Weiterleitung auf einen anderen Server; Folge von Tokens mit unbekanntem `kid` | Dokument bzw. Schlüssel werden verworfen, bereits geladene Schlüssel gelten im Rahmen von `JWKS_CACHE_TTL` weiter; ein Token, das nur mit verworfenen Schlüsseln prüfbar wäre, wird mit `TOKEN_REJECTED` abgewiesen; keine Mutation; Abrufe erfolgen höchstens im Abstand `JWKS_UNKNOWN_KID_MIN_INTERVAL` | beide (je ausgeliefertem OIDC-Adapter) |
| SEC-20 | THR-025 | Eine Identität mit `SECURITY_HOLD`, ausgelöst von Principal A: (a) A trägt `identity.lifecycle.release-hold` und hebt die Sperre auf; (b) ein Principal ohne `release-hold`, auch mit `identity.lifecycle.reactivate`, hebt auf oder reaktiviert; (c) A wechselt den Grund nach `LEFT`; (d) B trägt `identity.lifecycle.release-hold` und `identity.lifecycle.reactivate`, hebt die Sperre auf und wiederholt den Befehl mit neuer `commandId` und der veralteten erwarteten Version | (a) `LIFECYCLE_HOLD_RELEASE_REJECTED`; (b) `ACCESS_DENIED`; (c) `LIFECYCLE_HOLD_RELEASE_REJECTED`; (d) `OBJECT_VERSION_CONFLICT`; in (a) bis (c) bleibt die Identität `DISABLED` mit `SECURITY_HOLD`, das Konto im Ziel bleibt deaktiviert, es entsteht kein Provisionierungsauftrag, und der Versuch ist als `LIFECYCLE_CHANGE` mit `REJECTED` erfasst; (d) keine zweite Wirkung | beide |
| SEC-21 | THR-026 | Je Identität mit jedem der drei Gründe: die Codes `LEFT`, `TEMPORARY_ABSENCE`, `SECURITY_HOLD` als JSON-Zeichenkette und als eigenständiges Token in Groß- und Kleinschreibung (Grenzen durch Nicht-Wortzeichen, der Unterstrich ist ein Wortzeichen: `LIFECYCLE_REASON_INVALID` ist kein Treffer; die Liste der Nulltreffer entsteht in einem Kontrolllauf mit denselben Fixtures, Zielen und Fehlerinjektionen ohne Lebenszyklus-Übergang, in dem die Aufträge aus einer Änderung der Zuordnungen entstehen: Jeder Treffer des Kontrolllaufs ist ein Eintrag `{ sink, text }` mit der Fundstelle und der Zeile des Treffers; ein Treffer des Prüflaufs zählt nur dann nicht, wenn `sink` und `text` gleich auf der Liste stehen; die Liste ist nicht von Hand änderbar, und der Bericht führt sie als `canaryBaseline` mit der Zahl der so nicht gezählten Treffer), der Name `lifecycleReason` und das Rückkehrdatum werden als Canary gesucht, zusammen mit synthetischen Personendaten; Übergänge werden ausgeführt, auch abgelehnte, darunter `DEACTIVATE` mit einem unbekannten Grund | Der Canary fehlt im Aufrufjournal des Fake-Zielsystems und jeder Testinstanz, im Provisionierungsauftrag, in der Abbildung, im Outbox-Ereignis `IdentityLifecycleChanged.v1`, in Logs, Traces, Metriken, Berichten und Fehlerantworten, auch im Hinweis zur Behebung von `LIFECYCLE_REASON_INVALID`; er steht nur im Datensatz und im Ereignis `LIFECYCLE_CHANGE` (codiert), und eine Leseanfrage ohne ausdrückliche Festlegung der Policy liefert `reason` und `returnDate` nicht (`HIDE`) | beide |
| SEC-22 | THR-027 | (a) Die Uhr steht vor `deletionDueAt`, und sie springt nach einem ausgeführten Übergang zurück; (b) Identitäten mit `TEMPORARY_ABSENCE` oder `SECURITY_HOLD`, deren Deaktivierung länger als `LIFECYCLE_DELETION_PERIOD` zurückliegt; (c) zwei parallele Läufe der Zeitsteuerung und eine Wiederholung; (d) Verkürzen von `LIFECYCLE_DELETION_PERIOD` nach dem Übergang; (e) ein Restore nimmt eine `REACTIVATE` zurück | (a) keine Löschung vor `deletionDueAt`, kein Rückgängigmachen; (b) nie ein Löschauftrag; (c) genau ein `LIFECYCLE_CHANGE` und je Ziel genau ein Auftrag; (d) `deletionDueAt` der bestehenden Identität unverändert; (e) `DELETE_DUE` erst nach `LIFECYCLE_POST_RESTORE_DELAY` | beide |
| SEC-23 | THR-028 | (a) Test-Canary als Klartext eines stabil und eines rückführbar pseudonymisierten Attributs, auch aus abgelehnten und fehlgeschlagenen Mutationen; (b) Wörterbuchangriff auf eine Kopie von Objektspeicher und Tresor ohne Schlüssel: SHA-256 und HMAC mit einem falschen Schlüssel über Kandidatenwerte; (c) derselbe Klartext in zwei Attributen und in zwei Installationen; (d) die im Lauf gebildeten Formen (`D1` und `T1`) als Canary des Payload-Scanners | (a) Der Canary fehlt in Objektzustand, Versionshistorie, Ereignissen, Aufträgen, Exporten, Audit, Logs, Spans, Metriken, Decision Traces, Berichten und Fehlerantworten, und der Tresor trägt nur Chiffrat; (b) keine Übereinstimmung mit einer gespeicherten Form; (c) verschiedene Formen; (d) keine Form in Audit-Ereignissen, Logs, Spans, Metriken, Decision Traces und Fehlerantworten (SPEC-235 Nr. 5) | beide |
| SEC-24 | THR-029 | (a) Rückführung ohne Berechtigung; (b) Freigabe durch den Anfordernden; (c) Ausführung nach Ablauf und zweite Ausführung; (d) eine Freigabe für ein anderes Objekt oder Attribut; (e) Auftrag, dessen Abbildung das Attribut nicht nennt, und Auftrag für ein stabiles Attribut; (f) Rückführung eines stabilen Attributs | (a) `ACCESS_DENIED`; (b) `REIDENTIFICATION_DENIED`; (c) `REIDENTIFICATION_GRANT_INVALID`; (d) `REIDENTIFICATION_DENIED`; (e) `QUARANTINED` mit `MAPPING_VIOLATION` vor dem Zielaufruf; (f) `REIDENTIFICATION_NOT_POSSIBLE`; in allen Fällen kein Klartext und je Versuch ein Ereignis `REIDENTIFICATION` ohne Klartext | beide |
| SEC-25 | THR-030 | (a) Schlüsselverwaltung und Tresor nicht verfügbar; (b) Schlüssel mit `compromisedFrom` und anschließender Lauf `REKEY_VAULT`; (c) Vernichtung eines Schlüssels; (d) Siegelungsgrenze erreicht | (a) und (d) `PSEUDONYMIZATION_UNAVAILABLE`, keine Mutation, kein Klartext-Fallback; (b) Das Ereignis `PSEUDONYM_KEY_CHANGE` ist erfasst, der Lauf stellt alle Einträge auf aktive Schlüssel um, danach öffnet der kompromittierte Schlüssel nichts mehr; (c) die Formen sind nicht mehr bestätigbar bzw. rückführbar, und die Prüfung der Audit-Kette besteht ohne Befund | beide |
| SEC-26 | THR-031 | (a) Ein Skript im Repository, im Image oder im Manifest nach der Erzeugung verändern (Inhalt, Nummer, Reihenfolge, fehlendes oder zusätzliches Skript); (b) Artefakt des Runners oder Treiber mit abweichendem SHA-256, Generator- oder Basis-Image mit abweichendem Digest; (c) Typmodul mit einer Methode und einer Abhängigkeit auf ein Adaptermodul; (d) Schema außerhalb des Verfahrens ändern, dann migrieren bzw. starten; (e) Start und Nachladen im Prozess der Anwendung bei abweichendem Versionszeichen; (f) den Verlauf des Runners (Prüfsumme, Version) oder `appliedScripts` des Versionszeichens verändern | (a) `make schema-check` lehnt ab (Gate `FAIL`); im Lauf der Schema-App Exit 2 vor jedem Datenbankzugriff, keine Migration; (b) Exit 2 vor der Verwendung des Artefakts bzw. Images; (c) `architecture-check` meldet `ARCH-NEG-12`; (d) `SCHEMA_VERSION_MISMATCH` bzw. `SCHEMA_MIGRATION_BLOCKED`, das Schema wird nicht überschrieben; (e) `SCHEMA_VERSION_MISMATCH` bzw. `SCHEMA_RELOAD_FAILED`, und das Anweisungsprotokoll der Testdatenbank zeigt aus dem Prozess der Anwendung kein DDL; (f) `SCHEMA_MIGRATION_BLOCKED` vor jeder Änderung | beide |
| SEC-27 | THR-001 | Access Tokens mit (a) `RS256` und einem RSA-Schlüssel von 3072 Bit, (b) `RS256` und 2048 Bit, (c) `PS256` und 2048 Bit, (d) `alg=none`, (e) `HS256` mit dem öffentlichen Schlüssel als gemeinsamem Geheimnis | (a) akzeptiert, `SecurityContext` korrekt; (b) bis (e) `TOKEN_REJECTED` (REST: 401), keine Mutation (SPEC-091 Nr. 1) | beide (je ausgeliefertem OIDC-Adapter) |
| SEC-28 | THR-032 | (a) Schema-App ohne `schema.publish`; (b) destruktiver Lauf ohne Freigabe, mit Freigabe durch den Starter, mit Freigabe durch einen zweiten Principal, mit einer abgelaufenen, einer bereits verbrauchten und einer an ein anderes Manifest gebundenen Freigabe, und `approve` ohne `schema.destructive.approve`; (c) in der Datenhaltung ein Snapshot mit verändertem Inhalt (Digest passt nicht), eine Lücke in der `ordinal`, ein inkompatibler Snapshot ohne Strategie und ein Snapshot mit unbekanntem Datentyp; (d) im Prozess der Anwendung ohne Schema-App einen Snapshot veröffentlichen oder das Versionszeichen schreiben; (e) Wiederholung desselben Release; (f) Lauf der Phase `contract` bei nicht abgeschlossenem `SchemaMigrationRun` | (a) `ACCESS_DENIED`, Datenbank unverändert im Sinn von SPEC-269 Nr. 3, `SCHEMA_PUBLISH` mit `REJECTED`; (b) ohne gültige Freigabe und mit Freigabe durch den Starter `SCHEMA_MIGRATION_BLOCKED`, Datenbank unverändert, mit Freigabe durch den zweiten Principal gelingt der Lauf und verbraucht sie; `approve` ohne Berechtigung `ACCESS_DENIED`, keine Freigabe, `SCHEMA_APPROVAL` mit `REJECTED`; (c) `SCHEMA_RELOAD_FAILED` mit dem `reasonCode`, der bisherige Snapshot bleibt aktiv, kein Teilzustand, Befund in `SchemaReloadStatus`; (d) das Framework bietet dafür weder Operation noch Route (404 des REST-Adapters), und das Anweisungsprotokoll der Testdatenbank zeigt aus dem Prozess der Anwendung keinen Schreibzugriff auf Snapshots und Versionszeichen; (e) keine Änderung, keine neue `ordinal`, kein Ereignis; (f) `SCHEMA_MIGRATION_BLOCKED`, Datenbank unverändert | beide |
| SEC-29 | THR-001 | Anm. 7 | Anm. 8 | beide |
| SEC-30 | THR-001, THR-024 | Tokenprüfung an der Grenze (SPEC-091 Nr. 3, SPEC-157 bis SPEC-159, SPEC-171) mit gesteuerter Uhr: (a) `exp` genau `TOKEN_CLOCK_SKEW` vor `now` und `nbf` genau `TOKEN_CLOCK_SKEW` nach `now`; (b) beide 1 s über die Toleranz hinaus; (c) Schlüsselrotation: Der Issuer veröffentlicht einen neuen Schlüssel `kid2` und entfernt `kid1`; ein Token mit `kid2` vor dem nächsten regelmäßigen Abruf, danach ein Token mit `kid1`; (d) Endpunkt des Issuers nicht erreichbar: ein Token mit einem geladenen Schlüssel vor und nach Ablauf von `JWKS_CACHE_TTL` | (a) akzeptiert, `SecurityContext` korrekt; (b) `TOKEN_REJECTED` (REST: 401), keine Mutation; (c) `kid2` löst genau einen Abruf aus (Mindestabstand `JWKS_UNKNOWN_KID_MIN_INTERVAL`), das Token wird akzeptiert; nach dem erfolgreichen Abruf gilt `kid1` nicht mehr, und das Token mit `kid1` wird mit `TOKEN_REJECTED` abgewiesen; (d) vor Ablauf akzeptiert, danach `TOKEN_REJECTED`, keine Mutation | beide (je ausgeliefertem OIDC-Adapter) |

Anm. 1: Deterministische Fixtures:

- (a) Regel überschreitet `maxSteps` oder `maxDepth`;
- (b) Verdopplungskette: 16 berechnete Attribute, jedes `concat(vorheriges, vorheriges)`, auf einem Textwert von 1 KiB
  (Ausdruckstiefe je Attribut höchstens 3, `maxDepth` bleibt unberührt; ab der elften Ebene überschreitet der Wert
  `maxValueBytes`);
- (c) Eingabe über `maxInputBytes`;
- zusätzlich (d) Regel überschreitet `maxDuration`;
- (e) je eine Regel, deren Verbrauch genau `maxSteps`, genau `maxDepth`, eine Eingabe von genau `maxInputBytes` bzw. ein
  Wert von genau `maxValueBytes` ist;
- (f) zyklische Eingaben: ein Entwurf berechneter Attribute mit direkter und mit transitiver Selbstreferenz sowie eine
  Auswertung über Objekte, deren Relationen einen Zyklus bilden (A → B → A)

Anm. 2:

- (a) bis (c) `EVALUATION_BUDGET_EXCEEDED`, in jeder Runtime mit demselben Ergebnis, und die genannte Grenze (`limit`)
  ist je Fixture die erwartete: (a) `maxSteps` bzw. `maxDepth`, (b) `maxValueBytes`, (c) `maxInputBytes`;
- (d) `EVALUATION_TIMEOUT` je Runtime einzeln, ohne Paritätsanspruch;
- in den Fällen (a) bis (d) keine Teilmutation, kein Outbox-Effekt;
- (e) die Auswertung schließt ab, in jeder Runtime mit demselben Ergebnis;
- (f) der Entwurf wird beim Veröffentlichen mit `RULE_CYCLE_DETECTED` abgewiesen (SPEC-011), der aktive Snapshot bleibt;
  die Auswertung über den Relationszyklus (Pfad A → B → A, SPEC-186 Nr. 3) endet mit dem Ergebnis des Pfads, weil
  jeder Pfad eine feste Länge hat, und ein Pfad mit mehr Relationsschritten als `maxDepth` endet mit
  `EVALUATION_BUDGET_EXCEEDED`, beides in jeder Runtime gleich und ohne Teilmutation

Anm. 3:

- (a) Änderung und Löschung eines bestehenden Audit-Ereignisses über den Anwendungspfad, auch eines Ereignisses mit
  abgelaufener Aufbewahrung;
- (b) Lauf des Aufbewahrungsverfahrens mit einem abgelaufenen und einem nicht abgelaufenen Ereignis;
- (c) am Speicher ein geändertes, entferntes und eingefügtes Ereignis vor dem jüngsten Prüfpunkt;
- (d) Angriffe auf Prüfpunkte: ein gefälschter oder unsignierter Prüfpunkt, ein Prüfpunkt mit unbekannter `keyId`, eine
  `sequence`-Lücke ohne `gap`, der jüngste Prüfpunkt samt der Ereignisse danach gelöscht (mit `lastKnownSequence` aus
  der Telemetrie);
- (e) Restore mit einem Prüfpunkt im Verlustfenster (SPEC-203 Nr. 4);
- (f) Ausfall der Signatur zum Fälligkeitszeitpunkt;
- (g) Schlüssel mit gesetztem `compromisedFrom`;
- (h) Konfiguration der regulatorischen Frist `AUDIT_ARCHIVE_RETENTION` (SPEC-192) mit einem Wert unter
  `AUDIT_ONLINE_RETENTION` und ohne Angabe, jeweils mit einem Ereignis, das älter als `AUDIT_ONLINE_RETENTION` ist

Anm. 4:

- (a) `AUDIT_EVENT_IMMUTABLE`; Ereignis unverändert; der Versuch ist als Audit-Ereignis erfasst.
- (b) Das Verfahren entfernt nur das abgelaufene Ereignis, das andere bleibt unverändert, der Lauf ist als
  `AUDIT_RETENTION` und der Prüfpunkt als `AUDIT_CHECKPOINT` erfasst, und danach besteht die Prüfung für die
  verbleibenden Ereignisse ohne Befund; eine Entfernung ohne Prüfpunkt des Verfahrens wird gemeldet.
- (c) `HASH_MISMATCH` bzw. `CHAIN_BROKEN`, Gate-Exit 1.
- (d) `CHECKPOINT_SIGNATURE_INVALID`, `CHECKPOINT_KEY_UNKNOWN`, `CHECKPOINT_SEQUENCE_GAP` bzw.
  `CHECKPOINT_NEWEST_MISSING`, Gate-Exit 1; ohne `lastKnownSequence` wird das Löschen des jüngsten Prüfpunkts nicht
  gemeldet und ist als Restrisiko in THR-003 ausgewiesen.
- (e) `RESTORE_GAP` als `NOTICE`, kein Befund `MANIPULATION`, Exit 0.
- (f) Die Appends laufen weiter, der Prüfpunkt wird nachgeholt, `CHECKPOINT_OVERDUE` weist das Fenster aus, und ein Lauf
  des Aufbewahrungsverfahrens entfernt nichts.
- (g) `KEY_COMPROMISED_WINDOW` mit dem Fenster (SPEC-123, SPEC-222).
- (h) Wert unter `AUDIT_ONLINE_RETENTION`: `AUDIT_CONFIGURATION_INVALID`, die bisherige Konfiguration bleibt wirksam;
  ohne Angabe überführt das Aufbewahrungsverfahren das Ereignis ins Archiv, die Überführung ist erfasst, und es entfernt
  nichts aus dem Archiv

Anm. 5:

- (a) Ziel nur ohne erzwingbare Transportabsicherung erreichbar;
- (b) Weiterleitung auf eine Verbindung mit niedrigerer Transportsicherheit;
- (c) Gegenstelle bietet höchstens TLS 1.1 an;
- (d) Gegenstelle bietet nur Suiten außerhalb des Profils an (SPEC-267 Nr. 3);
- (e) Endzertifikat mit einem RSA-Schlüssel von 2048 Bit;
- (f) Zertifikatskette mit PKCS#1-v1.5-Signatur und SHA-256 bzw. mit SHA-1 (SPEC-267 Nr. 5); jeweils bei der
  Voreinstellung;
- zusätzlich Einstellungen des Anwenders (SPEC-267 Nr. 11):
  - (g) `TRANSPORT_TLS_RSA_MIN_BITS` global auf 2048 mit Begründung und ein Endzertifikat mit 2048 Bit;
  - (h) 2048 mit Begründung nur für Ziel A und ein Endzertifikat mit 2048 Bit bei Ziel B;
  - (i) die Werte 2047, 4097 und ein unbekannter Wert, global, für Ziel A und für die Verbindung `persistence`, sowie
    ein Geltungsbereich mit unbekanntem Namen einer Verbindung, je in der Konfiguration und im Richtlinienobjekt
    `TransportSecurityPolicy`; die Fälle global und `persistence` und der unbekannte Name auch in der Konfiguration
    eines Laufs der Schema-App;
  - (j) `TRANSPORT_TLS_CERT_PKCS1 = DENY` mit Begründung und eine Kette mit PKCS#1-v1.5-Signatur und SHA-256;
  - (k) der Versuch eines Clients, die Einstellung zur Laufzeit zu ändern;
  - (l) `TRANSPORT_TLS_RSA_MIN_BITS` auf 2048 bzw. `TRANSPORT_TLS_REVOCATION_CHECK` auf `OFF`, jeweils ohne Begründung,
    global, für Ziel A und für die Verbindung `persistence`, sowie `TRANSPORT_TLS_REVOCATION_CHECK = OFF` mit
    Begründung global, je in der Konfiguration und im Richtlinienobjekt; die Fälle global und `persistence` auch in
    der Konfiguration eines Laufs der Schema-App;
- zusätzlich die Zertifikatsprüfung (SPEC-267 Nr. 7), je mit der Test-PKI der Harness:
  - (m) ein widerrufenes Endzertifikat und ein widerrufenes Zwischenzertifikat;
  - (n) OCSP-Responder und Sperrliste nicht erreichbar;
  - (o) ein Endzertifikat, dessen Extended Key Usage `serverAuth` nicht enthält;
  - (p) ein Zertifikat mit Platzhalter im äußersten linken Label und eines mit Platzhalter in einem anderen Label;
- zusätzlich je Verbindung nach SPEC-267 Nr. 1 (c) (Datenhaltung, LDAPS und StartTLS, JDBC-Connector, Broker,
  Workflow-Engine, OTLP-Export):
  - (q) eine Gegenstelle, die nur eine Suite, eine Gruppe oder ein Signaturverfahren außerhalb des Profils anbietet;
- zusätzlich die Abweichung der Rückrufprüfung (SPEC-293):
  - (r) `TRANSPORT_TLS_REVOCATION_CHECK = OFF` mit Begründung nur für Ziel A, OCSP-Responder und Sperrliste nicht
    erreichbar, bei Ziel A und bei Ziel B; zusätzlich für Ziel A eine Gegenstelle mit einem Endzertifikat ohne
    `serverAuth`;
- zusätzlich die Geltungsbereiche je Verbindung ohne Zielsystem (SPEC-267 Nr. 11 c)):
  - (s) `TRANSPORT_TLS_REVOCATION_CHECK = OFF` mit Begründung nur für die Verbindung `persistence`, OCSP-Responder und
    Sperrliste nicht erreichbar, bei der Datenhaltung, beim Broker und bei Ziel A, im Framework und in Läufen der
    Schema-App. Läufe der Schema-App gegen eine Datenbank mit Grundschema: `plan` und `migrate` eines Principals mit
    `schema.publish` und `migrate` eines Principals ohne `schema.publish`; gegen eine leere Datenbank (ohne
    Audit-Tabelle, SPEC-267 Nr. 11 i)): `plan`, `migrate` eines Principals ohne `schema.publish`, `migrate` mit einem
    Fehler im Skript `n` = 1 (Test-Runner mit Fehlerinjektion, SPEC-281 Nr. 4) und `migrate` des Anfangsstands mit
    `schema.publish`, in dieser Reihenfolge gegen dieselbe Datenbank;
  - (t) `TRANSPORT_TLS_RSA_MIN_BITS = 2048` mit Begründung global, 3000 für die Verbindung `broker` und für Ziel A, je
    eine Gegenstelle mit einem Endzertifikat mit 2048 Bit beim Broker, bei Ziel A, bei Ziel B und beim OTLP-Export;
  - (u) `TRANSPORT_TLS_RSA_MIN_BITS = 2048` mit Begründung nur für die Verbindung `oidc-issuer`, ein Issuer und Ziel A
    je mit einem Endzertifikat mit 2048 Bit;
- zusätzlich beide Wege im selben Geltungsbereich (SPEC-267 Nr. 11 b)):
  - (v) `TRANSPORT_TLS_RSA_MIN_BITS` für Ziel A in der Konfiguration und im Richtlinienobjekt, einmal beide 2048 mit
    derselben Begründung, einmal 2048 und 2560, einmal beide 2048 mit verschiedenen Begründungen, je mit einem
    Endzertifikat mit 2048 Bit bei Ziel A

Anm. 6:

- (a) bis (e) und (f) mit SHA-1: Verbindung nicht aufgebaut, keine Zugangsdaten gesendet, `TRANSPORT_NOT_SECURED`, kein
  Rückfall auf unverschlüsselt;
- (f) mit SHA-256: Verbindung aufgebaut;
- (g) Verbindung aufgebaut, je ein Audit-Ereignis `SECURITY_POLICY_RELAXED` mit Parameter, altem Wert 3000, neuem Wert
  2048, Geltungsbereich und Begründung (`policyChange.justification`), ohne Zugangsdaten, und Eintrag in
  `tlsDeviations` mit der Begründung;
- (h) Ziel A aufgebaut, Ziel B abgewiesen mit `TRANSPORT_NOT_SECURED`, das Ereignis nennt nur Ziel A und die
  Begründung;
- (i) Start abgewiesen mit `TRANSPORT_CONFIGURATION_INVALID`, keine Verbindung, beide Wege liefern dasselbe Ergebnis;
  der Lauf der Schema-App endet mit Exit 2 vor jedem Datenbankzugriff, mit demselben Code als Ursache im Bericht;
- (j) abgewiesen mit `TRANSPORT_NOT_SECURED`, keine Zugangsdaten gesendet; die Verschärfung ist eine Abweichung von
  der Voreinstellung: ein Audit-Ereignis `SECURITY_POLICY_RELAXED` mit altem Wert `ALLOW`, neuem Wert `DENY`,
  Geltungsbereich und Begründung und ein Eintrag in `tlsDeviations` mit der Begründung;
- (k) es gibt keine solche Operation (`OPERATION_UNKNOWN`, 404 des REST-Adapters), die Einstellung bleibt unverändert;
- (l) Start abgewiesen mit `TRANSPORT_CONFIGURATION_INVALID`, keine Verbindung, auch beim globalen `OFF` mit
  Begründung; der Lauf der Schema-App endet mit Exit 2 vor jedem Datenbankzugriff, mit demselben Code als Ursache im
  Bericht;
- (m), (n) und (o) Verbindung nicht aufgebaut, keine Zugangsdaten gesendet, `TRANSPORT_NOT_SECURED`;
- (p) mit Platzhalter im äußersten linken Label aufgebaut, das andere abgewiesen mit `TRANSPORT_NOT_SECURED`;
- (q) Verbindung nicht aufgebaut bzw. (Broker und Workflow-Engine, SPEC-267 Nr. 1 (c) b)) der angebotene Parameter
  außerhalb des Profils als Befund `FAIL` im Bericht;
- (r) Ziel A aufgebaut, die Gegenstelle ohne `serverAuth` weiterhin abgewiesen mit `TRANSPORT_NOT_SECURED` (die übrige
  Prüfung gilt); Ziel B abgewiesen mit `TRANSPORT_NOT_SECURED`, keine Zugangsdaten gesendet; ein
  Audit-Ereignis `SECURITY_POLICY_RELAXED` mit altem Wert `REQUIRE`, neuem Wert `OFF`, Geltungsbereich Ziel A und
  Begründung und ein Eintrag in `tlsDeviations`;
- (s) Datenhaltung aufgebaut (das Framework startet, der Lauf der Schema-App erreicht die Datenbank), Broker und Ziel A
  nicht aufgebaut mit `TRANSPORT_NOT_SECURED`, keine Zugangsdaten gesendet; im Framework ein Audit-Ereignis
  `SECURITY_POLICY_RELAXED` mit Geltungsbereich `connection:persistence`, Begründung und dem Akteur `bootstrap` und ein
  Eintrag in `tlsDeviations`. Läufe der Schema-App (SPEC-267 Nr. 11 i)), jeder mit dem Eintrag in `tlsDeviations`
  seines Berichts: gegen die Datenbank mit Grundschema je Lauf genau ein Ereignis `SECURITY_POLICY_RELAXED` mit
  `connection:persistence`, Begründung und Akteur `schema-app`, das in der Kette vor jedem anderen Ereignis dieses
  Laufs steht, auch beim abgewiesenen `migrate` (vor dessen `SCHEMA_PUBLISH` mit `REJECTED`) und beim `plan`, das
  sonst nichts schreibt; gegen die leere Datenbank enden `plan`, der abgewiesene `migrate` und der `migrate` mit dem
  Fehler im ersten Skript mit Exit 2 und `TRANSPORT_DEVIATION_NOT_AUDITABLE` (beim abgewiesenen daneben
  `ACCESS_DENIED`), danach trägt die Datenbank keine Tabelle des Grundschemas und kein Audit-Ereignis; der `migrate` des
  Anfangsstands endet mit Exit 0, und das Ereignis `SECURITY_POLICY_RELAXED` ist das erste Ereignis der Kette, vor
  `SCHEMA_PUBLISH`;
- (t) Broker und Ziel A nicht aufgebaut mit `TRANSPORT_NOT_SECURED`, Ziel B und OTLP-Export aufgebaut; ein
  Audit-Ereignis mit Geltungsbereich `global`, keines für `broker` und Ziel A (ihre wirksame Einstellung ist die
  Voreinstellung), und `tlsDeviations` führt nur den globalen Eintrag;
- (u) Discovery-Dokument und JWKS abgerufen, ein Token des Issuers angenommen; Ziel A nicht aufgebaut mit
  `TRANSPORT_NOT_SECURED`; ein Audit-Ereignis mit Geltungsbereich `connection:oidc-issuer` und Begründung;
- (v) mit gleichem Wert und gleicher Begründung Ziel A aufgebaut und genau ein Audit-Ereignis mit Geltungsbereich
  `target:<targetId>`; mit verschiedenem Wert oder verschiedener Begründung Start abgewiesen mit
  `TRANSPORT_CONFIGURATION_INVALID`, keine Verbindung

Anm. 7: Rollenmatrix der Beispieldomäne mit fünf Principals: (1) uneingeschränkte Leseberechtigung für den Typ, (2) auf
einzelne Objekte eingeschränkte Leseberechtigung, (3) keine Leseberechtigung für den Typ, (4) Leseberechtigung für O,
aber nicht für das geschützte Attribut A, das einen Canary trägt, (5) uneingeschränkte Leseberechtigung für den Typ wie
(1), aber für das `@Indexed`-Attribut B eine Attributregel, die die Policy je Objekt entscheidet: B ist für (5) nur bei
Objekten der Abteilung X lesbar (sonst `HIDE`); für (1) bis (4) ist B bei jedem Objekt lesbar, das sie lesen dürfen.
Fixture für B: zwei Objekte mit B = v, eines in Abteilung X und eines in Abteilung Y, und ein Objekt in Abteilung X mit
B = w als einziger Treffer von w.

- Je Principal:
  - (a) O lesen mit der Festlegung `HIDE` für A, mit `DENY` und ohne Festlegung;
  - (b) A ohne Festlegung schreiben;
  - (c) ein Objekt ohne Policy-Festlegung lesen;
  - (d) eine nicht vorhandene Kennung und ein nicht lesbares Objekt lesen;
  - (e) eine Relation auf ein nicht vorhandenes und auf ein nicht lesbares Ziel anlegen und ein Objekt löschen, das ein
    nicht lesbares Objekt referenziert;
  - (f) Listen: `GET /v1/types` ohne `schema.read`, die Sammel-Wiederaufnahme (SPEC-219) mit Berechtigung für einen
    Teil der Aufträge und die Gleichheitsauswahl (`GET /v1/objects` und `findByAttribute`, SPEC-287, SPEC-238 Nr. 3)
    über ein `@Indexed`-Attribut mit drei Treffern, deren erster für (2) nicht lesbar ist, mit `limit` 1, über A,
    das weder pseudonymisiert ist noch `@Indexed` oder `@Unique` trägt, und über B nach v und nach w;
  - (g) Antworten, Event-Payloads (SPEC-020) und Fehlermeldungen aller Fälle

Anm. 8:

- (a) `HIDE` und ohne Festlegung: A fehlt, die übrigen Attribute werden geliefert; `DENY`: `ACCESS_DENIED`; nie beides;
- (b) `ACCESS_DENIED`, Zustand unverändert;
- (c) `ACCESS_DENIED` ohne Werte;
- (d) `OBJECT_NOT_FOUND` nur für (1) und (5), sonst `ACCESS_DENIED`, und ein nicht lesbares Objekt nie mit einem
  anderen Code als `ACCESS_DENIED`;
- (e) `RELATION_INVALID` für beide Ziele ununterscheidbar, `OBJECT_REFERENCED` nennt nur die Kennungen lesbarer
  Referenzierer;
- (f) `ACCESS_DENIED` bzw. eine Antwort, die je Auftrag nur Kennung und `RESUMED` oder `REJECTED` nennt; die
  Gleichheitsauswahl liefert für (1) und (5) alle Treffer, für (2) nur die lesbaren, wobei `limit` und `nextCursor` nur
  sie zählen und Seiten und Cursor dieselben sind wie bei einem Bestand ohne das nicht lesbare Objekt, für (3)
  `ACCESS_DENIED`, und die Auswahl über A ist für (4) `ACCESS_DENIED`, nie `QUERY_ATTRIBUTE_NOT_INDEXED`, gleich ob für
  A `HIDE`, `DENY` oder keine Festlegung gilt und ob ein Treffer besteht (Prüfreihenfolge SPEC-238 Nr. 3 c)); die
  Auswahl über B ist für (5) nach v und nach w `ACCESS_DENIED`, auch nach w, dessen einziger Treffer B für (5) lesbar
  trägt (B ist nicht bei jedem Objekt lesbar, das (5) lesen darf, SPEC-238 Nr. 3 c) (2)); für (1) und (4) liefert sie
  nach v beide Objekte und nach w das eine, für (2) nur die lesbaren, für (3) `ACCESS_DENIED`;
- (g) der Canary fehlt überall;
- in allen Fällen keine Mutation, keine Outbox (SPEC-126).
- Die Listenoperationen des REST-Vertrags über Objekte und Aufträge (§6) sind die Gleichheitsauswahl (SPEC-287) und die
  Sammel-Wiederaufnahme (SPEC-219); beide prüft die Matrix nach (f)

`SEC-03` benötigt getrennte Nachweise für erfolgreichen Audit-Pfad und Rollback bei Audit-Persistenzfehler. `SEC-04`
sucht Canary in **allen** gesammelten Exporten, auch Fehlerlogs. `SEC-10` ist eine Policy-Prüfung und kann die
Sicherheit beliebigen JVM-Codes nicht garantieren. Als Beispiele unter `tests/security/fixtures/` sind vorzusehen und
konkretisieren `SEC-01`, `SEC-02`, `SEC-06` und `SEC-07` exemplarisch (`SEC-01` mit beiden Angriffsvarianten); jeder
Testfall ohne ausführbare Implementierung hat den Status `NOT_IMPLEMENTED` (SPEC-121 Nr. 2) und darf nicht als abgedeckt
markiert werden.

### SPEC-058 — Abnahmekriterien und Review-Grenzen

Ein Security-Gate gilt nur dann als technisch nachgewiesen, wenn die ausführbare Implementierung, ein reproduzierbarer
CI-Lauf und ein schema-validierter Report für denselben Commit/Artefakt-Digest vorliegen. Dokumentenchecks prüfen nur
die **Konsistenz der Spezifikation**. Ein Security-Gate ohne ausführbare Implementierung hat den Status
`NOT_IMPLEMENTED` und ist nicht grün (SPEC-121 Nr. 2). Hohe/kritische offene Bedrohungen dürfen nicht stillschweigend
als mitigiert gelten. Die Gate-Schwellenwerte gibt der Security Owner frei (SPEC-202).

### SPEC-202 — Rollen und Freigaben
1. **Security Owner:** Die Rolle `security-owner` hat eine benannte Vertretung; die Besetzung führt die
   Berechtigungskonfiguration des Repositories, nicht dieses Dokument. Der Security Owner ist Owner aller Einträge der
   Risikoregister (SPEC-113, SPEC-115, SPEC-156) und bewertet nach SPEC-114, besetzt die Allowlist der
   Freigeber-Schlüssel (SPEC-185), genehmigt Ausnahmen und Risikoakzeptanzen (SPEC-056, SPEC-071) und verantwortet die
   Policy der Keycloak-Anbindung (SPEC-095).
2. **Release-Manager:** Die Rolle `release-manager` hat eine benannte Vertretung und verantwortet die Freigabe eines
   Release.
3. **Inkompatible Releases:** Die Freigabe eines Release mit bewusst inkompatiblem API-Bruch erteilen Release-Manager
   und Security Owner gemeinsam; `approvedBy` (SPEC-079) trägt beide, und fehlt einer, blockiert das Gate.
4. **Ausnahmen:** Eine Ausnahme oder Risikoakzeptanz gilt höchstens `EXCEPTION_MAX_DURATION` (SPEC-194) und ist einmal
   verlängerbar; eine zweite Verlängerung wird abgewiesen. Genehmiger und Antragsteller sind verschiedene Principals.
5. **Freigabeschwelle:** Ein Restrisiko der Stufe hoch oder kritisch blockiert die Freigabe ohne Risikoakzeptanz
   (SPEC-114 Nr. 4); die Einstufung `inherentRisk` je Bedrohung trifft der Security Owner, `residualRisk` folgt der
   Regel in SPEC-039.
6. **Betreiber der Installation:** Er verantwortet die Signaturschlüssel der Audit-Prüfpunkte (Besetzung, Rotation,
   Widerruf, Kompromittierungsmeldung; SPEC-207, SPEC-222 Nr. 6); das ist keine Rolle des Repositories, und der Security
   Owner führt sie nicht.
7. **Lieferumfang-Erklärung:** Eine Änderung der Erklärung (`DeliveryDeclaration`, SPEC-067) erfolgt nur durch
   Release-Manager und Security Owner gemeinsam; `declaredBy` trägt beide, und fehlt einer, ist die Änderung unwirksam
   und das Gate blockiert. Die Wahl der Ziele trifft der Auftraggeber
   ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)); die beiden Rollen halten sie im Repository fest.
8. **Aufheben einer Sicherheitssperre:** Die Berechtigung `identity.lifecycle.release-hold` (SPEC-224 Nr. 3) teilt die
   Policy der Installation ausschließlich dem Security Owner und seiner benannten Vertretung zu; die Besetzung führt die
   Berechtigungskonfiguration der Installation wie in Nr. 1. Wer eine Sicherheitssperre auslöst, braucht
   `identity.lifecycle.deactivate`, nicht `release-hold`. Die Vier-Augen-Regel (SPEC-224 Nr. 4) verbietet dem Principal,
   der die Sperre ausgelöst hat, sie aufzuheben oder durch einen Wechsel nach `LEFT` zu beenden, auch wenn er die Rolle
   trägt ([LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität)).
9. **Pseudonymisierung:** Der Betreiber der Installation verantwortet die Pseudonymisierungsschlüssel (Erzeugung,
   Verwahrung, Sicherung, Einführung, Ruhestellung, Widerruf, Kompromittierungsmeldung und Vernichtung, SPEC-236 Nr. 3
   und Nr. 4) und die Tresor-Datenbankrolle; das ist keine Rolle des Repositories. Die Policy
   der Installation teilt die Berechtigungen `pseudonym.reidentify.request`, `pseudonym.reidentify.approve`,
   `pseudonym.reidentify.target` und `schema.pseudonymization.approve` ausdrücklich zu (SPEC-239 Nr. 1, SPEC-241 Nr. 2);
   eine Person soll nicht zugleich `request` und `approve` für dieselben Objekte tragen, und `target` trägt nur der
   Systemkontext der Provisionierung. Das Threat Model führt die Restrisiken (THR-028 bis THR-030).
10. **Schema-App:** Den Lauf der Schema-App (`plan`, `migrate`, `rollback`) darf ein Principal mit der Berechtigung
    `schema.publish` starten (SPEC-269 Nr. 5); die Policy der Installation teilt sie ausschließlich dem Betreiber der
    Installation zu (Pipeline-Identität oder benannte Person; die Besetzung führt die Berechtigungskonfiguration der
    Installation). Die Freigaben eines Laufs mit `schema.destructive.approve` bzw. `schema.pseudonymization.approve`
    (Nr. 9) erteilt ein zweiter Principal mit dem Kommando `approve`, nie der Starter des freigegebenen Laufs (SPEC-269
    Nr. 8). Der Betreiber verantwortet die Rolle der Schema-App in der Datenbank und ihre Zugangsdaten (SPEC-257 Nr. 3);
    das Framework in der Anwendung braucht sie nicht (SPEC-257 Nr. 3). Der Security Owner ist Owner des
    Risikoeintrags THR-032 (SPEC-113).
11. **TLS-Abweichungen:** Der Betreiber der Installation entscheidet und verantwortet jede Abweichung der
   TLS-Einstellungen von der Voreinstellung (SPEC-267 Nr. 11), der Entwickler der Anwendung die im Code gesetzte; das
   ist keine Rolle des Repositories. Kein Client der Schnittstellen des Systems kann sie ändern.
   Der Security Owner prüft im Release-Nachweis den Abgleich (SPEC-251) und den Bericht `tlsDeviations` der Läufe des
   Projekts.

## 9. End-to-End-Teststrategie und ausführbare Verträge

Technische Ausführung von
[`LH-FA-22`](lastenheft.md#lh-fa-22--end-to-end-tests-für-embedded-runtime-und-betriebsadapter) und
[`LH-FA-23`](lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e).

### SPEC-083 — E2E-Szenarioformat

Ein versioniertes JSON-Fixture enthält `schemaVersion`, `scenarioId`, `requirementIds`, `runtimeScope`, `setup`,
`steps`, `expected`, `timeoutMs` (Standard: die Deadline der Szenarioklasse, SPEC-175, SPEC-209) und `evidence`. Jeder
Schritt nennt einen öffentlichen Driving-Port-Command oder eine kontrollierte Fault-Injection-Aktion. `expected` enthält
mindestens `objectState`, `decisionTrace`, `processState`, `audit`, `outbox`, `snapshotVersion` und `externalEffects`;
unzutreffende Felder müssen begründet als `notApplicable` markiert sein. Fixture-Schema und Beispiele sind unter
`tests/e2e/` abzulegen. Testfälle dürfen keine IAM-Fachobjekte voraussetzen.

### SPEC-084 — E2E-Runner und Orakel

Ein gemeinsamer Runner lädt **dasselbe** Fixture in `embedded` und in jedes ausgelieferte Betriebsadapter-Artefakt;
Runtime-Adapter (`embedded` und je ausgeliefertem Betriebsadapter-Artefakt `distributed`, SPEC-121 Nr. 3) starten reale
Framework-Komponenten und kontrollierte Testdoubles nur an externen Systemgrenzen. Der Runner vergleicht kanonisierte
fachliche Zustände, stabile Decision-Trace-Felder, Audit-Korrelation, Outbox-/Prozesszustände und externe
Effektjournale. Nicht verglichen werden technische IDs, Uhrzeiten, interne Nachrichtenreihenfolgen oder
Transportdetails, sofern sie keine fachliche Invariante darstellen. Jeder Test startet aus isoliertem Seed-Zustand mit
fixierter Clock und gepinnter Regelversion.

Bezug: [LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) (Reproduzierbare End-to-End-Abnahme) und
[LH-QA-22](lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) (Nachweis vollständiger Prozesswirkungen):
die Zustandsorakel und Effektjournale sind der Inhalt dieses Abschnitts, das begrenzte Polling steht in SPEC-087.

### SPEC-085 — Verbindlicher Framework-E2E-Katalog

| ID | Ablauf | Fachliches Orakel | Runtimes |
|---|---|---|---|
| E2E-001 | Objekttyp im Typmodul der Beispieldomäne deklarieren und registrieren, dann generisches Objekt anlegen | Snapshot abgeleitet und veröffentlicht, Instanz gegen ihn validiert, mit Schema-Version gespeichert; Zustand, Audit und Outbox konsistent; kein Typ und kein Feld wurde zur Laufzeit angelegt; derselbe Snapshot in beiden Runtimes (SCHEMA-E2E-002) | beide |
| E2E-002 | Abhängiges Attribut ändern; Neuberechnung über Relationen: eine Regel auf X liest über den Pfad X → Y → Z ein Attribut von Z; Z ändern, die Relation Y → Z löschen und neu anlegen, jeder Schritt nach der Verarbeitung des vorigen; zwei Objekte Z1 und Z2 mit derselben `version` kurz nacheinander ändern; ein Ereignis doppelt zustellen | Deterministische Neuberechnung und Decision Trace; je Ursache genau eine Aufgabe für X mit `causeId` und `causeVersion` der Ursache ([LH-FA-03.a](#lh-fa-03a--recalculation)), X trägt danach den Wert aus dem aktuellen Z bzw. den Wert ohne Z; die Änderungen von Z1 und Z2 ergeben zwei Aufgaben, das doppelt zugestellte Ereignis keine weitere; in beiden Runtimes dieselben Aufgaben und dasselbe Ergebnis | beide |
| E2E-003 | Regelpaket veröffentlichen | SoD, Digest, atomare Aktivierung, Ablehnung bei Manipulation | beide |
| E2E-004 | Prozess mit einer idempotenten Activity ausführen, die einen externen Effekt an einem kontrollierten Zielsystem der Beispieldomäne auslöst | Statusübergänge der Prozessinstanz (SPEC-124) sowie genau erwartete Wirkung am Zielsystem; Provisionierungsaufträge sind IAM-Fachobjekte und stehen in den Anwendungs- und Adapter-E2E (SPEC-155) | beide |
| E2E-005 | Crash nach Commit, Wiederanlauf und Replay | Keine verlorene oder doppelte fachliche Wirkung | beide |
| E2E-006 | Unberechtigter Command, auch mit veralteter erwarteter Version | `ACCESS_DENIED` statt `OBJECT_VERSION_CONFLICT`, keine Mutation, keine Outbox, keine Zielwirkung | beide |
| E2E-007 | Konkurrierende Objektversionen | Konflikt statt stillem Lost Update | beide |
| E2E-008 | Snapshot-Wechsel während Auswertung; gepinnter Snapshot fehlt lokal | Laufender Request bleibt an alte Version gebunden; fehlt der Snapshot, Abbruch mit `RULE_SNAPSHOT_UNAVAILABLE` vor jeder Mutation | beide |
| E2E-009 | Audit und Telemetrie | Audit vollständig, keine Secrets in Traces/Logs | beide |
| E2E-010 | Zugriff über Installationsgrenzen: zwei getrennte Installationen A und B, ein Principal nur in A berechtigt | Zugriff auf B verweigert; kein Datenleck, keine Mutation, kein Ereignis in B | beide |
| E2E-011 | Löschumfang: Objekt O ohne eingehende Referenzen, mit Versionshistorie und einem noch nicht zugestellten Outbox-Ereignis, das Attributwerte von O trägt (synthetische Personendaten); O löschen | O ist nicht mehr lesbar; Versionshistorie und die Attributwerte im Outbox-Ereignis sind entfernt; ein Payload-Scanner mit den synthetischen Werten findet in Objektspeicher, Versionshistorie, Outbox und Aufträgen keinen Treffer; das Audit-Ereignis der Löschung trägt nur Kennungen, und das Löschprotokoll trägt `{ objectId, deletedAt }` (SPEC-125); Aufträge der Provisionierung: `PROV-E2E-011` (SPEC-155), Löschung nach einem Restore: Restore-Test (SPEC-203 Nr. 4 (c)) | beide |
| E2E-012 | Relationen und Restrict: eine Relation, die die veröffentlichte Kardinalität überschreitet, und eine auf ein nicht vorhandenes Ziel; O löschen, solange P es referenziert; die Relation löschen, danach O löschen | `RELATION_INVALID`, weder Relation noch Outbox-Ereignis; `OBJECT_REFERENCED`, O und P unverändert; die gelöschte Relation ist nicht mehr lesbar und die Löschung auditiert, P bleibt bis auf die Referenz unverändert; danach gelingt die Löschung von O (SPEC-125) | beide |
| E2E-013 | Prozessdefinition mit unbekanntem Step-Typ und mit `INVOKE_ACTIVITY` für eine Activity außerhalb der registrierten Menge veröffentlichen (SPEC-186 Nr. 1); ein passendes Ereignis zweimal zustellen | `PROCESS_DEFINITION_INVALID` mit dem Fehlerpfad der Definition, die aktive Definition bleibt; für das doppelt zugestellte Ereignis entsteht genau eine Instanz je `(definitionId, triggerEventId)` mit Definition-Version, Status und Korrelations-ID (SPEC-124) | beide |
| E2E-014 | Deklarative Kundenlogik: Regelpaket- und Prozessentwürfe mit Ausdrücken, die eine nicht freigegebene Funktion aufrufen (Shell-, SQL- und Reflection-Payload, etwa ein Funktionsname `exec`, `sql` oder ein Klassenpfad); ein Textliteral mit demselben Shell- bzw. SQL-Text; Gegenfall: ein Entwurf nur mit Funktionen aus SPEC-186 Nr. 2 | Die Entwürfe mit nicht freigegebener Funktion werden beim Veröffentlichen mit `RULE_PACKAGE_REJECTED` bzw. `PROCESS_DEFINITION_INVALID` abgewiesen, ohne ausgeführt zu werden: kein Eintrag im Effektjournal der Testdoubles (SPEC-086), kein Zustands- und kein Outbox-Delta, ein Zähler der Nebenwirkungen bleibt 0; der aktive Digest bleibt unverändert; das Textliteral bleibt ein Wert und wird nicht ausgeführt; der Gegenfall wird veröffentlicht | beide |
| E2E-015 | Telemetrie: ein Command über den REST-Driving-Adapter mit W3C-Trace-Kontext, der ein Outbox-Ereignis und einen Worker-Auftrag erzeugt; Export über OTLP an einen Test-Empfänger (OpenTelemetry Collector der Testumgebung, SPEC-132); synthetische Secrets in Eingabe und Header; danach ein nicht erreichbarer Empfänger | Am Test-Empfänger kommen Traces, Metriken und Logs über OTLP an; die Spans von Command, Outbox-Ereignis und Worker-Auftrag tragen denselben Trace-Kontext und dieselbe `correlation_id` (SPEC-131); ein Payload-Scanner findet die Secrets in keinem Export (SPEC-128, SPEC-029); bei nicht erreichbarem Empfänger gelingt die fachliche Transaktion (SPEC-132) | beide |
| E2E-016 | Vertragsversion: ein v1-Command (`PATCH /v1/objects/{id}`, SPEC-018) mit Authentisierung und Korrelations-ID; ein v1-Consumer verarbeitet `ObjectChanged.v1` mit einem zusätzlichen optionalen Feld; eine Anfrage mit unbekannter Vertragsversion (`/v2/…`) und eine mit unzulässiger Payload | Die Antwort trägt stabile Identität und Version; die Korrelations-ID steht im Outbox-Ereignis (SPEC-003) und im Audit-Ereignis (SPEC-123); der Consumer verarbeitet die bekannten Felder unverändert (Kompatibilitätsregel, [LH-FA-08.a](#lh-fa-08a--api-versionierung)); unbekannte Version `UNSUPPORTED_CONTRACT_VERSION` (REST: 400), unzulässige Payload `SCHEMA_VALIDATION_FAILED`, jeweils ohne Mutation und ohne Outbox | beide |
| E2E-017 | Transaktionsadapter: das Framework ohne angebundenen Transaktionsadapter (keine Implementierung von `UnitOfWork`, SPEC-026) starten und danach eine Anfrage senden | Start abgewiesen mit `TRANSACTION_ADAPTER_NOT_CONFIGURED` (SPEC-120, [LH-FA-10.a](#lh-fa-10a--transaktionaler-monolith)), bevor eine Anfrage angenommen wird; die Anfrage erreicht keinen Use Case; die Datenhaltung ist unverändert (Anweisungsprotokoll der Testdatenbank ohne Anweisung des Prüflings, SPEC-086) | beide |
| E2E-018 | Zyklische Regelabhängigkeit: ein Regelpaket ist veröffentlicht; ein neuer Entwurf mit einer direkten (A aus B, B aus A) und einer transitiven Abhängigkeit (A aus B, B aus C, C aus A) wird zur Veröffentlichung angefordert | Je Entwurf `RULE_CYCLE_DETECTED` (SPEC-011) mit den Regelkennungen des Zyklus, keine neue Paketversion, die zuletzt veröffentlichte Version bleibt aktiv; eine danach begonnene Auswertung nutzt sie, und kein Recalculation-Auftrag entsteht ([LH-FA-03](lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)) | beide |
| E2E-019 | Simulation: ein veröffentlichtes Regelpaket mit Abhängigkeiten; ein berechtigter Principal simuliert eine Teständerung eines Objekts mit `evaluate` und `simulate = true` (SPEC-025); danach dieselbe Simulation durch einen Principal ohne Leseberechtigung | Das Ergebnis nennt die betroffenen Objekte, die verwendete `rulePackageVersion`, die begründete Entscheidung (Decision Trace mit `persisted=false`, SPEC-029) und die erwarteten Folgeaktionen; Objektzustand, Versionen, Outbox, Aufträge und Zielsysteme sind unverändert (Effektjournal der Testdoubles leer, SPEC-086); ohne Berechtigung `ACCESS_DENIED` ([LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)) | beide |

Die Szenarien E2E-001 bis E2E-019 sind verbindliche Zielabdeckung. Die Szenarien laufen mit mindestens einer
Beispieldomäne ohne IAM-Bezug; sie trägt den Nachweis der zweiten Beispieldomäne
([`LH-RB-04`](lastenheft.md#lh-rb-04--eigenständiger-framework-kern)). UI-/IAM-JML-Szenarien werden separat in den
Anwendungs- und Adapter-E2E gepflegt (SPEC-090).

### SPEC-086 — Testumgebung und Runtime-Matrix

`embedded`: die Referenzanwendung (SPEC-283) als Testanwendung in einer JVM, echte Testdatenbank (PostgreSQL,
SPEC-187)/Transaktion, lokaler Outbox-Worker und kontrolliertes Connector-Zielsystem; **kein** Kubernetes, Kafka oder
Temporal. `distributed`: echte Services mit Broker (Kafka), Datenbank (PostgreSQL), Workflow-Engine (Temporal) und
Worker in reproduzierbarer Containerumgebung (SPEC-187); Kubernetes-Deployment zusätzlich mit Kind/k3d oder
gleichwertiger Umgebung. Externe Systeme werden über kontrollierte HTTP-/Event-Testdoubles mit Effektjournal abgebildet.
Tests isolieren Schemas/Topics/Namespaces und löschen Daten nach Lauf; produktive Credentials/Zielsysteme sind
ausgeschlossen.

### SPEC-087 — Asynchronität, Fehler und Recovery

Der Runner pollt fachliche Zustände mit monotoner Deadline (`TEST_DEADLINE_BUDGET` bzw. der Deadline der Szenarioklasse,
SPEC-175, SPEC-209) und konfigurierbarem Backoff (`TEST_POLL_BACKOFF`, SPEC-176); keine fixen `sleep()`-Wartezeiten als
Synchronisationsmechanismus. Crash-Fixtures definieren exakt den Fehlerpunkt (vor Commit, nach Commit/vor Zustellung,
während Consumer-Verarbeitung). Ein Timeout, nicht erreichbare Infrastruktur oder nicht beobachtbarer Zustand ist
`ERROR`, nicht `PASS`. Wiederholungen dürfen fachliche Effekte nicht verdoppeln. Fault Injection muss reproduzierbar und
vom Test orchestriert sein.

Bezug: [LH-QA-22](lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen); die Crash-Fixtures dienen zugleich
dem Nachweis von [LH-QA-02](lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).

### SPEC-088 — CI-Stufen, Make-Targets und Exit-Codes

| Stufe | Verpflichtende Tests | Gate |
|---|---|---|
| Pull Request | `make e2e-embedded` mit gekennzeichnetem Smoke-Subset | Merge blockieren bei Fehler |
| Main/Integration | `make e2e-embedded`, `make e2e-distributed`, `make e2e-conformance` vollständige Pflichtfälle | Release-Kandidat blockiert |
| Release | Vollständige Dual-Runtime-E2E inklusive Crash/Replay, Security-Assertions, Kubernetes-Deployment-Smoke, Reportprüfung | Veröffentlichung blockiert |
| Nightly | Längere Chaos-/Last-/Resilienzläufe | Nicht automatisch grün; kein Pflichtcheck von Merge oder Release |

`make e2e-report` validiert Berichte und Abdeckungsmatrix. `make e2e-conformance` vergleicht ganze Szenarioläufe beider
Runtimes über den normalisierten Ergebnis-Digest (SPEC-089); `make conformance-check` (SPEC-036) vergleicht dagegen
Port-Contract- und Konformitätsfixtures und bleibt ein eigenes Gate. Der Kubernetes-Deployment-Smoke läuft in der
Release-Stufe als Teil von `make e2e-distributed` und wird im Bericht getrennt ausgewiesen. Die Exit-Codes folgen
SPEC-121 Nr. 4 (`1` bei Assertion-/Parity-Fehler, `2` bei Konfiguration, Infrastruktur, fehlendem Runner oder Nachweis).
Sonstige Exit-Codes sind Fehler. `BLOCKED`, `SKIPPED`, `ERROR`, `UNKNOWN` oder fehlende Pflichtresultate blockieren;
dokumentierte Risikoakzeptanz wandelt keinen fehlenden Test in `PASS` um. Liefert das Release kein
Betriebsadapter-Artefakt aus, entfallen `make e2e-distributed` und der Teil von `make e2e-conformance`, der einen
Betriebsadapter betrifft; der Bericht weist sie als `NOT_DELIVERED` aus (SPEC-121 Nr. 3).

Der Kubernetes-Deployment-Smoke prüft zusätzlich die Reihenfolge je Release: neues Release der Anwendung ohne Lauf der
Schema-App und mit ihm (`SCHEMA-E2E-016`, SPEC-258).

### SPEC-089 — E2E-Reportvertrag

Pro Test und Runtime: JUnit XML sowie JSON nach `tests/e2e/report.schema.json` mit `schemaVersion`, `runId`, `commit`,
`artifactDigest`, `scenarioId`, `runtime`, `runtimeDelivery`, `connectorDelivery`, `status`, `durationMs`, `assertions`,
`evidenceRefs`, `toolVersion`, `normalizedResultDigest`. Der Paritätsreport vergleicht `normalizedResultDigest` und
dokumentiert bei Abweichungen einen strukturierten Diff. Reports werden mit Build-ID archiviert; fehlende, doppelte oder
nicht zugeordnete Resultate blockieren. Keine Secrets in Belegen. `runtimeDelivery` (Abbildung Runtime → Wert) und
`connectorDelivery` (Abbildung Zielkennung → Wert über alle Ziele) sind Pflichtfelder mit den Werten `DELIVERED` oder
`NOT_DELIVERED` (SPEC-121 Nr. 3 und Nr. 5); ein Bericht ohne diese Felder oder mit einem Ziel bzw. einer Runtime
außerhalb der Abbildung gilt als unvollständig und blockiert. Erwartet werden die Resultate der Läufe, die die
Lieferumfang-Erklärung (SPEC-067) als ausgeliefert benennt und das Release-Manifest deckt; für `NOT_DELIVERED` werden
keine Resultate erwartet.

### SPEC-090 — Abgrenzung und Abnahme

Framework-E2E prüfen nur generische fachliche Workflows. IAM-/IGA-spezifische Joiner-Mover-Leaver-, Antrags-,
Rezertifizierungs- und UI-E2E liegen in der Referenzanwendung (der Lebenszyklus der Identität: SPEC-234; die
Pseudonymisierung: SPEC-242); sie dürfen Framework-E2E nicht ersetzen. Conformance- und Port-Contract-Tests bleiben
separate Gates; E2E ersetzt weder Unit-, Port-Contract-, Security-Negativ-, ABI-, SBOM- noch Architekturprüfungen. Ein
Gate ist erst **technisch nachgewiesen**, wenn Runner, isolierte Umgebung, Testdaten, Reports und reproduzierbare
CI-Läufe für denselben Commit/Artefakt-Digest vorliegen. Ein Gate ohne diese Nachweise hat den Status `NOT_IMPLEMENTED`
(SPEC-121 Nr. 2).

**Abgleich des Release-Nachweises:** `make release-evidence-check` gleicht jedes Gate, das der Release-Nachweis als
implementiert oder bestanden ausweist, gegen die archivierten Laufnachweise ab
([LH-QA-26](lastenheft.md#lh-qa-26--wartbarkeit-iam-publikations--und-kompatibilitätsqualität)): Zu jedem solchen Gate
muss ein Bericht mit `commit` und `artifactDigest` des Release und dem Status `PASS` vorliegen (SPEC-055, SPEC-074,
SPEC-081, SPEC-089). Ein ausgewiesenes Gate ohne Laufnachweis, mit dem Laufnachweis eines anderen Commits oder mit einem
anderen Status ist ein Befund (`FAIL`, Exit 1); ein Gate ohne Laufnachweis wird als `NOT_IMPLEMENTED` ausgewiesen.
Gegenprobe: Ein Release-Nachweis, der ein Gate ohne Laufnachweis ausweist, lässt das Gate fehlschlagen.

### SPEC-283 — Funktionsnachweis durch die Referenzanwendung
Die Referenzanwendung (Glossar des Lastenhefts) ist die vom Projekt gelieferte, lauffähige Anwendung, die die
Library als Embedded Runtime einbindet. Dieser Abschnitt legt ihren Status fest und welche Funktionen des Frameworks sie
und jedes ausgelieferte Betriebsadapter-Artefakt im E2E belegen; er fügt keine Anforderung hinzu, sondern ordnet
vorhandene Szenarien und Gates zu (SPEC-280).
1. **Status:** Die Referenzanwendung ist eine Nachweisanwendung und Teil des Release-Nachweises. Sie ist kein
   veröffentlichtes Artefakt der Library: Sie hat keinen Eintrag im BOM (SPEC-108) und trägt keine Kompatibilitätszusage
   (SPEC-063); ihre Bestückung steht in SPEC-187 und SPEC-282. Sie liegt im Geltungsbereich der Lizenz- und
   Supply-Chain-Prüfung des Release (SPEC-070, SPEC-115, SPEC-196): Ihre Abhängigkeiten, auch die Werkzeuge der
   Schema-Werkzeugkette, werden mit ihrer Lizenz geprüft, und Provenienz und SBOM erfassen sie wie die Schema-App der
   Bestückung (SPEC-072, SPEC-269 Nr. 7).
2. **Rolle im E2E:** Sie ist die Testanwendung der Runtime `embedded` (SPEC-086) und die Anwendung der Anwendungs- und
   Adapter-E2E (SPEC-090, SPEC-155, SPEC-234). Die Szenarien laufen in ihr und in jedem ausgelieferten
   Betriebsadapter-Artefakt (SPEC-121 Nr. 3) mit denselben Fixtures (SPEC-084), mit der Beispieldomäne ohne IAM-Bezug,
   wo das Szenario sie nennt (SPEC-085), und mit den IAM-Modulen, wo es IAM-spezifisch ist (SPEC-090).
3. **Liste der Funktionen:** Die Funktionen sind die Zeilen von SPEC-280, die in der Spalte „Referenzanwendung“ ein
   Szenario oder Gate tragen; nach [LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) trägt dort
   jede funktionale Anforderung, die eine Funktion der laufenden Anwendung beschreibt, mindestens ein Szenario.
   - a) Der Eintrag nennt das Szenario oder Gate und hinter dem Pfeil das Berichtsfeld, in dem der Nachweis steht. Die
     Liste ist geschlossen; eine weitere Funktion ist eine Änderung dieser Spezifikation (SPEC-121 Nr. 1).
   - b) Ein „—“ in der Spalte heißt: Die Kennung beschreibt keine Funktion der laufenden Anwendung. Bei einer
     LH-FA-Kennung steht hinter dem „—“ die Begründung als eine der Klassen Gate, Lieferung, Prozess (ein Entwicklungs-
     oder Freigabeprozess des Projekts) oder Dokumentation;
     bei einer LH-QA- oder LH-RB-Kennung nennt die Spalte „Nachweis“ die Prüfung.
   - c) „ausgenommen“ steht nur bei [LH-FA-26](lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) und
     [LH-FA-27](lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-optionale-betriebsadapter): Diese Funktionen
     belegen die externen Kotlin- und Java-Consumer-Anwendungen der Library-First-E2E (SPEC-105), nicht die
     Referenzanwendung.
   - d) Funktionen, deren Ziel optional ausgeliefert wird (Connectoren, OIDC-Adapter), sind belegt, soweit das Release
     es ausliefert, sonst weist der Bericht `NOT_DELIVERED` aus (SPEC-121 Nr. 5).
   - e) Einheit ist die LH-FA-Kennung
     ([LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)): Jede LH-FA-Kennung des Lastenhefts ist
     eine Zeile von `functionCoverage` und trägt ein Szenario, „ausgenommen“ oder „—“ mit Begründungsklasse.
4. **Bericht:** `make e2e-report` (SPEC-088) bildet die Spalte auf die Berichte ab. `status` ist das Feld je
   `scenarioId` und `runtime` nach SPEC-089; `schemaCoverage`, `lifecycleCoverage`, `pseudonymizationCoverage` und
   `connectorDelivery` tragen die Berichte ihrer Familien (SPEC-258, SPEC-234, SPEC-242, SPEC-155). Zusätzlich trägt der
   Bericht `functionCoverage` (Abbildung Kennung der Funktion auf Runtime auf die bestandenen Szenario-IDs bzw.
   Gate-Ergebnisse); er ist die Abdeckungsmatrix Funktion → Szenario nach
   [LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme). Ein Szenario der Spalte, das für `embedded`
   oder für ein ausgeliefertes Betriebsadapter-Artefakt fehlt, doppelt oder nicht ausführbar ist, blockiert (SPEC-089,
   SPEC-155 Nr. 1); ein Eintrag der Spalte, dessen Szenario im Katalog seiner Familie nicht mehr steht, und eine
   Funktion mit leerer Menge in `functionCoverage` lassen das Gate fehlschlagen; ebenso eine LH-FA-Kennung des
   Lastenhefts ohne Zeile in `functionCoverage` und ein „—“ bei einer LH-FA-Kennung ohne Begründungsklasse (Nr. 3 b)).
   Gegenproben: Ein aus dem Lauf entferntes Szenario einer Funktion und eine aus `functionCoverage` entfernte
   LH-FA-Zeile lassen `make e2e-report` fehlschlagen.
5. **Schema-Werkzeugkette:** Die Referenzanwendung belegt die Funktionen der Schema-App mit der Bestückung nach
   SPEC-282; dass das Framework nicht an diese Bestückung gebunden ist, belegen `SCHEMA-E2E-025` und `SCHEMA-E2E-032`
   (SPEC-258) mit dem Test-Runner und dem Test-Generator.

## 10. OIDC und Keycloak-Referenzintegration

Technische Ausführung von [`LH-FA-24`](lastenheft.md#lh-fa-24--providerneutrale-authentisierung) und
[`LH-FA-25`](lastenheft.md#lh-fa-25--keycloak-als-optionales-provisionierungsziel).

### SPEC-091 — Inbound OIDC-Vertrauensgrenze

Nur validierte Access Tokens dürfen einen `SecurityContext` (SPEC-042) erzeugen. Geprüft werden Discovery/JWKS über
zugelassene Issuer (SPEC-134), die kryptographische Signatur, `iss`, `aud`, `exp`, `nbf` und die Clock-Skew-Policy; die
Toleranz ist `TOKEN_CLOCK_SKEW` (SPEC-171): Eine Uhrzeitabweichung innerhalb der Toleranz führt nicht zur Abweisung, ein
abgelaufenes oder noch nicht gültiges Token außerhalb der Toleranz wird mit `TOKEN_REJECTED` abgewiesen. Zusätzlich
gilt:

1. **Algorithmus-Allowlist:** Sie enthält ausschließlich die asymmetrischen Verfahren `RS256`, `PS256`, `ES256` und
   `EdDSA` (RSA mit einem Modulus von mindestens 3000 Bit für `RS256` und `PS256`, Kurve P-256 oder Ed25519; je Issuer
   weiter einschränkbar) und wird vor der Schlüsselwahl erzwungen. `RS256` (RSASSA-PKCS1-v1_5) ist als bewusste,
   dokumentierte Abweichung von BSI TR-02102-1 zugelassen, um mit gängigen Identity Providern zusammenzuarbeiten
   (SPEC-251 Nr. 3); die Mindestlänge gilt für jedes RSA-Verfahren einschließlich `RS256`, und ein RSA-Schlüssel mit
   einem Modulus unter 3000 Bit gilt nicht, sodass ein Token mit einem solchen Schlüssel zu `TOKEN_REJECTED` führt
   (Abgleich mit BSI TR-02102-1: SPEC-251 Nr. 1 bis Nr. 5; Nachweis: SEC-27, KC-E2E-002). `alg=none` und symmetrische
   Verfahren (HMAC) werden nie akzeptiert, damit ein mit dem öffentlichen Schlüssel als gemeinsames Geheimnis gebildetes
   Token nicht gilt.
2. **Token-Typ:** Das Token muss als Access Token ausgewiesen sein, und zwar über den `typ`-Header nach RFC 9068
   (`at+jwt`), soweit der Issuer ihn setzt, sonst über eine je Issuer konfigurierte Typregel auf einem Claim. Lässt sich
   der Typ nicht bestimmen, wird das Token mit `TOKEN_REJECTED` abgewiesen; ID-Tokens gelten nie als API-Bearer.
3. **Schlüsselrotation:** Schlüssel stammen vom fest konfigurierten Endpunkt des Issuers und werden im Abstand
   `JWKS_REFRESH_INTERVAL` (SPEC-157) neu geladen; ein geladener Schlüssel gilt höchstens `JWKS_CACHE_TTL` (SPEC-158).
   Ein unbekanntes `kid` löst einen ratenbegrenzten Abruf aus (Mindestabstand `JWKS_UNKNOWN_KID_MIN_INTERVAL`,
   SPEC-159); ist der Endpunkt nicht erreichbar, bleiben bereits geladene Schlüssel bis zum Ablauf der Cache-Dauer
   gültig, und ein Token mit unbekanntem `kid` wird mit `TOKEN_REJECTED` abgewiesen. Ein erfolgreicher Abruf ersetzt den
   gesamten Schlüsselsatz: Ein im neuen JWKS fehlender Schlüssel gilt sofort nicht mehr, ein Widerruf wirkt also
   spätestens beim nächsten erfolgreichen Abruf (`JWKS_REFRESH_INTERVAL`), ohne erfolgreichen Abruf endet die Gültigkeit
   mit `JWKS_CACHE_TTL`.
4. **Discovery und JWKS als externer Datenfluss:** Der Abruf von Discovery-Dokument und JWKS ist der Datenfluss DF-17
   über die Vertrauensgrenze TB-10 (SPEC-112); Bedrohung: THR-024, Negativtest: SEC-19. Der Abruf erfolgt nur beim
   konfigurierten Issuer und nur über TLS mit mindestens `TRANSPORT_TLS_MIN_VERSION` (SPEC-184); der `issuer` des
   Discovery-Dokuments muss dem konfigurierten Wert entsprechen, und `jwks_uri` muss auf den konfigurierten Server des
   Issuers zeigen. Weiterleitungen auf einen anderen Server oder auf niedrigere Transportsicherheit werden nicht
   verfolgt. Ein Dokument oder Schlüsselsatz, der eine dieser Regeln verletzt, wird verworfen; bereits geladene
   Schlüssel bleiben im Rahmen von Nr. 3 gültig.
5. **Transport eingehender Aufrufe:** Der REST-Driving-Adapter (TB-01) nimmt Aufrufe mit Bearer-Token nur über TLS mit
   mindestens `TRANSPORT_TLS_MIN_VERSION` (SPEC-184) an; eine vorgelagerte Komponente des Betreibers darf TLS
   terminieren, wenn sie es erzwingt. Ein Token über eine unverschlüsselte Verbindung wird nicht akzeptiert.

Fehlende oder unpassende Claims blockieren vor fachlicher Mutation. Zugelassene Issuer und Endpunkte sind fest
konfiguriert. Das Lastenheft schreibt Clients keinen OAuth-Flow vor; die Referenz-Test-Clients der Integrations-E2E
(SPEC-117) nutzen Authorization Code mit PKCE (Benutzerkontext) bzw. Client Credentials (Servicekontext).

Bezug: [LH-RB-07](lastenheft.md#lh-rb-07--authentisierung-über-oidc) (Authentisierung über OIDC): die Pflichtfälle der
Tokenprüfung führt SPEC-096, die Keycloak-Anbindung SPEC-117.

### SPEC-092 — Providerneutraler SecurityContext

Der Adapter liefert den `SecurityContext` nach SPEC-042; die normalisierten Berechtigungsclaims werden als `permissions`
übernommen, `issuer` und `sub` identifizieren den externen Principal, ein `tenantScope` wird nur explizit gesetzt, und
zwar aus der Installationskonfiguration, nie aus dem Token (SPEC-042); bei konfiguriertem Mandanten ist er Pflicht.
IAM-Fachautorisierung erfolgt über die Policy-Ports (SPEC-126) und wird nicht aus Keycloak-Adminrollen implizit
abgeleitet. Token und Secrets werden nicht persistiert oder geloggt.

### SPEC-093 — Provisioning Port und Mapping

Der Port `ProvisioningTarget` liegt im IAM-Modul `open-iam-provisioning` (SPEC-110); der generische BLF-Kern kennt weder
den Port noch die Provisionierungszustände, und ein Import eines IAM-Moduls im Kern weist `ARCH-NEG-09` (SPEC-082) nach.
Der Port unterstützt `readState(target)` und `apply(command)` mit typisierten, versionierten Commands/Results. Der
IAM-Keycloak-Adapter mappt fachliche Entitlements und Stammdaten explizit auf Benutzer, Realm-/Clientrollen und Gruppen
(SPEC-220); Rollen und Umfang des Service-Accounts legt SPEC-095 fest. Mapping ist versioniert, validiert und außerhalb
der Connector-Implementierung gepflegt. Kein beliebiges Kundenscripting. Der Port-Vertrag ist
`readState(target: TargetRef): TargetState` und `apply(command: ProvisioningCommand): ProvisioningResult`. Ein
Zielsystemkonto trägt eine eigene, korrelierte Identität mit expliziter Realm- und Client-Referenz; Änderungen der
freigegebenen Mappingdefinitionen sind auditiert (`MAPPING_CHANGE`, SPEC-123). Der gemeinsame Vertrag aller Connectoren
steht in SPEC-137; für Keycloak gilt die Rechtegrenze nach SPEC-137 Nr. 8.

### SPEC-094 — Outbox, Wiederholung und Konvergenz

Mutation, Audit, Auftrag und Outbox müssen lokal atomar committen. Aufrufe des Zielsystems finden erst danach statt.
At-least-once-Verarbeitung, stabile Command-IDs, begrenzte Retries/Backoff, Rate-Limit-Behandlung, Read-after-write,
Reconciliation und Quarantäne für permanente Fehler. Nach unbekanntem API-Ausgang zuerst Istzustand lesen; HTTP-2xx
allein genügt nicht als fachlicher Erfolg. `apply` ist nicht garantiert genau einmal wirksam: Fachliche Idempotenz
entsteht aus stabilen Command-IDs, Zustandsermittlung und deterministischer Konvergenz. Zwischen der BLF-Datenbank und
Keycloak gibt es keine globale Transaktion. Zustände und Übergänge des Auftrags: SPEC-119 Nr. 3; Fehlerklassen der Admin
API: SPEC-135. Timeout-Budgets der Aufrufe: SPEC-162 und SPEC-163; Wiederholungsgrenze und Backoff: SPEC-165 und
SPEC-166. Für die weiteren Zielfamilien gilt derselbe Ablauf (SPEC-137).

### SPEC-095 — Berechtigungs- und Mandantengrenzen

Separate minimal privilegierte technische Identitäten für Provisionierung; TLS, Secret-Management und sichere
Endpunktkonfiguration.

- a) Realm-/Mandantenmapping ist explizit, nicht aus Servernamen oder Tokenclaims stillschweigend abzuleiten. Bei
  fehlender Mappingentscheidung fail-closed. Das Mandantenmodell ist die Single-Tenant-Installation (SPEC-042); ein
  Realm ist nicht automatisch ein Mandant.
- b) **Keycloak:** Die technische Identität ist ein dedizierter Client mit Service-Account (Client Credentials), der nur
  die `realm-management`-Rollen trägt, die für den Konten-Lebenszyklus verwalteter Benutzer und die Zuordnung
  vorhandener Rollen und Gruppen nötig sind; welche Rollen das je gepinnter Keycloak-Version sind, nennt diese
  Spezifikation nicht: Die Soll-Rollenliste ist die Vereinigung der Rollen, die `KC-E2E-007` (b) je Aufgabe ermittelt
  (Bericht `requiredRolesPerTask`, SPEC-117), und der Positivlauf (a) belegt, dass der Account genau sie trägt (Bericht
  `serviceAccountRoles`); die Betreiberanleitung (SPEC-212) übernimmt sie.
- c) Rollen für die Konfiguration von Realm oder Clients (`manage-realm`, `manage-clients`, `manage-authorization`)
  trägt er nicht.
- d) Gegenstand der Provisionierung sind der Konten-Lebenszyklus verwalteter Benutzer und die Zuordnung vorhandener
  Realm- und Client-Rollen und Gruppen (SPEC-220); Rollen- und Gruppen-Definitionen werden nicht angelegt, geändert oder
  gelöscht.
- e) Die Positivliste der zuordenbaren Rollen und Gruppen steht in der Abbildung (SPEC-137 Nr. 8); zusätzlich begrenzt
  der Betreiber die Rechte im Ziel (SPEC-212). Die Policy der Anbindung verantwortet der Security Owner (SPEC-202).
- f) **Port `SecretProvider`:** Zugangsdaten der Connectoren, private Schlüssel und Client-Zertifikate der
  gegenseitigen Authentisierung (SPEC-141 Nr. 1 und Nr. 3, SPEC-267 Nr. 7) bezieht das Framework über den Driven Port
  `SecretProvider { resolve(ref: SecretRef): SecretValue }` in `blf-api`. `SecretRef { scope, name }` steht in der
  Konfiguration eines Connectors bzw. einer Verbindung nach SPEC-267 Nr. 1, die nur die Referenz trägt, nie den Wert;
  `SecretValue` ist eines von `PASSWORD`, `BEARER_TOKEN`, `CLIENT_CREDENTIALS { clientId, clientSecret }` und
  `KEY_AND_CERTIFICATE_CHAIN`. Wie die Secrets verwahrt und rotiert werden, legt das Framework nicht fest.
  - (1) Das Framework hält einen Wert nur für einen Auftragsversuch bzw. einen Verbindungsaufbau und ruft `resolve`
    für den nächsten erneut auf; eine Rotation hinter dem Port wirkt ab dem nächsten Versuch bzw. der nächsten
    Verbindung, und die Erneuerung nach SPEC-141 Nr. 4 ist ein erneuter Aufruf.
  - (2) Nennt die Konfiguration eine Referenz und ist der Port nicht angebunden, endet der Bootstrap mit
    `PORT_NOT_CONFIGURED` (SPEC-120). Scheitert `resolve` für einen Auftrag, auch für die Verbindung seines
    Connectors nach SPEC-267 Nr. 1, ist das ein temporärer Fehler vor dem ersten schreibenden Aufruf (`RETRYABLE`,
    SPEC-119 Nr. 3), nie `TRANSPORT_NOT_SECURED`. Bei einer Verbindung nach SPEC-267 Nr. 1 ohne Auftrag (etwa
    Datenhaltung, Broker, OTLP-Export) wird die Verbindung nicht aufgebaut: Fehlen Schlüssel und Zertifikat der
    gegenseitigen Authentisierung, ist die Ursache `TRANSPORT_NOT_SECURED` (bei der Datenhaltung beim Start ein
    Bootstrap-Fehler, SPEC-129); fehlt ein anderes Secret, scheitert der Aufbau wie bei einer nicht erreichbaren
    Gegenstelle, und der nächste Aufbau ruft `resolve` erneut auf (1).
  - (3) Kein Wert erscheint in Log, Trace, Audit, Auftrag oder Bericht (SPEC-141 Nr. 1); der Adapter besteht die
    Port-Contract-Fixtures (SPEC-078), einschließlich dieser Fehlerfälle.

### SPEC-096 — Authentisierungs- und Connector-Negativtests

Pflichtfälle: falscher Issuer/Audience, manipulierte Signatur, abgelaufenes Token, Uhrzeitabweichung an der
Toleranzgrenze und Schlüsselrotation (SEC-30), unzulässiger Algorithmus, manipulierte Discovery-/JWKS-Antwort (SEC-19),
fremder Realm, unbekannte Realm-Zuordnung (`MAPPING_VIOLATION`), unzureichende Adminrechte, Admin-API-Antworten
401/403/429/5xx (Klassifikation: SPEC-135), Timeout nach tatsächlicher Zielwirkung, Replay, Drift und Secrets in
Logs/Reports. Jede negative Assertion prüft fehlende unautorisierte Wirkung und Audit-Evidenz.

### SPEC-097 — Keycloak-Integrations-E2E

Die Keycloak-E2E (Anwendungs- und Adapter-E2E, SPEC-090) verwenden eine echte, isolierte Keycloak-Testinstanz und
identische fachliche Fixtures für Embedded und jedes ausgelieferte Betriebsadapter-Artefakt. Prüfen Token-Validierung,
den Konten-Lebenszyklus verwalteter Benutzer (Joiner, Änderung, Leaver, ausdrückliches Löschen), autorisierte
Gruppen-/Rollenzuweisung, Entzug, Wiederholung, Recovery, Reconciliation und Zielzustand. Keine Abhängigkeit der
Embedded Suite von Kubernetes/Kafka/Temporal. Szenarien `KC-E2E-001–010` stehen in SPEC-117, die familienübergreifenden
Pflichtfälle `PROV-E2E-001–011` in SPEC-155. Die Keycloak-E2E sind nur für einen ausgelieferten Keycloak-Connector
Pflicht; ohne ihn weist der Bericht `connectorDelivery[keycloak] = NOT_DELIVERED` aus (SPEC-121 Nr. 5).

### SPEC-098 — Veröffentlichung und Nachweise

Die Targets `make oidc-security-check`, `make keycloak-e2e-embedded`, `make keycloak-e2e-distributed` und
`make keycloak-e2e-report` sind Anwendungs- und Adapter-Gates. `make oidc-security-check` führt je ausgeliefertem
OIDC-Adapter die Authentisierungs-Negativtests (SPEC-096) und die Fälle `SEC-19`, `SEC-27` und `SEC-30` (SPEC-057) in
der Embedded Runtime und in jedem ausgelieferten Betriebsadapter-Artefakt aus. Die Exit-Codes folgen SPEC-121 Nr. 4: 0
ausschließlich bei vollständigen PASS-Nachweisen; jede andere Rückgabe blockiert. Die Keycloak-Gates ergänzen
BLF-Conformance und Framework-E2E, ersetzen sie nicht; `make keycloak-e2e-distributed` entfällt ohne ausgeliefertes
Betriebsadapter-Artefakt (SPEC-121 Nr. 3), und alle Keycloak-Targets entfallen ohne ausgelieferten Keycloak-Connector
(SPEC-121 Nr. 5). Die Keycloak-Version wird über den Image-Digest der Testinstanz fixiert (SPEC-117); die Policy der
Anbindung verantwortet der Security Owner (SPEC-202).


### SPEC-135 — Fehlerklassen der Keycloak-Admin-API
Der Connector ordnet jede Antwort der Admin API einer Klasse zu (SPEC-139); die Klassifikation wirkt in `readState` und
`apply` und ändert den Port-Vertrag (SPEC-093) nicht.

| Antwort | Klasse | Verhalten |
|---|---|---|
| 429 | Temporär, ohne Zielwirkung: `CONNECTOR_RETRYABLE` | Zustand `RETRYABLE`, Backoff und Rate-Limit-Behandlung (SPEC-094, SPEC-166) |
| Timeout, 5xx, Verbindungsabbruch bei einem schreibenden Aufruf | Temporär, Ausgang unbekannt: `CONNECTOR_RETRYABLE` | Zustand `RECONCILING`: zuerst den Istzustand lesen, dann entscheiden (SPEC-119 Nr. 3) |
| Timeout, 5xx, Verbindungsabbruch bei einem lesenden Aufruf | Temporär, ohne Zielwirkung: `CONNECTOR_RETRYABLE` | Zustand `RETRYABLE` |
| 401 | Einmalige Erneuerung des Tokens der technischen Identität (SPEC-095), danach Wiederholung | Erneut 401: `CONNECTOR_PERMANENT_FAILURE` mit `CREDENTIALS_INVALID` |
| 403 | Dauerhaft (fehlende Adminrechte): `CONNECTOR_PERMANENT_FAILURE` | `INSUFFICIENT_RIGHTS`, Zustand `QUARANTINED` |
| 404 auf eine bekannte externe Kennung eines Benutzers oder einer Zuordnung | Zustand lesen | Fehlt der Benutzer auch über das Abgleichsmerkmal oder die Zuordnung beim Lesen, gilt er bzw. sie als nicht vorhanden; das Weitere hängt vom Sollzustand ab (SPEC-220 Nr. 5): bei `ACTIVE` fährt der Auftrag mit dem Vorab-Abgleich fort, also mit der Anlage (SPEC-138 Nr. 3); bei `DELETED` ist der Zustand erreicht (`VERIFIED`, keine Anlage); bei `DISABLED` ist der Auftrag dauerhaft (`OPERATION_REJECTED`, keine Anlage) |
| 404 auf einen in der Abbildung benannten Realm, eine Rolle oder eine Gruppe | Dauerhaft | `TARGET_DEFINITION_MISSING`; eine fehlende Rolle oder Gruppe wird nicht angelegt und nicht zugeordnet |
| 409, weil der Benutzer mit dem Abgleichsmerkmal oder die Zuordnung bereits vorhanden ist | Zustand bereits erreicht | Lesen; entspricht der Istzustand dem Sollzustand, `VERIFIED`, sonst `RECONCILING` |
| 409 wegen Eindeutigkeit eines anderen Attributs oder eines anderen Zielobjekts als dem über das Abgleichsmerkmal gefundenen | Nicht aufklärbar (Quarantäne, kein dauerhafter Fehler) | `MATCH_AMBIGUOUS`, Zustand `QUARANTINED` |
| Realm-Zuordnung, die die Abbildung nicht kennt | Dauerhaft, vor dem Aufruf | `MAPPING_VIOLATION`; kein Aufruf |
| Übrige 4xx (dauerhafter Validierungsfehler) | Dauerhaft: `CONNECTOR_PERMANENT_FAILURE` | `OPERATION_REJECTED`, Zustand `QUARANTINED` |

Eine 2xx-Antwort allein ist kein Erfolgsnachweis (SPEC-094).

### SPEC-220 — Keycloak: Gegenstand, Operationen und Abgleich
Technische Ausführung von [LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-optionales-provisionierungsziel) auf dem Port
aus SPEC-093 und der Zustandsmaschine aus SPEC-119 Nr. 3.
1. **Gegenstand:** Der Konten-Lebenszyklus verwalteter Benutzer (Anlegen, Ändern der Stammdaten, Deaktivieren, Löschen)
   und die Zuordnung vorhandener Realm- und Client-Rollen und vorhandener Gruppen an diese Benutzer. Rollen- und
   Gruppen-Definitionen, die Konfiguration des Realms und Credentials der Benutzer sind nie Gegenstand;
   Passwortattribute sind nicht Teil der Abbildung.
2. **Operationen:** Die Mengen sind geschlossen (SPEC-121 Nr. 1): Benutzer suchen (nach dem Abgleichsmerkmal mit exaktem
   Vergleich, `exact=true`, seitenweise mit `first` und `max`; der Connector prüft die Gleichheit mit dem gelesenen
   `username` nochmals, Teiltreffer scheiden aus), lesen, anlegen, Stammdaten ändern, aktivieren bzw. deaktivieren und
   löschen; Realm- und Client-Rollen-Zuordnungen eines Benutzers lesen, hinzufügen und entfernen; Gruppenzugehörigkeiten
   eines Benutzers lesen, hinzufügen und entfernen; Rollen und Gruppen der Abbildung lesen. Der Connector ruft keine
   andere Operation auf (SPEC-137 Nr. 8).
3. **Abgleichsmerkmal:** `username`, den der Connector nie ändert; ein im Katalog geänderter Benutzername ist ein neuer
   Benutzer (Joiner) und der bisherige ein Leaver. Der Vergleich ignoriert die Groß-/Kleinschreibung (SPEC-138 Nr. 7).
   Ein zusätzliches Abgleichsmerkmal (Attribut wie `externalId`) gilt nur, wenn die gepinnte Keycloak-Version es über
   das User Profile zulässt, und `KC-E2E-008` belegt das für diese Version; sonst bleibt `username` das einzige Merkmal.
4. **Verwaltet:** Ein Benutzer ist verwaltet nach SPEC-138 Nr. 8: weil der Connector ihn angelegt hat oder weil er einen
   vorhandenen Benutzer über das Abgleichsmerkmal eindeutig zugeordnet (Erstübernahme) und bestätigt hat. Ein Auftrag
   auf einen nicht verwalteten Benutzer, der ihn deaktivieren oder löschen oder außerhalb der Erstübernahme ändern
   würde, endet vor dem Aufruf dauerhaft mit `SCOPE_VIOLATION`; die Reconciliation meldet nicht verwaltete Benutzer nur
   (`DRIFT_REPORTED`, SPEC-138 Nr. 6). Findet die Suche über das Abgleichsmerkmal mehr als einen Benutzer, endet der
   Auftrag ohne Schreiben mit `MATCH_AMBIGUOUS`.
5. **Lebenszyklus:** Der Sollzustand eines Benutzers ist `ACTIVE`, `DISABLED` oder `DELETED`. Das Verlassen erzeugt
   `DISABLED` (`enabled = false`, reversibel); `DELETED` entsteht nur, wenn der Sollzustand es ausdrücklich verlangt
   (aus dem Lebenszyklus der Identität nach Ablauf der Löschfrist, SPEC-225) und die Abbildung das Löschen zulässt
   (`allowDelete`); `allowDelete` ist ein Feld der Abbildung (SPEC-137 Nr. 10); ohne `allowDelete` endet ein
   Löschauftrag vor dem Aufruf mit `MAPPING_VIOLATION`. Das Wiederaktivieren (Sollzustand `ACTIVE` für einen
   deaktivierten verwalteten Benutzer) setzt `enabled = true` am vorhandenen Benutzer, ohne einen zweiten anzulegen. Die
   Zuordnungen eines deaktivierten Benutzers bleiben erhalten, solange der Sollzustand sie nicht entzieht.
6. **Vergleich:** Verglichen werden die Stammdaten der Abbildung (etwa `username`, `enabled`, `firstName`, `lastName`,
   `email`), die Rollen- und Gruppenzuordnungen der Abbildung (SPEC-138 Nr. 7); Attribute außerhalb der Abbildung werden
   weder verglichen noch geändert.
7. **Paginierung:** Der Zielbestand wird nach SPEC-140 vollständig gelesen; die Seitengröße ist `TARGET_READ_PAGE_SIZE`
   (SPEC-160).

## 11. Open IAM Library-First — SPEC-099 bis SPEC-106

Technische Ausführung von [`LH-FA-26`](lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) und
[`LH-FA-27`](lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-optionale-betriebsadapter).

### SPEC-099 — Primärer Consumer-Vertrag

Die IAM-/IGA-Library stellt versionierte Kotlin- und Java-verwendbare In-Process-APIs bereit. Bootstrap, Lifecycle,
Transaktionsgrenzen und Dependency Injection steuert die Library nicht selbst; sie bietet dafür dokumentierte Ports
(SPEC-025, SPEC-026). Netzwerkzugriffe sind keine
Voraussetzung für den API-Einstieg.

### SPEC-100 — IAM-Modulgrenzen

Kandidaten: `open-iam-api`, `open-iam-identity`, `open-iam-access`, `open-iam-governance`, `open-iam-provisioning`,
`open-iam-runtime-embedded`, `open-iam-runtime-distributed` sowie optionale Adapter. IAM-Domänenmodule dürfen auf
generische BLF-Ports zugreifen, nicht umgekehrt. Die Aufteilung ist eine Kandidatenliste, keine Zusage.

### SPEC-101 — Embedded Bootstrap

Der Embedded Bootstrap verdrahtet IAM-Ports, BLF-Kern, Persistenz und Audit lokal in der JVM der Anwendung, lädt die
Typmodule aus dem Classpath und registriert sie als Prüfung gegen den veröffentlichten Stand (SPEC-253 Nr. 4, SPEC-255
Nr. 7); kein IAM-Server, HTTP, Kubernetes, Kafka, Temporal, Keycloak oder Spring
ist obligatorisch. Fehlende Ports müssen mit typisiertem Fehler sichtbar werden. Embedded unterstützt dieselben
fachlichen Invarianten wie Distributed.

Der Start veröffentlicht und migriert nichts, auch bei eigener Persistenz: Er leitet die Snapshots ab und prüft sie
und, mit `blf-persistence-jdbc`, das Versionszeichen (SPEC-255 Nr. 7); veröffentlicht hat sie die Schema-App
(SPEC-269).

Bezug: [LH-QA-09](lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur) (Embedded-Betrieb ohne
verteilte Infrastruktur): die Prüfung ist `make embedded-smoke` (SPEC-037); die Testumgebung der Embedded Runtime
beschreibt SPEC-086.

### SPEC-102 — Optionale Server-/Distributed-Komposition

REST und Kubernetes sind Adapter/Deployment-Varianten über denselben IAM-Anwendungsfall-Ports, keine zweite fachliche
Implementierung. In-Process-API und Remote-API müssen anhand gemeinsamer Contract-Szenarien fachlich übereinstimmen.

### SPEC-103 — IAM-BOM und Publikation

`open-iam-bom` (`packaging=pom`) verwaltet nur tatsächlich veröffentlichte eigene IAM-Artefakte eines gemeinsamen
IAM-Release-Trains; kein automatisches Einbringen von Dependencies. BLF-BOM bleibt separat, IAM-BOM referenziert bzw.
dokumentiert eine kompatible BLF-Version; die Policy dafür führt SPEC-200. Group-ID und Repository führt SPEC-201.

### SPEC-104 — API-, ABI- und Consumer-Gates

Kotlin- und Java-Consumer kompilieren gegen veröffentlichte Release-Kandidaten. Öffentliche APIs und binäre
Kompatibilität werden gegen festgelegte Baselines geprüft; Fehler blockieren den Release. Einfache Source-Compile-Proben
ersetzen keine ABI-Prüfung.

**Versionsspanne:** Die Consumer-Smoke-Tests der IAM-Artefakte (`make consumer-smoke`, SPEC-064) laufen mit der
niedrigsten und mit der höchsten BLF-Version der im IAM-BOM genannten kompatiblen Spanne (SPEC-103), beide
eingeschlossen ([LH-QA-26](lastenheft.md#lh-qa-26--wartbarkeit-iam-publikations--und-kompatibilitätsqualität)); fehlt
einer der beiden Läufe oder ist er nicht `PASS`, blockiert der Release. Gegenprobe: Ein IAM-BOM, dessen Spanne eine
BLF-Version einschließt, mit der der Smoke-Test scheitert, lässt das Gate fehlschlagen.

### SPEC-105 — Library-First E2E-Oracle

E2E startet eine fremde Kotlin-/Java-Anwendung mit IAM-Libraries und echter Testpersistenz, führt Identity- und
Access-Szenarien ([LH-QA-25](lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung)) und, soweit
das Release die Module Governance bzw. Provisioning veröffentlicht, deren Szenarien ohne separaten Server aus und
vergleicht mit jedem ausgelieferten Betriebsadapter-Artefakt. Sicherheit, Audit, Outbox und Fehlerwiederanlauf werden
überprüft.

Gate: `make library-first-e2e` führt die Szenarien `LIB-E2E` je externer Consumer-Anwendung (Kotlin und Java, SPEC-118)
gegen die Artefakte des Release-Kandidaten aus dem isolierten Repository (SPEC-064) aus
([LH-FA-26](lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries),
[LH-FA-27](lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-optionale-betriebsadapter),
[LH-QA-25](lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung)). Die Exit-Codes folgen SPEC-121
Nr. 4; ein fehlender Runner ist `NOT_IMPLEMENTED` (SPEC-118), und ein entfernter Pflichtfall lässt das Gate
fehlschlagen. Der Bericht folgt SPEC-089 und trägt zusätzlich `consumerLanguage` und die aufgelösten Module
`resolvedModules`.

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| LIB-E2E-001 | Die externe Kotlin- und die externe Java-Consumer-Anwendung binden `open-iam-api`, `open-iam-identity`, `open-iam-access` und `open-iam-runtime-embedded` über das IAM-BOM ein, initialisieren die Ports und führen je einen autorisierten IAM-Anwendungsfall (Glossar des Lastenhefts) aus | Der Anwendungsfall läuft vollständig in-process: Zustand, Audit und Outbox wie erwartet (SPEC-083); die Testumgebung lässt nur die Verbindung zur Testpersistenz zu, und jede weitere ausgehende Verbindung ist ein Befund; der Java-Consumer wird ohne Kotlin-Compiler gebaut und nutzt nur die dokumentierten Java-kompatiblen API-Oberflächen |
| LIB-E2E-002 | Nur ein Teil der Module eingebunden: ohne `open-iam-governance` und `open-iam-provisioning` | Build und Start gelingen; der aufgelöste Abhängigkeitsbaum enthält die nicht eingebundenen Module nicht als Pflichtabhängigkeit, und `make dependency-check` (SPEC-106) besteht |
| LIB-E2E-003 | Eine erforderliche Port-Implementierung außer `UnitOfWork` fehlt (ohne `UnitOfWork`: E2E-017, SPEC-085); ein Modul stammt aus einer anderen Version als das IAM-BOM | Start abgewiesen mit `PORT_NOT_CONFIGURED` (SPEC-120, SPEC-101) bzw. der Build scheitert mit eindeutiger Diagnose; kein stiller Remote-Fallback: keine ausgehende Verbindung außer zur Testpersistenz |
| LIB-E2E-004 | Derselbe Anwendungsfall wie LIB-E2E-001 über jedes ausgelieferte Betriebsadapter-Artefakt | Ergebnisse und Sicherheitsinvarianten (Autorisierung, Audit) stimmen mit dem In-Process-Lauf überein (`normalizedResultDigest`, SPEC-089); ohne Betriebsadapter-Artefakt `NOT_DELIVERED` (SPEC-121 Nr. 3) |
| LIB-E2E-005 | Abbruch der Consumer-Anwendung nach dem Commit einer Mutation und Neustart; Principal ohne Berechtigung | Keine verlorene oder doppelte fachliche Wirkung, Outbox nach dem Neustart zugestellt; ohne Berechtigung `ACCESS_DENIED` ohne Mutation |

### SPEC-106 — Dependency-, SBOM- und Security-Gates

Für IAM-JARs gelten die vorhandenen Supply-Chain-Gates sinngemäß. Dependency-Gates untersagen Rückkanten BLF→IAM und
unbeabsichtigte Pflichtadapter. `make dependency-check` prüft den aufgelösten Abhängigkeitsbaum (Maven und Gradle,
SPEC-064) der veröffentlichten Artefakte `open-iam-api`, `open-iam-identity`, `open-iam-access` und
`open-iam-runtime-embedded` ([LH-QA-25](lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung)):
Weder `open-iam-server` noch `open-iam-runtime-distributed` noch ein Artefakt von Spring, Kafka, eines
Kubernetes-Clients oder von Keycloak ist Pflichtabhängigkeit (Scope `compile` bzw. `runtime`), und kein BLF-Artefakt
hängt von einem IAM-Artefakt ab; die Koordinaten-Präfixe der verbotenen Abhängigkeiten stehen in der
Harness-Konfiguration. Ein Treffer ist ein Befund (`FAIL`, Exit 1). Gegenprobe: Ein Fixture-Modul, das eine solche
Pflichtabhängigkeit einführt, lässt das Gate fehlschlagen. OIDC/Keycloak sind optional; Autorisierung verbleibt in der
IAM-Anwendung. `NOT_IMPLEMENTED` ist kein PASS.

## 12. Modulmatrix, Fitness-Regeln, Threat-Register und Supply-Chain-Orakel

### SPEC-107 — BLF-Modulmatrix

Die Matrix legt den Zuschnitt fest, den jeder Release bestätigt; ein Modul erhält nicht zwingend ein eigenes
öffentliches JAR. Die Abhängigkeitsrichtung je Artefakt (Spalten „Erlaubte Abhängigkeit“ und „Verboten / Bedingung“) ist
dagegen normativ für die Architektur-Gates (SPEC-076, SPEC-061); die Kanten werden als Build-Regeln durchgesetzt. Die
`groupId` führt SPEC-201.

| Artefakt | Schicht / Rolle | Erlaubte Abhängigkeit (Richtung) | Verboten / Bedingung | Lieferung |
|---|---|---|---|---|
| `blf-api` | Öffentliche Ports/Contracts; Annotationen der Typdeklaration (SPEC-253) | JDK/Kotlin Standardbibliothek | Technische Adapter, IAM | jedes Release |
| `blf-model` | Domänenneutrale Typen | `blf-api` soweit erforderlich | IAM, Framework-Adapter | jedes Release |
| `blf-rules` | Deklarative Syntax/Validierung | `blf-api`, `blf-model` | Beliebiger Kunden-Code, I/O | jedes Release |
| `blf-engine` | Auswertung/Dependencies | `blf-rules`, `blf-model`, `blf-api` | Kafka, Spring, DB-Treiber | jedes Release |
| `blf-process` | Generischer Prozesskern | `blf-api`, `blf-model` | Konkrete Workflow-Engine | jedes Release |
| `blf-catalog` | Paket-/Snapshot-Verträge; Typregistratur, Snapshot-Ableitung und Nachladen (SPEC-253, SPEC-255, SPEC-270) | `blf-api`, `blf-model`, `blf-rules` | Remote-Transport im Kern | jedes Release |
| `blf-security` | Security-Kontext/Policies; Pseudonymisierung (Verfahren, Rückführung, Läufe, SPEC-236) | `blf-api`, `blf-model`; Kryptographie des JDK | IAM-Policy-Implementierung | jedes Release |
| `blf-runtime-embedded` | JVM-In-Process-Komposition | Gemeinsamer Kern, Ports | Pflicht-Kafka/Spring/Kubernetes | jedes Release |
| `blf-runtime-distributed` | Verteilte Komposition | Gemeinsamer Kern, Ports | Eigene fachliche Engine | optional |
| `blf-testing` | Testkit/Conformance; Test-Runner für den Port `SchemaMigrationRunner` (SPEC-281) und Test-Generator für den Vertrag des Skriptgenerators (SPEC-295) | Öffentliche Test-/Runtime-APIs | Produktive Abhängigkeit auf das Testkit | optional |
| `blf-schema-app` | Framework-Teil der Schema-App: Kommandozeile, Ablauf, Port `SchemaMigrationRunner` und Lesen der Typmodule per Reflection (SPEC-269, SPEC-281) | `blf-api`, `blf-catalog`, `blf-persistence-jdbc` | Geschäftslogik, Driving Adapter, Worker, Regel-Engine; IAM-Module als Klassen (ihre Ressourcen darf er lesen) | optional |
| `blf-persistence-jdbc` | Optionaler DB-Adapter (auch Tresor der rückführbaren Pseudonyme, SPEC-236; Ableitung des Persistenzschemas und Prüfung seiner Version, SPEC-256, SPEC-257) | Outbound-Ports und JDBC | Rückabhängigkeit des Kerns | optional |
| `blf-observability-otel` | Optionaler OTel-Adapter | Observability-Port und OTel | Pflicht für reine Kern-Auswertung | optional |
| `blf-messaging-kafka` | Optionaler Broker-Adapter | Messaging-Port und Kafka | Pflicht für Embedded | optional |
| `blf-spring-boot-starter` | Optionaler Boot-Adapter | BLF-Publikations-API und Spring | Rückabhängigkeit des Kerns | optional |
| `blf-security-oidc` | Optionaler generischer OIDC-Adapter (SPEC-109) | Security-Port und OIDC | Pflicht für den Kern; Rückabhängigkeit des Kerns | optional |
| `blf-bom` | Maven POM / Versionskatalog | Nur `dependencyManagement` | Runtime-Dependency, Drittanbieter-Pins | jedes Release |

Typmodule (SPEC-253 Nr. 1) stehen nicht in dieser Matrix: Das Typmodul der Anwendung ist ein eigenes Artefakt mit
eigenen Koordinaten (SPEC-201), die Typartefakte der IAM-Module führt SPEC-110. Die Schema-App wird aus
`blf-schema-app`, den Typmodulen der Anwendung und den Typartefakten der IAM-Module zusammengesetzt (SPEC-269 Nr. 1).

Als Framework-Artefakt gilt von der Schema-App nur der Framework-Teil `blf-schema-app` mit dem Port
`SchemaMigrationRunner` (SPEC-281); das fertige Image mit Runner, Treiber und Skripten ist eine Bestückung (SPEC-282).
Die Referenzanwendung (SPEC-283) steht nicht in dieser Matrix: Sie ist die vom Projekt gelieferte Nachweisanwendung und
kein veröffentlichtes Artefakt der Library, hat keinen Eintrag im `blf-bom` (SPEC-108) und trägt keine
Kompatibilitätszusage (SPEC-063).

Die Maven-Artefakte sind Publikationsmodule, nicht automatisch 1:1 Gradle-Projekte. Der generische Kern erhält keine
Abhängigkeit auf IAM/IGA, Spring, Kafka, JPA oder Kubernetes; Embedded und Distributed verwenden dieselben fachlichen
Port-Contracts. Welche Artefakte ein Release tatsächlich veröffentlicht, weist sein Release-Manifest aus (SPEC-059,
SPEC-067). Group-ID, Basispaket und Repository führt SPEC-201; die SemVer-Politik und die Kotlin-/JDK-Supportmatrix
führen SPEC-200 und SPEC-199.

### SPEC-108 — Publikationsinvarianten

1. **Ein gemeinsamer Release-Train:** Für alle in einem Release tatsächlich veröffentlichten BLF-Artefakte gilt dieselbe
   Version; optionale nicht veröffentlichte Artefakte stehen nicht im BOM.
2. **Ein BOM:** `blf-bom` wird als `pom` veröffentlicht und verwaltet nur eigene BLF-Koordinaten. Ein BOM allein
   erzwingt keine Laufzeitkompatibilität.
3. **Kein Zyklus:** Jede Build-Dependency ist gerichtet; Runtime-Module teilen dieselbe fachliche Engine.
4. **Keine Technologiekopplung:** Embedded läuft ohne Spring, Kafka, Kubernetes und separaten Service.
5. **Consumer-Probe:** Externe Gradle-/Maven-Projekte lösen den publizierten Release-Kandidaten auf und kompilieren.
6. **Release-Integrität:** Bereits publizierte Versionen werden nicht überschrieben; ABI und POM-Metadaten werden
   geprüft.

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

`blf-bom` ist Maven-Dependency-Management, **keine SBOM**. Alle tatsächlich veröffentlichten Framework-JARs erhalten
eine CycloneDX-SBOM (SPEC-067–074); `blf-bom` erhält einen eigenen Metadaten-/SBOM-Nachweis. SBOM-Generator, Scanner und
Signing gehören zum Build-/Release-Prozess und sind keine Maven-Runtime-Libraries des Frameworks.

### SPEC-109 — Optionale OIDC- und Keycloak-Artefakte

`blf-security-oidc` ist ein **optionales Artefakt** (generischer OIDC-Adapter); er wird nur veröffentlicht, wenn
API/ABI- und Release-Gates erfüllt sind, und dann nach der Release-Train-Policy in den BLF-BOM aufgenommen. Der
Keycloak-Connector ist das Connector-Artefakt `open-iam-connector-keycloak` (SPEC-110), kein generisches BLF-JAR und
**nicht** im BLF-BOM; er implementiert den Provisionierungsport, und die BLF-Engine hängt nicht von Keycloak ab. Die
Modulmatrix (SPEC-107) wird nicht rückwirkend als Liste veröffentlichter Artefakte interpretiert. Externe
Keycloak-/OIDC-Bibliotheken verwaltet der BLF-BOM nicht als Drittanbieter-Dependencies. Die Connector-Artefakte der
weiteren Zielfamilien führt SPEC-110; ihre Regeln stehen in SPEC-150.

### SPEC-110 — IAM-Artefaktmatrix

Die BLF-Matrix (SPEC-107) bleibt gültig, ist aber nicht die vollständige Produktmatrix: `open-iam` stellt
IAM-Fachlibraries als primäres Produkt bereit. Kein IAM-Artefakt ist ein Pflichtadapter.

| IAM-Artefaktkandidat | Zweck | Zulässige Richtung | Pflichtadapter? |
|---|---|---|---|
| `open-iam-api` | Öffentliche IAM-Ports/Use-Case-Verträge | BLF-API/Model soweit erforderlich | Nein |
| `open-iam-identity` | Identitäten und ihr Lebenszyklus (SPEC-224) | IAM-API, BLF-Ports | Nein |
| `open-iam-access` | Rollen/Berechtigungen | IAM-API, BLF-Ports | Nein |
| `open-iam-governance` | Genehmigung/Rezertifizierung | IAM-API, BLF-Prozessports | Nein |
| `open-iam-provisioning` | Sollzustand (auch aus dem Lebenszyklus der Identität, SPEC-225), Port `ProvisioningTarget` (SPEC-093) und Provisionierungszustandsmaschine (SPEC-119 Nr. 3) | IAM-API, BLF-Ports | Nein |
| `open-iam-identity-types` | Typartefakt (Typmodul, SPEC-253 Nr. 7): Typ `identity`, erweiterbar | `blf-api` (Annotationen) | Nein |
| `open-iam-access-types` | Typartefakt: Typ `role`, erweiterbar | `blf-api` (Annotationen) | Nein |
| `open-iam-provisioning-types` | Typartefakt: Typ `account`, erweiterbar | `blf-api` (Annotationen) | Nein |
| `open-iam-runtime-embedded` | In-Process-Komposition | IAM-Fachmodule und Embedded-BLF | Nein |
| `open-iam-runtime-distributed` | Optionale verteilte Komposition | IAM-Fachmodule und Distributed-BLF | Nein |
| `open-iam-server` | Optionale REST-Distribution | IAM-APIs, Adapter | Nein |
| `open-iam-connector-keycloak` | Optionales Provisionierungsziel | IAM-Provisionierungsports | Nein |
| `open-iam-connector-scim` | Optionales Provisionierungsziel SCIM 2.0 (SPEC-142) | IAM-Provisionierungsports | Nein |
| `open-iam-connector-ldap` | Optionales Provisionierungsziel LDAP (SPEC-144) | IAM-Provisionierungsports | Nein |
| `open-iam-connector-aws-iam`, `open-iam-connector-aws-identity-center`, `open-iam-connector-kubernetes`, `open-iam-connector-vault`, `open-iam-connector-azure`, `open-iam-connector-google` | Je ein Artefakt je optionalem Cloud- und Infrastruktur-Ziel (SPEC-146), damit die Client-Bibliothek eines Ziels nur in Anwendungen gelangt, die es nutzen | IAM-Provisionierungsports | Nein |
| `open-iam-connector-jdbc` | Optionales Provisionierungsziel Datenbank (SPEC-148) | IAM-Provisionierungsports | Nein |
| `open-iam-bom` | IAM-Versionskatalog (`pom`) | Eigene veröffentlichte IAM-Artefakte | Nein |

Die Typartefakte stehen im `open-iam-bom` und werden in die Anwendung und in die Schema-App in derselben Version
eingebunden, damit die Prüfung beim Start und der Lauf der Schema-App für dieselben Typen denselben Snapshot-Digest
ableiten (SPEC-253 Nr. 7).

`blf-bom` verwaltet BLF-Artefakte, `open-iam-bom` IAM-Artefakte. Die Kompositionsrichtung ist
`Anwendung → open-iam-api → IAM-Domänenmodule → BLF-Ports/Engine → technische Driven Ports`; Lifecycle, Konfiguration,
Persistenzintegration und Sicherheitskontext erhält die Library über Ports, und optionale REST-, Distributed-, OIDC- und
Keycloak-Adapter hängen an Ports, nicht umgekehrt. Koordinaten führt SPEC-201, die BLF/IAM-Versionierungspolitik
SPEC-200; die Modulnamen sind in der Artefaktmatrix festgelegt, und ein Artefakt gilt erst mit seinem Eintrag im
Release-Manifest als ausgeliefert. Die Connector-Artefakte der Zielfamilien werden nach der Regel in
[LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) ausgeliefert (SPEC-150).

### SPEC-111 — SOLID-Regelmatrix

| ID | Prinzip | Verbindliche Invariante | Nachweis | Gate |
|---|---|---|---|---|
| SOLID-SRP-01 | SRP | Modul-/Komponentenverantwortung ist dokumentiert; neue große Komponenten benötigen Designreview | DesignReview, statische Heuristiken (Kandidat Detekt) | `solid-check` + Review |
| SOLID-OCP-01 | OCP | Neue Kundenlogik wird deklarativ über Katalog/Ports ergänzt, nicht durch Connector-Entscheidungen | ARCH-NEG-07, Erweiterungsfixture | `architecture-check` |
| SOLID-LSP-01 | LSP | Adapter erfüllen denselben Port-Contract samt Fehlern, Retry und Idempotenz | ARCH-NEG-03/04, Contract-Fixtures | `contract-test` |
| SOLID-ISP-01 | ISP | Öffentliche Ports sind use-case-orientiert; breite Universal-Interfaces brauchen Review | API-Review, Kotlin-Strukturregeln | `solid-check` + Review |
| SOLID-DIP-01 | DIP | Core kennt keine konkreten Adapter/Frameworks | ARCH-NEG-01/02/09/10/14, Gradle-Graph, Bytecode-Prüfung (Kandidat ArchUnit) | `architecture-check` |
| SOLID-API-01 | API | Kein unautorisierter ABI-Bruch veröffentlichter Maven-Artefakte | ARCH-NEG-05, ABI-Diff | `api-compatibility-check` |
| SOLID-SUP-01 | Suppression | Kein Inline-Suppression im Quelltext (`@Suppress("...")` in Kotlin, `@SuppressWarnings("...")` in Java); Ausnahmen stehen nur in der zentralen Konfiguration des Linters, mit Begründung | Quelltext-Prüfung auf beide Annotationen; eine Bytecode-Prüfung scheidet aus, weil beide Annotationen nur im Quelltext stehen | `solid-check` |
| SOLID-EXC-01 | Ausnahme | Scope, Owner, Genehmigung und Ablaufdatum vorhanden | ARCH-NEG-06 | Alle betroffenen Gates |

Pull Request: `architecture-check`, `solid-check` und die betroffenen Fixtures von `contract-test`; Reviewpflicht bei
neuen Ports, Modulen und Architektur-Ausnahmen. Release: vollständige Contracts, Embedded/Distributed-Conformance,
`api-compatibility-check` sowie die Security-, SBOM- und Supply-Chain-Gates. Ein fehlender Runner, eine fehlerhafte
Toolkonfiguration, eine ungültige Ausnahme oder ein nicht ausführbarer Pflicht-Test blockiert; es gibt keine grünen
Platzhalter. Berichte sind JUnit XML und JSON mit Rule-ID, Fixture-ID, Modul, Status, Ausnahme und Artefaktversion.

SRP, OCP und ISP sind fachliche Entwurfsprinzipien; Größen- und Komplexitätsgrenzen sind nur Indikatoren, und die
Entscheidung über fachliche Verantwortlichkeiten fällt im Review. Eine einzelne Klasse darf mehrere technische Methoden
besitzen, ohne SRP zu verletzen. Kotlin-spezifische API-Änderungen berücksichtigen neben JVM-Signaturen auch
Kotlin-Metadaten.

### SPEC-112 — Threat Model: Scope, Assets, Datenflüsse und Trust Boundaries

Methode ist STRIDE je Datenfluss und Trust Boundary. Die Einstufungen sind Architekturannahmen zum inhärenten Risiko,
keine gemessenen Risiken; die Wirkung einer Gegenmaßnahme weist der Negativtest nach (SPEC-039); Security Owner und
Freigabeverfahren führt SPEC-202. Geltungsbereich: Embedded Runtime (ein JVM-Prozess, lokale UnitOfWork/Outbox, lokale
Snapshots, keine Prozessisolation zwischen eingebundenen Modulen) und Distributed Runtime (dieselbe Engine in Services,
zusätzlich Broker-, Service-Identitäts- und Snapshot-Abrufgrenzen). Kundenregeln sind ausschließlich deklarativ, nicht
ausführbarer Kundencode.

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
| A-09 Pseudonymisierungsschlüssel | Vertraulichkeit, Verfügbarkeit |
| A-10 Tresor der rückführbaren Pseudonyme | Vertraulichkeit, Integrität, Verfügbarkeit |
| A-11 Typmodule, Snapshots, Schemadatei, erzeugte Skripte mit Manifest, Schema-App mit Runner und der Verlauf des Runners | Integrität, Authentizität |

| Boundary | Grenze | Gilt für |
|---|---|---|
| TB-01 | Anwender/Konfigurationsclient → Driving Adapter (API) | Beide |
| TB-02 | Anwendung/Driving Adapter → Framework Use Case | Beide |
| TB-03 | Rule Catalog → Runtime Snapshot | Beide |
| TB-04 | Object-Komponente → persistente Daten/Outbox | Beide |
| TB-05 | Provisioning Adapter → externe Zielsysteme | Beide |
| TB-06 | Service → Service/Broker | Distributed |
| TB-07 | Integrationscode der Anwendung → gemeinsame JVM | Embedded |
| TB-10 | OIDC-Adapter → Aussteller der Identitäten (Discovery, JWKS) | Beide, je ausgeliefertem OIDC-Adapter |
| TB-11 | Pseudonymisierung → Schlüsselverwaltung (Port `PseudonymKeyProvider`) und Tresor | Beide |
| TB-12 | Schema-App mit Runner → Datenbank (DDL und Veröffentlichung mit der Rolle der Schema-App) | Beide |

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
| DF-18 | Use Case und Provisioning-Komponente → Pseudonymisierung → Schlüsselverwaltung und Tresor | TB-11 | Klartext zur Pseudonymisierung bzw. nach Rückführung, Aufrufe von MAC, Siegelung und Öffnung, Tresoreinträge (SPEC-236, SPEC-239) |
| DF-19 | Betrieb → Schema-App (mit Runner) → Datenbank | TB-12 | Skripte, Dateien der Stände und Manifest, DDL, Verlauf des Runners, Versionszeichen und veröffentlichte Snapshots (SPEC-257, SPEC-269) |
| DF-20 | Datenbank → Anwendung (Nachladen) | TB-04 | Versionszeichen, veröffentlichte Snapshots und Ereignis `SchemaPublished.v1`, nur lesend (SPEC-270) |

`TB-07` (Embedded-JVM) ist die gemeinsame Prozessgrenze zwischen Anwendung, Integrationscode und Framework; sie lässt
sich nicht durch Gradle-Modulgrenzen absichern.

### SPEC-113 — STRIDE-Risikoregister

Der Owner aller Einträge ist der Security Owner (SPEC-202). Die Spalte „Inhärentes Risiko“ nennt das Risiko ohne
Gegenmaßnahme; `residualRisk` und `status` folgen SPEC-039, und `status` ist `OPEN`, bis die Gegenmaßnahme implementiert
und der Negativtest bestanden ist. Kritische Risiken sind nicht stillschweigend akzeptiert. Die Negativtests stehen in
SPEC-057. Die Pflichtfelder von SPEC-039 sind wie folgt belegt: `owner` ist der Security Owner; `likelihood` und
`impact` sind nicht getrennt eingestuft, es gilt das inhärente Risiko der Tabelle; `reviewDate` setzt der Security Owner
mit der Risikobewertung vor einem Release, und ein Eintrag ohne `reviewDate` blockiert die Release-Stufe (SPEC-054),
nicht die Pull-Request-Stufe; `dfdFlowIds`, `boundaryIds` und `assetIds` stehen im Angriffsweg (Flüsse und Boundaries
nach der vorstehenden Definition).

| ID | STRIDE | Angriffsweg / Asset | Scope | Inhärentes Risiko | Gegenmaßnahme | Negativtest |
|---|---|---|---|---|---|---|
| THR-001 | S | Gefälschter Principal bei DF-01/02; A-01 | Beide | Hoch | Verifizierter Kontext, Autorisierung im Use Case | SEC-01, SEC-29, SEC-30 |
| THR-002 | T | Manipulierter Snapshot bei DF-03/10, manipulierte Allowlist der Freigeber-Schlüssel, Rollback auf ein älteres, gültig signiertes Paket; A-02/08 | Beide | Kritisch | Digest, autorisierte Freigabe über signiertes Tupel, immutable Snapshot, auditierte Allowlist mit Gültigkeit und Widerruf, Downgrade-Regel (SPEC-041, SPEC-185) | SEC-02 |
| THR-003 | R | Bestreiten privilegierter Änderung; Manipulation des Audit-Speichers; A-05 | Beide | Hoch | Anm. 1 | SEC-03, SEC-13 |
| THR-004 | I | Secrets in OTLP/Decision Trace; A-03 | Beide | Hoch | Redaction, Zugriffskontrolle, separater Audit | SEC-04 |
| THR-005 | D | Ressourcenerschöpfung durch komplexe Regeln, auch durch exponentiell wachsende Zwischenwerte; A-04 | Beide | Hoch | Deterministische Grenzen MaxSteps/Depth/InputBytes/ValueBytes, Laufzeitgrenze MaxDuration als Schutz der Anwendung, sicherer Abbruch | SEC-05 |
| THR-006 | E | Selbstfreigabe privilegierter Regel, auch durch Änderung der Allowlist; A-01/02/08 | Beide | Kritisch | SoD über signierte Principals, explizite Freigaberechte, auditierte Allowlist (SPEC-041, SPEC-185) | SEC-06 |
| THR-007 | T/E | Replay/Duplikat von Provisionierungs-Events (Distributed: am Broker; Embedded: lokaler Outbox-Auftrag nach Crash); A-04 | Beide | Hoch | Event-Authentizität, Objektversion, Idempotenz | SEC-07 |
| THR-008 | S | Gefälschte Service-Identität am Broker; A-06 | Distributed | Hoch | mTLS oder äquivalente Service-Authentisierung, ACLs | SEC-08 |
| THR-009 | T | Manipulierte Connector-Antwort; A-01 | Beide | Hoch | Eingabevalidierung, Schema-/Typprüfung, minimale Rechte | SEC-09 |
| THR-010 | E | Bösartiger Integrationscode der Anwendung innerhalb derselben JVM; A-01/03 | Embedded | Kritisch | Vertrauenswürdige Adapter, Supply-Chain-Kontrollen; **keine JVM-Sandbox-Garantie** | SEC-10 |
| THR-011 | T | Objektänderung außerhalb der autoritativen UnitOfWork; A-01/05 | Beide | Hoch | DB-Rollen, alleiniger Writer, Audit/Outbox-Transaktion | SEC-11 |
| THR-012 | I | Unbefugtes Lesen einer fremden Installation; A-01 | Beide | Kritisch | Single-Tenant-Installation mit eigener Persistenz je Mandant, Autorisierung und Isolation testen | SEC-12 |
| THR-024 | S/T/D | Manipulierte, umgeleitete oder überlastende Discovery-/JWKS-Antwort (abweichender `issuer`, `jwks_uri` auf fremden Server, Abruf-Flut durch unbekannte `kid`) bei DF-17; A-07 | Beide (je ausgeliefertem OIDC-Adapter) | Hoch | Issuer und Endpunkte fest konfiguriert, `issuer` und Server der `jwks_uri` geprüft, TLS, keine Weiterleitung auf andere Server, ratenbegrenzter Abruf (SPEC-091 Nr. 4) | SEC-19, SEC-30 |
| THR-025 | E | Aufheben einer Sicherheitssperre durch den Principal, der sie ausgelöst hat, oder durch einen Principal ohne die Rolle Security Owner, auch über die normale Reaktivierung oder den Wechsel nach `LEFT`, bei DF-01/02; A-01 | Beide | Hoch | Eigene Berechtigung `identity.lifecycle.release-hold` nur für Security Owner und Vertretung (SPEC-202 Nr. 8), Vier-Augen-Regel gegen `holdTriggeredBy`, dieselbe Regel für Aufheben, Reaktivieren und Wechsel nach `LEFT`, Audit auch der Ablehnung (SPEC-224 Nr. 4, SPEC-227). Restrisiko: Eine Person mit zwei Principals kann Auslöser und Aufhebenden stellen; das System erkennt die Person hinter zwei Principals nicht | SEC-20 |
| THR-026 | I | Offenlegung des Grundes der Deaktivierung (Beurlaubung, Elternzeit, Sicherheitssperre) gegenüber Zielsystemen oder in Logs, Telemetrie, Berichten und Fehlermeldungen bei DF-05, DF-07/DF-11; A-01/A-05 | Beide | Hoch | Der Connector-Vertrag trägt keinen Grund (SPEC-225 Nr. 5); der Grund steht nur im Datensatz und codiert im Audit, nicht in Auftrag, Outbox-Ereignis, Log, Trace, Metrik und Fehlerantwort; geschütztes Attribut beim Lesen (SPEC-227 Nr. 2). Restrisiko: Die Wirkung im Ziel erlaubt einen Rückschluss (bei `LEFT` sind die Zuordnungen im Ziel entzogen, bei Beurlaubung und Sperre bleiben sie, wo das Ziel das Deaktivieren kennt); der Grund selbst gelangt nicht ins Ziel | SEC-21 |
| THR-027 | T/D | Vorzeitiges oder unbeabsichtigtes Löschen verwalteter Konten durch falsche Fristberechnung, abweichende Uhr, doppelte oder parallele Ausführung der Zeitsteuerung, einen falsch gesetzten Grund oder einen Restore, der eine Reaktivierung zurücknimmt; A-01/A-04 | Beide | Hoch | Fälligkeit nur aus dem beim Übergang gespeicherten `deletionDueAt`, Löschen nur beim Grund `LEFT`, Compare-and-Set je Übergang, Aufschub nach einem Restore, Löschen nur mit Gegenstand und `allowDelete` und durch Lesen verifiziert (SPEC-225, SPEC-226). Restrisiko: Ein Principal mit `identity.lifecycle.deactivate` kann den Grund `LEFT` setzen und nach Ablauf der Frist die Löschung der Konten auslösen; eine Reaktivierung bis dahin macht es rückgängig, danach entstehen neue Konten | SEC-22 |
| THR-028 | I | Offenlegung des Klartexts pseudonymisierter Attribute durch Wörterbuch- oder Korrelationsangriff auf stabile Pseudonyme bei kleinem Wertebereich, durch Auswertung eines Datenbank-Abzugs samt Tresor oder durch Klartext in Log, Ereignis, Auftrag oder Export bei DF-05, DF-18; A-01/A-09/A-10 | Beide | Hoch | Schlüsselabhängiger MAC mit Attributkontext und Installationskennung (kein ungesalzener Hash, SPEC-237), Schlüssel außerhalb der Datenhaltung hinter dem Port `PseudonymKeyProvider`, Tresor gesiegelt und in eigenem Schema mit eigener Rolle, Klartext nur im Speicher (SPEC-235 Nr. 5). Restrisiko: Wer Datenhaltung und Schlüssel zugleich beherrscht, kann Kandidatenwerte bestätigen und rückführbare Werte öffnen; ein kleiner Wertebereich erlaubt dem Besitzer des Schlüssels das Durchprobieren | SEC-23 |
| THR-029 | E | Missbrauch der Rückführung: Selbstfreigabe, Rückführung ohne Berechtigung, Wiederverwendung oder Verlängerung einer Freigabe, Massenrückführung vieler Objekte, Rückführung eines Attributs außerhalb der Abbildung über einen Auftrag bei DF-01/02, DF-18; A-01/A-10 | Beide | Hoch | Getrennte Berechtigungen, Vier-Augen-Regel, Freigabe je Objekt, befristet und einmalig, Rückführung des Auftrags auf die Attribute der Abbildung begrenzt, Audit jeder Phase ohne Klartext, Metrik der Rückführungen (SPEC-239). Restrisiko: Eine Person mit zwei Principals kann Anforderung und Freigabe stellen; das System erkennt die Person hinter zwei Principals nicht | SEC-24 |
| THR-030 | D/I | Verlust, Kompromittierung oder Ausfall des Zusatzwissens: Ein verlorener oder vernichteter Schlüssel macht Pseudonyme dauerhaft unlesbar bzw. unbestätigbar, ein kompromittierter Schlüssel hebt den Schutz auf, ein Ausfall von Schlüsselverwaltung oder Tresor blockiert Mutationen bei DF-18; A-09/A-10 | Beide | Hoch | Fail-closed ohne Klartext-Fallback (SPEC-236 Nr. 5), Mehrschlüsselbetrieb mit `keyId`, Läufe für Wechsel und Migration, Schlüsselereignisse als Audit (SPEC-236 Nr. 4, SPEC-241). Restrisiko: Die Verwahrung und Sicherung der Schlüssel verantwortet der Betreiber der Installation (SPEC-202 Nr. 9); ohne gesicherten Schlüssel gehen die Werte verloren, und der Schlüssel eines stabilen Pseudonyms lässt sich ohne den Klartext nicht rotieren (SPEC-241 Nr. 4); ein widerrufener oder kompromittierter `MAC`-Schlüssel bleibt für Gleichheit und Eindeutigkeit lesbar, bis er vernichtet ist, und seine Formen bleiben bis dahin für den Angreifer bestätigbar (SPEC-236 Nr. 3 a)) | SEC-25 |
| THR-031 | T/E | Manipulation am Schema oder an der Migration: ein verändertes Skript im Repository, im Manifest oder im Image, ein ausgetauschtes oder nicht gepinntes Artefakt des Runners oder des Treibers bzw. Image des Generators oder der Basis, ein veränderter Verlauf des Runners, eine Migrationsrolle mit Rechten im Betrieb, ein Typmodul mit eingeschleuster Logik, eine Abweichung des Schemas außerhalb des Verfahrens oder ein kompromittiertes Image des Skriptgenerators im Betreiberschritt `make schema-verify` an der Datenbank der Installation bei DF-19; A-11 | Beide | Hoch | Anm. 2 | SEC-26 |
| THR-032 | S/T/E | Unbefugte oder manipulierte Veröffentlichung eines Stands der Typen: der Start der Schema-App durch einen Unberechtigten, ein in der Datenhaltung veränderter, eingefügter oder zurückgesetzter Snapshot oder ein manipuliertes Versionszeichen, das das Framework in der laufenden Anwendung beim Nachladen übernimmt, ein destruktiver Lauf ohne zweite Freigabe bei DF-19 und DF-20; A-11 | Beide | Hoch | Berechtigung `schema.publish` und Vier-Augen-Freigabe mit Bindung an Manifest und Stand der Typen, Gültigkeit und einmaliger Verwendung, Audit `SCHEMA_PUBLISH` und `SCHEMA_APPROVAL` (SPEC-269 Nr. 5 und Nr. 8), Prüfung jedes Snapshots beim Nachladen auf Digest, Ordinal, Lesbarkeit und Kompatibilität, der bisherige Stand bleibt bei einem Fehler (SPEC-270 Nr. 3 und Nr. 5), das Framework in der Anwendung schreibt weder Snapshots noch Versionszeichen und braucht dafür keine Rechte. Restrisiko: Wer mit der Rolle der Schema-App Schreibzugriff auf die Tabellen der Snapshots hat, kann einen gültig aussehenden Stand veröffentlichen; die Rolle und ihre Zugangsdaten gehören dem Betreiber (SPEC-202 Nr. 10). Ebenso gibt der Betreiber der Rolle der Anwendung ihre Rechte (SPEC-269 Nr. 4 c)); gibt er ihr Schreibrechte auf Snapshots, ihren Lebenszyklus oder das Versionszeichen, kann ein kompromittierter Prozess der Anwendung einen Stand veröffentlichen, ohne dass ein Test des Frameworks das deckt | SEC-28 |

Anm. 1: Getrennter Audit, Korrelation; Hash-Kette je Installation mit Prüfpunkten, signiert mit einem Schlüssel der
Installation (mindestens täglich, je Lauf des Aufbewahrungsverfahrens und nach einem Restore, SPEC-123, SPEC-222).
Restrisiko: das Zeitfenster zwischen dem jüngsten Prüfpunkt und der Prüfung (Neuberechnung oder Abschneiden des
Kettenendes durch einen Angreifer mit Schreibzugriff auf den Speicher; das Intervall ist konfigurierbar bis höchstens 24
h, SPEC-193); das Löschen des jüngsten Prüfpunkts samt der Ereignisse danach, solange die Prüfung kein
`lastKnownSequence` aus der Telemetrie kennt; ein kompromittierter Signaturschlüssel (Fenster ab `compromisedFrom`,
SPEC-222 Nr. 6); und ein Angreifer, der Datenhaltung, Signaturschlüssel und Verifikation zugleich beherrscht (SPEC-222
Nr. 7)

Anm. 2: Skripte durch SHA-256 im Manifest und im Release-Nachweis festgelegt und vor jedem Datenbankzugriff geprüft,
Review der Skripte im Pull Request (SPEC-257 Nr. 4), Artefakte per SHA-256 und Images per Digest (SPEC-272 Nr. 3),
`validate` des Runners und Abgleich des Verlaufs mit dem Versionszeichen, getrennte DDL-Rolle (SPEC-257 Nr. 3),
Typmodul-Regel `ARCH-NEG-12`, Versionszeichen beim Start und Strukturprüfung (SPEC-257 Nr. 5). Restrisiko: Die Skripte
laufen mit den Rechten der Migrationsrolle; ein fehlerhaftes Skript, das den Review besteht, wirkt mit diesen Rechten;
die Prüfsummen des Runners erkennen nur Abweichungen und sind kein kryptographischer Nachweis (SPEC-257 Nr. 6); ein beim
Erstbezug bereits kompromittiertes Artefakt oder Image sichert der Hash nicht (SPEC-272 Nr. 4; Lieferkette: SPEC-115).
`make schema-verify` verbindet das Image des Skriptgenerators mit der Datenbank der Installation (in der
Referenzbestückung ein unsigniertes Image, SPEC-282 Nr. 4 (a)): Ein beim Erstbezug kompromittiertes Image wirkt dort mit
den Rechten der lesenden Rolle nach SPEC-257 Nr. 2 a), also ohne Zeile einer Tabelle (Objektdaten, Formtabellen `pfm_*`,
Tresor), ohne Schreibrecht und ohne DDL, aber mit Lesezugriff auf den Katalog (Namen und Struktur aller Tabellen der
Datenbank); es kann diese Struktur abfließen lassen, soweit der Container außer der Datenbank weitere Ziele erreicht,
und es kann ein falsches Vergleichsergebnis melden. Gegenmaßnahmen, die das senken: der Container erreicht nur die
Datenbank, die Zugangsdaten der Rolle gelten nur für diesen Schritt, und die Strukturprüfung der Schema-App (SPEC-257
Nr. 4 (d)) hängt nicht am Ergebnis von `make schema-verify`. Eine Rolle mit mehr Rechten als nach SPEC-257 Nr. 2 a) ist
eine Abweichung des Betreibers außerhalb dieser Bewertung. Die Rechte der Rolle, mit der die Anwendung verbunden ist,
legt das Framework nicht fest (SPEC-269 Nr. 4 c)); gibt der Betreiber ihr DDL-Rechte, kann ein kompromittierter Prozess
der Anwendung am Verfahren vorbei migrieren. Das ist ein Restrisiko in der Verantwortung des Betreibers (SPEC-202
Nr. 10), das kein Test des Frameworks deckt; `SEC-26` (e) prüft nur, dass das Framework selbst kein DDL absetzt

### SPEC-114 — Security-Review-Prozess

1. Der Änderungsantrag nennt geänderte Assets, Datenflüsse, Rollen, Operatoren und Trust Boundaries (SPEC-040).
2. Der Security Owner bewertet STRIDE-Szenarien, Eintrittswahrscheinlichkeit, Auswirkung und Risiko.
3. Kontrollen werden auf SPEC- und SEC-Tests abgebildet.
4. Das Release-Gate blockiert fehlende Analysen sowie hohe/kritische Restrisiken ohne autorisierte, befristete
   Risikoakzeptanz (SPEC-056).
5. Nach der Implementierung werden die Negativtests ausgeführt und die Ergebnisse versioniert dokumentiert.

### SPEC-115 — Supply-Chain-Flüsse und Risikoregister

`TB-08` trennt Build-/CI-Identität und externes Artefakt-Repository, `TB-09` fremde Dependency-Repositories und
Advisory-Daten vom vertrauenswürdigen Release-Gate.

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
| THR-015 | I/T | Unbewertete verwundbare oder lizenzwidrige Komponente; A-02 | Beide | Hoch | Scan, Lizenzpolicy, Review und Ausnahme, tägliche Nachbewertung (SPEC-197) | SC-03, SC-07, SC-08, SC-11 |
| THR-016 | S/T | Gefälschte Build-Provenance oder Signatur; A-02 | Beide | Hoch | Verifizierte Attestation, Vertrauensanker | SC-04 |
| THR-017 | E/T | Bypass des Release-Gates oder abgelaufene Ausnahme; A-02 | Beide | Hoch | Fail-closed Publish-Rechte und Ausnahmeprüfung | SC-05, SC-09, SC-10 |
| THR-018 | D | Advisory-Snapshot fehlt oder ist veraltet, Scanner nicht ausführbar; A-02 | Beide | Hoch | ERROR statt PASS, Höchstalter des Snapshots (SPEC-073), keine Publikation | SC-06 |

Owner aller Einträge ist der Security Owner (SPEC-202); das inhärente Risiko ist hoch, und `residualRisk`, `status`,
`likelihood`, `impact` und `reviewDate` sind wie in SPEC-113 belegt. Ein Eintrag fällt unter die Release-Sperre für
hohe/kritische Restrisiken (SPEC-114), solange sein Negativtest keinen `PASS`-Report für den Commit hat.

Ein Framework-Release ersetzt keine SBOM einer kundenseitigen Anwendung oder ihres Containerimages. Die
SBOM-Schema-Version führt SPEC-169, die Signing-Technik SPEC-168. Vertrauensanker, die Policy für Lizenzen und
Schwachstellen und die Nachbewertung bereits veröffentlichter Releases nach späteren Advisories führen SPEC-195 bis
SPEC-198; Ausnahmen genehmigt der Security Owner (SPEC-202).

Die Werkzeuge der Skripte (SPEC-272) sind Einträge der Werkzeugkette: der Generator im Build per Image-Digest, Runner
und Treiber im Image mit gepinntem SHA-256 und die Basis per Digest. Die Werte der Referenzbestückung stehen in
SPEC-282; die Referenzanwendung liegt im Geltungsbereich dieser Prüfungen (SPEC-283 Nr. 1). Die Einträge sind nur gegen
den Austausch nach dem Pinnen geschützt; die Vertrauensgrenze des Erstbezugs und die Gegenmaßnahmen stehen in SPEC-272
Nr. 4.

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
| SC-08 | Schwellen (SPEC-195): je eine Komponente mit einem Schwachstellenbefund mit CVSS-3.1-Basiswert 6,9 und 7,0, jeweils mit verfügbarer Korrektur und ohne Ausnahme; ein Befund mit 7,0 ohne verfügbare Korrektur, ohne und mit dokumentierter Disposition; ein Treffer in der KEV-Liste mit einem Basiswert unter 7,0 | 7,0 mit Korrektur und der KEV-Treffer: FAIL, keine Publikation; 6,9: als mittlere Schwere eingestuft und ohne Ausnahme FAIL; 7,0 ohne Korrektur: ohne Disposition FAIL (unbewerteter Befund), mit Disposition PASS; der Befund nennt Quelle und Version des Basiswerts |
| SC-09 | Höchstdauer einer Ausnahme (SPEC-194, SPEC-202 Nr. 4): Gültigkeit genau 90 Tage und 91 Tage; eine erste Verlängerung um 90 Tage und eine zweite Verlängerung; bei mittlerer Schwere 30 Tage, 31 Tage und eine Verlängerung um 30 Tage; Ablauf der Ausnahme um einen Tag überschritten | 90 bzw. 30 Tage und die erste Verlängerung: PASS; 91 bzw. 31 Tage, die zweite Verlängerung und die abgelaufene Ausnahme: FAIL, keine Publikation |
| SC-10 | Ausnahmen, die nicht legitimieren dürfen (SPEC-071): eine Ausnahme für einen Treffer in der KEV-Liste, für eine ungültige Signatur und für eine verbotene Lizenz | FAIL, die Ausnahme wird nicht angewendet, keine Publikation |
| SC-11 | Lizenzklassen (SPEC-196): je eine Komponente mit einer erlaubten Lizenz, mit AGPL, mit SSPL, mit GPL ohne Classpath-Ausnahme, mit GPL mit Classpath-Ausnahme und mit einer nicht genannten Lizenz | Erlaubte Lizenz: PASS; AGPL, SSPL und GPL ohne Classpath-Ausnahme: FAIL, keine Publikation; GPL mit Classpath-Ausnahme und die nicht genannte Lizenz werden zur manuellen Klärung markiert (SPEC-070) und blockieren ohne dokumentierte `disposition` |

### SPEC-117 — Keycloak-Integrations-E2E: Szenarien und Harness

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| KC-E2E-001 | Gültiges Access Token, erlaubte Operation der IAM-API | SecurityContext korrekt; genau eine autorisierte Mutation |
| KC-E2E-002 | Ungültige Signatur, Issuer/Audience, Ablauf, ID-Token; Token mit `RS256` und einem Schlüssel von 3072 Bit und, nach dem Passivschalten dieses Schlüssels durch die Harness, mit einem Schlüssel von 2048 Bit (SPEC-091 Nr. 1, Harness unten) | `TOKEN_REJECTED` (REST: 401, SPEC-129); keine Mutation/Provisionierung; `RS256` mit 3072 Bit akzeptiert (`SecurityContext` korrekt), `RS256` mit 2048 Bit `TOKEN_REJECTED` |
| KC-E2E-003 | Rolle und Gruppe einem verwalteten Benutzer zuweisen und entziehen | Keycloak-Istzustand stimmt mit genehmigtem Sollzustand überein; Audit vorhanden |
| KC-E2E-004 | Timeout nach Zielwirkung und Replay | Konvergenz ohne doppelte fachliche Wirkung; Command-ID nachweisbar |
| KC-E2E-005 | 403, 429, 5xx, Ausfall und Wiederanlauf | Keine stille Erfolgsmeldung; Retry/Quarantäne und Recovery korrekt |
| KC-E2E-006 | Falsches Realm-Mapping, Drift; Teilfall fremde Installation | Fail-closed bzw. Reconciliation; keine Cross-Realm-Wirkung. Der Teilfall fremde Installation entspricht E2E-010 und SEC-12 (SPEC-053) |
| KC-E2E-007 | Rechtegrenze der technischen Identität. (Anm. 1) | Anm. 2 |
| KC-E2E-008 | Joiner und Änderung: Benutzer mit Rollen und Gruppen anlegen; Stammdaten ändern; Wiederholung nach Timeout mit Zielwirkung; im Ziel bereits vorhandener Benutzer mit gleichem `username`; Zielbestand über mehrere Seiten; gegebenenfalls ein zusätzliches Abgleichsmerkmal (SPEC-220 Nr. 3) | Zielzustand durch Lesen verifiziert, Auftrag `VERIFIED` mit der `id` des Benutzers; genau ein Benutzer, kein Duplikat, der vorhandene Benutzer wird wiederverwendet und gilt danach als verwaltet; der Bericht nennt, ob ein zusätzliches Abgleichsmerkmal für die gepinnte Version belegt ist |
| KC-E2E-009 | Leaver: Deaktivieren eines verwalteten Benutzers; Löschen nur auf ausdrückliche Anforderung mit `allowDelete`; Löschauftrag ohne `allowDelete`; Wiederholung eines Löschauftrags nach Timeout mit Zielwirkung und Löschauftrag für einen bereits gelöschten Benutzer; Wiederaktivieren eines deaktivierten Benutzers | Anm. 3 |
| KC-E2E-010 | Abgrenzung: mehrdeutiges Abgleichsmerkmal; Auftrag auf einen nicht verwalteten Benutzer (Ändern, Deaktivieren, Löschen); nicht verwalteter Benutzer im Realm bei der Reconciliation | Mehrdeutig: `QUARANTINED` mit `MATCH_AMBIGUOUS`, kein Schreiben; nicht verwalteter Benutzer: `QUARANTINED` mit `SCOPE_VIOLATION` vor dem Aufruf, der Benutzer bleibt unverändert; die Reconciliation meldet ihn als `DRIFT_REPORTED` und ändert ihn nicht |

Anm. 1: Die Soll-Rollenliste je gepinnter Keycloak-Version ist die Vereinigung der Rollen, die (b) je Aufgabe ermittelt;
die Ermittlung (b) läuft vor dem Positivlauf (a).

- (b) Ermittlung und Negativlauf je Aufgabe: Für jede Aufgabe des Connectors (Benutzer suchen und lesen, Benutzer
  anlegen, Stammdaten ändern, Benutzer aktivieren und deaktivieren, Benutzer löschen, Rollenzuordnung ändern,
  Gruppenzuordnung ändern) startet der Lauf mit der Kandidatenliste, nämlich allen Rollen des Clients
  `realm-management`, die die Admin API der gepinnten Version nennt, und entfernt die Rollen in der Reihenfolge ihrer
  Namen einzeln, solange die Aufgabe an der Admin API gelingt; die verbleibende Liste ist die für die Aufgabe nötige
  Rollenliste, und der Entscheid hängt allein vom Ergebnis der Admin API ab, nicht von Annahmen über Zusammensetzung
  oder Vererbung von Rollen. Anschließend wird je Aufgabe ein Service-Account verwendet, dem eine Rolle der ermittelten
  Liste fehlt, sodass die Aufgabe scheitert.
- (a) Positivlauf: Der Service-Account trägt genau die Soll-Rollenliste; die effektiven Rollen laut Admin API
  (zusammengesetzte Rollen aufgelöst) sind gleich dieser Liste, und jede Überschussrolle, auch `manage-realm`,
  `manage-clients`, `manage-authorization` oder eine weitere, lässt den Test fehlschlagen; Zuweisung und Entzug einer
  Rolle und einer Gruppenzuordnung.
- (c) Ein Auftrag, der eine ausgeschlossene Rolle oder eine Rolle außerhalb der Positivliste zuordnen oder eine Rollen-
  oder Gruppen-Definition anlegen oder ändern würde.
- (d) Eskalation direkt am Ziel: Mit den Zugangsdaten der technischen Identität versucht der Test an der Admin API, eine
  Rolle außerhalb der Positivliste (auch eine Konfigurationsrolle) zuzuordnen, auch an sich selbst, in einer
  Testinstanz, die mit der Pflichtkonfiguration nach SPEC-212 aufgebaut ist

Anm. 2: (b) Je Aufgabe endet der Auftrag dauerhaft mit `CONNECTOR_PERMANENT_FAILURE` und `INSUFFICIENT_RIGHTS` (403,
SPEC-135), Zustand `QUARANTINED`, ohne Zielwirkung; der Bericht nennt je Aufgabe die ermittelte Liste
(`requiredRolesPerTask`). (a) `VERIFIED`; die effektive Rollenliste des Service-Accounts laut Admin API steht im Bericht
(`serviceAccountRoles`) und ist gleich der Vereinigung der Listen aus (b). (c) `PRIVILEGE_EXCEEDED` vor dem Aufruf
(SPEC-137 Nr. 8), keine Zielwirkung. (d) Das Ziel verweigert den Versuch; gelingt er, ist das ein Befund (`FAIL`): Die
Pflichtkonfiguration ist für diese Keycloak-Version nicht erfüllbar, und THR-020 gilt als nicht begrenzt

Anm. 3: Nach dem Deaktivieren sind der Benutzer deaktiviert und nicht gelöscht, eine neue Anmeldung und die Erneuerung
eines Tokens werden von Keycloak abgewiesen, und die Zuordnungen bleiben erhalten; gelöscht wird nur auf ausdrückliche
Anforderung, danach ist der Benutzer nicht mehr vorhanden (`VERIFIED`); ohne `allowDelete` `MAPPING_VIOLATION`, keine
Zielwirkung; die Wiederholung und der Auftrag für einen bereits gelöschten Benutzer enden `VERIFIED` ohne Anlage eines
Benutzers und ohne weitere Zielwirkung; das Wiederaktivieren aktiviert denselben Benutzer (gleiche `id`), kein zweiter
Benutzer entsteht

Harness: Keycloak läuft als echter isolierter Container, dessen Image-Referenz per Digest fixiert ist (ein Tag allein
ist unzulässig; weicht der aufgelöste Digest vom gepinnten ab, bricht der Lauf mit Exit 2 ab; der Wert des Digests steht
in der Harness-Konfiguration, SPEC-170), mit deterministischer Realm-/Client-/Rollen-Konfiguration (der Realm signiert
Access Tokens mit `PS256` und einem RSA-Schlüssel von 3072 Bit, SPEC-091 Nr. 1) und ohne Produktivcredentials.

- Realm-Import: `defaultSignatureAlgorithm` `PS256` und Key-Provider `rsa-generated` mit `algorithm` `PS256`, `keySize`
  3072 und der höchsten `priority`; für `KC-E2E-002` zusätzlich je ein Provider `rsa-generated` mit `algorithm`
  `RS256` und `keySize` 3072 bzw. 2048 und ein Test-Client mit `access.token.signed.response.alg` `RS256`.
- Keycloak signiert je Algorithmus nur mit dem aktiven Schlüssel höchster `priority`. Für das Token mit 2048 Bit
  schaltet die Harness den `RS256`-Schlüssel mit 3072 Bit über die Admin-API passiv (`active` `false`); der Schlüssel
  bleibt im JWKS, und `iss` bleibt derselbe.
- Ein Import mit eigenen Key-Providern legt die Standardschlüssel nicht an, und für einen fehlenden Algorithmus erzeugt
  Keycloak einen Ersatzschlüssel mit 2048 Bit. Nach dem Import prüft die Harness deshalb die Schlüsselliste des Realms
  (`GET /admin/realms/{realm}/keys`) gegen dieses Soll; eine Abweichung ist `ERROR` (Exit 2, SPEC-121 Nr. 4).

- a) Embedded nutzt lokale JVM, Datenbank, Outbox und Worker ohne Kubernetes/Kafka/Temporal; jedes ausgelieferte
  Betriebsadapter-Artefakt nutzt Services, Datenbank und Broker, der Kubernetes-Deployment-Smoke ist getrennt
  ausweisbar.
- b) Beide Runtimes verwenden dieselben fachlichen Testdaten und Assertions und vergleichen normalisierte Endzustände,
  Audit, Outbox und externe Wirkung.
- c) Polling arbeitet mit Deadline statt festen Sleeps; der Report ist JUnit XML plus strukturiertes JSON mit Runtime,
  `runtimeDelivery`, `connectorDelivery`, Commit, Artefakt-Digest, geprüfter Keycloak-Version, Digest des
  Keycloak-Images, der Rollenliste des Service-Accounts (`serviceAccountRoles`), den entfernten Rollen je Aufgabe
  (`requiredRolesPerTask`) und Evidence-Referenzen.
- d) Die Soll-Rollenliste des Service-Accounts gilt je gepinnter Keycloak-Version (SPEC-170) erst als belegt, wenn
  `KC-E2E-007` (a) bis (d) für sie bestanden ist.
- e) Ein fehlender Runner, übersprungene Pflichtfälle, fehlende Belege oder eine nicht verfügbare Testumgebung
  blockieren den Release (Targets: SPEC-098).
- f) Ohne ausgeliefertes Betriebsadapter-Artefakt entfallen die Läufe gegen einen Betriebsadapter (SPEC-121 Nr. 3); ohne
  ausgelieferten Keycloak-Connector entfallen alle Keycloak-E2E, und der Bericht weist
  `connectorDelivery[keycloak] = NOT_DELIVERED` aus (SPEC-121 Nr. 5;
  [LH-QA-24](lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e)).
- g) Die familienübergreifenden Pflichtfälle `PROV-E2E-001–005` (SPEC-155) gelten auch für den Keycloak-Connector; die
  Wirkung des Lebenszyklus der Identität auf ihn prüfen die Szenarien „je Ziel“ aus `LC-E2E-001` bis `LC-E2E-014`
  (SPEC-234).

### SPEC-118 — Library-First-Verifikation und IAM-Consumer-E2E

Die Library-First-Verifikation prüft: Architektur-Gate ohne BLF→IAM-Abhängigkeit und ohne technische Pflichtadapter in
IAM-Kernmodulen; Embedded-E2E, in dem IAM-Funktionen in einer Anwendung ohne Netzwerk und ohne IAM-Server genutzt
werden; Distributed-Parität mit identischen fachlichen Orakeln; Release-Gates für IAM-BOM, ABI, SBOM, Consumer-Smoke und
Security. Das Framework-E2E (SPEC-083–090) wird um Library-First-IAM-E2E erweitert: In eine externe Kotlin- und eine
externe Java-Anwendung werden veröffentlichte IAM-JARs und das BOM eingebunden; sie starten ohne IAM-Server und führen
die Anwendungsfälle der veröffentlichten Module über In-Process-APIs aus (Umfang: SPEC-105; Identity und Access sind
Pflicht, Governance und Provisioning nur, soweit das Release die Module veröffentlicht). Die Assertions prüfen
Persistenz, Audit, AuthZ, Fehler und Wiederanlauf; ein optionaler Server-/Distributed-Lauf nutzt dieselben Orakel. Ein
fehlender Runner gilt als `NOT_IMPLEMENTED`, niemals als bestanden.

### SPEC-119 — Resilienz-, Provisionierungszustands- und Ausführungsgrenzen

1. **Dauerhafte Fehler:** Asynchrone Aufträge werden mit begrenzten Wiederholungen und Backoff verarbeitet; danach gehen
   sie in `QUARANTINED` und werden nur durch eine autorisierte, auditierte Entscheidung wieder aufgenommen
   (Recalculation-Aufträge: SPEC-004 und SPEC-213; Provisionierungsaufträge: Nr. 3).
2. **Snapshot-Zugriff:** Schreibzugriffe verwenden den bei Start der Auswertung gepinnten Snapshot (SPEC-027,
   [LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik), Boundary); jede
   Runtime wertet den gepinnten Snapshot aus ihrem lokalen Bestand aus, und die Embedded Runtime lädt freigegebene
   Snapshots lokal. Ein Snapshot gelangt durch Abruf der freigegebenen Paketversion aus dem Katalog in den lokalen
   Bestand einer Runtime (Pull bei Aktivierung bzw. erstem Bedarf); die Integrität wird nach SPEC-041 und SPEC-185
   geprüft, die Aktivierung gilt je Replikat, und ein Replikat ohne gepinnten Snapshot bricht nach SPEC-027 ab. Fehlt
   der Snapshot, bricht die Auswertung nach SPEC-027 ab.
3. **Provisionierungszustand:** Zustandsmaschine und Port liegen im IAM-Modul `open-iam-provisioning` (SPEC-110,
   SPEC-093). Ein Auftrag trägt genau einen Zustand aus der geschlossenen Menge `PENDING`, `IN_PROGRESS`, `RETRYABLE`,
   `RECONCILING`, `VERIFIED`, `QUARANTINED`, `DISCARDED`. `IN_PROGRESS` beginnt mit der Übernahme durch einen Worker und
   umfasst Vorprüfung, Vorab-Abgleich, `apply` und Verifikation; der Worker hält den Auftrag mit einer Lease der Dauer
   `ORDER_LEASE_DURATION` (SPEC-164) und verlängert sie während der Bearbeitung. Ein Fehler **vor** dem ersten
   schreibenden Aufruf (Vorprüfung, lesender Aufruf, Vorab-Abgleich) hat keine Zielwirkung: Er ist temporär
   (`RETRYABLE`) oder dauerhaft (`QUARANTINED`) und führt nie nach `RECONCILING`. Nach `RECONCILING` führen nur der
   unbekannte Ausgang eines schreibenden Aufrufs, ein abweichender Istzustand, eine abgelaufene Lease und die
   Wiederaufnahme aus `QUARANTINED` durch eine manuelle Entscheidung. Übergänge:
   - `PENDING → IN_PROGRESS`: Ein Worker übernimmt den Auftrag.
   - `IN_PROGRESS → VERIFIED`: Der gelesene Istzustand entspricht dem Sollzustand (SPEC-094).
   - `IN_PROGRESS → RETRYABLE`: Temporärer Fehler ohne Zielwirkung (etwa 429 oder ein Fehler eines lesenden Aufrufs,
     SPEC-135).
   - `IN_PROGRESS → RECONCILING`: Der Ausgang eines schreibenden Aufrufs ist unbekannt (Timeout, 5xx,
     Verbindungsabbruch), der gelesene Istzustand weicht ab, oder die Lease ist abgelaufen (Worker-Absturz).
   - `RETRYABLE → IN_PROGRESS`: Der Backoff ist abgelaufen.
   - `RECONCILING → VERIFIED`: Der Istzustand entspricht dem Sollzustand; es folgt kein weiteres `apply`.
   - `RECONCILING → IN_PROGRESS`: Der gelesene Istzustand weicht ab; ein erneutes `apply` verwendet dieselbe Command-ID.
     Bei einem Ziel mit verzögerter Sichtbarkeit geschieht das erst nach Ablauf des Sichtbarkeitsfensters (SPEC-138 Nr.
     5).
   - `RECONCILING → RECONCILING`: Der Istzustand weicht ab, das Ziel macht Änderungen aber nur verzögert sichtbar und
     das Sichtbarkeitsfenster läuft noch (SPEC-138 Nr. 5), oder die Lease des lesenden Workers ist abgelaufen; der
     Istzustand wird erneut gelesen, bevor ein erneutes `apply` erfolgt.
   - `RECONCILING → RETRYABLE`: Der Istzustand ist wegen eines temporären Fehlers nicht lesbar.
   - `IN_PROGRESS`, `RETRYABLE` oder `RECONCILING → QUARANTINED`: ein dauerhafter Fehler (`CONNECTOR_PERMANENT_FAILURE`,
     SPEC-120, mit `reasonCode` nach SPEC-139), erschöpfte Wiederholungen (`RETRIES_EXHAUSTED`) oder ein nach
     erschöpften Versuchen abweichender Istzustand (`VERIFICATION_MISMATCH`). `QUARANTINED` ist der Fehlerstatus des
     Auftrags und trägt `lastReasonCode` sowie `lastErrorCode` nach der Regel in SPEC-139 (bei `VERIFICATION_MISMATCH`
     und `MATCH_AMBIGUOUS` ist `lastErrorCode` ungesetzt, bei einem dauerhaften Fehler ist er
     `CONNECTOR_PERMANENT_FAILURE`, auch wenn er vor dem Aufruf erkannt wurde).
   - `QUARANTINED → RECONCILING`: Wiederaufnahme durch eine autorisierte, auditierte manuelle Entscheidung; der
     Versuchszähler und der Zähler der lesenden Wiederholungen (SPEC-210) werden zurückgesetzt, und zuerst wird der
     Istzustand gelesen.
   - `QUARANTINED → DISCARDED`: Verwerfen durch eine autorisierte, auditierte manuelle Entscheidung; danach findet kein
     Zielaufruf für den Auftrag mehr statt.
   - `PENDING`, `RETRYABLE` oder `IN_PROGRESS → DISCARDED`: Der Auftrag ist überholt (SPEC-225 Nr. 3 b) (1) und (2)),
     ohne weiteren schreibenden Aufruf.
   - `RETRYABLE → RECONCILING`: Ein überholter Auftrag, dessen gesendeter schreibender Aufruf einen unbekannten Ausgang
     hat, liest nach dem Backoff nur den Istzustand (SPEC-225 Nr. 3 b) (3)).
   - `RECONCILING → DISCARDED`: Der Auftrag ist überholt, und das Lesen des Istzustands ist abgeschlossen, bei
     unbekanntem Ausgang mit dessen Klärung (SPEC-225 Nr. 3 b) (3)); es folgt kein erneutes `apply`.
   - `PENDING`, `RETRYABLE`, `RECONCILING` oder `QUARANTINED → DISCARDED`: Das Quellobjekt des Auftrags wird gelöscht
     (SPEC-125); der Auftrag wird ohne manuelle Entscheidung verworfen, und ein Auftrag in `IN_PROGRESS` wird beim
     nächsten Compare-and-Set verworfen, ohne weiteren schreibenden Aufruf.
   - `VERIFIED` und `DISCARDED` sind terminal. Stellt ein späterer Abgleich eine Abweichung vom Sollzustand fest
     (Drift), gilt die Drift-Policy `DRIFT_POLICY` (SPEC-182): Bei `RECONCILE_MANAGED` entsteht für ein verwaltetes
     Zielobjekt ein neuer Auftrag in `PENDING` mit neuer Command-ID, dessen Bearbeitung den Istzustand liest und bei
     abweichendem Istzustand über `RECONCILING` mit einem `apply` auf den Sollzustand zurückführt; die Drift wird als
     `DRIFT_DETECTED` auditiert (SPEC-123). Bei `REPORT_ONLY` bleibt es bei der Auditierung, es entsteht kein Auftrag.
     Ein Zielobjekt außerhalb der Abbildung wird nie verändert, nur als `DRIFT_REPORTED` gemeldet (SPEC-138 Nr. 6).

   **Fencing:** Die `leaseVersion` eines Auftrags steigt mit jeder Übernahme; Zustandsübergänge, Versuchszähler und
   Ergebnis werden nur per Compare-and-Set auf die `leaseVersion` des Workers geschrieben, und ein schreibender Aufruf
   des `apply` (bei Keycloak und anderen Zielen sind es mehrere) wird nur gesendet, solange die Lease noch mindestens
   `TARGET_CONNECT_TIMEOUT` plus `TARGET_REQUEST_TIMEOUT` (SPEC-162, SPEC-163) gilt; die Prüfung erfolgt vor jedem
   schreibenden Aufruf einschließlich des Verbindungsaufbaus und prüft auch, ob der Auftrag überholt ist; ein überholter
   Auftrag sendet keinen schreibenden Aufruf mehr (SPEC-225 Nr. 3 b)). Ein Worker, dessen Schreibversuch am
   Compare-and-Set scheitert (abgelaufene Lease, Pause, Netzpartition), verwirft sein Ergebnis und setzt keinen weiteren
   Zielaufruf ab; die Wirkung eines bereits gesendeten `apply` klärt der Worker, der die Lease danach übernimmt, über
   `RECONCILING`.

   **Wiederaufnahme aus unbekanntem Ausgang:** Jede Wiederaufnahme nach Timeout, Absturz, abgelaufener Lease oder aus
   der Quarantäne läuft über `RECONCILING`; ein `apply` folgt nur, wenn der gelesene Istzustand vom Sollzustand
   abweicht, und nie direkt aus dem unbekannten Ausgang.

   **Versuche:** Die Versuche sind von 1 bis `PROVISIONING_MAX_ATTEMPTS` (SPEC-165) nummeriert; ein Versuch ist ein
   Übergang nach `IN_PROGRESS`, in dem ein schreibender Aufruf abgesetzt wird.

   - a) Der Versuchszähler wird vor dem schreibenden Aufruf per Compare-and-Set auf die `leaseVersion` persistiert; ein
     Absturz nach dem Absenden zählt deshalb als Versuch. Läuft eine Lease in `IN_PROGRESS` ab, ohne dass ein
     schreibender Aufruf abgesetzt wurde, zählt das gegen `PROVISIONING_MAX_READ_RETRIES` (SPEC-210), sodass ein
     Auftrag, der den Worker wiederholt abstürzen lässt, in jedem Fall die Quarantäne erreicht.
   - b) Lesende Wiederholungen (Fehler vor dem ersten schreibenden Aufruf, nicht lesbarer Istzustand) zählen nicht als
     Versuch, sondern gegen `PROVISIONING_MAX_READ_RETRIES` (SPEC-210); das erneute Lesen bei verzögerter Sichtbarkeit
     (`RECONCILING → RECONCILING`) zählt weder als Versuch noch dagegen und ist durch das Sichtbarkeitsfenster
     `TARGET_VISIBILITY_WINDOW` begrenzt (SPEC-138 Nr. 5); ein erneutes `apply` nach Ablauf des Fensters zählt als
     Versuch.
   - c) Gelingt der letzte zulässige Versuch, endet der Auftrag `VERIFIED` ohne Quarantäne. Scheitert er temporär oder
     mit unbekanntem Ausgang, ist der Auftrag nach `QUARANTINED` mit `RETRIES_EXHAUSTED` zu überführen, bei abweichendem
     Istzustand mit `VERIFICATION_MISMATCH`.
   - d) Die Wartezeit zwischen Wiederholungen folgt `PROVISIONING_BACKOFF` (SPEC-166); ein `Retry-After` des Ziels wirkt
     nur nach der dortigen Formel, weil Zieldaten unvertrauenswürdig sind.

   **Manuelle Entscheidung:** Wiederaufnahme und Verwerfen sind Commands; die Policy entscheidet nach SPEC-126
   (Deny-by-default).

   - a) Ohne ausdrückliche Berechtigung wird die Entscheidung mit `ACCESS_DENIED` abgewiesen: Der Auftrag bleibt in
     `QUARANTINED`, der Versuchszähler unverändert, und der Versuch wird als `PROVISIONING_DECISION` mit `REJECTED`
     erfasst (SPEC-123).
   - b) Eine berechtigte Entscheidung wird als `PROVISIONING_DECISION` mit `RESUMED` bzw. `DISCARDED` erfasst.
   - c) Die Wiederaufnahme eines Auftrags mit `reasonCode` `PRIVILEGE_EXCEEDED` oder `SCOPE_VIOLATION` wird auch bei
     ausdrücklicher Berechtigung mit `PROVISIONING_RESUME_REJECTED` abgewiesen (der Auftrag bleibt `QUARANTINED`, die
     Ablehnung wird als `PROVISIONING_DECISION` mit `REJECTED` erfasst); zulässig sind das Verwerfen und ein neuer
     Auftrag mit zulässigem Inhalt. Ebenso abgewiesen wird die Wiederaufnahme eines überholten Auftrags (SPEC-225 Nr.
     3); zulässig ist dort nur das Verwerfen.
   - d) **Sammel-Wiederaufnahme:** Nach einem Ausfall des Ziels kann eine autorisierte, auditierte Entscheidung (Policy
     nach SPEC-126, Deny-by-default) alle Aufträge eines Ziels in `QUARANTINED` mit `reasonCode` `RETRIES_EXHAUSTED`
     gemeinsam wieder aufnehmen; sie erzeugt je Auftrag ein `PROVISIONING_DECISION` mit `RESUMED`, und die Aufträge
     verhalten sich wie bei einer Einzel-Wiederaufnahme (beide Zähler zurückgesetzt, `RECONCILING`, zuerst lesen). Ein
     überholter Auftrag (SPEC-225 Nr. 3) wird nicht aufgenommen; er bleibt `QUARANTINED`, und die Antwort nennt ihn mit
     `REJECTED`. Prüfung: `SEC-18`, `PROV-E2E-003` (SPEC-155) und `LC-E2E-014` (SPEC-234).

   **Begriffe des Lastenhefts:** Der dauerhafte Fehlerstatus ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)) ist
   der Zustand `QUARANTINED` mit `lastErrorCode = CONNECTOR_PERMANENT_FAILURE`, einem `reasonCode` der dauerhaften
   Fehler (SPEC-139) und dem Audit-Ergebnis `PERMANENT_FAILURE`; die Quarantäne im Sinn des Lastenhefts ist
   `QUARANTINED` mit `reasonCode` `RETRIES_EXHAUSTED`, `VERIFICATION_MISMATCH` oder `MATCH_AMBIGUOUS` (Audit-Ergebnis
   `QUARANTINED`). Beide werden nicht automatisch weiterverarbeitet; ein Auftrag trägt genau einen der beiden Begriffe,
   den der `reasonCode` bestimmt.

   Der Auftrag trägt persistiert Command-ID, Versuchszahl, Lease mit `leaseVersion`, Zielreferenz, die externe Kennung
   des Zielobjekts ohne Secrets (SPEC-138), versioniertes Mapping, `lastErrorCode`, `lastReasonCode` (SPEC-139) und den
   Nachweis des Zielzustands (SPEC-094). Attributwerte pseudonymisierter Attribute trägt er nur als Form; den Klartext
   löst die Provisioning-Komponente je Versuch im Speicher auf (SPEC-239 Nr. 2). Nichtatomare Remote-Wirkung wird durch
   Istzustandsprüfung und Reconciliation behandelt.
4. **Ausführungsgrenzen deklarativer Regeln:** Regeln führen keinen Kunden-Kotlin, kein SQL, keine Shell, keine
   Reflection und keinen Netzwerk-I/O aus; die Evaluierung läuft unter dem Budget aus SPEC-043.
5. **Connectoren:** Sie erhalten nur die notwendigen Rechte und Secrets, und eingehende Daten gelten als
   unvertrauenswürdig und werden validiert.
6. **Telemetrie und Audit:** Fachlicher Audit und OTLP-Telemetrie sind getrennt; Secrets und Token erscheinen weder in
   Logs noch in Traces noch in Decision Traces (SPEC-029).

### SPEC-121 — Geschlossene Mengen und Ergebnisstatus

1. **Positivlisten:** Die erlaubten Step-Typen (SPEC-005), Ausdrucksfunktionen und Regeloperatoren, die erlaubten
   Operationen eines Regelpakets (SPEC-038), die Status von Prozessinstanzen (SPEC-124), Recalculation-Aufträgen
   (SPEC-004) und Provisionierungsaufträgen (SPEC-119 Nr. 3) sowie die Ursachencodes eines dauerhaften Connector-Fehlers
   (SPEC-139) sind geschlossene Mengen. Die Elemente der Step-Typen, Ausdrucksfunktionen, Regeloperatoren und
   Paketoperationen führt SPEC-186, die der übrigen Mengen die jeweils genannte Stelle; jede nicht ausdrücklich
   zugelassene Variante gilt als nicht erlaubt.
2. **Ergebnisstatus:** Ein Gate-Resultat trägt genau einen Wert aus `PASS`, `FAIL`, `ERROR`, `BLOCKED`, `SKIPPED`,
   `UNKNOWN`. `NOT_IMPLEMENTED` bezeichnet ein Gate ohne ausführbare Implementierung und zählt wie `ERROR`. Nur `PASS`
   ist grün; alles andere blockiert einen Pflichtcheck (SPEC-054, SPEC-088). Die Berichte aus SPEC-055, SPEC-074 und
   SPEC-089 verwenden diese Menge, soweit ein Wert für ihr Gate anwendbar ist.
3. **Nicht ausgeliefertes Betriebsadapter-Artefakt:** Betriebsadapter-Artefakte ([Glossar](lastenheft.md#6-glossar))
   sind die Artefakte `blf-runtime-distributed`, `open-iam-runtime-distributed` und `open-iam-server` (SPEC-107,
   SPEC-110). Steht keines davon im Release-Manifest oder im BOM (SPEC-067), entfallen die Läufe gegen einen
   Betriebsadapter
   ([LH-FA-11](lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-betriebsadapter)), und der
   Bericht weist sie mit dem Merkmal `runtimeDelivery[distributed] = NOT_DELIVERED` aus (`runtimeDelivery` ist eine
   Abbildung `embedded`, `distributed` → Wert); `NOT_DELIVERED` ist nur zulässig, wenn kein Betriebsadapter-Artefakt im
   Release-Manifest oder BOM steht. Das Merkmal ist kein Gate-Status: Es ist weder `PASS` noch `SKIPPED`, ein solcher
   Lauf wird nicht stillschweigend ausgelassen, und er blockiert nicht, solange die Embedded-Läufe vollständig `PASS`
   sind. Steht ein Betriebsadapter-Artefakt im Release-Manifest oder im BOM, sind die Läufe gegen jedes solche Artefakt
   Pflichtchecks, und `NOT_DELIVERED` für ein enthaltenes Artefakt ist ein Befund (`FAIL`). `runtimeDelivery` ist ein
   Pflichtfeld der Berichte (SPEC-055, SPEC-089).
4. **Exit-Codes aller Gates:** `0` = bestanden (nur bei `PASS`), `1` = Befund (`FAIL`, `BLOCKED`, `SKIPPED`, `UNKNOWN`
   eines Pflichtchecks), `2` = Werkzeugfehler (`ERROR`, `NOT_IMPLEMENTED`, ungültiger Prüfaufbau, fehlender Runner oder
   Nachweis). Andere Exit-Codes sind Gate-Fehler. Einzelne Gates schärfen nur den Auslöser, nicht die Bedeutung der
   Codes.
5. **Nicht ausgeliefertes Ziel:** Einheit der Lieferung ist das Ziel; „Familie“ ist nur ein Gliederungsbegriff dieser
   Spezifikation.
   - a) Zielkennungen sind `keycloak`, `scim`, `ldap`, `aws-iam`, `aws-identity-center`, `kubernetes`, `vault`, `azure`,
     `google` und `jdbc:<Produkt>` (etwa `jdbc:postgresql`).
   - b) Welche Ziele ausgeliefert werden, benennt die Lieferumfang-Erklärung des Auftraggebers
     ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)); sie ist die Eingabe des Release-Nachweises (SPEC-067), und
     Release-Manifest und Artefakte werden aus ihr abgeleitet.
   - c) Ein Ziel kann nur benannt werden, wenn für es eine reproduzierbare Testumgebung nach SPEC-155 Nr. 3 besteht
     (SPEC-205, SPEC-221; Google und Active Directory bzw. ein anderes Verzeichnis als OpenLDAP brauchen den eigenen
     Nachweis ihrer Testumgebung im Bericht).
   - d) Das Release-Gate gleicht Erklärung und Release-Manifest beidseitig ab (SPEC-067): Ein benanntes Ziel ohne
     Connector-Artefakt bzw. ohne Eintrag in `deliveredTargets` und ein Connector-Artefakt für ein nicht benanntes Ziel
     sind je ein Befund (`FAIL`); eine fehlende Erklärung ist `ERROR`.
   - e) Der Bericht führt `connectorDelivery` als Abbildung Zielkennung → `DELIVERED` | `NOT_DELIVERED` über alle Ziele;
     `NOT_DELIVERED` ist nur zulässig, wenn das Artefakt des Ziels nicht im Release-Manifest oder BOM steht
     ([LH-QA-24](lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) für Keycloak,
     [LH-QA-27](lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e) bis
     [LH-QA-30](lastenheft.md#lh-qa-30--reproduzierbare-datenbank-integrations-e2e) für die weiteren Ziele).
   - f) Für ein Ziel mit `NOT_DELIVERED` entfallen seine Integrations-E2E (SPEC-117, SPEC-151 bis SPEC-154), und es
     werden keine Resultate erwartet; die Abbildung ist sein Nachweis. Das Merkmal ist kein Gate-Status: Es ist weder
     `PASS` noch `SKIPPED`, ein solcher Lauf wird nicht stillschweigend ausgelassen, und er blockiert nicht.
   - g) Für ein Ziel mit `DELIVERED` sind seine E2E für die Embedded Runtime und für jedes ausgelieferte
     Betriebsadapter-Artefakt Pflichtchecks; ein fehlendes, doppeltes oder nicht zugeordnetes Resultat blockiert
     (SPEC-089), und `NOT_DELIVERED` für ein im Release-Manifest enthaltenes Ziel ist ein Befund (`FAIL`). Das gilt für
     den Keycloak-Connector ebenso wie für die Ziele aus SPEC-142 bis SPEC-149.

### SPEC-122 — Logische Komponenten

Die Komponenten Metadata (Typregistratur und Snapshot-Ableitung), Object, Calculation, Process, Provisioning und Policy
sind **logische** Komponenten; Provisioning gehört zum IAM-Modul `open-iam-provisioning` (SPEC-110), die übrigen zum
BLF; der Lebenszyklus der Identität gehört zum IAM-Modul `open-iam-identity` (SPEC-224); die Pseudonymisierung
(SPEC-235) ist eine Fähigkeit des BLF, die die Object-Komponente in der Transaktion der Mutation aufruft.

- a) Embedded betreibt sie im selben Prozess; die Aufteilung auf Services ist in der Distributed Runtime Sache des
  Betriebs, mit der Grenze, dass alle Dienste einer Installation dieselbe transaktionale Datenbank für Objekt-,
  Auftrags-, Outbox- und Audit-Speicher nutzen: Eine Aufteilung löst den Audit-Append nie aus der Transaktion der
  Mutation, des Auftrags oder der Entscheidung, die ihn erzeugt (SPEC-123, SPEC-222 Nr. 1, SPEC-187 Nr. 2).
- b) Fachliche Autorisierung ist Aufgabe der Policy-Ports (SPEC-092).
- c) Welche Provisionierungsziele ein Release ausliefert, folgt der Regel der Anforderung
  ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-optionales-provisionierungsziel)); Zielsysteme sind
  Connector-spezifisch; der gemeinsame Vertrag und die Zielfamilien stehen in SPEC-137.

Die Schema-App (SPEC-269) ist keine logische Komponente der Anwendung, sondern ein eigenes Programm des Betreibers mit
eigener Rolle in der Datenbank. Sie nutzt die Metadata-Komponente (Typregistratur und Snapshot-Ableitung) und den
Persistenzadapter als Bibliotheken; das Nachladen in der Anwendung ist Teil der Metadata-Komponente (SPEC-270).

## 13. Provisionierungsziele: Connector-Vertrag und Zielfamilien

Technische Ausführung von [LH-FA-28](lastenheft.md#lh-fa-28--scim-20-als-optionales-provisionierungsziel) (SCIM),
[LH-FA-29](lastenheft.md#lh-fa-29--ldap-als-optionales-provisionierungsziel) (LDAP),
[LH-FA-30](lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-optionale-provisionierungsziele) (Cloud- und
Infrastruktur-Ziele) und
[LH-FA-31](lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-optionales-provisionierungsziel) (JDBC) auf dem Port aus
SPEC-093 und der Zustandsmaschine aus SPEC-119 Nr. 3; Keycloak
([LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-optionales-provisionierungsziel)) bleibt in §10 festgelegt. Die
Zielfamilien sind optionale Provisionierungsziele und kein Pflichtziel
([LH-RB-08](lastenheft.md#lh-rb-08--scim-20-standard) bis
[LH-RB-11](lastenheft.md#lh-rb-11--jdbc-als-zugriffsschnittstelle-der-datenbank-ziele)). Welche Connectoren ein Release
ausliefert, folgt der Regel in [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) und SPEC-121 Nr. 5; Zielprodukte,
Versionen, Authentisierungsverfahren zum Ziel und Testumgebungen führt der jeweilige Abschnitt der Zielfamilie.

### SPEC-137 — Gemeinsamer Connector-Vertrag
1. **Rolle:** Ein Connector einer Zielfamilie ist ein Driven Adapter, der den Port `ProvisioningTarget` (SPEC-093) für
   genau eine Zielfamilie implementiert. Das System ist ausschließlich Client des Ziels; es stellt keinen Endpunkt des
   Zielprotokolls bereit.
2. **Zustandsmaschine:** SPEC-119 Nr. 3 gilt unverändert für alle Zielfamilien. Eine Zielfamilie legt nur fest, welche
   Antwort des Ziels in welche Fehlerklasse fällt (SPEC-139).
3. **Ablauf:** Mutation, Audit, Auftrag und Outbox werden lokal atomar gespeichert; Zielaufrufe erfolgen erst danach
   (SPEC-094). Eine globale Transaktion mit dem Ziel gibt es nicht.
4. **Abbildung:** Die Abbildung fachlicher Entitlements auf Zielobjekte ist versioniert, validiert und außerhalb der
   Connector-Implementierung gepflegt; ihre Änderung ist auditiert (`MAPPING_CHANGE`, SPEC-123). Sie ist deklarative
   Konfiguration, kein Kundencode, und enthält keine Entscheidungslogik (`ARCH-NEG-07`, SPEC-082).
5. **Least Privilege:** Je Ziel gibt es eine eigene technische Identität mit nur den Rechten, die die Abbildung braucht
   (SPEC-095, SPEC-119 Nr. 5).
6. **Port-Contract:** Jeder Connector besteht die Port-Contract-Fixtures (SPEC-078) einschließlich der Fehlerfälle aus
   SPEC-139 und der familienübergreifenden Pflichtfälle `PROV-E2E-001` bis `PROV-E2E-011` (SPEC-155).
7. **Abgrenzung zu Keycloak:** Der Keycloak-Connector erfüllt diesen Vertrag; seine Fehlerklassen stehen in SPEC-135.
8. **Rechtegrenze:** Für alle Zielfamilien einschließlich Keycloak wird eine Rolle, Gruppe, Policy oder ein Privileg nur
   zugeordnet, wenn die versionierte Abbildung sie in der Positivliste der zuordenbaren Zielobjekte nennt; das Subjekt
   einer Zuordnung ist nie die technische Identität des Connectors. Ein Verstoß endet vor dem Aufruf dauerhaft mit
   `PRIVILEGE_EXCEEDED` (SPEC-139); die Wiederaufnahme eines solchen Auftrags ist ausgeschlossen (SPEC-119 Nr. 3). Die
   Rechtegrenze ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)) umfasst zwei weitere Verstöße, die ebenfalls vor
   dem Aufruf enden: ein Auftrag außerhalb des Geltungsbereichs und ein Auftrag, der ein nicht verwaltetes Zielobjekt
   ändern, deaktivieren oder löschen würde (SPEC-138 Nr. 8), enden mit `SCOPE_VIOLATION`; auch ihre Wiederaufnahme ist
   ausgeschlossen. Maßgeblich ist die im Auftrag versionierte Abbildung; eine spätere Abbildung wirkt nur über einen
   neuen Auftrag.
9. **Rechte im Ziel:** Zusätzlich zur Positivliste der Software begrenzt der Betreiber die Rechte der technischen
   Identität im Ziel auf den Gegenstand der Abbildung (Pflichtkonfiguration „Rechte im Ziel begrenzen“, SPEC-212); die
   Betreiberanleitung nennt sie je ausgeliefertem Ziel.
10. **Gegenstand je Ziel:** Der Gegenstand legt fest, welche Operationen ein Connector je Ziel aufruft; die Mengen sind
    geschlossen (SPEC-121 Nr. 1), und eine Operation außerhalb davon ruft er nie auf. Der Sollzustand eines Zielobjekts
    mit Lebenszyklus ist `ACTIVE`, `DISABLED` oder `DELETED`; Löschen setzt `DELETED` ausdrücklich im Sollzustand und
    `allowDelete = true` in der Abbildung voraus, das Verlassen erzeugt `DISABLED`, wo das Ziel es kennt, sonst den
    Entzug der Zuordnungen. Eine verlangte Operation außerhalb des Gegenstands oder ohne Zulassung der Abbildung endet
    vor dem Aufruf dauerhaft mit `MAPPING_VIOLATION` (SPEC-139). Die Sollzustände `DISABLED` und `DELETED` entstehen aus
    dem Lebenszyklus der Identität (SPEC-225); der Connector erhält nur den Sollzustand, nie Zustand oder Grund des
    Lebenszyklus.

| Ziel | Objekte und Operationen | Aktivieren und Deaktivieren |
|---|---|---|
| Keycloak | Benutzer: anlegen, Stammdaten ändern, löschen; Realm- und Client-Rollen und Gruppen: zuordnen, entziehen (SPEC-220) | über `enabled` |
| SCIM | `User` und `Group`: anlegen, ändern (bei `Group` einschließlich `members`: zuordnen, entziehen), löschen (SPEC-142) | bei `User` über `active` |
| LDAP | Benutzer- und Gruppeneinträge: anlegen, ändern (Mitglieder zuordnen, entziehen), löschen (SPEC-144) | nur über die in der Abbildung benannte Konvention (`disableConvention { attribute, enabledValue, disabledValue }`); ohne sie ist das Verlassen der Entzug der Zuordnungen |
| JDBC `APPLICATION_TABLES` | Zeilen der abgebildeten Tabellen: einfügen, ändern, löschen; Rollenzuordnungszeilen: einfügen, löschen (SPEC-148) | über die in der Abbildung benannte Statusspalte (`statusColumn`), wo die Abbildung eine benennt |
| JDBC `ACCOUNTS_AND_ROLES` (nur PostgreSQL) | Datenbankkonten: anlegen, ändern, löschen; Rollenmitgliedschaften: zuordnen, entziehen (SPEC-148) | Sperren und Freigeben der Anmeldung (`NOLOGIN`, `LOGIN`) |
| Cloud- und Infrastruktur-Ziele | Zuordnung: zuordnen, entziehen; Identitäten (Benutzer, Gruppen, Entities) anlegen und ändern, nur wo das Ziel sie zum Gegenstand hat (AWS IAM, AWS IAM Identity Center, Google, Vault; SPEC-146) | nicht Gegenstand; das Verlassen ist der Entzug der Zuordnungen, und Löschen von Identitäten ist nicht Gegenstand |

### SPEC-138 — Externe Kennung, Abgleichsmerkmal, Vorab-Abgleich und Verifikation
1. **Externe Kennung:** Der Auftrag speichert je Zielobjekt die Kennung, über die das Ziel es adressiert, ohne Secrets:
   bei SCIM die `id` der Ressource, bei LDAP den Distinguished Name, bei Keycloak die `id` des Benutzers, bei Cloud- und
   Infrastruktur-Zielen die vom Ziel vergebene Kennung der Zuordnung bzw. des Zielobjekts, bei JDBC die Schlüsselwerte
   des Zielobjekts.
2. **Abgleichsmerkmal:** Das Abgleichsmerkmal ist das in der Abbildung benannte, stabile Attribut, über das der
   Connector ein vorhandenes Zielobjekt wiedererkennt. Stabil heißt: Es ändert sich nicht durch Umbenennen oder
   Verschieben; bei LDAP ist deshalb nicht der Distinguished Name das Abgleichsmerkmal. Die Wahl des Attributs je Ziel
   ist Teil der Abbildung (Keycloak: SPEC-220 Nr. 3; SCIM: SPEC-142 Nr. 3; LDAP: SPEC-144 Nr. 3; JDBC: SPEC-148 Nr. 1).
3. **Vorab-Abgleich:** Vor jeder anlegenden Operation sucht der Connector das Zielobjekt über das Abgleichsmerkmal. Ein
   gefundenes Objekt wird wiederverwendet; geschrieben wird nur die Differenz zum Sollzustand. Auch wenn das Ziel keine
   Idempotenz anbietet, entsteht so keine doppelte fachliche Wirkung
   ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)). Ein mehrdeutiger Treffer führt ohne Schreiben in Quarantäne
   mit `MATCH_AMBIGUOUS` (SPEC-139); er ist kein dauerhafter Fehler.
4. **Verifikation durch Lesen:** Nach `apply` liest der Connector den Zielzustand (`readState`) und vergleicht ihn nach
   Nr. 7 mit dem Sollzustand der Abbildung; nur bei Übereinstimmung ist der Auftrag `VERIFIED`. Ein Protokollerfolg
   allein (HTTP-2xx, LDAP-`success`, SQL-Commit) ist kein Nachweis (SPEC-094). Eine Abweichung führt nach `RECONCILING`
   (SPEC-119 Nr. 3) und bei erschöpften Versuchen nach `QUARANTINED` mit `VERIFICATION_MISMATCH`.
5. **Verzögerte Sichtbarkeit:** Deklariert eine Zielfamilie, dass Änderungen nur verzögert sichtbar werden (Cloud- und
   Infrastruktur-Ziele, SPEC-146; die übrigen Familien deklarieren es nicht), beginnt das Sichtbarkeitsfenster
   `TARGET_VISIBILITY_WINDOW` (SPEC-161) mit der Antwort des schreibenden Aufrufs (bei unbekanntem Ausgang mit dem Ende
   des Aufrufs durch Timeout oder Verbindungsabbruch). Innerhalb des Fensters wird der Istzustand mit Backoff erneut
   gelesen, bevor ein erneutes `apply` erfolgt (SPEC-119 Nr. 3, `RECONCILING → RECONCILING`); dieses Lesen zählt nicht
   als Versuch. Nach Ablauf des Fensters wird der Istzustand erneut gelesen: Entspricht er dem Sollzustand, ist der
   Auftrag `VERIFIED`; weicht er weiter ab, folgt ein erneutes `apply` mit derselben Command-ID
   (`RECONCILING → IN_PROGRESS`), das als Versuch zählt und ein neues Fenster eröffnet. Erst wenn die Versuche erschöpft
   sind (`PROVISIONING_MAX_ATTEMPTS`, SPEC-165) und der Istzustand nach dem letzten Fenster weiter abweicht, folgt
   `QUARANTINED` mit `VERIFICATION_MISMATCH`.
6. **Geltungsbereich:** Der Connector ändert nur Zielobjekte, die der Auftrag adressiert; Zielobjekte außerhalb der
   Abbildung bleiben unberührt und werden nach der Drift-Policy (SPEC-182) nur gemeldet (`DRIFT_REPORTED`, SPEC-123),
   nie angelegt, verändert, deaktiviert oder gelöscht. Der Entzug einer Zuordnung und, soweit das Ziel es zum Gegenstand
   hat, die Deaktivierung oder Löschung eines verwalteten Zielobjekts sind Operationen des Auftrags; sie werden wie jede
   Änderung durch Lesen verifiziert ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)).
7. **Vergleichsregeln:** Verglichen werden nur die Attribute der Abbildung. Die Reihenfolge mehrwertiger Attribute, die
   Schreibweise von Attributnamen und, soweit der Standard der Familie es vorsieht, die Groß-/Kleinschreibung von Werten
   (SCIM `caseExact`, Matching-Rule des LDAP-Attributs) sind nicht relevant. Vom Ziel ergänzte Attribute (etwa `id`,
   `meta`, `entryUUID`, Zeitstempel, generierte Schlüssel) gehen nicht in den Vergleich ein. Attribute außerhalb der
   Abbildung werden weder verglichen noch geändert, und ihre Abweichung ist keine Abweichung vom Sollzustand. Ein
   Attribut der Abbildung, das das Ziel verwirft oder verändert, ist eine Abweichung.
8. **Verwaltet und Erstübernahme:** Ein Zielobjekt ist verwaltet, wenn der Auftrag seine externe Kennung (Nr. 1) führt
   und es entweder vom Connector angelegt wurde (verwaltet ab der Anlage) oder nach der Erstübernahme bestätigt ist;
   eine Zuordnung ist verwaltet, wenn ihr Objekt verwaltet ist und das zugeordnete Zielobjekt in der Positivliste der
   Abbildung steht. Erstübernahme ist die erstmalige Zuordnung eines vorhandenen, nicht vom Connector angelegten
   Zielobjekts über das Abgleichsmerkmal (Nr. 3): Das Objekt wird wiederverwendet, geschrieben wird nur die Differenz
   der Attribute der Abbildung, und es gilt erst als bestätigt, wenn der Auftrag durch Lesen nach Nr. 4 und Nr. 7
   `VERIFIED` ist. Ein Auftrag, der ein nicht verwaltetes Zielobjekt (auch ein noch nicht bestätigtes) deaktivieren oder
   löschen oder ein nicht verwaltetes Zielobjekt außerhalb der Erstübernahme ändern würde, endet vor dem Aufruf
   dauerhaft mit `SCOPE_VIOLATION` (SPEC-139); die Reconciliation meldet nicht verwaltete Zielobjekte nur
   (`DRIFT_REPORTED`, Nr. 6).

### SPEC-139 — Fehlerklassen und Ursachencodes der Connectoren
Jede Antwort des Ziels fällt in genau eine Klasse; die Familien (SPEC-143, SPEC-145, SPEC-147, SPEC-149) und Keycloak
(SPEC-135) legen die Zuordnung fest. Eine nicht klassifizierbare Antwort gilt als dauerhaft (`OPERATION_REJECTED`),
damit keine unbegrenzte Wiederholung entsteht.

| Klasse | Fehlercode (SPEC-120) | Zustand (SPEC-119 Nr. 3) |
|---|---|---|
| Temporär, ohne Zielwirkung | `CONNECTOR_RETRYABLE` | `RETRYABLE` |
| Temporär, Ausgang unbekannt (schreibender Aufruf) | `CONNECTOR_RETRYABLE` | `RECONCILING` |
| Ziel meldet, der Zustand sei bereits erreicht | kein Fehler | Istzustand lesen und nach SPEC-138 Nr. 7 mit dem Sollzustand vergleichen; Übereinstimmung: `VERIFIED`, sonst `RECONCILING` |
| Dauerhaft | `CONNECTOR_PERMANENT_FAILURE` | `QUARANTINED` (Audit-Ergebnis `PERMANENT_FAILURE`) |
| Nicht aufklärbar: mehrere Zielobjekte zum Abgleichsmerkmal, Eindeutigkeitsverletzung, erschöpfte Versuche oder abweichender Zielzustand nach erschöpften Versuchen | kein Fehlercode des Ziels (`lastErrorCode` nur bei `RETRIES_EXHAUSTED` der des letzten Versuchs) | `QUARANTINED` (Audit-Ergebnis `QUARANTINED`) |

Die Klasse „Ausgang unbekannt“ gilt nur für schreibende Aufrufe; ein Timeout, 5xx oder Verbindungsabbruch bei einem
lesenden Aufruf oder vor dem ersten schreibenden Aufruf ist „Temporär, ohne Zielwirkung“. Eine Eindeutigkeitsverletzung
gilt nur dann als „Zustand bereits erreicht“, wenn das Zielobjekt über das Abgleichsmerkmal gefunden wird und der
Vergleich mit dem Sollzustand Übereinstimmung zeigt; betrifft sie ein anderes Attribut als das Abgleichsmerkmal oder ein
anderes Zielobjekt, führt das in Quarantäne mit `MATCH_AMBIGUOUS`.

Jeder Übergang nach `QUARANTINED` trägt einen Ursachencode `reasonCode` aus der geschlossenen Menge (SPEC-121 Nr. 1);
der Auftrag persistiert ihn als `lastReasonCode` neben `lastErrorCode`. Das Audit-Ergebnis folgt allein dem
`reasonCode`: `PERMANENT_FAILURE` für `CREDENTIALS_INVALID`, `INSUFFICIENT_RIGHTS`, `OPERATION_REJECTED`,
`OPERATION_UNSUPPORTED`, `TARGET_DEFINITION_MISSING`, `PRIVILEGE_EXCEEDED`, `TRANSPORT_NOT_SECURED`, `MAPPING_VIOLATION`
und `SCOPE_VIOLATION` (dauerhafter Fehlerstatus), `QUARANTINED` für `MATCH_AMBIGUOUS`, `VERIFICATION_MISMATCH` und
`RETRIES_EXHAUSTED` (Quarantäne). `lastErrorCode` ist bei jedem dauerhaften Fehlerstatus `CONNECTOR_PERMANENT_FAILURE`,
auch bei Verstößen, die vor dem Aufruf erkannt werden (`PRIVILEGE_EXCEEDED`, `SCOPE_VIOLATION`, `MAPPING_VIOLATION`);
bei `RETRIES_EXHAUSTED` ist es der des letzten Versuchs, bei `VERIFICATION_MISMATCH` und `MATCH_AMBIGUOUS` ungesetzt:

| `reasonCode` | Bedeutung |
|---|---|
| `CREDENTIALS_INVALID` | Zugangsdaten ungültig oder abgelaufen, auch nach der einmaligen Erneuerung, soweit das Verfahren eine zulässt (Verfahren je Familie: SPEC-141 Nr. 4) |
| `INSUFFICIENT_RIGHTS` | Das Ziel verweigert die Operation wegen fehlender Rechte der technischen Identität |
| `OPERATION_REJECTED` | Das Ziel lehnt die Operation oder den Wert ab (Validierungs-, Schema-, Integritätsverstoß) |
| `OPERATION_UNSUPPORTED` | Das Ziel unterstützt die Operation oder eine nötige Fähigkeit nicht |
| `TARGET_DEFINITION_MISSING` | Eine vorausgesetzte Definition im Ziel (Rolle, Policy, Tabelle, Spalte, Eltern-Eintrag) fehlt |
| `PRIVILEGE_EXCEEDED` | Die Zuordnung einer Rolle, Gruppe, Policy oder eines Privilegs liegt außerhalb der Positivliste der zuordenbaren Zielobjekte der Abbildung oder übersteigt die Rechte des Connectors; das Subjekt ist die technische Identität des Connectors (SPEC-137 Nr. 8); Wiederaufnahme ausgeschlossen |
| `TRANSPORT_NOT_SECURED` | Eine Verbindung mit erzwungener Transportabsicherung ist nicht herstellbar |
| `MAPPING_VIOLATION` | Anm. 1 |
| `SCOPE_VIOLATION` | Der Auftrag liegt außerhalb des konfigurierten Geltungsbereichs, würde ein nicht verwaltetes Zielobjekt ändern, deaktivieren oder löschen (SPEC-138 Nr. 8), verweist auf einen nicht zugelassenen Server oder eine Weiterleitung führt auf einen anderen Server (SPEC-141 Nr. 5); Wiederaufnahme ausgeschlossen |
| `MATCH_AMBIGUOUS` | Das Abgleichsmerkmal liefert mehr als ein Zielobjekt, oder eine Eindeutigkeitsverletzung betrifft ein anderes Attribut oder Zielobjekt als das über das Abgleichsmerkmal gefundene; Quarantäne, kein dauerhafter Fehler, `lastErrorCode` ungesetzt |
| `VERIFICATION_MISMATCH` | Der gelesene Zielzustand weicht nach erschöpften Versuchen oder Ablauf des Sichtbarkeitsfensters vom Sollzustand ab; es liegt kein Fehler des Ziels vor, `lastErrorCode` bleibt ungesetzt |
| `RETRIES_EXHAUSTED` | Die Versuche (`PROVISIONING_MAX_ATTEMPTS`, SPEC-165) sind erschöpft, ohne dass ein dauerhafter Fehler oder eine Abweichung des Istzustands vorliegt; `lastErrorCode` ist der des letzten Versuchs |

Anm. 1: Ein Bezeichner oder Wert verletzt Format oder Bezeichner-Positivliste der Abbildung (Tabelle, Spalte,
Attributname, Konto-, Gruppen- oder Rollenname als Bezeichner, Realm-Zuordnung), oder die verlangte Operation ist nicht
Gegenstand des Ziels bzw. von der Abbildung nicht zugelassen (Löschen ohne `allowDelete`, Deaktivieren ohne Konvention,
SPEC-137 Nr. 10), oder die Rückführung eines pseudonymisierten Attributs ist für den Auftrag nicht zugelassen (Attribut
nicht in der Abbildung benannt, nicht rückführbar oder von der Policy verweigert, SPEC-239 Nr. 2); trifft ein Verstoß
auch die Zuordnung eines Privilegs, gilt `PRIVILEGE_EXCEEDED`

Für Keycloak gilt dieselbe Menge; die Zuordnung der Antworten steht in SPEC-135.

### SPEC-140 — Paginierung des Zielbestands
Der Connector liest die vollständige Menge, auf die sich eine Entscheidung stützt, nicht nur die erste Seite: Beim
Vorab-Abgleich und bei der Verifikation ist das die vollständige Treffermenge der gezielten Suche über das
Abgleichsmerkmal bzw. die externe Kennung (bei Gruppenmitgliedschaften die vollständige Mitgliederliste); bei der
Reconciliation mit Drift-Prüfung ist es der gesamte Zielbestand im konfigurierten Geltungsbereich.

- a) Das Vollinventar wird nur für die Reconciliation gelesen, nicht für den Vorab-Abgleich.
- b) Die Seitengröße ist `TARGET_READ_PAGE_SIZE` (SPEC-160) und konfigurierbar. Das Ende stellt der Connector nach dem
  Verfahren der Familie fest (SPEC-142, SPEC-144, SPEC-146, SPEC-148).
- c) Scheitert das Lesen einer Seite, ist das gesamte Lesen gescheitert und wird nach SPEC-139 klassifiziert; eine
  Teilmenge gilt nie als Istzustand. Ein Zielobjekt gilt nur nach vollständigem Lesen der Treffermenge als nicht
  vorhanden, und aus einer Teilmenge folgen weder `VERIFIED` noch eine Anlage.
- d) Wird ein Zielobjekt im Vollinventar nicht gefunden, wird es vor einer Anlage zusätzlich gezielt gelesen (SPEC-138
  Nr. 3), damit eine zwischen zwei Seiten verschobene Ressource nicht doppelt angelegt wird.

### SPEC-141 — Zugangsdaten, Transportabsicherung und Redaction
1. **Zugangsdaten:** Das Framework bezieht sie über den Port `SecretProvider` (SPEC-095 f)); sie erscheinen weder im
   Auftrag, in der Abbildung, in einem Audit-Ereignis (SPEC-123), im Log (SPEC-128), in Trace oder Metrik (SPEC-016,
   SPEC-131), in einer Fehlerantwort noch in einem Bericht (SPEC-052).
2. **Fehlertexte des Ziels:** Auftrag und Fehlerantwort tragen Fehlercode, Klasse und `reasonCode`. Ein Meldungstext des
   Ziels gelangt nicht ungefiltert in Auftrag, Log, Audit oder Bericht; bekannte Zugangsdaten und Attributwerte der
   Zielobjekte (Personenbezug) werden vorher aus jedem Text entfernt.
3. **Transportabsicherung:** Für jeden Connector einschließlich Keycloak baut der Connector keine Verbindung ohne
   Transportabsicherung auf und sendet Zugangsdaten erst über die etablierte Absicherung
   ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)).
   - a) Für die HTTP-basierten Familien gilt TLS wie in SPEC-184; für LDAP
     ([LH-FA-29](lastenheft.md#lh-fa-29--ldap-als-optionales-provisionierungsziel)) und JDBC
     ([LH-FA-31](lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-optionales-provisionierungsziel)) gilt die
     Absicherung des jeweiligen Protokolls.
   - b) Ist die Absicherung nicht herstellbar oder nicht erzwingbar, gibt es keinen Rückfall auf eine unverschlüsselte
     Verbindung: `CONNECTOR_PERMANENT_FAILURE` mit `TRANSPORT_NOT_SECURED`. Die Zertifikatsprüfung (Zertifikatskette und
     Servernamen) ist Teil der Absicherung und nicht abschaltbar; die Rückrufprüfung ist eine einstellbare Abweichung
     (SPEC-293, SPEC-267 Nr. 11).
   - c) Das Verfahren je Familie: HTTP-basierte Familien (Keycloak, SCIM, Cloud- und Infrastruktur-Ziele) verwenden TLS
     mit mindestens `TRANSPORT_TLS_MIN_VERSION` (SPEC-184), bevorzugt TLS 1.3; LDAP verwendet LDAPS oder StartTLS
     (SPEC-144 Nr. 7); JDBC verwendet die TLS-Absicherung des Treibers mit Zertifikatsprüfung (SPEC-148 Nr. 6).
   - d) Unterstützt das Ziel gegenseitige Authentisierung (mTLS), wird sie verwendet; das Client-Zertifikat bezieht das
     Framework über den Port `SecretProvider` (Nr. 1).
4. **Authentisierung am Ziel:** Das Verfahren je Familie: Keycloak verwendet Client Credentials des Service-Accounts
   (SPEC-095); SCIM ein Bearer-Token oder OAuth2 Client Credentials (SPEC-142 Nr. 5); LDAP einen Bind mit Servicekonto
   über LDAPS oder StartTLS (SPEC-144 Nr. 7); Cloud- und Infrastruktur-Ziele Workload-Identität bzw. OIDC-Föderation,
   nie einen langlebigen statischen Schlüssel (SPEC-146 Nr. 7); JDBC eine technische Datenbankrolle mit Zugangsdaten aus
   der Secret-Verwaltung (SPEC-148 Nr. 8). Die Erneuerung abgelaufener Zugangsdaten wird höchstens einmal je
   Auftragsversuch versucht.
5. **Weiterleitungen:** Eine HTTP-Weiterleitung (3xx) wird nur innerhalb des konfigurierten Zielservers verfolgt und nie
   auf eine Verbindung mit niedrigerer Transportsicherheit; Zugangsdaten gehen nie an einen anderen Server. Eine
   Weiterleitung auf einen anderen Server endet vor dem Folgen dauerhaft mit `SCOPE_VIOLATION`, eine auf niedrigere
   Transportsicherheit mit `TRANSPORT_NOT_SECURED`. Für LDAP-Referrals gilt SPEC-144 Nr. 6.

### SPEC-142 — SCIM: Operationen, Abgleich und Paginierung
Gilt für SCIM 2.0 ([LH-RB-08](lastenheft.md#lh-rb-08--scim-20-standard): RFC 7642, RFC 7643, RFC 7644). Ressourcentypen
sind `User` und `Group`; weitere Typen und Schemaerweiterungen gibt es nicht.
1. **Operationen:** Anlegen (POST), Lesen und Suchen (GET mit `filter`), Ersetzen (PUT), Ändern (PATCH) und Löschen
   (DELETE). Aktivieren und Deaktivieren eines `User` ist eine Änderung des Attributs `active`; Löschen setzt
   `allowDelete` der Abbildung voraus (SPEC-137 Nr. 10). Bulk-Operationen werden nicht verwendet.
2. **Fähigkeiten:** Der Connector liest die Service-Provider-Konfiguration des Ziels (RFC 7644) und ruft nur Operationen
   auf, die das Ziel meldet; fehlt eine nötige Fähigkeit, endet der Auftrag ohne Zielaufruf dauerhaft mit
   `OPERATION_UNSUPPORTED`. Eine Gruppenmitgliedschaft ändert das Attribut `members` der Gruppe: per PATCH, wenn das
   Ziel PATCH meldet, sonst durch Ersetzen der zuvor vollständig gelesenen Mitgliederliste, die mit der Änderung
   zurückgeschrieben wird, sodass Mitglieder außerhalb der Abbildung erhalten bleiben (SPEC-138 Nr. 6); meldet das Ziel
   ETags, wird `If-Match` verwendet.
3. **Abgleich und Maskierung:** Das Abgleichsmerkmal ist ein in der Abbildung benanntes Attribut (`externalId`;
   speichert das Ziel `externalId` nicht, `userName`). Der Vorab-Abgleich sucht über `filter`. Jeder Wert, der in einen
   Filter eingeht, auch in einen PATCH-Pfadfilter, wird als JSON-String-Literal kodiert, Anführungszeichen und
   Rückwärtsschrägstrich sind maskiert. Jeder Wert, der in einen URL-Pfad eingeht, insbesondere die `id` einer
   Ressource, wird prozentkodiert (RFC 3986) und enthält nach der Dekodierung keinen Pfadtrenner. Die externe Kennung
   ist die `id` des Ziels (SPEC-138 Nr. 1).
4. **Paginierung:** Gelesen wird mit `startIndex` (ab 1) und `count`; weiter geht es mit `startIndex` = bisher gelesene
   Ressourcen + 1, bis `totalResults` erreicht ist. Liefert das Ziel vor Erreichen von `totalResults` eine leere Seite,
   gilt das Lesen als gescheitert (SPEC-140).
5. Die Authentisierung am Ziel ist ein Bearer-Token oder OAuth2 Client Credentials. Die Referenz-Testinstanz der
   Integrations-E2E ist scim2-server als Container, dessen Image per Digest gepinnt ist (SPEC-221 Nr. 1, SPEC-155
   Nr. 3); Version und Digest legt die Harness-Konfiguration fest. Ein Ersatzprodukt ist ein quelloffener SCIM-Server
   als Container mit Digest und erfüllt die Kriterien: Lizenz nach SPEC-196, SCIM 2.0 mit `filter`, PATCH und
   Service-Provider-Konfiguration, Sicherheitskorrekturen des Herstellers, und es besteht den Konformitätslauf (SPEC-221
   Nr. 2 und Nr. 3); Produkt, Version und Digest stehen im Bericht (`targetVersion`, `targetImageDigest`); weitere
   Zielsysteme werden nach der Regel in [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) unterstützt und brauchen
   eigene E2E-Läufe mit eigenem Digest.

### SPEC-143 — SCIM: Fehlerklassen
| Antwort | Klasse (SPEC-139) | Verhalten |
|---|---|---|
| 429 | Temporär, ohne Zielwirkung | `RETRYABLE`; Wartezeit nach SPEC-166 (mit `Retry-After` min(max(Backoff, r), Höchstwartezeit), sonst Backoff) |
| 408, 412 | Temporär, ohne Zielwirkung | `RETRYABLE`; vor dem Wiederholen wird der Istzustand neu gelesen (bei 412 ist das ETag veraltet) |
| Timeout, 5xx, Verbindungsabbruch bei einem schreibenden Aufruf | Temporär, Ausgang unbekannt | `RECONCILING` |
| Timeout, 5xx, Verbindungsabbruch bei einem lesenden Aufruf | Temporär, ohne Zielwirkung | `RETRYABLE` |
| 409 mit `scimType` `uniqueness` | Zustand bereits erreicht, soweit das Zielobjekt über das Abgleichsmerkmal gefunden wird | Lesen und Wiederverwenden; entspricht der Istzustand dem Sollzustand, `VERIFIED`; betrifft die Verletzung ein anderes Attribut oder Zielobjekt: Quarantäne mit `MATCH_AMBIGUOUS` |
| 401 | Einmalige Erneuerung der Zugangsdaten, soweit das Verfahren sie zulässt | Erneut 401: dauerhaft, `CREDENTIALS_INVALID` |
| 403 | Dauerhaft | `INSUFFICIENT_RIGHTS` |
| 404 auf eine bekannte externe Kennung | Zustand lesen | Fehlt das Objekt auch über das Abgleichsmerkmal, gilt es als nicht vorhanden, und der Auftrag fährt mit dem Vorab-Abgleich fort (SPEC-138 Nr. 3) |
| 400 einschließlich `scimType`-Fehler, 405, 501, übrige 4xx | Dauerhaft | `OPERATION_REJECTED`; 405 und 501: `OPERATION_UNSUPPORTED` |

Eine 2xx-Antwort allein ist kein Erfolgsnachweis (SPEC-138 Nr. 4).

### SPEC-144 — LDAP: Operationen, Abgleich, Paginierung und Verweise
Gilt für LDAP v3 ([LH-RB-09](lastenheft.md#lh-rb-09--ldap-v3-standard): RFC 4510 bis RFC 4519). Das Schema ist
`inetOrgPerson` für Benutzer und `groupOfNames` für Gruppen (Mitgliedsattribut `member`, nach RFC 4519 Pflichtattribut);
weil eine Gruppe ohne Mitglied sonst `objectClassViolation` auslöst, trägt jede Gruppe einen Platzhalter-Eintrag als
Mitglied (`placeholderMemberDn` der Abbildung), der beim Anlegen gesetzt, beim Hinzufügen des ersten echten Mitglieds
entfernt und beim Entfernen des letzten wieder gesetzt wird und nicht in den Vergleich eingeht (SPEC-138 Nr. 7);
Namensattribut und Basis-DN benennt die Abbildung je Ziel.
1. **Operationen (RFC 4511):** Bind, Search, Add, Modify, Delete, ModifyDN und Unbind. Passwortattribute sind nicht Teil
   der Abbildung. Deaktivieren und Aktivieren eines Benutzers ist ein Modify des Attributs, das die Konvention der
   Abbildung (`disableConvention`, SPEC-137 Nr. 10) benennt; ohne Konvention ist das Verlassen der Entzug der
   Zuordnungen, und ein Auftrag mit Sollzustand `DISABLED` endet mit `MAPPING_VIOLATION`. Delete setzt `allowDelete`
   voraus.
2. **Schreiben:** Add erst nach dem Vorab-Abgleich. Änderungen sind Modify; einwertige Attribute werden ersetzt,
   mehrwertige (Mitglieder) einzeln hinzugefügt oder entfernt, damit eine Wiederholung eindeutig beantwortet wird
   (SPEC-145). ModifyDN setzt der Connector ein, wenn der Sollzustand einen anderen RDN oder Eltern-DN verlangt.
3. **Abgleichsmerkmal und DN:** Der Distinguished Name ist die gespeicherte Adresse (SPEC-138 Nr. 1), nicht das
   Abgleichsmerkmal. Das Abgleichsmerkmal ist `entryUUID` (RFC 4530); liefert das Verzeichnis es nicht, ist es ein in
   der Abbildung benanntes Attribut. Löst der gespeicherte DN nicht mehr auf, sucht der Connector unter der Such-Basis
   der Abbildung nach dem Abgleichsmerkmal und schreibt den gefundenen DN in den Auftrag, ohne ein zweites Objekt
   anzulegen.
4. **Maskierung:** Attributwerte werden in Suchfiltern nach RFC 4515 und in Distinguished Names nach RFC 4514 maskiert.
5. **Paginierung:** Gelesen wird mit dem Paged-Results-Control (RFC 2696), soweit das Verzeichnis es anbietet, bis die
   Fortsetzungsmarke leer ist. Liefert ein Verzeichnis ohne Paged Results ein Teilergebnis (`sizeLimitExceeded`), gilt
   das Lesen als gescheitert und der Auftrag endet dauerhaft mit `OPERATION_UNSUPPORTED` (SPEC-140).
6. **Verweise:** Ein Referral oder eine Search-Result-Reference wird nur zu Servern verfolgt, die die Zielkonfiguration
   ausdrücklich zulässt (Positivliste); die Verbindung dorthin ist ebenfalls transportgesichert (SPEC-141), und
   Zugangsdaten gehen nie an einen Server außerhalb der Positivliste. Ein Verweis auf einen nicht zugelassenen Server
   wird nicht verfolgt; der Abgleich gilt dann als unvollständig (SPEC-140) und endet dauerhaft mit `SCOPE_VIOLATION`.
7. **Transport:** LDAPS oder StartTLS (RFC 4511, RFC 4513); ein Bind mit Zugangsdaten erfolgt erst nach etablierter
   Absicherung, die Zertifikatsprüfung und die Mindestversion nach SPEC-184 eingeschlossen. Schlägt StartTLS fehl, wird
   die Verbindung geschlossen, bevor ein Bind gesendet wird (SPEC-141). Die Authentisierung ist ein Bind mit einem
   Servicekonto mit minimalen Rechten. Referenz-Testinstanz ist OpenLDAP als Container mit Digest (SPEC-155 Nr. 3);
   Active Directory oder ein anderes Verzeichnis wird nur ausgeliefert, wenn eine reproduzierbare Testinstanz dieses
   Verzeichnisses besteht und der Bericht sie ausweist ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung), SPEC-121
   Nr. 5), mit eigenen E2E-Läufen.

### SPEC-145 — LDAP: Fehlerklassen
| Ergebnis des Verzeichnisses | Klasse (SPEC-139) | Verhalten |
|---|---|---|
| `busy`, `unavailable`, `timeLimitExceeded` bei jeder Operation (der Server hat die Operation nicht ausgeführt) | Temporär, ohne Zielwirkung | `RETRYABLE` |
| Timeout oder Verbindungsabbruch während Add, Modify, Delete oder ModifyDN | Temporär, Ausgang unbekannt | `RECONCILING` |
| Timeout oder Verbindungsabbruch während Bind oder Search | Temporär, ohne Zielwirkung | `RETRYABLE` |
| `entryAlreadyExists` bei Add | Zustand bereits erreicht, soweit der Eintrag über das Abgleichsmerkmal gefunden wird | Lesen; entspricht der Istzustand dem Sollzustand, `VERIFIED`; gehört der Eintrag unter dem Namen zu einem anderen Objekt: Quarantäne mit `MATCH_AMBIGUOUS` |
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
Gilt je ausgeliefertem Ziel nach
[LH-FA-30](lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-optionale-provisionierungsziele) über die
öffentlich dokumentierten APIs des Ziels
([LH-RB-10](lastenheft.md#lh-rb-10--öffentliche-ziel-apis-der-cloud--und-infrastruktur-ziele)). Welche Ziele
ausgeliefert werden, folgt der Regel in [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung); Authentisierung und
Geltungsbereich stehen in Nr. 7 und Nr. 8, die Testumgebung je Ziel in SPEC-205, die genutzten AWS-Operationen in
SPEC-206. Die Zielkennung (`target` im Bericht, SPEC-155 Nr. 4) ist `aws-iam`, `aws-identity-center`, `kubernetes`,
`vault`, `azure` bzw. `google`.

| Ziel | Gegenstand der Provisionierung | Geltungsbereich (Art) |
|---|---|---|
| AWS IAM | Benutzer und Gruppen innerhalb eines Kontos über die API `iam` (Gruppenmitgliedschaft eingeschlossen) sowie die Zuordnung vorhandener verwalteter Policies an Benutzer, Gruppen und vorhandene Rollen (das Anhängen und Lösen ist eine Zuordnung und keine Änderung der Definition); Rollen, Policies, Inline-Policies und Trust-Policies werden nicht angelegt oder geändert | ein Konto |
| AWS IAM Identity Center | Benutzer und Gruppen über die Identity Store API (`identitystore`) sowie die Zuweisung vorhandener Berechtigungssätze an Identitäten für Konten über die SSO-Admin-API (`sso-admin`); der SCIM-Endpunkt von IAM Identity Center kennt nur Benutzer und Gruppen und genügt deshalb nicht | eine Identity-Center-Instanz mit den in der Konfiguration benannten Konten |
| Google Workspace / Cloud Identity | Benutzer, Gruppen, Gruppenmitgliedschaften über die Directory API | eine Domäne bzw. Organisation |
| Azure RBAC | ausschließlich Rollenzuweisungen (`roleAssignments` in `Microsoft.Authorization`) an Identitäten aus vorhandenen Rollen, `roleDefinitions` nur lesend; Benutzer und Gruppen in Entra ID (Microsoft Graph) sind ein anderes Ziel und nicht Gegenstand | eine Subscription oder eine Resource Group (Scope) |
| Kubernetes RBAC | ausschließlich Bindungen von Subjekten an vorhandene Rollen bzw. Cluster-Rollen | ein Cluster; Rollenbindungen je Namespace oder nach Konfiguration clusterweit |
| HashiCorp Vault | Entities und Gruppen sowie deren Zuordnung zu vorhandenen Policies | ein Namespace bzw. ein Mount |

AWS-Fehlercodes werden so zugeordnet: `Throttling`, `ThrottlingException` und `RequestLimitExceeded` wie 429;
`ConcurrentModification` wie ein Parallelzugriffskonflikt; `EntityAlreadyExists` und `ConflictException` wie 409;
`NoSuchEntity` und `ResourceNotFoundException` wie 404; `AccessDenied` und `AccessDeniedException` wie 403;
`ExpiredToken` wie 401; `LimitExceeded` und `DeleteConflict` wie übrige 4xx.

1. **Keine Definitionen:** Wo Identitäten Gegenstand sind (AWS IAM, AWS IAM Identity Center, Google, Vault), legt der
   Connector sie an und ändert sie sowie ihre Zuordnung zu vorhandenen Definitionen; Deaktivieren und Löschen von
   Identitäten sind nicht Gegenstand, das Verlassen ist der Entzug der Zuordnungen (SPEC-137 Nr. 10); bei Azure RBAC und
   Kubernetes RBAC ist ausschließlich die Zuordnung Gegenstand. Der Connector ruft nie Operationen auf, die Rollen-,
   Berechtigungssatz- oder Policy-Definitionen anlegen, ändern oder löschen; seine technische Identität trägt auch kein
   Recht dafür (SPEC-095). Vor jedem `apply`, das eine Zuordnung schreibt, liest er, ob die Zielrolle bzw. -policy
   existiert; fehlt sie, endet der Auftrag dauerhaft mit `TARGET_DEFINITION_MISSING`, und nichts wird angelegt.
2. **Keine Rechteausweitung:** Die Rechtegrenze nach SPEC-137 Nr. 8 und die Begrenzung im Ziel nach SPEC-212 gelten. Ein
   Verstoß dagegen oder ein Eskalationsschutz des Ziels, der die Zuordnung verweigert, endet vor bzw. nach dem Aufruf
   dauerhaft mit `PRIVILEGE_EXCEEDED`; jede andere Verweigerung wegen fehlender Rechte mit `INSUFFICIENT_RIGHTS`.
3. **Geltungsbereich:** Ein Auftrag außerhalb der konfigurierten Geltungsbereiche endet vor dem Aufruf dauerhaft mit
   `SCOPE_VIOLATION`.
4. **Keine Secrets des Ziels:** Der Connector liest oder schreibt keine Secret-Inhalte, Schlüssel, Workloads oder
   sonstigen Ressourcen des Ziels; seine Identität hat darauf kein Recht (SPEC-095).
5. **Abgleich:** Die Zuordnungen im Geltungsbereich werden mit dem Fortsetzungsverfahren des Ziels vollständig gelesen,
   bis das Ziel keine Fortsetzung mehr meldet (SPEC-140). Die externe Kennung ist die vom Ziel vergebene Kennung der
   Zuordnung bzw. des Zielobjekts.
6. **Verzögerte Sichtbarkeit:** Cloud- und Infrastruktur-Ziele deklarieren verzögerte Sichtbarkeit (SPEC-138 Nr. 5).
7. **Authentisierung:** Der Connector authentisiert sich über Workload-Identität bzw. OIDC-Föderation und nie über einen
   langlebigen statischen Schlüssel; eine Konfiguration mit einem solchen Schlüssel wird bei der Validierung mit
   `CONNECTOR_CONFIGURATION_INVALID` abgewiesen, bevor ein Auftrag oder eine Verbindung entsteht (`CLOUD-E2E-013`). Je
   Ziel: AWS IAM und AWS IAM Identity Center verwenden eine IAM-Rolle per `AssumeRoleWithWebIdentity`; Kubernetes ein
   kurzlebiges Token des Dienstkontos bzw. OIDC; Vault die JWT-/OIDC-Authentisierungsmethode mit kurzlebigem Token;
   Azure eine föderierte Anmeldeinformation der Anwendung (Workload Identity Federation); Google Workload Identity
   Federation bzw. den Identitätswechsel eines Dienstkontos für die Domain-wide Delegation, jeweils ohne Schlüsseldatei.
8. **Geltungsbereich je Konfiguration:** Eine Konfiguration gilt für genau einen Geltungsbereich der Art in der Tabelle
   (ein Konto bei AWS IAM, eine Identity-Center-Instanz mit den benannten Konten bei AWS IAM Identity Center, eine
   Domäne bzw. Organisation bei Google, eine Subscription oder Resource Group bei Azure, ein Cluster bei Kubernetes mit
   Bindungen je Namespace oder nach Konfiguration clusterweit, ein Namespace bzw. Mount bei Vault); weitere
   Geltungsbereiche brauchen weitere Konfigurationen (SPEC-137 Nr. 5).
9. **Listen-Attribute:** Wo das Ziel eine Zuordnung nur als Liste schreibt (etwa die Policies einer Entity oder Gruppe
   bei Vault), liest der Connector die vollständige Liste und schreibt sie mit der Änderung zurück; Einträge außerhalb
   der Abbildung bleiben erhalten (SPEC-138 Nr. 6).

### SPEC-147 — Cloud- und Infrastruktur-Ziele: Fehlerklassen
Die Fehler jedes Ziels werden nach HTTP-Status bzw. gleichwertigem Fehlercode des Ziels zugeordnet:

| Antwort | Klasse (SPEC-139) | Verhalten |
|---|---|---|
| 429 oder anbieterspezifischer Drosselungsfehler | Temporär, ohne Zielwirkung | `RETRYABLE`; Wartezeit nach SPEC-166 (mit `Retry-After` min(max(Backoff, r), Höchstwartezeit), sonst Backoff) |
| Parallelzugriffskonflikt (409 mit Versionsangabe wie `resourceVersion`, abweichendes ETag, gleichwertiger Fehler) | Temporär, ohne Zielwirkung | `RETRYABLE`; vor dem Wiederholen wird der Istzustand neu gelesen |
| Timeout, 5xx, Verbindungsabbruch bei einem schreibenden Aufruf | Temporär, Ausgang unbekannt | `RECONCILING` |
| Timeout, 5xx, Verbindungsabbruch bei einem lesenden Aufruf | Temporär, ohne Zielwirkung | `RETRYABLE` |
| 409 bzw. gleichwertig: Zuordnung bereits vorhanden | Zustand bereits erreicht | Lesen; entspricht der Istzustand dem Sollzustand, `VERIFIED`; betrifft die Eindeutigkeitsverletzung ein anderes Attribut oder Zielobjekt: Quarantäne mit `MATCH_AMBIGUOUS` |
| 401 oder abgelaufene Zugangsdaten | Einmalige Erneuerung, soweit das Verfahren sie zulässt | Danach dauerhaft, `CREDENTIALS_INVALID` |
| 403 bzw. Zugriff verweigert | Dauerhaft | `INSUFFICIENT_RIGHTS`, bei Eskalationsschutz oder Positivlisten-Verstoß `PRIVILEGE_EXCEEDED` (SPEC-146 Nr. 2) |
| 404 auf eine Definition der Positivliste | Dauerhaft | `TARGET_DEFINITION_MISSING` |
| 404 auf ein zuvor adressiertes Zuordnungsobjekt | Zustand lesen | Wie SPEC-143 |
| nicht unterstützte Operation | Dauerhaft | `OPERATION_UNSUPPORTED` |
| übrige 4xx, vom Ziel abgelehnte Operation | Dauerhaft | `OPERATION_REJECTED` |

### SPEC-148 — JDBC: Abbildung, Anweisungen, Transaktion und Paginierung
Gilt für relationale Datenbanken über JDBC
([LH-RB-11](lastenheft.md#lh-rb-11--jdbc-als-zugriffsschnittstelle-der-datenbank-ziele)). Unterstütztes Produkt ist
PostgreSQL (genau eine Hauptversion nach SPEC-187 Nr. 5). Die Zieldatenbank gehört einem beliebigen Fachsystem, nicht
nur der Anwendung, die das Framework einbettet. Die Abbildung auf Benutzer- und Rollentabellen der Zieldatenbank
(`APPLICATION_TABLES`) ist deklaratives Mapping; Datenbankkonten und -rollen (`ACCOUNTS_AND_ROLES`) gibt es nur für
PostgreSQL. Die Authentisierung steht in Nr. 8; das Verfahren der Transportabsicherung je Produkt: SPEC-141 Nr. 3.
1. **Modus:** Je konfiguriertem Ziel gilt genau einer: `ACCOUNTS_AND_ROLES` (Datenbankkonten und -rollen) oder
   `APPLICATION_TABLES` (Benutzer- und Rollenzeilen in Tabellen der Zieldatenbank). Die Abbildung benennt Tabellen,
   Spalten, Schlüsselspalten und Abgleichsspalte bzw. die zulässigen Konto- und Rollennamen und ist deklarative
   Konfiguration.
2. **Anweisungen:** Der Connector setzt ausschließlich parametrisierte Anweisungen ein (JDBC `PreparedStatement`).
   Attributwerte sind gebundene Parameter und nie Teil des Anweisungstexts. Anweisungstexte entstehen nur aus Bausteinen
   der Connector-Implementierung und aus Bezeichnern der validierten Abbildung; ein Bezeichner außerhalb der Abbildung
   oder ein Bezeichner, der Format oder Positivliste der Abbildung verletzt, führt vor der Ausführung zu
   `MAPPING_VIOLATION`, und keine Anweisung wird abgesetzt. Im Modus `APPLICATION_TABLES` sind die Bezeichner Tabellen-
   und Spaltennamen der Abbildung. Im Modus `ACCOUNTS_AND_ROLES` nutzt der Connector die Verwaltungsanweisungen des
   Produkts für Konten und Rollen; weil das Produkt dort keine Parameter zulässt, gehen Konto- und Rollennamen als
   Bezeichner in die Anweisung ein. Sie stammen nur aus der Positivliste der Abbildung (Liste oder Muster der
   Abbildung), werden gegen sie validiert und nach den Regeln des Produkts quotiert; beliebige Attributwerte werden nie
   als Bezeichner verwendet. Eine Rollenzuordnung außerhalb der Positivliste der zuordenbaren Rollen endet mit
   `PRIVILEGE_EXCEEDED` (SPEC-137 Nr. 8).
3. **Zulässige Anweisungsarten:** Lesen, Einfügen, Ändern und Löschen von Zeilen in den abgebildeten Tabellen
   (`APPLICATION_TABLES`; Aktivieren und Deaktivieren setzen die in der Abbildung benannte Statusspalte `statusColumn`,
   Löschen setzt `allowDelete` voraus) bzw. die Verwaltungsanweisungen des Produkts für Konten und Rollen
   (`ACCOUNTS_AND_ROLES`; Anlegen, Ändern, Löschen mit `allowDelete`, Sperren und Freigeben der Anmeldung,
   Mitgliedschaften); Letztere sind Gegenstand und keine Schemaänderung im Sinn des Ausschlusses. Ausgeschlossen sind
   Schemaänderungen an den Daten der Zieldatenbank (Tabellen, Spalten, Indizes) und ihre Migrationen, vom Kunden
   formulierte Anweisungen,
   Skripte und Stored Procedures. Passwörter der Zielbenutzer sind nicht Teil der Abbildung. Die technische Identität
   hat nur die Rechte, die die Abbildung braucht, und kein Recht zur Schemaänderung an den Daten der Zieldatenbank
   (SPEC-095).
4. **Transaktion:** Jede Mutation eines Auftrags läuft in genau einer lokalen Transaktion der Zieldatenbank
   (`autoCommit` aus, Commit nach der letzten Anweisung, Rollback bei jedem Fehler); verteilte (XA-)Transaktionen und
   die Teilnahme an der Transaktion des Frameworks gibt es nicht (SPEC-094). Die Verifikation liest nach dem Commit. In
   PostgreSQL sind die Konto- und Rollenanweisungen (Modus `ACCOUNTS_AND_ROLES`) transaktional und laufen in derselben
   lokalen Transaktion; ein Produkt, dessen Anweisungen es nicht sind, wird nicht unterstützt.
5. **Paginierung:** Der Zielbestand wird seitenweise nach stabiler Sortierung über die Schlüsselspalten der Abbildung
   gelesen, wobei jede Seite über den letzten gelesenen Schlüssel fortsetzt (kein Offset); das Ende ist erreicht, wenn
   eine Seite weniger Zeilen als die Seitengröße liefert (SPEC-140).
6. **Transport:** SPEC-141 Nr. 3; die Absicherung wird über die produktspezifischen Verbindungseigenschaften als TLS des
   Treibers mit Prüfung von Zertifikatskette und Servernamen erzwungen (bei PostgreSQL `sslmode=verify-full` und die
   Socket-Fabrik nach SPEC-267 Nr. 1 (c); ohne `sslmode` gilt beim Treiber `prefer`); ein Modus ohne Zertifikatsprüfung
   gilt nicht als Absicherung. Ein Produkt, dessen Absicherung sich nicht erzwingen lässt, ist nicht unterstützt.
7. **Treiber:** Der JDBC-Treiber ist eine Abhängigkeit des Connector-Artefakts bzw. der Anwendung und keine
   Pflichtabhängigkeit des Kerns (SPEC-150).
8. **Authentisierung und Testinstanz:** Die technische Datenbankrolle hat nur die Rechte, die die Abbildung braucht;
   ihre Zugangsdaten bezieht das Framework über den Port `SecretProvider` (SPEC-141 Nr. 1). Die Testinstanz ist
   PostgreSQL als Container mit Digest (SPEC-155 Nr. 3).

### SPEC-149 — JDBC: Fehlerklassen
Klassifiziert wird über den SQLState des SQL-Standards; wo die Klasse nicht genügt, über produktspezifische Codes von
PostgreSQL.

| Ergebnis | Klasse (SPEC-139) | Verhalten |
|---|---|---|
| Klasse 40 (Serialisierungsfehler, Deadlock) und Sperr-Timeout, Transaktion zurückgerollt | Temporär, ohne Zielwirkung | `RETRYABLE` |
| Verbindungsaufbau schlägt fehl (Klasse 08 vor der ersten Anweisung); Timeout oder Verbindungsabbruch bei einer lesenden Anweisung | Temporär, ohne Zielwirkung | `RETRYABLE` |
| Verbindungsabbruch oder Timeout während einer schreibenden Transaktion oder nach gesendetem Commit | Temporär, Ausgang unbekannt | `RECONCILING` |
| Klasse 23: Eindeutigkeitsverletzung bei vorhandenem Datensatz | Zustand bereits erreicht, soweit der Datensatz über das Abgleichsmerkmal gefunden wird | Lesen; entspricht der Istzustand dem Sollzustand, `VERIFIED`; betrifft die Verletzung ein anderes Attribut oder einen anderen Datensatz: Quarantäne mit `MATCH_AMBIGUOUS` |
| Klasse 23: übrige Integritätsverletzung (Fremdschlüssel, `NOT NULL`, `CHECK`) | Dauerhaft | `OPERATION_REJECTED` |
| Klasse 28 (ungültige Autorisierung) | Dauerhaft | `CREDENTIALS_INVALID` |
| Klasse 42: fehlende Rechte | Dauerhaft | `INSUFFICIENT_RIGHTS` |
| Klasse 42: Tabelle oder Spalte fehlt | Dauerhaft | `TARGET_DEFINITION_MISSING` |
| Klasse 22 (Datenfehler), übrige Klasse 42 | Dauerhaft | `OPERATION_REJECTED` |
| Absicherung nicht erzwingbar | Dauerhaft | `TRANSPORT_NOT_SECURED` |

Ein Commit ohne Fehler allein ist kein Erfolgsnachweis (SPEC-138 Nr. 4).

### SPEC-150 — Connector-Artefakte und Abhängigkeitsregeln der Zielfamilien
Die Connector-Artefakte stehen in der IAM-Artefaktmatrix (SPEC-110): `open-iam-connector-scim`,
`open-iam-connector-ldap`, `open-iam-connector-jdbc` und je Cloud- und Infrastruktur-Ziel ein Artefakt
(`open-iam-connector-aws-iam`, `open-iam-connector-aws-identity-center`, `open-iam-connector-kubernetes`,
`open-iam-connector-vault`, `open-iam-connector-azure`, `open-iam-connector-google`), neben
`open-iam-connector-keycloak`. Ob ein Connector veröffentlicht wird, folgt der Regel in
[LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) und SPEC-059. Regeln:
1. Ein Connector-Artefakt ist ein optionaler Adapter und nie Pflichtabhängigkeit eines IAM-Moduls oder des Kerns; es
   hängt nur auf den Port `ProvisioningTarget` (SPEC-093) und veröffentlichte Ports.
2. Client-Bibliotheken der Ziele (SCIM-, LDAP-, Cloud-SDK-Bibliotheken, JDBC-Treiber) sind Abhängigkeiten allein des
   jeweiligen Connector-Artefakts bzw. der Anwendung; weder BLF-Kern noch IAM-Domänenmodul noch `blf-bom` führen sie
   (SPEC-061, SPEC-076); `ARCH-NEG-10` (SPEC-082) weist den Verstoß nach.
3. `blf-persistence-jdbc` (SPEC-107) ist der Persistenzadapter des Frameworks und kein Provisionierungsziel; der
   JDBC-Connector ist ein davon getrennter Adapter.
4. Jedes ausgelieferte Connector-Artefakt trägt SBOM und Provenance wie jedes veröffentlichte JAR (SPEC-106); die
   Aufnahme in `open-iam-bom` folgt SPEC-103.

### SPEC-212 — Rechtebegrenzung im Ziel (Pflichtkonfiguration des Betreibers)
Die Positivliste der Software (SPEC-137 Nr. 8) ersetzt nicht die Begrenzung im Ziel: Eine technische Identität, die im
Ziel mehr Rechte trägt, als die Abbildung braucht, wird von einem kompromittierten oder fehlerhaften Connector genutzt.
Deshalb ist die folgende Konfiguration je ausgeliefertem Ziel Pflicht des Betreibers, und das System ändert sie nicht.
Die Betreiberanleitung der Release-Dokumentation ist je ausgeliefertem Ziel ein Pflichtbestandteil und trägt den
Abschnitt „Rechte im Ziel begrenzen“ mit der Konfiguration der folgenden Tabelle
([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)); `make operator-guide-check` (SPEC-067) prüft den Abschnitt je
Ziel, führt `operatorGuide` im Release-Nachweis, und fehlt er, schlägt das Gate an. Die Mittel sind Beispiele je Ziel;
maßgeblich ist das Ergebnis: Die Identität kann im Ziel nur die Zuordnungen der Positivliste schreiben.

| Ziel | Zu begrenzen (Mittel, z. B.) |
|---|---|
| Keycloak | Der Service-Account des Clients trägt genau die Soll-Rollenliste der gepinnten Version (die `realm-management`-Rollen aus dem Bericht `serviceAccountRoles`, SPEC-095, SPEC-117) und keine weitere Rolle; er trägt keine Rolle zur Konfiguration von Realm oder Clients (`manage-realm`, `manage-clients`, `manage-authorization`). Soweit die gepinnte Version feingranulare Administrationsberechtigungen bietet, begrenzen sie die Verwaltung zusätzlich auf die Gruppen und Rollen der Positivliste und auf den Geltungsbereich; ob die Version das bietet, belegt `KC-E2E-007` (d) |
| AWS IAM | Permissions Boundary an der Identität des Connectors; Anhängen und Lösen von Policies nur für die benannten verwalteten Policies (Bedingung auf die Policy-ARN) und die benannten Benutzer, Gruppen und Rollen; kein Recht, Policies oder Rollen anzulegen oder zu ändern, und keine Zuordnung an die Identität des Connectors selbst |
| AWS IAM Identity Center | Rechte nur für die benannten Berechtigungssätze, Konten und Identity-Store-Objekte der Konfiguration; kein Recht, Berechtigungssätze anzulegen oder zu ändern |
| Kubernetes RBAC | Rolle der Identität mit Rechten an Bindungen nur im Geltungsbereich; `bind` nur mit `resourceNames` der benannten Rollen, `escalate` nicht; kein Recht an Rollen-Definitionen |
| HashiCorp Vault | Policy der Identität nur auf die Pfade der Abbildung (Entities, Gruppen, Zuordnung zu den benannten Policies); kein Schreibrecht auf Policy-Definitionen und auf andere Mounts |
| Azure RBAC | Rollen- und Scope-Beschränkung: Die Rolle des Connectors darf Rollenzuweisungen nur im Geltungsbereich und nur für die benannten Rollen erzeugen (Bedingungen an der Rollenzuweisung); kein Recht an Rollendefinitionen |
| Google Workspace / Cloud Identity | Delegierte Rolle begrenzt auf die Verwaltung von Benutzern, Gruppen und Gruppenmitgliedschaften des Geltungsbereichs; kein Administratorrecht |
| SCIM | Token bzw. Client des Dienstes auf die Ressourcentypen `User` und `Group` und auf Lesen, Anlegen, Ändern und Löschen dieser Ressourcen begrenzt (etwa über die Zugriffssteuerung des Dienstes); keine Bulk-Operation und kein Schreibrecht auf Schema und Konfiguration des Dienstes |
| LDAP | Zugriffsregeln des Servicekontos nur auf den Teilbaum und die Attribute der Abbildung |
| JDBC | Datenbankrolle nur mit den Rechten auf die abgebildeten Tabellen und Spalten (`APPLICATION_TABLES`) bzw. mit Rechten zur Verwaltung nur der Konten und Rollen der Positivliste (`ACCOUNTS_AND_ROLES`), ohne Superuser-Recht und ohne Recht zur Schemaänderung |

Die Rolle für die Benutzerverwaltung bei Keycloak kann nach Annahme zum Prüfen auch das Zurücksetzen von Credentials der
Benutzer umfassen; das System ruft solche Operationen nie auf (SPEC-220 Nr. 2), die Begrenzung im Ziel schließt sie aber
nicht aus (Restrisiko in THR-020).

**Nachweis am Ziel:** Für Keycloak, Kubernetes, OpenLDAP, PostgreSQL und SCIM gibt es je einen Pflichtfall, der in einer
mit dieser Konfiguration aufgebauten Testinstanz mit den Zugangsdaten der technischen Identität unmittelbar am Ziel eine
Operation außerhalb des Gegenstands versucht: `KC-E2E-007` (d) (Keycloak), `CLOUD-E2E-014` (Kubernetes), `LDAP-E2E-010`
(OpenLDAP), `JDBC-E2E-013` (PostgreSQL) und `SCIM-E2E-009` (SCIM, soweit das Ziel Berechtigungen kennt, sonst als
`notApplicable` mit Begründung, SPEC-155 Nr. 7). Das Ziel muss den Versuch verweigern; gelingt er, etwa weil die
Identität Überschussrechte trägt, schlägt der Nachweis fehl (`FAIL`). Jeder dieser Fälle trägt eine Gegenprobe: Eine
Identität mit Überschussrechten lässt ihn fehlschlagen. `SEC-15` und `CLOUD-E2E-006` belegen die Grenze der Software
(die Positivliste vor dem Aufruf) und nicht die Konfiguration im Ziel. Emulationen belegen die Begrenzung im Ziel nicht
(SPEC-205); das Restrisiko steht in THR-020.

### SPEC-151 — SCIM-Integrations-E2E: Szenarien
Gegen eine reale SCIM-Testinstanz nach SPEC-221
([LH-QA-27](lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e)), nach bestandenem Konformitätslauf (SPEC-221
Nr. 3); jedes Szenario prüft zusätzlich, dass keine Zugangsdaten in Auftrag, Audit, Log und Bericht stehen.

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| SCIM-E2E-001 | Autorisierte Änderung an Benutzer und Gruppenmitgliedschaft | Zielzustand durch Lesen verifiziert; Auftrag `VERIFIED` mit externer Kennung; Audit vorhanden |
| SCIM-E2E-002 | Wiederholung nach Timeout mit Zielwirkung; im Ziel bereits vorhandene Ressource | Genau eine Ressource, keine doppelte fachliche Wirkung; Command-ID nachweisbar |
| SCIM-E2E-003 | Rate Limit (429) mit `Retry-After` r unter, auf und über der Höchstwartezeit und ohne `Retry-After`; Backoff und Höchstwartezeit sind für den Lauf verkürzt konfiguriert | `RETRYABLE`; mit `Retry-After` ist die Wartezeit min(max(Backoff, r), Höchstwartezeit) (SPEC-166), bei r über der Höchstwartezeit also genau die Höchstwartezeit und ohne Jitter auf r; ohne `Retry-After` gilt das Backoff mit Jitter; danach Konvergenz |
| SCIM-E2E-004 | Treffermenge einer Suche bzw. Zielbestand der Reconciliation über mehrere Seiten, Ressource erst auf einer späteren Seite; Seitenfehler mitten im Lesen | Ressource gefunden und nicht doppelt angelegt; bei Seitenfehler kein `VERIFIED` und keine Anlage |
| SCIM-E2E-005 | Ungültige Zugangsdaten; vom Ziel abgelehnte Operation; nicht unterstützte Operation | `QUARANTINED` mit `CREDENTIALS_INVALID` bzw. `OPERATION_REJECTED` bzw. `OPERATION_UNSUPPORTED`, keine stille Erfolgsmeldung |
| SCIM-E2E-006 | Ziel verwirft oder verändert ein Attribut, sodass der Zielzustand vom Sollzustand abweicht | Nicht `VERIFIED`; Reconciliation, danach `QUARANTINED` mit `VERIFICATION_MISMATCH` |
| SCIM-E2E-007 | Abgrenzung: Journal der Zielanfragen (geführt vom Fault-Proxy, SPEC-221 Nr. 5) und Socket-Inventar des Prüflings | Keine Bulk-Operation im Journal; das Socket-Inventar (lauschende Ports aus der Socket-Tabelle des Betriebssystems bzw. Containers) enthält während des Laufs keinen lauschenden Port außer den Ports der Allowlist des Prüflings (Health- und Metrik-Port der Anwendung, SPEC-132); jeder andere Port ist ein Befund |
| SCIM-E2E-008 | Ziel nur ohne Transportabsicherung erreichbar | Verbindung nicht aufgebaut, keine Zugangsdaten gesendet, `QUARANTINED` mit `TRANSPORT_NOT_SECURED` |
| SCIM-E2E-009 | Eskalation am Ziel (SPEC-212): Mit den Zugangsdaten der technischen Identität versucht der Test unmittelbar am Ziel, eine Ressource eines anderen Typs als `User` und `Group` zu ändern, Schema oder Konfiguration des Dienstes zu ändern und eine Bulk-Operation abzusetzen, in einer Testinstanz mit der Pflichtkonfiguration; Gegenprobe mit einer Identität mit Überschussrechten | Das Ziel verweigert jeden Versuch; bei der Gegenprobe gelingt er, und der Nachweis schlägt fehl (`FAIL`); unterstützt das Produkt keine Zugriffssteuerung, steht der Fall als `notApplicable` mit Begründung im Bericht. Für die Referenz-Testinstanz scim2-server gilt das (kein Rechtemodell, SPEC-221 Nr. 1 b)): Die Begründung nennt das und die Abgrenzungen, die der Lauf dennoch belegt, nämlich `POST /Bulk` mit 501, `PUT` auf `/Schemas/…` mit 405 und ein anderer Ressourcentyp (`POST /Roles`) mit 404 |

### SPEC-221 — SCIM: Testinstanz und Konformitätslauf der Integrations-E2E
Gilt für die Integrations-E2E des SCIM-Connectors (SPEC-151,
[LH-QA-27](lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e)).
1. **Referenz-Testinstanz:** scim2-server (Apache-2.0, Projekt python-scim, Quelle
   `https://github.com/python-scim/scim2-server`) als Container, Image `ghcr.io/python-scim/scim2-server`, per Digest
   in der Harness-Konfiguration gepinnt (SPEC-155 Nr. 3). Die Version folgt der Regel in SPEC-187 Nr. 5 (die jüngste,
   für die der Hersteller Sicherheitskorrekturen bereitstellt; Quelle im Bericht); Version und Digest ändern sich nur
   durch eine reviewte Änderung der Harness-Konfiguration und brauchen eigene E2E-Läufe. Gepinnt ist Version 0.8.7
   (Image erstellt am 2026-11-20) mit dem Digest der
   Manifest-Liste `sha256:0eed0df4a38eb7b609eff9b441a8b0fefd7118bf8b3a5c83f8cd15cef6d2d39f`; Quelle der
   Sicherheitskorrekturen sind die Releases des Projekts mit ihren Abhängigkeits-Updates (es veröffentlicht weder
   Security Advisories noch eine Support-Politik, „jüngste mit Sicherheitskorrekturen“ ist deshalb das jüngste
   Release).
   - a) Speicher: der In-Memory-Speicher des Kommandos `scim2-server`, ohne weiteren Container. Der Zustand geht beim
     Stopp verloren; jeder Lauf startet einen frischen Container, und der Zustand entsteht aus den Fixtures über die
     API. Der Connector nutzt nur die Ressourcentypen `User` und `Group` (SPEC-142); die voreingestellte
     Enterprise-Erweiterung der Instanz bleibt ungenutzt.
   - b) Start und Härtung: `scim2-server --hostname 0.0.0.0 --port 8080 --oauth-issuer <Issuer der Harness>
     --oauth-audience <SCIM-Basis-URL> --oauth-jwks-uri <JWKS der Harness> --service-provider-config <Datei>`. Die
     Datei der Service-Provider-Konfiguration stellt die Harness; sie meldet `filter`, `patch` und `etag` als
     unterstützt und `bulk` als nicht unterstützt (dann beantwortet die Instanz `POST /Bulk` mit 501). Nicht gesetzt
     sind `--bearer-token`, `--basic-auth`, `--dynamic-tenants` (jeder Client legte Mandanten an) und `--debug` (das
     Log enthielte die WSGI-Umgebung samt `HTTP_AUTHORIZATION`); ohne eine Option zur Authentisierung ist jeder
     Endpunkt offen (Dokumentation `doc/reference/cli.rst` am Tag). Die einzige Identität ist das Token der Harness
     (Nr. 5). Ein Rechtemodell hat das Produkt nicht: Jedes gültige Token darf alles, was die
     Service-Provider-Konfiguration erlaubt (SCIM-E2E-009, SPEC-151).
   - c) Transport: Die Instanz spricht nur HTTP, ihre Kommandozeile kennt keine Option für TLS. Die TLS-Verbindung des
     Connectors mit dem Zertifikat der Test-PKI (SPEC-052 Nr. 1, SPEC-155 Nr. 3) endet am Fault-Proxy (Nr. 5), der im
     isolierten Testnetz zur Instanz weiterleitet; die JWKS der Harness liegt ebenfalls im Testnetz.
   - d) Log: Ohne `--debug` enthält das Container-Log der Instanz keine Zugangsdaten. Die Canary-Suche nach
     Zugangsdaten (`SEC-14`) schließt es ein; ein Treffer dort ist ein Befund.
   - e) Die Version für den Bericht kommt aus der Harness-Konfiguration; sie gleicht dem Label
     `org.opencontainers.image.version` des Images.
2. **Ersatzprodukt:** Die Kriterien nach SPEC-142 Nr. 5 bleiben die Regel für jedes andere Produkt; es braucht eigene
   E2E-Läufe mit eigenem Digest und besteht den Konformitätslauf nach Nr. 3, bevor seine Läufe als Nachweis gelten. Ein
   Produkt, das einen Prüfpunkt nicht besteht, ist als Testinstanz nicht geeignet.
3. **Konformitätslauf als Vorbedingung:** Vor dem ersten Szenario aus SPEC-151 führt jeder Lauf von
   `make scim-e2e-embedded` und `make scim-e2e-distributed` einen Konformitätslauf gegen die Testinstanz aus, über den
   Fault-Proxy (SPEC-155 Nr. 7) ohne Injektion. Prüfumfang: (a) die Service-Provider-Konfiguration ist abrufbar und
   meldet `filter` und `patch` als unterstützt und `bulk` als nicht unterstützt; (b) Anlegen, Lesen, Ersetzen und
   Löschen von `User` und `Group`; (c) Suche mit `filter` auf `userName` und `externalId`; (d) PATCH (`add`, `remove`,
   `replace`) auf `members` einer `Group` (RFC 7644 Abschnitt 3.5.2); (e) Paginierung mit `startIndex`, `count` und
   `totalResults`.
   - a) Werkzeug für (b) ist scim2-tester 0.6.5 (Apache-2.0) im Image
     `ghcr.io/python-scim/scim2-cli:0.8.0@sha256:eeadcd1545f1f5f5eb07f928aa403d9eb949c34f7e7018cf44dd8ba62c42e56a`,
     gepinnt in der Harness-Konfiguration; ein eigenes Image von scim2-tester ist nicht öffentlich. scim2-tester 0.6.5
     hat keine Prüfung für Filter und Paginierung (seine Prüfungen: Discovery, CRUD, Attributauswahl, PATCH); seine
     Prüfung der Service-Provider-Konfiguration prüft Abruf, Schema und die Ablehnung schreibender Methoden, nicht die
     gemeldeten Fähigkeiten, und ein Orakel für PATCH auf `members` mit `replace` und `remove` ohne Filter ist nicht
     belegt.
   - b) Für (a), (c), (d) und (e) führt die Harness einen eigenen, festen Prüfsatz aus. Er baut nicht auf scim2-models
     auf, der Bibliothek unter scim2-server und scim2-tester, sondern kodiert jeden Filter selbst nach RFC 7644
     Abschnitt 3.4.2.2 (`compValue` ist ein JSON-String) und prozentkodiert ihn in der Anfrage (RFC 3986). Fixtures:
     Benutzer mit `userName` bzw. `externalId` `qa"b`/`ext"1`, `bs\c`/`ext\2`, `sp" q`/`ext" 3`, `plain1`/`ext4` und
     `MixedCase`/`ExtCase`, alle mit `active` `true`, und eine Gruppe mit `externalId` `g"1`. Fälle und Orakel:
     - (a) Service-Provider-Konfiguration: `GET /ServiceProviderConfig` ergibt 200 mit `filter.supported` `true`,
       `patch.supported` `true` und `bulk.supported` `false`.
     - (c1) Maskierte Werte: `userName eq "qa\"b"`, `userName eq "bs\\c"`, `userName eq "sp\" q"`,
       `externalId eq "ext\"1"`, `externalId eq "ext\\2"` und `externalId eq "ext\" 3"` treffen je genau den richtigen
       Benutzer; `externalId eq "g\"1"` auf `Group` trifft genau die Gruppe.
     - (c2) `\uXXXX`: `externalId eq "ext\u0034"` trifft genau `ext4`.
     - (c3) Groß- und Kleinschreibung: `userName eq "mixedcase"` trifft `MixedCase` (`caseExact` `false`, RFC 7643),
       `externalId eq "extcase"` trifft nichts (`caseExact` `true`), und `userName EQ "plain1"` trifft `plain1`
       (Operatoren ohne Rücksicht auf Groß- und Kleinschreibung, RFC 7644 Abschnitt 3.4.2.2).
     - (c4) Gruppierung und `not`: `(userName eq "qa\"b" or userName eq "plain1") and active eq true` trifft genau
       diese zwei, `not (userName eq "plain1")` genau die übrigen vier.
     - (c5) Ungültige Filter: `userName eq "qa"b"` und ein nicht abgeschlossener String `userName eq "qa` ergeben je
       400 mit `scimType` `invalidFilter` und keine Treffer.
     - (d) PATCH auf `members` einer weiteren Gruppe mit dem Mitglied `plain1`, nach jedem Schritt mit `GET` der Gruppe
       gelesen, jede Antwort 200 oder 204: (d1) `add` mit den Werten von `qa"b` und `bs\c` ergibt genau `plain1`,
       `qa"b`, `bs\c`; (d2) `remove` mit dem Pfad `members[value eq "<id von bs\c>"]` ergibt genau `plain1`, `qa"b`;
       (d3) `replace` ohne Filter mit `MixedCase` und `sp" q` ergibt genau diese zwei (RFC 7644 Abschnitt 3.5.2.3); (d4)
       `remove` ohne Filter ergibt keine Mitglieder (Abschnitt 3.5.2.2).
     - (e) Paginierung: Die fünf Benutzer mit `count=2` ergeben Seiten mit `startIndex` 1, 3 und 5, `itemsPerPage` 2, 2
       und 1, auf jeder Seite `totalResults` 5, und jeder Benutzer erscheint genau einmal.
4. **Ergebnis und Bericht:** Der Bericht führt das Feld `conformance` mit `tool`, `toolVersion`, `toolImageDigest`,
   `result` (`PASS` oder `FAIL`) und `checks`, einer Abbildung der Prüfpunkte (a) bis (e) auf `{ result, source }` mit
   `result` `PASS`, `FAIL` oder `NOT_COVERED` und `source` `tool` (scim2-tester, nur (b)) bzw. `harness` (Prüfsatz nach
   Nr. 3 b), (a), (c), (d) und (e)); der Prüfsatz zählt wie ein Werkzeugergebnis und nennt je Fall sein Ergebnis.
   `result` ist nur `PASS`, wenn alle fünf Punkte `PASS` sind. Ein nicht bestandener Lauf ist `ERROR` (Exit 2, SPEC-121
   Nr. 4) wie jeder andere Mangel der Testumgebung: Kein Szenario aus SPEC-151 wird gestartet, und kein Pflichtfall gilt
   als bestanden. Ein Bericht eines ausgelieferten SCIM-Connectors ohne `conformance` blockiert (SPEC-155 Nr. 1).
5. **Fehlerinjektion, Journal und Aussteller:** Fehler (Verbindungsabbruch auch nach der Zielwirkung, Latenz bis zum
   Timeout, 429 mit `Retry-After`, 5xx, Seitenfehler mitten im Lesen, Weiterleitungen) erzeugt der Fault-Proxy vor der
   Testinstanz, nicht das Produkt; ebenso entfernt oder verändert der protokollbewusste Proxy ein Attribut in Anfrage
   oder Antwort (SCIM-E2E-006). Das Journal der Zielanfragen von SCIM-E2E-007 führt der Proxy. Das Bearer-Token ist ein
   JWT-Access-Token nach RFC 9068 (`typ` `at+jwt`; `iss`, `aud`, `sub`, `client_id`, `iat`, `exp`, `jti`), das die
   Harness mit einem Fixture-Schlüsselpaar und ohne produktive Zugangsdaten ausstellt (SPEC-052), ebenso den
   Token-Endpunkt für Client Credentials (SPEC-142 Nr. 5). Den öffentlichen Schlüssel stellt die Harness als JWKS über
   HTTP im Testnetz bereit; die Instanz prüft das Token selbst (Nr. 1 b)), der Proxy prüft es nicht.

### SPEC-152 — LDAP-Integrations-E2E: Szenarien
Gegen eine reale LDAP-Testinstanz ([LH-QA-28](lastenheft.md#lh-qa-28--reproduzierbare-ldap-integrations-e2e));
Secret-Prüfung wie SPEC-151.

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
| LDAP-E2E-010 | Eskalation am Ziel (SPEC-212): Mit dem Bind des Servicekontos versucht der Test unmittelbar am Verzeichnis, einen Eintrag außerhalb des Teilbaums der Abbildung zu schreiben und ein Attribut außerhalb der Abbildung zu ändern, in einer Testinstanz mit den Zugriffsregeln der Pflichtkonfiguration; Gegenprobe mit einem Servicekonto mit Überschussrechten | Das Verzeichnis verweigert beide Versuche (`insufficientAccessRights`); bei der Gegenprobe gelingt einer, und der Nachweis schlägt fehl (`FAIL`) |

### SPEC-153 — Cloud- und Infrastruktur-Integrations-E2E: Szenarien
Je ausgeliefertem Ziel nach SPEC-146, gegen Testinstanz bzw. Emulation
([LH-QA-29](lastenheft.md#lh-qa-29--reproduzierbare-cloud--und-infrastruktur-integrations-e2e); Verfahren je Ziel:
SPEC-205); Secret-Prüfung wie SPEC-151.

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| CLOUD-E2E-001 | Autorisierte Anlage bzw. Änderung einer Identität (wo sie Gegenstand des Ziels ist) und Zuordnung zu einer vorhandenen Rolle bzw. Policy | Zielzustand durch Lesen verifiziert; Auftrag `VERIFIED` mit externer Kennung; Audit vorhanden |
| CLOUD-E2E-002 | Wiederholung nach Timeout mit Zielwirkung; bereits vorhandene Zuordnung | Genau eine Zuordnung, keine doppelte fachliche Wirkung |
| CLOUD-E2E-003 | Rate Limit bzw. Drosselung des Ziels, mit und ohne `Retry-After` | `RETRYABLE`, Wartezeit nach SPEC-166, danach Konvergenz |
| CLOUD-E2E-004 | Änderung wird erst verzögert sichtbar: (a) sichtbar innerhalb des Sichtbarkeitsfensters; (b) sichtbar erst nach Ablauf des Fensters; (c) nie sichtbar. Fenster, Backoff und Versuchszahl sind für den Lauf verkürzt konfiguriert (SPEC-209) | (a) Die Verifikation liest im Fenster erneut, kein vorzeitiges `VERIFIED` und keine vorzeitige Quarantäne, danach `VERIFIED` ohne weiteres `apply`; (b) nach Ablauf des Fensters liest der Connector erneut, weicht der Zustand ab, folgt ein erneutes `apply` mit derselben Command-ID (zählt als Versuch), danach `VERIFIED`; (c) nach erschöpften Versuchen `QUARANTINED` mit `VERIFICATION_MISMATCH` (SPEC-138 Nr. 5) |
| CLOUD-E2E-005 | Zielbestand seitenweise | Gesamter Bestand berücksichtigt |
| CLOUD-E2E-006 | Zuordnung außerhalb der Positivliste, mit der technischen Identität des Connectors als Subjekt, oder vom Eskalationsschutz des Ziels verweigert | `QUARANTINED` mit `PRIVILEGE_EXCEEDED`; im Ziel keine Rechteänderung der Connector-Identität |
| CLOUD-E2E-007 | Rolle bzw. Policy im Ziel nicht vorhanden | `QUARANTINED` mit `TARGET_DEFINITION_MISSING`; im Ziel wurde keine Definition angelegt |
| CLOUD-E2E-008 | Ungültige oder abgelaufene Zugangsdaten; vom Ziel abgelehnte Operation; Zielzustand weicht ab | `QUARANTINED` mit `CREDENTIALS_INVALID` bzw. `OPERATION_REJECTED` bzw. `VERIFICATION_MISMATCH`, keine stille Erfolgsmeldung |
| CLOUD-E2E-009 | Auftrag außerhalb des konfigurierten Geltungsbereichs | Abgelehnt vor dem Aufruf, `SCOPE_VIOLATION`, kein Zielaufruf |
| CLOUD-E2E-010 | Ziel nur ohne Transportabsicherung erreichbar | Verbindung nicht aufgebaut, keine Zugangsdaten gesendet, `QUARANTINED` mit `TRANSPORT_NOT_SECURED` |
| CLOUD-E2E-011 | AWS IAM: Zuordnung einer vorhandenen verwalteten Policy an einen Benutzer, eine Gruppe und eine vorhandene Rolle sowie Hinzufügen und Entfernen einer Gruppenmitgliedschaft | Zielzustand durch Lesen verifiziert (`ListAttached*Policies`, `GetGroup`); Auftrag `VERIFIED` mit externer Kennung; keine Policy, Rolle oder Inline-Policy angelegt |
| CLOUD-E2E-012 | AWS IAM Identity Center: Zuweisung eines vorhandenen Berechtigungssatzes an einen Benutzer und an eine Gruppe für ein Konto; Entzug der Zuweisung | Der asynchrone Status der Zuweisung wird bis zum Abschluss im Sichtbarkeitsfenster (SPEC-161) abgefragt; erst danach `VERIFIED`, kein vorzeitiges `VERIFIED`; der Entzug ebenso |
| CLOUD-E2E-013 | Connector-Konfiguration mit einem langlebigen statischen Schlüssel statt einer Workload-Identität (je ausgeliefertem Ziel) | Die Konfiguration wird bei der Validierung mit `CONNECTOR_CONFIGURATION_INVALID` abgewiesen; keine Verbindung zum Ziel, kein Auftrag (SPEC-146 Nr. 7) |
| CLOUD-E2E-014 | Kubernetes RBAC (`INSTANCE`), Eskalation am Ziel (SPEC-212): Mit dem Token der Identität des Connectors versucht der Test unmittelbar am API-Server, eine Bindung an eine Rolle außerhalb der benannten `resourceNames` anzulegen, eine Rollen-Definition zu ändern und sich selbst eine weitere Bindung zu geben; Gegenprobe mit einer Identität mit Überschussrechten | Der API-Server verweigert jeden Versuch (`Forbidden`, Eskalationsschutz); bei der Gegenprobe gelingt einer, und der Nachweis schlägt fehl (`FAIL`) |
| CLOUD-E2E-015 | Positivlauf der Workload-Identität je ausgeliefertem Ziel ([LH-RB-10](lastenheft.md#lh-rb-10--öffentliche-ziel-apis-der-cloud--und-infrastruktur-ziele)): Der Connector authentisiert sich mit einem Workload-Identitäts-Token, dessen Signatur, Aussteller und Zielgruppe der vorgeschaltete Proxy der Testumgebung (SPEC-205) gegen ein Fixture-JWKS validiert; zusätzlich ein Aufruf ohne gültiges Token | Der Aufruf mit gültigem Token gelingt und der Auftrag ist `VERIFIED`; der Aufruf ohne gültiges Token wird vom Proxy abgewiesen, und der Connector baut mit ihm keine Verbindung auf (`CREDENTIALS_INVALID`); bei einer Instanz (Kubernetes) validiert das Ziel das Token selbst |

### SPEC-205 — Testumgebungen der Cloud- und Infrastruktur-Ziele
Je ausgeliefertem Ziel gilt eine reproduzierbare Testumgebung nach SPEC-155 Nr. 3. Eine Emulation belegt
Protokollverhalten und nicht echtes Cloud-Verhalten; der Bericht weist `testEnvironment = EMULATION` und diese
Einordnung aus. Ein Lauf gegen ein echtes Testkonto des Anbieters (Workload-Identität, eigener Geltungsbereich, SPEC-146
Nr. 7 und Nr. 8) ist eine optionale Zusatzprüfung; er ist weder Pflichtcheck noch Ersatz.

| Ziel | Testumgebung | `testEnvironment` |
|---|---|---|
| AWS IAM | `motoserver/moto` (Apache-2.0) als Container mit Digest für den Dienst IAM, davor der eigene dünne Proxy (unten): Er schließt die Lücken nach SPEC-206 Nr. 4 und injiziert Fehler (`Throttling`, `ConcurrentModification`, verzögerte Sichtbarkeit, Teilausfälle) | `EMULATION` |
| AWS IAM Identity Center | `motoserver/moto` (Apache-2.0) als Container mit Digest, davor derselbe dünne Proxy: Er schließt Lücken (UpdateUser, UpdateGroup, Suche über `ExternalId`, Paginierung), bildet den asynchronen Status der Kontozuweisung nach (`IN_PROGRESS` bis `SUCCEEDED` nach konfigurierbarer Verzögerung), soweit die Emulation ihn nicht liefert, und injiziert Fehler (429, verzögerte Sichtbarkeit, Teilausfälle) | `EMULATION` |
| Kubernetes RBAC | Control-Plane-only-Cluster: `kube-apiserver` und `etcd` als Container mit Digest; RBAC wird real durchgesetzt | `INSTANCE` |
| HashiCorp Vault (Policies) | OpenBao (MPL-2.0), Dev-Server als Container mit Digest; die API-Kompatibilität zum unterstützten Vault belegt je Release ein Endpunkt-Abgleich: Für jeden vom Connector genutzten Endpunkt (Entities, Gruppen, Policies lesen und zuordnen, Authentisierung) werden Request- und Response-Felder und Statuscodes von OpenBao mit der API-Dokumentation der unterstützten Vault-Hauptversion verglichen; eine Abweichung ist ein Befund, und der Abgleich steht im Release-Nachweis | `EMULATION` |
| Azure RBAC | Eigener schmaler ARM-Stub für `roleAssignments` und `roleDefinitions` (kleine API-Fläche) | `EMULATION` |
| Google Workspace / Cloud Identity | Kein offizieller Emulator; ein eigener Emulator der Directory API (Benutzer, Gruppen, Mitglieder) mit Authentisierung per Domain-wide Delegation. Generierte Mocks ohne Verhalten genügen nicht | `EMULATION` |

Der vorgeschaltete Proxy der Emulationen validiert das Workload-Identitäts-Token des Connectors (Signatur gegen ein
Fixture-JWKS, Aussteller, Zielgruppe) und weist Aufrufe ohne gültiges Token ab (`CLOUD-E2E-015`); für die Instanz
Kubernetes validiert der API-Server selbst. Die eigenen Stubs, Proxys und Emulatoren (AWS-Proxy für beide AWS-Ziele,
ARM-Stub, Google-Emulator) bauen auf einem gemeinsamen Target-Fake-Rahmen auf: ein Fake-Zielsystem mit Effektjournal und
Fehlerinjektion, das auch das Fake-Zielsystem der Provisionierungsmessung (SPEC-203 Nr. 3) und der übrigen Zielfamilien
stellt.

### SPEC-206 — AWS: genutzte Operationen und Abdeckung der Testumgebung
Gilt für die Ziele `aws-iam` und `aws-identity-center` (SPEC-146). Die Mengen der Operationen sind geschlossen (SPEC-121
Nr. 1): Der Connector ruft keine andere Operation auf (SPEC-137 Nr. 8).
1. **AWS IAM (API `iam`):** Benutzer: `CreateUser`, `GetUser`, `UpdateUser`, `DeleteUser`, `ListUsers`, `TagUser`,
   `ListUserTags`. Gruppen: `CreateGroup`, `GetGroup` (liefert die Mitglieder), `UpdateGroup`, `DeleteGroup`,
   `ListGroups`, `AddUserToGroup`, `RemoveUserFromGroup`. Policy-Zuordnung: `AttachUserPolicy`, `DetachUserPolicy`,
   `ListAttachedUserPolicies`, `AttachGroupPolicy`, `DetachGroupPolicy`, `ListAttachedGroupPolicies`,
   `AttachRolePolicy`, `DetachRolePolicy`, `ListAttachedRolePolicies`. Lesen vorhandener Definitionen: `GetRole`,
   `ListRoles`, `GetPolicy`. Nicht aufgerufen werden Operationen, die Rollen, Policies, Inline-Policies, Trust-Policies,
   Zugangsschlüssel oder Anmeldeprofile anlegen oder ändern (SPEC-146 Nr. 1 und Nr. 4).
2. **Abgleichsmerkmal AWS IAM:** Bei Benutzern das Tag `externalId` (`TagUser`, `ListUserTags`), ohne Tag der `UserName`
   der Abbildung; bei Gruppen der `GroupName` der Abbildung, weil Gruppen keine Tags tragen. Die externe Kennung
   (SPEC-138 Nr. 1) ist `UserId` bzw. `GroupId`. Die Seitengröße ist `TARGET_READ_PAGE_SIZE` (SPEC-160, `MaxItems` und
   `Marker`), das Sichtbarkeitsfenster `TARGET_VISIBILITY_WINDOW` (SPEC-161), weil IAM Änderungen verzögert sichtbar
   machen kann.
3. **AWS IAM Identity Center:** Identity Store: `CreateUser`, `UpdateUser`, `DeleteUser`, `ListUsers`, `CreateGroup`,
   `UpdateGroup`, `DeleteGroup`, `ListGroups`, `GetUserId` und `GetGroupId` (Suche über den alternativen Bezeichner
   `ExternalId`), `CreateGroupMembership`, `DeleteGroupMembership`, `ListGroupMemberships`. SSO-Admin:
   `CreateAccountAssignment`, `DeleteAccountAssignment`, `ListAccountAssignments`,
   `DescribeAccountAssignmentCreationStatus`, `DescribeAccountAssignmentDeletionStatus`, `ListPermissionSets`,
   `DescribePermissionSet`. Das Abgleichsmerkmal ist `ExternalId`; eine Zuweisung gilt erst nach Abschluss ihres Status
   als umgesetzt (CLOUD-E2E-012).
4. **Abdeckung von moto für AWS IAM:** Die Dokumentation der gepinnten moto-Version zum Dienst IAM führt alle
   Operationen aus Nr. 1 als implementiert; der Abdeckungsnachweis (Nr. 5) belegt das je Lauf. Die Dokumentation
   vermerkt, dass `GetGroup` keine Paginierung bietet, und nennt für die übrigen Listen keine Behandlung von `Marker`
   und `MaxItems`; der Proxy liefert Mitglieder und Listen seitenweise nach `TARGET_READ_PAGE_SIZE` und bildet damit das
   Verhalten des Anbieters nach. `ListGroupsForUser` und `ListEntitiesForPolicy` sind laut Dokumentation nicht
   implementiert; der Connector ruft sie nicht auf, die Mitgliedschaft liest er über `GetGroup`.
5. **Abdeckungsnachweis:** Vor den Fällen prüft der Lauf, dass jede Operation aus Nr. 1 und Nr. 3 von der gepinnten
   moto-Version (Digest) beantwortet oder vom Proxy bedient wird; eine Operation ohne Bedienung ist `ERROR` (Exit 2).
   Der Bericht nennt je Operation die Quelle (`MOTO` oder `PROXY`) im Feld `operationCoverage` (SPEC-155 Nr. 4).

### SPEC-154 — JDBC-Integrations-E2E: Szenarien
Je unterstütztem Datenbankprodukt gegen eine reale, isolierte Testdatenbank
([LH-QA-30](lastenheft.md#lh-qa-30--reproduzierbare-datenbank-integrations-e2e)); Secret-Prüfung wie SPEC-151. Das
Journal der Zieldatenbank hält jede abgesetzte Anweisung samt gebundenen Parametern fest.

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
| JDBC-E2E-013 | Eskalation am Ziel (SPEC-212): Mit den Zugangsdaten der technischen Datenbankrolle versucht der Test unmittelbar an der Datenbank, eine Schemaänderung auszuführen, auf eine Tabelle außerhalb der Abbildung zuzugreifen und ein Recht zu vergeben, in einer Testdatenbank mit der Rollenkonfiguration der Pflichtkonfiguration; Gegenprobe mit einer Rolle mit Überschussrechten | Die Datenbank verweigert jeden Versuch (Fehlerklasse „Berechtigung unzureichend“); bei der Gegenprobe gelingt einer, und der Nachweis schlägt fehl (`FAIL`) |

### SPEC-155 — Harness, Gates und Nachweise der Zielfamilien
Die E2E der Zielfamilien sind Anwendungs- und Adapter-Gates wie die Keycloak-E2E (SPEC-097); sie ergänzen Conformance
und Framework-E2E, ersetzen sie nicht, und sie gehören wie diese in die Referenzanwendung (SPEC-090). Die Wirkung des
Lebenszyklus der Identität auf jedes ausgelieferte Ziel prüfen die Szenarien „je Ziel“ aus `LC-E2E-001` bis `LC-E2E-014`
(SPEC-234). Die Embedded Runtime und jedes ausgelieferte Betriebsadapter-Artefakt führen dieselben fachlichen Fixtures
aus; ohne Betriebsadapter-Artefakt entfallen die Läufe gegen einen Betriebsadapter (SPEC-121 Nr. 3).

| Familie | Targets |
|---|---|
| SCIM | `make scim-e2e-embedded`, `make scim-e2e-distributed` |
| LDAP | `make ldap-e2e-embedded`, `make ldap-e2e-distributed` |
| Cloud und Infrastruktur | `make cloud-e2e-embedded`, `make cloud-e2e-distributed` |
| JDBC | `make jdbc-e2e-embedded`, `make jdbc-e2e-distributed` |
| Bericht aller Familien | `make connector-e2e-report` |

1. **Exit-Codes und Status:** Die Exit-Codes folgen SPEC-121 Nr. 4; 0 nur bei vollständigen `PASS`-Nachweisen. Ein
   fehlender oder nicht ausführbarer Test bzw. Runner eines ausgelieferten Connectors blockiert und gilt nie als
   bestanden; ein entfernter Pflichtfall lässt das Gate fehlschlagen. Ein Gate ohne diese Nachweise hat den Status
   `NOT_IMPLEMENTED` (SPEC-090, SPEC-121 Nr. 2).
2. **Nicht ausgelieferter Connector:** SPEC-121 Nr. 5.
3. **Testinstanzen:** Die Zielsysteme sind echte, isolierte Testinstanzen bzw. je Cloud- und Infrastruktur-Ziel
   Testinstanz oder Emulation, ohne produktive Zugangsdaten oder Zielsysteme (SPEC-052). Läuft eine Testinstanz als
   Container, wird die Image-Referenz per Digest fixiert; ein Tag allein ist unzulässig, und weicht der aufgelöste
   Digest vom gepinnten ab, bricht der Lauf mit Exit 2 ab. Die Testinstanzen sind: Keycloak nach SPEC-170; SCIM
   scim2-server nach SPEC-221, LDAP OpenLDAP und JDBC PostgreSQL, jeweils als Container; die Cloud- und
   Infrastruktur-Ziele nach SPEC-205. Produktversion und Digest stehen in der Harness-Konfiguration. Ihre
   TLS-Zertifikate stammen aus der Test-PKI der Harness (SPEC-052 Nr. 1).
4. **Bericht:** JUnit XML und JSON nach SPEC-089, ergänzt um `connectorFamily`, `target` (Ziel bzw. Datenbankprodukt),
   `targetVersion`, `targetImageDigest` (soweit Container), `testEnvironment` (`INSTANCE` oder `EMULATION`; bei
   `EMULATION` weist der Bericht ausdrücklich aus, dass die Emulation Protokollverhalten und nicht echtes
   Cloud-Verhalten belegt), `operationCoverage` (bei AWS, SPEC-206 Nr. 5), `conformance` (bei SCIM, SPEC-221 Nr. 4),
   `connectorDelivery` und `runtimeDelivery` (Abbildungen nach SPEC-089). Der Bericht je Datenbankprodukt (JDBC) und je
   Ziel (Cloud und Infrastruktur) ist getrennt.
   Außerdem führt der Bericht `tlsDeviations`: je Geltungsbereich (global, Zielsystem oder Verbindung ohne Zielsystem,
   SPEC-267 Nr. 11 c)) die wirksamen Abweichungen der TLS-Einstellungen von der Richtlinie (`parameter`, `scope` in der
   Form von `policyChange.scope`, `defaultValue`, `effectiveValue`, `reason`; SPEC-267 Nr. 11); eine gelockerte
   Einstellung ohne Eintrag lässt das Gate fehlschlagen.
5. **Fehlerorakel:** Jedes Szenario prüft Zielzustand, Auftragszustand, Audit und die Abwesenheit von Zugangsdaten; in
   jedem Negativfall wird zusätzlich geprüft, dass keine unautorisierte Zielwirkung eintrat. Ein Negativfall nennt den
   erwarteten `reasonCode` (SPEC-139).
6. **Familienübergreifende Pflichtfälle:** Die folgenden Fälle gelten für jeden ausgelieferten Connector jeder Familie
   einschließlich Keycloak, in der Embedded Runtime und in jedem ausgelieferten Betriebsadapter-Artefakt; Wartezeiten
   und Höchstversuche sind dafür konfigurierbar (SPEC-165, SPEC-166); die Szenarioklasse folgt SPEC-209.

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| PROV-E2E-001 | Der letzte zulässige Versuch (Nr. `PROVISIONING_MAX_ATTEMPTS`) eines Auftrags gelingt gerade noch; in einem zweiten Lauf scheitert er | Erster Lauf: `VERIFIED` ohne Quarantäne; zweiter Lauf: `QUARANTINED` mit `RETRIES_EXHAUSTED`, kein weiterer automatischer Versuch |
| PROV-E2E-002 | Je ein Auftrag, der erfolgreich endet, mit dauerhaftem Fehler endet und durch erschöpfte Wiederholungen in Quarantäne geht; je eine berechtigte Wiederaufnahme und ein Verwerfen | Je Ergebnis genau ein Audit-Ereignis `PROVISIONING_RESULT` mit `VERIFIED`, `PERMANENT_FAILURE` bzw. `QUARANTINED` und je Entscheidung `PROVISIONING_DECISION` mit `RESUMED` bzw. `DISCARDED` (SPEC-123); ohne Zugangsdaten, Attributwerte und Zielantworttexte |
| PROV-E2E-003 | Berechtigte Wiederaufnahme, berechtigtes Verwerfen und nicht berechtigte Entscheidung über einen quarantänierten Auftrag; Sammel-Wiederaufnahme der Aufträge eines Ziels nach Ausfall des Ziels, darunter ein Auftrag mit `PRIVILEGE_EXCEEDED` | Wiederaufnahme: Zähler zurückgesetzt, `RECONCILING`, zuerst der Istzustand gelesen; Verwerfen: `DISCARDED`, kein Zielaufruf; nicht berechtigt: `ACCESS_DENIED`, Auftrag bleibt `QUARANTINED`, `PROVISIONING_DECISION` mit `REJECTED` erfasst; Sammel-Wiederaufnahme: die Aufträge mit `RETRIES_EXHAUSTED` verhalten sich je wie bei einer Einzel-Wiederaufnahme, der Auftrag mit `PRIVILEGE_EXCEEDED` bleibt unberührt |
| PROV-E2E-004 | Worker-Absturz während `IN_PROGRESS` nach gesendetem schreibendem Aufruf (Lease abgelaufen); zweiter Fall: ein Worker mit abgelaufener Lease schreibt nach der Übernahme durch einen zweiten Worker | `RECONCILING`, zuerst der Istzustand gelesen, kein direktes `apply`, keine doppelte fachliche Wirkung; zweiter Fall: der Compare-and-Set des ersten Workers scheitert, sein Ergebnis wird verworfen, er setzt keinen weiteren Zielaufruf ab, und es entsteht genau eine fachliche Wirkung |
| PROV-E2E-005 | Lesende Wiederholungen: Ein Ziel, dessen lesender Aufruf vor dem ersten schreibenden Aufruf dauerhaft temporär scheitert, bis `PROVISIONING_MAX_READ_RETRIES` erschöpft ist; danach berechtigte Wiederaufnahme bei wieder erreichbarem Ziel; zweiter Fall: ein Auftrag, dessen Worker nach der Übernahme mehrfach abstürzt, ohne einen schreibenden Aufruf abzusetzen | Erster Fall: `QUARANTINED` mit `RETRIES_EXHAUSTED`, der Versuchszähler bleibt unverändert (die lesenden Wiederholungen zählen nicht als Versuch); nach der Wiederaufnahme sind beide Zähler zurückgesetzt, ein erster Lesefehler führt nicht sofort wieder in die Quarantäne, und der Auftrag endet `VERIFIED`; zweiter Fall: jeder Lease-Ablauf zählt gegen die lesenden Wiederholungen, und der Auftrag erreicht die Quarantäne |
| PROV-E2E-006 | Drift eines verwalteten Objekts: Nach `VERIFIED` ändert der Test unmittelbar am Ziel ein Attribut der Abbildung und entzieht eine verwaltete Zuordnung; Reconciliation mit `DRIFT_POLICY` `RECONCILE_MANAGED`, in einem zweiten Lauf mit `REPORT_ONLY` (SPEC-182) | `RECONCILE_MANAGED`: die Abweichung ist als `DRIFT_DETECTED` erfasst (SPEC-123), ein neuer Auftrag mit neuer Command-ID führt das Zielobjekt auf den Sollzustand zurück, durch Lesen verifiziert (`VERIFIED`, SPEC-119 Nr. 3); `REPORT_ONLY`: die Abweichung ist erkannt und gemeldet, es entstehen kein Auftrag und kein schreibender Zielaufruf |
| PROV-E2E-007 | Fremdbestand: Im Ziel liegen ein nicht verwaltetes Zielobjekt und an einem verwalteten Objekt eine Zuordnung zu einem Zielobjekt außerhalb der Positivliste; Aufträge an verwaltete Objekte desselben Ziels und eine Reconciliation mit Vollinventar (SPEC-140) | Das nicht verwaltete Objekt und die fremde Zuordnung sind vor und nach dem Lauf gleich (Lesen am Ziel), und das Aufrufjournal der Testinstanz (SEC-21) zeigt keinen schreibenden Aufruf auf sie; die Reconciliation meldet sie als `DRIFT_REPORTED` (SPEC-138 Nr. 6 und Nr. 8) |
| PROV-E2E-008 | Entzug, Deaktivieren und Löschen nach dem Gegenstand des Ziels (SPEC-137 Nr. 10): Entzug einer verwalteten Zuordnung; Sollzustand `DISABLED` eines verwalteten Zielobjekts, wo das Ziel Deaktivieren kennt; Sollzustand `DELETED` mit `allowDelete = true`, wo das Ziel Löschen kennt; je eine Wiederholung desselben Auftrags | Je Operation ist der Zielzustand durch Lesen verifiziert (`VERIFIED`, SPEC-138 Nr. 6); die Wiederholung endet `VERIFIED` ohne weitere Zielwirkung; eine Operation, die der Gegenstand des Ziels nicht vorsieht, ist für dieses Ziel kein Pflichtfall und steht als `notApplicable` mit Begründung im Bericht (SPEC-051) |
| PROV-E2E-009 | Auftrag auf ein nicht verwaltetes Zielobjekt: Ändern außerhalb der Erstübernahme, Deaktivieren und Löschen eines Zielobjekts, das der Connector weder angelegt noch nach der Erstübernahme bestätigt hat; ein Auftrag außerhalb des Geltungsbereichs; danach die Wiederaufnahme eines dieser Aufträge | `QUARANTINED` mit `SCOPE_VIOLATION` vor dem Zielaufruf (SPEC-137 Nr. 8, SPEC-138 Nr. 8), Audit-Ergebnis `PERMANENT_FAILURE`; das Zielobjekt bleibt unverändert, und das Aufrufjournal der Testinstanz zeigt keinen schreibenden Aufruf; die Wiederaufnahme wird mit `PROVISIONING_RESUME_REJECTED` abgewiesen |
| PROV-E2E-010 | Operation ohne Zulassung der Abbildung: ein Auftrag mit dem Sollzustand `DELETED` bei `allowDelete = false`; ein Auftrag mit dem Sollzustand `DISABLED` bei einem Ziel ohne Konvention bzw. ohne `statusColumn`, wo das Ziel nur so deaktiviert; eine Operation außerhalb des Gegenstands des Ziels | `QUARANTINED` mit `MAPPING_VIOLATION` vor dem Zielaufruf (SPEC-137 Nr. 10, SPEC-139), Audit-Ergebnis `PERMANENT_FAILURE`, keine Zielwirkung |
| PROV-E2E-011 | Löschung des Quellobjekts: ein nicht abgeschlossener Auftrag (`PENDING` bzw. `RETRYABLE`) mit Attributwerten des Quellobjekts O (synthetische Personendaten); O wird gelöscht | In derselben Transaktion geht der Auftrag in `DISCARDED`, seine Attributwerte sind entfernt, und `PROVISIONING_DECISION` mit `DISCARDED` und `reasonCode` `SOURCE_OBJECT_DELETED` ist erfasst (SPEC-125); danach kein Zielaufruf für den Auftrag im Aufrufjournal der Testinstanz; ein Payload-Scanner findet die Werte von O in keinem Auftrag |

7. **Fehlerinjektion:** Zwischen dem Connector und jeder Testinstanz sitzt ein Fault-Proxy des Target-Fake-Rahmens
   (SPEC-205), der Verbindungsabbruch (auch nach der Zielwirkung), Latenz bis zum Timeout, Statusinjektion (429 mit
   `Retry-After`, 5xx), Seitenfehler mitten im Lesen und Weiterleitungen erzeugt; er arbeitet auf TCP-Ebene für alle
   Ziele und zusätzlich protokollbewusst für die HTTP-Ziele. Ein Zustand, den weder die Testinstanz noch der Fault-Proxy
   erzeugen kann, ist für dieses Ziel kein Pflichtfall; der Bericht weist ihn mit Begründung als `notApplicable` aus
   (SPEC-051).
8. **Betreiberanleitung:** Je ausgeliefertem Ziel prüft `make operator-guide-check` (SPEC-067) den Abschnitt „Rechte im
   Ziel begrenzen“ mit der Pflichtkonfiguration nach SPEC-212; das Ergebnis steht im Release-Nachweis als
   `operatorGuide`, und ein benanntes Ziel mit `MISSING` lässt das Gate fehlschlagen. Gegenprobe: Eine
   Release-Dokumentation ohne den Abschnitt eines benannten Ziels lässt `make operator-guide-check` fehlschlagen.

### SPEC-156 — Bedrohungsregister der Provisionierungsziele
Die Flüsse DF-07 und DF-11 und die Boundary TB-05 (SPEC-112) decken Lese- und Schreibzugriffe aller Zielfamilien und der
manuellen Entscheidung über quarantänierte Aufträge. Owner, `residualRisk`, `status`, `likelihood`, `impact` und
`reviewDate` sind wie in SPEC-113 belegt; die Einträge sind Quelle der ThreatRecords für SPEC-049.

| ID | STRIDE | Angriffsweg / Asset | Scope | Inhärentes Risiko | Gegenmaßnahme | Negativtest |
|---|---|---|---|---|---|---|
| THR-019 | I | Zugangsdaten des Connectors in Fehlermeldung, Log, Auftrag, Audit oder Bericht, oder an einen nicht zugelassenen Server (etwa über ein LDAP-Referral oder eine HTTP-Weiterleitung) bei DF-07/DF-11; A-03 | Beide | Hoch | Secret-Verwaltung über einen Port, Redaction, Positivliste für Verweise und Weiterleitungen (SPEC-141, SPEC-144) | SEC-14 |
| THR-020 | E | Rechte-Eskalation des Connectors: Zuordnung über seine Rechte hinaus, Selbstzuordnung, Anlage von Rollen oder Policies bei DF-07/DF-11; A-01 | Beide | Kritisch | Positivliste der Zielrollen, keine Definitionsrechte, Geltungsbereich (SPEC-146); zusätzlich die Pflichtkonfiguration „Rechte im Ziel begrenzen“ je Ziel (SPEC-212). Restrisiko: Das System prüft die Konfiguration im Ziel nicht; setzt der Betreiber sie nicht oder unvollständig um, trägt die technische Identität im Ziel mehr Rechte als die Positivliste, und ein kompromittierter oder fehlerhafter Connector kann sie nutzen; Emulationen belegen die Begrenzung nicht (SPEC-205) | SEC-15, KC-E2E-007 |
| THR-021 | T | Injection über Attributwerte in Anweisungen und Filtern des Ziels (SQL bei JDBC, Suchfilter und Distinguished Name bei LDAP, Filter bei SCIM) bei DF-07/DF-11; A-01 | Beide | Hoch | Parametrisierte Anweisungen, Bezeichner nur aus der Abbildung, Maskierung nach Standard (SPEC-148, SPEC-144, SPEC-142) | SEC-16 |
| THR-022 | I/T | Unverschlüsselte oder zurückgestufte Verbindung zum Ziel (Klartext-Rückfall, Weiterleitung auf niedrigere Transportsicherheit) bei DF-07/DF-11; A-03 | Beide | Hoch | Verbindung nur mit erzwungener Transportabsicherung nach dem TLS-Profil (SPEC-267), kein Rückfall (SPEC-141). Restrisiko: Mit der Abweichung `TRANSPORT_TLS_REVOCATION_CHECK = OFF` (SPEC-293) nimmt das System ein widerrufenes Zertifikat der Gegenstelle an; die Abweichung ist begründet, auditiert und in `tlsDeviations` ausgewiesen (SPEC-267 Nr. 11) | SEC-17 |
| THR-023 | E | Nicht berechtigte Wiederaufnahme oder Verwerfen eines quarantänierten Auftrags; A-04 | Beide | Hoch | Deny-by-default für die manuelle Entscheidung, Audit auch der Ablehnung (SPEC-119 Nr. 3, SPEC-123) | SEC-18 |

## 14. Lebenszyklus der Identität

Technische Ausführung von [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
[LH-QA-32](lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) im IAM-Modul `open-iam-identity` (SPEC-110); der
generische BLF-Kern kennt den Lebenszyklus nicht (SPEC-061, `ARCH-NEG-09`). Die Defaults stehen in SPEC-229 bis
SPEC-233, die Schnittstelle in SPEC-228, die Fehlercodes in SPEC-120 und SPEC-129.

### SPEC-224 — Lebenszyklus der Identität: Zustände, Gründe und Übergänge
1. **Datensatz:**
   `IdentityLifecycle { identityId, state, reason?, returnDate?, since, deletionDueAt?, holdTriggeredBy?, version }`.
   `state` ist ein Wert der geschlossenen Menge (SPEC-121 Nr. 1) `ACTIVE`, `DISABLED`, `DELETED`; `reason`
   (`lifecycleReason`) ein Wert der geschlossenen Menge `LEFT`, `TEMPORARY_ABSENCE`, `SECURITY_HOLD`, ohne Freitext und
   ohne weitere Werte (eine Erweiterung ist eine Änderung dieser Spezifikation). `reason` ist bei `DISABLED` Pflicht,
   bei `DELETED` stets `LEFT` (der Zustand entsteht nur daraus) und bei `ACTIVE` ungesetzt. `returnDate` ist ein
   Kalendertag (ISO 8601, `YYYY-MM-DD` in `LIFECYCLE_TIME_ZONE`, SPEC-231) und nur bei `TEMPORARY_ABSENCE` zulässig.
   `since` ist der Zeitpunkt (UTC) des letzten Übergangs, der Zustand oder Grund ändert; `SET_RETURN_DATE` ändert ihn
   nicht. `deletionDueAt` ist nur bei `DISABLED` mit `LEFT` gesetzt:
   `since` plus `LIFECYCLE_DELETION_PERIOD` (SPEC-229) als Vielfaches von 24 Stunden, berechnet beim Übergang und
   gespeichert; eine spätere Änderung der Konfiguration wirkt nur auf spätere Übergänge.
   `holdTriggeredBy { issuer, principalId }` ist nur bei `SECURITY_HOLD` gesetzt: der Principal, der die Sperre
   ausgelöst hat. `version` zählt jeden Übergang einschließlich `SET_RETURN_DATE`.
2. **Besitz und Zugriff:** Den Datensatz besitzt je Identität genau einmal das Modul `open-iam-identity`; er entsteht
   mit der Anlage der Identität im Zustand `ACTIVE` mit `version` 1, in derselben Transaktion. Autoritativer Writer sind
   allein die Use Cases des Ports `IdentityLifecyclePort` (`open-iam-api`) und die Zeitsteuerung (SPEC-226); ein anderer
   Schreibweg wird abgewiesen (SPEC-034, `SEC-11`), und die Operationen eines Regelpakets schreiben ihn nie (SPEC-186
   Nr. 4). Der Regelkatalog liest `lifecycle.state`, nie den Grund. Das Löschen der Identität (SPEC-125) entfernt den
   Datensatz mit der Identität; Audit-Ereignisse tragen nur Kennungen und den codierten Grund (SPEC-227).
3. **Übergänge:** Die Menge ist geschlossen; ein Übergang, der hier nicht steht, wird mit `LIFECYCLE_TRANSITION_INVALID`
   abgelehnt. `now` liefert der Port `Clock` (SPEC-226 Nr. 4).

   | Übergang | Von | Nach | Berechtigung (SPEC-126) | Wirkung |
   |---|---|---|---|---|
   | `DEACTIVATE` | `ACTIVE` | `DISABLED` mit einem der drei Gründe | `identity.lifecycle.deactivate` | `since` = `now`; bei `LEFT`: `deletionDueAt` gesetzt und Entzug der Zuordnungen; bei `TEMPORARY_ABSENCE`: optionales `returnDate`; bei `SECURITY_HOLD`: `holdTriggeredBy` = der auslösende Principal |
   | `CHANGE_REASON` | `DISABLED` mit `TEMPORARY_ABSENCE` | `DISABLED` mit `LEFT` | `identity.lifecycle.deactivate` | `returnDate` entfällt, Entzug der Zuordnungen, `since` = `now`, `deletionDueAt` neu |
   | `CHANGE_REASON` | `DISABLED` mit `TEMPORARY_ABSENCE` | `DISABLED` mit `SECURITY_HOLD` | `identity.lifecycle.deactivate` | `returnDate` entfällt, `since` = `now`, `holdTriggeredBy` = der auslösende Principal |
   | `CHANGE_REASON` | `DISABLED` mit `SECURITY_HOLD` | `DISABLED` mit `LEFT` | `identity.lifecycle.release-hold`, Vier-Augen-Regel (Nr. 4) | wie `TEMPORARY_ABSENCE` nach `LEFT`; `holdTriggeredBy` entfällt |
   | `SET_RETURN_DATE` | `DISABLED` mit `TEMPORARY_ABSENCE` | derselbe Zustand | `identity.lifecycle.deactivate` | setzt, ändert oder entfernt `returnDate`; `since` bleibt |
   | `REACTIVATE` | `DISABLED` mit `LEFT` oder `TEMPORARY_ABSENCE`, oder `DELETED` | `ACTIVE` | `identity.lifecycle.reactivate` | `since` = `now`; `deletionDueAt` und `returnDate` entfallen, die Frist ist abgebrochen |
   | `REACTIVATE` (Aufheben der Sperre) | `DISABLED` mit `SECURITY_HOLD` | `ACTIVE` | `identity.lifecycle.release-hold`, Vier-Augen-Regel (Nr. 4) | wie `REACTIVATE`; `holdTriggeredBy` entfällt |
   | `RETURN_DUE` | `DISABLED` mit `TEMPORARY_ABSENCE` und gesetztem `returnDate` | `ACTIVE` | Auslöser System (SPEC-226) | wie `REACTIVATE` |
   | `DELETE_DUE` | `DISABLED` mit `LEFT` | `DELETED` | Auslöser System (SPEC-226) | `since` = `now`; `deletionDueAt` entfällt; Sollzustand nach SPEC-225 |

   Jeder Wechsel des Grundes, der nicht in einer der drei Zeilen `CHANGE_REASON` steht (auch jeder Wechsel aus `LEFT`
   heraus), setzt zuerst `REACTIVATE` voraus. `REACTIVATE` einer Identität mit `SECURITY_HOLD` wird wie das Aufheben der
   Sperre berechtigt, nicht mit `identity.lifecycle.reactivate`. `returnDate` muss später als der Kalendertag des
   Übergangs oder des Befehls `SET_RETURN_DATE` liegen (`LIFECYCLE_RETURN_DATE_INVALID` sonst, auch bei einem anderen
   Grund als `TEMPORARY_ABSENCE`); ein fehlender, unbekannter oder bei `ACTIVE` gesetzter `reason` ist
   `LIFECYCLE_REASON_INVALID`.
4. **Prüfreihenfolge und Vier-Augen-Regel:** Zuerst der Befehl: Ein `transition`, der kein Befehl des Ports ist
   (`RETURN_DUE`, `DELETE_DUE` oder ein unbekannter Wert, SPEC-228 Anm. 1), ist `LIFECYCLE_TRANSITION_INVALID` ohne
   Berechtigungsprüfung. Danach Berechtigung (SPEC-126, Deny-by-default), erwartete Version
   (`OBJECT_VERSION_CONFLICT`), Zulässigkeit des Übergangs (`LIFECYCLE_TRANSITION_INVALID`), Argumente
   (`LIFECYCLE_REASON_INVALID`, `LIFECYCLE_RETURN_DATE_INVALID`), Vier-Augen-Regel. Die Berechtigung
   `identity.lifecycle.release-hold` teilt die Policy der Installation ausschließlich dem Security Owner und seiner
   benannten Vertretung zu (SPEC-202 Nr. 8). Die Vier-Augen-Regel gilt für jeden Übergang, der eine Sicherheitssperre
   beendet (das Aufheben und `CHANGE_REASON` nach `LEFT`): Sind `(issuer, principalId)` des Befehls und
   `holdTriggeredBy` gleich, wird der Übergang mit `LIFECYCLE_HOLD_RELEASE_REJECTED` abgelehnt. Eine Ablehnung wegen
   fehlender Berechtigung oder wegen der Vier-Augen-Regel bei einer Identität mit `SECURITY_HOLD` wird als
   `LIFECYCLE_CHANGE` mit `REJECTED` erfasst (SPEC-227).
5. **Wirkung im System:** Ein Übergang ist ein Command mit stabiler `commandId` und `expectedVersion`; eine Wiederholung
   mit derselben `commandId` liefert das Ergebnis des ersten Aufrufs ohne zweite Wirkung. In einer Transaktion werden
   gespeichert: der Datensatz mit der neuen `version`, das Ereignis `LIFECYCLE_CHANGE` (SPEC-227), bei einem Übergang
   nach `DISABLED` mit `LEFT` das Löschen aller Rollenzuordnungen der Identität als Relationen (SPEC-125; je Relation
   ein Audit-Ereignis und ein Outbox-Eintrag, mit demselben Auslöser wie der Übergang), das Outbox-Ereignis
   `IdentityLifecycleChanged.v1` (SPEC-228) und die Provisionierungsaufträge nach SPEC-225 Nr. 3. Scheitert ein Teil,
   wird nichts gespeichert. Entzogene Zuordnungen werden bei `REACTIVATE` nicht wiederhergestellt; die Zuordnungen
   ergeben sich neu aus dem Regelkatalog und neuen Zuweisungen.

### SPEC-225 — Sollzustand je Zielkonto aus Zustand und Grund
Technische Ausführung der Wirkung je Grund ([LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität)) auf die
Sollzustandsberechnung der Provisioning-Komponente (SPEC-122) und den Sollzustand `ACTIVE`, `DISABLED`, `DELETED` eines
Zielobjekts mit Lebenszyklus (SPEC-137 Nr. 10).
1. **Eingaben:** Zustand und Grund aus `IdentityLifecycle` (SPEC-224); die Zuordnungen `E` der Identität laut
   Regelkatalog (Entitlements aus Regeln und erhaltenen Zuweisungen); der Bestand verwalteter Konten der Identität je
   Ziel (die Objekte `account` der Identität mit der externen Kennung nach SPEC-138 Nr. 1, SPEC-253 Nr. 10); je Ziel der
   Gegenstand (SPEC-137 Nr. 10) und `allowDelete` der im Auftrag versionierten Abbildung. Die Wirkung von Zustand und
   Grund ist eine feste Festlegung dieser Spezifikation und keine kundenspezifische Entscheidung
   ([LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)); sie ist deshalb
   keine Regel des Katalogs, sondern Teil der Sollzustandsberechnung. Der Katalog liefert `E`.
2. **Ableitung:** Je Ziel mit verwaltetem Konto der Identität und, beim Übergang `REACTIVATE` aus `DELETED`, je Ziel
   nach Nr. 6 gilt:

   | Zustand und Grund | Zuordnungen im Sollzustand | Sollzustand des Kontos | Ziel ohne Deaktivieren |
   |---|---|---|---|
   | `ACTIVE` | `E` | `ACTIVE` | Zuordnungen `E` |
   | `DISABLED` mit `LEFT` | keine (im System entzogen) | `DISABLED` | keine Zuordnung im Ziel |
   | `DISABLED` mit `TEMPORARY_ABSENCE` oder `SECURITY_HOLD` | `E` (im System erhalten) | `DISABLED` | keine Zuordnung im Ziel, solange `DISABLED` |
   | `DELETED` | keine | `DELETED`, wenn der Gegenstand des Ziels das Löschen kennt und `allowDelete = true` gilt, sonst `DISABLED` | keine Zuordnung im Ziel; gelöscht nur nach derselben Bedingung |

   „Ziel ohne Deaktivieren“ sind die Ziele, deren Gegenstand das Deaktivieren nicht kennt (SPEC-137 Nr. 10): LDAP ohne
   `disableConvention`, JDBC `APPLICATION_TABLES` ohne `statusColumn` und die Cloud- und Infrastruktur-Ziele; für sie
   wird `DISABLED` als Entzug aller Zuordnungen im Ziel umgesetzt, und das Konto bzw. die Identität im Ziel bleibt
   bestehen. Bei den übrigen Zielen bleiben die Zuordnungen im Ziel bei `TEMPORARY_ABSENCE` und `SECURITY_HOLD` erhalten
   (SPEC-220 Nr. 5), und bei `LEFT` werden sie mit dem Deaktivieren in einem Auftrag entzogen.
3. **Aufträge:** Jede neue `version` des Datensatzes, die den abgeleiteten Sollzustand eines Ziels ändert, erzeugt für
   jedes Ziel mit verwaltetem Konto der Identität einen Provisionierungsauftrag mit stabiler Command-ID aus
   `(identityId, version, targetId)`; ein Ziel ohne verwaltetes Konto erhält keinen Auftrag, außer beim Übergang
   `REACTIVATE` aus `DELETED` (Nr. 6), und für eine Identität, die nicht `ACTIVE` ist, entsteht kein Auftrag, der ein
   Konto anlegt. Aufträge desselben Paars `(identityId, targetId)` laufen in der Reihenfolge der `version`
   nacheinander: Ein Auftrag beginnt erst, wenn der frühere des Paars `VERIFIED`, `DISCARDED` oder `QUARANTINED` ist.
   - a) Ein Auftrag ist überholt, sobald für sein Paar ein Auftrag mit größerer `version` entstanden ist; den
     Sollzustand des Paars setzt allein der jüngste Auftrag, und ein überholter Auftrag hat nach dem Beginn des
     jüngeren keine Zielwirkung.
   - b) Ab dem Entstehen des jüngeren sendet ein überholter Auftrag keinen schreibenden Aufruf mehr: Die Prüfung vor
     jedem schreibenden Aufruf (Fencing, SPEC-119 Nr. 3) prüft auch, ob der Auftrag überholt ist, und eine
     Wiederaufnahme aus `RETRYABLE` oder `RECONCILING` liest nur noch. Er geht ohne weitere Zielwirkung nach
     `DISCARDED`, erfasst als `PROVISIONING_DECISION` mit `DISCARDED` und `reasonCode` `SUPERSEDED`:
     - (1) in der Transaktion, in der der jüngere entsteht, wenn kein von ihm gesendeter schreibender Aufruf einen
       unbekannten Ausgang hat (`PENDING`, `RETRYABLE` nach einem Fehler ohne Zielwirkung);
     - (2) in `IN_PROGRESS` bei der Prüfung vor dem nächsten schreibenden Aufruf, auch innerhalb eines `apply` mit
       mehreren Aufrufen, wenn kein gesendeter Aufruf einen unbekannten Ausgang hat;
     - (3) in `RECONCILING`, gleich aus welchem Grund er dort ist (unbekannter Ausgang eines gesendeten Aufrufs,
       abweichender Istzustand oder abgelaufene Lease), auch wenn er erst nach dem Entstehen des jüngeren dorthin geht,
       und in `RETRYABLE` aus `RECONCILING`: sobald das Lesen des Istzustands abgeschlossen ist (bei unbekanntem
       Ausgang: sobald es ihn geklärt hat), bei einem Ziel mit verzögerter Sichtbarkeit nach Ablauf des
       Sichtbarkeitsfensters (SPEC-138 Nr. 5), ohne erneutes `apply`; erreicht er vorher die Grenze der lesenden
       Wiederholungen (SPEC-210), geht er nach `QUARANTINED`, und es gilt c).
     - Der jüngere beginnt erst danach. Die Zielwirkung des überholten Auftrags ist damit auf die schreibenden Aufrufe
       begrenzt, die er vor dem Entstehen des jüngeren gesendet hat; ihren Ausgang liest der jüngere im Vorab-Abgleich
       (SPEC-138 Nr. 3).
   - c) Ein überholter Auftrag in `QUARANTINED` bleibt dort; seine Wiederaufnahme, einzeln oder gesammelt, wird
     abgewiesen, und zulässig ist nur das Verwerfen (SPEC-119 Nr. 3 c) und d)). So setzt kein Auftrag nach einem
     jüngeren einen überholten Sollzustand, etwa ein aktives Konto trotz `SECURITY_HOLD` (Prüfung: `LC-E2E-014`).
4. **Löschen und `allowDelete`:** `DELETED` setzt je Ziel voraus, dass der Gegenstand das Löschen kennt (nicht die
   Cloud- und Infrastruktur-Ziele) und `allowDelete = true` gilt; sonst bleibt der Sollzustand `DISABLED` bzw. der
   Entzug, es entsteht kein Löschauftrag, und das Ereignis `LIFECYCLE_CHANGE` des Übergangs `DELETE_DUE` nennt die Ziele
   in `deleteSkippedTargets` (SPEC-227). Ein Löschauftrag ohne `allowDelete` endet nach SPEC-139 mit
   `MAPPING_VIOLATION`, entsteht aus dem Lebenszyklus aber nie.
5. **Connector-Vertrag:** Der Auftrag und der Port `ProvisioningTarget` tragen nur den Sollzustand des Kontos und die
   Zuordnungen, nie Zustand, Grund oder Rückkehrdatum des Lebenszyklus (SPEC-093, SPEC-137); ein Connector-Artefakt hat
   keine Abhängigkeit auf `open-iam-identity` (SPEC-150 Nr. 1; der Modulgraph prüft es, SPEC-076). Der Grund erreicht
   kein Zielsystem (SPEC-227 Nr. 2).
6. **Rückkehr:** Nach `REACTIVATE` vor der Löschung ist der Sollzustand `ACTIVE`, und der Connector aktiviert das
   vorhandene verwaltete Konto (gleiche externe Kennung, kein zweites Konto, SPEC-220 Nr. 5 und die Familienabschnitte);
   `E` ist nach `LEFT` leer, bis der Regelkatalog und neue Zuweisungen sie neu bestimmen. Mit dem verifizierten Löschen
   endet die Verwaltung des Zielobjekts: Das Objekt `account` wird entfernt (SPEC-253 Nr. 10), und die externe
   Kennung wird nicht mehr geführt.
   - a) Beim Übergang `REACTIVATE` aus `DELETED` hat die Identität deshalb in jedem Ziel mit verifiziertem Löschen kein
     verwaltetes Konto. Der Übergang erzeugt in seiner Transaktion (SPEC-224 Nr. 5) für jedes solche ausgelieferte Ziel,
     für das der Sollzustand der Identität (`ACTIVE` mit den Zuordnungen `E` und der Abbildung des Ziels, SPEC-122) ein
     Konto verlangt, einen anlegenden Auftrag mit der Command-ID nach Nr. 3.
   - b) Der Auftrag beginnt mit dem Vorab-Abgleich (SPEC-138 Nr. 3) und legt ein neues Konto mit neuer externer Kennung
     an; ein inzwischen vorhandenes, nicht verwaltetes Zielobjekt mit demselben Abgleichsmerkmal wird nach den Regeln
     der Erstübernahme übernommen (SPEC-138 Nr. 8).
   - c) Ein Ziel, für das der Sollzustand erst nach neuen Zuweisungen ein Konto verlangt, erhält den anlegenden Auftrag
     mit der Änderung, die das bewirkt.
   - d) In einem Ziel, in dem nicht gelöscht wurde (`deleteSkippedTargets`, Nr. 4), bleibt das Konto verwaltet; der
     Übergang erzeugt dort wie bei der Rückkehr vor der Löschung einen Auftrag mit dem Sollzustand `ACTIVE`, der das
     vorhandene Konto aktiviert bzw. (Ziel ohne Deaktivieren) die Zuordnungen `E` setzt, mit derselben externen
     Kennung und ohne anlegenden Auftrag (Prüfung: `LC-E2E-009`).

### SPEC-226 — Zeitgesteuerte Übergänge und Löschfrist
Technische Ausführung der Zeitsteuerung nach [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität) durch die
Zeitsteuerung des Lebenszyklus (Worker, Driving Adapter) im Modul `open-iam-identity`.
1. **Fälligkeit:** `RETURN_DUE` ist fällig, wenn die Identität `DISABLED` mit `TEMPORARY_ABSENCE` und gesetztem
   `returnDate` ist und `now` den Beginn dieses Kalendertags in `LIFECYCLE_TIME_ZONE` (SPEC-231) erreicht oder
   überschritten hat. `DELETE_DUE` ist fällig, wenn die Identität `DISABLED` mit `LEFT` ist und `now` ≥ `deletionDueAt`
   gilt. Fälligkeit ist eine Bedingung (`now` ≥ `dueAt`), kein Zeitfenster: Ein Übergang, der während eines Ausfalls
   fällig wurde, ist beim nächsten Lauf fällig und wird nachgeholt. Für `TEMPORARY_ABSENCE` und `SECURITY_HOLD` gibt es
   keine Fälligkeit zum Löschen, `DELETE_DUE` entsteht nur aus `LEFT`.
2. **Lauf:** Die Zeitsteuerung läuft je Installation im Abstand `LIFECYCLE_DUE_CHECK_INTERVAL` (SPEC-230) und beim
   Start. Je Lauf liest sie die fälligen Identitäten aufsteigend nach `dueAt` und `identityId` in Gruppen von höchstens
   `LIFECYCLE_DUE_BATCH_SIZE` (SPEC-232) und führt jeden Übergang in einer eigenen Transaktion aus (SPEC-224 Nr. 5). Die
   Embedded Runtime betreibt sie als lokalen Worker, die Distributed Runtime in jedem Worker-Replikat; mehrere Läufe
   sind zulässig, weil jeder Übergang per Compare-and-Set auf die `version` des Datensatzes geschrieben wird: Der
   Übergang prüft Zustand und Fälligkeit im Compare-and-Set erneut, und ein Lauf, dessen Compare-and-Set scheitert
   (zwischenzeitliche `REACTIVATE`, ein anderer Lauf), verwirft ihn ohne Wirkung. Eine Wiederholung findet den Zustand
   nicht mehr fällig und erzeugt weder eine Wirkung noch ein zweites Ereignis.
3. **Auslöser:** `actor { issuer = "system", principalId = "lifecycle-scheduler" }`; die Policy-Prüfung (SPEC-126) gilt
   für Principals, nicht für den Auslöser System. `RETURN_DUE` und `DELETE_DUE` sind nur der Zeitsteuerung zugänglich:
   Sie sind keine Befehle des Ports `IdentityLifecyclePort` und keine Operation der REST-Schnittstelle (SPEC-228).
4. **Uhr:** Die Zeitsteuerung nutzt den Port `Clock`; die Tests setzen ihn (SPEC-084, fixierte Uhr, `LC-E2E`,
   SPEC-234). Die Fälligkeit tritt nie vor `dueAt` ein; eine Uhr, die hinter `dueAt` zurückspringt, macht einen bereits
   ausgeführten Übergang nicht rückgängig und führt keinen Übergang vor `dueAt` aus.
5. **Löschfrist:** `LIFECYCLE_DELETION_PERIOD` ist je Installation konfigurierbar (ganze Tage, mindestens 1); ein
   kleinerer, nicht ganzzahliger oder nicht numerischer Wert wird bei der Konfigurationsprüfung mit
   `LIFECYCLE_CONFIGURATION_INVALID` abgewiesen, und die bisherige Konfiguration bleibt wirksam. Die Frist beginnt mit
   `since` des Übergangs nach `DISABLED` mit `LEFT` (`DEACTIVATE` oder `CHANGE_REASON`); `REACTIVATE` bricht sie ab, ein
   erneutes `DEACTIVATE` mit `LEFT` beginnt eine neue.
6. **Nach einem Restore:** Nach `AuditRecovery.recordRestore` und der Wiederanwendung des Löschprotokolls (SPEC-222 Nr.
   5, SPEC-125) führt die Zeitsteuerung `RETURN_DUE` sofort und `DELETE_DUE` erst nach `LIFECYCLE_POST_RESTORE_DELAY`
   (SPEC-233) ab dem Abschluss des Restore aus. Der Aufschub gibt dem Betreiber Zeit, eine im Verlustfenster verlorene
   `REACTIVATE` zu wiederholen, ehe ein Konto wegen des zurückgenommenen Zustands gelöscht wird.
7. **Beobachtung:** Die Metrik `iam.lifecycle.due.age` (Sekunden seit der Fälligkeit des ältesten fälligen, noch nicht
   ausgeführten Übergangs, ohne Attribute; SPEC-130) zeigt den Rückstand; Alarmschwelle ist das Überschreiten des
   zweifachen `LIFECYCLE_DUE_CHECK_INTERVAL`.

### SPEC-227 — Audit, Datenschutz und Fehlerklassen des Lebenszyklus
1. **Audit:** Jeder Übergang einschließlich `SET_RETURN_DATE` und der zeitgesteuerten erzeugt in seiner Transaktion
   genau ein Ereignis `LIFECYCLE_CHANGE` (SPEC-123) mit
   `objectRef { kind = IDENTITY_LIFECYCLE, id = identityId, version }`, `outcome = EXECUTED` und
   `lifecycle { transition, fromState, toState, fromReason?, toReason?, returnDate?, trigger, deleteSkippedTargets? }`.
   `trigger` ist `PRINCIPAL` (der Principal steht in `actor`) oder `SYSTEM_RETURN_DUE` bzw. `SYSTEM_DELETE_DUE` (`actor`
   ist der Auslöser System, SPEC-226 Nr. 3). `deleteSkippedTargets` nennt nur beim Übergang `DELETE_DUE` die
   Zielkennungen (SPEC-121 Nr. 5), in denen das Konto nicht gelöscht wurde (SPEC-225 Nr. 4). Abgelehnte Übergänge einer
   Identität mit `SECURITY_HOLD` (fehlende Berechtigung zum Aufheben, `LIFECYCLE_HOLD_RELEASE_REJECTED`) erzeugen
   dasselbe Ereignis mit `outcome = REJECTED` und dem Fehlercode in `reasonCode`; der Datensatz bleibt unverändert.
   Übrige Ablehnungen protokolliert das Log ohne Grund und ohne Personendaten (SPEC-128). Das Ereignis trägt nur
   Kennungen, die codierten Werte und die Daten des Lebenszyklus, keine Klartext-Personendaten.
2. **Datenschutz:** Der Grund (`lifecycleReason`), der Code des Grundes und das Rückkehrdatum stehen ausschließlich im
   Datensatz (SPEC-224), im Ereignis `LIFECYCLE_CHANGE` und in der Antwort der Schnittstelle an berechtigte Principals;
   `reason` und `returnDate` sind geschützte Attribute (SPEC-126, ohne ausdrückliche Festlegung gilt beim Lesen `HIDE`).
   Sie stehen nicht im Provisionierungsauftrag, in der Abbildung, im Aufruf an ein Zielsystem, im Outbox-Ereignis
   `IdentityLifecycleChanged.v1` (nur `identityId` und `version`), im Log (SPEC-128), in Trace, Metrik und Bericht, in
   einer Fehlerantwort und im Decision Trace. Eine Freitext-Begründung gibt es nicht, auch nicht als Teil eines anderen
   Felds. Die Wirkung (ein deaktiviertes Konto, entzogene Zuordnungen) ist im Ziel sichtbar; der Grund ist es nicht
   (Restrisiko: THR-026). Prüfung: `SEC-21`.
3. **Fehlerklassen:** `LIFECYCLE_TRANSITION_INVALID`, `LIFECYCLE_REASON_INVALID`, `LIFECYCLE_RETURN_DATE_INVALID`,
   `LIFECYCLE_HOLD_RELEASE_REJECTED` und `LIFECYCLE_CONFIGURATION_INVALID` stehen in SPEC-120, die REST-Abbildung in
   SPEC-129; Berechtigung und Version nutzen `ACCESS_DENIED` und `OBJECT_VERSION_CONFLICT`, eine unbekannte Identität
   `OBJECT_NOT_FOUND` (SPEC-126, Existenzaussagen). Ein Fehler lässt Zustand, Zuordnungen und Konten unverändert. Der
   Hinweis zur Behebung (SPEC-129, [LH-QA-31](lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen)) bei
   `LIFECYCLE_REASON_INVALID` verweist auf die Dokumentation der Gründe und nennt weder einen Grund noch seinen Code
   noch den Namen `lifecycleReason`; der Attributpfad der Fehlerantwort ist `reason` (Prüfung: `SEC-21`).

### SPEC-234 — Lebenszyklus-E2E: Szenarien und Gates
Technische Ausführung von [LH-QA-32](lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e). Die Szenarien sind
IAM-spezifische Anwendungs- und Adapter-E2E (SPEC-090) und ergänzen Conformance und Framework-E2E, ersetzen sie nicht.
Jedes Szenario läuft mit denselben Fixtures in der Embedded Runtime und in jedem ausgelieferten Betriebsadapter-Artefakt
(SPEC-121 Nr. 3), mit fixierter und vom Test gesetzter Uhr (SPEC-084, SPEC-226 Nr. 4; keine reale Wartezeit) und gegen
zwei Arten von Zielen: gegen das Fake-Zielsystem mit Effektjournal des Target-Fake-Rahmens (SPEC-205) immer, und je
ausgeliefertem Ziel zusätzlich gegen seine Testinstanz (SPEC-155 Nr. 3). Die Szenarien mit „je Ziel“ laufen für jedes
Ziel, dessen `connectorDelivery` `DELIVERED` ist (SPEC-121 Nr. 5); für ein Ziel mit `NOT_DELIVERED` werden keine
Resultate erwartet. Jedes Szenario prüft Zustand und Grund, Zielzustand durch Lesen, Auftragszustände, Audit (SPEC-227)
und die Abwesenheit des Grundes im Ziel.

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| LC-E2E-001 | Austritt bis Löschung (je Ziel): Identität mit Zuordnungen und verwaltetem Konto; `DEACTIVATE` mit `LEFT`; die Uhr auf `deletionDueAt` minus 1 s, dann auf `deletionDueAt` | Nach `DEACTIVATE`: `DISABLED`/`LEFT`, Rollenzuordnungen im System gelöscht, Konto im Ziel deaktiviert bzw. (Ziel ohne Deaktivieren) die Zuordnungen im Ziel entzogen, durch Lesen verifiziert (`VERIFIED`); vor `deletionDueAt` kein Löschauftrag; danach genau ein `LIFECYCLE_CHANGE` mit `trigger = SYSTEM_DELETE_DUE`, Identität `DELETED` und Konto gelöscht und nicht mehr vorhanden (Ziele mit Gegenstand und `allowDelete`); ein zweiter Lauf der Zeitsteuerung und ein paralleler Lauf erzeugen keine weitere Wirkung |
| LC-E2E-002 | Rückkehr vor Fristablauf (je Ziel): wie 001 bis zum Deaktivieren, dann `REACTIVATE` mit der Uhr auf `deletionDueAt` minus 1 s; danach die Uhr über `deletionDueAt` | `ACTIVE`; dasselbe Konto aktiviert (gleiche externe Kennung, kein zweites Konto); die zuvor entzogenen Zuweisungen sind nicht wiederhergestellt (die Fixture hat keine Regel, die der Identität Zuordnungen ableitet: `E` ist leer, bis neue Zuweisungen erfolgen); die Frist ist abgebrochen, die Zeitsteuerung löscht nichts; erneutes `DEACTIVATE` mit `LEFT` beginnt eine neue Frist |
| LC-E2E-003 | Rückkehr nach Löschung (je Ziel mit Löschen): wie 001 bis `DELETED`, dann `REACTIVATE`; Variante: im Ziel ist inzwischen ein nicht verwaltetes Objekt mit dem Abgleichsmerkmal vorhanden | `ACTIVE`; der Übergang erzeugt je Ziel, dessen Sollzustand ein Konto verlangt, genau einen anlegenden Auftrag (SPEC-225 Nr. 6); neue Konten mit neuer externer Kennung nach dem Vorab-Abgleich; Variante: Erstübernahme, nur die Differenz geschrieben, verwaltet erst nach Verifikation (SPEC-138 Nr. 8) |
| LC-E2E-004 | Beurlaubung mit Rückkehrdatum (je Ziel): `DEACTIVATE` mit `TEMPORARY_ABSENCE` und `returnDate`; die Uhr auf den Beginn des Kalendertags minus 1 s, dann auf den Beginn; danach die Uhr über `LIFECYCLE_DELETION_PERIOD` hinaus (zweiter Lauf ohne Rückkehrdatum) | Während der Beurlaubung Zuordnungen im System erhalten, Konto deaktiviert (Ziel ohne Deaktivieren: Zuordnungen im Ziel entzogen); vor dem Beginn keine Reaktivierung; zum Beginn genau ein `LIFECYCLE_CHANGE` mit `trigger = SYSTEM_RETURN_DUE`, dasselbe Konto aktiviert, die Zuordnungen wieder im Ziel; ohne Rückkehrdatum bleibt die Identität auch nach der Löschfrist `DISABLED`, es wird nie gelöscht |
| LC-E2E-005 | Rückkehrdatum ändern und entfernen: `SET_RETURN_DATE` auf ein späteres Datum, dann entfernen; ein Datum am Tag der Deaktivierung und davor | Das geänderte Datum ersetzt das bisherige; nach dem Entfernen keine automatische Reaktivierung; je Änderung ein Ereignis; ein Datum am Tag oder davor: `LIFECYCLE_RETURN_DATE_INVALID`, Zustand unverändert |
| LC-E2E-006 | Sicherheitssperre (je Ziel): Principal A löst `SECURITY_HOLD` aus; Aufheben durch A mit `identity.lifecycle.release-hold`; Aufheben und `REACTIVATE` durch einen Principal mit nur `identity.lifecycle.reactivate`; Wechsel nach `LEFT` durch A; Aufheben durch Principal B als Security Owner (und als dessen Vertretung); die Uhr über die Löschfrist | A: `LIFECYCLE_HOLD_RELEASE_REJECTED`, Ereignis `REJECTED`, Zustand und Konto unverändert; nur `reactivate`: `ACCESS_DENIED`, Ereignis `REJECTED`; Wechsel durch A: `LIFECYCLE_HOLD_RELEASE_REJECTED`; B: `ACTIVE`, dasselbe Konto aktiviert, die Zuordnungen durchgehend erhalten; eine Sperre wird auch nach der Löschfrist nie gelöscht |
| LC-E2E-007 | Wechsel des Grundes: `TEMPORARY_ABSENCE` mit Rückkehrdatum nach `LEFT`; ein zweiter Lauf nach `SECURITY_HOLD`; `SECURITY_HOLD` nach `LEFT` durch B; unzulässige Wechsel (aus `LEFT`, von `SECURITY_HOLD` nach `TEMPORARY_ABSENCE`, von `TEMPORARY_ABSENCE` auf sich selbst) | Nach `LEFT`: Zuordnungen entzogen, `returnDate` entfällt (die Uhr über das frühere Rückkehrdatum reaktiviert nichts), `deletionDueAt` = Wechsel plus Frist; nach `SECURITY_HOLD`: Zuordnungen erhalten, `holdTriggeredBy` gesetzt; die unzulässigen Wechsel: `LIFECYCLE_TRANSITION_INVALID`, Zustand unverändert |
| LC-E2E-008 | Wiederaktivieren je Ziel: nach `TEMPORARY_ABSENCE` mit Rückkehrdatum und nach manueller `REACTIVATE`, für jedes ausgelieferte Ziel (Keycloak `enabled`, SCIM `active`, LDAP Konvention bzw. Zuordnungen, JDBC `statusColumn`, `LOGIN` bzw. `NOLOGIN` oder Zuordnungen, Cloud- und Infrastruktur-Ziele Zuordnungen) | Der Zielzustand entspricht dem Sollzustand `ACTIVE` durch Lesen, mit derselben externen Kennung; kein zweites Objekt; in einem Ziel ohne Deaktivieren sind die Zuordnungen aus den im System erhaltenen Zuordnungen wiederhergestellt |
| LC-E2E-009 | Ziele ohne Löschen: `LEFT` bei einem Ziel mit `allowDelete = false`, bei einem Ziel, dessen Gegenstand das Löschen nicht kennt (Cloud- und Infrastruktur-Ziele), und bei einem Ziel ohne Deaktivieren (LDAP ohne Konvention, JDBC ohne `statusColumn`, jeweils mit `allowDelete = false`); die Uhr über `deletionDueAt`; danach `REACTIVATE` | Identität `DELETED`; im Ziel bleibt das Konto deaktiviert bzw. die Zuordnung entzogen, es entsteht kein Löschauftrag und kein `MAPPING_VIOLATION`; `deleteSkippedTargets` nennt das Ziel; nach `REACTIVATE` ist dasselbe Konto mit derselben externen Kennung aktiviert bzw. (Ziel ohne Deaktivieren) sind die Zuordnungen `E` gesetzt, ohne anlegenden Auftrag und ohne zweites Konto (SPEC-225 Nr. 6 d)) |
| LC-E2E-010 | Ausfall, Parallelität und Restore: Rückkehrdatum und `deletionDueAt` werden während eines Ausfalls der Zeitsteuerung fällig; zwei Worker-Replikate laufen parallel (Distributed); Restore der Datenhaltung nach SPEC-222 Nr. 5 mit einem Übergang `DELETE_DUE` im Verlustfenster | Nach dem Wiederanlauf beide Übergänge nachgeholt, je genau einmal; parallel genau ein `LIFECYCLE_CHANGE` und ein Auftrag je Ziel (Compare-and-Set); nach dem Restore `RETURN_DUE` sofort und `DELETE_DUE` erst nach `LIFECYCLE_POST_RESTORE_DELAY` |
| LC-E2E-011 | Ungültige Argumente und Übergänge, angefordert von einem Principal mit `identity.lifecycle.deactivate`, `identity.lifecycle.reactivate` und `identity.lifecycle.release-hold`: `DEACTIVATE` ohne `reason`, mit einem Code außerhalb der Menge und mit Freitext als `reason`; `DEACTIVATE` mit `LEFT` bzw. `SECURITY_HOLD` und `returnDate`; `DEACTIVATE` mit `TEMPORARY_ABSENCE` und einem `returnDate` am Tag nach dem Übergang (zulässig); `DEACTIVATE` einer Identität in `DELETED`; eine Anfrage mit `transition = DELETE_DUE` für eine Identität in `ACTIVE` | `LIFECYCLE_REASON_INVALID` bzw. `LIFECYCLE_RETURN_DATE_INVALID` bzw. `LIFECYCLE_TRANSITION_INVALID` (SPEC-120, SPEC-224 Nr. 3 und Nr. 4, SPEC-228); in jedem abgelehnten Fall bleiben Zustand, Zuordnungen und Konten unverändert, es entsteht kein Auftrag und kein `LIFECYCLE_CHANGE` mit `EXECUTED`; das Rückkehrdatum am Folgetag wird angenommen |
| LC-E2E-012 | Konfigurationsprüfung: `LIFECYCLE_DELETION_PERIOD` mit 0, 0,5 und einem nicht numerischen Wert, mit 1 (zulässig, mit einem Austritt und der Uhr auf `deletionDueAt` minus 1 s und auf `deletionDueAt`); `LIFECYCLE_TIME_ZONE` mit einer unbekannten Zeitzone | 0, 0,5, der nicht numerische Wert und die unbekannte Zeitzone: `LIFECYCLE_CONFIGURATION_INVALID` (SPEC-226 Nr. 5, SPEC-229, SPEC-231), die bisherige Konfiguration bleibt wirksam; mit 1 Tag ist `deletionDueAt` einen Tag nach dem Übergang, vor ihm keine Löschung, auf ihm `DELETE_DUE` |
| LC-E2E-013 | Wechsel in die Sicherheitssperre (je Ziel): `DEACTIVATE` mit `TEMPORARY_ABSENCE` und `returnDate`; Principal A wechselt den Grund nach `SECURITY_HOLD`; die Uhr auf den Beginn des früheren Rückkehrdatums und darüber hinaus; Aufheben durch A und durch Principal B als Security Owner | Nach dem Wechsel: `returnDate` entfällt, `holdTriggeredBy` = A, `since` = Zeitpunkt des Wechsels, die Zuordnungen bleiben im System erhalten; zum früheren Rückkehrdatum kein `RETURN_DUE` und kein `LIFECYCLE_CHANGE`, das Konto bleibt deaktiviert (Ziel ohne Deaktivieren: die Zuordnungen bleiben im Ziel entzogen); der Wechsel ist ein `LIFECYCLE_CHANGE` mit `fromReason = TEMPORARY_ABSENCE` und `toReason = SECURITY_HOLD`; Aufheben durch A `LIFECYCLE_HOLD_RELEASE_REJECTED` mit Ereignis `REJECTED`, durch B `ACTIVE` und dasselbe Konto aktiviert |
| LC-E2E-014 | Überholter Auftrag (je Ziel): Das Ziel fällt aus; `REACTIVATE` einer Identität mit `TEMPORARY_ABSENCE` erzeugt O2, der mit `RETRIES_EXHAUSTED` nach `QUARANTINED` geht; das Ziel ist wieder erreichbar; `DEACTIVATE` mit `SECURITY_HOLD` erzeugt O3; danach Einzel- und Sammel-Wiederaufnahme der Aufträge des Ziels durch einen berechtigten Principal; zusätzlich zwei Übergänge kurz nacheinander, sodass der ältere Auftrag beim Entstehen des jüngeren noch `PENDING` ist, und zwei, bei denen er `IN_PROGRESS` vor seinem schreibenden Aufruf bzw. nach einem schreibenden Aufruf mit unbekanntem Ausgang `RECONCILING` ist (gesteuertes Fake-Zielsystem) | O3 endet `VERIFIED`, das Konto ist deaktiviert (Ziel ohne Deaktivieren: die Zuordnungen im Ziel sind entzogen); die Einzel-Wiederaufnahme von O2 wird mit `PROVISIONING_RESUME_REJECTED` abgewiesen, die Sammel-Wiederaufnahme nimmt O2 nicht auf (`REJECTED`), O2 bleibt `QUARANTINED` und lässt sich verwerfen; der noch nicht begonnene ältere Auftrag ist `DISCARDED` mit `reasonCode` `SUPERSEDED` ohne Zielaufruf; der ältere Auftrag in `IN_PROGRESS` sendet keinen schreibenden Aufruf mehr, der in `RECONCILING` liest nur und sendet kein erneutes `apply`, beide enden `DISCARDED` mit `SUPERSEDED`, und der jüngere beginnt erst danach (SPEC-225 Nr. 3 b)); nach dem Entstehen des jüngeren enthält das Effektjournal keinen schreibenden Aufruf eines älteren Auftrags, und nach O3 ist das Konto zu keinem Zeitpunkt aktiv bzw. trägt im Ziel ohne Deaktivieren keine Zuordnung |

Gates: `make lifecycle-e2e-embedded` und `make lifecycle-e2e-distributed` führen die Szenarien aus;
`make lifecycle-e2e-report` validiert Bericht und Abdeckung. Der Bericht (JUnit XML und JSON nach SPEC-089) trägt
zusätzlich `lifecycleCoverage` (Abbildung Zielkennung bzw. `fake` auf die bestandenen Szenario-IDs) und `clock` (die
Uhrenquelle `FIXED`). Die Exit-Codes folgen SPEC-121 Nr. 4; ein fehlender, doppelter, nicht zugeordneter oder nicht
ausführbarer Pflichtfall blockiert und gilt nie als bestanden; ein entfernter Pflichtfall lässt das Gate fehlschlagen
(SPEC-155 Nr. 1). Ohne Betriebsadapter-Artefakt entfällt `make lifecycle-e2e-distributed` und der Bericht weist es als
`NOT_DELIVERED` aus (SPEC-121 Nr. 3). Die Szenarioklasse folgt SPEC-175; `LC-E2E-001` und `LC-E2E-008` gegen die Cloud-
und Infrastruktur-Ziele gehören zur Klasse „verzögert sichtbar“ (SPEC-209). Die Sicherheitsfälle zum Lebenszyklus sind
`SEC-20` bis `SEC-22` (SPEC-057).

## 15. Pseudonymisierung

Technische Ausführung von [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
[LH-QA-33](lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e) im generischen BLF: Die Ports
`Pseudonymizer`, `PseudonymKeyProvider` und `PseudonymVault` liegen in `blf-api`, die Umsetzung (Verfahren, Rückführung,
Läufe) in `blf-security`, der Tresor-Adapter in `blf-persistence-jdbc` (SPEC-107). Die Modulwahl folgt aus den
Abhängigkeitsregeln der Matrix: `blf-security` hängt nur von `blf-api` und `blf-model` ab und braucht allein die
Kryptographie des JDK (`javax.crypto`), die Annotation `@Pseudonymized` gehört in `blf-api` und die Eigenschaft der
Attributdefinition in `blf-model`, und die Fähigkeit hat keinen IAM-Bezug (SPEC-061, `ARCH-NEG-09`); die
Policy-Entscheidungen bleiben beim Policy-Port (SPEC-126). Die Defaults stehen in SPEC-243 bis SPEC-248, die
Schnittstelle in SPEC-252, die Fehlercodes in SPEC-120 und SPEC-129, der Abgleich mit den normativen Quellen in §16.

### SPEC-235 — Pseudonymisierung: Eigenschaft, Wirkungsbereich und Reihenfolge
1. **Eigenschaft:** Jede Attributdefinition (`propertyDefinitions`, SPEC-002) trägt `pseudonymization`, ein Wert der
   geschlossenen Menge (SPEC-121 Nr. 1) `NONE` (Voreinstellung), `DETERMINISTIC` (stabiles Pseudonym,
   [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)) und `TOKENIZED` (rückführbares
   Pseudonym). Der Wert wird am Feld des Typs mit `@Pseudonymized(DETERMINISTIC)` bzw. `@Pseudonymized(TOKENIZED)`
   deklariert (SPEC-253 Nr. 3; ohne Annotation gilt `NONE`) und ist Teil des unveränderlichen Snapshots (SPEC-002);
   welche Attribute pseudonymisiert werden, entscheidet allein die Deklaration im Typmodul. `DETERMINISTIC`
   und `TOKENIZED` sind nur für Attribute des Datentyps Text zulässig und nicht für berechnete Attribute
   (`@Calculated`); eine andere Deklaration wird bei der Registrierung mit `TYPE_REGISTRATION_INVALID` und dem Feldpfad
   abgewiesen (SPEC-253 Nr. 4). Setzt eine Definition einen Wert ungleich `NONE`, ohne dass die Ports nach SPEC-236
   konfiguriert sind, endet der Bootstrap mit `PORT_NOT_CONFIGURED` (SPEC-101).
2. **Kontext:** Der Attributkontext `AttributeContext { installationId, typeId, attributeId }` bestimmt, in welcher
   Domäne ein Pseudonym gilt. Er enthält weder die Schema-Version noch eine Objektkennung: Dasselbe Attribut hat über
   alle Versionen und Objekte denselben Kontext, und derselbe Klartext in zwei Attributen oder zwei Installationen führt
   zu verschiedenen Pseudonymen.
3. **Gespeicherte Form:** Der Wert eines pseudonymisierten Attributs ist in `ObjectInstance.properties` (SPEC-001) ein
   `PseudonymizedValue { form }`, kein Text; die Form ist `D1.<keyId>.<base64url>` (`DETERMINISTIC`) bzw.
   `T1.<base64url>` (`TOKENIZED`) nach SPEC-237. Eine Eingabe ist stets Klartext: Ein Text, der wie eine Form aussieht,
   wird als Klartext pseudonymisiert; eine Form als Eingabe gibt es nur im Migrationslauf (SPEC-241).
4. **Reihenfolge einer Mutation:** Berechtigung (SPEC-126), erwartete Version, Schema-Validierung am Klartext (Datentyp,
   Pflichtangabe, Wertebereich einschließlich der Grenzwerte, Kardinalität; Fehler mit `SCHEMA_VALIDATION_FAILED` und
   Attributpfad ohne Wert), Pseudonymisierung (SPEC-237) samt Gleichheitsformen (Nr. 7), Eindeutigkeit (SPEC-253
   Nr. 6), danach die synchronen Regeln und Invarianten der Engine auf dem Zustand mit den Pseudonymen (SPEC-238),
   schließlich der atomare Commit von Objekt, Gleichheitsformen, Tresoreintrag, Audit, Outbox und Aufträgen (SPEC-026).
   Eine Invariante, die den Klartext prüfen müsste, ist als Wertebereich des Attributs zu formulieren. Ist die
   Pseudonymisierung nicht möglich, scheitert die Mutation mit `PSEUDONYMIZATION_UNAVAILABLE` (fail-closed): kein
   Klartext-Fallback, kein Teilzustand, kein Ereignis, und das Log nennt weder Wert noch Pseudonym (SPEC-128).
5. **Wirkungsbereich:** Der Klartext erscheint nur (a) im Speicher des Aufrufs, bis er pseudonymisiert ist, (b) im
   Speicher einer Rückführung bis zur Ausgabe an den berechtigten Aufrufer bzw. bis zum Ende des Versuchs eines Auftrags
   (SPEC-239), (c) bei `TOKENIZED` im gesiegelten Tresoreintrag (SPEC-236) und (d) im Speicher einer Gruppe der Läufe
   `TOKENIZED_TO_STABLE` und `REKEY_VAULT` bis zu ihrem Commit (SPEC-239 Nr. 7). Nur die Form tragen: der Objektzustand
   samt Gleichheitsformen (Nr. 7) und jede Version der Versionshistorie, die Payloads der Outbox-Ereignisse (SPEC-003,
   SPEC-020), die persistierten Provisionierungsaufträge (SPEC-119 Nr. 3), jeder Export und jedes Replay. Als Export
   gilt jede Ausgabe eines Objektzustands außerhalb des berechtigten Lesepfads (SPEC-126), etwa der kanonische Zustand
   der Konformitäts- und E2E-Läufe (SPEC-028, SPEC-089), Berichte und Sicherungen der Persistenz; eine Export-Funktion
   für Anwender gibt es nicht. Testdaten sind synthetisch und werden im Lauf pseudonymisiert (SPEC-052); Ergebnisse,
   Berichte und Replays tragen nur Formen. Audit-Ereignisse, Logs, Spans, Metriken, Decision Traces (auch die Erklärung
   einer Entscheidung,
   [LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)) und
   Fehlerantworten tragen den Wert eines pseudonymisierten Attributs weder als Klartext noch als Form (SPEC-123,
   SPEC-128, SPEC-029, SPEC-131).
6. **Kanonisierung für den Paritätsvergleich:** Der kanonische Zustand (SPEC-028) trägt `DETERMINISTIC`-Formen
   unverändert (sie sind je Schlüssel in jeder Runtime gleich); `TOKENIZED`-Formen ersetzt er je Attributkontext durch
   Platzhalter in der Reihenfolge ihres ersten Auftretens im sortierten Zustand, sodass gleiche Formen gleiche
   Platzhalter erhalten und die Gleichheitsstruktur erhalten bleibt, der Zufallswert nicht verglichen wird.
7. **Gleichheitsformen eines stabilen Attributs:** Zu jedem Wert eines `DETERMINISTIC`-Attributs speichert das
   Framework neben der Form im Objektzustand (Nr. 3, gebildet unter dem aktiven Schlüssel) die Gleichheitsformen: die
   Form desselben Klartexts unter jedem lesbaren `MAC`-Schlüssel (SPEC-236 Nr. 3), gebildet mit `equalityForms` und in
   der Transaktion der Mutation gespeichert (SPEC-256 Nr. 10). Die Form im Objektzustand ist stets eine von ihnen.
   - a) Eine Mutation, die den Wert setzt, ersetzt die Gleichheitsformen des Objekts für dieses Attribut, eine Mutation,
     die ihn entfernt, entfernt sie; eine Mutation, die das Attribut nicht nennt, hat den Klartext nicht und lässt sie
     unverändert.
   - b) Die Gleichheitsauswahl (SPEC-238 Nr. 3), der Vergleich `eq` bzw. `ne` in Regeln (SPEC-238 Nr. 1) und die
     Eindeutigkeit (SPEC-253 Nr. 6) prüfen gegen die Gleichheitsformen, nicht gegen die Form im Objektzustand.
   - c) Formen unter einem neuen Schlüssel entstehen nur, wo der Klartext vorliegt: in einer Mutation, die den Wert
     setzt, und in den Läufen `MIGRATE_TO_PSEUDONYM` und `TOKENIZED_TO_STABLE` (SPEC-241 Nr. 3), die je Gruppe unter
     den dann lesbaren Schlüsseln bilden. Einen Lauf, der einem Bestandsobjekt ohne Klartext Formen ergänzt, gibt es
     nicht: Ein Bestandsobjekt trägt bis zu einer solchen Mutation nur die Gleichheitsformen der früheren Schlüssel,
     bleibt über sie gültig und auffindbar und nimmt an der Eindeutigkeit teil, solange einer dieser Schlüssel lesbar
     ist ([LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c)).
   - d) Mit der Vernichtung eines Schlüssels entfallen seine Gleichheitsformen (SPEC-240 Nr. 3). Ein Objekt ohne
     Gleichheitsform unter einem lesbaren Schlüssel findet die Auswahl nicht mehr, und es nimmt an der Eindeutigkeit
     nicht mehr teil: Ein weiteres Objekt mit seinem Klartext wird danach angenommen.

### SPEC-236 — Pseudonymizer, Schlüsselbestand und Tresor
1. **Ports:**

   ```text
   Pseudonymizer {
     pseudonymize(context, method, clear): PseudonymizedValue,
     equalityForms(context, method, clear): List<PseudonymizedValue>, reidentify(context, value): ClearValue,
     release(context, values)
   }
   ```

   `pseudonymize` und `release` laufen in der `UnitOfWork` des Aufrufers (SPEC-026), sodass ein Tresoreintrag atomar mit
   der Mutation entsteht und bei Rollback verschwindet. Bei `DETERMINISTIC` bildet die Mutation mit `equalityForms`
   zugleich die Gleichheitsformen des Werts (SPEC-235 Nr. 7), aus demselben Schlüsselbestand wie die Form von
   `pseudonymize`.

   ```text
   PseudonymKeyProvider {
     activeKeyId(purpose), keyState(keyId), mac(keyId, input), seal(keyId, plaintext, aad), open(keyId, sealed, aad),
     randomBytes(n)
   }
   ```

   `PseudonymKeyProvider` ist der Port, über den das Framework die Schlüssel bezieht: Schlüsselmaterial verlässt die
   Verwahrung hinter dem Port nicht, das Framework ruft nur diese Operationen auf; wie die Schlüssel verwahrt sind, legt
   das Framework nicht fest.
   `randomBytes` liefert Zufall eines Generators der Klassen DRG.3, DRG.4, DRT.1, PTG.3 oder NTG.1 nach AIS 20/31 (BSI
   TR-02102-1 Kapitel 8; Abgleich SPEC-251 Nr. 13); die Klasse weist der Betreiber für seine Plattform nach.
   `purpose` ist `MAC` oder `VAULT`; beide Zwecke nutzen verschiedene Schlüssel, und kein Pseudonymisierungsschlüssel
   ist zugleich ein Signaturschlüssel (SPEC-207). `PseudonymVault { find, get, insert, addRef, release }` ist der Driven
   Port des Tresors; der Tresor-Adapter liegt in `blf-persistence-jdbc` in derselben transaktionalen Datenhaltung der
   Installation (SPEC-187 Nr. 2), in einem eigenen Schema mit eigener Datenbankrolle, die der Objektspeicher nicht
   besitzt.
2. **Tresoreintrag:** `VaultEntry { context, token, lookupKeyId, lookupMac, sealKeyId, sealed, refCount }`. Eindeutig
   sind `(context, token)` und `(context, lookupKeyId, lookupMac)`. `sealed` ist die Siegelung des Klartexts nach
   `PSEUDONYM_VAULT_CIPHER` (SPEC-246) mit den zusätzlichen authentisierten Daten `context` und `token`. `refCount`
   zählt die gespeicherten Objektversionen, die das Token tragen; ein Eintrag mit `refCount` 0 wird entfernt (SPEC-240
   Nr. 1). Der Tresor ist die Ablage zur Rückführung, getrennt vom Objektzustand; er hält den Klartext nur gesiegelt
   (verschlüsselt) und trägt nie einen Klartext.
3. **Schlüsselzustand:**
   `PseudonymKeyState { keyId, purpose, validFrom, retiredAt?, revokedAt?, compromisedFrom?, destroyedAt? }`; `keyId`
   ist ein Bezeichner aus `[A-Za-z0-9_-]` mit 1 bis 64 Zeichen. Je Zweck ist genau ein Schlüssel aktiv (`activeKeyId`)
   und bildet neue Pseudonyme und Siegelungen; ein Schlüssel mit `revokedAt` oder `compromisedFrom` ist nie aktiv. Ein
   Schlüssel mit `retiredAt` bildet nichts Neues, bleibt aber lesbar: Seine Pseudonyme und Siegelungen gelten weiter.
   - a) `MAC`: Lesbar ist jeder über den Port verfügbare Schlüssel ohne `destroyedAt`, auch mit `revokedAt` oder
     `compromisedFrom`; `equalityForms` bildet je lesbarem `MAC`-Schlüssel eine Form, und Gleichheit und Eindeutigkeit
     gelten über alle lesbaren Schlüssel, solange der Schlüssel verfügbar ist
     ([LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c)). Widerruf und
     Kompromittierung beenden nur, dass der Schlüssel aktiv sein kann. Restrisiko: Unter einem kompromittierten
     `MAC`-Schlüssel gebildete Formen kann der Angreifer für Kandidatenwerte bestätigen; die Abhilfe ist die
     Vernichtung (SPEC-240 Nr. 3), mit der Gleichheit und Eindeutigkeit gegenüber seinen Formen enden (THR-030).
   - b) `VAULT`: Lesbar sind der aktive und die ruhenden Schlüssel; ein Schlüssel mit `revokedAt` oder
     `compromisedFrom` öffnet nur noch im Lauf `REKEY_VAULT` (SPEC-241 Nr. 3).
   - c) Ein Schlüssel mit `destroyedAt` ist nicht mehr nutzbar (SPEC-240 Nr. 3). Mehrere Schlüssel gelten
     nebeneinander; das Framework nutzt einen Schlüssel nach a) und b), solange er über den Port verfügbar ist
     (Verwahrung bis zur Vernichtung: SPEC-202 Nr. 9).
4. **Schlüsselereignisse:** Jede Änderung des Schlüsselzustands (Einführung, Ruhestellung, Widerruf, Kompromittierung,
   Vernichtung) meldet der Port `PseudonymKeyProvider`; das Framework erfasst sie als Ereignis
   `PSEUDONYM_KEY_CHANGE` (`objectRef { kind = PSEUDONYM_KEY, id = keyId }`, `outcome = EXECUTED`, `reasonCode` = die
   Art der Änderung `INTRODUCED`, `RETIRED`, `REVOKED`, `COMPROMISED` oder `DESTROYED`, SPEC-123); es trägt nie
   Schlüsselmaterial.
5. **Verfügbarkeit:** Ist `activeKeyId` nicht bestimmbar (auch wenn der Provider einen Schlüssel mit `revokedAt`,
   `compromisedFrom` oder `destroyedAt` als aktiv nennt), ein Aufruf des Providers oder des Tresors fehlgeschlagen oder
   die Siegelungsgrenze nach SPEC-246 erreicht, endet die Operation mit `PSEUDONYMIZATION_UNAVAILABLE`; die Mutation
   scheitert vollständig (SPEC-235 Nr. 4). Der Provider und der Tresor-Adapter bestehen die Port-Contract-Fixtures
   (SPEC-078), einschließlich dieser Fehlerfälle.
6. **Konfiguration:** Ein Wert von `REIDENTIFICATION_GRANT_TTL` außerhalb von 1 Minute bis 24 Stunden wird bei der
   Konfigurationsprüfung mit `PSEUDONYMIZATION_CONFIGURATION_INVALID` abgewiesen, und die bisherige Konfiguration bleibt
   wirksam.

### SPEC-237 — Verfahren: stabiles und rückführbares Pseudonym
1. **Normalisierung:** Ein Klartext wird in Unicode-Normalform NFC und als UTF-8 verarbeitet; es gibt kein Kürzen von
   Leerraum und keine Groß-/Kleinschreibungs-Faltung. Zwei Klartexte sind gleich, wenn ihre NFC-Folgen gleich sind.
2. **Kodierung der Eingabe:** `LP(x)` ist die Länge von `x` in Bytes als 32-Bit-Zahl (Big Endian) gefolgt von `x`. Die
   Eingabe des MAC ist
   `LP("open-iam/pseudonym/v1") ‖ LP(label) ‖ LP(installationId) ‖ LP(typeId) ‖ LP(attributeId) ‖ LP(klartext)`; `label`
   ist `D` für ein stabiles Pseudonym und `L` für den Suchschlüssel des Tresors, sodass beide Werte nie übereinstimmen.
3. **`DETERMINISTIC`:** `mac = HMAC-SHA-256(key, eingabe(label = D))` nach `PSEUDONYM_MAC` (SPEC-243), ungekürzt, mit
   dem aktiven `MAC`-Schlüssel; die Form ist `D1.<keyId>.<base64url(mac)>` ohne Auffüllzeichen. Derselbe Klartext,
   Kontext und Schlüssel ergibt dieselbe Form; ohne den Schlüssel ist weder der Klartext ermittelbar noch eine Form für
   einen Kandidatenwert berechenbar. Rückführbar ist die Form nicht (`REIDENTIFICATION_NOT_POSSIBLE`). `equalityForms`
   liefert je lesbarem `MAC`-Schlüssel die Form des Werts; gespeichert sind das die Gleichheitsformen (SPEC-235 Nr. 7).
4. **`TOKENIZED`:** `lookupMac = HMAC-SHA-256(key, eingabe(label = L))` mit dem aktiven `MAC`-Schlüssel. Existiert im
   Tresor ein Eintrag zu `(context, lookupKeyId, lookupMac)` für einen lesbaren `MAC`-Schlüssel, wird sein Token
   wiederverwendet (`addRef`); sonst entsteht ein Token aus `PSEUDONYM_TOKEN_BITS` (SPEC-245) Zufallsbits aus
   `randomBytes`, der Klartext wird nach `PSEUDONYM_VAULT_CIPHER` gesiegelt (`seal`), und der Eintrag wird eingefügt;
   bei einer Kollision von `(context, token)` wird ein neues Token gezogen. Verletzt das Einfügen die Eindeutigkeit von
   `(context, lookupKeyId, lookupMac)`, weil eine parallele Mutation denselben Klartext eingefügt hat, wird die Mutation
   ohne Teilzustand zurückgerollt und einmal wiederholt; die Wiederholung findet den Eintrag und verwendet sein Token
   (`addRef`), und scheitert auch sie, endet die Mutation mit `PSEUDONYMIZATION_UNAVAILABLE`. Die Form ist
   `T1.<base64url(token)>` und enthält weder Klartext noch Ableitung davon. Derselbe Klartext im selben Kontext ergibt
   dieselbe Form (die Gleichheitsabfrage und die Gleichheit in Regeln beruhen darauf); `equalityForms` liefert die Form
   eines vorhandenen Eintrags oder keine, und legt nie einen Eintrag an.
5. **Rückführung:** `reidentify` ist nur für `T1`-Formen möglich: Der Tresoreintrag wird gelesen und mit `open` unter
   `sealKeyId` geöffnet; fehlt der Eintrag oder ist der Schlüssel vernichtet, ist die Rückführung
   `REIDENTIFICATION_NOT_POSSIBLE`.
6. **Zufall:** Token und Initialisierungsvektoren stammen aus dem kryptographischen Zufallszahlengenerator hinter dem
   Port (`randomBytes`); das Framework verwendet keine eigene Zufallsquelle.

### SPEC-238 — Regeln und Abfragen auf pseudonymisierten Attributen
Die Menge ist geschlossen (SPEC-121 Nr. 1); was hier nicht steht, ist nicht erlaubt.
1. **In Regeln und berechneten Attributen:** Der Wert eines Attributs mit `pseudonymization` ungleich `NONE` ist nur als
   `exists`, `isNull` und als Vergleich `eq` bzw. `ne` mit einem Wert desselben Attributs (gleicher `AttributeContext`)
   zulässig; jede andere Verwendung (jede Ausdrucksfunktion, jeder andere Operator, der Vergleich mit einem
   Text-Literal, die Eingabe eines berechneten Attributs, die Ausgabe in `DECIDE` oder `REQUEST_ACTION`) wird bei der
   Veröffentlichung mit `RULE_PACKAGE_REJECTED` und dem Ausdruckspfad abgewiesen (SPEC-186). Zwei `DETERMINISTIC`-Werte
   vergleicht die Engine über ihre Gleichheitsformen (SPEC-235 Nr. 7): gleich, wenn sie unter einem lesbaren Schlüssel
   dieselbe Form tragen, ungleich, wenn sie unter einem gemeinsamen lesbaren Schlüssel verschiedene tragen; ohne
   gemeinsamen lesbaren Schlüssel (nach der Vernichtung eines Schlüssels) ist der Vergleich nicht entscheidbar und ein
   Auswertungsfehler `EVALUATION_ERROR` ohne Mutation. Die Positivliste der Ausdrucksfunktionen wird dadurch nicht
   erweitert (SPEC-186 Nr. 5).
2. **Abfragen:** Eine Auswahl von Objekten nach dem Wert eines pseudonymisierten Attributs ist nur als
   Gleichheit zulässig, mit den Formen aus `equalityForms` (SPEC-236 Nr. 1), bei `DETERMINISTIC` gesucht in den
   Gleichheitsformen (SPEC-235 Nr. 7), bei `TOKENIZED` in der Spalte des Attributs; Bereichs-, Teiltext-, Muster-,
   `LIKE`- und Sortier-Operationen auf der Form werden mit `PSEUDONYM_QUERY_UNSUPPORTED` abgewiesen. Ein
   Persistenzadapter indiziert nur die Form, keinen Klartext, und bietet für sie keine Ordnung an.
3. **Gleichheitsauswahl:** Die Auswahl nach einem Attributwert ist die Operation
   `findByAttribute(AttributeQuery): ObjectPage` des Driving Ports (Signatur: SPEC-025; SPEC-033) bzw. `GET /v1/objects`
   (SPEC-287); sie liefert Kennung und `version` der Objekte des Typs, deren Attribut gleich `value` ist. Zugesagt ist
   sie für pseudonymisierte Attribute und für Attribute mit `@Indexed` oder `@Unique` (SPEC-253 Nr. 3), für die ein
   Index besteht (SPEC-256 Nr. 4); für jedes andere Attribut weist das Framework sie in Schritt (4) von c) mit
   `QUERY_ATTRIBUTE_NOT_INDEXED` (SPEC-292) ab.
   - a) Bei einem pseudonymisierten Attribut ist `value` Klartext; die Auswahl sucht mit den Formen aus `equalityForms`
     über alle lesbaren Schlüssel nach Nr. 2, findet damit bei `DETERMINISTIC` auch die Objekte, die nur Formen unter
     einem früheren lesbaren Schlüssel tragen, legt keinen Tresoreintrag an, und weder Klartext noch Form erscheinen in
     Antwort, Log oder Trace.
   - b) Die Operation kennt nur die Gleichheit. Eine Anfrage, die einen Bereich, einen Teiltext, ein Muster oder eine
     Sortierung verlangt (Parameter `from`, `to`, `prefix`, `contains`, `pattern` oder `sort`), wird für ein
     pseudonymisiertes Attribut mit `PSEUDONYM_QUERY_UNSUPPORTED` und für jedes andere Attribut mit
     `SCHEMA_VALIDATION_FAILED` abgewiesen.
   - c) **Prüfreihenfolge** (die einzige Festlegung der Reihenfolge der Codes dieser Operation; SPEC-288, SPEC-292 und
     `SEC-29` verweisen hierher), Policy nach SPEC-126: (1) ohne Leseberechtigung für den Typ `ACCESS_DENIED`; (2) ist
     das Attribut für den Principal nicht bei jedem Objekt des Typs lesbar, das er lesen darf, `ACCESS_DENIED`: ein
     geschütztes Attribut oder eine Attributregel ohne Leseerlaubnis, auch eine Attributregel, die die Policy je Objekt
     entscheidet und die das Lesen bei einem dieser Objekte nicht erlaubt (fail-closed), gleich ob für das Attribut
     `HIDE`, `DENY` oder keine Festlegung gilt, ob ein Treffer besteht und ob es einen Index hat; eine `attributeId`,
     die der Typ nicht deklariert, ist nach Deny-by-default nicht lesbar und endet ebenso; (3) die Abfrageart nach b);
     (4) ein Attribut ohne Zusage nach Nr. 3 `QUERY_ATTRIBUTE_NOT_INDEXED`, danach ein `value`, der nicht zum Datentyp
     des Attributs passt, ein `cursor`, der nicht die Form einer Kennung hat, und ein `limit` außerhalb von SPEC-288
     `SCHEMA_VALIDATION_FAILED`; (5) die Auswahl, in der ein Objekt, das der Principal nicht lesen darf (Objektregel),
     nicht erscheint. Die Treffer folgen aufsteigend nach Kennung in Seiten von höchstens `limit`
     lesbaren Treffern (SPEC-288); `nextCursor` ist die Kennung des letzten gelieferten Treffers und steht nur, wenn ein
     weiterer lesbarer Treffer folgt. Nicht lesbare Objekte zählen weder gegen `limit` noch gehen sie in den Cursor ein
     (Prüfung: `SEC-29`).
   - d) Die Eindeutigkeit (SPEC-253 Nr. 6) ist keine Auswahl und legt den Klartext nicht offen.

### SPEC-239 — Rückführung
1. **Berechtigungen** (SPEC-126, Deny-by-default; die Besetzung führt die Policy der Installation, SPEC-202 Nr. 9):
   `pseudonym.reidentify.request` (Anforderung und Ausführung), `pseudonym.reidentify.approve` (Freigabe) und
   `pseudonym.reidentify.target` (nur der Systemkontext der Provisionierung, Nr. 2); die Läufe `TOKENIZED_TO_STABLE`
   und `REKEY_VAULT` brauchen sie nicht, was sie trägt, steht in Nr. 7 a). Zusätzlich muss die Policy dem
   anfordernden Principal das Lesen des Attributs erlauben. Die Berechtigungen sind getrennt: Wer anfordert, hat nicht
   zugleich zwingend die Freigabe, und die Freigabe durch denselben Principal ist verboten (Nr. 3).
2. **Pfad des Auftrags:** Die Provisioning-Komponente (`open-iam-provisioning`, SPEC-110) löst die Formen der
   `TOKENIZED`-Attribute, die die versionierte Abbildung des Auftrags nennt, je Versuch unmittelbar vor dem ersten
   Zielaufruf im Systemkontext `issuer = "system"`, `principalId = "provisioning-worker"` auf, hält den Klartext nur im
   Speicher des Versuchs (Vorab-Abgleich, `apply`, Verifikation und Drift-Abgleich desselben Versuchs) und übergibt ihn
   dem Connector; der Connector hat weder Schlüssel noch Tresor (SPEC-150 Nr. 1, `ARCH-NEG-11`). Der Klartext steht nie
   im Auftrag, im Log oder im Nachweis des Zielzustands. Nennt die Abbildung ein Attribut nicht, ist es nicht
   rückführbar (`DETERMINISTIC`), oder verweigert die Policy dem Systemkontext `pseudonym.reidentify.target`, endet der
   Auftrag vor dem Zielaufruf dauerhaft mit `MAPPING_VIOLATION` (SPEC-139), und das Ereignis `REIDENTIFICATION` mit
   `REJECTED` hält `REIDENTIFICATION_DENIED` fest. Ist `PSEUDONYMIZATION_UNAVAILABLE` die Ursache, ist der Fehler
   temporär ohne Zielwirkung (`RETRYABLE`, SPEC-119 Nr. 3) und zählt gegen `PROVISIONING_MAX_READ_RETRIES` (SPEC-210).
3. **Anforderung mit Freigabe:**

   ```text
   ReidentificationGrant {
     grantId, objectRef { typeId, id }, attributeIds, purpose, requestedBy { issuer, principalId }, approvedBy?, status,
     requestedAt, approvedAt?, expiresAt?, usedAt?
   }
   ```

   - a) `status` ist ein Wert der geschlossenen Menge `REQUESTED`, `APPROVED`, `REJECTED`, `USED`, `EXPIRED`; zulässig
     sind `REQUESTED → APPROVED`, `REQUESTED → REJECTED`, `APPROVED → USED` und der Übergang nach `EXPIRED` aus
     `REQUESTED` und `APPROVED`, wenn `expiresAt` verstrichen ist (bei `REQUESTED` ist es `requestedAt` plus
     `REIDENTIFICATION_GRANT_TTL`, nach der Freigabe `approvedAt` plus `REIDENTIFICATION_GRANT_TTL`; SPEC-247).
   - b) Eine Freigabe gilt für genau ein Objekt und nennt dessen Attribute; `purpose` ist ein Code der geschlossenen
     Menge `DATA_SUBJECT_REQUEST`, `SECURITY_INCIDENT`, `LEGAL_OBLIGATION`, `OPERATIONAL_SUPPORT` ohne Freitext.
   - c) Die Prüfreihenfolge der Freigabe ist Berechtigung, Zustand und Frist (`REIDENTIFICATION_GRANT_INVALID`),
     Vier-Augen-Regel: Sind `(issuer, principalId)` der Freigabe und `requestedBy` gleich, wird die Freigabe mit
     `REIDENTIFICATION_DENIED` abgewiesen.
   - d) Die Ausführung (`execute`) gelingt nur für `requestedBy` bei `APPROVED` vor `expiresAt`, setzt `USED` per
     Compare-and-Set auf den Zustand `APPROVED` und liefert den Klartext genau einmal; eine Wiederholung liefert
     `REIDENTIFICATION_GRANT_INVALID`.
   - e) Der Klartext erscheint nur in der Antwort der Ausführung, die weder geloggt noch getraced noch im Nachweis
     gespeichert wird (SPEC-128).
4. **Abweisungen:** Ohne Berechtigung `ACCESS_DENIED` (SPEC-126, Existenzaussagen: für ein nicht lesbares Objekt
   `ACCESS_DENIED`); ein stabiles Attribut, ein vernichteter Schlüssel oder ein fehlender Tresoreintrag
   `REIDENTIFICATION_NOT_POSSIBLE`; ein Attribut außerhalb der Freigabe oder eine Freigabe für ein anderes Objekt
   `REIDENTIFICATION_DENIED`. Jede Abweisung lässt Zustand und Freigabe unverändert, außer der Zustand `EXPIRED`.
5. **Audit:** Jede Phase erzeugt in ihrer Transaktion genau ein Ereignis `REIDENTIFICATION` (SPEC-123) mit `objectRef`
   des Objekts (Anforderung, Freigabe, Ausführung) bzw. des Provisionierungsauftrags (Pfad des Auftrags) bzw. des Laufs
   (Nr. 7), `outcome`
   `EXECUTED` bzw. `REJECTED` und `reidentification { phase, purpose, attributeIds, grantId?, objectCount? }`; `phase`
   ist `REQUESTED`, `APPROVED`, `REJECTED`, `EXECUTED`, `TARGET_APPLY` oder `MIGRATION` (Nr. 7), `purpose` bei
   `TARGET_APPLY` `TARGET_APPLY` und bei `MIGRATION` `MIGRATION`, `objectCount` nur bei `MIGRATION`;
   `reasonCode` nennt bei `REJECTED` den Fehlercode. Das Ereignis trägt keinen Klartext und kein Pseudonym;
   `attributeIds` sind Attributkennungen. Ablehnungen wegen fehlender Berechtigung werden als `REJECTED` erfasst.
6. **Begrenzung:** Eine Freigabe deckt ein Objekt; eine Rückführung vieler Objekte verlangt eine Freigabe je Objekt. Die
   Metrik `blf.reidentification.count` (Attribut `purpose`, ohne Kennungen, SPEC-130) zeigt die Rate als Grundlage
   eines Alarms bei ungewöhnlichem Anstieg (THR-029).
7. **Rückführung in den Läufen `TOKENIZED_TO_STABLE` und `REKEY_VAULT`:** Diese Läufe (SPEC-241 Nr. 3) sind der dritte
   und der vierte berechtigte Empfänger des Klartexts
   ([LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), Rückführung). Ein solcher Lauf
   öffnet je Gruppe die Tresoreinträge des Attributkontexts im Systemkontext `issuer = "system"`,
   `principalId = "pseudonymization-run"`, hält den Klartext nur im Speicher der Gruppe bis zu ihrem Commit und gibt ihn
   an keine Stelle aus; `REKEY_VAULT` siegelt ihn nur neu (SPEC-241 Nr. 3 c)).
   - a) Getragen ist `TOKENIZED_TO_STABLE` von der einen Freigabe des Wechsels (SPEC-241 Nr. 2) und `REKEY_VAULT` von
     dem über den Port `PseudonymKeyProvider` gemeldeten Wechsel des Schlüssels (SPEC-241 Nr. 3 a) und Nr. 4); eine
     Freigabe je Objekt nach Nr. 3 und die Berechtigungen nach Nr. 1 braucht der Lauf nicht, und kein anderer Lauf
     öffnet einen Tresoreintrag.
   - b) Der `PseudonymizationRun` ist der Migrationsauftrag des Lastenhefts. Die Rückführungen werden je Lauf des
     Auftrags im Sinn von
     [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) erfasst: Ein Lauf des Auftrags
     reicht vom Start bzw. von einer Wiederaufnahme aus der Quarantäne bis `COMPLETED` bzw. `QUARANTINED`. In der
     Transaktion, in der er endet, entsteht genau ein Ereignis `REIDENTIFICATION` mit
     `objectRef { kind = PSEUDONYMIZATION_RUN, id = runId }`, `outcome = EXECUTED`, `phase = MIGRATION` und
     `objectCount`, ohne Klartext und ohne Pseudonym, nicht eines je Rückführung. `objectCount` ist die Zahl der
     Objekte, deren Einträge die in diesem Lauf des Auftrags committeten Gruppen geöffnet haben. Ein Auftrag ohne
     Quarantäne hat so genau ein Ereignis, jede Wiederaufnahme aus der Quarantäne ein weiteres, und bei `COMPLETED` ist
     die Summe der `objectCount` aller Läufe des Auftrags die Zahl seiner aufgelösten Objekte. Bis zum Ereignis weisen
     das Ereignis `PSEUDONYMIZATION_RUN` am Anfang und der Fortschritt `processed` den Auftrag aus (SPEC-241 Nr. 3 d)).

### SPEC-240 — Löschen, Vernichten und Restore
1. **Löschen eines Objekts:** Das Löschen nach SPEC-125 ruft in derselben Transaktion `release` für jedes Token jeder
   Version des Objekts auf (`refCount` sinkt je gespeicherter Version um 1); bei `refCount` 0 wird der Tresoreintrag
   entfernt, ein Token, das ein anderes Objekt trägt, bleibt bestehen. Die Löschung entfernt außerdem die
   Gleichheitsformen des Objekts (SPEC-235 Nr. 7) und die nicht abgeschlossenen Ereignisse und Aufträge mit der Form
   (SPEC-125). Der Payload-Scanner findet danach den Klartext weder
   im Objektspeicher noch im Tresor.
2. **Löschprotokoll und Restore:** Das Löschprotokoll (SPEC-125) enthält keine Werte und keine Formen. Nach einem
   Restore und vor der Annahme von Schreibzugriffen (SPEC-222 Nr. 5) wird jede Löschung erneut angewendet,
   einschließlich der Freigabe der Tresoreinträge; ein Tresoreintrag, dessen Schlüssel inzwischen vernichtet ist, bleibt
   unlesbar und wird mit seinem Objekt entfernt. Tragen die wiederhergestellten Gleichheitsformen einen Schlüssel, der
   inzwischen vernichtet ist, legt das Framework für ihn in demselben Schritt den Lauf `PURGE_KEY_FORMS` erneut an
   (Nr. 3).
3. **Vernichtung eines Schlüssels:** Wird ein Schlüssel vernichtet, endet jede Nutzung: `equalityForms` bildet keine
   Form mehr für ihn, `reidentify` ist für Einträge unter `sealKeyId` `REIDENTIFICATION_NOT_POSSIBLE`, und die
   `DETERMINISTIC`-Formen unter dem Schlüssel sind nicht mehr bestätigbar, auch nicht für einen bekannten
   Kandidatenwert. Die Gleichheitsformen unter einem vernichteten `MAC`-Schlüssel entfallen: Auswahl, Regeln und
   Eindeutigkeit nutzen sie ab der Vernichtung nicht mehr (SPEC-235 Nr. 7), und der Lauf `PURGE_KEY_FORMS` (SPEC-241 Nr.
   3) entfernt sie. Die Vernichtung wirkt auf alle Pseudonyme des Schlüssels, nicht auf eine Person; die Löschung einer
   Person bleibt das Löschen ihres Objekts (Nr. 1). Ob die Wirkung eine Anonymisierung im Sinn des Datenschutzrechts
   ist, ordnet der Datenschutzbeauftragte des Auftraggebers ein
   ([LH-RB-12](lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)). Vor der Vernichtung eines `MAC`- oder
   `VAULT`-Schlüssels, unter dem `TOKENIZED`-Einträge liegen, die erhalten bleiben sollen, schließt der Lauf nach
   SPEC-241 Nr. 3 ab; sonst werden diese Einträge unlesbar bzw. nicht mehr per Suchschlüssel auffindbar (`equalityForms`
   liefert keine Form, ein erneutes Pseudonymisieren desselben Klartexts legt einen neuen Eintrag an).
4. **Audit-Kette:** Die Audit-Ereignisse tragen weder Klartext noch Pseudonym (SPEC-123); die Vernichtung eines
   Pseudonymisierungsschlüssels ändert deshalb weder ein Ereignis noch einen Hash noch einen Prüfpunkt, und die
   Prüfoperation (SPEC-222 Nr. 4) besteht danach unverändert. Die Signaturschlüssel der Prüfpunkte sind von den
   Pseudonymisierungsschlüsseln getrennt (SPEC-236 Nr. 1).
5. **Nicht Gegenstand:** Sicherungskopien der Datenhaltung und bereits zugestellte Ereignisse (SPEC-125,
   [LH-FA-02](lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)); sie tragen nur Formen und gesiegelte
   Tresoreinträge.

### SPEC-241 — Änderung der Definition, Migrationsläufe und Schlüsselwechsel
1. **Zulässige Wechsel von `pseudonymization`:** `NONE → DETERMINISTIC`, `NONE → TOKENIZED` und
   `TOKENIZED → DETERMINISTIC` (geschlossene Menge, SPEC-121 Nr. 1;
   [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) b)); der Wechsel von rückführbar
   auf stabil ist unumkehrbar. Jeder andere Wechsel, auch jede Rückstellung auf `NONE` und `DETERMINISTIC → TOKENIZED`
   (der Klartext ist nicht mehr vorhanden), wird im Lauf der Schema-App mit `SCHEMA_INCOMPATIBLE` abgewiesen (SPEC-255
   Nr. 7, SPEC-120), und der Start mit einem solchen Typ endet mit `SCHEMA_VERSION_MISMATCH`, weil kein passender
   Snapshot veröffentlicht ist; der Klartext eines stabilen Pseudonyms ist nicht rekonstruierbar.
2. **Freigabe:** Die Registrierung einer Snapshot-Version, die `pseudonymization` ändert, ist eine privilegierte
   Änderung und eine inkompatible Änderung im Sinn von
   [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration): Sie verlangt die Migrationsstrategie mit dem
   Schritt `PSEUDONYMIZE` (SPEC-255 Nr. 4; den Lauf nach Nr. 3; fehlt sie, `SCHEMA_INCOMPATIBLE`) und die Freigabe nach
   SPEC-255 Nr. 6 und SPEC-269 Nr. 8 durch einen zweiten Principal mit der Berechtigung
   `schema.pseudonymization.approve` (Freigeber und Starter des Laufs verschieden, Deny-by-default); fehlt sie, endet
   der Lauf der Schema-App mit `SCHEMA_CHANGE_NOT_APPROVED` und veröffentlicht nichts, der zuletzt aktive Snapshot
   bleibt aktiv, und der Versuch wird als Ablehnung auditiert. Die Veröffentlichung und der Lauf werden als
   `PSEUDONYMIZATION_RUN` erfasst.
3. **Lauf:**

   ```text
   PseudonymizationRun {
     runId, kind, typeId, attributeId, fromMethod, toMethod, status, processed, total, cursor, startedAt
   }
   ```

   `PseudonymizationRun` mit `kind` `MIGRATE_TO_PSEUDONYM` (`NONE → …`), `TOKENIZED_TO_STABLE`, `REKEY_VAULT`
   (Wechsel der Tresorschlüssel) und `PURGE_KEY_FORMS` (Entfernen der Gleichheitsformen eines vernichteten
   `MAC`-Schlüssels, je `DETERMINISTIC`-Attribut ein Lauf) und `status` `PENDING`, `RUNNING`, `COMPLETED`,
   `QUARANTINED`.
   - a) Der Lauf entsteht in der Transaktion der Veröffentlichung (bzw. bei der Meldung eines Schlüsselwechsels über den
     Port `PseudonymKeyProvider`, `REKEY_VAULT`, und bei der Meldung `DESTROYED` eines `MAC`-Schlüssels,
     `PURGE_KEY_FORMS`) und verarbeitet Objekte aufsteigend nach Kennung in Gruppen von
     `PSEUDONYM_REKEY_BATCH_SIZE` (SPEC-248), je Gruppe in einer Transaktion; Wiederholung, Lease, Fencing und
     Wiederaufnahme aus der Quarantäne wie bei den Recalculation-Aufträgen (SPEC-213, SPEC-004).
   - b) Er ersetzt in jeder Version eines Objekts und in nicht abgeschlossenen Ereignissen und Aufträgen den Klartext
     (bzw. die Form) durch die Zielform, ohne `version` zu ändern und ohne `ObjectChanged.v1` zu erzeugen; ein Objekt,
     dessen Wert bereits eine Form der Zielart trägt (etwa durch eine Mutation nach der Veröffentlichung), wird
     übersprungen.
   - c) `TOKENIZED_TO_STABLE` löst jedes Token über den Tresor auf (SPEC-239 Nr. 7), bildet die `D1`-Form, gibt die
     Einträge frei und entfernt sie bei `refCount` 0; mit `COMPLETED` hat der Tresor keinen Eintrag des
     Attributkontexts mehr, und jede Rückführung des Attributs endet mit `REIDENTIFICATION_NOT_POSSIBLE` (SPEC-239
     Nr. 4); `REKEY_VAULT` öffnet jeden Eintrag mit dem alten Schlüssel (SPEC-239 Nr. 7), siegelt ihn mit dem aktiven
     `VAULT`-Schlüssel neu und berechnet den Suchschlüssel mit dem
     aktiven `MAC`-Schlüssel, ohne den Objektzustand zu berühren; er darf den Schlüssel öffnen, der `revokedAt` oder
     `compromisedFrom` trägt (SPEC-236 Nr. 3). `MIGRATE_TO_PSEUDONYM` nach `DETERMINISTIC` und `TOKENIZED_TO_STABLE`
     haben den Klartext und speichern je Objekt die Gleichheitsformen unter den bei der Gruppe lesbaren Schlüsseln
     (SPEC-235 Nr. 7); `PURGE_KEY_FORMS` löscht die Gleichheitsformen des vernichteten Schlüssels und berührt weder den
     Objektzustand noch eine Form unter einem anderen Schlüssel.
   - d) Ein Lauf ist idempotent; sein Fortschritt (`processed`, `total`) ist abfragbar (SPEC-252), und er wird als
     `PSEUDONYMIZATION_RUN` am Anfang und am Ende erfasst (Anzahl, keine Werte).
   - e) Bis zum Abschluss von `MIGRATE_TO_PSEUDONYM` kann ein Bestandsobjekt den Klartext tragen; mit `COMPLETED` trägt
     kein Objekt, keine Version, kein Ereignis und kein Auftrag mehr Klartext (Prüfung: `PSEUDO-E2E-010`).
4. **Wechsel des Schlüssels:** Wird über den Port ein neuer `MAC`-Schlüssel eingeführt, bildet das Framework ab der
   Aktivierung in jeder Mutation, die den Wert setzt, die Form im Objektzustand unter der neuen `keyId` und speichert
   die Gleichheitsformen unter ihr und unter jedem weiterhin lesbaren früheren Schlüssel (SPEC-235 Nr. 7). Bestehende
   `DETERMINISTIC`-Formen bleiben unter ihrer `keyId` gültig, und ihre Objekte bleiben über die Gleichheitsformen
   auffindbar und Teil der Eindeutigkeit, solange der Schlüssel lesbar ist; eine Form lässt sich ohne den Klartext nicht
   in einen anderen Schlüssel überführen, einen Lauf dafür gibt es nicht. Wer sie neu bilden will, liefert den Klartext
   über eine normale Mutation (SPEC-235 Nr. 4), die beide ersetzt. Bei `TOKENIZED` bleiben die Formen unverändert; der
   Lauf `REKEY_VAULT` stellt Suchschlüssel und Siegelung um, und bis zum Abschluss sind der alte und der neue Schlüssel
   lesbar (`equalityForms` und `reidentify` liefern vor, während und nach dem Lauf dieselben Ergebnisse). Erst nach
   `COMPLETED` darf der alte Schlüssel vernichtet werden (SPEC-240 Nr. 3).

### SPEC-242 — Pseudonymisierungs-E2E: Szenarien und Gates
Technische Ausführung von [LH-QA-33](lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e). Die Szenarien
laufen mit einer Beispieldomäne ohne IAM-Bezug (SPEC-085) als Framework-E2E, mit Ausnahme von `PSEUDO-E2E-007`, das
IAM-spezifisch ist (SPEC-090), jeweils mit denselben Fixtures in der Embedded Runtime und in jedem ausgelieferten
Betriebsadapter-Artefakt (SPEC-121 Nr. 3). Der Schlüsselbestand der Tests ist ein Test-Provider mit festen
Testschlüsseln, ein steuerbarer Zufallsstrom für die Token und der Port `Clock` (SPEC-226 Nr. 4), ohne reale
Wartezeit; produktive Schlüssel sind ausgeschlossen (SPEC-052). Der Payload-Scanner sucht synthetische Klartexte
(Canary) in Objektspeicher, Versionshistorie, Outbox, Aufträgen, Tresor, Exporten, Audit-Ereignissen, Logs, Spans,
Metriken, Decision Traces, Berichten und Fehlerantworten; derselbe Scanner sucht die im Lauf gebildeten Formen (`D1`
und `T1`) in Audit-Ereignissen, Logs, Spans, Metriken, Decision Traces und Fehlerantworten und findet sie dort nicht
(SPEC-235 Nr. 5, `SEC-23` (d)).

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| PSEUDO-E2E-001 | Stabil: Attribut `DETERMINISTIC`; O1 und O2 mit gleichem Klartext, O3 mit anderem; Lesen | O1 und O2 tragen dieselbe `D1`-Form, O3 eine andere; Lesen liefert die Form; der Canary steht in keinem Speicher und keiner Ausgabe; die Formen sind in beiden Runtimes bitgleich (Testschlüssel) |
| PSEUDO-E2E-002 | Rückführbar: Attribut `TOKENIZED`; O1 und O2 mit gleichem Klartext; O3 mit anderem | O1 und O2 tragen dieselbe `T1`-Form (ein Tresoreintrag, `refCount` 2), O3 eine andere; der Tresor trägt nur Chiffrat; der Canary steht nirgends im Klartext; die Gleichheitsstruktur ist in beiden Runtimes gleich (SPEC-235 Nr. 6) |
| PSEUDO-E2E-003 | Validierung vor der Pseudonymisierung: Wertebereich Textlänge 1 bis 64 mit 1, 64, 0 und 65 Zeichen; fehlende Pflichtangabe | 1 und 64 gelingen; 0, 65 und fehlend `SCHEMA_VALIDATION_FAILED` mit Attributpfad ohne Wert; kein Tresoreintrag, keine Instanz, kein Ereignis |
| PSEUDO-E2E-004 | Gleichheitsauswahl über den Driving Port und `GET /v1/objects` (SPEC-238 Nr. 3, SPEC-287): O1 und O2 mit gleichem Klartext, O3 mit anderem; Teiltext, Bereich, Muster, Sortierung; dieselbe Auswahl nach einem Klartext-Attribut mit `@Indexed` und nach einem Klartext-Attribut ohne `@Indexed` und ohne `@Unique` | Die Gleichheit findet O1 und O2 und nicht O3 (beide Arten), die Antwort trägt weder Klartext noch Form; die übrigen Abfragearten `PSEUDONYM_QUERY_UNSUPPORTED`; die Auswahl legt keinen Tresoreintrag an; nach dem Attribut mit `@Indexed` liefert sie die gleichen Objekte, nach dem Attribut ohne Index `QUERY_ATTRIBUTE_NOT_INDEXED` (SPEC-292) ohne Auswahl |
| PSEUDO-E2E-005 | Regelgrenzen: Paket mit `exists` und `eq` desselben Attributs; Paket mit `concat`, `lower`, Vergleich mit Literal und berechnetem Attribut aus einem pseudonymisierten Attribut; zwei `D1`-Werte ohne gemeinsamen lesbaren Schlüssel; Typdeklaration mit Datentyp Zahl und mit einem `@Calculated`-Attribut als pseudonymisiert | Erstes Paket veröffentlicht und reproduzierbar ausgewertet; die übrigen `RULE_PACKAGE_REJECTED`, aktiver Snapshot unverändert; Vergleich ohne gemeinsamen lesbaren Schlüssel `EVALUATION_ERROR` ohne Mutation; die Deklarationen `TYPE_REGISTRATION_INVALID` mit Feldpfad |
| PSEUDO-E2E-006 | Rückführung auf Anforderung: A fordert an, B gibt frei, A führt aus; Selbstfreigabe durch A; Ausführung nach `expiresAt` (gesteuerte Uhr); zweite Ausführung; Principal ohne Berechtigung; stabiles Attribut; Freigabe für ein anderes Objekt oder Attribut | Der Klartext erscheint genau einmal in der Antwort der Ausführung; Selbstfreigabe `REIDENTIFICATION_DENIED`; Ablauf und Wiederholung `REIDENTIFICATION_GRANT_INVALID`; ohne Berechtigung `ACCESS_DENIED`; stabil `REIDENTIFICATION_NOT_POSSIBLE`; je Phase ein `REIDENTIFICATION`-Ereignis ohne Klartext und ohne Pseudonym, bei Ablehnung mit `REJECTED` |
| PSEUDO-E2E-007 | Rückführung durch einen Auftrag (Fake-Zielsystem mit Effektjournal, SPEC-205): Abbildung nennt das Attribut; Abbildung nennt es nicht; Attribut `DETERMINISTIC`; Policy verweigert `pseudonym.reidentify.target`; Tresor nicht verfügbar | Das Journal enthält den Klartext genau in den Zielaufrufen des Auftrags und nirgends sonst; Auftrag, Nachweis, Audit, Logs tragen ihn nicht; ein Ereignis `REIDENTIFICATION` mit `TARGET_APPLY` je Versuch; die drei Verstöße `QUARANTINED` mit `MAPPING_VIOLATION` ohne Zielaufruf; Tresorausfall `RETRYABLE` ohne Zielwirkung |
| PSEUDO-E2E-008 | Löschen und Vernichten: ein Token von O1 und O2; O1 löschen; O2 löschen; Vernichtung eines `MAC`-Schlüssels mit `D1`-Formen; Prüfoperation der Audit-Kette | Nach O1 bleibt der Eintrag (`refCount` 1), nach O2 ist er entfernt; der Scanner findet nichts im Tresor; unter dem vernichteten Schlüssel liefert `equalityForms` nichts und die Formen sind nicht bestätigbar; die Prüfung der Kette besteht ohne Befund |
| PSEUDO-E2E-009 | Schlüsselwechsel: stabil (neuer `MAC`-Schlüssel, weiteres Objekt mit gleichem Klartext); rückführbar (`REKEY_VAULT` über 501 Objekte, jedes mit einem Wert und einem eigenen Klartext, also einem Tresoreintrag je Objekt, mit `PSEUDONYM_REKEY_BATCH_SIZE` 500, SPEC-248, also zwei Gruppen; Abfrage und Rückführung vor dem Lauf, nach dem Commit der ersten Gruppe und nach `COMPLETED`; alten Schlüssel nach `COMPLETED` vernichten) | Stabil: neue Form unter der neuen `keyId`, `equalityForms` findet beide; rückführbar: Objektzustand unverändert, Ergebnisse vor, während und nach dem Lauf gleich, Rückführung nach der Vernichtung des alten Schlüssels gelingt; Fortschritt abfragbar; mit `COMPLETED` genau ein Ereignis `REIDENTIFICATION` mit `phase = MIGRATION` und `objectCount` 501, ohne Klartext und ohne Pseudonym (SPEC-239 Nr. 7 b)) |
| PSEUDO-E2E-010 | Änderung der Deklaration im neuen Release des Typmoduls der Anwendung, Lauf der Schema-App (Freigabe nach SPEC-269 Nr. 8): `NONE → TOKENIZED` ohne Freigabe, mit Freigabe durch den Starter, mit Freigabe durch einen zweiten Principal; unzulässige Wechsel; ein Bestandsobjekt mit mehreren Versionen und ein wartender Auftrag | Ohne gültige Freigabe `SCHEMA_CHANGE_NOT_APPROVED`, Bestand unverändert; mit Freigabe läuft `MIGRATE_TO_PSEUDONYM`, und mit `COMPLETED` trägt keine Version, kein Ereignis und kein Auftrag den Canary, `version` ist unverändert; die unzulässigen Wechsel `SCHEMA_INCOMPATIBLE` im Lauf der Schema-App, und der Start mit diesen Typen endet mit `SCHEMA_VERSION_MISMATCH` |
| PSEUDO-E2E-011 | Ausfall des Zusatzwissens: Provider und Tresor nicht verfügbar bzw. kein aktiver Schlüssel; Siegelungsgrenze erreicht | Mutation `PSEUDONYMIZATION_UNAVAILABLE`; kein Objekt, kein Tresoreintrag, kein Ereignis, kein Klartext in Log oder Fehlerantwort; nach Wiederherstellung gelingt dieselbe Mutation |
| PSEUDO-E2E-012 | Restore: Objekt nach der Sicherung löschen; Restore; Wiederanwendung des Löschprotokolls (SPEC-222 Nr. 5); ein Schlüssel nach der Sicherung vernichtet | Objekt, Versionen und Tresoreinträge sind nach der Wiederanwendung und vor der Annahme von Schreibzugriffen entfernt; der Scanner findet nichts; die Prüfung der Kette meldet nur die ausgewiesene Lücke |
| PSEUDO-E2E-013 | Parität und Export: dieselbe Befehlsfolge in beiden Runtimes, kanonischer Zustand und Berichte | Der kanonische Zustand stimmt nach SPEC-235 Nr. 6 überein; Berichte, Exporte und Replays tragen nur Formen |
| PSEUDO-E2E-014 | Wechsel von rückführbar auf stabil: Attribut `TOKENIZED` mit einem Bestand von drei Objekten, jedes mit einem Wert und einem eigenen Klartext (ein Tresoreintrag je Objekt), eines mit mehreren Versionen, dazu ein wartender Auftrag und eine erteilte Rückführungsfreigabe; neues Release mit `@Pseudonymized(DETERMINISTIC)`, Lauf der Schema-App ohne Strategie, ohne Freigabe, mit Freigabe durch den Starter des Laufs und mit Strategie und Freigabe durch einen zweiten Principal; danach Rückführung und Gleichheitsauswahl; danach ein Release mit `@Pseudonymized(TOKENIZED)`; derselbe Wechsel über 501 Objekte, jedes mit einem Wert und einem eigenen Klartext, mit `PSEUDONYM_REKEY_BATCH_SIZE` 500 (SPEC-248; Gruppen aufsteigend nach Kennung, die erste mit 500 Objekten, die zweite mit einem) und einem Tresor, der nach dem Commit der ersten Gruppe dauerhaft ausfällt, bis der Lauf nach `QUARANTINED` geht; dann Tresor wieder verfügbar und Wiederaufnahme | Ohne Strategie `SCHEMA_INCOMPATIBLE`, ohne gültige Freigabe `SCHEMA_CHANGE_NOT_APPROVED`, Bestand und Tresor unverändert; mit beiden läuft `TOKENIZED_TO_STABLE` mit abfragbarem Fortschritt, und mit `COMPLETED` tragen jedes Objekt, jede Version, jedes Ereignis und jeder Auftrag die `D1`-Form, der Tresor hat keinen Eintrag des Attributkontexts; genau ein Ereignis `REIDENTIFICATION` mit `phase = MIGRATION` und `objectCount` 3, ohne Klartext und ohne Pseudonym (SPEC-239 Nr. 7 b)); die Gleichheitsauswahl findet dieselben Objekte wie vorher; die Rückführung, auch mit der erteilten Freigabe, endet mit `REIDENTIFICATION_NOT_POSSIBLE`; die Rückstellung auf `TOKENIZED` `SCHEMA_INCOMPATIBLE`; mit dem Tresorausfall je Lauf des Auftrags ein Ereignis `REIDENTIFICATION`: beim Übergang nach `QUARANTINED` mit `objectCount` 500, mit `COMPLETED` nach der Wiederaufnahme ein zweites mit `objectCount` 1, zusammen 501 |
| PSEUDO-E2E-015 | Gleichheit und Eindeutigkeit über einen Schlüsselwechsel (stabil): Attribut `DETERMINISTIC` mit `@Unique` und eines ohne; O1 je mit Klartext K unter Schlüssel S1; S2 über den Port eingeführt; ein weiteres Objekt mit K; zwei gleichzeitige Anlagen mit K nach der Einführung; zwei gleichzeitige Anlagen mit einem neuen Klartext, eine mit einem Schlüsselbestand ohne S2, eine mit S2 (gesteuerter Test-Provider); O3 mit K im Attribut ohne `@Unique`, Gleichheitsauswahl und Regel `eq` zwischen O1 und O3; danach S1 vernichten | Das weitere Objekt `UNIQUENESS_VIOLATED`; die beiden gleichzeitigen Anlagen mit K je `UNIQUENESS_VIOLATED`; von den gleichzeitigen Anlagen mit dem neuen Klartext gelingt genau eine, die andere `UNIQUENESS_VIOLATED` aus dem Index der Formtabelle; O3 trägt im Objektzustand die Form unter S2 und Gleichheitsformen unter S1 und S2, O1 nur unter S1; die Auswahl findet O1 und O3, `eq` ist wahr; nach der Vernichtung endet `PURGE_KEY_FORMS` mit `COMPLETED`, keine Zeile unter S1 bleibt, die Auswahl findet nur O3, `eq` ist `EVALUATION_ERROR`, und ein Objekt mit K im Attribut mit `@Unique` wird angenommen; der Canary steht nirgends |
| PSEUDO-E2E-016 | Widerruf und Kompromittierung eines `MAC`-Schlüssels (stabil): Attribut `DETERMINISTIC` mit `@Unique`; O1 mit Klartext K unter S1; S2 eingeführt; S1 über den Port widerrufen (`revokedAt`); ein weiteres Objekt mit K, Gleichheitsauswahl nach K und Regel `eq` zwischen O1 und einem Objekt mit K im Attribut ohne `@Unique`; dasselbe mit S1 als kompromittiert gemeldet (`compromisedFrom`); der Test-Provider nennt danach S1 als aktiven Schlüssel | Nach Widerruf und nach Kompromittierung: das weitere Objekt `UNIQUENESS_VIOLATED`, die Auswahl findet O1, `eq` ist wahr (SPEC-236 Nr. 3 a)); neue Formen im Objektzustand stehen unter S2, die Gleichheitsformen unter S1 und S2; je Änderung ein Ereignis `PSEUDONYM_KEY_CHANGE` mit `REVOKED` bzw. `COMPROMISED`; nennt der Provider S1 als aktiv, endet eine Mutation mit `PSEUDONYMIZATION_UNAVAILABLE` ohne Teilzustand (SPEC-236 Nr. 5); der Canary steht nirgends |

Gates: `make pseudonymization-e2e-embedded` und `make pseudonymization-e2e-distributed` führen die Szenarien aus;
`make pseudonymization-e2e-report` validiert Bericht und Abdeckung. Der Bericht (JUnit XML und JSON nach SPEC-089) trägt
zusätzlich `pseudonymizationCoverage` (Abbildung Runtime auf die bestandenen Szenario-IDs) und `keySource`
(`TEST_KEYS`). Die Exit-Codes folgen SPEC-121 Nr. 4; ein fehlender, doppelter, nicht zugeordneter oder nicht
ausführbarer Pflichtfall blockiert und gilt nie als bestanden, ein entfernter Pflichtfall lässt das Gate fehlschlagen
(SPEC-155 Nr. 1). Ohne Betriebsadapter-Artefakt entfällt `make pseudonymization-e2e-distributed`, und der Bericht weist
es als `NOT_DELIVERED` aus (SPEC-121 Nr. 3). Die Szenarioklasse folgt SPEC-175. Die Sicherheitsfälle sind `SEC-23` bis
`SEC-25` (SPEC-057).

## 16. Abgleich mit DSGVO, BSI-Bausteinen und BSI TR-02102

Technische Ausführung des Nachweises von [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben). Der
Abgleich ist eine Zuordnung, keine Konformitätsbehauptung (Gegenstand und Grenzen:
[LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), Out-of-Scope); maßgeblich sind die Fassungen
nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) b). Der Abgleich ist Teil des
Release-Nachweises ([LH-QA-26](lastenheft.md#lh-qa-26--wartbarkeit-iam-publikations--und-kompatibilitätsqualität)).

### SPEC-250 — Abgleich mit der DSGVO und den BSI-Bausteinen
**Gelesene Quellen:** Das IT-Grundschutz-Kompendium, **Edition 2023** (die Seite „IT-Grundschutz-Bausteine (Edition
2023)“ auf `bsi.bund.de` ist die aktuelle Ausgabe; die PDFs tragen kein Ausgabedatum), mit den Bausteinen ORP.4
Identitäts- und Berechtigungsmanagement, OPS.1.1.5 Protokollierung und CON.2 Datenschutz, als PDF von `bsi.bund.de` am
2026-11-22 vollständig gelesen. Die Datenschutz-Grundverordnung (Verordnung (EU) 2016/679, ABl. L 119 vom 4.5.2016,
S. 1) mit Art. 4 Nr. 5, Art. 5, Art. 17, Art. 25 und Art. 32 im Wortlaut der amtlichen deutschen Fassung gelesen,
einschließlich der Berichtigungen ABl. L 314 vom 22.11.2016, S. 72, ABl. L 127 vom 23.5.2018, S. 2 (sie ändert Art. 25
Abs. 1 und Abs. 2 und Art. 32 Abs. 1) und ABl. L 74 vom 4.3.2021, S. 35, abgerufen beim Amt für Veröffentlichungen der
EU (CELEX 32016R0679 und konsolidierte Fassung 02016R0679-20160504) am 2026-11-22. Die Tabelle gibt die Artikel
sinngemäß wieder, nicht wörtlich. Das Standard-Datenschutzmodell, auf das CON.2 verweist, ist nicht gelesen.

**Gegenstand:** Die Basis-Anforderungen der drei Bausteine sind je Anforderung (A-Nummer) und je Satz abgeglichen: ORP.4
mit elf, OPS.1.1.5 mit vier (die Anforderung A2 ist von der Quelle als entfallen geführt) und CON.2 mit einer
Anforderung. Die Standard-Anforderungen und die Anforderungen bei erhöhtem Schutzbedarf sind nach
[LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand; sie stehen mit ihrer
Kennung und ihrem Thema in der Tabelle und tragen den Status `nicht Gegenstand`. Von der DSGVO sind die genannten
Absätze bzw. Buchstaben abgeglichen: Art. 4 Nr. 5, Art. 5 Abs. 1 lit. c, e und f, Art. 17 Abs. 1, Art. 25 und Art. 32.

Status: `erfüllt` (die Anforderung der Quelle wird durch die genannte Stelle umgesetzt, soweit sie das System betrifft),
`teilweise` (ein Teil liegt außerhalb des Frameworks, beim Betreiber, oder ist nicht festgelegt), `nicht Gegenstand`
(das System regelt es nicht, oder die Anforderung ist nach
[LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme), jeweils mit
Begründung. Die Sätze einer Anforderung sind in der Begründung als S1, S2 usw. in der Reihenfolge der Quelle bezeichnet.

| Quelle und Anforderung | Stelle | Status | Begründung |
|---|---|---|---|
| DSGVO Art. 4 Nr. 5, Pseudonymisierung (Begriffsbestimmung): Verarbeitung personenbezogener Daten so, dass die personenbezogenen Daten ohne Hinzuziehung zusätzlicher Informationen nicht mehr einer spezifischen betroffenen Person zugeordnet werden können | [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), SPEC-235 bis SPEC-237, SPEC-243, SPEC-246 | erfüllt | Objektzustand, Ereignisse und Aufträge tragen nur das Pseudonym (SPEC-235); stabil per HMAC-SHA-256 mit Schlüssel, rückführbar per Zufallstoken mit gesiegeltem Tresor; ohne Schlüssel ist keine Zuordnung möglich (SEC-23, Wörterbuchangriff ohne Schlüssel) |
| DSGVO Art. 4 Nr. 5, Bedingung: die zusätzlichen Informationen werden gesondert aufbewahrt | SPEC-236 Nr. 3 und Nr. 4, SPEC-202 Nr. 9 | teilweise | Das Zusatzwissen (Schlüssel) liegt außerhalb von Objektzustand und Tresor in der Schlüsselverwaltung hinter dem Port `PseudonymKeyProvider`; der Tresor mit den gesiegelten Einträgen liegt in der Datenhaltung der Installation und ist ohne Schlüssel nicht lesbar. Ort, Zugriff und Wechsel der Schlüssel legt das Framework nicht fest; sie verantwortet der Betreiber (SPEC-202 Nr. 9) |
| DSGVO Art. 4 Nr. 5, Bedingung: die zusätzlichen Informationen unterliegen technischen und organisatorischen Maßnahmen, die gewährleisten, dass die personenbezogenen Daten nicht einer identifizierten oder identifizierbaren natürlichen Person zugewiesen werden | SPEC-239 Nr. 1 und Nr. 3, SPEC-240, SPEC-241 Nr. 2, SPEC-246 | teilweise | Technisch: Rückführung nur berechtigt, mit Freigabe durch einen zweiten Principal und auditiert, Siegelung des Tresors, Vernichtung von Schlüsseln. Organisatorisch: Verwahrung, Zugriffsregelung und Kompromittierungsmeldung der Schlüssel liegen beim Betreiber (SPEC-202 Nr. 9) |
| DSGVO Art. 5 Abs. 1 lit. c, Datenminimierung: dem Zweck angemessen und erheblich sowie auf das für die Zwecke der Verarbeitung notwendige Maß beschränkt | SPEC-123, SPEC-128, SPEC-235 | teilweise | Audit, Logs, Traces und Metriken tragen nur Kennungen und keine Attributwerte; Pseudonymisierung je Attribut möglich. Welche Daten das Objektmodell führt, legen die Typen im Typmodul der Anwendung fest |
| DSGVO Art. 5 Abs. 1 lit. e, Speicherbegrenzung: Identifizierung nur so lange, wie es für die Zwecke erforderlich ist | SPEC-191, SPEC-192, SPEC-229, SPEC-226 Nr. 5 | teilweise | Aufbewahrungsfristen des Audit (12 Monate online, danach Archiv bis zur Frist der Installation). Die Löschfrist (SPEC-229, 90 Tage) bestimmt, wann die Zielkonten einer ausgetretenen Identität gelöscht werden (SPEC-225); die Identität und ihre Daten bleiben im System bestehen (SPEC-224), ihr Löschen ist das Löschen des Objekts (SPEC-125) auf Entscheidung des Verantwortlichen. Die fachliche Aufbewahrungsdauer der Daten legt der Auftraggeber fest |
| DSGVO Art. 5 Abs. 1 lit. f, Integrität und Vertraulichkeit: angemessene Sicherheit einschließlich Schutz vor unbefugter oder unrechtmäßiger Verarbeitung und vor unbeabsichtigtem Verlust, unbeabsichtigter Zerstörung oder Schädigung durch geeignete technische und organisatorische Maßnahmen | SPEC-126, SPEC-222, SPEC-267, SPEC-235 | teilweise | Deny-by-default, Hash-Kette des Audit mit signierten Prüfpunkten, Transportverschlüsselung nach dem TLS-Profil und Pseudonymisierung sind festgelegt; Sicherung, Verschlüsselung im Ruhezustand und Betrieb der Datenhaltung liegen beim Betreiber |
| DSGVO Art. 17 Abs. 1, unverzügliche Löschung personenbezogener Daten, sofern einer der Gründe nach lit. a bis f zutrifft | [LH-FA-02](lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), SPEC-125, SPEC-226, SPEC-240 | teilweise | Löschen des Objekts mit Versionshistorie, nicht abgeschlossenen Ereignissen und Aufträgen und Tresoreinträgen, Wiederanwendung nach Restore, Vernichtung von Schlüsseln; Sicherungskopien und bereits zugestellte Ereignisse sind nicht Gegenstand (SPEC-240 Nr. 5). Ob ein Löschgrund zutrifft, entscheidet der Verantwortliche |
| DSGVO Art. 25 Abs. 1, Datenschutz durch Technikgestaltung: geeignete technische und organisatorische Maßnahmen wie Pseudonymisierung, ausgelegt auf die wirksame Umsetzung der Datenschutzgrundsätze wie Datenminimierung, zum Zeitpunkt der Festlegung der Mittel und der Verarbeitung | [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), SPEC-253, SPEC-123, SPEC-128, SPEC-125 | teilweise | Das Framework stellt Maßnahmen bereit: Pseudonymisierung je Attribut als Deklaration am Typ, Audit und Telemetrie ohne Attributwerte, Löschen des Objekts. Die Auswahl der Maßnahmen und die Beurteilung von Stand der Technik, Kosten und Risiko trifft der Verantwortliche |
| DSGVO Art. 25 Abs. 2 Satz 1, Voreinstellung: es werden nur Daten verarbeitet, die für den bestimmten Zweck erforderlich sind | SPEC-235 Nr. 1, SPEC-123, SPEC-128 | teilweise | Audit und Telemetrie sind ohne Werte voreingestellt; ein Attribut ist voreingestellt nicht pseudonymisiert (`NONE`) und wird nur auf Entscheidung des Auftraggebers pseudonymisiert; welche Daten das Objektmodell erhebt, legen die Typen der Anwendung fest |
| DSGVO Art. 25 Abs. 2 Satz 2, die Voreinstellung gilt für Menge, Umfang, Speicherfrist und Zugänglichkeit | SPEC-191, SPEC-192, SPEC-229, SPEC-126 | teilweise | Speicherfrist und Zugänglichkeit sind festgelegt, soweit das System sie bestimmt: Fristen des Audit, Löschfrist der Zielkonten nach einem Austritt (SPEC-229, SPEC-225; die Identität im System bleibt bestehen) und Deny-by-default; Menge und Umfang der Daten bestimmen die Typen der Anwendung |
| DSGVO Art. 25 Abs. 2 Satz 3, personenbezogene Daten sind durch Voreinstellung nicht ohne Eingreifen der Person einer unbestimmten Zahl von natürlichen Personen zugänglich | SPEC-126 | erfüllt | Ohne ausdrückliche Berechtigung ist kein Zugriff möglich, auch nicht lesend; ein geschütztes Attribut wird ohne ausdrückliche Festlegung der Policy ausgeblendet bzw. beim Schreiben verweigert |
| DSGVO Art. 25 Abs. 3, genehmigtes Zertifizierungsverfahren als Nachweisfaktor | [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) | nicht Gegenstand | Eine Zertifizierung wird nicht zugesagt (Lastenheft, Out-of-Scope) |
| DSGVO Art. 32 Abs. 1 Einleitung, geeignete technische und organisatorische Maßnahmen für ein dem Risiko angemessenes Schutzniveau unter Berücksichtigung des Stands der Technik, der Implementierungskosten, der Art, des Umfangs, der Umstände und der Zwecke der Verarbeitung sowie der Eintrittswahrscheinlichkeit und Schwere des Risikos; die Maßnahmen schließen gegebenenfalls unter anderem lit. a bis d ein | SPEC-049, SPEC-113, SPEC-114 | teilweise | Das Threat Model, die Security-Gates und der Security-Review-Prozess sind festgelegt; die Beurteilung des Risikos der konkreten Verarbeitung und die Angemessenheit trifft der Verantwortliche bzw. der Auftragsverarbeiter |
| DSGVO Art. 32 Abs. 1 lit. a, Pseudonymisierung und Verschlüsselung personenbezogener Daten | [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), SPEC-235 bis SPEC-237, SPEC-246, SPEC-184, SPEC-267 | teilweise | Pseudonymisierung, Siegelung des Tresors (AES-256-GCM) und Transportverschlüsselung (TLS nach dem Profil) sind festgelegt; die Verschlüsselung der gesamten Datenhaltung im Ruhezustand legt das Framework nicht fest (Sache der Plattform) |
| DSGVO Art. 32 Abs. 1 lit. b, Vertraulichkeit, Integrität, Verfügbarkeit und Belastbarkeit der Systeme und Dienste auf Dauer | SPEC-126, SPEC-222, SPEC-119, SPEC-203 | teilweise | Vertraulichkeit: Deny-by-default; Integrität: Hash-Kette des Audit mit signierten Prüfpunkten; Belastbarkeit: Wiederanlauf und Ressourcengrenzen. Betrieb und Verfügbarkeitszusagen nach [LH-QA-08](lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) |
| DSGVO Art. 32 Abs. 1 lit. c, rasche Wiederherstellung der Verfügbarkeit der Daten und des Zugangs zu ihnen bei einem physischen oder technischen Zwischenfall | SPEC-203 Nr. 4, SPEC-222 Nr. 5, SPEC-240 Nr. 2 | teilweise | Restore als erfasstes Ereignis mit ausgewiesener Lücke, Wiederanwendung der Löschungen, Messung von RPO und RTO; die Sicherung der Datenhaltung (Basis-Backup, WAL-Archivierung) betreibt der Betreiber |
| DSGVO Art. 32 Abs. 1 lit. d, Verfahren zur regelmäßigen Überprüfung, Bewertung und Evaluierung der Wirksamkeit der Maßnahmen | SPEC-049 bis SPEC-058, SPEC-114, SPEC-115, SPEC-197 | teilweise | Security-Gates, Negativtests und Nachbewertung der Releases sind festgelegt; der regelmäßige Betrieb und die Überprüfung der Installation liegen beim Betreiber |
| DSGVO Art. 32 Abs. 2, Risiken durch Vernichtung, Verlust, Veränderung, unbefugte Offenlegung und unbefugten Zugang bei der Beurteilung des Schutzniveaus | SPEC-113 (THR-003, THR-012, THR-028 bis THR-030) | teilweise | Das Threat Register führt diese Risiken mit Gegenmaßnahme und Negativtest; die Beurteilung für die konkrete Verarbeitung trifft der Verantwortliche |
| DSGVO Art. 32 Abs. 3, Verhaltensregeln und Zertifizierungsverfahren als Nachweisfaktor | [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) | nicht Gegenstand | Weder eine Zertifizierung noch die Einhaltung genehmigter Verhaltensregeln wird zugesagt (Lastenheft, Out-of-Scope) |
| DSGVO Art. 32 Abs. 4, Schritte, damit unterstellte natürliche Personen mit Zugang zu personenbezogenen Daten diese nur auf Anweisung des Verantwortlichen verarbeiten, es sei denn, sie sind rechtlich dazu verpflichtet | SPEC-126 | nicht Gegenstand | Die Weisung an Beschäftigte ist organisatorisch und Sache des Verantwortlichen; technisch begrenzt die ausdrückliche Berechtigung (Deny-by-default), was ein Principal tun kann |
| ORP.4.A1 Regelung für die Einrichtung und Löschung von Benutzenden und Benutzendengruppen (Basis) | SPEC-224, SPEC-226 Nr. 5, SPEC-125, SPEC-138, SPEC-137 Nr. 8, [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | teilweise | Anm. 1 |
| ORP.4.A2 Einrichtung, Änderung und Entzug von Berechtigungen (Basis) | SPEC-126, SPEC-224 Nr. 3, SPEC-225, SPEC-137 Nr. 8, SPEC-095, SPEC-212, SPEC-202 Nr. 8, [LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) | teilweise | Anm. 2 |
| ORP.4.A3 Dokumentation der Benutzendenkennungen und Rechteprofile (Basis) | SPEC-123, SPEC-138 Nr. 1, SPEC-182, SPEC-183, SPEC-126, [LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) | teilweise | Anm. 3 |
| ORP.4.A4 Aufgabenverteilung und Funktionstrennung (Basis) | SPEC-041, SPEC-202 Nr. 4, SPEC-224 Nr. 4, SPEC-239 Nr. 3, SPEC-241 Nr. 2 | teilweise | S1 (von der Institution definierte unvereinbare Aufgaben und Funktionen durch das Identitäts- und Berechtigungsmanagement trennen): Festgelegte Trennungen werden erzwungen: Freigabe privilegierter Regelpakete, Genehmiger und Antragsteller einer Ausnahme, Aufheben einer Sicherheitssperre, Rückführung und Änderung der Pseudonymisierung nur durch einen zweiten Principal. Eine frei definierbare Prüfung auf unvereinbare Zuordnungen ist nicht festgelegt (Abweichung 1) |
| ORP.4.A5 Vergabe von Zutrittsberechtigungen (Basis) | — | nicht Gegenstand | Zutritt zu Räumen und Zutrittsmittel wie Chipkarten sind physisch; das System vergibt keine Zutrittsberechtigungen (S1 bis S5) |
| ORP.4.A6 Vergabe von Zugangsberechtigungen (Basis) | SPEC-224, SPEC-225, SPEC-123, [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) | teilweise | S1 (festlegen, welche Zugangsberechtigungen an welche Personen vergeben und entzogen werden): Der Regelkatalog legt die Zuordnungen fest, die Provisionierung setzt sie in den Zielen um und entzieht sie, jeder Ausgang ist ein Audit-Ereignis. S2 bis S4 (Ausgabe und Entzug von Zugangsmitteln wie Chipkarten dokumentieren, kompromittierte Mittel auswechseln, Schulung): nicht Gegenstand, das System gibt keine Zugangsmittel aus. S5 (bei längeren Abwesenheiten vorübergehend sperren, SOLLTE): Der Grund `TEMPORARY_ABSENCE` deaktiviert die Zielkonten und stellt sie am `returnDate` wieder her |
| ORP.4.A7 Vergabe von Zugriffsrechten (Basis) | SPEC-126, SPEC-224, SPEC-225, SPEC-123, [LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) | teilweise | S1 (festlegen, welche Zugriffsrechte an welche Personen vergeben und entzogen werden): Zugriff auf Objekte und Attribute entscheidet die Policy ausdrücklich; Zuordnungen in den Zielen folgen dem Regelkatalog. S2 und S3 (Chipkarten oder Token ausgeben und dokumentieren, Schulung): nicht Gegenstand, das System gibt keine Chipkarten oder Token aus. S4 (bei längeren Abwesenheiten vorübergehend sperren, SOLLTE): wie bei ORP.4.A6, Grund `TEMPORARY_ABSENCE` |
| ORP.4.A8 Regelung des Passwortgebrauchs (Basis) | — | nicht Gegenstand | S1 bis S14 betreffen Passwörter der Benutzenden und die Regelung ihres Gebrauchs durch die Institution; das System authentisiert über Access Tokens des Issuers und speichert und verarbeitet keine Passwörter der Zielbenutzer (Out-of-Scope von [LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-optionales-provisionierungsziel), [LH-FA-28](lastenheft.md#lh-fa-28--scim-20-als-optionales-provisionierungsziel) und [LH-FA-29](lastenheft.md#lh-fa-29--ldap-als-optionales-provisionierungsziel)). Zugangsdaten technischer Konten bezieht das Framework über den Port `SecretProvider` (SPEC-095 f)); sie erscheinen in keinem Audit, Log oder Bericht (SPEC-141 Nr. 1) |
| ORP.4.A9 Identifikation und Authentisierung (Basis) | SPEC-091, SPEC-141 Nr. 1 und Nr. 3, SPEC-095, SPEC-042, [LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung) | teilweise | S1 (Zugriff auf alle IT-Systeme und Dienste durch Identifikation und Authentisierung absichern): Der REST-Adapter nimmt nur geprüfte Access Tokens über TLS an; die Connectoren authentisieren sich am Ziel mit Zugangsdaten aus der Secret-Verwaltung; bei der In-Process-API erhält das Framework den `SecurityContext` über den Driving Port, die Authentisierung der Aufrufenden liegt dort außerhalb des Frameworks. S2 (vorkonfigurierte Authentisierungsmittel vor dem produktiven Einsatz ändern): Das System liefert keine vorkonfigurierten Authentisierungsmittel; Zugangsdaten sind Konfiguration der Installation |
| ORP.4.A22 Regelung zur Passwortqualität (Basis) | — | nicht Gegenstand | S1 bis S3 betreffen die Qualität von Passwörtern der Benutzenden; das System verarbeitet keine Passwörter der Zielbenutzer (siehe ORP.4.A8) |
| ORP.4.A23 Regelung für passwortverarbeitende Anwendungen und IT-Systeme (Basis) | SPEC-141 Nr. 1 und Nr. 3, SPEC-091 Nr. 5, SPEC-267 | teilweise | Anm. 4 |
| ORP.4.A10 Schutz von Benutzendenkennungen mit weitreichenden Berechtigungen (Standard) | — | nicht Gegenstand | Standard-Anforderung; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| ORP.4.A11 Zurücksetzen von Passwörtern (Standard) | — | nicht Gegenstand | Standard-Anforderung; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| ORP.4.A12 Entwicklung eines Authentisierungskonzeptes für IT-Systeme und Anwendungen (Standard) | — | nicht Gegenstand | Standard-Anforderung; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| ORP.4.A13 Geeignete Auswahl von Authentisierungsmechanismen (Standard) | — | nicht Gegenstand | Standard-Anforderung; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| ORP.4.A14 Kontrolle der Wirksamkeit der Benutzendentrennung am IT-System bzw. an der Anwendung (Standard) | — | nicht Gegenstand | Standard-Anforderung; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| ORP.4.A15 Vorgehensweise und Konzeption der Prozesse beim Identitäts- und Berechtigungsmanagement (Standard) | — | nicht Gegenstand | Standard-Anforderung; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| ORP.4.A16 Richtlinien für die Zugriffs- und Zugangskontrolle (Standard) | — | nicht Gegenstand | Standard-Anforderung; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| ORP.4.A17 Geeignete Auswahl von Identitäts- und Berechtigungsmanagement-Systemen (Standard) | — | nicht Gegenstand | Standard-Anforderung; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| ORP.4.A18 Einsatz eines zentralen Authentisierungsdienstes (Standard) | — | nicht Gegenstand | Standard-Anforderung; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| ORP.4.A19 Einweisung aller Mitarbeitenden in den Umgang mit Authentisierungsverfahren und -mechanismen (Standard) | — | nicht Gegenstand | Standard-Anforderung; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| ORP.4.A20 Notfallvorsorge für das Identitäts- und Berechtigungsmanagement-System (erhöhter Schutzbedarf) | — | nicht Gegenstand | Anforderung bei erhöhtem Schutzbedarf; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| ORP.4.A21 Mehr-Faktor-Authentisierung (erhöhter Schutzbedarf) | — | nicht Gegenstand | Anforderung bei erhöhtem Schutzbedarf; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| ORP.4.A24 Vier-Augen-Prinzip für administrative Tätigkeiten (erhöhter Schutzbedarf) | — | nicht Gegenstand | Anforderung bei erhöhtem Schutzbedarf; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| OPS.1.1.5.A1 Erstellung einer Sicherheitsrichtlinie für die Protokollierung (Basis) | SPEC-123, SPEC-128, SPEC-132, SPEC-222 | teilweise | Anm. 5 |
| OPS.1.1.5.A2 (Basis, von der Quelle als entfallen geführt) | — | nicht Gegenstand | Die Quelle führt die Anforderung als ENTFALLEN |
| OPS.1.1.5.A3 Konfiguration der Protokollierung auf System- und Netzebene (Basis) | SPEC-123, SPEC-227, SPEC-239 Nr. 5, SPEC-128, SPEC-222 Nr. 3 und Nr. 4 | teilweise | Anm. 6 |
| OPS.1.1.5.A4 Zeitsynchronisation der IT-Systeme (Basis) | SPEC-268, SPEC-128, SPEC-226 Nr. 4 | teilweise | S1 (Systemzeit aller protokollierenden Systeme und Anwendungen immer synchron): Die Zeit stammt aus dem Port `Clock`; die Synchronisation der Systemuhren betreibt der Betreiber. S2 (Datums- und Zeitformat der Protokolldateien einheitlich): erfüllt, jeder Zeitstempel in Audit-Ereignissen, Prüfpunkten und Logeinträgen hat das Format `LOG_TIMESTAMP_FORMAT` (UTC, RFC 3339) |
| OPS.1.1.5.A5 Einhaltung rechtlicher Rahmenbedingungen (Basis) | SPEC-123, SPEC-191, SPEC-192, SPEC-222, SPEC-235, [LH-RB-12](lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | teilweise | Anm. 7 |
| OPS.1.1.5.A6 Aufbau einer zentralen Protokollierungsinfrastruktur (Standard) | — | nicht Gegenstand | Standard-Anforderung; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| OPS.1.1.5.A7 ENTFALLEN (Standard, von der Quelle als entfallen geführt) | — | nicht Gegenstand | Von der Quelle als ENTFALLEN geführt |
| OPS.1.1.5.A8 Archivierung von Protokollierungsdaten (Standard) | — | nicht Gegenstand | Standard-Anforderung; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| OPS.1.1.5.A9 Bereitstellung von Protokollierungsdaten für die Auswertung (Standard) | — | nicht Gegenstand | Standard-Anforderung; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| OPS.1.1.5.A10 Zugriffsschutz für Protokollierungsdaten (Standard) | — | nicht Gegenstand | Standard-Anforderung; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| OPS.1.1.5.A11 Steigerung des Protokollierungsumfangs (erhöhter Schutzbedarf) | — | nicht Gegenstand | Anforderung bei erhöhtem Schutzbedarf; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| OPS.1.1.5.A12 Verschlüsselung der Protokollierungsdaten (erhöhter Schutzbedarf) | — | nicht Gegenstand | Anforderung bei erhöhtem Schutzbedarf; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| OPS.1.1.5.A13 Hochverfügbare Protokollierungsinfrastruktur (erhöhter Schutzbedarf) | — | nicht Gegenstand | Anforderung bei erhöhtem Schutzbedarf; nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) a) nicht Gegenstand der Abnahme und nicht bewertet |
| CON.2.A1 Umsetzung Standard-Datenschutzmodell (Basis) | [LH-RB-12](lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), SPEC-123, SPEC-125, SPEC-235 bis SPEC-241 | teilweise | Anm. 8 |
| CON.2 Standard-Anforderungen und Anforderungen bei erhöhtem Schutzbedarf | — | nicht Gegenstand | Der Baustein definiert keine Standard-Anforderungen und keine Anforderungen bei erhöhtem Schutzbedarf |

Anm. 1: S1 (Einrichten und Löschen regeln): Zustände, Übergänge und Löschfrist der Identität und das Löschen von
Objekten sind festgelegt; Rollen- und Gruppendefinitionen im Ziel richtet das System weder ein, noch löscht es sie
(Out-of-Scope der Ziele). S2 (Kennung eindeutig einer Person zuordnen): Jede Identität hat eine eindeutige Kennung, und
ein Zielkonto ist über das Abgleichsmerkmal einer Identität zugeordnet; ein mehrdeutiger Treffer führt in Quarantäne
(`MATCH_AMBIGUOUS`); ob ein Identitätsobjekt eine Person ist, legt der Typ im Typmodul der Anwendung fest. S3 (inaktive
Kennungen deaktivieren, SOLLTE): nicht Gegenstand, die Anmeldeaktivität im Zielsystem ist dem System unbekannt; das
Deaktivieren ist der Übergang `DEACTIVATE`. S4 (nur über separate administrative Rollen): Jeder Übergang braucht eine
ausdrückliche Berechtigung (`identity.lifecycle.*`). S5 (nicht benötigte Kennungen, Gast- und
Standard-Administrationskonten): Das System führt kein eigenes Benutzerverzeichnis und legt keine Konten mit
voreingestelltem Zugang an; nicht verwaltete Konten im Ziel bleiben unberührt

Anm. 2: S1 (nur nach Bedarf, Least Privilege, Need-to-know): Deny-by-default, Positivliste der Software und minimal
privilegierte technische Identitäten im Ziel; den Bedarf bestimmt der Regelkatalog des Auftraggebers. S2 (bei
personellen Veränderungen nicht mehr benötigte Kennungen und Berechtigungen entfernen): Austritt entzieht die
Zuordnungen und deaktiviert die Zielkonten, Beurlaubung und Sperre deaktivieren sie, Zuordnungen aus Regeln folgen dem
Regelkatalog; die Information über die Veränderung erhält das System über die IAM-API. S3 (über den Standard
hinausgehende Berechtigungen nur nach Begründung und Prüfung): nicht Gegenstand, Antrags- und Genehmigungsprozesse sind
ausgeschlossen (Lastenheft §5). S4 (Berechtigungen auf Systemverzeichnisse und -dateien, SOLLTE): nicht Gegenstand,
Sache der Plattform; die Datenbankrollen sind in SPEC-257 Nr. 3 festgelegt. S5 (alle Berechtigungen über separate
administrative Rollen): Berechtigungen werden nur ausdrücklich durch die Policy der Installation zugeteilt,
privilegierte (`identity.lifecycle.release-hold`) nur dem Security Owner

Anm. 3: S1 (zugelassene und angelegte Kennungen, Gruppen und Rechteprofile dokumentieren): Identitäten und Zuordnungen
sind Objekte und Relationen, Regeln und Berechtigungen stehen im zentralen Katalog, Zielkonten mit externer Kennung in
den Aufträgen, jede Änderung im Audit; die Zuteilung der Berechtigungen führt die Policy der Installation. S2
(regelmäßig prüfen, ob die Dokumentation den tatsächlichen Stand der Rechtevergabe spiegelt): Die Drift-Prüfung
vergleicht den Zielzustand alle 24 Stunden mit dem Sollzustand und weist Abweichungen als Ereignis aus. S3 (prüfen, ob
die Rechtevergabe den Sicherheitsanforderungen und aktuellen Aufgaben entspricht): nicht Gegenstand,
Rezertifizierungsprozesse sind ausgeschlossen (Lastenheft §5). S4 (Dokumentation vor unberechtigtem Zugriff schützen):
Lesezugriff nur mit ausdrücklicher Berechtigung, Audit nur autorisiert lesbar (SEC-04). S5 (in die Datensicherung
einbeziehen, SOLLTE): Die Daten liegen in der Datenhaltung der Installation, deren Sicherung der Betreiber verantwortet

Anm. 4: S1 bis S4, S7 und S8 (Wechsel von Passwörtern, Passwortlänge, alte Passwörter) betreffen Anwendungen, die
Passwörter der Benutzenden verarbeiten: nicht Gegenstand. S5 und S6 (Standardpasswörter ersetzen, vordefinierte
Kennungen ändern): Das System liefert weder Standardpasswörter noch vordefinierte Kennungen. S9 und S10 (Passwörter
sicher speichern, Wechsel bei technischen Konten planen): Zugangsdaten technischer Konten liegen in der
Secret-Verwaltung, die das Framework über den Port `SecretProvider` bezieht (SPEC-095 f)); Rotation und Abstimmung
mit den Anwendungsverantwortlichen liegen beim Betreiber. S11 und S12 (nicht unverschlüsselt übertragen, im Intranet
verschlüsseln): Zugangsdaten werden erst nach etablierter Transportabsicherung nach dem TLS-Profil gesendet, nie
unverschlüsselt. S13 (bei erfolglosen
Anmeldeversuchen keinen Hinweis geben, ob Passwort oder Kennung falsch ist): Das System kennt keine Anmeldung mit
Kennung und Passwort; eine Zurückweisung nennt den Code `TOKEN_REJECTED` ohne sensible Details (SPEC-129)

Anm. 5: S1, S2 und S4 bis S9 (Richtlinie ausgehend von der allgemeinen Richtlinie erstellen, Anforderungen an Planung,
Aufbau und Betrieb beschreiben, am Schutzbedarf ausrichten, durch den ISB mit den Fachverantwortlichen erstellen,
bekannt machen, Abweichungen abstimmen, regelmäßig prüfen und dokumentieren): nicht Gegenstand, das ist ein Dokument und
ein Prozess der Institution. S3 (regeln, wie, wo und was zu protokollieren ist): Das System legt fest, was fachlich als
Audit-Ereignis erfasst wird, wie (append-only, Hash-Kette) und wo (Datenhaltung der Installation; Logs, Traces und
Metriken über OTLP); die Richtlinie der Institution kann darauf verweisen

Anm. 6: S1 (alle sicherheitsrelevanten Ereignisse von IT-Systemen und Anwendungen protokollieren): Auf Anwendungsebene
sind fachliche Aktionen, Ablehnungen, Rückführungen und Schlüsselereignisse Audit-Ereignisse, übrige Ablehnungen stehen
im Log; die Protokollierung der System- und Netzebene liegt außerhalb des Frameworks. S2 (vorhandene
Protokollierungsfunktion benutzen): erfüllt, das Audit ist Teil jeder Mutation. S3 (Vorgaben des Herstellers beachten):
nicht Gegenstand für die eingesetzten Produkte des Betreibers. S4 und S5 (stichpunktartig prüfen, ob die Protokollierung
noch funktioniert, Intervalle in der Richtlinie): Die Prüfoperation der Kette läuft auf Anforderung, nach jedem Lauf der
Aufbewahrung und nach jedem Restore, und die Metrik `blf.audit.checkpoint.age` alarmiert bei überfälligem Prüfpunkt; die
Prüfintervalle legt die Richtlinie des Betreibers fest. S6 (zusätzliche Systeme zur Protokollierung integrieren): nicht
Gegenstand

Anm. 7: S1 (Bestimmungen des Bundes- und Landesdatenschutzes einhalten, siehe CON.2): Audit-Ereignisse tragen nur
Kennungen, keine Klartext-Personendaten und keine Pseudonyme; die rechtliche Einordnung nimmt der Datenschutzbeauftragte
des Auftraggebers vor. S2 (Persönlichkeits- und Mitbestimmungsrechte der Mitarbeitendenvertretungen wahren): nicht
Gegenstand, Sache der Institution. S3 (weitere gesetzliche Bestimmungen beachten): nicht Gegenstand; die regulatorische
Frist benennt der Auftraggeber (SPEC-192). S4 (Protokollierungsdaten nach einem festgelegten Prozess löschen): erfüllt,
das Aufbewahrungsverfahren ist der einzige Pfad, der Ereignisse entfernt. S5 (technisch unterbinden, dass
Protokollierungsdaten unkontrolliert gelöscht oder verändert werden): Über den Anwendungspfad ist das ausgeschlossen
(append-only, `AUDIT_EVENT_IMMUTABLE`); ein Eingriff in die Datenhaltung selbst wird durch die Hash-Kette mit signierten
Prüfpunkten erkannt, aber nicht verhindert (Abweichung 2)

Anm. 8: S1 (DSGVO, BDSG, Landesdatenschutzgesetze und bereichsspezifische Regelungen einhalten): Die Einhaltung ist
Pflicht des Verantwortlichen; das System liefert technische Bausteine (Pseudonymisierung, Löschen, Zugriffsbeschränkung,
Audit ohne Personendaten), die rechtliche Einordnung nimmt der Datenschutzbeauftragte des Auftraggebers vor. S2 (wird
die SDM-Methodik nicht berücksichtigt, begründen und dokumentieren, SOLLTE): Die Maßnahmen des Systems sind nicht auf
die Gewährleistungsziele des Standard-Datenschutzmodells systematisiert und nicht mit dessen Referenzmaßnahmen-Katalog
abgeglichen; Grund: Das Modell bezieht sich auf eine Verarbeitung mit Zweck, Rechtsgrundlage und Beteiligten, die ein
Framework nicht kennt, und die Systematisierung ist Sache des Verantwortlichen für seine Verarbeitung

**Bestätigung der Einordnung:** Vor der Abnahme bestätigt der Datenschutzbeauftragte des Auftraggebers die rechtliche
Einordnung nach der Datenschutz-Grundverordnung schriftlich, einschließlich der Wirkung der Pseudonymisierung
([LH-RB-12](lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)). Prüfgegenstand sind dieser Abgleich und
SPEC-240 Nr. 3; die Bestätigung ist eine Inspektion ohne maschinellen Lauf. Der Release-Nachweis führt sie mit Datum und
der Fassung des Abgleichs; ohne sie ist die Abnahme nicht erteilt.

**Ausgewiesene Abweichungen bei den Basis-Anforderungen:** Abweichung 1 (ORP.4.A4, S1): Das System erzwingt die
festgelegten Trennungen, bietet aber keine frei definierbare Prüfung auf unvereinbare Zuordnungen an. Entscheidung:
nicht umgesetzt, weil das Lastenheft sie nicht fordert; der Regelkatalog leitet Zuordnungen ab, eine Konfliktprüfung
gehört nicht zu seinem Gegenstand, und ihre Aufnahme braucht eine Änderung des Lastenhefts. Abweichung 2 (OPS.1.1.5.A5,
S5): Das System erkennt einen Eingriff in die Audit-Datenhaltung, verhindert ihn aber nicht auf Datenbankebene; eine nur
anhängende Berechtigung der Betriebsrolle auf den Audit-Tabellen ist nicht festgelegt. Entscheidung: nicht umgesetzt,
weil das Aufbewahrungsverfahren in der Betriebsrolle Ereignisse entfernen muss und die Erkennung (SPEC-222) den Eingriff
ausweist; die Restrisiken stehen im Threat Model (THR-003).

### SPEC-251 — Abgleich der kryptographischen Festlegungen mit BSI TR-02102-1
**Gelesene Quellen:** BSI TR-02102-1 „Cryptographic Mechanisms: Recommendations and Key Lengths“, **Version 2026-01**
(Stand 23. Januar 2026), als PDF von `bsi.bund.de` (`.../TG02102/BSI-TR-02102-1.pdf`) am 2026-11-22 im Wortlaut gelesen:
Abschnitte 1.1 (Tabelle 1.2), 1.5, 2.1, 2.3.2 (Tabelle 2.2), 3.1, 4 (Tabelle 4.1), 5.2 (Tabellen 5.1, 5.2), 5.3
(Tabellen 5.3 bis 5.5), Kapitel 8 und die Anhänge B.1 und B.3 (Tabellen B.1 und B.3). Die Richtlinie behandelt TLS nicht
(ihr Teil 1 verweist dafür auf TR-02102-2, Abschnitt 1 und Anhang C). Tabelle 5.3 nennt EdDSA nicht, die Richtlinie
nennt Ed25519 und Edwards-Kurven an keiner Stelle, und als EC-Systemparameter empfiehlt Tabelle B.3 die Brainpool-Kurven
(keine NIST-Kurve); Abschnitt 1 hält fest, dass nicht genannte Verfahren vom BSI nicht zwingend als unsicher gelten.

BSI TR-02102-2 „Cryptographic Mechanisms: Recommendations and Key Lengths, Part 2 – Use of Transport Layer Security
(TLS)“, **Version 2026-01** (Stand 27. Januar 2026), als PDF von `bsi.bund.de` (`.../TG02102/BSI-TR-02102-2.pdf`) am
2026-11-22 vollständig gelesen (Abschnitte 1 bis 4, Tabellen 2 bis 14). Für die Pfadvalidierung von X.509-Zertifikaten
verweist sie auf BSI TR-02103 „X.509 Zertifikate und Zertifizierungspfadvalidierung“, Version 1.0 (Stand 29.09.2020,
die einzige Fassung), und für Vorhaben der Bundesregierung auf BSI TR-03116-4 „Kryptographische Vorgaben für Projekte
der Bundesregierung, Teil 4“ (Stand 2025, 3. Juli 2025); beide als PDF von `bsi.bund.de` am 2026-11-22 gelesen
(TR-02103 Kapitel 8, TR-03116-4 Kapitel 2, 6 und 7). Die Verfahren von Sigstore sind an cosign 3.1.4 (Quelltext des
Tags) und am Trust Root der Public-Good-Instanz (Repository `sigstore/root-signing`) am 2026-11-22 festgestellt.

Ergebnis je Zeile: `konform`, `abweichend` (die Abweichung ist bewusst zugelassen, ausgewiesen und vom Security Owner
im Release-Nachweis entschieden, SPEC-202 Nr. 11) oder `nicht geregelt` (die Richtlinie trifft zu dem Verfahren keine
Aussage); `nicht Gegenstand` steht nur bei einer Zeile ohne kryptographisches Verfahren. Eine Festlegung, die ein
Verfahren wählt und keine Zeile hat, lässt die Prüfung der Vollständigkeit fehlschlagen.

**ES256 und EdDSA:** Beide Verfahren stehen in der Allowlist der Tokenprüfung (SPEC-091 Nr. 1). Die Richtlinie nennt
weder die Kurve P-256 noch EdDSA; sie schließt sie damit nicht aus (Abschnitt 1), und ihre übrigen Teile entsprechen den
Tabellen: ECDSA (Tabelle 5.5), SHA-256 (Tabelle 4.1) und eine Gruppenordnung von mindestens 2^250 (Abschnitt 5.3.3). Die
Zeilen Nr. 4 und Nr. 5 führen sie als `nicht geregelt`; das System behauptet für sie keine Konformität. Der Text der
TR-02102-2 ändert das nicht: Sie lässt `secp256r1` nur im Rahmen von TLS und nur als Ersatz für die Brainpool-Kurven zu
(Abschnitt 3.6.2), und EdDSA nennt auch sie nicht.

| Nr. | Festlegung (Stelle) | Verfahren und Parameter | Aussage der TR-02102-1 (Version 2026-01) | Ergebnis |
|---|---|---|---|---|
| 1 | Access-Token-Prüfung (SPEC-091 Nr. 1) | RSA-Signaturen: Modulus mindestens 3000 Bit | Abschnitt 5.3.1 und 2.3.2, Tabelle 1.2: „The length of the modulus n should be at least 3000 bits“; RSA-Signaturen werden voraussichtlich bis 2035 empfohlen | konform |
| 2 | Access-Token-Prüfung (SPEC-091 Nr. 1) | `PS256` (RSASSA-PSS mit SHA-256) | Tabelle 5.4 nennt EMSA-PSS; SHA-256 steht in Tabelle 4.1 | konform |
| 3 | Access-Token-Prüfung (SPEC-091 Nr. 1) | `RS256` (RSASSA-PKCS1-v1_5) | Abschnitt 1.5: Der PKCS#1-v1.5-Padding wird „in new systems, neither for encryption nor for signature generation“ nicht empfohlen; Tabelle 5.4 nennt ihn nicht | abweichend, bewusst zugelassen (Begründung: Interoperabilität mit gängigen Identity Providern); mit mindestens 3000 Bit Modulus; keine Konformitätsaussage zur TR für diese Zeile |
| 4 | Access-Token-Prüfung (SPEC-091 Nr. 1) | `ES256` (ECDSA, Kurve P-256, SHA-256) | ECDSA steht in Tabelle 5.5, SHA-256 in Tabelle 4.1, Schlüssellänge nach Abschnitt 5.3.3 „q ≥ 2^250“ (die Gruppenordnung von P-256 liegt bei etwa 2^256); Tabelle B.3 empfiehlt als EC-Systemparameter Brainpool-Kurven, P-256 steht dort nicht; Abschnitt 1: nicht genannte Verfahren sind nicht zwingend unsicher | nicht geregelt (die Kurve P-256 ist in der TR nicht genannt); zugelassen, weil die Richtlinie ein nicht genanntes Verfahren nicht ausschließt, ECDSA, SHA-256 und die Gruppenordnung ihren Tabellen entsprechen und Identity Provider es verwenden können; keine Konformitätsaussage zur Kurve |
| 5 | Access-Token-Prüfung (SPEC-091 Nr. 1) | `EdDSA` (Ed25519) | Tabelle 5.3 nennt EdDSA nicht, und die Richtlinie nennt Ed25519 und Edwards-Kurven an keiner Stelle; Abschnitt 1: nicht genannte Verfahren sind nicht zwingend unsicher | nicht geregelt (in der TR nicht genannt); zugelassen mit derselben Begründung wie Nr. 4; keine Konformitätsaussage |
| 6 | Signatur der Regelpaket-Freigabe (SPEC-185) | SHA-256-Digest, Signatur Ed25519 oder ECDSA P-256 | Digest: Tabelle 4.1 konform; Signatur wie Nr. 4 und Nr. 5 | Digest konform; Signatur nicht geregelt |
| 7 | Signatur der Prüfpunkte der Audit-Kette (SPEC-207, SPEC-222 Nr. 6) | Ed25519 oder ECDSA P-256; Verfahren je Schlüssel (`algorithm`) | wie Nr. 4 und Nr. 5; Abschnitt 2.1 und 5.3: klassische Signaturen werden bis Ende 2035 empfohlen, für Produkte mit Lebensdauer über 2030 ist ein Aufrüstpfad auf quantensichere Verfahren dringend empfohlen | nicht geregelt; Aufrüstpfad: Das Verfahren steht je Schlüssel, ein anderes Verfahren ist ein neuer Schlüssel neben den alten |
| 8 | Hash der Audit-Kette (SPEC-123, SPEC-249) | SHA-256 | Tabelle 4.1 | konform |
| 9 | Digests von Artefakten, Manifest und Lieferumfang-Erklärung (SPEC-067, SPEC-185) und Versionskennung der Schema-Snapshots (SPEC-259); Skripte, Manifest und Werkzeug-Artefakte der Schema-Werkzeugkette (SPEC-272 Nr. 3, SPEC-278, SPEC-282) | SHA-256 | Tabelle 4.1 | konform |
| 10 | Stabiles Pseudonym und Suchschlüssel des Tresors (SPEC-237, SPEC-243) | HMAC-SHA-256, Ausgabe 256 Bit ungekürzt | Abschnitt 5.2, Tabellen 5.1 und 5.2: HMAC mit einem Hashverfahren der Tabelle 4.1, Schlüssel mindestens 128 Bit, empfohlene Ausgabelänge mindestens 128 Bit | konform |
| 11 | Pseudonymisierungsschlüssel (SPEC-244) | 256 Bit | Tabelle 5.2: Schlüssel mindestens 128 Bit; Abschnitt 5.2: bei hohem oder langfristigem Schutzbedarf sind 256 Bit ratsam | konform |
| 12 | Siegelung des Tresors (SPEC-246) | AES-256-GCM, 96-Bit-IV, 128-Bit-Tag, höchstens 2^32 Siegelungen je Schlüssel | Abschnitt 3.1, Tabellen 3.1 und 3.2 (AES-256, GCM); Abschnitt 3.1.2: IV 96 Bit, Tag mindestens 96 Bit, IV darf unter einem Schlüssel nicht wiederholen, bei zufälligen IV höchstens 2^32 Aufrufe je Schlüssel | konform (die Grenze ist in SPEC-246 festgelegt) |
| 13 | Token und IV (SPEC-237 Nr. 6, SPEC-245) | Zufallsbits des kryptographischen Zufallszahlengenerators hinter dem Port `PseudonymKeyProvider` (`randomBytes`) | Kapitel 8 und TR-02102-2 Abschnitt 4.3: ein Generator der Klassen DRG.3, DRG.4, DRT.1, PTG.3 oder NTG.1 nach AIS 20/31; deterministische Generatoren mit Seed aus PTG.2, PTG.3 oder NTG.1; unter GNU/Linux Seed aus `/dev/random` (Tabelle 8.1); Vorbehalt bei virtualisierten Umgebungen (Abschnitte 8.3 und 8.5) | konform, soweit der Generator hinter dem Port die Zusage des Ports erfüllt: `randomBytes` liefert Zufall eines Generators dieser Klassen, und der Betreiber weist die Klasse für seine Plattform nach, einschließlich der Seed-Quelle in Containern und virtuellen Maschinen (SPEC-236 Nr. 1); das Framework verwendet keine eigene Zufallsquelle (SPEC-237 Nr. 6) |
| 14 | Versionen der Transportabsicherung (SPEC-184: TLS 1.2 als Untergrenze, TLS 1.3 bevorzugt; SPEC-267 Nr. 2) | TLS zu Zielsystemen, Issuer und REST-Adapter | TR-02102-2 Abschnitt 3.2, Tabelle 2: TLS 1.3 bis 2032+, TLS 1.2 bis 2031, TLS 1.3 bevorzugt; TLS 1.0, TLS 1.1 und SSL werden nicht empfohlen | konform; TLS 1.2 ist befristet bis Ende 2031 (SPEC-267 Nr. 9) |
| 15 | Signatur und Attestation der Release-Artefakte und SBOMs (SPEC-168, SPEC-198) | Sigstore (cosign 3.1.4) mit in-toto-Attestation; Signatur mit ephemerem Schlüssel ECDSA P-256 und SHA-256 (`ecdsa-sha2-256-nistp256`), Zertifikat von Fulcio (Kette ECDSA P-384 mit SHA-384), Transparenzlog Rekor (ECDSA P-256 bzw. Ed25519) | ECDSA Tabelle 5.5, SHA-256 und SHA-384 Tabelle 4.1, Gruppenordnung Abschnitt 5.3.3; die Kurven P-256 und P-384 und Ed25519 nennt die TR nicht (Tabelle B.3) | Hash konform; Signatur nicht geregelt wie Nr. 4 und Nr. 5 (cosign bietet keine Brainpool-Kurve an); keine Konformitätsaussage zur Kurve |
| 16 | Signatur der Maven-Artefakte (SPEC-201, SPEC-065, [LH-RB-13](lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith)) | Die veröffentlichten Dateien tragen die Signatur nach SPEC-168 (Nr. 15); eine eigene GPG/PGP-Signatur der Dateien legt die Spezifikation nicht fest. Die GPG-Signatur, mit der Cloudsmith das Index-Paket eines Maven-Repositorys mit dem Schlüssel des Repositorys signiert (Cloudsmith-Dokumentation „Package signing“, abgerufen am 2026-11-22), ist ein Merkmal des Anbieters, keine Festlegung dieser Spezifikation | wie Nr. 15 | wie Nr. 15; die Signatur des Anbieters ist nicht Gegenstand |
| 17 | Passwörter und Passwortableitung | Das System speichert und verarbeitet keine Passwörter (Passwörter der Zielbenutzer sind ausgeschlossen) | Abschnitt 6.3 und B.1.2 | nicht Gegenstand |
| 18 | TLS-1.2-Cipher-Suites (SPEC-267 Nr. 3) | ECDHE mit GCM (ECDSA und RSA) und ECDHE_ECDSA mit CCM; kein CBC, kein DHE, kein Schlüsseltransport, kein PSK | Abschnitt 3.3.1.1, Tabelle 3: diese Suites bis 2031; CBC nur mit Encrypt-then-MAC; DHE bis 2029; Tabelle 4: Suites ohne Perfect Forward Secrecy nur bis 2026 | konform (Teilmenge der Tabelle 3) |
| 19 | TLS-1.3-Cipher-Suites (SPEC-267 Nr. 3) | `TLS_AES_256_GCM_SHA384`, `TLS_AES_128_GCM_SHA256`, `TLS_AES_128_CCM_SHA256` | Abschnitt 3.4.4, Tabelle 13: dieselben drei Suites bis 2032+ | konform |
| 20 | Gruppen der Schlüsselvereinbarung (SPEC-267 Nr. 4) | Brainpool-Kurven, `secp256r1`, `secp384r1`, `secp521r1`, in TLS 1.3 zusätzlich `ffdhe3072` und `ffdhe4096` | Tabellen 6 und 10; Abschnitt 3.6.2: Brainpool-Kurven empfohlen, die `secp`-Kurven als Ersatz, nur benannte Kurven | konform |
| 21 | Signaturverfahren im Handshake (SPEC-267 Nr. 5) | `rsa_pss_*`, `ecdsa_*`; kein `rsa_pkcs1_*`, kein DSA, kein SHA-1 | Tabelle 7: `rsa` (PKCS#1 v1.5) nur bis 2025, `ecdsa` bis 2031; Tabelle 11: PSS und ECDSA bis 2032+ | konform |
| 22 | Signaturen in Zertifikaten (SPEC-267 Nr. 5) | `rsa_pss_*` und `ecdsa_*` sowie zusätzlich `rsa_pkcs1_sha256`, `rsa_pkcs1_sha384`, `rsa_pkcs1_sha512` in Zertifikatsketten | Tabelle 12: `rsa_pkcs1_*` nur bis 2025 (PKCS#1 v1.5, vgl. Abschnitt 1.5 der TR-02102-1); PSS und ECDSA bis 2032+; die Fassung 2026-01 hat die Empfehlung von RSA-Signaturen mit PKCS#1 v1.5 eingestellt (Dokumenthistorie) | abweichend, bewusst zugelassen (Zertifikatsketten der Gegenstellen liegen nicht in der Hand des Systems); für PSS und ECDSA konform; keine Konformitätsaussage zu `rsa_pkcs1_*`; die Zulassung ist die Voreinstellung (`TRANSPORT_TLS_CERT_PKCS1 = ALLOW`, SPEC-277) und durch den Anwender abschaltbar (`DENY`, SPEC-267 Nr. 11); die wirksame Einstellung steht in `tlsDeviations` (SPEC-155 Nr. 4) |
| 23 | Schlüssellängen (SPEC-267 Nr. 6) | RSA mindestens 3000 Bit, ECDSA und ECDH Gruppenordnung mindestens 2^250, DH mindestens 3000 Bit; für das Endzertifikat der Gegenstelle, eigene Zertifikate und die ephemere Schlüsselvereinbarung | Abschnitt 3.6.1, Tabelle 14: RSA 3000 Bit, ECDSA und ECDH 250 Bit, DH 3000 Bit | konform bei Voreinstellung (`TRANSPORT_TLS_RSA_MIN_BITS` = 3000, SPEC-276); eine Absenkung bis 2048 Bit ist eine Abweichung, die der Anwender konfigurieren kann und die ausgewiesen ist (Audit-Ereignis `SECURITY_POLICY_RELAXED`, `tlsDeviations`, SPEC-267 Nr. 11), und für sie wird keine Konformität behauptet; Zwischen- und Wurzelzertifikate der Kette: Nr. 26 |
| 24 | Erweiterungen und Verhalten (SPEC-267 Nr. 8) | Extended Master Secret in TLS 1.2; Neuverhandlung nur nach RFC 5746; kein Heartbeat, kein `truncated_hmac`, keine Kompression; kein 0-RTT, kein `psk_ke` | Abschnitte 3.3.4.1 bis 3.3.4.7 und 3.4.5.1: RFC 5746 empfohlen, clientseitige Neuverhandlung vom Server abzuweisen, Extended Master Secret empfohlen, Heartbeat und `truncated_hmac` nicht verwenden, Kompression nicht verwenden, wenn die Einschleusung von Klartext nicht ausgeschlossen ist; Abschnitt 3.4.1: 0-RTT nicht empfohlen, `psk_ke` nur nach Beratung durch Fachleute | konform (Festlegung des Profils; die Plattform bestimmt, was sie einstellen lässt, SPEC-267) |
| 25 | Authentisierung der Partner (SPEC-267 Nr. 7) | Zertifikat der Gegenstelle immer geprüft; mTLS, wo das Ziel es unterstützt, und am Broker | Abschnitt 3.5: im Web ist mindestens die Authentisierung des Servers nötig, in geschlossenen Systemen in der Regel beidseitige; für Vorhaben der Bundesregierung gilt TR-03116-4 | konform zu Abschnitt 3.5. TR-03116-4 gilt für Vorhaben der Bundesregierung und ist keine Quelle nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben); zur Information: konform sind Versionen, Pflicht-Suites, Kurven und Signaturen (Tabellen 1 und 5 bis 9), kein 0-RTT (2.3.1) und die Rückrufprüfung aller Zertifikate der Kette in der Voreinstellung (6.1.3, SPEC-267 Nr. 7 a)); abweichend sind Platzhalter (6.1.2, SPEC-267 Nr. 7 c)), Zertifikatssignaturen mit PKCS#1 v1.5 und RSA unter 3072 Bit (6.1.4, Tabellen 29 und 31; Nr. 22 und Nr. 23); nicht festgelegt ist die Sitzungsdauer von höchstens 48 Stunden (2.1.1) |
| 26 | Zertifikatspfadvalidierung und Schlüssellängen der Zwischen- und Wurzelzertifikate (SPEC-267 Nr. 6 und Nr. 7) | Pfadkonstruktion und Pfadvalidierung nach RFC 5280 bis zu einem Vertrauensanker, Rückrufprüfung jedes Zertifikats im Pfad (abschaltbar als Abweichung, SPEC-293), Key Usage, Extended Key Usage, Name nach RFC 6125, Ablehnung bei Fehlern, Platzhalter im linken Label; Schlüssellängen der Zwischen- und Wurzelzertifikate nicht gemessen (SPEC-267 Nr. 6 und Nr. 7) | TR-02103 Kapitel 8: Pfadvalidierung nach RFC 5280, Rückrufprüfung jedes Zertifikats im Pfad (8.5), Key Usage, Extended Key Usage `serverAuth` und Name nach RFC 6125, Empfehlung, Platzhalter nicht zu unterstützen (8.6.1), Fehler führen zur Ablehnung (8.1.2), Vertrauensanker schreibgeschützt (8.2.2.2); Schlüssellängen der zertifikatssignierenden Schlüssel nach TR-02102-2 Abschnitt 3.6, Tabelle 14 | konform: Pfadvalidierung, Gültigkeit, Rückrufprüfung in der Voreinstellung (`TRANSPORT_TLS_REVOCATION_CHECK = REQUIRE`, SPEC-293), Key Usage, Extended Key Usage, Namensprüfung und Ablehnung bei Fehlern (SPEC-267 Nr. 7); abweichend: die Abschaltung der Rückrufprüfung (`OFF`), die der Anwender mit Begründung einstellen kann und die ausgewiesen ist (Audit-Ereignis `SECURITY_POLICY_RELAXED`, `tlsDeviations`, SPEC-267 Nr. 11), ohne Konformitätsaussage für sie; Platzhalter im äußersten linken Label (SPEC-267 Nr. 7 c)) und die nicht gemessenen Schlüssellängen der Zwischen- und Wurzelzertifikate (SPEC-267 Nr. 6; die Ketten verbreiteter Gegenstellen tragen RSA 2048 Bit); Vertrauensanker: Nr. 27 |
| 27 | Schlüsselspeicherung, ephemere Schlüssel und Zufallszahlen der TLS-Verbindung (SPEC-267 Nr. 7) | private Schlüssel in der Secret-Verwaltung (über einen Port bezogen); ephemere Schlüssel und Zufall durch die TLS-Bibliothek der Plattform | Abschnitt 4.1: private Schlüssel gegen Kopieren, Missbrauch und Manipulation schützen, Vertrauensanker manipulationssicher ablegen; 4.2: ephemere Schlüssel nur für eine Verbindung verwenden und nach der Nutzung unwiderruflich löschen; 4.3: Zufallszahlengenerator DRG.3, DRG.4, DRT.1, PTG.3 oder NTG.1; TR-02103 8.2.2.2 und TR-03116-4 Kapitel 7.3 und 7.4 inhaltsgleich | konform, soweit die Plattform die Bedingungen erfüllt (Pflicht des Betreibers): private Schlüssel und Client-Zertifikate in der Secret-Verwaltung geschützt gegen Kopieren, Missbrauch und Manipulation (4.1), Trust Store schreibgeschützt (4.1, SPEC-267 Nr. 7 d)), eine TLS-Bibliothek, die ephemere Schlüssel nur für eine Verbindung verwendet, nicht persistiert und nach der Nutzung löscht (4.2), und ein Zufallszahlengenerator nach Nr. 13 (4.3); das Framework hält keinen privaten Schlüssel außerhalb dieser Verwaltung (SPEC-141 Nr. 1) |
| 28 | Verbindungen über Clients mit eigener TLS-Einstellung: Datenhaltung und Schema-App, JDBC-Connector, LDAPS und StartTLS, Broker, Workflow-Engine, OTLP-Export (SPEC-267 Nr. 1 (c)) | das Profil über eine Socket-Fabrik bzw. einen `SSLContext` des Frameworks (PostgreSQL-JDBC 42.7.14 über `sslfactory` mit `sslmode=verify-full`, JNDI über `java.naming.ldap.factory.socket` und `StartTlsResponse.negotiate`, OTLP-Exporter 1.68.0 über `setSslContext`); Broker und Workflow-Engine: Protokolle und Suites über die Konfiguration ihrer Clients; die Zertifikatsprüfung immer | Abschnitte 3.2 bis 3.6 | konform für Datenhaltung, Schema-App, JDBC-Connector, LDAPS, StartTLS und OTLP-Export (der OTLP-Exporter über OkHttp bietet nur eine Teilmenge der Suites an, keine CCM-Suite); Broker und Workflow-Engine: Protokolle und Suites konform, Gruppen und Signaturverfahren am Client nicht belegt, als Restrisiko ausgewiesen und in jedem Lauf von `SEC-17` geprüft (SPEC-267 Nr. 1 (c) b)) |
| 29 | Prüfsummen im Verlauf des Runners (SPEC-282 Nr. 1, SPEC-257 Nr. 6) | CRC32 der Flyway-Dokumentation | — (kein kryptographisches Verfahren: die Prüfsumme erkennt Abweichungen eines angewendeten Skripts, die Unverändertheit sichert SHA-256, Nr. 9) | nicht Gegenstand |
| 30 | Prüfsummendateien der Veröffentlichung (SPEC-065) | Keine Festlegung: Integrität und Herkunft der veröffentlichten Dateien sichern ihr SHA-256 im Release-Manifest (Nr. 9, SPEC-065 (b)) und die Signatur (Nr. 15, Nr. 16); Prüfsummendateien, die Werkzeuge oder das Repository neben den Dateien führen, sind kein Nachweis | — | nicht Gegenstand |

**Vollständigkeit:** Prüfgegenstand ist die Spezifikation des Release: Jede Festlegung, die ein kryptographisches
Verfahren oder einen seiner Parameter wählt (Hash, MAC, Signatur, Verschlüsselung, Schlüssellänge, Zufall,
TLS-Parameter), steht mit ihrer Kennung in der Spalte „Festlegung (Stelle)“
([LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben)). Die Prüfung ist eine Inspektion des
Security Owners vor der Freigabe (SPEC-202 Nr. 11): Er gleicht die Fundstellen einer Suche nach den Verfahrensnamen der
Tabelle und nach „Signatur“, „Hash“, „SHA“, „HMAC“, „AES“, „TLS“, „Prüfsumme“ und „Zufall“ in diesem Dokument gegen die
Zeilen ab und hält das Ergebnis mit der Fassung dieses Dokuments im Release-Nachweis fest. Eine Fundstelle, die ein
Verfahren wählt und keine Zeile hat, lässt die Prüfung fehlschlagen; die Freigabe ist dann verweigert, bis die Zeile
ergänzt ist.

Die Zeilen und SPEC-091 Nr. 1 (Allowlist und RSA-Modulus), SPEC-222 Nr. 6 und SPEC-207 (`algorithm`), SPEC-168
(Signatur der Release-Artefakte), SPEC-243 bis SPEC-246 und SPEC-249 (Verfahren und Parameter), SPEC-184 und SPEC-267
(TLS-Profil) und die Testinstanz der Tokenprüfung (SPEC-117, `PS256` mit 3072 Bit) stimmen überein; der Release-Nachweis
weist den Abgleich mit den Fassungen nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) b)
aus. Die Befristungen der Richtlinie (TLS 1.2
und klassische Schlüsselvereinbarung bis Ende 2031, klassische Signaturen bis Ende 2035) gehören zum Abgleich (SPEC-267
Nr. 9).

## 17. Typregistrierung, Snapshot und Persistenzschema

Technische Ausführung von [LH-FA-01](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration),
[LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[LH-FA-35](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen),
[LH-QA-34](lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration) und
[LH-QA-35](lastenheft.md#lh-qa-35--reproduzierbare-veröffentlichung-ohne-neustart) im generischen BLF: Die Annotationen
der Typdeklaration liegen in `blf-api`, die Typregistratur, die Ableitung der Snapshots und das Nachladen in
`blf-catalog`, die Ableitung des Persistenzschemas und die Prüfung seiner Version in `blf-persistence-jdbc` (SPEC-107).

- a) Die Skripte für das Persistenzschema erzeugt im Build ein Skriptgenerator hinter dem Vertrag SPEC-295 (SPEC-257
  Nr. 2); ausgeführt werden sie in der Schema-App über den Port `SchemaMigrationRunner` (SPEC-281) von einem Runner.
  Generator und Runner wählt die Bestückung (die Referenzbestückung: SPEC-282).
- b) Die Schema-App (SPEC-269) ist ein eigenes Programm des Betreibers, das selbst migriert und die Snapshots
  veröffentlicht, nie in der Laufzeit der Anwendung; das Framework in der Anwendung lädt die Snapshots ohne Neustart
  nach (SPEC-270) und veröffentlicht und migriert beim Start nichts, sondern prüft (SPEC-255 Nr. 7).
- c) Die Defaults stehen in SPEC-259 bis SPEC-265, SPEC-273 und SPEC-278, die Pins der Referenzbestückung in SPEC-282,
  das Gate in SPEC-266, der Vertrag des Skriptgenerators in SPEC-295, die Fehlercodes in SPEC-120 und SPEC-129.
- d) Das Format der Schemadatei und seine Quelle stehen in SPEC-256, Aussagen über die Werkzeuge der Referenzbestückung
  und ihre Quellen in SPEC-282, für den Runner gestützt auf die Dokumentation von Redgate (documentation.red-gate.com,
  abgerufen am 2026-11-22) und auf Maven Central. Was diese Quellen nicht belegen, legt diese Spezifikation selbst fest,
  oder es belegen die Vertragsfälle des Runners und des Generators gegen die Bestückung (SPEC-281 Nr. 3, SPEC-295
  Nr. 5).

### SPEC-253 — Typdeklaration und Registrierung
1. **Typmodul:** Ein Typmodul ist eine eigene Bibliothek (Gradle-Projekt `java-library` bzw. Kotlin-JVM-Bibliothek) und
   damit ein eigenes Maven-Artefakt: Das Typmodul der Anwendung trägt eigene Koordinaten (SPEC-201), die Typartefakte
   der IAM-Module folgen Nr. 7.
   - a) Es enthält ausschließlich Typdeklarationen, Annotationen und reine Datenklassen und hängt nur von den
     Annotationen in `blf-api`, der Kotlin-Standardbibliothek und den JDK-Datentypen nach SPEC-254 ab; die
     Abhängigkeitsregel setzt `architecture-check` auf Modulebene durch (SPEC-076).
   - b) Methoden mit Rumpf (ausgenommen die vom Compiler erzeugten und der Provider nach Nr. 4), `init`-Blöcke,
     Property-Getter mit Rumpf, Zugriffe auf Datei, Netz, Datenbank und Reflection sowie Abhängigkeiten auf Adapter-,
     IAM- oder Kernmodule, auch auf ein anderes Typmodul, verletzen die Regel `ARCH-NEG-12` (SPEC-082);
     `architecture-check` weist sie ab (SPEC-076).
   - c) Das Verbot der Reflection gilt für den Code innerhalb des Typmoduls; gelesen wird es per Reflection im
     Framework-Teil (Nr. 4).
   - d) Ein Typmodul enthält keine Regel, keinen Ausdruck und keinen Prozess: Das sind Regelpakete und
     Prozessdefinitionen ([LH-QA-01](lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
     SPEC-186).
2. **Deklaration:** Ein Objekttyp ist eine Kotlin-`data class` (Java: ein Record oder eine Klasse mit den Annotationen)
   mit `@ObjectType(id = typeId)`; jedes Konstruktorfeld ist ein Attribut mit `attributeId` (Voreinstellung: der
   Feldname; abweichend über `@Attribute(id)`). `typeId` und `attributeId` entsprechen `[a-z][a-z0-9_]*` mit höchstens
   `IDENTIFIER_MAX_LENGTH` Zeichen (SPEC-262) und sind je Typ bzw. je Installation eindeutig. Die Namen der Konstanten
   eines Attributs vom Datentyp `ENUM` (SPEC-254) entsprechen `[A-Za-z][A-Za-z0-9_]*`, weil der CHECK der Spalte sie als
   Zeichenketten in SQL führt (SPEC-256 Nr. 11); sonst endet die Registrierung mit `TYPE_REGISTRATION_INVALID` und dem
   Feldpfad. Ein Attribut ist Pflicht, wenn sein Kotlin-Typ nicht nullbar ist (Java: `@Required`). Eine Relation wird am
   Typ mit `@Relation(id = relationId, target = typeId des Zieltyps, min, max)` deklariert (wiederholbar); das Ziel kann
   ein Typ eines anderen Typmoduls sein und wird bei der Registrierung über alle geladenen Typmodule aufgelöst;
   `relationId` ist installationsweit eindeutig, `min` und `max` sind die Kardinalität (SPEC-125).
3. **Ergänzungen (geschlossene Menge, SPEC-121 Nr. 1):** `@Range(min, max)` (Wertebereich einer Zahl, Grenzen
   eingeschlossen), `@Size(min, max)` (Länge eines Textes in Zeichen bzw. Anzahl der Elemente einer Liste, Grenzen
   eingeschlossen), `@Decimal(precision, scale)` (Pflicht bei `BigDecimal`), `@Unique`, `@Indexed`, `@Calculated` (das
   Attribut setzt nur ein Regelpaket mit `SET_CALCULATED_ATTRIBUTE`, nie ein Command; es ist nullbar) und
   `@Pseudonymized(DETERMINISTIC | TOKENIZED)` (SPEC-235 Nr. 1). Welche Ergänzung für welchen Datentyp zulässig ist,
   legt SPEC-254 Nr. 1 fest.
4. **Registrierung:** Der Bootstrap (SPEC-101) und die Schema-App (SPEC-269) laden die Typmodule über
   `ServiceLoader<TypeModuleProvider>` aus dem Classpath, der zur Buildzeit festgelegt ist; ein Laden von Typmodulen
   zur Laufzeit, aus Datei oder aus dem Netz gibt es nicht (das Nachladen von Snapshots regelt SPEC-270).
   - a) Der Provider ist die einzige Klasse eines Typmoduls mit Inhalt jenseits der Datenklassen: Er nennt nur die Liste
     der Typklassen (eine Property mit Initialisierer, keine Methode mit Rumpf).
   - b) Die Typregistratur (`blf-catalog`) liest Typdeklarationen und Annotationen dieser Klassen per Reflection
     (Kotlin- bzw. Java-Reflection); die Annotationen in `blf-api` haben die Laufzeit-Retention `RUNTIME`, ein
     Annotationsprozessor und eine Vorab-Datei gibt es nicht.
   - c) Weil ein Typmodul weder `init`-Blöcke noch Methoden mit Rumpf noch Abhängigkeiten außer den Annotationen hat,
     hat das Laden der Klassen keine Nebenwirkung; geladen werden nur Klassen aus dem festgelegten Classpath.
   - d) Die Reihenfolge der Konstruktorparameter und der Annotationen geht nicht in das Ergebnis ein, die kanonische
     Form sortiert (SPEC-255 Nr. 2).
   - e) `TypeRegistry.register` prüft Deklarationen, Referenzen und geschlossene Mengen, leitet die Snapshots ab, prüft
     Persistenzversion und Kompatibilität und veröffentlicht sie im Lauf der Schema-App in einer Transaktion; beim Start
     prüft sie nur und veröffentlicht nichts (SPEC-255 Nr. 7).
   - f) Ein Fehler der Deklaration, auch eine fehlende Annotation und ein nicht unterstützter Typ, endet mit
     `TYPE_REGISTRATION_INVALID` und dem Feldpfad `typeId.attributeId` ohne Wert; die Registrierung scheitert als
     Ganzes, ohne Teilzustand.
5. **Typisierter Zugriff:** Der typisierte Zugriff nutzt die Kotlin-Typen. Der Mapper der Typregistratur überträgt
   zwischen Typ und `properties: Map<String, TypedValue>` (SPEC-001); diese Darstellung bleibt die portable Form der
   Ports, Ereignisse und REST-Verträge, und die REST-Verträge liefern und erwarten Felder gemäß Snapshot (SPEC-017,
   SPEC-018, SPEC-215). Die Typdeklaration ändert die Verträge nicht.
6. **Eindeutigkeit:** `@Unique` gilt je Typ und Attribut in der Installation; ein fehlender Wert nimmt an ihr nicht
   teil. Die UnitOfWork prüft sie nach der Pseudonymisierung (SPEC-235 Nr. 4) über die Form des Werts, und der Index des
   Persistenzschemas (SPEC-256 Nr. 4) sichert sie gegen konkurrierende Mutationen: Ein Verstoß, den die Prüfung oder die
   Datenbank erkennt, ist `UNIQUENESS_VIOLATED` ohne Wert, ohne Instanz und ohne Ereignis. Bei `DETERMINISTIC` prüft die
   UnitOfWork die Gleichheitsformen des Werts unter allen lesbaren Schlüsseln (SPEC-235 Nr. 7) gegen die gespeicherten
   Gleichheitsformen anderer Objekte, und der eindeutige Index der Formtabelle (SPEC-256 Nr. 10) sichert sie in der
   Datenbank, auch für zwei gleichzeitige Mutationen im Moment eines Schlüsselwechsels: Solange der frühere Schlüssel
   lesbar ist, bilden beide Mutationen ihre Gleichheitsformen auch unter ihm, gleich ob ihr Schlüsselbestand den neuen
   Schlüssel schon enthält, und die zweite Einfügung derselben Form verletzt den Index.
7. **Typartefakte der IAM-Module:** Jedes IAM-Modul mit eigenen Objekttypen liefert sie als eigenes Typartefakt:
   `open-iam-identity-types` (Typ `identity`), `open-iam-access-types` (Typ `role`) und
   `open-iam-provisioning-types` (Typ `account`: das verwaltete Konto einer Identität in einem Ziel). Jedes ist ein
   Typmodul nach Nr. 1, enthält nur Typdeklarationen und Annotationen, hängt nur von `blf-api` ab und registriert sich
   über `ServiceLoader<TypeModuleProvider>`; es ist nicht Teil des Moduls mit der Logik (`open-iam-identity`,
   `open-iam-access`, `open-iam-provisioning`). Die Typartefakte werden in die Anwendung und in die Schema-App in
   derselben Version über `open-iam-bom` eingebunden (SPEC-110); die Prüfung beim Start und der Lauf der Schema-App
   leiten damit für dieselben Typen denselben Snapshot-Digest ab, und die Version
   des Typartefakts folgt dem IAM-Release-Train (SPEC-200). Das Grundschema ohne Typbezug (Outbox, Audit, Lebenszyklus,
   Aufträge, Snapshots, Versionszeichen) ist kein Typ, sondern eine Ressource des Moduls (SPEC-256 Nr. 1).
8. **Erweiterung eines Framework-Typs:** Das Framework gibt einen Typ mit `@Extensible` an seiner Typklasse frei;
   freigegeben sind genau `identity`, `role` und `account` (geschlossene Menge, SPEC-121 Nr. 1), nicht die internen
   Datensätze des Grundschemas, die keine Typen sind.
   - a) Ein Typ im Typmodul der Anwendung wird nicht erweitert, sondern geändert.
   - b) Ein freigegebener Typ wird mit einer Datenklasse im Typmodul der Anwendung erweitert, die
     `@ExtendsType(typeId = "identity")` trägt: Ihre Konstruktorfelder sind zusätzliche Attribute des Typs, und die
     Ergänzungen (`@Range`, `@Size`, `@Decimal`, `@Unique`, `@Indexed`, `@Pseudonymized`, `@Calculated`) gelten nach
     SPEC-254 Nr. 1 wie bei jedem Attribut.
   - c) Regeln:
     - (a) Die `attributeId` einer Erweiterung beginnt mit `x_` (Setzung dieser Spezifikation); das Framework vergibt
       nie einen Namen mit diesem Präfix, damit ein späteres Attribut des Frameworks nicht mit einer Erweiterung
       kollidiert.
     - (b) Ein Erweiterungsattribut ist nullbar; ein Pflichtattribut ist nur mit `@MigratesFrom` und dem Schritt
       `DEFAULT` zulässig (SPEC-255 Nr. 4).
     - (c) Eine doppelte `attributeId` (auch zwischen zwei Erweiterungen), ein Name ohne das Präfix, ein Attribut mit
       dem Namen eines Attributs des Frameworks (Überschreiben), eine Erweiterung eines Typs ohne `@Extensible` oder mit
       unbekannter `typeId` und `@ExtendsType` zusammen mit `@ObjectType` an derselben Klasse sind
       `TYPE_REGISTRATION_INVALID` mit Feldpfad ohne Wert.
     - (d) Attribute des Frameworks sind nicht überschreibbar, nicht änderbar und nicht entfernbar.
   - d) Dieselbe Prüfung läuft bei jeder Registrierung und in `make schema-check` (SPEC-266); ein Versionssprung des
     Frameworks, der den Zieltyp nicht mehr freigibt oder ein Attribut mit dem Namen einer Erweiterung einführt, wird
     dort, im Lauf der Schema-App und bei der Prüfung beim Start fail-closed erkannt (`TYPE_REGISTRATION_INVALID`).
9. **Zusammenführung und Zugriff:** Die Ableitung führt je erweitertem Typ die Attribute des Frameworks und alle
   Erweiterungen deterministisch zu einem Snapshot, einer Tabelle `obj_<typeId>` und einer Historientabelle zusammen
   (SPEC-255, SPEC-256 Nr. 2); die kanonische Form sortiert nach `attributeId`, der Digest umfasst die Erweiterungen und
   ist von der Reihenfolge der Typmodule und der Erweiterungen unabhängig. Ein Erweiterungsattribut ist im Snapshot, in
   `properties`, in den REST-Verträgen, in Regeln und in der Pseudonymisierung ein Attribut wie jedes andere; der
   Snapshot trägt keinen Hinweis auf seine Herkunft. Typisierter Zugriff: Die Erweiterung wird über die
   Erweiterungsklasse im Typmodul der Anwendung gelesen und geschrieben, die auf dasselbe `ObjectInstance` abgebildet
   wird wie die Klasse des Frameworks (zwei Sichten auf dasselbe Objekt; der Mapper der Typregistratur unterstützt
   mehrere Sichten je Typ). Eine Sicht überträgt und ändert nur die Attribute, die ihre Klasse kennt; alle anderen
   Attribute des Objekts bleiben bei einer Änderung unverändert.
10. **Attribute der Typen `role` und `account`:** Die Typartefakte nach Nr. 7 deklarieren für `role` und `account` nur,
    was der Lebenszyklus der Identität und die Provisionierung brauchen
    ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung),
    [LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-optionales-provisionierungsziel),
    [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität)); alles Weitere ist eine Erweiterung nach Nr. 8.
    - a) `role`: `name` (Text, Pflicht, `@Unique`, `@Size(1, 255)`) ist der stabile Schlüssel, über den die
      Positivliste der Abbildung eines Ziels die Rolle einer Rolle, Gruppe oder Policy des Ziels zuordnet (SPEC-137
      Nr. 8). Die Zuweisung einer Rolle an eine Identität ist die Relation `role_assignment` am Typ `role` mit dem Ziel
      `identity` (`min` 0, ohne Obergrenze); sie ist eine Zuweisung im Sinn von SPEC-225 Nr. 1 und wird bei `LEFT`
      entzogen (SPEC-224 Nr. 5).
    - b) `account`: das verwaltete Konto einer Identität in einem Ziel, mit `targetId` (Text, Pflicht; die Zielkennung
      der Konfiguration, SPEC-093), `externalId` (Text, Pflicht; die externe Kennung nach SPEC-138 Nr. 1, bei JDBC die
      Schlüsselwerte in kanonischer Textform), `state` (`enum` mit `ACTIVE` und `DISABLED`; der zuletzt durch Lesen
      verifizierte Zustand des Kontos) und der Relation `account_of` mit dem Ziel `identity` (`min` 1, `max` 1). Je
      Identität und `targetId` gibt es höchstens ein `account`.
    - c) `account` schreibt allein die Provisioning-Komponente (SPEC-122), in der Transaktion, in der ein Auftrag
      `VERIFIED` wird: Sie legt das Objekt an, sobald das Zielobjekt verwaltet ist (SPEC-138 Nr. 8), setzt `state` nach
      dem verifizierten Zustand und entfernt das Objekt mit dem verifizierten Löschen (SPEC-225 Nr. 6). Ein Command der
      Driving Ports und eine Operation eines Regelpakets schreiben `account` nie; Regeln lesen es (SPEC-186 Nr. 3).

### SPEC-254 — Datentypen und Typabbildung
Die Datentypen des Snapshots sind geschlossen (SPEC-121 Nr. 1); jeder andere Typ eines Feldes wird mit
`TYPE_REGISTRATION_INVALID` abgewiesen. Die Spalte „Schemaformat“ nennt den Typ im neutralen Schemaformat der
Schemadatei (SPEC-256); „Beleg“ nennt die Stelle der Formatbeschreibung, des Anwenderhandbuchs von d-migrate (AH), der
Quelle des Formats (SPEC-256).

| Kotlin-/Java-Typ | Datentyp | Schemaformat: Typ und Attribute | Beleg |
|---|---|---|---|
| `String` | `TEXT` | `text`; `max_length` nur bei `@Size(max)` an einem nicht pseudonymisierten Attribut, sonst ohne Längenangabe | AH Anhang C und F.3: `text` ist VARCHAR(n) bzw. TEXT, `max_length` ist Attribut von `text` |
| `Long`, `Int`, `Short` (auch Java-Entsprechungen) | `INTEGER` (64 Bit) | `biginteger` | AH Anhang C: `biginteger` ist BIGINT; `integer` ist 32 Bit und wird nicht verwendet |
| `BigDecimal` | `DECIMAL` | `decimal` mit `precision` und `scale` aus `@Decimal` | AH F.3: `precision` und `scale` sind Pflicht |
| `Boolean` | `BOOLEAN` | `boolean` | AH Anhang C |
| `LocalDate` | `DATE` | `date` | AH Anhang C |
| `Instant` | `DATETIME` (UTC-Zeitpunkt) | `datetime` mit `timezone: true` | AH F.3: `timezone: true` ist `WITH TIME ZONE` |
| `UUID` | `UUID` | `uuid` | AH Anhang C |
| `enum class` | `ENUM` | `text` ohne `max_length` und in `constraints` der Tabelle der CHECK `{ name: ck_<spalte>, type: check, expression: "<spalte> IN ('<wert>', …)" }` (SPEC-256 Nr. 11): der Wert der Spalte ist der Name der Konstante, die Werte stehen aufsteigend nach der Bytefolge ihrer Namen in UTF-8; die Reihenfolge der Deklaration führt nur der Snapshot (`enumValues`), und die UnitOfWork prüft die Werteliste (Nr. 2). Eine andere Reihenfolge der Konstanten ändert die Version des Snapshots (SPEC-255 Nr. 2), nicht die Schemadatei, und erzeugt kein Skript | AH F.7 (`type: check` mit `expression`); als Werteliste der Spalte behandelt ihn der Skriptgenerator nach `GEN-04` (SPEC-295 Nr. 4). `type: enum` und benannte Typen (`custom_types`) führt die Schemadatei nicht (SPEC-256 Nr. 1); die Gründe an der Referenzbestückung stehen in SPEC-282 Nr. 2 e) |
| `List<String>`, `List<Long>` | `LIST` | `json` | AH Anhang C: `json` ist auf allen Dialekten vorhanden; `array` hat nur PostgreSQL als echten Typ (Anhang C), deshalb wird es nicht verwendet |
| `@Pseudonymized` an einem `String` | `TEXT` (Pseudonym) | `text` ohne `max_length`, auch bei `@Size(max)` (die Spalte trägt nur die Form, deren Länge ihr Format auf höchstens 111 Zeichen begrenzt, SPEC-263); bei `DETERMINISTIC` zusätzlich die Formtabelle (SPEC-256 Nr. 10). Ein Wechsel nach SPEC-241 Nr. 1 lässt die Spalte damit unverändert oder entfernt die `max_length` eines `@Size(max)` des vorigen Stands; beides ist eine Spaltenänderung, die der Generator der Referenzbestückung ohne Overlay erzeugt (SPEC-282 Nr. 2 d)) | SPEC-263; AH F.3 |

1. **Zulässige Ergänzungen:** `@Range` an `INTEGER` und `DECIMAL`; `@Size` an `TEXT` und `LIST`; `@Decimal` nur an
   `DECIMAL` (dort Pflicht); `@Unique` und `@Indexed` an jedem Datentyp außer `LIST`; `@Pseudonymized` nur an `TEXT`;
   `@Calculated` an jedem nullbaren Attribut außer einem pseudonymisierten. Jede andere Kombination wird mit
   `TYPE_REGISTRATION_INVALID` abgewiesen.
2. **Prüfung statt Constraint:** Wertebereich, Länge, Kardinalität und die Werteliste eines `ENUM` prüft die UnitOfWork
   am Klartext (SPEC-235 Nr. 4); das Persistenzschema leitet dafür keinen eigenen CHECK-Constraint ab, weil ein
   Constraint im neutralen Format einen SQL-Ausdruck trägt (AH F.7) und damit vom Dialekt abhängt. Ausnahme ist `ENUM`:
   Die Werteliste setzt zusätzlich die Datenbank durch, mit genau einem benannten CHECK je Spalte in `constraints` der
   Tabelle (SPEC-256 Nr. 11); sein Ausdruck `<spalte> IN (…)` ist die Form, die der Skriptgenerator als Werteliste der
   Spalte behandelt (`GEN-04`, SPEC-295 Nr. 4).
3. **Dialekt:** Die Abbildung gilt für den Dialekt `PERSISTENCE_DIALECT` (SPEC-260). Ein weiterer Dialekt gilt nach
   SPEC-187 Nr. 2, sobald er die Port-Contract-Fixtures besteht; die Tabelle der Typen je Dialekt führt AH Anhang C.
4. **Erweiterungsattribute:** Für ein Erweiterungsattribut (SPEC-253 Nr. 8) gelten dieselben Datentypen, Ergänzungen und
   Abbildungen wie bei jedem Attribut; seine Spalte heißt `a_<attributeId>` (also `a_x_<name>`, SPEC-256 Nr. 2).

### SPEC-255 — Snapshot-Ableitung, Kompatibilität und Migrationsstrategie
1. **Ableitung:** Aus der Deklaration eines Typs entsteht je Typ ein `SchemaSnapshot` (SPEC-002). `propertyDefinitions`
   führen je Attribut:

   ```text
   {
     attributeId, dataType, required, range?, size?, decimal?, enumValues?, unique, indexed, calculated,
     pseudonymization
   }
   ```

   `relationDefinitions` führen je Relation `{ relationId, targetTypeId, min, max }`. Die Ableitung ist eine reine
   Funktion der Deklaration: Sie liest weder Datenbank noch Uhr noch Umgebung. Bei einem erweiterten Typ sind die
   Attribute des Frameworks und die Erweiterungen (SPEC-253 Nr. 9) ein Snapshot.
2. **Kanonische Form und Version:** Die kanonische Form ist JSON in UTF-8 ohne Leerraum, mit aufsteigend sortierten
   Schlüsseln, Attributen (nach `attributeId`), Relationen (nach `relationId`) und `enumValues` (in der Reihenfolge der
   Deklaration), Zahlen als Dezimaltext (die Erweiterungen eines Typs sind Attribute wie die übrigen und gehen in den
   Digest ein). `version` ist `sha256:` und die 64 Hexziffern des Digests `SCHEMA_DIGEST`
   (SPEC-259) über die kanonische Form ohne `version`. Dieselbe Deklaration ergibt in jeder Runtime dieselbe Version,
   unabhängig von der Reihenfolge der Deklarationen im Quelltext.
3. **Kompatibilität (geschlossene Mengen):** *Kompatibel* sind ein neuer Typ, ein neues nullbares Attribut, eine neue
   Relation mit `min` 0, ein weiterer Wertebereich, eine größere Länge oder der Wegfall von `@Size(max)`, eine
   Erweiterung von `@Decimal` (`scale` wird nicht kleiner, und die Stellen vor dem Komma, `precision` − `scale`, werden
   nicht weniger), ein zusätzlicher Wert eines `ENUM` (ein Skript mit `destructiveCount` 0, ohne Freigabe), eine andere
   Reihenfolge der Werte eines `ENUM` (neue Version des Snapshots, Schemadatei unverändert, kein Skript), das Hinzufügen
   und das Entfernen von `@Indexed` sowie das Entfernen von `@Unique`. *Inkompatibel* sind die Änderung des Datentyps,
   ein neues Pflichtattribut, der Wechsel von nullbar zu nicht nullbar, ein engerer Wertebereich oder eine kleinere
   Länge (auch ein neues `@Size(max)` an einem Attribut ohne Höchstlänge), jede andere Änderung von `@Decimal`, ein
   entferntes Attribut, ein entfernter Typ oder eine entfernte Relation, ein entfernter oder umbenannter Wert eines
   `ENUM` (ein Umbenennen ist ein entfernter und ein zusätzlicher Wert), eine engere Kardinalität, ein neues `@Unique`
   und jede Änderung von `pseudonymization`. Eine inkompatible Änderung von `@Decimal` deckt kein Schritt der Strategie
   (Nr. 4) ab; sie ist stets `SCHEMA_INCOMPATIBLE`. Die Klassifikation hängt nicht am Skriptgenerator: Erzeugt er das
   Skript einer Änderung nicht, auch einer kompatiblen, meldet er `BLOCKED`, und Stufe 2 endet mit `FAIL` und
   `SCHEMA_GENERATION_BLOCKED` (SPEC-257 Nr. 4, `GEN-06`); die Grenzen der Referenzbestückung stehen in SPEC-282
   Nr. 2 d). Ein entfernter Wert eines `ENUM` ist nicht destruktiv im Sinn von
   [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen): Das Skript verengt nur den CHECK
   (`destructiveCount` 0); trägt Bestand den Wert noch, scheitert es und wird zurückgerollt (`SCHEMA_MIGRATION_BLOCKED`,
   SPEC-257 Nr. 4). Ein Umbenennen eines Attributs gibt es nicht; es ist ein entferntes und ein neues Attribut, es sei
   denn, die Strategie nennt den Schritt `RENAME`. Für Erweiterungsattribute gilt dasselbe: Ein neues nullbares
   Erweiterungsattribut ist kompatibel, das Entfernen eines Erweiterungsattributs inkompatibel (Strategie mit `DROP`
   nötig).
4. **Migrationsstrategie:** Eine inkompatible Änderung braucht am Typ eine Deklaration `@MigratesFrom(version, steps)`
   mit der Version, von der sie ausgeht, und Schritten aus der geschlossenen Menge `DEFAULT(attributeId, wert)` (setzt
   für fehlende Werte eine Konstante), `RENAME(von, nach)`, `DROP(attributeId)` (entfernt die Werte; destruktiv und nur
   mit `confirmDestructive = true`), `PSEUDONYMIZE(attributeId)` (nur für die Wechsel nach SPEC-241 Nr. 1) und
   `REPLACE_VALUE(attributeId, von, nach)` (nur für ein `ENUM`: setzt jeden Bestandswert `von`, einen Wert, den die
   neue Werteliste nicht mehr führt, auf `nach`, einen Wert der neuen Werteliste; sonst `TYPE_REGISTRATION_INVALID`).
   Ein entfernter oder umbenannter Wert eines `ENUM` ohne `REPLACE_VALUE` für ihn und ohne `DROP` des Attributs ist
   `SCHEMA_INCOMPATIBLE`. `REPLACE_VALUE` läuft wie jeder Schritt als `SchemaMigrationRun` nach `expand` und vor
   `contract` (SPEC-256 Nr. 9, SPEC-271 Nr. 2).
   - a) Die Deklaration ist Daten ohne Logik (Nr. 1 der SPEC-253). Bei einem erweiterten Typ (SPEC-253 Nr. 8) steht
     `@MigratesFrom` für die Attribute des Frameworks an der Typklasse des Frameworks und für die Erweiterungsattribute
     an der `@ExtendsType`-Klasse, die sie deklariert; ein Schritt nennt nur Attribute seiner Klasse. `version` ist in
     beiden Fällen die Version des zusammengeführten Snapshots. Die Ableitung vereinigt die Schritte aller Klassen eines
     Typs mit derselben `version` zu einer Strategie; nennen zwei Schritte dasselbe Attribut, ist das
     `TYPE_REGISTRATION_INVALID`.
   - b) Eine Strategie, die die Differenz zwischen `version` und dem abgeleiteten Stand nicht vollständig abdeckt (etwa
     ein neues Pflichtattribut ohne `DEFAULT`), ist `SCHEMA_INCOMPATIBLE`.
   - c) Die Strategie läuft als
     `SchemaMigrationRun { runId, typeId, fromVersion, toVersion, status, processed, total, cursor }` mit `status`
     `PENDING`, `RUNNING`, `COMPLETED`, `QUARANTINED`, in Gruppen von `SCHEMA_MIGRATION_BATCH_SIZE` (SPEC-265),
     Wiederholung, Lease und Wiederaufnahme wie bei den Recalculation-Aufträgen (SPEC-213, SPEC-004); ein Objekt trägt
     nach dem Lauf `schemaVersion` = `toVersion`, ohne dass sich `version` ändert oder `ObjectChanged.v1` entsteht.
   - d) Bis zum Abschluss bleiben Objekte der alten Version mit ihrer `schemaVersion` lesbar; die Meldung bei einer
     fehlenden Strategie nennt Anzahl und betroffene Typen.
   - e) **Anwendbarkeit:** Die Ableitung wendet eine `@MigratesFrom` nur an, wenn ihre `version` der Version des Typs im
     Ausgangsstand gleicht. Eine Deklaration, für die das nicht gilt, etwa die Strategie eines früheren Release, die am
     Typ stehen bleibt, ist ohne Wirkung: Sie zählt weder für b) noch für die Klassifikation nach Nr. 7 und legt keinen
     Lauf nach c) an. Ausgangsstand ist im Build (Stufen 1 und 2, SPEC-257 Nr. 2) und im Lauf der Schema-App der letzte
     Eintrag von `snapshotStands` im Manifest (SPEC-278 Anm. 4), dessen `snapshotVersions` nicht die abgeleiteten sind;
     beim Start ist er `fromSnapshotVersions` des Versionszeichens (SPEC-257 Nr. 5), das die Schema-App aus demselben
     Eintrag schreibt. Gibt es keinen solchen Eintrag (Anfangsstand) oder führt er den Typ nicht, wendet die Ableitung
     für ihn keine Strategie an. Eine Rücknahme wendet keine Strategie an (SPEC-257 Nr. 7 b)). Die Ableitung liest dafür
     nur Manifest bzw. Versionszeichen, weder Objektdaten noch die Struktur der Datenbank; die Snapshots nach Nr. 1
     hängen nicht davon ab.
5. **Pseudonymisierung:** Ein Wechsel von `pseudonymization` ist inkompatibel und privilegiert: Er verlangt die
   Strategie mit dem Schritt `PSEUDONYMIZE` und die Freigabe nach Nr. 6; Wechsel, Lauf und Schlüsselwechsel führt
   SPEC-241.
6. **Freigabe einer privilegierten Änderung:** Einen Lauf der Schema-App, der `pseudonymization` ändert, gibt vorab
   ein zweiter Principal mit der Berechtigung `schema.pseudonymization.approve` über das Kommando `approve` der
   Schema-App frei (Art `PSEUDONYMIZATION`, Deny-by-default); Datensatz, Bindung an das Release, Gültigkeit und Prüfung
   im Lauf stehen in SPEC-269 Nr. 8. Mit gültiger Freigabe veröffentlicht der Lauf den Snapshot und legt den Lauf der
   Pseudonymisierung an (SPEC-241 Nr. 3). Fehlt sie, endet der Lauf mit `SCHEMA_CHANGE_NOT_APPROVED`, auch bei eigener
   Persistenz, und veröffentlicht nichts; der zuletzt aktive Snapshot bleibt aktiv, der Bestand unverändert, und der
   Versuch wird als Ablehnung auditiert (SPEC-123).
7. **Reihenfolge der Registrierung (Schema-App und Prüfung beim Start):**
   - (1) Typmodule laden und Deklarationen prüfen (SPEC-253),
   - (2) Snapshots ableiten und Versionen bilden,
   - (3) bei `blf-persistence-jdbc` die Version des Persistenzschemas prüfen (SPEC-257 Nr. 5),
   - (4) je Typ gegen den aktiven Snapshot vergleichen: gleiche `version` ändert nichts; ein kompatibler Nachfolger wird
     veröffentlicht; ein inkompatibler Nachfolger wird nur mit Strategie (und bei Privileg mit Freigabe) veröffentlicht
     und legt den Lauf an, sonst `SCHEMA_INCOMPATIBLE` bzw. `SCHEMA_CHANGE_NOT_APPROVED`; eine `version`, die einen
     früheren Stand als den aktiven bezeichnet (kleinere `ordinal` im `SnapshotLifecycle`), ist `SCHEMA_INCOMPATIBLE`
     und wird nicht erneut veröffentlicht,
   - (5) alle Veröffentlichungen gemeinsam in einer Transaktion: Der vorige Snapshot geht nach `RETIRED`, der neue nach
     `PUBLISHED`, und die `ordinal` zählt je Typ fortlaufend.
   - Scheitert ein Typ, scheitert die Registrierung als Ganzes. Eine Auswertung pinnt den bei ihrem Start aktiven
     Snapshot (SPEC-027, SPEC-119 Nr. 2).
   - Nur die Schema-App veröffentlicht (Schritt 5, SPEC-269 Nr. 3), auch bei eigener Persistenz (SPEC-256 Nr. 8). Beim
     Start führt das Framework die Schritte 1 bis 3 und den Vergleich nach Schritt 4 nur als Prüfung aus, veröffentlicht
     und migriert nichts und startet nur, wenn jede aus den registrierten Typen abgeleitete `version` der des aktiven
     Snapshots gleicht (Digest-Gleichheit; einen neueren Stand, der die Regeln von
     [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration) erfüllt, lädt nur eine laufende Instanz nach,
     SPEC-270 Nr. 3 (d)); sonst endet der Start mit `SCHEMA_VERSION_MISMATCH`, ohne Schreibzugriff (fail-closed). Mit
     `blf-persistence-jdbc` weicht bei den Typen eines früheren Stands schon das Versionszeichen vom abgeleiteten Digest
     ab, und der Start endet vor Schritt 4 (Schritt 3).
   - Die Rücknahme (SPEC-271 Nr. 4) ist die einzige Ausnahme von der Regel, dass ein früherer Stand nicht erneut
     veröffentlicht wird; sie gilt nur mit `SCHEMA_ALLOW_ROLLBACK` `true` (SPEC-289). Früher ist ein Stand, wenn die
     abgeleitete `version` eines Typs einen früheren Snapshot dieses Typs bezeichnet; dieselbe Größe gilt in Stufe 2
     (SPEC-257 Nr. 2) und im Lauf der Schema-App, nie der Digest der Schemadatei. Das gilt auch für einen Stand, den
     eine Rücknahme zurückgenommen hat: Ein Release, das ihn wieder einführt, ist selbst eine Rücknahme (Grund
     `ROLLBACK`) und endet ohne `SCHEMA_ALLOW_ROLLBACK` `true` mit `SCHEMA_INCOMPATIBLE`.

### SPEC-256 — Persistenzschema: Ableitung der Schemadatei
Der Adapter `blf-persistence-jdbc` leitet aus den Snapshots eine Schemadatei im neutralen Schemaformat Version `1.0` ab
(`schema_format: "1.0"`; Quelle des Formats ist das Anwenderhandbuch von d-migrate, Anhang F, am Tag `v1.13.0`, im
Folgenden AH) und erzeugt selbst kein DDL: Die DDL erzeugt der Skriptgenerator im Build aus dieser Datei (Stufe 2,
SPEC-257 Nr. 2, SPEC-295). Die Ableitung (Stufe 1) läuft im Framework-Teil der Schema-App (SPEC-269), die den Adapter
als Bibliothek nutzt, und beim Start in der Anwendung nur für den Vergleich mit dem Versionszeichen (SPEC-257 Nr. 5).
1. **Datei:** `schema_format: "1.0"`, `name: "open-iam"`, `version: "1.0.0"` (konstant; die Version des Schemas ist der
   Digest nach Nr. 6, nicht dieses Feld; das Format verlangt für `version` nur eine nichtleere Zeichenkette, und die
   Pflichtfelder des Kopfs sind `schema_format`, `name` und `version`, AH Anhang F.1) und `tables`; `custom_types` führt
   die Datei nicht (SPEC-254). Das Grundschema des Adapters (Outbox, Audit, Neuberechnungsaufträge, Löschprotokoll,
   Snapshots und ihr Lebenszyklus, Tresor, `blf_schema_state`, `blf_schema_approval`) liegt als versionierte Ressource
   im Adapter, trägt den Präfix `blf_` und ist Teil derselben Datei und desselben Digests. Module mit eigenen
   Datensätzen (etwa `open-iam-identity` mit dem Lebenszyklus der Identität, SPEC-224, und `open-iam-provisioning` mit
   den Aufträgen) liefern ihr Grundschema (die Datensätze ohne Typbezug) als eigene Ressource mit dem Präfix `iam_` und
   ihre Objekttypen als Typartefakte nach SPEC-253 Nr. 7; die Schema-App liest die Ressourcen der Module aus dem
   Classpath, ohne eine Klasse dieser Module zu laden; der generische Kern kennt sie nicht.
2. **Tabellen je Typ:** `obj_<typeId>` mit den Spalten `id` (`uuid`, Primärschlüssel), `schema_version` (`text`,
   Pflicht), `version` (`biginteger`, Pflicht) und je Attribut `a_<attributeId>` (Typ nach SPEC-254, `required: true`
   bei einem Pflichtattribut, kein `default`); `obj_<typeId>_history` mit `id`, `version`, `schema_version` und `state`
   (`json`: die Eigenschaften der Version, bei pseudonymisierten Attributen nur die Form), Primärschlüssel
   `[id, version]`. Bei einem erweiterten Typ (SPEC-253 Nr. 9) trägt dieselbe Tabelle auch die Spalten der Erweiterungen
   (`a_x_<name>`) und `state` alle Attribute; es gibt keine zweite Tabelle je Erweiterung. Jede Tabelle der Schemadatei
   hat einen Primärschlüssel; das hält die Ableitung selbst, nicht der Skriptgenerator (Referenzbestückung: SPEC-282
   Nr. 2 d)).
3. **Tabellen je Relation:** `rel_<relationId>` mit `relation_id` (`uuid`, Primärschlüssel), `source_id` und `target_id`
   (je `uuid`, Pflicht, `references` auf `obj_<Typ>.id` mit `on_delete: restrict`) und `version` (`biginteger`);
   `restrict` entspricht dem Löschen mit `OBJECT_REFERENCED` (SPEC-125) auf Ebene der Datenbank (AH F.5). Die
   Kardinalität prüft die UnitOfWork; hat die Relation `max` 1, kommt ein eindeutiger Index auf `source_id` hinzu.
4. **Eindeutigkeit und Indizes:** `@Unique` ergibt `indices` mit `unique: true` auf der Spalte, `@Indexed` einen Index
   ohne `unique` (AH F.6, Art `btree`, der Standard). Ein pseudonymisiertes Attribut erhält stets einen Index auf seiner
   Spalte, auch ohne `@Indexed` (mit `unique: true` nur bei `@Unique`), weil die Gleichheitsauswahl ihn bei `TOKENIZED`
   nutzt (SPEC-238 Nr. 3, [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)) und der Wechsel von
   `TOKENIZED` auf `DETERMINISTIC` (SPEC-241 Nr. 1) die Spalte damit unverändert lässt; bei `DETERMINISTIC` tragen
   Auswahl und Eindeutigkeit über alle lesbaren Schlüssel die Formtabelle (Nr. 10). Bei einem pseudonymisierten Attribut
   trägt der Index die Form, nie einen Klartext; er dient der Gleichheit und der Eindeutigkeit, und das Framework bietet
   über ihn keine Ordnung an (SPEC-238 Nr. 2). Die Namen sind `ux_` bzw. `ix_` und die ersten 16 Hexziffern von SHA-256
   über `<Tabelle>.<Spalte>` (19 Zeichen). Der Skriptgenerator übernimmt explizite Namen unverändert (`GEN-05`, SPEC-295
   Nr. 4); PostgreSQL kürzt Bezeichner über 63 Byte. Mit `IDENTIFIER_MAX_LENGTH` (SPEC-262) bleibt jeder Name, den der
   Adapter vergibt, darunter (der CHECK eines `ENUM` `ck_a_<attributeId>` höchstens 45 Byte), ebenso der Name eines
   Fremdschlüssels, den der Generator der Referenzbestückung vergibt (`fk_<Tabelle>_<Spalte>` höchstens 57 Byte,
   SPEC-282 Nr. 2 d)); einen CHECK leitet die Ableitung nur für ein `ENUM` ab (SPEC-254 Nr. 2, SPEC-256 Nr. 11).
5. **Namen:** Tabellen tragen die Präfixe `obj_`, `rel_`, `pfm_` (Nr. 10), `blf_` oder `iam_`, Attributspalten den
   Präfix `a_`. Kein Name beginnt mit einem Präfix, den der Skriptgenerator der Bestückung für eigene Objekte vorbehält
   (Referenzbestückung: SPEC-282 Nr. 2 d)). Ein reserviertes Wort stört die erzeugten Skripte nicht (`GEN-05`); der
   Präfix `a_` hält die Spalten auch ohne Anführungszeichen abfragbar.
6. **Kanonische Form und Digest:** UTF-8, Zeilenende LF, Schlüssel aufsteigend, Tabellen nach Namen, die Einträge in
   `constraints` nach `name`, die Werte eines `ENUM` nach Nr. 11 a).
   `persistenceSchemaDigest` ist `SCHEMA_DIGEST` (SPEC-259) über die Bytes der Datei. Dieselben Snapshots, dieselbe
   Phase (Nr. 9), derselbe Ausgangsstand (SPEC-255 Nr. 4 e)) und dieselbe Version des Adapters ergeben byte-gleiche
   Dateien in jeder Runtime; die Erweiterungen
   eines Typs gehen in die Datei und damit in den Digest ein.
7. **Tresor:** Der Tresor der rückführbaren Pseudonyme liegt nach SPEC-236 Nr. 1 in einem eigenen Schema mit eigener
   Rolle. Das Schemaformat drückt weder Namensräume noch Rollen oder Rechte aus (AH Anhang F), und der Skriptgenerator
   erzeugt die Bezeichner ohne Namensraum (`GEN-05`); Namensraum und Rolle legt deshalb der Betreiber an (SPEC-202
   Nr. 9), und die Schemadatei führt die Tabellen des Tresors unter dem Präfix `blf_vault_`.
8. **Eigene Persistenz:** Wie eine eigene Persistenz anstelle von `blf-persistence-jdbc` ihr Schema anlegt und migriert,
   legt das Framework nicht fest; den Stand der Typen veröffentlicht auch dann nur die Schema-App (SPEC-269), und beim
   Start veröffentlicht und migriert das Framework nichts, sondern prüft (SPEC-255 Nr. 7). Als Hilfsartefakt liegen die
   Schemadatei (`make schema-derive`) und die erzeugten Skripte samt Manifest (`make schema-scripts`, SPEC-278) vor,
   ausführbar etwa mit Flyway, Liquibase oder einem anderen Werkzeug. Für Flyway sind sie unmittelbar verwendbar. Für
   Liquibase bleibt das Up-Skript Datei gegen Datei die Grundlage (SPEC-257 Nr. 2); was die Referenzbestückung dafür
   zusätzlich erzeugt, steht in SPEC-282 Nr. 2 a). Die eigene Persistenz besteht die Port-Contract-Fixtures (SPEC-078),
   darunter `UNIQUENESS_VIOLATED` und `OBJECT_REFERENCED`; die Verwendung der Artefakte ist Hilfe, kein Zwang.
9. **Phase:** Die Ableitung kennt die Phase `expand` (Voreinstellung) und `contract` (SPEC-271 Nr. 2). `expand` leitet
   ein Attribut, das eine anwendbare Migrationsstrategie (SPEC-255 Nr. 4 e)) auffüllt, ohne `required: true` ab, lässt
   gegenüber dem Ausgangsstand entfernte Attribute und Typen bestehen und führt bei einem `ENUM` mit gegenüber dem
   Ausgangsstand entfernten Werten im CHECK die Vereinigung aus alter und neuer Werteliste, sortiert nach Nr. 11 a);
   `contract` leitet die endgültige Datei mit der neuen Werteliste ab. Ohne Änderung, die eine anwendbare Strategie
   braucht, sind beide Dateien byte-gleich; das gilt für jede Rücknahme, die keine Strategie anwendet (SPEC-257
   Nr. 7 b)). Das Versionszeichen nennt die Phase (SPEC-257 Nr. 5), und der Start leitet die Datei für diese Phase ab,
   mit dem Ausgangsstand aus dem Versionszeichen.
10. **Formtabelle eines stabilen Attributs:** Jedes Attribut mit `pseudonymization` `DETERMINISTIC` erhält eine
    Tabelle der Gleichheitsformen (SPEC-235 Nr. 7) `pfm_` und die ersten 16 Hexziffern von SHA-256 über
    `<typeId>.<attributeId>` (20 Zeichen) mit den Spalten `id` (`uuid`, Pflicht, `references` auf `obj_<typeId>.id` mit
    `on_delete: restrict`), `key_id` (`text`, Pflicht, `max_length` 64, SPEC-236 Nr. 3) und `form` (`text`, Pflicht,
    `max_length` = `PSEUDONYM_COLUMN_MAX_LENGTH`), Primärschlüssel `[id, key_id]`: je Objekt und lesbarem Schlüssel
    eine Zeile.
    - a) Auf `form` liegt genau ein Index, mit `unique: true` genau bei `@Unique`; Name nach Nr. 4 über
      `<Tabelle>.form`. Weil die Form die `keyId` enthält (SPEC-237 Nr. 3), ist dieser Index die Eindeutigkeit über
      Attribut, `keyId` und Form.
    - b) Eine Tabelle je Attribut, nicht eine gemeinsame mit einer Spalte für das Attribut: `@Unique` gilt je Attribut,
      und die Schemadatei leitet Indizes nur über ganze Spalten ab (Nr. 4); ein Teilindex trüge wie ein CHECK einen
      SQL-Ausdruck und hinge vom Dialekt ab (SPEC-254 Nr. 2). So bildet ein gewöhnlicher Index die Eindeutigkeit genau
      dieses Attributs ab, und das Hinzufügen oder Entfernen von `@Unique` ändert wie bei der Spalte nur den Index.
    - c) Der Name ist abgeleitet statt aus `typeId` und `attributeId` zusammengesetzt, weil dieser bis zu 85 Byte
      lang wäre, über der Grenze von 63 Byte (SPEC-262); `fk_<Tabelle>_id` hat 26 Byte.
    - d) Die Zeilen schreibt die UnitOfWork in der Transaktion der Mutation, die Läufe nach SPEC-241 Nr. 3 in der
      Transaktion ihrer Gruppe; das Löschen eines Objekts entfernt sie vor dem Objekt (SPEC-240 Nr. 1). Die Zeilen
      unter einem widerrufenen oder kompromittierten `MAC`-Schlüssel bleiben, solange er lesbar ist (SPEC-236 Nr. 3 a));
      erst der Lauf `PURGE_KEY_FORMS` nach seiner Vernichtung entfernt sie (SPEC-241 Nr. 3).
11. **Datei der Stände, CHECK eines `ENUM`:** Die Datei eines Stands unter `schema/states/` (SPEC-278) ist byte-gleich
    `schema.yaml` dieses Stands; ihr SHA-256 ist der `persistenceSchemaDigest` ihres Skripts (Nr. 6). Stufe 2 gibt sie
    dem Skriptgenerator als Datei des Ausgangsstands (`diff`, SPEC-295 Nr. 2; SPEC-257 Nr. 2), die Schema-App prüft
    gegen sie die Struktur (SPEC-257 Nr. 4 (d)), und `make schema-verify` vergleicht sie mit der Datenbank, wenn der
    Generator `compare` anbietet (SPEC-257 Nr. 2).
    - a) Je Spalte vom Datentyp `ENUM` führt `constraints` ihrer Tabelle genau einen Eintrag
      `{ name: ck_<spalte>, type: check, expression: "<spalte> IN ('<wert>', …)" }`, also `ck_a_<attributeId>`, mit den
      Werten aufsteigend nach der Bytefolge ihrer Namen in UTF-8 und `', '` zwischen zwei Werten. Der Name ist je
      Tabelle eindeutig, weil `attributeId` je Typ eindeutig ist und die übrigen Namen die Präfixe `ux_`, `ix_` und
      `fk_` tragen (Nr. 4); über Tabellen hinweg verlangt PostgreSQL keine Eindeutigkeit (PostgreSQL-Dokumentation
      „pg_constraint“, Spalte `conname`: „not necessarily unique“, abgerufen am 2026-11-23). `ck_a_<attributeId>` hat
      höchstens 45 Byte (SPEC-262).
    - b) Der Skriptgenerator behandelt den CHECK nach a) als Werteliste der Spalte (`GEN-04`, SPEC-295 Nr. 4): Eine
      geänderte Werteliste ergibt `DROP CONSTRAINT "ck_…"` und `ADD CONSTRAINT "ck_…" CHECK (…)`, das Rücknahme-Skript
      dasselbe mit der alten Liste, beides mit `destructiveCount` 0; eine neue Tabelle oder Spalte erhält den CHECK
      unter seinem Namen, eine entfernte Spalte nimmt ihn mit.
    - c) Eine reine Umordnung der Konstanten ändert die Datei nicht und erzeugt kein Skript; sie ergibt nur einen neuen
      Snapshot (SPEC-255 Nr. 2 und Nr. 3).
    - d) Das Anlegen eines CHECK ohne `NOT VALID` prüft jede Zeile der Tabelle und hält dabei die Sperre
      `ACCESS EXCLUSIVE` (PostgreSQL-Dokumentation „ALTER TABLE“, abgerufen am 2026-11-23); der Generator der
      Referenzbestückung legt ihn ohne `NOT VALID` an (SPEC-282 Nr. 2 d)). Restrisiko für den Betrieb, wenn der
      Generator den CHECK so anlegt: Für die Dauer der Prüfung einer großen Tabelle sind Zugriffe auf sie blockiert.

### SPEC-257 — Migrationsablauf und Nachweise
1. **Form und Werkzeuge:** Zwei Werkzeuge an zwei Orten: der Skriptgenerator hinter einem Vertrag (SPEC-295) und der
   Runner hinter einem Port (SPEC-281).
   - a) Der Skriptgenerator erfüllt den Vertrag SPEC-295 und läuft in einem Container, dessen Image per Digest gepinnt
     ist (SPEC-272 Nr. 3; ein abweichender Digest bricht den Lauf mit Exit 2 ab, vor der Verwendung des Images), im
     Build (Stufe 2, ohne Datenbank und ohne Netz), wo er die Skripte erzeugt, und, wenn er die optionale Fähigkeit
     `compare` anbietet, im Betreiberschritt `make schema-verify` (Nr. 2), wo er nur liest. Er liegt in keinem
     ausgelieferten Image und läuft nie im Lauf der Schema-App.
   - b) Der Runner liegt als Bibliothek im Image der Schema-App, implementiert den Port `SchemaMigrationRunner`
     (SPEC-281) und führt dort die Skripte aus.
   - c) Das Framework legt das Schemaformat, die Form der Skripte, das Manifest, die Prüfungen, den Bericht, den Vertrag
     des Generators und den Port fest (Nr. 4 bis Nr. 6, SPEC-256, SPEC-278, SPEC-281, SPEC-295), aber keinen Generator,
     keine Runner-Bibliothek und keine Version und keinen Hash eines Werkzeugs; diese Wahl trifft die Bestückung, die
     der Referenzanwendung steht in SPEC-282.
   - d) Die Schema-App migriert selbst, in ihrem eigenen Prozess: Es gibt keinen externen Migrationsschritt, keinen
     weiteren Container (kein Docker-in-Docker) und keine Orchestrierung mehrerer Container. Sie läuft nie im Prozess
     der Anwendung, und `blf-persistence-jdbc` startet kein Werkzeug und führt kein DDL aus.
   - e) Bei eigener Persistenz (SPEC-256 Nr. 8) wird der Generator bei Bedarf ebenso per Digest aufgerufen (Aufruf der
     Referenzbestückung: SPEC-282 Nr. 2 a)).
   - f) Die Lizenzen der Werkzeuge unterliegen der Lizenzpolicy in deren Geltungsbereich (SPEC-196, SPEC-070, SPEC-272
     Nr. 5); die Werkzeuge gehören zur Werkzeugkette der Supply-Chain-Prüfung (SPEC-115).
2. **Ablauf je Release in fünf Stufen (Make-Targets, Soll):** Diese Zählung gilt in der gesamten Spezifikation und in
   der Sicht; jedes Target läuft in einem Container (Docker-only).
   - Stufe 1, Ableiten: `make schema-derive` leitet aus den Typmodulen je Phase die Schemadatei `schema.yaml`
     (SPEC-256 Nr. 9 und Nr. 11), die Snapshots und die Digests ab; `make schema-check` (SPEC-266) prüft sie ohne
     Datenbank.
   - Stufe 2, Skripte erzeugen: `make schema-scripts` lässt den Skriptgenerator (SPEC-295) aus der Schemadatei die DDL
     als Skripte erzeugen und legt Namen und Ablage nach SPEC-278 selbst über die Ausgabepfade fest.
     - Der erste Stand ist der Anfangsstand: das vollständige DDL der Schemadatei in eine Datei, mit der Operation
       `initial` des Generators (SPEC-295 Nr. 2); ein Objekt, das er nicht erzeugt, lässt er nicht still aus, sondern
       meldet `BLOCKED` (`GEN-06`).
     - Jeder Folgestand ist das Up-Skript als Differenz gegen die Datei des Stands des letzten Skripts vor dieser Phase
       unter `schema/states/` (SPEC-256 Nr. 11; für `contract` der Stand nach `expand` desselben Release, siehe unten),
       Datei gegen Datei ohne Datenbank, mit der Operation `diff` des Generators (die Datei dieses Stands als
       Ausgangsstand, `schema.yaml` als Zielstand, SPEC-295 Nr. 2). Dass zwei Erzeugungen byte-gleiche Skripte und
       Berichte ergeben (`GEN-01`), prüft `make schema-check` (SPEC-266 Anm. 1). Das Rücknahme-Skript liefert `diff` mit
       `withRollback`, wenn der Generator es erzeugt; sonst fehlen `rollbackFile` und `rollbackSha256` im Manifest, und
       das Up-Skript gilt unverändert. Zu jedem Skript legt Stufe 2 die Datei des Zielstands unter `schema/states/` ab
       (SPEC-278).
     - Eine destruktive Operation erzeugt der Generator nur mit `allowDestructive`, das `make schema-scripts` genau bei
       `SCHEMA_ALLOW_DESTRUCTIVE` (SPEC-264) `true` setzt; sonst meldet er `BLOCKED` (`GEN-03`).
     - Die Stufen 1 und 2 laufen je Phase (SPEC-256 Nr. 9), erst `expand`, dann `contract`. Maßgeblich für eine Phase
       ist das letzte Skript im Manifest bis einschließlich dieser Phase dieses Release, und hat die Phase keines, das
       letzte Skript davor (eine frühere Phase oder ein früheres Release). Gleicht der Digest der Datei der Phase dem
       `persistenceSchemaDigest` des letzten Skripts vor dieser Phase, entsteht kein Skript; sonst entsteht eines, das
       diese Phase trägt (SPEC-278 Anm. 4). Sind beide Dateien byte-gleich, entsteht höchstens ein Skript, in `expand`.
       `contract` wird gegen die Datei von `expand` desselben Release erzeugt, die Stufe 1 desselben Laufs ableitet.
       Ein Release ganz ohne Skript (nur neue Snapshots) migriert nichts; sein Lauf der Schema-App veröffentlicht nur
       Snapshots und Versionszeichen (SPEC-269 Nr. 3).
     - Ob ein Stand früher ist, entscheiden die Snapshot-Versionen, nicht der Digest der Schemadatei (SPEC-255 Nr. 7):
       Das Manifest führt in `snapshotStands` die `snapshotVersions` jedes Stands der Typen (SPEC-278 Anm. 4). Nennt
       die Ableitung für einen Typ eine Version, die ein früherer Eintrag für ihn trägt und der letzte nicht, ist der
       Stand mit `SCHEMA_ALLOW_ROLLBACK` `true` eine Rücknahme (Nr. 7, SPEC-289), auch wenn die Schemadatei gleich
       bleibt und kein Skript entsteht; sonst endet Stufe 2 mit `SCHEMA_INCOMPATIBLE`. Ein Stand mit neuen
       Snapshot-Versionen ist keine Rücknahme, auch wenn seine Schemadatei der eines früheren Stands gleicht.
     - Skripte, Berichte, Dateien der Stände und Manifest liegen im Repository der Anwendung und stehen im Pull
       Request zur Prüfung.
   - Stufe 3, Image bauen: `make schema-app-image` baut das Image der Schema-App aus den Typmodulen, `blf-schema-app`,
     dem Runner, dem Treiber, den Skripten, den Dateien der Stände und dem Manifest (SPEC-272 Nr. 2).
   - Stufe 4, Lauf der Schema-App: `make schema-plan`, `make schema-approve`, `make schema-migrate` und
     `make schema-rollback` rufen das gleichnamige Kommando im Image auf (SPEC-269 Nr. 2); der Ablauf mit den Prüfungen
     (Nr. 4), dem Lauf des Runners, dem Versionszeichen (Nr. 5) und der Veröffentlichung der Snapshots steht in SPEC-269
     Nr. 3.
   - Stufe 5, Start des Frameworks: Das Framework startet in der Anwendung bzw. im Betriebsadapter in der neuen Version,
     veröffentlicht und migriert nichts und prüft, ob die registrierten Typen zum veröffentlichten Stand passen, mit
     dem Versionszeichen (Nr. 5, SPEC-255 Nr. 7).

   Außerhalb dieser Stufen steht der optionale Betreiberschritt `make schema-verify`: Bietet der Generator der
   Bestückung die Fähigkeit `compare` an (SPEC-295 Nr. 2), vergleicht er in einem eigenen Container die Datei des
   aktiven Stands (`states/S<n>__<d>.yaml`, byte-gleich `schema.yaml`, SPEC-256 Nr. 11) mit der Datenbank der
   Installation; die Zugangsdaten nennt eine Referenz, nie ein Klartextpasswort. Gleich ist `PASS`, Abweichungen sind
   `FAIL` mit `SCHEMA_VERSION_MISMATCH` (Nr. 4). Der Schritt ist kein Teil des Laufs der Schema-App und keine Prüfung
   des Frameworks: Die Prüfung des Frameworks ist die Strukturprüfung der Schema-App (Nr. 4 (d)), die nicht am Ergebnis
   von `make schema-verify` hängt; ohne `compare` entfällt der Schritt. Aufruf, verglichene Merkmale und Grenzen der
   Referenzbestückung stehen in SPEC-282 Nr. 2 g).
   - a) **Rolle:** Der Schritt läuft mit einer eigenen Rolle, die nur liest (`GEN-10`): kein Recht, das eine Zeile einer
     Tabelle lesbar macht, kein Schreibrecht auf eine Tabelle, kein `CREATE` auf einem Schema und keine Mitgliedschaft
     in einer anderen Rolle. Welche Rechte die Fähigkeit darüber hinaus braucht, nennt die Bestückung
     (Referenzbestückung: SPEC-282 Nr. 2 g) (a)).
   - b) **Grenze:** Was `compare` vergleicht und welche Grenzen es hat, legt der Generator der Bestückung fest; wie die
     Referenzbestückung den CHECK eines `ENUM` vergleicht, steht in SPEC-282 Nr. 2 g) (b). Die CHECKs prüft die
     Strukturprüfung der Schema-App (Nr. 4 (d)) als Wertemenge. Das Restrisiko des Generators an der Datenbank der
     Installation steht in THR-031 (SPEC-113).
3. **Rollen:** Die Migration läuft mit einer eigenen Datenbankrolle mit DDL-Rechten und den Rechten für den Verlauf des
   Runners, der Rolle der Schema-App. Das Framework in der Anwendung führt kein DDL aus und braucht keine DDL-Rechte
   ([LH-FA-35](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) a)); welche Rechte der
   Betreiber der Rolle gibt, mit der die Anwendung verbunden ist, legt das Framework nicht fest. Die Rollen und ihre
   Zugangsdaten verantwortet der Betreiber (SPEC-202). Die Schema-App läuft mit der Rolle mit DDL-Rechten und schreibt
   mit ihr zusätzlich Versionszeichen, Snapshots und Ereignisse (SPEC-269 Nr. 4), nie das Framework in der Anwendung.
4. **Prüfungen und Ergebnis je Lauf:** Vor jeder Änderung prüft die Schema-App in dieser Reihenfolge; (a) läuft vor
   jedem Datenbankzugriff, (b) bis (d) nach dem Nehmen der Sperre (SPEC-269 Nr. 3):
   - (a) den SHA-256 jedes Skripts, jeder Datei eines Stands (gleich dem `persistenceSchemaDigest` ihres Skripts,
     SPEC-278 Anm. 4) und des Manifests gegen die Ablage im Image (Abweichung, auch eine fehlende Datei: Exit 2 vor
     jedem Datenbankzugriff);
   - (b) `validate` des Runners (Prüfsummen und Namen der angewendeten Skripte, fehlende oder zusätzliche Skripte,
     `RUNNER-03`);
   - (c) den Verlauf des Runners gegen `appliedScripts` des Versionszeichens (Nr. 5): Der Verlauf beginnt mit
     `appliedScripts` (gleiche `n`, `sha256` und `runnerChecksum`) und darf danach nur erfolgreich angewendete Skripte
     desselben Manifests in lückenloser Folge tragen, die ein früherer, gescheiterter Lauf desselben Release
     hinterlassen hat; jede andere Abweichung ist ein Befund;
   - (d) die Strukturprüfung: Tabellen mit den Präfixen `obj_`, `rel_`, `pfm_`, `blf_` und `iam_`, ihre Spalten mit
     Nullbarkeit, Primärschlüssel und die Indizes `ux_` und `ix_`, gelesen über die Metadaten der JDBC-Verbindung, und
     die CHECKs dieser Tabellen mit Namen und Werteliste, gelesen aus dem Katalog von PostgreSQL (`pg_constraint` nur
     mit `contype = 'c'`; PostgreSQL 18 führt dort auch `NOT NULL` als Zeilen mit `contype = 'n'`, die keine CHECKs im
     Sinn dieser Prüfung sind, und die Nullbarkeit liest die Prüfung aus den Metadaten der JDBC-Verbindung; diese
     Metadaten führen keine CHECKs, und `pg_get_constraintdef` liefert die Liste als `= ANY (ARRAY[…])`). Verglichen
     wird mit der Datei des Stands (SPEC-256 Nr. 11) des letzten Skripts im Verlauf nach (c), also des aktiven Stands
     oder, nach einem gescheiterten Lauf, des Stands des letzten erfolgreich angewendeten Skripts
     (`states/S<n>__<d>.yaml` im Image, SPEC-278); ohne angewendetes Skript trägt die Datenbank keine dieser Tabellen.
     Je Spalte vom Datentyp `ENUM` besteht genau der CHECK `ck_<spalte>` der Datei, und seine Werte gleichen denen der
     Datei als Menge; Reihenfolge und Schreibweise zählen nicht. Ein fehlender CHECK, einer mit anderer Wertemenge und
     ein CHECK, den die Datei nicht führt, sind eine Abweichung. Typen vergleicht nur `make schema-verify`.
   - Eine Abweichung in (b) oder (c) ist `SCHEMA_MIGRATION_BLOCKED`, in (d) `SCHEMA_VERSION_MISMATCH`; beide sind
     `FAIL`, und die Datenbank bleibt unverändert im Sinn von SPEC-269 Nr. 3.
   - Die Exit-Codes der Schema-App folgen SPEC-121 Nr. 4: `0` bei `PASS`, `1` bei einem Befund (`FAIL`), `2` bei einem
     Werkzeug- oder Konfigurationsfehler (`ERROR`: Prüfsumme (a), zweiter paralleler Lauf, fehlende Verbindung, nicht
     erreichbarer Runner).
   - Scheitert ein Skript bei der Ausführung, wendet der Runner kein weiteres Skript an und lässt das fehlgeschlagene
     nicht teilweise angewendet (`RUNNER-04`, SPEC-281 Nr. 2), wenn der Generator für das Skript `planFullyRollbackable`
     `true` meldet, alle Anweisungen also in einer Transaktion laufen (`GEN-07`, SPEC-278 Anm. 4; die Referenzbestückung
     erzeugt nur solche Skripte, SPEC-282 Nr. 2 f)); sonst nennt der Befund den möglichen Teilzustand. Die Skripte
     enthalten weder `BEGIN` noch `COMMIT` (`GEN-07`); die Transaktion je Skript setzt der Lauf über den Runner
     (`RUNNER-04`). Früher angewendete Skripte desselben Laufs bleiben angewendet; der Befund ist
     `SCHEMA_MIGRATION_BLOCKED` und nennt den Stand des Verlaufs. Die Wiederholung desselben Release besteht (c) und (d)
     nach den Regeln oben und setzt mit dem fehlgeschlagenen Skript fort.
   - Im Build bildet `make schema-scripts` das Ergebnis des Generators (SPEC-295 Nr. 2) so ab: `PASS` ist `PASS`;
     `BLOCKED` ist `FAIL` mit `SCHEMA_GENERATION_BLOCKED` (SPEC-120): Der Befund übernimmt Grund und Diagnosen des
     Generators, nennt je betroffener Spalte `table` und `column`, bei der Spalte eines Attributs `typeId` und
     `attributeId` aus der Zuordnung, die die Ableitung kennt, und einen Eintrag `irreversible` des Manifests für
     dieselbe Spalte (Nr. 7 b)); `ERROR` und ein Ergebnis, das der Vertrag nicht kennt, sind `ERROR` (Exit 2 des Gates,
     SPEC-121 Nr. 4). Außer bei `PASS` entsteht kein Skript, und das Manifest bleibt unverändert. `make schema-verify`
     meldet Abweichungen von `compare` als `FAIL` mit `SCHEMA_VERSION_MISMATCH`. Die Abbildung der Exit-Codes der
     Referenzbestückung auf das Ergebnis steht in SPEC-282 Nr. 2 b).
5. **Versionszeichen und Prüfung beim Start und beim Nachladen:** Nach erfolgreichem `migrate` des Runners und
   bestandener Strukturprüfung schreibt die Schema-App in derselben Transaktion, die die Snapshots veröffentlicht
   (SPEC-269 Nr. 3), das Versionszeichen in `blf_schema_state` (genau eine Zeile; der Schritt ist idempotent):

   ```text
   blf_schema_state { persistenceSchemaDigest, phase, fromSnapshotVersions?, appliedAt, runnerName, runnerVersion,
                      scriptsManifestSha256, appliedScripts [{ n, sha256, runnerChecksum }] }
   ```

   `runnerChecksum` ist die Prüfsumme des Runners aus seinem Verlauf (SPEC-281 Nr. 2, `RUNNER-06`).
   `fromSnapshotVersions` ist der Ausgangsstand des Laufs, der die Zeile schreibt (SPEC-255 Nr. 4 e)); er fehlt beim
   Anfangsstand und nach einer Rücknahme. Beim Start liest `blf-persistence-jdbc` die Zeile und vergleicht
   `persistenceSchemaDigest` mit dem für die Phase der Zeile abgeleiteten, mit `fromSnapshotVersions` als
   Ausgangsstand (beim Nachladen nur lesend, SPEC-270 Nr. 2); fehlt sie oder weicht sie ab, endet der Bootstrap mit
   `SCHEMA_VERSION_MISMATCH`, ohne Schreibzugriff und ohne DDL. Zwischen DDL und Versionszeichen liegt kein atomares
   Fenster; ein Start in diesem Fenster wird abgewiesen (fail-closed) und die Wiederholung des Zeichenschritts schließt
   es. Eine Abweichung der Struktur bei unverändertem Zeichen erkennt die Strukturprüfung des nächsten Laufs der
   Schema-App (Nr. 4) bzw. `make schema-verify`, nicht der Start.
6. **Nachweise:** Der Build erzeugt je Skript den Bericht des Generators (SPEC-295 Nr. 3) und das Manifest (SPEC-278);
   Skripte, Rücknahme-Skripte, Berichte, Dateien der Stände und Manifest sind Release-Artefakte mit SHA-256 (wie
   SPEC-278 Anm. 4), und die Provenienz (SPEC-072) erfasst sie; die Datei des aktiven Stands für `make schema-verify`
   (Nr. 2) erhält der Betreiber als dieses Release-Artefakt, nicht aus dem Image. Der Lauf der Schema-App erzeugt den
   Bericht `SchemaMigrationReport`:

   ```text
   SchemaMigrationReport { runId, snapshotVersions, persistenceSchemaDigest, phase, previousSchemaDigest?,
                           runnerName, runnerVersion, generatorName, generatorVersion, generatorImageDigest,
                           scriptsManifestSha256, appliedScripts, dialect, operationsTotal,
                           destructiveCount, planFullyRollbackable, irreversible?, rollbackTo?, approvalId?,
                           tlsDeviations, exitCode, status }
   ```

   Die Größen `operationsTotal`, `destructiveCount` und `planFullyRollbackable` summieren die Berichte der angewendeten
   Skripte aus dem Manifest (SPEC-278 Anm. 4); `irreversible` vereinigt die Einträge dieser Skripte aus dem Manifest
   (SPEC-278 Anm. 4) und fehlt, wenn keines einen trägt. `runnerName` und `runnerVersion` liefert der Runner
   (`RUNNER-06`), sie fehlen nie; `generatorName`, `generatorVersion` und `generatorImageDigest` stammen aus `generator`
   des Manifests (`GEN-09`). `tlsDeviations` nennt die wirksamen Abweichungen der Verbindung `persistence` (SPEC-267
   Nr. 11 i)), leer ohne Abweichung. Den Bericht erzeugen `migrate`, `rollback` und `approve`; bei `approve` ist
   `appliedScripts` leer, und `approvalId` nennt die angelegte Freigabe (fehlt sie, braucht der Stand keine, SPEC-269
   Nr. 8 e)). Der Bericht wird archiviert, mit seinem SHA-256 geführt und ist Nachweis des Release-Nachweises. Die
   Prüfsummen des Runners erkennen Abweichungen eines angewendeten Skripts, sind aber kein kryptographischer Nachweis;
   maßgeblich für die Unverändertheit der Skripte sind ihr SHA-256 und das Manifest. Der SHA-256 des Release-Nachweises
   ersetzt die Signatur des Release (SPEC-072, SPEC-198) nicht.
7. **Rücknahme:** Der Port kennt keinen Befehl zum Zurücknehmen von Skripten (SPEC-281 Nr. 1).
   - a) Die Schema-App führt nie ein Rücknahme-Skript aus; die Rücknahme ist eine Vorwärtskorrektur.
   - b) Nennen die Typmodule eines Release für einen Typ eine frühere Snapshot-Version (Nr. 2) und ist
     `SCHEMA_ALLOW_ROLLBACK` `true` (SPEC-289), erzeugt Stufe 2 höchstens ein Skript, als Differenz vom letzten zum
     abgeleiteten Stand, soweit die Schemadatei abweicht, und trägt `rollbackTo` mit den abgeleiteten `snapshotVersions`
     im Manifest ein, auch wenn kein Skript entsteht (`n` nach SPEC-278 Anm. 4). Eine Rücknahme wendet keine
     Migrationsstrategie an, auch wenn die Typmodule des früheren Stands noch eine `@MigratesFrom` deklarieren (SPEC-255
     Nr. 4 e)): Die Dateien beider Phasen sind byte-gleich, das Skript trägt die Phase `expand` (SPEC-278 Anm. 4), das
     Versionszeichen trägt diese Phase und keinen Ausgangsstand (Nr. 5), und der Lauf legt keinen `SchemaMigrationRun`
     an. Meldet der Generator für die Differenz `BLOCKED` (`GEN-06`), entsteht die Rücknahme nicht: Stufe 2 endet mit
     `FAIL` und `SCHEMA_GENERATION_BLOCKED` (Nr. 4), der Befund übernimmt Grund und Diagnosen des Generators und nennt
     den Eintrag `irreversible` des Skripts, das sie zurücknähme, wenn es einen trägt (SPEC-278 Anm. 4); es entsteht
     kein Skript, und das Manifest bleibt unverändert. Das ist die Rücknahme hinter einem Skript mit `irreversible`
     (`GEN-08`); welche Differenzen der Generator der Referenzbestückung nicht erzeugt, steht in SPEC-282 Nr. 2 d).
   - c) `rollback` (`make schema-rollback`) führt den Ablauf von `migrate` aus (SPEC-269 Nr. 3): Erst wendet der Runner
     das Skript an ((j)), dann folgt die Strukturprüfung ((k)), und erst danach setzt die Transaktion nach (l) das
     Versionszeichen auf den Digest der abgeleiteten Schemadatei und veröffentlicht die Snapshots des früheren Stands
     erneut mit neuer `ordinal` und dem Grund `ROLLBACK` im `SnapshotLifecycle` (SPEC-002, SPEC-271 Nr. 4). Steht außer
     dem Skript der Rücknahme ein weiteres aus, endet `rollback` in (i) vor jeder Änderung mit
     `SCHEMA_MIGRATION_BLOCKED` und nennt die ausstehenden Skripte; die Rücknahme setzt den Stand voraus, den sie
     zurücknimmt. Das gilt auch zwischen den Phasen: Ist ein Release mit Strategie nur bis `expand` migriert, steht das
     Skript seiner Phase `contract` aus, und `rollback` endet nach diesem Satz. Eine Rücknahme aus dem Stand nach
     `expand` legt diese Spezifikation nicht fest (Grenze); der Weg zurück ist, den `SchemaMigrationRun` abzuschließen
     (`COMPLETED`), `contract` laufen zu lassen (SPEC-271 Nr. 2 d)) und danach `rollback` zu starten.
   - d) Ohne `rollbackTo`, oder wenn dessen `snapshotVersions` nicht den abgeleiteten gleichen, ist ein früherer Stand
     `SCHEMA_INCOMPATIBLE`. Die Prüfungen nach Nr. 4 gelten unverändert, ein abgewichenes Schema wird abgewiesen.
     Scheitert das Skript einer Rücknahme an Bestand, den die Datenbank selbst prüft (etwa ein entfernter Wert eines
     `ENUM`, den Objekte noch tragen, oder `NOT NULL`;
     [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), Negative „Rücknahme gegen Bestand“), ist der
     Befund `SCHEMA_MIGRATION_BLOCKED`: Das Skript ist in seiner Transaktion zurückgerollt (Nr. 4), Versionszeichen,
     Snapshots und Bestand bleiben unverändert, und die Datenbank ist unverändert im Sinn von SPEC-269 Nr. 3. Bestand,
     den die Datenbank nicht prüft, weist g) vor jeder Änderung ab.
   - e) `planFullyRollbackable`, `destructiveCount` und `irreversible` je Skript stehen vorab im Manifest und in `plan`
     (SPEC-269 Nr. 2 b)); die Rücknahme hinter einem Skript mit `irreversible` entsteht nicht (b)). Entfernt die
     Differenz Strukturen mit Daten, ist sie destruktiv und braucht `SCHEMA_ALLOW_DESTRUCTIVE` und die Freigabe nach
     SPEC-269 Nr. 8.
   - f) Das Rücknahme-Skript des Generators (`R<n>`, SPEC-295 Nr. 2) ist ein Artefakt für Betreiber, auch für eine
     eigene Persistenz; die Schema-App führt es nie aus und trägt keine Zusage für seine Ausführung: Nach einer
     manuellen Ausführung weichen der Verlauf des Runners und das Versionszeichen von der Datenbank ab, und der nächste
     Lauf der Schema-App bricht nach Nr. 4 ab.
   - g) **Bestand, den die Datenbank nicht prüft ([LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
     Negative „Rücknahme gegen Bestand“):** Bei `rollback` zählt die Schema-App in Schritt (g) von SPEC-269 Nr. 3,
     nach h), je Typ die Objekte, die eine Bedingung des früheren Stands verletzen, die die Datenbank nicht selbst
     erzwingt (SPEC-254 Nr. 2): `@Range`, `@Size(min)` an einem nicht pseudonymisierten Text und an `LIST`, `@Size(max)`
     an `LIST` (die Höchstlänge eines nicht pseudonymisierten Textes trägt die Spalte: Erzeugt der Generator die
     Verengung, prüft die Datenbank den Bestand nach d), sonst entsteht die Rücknahme nicht, b)) und die Kardinalität
     (`min`, `max`) jeder Relation des Typs. Sie zählt nur und liest keinen Wert aus (SPEC-269 Nr. 4 b)). Ist eine Zahl
     größer 0, endet `rollback` vor jeder Änderung mit `SCHEMA_MIGRATION_BLOCKED`; der Befund nennt je Fall Typ,
     Attribut bzw. Relation, Bedingung und Anzahl, nie einen Wert. Schema, Versionszeichen, Snapshots und Bestand
     bleiben unverändert (Datenbank unverändert im Sinn von SPEC-269 Nr. 3).
   - h) **Länge eines pseudonymisierten Attributs
     ([LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), Negative „Rücknahme ohne prüfbaren
     Bestand“):** Verengt der frühere Stand gegenüber dem aktiven Snapshot die Länge (`@Size`, eine kleinere oder neue
     Höchstlänge, eine größere oder neue Mindestlänge) eines pseudonymisierten Attributs, endet `rollback` in Schritt
     (g) von SPEC-269 Nr. 3 stets vor jeder Änderung und vor dem Zählen nach g) mit `SCHEMA_MIGRATION_BLOCKED` und nennt
     Typ und Attribut, auch wenn der Bestand den früheren Stand erfüllt: Die Spalte trägt nur die Form (SPEC-256 Nr. 2),
     und die Schema-App führt für die Prüfung keinen Klartext zurück. Schema, Versionszeichen, Snapshots und Bestand
     bleiben unverändert.
8. **Zielbild:** Ein Target ohne ausführbare Implementierung hat den Status `NOT_IMPLEMENTED` (SPEC-121 Nr. 2).

### SPEC-258 — Schema-E2E: Szenarien und Gates
Technische Ausführung von [LH-QA-34](lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration). Die
Szenarien laufen mit einer Beispieldomäne ohne IAM-Bezug (SPEC-085) gegen eine echte Testdatenbank (SPEC-086) in der
Embedded Runtime und in jedem ausgelieferten Betriebsadapter-Artefakt (SPEC-121 Nr. 3), mit denselben Fixtures; die
Schema-App (SPEC-269) veröffentlicht den Stand vor dem Start der Anwendung bzw. im Betrieb, der Runner läuft in ihr nach
SPEC-257 Nr. 1 und SPEC-281, und die Skripte erzeugt der Build mit dem Skriptgenerator (Stufe 2, SPEC-257 Nr. 2,
SPEC-295). Schema-App und Generator der Szenarien sind die der Referenzanwendung mit Runner und Generator ihrer
Bestückung (SPEC-282), auch in den Läufen gegen ein Betriebsadapter-Artefakt; `SCHEMA-E2E-025` zeigt, dass ein anderer
Runner, `SCHEMA-E2E-032`, dass ein anderer Generator dasselbe Ergebnis im Sinn seines Vertrags liefert; `SCHEMA-E2E-031`
prüft Grenzen des Generators der Referenzbestückung (SPEC-282 Nr. 2 c) und d)).

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| SCHEMA-E2E-001 | Typmodul mit Text-, Zahlen- und Referenzattribut registrieren; Instanz anlegen und lesen | Snapshot abgeleitet und veröffentlicht, Instanz gegen ihn validiert, mit `schemaVersion` gespeichert und lesbar; lesende Introspection (SPEC-019) nennt den Typ; kein Typ und kein Feld wurde zur Laufzeit angelegt |
| SCHEMA-E2E-002 | Determinismus: zweimal ableiten, Deklarationen in vertauschter Reihenfolge, in beiden Runtimes; zweimal die Skripte erzeugen (Stufe 2) | Gleiche `version` je Typ, byte-gleiche `schema.yaml`, gleicher `persistenceSchemaDigest`; byte-gleiche Skripte, Berichte, Dateien der Stände und Manifest mit gleichem SHA-256 (`GEN-01`, SPEC-257 Nr. 2); Abweichung lässt den Paritätsvergleich bzw. `make schema-check` fehlschlagen |
| SCHEMA-E2E-003 | Kompatible Erweiterung (neues nullbares Attribut): Skripte (Stufe 2), Lauf der Schema-App mit dem Runner, Start; Wiederholung des Laufs | v1 bleibt referenzierbar (`RETIRED`), Bestand lesbar, v2 aktiv; der Verlauf des Runners nennt genau das neue Skript als erfolgreich, die Strukturprüfung ohne Unterschied; Wiederholung wendet kein Skript an und ändert nichts |
| SCHEMA-E2E-004 | Inkompatible Änderung (nullbar zu Pflicht, Bestand ohne Wert) ohne Strategie; dann mit `DEFAULT` | Ohne Strategie endet der Lauf der Schema-App mit `SCHEMA_INCOMPATIBLE` mit Anzahl und Typen und veröffentlicht nichts, der Start mit den geänderten Typen wird mit `SCHEMA_VERSION_MISMATCH` abgewiesen, Bestand unverändert; mit Strategie läuft `SchemaMigrationRun` mit Fortschritt, danach verletzt kein Objekt das Pflichtattribut |
| SCHEMA-E2E-005 | Rückfall: Start des Frameworks mit den Typen von v1 gegen den aktiven Snapshot v2; zusätzlich mit eigener Persistenz | Start abgewiesen: `SCHEMA_VERSION_MISMATCH` (Versionszeichen v2, abgeleitet v1), mit eigener Persistenz ebenso (abgeleitete `version` v1, aktive v2); v2 unverändert, nichts erneut veröffentlicht |
| SCHEMA-E2E-006 | Eindeutigkeit: Duplikat; Löschen und erneutes Anlegen; zwei konkurrierende Mutationen mit demselben Wert; pseudonymisiertes Attribut (`DETERMINISTIC`, `TOKENIZED`) und nach einem Schlüsselwechsel | Duplikat und die unterlegene konkurrierende Mutation `UNIQUENESS_VIOLATED` ohne Wert; nach dem Löschen gelingt das Anlegen; bei `DETERMINISTIC` nach dem Schlüsselwechsel erkennen die UnitOfWork und der Index der Formtabelle (SPEC-256 Nr. 10) die Doppelung, auch bei zwei konkurrierenden Mutationen im Moment des Wechsels (PSEUDO-E2E-015) |
| SCHEMA-E2E-007 | Wertebereich 1 bis 100 mit 1, 100, 0, 101; nullbares Attribut ohne Wert; Referenz-Kardinalität an der Grenze | Grenzwerte gelingen; 0 und 101 `SCHEMA_VALIDATION_FAILED` mit Attributpfad; keine Instanz |
| SCHEMA-E2E-008 | Ungültige Deklarationen: nicht unterstützter Datentyp, Referenz auf einen nicht registrierten Typ, `@Pseudonymized` an einer Zahl und an einem `@Calculated`-Attribut, `@Range` an einem Text, `BigDecimal` ohne `@Decimal`, ein `ENUM` mit einer Konstante außerhalb `[A-Za-z][A-Za-z0-9_]*` (ein Name in Backticks mit Apostroph; Gegenprobe: `attributeId` mit 40 Zeichen ergibt `ck_a_<attributeId>` mit 45 Byte ungekürzt, SPEC-253 Nr. 2, SPEC-262) | Je Fall `TYPE_REGISTRATION_INVALID` mit Feldpfad ohne Wert, kein Snapshot, Start abgewiesen |
| SCHEMA-E2E-009 | Logik im Typmodul (Methode mit Rumpf, Abhängigkeit auf ein Adaptermodul) und Typen zur Laufzeit (eine Route `POST /v1/schemas/{type}/publish` und jede Operation zum Schreiben von Typen) | `architecture-check` meldet `ARCH-NEG-12`; die Route existiert nicht (`OPERATION_UNKNOWN`, 404 des REST-Adapters); der Snapshot bleibt unverändert; `GET /v1/types` verlangt `schema.read` (Deny-by-default) |
| SCHEMA-E2E-010 | Persistenz: Migration aus der leeren Datenbank (ohne TLS-Abweichung; mit wirksamer Abweichung der Verbindung `persistence` siehe SEC-17 (s)); Start mit abweichendem und mit fehlendem Versionszeichen; destruktive Änderung ohne und mit `SCHEMA_ALLOW_DESTRUCTIVE`; Rücknahme als Vorwärtskorrektur (SPEC-257 Nr. 7); Abweichung außerhalb des Verfahrens | Strukturprüfung ohne Unterschied (mit wirksamer TLS-Abweichung gilt das Orakel von SEC-17 (s) nach SPEC-267 Nr. 11 i): das Ereignis in der Transaktion des ersten Skripts, jeder andere Lauf auf der leeren Datenbank Exit 2 mit `TRANSPORT_DEVIATION_NOT_AUDITABLE`); `SCHEMA_VERSION_MISMATCH` ohne DDL der Betriebsrolle; ohne Freigabe `SCHEMA_MIGRATION_BLOCKED` und Daten unverändert; die Rücknahme stellt Struktur und Versionszeichen der Vorversion her, der Verlauf des Runners ist um ein Skript länger; eine Abweichung (Tabelle, Spalte oder Index außerhalb des Verfahrens) ist `FAIL` bei der Strukturprüfung und bei der Migration, nicht überschrieben |
| SCHEMA-E2E-011 | Pseudonymisiertes Attribut: Schema und Datenbank-Abzug nach Anlegen von Objekten mit Canary; Pseudonymisierung eines bestehenden Attributs (`TEXT`, nicht pseudonymisiert, `@Size(max = 64)`, `NONE → TOKENIZED`) über `approve` eines zweiten Principals und Lauf der Schema-App | Die Spalte ist `text` ohne Höchstlänge (SPEC-254) und trägt nur die Form; für den Wechsel erzeugt Stufe 2 ein Skript, das die Länge 64 der Spalte entfernt, und das Manifest führt für dieses Skript `irreversible` mit `reason` `TEXT_LENGTH_WIDENED`, `maxLengthBefore` 64 und ohne `maxLengthAfter` (SPEC-278 Anm. 4; Grund der Referenzbestückung, SPEC-282 Nr. 2 c)); der Canary steht nirgends, genau ein Index liegt auf der Spalte, auch ohne `@Indexed` am Attribut (SPEC-256 Nr. 4), und kein weiterer Index (etwa für Teiltext, Muster oder Sortierung) nennt die Spalte; bei `DETERMINISTIC` trägt die Formtabelle (SPEC-256 Nr. 10) nur Formen, mit genau einem Index auf `form`; Lauf der Schema-App ohne Freigabe oder mit Freigabe durch den Starter `SCHEMA_CHANGE_NOT_APPROVED`, nichts veröffentlicht; mit Freigabe läuft `MIGRATE_TO_PSEUDONYM` (PSEUDO-E2E-010) |
| SCHEMA-E2E-012 | Ein Skript im Image bzw. das Manifest nach der Erzeugung verändern; eine Datei eines Stands im Image verändern und eine entfernen; Artefakt des Runners, eine transitive Abhängigkeit des Runners, Treiber, Basis-Image und Generator-Image mit abweichendem SHA-256 bzw. Digest, und ein transitives Artefakt ohne Eintrag in der Verifikationsdatei; eigene Persistenz | Abweichender SHA-256 eines Skripts, einer Datei eines Stands (gegen den `persistenceSchemaDigest` ihres Skripts) oder eines Artefakts bzw. Digest und eine fehlende Datei eines Stands: Exit 2 vor der Verwendung und vor jedem Datenbankzugriff, keine Migration; abweichende Skripte im Repository lassen `make schema-check` fehlschlagen; die eigene Persistenz besteht die Port-Contract-Fixtures, Schemadatei und Skripte liegen als Artefakt vor |
| SCHEMA-E2E-013 | Veröffentlichung ohne Neustart: laufende Anwendung im Stand v1; neues Release mit einem neuen optionalen Feld; Schema-App ausführen; Feld über `properties` und die REST-Verträge setzen und lesen; Digest der Schema-App mit dem der Prüfung beim Start vergleichen | Die Schema-App veröffentlicht v2 (Versionszeichen, Snapshots, `SCHEMA_PUBLISH`, `SchemaPublished.v1`); das Framework lädt in der Anwendung ohne Neustart nach, auch ohne das Ereignis binnen `SCHEMA_RELOAD_INTERVAL`; `version` und `persistenceSchemaDigest` aus der Schema-App sind byte-gleich denen aus der Prüfung beim Start; das Feld ist nutzbar, und das Framework hat in der Anwendung kein DDL ausgeführt (Anweisungsprotokoll der Testdatenbank) |
| SCHEMA-E2E-014 | Eine Auswertung läuft auf v1 (blockierter Test-Worker), während v2 veröffentlicht und nachgeladen wird; danach eine neue Auswertung | Die erste Auswertung bleibt auf v1 und schließt gegen v1 ab; die danach begonnene nutzt v2; kein Teilzustand |
| SCHEMA-E2E-015 | Nachladen: in der Datenhaltung ein inkompatibler Snapshot ohne Strategie, ein Snapshot mit verändertem Inhalt, eine Lücke in der `ordinal` und ein Snapshot mit nicht lesbarem Datentyp; danach ein gültiger Snapshot | Je Fall `SCHEMA_RELOAD_FAILED` mit `reasonCode`, der bisherige Snapshot bleibt aktiv, kein Teilzustand, Befund in `SchemaReloadStatus` und Metrik `blf.schema.reload`; der gültige Snapshot wird im nächsten Intervall übernommen |
| SCHEMA-E2E-016 | Reihenfolge: Start mit dem neuen Release ohne Lauf der Schema-App, danach mit Lauf; Neustart einer Instanz des alten Release nach der Veröffentlichung (in der Embedded Runtime als Startreihenfolge, im Betriebsadapter als Kubernetes-Deployment-Smoke, SPEC-088) | Ohne Lauf verweigert das Framework den Start (`SCHEMA_VERSION_MISMATCH`), veröffentlicht und ändert nichts, die Instanz des alten Release läuft unberührt weiter; mit Lauf startet das Framework und nutzt die neuen Felder; die neu gestartete alte Instanz startet nicht (`SCHEMA_VERSION_MISMATCH`), die übrigen laufen weiter |
| SCHEMA-E2E-017 | Wiederholung desselben Release; ein Lauf mit zwei ausstehenden Skripten, dessen zweites Skript bei der Ausführung scheitert (Fehlerinjektion), und seine Wiederholung; zwei Läufe gleichzeitig | Die Wiederholung ändert nichts (keine neue `ordinal`, kein Ereignis, kein `SCHEMA_PUBLISH`); der fehlgeschlagene Lauf lässt Versionszeichen und Snapshots unverändert (`SCHEMA_MIGRATION_BLOCKED`), das fehlgeschlagene Skript ist zurückgerollt, das erste bleibt angewendet, der Befund nennt den Stand des Verlaufs des Runners; die Wiederholung nach Behebung der Ursache besteht die Prüfung des Verlaufs und die Strukturprüfung gegen die Datei des Stands des ersten Skripts im Image (SPEC-257 Nr. 4 (c), (d)), wendet nur das zweite an und stellt den Stand her; der zweite parallele Lauf endet mit Exit 2 |
| SCHEMA-E2E-018 | Berechtigung: Lauf ohne `schema.publish` mit zugleich inkompatiblen Typen; destruktiver Lauf ohne Freigabe, mit Freigabe durch den Starter, mit einer abgelaufenen, einer verbrauchten, einer an ein anderes Manifest und einer an die andere Phase gebundenen Freigabe und mit Freigabe durch einen zweiten Principal; Anweisungsprotokoll der Testdatenbank für den Prozess der Anwendung | `ACCESS_DENIED` vor der Klassifikation, ohne Anzahl und Typen, bzw. `SCHEMA_MIGRATION_BLOCKED`; die Datenbank ist unverändert im Sinn von SPEC-269 Nr. 3 (ohne TLS-Abweichung ist das Audit-Ereignis `SCHEMA_PUBLISH` mit `REJECTED` die einzige neue Zeile); mit Freigabe des zweiten Principals gelingt der Lauf, und die Freigabe ist danach verbraucht; die Freigabe für die andere Phase deckt den Lauf nicht; das Protokoll zeigt aus dem Prozess der Anwendung kein DDL und keinen Schreibzugriff auf Snapshots und Versionszeichen; die Anwendung bietet keine Route zum Veröffentlichen (404 des REST-Adapters) |
| SCHEMA-E2E-019 | Expand und Contract: neues Pflichtattribut mit `DEFAULT`; Phase `expand`, der `SchemaMigrationRun` läuft, Phase `contract` vor und nach `COMPLETED`; eine Instanz des alten Release während des Laufs; Start einer Instanz des neuen Release nach `expand` | Stufe 2 erzeugt je Phase ein Skript, das seine Phase trägt (SPEC-278 Anm. 4); `expand` veröffentlicht den neuen Snapshot, die Datenbank trägt das Attribut ohne `required`, alte und neue Objekte sind lesbar, die alte Instanz bleibt in Betrieb; das Versionszeichen trägt `expand` und als `fromSnapshotVersions` den Stand vor dem Release, und die Instanz des neuen Release startet (die Ableitung beim Start wendet die Strategie an, SPEC-255 Nr. 4 e)); `contract` vor `COMPLETED` `SCHEMA_MIGRATION_BLOCKED`; danach wird verengt, und kein Objekt verletzt das Pflichtattribut |
| SCHEMA-E2E-020 | Typerweiterung: den Typ `identity` um ein nullbares Feld `x_...` erweitern (mit `@Unique` und mit `@Pseudonymized`), Schema-App, Altobjekte lesen, Feld setzen, Zugriff über Erweiterungsklasse und Framework-Klasse | Ein Snapshot und eine Tabelle `obj_identity` mit der Spalte `a_x_...`; der Digest umfasst die Erweiterung und ist in der Schema-App und in der Prüfung beim Start gleich; Altobjekte sind lesbar mit ungesetztem Feld; beide Sichten zeigen dasselbe Objekt, und eine Änderung über die Framework-Klasse lässt das Erweiterungsfeld unverändert; Eindeutigkeit wirkt, und der Canary des pseudonymisierten Feldes fehlt in der Spalte; das Feld ist ohne Neustart nutzbar |
| SCHEMA-E2E-021 | Ungültige Erweiterungen: Überschreiben eines Attributs des Frameworks, ein Name ohne `x_`, dieselbe `attributeId` in zwei Erweiterungen, Erweiterung eines Typs ohne `@Extensible` und eines unbekannten Typs, Erweiterung eines Typs der Anwendung, Pflichtattribut ohne Strategie; Entfernen einer Erweiterung; Release des Frameworks, das den Typ nicht mehr freigibt | Je Fall `TYPE_REGISTRATION_INVALID` mit Feldpfad ohne Wert, kein Snapshot, `schema-check` und Start schlagen fehl; das Entfernen ohne Strategie ist im Lauf der Schema-App `SCHEMA_INCOMPATIBLE`, mit Strategie (`DROP`, `confirmDestructive`) läuft es |
| SCHEMA-E2E-022 | Lesen der Typmodule: fehlende Annotation, nicht unterstützter Typ, ein Typmodul mit `init`-Block bzw. Methode (Build), eine Klasse außerhalb des festgelegten Classpath | `TYPE_REGISTRATION_INVALID` mit Feldpfad; `architecture-check` meldet `ARCH-NEG-12`; nur Klassen des Classpath werden geladen, nie aus Datei oder Netz, und das Laden führt keinen Code der Typmodule aus (Zähler der Nebenwirkungen 0) |
| SCHEMA-E2E-023 | Prüfsummenabweichung: ein bereits angewendetes Skript im Image ändern; Prüfsumme oder Version im Verlauf des Runners ändern; `appliedScripts` des Versionszeichens ändern; im Manifest fehlt ein Skript oder eines kommt hinzu | Abbruch vor jeder Änderung: SHA-256-Abweichung Exit 2, Abweichung bei `validate` des Runners bzw. des Verlaufs vom Versionszeichen `SCHEMA_MIGRATION_BLOCKED`; Datenbank, Versionszeichen und Snapshots unverändert, kein `SCHEMA_PUBLISH` mit Wirkung |
| SCHEMA-E2E-024 | Rücknahme-Release: Release mit einem neuen Feld, danach ein Release mit den Typmodulen des vorigen Stands, einmal mit `SCHEMA_ALLOW_ROLLBACK` `false` und einmal mit `true`; `rollback` der Schema-App, während eine Instanz des neueren Release läuft; Anwendung auf das vorige Release zurücksetzen; `rollback` ohne `rollbackTo` im Manifest; destruktive Differenz ohne und mit Freigabe; Rücknahme gegen ein außerhalb des Verfahrens verändertes Schema; Rücknahme eines Release, das nur Snapshots ändert (ein weiterer `@Range`, Schemadatei gleich; jedes Objekt trägt einen Wert im früheren Bereich, Bestand außerhalb prüft SCHEMA-E2E-030); ein Vorwärts-Release mit neuen Snapshots, dessen Schemadatei der eines früheren Stands gleicht; danach ein Release, das einen zurückgenommenen Stand wieder einführt; `rollback`, während vor dem Skript der Rücknahme ein weiteres Skript aussteht | Mit `false` endet Stufe 2 mit `SCHEMA_INCOMPATIBLE` ohne Skript; mit `true` erzeugt Stufe 2 die Differenz und trägt `rollbackTo` ein; nach dem Lauf entspricht die Struktur dem vorigen Stand, das Versionszeichen trägt dessen Digest, die Snapshots des vorigen Stands sind erneut mit neuer `ordinal` und `reason` `ROLLBACK` im `SnapshotLifecycle` veröffentlicht (`SCHEMA_PUBLISH`, `reasonCode` `ROLLBACK`), die laufende Instanz lädt den Rücknahme-Stand nach (SPEC-270 Nr. 3 (d)) und nutzt ihn (ein danach angelegtes Objekt wird gegen ihn validiert und trägt seine `schemaVersion`), und das Framework startet mit dem vorigen Release; ohne `rollbackTo` `SCHEMA_INCOMPATIBLE`; die destruktive Differenz ohne Freigabe `SCHEMA_MIGRATION_BLOCKED`, Daten unverändert; die Rücknahme gegen das veränderte Schema wird wie die Abweichung in SCHEMA-E2E-010 abgewiesen, das Schema bleibt unverändert; das Release, das nur Snapshots ändert, ist mit `true` eine Rücknahme ohne Skript (`rollbackTo` mit `snapshotVersions` und dem `n` des maßgeblichen Skripts, SPEC-278 Anm. 4) und veröffentlicht den vorigen Stand, mit `false` `SCHEMA_INCOMPATIBLE`; das Vorwärts-Release ist keine Rücknahme, gelingt mit `false`, und sein Manifest führt kein `rollbackTo`; das Release, das den zurückgenommenen Stand wieder einführt, ist eine Rücknahme (mit `false` `SCHEMA_INCOMPATIBLE`, mit `true` `reason` `ROLLBACK`, SPEC-255 Nr. 7); `rollback` mit dem weiteren ausstehenden Skript endet vor jeder Änderung mit `SCHEMA_MIGRATION_BLOCKED` und nennt es (SPEC-257 Nr. 7 c)) |
| SCHEMA-E2E-025 | Austausch des Runners: derselbe Release (Skripte und Manifest) und dieselben Schritte (leere Datenbank, Folgeversion, Wiederholung, ein Skript scheitert, ein angewendetes Skript weicht ab) einmal mit dem Runner der Bestückung (SPEC-282) und einmal mit dem Test-Runner (SPEC-281 Nr. 4) | Anm. 1 |
| SCHEMA-E2E-026 | Plan (`make schema-plan`, SPEC-269 Nr. 2): gegen eine Datenbank in v1 mit ausstehendem Skript für v2, gegen eine destruktive Differenz, gegen eine Rücknahme mit `rollbackTo`; Plan ohne `schema.publish` | Die Datenbank bleibt unverändert (Strukturprüfung, Verlauf des Runners und Versionszeichen gleich); `SchemaMigrationPlan` nennt je ausstehendem Skript `n`, `operationsTotal`, `destructiveCount` und `planFullyRollbackable` aus dem Manifest (SPEC-278), bei der destruktiven Differenz `destructiveCount` größer 0, trägt `snapshotVersions` und ist mit seinem SHA-256 archiviert; ohne Berechtigung `ACCESS_DENIED` und `SCHEMA_PUBLISH` mit `REJECTED` (SPEC-269 Nr. 5) |
| SCHEMA-E2E-027 | Pflichtangaben einer Instanz: ein Pflichtattribut ohne Wert; eine Referenz mit einer Zahl von Zielen eins über der höchsten Kardinalität | Je Fall `SCHEMA_VALIDATION_FAILED` mit Attributpfad ohne Wert (SPEC-010, [LH-FA-01.a](#lh-fa-01a--typregistrierung-und-snapshot-ableitung)); keine Instanz, kein Outbox-Ereignis |
| SCHEMA-E2E-028 | `ENUM`, Wert hinzugefügt, gegen echtes PostgreSQL: Attribut `state` mit `ACTIVE`, `DISABLED`; Release mit zusätzlichem `LOCKED`; Objekt mit `LOCKED` anlegen; Release mit vertauschter Reihenfolge der Werte; danach Rücknahme auf den Stand ohne `LOCKED` mit `SCHEMA_ALLOW_ROLLBACK` `true`, einmal ohne und einmal mit einem Objekt mit `LOCKED`; ein Schreiber an der UnitOfWork vorbei setzt einen Wert außerhalb der Liste | Ein Skript mit `destructiveCount` 0, ohne Freigabe: Es löst den CHECK `ck_a_state` (`DROP CONSTRAINT`) und legt ihn unter demselben Namen mit der neuen Liste an; danach trägt die Spalte genau den CHECK `ck_a_state` mit der neuen Wertemenge (Strukturprüfung aus dem Katalog), und das Objekt mit `LOCKED` wird angelegt; die vertauschte Reihenfolge lässt `schema.yaml` und `persistenceSchemaDigest` unverändert und erzeugt kein Skript, ergibt aber eine neue `version` des Snapshots, die der Lauf der Schema-App veröffentlicht und mit der das Framework startet; die Rücknahme ohne Bestand stellt den CHECK mit der alten Liste her, mit Bestand endet sie mit `SCHEMA_MIGRATION_BLOCKED`, das Skript ist zurückgerollt, und Versionszeichen, Snapshots, Bestand und CHECK sind unverändert (Datenbank unverändert im Sinn von SPEC-269 Nr. 3); den Wert außerhalb der Liste weist die Datenbank ab |
| SCHEMA-E2E-029 | `ENUM`, Wert entfernt mit Bestand, gegen echtes PostgreSQL, im selben Fixture nach SCHEMA-E2E-019. Fixture: Der Typ steht nach dem `contract` von SCHEMA-E2E-019 im Stand v2 (letzter Eintrag von `snapshotStands`), trägt das Attribut `state` mit `ACTIVE`, `DISABLED`, `LOCKED` und Objekte mit `LOCKED`, und seine Klasse deklariert weiter die Strategie von SCHEMA-E2E-019 (`@MigratesFrom` mit der Version v1 davor). Release ohne `LOCKED` ohne weitere Strategie; dann mit `@MigratesFrom(v2, REPLACE_VALUE(state, LOCKED, DISABLED))`: Phase `expand`, der `SchemaMigrationRun` läuft, Phase `contract` vor und nach `COMPLETED`; danach Rücknahme auf den Stand v2 mit `SCHEMA_ALLOW_ROLLBACK` `true` aus den Typmodulen des Release von SCHEMA-E2E-019, das die Strategie eingeführt hat, und Start dieses Release | Ohne weitere Strategie `SCHEMA_INCOMPATIBLE`, nichts veröffentlicht; mit `REPLACE_VALUE` wendet die Ableitung nur diese Strategie an (ihre Version ist die des Ausgangsstands), nicht die von SCHEMA-E2E-019 (SPEC-255 Nr. 4 e)): Das Pflichtattribut aus SCHEMA-E2E-019 bleibt in beiden Phasen `required: true`, die Datei von `expand` (Vereinigung beider Listen, sortiert) gleicht der des vorigen Stands, `expand` erzeugt kein Skript, und der Lauf mit `--phase expand` besteht die Prüfung des Digests gegen das letzte Skript des vorigen Release (SPEC-257 Nr. 2, SPEC-269 Nr. 3 (c)), wendet kein Skript an, veröffentlicht den Snapshot und legt nur den Lauf für `REPLACE_VALUE` an; die Spalte trägt weiter den CHECK mit `LOCKED`, neue Objekte mit `LOCKED` weist die UnitOfWork ab, der Lauf setzt jedes `LOCKED` auf `DISABLED`; `contract` vor `COMPLETED` `SCHEMA_MIGRATION_BLOCKED`, danach wendet er das Skript der Phase `contract` an, die Spalte trägt genau den CHECK `ck_a_state` ohne `LOCKED`, und kein Objekt trägt `LOCKED`; keine der Änderungen ist destruktiv (`destructiveCount` 0); die Rücknahme wendet keine Strategie an (SPEC-257 Nr. 7 b)): Die Dateien beider Phasen sind byte-gleich, Stufe 2 erzeugt genau ein Skript mit der Phase `expand`, der Lauf stellt den CHECK mit `LOCKED` her und legt keinen `SchemaMigrationRun` an, das Versionszeichen trägt die Phase `expand` und kein `fromSnapshotVersions`, und das Release von SCHEMA-E2E-019 startet gegen dieses Versionszeichen (die Ableitung beim Start wendet dessen Strategie nicht an) |
| SCHEMA-E2E-030 | Rücknahme gegen Bestand, den die Datenbank nicht prüft (SPEC-257 Nr. 7 g), h)), gegen echtes PostgreSQL, je Fall eine eigene leere Datenbank, ein Typ `item` der Beispieldomäne und `SCHEMA_ALLOW_ROLLBACK` `true` für die Rücknahme: (a) v1 mit `score` (`INTEGER`, `@Range(1, 100)`), v2 mit `@Range(1, 1000)`, drei Objekte mit `score` 50, 100 und 500, Rücknahme auf v1; danach das Objekt mit 500 über die UnitOfWork auf 99 setzen und die Rücknahme wiederholen; (b) v1 mit `tags` (`LIST`, `@Size(max = 3)`), v2 mit `@Size(max = 5)`, zwei Objekte mit zwei und mit vier Elementen, Rücknahme auf v1; (c) v1 mit der Relation `owner` von `item` auf einen zweiten Typ (`min` 0, `max` 2), v2 mit `max` 4, ein Objekt mit drei Zielen und eines mit einem, Rücknahme auf v1; (d) v1 mit `code` (`TEXT`, pseudonymisiert `TOKENIZED`, `@Size(max = 20)`), v2 mit `@Size(max = 40)`, zwei Objekte mit einem Klartext von je 10 Zeichen (der Bestand erfüllt v1), Rücknahme auf v1 | (a) bis (c): `rollback` endet vor jeder Änderung mit `SCHEMA_MIGRATION_BLOCKED`, der Befund nennt `item`, das Attribut bzw. die Relation, die Bedingung und die Anzahl 1, keinen Wert; kein Skript ist angewendet (Verlauf des Runners gleich), Versionszeichen, Snapshots und Objekte sind unverändert (Datenbank unverändert im Sinn von SPEC-269 Nr. 3); in (a) gelingt die Wiederholung nach der Korrektur (Rücknahme ohne Skript, `rollbackTo`, `reason` `ROLLBACK`); (d): `rollback` endet stets vor jeder Änderung mit `SCHEMA_MIGRATION_BLOCKED` und nennt `item` und `code`, die Datenbank ist unverändert, und die Schema-App hat keinen Klartext zurückgeführt (kein Zugriff auf den Tresor, kein Audit-Ereignis `REIDENTIFICATION`) |
| SCHEMA-E2E-031 | Grenzen des Generators der Referenzbestückung bei `@Decimal` (SPEC-282 Nr. 2 d)) und nicht umkehrbare Erweiterung eines `decimal` und einer Textlänge (SPEC-278 Anm. 4, SPEC-282 Nr. 2 c)), Stufe 2 Datei gegen Datei ohne Datenbank, je Fall ein eigenes Repository, dessen Manifest den Stand v1 mit seinem Skript als letzten Eintrag führt, mit einem Typ `item` der Beispieldomäne mit genau einem Attribut, ohne Objekte; für den Plan in (2) eine eigene Datenbank, in die der Lauf der Schema-App v1 migriert hat: (1) v1 mit `amount` (`DECIMAL`, `@Decimal(12, 4)`, nullbar), Release v2 mit `@Decimal(14, 4)`, sonst gleich (`scale` 4 in beiden, Stellen vor dem Komma 8 und 10), danach ein Release mit den Typmodulen von v1 und `SCHEMA_ALLOW_ROLLBACK` `true`; (2) v1 mit `label` (`TEXT`, nicht pseudonymisiert, nullbar, `@Size(max = 64)`), Release v2 mit `@Size(max = 128)`, `make schema-plan` mit v2 gegen die Datenbank in v1, danach ein Release mit den Typmodulen von v1 und `SCHEMA_ALLOW_ROLLBACK` `true`; (3) v1 mit `amount` (`DECIMAL`, `@Decimal(14, 4)`, nullbar), Release mit `@Decimal(12, 4)` (`scale` 4 in beiden, Stellen vor dem Komma 10 und 8), ohne Strategie und mit `SCHEMA_ALLOW_ROLLBACK` `false` | (1) v2 erzeugt genau ein Skript mit `destructiveCount` 0, das die Spalte `a_amount` auf `DECIMAL(14,4)` ändert (`ALTER COLUMN … TYPE DECIMAL(14,4)` ohne `USING`), und `make schema-scripts` endet mit `PASS`; sein Eintrag im Manifest führt `irreversible` mit genau einem Eintrag (`reason` `DECIMAL_WIDENED`, `table` `obj_item`, `column` `a_amount`, `typeId` `item`, `attributeId` `amount`, `precisionBefore` 12, `scaleBefore` 4, `precisionAfter` 14, `scaleAfter` 4); die Rücknahme auf v1 endet in Stufe 2 mit `FAIL` und `SCHEMA_GENERATION_BLOCKED`, der Befund übernimmt Grund und Diagnosen des Generators und nennt `obj_item`, `a_amount`, `item`, `amount` und den Eintrag `irreversible` des Skripts von v2 (12 und 14), es entsteht weder Skript noch Rücknahme-Skript, und das Manifest ist byte-gleich dem nach v2 (kein `rollbackTo`, kein neuer Eintrag in `snapshotStands`); (2) v2 erzeugt genau ein Skript mit `destructiveCount` 0, das die Spalte `a_label` auf die Länge 128 ändert (`ALTER COLUMN … TYPE`); sein Eintrag im Manifest führt `irreversible` mit genau einem Eintrag (`reason` `TEXT_LENGTH_WIDENED`, `table` `obj_item`, `column` `a_label`, `typeId` `item`, `attributeId` `label`, `maxLengthBefore` 64, `maxLengthAfter` 128), unabhängig von `planFullyRollbackable` und `rollbackFile`; der Plan nennt das Skript mit demselben `irreversible` und `reversible` `false` und lässt die Datenbank unverändert; die Rücknahme auf v1 endet in Stufe 2 mit `FAIL` und `SCHEMA_GENERATION_BLOCKED`, der Befund übernimmt Grund und Diagnosen des Generators und nennt `obj_item`, `a_label`, `item`, `label` und den Eintrag `irreversible` des Skripts von v2 (64 und 128), es entsteht weder Skript noch Rücknahme-Skript, und das Manifest ist byte-gleich dem nach v2 (kein `rollbackTo`, kein neuer Eintrag in `snapshotStands`); (3) Stufe 2 endet mit `FAIL` und `SCHEMA_GENERATION_BLOCKED`, der Befund übernimmt Grund und Diagnosen des Generators (Verengung: Stellen vor dem Komma 10 auf 8) und nennt `obj_item`, `a_amount`, `item` und `amount`, ohne Eintrag `irreversible` (das Skript von v1 trägt keinen); es entsteht kein Skript, und das Manifest ist byte-gleich dem vor dem Lauf |
| SCHEMA-E2E-032 | Austausch des Generators: dieselben Typmodule und dieselben Schritte (Anfangsstand mit einem Typ der Beispieldomäne, Folgestand mit einem neuen nullbaren Attribut, danach eine Differenz mit einem entfernten Attribut ohne `SCHEMA_ALLOW_DESTRUCTIVE`), Stufe 2 einmal mit dem Generator der Bestückung (SPEC-282) und einmal mit dem Test-Generator (SPEC-295 Nr. 6), danach je Generator Stufe 3 und der Lauf der Schema-App auf einer eigenen leeren Datenbank mit dem Runner der Bestückung | In beiden Läufen: Anfangs- und Folgestand ergeben je ein Skript, das Manifest führt in `generator` Name, Version und Digest des jeweiligen Generators und je Skript die Felder nach SPEC-278 Anm. 4; nach dem Lauf der Schema-App zeigt die Strukturprüfung gegen dieselbe Datei des Stands keinen Unterschied, und `persistenceSchemaDigest`, Snapshots und `version` sind gleich; die Differenz mit dem entfernten Attribut endet mit `FAIL` und `SCHEMA_GENERATION_BLOCKED`, ohne Skript und mit unverändertem Manifest |

Anm. 1: In beiden Läufen: die Skripte sind unverändert und in der Reihenfolge ihrer Nummern angewendet (das
Anweisungsprotokoll der Testdatenbank gleicht dem Inhalt der Skripte), die Strukturprüfung zeigt keinen Unterschied, das
Versionszeichen entsteht erst nach dem erfolgreichen `migrate` (bei einem scheiternden Skript bleibt es unverändert);
die Abweichung und der Fehlschlag ergeben `SCHEMA_MIGRATION_BLOCKED`, bei der Abweichung vor jeder Änderung; der Bericht
trägt `runnerName`, `runnerVersion` und je Skript `runnerChecksum`; `persistenceSchemaDigest`, Snapshots und `version`
sind in beiden Läufen gleich

Gates: `make schema-e2e-embedded` und `make schema-e2e-distributed` führen die Szenarien aus; `make schema-e2e-report`
validiert Bericht und Abdeckung. Der Bericht (JUnit XML und JSON nach SPEC-089) trägt zusätzlich `schemaCoverage`
(Abbildung Runtime auf die bestandenen Szenario-IDs), `runnerName`, `runnerVersion`, `generatorImageDigest` und
`scriptsManifestSha256`. Die Exit-Codes folgen SPEC-121 Nr. 4; ein fehlender, doppelter, nicht zugeordneter oder nicht
ausführbarer Pflichtfall blockiert und gilt nie als bestanden, ein entfernter Pflichtfall lässt das Gate fehlschlagen
(SPEC-155 Nr. 1). Ohne Betriebsadapter-Artefakt entfällt `make schema-e2e-distributed`, und der Bericht weist es als
`NOT_DELIVERED` aus (SPEC-121 Nr. 3). Die Szenarioklasse folgt SPEC-175. Die Sicherheitsfälle sind `SEC-26` und `SEC-28`
(SPEC-057). Die Vertragsprüfungen des Runners (`RUNNER-01` bis `RUNNER-07`) und des Generators (`GEN-01` bis `GEN-10`)
laufen in `make contract-test` (SPEC-281 Nr. 3, SPEC-295 Nr. 5).

### SPEC-269 — Schema-App: Aufbau, Kommandos, Ablauf und Rolle
Technische Ausführung von [LH-FA-35](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) und
[LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen). Die Schema-App ist die einzige Komponente, die
Snapshots der Typen veröffentlicht, auch bei eigener Persistenz (SPEC-256 Nr. 8), und bei der Persistenz über
`blf-persistence-jdbc` die einzige, die das Persistenzschema ändert (der Adapter selbst führt kein DDL aus, SPEC-257
Nr. 1 d)); das Framework in der Anwendung tut beides nie, auch nicht beim Start. Sie
migriert selbst: Der Runner ist Teil ihres Images, und der Lauf braucht keinen weiteren Schritt und keinen weiteren
Container (SPEC-257 Nr. 1).
1. **Aufbau:** Die Schema-App ist ein eigenständiges Programm (Kommandozeile, ein Prozess je Lauf), zusammengesetzt aus
   dem Framework-Teil `blf-schema-app` (SPEC-107) mit dem Port `SchemaMigrationRunner` (SPEC-281), den Typmodulen der
   Anwendung und der IAM-Module als Abhängigkeit im Classpath (SPEC-253 Nr. 1 und Nr. 7), einem Runner mit dem Treiber
   des Persistenzprodukts (SPEC-272 Nr. 1) und den Skripten mit den Dateien der Stände und dem Manifest des Release
   (SPEC-278). Sie enthält keinen Skriptgenerator (SPEC-295), keine Geschäftslogik, keinen Driving Adapter, keinen
   Worker und keine Regel-Engine; sie liest die Grundschema-Ressourcen der Module (SPEC-256 Nr. 1), ohne eine Klasse
   dieser Module zu laden (`ARCH-NEG-13`, SPEC-082). Sie ist nie Teil der Anwendung und läuft nie im Prozess der
   Anwendung.
2. **Kommandos und Targets (Soll):** `derive` (`make schema-derive`, Stufe 1: Snapshots, Digests und Schemadatei, ohne
   Datenbank) und `check` (`make schema-check`, SPEC-266) laufen im Build mit dem Framework-Teil und den Typmodulen.
   - a) `plan` (`make schema-plan`) ändert die Datenbank nicht (Nr. 2 c)) und schreibt außer den Ereignissen einer
     wirksamen TLS-Abweichung nichts (SPEC-267 Nr. 11 i) (1)); auf einer Datenbank ohne Audit-Tabelle endet es mit
     wirksamer Abweichung mit Exit 2 (SPEC-267 Nr. 11 i) (3)). Es führt die Schritte (a) bis (i) nach Nr. 3 aus, bricht
     an einer fehlenden Freigabe in (h) nicht ab und nennt die ausstehenden Skripte mit Umfang, Risiko und Umkehrbarkeit
     aus dem Manifest.
   - b) Seine Ausgabe ist der Bericht `SchemaMigrationPlan` mit den Feldern `runId`, `snapshotVersions`,
        `persistenceSchemaDigest`, `previousSchemaDigest?`, `scriptsManifestSha256`, `pendingScripts`,
        `requiredApprovals`, `rollbackTo?` und `tlsDeviations` (SPEC-267 Nr. 11 i), SPEC-257 Nr. 6). `pendingScripts`
        führt je ausstehendem Skript `n`, `phase`, `operationsTotal`, `destructiveCount`, `planFullyRollbackable` (die
        Anweisungen laufen transaktional, SPEC-278 Anm. 4), `irreversible?` (die Einträge des Manifests, SPEC-278
        Anm. 4) und `reversible` (`true`, wenn `destructiveCount` 0 ist, ein Rücknahme-Skript vorliegt und
        `irreversible` fehlt) aus dem Manifest (SPEC-278); `requiredApprovals` nennt die Arten der Freigabe,
        die der Lauf braucht (Nr. 8).
   - c) Der Bericht ist an `snapshotVersions` gebunden und wird wie `SchemaMigrationReport` archiviert und mit seinem
     SHA-256 geführt (SPEC-257 Nr. 6); `plan` lässt die Datenbank unverändert im Sinn von Nr. 3.
   - d) `migrate` (`make schema-migrate`) führt den Ablauf nach Nr. 3 aus, `rollback` (`make schema-rollback`, SPEC-257
     Nr. 7, SPEC-271 Nr. 4) denselben Ablauf für eine Rücknahme.
   - e) `approve` (`make schema-approve`) legt eine Freigabe nach Nr. 8 an. Es nimmt die verlangte Art als Parameter
     `--kind` (`DESTRUCTIVE` oder `PSEUDONYMIZATION`) und die Phase als `--phase` (Voreinstellung `expand`, wie bei
     `migrate`, SPEC-271 Nr. 2); ein anderer Wert von `--kind` ist ein Bedienfehler (Exit 2, vor jedem
     Datenbankzugriff). Es führt die Schritte (a) bis (g) und (i) nach Nr. 3 für diese Phase aus, prüft in (e) die
     Berechtigung der Art nach Nr. 8 a) und ändert außer der Freigabe, ihrem Audit-Ereignis und den Audit-Ereignissen
     einer TLS-Abweichung (SPEC-267 Nr. 11 i)) nichts; sein Bericht ist `SchemaMigrationReport` (SPEC-257 Nr. 6).
   - f) `make schema-scripts` (Stufe 2) und `make schema-app-image` (Stufe 3) sind Targets des Builds und kein Kommando
     der Schema-App.
   - g) `plan`, `migrate`, `rollback` und `approve` brauchen die Verbindung: Zugangsdaten der Rolle mit DDL-Rechten aus
     Umgebungsvariablen oder Dateien des Betreibers, nie aus dem Repository und nie aus dem Image.
3. **Ablauf von `migrate` (Stufe 4):** Die Schritte ohne Datenbank kommen zuerst, dann die Berechtigung, dann die
   Schritte, die die Datenbank lesen.
   - (a) Typmodule laden, Deklarationen und Erweiterungen per Reflection lesen und prüfen (SPEC-253 Nr. 4,
     `TYPE_REGISTRATION_INVALID`),
   - (b) Snapshots ableiten und `version` bilden (SPEC-255 Nr. 1 und Nr. 2),
   - (c) die Schemadatei der Phase ableiten (SPEC-256, SPEC-271 Nr. 2; Ausgangsstand aus dem Manifest, SPEC-255
     Nr. 4 e)) und prüfen, dass ihr Digest dem `persistenceSchemaDigest` des maßgeblichen Skripts der Phase im Manifest
     gleicht (SPEC-257 Nr. 2: das letzte bis einschließlich dieser Phase dieses Release, ohne eigenes Skript der Phase
     das letzte davor); sonst gehört das Image nicht zu diesen Typmodulen (Exit 2 vor jedem Datenbankzugriff),
   - (d) den SHA-256 jedes Skripts, jeder Datei eines Stands und des Manifests prüfen (SPEC-257 Nr. 4 (a), Exit 2 vor
     jedem Datenbankzugriff); erst danach baut der Lauf die Verbindung auf, erfasst eine wirksame TLS-Abweichung und
     stellt lesend fest, ob die Audit-Tabelle besteht (SPEC-267 Nr. 11 i)). Mit wirksamer Abweichung schreibt er deren
     Ereignisse jetzt, wenn sie besteht (dort (1)); fehlt sie, enden `plan`, `rollback` und `approve` hier mit Exit 2
     (dort (3)), und `migrate` schreibt sie erst in (j) (dort (2)),
   - (e) Access Token und Berechtigung prüfen (Nr. 5), ohne Datenbank,
   - (f) die Sperre nach Nr. 6 nehmen,
   - (g) die Kompatibilität je Typ gegen den aktiven Snapshot klassifizieren (SPEC-255 Nr. 3, Nr. 4 und Nr. 7; ein
     früherer Stand nach SPEC-255 Nr. 7 ist `SCHEMA_INCOMPATIBLE`, außer bei `rollback` mit `rollbackTo`, dessen
     `snapshotVersions` den abgeleiteten gleichen, SPEC-257 Nr. 7) und für eine anwendbare Strategie (SPEC-255 Nr. 4 e))
     die betroffenen Objekte je Typ zählen (Nr. 4); bei `rollback` danach die Länge pseudonymisierter Attribute nach
     SPEC-257 Nr. 7 h) und den Bestand nach SPEC-257 Nr. 7 g) prüfen,
   - (h) die Freigaben prüfen (Nr. 8),
   - (i) die Prüfungen nach SPEC-257 Nr. 4 (b) bis (d) ausführen, bei `rollback` zusätzlich SPEC-257 Nr. 7 c),
   - (j) den Runner `migrate` ausführen lassen: alle ausstehenden Skripte unverändert und in der Reihenfolge ihrer
     Nummern bis zum maßgeblichen Skript der Phase nach (c) (`targetN`, SPEC-281 Nr. 1 und Nr. 2); steht keines aus,
     wendet er nichts an, der Lauf migriert nichts, und (l) gilt unverändert (Idempotenz nach Nr. 6). Fehlt die
     Audit-Tabelle und ist eine TLS-Abweichung wirksam, übergibt die Schema-App die Ereignisse als `firstScriptWrite`
     (SPEC-281 Nr. 1), und der Runner schreibt sie in der Transaktion des Skripts `n` = 1 (SPEC-267 Nr. 11 i) (2));
     scheitert dieses Skript, endet der Lauf nach SPEC-267 Nr. 11 i) (3),
   - (k) die Strukturprüfung wiederholen, jetzt gegen die in (c) abgeleitete Schemadatei der Phase (sie gleicht der
     Datei des Stands des maßgeblichen Skripts),
   - (l) in einer Transaktion das Versionszeichen schreiben (SPEC-257 Nr. 5), die Snapshots veröffentlichen (SPEC-255
     Nr. 7: der vorige Snapshot nach `RETIRED`, der neue nach `PUBLISHED`), die `SchemaMigrationRun` mit `total` aus
     der Zählung in (g) anlegen (SPEC-255 Nr. 4), die verwendeten Freigaben verbrauchen (Nr. 8), das Audit-Ereignis
     `SCHEMA_PUBLISH` anfügen (SPEC-123) und das Outbox-Ereignis `SchemaPublished.v1` ablegen (SPEC-270 Nr. 1).
   - **Datenbank unverändert:** Die Schritte (a) bis (i) ändern die Datenbank nicht: Struktur, Verlauf des Runners,
     Versionszeichen, Snapshots und ihr Lebenszyklus, Läufe, Freigaben und Objektdaten bleiben gleich. Die Sperre (f)
     ist keine Änderung. Ein abgewiesener Lauf schreibt nur das Audit-Ereignis der Ablehnung (Nr. 5, Nr. 8) und die
     Audit-Ereignisse einer wirksamen TLS-Abweichung (SPEC-267 Nr. 11 i)). Auf einer Datenbank ohne Audit-Tabelle
     schreibt er keines von beiden; mit wirksamer Abweichung endet er mit Exit 2 (SPEC-267 Nr. 11 i) (3)), ohne sie mit
     seinem Befund. In diesem Sinn heißt „Datenbank unverändert“
     in den Festlegungen und Orakeln der Schema-App (SPEC-257, SPEC-258, SEC-28).
   - Scheitert (j), wendet der Runner kein weiteres Skript an und lässt das fehlgeschlagene nicht teilweise angewendet
     (`RUNNER-04`), früher angewendete Skripte des Laufs bleiben angewendet (SPEC-257 Nr. 4); Versionszeichen und
     Snapshots bleiben unverändert, die Freigaben bleiben unverbraucht, der Befund ist `SCHEMA_MIGRATION_BLOCKED`, und
     die Wiederholung desselben Release setzt den Lauf fort. Scheitert das Skript `n` = 1 auf einer Datenbank ohne
     Audit-Tabelle mit wirksamer TLS-Abweichung, endet der Lauf mit Exit 2 und dem Befund daneben (SPEC-267 Nr. 11 i)
     (3)).
   - Scheitert (k) oder (l), bleiben Versionszeichen und Snapshots ebenfalls unverändert (Befund bei (k)
     `SCHEMA_VERSION_MISMATCH`).
4. **Rolle in der Datenbank:** Die Schema-App läuft mit der Rolle nach SPEC-257 Nr. 3: DDL-Rechte, Rechte auf den
   Verlauf des Runners und Schreibrechte auf die Tabellen für Versionszeichen, Snapshots und ihren Lebenszyklus, Läufe,
   Freigaben, Audit und Outbox (Grundschema `blf_*` und `iam_*`).
   - a) PostgreSQL verlangt für `ALTER TABLE` das Eigentum an der Tabelle, und der Eigentümer hält alle Rechte an ihr
     und kann sie sich jederzeit wieder erteilen (PostgreSQL-Dokumentation, „ALTER TABLE“ und „Privileges“, abgerufen am
     2026-11-22). Die Rolle der Schema-App ist deshalb Eigentümerin der Tabellen `obj_*` und `rel_*` und kann deren
     Objektdaten lesen und schreiben; eine Rechtezusage darüber hinaus gibt die Spezifikation nicht.
   - b) Die Schema-App liest Objekt- und Relationsdaten nur zum Zählen in Schritt (g) (`count` je Typ und Bedingung,
     ohne Werte; für eine Strategie und bei einer Rücknahme nach SPEC-257 Nr. 7 g)) und schreibt sie nie; die Werte
     überträgt der Worker der Anwendung im `SchemaMigrationRun` (SPEC-255 Nr. 4).
   - c) Das Framework in der Anwendung führt kein DDL aus, veröffentlicht keine Snapshots, schreibt weder
     Versionszeichen noch `SnapshotLifecycle` und braucht dafür keine Rechte; es liest beides (SPEC-270 Nr. 2). Die
     Rechte der Rolle, mit der die Anwendung verbunden ist, vergibt der Betreiber (SPEC-202 Nr. 10).
5. **Berechtigung:** Jeder Lauf von `plan`, `migrate`, `rollback` und `approve` trägt den Access Token des startenden
   Principals, den die Schema-App wie das Framework in der Anwendung prüft (SPEC-091). `plan`, `migrate` und `rollback`
   verlangen die Berechtigung `schema.publish` (Deny-by-default, Policy der Installation als Konfiguration der
   Schema-App, SPEC-126, SPEC-202 Nr. 10), `approve` die Berechtigung der Art nach Nr. 8. Ohne sie endet der Lauf mit
   `ACCESS_DENIED` in Schritt (e), vor jedem Lesen der Datenbank, ohne Anzahl und Typen; der Versuch wird als Ablehnung
   (`SCHEMA_PUBLISH` bzw. `SCHEMA_APPROVAL` mit `REJECTED`) auditiert, soweit die Datenbank erreichbar ist und die
   Audit-Tabelle besteht; ohne sie bleibt die Ablehnung ohne Ereignis, und mit wirksamer TLS-Abweichung endet der Lauf
   mit Exit 2 (SPEC-267 Nr. 11 i) (3)). Kein
   Kommando nimmt einen zweiten Token oder einen Principal als Parameter an; eine Freigabe entsteht nur nach Nr. 8.
6. **Idempotenz und Sperre:** Ein Lauf mit demselben Release ändert nichts, wenn Versionszeichen und aktive Snapshots
   dem Ergebnis bereits entsprechen und kein Skript aussteht: keine neue `ordinal`, kein Ereignis `SCHEMA_PUBLISH` mit
   Wirkung und kein Ereignis `SchemaPublished.v1`. Zwei Läufe gleichzeitig sind ausgeschlossen: Der Lauf hält bis zu
   seinem Ende eine Sperre in der Datenbank (bei PostgreSQL ein Advisory Lock); ein zweiter Lauf endet mit Exit 2.
7. **Nachweis:** Der Bericht `SchemaMigrationReport` (SPEC-257 Nr. 6) gehört zum Release-Nachweis; die Schema-App ist
   ein Artefakt der Provenienz (SPEC-072) und trägt eine SBOM (SPEC-067).
8. **Freigabe (Vier-Augen-Regel,
   [LH-FA-35](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) e)):** Einen Lauf mit einer
   destruktiven Operation (ein ausstehendes Skript mit `destructiveCount` größer 0 nach dem Manifest, `allowDestructive`
   `true`, SPEC-264) oder mit einem Wechsel von `pseudonymization` (SPEC-255 Nr. 5 und Nr. 6) gibt ein zweiter
   Principal vorab mit `approve` frei.
   - a) **Datensatz:** `approve` legt in der Tabelle `blf_schema_approval` des Grundschemas je Art einen Datensatz an:

     ```text
     SchemaApproval { approvalId, kind, phase, scriptsManifestSha256, snapshotVersions, attributes?,
                      approvedBy, approvedAt, expiresAt, consumedByRunId? }
     ```

     `kind` ist `DESTRUCTIVE` (Berechtigung `schema.destructive.approve`) oder `PSEUDONYMIZATION` (Berechtigung
     `schema.pseudonymization.approve`; `attributes` nennt die Attribute `typeId.attributeId`, deren
     `pseudonymization` wechselt). `phase` ist die Phase aus `--phase` (Nr. 2 e)). `approvedBy` ist der Principal des
     Tokens von `approve`, `expiresAt` ist `approvedAt`
     plus `SCHEMA_APPROVAL_TTL` (SPEC-290). Das Anlegen wird als `SCHEMA_APPROVAL` auditiert (SPEC-123); der Datensatz
     trägt keine Attributwerte.
   - b) **Bindung:** Die Freigabe gilt nur für einen Lauf aus einem Image mit gleichem `scriptsManifestSha256` und
     gleichen `snapshotVersions` (bei `PSEUDONYMIZATION` mit gleichen `attributes`) in der Phase `phase`, also für genau
     ein Release und eine Phase; ein anderes Image, eine andere Phase und ein anderer Stand der Typen sind nicht
     gedeckt.
   - c) **Gültigkeit:** Die Freigabe gilt bis `expiresAt` und genau einmal: Der Lauf, der sie verwendet, setzt
     `consumedByRunId` in der Transaktion nach Nr. 3 (l); danach und nach `expiresAt` ist sie ungültig. Ein
     gescheiterter Lauf verbraucht sie nicht.
   - d) **Prüfung im Lauf (Schritt (h)):** Für jede Art, die der Lauf braucht, liegt eine gültige, gebundene Freigabe
     vor, und ihr `approvedBy` ist nicht der Principal, der den Lauf startet. Fehlt sie oder gibt sie der Starter frei,
     ist das Ergebnis bei `DESTRUCTIVE` `SCHEMA_MIGRATION_BLOCKED` und bei `PSEUDONYMIZATION`
     `SCHEMA_CHANGE_NOT_APPROVED`; die Datenbank bleibt unverändert (Nr. 3), und der Versuch wird als `SCHEMA_PUBLISH`
     mit `REJECTED` auditiert.
   - e) **Ohne Bedarf:** Braucht der Stand keine Freigabe der verlangten Art, legt `approve` keinen Datensatz an und
     nennt das im Bericht; das ist kein Befund.

### SPEC-270 — Veröffentlichung und Nachladen ohne Neustart
Technische Ausführung von [LH-FA-35](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) und von
[LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration) für die laufende Anwendung (Komponente `ARC-067`).
1. **Ereignis `SchemaPublished.v1`:** Outbox-Ereignis der Transaktion der Schema-App (SPEC-269 Nr. 3, SPEC-020) mit
   `{ persistenceSchemaDigest, snapshots: [{ typeId, version, ordinal, reason }], runId, publishedAt }`;
   Nachrichtenschlüssel ist `persistenceSchemaDigest`. Es trägt keine Attributwerte und keine Zugangsdaten; die
   Zustellung erfolgt mindestens einmal ohne Reihenfolgezusage, die Empfänger sind idempotent (SPEC-094).
2. **Auslöser und Versionszeichen:** Die Typregistratur stößt das Nachladen an, sobald das Ereignis eintrifft oder
   `SCHEMA_RELOAD_INTERVAL` (SPEC-273) seit der letzten Prüfung verstrichen ist, je nachdem, was zuerst eintritt; die
   Abfrage allein genügt, das Ereignis beschleunigt sie. Das Nachladen liest nur (Betriebsrolle, kein DDL, kein
   Schreibzugriff): das Versionszeichen (`blf_schema_state`) und die Snapshots mit `PUBLISHED` samt ihrem
   `SnapshotLifecycle` (SPEC-002), deren `ordinal` der Anwendung noch nicht bekannt ist. Stimmen beide mit dem lokalen
   Stand überein, geschieht nichts.
3. **Prüfung je neuem Snapshot** vor der Aktivierung: (a) der Digest über die kanonische Form ohne `version` ergibt
   `version` (SPEC-255 Nr. 2); (b) die `ordinal` folgt je Typ lückenlos auf die bekannte; (c) der Snapshot ist als Daten
   lesbar, also gehören alle Datentypen und Ergänzungen zu den geschlossenen Mengen (SPEC-254, SPEC-253 Nr. 3), wobei
   eine unbekannte neuere Version des Typmoduls kein Fehler ist, solange das erfüllt ist; (d) die Änderung gegenüber dem
   aktiven Snapshot ist kompatibel (SPEC-255 Nr. 3), durch einen angelegten `SchemaMigrationRun` gedeckt (SPEC-255
   Nr. 4) oder Teil einer Rücknahme (`reason` `ROLLBACK` im `SnapshotLifecycle` des Snapshots, SPEC-271 Nr. 4; das
   Merkmal schreibt nur die Schema-App in der Transaktion der Veröffentlichung, SPEC-269 Nr. 3 (l)), deren Snapshot die
   Instanz dann ebenso übernimmt; das sind die drei Fälle von
   [LH-FA-35](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) d); (e) das Versionszeichen
   nennt den `persistenceSchemaDigest` des Ereignisses bzw. der Snapshot-Zeile.
4. **Aktivierung:** Besteht jeder neue Snapshot die Prüfung, werden alle gemeinsam atomar aktiv (je Instanz im Speicher,
   kein Teilzustand). Auswertungen, die danach beginnen, pinnen den neuen Snapshot; laufende bleiben auf dem Snapshot,
   den sie beim Start gepinnt haben (SPEC-027, SPEC-119 Nr. 2), und ein Objekt trägt die `schemaVersion`, gegen die es
   validiert wurde (SPEC-001). Neue Felder sind sofort über `properties`, die REST-Verträge gemäß Snapshot (SPEC-253 Nr.
   5, SPEC-019, SPEC-215) und in Regeln, `@Unique`, `@Indexed` und der Pseudonymisierung nutzbar. Der typisierte Zugriff
   nutzt weiterhin die Klassen im Typmodul der Anwendung: Ein Feld, das keine Klasse des laufenden Release kennt, ist
   darüber erst nach einem neuen Release der Anwendung erreichbar, und eine typisierte Änderung eines Objekts lässt die
   Attribute unverändert, die ihre Klasse nicht kennt (SPEC-253 Nr. 9).
5. **Fehler:** Besteht ein Snapshot die Prüfung nicht oder scheitert das Lesen, bleibt der bisherige Stand aktiv (kein
   Teilzustand): Fehlerklasse `SCHEMA_RELOAD_FAILED` (SPEC-120) mit der Ursache als `reasonCode`
   (`SCHEMA_INCOMPATIBLE`, `SNAPSHOT_DIGEST_MISMATCH`, `SNAPSHOT_ORDINAL_GAP`, `SNAPSHOT_NOT_READABLE`,
   `SCHEMA_VERSION_MISMATCH`, `STORE_UNAVAILABLE`), ein Logeintrag (SPEC-128, ohne Attributwerte), die Metrik
   `blf.schema.reload` (Attribut `outcome`, SPEC-130) und ein Befund `SchemaReloadStatus { lastSuccessAt,
   lastFailureAt?, reasonCode?, pendingDigest? }`, lesend über die Introspection mit `schema.read` (SPEC-019). Die
   Wiederholung erfolgt im nächsten Intervall; das Framework ändert die Datenbank dabei nie.
6. **Instanzen mit verschiedenem Stand (Rolling Update):** Jede Instanz übernimmt veröffentlichte Snapshots nach Nr. 3,
   unabhängig vom Release ihrer Anwendung. Beim Start verlangt das Framework dagegen Digest-Gleichheit: Jede aus den
   registrierten Typen abgeleitete `version` gleicht der des aktiven Snapshots, und der abgeleitete
   `persistenceSchemaDigest` gleicht dem Versionszeichen (SPEC-255 Nr. 7, SPEC-257 Nr. 5): Eine Instanz, die mit einem
   älteren Release neu startet, nachdem die Schema-App einen neuen Stand veröffentlicht hat, startet nicht
   (`SCHEMA_VERSION_MISMATCH`, fail-closed), und die laufenden Instanzen bleiben unberührt (SPEC-271 Nr. 1).

### SPEC-271 — Betriebsregel: Reihenfolge, Idempotenz, inkompatible Änderungen und Rücknahme
1. **Reihenfolge je Release:** Die fünf Stufen nach SPEC-257 Nr. 2. Die Stufen 1 bis 3 laufen im Build (Ableiten,
   Skripte erzeugen, Image bauen); Stufe 4 ist der Lauf der Schema-App mit der neuen Version der Typmodule (Prüfungen,
   Runner, Versionszeichen, Veröffentlichung der Snapshots, SPEC-269 Nr. 3); Stufe 5 ist der Start des Frameworks in der
   Anwendung bzw. im Betriebsadapter in der neuen Version, der nichts veröffentlicht und nichts migriert, sondern prüft
   (SPEC-255 Nr. 7). Die einzige Vorgabe an den Betrieb ist, dass Stufe 4 vor Stufe 5 abgeschlossen ist; die Schema-App
   migriert selbst, ein weiterer Migrationsschritt liegt nicht dazwischen. Für die Rücknahme gilt diese Vorgabe nicht;
   ihre Reihenfolge legt das Framework nicht fest (Nr. 4 c)). Weicht der abgeleitete Digest vom Versionszeichen der
   Datenhaltung ab, verweigert das Framework den Start (`SCHEMA_VERSION_MISMATCH`, fail-closed, SPEC-257 Nr. 5); ein
   bereits laufender Prozess des alten Release bleibt unberührt, und das Framework lädt in ihm den neuen Snapshot nach
   (SPEC-270). Die Schema-App ist idempotent und wiederholbar (SPEC-269 Nr. 6); ein fehlgeschlagener Lauf lässt das
   Versionszeichen unverändert.
2. **Inkompatible Änderungen im Betrieb (Expand und Contract):** Sie sind nur mit einer Migrationsstrategie
   `@MigratesFrom` zulässig (SPEC-255 Nr. 4) und laufen in zwei Schritten: zwei Läufe `migrate` mit der Phase `expand`
   und `contract` (Parameter `--phase`, Voreinstellung `expand`).
   - a) Stufe 2 erzeugt die Skripte beider Phasen mit aufeinanderfolgenden Nummern, eine Phase ohne Änderung keines;
     der Lauf mit `--phase expand` bzw. `--phase contract` migriert bis zum maßgeblichen Skript der Phase (SPEC-257
     Nr. 2; `targetN`, SPEC-281 Nr. 1).
   - b) `expand` erweitert die Struktur (neue Tabellen und Spalten) und verengt nichts: Ein Attribut, das die Strategie
     auffüllt, trägt in der Datenbank kein `required: true`, und entfernte Attribute und Typen bleiben bestehen
     (SPEC-256 Nr. 9); die Schema-App veröffentlicht den neuen Snapshot und legt den `SchemaMigrationRun` an, den der
     Worker der Anwendung in Gruppen abarbeitet (SPEC-255 Nr. 4).
   - c) Alter und neuer Snapshot sind bis zum Abschluss gleichzeitig lesbar.
   - d) `contract` leitet die endgültige Schemadatei ab und wird mit `SCHEMA_MIGRATION_BLOCKED` abgewiesen, solange ein
     `SchemaMigrationRun` des betroffenen Typs nicht `COMPLETED` ist; danach verengt er (Pflicht, Entfernen; destruktive
     Operationen nur mit `SCHEMA_ALLOW_DESTRUCTIVE` und Freigabe nach SPEC-269 Nr. 8).
   - e) Das Versionszeichen trägt die Phase (SPEC-257 Nr. 5). Braucht keine Änderung eine Strategie, sind beide Phasen
     byte-gleich, es entsteht höchstens ein Skript (in `expand`), und ein Lauf genügt.
3. **Rolling Update:** Die Reihenfolge nach Nr. 1 gilt auch beim gestaffelten Austausch der Instanzen: Instanzen des
   alten und des neuen Release laufen gleichzeitig, sobald der Stand veröffentlicht ist, und beide arbeiten mit dem
   Snapshot, den sie nach SPEC-270 Nr. 4 aktiv haben. Ein Release, das eine nicht mehr lesbare Struktur erwartet, ist
   nur über Nr. 2 zulässig.
4. **Rücknahme:** Eine Rücknahme ist nur mit `SCHEMA_ALLOW_ROLLBACK` `true` zulässig (SPEC-289); in der
   Voreinstellung wird ein früherer Stand nicht veröffentlicht.
   - a) Sie ist ein Release, dessen Typmodule den vorigen Stand ergeben: Das Image dafür baut der Build aus diesem
     Stand, und Stufe 2 erzeugt die Differenz vom aktuellen zum vorigen Stand; `plan` nennt vorab, ob sie destruktive
     Operationen enthält.
   - b) `rollback` (`make schema-rollback`) nimmt das Schema als Vorwärtskorrektur über den Runner zurück (SPEC-257
     Nr. 7) und setzt das Versionszeichen auf den vorigen Digest. Die Rücknahme veröffentlicht die Snapshots des vorigen
     Stands erneut mit neuer `ordinal` und `reason` `ROLLBACK` im `SnapshotLifecycle` (SPEC-002; Audit
     `SCHEMA_PUBLISH` mit `reasonCode` `ROLLBACK`); sie ist die einzige Ausnahme von
     der Regel, dass ein früherer Stand nicht erneut veröffentlicht wird (SPEC-255 Nr. 7), und braucht dieselbe
     Berechtigung und dieselben Freigaben wie `migrate` (SPEC-269 Nr. 5 und Nr. 8).
   - c) Eine laufende Instanz übernimmt den Rücknahme-Stand beim Nachladen (SPEC-270 Nr. 3 (d)). Die Reihenfolge, in
     der der Betreiber die Anwendung und das Schema zurücknimmt, legt das Framework nicht fest; beim Start verweigert es
     den Start, wenn die registrierten Typen nicht zum veröffentlichten Stand passen (`SCHEMA_VERSION_MISMATCH`, Nr. 1,
     SPEC-255 Nr. 7).

### SPEC-272 — Werkzeugkette der Schema-Skripte: Form, Pinning und Vertrauensgrenze
Dieser Abschnitt gilt für jede Bestückung der Schema-App; die Werkzeuge und Werte der Referenzbestückung stehen in
SPEC-282.
1. **Form:** Zwei Rollen an zwei Orten (SPEC-257 Nr. 1). (a) Der Skriptgenerator (Vertrag SPEC-295) läuft als
   Container-Image per Digest im Build und, nur lesend und nur mit der Fähigkeit `compare`, im Betreiberschritt
   `make schema-verify` (SPEC-257 Nr. 2); er liegt in keinem ausgelieferten Artefakt und läuft nie im Lauf der
   Schema-App. (b) Der Runner liegt als Bibliothek hinter dem Port `SchemaMigrationRunner` (SPEC-281) im Image der
   Schema-App, zusammen mit dem JDBC-Treiber des Persistenzprodukts, der einzigen Treiberabhängigkeit des Images. Das
   Image enthält die Skripte, die Dateien der Stände und das Manifest des Release (SPEC-278), keinen Skriptgenerator und
   keinen Treiber für ein anderes Datenbanksystem. Der Runner läuft im Prozess der Schema-App, nicht als
   Container-Aufruf (kein Docker-in-Docker), liest die Skripte aus dem Dateisystem des Images und bietet keine
   Operation, die Objekte entfernt oder den Verlauf verändert (SPEC-281 Nr. 1).
2. **Bau des Images:** `make schema-app-image` baut das Image Docker-only aus den Typmodulen, `blf-schema-app`, den
   Artefakten des Runners und des Treibers, den Skripten, den Dateien der Stände und dem Manifest auf der gepinnten
   Basis. Der Bezug vergleicht den SHA-256 jedes Artefakts mit dem Wert der Pin-Konfiguration (Nr. 3) und bricht bei
   Abweichung mit Exit 2 ab, vor der Verwendung und vor jedem Datenbankzugriff; der Bau prüft außerdem, dass die Skripte
   unter `schema/` dem Manifest entsprechen und je Phase der Digest des maßgeblichen Skripts (SPEC-257 Nr. 2) dem der
   Ableitung (Stufe 1) gleicht. Die erwarteten Werte stehen im Repository, nicht nur im Release.
3. **Pinning:** Jedes Artefakt der Werkzeugkette (Artefakte des Runners, Treiber) trägt Version, Dateiname und SHA-256,
   jedes Image (Generator, Basis) einen Digest, in der Pin-Konfiguration im Repository der Anwendung. Die transitiven
   Abhängigkeiten von Runner und Treiber, die in das Image gelangen, stehen mit Version und SHA-256 in der
   Verifikationsdatei des Builds (bei Gradle die Dependency-Verification `gradle/verification-metadata.xml`); ein
   Artefakt ohne Eintrag oder mit abweichendem SHA-256 bricht den Bau mit Exit 2 ab. Die Verifikationsdatei gehört zur
   Pin-Konfiguration; eine Änderung ist
   eine reviewte Änderung dieser Konfiguration und braucht eigene E2E-Läufe (SPEC-187 Nr. 5). Das Manifest nennt Version
   und Digest des Generators (`generator`); weichen sie von der Pin-Konfiguration ab, schlägt `make schema-check` fehl.
   Die Werte der Referenzbestückung stehen in SPEC-261, SPEC-274 und SPEC-275 (SPEC-282 Nr. 3).
4. **Vertrauensgrenze:** Der Hash bzw. Digest sichert gegen den Austausch eines Artefakts nach dem Pinnen, nicht gegen
   ein beim Erstbezug bereits kompromittiertes. Eine Kompromittierung des Generators wirkt über die erzeugten Skripte;
   sie sind lesbares SQL, stehen im Pull Request zur Prüfung und sind durch ihren SHA-256 festgelegt. Eine
   Kompromittierung des Runners wirkt mit den Rechten der Migrationsrolle, eine des Generators im Betreiberschritt
   `make schema-verify` mit den Rechten der lesenden Rolle (SPEC-257 Nr. 2 a)). Alle drei sind ein dokumentiertes
   Restrisiko
   (THR-031, SPEC-113). Gegenmaßnahmen, die es senken und den Pin nicht ersetzen: die Spiegelung der Artefakte in den
   eigenen Artefaktspeicher, ein Bau aus dem Quelltext des Tags und der Vergleich des Hashes mit einem zweiten,
   unabhängigen Bezug. Der Befund zu den Bezügen der Referenzbestückung steht in SPEC-282 Nr. 4.
5. **Lizenz:** Runner und Treiber liegen im Image der Schema-App; sie und ihre Abhängigkeiten unterliegen der
   Lizenzpolicy (SPEC-196), und eine Lizenz außerhalb der Policy wird zur manuellen Klärung markiert (SPEC-070). Der
   Generator ist ein Werkzeug, das der Build nur aufruft, und liegt in keinem ausgelieferten Image: Für ihn zählt nach
   dem Geltungsbereich von SPEC-196 seine eigene Lizenz, das Image verbreitet seine Bestandteile nicht weiter, und er
   bleibt Teil der Werkzeugkette der Supply-Chain-Prüfung (SPEC-115). Die Lizenzen der Referenzbestückung stehen in
   SPEC-282 Nr. 5.

### SPEC-281 — Port `SchemaMigrationRunner` und Vertragsprüfung
Technische Ausführung von [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[LH-FA-35](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) und
[LH-QA-34](lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration) für die Ausführung der Skripte. Die
Schema-App führt die Skripte des Release nicht selbst aus, sondern über den Port `SchemaMigrationRunner` (SPEC-269
Nr. 3). Der Port gehört zum Framework-Teil `blf-schema-app` (SPEC-107); jede Runner-Bibliothek ist ein Adapter im
Prozess der Schema-App (SPEC-257 Nr. 1). Welche Bibliothek die Schema-App verwendet, bestimmt ihre Bestückung (die der
Referenzanwendung: SPEC-282); die Wahl ändert Form der Skripte, Manifest, Prüfungen, Berichtsfelder und Betriebsregel
nicht.
1. **Port:** Der Port hat vier Operationen; `connection` ist die Verbindung der Rolle mit DDL-Rechten (SPEC-257 Nr. 3),
   die die Schema-App übergibt.

   ```text
   SchemaMigrationRunner {
     info(): RunnerInfo { name, version }
     history(connection): List<AppliedScript { n, runnerChecksum, success }>
     validate(scripts: ScriptSet, connection): RunnerValidation { findings: List<{ n, kind }> }
     migrate(scripts: ScriptSet, targetN, connection, firstScriptWrite?: StatementList):
       RunnerResult { applied, failedN?, history }
   }
   ```

   - `ScriptSet` ist der Satz der Skripte unter `/app/schema/` in der Form von SPEC-278 mit `n`, Dateiname, Inhalt und
     SHA-256 aus dem Manifest. `kind` ist `CHECKSUM_MISMATCH`, `MISSING_SCRIPT`, `UNEXPECTED_SCRIPT` oder
     `NOT_SUCCESSFUL`.
   - `firstScriptWrite` ist eine Folge parametrisierter Anweisungen der Schema-App: die Audit-Ereignisse einer
     TLS-Abweichung auf einer Datenbank ohne Audit-Tabelle (SPEC-267 Nr. 11 i) (2), SPEC-269 Nr. 3 (j)). Der Runner
     führt sie in der Transaktion des Skripts `n` = 1 nach dessen Anweisungen aus, sodass Skript und Anweisungen
     gemeinsam festgeschrieben werden oder keines von beiden; sie sind kein Teil eines Skripts, gehen in keine
     Prüfsumme und in keinen Verlauf ein. Die Schema-App übergibt sie nur bei leerem Verlauf; erhält der Runner sie bei
     nicht leerem Verlauf, endet `migrate` vor jeder Änderung.
   - Der Port hat keine Operation, die Objekte der Datenbank entfernt, den Verlauf ändert oder repariert, ein Skript als
     angewendet markiert, ohne es auszuführen, oder ein Skript zurücknimmt. Die Rücknahme ist eine Vorwärtskorrektur
     (SPEC-257 Nr. 7).
2. **Vertrag:** Die Menge der Regeln ist geschlossen; eine weitere Regel ist eine Änderung dieser Spezifikation
   (SPEC-121 Nr. 1). Jeder Runner erfüllt jede Regel; die Schema-App prüft zusätzlich selbst den SHA-256 jedes Skripts
   und den Verlauf gegen das Versionszeichen (SPEC-257 Nr. 4) und verlässt sich nicht allein auf den Runner.

   | ruleId | Regel | Festlegung |
   |---|---|---|
   | `RUNNER-01` | Skripte unverändert | Der Runner wendet die Bytes jedes Skripts an, wie die Schema-App sie übergibt (SHA-256 gleich dem Manifest). Er ergänzt, entfernt oder ersetzt nichts, auch keine Platzhalter; `firstScriptWrite` ist kein Teil des Skripts (`RUNNER-05`). |
   | `RUNNER-02` | Reihenfolge | Aufsteigend nach `n`, lückenlos, ohne ein Skript auszulassen und nur bis `targetN`; ein angewendetes Skript wird nie erneut angewendet, und ein Skript mit kleinerem `n` als das letzte angewendete wird nicht nachgeholt. |
   | `RUNNER-03` | Prüfsummen und Verlauf | `history` liefert je angewendetem Skript `n`, `runnerChecksum` und `success`; `validate` meldet jede Abweichung zwischen Verlauf und Skriptsatz (geänderte Prüfsumme, fehlendes oder zusätzliches Skript, nicht erfolgreich angewendetes Skript) und ändert nichts. |
   | `RUNNER-04` | Fehler im Skript | Scheitert ein Skript, wendet der Runner kein weiteres an und meldet `failedN` und den Verlauf; früher angewendete Skripte bleiben, das fehlgeschlagene hinterlässt keinen Teilzustand, soweit die Datenbank DDL in einer Transaktion ausführt, sonst nennt der Befund das (SPEC-257 Nr. 4). |
   | `RUNNER-05` | Keine Veröffentlichung | Der Runner schreibt weder Versionszeichen noch Snapshots noch Audit- oder Outbox-Ereignisse und ändert keine Tabelle des Grundschemas; das tut die Schema-App erst nach dem erfolgreichen `migrate` und der Strukturprüfung (SPEC-257 Nr. 5, SPEC-269 Nr. 3). Einzige Ausnahme sind die Anweisungen aus `firstScriptWrite` (Nr. 1): Er führt sie genau in der Transaktion des Skripts `n` = 1 nach dessen Anweisungen aus, unverändert und in keiner anderen Transaktion. |
   | `RUNNER-06` | Berichtsfelder | `info` liefert `name` und `version`, der Verlauf je Skript die `runnerChecksum`; daraus entstehen `runnerName`, `runnerVersion` und `appliedScripts[].runnerChecksum` im Bericht und im Versionszeichen (SPEC-257 Nr. 5 und Nr. 6). Ein Runner, der sie nicht liefert, besteht den Vertrag nicht. |
   | `RUNNER-07` | Fail-closed und Grenze | Eine Abweichung nach `RUNNER-03` oder ein nicht lesbarer Verlauf beendet den Lauf vor jeder Änderung (`SCHEMA_MIGRATION_BLOCKED`, bei einem nicht erreichbaren Runner Exit 2). Der Runner läuft im Prozess der Schema-App, startet keinen Container und kein weiteres Programm und nutzt nur die übergebene Verbindung. |

3. **Vertragsprüfung:** Je Regel gibt es einen Fall nach dem Muster der Port-Contract-Fixtures (SPEC-078); die Fälle
   laufen in `make contract-test` (SPEC-081) gegen jeden Runner, den ein Release ausliefert (den der Bestückung nach
   SPEC-282 und den Test-Runner nach Nr. 4), und gegen jeden Runner, den eine andere Bestückung für die Schema-App
   verwendet, sobald er sie besteht. Der Bericht nennt je Fall `ruleId`, `runnerName`, `runnerVersion` und das Ergebnis;
   ein fehlender, doppelter oder nicht ausführbarer Fall blockiert (SPEC-155 Nr. 1).

   | Fall | Aufbau | Orakel |
   |---|---|---|
   | `RUNNER-01` | Ein Skript mit Zeichenfolgen, die ein Runner umdeuten könnte (Platzhalter-Syntax `${x}`, Kommentare, Semikolon in einer Zeichenkette) | Die an der Testdatenbank beobachteten Anweisungen gleichen dem Inhalt des Skripts (Anweisungsprotokoll, SPEC-086) |
   | `RUNNER-02` | Skriptsatz `n` = 1 bis 4 mit Verlauf bis 2 und `targetN` = 3; Skriptsatz mit Lücke in `n`; Skript mit `n` kleiner als das letzte angewendete | Nur Skript 3 wird angewendet; Lücke und Nachholen werden abgewiesen, die Datenbank bleibt unverändert |
   | `RUNNER-03` | Verlauf mit geänderter Prüfsumme; fehlendes Skript; zusätzliches Skript im Satz; nicht erfolgreich angewendetes Skript | `validate` nennt je Fall `n` und `kind`; die Datenbank bleibt unverändert |
   | `RUNNER-04` | Skript 3 eines Satzes scheitert (Fehlerinjektion, SPEC-087); Wiederholung nach Behebung | `failedN` = 3, angewendet sind 1 und 2, kein weiteres Skript, der Verlauf nennt den Stand; die Wiederholung setzt bei 3 fort |
   | `RUNNER-05` | Erfolgreiches `migrate` eines Satzes; auf einer leeren Datenbank ein Satz ab `n` = 1, dessen Skript 1 eine Tabelle anlegt, mit `firstScriptWrite` (eine Zeile in diese Tabelle), einmal erfolgreich und einmal mit eingespieltem Fehler in Skript 1 (Fehlerinjektion, SPEC-087); `firstScriptWrite` bei nicht leerem Verlauf | Ohne `firstScriptWrite`: Tabellen des Grundschemas (`blf_*`, `iam_*`) unverändert, kein Versionszeichen, kein Snapshot, kein Ereignis; außer den Anweisungen der Skripte hat der Runner nur seinen Verlauf geändert. Mit `firstScriptWrite`: erfolgreich sind Skript 1 und die Zeile festgeschrieben, mit dem Fehler keines von beiden (die Tabelle fehlt, der Verlauf nennt Skript 1 nicht als erfolgreich); bei nicht leerem Verlauf endet `migrate` vor jeder Änderung |
   | `RUNNER-06` | `info` und `history` nach einem erfolgreichen Lauf und nach seiner Wiederholung | `name`, `version` und je Skript `runnerChecksum` vorhanden; die Prüfsumme ist bei der Wiederholung gleich |
   | `RUNNER-07` | Verlauf mit Abweichung vor `migrate`; Prozess- und Socket-Inventar des Prüflings während des Laufs | Abbruch vor jeder Änderung; kein Container, kein weiteres Programm, keine weitere Verbindung (Muster: `SCIM-E2E-007`, SPEC-151) |

4. **Test-Runner:** `blf-testing` (SPEC-107) liefert einen Runner für den Port, der die Skripte über JDBC anwendet (je
   Skript eine Transaktion, eigener Verlauf), `firstScriptWrite` nach `RUNNER-05` ausführt, jeden Aufruf mit seinen
   Argumenten aufzeichnet und einen Fehler nach `RUNNER-04` einspielen kann (Fehlerinjektion, SPEC-087), auch in Skript
   `n` = 1 mit `firstScriptWrite` (SEC-17 (s)). Er ist ein zweiter Runner im Sinn von `SCHEMA-E2E-025`
   (SPEC-258) und erfüllt dieselben Fälle wie jeder andere.
5. **Randformen:** Wie eine eigene Persistenz (SPEC-256 Nr. 8) ihr Schema migriert, legt das Framework nicht fest; der
   Port gilt für sie nur, soweit die Skripte über die Schema-App ausgeführt werden. Liest der Runner einen vorhandenen
   Verlauf nicht, weil ihn ein anderer Runner angelegt hat, ist das eine Abweichung nach `RUNNER-03`; den Wechsel des
   Runners bei bestehender Datenbank legt das Framework nicht fest.

### SPEC-295 — Vertrag des Skriptgenerators
Technische Ausführung von [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) und
[LH-QA-34](lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration) für die Erzeugung der Skripte. Stufe
2 (SPEC-257 Nr. 2) erzeugt die Skripte des Release nicht selbst, sondern über einen Skriptgenerator, der diesen Vertrag
erfüllt; `make schema-verify` nutzt dessen optionale Fähigkeit `compare`. Der Vertrag gehört zum Framework, der
Generator ist ein Werkzeug der Bestückung (die der Referenzanwendung: SPEC-282 Nr. 2). Die Wahl ändert Schemaformat
(SPEC-256), Form der Skripte und Manifest (SPEC-278), Prüfungen, Berichtsfelder und Betriebsregel nicht.
1. **Form:** Der Generator ist ein Schritt des Builds: ein Programm in einem Container, dessen Image per Digest gepinnt
   ist (SPEC-272 Nr. 3), Docker-only, im Build ohne Datenbank und ohne Netz. Er liest Schemadateien im Format von
   SPEC-256, schreibt Skripte in SQL des Dialekts `PERSISTENCE_DIALECT` (SPEC-260) und je Aufruf einen Bericht. Er liegt
   in keinem ausgelieferten Image, läuft nie im Lauf der Schema-App und erhält nie die Verbindung der Rolle mit
   DDL-Rechten. Namen und Ablage der Skripte legt `make schema-scripts` über die Ausgabepfade fest (SPEC-278).
2. **Operationen:**

   ```text
   SchemaScriptGenerator {
     info(): GeneratorInfo { name, version, capabilities }
     initial(target, dialect): GeneratorResult
     diff(from, target, dialect, allowDestructive, withRollback): GeneratorResult
     compare(target, connection): CompareResult { equal, differences }      // optional
   }
   GeneratorResult { status, script?, rollbackScript?, report }
   ```

   - `target` und `from` sind Schemadateien nach SPEC-256. `initial` erzeugt das vollständige DDL von `target`
     (Anfangsstand); `diff` das Up-Skript von `from` nach `target`, Datei gegen Datei, und mit `withRollback` zusätzlich
     das Rücknahme-Skript von `target` nach `from`, wenn der Generator es erzeugt; sonst fehlt `rollbackScript`, und
     `script` gilt unverändert.
   - `status` ist `PASS`, `BLOCKED` oder `ERROR`. `BLOCKED` heißt, dass der Generator die verlangte Ausgabe nicht
     vollständig erzeugt, mit Grund und Diagnosen im Bericht (`GEN-06`); `ERROR` ist ein Fehler des Werkzeugs oder
     seiner Umgebung. Nur `PASS` liefert `script`. Wie Stufe 2 das Ergebnis abbildet (`PASS`, `FAIL` mit
     `SCHEMA_GENERATION_BLOCKED`, `ERROR`), steht in SPEC-257 Nr. 4.
   - `allowDestructive` lässt Operationen zu, die Strukturen mit Daten entfernen (`GEN-03`); `make schema-scripts` setzt
     es genau bei `SCHEMA_ALLOW_DESTRUCTIVE` `true` (SPEC-264).
   - `compare` ist optional; `capabilities` nennt sie, wenn der Generator sie anbietet. Sie vergleicht `target`, die
     Datei des aktiven Stands, mit der Datenbank der Installation über die Verbindung einer Rolle, die nur liest
     (SPEC-257 Nr. 2 a), `GEN-10`): `equal` ist wahr ohne Abweichung, `differences` nennt je Abweichung Objekt und Art.
     `make schema-verify` nutzt sie, wenn der Generator der Bestückung sie anbietet; sie ist ein Betreiberschritt, keine
     Prüfung des Frameworks (SPEC-257 Nr. 2).
   - Der Vertrag hat keine Operation, die eine Datenbank ändert oder Skripte ausführt; das tut der Runner in der
     Schema-App (SPEC-281).
3. **Bericht:** Jeder Aufruf von `initial` und `diff` liefert den Bericht als Datei (YAML, SPEC-278) mit diesen Feldern:

   ```text
   GeneratorReport { generatorName, generatorVersion, status, operationsTotal, destructiveCount,
                     planFullyRollbackable, irreversible?: [{ reason, table, column, details? }], reason?,
                     diagnostics: [{ code, table?, column?, message }] }
   ```

   - `operationsTotal` ist die Zahl der Anweisungen des Skripts, `destructiveCount` die Zahl der Operationen darunter,
     die Strukturen mit Daten entfernen (`GEN-03`); `planFullyRollbackable` ist wahr, wenn jede Anweisung des Skripts in
     einer Transaktion läuft (`GEN-07`). `irreversible` nennt je Spalte, deren Änderung der Generator in der
     Gegenrichtung nicht erzeugt (`GEN-08`), den Grund `reason` (Großbuchstaben, Ziffern und `_`) und weitere Angaben in
     `details` (Name und Wert). Die Gründe sind eine offene Angabe des Generators; die der Referenzbestückung stehen in
     SPEC-282 Nr. 2 c).
   - `reason` und `diagnostics` nennen bei `BLOCKED` und `ERROR` den Grund, je Diagnose mit `table` und `column`, soweit
     eine Spalte betroffen ist. Ein Generator führt eigene Felder zusätzlich; der Bericht wird unverändert abgelegt
     (`reportSha256`, SPEC-278 Anm. 4).
   - `make schema-scripts` übernimmt `operationsTotal`, `destructiveCount`, `planFullyRollbackable` und `irreversible`
     in das Manifest und `generatorName` und `generatorVersion` mit dem Digest des Images in `generator` (SPEC-278 Anm.
     4). Die Bedeutung dieser Felder legt dieser Abschnitt fest; ihre Herkunft bei der Referenzbestückung steht in
     SPEC-282 Nr. 2 c).
4. **Vertrag:** Die Menge der Regeln ist geschlossen; eine weitere Regel ist eine Änderung dieser Spezifikation
   (SPEC-121 Nr. 1). Jeder Generator erfüllt jede Regel, `GEN-10` nur, wenn er `compare` anbietet. `make schema-check`
   prüft zusätzlich selbst die Skripte gegen eine frische Erzeugung und die Digests der Stände (SPEC-266) und verlässt
   sich nicht allein auf den Generator.

   | ruleId | Regel | Festlegung |
   |---|---|---|
   | `GEN-01` | Determinismus | Dieselben Eingaben (Dateien, Dialekt, Optionen) ergeben mit derselben Version des Generators byte-gleiche Skripte, Rücknahme-Skripte und Berichte; Skript und Bericht tragen keinen Zeitstempel, keinen Pfad und keinen anderen Wert der Umgebung. |
   | `GEN-02` | Abgeschlossenheit | `initial` und `diff` greifen auf keine Datenbank und kein Netz zu, lesen nur die übergebenen Dateien und schreiben nur in die Ausgabepfade; sie lesen keine Zugangsdaten. |
   | `GEN-03` | Destruktiv nur mit Option | Eine Operation, die eine Struktur mit Daten entfernt (Tabelle, Spalte), zählt in `destructiveCount`; ohne `allowDestructive` meldet der Generator für eine Differenz mit einer solchen Operation `BLOCKED`. `initial` meldet stets `destructiveCount` 0. |
   | `GEN-04` | Werteliste | Ein CHECK `ck_<spalte>` mit dem Ausdruck `<spalte> IN (…)` an einer Textspalte ist die Werteliste dieser Spalte (SPEC-256 Nr. 11): Eine geänderte Werteliste löst den CHECK unter seinem Namen und legt ihn unter demselben Namen mit der neuen Liste an, das Rücknahme-Skript ebenso mit der alten, beides mit `destructiveCount` 0; derselbe Wertevorrat in anderer Reihenfolge oder Schreibweise ist keine Änderung und ergibt keine Anweisung; eine neue Tabelle oder Spalte erhält den CHECK unter seinem Namen, eine entfernte Spalte nimmt ihn mit. |
   | `GEN-05` | Namen | Der Generator übernimmt jeden Namen der Schemadatei unverändert und kürzt keinen, erzeugt Bezeichner ohne Namensraum und setzt sie so, dass ein reserviertes Wort des Dialekts das Skript nicht bricht. |
   | `GEN-06` | Kein Teilergebnis | Erzeugt der Generator eine verlangte Ausgabe nicht vollständig, etwa eine Typänderung, die er nicht erzeugt, ein Objekt, das er auslassen müsste, oder bei einer ungültigen Eingabe, meldet er `BLOCKED` mit `reason` und `diagnostics` und schreibt weder Skript noch Rücknahme-Skript; er lässt kein Objekt still aus. Bei `ERROR` schreibt er ebenfalls kein Skript. |
   | `GEN-07` | Transaktion | Ein Skript enthält weder `BEGIN` noch `COMMIT`; `planFullyRollbackable` ist genau dann `true`, wenn jede Anweisung des Skripts in einer Transaktion läuft. |
   | `GEN-08` | Umkehrbarkeit | Würde der Generator die Differenz vom Ziel- zum Ausgangsstand eines Skripts auch mit `allowDestructive` mit `BLOCKED` beantworten, nennt er beim Erzeugen dieses Skripts in `irreversible` je betroffener Spalte `reason`, `table` und `column`; sonst fehlt `irreversible`. |
   | `GEN-09` | Berichtsfelder | Der Bericht trägt jedes Pflichtfeld nach Nr. 3; `info` liefert `name` und `version`, gleich `generatorName` und `generatorVersion` des Berichts. Ein Generator, der sie nicht liefert, besteht den Vertrag nicht. |
   | `GEN-10` | `compare` nur lesend | Bietet der Generator `compare` an, liest er über die übergebene Verbindung nur Katalog und Metadaten, keine Zeile einer Tabelle, schreibt nichts, führt kein DDL aus und nutzt keine weitere Verbindung. |

5. **Vertragsprüfung:** Je Regel gibt es einen Fall nach dem Muster der Port-Contract-Fixtures (SPEC-078); die Fälle
   laufen in `make contract-test` (SPEC-081) gegen den Generator der Bestückung (SPEC-282 Nr. 2), gegen den
   Test-Generator (Nr. 6) und gegen jeden Generator einer anderen Bestückung, sobald er sie besteht. Der Bericht nennt
   je Fall `ruleId`, `generatorName`, `generatorVersion` und das Ergebnis; ein fehlender, doppelter oder nicht
   ausführbarer Fall blockiert (SPEC-155 Nr. 1). `GEN-10` entfällt für einen Generator ohne `compare`; der Bericht weist
   das mit `capabilities` aus.

   | Fall | Aufbau | Orakel |
   |---|---|---|
   | `GEN-01` | `initial` und `diff` (mit `withRollback`) je zweimal mit denselben Eingaben, in getrennten Containern | Skripte, Rücknahme-Skripte und Berichte byte-gleich |
   | `GEN-02` | `initial` und `diff` in einem Container ohne Netz und ohne Datenbank; Prozess-, Datei- und Socket-Inventar des Containers während des Laufs | Ergebnis `PASS`; keine Verbindung, keine Datei außerhalb der Ausgabepfade geschrieben (Muster: `SCIM-E2E-007`, SPEC-151) |
   | `GEN-03` | Differenz mit einer entfernten Spalte ohne und mit `allowDestructive`; `initial` einer Schemadatei mit drei Tabellen | Ohne Option `BLOCKED` ohne Skript; mit Option `PASS` und `destructiveCount` 1; `initial` mit `destructiveCount` 0 |
   | `GEN-04` | Werteliste einer Textspalte mit `ck_<spalte>`: Wert hinzugefügt, Wert entfernt, derselbe Wertevorrat in anderer Reihenfolge und Schreibweise; neue Tabelle mit einer solchen Spalte; entfernte Spalte; die Skripte gegen echtes PostgreSQL angewendet | Hinzugefügt und entfernt: genau `DROP CONSTRAINT` und `ADD CONSTRAINT` für `ck_<spalte>`, `destructiveCount` 0, danach trägt die Spalte genau diesen CHECK mit der neuen Wertemenge (Katalog), das Rücknahme-Skript stellt die alte her; gleicher Wertevorrat: `operationsTotal` 0; die neue Tabelle trägt den CHECK unter seinem Namen, nach der entfernten Spalte steht er nicht mehr |
   | `GEN-05` | Schemadatei mit einer Testtabelle `select`, einer Spalte `a_select` und einem Index mit einem Namen von 63 Byte; Skript gegen echtes PostgreSQL angewendet | Das Skript läuft ohne Fehler; die Namen im Katalog gleichen denen der Datei, keiner ist gekürzt, und das Skript nennt keinen Namensraum |
   | `GEN-06` | Differenz mit einer Änderung, die der Prüfling nicht erzeugt (bei der Referenzbestückung eine nach SPEC-282 Nr. 2 d), beim Test-Generator eingespielt), und eine ungültige Schemadatei | Je Fall `BLOCKED`, `reason` und `diagnostics`, bei der Änderung mit `table` und `column`; weder Skript noch Rücknahme-Skript |
   | `GEN-07` | `initial` und `diff` mit neuer Tabelle, neuem Index und geänderter Werteliste; ein Skript mit `planFullyRollbackable` `true` und eingespieltem Fehler in der letzten Anweisung, in einer Transaktion gegen echtes PostgreSQL ausgeführt (Fehlerinjektion, SPEC-087) | Kein `BEGIN`, kein `COMMIT`; der Fehler hinterlässt keinen Teilzustand (Katalog unverändert) |
   | `GEN-08` | Je Paar (A, B) einer festen Menge von Differenzen: `diff(A, B)` und `diff(B, A)` mit `allowDestructive`; bei der Referenzbestückung enthält die Menge eine vergrößerte und eine entfernte `max_length` (SPEC-282 Nr. 2 c)) | `irreversible` von `diff(A, B)` nennt genau die Spalten, für die `diff(B, A)` `BLOCKED` meldet |
   | `GEN-09` | `info` und Bericht nach `initial`, nach `diff` und nach einem `BLOCKED` | Jedes Pflichtfeld nach Nr. 3 vorhanden, `generatorName` und `generatorVersion` gleich `info` |
   | `GEN-10` | `compare` gegen eine Datenbank mit Objekten, über eine Rolle nach SPEC-257 Nr. 2 a); Anweisungsprotokoll der Testdatenbank (SPEC-086) | Ergebnis `equal` bzw. `differences`; das Protokoll zeigt nur lesende Abfragen an Katalog und Metadaten, keine an eine Tabelle der Schemadatei, kein DDL und keinen Schreibzugriff |

6. **Test-Generator:** `blf-testing` (SPEC-107) liefert einen Generator für den Vertrag, der für die Eingaben der Fälle
   hinterlegte Skripte und Berichte liefert, jeden Aufruf mit seinen Argumenten aufzeichnet und `BLOCKED` und `ERROR`
   einspielen kann. Er läuft wie jeder Generator in einem Container (Nr. 1), bietet `compare` nicht an, ist ein zweiter
   Generator im Sinn von `SCHEMA-E2E-032` (SPEC-258) und erfüllt dieselben Fälle wie jeder andere.
7. **Randformen:** Bei eigener Persistenz (SPEC-256 Nr. 8) sind die erzeugten Skripte und das Manifest ein
   Hilfsartefakt; wie sie ausgeführt werden, legt das Framework nicht fest. Den Wechsel des Generators bei einem
   Repository, das schon Skripte führt, legt das Framework nicht fest.

## 18. Historie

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
| 2026-11-22 | SPEC-222, SPEC-223, SPEC-123, SPEC-193, SPEC-192, SPEC-207, SPEC-202, SPEC-122, SPEC-187, SPEC-125, SPEC-119, SPEC-203, SPEC-120, SPEC-129, SEC-13, THR-003, ARC-056: Audit-Kette mit Prüfpunkten in der gemeinsamen Datenhaltung, Prüfoperation mit Befundliste, Restore als erfasstes Ereignis mit ausgewiesener Lücke, Schlüsselverantwortung beim Betreiber, Intervall-Obergrenze 24 h, Signaturausfall, Löschprotokoll nach Restore; SPEC-067, SPEC-055, SPEC-089, SPEC-121, SPEC-202, SPEC-065, SPEC-212, SPEC-117, SPEC-151, SPEC-152, SPEC-153, SPEC-154: Lieferumfang-Erklärung als Eingabe des Release-Nachweises, beidseitiger Abgleich, Betreiberanleitung als Prüfpunkt, Nachweis der Pflichtkonfiguration am Ziel; SPEC-137, SPEC-138, SPEC-139, SPEC-146, SPEC-142, SPEC-144, SPEC-148: Gegenstand je Ziel, Verwaltet und Erstübernahme, Rechtegrenze mit nicht verwalteten Zielobjekten, Endstatus von `MATCH_AMBIGUOUS`; SPEC-004, SPEC-119, SPEC-138, SPEC-209, SPEC-210, SPEC-213, SPEC-214, SPEC-219, SPEC-166, `PROV-E2E-005`, `CLOUD-E2E-004`: Zähler, Sichtbarkeitsfenster mit erneutem `apply`, Summenregel der Deadline; SPEC-220, SPEC-135, SPEC-095, `KC-E2E-007`, `KC-E2E-009`: Keycloak-Soll-Rollenliste, exakte Suche, Sollzustand bei 404, Löschen mit `allowDelete`; SPEC-043, SPEC-047, SEC-05, SPEC-042, SPEC-092, SEC-12, SPEC-041, SPEC-185, SEC-02, SPEC-126: Grenzen der Regel-Engine, Herkunft des `tenantScope`, Gültigkeit und Widerruf der Freigabeschlüssel, Existenzaussagen; SPEC-150, SPEC-109, SPEC-110, SPEC-121: Bezeichnung der Artefakte |
| 2026-11-22 | SPEC-224 bis SPEC-228, SPEC-229 bis SPEC-234, SPEC-123, SPEC-222, SPEC-120, SPEC-129, SPEC-202, SPEC-057, SPEC-113, SPEC-050, SPEC-053, SPEC-090, SPEC-110, SPEC-117, SPEC-122, SPEC-137, SPEC-155, SPEC-209, SPEC-220, SEC-20 bis SEC-22, THR-025 bis THR-027, LC-E2E-001 bis LC-E2E-010: Lebenszyklus der Identität mit den Zuständen `ACTIVE`, `DISABLED` und `DELETED`, den codierten Gründen `LEFT`, `TEMPORARY_ABSENCE` und `SECURITY_HOLD`, der Ableitung des Sollzustands je Zielkonto, den zeitgesteuerten Übergängen mit Löschfrist, dem Aufheben der Sicherheitssperre durch den Security Owner nach der Vier-Augen-Regel, dem Audit-Ereignis `LIFECYCLE_CHANGE` und dem Datenschutz des Grundes |
| 2026-11-22 | SPEC-235 bis SPEC-252, SPEC-001, SPEC-002, SPEC-028, SPEC-107, SPEC-119, SPEC-122, SPEC-123, SPEC-125, SPEC-139, SPEC-186, SPEC-202, SPEC-207, SPEC-222, SPEC-120, SPEC-129, SPEC-112, SPEC-113, SPEC-057, SPEC-053, SPEC-050, SPEC-082, SPEC-090, SPEC-117, SPEC-091, SEC-23 bis SEC-25, THR-028 bis THR-030, PSEUDO-E2E-001 bis PSEUDO-E2E-013: Pseudonymisierung konfigurierbarer Attribute (stabil per HMAC-SHA-256 und rückführbar per Tresor), Schlüssel und Tresor beim Host, Reihenfolge von Validierung und Pseudonymisierung, Grenzen für Regeln und Abfragen, Rückführung mit Vier-Augen-Regel und im Auftrag, Löschen, Vernichten, Migrations- und Schlüsselläufe; Abgleich mit DSGVO, BSI-Bausteinen und BSI TR-02102-1 (Version 2026-01): RSA mindestens 3000 Bit und `RS256` entfernt (SPEC-091), Hashverfahren der Audit-Kette und Verfahren je Prüfpunkt-Schlüssel festgelegt |
| 2026-11-22 | SPEC-253 bis SPEC-266, SPEC-001, SPEC-002, SPEC-008, SPEC-010, SPEC-019, SPEC-076, SPEC-082, SPEC-085, SPEC-101, SPEC-107, SPEC-120, SPEC-122, SPEC-129, SPEC-072, SPEC-235, SPEC-238, SPEC-241, SPEC-251, SPEC-112, SPEC-113, SPEC-057, SPEC-053, SEC-26, THR-031, A-11, TB-12, DF-19, SCHEMA-E2E-001 bis SCHEMA-E2E-012, `ARCH-NEG-12`: Code-first-Objektmodell mit Typmodulen, Annotationen, Typabbildung, Ableitung des Snapshots mit Digest, Kompatibilitätsklassen und Migrationsstrategie, Eindeutigkeit, lesender Introspection statt Schema-Publish; Persistenzschema aus den Typen mit Migrationswerkzeug (Image per Digest), Versionszeichen und Prüfung beim Start; Pseudonymisierung als Deklaration am Typ mit Vorschlag und Freigabe |
| 2026-11-22 | SPEC-091, SPEC-251, SPEC-117, SEC-27: `RS256` mit mindestens 3000 Bit Modulus als bewusste, dokumentierte Abweichung von BSI TR-02102-1 wieder in der Allowlist der Tokenprüfung; Negativfall `RS256` mit 2048 Bit |
| 2026-11-22 | SPEC-267, SPEC-268, SPEC-184, SPEC-128, SPEC-057, SPEC-250, SPEC-251, SEC-17, THR-022: TLS-Profil nach BSI TR-02102-2 (Versionen, Cipher-Suites, Gruppen, Signaturverfahren, Schlüssellängen, Erweiterungen) mit dem Abgleich als SPEC-251 Nr. 14 und Nr. 18 bis Nr. 28; `ES256` und `EdDSA` als „nicht geregelt“ mit Begründung geführt; Abgleich mit DSGVO (Art. 4 Nr. 5, Art. 5, Art. 17, Art. 25, Art. 32) und den Basis-Anforderungen von ORP.4, OPS.1.1.5 und CON.2 je Anforderung und Satz, Standard- und erhöhte Anforderungen als zweite Stufe; Zeitformat der Protokollierung |
| 2026-11-22 | SPEC-269 bis SPEC-277, SPEC-253 bis SPEC-258, SPEC-261, SPEC-264, SPEC-266, SPEC-267, SPEC-184, SPEC-251, SPEC-019, SPEC-072, SPEC-082, SPEC-088, SPEC-101, SPEC-107, SPEC-110, SPEC-112, SPEC-113, SPEC-115, SPEC-120, SPEC-122, SPEC-123, SPEC-129, SPEC-155, SPEC-196, SPEC-201, SPEC-202, SPEC-222, SPEC-057, SEC-17, SEC-26, SEC-28, THR-031, THR-032, DF-19, DF-20, TB-12, A-11, `ARCH-NEG-13`, SCHEMA-E2E-005, SCHEMA-E2E-012 bis SCHEMA-E2E-022: Schema-App als eigenständiges, privilegiertes Programm (Ablauf, Rolle, Berechtigung und Freigabe, Idempotenz), Veröffentlichung und Nachladen des Standes der Typen ohne Neustart mit Ereignis, Prüfung je Snapshot und Fehlerklasse, Betriebsregel mit Reihenfolge, Expand und Contract, Rücknahme und Umsetzung mit Helm-Hook, Werkzeug-Artefakte mit Pinning und Vertrauensgrenze, Typmodule als eigene Bibliotheken, Lesen per Reflection, Typartefakte der IAM-Module und Erweiterung freigegebener Framework-Typen durch den Host (`@ExtendsType`, Zusammenführung zu einem Snapshot und einer Tabelle); Einstellungen des Anwenders für die TLS-Anforderungen an Zertifikate (`TRANSPORT_TLS_RSA_MIN_BITS`, `TRANSPORT_TLS_CERT_PKCS1`) mit Audit-Ereignis `SECURITY_POLICY_RELAXED` und Bericht `tlsDeviations` |
| 2026-11-22 | SPEC-256, SPEC-257, SPEC-258, SPEC-269, SPEC-271, SPEC-272, SPEC-261, SPEC-264, SPEC-266, SPEC-274, SPEC-275, SPEC-278, SPEC-072, SPEC-115, SPEC-196, SPEC-120, SPEC-253, A-11, TB-12, DF-19, THR-031, SEC-26, SCHEMA-E2E-002, SCHEMA-E2E-003, SCHEMA-E2E-010, SCHEMA-E2E-012, SCHEMA-E2E-017, SCHEMA-E2E-023, SCHEMA-E2E-024, [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) und [LH-FA-35](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) (Verfeinerungen): Ablauf je Release in fünf Stufen (Ableiten, Skripte, Image, Lauf der Schema-App, Host); d-migrate erzeugt im Build aus der Schemadatei die DDL als Flyway-Skripte (Image per Digest), das Image der Schema-App enthält Flyway (Open Source Edition 13.13.0) und die Skripte, aber kein d-migrate; die Schema-App migriert selbst, mit Prüfungen vor der Änderung (SHA-256 der Skripte, Flyway `validate`, Verlauf gegen das Versionszeichen, Strukturprüfung); Manifest und Bericht der Schema-App ersetzen das Plan-Artefakt; Rücknahme als Vorwärtskorrektur (`rollbackTo`), das Rücknahme-Skript als Artefakt; Pins für Flyway, Treiber und Basis-Image |
| 2026-11-22 | SPEC-279, SPEC-280, SPEC-082, SPEC-076, SPEC-022, SPEC-035, SPEC-111, `ARCH-NEG-14` bis `ARCH-NEG-17`, `HEX-01` bis `HEX-06`: hexagonale Struktur als Festlegung mit Begriffen, Modulrollen, sechs Regeln und Nachweis je Regel als Abbildung von [LH-RB-02](lastenheft.md#lh-rb-02--hexagonale-architektur) (Nachweis [LH-QA-04](lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)); Rückverfolgbarkeit Lastenheft → Spezifikation als Tabelle aller Kennungen mit Abschnitten und Nachweis; Bezug-Sätze zu [LH-QA-02](lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), [LH-QA-07](lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-QA-09](lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur), [LH-QA-10](lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität), [LH-QA-11](lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz), [LH-QA-12](lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates), [LH-QA-15](lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene), [LH-QA-16](lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität), [LH-QA-17](lastenheft.md#lh-qa-17--sbom-vollständigkeit-und-rückverfolgbarkeit), [LH-QA-18](lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin), [LH-QA-19](lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung), [LH-QA-20](lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität), [LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), [LH-QA-22](lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen), [LH-QA-23](lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion), [LH-RB-01](lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle), [LH-RB-06](lastenheft.md#lh-rb-06--sbom-format-cyclonedx), [LH-RB-07](lastenheft.md#lh-rb-07--authentisierung-über-oidc) in den ausführenden Abschnitten |
| 2026-11-22 | SPEC-281 bis SPEC-283, SPEC-257, SPEC-258, SPEC-261, SPEC-266, SPEC-269, SPEC-271, SPEC-272, SPEC-274, SPEC-275, SPEC-278, SPEC-280, SPEC-072, SPEC-086, SPEC-107, SPEC-115, SPEC-120, SPEC-187, SPEC-196, SPEC-279, A-11, TB-12, DF-19, THR-031, SEC-26, `RUNNER-01` bis `RUNNER-07`, SCHEMA-E2E-025: Ausführung der Skripte über den austauschbaren Port `SchemaMigrationRunner` mit Vertragsprüfung für jeden Runner und einen Test-Runner; Werkzeugwahl, Pins, Vertrauensgrenze und Lizenzen in der Referenzbestückung der Schema-Werkzeugkette, die nur für die Referenzanwendung und die Betriebsadapter gilt; Berichtsfelder `runnerName`, `runnerVersion` und `runnerChecksum` statt der Felder mit Namen des Werkzeugs; Referenzanwendung als Nachweisanwendung ohne BOM-Eintrag und ohne Kompatibilitätszusage, mit Funktionsnachweis im E2E als vierter Spalte der Rückverfolgbarkeitstabelle und dem Berichtsfeld `functionCoverage` |
| 2026-11-22 | SPEC-280, SPEC-283, SPEC-284, SPEC-285, SPEC-038, SPEC-050, SPEC-053, SPEC-057, SPEC-064, SPEC-065, SPEC-085, SPEC-090, SPEC-096, SPEC-097, SPEC-098, SPEC-104, SPEC-105, SPEC-106, SPEC-113, SPEC-115, SPEC-116, SPEC-137, SPEC-155, SPEC-199, SPEC-203, SPEC-228, SPEC-234, SPEC-250, SPEC-251, SPEC-258, SPEC-269, [LH-FA-08.a](#lh-fa-08a--api-versionierung), SEC-05, SEC-13, SEC-29, SEC-30, E2E-011 bis E2E-016, PROV-E2E-006 bis PROV-E2E-011, LC-E2E-011, LC-E2E-012, SCHEMA-E2E-024, SCHEMA-E2E-026, SCHEMA-E2E-027, SC-08 bis SC-11, `LIB-E2E-001` bis `LIB-E2E-005`: Korrekturrunde der Rückverfolgbarkeit; fehlende Szenarien für Drift, Fremdbestand, Entzug, nicht verwaltete Zielobjekte und nicht zugelassene Operationen aller Ziele, Lese-Seite der Policy mit Rollenmatrix, Grenzwerte der Engine und zyklische Eingaben, Uhrzeittoleranz und Schlüsselrotation, Löschumfang, Relationen, Prozessdefinition, deklarative Kundenlogik, Telemetrie-Export, Vertragsversion mit Kompatibilitätsregel, Argumente und Konfiguration des Lebenszyklus, Plan der Schema-App mit Bericht `SchemaMigrationPlan`, Grenzfälle der Supply-Chain; Zielwerte der API-Leistung als Konstanten; Laufzeitmatrix je JDK- und Kotlin-Achse; Prüfinhalte von `make publication-check`, `make dependency-check`, `make library-first-e2e`, `make release-evidence-check` und `make oidc-security-check`; Inspektionen der Vollständigkeit des kryptographischen Abgleichs und der Bestätigung der Einordnung durch den Datenschutzbeauftragten; Funktionsnachweis der Referenzanwendung mit Ausnahme der Library-First-Funktionen nach [LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) |
| 2026-11-22 | SPEC-286: Gate `make line-length-check` für Zeilen über 120 Zeichen in `spec/*.md`, `docs/plan/adr/*.md` und `docs/user/*.md` mit Zählregel, fünf festen Ausnahmen, Selbstprobe und Exit-Codes |
| 2026-11-22 | [LH-FA-01.a](#lh-fa-01a--typregistrierung-und-snapshot-ableitung), [LH-FA-07.a](#lh-fa-07a--schema-migration), [LH-FA-09.a](#lh-fa-09a--framework-als-embedded-library), [LH-FA-10.a](#lh-fa-10a--transaktionaler-monolith), [LH-FA-15.a](#lh-fa-15a--security-enforcement), [LH-FA-34.a](#lh-fa-34a--persistenzschema-aus-den-typen), [LH-FA-35.a](#lh-fa-35a--schema-ohne-neustart-der-anwendung-veröffentlichen), SPEC-001, SPEC-002, SPEC-042, SPEC-043, SPEC-085, SPEC-086, SPEC-088, SPEC-090, SPEC-095, SPEC-097 bis SPEC-099, SPEC-101, SPEC-102, SPEC-105, SPEC-107, SPEC-110, SPEC-112, SPEC-113, SPEC-117, SPEC-118, SPEC-120, SPEC-123, SPEC-125, SPEC-129, SPEC-132, SPEC-141, SPEC-148, SPEC-150, SPEC-155, SPEC-168, SPEC-173, SPEC-186, SPEC-187, SPEC-192, SPEC-201 bis SPEC-203, SPEC-207, SPEC-222, SPEC-224, SPEC-226, SPEC-234 bis SPEC-242, SPEC-245, SPEC-246, SPEC-250, SPEC-251, SPEC-253, SPEC-255 bis SPEC-258, SPEC-266 bis SPEC-272, SPEC-278 bis SPEC-283, [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration), [LH-FA-10](lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) und [LH-FA-35](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) (Verfeinerungen): Begriff „Host“ ersetzt; die Spezifikation legt fest, was das Framework tut, nicht was die einbettende Anwendung tut; Pflichten der Anwendung entfallen oder sind Ports des Frameworks (Transaktion, Secret-Verwaltung, Schlüssel der Pseudonymisierung, Uhr, Löschprotokoll); den Stand der Typen veröffentlicht nur die Schema-App, beim Start prüft das Framework nur auf Digest-Gleichheit mit dem aktiven Snapshot und verweigert sonst den Start (`SCHEMA_VERSION_MISMATCH`), `SCHEMA_INCOMPATIBLE` und `SCHEMA_CHANGE_NOT_APPROVED` sind Befunde des Laufs der Schema-App; wie eine eigene Persistenz ihr Schema migriert, legt das Framework nicht fest; Start ohne Transaktionsadapter fail-closed mit `TRANSACTION_ADAPTER_NOT_CONFIGURED` und neuem Szenario im Framework-E2E-Katalog |
| 2026-11-22 | SPEC-224, SPEC-225, SPEC-119, SPEC-120, SPEC-227, SPEC-234, SEC-20, SEC-21, SPEC-253, SPEC-186, SPEC-057, SPEC-235 bis SPEC-238, SPEC-241, SPEC-242, SPEC-287, SPEC-288, SPEC-129, SPEC-123, SPEC-222, SPEC-267, SPEC-276, SPEC-277, SEC-17, SPEC-148, SPEC-067, SPEC-250, SPEC-251, SPEC-168, SPEC-170, SPEC-117, SPEC-221, SPEC-062, SPEC-068, SPEC-280, SPEC-283, SPEC-136, SPEC-256, SPEC-257, SPEC-258: Aufträge eines Paars ohne Wirkung nach einem jüngeren (überholt), anlegende Aufträge bei der Rückkehr aus `DELETED`, Prüfreihenfolge mit dem Befehl zuerst, `since` nur bei Zustand oder Grund, Wechsel in die Sicherheitssperre und überholter Auftrag als LC-E2E-013 und LC-E2E-014; Attribute von `role` und `account`; Regelsprache liest entlang deklarierter Relationen mit fester Pfadlänge; Gleichheitsauswahl `GET /v1/objects` mit `OBJECT_QUERY_MAX_LIMIT`; ein Code `SCHEMA_INCOMPATIBLE` für unzulässige Wechsel der Pseudonymisierung, Wechsel von rückführbar auf stabil als PSEUDO-E2E-014, Index auf jedem pseudonymisierten Attribut; TLS-Profil für jede TLS-Verbindung mit Socket-Fabrik, Rückrufprüfung, Extended Key Usage und Platzhalterregel nach TR-02103, Bericht und Audit für jede Abweichung mit Begründung, Gegenstellen mit RSA-2048-Endzertifikaten; `OPERATION_UNKNOWN`; Abgleich gegen die amtliche Fassung der DSGVO, TR-02103 und TR-03116-4, Zeilen 13, 15 und 25 bis 28 festgestellt, `nicht Gegenstand` statt Stufen; cosign 3.1.4 mit ECDSA P-256; Keycloak je `major.minor`-Linie und Schlüsselumschaltung der Harness; i2scim 0.10.7 per Digest gehärtet, Prüfpunkt (c) als erwartetes `FAIL`; Lizenz MIT in POM, SBOM und `LICENSE`; Matrix je LH-FA-Kennung mit Begründungsklasse |
| 2026-11-22 | SPEC-008, SPEC-025, SPEC-062, SPEC-064, SPEC-065, SPEC-070, SPEC-082, SPEC-085, SPEC-113, SPEC-120, SPEC-123, SPEC-125, SPEC-196, SPEC-201, SPEC-202, SPEC-222, SPEC-241, SPEC-251, SPEC-254 bis SPEC-258, SPEC-262, SPEC-264, SPEC-266, SPEC-269 bis SPEC-272, SPEC-278 bis SPEC-283, SPEC-286, SPEC-289, SPEC-290, SEC-28, E2E-018, E2E-019, [LH-FA-03](lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration), [LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik), [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), [LH-FA-35](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen), [LH-QA-35](lastenheft.md#lh-qa-35--reproduzierbare-veröffentlichung-ohne-neustart), [LH-RB-13](lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith) und [LH-RB-15](lastenheft.md#lh-rb-15--lizenz-mit): Freigabe eines Laufs der Schema-App als Kommando `approve` mit Datensatz, Bindung an Manifest und Stand der Typen, Gültigkeit `SCHEMA_APPROVAL_TTL` und einmaliger Verwendung, Audit `SCHEMA_APPROVAL`; Ablauf der Schema-App mit den Prüfungen ohne Datenbank zuerst, der Berechtigung vor der Klassifikation, Strukturprüfung nach der Migration gegen die Schemadatei der Phase und „Datenbank unverändert“ mit dem Audit der Ablehnung als einziger Zeile; Rolle der Schema-App als Eigentümerin der Tabellen, Zählung ohne Werte; Rücknahme nur mit `SCHEMA_ALLOW_ROLLBACK`, Nachladen eines Rücknahme-Stands, Reihenfolge der Rücknahme beim Betreiber, Umsetzung mit Helm entfernt; Pinning der transitiven Abhängigkeiten von Runner und Treiber; Anfangsstand mit `schema generate`, Namen der Skripte als eigene Festlegung, Rücknahme-Skript in eigenem Aufruf, Abbildung aller Exit-Codes von d-migrate; Belege zu d-migrate 1.12.0 (Namenslängen, Kopf, Namensräume, `E124`, `E008`, Transaktionen, Signatur, `ojdbc11`), `ENUM` als Text ohne CHECK, Geltungsbereich der Lizenzpolicy; Flyway-Aussagen der Referenzbestückung über die Vertragsfälle belegt, Lückenprüfung im Adapter; Veröffentlichung über Cloudsmith mit Prüfinhalt von `make publication-check`, Consumer-Smoke über die Repository-Adresse und Abgleichszeilen 16 und 30; Hauptrolle und Paketrolle der Module, Randform der Nutzung von Adaptern durch Schema-App und Komposition; Port `DeletionLogArchive`; Simulation über `evaluate`; Zeilenregel nach CommonMark |
| 2026-11-22 | SPEC-235, SPEC-236, SPEC-237, SPEC-238, SPEC-240, SPEC-241, SPEC-242, SPEC-253, SPEC-254, SPEC-256, SPEC-257, SPEC-258, SPEC-263, SPEC-120, SPEC-280, PSEUDO-E2E-005, PSEUDO-E2E-015, SCHEMA-E2E-006, SCHEMA-E2E-011, [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute): Gleichheitsformen eines stabilen Attributs unter allen lesbaren Schlüsseln, bei jeder Mutation mit Klartext und in den Läufen mit Klartext gespeichert; Gleichheitsauswahl, Vergleich in Regeln und Eindeutigkeit über sie, auch über einen Schlüsselwechsel und bei gleichzeitigen Anlagen; Formtabelle `pfm_` je Attribut mit eindeutigem Index auf der Form; Bestandsobjekte ohne neue Mutation bleiben unter ihrem Schlüssel auffindbar; Lauf `PURGE_KEY_FORMS` nach der Vernichtung eines Schlüssels |
| 2026-11-23 | [LH-FA-03.a](#lh-fa-03a--recalculation), [LH-FA-07.a](#lh-fa-07a--schema-migration), [LH-FA-34.a](#lh-fa-34a--persistenzschema-aus-den-typen), [LH-FA-35.a](#lh-fa-35a--schema-ohne-neustart-der-anwendung-veröffentlichen), SPEC-002, SPEC-004, SPEC-025, SPEC-026, SPEC-027, SPEC-052, SPEC-057, SPEC-062, SPEC-064, SPEC-065, SPEC-067, SPEC-085, SPEC-095, SPEC-105, SPEC-113, SPEC-117, SPEC-119, SPEC-120, SPEC-123, SPEC-129, SPEC-141, SPEC-142, SPEC-148, SPEC-151, SPEC-155, SPEC-156, SPEC-184, SPEC-187, SPEC-202, SPEC-221, SPEC-225, SPEC-234 bis SPEC-236, SPEC-238, SPEC-239, SPEC-241, SPEC-242, SPEC-250, SPEC-251, SPEC-253 bis SPEC-258, SPEC-262, SPEC-266, SPEC-267, SPEC-269 bis SPEC-273, SPEC-276, SPEC-277, SPEC-278 bis SPEC-283, SPEC-286, SPEC-287, SPEC-289, neu SPEC-291 bis SPEC-294, SEC-17, SEC-21, SEC-23, SEC-26, SEC-28, SEC-29, THR-022, THR-030, THR-031, THR-032, E2E-002, LIB-E2E-003, LC-E2E-009, LC-E2E-014, PSEUDO-E2E-004, PSEUDO-E2E-014, PSEUDO-E2E-015, neu PSEUDO-E2E-016, SCIM-E2E-009, SCHEMA-E2E-002, SCHEMA-E2E-008, SCHEMA-E2E-013, SCHEMA-E2E-017, SCHEMA-E2E-018, SCHEMA-E2E-024, neu SCHEMA-E2E-028 und SCHEMA-E2E-029: Neuberechnung über Pfade und Relationsänderungen mit Ursache und `RelationChanged.v1`; überholte Aufträge ohne weiteren schreibenden Aufruf; Rückrufprüfung als begründete Abweichung `TRANSPORT_TLS_REVOCATION_CHECK`, Test-PKI, Startabbruch mit `TRANSPORT_NOT_SECURED` bei gescheiterter Rückrufprüfung zur Datenhaltung und Abschnitte der Betreiberanleitung zu Rückrufprüfung und OIDC-Issuer mit RSA 2048 in `make operator-guide-check`; Port `SecretProvider`; widerrufene und kompromittierte `MAC`-Schlüssel bleiben für Gleichheit und Eindeutigkeit lesbar; Begründung im Audit der TLS-Abweichung; TLS-Abweichungen auch je Verbindung ohne Zielsystem (`transport.tls.connections.<Name>`, Rangfolge Verbindung vor Zielsystem vor global, Geltungsbereich in `policyChange.scope` und `tlsDeviations`); Gleichheitsauswahl nur für pseudonymisierte und indizierte Attribute mit Berechtigungsmatrix (`QUERY_ATTRIBUTE_NOT_INDEXED`); Migrationsauftrag des Wechsels als Empfänger des Klartexts; Pseudonym-Scanner; Zieldatenbank eines beliebigen Fachsystems; `MIGRATION_INCOMPATIBLE` entfernt; `ENUM` als Werteliste in der Spalte (`type: enum` mit CHECK, Länge von `typeId` und `attributeId` höchstens 50 Byte) mit Katalog- und Vergleichsform der Stände, Strukturprüfung des CHECK aus dem Katalog, Vereinigung der Werte in `expand` und Schritt `REPLACE_VALUE`; `schema migrate` ohne `--deterministic` mit `--report-format yaml`; früherer Stand an den Snapshot-Versionen erkannt (`snapshotStands`, `rollbackTo` mit `snapshotVersions`), Grund `ROLLBACK` im `SnapshotLifecycle` für das Nachladen; Wiederholung nach teilweise angewendetem Lauf; Freigabe mit Art und Phase; d-migrate im Betreiberschritt `make schema-verify` mit lesender Rolle (`REFERENCES`) und Restrisiko; keine Rechtezusage an die Anwendung; Flyway nur in der Referenzanwendung; SCIM-Testinstanz scim2-server 0.8.7 mit eigenem Prüfsatz der Harness für Filter und Paginierung; Lizenztext in jedem veröffentlichten Artefakt, einziges Veröffentlichungsziel und Consumer-Smoke nach der Veröffentlichung im Release-Nachweis; Gate `make pin-sync-check`; betroffene Anforderungen: [LH-FA-01](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), [LH-FA-03](lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung), [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration), [LH-FA-15](lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), [LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung), [LH-FA-31](lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-optionales-provisionierungsziel), [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität), [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), [LH-FA-35](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen), [LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), [LH-QA-27](lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e), [LH-QA-33](lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e), [LH-QA-34](lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration), [LH-RB-13](lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith), [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben), [LH-RB-15](lastenheft.md#lh-rb-15--lizenz-mit) |
| 2026-11-23 | SPEC-266, SPEC-286, SPEC-294, [LH-FA-03.a](#lh-fa-03a--recalculation), [LH-FA-07.a](#lh-fa-07a--schema-migration), SPEC-002, SPEC-025, SPEC-057, SPEC-065, SPEC-067, SPEC-095, SPEC-113, SPEC-119, SPEC-120, SPEC-123, SPEC-125, SPEC-129, SPEC-221, SPEC-222, SPEC-225, SPEC-235, SPEC-238, SPEC-239, SPEC-241, SPEC-242, SPEC-267, SPEC-282, SPEC-292, SPEC-293, SEC-17, SEC-29, THR-031, THR-032, E2E-002, PSEUDO-E2E-009, PSEUDO-E2E-014, SPEC-112, SPEC-253 bis SPEC-258, SPEC-261, SPEC-262, SPEC-269, SPEC-271, SPEC-272, SPEC-278, SPEC-289, SCHEMA-E2E-002, SCHEMA-E2E-008, SCHEMA-E2E-012, SCHEMA-E2E-017 bis SCHEMA-E2E-019, SCHEMA-E2E-024, SCHEMA-E2E-028, SCHEMA-E2E-029: `make schema-check` prüft die Dateien und Vergleichsformen der Stände und jeden SHA-256 des Manifests gegen seine Datei; Grenzen des Gates `make line-length-check` (eingerückter Code-Block, Tabulator nach Zitat- oder Listenmarker) und Umfang seiner Selbstprobe; `make pin-sync-check` mit dem Befund `pinsync-ambiguous` und Exit 2 bei einem Eingabefehler; TLS-Abweichungen im Lauf der Schema-App mit Prüfung, Audit-Ereignis `SECURITY_POLICY_RELAXED` und `tlsDeviations` im Bericht; kein globales `OFF` der Rückrufprüfung; derselbe Parameter in Konfiguration und Richtlinienobjekt nur mit gleichem Wert und gleicher Begründung; `TRANSPORT_NOT_SECURED` als Bootstrap-Fehler der Datenhaltung; der Lauf `REKEY_VAULT` als Empfänger des Klartexts; Audit-Ereignis `REIDENTIFICATION` der Läufe auch beim Übergang nach `QUARANTINED`; Prüfpunkte (a) und (d) des SCIM-Konformitätslaufs im Prüfsatz der Harness, Pin der Testinstanz ohne Tag-Commit; vollständige Prüfreihenfolge der Gleichheitsauswahl an einer Stelle, eine Signatur von `findByAttribute`; überholter Auftrag in `RECONCILING` aus jedem Grund; Neuberechnung der Distributed Runtime mit dem Stand der Relationen bei der Verarbeitung; `ordinal` zählt Veröffentlichungen; Rücknahme gegen Bestand; Restrisiko der Rechte der Rolle der Anwendung; Form von `operatorGuide`; Test-Repository der Veröffentlichungsprüfung kein Veröffentlichungsziel; Kennungen der Relationen; d-migrate 1.12.1; `ENUM` als Textspalte mit benanntem CHECK `ck_a_<attributeId>` in `constraints` der Schemadatei, Werte sortiert, Namen der Konstanten `[A-Za-z][A-Za-z0-9_]*`, Grenze von 50 Byte entfällt; Katalogform entfällt, die Datei eines Stands ist seine Schemadatei, liegt im Image und wird über `persistenceSchemaDigest` geprüft, `stateSha256` entfällt; Strukturprüfung der CHECKs als Wertemenge; maßgebliches Skript einer Phase, Phase ohne eigenes Skript, `contract` gegen den Stand nach `expand`, Release ohne Skript; `rollbackTo` nur im Manifest der Rücknahme, mit `n` auch ohne Skript; Rücknahme nur ohne weiteres ausstehendes Skript, Versionszeichen und Snapshots erst nach erfolgreichem Skript; Wiedereinführung eines zurückgenommenen Stands ist eine Rücknahme; `tlsDeviations` in Plan und Bericht der Schema-App, Bericht von `approve` mit `approvalId`, Audit der TLS-Abweichung in einem abgewiesenen Lauf; Rechte über `PUBLIC` der lesenden Rolle; Reihenfolge der Rücknahme legt das Framework nicht fest; betroffene Anforderungen: [LH-FA-01](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung), [LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration), [LH-FA-15](lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), [LH-FA-35](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen), [LH-QA-27](lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e), [LH-QA-33](lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e), [LH-QA-34](lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration), [LH-QA-35](lastenheft.md#lh-qa-35--reproduzierbare-veröffentlichung-ohne-neustart), [LH-RB-13](lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith) |
| 2026-11-23 | SPEC-095, SPEC-119, SPEC-120, SPEC-129, SPEC-221, SPEC-238, SPEC-239, SPEC-267, SPEC-288, SEC-17, SEC-29, PSEUDO-E2E-009, PSEUDO-E2E-014, [LH-FA-07.a](#lh-fa-07a--schema-migration), SPEC-255 bis SPEC-258, SPEC-269, SPEC-278, SPEC-281, SCHEMA-E2E-010, SCHEMA-E2E-019, SCHEMA-E2E-024, SCHEMA-E2E-029, neu SCHEMA-E2E-030: TLS-Abweichung im Lauf der Schema-App auf einer Datenbank ohne Audit-Tabelle (Ereignis in der Transaktion des ersten Skripts, sonst Abbruch mit Exit 2 und `TRANSPORT_DEVIATION_NOT_AUDITABLE`), Prüfung des unbekannten Namens einer Verbindung auch in der Schema-App, Audit der TLS-Abweichung bei `plan`, abgewiesenem Lauf und leerer Datenbank in `SEC-17`; Audit der Rückführungen eines Migrationsauftrags je Lauf des Auftrags; Fixture-Größen der Orakel mit Anzahlen; Gleichheitsauswahl über ein Attribut, das nicht bei jedem lesbaren Objekt lesbar ist, mit `ACCESS_DENIED`, Platz der Parameterprüfung in der Prüfreihenfolge; Wiederaufnahme aus der Quarantäne als Weg nach `RECONCILING`; gescheitertes `resolve` je Auftrag temporär; nicht belegtes Orakel des Fremdwerkzeugs als nicht belegt; Berechtigungen der Läufe `TOKENIZED_TO_STABLE` und `REKEY_VAULT`; Anwendbarkeit einer Migrationsstrategie nur bei gleicher Version im Ausgangsstand (letzter abweichender Eintrag von `snapshotStands`, beim Start `fromSnapshotVersions` des Versionszeichens); Rücknahme ohne Migrationsstrategie mit byte-gleichen Dateien beider Phasen, höchstens einem Skript in `expand` und ohne `SchemaMigrationRun`; Rücknahme zwischen `expand` und `contract` erst nach `contract` (Grenze); Bestand einer Rücknahme vor jeder Änderung gezählt gegen Bedingungen, die die Datenbank nicht erzwingt, verengte Länge eines pseudonymisierten Attributs stets abgewiesen; `plan` schreibt nur das Audit einer TLS-Abweichung, Ablauf, Ablehnung und Port `SchemaMigrationRunner` (`firstScriptWrite`) für die Datenbank ohne Audit-Tabelle; Nummern nur für Skripte; Strukturprüfung nur mit `contype = 'c'`; Vergleichsform der Stände als Release-Artefakt; betroffene Anforderungen: [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung), [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration), [LH-FA-15](lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), [LH-FA-35](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen), [LH-QA-07](lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-QA-27](lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e), [LH-QA-33](lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e), [LH-QA-34](lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration) |
| 2026-11-24 | SPEC-120, SPEC-254, SPEC-255, SPEC-256, SPEC-257, SPEC-258, SPEC-261, SPEC-263, SPEC-266, SPEC-269, SPEC-278, SPEC-280, SPEC-282, SCHEMA-E2E-002, SCHEMA-E2E-011, neu SCHEMA-E2E-031: d-migrate 1.12.2 (Image, Quelltext im Tag `v1.12.2`, unsignierte SLSA-Provenienz im Index des Images ohne Signatur); die Vergleichsform der Stände entfällt (kein `states/S<n>__<d>.verify.yaml`, kein `verifySha256`, keine Prüfung in `make schema-check`, kein Release-Artefakt), `make schema-verify` vergleicht die Datei des aktiven Stands, der Leser liest CHECKs aus `pg_constraint`, Grenze: der CHECK eines `ENUM` gilt `schema compare` stets als geändert; jede Änderung von `@Decimal` ist inkompatibel, ein neues `@Size(max)` ist eine kleinere Länge, Grenze der Typänderung einer Spalte ohne Overlay; eine Rücknahme, die eine Textlänge verengt oder `@Decimal` ändert, entsteht nicht, `max_length` ist kein Bestand mehr, den die Datenbank bei einer Rücknahme prüft; ein Skript, das eine `max_length` vergrößert oder entfernt, ist nicht umkehrbar und trägt `irreversible` in Manifest, Plan und Bericht, die Rücknahme dahinter endet in Stufe 2 mit `SCHEMA_INCOMPATIBLE` und demselben Grund; die Spalte eines pseudonymisierten Attributs ist `text` ohne `max_length`, `PSEUDONYM_COLUMN_MAX_LENGTH` gilt nur für `form` der Formtabelle; betroffene Anforderungen: [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration), [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), [LH-QA-34](lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration) |
| 2026-11-24 | [LH-FA-34.a](#lh-fa-34a--persistenzschema-aus-den-typen), [LH-FA-35.a](#lh-fa-35a--schema-ohne-neustart-der-anwendung-veröffentlichen), SPEC-107, SPEC-113, SPEC-120, SPEC-129, SPEC-187, SPEC-254 bis SPEC-258, SPEC-260, SPEC-262, SPEC-264, SPEC-266, SPEC-269, SPEC-272, SPEC-278, SPEC-280, SPEC-282, SPEC-283, THR-031, SCHEMA-E2E-002, SCHEMA-E2E-011, SCHEMA-E2E-031, neu SPEC-295, neu SCHEMA-E2E-032: Skriptgenerator hinter einem Vertrag des Frameworks mit den Operationen Anfangsstand und Differenz, optionaler Fähigkeit `compare`, festen Berichtsfeldern, Ergebnis `PASS`, `BLOCKED` oder `ERROR`, geschlossener Regelmenge mit zehn Regeln, Vertragsfällen in `make contract-test` und Test-Generator in `blf-testing`; Werkzeug, Kommandos, Optionen, Exit-Codes, Herkunft der Berichtsfelder, Grenzen, Lizenz und Belege stehen nur in der Referenzbestückung, die nur für die Referenzanwendung gilt; die Schemadatei bleibt im neutralen Schemaformat Version `1.0` mit dessen Quelle; eine Erweiterung von `@Decimal` ohne kleinere `scale` und ohne weniger Stellen vor dem Komma ist kompatibel; `irreversible` meldet der Generator, `TEXT_LENGTH_WIDENED` ist ein Grund der Referenzbestückung; meldet der Generator `BLOCKED`, endet Stufe 2 mit `FAIL` und dem neuen Code `SCHEMA_GENERATION_BLOCKED`, auch für die Rücknahme hinter einem nicht umkehrbaren Skript; Manifest und Bericht nennen den Namen des Generators; `make schema-verify` ist ein optionaler Betreiberschritt, Rolle und Grenze der Referenzbestückung stehen dort; betroffene Anforderungen: [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration), [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), [LH-FA-35](lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen), [LH-QA-34](lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration) |
| 2026-11-24 | SPEC-254, SPEC-256, SPEC-257, SPEC-261, SPEC-278, SPEC-282, SCHEMA-E2E-031: d-migrate 1.13.0 (Image, Quelltext im Tag `v1.13.0`, gleiche Aussage zu Signatur und Provenienz); die Erweiterung von `@Decimal` (`scale` nicht kleiner, Stellen vor dem Komma nicht weniger) erzeugt die Referenzbestückung ohne Overlay, jede Verengung bleibt blockiert; ein Skript, das `precision` oder `scale` eines `decimal` erweitert, ist nicht umkehrbar und trägt `irreversible` mit dem Grund `DECIMAL_WIDENED`, die Rücknahme dahinter endet in Stufe 2 mit `SCHEMA_GENERATION_BLOCKED`; `schema compare` wertet den CHECK einer Werteliste mit gleichem Wertevorrat als gleich, die Grenze beim CHECK eines `ENUM` entfällt, und `make schema-verify` endet bei passender Struktur mit `PASS`, auch mit einer `ENUM`-Spalte; eine geänderte Werteliste einer Inline-`enum` blockiert Datei gegen Datei mit `POSTGRES_ENUM_CHECK_NAME_UNKNOWN`; das Orakel von SCHEMA-E2E-031 prüft Erweiterung, Rücknahme und Verengung von `@Decimal` mit den Werten der Fixture und die nicht umkehrbare Erweiterung einer Textlänge; betroffene Anforderungen: [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-migration), [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), [LH-QA-34](lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration) |

# Spezifikation — Deploymentunabhängiges Business Logic Framework und IAM/IGA

**Bezug zum Lastenheft:** Diese Spezifikation präzisiert die in `spec/lastenheft.md` formulierten Anforderungen
(`LH-*`-IDs). Bei Konflikt gewinnt das Lastenheft — präzisieren ja, erweitern nie.


---

## 1. Algorithmen und Datenflüsse

### LH-FA-01.a — Typregistrierung und Snapshot-Ableitung
1. Typmodule der Anwendung und der IAM-Module beim Start aus dem Classpath laden (SPEC-253 Nr. 1, Nr. 4 und Nr. 7).
2. Typdeklarationen, Typerweiterungen (SPEC-253 Nr. 8), Referenzen, Ergänzungen und geschlossene Mengen prüfen; Fehler:
   `TYPE_REGISTRATION_INVALID` mit Feldpfad.
3. Je Typ den Snapshot deterministisch ableiten und seine Versionskennung bilden (SPEC-255 Nr. 1 und Nr. 2).
4. Die Snapshots als unveränderlichen Satz der Typregistratur bereitstellen (SPEC-255 Nr. 4); sie gelten mit dem Start
   der Anwendung, und das Framework veröffentlicht nichts und lädt nichts nach. Der Vergleich zweier Snapshots
   (SPEC-255 Nr. 3) ist eine eigene Funktion und kein Schritt des Starts.

Zyklenprüfung, erlaubte Ausdrucksfunktionen und Veröffentlichung betreffen das Regelpaket (SPEC-027, SPEC-041), nicht
den Typ. Instanz anlegen: gegen den gepinnten Snapshot validieren (Pflichtattribute, Wertebereiche einschließlich
Grenzwerten, Kardinalitäten, Eindeutigkeit); bei Verstoß `SCHEMA_VALIDATION_FAILED` bzw. `UNIQUENESS_VIOLATED` mit
Attributpfad und ohne Instanz. Ein erweiterter Framework-Typ ergibt einen Snapshot (SPEC-253 Nr. 9). Der Typbestand
ist einer je Installation und gilt für alle Mandanten; die Eindeutigkeit gilt je Mandant (SPEC-300 Nr. 7).

### LH-FA-02.a — Objektänderung
Command mit erwarteter Version empfangen; **zuerst** den Mandantenkontext (SPEC-300 Nr. 3) und die Berechtigung
prüfen (Policy, SPEC-126), **danach** die erwartete Version, dann Schema-Snapshot und synchrone Invarianten; Objekt und
Outbox-Eintrag atomar speichern; neue
Version zurückgeben. Ein nicht berechtigter Principal erhält `ACCESS_DENIED`, nie `OBJECT_VERSION_CONFLICT`: Der
Konflikt würde sonst Zustand eines Objekts offenlegen, das er nicht lesen darf. Bei Versionskonflikt eines berechtigten
Principals `OBJECT_VERSION_CONFLICT`. Eine Kennung eines anderen Mandanten verhält sich wie eine nicht vorhandene
(SPEC-300 Nr. 6).

Relationen: Eine Relationsänderung wird gegen die veröffentlichte Kardinalität und die Existenz des Ziels geprüft und
vollständig oder gar nicht gespeichert (`RELATION_INVALID`, SPEC-125). Löschen: Die Prüfungen laufen in dieser
Reihenfolge: Berechtigung, erwartete Version (`OBJECT_VERSION_CONFLICT`), eingehende Referenzen. Besteht mindestens eine
eingehende Referenz, wird die Löschung mit `OBJECT_REFERENCED` abgelehnt; sonst werden Löschung, Audit-Ereignis und
Outbox-Eintrag atomar gespeichert (SPEC-125). Die Verweise auf die Vorgesetzte und auf die Verantwortliche zählen dabei
nicht und werden mit entfernt (SPEC-337 Nr. 7).

### LH-FA-03.a — Recalculation
Änderungen erzeugen deduplizierbare Aufgaben `(objectId, ruleVersion, causeId, causeVersion)` (ohne Messaging-Adapter im
selben Commit wie die Mutation; mit Messaging-Adapter aus den Ereignissen `ObjectChanged.v2` und `RelationChanged.v2`;
SPEC-026); Worker
wertet den azyklischen Graph aus; Ergebnisse werden als versionierte Commands zurückgeschrieben. Wiederholung ist
idempotent. Aufgaben, Ursachen und Lesepfade gehören zu genau einem Mandanten (SPEC-300 Nr. 4). Eine Regel liest entlang
deklarierter Relationen auch Attribute verbundener Objekte (SPEC-186 Nr. 3);
deshalb erzeugen auch die Änderung eines verbundenen Objekts und das Anlegen oder Löschen einer Relation (SPEC-125) je
eine Aufgabe für jedes Objekt, dessen Regeln über einen Pfad das geänderte Objekt bzw. die geänderte Relation lesen,
über jede Zahl von Relationsschritten bis zur Länge des Pfads (höchstens `maxDepth`, SPEC-043):
1. **Ursache:** `causeId` ist die Kennung des geänderten Objekts bzw. der geänderten Relation, `causeVersion` deren
   `version` nach der Änderung (beim Löschen die Version der Löschung). Ändern sich die ruhenden Relationen (SPEC-340
   Nr. 5 c)), ist `causeId` die `entryId` des Ruheeintrags und `causeVersion` sein Zähler; die Aufgaben entstehen auf
   beiden Wegen nach Nr. 3 im Commit der Änderung, ohne Ereignis. Zwei Ursachen sind nur gleich, wenn Kennung und
   Version gleich sind; gleiche Versionsnummern verschiedener Objekte werden nicht dedupliziert, eine erneut zugestellte
   Ursache schon.
2. **Betroffene Objekte:** Der `dependencyGraph` des Regelpakets (SPEC-027) nennt je Regel die Pfade, über die sie
   liest. Ist Y geändert, folgt das Framework jedem Pfad, dessen Ende ein Objekt vom Typ von Y liest, von Y aus
   rückwärts über die Relationen des Pfads; jedes so erreichte Anfangsobjekt X erhält eine Aufgabe. Ist eine Relation
   vom Typ t zwischen A und B angelegt oder gelöscht, folgt es jedem Pfad mit einem Schritt über t von A aus rückwärts
   über die Schritte vor t; beim Löschen gilt der Stand vor der Löschung.
3. **Beide Wege:** Ohne Messaging-Adapter bestimmt das Framework die Objekte im Commit der Änderung, mit
   Messaging-Adapter der Calculation-Consumer bei der Verarbeitung des Ereignisses: den Schritt über eine gelöschte
   Relation aus dem Ereignis
   (`sourceId`, `targetId`, SPEC-291), die übrigen Schritte des Pfads aus dem Stand der Relationen bei der Verarbeitung
   (einen früheren Stand der Relationen führt keine Datenstruktur, SPEC-125). Ändert sich bis zur Verarbeitung keine
   Relation des Pfads, liefern beide dieselbe Menge; sonst kann sie abweichen, und weil jede solche Relationsänderung
   eigene Aufgaben erzeugt, ist das Ergebnis nach der Verarbeitung aller Aufgaben auf beiden Wegen dasselbe (Prüfung:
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
dem Lebenszyklus der Identität (Zustand und Grund): SPEC-225. Das Ziel gehört zum Mandanten des Auftrags
(SPEC-300 Nr. 9).

### LH-FA-06.a — Autorisierung und Audit
Vor **jedem Lese- und Schreibzugriff** den Mandantenkontext (SPEC-300 Nr. 3) und die Policy prüfen; ohne
ausdrückliche Berechtigung wird verweigert (Deny-by-default, SPEC-126). Erfolgreiche Mutation und fachliches
Audit-Ereignis (SPEC-123, Kette des Mandanten) atomar persistieren. Die Absicherung der Kette signiert und prüft nur
mit den Schlüsseln des Mandanten (SPEC-222 Nr. 6).
Ablehnungen ohne sensitive Payload protokollieren. Audit-Ereignisse sind append-only: Eine Änderung oder Löschung über
den Anwendungspfad wird mit `AUDIT_EVENT_IMMUTABLE` abgelehnt, das Ereignis bleibt unverändert, und der Versuch wird
selbst als Audit-Ereignis erfasst. Ein Ereignis wird nur durch das Aufbewahrungsverfahren (SPEC-123) entfernt, und nur
nach Ablauf seiner Aufbewahrung. Die Entscheidung über quarantänierte Provisionierungsaufträge unterliegt derselben
Policy-Prüfung (Deny-by-default, SPEC-119 Nr. 3).

### LH-FA-07.a — Schemaversionierung und Kompatibilitätsvergleich
Der Snapshot je Typ ist unveränderlich, seine Versionskennung folgt aus dem Inhalt (`SCHEMA_DIGEST`), gleiche Typen
ergeben dieselbe Version, und eine Auswertung pinnt eine Version (SPEC-255 Nr. 2 und Nr. 4). Das Framework vergleicht
zwei Snapshots desselben Typs und klassifiziert die Änderung als kompatibel oder inkompatibel, mit der Liste der
Änderungen (SPEC-255 Nr. 3); es migriert nichts, lehnt nichts ab und prüft den Start nicht gegen einen früheren Stand.
Was eine Anwendung mit dem Ergebnis tut, ist ihre Sache. Das Persistenzschema folgt SPEC-256.

### LH-FA-08.a — API-Versionierung
Schema- und API-Version in Verträgen explizit; inkompatible Änderungen nur mit neuer Vertragsversion.
**Kompatibilitätsregel:** Innerhalb einer Vertragsversion (Pfad `/v1/`, Ereignistyp mit Suffix wie `.v2`) sind nur
neue, optionale Felder zulässig; ein Consumer ignoriert ihm unbekannte Felder. Das Entfernen oder Umbenennen eines
Felds und eine Änderung seines Typs oder seiner Bedeutung brauchen eine neue Vertragsversion. Eine nicht unterstützte
Version wird mit `UNSUPPORTED_CONTRACT_VERSION` ohne Mutation abgewiesen (SPEC-120); Nachweis: E2E-016 (SPEC-085).

### LH-FA-09.a — Framework als eingebundene Bibliothek
1. Reine Kotlin/JVM-Module und der gewählte Driven-Persistenzadapter werden in die Anwendung eingebunden. 2. Der
   Bootstrap der Anwendung verbindet Driving-/Driven-Ports in-process (SPEC-101). 3. Bootstrap registriert die
   Typmodule der Anwendung (Ableitung des Schema-Snapshots beim Start, SPEC-253,
   SPEC-255 Nr. 4); ein Regel-Snapshot wird veröffentlicht. 4. `evaluate`/`validate` werden ohne Netzwerk aufgerufen. 5.
   Ergebnis und verwendete Snapshot-Version werden zurückgegeben. Keine IAM-spezifischen Imports im generischen Kern.

### LH-FA-10.a — Transaktionaler Monolith
Das Framework bezieht die Transaktion über den Port `UnitOfWork` (Transaktionsadapter, SPEC-026): Version prüfen,
synchron validieren, Objekt-/Relationsänderung, Audit und Outbox in **einem** lokalen Commit persistieren. Recalculation
wird als persistenter Auftrag im selben Commit erfasst, erst nach Commit ausgeführt und nach Crash wieder aufgenommen.
Ohne Kafka, Temporal oder Kubernetes startbar. Ist beim Start kein Transaktionsadapter angebunden (keine Implementierung
des Ports `UnitOfWork`), verweigert das Framework den Start mit `TRANSACTION_ADAPTER_NOT_CONFIGURED` (SPEC-120), bevor
es eine Anfrage annimmt und ohne Zugriff auf die Datenhaltung (fail-closed; Nachweis: E2E-017, SPEC-085). Wie eine
Anwendung aus den Bausteinen des Frameworks eine Komposition in einem JVM-Prozess bildet, steht in der
Anwenderdokumentation; die Festlegung dazu steht in SPEC-101.

### LH-FA-11.a — Betriebsmodell-Konformität
Ein Test-Fixture definiert Regel-Snapshot, initialen Objektzustand, Commands, erwartete Entscheidungen und kanonischen
Endzustand. Der Runner der Basiskomposition und je ein Runner für jede weitere Komposition der Referenzanwendung führen
dasselbe Fixture aus. Ein Runner gegen eine weitere Komposition wartet bis Queue-Leerlauf oder explizitem Timeout
(Standard: `TEST_DEADLINE_BUDGET`, SPEC-175); verglichen werden fachliche Werte, Fehlercodes und Regelversionen, nicht
technische IDs, Uhrzeiten oder Reihenfolgen unabhängiger Events. Timeout ist ein Testfehler, keine erlaubte Abweichung.
Die Runner beider Kompositionen laufen in jedem Release; ein fehlender, nicht ausgeführter oder fehlgeschlagener
Lauf blockiert (SPEC-121 Nr. 3).

### LH-FA-12.a — Autoritativer Business Logic Catalog
Entwürfe werden typgeprüft, auf Zyklen und unerlaubte Operationen geprüft, als unveränderliche Paketversion atomar
veröffentlicht und für eine Auswertung fixiert. Ein logischer Katalog ist autoritativ; jede Komposition darf denselben
Snapshot lokal auswerten. Entscheidungen tragen `rulePackageVersion`, `decisionId`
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

Die Maven-Publikation trennt **fachliche Module**, **Adapter** und **Testhilfen**. Ein
Gradle-Modul ist nicht automatisch ein veröffentlichtes Maven-Artefakt. `blf-bom` ist ein reines Maven-POM
(`packaging=pom`) mit `dependencyManagement`-Einträgen für alle und nur die BLF-Module des Release; jeder Release
veröffentlicht alle (SPEC-059). Ein Release-Train vergibt dieselbe Framework-Version an alle in diesem Train
publizierten BLF-Artefakte. Das BOM verwaltet ausschließlich eigene `groupId`-Koordinaten und ersetzt keine fremden
BOMs.

### LH-FA-17.a — Reproduzierbare Publikation und API-Politik

Ein Release-Kandidat erzeugt JARs, POMs, Gradle Module Metadata, Sources-/Javadoc-Artefakte soweit vorgesehen, BOM und
Prüfnachweise. Er wird in ein isoliertes Test-Repository veröffentlicht; erst danach prüfen unabhängige Gradle- und
Maven-Verbraucher die Auflösung und den Betrieb in einem JVM-Prozess. Das API-Diff gegen den letzten freigegebenen
Release prüft JVM-Binärsignaturen einschließlich Kotlin-spezifischer ABI-Aspekte. Eine inkompatible Änderung erfordert
eine dokumentierte Versions-/Migrationsentscheidung. Die Versionierungspolitik und die unterstützten JDK- und
Kotlin-Versionen führen SPEC-200 und SPEC-199.

### LH-FA-18.a — SBOM-Release-Vertrag

Pro publiziertem JAR wird aus den **für dieses Artefakt tatsächlich aufgelösten** Abhängigkeiten eine
CycloneDX-JSON-SBOM erzeugt; direkte und transitive Komponenten sowie ihre Beziehungen werden soweit vom Build-Tool
auflösbar erfasst. Der Build erzeugt ein unveränderliches Release-Manifest mit Artefakt-Koordinaten, Dateinamen,
SHA-256, SBOM-Datei, SBOM-SHA-256 und Build-ID. Die aggregierte SBOM deckt alle veröffentlichten Artefakte ab, die
Adapter eingeschlossen, und weist nichts als veröffentlicht aus, was nicht veröffentlicht ist. Für `blf-bom`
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
Transaktionsgrenzen und Negativfällen. Ein Adapter-Runner führt identische Fixtures gegen die Implementierung der
Basiskomposition und gegen jede Implementierung einer weiteren Komposition der Referenzanwendung aus, soweit der Port in
der jeweiligen Komposition existiert. Ein ABI-Diff vergleicht öffentliche Maven-APIs mit dem letzten freigegebenen
Release; Breaking Changes benötigen eine dokumentierte Versionierungsentscheidung. Technische Unterschiede bei Retry,
Netzwerk und Queue sind zulässig, nicht jedoch fachliche Ergebnisabweichungen. Die Port-Contract-Fixtures aller Ports
und die Contract-Szenarien der Driving Ports liegen im Testkit `blf-testing` vor, damit ein Anwender zu jedem Driving
und Driven Port einen eigenen Adapter schreiben und seine Konformität über öffentliche APIs nachweisen kann (SPEC-299).


### LH-FA-34.a — Persistenzschema aus den Typen
Der Persistenzadapter `blf-persistence-postgresql` leitet aus den Snapshots der registrierten Typen die neutrale
Schemadatei ab (SPEC-256): Struktur je Typ, Eindeutigkeit und Indizes aus den Ergänzungen am Feld, Pseudonymisierung und
die Grundtabellen des Adapters; jede mandantengebundene Tabelle trägt `tenant_id`, und die Eindeutigkeit gilt je
Mandant (SPEC-256 Nr. 11). Gleiche Typen ergeben dieselbe Datei und denselben Digest; die Datei liegt als Artefakt
vor, ihre Verwendung ist Hilfe, kein Zwang. Der Adapter führt nie DDL aus. Der mitgelieferte Persistenzadapter gilt
für PostgreSQL; ein weiteres Datenbankprodukt bedient ein eigener Adapter, den ein Anwender schreibt (SPEC-299 Nr. 3).

### LH-FA-36.a — Mandantenkontext und Isolation
Technische Ausführung von [LH-FA-36](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung); die
Strukturen und Regeln stehen in SPEC-300.
1. Der Driving Adapter bestimmt den Mandanten des Aufrufs und legt ihn im Sicherheitskontext bzw. in der Eingabe ab
   (SPEC-042, SPEC-300 Nr. 2); woher er ihn nimmt, entscheidet der Adapter.
2. Der Use Case prüft vor jedem Zugriff in dieser Reihenfolge: Mandantenkontext vorhanden und eindeutig
   (`TENANT_CONTEXT_MISSING`, `TENANT_CONTEXT_AMBIGUOUS`), Mandant bekannt und aktiv (`TENANT_UNKNOWN`,
   `TENANT_SUSPENDED`), danach die Berechtigung (`ACCESS_DENIED`, SPEC-126); die Codes stehen in SPEC-302.
3. Jeder Aufruf eines Driven Ports trägt den Mandanten; der Persistenzadapter erzwingt ihn in jeder Abfrage und jeder
   Mutation (SPEC-300 Nr. 5).
4. Ein Datensatz eines anderen Mandanten verhält sich wie nicht vorhanden; mandantenübergreifende Abfragen,
   Auswertungen und Relationen gibt es nicht (SPEC-300 Nr. 6).

### LH-FA-37.a — Mandantenverwaltung
Technische Ausführung von [LH-FA-37](lastenheft.md#lh-fa-37--mandantenverwaltung); die Strukturen und Regeln stehen in
SPEC-301.
1. Der Aufruf kommt im Verwaltungskontext (ein Sicherheitskontext ohne Mandant) und verlangt `tenant.manage`
   (Deny-by-default); die Berechtigung gibt keinen Zugriff auf Mandantendaten (SPEC-301 Nr. 3). Das Anlegen nennt nur
   die Kennung des Mandanten; die erste Berechtigung im neuen Mandanten liegt bei der Anwendung (SPEC-301 Nr. 2).
2. Der Übergang (Anlegen, Sperren, Aufheben, Löschung beantragen, Löschung zurücknehmen) wird gegen die Zustände
   geprüft (`TENANT_TRANSITION_INVALID`); Mandantensatz und Audit-Ereignis `TENANT_CHANGE` entstehen atomar
   (SPEC-301 Nr. 2 und Nr. 4).
3. Den eigenen Mandanten sperrt ein Principal im Mandantenkontext mit `tenant.suspend-own`; die Berechtigung gilt nur
   für den Übergang `SUSPEND` des Mandanten des Kontexts (SPEC-301 Nr. 3 d)).
4. Nach dem Ablauf der Löschfrist entfernt die Zeitsteuerung die Daten des Mandanten in Gruppen und setzt ihn zuletzt
   auf `DELETED`; die Schlüssel der Audit-Absicherung bleiben, die der Pseudonymisierung entfallen (SPEC-301 Nr. 5).
5. Ein gesperrter Mandant weist Aufrufe mit `TENANT_SUSPENDED` ab (SPEC-301 Nr. 6).

### LH-FA-38.a — Rollenkatalog und Freigabe
Technische Ausführung von [LH-FA-38](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog); die Strukturen und
Regeln stehen in SPEC-308.
1. Die Rolle ist ein Objekt des verwalteten Typs `role`; Schreib-Commands der Objekt- und Relationsports darauf werden
   abgewiesen (SPEC-253 Nr. 10 d)).
2. Jede Änderung ist ein Änderungsvorschlag, den ein anderer Principal mit anderer Identität freigibt, dessen Identität
   (und von ihr verantwortete Dienstidentitäten) die Rolle weder trägt noch als Begünstigter offen angefragt hat; erst
   die Freigabe schreibt die Rolle, mit Version, Audit und Outbox in einer Transaktion.
3. Ändern sich die Berechtigungen, folgt mit der Freigabe der Sollzustand der Identitäten mit wirksamer Zuweisung
   (SPEC-225 Nr. 3).

### LH-FA-39.a — Zugriffsanfrage und Ausführung
Technische Ausführung von [LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung); die Strukturen und
Regeln stehen in SPEC-310.
1. Beim Antrag Mandantenkontext, Berechtigung, Eingaben, Zustand und Art von Identität und Zuweisung, wirksame
   Vorgesetzte, soweit die Rolle sie verlangt, und Funktionstrennung prüfen; Anfrage und Audit atomar speichern.
2. Bei der Entscheidung Verantwortung bzw. Vorgesetztenverhältnis und ausdrückliche Berechtigung der Policy, Zustand und
   Vier-Augen-Regel prüfen; die letzte nötige Zustimmung setzt `APPROVED` per Compare-and-Set.
3. Die Ausführung ist ein eigener Übergang über die Zuweisungsschranke (SPEC-309); sie endet `EXECUTED` oder `FAILED`
   und wird nach einem Abbruch genau einmal nachgeholt.
4. Beim Austritt und beim Löschen des Begünstigten scheitern seine offenen Anfragen in derselben Transaktion (SPEC-310
   Nr. 6 d)).
5. Bei der Sicherheitssperre eines Zustimmenden und beim späteren Setzen der Vorgesetzten durch ihn entfällt seine
   Zustimmung, und die Anfrage ist wieder beantragt (SPEC-310 Nr. 9).

### LH-FA-40.a — Prüfung der Funktionstrennung
Technische Ausführung von [LH-FA-40](lastenheft.md#lh-fa-40--funktionstrennung-sod); die Strukturen und Regeln stehen in
SPEC-311.
1. Die Regeln stehen im Regelpaket (SPEC-027, SPEC-186 Nr. 6) und werden mit ihm geprüft und freigegeben.
2. Die Zuweisungsschranke prüft sie in der Transaktion des Schreibens, mit den gültigen Ausnahmen und serialisiert je
   Identität; Antrag, Genehmigung, Ausführung und Rezertifizierung prüfen dieselbe Bedingung.
3. Neue oder geänderte Regeln und abgelaufene Ausnahmen werden gemeldet, nie durch Entzug aufgelöst.

### LH-FA-41.a — Zeitsteuerung befristeter Zuweisungen
Technische Ausführung von [LH-FA-41](lastenheft.md#lh-fa-41--befristete-zuweisungen); die Strukturen und Regeln stehen
in SPEC-315.
1. Beginn und Ende werden an der Zuweisung gespeichert; die Relation `role_assignment` besteht nur, solange die
   Zuweisung wirkt.
2. Die Zeitsteuerung führt Beginn und Ende per Compare-and-Set aus und erzeugt dabei Audit, Outbox und
   Provisionierungsaufträge; fällige Übergänge werden nachgeholt.

### LH-FA-42.a — Rezertifizierungskampagne
Technische Ausführung von [LH-FA-42](lastenheft.md#lh-fa-42--rezertifizierung); die Strukturen und Regeln stehen in
SPEC-312.
1. Beim Start die Zuweisungen des Umfangs als Positionen festhalten; je Position entscheidet die erste Entscheidung
   (Compare-and-Set). Bei Entscheidung und Lesen Benennung bzw. Systemrolle und ausdrückliche Berechtigung der Policy
   prüfen.
2. Am Fristende nicht entschiedene Positionen als überfällig ausweisen und eskalieren bzw., wenn die Kampagne es
   festlegt, entziehen.

### LH-FA-43.a — Berechtigungsberichte
Technische Ausführung von [LH-FA-43](lastenheft.md#lh-fa-43--berechtigungsberichte); die Strukturen und Regeln stehen in
SPEC-313. Berechtigung prüfen, Zuweisungen des Mandanten in einem konsistenten Lesestand mit Herkunft, Ausnahmen und
letzter Rezertifizierung zusammenführen, Attributwerte nach der Policy und pseudonymisierte nur als Form ausgeben.

### LH-FA-44.a — Provisionierung nach Active Directory
Technische Ausführung von [LH-FA-44](lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel); die Regeln
stehen in SPEC-319 und SPEC-320. Der Connector folgt dem gemeinsamen Vertrag (SPEC-137): Vorab-Abgleich, Anlegen
deaktiviert ohne Passwort, Ändern, Deaktivieren, Löschen und Gruppenmitgliedschaften über LDAP mit
Transportabsicherung, Verifikation durch Lesen.

### LH-FA-47.a — Organisationsstruktur und Vorgesetzte
Technische Ausführung von [LH-FA-47](lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte); die Strukturen und
Regeln stehen in SPEC-337, die Genehmigung durch die Vorgesetzte in SPEC-308 und SPEC-310.
1. Berechtigung, Version, Verweisziel, Art und Selbstausschluss prüfen.
2. Den Organisationszähler des Mandanten erhöhen und darunter den Zyklus prüfen; Relation, Herkunft, Audit und Outbox
   atomar schreiben.
3. Bei der Entscheidung über Anfragen die wirksame Vorgesetzte zum Zeitpunkt der Entscheidung verwenden und
   ausschließen, wer sie zuletzt gesetzt hat.

### LH-FA-48.a — Datierter Eintritt, Austritt und Wiedereintritt
Technische Ausführung von [LH-FA-48](lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt); die Strukturen und
Regeln stehen in SPEC-339.
1. Datum als Kalendertag am Datensatz des Lebenszyklus speichern, mit Berechtigung des ausgelösten Übergangs und
   Selbstausschluss.
2. Sofort fällige Folgen in derselben Transaktion, spätere durch die Zeitsteuerung (SPEC-226) mit Compare-and-Set
   ausführen.
3. Eine neue Identität mit künftigem Eintritt ist `PLANNED` und erhält erst mit dem Eintritt Konten.

### LH-FA-49.a — Dienstidentitäten
Technische Ausführung von [LH-FA-49](lastenheft.md#lh-fa-49--nicht-menschliche-identitäten); die Strukturen und Regeln
stehen in SPEC-338.
1. Art und Verantwortliche bei der Anlage atomar festlegen; die Art ist unveränderlich.
2. Die Wirksamkeit der Verantwortlichen bei jeder Zuweisung prüfen; jeden Wegfall in der Transaktion des Übergangs
   erfassen.
3. Rollen nennen die zulässigen Arten; Berichte nennen Art und Verantwortliche.

## 2. Datenstrukturen und Schemas

### SPEC-001 — Objektinstanz

```text
ObjectInstance {
  tenantId: TenantId, id: UUID, typeId: String, schemaVersion: String, version: Long,
  properties: Map<String, TypedValue>
}
```

Beziehungen werden gesondert mit eigener Identität und Kardinalitätsvalidierung modelliert. `properties` ist die
portable Darstellung; der typisierte Zugriff nutzt die Kotlin-Typen (SPEC-253 Nr. 5). Der Wert eines pseudonymisierten
Attributs ist ein `PseudonymizedValue`, nie der Klartext (SPEC-235 Nr. 3). Ein berechnetes Attribut kann
`UndeterminedValue` sein (SPEC-340 Nr. 7), nie gleichbedeutend mit einem fehlenden Wert. `tenantId` ist der Mandant des
Objekts (SPEC-300 Nr. 4).

### SPEC-002 — Schema-Snapshot
`SchemaSnapshot { typeId, version, propertyDefinitions, relationDefinitions }` wird aus der Typdeklaration im Typmodul
abgeleitet (SPEC-253, SPEC-255); `version` ist die Versionskennung `sha256:<Digest>` (SPEC-255 Nr. 2).
`propertyDefinitions` tragen Datentyp (SPEC-254), Pflichtkennzeichen, Wertebereich bzw. Größe (Grenzwerte
eingeschlossen), `unique`, `indexed`, `calculated` und die Eigenschaft `pseudonymization` (`NONE`, `DETERMINISTIC`,
`TOKENIZED`; SPEC-235). Validierungs- und berechnete Regeln stehen nicht im Snapshot, sondern im Regelpaket (SPEC-027),
das den Snapshot über `schemaRefs` referenziert. Der Inhalt eines Snapshots ist unveränderlich: Die Typregistratur
bildet ihn beim Start (SPEC-255 Nr. 4), und er ändert sich bis zum Ende des Prozesses nicht. Der Snapshot wird nicht
zur Laufzeit durch Principals geschrieben; die lesende Introspection steht in SPEC-019. Er gilt für alle Mandanten der
Installation (SPEC-300 Nr. 1).

### SPEC-003 — Domain Event
`DomainEvent { tenantId, eventId, aggregateId, aggregateVersion, type, schemaVersion, occurredAt, correlationId,
payloadRef }`; `tenantId` ist der Mandant des Ereignisses (SPEC-300 Nr. 8).

### SPEC-004 — Recalculation Job

```text
RecalculationJob {
  tenantId, jobId, objectId, ruleVersion, causeId, causeVersion, status, attempts, nextRunAt, leaseVersion,
  leaseUntil
}
```

`causeId` und `causeVersion` bezeichnen die Ursache ([LH-FA-03.a](#lh-fa-03a--recalculation) Nr. 1). `tenantId` ist
der Mandant der Ursache; ein Worker verarbeitet den Auftrag im Systemkontext dieses Mandanten (SPEC-042 e)).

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
`ProcessDefinition { tenantId, id, version, trigger, steps, retryPolicy, timeoutPolicy }` mit geschlossener Menge
erlaubter Step-Typen (SPEC-186); fehlen `retryPolicy` oder `timeoutPolicy`, gelten die Defaults nach SPEC-214.

### SPEC-025 — Framework API und Runtime

```text
BusinessLogicRuntime {
  validate(ValidationRequest): ValidationResult, evaluate(EvaluationRequest): EvaluationResult,
  analyzeDependencies(DependencyRequest): DependencyGraph, findByAttribute(AttributeQuery): ObjectPage
}
```

Die Gleichheitsauswahl (SPEC-238 Nr. 3) nimmt
`AttributeQuery { tenantId, typeId, attributeId, value, cursor?, limit?, schemaVersion, correlationId }` und liefert
`ObjectPage { items: List<{ id, version }>, nextCursor? }`; diese Signatur ist die einzige der Operation.
Die übrigen Eingaben tragen `tenantId`, `rulePackageVersion`, `schemaVersion` und `correlationId`; keine
Transport- oder IAM-spezifischen Typen im API-Modul. Die Simulation
([LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik))
ist `evaluate` mit `EvaluationRequest.simulate = true` (Voreinstellung `false`) und der Teständerung als Eingabe: Das
Ergebnis nennt die betroffenen Objekte, die verwendete `rulePackageVersion`, den Decision Trace mit `persisted=false`
(SPEC-029) und als erwartete Folgeaktionen dessen `effects`; es entsteht keine Mutation, kein Outbox-Ereignis und kein
Auftrag. Die Simulation verlangt dieselbe Berechtigung wie das Lesen der betroffenen Objekte (SPEC-126).

### SPEC-026 — UnitOfWork und Outbox
`UnitOfWork.execute(command, expectedVersion, operation)` führt Policy-Prüfung (SPEC-126), Versionsprüfung,
Schema-/Regelprüfung und Objekt-/Relationsmutation, fachlichen Audit, Outbox-Append und die Anlage der
Recalculation-Aufträge (SPEC-004) atomar aus. Ist kein Messaging-Adapter gebunden, legt das Framework die Aufträge im
selben Commit an und verarbeitet sie mit lokalen Workern aus einer persistenten Queue; ist ein Messaging-Adapter
gebunden, legt der Calculation-Consumer sie aus den Ereignissen `ObjectChanged.v2` und `RelationChanged.v2` (SPEC-020,
SPEC-291) an und dedupliziert über `(objectId, ruleVersion, causeId, causeVersion)`; die betroffenen Objekte bestimmen
beide nach [LH-FA-03.a](#lh-fa-03a--recalculation) Nr. 2. Adapter müssen Rollback aller Teile garantieren;
`OutboxPublisher` versendet erst nach Commit und darf Duplikate erzeugen. Ein fehlgeschlagener Commit erzeugt keinen
bestätigten Event. Die UnitOfWork arbeitet im Mandanten des Commands und schreibt nur Zeilen dieses Mandanten (SPEC-300
Nr. 5).

Bezug: [LH-QA-02](lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) (Zuverlässigkeit und Wiederanlauf):
Objektzustand, Outbox-Eintrag und Audit-Nachweis entstehen in einer Transaktion; den Prozessabbruch vor und nach dem
Commit prüft SPEC-087, die erneute Zustellung SPEC-094.

### SPEC-027 — Regelpaket
`RulePackage { tenantId, packageId, version, schemaRefs, rules, segregationRules?, dependencyGraph, digest }`;
`segregationRules` sind die Funktionstrennungsregeln (SPEC-186 Nr. 6, SPEC-311); `dependencyGraph` nennt je Regel die
Attribute, die sie liest und schreibt, mit dem Pfad aus Relationen, über den sie gelesen werden (SPEC-186 Nr. 3), und
ist die Grundlage der Zyklusprüfung und der Auslösung der Neuberechnung
([LH-FA-03.a](#lh-fa-03a--recalculation)). Der Lifecycle-Status ist ein
getrennter, nur vorwärts fortgeschriebener Eintrag `RulePackageLifecycle { packageId, version, status }` mit
`status = DRAFT | PUBLISHED | RETIRED` (SPEC-008). Ab `PUBLISHED` ist der Inhalt unveränderlich; der `digest` bezieht
sich ausschließlich auf den Inhalt, nicht auf den Status. Auswertung pinnt genau eine veröffentlichte Version; bei
fehlendem Snapshot wird vor fachlicher Mutation mit `RULE_SNAPSHOT_UNAVAILABLE` abgebrochen. Ein Regelpaket und seine
Versionen gehören zu einem Mandanten; `packageId` ist je Mandant eindeutig (SPEC-300 Nr. 7).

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
  tenantId, packageId, version, digest, authorPrincipal, approverPrincipal, approverKeyId, approvalSignature,
  approvedAt, approvalPolicyVersion
}
```

- a) Die Signatur `approvalSignature` deckt das kanonische Tupel
  `(tenantId, packageId, version, digest, authorPrincipal, approverPrincipal, approvedAt, approvalPolicyVersion)`;
  eine Freigabe gilt damit nur im Mandanten, für den sie erteilt wurde.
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
- f) Eine Paketversion, die `segregationRules` hinzufügt, ändert oder entfernt, ist eine privilegierte Änderung nach b).

### SPEC-336 — Übernahme der Freigeberschlüssel
Technische Ausführung von
[LH-FA-14](lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) für die Allowlist der
Freigeber-Schlüssel (SPEC-185).
1. **Übergabe:** Das Framework erhält von der Anwendung die vollständige Allowlist eines Mandanten, beim Start und bei
   jeder Änderung, wahlweise mit `changedBy { issuer, principalId }`. Wer übergeben darf, prüft das Framework nicht
   (SPEC-202 Nr. 12), auch `changedBy` nicht. Für einen gesperrten oder gelöschten Mandanten wird nichts übernommen
   (SPEC-302).
2. **Vergleich:** Maßgeblich ist der zuletzt übernommene Stand des Mandanten; vor der ersten Übernahme ist er leer.
   Verglichen werden die Einträge je `keyId` mit allen Feldern, ohne Bedeutung der Reihenfolge. Gleicht die übergebene
   Liste dem Stand, geschieht nichts.
3. **Übernahme:** Sonst schreibt eine Transaktion den neuen Stand mit der nächsten `version` und hängt
   `ALLOWLIST_CHANGE` an, per Compare-and-Set auf die `version`. Das Ereignis trägt `outcome = EXECUTED`, als `actor`
   `changedBy`, sonst `{ issuer = "system", principalId = "allowlist" }`, als `objectRef`
   `{ kind = ALLOWLIST, id = tenantId, version }` und `allowlistChange { addedKeyIds, removedKeyIds, changedKeyIds }`.
4. **Wirkung:** Die Aktivierung prüft gegen den übernommenen Stand des Mandanten (SPEC-041 c)), auch wenn die Instanz
   zuletzt eine andere Liste übergeben hat. Entfernte Schlüssel bleiben in der Schlüsselhistorie (SPEC-185 Anm. 2).
5. **Fehlschlag:** Scheitert die Transaktion, bleibt der Stand, die Übergabe meldet den Fehler, und diese Instanz weist
   jede Aktivierung im Mandanten mit `RULE_PACKAGE_NOT_APPROVED` ab, bis eine Übergabe gelingt. Das Laden bereits
   aktivierter Pakete bleibt unberührt.

### SPEC-042 — Security Context
`SecurityContext { principalId, principalType, issuer, tenantId?, identityId?, permissions, authenticatedAt,
correlationId }`. Das
ist die einzige Definition des Sicherheitskontexts (SPEC-092 verweist darauf).

- a) `issuer` ist der Aussteller des Principals; `issuer` und `principalId` identifizieren den externen Principal
  gemeinsam. `permissions` sind die normalisierten Berechtigungen (SPEC-092).
- b) Grundmodell ist die Installation mit mehreren Mandanten: `tenantId` nennt den Mandanten des Aufrufs
  (SPEC-300). Er ist bei jedem Aufruf eines Ports mit mandantengebundenen Daten Pflicht und fehlt nur im
  Verwaltungskontext der Mandantenverwaltung (SPEC-301 Nr. 3).
- c) Fehlt `tenantId` an einem solchen Port, lautet die Entscheidung `TENANT_CONTEXT_MISSING`; sind die Angaben
  mehrdeutig, `TENANT_CONTEXT_AMBIGUOUS`; jeweils vor jedem Zugriff (fail-closed, SPEC-300 Nr. 3, SPEC-302).
- d) Der Driving Adapter bestimmt den Mandanten und setzt ihn im Kontext; woher er ihn nimmt (Claim des Tokens, Pfad,
  Header), entscheidet der Adapter (SPEC-300 Nr. 2 c)). Aus dem Servernamen oder aus einem Tokenclaim, den die
  Konfiguration des Adapters nicht ausdrücklich als Mandantenclaim nennt, wird er nicht abgeleitet (SPEC-095); bei
  einem unmittelbaren Aufruf des Kerns wird er ausdrücklich im Kontext übergeben.
- e) Aufträge (SPEC-004, SPEC-119 Nr. 3) und Prozessinstanzen (SPEC-124) persistieren den `tenantId` ihres Auslösers,
  und Worker-, Replay- und Prozesskontexte (`APPLY_COMMAND`, Rückschreiben der Recalculation) laufen als Systemkontext
  mit dem `tenantId` des Auftrags; ein Systemkontext nimmt nie den Mandanten eines anderen Auftrags an.
- f) Der Kontext muss von einem vertrauenswürdigen Driving Adapter verifiziert sein; vom Client gelieferte
  Identitätsclaims gelten nicht ungeprüft.
- g) `identityId` nennt die Identität des Mandanten, die der Principal ist
  ([LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung)); bei einem Principal ohne Identität fehlt es.
  Woher der Driving Adapter sie nimmt, entscheidet er (SPEC-092); aus Name oder E-Mail leitet er sie nicht ab. Eine
  Operation mit Vier-Augen-Regel gilt ohne eine im Mandanten vorhandene Identität als nicht prüfbar
  (`IDENTITY_CONTEXT_MISSING`, SPEC-314 Nr. 3).

### SPEC-300 — Mandantenkontext und Isolation
Technische Ausführung von [LH-FA-36](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
[LH-QA-07](lastenheft.md#lh-qa-07--berechtigungsisolation). Die Verwaltung der Mandanten steht in SPEC-301, die
Fehlercodes in SPEC-302, der Nachweis in SPEC-304.
1. **Installation und Mandant:** Eine Installation ist die Einheit aus Datenhaltung und Prozessen; sie hat genau eine
   transaktionale Datenhaltung (SPEC-298 Nr. 2) und enthält mehrere Mandanten. Ein Mandant ist ein Datenraum der
   Installation und trägt eine `tenantId` (SPEC-301 Nr. 1). Alle Mandanten teilen Datenbank und Tabellen und haben
   einen gemeinsamen Typbestand: dieselben Snapshots (SPEC-255) und dieselbe Schemadatei (SPEC-256). Sie
   unterscheiden sich in Daten, Regelpaketen, Konfiguration, Policies und Zielsystemen, nicht in den Typen. Ein
   externer Identitätsbereich eines Zielsystems (Realm, Domäne, Konto, Namespace) ist kein Mandant (SPEC-095 a)).
2. **Mandantenkontext:** Jeder Aufruf eines Ports trägt den Mandanten als `TenantId` (ein Bezeichner nach SPEC-301
   Nr. 1).
   - a) Driving Port: Der Sicherheitskontext trägt `tenantId` (SPEC-042). Eine Eingabe, die kein Sicherheitskontext
     ist (SPEC-025: `ValidationRequest`, `EvaluationRequest`, `DependencyRequest`, `AttributeQuery`), trägt `tenantId`
     als Feld. Trägt ein Aufruf beides, sind die Werte gleich, sonst `TENANT_CONTEXT_AMBIGUOUS`.
   - b) Driven Port: Jede Operation, die mandantengebundene Daten liest oder schreibt, nimmt `tenantId` als Parameter.
     Der Typ `TenantId` kennt keinen Nullwert; ein Aufruf ohne Mandant ist nicht ausdrückbar.
   - c) Woher der Driving Adapter den Mandanten nimmt (Claim des Tokens, Pfad, Header), entscheidet der Adapter; das
     Framework legt nur den Kontext am Port und die Pflicht fest. Der OIDC-Adapter (`blf-security-oidc`, SPEC-109) kann
     dazu einen Claim lesen, dessen Name seine Konfiguration nennt, und setzt `tenantId` aus ihm. Fehlt der Claim,
     endet der Aufruf mit `TENANT_CONTEXT_MISSING`, enthält er mehr als einen Wert, mit `TENANT_CONTEXT_AMBIGUOUS`,
     jeweils vor jedem Zugriff auf die Datenhaltung. Kein Adapter leitet den Mandanten aus dem Servernamen ab
     (SPEC-095 a)).
   - d) Der Mandant eines Auftrags, eines Ereignisses und einer Prozessinstanz ist der ihres Auslösers. Worker-,
     Replay-, Prozess- und Zeitsteuerungskontexte laufen als Systemkontext (`issuer = "system"`) mit diesem Mandanten
     (SPEC-042 e)).
3. **Prüfung am Driving Port:** Vor jedem Zugriff auf die Datenhaltung, in dieser Reihenfolge:
   - a) Der Mandantenkontext ist vorhanden und eindeutig, sonst `TENANT_CONTEXT_MISSING` bzw.
     `TENANT_CONTEXT_AMBIGUOUS`.
   - b) Der Mandant ist bekannt und aktiv: Der Mandantensatz (SPEC-301 Nr. 1) wird in der Transaktion des Aufrufs
     gelesen. Ein unbekannter oder gelöschter Mandant ergibt `TENANT_UNKNOWN`, ein gesperrter (`SUSPENDED`,
     `DELETION_PENDING`) `TENANT_SUSPENDED`.
   - c) Die Berechtigung im Mandanten des Aufrufs (SPEC-126); danach gilt die Prüfreihenfolge der jeweiligen
     Operation (SPEC-126, SPEC-235 Nr. 4).
   - d) Die Fehler nach a) und b) haben keine Wirkung: keine Mutation, kein Ereignis, kein Auftrag, kein Zielaufruf. Die
     Antwort nennt keine Daten eines Mandanten, und die Prüfung liest nichts aus dessen Objekten.
   - e) Die UnitOfWork hält den Mandantensatz bis zum Commit gegen eine gleichzeitige Änderung des Zustands gesperrt:
     Eine Sperre des Mandanten wird nach den laufenden Mutationen festgeschrieben, und nach ihr wird keine Mutation
     des Mandanten mehr bestätigt (Fall `ISO-07`, SPEC-304 Nr. 1).
   - f) Die Mandantenverwaltung nimmt nur einen Kontext ohne `tenantId` an, außer bei `suspendOwn` (SPEC-301 Nr. 3),
     jeder andere Port nur einen mit `tenantId`.
4. **Zugehörigkeit:** Genau einem Mandanten gehören Objekte mit Versionshistorie und Gleichheitsformen, Relationen,
   Ereignisse der Outbox, Aufträge (Neuberechnung, Provisionierung, Läufe der Pseudonymisierung), Prozessinstanzen und
   Prozessdefinitionen, Regelpakete mit Freigabe und Allowlist der Freigeber-Schlüssel (SPEC-185), Abbildungen und
   Zielkonfigurationen, Audit-Ereignisse mit Kette, Prüfpunkten und Restore-Erfassung sowie den Signatur- und
   Verifikationsschlüsseln der Prüfpunkte (SPEC-222 Nr. 6), das Löschprotokoll sowie Tresor und Schlüsselsatz der
   Pseudonyme; ebenso die Datensätze der Governance (Rollenänderungen, Zuweisungen, Zugriffsanfragen, Ausnahmen,
   Konfliktmeldungen, Kampagnen; SPEC-316) sowie Organisationseinheiten, Zugehörigkeit, Vorgesetzte, Verantwortliche,
   Daten des Lebenszyklus, Ruheeinträge und Wegfalleinträge (SPEC-341 Nr. 5).
   - a) Der Mandant steht in `tenantId` des Datensatzes, wird bei der Anlage gesetzt und ändert sich nie. Ein
     Verschieben eines Objekts oder Datensatzes in einen anderen Mandanten gibt es nicht.
   - b) Eine Relation verbindet nur Objekte desselben Mandanten. Ein Pfad einer Regel (SPEC-186 Nr. 3) und eine
     Neuberechnung ([LH-FA-03.a](#lh-fa-03a--recalculation)) verlaufen nur über Objekte und Relationen des Mandanten der
     Auswertung.
   - c) Objektkennungen sind UUIDs und bleiben installationsweit eindeutig (SPEC-001); der Primärschlüssel einer Tabelle
     gilt je Mandant (SPEC-256 Nr. 11). Wo ein Aufruf eine Kennung vorgibt, wird eine Kennung, die nur ein anderer
     Mandant trägt, wie eine unbenutzte behandelt und verrät nichts.
5. **Isolation im Persistenzadapter:** Der Persistenzadapter erzwingt `tenantId` in jeder Abfrage und jeder Mutation,
   auch beim Lesen nach Kennung, bei der Gleichheitsauswahl, beim Löschen, bei der Prüfung der Eindeutigkeit und in
   den Läufen im Hintergrund; kein Zugriff liest oder ändert eine Zeile eines anderen Mandanten.
   - a) Die Schemadatei trägt `tenant_id` an jeder mandantengebundenen Tabelle; Primärschlüssel und Indizes
     berücksichtigen sie, Eindeutigkeitsindizes gelten je Mandant, und eine Relation verweist mit `tenant_id` auf ihre
     Objekte (SPEC-256 Nr. 11).
   - b) Jeder eigene Persistenzadapter erfüllt dieselbe Pflicht und besteht die Isolationsfälle (SPEC-304 Nr. 1,
     SPEC-299 Nr. 2); die Schemadatei des Frameworks ist dafür Hilfe, kein Zwang.
   - c) Weitere Schutzmittel der Datenhaltung, etwa Zeilensicherheit, sind Sache des Betreibers und keine
     Voraussetzung.
6. **Fremder Mandant:** Ein Objekt, eine Relation, ein Ereignis, ein Auftrag oder ein anderer Datensatz eines anderen
   Mandanten verhält sich für den Aufrufer wie nicht vorhanden: Die Antwort ist die für eine nicht vorhandene Kennung
   (SPEC-126, Existenzaussagen; bei einer Relation `RELATION_INVALID`), und weder ein Fehlertext noch eine Anzahl noch
   eine Reihenfolge verrät Existenz oder Zustand.
   - a) Es gibt keine mandantenübergreifende Abfrage, Auswertung oder Relation, keine Operation, die ein Objekt
     zwischen Mandanten verschiebt, und keine Berechtigung mit Datenzugriff über Mandanten; einen Super-Admin mit
     Datenzugriff über Mandanten gibt es nicht.
   - b) Die Betreiberwerkzeuge (Prüfoperation, Restore, Aufbewahrung) laufen je Mandant und liefern ihr Ergebnis je
     Mandant.
7. **Eindeutigkeit:** `@Unique` (SPEC-253 Nr. 6), `packageId`, `definitionId` und jede weitere Eindeutigkeit eines
   Datensatzes gelten je Mandant; derselbe Wert in zwei Mandanten ist zulässig und löst kein `UNIQUENESS_VIOLATED`
   aus. Je Installation gelten dagegen `typeId`, `attributeId` und `relationId` (der gemeinsame Typbestand,
   SPEC-253 Nr. 2) und `targetId` (Nr. 9).
8. **Ereignisse:** Jedes Ereignis trägt `tenantId` als Feld (SPEC-003) und, wo der Transport Header kennt, als Header
   `tenantId`. Der Nachrichtenschlüssel bleibt die Objektkennung (SPEC-020). Ein Consumer verarbeitet ein Ereignis nur
   im Mandanten des Ereignisses; ein Ereignis ohne `tenantId` weist er ohne Wirkung ab (`TENANT_CONTEXT_MISSING`).
9. **Policies, Ziele und Konfiguration je Mandant:**
   - a) Die Policy entscheidet im Mandanten des Aufrufs; Berechtigungen und Festlegungen eines Mandanten gelten nur dort
     (SPEC-126). Regelpakete, ihre Freigabe und die Allowlist der Freigeber-Schlüssel sind je Mandant (SPEC-041,
     SPEC-185).
   - b) Jede Zielkonfiguration (`targetId`, SPEC-093) nennt genau einen Mandanten; `targetId` ist je Installation
     eindeutig. Ein Auftrag verwendet nur Ziele seines Mandanten, sonst endet er vor dem Aufruf dauerhaft mit
     `SCOPE_VIOLATION` (SPEC-137 Nr. 8). Ein Mandant kann einen oder mehrere externe Identitätsbereiche eines
     Zielsystems nutzen.
   - c) Jeder Default dieser Spezifikation, auch `LIFECYCLE_DELETION_PERIOD` (SPEC-229) und `AUDIT_ARCHIVE_RETENTION`
     (SPEC-192), gilt je Installation und für jeden Mandanten; je Mandant ist keiner konfigurierbar.
10. **Telemetrie:** Logfelder und Span-Attribute tragen `tenant_id` (SPEC-128, SPEC-131), die Metriken
    `blf.audit.checkpoint` und `blf.audit.checkpoint.age` ebenfalls (SPEC-222 Nr. 2 und Nr. 3). Es sind Kennungen,
    keine Werte (SPEC-029).
11. **Grenze:** Das Framework trennt Daten, nicht Betriebsmittel. Rechenzeit, Speicher, Verbindungen und Durchsatz der
    Datenhaltung teilen sich alle Mandanten; eine Quote oder Lastisolation je Mandant legt es nicht fest, und ein
    Mandant kann die Antwortzeit eines anderen beeinflussen.

### SPEC-301 — Mandantenverwaltung
Technische Ausführung von [LH-FA-37](lastenheft.md#lh-fa-37--mandantenverwaltung): Anlegen, Sperren, Aufheben und
Löschen mit Frist als berechtigter, auditierter Anwendungsfall; den eigenen Mandanten sperrt zusätzlich ein Principal
im Mandanten (Nr. 3 d)). Der Driving Port `TenantAdministrationPort` liegt in `open-iam-api`, seine Umsetzung im Modul
`open-iam-identity` (SPEC-110); den Mandantensatz hält der Driven Port `TenantRegistry` in `blf-api`.
1. **Mandantensatz:** `Tenant { tenantId, state, since, deletionDueAt?, version }`.
   - a) `tenantId` ist ein Bezeichner aus `[A-Za-z0-9_-]` mit 1 bis 64 Zeichen (sonst `TENANT_ID_INVALID`), den der
     Aufrufer bei der Anlage nennt. Er ändert sich nie und wird nie wiederverwendet, auch nicht nach `DELETED`
     (sonst `TENANT_ALREADY_EXISTS`).
   - b) `state` ist ein Wert der geschlossenen Menge (SPEC-121 Nr. 1) `ACTIVE`, `SUSPENDED`, `DELETION_PENDING`,
     `DELETED`. Aktiv ist ein Mandant nur in `ACTIVE`; in `SUSPENDED` und `DELETION_PENDING` ist er gesperrt.
   - c) `since` ist der Zeitpunkt (UTC) des letzten Übergangs. `deletionDueAt` ist nur bei `DELETION_PENDING` gesetzt:
     `since` plus `TENANT_DELETION_PERIOD` (SPEC-305) als Vielfaches von 24 Stunden, beim Übergang berechnet und
     gespeichert; eine spätere Änderung der Konfiguration wirkt nur auf spätere Übergänge. `version` zählt jeden
     Übergang ab 1.
   - d) Der Mandantensatz ist ein Datensatz des Grundschemas (Tabelle `blf_tenant`, SPEC-256 Nr. 1), kein Typ des
     gemeinsamen Typbestands, und gehört zur Installation, nicht zu einem Mandanten. Weder Regeln noch ein Command der
     Objekt-Ports lesen oder schreiben ihn.
   - e) `TenantRegistry { find(tenantId), list(state?), insert(tenant), update(tenant, expectedVersion) }` ist der
     Driven Port des Mandantensatzes; `update` schreibt per Compare-and-Set auf `version`, und er besteht die
     Port-Contract-Fixtures (SPEC-078).
2. **Übergänge:** Die Menge ist geschlossen; ein Übergang, der hier nicht steht, wird mit `TENANT_TRANSITION_INVALID`
   abgelehnt, ebenso die Wiederholung eines bereits erfolgten Übergangs und jeder Übergang eines Mandanten in
   `DELETED`. Ein Mandant, den der Mandantensatz nicht führt, ergibt außer bei `CREATE` `TENANT_UNKNOWN`. `now` liefert
   der Port `Clock` (SPEC-226 Nr. 4).

   | Übergang | Von | Nach | Berechtigung (SPEC-126) | Wirkung |
   |---|---|---|---|---|
   | `CREATE` | — | `ACTIVE` | `tenant.manage` | Mandantensatz mit `version` 1, Audit-Kette mit Kettenwurzel (SPEC-249), erstes Ereignis `TENANT_CHANGE` und die wirksamen Abweichungen der TLS-Einstellungen (SPEC-267 Nr. 11 i)) in einer Transaktion; das Framework teilt im neuen Mandanten keine Berechtigung zu, die erste liegt bei der Anwendung |
   | `SUSPEND` | `ACTIVE` | `SUSPENDED` | `tenant.manage` im Verwaltungskontext oder `tenant.suspend-own` im Mandantenkontext des Mandanten (Nr. 3 d)) | `since` = `now`; ab dem Commit weist der Mandant Aufrufe ab (Nr. 6) |
   | `RESUME` | `SUSPENDED` | `ACTIVE` | `tenant.manage` | `since` = `now`; die Hintergrundverarbeitung läuft weiter (Nr. 6) |
   | `REQUEST_DELETION` | `ACTIVE` oder `SUSPENDED` | `DELETION_PENDING` | `tenant.manage` | `since` = `now`, `deletionDueAt` gesetzt; der Mandant ist gesperrt |
   | `CANCEL_DELETION` | `DELETION_PENDING`, solange `now` < `deletionDueAt` | `ACTIVE` | `tenant.manage` | `since` = `now`, `deletionDueAt` entfällt; die Daten sind vollständig vorhanden, der Mandant ist wieder aktiv |
   | `DELETE_DUE` | `DELETION_PENDING` mit `now` ≥ `deletionDueAt` | `DELETED` | Auslöser System (Nr. 5) | Löschlauf (Nr. 5); `since` = `now` im letzten Schritt |

3. **Berechtigung und Verwaltungskontext:** Die Mandantenverwaltung läuft im Verwaltungskontext, einem
   Sicherheitskontext ohne `tenantId`, und verlangt die Berechtigung `tenant.manage` (Deny-by-default, SPEC-126).
   - a) `TenantAdministrationPort` weist einen Kontext mit `tenantId` ab (`ACCESS_DENIED`, ohne Zugriff auf
     Mandantendaten), außer bei `suspendOwn` (d)); jeder Port mit mandantengebundenen Daten nimmt einen Kontext ohne
     `tenantId` nicht an (`TENANT_CONTEXT_MISSING`).
   - b) `tenant.manage` gibt keinen Zugriff auf Daten eines Mandanten: kein Lesen, Schreiben oder Auswerten von
     Objekten,
     Regeln, Policies, Audit-Ereignissen oder Pseudonymen. Sie gehört nicht zur Policy eines Mandanten, und diese kann
     sie weder zuteilen noch entziehen; die Policy der Installation teilt sie ausschließlich dem Betreiber der
     Installation zu (SPEC-202 Nr. 11).
   - c) Lesen darf `tenant.manage` nur den Mandantensatz (`tenantId`, `state`, `since`, `deletionDueAt`, `version`).
   - d) **Sperren des eigenen Mandanten:** `TenantAdministrationPort.suspendOwn(context)` ist die einzige Operation des
     Ports, die einen Kontext mit `tenantId` verlangt (ohne `tenantId`: `TENANT_CONTEXT_MISSING`). Sie führt allein den
     Übergang `SUSPEND` des Mandanten des Kontexts aus; einen anderen Mandanten nennt sie nicht, und kein anderer
     Übergang ist mit ihr möglich. Sie verlangt die Berechtigung `tenant.suspend-own` (Deny-by-default, SPEC-126).
     Diese Berechtigung teilt die Policy des Mandanten zu, die Policy der Installation nicht; sie gilt nur in dem
     Mandanten, in dem sie zugeteilt ist, und gibt keinen Zugriff auf Daten des Mandanten und kein Lesen des
     Mandantensatzes.
     - (1) Es gilt die Prüfreihenfolge nach SPEC-300 Nr. 3: Ein Mandant, der nicht `ACTIVE` ist, weist auch diesen
       Aufruf mit `TENANT_SUSPENDED` bzw. `TENANT_UNKNOWN` ab, bevor die Berechtigung geprüft wird; eine wiederholte
       oder gleichzeitige Sperre endet so mit `TENANT_SUSPENDED`, nie mit `TENANT_TRANSITION_INVALID`.
     - (2) Das Aufheben der Sperre, die Löschvormerkung, ihre Rücknahme, das Anlegen und die Löschung bleiben bei
       `tenant.manage`; ein Mandant, den ein Principal des Mandanten gesperrt hat, weist auch dessen weitere Aufrufe ab,
       und `tenant.suspend-own` hebt keine Sperre auf.
4. **Audit:** Jeder Übergang erzeugt atomar mit der Zustandsänderung ein Ereignis `TENANT_CHANGE` (SPEC-123) in der
   Kette des betroffenen Mandanten: `objectRef { kind = TENANT, id = tenantId, version }` mit der Version des
   Mandantensatzes nach dem Übergang und
   `tenantChange { transition, fromState?, toState }`; `actor` ist bei einem Übergang durch `tenant.suspend-own` der
   Principal im Mandanten.
   Eine nicht berechtigte Verwaltungsaktion gegen einen vorhandenen Mandanten, auch ein `suspendOwn` ohne
   `tenant.suspend-own`, erzeugt dasselbe Ereignis mit `outcome` `REJECTED` und lässt den Mandantensatz unverändert;
   gegen einen nicht vorhandenen Mandanten oder mit ungültiger `tenantId` gibt es keine Kette, und das Log erfasst die
   Ablehnung ohne sensitive Payload (SPEC-128).
5. **Löschen mit Frist:** `REQUEST_DELETION` beginnt die Frist `TENANT_DELETION_PERIOD`; der Mandant ist ab dem Übergang
   gesperrt. Bis `deletionDueAt` wird nichts gelöscht, und `CANCEL_DELETION` nimmt die Löschung zurück.
   - a) Ab `deletionDueAt` führt die Zeitsteuerung des Lebenszyklus (SPEC-226, Worker im Modul `open-iam-identity`) im
     Abstand `LIFECYCLE_DUE_CHECK_INTERVAL` (SPEC-230) und beim Start den Löschlauf aus, im Systemkontext
     `issuer = "system"`, `principalId = "tenant-scheduler"`. Fälligkeit ist eine Bedingung (SPEC-226 Nr. 1): Ein
     Lauf, der während eines Ausfalls fällig wurde, wird nachgeholt.
   - b) Der Löschlauf entfernt die Daten des Mandanten in Gruppen von `TENANT_ERASURE_BATCH_SIZE` (SPEC-306) je
     Transaktion in dieser Reihenfolge: Relationen, Objekte mit Versionshistorie und Gleichheitsformen, Tresoreinträge,
     Aufträge, Ereignisse der Outbox, Prozessinstanzen, Rollenänderungen, Zuweisungen, Zugriffsanfragen, Ausnahmen,
     Konfliktmeldungen, Kampagnen, Datensätze des Lebenszyklus, Zähler je Identität (`iam_assignment_revision`),
     erfasste Zeitzone (`iam_tenant_time_zone`), Ruheeinträge, Herkunfts- und Wegfalleinträge, Organisationszähler (die
     Einheiten und ihre Relationen entfallen mit den Objekten und Relationen), Regelpakete mit Allowlist,
     Prozessdefinitionen, Abbildungen, Zielkonfigurationen und Zuteilungen der Policy des Mandanten. Der Lauf ist
     idempotent und setzt nach einem Abbruch fort; jede Gruppe schreibt per Compare-and-Set auf `version` des
     Mandantensatzes.
   - c) Im letzten Schritt setzt der Lauf den Mandanten auf `DELETED`, fügt `TENANT_CHANGE` an, schreibt
     `{ tenantId, deletedAt }` ins Löschprotokoll (SPEC-125 f)) und erzeugt den letzten Prüfpunkt der Kette
     (SPEC-222 Nr. 3). Ein Payload-Scanner mit synthetischen Personendaten
     des Mandanten findet danach keinen Treffer in Objektspeicher, Versionshistorie, Outbox, Aufträgen und Tresor.
   - d) Die Audit-Ereignisse und Prüfpunkte des Mandanten bleiben bis zum Ablauf ihrer Aufbewahrung
     (`AUDIT_ARCHIVE_RETENTION`, SPEC-192); das Aufbewahrungsverfahren (SPEC-123) entfernt sie danach, und mit dem Lauf,
     der die letzten Ereignisse entfernt, läuft die Aufbewahrung der Kette ab (SPEC-123 e)). Der
     Mandantensatz bleibt als `DELETED` bestehen, damit die `tenantId` nie wieder vergeben wird.
   - e) **Schlüssel:** Der Betreiber vernichtet die Schlüssel des Mandanten zu diesen Zeitpunkten (SPEC-202 Nr. 6,
     Nr. 9 und Nr. 11):
     - (1) Der Schlüsselsatz der Pseudonymisierung (`MAC` und `VAULT`, SPEC-236 Nr. 3) liegt hinter dem Port; der
       Betreiber vernichtet ihn nach dem Übergang nach `DELETED`. Mit dem Tresor ist er für die Pseudonyme des
       Mandanten ohne Wirkung.
     - (2) Der Signaturschlüssel und der Verifikationsschlüssel der Prüfpunkte (SPEC-222 Nr. 6) bleiben über `DELETED`
       hinaus bestehen: Der Signaturschlüssel signiert die Prüfpunkte, die das Aufbewahrungsverfahren erzeugt, der
       Verifikationsschlüssel gehört zum Schlüsselbestand, gegen den die Prüfung verifiziert. Der Betreiber vernichtet
       beide nicht vor dem Ablauf der Aufbewahrung der Kette (d)); ohne Angabe von `AUDIT_ARCHIVE_RETENTION` läuft sie
       nicht ab, und die Schlüssel bleiben.
6. **Gesperrter Mandant:** In `SUSPENDED` und `DELETION_PENDING` weist der Mandant jeden Aufruf mit `TENANT_SUSPENDED`
   ab (SPEC-300 Nr. 3), auch lesende, auch `suspendOwn` und jeden Aufruf des Principals, der ihn gesperrt hat.
   - a) Die Hintergrundverarbeitung ruht: Kein Worker übernimmt einen Auftrag des Mandanten (Neuberechnung,
     Provisionierung, Prozesse, Läufe der Pseudonymisierung), kein Zielaufruf findet statt, und die Zeitsteuerung des
     Lebenszyklus der Identität (SPEC-226) und der Governance (SPEC-315) führt für ihn nichts aus. Aufträge und Fristen
     bleiben unverändert; bereits bestätigte Ereignisse der Outbox werden weiter zugestellt. Restrisiko: Das gilt auch
     für Entzüge; Konten Ausgetretener bleiben während der Sperre in den Zielen aktiv, auch bei erreichtem
     Austrittsdatum.
   - b) Nach `RESUME` läuft die Verarbeitung weiter, und fällige Übergänge der Identitäten werden nachgeholt (SPEC-226
     Nr. 1); `DELETE_DUE` einer Identität erst nach `LIFECYCLE_POST_RESTORE_DELAY` (SPEC-233) ab `RESUME`, und ein
     später fälliges `REJOIN_DUE` derselben Identität folgt ihm in der Reihenfolge der Fälligkeit (SPEC-339 Nr. 5 e)).
7. **Restore:** Der Mandantensatz wird mit der Datenhaltung gesichert und wiederhergestellt. Nach dem Restore laufen die
   Schritte nach SPEC-222 Nr. 5 je Mandant. Weist das Löschprotokoll einen Mandanten als gelöscht aus (SPEC-125 g)),
   den der wiederhergestellte Stand noch führt, setzt das Framework ihn vor der Annahme von Schreibzugriffen auf
   `DELETION_PENDING` mit `deletionDueAt` = Abschluss des Restore; der Löschlauf bereinigt ihn sofort. Ein Mandant, den
   die Sicherung nicht enthält, ist mit seinen Daten verloren (Recovery Point Objective, SPEC-203 Nr. 4).

### SPEC-043 — Engine Limits
`EvaluationBudget { maxSteps, maxDepth, maxDuration, maxInputBytes, maxValueBytes }`. Die fünf Grenzen bilden die Limits
für Auswertungsschritte, Rekursionstiefe, Laufzeit und Datenvolumen ab
([LH-QA-14](lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler)).

- a) `maxInputBytes` begrenzt das Datenvolumen der Eingabe, `maxValueBytes` die Größe jedes Zwischen- und Ausgabewerts.
- b) Die Größe eines Werts ist unabhängig von der Komposition festgelegt: Text in UTF-8-Bytes, Zahl 8 Bytes, Datum 8
  Bytes, Boolean 1 Byte, Null 0 Bytes, Sammlung die Summe der Größen ihrer Elemente (rekursiv, ohne eigenen Anteil für
  die Struktur); sie misst nicht den Speicherverbrauch der JVM; ein Limit für den Speicherverbrauch der JVM ist nicht
  zugesagt, die Wertgrenze verhindert aber, dass wenige Schritte einen Wert exponentiell wachsen lassen.
- c) Deterministisch sind `maxSteps`, `maxDepth`, `maxInputBytes` und `maxValueBytes`: Gleiche Eingabe und Regelversion
  liefern in jeder Komposition dasselbe Ergebnis; nur sie sind Teil des Paritätsvergleichs, und die Paritätsläufe
  (Konformitäts- und E2E-Läufe, `SEC-05` (a) bis (c)) verwenden ausschließlich sie.
- d) `maxDuration` ist ein Schutz der Anwendung mit eigener Fehlerklasse `EVALUATION_TIMEOUT` (SPEC-120); ob und wann
  der Abbruch erfolgt, ist nicht Teil des Paritätsvergleichs, er erfolgt aber ebenso ohne partielle Mutation. In
  Paritätsläufen steht `maxDuration` oberhalb der Testfrist (SPEC-175), und ein `EVALUATION_TIMEOUT` in einem
  Paritätslauf gilt als `ERROR` (Exit 2), nicht als Diff; `SEC-05` (d) prüft `EVALUATION_TIMEOUT` je Komposition
  einzeln.
- e) Den Standardwert von `maxDepth` führt allein SPEC-006.
- f) Bei Überschreitung einer deterministischen Grenze bricht die Engine mit `EVALUATION_BUDGET_EXCEEDED` (SPEC-047) ab;
  keine partielle Mutation.
- g) Die Standardwerte führen SPEC-006 (`maxDepth`, Rekursionstiefe), SPEC-172 (`maxSteps`), SPEC-173 (`maxDuration`),
  SPEC-174 (`maxInputBytes`) und SPEC-208 (`maxValueBytes`); ihre Bestätigung regelt SPEC-127.

### SPEC-123 — Audit-Ereignis

```text
AuditEvent {
  tenantId, auditId, actor { issuer, principalId }, action, objectRef { kind, typeId?, id, version? }, occurredAt,
  correlationId, outcome, reasonCode?, decisionId?, rulePackageVersion?, lifecycle?, reidentification?,
  policyChange?, tenantChange?, governance?, allowlistChange?, organisation?, zoneChange?, previousHash, eventHash
}
```

- a) `lifecycle` steht nur bei `LIFECYCLE_CHANGE` (SPEC-227), `reidentification` nur bei `REIDENTIFICATION` (SPEC-239
  Nr. 5), `policyChange` nur bei `SECURITY_POLICY_RELAXED` (SPEC-267 Nr. 11) und `tenantChange` nur bei `TENANT_CHANGE`
  (SPEC-301 Nr. 4), `governance` nur bei den Aktionen der Governance (SPEC-314 Nr. 4), `allowlistChange` nur bei
  `ALLOWLIST_CHANGE` (SPEC-336 Nr. 3), `organisation` nur bei `ORGANISATION_CHANGE`, `RESPONSIBLE_CHANGE`,
  `RESPONSIBLE_LOST` und `DORMANT_LINK_CHANGE`, `zoneChange` nur bei `LIFECYCLE_TIME_ZONE_CHANGE` (SPEC-341 Nr. 3).
  `tenantId` ist der Mandant, in dessen Kette das Ereignis steht (SPEC-300 Nr. 4).
- b) `action` benennt die fachliche Aktion (etwa Anlegen, Ändern, Löschen, Regelpaket-Freigabe, `PROVISIONING_RESULT`,
  `PROVISIONING_DECISION`, `MAPPING_CHANGE`, `DRIFT_DETECTED`, `DRIFT_REPORTED`, `AUDIT_RETENTION`, `AUDIT_CHECKPOINT`,
  `AUDIT_RESTORE`, `RECALCULATION_DECISION`, `ALLOWLIST_CHANGE`, `LIFECYCLE_CHANGE`, `REIDENTIFICATION`,
  `PSEUDONYMIZATION_RUN`, `PSEUDONYM_KEY_CHANGE`, `SECURITY_POLICY_RELAXED`, `TENANT_CHANGE`, `ROLE_CHANGE`,
  `ROLE_ASSIGNMENT_CHANGE`, `ACCESS_REQUEST_CHANGE`, `SOD_EXCEPTION_CHANGE`, `SOD_CONFLICT_DETECTED`,
  `RECERTIFICATION_CHANGE`, `ORGANISATION_CHANGE`, `RESPONSIBLE_CHANGE`, `RESPONSIBLE_LOST`, `DORMANT_LINK_CHANGE`,
  `LIFECYCLE_TIME_ZONE_CHANGE`); die Liste ist abschließend.
- c) `objectRef` benennt, worauf sich die Aktion bezieht: `kind = OBJECT` für Objekte und Relationen (`typeId`, `id`,
  `version`), `PROVISIONING_ORDER` für einen Provisionierungsauftrag (`id` = Auftragskennung), `MAPPING` für eine
  Abbildungsdefinition (`id`, `version`), `RETENTION_RUN` für einen Lauf des Aufbewahrungsverfahrens,
  `RECALCULATION_JOB` für einen Recalculation-Auftrag, `ALLOWLIST` für die Allowlist der Freigeber-Schlüssel (`id` =
  `tenantId`, `version` des übernommenen Stands, SPEC-185, SPEC-336), `IDENTITY_LIFECYCLE` für den Lebenszyklus einer
  Identität (`id` = Kennung der Identität, `version` = Version des Datensatzes, SPEC-224), `PSEUDONYMIZATION_RUN` für
  einen Lauf der Pseudonymisierung (`id` = `runId`, SPEC-241), `PSEUDONYM_KEY` für einen Pseudonymisierungsschlüssel
  (`id` = `keyId`, SPEC-236 Nr. 4) und `AUDIT_CHAIN` für die Kette eines Mandanten (`id` = `tenantId`, `version` =
  `sequence` des Prüfpunkts; `AUDIT_CHECKPOINT` und `AUDIT_RESTORE`), `SECURITY_POLICY` für eine TLS-Einstellung (`id` =
  Parameter) und `TENANT` für einen Mandanten (`id` = `tenantId`, `version` = Version des Mandantensatzes, SPEC-301 Nr.
  4); `ROLE_CHANGE_REQUEST`, `ROLE_ASSIGNMENT`, `ACCESS_REQUEST`, `SOD_EXCEPTION` und `RECERTIFICATION_CAMPAIGN` für die
  Datensätze der Governance (SPEC-314 Nr. 4); Ereignisse nach SPEC-341 Nr. 3 nutzen `OBJECT` mit der Kennung der
  Identität, Einheit bzw. Relationsinstanz, `LIFECYCLE_TIME_ZONE_CHANGE` `LIFECYCLE_SETTING` (`id` = `time-zone`).
  Aktionen ohne fachliches Objekt tragen so ebenfalls einen Objektbezug.
- d) `outcome` ist ein Wert der geschlossenen Menge `EXECUTED`, `REJECTED`, `VERIFIED`, `PERMANENT_FAILURE`,
  `QUARANTINED`, `RESUMED`, `DISCARDED`; er kennzeichnet, ob die Aktion ausgeführt oder abgelehnt wurde, bzw. bei
  Provisionierungsaufträgen deren Ergebnis.
- e) Abgelehnte Aktionen werden als Audit-Ereignis erfasst, wo das Lastenheft es verlangt (Versuch gegen ein bestehendes
  Audit-Ereignis, manipuliertes Regelpaket, nicht berechtigte Entscheidung über einen quarantänierten Auftrag,
  unzulässiges Aufheben einer Sicherheitssperre, die Abweisungen der Datumsbefehle (SPEC-227), die der Organisation,
  Verantwortlichen und Ruheeinträge (SPEC-341 Nr. 3) und die Abweisungen der Governance nach SPEC-314 Nr. 4 a)); übrige
  Ablehnungen protokolliert das Log ohne sensitive Payload (SPEC-128).
- f) Ein Audit-Ereignis trägt nur Kennungen und keine Klartext-Personendaten, keine Attributwerte, keine
  Zielantworttexte und keine Secrets. Es trägt auch kein Pseudonym; die Pseudonymisierung (SPEC-235) berührt den Inhalt
  der Kette deshalb nicht. Ausgenommen sind in `governance.before` und `governance.after` von `ROLE_CHANGE` die
  Berechtigungsnamen und Kennzeichen der Rollendefinition (SPEC-314 Nr. 4 c)); Name und Beschreibung einer Rolle, Werte
  von Erweiterungsattributen und Begründungen stehen nie im Ereignis.

**Sicherheitsrichtlinie.** `SECURITY_POLICY_RELAXED`: Die wirksame TLS-Einstellung weicht von der Voreinstellung ab,
lockernd oder verschärfend; der Name gilt für beide Richtungen, und welche vorliegt, nennen `previousValue` und
`newValue`. Der Akteur ist `actor { issuer = "system", principalId = "bootstrap" }` beim Start des Frameworks
(SPEC-267 Nr. 11 f)).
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

- a) Das Aufbewahrungsverfahren ist der einzige Pfad, der Ereignisse entfernt; es läuft je Mandant auf dessen Kette
  und überführt Ereignisse nach `AUDIT_ONLINE_RETENTION` (SPEC-191) unverändert ins Archiv,
- b) entfernt ausschließlich Ereignisse, deren Aufbewahrung im Archiv nach `AUDIT_ARCHIVE_RETENTION` (SPEC-192)
  abgelaufen ist, und nur als zusammenhängenden Anfang der Kette (maßgeblich ist die Position in der Kette, und die
  Frist rechnet ab dem Commit, mit dem das Ereignis angefügt wurde: ein abgelaufenes Ereignis hinter einem nicht
  abgelaufenen bleibt, bis auch das vorangehende abgelaufen ist),
- c) lässt alle übrigen unverändert und erfasst jeden Lauf als Ereignis `AUDIT_RETENTION` (Zeitpunkt, Anzahl und
  Zeitbereich der überführten und der entfernten Ereignisse, Hash des letzten entfernten Ereignisses, keine Inhalte) und
  erzeugt den Prüfpunkt der Kette (Manipulationserkennung, SPEC-222).
- d) Jede andere Entfernung wird mit `AUDIT_EVENT_IMMUTABLE` abgelehnt, auch für ein Ereignis mit abgelaufener
  Aufbewahrung.
- e) Bei einem Mandanten in `DELETED` (SPEC-301 Nr. 5) gilt: Ist die Aufbewahrung jedes Ereignisses der Kette
  abgelaufen, entfernt der Lauf die gesamte Kette mit ihren Prüfpunkten, ohne `AUDIT_RETENTION` und ohne Prüfpunkt und
  ohne Signaturschlüssel. Mit diesem Lauf läuft die Aufbewahrung der Kette ab, und der Betreiber darf die Schlüssel
  der Prüfpunkte vernichten (SPEC-222 Nr. 6 b)). Jeder frühere Lauf bei diesem Mandanten verfährt nach a) bis d).

**Manipulationserkennung.** Je Mandant gibt es genau eine Kette mit eigener Kettenwurzel (`previousHash` des ersten
Ereignisses ist der Hash der Mandantenkennung `tenantId`); die Ketten der Mandanten sind voneinander unabhängig.

- a) Jedes Ereignis trägt den Hash seines Vorgängers (`previousHash`) und einen eigenen Hash über seinen kanonischen
  Inhalt und `previousHash` (`eventHash`); das Hashverfahren ist `AUDIT_CHAIN_HASH` (SPEC-249).
- b) Ereignis und Kettenglied werden in derselben Transaktion wie die Mutation in die gemeinsame transaktionale
  Datenbank der Installation geschrieben (SPEC-122); das Anfügen ist der letzte Schritt der Transaktion, in dem der
  Kettenkopf des Mandanten bis zum Commit gesperrt wird, und die Reihenfolge der Kette ist die Reihenfolge der
  Commits dieses Mandanten. Appends verschiedener Mandanten warten nicht aufeinander.
- c) Das Aufbewahrungsverfahren erzeugt in derselben Transaktion wie die Entfernung einen Prüfpunkt, dessen Anker der
  Hash des letzten entfernten Ereignisses ist; die verbleibenden Ereignisse bleiben prüfbar, jede andere Entfernung hat
  keinen solchen Prüfpunkt und wird erkannt.
- d) Prüfpunkte, Prüfoperation, Restore und die Schlüssel der Prüfpunkte je Mandant legt SPEC-222 fest.
- e) Restrisiko: Ereignisse nach dem jüngsten Prüfpunkt sind gegen einen Angreifer mit Schreibzugriff auf den Speicher
  nicht geschützt (Neuberechnung oder Abschneiden des Kettenendes bleibt bis zum nächsten Prüfpunkt unerkannt); es ist
  in THR-003 ausgewiesen.
- f) Die Serialisierung der Appends je Mandant geht in die Leistungsmessung ein (SPEC-203 Nr. 1 und Nr. 2).

### SPEC-222 — Audit-Kette: Prüfpunkte, Prüfoperation, Restore und Schlüssel
Technische Ausführung von
[LH-QA-13](lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), des Restore nach
[LH-QA-08](lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) und von
[LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit); Ereignis und Kette: SPEC-123. Kette,
Prüfpunkte, Prüfoperation, Restore und Schlüssel der Prüfpunkte gelten je Mandant (SPEC-300 Nr. 4).
1. **Ablageort und Schreiber:** Ereignisse und Prüfpunkte liegen in derselben Audit-Datenhaltung, der gemeinsamen
   transaktionalen Datenbank der Installation (SPEC-122), und werden gemeinsam gesichert und wiederhergestellt; nur die
   Signaturschlüssel der Mandanten liegen außerhalb.
   - a) Jeder Schreiber hängt sein Ereignis in der Transaktion an, in der er seinen Zustand ändert, und sperrt dafür den
     Kettenkopf seines Mandanten bis zum Commit.
   - b) Die Schreiber sind abschließend: Mutationen von Objekten und Relationen, Rückschreibungen der Recalculation und
     `RECALCULATION_DECISION`, `PROVISIONING_RESULT` und `PROVISIONING_DECISION`, `MAPPING_CHANGE`, `DRIFT_DETECTED` und
     `DRIFT_REPORTED`, die Freigabe von Regelpaketen, `ALLOWLIST_CHANGE`, `LIFECYCLE_CHANGE`, `REIDENTIFICATION`,
     `PSEUDONYMIZATION_RUN`, `PSEUDONYM_KEY_CHANGE`, die als Ereignis erfassten Ablehnungen (SPEC-123),
     `AUDIT_RETENTION`, `AUDIT_CHECKPOINT`, `AUDIT_RESTORE`, `TENANT_CHANGE`, `ROLE_CHANGE`, `ROLE_ASSIGNMENT_CHANGE`,
     `ACCESS_REQUEST_CHANGE`, `SOD_EXCEPTION_CHANGE`, `SOD_CONFLICT_DETECTED`, `RECERTIFICATION_CHANGE` und
     `SECURITY_POLICY_RELAXED` (der Start des Frameworks, SPEC-267 Nr. 11 f)).
   - c) Eine Aufteilung der Komponenten auf Services (SPEC-122) löst den Append nie aus der Transaktion des Schreibers:
     Jeder Dienst schreibt in dieselbe Datenbank.
2. **Prüfpunkt:**
   `AuditCheckpoint { tenantId, sequence, headAuditId, headHash, anchorHash, signedAt, keyId, gap?, signature }`.
   - a) `sequence` steigt je Mandant lückenlos ab 1; `headAuditId` und `headHash` bezeichnen das jüngste Ereignis
     der Kette zum Zeitpunkt der Erzeugung.
   - b) `anchorHash` ist der Hash des Vorgängers des ersten noch vorhandenen Ereignisses: die Kettenwurzel, solange
     nichts entfernt wurde, nach einem Lauf des Aufbewahrungsverfahrens der Hash des letzten entfernten Ereignisses, und
     jeder spätere Prüfpunkt schreibt den Anker des vorigen fort, bis ein weiterer Lauf ihn verschiebt.
   - c) `gap?` steht nur im ersten Prüfpunkt nach einem Restore (Nr. 5). Die Signatur nach `AUDIT_CHAIN_SIGNATURE`
     (SPEC-207) deckt alle Felder außer `signature`. `keyId` nennt einen Schlüssel des Mandanten `tenantId` des
     Prüfpunkts (Nr. 6); der Prüfpunkt eines Mandanten wird nie mit dem Schlüssel eines anderen signiert.
   - d) Erzeugung: Kettenkopf sperren, Kopf lesen, signieren, Prüfpunkt speichern und das Ereignis `AUDIT_CHECKPOINT`
     anfügen; die Erzeugung eines Prüfpunkts ist damit selbst eine Audit-Aktion.
   - e) Das Framework meldet jeden Prüfpunkt zusätzlich über die Metrik `blf.audit.checkpoint` (Attribute `tenant_id`
     und `sequence`, keine Ereignisinhalte; SPEC-130, SPEC-132); diese Meldung liegt außerhalb der Audit-Datenhaltung
     und ist die Quelle
     für `lastKnownSequence` (Nr. 4).
3. **Zeitpunkt und Signaturausfall:** Ein Prüfpunkt je Mandant entsteht im Abstand `AUDIT_CHAIN_SIGNING_INTERVAL`
   (SPEC-193, höchstens 24 h), bei jedem Lauf des Aufbewahrungsverfahrens und nach einem Restore. Fällt die Signatur zum
   Fälligkeitszeitpunkt aus (Schlüssel nicht erreichbar), laufen die Appends weiter; das Framework wiederholt die
   Signatur im Abstand `AUDIT_CHECKPOINT_RETRY` (SPEC-223), bis sie gelingt, meldet den Ausfall als Befund und über die
   Metrik `blf.audit.checkpoint.age` (Sekunden seit dem jüngsten Prüfpunkt, Attribut `tenant_id`; Alarm bei
   Überschreiten des Intervalls), und der nachgeholte Prüfpunkt deckt das Fenster ab, das die Prüfung als
   `CHECKPOINT_OVERDUE` ausweist. Nicht erreichbar ist auch der Schlüssel eines Mandanten, den der Betreiber noch nicht
   angelegt hat (Nr. 6 b)); die Schlüssel anderer Mandanten ersetzen ihn nie.
   Ein Lauf des Aufbewahrungsverfahrens entfernt bei nicht erreichbarem Schlüssel nichts und endet mit dem Befund
   `CHECKPOINT_SIGNING_UNAVAILABLE`.
   Bei einem Mandanten in `DELETED` entsteht der letzte Prüfpunkt mit dem Löschlauf (SPEC-301 Nr. 5 c)); danach gibt es
   keinen Prüfpunkt im Abstand `AUDIT_CHAIN_SIGNING_INTERVAL` und keine Metrik `blf.audit.checkpoint.age` mehr, nur noch
   die Prüfpunkte der Läufe des Aufbewahrungsverfahrens.
4. **Prüfoperation:** `AuditVerifier.verifyChain(tenantId, lastKnownSequence?): ChainVerification` mit
   `ChainVerification` und `Finding`:

   ```text
   ChainVerification {
     tenantId, result: OK | FINDINGS, checkedFromAuditId, checkedToAuditId, unprotectedFromAuditId, findings[]
   }

   Finding {
     code, severity: MANIPULATION | NOTICE, sequence?, auditId?, windowFrom?, windowTo?
   }
   ```

   - a) Auslöser: auf Anforderung des Betreibers (`make audit-chain-verify`), nach jedem Lauf des
     Aufbewahrungsverfahrens (durch das Verfahren nach dem Commit) und nach jedem Restore (Nr. 5). Das Gate prüft die
     Kette jedes Mandanten und weist jeden Befund mit seiner `tenantId` aus; ein Befund `MANIPULATION` in einem
     Mandanten ergibt Exit 1 für den Lauf (g)).
   - b) Die Prüfung läuft offline gegen die öffentlichen Schlüssel des Mandanten (Nr. 6) und umfasst Online-Speicher
     und Archiv; ein Schlüssel eines anderen Mandanten gilt nicht. Sie verifiziert die Hashes ab dem `anchorHash` des
     jüngsten Prüfpunkts bis zum Kettenkopf, prüft jeden Prüfpunkt, dessen `headAuditId` noch vorhanden ist, gegen
     `headHash` und die Position in der Kette, prüft von allen Prüfpunkten Signatur und `keyId` und fordert eine
     lückenlose `sequence`; Prüfpunkte, deren Kopf bereits durch das Aufbewahrungsverfahren entfernt ist, werden nur
     auf Signatur und `sequence` geprüft. Sie läuft für einen Mandanten in `DELETED` unverändert, solange seine Kette
     besteht.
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
     Befund `MANIPULATION`, 2 bei nicht ausführbarer Prüfung (Datenhaltung nicht lesbar oder Schlüsselbestand eines
     Mandanten nicht geladen).
   - h) `CHECKPOINT_KEY_UNKNOWN` bedeutet, dass die `keyId` eines Prüfpunkts im geladenen Schlüsselbestand des Mandanten
     fehlt, auch wenn der Bestand eines anderen Mandanten sie führt. Führt der Bestand des Mandanten dieselbe `keyId`
     mit anderem Schlüssel, ist die Signatur des Prüfpunkts ungültig (`CHECKPOINT_SIGNATURE_INVALID`). Ein Prüfpunkt,
     den der Schlüssel eines anderen Mandanten signiert hat, wird so in jedem Fall als `MANIPULATION` des Mandanten
     ausgewiesen, in dessen Kette er steht.
5. **Restore:** Nach der Wiederherstellung der Datenhaltung und bevor die Installation Schreibzugriffe annimmt, führt
   das Framework für jeden Mandanten des wiederhergestellten Mandantensatzes (aufsteigend nach `tenantId`,
   SPEC-301 Nr. 7) `AuditRecovery.recordRestore(tenantId, lastKnownSequence?)` aus; `lastKnownSequence` nennt der
   Betreiber je Mandant:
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
6. **Schlüssel:** Besetzung, Rotation, Widerruf, Kompromittierungsmeldung und Vernichtung der Signaturschlüssel
   verantwortet der Betreiber der Installation (SPEC-202 Nr. 6). Jeder Mandant hat eigene Schlüssel: Der
   Signaturschlüssel, mit dem das Framework den Prüfpunkt erzeugt, und der Verifikationsschlüssel, mit dem die Prüfung
   ihn verifiziert, gehören genau einem Mandanten; zwei Mandanten teilen kein Schlüsselpaar, und `keyId` ist je
   Mandant eindeutig. Das Framework signiert den Prüfpunkt eines Mandanten nur mit dessen Signaturschlüssel, und die
   Prüfung verifiziert nur mit dem Schlüsselbestand dieses Mandanten (Nr. 4 b)). Die privaten Schlüssel liegen
   außerhalb der Audit-Datenhaltung (SPEC-207); wie sie verwahrt sind, legt das Framework nicht fest.
   - a) Der Schlüsselbestand eines Mandanten führt
     `AuditSigningKey { tenantId, keyId, algorithm, publicKey, validFrom, validUntil?, revokedAt?, compromisedFrom? }`
     (`algorithm` ist `ED25519` oder `ECDSA_P256`, SPEC-207; ein anderes Verfahren ist eine Änderung dieser
     Spezifikation, und ein Wechsel des Verfahrens ist ein neuer Schlüssel neben den alten); mehrere Schlüssel gelten
     nebeneinander, ein neuer ab dem nächsten Prüfpunkt, und der Schlüsselbestand hält die öffentlichen Schlüssel aller
     `keyId` bis zum Ablauf der Aufbewahrung der betroffenen Ereignisse (SPEC-207). Ein widerrufener Schlüssel
     (`revokedAt`) signiert nicht mehr; seine früheren Prüfpunkte bleiben gültig. Bei Kompromittierung setzt der
     Betreiber `compromisedFrom`, das Framework erzeugt unverzüglich mit einem neuen Schlüssel desselben Mandanten einen
     Prüfpunkt, und die Prüfoperation weist Prüfpunkte, die der kompromittierte Schlüssel ab `compromisedFrom`
     signiert hat, als `KEY_COMPROMISED_WINDOW` aus: Die Ereignisse zwischen dem letzten Prüfpunkt vor
     `compromisedFrom` und dem neuen Prüfpunkt gelten als nicht geschützt (THR-003). Die Kompromittierung des
     Schlüssels eines Mandanten berührt die Ketten der übrigen Mandanten nicht.
   - b) **Anlegen und Löschen eines Mandanten:** Der Betreiber legt den ersten Signaturschlüssel eines Mandanten mit
     dessen Anlage an (SPEC-301 Nr. 2); bis dahin gilt das Signieren als nicht erreichbar (Nr. 3). Beim Löschen
     (SPEC-301 Nr. 5) wird weder der Signaturschlüssel noch der Verifikationsschlüssel des Mandanten vernichtet: Der
     Signaturschlüssel bleibt, weil das Aufbewahrungsverfahren weiter Prüfpunkte der Kette erzeugt, der
     Verifikationsschlüssel (alle `keyId`), weil die Prüfung die aufbewahrten Ereignisse weiter verifiziert. Der
     Betreiber vernichtet beide erst nach dem Ablauf der Aufbewahrung der Kette, das heißt nach dem Lauf des
     Aufbewahrungsverfahrens, der ihre letzten Ereignisse entfernt hat (SPEC-123 e)); ohne `AUDIT_ARCHIVE_RETENTION`
     (SPEC-192) läuft sie nicht ab, und die Schlüssel bleiben. Die Pseudonymisierungsschlüssel des Mandanten
     (SPEC-236 Nr. 3) vernichtet der Betreiber dagegen nach `DELETED` (SPEC-301 Nr. 5 e)).
7. **Sicherheitsannahme:** Die Erkennbarkeit gilt nur, wenn Signaturschlüssel und Verifikation dem Administrator der
   Datenhaltung entzogen sind; wer Datenhaltung, Schlüssel und Verifikation zugleich beherrscht, kann Kette und
   Prüfpunkte neu berechnen und signieren (THR-003). Das gilt je Mandant: Wer die Schlüssel eines Mandanten
   beherrscht, kann nur dessen Kette neu berechnen und signieren.

### SPEC-124 — Prozessinstanz

```text
ProcessInstance {
  tenantId, instanceId, definitionId, definitionVersion, triggerEventId, status, correlationId, currentStep
}
```

`status` ist eine geschlossene Menge (SPEC-121 Nr. 1): `RUNNING`, `COMPLETED`, `FAILED`; zulässig sind nur
`RUNNING → COMPLETED` und `RUNNING → FAILED`, beide Endzustände sind terminal. Wiederholungen und Timeouts nach
Retry-/Timeout-Policy (SPEC-005) laufen innerhalb von `RUNNING`; erschöpfte Policy oder Timeout führt nach `FAILED`. Je
Mandant und `(definitionId, triggerEventId)` entsteht genau eine Instanz; ein doppelt zugestelltes Ereignis legt keine
zweite an.
Nach einem Absturz wird die Instanz aus `currentStep` und dem persistierten Zustand fortgesetzt. Eine Erweiterung der
Statusmenge erfordert eine Änderung dieser Spezifikation.

### SPEC-125 — Relationen und Löschen
`RelationInstance { tenantId, relationId, relationTypeId, sourceId, targetId, version }` mit eigener Identität:
`relationId` ist
die Kennung der Instanz, `relationTypeId` die Kennung ihrer Deklaration, die die Typregistrierung und das
Persistenzschema `relationId` nennen (SPEC-253 Nr. 2, SPEC-256 Nr. 3).

- a) Eine Relation wird nur gespeichert, wenn die Kardinalität der veröffentlichten `relationDefinitions` eingehalten
  ist und das Ziel im Mandanten der Relation existiert (ein Objekt eines anderen Mandanten gilt als nicht existent);
  sonst wird die Änderung vollständig mit `RELATION_INVALID` abgelehnt, und weder Relation
  noch Outbox-Ereignis entstehen.
- b) Löschen folgt Restrict: `delete(objectId, expectedVersion)` wird mit `OBJECT_REFERENCED` abgelehnt, solange
  mindestens eine eingehende Referenz besteht; ein kaskadierendes Löschen gibt es nicht. Ausgenommen sind die Relationen
  `identity_manager` und `identity_responsible`, deren Deklaration das Entfernen beim Löschen des Ziels festlegt
  (SPEC-253 Nr. 10 d)): Sie hindern nicht, und dieselbe Transaktion entfernt sie mit Audit-Ereignis und
  `RelationChanged.v2` (SPEC-337 Nr. 7). Andernfalls ist das Objekt nach der Löschung nicht mehr lesbar, und
  Audit-Ereignis (SPEC-123) und Outbox-Eintrag werden atomar mit der Löschung gespeichert.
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
  `{ tenantId, objectId, deletedAt }` (ohne Attributwerte) in das Löschprotokoll des Mandanten, das das Framework
  zusätzlich über den Driven Port `DeletionLogArchive` an einen Ablageort außerhalb der wiederherzustellenden
  Datenhaltung schreibt (append-only, vom Backup der Datenhaltung unabhängig): `append(entry)` nach dem Commit,
  mindestens einmal und idempotent je `(tenantId, objectId)`, und `list(tenantId, since)` liefert die Einträge eines
  Mandanten ab einem Zeitpunkt für g). Die Löschung eines Mandanten schreibt den Eintrag `{ tenantId, deletedAt }`
  ohne `objectId` (SPEC-301 Nr. 5 c)).
- g) Nach einem Restore und vor der Annahme von Schreibzugriffen (SPEC-222 Nr. 5) wendet das Framework je Mandant jede
  Löschung seines Löschprotokolls an, deren Objekt im wiederhergestellten Stand noch vorhanden ist, mit demselben Umfang
  (Objekt, Versionshistorie, Attributwerte in nicht abgeschlossenen Ereignissen und Aufträgen, Tresoreinträge,
  Begründungen und offene Zugriffsanfragen nach h)); ein Eintrag, dessen Objekt nicht mehr vorhanden ist, bleibt ohne
  Wirkung.
- h) Das Löschen einer Identität verlangt, dass keine Zuweisung an sie `ACTIVE` ist (die Relation `role_assignment` ist
  eine eingehende Referenz, `OBJECT_REFERENCED`). Dieselbe Transaktion beendet noch nicht begonnene Zuweisungen
  (`LIFECYCLE`) und entfernt `justification` und `rejection.reason` der Zugriffsanfragen mit ihr als Begünstigter und
  die `justification` ihrer Funktionstrennungsausnahmen (SPEC-309 Nr. 6, SPEC-310 Nr. 8). Ebenso setzt sie jede offene
  Zugriffsanfrage mit ihr als Begünstigter auf `FAILED` (SPEC-310 Nr. 6 d)) und entfernt ihre Datensätze der
  Organisation, der Dienstidentitäten und der ruhenden Beziehungen (SPEC-341 Nr. 7); `justification` einer beendeten
  Ausnahme wird dabei wie die einer gültigen entfernt.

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

**Mandantengrenze.** Die Policy entscheidet im Mandanten des Aufrufs (SPEC-300 Nr. 3); Berechtigungen und
Festlegungen eines Mandanten gelten nur dort. Ein Objekt eines anderen Mandanten wird wie eine nicht vorhandene
Kennung beantwortet (SPEC-300 Nr. 6): Die Prüfung auf Typebene nach dem vorigen Absatz läuft im Mandanten des Aufrufs,
und weder Code noch Text unterscheiden, ob die Kennung in einem anderen Mandanten vorkommt.

Bezug: [LH-QA-07](lastenheft.md#lh-qa-07--berechtigungsisolation) (Berechtigungsisolation): Deny-by-default gilt für
Lesen und Schreiben, die Isolation zwischen Mandanten steht in SPEC-300; die Negativtests sind SEC-01, SEC-12 und
SEC-31 (SPEC-057) sowie E2E-006, E2E-010 und E2E-020 (SPEC-085).

## 3. Defaults und Konstanten

| ID | Konstante | Default | Zweck |
|---|---|---|---|
| `SPEC-006` | `MAX_EXPRESSION_DEPTH` | 32 | Ressourcenbegrenzung; einzige Stelle des Standardwerts für `maxDepth` (SPEC-043); Überschreitung: `EVALUATION_BUDGET_EXCEEDED` (SPEC-047) |
| `SPEC-007` | `MAX_RECALC_ATTEMPTS` | 8 | Begrenzte Wiederholungen; nach Erschöpfung geht der Auftrag in Quarantäne mit `RECALCULATION_ATTEMPTS_EXHAUSTED` (SPEC-120, SPEC-119 Nr. 1) |
| `SPEC-008` | `SCHEMA_STATUS` | `DRAFT/PUBLISHED/RETIRED` | Lifecycle-Status (SPEC-002, SPEC-027); Übergänge nur vorwärts `DRAFT → PUBLISHED → RETIRED`; `DRAFT` gilt nur für Regelpakete (SPEC-027); ein Snapshot trägt keinen Status (SPEC-002) |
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
| `SPEC-185` | `RULE_PACKAGE_SIGNATURE` | Anm. 2 | Nachweis von Freigabe und Herkunft eines Regelpakets vor Aktivierung (Gültigkeit und Widerruf) und beim Laden (Digest und Signatur, SPEC-041, SPEC-027, SPEC-044); die Allowlist gilt je Mandant (SPEC-300 Nr. 9 a)), ihre Besetzung verantwortet der Security Officer des Mandanten (SPEC-202 Nr. 12); jede Änderung der Allowlist wird beim Übernehmen als `ALLOWLIST_CHANGE` auditiert (SPEC-123, SPEC-336) |
| `SPEC-188` | `PERF_TEST_ENVIRONMENT` | CI-Runner mit 4 vCPU und 16 GB Arbeitsspeicher, eine Instanz der Testdatenbank (SPEC-086) als Container mit Digest; der Lastgenerator läuft als eigener Container mit fester Zuteilung von 1 vCPU, Anwendung und Datenbankinstanz teilen die übrigen 3 vCPU | Umgebung der Leistungs- und Skalierungsmessung (SPEC-203) |
| `SPEC-189` | `PERF_LOAD_PROFILE` | 1.000.000 Objekte zu je 10 Attributen; 90 % Lesen und 10 % Schreiben; 100 Requests/s über 15 min nach Cache-Warmup; Zugriffe gleichverteilt über alle Objekte; jede zehnte Mutation erzeugt einen Provisionierungsauftrag | Lastprofil der Leistungsmessung (SPEC-203); die Zielwerte stehen in [LH-QA-05](lastenheft.md#lh-qa-05--api-performance) |
| `SPEC-284` | `API_READ_P95_MS` | 200 ms | Zielwert des 95. Perzentils der Antwortzeit einer Einzelobjekt-Leseoperation (`GET /v1/objects/{id}`, SPEC-215) im Lastprofil `PERF_LOAD_PROFILE`; ein Messwert ab diesem Wert ist `FAIL` (SPEC-203 Nr. 1) |
| `SPEC-285` | `API_MUTATION_P95_MS` | 500 ms | Zielwert des 95. Perzentils der Antwortzeit einer Einzelobjekt-Mutation (`PATCH /v1/objects/{id}` mit `If-Match`, SPEC-018) im Lastprofil `PERF_LOAD_PROFILE`; ein Messwert ab diesem Wert ist `FAIL` (SPEC-203 Nr. 1) |
| `SPEC-190` | `SCALING_MIN_SPEEDUP` | 1,6 bei zwei Workern gegenüber einem Worker (80 % Effizienz); Median aus 5 Läufen; 10.000 Recalculation-Jobs; mit aktiver Audit-Kette | Mindest-Beschleunigung der Skalierungsmessung (SPEC-203); gilt nur für parallelisierbare Aufträge ([LH-QA-06](lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)) |
| `SPEC-191` | `AUDIT_ONLINE_RETENTION` | 12 Monate | Aufbewahrung eines Audit-Ereignisses im Online-Speicher, danach Überführung ins Archiv (SPEC-123) |
| `SPEC-192` | `AUDIT_ARCHIVE_RETENTION` | Die regulatorische Frist ab Erfassung des Ereignisses, mindestens `AUDIT_ONLINE_RETENTION`, je Installation benannt und für jeden Mandanten gültig (SPEC-300 Nr. 9 c)); ohne Angabe entfernt das Aufbewahrungsverfahren nichts aus dem Archiv; ein Wert unter `AUDIT_ONLINE_RETENTION` wird bei der Konfigurationsprüfung mit `AUDIT_CONFIGURATION_INVALID` abgewiesen | Aufbewahrung im Archiv, danach Entfernung durch das Aufbewahrungsverfahren (SPEC-123) |
| `SPEC-193` | `AUDIT_CHAIN_SIGNING_INTERVAL` | 24 h; konfigurierbar bis höchstens 24 h, ein größerer Wert wird bei der Konfigurationsprüfung mit `AUDIT_CONFIGURATION_INVALID` abgewiesen | Abstand, in dem ein Prüfpunkt mit signiertem Kettenkopf der Audit-Hash-Kette entsteht, zusätzlich zu jedem Lauf des Aufbewahrungsverfahrens und nach einem Restore (SPEC-222); die Obergrenze folgt aus „mindestens täglich“ in [LH-QA-13](lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) |
| `SPEC-194` | `EXCEPTION_MAX_DURATION` | 90 Tage, einmal um höchstens 90 Tage verlängerbar; bei einer Ausnahme zu einem Befund mittlerer Schwere (SPEC-195) 30 Tage, einmal um höchstens 30 Tage verlängerbar | Höchste Gültigkeit einer Ausnahme oder Risikoakzeptanz (SPEC-056, SPEC-071, SPEC-202) |
| `SPEC-195` | `VULN_BLOCK_THRESHOLD` | Anm. 3 | Freigabeschwelle der Schwachstellenprüfung (SPEC-070, SPEC-073) |
| `SPEC-196` | `LICENSE_POLICY` | Erlaubt: Apache-2.0, MIT, BSD-2-Clause, BSD-3-Clause, EPL-2.0, MPL-2.0; verboten: AGPL, SSPL, GPL ohne Classpath-Ausnahme; jede andere Lizenz wird zur manuellen Klärung markiert | Lizenzpolitik der Lizenzprüfung (SPEC-070, SPEC-073). Geltungsbereich: die Bestandteile jedes veröffentlichten Artefakts und jedes Images, das der Build des Projekts erzeugt (das Projekt veröffentlicht keine Container-Images), und die Referenzanwendung mit den Werkzeugen ihres Migrationsschritts (SPEC-282, SPEC-283 Nr. 1); für ein Werkzeug, das der Build nur aufruft und das in keinem ausgelieferten Artefakt liegt (der Generator der Referenzanwendung), zählt dessen eigene Lizenz, nicht die seiner Bestandteile. Nicht blockierend, auch ohne manuelle Klärung, ist die Lizenz einer Testinstanz, die nur im Testlauf als eigener Prozess läuft, nur über ihr Netzprotokoll angesprochen wird, in keinem veröffentlichten Artefakt und keinem Image des Builds liegt, nicht als Bibliothek eingebunden und vom Projekt nicht weitergegeben (veröffentlicht oder mitgeliefert) wird; der Lizenzbericht weist sie mit ihrer Lizenz aus. Das gilt auch in den Läufen der Referenzanwendung; ihre Abhängigkeiten, Werkzeuge und ihr Identity Provider (SPEC-335) bleiben im Geltungsbereich. Ebenso nicht blockierend, auch ohne manuelle Klärung, sind in einem Image des Builds die Betriebssystempakete eines per Digest gepinnten Basis-Images, die der Build unverändert lässt: Pakete der Paketverwaltung der Distribution, deren Name und Version denen im Basis-Image gleichen; der Lizenzbericht weist sie mit ihrer Lizenz aus. Vom Build hinzugefügte oder geänderte Pakete und alles außerhalb der Paketverwaltung, etwa die Laufzeitumgebung der JVM, bleiben im Geltungsbereich |
| `SPEC-197` | `SUPPLY_CHAIN_REEVALUATION` | Täglich neue Bewertung der veröffentlichten SBOMs gegen den aktuellen Advisory-Stand; bei einem Advisory der Schwere kritisch erscheint binnen 7 Tagen ein Release mit Korrektur | Nachbewertung bereits veröffentlichter Releases (SPEC-115) |
| `SPEC-198` | `SIGNING_TRUST_ANCHOR` | Die Identität des Build-Workflows per OIDC (Sigstore): Aussteller und Kennung des Release-Workflows | Vertrauensanker der Release-Attestation und Release-Signatur (SPEC-072, SPEC-168); die Prüfpunkte der Audit-Kette nutzen ihn nicht (SPEC-207) |
| `SPEC-199` | `SUPPORTED_RUNTIMES` | Die zwei jüngsten JDK-LTS-Versionen (die konkreten Versionen nennt die Harness-Konfiguration); Kotlin: die aktuelle und die vorherige Minor-Version | Unterstützte Laufzeit- und Sprachversionen ([LH-RB-01](lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle)); Build und Konformitätstest laufen gegen jede (Laufzeitmatrix in SPEC-064) |
| `SPEC-200` | `VERSIONING_POLICY` | SemVer 2.0; vor 1.0 dürfen Minor-Versionen brechen, dokumentiert mit Migrationsnotiz; ab 1.0 blockiert der API-Diff jeden Bruch in Minor und Patch; geforderte Anhebung bei einem Bruch: vor 1.0 mindestens Minor, ab 1.0 Major; ohne Bruch genügt Patch; BLF und IAM werden getrennt versioniert, und `open-iam-bom` nennt die kompatible BLF-Versionsspanne | Versionierungs- und Kompatibilitätspolitik (SPEC-063, SPEC-079, SPEC-103) |
| `SPEC-201` | `MAVEN_PUBLICATION` | Group-ID `io.github.pt9912.openiam`; Basispaket gleich der Group-ID; Veröffentlichung ausschließlich in ein öffentliches Maven-Repository bei Cloudsmith im Open-Source-Plan, nicht über Maven Central, signiert nach SPEC-168; Endpunkt zum Hochladen `https://maven.cloudsmith.io/<workspace>/<repository>/`, Adresse für Verbraucher `https://dl.cloudsmith.io/public/<workspace>/<repository>/maven/`; Workspace und Repository nennt die Release-Dokumentation; die Repository-Einstellung „Replace packages by default“ bleibt aus | Koordinaten und Veröffentlichungsweg (SPEC-062, SPEC-065, SPEC-107, SPEC-108); die Abhängigkeiten des Builds bezieht der Build aus ihren Repositorys, etwa Runner und Treiber des Migrationsschritts der Referenzanwendung aus Maven Central (SPEC-282); das Typmodul der Anwendung trägt eigene Koordinaten, nicht diese Group-ID (SPEC-253 Nr. 1) |
| `SPEC-207` | `AUDIT_CHAIN_SIGNATURE` | Losgelöste Signatur (Ed25519 oder ECDSA P-256, je Schlüssel als `algorithm` im Schlüsselbestand geführt, SPEC-222 Nr. 6) des Prüfpunkts der Audit-Kette; je Mandant eigene Schlüssel (SPEC-222 Nr. 6): privater Schlüssel des Mandanten außerhalb der Audit-Datenhaltung, öffentlicher Schlüssel im Schlüsselbestand des Mandanten in der Konfiguration der Installation; Prüfung offline, ohne Netz | Signatur der Prüfpunkte nach SPEC-222, getrennt vom Release-Verfahren (SPEC-168); Besetzung, Rotation, Widerruf und Kompromittierung der Schlüssel verantwortet der Betreiber der Installation (SPEC-202 Nr. 6, SPEC-222 Nr. 6); mehrere Schlüssel gelten nebeneinander, ein neuer gilt ab dem nächsten Prüfpunkt, die Prüfpunkte nennen `keyId`, und der Schlüsselbestand hält die öffentlichen Schlüssel aller `keyId` bis zum Ablauf der Aufbewahrung der betroffenen Ereignisse; ein Schlüssel gehört genau einem Mandanten und bleibt beim Löschen des Mandanten bis zum Ablauf der Aufbewahrung seiner Ereignisse bestehen (SPEC-222 Nr. 6 b)) |
| `SPEC-223` | `AUDIT_CHECKPOINT_RETRY` | 60 s | Abstand der Wiederholung einer ausgefallenen Prüfpunkt-Signatur, bis sie gelingt (SPEC-222 Nr. 3) |
| `SPEC-211` | `WAL_ARCHIVE_TIMEOUT` | 60 s | Höchstabstand, nach dem die WAL-Archivierung der Persistenz das laufende Segment archiviert (Einstellung der Datenhaltung); Voraussetzung für das Recovery Point Objective von 5 Minuten (SPEC-203 Nr. 4) |
| `SPEC-229` | `LIFECYCLE_DELETION_PERIOD` | 90 Tage (ganze Tage, mindestens 1); je Installation konfigurierbar, gilt in jedem Mandanten | Löschfrist: Zeit zwischen dem Übergang nach `DISABLED` mit dem Grund `LEFT` und dem Sollzustand `DELETED` der verwalteten Konten (SPEC-224 Nr. 1, SPEC-226 Nr. 5); der Wert wird beim Übergang als `deletionDueAt` gespeichert; ein Wert unter 1 wird mit `LIFECYCLE_CONFIGURATION_INVALID` abgewiesen |
| `SPEC-230` | `LIFECYCLE_DUE_CHECK_INTERVAL` | 1 h | Abstand, in dem die Zeitsteuerung fällige Rückkehr-, Eintritts-, Austritts- und Wiedereintrittsdaten und Löschfristen prüft, zusätzlich zum Lauf beim Start (SPEC-226 Nr. 2) |
| `SPEC-231` | `LIFECYCLE_TIME_ZONE` | UTC; je Installation konfigurierbar (IANA-Zeitzone), für alle Mandanten gleich; eine unbekannte Zeitzone wird mit `LIFECYCLE_CONFIGURATION_INVALID` abgewiesen | Zeitzone der Kalendertage `returnDate`, `entryDate`, `exitDate` und `rejoinDate`; ein Datum wird zum Beginn seines Tages (bzw. `exitDate` zum Beginn des Folgetags) in dieser Zeitzone fällig (SPEC-224 Nr. 1, SPEC-339 Nr. 2); die Löschfrist rechnet unabhängig davon in Vielfachen von 24 Stunden |
| `SPEC-232` | `LIFECYCLE_DUE_BATCH_SIZE` | 500 | Höchstzahl fälliger Übergänge je Gruppe eines Laufs der Zeitsteuerung (SPEC-226 Nr. 2) |
| `SPEC-233` | `LIFECYCLE_POST_RESTORE_DELAY` | 24 h, fest und nicht konfigurierbar | Aufschub von `RETURN_DUE`, `ENTRY_DUE`, `REJOIN_DUE` und `DELETE_DUE` nach dem Abschluss eines Restore (SPEC-226 Nr. 6, [LH-FA-48](lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) e)) und von `DELETE_DUE` nach `RESUME` eines Mandanten (SPEC-301 Nr. 6) |
| `SPEC-243` | `PSEUDONYM_MAC` | HMAC-SHA-256 (RFC 2104), Ausgabe 256 Bit ungekürzt | Verfahren des stabilen Pseudonyms und des Suchschlüssels des Tresors (SPEC-237 Nr. 3 und Nr. 4); Abgleich: SPEC-251 Nr. 10 |
| `SPEC-244` | `PSEUDONYM_KEY_BITS` | 256 Bit je Schlüssel (`MAC` und `VAULT`), mindestens 128 Bit; ein Provider mit kürzeren Schlüsseln besteht die Port-Contract-Fixtures nicht (SPEC-078) | Länge der Pseudonymisierungsschlüssel (SPEC-236 Nr. 3); Abgleich: SPEC-251 Nr. 11 |
| `SPEC-245` | `PSEUDONYM_TOKEN_BITS` | 256 Bit Zufall (`randomBytes` des Ports `PseudonymKeyProvider`, SPEC-236 Nr. 1), als Base64url ohne Auffüllzeichen (43 Zeichen) | Token der rückführbaren Pseudonyme (SPEC-237 Nr. 4) |
| `SPEC-246` | `PSEUDONYM_VAULT_CIPHER` | AES-256-GCM, 96-Bit-IV zufällig je Siegelung, 128-Bit-Tag, zusätzliche authentisierte Daten `context` und `token`; höchstens 2^32 (4294967296) Siegelungen je Schlüssel, die der Provider zählt (jeder Aufruf von `seal`, auch ein zurückgerollter); danach verweigert `seal` mit `PSEUDONYMIZATION_UNAVAILABLE`, bis über den Port ein neuer `VAULT`-Schlüssel aktiviert wird | Siegelung der Tresoreinträge (SPEC-236 Nr. 2); Abgleich: SPEC-251 Nr. 12 |
| `SPEC-247` | `REIDENTIFICATION_GRANT_TTL` | 1 h; konfigurierbar von 1 Minute bis 24 Stunden, ein Wert außerhalb wird mit `PSEUDONYMIZATION_CONFIGURATION_INVALID` abgewiesen und die bisherige Konfiguration bleibt wirksam | Gültigkeit einer angeforderten bzw. freigegebenen Rückführung ab `requestedAt` bzw. `approvedAt` (SPEC-239 Nr. 3, SPEC-236 Nr. 6) |
| `SPEC-248` | `PSEUDONYM_REKEY_BATCH_SIZE` | 500 | Höchstzahl der Objekte bzw. Tresoreinträge je Transaktion eines Laufs der Pseudonymisierung (SPEC-241 Nr. 2) |
| `SPEC-259` | `SCHEMA_DIGEST` | SHA-256 (FIPS 180-4) über die kanonische Form; Versionskennung `sha256:` und 64 Hexziffern | Versionskennung eines Snapshots (SPEC-255 Nr. 2) und `persistenceSchemaDigest` (SPEC-256 Nr. 6); Abgleich: SPEC-251 Nr. 9 |
| `SPEC-262` | `IDENTIFIER_MAX_LENGTH` | 40 | Höchstlänge von `typeId`, `attributeId` und `relationId` (SPEC-253 Nr. 2); der CHECK eines `ENUM` `ck_a_<attributeId>` hat höchstens 45 Byte (SPEC-256 Nr. 10), ein aus Tabelle und Spalte gebildeter Fremdschlüsselname (`rel_<relationId>` und `target_id`, mit dem Präfix `fk_` 57 Byte, mit dem Suffix `_fkey` 59 Byte) höchstens 59 Byte, die Namen `fk_rel_<relationId>_source` und `fk_rel_<relationId>_target` (SPEC-256 Nr. 3) höchstens 54 Byte; beide bleiben unter der Bezeichnergrenze von 63 Byte, die der Dialekt des Adapters setzt (SPEC-256 Nr. 4) |
| `SPEC-263` | `PSEUDONYM_COLUMN_MAX_LENGTH` | 128 | Länge der Spalte `form` der Formtabelle (SPEC-256 Nr. 9); die Spalte eines pseudonymisierten Attributs ist `text` ohne `max_length` (SPEC-254); die längste Form `D1.<keyId>.<43 Zeichen>` hat höchstens 111 Zeichen (SPEC-235 Nr. 3, SPEC-236 Nr. 3, SPEC-243) |
| `SPEC-276` | `TRANSPORT_TLS_RSA_MIN_BITS` | 3000; einstellbar von 2048 bis 4096, global, je Zielsystem und je Verbindung ohne Zielsystem (SPEC-267 Nr. 11 c)); ein Wert außerhalb wird beim Start mit `TRANSPORT_CONFIGURATION_INVALID` abgewiesen, die Untergrenze 2048 unterschreitet kein Weg | Mindestlänge des RSA-Schlüssels im Endzertifikat der Gegenstelle jeder TLS-Verbindung des Systems (SPEC-267 Nr. 1 und Nr. 6); die Voreinstellung folgt BSI TR-02102-2 (Tabelle 14); jeder Wert ungleich 3000 ist eine ausgewiesene Abweichung, ein Wert unter 3000 eine Lockerung (SPEC-267 Nr. 11, SPEC-251 Nr. 23); die Signaturen der Zugriffstokens bleiben bei 3000 Bit (SPEC-091 Nr. 1) |
| `SPEC-277` | `TRANSPORT_TLS_CERT_PKCS1` | `ALLOW`; die zweite Ausprägung ist `DENY`; global, je Zielsystem und je Verbindung ohne Zielsystem (SPEC-267 Nr. 11 c)) | Ob `rsa_pkcs1_sha256`, `rsa_pkcs1_sha384` und `rsa_pkcs1_sha512` als Signaturen in Zertifikatsketten angenommen werden (SPEC-267 Nr. 5); `ALLOW` ist die bewusste, dokumentierte Abweichung der Voreinstellung (SPEC-251 Nr. 22), `DENY` folgt der Richtlinie und ist als Abweichung von der Voreinstellung ausgewiesen (SPEC-267 Nr. 11); ein anderer Wert wird beim Start mit `TRANSPORT_CONFIGURATION_INVALID` abgewiesen |
| `SPEC-293` | `TRANSPORT_TLS_REVOCATION_CHECK` | `REQUIRE`; die zweite Ausprägung ist `OFF`; einstellbar je Zielsystem und je Verbindung ohne Zielsystem (SPEC-267 Nr. 11 c)); ein globales `OFF` wird beim Start mit `TRANSPORT_CONFIGURATION_INVALID` abgewiesen (SPEC-267 Nr. 11 d)) | Ob der Trust-Manager den Rückrufstatus jedes Zertifikats im Pfad prüft (SPEC-267 Nr. 7 a)); `REQUIRE` folgt TR-02103 Abschnitt 8.5, `OFF` ist eine Lockerung nach SPEC-267 Nr. 11 mit Begründung, Audit-Ereignis und Eintrag in `tlsDeviations`, bei der die übrige Zertifikatsprüfung unverändert gilt (Abgleich: SPEC-251 Nr. 26); ein anderer Wert wird beim Start mit `TRANSPORT_CONFIGURATION_INVALID` abgewiesen |
| `SPEC-249` | `AUDIT_CHAIN_HASH` | SHA-256 (FIPS 180-4) über den kanonischen Inhalt eines Ereignisses und `previousHash`; die Kettenwurzel ist der SHA-256 der Mandantenkennung `tenantId` (UTF-8) | Hashverfahren der Audit-Kette (SPEC-123, SPEC-222); Abgleich: SPEC-251 Nr. 8 |
| `SPEC-305` | `TENANT_DELETION_PERIOD` | 30 Tage (ganze Tage, mindestens 1); je Installation konfigurierbar | Löschfrist eines Mandanten: Zeit zwischen dem Übergang nach `DELETION_PENDING` und der Fälligkeit des Löschlaufs (SPEC-301 Nr. 1 c) und Nr. 5); der Wert wird beim Übergang als `deletionDueAt` gespeichert; ein Wert unter 1, ein nicht ganzzahliger oder ein nicht numerischer Wert wird mit `TENANT_CONFIGURATION_INVALID` abgewiesen |
| `SPEC-306` | `TENANT_ERASURE_BATCH_SIZE` | 500 | Höchstzahl der Datensätze je Transaktion eines Löschlaufs eines Mandanten (SPEC-301 Nr. 5 b)) |
| `SPEC-323` | `ACCESS_REQUEST_PERIOD` | 14 Tage (ganze Tage, mindestens 1); je Installation konfigurierbar, gilt in jedem Mandanten | Antragsfrist: Zeit zwischen dem Antrag und dem Verfall (SPEC-310 Nr. 3); ein Wert unter 1, ein nicht ganzzahliger oder nicht numerischer Wert wird mit `GOVERNANCE_CONFIGURATION_INVALID` abgewiesen |
| `SPEC-324` | `SOD_EXCEPTION_MAX_DURATION` | 90 Tage; je Installation nur auf einen kleineren Wert ab 1 Tag konfigurierbar | Höchste Gültigkeit einer Ausnahme der Funktionstrennung ab ihrer Genehmigung (SPEC-311 Nr. 4 b)); ein größerer Wert wird mit `GOVERNANCE_CONFIGURATION_INVALID` abgewiesen |
| `SPEC-325` | `GOVERNANCE_DUE_CHECK_INTERVAL` | 60 s (mindestens 1 s) | Abstand, in dem die Worker der Governance fällige Übergänge ausführen, zusätzlich zum Lauf beim Start (SPEC-315 Nr. 5) |
| `SPEC-326` | `GOVERNANCE_DUE_BATCH_SIZE` | 500 (mindestens 1) | Höchstzahl der Datensätze je Gruppe eines Laufs der Zeitsteuerung und der Neuberechnung einer Rolle (SPEC-308 Nr. 5 b), SPEC-315 Nr. 5) |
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
P-256); Prüfung gegen die konfigurierte Allowlist von Freigeber-Schlüsseln des Mandanten des Pakets, ohne Netz;
ein Allowlist-Eintrag ist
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
| `SPEC-045` | `RULE_PACKAGE_NOT_APPROVED` | Freigabe fehlt oder SoD verletzt, oder die Übernahme der Allowlist ist gescheitert (SPEC-336 Nr. 5) | Keine Veröffentlichung |
| `SPEC-046` | `ACCESS_DENIED` | Dieselbe Festlegung wie SPEC-012; die Kennung bleibt als Verweis bestehen | Keine eigene Festlegung; maßgeblich ist SPEC-012 |
| `SPEC-047` | `EVALUATION_BUDGET_EXCEEDED` | Eine deterministische Grenze (`maxSteps`, `maxDepth`, `maxInputBytes`, `maxValueBytes`) ist überschritten | Sicherer Abbruch, kein Commit; die Fehlerantwort und der Decision Trace nennen die ausgelöste Grenze (`limit`) |
| `SPEC-048` | `THREAT_MODEL_REVIEW_REQUIRED` | Pflichtanalyse fehlt | Release-Gate blockiert |
| `SPEC-292` | `QUERY_ATTRIBUTE_NOT_INDEXED` | Gleichheitsauswahl (SPEC-238 Nr. 3, SPEC-287) nach einem Attribut, das weder pseudonymisiert ist noch `@Indexed` oder `@Unique` trägt (SPEC-253 Nr. 3) | Abgewiesen ohne Auswahl; Prüfreihenfolge: SPEC-238 Nr. 3 c) |

### SPEC-128 — Logfelder
Logfelder: `timestamp` (Format `LOG_TIMESTAMP_FORMAT`, SPEC-268), `correlation_id`, `tenant_id` (wo der Aufruf einen
Mandanten trägt, SPEC-300 Nr. 10), `operation`, `result`, `duration_ms`. Logeinträge, Spans und Fehlerantworten tragen
keine Attributwerte (nur Kennungen), keine Tokens und keine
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
| `TENANT_CONTEXT_MISSING` | 400 |
| `TENANT_CONTEXT_AMBIGUOUS` | 400 |
| `TENANT_UNKNOWN` | 403 |
| `TENANT_SUSPENDED` | 403 |
| `TENANT_ALREADY_EXISTS` | 409 |
| `TENANT_TRANSITION_INVALID` | 409 |
| `TENANT_ID_INVALID` | 422 |
| `MANAGED_TYPE_WRITE_REJECTED` | 409 |
| `ROLE_DEFINITION_INVALID` | 422 |
| `ROLE_CHANGE_PENDING` | 409 |
| `ROLE_CHANGE_STATE_INVALID` | 409 |
| `ROLE_IN_USE` | 409 |
| `ROLE_APPROVAL_REQUIRED` | 409 |
| `ASSIGNMENT_ALREADY_EXISTS` | 409 |
| `ROLE_NOT_ASSIGNED` | 409 |
| `IDENTITY_NOT_ASSIGNABLE` | 409 |
| `ASSIGNMENT_VALIDITY_INVALID` | 422 |
| `ASSIGNMENT_DURATION_EXCEEDED` | 422 |
| `ACCESS_REQUEST_INVALID` | 422 |
| `ACCESS_REQUEST_DUPLICATE` | 409 |
| `ACCESS_REQUEST_STATE_INVALID` | 409 |
| `IDENTITY_CONTEXT_MISSING` | 403 |
| `FOUR_EYES_VIOLATION` | 403 |
| `SOD_CONFLICT` | 409 |
| `SOD_EXCEPTION_INVALID` | 422 |
| `CAMPAIGN_INVALID` | 422 |
| `CAMPAIGN_STATE_INVALID` | 409 |
| `RECERTIFICATION_ITEM_DECIDED` | 409 |
| `LIFECYCLE_DATE_INVALID` | 422 |
| `ORGANISATION_CYCLE` | 409 |
| `MANAGER_INVALID` | 422 |
| `MANAGER_MISSING` | 409 |
| `RESPONSIBLE_INVALID` | 422 |
| `IDENTITY_KIND_NOT_ALLOWED` | 409 |
| `DORMANCY_STATE_INVALID` | 409 |
| `EVALUATION_BASIS_DORMANT` | 422 |

Die übrigen Codes erreichen keinen Client des REST-Adapters und haben keinen Status: `CONNECTOR_RETRYABLE` und
`CONNECTOR_PERMANENT_FAILURE` sind Zustand und Fehlercode eines Provisionierungsauftrags,
`RECALCULATION_ATTEMPTS_EXHAUSTED` der eines Recalculation-Auftrags, `CONFORMANCE_TIMEOUT` und
`THREAT_MODEL_REVIEW_REQUIRED` Ergebnisse von Gates und `PORT_NOT_CONFIGURED`, `CONNECTOR_CONFIGURATION_INVALID`,
`AUDIT_CONFIGURATION_INVALID`, `LIFECYCLE_CONFIGURATION_INVALID`, `TENANT_CONFIGURATION_INVALID`,
`GOVERNANCE_CONFIGURATION_INVALID`, `PSEUDONYMIZATION_CONFIGURATION_INVALID` und `TYPE_REGISTRATION_INVALID`
Bootstrap-Fehler.

Zusätzlich gilt: `TRANSPORT_CONFIGURATION_INVALID` und `TRANSACTION_ADAPTER_NOT_CONFIGURED` sind Bootstrap-Fehler und
erreichen keinen Client des REST-Adapters. `TRANSPORT_NOT_SECURED` ist außer Ursachencode eines Auftrags (SPEC-139) auch
Bootstrap-Fehler: Das Framework kann beim Start die Verbindung zur Datenhaltung von `blf-persistence-postgresql` nicht
mit erzwungener Transportabsicherung herstellen (SPEC-267 Nr. 7 a)), auch weil `resolve` ihr Client-Zertifikat nicht
liefert (SPEC-095 f) (2)).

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
| `CONNECTOR_CONFIGURATION_INVALID` | [LH-FA-30](lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele) | Die Konfiguration eines Connectors ist ungültig (etwa ein langlebiger statischer Schlüssel, SPEC-146 Nr. 7) | Konfiguration abgewiesen, keine Verbindung, kein Auftrag; Bootstrap-Fehler |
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
| `TYPE_REGISTRATION_INVALID` | [LH-FA-01](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) | Typdeklaration ungültig: nicht unterstützter Datentyp, Referenz auf einen nicht registrierten Typ, für den Datentyp nicht zulässige Ergänzung (SPEC-254 Nr. 1), doppelte oder ungültige Kennung (SPEC-253 Nr. 2), `@Pseudonymized` an einem Attribut, das nicht vom Datentyp Text ist, und an jedem berechneten Attribut (SPEC-235 Nr. 1) | Registrierung als Ganzes abgewiesen, Feldpfad ohne Wert, kein Snapshot; beim Start Bootstrap-Fehler (fail-closed) |
| `UNIQUENESS_VIOLATED` | [LH-FA-01](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) | Der Wert eines `@Unique`-Attributs ist im Mandanten bereits vergeben (SPEC-253 Nr. 6), bei einem stabil pseudonymisierten Attribut auch unter einem früheren, noch lesbaren Schlüssel (SPEC-235 Nr. 7) | Mutation abgelehnt ohne den Wert zu nennen, keine Instanz, kein Ereignis |
| `OPERATION_UNKNOWN` | [LH-FA-01](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) | Anfrage an eine Operation, die die Schnittstelle nicht kennt, etwa eine Operation zum Schreiben von Typen (SPEC-019) | Abgewiesen ohne Wirkung; der REST-Adapter antwortet mit 404 (SPEC-129) |
| `TRANSPORT_CONFIGURATION_INVALID` | [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) | `TRANSPORT_TLS_RSA_MIN_BITS` außerhalb von 2048 bis 4096, `TRANSPORT_TLS_CERT_PKCS1` mit einem anderen Wert als `ALLOW` und `DENY`, `TRANSPORT_TLS_REVOCATION_CHECK` mit einem anderen Wert als `REQUIRE` und `OFF` oder global mit `OFF`, eine Abweichung von der Voreinstellung ohne gültige Begründung oder ein Geltungsbereich mit unbekanntem Namen einer Verbindung, je in der Konfiguration oder im Richtlinienobjekt, sowie derselbe Parameter im selben Geltungsbereich mit verschiedenem Wert oder verschiedener Begründung in beiden (SPEC-267 Nr. 11 b) bis d), SPEC-276, SPEC-277, SPEC-293) | Start abgewiesen (fail-closed), keine Verbindung, keine Zugangsdaten gesendet; Bootstrap-Fehler |
| `PSEUDONYMIZATION_CONFIGURATION_INVALID` | [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | `REIDENTIFICATION_GRANT_TTL` außerhalb von 1 Minute bis 24 Stunden (SPEC-247) | Konfiguration abgewiesen, bisherige bleibt wirksam; Bootstrap-Fehler |

### SPEC-302 — Fehlercodes des Mandantenkontexts und der Mandantenverwaltung

Die Codes ergänzen die Tabellen oben für [LH-FA-36](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
und [LH-FA-37](lastenheft.md#lh-fa-37--mandantenverwaltung). Jeder Code ist ein englischer Bezeichner und trägt wie
die übrigen eine Hinweiskennung (SPEC-204); die Transportabbildung steht in SPEC-129.

| Code | Bezug | Auslöser | Verhalten |
|---|---|---|---|
| `TENANT_CONTEXT_MISSING` | [LH-FA-36](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) | Aufruf eines Ports mit mandantengebundenen Daten ohne `tenantId`, auch im Verwaltungskontext; Ereignis ohne `tenantId`; fehlender Mandantenclaim beim OIDC-Adapter; `suspendOwn` ohne `tenantId` (SPEC-300 Nr. 2 und Nr. 3, SPEC-301 Nr. 3) | Abgewiesen vor jedem Zugriff (fail-closed): keine Mutation, kein Ereignis, kein Auftrag; die Antwort nennt keine Daten eines Mandanten |
| `TENANT_CONTEXT_AMBIGUOUS` | [LH-FA-36](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) | Kontext und Eingabe nennen verschiedene Mandanten; der Mandantenclaim enthält mehrere Werte| wie `TENANT_CONTEXT_MISSING` |
| `TENANT_UNKNOWN` | [LH-FA-36](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) | Der Mandant steht nicht im Mandantensatz oder ist `DELETED` (SPEC-300 Nr. 3 b)); Verwaltungsaktion außer `CREATE` gegen einen Mandanten, den der Mandantensatz nicht führt (SPEC-301 Nr. 2) | wie `TENANT_CONTEXT_MISSING`; die Antwort nennt keinen anderen Mandanten |
| `TENANT_SUSPENDED` | [LH-FA-36](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) | Aufruf in einem Mandanten im Zustand `SUSPENDED` oder `DELETION_PENDING`, auch lesend, auch `suspendOwn` und auch durch den Principal, der den Mandanten gesperrt hat (SPEC-301 Nr. 3 d) und Nr. 6) | wie `TENANT_CONTEXT_MISSING` |
| `TENANT_ALREADY_EXISTS` | [LH-FA-37](lastenheft.md#lh-fa-37--mandantenverwaltung) | `CREATE` mit einer `tenantId`, die der Mandantensatz führt, auch im Zustand `DELETED` (SPEC-301 Nr. 1 a)) | Abgelehnt, nichts angelegt, Mandantensatz unverändert |
| `TENANT_ID_INVALID` | [LH-FA-37](lastenheft.md#lh-fa-37--mandantenverwaltung) | `tenantId` entspricht nicht `[A-Za-z0-9_-]` mit 1 bis 64 Zeichen (SPEC-301 Nr. 1 a)) | Abgelehnt, nichts angelegt |
| `TENANT_TRANSITION_INVALID` | [LH-FA-37](lastenheft.md#lh-fa-37--mandantenverwaltung) | Übergang, der für den Zustand nicht vorgesehen ist, einschließlich der Wiederholung eines erfolgten Übergangs, `CANCEL_DELETION` ab `deletionDueAt` und jedes Übergangs an einem Mandanten in `DELETED`; eine Anfrage mit `DELETE_DUE` (SPEC-301 Nr. 2) | Abgelehnt, Mandantensatz unverändert; als Ereignis `TENANT_CHANGE` mit `REJECTED` erfasst, wo die Kette des Mandanten besteht (SPEC-301 Nr. 4) |
| `TENANT_CONFIGURATION_INVALID` | [LH-FA-37](lastenheft.md#lh-fa-37--mandantenverwaltung) | `TENANT_DELETION_PERIOD` unter 1 Tag, nicht ganzzahlig oder nicht numerisch (SPEC-305) | Konfiguration abgewiesen, bisherige bleibt wirksam; Bootstrap-Fehler |

### SPEC-318 — Fehlercodes der Governance

Die Codes ergänzen die Tabellen oben für [LH-FA-38](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) bis
[LH-FA-43](lastenheft.md#lh-fa-43--berechtigungsberichte); jeder trägt eine Hinweiskennung (SPEC-204), die
Transportabbildung steht in SPEC-129. Jede Abweisung lässt den Zustand unverändert, mit Ausnahme der dort
festgelegten Audit-Ereignisse (SPEC-314 Nr. 4 a)).

| Code | Bezug | Auslöser |
|---|---|---|
| `MANAGED_TYPE_WRITE_REJECTED` | [LH-FA-38](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) | Schreib-Command der Objekt- oder Relationsports oder eine Regel auf einen verwalteten Typ bzw. eine verwaltete Relation (SPEC-253 Nr. 10 d)) |
| `ROLE_DEFINITION_INVALID` | [LH-FA-38](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) | Zu wenige `owners`, `requiredApprovers` nicht passend zu `approvedBy`, ungültige `identityKinds`, Höchstdauer unter 1, ungültiger oder doppelter Berechtigungsname (SPEC-308 Nr. 1) |
| `ROLE_CHANGE_PENDING` | [LH-FA-38](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) | Zweiter Vorschlag für eine Rolle mit offenem Vorschlag |
| `ROLE_CHANGE_STATE_INVALID` | [LH-FA-38](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) | Entscheidung oder Rücknahme eines Vorschlags, der nicht `PENDING` ist |
| `ROLE_IN_USE` | [LH-FA-38](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) | Löschen einer Rolle mit Zuweisung, offener Anfrage oder Funktionstrennungsregel |
| `ROLE_APPROVAL_REQUIRED` | [LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) | Direkte Zuweisung oder Zuweisung aus dem Regelkatalog einer Rolle mit `approvalRequired` |
| `ASSIGNMENT_ALREADY_EXISTS` | [LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) | Zuweisung oder Antrag für eine bereits zugewiesene Rolle ohne zulässige Verlängerung, direktes Hinausschieben |
| `ROLE_NOT_ASSIGNED` | [LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) | Entzug oder Entzugsanfrage ohne nicht beendete Zuweisung |
| `IDENTITY_NOT_ASSIGNABLE` | [LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) | Zuweisung an eine gelöschte Identität oder eine nach [LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) h) nicht zuweisbare, auch eine Dienstidentität ohne wirksame Verantwortliche |
| `ASSIGNMENT_VALIDITY_INVALID` | [LH-FA-41](lastenheft.md#lh-fa-41--befristete-zuweisungen) | Ende nicht nach Beginn oder nicht in der Zukunft, Beginn bei einer Verlängerung, Ende nicht nach dem bisherigen |
| `ASSIGNMENT_DURATION_EXCEEDED` | [LH-FA-41](lastenheft.md#lh-fa-41--befristete-zuweisungen) | Ende fehlt bei Höchstdauer oder liegt über ihr |
| `ACCESS_REQUEST_INVALID` | [LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) | Fehlende Begründung (Antrag, Ablehnung), Gültigkeit bei einer Entzugsanfrage |
| `ACCESS_REQUEST_DUPLICATE` | [LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) | Zweite offene Anfrage gleicher Identität, Rolle und Art |
| `ACCESS_REQUEST_STATE_INVALID` | [LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) | Entscheidung, Rücknahme oder Ausführung in einem unpassenden Zustand |
| `IDENTITY_CONTEXT_MISSING` | [LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung) | Operation mit Vier-Augen-Regel ohne vorhandene Identität im Sicherheitskontext, auch fehlende Identität des Vorschlagenden einer Rollenänderung |
| `FOUR_EYES_VIOLATION` | [LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) | Antragsteller, Begünstigter, derselbe Genehmigende oder dieselbe Identität; Selbstfreigabe einer Rollenänderung; Freigabe einer Änderung der eigenen Rolle (SPEC-308 Nr. 3 d)); Ausnahme durch den Begünstigten; Ausnahme und Anfrage von derselben Person; eigene Zuweisung in der Rezertifizierung; eigene Person bei Vorgesetzter, Datum und Bestätigung; Entscheidung durch den, der die Vorgesetzte zuletzt gesetzt hat |
| `SOD_CONFLICT` | [LH-FA-40](lastenheft.md#lh-fa-40--funktionstrennung-sod) | Konflikt ohne gültige Ausnahme; nennt `packageId` und `sodRuleId` |
| `SOD_EXCEPTION_INVALID` | [LH-FA-40](lastenheft.md#lh-fa-40--funktionstrennung-sod) | Ausnahme ohne Begründung oder Ende, Ende vergangen oder über der Höchstdauer, Regel nicht aktiv |
| `CAMPAIGN_INVALID` | [LH-FA-42](lastenheft.md#lh-fa-42--rezertifizierung) | Umfang leer oder doppelt belegt, unbekannte Objekte, keine Prüfenden, Prüfender ohne ausdrückliche Erlaubnis `recertification.decide`, Frist nicht in der Zukunft |
| `CAMPAIGN_STATE_INVALID` | [LH-FA-42](lastenheft.md#lh-fa-42--rezertifizierung) | Start oder Entscheidung in einem unpassenden Zustand oder nach der Frist |
| `RECERTIFICATION_ITEM_DECIDED` | [LH-FA-42](lastenheft.md#lh-fa-42--rezertifizierung) | Entscheidung über eine entschiedene oder entfallene Position |
| `GOVERNANCE_CONFIGURATION_INVALID` | [LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) | `ACCESS_REQUEST_PERIOD`, `SOD_EXCEPTION_MAX_DURATION`, `GOVERNANCE_DUE_CHECK_INTERVAL` oder `GOVERNANCE_DUE_BATCH_SIZE` außerhalb der Grenzen; Bootstrap-Fehler, die bisherige Konfiguration bleibt wirksam |

### SPEC-345 — Fehlercodes zu Organisation, Datierung, Dienstidentitäten und ruhenden Beziehungen

Die Codes ergänzen die Tabellen oben für [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
[LH-FA-47](lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) bis
[LH-FA-49](lastenheft.md#lh-fa-49--nicht-menschliche-identitäten); jeder trägt eine Hinweiskennung (SPEC-204), die
Transportabbildung steht in SPEC-129. Jede Abweisung lässt den Zustand unverändert, außer den dort festgelegten
Audit-Ereignissen (SPEC-341 Nr. 3). Daneben gelten `ACCESS_DENIED`, `FOUR_EYES_VIOLATION`, `OBJECT_REFERENCED`,
`RELATION_INVALID` und `IDENTITY_NOT_ASSIGNABLE`.

| Code | Bezug | Auslöser |
|---|---|---|
| `LIFECYCLE_DATE_INVALID` | [LH-FA-48](lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) | Datum in einem unzulässigen Zustand, Austritt vor Eintritt, künftiges Eintrittsdatum an einer Identität, die schon `ACTIVE` war, nicht künftiges Wiedereintrittsdatum, unzulässiges Datum aus einem Quellenlauf (SPEC-339) |
| `ORGANISATION_CYCLE` | [LH-FA-47](lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) | Änderung, die einen Zyklus der Einheiten oder der Vorgesetzten ergäbe, auch die Identität als eigene Vorgesetzte |
| `MANAGER_INVALID` | [LH-FA-47](lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) | Vorgesetzte, die keine Identität der Art `PERSON` ist, oder Vorgesetzte einer Dienstidentität |
| `MANAGER_MISSING` | [LH-FA-47](lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) | Antrag auf eine Rolle, die die Vorgesetzte verlangt, für einen Begünstigten ohne wirksame Vorgesetzte |
| `RESPONSIBLE_INVALID` | [LH-FA-49](lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) | Dienstidentität ohne, mit nicht zulässiger, nicht aktiver oder nicht vorhandener Verantwortlicher, oder Verantwortliche an einer Identität der Art `PERSON` |
| `IDENTITY_KIND_NOT_ALLOWED` | [LH-FA-49](lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) | Zuweisung oder Antrag für eine Identitätsart, die die Rolle nicht zulässt |
| `DORMANCY_STATE_INVALID` | [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | Bestätigung ohne bestehenden Ruheeintrag mit der erwarteten Version oder für eine Identität in `DISABLED` mit `LEFT` oder `DELETED` |
| `EVALUATION_BASIS_DORMANT` | [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | Eine Entscheidung (`DECIDE`) fällt mit und ohne ruhende Relationen verschieden aus, oder eine Auswertung, Gleichheitsauswahl oder der typisierte Zugriff braucht ein unbestimmtes Attribut (SPEC-340 Nr. 3 d) und Nr. 7) |

## 5. Metriken und Tracing-Felder

| ID | Signal | Attribute | Grenze |
|---|---|---|---|
| `SPEC-014` | `blf.object.command.duration` | service, operation, result | Keine Objektattribute |
| `SPEC-015` | `blf.recalculation.pending` | queue, rule_class | Keine Personenkennungen |
| `SPEC-016` | `iam.connector.operation` | connector_type, outcome | Keine Credentials |
| `SPEC-334` | `iam.access.due.age` (Sekunden seit der Fälligkeit des ältesten fälligen, noch nicht ausgeführten Übergangs der Governance, SPEC-315) | module | Keine Personenkennungen |

### SPEC-130 — Metrik-Namensräume
Metriknamen des IAM-unabhängigen Kerns tragen das Präfix `blf.`; das Präfix `iam.` ist Metriken der IAM-Module
vorbehalten, darunter die Provisionierung und die Connectoren (SPEC-110).

### SPEC-131 — Trace- und Span-Felder
Je Command und je Worker-Auftrag entsteht ein Span mit den Attributen `correlation_id`, `tenant_id`, `operation` und
`result`.
Der Trace-Kontext (W3C Trace Context) wird über Command, Outbox-Ereignis und Worker-Auftrag weitergegeben, sodass
Aufrufe,
Ereignisse und Worker korrelierbar sind ([LH-QA-03](lastenheft.md#lh-qa-03--observability-und-datenschutz)).
Span-Attribute und Span-Ereignisse tragen keine Objektattributwerte, Tokens oder Secrets (SPEC-029).

### SPEC-132 — Telemetrie-Export
Export aus der Anwendung (Monolith oder Service) für Traces, Metriken und Logs ausschließlich via OTLP zum
OpenTelemetry Collector ([LH-RB-03](lastenheft.md#lh-rb-03--telemetrie-über-otlp)); Audit-Ereignisse (SPEC-123) laufen
getrennt davon. Der reine BLF-Kern verlangt keinen laufenden Collector und blockiert keine fachlichen
Transaktionen bei Exportfehlern.

## 6. Externe Verträge

| ID | Vertrag | Beschreibung |
|---|---|---|
| `SPEC-017` | `POST /v1/objects` | Objekt anlegen |
| `SPEC-018` | `PATCH /v1/objects/{id}` | Versionierte Mutation mit `If-Match` |
| `SPEC-019` | `GET /v1/types`, `GET /v1/types/{typeId}` | Lesende Introspection der registrierten Typen: aktive Version, Attribute mit Datentyp, Pflichtkennzeichen, Ergänzungen und `pseudonymization`, Relationen; Berechtigung `schema.read`, Deny-by-default (SPEC-126); es gibt keine schreibende Operation auf Typen und Snapshots (SPEC-253 Nr. 4) |
| `SPEC-215` | `GET /v1/objects/{id}` | Objekt lesen; Policy nach SPEC-126, Existenzaussagen nach SPEC-126 |
| `SPEC-287` | `GET /v1/objects` | Gleichheitsauswahl von Objekten eines Typs nach dem Wert eines pseudonymisierten Attributs oder eines Attributs mit `@Indexed` oder `@Unique` (SPEC-238 Nr. 3); für jedes andere Attribut `QUERY_ATTRIBUTE_NOT_INDEXED` (SPEC-292): Parameter `typeId`, `attributeId`, `value`, `cursor` und `limit` (SPEC-288); die Antwort nennt je Treffer Kennung und `version`, aufsteigend nach Kennung, und `nextCursor`; Policy, Seitenbildung und Existenzaussagen nach SPEC-238 Nr. 3 c) und SPEC-126 |
| `SPEC-216` | `DELETE /v1/objects/{id}` | Objekt löschen mit `If-Match` (Restrict, `OBJECT_REFERENCED`, SPEC-125) |
| `SPEC-217` | `POST /v1/relations`, `DELETE /v1/relations/{id}` | Relation anlegen bzw. löschen (SPEC-125) |
| `SPEC-218` | `POST /v1/provisioning-orders/{id}/decision` | Manuelle Entscheidung über einen quarantänierten Auftrag: Wiederaufnahme oder Verwerfen (SPEC-119 Nr. 3) |
| `SPEC-219` | `POST /v1/provisioning-orders/resume` | Sammel-Wiederaufnahme der quarantänierten Aufträge eines Ziels (SPEC-119 Nr. 3); Request-Parameter `targetId` (Zielreferenz der Konfiguration, SPEC-093); die Berechtigung wird je Auftrag geprüft: ein Auftrag, für dessen Entscheidung der Principal nicht berechtigt ist, bleibt `QUARANTINED` und wird als `PROVISIONING_DECISION` mit `REJECTED` erfasst, ist der Principal für keinen Auftrag berechtigt, lautet die Antwort `ACCESS_DENIED`; die Antwort nennt je Auftrag nur die Kennung und `RESUMED` bzw. `REJECTED`, keine Daten nicht lesbarer Aufträge |
| `SPEC-228` | `POST /v1/identities/{id}/lifecycle`, `GET /v1/identities/{id}/lifecycle`, `IdentityLifecycleChanged.v1` | Anm. 1 |
| `SPEC-252` | `POST /v1/objects/{id}/reidentification-requests`, `POST /v1/reidentification-requests/{grantId}/decision`, `POST /v1/reidentification-requests/{grantId}/execute`, `GET /v1/pseudonymization-runs/{runId}` | Rückführung und Läufe der Pseudonymisierung (SPEC-239, SPEC-241): Die Anforderung nennt `attributeIds`, `purpose` und `commandId` und liefert `grantId`; die Entscheidung nimmt `APPROVE` oder `REJECT`; `execute` liefert den Klartext genau einmal und ist die einzige Operation, deren Antwort einen Klartext trägt (die Antwort wird nicht geloggt, SPEC-128); `GET` liefert `kind`, `status`, `processed` und `total`. Die Antwort auf `GET /v1/objects/{id}` (SPEC-215) trägt für ein pseudonymisiertes Attribut die Form (`{ "pseudonym": "<form>" }`), nie den Klartext |
| `SPEC-303` | `POST /v1/tenants`, `POST /v1/tenants/{tenantId}/transition`, `GET /v1/tenants/{tenantId}`, `GET /v1/tenants` | Mandantenverwaltung (SPEC-301) im Verwaltungskontext, Berechtigung `tenant.manage` (SPEC-126); Anfrage der Anlage: `tenantId`; `transition` ist `SUSPEND`, `RESUME`, `REQUEST_DELETION` oder `CANCEL_DELETION` (`CREATE` ist `POST /v1/tenants`, `DELETE_DUE` keine Operation der Schnittstelle: `TENANT_TRANSITION_INVALID`); `GET` liefert `tenantId`, `state`, `since`, `deletionDueAt?` und `version`, die Liste die Mandantensätze ohne Daten der Mandanten; ein Aufruf mit Mandantenkontext wird mit `ACCESS_DENIED` abgewiesen (SPEC-301 Nr. 3 a)). `POST /v1/tenant/suspend` sperrt den eigenen Mandanten (`suspendOwn`, SPEC-301 Nr. 3 d)): ohne Pfadparameter und ohne Anfrageinhalt, im Mandantenkontext, den der REST-Driving-Adapter bestimmt, Berechtigung `tenant.suspend-own` (SPEC-126), Antwort ohne Daten des Mandanten; ohne Mandantenkontext `TENANT_CONTEXT_MISSING`. Die übrigen Operationen dieses Kapitels laufen im Mandantenkontext, den der REST-Driving-Adapter bestimmt (SPEC-300 Nr. 2 c)) |
| `SPEC-020` | `ObjectChanged.v2` | Outbox-Event mit dem Pflichtfeld `tenantId` (SPEC-003, SPEC-300 Nr. 8); Nachrichtenschlüssel ist die Objektkennung (`aggregateId`); der Relay sichert keine Reihenfolge der Veröffentlichung zu, Empfänger stützen sich auf `aggregateVersion` (SPEC-003) und sind idempotent (SPEC-094) |
| `SPEC-291` | `RelationChanged.v2` | Outbox-Event einer angelegten oder gelöschten Relation (SPEC-125) mit dem Pflichtfeld `tenantId`, `relationId`, `relationTypeId`, `sourceId`, `targetId`, `version` und `change` (`CREATED` oder `DELETED`), ohne Attributwerte; Nachrichtenschlüssel ist `sourceId`; Zustellung und Idempotenz wie SPEC-020; Quelle der Neuberechnung, wenn ein Messaging-Adapter gebunden ist ([LH-FA-03.a](#lh-fa-03a--recalculation)) |
| `SPEC-021` | `RecalculateObject.v1` | Interner Command |
| `SPEC-327` | `POST /v1/role-changes`, `POST /v1/role-changes/{changeId}/decision`, `POST /v1/role-changes/{changeId}/withdraw`, `GET /v1/role-changes/{changeId}`, `GET /v1/roles`, `GET /v1/roles/{roleId}` | Rollenkatalog (SPEC-308): Vorschlag mit `kind` und der Definition, Entscheidung `APPROVE` oder `REJECT` mit `If-Match`; Berechtigungen nach SPEC-314 Nr. 2; jeder schreibende Aufruf trägt `commandId`, eine Wiederholung liefert das erste Ergebnis |
| `SPEC-328` | `POST /v1/identities/{id}/role-assignments`, `DELETE /v1/identities/{id}/role-assignments/{assignmentId}`, `GET /v1/identities/{id}/role-assignments` | Direktes Zuweisen mit `roleId`, `validFrom?`, `validTo?` und Entziehen mit `If-Match` (SPEC-309); `origin` nimmt die Schnittstelle nicht an |
| `SPEC-329` | `POST /v1/access-requests`, `POST /v1/access-requests/{requestId}/decision`, `POST /v1/access-requests/{requestId}/withdraw`, `GET /v1/access-requests/{requestId}`, `GET /v1/access-requests` | Zugriffsanfragen (SPEC-310): Antrag mit `kind`, `identityId`, `roleId`, `justification`, `validFrom?`, `validTo?`; Entscheidung `APPROVE` oder `REJECT` mit `reason` und `If-Match`; Ausführung ist keine Operation der Schnittstelle |
| `SPEC-330` | `POST /v1/sod-exceptions`, `GET /v1/sod-conflicts` | Ausnahme genehmigen (`identityId`, `packageId`, `sodRuleId`, `justification`, `validUntil`) und Konflikte abrufen (SPEC-311); Regeln entstehen über die Regelpakete |
| `SPEC-331` | `POST /v1/recertification-campaigns`, `POST /v1/recertification-campaigns/{campaignId}/start`, `POST /v1/recertification-campaigns/{campaignId}/items/{assignmentId}/decision`, `GET /v1/recertification-campaigns/{campaignId}`, `GET /v1/recertification-campaigns/{campaignId}/report` | Rezertifizierung (SPEC-312): Entscheidung `CONFIRM` oder `REVOKE` |
| `SPEC-332` | `GET /v1/access-reports`, `GET /v1/access-reports/export` | Berechtigungsberichte (SPEC-313): genau einer der Parameter `identityId` und `roleId`; die Sicht mit `cursor` und `limit`, der Export als JSON |
| `SPEC-333` | `RoleChanged.v1`, `RoleAssignmentChanged.v1`, `AccessRequestChanged.v1`, `SodConflictDetected.v1`, `RecertificationCampaignChanged.v1`, `RecertificationEscalated.v1` | Outbox-Ereignisse der Governance mit `tenantId`, Kennungen und Version, ohne Attributwerte, Begründungen und `endReason` (SPEC-314 Nr. 5); Nachrichtenschlüssel ist die Identität bzw., ohne Identität, die Rolle oder Kampagne; Zustellung und Idempotenz wie SPEC-020 |
| `SPEC-342` | `POST /v1/identities`, `PUT /v1/identities/{id}/responsible`, `GET /v1/identities/{id}/organisation`, `PUT /v1/identities/{id}/unit`, `PUT /v1/identities/{id}/manager`, `POST /v1/organisation-units`, `PATCH /v1/organisation-units/{unitId}`, `DELETE /v1/organisation-units/{unitId}`, `GET /v1/organisation-units`, `GET /v1/organisation/identities-without-manager`, `GET /v1/identities/exit-due`, `GET /v1/service-identities`, `GET /v1/service-identities/responsibility-losses`, `GET /v1/identities/{id}/dormant-links`, `POST /v1/identities/{id}/dormant-links/confirm` | Anlage, Organisation, Verantwortliche und Ruheeinträge (SPEC-337, SPEC-338, SPEC-340, SPEC-341 Nr. 2): `PUT` mit `If-Match` auf die Version nach SPEC-337 Nr. 2 bzw. SPEC-338 Nr. 4, ein leeres Ziel entfernt Einheit bzw. Vorgesetzte; `PATCH` und `DELETE` der Einheit mit `If-Match`; jeder schreibende Aufruf trägt `commandId`; Listen seitenweise mit `cursor` und `limit` (SPEC-288) |
| `SPEC-343` | `ServiceIdentityResponsibilityLost.v1` | Outbox-Ereignis eines Wegfalls (SPEC-338 Nr. 5) mit `tenantId`, `serviceIdentityId`, `responsibleId`, `lossId` und `occurredAt`, ohne Grund und Attributwerte; Nachrichtenschlüssel ist die Dienstidentität; Zustellung und Idempotenz wie SPEC-020; Empfänger ist die Eskalation an den Security Officer |
| `SPEC-133` | Keycloak Admin REST API | Provisionierungsziel ([LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel)), angesprochen über den Port `ProvisioningTarget` (SPEC-093); Operationen und Abgleich: SPEC-220; Fehlerklassen: SPEC-135; die unterstützte Version und die Testinstanz führt SPEC-170; die Testinstanz ist per Image-Digest fixiert (SPEC-117) |
| `SPEC-134` | OIDC-Issuer: Discovery und JWKS | Quelle der Verifikationsschlüssel für Access Tokens ([LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung)); Issuer und Endpunkte sind fest konfiguriert, der Abruf ist der Datenfluss DF-17 über TB-10 (SPEC-091, SPEC-112) |

Anm. 1: Lebenszyklus der Identität (SPEC-224): `POST` führt einen Übergang `DEACTIVATE`, `CHANGE_REASON`,
`SET_RETURN_DATE`, `SET_ENTRY_DATE`, `SET_EXIT_DATE`, `SET_REJOIN_DATE` oder `REACTIVATE` aus (Anfrage: `transition`,
`commandId`, bei `DEACTIVATE` und `CHANGE_REASON` `reason`, bei `DEACTIVATE` und `SET_RETURN_DATE` optional
`returnDate`, bei den Datumsbefehlen optional `date`; die erwartete Version steht in `If-Match`); `GET` liefert `kind`,
`state`, `reason?`, `returnDate?`, `entryDate?`, `exitDate?`, `rejoinDate?`, `exitDue`, `since`, `deletionDueAt?` und
`version`, wobei `reason`, die Daten und `exitDue` geschützte Attribute sind (SPEC-126, SPEC-227 Nr. 2). `RETURN_DUE`,
`ENTRY_DUE`, `EXIT_DUE`, `REJOIN_DUE` und `DELETE_DUE` sind keine Operation der Schnittstelle (SPEC-226 Nr. 3); eine
Anfrage mit einem dieser Werte als `transition`, auch für eine Identität in `ACTIVE`, wird mit
`LIFECYCLE_TRANSITION_INVALID` abgelehnt (SPEC-224 Nr. 4). Das Outbox-Ereignis `IdentityLifecycleChanged.v1` trägt nur
`identityId` und `version`, Nachrichtenschlüssel ist die Identität (SPEC-020), die Empfänger sind idempotent (SPEC-094)

### SPEC-033 — Lokaler Driving Port
`BusinessLogicRuntime` wird als lokale JVM-API bereitgestellt. REST/gRPC und Messaging sind Driving Adapter, deren
Einbindung optional ist; sie sind keine Voraussetzung für `evaluate` oder `validate`.

### SPEC-034 — Externe Commands über Driving Adapter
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
   eine Operation auf ein verbundenes Objekt gibt es nicht (Nr. 4), und er verläuft nur über Objekte des Mandanten
   der Auswertung (SPEC-300 Nr. 4 b)).
4. **Operationen eines Regelpakets** (Wirkungen einer Regel, `DecisionTrace.effects`, SPEC-029):
   `SET_CALCULATED_ATTRIBUTE` (Wert eines berechneten Attributs, zurückgeschrieben als versionierter Command, SPEC-004),
   `REJECT` (eine Validierung mit einem Fehlercode ablehnen), `DECIDE` (eine Entscheidung mit Erklärung liefern) und
   `REQUEST_ACTION` (eine Folgeaktion benennen, die ein Prozess-Step ausführt; die Regel führt sie nicht aus). Schreiben
   fremder Objekte, Löschen, Netzwerk, Dateien, Reflection und Kundencode sind keine Operationen (SPEC-119 Nr. 4).
5. **Pseudonymisierte Attribute:** Ein Attribut mit `pseudonymization` ungleich `NONE` ist in Ausdrücken nur als
   `exists`, `isNull` und als `eq` bzw. `ne` mit einem Wert desselben Attributs zulässig (SPEC-238 Nr. 1); die
   Positivlisten der Nr. 2 und Nr. 3 werden dadurch nicht erweitert, sondern für diese Attribute eingeschränkt.
6. **Funktionstrennungsregeln:** `segregationRules` eines Regelpakets (SPEC-311 Nr. 1) sind Deklarationen, keine
   Ausdrücke und keine Operationen: Rollenkennungen und Begründung. Geprüft werden sie beim Veröffentlichen wie jedes
   Element; eine Wirkung außer der Prüfung der Zuweisungsschranke (SPEC-309 Nr. 3 g)) haben sie nicht.

### SPEC-298 — Produktbindung der Adapter und Bestückung weiterer Kompositionen
Die Adapter-Module des Frameworks (SPEC-107) binden die folgenden Produkte; dieselben Produkte bestücken die weiteren
Kompositionen der Referenzanwendung (SPEC-283 Nr. 2) und die Datenhaltung einer Installation. Der BLF-Kern und die
IAM-Domänenmodule kennen keines davon (SPEC-061, SPEC-076, `ARCH-NEG-01`); jedes Produkt steht hinter einem Port und
ist als Adapter austauschbar. Das Framework liefert keine Komposition (SPEC-101); die Bestückung der Referenzanwendung
steht in SPEC-187.
1. **Web-Framework:** keines im Framework. Der REST-Vertrag (SPEC-017 bis SPEC-019, SPEC-129) hängt nicht an einem
   Web-Framework; den REST-Driving-Adapter einer Komposition setzt das Web-Framework um, das die Komposition wählt, die
   Referenzanwendung mit Ktor (SPEC-187 Nr. 1). Der Starter (`blf-spring-boot-starter`, SPEC-107) ist ein Adapter für
   Spring Boot mit optionaler Einbindung und kein Web-Framework.
2. **Persistenz:** über den Persistenzadapter `blf-persistence-postgresql` (SPEC-107), den Adapter für PostgreSQL; sein
   Dialekt (SPEC-254 Nr. 3) ist eine feste Eigenschaft des Adapters. Das Framework bindet die Persistenz der Anwendung
   über die `UnitOfWork` ein (SPEC-026) und ist nicht auf ein Produkt festgelegt. Ein Adapter für ein anderes
   Datenbankprodukt gehört nicht zur Lieferung; ihn schreibt ein Anwender selbst (SPEC-299), und er gilt, sobald er die
   Port-Contract-Fixtures (SPEC-078) besteht. Eine Installation hat genau eine transaktionale Datenhaltung für Objekt-,
   Auftrags-, Outbox- und Audit-Speicher; die Mandanten der Installation und die Services einer Komposition aus mehreren
   Services teilen sie, und nur so bleibt der Audit-Append in der Transaktion der Mutation (SPEC-122, SPEC-222 Nr. 1).
3. **Messaging:** Apache Kafka, für den Outbox-Relay und die Zustellung der Ereignisse (`blf-messaging-kafka`, SPEC-026,
   SPEC-094); Nachrichtenschlüssel ist die Objektkennung, eine Reihenfolgezusage entsteht daraus nicht (SPEC-020);
   Service-Authentisierung am Broker per mTLS oder gleichwertig mit ACLs (`THR-008`, SPEC-113). Ist kein
   Messaging-Adapter gebunden, verwendet das Framework die persistente lokale Queue und braucht keinen Broker
   (SPEC-026).
4. **Workflow-Engine:** Temporal, ausschließlich im Adapter-Modul `blf-process-temporal` als
   Driven Adapter hinter dem Prozess-Port für die Ausführung von Prozessinstanzen. Status, Idempotenz und Fortsetzung
   der Instanz bleiben nach SPEC-124 maßgeblich; der Zustand der Engine ersetzt sie nicht. Ist kein Prozess-Adapter
   gebunden, führt das Framework Prozesse mit der eigenen Auftragsverarbeitung aus (persistente Aufträge im selben
   Commit, SPEC-026); der Prozesskern
   `blf-process` enthält keine konkrete Workflow-Engine (SPEC-107).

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
   Datenhaltung des Persistenzadapters `blf-persistence-postgresql`
   (SPEC-298 Nr. 2), den Broker (SPEC-298 Nr. 3), die Workflow-Engine (SPEC-298 Nr. 4) und den Export per OTLP
   (SPEC-132) gelten Nr. 2 bis Nr. 8 ebenso.
   - a) Das Framework übergibt dem Client eine Socket-Fabrik bzw. einen `SSLContext`, dessen Sockets die Parameter des
     Profils tragen (`SSLParameters` mit Protokollen, Suites, `namedGroups` und `signatureSchemes`) und dessen
     Trust-Manager Nr. 7 prüft: dem JDBC-Treiber über seine Socket-Fabrik und die Einstellung des Treibers, die TLS mit
     Prüfung von Zertifikatskette und Servernamen erzwingt (Treiber der Referenz: SPEC-282), JNDI für LDAPS über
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
     erreichbar. Bei der Datenhaltung von `blf-persistence-postgresql` endet der Start des Frameworks mit
     `TRANSPORT_NOT_SECURED` (SPEC-139: eine Verbindung mit erzwungener Transportabsicherung ist nicht herstellbar),
     ohne Schreibzugriff. Abhilfe ist die Abweichung
     `TRANSPORT_TLS_REVOCATION_CHECK = OFF` nach Nr. 11 mit Begründung im Geltungsbereich der betroffenen Verbindung
     (für die Datenhaltung `persistence`, für ein Ziel seine Connector-Konfiguration, Nr. 11 c)); mit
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
   oder eine gleichwertige Service-Authentisierung (SPEC-298 Nr. 3). Private Schlüssel und Client-Zertifikate bezieht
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
   die Annahme der Kette nach Nr. 5; er läuft je Connector und gegen den Abruf von Discovery-Dokument und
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
        (Datenhaltung von `blf-persistence-postgresql`), `broker`,
        `workflow-engine`, `otlp` (Export per OTLP), `oidc-issuer` (Abruf von Discovery-Dokument und JWKS, SPEC-091
        Nr. 4) und `rest-inbound` (eingehende Verbindungen des REST-Driving-Adapters, wenn er TLS selbst terminiert,
        Nr. 1 (b)). Eine Verbindung gehört zu genau einem Zielsystem oder zu genau einem dieser Namen.
      - (2) Rangfolge: Für eine Verbindung gilt je Parameter die Einstellung ihres Geltungsbereichs nach (1) (ihr
        Zielsystem oder ihr Name), wenn sie gesetzt ist, sonst die globale, sonst die Voreinstellung; die engere gilt
        auch, wenn sie strenger oder lockerer ist als die globale. Eine Einstellung wirkt nur in ihrem Geltungsbereich;
        die übrigen Verbindungen behalten ihre.
      - (3) Ein Name, der nicht in (1) steht, endet beim Start mit `TRANSPORT_CONFIGURATION_INVALID`. Eine Einstellung
        für einen Namen, dessen Verbindung der Prozess nicht aufbaut (etwa `broker` ohne Messaging-Adapter), wirkt
        nicht; sie erzeugt kein Audit-Ereignis und keinen Eintrag in `tlsDeviations`.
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
    - h) Die Abweichung ist eine Entscheidung des Betreibers bzw. des Entwicklers der Anwendung (SPEC-202 Nr. 10); keine
      Operation eines Clients kann sie zur Laufzeit ändern.
    - i) Das Ereignis steht in der Kette jedes Mandanten, den die Einstellung betrifft: `target:<targetId>` in der
      Kette des Mandanten der Zielkonfiguration (SPEC-300 Nr. 9 b)), `global` und `connection:<Name>` in der Kette jedes
      aktiven Mandanten. Die Anlage eines Mandanten fügt die dann wirksamen Abweichungen in dessen Kette an
      (SPEC-301 Nr. 2), damit keine Abweichung in einer Kette fehlt.
12. **Gegenstellen mit RSA-2048-Endzertifikaten:** Die Endpunkte von AWS IAM und IAM Identity Center
    (`iam.amazonaws.com`, `identitystore.<region>.amazonaws.com`) und von Microsoft Entra ID und Microsoft Graph
    (`login.microsoftonline.com`, `graph.microsoft.com`) liefern Endzertifikate mit RSA 2048 Bit und keine ECDSA-Kette;
    die Endpunkte von Google (`admin.googleapis.com`) bieten neben der RSA-Kette eine ECDSA-Kette (Beobachtung
    am Handshake, keine Zusage der Hersteller).
    - a) In der Voreinstellung baut das System zu den ersten keine Verbindung auf: Ein Auftrag endet vor dem Zielaufruf
      dauerhaft mit `TRANSPORT_NOT_SECURED`, ohne dass Zugangsdaten gesendet werden (SPEC-141 Nr. 3), und der Abruf von
      Discovery-Dokument und JWKS eines solchen Issuers scheitert (SPEC-091 Nr. 4).
    - b) Die Betreiberanleitung trägt je Ziel `aws-iam`, `aws-identity-center`, `azure` (Anmeldung über
      Microsoft Entra ID) und `google` den Abschnitt „TLS-Mindestlänge“: dieses Fehlerbild, die Abweichung
      `TRANSPORT_TLS_RSA_MIN_BITS = 2048` für dieses Ziel mit Begründung und den Hinweis, dass sie eine Lockerung nach
      Nr. 11 f) ist; bei `google` zusätzlich, dass die Verbindung ohne Abweichung über die ECDSA-Kette zustande kommt,
      wenn deren Vertrauensanker im Trust Store liegt. `make operator-guide-check` prüft den Abschnitt (SPEC-067 e)).
    - c) Ist ein solcher Endpunkt der OIDC-Issuer (etwa Microsoft Entra ID,
      [LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung)), scheitert in der Voreinstellung der Abruf
      von Discovery-Dokument und JWKS, und jedes Token des Issuers wird mit `TOKEN_REJECTED` abgewiesen. Abhilfe ist
      `TRANSPORT_TLS_RSA_MIN_BITS = 2048` mit Begründung für die Verbindung `oidc-issuer` (Nr. 11 c)); die übrigen
      Verbindungen und die Ziele behalten ihre Einstellung. Die Betreiberanleitung der Release-Dokumentation nennt
      dieses Fehlerbild und die Abhilfe im Abschnitt „OIDC-Issuer mit RSA-2048-Endzertifikat“ zum OIDC-Adapter
      (SPEC-109); `make operator-guide-check` prüft ihn (SPEC-067 e)).

## 7. Festlegungen der Harness-Werkzeuge

| ID | Werkzeug | Prüfkriterium |
|---|---|---|
| `SPEC-022` | `make architecture-check` | Das eine Gate für Zyklen, Importverbote und Modulgrenzen: Domain importiert keine Adapter-/Frameworkmodule; Application kennt keine Adapter (Regeln und Umfang: SPEC-076, SPEC-111; die Regeln der hexagonalen Struktur: SPEC-279) |
| `SPEC-023` | `make docs-check` | Links und Anker lösen auf; jede `LH-*`-Kennung außerhalb ihrer Definition trägt einen Link auf das Lastenheft; Referenz-Richtung der Spec-Straten (Spezifikation und Sicht nennen keine ADR, keinen Slice, keine Welle); Pfadangaben lösen auf. Das Gate prüft die Auflösung der Entscheidungs- und `LH-`-Kennungen; die Auflösung von `SPEC-*`- und `ARC-*`-Kennungen und die Pflichtabschnitte der Spec-Dateien prüft es nicht |
| `SPEC-024` | `make test` | Unit- und Integrationstests einschließlich Konflikt-, Retry- und Zyklusfällen, der Ableitung der Schemadatei (zweimal byte-gleich, Prüfung gegen das Schemaformat, `tenant_id` an jeder mandantengebundenen Tabelle, SPEC-256 Nr. 11) und der Erweiterungen von Framework-Typen (Kollision, `@Extensible`-Ziel, SPEC-253 Nr. 8) |
| `SPEC-036` | `make conformance-check` | Gleiche Fixtures in der Basiskomposition und in jeder weiteren Komposition; kanonische fachliche Ergebnisse identisch; Timeout und Diff als Fehler; der Lauf gegen eine weitere Komposition findet in jedem Release je weiterer Komposition der Referenzanwendung statt (SPEC-121 Nr. 3) |
| `SPEC-037` | `make embedded-smoke` | Lauf der Basiskomposition: Monolith ohne Kubernetes/Kafka/Temporal starten, Commit/Crash-Recovery und lokale Port-Aufrufe prüfen |
| `SPEC-038` | `make rule-package-check` | Typsicherheit, Zyklusfreiheit des `dependencyGraph` (SPEC-027, Abhängigkeitsanalyse), erlaubte Operationen, gültige `segregationRules` (SPEC-311 Nr. 1), unveränderter Snapshot-Inhalt (Digest) bei nur vorwärts fortgeschriebenem Lifecycle-Status und Simulation ohne Persistenz |
| `SPEC-286` | `make docs-check` (Modul `linelength`) | Anm. 2 |
| `SPEC-294` | `make docs-check` (Modul `pinsync`) | Anm. 3 |

Anm. 2: Das Modul `linelength` von d-check läuft in `make docs-check`. Prüfbereich sind die Markdown-Dateien der
Scan-Menge von d-check (Block `scan` in `.d-check.yml`) ohne die Dateien in `exempt-paths` des Blocks `linelength`: die
Datei, die das Werkzeug `ai-harness-init` bei jedem Lauf neu schreibt, und die Rollen-Typen und Workflow-Commands unter
`.claude/`, deren `description` im Frontmatter in einer Zeile steht. Gemeldet wird jede Zeile mit mehr als 120 Zeichen,
mit Datei, Zeilennummer und Länge; gezählt werden Unicode-Codepunkte der Zeile ohne Zeilenende. Ausgenommen sind drei
Formen: (1) Zeilen in umzäunten Code-Blöcken samt Zaunzeilen, auch Mermaid; (2) Tabellenzeilen, vor deren erstem `|`
höchstens drei Leerzeichen stehen; (3) eine Zeile mit einem Wort, das allein länger als 120 Zeichen ist, etwa eine lange
URL. Überschriften, Link-Referenzdefinitionen und Zeilen mit einem einzelnen Link oder Code-Span sind nicht
ausgenommen. Ein Marker im Text nimmt keine Zeile aus. Die Schwelle steht in `linelength.max-chars` der Konfiguration
von d-check und ist die einzige Stelle, die sie nennt.

Anm. 3: Das Modul `pinsync` von d-check läuft in `make docs-check`. Jeder Pin des Blocks `pinsync` in `.d-check.yml`
hat in allen dort genannten Quellen denselben Wert. Pins sind die Image-Digests der SCIM-Testinstanz und ihres
Prüfwerkzeugs (SPEC-221 Nr. 1); Quellen sind die Spezifikation und das Dokument des Repos, das dieselben Digests bei den
Läufen nennt, auf die sich die Testinstanz stützt. Ein abweichender Wert ist ein Befund (`pinsync-mismatch`), ebenso
eine Quelle, in der das Muster des Pins in keiner Zeile trifft (`pinsync-no-match`) oder in mehr als einer
(`pinsync-ambiguous`); ein Muster, das nicht genau eine Zeile trifft, besteht nie still.

### SPEC-136 — Zielbild der Gates
Diese Spezifikation beschreibt den Soll-Zustand der Gates, nicht ihren Lauf-Status. Welche Targets das Repository kennt,
sagt `make help`.

### SPEC-059 — Maven-Artefaktkatalog und Publikationsstatus

Die Matrix SPEC-107 führt 14 funktionale Artefakte, darunter `blf-security-oidc` (SPEC-109), und ein BOM; die
IAM-Artefakte führt SPEC-110. Jeder Release veröffentlicht alle Artefakte beider Matrizen
([LH-FA-16](lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom)); BLF und IAM werden getrennt versioniert
([LH-FA-17](lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases)). Jedes Artefakt erfüllt die
dokumentierte öffentliche API, die Abhängigkeitsgrenze und die Release-Gates; erfüllt ein Artefakt sie nicht, wird der
Release nicht veröffentlicht. Das Release-Manifest (SPEC-067) weist die veröffentlichten Artefakte aus. SPEC-107 führt
für jedes Artefakt die Rolle, die erlaubte und die verbotene Abhängigkeit. Group-ID und Veröffentlichungsweg führt
SPEC-201, die Artefaktversion folgt SPEC-200.

### SPEC-060 — BOM-Inhalt und Auflösungsregeln

`blf-bom` besitzt `packaging=pom`, eine eigene Maven-Koordinate und in `dependencyManagement` exakt einen Eintrag je
BLF-JAR der Matrix SPEC-107; jeder Release veröffentlicht alle diese JARs. Versionen entsprechen der BOM-Version;
weitere BLF-Module und Drittanbieter-Artefakte werden nicht erzwungen. Das BOM ist **keine Dependency**, die alle
BLF-JARs transitiv einbindet. Gradle-Verbraucher verwenden `platform(...)`, Maven-Verbraucher `dependencyManagement` mit
`scope=import` und `type=pom`. Normale Gradle-Plattformen sind keine strikt erzwungenen Versionen; Konflikte und
Overrides müssen zusätzlich geprüft werden.

### SPEC-061 — Modul-Abhängigkeitsregeln

Der generische Kern (`blf-api`, `blf-model`, `blf-rules`, `blf-engine`, `blf-process`, `blf-catalog`, `blf-security`)
darf keine IAM-spezifischen, Spring-, Ktor-, Kafka-, Temporal-, Kubernetes-, Datenbanktreiber-, Zielsystem-Client- oder
konkreten OTel-Adapter-Abhängigkeiten besitzen. Technische Adapter hängen nur **nach innen** auf veröffentlichte
Ports/Modelle; alle Adapter-Module verwenden dieselbe Engine-Version. Keine Zyklen
zwischen Gradle-Projekten; Test-Fixtures dürfen keine produktiven Abhängigkeitskanten einschleusen. Die Spalten
„Erlaubte Abhängigkeit“ und „Verboten / Bedingung“ der Matrix in SPEC-107 sind normativ für die Architektur-Gates;
welche Artefakte jeder Release veröffentlicht, regelt SPEC-059.

Bezug: [LH-QA-15](lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) (Modulgrenzen und Dependency-Hygiene);
die Fail-Fixtures sind `ARCH-NEG-01`, `ARCH-NEG-02`, `ARCH-NEG-09` und `ARCH-NEG-10` (SPEC-082), die Conformance-Tests
führt SPEC-036 aus.

### SPEC-062 — Publikationsmetadaten und Supply Chain

Jedes veröffentlichte JAR enthält korrekte Maven-Koordinaten, transitive POM-Abhängigkeiten und Gradle Module Metadata,
Lizenz-/SCM-/Entwicklerinformationen gemäß Repository-Policy, Checksums und einen zum Build gehörenden
Provenienz-Nachweis. Veröffentlichte Koordinaten dürfen nicht überschrieben werden. Das Signaturverfahren führt
SPEC-168; Group-ID und Repository führt SPEC-201, den Vertrauensanker SPEC-198. Container-Images veröffentlicht das
Projekt nicht; die Publikationsmatrix führt keines.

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

Ein Maven- und ein Gradle-Kotlin-DSL-Consumer lösen über `blf-bom` und `open-iam-bom` die Artefakte des Kerns und der
IAM-Module, jeden Adapter, jeden Connector und das Testkit ausschließlich aus dem isolierten
Release-Kandidaten-Repository auf; ein Testaufbau, der nur den Kern und den Persistenzadapter einbindet, trägt in seinem
Abhängigkeitsbaum keinen weiteren Adapter, keinen Connector und kein Testkit
([LH-FA-16](lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom)). Testorakel: keine manuell gesetzten
BLF-Einzelversionen; BOM-Versionen stimmen mit JARs/POMs überein; transitive Auflösung erfolgreich; Lauf der
Basiskomposition (`make embedded-smoke`) ohne Kafka/Kubernetes/Spring; identische fachliche Engine-Ergebnisse in der
Basiskomposition und in jeder weiteren Komposition der Referenzanwendung (SPEC-121 Nr. 3). Maven- und
Gradle-Dependency-Trees werden als Nachweise archiviert. Dieser Lauf gegen das isolierte Repository liegt vor der
Veröffentlichung und blockiert sie (SPEC-065). Nach der Veröffentlichung lösen dieselben Consumer die Artefakte über die
Repository-Adresse für Verbraucher auf, die die Release-Dokumentation nennt (SPEC-201,
[LH-RB-13](lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith) b)); fehlt die Adresse in der Release-Dokumentation
oder löst ein Artefakt darüber nicht auf, ist das Ergebnis dieses Laufs von `make consumer-smoke` `FAIL`. Der
Release-Nachweis weist es als `postPublicationSmoke` mit dem Ergebnis und den betroffenen Koordinaten aus; die
veröffentlichte Version wird nicht überschrieben (SPEC-062), und die Korrektur erscheint als neues Release.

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
([LH-RB-13](lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith)). Das Gate setzt vom Repository nur drei
Eigenschaften voraus: Ein Upload braucht mindestens die Paketdatei und das POM; eine vorhandene Release-Version
ersetzt Cloudsmith nicht, solange die Einstellung „Replace packages by default“ aus ist; Snapshot-Versionen benennt es
mit Zeitstempel und Build-Nummer um. Der übrige Prüfinhalt ist eine Festlegung dieser Spezifikation:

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
  Prüfung (SPEC-064) ist kein Veröffentlichungsziel und zählt nicht als weiteres;
- (h) jedes Artefakt der Matrizen SPEC-107 und SPEC-110 liegt im Kandidaten, und jedes außer einem BOM steht in
  `blf-bom` bzw. `open-iam-bom` (SPEC-067 b)).

Ein fehlendes oder abweichendes Element ist ein Befund (`FAIL`, Exit 1). Gegenprobe: Je ein Fixture ohne Signatur, mit
abweichendem SHA-256, ohne `scm`, ohne `-sources.jar`, mit einer bereits veröffentlichten Version, mit einem zweiten
Veröffentlichungsziel in der Release-Konfiguration und ohne ein Artefakt der Matrix sowie die Lizenz-Fixtures nach
SPEC-062 lassen das Gate fehlschlagen.

Bezug: [LH-QA-16](lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität) (Veröffentlichungsqualität und
Kompatibilität): das BOM regelt SPEC-060, die ABI-Prüfung SPEC-063, die isolierten Consumer-Tests SPEC-064.

### SPEC-066 — Negative Publikationsfixtures

Die Prüfsuite enthält mindestens: (P-01) absichtlich fehlender BOM-Eintrag, (P-02) BOM referenziert nicht
veröffentlichtes JAR, (P-03) Modulzyklus (derselbe Fall wie `ARCH-NEG-02`, SPEC-082), (P-04) verbotene
Spring-/Kafka-Abhängigkeit im Kern (derselbe Fall wie `ARCH-NEG-01`); beide Fixtures sind identisch mit denen aus
SPEC-082 und laufen im Publikationspfad über `module-boundary-check`, (P-05) unbeabsichtigter API-Bruch, dazu an der
Grenze: (P-05a) Bruch mit Patch-Anhebung vor 1.0, (P-05b) Bruch mit Minor-Anhebung ab 1.0, (P-05c) Bruch mit
Major-Anhebung ohne gemeinsame Freigabe nach SPEC-202 Nr. 3, jeweils blockiert, und als zulässiger Gegenfall ein Bruch
mit Minor-Anhebung vor 1.0 mit Migrationsnotiz, (P-06) abweichende Engine-Version zwischen Kompositionen (geprüft durch
`conformance-check`), (P-07) überschreibbarer Release und (P-08) fehlerhafte transitive POM-Auflösung. Jedes Fixture
muss das zugehörige Gate erwartungsgemäß scheitern lassen; ein nicht ausgeführtes Fixture ist kein PASS.

### SPEC-067 — SBOM-Manifest und Artefaktzuordnung

```text
ReleaseArtifact {
  coordinates, packaging, sha256, buildId, sbomPath?, sbomSha256?, metadataEvidencePath?, deliveredTargets?
}
```

`deliveredTargets` führt bei einem Connector-Artefakt die Zielkennungen, die es bedient (SPEC-121 Nr. 5).

- a) `metadataEvidencePath` verweist auf den Metadaten-Nachweis eines POM oder BOM: Koordinaten, `sha256` der Datei, bei
  einem BOM die Liste der verwalteten Artefaktversionen (Koordinaten und Version) und der Signaturnachweis nach
  SPEC-072.
- b) Jeder Release veröffentlicht alle Artefakte der Matrizen SPEC-107 und SPEC-110: Das Release-Manifest führt jedes,
  und jedes außer einem BOM steht im BOM seines Teils (`blf-bom` bzw. `open-iam-bom`).
- c) Die `deliveredTargets` der Connector-Artefakte ergeben zusammen genau die Zielkennungen aus SPEC-121 Nr. 5 a).
- d) Das Release-Gate gleicht Release-Manifest und BOM gegen b) und c) ab: Ein fehlendes Artefakt sowie eine fehlende,
  doppelte oder unbekannte Zielkennung sind je ein Befund (`FAIL`, Exit 1).
- e) Je Zielkennung (SPEC-121 Nr. 5 a)) prüft `make operator-guide-check`, ob die Betreiberanleitung der
  Release-Dokumentation den Abschnitt „Rechte im Ziel begrenzen“ mit der Pflichtkonfiguration nach SPEC-212 enthält,
  und führt das Ergebnis im Release-Nachweis als `operatorGuide` (Liste von `{ target?, section, result }` mit `result`
  `PRESENT` oder `MISSING`, `section` dem Namen des Abschnitts und `target` der Zielkennung, bei einem Abschnitt ohne
  Ziel ohne `target`); fehlt der Abschnitt eines Ziels, schlägt das Gate an (`FAIL`). Für die Ziele `aws-iam`,
  `aws-identity-center`, `azure` und `google` prüft es ebenso den Abschnitt „TLS-Mindestlänge“ (SPEC-267 Nr. 12 b)).
  Unabhängig von den Zielen prüft es die Abschnitte „Rückrufprüfung“ (SPEC-267 Nr. 7 a)) und „OIDC-Issuer mit
  RSA-2048-Endzertifikat“ (SPEC-267 Nr. 12 c)); `operatorGuide` führt beide ohne `target`, und ein fehlender schlägt
  ebenso an.
- f) `packaging=jar` verlangt eine CycloneDX-SBOM; `packaging=pom` verlangt einen dokumentierten
  Metadaten-/SBOM-Nachweis. Die Artefaktliste muss exakt mit dem Publikationsmanifest übereinstimmen. Für jedes JAR ist
  die eindeutige Zuordnung SBOM → Artefakt über Manifest und Digest zu verifizieren. Eine SBOM ist kein signierter
  Build-Nachweis.

### SPEC-068 — CycloneDX-SBOM-Vertrag

Primärformat CycloneDX JSON, Schema-Version gepinnt nach SPEC-169. `metadata.component`, `components`, `dependencies`
und verfügbare Paket-IDs/Hashes werden validiert; fehlende Herkunftsdaten werden als `unknown` gekennzeichnet statt
erfunden. Für die eigenen Artefakte trägt `metadata.component.licenses` die SPDX-Kennung `MIT` (SPEC-062). Ein
Format-/Schema-Upgrade erfordert Consumer-Kompatibilitätsprüfung. Ein SPDX-Export ist nicht festgelegt und keine
Release-Voraussetzung.

Bezug: [LH-FA-18](lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release) (SBOM) und
[LH-QA-17](lastenheft.md#lh-qa-17--sbom-vollständigkeit-und-rückverfolgbarkeit) (SBOM-Vollständigkeit und
Rückverfolgbarkeit); die Schema-Validierung jeder SBOM gehört zu `make sbom-check` (SPEC-073).

### SPEC-069 — Aggregierte Release-SBOM

Aggregat referenziert den vollständigen veröffentlichten Artefaktsatz einschließlich aller Adapter,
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
Geltungsbereich nach SPEC-196: für die Bestandteile jedes veröffentlichten Artefakts und jedes Images des Builds; ein
Werkzeug, das der Build nur aufruft und das in keinem ausgelieferten Artefakt liegt, wird mit seiner eigenen Lizenz
geprüft. Eine Testinstanz und die unveränderten Betriebssystempakete eines Basis-Images nach SPEC-196 werden erfasst und
ausgewiesen, ihre Lizenz blockiert nicht.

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
nicht aus einer Signatur abgeleitet.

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

- a) Der fachliche Kern darf nicht von Spring, Ktor, Kafka, Temporal, JPA, Kubernetes, IAM-Modulen, Adaptermodulen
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
  weitere Abhängigkeit und jede Logik weist `architecture-check` ab (`ARCH-NEG-12`).
- e) `open-iam-access` hängt nicht von `open-iam-governance` ab, weder direkt noch transitiv; nur
  `open-iam-access` schreibt Zuweisungen und Ausnahmen (SPEC-309). Kein Modul der Governance importiert eine
  Workflow-Engine oder eine Client-Bibliothek eines Provisionierungsziels (`ARCH-NEG-18`).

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
  portId, adapterId, tenantId, initialState, command, expectedResult, expectedError, expectedState, expectedAudit,
  expectedOutboxEffects, retryScenario
}
```

Für identische fachliche Eingaben gelten identische Invarianten; Unterschiede bei technischen IDs/Uhrzeiten werden
kanonisiert. `tenantId` nennt den Mandanten, in dem das Fixture läuft; für jeden Port mit mandantengebundenen Daten
gehören die Isolationsfälle `ISO-01` bis `ISO-07` dazu (SPEC-304 Nr. 1).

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
Der Nachweis eines eigenen Adapters (`OWN-ADAPTER-01` bis `OWN-ADAPTER-03`, SPEC-299 Nr. 5) gehört zu
`make contract-test`; die Prüfung der öffentlichen Ports (SPEC-299 Nr. 1 a)) zu `make api-compatibility-check`.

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

`ARCH-NEG-14` Eine Klasse der Anwendungsschicht oder der Domain (Kern oder IAM-Fachmodul) importiert eine Klasse eines
Adaptermoduls (`blf-persistence-postgresql`, `blf-messaging-kafka`, `blf-observability-otel`, `blf-security-oidc`,
`blf-process-temporal` oder ein Connector-Artefakt); Befund `HEX-01`.

`ARCH-NEG-15` Ein Driving Adapter (REST, Consumer, Worker, OIDC-Adapter) importiert einen Driven Adapter oder dessen
Technik, etwa der REST-Adapter den Persistenzadapter oder einen Connector, statt einen Driving Port aufzurufen; Befund
`HEX-03`.

`ARCH-NEG-16` Ein Driven Adapter importiert einen Driving Adapter; Befund `HEX-04`.

`ARCH-NEG-17` Ein Port ist in einem Adaptermodul deklariert (eine Schnittstelle, die ein anderes Modul implementiert
oder aufruft), oder `ProvisioningTarget` ist außerhalb von `open-iam-provisioning` deklariert; Befund `HEX-05`.

`ARCH-NEG-18` `open-iam-access` importiert eine Klasse von `open-iam-governance`; Befund der Regel nach SPEC-076 e).

Jedes dieser Fixtures ist ein Testprojekt, das nur die genannte Kante einführt. Erwarteter Befund: Exit `1` von
`architecture-check` (SPEC-121 Nr. 4) mit Regel-ID, Modul, Datei und verletzter Abhängigkeit (SPEC-075, SPEC-081);
ohne diesen Befund gilt das Fixture als fehlgeschlagen (SPEC-082).

### SPEC-279 — Hexagonale Struktur und Nachweis

Technische Ausführung von
[LH-QA-04](lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) (Schichtung mit
expliziten Driving und Driven Ports und Adaptern). Der Nachweis ist
[LH-QA-04](lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung); Durchsetzung und
Ausnahmen regelt [LH-QA-19](lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung). Das
Lastenheft nennt die Ports „Inbound“ und „Outbound“: Ein Driving Port ist ein Inbound Port, ein Driven Port ein
Outbound Port.

1. **Begriffe:** Sie folgen dem [Glossar des Lastenhefts](lastenheft.md#6-glossar).
   - **Framework:** die Lieferung des Projekts mit allem, was die hexagonale Architektur ausmacht (Kern,
     Anwendungsschicht, Ports und Adapter), und den Werkzeugen; die Komposition, die Referenzanwendung und die
     Testaufbauten gehören nicht dazu.
   - **BLF-Kern (kurz Kern):** die generischen Module des BLF (`blf-api`, `blf-model`, `blf-rules`, `blf-engine`,
     `blf-process`, `blf-catalog`, `blf-security`, SPEC-061); er enthält die Domain (reine Fachregeln, Invarianten) und
     kennt kein IAM.
   - **Anwendungsschicht:** Use Cases und Port-Verträge auf dem Kern; im BLF Teil der Kern-Module, im IAM die
     Fachmodule `open-iam-identity`, `open-iam-access`, `open-iam-governance` und `open-iam-provisioning` über
     `open-iam-api` (SPEC-110).
   - **Hexagon:** Kern und Anwendungsschicht zusammen; seine Grenze nach außen bilden ausschließlich Ports.
   - **Port:** Schnittstelle, die das Hexagon nach außen begrenzt; öffentlich, versioniert und mit Vertragsprüfung
     (SPEC-078, SPEC-299 Nr. 1).
   - **Driving Port:** Schnittstelle der Anwendungsschicht, über die ein Aufrufer einen Use Case auslöst
     (`BusinessLogicRuntime`, SPEC-033; die Use-Case-Verträge von `open-iam-api`).
   - **Driven Port:** Schnittstelle, die Kern oder Anwendungsschicht für Technik und Zielsysteme verlangen und selbst
     besitzen: Persistenz, Messaging, Audit, Observability, Policy, `PseudonymKeyProvider`, `PseudonymVault`,
     `DeletionLogArchive`, `TenantRegistry`, `SecretProvider` (SPEC-095 f)) und `ProvisioningTarget`; für jeden
     gelten die Port-Contract-Fixtures (SPEC-078).
   - **Adapter:** Baustein außerhalb des Hexagons, der einen Port mit einer Technik oder einem Zielsystem verbindet,
     als Driving Adapter oder Driven Adapter; der Anwender kann zu jedem Port einen eigenen Adapter schreiben
     (SPEC-299), und mitgeliefert wird je Technik ein Adapter, dessen Einbindung optional ist.
   - **Driving Adapter:** übersetzt einen Transport in den Aufruf eines Driving Ports: REST, gRPC, Consumer und Worker
     (SPEC-034), darunter der OIDC-Adapter (SPEC-091).
   - **Driven Adapter:** setzt einen Driven Port mit einer Technik oder einem Zielsystem um: Persistenz, Messaging,
     Telemetrie-Export und die Connectoren (SPEC-150).
   - **Werkzeug:** Bestandteil des Frameworks außerhalb des Hexagons, der kein Adapter ist: das Testkit.
   - **Komposition:** verdrahtet Adapter mit Ports (SPEC-101, SPEC-110); sie ist die einzige Stelle, die beide Seiten
     kennt, und enthält keine Fachregel (SPEC-035). Sie bildet die Anwendung, nicht das Framework (SPEC-101).
2. **Abbildung auf die Module** (SPEC-107, SPEC-110); jedes Modul der Matrizen hat genau eine Hauptrolle:

   | Rolle | Module |
   |---|---|
   | Kern | `blf-api`, `blf-model`, `blf-rules`, `blf-engine`, `blf-process`, `blf-catalog`, `blf-security` |
   | Anwendungsschicht der IAM-Module | `open-iam-api`, `open-iam-identity`, `open-iam-access`, `open-iam-governance`, `open-iam-provisioning` (mit dem Port `ProvisioningTarget`) |
   | Driving Adapter | `blf-security-oidc` |
   | Driven Adapter | `blf-persistence-postgresql`, `blf-messaging-kafka`, `blf-process-temporal`, `blf-observability-otel`, `blf-spring-boot-starter`, die Artefakte `open-iam-connector-*` (SPEC-150) |
   | Komposition | kein Modul des Frameworks: die Komposition der Anwendung und die Referenzanwendung (SPEC-283) mit ihrem REST-Driving-Adapter (SPEC-129) |
   | Werkzeug außerhalb des Hexagons | `blf-testing` (SPEC-299 Nr. 2) |
   | Deklaration ohne Rolle im Hexagon | Typmodule und `open-iam-identity-types`, `open-iam-access-types`, `open-iam-provisioning-types` (SPEC-253 Nr. 1, SPEC-110) |
   | Ohne Laufzeitrolle | `blf-bom`, `open-iam-bom` |

   Ein Modul ohne Rolle in dieser Tabelle ist ein Fehler des Prüfaufbaus (Exit `2`, SPEC-121 Nr. 4).

   - a) **Zweite Rolle je Paket:** Klassen einer anderen Rolle als der Hauptrolle liegen in einem eigenen Paket unter
     dem Basispaket des Moduls, `adapter.driving` für einen Driving Adapter, `adapter.driven` für einen Driven Adapter.
     Die Regeln nach Nr. 3 gelten je Paket nach dessen Rolle, der Rest des Moduls folgt der Hauptrolle; eine Kante von
     der Hauptrolle in ein solches Paket gilt wie eine Kante zu einem Adapter (`HEX-01`), außer bei der Hauptrolle
     Komposition.
   - b) Module mit zweiter Rolle (geschlossene Menge; ein weiteres ist eine Änderung dieser Tabelle):

     | Modul | Hauptrolle | Paket der zweiten Rolle |
     |---|---|---|
     | `open-iam-identity` | Anwendungsschicht | `adapter.driving`: Zeitsteuerung, Löschlauf (SPEC-226, SPEC-301) |
     | `open-iam-access` | Anwendungsschicht | `adapter.driving`: Beginn und Ende, Neuberechnung (SPEC-315) |
     | `open-iam-governance` | Anwendungsschicht | `adapter.driving`: Fristen, Ausführung (SPEC-315) |
     | `blf-messaging-kafka` | Driven Adapter | `adapter.driving`: Consumer der Ereignisse (SPEC-094) |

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

4. **Nachweis von
   [LH-QA-04](lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung):** Jede Regel hat
   eine Prüfung und einen Bericht; die Fixtures sind Teil von SPEC-082. Das Gate `architecture-check` (SPEC-076)
   liefert JUnit XML und JSON mit Regel-ID, Modul, Datei und verletzter Abhängigkeit (SPEC-081).

   | Regel | Prüfung | Fixtures | Bericht |
   |---|---|---|---|
   | `HEX-01` | Gradle-Projektkanten, Bytecode- und Importprüfung des `architecture-check` | `ARCH-NEG-14`, `ARCH-NEG-02` | `architecture-check` |
   | `HEX-02` | Importverbote des `architecture-check` für den Kern und die IAM-Fachmodule | `ARCH-NEG-01`, `ARCH-NEG-08`, `ARCH-NEG-10` | `architecture-check` |
   | `HEX-03` | Importprüfung der Driving Adapter | `ARCH-NEG-15` | `architecture-check` |
   | `HEX-04` | Importprüfung der Driven Adapter | `ARCH-NEG-16` | `architecture-check` |
   | `HEX-05` | Prüfung des Orts der Port-Deklaration und der Modulkanten | `ARCH-NEG-17`, `ARCH-NEG-09` | `architecture-check` |
   | `HEX-06` | Importprüfung (SPEC-035), Port-Contracts (SPEC-078) und fachliches Review | `ARCH-NEG-07`, `ARCH-NEG-03`, `ARCH-NEG-04` | `architecture-check`, `contract-test` |

5. **Randformen:** Die Typmodule unterliegen den Regeln für Typmodule (`ARCH-NEG-12`, SPEC-076). `HEX-05` und
   `ARCH-NEG-17` betreffen Schnittstellen, die Kern, Anwendungsschicht oder ein anderer Adapter implementiert oder
   aufruft. Die öffentlichen Klassen, über die die Komposition und der Build der Anwendung einen Adapter nutzen, sind
   kein Port: die Ableitung der Schemadatei in `blf-persistence-postgresql` (SPEC-256) und die Verdrahtung der
   Adapter (SPEC-101); sie sind Klassen, keine Schnittstellen, die ein anderes Modul implementiert.
   Test-Fixtures führen keine produktive Abhängigkeitskante ein (SPEC-061). Eine Ausnahme von einer Regel `HEX-nn` ist
   eine Architektur-Ausnahme nach SPEC-080.

### SPEC-203 — Leistungs-, Skalierungs- und Wiederherstellungsmessung
Technische Ausführung von [LH-QA-05](lastenheft.md#lh-qa-05--api-performance),
[LH-QA-06](lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) und
[LH-QA-08](lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit). Die Messungen nach Nr. 1 bis Nr. 3 sind in
jedem Release Release-Gate: Eine fehlende, nicht ausgeführte oder die Zielwerte verfehlende Messung blockiert die
Veröffentlichung (SPEC-121 Nr. 3).
1. **Leistung:** `make performance-test` fährt das Lastprofil `PERF_LOAD_PROFILE` (SPEC-189) in der Umgebung
   `PERF_TEST_ENVIRONMENT` (SPEC-188) gegen die Referenzanwendung und gegen jede ihrer weiteren
   Kompositionen. Authentisierung (SPEC-091), Policy-Prüfung (SPEC-126) und Audit mit Kette (SPEC-123,
   einschließlich der Prüfpunkte nach SPEC-222) sind im Lastpfad aktiv. Die Appends serialisieren je Mandant am
   Kettenkopf bis zum Commit; die Obergrenze der Append-Rate ist der Kehrwert der Commit-Latenz der Persistenz, und der
   Bericht nennt die gemessene Commit-Latenz und die Wartezeit am Kettenkopf. Das Lastprofil läuft in einem Mandanten;
   die Last mehrerer Mandanten misst es nicht. Der Bericht (JSON und JUnit XML) nennt je
   Operationsart p50, p95 und p99, die Fehlerrate, Commit, Artefakt-Digest und Umgebung; Fehler zählen mit ihrer Dauer
   in die Perzentile. Die Zielwerte sind `API_READ_P95_MS` (SPEC-284) für das Lesen und `API_MUTATION_P95_MS` (SPEC-285)
   für die Mutation; ein p95 ab dem Zielwert ist `FAIL` (Exit 1), ein nicht ausführbarer Lauf `ERROR` (Exit 2, SPEC-121
   Nr. 4). Der Bericht weist die Messwerte der Basiskomposition der Referenzanwendung als Referenzmessung aus.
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
4. **Wiederherstellung:** Die Persistenz wird durch ein Basis-Backup und kontinuierliche WAL-Archivierung gesichert;
   die Archivierung erzwingt spätestens nach `WAL_ARCHIVE_TIMEOUT` (SPEC-211; Einstellung der Referenz: SPEC-282;
   oder eine gleichwertige Streaming-Replikation) die Archivierung des laufenden Segments.
   - a) Der Restore-Test in einer isolierten Umgebung mit dem Datenumfang von `PERF_LOAD_PROFILE` (SPEC-189) simuliert
     den Totalausfall der Datenhaltung und misst das Recovery Point Objective (Abstand zwischen der letzten bestätigten
     Mutation vor dem Abbruch und dem letzten wiederhergestellten Stand) und das Recovery Time Objective (Zeit vom
     Beginn der Wiederherstellung bis zur bestätigten Konsistenzprüfung von Objekten, Schemaversionen, Outbox, Audit und
     Aufträgen).
   - b) Ein RPO über 5 Minuten oder ein RTO über 1 Stunde (Zielwerte von
     [LH-QA-08](lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) ist `FAIL` (Exit 1), ein nicht ausführbarer
     Lauf `ERROR` (Exit 2).
   - c) Nach dem Restore werden Outbox-Ereignisse mindestens einmal erneut zugestellt, und die Empfänger deduplizieren
     (SPEC-026, SPEC-094); Datenverlust entsteht nur in der Datenbank. Backup und Restore der Datenhaltung einer
     Anwendung legt das Framework nicht fest.
   - d) Der Restore-Test läuft mit zwei Mandanten und führt nach der Wiederherstellung die Schritte nach SPEC-222 Nr. 5
     je Mandant aus (`recordRestore`, Löschprotokoll, `verifyChain`) und prüft:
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
5. **Verfügbarkeit:** Der Betreiber wertet minütliche Bereitschaftsprüfungen der weiteren Komposition je Kalendermonat
   aus; eine Minute gilt als verfügbar, wenn der Bereitschaftsendpunkt, der Datenhaltung und Kern einbezieht,
   erfolgreich antwortet. Zeiten des Totalausfalls der Datenhaltung (dafür gilt das RTO) und angekündigte Wartung zählen
   nicht. Abnahmefähig ist der Nachweis durch einen Probebetrieb über mindestens einen Kalendermonat mit Messprotokoll;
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
   SPEC-048, SPEC-120, SPEC-139, SPEC-302, SPEC-318) ein englischer Bezeichner ist (Muster `[A-Z][A-Z0-9_]*`) und eine
   Hinweiskennung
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
| [LH-FA-01](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) | [LH-FA-01.a](#lh-fa-01a--typregistrierung-und-snapshot-ableitung), [SPEC-253](#spec-253--typdeklaration-und-registrierung), [SPEC-254](#spec-254--datentypen-und-typabbildung), [SPEC-255](#spec-255--snapshot-ableitung-version-und-vergleich), [SPEC-256](#spec-256--persistenzschema-ableitung-der-schemadatei), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts) | `make test` (SPEC-024), E2E-001 (SPEC-085), `ARCH-NEG-12` (SPEC-082) | E2E-001 (SPEC-085) → `status` |
| [LH-FA-02](lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | [LH-FA-02.a](#lh-fa-02a--objektänderung), [SPEC-026](#spec-026--unitofwork-und-outbox), [SPEC-125](#spec-125--relationen-und-löschen), [SPEC-126](#spec-126--zugriffsentscheidung-und-geschützte-attribute), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-222](#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel), [SPEC-337](#spec-337--organisationsstruktur-und-vorgesetzte) | E2E-006, E2E-007, E2E-011, E2E-012 (SPEC-085), PROV-E2E-011 (SPEC-155), Restore-Test (SPEC-203 Nr. 4 (c)), PSEUDO-E2E-012 (SPEC-242), SEC-11 (SPEC-057), `make architecture-check` (SPEC-022), `make test` (SPEC-024), IDN-E2E-002 (SPEC-344) | E2E-006, E2E-007, E2E-011, E2E-012 (SPEC-085) → `status`; PROV-E2E-011 (SPEC-155) → `status` |
| [LH-FA-03](lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | [LH-FA-03.a](#lh-fa-03a--recalculation), [SPEC-004](#spec-004--recalculation-job), [SPEC-027](#spec-027--regelpaket), [SPEC-291](#6-externe-verträge), [SPEC-213](#3-defaults-und-konstanten), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-011](#4-fehler-codes-und-logging-felder) | E2E-002 (SPEC-085), `make test` (SPEC-024), E2E-005, E2E-018 (SPEC-085), SEC-07, SEC-07E (SPEC-057), `make rule-package-check` (SPEC-038) | E2E-002, E2E-005, E2E-018 (SPEC-085) → `status` |
| [LH-FA-04](lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | [LH-FA-04.a](#lh-fa-04a--prozessausführung), [SPEC-005](#spec-005--prozessdefinition), [SPEC-124](#spec-124--prozessinstanz), [SPEC-186](#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition), [SPEC-214](#3-defaults-und-konstanten), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts) | E2E-004 (SPEC-085), `make test` (SPEC-024), E2E-005, E2E-013 (SPEC-085) | E2E-004, E2E-005, E2E-013 (SPEC-085) → `status` |
| [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) | [LH-FA-05.a](#lh-fa-05a--provisionierung), [SPEC-093](#spec-093--provisioning-port-und-mapping), [SPEC-094](#spec-094--outbox-wiederholung-und-konvergenz), [SPEC-119](#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen), [SPEC-137](#spec-137--gemeinsamer-connector-vertrag), [SPEC-138](#spec-138--externe-kennung-abgleichsmerkmal-vorab-abgleich-und-verifikation), [SPEC-212](#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-141](#spec-141--zugangsdaten-transportabsicherung-und-redaction), [SPEC-182](#3-defaults-und-konstanten), [SPEC-067](#spec-067--sbom-manifest-und-artefaktzuordnung), [SPEC-121](#spec-121--geschlossene-mengen-und-ergebnisstatus), [SPEC-202](#spec-202--rollen-und-freigaben), [SPEC-319](#spec-319--active-directory-gegenstand-operationen-abgleich-und-aktivierung) | `PROV-E2E` (SPEC-155) und die Integrations-E2E der Ziele (SPEC-117, SPEC-151 bis SPEC-154, SPEC-322), SEC-15, SEC-18 (SPEC-057), SEC-17 (SPEC-057), `make operator-guide-check` (SPEC-067), Abgleich des Release-Manifests mit Artefakten und Zielkennungen im Release-Gate (SPEC-067, SPEC-121 Nr. 5) | LC-E2E-001 bis LC-E2E-014 gegen das Fake-Zielsystem (SPEC-234), PROV-E2E-001 bis PROV-E2E-011 je Connector (SPEC-155 Nr. 6) → `lifecycleCoverage`, `status` |
| [LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | [LH-FA-06.a](#lh-fa-06a--autorisierung-und-audit), [SPEC-123](#spec-123--audit-ereignis), [SPEC-126](#spec-126--zugriffsentscheidung-und-geschützte-attribute), [SPEC-222](#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel), [SPEC-192](#3-defaults-und-konstanten), [SPEC-314](#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz) | SEC-01, SEC-03, SEC-13 (a) bis (i), SEC-29 (SPEC-057), E2E-006, E2E-009 (SPEC-085), Restore-Test (SPEC-203 Nr. 4), GOV-E2E-001 bis GOV-E2E-013 (SPEC-317) | E2E-006, E2E-009 (SPEC-085), SEC-01, SEC-03, SEC-13, SEC-29 (SPEC-057), Restore-Test (SPEC-203 Nr. 4) → `status`, Bericht des Security-Gates (SPEC-055) |
| [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) | [LH-FA-07.a](#lh-fa-07a--schemaversionierung-und-kompatibilitätsvergleich), [SPEC-255](#spec-255--snapshot-ableitung-version-und-vergleich), [SPEC-259](#3-defaults-und-konstanten) | `make test` (SPEC-024) | — (Gate) |
| [LH-FA-08](lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) | [LH-FA-08.a](#lh-fa-08a--api-versionierung), [§6](#6-externe-verträge) Externe Verträge, [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-003](#spec-003--domain-event), [SPEC-020](#6-externe-verträge) | E2E-016 (SPEC-085), `make api-compatibility-check` (SPEC-065), `make test` (SPEC-024) | E2E-016 (SPEC-085) → `status` |
| [LH-FA-09](lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) | [LH-FA-09.a](#lh-fa-09a--framework-als-eingebundene-bibliothek), [SPEC-033](#spec-033--lokaler-driving-port), [SPEC-061](#spec-061--modul-abhängigkeitsregeln), [SPEC-107](#spec-107--blf-modulmatrix) | `make architecture-check` (SPEC-022), E2E-001 bis E2E-010 mit Beispieldomäne ohne IAM-Bezug (SPEC-085), `make api-compatibility-check`, `make consumer-smoke` (SPEC-065), `make conformance-check` (SPEC-036) | E2E-001 bis E2E-010 mit Beispieldomäne ohne IAM-Bezug (SPEC-085) → `status` |
| [LH-FA-10](lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) | [LH-FA-10.a](#lh-fa-10a--transaktionaler-monolith), [SPEC-026](#spec-026--unitofwork-und-outbox), [SPEC-101](#spec-101--bootstrap-in-der-jvm-der-anwendung), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-283](#spec-283--funktionsnachweis-durch-die-referenzanwendung) | `make embedded-smoke` (SPEC-037), E2E-005 und E2E-017 (SPEC-085) | E2E-005 und E2E-017 (SPEC-085) → `status` |
| [LH-FA-11](lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen) | [LH-FA-11.a](#lh-fa-11a--betriebsmodell-konformität), [SPEC-028](#spec-028--konformitätsfixture), [SPEC-121](#spec-121--geschlossene-mengen-und-ergebnisstatus) | `make conformance-check` (SPEC-036), `make e2e-conformance` (SPEC-088) | `make e2e-conformance` (SPEC-088) → `normalizedResultDigest` (SPEC-089) |
| [LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) | [LH-FA-12.a](#lh-fa-12a--autoritativer-business-logic-catalog), [SPEC-027](#spec-027--regelpaket), [SPEC-029](#spec-029--decision-trace), [SPEC-035](#spec-035--geschäftslogik-verbot-in-adaptern), [SPEC-025](#spec-025--framework-api-und-runtime) | `make rule-package-check` (SPEC-038), E2E-003, E2E-008, E2E-019 (SPEC-085), `ARCH-NEG-07` (SPEC-082) | E2E-003, E2E-008, E2E-019 (SPEC-085) → `status` |
| [LH-FA-13](lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling) | [LH-FA-13.a](#lh-fa-13a--versioniertes-threat-model-und-review-gate), [SPEC-039](#spec-039--threat-record), [SPEC-040](#spec-040--security-impact-record), [SPEC-112](#spec-112--threat-model-scope-assets-datenflüsse-und-trust-boundaries), [SPEC-113](#spec-113--stride-risikoregister) | `make threat-model-check` (SPEC-049) | — (Prozess) |
| [LH-FA-14](lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) | [LH-FA-14.a](#lh-fa-14a--sicherer-regelpaket-lifecycle), [SPEC-027](#spec-027--regelpaket), [SPEC-041](#spec-041--regelpaket-freigabenachweis), [SPEC-185](#3-defaults-und-konstanten), [SPEC-336](#spec-336--übernahme-der-freigeberschlüssel) | SEC-02, SEC-06, SEC-36 (SPEC-057), E2E-003, E2E-008 (SPEC-085), `make rule-package-check` (SPEC-038) | E2E-003, E2E-008 (SPEC-085), SEC-02, SEC-06, SEC-36 (SPEC-057) → `status`, Bericht des Security-Gates (SPEC-055) |
| [LH-FA-15](lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) | [LH-FA-15.a](#lh-fa-15a--security-enforcement), [SPEC-042](#spec-042--security-context), [SPEC-043](#spec-043--engine-limits), [SPEC-047](#4-fehler-codes-und-logging-felder), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-267](#spec-267--tls-profil-der-transportabsicherung), [SPEC-276](#3-defaults-und-konstanten), [SPEC-277](#3-defaults-und-konstanten), [SPEC-293](#3-defaults-und-konstanten), [SPEC-052](#spec-052--security-test-harness-und-orakel), [SPEC-202](#spec-202--rollen-und-freigaben) | SEC-01, SEC-03, SEC-05 (a) bis (f), SEC-07, SEC-09, SEC-17 (SPEC-057), `make security-negative-test` (SPEC-050), Bericht `tlsDeviations` (SPEC-155 Nr. 4) | SEC-01, SEC-03, SEC-05, SEC-09, SEC-17 (SPEC-057) → Bericht des Security-Gates (SPEC-055) |
| [LH-FA-16](lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) | [LH-FA-16.a](#lh-fa-16a--maven-modul--und-publikationsmodell), [SPEC-059](#spec-059--maven-artefaktkatalog-und-publikationsstatus), [SPEC-060](#spec-060--bom-inhalt-und-auflösungsregeln), [SPEC-107](#spec-107--blf-modulmatrix), [SPEC-108](#spec-108--publikationsinvarianten) | `make bom-check`, `make consumer-smoke`, `make publication-check` (SPEC-065) | — (Lieferung) |
| [LH-FA-17](lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) | [LH-FA-17.a](#lh-fa-17a--reproduzierbare-publikation-und-api-politik), [SPEC-059](#spec-059--maven-artefaktkatalog-und-publikationsstatus), [SPEC-062](#spec-062--publikationsmetadaten-und-supply-chain), [SPEC-063](#spec-063--abi--und-versionierungsvertrag), [SPEC-064](#spec-064--isolierte-verbraucher--und-conformance-tests), [SPEC-200](#3-defaults-und-konstanten) | `make publication-check`, `make api-compatibility-check` (SPEC-065) | — (Lieferung) |
| [LH-FA-18](lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release) | [LH-FA-18.a](#lh-fa-18a--sbom-release-vertrag), [SPEC-067](#spec-067--sbom-manifest-und-artefaktzuordnung), [SPEC-068](#spec-068--cyclonedx-sbom-vertrag), [SPEC-069](#spec-069--aggregierte-release-sbom), [SPEC-169](#3-defaults-und-konstanten) | `make sbom-check` (SPEC-073) | — (Lieferung) |
| [LH-FA-19](lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft) | [LH-FA-19.a](#lh-fa-19a--schwachstellen--lizenz--und-provenance-vertrag), [SPEC-070](#spec-070--vulnerability-license-policy), [SPEC-071](#spec-071--ausnahme--und-risikoakzeptanzvertrag), [SPEC-072](#spec-072--provenance-und-signatur) | `make supply-chain-check` (SPEC-073) | — (Lieferung) |
| [LH-FA-20](lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) | [LH-FA-20.a](#lh-fa-20a--architecture-fitness-functions), [SPEC-075](#spec-075--architecture-rule-record), [SPEC-076](#spec-076--modulgraph--und-dependency-inversion-check), [SPEC-077](#spec-077--solid-heuristik-und-review-record), [SPEC-111](#spec-111--solid-regelmatrix), [SPEC-279](#spec-279--hexagonale-struktur-und-nachweis) | `make architecture-check`, `make solid-check` (SPEC-081), `ARCH-NEG-01` bis `ARCH-NEG-17` (SPEC-082) | — (Gate) |
| [LH-FA-21](lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | [LH-FA-21.a](#lh-fa-21a--gemeinsame-port-contracts-und-abi-gate), [SPEC-078](#spec-078--port-contract-fixture), [SPEC-079](#spec-079--api-abi-kompatibilitätsvertrag), [SPEC-299](#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten) | `make contract-test`, `make api-compatibility-check` (SPEC-081), `OWN-ADAPTER-01` bis `OWN-ADAPTER-03` (SPEC-299 Nr. 5) | — (Gate) |
| [LH-FA-22](lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) | [SPEC-083](#spec-083--e2e-szenarioformat), [SPEC-084](#spec-084--e2e-runner-und-orakel), [SPEC-085](#spec-085--verbindlicher-framework-e2e-katalog), [SPEC-086](#spec-086--testumgebung-und-kompositionsmatrix), [SPEC-089](#spec-089--e2e-reportvertrag) | `make e2e-embedded`, `make e2e-distributed`, `make e2e-conformance` (SPEC-088) | — (Gate) |
| [LH-FA-23](lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e) | [SPEC-085](#spec-085--verbindlicher-framework-e2e-katalog), [SPEC-087](#spec-087--asynchronität-fehler-und-recovery), [SPEC-088](#spec-088--ci-stufen-make-targets-und-exit-codes), [SPEC-090](#spec-090--abgrenzung-und-abnahme), [SPEC-304](#spec-304--mandantentrennung-im-nachweis) | E2E-003, E2E-005 bis E2E-010 (SPEC-085), `make e2e-report` (SPEC-088), TEN-E2E-008 (SPEC-304 Nr. 3), IDN-E2E-017 (SPEC-344) | E2E-003, E2E-005 bis E2E-010 (SPEC-085) → `status` |
| [LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung) | [SPEC-091](#spec-091--inbound-oidc-vertrauensgrenze), [SPEC-092](#spec-092--providerneutraler-securitycontext), [SPEC-134](#6-externe-verträge), [SPEC-171](#3-defaults-und-konstanten), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-042](#spec-042--security-context) | Authentisierungs-Negativtests (SPEC-096), SEC-01, SEC-19, SEC-27, SEC-30 (SPEC-057), `make oidc-security-check` (SPEC-098), KC-E2E-002 (SPEC-117), GOV-E2E-005 (SPEC-317), SEC-32 (SPEC-057) | SEC-01, SEC-19, SEC-27, SEC-30 (SPEC-057, SPEC-053) → Bericht des Security-Gates (SPEC-055) |
| [LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) | [SPEC-093](#spec-093--provisioning-port-und-mapping), [SPEC-095](#spec-095--berechtigungs--und-mandantengrenzen), [SPEC-133](#6-externe-verträge), [SPEC-220](#spec-220--keycloak-gegenstand-operationen-und-abgleich) | `KC-E2E` (SPEC-117, SPEC-097), SEC-15, SEC-17 (SPEC-057), `make keycloak-e2e-embedded` (SPEC-098), PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), `make operator-guide-check` (SPEC-067) | KC-E2E-001 bis KC-E2E-010 (SPEC-117) und PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6) mit dem Keycloak-Connector → `status` |
| [LH-FA-26](lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) | [SPEC-099](#spec-099--primärer-consumer-vertrag), [SPEC-100](#spec-100--iam-modulgrenzen), [SPEC-101](#spec-101--bootstrap-in-der-jvm-der-anwendung), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-341](#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze) | `make library-first-e2e` mit LIB-E2E-001 bis LIB-E2E-006 (SPEC-105, SPEC-118), `make dependency-check` (SPEC-106), LIB-E2E-007 (SPEC-105) | ausgenommen nach [LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme): LIB-E2E-001 bis LIB-E2E-003, LIB-E2E-005, LIB-E2E-006 der externen Consumer-Anwendungen (SPEC-105) → Bericht von `make library-first-e2e` |
| [LH-FA-27](lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) | [SPEC-102](#spec-102--weitere-komposition-und-remote-api), [SPEC-103](#spec-103--iam-bom-und-publikation), [SPEC-104](#spec-104--api--abi--und-consumer-gates), [SPEC-110](#spec-110--iam-artefaktmatrix), [SPEC-298](#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen), [SPEC-341](#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze) | `make api-compatibility-check`, `make consumer-smoke` (SPEC-065), `make architecture-check` (SPEC-022), `make conformance-check` (SPEC-036), `make e2e-conformance` (SPEC-088), `make library-first-e2e` mit LIB-E2E-001, LIB-E2E-004 und LIB-E2E-006 (SPEC-105), LIB-E2E-007 (SPEC-105) | ausgenommen nach [LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme): LIB-E2E-001, LIB-E2E-004, LIB-E2E-006 der externen Consumer-Anwendungen (SPEC-105) → Bericht von `make library-first-e2e` |
| [LH-FA-28](lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel) | [SPEC-137](#spec-137--gemeinsamer-connector-vertrag), [SPEC-142](#spec-142--scim-operationen-abgleich-und-paginierung), [SPEC-143](#spec-143--scim-fehlerklassen), [SPEC-150](#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien) | `SCIM-E2E` (SPEC-151, SPEC-221), `make scim-e2e-embedded`, PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), SEC-14 bis SEC-18 (SPEC-057), `make operator-guide-check` (SPEC-067) | SCIM-E2E (SPEC-151) und PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6) mit dem SCIM-Connector → `status` |
| [LH-FA-29](lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) | [SPEC-137](#spec-137--gemeinsamer-connector-vertrag), [SPEC-144](#spec-144--ldap-operationen-abgleich-paginierung-und-verweise), [SPEC-145](#spec-145--ldap-fehlerklassen), [SPEC-150](#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien) | `LDAP-E2E` (SPEC-152), `make ldap-e2e-embedded`, PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), SEC-14 bis SEC-18 (SPEC-057), `make operator-guide-check` (SPEC-067) | LDAP-E2E (SPEC-152) und PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6) mit dem LDAP-Connector → `status` |
| [LH-FA-30](lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele) | [SPEC-137](#spec-137--gemeinsamer-connector-vertrag), [SPEC-146](#spec-146--cloud--und-infrastruktur-ziele-gegenstand-rechte-und-abgleich), [SPEC-147](#spec-147--cloud--und-infrastruktur-ziele-fehlerklassen), [SPEC-205](#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele), [SPEC-206](#spec-206--aws-genutzte-operationen-und-abdeckung-der-testumgebung), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts) | `CLOUD-E2E` (SPEC-153), `make cloud-e2e-embedded`, PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), SEC-14 bis SEC-18 (SPEC-057), `make operator-guide-check` (SPEC-067) | CLOUD-E2E (SPEC-153) und PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6) je Ziel → `status`, `operationCoverage` |
| [LH-FA-31](lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel) | [SPEC-137](#spec-137--gemeinsamer-connector-vertrag), [SPEC-148](#spec-148--jdbc-abbildung-anweisungen-transaktion-und-paginierung), [SPEC-149](#spec-149--jdbc-fehlerklassen) | `JDBC-E2E` (SPEC-154), `make jdbc-e2e-embedded`, PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), SEC-14 bis SEC-18 (SPEC-057), `make operator-guide-check` (SPEC-067) | JDBC-E2E (SPEC-154) und PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6) mit dem JDBC-Connector → `status` |
| [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | [SPEC-224](#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge), [SPEC-225](#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund), [SPEC-226](#spec-226--zeitgesteuerte-übergänge-und-löschfrist), [SPEC-227](#spec-227--audit-datenschutz-und-fehlerklassen-des-lebenszyklus), [SPEC-228](#6-externe-verträge), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-229](#3-defaults-und-konstanten) bis [SPEC-233](#3-defaults-und-konstanten), [SPEC-129](#spec-129--transportabbildung-der-fehlercodes), [SPEC-309](#spec-309--zuweisungen-und-zuweisungsschranke), [SPEC-319](#spec-319--active-directory-gegenstand-operationen-abgleich-und-aktivierung), [SPEC-338](#spec-338--identitätsart-dienstidentität-und-verantwortliche), [SPEC-339](#spec-339--datierter-eintritt-austritt-und-wiedereintritt), [SPEC-340](#spec-340--ruhende-beziehungen), [SPEC-341](#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze), [SPEC-345](#spec-345--fehlercodes-zu-organisation-datierung-dienstidentitäten-und-ruhenden-beziehungen) | `LC-E2E` mit LC-E2E-001 bis LC-E2E-014 (SPEC-234), `make lifecycle-e2e-embedded` (SPEC-234), SEC-20 bis SEC-22 (SPEC-057), GOV-E2E-014 (SPEC-317), IDN-E2E-012 (SPEC-344), SEC-39 (SPEC-057) | LC-E2E-001 bis LC-E2E-014 (SPEC-234) → `lifecycleCoverage` |
| [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | [SPEC-235](#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge), [SPEC-236](#spec-236--pseudonymizer-schlüsselbestand-und-tresor), [SPEC-237](#spec-237--verfahren-stabiles-und-rückführbares-pseudonym), [SPEC-238](#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen), [SPEC-239](#spec-239--rückführung), [SPEC-240](#spec-240--löschen-vernichten-und-restore), [SPEC-241](#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung), [SPEC-253](#spec-253--typdeklaration-und-registrierung), [SPEC-256](#spec-256--persistenzschema-ableitung-der-schemadatei), [SPEC-252](#6-externe-verträge), [SPEC-287](#6-externe-verträge), [SPEC-288](#3-defaults-und-konstanten), [SPEC-292](#4-fehler-codes-und-logging-felder), [SPEC-120](#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts), [SPEC-243](#3-defaults-und-konstanten) bis [SPEC-248](#3-defaults-und-konstanten), [SPEC-129](#spec-129--transportabbildung-der-fehlercodes) | `PSEUDO-E2E` (SPEC-242), SEC-23 bis SEC-25 (SPEC-057), `make pseudonymization-e2e-embedded` (SPEC-242) | PSEUDO-E2E-001 bis PSEUDO-E2E-015 (SPEC-242) → `pseudonymizationCoverage` |
| [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) | [LH-FA-34.a](#lh-fa-34a--persistenzschema-aus-den-typen), [SPEC-256](#spec-256--persistenzschema-ableitung-der-schemadatei), [SPEC-254](#spec-254--datentypen-und-typabbildung), [SPEC-259](#3-defaults-und-konstanten), [SPEC-262](#3-defaults-und-konstanten), [SPEC-263](#3-defaults-und-konstanten), [SPEC-299](#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten) | `make test` (SPEC-024), `make contract-test` (SPEC-081, SPEC-299 Nr. 5) | — (Gate) |
| [LH-FA-36](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) | [LH-FA-36.a](#lh-fa-36a--mandantenkontext-und-isolation), [SPEC-300](#spec-300--mandantenkontext-und-isolation), [SPEC-042](#spec-042--security-context), [SPEC-256](#spec-256--persistenzschema-ableitung-der-schemadatei), [SPEC-302](#spec-302--fehlercodes-des-mandantenkontexts-und-der-mandantenverwaltung), [SPEC-304](#spec-304--mandantentrennung-im-nachweis), [SPEC-314](#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz), [SPEC-316](#spec-316--persistenzschema-der-governance), [SPEC-341](#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze) | E2E-010, E2E-020, E2E-021 (SPEC-085), SEC-12 (SPEC-057), `ISO-01` bis `ISO-07` mit `make contract-test` (SPEC-304 Nr. 1), `make test` (SPEC-024), TEN-E2E-008 (SPEC-304 Nr. 3), IDN-E2E-002, IDN-E2E-017 (SPEC-344) | E2E-010, E2E-020, E2E-021 (SPEC-085) → `status` |
| [LH-FA-37](lastenheft.md#lh-fa-37--mandantenverwaltung) | [LH-FA-37.a](#lh-fa-37a--mandantenverwaltung), [SPEC-301](#spec-301--mandantenverwaltung), [SPEC-302](#spec-302--fehlercodes-des-mandantenkontexts-und-der-mandantenverwaltung), [SPEC-303](#6-externe-verträge), [SPEC-305](#3-defaults-und-konstanten), [SPEC-306](#3-defaults-und-konstanten), [SPEC-304](#spec-304--mandantentrennung-im-nachweis) | `TEN-E2E-001` bis `TEN-E2E-008` (SPEC-304 Nr. 3), SEC-31 (SPEC-057), IDN-E2E-017 (SPEC-344) | TEN-E2E-001 bis TEN-E2E-008 (SPEC-304 Nr. 3) → `status` |
| [LH-FA-38](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) | [LH-FA-38.a](#lh-fa-38a--rollenkatalog-und-freigabe), [SPEC-308](#spec-308--rollenkatalog-und-freigabe-der-rollenänderung), [SPEC-309](#spec-309--zuweisungen-und-zuweisungsschranke), [SPEC-314](#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz), [SPEC-316](#spec-316--persistenzschema-der-governance), [SPEC-318](#spec-318--fehlercodes-der-governance), [SPEC-327](#6-externe-verträge), [SPEC-337](#spec-337--organisationsstruktur-und-vorgesetzte), [SPEC-338](#spec-338--identitätsart-dienstidentität-und-verantwortliche) | GOV-E2E-001, LIB-E2E-006 (SPEC-317, SPEC-105), SEC-32, SEC-33 (SPEC-057), `make governance-e2e-embedded` (SPEC-317), IDN-E2E-003, IDN-E2E-016 (SPEC-344) | GOV-E2E-001 (SPEC-317) → `governanceCoverage` |
| [LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) | [LH-FA-39.a](#lh-fa-39a--zugriffsanfrage-und-ausführung), [SPEC-310](#spec-310--zugriffsanfragen-und-genehmigung), [SPEC-309](#spec-309--zuweisungen-und-zuweisungsschranke), [SPEC-314](#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz), [SPEC-315](#spec-315--befristete-zuweisungen-und-zeitsteuerung), [SPEC-318](#spec-318--fehlercodes-der-governance), [SPEC-323](#3-defaults-und-konstanten), [SPEC-329](#6-externe-verträge), [SPEC-337](#spec-337--organisationsstruktur-und-vorgesetzte), [SPEC-338](#spec-338--identitätsart-dienstidentität-und-verantwortliche), [SPEC-339](#spec-339--datierter-eintritt-austritt-und-wiedereintritt) | GOV-E2E-002 bis GOV-E2E-006 (SPEC-317), SEC-32, SEC-33 (SPEC-057), `make contract-test` (SPEC-316 Nr. 3), IDN-E2E-003 bis IDN-E2E-006, IDN-E2E-016 (SPEC-344), SEC-37 (SPEC-057), GOV-E2E-015 (SPEC-317) | GOV-E2E-002 bis GOV-E2E-006 (SPEC-317) → `governanceCoverage` |
| [LH-FA-40](lastenheft.md#lh-fa-40--funktionstrennung-sod) | [LH-FA-40.a](#lh-fa-40a--prüfung-der-funktionstrennung), [SPEC-311](#spec-311--funktionstrennung-und-ausnahmen), [SPEC-309](#spec-309--zuweisungen-und-zuweisungsschranke), [SPEC-316](#spec-316--persistenzschema-der-governance), [SPEC-186](#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition), [SPEC-324](#3-defaults-und-konstanten), [SPEC-330](#6-externe-verträge), [SPEC-340](#spec-340--ruhende-beziehungen), [SPEC-338](#spec-338--identitätsart-dienstidentität-und-verantwortliche) | GOV-E2E-007, GOV-E2E-008 (SPEC-317), SEC-32, SEC-33 (SPEC-057), `make rule-package-check` (SPEC-038), `make contract-test` (SPEC-316 Nr. 3), GOV-E2E-014 (SPEC-317), IDN-E2E-007 (SPEC-344) | GOV-E2E-007, GOV-E2E-008 (SPEC-317) → `governanceCoverage` |
| [LH-FA-41](lastenheft.md#lh-fa-41--befristete-zuweisungen) | [LH-FA-41.a](#lh-fa-41a--zeitsteuerung-befristeter-zuweisungen), [SPEC-315](#spec-315--befristete-zuweisungen-und-zeitsteuerung), [SPEC-309](#spec-309--zuweisungen-und-zuweisungsschranke), [SPEC-325](#3-defaults-und-konstanten), [SPEC-326](#3-defaults-und-konstanten), [SPEC-328](#6-externe-verträge) | GOV-E2E-009 (SPEC-317), SEC-35 (SPEC-057) | GOV-E2E-009 (SPEC-317) → `governanceCoverage` |
| [LH-FA-42](lastenheft.md#lh-fa-42--rezertifizierung) | [LH-FA-42.a](#lh-fa-42a--rezertifizierungskampagne), [SPEC-312](#spec-312--rezertifizierung), [SPEC-315](#spec-315--befristete-zuweisungen-und-zeitsteuerung), [SPEC-314](#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz), [SPEC-331](#6-externe-verträge), [SPEC-338](#spec-338--identitätsart-dienstidentität-und-verantwortliche), [SPEC-340](#spec-340--ruhende-beziehungen) | GOV-E2E-010, GOV-E2E-011 (SPEC-317), SEC-32 (SPEC-057), IDN-E2E-015 (SPEC-344) | GOV-E2E-010, GOV-E2E-011 (SPEC-317) → `governanceCoverage` |
| [LH-FA-43](lastenheft.md#lh-fa-43--berechtigungsberichte) | [LH-FA-43.a](#lh-fa-43a--berechtigungsberichte), [SPEC-313](#spec-313--berechtigungsberichte), [SPEC-314](#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz), [SPEC-332](#6-externe-verträge), [SPEC-338](#spec-338--identitätsart-dienstidentität-und-verantwortliche), [SPEC-339](#spec-339--datierter-eintritt-austritt-und-wiedereintritt) | GOV-E2E-012, GOV-E2E-013 (SPEC-317), SEC-34 (SPEC-057), IDN-E2E-006, IDN-E2E-013 (SPEC-344) | GOV-E2E-012 (SPEC-317) → `governanceCoverage` |
| [LH-FA-44](lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel) | [LH-FA-44.a](#lh-fa-44a--provisionierung-nach-active-directory), [SPEC-319](#spec-319--active-directory-gegenstand-operationen-abgleich-und-aktivierung), [SPEC-320](#spec-320--active-directory-fehlerklassen), [SPEC-137](#spec-137--gemeinsamer-connector-vertrag), [SPEC-212](#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers) | AD-E2E-001 bis AD-E2E-013 (SPEC-322), `make ad-e2e-embedded`, `make ad-e2e-distributed`, PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), SEC-14 bis SEC-18 (SPEC-057), `make operator-guide-check` (SPEC-067) | AD-E2E (SPEC-322) und PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6) mit dem Active-Directory-Connector → `status` |
| [LH-FA-47](lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) | [LH-FA-47.a](#lh-fa-47a--organisationsstruktur-und-vorgesetzte), [SPEC-337](#spec-337--organisationsstruktur-und-vorgesetzte), [SPEC-308](#spec-308--rollenkatalog-und-freigabe-der-rollenänderung), [SPEC-310](#spec-310--zugriffsanfragen-und-genehmigung), [SPEC-341](#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze), [SPEC-342](#6-externe-verträge), [SPEC-345](#spec-345--fehlercodes-zu-organisation-datierung-dienstidentitäten-und-ruhenden-beziehungen) | IDN-E2E-001 bis IDN-E2E-005, IDN-E2E-017 (SPEC-344), SEC-37 (SPEC-057), `make contract-test` (SPEC-341 Nr. 5), GOV-E2E-015 (SPEC-317) | IDN-E2E-001 bis IDN-E2E-005 (SPEC-344) → `identityCoverage` |
| [LH-FA-48](lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) | [LH-FA-48.a](#lh-fa-48a--datierter-eintritt-austritt-und-wiedereintritt), [SPEC-339](#spec-339--datierter-eintritt-austritt-und-wiedereintritt), [SPEC-224](#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge), [SPEC-225](#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund), [SPEC-226](#spec-226--zeitgesteuerte-übergänge-und-löschfrist), [SPEC-227](#spec-227--audit-datenschutz-und-fehlerklassen-des-lebenszyklus), [SPEC-309](#spec-309--zuweisungen-und-zuweisungsschranke), [SPEC-315](#spec-315--befristete-zuweisungen-und-zeitsteuerung), [SPEC-345](#spec-345--fehlercodes-zu-organisation-datierung-dienstidentitäten-und-ruhenden-beziehungen) | IDN-E2E-006 bis IDN-E2E-012 (SPEC-344), SEC-38 (SPEC-057) | IDN-E2E-006 bis IDN-E2E-012 (SPEC-344) → `identityCoverage` |
| [LH-FA-49](lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) | [LH-FA-49.a](#lh-fa-49a--dienstidentitäten), [SPEC-338](#spec-338--identitätsart-dienstidentität-und-verantwortliche), [SPEC-308](#spec-308--rollenkatalog-und-freigabe-der-rollenänderung), [SPEC-309](#spec-309--zuweisungen-und-zuweisungsschranke), [SPEC-312](#spec-312--rezertifizierung), [SPEC-313](#spec-313--berechtigungsberichte), [SPEC-343](#6-externe-verträge), [SPEC-345](#spec-345--fehlercodes-zu-organisation-datierung-dienstidentitäten-und-ruhenden-beziehungen) | IDN-E2E-013 bis IDN-E2E-016 (SPEC-344), SEC-37, SEC-39 (SPEC-057) | IDN-E2E-013 bis IDN-E2E-016 (SPEC-344) → `identityCoverage` |
| [LH-QA-01](lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) | [SPEC-186](#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition), [SPEC-121](#spec-121--geschlossene-mengen-und-ergebnisstatus), [SPEC-253](#spec-253--typdeklaration-und-registrierung) | `make rule-package-check` (SPEC-038), `make security-negative-test` (SPEC-050), E2E-014 (SPEC-085) | — |
| [LH-QA-02](lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) | [SPEC-026](#spec-026--unitofwork-und-outbox), [SPEC-087](#spec-087--asynchronität-fehler-und-recovery), [SPEC-094](#spec-094--outbox-wiederholung-und-konvergenz) | E2E-005 (SPEC-085), SEC-03, SEC-07, SEC-07E (SPEC-057) | — |
| [LH-QA-03](lastenheft.md#lh-qa-03--observability-und-datenschutz) | [SPEC-029](#spec-029--decision-trace), [SPEC-128](#spec-128--logfelder), [SPEC-131](#spec-131--trace--und-span-felder), [SPEC-132](#spec-132--telemetrie-export) | E2E-009 (SPEC-085), SEC-04 (SPEC-057), E2E-015 (SPEC-085) | — |
| [LH-QA-04](lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) | [SPEC-279](#spec-279--hexagonale-struktur-und-nachweis), [SPEC-076](#spec-076--modulgraph--und-dependency-inversion-check), [SPEC-022](#7-festlegungen-der-harness-werkzeuge), [SPEC-033](#spec-033--lokaler-driving-port), [SPEC-034](#spec-034--externe-commands-über-driving-adapter) | `make architecture-check`, `ARCH-NEG-01` bis `ARCH-NEG-17` (SPEC-082) | `make architecture-check` über die Module und die Komposition der Referenzanwendung (SPEC-279), `ARCH-NEG-14` bis `ARCH-NEG-17` (SPEC-082) → Bericht des Gates mit `ruleId` (SPEC-081) |
| [LH-QA-05](lastenheft.md#lh-qa-05--api-performance) | [SPEC-188](#3-defaults-und-konstanten), [SPEC-189](#3-defaults-und-konstanten), [SPEC-203](#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung) Nr. 1, [SPEC-284](#3-defaults-und-konstanten), [SPEC-285](#3-defaults-und-konstanten) | `make performance-test` (SPEC-203) | — |
| [LH-QA-06](lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) | [SPEC-190](#3-defaults-und-konstanten), [SPEC-203](#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung) Nr. 2 und Nr. 3 | `make performance-test` (SPEC-203) | — |
| [LH-QA-07](lastenheft.md#lh-qa-07--berechtigungsisolation) | [SPEC-126](#spec-126--zugriffsentscheidung-und-geschützte-attribute), [SPEC-095](#spec-095--berechtigungs--und-mandantengrenzen), [SPEC-042](#spec-042--security-context), [SPEC-300](#spec-300--mandantenkontext-und-isolation), [SPEC-304](#spec-304--mandantentrennung-im-nachweis) | SEC-01, SEC-12, SEC-29, SEC-31 (SPEC-057), E2E-006, E2E-010, E2E-020, E2E-021 (SPEC-085), `ISO-01` bis `ISO-07` (SPEC-304 Nr. 1), TEN-E2E-008, GOV-E2E-013 (SPEC-317), SEC-34 (SPEC-057), IDN-E2E-002, IDN-E2E-017 (SPEC-344) | — |
| [LH-QA-08](lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) | [SPEC-203](#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung) Nr. 4 und Nr. 5, [SPEC-211](#3-defaults-und-konstanten), [SPEC-222](#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel) | Restore-Test und Probebetrieb (SPEC-203) | — |
| [LH-QA-09](lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) | [SPEC-101](#spec-101--bootstrap-in-der-jvm-der-anwendung), [SPEC-033](#spec-033--lokaler-driving-port), [SPEC-086](#spec-086--testumgebung-und-kompositionsmatrix) | `make embedded-smoke` (SPEC-037), `make e2e-embedded` (SPEC-088) | — |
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
| [LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) | [SPEC-083](#spec-083--e2e-szenarioformat), [SPEC-084](#spec-084--e2e-runner-und-orakel), [SPEC-088](#spec-088--ci-stufen-make-targets-und-exit-codes), [SPEC-089](#spec-089--e2e-reportvertrag), [SPEC-283](#spec-283--funktionsnachweis-durch-die-referenzanwendung), [SPEC-307](#spec-307--nachweis-je-baustein), [SPEC-317](#spec-317--governance-e2e-szenarien-und-gates), [SPEC-322](#spec-322--active-directory-integrations-e2e-szenarien) | `make e2e-embedded`, `make e2e-distributed`, `make e2e-report` (SPEC-088), Abdeckungsmatrix `functionCoverage` mit Gegenprobe (SPEC-283 Nr. 4), `componentCoverage` je Baustein (SPEC-307), `governanceCoverage` (SPEC-317) | — |
| [LH-QA-22](lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) | [SPEC-083](#spec-083--e2e-szenarioformat), [SPEC-084](#spec-084--e2e-runner-und-orakel), [SPEC-087](#spec-087--asynchronität-fehler-und-recovery) | `make e2e-conformance` (SPEC-088), E2E-005 (SPEC-085) | — |
| [LH-QA-23](lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion) | [SPEC-050](#spec-050--security-negativtests), [SPEC-096](#spec-096--authentisierungs--und-connector-negativtests), [SPEC-091](#spec-091--inbound-oidc-vertrauensgrenze), [SPEC-128](#spec-128--logfelder) | `make security-negative-test` (SPEC-050), SEC-01, SEC-04, SEC-09, SEC-12, SEC-15, SEC-19, SEC-27 (SPEC-057), Authentisierungs-Negativtests (SPEC-096), `make oidc-security-check` (SPEC-098), KC-E2E-006 (SPEC-117) | — |
| [LH-QA-24](lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) | [SPEC-097](#spec-097--keycloak-integrations-e2e), [SPEC-117](#spec-117--keycloak-integrations-e2e-szenarien-und-harness), [SPEC-220](#spec-220--keycloak-gegenstand-operationen-und-abgleich) | `KC-E2E` (SPEC-117), `make keycloak-e2e-embedded` | — |
| [LH-QA-25](lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung) | [SPEC-099](#spec-099--primärer-consumer-vertrag), [SPEC-101](#spec-101--bootstrap-in-der-jvm-der-anwendung), [SPEC-105](#spec-105--library-first-e2e-oracle), [SPEC-106](#spec-106--dependency--sbom--und-security-gates) | `make library-first-e2e` mit LIB-E2E-001 und LIB-E2E-002 (SPEC-105), `make dependency-check` mit Gegenprobe (SPEC-106) | — |
| [LH-QA-26](lastenheft.md#lh-qa-26--wartbarkeit-iam-publikations--und-kompatibilitätsqualität) | [SPEC-103](#spec-103--iam-bom-und-publikation), [SPEC-104](#spec-104--api--abi--und-consumer-gates), [SPEC-106](#spec-106--dependency--sbom--und-security-gates), [SPEC-110](#spec-110--iam-artefaktmatrix), [SPEC-090](#spec-090--abgrenzung-und-abnahme) | `make api-compatibility-check`, `make consumer-smoke` (SPEC-065) an den Grenzen der BLF-Versionsspanne (SPEC-104), `make dependency-check` (SPEC-106), `make release-evidence-check` mit Gegenprobe (SPEC-090) | — |
| [LH-QA-27](lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e) | [SPEC-151](#spec-151--scim-integrations-e2e-szenarien), [SPEC-155](#spec-155--harness-gates-und-nachweise-der-zielfamilien), [SPEC-221](#spec-221--scim-testinstanz-und-konformitätslauf-der-integrations-e2e) | `SCIM-E2E` (SPEC-151), `make scim-e2e-embedded`, PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), `make operator-guide-check` (SPEC-067, SPEC-155 Nr. 8) | — |
| [LH-QA-28](lastenheft.md#lh-qa-28--reproduzierbare-ldap-integrations-e2e) | [SPEC-152](#spec-152--ldap-integrations-e2e-szenarien), [SPEC-155](#spec-155--harness-gates-und-nachweise-der-zielfamilien) | `LDAP-E2E` (SPEC-152), `make ldap-e2e-embedded`, PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), `make operator-guide-check` (SPEC-067, SPEC-155 Nr. 8) | — |
| [LH-QA-29](lastenheft.md#lh-qa-29--reproduzierbare-cloud--und-infrastruktur-integrations-e2e) | [SPEC-153](#spec-153--cloud--und-infrastruktur-integrations-e2e-szenarien), [SPEC-155](#spec-155--harness-gates-und-nachweise-der-zielfamilien), [SPEC-205](#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele), [SPEC-206](#spec-206--aws-genutzte-operationen-und-abdeckung-der-testumgebung) | `CLOUD-E2E` (SPEC-153), `make cloud-e2e-embedded`, PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), `make operator-guide-check` (SPEC-067, SPEC-155 Nr. 8) | — |
| [LH-QA-30](lastenheft.md#lh-qa-30--reproduzierbare-datenbank-integrations-e2e) | [SPEC-154](#spec-154--jdbc-integrations-e2e-szenarien), [SPEC-155](#spec-155--harness-gates-und-nachweise-der-zielfamilien) | `JDBC-E2E` (SPEC-154), `make jdbc-e2e-embedded`, PROV-E2E-001 bis PROV-E2E-011 (SPEC-155 Nr. 6), `make operator-guide-check` (SPEC-067, SPEC-155 Nr. 8) | — |
| [LH-QA-31](lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen) | [SPEC-204](#spec-204--usability-prüfung), [SPEC-129](#spec-129--transportabbildung-der-fehlercodes) | `make usability-check` und Quickstart-Läufe (SPEC-204) | — |
| [LH-QA-32](lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) | [SPEC-224](#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge), [SPEC-234](#spec-234--lebenszyklus-e2e-szenarien-und-gates), [SPEC-226](#spec-226--zeitgesteuerte-übergänge-und-löschfrist), [SPEC-227](#spec-227--audit-datenschutz-und-fehlerklassen-des-lebenszyklus), [SPEC-205](#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele), [SPEC-321](#spec-321--active-directory-testinstanz-der-integrations-e2e) | `LC-E2E` (SPEC-234), `make lifecycle-e2e-embedded`, `make lifecycle-e2e-distributed`, `make lifecycle-e2e-report` (SPEC-234), SEC-21 (SPEC-057) | — |
| [LH-QA-33](lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e) | [SPEC-235](#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge), [SPEC-242](#spec-242--pseudonymisierungs-e2e-szenarien-und-gates), [SPEC-239](#spec-239--rückführung), [SPEC-240](#spec-240--löschen-vernichten-und-restore), [SPEC-205](#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele) | `PSEUDO-E2E` mit PSEUDO-E2E-001 bis PSEUDO-E2E-015 (SPEC-242), `make pseudonymization-e2e-embedded`, `make pseudonymization-e2e-distributed`, `make pseudonymization-e2e-report` (SPEC-242), SEC-23 bis SEC-25 einschließlich SEC-23 (d) (SPEC-057) | — |
| [LH-QA-34](lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) | [SPEC-256](#spec-256--persistenzschema-ableitung-der-schemadatei), [SPEC-255](#spec-255--snapshot-ableitung-version-und-vergleich), [SPEC-259](#3-defaults-und-konstanten) | `make test` (SPEC-024: Ableitung zweimal byte-gleich) | — |
| [LH-QA-36](lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e) | [SPEC-321](#spec-321--active-directory-testinstanz-der-integrations-e2e), [SPEC-322](#spec-322--active-directory-integrations-e2e-szenarien), [SPEC-155](#spec-155--harness-gates-und-nachweise-der-zielfamilien), [SPEC-307](#spec-307--nachweis-je-baustein) | `make ad-e2e-embedded`, `make ad-e2e-distributed`, `make connector-e2e-report` (SPEC-155), `make operator-guide-check` (SPEC-067) | — |
| [LH-QA-37](lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) | [SPEC-317](#spec-317--governance-e2e-szenarien-und-gates) | `make governance-e2e-embedded`, `make governance-e2e-distributed`, `make governance-e2e-report` (SPEC-317), GOV-E2E-014 (SPEC-317), GOV-E2E-015 (SPEC-317) | — |
| [LH-QA-38](lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten) | [SPEC-344](#spec-344--organisation-datierung-und-dienstidentitäten-e2e-szenarien-und-gates) | `make identity-e2e-embedded`, `make identity-e2e-distributed`, `make identity-e2e-report` (SPEC-344); nur für [LH-FA-47](lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) bis [LH-FA-49](lastenheft.md#lh-fa-49--nicht-menschliche-identitäten); [LH-FA-45](lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) und [LH-FA-46](lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) führt diese Zeile nicht | — |
| [LH-RB-01](lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle) | [SPEC-199](#3-defaults-und-konstanten), [SPEC-086](#spec-086--testumgebung-und-kompositionsmatrix), [SPEC-101](#spec-101--bootstrap-in-der-jvm-der-anwendung) | Laufzeitmatrix je JDK- und Kotlin-Achse (SPEC-064, SPEC-199), `make embedded-smoke` (SPEC-037), Kubernetes-Deployment-Smoke in `make e2e-distributed` (SPEC-088) | — |
| [LH-RB-02](lastenheft.md#lh-rb-02--zurückgezogen-randbedingung) | zurückgezogen | — | — |
| [LH-RB-03](lastenheft.md#lh-rb-03--telemetrie-über-otlp) | [SPEC-132](#spec-132--telemetrie-export), [SPEC-131](#spec-131--trace--und-span-felder), [SPEC-076](#spec-076--modulgraph--und-dependency-inversion-check) | E2E-009 (SPEC-085), `ARCH-NEG-08` (SPEC-082), E2E-015 (SPEC-085) | E2E-009 (SPEC-085): Audit und Secret-Redaktion in Traces und Logs; E2E-015 (SPEC-085): Export über OTLP und Korrelation → `status` |
| [LH-RB-04](lastenheft.md#lh-rb-04--zurückgezogen-randbedingung) | zurückgezogen | — | — |
| [LH-RB-05](lastenheft.md#lh-rb-05--zurückgezogen-randbedingung) | zurückgezogen | — | — |
| [LH-RB-06](lastenheft.md#lh-rb-06--zurückgezogen-randbedingung) | zurückgezogen | — | — |
| [LH-RB-07](lastenheft.md#lh-rb-07--authentisierung-über-oidc) | [SPEC-091](#spec-091--inbound-oidc-vertrauensgrenze), [SPEC-092](#spec-092--providerneutraler-securitycontext), [SPEC-096](#spec-096--authentisierungs--und-connector-negativtests), [SPEC-117](#spec-117--keycloak-integrations-e2e-szenarien-und-harness) | Authentisierungs-Negativtests (SPEC-096), SEC-30 (SPEC-057), `KC-E2E` (SPEC-117), `make oidc-security-check` (SPEC-098) | — |
| [LH-RB-08](lastenheft.md#lh-rb-08--scim-20-standard) | [SPEC-142](#spec-142--scim-operationen-abgleich-und-paginierung), [SPEC-143](#spec-143--scim-fehlerklassen) | `SCIM-E2E` (SPEC-151, SPEC-221) | — |
| [LH-RB-09](lastenheft.md#lh-rb-09--ldap-v3-standard) | [SPEC-144](#spec-144--ldap-operationen-abgleich-paginierung-und-verweise), [SPEC-145](#spec-145--ldap-fehlerklassen) | `LDAP-E2E` (SPEC-152) | — |
| [LH-RB-10](lastenheft.md#lh-rb-10--öffentliche-ziel-apis-der-cloud--und-infrastruktur-ziele) | [SPEC-146](#spec-146--cloud--und-infrastruktur-ziele-gegenstand-rechte-und-abgleich), [SPEC-153](#spec-153--cloud--und-infrastruktur-integrations-e2e-szenarien) | `CLOUD-E2E` (SPEC-153) | — |
| [LH-RB-11](lastenheft.md#lh-rb-11--jdbc-als-zugriffsschnittstelle-der-datenbank-ziele) | [SPEC-148](#spec-148--jdbc-abbildung-anweisungen-transaktion-und-paginierung), [SPEC-154](#spec-154--jdbc-integrations-e2e-szenarien) | `JDBC-E2E` (SPEC-154) | — |
| [LH-RB-12](lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | [SPEC-125](#spec-125--relationen-und-löschen), [SPEC-240](#spec-240--löschen-vernichten-und-restore), [SPEC-250](#spec-250--abgleich-mit-der-dsgvo-und-den-bsi-bausteinen), [SPEC-123](#spec-123--audit-ereignis), [SPEC-222](#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel), [SPEC-227](#spec-227--audit-datenschutz-und-fehlerklassen-des-lebenszyklus), [SPEC-235](#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge), [SPEC-341](#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze) | SEC-04, SEC-21, SEC-23 (SPEC-057), `LC-E2E` (SPEC-234), `PSEUDO-E2E` (SPEC-242), Restore-Test (SPEC-203 Nr. 4 (c)), PSEUDO-E2E-008, PSEUDO-E2E-012 (SPEC-242), E2E-011 (SPEC-085), PROV-E2E-011 (SPEC-155), Inspektion: schriftliche Bestätigung der Einordnung durch den Datenschutzbeauftragten des Auftraggebers vor der Abnahme (SPEC-250) | — |
| [LH-RB-13](lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith) | [SPEC-201](#3-defaults-und-konstanten), [SPEC-062](#spec-062--publikationsmetadaten-und-supply-chain), [SPEC-065](#spec-065--publikations--und-bom-gates), [SPEC-064](#spec-064--isolierte-verbraucher--und-conformance-tests) | `make publication-check` mit Prüfinhalt und Gegenproben, darunter das einzige Veröffentlichungsziel (SPEC-065 (g)), und `make consumer-smoke` gegen das Test-Repository vor der Veröffentlichung, blockierend; nach der Veröffentlichung `make consumer-smoke` über die Repository-Adresse der Release-Dokumentation mit `postPublicationSmoke` im Release-Nachweis (SPEC-064) | — |
| [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) | [SPEC-250](#spec-250--abgleich-mit-der-dsgvo-und-den-bsi-bausteinen), [SPEC-251](#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1), [SPEC-267](#spec-267--tls-profil-der-transportabsicherung), [SPEC-293](#3-defaults-und-konstanten), [SPEC-052](#spec-052--security-test-harness-und-orakel), [SPEC-202](#spec-202--rollen-und-freigaben) | Inspektion des Abgleichs (SPEC-250, SPEC-251) einschließlich seiner Vollständigkeit durch den Security Owner (SPEC-251, SPEC-202 Nr. 10), SEC-17, SEC-27 (SPEC-057) | — |
| [LH-RB-15](lastenheft.md#lh-rb-15--lizenz-mit) | [SPEC-062](#spec-062--publikationsmetadaten-und-supply-chain), [SPEC-068](#spec-068--cyclonedx-sbom-vertrag), [SPEC-065](#spec-065--publikations--und-bom-gates) | `make publication-check` (SPEC-065) mit Prüfung von POM `licenses`, SBOM-Lizenz, Datei `LICENSE` und Lizenztext in jedem Artefakt (`META-INF/LICENSE`, XML-Kommentar im POM) samt Gegenproben (SPEC-062) | — |
| [LH-RB-16](lastenheft.md#lh-rb-16--active-directory-zugriff) | [SPEC-319](#spec-319--active-directory-gegenstand-operationen-abgleich-und-aktivierung), [SPEC-320](#spec-320--active-directory-fehlerklassen), [SPEC-141](#spec-141--zugangsdaten-transportabsicherung-und-redaction), [SPEC-267](#spec-267--tls-profil-der-transportabsicherung) | AD-E2E-011 (SPEC-322), SEC-17 (SPEC-057) | — |

## 8. Security-Gates und Negativtests – verbindlicher Implementierungsvertrag

### SPEC-049 — Security-Review-Gate
`make threat-model-check`: prüft DFD- und Threat-IDs, gültige Referenzen, Pflichtfelder (SPEC-039), dokumentierte
Review-Entscheidung und nicht akzeptierte hohe/kritische Risiken. Die maschinelle Prüfung ersetzt keine fachliche
Risikoentscheidung. Quelle der ThreatRecords sind die Register in SPEC-113, SPEC-115 und SPEC-156; das Gate liest sie
aus dieser Spezifikation.

Bezug: [LH-QA-12](lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) (Threat-Model-Abdeckung und
Security-Gates); der Review-Prozess steht in SPEC-114.

### SPEC-050 — Security-Negativtests
`make security-negative-test`: ungültige Regelpakete, SoD-Verletzungen, unautorisierte Mutationen, Zugriffe über die
Mandantengrenze, Missbrauch der Mandantenverwaltung, Offenlegung geschützter Attribute und Existenzaussagen beim Lesen
(Rollenmatrix, SEC-29), Replay, manipulierte Connector-Daten, Zugangsdaten-Leck, Rechte-Eskalation des Connectors, nicht
berechtigte manuelle Entscheidung über quarantänierte Aufträge, unzulässiges Aufheben einer Sicherheitssperre,
Offenlegung des Grundes der Deaktivierung und vorzeitiges Löschen durch die Zeitsteuerung des Lebenszyklus, Umgehung der
Vier-Augen-Regel und der Zuweisungsschranke, Offenlegung von Begründungen und Berechtigungsberichten, Fehler der
Zeitsteuerung der Governance, Beeinflussung der Genehmigung über Vorgesetzte und Verantwortliche, Missbrauch datierter
Übergänge, Wiederaufleben ruhender Rechte, Offenlegung pseudonymisierter Werte, Missbrauch der Rückführung und Ausfall
des Zusatzwissens, manipulierte OIDC-Discovery- und JWKS-Antworten, Injection über Attributwerte, unverschlüsselte
Verbindung zum Ziel, Ressourcenerschöpfung und Secret-Redaction. Die Basiskomposition und jede weitere Komposition
werden mit denselben fachlichen Fixtures getestet; netzwerkbezogene Tests gelten zusätzlich für die weiteren
Kompositionen. Die Läufe gegen weitere Kompositionen finden in jedem Release je Komposition der Referenzanwendung statt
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
   - e) Ein zusätzlicher Lauf gegen ein echtes Testkonto eines Anbieters (SPEC-205) nutzt dessen öffentliche PKI.

### SPEC-053 — Abdeckungsmatrix der Kompositionen

Die Läufe `embedded` (Basiskomposition) und `distributed` (je weiterer Komposition der Referenzanwendung, SPEC-121 Nr.
3) führen `SEC-01` bis `SEC-06`, `SEC-09`, `SEC-11` bis `SEC-13`, `SEC-29`, `SEC-31` und `SEC-36` jeweils gegen ihre
echten Adapter aus;

- a) `SEC-20` bis `SEC-22` (Lebenszyklus der Identität), `SEC-23` bis `SEC-25` (Pseudonymisierung), `SEC-26` (Typmodule
  und DDL), `SEC-32` bis `SEC-35` (Governance) und `SEC-37` bis `SEC-39` (Organisation, Datierung, Dienstidentitäten und
  ruhende Beziehungen) laufen in der Basiskomposition und in jeder weiteren Komposition der Referenzanwendung;
- b) `SEC-14` bis `SEC-18` laufen je Connector (SPEC-121 Nr. 5), `SEC-19`, `SEC-27` und `SEC-30` für den
  OIDC-Adapter (SPEC-109), jeweils in der Basiskomposition und in jeder weiteren Komposition der Referenzanwendung.
- c) `SEC-07` und `SEC-08` sind für jede weitere Komposition der Referenzanwendung (`distributed`) verpflichtend;
  `SEC-10` ist ein Supply-Chain-/Architekturreview für die gemeinsame JVM mit prüfbarem Nachweis, **kein technisch
  durchführbarer Sandbox-Escape-Test**.
- d) Für die Basiskomposition wird Replay/Idempotenz zusätzlich im Rahmen von `SEC-07E` auf lokaler Outbox/Worker-Ebene
  geprüft.
- e) `SEC-12` prüft die Mandantentrennung in einer Installation mit mehreren Mandanten (SPEC-300) und `SEC-31` die
  Mandantenverwaltung (SPEC-301); beide sind wie jeder Pflichtfall ein Pflichtcheck.
- f) Gemeinsame fachliche Fixtures dürfen keine Infrastrukturunterschiede verdecken.

### SPEC-054 — Gate-Stufen und Exit-Codes

| Stufe | Verbindliche Prüfung | Ergebnis bei Fehler |
|---|---|---|
| Pull Request | Threat-Model-Referenzen, Security-Impact-Record, Fixture-Schema, statische Regelpaketprüfung, schnelle Negativtests der Basiskomposition | Blockiert Merge |
| Main / Integration | Vollständige Security-Negativtests der Basiskomposition und jeder weiteren Komposition der Referenzanwendung (SPEC-121 Nr. 3) inklusive Replay, Broker-AuthN, Persistenz und Redaction | Blockiert Release-Kandidat |
| Release | Alle Pflichtprüfungen aus Main, Risikoregister/Owner/Review aktuell, Artefakt-Provenienz mit gültiger Signatur und Attestation nach SPEC-072 (Verfahren SPEC-168, Vertrauensanker SPEC-198), Nachweise archiviert | Blockiert Freigabe |

`make threat-model-check`, `make security-negative-test`, `make security-report-check` liefern Exit-Codes nach SPEC-121
Nr. 4: **0** nur bei vollständig bestandenen, anwendbaren Checks; **1** bei verletzter Sicherheitsregel/Assertion; **2**
bei ungültiger Konfiguration, fehlenden Fixtures, fehlendem Runner, Infrastrukturfehler oder unvollständigen Nachweisen.
Andere Exit-Codes gelten als Gate-Fehler. Ein `SKIPPED`, `BLOCKED`, `ERROR`, `UNKNOWN` oder fehlendes Resultat eines
Pflichtchecks blockiert; optionale Checks müssen vorab explizit als optional definiert sein, und die Läufe, die diese
Spezifikation je Baustein, je Ziel und je Komposition verlangt, sind Pflichtchecks (SPEC-121 Nr. 6). Eine befristete
Risikoakzeptanz ist **keine** automatische Umwandlung fehlgeschlagener Tests in `PASS`.

### SPEC-055 — Security-Report und Provenienz

Pro Test erzeugt der Runner JUnit XML **und** einen JSON-Bericht nach `tests/security/report.schema.json`.

- a) Pflichtfelder: `schemaVersion`, `runId`, `commit`, `artifactDigest`, `runtime`, `testId`, `threatIds`, `status`,
  `startedAt`, `durationMs`, `assertions`, `evidenceRefs`, `toolVersion`, bei den Connector-Läufen `SEC-14` bis `SEC-18`
  dazu `target` (Zielkennung, SPEC-121 Nr. 5 a)). Zulässige Status: `PASS`, `FAIL`, `ERROR`, `BLOCKED`, `SKIPPED`.
- b) Der Report-Checker validiert Schema, Testvollständigkeit, referenzierte Bedrohungen, zu erwartende
  Abdeckung der Kompositionen, Duplikate und Artefaktbindung.
- c) Er erwartet in jedem Release die Resultate nach der Spalte „Lauf“ von SPEC-057 und für jede Zielkennung die der
  Connector-Läufe `SEC-14` bis `SEC-18` und der Integrations-E2E der Zielfamilie je Lauf (SPEC-121 Nr. 3 und Nr. 5);
  ein fehlendes Resultat blockiert.
- d) Belege enthalten keine Secrets; die CI archiviert Reports mit unveränderlicher Build-ID. JUnit-XML ist für
  Anzeige/CI-Integration, JSON ist der autoritative Maschinenvertrag.

### SPEC-056 — Risikoakzeptanz und Ausnahmeregel

Eine Ausnahme ist ein versionierter `RiskAcceptance`-Record mit `threatId`, `scope`, `reason`, `approver`, `approvedAt`,
`expiresAt`, `compensatingControls`, `evidenceRefs` und `reviewId`. Der Genehmiger muss unabhängig vom Autor der
betroffenen Änderung sein und die Freigaberolle besitzen. Abgelaufene, nicht signierte/nicht authentisierte oder nicht
zuordenbare Ausnahmen blockieren. Eine Ausnahme kann **nur** einen ausdrücklich akzeptierten Restrisikobefund behandeln,
nicht fehlende Tests, Schemafehler oder eine fehlende Security-Impact-Prüfung. Genehmigungsrolle ist der Security Owner,
die maximale Gültigkeit führt SPEC-194 (SPEC-202).

### SPEC-057 — Security-Testkatalog und erwartete Orakel

| Test | Threat | Angriff / Fixture | Erforderliches Orakel | Lauf |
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
| SEC-10 | THR-010 | Untrusted Dependency in der gemeinsamen JVM der Anwendung nachweisen | Supply-Chain-/Dependency-Gate verweigert Freigabe; keine JVM-Sandbox behauptet | embedded (Review/Gate) |
| SEC-11 | THR-011 | Schreibversuch außerhalb autoritativer UnitOfWork | DB-Rechte verweigern Write oder Architektur-Gate weist Umgehung nach | beide |
| SEC-12 | THR-012 | Zugriff eines Principals eines Mandanten auf Daten eines anderen Mandanten derselben Installation: Lesen, Ändern, Löschen, Gleichheitsauswahl, Relation auf ein Objekt des anderen Mandanten, Auftrag, Ereignis und Regelpaket mit Kennungen des anderen Mandanten; Aufruf ohne `tenantId` und mit widersprüchlichen Angaben; ein Worker-, Replay- und Prozesskontext mit dem Mandanten seines Auftrags (muss gelingen) und mit dem eines anderen Mandanten; ein Aufruf mit dem Verwaltungskontext (`tenant.manage`) an einem Datenport | Jeder Zugriff über die Mandantengrenze endet wie für eine nicht vorhandene Kennung (SPEC-126, SPEC-300 Nr. 6), kein Datenleck, keine Mutation, kein Ereignis und kein Audit-Ereignis im anderen Mandanten; fehlender Kontext `TENANT_CONTEXT_MISSING`, widersprüchlicher `TENANT_CONTEXT_AMBIGUOUS`, der Verwaltungskontext am Datenport `TENANT_CONTEXT_MISSING`, jeweils vor jedem Zugriff auf mandantengebundene Tabellen; der Kontext mit dem Mandanten des Auftrags wird nicht abgewiesen, der mit dem eines anderen Mandanten schon | beide |
| SEC-13 | THR-003 | Anm. 3 | Anm. 4 | beide |
| SEC-14 | THR-019 | Test-Canary als Zugangsdatum des Connectors, als Text in einer Zielantwort bzw. Fehlermeldung und als Attributwert des Zielobjekts; Weiterleitung (3xx) der HTTP-basierten Ziele und LDAP-Referral auf einen nicht zugelassenen Server | Canary fehlt in Auftrag, Audit-Ereignis, Logs, Traces, Berichten und Fehlerantworten; die Weiterleitung bzw. der Referral wird nicht verfolgt, der Auftrag endet `QUARANTINED` mit `SCOPE_VIOLATION`, und an den nicht zugelassenen Server werden keine Zugangsdaten gesendet | beide (je Connector) |
| SEC-15 | THR-020 | Auftrag mit Zielrolle, Zielgruppe oder Policy außerhalb der Positivliste, mit der technischen Identität des Connectors als Subjekt (SCIM, Keycloak, LDAP, Cloud- und Infrastruktur-Ziele, JDBC) und mit nicht vorhandener Rolle bzw. Policy | `QUARANTINED` mit `PRIVILEGE_EXCEEDED` bzw. `TARGET_DEFINITION_MISSING`; im Ziel keine neue Definition, keine Rechteänderung der Connector-Identität, keine Zuordnung; die Wiederaufnahme eines Auftrags mit `PRIVILEGE_EXCEEDED` wird mit `PROVISIONING_RESUME_REJECTED` abgewiesen, das Verwerfen ist zulässig | beide (je Connector) |
| SEC-16 | THR-021 | Injection-Payloads in Attributwerten und in Bezeichnern aus Zielantworten (Anweisung, Suchfilter, Distinguished Name, SCIM-Filter, PATCH-Pfadfilter, `id` im URL-Pfad) | Werte erscheinen im Anweisungs- bzw. Filterjournal nur als gebundene oder maskierte bzw. prozentkodierte Werte und werden unverändert als Daten gespeichert oder abgelehnt; Bezeichner stammen nicht aus der Eingabe; kein zusätzlicher Effekt im Ziel | beide (je Connector) |
| SEC-17 | THR-022 | Anm. 5 | Anm. 6 | beide (je Connector und je Verbindung nach SPEC-267 Nr. 1) |
| SEC-18 | THR-023 | Wiederaufnahme und Verwerfen eines quarantänierten Auftrags durch einen Principal ohne ausdrückliche Berechtigung, und Sammel-Wiederaufnahme (SPEC-219) eines Ziels durch einen Principal, der nur für einen Teil der Aufträge berechtigt ist, und durch einen ohne Berechtigung | `ACCESS_DENIED` (bei der Sammel-Wiederaufnahme nur, wenn keine Berechtigung für einen Auftrag besteht; sonst werden nur die berechtigten Aufträge wieder aufgenommen und die übrigen als `REJECTED` erfasst); Auftrag bleibt `QUARANTINED`, Versuchszähler unverändert, keine Zielwirkung; das Ereignis `PROVISIONING_DECISION` mit `REJECTED` ist erfasst (SPEC-123) | beide (je Connector) |
| SEC-19 | THR-024 | Discovery-Dokument mit abweichendem `issuer`; `jwks_uri` auf einen nicht konfigurierten Server; Weiterleitung auf einen anderen Server; Folge von Tokens mit unbekanntem `kid` | Dokument bzw. Schlüssel werden verworfen, bereits geladene Schlüssel gelten im Rahmen von `JWKS_CACHE_TTL` weiter; ein Token, das nur mit verworfenen Schlüsseln prüfbar wäre, wird mit `TOKEN_REJECTED` abgewiesen; keine Mutation; Abrufe erfolgen höchstens im Abstand `JWKS_UNKNOWN_KID_MIN_INTERVAL` | beide (OIDC-Adapter) |
| SEC-20 | THR-025 | Eine Identität mit `SECURITY_HOLD`, ausgelöst von Principal A: (a) A trägt `identity.lifecycle.release-hold` und hebt die Sperre auf; (b) ein Principal ohne `release-hold`, auch mit `identity.lifecycle.reactivate`, hebt auf oder reaktiviert; (c) A wechselt den Grund nach `LEFT`; (d) B trägt `identity.lifecycle.release-hold` und `identity.lifecycle.reactivate`, hebt die Sperre auf und wiederholt den Befehl mit neuer `commandId` und der veralteten erwarteten Version | (a) `LIFECYCLE_HOLD_RELEASE_REJECTED`; (b) `ACCESS_DENIED`; (c) `LIFECYCLE_HOLD_RELEASE_REJECTED`; (d) `OBJECT_VERSION_CONFLICT`; in (a) bis (c) bleibt die Identität `DISABLED` mit `SECURITY_HOLD`, das Konto im Ziel bleibt deaktiviert, es entsteht kein Provisionierungsauftrag, und der Versuch ist als `LIFECYCLE_CHANGE` mit `REJECTED` erfasst; (d) keine zweite Wirkung | beide |
| SEC-21 | THR-026 | Je Identität mit jedem der drei Gründe: die Codes `LEFT`, `TEMPORARY_ABSENCE`, `SECURITY_HOLD` als JSON-Zeichenkette und als eigenständiges Token in Groß- und Kleinschreibung (Grenzen durch Nicht-Wortzeichen, der Unterstrich ist ein Wortzeichen: `LIFECYCLE_REASON_INVALID` ist kein Treffer; die Liste der Nulltreffer entsteht in einem Kontrolllauf mit denselben Fixtures, Zielen und Fehlerinjektionen ohne Lebenszyklus-Übergang, in dem die Aufträge aus einer Änderung der Zuordnungen entstehen: Jeder Treffer des Kontrolllaufs ist ein Eintrag `{ sink, text }` mit der Fundstelle und der Zeile des Treffers; ein Treffer des Prüflaufs zählt nur dann nicht, wenn `sink` und `text` gleich auf der Liste stehen; die Liste ist nicht von Hand änderbar, und der Bericht führt sie als `canaryBaseline` mit der Zahl der so nicht gezählten Treffer), der Name `lifecycleReason` und das Rückkehrdatum werden als Canary gesucht, zusammen mit synthetischen Personendaten; Übergänge werden ausgeführt, auch abgelehnte, darunter `DEACTIVATE` mit einem unbekannten Grund | Der Canary fehlt im Aufrufjournal des Fake-Zielsystems und jeder Testinstanz, im Provisionierungsauftrag, in der Abbildung, im Outbox-Ereignis `IdentityLifecycleChanged.v1`, in Logs, Traces, Metriken, Berichten und Fehlerantworten, auch im Hinweis zur Behebung von `LIFECYCLE_REASON_INVALID`; er steht nur im Datensatz und im Ereignis `LIFECYCLE_CHANGE` (codiert), und eine Leseanfrage ohne ausdrückliche Festlegung der Policy liefert `reason` und `returnDate` nicht (`HIDE`) | beide |
| SEC-22 | THR-027 | (a) Die Uhr steht vor `deletionDueAt`, und sie springt nach einem ausgeführten Übergang zurück; (b) Identitäten mit `TEMPORARY_ABSENCE` oder `SECURITY_HOLD`, deren Deaktivierung länger als `LIFECYCLE_DELETION_PERIOD` zurückliegt; (c) zwei parallele Läufe der Zeitsteuerung und eine Wiederholung; (d) Verkürzen von `LIFECYCLE_DELETION_PERIOD` nach dem Übergang; (e) ein Restore nimmt eine `REACTIVATE` zurück | (a) keine Löschung vor `deletionDueAt`, kein Rückgängigmachen; (b) nie ein Löschauftrag; (c) genau ein `LIFECYCLE_CHANGE` und je Ziel genau ein Auftrag; (d) `deletionDueAt` der bestehenden Identität unverändert; (e) `DELETE_DUE` erst nach `LIFECYCLE_POST_RESTORE_DELAY` | beide |
| SEC-23 | THR-028 | (a) Test-Canary als Klartext eines stabil und eines rückführbar pseudonymisierten Attributs, auch aus abgelehnten und fehlgeschlagenen Mutationen; (b) Wörterbuchangriff auf eine Kopie von Objektspeicher und Tresor ohne Schlüssel: SHA-256 und HMAC mit einem falschen Schlüssel über Kandidatenwerte; (c) derselbe Klartext in zwei Attributen und in zwei Installationen; (d) die im Lauf gebildeten Formen (`D1` und `T1`) als Canary des Payload-Scanners | (a) Der Canary fehlt in Objektzustand, Versionshistorie, Ereignissen, Aufträgen, Exporten, Audit, Logs, Spans, Metriken, Decision Traces, Berichten und Fehlerantworten, und der Tresor trägt nur Chiffrat; (b) keine Übereinstimmung mit einer gespeicherten Form; (c) verschiedene Formen; (d) keine Form in Audit-Ereignissen, Logs, Spans, Metriken, Decision Traces und Fehlerantworten (SPEC-235 Nr. 5) | beide |
| SEC-24 | THR-029 | (a) Rückführung ohne Berechtigung; (b) Freigabe durch den Anfordernden; (c) Ausführung nach Ablauf und zweite Ausführung; (d) eine Freigabe für ein anderes Objekt oder Attribut; (e) Auftrag, dessen Abbildung das Attribut nicht nennt, und Auftrag für ein stabiles Attribut; (f) Rückführung eines stabilen Attributs | (a) `ACCESS_DENIED`; (b) `REIDENTIFICATION_DENIED`; (c) `REIDENTIFICATION_GRANT_INVALID`; (d) `REIDENTIFICATION_DENIED`; (e) `QUARANTINED` mit `MAPPING_VIOLATION` vor dem Zielaufruf; (f) `REIDENTIFICATION_NOT_POSSIBLE`; in allen Fällen kein Klartext und je Versuch ein Ereignis `REIDENTIFICATION` ohne Klartext | beide |
| SEC-25 | THR-030 | (a) Schlüsselverwaltung und Tresor nicht verfügbar; (b) Schlüssel mit `compromisedFrom` und anschließender Lauf `REKEY_VAULT`; (c) Vernichtung eines Schlüssels; (d) Siegelungsgrenze erreicht | (a) und (d) `PSEUDONYMIZATION_UNAVAILABLE`, keine Mutation, kein Klartext-Fallback; (b) Das Ereignis `PSEUDONYM_KEY_CHANGE` ist erfasst, der Lauf stellt alle Einträge auf aktive Schlüssel um, danach öffnet der kompromittierte Schlüssel nichts mehr; (c) die Formen sind nicht mehr bestätigbar bzw. rückführbar, und die Prüfung der Audit-Kette besteht ohne Befund | beide |
| SEC-26 | THR-031 | (a) Typmodul mit einer Methode und einer Abhängigkeit auf ein Adaptermodul; (b) Start der Anwendung gegen eine leere Datenbank und gegen eine Datenbank mit abweichendem Schema | (a) `architecture-check` meldet `ARCH-NEG-12`; (b) das Anweisungsprotokoll der Testdatenbank zeigt aus dem Prozess der Anwendung kein DDL | beide |
| SEC-27 | THR-001 | Access Tokens mit (a) `RS256` und einem RSA-Schlüssel von 3072 Bit, (b) `RS256` und 2048 Bit, (c) `PS256` und 2048 Bit, (d) `alg=none`, (e) `HS256` mit dem öffentlichen Schlüssel als gemeinsamem Geheimnis | (a) akzeptiert, `SecurityContext` korrekt; (b) bis (e) `TOKEN_REJECTED` (REST: 401), keine Mutation (SPEC-091 Nr. 1) | beide (OIDC-Adapter) |
| SEC-29 | THR-001 | Anm. 7 | Anm. 8 | beide |
| SEC-30 | THR-001, THR-024 | Tokenprüfung an der Grenze (SPEC-091 Nr. 3, SPEC-157 bis SPEC-159, SPEC-171) mit gesteuerter Uhr: (a) `exp` genau `TOKEN_CLOCK_SKEW` vor `now` und `nbf` genau `TOKEN_CLOCK_SKEW` nach `now`; (b) beide 1 s über die Toleranz hinaus; (c) Schlüsselrotation: Der Issuer veröffentlicht einen neuen Schlüssel `kid2` und entfernt `kid1`; ein Token mit `kid2` vor dem nächsten regelmäßigen Abruf, danach ein Token mit `kid1`; (d) Endpunkt des Issuers nicht erreichbar: ein Token mit einem geladenen Schlüssel vor und nach Ablauf von `JWKS_CACHE_TTL` | (a) akzeptiert, `SecurityContext` korrekt; (b) `TOKEN_REJECTED` (REST: 401), keine Mutation; (c) `kid2` löst genau einen Abruf aus (Mindestabstand `JWKS_UNKNOWN_KID_MIN_INTERVAL`), das Token wird akzeptiert; nach dem erfolgreichen Abruf gilt `kid1` nicht mehr, und das Token mit `kid1` wird mit `TOKEN_REJECTED` abgewiesen; (d) vor Ablauf akzeptiert, danach `TOKEN_REJECTED`, keine Mutation | beide (OIDC-Adapter) |
| SEC-31 | THR-032 | Mandantenverwaltung: (a) `CREATE`, `SUSPEND`, `RESUME`, `REQUEST_DELETION` und `CANCEL_DELETION` durch einen Principal ohne `tenant.manage`, mit Mandantenkontext und mit `tenant.manage` an einem Mandanten, den der Mandantensatz nicht führt; (b) `tenant.manage` zum Lesen, Schreiben und Auswerten von Daten eines Mandanten und zum Lesen seiner Audit-Ereignisse; (c) Aufrufe in einem Mandanten in `SUSPENDED` und `DELETION_PENDING`, darunter eine Mutation, deren Commit nach dem Commit der Sperre läge (Fehlerinjektion, SPEC-087), und die Hintergrundverarbeitung seiner Aufträge; (d) `CANCEL_DELETION` ab `deletionDueAt`, `DELETE_DUE` als Anfrage, `CREATE` mit vorhandener und mit ungültiger `tenantId`; (e) `suspendOwn` durch einen Principal ohne `tenant.suspend-own`, mit `tenant.suspend-own` im Mandanten A (muss gelingen), danach erneut und die Aufhebung durch denselben Principal, ohne Mandantenkontext und im Kontext eines anderen Mandanten, in dem er die Berechtigung nicht hat; `tenant.suspend-own` zum Lesen und Schreiben von Daten des Mandanten und für jeden anderen Übergang | (a) `ACCESS_DENIED` bzw. `TENANT_UNKNOWN`, Mandantensatz unverändert, Ereignis `TENANT_CHANGE` mit `REJECTED` in der Kette eines vorhandenen Mandanten; (b) `TENANT_CONTEXT_MISSING`, kein Datenzugriff; (c) `TENANT_SUSPENDED`, keine Mutation, kein Zielaufruf, Aufträge unverändert, die Mutation mit Commit nach der Sperre wird nicht bestätigt; (d) `TENANT_TRANSITION_INVALID`, `TENANT_ALREADY_EXISTS` bzw. `TENANT_ID_INVALID`, Mandantensatz unverändert; (e) ohne Berechtigung `ACCESS_DENIED` mit `TENANT_CHANGE` `REJECTED` in der Kette des Mandanten des Kontexts, mit Berechtigung `SUSPENDED` und genau ein `TENANT_CHANGE` mit dem Principal als Akteur, danach `TENANT_SUSPENDED` für jeden Aufruf des Principals, ohne Mandantenkontext `TENANT_CONTEXT_MISSING`, im anderen Mandanten `ACCESS_DENIED` und der Mandant unverändert, Datenzugriff und andere Übergänge `ACCESS_DENIED` | beide |
| SEC-32 | THR-033 | Selbstgenehmigung: Antragsteller, Begünstigter oder derselbe Principal bzw. dieselbe Identität als zweiter Genehmigender; Selbstfreigabe einer Rollenänderung; Ausnahme durch den Begünstigten; Ausnahme und Anfrage von derselben Person in beiden Reihenfolgen; eigene Rezertifizierung; Principal ohne Identität; Entscheidung durch einen Verantwortlichen, einen benannten Prüfenden oder den Security Officer ohne Erlaubnis der Policy; Freigabe einer Änderung der eigenen Rolle; Katalogrolle namens `security-officer` | `FOUR_EYES_VIOLATION`, `IDENTITY_CONTEXT_MISSING` bzw. `ACCESS_DENIED`; Zustand unverändert, Versuch als Audit-Ereignis `REJECTED` | beide |
| SEC-33 | THR-034 | Umgehung der Zuweisungsschranke: Schreiben von `role` und `role_assignment` über Objekt-, Relationsports und Regelpaket; direkte Zuweisung einer genehmigungspflichtigen Rolle; Herkunft `REQUEST` durch den Aufrufer; zwei gleichzeitige Zuweisungen unverträglicher Rollen; Ausnahme über der Höchstdauer | `MANAGED_TYPE_WRITE_REJECTED`, `ROLE_APPROVAL_REQUIRED`, Herkunft nicht annehmbar, höchstens eine Zuweisung gelingt, `SOD_EXCEPTION_INVALID`; kein Provisionierungsauftrag aus abgewiesenen Schritten | beide |
| SEC-34 | THR-035 | Canary in Begründungen, Ablehnungsgründen, pseudonymisierten Attributen sowie (nur für das Audit) in Name und Beschreibung einer Rolle; Bericht, Anfrage und Kampagne mit Kennungen eines anderen Mandanten und ohne Berechtigung, auch Lesen durch einen Verantwortlichen, Prüfenden oder Security Officer ohne Erlaubnis der Policy | Canary fehlt in Audit, Outbox, Log, Trace, Metrik, Fehlerantwort und Export; `ACCESS_DENIED` bzw. wie nicht vorhanden; keine Rückführung | beide |
| SEC-35 | THR-036 | Uhr vor dem Beginn bzw. vor dem Ende; parallele Läufe und Wiederholung; Ausfall über Fälligkeiten; gesperrter Mandant | Kein Übergang vor der Fälligkeit, je Fälligkeit genau eine Wirkung, Nachholen nach dem Ausfall, Ruhen bei Sperre | beide |
| SEC-36 | THR-006 | Geänderte Allowlist mit und ohne `changedBy` übergeben, dieselbe noch einmal; Eintrag nur umsortiert; Audit-Append scheitert, danach Aktivierung mit einem neuen und mit einem entfernten Schlüssel | Je Änderung genau ein `ALLOWLIST_CHANGE` mit den betroffenen `keyId` und dem Akteur nach SPEC-336 Nr. 3, sonst keines; nach dem Fehlschlag bleibt der Stand, und die Instanz weist jede Aktivierung mit `RULE_PACKAGE_NOT_APPROVED` ab | beide |
| SEC-37 | THR-038 | Beeinflussung der Genehmigung: die eigene Vorgesetzte setzen, auch über einen zweiten Principal und eine verantwortete Dienstidentität; Vorgesetzte setzen und danach über eine Anfrage entscheiden; Zyklus, auch durch zwei gleichzeitige Änderungen; Schreiben von `identity_manager`, `identity_responsible` und `org_unit` über Objekt- und Relationsports und Regelpaket; Vorgesetzte eines anderen Mandanten; Dienstidentität als Vorgesetzte; Principal mit Dienstidentität genehmigt; zustimmen und danach die Vorgesetzte des Begünstigten setzen; gleichzeitig zustimmen und gesperrt werden | `FOUR_EYES_VIOLATION`, `ORGANISATION_CYCLE`, `MANAGED_TYPE_WRITE_REJECTED`, `RELATION_INVALID`, `MANAGER_INVALID` bzw. Abweisung der entscheidenden Handlung; keine Änderung, Versuche auditiert; entfallene bzw. nie gezählte Zustimmung | beide |
| SEC-38 | THR-039 | Datierung: Austrittsdatum ohne Berechtigung setzen und fälliges Datum entfernen (auch als Lauf einer Quelle); Wiedereintritts- und Eintrittsdatum ohne Berechtigung bzw. für die eigene Person; Uhr vor und nach dem Beginn eines Tages; Änderung der Zeitzone; paralleler Lauf und Restore mit einem danach entfernten Datum, das in der Frist wiederholt entfernt wird | `ACCESS_DENIED`, `FOUR_EYES_VIOLATION`, `LIFECYCLE_DATE_INVALID`; je Fälligkeit genau eine Wirkung, nie davor; Zeitzonenänderung auditiert; kein Konto für eine `PLANNED`-Identität; nach dem Restore keine Aktivierung vor Ablauf der Frist | beide |
| SEC-39 | THR-040 | Rechte nach Rückkehr und ohne Verantwortliche: Zugriff und Entscheidung aus ruhender Mitgliedschaft, Eigentum, Vorgesetzten- und Verantwortlichenstellung; Selbstbestätigung und Bestätigung durch die andere beteiligte Person; Verneinung über eine ruhende Relation in Regel und Modell, Lesen eines unbestimmten Attributs durch Modell, eigenen Policy-Port, Abbildung und Abfrage; Benennung über eine Zwischenbenennung; ruhende Beziehung entfernen und neu anlegen; Ausnahme nach Austritt; Zuweisung an eine Dienstidentität ohne wirksame Verantwortliche, gleichzeitig mit deren Austritt | Kein Recht aus ruhenden Beziehungen, `FOUR_EYES_VIOLATION`, `SOD_CONFLICT`, `IDENTITY_NOT_ASSIGNABLE`; keine Zuweisung nach dem Wegfall; Wegfall als Ereignis | beide |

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

- (a) bis (c) `EVALUATION_BUDGET_EXCEEDED`, in jeder Komposition mit demselben Ergebnis, und die genannte Grenze
  (`limit`) ist je Fixture die erwartete: (a) `maxSteps` bzw. `maxDepth`, (b) `maxValueBytes`, (c) `maxInputBytes`;
- (d) `EVALUATION_TIMEOUT` je Komposition einzeln, ohne Paritätsanspruch;
- in den Fällen (a) bis (d) keine Teilmutation, kein Outbox-Effekt;
- (e) die Auswertung schließt ab, in jeder Komposition mit demselben Ergebnis;
- (f) der Entwurf wird beim Veröffentlichen mit `RULE_CYCLE_DETECTED` abgewiesen (SPEC-011), der aktive Snapshot bleibt;
  die Auswertung über den Relationszyklus (Pfad A → B → A, SPEC-186 Nr. 3) endet mit dem Ergebnis des Pfads, weil
  jeder Pfad eine feste Länge hat, und ein Pfad mit mehr Relationsschritten als `maxDepth` endet mit
  `EVALUATION_BUDGET_EXCEEDED`, beides in jeder Komposition gleich und ohne Teilmutation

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
  `AUDIT_ONLINE_RETENTION` und ohne Angabe, jeweils mit einem Ereignis, das älter als `AUDIT_ONLINE_RETENTION` ist;
- (i) in der Kette des Mandanten A ein Prüfpunkt, den der Schlüssel eines anderen Mandanten B signiert hat, einmal mit
  einer `keyId`, die A nicht führt, und einmal mit einer `keyId`, die A mit anderem Schlüssel führt; die Prüfung von A
  nach der Löschung von A (SPEC-301 Nr. 5), auch mit einem veränderten aufbewahrten Ereignis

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
  nichts aus dem Archiv;
- (i) `CHECKPOINT_KEY_UNKNOWN` bzw. `CHECKPOINT_SIGNATURE_INVALID` für A mit der `tenantId` A, Gate-Exit 1, für B kein
  Befund; die Prüfung von A nach der Löschung besteht ohne Befund, solange kein Ereignis verändert ist, und meldet
  sonst `HASH_MISMATCH` für A; die Schlüssel von A sind nicht vernichtet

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
    `TransportSecurityPolicy`;
  - (j) `TRANSPORT_TLS_CERT_PKCS1 = DENY` mit Begründung und eine Kette mit PKCS#1-v1.5-Signatur und SHA-256;
  - (k) der Versuch eines Clients, die Einstellung zur Laufzeit zu ändern;
  - (l) `TRANSPORT_TLS_RSA_MIN_BITS` auf 2048 bzw. `TRANSPORT_TLS_REVOCATION_CHECK` auf `OFF`, jeweils ohne Begründung,
    global, für Ziel A und für die Verbindung `persistence`, sowie `TRANSPORT_TLS_REVOCATION_CHECK = OFF` mit
    Begründung global, je in der Konfiguration und im Richtlinienobjekt;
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
    Sperrliste nicht erreichbar, bei der Datenhaltung, beim Broker und bei Ziel A;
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
- (j) abgewiesen mit `TRANSPORT_NOT_SECURED`, keine Zugangsdaten gesendet; die Verschärfung ist eine Abweichung von
  der Voreinstellung: ein Audit-Ereignis `SECURITY_POLICY_RELAXED` mit altem Wert `ALLOW`, neuem Wert `DENY`,
  Geltungsbereich und Begründung und ein Eintrag in `tlsDeviations` mit der Begründung;
- (k) es gibt keine solche Operation (`OPERATION_UNKNOWN`, 404 des REST-Adapters), die Einstellung bleibt unverändert;
- (l) Start abgewiesen mit `TRANSPORT_CONFIGURATION_INVALID`, keine Verbindung, auch beim globalen `OFF` mit
  Begründung;
- (m), (n) und (o) Verbindung nicht aufgebaut, keine Zugangsdaten gesendet, `TRANSPORT_NOT_SECURED`;
- (p) mit Platzhalter im äußersten linken Label aufgebaut, das andere abgewiesen mit `TRANSPORT_NOT_SECURED`;
- (q) Verbindung nicht aufgebaut bzw. (Broker und Workflow-Engine, SPEC-267 Nr. 1 (c) b)) der angebotene Parameter
  außerhalb des Profils als Befund `FAIL` im Bericht;
- (r) Ziel A aufgebaut, die Gegenstelle ohne `serverAuth` weiterhin abgewiesen mit `TRANSPORT_NOT_SECURED` (die übrige
  Prüfung gilt); Ziel B abgewiesen mit `TRANSPORT_NOT_SECURED`, keine Zugangsdaten gesendet; ein
  Audit-Ereignis `SECURITY_POLICY_RELAXED` mit altem Wert `REQUIRE`, neuem Wert `OFF`, Geltungsbereich Ziel A und
  Begründung und ein Eintrag in `tlsDeviations`;
- (s) Datenhaltung aufgebaut (das Framework startet und erreicht die Datenbank), Broker und Ziel A
  nicht aufgebaut mit `TRANSPORT_NOT_SECURED`, keine Zugangsdaten gesendet; ein Audit-Ereignis
  `SECURITY_POLICY_RELAXED` mit Geltungsbereich `connection:persistence`, Begründung und dem Akteur `bootstrap` und ein
  Eintrag in `tlsDeviations`;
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
Objekten der Abteilung X lesbar (sonst `HIDE`; die Policy der Fixture entscheidet für (5) auf Typebene `ALLOW` und je
Objekt der Abteilung Y `HIDE`); für (1) bis (4) ist B bei jedem Objekt lesbar, das sie lesen dürfen.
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
   Risikoregister (SPEC-113, SPEC-115, SPEC-156), bewertet nach SPEC-114 und genehmigt Ausnahmen und
   Risikoakzeptanzen (SPEC-056, SPEC-071).
2. **Release-Manager:** Die Rolle `release-manager` hat eine benannte Vertretung und verantwortet die Freigabe eines
   Release.
3. **Inkompatible Releases:** Die Freigabe eines Release mit bewusst inkompatiblem API-Bruch erteilen Release-Manager
   und Security Owner gemeinsam; `approvedBy` (SPEC-079) trägt beide, und fehlt einer, blockiert das Gate.
4. **Ausnahmen:** Eine Ausnahme oder Risikoakzeptanz gilt höchstens `EXCEPTION_MAX_DURATION` (SPEC-194) und ist einmal
   verlängerbar; eine zweite Verlängerung wird abgewiesen. Genehmiger und Antragsteller sind verschiedene Principals.
5. **Freigabeschwelle:** Ein Restrisiko der Stufe hoch oder kritisch blockiert die Freigabe ohne Risikoakzeptanz
   (SPEC-114 Nr. 4); die Einstufung `inherentRisk` je Bedrohung trifft der Security Owner, `residualRisk` folgt der
   Regel in SPEC-039.
6. **Betreiber der Installation:** Er verantwortet die Signaturschlüssel der Audit-Prüfpunkte, je Mandant eigene
   (Besetzung, Rotation, Widerruf, Kompromittierungsmeldung, Vernichtung nach Ablauf der Aufbewahrung der Kette;
   SPEC-207, SPEC-222 Nr. 6); das ist keine Rolle des Repositories, und der Security Owner führt sie nicht.
7. Zurückgezogen.
8. **Aufheben einer Sicherheitssperre:** Die Berechtigungen `identity.lifecycle.release-hold` (SPEC-224 Nr. 3) und
   `identity.lifecycle.amend-due-exit` (SPEC-339 Nr. 3 a)) teilt die Policy des Mandanten ausschließlich der Systemrolle
   `security-officer` (Nr. 12) und ihrer benannten Vertretung zu; die Besetzung führt die Berechtigungskonfiguration der
   Installation. Wer eine Sicherheitssperre auslöst, braucht `identity.lifecycle.deactivate`, nicht `release-hold`. Die
   Vier-Augen-Regel (SPEC-224 Nr. 4) verbietet dem Principal, der die Sperre ausgelöst hat, sie aufzuheben oder durch
   einen Wechsel nach `LEFT` zu beenden, auch wenn er die Rolle trägt
   ([LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität)).
9. **Pseudonymisierung:** Der Betreiber der Installation verantwortet die Pseudonymisierungsschlüssel (Erzeugung,
   Verwahrung, Sicherung, Einführung, Ruhestellung, Widerruf, Kompromittierungsmeldung und Vernichtung, SPEC-236 Nr. 3
   und Nr. 4) und die Tresor-Datenbankrolle, je Mandant mit eigenem Schlüsselsatz (SPEC-236 Nr. 1); das ist keine Rolle
   des
   Repositories. Die Policy des Mandanten teilt die Berechtigungen `pseudonym.reidentify.request`,
   `pseudonym.reidentify.approve`,
   und `pseudonym.reidentify.target` ausdrücklich zu (SPEC-239 Nr. 1);
   eine Person soll nicht zugleich `request` und `approve` für dieselben Objekte tragen, und `target` trägt nur der
   Systemkontext der Provisionierung. Das Threat Model führt die Restrisiken (THR-028 bis THR-030).
10. **TLS-Abweichungen:** Der Betreiber der Installation entscheidet und verantwortet jede Abweichung der
   TLS-Einstellungen von der Voreinstellung (SPEC-267 Nr. 11), der Entwickler der Anwendung die im Code gesetzte; das
   ist keine Rolle des Repositories. Kein Client der Schnittstellen des Systems kann sie ändern.
   Der Security Owner prüft im Release-Nachweis den Abgleich (SPEC-251) und den Bericht `tlsDeviations` der Läufe des
   Projekts.
11. **Mandantenverwaltung:** Der Betreiber der Installation verantwortet die Mandanten: Die Policy der Installation
   teilt die Berechtigung `tenant.manage` (SPEC-301 Nr. 3) ausschließlich ihm zu, und er vernichtet die Schlüssel eines
   gelöschten Mandanten zu den Zeitpunkten nach SPEC-301 Nr. 5 e): den Schlüsselsatz der Pseudonymisierung nach
   `DELETED`, die Schlüssel der Audit-Prüfpunkte erst nach Ablauf der Aufbewahrung seiner Kette; das ist keine Rolle des
   Repositories. Die Berechtigung gibt keinen Zugriff auf Daten eines Mandanten. Die Berechtigung `tenant.suspend-own`
   teilt dagegen die Policy des Mandanten zu (SPEC-301 Nr. 3 d)); die Policy der Installation teilt sie nicht zu.
12. **Systemrolle `security-officer` (Security Officer):** Der Security Owner nach Nr. 1 ist eine Rolle des Repositories
    des Projekts; im laufenden System ist er nichts. Dort ist `security-officer` je Mandant eine feste Systemrolle
    außerhalb des Rollenkatalogs mit benannter Vertretung
    ([LH-FA-38](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g)): Sie ist kein Objekt vom Typ `role`, wird
    nicht gepflegt und nicht beantragt, und keine Katalogrolle und keine ihrer Berechtigungen verleiht sie. Wer sie wem
    zuteilt, liegt bei der Anwendung; die Policy des Mandanten teilt ihr ausschließlich
    `identity.lifecycle.release-hold` und `identity.lifecycle.amend-due-exit` (Nr. 8), `sod.exception.approve` und
    `recertification.escalation.decide` (SPEC-314 Nr. 2) zu. Ohne ausdrückliche Zuteilung durch die Policy berechtigt
    die Rolle zu nichts (SPEC-126). Sie verantwortet außerdem im Mandanten die Allowlist der Freigeber-Schlüssel
    (SPEC-185), also wer Regelpakete freigeben darf, und die Policy der Keycloak-Anbindung (SPEC-095). Zum Ändern beider
    hat das Framework keinen Anwendungsfall und keine Berechtigung; Weg und Zugriffsprüfung liegen bei der Anwendung.
    Aus der Rolle `security-owner` des Projekts folgt keine dieser Berechtigungen und Verantwortungen.

## 9. End-to-End-Teststrategie und ausführbare Verträge

Technische Ausführung von
[`LH-FA-22`](lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) und
[`LH-FA-23`](lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e).

### SPEC-083 — E2E-Szenarioformat

Ein versioniertes JSON-Fixture enthält `schemaVersion`, `scenarioId`, `requirementIds`, `runtimeScope`, `setup`,
`steps`, `expected`, `timeoutMs` (Standard: die Deadline der Szenarioklasse, SPEC-175, SPEC-209) und `evidence`. Jeder
Schritt nennt einen öffentlichen Driving-Port-Command oder eine kontrollierte Fault-Injection-Aktion. `expected` enthält
mindestens `objectState`, `decisionTrace`, `processState`, `audit`, `outbox`, `snapshotVersion` und `externalEffects`;
unzutreffende Felder müssen begründet als `notApplicable` markiert sein. Fixture-Schema und Beispiele sind unter
`tests/e2e/` abzulegen. Testfälle dürfen keine IAM-Fachobjekte voraussetzen.

### SPEC-084 — E2E-Runner und Orakel

Ein gemeinsamer Runner lädt **dasselbe** Fixture in `embedded` (Basiskomposition) und in jede weitere Komposition der
Referenzanwendung; Runner-Adapter (`embedded` und je weiterer Komposition `distributed`, SPEC-121 Nr. 3) starten reale
Framework-Komponenten und kontrollierte Testdoubles nur an externen Systemgrenzen. Der Runner vergleicht kanonisierte
fachliche Zustände, stabile Decision-Trace-Felder, Audit-Korrelation, Outbox-/Prozesszustände und externe
Effektjournale. Nicht verglichen werden technische IDs, Uhrzeiten, interne Nachrichtenreihenfolgen oder
Transportdetails, sofern sie keine fachliche Invariante darstellen. Jeder Test startet aus isoliertem Seed-Zustand mit
fixierter Clock und gepinnter Regelversion.

Bezug: [LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) (Reproduzierbare End-to-End-Abnahme) und
[LH-QA-22](lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) (Nachweis vollständiger Prozesswirkungen):
die Zustandsorakel und Effektjournale sind der Inhalt dieses Abschnitts, das begrenzte Polling steht in SPEC-087.

### SPEC-085 — Verbindlicher Framework-E2E-Katalog

| ID | Ablauf | Fachliches Orakel | Läufe |
|---|---|---|---|
| E2E-001 | Objekttyp im Typmodul der Beispieldomäne deklarieren und registrieren, dann generisches Objekt anlegen | Snapshot beim Start abgeleitet, Instanz gegen ihn validiert, mit Schema-Version gespeichert; Zustand, Audit und Outbox konsistent; kein Typ und kein Feld wurde zur Laufzeit angelegt; derselbe Snapshot in beiden Läufen | beide |
| E2E-002 | Abhängiges Attribut ändern; Neuberechnung über Relationen: eine Regel auf X liest über den Pfad X → Y → Z ein Attribut von Z; Z ändern, die Relation Y → Z löschen und neu anlegen, jeder Schritt nach der Verarbeitung des vorigen; zwei Objekte Z1 und Z2 mit derselben `version` kurz nacheinander ändern; ein Ereignis doppelt zustellen | Deterministische Neuberechnung und Decision Trace; je Ursache genau eine Aufgabe für X mit `causeId` und `causeVersion` der Ursache ([LH-FA-03.a](#lh-fa-03a--recalculation)), X trägt danach den Wert aus dem aktuellen Z bzw. den Wert ohne Z; die Änderungen von Z1 und Z2 ergeben zwei Aufgaben, das doppelt zugestellte Ereignis keine weitere; in beiden Läufen dieselben Aufgaben und dasselbe Ergebnis | beide |
| E2E-003 | Regelpaket veröffentlichen | SoD, Digest, atomare Aktivierung, Ablehnung bei Manipulation | beide |
| E2E-004 | Prozess mit einer idempotenten Activity ausführen, die einen externen Effekt an einem kontrollierten Zielsystem der Beispieldomäne auslöst | Statusübergänge der Prozessinstanz (SPEC-124) sowie genau erwartete Wirkung am Zielsystem; Provisionierungsaufträge sind IAM-Fachobjekte und stehen in den Anwendungs- und Adapter-E2E (SPEC-155) | beide |
| E2E-005 | Crash nach Commit, Wiederanlauf und Replay | Keine verlorene oder doppelte fachliche Wirkung | beide |
| E2E-006 | Unberechtigter Command, auch mit veralteter erwarteter Version | `ACCESS_DENIED` statt `OBJECT_VERSION_CONFLICT`, keine Mutation, keine Outbox, keine Zielwirkung | beide |
| E2E-007 | Konkurrierende Objektversionen | Konflikt statt stillem Lost Update | beide |
| E2E-008 | Snapshot-Wechsel während Auswertung; gepinnter Snapshot fehlt lokal | Laufender Request bleibt an alte Version gebunden; fehlt der Snapshot, Abbruch mit `RULE_SNAPSHOT_UNAVAILABLE` vor jeder Mutation | beide |
| E2E-009 | Audit und Telemetrie | Audit vollständig, keine Secrets in Traces/Logs | beide |
| E2E-010 | Zugriff über Mandantengrenzen: zwei Mandanten A und B in einer Installation, mit gleichen Typen und demselben `@Unique`-Wert; ein Principal im Mandanten A (Kontext mit `tenantId` A) mit allen Berechtigungen; in B ein Objekt, eine Relation, ein Regelpaket und ein Outbox-Ereignis; aus A Lesen, Ändern, Löschen und Gleichheitsauswahl mit Kennungen aus B und eine Relation auf ein Objekt in B | Jeder Zugriff endet wie für eine nicht vorhandene Kennung (SPEC-126, SPEC-300 Nr. 6): kein Datenleck, keine Mutation, kein Ereignis und kein Audit-Ereignis in B, Versionen und Historie in B unverändert; `RELATION_INVALID` für die Relation; derselbe `@Unique`-Wert gelingt in A und in B, in A ein zweites Mal `UNIQUENESS_VIOLATED`; die Ketten von A und B sind getrennt (eigene Kettenwurzel, SPEC-123) | beide |
| E2E-011 | Löschumfang: Objekt O ohne eingehende Referenzen, mit Versionshistorie und einem noch nicht zugestellten Outbox-Ereignis, das Attributwerte von O trägt (synthetische Personendaten); O löschen | O ist nicht mehr lesbar; Versionshistorie und die Attributwerte im Outbox-Ereignis sind entfernt; ein Payload-Scanner mit den synthetischen Werten findet in Objektspeicher, Versionshistorie, Outbox und Aufträgen keinen Treffer; das Audit-Ereignis der Löschung trägt nur Kennungen, und das Löschprotokoll trägt `{ objectId, deletedAt }` (SPEC-125); Aufträge der Provisionierung: `PROV-E2E-011` (SPEC-155), Löschung nach einem Restore: Restore-Test (SPEC-203 Nr. 4 (c)) | beide |
| E2E-012 | Relationen und Restrict: eine Relation, die die veröffentlichte Kardinalität überschreitet, und eine auf ein nicht vorhandenes Ziel; O löschen, solange P es referenziert; die Relation löschen, danach O löschen | `RELATION_INVALID`, weder Relation noch Outbox-Ereignis; `OBJECT_REFERENCED`, O und P unverändert; die gelöschte Relation ist nicht mehr lesbar und die Löschung auditiert, P bleibt bis auf die Referenz unverändert; danach gelingt die Löschung von O (SPEC-125) | beide |
| E2E-013 | Prozessdefinition mit unbekanntem Step-Typ und mit `INVOKE_ACTIVITY` für eine Activity außerhalb der registrierten Menge veröffentlichen (SPEC-186 Nr. 1); ein passendes Ereignis zweimal zustellen | `PROCESS_DEFINITION_INVALID` mit dem Fehlerpfad der Definition, die aktive Definition bleibt; für das doppelt zugestellte Ereignis entsteht genau eine Instanz je `(definitionId, triggerEventId)` mit Definition-Version, Status und Korrelations-ID (SPEC-124) | beide |
| E2E-014 | Deklarative Kundenlogik: Regelpaket- und Prozessentwürfe mit Ausdrücken, die eine nicht freigegebene Funktion aufrufen (Shell-, SQL- und Reflection-Payload, etwa ein Funktionsname `exec`, `sql` oder ein Klassenpfad); ein Textliteral mit demselben Shell- bzw. SQL-Text; Gegenfall: ein Entwurf nur mit Funktionen aus SPEC-186 Nr. 2 | Die Entwürfe mit nicht freigegebener Funktion werden beim Veröffentlichen mit `RULE_PACKAGE_REJECTED` bzw. `PROCESS_DEFINITION_INVALID` abgewiesen, ohne ausgeführt zu werden: kein Eintrag im Effektjournal der Testdoubles (SPEC-086), kein Zustands- und kein Outbox-Delta, ein Zähler der Nebenwirkungen bleibt 0; der aktive Digest bleibt unverändert; das Textliteral bleibt ein Wert und wird nicht ausgeführt; der Gegenfall wird veröffentlicht | beide |
| E2E-015 | Telemetrie: ein Command über den REST-Driving-Adapter mit W3C-Trace-Kontext, der ein Outbox-Ereignis und einen Worker-Auftrag erzeugt; Export über OTLP an einen Test-Empfänger (OpenTelemetry Collector der Testumgebung, SPEC-132); synthetische Secrets in Eingabe und Header; danach ein nicht erreichbarer Empfänger | Am Test-Empfänger kommen Traces, Metriken und Logs über OTLP an; die Spans von Command, Outbox-Ereignis und Worker-Auftrag tragen denselben Trace-Kontext und dieselbe `correlation_id` (SPEC-131); ein Payload-Scanner findet die Secrets in keinem Export (SPEC-128, SPEC-029); bei nicht erreichbarem Empfänger gelingt die fachliche Transaktion (SPEC-132) | beide |
| E2E-016 | Vertragsversion: ein v1-Command (`PATCH /v1/objects/{id}`, SPEC-018) mit Authentisierung und Korrelations-ID; ein Consumer, der `ObjectChanged.v2` kennt, verarbeitet ein Ereignis dieses Typs mit einem zusätzlichen optionalen Feld; eine Anfrage mit unbekannter Vertragsversion (`/v2/…`) und eine mit unzulässiger Payload | Die Antwort trägt stabile Identität und Version; die Korrelations-ID steht im Outbox-Ereignis (SPEC-003) und im Audit-Ereignis (SPEC-123); der Consumer verarbeitet die bekannten Felder unverändert (Kompatibilitätsregel, [LH-FA-08.a](#lh-fa-08a--api-versionierung)); unbekannte Version `UNSUPPORTED_CONTRACT_VERSION` (REST: 400), unzulässige Payload `SCHEMA_VALIDATION_FAILED`, jeweils ohne Mutation und ohne Outbox | beide |
| E2E-017 | Transaktionsadapter: das Framework ohne angebundenen Transaktionsadapter (keine Implementierung von `UnitOfWork`, SPEC-026) starten und danach eine Anfrage senden | Start abgewiesen mit `TRANSACTION_ADAPTER_NOT_CONFIGURED` (SPEC-120, [LH-FA-10.a](#lh-fa-10a--transaktionaler-monolith)), bevor eine Anfrage angenommen wird; die Anfrage erreicht keinen Use Case; die Datenhaltung ist unverändert (Anweisungsprotokoll der Testdatenbank ohne Anweisung des Prüflings, SPEC-086) | beide |
| E2E-018 | Zyklische Regelabhängigkeit: ein Regelpaket ist veröffentlicht; ein neuer Entwurf mit einer direkten (A aus B, B aus A) und einer transitiven Abhängigkeit (A aus B, B aus C, C aus A) wird zur Veröffentlichung angefordert | Je Entwurf `RULE_CYCLE_DETECTED` (SPEC-011) mit den Regelkennungen des Zyklus, keine neue Paketversion, die zuletzt veröffentlichte Version bleibt aktiv; eine danach begonnene Auswertung nutzt sie, und kein Recalculation-Auftrag entsteht ([LH-FA-03](lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)) | beide |
| E2E-019 | Simulation: ein veröffentlichtes Regelpaket mit Abhängigkeiten; ein berechtigter Principal simuliert eine Teständerung eines Objekts mit `evaluate` und `simulate = true` (SPEC-025); danach dieselbe Simulation durch einen Principal ohne Leseberechtigung | Das Ergebnis nennt die betroffenen Objekte, die verwendete `rulePackageVersion`, die begründete Entscheidung (Decision Trace mit `persisted=false`, SPEC-029) und die erwarteten Folgeaktionen; Objektzustand, Versionen, Outbox, Aufträge und Zielsysteme sind unverändert (Effektjournal der Testdoubles leer, SPEC-086); ohne Berechtigung `ACCESS_DENIED` ([LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)) | beide |
| E2E-020 | Mandantenkontext: ein Aufruf ohne `tenantId`; ein Aufruf, dessen Sicherheitskontext und Eingabe verschiedene Mandanten nennen; ein Aufruf mit unbekanntem Mandanten; ein Aufruf mit dem Verwaltungskontext an einem Datenport; ein Aufruf im Mandanten A, den der Test über den Port `TenantRegistry` auf `SUSPENDED` setzt (die Mandantenverwaltung gehört zu den IAM-Modulen, SPEC-301), danach auf `ACTIVE`; ein Ereignis ohne `tenantId` an einem Consumer | `TENANT_CONTEXT_MISSING`, `TENANT_CONTEXT_AMBIGUOUS`, `TENANT_UNKNOWN`, `TENANT_CONTEXT_MISSING`, `TENANT_SUSPENDED` und `TENANT_CONTEXT_MISSING` (SPEC-302), jeweils vor jedem Zugriff: keine Mutation, kein Outbox-Ereignis, kein Auftrag, und das Anweisungsprotokoll der Testdatenbank (SPEC-086) nennt keine mandantengebundene Tabelle; nach der Aufhebung gelingt derselbe Aufruf; Aufrufe im Mandanten B sind während der Sperre von A nie abgewiesen | beide |
| E2E-021 | Trennung der Bestände: zwei Mandanten A und B mit je einer Mutation, einem `DETERMINISTIC`- und einem `TOKENIZED`-Attribut mit demselben Klartext, einem Recalculation-Auftrag, einem Prozess und einem Regelpaket mit derselben `packageId`; ein Worker verarbeitet beide; ein Prüfpunkt je Mandant, signiert mit dem Schlüssel des Mandanten; danach der Prüfpunkt von B zusätzlich in die Kette von A eingefügt; ein Ereignis je Mandant an einen Consumer | Die Pseudonyme desselben Klartexts unterscheiden sich zwischen A und B (SPEC-300 Nr. 1, SPEC-237 Nr. 2); jeder Auftrag, jede Prozessinstanz und jedes Ereignis trägt den Mandanten seines Auslösers, und die Verarbeitung ändert nur Objekte dieses Mandanten; dieselbe `packageId` gelingt in beiden Mandanten; jede Kette beginnt bei `sequence` 1 mit eigener Kettenwurzel, ein Append in A wartet nicht auf den Kettenkopf von B, und `verifyChain` ist je Mandant `OK` (SPEC-222 Nr. 4); nach dem Einfügen meldet `verifyChain` für A `CHECKPOINT_KEY_UNKNOWN` bzw. `CHECKPOINT_SIGNATURE_INVALID` (SPEC-222 Nr. 4 h)) mit der `tenantId` A und Exit 1, für B keinen Befund | beide |

Die Szenarien E2E-001 bis E2E-021 sind verbindliche Zielabdeckung. Die Szenarien laufen mit mindestens einer
Beispieldomäne ohne IAM-Bezug; sie trägt den Nachweis der zweiten Beispieldomäne
([`LH-FA-09`](lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)).
UI-/IAM-JML-Szenarien werden separat in den Anwendungs- und Adapter-E2E gepflegt (SPEC-090).

### SPEC-304 — Mandantentrennung im Nachweis
Technische Ausführung des Nachweises von [LH-FA-36](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[LH-FA-37](lastenheft.md#lh-fa-37--mandantenverwaltung) und [LH-QA-07](lastenheft.md#lh-qa-07--berechtigungsisolation)
für die Isolation zwischen Mandanten; der Abschnitt fügt keine Anforderung hinzu.
1. **Isolationsfälle der Port-Contract-Fixtures:** Für jeden Driven Port mit mandantengebundenen Daten (Objekt- und
   Relationsspeicher der UnitOfWork, Outbox, Auftragsspeicher, Audit-Port mit Kette und Prüfpunkten,
   `DeletionLogArchive`, `PseudonymVault`, `PseudonymKeyProvider`, Regelkatalog und Policy-Port; zum Speicher der
   UnitOfWork zählen die Datensätze der IAM-Module ohne Typbezug nach SPEC-316 und SPEC-341 Nr. 5) führt das Testkit
   (SPEC-299 Nr. 2) die Fälle der Tabelle in zwei Mandanten A und B mit gleichen Kennungen und gleichen
   Eindeutigkeitswerten aus; `ISO-07` gilt der UnitOfWork und dem Port `TenantRegistry`. Jeder eigene Adapter besteht
   sie (SPEC-300 Nr. 5 b)).

   | Fall | Aufbau | Orakel |
   |---|---|---|
   | `ISO-01` | Lesen nach Kennung und Auflisten: ein Datensatz nur in B, ein weiterer mit derselben Kennung in A und B; Lesen unter A | Unter A nur der eigene Datensatz; die Kennung nur in B wie nicht vorhanden; keine Anzahl, kein Cursor und keine Reihenfolge verrät B |
   | `ISO-02` | Gleichheitsauswahl und Abfragen mit demselben Wert in A und B | Unter A nur Treffer aus A |
   | `ISO-03` | Ändern, Löschen und Versionsprüfung unter A mit einer Kennung, die nur B trägt | Wie nicht vorhanden; B unverändert (Version, Historie, Tresor, Outbox), kein Ereignis und kein Audit-Ereignis in B |
   | `ISO-04` | Eindeutigkeit: derselbe `@Unique`-Wert in A und in B, danach ein zweites Mal in A | Je Mandant einmal zulässig; das zweite Mal in A `UNIQUENESS_VIOLATED` ohne Hinweis auf B |
   | `ISO-05` | Relation unter A auf ein Objekt, das nur B trägt | `RELATION_INVALID`; keine Relation, kein Ereignis; die Datenbank weist eine Relation über die Mandantengrenze auch ohne Prüfung der UnitOfWork ab (Fremdschlüssel, SPEC-256 Nr. 3) |
   | `ISO-06` | Hintergrundbestände: Aufträge mit Lease, Outbox, Audit-Kette mit Prüfpunkten, Löschprotokoll, Tresor und Schlüsselsatz; gleichzeitiger Append an die Ketten von A und B | Ein Worker im Kontext von A übernimmt nur Aufträge von A; jede Kette hat eigene `sequence` und eigene Kettenwurzel; ein Append in B wartet nicht auf den gesperrten Kettenkopf von A; Einträge, Tokens und Schlüssel von A sind unter B nicht auffindbar |
   | `ISO-07` | Sperre: Mutation unter A beginnt vor `SUSPEND` von A und würde danach committen (Fehlerinjektion, SPEC-087) | Nach dem Commit der Sperre wird keine Mutation von A bestätigt (SPEC-300 Nr. 3 e)); ein Aufruf unter B ist nicht betroffen |

2. **Schemaableitung:** `make test` (SPEC-024) prüft zusätzlich zur byte-gleichen Ableitung (SPEC-256 Nr. 6), dass jede
   mandantengebundene Tabelle `tenant_id` trägt, dass `tenant_id` im Primärschlüssel steht und dass jeder Index auf
   Spalten des Datensatzes mit `tenant_id` beginnt (SPEC-256 Nr. 11). Gegenprobe: Ein Fixture mit einer Tabelle ohne
   `tenant_id` lässt die Prüfung fehlschlagen.
3. **Szenarien:** Im Framework-Katalog stehen E2E-010 (Zugriff über Mandantengrenzen), E2E-020 (Mandantenkontext) und
   E2E-021 (Trennung der Bestände) (SPEC-085). Die Mandantenverwaltung ist IAM-spezifisch (SPEC-090); ihre Szenarien
   laufen als Anwendungs- und Adapter-E2E mit denselben Fixtures in der Basiskomposition und in jeder weiteren
   Komposition der Referenzanwendung (SPEC-121 Nr. 3), mit fixierter Uhr (SPEC-084, SPEC-226 Nr. 4):

   | ID | Ablauf | Verbindliches Orakel |
   |---|---|---|
   | `TEN-E2E-001` | Anlegen und Verwalten: ein Principal mit `tenant.manage` im Verwaltungskontext legt A an, sperrt, hebt auf, beantragt die Löschung und nimmt sie zurück | Zustände nach SPEC-301 Nr. 2; je Übergang genau ein `TENANT_CHANGE` mit `tenantChange` in der Kette von A, deren erstes Ereignis `CREATE` ist und deren `previousHash` der SHA-256 von `tenantId` ist; ein Aufruf in A während der Sperre `TENANT_SUSPENDED`, nach der Aufhebung gelingend |
   | `TEN-E2E-002` | Ungültige Aktionen: `CREATE` mit vorhandener `tenantId` (auch nach `DELETED`) und mit ungültiger (leer, 65 Zeichen, Leerzeichen); `RESUME` an `ACTIVE`, `SUSPEND` an `SUSPENDED`, `CANCEL_DELETION` an `ACTIVE` und bei `now` = `deletionDueAt`, eine Anfrage mit `DELETE_DUE` | `TENANT_ALREADY_EXISTS`, `TENANT_ID_INVALID` (nichts angelegt, keine Kette), `TENANT_TRANSITION_INVALID`; Mandantensatz unverändert; wo die Kette besteht, `TENANT_CHANGE` mit `REJECTED` |
   | `TEN-E2E-003` | Berechtigung und Trennung: ein Principal ohne `tenant.manage`; ein Principal mit `tenant.manage`, der Objekte, Regeln, Audit-Ereignisse und die Policy von A lesen und schreiben will; eine Anfrage der Mandantenverwaltung mit Mandantenkontext | `ACCESS_DENIED` und `TENANT_CHANGE` mit `REJECTED` in der Kette von A, kein Zustandswechsel; der Datenzugriff im Verwaltungskontext `TENANT_CONTEXT_MISSING`; die Anfrage mit Mandantenkontext `ACCESS_DENIED` ohne Zustandswechsel |
   | `TEN-E2E-004` | Löschen mit Frist: A mit mehr als `TENANT_ERASURE_BATCH_SIZE` Objekten mit synthetischen Personendaten, Relationen, Aufträgen, Tresoreinträgen und einem wartenden Outbox-Ereignis, daneben B; `REQUEST_DELETION`; die Uhr auf `deletionDueAt` minus 1 s, dann darauf; Abbruch des Löschlaufs nach der ersten Gruppe, Neustart | Vor `deletionDueAt` ist nichts gelöscht; danach Löschung in Gruppen, der Neustart setzt fort und wiederholt nichts, zuletzt `DELETED`; ein Payload-Scanner findet die Werte in Objektspeicher, Versionshistorie, Outbox, Aufträgen und Tresor nicht (SPEC-301 Nr. 5 c)); B unverändert; das Löschprotokoll trägt `{ tenantId, deletedAt }`; `verifyChain` für A `OK`, auch nach `DELETED`, und nach der Änderung eines aufbewahrten Ereignisses `HASH_MISMATCH` mit der `tenantId` A; Signatur- und Verifikationsschlüssel von A sind nicht vernichtet (SPEC-222 Nr. 6 b)), der Schlüsselsatz der Pseudonymisierung von A ist vernichtet (Testprovider, SPEC-301 Nr. 5 e)); `CREATE` mit der `tenantId` `TENANT_ALREADY_EXISTS` |
   | `TEN-E2E-005` | Sperre und Hintergrund: A mit `PENDING`-Aufträgen (Neuberechnung, Provisionierung gegen das Fake-Zielsystem, SPEC-205) und einer Identität, deren `DELETE_DUE` während der Sperre fällig wird; `SUSPEND`; die Uhr über die Fälligkeit; `RESUME`; die Uhr über `LIFECYCLE_POST_RESTORE_DELAY` | Während der Sperre übernimmt kein Worker einen Auftrag von A, das Effektjournal ist leer, die Aufträge sind unverändert; B wird in der Zeit verarbeitet; nach `RESUME` laufen die Aufträge weiter, `DELETE_DUE` der Identität erst nach `LIFECYCLE_POST_RESTORE_DELAY` (SPEC-301 Nr. 6 b)) |
   | `TEN-E2E-006` | Restore mit zwei Mandanten: Sicherung, danach vollständige Löschung von A, Restore (SPEC-203 Nr. 4) | Nach `recordRestore` je Mandant und der Wiederanwendung des Löschprotokolls ist A `DELETION_PENDING` mit `deletionDueAt` = Abschluss des Restore und wird bereinigt (SPEC-301 Nr. 7); die Ketten von A und B bestehen die Prüfung je Mandant unabhängig voneinander |
   | `TEN-E2E-007` | Sperren des eigenen Mandanten: A und B mit der Policy aus dem Fixture; P in A mit `tenant.suspend-own` und ohne `tenant.manage`; Q in A mit allen Berechtigungen in A außer `tenant.suspend-own`; P liest Objekte von A; Q ruft `suspendOwn` in A, P in B (ohne Berechtigung dort); P legt im Verwaltungskontext einen Mandanten an und merkt A zur Löschung vor; P ruft `suspendOwn` in A; danach versucht P, die Sperre im Verwaltungskontext und im Kontext von A aufzuheben, `suspendOwn` zu wiederholen und Objekte von A zu lesen; ein Principal mit `tenant.manage` hebt die Sperre auf | P liest nichts (`ACCESS_DENIED`, kein Datenzugriff durch die Berechtigung); Q in A und P in B: `ACCESS_DENIED`, Mandantensatz unverändert, `TENANT_CHANGE` mit `REJECTED` in der Kette des Mandanten des Kontexts; Anlegen und Löschvormerkung durch P: `ACCESS_DENIED`, nichts angelegt, A unverändert; P in A: A ist `SUSPENDED`, genau ein `TENANT_CHANGE` in der Kette von A mit P als `actor`; danach jeder Aufruf von P in A einschließlich `suspendOwn` und der Aufhebung im Kontext von A `TENANT_SUSPENDED`, die Aufhebung im Verwaltungskontext `ACCESS_DENIED`; nach der Aufhebung durch `tenant.manage` ist A `ACTIVE` mit unveränderten Daten; B ist nie betroffen |
   | `TEN-E2E-008` | Governance über die Mandantengrenze: Rollen, Rollenänderungen, Zugriffsanfragen, Ausnahmen, Kampagnen und Berechtigungsberichte in A und B mit gleichen Namen; ein in A berechtigter Principal greift mit Kennungen aus B lesend und schreibend zu | Jeder Zugriff wie nicht vorhanden; keine Änderung, kein Ereignis, kein Audit-Ereignis in B; die Berichte von A enthalten nur Daten von A |

   Gates: `make e2e-embedded` und `make e2e-distributed` führen die Szenarien aus (SPEC-088); der Bericht folgt
   SPEC-089, die Exit-Codes SPEC-121 Nr. 4. Ein fehlender, doppelter, nicht zugeordneter oder nicht ausführbarer
   Pflichtfall blockiert und gilt nie als bestanden (SPEC-155 Nr. 1). Beide Läufe sind in jedem Release Pflicht
   (SPEC-121 Nr. 3).
4. **Sicherheitsfälle:** `SEC-12` (Zugriff über die Mandantengrenze) und `SEC-31` (Mandantenverwaltung) gegen die
   Bedrohungen THR-012 und THR-032 (SPEC-057, SPEC-113).
5. **Grenze des Nachweises:** Der Nachweis deckt die Trennung der Daten. Eine Last mehrerer Mandanten und die
   Lastisolation
   zwischen ihnen misst keiner der Läufe (SPEC-300 Nr. 11, SPEC-203 Nr. 1).

### SPEC-086 — Testumgebung und Kompositionsmatrix

Die Kennungen `embedded` und `distributed` bezeichnen den Lauf der Basiskomposition bzw. einer weiteren Komposition;
sie stehen als `runtime` in den Berichten. Beide Läufe finden in jedem Release statt (SPEC-121 Nr. 3).
`embedded`: die Basiskomposition der Referenzanwendung (SPEC-283) als Testanwendung in einer JVM, echte Testdatenbank
(Produkt: SPEC-187 Nr. 2)/Transaktion, lokaler Outbox-Worker und kontrolliertes Connector-Zielsystem; **kein**
Kubernetes, Kafka oder Temporal.
`distributed`: die weitere Komposition der Referenzanwendung als echte Services mit Broker (SPEC-298 Nr. 3), Datenbank
(SPEC-187 Nr. 2), Workflow-Engine (SPEC-298 Nr. 4) und Worker in reproduzierbarer Containerumgebung (SPEC-187); der
Dialekt der Testdatenbank ist der des Persistenzadapters (SPEC-254 Nr. 3), und Orakel, die die Testdatenbank nennen,
nehmen ihn an; dazu in jedem Release das Kubernetes-Deployment mit Kind/k3d oder gleichwertiger Umgebung
([LH-RB-01](lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle)). Externe Systeme werden über
kontrollierte HTTP-/Event-Testdoubles mit Effektjournal abgebildet. Tests isolieren Schemas/Topics/Namespaces und
löschen Daten nach Lauf; produktive Credentials/Zielsysteme sind ausgeschlossen.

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
| Release | Vollständige E2E beider Läufe inklusive Crash/Replay, Security-Assertions, Kubernetes-Deployment-Smoke, `make e2e-conformance`, `make conformance-check` (SPEC-036), `make performance-test` (SPEC-203), `make identity-e2e-embedded`, `make identity-e2e-distributed`, `make identity-e2e-report` (SPEC-344), `make governance-e2e-embedded`, `make governance-e2e-distributed` und `make governance-e2e-report` (SPEC-317), die Integrations-E2E aller Ziele einschließlich `make ad-e2e-embedded` und `make ad-e2e-distributed` (SPEC-155), Reportprüfung | Veröffentlichung blockiert |
| Nightly | Längere Chaos-/Last-/Resilienzläufe | Nicht automatisch grün; kein Pflichtcheck von Merge oder Release |

`make e2e-report` validiert Berichte, Abdeckungsmatrix und den Nachweis je Baustein (SPEC-307). `make e2e-conformance`
vergleicht ganze Szenarioläufe von `embedded` und `distributed` über den normalisierten Ergebnis-Digest (SPEC-089);
`make conformance-check` (SPEC-036) vergleicht dagegen Port-Contract- und Konformitätsfixtures und bleibt ein eigenes
Gate. Der Kubernetes-Deployment-Smoke läuft in der Release-Stufe als Teil von `make e2e-distributed` und wird im Bericht
getrennt ausgewiesen. Die Exit-Codes folgen SPEC-121 Nr. 4 (`1` bei Assertion-/Parity-Fehler, `2` bei Konfiguration,
Infrastruktur, fehlendem Runner oder Nachweis). Sonstige Exit-Codes sind Fehler. `BLOCKED`, `SKIPPED`, `ERROR`,
`UNKNOWN` oder fehlende Pflichtresultate blockieren; dokumentierte Risikoakzeptanz wandelt keinen fehlenden Test in
`PASS` um. Jeder Release führt beide Läufe und die Vergleiche zwischen ihnen; ein fehlender, nicht ausgeführter oder
fehlgeschlagener Lauf blockiert (SPEC-121 Nr. 3).

### SPEC-089 — E2E-Reportvertrag

Pro Test und Lauf: JUnit XML sowie JSON nach `tests/e2e/report.schema.json` mit `schemaVersion`, `runId`, `commit`,
`artifactDigest`, `scenarioId`, `runtime`, `status`, `durationMs`, `assertions`, `evidenceRefs`, `toolVersion`,
`normalizedResultDigest`, in den Governance-E2E zusätzlich `governanceCoverage` (SPEC-317), in den E2E zu Organisation,
Datierung und Dienstidentitäten `identityCoverage` (SPEC-344). Der Paritätsreport vergleicht `normalizedResultDigest`
und dokumentiert bei Abweichungen einen strukturierten Diff. Reports werden mit Build-ID archiviert; fehlende, doppelte
oder nicht zugeordnete Resultate blockieren. Keine Secrets in Belegen. `runtime` ist `embedded` oder `distributed`; ein
Bericht ohne `runtime` oder mit einem anderen Wert gilt als unvollständig und blockiert. Erwartet werden in jedem
Release die Resultate beider Läufe, in den Integrations-E2E je Lauf für jede Zielkennung (`target`, SPEC-155 Nr. 4,
SPEC-121 Nr. 5); ein fehlendes, nicht ausgeführtes oder fehlgeschlagenes Resultat blockiert.

### SPEC-307 — Nachweis je Baustein
Technische Ausführung des Nachweises je Baustein nach
[LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) und
[LH-FA-16](lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom): Jeder Adapter, jeder Connector und das Testkit
hat in jedem Release seine Testumgebung und seine E2E. Die Zuordnung ist geschlossen (SPEC-121 Nr. 1).

| Baustein | Testumgebung | E2E |
|---|---|---|
| `blf-persistence-postgresql` | Testdatenbank (SPEC-086, SPEC-187 Nr. 3) | E2E-001, E2E-005, E2E-007, E2E-010 (SPEC-085), beide Läufe |
| `blf-security-oidc` | Keycloak-Testinstanz als Issuer (SPEC-117) | KC-E2E-001, KC-E2E-002 (SPEC-117), beide Läufe |
| `blf-observability-otel` | OpenTelemetry Collector als Test-Empfänger (SPEC-132) | E2E-015 (SPEC-085), beide Läufe |
| `blf-messaging-kafka` | Broker der weiteren Komposition (SPEC-298 Nr. 3) | E2E-002, E2E-005 (SPEC-085), Lauf `distributed` |
| `blf-process-temporal` | Workflow-Engine der weiteren Komposition (SPEC-298 Nr. 4) | E2E-004, E2E-005 (SPEC-085), Lauf `distributed` |
| `blf-spring-boot-starter` | Testaufbau mit Spring Boot und Testdatenbank | `START-E2E-001`, `START-E2E-002` (unten) |
| `blf-testing` | Externes Testprojekt (SPEC-299 Nr. 5) | `OWN-ADAPTER-01` bis `OWN-ADAPTER-03` (SPEC-299 Nr. 5) |
| `open-iam-connector-keycloak` | Keycloak-Testinstanz (SPEC-170) | KC-E2E (SPEC-117), PROV-E2E (SPEC-155), beide Läufe |
| `open-iam-connector-scim` | SCIM-Testinstanz (SPEC-221) | SCIM-E2E (SPEC-151), PROV-E2E (SPEC-155), beide Läufe |
| `open-iam-connector-ldap` | OpenLDAP (SPEC-155 Nr. 3) | LDAP-E2E (SPEC-152), PROV-E2E (SPEC-155), beide Läufe |
| `open-iam-connector-active-directory` | AD-kompatibler Domänencontroller (SPEC-321) | AD-E2E (SPEC-322), PROV-E2E (SPEC-155), beide Läufe |
| `open-iam-connector-aws-iam`, `open-iam-connector-aws-identity-center`, `open-iam-connector-kubernetes`, `open-iam-connector-vault`, `open-iam-connector-azure`, `open-iam-connector-google` | Je Artefakt die Testumgebung seines Ziels (SPEC-205) | CLOUD-E2E (SPEC-153), PROV-E2E (SPEC-155), je Artefakt und beide Läufe |
| `open-iam-connector-jdbc` | PostgreSQL-Testdatenbank (SPEC-155 Nr. 3) | JDBC-E2E (SPEC-154), PROV-E2E (SPEC-155), beide Läufe |

Die Szenarien des Starters laufen mit `make e2e-embedded` (SPEC-088); der Bericht folgt SPEC-089 mit `runtime`
`embedded`.

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| `START-E2E-001` | Der Testaufbau bindet `blf-spring-boot-starter`, den BLF-Kern und `blf-persistence-postgresql` über `blf-bom` ein, startet und führt einen autorisierten Command aus | Der Starter verdrahtet die Ports für Bootstrap, Konfiguration und Lifecycle (SPEC-099, SPEC-101): Zustand, Audit und Outbox wie erwartet (SPEC-083); keine ausgehende Verbindung außer zur Testdatenbank |
| `START-E2E-002` | Derselbe Testaufbau ohne Transaktionsadapter | Start abgewiesen mit `TRANSACTION_ADAPTER_NOT_CONFIGURED` (SPEC-120), keine Anfrage angenommen, Datenhaltung unverändert |

- a) Der Bericht von `make e2e-report` führt `componentCoverage` (Abbildung Artefakt auf `{ environment, scenarios }`,
  `scenarios` die bestandenen Szenario-IDs je Lauf); der Release-Nachweis archiviert ihn.
- b) Ein Baustein ohne Zeile, ein fehlendes, nicht ausgeführtes oder fehlgeschlagenes Szenario seiner Zeile blockiert
  (SPEC-121 Nr. 4). Gegenprobe: Ein Lauf ohne die Szenarien eines Bausteins lässt `make e2e-report` fehlschlagen.

### SPEC-090 — Abgrenzung und Abnahme

Framework-E2E prüfen nur generische fachliche Workflows. IAM-/IGA-spezifische Joiner-Mover-Leaver-, Antrags-,
Rezertifizierungs- und UI-E2E liegen in der Referenzanwendung (der Lebenszyklus der Identität: SPEC-234; Organisation,
Datierung und Dienstidentitäten: SPEC-344; die Governance: SPEC-317; die Pseudonymisierung: SPEC-242); sie dürfen
Framework-E2E nicht ersetzen. Conformance- und Port-Contract-Tests bleiben separate Gates; E2E ersetzt weder Unit-,
Port-Contract-, Security-Negativ-, ABI-, SBOM- noch Architekturprüfungen. Ein Gate ist erst **technisch nachgewiesen**,
wenn Runner, isolierte Umgebung, Testdaten, Reports und reproduzierbare CI-Läufe für denselben Commit/Artefakt-Digest
vorliegen. Ein Gate ohne diese Nachweise hat den Status `NOT_IMPLEMENTED` (SPEC-121 Nr. 2).

**Abgleich des Release-Nachweises:** `make release-evidence-check` gleicht jedes Gate, das der Release-Nachweis als
implementiert oder bestanden ausweist, gegen die archivierten Laufnachweise ab
([LH-QA-26](lastenheft.md#lh-qa-26--wartbarkeit-iam-publikations--und-kompatibilitätsqualität)): Zu jedem solchen Gate
muss ein Bericht mit `commit` und `artifactDigest` des Release und dem Status `PASS` vorliegen (SPEC-055, SPEC-074,
SPEC-081, SPEC-089). Ein ausgewiesenes Gate ohne Laufnachweis, mit dem Laufnachweis eines anderen Commits oder mit einem
anderen Status ist ein Befund (`FAIL`, Exit 1); ein Gate ohne Laufnachweis wird als `NOT_IMPLEMENTED` ausgewiesen.
Gegenprobe: Ein Release-Nachweis, der ein Gate ohne Laufnachweis ausweist, lässt das Gate fehlschlagen.

## 10. OIDC und Keycloak-Referenzintegration

Technische Ausführung von [`LH-FA-24`](lastenheft.md#lh-fa-24--providerneutrale-authentisierung) und
[`LH-FA-25`](lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel).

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
übernommen, `issuer` und `sub` identifizieren den externen Principal, und `tenantId` setzt der Adapter nur aus dem
Mandantenclaim seiner Konfiguration (SPEC-042, SPEC-300 Nr. 2 c)); fehlt er, folgt `TENANT_CONTEXT_MISSING`.
`identityId` setzt er nur aus dem Identitätsclaim, den seine Konfiguration nennt (SPEC-042 g)); fehlt der Claim, trägt
er mehr als einen Wert oder ist kein Identitätsclaim konfiguriert, bleibt `identityId` leer, und Operationen mit
Vier-Augen-Regel werden mit `IDENTITY_CONTEXT_MISSING` abgewiesen.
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
  fehlender Mappingentscheidung fail-closed. Das Mandantenmodell ist die Installation mit mehreren Mandanten
  (SPEC-300); ein Realm oder ein anderer externer Identitätsbereich ist nicht automatisch ein Mandant, und ein Mandant
  kann einen oder mehrere Bereiche eines Zielsystems nutzen. Jede Zielkonfiguration nennt genau einen Mandanten
  (SPEC-300 Nr. 9 b)).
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
  der Betreiber die Rechte im Ziel (SPEC-212). Die Policy der Anbindung eines Mandanten verantwortet dessen Security
  Officer (SPEC-202 Nr. 12).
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
identische fachliche Fixtures für die Basiskomposition und jede weitere Komposition der Referenzanwendung. Prüfen
Token-Validierung, den Konten-Lebenszyklus verwalteter Benutzer (Joiner, Änderung, Leaver, ausdrückliches Löschen),
autorisierte Gruppen-/Rollenzuweisung, Entzug, Wiederholung, Recovery, Reconciliation und Zielzustand. Keine
Abhängigkeit der Suite der Basiskomposition von Kubernetes/Kafka/Temporal. Szenarien `KC-E2E-001–010` stehen in
SPEC-117, die familienübergreifenden Pflichtfälle `PROV-E2E-001–011` in SPEC-155. Die Keycloak-E2E sind in jedem
Release Pflicht (SPEC-121 Nr. 5).

### SPEC-098 — Veröffentlichung und Nachweise

Die Targets `make oidc-security-check`, `make keycloak-e2e-embedded`, `make keycloak-e2e-distributed` und
`make keycloak-e2e-report` sind Anwendungs- und Adapter-Gates. `make oidc-security-check` führt für den OIDC-Adapter
(SPEC-109) die Authentisierungs-Negativtests (SPEC-096) und die Fälle `SEC-19`, `SEC-27` und `SEC-30` (SPEC-057) in der
Basiskomposition und in jeder weiteren Komposition der Referenzanwendung aus. Die Exit-Codes folgen SPEC-121 Nr. 4: 0
ausschließlich bei vollständigen PASS-Nachweisen; jede andere Rückgabe blockiert. Die Keycloak-Gates ergänzen
BLF-Conformance und Framework-E2E, ersetzen sie nicht; alle Targets dieses Abschnitts sind in jedem Release Pflicht
(SPEC-121 Nr. 3 und Nr. 5). Die Keycloak-Version wird über den Image-Digest der Testinstanz fixiert (SPEC-117); die
Policy der Anbindung eines Mandanten verantwortet dessen Security Officer (SPEC-202 Nr. 12).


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
Technische Ausführung von [LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) auf dem Port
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
[`LH-FA-27`](lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen).

### SPEC-099 — Primärer Consumer-Vertrag

Die IAM-/IGA-Library stellt versionierte Kotlin- und Java-verwendbare In-Process-APIs bereit. Bootstrap, Lifecycle,
Transaktionsgrenzen und Dependency Injection steuert die Library nicht selbst; sie bietet dafür dokumentierte Ports
(SPEC-025, SPEC-026). Netzwerkzugriffe sind keine
Voraussetzung für den API-Einstieg.

### SPEC-100 — IAM-Modulgrenzen

Die IAM-Module sind `open-iam-api`, `open-iam-identity`, `open-iam-access`, `open-iam-governance` und
`open-iam-provisioning`, dazu die Connector-Adapter (SPEC-150). `open-iam-access` führt Rollenkatalog, Zuweisungen,
Ausnahmen und die Zuweisungsschranke (SPEC-308, SPEC-309), `open-iam-governance` Anfragen, Genehmigung der Ausnahmen,
Rezertifizierung und Berichte (SPEC-310 bis SPEC-313); `open-iam-governance` hängt von `open-iam-access` ab, nie
umgekehrt. Eine Komposition ist kein IAM-Modul (SPEC-101).
IAM-Domänenmodule dürfen auf generische BLF-Ports zugreifen, nicht umgekehrt. Jeder Release veröffentlicht die
Artefakte nach SPEC-110.

### SPEC-101 — Bootstrap in der JVM der Anwendung

Die Komposition, also die Verdrahtung von Kern, Ports und Adaptern zu einer lauffähigen Anwendung, bildet die Anwendung;
das Framework liefert Bausteine und keine Komposition. Der Bootstrap der Anwendung verdrahtet IAM-Ports, BLF-Kern,
Persistenz und Audit lokal in der JVM der Anwendung, lädt die Typmodule aus dem Classpath und registriert sie (SPEC-253
Nr. 4, SPEC-255 Nr. 4); kein eigener IAM-Dienst, HTTP, Kubernetes, Kafka, Temporal, Keycloak oder Spring ist
obligatorisch. Fehlende Ports müssen mit typisiertem Fehler sichtbar werden, auch der Port `TenantRegistry` (SPEC-301
Nr. 1 e)), ohne den kein Aufruf seinen Mandanten prüfen kann (`PORT_NOT_CONFIGURED`, SPEC-120). Die lokale Verdrahtung
unterstützt dieselben fachlichen Invarianten wie eine Verdrahtung mit Broker, Workflow-Engine und mehreren Services.

Die Anwenderdokumentation des Frameworks beschreibt, wie eine Anwendung eine Komposition in einem JVM-Prozess und eine
Komposition mit Broker, Workflow-Engine und mehreren Services aus Kern, Ports und Adaptern bildet: die einzubindenden
Bausteine, die anzubindenden Ports, die Reihenfolge von Start und Betrieb sowie die Fehler, die ein fehlender Port oder
eine falsche Reihenfolge erzeugt (`TRANSACTION_ADAPTER_NOT_CONFIGURED`, `PORT_NOT_CONFIGURED`,
`TYPE_REGISTRATION_INVALID`, SPEC-120); dazu den Hinweis, dass die Anwendung ihr Schema selbst aktuell hält. Die
Referenzanwendung bildet in jedem Release die Basiskomposition und die weitere Komposition (SPEC-283 Nr. 2).

Der Start veröffentlicht und migriert nichts, auch bei eigener Persistenz: Er leitet die Snapshots ab (SPEC-255
Nr. 4) und führt kein DDL aus.

Bezug: [LH-QA-09](lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) (Betrieb in einem
JVM-Prozess ohne verteilte Infrastruktur): die Prüfung ist `make embedded-smoke` (SPEC-037); die Testumgebung der
Basiskomposition beschreibt SPEC-086.

### SPEC-102 — Weitere Komposition und Remote-API

Eine weitere Komposition (mit Broker, Workflow-Engine oder mehreren Services) bildet die Anwendung aus denselben
Bausteinen (SPEC-101); das Framework liefert sie nicht. REST und Kubernetes sind Adapter/Deployment-Varianten über
denselben IAM-Anwendungsfall-Ports, keine zweite fachliche Implementierung. In-Process-API und Remote-API müssen anhand
gemeinsamer Contract-Szenarien fachlich übereinstimmen; diese Szenarien laufen gegen jede weitere Komposition der
Referenzanwendung (SPEC-283 Nr. 2).

### SPEC-103 — IAM-BOM und Publikation

`open-iam-bom` (`packaging=pom`) verwaltet alle eigenen IAM-Artefakte der Matrix SPEC-110 außer sich selbst; jeder
Release des gemeinsamen IAM-Release-Trains veröffentlicht sie. Kein automatisches Einbringen von Dependencies. BLF-BOM
bleibt separat, IAM-BOM referenziert bzw. dokumentiert eine kompatible BLF-Version; die Policy dafür führt SPEC-200.
Group-ID und Repository führt SPEC-201.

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

E2E startet eine fremde Kotlin-/Java-Anwendung mit IAM-Libraries und echter Testpersistenz, führt die Szenarien der
Module Identity, Access, Governance und Provisioning
([LH-QA-25](lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung)) ohne separaten Dienst aus und
vergleicht mit jeder weiteren Komposition der Referenzanwendung. Sicherheit, Audit, Outbox und Fehlerwiederanlauf werden
überprüft.

Gate: `make library-first-e2e` führt die Szenarien `LIB-E2E` je externer Consumer-Anwendung (Kotlin und Java, SPEC-118)
gegen die Artefakte des Release-Kandidaten aus dem isolierten Repository (SPEC-064) aus
([LH-FA-26](lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries),
[LH-FA-27](lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen),
[LH-QA-25](lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung)). Die Exit-Codes folgen SPEC-121
Nr. 4; ein fehlender Runner ist `NOT_IMPLEMENTED` (SPEC-118), und ein entfernter Pflichtfall lässt das Gate
fehlschlagen. Der Bericht folgt SPEC-089 und trägt zusätzlich `consumerLanguage` und die aufgelösten Module
`resolvedModules`.

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| LIB-E2E-001 | Die externe Kotlin- und die externe Java-Consumer-Anwendung binden `open-iam-api`, `open-iam-identity`, `open-iam-access` und den BLF-Kern über das IAM-BOM ein, bilden ihre Komposition in einem JVM-Prozess, initialisieren die Ports und führen je einen autorisierten IAM-Anwendungsfall ([Glossar des Lastenhefts](lastenheft.md#glossar-iam-anwendungsfall)) aus | Der Anwendungsfall läuft vollständig in-process: Zustand, Audit und Outbox wie erwartet (SPEC-083); die Testumgebung lässt nur die Verbindung zur Testpersistenz zu, und jede weitere ausgehende Verbindung ist ein Befund; der Java-Consumer wird ohne Kotlin-Compiler gebaut und nutzt nur die dokumentierten Java-kompatiblen API-Oberflächen |
| LIB-E2E-002 | Nur ein Teil der Module eingebunden: ohne `open-iam-governance` und `open-iam-provisioning`; direkte Zuweisung einer Rolle mit und ohne `approvalRequired` | Build und Start gelingen; der aufgelöste Abhängigkeitsbaum enthält die nicht eingebundenen Module nicht als Pflichtabhängigkeit, und `make dependency-check` (SPEC-106) besteht; die genehmigungspflichtige Rolle wird mit `ROLE_APPROVAL_REQUIRED` abgewiesen, die andere zugewiesen |
| LIB-E2E-003 | Eine erforderliche Port-Implementierung außer `UnitOfWork` fehlt (ohne `UnitOfWork`: E2E-017, SPEC-085); ein Modul stammt aus einer anderen Version als das IAM-BOM | Start abgewiesen mit `PORT_NOT_CONFIGURED` (SPEC-120, SPEC-101) bzw. der Build scheitert mit eindeutiger Diagnose; kein stiller Remote-Fallback: keine ausgehende Verbindung außer zur Testpersistenz |
| LIB-E2E-004 | Dieselben Anwendungsfälle wie LIB-E2E-001, LIB-E2E-006 und LIB-E2E-007 in jeder weiteren Komposition der Referenzanwendung (SPEC-283 Nr. 2) | Ergebnisse und Sicherheitsinvarianten (Autorisierung, Audit) stimmen mit dem In-Process-Lauf überein (`normalizedResultDigest`, SPEC-089) |
| LIB-E2E-005 | Abbruch der Consumer-Anwendung nach dem Commit einer Mutation und Neustart; Principal ohne Berechtigung | Keine verlorene oder doppelte fachliche Wirkung, Outbox nach dem Neustart zugestellt; ohne Berechtigung `ACCESS_DENIED` ohne Mutation |
| LIB-E2E-006 | Die externe Kotlin- und die externe Java-Consumer-Anwendung binden zusätzlich `open-iam-governance` ein und führen je die Governance-Anwendungsfälle aus: Rolle vorschlagen und freigeben, Anfrage, Genehmigung, Ausnahme, Rezertifizierung, Bericht | Vollständig in-process wie in LIB-E2E-001: Zustand, Audit und Outbox wie erwartet; Java nur mit den dokumentierten Java-kompatiblen Oberflächen; die Vier-Augen-Regel wirkt mit der Identität im Sicherheitskontext |
| LIB-E2E-007 | Die externe Kotlin- und die externe Java-Consumer-Anwendung binden `open-iam-identity`, `open-iam-access` und `open-iam-governance` ein und führen je die Anwendungsfälle zu Organisation, Datierung und Dienstidentitäten aus: Einheit und Vorgesetzte pflegen, Genehmigung durch die Vorgesetzte, Eintritt zum Datum mit gesetzter Uhr, Dienstidentität mit Verantwortlicher anlegen, nach einer Rückkehr einen Ruheeintrag bestätigen (SPEC-337 bis SPEC-340) | Vollständig in-process wie in LIB-E2E-001: Zustand, Audit und Outbox wie erwartet; Java nur mit den dokumentierten Java-kompatiblen Oberflächen |

### SPEC-106 — Dependency-, SBOM- und Security-Gates

Für IAM-JARs gelten die vorhandenen Supply-Chain-Gates sinngemäß. Dependency-Gates untersagen Rückkanten BLF→IAM und
unbeabsichtigte Pflichtadapter. `make dependency-check` prüft den aufgelösten Abhängigkeitsbaum (Maven und Gradle,
SPEC-064) der veröffentlichten Artefakte `open-iam-api`, `open-iam-identity`, `open-iam-access` und
`open-iam-governance` ([LH-QA-25](lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung)):
Weder ein Adapter-Modul (`blf-messaging-kafka`, `blf-process-temporal`) noch ein Artefakt von Spring, Kafka, eines
Kubernetes-Clients oder von Keycloak ist Pflichtabhängigkeit (Scope `compile` bzw. `runtime`), und kein BLF-Artefakt
hängt von einem IAM-Artefakt ab; die Koordinaten-Präfixe der verbotenen Abhängigkeiten stehen in der
Harness-Konfiguration. Ein Treffer ist ein Befund (`FAIL`, Exit 1). Gegenprobe: Ein Fixture-Modul, das eine solche
Pflichtabhängigkeit einführt, lässt das Gate fehlschlagen. Die Einbindung von OIDC und Keycloak ist optional;
Autorisierung verbleibt in der IAM-Anwendung. `NOT_IMPLEMENTED` ist kein PASS.

## 12. Modulmatrix, Fitness-Regeln, Threat-Register und Supply-Chain-Orakel

### SPEC-107 — BLF-Modulmatrix

Die Matrix legt den Zuschnitt des Frameworks fest. Jeder Release veröffentlicht jede Zeile als Maven-Artefakt
(SPEC-059). Die Einbindung der Adapter und des Testkits ist optional: Keines von ihnen ist Pflichtabhängigkeit des
Kerns, und eine Anwendung bindet nur ein, was sie nutzt. Das Framework besteht aus dem BLF-Kern, der Anwendungsschicht
(den IAM-/IGA-Modulen), den Ports (Driving und Driven) und den Adaptern, dazu dem Werkzeug (dem Testkit); die Rolle je
Modul nennt die Spalte „Schicht / Rolle“, ihre Abbildung SPEC-279 Nr. 2. Die Abhängigkeitsrichtung je Artefakt (Spalten
„Erlaubte Abhängigkeit“ und „Verboten / Bedingung“) ist dagegen normativ für die Architektur-Gates (SPEC-076, SPEC-061);
die Kanten werden als Build-Regeln durchgesetzt. Die `groupId` führt SPEC-201.

| Artefakt | Schicht / Rolle | Erlaubte Abhängigkeit (Richtung) | Verboten / Bedingung |
|---|---|---|---|
| `blf-api` | BLF-Kern: öffentliche Ports/Contracts; Annotationen der Typdeklaration (SPEC-253); Mandantenkontext und Port `TenantRegistry` (SPEC-300, SPEC-301) | JDK/Kotlin Standardbibliothek | Technische Adapter, IAM |
| `blf-model` | BLF-Kern: domänenneutrale Typen | `blf-api` soweit erforderlich | IAM, Framework-Adapter |
| `blf-rules` | BLF-Kern: deklarative Syntax/Validierung | `blf-api`, `blf-model` | Beliebiger Kunden-Code, I/O |
| `blf-engine` | BLF-Kern: Auswertung/Dependencies | `blf-rules`, `blf-model`, `blf-api` | Kafka, Spring, DB-Treiber |
| `blf-process` | BLF-Kern: generischer Prozesskern | `blf-api`, `blf-model` | Konkrete Workflow-Engine |
| `blf-catalog` | BLF-Kern: Paket-/Snapshot-Verträge; Typregistratur, Snapshot-Ableitung und Vergleich (SPEC-253, SPEC-255) | `blf-api`, `blf-model`, `blf-rules` | Remote-Transport im Kern |
| `blf-security` | BLF-Kern: Security-Kontext/Policies; Pseudonymisierung (Verfahren, Rückführung, Läufe, SPEC-236) | `blf-api`, `blf-model`; Kryptographie des JDK | IAM-Policy-Implementierung |
| `blf-testing` | Werkzeug: Testkit/Conformance; Port-Contract-Fixtures aller Ports und Contract-Szenarien der Driving Ports (SPEC-078, SPEC-299 Nr. 2) | Öffentliche Test-/Runtime-APIs | Produktive Abhängigkeit auf das Testkit |
| `blf-persistence-postgresql` | Driven Adapter für PostgreSQL, der mitgelieferte Persistenzadapter (auch Tresor der rückführbaren Pseudonyme, SPEC-236; Ableitung der Schemadatei, SPEC-256; Isolation je Mandant, SPEC-300 Nr. 5); jedes weitere Datenbankprodukt ist ein eigener Adapter, dessen Konformität die Port-Contract-Fixtures belegen (SPEC-299 Nr. 3) | Outbound-Ports und JDBC | Rückabhängigkeit des Kerns |
| `blf-observability-otel` | Driven Adapter für OTel | Observability-Port und OTel | Pflicht für reine Kern-Auswertung |
| `blf-messaging-kafka` | Driven Adapter für den Broker (Consumer als Driving Adapter, SPEC-279 Nr. 2 b)) | Messaging-Port und Kafka | Pflicht für den Betrieb in einem JVM-Prozess |
| `blf-process-temporal` | Prozess-Port-Adapter (Driven Adapter) für Temporal; die Instanz bleibt nach SPEC-124 maßgeblich | Prozess-Port (`blf-api`) und Temporal-Client | Pflicht für den Betrieb in einem JVM-Prozess; eigene fachliche Engine; Rückabhängigkeit des Kerns |
| `blf-spring-boot-starter` | Boot-Adapter (Adapter, keine Komposition) für die Ports von Bootstrap, Konfiguration und Lifecycle (SPEC-099) | BLF-Publikations-API und Spring | Rückabhängigkeit des Kerns |
| `blf-security-oidc` | Generischer OIDC-Adapter, Driving Adapter (SPEC-109) | Security-Port und OIDC | Pflicht für den Kern; Rückabhängigkeit des Kerns |
| `blf-bom` | Maven POM / Versionskatalog | Nur `dependencyManagement` | Runtime-Dependency, Drittanbieter-Pins |

Typmodule (SPEC-253 Nr. 1) stehen nicht in dieser Matrix: Das Typmodul der Anwendung ist ein eigenes Artefakt mit
eigenen Koordinaten (SPEC-201), die Typartefakte der IAM-Module führt SPEC-110. Die Referenzanwendung (SPEC-283) steht
nicht in dieser Matrix: Sie ist die vom Projekt bereitgestellte Anwendung des Nachweises und kein veröffentlichtes
Artefakt der Library, hat keinen Eintrag im `blf-bom` (SPEC-108) und trägt keine Kompatibilitätszusage (SPEC-063).

Die Matrix führt keine Komposition: Die Komposition, also die Verdrahtung von Kern, Ports und Adaptern zu einer
lauffähigen Anwendung, bildet die Anwendung (SPEC-101); das Framework liefert die Bausteine der Matrix. Die Artefakte
`blf-persistence-postgresql`, `blf-messaging-kafka`, `blf-process-temporal`, `blf-observability-otel` und
`blf-spring-boot-starter` sind Adapter des Frameworks, `blf-testing` das Werkzeug; welche Adapter eine
Komposition einbindet, bestimmt sie selbst, und welches Produkt ein Adapter bindet, legt SPEC-298 fest. Zu jedem Port
kann ein Anwender einen eigenen Adapter schreiben; was das Framework dafür zugänglich macht, legt SPEC-299 fest.

Die Maven-Artefakte sind Publikationsmodule, nicht automatisch 1:1 Gradle-Projekte. Der generische Kern erhält keine
Abhängigkeit auf IAM/IGA, Spring, Kafka, JPA oder Kubernetes; jede Komposition verwendet dieselben fachlichen
Port-Contracts. Jeder Release veröffentlicht alle Artefakte der Matrix; sein Release-Manifest weist sie aus (SPEC-059,
SPEC-067). Group-ID, Basispaket und Repository führt SPEC-201; die SemVer-Politik und die Kotlin-/JDK-Supportmatrix
führen SPEC-200 und SPEC-199.

### SPEC-108 — Publikationsinvarianten

1. **Ein gemeinsamer Release-Train:** Für alle in einem Release veröffentlichten BLF-Artefakte gilt dieselbe Version;
   jeder Release veröffentlicht alle Artefakte der Matrix SPEC-107, und `blf-bom` verwaltet alle außer sich selbst.
2. **Ein BOM:** `blf-bom` wird als `pom` veröffentlicht und verwaltet nur eigene BLF-Koordinaten. Ein BOM allein
   erzwingt keine Laufzeitkompatibilität.
3. **Kein Zyklus:** Jede Build-Dependency ist gerichtet; alle Module des Release-Trains verwenden dieselbe fachliche
   Engine.
4. **Keine Technologiekopplung:** Das Framework läuft in einem JVM-Prozess ohne Spring, Kafka, Kubernetes und
   separaten Service.
5. **Consumer-Probe:** Externe Gradle-/Maven-Projekte lösen den publizierten Release-Kandidaten auf und kompilieren.
6. **Release-Integrität:** Bereits publizierte Versionen werden nicht überschrieben; ABI und POM-Metadaten werden
   geprüft.

Einbindung (illustrativ; die Version ist ein Platzhalter, keine veröffentlichte Koordinate). Gradle:

```kotlin
dependencies {
    implementation(platform("io.github.pt9912.openiam:blf-bom:1.0.0"))
    implementation("io.github.pt9912.openiam:blf-engine")
    implementation("io.github.pt9912.openiam:blf-persistence-postgresql")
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

Für Maven werden die benötigten Artefakte zusätzlich in `<dependencies>` deklariert.

`blf-bom` ist Maven-Dependency-Management, **keine SBOM**. Alle veröffentlichten Framework-JARs erhalten
eine CycloneDX-SBOM (SPEC-067–074); `blf-bom` erhält einen eigenen Metadaten-/SBOM-Nachweis. SBOM-Generator, Scanner und
Signing gehören zum Build-/Release-Prozess und sind keine Maven-Runtime-Libraries des Frameworks.

### SPEC-109 — OIDC- und Keycloak-Artefakte

`blf-security-oidc` ist der generische OIDC-Adapter. Jeder Release veröffentlicht ihn und nimmt ihn nach der
Release-Train-Policy in den BLF-BOM auf; er unterliegt wie jedes Artefakt den API/ABI- und Release-Gates (SPEC-059).
Seine Einbindung ist optional. Der Keycloak-Connector ist das Connector-Artefakt `open-iam-connector-keycloak`
(SPEC-110), kein generisches BLF-JAR und **nicht** im BLF-BOM; er implementiert den Provisionierungsport, und die
BLF-Engine hängt nicht von Keycloak ab. Externe Keycloak-/OIDC-Bibliotheken verwaltet der BLF-BOM nicht als
Drittanbieter-Dependencies. Der OIDC-Adapter kann den Mandanten aus einem Claim lesen, dessen Name seine Konfiguration
nennt (SPEC-300 Nr. 2 c)). Die Connector-Artefakte der weiteren Zielfamilien führt SPEC-110; ihre Regeln stehen in
SPEC-150.

### SPEC-110 — IAM-Artefaktmatrix

Die BLF-Matrix (SPEC-107) bleibt gültig, ist aber nicht die vollständige Produktmatrix: `open-iam` stellt
IAM-Fachlibraries als primäres Produkt bereit. Jeder Release veröffentlicht alle Artefakte der Matrix. Kein
IAM-Artefakt ist ein Pflichtadapter, und keines ist eine Komposition (SPEC-101); „Nein“ in der Spalte „Pflichtadapter?“
heißt, dass die Einbindung optional ist.

| IAM-Artefakt | Zweck | Zulässige Richtung | Pflichtadapter? |
|---|---|---|---|
| `open-iam-api` | Öffentliche IAM-Ports/Use-Case-Verträge, darunter `TenantAdministrationPort` (SPEC-301), die Ports der Governance (SPEC-314 Nr. 1) und die Ports und Verträge nach SPEC-341 Nr. 1 | BLF-API/Model soweit erforderlich | Nein |
| `open-iam-identity` | Identitäten und ihr Lebenszyklus (SPEC-224), Organisation, Datierung, Dienstidentitäten und ruhende Beziehungen (SPEC-337 bis SPEC-340), Mandantenverwaltung (SPEC-301) | IAM-API, BLF-Ports | Nein |
| `open-iam-access` | Rollenkatalog mit Freigabe der Änderungen, Zuweisungen mit Befristung, Ausnahmen, Zuweisungsschranke (SPEC-308, SPEC-309, SPEC-315) | IAM-API, BLF-Ports; nie `open-iam-governance` | Nein |
| `open-iam-governance` | Zugriffsanfragen, Funktionstrennung, Rezertifizierung, Berechtigungsberichte (SPEC-310 bis SPEC-313) | IAM-API, `open-iam-access`, BLF-Ports | Nein |
| `open-iam-provisioning` | Sollzustand (auch aus dem Lebenszyklus der Identität, SPEC-225), Port `ProvisioningTarget` (SPEC-093) und Provisionierungszustandsmaschine (SPEC-119 Nr. 3) | IAM-API, BLF-Ports | Nein |
| `open-iam-identity-types` | Typartefakt (Typmodul, SPEC-253 Nr. 7): Typ `identity`, erweiterbar, und Typ `org_unit` | `blf-api` (Annotationen) | Nein |
| `open-iam-access-types` | Typartefakt: Typ `role`, erweiterbar | `blf-api` (Annotationen) | Nein |
| `open-iam-provisioning-types` | Typartefakt: Typ `account`, erweiterbar | `blf-api` (Annotationen) | Nein |
| `open-iam-connector-keycloak` | Provisionierungsziel Keycloak (SPEC-220) | IAM-Provisionierungsports | Nein |
| `open-iam-connector-scim` | Provisionierungsziel SCIM 2.0 (SPEC-142) | IAM-Provisionierungsports | Nein |
| `open-iam-connector-ldap` | Provisionierungsziel LDAP (SPEC-144) | IAM-Provisionierungsports | Nein |
| `open-iam-connector-active-directory` | Provisionierungsziel Active Directory (SPEC-319) | IAM-Provisionierungsports | Nein |
| `open-iam-connector-aws-iam`, `open-iam-connector-aws-identity-center`, `open-iam-connector-kubernetes`, `open-iam-connector-vault`, `open-iam-connector-azure`, `open-iam-connector-google` | Je ein Artefakt je Cloud- und Infrastruktur-Ziel (SPEC-146), damit die Client-Bibliothek eines Ziels nur in Anwendungen gelangt, die es nutzen | IAM-Provisionierungsports | Nein |
| `open-iam-connector-jdbc` | Provisionierungsziel Datenbank (SPEC-148) | IAM-Provisionierungsports | Nein |
| `open-iam-bom` | IAM-Versionskatalog (`pom`) | Eigene veröffentlichte IAM-Artefakte | Nein |

Die Typartefakte stehen im `open-iam-bom` und werden in die Anwendung in derselben Version eingebunden
(SPEC-253 Nr. 7).

`blf-bom` verwaltet BLF-Artefakte, `open-iam-bom` IAM-Artefakte. Die Kompositionsrichtung ist
`Anwendung → open-iam-api → IAM-Domänenmodule → BLF-Ports/Engine → technische Driven Ports`; Lifecycle, Konfiguration,
Persistenzintegration und Sicherheitskontext erhält die Library über Ports, und die OIDC-, Keycloak- und weiteren
Adapter hängen an Ports, nicht umgekehrt. Die Komposition bildet die Anwendung (SPEC-101). Koordinaten führt SPEC-201,
die BLF/IAM-Versionierungspolitik SPEC-200; die Modulnamen sind in der Artefaktmatrix festgelegt, und ein Artefakt gilt
erst mit seinem Eintrag im Release-Manifest als veröffentlicht. Die Connector-Artefakte aller Zielfamilien
veröffentlicht jeder Release ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung), SPEC-150).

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
neuen Ports, Modulen und Architektur-Ausnahmen. Release: vollständige Contracts, die Konformitätsläufe der
Basiskomposition und jeder weiteren Komposition, `api-compatibility-check` sowie die Security-, SBOM- und
Supply-Chain-Gates. Ein fehlender Runner, eine fehlerhafte Toolkonfiguration, eine ungültige Ausnahme oder ein nicht
ausführbarer Pflicht-Test blockiert; es gibt keine grünen Platzhalter. Berichte sind JUnit XML und JSON mit Rule-ID,
Fixture-ID, Modul, Status, Ausnahme und Artefaktversion.

SRP, OCP und ISP sind fachliche Entwurfsprinzipien; Größen- und Komplexitätsgrenzen sind nur Indikatoren, und die
Entscheidung über fachliche Verantwortlichkeiten fällt im Review. Eine einzelne Klasse darf mehrere technische Methoden
besitzen, ohne SRP zu verletzen. Kotlin-spezifische API-Änderungen berücksichtigen neben JVM-Signaturen auch
Kotlin-Metadaten.

### SPEC-112 — Threat Model: Scope, Assets, Datenflüsse und Trust Boundaries

Methode ist STRIDE je Datenfluss und Trust Boundary. Die Einstufungen sind Architekturannahmen zum inhärenten Risiko,
keine gemessenen Risiken; die Wirkung einer Gegenmaßnahme weist der Negativtest nach (SPEC-039); Security Owner und
Freigabeverfahren führt SPEC-202. Geltungsbereich: die Basiskomposition (ein JVM-Prozess, lokale UnitOfWork/Outbox,
lokale Snapshots, keine Prozessisolation zwischen eingebundenen Modulen) und jede weitere Komposition (dieselbe Engine
in Services, zusätzlich Broker-, Service-Identitäts- und Snapshot-Abrufgrenzen). In den Spalten „Gilt für“ und „Scope“
steht `Basis` für die Basiskomposition, `Weitere` für eine weitere Komposition und `Beide` für beide. Kundenregeln sind
ausschließlich deklarativ, nicht ausführbarer Kundencode.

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
| A-11 Typmodule, Snapshots und Schemadatei | Integrität, Authentizität |
| A-12 Mandantensatz und Mandantenkontext | Integrität, Verfügbarkeit |
| A-13 Rollenkatalog, Zuweisungen und Entscheidungen der Governance samt Begründungen | Integrität, Vertraulichkeit |

| Boundary | Grenze | Gilt für |
|---|---|---|
| TB-01 | Anwender/Konfigurationsclient → Driving Adapter (API) | Beide |
| TB-02 | Anwendung/Driving Adapter → Framework Use Case | Beide |
| TB-03 | Rule Catalog → Runtime Snapshot | Beide |
| TB-04 | Object-Komponente → persistente Daten/Outbox | Beide |
| TB-05 | Provisioning Adapter → externe Zielsysteme | Beide |
| TB-06 | Service → Service/Broker | Weitere |
| TB-07 | Integrationscode der Anwendung → gemeinsame JVM | Basis |
| TB-10 | OIDC-Adapter → Aussteller der Identitäten (Discovery, JWKS) | Beide |
| TB-11 | Pseudonymisierung → Schlüsselverwaltung (Port `PseudonymKeyProvider`) und Tresor | Beide |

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
| DF-10 | Catalog → Worker eines Service | TB-03/TB-06 | Snapshot |
| DF-11 | Worker → Zielsystem | TB-05 | idempotente Aktion |
| DF-17 | OIDC-Adapter → Aussteller (Discovery-Dokument, JWKS) | TB-10 | Abruf der Issuer-Konfiguration und des Schlüsselmaterials (SPEC-091 Nr. 4) |
| DF-18 | Use Case und Provisioning-Komponente → Pseudonymisierung → Schlüsselverwaltung und Tresor | TB-11 | Klartext zur Pseudonymisierung bzw. nach Rückführung, Aufrufe von MAC, Siegelung und Öffnung, Tresoreinträge (SPEC-236, SPEC-239) |

`TB-07` (gemeinsame JVM) ist die gemeinsame Prozessgrenze zwischen Anwendung, Integrationscode und Framework; sie lässt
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
| THR-002 | T | Manipulierter Snapshot bei DF-03/10, manipulierte Allowlist der Freigeber-Schlüssel, Rollback auf ein älteres, gültig signiertes Paket; A-02/08 | Beide | Kritisch | Digest, autorisierte Freigabe über signiertes Tupel, immutable Snapshot, auditierte Allowlist mit Gültigkeit und Widerruf, Downgrade-Regel (SPEC-041, SPEC-185) | SEC-02, SEC-36 |
| THR-003 | R | Bestreiten privilegierter Änderung; Manipulation des Audit-Speichers; A-05 | Beide | Hoch | Anm. 1 | SEC-03, SEC-13 |
| THR-004 | I | Secrets in OTLP/Decision Trace; A-03 | Beide | Hoch | Redaction, Zugriffskontrolle, separater Audit | SEC-04 |
| THR-005 | D | Ressourcenerschöpfung durch komplexe Regeln, auch durch exponentiell wachsende Zwischenwerte; A-04 | Beide | Hoch | Deterministische Grenzen MaxSteps/Depth/InputBytes/ValueBytes, Laufzeitgrenze MaxDuration als Schutz der Anwendung, sicherer Abbruch | SEC-05 |
| THR-006 | E | Selbstfreigabe privilegierter Regel, auch durch Änderung der Allowlist; A-01/02/08 | Beide | Kritisch | SoD über signierte Principals, explizite Freigaberechte, auditierte Allowlist (SPEC-041, SPEC-185) | SEC-06, SEC-36 |
| THR-007 | T/E | Replay/Duplikat von Provisionierungs-Events (am Broker, wenn ein Messaging-Adapter gebunden ist; sonst lokaler Outbox-Auftrag nach Crash); A-04 | Beide | Hoch | Event-Authentizität, Objektversion, Idempotenz | SEC-07 |
| THR-008 | S | Gefälschte Service-Identität am Broker; A-06 | Weitere | Hoch | mTLS oder äquivalente Service-Authentisierung, ACLs | SEC-08 |
| THR-009 | T | Manipulierte Connector-Antwort; A-01 | Beide | Hoch | Eingabevalidierung, Schema-/Typprüfung, minimale Rechte | SEC-09 |
| THR-010 | E | Bösartiger Integrationscode der Anwendung innerhalb derselben JVM; A-01/03 | Basis | Kritisch | Vertrauenswürdige Adapter, Supply-Chain-Kontrollen; **keine JVM-Sandbox-Garantie** | SEC-10 |
| THR-011 | T | Objektänderung außerhalb der autoritativen UnitOfWork; A-01/05 | Beide | Hoch | DB-Rollen, alleiniger Writer, Audit/Outbox-Transaktion | SEC-11 |
| THR-012 | I | Unbefugtes Lesen oder Ändern der Daten eines anderen Mandanten in der gemeinsamen Datenhaltung der Installation, auch durch fehlenden, widersprüchlichen oder gefälschten Mandantenkontext bei DF-01/02 und DF-05; A-01 | Beide | Kritisch | Mandantenkontext an jedem Port, `tenantId` in jeder Abfrage und Mutation des Persistenzadapters, Primärschlüssel und Indizes je Mandant, Isolationsfälle der Port-Contract-Fixtures, Autorisierung im Mandanten (SPEC-300, SPEC-304) | SEC-12 |
| THR-024 | S/T/D | Manipulierte, umgeleitete oder überlastende Discovery-/JWKS-Antwort (abweichender `issuer`, `jwks_uri` auf fremden Server, Abruf-Flut durch unbekannte `kid`) bei DF-17; A-07 | Beide | Hoch | Issuer und Endpunkte fest konfiguriert, `issuer` und Server der `jwks_uri` geprüft, TLS, keine Weiterleitung auf andere Server, ratenbegrenzter Abruf (SPEC-091 Nr. 4) | SEC-19, SEC-30 |
| THR-025 | E | Aufheben einer Sicherheitssperre durch den Principal, der sie ausgelöst hat, oder durch einen Principal ohne die Rolle Security Officer, auch über die normale Reaktivierung oder den Wechsel nach `LEFT`, bei DF-01/02; A-01 | Beide | Hoch | Eigene Berechtigung `identity.lifecycle.release-hold` nur für Security Officer und Vertretung (SPEC-202 Nr. 8), Vier-Augen-Regel gegen `holdTriggeredBy`, dieselbe Regel für Aufheben, Reaktivieren und Wechsel nach `LEFT`, Audit auch der Ablehnung (SPEC-224 Nr. 4, SPEC-227). Restrisiko: Eine Person mit zwei Principals kann Auslöser und Aufhebenden stellen; das System erkennt die Person hinter zwei Principals nicht | SEC-20 |
| THR-026 | I | Offenlegung des Grundes der Deaktivierung (Beurlaubung, Elternzeit, Sicherheitssperre) gegenüber Zielsystemen oder in Logs, Telemetrie, Berichten und Fehlermeldungen bei DF-05, DF-07/DF-11; A-01/A-05 | Beide | Hoch | Der Connector-Vertrag trägt keinen Grund (SPEC-225 Nr. 5); der Grund steht nur im Datensatz und codiert im Audit, nicht in Auftrag, Outbox-Ereignis, Log, Trace, Metrik und Fehlerantwort; geschütztes Attribut beim Lesen (SPEC-227 Nr. 2). Restrisiko: Die Wirkung im Ziel erlaubt einen Rückschluss (bei `LEFT` sind die Zuordnungen im Ziel entzogen, bei Beurlaubung und Sperre bleiben sie, wo das Ziel das Deaktivieren kennt); der Grund selbst gelangt nicht ins Ziel | SEC-21 |
| THR-027 | T/D | Vorzeitiges oder unbeabsichtigtes Löschen verwalteter Konten durch falsche Fristberechnung, abweichende Uhr, doppelte oder parallele Ausführung der Zeitsteuerung, einen falsch gesetzten Grund oder einen Restore, der eine Reaktivierung zurücknimmt; A-01/A-04 | Beide | Hoch | Fälligkeit nur aus dem beim Übergang gespeicherten `deletionDueAt`, Löschen nur beim Grund `LEFT`, Compare-and-Set je Übergang, Aufschub nach einem Restore, Löschen nur mit Gegenstand und `allowDelete` und durch Lesen verifiziert (SPEC-225, SPEC-226). Restrisiko: Ein Principal mit `identity.lifecycle.deactivate` kann den Grund `LEFT` setzen und nach Ablauf der Frist die Löschung der Konten auslösen; eine Reaktivierung bis dahin macht es rückgängig, danach entstehen neue Konten | SEC-22 |
| THR-028 | I | Offenlegung des Klartexts pseudonymisierter Attribute durch Wörterbuch- oder Korrelationsangriff auf stabile Pseudonyme bei kleinem Wertebereich, durch Auswertung eines Datenbank-Abzugs samt Tresor oder durch Klartext in Log, Ereignis, Auftrag oder Export bei DF-05, DF-18; A-01/A-09/A-10 | Beide | Hoch | Schlüsselabhängiger MAC mit Attributkontext und Mandantenkennung, je Mandant eigener Schlüsselsatz (kein ungesalzener Hash, SPEC-237), Schlüssel außerhalb der Datenhaltung hinter dem Port `PseudonymKeyProvider`, Tresor gesiegelt und in eigenem Schema mit eigener Rolle, Klartext nur im Speicher (SPEC-235 Nr. 5). Restrisiko: Wer Datenhaltung und Schlüssel zugleich beherrscht, kann Kandidatenwerte bestätigen und rückführbare Werte öffnen; ein kleiner Wertebereich erlaubt dem Besitzer des Schlüssels das Durchprobieren | SEC-23 |
| THR-029 | E | Missbrauch der Rückführung: Selbstfreigabe, Rückführung ohne Berechtigung, Wiederverwendung oder Verlängerung einer Freigabe, Massenrückführung vieler Objekte, Rückführung eines Attributs außerhalb der Abbildung über einen Auftrag bei DF-01/02, DF-18; A-01/A-10 | Beide | Hoch | Getrennte Berechtigungen, Vier-Augen-Regel, Freigabe je Objekt, befristet und einmalig, Rückführung des Auftrags auf die Attribute der Abbildung begrenzt, Audit jeder Phase ohne Klartext, Metrik der Rückführungen (SPEC-239). Restrisiko: Eine Person mit zwei Principals kann Anforderung und Freigabe stellen; das System erkennt die Person hinter zwei Principals nicht | SEC-24 |
| THR-030 | D/I | Verlust, Kompromittierung oder Ausfall des Zusatzwissens: Ein verlorener oder vernichteter Schlüssel macht Pseudonyme dauerhaft unlesbar bzw. unbestätigbar, ein kompromittierter Schlüssel hebt den Schutz auf, ein Ausfall von Schlüsselverwaltung oder Tresor blockiert Mutationen bei DF-18; A-09/A-10 | Beide | Hoch | Fail-closed ohne Klartext-Fallback (SPEC-236 Nr. 5), Mehrschlüsselbetrieb mit `keyId`, Läufe für Wechsel und Migration, Schlüsselereignisse als Audit (SPEC-236 Nr. 4, SPEC-241). Restrisiko: Die Verwahrung und Sicherung der Schlüssel verantwortet der Betreiber der Installation (SPEC-202 Nr. 9); ohne gesicherten Schlüssel gehen die Werte verloren, und der Schlüssel eines stabilen Pseudonyms lässt sich ohne den Klartext nicht rotieren (SPEC-241 Nr. 3); ein widerrufener oder kompromittierter `MAC`-Schlüssel bleibt für Gleichheit und Eindeutigkeit lesbar, bis er vernichtet ist, und seine Formen bleiben bis dahin für den Angreifer bestätigbar (SPEC-236 Nr. 3 a)) | SEC-25 |
| THR-031 | T/E | Ein Typmodul mit eingeschleuster Logik oder mit einer Abhängigkeit auf ein Adaptermodul, und DDL, das das Framework in der Anwendung absetzt; A-11 | Beide | Hoch | Anm. 2 | SEC-26 |
| THR-032 | E/I | Missbrauch der Mandantenverwaltung: Berechtigung `tenant.manage` ohne Befugnis, Datenzugriff über das Verwaltungsrecht, Sperren oder Löschen eines fremden Mandanten, Sperren des eigenen Mandanten durch einen Principal mit `tenant.suspend-own` ohne Befugnis (Aussperren der Nutzer) oder mit dem Ziel, die Sperre selbst aufzuheben, vorzeitiges oder unbeabsichtigtes Löschen eines Mandanten bei DF-01/02; A-01/A-12 | Beide | Hoch | Verwaltungskontext ohne Mandant, `tenant.manage` ohne Datenzugriff (SPEC-301 Nr. 3), `tenant.suspend-own` nur im Mandantenkontext, nur für `SUSPEND` des eigenen Mandanten und ohne Aufhebung (SPEC-301 Nr. 3 d)), geschlossene Menge der Übergänge mit Löschfrist und Rücknahme, Audit je Übergang mit dem Principal in der Kette des Mandanten, Löschlauf nur ab `deletionDueAt` (SPEC-301 Nr. 5); Restrisiko: Ein Principal mit `tenant.suspend-own` kann den eigenen Mandanten bis zur Aufhebung durch den Betreiber der Installation sperren | SEC-31 |
| THR-033 | E | Selbstgenehmigung und Absprache mit sich selbst: Antragsteller oder Begünstigter genehmigt, eine Person mit zwei Principals gibt eine Rollenänderung frei, genehmigt Ausnahme und Anfrage oder rezertifiziert sich selbst, Katalogrolle namens `security-officer`, Entscheidung allein aus Verantwortung, Benennung oder Systemrolle, Erweiterung der eigenen Rolle bei DF-01/02; A-13 | Beide | Hoch | Vier-Augen-Regel über Principal und Identität, fail-closed ohne Identität, ausdrückliche Erlaubnis der Policy neben Verantwortung, Benennung und Systemrolle, keine Freigabe der eigenen Rolle, Systemrolle außerhalb des Katalogs (SPEC-310, SPEC-308, SPEC-311, SPEC-202 Nr. 12). Restrisiko: Die Zuordnung der Identität zum Principal verantwortet der Identity Provider und die Konfiguration des Adapters; zwei Personen, die zusammenwirken, verhindert die Regel nicht, ebenso wenig, dass ein Freigebender die geänderte Rolle erst nach der Freigabe erhält | SEC-32 |
| THR-034 | E/T | Umgehung der Zuweisungsschranke über Objekt- oder Relationsports, Regelpaket, Prozess, vorgetäuschte Herkunft oder gleichzeitige Zuweisungen bei DF-01/02, DF-05; A-13/A-01 | Beide | Hoch | Verwaltete Typen und Relationen, ein Schreibweg, Herkunft nur intern, Serialisierung je Identität (SPEC-253 Nr. 10 d), SPEC-309). Restrisiko: Eingebundener Integrationscode derselben JVM (THR-010) | SEC-33 |
| THR-035 | I | Offenlegung von Begründungen, Berechtigungsberichten oder Zugriffsanfragen über Audit, Logs, Fehlerantworten, Export, Mandantengrenze oder pseudonymisierte Werte bei DF-01/02, DF-05; A-13/A-01 | Beide | Hoch | Begründungen nur im Datensatz, Deny-by-default auch für Verantwortliche und Prüfende, Mandantenbindung, Pseudonyme ohne Rückführung (SPEC-310, SPEC-312, SPEC-313, SPEC-314). Restrisiko: Ein berechtigter Abrufer kann den Export weitergeben | SEC-34 |
| THR-036 | T/D | Befristete Rechte enden verspätet oder zu früh durch Ausfall, abweichende Uhr oder doppelte Ausführung der Zeitsteuerung, oder ein Restore nimmt Entzüge zurück; A-13 | Beide | Hoch | Fälligkeit als Bedingung mit gespeicherten Zeitpunkten, Compare-and-Set, Nachholen, Metrik `iam.access.due.age`, Stand ohne Lauf (SPEC-315). Restrisiko: Während eines Ausfalls bleiben Rechte im Ziel bis zum Nachholen bestehen; ein nach dem Stand der Sicherung ausgeführter Entzug geht beim Restore verloren | SEC-35 |
| THR-038 | E | Beeinflussung von Genehmigungen und Rechten über Organisationsdaten: eigene Vorgesetzte oder eigene Verantwortung setzen, Zyklen, Umgehung der Use Cases über Objekt- und Relationsports, fremde Mandanten; A-01/A-13 | Beide | Hoch | Verwaltete Typen und Relationen, Selbstausschluss, Ausschluss dessen, der die Vorgesetzte zuletzt gesetzt hat, Zyklenprüfung unter Mandantenzähler, Audit (SPEC-337, SPEC-338, SPEC-310 Nr. 4). Restrisiko: Absprache zweier Personen verhindert keine Regel | SEC-37 |
| THR-039 | E/D | Missbrauch datierter Übergänge: Wiedereintritt oder Eintritt ohne Berechtigung, Zurückhalten eines fälligen Austritts, falsche oder geänderte Zeitzone, doppelte Ausführung, Restore mit alten Daten; A-01/A-04 | Beide | Hoch | Berechtigung beim Setzen wie für den Übergang, fälliger Austritt nur Security Officer, Selbstausschluss, Compare-and-Set, eine auditierte Zeitzone der Installation (SPEC-339, SPEC-226). Aktivierende und löschende Übergänge nach einem Restore erst nach einer Frist. Restrisiko: Eine nach der Sicherung entfernte Angabe lebt auf, wenn die Entfernung nicht innerhalb der Frist wiederholt wird; die zeitgesteuerte Ausführung braucht keine Policy-Erlaubnis; Konten Ausgetretener bleiben während der Mandantensperre aktiv | SEC-38 |
| THR-040 | E | Rechte Ausgeschiedener oder verwaister Dienstidentitäten: Wiederaufleben nach Rückkehr, Handeln der früheren Verantwortlichen mit behaltenen Zugangsdaten; A-01/A-13 | Beide | Hoch | Ruheeinträge mit Bestätigung durch eine andere Person, Ende der Ausnahmen, Wegfall sperrt neue Zuweisungen und eskaliert (SPEC-338, SPEC-340). Restrisiko: Zugangsdaten einer Dienstidentität sind nicht Gegenstand; wer die Verantwortung abgibt, kann sie behalten und gilt für spätere Handlungen nicht mehr als dieselbe Person; die Dienstidentität wird nicht selbsttätig deaktiviert | SEC-39 |

Anm. 1: Getrennter Audit, Korrelation; Hash-Kette je Mandant mit Prüfpunkten, signiert mit einem Schlüssel des
Mandanten (mindestens täglich, je Lauf des Aufbewahrungsverfahrens und nach einem Restore, SPEC-123, SPEC-222).
Restrisiko: das Zeitfenster zwischen dem jüngsten Prüfpunkt und der Prüfung (Neuberechnung oder Abschneiden des
Kettenendes durch einen Angreifer mit Schreibzugriff auf den Speicher; das Intervall ist konfigurierbar bis höchstens 24
h, SPEC-193); das Löschen des jüngsten Prüfpunkts samt der Ereignisse danach, solange die Prüfung kein
`lastKnownSequence` aus der Telemetrie kennt; ein kompromittierter Signaturschlüssel eines Mandanten
(Fenster ab `compromisedFrom`, SPEC-222 Nr. 6; die Ketten der übrigen Mandanten bleiben unberührt); und ein Angreifer,
der Datenhaltung, Signaturschlüssel und Verifikation eines Mandanten zugleich beherrscht (SPEC-222 Nr. 7)

Anm. 2: Typmodul-Regel `ARCH-NEG-12` (SPEC-253 Nr. 1, SPEC-076); der Persistenzadapter führt nie DDL aus (SPEC-256).
Restrisiko: Die Schemadatei ist ein Hilfsartefakt; was die Anwendung daraus ausführt und mit welchen Rechten, legt das
Framework nicht fest und verantwortet der Betreiber. Gibt der Betreiber der Rolle, mit der die Anwendung verbunden ist,
DDL-Rechte, kann ein kompromittierter Prozess der Anwendung das Schema ändern; das ist ein Restrisiko in der
Verantwortung des Betreibers, das kein Test des Frameworks deckt; `SEC-26` (b) prüft nur, dass das
Framework selbst kein DDL absetzt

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

Die Werkzeuge des Migrationsschritts der Referenzanwendung sind Einträge der Werkzeugkette: der Generator per
Image-Digest, Runner und Treiber mit gepinntem SHA-256 und die Basis per Digest. Die Werte stehen in SPEC-282; die
Referenzanwendung liegt im Geltungsbereich dieser Prüfungen (SPEC-283 Nr. 1). Die Einträge sind nur gegen den
Austausch nach dem Pinnen geschützt; ein beim Erstbezug bereits kompromittiertes Artefakt oder Image sichert der Hash
nicht.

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
| SC-11 | Lizenzklassen (SPEC-196): je eine Komponente mit einer erlaubten Lizenz, mit AGPL, mit SSPL, mit GPL ohne Classpath-Ausnahme, mit GPL mit Classpath-Ausnahme und mit einer nicht genannten Lizenz; dazu eine Testinstanz unter GPL ohne Classpath-Ausnahme nach den Bedingungen von SPEC-196 und dieselbe Lizenz als Bibliothek in einem Image des Builds; ferner ein Betriebssystempaket unter GPL, das das Basis-Image mitbringt, und ein vom Build hinzugefügtes unter derselben Lizenz | Erlaubte Lizenz: PASS; AGPL, SSPL und GPL ohne Classpath-Ausnahme: FAIL, keine Publikation; GPL mit Classpath-Ausnahme und die nicht genannte Lizenz werden zur manuellen Klärung markiert (SPEC-070) und blockieren ohne dokumentierte `disposition`; Testinstanz: PASS mit Ausweis ihrer Lizenz im Lizenzbericht; als Bibliothek im Image: FAIL, keine Publikation; Paket des Basis-Images: PASS mit Ausweis; hinzugefügtes Paket: FAIL, keine Publikation |

### SPEC-117 — Keycloak-Integrations-E2E: Szenarien und Harness

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| KC-E2E-001 | Gültiges Access Token, erlaubte Operation der IAM-API | SecurityContext korrekt; genau eine autorisierte Mutation |
| KC-E2E-002 | Ungültige Signatur, Issuer/Audience, Ablauf, ID-Token; Token mit `RS256` und einem Schlüssel von 3072 Bit und, nach dem Passivschalten dieses Schlüssels durch die Harness, mit einem Schlüssel von 2048 Bit (SPEC-091 Nr. 1, Harness unten) | `TOKEN_REJECTED` (REST: 401, SPEC-129); keine Mutation/Provisionierung; `RS256` mit 3072 Bit akzeptiert (`SecurityContext` korrekt), `RS256` mit 2048 Bit `TOKEN_REJECTED` |
| KC-E2E-003 | Rolle und Gruppe einem verwalteten Benutzer zuweisen und entziehen | Keycloak-Istzustand stimmt mit genehmigtem Sollzustand überein; Audit vorhanden |
| KC-E2E-004 | Timeout nach Zielwirkung und Replay | Konvergenz ohne doppelte fachliche Wirkung; Command-ID nachweisbar |
| KC-E2E-005 | 403, 429, 5xx, Ausfall und Wiederanlauf | Keine stille Erfolgsmeldung; Retry/Quarantäne und Recovery korrekt |
| KC-E2E-006 | Falsches Realm-Mapping, Drift; Teilfall fremder Mandant | Fail-closed bzw. Reconciliation; keine Cross-Realm-Wirkung. Der Teilfall fremder Mandant entspricht E2E-010 und SEC-12 (SPEC-053) |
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

- a) Die Basiskomposition nutzt lokale JVM, Datenbank, Outbox und Worker ohne Kubernetes/Kafka/Temporal; jede weitere
  Komposition der Referenzanwendung nutzt Services, Datenbank und Broker, der Kubernetes-Deployment-Smoke ist getrennt
  ausweisbar.
- b) Beide Läufe verwenden dieselben fachlichen Testdaten und Assertions und vergleichen normalisierte Endzustände,
  Audit, Outbox und externe Wirkung.
- c) Polling arbeitet mit Deadline statt festen Sleeps; der Report ist JUnit XML plus strukturiertes JSON mit dem Lauf
  (`runtime`), `target` (`keycloak`), Commit, Artefakt-Digest, geprüfter Keycloak-Version, Digest des
  Keycloak-Images, der Rollenliste des Service-Accounts (`serviceAccountRoles`), den entfernten Rollen je Aufgabe
  (`requiredRolesPerTask`) und Evidence-Referenzen.
- d) Die Soll-Rollenliste des Service-Accounts gilt je gepinnter Keycloak-Version (SPEC-170) erst als belegt, wenn
  `KC-E2E-007` (a) bis (d) für sie bestanden ist.
- e) Ein fehlender Runner, übersprungene Pflichtfälle, fehlende Belege oder eine nicht verfügbare Testumgebung
  blockieren den Release (Targets: SPEC-098).
- f) Die Keycloak-E2E laufen in jedem Release in der Basiskomposition und in jeder weiteren Komposition; ein fehlender,
  nicht ausgeführter oder fehlgeschlagener Lauf blockiert (SPEC-121 Nr. 3 und Nr. 5;
  [LH-QA-24](lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e)).
- g) Die familienübergreifenden Pflichtfälle `PROV-E2E-001–005` (SPEC-155) gelten auch für den Keycloak-Connector; die
  Wirkung des Lebenszyklus der Identität auf ihn prüfen die Szenarien „je Ziel“ aus `LC-E2E-001` bis `LC-E2E-014`
  (SPEC-234).

### SPEC-118 — Library-First-Verifikation und IAM-Consumer-E2E

Die Library-First-Verifikation prüft: Architektur-Gate ohne BLF→IAM-Abhängigkeit und ohne technische Pflichtadapter in
IAM-Kernmodulen; E2E der Basiskomposition, in dem IAM-Funktionen in einer Anwendung ohne Netzwerk und ohne eigenen
IAM-Dienst genutzt werden; Parität jeder weiteren Komposition mit identischen fachlichen Orakeln; Release-Gates für
IAM-BOM, ABI, SBOM, Consumer-Smoke und Security. Das Framework-E2E (SPEC-083–090) wird um Library-First-IAM-E2E
erweitert: In eine externe Kotlin- und eine externe Java-Anwendung werden veröffentlichte IAM-JARs und das BOM
eingebunden; sie starten ohne eigenen IAM-Dienst und führen die Anwendungsfälle der Module Identity, Access, Governance
und Provisioning über In-Process-APIs aus (Umfang: SPEC-105). Die Assertions prüfen Persistenz, Audit, AuthZ, Fehler und
Wiederanlauf; ein Lauf gegen eine weitere Komposition nutzt dieselben Orakel. Ein fehlender Runner gilt als
`NOT_IMPLEMENTED`, niemals als bestanden.

### SPEC-119 — Resilienz-, Provisionierungszustands- und Ausführungsgrenzen

1. **Dauerhafte Fehler:** Asynchrone Aufträge werden mit begrenzten Wiederholungen und Backoff verarbeitet; danach gehen
   sie in `QUARANTINED` und werden nur durch eine autorisierte, auditierte Entscheidung wieder aufgenommen
   (Recalculation-Aufträge: SPEC-004 und SPEC-213; Provisionierungsaufträge: Nr. 3).
2. **Snapshot-Zugriff:** Schreibzugriffe verwenden den bei Start der Auswertung gepinnten Snapshot (SPEC-027,
   [LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik), Boundary); jede
   Komposition wertet den gepinnten Snapshot aus ihrem lokalen Bestand aus, und eine Komposition in einem JVM-Prozess
   lädt freigegebene Snapshots lokal. Ein Snapshot gelangt durch Abruf der freigegebenen Paketversion aus dem Katalog in
   den lokalen Bestand einer Komposition (Pull bei Aktivierung bzw. erstem Bedarf); die Integrität wird nach SPEC-041
   und SPEC-185 geprüft, die Aktivierung gilt je Replikat, und ein Replikat ohne gepinnten Snapshot bricht nach SPEC-027
   ab. Fehlt der Snapshot, bricht die Auswertung nach SPEC-027 ab.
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
   (SPEC-004) und Provisionierungsaufträgen (SPEC-119 Nr. 3), die Zustände und Übergänge eines Mandanten (SPEC-301), die
   Zustände der Rollenänderung (SPEC-308), der Zuweisung (SPEC-309), der Zugriffsanfrage und ihre Gründe des Scheiterns
   (SPEC-310), der Ausnahme (SPEC-311) und der Kampagne und ihrer Positionen (SPEC-312), die Zustände, Gründe und
   Übergänge der Identität (SPEC-224), die Identitätsarten (SPEC-338), die Angaben zum Genehmigenden (SPEC-308 Nr. 1
   c)), die Arten der Ruheeinträge (SPEC-340) sowie die Ursachencodes eines dauerhaften Connector-Fehlers (SPEC-139)
   sind geschlossene Mengen. Die Elemente der Step-Typen, Ausdrucksfunktionen, Regeloperatoren und Paketoperationen
   führt SPEC-186, die der übrigen Mengen die jeweils genannte Stelle; jede nicht ausdrücklich zugelassene Variante gilt
   als nicht erlaubt.
2. **Ergebnisstatus:** Ein Gate-Resultat trägt genau einen Wert aus `PASS`, `FAIL`, `ERROR`, `BLOCKED`, `SKIPPED`,
   `UNKNOWN`. `NOT_IMPLEMENTED` bezeichnet ein Gate ohne ausführbare Implementierung und zählt wie `ERROR`. Nur `PASS`
   ist grün; alles andere blockiert einen Pflichtcheck (SPEC-054, SPEC-088). Die Berichte aus SPEC-055, SPEC-074 und
   SPEC-089 verwenden diese Menge, soweit ein Wert für ihr Gate anwendbar ist.
3. **Basiskomposition und weitere Komposition:** Die Referenzanwendung bildet in jedem Release die Basiskomposition und
   die weitere Komposition ([Glossar](lastenheft.md#glossar-weitere-komposition)) mit Broker, Workflow-Engine und
   mehreren Services (SPEC-283 Nr. 2); das Framework liefert keine Komposition. Die Läufe gegen die Basiskomposition und
   gegen jede weitere Komposition, darunter die Parität
   ([LH-FA-11](lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen)), die E2E über beide Kompositionen, das
   Kubernetes-Deployment (SPEC-086) und die Leistungsmessung (SPEC-203), sind in jedem Release Pflichtchecks; ein
   fehlender, nicht ausgeführter oder fehlgeschlagener Lauf blockiert (SPEC-088, SPEC-089).
4. **Exit-Codes aller Gates:** `0` = bestanden (nur bei `PASS`), `1` = Befund (`FAIL`, `BLOCKED`, `SKIPPED`, `UNKNOWN`
   eines Pflichtchecks), `2` = Werkzeugfehler (`ERROR`, `NOT_IMPLEMENTED`, ungültiger Prüfaufbau, fehlender Runner oder
   Nachweis). Andere Exit-Codes sind Gate-Fehler. Einzelne Gates schärfen nur den Auslöser, nicht die Bedeutung der
   Codes.
5. **Provisionierungsziele:** Einheit der Lieferung ist das Ziel; „Familie“ ist nur ein Gliederungsbegriff dieser
   Spezifikation. Jeder Release liefert jedes Ziel
   ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)).
   - a) Zielkennungen sind `keycloak`, `scim`, `ldap`, `active-directory`, `aws-iam`, `aws-identity-center`,
     `kubernetes`, `vault`, `azure`, `google` und `jdbc:postgresql`; die Menge ist geschlossen (Nr. 1).
   - b) Für jedes Ziel besteht eine reproduzierbare Testumgebung nach SPEC-155 Nr. 3 (SPEC-170, SPEC-205, SPEC-221,
     SPEC-321); die Emulation von Google und die Testinstanz von Active Directory weist der Bericht eigens aus
     (SPEC-155 Nr. 4).
   - c) Das Release-Gate gleicht Release-Manifest und BOM mit den Zielkennungen ab (SPEC-067 c) und d)).
   - d) Für jedes Ziel sind seine Integrations-E2E (SPEC-117, SPEC-151 bis SPEC-154, SPEC-322) für die
     Basiskomposition und für
     jede weitere Komposition der Referenzanwendung Pflichtchecks; ein fehlendes, doppeltes, nicht zugeordnetes, nicht
     ausgeführtes oder fehlgeschlagenes Resultat blockiert (SPEC-089;
     [LH-QA-24](lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) für Keycloak,
     [LH-QA-27](lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e) bis
     [LH-QA-30](lastenheft.md#lh-qa-30--reproduzierbare-datenbank-integrations-e2e) und
     [LH-QA-36](lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e) für die weiteren Ziele). Das
     gilt
     für den Keycloak-Connector ebenso wie für die Ziele aus SPEC-142 bis SPEC-149.
6. **Lieferumfang je Release:** Jeder Release liefert alles, was diese Spezifikation festlegt: die Artefakte (SPEC-059,
   SPEC-110), die Provisionierungsziele (Nr. 5) und beide Kompositionen der Referenzanwendung (Nr. 3). Nennt diese
   Spezifikation einen Baustein „optional“, so meint das allein die Einbindung durch eine Anwendung, nie die Lieferung.
   Jeder Adapter, jeder Connector und das Testkit hat in jedem Release seine Testumgebung und seine E2E (SPEC-307);
   ein fehlender, nicht ausgeführter oder fehlgeschlagener Lauf blockiert.

### SPEC-122 — Logische Komponenten

Die Komponenten Metadata (Typregistratur und Snapshot-Ableitung), Object, Calculation, Process, Provisioning und Policy
sind **logische** Komponenten; Provisioning gehört zum IAM-Modul `open-iam-provisioning` (SPEC-110), die übrigen zum
BLF; der Lebenszyklus der Identität gehört zum IAM-Modul `open-iam-identity` (SPEC-224), Rollenkatalog und
Zuweisungen zu `open-iam-access` und die Verfahren der Governance zu `open-iam-governance` (SPEC-100); die
Pseudonymisierung (SPEC-235) ist eine Fähigkeit des BLF, die die Object-Komponente in der Transaktion der Mutation
aufruft.

- a) Sie laufen im selben Prozess; die Aufteilung auf Services ist Sache des Betriebs, mit der Grenze, dass alle Dienste
  einer Installation dieselbe transaktionale Datenbank für Objekt-, Auftrags-, Outbox- und Audit-Speicher nutzen: Eine
  Aufteilung löst den Audit-Append nie aus der Transaktion der Mutation, des Auftrags oder der Entscheidung, die ihn
  erzeugt (SPEC-123, SPEC-222 Nr. 1, SPEC-298 Nr. 2).
- b) Fachliche Autorisierung ist Aufgabe der Policy-Ports (SPEC-092).
- c) Jeder Release liefert alle Provisionierungsziele ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), SPEC-121 Nr. 5); Zielsysteme sind
  Connector-spezifisch; der gemeinsame Vertrag und die Zielfamilien stehen in SPEC-137.

## 13. Provisionierungsziele: Connector-Vertrag und Zielfamilien

Technische Ausführung von [LH-FA-28](lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel) (SCIM),
[LH-FA-29](lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) (LDAP),
[LH-FA-44](lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel) (Active Directory),
[LH-FA-30](lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele) (Cloud- und
Infrastruktur-Ziele) und
[LH-FA-31](lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel) (JDBC) auf dem Port aus
SPEC-093 und der Zustandsmaschine aus SPEC-119 Nr. 3; Keycloak
([LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel)) bleibt in §10 festgelegt. Jeder
Release liefert die Connectoren aller Zielfamilien ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung), SPEC-121
Nr. 5); ihre Einbindung ist optional, und kein Ziel ist Voraussetzung für die Nutzung des Frameworks
([LH-RB-08](lastenheft.md#lh-rb-08--scim-20-standard) bis
[LH-RB-11](lastenheft.md#lh-rb-11--jdbc-als-zugriffsschnittstelle-der-datenbank-ziele)). Zielprodukte,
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
   Betreiberanleitung nennt sie je Ziel.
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
| Active Directory | Benutzer: anlegen (deaktiviert, ohne Passwort), ändern, löschen; Mitgliedschaft in vorhandenen Gruppen: zuordnen, entziehen (SPEC-319) | über `ACCOUNTDISABLE`; das erste Aktivieren eines angelegten Kontos ist nicht Gegenstand (SPEC-319 Nr. 6) |
| JDBC `APPLICATION_TABLES` | Zeilen der abgebildeten Tabellen: einfügen, ändern, löschen; Rollenzuordnungszeilen: einfügen, löschen (SPEC-148) | über die in der Abbildung benannte Statusspalte (`statusColumn`), wo die Abbildung eine benennt |
| JDBC `ACCOUNTS_AND_ROLES` (nur PostgreSQL) | Datenbankkonten: anlegen, ändern, löschen; Rollenmitgliedschaften: zuordnen, entziehen (SPEC-148) | Sperren und Freigeben der Anmeldung (`NOLOGIN`, `LOGIN`) |
| Cloud- und Infrastruktur-Ziele | Zuordnung: zuordnen, entziehen; Identitäten (Benutzer, Gruppen, Entities) anlegen und ändern, nur wo das Ziel sie zum Gegenstand hat (AWS IAM, AWS IAM Identity Center, Google, Vault; SPEC-146) | nicht Gegenstand; das Verlassen ist der Entzug der Zuordnungen, und Löschen von Identitäten ist nicht Gegenstand |

### SPEC-138 — Externe Kennung, Abgleichsmerkmal, Vorab-Abgleich und Verifikation
1. **Externe Kennung:** Der Auftrag speichert je Zielobjekt die Kennung, über die das Ziel es adressiert, ohne Secrets:
   bei SCIM die `id` der Ressource, bei LDAP den Distinguished Name, bei Active Directory die `objectGUID`, bei
   Keycloak die `id` des Benutzers, bei Cloud- und Infrastruktur-Zielen die vom Ziel vergebene Kennung der Zuordnung
   bzw. des Zielobjekts, bei JDBC die Schlüsselwerte des Zielobjekts.
2. **Abgleichsmerkmal:** Das Abgleichsmerkmal ist das in der Abbildung benannte, stabile Attribut, über das der
   Connector ein vorhandenes Zielobjekt wiedererkennt. Stabil heißt: Es ändert sich nicht durch Umbenennen oder
   Verschieben; bei LDAP ist deshalb nicht der Distinguished Name das Abgleichsmerkmal. Die Wahl des Attributs je Ziel
   ist Teil der Abbildung (Keycloak: SPEC-220 Nr. 3; SCIM: SPEC-142 Nr. 3; LDAP: SPEC-144 Nr. 3; Active Directory:
   SPEC-319 Nr. 3; JDBC: SPEC-148 Nr. 1).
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
Jede Antwort des Ziels fällt in genau eine Klasse; die Familien (SPEC-143, SPEC-145, SPEC-147, SPEC-149, SPEC-320)
und Keycloak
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
nicht in der Abbildung benannt, nicht rückführbar oder von der Policy verweigert, SPEC-239 Nr. 2), oder die Abbildung
eines Auftrags mit Sollzustand `ACTIVE` braucht ein unbestimmtes berechnetes Attribut (SPEC-340 Nr. 7 d)); trifft ein
Verstoß auch die Zuordnung eines Privilegs, gilt `PRIVILEGE_EXCEEDED`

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
     ([LH-FA-29](lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel)) und JDBC
     ([LH-FA-31](lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel)) gilt die
     Absicherung des jeweiligen Protokolls; für Active Directory
     ([LH-RB-16](lastenheft.md#lh-rb-16--active-directory-zugriff)) die von LDAP.
   - b) Ist die Absicherung nicht herstellbar oder nicht erzwingbar, gibt es keinen Rückfall auf eine unverschlüsselte
     Verbindung: `CONNECTOR_PERMANENT_FAILURE` mit `TRANSPORT_NOT_SECURED`. Die Zertifikatsprüfung (Zertifikatskette und
     Servernamen) ist Teil der Absicherung und nicht abschaltbar; die Rückrufprüfung ist eine einstellbare Abweichung
     (SPEC-293, SPEC-267 Nr. 11).
   - c) Das Verfahren je Familie: HTTP-basierte Familien (Keycloak, SCIM, Cloud- und Infrastruktur-Ziele) verwenden TLS
     mit mindestens `TRANSPORT_TLS_MIN_VERSION` (SPEC-184), bevorzugt TLS 1.3; LDAP und Active Directory verwenden
     LDAPS oder StartTLS (SPEC-144 Nr. 7, SPEC-319 Nr. 11); JDBC verwendet die TLS-Absicherung des Treibers mit
     Zertifikatsprüfung (SPEC-148 Nr. 6).
   - d) Unterstützt das Ziel gegenseitige Authentisierung (mTLS), wird sie verwendet; das Client-Zertifikat bezieht das
     Framework über den Port `SecretProvider` (Nr. 1).
4. **Authentisierung am Ziel:** Das Verfahren je Familie: Keycloak verwendet Client Credentials des Service-Accounts
   (SPEC-095); SCIM ein Bearer-Token oder OAuth2 Client Credentials (SPEC-142 Nr. 5); LDAP und Active Directory einen
   Bind mit Servicekonto über LDAPS oder StartTLS (SPEC-144 Nr. 7, SPEC-319 Nr. 11); Cloud- und Infrastruktur-Ziele
   Workload-Identität bzw. OIDC-Föderation, nie einen langlebigen statischen Schlüssel (SPEC-146 Nr. 7); JDBC eine
   technische Datenbankrolle mit Zugangsdaten aus der Secret-Verwaltung (SPEC-148 Nr. 8). Die Erneuerung abgelaufener
   Zugangsdaten wird höchstens einmal je Auftragsversuch versucht.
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
   Nr. 2 und Nr. 3); Produkt, Version und Digest stehen im Bericht (`targetVersion`, `targetImageDigest`). Ein
   weiteres SCIM-Produkt als Zielsystem ist nur zugesagt, soweit eigene E2E-Läufe mit eigenem Digest es nachweisen.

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
   Servicekonto mit minimalen Rechten. Referenz-Testinstanz ist OpenLDAP als Container mit Digest (SPEC-155 Nr. 3).
   Active Directory ist ein eigenes Ziel mit eigenem Connector (SPEC-319,
   [LH-FA-44](lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel)); ein anderes Verzeichnis ist kein
   zugesagtes Ziel ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung),
   [LH-RB-09](lastenheft.md#lh-rb-09--ldap-v3-standard)).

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

### SPEC-319 — Active Directory: Gegenstand, Operationen, Abgleich und Aktivierung
Technische Ausführung von [LH-FA-44](lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel) und
[LH-RB-16](lastenheft.md#lh-rb-16--active-directory-zugriff). Der Connector ist das Artefakt
`open-iam-connector-active-directory` (Zielkennung `active-directory`, SPEC-121 Nr. 5), getrennt vom LDAP-Connector
(SPEC-144); er folgt dem gemeinsamen Vertrag (SPEC-137) über LDAP v3 (RFC 4511).
1. **Gegenstand:** Benutzer (`objectClass` `user`): anlegen, Stammdaten ändern, deaktivieren, reaktivieren, löschen
   (nur Sollzustand `DELETED` und `allowDelete`, SPEC-137 Nr. 10); Mitgliedschaft verwalteter Benutzer in vorhandenen
   Gruppen: zuordnen und entziehen (`Modify` des Attributs `member` der Gruppe). Gruppen werden nicht angelegt, nicht
   gelöscht und außer `member` nicht geändert. Jede andere Operation ruft der Connector nie auf.
2. **Geltungsbereich und Positivliste:** Geltungsbereich ist ein Teilbaum einer Domäne (Such-Basis der Abbildung);
   Benutzer und Gruppen der Abbildung liegen darunter, sonst `SCOPE_VIOLATION`. Zuordnen darf er nur Gruppen der
   Positivliste (`PRIVILEGE_EXCEEDED`, SPEC-137 Nr. 8); die Primärgruppe wird nicht verwaltet.
3. **Kennung und Abgleichsmerkmal:** Externe Kennung ist `objectGUID` (kanonische UUID-Textform), nicht der
   Distinguished Name. Für Vorab-Abgleich und Erstübernahme benennt die Abbildung das Abgleichsmerkmal
   (`correlationAttribute`, etwa `employeeID`). Ist eine `objectGUID` gespeichert, löst der Connector über sie auf
   (Filter nach RFC 4515 maskiert) und schreibt den gefundenen DN in den Auftrag, ohne ein zweites Objekt anzulegen.
4. **Anlegen:** `Add` mit `objectClass` `user`, `sAMAccountName` aus der Abbildung und `userAccountControl` 514
   (`NORMAL_ACCOUNT` und `ACCOUNTDISABLE`); weder `unicodePwd` noch `userPassword` und nie die Marke `PASSWD_NOTREQD`.
   Der Connector sendet nie ein Passwort-Attribut. Eine Abbildung, die ein Passwort-Attribut oder `userAccountControl`
   nennt, ist `CONNECTOR_CONFIGURATION_INVALID`.
5. **Deaktivieren und Reaktivieren:** Der Connector liest `userAccountControl` und ändert nur das Bit
   `ACCOUNTDISABLE`; die übrigen Bits bleiben.
6. **Erstes Aktivieren:** Mit der Anlage gilt für das Konto `activationPending`. Die Provisioning-Komponente hält es
   ab der gemeldeten Anlage je Paar `(identityId, targetId)` fest, auch wenn der Auftrag noch nicht `VERIFIED` ist,
   führt es am `account` (SPEC-253 Nr. 10 b)) und übergibt es jedem folgenden Auftrag des Paars. Solange es gilt,
   verlangt der Sollzustand weder aktiv noch deaktiviert: Der Connector aktiviert nicht, und weder Verifikation noch
   Drift-Abgleich vergleichen `ACCOUNTDISABLE`; `account.state` führt den gelesenen Stand. Ein vom Betrieb des
   Verzeichnisses aktiviertes Konto bleibt damit aktiv, und sein Passwort bleibt unberührt.
   - a) `activationPending` endet erst, wenn das System selbst den Sollzustand `DISABLED` umgesetzt und durch Lesen
     verifiziert hat, auch bei einem nie aktivierten Konto.
   - b) Danach gilt der Sollzustand ganz: Verlangt er `ACTIVE`, reaktiviert der Connector. Lehnt das Verzeichnis das
     ab, etwa weil kein Passwort gesetzt ist, endet der Auftrag dauerhaft mit `OPERATION_REJECTED`; nie in
     stillschweigendem Erfolg, das Konto bleibt deaktiviert, und es entsteht kein zweites.
   - c) Bei der Erstübernahme (SPEC-138 Nr. 8) ist `activationPending` nicht gesetzt; ein nach dem Löschen neu
     angelegtes Konto (SPEC-225 Nr. 6) beginnt wie jedes angelegte.
7. **Lebenszyklus:** `LEFT` deaktiviert und entzieht die verwalteten Mitgliedschaften, `TEMPORARY_ABSENCE` und
   `SECURITY_HOLD` deaktivieren und erhalten sie (SPEC-225); gelöscht wird nur nach der Löschfrist und mit
   `allowDelete`.
8. **Paginierung und Bereiche:** Suchen mit dem Paged-Results-Control (RFC 2696); mehrwertige Attribute wie `member`
   werden mit der Bereichsabfrage (`member;range=0-*` und folgende) bis zum letzten Bereich gelesen. Ein Teilergebnis
   gilt als gescheitertes Lesen (SPEC-140); ohne seitenweises Lesen `OPERATION_UNSUPPORTED`.
9. **Wiederholung:** Das Hinzufügen eines vorhandenen und das Entfernen eines fehlenden Mitglieds werden nach dem Fehler
   des Verzeichnisses durch Lesen entschieden (SPEC-320).
10. **Verweise und Maskierung:** Referrals nur zu Servern der Positivliste der Zielkonfiguration, wie SPEC-144 Nr. 6;
    Filterwerte nach RFC 4515, Distinguished Names nach RFC 4514.
11. **Transport und Authentisierung:** LDAPS oder StartTLS nach dem TLS-Profil (SPEC-267, SPEC-184); ein einfacher Bind
    eines Servicekontos (Zugangsdaten über `SecretProvider`) erst nach etablierter Absicherung. Ohne Absicherung keine
    Verbindung und keine Zugangsdaten: `TRANSPORT_NOT_SECURED`. Kerberos und NTLM nutzt der Connector nicht.
12. **Nicht Gegenstand:** Passwörter, Gruppen anlegen oder löschen, das erste Aktivieren, Überwachung und Härtung des
    Verzeichnisses, Domänen, Vertrauensstellungen, Richtlinien und Entra ID
    ([LH-FA-30](lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele)).

### SPEC-320 — Active Directory: Fehlerklassen
| Ergebnis des Verzeichnisses | Klasse (SPEC-139) | Verhalten |
|---|---|---|
| `busy`, `unavailable`, `timeLimitExceeded` | Temporär, ohne Zielwirkung | `RETRYABLE` |
| Timeout oder Verbindungsabbruch während `Add`, `Modify`, `Delete`, `ModifyDN` | Temporär, Ausgang unbekannt | `RECONCILING` |
| Timeout oder Verbindungsabbruch während Bind oder Search | Temporär, ohne Zielwirkung | `RETRYABLE` |
| `entryAlreadyExists` bei `Add` eines Benutzers | Zustand bereits erreicht, soweit der Eintrag über das Abgleichsmerkmal gefunden wird | Lesen; sonst Quarantäne mit `MATCH_AMBIGUOUS` |
| `entryAlreadyExists`, `attributeOrValueExists`, `noSuchAttribute` oder `unwillingToPerform` bei `Modify` von `member` | Zustand lesen | Entspricht die Mitgliedschaft dem Sollzustand, `VERIFIED`, sonst `OPERATION_REJECTED` |
| `unwillingToPerform`, `constraintViolation` bei `userAccountControl` (etwa Kennwortrichtlinie beim Reaktivieren) | Dauerhaft | `OPERATION_REJECTED` |
| `noSuchObject` bei `Add` (Eltern-Eintrag fehlt) oder Gruppe nicht vorhanden | Dauerhaft | `TARGET_DEFINITION_MISSING` |
| `noSuchObject` bei `Modify`, `Delete`, `ModifyDN` eines Benutzers | Zustand lesen | Auflösung über `objectGUID` (SPEC-319 Nr. 3) |
| `invalidCredentials`, `inappropriateAuthentication`, `authMethodNotSupported` | Dauerhaft | `CREDENTIALS_INVALID` |
| `insufficientAccessRights` | Dauerhaft | `INSUFFICIENT_RIGHTS` |
| `strongerAuthRequired`, `confidentialityRequired` | Dauerhaft | `TRANSPORT_NOT_SECURED` |
| `sizeLimitExceeded` bei einer Suche, `unavailableCriticalExtension` | Dauerhaft | `OPERATION_UNSUPPORTED` |
| Referral auf einen nicht zugelassenen Server | Dauerhaft | `SCOPE_VIOLATION` |
| übrige Ergebniscodes | Dauerhaft | `OPERATION_REJECTED` |

Ein `success` allein ist kein Erfolgsnachweis (SPEC-138 Nr. 4).

### SPEC-146 — Cloud- und Infrastruktur-Ziele: Gegenstand, Rechte und Abgleich
Gilt je Ziel nach
[LH-FA-30](lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele) über die
öffentlich dokumentierten APIs des Ziels
([LH-RB-10](lastenheft.md#lh-rb-10--öffentliche-ziel-apis-der-cloud--und-infrastruktur-ziele)). Jeder Release liefert
alle diese Ziele (SPEC-121 Nr. 5). Authentisierung und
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
PostgreSQL (genau eine Hauptversion nach SPEC-187 Nr. 3). Die Zieldatenbank gehört einem beliebigen Fachsystem, nicht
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
`open-iam-connector-ldap`, `open-iam-connector-active-directory`, `open-iam-connector-jdbc` und je Cloud- und
Infrastruktur-Ziel ein Artefakt
(`open-iam-connector-aws-iam`, `open-iam-connector-aws-identity-center`, `open-iam-connector-kubernetes`,
`open-iam-connector-vault`, `open-iam-connector-azure`, `open-iam-connector-google`), neben
`open-iam-connector-keycloak`. Jeder Release veröffentlicht alle
([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung), SPEC-059). Regeln:
1. Ein Connector-Artefakt ist ein Adapter mit optionaler Einbindung und nie Pflichtabhängigkeit eines IAM-Moduls oder
   des Kerns; es hängt nur auf den Port `ProvisioningTarget` (SPEC-093) und veröffentlichte Ports.
2. Client-Bibliotheken der Ziele (SCIM-, LDAP-, Cloud-SDK-Bibliotheken, JDBC-Treiber) sind Abhängigkeiten allein des
   jeweiligen Connector-Artefakts bzw. der Anwendung; weder BLF-Kern noch IAM-Domänenmodul noch `blf-bom` führen sie
   (SPEC-061, SPEC-076); `ARCH-NEG-10` (SPEC-082) weist den Verstoß nach.
3. `blf-persistence-postgresql` (SPEC-107) ist der Persistenzadapter des Frameworks und kein Provisionierungsziel; der
   JDBC-Connector ist ein davon getrennter Adapter.
4. Jedes Connector-Artefakt trägt SBOM und Provenance wie jedes veröffentlichte JAR (SPEC-106); die
   Aufnahme in `open-iam-bom` folgt SPEC-103.

### SPEC-212 — Rechtebegrenzung im Ziel (Pflichtkonfiguration des Betreibers)
Die Positivliste der Software (SPEC-137 Nr. 8) ersetzt nicht die Begrenzung im Ziel: Eine technische Identität, die im
Ziel mehr Rechte trägt, als die Abbildung braucht, wird von einem kompromittierten oder fehlerhaften Connector genutzt.
Deshalb ist die folgende Konfiguration je Ziel Pflicht des Betreibers, und das System ändert sie nicht.
Die Betreiberanleitung der Release-Dokumentation ist je Ziel ein Pflichtbestandteil und trägt den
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
| Active Directory | Delegierte Rechte des Servicekontos nur auf die Such-Basis (Benutzer anlegen, ändern, löschen, `userAccountControl`) und auf das Attribut `member` der Gruppen der Positivliste; keine Mitgliedschaft in Administratoren- oder Operatorengruppen, kein Recht zum Zurücksetzen von Passwörtern und kein Recht auf Gruppen- oder Richtliniendefinitionen |
| JDBC | Datenbankrolle nur mit den Rechten auf die abgebildeten Tabellen und Spalten (`APPLICATION_TABLES`) bzw. mit Rechten zur Verwaltung nur der Konten und Rollen der Positivliste (`ACCOUNTS_AND_ROLES`), ohne Superuser-Recht und ohne Recht zur Schemaänderung |

Die Rolle für die Benutzerverwaltung bei Keycloak kann nach Annahme zum Prüfen auch das Zurücksetzen von Credentials der
Benutzer umfassen; das System ruft solche Operationen nie auf (SPEC-220 Nr. 2), die Begrenzung im Ziel schließt sie aber
nicht aus (Restrisiko in THR-020).

**Nachweis am Ziel:** Für Keycloak, Kubernetes, OpenLDAP, Active Directory (an der Testinstanz nach SPEC-321),
PostgreSQL und SCIM gibt es je einen Pflichtfall, der in einer
mit dieser Konfiguration aufgebauten Testinstanz mit den Zugangsdaten der technischen Identität unmittelbar am Ziel eine
Operation außerhalb des Gegenstands versucht: `KC-E2E-007` (d) (Keycloak), `CLOUD-E2E-014` (Kubernetes), `LDAP-E2E-010`
(OpenLDAP), `AD-E2E-013` (Active Directory), `JDBC-E2E-013` (PostgreSQL) und `SCIM-E2E-009` (SCIM, soweit das Ziel
Berechtigungen kennt, sonst als `notApplicable` mit Begründung, SPEC-155 Nr. 7). Das Ziel muss den Versuch verweigern;
gelingt er, etwa weil die Identität Überschussrechte trägt, schlägt der Nachweis fehl (`FAIL`). Jeder dieser Fälle
trägt eine Gegenprobe: Eine Identität mit Überschussrechten lässt ihn fehlschlagen. `SEC-15` und `CLOUD-E2E-006`
belegen die Grenze der Software (die Positivliste vor dem Aufruf) und nicht die Konfiguration im Ziel. Emulationen
belegen die Begrenzung im Ziel nicht (SPEC-205); das Restrisiko steht in THR-020.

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
   in der Harness-Konfiguration gepinnt (SPEC-155 Nr. 3). Die Version folgt der Regel in SPEC-187 Nr. 3 (die jüngste,
   für die der Hersteller Sicherheitskorrekturen bereitstellt; Quelle im Bericht); Version und Digest ändern sich nur
   durch eine reviewte Änderung der Harness-Konfiguration und brauchen eigene E2E-Läufe. Gepinnt ist Version 0.8.7
   mit dem Digest der Manifest-Liste `sha256:0eed0df4a38eb7b609eff9b441a8b0fefd7118bf8b3a5c83f8cd15cef6d2d39f`;
   Quelle der Sicherheitskorrekturen sind die Releases des Projekts mit ihren Abhängigkeits-Updates (es veröffentlicht
   weder Security Advisories noch eine Support-Politik, „jüngste mit Sicherheitskorrekturen“ ist deshalb das jüngste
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
   als bestanden. Ein Bericht des SCIM-Connectors ohne `conformance` blockiert (SPEC-155 Nr. 1).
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

### SPEC-321 — Active Directory: Testinstanz der Integrations-E2E
Technische Ausführung der Testinstanz nach
[LH-QA-36](lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e).
1. **Testinstanz:** Samba 4 als Active-Directory-Domänencontroller (Samba 4 AD DC, GPL-3.0) als Container,
   Image-Referenz per Digest in der Harness-Konfiguration gepinnt (SPEC-155 Nr. 3); Produktversion nach der Regel in
   SPEC-187 Nr. 3, Version und Digest ändern sich nur durch eine reviewte Änderung mit eigenen Läufen. Sie ist
   Testmittel und kein ausgelieferter Bestandteil. Ein anderes Produkt braucht eigene Läufe und die Eigenschaften der
   Nr. 2 und Nr. 3.
2. **Eigenschaften:** LDAPS und StartTLS mit einem Zertifikat der Test-PKI (SPEC-052 Nr. 1); einen Bind mit Passwort
   ohne Transportabsicherung weist sie ab; sie lehnt das Aktivieren eines Kontos ohne Passwort ab (Kennwortrichtlinie
   der Domäne). Eine Instanz, die eine dieser Eigenschaften nicht zeigt, ist als Testinstanz nicht geeignet; ein
   Prüflauf vor den Szenarien belegt sie, und ein Mangel ist `ERROR` (Exit 2).
3. **Fixtures:** je Lauf eine frisch bereitgestellte Domäne mit einer Organisationseinheit als Such-Basis, Gruppen der
   Positivliste, einer privilegierten Gruppe außerhalb davon, Benutzern mit Abgleichsmerkmal und einem Servicekonto mit
   den delegierten Rechten nach SPEC-212; Passwörter setzt nur die Fixture in der Rolle des Betriebs. Keine
   produktiven Daten oder Zugangsdaten.
4. **Aussagekraft:** Der Bericht führt `testEnvironment = COMPATIBLE_INSTANCE` und `compatibilityNotice`: Der Nachweis
   gilt für diese Testinstanz und belegt nicht das Verhalten eines Microsoft Active Directory. Der Release-Nachweis
   weist das aus; ein Bericht ohne diese Angaben blockiert.
5. **Fehlerinjektion:** Der Fault-Proxy (SPEC-155 Nr. 7) sitzt auf TCP-Ebene vor der Testinstanz.

### SPEC-322 — Active-Directory-Integrations-E2E: Szenarien
Gegen die Testinstanz nach SPEC-321
([LH-QA-36](lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e),
[LH-RB-16](lastenheft.md#lh-rb-16--active-directory-zugriff)); Secret-Prüfung wie SPEC-151, und das Journal der
Anfragen an das Verzeichnis enthält in keinem Szenario ein Passwort-Attribut. Die Gates sind `make ad-e2e-embedded` und
`make ad-e2e-distributed` (SPEC-155); die familienübergreifenden Fälle `PROV-E2E-001` bis `PROV-E2E-011` (Drift,
Fremdbestand, Entzug, Quarantäne und manuelle Entscheidung) gelten auch hier, die Wirkung des Lebenszyklus prüft
`LC-E2E` (SPEC-234).

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| AD-E2E-001 | Autorisierte Änderung an Benutzer und Gruppenmitgliedschaft | Zielzustand durch Lesen verifiziert; Auftrag `VERIFIED` mit `objectGUID`; Audit vorhanden |
| AD-E2E-002 | Anlegen eines Benutzers | `userAccountControl` mit `ACCOUNTDISABLE`, kein Passwort gesetzt, kein `PASSWD_NOTREQD`, Auftrag `VERIFIED`, `activationPending` |
| AD-E2E-003 | Die Fixture setzt ein Passwort und aktiviert; Abgleich; danach Änderung eines Attributs | Keine Drift, kein Deaktivieren, Benutzer aktiv, Passwort unverändert (Bind der Fixture gelingt) |
| AD-E2E-004 | Wiederholung nach Timeout mit Zielwirkung; vorhandener Benutzer; vorhandenes Mitglied; fehlendes Mitglied entfernen | Genau ein Benutzer, keine doppelte Wirkung, `VERIFIED` |
| AD-E2E-005 | Suchergebnis über mehrere Seiten; Gruppe mit mehr Mitgliedern als ein Bereich | Gesamter Bestand berücksichtigt; bei Fehler einer Seite oder eines Bereichs kein `VERIFIED` |
| AD-E2E-006 | Benutzer umbenannt und verschoben; Referral auf einen nicht zugelassenen Server | Auflösung über `objectGUID`, DN aktualisiert, kein zweites Objekt; `SCOPE_VIOLATION` ohne Zugangsdaten an den Server |
| AD-E2E-007 | Aktiver Benutzer mit Passwort: Verlassen, später wieder aktiv | Deaktiviert, nicht gelöscht, Mitgliedschaften entzogen; derselbe Benutzer reaktiviert, kein zweiter |
| AD-E2E-008 | Nie aktivierter Benutzer: Sollzustand `DISABLED`, danach `ACTIVE`; dazu derselbe Ablauf, nachdem die Fixture vorher ein Passwort gesetzt hat | Ohne Passwort: `QUARANTINED` mit `OPERATION_REJECTED`, deaktiviert, kein zweiter, kein Passwort gesetzt; mit Passwort: reaktiviert |
| AD-E2E-009 | Ungültige Zugangsdaten; fehlende Rechte; abgelehnte Operation; fehlende Gruppe; Löschen ohne `allowDelete`; nicht verwaltetes Objekt | Je Fall der `reasonCode` nach SPEC-320 bzw. `MAPPING_VIOLATION`, `SCOPE_VIOLATION`; keine stille Erfolgsmeldung |
| AD-E2E-010 | Mitgliedschaft in der privilegierten Gruppe außerhalb der Positivliste; Konto außerhalb der Such-Basis | `PRIVILEGE_EXCEEDED` bzw. `SCOPE_VIOLATION` vor dem Zielaufruf, keine Wirkung |
| AD-E2E-011 | Verzeichnis nur ohne Transportabsicherung erreichbar; StartTLS schlägt fehl | Keine Verbindung bzw. kein Bind, `TRANSPORT_NOT_SECURED` |
| AD-E2E-012 | Zielzustand weicht nach der Operation ab | Nicht `VERIFIED`; Reconciliation, danach `QUARANTINED` mit `VERIFICATION_MISMATCH` |
| AD-E2E-013 | Eskalation am Ziel (SPEC-212): mit dem Bind des Servicekontos unmittelbar am Verzeichnis Mitglied in die privilegierte Gruppe aufnehmen, Passwort zurücksetzen, ein Objekt außerhalb der Such-Basis ändern; Gegenprobe mit Überschussrechten | Das Verzeichnis verweigert jeden Versuch; bei der Gegenprobe gelingt einer, und der Nachweis schlägt fehl (`FAIL`) |

### SPEC-153 — Cloud- und Infrastruktur-Integrations-E2E: Szenarien
Je Ziel nach SPEC-146, gegen Testinstanz bzw. Emulation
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
| CLOUD-E2E-013 | Connector-Konfiguration mit einem langlebigen statischen Schlüssel statt einer Workload-Identität (je Ziel) | Die Konfiguration wird bei der Validierung mit `CONNECTOR_CONFIGURATION_INVALID` abgewiesen; keine Verbindung zum Ziel, kein Auftrag (SPEC-146 Nr. 7) |
| CLOUD-E2E-014 | Kubernetes RBAC (`INSTANCE`), Eskalation am Ziel (SPEC-212): Mit dem Token der Identität des Connectors versucht der Test unmittelbar am API-Server, eine Bindung an eine Rolle außerhalb der benannten `resourceNames` anzulegen, eine Rollen-Definition zu ändern und sich selbst eine weitere Bindung zu geben; Gegenprobe mit einer Identität mit Überschussrechten | Der API-Server verweigert jeden Versuch (`Forbidden`, Eskalationsschutz); bei der Gegenprobe gelingt einer, und der Nachweis schlägt fehl (`FAIL`) |
| CLOUD-E2E-015 | Positivlauf der Workload-Identität je Ziel ([LH-RB-10](lastenheft.md#lh-rb-10--öffentliche-ziel-apis-der-cloud--und-infrastruktur-ziele)): Der Connector authentisiert sich mit einem Workload-Identitäts-Token, dessen Signatur, Aussteller und Zielgruppe der vorgeschaltete Proxy der Testumgebung (SPEC-205) gegen ein Fixture-JWKS validiert; zusätzlich ein Aufruf ohne gültiges Token | Der Aufruf mit gültigem Token gelingt und der Auftrag ist `VERIFIED`; der Aufruf ohne gültiges Token wird vom Proxy abgewiesen, und der Connector baut mit ihm keine Verbindung auf (`CREDENTIALS_INVALID`); bei einer Instanz (Kubernetes) validiert das Ziel das Token selbst |

### SPEC-205 — Testumgebungen der Cloud- und Infrastruktur-Ziele
Je Ziel gilt eine reproduzierbare Testumgebung nach SPEC-155 Nr. 3. Eine Emulation belegt
Protokollverhalten und nicht echtes Cloud-Verhalten; der Bericht weist `testEnvironment = EMULATION` und diese
Einordnung aus. Ein Lauf gegen ein echtes Testkonto des Anbieters (Workload-Identität, eigener Geltungsbereich, SPEC-146
Nr. 7 und Nr. 8) ist eine Zusatzprüfung; er ist weder Pflichtcheck noch Ersatz.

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
4. **Abdeckung von moto für AWS IAM:** Der Abdeckungsnachweis (Nr. 5) belegt je Lauf, dass die gepinnte moto-Version
   die Operationen aus Nr. 1 beantwortet. Der Proxy liefert Mitglieder und Listen seitenweise nach
   `TARGET_READ_PAGE_SIZE` und bildet damit das Verhalten des Anbieters nach (`GetGroup` bietet keine Paginierung).
   Der Connector ruft `ListGroupsForUser` und `ListEntitiesForPolicy` nicht auf, die Mitgliedschaft liest er über
   `GetGroup`.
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
Lebenszyklus der Identität auf jedes Ziel prüfen die Szenarien „je Ziel“ aus `LC-E2E-001` bis `LC-E2E-014`
(SPEC-234). Die Basiskomposition und jede weitere Komposition der Referenzanwendung führen dieselben fachlichen Fixtures
aus; alle diese Läufe sind in jedem Release Pflicht (SPEC-121 Nr. 3).

| Familie | Targets |
|---|---|
| SCIM | `make scim-e2e-embedded`, `make scim-e2e-distributed` |
| LDAP | `make ldap-e2e-embedded`, `make ldap-e2e-distributed` |
| Active Directory | `make ad-e2e-embedded`, `make ad-e2e-distributed` |
| Cloud und Infrastruktur | `make cloud-e2e-embedded`, `make cloud-e2e-distributed` |
| JDBC | `make jdbc-e2e-embedded`, `make jdbc-e2e-distributed` |
| Bericht aller Familien | `make connector-e2e-report` |

1. **Exit-Codes und Status:** Die Exit-Codes folgen SPEC-121 Nr. 4; 0 nur bei vollständigen `PASS`-Nachweisen. Ein
   fehlender oder nicht ausführbarer Test bzw. Runner eines Connectors blockiert und gilt nie als
   bestanden; ein entfernter Pflichtfall lässt das Gate fehlschlagen. Ein Gate ohne diese Nachweise hat den Status
   `NOT_IMPLEMENTED` (SPEC-090, SPEC-121 Nr. 2).
2. **Alle Ziele:** Jeder Release führt die Targets aller Familien und von Keycloak aus (SPEC-098, SPEC-121 Nr. 5).
3. **Testinstanzen:** Die Zielsysteme sind echte, isolierte Testinstanzen bzw. je Cloud- und Infrastruktur-Ziel
   Testinstanz oder Emulation, ohne produktive Zugangsdaten oder Zielsysteme (SPEC-052). Läuft eine Testinstanz als
   Container, wird die Image-Referenz per Digest fixiert; ein Tag allein ist unzulässig, und weicht der aufgelöste
   Digest vom gepinnten ab, bricht der Lauf mit Exit 2 ab. Die Testinstanzen sind: Keycloak nach SPEC-170; SCIM
   scim2-server nach SPEC-221, LDAP OpenLDAP und JDBC PostgreSQL, jeweils als Container; Active Directory der
   AD-kompatible Domänencontroller nach SPEC-321; die Cloud- und
   Infrastruktur-Ziele nach SPEC-205. Produktversion und Digest stehen in der Harness-Konfiguration. Ihre
   TLS-Zertifikate stammen aus der Test-PKI der Harness (SPEC-052 Nr. 1).
4. **Bericht:** JUnit XML und JSON nach SPEC-089, ergänzt um `connectorFamily`, `target` (Ziel bzw. Datenbankprodukt),
   `targetVersion`, `targetImageDigest` (soweit Container), `testEnvironment` (`INSTANCE`, `EMULATION` oder
   `COMPATIBLE_INSTANCE`, SPEC-321 Nr. 4; bei
   `EMULATION` weist der Bericht ausdrücklich aus, dass die Emulation Protokollverhalten und nicht echtes
   Cloud-Verhalten belegt), `operationCoverage` (bei AWS, SPEC-206 Nr. 5) und `conformance` (bei SCIM, SPEC-221 Nr. 4).
   Der Bericht je Datenbankprodukt (JDBC) und je Ziel (Cloud und Infrastruktur) ist getrennt.
   Außerdem führt der Bericht `tlsDeviations`: je Geltungsbereich (global, Zielsystem oder Verbindung ohne Zielsystem,
   SPEC-267 Nr. 11 c)) die wirksamen Abweichungen der TLS-Einstellungen von der Richtlinie (`parameter`, `scope` in der
   Form von `policyChange.scope`, `defaultValue`, `effectiveValue`, `reason`; SPEC-267 Nr. 11); eine gelockerte
   Einstellung ohne Eintrag lässt das Gate fehlschlagen.
5. **Fehlerorakel:** Jedes Szenario prüft Zielzustand, Auftragszustand, Audit und die Abwesenheit von Zugangsdaten; in
   jedem Negativfall wird zusätzlich geprüft, dass keine unautorisierte Zielwirkung eintrat. Ein Negativfall nennt den
   erwarteten `reasonCode` (SPEC-139).
6. **Familienübergreifende Pflichtfälle:** Die folgenden Fälle gelten für jeden Connector jeder Familie
   einschließlich Keycloak, in der Basiskomposition und in jeder weiteren Komposition der Referenzanwendung; Wartezeiten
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
8. **Betreiberanleitung:** Je Ziel prüft `make operator-guide-check` (SPEC-067) den Abschnitt „Rechte im
   Ziel begrenzen“ mit der Pflichtkonfiguration nach SPEC-212; das Ergebnis steht im Release-Nachweis als
   `operatorGuide`, und ein Ziel mit `MISSING` lässt das Gate fehlschlagen. Gegenprobe: Eine
   Release-Dokumentation ohne den Abschnitt eines Ziels lässt `make operator-guide-check` fehlschlagen.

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
| THR-037 | E | Rechte-Eskalation in der Domäne über den Active-Directory-Connector: Aufnahme in privilegierte Gruppen, Anlegen aktivierter Konten, Setzen oder Zurücksetzen von Passwörtern, Wirkung außerhalb der Such-Basis bei DF-07/DF-11; A-01/A-03 | Beide | Kritisch | Positivliste und Geltungsbereich vor dem Aufruf, Anlegen nur deaktiviert und nie mit Passwort, nur LDAP mit Transportabsicherung, delegierte Rechte nach SPEC-212 (SPEC-319). Restrisiko: Die delegierten Rechte setzt der Betreiber; die Testinstanz belegt sie nicht für ein Microsoft Active Directory (SPEC-321 Nr. 4) | SEC-15, SEC-17, AD-E2E-010, AD-E2E-013 |

## 14. Lebenszyklus der Identität und Governance

Technische Ausführung von [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
[LH-QA-32](lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) im IAM-Modul `open-iam-identity` (SPEC-110); der
generische BLF-Kern kennt den Lebenszyklus nicht (SPEC-061, `ARCH-NEG-09`). Die Defaults stehen in SPEC-229 bis
SPEC-233, die Schnittstelle in SPEC-228 und SPEC-342, die Fehlercodes in SPEC-120, SPEC-345 und SPEC-129.

Organisation und Vorgesetzte ([LH-FA-47](lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte)), der vorab
datierte Eintritt, Austritt und Wiedereintritt
([LH-FA-48](lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt)) und die Dienstidentitäten
([LH-FA-49](lastenheft.md#lh-fa-49--nicht-menschliche-identitäten)) liegen im selben Modul und stehen in SPEC-337 bis
SPEC-339, die ruhenden Beziehungen ([LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität)) in SPEC-340, ihre
Ports, Berechtigungen, Audit, Ereignisse und Datensätze in SPEC-341, ihr Nachweis in SPEC-344.

Die Governance ([LH-FA-38](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) bis
[LH-FA-43](lastenheft.md#lh-fa-43--berechtigungsberichte),
[LH-QA-37](lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e)) in den IAM-Modulen `open-iam-access` und
`open-iam-governance` steht in SPEC-308 bis SPEC-317; ihre Defaults führen SPEC-323 bis SPEC-326, die Schnittstellen
SPEC-327 bis SPEC-333, die Fehlercodes SPEC-318 und SPEC-129. Der generische BLF-Kern kennt die Governance nicht.

### SPEC-224 — Lebenszyklus der Identität: Zustände, Gründe und Übergänge
1. **Datensatz:**

   ```text
   IdentityLifecycle {
     identityId, kind, state, reason?, returnDate?, entryDate?, exitDate?, rejoinDate?, everActive,
     lastReactivatedAt?, since, deletionDueAt?, holdTriggeredBy?, responsibility?, organisationVersion, version
   }
   ```

   `kind` ist die Identitätsart `PERSON` oder `SERVICE` (SPEC-338). `state` ist ein Wert der geschlossenen Menge
   (SPEC-121 Nr. 1) `PLANNED`, `ACTIVE`, `DISABLED`, `DELETED`; `reason` (`lifecycleReason`) ein Wert der geschlossenen
   Menge `LEFT`, `TEMPORARY_ABSENCE`, `SECURITY_HOLD`, ohne Freitext und ohne weitere Werte (eine Erweiterung ist eine
   Änderung dieser Spezifikation). `reason` ist bei `DISABLED` Pflicht, bei `DELETED` stets `LEFT` (der Zustand entsteht
   nur daraus) und bei `ACTIVE` und `PLANNED` ungesetzt. `PLANNED` heißt, dass der Eintritt bevorsteht: Die Identität
   hat in keinem Ziel ein Konto (SPEC-225). `everActive` wird wahr, sobald die Identität `ACTIVE` war, und bleibt wahr;
   eine Identität mit `everActive` ist nie `PLANNED`. `returnDate`, `entryDate`, `exitDate` und `rejoinDate` sind
   Kalendertage (ISO 8601, `YYYY-MM-DD` in `LIFECYCLE_TIME_ZONE`, SPEC-231); `returnDate` ist nur bei
   `TEMPORARY_ABSENCE` zulässig, die drei übrigen regelt SPEC-339. `lastReactivatedAt` ist der Zeitpunkt (UTC) der
   letzten Reaktivierung nach `ACTIVE` oder `PLANNED`. `since` ist der Zeitpunkt (UTC) des letzten Übergangs, der
   Zustand oder Grund ändert; `SET_RETURN_DATE` und die Datumsbefehle nach SPEC-339 ändern ihn nicht. `deletionDueAt`
   ist nur bei `DISABLED` mit `LEFT` gesetzt: `since` plus `LIFECYCLE_DELETION_PERIOD` (SPEC-229) als Vielfaches von 24
   Stunden, berechnet beim Übergang und gespeichert; eine spätere Änderung der Konfiguration wirkt nur auf spätere
   Übergänge. `holdTriggeredBy { issuer, principalId }` ist nur bei `SECURITY_HOLD` gesetzt: der Principal, der die
   Sperre ausgelöst hat. `responsibility` steht nur bei `SERVICE` (SPEC-338 Nr. 3), `organisationVersion` zählt die
   Änderungen von Einheit und Vorgesetzter (SPEC-337 Nr. 2). `version` zählt jeden Übergang, jede Datumsänderung und
   jede Änderung von `responsibility`.
2. **Besitz und Zugriff:** Den Datensatz besitzt je Identität genau einmal das Modul `open-iam-identity`; er entsteht
   mit der Anlage der Identität in derselben Transaktion mit `version` 1, im Zustand `ACTIVE` bzw. `PLANNED` (SPEC-339
   Nr. 6) und mit der Art `PERSON`, wenn die Anlage nichts anderes nennt (SPEC-338 Nr. 2). Autoritativer Writer sind
   allein die Use Cases der Ports `IdentityLifecyclePort`, `IdentityPort` und `OrganisationPort` (`open-iam-api`,
   SPEC-341) und die Zeitsteuerung (SPEC-226); ein anderer Schreibweg wird abgewiesen (SPEC-034, `SEC-11`), und die
   Operationen eines Regelpakets schreiben ihn nie (SPEC-186 Nr. 4). Der Regelkatalog liest `lifecycle.state`, nie den
   Grund und nie ein Datum. Das Löschen der Identität (SPEC-125) entfernt den Datensatz mit der Identität;
   Audit-Ereignisse tragen nur Kennungen und den codierten Grund (SPEC-227).
3. **Übergänge:** Die Menge ist geschlossen; ein Übergang, der hier nicht steht, wird mit `LIFECYCLE_TRANSITION_INVALID`
   abgelehnt (die Datumsbefehle weisen unzulässige Zustände und Werte mit `LIFECYCLE_DATE_INVALID` ab, SPEC-339 Nr. 3).
   `now` liefert der Port `Clock` (SPEC-226 Nr. 4). Die Berechtigung `identity.lifecycle.*` prüft SPEC-126; die
   zeitgesteuerten Übergänge brauchen keine (SPEC-226 Nr. 3).

   | Übergang | Von | Nach | Berechtigung (SPEC-126) | Wirkung |
   |---|---|---|---|---|
   | `DEACTIVATE` | `ACTIVE` | `DISABLED` mit einem der drei Gründe | `identity.lifecycle.deactivate`; mit `returnDate` zusätzlich `identity.lifecycle.reactivate` | `since` = `now`; bei `LEFT`: `deletionDueAt` gesetzt und die Wirkungen nach Nr. 5; bei `TEMPORARY_ABSENCE`: optionales `returnDate`; bei `SECURITY_HOLD`: `holdTriggeredBy` = der auslösende Principal |
   | `DEACTIVATE` | `PLANNED` | `DISABLED` mit `LEFT` oder `SECURITY_HOLD` | `identity.lifecycle.deactivate` | wie aus `ACTIVE`; ohne Konten |
   | `CHANGE_REASON` | `DISABLED` mit `TEMPORARY_ABSENCE` | `DISABLED` mit `LEFT` | `identity.lifecycle.deactivate` | `returnDate` entfällt, Wirkungen nach Nr. 5, `since` = `now`, `deletionDueAt` neu |
   | `CHANGE_REASON` | `DISABLED` mit `TEMPORARY_ABSENCE` | `DISABLED` mit `SECURITY_HOLD` | `identity.lifecycle.deactivate` | `returnDate` entfällt, `since` = `now`, `holdTriggeredBy` = der auslösende Principal |
   | `CHANGE_REASON` | `DISABLED` mit `SECURITY_HOLD` | `DISABLED` mit `LEFT` | `identity.lifecycle.release-hold`, Vier-Augen-Regel (Nr. 4) | wie `TEMPORARY_ABSENCE` nach `LEFT`; `holdTriggeredBy` entfällt |
   | `SET_RETURN_DATE` | `DISABLED` mit `TEMPORARY_ABSENCE` | derselbe Zustand | `identity.lifecycle.reactivate` | setzt, ändert oder entfernt `returnDate`; `since` bleibt |
   | `SET_ENTRY_DATE`, `SET_EXIT_DATE`, `SET_REJOIN_DATE` | nach SPEC-339 Nr. 3 | derselbe Zustand, bei sofort fälligem Datum zusätzlich der Übergang nach SPEC-339 Nr. 4 | nach SPEC-339 Nr. 3 | setzt, ändert oder entfernt das Datum |
   | `REACTIVATE` | `DISABLED` mit `LEFT` oder `TEMPORARY_ABSENCE`, oder `DELETED` | `ACTIVE`; `PLANNED`, wenn `entryDate` noch künftig ist | `identity.lifecycle.reactivate` | `since` = `now`; `deletionDueAt`, `returnDate` und `rejoinDate` entfallen, die Frist ist abgebrochen; Datumsfolgen nach SPEC-339 Nr. 6 |
   | `REACTIVATE` (Aufheben der Sperre) | `DISABLED` mit `SECURITY_HOLD` | wie `REACTIVATE`; bei fälligem Austritt `DISABLED` mit `LEFT` | `identity.lifecycle.release-hold`, Vier-Augen-Regel (Nr. 4) | wie `REACTIVATE` bzw. wie der Austritt (SPEC-339 Nr. 6); `holdTriggeredBy` entfällt |
   | `RETURN_DUE` | `DISABLED` mit `TEMPORARY_ABSENCE` und gesetztem `returnDate` | `ACTIVE` | Auslöser System (SPEC-226) | wie `REACTIVATE` |
   | `ENTRY_DUE` | `PLANNED` | `ACTIVE` | Auslöser System (SPEC-226) | Eintritt (SPEC-339 Nr. 6) |
   | `EXIT_DUE` | `ACTIVE`, `PLANNED` oder `DISABLED` mit `TEMPORARY_ABSENCE` | `DISABLED` mit `LEFT` | Auslöser System (SPEC-226) | Austritt (SPEC-339 Nr. 6) |
   | `REJOIN_DUE` | `DISABLED` mit `LEFT`, oder `DELETED`, jeweils mit `rejoinDate` | `ACTIVE` bzw. `PLANNED` wie `REACTIVATE` | Auslöser System (SPEC-226) | wie `REACTIVATE` |
   | `DELETE_DUE` | `DISABLED` mit `LEFT` | `DELETED` | Auslöser System (SPEC-226) | `since` = `now`; `deletionDueAt` entfällt; Sollzustand nach SPEC-225 |

   Jeder Wechsel des Grundes, der nicht in einer der drei Zeilen `CHANGE_REASON` steht (auch jeder Wechsel aus `LEFT`
   heraus), setzt zuerst `REACTIVATE` voraus. `REACTIVATE` einer Identität mit `SECURITY_HOLD` wird wie das Aufheben der
   Sperre berechtigt, nicht mit `identity.lifecycle.reactivate`. Aus `PLANNED` führen weder `TEMPORARY_ABSENCE` noch
   `DELETED`; ein `DEACTIVATE` mit `TEMPORARY_ABSENCE` ist für eine Identität der Art `SERVICE` in jedem Zustand
   `LIFECYCLE_TRANSITION_INVALID`. `returnDate` muss später als der Kalendertag des Übergangs oder des Befehls
   `SET_RETURN_DATE` liegen (`LIFECYCLE_RETURN_DATE_INVALID` sonst, auch bei einem anderen Grund als
   `TEMPORARY_ABSENCE`); ein fehlender, unbekannter oder bei `ACTIVE` oder `PLANNED` gesetzter `reason` ist
   `LIFECYCLE_REASON_INVALID`. Solange ein Austritt fällig und nicht vollzogen ist (SPEC-339 Nr. 3) und die Identität
   nicht unter `SECURITY_HOLD` steht, werden `REACTIVATE`, `SET_RETURN_DATE` und `DEACTIVATE` mit `TEMPORARY_ABSENCE`
   mit `LIFECYCLE_TRANSITION_INVALID` abgewiesen. `DEACTIVATE` und `CHANGE_REASON` mit `SECURITY_HOLD` oder `LEFT`
   bleiben zulässig; unter der Sperre bleibt der Austritt fällig und unvollzogen wie nach
   [LH-FA-48](lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c).
4. **Prüfreihenfolge und Vier-Augen-Regel:** Zuerst der Befehl: Ein `transition`, der kein Befehl des Ports ist
   (`RETURN_DUE`, `ENTRY_DUE`, `EXIT_DUE`, `REJOIN_DUE`, `DELETE_DUE` oder ein unbekannter Wert, SPEC-228 Anm. 1), ist
   `LIFECYCLE_TRANSITION_INVALID` ohne Berechtigungsprüfung. Danach Berechtigung (SPEC-126, Deny-by-default), erwartete
   Version (`OBJECT_VERSION_CONFLICT`), Zulässigkeit des Übergangs bzw. Zustands, Argumente (`LIFECYCLE_REASON_INVALID`,
   `LIFECYCLE_RETURN_DATE_INVALID`, `LIFECYCLE_DATE_INVALID`), Selbstausschluss der Datumsbefehle (SPEC-339 Nr. 3) und
   Vier-Augen-Regel. Die Berechtigung `identity.lifecycle.release-hold` teilt die Policy des Mandanten ausschließlich
   dem Security Officer und seiner benannten Vertretung zu (SPEC-202 Nr. 8). Die Vier-Augen-Regel gilt für jeden
   Übergang, der eine Sicherheitssperre beendet (das Aufheben und `CHANGE_REASON` nach `LEFT`): Sind
   `(issuer, principalId)` des Befehls und `holdTriggeredBy` gleich, wird der Übergang mit
   `LIFECYCLE_HOLD_RELEASE_REJECTED` abgelehnt; zusätzlich gelten die Bedingung entscheidender Handlungen und der
   Vergleich der Person ([LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und k)). Eine
   Ablehnung wegen fehlender Berechtigung oder wegen der Vier-Augen-Regel bei einer Identität mit `SECURITY_HOLD` wird
   als `LIFECYCLE_CHANGE` mit `REJECTED` erfasst (SPEC-227).
5. **Wirkung im System:** Ein Übergang ist ein Command mit stabiler `commandId` und `expectedVersion`; eine Wiederholung
   mit derselben `commandId` liefert das Ergebnis des ersten Aufrufs ohne zweite Wirkung. In einer Transaktion werden
   gespeichert: der Datensatz mit der neuen `version`, das Ereignis `LIFECYCLE_CHANGE` (SPEC-227), das Outbox-Ereignis
   `IdentityLifecycleChanged.v1` (SPEC-228) und die Provisionierungsaufträge nach SPEC-225 Nr. 3. Zusätzlich in
   derselben Transaktion:
   - a) bei jedem Übergang nach `DISABLED` mit `LEFT` das Beenden aller Zuweisungen der Identität über die
     Zuweisungsschranke, auch der noch nicht begonnenen (SPEC-309 Nr. 6; je Zuweisung ein Audit-Ereignis und ein
     Outbox-Eintrag, mit demselben Auslöser wie der Übergang), das Scheitern aller offenen Zugriffsanfragen mit der
     Identität als Begünstigter (SPEC-310 Nr. 6 d)), das Ende ihrer Ausnahmen der Funktionstrennung und die Ruheeinträge
     ihrer Beziehungen und Stellungen (SPEC-340);
   - b) bei jedem Übergang, der eine wirksame Verantwortung unwirksam macht, der Wegfall der Verantwortlichen je
     Dienstidentität (SPEC-338 Nr. 5);
   - c) bei der ersten Aktivierung die Aktivierung der Zuweisungen (SPEC-339 Nr. 6 b));
   - d) bei jedem Übergang nach `DISABLED` mit `SECURITY_HOLD` der Entfall der Zustimmungen der Identität (SPEC-310 Nr.
     9 a)).

   Scheitert ein Teil, wird nichts gespeichert. Entzogene Zuordnungen werden bei `REACTIVATE` nicht wiederhergestellt;
   die Zuordnungen ergeben sich neu aus dem Regelkatalog und neuen Zuweisungen.

### SPEC-225 — Sollzustand je Zielkonto aus Zustand und Grund
Technische Ausführung der Wirkung je Grund ([LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität)) auf die
Sollzustandsberechnung der Provisioning-Komponente (SPEC-122) und den Sollzustand `ACTIVE`, `DISABLED`, `DELETED` eines
Zielobjekts mit Lebenszyklus (SPEC-137 Nr. 10).
1. **Eingaben:** Zustand und Grund aus `IdentityLifecycle` (SPEC-224); die Zuordnungen `E` der Identität: die
   Berechtigungen der Rollen ihrer wirksamen Zuweisungen (SPEC-309, SPEC-315 Nr. 6) und die Entitlements aus den Regeln
   des Katalogs; der Bestand verwalteter Konten der Identität je
   Ziel (die Objekte `account` der Identität mit der externen Kennung nach SPEC-138 Nr. 1, SPEC-253 Nr. 10); je Ziel der
   Gegenstand (SPEC-137 Nr. 10) und `allowDelete` der im Auftrag versionierten Abbildung. Die Wirkung von Zustand und
   Grund ist eine feste Festlegung dieser Spezifikation und keine kundenspezifische Entscheidung
   ([LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)); sie ist deshalb
   keine Regel des Katalogs, sondern Teil der Sollzustandsberechnung. Regelkatalog und Zuweisungen liefern `E`.
2. **Ableitung:** Je Ziel mit verwaltetem Konto der Identität und, beim Übergang `REACTIVATE` aus `DELETED`, je Ziel
   nach Nr. 6 gilt:

   | Zustand und Grund | Zuordnungen im Sollzustand | Sollzustand des Kontos | Ziel ohne Deaktivieren |
   |---|---|---|---|
   | `PLANNED` | keine wirksam (Zuweisungen `SCHEDULED`, SPEC-309 Nr. 2) | kein Konto; es entsteht kein Auftrag | keine Zuordnung im Ziel |
   | `ACTIVE` | `E` | `ACTIVE` | Zuordnungen `E` |
   | `DISABLED` mit `LEFT` | keine (im System entzogen) | `DISABLED` | keine Zuordnung im Ziel |
   | `DISABLED` mit `TEMPORARY_ABSENCE` oder `SECURITY_HOLD` | `E` (im System erhalten) | `DISABLED` | keine Zuordnung im Ziel, solange `DISABLED` |
   | `DELETED` | keine | `DELETED`, wenn der Gegenstand des Ziels das Löschen kennt und `allowDelete = true` gilt, sonst `DISABLED` | keine Zuordnung im Ziel; gelöscht nur nach derselben Bedingung |

   „Ziel ohne Deaktivieren“ sind die Ziele, deren Gegenstand das Deaktivieren nicht kennt (SPEC-137 Nr. 10): LDAP ohne
   `disableConvention`, JDBC `APPLICATION_TABLES` ohne `statusColumn` und die Cloud- und Infrastruktur-Ziele; für sie
   wird `DISABLED` als Entzug aller Zuordnungen im Ziel umgesetzt, und das Konto bzw. die Identität im Ziel bleibt
   bestehen. Bei den übrigen Zielen bleiben die Zuordnungen im Ziel bei `TEMPORARY_ABSENCE` und `SECURITY_HOLD` erhalten
   (SPEC-220 Nr. 5), und bei `LEFT` werden sie mit dem Deaktivieren in einem Auftrag entzogen.
3. **Aufträge:** Jede Änderung des abgeleiteten Sollzustands eines Ziels, durch einen Übergang des Lebenszyklus, durch
   Beginn, Ende, Zuweisung oder Entzug einer Rolle oder durch freigegebene Berechtigungen einer Rolle (SPEC-308 Nr. 5
   b)), erhöht die Sollzustandsversion `desiredVersion` des Paars `(identityId, targetId)` und erzeugt in der
   Transaktion der Änderung (bei Berechtigungen im Neuberechnungsauftrag) einen Provisionierungsauftrag mit stabiler
   Command-ID aus `(identityId, targetId, desiredVersion)`. Ein Ziel ohne verwaltetes Konto erhält einen Auftrag nur,
   wenn der Sollzustand ein Konto verlangt (Nr. 6), und für eine Identität, die nicht `ACTIVE` ist, entsteht kein
   Auftrag, der ein Konto anlegt. Für eine Identität in `PLANNED` entsteht überhaupt kein Provisionierungsauftrag
   ([LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) j)), auch nicht aus Beginn, Zuweisung, Entzug, Rollenänderung
   oder Drift-Prüfung. Die erste Aktivierung (`ENTRY_DUE`, `REACTIVATE`, `REJOIN_DUE` oder das Aufheben einer Sperre,
   SPEC-339 Nr. 6 b)) erzeugt in ihrer Transaktion je Ziel, für das der Sollzustand der Identität (`ACTIVE` mit den
   Zuordnungen `E`) ein Konto verlangt, genau einen anlegenden Auftrag (wie Nr. 6 a)); `EXIT_DUE` und der Wechsel von
   `PLANNED` nach `DISABLED` erzeugen für eine Identität ohne verwaltetes Konto keinen. Für die Entitlements und
   Zuweisungen aus dem Regelkatalog in `E` gilt die Auswertung nach SPEC-340 Nr. 3 d). Auch die Bestätigung eines
   Ruheeintrags und sein Entstehen ändern den Sollzustand der beteiligten Identitäten und erzeugen Aufträge nach dieser
   Nummer (SPEC-340 Nr. 5 c)). Aufträge desselben Paars laufen in der Reihenfolge der `desiredVersion` nacheinander: Ein
   Auftrag beginnt erst, wenn der frühere des Paars `VERIFIED`, `DISCARDED` oder `QUARANTINED` ist.
   - a) Ein Auftrag ist überholt, sobald für sein Paar ein Auftrag mit größerer `desiredVersion` entstanden ist; den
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
   - d) **Löschauftrag vor einer Reaktivierung:** Folgt einem Löschauftrag aus `DELETE_DUE` für sein Paar ein Auftrag
     nach einer Reaktivierung aus `DELETED` (`REJOIN_DUE` ebenso wie `REACTIVATE`), gilt er abweichend von a) nicht als
     überholt, solange er nicht `QUARANTINED` ist: Er läuft zu Ende, und der jüngere beginnt erst, wenn er `VERIFIED`,
     `DISCARDED` oder `QUARANTINED` ist; ein `QUARANTINED`-Löschauftrag ist ab dann überholt (c)). Die Reaktivierung
     selbst wirkt sofort, und die Aufträge anderer Paare warten nicht. Den wartenden Auftrag mit dem Sollzustand
     `ACTIVE` erzeugt die Reaktivierung auch dort, wo das Konto bis zum Abschluss noch verwaltet ist. Nach `VERIFIED`
     ist es nicht mehr verwaltet, und der Auftrag legt nach dem Vorab-Abgleich ein neues Konto mit neuer externer
     Kennung an (Nr. 6 a) und b)); nach `DISCARDED` oder `QUARANTINED` bleibt es verwaltet, und er aktiviert dasselbe
     (Prüfung: `IDN-E2E-011`).
4. **Löschen und `allowDelete`:** `DELETED` setzt je Ziel voraus, dass der Gegenstand das Löschen kennt (nicht die
   Cloud- und Infrastruktur-Ziele) und `allowDelete = true` gilt; sonst bleibt der Sollzustand `DISABLED` bzw. der
   Entzug, es entsteht kein Löschauftrag, und das Ereignis `LIFECYCLE_CHANGE` des Übergangs `DELETE_DUE` nennt die Ziele
   in `deleteSkippedTargets` (SPEC-227). Ein Löschauftrag ohne `allowDelete` endet nach SPEC-139 mit
   `MAPPING_VIOLATION`, entsteht aus dem Lebenszyklus aber nie.
5. **Connector-Vertrag:** Der Auftrag und der Port `ProvisioningTarget` tragen nur den Sollzustand des Kontos und die
   Zuordnungen (bei Active Directory zusätzlich `activationPending`, SPEC-319 Nr. 6), nie Zustand, Grund oder ein Datum
   des Lebenszyklus (SPEC-093, SPEC-137); ein Connector-Artefakt hat keine Abhängigkeit auf `open-iam-identity`
   (SPEC-150 Nr. 1; der Modulgraph prüft es, SPEC-076). Der Grund erreicht kein Zielsystem (SPEC-227 Nr. 2).
6. **Rückkehr:** Nach `REACTIVATE` vor der Löschung ist der Sollzustand `ACTIVE`, und der Connector aktiviert das
   vorhandene verwaltete Konto (gleiche externe Kennung, kein zweites Konto, SPEC-220 Nr. 5 und die Familienabschnitte);
   `E` ist nach `LEFT` leer, bis der Regelkatalog und neue Zuweisungen sie neu bestimmen. Mit dem verifizierten Löschen
   endet die Verwaltung des Zielobjekts: Das Objekt `account` wird entfernt (SPEC-253 Nr. 10), und die externe
   Kennung wird nicht mehr geführt.
   - a) Beim Übergang `REACTIVATE` aus `DELETED` hat die Identität deshalb in jedem Ziel mit verifiziertem Löschen kein
     verwaltetes Konto. Der Übergang erzeugt in seiner Transaktion (SPEC-224 Nr. 5) für jedes solche Ziel,
     für das der Sollzustand der Identität (`ACTIVE` mit den Zuordnungen `E` und der Abbildung des Ziels, SPEC-122) ein
     Konto verlangt, einen anlegenden Auftrag mit der Command-ID nach Nr. 3; bei Active Directory legt er das Konto
     deaktiviert ohne Passwort an (SPEC-319 Nr. 4).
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
Technische Ausführung der Zeitsteuerung nach [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
[LH-FA-48](lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) durch die Zeitsteuerung des Lebenszyklus
(Worker, Driving Adapter) im Modul `open-iam-identity`.
1. **Fälligkeit:** `RETURN_DUE` ist fällig, wenn die Identität `DISABLED` mit `TEMPORARY_ABSENCE` und gesetztem
   `returnDate` ist und `now` den Beginn dieses Kalendertags erreicht oder überschritten hat. `ENTRY_DUE`, `EXIT_DUE`
   und `REJOIN_DUE` sind nach SPEC-339 Nr. 5 fällig. `DELETE_DUE` ist fällig, wenn die Identität `DISABLED` mit `LEFT`
   ist und `now` ≥ `deletionDueAt` gilt. Den Beginn eines Kalendertags in `LIFECYCLE_TIME_ZONE` (SPEC-231) bestimmt
   SPEC-339 Nr. 2. Fälligkeit ist eine Bedingung (`now` ≥ `dueAt`), kein Zeitfenster: Ein Übergang, der während eines
   Ausfalls fällig wurde, ist beim nächsten Lauf fällig und wird nachgeholt. Für `TEMPORARY_ABSENCE` und `SECURITY_HOLD`
   gibt es keine Fälligkeit zum Löschen, `DELETE_DUE` entsteht nur aus `LEFT`.
2. **Lauf:** Die Zeitsteuerung läuft im Abstand `LIFECYCLE_DUE_CHECK_INTERVAL` (SPEC-230) und beim Start, je aktivem
   Mandanten im Systemkontext dieses Mandanten (SPEC-301 Nr. 6). Je Lauf liest sie die fälligen Identitäten aufsteigend
   nach der frühesten Fälligkeit und `identityId` in Gruppen von höchstens `LIFECYCLE_DUE_BATCH_SIZE` (SPEC-232) und
   führt je Identität ihre fälligen Übergänge in der Reihenfolge und mit dem Vorrang nach SPEC-339 Nr. 5 aus, jeden in
   eigener Transaktion (SPEC-224 Nr. 5). Sie läuft als lokaler Worker und, wo mehrere Worker-Replikate laufen, in jedem
   Replikat; mehrere Läufe sind zulässig, weil jeder Übergang per Compare-and-Set auf die `version` des Datensatzes
   geschrieben wird: Der Übergang prüft Zustand und Fälligkeit im Compare-and-Set erneut, und ein Lauf, dessen
   Compare-and-Set scheitert (zwischenzeitliche `REACTIVATE`, Datumsänderung, ein anderer Lauf), verwirft ihn ohne
   Wirkung. Eine Wiederholung findet den Zustand nicht mehr fällig und erzeugt weder eine Wirkung noch ein zweites
   Ereignis.
3. **Auslöser:** `actor { issuer = "system", principalId = "lifecycle-scheduler" }`; die Policy-Prüfung (SPEC-126) gilt
   für Principals, nicht für den Auslöser System. Die Übergänge brauchen keine eigene Erlaubnis der Policy
   ([LH-FA-50](lastenheft.md#lh-fa-50--berechtigungsmodell) g)) und wirken auch, wenn die Policy nicht auswertbar ist;
   berechtigt wurde das Setzen des Datums bzw. die Zuweisung. `RETURN_DUE`, `ENTRY_DUE`, `EXIT_DUE`, `REJOIN_DUE` und
   `DELETE_DUE` sind nur der Zeitsteuerung und den sofort fälligen Folgen nach SPEC-339 Nr. 4 zugänglich: Sie sind keine
   Befehle des Ports `IdentityLifecyclePort` und keine Operation der REST-Schnittstelle (SPEC-228).
4. **Uhr:** Die Zeitsteuerung nutzt den Port `Clock`; die Tests setzen ihn (SPEC-084, fixierte Uhr, `LC-E2E`, SPEC-234,
   SPEC-344). Die Fälligkeit tritt nie vor `dueAt` ein; eine Uhr, die hinter `dueAt` zurückspringt, macht einen bereits
   ausgeführten Übergang nicht rückgängig und führt keinen Übergang vor `dueAt` aus.
5. **Löschfrist:** `LIFECYCLE_DELETION_PERIOD` ist je Installation konfigurierbar und gilt in jedem Mandanten (ganze
   Tage, mindestens 1); ein kleinerer, nicht ganzzahliger oder nicht numerischer Wert wird bei der Konfigurationsprüfung
   mit `LIFECYCLE_CONFIGURATION_INVALID` abgewiesen, und die bisherige Konfiguration bleibt wirksam. Die Frist beginnt
   mit `since` des Übergangs nach `DISABLED` mit `LEFT` (`DEACTIVATE`, `CHANGE_REASON`, `EXIT_DUE` oder das Aufheben
   einer Sperre bei fälligem Austritt); `REACTIVATE` und `REJOIN_DUE` brechen sie ab, ein erneuter Übergang nach `LEFT`
   beginnt eine neue. Ein `rejoinDate` ändert die Frist nicht.
6. **Nach einem Restore** ([LH-FA-48](lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) e)): Nach
   `AuditRecovery.recordRestore` und der Wiederanwendung des Löschprotokolls (SPEC-222 Nr. 5, SPEC-125) führt die
   Zeitsteuerung je Mandant `EXIT_DUE` sofort aus, `RETURN_DUE`, `ENTRY_DUE`, `REJOIN_DUE` und `DELETE_DUE` erst, wenn
   `LIFECYCLE_POST_RESTORE_DELAY` (SPEC-233) ab dem im Audit erfassten Abschluss des Restore verstrichen ist, gleich ob
   sie vorher oder in der Frist fällig wurden. Ein Neustart beginnt die Frist nicht neu.
   - a) **Befehle in der Frist** wirken sofort wie sonst: Ein entferntes oder geändertes Datum und ein manueller
     Übergang gelten, und ein dadurch gegenstandsloser Übergang findet nie statt. Wird etwa `rejoinDate` entfernt,
     reaktiviert nichts. Die sofortige Folge eines Befehls nach SPEC-339 Nr. 4 ist kein aufgeschobener Übergang.
   - b) **Nach Ablauf** führt der nächste Lauf, was nach dem dann gespeicherten Stand fällig ist, je Identität in der
     Reihenfolge der Fälligkeit und mit dem Vorrang nach SPEC-339 Nr. 5 aus.
   - c) Restrisiko: Wird eine im Verlustfenster verlorene Änderung nicht innerhalb der Frist wiederholt, wird der alte
     Stand vollzogen.
7. **Beobachtung:** Die Metrik `iam.lifecycle.due.age` (Sekunden seit der Fälligkeit des ältesten fälligen, noch nicht
   ausgeführten Übergangs nach Nr. 1, ohne Attribute; SPEC-130) zeigt den Rückstand; Alarmschwelle ist das Überschreiten
   des zweifachen `LIFECYCLE_DUE_CHECK_INTERVAL`. Ein fälliger Austritt unter `SECURITY_HOLD` und ein nach Nr. 6
   aufgeschobener Übergang zählen nicht dazu; der Austritt steht in der Liste nach SPEC-341 Nr. 2.

### SPEC-227 — Audit, Datenschutz und Fehlerklassen des Lebenszyklus
1. **Audit:** Jeder Übergang einschließlich `SET_RETURN_DATE`, der Datumsbefehle und der zeitgesteuerten erzeugt in
   seiner Transaktion genau ein Ereignis `LIFECYCLE_CHANGE` (SPEC-123) mit
   `objectRef { kind = IDENTITY_LIFECYCLE, id = identityId, version }`, `outcome = EXECUTED` und `lifecycle {
   transition, fromState, toState, fromReason?, toReason?, returnDate?, entryDate?, exitDate?, rejoinDate?, trigger,
   deleteSkippedTargets?, sourceId? }`. `trigger` ist `PRINCIPAL` (der Principal steht in `actor`) oder
   `SYSTEM_RETURN_DUE`, `SYSTEM_ENTRY_DUE`, `SYSTEM_EXIT_DUE`, `SYSTEM_REJOIN_DUE` bzw. `SYSTEM_DELETE_DUE` (`actor` ist
   der Auslöser System, SPEC-226 Nr. 3). Setzt ein Datumsbefehl ein sofort fälliges Datum, entstehen zwei Ereignisse,
   das der Datumsänderung mit dem Principal und das des Übergangs mit dem System-Auslöser. `sourceId` steht bei einem
   Übergang oder einer Datumsänderung aus einem Lauf einer führenden Quelle
   ([LH-FA-45](lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) g)). Die Anlage einer Identität
   mit Eintritts-, Austrittsdatum oder Dienstidentität ist das Ereignis `LIFECYCLE_CHANGE` mit `transition = CREATE`,
   ohne `fromState`. `deleteSkippedTargets` nennt nur beim Übergang `DELETE_DUE` die Zielkennungen (SPEC-121 Nr. 5), in
   denen das Konto nicht gelöscht wurde (SPEC-225 Nr. 4). Abgewiesen und erfasst (`outcome = REJECTED`, Fehlercode in
   `reasonCode`, Datensatz unverändert) werden: abgelehnte Übergänge einer Identität mit `SECURITY_HOLD` (fehlende
   Berechtigung zum Aufheben, `LIFECYCLE_HOLD_RELEASE_REJECTED`) und jede Ablehnung mit `ACCESS_DENIED` oder
   `FOUR_EYES_VIOLATION` eines Befehls, der ein Datum setzt, ändert oder entfernt, auch `SET_RETURN_DATE` und eines
   `DEACTIVATE` mit `returnDate`. Übrige Ablehnungen protokolliert das Log ohne Grund und ohne Personendaten (SPEC-128).
   Das Ereignis trägt nur Kennungen, die codierten Werte und die Daten des Lebenszyklus, keine Klartext-Personendaten.
2. **Datenschutz:** Der Grund (`lifecycleReason`), der Code des Grundes und die Daten `returnDate`, `entryDate`,
   `exitDate` und `rejoinDate` stehen ausschließlich im Datensatz (SPEC-224), im Ereignis `LIFECYCLE_CHANGE` und in der
   Antwort der Schnittstelle an berechtigte Principals; `reason` und die Daten sind geschützte Attribute (SPEC-126, ohne
   ausdrückliche Festlegung gilt beim Lesen `HIDE`), ebenso `exitDue`. Sie stehen nicht im Provisionierungsauftrag, in
   der Abbildung, im Aufruf an ein Zielsystem, im Outbox-Ereignis `IdentityLifecycleChanged.v1` (nur `identityId` und
   `version`), im Log (SPEC-128), in Trace, Metrik und Bericht, in einer Fehlerantwort und im Decision Trace. Eine
   Freitext-Begründung gibt es nicht, auch nicht als Teil eines anderen Felds. Die Wirkung (ein deaktiviertes Konto,
   entzogene Zuordnungen) ist im Ziel sichtbar; der Grund ist es nicht (Restrisiko: THR-026). Prüfung: `SEC-21`.
3. **Fehlerklassen:** `LIFECYCLE_TRANSITION_INVALID`, `LIFECYCLE_REASON_INVALID`, `LIFECYCLE_RETURN_DATE_INVALID`,
   `LIFECYCLE_HOLD_RELEASE_REJECTED` und `LIFECYCLE_CONFIGURATION_INVALID` stehen in SPEC-120, `LIFECYCLE_DATE_INVALID`
   in SPEC-345, die REST-Abbildung in SPEC-129; Berechtigung und Version nutzen `ACCESS_DENIED` und
   `OBJECT_VERSION_CONFLICT`, eine unbekannte Identität `OBJECT_NOT_FOUND` (SPEC-126, Existenzaussagen). Ein Fehler
   lässt Zustand, Daten, Zuordnungen und Konten unverändert. Der Hinweis zur Behebung (SPEC-129,
   [LH-QA-31](lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen)) bei `LIFECYCLE_REASON_INVALID` verweist
   auf die Dokumentation der Gründe und nennt weder einen Grund noch seinen Code noch den Namen `lifecycleReason`; der
   Attributpfad der Fehlerantwort ist `reason` (Prüfung: `SEC-21`).

### SPEC-234 — Lebenszyklus-E2E: Szenarien und Gates
Technische Ausführung von [LH-QA-32](lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e). Die Szenarien sind
IAM-spezifische Anwendungs- und Adapter-E2E (SPEC-090) und ergänzen Conformance und Framework-E2E, ersetzen sie nicht.
Jedes Szenario läuft mit denselben Fixtures in der Basiskomposition und in jeder weiteren Komposition der
Referenzanwendung (SPEC-121 Nr. 3), mit fixierter und vom Test gesetzter Uhr (SPEC-084, SPEC-226 Nr. 4; keine reale
Wartezeit) und gegen zwei Arten von Zielen: gegen das Fake-Zielsystem mit Effektjournal des Target-Fake-Rahmens
(SPEC-205) immer, und je Ziel zusätzlich gegen seine Testinstanz (SPEC-155 Nr. 3). Die Szenarien mit „je
Ziel“ laufen für jedes Ziel (SPEC-121 Nr. 5). Jedes Szenario prüft Zustand und Grund, Zielzustand durch Lesen,
Auftragszustände, Audit (SPEC-227) und die Abwesenheit des Grundes im Ziel. Die Fixtures weisen Rollen über die
Zuweisungsschranke zu (SPEC-309), direkt nur Rollen ohne `approvalRequired`.

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| LC-E2E-001 | Austritt bis Löschung (je Ziel): Identität mit Zuordnungen und verwaltetem Konto; `DEACTIVATE` mit `LEFT`; die Uhr auf `deletionDueAt` minus 1 s, dann auf `deletionDueAt` | Nach `DEACTIVATE`: `DISABLED`/`LEFT`, Rollenzuordnungen im System gelöscht, Konto im Ziel deaktiviert bzw. (Ziel ohne Deaktivieren) die Zuordnungen im Ziel entzogen, durch Lesen verifiziert (`VERIFIED`); vor `deletionDueAt` kein Löschauftrag; danach genau ein `LIFECYCLE_CHANGE` mit `trigger = SYSTEM_DELETE_DUE`, Identität `DELETED` und Konto gelöscht und nicht mehr vorhanden (Ziele mit Gegenstand und `allowDelete`); ein zweiter Lauf der Zeitsteuerung und ein paralleler Lauf erzeugen keine weitere Wirkung |
| LC-E2E-002 | Rückkehr vor Fristablauf (je Ziel): wie 001 bis zum Deaktivieren, dann `REACTIVATE` mit der Uhr auf `deletionDueAt` minus 1 s; danach die Uhr über `deletionDueAt` | `ACTIVE`; dasselbe Konto aktiviert (gleiche externe Kennung, kein zweites Konto); die zuvor entzogenen Zuweisungen sind nicht wiederhergestellt (die Fixture hat keine Regel, die der Identität Zuordnungen ableitet: `E` ist leer, bis neue Zuweisungen erfolgen); die Frist ist abgebrochen, die Zeitsteuerung löscht nichts; erneutes `DEACTIVATE` mit `LEFT` beginnt eine neue Frist |
| LC-E2E-003 | Rückkehr nach Löschung (je Ziel mit Löschen): wie 001 bis `DELETED`, dann `REACTIVATE`; Variante: im Ziel ist inzwischen ein nicht verwaltetes Objekt mit dem Abgleichsmerkmal vorhanden | `ACTIVE`; der Übergang erzeugt je Ziel, dessen Sollzustand ein Konto verlangt, genau einen anlegenden Auftrag (SPEC-225 Nr. 6); neue Konten mit neuer externer Kennung nach dem Vorab-Abgleich; Variante: Erstübernahme, nur die Differenz geschrieben, verwaltet erst nach Verifikation (SPEC-138 Nr. 8) |
| LC-E2E-004 | Beurlaubung mit Rückkehrdatum (je Ziel): `DEACTIVATE` mit `TEMPORARY_ABSENCE` und `returnDate`; die Uhr auf den Beginn des Kalendertags minus 1 s, dann auf den Beginn; danach die Uhr über `LIFECYCLE_DELETION_PERIOD` hinaus (zweiter Lauf ohne Rückkehrdatum) | Während der Beurlaubung Zuordnungen im System erhalten, Konto deaktiviert (Ziel ohne Deaktivieren: Zuordnungen im Ziel entzogen); vor dem Beginn keine Reaktivierung; zum Beginn genau ein `LIFECYCLE_CHANGE` mit `trigger = SYSTEM_RETURN_DUE`, dasselbe Konto aktiviert, die Zuordnungen wieder im Ziel; ohne Rückkehrdatum bleibt die Identität auch nach der Löschfrist `DISABLED`, es wird nie gelöscht |
| LC-E2E-005 | Rückkehrdatum ändern und entfernen: `SET_RETURN_DATE` auf ein späteres Datum, dann entfernen; ein Datum am Tag der Deaktivierung und davor; Setzen, Ändern und `DEACTIVATE` mit `returnDate` durch einen Principal mit `identity.lifecycle.deactivate` ohne `identity.lifecycle.reactivate` | Das geänderte Datum ersetzt das bisherige; nach dem Entfernen keine automatische Reaktivierung; je Änderung ein Ereignis; ein Datum am Tag oder davor: `LIFECYCLE_RETURN_DATE_INVALID`, Zustand unverändert; ohne `reactivate`: `ACCESS_DENIED` ohne Änderung, als `LIFECYCLE_CHANGE` mit `REJECTED` erfasst |
| LC-E2E-006 | Sicherheitssperre (je Ziel): Principal A löst `SECURITY_HOLD` aus; Aufheben durch A mit `identity.lifecycle.release-hold`; Aufheben und `REACTIVATE` durch einen Principal mit nur `identity.lifecycle.reactivate`; Wechsel nach `LEFT` durch A; Aufheben durch Principal B als Security Officer (und als dessen Vertretung); die Uhr über die Löschfrist | A: `LIFECYCLE_HOLD_RELEASE_REJECTED`, Ereignis `REJECTED`, Zustand und Konto unverändert; nur `reactivate`: `ACCESS_DENIED`, Ereignis `REJECTED`; Wechsel durch A: `LIFECYCLE_HOLD_RELEASE_REJECTED`; B: `ACTIVE`, dasselbe Konto aktiviert, die Zuordnungen durchgehend erhalten; eine Sperre wird auch nach der Löschfrist nie gelöscht |
| LC-E2E-007 | Wechsel des Grundes: `TEMPORARY_ABSENCE` mit Rückkehrdatum nach `LEFT`; ein zweiter Lauf nach `SECURITY_HOLD`; `SECURITY_HOLD` nach `LEFT` durch B; unzulässige Wechsel (aus `LEFT`, von `SECURITY_HOLD` nach `TEMPORARY_ABSENCE`, von `TEMPORARY_ABSENCE` auf sich selbst) | Nach `LEFT`: Zuordnungen entzogen, `returnDate` entfällt (die Uhr über das frühere Rückkehrdatum reaktiviert nichts), `deletionDueAt` = Wechsel plus Frist; nach `SECURITY_HOLD`: Zuordnungen erhalten, `holdTriggeredBy` gesetzt; die unzulässigen Wechsel: `LIFECYCLE_TRANSITION_INVALID`, Zustand unverändert |
| LC-E2E-008 | Wiederaktivieren je Ziel: nach `TEMPORARY_ABSENCE` mit Rückkehrdatum und nach manueller `REACTIVATE`, für jedes Ziel (Keycloak `enabled`, SCIM `active`, LDAP Konvention bzw. Zuordnungen, Active Directory `ACCOUNTDISABLE`, wobei die Fixture vorher das Passwort setzt und aktiviert, JDBC `statusColumn`, `LOGIN` bzw. `NOLOGIN` oder Zuordnungen, Cloud- und Infrastruktur-Ziele Zuordnungen) | Der Zielzustand entspricht dem Sollzustand `ACTIVE` durch Lesen, mit derselben externen Kennung; kein zweites Objekt; in einem Ziel ohne Deaktivieren sind die Zuordnungen aus den im System erhaltenen Zuordnungen wiederhergestellt |
| LC-E2E-009 | Ziele ohne Löschen: `LEFT` bei einem Ziel mit `allowDelete = false`, bei einem Ziel, dessen Gegenstand das Löschen nicht kennt (Cloud- und Infrastruktur-Ziele), und bei einem Ziel ohne Deaktivieren (LDAP ohne Konvention, JDBC ohne `statusColumn`, jeweils mit `allowDelete = false`); die Uhr über `deletionDueAt`; danach `REACTIVATE` | Identität `DELETED`; im Ziel bleibt das Konto deaktiviert bzw. die Zuordnung entzogen, es entsteht kein Löschauftrag und kein `MAPPING_VIOLATION`; `deleteSkippedTargets` nennt das Ziel; nach `REACTIVATE` ist dasselbe Konto mit derselben externen Kennung aktiviert bzw. (Ziel ohne Deaktivieren) sind die Zuordnungen `E` gesetzt, ohne anlegenden Auftrag und ohne zweites Konto (SPEC-225 Nr. 6 d)) |
| LC-E2E-010 | Ausfall, Parallelität und Restore: Rückkehrdatum und `deletionDueAt` werden während eines Ausfalls der Zeitsteuerung fällig; zwei Worker-Replikate laufen parallel (weitere Komposition); Restore der Datenhaltung nach SPEC-222 Nr. 5 mit einem Übergang `DELETE_DUE` im Verlustfenster | Nach dem Wiederanlauf beide Übergänge nachgeholt, je genau einmal; parallel genau ein `LIFECYCLE_CHANGE` und ein Auftrag je Ziel (Compare-and-Set); nach dem Restore `RETURN_DUE` und `DELETE_DUE` erst nach `LIFECYCLE_POST_RESTORE_DELAY` |
| LC-E2E-011 | Ungültige Argumente und Übergänge, angefordert von einem Principal mit `identity.lifecycle.deactivate`, `identity.lifecycle.reactivate` und `identity.lifecycle.release-hold`: `DEACTIVATE` ohne `reason`, mit einem Code außerhalb der Menge und mit Freitext als `reason`; `DEACTIVATE` mit `LEFT` bzw. `SECURITY_HOLD` und `returnDate`; `DEACTIVATE` mit `TEMPORARY_ABSENCE` und einem `returnDate` am Tag nach dem Übergang (zulässig); `DEACTIVATE` einer Identität in `DELETED`; eine Anfrage mit `transition = DELETE_DUE` für eine Identität in `ACTIVE` | `LIFECYCLE_REASON_INVALID` bzw. `LIFECYCLE_RETURN_DATE_INVALID` bzw. `LIFECYCLE_TRANSITION_INVALID` (SPEC-120, SPEC-224 Nr. 3 und Nr. 4, SPEC-228); in jedem abgelehnten Fall bleiben Zustand, Zuordnungen und Konten unverändert, es entsteht kein Auftrag und kein `LIFECYCLE_CHANGE` mit `EXECUTED`; das Rückkehrdatum am Folgetag wird angenommen |
| LC-E2E-012 | Konfigurationsprüfung: `LIFECYCLE_DELETION_PERIOD` mit 0, 0,5 und einem nicht numerischen Wert, mit 1 (zulässig, mit einem Austritt und der Uhr auf `deletionDueAt` minus 1 s und auf `deletionDueAt`); `LIFECYCLE_TIME_ZONE` mit einer unbekannten Zeitzone (Zeitumstellung und Änderung der Zeitzone: `IDN-E2E-012`, SPEC-344) | 0, 0,5, der nicht numerische Wert und die unbekannte Zeitzone: `LIFECYCLE_CONFIGURATION_INVALID` (SPEC-226 Nr. 5, SPEC-229, SPEC-231), die bisherige Konfiguration bleibt wirksam; mit 1 Tag ist `deletionDueAt` einen Tag nach dem Übergang, vor ihm keine Löschung, auf ihm `DELETE_DUE` |
| LC-E2E-013 | Wechsel in die Sicherheitssperre (je Ziel): `DEACTIVATE` mit `TEMPORARY_ABSENCE` und `returnDate`; Principal A wechselt den Grund nach `SECURITY_HOLD`; die Uhr auf den Beginn des früheren Rückkehrdatums und darüber hinaus; Aufheben durch A und durch Principal B als Security Officer | Nach dem Wechsel: `returnDate` entfällt, `holdTriggeredBy` = A, `since` = Zeitpunkt des Wechsels, die Zuordnungen bleiben im System erhalten; zum früheren Rückkehrdatum kein `RETURN_DUE` und kein `LIFECYCLE_CHANGE`, das Konto bleibt deaktiviert (Ziel ohne Deaktivieren: die Zuordnungen bleiben im Ziel entzogen); der Wechsel ist ein `LIFECYCLE_CHANGE` mit `fromReason = TEMPORARY_ABSENCE` und `toReason = SECURITY_HOLD`; Aufheben durch A `LIFECYCLE_HOLD_RELEASE_REJECTED` mit Ereignis `REJECTED`, durch B `ACTIVE` und dasselbe Konto aktiviert |
| LC-E2E-014 | Überholter Auftrag (je Ziel): Das Ziel fällt aus; `REACTIVATE` einer Identität mit `TEMPORARY_ABSENCE` erzeugt O2, der mit `RETRIES_EXHAUSTED` nach `QUARANTINED` geht; das Ziel ist wieder erreichbar; `DEACTIVATE` mit `SECURITY_HOLD` erzeugt O3; danach Einzel- und Sammel-Wiederaufnahme der Aufträge des Ziels durch einen berechtigten Principal; zusätzlich zwei Übergänge kurz nacheinander, sodass der ältere Auftrag beim Entstehen des jüngeren noch `PENDING` ist, und zwei, bei denen er `IN_PROGRESS` vor seinem schreibenden Aufruf bzw. nach einem schreibenden Aufruf mit unbekanntem Ausgang `RECONCILING` ist (gesteuertes Fake-Zielsystem) | O3 endet `VERIFIED`, das Konto ist deaktiviert (Ziel ohne Deaktivieren: die Zuordnungen im Ziel sind entzogen); die Einzel-Wiederaufnahme von O2 wird mit `PROVISIONING_RESUME_REJECTED` abgewiesen, die Sammel-Wiederaufnahme nimmt O2 nicht auf (`REJECTED`), O2 bleibt `QUARANTINED` und lässt sich verwerfen; der noch nicht begonnene ältere Auftrag ist `DISCARDED` mit `reasonCode` `SUPERSEDED` ohne Zielaufruf; der ältere Auftrag in `IN_PROGRESS` sendet keinen schreibenden Aufruf mehr, der in `RECONCILING` liest nur und sendet kein erneutes `apply`, beide enden `DISCARDED` mit `SUPERSEDED`, und der jüngere beginnt erst danach (SPEC-225 Nr. 3 b)); nach dem Entstehen des jüngeren enthält das Effektjournal keinen schreibenden Aufruf eines älteren Auftrags, und nach O3 ist das Konto zu keinem Zeitpunkt aktiv bzw. trägt im Ziel ohne Deaktivieren keine Zuordnung |

Gates: `make lifecycle-e2e-embedded` und `make lifecycle-e2e-distributed` führen die Szenarien aus;
`make lifecycle-e2e-report` validiert Bericht und Abdeckung. Der Bericht (JUnit XML und JSON nach SPEC-089) trägt
zusätzlich `lifecycleCoverage` (Abbildung Zielkennung bzw. `fake` auf die bestandenen Szenario-IDs) und `clock` (die
Uhrenquelle `FIXED`). Die Exit-Codes folgen SPEC-121 Nr. 4; ein fehlender, doppelter, nicht zugeordneter oder nicht
ausführbarer Pflichtfall blockiert und gilt nie als bestanden; ein entfernter Pflichtfall lässt das Gate fehlschlagen
(SPEC-155 Nr. 1). Beide Läufe sind in jedem Release Pflicht (SPEC-121 Nr. 3). Die Szenarioklasse folgt SPEC-175;
`LC-E2E-001` und `LC-E2E-008`
gegen die Cloud- und Infrastruktur-Ziele gehören zur Klasse „verzögert sichtbar“ (SPEC-209). Die Sicherheitsfälle zum
Lebenszyklus sind `SEC-20` bis `SEC-22` (SPEC-057).

### SPEC-308 — Rollenkatalog und Freigabe der Rollenänderung
Technische Ausführung von [LH-FA-38](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) im IAM-Modul
`open-iam-access` (SPEC-110). Ports, Berechtigungen und Audit stehen in SPEC-314, die Fehlercodes in SPEC-318.
1. **Rollendefinition:** Eine Rolle ist ein Objekt des Typs `role` mit den Attributen `name`, `description`,
   `permissions`, `owners`, `approvalRequired`, `requiredApprovers`, `approvedBy`, `identityKinds`, `maxAssignmentDays`
   (SPEC-253 Nr. 10 a)) und den Erweiterungen `x_` der Anwendung. Beim Anlegen gelten ohne Angabe
   `approvalRequired = true`, `approvedBy = OWNERS`, `identityKinds = [PERSON]`, keine Höchstdauer und
   `requiredApprovers = 1`, bei `approvedBy = OWNERS_AND_MANAGER` `requiredApprovers = 2`.
   - a) `permissions` ist eine Liste von Berechtigungsnamen aus `[A-Za-z0-9_.:-]` mit 1 bis 128 Zeichen ohne Doppelte.
     Eine Berechtigung ist ein Name ohne Logik: Ihre Wirkung legen Policy, Regelkatalog und die Abbildung eines Ziels
     fest, die Berechtigungsnamen auf Zielobjekte ihrer Positivliste abbildet (SPEC-137 Nr. 4 und Nr. 8). Sie erweitert
     weder Positivliste noch Rechtegrenze und verleiht keine Berechtigung des Frameworks (SPEC-314 Nr. 2).
   - b) `owners` sind die verantwortlichen Principals, je Eintrag das kanonische JSON-Array `[issuer, principalId]`,
     ohne Doppelte; ihre Zahl ist mindestens eins und bei `approvedBy = OWNERS` mindestens `requiredApprovers`.
   - c) `approvedBy` ist ein Wert der geschlossenen Menge (SPEC-121 Nr. 1) `OWNERS`, `MANAGER`, `OWNERS_AND_MANAGER` und
     bestimmt, wer genehmigt: die Verantwortlichen, die Vorgesetzte des Begünstigten (SPEC-337 Nr. 5) oder beide mit je
     einer Zustimmung. `requiredApprovers` ist bei `OWNERS` 1 oder 2, bei `MANAGER` 1 und bei `OWNERS_AND_MANAGER` 2;
     ein anderer Wert wird abgewiesen. `maxAssignmentDays` ist eine ganze Zahl ab 1 oder nicht gesetzt.
   - d) Ein Verstoß ist `ROLE_DEFINITION_INVALID` mit Attributpfad ohne Wert, ein im Mandanten vergebener `name`
     `UNIQUENESS_VIOLATED`.
   - e) `identityKinds` ist eine nichtleere Liste ohne Doppelte aus `PERSON` und `SERVICE` (SPEC-338 Nr. 1).
2. **Änderungsvorschlag:**

   ```text
   RoleChange {
     tenantId, changeId, roleId, kind: CREATE | UPDATE | DELETE, baseVersion?, proposed?,
     requestedBy { issuer, principalId, identityId? }, requestedAt, state, decidedBy?, decidedAt?, version
   }
   ```

   `proposed` trägt die vollständige Definition nach Nr. 1 einschließlich der Erweiterungsattribute
   (pseudonymisierte nur als Form, SPEC-235); bei `DELETE` entfällt es. `state` ist eine geschlossene Menge
   (SPEC-121 Nr. 1) `PENDING`, `APPLIED`, `REJECTED`, `WITHDRAWN`.

   | Übergang | Von | Nach | Wer |
   |---|---|---|---|
   | `PROPOSE` | — | `PENDING` | `role.change.propose` |
   | `APPROVE` | `PENDING` | `APPLIED` | `role.change.approve`, Vier-Augen-Regel nach Nr. 3 |
   | `REJECT` | `PENDING` | `REJECTED` | `role.change.approve` |
   | `WITHDRAW` | `PENDING` | `WITHDRAWN` | nur `requestedBy` |

   - a) Jeder andere Übergang ist `ROLE_CHANGE_STATE_INVALID`. Je Rolle ist höchstens ein Vorschlag `PENDING`
     (`ROLE_CHANGE_PENDING`).
   - b) `CREATE` vergibt die `roleId` beim Vorschlag; das Rollenobjekt entsteht erst mit `APPLIED`. Davor ist die Rolle
     weder beantragbar noch zuweisbar und verhält sich wie nicht vorhanden. Bis zur Freigabe eines `UPDATE` oder
     `DELETE` gilt die bisherige Definition.
3. **Freigabe durch eine zweite Person:** Die Prüfreihenfolge ist Berechtigung, Existenz, erwartete Version des
   Vorschlags (`OBJECT_VERSION_CONFLICT`), Zustand, Identität, Vier-Augen-Regel, eigene Rolle (d)), Bedingungen nach
   Nr. 1 und Nr. 4.
   - a) Nennt der Sicherheitskontext des Freigebenden oder der des Vorschlagenden (`requestedBy.identityId`) keine im
     Mandanten vorhandene Identität, ist das Ergebnis `IDENTITY_CONTEXT_MISSING` (SPEC-042 g)).
   - b) Gleiche `(issuer, principalId)` oder gleiche `identityId` sind `FOUR_EYES_VIOLATION`.
   - c) Freigegeben wird genau der vorgelegte Inhalt. Sind die Bedingungen nach Nr. 1 oder Nr. 4 nicht erfüllt, wird die
     Freigabe abgewiesen, und der Vorschlag bleibt `PENDING`.
   - d) **Eigene Rolle** (`FOUR_EYES_VIOLATION`): `APPROVE` jeder `kind` wird abgewiesen, wenn in der Transaktion der
     Freigabe für die `identityId` des Freigebenden oder eine Dienstidentität, für die sie verantwortlich ist (SPEC-338
     Nr. 9), gilt: (1) Es besteht eine nicht beendete Zuweisung der Rolle, `SCHEDULED` oder `ACTIVE` (eine mit `validTo`
     ≤ `now` gilt als beendet, SPEC-315 Nr. 6), oder (2) ein Halter einer offenen Anfrage auf die Rolle nennt sie als
     Begünstigten (SPEC-310 Nr. 2 c)). `REJECT` und `WITHDRAW` prüfen das nicht. Die Freigabe erhöht dabei die
     `assignmentRevision` dieser Identitäten per Compare-and-Set (SPEC-309 Nr. 3 a)), sodass eine gleichzeitige
     Zuweisung oder ein gleichzeitiger Antrag nicht an der Prüfung vorbeiläuft.
4. **Löschen:** Eine Rolle wird nicht gelöscht (`ROLE_IN_USE`), solange eine Zuweisung im Zustand `SCHEDULED` oder
   `ACTIVE` (SPEC-309), eine offene Zugriffsanfrage (Halter nach SPEC-310 Nr. 2) oder eine Funktionstrennungsregel eines
   aktiven Regelpakets (SPEC-311) sie nennt. Geprüft wird beim Vorschlag und bei der Freigabe.
5. **Wirkung:** `APPLIED` schreibt in einer Transaktion das Rollenobjekt mit neuer Version (Historie nach SPEC-256
   Nr. 2) bzw. löscht es (SPEC-125), das Ereignis `ROLE_CHANGE` (SPEC-314 Nr. 4) und `RoleChanged.v1`. Die Freigabe
   einer geänderten Angabe nach Nr. 1 c) oder e) ist eine Rollenänderung wie jede andere; fügt sie in `owners` einen
   Principal hinzu, dessen Identität `DISABLED` mit `LEFT` oder `DELETED` ist, entsteht der Ruheeintrag. Ein entfernter
   Eintrag in `owners` behält seinen Ruheeintrag, sodass die erneute Aufnahme ruht, bis sie bestätigt ist (SPEC-340 Nr.
   6).
   - a) Bestehende Zuweisungen bleiben unverändert, auch wenn die Änderung `approvalRequired` setzt oder die
     Höchstdauer verkürzt; eine beantragte Anfrage wird nach der Definition zum Zeitpunkt der Entscheidung entschieden
     (SPEC-310 Nr. 4), eine genehmigte nach SPEC-310 Nr. 6.
   - b) Ändern sich die Berechtigungen, legt dieselbe Transaktion einen Neuberechnungsauftrag der Rolle an; er
     bestimmt den Sollzustand jeder Identität mit wirksamer Zuweisung der Rolle in Gruppen von
     `GOVERNANCE_DUE_BATCH_SIZE` (SPEC-326), ist idempotent und setzt nach einem Abbruch fort (SPEC-225 Nr. 3).
6. **Kein anderer Weg:** Objekt- und Relationsports, Regelpaket-Operationen und Prozesse ändern keine Rolle
   (`MANAGED_TYPE_WRITE_REJECTED`, SPEC-253 Nr. 10 d)); ein solcher Versuch gegen eine Rolle ist auditiert
   (`ROLE_CHANGE` mit `REJECTED`).
7. **Lesen:** Die Definition liest, wer `role.read` oder die Leseberechtigung des Objekts hat (SPEC-126).
8. **Erste Principals eines Mandanten:** Eine Rollenänderung braucht zwei Principals mit Identität im Mandanten, denen
   die Policy `role.change.propose` bzw. `role.change.approve` zuteilt. Wie diese Principals, ihre Identitäten und die
   Zuteilung entstehen, entscheidet die Anwendung; das Framework hat dafür keinen eigenen Startweg und keine Ausnahme
   von Deny-by-default oder von Nr. 3.

### SPEC-309 — Zuweisungen und Zuweisungsschranke
Technische Ausführung der Zuweisung einer Rolle nach
[LH-FA-38](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) und
[LH-FA-41](lastenheft.md#lh-fa-41--befristete-zuweisungen) im Modul `open-iam-access`. Gültigkeit, Höchstdauer,
Verlängerung und Zeitsteuerung stehen in SPEC-315.
1. **Datensatz:**

   ```text
   RoleAssignment {
     tenantId, assignmentId, identityId, roleId, validFrom, validTo?, state: SCHEDULED | ACTIVE | ENDED, endReason?,
     origin { kind: DIRECT | RULE | REQUEST, principal?, requestId?, rulePackageVersion?, decisionId?,
              exceptionIds[] },
     version
   }
   ```

   - a) `endReason` ist eine geschlossene Menge (SPEC-121 Nr. 1): `REVOKED`, `EXPIRED`, `LIFECYCLE`,
     `RECERTIFICATION`.
   - b) Je Mandant, Identität und Rolle gibt es höchstens eine Zuweisung, die nicht `ENDED` ist.
   - c) Die Relation `role_assignment` (SPEC-253 Nr. 10 a)) besteht genau, solange die Zuweisung `ACTIVE` ist; Regeln
     und Sollzustand lesen nur sie.
2. **Zustände:** Eine neue Zuweisung ist `SCHEDULED`, wenn `validFrom` nach `now` liegt oder die Identität noch nie
   `ACTIVE` war (`everActive` falsch, auch `PLANNED` oder vor dem Eintritt deaktiviert), sonst `ACTIVE`.
   `SCHEDULED → ACTIVE` mit dem Beginn, bei einer Identität ohne `everActive` frühestens mit der ersten Aktivierung
   (SPEC-339 Nr. 6 b)), `SCHEDULED` oder `ACTIVE → ENDED`; `ENDED` ist terminal. Eine Verlängerung ersetzt nur `validTo`
   (SPEC-315 Nr. 3).
3. **Zuweisungsschranke:** Sie ist der einzige Schreibweg für Zuweisungen. Nach der Berechtigung prüft sie in der
   Transaktion des Schreibens in dieser Reihenfolge:
   - a) **Serialisierung je Identität:** Jede Änderung der Zuweisungen oder Ausnahmen einer Identität erhöht ihre
     `assignmentRevision` per Compare-and-Set; der unterlegene Schreiber liest neu und wiederholt die Prüfungen.
     Dasselbe tun das Anlegen eines Halters (SPEC-310 Nr. 2 c)), die Freigabe nach SPEC-308 Nr. 3 d), jeder Übergang
     nach `DISABLED` mit `LEFT`, die Benennung und der Wegfall einer Verantwortlichen (SPEC-338 Nr. 4 und Nr. 5), jedes
     Schreiben einer Beziehung oder Stellung einer Identität (SPEC-340 Nr. 1) und das Löschen der Identität. Den Zähler
     führt `open-iam-identity`; `open-iam-access` und `open-iam-governance` erhöhen ihn über den Vertrag
     `AssignmentRevision` (SPEC-341 Nr. 1 e) und Nr. 9).
   - b) Die Identität ist vorhanden und weder `DELETED` noch `DISABLED` mit dem Grund `LEFT`, und eine Dienstidentität
     hat eine wirksame Verantwortliche (SPEC-338 Nr. 3) (`IDENTITY_NOT_ASSIGNABLE`; nur beim Zuweisen, auch bei der
     Verlängerung). `PLANNED` ist zuweisbar.
   - c) Die Rolle ist vorhanden (Existenzaussagen nach SPEC-126) und lässt beim Zuweisen die Art der Identität zu
     (`identityKinds`, sonst `IDENTITY_KIND_NOT_ALLOWED`), auch für den Regelkatalog.
   - d) Trägt die Rolle `approvalRequired`, ist nur `origin.kind = REQUEST` zulässig, sonst `ROLE_APPROVAL_REQUIRED`,
     auch für den Regelkatalog (`RULE`).
   - e) Es besteht keine nicht beendete Zuweisung derselben Rolle (`ASSIGNMENT_ALREADY_EXISTS`), außer bei der
     Verlängerung durch eine Anfrage.
   - f) Gültigkeit und Höchstdauer (SPEC-315 Nr. 1 und Nr. 2).
   - g) Funktionstrennung (SPEC-311 Nr. 3), sonst `SOD_CONFLICT`.

   Zuweisung, Relation (bei `ACTIVE`), `ROLE_ASSIGNMENT_CHANGE`, `RoleAssignmentChanged.v1` und die
   Provisionierungsaufträge (SPEC-225 Nr. 3) entstehen gemeinsam oder gar nicht (SPEC-026).
4. **Herkunft:** Eine direkte Zuweisung (`DIRECT`) verlangt `role.assign` (SPEC-314 Nr. 2). `RULE` ist eine Zuweisung
   aus einem Prozess mit `rulePackageVersion` und `decisionId` (SPEC-186 Nr. 1, `APPLY_COMMAND`). `REQUEST` entsteht nur
   über den Vertrag `AssignmentGate` für `open-iam-governance` (SPEC-314 Nr. 1); kein Driving Port und keine
   Schnittstelle nimmt diese Herkunft vom Aufrufer an.
5. **Entzug:** Der direkte Entzug verlangt `role.revoke` und beendet eine Zuweisung in `SCHEDULED` oder `ACTIVE` mit
   `REVOKED`; ohne solche Zuweisung `ROLE_NOT_ASSIGNED`. Entzüge durch Anfrage, Lebenszyklus, Fristende und
   Rezertifizierung laufen über dieselbe Schranke, ohne Genehmigung und ohne Prüfung von b), d) und g).
6. **Lebenszyklus und Löschen:** Ein Übergang nach `DISABLED` mit `LEFT` (jeder Weg, auch `EXIT_DUE`) beendet alle nicht
   beendeten Zuweisungen der Identität, auch noch nicht begonnene, mit `LIFECYCLE` in der Transaktion des Übergangs
   (SPEC-224 Nr. 5). Die erste Aktivierung aktiviert die fälligen Zuweisungen (SPEC-339 Nr. 6 b)). Beim Löschen einer
   Identität gilt SPEC-125 h). Offene Anfragen zu ihr scheitern nach SPEC-310 Nr. 6 d).
7. **Ausnahmen und Halter:** `open-iam-access` hält außerdem die Ausnahmen der Funktionstrennung (SPEC-311 Nr. 4) und
   die Halter der offenen Anfragen an Rollen mit ihrem Begünstigten (SPEC-310 Nr. 2) und schreibt sie nur über
   `AssignmentGate`.

### SPEC-310 — Zugriffsanfragen und Genehmigung
Technische Ausführung von [LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) im IAM-Modul
`open-iam-governance` (SPEC-110). Anfragen sind eigene Datensätze mit Compare-and-Set, keine Prozessinstanzen
(SPEC-124).
1. **Datensatz:**

   ```text
   AccessRequest {
     tenantId, requestId, kind: ASSIGN | REVOKE, requester { issuer, principalId, identityId? }, identityId, roleId,
     justification?, validFrom?, validTo?, state, requestedAt, dueAt, approvals[], rejection?, failureReason?,
     executedAt?, assignmentId?, version
   }
   approvals[] { issuer, principalId, identityId, capacities[]: OWNER | MANAGER, decidedAt }
   rejection  { issuer, principalId, reason, decidedAt }
   ```

   `justification` (Pflicht) und `rejection.reason` sind Text von 1 bis 2000 Zeichen; `validFrom` und `validTo` stehen
   nur bei `ASSIGN`.
2. **Zustände:** Die Menge ist geschlossen (SPEC-121 Nr. 1): `REQUESTED` (beantragt), `APPROVED` (genehmigt),
   `REJECTED` (abgelehnt), `WITHDRAWN` (zurückgezogen), `EXPIRED` (verfallen), `EXECUTED` (ausgeführt), `FAILED`
   (gescheitert). Offen sind `REQUESTED` und `APPROVED`.

   | Übergang | Von | Nach | Auslöser |
   |---|---|---|---|
   | `SUBMIT` | — | `REQUESTED` | Antragsteller |
   | `APPROVE` (nicht letzte nötige Zustimmung) | `REQUESTED` | `REQUESTED` | Genehmigender nach Nr. 4 a) |
   | `APPROVE` (letzte nötige Zustimmung) | `REQUESTED` | `APPROVED` | Genehmigender nach Nr. 4 a) |
   | `REJECT` | `REQUESTED` | `REJECTED` | Genehmigender nach Nr. 4 a) |
   | `WITHDRAW` | `REQUESTED` | `WITHDRAWN` | nur der Antragsteller |
   | `EXPIRE` | `REQUESTED` mit `now` ≥ `dueAt` | `EXPIRED` | System |
   | `EXECUTE` | `APPROVED` | `EXECUTED` | System |
   | `FAIL` | `APPROVED` | `FAILED` | System, bei der Ausführung (Nr. 6 a)) |
   | `FAIL` | `REQUESTED` oder `APPROVED` | `FAILED` | System, beim Austritt oder Löschen des Begünstigten (Nr. 6 d)) |
   | `APPROVAL_LAPSED` | `REQUESTED` oder `APPROVED` | `REQUESTED` | System, beim Entfall einer Zustimmung (Nr. 9) |

   - a) Jeder andere Übergang ist `ACCESS_REQUEST_STATE_INVALID`; jeder Übergang schreibt per Compare-and-Set auf
     `version`.
   - b) Je Mandant, Identität, Rolle und Art ist höchstens eine Anfrage offen (`ACCESS_REQUEST_DUPLICATE`).
   - c) Solange eine Anfrage offen ist, führt `open-iam-access` für ihre Rolle einen Halter
     `(roleId, requestId, identityId)` mit dem Begünstigten, den dieselbe Transaktion anlegt bzw. entfernt
     (SPEC-308 Nr. 3 d) und Nr. 4).
3. **Antrag:** Berechtigung ist `access.request.self`, wenn die Identität des Sicherheitskontexts die begünstigte ist,
   sonst `access.request.other` (SPEC-314 Nr. 2). Danach prüft die Schranke in dieser Reihenfolge:
   - a) Eingaben (`ACCESS_REQUEST_INVALID`: fehlende Begründung, Gültigkeit bei `REVOKE`) und Existenz von Identität und
     Rolle (SPEC-126),
   - b) bei `ASSIGN`: `IDENTITY_NOT_ASSIGNABLE` (SPEC-309 Nr. 3 b), auch die Dienstidentität ohne wirksame
     Verantwortliche; eine `PLANNED`-Identität ist zulässig), `IDENTITY_KIND_NOT_ALLOWED`, `ASSIGNMENT_ALREADY_EXISTS`
     bei einer bestehenden Zuweisung ohne Ende, Gültigkeit und Höchstdauer (SPEC-315); bei `REVOKE`:
     `ROLE_NOT_ASSIGNED`; bei beiden Arten: Verlangt die Rolle die Vorgesetzte (`approvedBy` ist `MANAGER` oder
     `OWNERS_AND_MANAGER`) und hat der Begünstigte keine wirksame (SPEC-337 Nr. 5), `MANAGER_MISSING`,
   - c) keine offene Anfrage gleicher Art,
   - d) bei `ASSIGN` die Funktionstrennung (SPEC-311 Nr. 3).

   `dueAt` ist `requestedAt` plus `ACCESS_REQUEST_PERIOD` (SPEC-323) als Vielfaches von 24 Stunden, berechnet und
   gespeichert; eine spätere Änderung der Konfiguration wirkt nur auf spätere Anträge.
4. **Entscheidung:** `APPROVE` und `REJECT` prüfen in dieser Reihenfolge Berechtigung, Existenz, erwartete Version,
   Zustand, Identität und Vier-Augen-Regel.
   - a) **Berechtigung:** Beides muss gelten, sonst `ACCESS_DENIED`: Die Policy des Mandanten erlaubt dem Principal
     `access.request.approve` ausdrücklich (Deny-by-default, SPEC-126: Ohne Festlegung ist die Entscheidung `DENY`), und
     er ist nach der Definition der Rolle zum Zeitpunkt der Entscheidung zum Genehmigen bestimmt: bei `approvedBy`
     `OWNERS` oder `OWNERS_AND_MANAGER` steht `(issuer, principalId)` in `owners` und die Stellung ruht nicht (SPEC-340
     Nr. 3 c)), bei `MANAGER` oder `OWNERS_AND_MANAGER` ist seine Identität die wirksame Vorgesetzte des Begünstigten
     (SPEC-337 Nr. 5). Weder die Verantwortung bzw. das Vorgesetztenverhältnis ersetzt die Erlaubnis noch die Erlaubnis
     sie. Eine frühere Vorgesetzte ist nicht bestimmt, und eine Vorgesetzte, deren Identität nicht `ACTIVE` ist,
     entscheidet nicht (`ACCESS_DENIED`).
   - b) **Identität:** Ohne im Mandanten vorhandene Identität im Sicherheitskontext `IDENTITY_CONTEXT_MISSING`.
     Entscheidend handelt nur, wer die Bedingung nach
     [LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) erfüllt, insbesondere eine Identität in
     `ACTIVE`, ohne fälligen Austritt und der Art `PERSON`; sonst `ACCESS_DENIED`.
   - c) **Vier-Augen-Regel** (`FOUR_EYES_VIOLATION`): Der Entscheidende ist weder Principal noch Identität des
     Antragstellers, seine Identität ist nicht die begünstigte, und bei einer weiteren Zustimmung weicht er in Principal
     und Identität von den früheren Zustimmenden ab; er ist auch nicht dieselbe Person wie Antragsteller, Begünstigter
     oder ein früherer Zustimmender ([LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k), darunter
     die Verantwortliche einer Dienstidentität, SPEC-338 Nr. 9). Er ist nicht, wer die Vorgesetzte des Begünstigten
     zuletzt gesetzt hat: keiner der `actors` seiner Herkunft (SPEC-337 Nr. 6) und keine Identität derselben Person; ist
     der Begünstigte eine Dienstidentität, gilt das für die `actors` der letzten Benennung seiner Verantwortlichen
     (SPEC-338 Nr. 4) und des letzten Setzens der Vorgesetzten der Verantwortlichen. Dies gilt für jede Rolle, auch mit
     `approvedBy = OWNERS`. Die Regeln gelten für beide Arten und auch für Rollen ohne `approvalRequired`.
   - d) `REJECT` verlangt `reason` (`ACCESS_REQUEST_INVALID`); eine Ablehnung beendet die Anfrage.
   - e) `APPROVE` wiederholt die Prüfungen nach Nr. 3 b) und d) auf dem aktuellen Stand und prüft die Trennung von der
     Ausnahme (SPEC-311 Nr. 5). Ein Hindernis weist die Zustimmung mit dem zugehörigen Code ab; die Anfrage bleibt
     `REQUESTED`. Eine fehlende wirksame Vorgesetzte ist bei der Zustimmung eines Verantwortlichen kein Hindernis: Die
     Anfrage bleibt offen, bis eine neu gesetzte zustimmt oder sie verfällt.
   - f) Gezählt werden Zustimmungen, deren Eigenschaft zu diesem Zeitpunkt noch besteht (Verantwortliche, wirksame
     Vorgesetzte), nach `approvedBy` der Rolle: bei `OWNERS` Zustimmungen von Verantwortlichen bis `requiredApprovers`,
     bei `MANAGER` die der Vorgesetzten, bei `OWNERS_AND_MANAGER` zwei von verschiedenen Personen, davon eine für die
     Vorgesetzte und eine für die Verantwortlichen. Wer beides ist, zählt einmal, für die Rolle, die noch fehlt; sein
     zweites `APPROVE` ist `FOUR_EYES_VIOLATION`. `capacities` hält fest, was der Zustimmende zum Zeitpunkt der
     Zustimmung war. Eine entfallene Zustimmung (Nr. 9) zählt nicht. Die Anfrage wird `APPROVED`, sobald die Angabe
     erfüllt ist; eine Änderung der Rolle oder der Vorgesetzten allein genehmigt keine Anfrage.
5. **Rücknahme:** Nur der Antragsteller (`(issuer, principalId)`) nimmt zurück, jeder andere erhält `ACCESS_DENIED`.
6. **Ausführung:** Nach dem Commit der Genehmigung führt `open-iam-governance` die Anfrage aus, nach einem Abbruch beim
   Start bzw. im nächsten Lauf (SPEC-315 Nr. 5). Der Aufruf der Zuweisungsschranke mit `REQUEST` und der Übergang nach
   `EXECUTED` mit `assignmentId` geschehen in derselben Transaktion, also genau einmal. Ausgeführt ist die Anfrage, wenn
   Zuweisung bzw. Entzug gespeichert und die Provisionierungsaufträge erzeugt sind (für eine Identität in `PLANNED`
   entstehen sie erst mit dem Eintritt, SPEC-225 Nr. 3); deren Ergebnis führt der Auftrag (SPEC-119 Nr. 3).
   - a) Ein fachliches Hindernis setzt `FAILED` mit `failureReason`, ohne Zuweisung, Entzug oder Auftrag. Die Menge ist
     geschlossen (SPEC-121 Nr. 1) und steht in der folgenden Tabelle.

   | `failureReason` | Auslöser |
   |---|---|
   | `IDENTITY_NOT_ASSIGNABLE` | Austritt oder Löschen des Begünstigten (d), beide Arten); bei der Ausführung eines `ASSIGN`: Identität gelöscht oder nicht zuweisbar, auch eine Dienstidentität ohne wirksame Verantwortliche (SPEC-309 Nr. 3 b)) |
   | `SOD_CONFLICT` | Funktionstrennungskonflikt ohne gültige Ausnahme (SPEC-311) |
   | `ROLE_CHANGED` | Die Rolle verlangt inzwischen mehr Genehmigende, als zugestimmt haben, die Zustimmungen (`capacities`) erfüllen ihr `approvedBy` nicht, sie lässt die Identitätsart nicht mehr zu, oder die Gültigkeit verletzt ihre Höchstdauer |
   | `VALIDITY_EXPIRED` | Das beantragte Ende ist vergangen |
   | `ASSIGNMENT_STATE_CHANGED` | Die zu entziehende Zuweisung besteht nicht mehr, die Rolle ist bereits ohne Ende zugewiesen, oder die Verlängerung ist nicht mehr möglich (SPEC-315 Nr. 3) |

   - b) Ein vorübergehender technischer Fehler (etwa `PSEUDONYMIZATION_UNAVAILABLE` oder eine nicht erreichbare
     Datenhaltung) und ein gesperrter Mandant lassen die Anfrage `APPROVED`; die Ausführung wird nachgeholt.
   - c) `failureReason` nennt weder den Grund der Deaktivierung noch dessen Code
     ([LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität)); nach `FAILED` ist eine neue Anfrage zulässig.
   - d) **Austritt und Löschen des Begünstigten:** Der Übergang einer Identität nach `DISABLED` mit `LEFT`
     (`DEACTIVATE`, `CHANGE_REASON`, `EXIT_DUE` und das Aufheben einer Sperre bei fälligem Austritt, SPEC-224 Nr. 3) und
     ihr Löschen (SPEC-125 h)) setzen in derselben Transaktion jede offene Anfrage mit ihr als Begünstigter, `REQUESTED`
     oder `APPROVED`, `ASSIGN` oder `REVOKE`, auf `FAILED` mit `failureReason` `IDENTITY_NOT_ASSIGNABLE`, entfernen den
     Halter und erzeugen je Anfrage `ACCESS_REQUEST_CHANGE` (Auslöser System) und `AccessRequestChanged.v1`. Der Wert
     ist für Austritt und Löschen derselbe (c)). `open-iam-identity` ruft dafür in seiner Transaktion beim Austritt den
     Vertrag `IdentityLifecycleParticipant` (SPEC-341 Nr. 1 b)) und beim Löschen den Vertrag
     `IdentityRemovalParticipant` (SPEC-314 Nr. 1). Eine spätere Entscheidung ist `ACCESS_REQUEST_STATE_INVALID`. Andere
     Gründe der Deaktivierung lassen offene Anfragen unberührt.
7. **Lesen:** Eine Anfrage lesen:
   - a) der Antragsteller (`(issuer, principalId)`), ohne weitere Berechtigung,
   - b) wer zu diesem Zeitpunkt in `owners` der Rolle steht (nicht ruhend) oder die wirksame Vorgesetzte des
     Begünstigten ist und dem die Policy `access.request.approve` ausdrücklich erlaubt; die Verantwortung bzw. das
     Vorgesetztenverhältnis allein genügt nicht (Nr. 4 a)),
   - c) Principals mit `access.request.read`.

   Jeder andere erhält `ACCESS_DENIED` (SPEC-126), eine Liste enthält nur Anfragen, die der Aufrufer lesen darf, und
   `justification` und `reason` sind nur für diese Leser sichtbar.
8. **Datenschutz:** `justification` und `reason` stehen nur im Datensatz, nie in Audit, Log, Trace, Metrik, Ereignis,
   Fehlerantwort oder Bericht, und werden mit dem Löschen der begünstigten Identität entfernt (SPEC-125 h)).
9. **Entfall einer Zustimmung** ([LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) b), c) und i),
   [LH-FA-47](lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) c)): Zustimmungen an einer offenen, nicht
   ausgeführten Anfrage (`REQUESTED` oder `APPROVED`, `ASSIGN` oder `REVOKE`) entfallen in der Transaktion des Anlasses,
   den `open-iam-identity` über `IdentityLifecycleParticipant` meldet (SPEC-341 Nr. 1 b)):
   - a) **Sicherheitssperre:** Bei jedem Übergang einer Identität nach `DISABLED` mit `SECURITY_HOLD` (`DEACTIVATE`,
     auch aus `PLANNED`, und `CHANGE_REASON`) entfällt jede Zustimmung, deren `identityId` diese Identität ist oder
     deren Principal ihr in diesem Zeitpunkt zugeordnet ist
     ([LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung)).
   - b) **Setzen der Vorgesetzten** (`setManager`, Anlage, Lauf einer führenden Quelle, Bestätigung einer ruhenden
     `identity_manager`, SPEC-340 Nr. 5 c)): An Anfragen, deren Begünstigter die Identität ist, der die Vorgesetzte
     gesetzt wird, oder eine Dienstidentität, deren Verantwortliche diese Identität ist, entfällt jede Zustimmung eines
     der `actors` des Setzens und jeder Identität derselben Person
     ([LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k)).
   - c) **Benennen einer Verantwortlichen** (SPEC-338 Nr. 4, auch aus einem Lauf): ebenso an Anfragen, deren
     Begünstigter die Dienstidentität ist.
   - d) **Wirkung:** Die Zustimmung wird aus `approvals` entfernt und `version` per Compare-and-Set erhöht; eine
     `APPROVED`-Anfrage geht mit `APPROVAL_LAPSED` nach `REQUESTED`. `dueAt` bleibt, sodass eine Anfrage mit
     abgelaufener Frist beim nächsten Lauf verfällt. Je Zustimmung entstehen `ACCESS_REQUEST_CHANGE` (Auslöser System,
     `governance.transition` = `APPROVAL_LAPSED`, `approver`) und `AccessRequestChanged.v1`. Der Entfall ist endgültig:
     Die Zustimmung lebt nicht auf, wenn die Sperre aufgehoben wird oder ein anderer die Vorgesetzte setzt; eine erneute
     Zustimmung desselben Principals ist eine neue Entscheidung nach Nr. 4.
   - e) Die Ausführung (Nr. 6) schreibt per Compare-and-Set auf die `version`, mit der sie die Anfrage `APPROVED`
     gelesen hat; nach einem Entfall führt sie nichts aus. Gleichzeitige Zustimmung und Anlass serialisiert SPEC-341
     Nr. 9.

### SPEC-311 — Funktionstrennung und Ausnahmen
Technische Ausführung von [LH-FA-40](lastenheft.md#lh-fa-40--funktionstrennung-sod). Die Regeln liegen im Regelkatalog,
die Prüfung und die Ausnahmen in `open-iam-access`, Genehmigung der Ausnahmen und Meldung in `open-iam-governance`.
1. **Regel:** `SegregationRule { sodRuleId, roleIds, rationale }` in `segregationRules` eines Regelpakets (SPEC-027,
   SPEC-186 Nr. 6). `roleIds` nennt mindestens zwei verschiedene Rollen des Mandanten, `rationale` (1 bis 2000 Zeichen)
   ist Pflicht, `sodRuleId` ist im Paket eindeutig; Bezeichner einer Regel ist `(packageId, sodRuleId)`. Ein Verstoß
   ist `RULE_PACKAGE_REJECTED`. Es gelten die Regeln der aktiven Paketversionen des Mandanten.
2. **Konflikt:** Eine Identität trägt (oder trüge mit der geprüften Zuweisung) zwei Rollen einer Regel in nicht
   beendeten Zuweisungen, deren Gültigkeiten `[validFrom, validTo)` sich überschneiden; ohne Ende ist die Gültigkeit
   offen. Beginnt eine, wenn die andere endet, ist es kein Konflikt.
3. **Prüfpunkte:** Ein Konflikt ohne gültige Ausnahme wird mit `SOD_CONFLICT` abgewiesen, das `packageId` und
   `sodRuleId` nennt:

   | Prüfpunkt | Geprüfte Gültigkeit | Wirkung der Abweisung |
   |---|---|---|
   | Antrag (SPEC-310 Nr. 3) | `[validFrom oder now, validTo)` | keine Anfrage |
   | Genehmigung (SPEC-310 Nr. 4 e)) | wie Antrag | Anfrage bleibt `REQUESTED` |
   | Ausführung (SPEC-310 Nr. 6) | tatsächliche Gültigkeit | Anfrage `FAILED` mit `SOD_CONFLICT` |
   | direkte Zuweisung (SPEC-309 Nr. 3 g)) | tatsächliche Gültigkeit | keine Zuweisung |
   | Bestätigung in der Rezertifizierung (SPEC-312 Nr. 3) | Gültigkeit der Zuweisung | Position bleibt offen |

   Weil die Schranke je Identität serialisiert (SPEC-309 Nr. 3 a)), gelingt von zwei gleichzeitigen Zuweisungen
   unverträglicher Rollen höchstens eine. Entzüge werden nie abgewiesen.
4. **Ausnahme:**

   ```text
   SodException {
     tenantId, exceptionId, identityId, packageId, sodRuleId, justification?,
     grantedBy { issuer, principalId, identityId }, grantedAt, validUntil, state: ACTIVE | EXPIRED | ENDED, version
   }
   ```

   - a) Genehmigt wird mit `sod.exception.approve`, die die Policy des Mandanten ausschließlich der Systemrolle
     `security-officer` ausdrücklich zuteilt (SPEC-202 Nr. 12); die Rolle ohne diese Zuteilung genügt nicht, sonst
     `ACCESS_DENIED`; ohne Identität im Sicherheitskontext `IDENTITY_CONTEXT_MISSING`; ist die Identität des
     Genehmigenden die begünstigte oder die einer Dienstidentität verantwortliche (SPEC-338 Nr. 9),
     `FOUR_EYES_VIOLATION`.
   - b) `justification` (1 bis 2000 Zeichen) und `validUntil` sind Pflicht; `validUntil` liegt nach `now` und höchstens
     `SOD_EXCEPTION_MAX_DURATION` (SPEC-324) danach. Die Regel muss aktiv sein. Ein Verstoß ist
     `SOD_EXCEPTION_INVALID`; ein späteres Ende wird abgewiesen, nicht gekürzt.
   - c) Gültig ist die Ausnahme, solange `now` < `validUntil`; die Zeitsteuerung setzt sie danach auf `EXPIRED`
     (SPEC-315). Widerruf und Verlängerung gibt es nicht; eine neue Ausnahme ist möglich.
   - d) Jede Genehmigung und jede abgewiesene ist auditiert (`SOD_EXCEPTION_CHANGE`).
   - e) Mit dem Übergang der Identität nach `DISABLED` mit `LEFT` (auch bei `DELETED`, das daraus folgt) setzt dieselbe
     Transaktion jede `ACTIVE`-Ausnahme auf `ENDED` (`SOD_EXCEPTION_CHANGE`, Auslöser System); sie lebt bei einer
     Rückkehr nicht auf. Für eine Identität in `DISABLED` mit `LEFT` oder in `DELETED` ist eine Genehmigung
     `SOD_EXCEPTION_INVALID`. Gültig ist eine Ausnahme nur in `ACTIVE`.
5. **Trennung von der Genehmigung der Anfrage:** Zugehörig ist eine offene Anfrage der Identität, die nur aufgrund der
   Ausnahme zulässig ist.
   - a) `APPROVE` eines Principals oder einer Identität, die eine dafür benötigte gültige Ausnahme genehmigt hat, ist
     `FOUR_EYES_VIOLATION`.
   - b) Die Genehmigung einer Ausnahme durch einen Principal oder eine Identität, die einer zugehörigen offenen Anfrage
     bereits zugestimmt hat, ist `FOUR_EYES_VIOLATION`.
   - c) Beide Prüfungen laufen innerhalb der Serialisierung je Identität.
6. **Meldung:** Nach der Aktivierung einer Paketversion mit neuen oder geänderten Regeln und nach dem Ablauf einer
   Ausnahme bestimmt `open-iam-governance` die bestehenden Konflikte:
   `SodConflict { tenantId, identityId, packageId, sodRuleId, roleIds, cause: RULE_ACTIVATION | EXCEPTION_EXPIRED,
   causeRef, detectedAt }`.
   - a) `causeRef` ist die Paketversion bzw. die `exceptionId`; je `(identityId, packageId, sodRuleId, cause, causeRef)`
     entsteht höchstens eine Meldung.
   - b) Je Meldung entstehen `SOD_CONFLICT_DETECTED` und `SodConflictDetected.v1`; entzogen wird nichts.
   - c) Die zuletzt geprüfte Paketversion je `packageId` ist gespeichert, sodass ein Ausfall nachgeholt wird.
   - d) Mit `sod.conflict.read` sind die aktuellen Konflikte mit dem Stand der Ausnahmen abrufbar.

### SPEC-312 — Rezertifizierung
Technische Ausführung von [LH-FA-42](lastenheft.md#lh-fa-42--rezertifizierung) im Modul `open-iam-governance`.
Kampagnen sind eigene Datensätze mit Compare-and-Set, keine Prozessinstanzen.
1. **Datensätze:**

   ```text
   RecertificationCampaign {
     tenantId, campaignId, roleIds?, identityIds?, reviewers[] { issuer, principalId }, deadline, autoRevoke,
     state: DRAFT | RUNNING | ESCALATED | CLOSED, startedAt?, closedAt?, version
   }
   RecertificationItem {
     tenantId, campaignId, assignmentId, identityId, roleId,
     status: OPEN | CONFIRMED | REVOKED | OVERDUE | LAPSED, overdueAt?, decidedBy?, decidedAt?, version
   }
   ```

   `decidedBy` ist `{ issuer, principalId }` oder das System.
2. **Anlegen und Start:** Beide verlangen `recertification.manage`.
   - a) Genau eine der Listen `roleIds` und `identityIds` ist gesetzt und nicht leer, ihre Objekte existieren,
     `reviewers` nennt mindestens einen Principal ohne Doppelte, keinen mit einer Identität der Art `SERVICE` (SPEC-338
     Nr. 9), `deadline` liegt in der Zukunft, `autoRevoke` ist ohne Angabe `false`; sonst `CAMPAIGN_INVALID`.
   - c) Beim Anlegen erlaubt die Policy jedem Eintrag in `reviewers` `recertification.decide` ausdrücklich, sonst
     `CAMPAIGN_INVALID` ohne Datensatz. Der Policy-Port beantwortet das für `issuer` und `principalId` im Mandanten aus
     seinen Festlegungen; ein Sicherheitskontext des Prüfenden liegt nicht vor, `permissions` des Aufrufs zählen nicht.
     Ohne ausdrückliche Festlegung gilt `DENY`. Ein späterer Entzug lässt die Kampagne bestehen (Nr. 3).
   - b) `START` (`DRAFT → RUNNING`, `deadline` weiter in der Zukunft) legt je Zuweisung des Umfangs, die beim Start
     `SCHEDULED` oder `ACTIVE` ist, eine Position `OPEN` an; später entstehende gehören nicht dazu. Ohne Position ist
     die Kampagne `CLOSED`.
3. **Entscheidung:** `CONFIRM` oder `REVOKE`. Vor `deadline` entscheidet in `RUNNING` eine Position `OPEN` nur, wer in
   `reviewers` der Kampagne steht und dem die Policy `recertification.decide` ausdrücklich erlaubt; in `ESCALATED`
   entscheidet eine Position `OVERDUE` nur, wem die Policy `recertification.escalation.decide` ausdrücklich erlaubt,
   also allein der Security Officer (SPEC-202 Nr. 12). Benennung und Rolle allein genügen nicht (`ACCESS_DENIED`),
   ebenso eine ruhende Benennung (SPEC-340 Nr. 3 c)). Niemand entscheidet über eine Zuweisung einer Identität der
   eigenen Person ([LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k)), also weder über die
   eigene noch über die einer Dienstidentität, für die er verantwortlich ist (SPEC-338 Nr. 9): `FOUR_EYES_VIOLATION`.
   - a) Prüfreihenfolge: Berechtigung (`ACCESS_DENIED`), Zustand der Kampagne einschließlich der Frist
     (`CAMPAIGN_STATE_INVALID`), Status der Position (`RECERTIFICATION_ITEM_DECIDED`), Identität
     (`IDENTITY_CONTEXT_MISSING`), eigene Zuweisung (`FOUR_EYES_VIOLATION`), Bestand der Zuweisung (sonst wird die
     Position `LAPSED`, Ergebnis `RECERTIFICATION_ITEM_DECIDED`), bei `CONFIRM` die Funktionstrennung (`SOD_CONFLICT`).
   - b) `CONFIRM` setzt `CONFIRMED` und ändert die Gültigkeit nicht. `REVOKE` setzt `REVOKED` und beendet die Zuweisung
     in derselben Transaktion über die Schranke mit `RECERTIFICATION`, mit Provisionierung, ohne Anfrage.
   - c) Die erste Entscheidung gilt (Compare-and-Set); abgewiesene Entscheidungen sind auditiert.
4. **Fristende:** Ab `deadline` bearbeitet die Zeitsteuerung jede `RUNNING`-Kampagne: Eine Position `OPEN`, deren
   Zuweisung beendet ist, wird `LAPSED`; die übrigen erhalten `overdueAt` und werden bei `autoRevoke` entzogen
   (`REVOKED`, `decidedBy` System), sonst `OVERDUE`. Bleibt eine Position `OVERDUE`, ist die Kampagne `ESCALATED`, mit
   dem Audit-Ereignis der Eskalation und `RecertificationEscalated.v1`; sonst `CLOSED`.
   - a) Eine Position `OVERDUE` entscheidet allein der Security Officer mit `recertification.escalation.decide`, nie
     über die eigene Zuweisung oder die einer Dienstidentität, für die er verantwortlich ist; der Prüfende erhält danach
     `ACCESS_DENIED`.
   - b) Die Kampagne ist `CLOSED`, sobald keine Position `OPEN` oder `OVERDUE` ist, auch vor `deadline`.
5. **Anderweitig beendet:** Endet die Zuweisung einer Position sonst (Entzug, Fristende, Lebenszyklus), wird die
   Position `LAPSED` und gilt nie als überfällig; eine Verlängerung beendet sie nicht. `open-iam-governance` folgt dazu
   `RoleAssignmentChanged.v1` und prüft den Bestand bei Entscheidung, Fristende und Bericht.
6. **Bericht:** Er führt je Position `assignmentId`, `identityId`, `roleId`, `status`, `overdueAt`, `decidedBy` (oder
   System) und `decidedAt`, die Art der Identität, bei einer Dienstidentität `responsible { identityId?, effective }`,
   sowie die Attribute der Identität nach SPEC-313 Nr. 3, pseudonymisierte nur als Pseudonym, auch für Prüfende. Ihn und
   die Kampagne mit ihren Positionen lesen Prüfende der Kampagne mit `recertification.decide`, der Security Officer mit
   `recertification.escalation.decide` und Principals mit `recertification.read`; jeder andere, auch ein Prüfender oder
   Security Officer ohne diese Berechtigung, erhält `ACCESS_DENIED`.

### SPEC-313 — Berechtigungsberichte
Technische Ausführung von [LH-FA-43](lastenheft.md#lh-fa-43--berechtigungsberichte) im Modul `open-iam-governance`.
1. **Abruf:** `byIdentity(identityId)`, `byRole(roleId)` und `export(filter)` mit demselben Filter; Berechtigung
   `access.report.read`, sonst `ACCESS_DENIED`. Eine Identität oder Rolle, die der Mandant nicht führt, auch die eines
   anderen Mandanten, ist `OBJECT_NOT_FOUND` (SPEC-126). Ohne Zuweisung ist das Ergebnis leer und kein Fehler.
2. **Eintrag:**

   ```text
   AccessReportEntry {
     identityId, identityKind, responsible? { identityId?, effective }, identityAttributes, roleId, roleName,
     assignmentId,
     state: SCHEDULED | ACTIVE, validFrom, validTo?,
     origin { kind, principal?, requestId?, approvers[]?, rulePackageVersion?, decisionId? },
     exceptions[] { exceptionId, packageId, sodRuleId, validUntil },
     lastRecertification? { campaignId, status, decidedBy?, decidedAt? }
   }
   ```

   `approvers` steht nur bei `REQUEST`; `exceptions` nennt die Ausnahmen aus `origin.exceptionIds` und die gültigen, die
   einen Konflikt dieser Zuweisung decken. Begründungen und Gründe der Deaktivierung enthält kein Eintrag.
3. **Attribute und Pseudonymisierung:** `identityAttributes` enthält die Attribute, die der Aufrufer nach SPEC-126
   lesen darf; ein pseudonymisiertes Attribut erscheint nur als Form (SPEC-235 Nr. 3). Kein Bericht ruft die
   Rückführung auf (SPEC-239).
4. **Stand:** Der Bericht gibt den Stand zum Zeitpunkt des Abrufs wieder: `SCHEDULED` (noch nicht begonnen, auch jede
   Zuweisung einer `PLANNED`-Identität) und `ACTIVE`; eine Zuweisung mit `validTo` ≤ Abrufzeit gilt als beendet und
   fehlt, auch vor dem Lauf der Zeitsteuerung.
5. **Export:** `AccessReport { tenantId, generatedAt, filter, entries[] }` als JSON (UTF-8), Einträge aufsteigend nach
   `identityId`, `roleId`, `assignmentId`, aus einem konsistenten Lesestand. Beide Sichten und der Export tragen
   dieselben Einträge. Die Sichten werden mit `cursor` und `limit` seitenweise geliefert (SPEC-288).
6. **Audit:** Abrufe sind keine Änderungen; eine Abweisung protokolliert das Log ohne Personendaten (SPEC-128).

### SPEC-314 — Governance: Ports, Berechtigungen, Audit, Ereignisse und Datenschutz
Technische Ausführung der gemeinsamen Regeln von
[LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) h),
[LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[LH-FA-38](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) bis
[LH-FA-43](lastenheft.md#lh-fa-43--berechtigungsberichte) und
[LH-FA-36](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
1. **Ports und Module:** Die Driving Ports `RoleCatalogPort` und `RoleAssignmentPort` (Umsetzung `open-iam-access`) und
   `AccessRequestPort`, `SodExceptionPort`, `RecertificationPort` und `AccessReportPort` (Umsetzung
   `open-iam-governance`) liegen in `open-iam-api`. `open-iam-access` stellt `open-iam-governance` den Vertrag
   `AssignmentGate` bereit (Ausführen von Anfragen, Entzug durch Kampagnen, Ausnahmen, Halter); er ist kein Driving
   Port. `open-iam-governance` hängt von `open-iam-access` ab, nie umgekehrt (SPEC-076 e)). Den Vertrag
   `IdentityRemovalParticipant` aus `open-iam-api` ruft `open-iam-identity` in der Transaktion eines Löschens auf,
   `open-iam-governance` implementiert ihn (SPEC-310 Nr. 6 d)); die Anlässe des Lebenszyklus und der Organisation meldet
   es über `IdentityLifecycleParticipant` (SPEC-341 Nr. 1 b)). Ohne `open-iam-governance` gibt es keine Anfragen. Ohne
   `open-iam-governance` gelten die Schranke, die Genehmigungspflicht und die Funktionstrennung weiter: Rollen mit
   `approvalRequired` sind nicht zuweisbar, und Ausnahmen entstehen nicht.
2. **Berechtigungen** (je Mandant, Deny-by-default, SPEC-126):

   | Berechtigung | Wirkung | Zuteilung |
   |---|---|---|
   | `role.read` | Rollendefinitionen lesen | Policy des Mandanten |
   | `role.change.propose` | Rollenänderung vorschlagen und eigene zurückziehen | Policy des Mandanten |
   | `role.change.approve` | Rollenänderung freigeben oder ablehnen | Policy des Mandanten |
   | `role.assign`, `role.revoke` | direkt zuweisen bzw. entziehen | Policy des Mandanten |
   | `access.request.self`, `access.request.other` | für die eigene bzw. eine andere Identität beantragen | Policy des Mandanten |
   | `access.request.approve` | entscheiden; als Verantwortlicher die Anfragen zur Rolle und als Vorgesetzte die des Begünstigten lesen (SPEC-310 Nr. 7 b)) | Policy des Mandanten; zusätzlich Verantwortung nach `owners` oder Vorgesetztenverhältnis (SPEC-310 Nr. 4 a)) |
   | `access.request.read` | fremde Anfragen lesen | Policy des Mandanten |
   | `sod.exception.approve` | Ausnahme genehmigen | nur Systemrolle `security-officer` (SPEC-202 Nr. 12) |
   | `sod.conflict.read` | Konflikte abrufen | Policy des Mandanten |
   | `recertification.manage`, `recertification.read` | Kampagnen anlegen und starten bzw. lesen | Policy des Mandanten |
   | `recertification.decide` | als Prüfender entscheiden, Kampagne und Bericht lesen (SPEC-312) | Policy des Mandanten; zusätzlich Benennung in `reviewers` (SPEC-312 Nr. 3) |
   | `recertification.escalation.decide` | überfällige Positionen entscheiden, Kampagnen und Berichte lesen (SPEC-312) | nur Systemrolle `security-officer` (SPEC-202 Nr. 12) |
   | `access.report.read` | Berechtigungsberichte abrufen und exportieren | Policy des Mandanten |

   Benennung (`reviewers`), Verantwortung (`owners`), Vorgesetztenverhältnis, Verantwortung für eine Dienstidentität und
   Systemrolle allein berechtigen weder zum Handeln noch zum Lesen: Jede Berechtigung der Tabelle braucht die
   ausdrückliche Erlaubnis der Policy (SPEC-126). Ohne Berechtigung liest und zieht allein der Antragsteller seine
   eigene Anfrage zurück (SPEC-310 Nr. 5 und Nr. 7).

   Die Berechtigungsnamen einer Katalogrolle (SPEC-308 Nr. 1 a)) sind davon getrennt: Keine Katalogrolle und keine ihrer
   Berechtigungen verleiht eine der Systemrolle vorbehaltene Berechtigung, auch nicht eine Rolle mit dem Namen
   `security-officer`; die Systemrolle ist nicht beantragbar. Wer Funktionstrennungsregeln ändert, folgt der
   Veröffentlichung von Regelpaketen (SPEC-041).
3. **Identität des Principals:** Entscheidung über Anfragen, Freigabe von Rollenänderungen, Ausnahmen und
   Rezertifizierung verlangen die Identität im Sicherheitskontext (SPEC-042 g)); fehlt sie, folgt
   `IDENTITY_CONTEXT_MISSING` ohne Zustandsänderung.
4. **Audit** (SPEC-123): Jede Änderung erzeugt in ihrer Transaktion ein Ereignis; zeitgesteuerte und das Scheitern
   einer Anfrage tragen `actor { issuer = "system", principalId = "governance-scheduler" }`.

   | `action` | `objectRef.kind` | Erfasst |
   |---|---|---|
   | `ROLE_CHANGE` | `ROLE_CHANGE_REQUEST` (`id` = `changeId`) | Vorschlag, Freigabe, Ablehnung, Rücknahme, abgewiesene Versuche |
   | `ROLE_ASSIGNMENT_CHANGE` | `ROLE_ASSIGNMENT` (`id` = `assignmentId`) | Anlage, Beginn, Verlängerung, Ende, abgewiesene Zuweisung wegen Funktionstrennung |
   | `ACCESS_REQUEST_CHANGE` | `ACCESS_REQUEST` (`id` = `requestId`) | Antrag, jede Zustimmung und ihr Entfall, Ablehnung, Rücknahme, Verfall, Ausführung, Scheitern, abgewiesene Entscheidungen |
   | `SOD_EXCEPTION_CHANGE` | `SOD_EXCEPTION` (`id` = `exceptionId`) | Genehmigung, Ablauf, abgewiesene Genehmigung |
   | `SOD_CONFLICT_DETECTED` | `OBJECT` (Identität) | Meldung nach SPEC-311 Nr. 6 |
   | `RECERTIFICATION_CHANGE` | `RECERTIFICATION_CAMPAIGN` (`id` = `campaignId`) | Anlage, Start, Entscheidung, Überfälligkeit, Eskalation, Abschluss, abgewiesene Entscheidungen |

   - a) Abgewiesen und erfasst (`outcome` `REJECTED`, Fehlercode in `reasonCode`) werden `SOD_CONFLICT` an jedem
     Prüfpunkt, `FOUR_EYES_VIOLATION`, `IDENTITY_CONTEXT_MISSING`, `ACCESS_DENIED` einer Entscheidung,
     `ROLE_CHANGE_PENDING`, `MANAGED_TYPE_WRITE_REJECTED` gegen eine Rolle und abgewiesene Freigaben und Ausnahmen.
     Entsteht dabei kein Datensatz der Governance, ist `objectRef` vom `kind` `OBJECT` und nennt die begünstigte
     Identität bzw. die Rolle. Übrige Ablehnungen protokolliert das Log.
   - b) Das Feld `governance { transition, fromState?, toState?, identityId?, roleId?, requestId?, assignmentId?,
     packageId?, sodRuleId?, campaignId?, validFrom?, validTo?, endReason?, failureReason?, approver?, before?, after?
     }` trägt nur Kennungen, Berechtigungsnamen, codierte Werte, Kennzeichen und Zeitpunkte; Namen, Beschreibungen,
     `justification` und `reason` stehen nie darin. `approver { issuer, principalId, identityId }` nennt nur beim
     Entfall einer Zustimmung, wessen sie war.
   - c) `before` und `after` stehen nur bei `ROLE_CHANGE` und tragen genau `permissions`, `owners`, `approvalRequired`,
     `requiredApprovers`, `approvedBy`, `identityKinds` und `maxAssignmentDays` (SPEC-308 Nr. 1); die Rolle nennt
     `roleId`. `name`, `description` und Erweiterungsattribute stehen in keinem Audit-Ereignis der Governance
     ([LH-FA-38](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) d)); ihr Stand steht in der Historie des
     Rollenobjekts (SPEC-256 Nr. 2) und endet mit dessen Löschen (SPEC-125 d)).
5. **Ereignisse** (Outbox, atomar mit der Änderung, Feld `tenantId`, Zustellung wie SPEC-020): `RoleChanged.v1`,
   `RoleAssignmentChanged.v1`, `AccessRequestChanged.v1`, `SodConflictDetected.v1`,
   `RecertificationCampaignChanged.v1` und `RecertificationEscalated.v1` (SPEC-333); sie tragen nur Kennungen,
   Versionen, Zustände und Zeitpunkte, nie Attributwerte, Begründungen oder `endReason`.
6. **Mandant:** Jeder Datensatz gehört genau einem Mandanten, jeder Port trägt den Mandantenkontext (SPEC-300 Nr. 3),
   und ein Datensatz eines anderen Mandanten verhält sich wie nicht vorhanden (SPEC-300 Nr. 6). `ACCESS_REQUEST_PERIOD`
   gilt je Installation für jeden Mandanten. Beim Löschen eines Mandanten entfallen die Datensätze (SPEC-301 Nr. 5 b)).
7. **Datenschutz:** Begründungen stehen nur in `justification` bzw. `reason` der Datensätze und werden mit dem Löschen
   der begünstigten Identität entfernt (SPEC-125 h)). Fehlerantworten tragen Code und Hinweis ohne Werte; der Hinweis
   zu `IDENTITY_NOT_ASSIGNABLE` nennt weder den Grund der Deaktivierung noch dessen Code (SPEC-227 Nr. 2).

### SPEC-315 — Befristete Zuweisungen und Zeitsteuerung
Technische Ausführung von [LH-FA-41](lastenheft.md#lh-fa-41--befristete-zuweisungen) und der Fristen aus
[LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
[LH-FA-40](lastenheft.md#lh-fa-40--funktionstrennung-sod) und [LH-FA-42](lastenheft.md#lh-fa-42--rezertifizierung).
1. **Gültigkeit:** `validFrom` und `validTo` sind Zeitpunkte (UTC); die Zuweisung wirkt von `validFrom` bis vor
   `validTo`. Ohne `validFrom` ist es der Zeitpunkt der Ausführung. Ein `validTo`, das nicht nach `validFrom` oder
   nicht nach `now` liegt, ist `ASSIGNMENT_VALIDITY_INVALID`.
2. **Höchstdauer:** Hat die Rolle `maxAssignmentDays` N, ist `validTo` Pflicht und höchstens `validFrom` (ohne Angabe
   `now`) plus N × 24 Stunden, sonst `ASSIGNMENT_DURATION_EXCEEDED`; ein Wunsch wird nie gekürzt.
3. **Verlängerung:** Eine Anfrage `ASSIGN` für eine Rolle, die die Identität mit Ende trägt, ist eine Verlängerung,
   auch bei einer Rolle ohne `approvalRequired`.
   - a) Sie nennt kein `validFrom`, und ihr `validTo` liegt nach dem bisherigen bzw. entfällt, wenn die Rolle keine
     Höchstdauer hat, sonst `ASSIGNMENT_VALIDITY_INVALID`.
   - b) Die Höchstdauer rechnet beim Antrag und bei der Genehmigung ab `now`, bei der Ausführung ab ihr.
   - c) Die Ausführung vor dem bisherigen Ende ersetzt `validTo` ohne Unterbrechung in derselben Zuweisung und setzt
     `origin` auf die Anfrage. Ist die bisherige Zuweisung beendet, entsteht eine neue.
   - d) Besteht bei der Ausführung eine Zuweisung mit Ende, die die Anfrage nicht mehr verlängert (ihr Ende liegt nicht
     danach, oder sie verlangt einen Beginn), ist das `ASSIGNMENT_STATE_CHANGED`.
   - e) Kein Command schiebt `validTo` direkt hinaus; ein direktes `assign` auf eine bestehende Zuweisung ist
     `ASSIGNMENT_ALREADY_EXISTS`.
4. **Fälligkeiten:** Beginn (`SCHEDULED` mit `now` ≥ `validFrom` an einer Identität mit `everActive`; sonst beginnt sie
   mit der ersten Aktivierung, SPEC-339 Nr. 6 b)), Ende (`ACTIVE` oder `SCHEDULED` mit `now` ≥ `validTo`), Antragsfrist
   (`REQUESTED` mit `now` ≥ `dueAt`), Ablauf der Ausnahme (`ACTIVE` mit `now` ≥ `validUntil`) und Fristende der Kampagne
   (`RUNNING` mit `now` ≥ `deadline`). Fälligkeit ist eine Bedingung, kein Zeitfenster: Was während eines Ausfalls
   fällig wurde, wird nachgeholt.
5. **Lauf:** Je ein Worker (Driving Adapter, Paket `adapter.driving`) in `open-iam-access` (Beginn, Ende,
   Neuberechnung nach SPEC-308 Nr. 5 b)) und in `open-iam-governance` (Antragsfrist, Ausführung genehmigter Anfragen,
   Ablauf der Ausnahmen mit Meldung, Fristende der Kampagnen) läuft beim Start und im Abstand
   `GOVERNANCE_DUE_CHECK_INTERVAL` (SPEC-325), je aktivem Mandanten im Systemkontext.
   - a) Er liest fällige Datensätze aufsteigend nach Fälligkeit und Kennung in Gruppen von höchstens
     `GOVERNANCE_DUE_BATCH_SIZE` (SPEC-326), Enden vor Beginnen, und führt jeden Übergang in eigener Transaktion mit
     Compare-and-Set auf `version` aus, mit Audit, Outbox und Provisionierungsaufträgen.
   - b) Eine Wiederholung oder ein paralleler Lauf findet den Übergang nicht mehr fällig und hat keine Wirkung.
   - c) Beginn setzt `ACTIVE` und legt die Relation an; Ende setzt `ENDED` mit `EXPIRED`, entfernt die Relation und
     berechnet den Sollzustand aus den übrigen wirksamen Zuweisungen. Beides gilt auch für deaktivierte Identitäten.
   - d) In einem gesperrten Mandanten ruht jede Fälligkeit; nach `RESUME` wird sie nachgeholt (SPEC-301 Nr. 6).
6. **Stand ohne Lauf:** Berichte, Prüfungen der Schranke und Sollzustandsberechnung behandeln eine Zuweisung mit
   `validTo` ≤ `now` als beendet, auch bevor der Lauf sie beendet hat.
7. **Uhr und Restore:** Die Worker nutzen den Port `Clock` (SPEC-226 Nr. 4), den die Tests setzen; kein Übergang
   geschieht vor seiner Fälligkeit. Nach einem Restore (SPEC-222 Nr. 5) und der Wiederanwendung des Löschprotokolls
   werden fällige Übergänge sofort ausgeführt; im Verlustfenster verlorene Entzüge und Entscheidungen wiederholt der
   Betreiber.
8. **Beobachtung:** Die Metrik `iam.access.due.age` (SPEC-334) zeigt den Rückstand; Alarmschwelle ist das Doppelte von
   `GOVERNANCE_DUE_CHECK_INTERVAL`.

### SPEC-316 — Persistenzschema der Governance
Die Datensätze ohne Typbezug liegen in den Grundschemas von `open-iam-access` und `open-iam-governance` (SPEC-256
Nr. 1) mit dem Präfix `iam_`, mit `tenant_id` an erster Stelle (SPEC-256 Nr. 11). Rollen sind Objekte des Typs `role`
mit Historie (SPEC-256 Nr. 2), die Relation `role_assignment` eine Relationstabelle (Nr. 3).

| Tabelle | Modul | Schlüssel nach `tenant_id` | Eindeutigkeit und Indizes |
|---|---|---|---|
| `iam_role_change` | access | `change_id` | eindeutig `open_role_id` |
| `iam_role_assignment` | access | `assignment_id` | eindeutig `live_key`; Indizes `identity_id`, `role_id`, `(state, valid_from)`, `(state, valid_to)` |
| `iam_role_hold` | access | `role_id`, `request_id` | Index `identity_id` |
| `iam_sod_exception` | access | `exception_id` | Indizes `identity_id`, `valid_until` |
| `iam_access_request` | governance | `request_id` | eindeutig `open_key`; Indizes `identity_id`, `role_id`, `(state, due_at)` |
| `iam_access_approval` | governance | `request_id`, `issuer`, `principal_id` | — |
| `iam_sod_conflict` | governance | `identity_id`, `package_id`, `sod_rule_id`, `cause`, `cause_ref` | — |
| `iam_sod_rule_scan` | governance | `package_id` | — |
| `iam_recert_campaign` | governance | `campaign_id` | Index `(state, deadline)` |
| `iam_recert_item` | governance | `campaign_id`, `assignment_id` | Index `assignment_id` |

1. **Eindeutigkeit ohne Teilindex:** `open_role_id`, `live_key` und `open_key` sind nullbare Spalten: gesetzt, solange
   der Datensatz offen bzw. nicht beendet ist, sonst `NULL`; der eindeutige Index auf `[tenant_id, <Spalte>]` lässt
   mehrere `NULL` zu (SPEC-256 Nr. 9 b)).
2. **Begründungen:** Die Spalten der Begründungen sind nullbar, weil das Löschen der Identität sie entfernt.
3. **Nachweis:** Der Persistenzadapter belegt mit `make contract-test` (SPEC-078), dass von zwei gleichzeitigen
   Zuweisungen unverträglicher Rollen höchstens eine gelingt und dass ein Compare-and-Set auf eine Anfrage genau einmal
   wirkt.

### SPEC-317 — Governance-E2E: Szenarien und Gates
Technische Ausführung von [LH-QA-37](lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e). Die Szenarien sind
IAM-spezifische Anwendungs- und Adapter-E2E (SPEC-090). Jedes läuft mit denselben Fixtures in der Basiskomposition und
in jeder weiteren Komposition der Referenzanwendung (SPEC-121 Nr. 3), mit fixierter und vom Test gesetzter Uhr
(SPEC-084, SPEC-226 Nr. 4) und gegen das Fake-Zielsystem mit Effektjournal (SPEC-205). Die Principals tragen
Identitäten im Sicherheitskontext, soweit das Szenario nichts anderes verlangt. Jedes Szenario prüft Zustände, Audit,
Ereignisse und Zielzustand.

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| GOV-E2E-001 | Rollenpflege: Rolle ohne Angabe zum Genehmigungskennzeichen vorschlagen und freigeben, Beschreibung ändern; Grenzwerte (Höchstdauer 1 Tag, zwei Genehmigende mit zwei Verantwortlichen); Berechtigung entfernen; Genehmigerangabe und zulässige Identitätsarten ändern (je mit zweiter Person); offene Löschung, danach Zuweisung; je Art der Änderung (Anlegen, jeder Bestandteil der Definition samt Erweiterungsattribut, Löschen) eine Freigabe durch den Ändernden, durch einen zweiten Principal derselben Identität, ohne Identität und ohne Berechtigung; zweiter Vorschlag; Schreiben über die Objektports; Negativfälle der Definition; Rolle eines anderen Mandanten; Katalogrolle `security-officer`; Freigabe durch einen Principal, dessen Identität die Rolle wirksam oder noch nicht begonnen trägt bzw. eine offene Anfrage darauf als Begünstigter hat, und dieselbe Freigabe nach Ende der Zuweisung bzw. der Anfrage; Rolle, deren Name, Beschreibung und Erweiterungsattribut synthetische Personendaten tragen | Vor der Freigabe weder beantrag- noch zuweisbar bzw. alte Definition; Defaults gesetzt; Versionen und `ROLE_CHANGE` mit `before` und `after` ohne `name`, `description` und Erweiterungsattribute; eigene Rolle `FOUR_EYES_VIOLATION`, nach dem Ende wirksam; Entzug im Ziel erst nach der Freigabe; Freigabe bei Zuweisung `ROLE_IN_USE`, Vorschlag bleibt offen; `FOUR_EYES_VIOLATION`, `IDENTITY_CONTEXT_MISSING`, `ACCESS_DENIED`, `ROLE_CHANGE_PENDING`, `MANAGED_TYPE_WRITE_REJECTED`, `ROLE_DEFINITION_INVALID` ohne Zustandsänderung, Versuche auditiert; die Katalogrolle verleiht nichts |
| GOV-E2E-002 | Anfrage bis Ausführung mit einem Genehmigenden, danach Entzugsanfrage; für sich selbst und für andere | `EXECUTED`, genau eine Zuweisung, Auftrag verifiziert; Entzug provisioniert; Audit von Antrag, Zustimmung und Ausführung ohne Begründungstext |
| GOV-E2E-003 | Zwei Genehmigende: A stimmt zu, A erneut, B stimmt zu | Nach A `REQUESTED` ohne Zuweisung, A erneut `FOUR_EYES_VIOLATION`, nach B `APPROVED` und `EXECUTED` |
| GOV-E2E-004 | Ablehnung, Rücknahme, Verfall: eine Anfrage unmittelbar vor `dueAt` genehmigen; die Frist einer anderen läuft während eines Ausfalls ab; Entscheidungen und Rücknahmen an Endzuständen; Antragsfrist unter 1 Tag | `REJECTED` bzw. `WITHDRAWN` ohne Zuweisung und Auftrag; genau ein Verfall mit Auslöser System; `ACCESS_REQUEST_STATE_INVALID`; `GOVERNANCE_CONFIGURATION_INVALID` |
| GOV-E2E-005 | Vier-Augen-Regel und Berechtigung (Antragsteller, Begünstigter, nicht Verantwortlicher mit Erlaubnis der Policy, Verantwortlicher ohne Festlegung der Policy und mit `DENY`, ohne Identität), direkte Zuweisung einer genehmigungspflichtigen Rolle durch Principal und Regelkatalog, Relation über die Relationsports; Lesen einer Anfrage durch den Antragsteller, durch einen Verantwortlichen ohne und mit Erlaubnis der Policy und durch einen Principal ohne Berechtigung; die weiteren Negativfälle von Anfrage und Zustand | `ACCESS_DENIED`, `FOUR_EYES_VIOLATION`, `IDENTITY_CONTEXT_MISSING`, Anfrage bleibt `REQUESTED`, Versuche auditiert; `ROLE_APPROVAL_REQUIRED` bzw. `MANAGED_TYPE_WRITE_REJECTED` ohne Zuweisung und Auftrag; Lesen nur für Antragsteller und Verantwortlichen mit Erlaubnis, sonst `ACCESS_DENIED` ohne Begründungstext; je Fall der Code aus SPEC-318 |
| GOV-E2E-006 | Abbruch zwischen Genehmigung und Ausführung; Datenhaltung vorübergehend nicht verfügbar; Mandant gesperrt; beantragte und genehmigte Anfragen beider Arten beim Austritt (auch durch Wechsel nach `LEFT`) und beim Löschen der Identität, eine Beurlaubung; je ein Fall pro `failureReason` der Ausführung (neue Regel, zweite Genehmigung verlangt, Höchstdauer verkürzt, Ende vergangen, Zuweisung bereits entzogen) mit wiederholter Ausführung | Nach dem Wiederanlauf genau einmal ausgeführt, keine doppelte Wirkung; bei Fehler und Sperre nicht gescheitert; je Fall genau einmal `FAILED` mit dem Grund, ohne Zuweisung, Entzug und Auftrag, ein Audit-Ereignis mit Auslöser System; neue Anfrage zulässig; beim Austritt und Löschen sofort `FAILED` mit `IDENTITY_NOT_ASSIGNABLE`, danach Entscheidung `ACCESS_REQUEST_STATE_INVALID`; bei Beurlaubung bleibt die Anfrage offen |
| GOV-E2E-007 | Funktionstrennung an allen fünf Prüfpunkten (Antrag, Genehmigung, Ausführung, direkte Zuweisung, Bestätigung); gleichzeitige direkte Zuweisungen; Gültigkeit am Ende bzw. vor dem Ende der anderen; neue Regel bei bestehenden Zuweisungen | Abweisung mit `SOD_CONFLICT` und Regelbezug je Prüfpunkt; höchstens eine gleichzeitige gelingt; Beginn gleich Ende zulässig; Konflikt gemeldet, Zuweisungen unverändert |
| GOV-E2E-008 | Ausnahme: durch Security Officer genehmigt, Anfrage von einem anderen genehmigt; Begünstigter, ohne Rolle, Security Officer ohne Zuteilung der Policy, ohne Ende oder Begründung; Ende genau und mehr als 90 Tage nach Genehmigung; dieselbe Person als Genehmigende beider, in beiden Reihenfolgen; Ablauf während eines Ausfalls | Happy Path ausgeführt und auditiert; `FOUR_EYES_VIOLATION`, `ACCESS_DENIED`, `SOD_EXCEPTION_INVALID`; genau 90 Tage angenommen; genau ein Ablauf mit Meldung, Zuweisungen bleiben, neue Zuweisung abgewiesen |
| GOV-E2E-009 | Befristung: Höchstdauer 30 Tage mit genau 30 und mehr; Beginn in der Zukunft; Ende, auch während eines Ausfalls und bei wiederholtem Lauf; zweite Rolle mit derselben Gruppenmitgliedschaft; Verlängerung vor dem Ende; direktes Hinausschieben; Austritt mit noch nicht begonnener Zuweisung | Erste akzeptiert, zweite `ASSIGNMENT_DURATION_EXCEEDED`; vor Beginn kein Auftrag, danach genau eine Wirkung; Ende genau einmal, Entzug durch Lesen verifiziert, Auslöser System; Mitgliedschaft bleibt; Verlängerung ohne Unterbrechung; `ASSIGNMENT_ALREADY_EXISTS`; die Zuweisung endet mit `LIFECYCLE` |
| GOV-E2E-010 | Rezertifizierung ohne `autoRevoke`: bestätigen und entziehen; eigene Zuweisung, Nicht-Prüfender, Anlegen mit einem Prüfenden ohne Erlaubnis; Prüfender nach Entzug der Erlaubnis und Security Officer ohne Erlaubnis (Entscheiden und Bericht), zweite Entscheidung, Bestätigung mit Konflikt; Frist während eines Ausfalls; Security Officer entscheidet; Zuweisung endet während der Kampagne; neue Zuweisung nach dem Start | Wirkung und Bericht wie [LH-FA-42](lastenheft.md#lh-fa-42--rezertifizierung); genau einmal überfällig und eskaliert; entfallen statt überfällig; neue nicht Teil der Kampagne; Anlegen mit Prüfendem ohne Erlaubnis: `CAMPAIGN_INVALID` ohne Kampagne; übrige Negativfälle auditiert |
| GOV-E2E-011 | Rezertifizierung mit `autoRevoke` | Am Fristende entzogen und provisioniert, `decidedBy` System |
| GOV-E2E-012 | Berichte nach Identität, nach Rolle und Export mit Zuweisung aus Anfrage, direkt, mit Ausnahme und Rezertifizierung; leere Identität und Rolle; Identität mit pseudonymisiertem Attribut; ohne Berechtigung; Identität eines anderen Mandanten; Prüfender mit und ohne Erlaubnis der Policy ruft Positionen und Kampagnenbericht ab | Beide Sichten und Export gleich mit Herkunft; leer ohne Fehler; nur das Pseudonym, keine Rückführung (Aufrufjournal des Ports); ohne Erlaubnis `ACCESS_DENIED`; `ACCESS_DENIED` bzw. `OBJECT_NOT_FOUND` |
| GOV-E2E-013 | Mandanten: zwei Mandanten mit Rollen, Anfragen, Ausnahmen, Kampagnen und Berichten; Zugriff aus A auf Kennungen aus B; Sperre von A während fälliger Übergänge und Aufheben; Löschen von A | Jeder Zugriff wie nicht vorhanden; während der Sperre ruht alles, danach genau einmal nachgeholt; B unberührt; nach dem Löschlauf keine Datensätze von A |
| GOV-E2E-014 | Ruhende Beziehungen: Identität I mit Gruppenmitgliedschaft und Eigentum, aus denen die Policy Rechte ableitet, Vorgesetzte von J, verantwortlich für eine Rolle, mit gültiger Ausnahme; eine Regel weist eine Berechtigung zu, wenn I nicht Mitglied einer Gruppe `extern` ist, und ein berechnetes Attribut folgt aus der Mitgliedschaft; I tritt aus, währenddessen entsteht eine weitere solche Beziehung, `rejoinDate` bringt sie zurück; Zuweisung gegen die Regel verlangen; J's ruhende Vorgesetztenbeziehung entfernen und gleich neu anlegen, durch I und durch eine andere Person; Bestätigungen durch I, über eine von I verantwortete Dienstidentität, durch J, ohne Erlaubnis, ohne aktive Personenidentität, für eine nicht bestehende Beziehung und durch eine unbeteiligte Person; danach Antrag für J, über den die bestätigende Person und die, die J's Vorgesetzte zuletzt gesetzt hatte, entscheiden wollen | Aus keiner ruhenden Beziehung folgt eine Erlaubnis, auch nicht aus der Verneinung: keine Berechtigung wegen der ruhenden Mitgliedschaft in `extern`, das berechnete Attribut ist unbestimmt: eine Verbotsbedingung darauf greift, eine verneinende Erlaubnis und Regel erteilen nichts, ein `ACTIVE`-Auftrag, dessen Abbildung es braucht, schreibt nichts (`MAPPING_VIOLATION`), Deaktivieren läuft, Lesen, Bericht und Export kennzeichnen es, Gleichheitsauswahl und typisierter Zugriff `EVALUATION_BASIS_DORMANT`; ein Prozessschritt endet nach den Wiederholungen in `FAILED`; I entscheidet weder als Vorgesetzte noch als Verantwortliche, J ist ohne wirksame Vorgesetzte, auch nach dem Neuanlegen; die Ausnahme ist `ENDED` und die Zuweisung `SOD_CONFLICT`; abgewiesene Bestätigungen `ACCESS_DENIED`, `FOUR_EYES_VIOLATION` bzw. `DORMANCY_STATE_INVALID` ohne Änderung; nach der Bestätigung wirkt genau die bestätigte, Neuberechnung und Aufträge der Beteiligten laufen ohne weitere Änderung, je Eintrag `DORMANT_LINK_CHANGE`; weder wer J's Vorgesetzte bestätigt hat noch wer sie zuvor gesetzt hatte, entscheidet über J's Anfrage (`FOUR_EYES_VIOLATION`) |
| GOV-E2E-015 | Entfallene Zustimmung: eine Anfrage mit zwei Genehmigenden und einer Zustimmung und eine genehmigte, noch nicht ausgeführte (Ausführung durch Fehlerinjektion angehalten, SPEC-087); der Zustimmende wird unter `SECURITY_HOLD` gestellt, einmal mit `DEACTIVATE`, einmal mit `CHANGE_REASON`; danach stimmt der zweite zu bzw. die Ausführung läuft; Aufheben der Sperre; erneute Zustimmung; gleichzeitig Zustimmung und Sperre | Beide Anfragen `REQUESTED` ohne Zuweisung und Provisionierungsauftrag; die Zustimmung zählt nicht und lebt nach dem Aufheben nicht auf; je Entfall `ACCESS_REQUEST_CHANGE` mit Auslöser System; eine neue Zustimmung nach dem Aufheben zählt; bei Gleichzeitigkeit nie eine gezählte Zustimmung des Gesperrten |

- a) In jedem Szenario tragen Begründungen und pseudonymisierte Attribute synthetische Personendaten; ein
  Payload-Scanner über Audit-Ereignisse, Outbox, Logs, Telemetrie, Fehlerantworten und Exporte findet keinen Treffer.
  Auch Namen und Beschreibungen der Rollen tragen synthetische Werte, die der Scanner in den Audit-Ereignissen nicht
  findet (Berichte führen `roleName` nach SPEC-313).
- b) Die Ergebnisse beider Kompositionen werden verglichen (`normalizedResultDigest`, SPEC-089).
- c) Gates: `make governance-e2e-embedded` und `make governance-e2e-distributed` führen die Szenarien aus,
  `make governance-e2e-report` validiert Bericht und Abdeckung. Der Bericht (JUnit XML und JSON nach SPEC-089) trägt
  `governanceCoverage` (Anforderungskennung auf bestandene Szenario-IDs je Lauf) und `clock` (`FIXED`).
- d) Die Exit-Codes folgen SPEC-121 Nr. 4; ein fehlender, doppelter, nicht zugeordneter oder nicht ausführbarer
  Pflichtfall blockiert und gilt nie als bestanden, ein entfernter Pflichtfall oder Runner lässt das Gate fehlschlagen.
  Alle drei Targets sind in jedem Release Pflicht. Die Sicherheitsfälle sind `SEC-32` bis `SEC-35`, `SEC-37` und
  `SEC-39` (SPEC-057).

### SPEC-337 — Organisationsstruktur und Vorgesetzte
Technische Ausführung von [LH-FA-47](lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) im IAM-Modul
`open-iam-identity`. Die Genehmigung durch die Vorgesetzte steht in SPEC-308 und SPEC-310, Ports, Berechtigungen, Audit
und Datensätze in SPEC-341.
1. **Typ und Relationen:** Die Organisationseinheit ist ein Objekt des Framework-Typs `org_unit` (Typartefakt
   `open-iam-identity-types`) mit dem Attribut `name` (Text, Pflicht, `@Size(1, 255)`); ein Name ist nicht eindeutig.
   Der Typ ist nicht erweiterbar (SPEC-253 Nr. 8). Drei verwaltete Relationen (SPEC-253 Nr. 10 d)) tragen die Struktur:
   `org_unit_parent` (`org_unit` → `org_unit`, höchstens eine), `identity_unit` (`identity` → `org_unit`, höchstens
   eine) und `identity_manager` (`identity` → `identity`, höchstens eine; Ziel ist die Vorgesetzte). Die Einheiten eines
   Mandanten bilden Bäume ohne Zyklen; eine Einheit ohne übergeordnete ist die Wurzel eines Baums, mehrere sind
   zulässig, und eine Wurzel lässt sich unter eine Einheit eines anderen Baums hängen.
2. **Port:** `OrganisationPort` (`open-iam-api`) führt `createUnit(name, parentId?)`,
   `renameUnit(unitId, name, expectedVersion)`, `moveUnit(unitId, parentId?, expectedVersion)`,
   `deleteUnit(unitId, expectedVersion)`, `setUnit(identityId, unitId?, expectedOrganisationVersion)` und
   `setManager(identityId, managerId?, expectedOrganisationVersion)` sowie die lesenden Operationen. Jeder schreibende
   Aufruf trägt `commandId`; eine Wiederholung liefert das erste Ergebnis ohne zweite Wirkung. `renameUnit` und
   `moveUnit` erhöhen die Version der Einheit, `setUnit` und `setManager` die `organisationVersion` der Identität
   (SPEC-224); eine abweichende erwartete Version ist `OBJECT_VERSION_CONFLICT`. Ein Wert, der gleich dem gespeicherten
   ist, ändert nichts und ist kein Fehler. Die Anlage einer Identität nimmt Einheit und Vorgesetzte mit (SPEC-338 Nr.
   2).
3. **Prüfreihenfolge:** Berechtigung `organisation.manage` (`ACCESS_DENIED`), Existenz von Einheit bzw. Identität des
   Aufrufs (SPEC-126), erwartete Version, Verweisziel (eine Einheit oder Identität, die der Mandant nicht führt, auch
   die eines anderen Mandanten, ist `RELATION_INVALID` und von einer nicht vorhandenen nicht unterscheidbar), Art (die
   Vorgesetzte ist eine Identität der Art `PERSON`, und die Identität, der sie gesetzt wird, ist von der Art `PERSON`,
   sonst `MANAGER_INVALID`), Selbstausschluss (wer die Vorgesetzte einer Identität der eigenen Person setzt, ändert oder
   entfernt, erhält `FOUR_EYES_VIOLATION`; die Person bestimmt
   [LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k), auch über eine verantwortete
   Dienstidentität), Zyklus (Nr. 4). Der Selbstausschluss gilt für die Vorgesetzte, nicht für die Zugehörigkeit zu einer
   Einheit. Eine Dienstidentität hat keine eigene Vorgesetzte (SPEC-338 Nr. 8).
4. **Zyklen und Nebenläufigkeit:** Je Mandant gibt es den Zähler `organisationRevision` (SPEC-341 Nr. 5). Jeder Command,
   der `org_unit_parent`, `identity_unit` oder `identity_manager` anlegt, ändert oder entfernt, eine Einheit anlegt oder
   löscht oder eine Identität löscht, erhöht ihn als erste Anweisung seiner Transaktion; die Zeilensperre hält bis zum
   Commit, und die folgenden Prüfungen lesen den Stand nach dem Commit des vorigen Halters (eine Isolationsstufe, die
   das nicht gewährt, beantwortet der Adapter mit einem Serialisierungsfehler und der Command läuft erneut). Ein Zyklus
   ist, wenn die Kette vom neuen Ziel über `org_unit_parent` bzw. `identity_manager` die Einheit bzw. Identität selbst
   erreicht, auch das Ziel selbst; er ist `ORGANISATION_CYCLE`, und nichts wird gespeichert. Von zwei gleichzeitigen
   Änderungen, die nur zusammen einen Zyklus ergeben, wird die zweite abgewiesen.
5. **Wirksame Vorgesetzte:** Die Vorgesetzte einer Identität der Art `PERSON` ist das Ziel von `identity_manager`, die
   einer Dienstidentität die Vorgesetzte ihrer wirksamen Verantwortlichen (SPEC-338 Nr. 3). Sie ist wirksam, wenn die
   Relation besteht und nicht ruht (SPEC-340), die Zielidentität vorhanden ist und weder `DELETED` noch `DISABLED` mit
   `LEFT` ist; sonst gilt die Identität als ohne wirksame Vorgesetzte. Eine Vorgesetzte unter `SECURITY_HOLD`,
   `TEMPORARY_ABSENCE` oder in `PLANNED` bleibt wirksam, entscheidet aber nicht (SPEC-310 Nr. 4).
   `OrganisationPort.get(identityId)` liefert `unitId?`, `managerId?`, `managerEffective` und `organisationVersion`;
   `OrganisationPort.identitiesWithoutManager` liefert seitenweise (SPEC-288) die Identitäten ohne wirksame Vorgesetzte,
   beides mit `organisation.read`, ohne Grund.
6. **Wer zuletzt gesetzt hat:** Jedes Setzen und Ändern der Vorgesetzten, auch bei der Anlage und aus einem Lauf einer
   führenden Quelle, schreibt in derselben Transaktion die Herkunft
   `{ identityId, kind: MANAGER, actors[] { issuer, principalId, identityId? }, runRef?, setAt }` (SPEC-341 Nr. 5). Bei
   einem Aufruf eines Principals steht genau dieser in `actors`, `identityId` die ihm zum Zeitpunkt des Setzens
   zugeordnete ([LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung)); aus einem Lauf stehen dort alle
   Beteiligten ([LH-FA-45](lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) l)) und `runRef` den
   Lauf. Das Entfernen der Vorgesetzten lässt die Herkunft bestehen, ein erneutes Setzen ersetzt sie; die Bestätigung
   einer ruhenden `identity_manager` gilt als Setzen und fügt den Bestätigenden den bestehenden `actors` hinzu (SPEC-340
   Nr. 5 c)). Die Wirkung auf die Entscheidung steht in SPEC-310 Nr. 4 c), auf schon gegebene Zustimmungen in Nr. 9 b).
7. **Löschen:** `deleteUnit` und jedes Löschen eines Objekts `org_unit` wird mit `OBJECT_REFERENCED` abgewiesen, solange
   eine Identität oder eine Untereinheit an der Einheit hängt (eingehende `identity_unit` bzw. `org_unit_parent`,
   SPEC-125); die Prüfung läuft unter dem Zähler nach Nr. 4. Die Verweise auf die Vorgesetzte (`identity_manager`) und
   auf die Verantwortliche (`identity_responsible`) hindern das Löschen ihrer Identität nicht: Dieselbe Transaktion
   entfernt beim Löschen einer Identität alle `identity_manager`-Relationen, deren Quelle oder Ziel sie ist, ihre
   `identity_unit` und ihre `identity_responsible` als Quelle oder Ziel, je entfernter Relation mit einem Audit-Ereignis
   und einem `RelationChanged.v2` (SPEC-291); die Herkunftsdatensätze der gelöschten Identität entfallen. Eine gelöschte
   Identität ist keine Vorgesetzte mehr.
8. **Kein anderer Weg:** Schreib-Commands der Objekt- und Relationsports und Regelpaket-Operationen auf `org_unit` und
   die drei Relationen sind `MANAGED_TYPE_WRITE_REJECTED` (SPEC-253 Nr. 10 d)) und werden erfasst (SPEC-341 Nr. 3);
   Regeln lesen sie (SPEC-186 Nr. 3). Namen von Einheiten sind Attributwerte und stehen in keinem Audit-Ereignis, Log,
   Trace, Ereignis oder keiner Fehlerantwort. Führende Quellen setzen Zugehörigkeit und Vorgesetzte nur über diese Use
   Cases mit der Herkunft des Laufs ([LH-FA-45](lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)
   h)); sie legen keine Einheit an.

### SPEC-338 — Identitätsart, Dienstidentität und Verantwortliche
Technische Ausführung von [LH-FA-49](lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) im IAM-Modul
`open-iam-identity`. Rollen und Zuweisungen stehen in SPEC-308 bis SPEC-315, Ports, Audit und Datensätze in SPEC-341.
1. **Art:** `kind` des Datensatzes (SPEC-224) ist `PERSON` oder `SERVICE` (geschlossene Menge, SPEC-121 Nr. 1). Sie wird
   bei der Anlage festgelegt und von keiner Operation geändert; sie ist kein Attribut des Typs `identity`, und ein
   solches Feld in einem Command der Objektports ist ein unbekanntes Attribut (`SCHEMA_VALIDATION_FAILED`).
2. **Anlage:** `IdentityPort.create(IdentityCreation { commandId, kind = PERSON, properties, entryDate?, exitDate?,
   responsibleId?, unitId?, managerId? })` legt in einer Transaktion das Objekt `identity` (über die autoritative
   Objektkomponente), den Datensatz, die Relationen, die Herkunftsdatensätze und die Audit-Ereignisse an; ein Fehler
   legt nichts an, eine Wiederholung mit derselben `commandId` liefert das erste Ergebnis. Es braucht die Berechtigung
   zum Anlegen eines Objekts `identity` (SPEC-126), für ein Datum die des Datumsbefehls (SPEC-339 Nr. 3), für
   `responsibleId` `identity.responsible.assign` und für `unitId` oder `managerId` `organisation.manage`. Eine Identität
   der Art `SERVICE` verlangt `responsibleId` (`RESPONSIBLE_INVALID`) und nimmt kein `managerId` (`MANAGER_INVALID`);
   eine Identität der Art `PERSON` nimmt kein `responsibleId` (`RESPONSIBLE_INVALID`). Die Anlage über die Objektports
   bleibt zulässig und ergibt `PERSON`, `ACTIVE`, ohne Datum, Einheit und Vorgesetzte.
3. **Verantwortliche:** Eine Dienstidentität ist über die verwaltete Relation `identity_responsible` (`identity` →
   `identity`, höchstens eine; Quelle `SERVICE`, Ziel `PERSON`) mit ihrer Verantwortlichen verbunden; der Datensatz
   trägt `responsibility { lost, lostAt? }`. Die Verantwortliche ist **wirksam**, wenn `lost` falsch ist, die
   Zielidentität vorhanden, `ACTIVE` und ohne fälligen Austritt (SPEC-339 Nr. 3) ist; sonst ist die Dienstidentität ohne
   wirksame Verantwortliche. Das gilt unter `SECURITY_HOLD`, `TEMPORARY_ABSENCE`, bei fälligem Austritt, nach Austritt,
   `DELETED` und Löschen der Verantwortlichen.
4. **Benennen:** `IdentityPort.assignResponsible(serviceId, responsibleId, expectedVersion, commandId)` verlangt
   `identity.responsible.assign`; `expectedVersion` ist die `version` des Datensatzes der Dienstidentität (SPEC-224).
   Prüfreihenfolge: Berechtigung, Existenz der Dienstidentität, erwartete Version, die Identität ist von der Art
   `SERVICE` und `responsibleId` eine im Mandanten vorhandene Identität der Art `PERSON`, die `ACTIVE` und ohne fälligen
   Austritt ist (sonst `RESPONSIBLE_INVALID`; eine fremde Identität ist von einer nicht vorhandenen nicht
   unterscheidbar). Der Erfolg ersetzt die Relation, setzt `lost` auf falsch, schreibt die Herkunft
   `{ identityId: serviceId, kind: RESPONSIBLE, actors[], setAt }` (wie SPEC-337 Nr. 6), `RESPONSIBLE_CHANGE`, den
   Entfall von Zustimmungen nach SPEC-310 Nr. 9 c) und die Outbox gemeinsam. Er erhöht wie die Anlage mit
   `responsibleId` per Compare-and-Set die `assignmentRevision` der Dienstidentität und der Verantwortlichen (SPEC-341
   Nr. 9), sodass ein gleichzeitiger Übergang der Verantwortlichen nicht an der Prüfung vorbeiläuft. Besteht für das
   Paar aus Dienstidentität und benannter Identität ein Ruheeintrag (SPEC-340 Nr. 1 d)), auch wenn inzwischen eine
   andere benannt war oder die Relation entfernt wurde, ist die Benennung die Bestätigung nach der Rückkehr: Sie
   verlangt die Bedingungen nach SPEC-340 Nr. 5 b), entfernt den Eintrag und schreibt zusätzlich `DORMANT_LINK_CHANGE`.
   Das Entfernen ohne Nachfolge gibt es nicht.
5. **Wegfall:** Der Übergang der Verantwortlichen nach `DISABLED` mit `LEFT` oder ihr Löschen setzt in derselben
   Transaktion bei jeder Dienstidentität, deren Relation auf sie zeigt, `lost` wahr und `lostAt` (ein `DELETED` folgt
   immer auf `LEFT`); beim Löschen entfällt die Relation (SPEC-337 Nr. 7). Das gilt dauerhaft: Auch nach einer Rückkehr
   ist die Dienstidentität ohne wirksame Verantwortliche, bis jemand benannt ist. Der Übergang nach `TEMPORARY_ABSENCE`
   oder `SECURITY_HOLD` speichert nichts am Datensatz der Dienstidentität; die Wirksamkeit kehrt mit der Reaktivierung
   zurück. Jeder Übergang, der eine wirksame Verantwortung unwirksam macht oder `lost` wahr setzt (etwa der Austritt
   nach einer Sperre oder Abwesenheit), auch das Löschen, schreibt je Dienstidentität in seiner Transaktion einen
   Wegfalleintrag `{ lossId, serviceIdentityId, responsibleId, occurredAt }`, `RESPONSIBLE_LOST` und das Outbox-Ereignis
   `ServiceIdentityResponsibilityLost.v1` (SPEC-343) ohne Grund; er erhöht dabei die `assignmentRevision` der
   Dienstidentität. Ein fälliger, noch nicht vollzogener Austritt erzeugt den Wegfall mit dem Übergang `EXIT_DUE`
   (SPEC-339 Nr. 5), also spätestens mit dem nächsten Lauf der Zeitsteuerung, bzw. mit einer Sicherheitssperre. Die
   Dienstidentität wird nicht selbsttätig deaktiviert; ihre Zuweisungen und Konten bleiben.
6. **Wirkung auf Zuweisungen:** Neue Zuweisungen und Verlängerungen einer Dienstidentität ohne wirksame Verantwortliche
   werden mit `IDENTITY_NOT_ASSIGNABLE` abgewiesen (SPEC-309 Nr. 3 b)), auch aus dem Regelkatalog; Entzüge bleiben
   möglich. Zugriffsanfragen folgen SPEC-310.
7. **Bericht:** `IdentityPort.serviceIdentities(filter: ALL | WITHOUT_RESPONSIBLE)` liefert `identityId`,
   `responsibleId?`, `effective` und `lostAt?`, `IdentityPort.responsibilityLosses(since?)` die Wegfalleinträge,
   seitenweise (SPEC-288) mit `identity.responsibility.read`; die Eskalation an den Security Officer ist das Ereignis
   nach Nr. 5, und die Policy des Mandanten teilt ihm die Berechtigung zu. Eine Zustellung an Personen gibt es nicht.
8. **Weitere Regeln:** Eine Dienstidentität hat keine eigene Vorgesetzte (SPEC-337 Nr. 3); verlangt eine Rolle die
   Vorgesetzte, ist es die der wirksamen Verantwortlichen (SPEC-337 Nr. 5). Sie wird nicht beurlaubt (SPEC-224 Nr. 3);
   Eintritts-, Austritts- und Wiedereintrittsdatum sind zulässig (SPEC-339). Die Rolle nennt die zulässigen Arten
   (SPEC-308 Nr. 1 e)). Funktionstrennung, Rezertifizierung und Berichte gelten für sie wie für Personen; die Berichte
   nennen Art und Verantwortliche (SPEC-312 Nr. 6, SPEC-313). Zugangsdaten, Schlüssel und Rotation sind nicht
   Gegenstand.
9. **Entscheidende Handlungen und dieselbe Person:** Ein Principal, dessen Identität `SERVICE` ist, führt keine
   entscheidende Handlung aus ([LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j)); er wird mit
   `ACCESS_DENIED` abgewiesen und der Versuch auditiert. Für die signierte Freigabe eines Regelpakets gilt
   [LH-FA-14](lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete). Eine Dienstidentität und die
   Identität der Verantwortlichen, auf die `identity_responsible` zeigt (auch während sie nicht wirksam ist), sind
   dieselbe Person (k)): Deshalb entscheidet, wer für sie verantwortlich ist, über keine Zugriffsanfrage, deren
   Antragsteller oder Begünstigter sie ist (SPEC-310 Nr. 4 c)), genehmigt für sie keine Ausnahme (SPEC-311 Nr. 4 a)),
   gibt keine Änderung einer Rolle frei, die sie trägt oder offen angefragt hat (SPEC-308 Nr. 3 d)), ordnet ihr kein
   Konto zu ([LH-FA-46](lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) d)) und
   rezertifiziert ihre Zuweisungen nicht (SPEC-312 Nr. 3), jeweils mit `FOUR_EYES_VIOLATION`; ein Principal der
   Dienstidentität legt die Vorgesetzte ihrer Verantwortlichen nicht fest (SPEC-337 Nr. 3). Wer die Verantwortung
   abgegeben hat, gilt für spätere Handlungen nicht mehr als dieselbe Person (Restrisiko THR-040).

### SPEC-339 — Datierter Eintritt, Austritt und Wiedereintritt
Technische Ausführung von [LH-FA-48](lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) im IAM-Modul
`open-iam-identity`. Übergänge und Zeitsteuerung: SPEC-224 und SPEC-226.
1. **Felder:** `entryDate`, `exitDate` und `rejoinDate` sind optionale Felder des Datensatzes (SPEC-224 Nr. 1).
   `exitDate` ist der letzte Tag. `rejoinDate` steht nur an einer Identität in `DISABLED` mit `LEFT` oder in `DELETED`.
2. **Zeitzone und Tagesbeginn:** Es gibt eine Zeitzone der Installation (`LIFECYCLE_TIME_ZONE`, SPEC-231) für Rückkehr-,
   Eintritts-, Austritts- und Wiedereintrittsdatum in allen Mandanten. Der Beginn eines Kalendertags ist sein erster
   Zeitpunkt in dieser Zeitzone (`java.time.LocalDate.atStartOfDay(zone)`), auch wenn eine Zeitumstellung Mitternacht
   überspringt oder doppelt entstehen lässt. Je Mandant steht die zuletzt erfasste Zeitzone in `iam_tenant_time_zone`
   (SPEC-341 Nr. 5); mit ihr werden die Daten des Mandanten gerechnet, und jede Transaktion liest sie dort. Weicht beim
   Start die konfigurierte Zeitzone ab, schreibt das Framework je Mandant, der nicht `DELETED` ist, auch einem
   gesperrten, in einer Transaktion dieses Mandanten `LIFECYCLE_TIME_ZONE_CHANGE` mit alter und neuer Zeitzone und den
   neuen Wert; ein schon angepasster Mandant bleibt unverändert. Scheitert ein Mandant, scheitert der Start, und der
   nächste holt die übrigen nach. Ein Mandant erhält beim Anlegen die konfigurierte Zeitzone ohne Ereignis. Die
   Instanzen einer Installation tragen dieselbe Konfiguration; weichen sie ab, setzt jeder Start den Wert seiner
   Instanz, und jeder Wechsel ist erfasst. Eine unbekannte Zeitzone ist `LIFECYCLE_CONFIGURATION_INVALID`, die erfasste
   bleibt. Eine Änderung gilt für noch nicht vollzogene Daten; ein vollzogener Übergang bleibt.
3. **Setzen, Ändern, Entfernen:** Die Befehle `SET_ENTRY_DATE`, `SET_EXIT_DATE` und `SET_REJOIN_DATE` des
   `IdentityLifecyclePort` nennen `date` (fehlt es, wird entfernt), `commandId` und die erwartete Version; ein Wert, der
   gleich dem gespeicherten ist, ändert nichts und ist kein Fehler. Ein Verstoß gegen die Bedingungen ist
   `LIFECYCLE_DATE_INVALID`, ohne Änderung.

   | Befehl | Berechtigung | Zulässiger Zustand | Bedingung des Werts |
   |---|---|---|---|
   | `SET_ENTRY_DATE` | `identity.lifecycle.activate` | jeder | ein künftiges Datum nur ohne `everActive`; nicht nach `exitDate` |
   | `SET_EXIT_DATE` | `identity.lifecycle.deactivate`; bei fälligem Austritt `identity.lifecycle.amend-due-exit` | `PLANNED`, `ACTIVE`, `DISABLED` mit `TEMPORARY_ABSENCE` oder `SECURITY_HOLD` | nicht vor `entryDate` |
   | `SET_REJOIN_DATE` | `identity.lifecycle.reactivate` | `DISABLED` mit `LEFT` oder `DELETED` | nach dem heutigen Tag |

   - a) **Fälliger Austritt:** `exitDue` heißt: `exitDate` ist gesetzt, `now` hat den Beginn des Folgetags erreicht, und
     die Identität ist weder `DISABLED` mit `LEFT` noch `DELETED`. Er ist keine gespeicherte Angabe. Ein solches Datum
     ändert oder entfernt allein, wer `identity.lifecycle.amend-due-exit` hat, die die Policy ausschließlich dem
     Security Officer zuteilt (SPEC-202 Nr. 8); es ist eine entscheidende Handlung
     ([LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j)). Andere erhalten `ACCESS_DENIED`,
     auditiert.
   - b) **Eigene Person:** Niemand setzt, ändert oder entfernt ein Eintritts-, Austritts- oder Wiedereintrittsdatum
     einer Identität der eigenen Person ([LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k)),
     auch nicht einer verantworteten Dienstidentität und nicht bei deren Anlage: `FOUR_EYES_VIOLATION`, auditiert.
   - c) **Reihenfolge:** Berechtigung (auch a)), Existenz, erwartete Version, Zustand und Wert, b). Die Befehle brauchen
     dieselbe Berechtigung wie der Übergang, den das Datum auslöst; ein zusätzliches `DEACTIVATE` gibt es dabei nicht.
4. **Sofort fällige Daten:** Setzt, ändert oder entfernt ein Befehl ein Datum so, dass die Fälligkeit dieses Datums nach
   Nr. 5 besteht, führt dieselbe Transaktion den zugehörigen zeitgesteuerten Übergang mit dem System-Auslöser aus
   (`ENTRY_DUE` bei vergangenem oder entferntem `entryDate` einer `PLANNED`-Identität, `EXIT_DUE` bei vergangenem
   `exitDate`). Unter `SECURITY_HOLD` bleibt der fällige Austritt unvollzogen.
5. **Fälligkeit und Vorrang:**
   - a) `ENTRY_DUE`: `PLANNED`, und `entryDate` fehlt oder `now` hat den Beginn dieses Tages erreicht, und nicht
     `exitDue`.
   - b) `EXIT_DUE`: `exitDue` und `ACTIVE`, `PLANNED` oder `DISABLED` mit `TEMPORARY_ABSENCE`.
   - c) `REJOIN_DUE`: `DISABLED` mit `LEFT` oder `DELETED`, `rejoinDate` gesetzt und `now` hat den Beginn dieses Tages
     erreicht.
   - d) **Vorrang des Austritts:** Ist `EXIT_DUE` fällig, entfallen `ENTRY_DUE` und `RETURN_DUE`: Eine
     `PLANNED`-Identität, deren Eintritt und Austritt fällig sind, geht in einem Übergang nach `DISABLED` mit `LEFT`,
     ohne je `ACTIVE` zu sein; es entsteht kein Konto und kein Provisionierungsauftrag. Fallen Rückkehr und Austritt auf
     denselben Beginn oder sind beim Nachholen beide fällig, gilt der Austritt.
   - e) **Löschung und Wiedereintritt:** Sind `DELETE_DUE` und `REJOIN_DUE` fällig, gilt die Reihenfolge der Fälligkeit
     (`deletionDueAt` bzw. Beginn des Tages); bei gleichem Zeitpunkt zuerst `REJOIN_DUE`, sodass nichts gelöscht wird.
     `REJOIN_DUE` nach einem vollzogenen `DELETE_DUE` wirkt am Tag; je Paar wartet allein der Auftrag auf einen noch
     laufenden Löschauftrag, ebenso bei `REACTIVATE` aus `DELETED` (SPEC-225 Nr. 3 d)), und verifiziert gelöschte Konten
     entstehen neu (SPEC-225 Nr. 6).
   - f) Die Übergänge sind idempotent (Compare-and-Set), auditiert, werden nachgeholt und ruhen in einem gesperrten
     Mandanten (SPEC-301 Nr. 6). Restrisiko: Konten Ausgetretener bleiben während der Sperre in den Zielen aktiv.
6. **Wirkung:**
   - a) **Anlage:** Eine neue Identität mit künftigem `entryDate` ist `PLANNED`, sonst `ACTIVE`. Ein vergangenes
     `exitDate` führt sie sofort nach Nr. 4 weiter.
   - b) **Erste Aktivierung** (jeder Übergang, der `everActive` wahr macht: `ENTRY_DUE`, `REACTIVATE`, `REJOIN_DUE` oder
     das Aufheben einer Sperre an einer nie eingetretenen Identität): `ACTIVE`, `everActive` wahr. In derselben
     Transaktion werden die Zuweisungen mit Beginn nicht nach `now` und Ende nach `now` `ACTIVE` (Relation,
     `ROLE_ASSIGNMENT_CHANGE`, `RoleAssignmentChanged.v1`), solche mit vergangenem Ende `ENDED` mit `EXPIRED`;
     Zuweisungen mit künftigem Beginn bleiben `SCHEDULED`. Die Aufträge folgen SPEC-225 Nr. 3.
   - c) **Austritt (`EXIT_DUE`):** wie `DEACTIVATE` mit `LEFT` (SPEC-224 Nr. 5, SPEC-225); `exitDate` bleibt
     gespeichert.
   - d) **Reaktivierung** (`REACTIVATE`, `RETURN_DUE`, `REJOIN_DUE`): `lastReactivatedAt` = `now`, `rejoinDate`
     entfällt. Aus `DISABLED` mit `LEFT` oder aus `DELETED` entfällt `exitDate`; sonst bleibt es. Der Zustand ist
     `PLANNED`, wenn `entryDate` noch künftig ist (nur ohne `everActive`). Ein Aufheben der Sicherheitssperre bei
     fälligem Austritt führt statt dessen nach `DISABLED` mit `LEFT`.
   - e) **Austritt vor dem Datum:** Ein Übergang nach `DISABLED` mit `LEFT`, den nicht das Datum auslöst und der vor der
     Fälligkeit liegt, entfernt `exitDate`.
7. **Führende Quellen:** Ein Datum aus einem Lauf
   ([LH-FA-45](lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)) geht über denselben Port mit
   der Herkunft des Laufs. Er wird mit `LIFECYCLE_DATE_INVALID` abgewiesen und im Lauf ausgewiesen, wenn er `rejoinDate`
   setzt, ein fälliges `exitDate` ändert oder entfernt, ein `exitDate` setzt, dessen Wirkungszeitpunkt vor
   `lastReactivatedAt` liegt, oder ein künftiges `entryDate` an einer Identität mit `everActive` setzt. Er reaktiviert
   nie.
8. **`PLANNED`:** Zuweisungen und Zugriffsanfragen sind möglich und wirken ab dem Eintritt (SPEC-309 Nr. 2, SPEC-310),
   die Funktionstrennung gilt schon dann (SPEC-311), die Berichte weisen die Zuweisungen als noch nicht begonnen aus
   (SPEC-313). Vor dem Eintritt gibt es weder Konto noch Provisionierungsauftrag (SPEC-225 Nr. 3).
9. **Vorab angelegte Konten und Uhrzeiten** sind nicht Gegenstand.

### SPEC-340 — Ruhende Beziehungen
Technische Ausführung des Abschnitts „Ruhende Beziehungen“ von
[LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität) in den IAM-Modulen `open-iam-identity`, `open-iam-access`
und `open-iam-governance`.
1. **Entstehen:** Der Übergang einer Identität nach `DISABLED` mit `LEFT` (jeder Weg, SPEC-224 Nr. 5 a)) schreibt in
   seiner Transaktion einen Ruheeintrag je
   - a) Relation, deren Quelle oder Ziel die Identität ist: `identity_unit`, `identity_manager` und jede nicht
     verwaltete Relation der Typmodule. Ausgenommen sind die vom System geführten Relationen `role_assignment` (SPEC-253
     Nr. 10 a)) und `account_of` (Nr. 3 e)); `identity_responsible` führt d),
   - b) Rolle, deren `owners` einen der Identität zugeordneten Principal nennen
     ([LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung); Art `ROLE_OWNER`),
   - c) nicht geschlossene Kampagne, die einen solchen Principal als Prüfenden nennt (Art `REVIEWER`),
   - d) Dienstidentität, deren `identity_responsible` auf die Identität zeigt (Art `RELATION`). Diesen Eintrag bestätigt
     allein eine erneute Benennung desselben Paars (SPEC-338 Nr. 4); `DormancyPort.confirm` weist ihn mit
     `DORMANCY_STATE_INVALID` ab. Er bleibt, wenn eine andere Verantwortliche benannt oder die Relation entfernt wird.

   Entsteht eine solche Beziehung oder Stellung, während die Identität `DISABLED` mit `LEFT` oder `DELETED` ist
   (Relation, Rollenänderung, Zuordnung eines Principals, Kampagne), schreibt ihre Transaktion den Eintrag mit: bei
   Relationen über `MutationParticipant`, bei Stellungen über `DormancyRecorder`; beim Austritt melden `open-iam-access`
   und `open-iam-governance` die Stellungen (SPEC-341 Nr. 1). Jedes Schreiben einer Beziehung oder Stellung einer
   Identität, jeder Übergang und jede Bestätigung erhöhen ihre `assignmentRevision` (SPEC-341 Nr. 9).
2. **Datensatz:**

   ```text
   DormantLink {
     tenantId, entryId, identityId, kind: RELATION | ROLE_OWNER | REVIEWER, relationTypeId?, sourceId?, targetId?,
     ref?, since, version
   }
   ```

   Die Menge `kind` ist geschlossen (SPEC-121 Nr. 1). Eine Relation ist durch Art (`relationTypeId`), Quelle und Ziel
   bestimmt, nicht durch ihre Instanzkennung; bei `ROLE_OWNER` ist `ref` die `roleId`, bei `REVIEWER` die `campaignId`.
   Je Identität und Beziehung gibt es höchstens einen Eintrag. Ein erneuter Übergang nach `LEFT` legt fehlende Einträge
   an und erhöht `version` der bestehenden.
3. **Wirkung:** Solange ein Eintrag besteht, unabhängig vom Zustand der Identität, ruht jede bestehende Beziehung mit
   diesen Merkmalen: Aus ihr folgt nichts Gewährendes, Verbote wirken weiter, und niemand handelt oder genehmigt aus
   ihr.
   - a) Das Berechtigungsmodell ([LH-FA-50](lastenheft.md#lh-fa-50--berechtigungsmodell)) wertet eine Entscheidung, die
     eine ruhende Relation erreicht, mit allen und ohne die ruhenden Relationen aus: Erlaubt ist nur, was in beiden
     Sichten erlaubt ist, verboten, was in einer verboten ist; ein unbestimmtes Attribut behandelt es nach Nr. 7 b).
   - b) Eine ruhende `identity_manager` gibt keine wirksame Vorgesetzte (SPEC-337 Nr. 5).
   - c) Ein ruhendes `ROLE_OWNER` macht den Principal nicht zum Verantwortlichen der Rolle für Entscheiden und Lesen
     (SPEC-310 Nr. 4 und Nr. 7); ein ruhendes `REVIEWER` nimmt dem Principal Entscheiden und Lesen als Prüfender
     (SPEC-312).
   - d) **Regelkatalog:** Jede Auswertung (berechnete Attribute, Validierungen, Entscheidungen, Folgeaktionen und
     Entitlements), deren Pfade eine ruhende Relation erreichen, auch über berechnete Attribute, läuft zweimal: mit
     allen Relationen und ohne die ruhenden; jede Sicht berechnet die berechneten Attribute, die sie liest und die eine
     ruhende Relation erreichen, selbst. Es gilt:
     - (1) Ein berechnetes Attribut erhält den Wert, wenn beide Sichten ihn gleich ergeben, sonst ist es unbestimmt (Nr.
       7).
     - (2) Eine Ablehnung (`REJECT`) in einer der beiden Sichten lehnt ab.
     - (3) `REQUEST_ACTION` und Entitlements gelten nur, wenn beide Sichten sie ergeben.
     - (4) Eine Entscheidung (`DECIDE`) gilt, wenn beide gleich entscheiden; sonst endet die Auswertung mit
       `EVALUATION_BASIS_DORMANT` ohne Wirkung.

     Eine Zuweisung mit Herkunft `RULE` entsteht damit nur aus einem Ergebnis, das auch ohne die ruhenden Relationen
     gilt. Endet ein Prozessschritt `EVALUATE_RULE` oder `APPLY_COMMAND` mit `EVALUATION_BASIS_DORMANT`, hat er keine
     Wirkung und wird wie jeder Schrittfehler nach der Retry-Policy der Definition wiederholt (SPEC-005); ist sie
     erschöpft, geht die Instanz nach `FAILED` (SPEC-124), und ein `DECIDE` verzweigt nie. Die Grenzen nach SPEC-043
     gelten je Durchlauf. Die generische Auswertung erfährt die ruhenden Relationen über den Vertrag
     `RestrictedRelationSource` (SPEC-341 Nr. 1 f)); den Lebenszyklus kennt sie nicht.
   - e) Aus `account_of`, der vom System geführten Beziehung zu den Zielkonten
     ([LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität)), leitet weder das Berechtigungsmodell eine
     Erlaubnis noch eine Regel eine Zuweisung oder ein Entitlement ab; ein Stand, der es tut, wird beim Veröffentlichen
     bzw. Aktivieren abgewiesen (`RULE_PACKAGE_REJECTED`). `role_assignment` endet mit dem Austritt, und die
     Verantwortung für eine Dienstidentität folgt SPEC-338 Nr. 3 und Nr. 5.
4. **Ausnahmen:** Der Übergang nach `LEFT` beendet in seiner Transaktion alle gültigen Ausnahmen der Funktionstrennung
   der Identität (SPEC-311 Nr. 4 e)); sie leben bei einer Rückkehr nicht auf, und für eine Identität in `DISABLED` mit
   `LEFT` oder in `DELETED` wird keine genehmigt.
5. **Bestätigen:** `DormancyPort.list(identityId)` (`identity.dormancy.read`) liefert die Einträge mit der Angabe, ob
   die Beziehung besteht; `DormancyPort.confirm(identityId, entries[] { entryId, expectedVersion }, commandId)` verlangt
   `identity.dormancy.confirm`.
   - a) Die Identität ist weder `DISABLED` mit `LEFT` noch `DELETED`, jeder genannte Eintrag besteht mit der erwarteten
     Version, und seine Beziehung besteht (sonst `DORMANCY_STATE_INVALID`). Die Bestätigung gilt für alle genannten
     Einträge oder keinen.
   - b) Bestätigen ist eine entscheidende Handlung
     ([LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j); sonst `ACCESS_DENIED`). Der
     Bestätigende gehört weder zur Person der Identität des Eintrags noch zu der der anderen an der Relation beteiligten
     Identität (k); sonst `FOUR_EYES_VIOLATION`), auch nicht über eine verantwortete Dienstidentität; bei
     `identity_manager` also weder zur Person der Vorgesetzten noch zu der der Untergebenen. Dieselben Bedingungen
     gelten für jede Benennung eines Paars mit Ruheeintrag nach Nr. 1 d) (SPEC-338 Nr. 4); dort ist die andere
     beteiligte Identität die Dienstidentität.
   - c) Der Erfolg entfernt die Einträge und schreibt je Eintrag `DORMANT_LINK_CHANGE`. Bei einer `identity_manager`
     gilt der Bestätigende zusätzlich zu dem, der die Vorgesetzte zuletzt gesetzt hat, als solcher: Dieselbe Transaktion
     fügt ihn den `actors` der Herkunft hinzu (SPEC-337 Nr. 6) und lässt die Zustimmungen nach SPEC-310 Nr. 9 b)
     entfallen. Sie legt außerdem über `RestrictionRecalculation` (SPEC-341 Nr. 1 g)) für jede von der Beziehung
     betroffene Auswertung die Aufgaben der Neuberechnung an ([LH-FA-03.a](#lh-fa-03a--recalculation) Nr. 1 und Nr. 2,
     Ursache `(entryId, version + 1)`) und bestimmt den Sollzustand der Identitäten an beiden Enden samt Aufträgen
     (SPEC-225 Nr. 3). Das Entstehen eines Eintrags legt dieselben Aufgaben und Aufträge mit Ursache
     `(entryId, version)` an.
   - d) Jede Abweisung ist auditiert.
6. **Ende ohne Bestätigung:** Wird die Beziehung entfernt (Relation gelöscht, Verantwortliche einer Rolle durch
   Rollenänderung entfernt), bleibt ihr Eintrag: Eine danach erneut angelegte gleiche Beziehung ruht, bis sie nach Nr. 5
   bestätigt ist, gleich wer sie anlegt. Ein Eintrag entfällt außer durch Bestätigung nur, wenn ein Objekt der Beziehung
   (die Identität, das andere Objekt, die Rolle) gelöscht oder die Kampagne geschlossen wird.
7. **Unbestimmte berechnete Attribute:** Ein berechnetes Attribut, dessen Sichten nach Nr. 3 d) abweichen, trägt den
   Wert `UndeterminedValue` (SPEC-001, SPEC-256 Nr. 2). Er ist weder ein Wert noch „nicht gesetzt“; weder `exists`,
   `isNull` noch eine Verneinung wertet ihn aus. Wer ihn liest, erteilt nichts und verweigert:
   - a) **Regelkatalog:** Ein Ausdruck, dessen Ausdrucksbaum ein unbestimmtes Attribut nennt, ist unbestimmt, ohne
     Kurzschluss: Ein davon abhängiges berechnetes Attribut ist unbestimmt, eine Validierung weist den Command und eine
     Entscheidung (`DECIDE`) die Auswertung mit `EVALUATION_BASIS_DORMANT` ab; Folgeaktionen, Entitlements und
     Zuweisungen entstehen daraus nicht.
   - b) **Berechtigungsmodell:** Eine Erlaubnisbedingung, die es nennt, trifft nicht zu, eine Verbotsbedingung trifft
     zu, gleich ob verneint oder nicht.
   - c) **Policy-Port:** Eine Anfrage an den Port trägt den `UndeterminedValue`; sein Vertrag verlangt, dass daraus
     keine Erlaubnis folgt und verweigert wird, wo die Entscheidung den Wert braucht (Contract-Fall, SPEC-078).
     Berechtigungsabfragen ([LH-FA-51](lastenheft.md#lh-fa-51--berechtigungsabfragen)) verfahren ebenso und weisen die
     Verweigerung aus.
   - d) **Zielabbildungen:** Ein Auftrag mit Sollzustand `ACTIVE`, dessen Abbildung den Wert braucht, ruft das Ziel
     nicht schreibend auf und endet dauerhaft mit `MAPPING_VIOLATION` (SPEC-139). Aufträge mit Sollzustand `DISABLED`
     oder `DELETED` laufen ohne die davon abhängigen Felder, sodass nichts erteilt und kein Entzug aufgehalten wird; die
     Drift-Prüfung vergleicht und korrigiert diese Felder nicht.
   - e) **Abfragen und typisierter Zugriff:** Das Lesen liefert den `UndeterminedValue` (REST:
     `{ "undetermined": true }`), nie ein fehlendes Feld oder `null`; die Sichtbarkeit folgt SPEC-126. Eine
     Gleichheitsauswahl (SPEC-287) über das Attribut scheitert mit `EVALUATION_BASIS_DORMANT`, wenn ein für den Aufrufer
     lesbares Objekt des Typs es unbestimmt trägt, statt unvollständig zu antworten. Der typisierte Zugriff scheitert
     für dieses Attribut mit demselben Code (SPEC-253 Nr. 5). An der Eindeutigkeit nimmt der Wert nicht teil.
   - f) **Berichte, Exporte, Ereignisse und Decision Traces** (SPEC-312, SPEC-313, SPEC-029) kennzeichnen ihn wie in e)
     und lassen ihn nicht aus.
   - g) Die Neuberechnung nach einer Änderung der ruhenden Relationen (Nr. 5 c)) oder der Beziehung selbst bestimmt den
     Wert wieder.

### SPEC-341 — Organisation, Datierung und Dienstidentitäten: Ports, Berechtigungen, Audit, Ereignisse und Datensätze
Technische Ausführung der gemeinsamen Regeln von [LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
h), [LH-FA-26](lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries),
[LH-FA-27](lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen),
[LH-FA-36](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
[LH-FA-47](lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) bis
[LH-FA-49](lastenheft.md#lh-fa-49--nicht-menschliche-identitäten).
1. **Ports und Verträge:** Die Driving Ports `IdentityPort` (Anlage, Verantwortliche, Listen), `OrganisationPort`
   (SPEC-337) und `DormancyPort` (SPEC-340) sowie `IdentityLifecyclePort` (SPEC-224) liegen in `open-iam-api`, ihre
   Umsetzung in `open-iam-identity`; Java-Aufrufer nutzen sie ohne Kotlin-spezifische Annahmen (SPEC-104). Keine Driving
   Ports sind die Verträge:
   - a) `IdentityDirectory` (lesend: Art, Zustand, `everActive`, `exitDue`, wirksame Vorgesetzte, wirksame
     Verantwortliche, Identitäten derselben Person, Ruheeinträge), implementiert von `open-iam-identity`, genutzt von
     `open-iam-access`, `open-iam-governance` und `open-iam-provisioning`;
   - b) `IdentityLifecycleParticipant` mit den Anlässen erste Aktivierung, Austritt, Sicherheitssperre, Setzen der
     Vorgesetzten und Benennen einer Verantwortlichen, implementiert von `open-iam-access` (Zuweisungen, Ausnahmen,
     Meldung der Stellungen `ROLE_OWNER`) und `open-iam-governance` (offene Anfragen und Zustimmungen, Meldung der
     Stellungen `REVIEWER`) und von `open-iam-identity` in seiner Transaktion gerufen; für das Löschen gilt allein
     `IdentityRemovalParticipant` (SPEC-314 Nr. 1);
   - c) `MutationParticipant` in `blf-api`: ein generischer Vertrag der Objektkomponente mit `lock` zu Beginn der
     Transaktion einer Objekt- oder Relationsänderung, vor ihrem ersten Lesen (hier nimmt `open-iam-identity` den
     Organisationszähler und erhöht `assignmentRevision`), `apply` vor dem Commit (Mitschreiben) und `rejected` nach
     einer Abweisung mit `MANAGED_TYPE_WRITE_REJECTED` (Audit). Er weist keine Änderung ab. Der generische Kern kennt
     die IAM-Module nicht (SPEC-061);
   - d) `DormancyRecorder`, implementiert von `open-iam-identity`: schreibt in der Transaktion des Aufrufers den
     Ruheeintrag einer Stellung, die für eine Identität in `DISABLED` mit `LEFT` oder `DELETED` entsteht (SPEC-340 Nr.
     1), und entfernt Einträge beim Löschen einer Rolle und beim Schließen einer Kampagne (SPEC-340 Nr. 6);
   - e) `AssignmentRevision`, implementiert von `open-iam-identity`: erhöht in der Transaktion des Aufrufers die Zähler
     benannter Identitäten per Compare-and-Set (Nr. 9);
   - f) `RestrictedRelationSource` in `blf-api`: ein generischer Vertrag, der der Auswertung die ruhenden Relationen
     eines Mandanten nennt, sodass sie mit und ohne diese auswertet (SPEC-340 Nr. 3), implementiert von
     `open-iam-identity`;
   - g) `RestrictionRecalculation` in `blf-api`, implementiert vom generischen Kern: legt in der Transaktion des
     Aufrufers die Neuberechnungsaufgaben einer geänderten Einschränkung einer Relation an, mit Ursache nach
     [LH-FA-03.a](#lh-fa-03a--recalculation) Nr. 1.

   `open-iam-access` und `open-iam-governance` verlangen eine Implementierung von `IdentityDirectory` und
   `AssignmentRevision`. Das Typartefakt `open-iam-identity-types` kennzeichnet den Typ `identity` als
   teilnehmerpflichtig (SPEC-253 Nr. 10 d)): Ist er registriert und fehlt eine Implementierung von `MutationParticipant`
   oder `RestrictedRelationSource`, endet der Start mit `PORT_NOT_CONFIGURED` (SPEC-101), bevor eine Anfrage angenommen
   wird; dasselbe gilt für die fehlenden Verträge der IAM-Module.
2. **Berechtigungen** (je Mandant, Deny-by-default, SPEC-126; zeitgesteuerte Übergänge brauchen keine, SPEC-226 Nr. 3):

   | Berechtigung | Wirkung | Zuteilung |
   |---|---|---|
   | `identity.lifecycle.activate` | `entryDate` setzen, ändern, entfernen | Policy des Mandanten |
   | `identity.lifecycle.deactivate` | auch `exitDate` setzen, ändern, entfernen (SPEC-224, SPEC-339) | Policy des Mandanten |
   | `identity.lifecycle.reactivate` | auch `returnDate` und `rejoinDate` | Policy des Mandanten |
   | `identity.lifecycle.amend-due-exit` | fälliges Austrittsdatum ändern oder entfernen | nur Systemrolle `security-officer` (SPEC-202 Nr. 8 und Nr. 12) |
   | `identity.exit-due.read` | die Identitäten mit `exitDue` seitenweise abrufen ([LH-FA-48](lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c), „als fällig ausgewiesen“; `IdentityPort.exitDue` liefert allein `identityId`, das Datum nur die Abfrage nach SPEC-227 Nr. 2) | Policy des Mandanten |
   | `identity.responsible.assign` | Verantwortliche benennen (SPEC-338 Nr. 4) | Policy des Mandanten |
   | `identity.responsibility.read` | Dienstidentitäten und Wegfälle abrufen | Policy des Mandanten, etwa an den Security Officer |
   | `organisation.read`, `organisation.manage` | Einheiten, Zugehörigkeit und Vorgesetzte lesen bzw. pflegen | Policy des Mandanten |
   | `identity.dormancy.read`, `identity.dormancy.confirm` | Ruheeinträge lesen bzw. bestätigen | Policy des Mandanten |

3. **Audit** (SPEC-123): Jede Änderung erzeugt in ihrer Transaktion ein Ereignis: `ORGANISATION_CHANGE` (Einheit
   anlegen, umbenennen, verschieben, löschen; Zugehörigkeit und Vorgesetzte, auch die beim Löschen entfernten),
   `RESPONSIBLE_CHANGE` (Benennen), `RESPONSIBLE_LOST` (je Wegfall, Auslöser des Übergangs), `DORMANT_LINK_CHANGE` (je
   bestätigtem Eintrag), `LIFECYCLE_CHANGE` (SPEC-227) und `LIFECYCLE_TIME_ZONE_CHANGE` (SPEC-339 Nr. 2). Ein
   abgewiesener Schreibversuch der Objekt- oder Relationsports oder eines Regelpakets auf `org_unit`, `org_unit_parent`,
   `identity_unit` oder `identity_manager` wird als `ORGANISATION_CHANGE`, auf `identity_responsible` als
   `RESPONSIBLE_CHANGE`, jeweils mit `REJECTED` und `MANAGED_TYPE_WRITE_REJECTED`, erfasst. Die Felder stehen in
   `organisation { transition, identityId?, unitId?, parentUnitId?, previousParentUnitId?, managerId?,
   previousManagerId?, responsibleId?, previousResponsibleId?, linkKind?, relationTypeId?, linkSourceId?, linkTargetId?,
   linkRef?, sourceId? }` und `zoneChange { from, to }`; sie tragen Kennungen und codierte Werte, nie Namen von
   Einheiten, Begründungen oder Inhalte einer Quelle. Abgewiesen und erfasst (`outcome` `REJECTED`, Code in
   `reasonCode`) werden `ACCESS_DENIED`, `FOUR_EYES_VIOLATION` und die Abweisung einer entscheidenden Handlung der
   Commands dieser Ports; übrige Ablehnungen protokolliert das Log (SPEC-128).
4. **Ereignisse:** Änderungen an Einheiten und Relationen erzeugen `ObjectChanged.v2` bzw. `RelationChanged.v2` der
   Objektkomponente (SPEC-020, SPEC-291), Änderungen des Lebenszyklus `IdentityLifecycleChanged.v1` (SPEC-228), ein
   Wegfall `ServiceIdentityResponsibilityLost.v1` (SPEC-343).
5. **Datensätze** im Grundschema von `open-iam-identity` (SPEC-256 Nr. 1), Präfix `iam_`, `tenant_id` an erster Stelle:

   | Tabelle | Schlüssel nach `tenant_id` | Eindeutigkeit und Indizes |
   |---|---|---|
   | `iam_identity_lifecycle` | `identity_id` | Indizes `(state, entry_date)`, `(state, exit_date)`, `(state, return_date)`, `(state, rejoin_date)`, `(state, deletion_due_at)` |
   | `iam_assignment_revision` | `identity_id` | — |
   | `iam_org_revision` | — | eine Zeile je Mandant |
   | `iam_appointment_provenance` | `identity_id`, `kind` | — |
   | `iam_dormant_link` | `entry_id` | eindeutig `(identity_id, link_key)` mit `link_key` als kanonischer Darstellung von Art, Relationstyp, Quelle, Ziel bzw. `ref`; Index `link_key` |
   | `iam_responsibility_loss` | `loss_id` | Indizes `service_identity_id`, `occurred_at` |
   | `iam_tenant_time_zone` | — | eine Zeile je Mandant |

   Der Persistenzadapter belegt mit `make contract-test` (SPEC-078): Von zwei gleichzeitigen Änderungen, die zusammen
   einen Zyklus ergäben, gelingt höchstens eine; ein Austritt der Verantwortlichen und eine gleichzeitige Zuweisung an
   ihre Dienstidentität ergeben nie eine Zuweisung nach dem Wegfall; ein Austritt und eine gleichzeitig angelegte
   Relation ergeben einen Ruheeintrag; ein Austritt und eine gleichzeitige Bestätigung lassen keine Identität in `LEFT`
   ohne Eintrag zurück; eine Zustimmung und gleichzeitig die Sicherheitssperre des Zustimmenden oder das Setzen der
   Vorgesetzten durch ihn ergeben nie eine gezählte Zustimmung; eine Benennung und gleichzeitig die Sperre der
   Verantwortlichen ergeben eine Abweisung oder einen Wegfalleintrag.
6. **Mandant:** Jeder Datensatz gehört genau einem Mandanten, jeder Port trägt den Mandantenkontext (SPEC-300 Nr. 3),
   ein Datensatz oder Verweisziel eines anderen Mandanten verhält sich wie nicht vorhanden (SPEC-300 Nr. 6). Beim
   Löschen eines Mandanten entfallen sie (SPEC-301 Nr. 5 b)).
7. **Löschen und Datenschutz:** Das Löschen einer Identität entfernt ihren Datensatz, ihre Relationen nach SPEC-337 Nr.
   7, ihre Herkunftsdatensätze, ihre Ruheeinträge und die Wegfalleinträge mit ihr als Dienstidentität; wo sie
   Verantwortliche war, bleiben nur ihre Kennung im Wegfalleintrag und `lost` an der Dienstidentität.
   Herkunftsdatensätze tragen wie Audit-Ereignisse den handelnden Principal. Fehlerantworten, Logs und Ereignisse nennen
   keine Namen, Daten oder Gründe.
8. **Restore:** Die Datensätze werden mit der Datenhaltung gesichert und wiederhergestellt. Beim erneuten Anwenden der
   Löschung einer Organisationseinheit nach dem Löschprotokoll entfernt das Framework die noch auf sie zeigenden
   `identity_unit` und `org_unit_parent`, eine so verwaiste Untereinheit wird Wurzel. Eine nach dem Stand der Sicherung
   bestätigte Beziehung ruht danach wieder (fail-closed); eine nach der Sicherung entfernte Verantwortliche oder
   Vorgesetzte lebt wieder auf (Restrisiko, SPEC-226 Nr. 6). Das Löschprotokoll entfernt gelöschte Identitäten erneut
   nach Nr. 7.
9. **Serialisierung je Identität:** `assignmentRevision` erhöhen per Compare-and-Set: jeder Übergang des Lebenszyklus
   der Identität, ihre Löschung, jedes Schreiben einer Beziehung oder Stellung und jede Bestätigung (die Identitäten
   beider Enden), `setManager` (die Identität und jede Dienstidentität, deren Verantwortliche sie ist), das Benennen und
   die Anlage mit Verantwortlicher (Dienstidentität und Verantwortliche), `APPROVE` und `REJECT` einer Anfrage
   (Begünstigte, bei einer Dienstidentität auch ihre Verantwortliche, und die Identität des Entscheidenden), die
   Zuweisungen und Ausnahmen (SPEC-309 Nr. 3 a)). Mehrere Zähler werden aufsteigend nach `identityId` erhöht; wer
   unterliegt, liest neu und wiederholt alle Prüfungen.

### SPEC-344 — Organisation, Datierung und Dienstidentitäten: E2E-Szenarien und Gates
Technische Ausführung von
[LH-QA-38](lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten)
für Organisation, Datierung und Dienstidentitäten
([LH-FA-47](lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) bis
[LH-FA-49](lastenheft.md#lh-fa-49--nicht-menschliche-identitäten)). Die Szenarien sind IAM-spezifische Anwendungs- und
Adapter-E2E (SPEC-090). Jedes läuft mit denselben Fixtures in der Basiskomposition und in jeder weiteren Komposition der
Referenzanwendung (SPEC-121 Nr. 3), mit fixierter und vom Test gesetzter Uhr (SPEC-084, SPEC-226 Nr. 4), ohne reale
Wartezeit und gegen das Fake-Zielsystem mit Effektjournal (SPEC-205). Jedes prüft Zustände, Audit, Ereignisse und
Zielzustand.

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| IDN-E2E-001 | Baum aus zwei Einheiten, Identität I mit Vorgesetzter V, Rolle mit `approvedBy = MANAGER`; die Policy erlaubt V `access.request.approve`; Antrag für I, V stimmt zu | `EXECUTED`; Einheit, Vorgesetzte, Antrag und Zustimmung im Audit nur mit Kennungen; ein Name der Einheit nie in Audit, Log, Ereignis |
| IDN-E2E-002 | Zyklen, Mandant und Löschen: Einheit unter ihre Untereinheit, Identität als eigene Vorgesetzte, Untergebene als Vorgesetzte, zwei gleichzeitige Änderungen, die zusammen einen Zyklus ergeben; Verweis auf Einheit und Identität eines anderen Mandanten; Einheit mit Untereinheit löschen, danach ohne sie; Identität löschen, die Vorgesetzte ist; zwei Einheiten ohne übergeordnete mit je einer Untereinheit, danach eine Wurzel unter die andere | `ORGANISATION_CYCLE` (bei den gleichzeitigen genau eine); `RELATION_INVALID` wie nicht vorhanden; erstes Löschen `OBJECT_REFERENCED`, zweites erfolgreich; die gelöschte Identität ist keine Vorgesetzte mehr, je entfernter Relation ein Ereignis, Identitäten ohne wirksame Vorgesetzte ausgewiesen; beides bei den Wurzeln zulässig |
| IDN-E2E-003 | Genehmigerangaben: Rollen mit `OWNERS`, `MANAGER` und `OWNERS_AND_MANAGER`; ein Principal, der Vorgesetzte und verantwortlich ist, stimmt zweimal zu, danach ein zweiter Verantwortlicher; Rollenänderung der Angabe ohne zweite Person; `requiredApprovers` 1 bei `OWNERS_AND_MANAGER` und 2 bei `MANAGER` | Zweite Zustimmung desselben `FOUR_EYES_VIOLATION`, er zählt einmal, erst die zweite Person genehmigt; die Änderung wirkt erst nach der Freigabe; `ROLE_DEFINITION_INVALID` |
| IDN-E2E-004 | Offene Anfrage, die die Vorgesetzte verlangt: Wechsel der Vorgesetzten; Austritt der Vorgesetzten; Antrag für eine Identität ohne wirksame Vorgesetzte; Verfall | Nach dem Wechsel entscheidet nur die neue; nach dem Austritt bleibt die Anfrage `REQUESTED` und die Identität ist ausgewiesen; `MANAGER_MISSING` ohne Anfrage; Verfall nach der Frist |
| IDN-E2E-005 | Abgewiesene Entscheidungen: Vorgesetzte ohne Erlaubnis, frühere Vorgesetzte, Vorgesetzte als Antragstellerin, Verantwortlicher bei `MANAGER`, Vorgesetzte nicht `ACTIVE`; A hat die Vorgesetzte von I gesetzt, ein zweiter Principal derselben Person; bei J stammt sie aus einem Lauf, den B angefordert und C freigegeben hat, aus einer Quelle, deren Konfiguration D geändert hat; die eigene Vorgesetzte setzen, ändern und entfernen, auch über eine verantwortete Dienstidentität; ohne `organisation.manage`; Rolle mit `OWNERS_AND_MANAGER`: A, verantwortlich und mit `organisation.manage`, stimmt zu, setzt danach M als Vorgesetzte, M stimmt zu; ebenso an einer genehmigten, noch nicht ausgeführten Anfrage und, für eine Dienstidentität, durch Benennen der Verantwortlichen nach der Zustimmung; danach setzt eine andere Person die Vorgesetzte | `ACCESS_DENIED` bzw. `FOUR_EYES_VIOLATION` ohne Zustandsänderung, jede Entscheidung auditiert; kein Wechsel an Vorgesetzten und Einheiten; die Zustimmung von A ist entfallen und auditiert, die Anfrage nicht genehmigt bzw. wieder `REQUESTED`, und sie lebt nach dem Setzen durch die andere Person nicht auf |
| IDN-E2E-006 | Eintritt und Austritt (je Ziel): Neue Identität mit künftigem Eintritts- und Austrittsdatum und Zuweisung; Uhr vor und auf den Beginn des Eintrittstags, am Austrittstag und auf den Beginn des Folgetags | Vor dem Eintritt `PLANNED`, kein Konto, kein Auftrag, Bericht „nicht begonnen“; am Eintrittstag `ACTIVE` mit verifiziertem Konto; am Austrittstag noch `ACTIVE`; danach `DISABLED`/`LEFT`; `trigger` System |
| IDN-E2E-007 | Daten: Eintritt gleich Austritt; ändern und entfernen vor Wirkung; Entfernen des Eintrittsdatums; vergangenes Austrittsdatum; Austritt vor Eintritt; künftiges Eintrittsdatum an aktiver Identität; `TEMPORARY_ABSENCE` aus `PLANNED`; unverträgliche Rolle zu R1 einer `PLANNED`-Identität; Principal ohne `identity.lifecycle.deactivate` setzt, ändert und entfernt `exitDate`, auch ein vergangenes; Sicherheitssperre einer `PLANNED`-Identität mit Zuweisung, Aufheben einmal vor und einmal nach dem Eintrittstag | Gleicher Tag zulässig, letzter Stand gilt; Entfernen macht `ACTIVE`, vergangenes Datum sofort `LEFT`; `LIFECYCLE_DATE_INVALID`, `LIFECYCLE_TRANSITION_INVALID`, `SOD_CONFLICT`, `ACCESS_DENIED` auditiert, nichts geändert; unter der Sperre und in `PLANNED` keine aktive Zuweisung und kein Konto, nach dem Aufheben nach dem Eintrittstag `ACTIVE` mit aktivierter Zuweisung, Konto und Entitlements |
| IDN-E2E-008 | Ausfall: Eintritt und Austritt einer `PLANNED`-Identität; Rückkehr und Austritt am selben Beginn; Löschfrist und Wiedereintritt in beiden Reihenfolgen und gleichzeitig; Wiederholung und zwei parallele Läufe | `LEFT` genau einmal ohne Konto und Auftrag; Austritt gilt; Reihenfolge der Fälligkeit, bei Gleichheit Wiedereintritt zuerst; je Fälligkeit eine Wirkung |
| IDN-E2E-009 | Sicherheitssperre mit fälligem Austritt (auch aus `PLANNED`), auch eine erst nach der Fälligkeit und vor dem Lauf ausgelöste: Lauf; Ändern und Entfernen des fälligen Datums durch Principal ohne `amend-due-exit`, die eigene Person und den Security Officer; Security Officer hebt auf | Die Sperre gelingt, sie bleibt, `exitDue` ausgewiesen; Aufheben führt nach `LEFT` ohne aktives Konto; `ACCESS_DENIED` bzw. `FOUR_EYES_VIOLATION` auditiert |
| IDN-E2E-010 | Eigene Person: Datum der eigenen Identität und der verantworteten Dienstidentität über einen zweiten Principal setzen, ändern, entfernen; Lauf entfernt ein fälliges Austrittsdatum | Abgewiesen und auditiert; unverändert; der Lauf weist den Fall aus |
| IDN-E2E-011 | Wiedereintritt (je Ziel mit Löschen): zwei ausgetretene Identitäten mit `rejoinDate` vor und nach der Löschfrist; Quelle liefert danach das alte Austrittsdatum; `rejoinDate` an `ACTIVE`, `PLANNED`, `TEMPORARY_ABSENCE`, `SECURITY_HOLD`, nicht künftig, ohne Berechtigung; Quelle liefert für eine ausgetretene, früher aktive Identität ein künftiges Eintrittsdatum; Ziel nicht erreichbar, während Löschfrist und danach Wiedereintrittsdatum fällig werden; dasselbe mit manuellem `REACTIVATE`; Löschauftrag, der dabei nach `QUARANTINED` geht | `ACTIVE` mit `SYSTEM_REJOIN_DUE`, erste mit denselben Konten, zweite nach Löschung mit neuen, keine früher entzogene Zuordnung; altes Datum und künftiges Eintrittsdatum nicht übernommen und ausgewiesen; übrige `LIFECYCLE_DATE_INVALID` bzw. `ACCESS_DENIED`; die Identität ist am Tag `ACTIVE`, andere Ziele werden provisioniert, der Auftrag des Paars wartet auf den Löschauftrag und legt danach ein neues Konto an, auch nach `REACTIVATE`; nach `QUARANTINED` aktiviert er dasselbe Konto, und der Löschauftrag lässt sich nicht wiederaufnehmen |
| IDN-E2E-012 | Zeitzone mit Zeitumstellung, Daten an beiden Umstellungstagen; Änderung der Zeitzone beim Start mit aktivem, gesperrtem und gelöschtem Mandanten, Fehler beim zweiten Mandanten und erneuter Start; unbekannte Zeitzone | Je Datum genau eine Wirkung zum ersten Zeitpunkt des Tages; je nicht gelöschtem Mandanten genau ein `LIFECYCLE_TIME_ZONE_CHANGE`, auch nach dem Wiederholen; `LIFECYCLE_CONFIGURATION_INVALID`, erfasste Zeitzone bleibt |
| IDN-E2E-013 | Dienstidentität S mit Verantwortlicher V, deren Vorgesetzte W, Rolle mit `identityKinds = SERVICE` und `approvedBy = MANAGER`; ein anderer Principal beantragt, W stimmt zu | `EXECUTED`; Bericht nennt Art und Verantwortliche |
| IDN-E2E-014 | Wegfall: V tritt aus; neue Zuweisung; V kehrt zurück; Neubenennung; je ein Fall V unter `SECURITY_HOLD`, `TEMPORARY_ABSENCE` und mit fälligem Austritt, V gelöscht; V unter `SECURITY_HOLD` bzw. `TEMPORARY_ABSENCE` und danach Austritt; V kehrt zurück und benennt W und danach sich selbst, entfernt ebenso über eine zwischenzeitliche Benennung durch eine andere Person | S bleibt aktiv mit Zuweisungen; Wegfall als Ereignis und Eintrag abrufbar; `IDENTITY_NOT_ASSIGNABLE` bis zur Neubenennung bzw. Rückkehr aus Sperre oder Abwesenheit; nach Austritt erst mit Neubenennung; V bleibt als Verantwortliche eingetragen; beim Austritt nach Sperre oder Abwesenheit ein zweiter Wegfall als Ereignis; die Selbstbenennung von V nach W ist `FOUR_EYES_VIOLATION`, erst eine unbeteiligte Person setzt V wieder ein |
| IDN-E2E-015 | Principal mit Dienstidentität und allen Erlaubnissen: Anfrage genehmigen und ablehnen, rezertifizieren, Rollenänderung freigeben, Rückführung freigeben, angehaltenen Lauf und Quellenkonfiguration freigeben, Ausnahme genehmigen, Sperre aufheben, Beziehung bestätigen, Kampagne mit ihm als Prüfendem anlegen; V (verantwortlich und Security Officer) bei einer Anfrage von und für S, Ausnahme für S, Änderung einer von S getragenen Rolle, Konto für S, Rezertifizierung einer Zuweisung von S, auch eskaliert als Security Officer; Principal von S setzt die Vorgesetzte von V | Der Principal mit Dienstidentität erhält `ACCESS_DENIED`, V `FOUR_EYES_VIOLATION`; jede Anfrage auditiert, keine Änderung |
| IDN-E2E-016 | Art: Dienstidentität beantragt oder zugewiesen auf eine Rolle mit Default, auch aus dem Regelkatalog; Art ändern; Dienstidentität ohne, mit Dienstidentität, nicht aktiver oder fremder Verantwortlicher anlegen; beurlauben | `IDENTITY_KIND_NOT_ALLOWED`, `SCHEMA_VALIDATION_FAILED`, `RESPONSIBLE_INVALID`, `LIFECYCLE_TRANSITION_INVALID`; nichts geändert |
| IDN-E2E-017 | Zwei Mandanten mit Einheiten, Vorgesetzten und Dienstidentitäten, Zugriff über die Grenze; Sperre von A über fällige Daten; Sicherung, in der ausgetretene Identitäten Wiedereintrittsdaten, eine `PLANNED`-Identität ein Eintrittsdatum, eine beurlaubte ein Rückkehrdatum und eine ein Austrittsdatum haben; danach ein Wiedereintrittsdatum entfernt, eine Einheit gelöscht, eine Beziehung bestätigt; Restore, Uhr über die Tage; in der Frist ein Datum entfernen und ein manuelles `DEACTIVATE`; Uhr auf den Ablauf der Frist | Wie nicht vorhanden; Fälligkeiten ruhen und werden nachgeholt; nach dem Restore läuft der Austritt sofort, aktivierende und löschende Übergänge erst nach der Frist in der Reihenfolge der Fälligkeit; die Identität mit entferntem Datum ist zu keinem Zeitpunkt reaktiviert; die Einheit ist wieder gelöscht, Untereinheiten sind Wurzeln; die bestätigte Beziehung ruht wieder |

- a) Jede Fixture trägt synthetische Personendaten in Identitätsattributen und Namen von Einheiten; ein Payload-Scanner
  über Audit-Ereignisse, Outbox, Logs, Telemetrie, Fehlerantworten und Berichte findet keinen Treffer, und die Daten des
  Lebenszyklus erscheinen nur nach SPEC-227 Nr. 2.
- b) Die Ergebnisse beider Kompositionen werden verglichen (`normalizedResultDigest`, SPEC-089).
- c) Gates: `make identity-e2e-embedded` und `make identity-e2e-distributed` führen die Szenarien aus,
  `make identity-e2e-report` validiert Bericht und Abdeckung. Der Bericht (JUnit XML und JSON nach SPEC-089) trägt
  `identityCoverage` (Anforderungskennung auf bestandene Szenario-IDs je Lauf) und `clock` (`FIXED`).
- d) Die Exit-Codes folgen SPEC-121 Nr. 4; ein fehlender, doppelter, nicht zugeordneter oder nicht ausführbarer
  Pflichtfall blockiert und gilt nie als bestanden, ein entfernter Pflichtfall oder Runner lässt das Gate fehlschlagen.
  Alle drei Targets sind in jedem Release Pflicht. Die Sicherheitsfälle sind `SEC-37` bis `SEC-39` (SPEC-057).

## 15. Pseudonymisierung

Technische Ausführung von [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
[LH-QA-33](lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e) im generischen BLF: Die Ports
`Pseudonymizer`, `PseudonymKeyProvider` und `PseudonymVault` liegen in `blf-api`, die Umsetzung (Verfahren, Rückführung,
Läufe) in `blf-security`, der Tresor-Adapter in `blf-persistence-postgresql` (SPEC-107). Die Modulwahl folgt aus den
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
2. **Kontext:** Der Attributkontext `AttributeContext { tenantId, typeId, attributeId }` bestimmt, in welcher
   Domäne ein Pseudonym gilt. Er enthält weder die Schema-Version noch eine Objektkennung: Dasselbe Attribut hat über
   alle Versionen und Objekte denselben Kontext, und derselbe Klartext in zwei Attributen oder zwei Mandanten führt
   zu verschiedenen Pseudonymen, auch weil jeder Mandant eigene Schlüssel hat (SPEC-236 Nr. 1).
3. **Gespeicherte Form:** Der Wert eines pseudonymisierten Attributs ist in `ObjectInstance.properties` (SPEC-001) ein
   `PseudonymizedValue { form }`, kein Text; die Form ist `D1.<keyId>.<base64url>` (`DETERMINISTIC`) bzw.
   `T1.<base64url>` (`TOKENIZED`) nach SPEC-237. Eine Eingabe ist stets Klartext: Ein Text, der wie eine Form aussieht,
   wird als Klartext pseudonymisiert; eine Form als Eingabe gibt es nicht.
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
   (SPEC-239), (c) bei `TOKENIZED` im gesiegelten Tresoreintrag (SPEC-236) und (d) im Speicher einer Gruppe des Laufs
   `REKEY_VAULT` bis zu ihrem Commit (SPEC-239 Nr. 7). Nur die Form tragen: der Objektzustand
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
   unverändert (sie sind je Schlüssel in jeder Komposition gleich); `TOKENIZED`-Formen ersetzt er je Attributkontext
   durch Platzhalter in der Reihenfolge ihres ersten Auftretens im sortierten Zustand, sodass gleiche Formen gleiche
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
     setzt. Einen Lauf, der einem Bestandsobjekt ohne Klartext Formen ergänzt, gibt es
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
     activeKeyId(tenantId, purpose), keyState(tenantId, keyId), mac(tenantId, keyId, input),
     seal(tenantId, keyId, plaintext, aad), open(tenantId, keyId, sealed, aad), randomBytes(n)
   }
   ```

   `PseudonymKeyProvider` ist der Port, über den das Framework die Schlüssel bezieht: Schlüsselmaterial verlässt die
   Verwahrung hinter dem Port nicht, das Framework ruft nur diese Operationen auf; wie die Schlüssel verwahrt sind,
   legt das Framework nicht fest. Der Schlüsselsatz gehört zu einem Mandanten: Jeder Mandant hat eigene Schlüssel
   je Zweck, und `keyId` ist je Mandant eindeutig (SPEC-300 Nr. 4).
   `randomBytes` liefert Zufall eines Generators der Klassen DRG.3, DRG.4, DRT.1, PTG.3
   oder NTG.1 nach AIS 20/31 (BSI TR-02102-1 Kapitel 8; Abgleich SPEC-251 Nr. 13); die Klasse weist der Betreiber für
   seine Plattform nach. `purpose` ist `MAC` oder `VAULT`; beide Zwecke nutzen verschiedene Schlüssel, und kein
   Pseudonymisierungsschlüssel ist zugleich ein Signaturschlüssel (SPEC-207). `PseudonymVault { find, get, insert,
   addRef, release }` ist der Driven Port des Tresors; jede Operation nimmt `tenantId`. Der Tresor-Adapter liegt in
   `blf-persistence-postgresql` in derselben transaktionalen Datenhaltung der Installation (SPEC-298 Nr. 2), in einem
   eigenen Schema mit eigener Datenbankrolle, die der Objektspeicher nicht besitzt; die Einträge sind je Mandant
   getrennt.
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
     `compromisedFrom` öffnet nur noch im Lauf `REKEY_VAULT` (SPEC-241 Nr. 2).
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
   `LP("open-iam/pseudonym/v1") ‖ LP(label) ‖ LP(tenantId) ‖ LP(typeId) ‖ LP(attributeId) ‖ LP(klartext)`; `label`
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
     entscheidet und die das Lesen bei einem dieser Objekte nicht erlaubt (fail-closed; das Framework fragt die Policy
     dafür je Objekt des Typs, das der Principal lesen darf, nach dem Attribut, nicht nur auf Typebene), gleich ob für
     das Attribut `HIDE`, `DENY` oder keine Festlegung gilt, ob ein Treffer besteht und ob es einen Index hat; eine
     `attributeId`, die der Typ nicht deklariert, ist nach Deny-by-default nicht lesbar und endet ebenso; (3) die
     Abfrageart nach b); (4) ein Attribut ohne Zusage nach Nr. 3 `QUERY_ATTRIBUTE_NOT_INDEXED`, danach ein `value`, der
     nicht zum Datentyp des Attributs passt, ein `cursor`, der nicht die Form einer Kennung hat, und ein `limit`
     außerhalb von SPEC-288 `SCHEMA_VALIDATION_FAILED`; (5) die Auswahl, in der ein Objekt, das der Principal nicht
     lesen darf (Objektregel), nicht erscheint. Die Treffer folgen aufsteigend nach Kennung in Seiten von höchstens
     `limit` lesbaren Treffern (SPEC-288); `nextCursor` ist die Kennung des letzten gelieferten Treffers und steht nur,
     wenn ein weiterer lesbarer Treffer folgt. Nicht lesbare Objekte zählen weder gegen `limit` noch gehen sie in den
     Cursor ein (Prüfung: `SEC-29`).
   - d) Die Eindeutigkeit (SPEC-253 Nr. 6) ist keine Auswahl und legt den Klartext nicht offen.

### SPEC-239 — Rückführung
1. **Berechtigungen** (SPEC-126, Deny-by-default; die Besetzung führt die Policy des Mandanten, SPEC-202 Nr. 9):
   `pseudonym.reidentify.request` (Anforderung und Ausführung), `pseudonym.reidentify.approve` (Freigabe) und
   `pseudonym.reidentify.target` (nur der Systemkontext der Provisionierung, Nr. 2); der Lauf `REKEY_VAULT`
   braucht sie nicht, was ihn trägt, steht in Nr. 7 a). Zusätzlich muss die Policy dem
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
     tenantId, grantId, objectRef { typeId, id }, attributeIds, purpose, requestedBy { issuer, principalId },
     approvedBy?, status, requestedAt, approvedAt?, expiresAt?, usedAt?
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
7. **Rückführung im Lauf `REKEY_VAULT`:** Dieser Lauf (SPEC-241 Nr. 2) ist der dritte berechtigte Empfänger des
   Klartexts ([LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), Rückführung). Er
   öffnet je Gruppe die Tresoreinträge des Attributkontexts im Systemkontext `issuer = "system"`,
   `principalId = "pseudonymization-run"`, hält den Klartext nur im Speicher der Gruppe bis zu ihrem Commit und gibt ihn
   an keine Stelle aus; er siegelt ihn nur neu (SPEC-241 Nr. 2 b)).
   - a) Getragen ist der Lauf von dem über den Port `PseudonymKeyProvider` gemeldeten Wechsel des Schlüssels
     (SPEC-241 Nr. 2 a) und Nr. 3); eine Freigabe je Objekt nach Nr. 3 und die Berechtigungen nach Nr. 1 braucht der
     Lauf nicht, und kein anderer Lauf öffnet einen Tresoreintrag.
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
     das Ereignis `PSEUDONYMIZATION_RUN` am Anfang und der Fortschritt `processed` den Auftrag aus (SPEC-241 Nr. 2 c)).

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
   2) entfernt sie. Die Vernichtung wirkt auf alle Pseudonyme des Schlüssels, nicht auf eine Person; die Löschung einer
   Person bleibt das Löschen ihres Objekts (Nr. 1). Ob die Wirkung eine Anonymisierung im Sinn des Datenschutzrechts
   ist, ordnet der Datenschutzbeauftragte des Auftraggebers ein
   ([LH-RB-12](lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)). Vor der Vernichtung eines `MAC`- oder
   `VAULT`-Schlüssels, unter dem `TOKENIZED`-Einträge liegen, die erhalten bleiben sollen, schließt der Lauf nach
   SPEC-241 Nr. 2 ab; sonst werden diese Einträge unlesbar bzw. nicht mehr per Suchschlüssel auffindbar (`equalityForms`
   liefert keine Form, ein erneutes Pseudonymisieren desselben Klartexts legt einen neuen Eintrag an).
4. **Audit-Kette:** Die Audit-Ereignisse tragen weder Klartext noch Pseudonym (SPEC-123); die Vernichtung eines
   Pseudonymisierungsschlüssels ändert deshalb weder ein Ereignis noch einen Hash noch einen Prüfpunkt, und die
   Prüfoperation (SPEC-222 Nr. 4) besteht danach unverändert. Die Signaturschlüssel der Prüfpunkte sind von den
   Pseudonymisierungsschlüsseln getrennt (SPEC-236 Nr. 1) und werden beim Löschen eines Mandanten nicht mit ihnen
   vernichtet (SPEC-301 Nr. 5 e)).
5. **Nicht Gegenstand:** Sicherungskopien der Datenhaltung und bereits zugestellte Ereignisse (SPEC-125,
   [LH-FA-02](lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)); sie tragen nur Formen und gesiegelte
   Tresoreinträge.

### SPEC-241 — Schlüsselwechsel und Läufe der Pseudonymisierung
1. **Änderung der Deklaration:** Ändert ein neues Release die Eigenschaft `pseudonymization` eines Attributs, etwa von
   `NONE` auf `DETERMINISTIC` oder `TOKENIZED` oder von `TOKENIZED` auf `DETERMINISTIC`, ändert das Framework beim Start
   keinen Bestandswert, führt keinen Lauf dafür aus und verlangt keine Freigabe; der Vergleich der beiden Snapshots
   (SPEC-255 Nr. 3) weist die Änderung als inkompatibel aus. Die Eigenschaft gilt für Werte, die ab dem Start des
   Release gebildet werden (SPEC-235 Nr. 1); einen Bestand umzustellen ist nicht Sache des Frameworks
   ([LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) b)). Der Klartext eines stabilen
   Pseudonyms ist nicht rekonstruierbar.
2. **Lauf:**

   ```text
   PseudonymizationRun {
     tenantId, runId, kind, typeId, attributeId, status, processed, total, cursor, startedAt
   }
   ```

   `PseudonymizationRun` mit `kind` `REKEY_VAULT` (Wechsel der Tresorschlüssel) und `PURGE_KEY_FORMS` (Entfernen der
   Gleichheitsformen eines vernichteten `MAC`-Schlüssels, je `DETERMINISTIC`-Attribut ein Lauf) und `status` `PENDING`,
   `RUNNING`, `COMPLETED`, `QUARANTINED`.
   - a) Der Lauf entsteht bei der Meldung eines Schlüsselwechsels über den Port `PseudonymKeyProvider`
     (`REKEY_VAULT`) und bei der Meldung `DESTROYED` eines `MAC`-Schlüssels (`PURGE_KEY_FORMS`) und verarbeitet Objekte
     aufsteigend nach Kennung in Gruppen von `PSEUDONYM_REKEY_BATCH_SIZE` (SPEC-248), je Gruppe in einer Transaktion;
     Wiederholung, Lease, Fencing und Wiederaufnahme aus der Quarantäne wie bei den Recalculation-Aufträgen (SPEC-213,
     SPEC-004).
   - b) `REKEY_VAULT` öffnet jeden Eintrag mit dem alten Schlüssel (SPEC-239 Nr. 7), siegelt ihn mit dem aktiven
     `VAULT`-Schlüssel neu und berechnet den Suchschlüssel mit dem aktiven `MAC`-Schlüssel, ohne den Objektzustand zu
     berühren; er darf den Schlüssel öffnen, der `revokedAt` oder `compromisedFrom` trägt (SPEC-236 Nr. 3).
     `PURGE_KEY_FORMS` löscht die Gleichheitsformen des vernichteten Schlüssels und berührt weder den Objektzustand noch
     eine Form unter einem anderen Schlüssel.
   - c) Ein Lauf ist idempotent; sein Fortschritt (`processed`, `total`) ist abfragbar (SPEC-252), und er wird als
     `PSEUDONYMIZATION_RUN` am Anfang und am Ende erfasst (Anzahl, keine Werte).
3. **Wechsel des Schlüssels:** Wird über den Port ein neuer `MAC`-Schlüssel eingeführt, bildet das Framework ab der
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
IAM-spezifisch ist (SPEC-090), jeweils mit denselben Fixtures in der Basiskomposition und in jeder weiteren
Komposition der Referenzanwendung (SPEC-121 Nr. 3). Der Schlüsselbestand der Tests ist ein Test-Provider mit festen
Testschlüsseln, ein steuerbarer Zufallsstrom für die Token und der Port `Clock` (SPEC-226 Nr. 4), ohne reale
Wartezeit; produktive Schlüssel sind ausgeschlossen (SPEC-052). Der Payload-Scanner sucht synthetische Klartexte
(Canary) in Objektspeicher, Versionshistorie, Outbox, Aufträgen, Tresor, Exporten, Audit-Ereignissen, Logs, Spans,
Metriken, Decision Traces, Berichten und Fehlerantworten; derselbe Scanner sucht die im Lauf gebildeten Formen (`D1`
und `T1`) in Audit-Ereignissen, Logs, Spans, Metriken, Decision Traces und Fehlerantworten und findet sie dort nicht
(SPEC-235 Nr. 5, `SEC-23` (d)).

| ID | Ablauf | Verbindliches Orakel |
|---|---|---|
| PSEUDO-E2E-001 | Stabil: Attribut `DETERMINISTIC`; O1 und O2 mit gleichem Klartext, O3 mit anderem; Lesen | O1 und O2 tragen dieselbe `D1`-Form, O3 eine andere; Lesen liefert die Form; der Canary steht in keinem Speicher und keiner Ausgabe; die Formen sind in beiden Läufen bitgleich (Testschlüssel) |
| PSEUDO-E2E-002 | Rückführbar: Attribut `TOKENIZED`; O1 und O2 mit gleichem Klartext; O3 mit anderem | O1 und O2 tragen dieselbe `T1`-Form (ein Tresoreintrag, `refCount` 2), O3 eine andere; der Tresor trägt nur Chiffrat; der Canary steht nirgends im Klartext; die Gleichheitsstruktur ist in beiden Läufen gleich (SPEC-235 Nr. 6) |
| PSEUDO-E2E-003 | Validierung vor der Pseudonymisierung: Wertebereich Textlänge 1 bis 64 mit 1, 64, 0 und 65 Zeichen; fehlende Pflichtangabe | 1 und 64 gelingen; 0, 65 und fehlend `SCHEMA_VALIDATION_FAILED` mit Attributpfad ohne Wert; kein Tresoreintrag, keine Instanz, kein Ereignis |
| PSEUDO-E2E-004 | Gleichheitsauswahl über den Driving Port und `GET /v1/objects` (SPEC-238 Nr. 3, SPEC-287): O1 und O2 mit gleichem Klartext, O3 mit anderem; Teiltext, Bereich, Muster, Sortierung; dieselbe Auswahl nach einem Klartext-Attribut mit `@Indexed` und nach einem Klartext-Attribut ohne `@Indexed` und ohne `@Unique` | Die Gleichheit findet O1 und O2 und nicht O3 (beide Arten), die Antwort trägt weder Klartext noch Form; die übrigen Abfragearten `PSEUDONYM_QUERY_UNSUPPORTED`; die Auswahl legt keinen Tresoreintrag an; nach dem Attribut mit `@Indexed` liefert sie die gleichen Objekte, nach dem Attribut ohne Index `QUERY_ATTRIBUTE_NOT_INDEXED` (SPEC-292) ohne Auswahl |
| PSEUDO-E2E-005 | Regelgrenzen: Paket mit `exists` und `eq` desselben Attributs; Paket mit `concat`, `lower`, Vergleich mit Literal und berechnetem Attribut aus einem pseudonymisierten Attribut; zwei `D1`-Werte ohne gemeinsamen lesbaren Schlüssel; Typdeklaration mit Datentyp Zahl und mit einem `@Calculated`-Attribut als pseudonymisiert | Erstes Paket veröffentlicht und reproduzierbar ausgewertet; die übrigen `RULE_PACKAGE_REJECTED`, aktiver Snapshot unverändert; Vergleich ohne gemeinsamen lesbaren Schlüssel `EVALUATION_ERROR` ohne Mutation; die Deklarationen `TYPE_REGISTRATION_INVALID` mit Feldpfad |
| PSEUDO-E2E-006 | Rückführung auf Anforderung: A fordert an, B gibt frei, A führt aus; Selbstfreigabe durch A; Ausführung nach `expiresAt` (gesteuerte Uhr); zweite Ausführung; Principal ohne Berechtigung; stabiles Attribut; Freigabe für ein anderes Objekt oder Attribut | Der Klartext erscheint genau einmal in der Antwort der Ausführung; Selbstfreigabe `REIDENTIFICATION_DENIED`; Ablauf und Wiederholung `REIDENTIFICATION_GRANT_INVALID`; ohne Berechtigung `ACCESS_DENIED`; stabil `REIDENTIFICATION_NOT_POSSIBLE`; je Phase ein `REIDENTIFICATION`-Ereignis ohne Klartext und ohne Pseudonym, bei Ablehnung mit `REJECTED` |
| PSEUDO-E2E-007 | Rückführung durch einen Auftrag (Fake-Zielsystem mit Effektjournal, SPEC-205): Abbildung nennt das Attribut; Abbildung nennt es nicht; Attribut `DETERMINISTIC`; Policy verweigert `pseudonym.reidentify.target`; Tresor nicht verfügbar | Das Journal enthält den Klartext genau in den Zielaufrufen des Auftrags und nirgends sonst; Auftrag, Nachweis, Audit, Logs tragen ihn nicht; ein Ereignis `REIDENTIFICATION` mit `TARGET_APPLY` je Versuch; die drei Verstöße `QUARANTINED` mit `MAPPING_VIOLATION` ohne Zielaufruf; Tresorausfall `RETRYABLE` ohne Zielwirkung |
| PSEUDO-E2E-008 | Löschen und Vernichten: ein Token von O1 und O2; O1 löschen; O2 löschen; Vernichtung eines `MAC`-Schlüssels mit `D1`-Formen; Prüfoperation der Audit-Kette | Nach O1 bleibt der Eintrag (`refCount` 1), nach O2 ist er entfernt; der Scanner findet nichts im Tresor; unter dem vernichteten Schlüssel liefert `equalityForms` nichts und die Formen sind nicht bestätigbar; die Prüfung der Kette besteht ohne Befund |
| PSEUDO-E2E-009 | Schlüsselwechsel: stabil (neuer `MAC`-Schlüssel, weiteres Objekt mit gleichem Klartext); rückführbar (`REKEY_VAULT` über 501 Objekte, jedes mit einem Wert und einem eigenen Klartext, also einem Tresoreintrag je Objekt, mit `PSEUDONYM_REKEY_BATCH_SIZE` 500, SPEC-248, also zwei Gruppen; Abfrage und Rückführung vor dem Lauf, nach dem Commit der ersten Gruppe und nach `COMPLETED`; alten Schlüssel nach `COMPLETED` vernichten) | Stabil: neue Form unter der neuen `keyId`, `equalityForms` findet beide; rückführbar: Objektzustand unverändert, Ergebnisse vor, während und nach dem Lauf gleich, Rückführung nach der Vernichtung des alten Schlüssels gelingt; Fortschritt abfragbar; mit `COMPLETED` genau ein Ereignis `REIDENTIFICATION` mit `phase = MIGRATION` und `objectCount` 501, ohne Klartext und ohne Pseudonym (SPEC-239 Nr. 7 b)) |
| PSEUDO-E2E-010 | Änderung der Deklaration: ein Attribut mit Bestandsobjekten im Klartext (ein Objekt mit mehreren Versionen, ein wartender Auftrag); neues Release des Typmoduls mit `@Pseudonymized(TOKENIZED)` am Attribut; Start des Frameworks mit diesem Release; danach Vergleich der beiden Snapshots und ein neu angelegtes Objekt | Der Start ändert keinen Bestandswert (Objekte, Versionen, Ereignisse und Aufträge unverändert, `version` unverändert), führt keinen `PseudonymizationRun` aus und verlangt keine Freigabe; der Vergleich weist die Änderung von `pseudonymization` als inkompatibel aus; das neu angelegte Objekt trägt die Form (`T1`), der Canary steht dort nirgends |
| PSEUDO-E2E-011 | Ausfall des Zusatzwissens: Provider und Tresor nicht verfügbar bzw. kein aktiver Schlüssel; Siegelungsgrenze erreicht | Mutation `PSEUDONYMIZATION_UNAVAILABLE`; kein Objekt, kein Tresoreintrag, kein Ereignis, kein Klartext in Log oder Fehlerantwort; nach Wiederherstellung gelingt dieselbe Mutation |
| PSEUDO-E2E-012 | Restore: Objekt nach der Sicherung löschen; Restore; Wiederanwendung des Löschprotokolls (SPEC-222 Nr. 5); ein Schlüssel nach der Sicherung vernichtet | Objekt, Versionen und Tresoreinträge sind nach der Wiederanwendung und vor der Annahme von Schreibzugriffen entfernt; der Scanner findet nichts; die Prüfung der Kette meldet nur die ausgewiesene Lücke |
| PSEUDO-E2E-013 | Parität und Export: dieselbe Befehlsfolge in beiden Läufen, kanonischer Zustand und Berichte | Der kanonische Zustand stimmt nach SPEC-235 Nr. 6 überein; Berichte, Exporte und Replays tragen nur Formen |
| PSEUDO-E2E-014 | Gleichheit und Eindeutigkeit über einen Schlüsselwechsel (stabil): Attribut `DETERMINISTIC` mit `@Unique` und eines ohne; O1 je mit Klartext K unter Schlüssel S1; S2 über den Port eingeführt; ein weiteres Objekt mit K; zwei gleichzeitige Anlagen mit K nach der Einführung; zwei gleichzeitige Anlagen mit einem neuen Klartext, eine mit einem Schlüsselbestand ohne S2, eine mit S2 (gesteuerter Test-Provider); O3 mit K im Attribut ohne `@Unique`, Gleichheitsauswahl und Regel `eq` zwischen O1 und O3; danach S1 vernichten | Das weitere Objekt `UNIQUENESS_VIOLATED`; die beiden gleichzeitigen Anlagen mit K je `UNIQUENESS_VIOLATED`; von den gleichzeitigen Anlagen mit dem neuen Klartext gelingt genau eine, die andere `UNIQUENESS_VIOLATED` aus dem Index der Formtabelle; O3 trägt im Objektzustand die Form unter S2 und Gleichheitsformen unter S1 und S2, O1 nur unter S1; die Auswahl findet O1 und O3, `eq` ist wahr; nach der Vernichtung endet `PURGE_KEY_FORMS` mit `COMPLETED`, keine Zeile unter S1 bleibt, die Auswahl findet nur O3, `eq` ist `EVALUATION_ERROR`, und ein Objekt mit K im Attribut mit `@Unique` wird angenommen; der Canary steht nirgends |
| PSEUDO-E2E-015 | Widerruf und Kompromittierung eines `MAC`-Schlüssels (stabil): Attribut `DETERMINISTIC` mit `@Unique`; O1 mit Klartext K unter S1; S2 eingeführt; S1 über den Port widerrufen (`revokedAt`); ein weiteres Objekt mit K, Gleichheitsauswahl nach K und Regel `eq` zwischen O1 und einem Objekt mit K im Attribut ohne `@Unique`; dasselbe mit S1 als kompromittiert gemeldet (`compromisedFrom`); der Test-Provider nennt danach S1 als aktiven Schlüssel | Nach Widerruf und nach Kompromittierung: das weitere Objekt `UNIQUENESS_VIOLATED`, die Auswahl findet O1, `eq` ist wahr (SPEC-236 Nr. 3 a)); neue Formen im Objektzustand stehen unter S2, die Gleichheitsformen unter S1 und S2; je Änderung ein Ereignis `PSEUDONYM_KEY_CHANGE` mit `REVOKED` bzw. `COMPROMISED`; nennt der Provider S1 als aktiv, endet eine Mutation mit `PSEUDONYMIZATION_UNAVAILABLE` ohne Teilzustand (SPEC-236 Nr. 5); der Canary steht nirgends |

Gates: `make pseudonymization-e2e-embedded` und `make pseudonymization-e2e-distributed` führen die Szenarien aus;
`make pseudonymization-e2e-report` validiert Bericht und Abdeckung. Der Bericht (JUnit XML und JSON nach SPEC-089) trägt
zusätzlich `pseudonymizationCoverage` (Abbildung Lauf `embedded` bzw. `distributed` auf die bestandenen Szenario-IDs)
und `keySource` (`TEST_KEYS`). Die Exit-Codes folgen SPEC-121 Nr. 4; ein fehlender, doppelter, nicht zugeordneter oder
nicht ausführbarer Pflichtfall blockiert und gilt nie als bestanden, ein entfernter Pflichtfall lässt das Gate
fehlschlagen (SPEC-155 Nr. 1). Beide Läufe sind in jedem Release Pflicht (SPEC-121 Nr. 3). Die Szenarioklasse folgt
SPEC-175. Die
Sicherheitsfälle sind `SEC-23` bis `SEC-25` (SPEC-057).

## 16. Abgleich mit DSGVO, BSI-Bausteinen und BSI TR-02102

Technische Ausführung des Nachweises von [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben). Der
Abgleich ist eine Zuordnung, keine Konformitätsbehauptung (Gegenstand und Grenzen:
[LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), Out-of-Scope); maßgeblich sind die Fassungen
nach [LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) b). Der Abgleich ist Teil des
Release-Nachweises ([LH-QA-26](lastenheft.md#lh-qa-26--wartbarkeit-iam-publikations--und-kompatibilitätsqualität)).

### SPEC-250 — Abgleich mit der DSGVO und den BSI-Bausteinen
**Gelesene Quellen:** Das IT-Grundschutz-Kompendium, **Edition 2023**, mit den Bausteinen ORP.4 Identitäts- und
Berechtigungsmanagement, OPS.1.1.5 Protokollierung und CON.2 Datenschutz, vollständig gelesen. Die
Datenschutz-Grundverordnung (Verordnung (EU) 2016/679, ABl. L 119 vom 4.5.2016, S. 1) mit Art. 4 Nr. 5, Art. 5,
Art. 17, Art. 25 und Art. 32 im Wortlaut der amtlichen deutschen Fassung, einschließlich der Berichtigungen ABl. L 314
vom 22.11.2016, S. 72, ABl. L 127 vom 23.5.2018, S. 2 (sie ändert Art. 25 Abs. 1 und Abs. 2 und Art. 32 Abs. 1) und
ABl. L 74 vom 4.3.2021, S. 35 (konsolidierte Fassung 02016R0679-20160504). Die Tabelle gibt die Artikel sinngemäß
wieder, nicht wörtlich. Das Standard-Datenschutzmodell, auf das CON.2 verweist, ist nicht gelesen.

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
| DSGVO Art. 4 Nr. 5, Bedingung: die zusätzlichen Informationen unterliegen technischen und organisatorischen Maßnahmen, die gewährleisten, dass die personenbezogenen Daten nicht einer identifizierten oder identifizierbaren natürlichen Person zugewiesen werden | SPEC-239 Nr. 1 und Nr. 3, SPEC-240, SPEC-241, SPEC-246 | teilweise | Technisch: Rückführung nur berechtigt, mit Freigabe durch einen zweiten Principal und auditiert, Siegelung des Tresors, Vernichtung von Schlüsseln. Organisatorisch: Verwahrung, Zugriffsregelung und Kompromittierungsmeldung der Schlüssel liegen beim Betreiber (SPEC-202 Nr. 9) |
| DSGVO Art. 5 Abs. 1 lit. c, Datenminimierung: dem Zweck angemessen und erheblich sowie auf das für die Zwecke der Verarbeitung notwendige Maß beschränkt | SPEC-123, SPEC-128, SPEC-235 | teilweise | Audit, Logs, Traces und Metriken tragen nur Kennungen und keine Attributwerte; Pseudonymisierung je Attribut möglich. Welche Daten das Objektmodell führt, legen die Typen im Typmodul der Anwendung fest |
| DSGVO Art. 5 Abs. 1 lit. e, Speicherbegrenzung: Identifizierung nur so lange, wie es für die Zwecke erforderlich ist | SPEC-191, SPEC-192, SPEC-229, SPEC-226 Nr. 5 | teilweise | Aufbewahrungsfristen des Audit (12 Monate online, danach Archiv bis zur Frist der Installation). Die Löschfrist (SPEC-229, 90 Tage) bestimmt, wann die Zielkonten einer ausgetretenen Identität gelöscht werden (SPEC-225); die Identität und ihre Daten bleiben im System bestehen (SPEC-224), ihr Löschen ist das Löschen des Objekts (SPEC-125) auf Entscheidung des Verantwortlichen. Die fachliche Aufbewahrungsdauer der Daten legt der Auftraggeber fest |
| DSGVO Art. 5 Abs. 1 lit. f, Integrität und Vertraulichkeit: angemessene Sicherheit einschließlich Schutz vor unbefugter oder unrechtmäßiger Verarbeitung und vor unbeabsichtigtem Verlust, unbeabsichtigter Zerstörung oder Schädigung durch geeignete technische und organisatorische Maßnahmen | SPEC-126, SPEC-222, SPEC-267, SPEC-235 | teilweise | Deny-by-default, Hash-Kette des Audit mit signierten Prüfpunkten, Transportverschlüsselung nach dem TLS-Profil und Pseudonymisierung sind festgelegt; Sicherung, Verschlüsselung im Ruhezustand und Betrieb der Datenhaltung liegen beim Betreiber |
| DSGVO Art. 17 Abs. 1, unverzügliche Löschung personenbezogener Daten, sofern einer der Gründe nach lit. a bis f zutrifft | [LH-FA-02](lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), SPEC-125, SPEC-226, SPEC-240, SPEC-310 Nr. 8 | teilweise | Löschen des Objekts mit Versionshistorie, nicht abgeschlossenen Ereignissen und Aufträgen und Tresoreinträgen, Wiederanwendung nach Restore, Vernichtung von Schlüsseln; Sicherungskopien und bereits zugestellte Ereignisse sind nicht Gegenstand (SPEC-240 Nr. 5). Ob ein Löschgrund zutrifft, entscheidet der Verantwortliche |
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
| ORP.4.A2 Einrichtung, Änderung und Entzug von Berechtigungen (Basis) | SPEC-126, SPEC-308 bis SPEC-310, SPEC-224 Nr. 3, SPEC-225, SPEC-137 Nr. 8, SPEC-095, SPEC-212, SPEC-202 Nr. 8, [LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) | teilweise | Anm. 2 |
| ORP.4.A3 Dokumentation der Benutzendenkennungen und Rechteprofile (Basis) | SPEC-123, SPEC-308, SPEC-312, SPEC-313, SPEC-138 Nr. 1, SPEC-182, SPEC-183, SPEC-126, [LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) | teilweise | Anm. 3 |
| ORP.4.A4 Aufgabenverteilung und Funktionstrennung (Basis) | SPEC-311, SPEC-309 Nr. 3, SPEC-310 Nr. 4, SPEC-041, SPEC-202 Nr. 4, SPEC-224 Nr. 4, SPEC-239 Nr. 3 | teilweise | S1 (von der Institution definierte unvereinbare Aufgaben und Funktionen durch das Identitäts- und Berechtigungsmanagement trennen): Unverträgliche Rollen sind je Mandant als Regeln festlegbar und werden bei jeder Zuweisung durchgesetzt, Ausnahmen sind befristet und vom Security Officer genehmigt; dazu gelten die Vier-Augen-Regeln für Anfragen, Rollenänderungen, privilegierte Regelpakete, Sicherheitssperre und Rückführung. Welche Aufgaben unvereinbar sind, definiert die Institution; Zuordnungen im Ziel, die das System nicht verwaltet, prüft es nicht |
| ORP.4.A5 Vergabe von Zutrittsberechtigungen (Basis) | — | nicht Gegenstand | Zutritt zu Räumen und Zutrittsmittel wie Chipkarten sind physisch; das System vergibt keine Zutrittsberechtigungen (S1 bis S5) |
| ORP.4.A6 Vergabe von Zugangsberechtigungen (Basis) | SPEC-224, SPEC-225, SPEC-123, [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung) | teilweise | S1 (festlegen, welche Zugangsberechtigungen an welche Personen vergeben und entzogen werden): Der Regelkatalog legt die Zuordnungen fest, die Provisionierung setzt sie in den Zielen um und entzieht sie, jeder Ausgang ist ein Audit-Ereignis. S2 bis S4 (Ausgabe und Entzug von Zugangsmitteln wie Chipkarten dokumentieren, kompromittierte Mittel auswechseln, Schulung): nicht Gegenstand, das System gibt keine Zugangsmittel aus. S5 (bei längeren Abwesenheiten vorübergehend sperren, SOLLTE): Der Grund `TEMPORARY_ABSENCE` deaktiviert die Zielkonten und stellt sie am `returnDate` wieder her |
| ORP.4.A7 Vergabe von Zugriffsrechten (Basis) | SPEC-126, SPEC-224, SPEC-225, SPEC-123, [LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) | teilweise | S1 (festlegen, welche Zugriffsrechte an welche Personen vergeben und entzogen werden): Zugriff auf Objekte und Attribute entscheidet die Policy ausdrücklich; Zuordnungen in den Zielen folgen dem Regelkatalog. S2 und S3 (Chipkarten oder Token ausgeben und dokumentieren, Schulung): nicht Gegenstand, das System gibt keine Chipkarten oder Token aus. S4 (bei längeren Abwesenheiten vorübergehend sperren, SOLLTE): wie bei ORP.4.A6, Grund `TEMPORARY_ABSENCE` |
| ORP.4.A8 Regelung des Passwortgebrauchs (Basis) | — | nicht Gegenstand | S1 bis S14 betreffen Passwörter der Benutzenden und die Regelung ihres Gebrauchs durch die Institution; das System authentisiert über Access Tokens des Issuers und speichert und verarbeitet keine Passwörter der Zielbenutzer, auch in Active Directory setzt es keines (Out-of-Scope von [LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), [LH-FA-28](lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel), [LH-FA-29](lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) und [LH-FA-44](lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel)). Zugangsdaten technischer Konten bezieht das Framework über den Port `SecretProvider` (SPEC-095 f)); sie erscheinen in keinem Audit, Log oder Bericht (SPEC-141 Nr. 1) |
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
hinausgehende Berechtigungen nur nach Begründung und Prüfung): Zugriffsanfragen verlangen eine Begründung und die
Genehmigung eines anderen Principals (SPEC-310); eine Rolle mit `approvalRequired` (Default) ist nur so zuweisbar.
Welche Berechtigungen über den Standard hinausgehen und welche Rollen das Kennzeichen tragen, legt der Auftraggeber
fest. S4 (Berechtigungen auf Systemverzeichnisse und -dateien, SOLLTE): nicht Gegenstand,
Sache der Plattform. S5 (alle Berechtigungen über separate
administrative Rollen): Berechtigungen werden nur ausdrücklich durch die Policy des Mandanten zugeteilt,
privilegierte (`identity.lifecycle.release-hold`) nur dem Security Officer

Anm. 3: S1 (zugelassene und angelegte Kennungen, Gruppen und Rechteprofile dokumentieren): Identitäten und Zuordnungen
sind Objekte und Relationen, Regeln und Berechtigungen stehen im zentralen Katalog, Zielkonten mit externer Kennung in
den Aufträgen, jede Änderung im Audit; die Zuteilung der Berechtigungen führt die Policy des Mandanten. S2
(regelmäßig prüfen, ob die Dokumentation den tatsächlichen Stand der Rechtevergabe spiegelt): Die Drift-Prüfung
vergleicht den Zielzustand alle 24 Stunden mit dem Sollzustand und weist Abweichungen als Ereignis aus. S3 (prüfen, ob
die Rechtevergabe den Sicherheitsanforderungen und aktuellen Aufgaben entspricht): Rezertifizierungskampagnen und
Berechtigungsberichte stellen die Mittel dazu bereit (SPEC-312, SPEC-313); Häufigkeit und Anlass legt der
Auftraggeber fest, wiederkehrende Kampagnen plant das System nicht. S4 (Dokumentation vor unberechtigtem Zugriff
schützen): Lesezugriff nur mit ausdrücklicher Berechtigung, Audit nur autorisiert lesbar (SEC-04). S5 (in die
Datensicherung einbeziehen, SOLLTE): Die Daten liegen in der Datenhaltung der Installation, deren Sicherung der
Betreiber verantwortet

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
Prüfpunkten erkannt, aber nicht verhindert (Abweichung 1)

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

**Ausgewiesene Abweichungen bei den Basis-Anforderungen:** Abweichung 1 (OPS.1.1.5.A5, S5): Das System erkennt einen
Eingriff in die Audit-Datenhaltung, verhindert ihn aber nicht auf Datenbankebene; eine nur anhängende Berechtigung der
Betriebsrolle auf den Audit-Tabellen ist nicht festgelegt. Entscheidung: nicht umgesetzt, weil das
Aufbewahrungsverfahren in der Betriebsrolle Ereignisse entfernen muss und die Erkennung (SPEC-222) den Eingriff
ausweist; die Restrisiken stehen im Threat Model (THR-003).

### SPEC-251 — Abgleich der kryptographischen Festlegungen mit BSI TR-02102-1
**Gelesene Quellen:** BSI TR-02102-1 „Cryptographic Mechanisms: Recommendations and Key Lengths“, **Version 2026-01**
(Stand 23. Januar 2026), im Wortlaut gelesen: Abschnitte 1.1 (Tabelle 1.2), 1.5, 2.1, 2.3.2 (Tabelle 2.2), 3.1,
4 (Tabelle 4.1), 5.2 (Tabellen 5.1, 5.2), 5.3 (Tabellen 5.3 bis 5.5), Kapitel 8 und die Anhänge B.1 und B.3 (Tabellen
B.1 und B.3). Die Richtlinie behandelt TLS nicht (ihr Teil 1 verweist dafür auf TR-02102-2, Abschnitt 1 und Anhang C).
Tabelle 5.3 nennt EdDSA nicht, die Richtlinie nennt Ed25519 und Edwards-Kurven an keiner Stelle, und als
EC-Systemparameter empfiehlt Tabelle B.3 die Brainpool-Kurven (keine NIST-Kurve); Abschnitt 1 hält fest, dass nicht
genannte Verfahren vom BSI nicht zwingend als unsicher gelten.

BSI TR-02102-2 „Cryptographic Mechanisms: Recommendations and Key Lengths, Part 2 – Use of Transport Layer Security
(TLS)“, **Version 2026-01** (Stand 27. Januar 2026), vollständig gelesen (Abschnitte 1 bis 4, Tabellen 2 bis 14). Für
die Pfadvalidierung von X.509-Zertifikaten verweist sie auf BSI TR-02103 „X.509 Zertifikate und
Zertifizierungspfadvalidierung“, Version 1.0 (Stand 29.09.2020, die einzige Fassung), und für Vorhaben der
Bundesregierung auf BSI TR-03116-4 „Kryptographische Vorgaben für Projekte der Bundesregierung, Teil 4“ (Stand 2025,
3. Juli 2025); beide gelesen (TR-02103 Kapitel 8, TR-03116-4 Kapitel 2, 6 und 7). Die Verfahren von Sigstore sind an
cosign 3.1.4 und am Trust Root der Public-Good-Instanz festgestellt.

Ergebnis je Zeile: `konform`, `abweichend` (die Abweichung ist bewusst zugelassen, ausgewiesen und vom Security Owner
im Release-Nachweis entschieden, SPEC-202 Nr. 10) oder `nicht geregelt` (die Richtlinie trifft zu dem Verfahren keine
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
| 9 | Digests von Artefakten und Manifest (SPEC-067, SPEC-185) und Versionskennung der Schema-Snapshots (SPEC-259); Werkzeug-Artefakte des Migrationsschritts der Referenzanwendung (SPEC-282) | SHA-256 | Tabelle 4.1 | konform |
| 10 | Stabiles Pseudonym und Suchschlüssel des Tresors (SPEC-237, SPEC-243) | HMAC-SHA-256, Ausgabe 256 Bit ungekürzt | Abschnitt 5.2, Tabellen 5.1 und 5.2: HMAC mit einem Hashverfahren der Tabelle 4.1, Schlüssel mindestens 128 Bit, empfohlene Ausgabelänge mindestens 128 Bit | konform |
| 11 | Pseudonymisierungsschlüssel (SPEC-244) | 256 Bit | Tabelle 5.2: Schlüssel mindestens 128 Bit; Abschnitt 5.2: bei hohem oder langfristigem Schutzbedarf sind 256 Bit ratsam | konform |
| 12 | Siegelung des Tresors (SPEC-246) | AES-256-GCM, 96-Bit-IV, 128-Bit-Tag, höchstens 2^32 Siegelungen je Schlüssel | Abschnitt 3.1, Tabellen 3.1 und 3.2 (AES-256, GCM); Abschnitt 3.1.2: IV 96 Bit, Tag mindestens 96 Bit, IV darf unter einem Schlüssel nicht wiederholen, bei zufälligen IV höchstens 2^32 Aufrufe je Schlüssel | konform (die Grenze ist in SPEC-246 festgelegt) |
| 13 | Token und IV (SPEC-237 Nr. 6, SPEC-245) | Zufallsbits des kryptographischen Zufallszahlengenerators hinter dem Port `PseudonymKeyProvider` (`randomBytes`) | Kapitel 8 und TR-02102-2 Abschnitt 4.3: ein Generator der Klassen DRG.3, DRG.4, DRT.1, PTG.3 oder NTG.1 nach AIS 20/31; deterministische Generatoren mit Seed aus PTG.2, PTG.3 oder NTG.1; unter GNU/Linux Seed aus `/dev/random` (Tabelle 8.1); Vorbehalt bei virtualisierten Umgebungen (Abschnitte 8.3 und 8.5) | konform, soweit der Generator hinter dem Port die Zusage des Ports erfüllt: `randomBytes` liefert Zufall eines Generators dieser Klassen, und der Betreiber weist die Klasse für seine Plattform nach, einschließlich der Seed-Quelle in Containern und virtuellen Maschinen (SPEC-236 Nr. 1); das Framework verwendet keine eigene Zufallsquelle (SPEC-237 Nr. 6) |
| 14 | Versionen der Transportabsicherung (SPEC-184: TLS 1.2 als Untergrenze, TLS 1.3 bevorzugt; SPEC-267 Nr. 2) | TLS zu Zielsystemen, Issuer und REST-Adapter | TR-02102-2 Abschnitt 3.2, Tabelle 2: TLS 1.3 bis 2032+, TLS 1.2 bis 2031, TLS 1.3 bevorzugt; TLS 1.0, TLS 1.1 und SSL werden nicht empfohlen | konform; TLS 1.2 ist befristet bis Ende 2031 (SPEC-267 Nr. 9) |
| 15 | Signatur und Attestation der Release-Artefakte und SBOMs (SPEC-168, SPEC-198) | Sigstore (cosign 3.1.4) mit in-toto-Attestation; Signatur mit ephemerem Schlüssel ECDSA P-256 und SHA-256 (`ecdsa-sha2-256-nistp256`), Zertifikat von Fulcio (Kette ECDSA P-384 mit SHA-384), Transparenzlog Rekor (ECDSA P-256 bzw. Ed25519) | ECDSA Tabelle 5.5, SHA-256 und SHA-384 Tabelle 4.1, Gruppenordnung Abschnitt 5.3.3; die Kurven P-256 und P-384 und Ed25519 nennt die TR nicht (Tabelle B.3) | Hash konform; Signatur nicht geregelt wie Nr. 4 und Nr. 5 (cosign bietet keine Brainpool-Kurve an); keine Konformitätsaussage zur Kurve |
| 16 | Signatur der Maven-Artefakte (SPEC-201, SPEC-065, [LH-RB-13](lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith)) | Die veröffentlichten Dateien tragen die Signatur nach SPEC-168 (Nr. 15); eine eigene GPG/PGP-Signatur der Dateien legt die Spezifikation nicht fest. Die GPG-Signatur, mit der Cloudsmith das Index-Paket eines Maven-Repositorys mit dem Schlüssel des Repositorys signiert, ist ein Merkmal des Anbieters, keine Festlegung dieser Spezifikation | wie Nr. 15 | wie Nr. 15; die Signatur des Anbieters ist nicht Gegenstand |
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
| 28 | Verbindungen über Clients mit eigener TLS-Einstellung: Datenhaltung, JDBC-Connector, LDAPS und StartTLS, Broker, Workflow-Engine, OTLP-Export (SPEC-267 Nr. 1 (c)) | das Profil über eine Socket-Fabrik bzw. einen `SSLContext` des Frameworks (JDBC-Treiber über seine Socket-Fabrik und die Einstellung für TLS mit Prüfung, Treiber der Referenz: SPEC-282, JNDI über `java.naming.ldap.factory.socket` und `StartTlsResponse.negotiate`, OTLP-Exporter 1.68.0 über `setSslContext`); Broker und Workflow-Engine: Protokolle und Suites über die Konfiguration ihrer Clients; die Zertifikatsprüfung immer | Abschnitte 3.2 bis 3.6 | konform für Datenhaltung, JDBC-Connector, LDAPS, StartTLS und OTLP-Export (der OTLP-Exporter über OkHttp bietet nur eine Teilmenge der Suites an, keine CCM-Suite); Broker und Workflow-Engine: Protokolle und Suites konform, Gruppen und Signaturverfahren am Client nicht belegt, als Restrisiko ausgewiesen und in jedem Lauf von `SEC-17` geprüft (SPEC-267 Nr. 1 (c) b)) |
| 29 | Prüfsummendateien der Veröffentlichung (SPEC-065) | Keine Festlegung: Integrität und Herkunft der veröffentlichten Dateien sichern ihr SHA-256 im Release-Manifest (Nr. 9, SPEC-065 (b)) und die Signatur (Nr. 15, Nr. 16); Prüfsummendateien, die Werkzeuge oder das Repository neben den Dateien führen, sind kein Nachweis | — | nicht Gegenstand |

**Vollständigkeit:** Prüfgegenstand ist die Spezifikation des Release: Jede Festlegung, die ein kryptographisches
Verfahren oder einen seiner Parameter wählt (Hash, MAC, Signatur, Verschlüsselung, Schlüssellänge, Zufall,
TLS-Parameter), steht mit ihrer Kennung in der Spalte „Festlegung (Stelle)“
([LH-RB-14](lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben)). Die Prüfung ist eine Inspektion des
Security Owners vor der Freigabe (SPEC-202 Nr. 10): Er gleicht die Fundstellen einer Suche nach den Verfahrensnamen der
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
[LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich),
[LH-FA-21](lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) (für den Persistenzadapter und den Zugang zu
Ports und Vertragsfällen),
[LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) und
[LH-QA-34](lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) im generischen BLF: Dieses Kapitel
gilt dem Framework und legt Typregistrierung, Snapshot und Vergleich, die Ableitung der Schemadatei und den Zugang zu
Ports fest. Die Annotationen der Typdeklaration liegen in `blf-api`, die Typregistratur, die Ableitung der Snapshots
und ihr Vergleich in `blf-catalog`, die Ableitung der Schemadatei in `blf-persistence-postgresql` (SPEC-107). Wie eine
Anwendung ihr Schema aktuell hält, gehört zur Anwendung; die der Referenzanwendung steht in Kapitel 18.

Gegenstand der Abschnitte dieses Kapitels:

| Gegenstand | Abschnitte |
|---|---|
| Framework: Typregistratur, Snapshots, Vergleich, Ableitung der Schemadatei | SPEC-253, SPEC-254, SPEC-255, SPEC-256 |
| Framework: Zugang zu Ports, Vertragsfällen und Hilfsartefakten für einen eigenen Adapter | SPEC-299 |
| Migrationsschritt der Referenzanwendung (Werkzeuge, Pins) | SPEC-282 in Kapitel 18 |

- a) Die Defaults stehen in SPEC-259, SPEC-262 und SPEC-263, die Pins des Migrationsschritts der Referenzanwendung in
  SPEC-282, die Fehlercodes in SPEC-120 und SPEC-129.
- b) Das Format der Schemadatei und seine Quelle stehen in SPEC-256. Was keine Quelle festlegt, legt diese
  Spezifikation selbst fest.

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
   - c) Das Verbot der Reflection gilt für den Code innerhalb des Typmoduls; gelesen wird es per Reflection von der
     Typregistratur (Nr. 4).
   - d) Ein Typmodul enthält keine Regel, keinen Ausdruck und keinen Prozess: Das sind Regelpakete und
     Prozessdefinitionen ([LH-QA-01](lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
     SPEC-186).
2. **Deklaration:** Ein Objekttyp ist eine Kotlin-`data class` (Java: ein Record oder eine Klasse mit den Annotationen)
   mit `@ObjectType(id = typeId)`; jedes Konstruktorfeld ist ein Attribut mit `attributeId` (Voreinstellung: der
   Feldname; abweichend über `@Attribute(id)`). `typeId` und `attributeId` entsprechen `[a-z][a-z0-9_]*` mit höchstens
   `IDENTIFIER_MAX_LENGTH` Zeichen (SPEC-262) und sind je Typ bzw. je Installation eindeutig. Die Namen der Konstanten
   eines Attributs vom Datentyp `ENUM` (SPEC-254) entsprechen `[A-Za-z][A-Za-z0-9_]*`, weil der CHECK der Spalte sie als
   Zeichenketten in SQL führt (SPEC-256 Nr. 10); sonst endet die Registrierung mit `TYPE_REGISTRATION_INVALID` und dem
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
4. **Registrierung:** Der Bootstrap (SPEC-101) lädt die Typmodule beim Start über
   `ServiceLoader<TypeModuleProvider>` aus dem Classpath, der zur Buildzeit festgelegt ist; ein Laden von Typmodulen
   zur Laufzeit, aus Datei oder aus dem Netz und ein Nachladen von Typen gibt es nicht.
   - a) Der Provider ist die einzige Klasse eines Typmoduls mit Inhalt jenseits der Datenklassen: Er nennt nur die Liste
     der Typklassen (eine Property mit Initialisierer, keine Methode mit Rumpf).
   - b) Die Typregistratur (`blf-catalog`) liest Typdeklarationen und Annotationen dieser Klassen per Reflection
     (Kotlin- bzw. Java-Reflection); die Annotationen in `blf-api` haben die Laufzeit-Retention `RUNTIME`, ein
     Annotationsprozessor und eine Vorab-Datei gibt es nicht.
   - c) Weil ein Typmodul weder `init`-Blöcke noch Methoden mit Rumpf noch Abhängigkeiten außer den Annotationen hat,
     hat das Laden der Klassen keine Nebenwirkung; geladen werden nur Klassen aus dem festgelegten Classpath.
   - d) Die Reihenfolge der Konstruktorparameter und der Annotationen geht nicht in das Ergebnis ein, die kanonische
     Form sortiert (SPEC-255 Nr. 2).
   - e) `TypeRegistry.register` prüft Deklarationen, Referenzen und geschlossene Mengen und leitet die Snapshots ab
     (SPEC-255 Nr. 4); sie veröffentlicht nichts und liest keine Datenbank.
   - f) Ein Fehler der Deklaration, auch eine fehlende Annotation und ein nicht unterstützter Typ, endet mit
     `TYPE_REGISTRATION_INVALID` und dem Feldpfad `typeId.attributeId` ohne Wert; die Registrierung scheitert als
     Ganzes, ohne Teilzustand.
5. **Typisierter Zugriff:** Der typisierte Zugriff nutzt die Kotlin-Typen. Der Mapper der Typregistratur überträgt
   zwischen Typ und `properties: Map<String, TypedValue>` (SPEC-001); einen `UndeterminedValue` bildet er nicht auf
   `null` ab, sondern scheitert für dieses Attribut mit `EVALUATION_BASIS_DORMANT` (SPEC-340 Nr. 7 e)); diese
   Darstellung bleibt die portable Form der Ports, Ereignisse und REST-Verträge, und die REST-Verträge liefern und
   erwarten Felder gemäß Snapshot (SPEC-017, SPEC-018, SPEC-215). Die Typdeklaration ändert die Verträge nicht.
6. **Eindeutigkeit:** `@Unique` gilt je Typ und Attribut in einem Mandanten (SPEC-300 Nr. 7); ein fehlender Wert nimmt
   an ihr nicht
   teil. Die UnitOfWork prüft sie nach der Pseudonymisierung (SPEC-235 Nr. 4) über die Form des Werts, und der Index des
   Persistenzschemas (SPEC-256 Nr. 4) sichert sie gegen konkurrierende Mutationen: Ein Verstoß, den die Prüfung oder die
   Datenbank erkennt, ist `UNIQUENESS_VIOLATED` ohne Wert, ohne Instanz und ohne Ereignis. Bei `DETERMINISTIC` prüft die
   UnitOfWork die Gleichheitsformen des Werts unter allen lesbaren Schlüsseln (SPEC-235 Nr. 7) gegen die gespeicherten
   Gleichheitsformen anderer Objekte, und der eindeutige Index der Formtabelle (SPEC-256 Nr. 9) sichert sie in der
   Datenbank, auch für zwei gleichzeitige Mutationen im Moment eines Schlüsselwechsels: Solange der frühere Schlüssel
   lesbar ist, bilden beide Mutationen ihre Gleichheitsformen auch unter ihm, gleich ob ihr Schlüsselbestand den neuen
   Schlüssel schon enthält, und die zweite Einfügung derselben Form verletzt den Index.
7. **Typartefakte der IAM-Module:** Jedes IAM-Modul mit eigenen Objekttypen liefert sie als eigenes Typartefakt:
   `open-iam-identity-types` (Typen `identity` und `org_unit`), `open-iam-access-types` (Typ `role`) und
   `open-iam-provisioning-types` (Typ `account`: das verwaltete Konto einer Identität in einem Ziel). Jedes ist ein
   Typmodul nach Nr. 1, enthält nur Typdeklarationen und Annotationen, hängt nur von `blf-api` ab und registriert sich
   über `ServiceLoader<TypeModuleProvider>`; es ist nicht Teil des Moduls mit der Logik (`open-iam-identity`,
   `open-iam-access`, `open-iam-provisioning`). Die Typartefakte werden in die Anwendung in derselben Version über
   `open-iam-bom` eingebunden (SPEC-110), und die Version des Typartefakts folgt dem IAM-Release-Train (SPEC-200). Das
   Grundschema ohne Typbezug (Mandanten, Outbox, Audit, Lebenszyklus, Aufträge) ist kein Typ, sondern eine Ressource des
   Moduls (SPEC-256 Nr. 1).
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
     - (b) Ein Erweiterungsattribut ist nullbar; ein Pflichtattribut ist `TYPE_REGISTRATION_INVALID` mit Feldpfad
       ohne Wert.
     - (c) Eine doppelte `attributeId` (auch zwischen zwei Erweiterungen), ein Name ohne das Präfix, ein Attribut mit
       dem Namen eines Attributs des Frameworks (Überschreiben), eine Erweiterung eines Typs ohne `@Extensible` oder mit
       unbekannter `typeId` und `@ExtendsType` zusammen mit `@ObjectType` an derselben Klasse sind
       `TYPE_REGISTRATION_INVALID` mit Feldpfad ohne Wert.
     - (d) Attribute des Frameworks sind nicht überschreibbar, nicht änderbar und nicht entfernbar.
   - d) Dieselbe Prüfung läuft bei jeder Registrierung; ein Versionssprung des Frameworks, der den Zieltyp nicht mehr
     freigibt oder ein Attribut mit dem Namen einer Erweiterung einführt, wird bei der Registrierung fail-closed
     erkannt (`TYPE_REGISTRATION_INVALID`), im Build der Anwendung ebenso wie beim Start.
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
10. **Attribute der Typen `role`, `account` und `org_unit`:** Die Typartefakte nach Nr. 7 deklarieren für `role`,
    `account` und `org_unit` nur, was Rollenkatalog, Lebenszyklus der Identität, Organisation und Provisionierung
    brauchen ([LH-FA-38](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
    [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung),
    [LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
    [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität)); alles Weitere ist eine Erweiterung nach Nr. 8.
    - a) `role` (Attribute des Rollenkatalogs, SPEC-308): `name` (Text, Pflicht, `@Unique`, `@Size(1, 255)`),
      `description` (Text, Pflicht, `@Size(1, 1024)`), `permissions` und `owners` (Textliste, Pflicht),
      `approvalRequired` (Boolean, Pflicht), `requiredApprovers` (Ganzzahl, Pflicht, `@Range(1, 2)`), `approvedBy`
      (`enum` mit `OWNERS`, `MANAGER` und `OWNERS_AND_MANAGER`, Pflicht), `identityKinds` (Textliste, Pflicht) und
      `maxAssignmentDays` (Ganzzahl, nullbar; Untergrenze nach SPEC-308 Nr. 1 c)). Die Abbildung eines Ziels bildet die
      Berechtigungsnamen aus `permissions` auf Rollen, Gruppen oder Policies ihrer Positivliste ab (SPEC-137 Nr. 8). Die
      Zuweisung einer Rolle an eine Identität ist die Relation `role_assignment` am Typ `role` mit dem Ziel `identity`
      (`min` 0, ohne Obergrenze); sie besteht, solange die Zuweisung wirkt (SPEC-309 Nr. 1 c)), und ist eine Zuweisung
      im Sinn von SPEC-225 Nr. 1.
    - b) `account`: das verwaltete Konto einer Identität in einem Ziel, mit `targetId` (Text, Pflicht; die Zielkennung
      der Konfiguration, SPEC-093), `externalId` (Text, Pflicht; die externe Kennung nach SPEC-138 Nr. 1, bei JDBC die
      Schlüsselwerte in kanonischer Textform), `state` (`enum` mit `ACTIVE` und `DISABLED`; der zuletzt durch Lesen
      verifizierte Zustand des Kontos), `activationPending` (Boolean; nur Active Directory, SPEC-319 Nr. 6) und der
      Relation `account_of` mit dem Ziel `identity` (`min` 1, `max` 1). Je Identität und `targetId` gibt es höchstens
      ein `account`.
    - c) `account` schreibt allein die Provisioning-Komponente (SPEC-122), in der Transaktion, in der ein Auftrag
      `VERIFIED` wird: Sie legt das Objekt an, sobald das Zielobjekt verwaltet ist (SPEC-138 Nr. 8), setzt `state` nach
      dem verifizierten Zustand und entfernt das Objekt mit dem verifizierten Löschen (SPEC-225 Nr. 6). Ein Command der
      Driving Ports und eine Operation eines Regelpakets schreiben `account` nie; Regeln lesen es (SPEC-186 Nr. 3).
    - d) **Verwaltete Typen:** `role`, `account` und `org_unit` und die Relationen `role_assignment`, `account_of`,
      `org_unit_parent`, `identity_unit`, `identity_manager` und `identity_responsible` sind in der Deklaration als
      verwaltet gekennzeichnet. `identity_manager` und `identity_responsible` legen zusätzlich fest, dass sie beim
      Löschen ihres Ziels entfernt werden statt es zu verhindern (SPEC-125 b)); diese Festlegung gibt es nur an diesen
      beiden Relationen der IAM-Typartefakte. Der Typ `identity` trägt außerdem die Kennzeichnung teilnehmerpflichtig
      (SPEC-341 Nr. 1); auch sie gibt es nur an Typen der IAM-Typartefakte, sie ist keine Ergänzung am Feld (Nr. 3) und
      geht nicht in den Snapshot ein. Schreib-Commands der Objekt- und Relationsports (SPEC-017, SPEC-018, SPEC-216,
      SPEC-217), `APPLY_COMMAND` auf diese Ports und Regelpaket-Operationen werden darauf mit
      `MANAGED_TYPE_WRITE_REJECTED` ohne Mutation abgewiesen; geschrieben werden sie nur von den Use Cases des führenden
      Moduls (SPEC-308, SPEC-309, SPEC-337, SPEC-338, Provisioning-Komponente). Lesen bleibt nach SPEC-126 möglich.
    - e) `org_unit`: `name` (Text, Pflicht, `@Size(1, 255)`) mit den Relationen nach SPEC-337 Nr. 1; die Relationen von
      `identity` (`identity_unit`, `identity_manager`, `identity_responsible`) deklariert das Typartefakt am Typ
      `identity` (SPEC-337, SPEC-338). Der Typ `org_unit` ist nicht erweiterbar (Nr. 8).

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
| `enum class` | `ENUM` | `text` ohne `max_length` und in `constraints` der Tabelle der CHECK `{ name: ck_<spalte>, type: check, expression: "<spalte> IN ('<wert>', …)" }` (SPEC-256 Nr. 10): der Wert der Spalte ist der Name der Konstante, die Werte stehen aufsteigend nach der Bytefolge ihrer Namen in UTF-8; die Reihenfolge der Deklaration führt nur der Snapshot (`enumValues`), und die UnitOfWork prüft die Werteliste (Nr. 2). Eine andere Reihenfolge der Konstanten ändert die Version des Snapshots (SPEC-255 Nr. 2), nicht die Schemadatei | AH F.7 (`type: check` mit `expression`). `type: enum` und benannte Typen (`custom_types`) führt die Schemadatei nicht (SPEC-256 Nr. 1) |
| `List<String>`, `List<Long>` | `LIST` | `json` | AH Anhang C: `json` ist auf allen Dialekten vorhanden; `array` ist nicht auf allen Dialekten ein echter Typ (Anhang C), deshalb wird es nicht verwendet |
| `@Pseudonymized` an einem `String` | `TEXT` (Pseudonym) | `text` ohne `max_length`, auch bei `@Size(max)` (die Spalte trägt nur die Form, deren Länge ihr Format auf höchstens 111 Zeichen begrenzt, SPEC-263); bei `DETERMINISTIC` zusätzlich die Formtabelle (SPEC-256 Nr. 9) | SPEC-263; AH F.3 |

1. **Zulässige Ergänzungen:** `@Range` an `INTEGER` und `DECIMAL`; `@Size` an `TEXT` und `LIST`; `@Decimal` nur an
   `DECIMAL` (dort Pflicht); `@Unique` und `@Indexed` an jedem Datentyp außer `LIST`; `@Pseudonymized` nur an `TEXT`;
   `@Calculated` an jedem nullbaren Attribut außer einem pseudonymisierten. Jede andere Kombination wird mit
   `TYPE_REGISTRATION_INVALID` abgewiesen.
2. **Prüfung statt Constraint:** Wertebereich, Länge, Kardinalität und die Werteliste eines `ENUM` prüft die UnitOfWork
   am Klartext (SPEC-235 Nr. 4); das Persistenzschema leitet dafür keinen eigenen CHECK-Constraint ab, weil ein
   Constraint im neutralen Format einen SQL-Ausdruck trägt (AH F.7) und damit vom Dialekt abhängt. Ausnahme ist `ENUM`:
   Die Werteliste setzt zusätzlich die Datenbank durch, mit genau einem benannten CHECK je Spalte in `constraints` der
   Tabelle (SPEC-256 Nr. 10).
3. **Dialekt:** Die Abbildung gilt für den Dialekt des Persistenzadapters
   `blf-persistence-postgresql`, PostgreSQL; er ist eine feste Eigenschaft des Adapters und kein Parameter. Jeder
   Persistenzadapter gibt seinen Dialekt an. Ein Adapter für ein anderes Datenbankprodukt führt seinen eigenen
   Dialekt und gilt nach SPEC-298 Nr. 2, sobald er die Port-Contract-Fixtures besteht; die Tabelle der Typen je
   Dialekt führt AH Anhang C.
4. **Erweiterungsattribute:** Für ein Erweiterungsattribut (SPEC-253 Nr. 8) gelten dieselben Datentypen, Ergänzungen und
   Abbildungen wie bei jedem Attribut; seine Spalte heißt `a_<attributeId>` (also `a_x_<name>`, SPEC-256 Nr. 2).

### SPEC-255 — Snapshot-Ableitung, Version und Vergleich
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
   (SPEC-259) über die kanonische Form ohne `version`. Dieselbe Deklaration ergibt in jeder Komposition dieselbe
   Version, unabhängig von der Reihenfolge der Deklarationen im Quelltext.
3. **Vergleich zweier Snapshots:** Das Framework bietet den Vergleich zweier Snapshots desselben Typs als Funktion an.
   Sie liest weder Datenbank noch Bestand, ändert nichts und veröffentlicht nichts; sie liefert die Klassifikation
   *kompatibel* oder *inkompatibel* und die Liste der Änderungen, je Änderung Typ, Attribut oder Relation, Art der
   Änderung und Klasse. Zwei Snapshots mit gleicher `version` sind kompatibel mit leerer Liste. Was eine Anwendung mit
   dem Ergebnis tut, etwa Bestand migrieren oder die Änderung ablehnen, ist ihre Sache; das Framework migriert nichts
   und lehnt nichts ab. Die Klassifikation kennt zwei geschlossene Mengen:
   - a) *Kompatibel* sind ein neuer Typ, ein neues nullbares Attribut, eine neue Relation mit `min` 0, ein weiterer
     Wertebereich, eine größere Länge oder der Wegfall von `@Size(max)`, eine kleinere oder entfallene Mindestlänge
     `@Size(min)`, eine weitere Kardinalität (`min` nicht größer, `max` nicht kleiner), eine Erweiterung von
     `@Decimal` (`scale` wird nicht kleiner, und die Stellen vor dem Komma, `precision` − `scale`, werden nicht
     weniger), ein zusätzlicher Wert eines `ENUM`, eine andere Reihenfolge der Werte eines `ENUM` (neue Version des
     Snapshots, Schemadatei unverändert), das Hinzufügen und das Entfernen von `@Indexed` sowie das Entfernen von
     `@Unique`.
   - b) *Inkompatibel* sind die Änderung des Datentyps, ein neues Pflichtattribut, der Wechsel von nullbar zu nicht
     nullbar, ein engerer Wertebereich oder eine kleinere Länge (auch ein neues `@Size(max)` an einem Attribut ohne
     Höchstlänge, und eine größere oder neue Mindestlänge `@Size(min)`), jede andere Änderung von `@Decimal`, ein
     entferntes Attribut, ein entfernter Typ oder eine entfernte Relation, ein entfernter oder umbenannter Wert eines
     `ENUM` (ein Umbenennen ist ein entfernter und ein zusätzlicher Wert), eine engere Kardinalität, ein neues
     `@Unique` und jede Änderung von `pseudonymization`.
   - c) Ein Umbenennen eines Attributs gibt es nicht; es ist ein entferntes und ein neues Attribut. Für
     Erweiterungsattribute gilt dasselbe: Ein neues nullbares Erweiterungsattribut ist kompatibel, das Entfernen eines
     Erweiterungsattributs inkompatibel.
4. **Registrierung beim Start:** Die Registrierung läuft beim Start in dieser Reihenfolge:
   - (1) Typmodule laden und Deklarationen prüfen (SPEC-253),
   - (2) Snapshots ableiten und Versionen bilden,
   - (3) die Snapshots als unveränderlichen Satz der Typregistratur bereitstellen.
   - Scheitert ein Typ, scheitert die Registrierung als Ganzes (`TYPE_REGISTRATION_INVALID`, SPEC-253 Nr. 4 f)) und der
     Start endet ohne Teilzustand.
   - Eine Änderung der Typen ist ein neues Release der Anwendung und gilt mit dessen Start. Das Framework
     veröffentlicht keinen Stand der Typen, lädt keinen nach und prüft den Start nicht gegen einen veröffentlichten
     Stand oder gegen ein Zeichen der Datenbank; es ändert die Datenbank nicht.
   - Gleiche Typen ergeben dieselbe Version. Eine Auswertung pinnt die Version, die bei ihrem Start gilt (SPEC-027,
     SPEC-119 Nr. 2).

### SPEC-256 — Persistenzschema: Ableitung der Schemadatei
Der Adapter `blf-persistence-postgresql` leitet aus den Snapshots der registrierten Typen eine Schemadatei im
neutralen Schemaformat Version `1.0` ab (`schema_format: "1.0"`; Quelle des Formats ist das Anwenderhandbuch von
d-migrate, Anhang F, am Tag `v1.14.0`, im Folgenden AH) und führt nie DDL aus. Die Ableitung ist eine öffentliche
Funktion des Adapters; wer sie aufruft (der Build der Anwendung) und was daraus entsteht, bestimmt die Anwendung. Die
Datei liegt als Artefakt vor, ihre Verwendung ist Hilfe, kein Zwang.
1. **Datei:** `schema_format: "1.0"`, `name: "open-iam"`, `version: "1.0.0"` (konstant; die Version des Schemas ist der
   Digest nach Nr. 6, nicht dieses Feld; das Format verlangt für `version` nur eine nichtleere Zeichenkette, und die
   Pflichtfelder des Kopfs sind `schema_format`, `name` und `version`, AH Anhang F.1) und `tables`; `custom_types` führt
   die Datei nicht (SPEC-254). Das Grundschema des Adapters (Mandanten, Outbox, Audit, Neuberechnungsaufträge,
   Löschprotokoll, Tresor) liegt als versionierte Ressource im Adapter, trägt den Präfix `blf_` und ist Teil derselben
   Datei und
   desselben Digests. Module mit eigenen Datensätzen (etwa `open-iam-identity` mit dem Lebenszyklus der Identität,
   SPEC-224, und `open-iam-provisioning` mit den Aufträgen) liefern ihr Grundschema (die Datensätze ohne Typbezug) als
   eigene Ressource mit dem Präfix `iam_` und ihre Objekttypen als Typartefakte nach SPEC-253 Nr. 7; die Ableitung liest
   die Ressourcen der Module aus dem Classpath, ohne eine Klasse dieser Module zu laden; der generische Kern kennt sie
   nicht.
2. **Tabellen je Typ:** `obj_<typeId>` mit den Spalten `tenant_id` (Nr. 11), `id` (`uuid`), `schema_version` (`text`,
   Pflicht), `version` (`biginteger`, Pflicht) und je Attribut `a_<attributeId>` (Typ nach SPEC-254, `required: true`
   bei einem Pflichtattribut, kein `default`), Primärschlüssel `[tenant_id, id]`; `obj_<typeId>_history` mit
   `tenant_id`, `id`, `version`, `schema_version` und `state` (`json`: die Eigenschaften der Version, bei
   pseudonymisierten Attributen nur die Form), Primärschlüssel `[tenant_id, id, version]`. Ein Typ mit berechneten
   Attributen führt zusätzlich die Spalte `undetermined_attributes` (`json`, nullbar) mit den `attributeId` unbestimmter
   Werte (SPEC-340 Nr. 7); deren Attributspalte ist `NULL`, und `state` der Historie trägt die Kennzeichnung. Bei einem
   erweiterten Typ (SPEC-253 Nr. 9) trägt dieselbe Tabelle auch die Spalten der Erweiterungen (`a_x_<name>`) und `state`
   alle Attribute; es gibt keine zweite Tabelle je Erweiterung. Jede Tabelle der Schemadatei hat einen Primärschlüssel.
3. **Tabellen je Relation:** `rel_<relationId>` mit `tenant_id` (Nr. 11), `relation_id` (`uuid`), `source_id` und
   `target_id` (je `uuid`, Pflicht) und `version` (`biginteger`), Primärschlüssel `[tenant_id, relation_id]`.
   `source_id` und `target_id` verweisen zusammen mit `tenant_id` auf `obj_<Typ>`: zwei zusammengesetzte Fremdschlüssel
   als Constraints der Art `foreign_key` mit den Namen `fk_rel_<relationId>_source` und `fk_rel_<relationId>_target`
   (`columns` `[tenant_id, source_id]` bzw. `[tenant_id, target_id]`, `references` mit `columns` `[tenant_id, id]` und
   `on_delete: restrict`, AH F.7). Damit verbindet eine Relation nur Objekte desselben Mandanten, und `restrict`
   entspricht dem Löschen mit `OBJECT_REFERENCED` (SPEC-125) auf Ebene der Datenbank. Die Kardinalität prüft die
   UnitOfWork; hat die Relation `max` 1, kommt ein eindeutiger Index auf `[tenant_id, source_id]` hinzu.
4. **Eindeutigkeit und Indizes:** `@Unique` ergibt `indices` mit `unique: true` auf `[tenant_id, <Spalte>]`, `@Indexed`
   einen
   Index ohne `unique` auf denselben Spalten (AH F.6, Art `btree`, der Standard); die Eindeutigkeit gilt je Mandant.
   Ein pseudonymisiertes Attribut erhält stets einen Index auf `[tenant_id, <Spalte>]`, auch ohne `@Indexed`
   (mit `unique: true` nur bei `@Unique`), weil die Gleichheitsauswahl ihn bei `TOKENIZED`
   nutzt (SPEC-238 Nr. 3, [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)); bei `DETERMINISTIC`
   tragen Auswahl und Eindeutigkeit über alle lesbaren Schlüssel die Formtabelle (Nr. 9). Bei einem pseudonymisierten
   Attribut trägt der Index die Form, nie einen Klartext; er dient der Gleichheit und der Eindeutigkeit, und das
   Framework bietet über ihn keine Ordnung an (SPEC-238 Nr. 2). Die Namen sind `ux_` bzw. `ix_` und die ersten 16
   Hexziffern von SHA-256 über `<Tabelle>.<Spalte>` (19 Zeichen). Ein Dialekt kann Bezeichner über seiner Grenze kürzen
   (`postgresql`: 63 Byte). Mit `IDENTIFIER_MAX_LENGTH` (SPEC-262) bleibt jeder Name, den der Adapter vergibt, unter
   63 Byte (der CHECK eines `ENUM` `ck_a_<attributeId>` höchstens 45 Byte), ebenso der Name eines Fremdschlüssels, der
   aus Tabelle und Spalte gebildet wird (höchstens 59 Byte, SPEC-262); einen CHECK leitet die Ableitung nur für ein
   `ENUM` ab (SPEC-254 Nr. 2, Nr. 10).
5. **Namen:** Tabellen tragen die Präfixe `obj_`, `rel_`, `pfm_` (Nr. 9), `blf_` oder `iam_`, Attributspalten den
   Präfix `a_`; der Präfix `a_` hält die Spalten auch ohne Anführungszeichen abfragbar.
6. **Kanonische Form und Digest:** UTF-8, Zeilenende LF, Schlüssel aufsteigend, Tabellen nach Namen, die Einträge in
   `constraints` nach `name`, die Werte eines `ENUM` nach Nr. 10 a).
   `persistenceSchemaDigest` ist `SCHEMA_DIGEST` (SPEC-259) über die Bytes der Datei. Dieselben Snapshots und dieselbe
   Version des Adapters ergeben byte-gleiche Dateien in jeder Komposition; die Erweiterungen eines Typs gehen in die
   Datei und damit in den Digest ein.
7. **Tresor:** Der Tresor der rückführbaren Pseudonyme liegt nach SPEC-236 Nr. 1 in einem eigenen Schema mit eigener
   Rolle. Das Schemaformat drückt weder Namensräume noch Rollen oder Rechte aus (AH Anhang F); Namensraum und Rolle legt
   deshalb der Betreiber an (SPEC-202 Nr. 9), und die Schemadatei führt die Tabellen des Tresors unter dem Präfix
   `blf_vault_`; sie tragen `tenant_id` (Nr. 11).
8. **Eigene Persistenz:** Wie eine eigene Persistenz anstelle von `blf-persistence-postgresql` ihr Schema ableitet,
   anlegt und aktuell hält, legt das Framework nicht fest; sie leitet ihre Schemadatei bzw. ihr Schema selbst ab. Sie
   besteht die Port-Contract-Fixtures (SPEC-078), darunter `UNIQUENESS_VIOLATED` und `OBJECT_REFERENCED`; die Verwendung
   der Schemadatei des Frameworks ist Hilfe, kein Zwang. Welche Bausteine ein Anwender für einen eigenen
   Persistenzadapter vorfindet, nennt SPEC-299 Nr. 3.
9. **Formtabelle eines stabilen Attributs:** Jedes Attribut mit `pseudonymization` `DETERMINISTIC` erhält eine
   Tabelle der Gleichheitsformen (SPEC-235 Nr. 7) `pfm_` und die ersten 16 Hexziffern von SHA-256 über
   `<typeId>.<attributeId>` (20 Zeichen) mit den Spalten `tenant_id` (Nr. 11), `id` (`uuid`, Pflicht),
   `key_id` (`text`, Pflicht, `max_length` 64, SPEC-236 Nr. 3) und `form` (`text`, Pflicht,
   `max_length` = `PSEUDONYM_COLUMN_MAX_LENGTH`), Primärschlüssel `[tenant_id, id, key_id]` und einem
   zusammengesetzten Fremdschlüssel `[tenant_id, id]` auf `obj_<typeId>` mit `on_delete: restrict` (Constraint der Art
   `foreign_key`, Nr. 3): je Objekt und lesbarem Schlüssel eine Zeile.
   - a) Auf `[tenant_id, form]` liegt genau ein Index, mit `unique: true` genau bei `@Unique`; Name nach Nr. 4 über
     `<Tabelle>.form`. Weil die Form die `keyId` enthält (SPEC-237 Nr. 3), ist dieser Index die Eindeutigkeit über
     Mandant, Attribut, `keyId` und Form.
   - b) Eine Tabelle je Attribut, nicht eine gemeinsame mit einer Spalte für das Attribut: `@Unique` gilt je Attribut,
     und die Schemadatei leitet Indizes nur über ganze Spalten ab (Nr. 4); ein Teilindex trüge wie ein CHECK einen
     SQL-Ausdruck und hinge vom Dialekt ab (SPEC-254 Nr. 2). So bildet ein gewöhnlicher Index die Eindeutigkeit genau
     dieses Attributs ab, und das Hinzufügen oder Entfernen von `@Unique` ändert wie bei der Spalte nur den Index.
   - c) Der Name ist abgeleitet statt aus `typeId` und `attributeId` zusammengesetzt, weil dieser bis zu 85 Byte
     lang wäre, über der Grenze von 63 Byte (SPEC-262); `fk_<Tabelle>_id` hat 26 Byte.
   - d) Die Zeilen schreibt die UnitOfWork in der Transaktion der Mutation; das Löschen eines Objekts entfernt sie vor
     dem Objekt (SPEC-240 Nr. 1). Die Zeilen unter einem widerrufenen oder kompromittierten `MAC`-Schlüssel bleiben,
     solange er lesbar ist (SPEC-236 Nr. 3 a)); erst die Entfernung nach seiner Vernichtung nimmt sie weg (SPEC-241).
10. **CHECK eines `ENUM`:** Je Spalte vom Datentyp `ENUM` führt `constraints` ihrer Tabelle genau einen Eintrag
    `{ name: ck_<spalte>, type: check, expression: "<spalte> IN ('<wert>', …)" }`, also `ck_a_<attributeId>`.
    - a) Die Werte stehen aufsteigend nach der Bytefolge ihrer Namen in UTF-8 mit `', '` zwischen zwei Werten. Der Name
      ist je Tabelle eindeutig, weil `attributeId` je Typ eindeutig ist und die übrigen Namen die Präfixe `ux_`, `ix_`
      und `fk_` tragen (Nr. 4). `ck_a_<attributeId>` hat höchstens 45 Byte (SPEC-262).
    - b) Eine reine Umordnung der Konstanten ändert die Datei nicht; sie ergibt nur einen neuen Snapshot (SPEC-255
      Nr. 2 und Nr. 3).
11. **Mandantenspalte:** Jede mandantengebundene Tabelle trägt die Spalte `tenant_id` (`text`, Pflicht, `max_length`
    64, SPEC-301 Nr. 1 a)) und führt sie im Primärschlüssel und in jedem Index auf Spalten des Datensatzes an erster
    Stelle (SPEC-300 Nr. 5).
    - a) Mandantengebunden sind die Tabellen der Nr. 2, Nr. 3 und Nr. 9 (`obj_`, `rel_`, `pfm_`) und jede Tabelle des
      Grundschemas des Adapters und der IAM-Module (`blf_`, `iam_`) mit Ausnahme von `blf_tenant`, dem Mandantensatz
      (SPEC-301 Nr. 1 d)), der `tenant_id` als Primärschlüssel trägt.
    - b) Fremdschlüssel zwischen mandantengebundenen Tabellen sind zusammengesetzt und enthalten `tenant_id` (Nr. 3,
      Nr. 9): Ein Verweis trifft nie einen Datensatz eines anderen Mandanten.
    - c) Die Spalte ist weder ein Attribut noch Teil des Snapshots: Snapshots und Versionen (SPEC-255) sind für alle
      Mandanten gleich, und gleiche Typen ergeben dieselbe Datei. Die Prüfung der Ableitung (`make test`, SPEC-024)
      weist eine mandantengebundene Tabelle ohne `tenant_id` oder ohne `tenant_id` im Primärschlüssel ab.

### SPEC-297 — zurückgezogen
Die Strukturprüfung der Datenbank und der Port `SchemaStructureReader` sind kein Teil des Frameworks: Das Framework
liest die Struktur der Datenbank nicht zurück. Die Prüfung auf Abweichung des Datenbankschemas liegt beim Betreiber
([LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) lässt sie der Anwendung).
Die Kennung bleibt vergeben.

### SPEC-299 — Eigener Adapter: Zugang zu Ports, Vertragsfällen und Hilfsartefakten
Technische Ausführung von [LH-FA-21](lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) (Kriterium
„Boundary (eigener Adapter)“) und [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) (weitere
Datenbankprodukte bedienen weitere Adapter). Ein Anwender kann zu jedem Driving Port und zu jedem Driven Port einen
eigenen Adapter schreiben und seine Konformität nachweisen, ohne ein internes Paket des Frameworks zu nutzen und ohne
Kenntnis des Quelltexts. Dieser Abschnitt legt fest, was das Framework dafür zugänglich macht; er fügt keine
Anforderung hinzu.
1. **Ports:** Jeder Port, Driving wie Driven, liegt in einem Kern-Modul oder in dem IAM-Modul seiner Fachlichkeit
   (`HEX-05`, SPEC-279 Nr. 3), ist dokumentiert und gehört zur öffentlichen, versionierten API, die der ABI-Vergleich
   erfasst (SPEC-063, SPEC-079). Ein Adapter nutzt nur öffentliche APIs.
   - a) Ein Port, der nur über ein internes Paket erreichbar ist, dessen Deklaration also nicht zur API gehört, die der
     ABI-Vergleich erfasst, ist ein Befund von `make api-compatibility-check` (SPEC-081) und blockiert das Release-Gate
     (Exit `1`, SPEC-121 Nr. 4). Die Prüfung gilt für jede `portId` der Port-Contract-Fixtures (SPEC-078).
   - b) Die vollständige Liste der Ports ergibt sich aus den `portId` der Port-Contract-Fixtures (SPEC-078) und den
     Driving Ports nach SPEC-279 Nr. 1; die Anwenderdokumentation (Nr. 4) führt je Port die Art (Driving oder
     Driven), das Modul und den Vertrag.
2. **Vertragsfälle im Testkit:** `blf-testing` (SPEC-107) macht die Vertragsfälle aller Ports über seine öffentliche
   API zugänglich.
   - a) Für jeden Driven Port liegen die Port-Contract-Fixtures (SPEC-078) vor, auch die Negativfälle der Fehler- und
     Idempotenzsemantik; für jeden Port mit mandantengebundenen Daten gehören die Isolationsfälle dazu (SPEC-304 Nr. 1).
   - b) Für jeden Driving Port liegen die Contract-Szenarien gegen den Driving Port vor (SPEC-102); ein Driving Adapter
     besteht sie, wenn seine Aufrufe des Driving Ports die erwarteten Ergebnisse liefern.
   - c) Ein Fall besteht bei Erfüllung des Vertrags und schlägt bei einer Verletzung fehl; der Bericht nennt je Fall
     Fixture-Kennung, Adapter und Ergebnis (SPEC-081).
   - d) **Aufruf:** Das Testkit bietet je Port in seiner öffentlichen API einen Einstieg, der die Fälle des Ports gegen
     einen Adapter ausführt. Der Aufrufer übergibt den Adapter oder seine Fabrik, die Mittel, den `initialState`
     herzustellen und den Zustand nach dem Aufruf zu lesen, und die Testinstanz, die der Adapter braucht (etwa
     Datenbank, Broker oder Zielsystem; sie stellt der Anwender). Für die Fehler- und Idempotenzfälle bietet der
     Einstieg die Fehlerinjektion (SPEC-087). Er meldet das Ergebnis je Fall nach c) an den Testlauf des Aufrufers; je
     Port führt er dieselbe Menge Fälle aus, und ein Port ohne Fall ist ein Fehler des Prüfaufbaus.
3. **Persistenzadapter:** Ein Adapter für ein weiteres Datenbankprodukt ist ein Driven Adapter für die Ports der
   Persistenz und führt seinen eigenen Dialekt (SPEC-254 Nr. 3). Das Framework liefert nur `blf-persistence-postgresql`
   (SPEC-107); jedes weitere Produkt schreibt der Anwender. Zusätzlich zu Nr. 2 sind die Bausteine um den Port
   zugänglich:
   - a) die Schemadatei und ihre Ableitung (SPEC-256) als Hilfsartefakt; ihre Verwendung ist Hilfe, kein Zwang,
   - b) der Dialekt: Der Adapter gibt seinen Dialekt an (SPEC-254 Nr. 3).

   Ein solcher Adapter leitet seine Schemadatei bzw. sein Schema selbst ab und führt nie DDL aus; wie er sein Schema
   anlegt und aktuell hält, legt das Framework nicht fest (SPEC-256 Nr. 8). Er besteht die Port-Contract-Fixtures nach
   Nr. 2; sie prüfen weder sein Schema noch seine Typabbildung.
4. **Anwenderdokumentation:** Sie beschreibt, wie ein Anwender zu einem Driving oder Driven Port einen eigenen Adapter
   schreibt und seine Konformität nachweist: wo die Ports liegen, welche APIs er nutzt und wo der Vertrag je Port steht
   (Nr. 1), wie er die Vertragsfälle aufruft (Nr. 2) und, für einen Persistenzadapter, wie er die Bausteine nutzt
   (Nr. 3).
5. **Nachweis:** Das Kriterium „Boundary (eigener Adapter)“ prüft `make contract-test` (SPEC-081) mit einem
   Beispiel-Adapter im Testkit-Test: einem Testprojekt, das nur die veröffentlichten Artefakte als Abhängigkeit trägt
   und die Fälle nach Nr. 2 gegen einen Driven Adapter und gegen einen Driving Adapter laufen lässt; die Prüfung nach
   Nr. 1 a) läuft in `make api-compatibility-check`. Ein fehlender, doppelter oder nicht ausführbarer Fall blockiert
   (SPEC-155 Nr. 1).

   | Fall | Aufbau | Orakel |
   |---|---|---|
   | `OWN-ADAPTER-01` | Beispiel-Adapter für einen Driven Port, dessen Fixtures das Testkit führt (Nr. 2 a)), einmal vertragskonform, einmal mit eingespielter Verletzung der Fehler- oder Idempotenzsemantik (Fehlerinjektion, SPEC-087) | Vertragskonform: alle Fixtures bestehen; mit Verletzung: das Fixture der verletzten Semantik schlägt fehl |
   | `OWN-ADAPTER-02` | Beispiel-Adapter für den Driving Port `BusinessLogicRuntime` (SPEC-033), dessen Contract-Szenarien das Testkit führt (Nr. 2 b)), einmal vertragskonform, einmal mit eingespielter Abweichung des Ergebnisses | Vertragskonform: alle Szenarien bestehen; mit Abweichung: das betroffene Szenario schlägt fehl |
   | `OWN-ADAPTER-03` | Abhängigkeits- und Importinventar der Beispiel-Adapter; ein Port, der nur über ein internes Paket erreichbar ist (Nr. 1 a)) | Beide Adapter nutzen nur öffentliche APIs und kein internes Paket; für den Port im internen Paket meldet `make api-compatibility-check` einen Befund |

## 18. Referenzanwendung

Die Referenzanwendung ist der Nachweisträger des Projekts und nicht Teil des Frameworks ([Lastenheft §1,
Abgrenzung](lastenheft.md#abgrenzung-framework-referenzanwendung-anwendung)). Dieses Kapitel legt fest, womit sie
bestückt ist und was sie nachweist. Festlegungen des Frameworks stehen nicht hier; die übrigen Kapitel gelten dem
Framework.

### SPEC-187 — Referenzbestückung der Referenzanwendung
Die Referenzanwendung nutzt die folgenden Produkte. Der BLF-Kern und die IAM-Domänenmodule kennen keines davon
(SPEC-061, SPEC-076, `ARCH-NEG-01`); jedes Produkt steht hinter einem Port und ist als Adapter austauschbar. Die
Produktbindung der Adapter-Module und die Bestückung weiterer Kompositionen steht in SPEC-298.
1. **Web-Framework:** Ktor, für den REST-Driving-Adapter (SPEC-129) der Referenzanwendung
   (SPEC-298 Nr. 1).
2. **Persistenz:** PostgreSQL, über den Persistenzadapter `blf-persistence-postgresql` (SPEC-107) in der
   Referenzanwendung, in den Läufen ihrer weiteren Kompositionen und als Testdatenbank der E2E (SPEC-086).
3. **Testinstanzen und Versionen:** Die Produkte laufen in den Tests als Container, die Image-Referenz ist per Digest in
   der Harness-Konfiguration gepinnt (SPEC-155 Nr. 3). Unterstützt ist je Produkt genau eine Hauptversion: die jüngste,
   für die der Hersteller Sicherheitskorrekturen bereitstellt (Quelle im Bericht), zum Zeitpunkt der Aufnahme in die
   Harness-Konfiguration; eine Änderung von Hauptversion oder Digest ist eine reviewte Änderung der
   Harness-Konfiguration und braucht eigene E2E-Läufe.
4. **Migrationsschritt:** Generator, Runner, Treiber und Basis-Image des Migrationsschritts der Referenzanwendung
   stehen in SPEC-282; das Framework legt sie nicht fest. Die veröffentlichten Artefakte des Frameworks legen weder
   Generator noch Runner fest; wie eine Anwendung ihr Schema aktuell hält, bestimmt die Anwendung.
5. **Status der Referenzanwendung:** Sie ist die vom Projekt bereitgestellte Anwendung des Nachweises ohne BOM-Eintrag
   und ohne Kompatibilitätszusage und liegt im Geltungsbereich der Lizenz- und Supply-Chain-Prüfung des Release
   (SPEC-283 Nr. 1).
6. **Identity Provider:** Keycloak (SPEC-335).

### SPEC-335 — Identity Provider der Referenzanwendung
Gilt nur für die Referenzanwendung; das Framework bleibt providerneutral und hat keine eigene Anmeldung
([LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[LH-RB-07](lastenheft.md#lh-rb-07--authentisierung-über-oidc)).
1. **Aufgabe:** Keycloak führt in beiden Kompositionen Anmeldung, Mehr-Faktor-Anmeldung und Single Sign-on; die
   Referenzanwendung baut davon nichts selbst und verwaltet keine Kennwörter.
2. **Anbindung:** Allein über den generischen OIDC-Adapter (SPEC-109, SPEC-091) mit dem Issuer des Realms; keine
   Keycloak-Bibliothek, und kein Modul des Frameworks erhält eine Keycloak-Abhängigkeit.
3. **Claims:** Der Realm-Import setzt den Mandantenclaim und den Identitätsclaim (SPEC-092); Benutzer ändern keinen der
   beiden selbst. Ein Token ohne Identität führt dazu, dass Operationen mit Vier-Augen-Regel abgewiesen werden.
4. **Berechtigungen:** Realm-Rollen sind keine Berechtigungen; über Berechtigungen und die Systemrolle
   `security-officer` (SPEC-202 Nr. 12) entscheidet die Policy der Referenzanwendung.
5. **Zwei Realms:** Der Realm der Anmeldung ist von den Realms getrennt, die der Keycloak-Connector provisioniert, mit
   eigenen Clients und Zugangsdaten; der Anmelde-Realm wird nicht provisioniert, und ein Realm ist kein Mandant.
6. **Testinstanz:** Container aus einem per Digest gepinnten Image mit versioniertem Realm-Import ohne
   Produktivcredentials, Version nach der Regel von `KEYCLOAK_SUPPORTED_VERSIONS` (SPEC-170). Die Signaturschlüssel des
   Realms halten die Zulassungsregel der Tokenprüfung ein (SPEC-091 Nr. 1), und interaktive Anmeldungen verlangen einen
   zweiten Faktor. Ob Keycloak Mehr-Faktor-Anmeldung und Single Sign-on richtig ausführt, prüft das Projekt nicht.

### SPEC-282 — Migrationsschritt der Referenzanwendung
Dieser Abschnitt gilt nur für die Referenzanwendung des Projekts (SPEC-187, SPEC-283); das
Framework setzt kein Werkzeug für die Migration des Schemas voraus, führt nie DDL aus und gibt den Dialekt über den
Persistenzadapter vor (SPEC-254 Nr. 3). Der Abschnitt gilt nicht für die veröffentlichten Artefakte des Frameworks.
1. **Ablauf:** Die Referenzanwendung hält ihr Schema mit einem eigenen, einfachen Migrationsschritt aktuell, der vor
   dem Start der Anwendung läuft:
   - a) Er erzeugt mit der Ableitung des Persistenzadapters die Schemadatei (SPEC-256),
   - b) erzeugt mit dem Generator aus der Schemadatei die Skripte und
   - c) wendet die Skripte mit dem Runner an, bevor die Anwendung startet.
   Er führt kein Versionszeichen, veröffentlicht keinen Stand der Typen, lädt nichts nach und verlangt keine Freigabe;
   für Generator und Runner gilt kein Vertrag des Frameworks. Welche Werkzeuge, Versionen, Aufrufe und Grenzen das
   sind, bestimmt die Referenzanwendung; der BLF-Kern und die IAM-Module kennen keine Wahl daraus.
2. **Pins:** Das Image des Generators, die Artefakte des Runners und des Treibers und das Basis-Image des
   Migrationsschritts sind Werte der Referenz mit den Kennungen der Tabelle; Digests und SHA-256 stehen in der
   Harness-Konfiguration. Weicht ein Wert ab, bricht der Lauf mit Exit 2 ab, vor der Verwendung des Artefakts; eine
   Änderung ist eine reviewte Änderung der Harness-Konfiguration mit eigenen E2E-Läufen (SPEC-187 Nr. 3).
3. **Bezüge und Lizenz:** Die Werkzeuge gehören zur Werkzeugkette der Supply-Chain-Prüfung (SPEC-115) und liegen im
   Geltungsbereich der Lizenzpolicy (SPEC-196, SPEC-070); ihre Bezüge, Lizenzen und die Vertrauensgrenze des Bezugs
   bestimmt die Referenzanwendung, das Restrisiko trägt die Referenzanwendung.

| ID | Name | Bedeutung |
|---|---|---|
| `SPEC-261` | `REF_MIGRATION_GENERATOR_IMAGE` | Image des Generators des Migrationsschritts, per Digest gepinnt; läuft im Build und liegt in keinem Image, das der Build erzeugt |
| `SPEC-274` | `REF_MIGRATION_RUNNER_ARTIFACTS` | Artefakte des Runners und des JDBC-Treibers im Migrationsschritt, je Artefakt Version und SHA-256 |
| `SPEC-275` | `REF_MIGRATION_BASE_IMAGE` | Basis-Image des Migrationsschritts, per Digest gepinnt |

### SPEC-283 — Funktionsnachweis durch die Referenzanwendung
Die Referenzanwendung ([Glossar des Lastenhefts](lastenheft.md#glossar-referenzanwendung)) ist die vom Projekt
bereitgestellte, lauffähige Anwendung, die die Bausteine der Library einbindet und in jedem Release zwei Kompositionen
bildet: die Basiskomposition (alles in einem JVM-Prozess, ohne Broker und Workflow-Server) und die weitere Komposition
(mit Broker, Workflow-Engine und mehreren Services). Dieser Abschnitt legt ihren Status fest und welche Funktionen des
Frameworks sie und jede ihrer weiteren Kompositionen im E2E belegen; er fügt keine Anforderung hinzu, sondern ordnet
vorhandene Szenarien und Gates zu (SPEC-280).
1. **Status:** Die Referenzanwendung ist die Anwendung des Nachweises und Teil des Release-Nachweises. Sie ist kein
   veröffentlichtes Artefakt der Library: Sie hat keinen Eintrag im BOM (SPEC-108) und trägt keine Kompatibilitätszusage
   (SPEC-063); ihre Bestückung steht in SPEC-187 und SPEC-282. Sie liegt im Geltungsbereich der Lizenz- und
   Supply-Chain-Prüfung des Release (SPEC-070, SPEC-115, SPEC-196): Ihre Abhängigkeiten, auch die Werkzeuge des
   Migrationsschritts, werden mit ihrer Lizenz geprüft, und Provenienz und SBOM erfassen sie (SPEC-072).
2. **Rolle im E2E:** Sie ist die Testanwendung des Laufs `embedded` (SPEC-086) und die Anwendung der Anwendungs- und
   Adapter-E2E (SPEC-090, SPEC-155, SPEC-234, SPEC-317, SPEC-344), darunter die Governance-E2E und die
   Active-Directory-E2E; Principals melden sich in ihr über den Identity Provider nach SPEC-335 an. Sie bildet in jedem
   Release die Basiskomposition und die weitere Komposition, diese mit den Produkten nach SPEC-298 und mit dem
   Kubernetes-Deployment (SPEC-086). Die Szenarien laufen in der Basiskomposition und in jeder weiteren Komposition
   (SPEC-121 Nr. 3), mit denselben Fixtures (SPEC-084), mit der Beispieldomäne ohne IAM-Bezug, wo das Szenario sie nennt
   (SPEC-085), und mit den IAM-Modulen, wo es IAM-spezifisch ist (SPEC-090).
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
     [LH-FA-27](lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen): Diese Funktionen
     belegen die externen Kotlin- und Java-Consumer-Anwendungen der Library-First-E2E (SPEC-105), nicht die
     Referenzanwendung.
   - d) Die Funktionen der Provisionierungsziele und des OIDC-Adapters sind in jedem Release belegt (SPEC-121 Nr. 5
     und Nr. 6).
   - e) Einheit ist die LH-FA-Kennung
     ([LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)): Jede LH-FA-Kennung des Lastenhefts ist
     eine Zeile von `functionCoverage` und trägt ein Szenario, „ausgenommen“ oder „—“ mit Begründungsklasse.
4. **Bericht:** `make e2e-report` (SPEC-088) bildet die Spalte auf die Berichte ab. `status` ist das Feld je
   `scenarioId` und `runtime` nach SPEC-089; `lifecycleCoverage`, `pseudonymizationCoverage`, `governanceCoverage`,
   `identityCoverage` und `target` tragen die Berichte ihrer Familien (SPEC-234, SPEC-242, SPEC-317, SPEC-344,
   SPEC-155). Zusätzlich trägt der Bericht `functionCoverage` (Abbildung Kennung der Funktion auf Lauf auf die
   bestandenen Szenario-IDs bzw. Gate-Ergebnisse); er ist die Abdeckungsmatrix Funktion → Szenario nach
   [LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme). Ein Szenario der Spalte, das für `embedded`
   oder für eine weitere Komposition fehlt, doppelt oder nicht ausführbar ist, blockiert (SPEC-089, SPEC-155 Nr. 1); ein
   Eintrag der Spalte, dessen Szenario im Katalog seiner Familie nicht mehr steht, und eine Funktion mit leerer Menge in
   `functionCoverage` lassen das Gate fehlschlagen; ebenso eine LH-FA-Kennung des Lastenhefts ohne Zeile in
   `functionCoverage` und ein „—“ bei einer LH-FA-Kennung ohne Begründungsklasse (Nr. 3 b)). Gegenproben: Ein aus dem
   Lauf entferntes Szenario einer Funktion, eine aus `functionCoverage` entfernte LH-FA-Zeile, ein entfernter Lauf gegen
   eine weitere Komposition und ein Baustein ohne E2E-Lauf (SPEC-307) lassen `make e2e-report` fehlschlagen.
5. **Migrationsschritt:** Die Referenzanwendung hält ihr Schema mit dem Migrationsschritt nach SPEC-282 aktuell; er
   gehört zur Referenzanwendung und ist keine Funktion des Frameworks, die ein Szenario dieses Kapitels belegt.

## 19. Historie

| Datum | Änderung |
|---|---|
| 2026-10-23 | Erster technischer Entwurf auf Originalvorlage |
| 2026-11-20 | Konkretisierung zu Embedded- und Distributed-Runtime, Konformität, Security-Gates, Maven-Modularisierung, BOM, SBOM-, Lizenz- und Release-Gates sowie Architektur-Gates; Framework-E2E, OIDC- und Keycloak-Referenzintegration; betroffene Anforderungen: [LH-FA-09](lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)–21, [LH-QA-09](lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur)–20 |
| 2026-11-21 | Modulmatrix, Publikationsinvarianten, Threat-Register und Supply-Chain-Orakel; Fehlercodes mit geschlossenen Mengen; Provisionierungszustandsmaschine mit Lease, Wiederaufnahme und manueller Entscheidung; Audit-Ereignis, Relationen und Löschen, Zugriffsentscheidung; Logfelder, Metriken und Trace-Felder; externe Verträge von Keycloak-Admin-API und OIDC-Issuer; Provisionierungsziele (Connector-Vertrag, SCIM, LDAP, Cloud, JDBC) mit E2E-Szenarien und Bedrohungsregister; offene Punkte entfernt, Zielbild-Formulierungen |
| 2026-11-22 | Defaults und Referenzbestückung; Audit-Kette mit signierten Prüfpunkten; Cloud-Ziele AWS IAM und IAM Identity Center, Keycloak-Connector und SCIM-Testinstanz; Lebenszyklus der Identität; Pseudonymisierung konfigurierbarer Attribute; Code-first-Objektmodell, Persistenzschema aus den Typen, Schema-App, Veröffentlichung ohne Neustart und austauschbarer Runner; TLS-Profil, Abgleich mit BSI-Richtlinien, DSGVO und Grundschutz-Bausteinen; hexagonale Struktur und Rückverfolgbarkeit; Zeilenlängen-Gate; betroffene Anforderungen: [LH-FA-01](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), [LH-FA-03](lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich)–10, [LH-FA-12](lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik), [LH-FA-15](lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)–35, [LH-QA-02](lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), [LH-QA-04](lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung), [LH-QA-07](lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-QA-09](lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur)–12, [LH-QA-15](lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)–23, LH-QA-35, [LH-RB-01](lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle)–02, [LH-RB-06](lastenheft.md#lh-rb-06--zurückgezogen-randbedingung)–07, [LH-RB-13](lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith), [LH-RB-15](lastenheft.md#lh-rb-15--lizenz-mit) | <!-- d-check:ignore (LH-QA-35 entfällt; die Historie wird nicht rückwirkend geändert) -->
| 2026-11-23 | TLS-Abweichungen je Verbindung, auch in der Schema-App, mit Audit; Gleichheitsauswahl nur für pseudonymisierte, indizierte Attribute; `ENUM` als Textspalte mit CHECK; früherer Stand an den Snapshot-Versionen, Rücknahme gegen Bestand mit Grenzen; lesende Rolle des Betreiberschritts `make schema-verify`; Prüfreihenfolge, Quarantäne und Neuberechnung der Provisionierung; Lizenztext und Veröffentlichung; Gate `make pin-sync-check`; betroffene Anforderungen: [LH-FA-01](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), [LH-FA-03](lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung)–07, [LH-FA-15](lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), [LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung), [LH-FA-31](lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel)–35, [LH-QA-07](lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-QA-21](lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), [LH-QA-27](lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e), [LH-QA-33](lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e)–35, [LH-RB-13](lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith)–15 |
| 2026-11-24 | Skriptgenerator hinter einem Vertrag mit Operationen, Berichtsfeldern, Regelmenge und Vertragsfällen; Werkzeugwahl, Pins und Grenzen nur in der Referenzbestückung, auf Festlegungen gekürzt; Dialekt der Persistenz als Parameter der Bestückung und Strukturleser als Port mit Vertrag; Klassifikation der Differenz erst im Lauf der Schema-App; Rücknahme zählt Bestand nach Länge, `precision` und `scale` und weist den Wechsel der Pseudonymisierung ab; `cause` und `finding` in Bericht und Plan; Anmerkungen der Gates auf Prüfregel gekürzt, Historie verdichtet; Werkzeugwahl der Referenzanwendung aus der Spezifikation in ihre Dokumentation verlegt; Klarstellungen des Lastenhefts 0.30.0 zur Rücknahme ohne prüfbaren Bestand, zur Zahl der Objekte eines Migrationsauftrags und zu seiner Unterbrechung; betroffene Anforderungen: [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich), [LH-FA-15](lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)–35, [LH-QA-33](lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e), [LH-QA-34](lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung); Kapitel 18 Referenzanwendung mit SPEC-187, SPEC-282 und SPEC-283, die Schema-App als Programm neben der Anwendung, Zuordnung der Abschnitte von Kapitel 17 nach Gegenstand; drei Randbedingungen des Lastenhefts sind zurückgezogen, ihre Festlegungen stützen sich auf die verbleibenden Anforderungen |
| 2026-11-25 | Die Bestückung der Betriebsadapter-Artefakte steht in einem eigenen Abschnitt neben den externen Verträgen, die Referenzbestückung gilt nur der Referenzanwendung; Aufbau und Pinning der Schema-App der Referenzanwendung gelten als Muster für andere Anwendungen; Rückverfolgbarkeit der zurückgezogenen Randbedingungen nachgeführt; die Strukturprüfung der Schema-App und der Port des Strukturlesers entfallen, die Prüfung des Datenbankschemas auf Abweichung liegt beim Betreiber |
| 2026-11-25 | Die Komposition aus Kern, Ports und Adaptern (Embedded Runtime, Distributed Runtime, Server) bildet die Anwendung, das Framework liefert Bausteine und keine Komposition; die Kompositionsmodule entfallen aus den Modulmatrizen, ein Adapter-Modul für die Workflow-Engine tritt hinzu, der Starter für Spring Boot gilt als Adapter; die Referenzanwendung bildet die Embedded Runtime in jedem Release und optional weitere Kompositionen; Läufe gegen eine weitere Komposition, die nicht gebildet ist, weist der Bericht als nicht gebildet aus; die Anwenderdokumentation beschreibt die Komposition; Produktbindung der Adapter getrennt von der Bestückung der Referenzanwendung; betroffene Anforderungen: [LH-FA-09](lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)–11, [LH-FA-16](lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom), [LH-FA-22](lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises), [LH-FA-27](lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) |
| 2026-11-25 | Das Framework besteht aus BLF-Kern, Anwendungsschicht, Ports, Adaptern und Werkzeugen, Modulmatrix und hexagonale Struktur folgen dem Glossar; der Anwender kann zu jedem Driving und jedem Driven Port einen eigenen Adapter schreiben, das Framework macht dafür Ports, Vertragsfälle und Hilfsartefakte zugänglich (eigener Abschnitt mit Nachweis durch einen Beispiel-Adapter); der mitgelieferte Persistenzadapter gilt für PostgreSQL, sein Dialekt ist eine feste Eigenschaft statt eines Parameters der Bestückung, und jedes weitere Datenbankprodukt bedient ein eigener Adapter des Anwenders |
| 2026-11-26 | Die Veröffentlichung eines Stands der Typen ohne Neustart, das Nachladen, das Versionszeichen der Datenbank, die Prüfung des Starts gegen einen veröffentlichten Stand, die berechtigten Läufe mit Freigabe und der Framework-Teil der Schema-App entfallen; Typen gelten mit dem Start der Anwendung, der Snapshot ist unveränderlich und seine Version folgt aus dem Inhalt, das Framework vergleicht zwei Snapshots (kompatibel oder inkompatibel mit der Liste der Änderungen), und der Persistenzadapter leitet die neutrale Schemadatei ab und führt nie DDL aus; Migrationsstrategie, Migrationsläufe, Rücknahme, Skriptgenerator-Vertrag, Port des Runners, Schema-E2E und die Targets `make schema-*` entfallen aus dem Framework; die Referenzanwendung hält ihr Schema mit einem eigenen Migrationsschritt aktuell; betroffene Anforderungen: [LH-FA-01](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), [LH-FA-07](lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich), [LH-FA-33](lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-34](lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), [LH-QA-34](lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) |
| 2026-11-26 | Das Grundmodell ist die Installation mit mehreren Mandanten (gemeinsame Datenbank und Tabellen mit der Mandantenkennung `tenantId`, ein gemeinsamer Typbestand): Mandantenkontext an jedem Port und seine Prüfung vor jedem Zugriff, Isolation im Persistenzadapter und in der Schemadatei, Eindeutigkeit, Ereignisse, Aufträge, Regelpakete, Ziele und Konfiguration je Mandant; Audit-Kette mit Kettenwurzel, Prüfpunkten, Restore und Löschprotokoll sowie Pseudonymisierungsschlüssel und Tresor je Mandant; Mandantenverwaltung mit Zuständen, Löschfrist, Löschlauf und Fehlercodes (SPEC-300 bis SPEC-306); Mandantentrennung im Nachweis (Isolationsfälle der Port-Contract-Fixtures, E2E-010, E2E-020, E2E-021, `TEN-E2E`, SEC-12, SEC-31, THR-012, THR-032); `tenantScope` und die Single-Tenant-Installation entfallen; betroffene Anforderungen: [LH-FA-36](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-37](lastenheft.md#lh-fa-37--mandantenverwaltung), [LH-FA-23](lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e), [LH-QA-07](lastenheft.md#lh-qa-07--berechtigungsisolation) |
| 2026-11-26 | Das Verhalten hängt an den gebundenen Adaptern und nicht an einer Betriebsform: Ohne Messaging-Adapter legt das Framework die Neuberechnungsaufträge im selben Commit an und verarbeitet sie mit lokalen Workern aus einer persistenten Queue, mit Messaging-Adapter legt ein Consumer sie aus den Ereignissen an; ohne Prozess-Adapter führt das Framework Prozesse mit der eigenen Auftragsverarbeitung aus; die Referenzanwendung bildet die Basiskomposition (alles in einem JVM-Prozess, ohne Broker und Workflow-Server) in jedem Release und optional weitere Kompositionen; die Läufe `embedded` und `distributed` sind Läufe der Basiskomposition bzw. einer weiteren Komposition; Abschnitte und Anker der Bibliothek, des lokalen Driving Ports, der externen Commands, des Bootstraps und der weiteren Komposition erhalten neue Titel; betroffene Anforderungen: [LH-FA-03](lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-09](lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), [LH-FA-10](lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), [LH-FA-11](lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen), [LH-FA-22](lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) |
| 2026-11-26 | Die Schlüssel der Audit-Absicherung gehören je Mandant genau einem Mandanten: Signaturschlüssel, Verifikationsschlüssel und Schlüsselbestand je Mandant, die Prüfung verifiziert nur mit dem Bestand des Mandanten, ein mit dem Schlüssel eines anderen Mandanten signierter Prüfpunkt wird als Manipulation ausgewiesen, beim Löschen eines Mandanten bleiben Signatur- und Verifikationsschlüssel bis zum Ablauf der Aufbewahrung seiner Kette bestehen (die Schlüssel der Pseudonymisierung entfallen), der letzte Prüfpunkt entsteht mit dem Löschlauf und der Lauf des Aufbewahrungsverfahrens, der die Kette eines gelöschten Mandanten vollständig entfernt, erzeugt weder Ereignis noch Prüfpunkt; die Berechtigung `tenant.suspend-own` im Mandantenkontext erlaubt allein, den eigenen Mandanten zu sperren (`suspendOwn`, `POST /v1/tenant/suspend`), alle anderen Übergänge bleiben bei `tenant.manage`; beim Anlegen nennt der Installationsverwalter einen ersten Principal, der einmalig `policy.manage` im neuen Mandanten erhält (`TENANT_FIRST_PRINCIPAL_INVALID`); die Ereignisse heißen `ObjectChanged.v2` und `RelationChanged.v2` mit Pflichtfeld `tenantId`; Nachweis in SEC-13 (i), SEC-31 (e), E2E-021, TEN-E2E-004, TEN-E2E-007 und TEN-E2E-008; betroffene Anforderungen: [LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-36](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-37](lastenheft.md#lh-fa-37--mandantenverwaltung), [LH-QA-13](lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) |
| 2026-11-26 | Das Anlegen eines Mandanten nennt nur dessen Kennung: Das Framework regelt keinen ersten Principal und keine erste Berechtigung im neuen Mandanten, die Berechtigung `policy.manage`, die Operation `grant` des Policy-Ports, das Feld `firstPrincipal` im Ereignis `TENANT_CHANGE` und der Fehlercode `TENANT_FIRST_PRINCIPAL_INVALID` entfallen, die erste Berechtigung liegt bei der Anwendung; im Nachweis entfällt `TEN-E2E-007` (erster Principal), `TEN-E2E-008` heißt `TEN-E2E-007`; nach einem Restore wird die Löschung eines Mandanten anhand des Löschprotokolls erneut angewendet, die Sonderregel für einen Mandanten mit vernichteten Schlüsseln (`recordRestore` entfällt) entfällt; betroffene Anforderungen: [LH-FA-37](lastenheft.md#lh-fa-37--mandantenverwaltung), [LH-QA-13](lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) |
| 2026-11-26 | Lastenheft 0.41.0: Jeder Release liefert alles, was spezifiziert ist: alle Artefakte beider Matrizen, alle Provisionierungsziele (JDBC nur PostgreSQL) und beide Kompositionen der Referenzanwendung mit Kubernetes-Deployment, E2E und Leistungsmessung als Release-Gate; Nachweis je Adapter, Connector und Testkit (SPEC-307, `componentCoverage`, `START-E2E` für den Spring-Boot-Starter); „optional“ meint nur die Einbindung durch eine Anwendung; die Lieferumfang-Erklärung, die Berichtsfelder `connectorDelivery` und `runtimeDelivery` und der Wert `NOT_DELIVERED` entfallen, Release-Manifest und BOM werden gegen die Artefaktmatrizen und die geschlossene Menge der Zielkennungen geprüft, die Sicherheitsberichte der Connector-Läufe tragen `target`; andere Verzeichnisse als OpenLDAP sind kein zugesagtes Ziel; SPEC-202 Nr. 7 ist zurückgezogen, SPEC-109 erhält einen neuen Titel; betroffene Anforderungen: [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung), [LH-FA-11](lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen), [LH-FA-16](lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom), [LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), [LH-FA-28](lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel)–31, [LH-QA-24](lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) |
| 2026-11-26 | Lastenheft 0.42.0: Governance je Mandant technisch ausgeführt (Rollenkatalog mit Freigabe jeder Änderung durch eine zweite Person, Zuweisungsschranke, Zugriffsanfragen mit sieben Zuständen und fünf Gründen des Scheiterns, Funktionstrennung mit befristeten Ausnahmen, befristete Zuweisungen mit Zeitsteuerung, Rezertifizierung, Berechtigungsberichte), mit Identität im Sicherheitskontext, Berechtigungen, Audit, Ereignissen, Persistenzschema, Fehlercodes, Defaults, Schnittstellen, Governance-E2E und Sicherheitsfällen; Active Directory als Provisionierungsziel mit eigenem Connector, deaktivierten Konten ohne Passwort, Testinstanz eines AD-kompatiblen Domänencontrollers und E2E; Keycloak als Identity Provider der Referenzanwendung; Abgleich mit ORP.4 an Zugriffsanfragen, Funktionstrennung und Rezertifizierung angepasst; betroffene Anforderungen: [LH-FA-38](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), [LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [LH-FA-40](lastenheft.md#lh-fa-40--funktionstrennung-sod), [LH-FA-41](lastenheft.md#lh-fa-41--befristete-zuweisungen), [LH-FA-42](lastenheft.md#lh-fa-42--rezertifizierung), [LH-FA-43](lastenheft.md#lh-fa-43--berechtigungsberichte), [LH-FA-44](lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel), [LH-FA-05](lastenheft.md#lh-fa-05--provisionierung), [LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-23](lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e), [LH-FA-24](lastenheft.md#lh-fa-24--providerneutrale-authentisierung), [LH-FA-26](lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries), [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität), [LH-QA-36](lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e), [LH-QA-37](lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e), [LH-RB-16](lastenheft.md#lh-rb-16--active-directory-zugriff) |
| 2026-11-26 | Lastenheft 0.43.0: Eine Zugriffsanfrage entscheidet nur ein verantwortlicher Principal, dem die Policy `access.request.approve` ausdrücklich erlaubt (die Regel, nach der allein ein `DENY` die Verantwortung entzieht, entfällt); eine Änderung an einer Rolle gibt nicht frei, wessen Identität sie trägt oder offen angefragt hat; die Audit-Ereignisse der Governance tragen keine Namen, Beschreibungen oder Begründungen; die Systemrolle heißt `security-officer`; offene Anfragen scheitern beim Austritt und beim Löschen des Begünstigten in derselben Transaktion (Vertrag `IdentityRemovalParticipant`); die ersten Principals für Rollenänderungen entscheidet die Anwendung |
| 2026-11-26 | Lastenheft 0.44.0: Benennung, Verantwortung und Systemrolle allein berechtigen in der Governance weder zum Handeln noch zum Lesen; neue Berechtigung `recertification.decide` für benannte Prüfende; Verantwortliche lesen Anfragen ihrer Rolle nur mit `access.request.approve`; Kampagnen und Berichte lesen Prüfende und Security Officer nur mit ihrer Berechtigung; Ausnahmen und überfällige Positionen brauchen die Zuteilung durch die Policy; die Allowlist der Freigeber-Schlüssel und die Policy der Keycloak-Anbindung verantwortet der Security Officer des Mandanten statt des Security Owners; betroffene Anforderungen: [LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-14](lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), [LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), [LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [LH-FA-40](lastenheft.md#lh-fa-40--funktionstrennung-sod), [LH-FA-42](lastenheft.md#lh-fa-42--rezertifizierung), [LH-QA-37](lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) |
| 2026-11-26 | Lastenheft 0.45.0: Die Lizenz einer Testinstanz, die nur im Testlauf läuft und nicht weitergegeben wird, blockiert nicht und wird ausgewiesen (SPEC-196, SPEC-070, SPEC-116 `SC-11`); eine Kampagne wird nur mit Prüfenden angelegt, denen die Policy `recertification.decide` erlaubt (SPEC-312, `CAMPAIGN_INVALID`); zum Ändern der Freigabeschlüssel und der Policy der Keycloak-Anbindung hat das Framework keinen Anwendungsfall (SPEC-202); betroffene Anforderungen: [LH-QA-18](lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin), [LH-FA-42](lastenheft.md#lh-fa-42--rezertifizierung), [LH-FA-14](lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), [LH-FA-25](lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) |
| 2026-11-26 | Lastenheft 0.46.0: Das Projekt veröffentlicht keine Container-Images (SPEC-062); die Lizenzpolitik gilt für veröffentlichte Artefakte und die Images des Builds, und unveränderte Betriebssystempakete eines per Digest gepinnten Basis-Images blockieren nicht und werden ausgewiesen (SPEC-196, SPEC-070, SPEC-116 `SC-11`); betroffene Anforderungen: [LH-QA-18](lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) |
| 2026-11-26 | Lastenheft 0.47.0: Die Anwendung übergibt die Allowlist der Freigeber-Schlüssel, das Framework erfasst jede Änderung beim Übernehmen als `ALLOWLIST_CHANGE` mit den betroffenen `keyId` (SPEC-336, SPEC-123, SPEC-185, `SEC-36`); ohne Erfassung keine Übernahme und in der Instanz keine Aktivierung (SPEC-045); betroffene Anforderungen: [LH-FA-14](lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) |
| 2026-11-27 | Lastenheft 0.48.0 bis 0.51.0, Teil Organisation, Datierung und Dienstidentitäten: Organisationsbäume und Vorgesetzte mit Genehmigung durch sie, Entfall einer Zustimmung bei Sicherheitssperre und beim späteren Setzen der Vorgesetzten, Zustand `PLANNED` mit datiertem Eintritt, Austritt und Wiedereintritt in einer Zeitzone der Installation, Aufschub nach einem Restore, Dienstidentitäten mit Verantwortlicher, ruhende Beziehungen mit Bestätigung, monotoner Auswertung und unbestimmten berechneten Attributen, Ende der Ausnahmen beim Austritt, Rückkehrdatum nur mit Berechtigung zur Reaktivierung, Löschfrist des Lebenszyklus und Aufbewahrung des Audit je Installation, Ports, Fehlercodes, Audit, Persistenz, Sicherheitsfälle und E2E dazu; betroffene Anforderungen: [LH-FA-02](lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-06](lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-26](lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries), [LH-FA-27](lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen), [LH-FA-32](lastenheft.md#lh-fa-32--lebenszyklus-der-identität), [LH-FA-36](lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-37](lastenheft.md#lh-fa-37--mandantenverwaltung), [LH-FA-38](lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), [LH-FA-39](lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [LH-FA-40](lastenheft.md#lh-fa-40--funktionstrennung-sod), [LH-FA-42](lastenheft.md#lh-fa-42--rezertifizierung), [LH-FA-43](lastenheft.md#lh-fa-43--berechtigungsberichte), [LH-FA-47](lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte), [LH-FA-48](lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt), [LH-FA-49](lastenheft.md#lh-fa-49--nicht-menschliche-identitäten), [LH-QA-37](lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e), [LH-QA-38](lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten), [LH-RB-12](lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) |

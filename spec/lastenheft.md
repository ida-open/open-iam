# Lastenheft — Metadata-driven IAM/IGA

**Version:** 0.10.2 (`Major.Minor.Patch`; Entwurf, nicht akzeptiert)
**Status:** Draft
**Autor:** Projektteam (Entwurf mit KI-Unterstützung), **Datum:** 2026-11-21

---

## 1. Zweck und Geltungsbereich

Ziel ist **Open IAM als primär einbettbares, quelloffenes IAM-/IGA-Library-Framework für Kotlin/Java-Anwendungen**, auf Basis eines wiederverwendbaren, deploymentunabhängigen Kotlin/JVM-Business-Logic-Frameworks (BLF), mit kundenseitig ausschließlich deklarativ anpassbarer Fachlogik mit frei definierbarem Objektmodell, Identitätslebenszyklus, Governance, ereignisgesteuerten Prozessen, Berechnungen und Provisionierung. Zum System gehören veröffentlichbare IAM-/IGA-Libraries, der framework- und domänenunabhängige BLF-Kern, eine Embedded Runtime für modulare Monolithen, eine Distributed Runtime für Microservices sowie IAM-spezifische Backend-Funktionen, Metadatenverwaltung, Integrationsschnittstellen, Berechnungs- und Prozessverarbeitung und fachliches Audit. Beide Betriebsmodelle (einbettbare Library im modularen Monolithen und optionale Kubernetes-Microservices) sind verbindlich zu unterstützen; **ein separater IAM-Server ist keine Voraussetzung für die Embedded-Nutzung**. Die Mandanten- und Installationsstrategie ist noch nicht entschieden (siehe Offene Entscheidungen).

**Abnahmeverständnis:** Jedes funktionale Kriterium besitzt Happy Path, Boundary, Negative und expliziten Out-of-Scope. Die Szenarien sind Soll-Kriterien für eine spätere Abnahme, keine Behauptung bereits bestandener Tests. Offene Qualitäts-Zielwerte sind ausdrücklich als Vorschlag oder als „Schwellwert offen“ markiert.

### Offene Entscheidungen

Die folgenden Punkte sind vom Auftraggeber noch nicht entschieden. Bis dahin ist jede hier betroffene Größe ausdrücklich **offen**; kein Wert in diesem Dokument ist dadurch vereinbart. Vor verbindlicher technischer Abnahme ist je Punkt eine explizite Entscheidung mit dokumentiertem Verantwortlichen und Datum nachzuweisen.

| Thema | Betrifft |
|---|---|
| Mandanten-/Installationsmodell (Shared Multi-Tenancy oder Single-Tenant-Installation) | LH-FA-23, LH-QA-07, §5 |
| Anwendungs-/Web-Framework für Referenzanwendung und Server-Adapter (Kandidaten laut Entwurf: Spring Boot, Ktor) | LH-FA-10, LH-FA-27 |
| Persistenz- und Messagingprodukt | LH-FA-10, LH-QA-02 |
| Workflow-Engine | LH-FA-04 |
| Initialer Connector-Umfang | LH-FA-05, LH-FA-25 |
| Betriebs-SLOs (Zielwerte für Performance und Skalierung; Schwellwert offen) | LH-QA-05, LH-QA-06 |
| RPO/RTO (Schwellwert offen) | LH-QA-08 |
| Testhardware und Zielwerte des Lastprofils (Schwellwert offen) | LH-QA-05 |
| Mindest-Beschleunigungsquote bei zwei Workern (Schwellwert offen) | LH-QA-06 |
| Dauer des Testzeitfensters bzw. Deadline-Budgets für asynchrone Verarbeitung (Schwellwert offen) | LH-FA-11, LH-FA-22 |
| Grenzwerte für Evaluierungsschritte, Laufzeit, Rekursion und Datenvolumen der Regel-Engine (Schwellwert offen) | LH-FA-15, LH-QA-14 |
| Statischer Komplexitätsschwellwert (Schwellwert offen) | LH-FA-20 |
| Schwellenwerte und Vertrauensanker der Supply-Chain-Gates (Schwellwert offen) | LH-FA-19, LH-QA-18 |
| Uhrzeittoleranz bei der Tokenprüfung (Schwellwert offen) | LH-FA-24 |
| Unterstützte Keycloak-Version | LH-FA-25, LH-RB-07 |
| Standardverhalten bei geschütztem Attribut ohne ausdrückliche Policy-Festlegung (Ausblenden oder Verweigern) | LH-FA-06 |
| Security Owner, Verantwortliche für Risikoakzeptanz, Risiko-Matrix, Freigabeschwellen sowie Freigaberolle und maximale Gültigkeit von Ausnahmen | LH-FA-13, LH-FA-19, LH-QA-12 |
| Versionierungs- und Kompatibilitätspolitik (SemVer, Verhalten vor 1.0, Kotlin-/JDK-Supportmatrix) | LH-FA-17, LH-FA-21 |
| Positivlisten der erlaubten Step-Typen, Ausdrucksfunktionen, Regeloperatoren und Operationen eines Regelpakets | LH-QA-01, LH-FA-04, LH-FA-14 |
| Aufnahme einer Usability-Anforderung (API-Ergonomie, Dokumentation, Sprache von Fehlermeldungen), sobald eine Messmethode vereinbart ist | §5 |

## 2. Stakeholder

| Stakeholder | Rolle | Erwartung |
|---|---|---|
| Plattformbetreiber | Betrieb und Sicherheit | Kontrollierbare Deployments, Wiederanlauf und Diagnose |
| Kundenadministrator | Modellkonfiguration | Eigene Objekttypen und Regeln ohne Programmierung |
| IAM-Fachverantwortliche | Prozess- und Governance-Owner | Nachvollziehbare Identitäts- und Berechtigungsprozesse |
| Entwickler/Integrator | Framework-Embedding, API- und Connector-Nutzer | In-Process-API, versionierte Verträge und stabile Erweiterungspunkte |
| Auditor | Prüfung | Unveränderbar nachvollziehbare fachliche Ereignisse |

## 3. Funktionale Anforderungen

### LH-FA-01 — Dynamische Objektmodelle

**Beschreibung:** Kundenadministratoren können ohne Anwendungsdeployment typisierte Objekttypen, Pflichtfelder, Wertebereiche, Referenzen und Kardinalitäten als versionierte Metadaten definieren.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein berechtigter Administrator und ein Schemaentwurf mit Text-, Zahlen- und Referenzattribut liegen vor. Wenn: der Entwurf validiert und veröffentlicht und anschließend eine gültige Instanz über die API angelegt wird. Dann: die Instanz wird gegen den veröffentlichten Snapshot validiert, mit Schema-Version gespeichert und ist wieder lesbar; kein Anwendungscode und kein Deployment wurden geändert.
- **Boundary:** Gegeben: Ein optionales Attribut fehlt und eine erlaubte Referenz-Kardinalität wird exakt erreicht. Wenn: die Instanz angelegt wird. Dann: das fehlende optionale Attribut ist zulässig und die Grenzkardinalität wird akzeptiert.
- **Negative:** Gegeben: Ein Pflichtattribut fehlt oder eine Referenz überschreitet die definierte Kardinalität. Wenn: die Instanz angelegt wird. Dann: die Anfrage wird mit einem strukturierten Validierungsfehler samt Attributpfad abgelehnt; es entsteht keine Instanz.

**Out-of-Scope:** Automatische Generierung beliebiger kundeneigener UI-Komponenten.

---

### LH-FA-02 — Objekt- und Relationsverwaltung

**Beschreibung:** Objekte und Relationen können versionskontrolliert angelegt, geändert und gelöscht werden; Schreibkonflikte verhindern stille Datenverluste. Objekt- und Relationszustand wird ausschließlich über die autoritative Objektkomponente innerhalb ihrer Transaktion geändert.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein berechtigter Client liest Objekt O mit Version 5. Wenn: er mit erwarteter Version 5 ein Attribut ändert. Dann: die Änderung wird atomar gespeichert und die neue Objektversion 6 zurückgegeben.
- **Boundary:** Gegeben: Zwei Clients lesen O mit Version 5; Client A schreibt zuerst erfolgreich. Wenn: Client B danach mit erwarteter Version 5 schreibt. Dann: Client B erhält einen strukturierten Konfliktfehler mit eindeutiger Fehlerkennung (Konflikt-Status der Schnittstelle); der Zustand von A bleibt unverändert.
- **Negative:** Gegeben: Eine Relation verletzt die veröffentlichte Kardinalität oder verweist auf ein nicht existentes Ziel. Wenn: sie gespeichert werden soll. Dann: die Änderung wird vollständig abgelehnt; weder Relation noch zugehöriges Outbox-Ereignis werden angelegt.
- **Negative (autoritativer Writer):** Gegeben: Objekt- oder Relationszustand soll auf einem anderen Weg geändert werden als über die autoritative Objektkomponente innerhalb ihrer Transaktion (etwa durch einen direkten Schreibzugriff eines Adapters, Connectors oder Prozessschritts auf den Zustand). Wenn: die Änderung versucht wird. Dann: ist sie unzulässig und wird abgewiesen; der Zustand bleibt unverändert. Zusätzlich erkennt eine Architekturprüfung Umgehungen im Code.

**Out-of-Scope:** Verteilte ACID-Transaktionen über mehrere Zielsysteme.

---

### LH-FA-03 — Berechnete Attribute und DBQueue

**Beschreibung:** Deklarative Value Templates berechnen Attribute auf Basis versionierter Regeln; Änderungen an Objekten und Relationen stoßen dauerhafte, deduplizierbare Neuberechnungen an.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein veröffentlichtes azyklisches Template leitet displayName aus zwei Textfeldern ab. Wenn: eines der Quellfelder geändert wird. Dann: ein Neuberechnungsauftrag entsteht und der Zielwert wird deterministisch aktualisiert; die auslösende Version ist nachvollziehbar.
- **Boundary:** Gegeben: Dasselbe Änderungsereignis wird mindestens zweimal zugestellt. Wenn: die Queue beide Zustellungen verarbeitet. Dann: das Endergebnis entspricht einer einmaligen Verarbeitung und es entstehen keine doppelten wirksamen Änderungen.
- **Negative:** Gegeben: Ein neuer Template-Entwurf enthält eine direkte oder transitive zyklische Abhängigkeit. Wenn: die Veröffentlichung angefordert wird. Dann: die Veröffentlichung wird mit einer eindeutigen Fehlerkennung für zyklische Regelabhängigkeit abgelehnt; der zuletzt gültige Snapshot bleibt aktiv.

**Out-of-Scope:** Beliebiger Kotlin-, JavaScript-, SQL- oder Shell-Code in Templates.

---

### LH-FA-04 — Ereignisse und deklarative Prozesse

**Beschreibung:** Fachliche Ereignisse starten versionierte, persistente Prozesse mit nachvollziehbarem Status, Wiederanlauf und idempotenter Verarbeitung.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein veröffentlichter Prozess ist auf das fachliche Ereignis „Objekt geändert“ registriert. Wenn: ein passendes Ereignis erstmals verarbeitet wird. Dann: genau eine logisch eindeutige Prozessinstanz mit Definition-Version, Status und Korrelations-ID wird angelegt.
- **Boundary:** Gegeben: Ein Worker stürzt nach persistierter Schrittbearbeitung, aber vor Bestätigung ab. Wenn: der Auftrag erneut zugestellt wird. Dann: die Instanz wird aus gespeichertem Zustand fortgesetzt und der Schritt bewirkt keinen doppelten fachlichen Effekt.
- **Negative:** Gegeben: Ein Prozessentwurf enthält einen unbekannten Step-Typ oder eine nicht erlaubte Aktion. Wenn: die Veröffentlichung versucht wird. Dann: die Definition wird mit einem konkreten Validierungsfehler abgewiesen.

**Out-of-Scope:** Ausführung kundeneigener Plugins oder Skripte.

---

### LH-FA-05 — Provisionierung

**Beschreibung:** Zielsysteme werden über austauschbare Connectoren mit einem berechneten Sollzustand abgeglichen; Fehler und Wiederholungen sind kontrolliert.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Zielsystem ist angebunden und eine berechtigte Änderung erzeugt einen Provisionierungsauftrag. Wenn: der Connector die Operation erfolgreich bestätigt. Dann: der Auftrag wechselt nachvollziehbar auf erfolgreich und speichert externe Korrelation sowie Ergebnis ohne Secrets.
- **Boundary:** Gegeben: Das Zielsystem meldet einen temporären Fehler und wird nach einem Retry wieder erreichbar. Wenn: die Retry-Policy ausgeführt wird. Dann: derselbe logische Auftrag wird erneut versucht und erreicht ohne doppelte wirksame Anlage den Sollzustand, soweit das Zielsystem Idempotenz unterstützt; andernfalls erfolgt Vorab-Abgleich.
- **Negative:** Gegeben: Der Connector erhält ungültige Zugangsdaten oder einen dauerhaften Validierungsfehler. Wenn: eine Operation gestartet wird. Dann: der Auftrag erhält einen dauerhaften Fehlerstatus mit diagnostizierbarem Fehlercode; keine unendliche Retry-Schleife.

**Out-of-Scope:** Garantierte Unterstützung aller denkbaren Zielsysteme im MVP.

---

### LH-FA-06 — Governance, Autorisierung und Audit

**Beschreibung:** Objekt- und attributbezogene Aktionen unterliegen einer standardmäßig verweigernden Policy; fachliche Änderungen sind nachvollziehbar auditierbar.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Akteur besitzt eine explizite Berechtigung zur Änderung eines freigegebenen Attributs. Wenn: er die Änderung ausführt. Dann: die Mutation gelingt und ein dauerhaftes Audit-Ereignis mit Akteur, Aktion, Objektbezug, Zeit und Korrelations-ID wird erzeugt.
- **Boundary:** Gegeben: Ein Akteur darf Objekt O lesen, aber nicht das geschützte Attribut A; die Policy legt für A ausdrücklich fest, ob A ausgeblendet oder der Abruf verweigert wird. Wenn: er O abruft. Dann: genau das in der Policy für A festgelegte Verhalten tritt ein (entweder A fehlt in der Antwort oder der Abruf wird verweigert, nie beides) und keine geschützten Werte werden offengelegt. Das Standardverhalten ohne ausdrückliche Festlegung ist offen (siehe Offene Entscheidungen).
- **Negative:** Gegeben: Ein Akteur ohne Schreibberechtigung versucht eine Mutation. Wenn: die Anfrage ausgeführt wird. Dann: sie wird mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung ohne Zustandsänderung abgewiesen; die Ablehnung wird ohne geheime Nutzlast protokolliert.

**Out-of-Scope:** Vollständige regulatorische Zertifizierung ohne gesonderte Compliance-Abnahme.

---

### LH-FA-07 — Schemaversionierung und Migration

**Beschreibung:** Metadatenschemata sind unveränderlich versioniert; inkompatible Änderungen benötigen eine explizite geprüfte Migrationsstrategie.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein veröffentlichter Snapshot v1 und bestehende Instanzen sind vorhanden. Wenn: eine kompatible Erweiterung als v2 veröffentlicht wird. Dann: v1 bleibt reproduzierbar referenzierbar und neue Instanzen können v2 verwenden.
- **Boundary:** Gegeben: Ein bisher optionales Feld soll in v2 verpflichtend werden und Bestandsobjekte enthalten keinen Wert. Wenn: eine Kompatibilitätsprüfung ausgeführt wird. Dann: der Konflikt wird vor Aktivierung mit Anzahl und betroffenen Typen gemeldet; v1 bleibt gültig.
- **Negative:** Gegeben: Eine inkompatible Schemaänderung wird ohne Migrationsplan veröffentlicht. Wenn: die Veröffentlichung versucht wird. Dann: sie wird abgewiesen und Bestandsdaten bleiben unverändert.

**Out-of-Scope:** Automatische verlustfreie Migration beliebiger kundenspezifischer Daten.

---

### LH-FA-08 — Integrationsschnittstellen und Vertragsversionierung

**Beschreibung:** Versionierte APIs und asynchrone Ereignisse ermöglichen technische Adapter ohne Kopplung der Domain an konkrete Transporttechnologien.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Client sendet einen gültigen v1-Objekt-Command mit Authentifizierung und Korrelations-ID. Wenn: die API ihn verarbeitet. Dann: die dokumentierte Antwort enthält stabile Identität und Version; die Korrelations-ID wird weitergegeben.
- **Boundary:** Gegeben: Ein v1-Consumer empfängt ein Event mit einem neuen optionalen, kompatiblen Feld. Wenn: er das Event verarbeitet. Dann: bekannte Felder bleiben verarbeitbar und die dokumentierte Kompatibilitätsregel gilt.
- **Negative:** Gegeben: Ein Client sendet eine unbekannte Vertragsversion oder eine unzulässige Payload. Wenn: die Anfrage eintrifft. Dann: sie wird mit dokumentiertem Fehlercode abgewiesen; keine Mutation erfolgt.

**Out-of-Scope:** Beliebige nicht versionierte öffentliche Integrationsendpunkte.

---

### LH-FA-09 — Wiederverwendbares, deploymentunabhängiges Business Logic Framework

**Beschreibung:** Ein eigenständig nutzbarer Kotlin/JVM-Framework-Kern stellt Objektmodell, Metadaten, deklarative Regeln, Abhängigkeitsanalyse und fachliche Entscheidungen über stabile In-Process-Ports bereit. IAM-spezifische Regeln und Integrationen sind getrennte Module. Der Kern darf weder ein Kubernetes-Cluster noch einen Netzwerkdienst voraussetzen.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine unabhängige Kotlin/JVM-Beispielanwendung ohne IAM-spezifische Abhängigkeiten. Wenn: sie das Framework als Bibliothek einbindet, einen eigenen Objekttyp und ein deklaratives Regelpaket veröffentlicht und eine Regel über den In-Process-Port auswertet. Dann: erhält sie ein reproduzierbares Ergebnis, ohne Framework-Server, Kubernetes oder Remote-API-Aufruf; die Beispieldomäne enthält keine IAM-spezifischen Abhängigkeiten.
- **Boundary:** Gegeben: Eine Host-Anwendung nutzt ausschließlich den veröffentlichten Framework-API-Vertrag. Wenn: sie eine unterstützte kompatible Framework-Version einsetzt. Dann: laufen die dokumentierten Vertrags- und Konformitätstests unverändert; inkompatible Änderungen sind über eine neue Hauptversion ausgewiesen.
- **Negative:** Gegeben: Ein Modul des Framework-Kerns importiert IAM-spezifische Klassen oder einen HTTP-, Kubernetes-, Datenbank- oder Messaging-Adapter. Wenn: die Architekturprüfung ausgeführt wird. Dann: schlägt der Build mit nachvollziehbarer Abhängigkeitsverletzung fehl.

**Out-of-Scope:** Binärkompatibilität über nicht unterstützte Hauptversionen und ein beliebiges kundenseitiges Code-Plugin-System.

---

### LH-FA-10 — Vollwertiger Betrieb im modularen Monolithen

**Beschreibung:** Das Framework ist als Embedded Runtime in einer einzelnen JVM-Anwendung produktiv nutzbar. Die Host-Anwendung steuert Bootstrap, Konfiguration und Lifecycle über dokumentierte Ports. Für persistente Mutationen definiert das Framework verbindliche Anforderungen an atomare Transaktions- und Outbox-Grenzen; der Host muss einen dafür geeigneten Transaktionsadapter bereitstellen. Lokale Worker und persistente Warteschlangen dürfen verwendet werden, ohne einen verteilten Message Broker vorauszusetzen.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine monolithische Referenzanwendung mit konfiguriertem Persistenzadapter und veröffentlichtem Regelpaket. Wenn: eine Objektänderung erfolgt, die synchrone Validierung und eine nachgelagerte Neuberechnung auslöst. Dann: erfolgen Validierung und Commit atomar; die Neuberechnung wird dauerhaft eingeplant und nach Neustart wiederaufgenommen, ohne doppelte fachliche Wirkung.
- **Boundary:** Gegeben: Die Anwendung wird zwischen Commit und Verarbeitung eines persistenten Berechnungsauftrags beendet. Wenn: sie erneut gestartet wird. Dann: wird der ausstehende Auftrag wiederaufgenommen, ohne eine doppelte wirksame Änderung zu erzeugen.
- **Negative:** Gegeben: Es stehen weder Kubernetes noch Kafka, Temporal oder ein externer Framework-Service zur Verfügung. Wenn: die monolithische Referenzanwendung gestartet und die definierten Kern-Abnahmetests ausgeführt werden. Dann: darf dies nicht wegen fehlender verteilter Infrastruktur scheitern.

**Out-of-Scope:** Garantie, dass alle optionalen Enterprise-Connectoren ohne externe Zielsysteme funktionieren.

---

### LH-FA-11 — Fachliche Parität zwischen Embedded und Distributed Runtime

**Beschreibung:** Dieselben veröffentlichten Metadaten- und Regelpakete müssen ohne fachliche Anpassung in Monolith und Microservices verwendbar sein. Die Auswertung verwendet dieselbe versionierte Engine und dieselbe fachliche Semantik. Infrastrukturabhängige Zustellungs- und Latenzunterschiede sind ausdrücklich zulässig.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein fixierter Schema- und Regel-Snapshot sowie identische Anfangsdaten und eine Folge von Commands. Wenn: die Konformitätssuite dieselbe Folge in beiden Betriebsmodellen ausführt und alle asynchronen Aufträge abgeschlossen sind. Dann: stimmen die kanonisch normalisierten fachlichen Objektzustände, Berechnungsresultate und Entscheidungen überein.
- **Boundary:** Gegeben: In der Distributed Runtime werden Ereignisse wiederholt oder in unterschiedlicher zulässiger Reihenfolge zugestellt. Wenn: die Verarbeitung innerhalb des dokumentierten Testzeitfensters abgeschlossen wird (Dauer des Zeitfensters: Schwellwert offen). Dann: stimmt nach vollständiger Verarbeitung das fachliche Endergebnis mit dem der Embedded Runtime überein; technische Event-IDs und Zeitstempel dürfen abweichen. Wird das Zeitfenster überschritten, gilt der Test als fehlgeschlagen, nicht als bestanden.
- **Negative:** Gegeben: Eine Regel liefert in den Betriebsmodellen unterschiedliche fachliche Ergebnisse. Wenn: der gemeinsame Konformitätstest läuft. Dann: schlägt er mit Regelversion, Eingabedaten und einem fachlichen Ergebnis-Diff fehl; eine Veröffentlichung der betroffenen Runtime-Version wird blockiert.

**Out-of-Scope:** Identische Transaktionsgrenzen, Antwortzeiten oder globale ACID-Garantien zwischen Monolith und verteilten Diensten.

---

### LH-FA-12 — Zentrale Verwaltung und Nachvollziehbarkeit der Geschäftslogik

**Beschreibung:** Sämtliche kundenspezifischen Geschäftsentscheidungen werden ausschließlich über einen logisch zentralen, versionierten deklarativen Regelkatalog definiert. Technische Adapter und Connectoren dürfen keine eigenen kundenspezifischen Geschäftsentscheidungen enthalten. Der Katalog ermöglicht Abhängigkeitsanalyse, Simulation und Erklärung von Entscheidungen in beiden Betriebsmodellen. „Zentral“ bezeichnet die autoritative Definition und Veröffentlichung, nicht einen verpflichtenden zentralen Netzwerkdienst; die Embedded Runtime kann freigegebene Snapshots lokal laden.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine Regel zur Rollenzuweisung ist mit Version und Abhängigkeiten veröffentlicht. Wenn: ein berechtigter Anwender eine Teständerung simuliert. Dann: werden betroffene Objekte, die verwendete Regelversion, die begründete Entscheidung und die erwarteten Folgeaktionen angezeigt, ohne produktive Daten zu verändern.
- **Boundary:** Gegeben: Während einer laufenden Auswertung wird eine neue Regelversion veröffentlicht. Wenn: die Auswertung abgeschlossen wird. Dann: verwendet sie durchgängig den bei Start fixierten Snapshot; neue Auswertungen dürfen die neue freigegebene Version verwenden.
- **Negative:** Gegeben: Ein Connector oder Prozessadapter versucht eine kundenspezifische fachliche Entscheidung außerhalb des Katalogs zu implementieren oder ein Regelpaket enthält ausführbaren Kundencode. Wenn: Architektur- bzw. Publish-Validierung ausgeführt wird. Dann: wird die unzulässige Erweiterung zurückgewiesen; ein Gate-Test erkennt zusätzlich die verbotene Abhängigkeit.

**Out-of-Scope:** Automatisches Verstehen und Migrieren beliebiger bestehender OIM-Skripte.

---

### LH-FA-13 — Nachvollziehbares Threat Modeling

**Beschreibung:** Für Framework, IAM-/IGA-Anwendung, Embedded Runtime und Distributed Runtime werden schützenswerte Assets, Datenflüsse, Vertrauensgrenzen, Bedrohungen nach STRIDE, Risiken, Gegenmaßnahmen und Verifikationsnachweise versioniert dokumentiert. Jede Bedrohung besitzt eine eindeutige ID und einen verantwortlichen Owner. Änderungen an Trust Boundaries, Berechtigungsmodellen, Rule-Operationen oder externen Schnittstellen lösen eine Neubewertung vor Freigabe aus.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine neue Connector-Schnittstelle mit Datenfluss und Verantwortlichem. Wenn: die Architekturänderung zur Freigabe vorgelegt wird. Dann: existieren ein aktualisiertes Datenflussdiagramm, eine STRIDE-Bewertung, Risikoentscheidungen und referenzierte Kontrollen/Tests; offene hohe oder kritische Risiken besitzen einen dokumentierten Freigabeentscheid.
- **Boundary:** Gegeben: Eine rein redaktionelle Änderung ohne Einfluss auf Assets, Datenflüsse oder Vertrauensgrenzen. Wenn: der Security-Impact-Check durchgeführt wird. Dann: wird „kein Modell-Update erforderlich“ mit Begründung und Reviewer dokumentiert, ohne das Modell künstlich zu ändern.
- **Negative:** Gegeben: Eine neue Trust Boundary oder eine Regeloperation mit privilegierter Wirkung ohne Threat-Model-Eintrag. Wenn: das Security-Review-Gate läuft. Dann: scheitert die Freigabe mit Verweis auf die fehlende Bedrohungsanalyse.

**Out-of-Scope:** Garantie vollständiger Angriffserkennung oder automatische Sicherheitsfreigabe durch ein Tool.

---

### LH-FA-14 — Integrität und Freigabe deklarativer Regelpakete

**Beschreibung:** Regelpakete werden vor Aktivierung hinsichtlich Syntax, Typen, zulässigen Operatoren, Abhängigkeiten, Berechtigungen und Integrität geprüft. Erstellung, Prüfung und Freigabe privilegierter Regeländerungen werden getrennt autorisiert und auditiert. Eine Runtime akzeptiert nur freigegebene, unveränderliche Pakete mit nachgewiesenem Digest und autorisierter Herkunft.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein validiertes Regelpaket mit korrektem Digest und nachweisbarer Freigabe durch einen berechtigten Freigeber. Wenn: die Runtime den Snapshot aktiviert. Dann: wird genau diese Paketversion geladen und ihre Herkunft im Audit nachgewiesen.
- **Boundary:** Gegeben: Eine Veröffentlichung findet während einer laufenden Auswertung statt. Wenn: beide Versionen gültig sind. Dann: bleibt die laufende Auswertung an den bisherigen Snapshot gebunden; der Versionswechsel erfolgt atomar nur für neue Auswertungen.
- **Negative:** Gegeben: Ein Paket wurde nach Freigabe manipuliert, ist nicht freigegeben oder enthält einen nicht zugelassenen Operator. Wenn: Laden oder Veröffentlichung versucht wird. Dann: wird es vor jeder fachlichen Wirkung abgelehnt, der letzte gültige Snapshot bleibt aktiv und der Vorfall wird auditiert.

**Out-of-Scope:** Kundenseitige Skripte, SQL-Ausführung und beliebige Code-Plugins.

---

### LH-FA-15 — Durchsetzung von Sicherheitsgrenzen und Missbrauchsschutz

**Beschreibung:** Kritische Objekt-, Rollen- und Provisionierungsoperationen erfordern durchgängig Authentisierung, kontextbezogene Autorisierung, überprüfbare Service-Identität (Distributed Runtime) und Least-Privilege-Rechte. Externe Daten und Connector-Ergebnisse sind unvertrauenswürdig. Die Regel-Engine begrenzt Rechenaufwand und Speicherverbrauch; Audit und Telemetrie dürfen keine Secrets offenlegen.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein autorisierter Request mit gültigem Kontext und freigegebenem Regel-Snapshot. Wenn: eine Berechtigungsänderung ausgeführt wird. Dann: wird die Autorisierung vor Mutation und Provisionierung geprüft; die Entscheidung ist im getrennten Audit mit korrelierbarer ID nachweisbar.
- **Boundary:** Gegeben: Eine gültige Regel erreicht die dokumentierte Grenze für Evaluierungsschritte oder Laufzeit (Grenzwerte: Schwellwert offen). Wenn: sie ausgewertet wird. Dann: beendet die Engine die Auswertung innerhalb der festgelegten Ressourcenbegrenzung deterministisch und ohne partielle Mutation.
- **Negative:** Gegeben: Ein unberechtigter Principal, eine manipulierte Nachricht, ein Replay ohne gültige Idempotenz oder ein Connector-Resultat mit unzulässigem Attribut. Wenn: die Operation verarbeitet wird. Dann: wird sie abgelehnt beziehungsweise dedupliziert; es entsteht keine unautorisierte Berechtigung und keine Secret-Ausgabe.

**Out-of-Scope:** Vollständige Kompromittierungssicherheit innerhalb einer gemeinsamen JVM; Modulgrenzen des Builds sind keine Sandbox.

---

### LH-FA-16 — Modulare Maven-Publikation und BOM

**Beschreibung:** Das generische Kotlin/JVM Business Logic Framework wird als versionierte Maven-Artefakte mit expliziten öffentlichen APIs und einem importierbaren BOM ausgeliefert. Die Embedded Runtime bleibt ohne Kubernetes, Kafka, Spring oder Netzwerk nutzbar; Distributed Runtime und Integrationen bleiben optionale Artefakte. Die endgültige Zahl und die Namen der veröffentlichten Funktionsartefakte werden durch die geprüfte Modulmatrix festgelegt, nicht durch eine starre Anzahl.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein externes Gradle-Kotlin-DSL-Projekt und ein externes Maven-Projekt, die das BOM einer veröffentlichten Version importieren. Wenn: beide Projekte das Embedded-Runtime-Artefakt und einen freigegebenen Adapter ohne Einzelversionen auflösen. Dann: stammen alle BLF-Artefaktversionen aus dem BOM, die Beispielanwendung kompiliert und der Embedded-Smoke-Test läuft ohne Distributed-Infrastruktur.
- **Boundary:** Gegeben: Eine Veröffentlichung mit noch nicht implementiertem optionalem Adapter. Wenn: das BOM erzeugt wird. Dann: verwaltet es ausschließlich tatsächlich publizierte, im selben Release validierte BLF-Artefakte; nicht veröffentlichte Artefakte werden weder referenziert noch stillschweigend als verfügbar behauptet.
- **Negative:** Gegeben: Ein fehlender BOM-Eintrag, eine nicht existierende publizierte Version, ein zirkulärer Modulbezug oder eine direkte Spring-/Kafka-/Kubernetes-Abhängigkeit des Framework-Kerns. Wenn: die Release-Prüfung läuft. Dann: scheitert die Veröffentlichung mit einer eindeutigen Diagnose.

**Out-of-Scope:** Veröffentlichung sämtlicher vorgeschlagener Adapter bereits im ersten Release; Verwaltung aller Drittanbieter-Abhängigkeiten der Kundenanwendung.

---

### LH-FA-17 — Kompatibilität und reproduzierbare Framework-Releases

**Beschreibung:** Öffentliche JVM-/Kotlin-APIs, Maven-POMs und BOM werden als gemeinsam getesteter Release-Train mit einheitlicher Framework-Version veröffentlicht. Kompatibilitätsprüfungen erkennen unerlaubte Binär-/API-Brüche; externe Verbraucherprojekte validieren Maven- und Gradle-Integration. Veröffentlichte Versionen werden nicht nachträglich überschrieben.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Release-Kandidat mit identischer Version aller enthaltenen BLF-Artefakte. Wenn: API-, Metadaten-, Dependency-, Gradle-/Maven-Consumer- und Runtime-Conformance-Gates bestehen. Dann: werden Artefakte, BOM und Provenienz unter unveränderlichen Koordinaten veröffentlicht.
- **Boundary:** Gegeben: Ein bewusst inkompatibles API-Release. Wenn: die Version gemäß festgelegter Kompatibilitätspolitik erhöht und eine Migrationsnotiz erstellt wurde. Dann: ist die Veröffentlichung nach ausdrücklicher Freigabe zulässig; eine neue Version ersetzt keine bereits veröffentlichte Version.
- **Negative:** Gegeben: Ein unerlaubter Binärbruch, fehlende POM-Transitivität, ein verwaister BOM-Eintrag oder eine Runtime mit abweichender Engine-Version. Wenn: der Release-Gate läuft. Dann: wird die Veröffentlichung blockiert.

**Out-of-Scope:** Garantie vollständiger Drittanbieter-Kompatibilität allein durch ein Maven BOM.

---

### LH-FA-18 — SBOM pro veröffentlichtem Framework-Artefakt und Release

**Beschreibung:** Jede tatsächlich veröffentlichte Framework-Bibliothek wird mit einer maschinenlesbaren, auf genau den Build bezogenen SBOM im Format gemäß LH-RB-06 ausgeliefert; zusätzlich entsteht eine aggregierte Release-SBOM. Die SBOM beschreibt aufgelöste Komponenten, Versionen, Dependency-Beziehungen, Herkunft soweit ermittelbar und den Bezug zum veröffentlichten Artefakt. Sie ist kein Ersatz für eine kundenspezifische Anwendungs-/Container-SBOM.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein erfolgreich gebautes und zur Veröffentlichung vorgesehenes JAR. Wenn: der Release-Prozess läuft. Dann: werden eine schema-valide, eindeutig auf das JAR und seine Prüfsumme bezogene Artefakt-SBOM sowie eine aggregierte Release-SBOM erzeugt und zusammen mit dem Release archiviert.
- **Boundary:** Gegeben: Nicht veröffentlichte Build-Module und rein deklarative Maven-BOM-POMs. Wenn: die SBOM-Erzeugung läuft. Dann: werden sie nicht fälschlich als ausführbare JARs behandelt; für POM-/BOM-Artefakte wird ein dokumentierter Metadaten-/SBOM-Nachweis gemäß Publikationspolicy erstellt. Optionale Adapter erscheinen nur, wenn tatsächlich veröffentlicht.
- **Negative:** Gegeben: Eine erforderliche SBOM fehlt, ist formal ungültig, enthält unaufgelöste Komponenten ohne dokumentierte Ausnahme oder trägt einen unpassenden Artefakt-Digest. Wenn: die Release-Prüfung läuft. Dann: wird die Veröffentlichung blockiert.

**Out-of-Scope:** SBOM der kundenseitigen Host-Anwendung, Containerimages oder Infrastruktur, sofern diese nicht selbst Teil eines vom Projekt veröffentlichten Release-Artefakts sind.

---

### LH-FA-19 — Software-Supply-Chain-Prüfung und nachvollziehbare Release-Herkunft

**Beschreibung:** Der Release-Prozess prüft veröffentlichte Abhängigkeiten auf bekannte Schwachstellen und Lizenzkonflikte, archiviert Ergebnisse und genehmigte befristete Ausnahmen und verknüpft SBOM, Artefakt-Digest, Build-Provenance und Signaturnachweis. Ein Schwachstellenbefund darf nicht allein anhand eines Scores ohne dokumentierte Policyentscheidung freigegeben werden.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Release mit reproduzierbarer Build-Identität. Wenn: der Release-Prozess abgeschlossen ist. Dann: sind SBOM, Prüfsummen, Scanbericht, Lizenzbericht und verifizierbare Herkunfts-/Signaturnachweise vorhanden und die definierte Release-Policy ist erfüllt.
- **Boundary:** Gegeben: Eine nicht ausnutzbare oder falsch zugeordnete Schwachstelle. Wenn: sie im Release-Prozess behandelt wird. Dann: ist das nur über eine nachweisbare, befristete und autorisierte Ausnahme mit Begründung und Ablaufdatum möglich.
- **Negative:** Gegeben: Fehlende Provenance, ungültige Signatur, unzulässige Lizenz oder ein nicht genehmigter Policy-Verstoß. Wenn: das Release-Gate läuft. Dann: schlägt es fehl; es wird nichts publiziert.

**Out-of-Scope:** Zusicherung der Abwesenheit unbekannter Schwachstellen oder Garantie vollständiger Reproduzierbarkeit auf beliebiger Kundeninfrastruktur.

---

### LH-FA-20 — Durchsetzbare Architektur- und SOLID-Regeln

**Beschreibung:** Das generische Kotlin/JVM-Framework setzt SOLID über dokumentierte Verantwortlichkeiten, explizite Ports, kontrollierte Modulabhängigkeiten, gemeinsame Adapterverträge und verbindliche Architektur-Reviews durch. Die zentrale deklarative Geschäftslogik darf nicht in Adaptern, Controllern oder Connectoren dupliziert werden.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine neue Adapterimplementierung für einen Port. Wenn: sie gegen denselben Port-Contract wie die bestehenden Adapter geprüft wird. Dann: erfüllt sie die fachlichen Invarianten der Embedded und der Distributed Runtime; Architektur- und Contract-Gates bestehen.
- **Boundary:** Gegeben: Eine Klasse überschreitet den statischen Komplexitätsschwellwert (Wert: Schwellwert offen) und besitzt eine begründete, befristete Ausnahme. Wenn: das CI-Gate läuft. Dann: akzeptiert es die Überschreitung nur mit dokumentiertem Owner, Geltungsbereich und Ablaufdatum der Ausnahme; ein fachliches Review bleibt erforderlich.
- **Negative:** Gegeben: Ein Kernmodul importiert Spring, Kafka oder JPA, oder ein Connector führt kundenspezifische Berechtigungsentscheidungen aus. Wenn: das Architektur-Gate läuft. Dann: schlägt es mit identifizierbarer Regelverletzung fehl.

**Out-of-Scope:** Vollständiger maschineller Beweis aller SOLID-Prinzipien.

---

### LH-FA-21 — Port-Contracts und API-Kompatibilität

**Beschreibung:** Jeder austauschbare Driven Adapter erfüllt einen versionierten Port-Vertrag mit Vorbedingungen, Nachbedingungen, Fehlern, Transaktions- und Idempotenzsemantik. Öffentliche Maven-APIs werden auf Binärkompatibilität geprüft; inkompatible Änderungen benötigen eine explizite Versionsentscheidung.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Zwei Implementierungen desselben Ports und ein kompatibler Release-Kandidat. Wenn: dieselben Contract-Fixtures und der API-Diff laufen. Dann: bestehen beide Implementierungen die identischen Fixtures und der API-Diff meldet keinen Bruch.
- **Boundary:** Gegeben: Eine bewusst inkompatible API-Änderung mit dokumentiertem Breaking-Change-Entscheid und korrekter Versionsanhebung. Wenn: der Release freigegeben werden soll. Dann: ist die Freigabe zulässig.
- **Negative:** Gegeben: Eine Adapterimplementierung verletzt die vereinbarte Fehler- oder Idempotenzsemantik, oder ein Release enthält einen nicht freigegebenen ABI-Bruch. Wenn: Contract-Test bzw. Release-Gate laufen. Dann: blockiert das Gate.

**Out-of-Scope:** Erzwingen identischer technischer Latenzen oder interner Algorithmen der Adapter.

---

### LH-FA-22 — End-to-End-Tests für beide Framework-Runtimes

**Beschreibung:** Vollständige generische Framework-Abläufe werden vom öffentlichen Driving Port bis zum autoritativen Objektzustand, Audit, Outbox, Prozess und simulierten externen Zielsystem mit **denselben fachlichen Szenariodefinitionen** für Embedded und Distributed Runtime geprüft. Embedded muss ohne Kubernetes, Kafka oder Temporal testbar sein; Distributed erhält zusätzliche Infrastruktur-/Netzwerkprüfungen.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein generisches Objekt wird erstellt und regelgesteuert geändert, nach derselben fachlichen Szenariodefinition. Wenn: das Szenario auf Embedded und Distributed Runtime ausgeführt wird. Dann: liefern beide denselben normalisierten Objektzustand, dieselben fachlichen Entscheidungen und dieselben externen Wirkungen.
- **Boundary:** Gegeben: Ein asynchroner Prozess. Wenn: die Prüfung auf sein Ergebnis wartet. Dann: wartet sie zustandsbasiert bis zu einem definierten Deadline-Budget (Wert: Schwellwert offen) und vergleicht keine instabilen technischen Zeitstempel oder internen Event-Reihenfolgen.
- **Negative:** Gegeben: Eine Runtime erzeugt einen abweichenden fachlichen Effekt oder eine fehlende Audit-/Outbox-Wirkung, oder ein Test wird ohne Laufnachweis als bestanden markiert. Wenn: die E2E-Suite läuft. Dann: blockiert das Gate.

**Out-of-Scope:** UI-Tests und konkrete Joiner-Mover-Leaver-Fachprozesse der IAM-/IGA-Anwendung.

---

### LH-FA-23 — Wiederanlauf-, Sicherheits- und Release-E2E

**Beschreibung:** Verbindliche E2E-Fälle decken Regelpaket-Freigabe, Snapshot-Pinning, Fehler/Wiederanlauf, Idempotenz, konkurrierende Änderungen, unberechtigte Zugriffe, Audit und Secret-Redaction ab. Release-Gates unterscheiden schnelle Embedded-Smokes, vollständige Dual-Runtime-Suites und zusätzliche Distributed-Infrastrukturtests.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Provisionierungsauftrag wird nach simuliertem Crash wiederholt. Wenn: der Wiederanlauf abgeschlossen ist. Dann: ist genau eine fachliche Wirkung entstanden; Zustand, Audit und Outbox bleiben konsistent.
- **Boundary:** Gegeben: Das Mandantenmodell ist noch nicht entschieden. Wenn: die E2E-Suite läuft. Dann: sind der mandantenübergreifende Zugriffstest und der zugehörige E2E-Fall als **BLOCKED** sichtbar ausgewiesen, weder als bestanden noch als übersprungen; vollständig ausführbar sind sie erst nach Entscheidung des Mandantenmodells.
- **Negative:** Gegeben: Ein unberechtigter Request oder ein manipuliertes Regelpaket. Wenn: er bzw. es in der E2E-Suite verarbeitet wird. Dann: entsteht weder eine Mutation noch ein Outbox-Auftrag noch ein externer Effekt; entsteht eine solche Wirkung, schlägt der E2E-Test fehl.
- **Negative (Release-Freigabe):** Gegeben: Das Mandantenmodell ist noch nicht entschieden und der mandantenübergreifende Zugriffstest bzw. der zugehörige E2E-Fall steht auf BLOCKED. Wenn: eine Release-Freigabe angefordert wird. Dann: wird sie verweigert; ein BLOCKED-Fall wird weder als bestanden gewertet noch stillschweigend übersprungen.

**Out-of-Scope:** Ersatz von Unit-, Port-Contract-, Security-Negativ- oder Performance-Tests.

---

### LH-FA-24 — Providerneutrale Authentisierung

**Beschreibung:** Aufrufer werden über OIDC-Access-Tokens authentisiert, ohne die Anwendungsfälle an einen bestimmten Identity Provider zu koppeln; der Anwendungsfall erhält einen providerneutralen Sicherheitskontext.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein gültiges OIDC-Access-Token. Wenn: es geprüft wird. Dann: wird es als providerneutraler Sicherheitskontext an einen autorisierten Anwendungsfall übergeben.
- **Boundary:** Gegeben: Eine Schlüsselrotation, eine Uhrzeitabweichung innerhalb der explizit festgelegten Toleranz (Wert: Schwellwert offen) oder ein ablaufendes Token. Wenn: das Token geprüft wird. Dann: folgt das Ergebnis der dokumentierten Toleranz- und Rotationsregel; eine Uhrzeitabweichung innerhalb der Toleranz führt nicht zur Abweisung, ein abgelaufenes Token außerhalb der Toleranz wird abgewiesen.
- **Negative:** Gegeben: Falscher Issuer oder falsche Audience, ungültige Signatur, abgelaufenes Token oder ID-Token statt Access-Token. Wenn: die Anfrage eintrifft. Dann: wird sie abgewiesen, bevor eine Mutation erfolgt.

**Out-of-Scope:** Keycloak als Pflicht-IdP oder IAM-Fachautorisierung allein aus Realm-Rollen.

---

### LH-FA-25 — Keycloak als optionales Provisionierungsziel

**Beschreibung:** Keycloak ist ein optionales Provisionierungsziel: Ein Connector setzt kataloggesteuerte Berechtigungsänderungen in Keycloak um und verifiziert den Zielzustand (Randbedingung: LH-RB-07).

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine autorisierte, kataloggesteuerte Berechtigungsänderung erzeugt einen Provisionierungsauftrag. Wenn: der Connector ihn ausführt. Dann: ist die Änderung in Keycloak umgesetzt und der Connector hat den Zielzustand verifiziert.
- **Boundary:** Gegeben: Eine Wiederholung nach Timeout, eine bereits vorhandene Zuordnung oder ein Rate Limit des Zielsystems. Wenn: der Auftrag erneut ausgeführt wird. Dann: entsteht keine doppelte fachliche Wirkung.
- **Negative:** Gegeben: Fehlende Adminrechte, unbekannte Realm-Zuordnung oder ein dauerhaft fehlerhafter Zielzustand. Wenn: der Auftrag ausgeführt wird. Dann: endet er in einem nachvollziehbaren Fehler bzw. in Quarantäne, nicht in stillschweigendem Erfolg.

**Out-of-Scope:** Eine globale ACID-Transaktion mit Keycloak; generische Keycloak-Verwaltung im BLF-Kern.

---

### LH-FA-26 — IAM-/IGA-Funktionen als einbettbare Libraries

**Beschreibung:** Kotlin-/Java-Hostanwendungen binden benötigte IAM-/IGA-Module direkt über veröffentlichte Maven-Artefakte ein und nutzen typisierte In-Process-APIs ohne separaten IAM-Server.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine externe JVM-Consumer-Anwendung bindet IAM-API, Identity und Access sowie Embedded Runtime ein. Wenn: sie die Ports initialisiert und einen autorisierten Identitäts- und Berechtigungsanwendungsfall ausführt. Dann: läuft dieser vollständig in-process.
- **Boundary:** Gegeben: Nur ein Teil der IAM-Module wird eingebunden. Wenn: die Anwendung gebaut und gestartet wird. Dann: sind unbenutzte Module, Keycloak, Kafka, Kubernetes, Spring und ein Remote-IAM-Server keine Pflichtabhängigkeiten.
- **Negative:** Gegeben: Eine Port-Implementierung fehlt oder die Modulversionen sind inkompatibel. Wenn: die Anwendung gebaut oder gestartet wird. Dann: entsteht ein eindeutiger Bootstrap-/Buildfehler, kein stillschweigender Remote-Fallback.

**Out-of-Scope:** Ein zwingend separat betriebener IAM-Server oder beliebiger kundenseitiger ausführbarer Regelcode.

---

### LH-FA-27 — Öffentliche IAM-Library-API und optionale Betriebsadapter

**Beschreibung:** Die IAM-Library stellt eine öffentliche, versionierte API bereit, die embedded und über optionale Betriebsadapter (Distributed-/Server-Adapter) nutzbar ist; Java-Consumer verwenden sie ohne Kotlin-spezifische Annahmen.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Derselbe fachliche IAM-Anwendungsfall und die veröffentlichte IAM-API. Wenn: er embedded und über den optionalen Distributed-/Server-Adapter ausgeführt wird. Dann: stimmen Ergebnisse und Sicherheitsinvarianten überein.
- **Boundary:** Gegeben: Ein Java-Consumer. Wenn: er die dokumentierten Java-kompatiblen API-Oberflächen nutzt. Dann: benötigt er keine Kotlin-spezifischen Compilerannahmen.
- **Negative:** Gegeben: Eine Breaking Change ohne Versions-/ABI-Prüfung oder eine Adapterabhängigkeit im IAM-Domänenkern. Wenn: das Release- bzw. das Architektur-Gate läuft. Dann: blockiert das Release-Gate die Veröffentlichung bzw. schlägt das Architektur-Gate fehl.

**Out-of-Scope:** Pflicht-HTTP-Aufrufe innerhalb der eingebetteten IAM-Library.

---

## 4. Nichtfunktionale Anforderungen und Randbedingungen

### LH-QA-01 — Sicherheit: ausschließlich deklarative Kundenlogik

- **Anforderung:** Keine vom Kunden eingereichten Skripte, SQL-Fragmente, Binärplugins, dynamische Klassen oder nicht freigegebenen Funktionsaufrufe werden ausgeführt; jeder Ausdruck hat Positivliste, Typprüfung und Ressourcenbudget.
- **Messmethode:** Automatisierte Positiv-/Negativtests mit erlaubten Funktionen sowie Shell-/SQL-/Reflection-Payloads; Publish muss unzulässige Konstrukte zurückweisen, ohne sie auszuführen.

### LH-QA-02 — Zuverlässigkeit und Wiederanlauf

- **Anforderung:** Nach bestätigter Objektmutation dürfen Objektzustand, Outbox-Ereignis und fachlicher Audit-Nachweis nicht auseinanderfallen; Queue-Aufträge müssen nach Neustart erneut zustellbar sein.
- **Messmethode:** Integrationstest mit erzwungenem Prozessabbruch vor/nach Commit und erneutem Worker-Start; Datenbankzustand, Outbox und Queue gegen erwartete Zustände vergleichen.

### LH-QA-03 — Observability und Datenschutz

- **Anforderung:** Alle laufenden Anwendungen (Monolith und Microservices) exportieren Traces, Metriken und Logs über die in LH-RB-03 vorgegebene Telemetrie-Schnittstelle; Telemetrie enthält keine Passwörter, Tokens, vollständigen Attributwerte oder sonstige Geheimnisse.
- **Messmethode:** End-to-End-Test mit Test-Empfänger der Telemetrie; Korrelation über HTTP, Events und Worker nachweisen; Payload-Scanner mit synthetischen Secrets muss null Treffer ergeben.

### LH-QA-04 — Architekturkonformität: Schichtung und Abhängigkeitsrichtung

- **Anforderung:** Domain-Module sind unabhängig von Frameworks, Adaptern, Datenbank-Clients, Messaging-Clients und Telemetrie-Clients; Driving Adapters rufen Inbound Ports auf, Driven Adapters implementieren Outbound Ports. Die Durchsetzung im Pull-Request-Gate und die Behandlung von Ausnahmen regelt LH-QA-19.
- **Messmethode:** Abhängigkeitsprüfung des Build-Systems und automatisierte Import-/Architekturtests; bewusst eingeführte verbotene Abhängigkeit muss den Check fehlschlagen lassen.

### LH-QA-05 — API-Performance (Abnahmeziel noch zu beschließen)

- **Anforderung:** Zielwerte sind nicht vereinbart (Schwellwert offen). Vorgeschlagenes Abnahmeprofil: p95 <= 500 ms für Einzelobjekt-Leseoperationen (Abruf eines Objekts über seine Identität) und p95 <= 800 ms für Einzelobjekt-Mutationen (Änderung eines Attributs mit erwarteter Version, wie im Happy Path von LH-FA-02) bei 100 Requests/s über 15 Minuten; ohne externe Provisionierungsdauer. Diese Werte sind **Vorschläge, keine vereinbarten SLOs**.
- **Messmethode:** Reproduzierbarer Lasttest mit definiertem Datensatz (100.000 Objekte, 10 Attribute je Objekt), Testhardware (Spezifikation offen), Cache-Warmup und Ergebnisprotokoll; vor Vertragsabnahme Zielwerte bestätigen.

### LH-QA-06 — Skalierbarkeit und Queue-Verarbeitung (Abnahmeziel noch zu beschließen)

- **Anforderung:** Vorgeschlagenes Abnahmeprofil: Bei 10.000 unabhängigen Recalculation-Jobs ist der Durchsatz mit zwei Workern höher als mit einem Worker, ohne Ergebnisabweichungen oder doppelte wirksame Änderungen. Die Mindest-Beschleunigungsquote ist nicht vereinbart (Schwellwert offen).
- **Messmethode:** Vergleichstest mit einem und zwei Worker-Replikaten bei identischem Datensatz; Durchsatz, Fehler, Duplikatwirkungen und Queue-Restbestand messen.

### LH-QA-07 — Berechtigungsisolation

- **Anforderung:** Ein nicht autorisierter Akteur darf keine fremden oder geschützten Objekte/Attribute über API, Eventpayloads oder Fehlermeldungen auslesen; Deny-by-default gilt für Schreibzugriffe.
- **Messmethode:** Rollenmatrix-basierte Negativtests für Lesen, Schreiben, Listen, Referenzen und Fehlermeldungen; gezielte Cross-Tenant-Tests erst nach Festlegung des Tenant-Modells.

### LH-QA-08 — Betrieb und Wiederherstellbarkeit

- **Anforderung:** Persistente Daten sind durch dokumentierte Backup-/Restore-Verfahren wiederherstellbar; ein Restore muss Konsistenz von Objekten, Schemaversionen, Outbox, Audit und Jobs erhalten. Konkrete RPO/RTO: Schwellwert offen.
- **Messmethode:** Wiederherstellung in isolierter Testumgebung; referenzielle Konsistenz und Replay-/Idempotenzverhalten prüfen; RPO/RTO nach Betriebsentscheidung als messbare Grenzwerte ergänzen.

### LH-QA-09 — Embedded-Betrieb ohne verteilte Infrastruktur

- **Anforderung:** Alle Kernfunktionen des Business Logic Frameworks sind innerhalb eines einzelnen JVM-Prozesses aufrufbar. Verteilte Laufzeitkomponenten sind optionale Adapter; die Embedded Runtime ist kein reiner Demo- oder Testmodus.
- **Messmethode:** CI-Test der monolithischen Referenzanwendung ohne Kubernetes, Broker oder Workflow-Server; Ausführung der funktionalen Konformitätssuite einschließlich Neustart- und Wiederanlaufszenario.

### LH-QA-10 — Betriebsmodellübergreifende Konformität

- **Anforderung:** Für identische, versionierte Regelpakete, Anfangszustände und fachliche Eingaben liefern Embedded und Distributed Runtime nach Abschluss aller ausstehenden Aufträge identische kanonische fachliche Ergebnisse.
- **Messmethode:** Parametrisierte gemeinsame Testfälle mit Ergebnis-Diff für Objektzustand, Regelentscheidung, Fehlercode und Abhängigkeitseffekte; absichtliche Abweichung muss den Quality Gate fehlschlagen lassen.

### LH-QA-11 — Zentralität und Regeltransparenz

- **Anforderung:** Jede kundenspezifische fachliche Entscheidung ist auf eine veröffentlichte Regeldefinition und Version zurückführbar. Regeländerungen lassen sich vor Aktivierung validieren und simulieren; technische Connectoren führen Entscheidungen nur aus.
- **Messmethode:** Automatisierte Prüfungen für Snapshot-Pinning, Entscheidungsprotokolle, Simulation ohne Seiteneffekt, Abhängigkeitsanalyse und verbotene Geschäftslogik in Adaptern.

### LH-QA-12 — Threat-Model-Abdeckung und Security-Gates

- **Anforderung:** Jede produktive Trust Boundary und jeder privilegierte Datenfluss muss einem versionierten Threat Model zugeordnet sein; jede als hoch/kritisch eingestufte Bedrohung benötigt eine geprüfte Gegenmaßnahme oder eine ausdrücklich autorisierte, befristete Risikoakzeptanz.
- **Messmethode:** Review der DFDs, Bedrohungs-IDs und Traceability-Matrix; CI prüft fehlende Pflichtfelder/Referenzen. Fachliches Security-Review bleibt erforderlich.

### LH-QA-13 — Regelpaket-Integrität und Privilegientrennung

- **Anforderung:** Veröffentlichte Pakete sind unveränderlich und gegen Manipulation verifizierbar. Privilegierte Regeländerungen erfordern getrennte Rollen für Erstellung und Freigabe; die Engine akzeptiert keine ungeprüften Snapshots.
- **Messmethode:** Manipulations-, Rollenmissbrauchs-, Replay- und Snapshot-Wechseltests; Nachweis eines Audit-Eintrags ohne Secret-Inhalte.

### LH-QA-14 — Ressourcengrenzen und sichere Fehler

- **Anforderung:** Die Rule Engine setzt konfigurierbare, testbare Limits für Auswertungsschritte, Laufzeit, Rekursion und Datenvolumen durch (Grenzwerte: Schwellwert offen). Bei Grenzverletzung erfolgt ein sicherer Abbruch ohne partielle fachliche Mutation.
- **Messmethode:** Negativtests mit übergroßen, tief verschachtelten und zyklischen Eingaben; keine Teilmutation und strukturierte Fehlercodes. Konkrete Grenzwerte werden vor Implementierungsabnahme festgelegt.

### LH-QA-15 — Modulgrenzen und Dependency-Hygiene

- **Anforderung:** Öffentliche BLF-Artefakte haben dokumentierte API- und Abhängigkeitsgrenzen; es gibt keine Modulzyklen. Der generische Kern hängt nicht von IAM, Spring, Kafka, Kubernetes oder technischen Adaptern ab. Runtime-Adapter verwenden denselben Engine-Kern.
- **Messmethode:** Abhängigkeitsgraph des Builds, Architekturregel-Tests, Fail-Fixtures mit verbotener Abhängigkeit und Conformance-Tests für Embedded/Distributed.

### LH-QA-16 — Veröffentlichungsqualität und Kompatibilität

- **Anforderung:** Ein Release enthält ein gültiges Maven BOM mit ausschließlich publizierten BLF-Artefakten, vollständige Maven-Metadaten, unveränderliche Versionen und dokumentierte API-Kompatibilitätsentscheidungen.
- **Messmethode:** Maven- und Gradle-Consumer-Smoke-Tests in isolierten Projekten, API-Diff gegen letzte freigegebene Version, POM/BOM- und Artefakt-Repository-Prüfung; Release-Gate blockiert bei Fehlern.

### LH-QA-17 — SBOM-Vollständigkeit und Rückverfolgbarkeit

- **Anforderung:** 100 % der tatsächlich publizierten Framework-Artefakte besitzen einen nachprüfbaren SBOM-/Metadaten-Nachweis nach Artefakttyp; jedes veröffentlichte JAR besitzt eine SBOM im Format gemäß LH-RB-06. Aggregierte Release-SBOM und Artefaktliste stimmen überein.
- **Messmethode:** Schema-/Referenzvalidierung, Vergleich gegen Publikationsmanifest und Artefakt-Digests, negativer Tampering-Test.

### LH-QA-18 — Supply-Chain-Gates und Ausnahmedisziplin

- **Anforderung:** Keine Release-Freigabe bei nicht bewerteten Policy-Verstößen, ungültiger Signatur/Provenance oder unzulässiger Lizenz. Ausnahmen sind durch zuständige Rolle genehmigt, auf betroffene Komponente und Version begrenzt und befristet. Schwellenwerte und Vertrauensanker: Schwellwert offen.
- **Messmethode:** Negative Gate-Fixtures, Bericht-/Freigabeprüfung und verifizierter Veröffentlichungsnachweis; Schwellenwerte und Vertrauensanker sind vor dem ersten Release festzulegen.

### LH-QA-19 — Architekturkonformität: prüfbare Ausnahmen und Durchsetzung

- **Anforderung:** Verbotene Modul-/Paketabhängigkeiten und Zyklen im Sinne von LH-QA-04 blockieren Pull Requests; technische Ausnahmen besitzen Regel-ID, Owner, Begründung, Scope und Ablaufdatum. SOLID-Heuristiken sind keine automatische Aussage über fachliche Qualität.
- **Messmethode:** Abhängigkeitsgraph des Builds, statische Architektur- und Code-Analyse, Review-Checkliste und Negativfixtures; abgelaufene Ausnahmen führen zum Gate-Fehler.

### LH-QA-20 — Adapter-Vertragskonformität und ABI-Stabilität

- **Anforderung:** Jeder veröffentlichte Adapter erfüllt seine Port-Contracts; öffentliche Maven-APIs werden gegen die letzte freigegebene Version verglichen. Embedded und Distributed verwenden dieselbe fachliche Engine.
- **Messmethode:** Gemeinsame Contract-Tests, Conformance-Fixtures, Kotlin-/JVM-ABI-Diff und isolierte Maven-/Gradle-Consumer-Smoke-Tests.

### LH-QA-21 — Reproduzierbare End-to-End-Abnahme

- **Anforderung:** Gemeinsame fachliche E2E-Fixtures laufen gegen Embedded und Distributed Runtime mit identischen normalisierten Ergebnissen. Jeder Lauf ist isoliert, reproduzierbar, zeitlich begrenzt und einem Commit/Artefakt-Digest zugeordnet.
- **Messmethode:** E2E-Matrix, normalisierte Ergebnis-Diffs, deterministische Testdaten, maschinenlesbare Reports; fehlende oder nicht ausführbare Pflichtfälle blockieren die jeweilige Freigabestufe.

### LH-QA-22 — Nachweis vollständiger Prozesswirkungen

- **Anforderung:** E2E-Assertions prüfen neben API-Antworten auch persistierten Zustand, Audit, Outbox, Prozessstatus, Snapshot-Version und beobachtete externe Effekte. Asynchrone Tests nutzen begrenztes Polling statt fixer Sleeps.
- **Messmethode:** Zustandsorakel, Fake-Zielsystem mit Effektjournal, Crash-/Replay- und Konkurrenz-Fixtures, isolierte Testumgebungen.

### LH-QA-23 — Sicherheit: Sicherheitsgrenzen und Datenminimierung

- **Anforderung:** Bei fehlender oder ungültiger Authentisierung bzw. Autorisierung erfolgt keine fachliche Mutation; Tokenvalidierung, Least Privilege und Realm-Isolation halten den Negativtests stand; Telemetrie, Audit und Fehlermeldungen enthalten keine Secrets (Secret-Redaktion).
- **Messmethode:** Negativtests für Tokenvalidierung, Least Privilege, Realm-Isolation und Secret-Redaktion; in jedem Negativfall wird geprüft, dass keine fachliche Mutation stattgefunden hat.

### LH-QA-24 — Reproduzierbare Integrations-E2E

- **Anforderung:** Die Integrations-E2E gegen Keycloak laufen für beide Runtimes reproduzierbar mit deterministischen Fixtures; ein fehlender oder nicht ausführbarer Test bzw. Runner blockiert das Gate und gilt nie als bestanden.
- **Messmethode:** Reale Keycloak-Testinstanz, deterministische Fixtures, Zielzustands- und Audit-Assertions für beide Runtimes; Gegenprobe: ein entfernter Test bzw. Runner lässt das Gate fehlschlagen.

### LH-QA-25 — Wartbarkeit: Library-First, minimale Laufzeitkopplung

- **Anforderung:** Für die in LH-FA-26 genannten Module (IAM-API, Identity und Access, Embedded Runtime) ist im aufgelösten Abhängigkeitsbaum weder ein separater IAM-Server noch Spring, Kafka, Kubernetes oder Keycloak eine Pflichtabhängigkeit; ihre Anwendungsfälle laufen in einer externen Kotlin- und einer externen Java-Consumer-Anwendung ohne separaten IAM-Server.
- **Messmethode:** Externe Kotlin- und Java-Consumer-Smoke-Tests ohne separaten IAM-Server; Abhängigkeitsbaum-Prüfung des veröffentlichten Artefakts gegen die genannten Pflichtabhängigkeiten; Gegenprobe: eine bewusst eingeführte Pflichtabhängigkeit lässt die Prüfung fehlschlagen.

### LH-QA-26 — Wartbarkeit: IAM-Publikations- und Kompatibilitätsqualität

- **Anforderung:** IAM-BOM, veröffentlichte POMs, API/ABI-Baselines, SBOM/Provenienz und Contract-/E2E-Parität werden an den tatsächlichen Release-Artefakten geprüft. Jedes im Release-Nachweis als implementiert ausgewiesene Gate besitzt einen archivierten Laufnachweis zu genau diesem Release; ein Gate ohne Laufnachweis wird nicht als implementiert oder bestanden ausgewiesen.
- **Messmethode:** Abgleich der im Release-Nachweis ausgewiesenen Gates gegen die archivierten Laufnachweise; Prüfung von IAM-BOM, POMs, API/ABI-Baselines, SBOM/Provenienz und Contract-/E2E-Parität an den veröffentlichten Artefakten; Gegenprobe: ein ausgewiesenes Gate ohne Laufnachweis lässt die Prüfung fehlschlagen.

### LH-RB-01 — Randbedingung

- **Art:** technisch
- **Vorgabe:** Kotlin/JVM für Framework, Backend und Worker; produktiv unterstützter modularer Monolith ohne Kubernetes sowie Kubernetes als Zielplattform für den optional verteilten Betrieb.
- **Nachweis:** Framework-JAR und monolithische Referenzanwendung ohne Cluster sowie Kubernetes-Testbereitstellung der Distributed Runtime prüfen.

### LH-RB-02 — Randbedingung

- **Art:** technisch
- **Vorgabe:** Hexagonale Architektur mit expliziten Driving und Driven Ports/Adaptern.
- **Nachweis:** Gemäß LH-QA-04 (Abhängigkeitsprüfung und automatisierte Architekturtests).

### LH-RB-03 — Randbedingung

- **Art:** technisch
- **Vorgabe:** Telemetrie (Traces, Metriken, Logs) wird per OTLP an einen OpenTelemetry Collector als einheitlichen Empfänger exportiert (Anforderung: LH-QA-03); fachliches Audit wird unabhängig davon persistent gehalten.
- **Nachweis:** OTLP-Konfiguration, Telemetrie-Test und Audit-Integrationstest prüfen.

### LH-RB-04 — Randbedingung

- **Art:** technisch
- **Vorgabe:** Der Framework-Kern ist eigenständig und IAM-domänenunabhängig und wird von Host-Anwendungen über In-Process-Ports genutzt (Anforderung: LH-FA-09; Grenzen: LH-QA-15); Remote- und Persistenzintegration erfolgen über optionale Adapter gemäß LH-RB-02; fachliche Regeln bleiben deklarativ und zentral katalogisiert (LH-FA-12).
- **Nachweis:** Gemäß LH-QA-15 sowie die Referenzanwendung in einer zweiten Beispieldomäne (LH-FA-09).

### LH-RB-05 — zurückgezogen (Randbedingung)

Der Eintrag war eine Liste offener Entscheidungen und keine Randbedingung; seine Punkte stehen im Abschnitt Offene Entscheidungen (§1). Die Nummer bleibt vergeben.

### LH-RB-06 — Randbedingung

- **Art:** technisch
- **Vorgabe:** SBOMs werden maschinenlesbar im Format CycloneDX erzeugt (Anforderungen: LH-FA-18, LH-QA-17).
- **Nachweis:** Schema-Validierung jeder erzeugten SBOM gegen das Formatschema als Teil der Release-Prüfung (LH-QA-17).

### LH-RB-07 — Randbedingung

- **Art:** technisch
- **Vorgabe:** Authentisierung erfolgt über OpenID Connect (OIDC) (LH-FA-24); Keycloak ist optionales Provisionierungsziel (LH-FA-25), kein Pflicht-IdP. Die unterstützte Keycloak-Version ist offen und als offene Entscheidung ausgewiesen (§1).
- **Nachweis:** Integrations-E2E gegen eine reale Keycloak-Testinstanz (LH-QA-24).

## 5. Globale Out-of-Scope-Punkte

- Keine vollständige One-Identity-Manager-Funktionsparität im ersten Release.
- Keine Ausführung kundeneigener Skripte, Plugins oder beliebiger SQL-Abfragen.
- Keine Verpflichtung zu einer bestimmten UI oder zu allen denkbaren Connectoren im MVP.
- Keine Pflicht zur Nutzung von Kubernetes, Kafka oder Temporal im Monolithen.
- Kein impliziter Beschluss über Shared Multi-Tenancy, Single-Tenant-Installation oder konkrete Betriebs-SLOs.
- Keine Usability-Anforderung (Bedienbarkeit, Barrierefreiheit, Internationalisierung, API-Ergonomie, Dokumentationsqualität, Sprache von Fehlermeldungen) in dieser Fassung. Begründung: Das System liefert keine vorgegebene Benutzeroberfläche, und aus dem Entwurf lässt sich keine belastbare Messmethode für API-Ergonomie oder Fehlermeldungstexte ableiten; Fehler werden über stabile Fehlerkennungen maschinenlesbar ausgewiesen (LH-FA-08), nicht über Texte. Die Aufnahme einer solchen Anforderung ist als offene Entscheidung geführt (§1).

## 6. Glossar

| Begriff | Bedeutung im Lastenheft |
|---|---|
| Object Type | Versionierte, deklarative Definition eines Objekttyps |
| Object Instance | Persistierte Instanz eines veröffentlichten Typs |
| Value Template | Eingeschränkter, validierter Ausdruck zur Wertberechnung |
| Driving Adapter | Technischer Eingang, der einen Inbound Port aufruft |
| Driven Adapter | Technischer Ausgang, der einen Outbound Port implementiert |
| DBQueue | Dauerhafte, wiederanlaufbare Warteschlange für Berechnungen |
| Outbox | In derselben Transaktion wie die Mutation gespeicherte Ereignisnachricht |
| Audit-Trail | Persistierter fachlicher Änderungs- und Entscheidungsnachweis |
| Boundary | Grenzfall, der definiertes Verhalten verifiziert |
| SLO | Verbindlich vereinbartes Service-Level-Ziel; derzeit offen |
| Schwellwert offen | Ein Zahlenwert oder eine Grenze ist vom Auftraggeber noch nicht festgelegt; die betroffene Anforderung ist erst mit der Entscheidung vollständig abnehmbar |
| Embedded Runtime | Direkt in einer Host-JVM betriebene Framework-Laufzeit ohne Netzwerkzwang |
| Distributed Runtime | Ausführungs- und Adapterkonfiguration für mehrere unabhängige Services |
| Business Logic Catalog | Zentrale, versionierte Quelle für deklarative fachliche Entscheidungen |
| Konformitätssuite | Dieselben fachlichen Testfälle für Embedded und Distributed Runtime |

## 7. Historie

Da der Dokumentstatus **Draft** ist, handelt es sich um eine überarbeitete Entwurfsfassung, nicht um eine akzeptierte Vertragsänderung. Die Historie dokumentiert Entwurfsänderungen; sie stellt keine fachliche Freigabe dar. Die Spalte „Verweis“ trägt nur externe Change Requests; es gibt bisher keinen.

| Version | Datum | Änderung | Verweis |
|---|---|---|---|
| 0.2.0 | 2026-10-23 | Initiale vollständige Entwurfsfassung mit funktionalen Abnahmeszenarien und messbaren QA-Nachweisen | — |
| 0.3.0 | 2026-11-20 | Deploymentunabhängiges Business Logic Framework, produktiver modularer Monolith, Parität der Betriebsmodelle und zentraler Regelkatalog mit Abnahmekriterien ergänzt (LH-FA-09 bis 12, LH-QA-09 bis 11, LH-RB-01/04) | — |
| 0.3.1 | 2026-11-20 | Reviewkorrekturen: Formatierung, Kennungen, präzisierte Betriebs- und Abnahmesemantik | — |
| 0.4.0 | 2026-11-20 | Threat Modeling, Integrität von Regelpaketen, Trust Boundaries und Security-Gates ergänzt (LH-FA-13 bis 15, LH-QA-12 bis 14) | — |
| 0.5.0 | 2026-11-20 | Maven-Artefakte, BOM, Kompatibilitäts- und Release-Gates (LH-FA-16–17, LH-QA-15–16) | — |
| 0.6.0 | 2026-11-20 | SBOM und Software-Supply-Chain-Release-Nachweise (LH-FA-18–19, LH-QA-17–18) | — |
| 0.7.0 | 2026-11-20 | SOLID, Architecture Fitness Functions, Port-Contracts und ABI-Gates (LH-FA-20–21, LH-QA-19–20) | — |
| 0.8.0 | 2026-11-20 | E2E-Strategie, Runtime-Parität und Release-Gates (LH-FA-22–23, LH-QA-21–22) | — |
| 0.9.0 | 2026-11-20 | OIDC-Sicherheitskontext und Keycloak-Provisionierungsintegration (LH-FA-24–25, LH-QA-23–24) | — |
| 0.10.0 | 2026-11-20 | Open IAM Library-First als primäres Produkt und optionale Serveradapter (LH-FA-26–27, LH-QA-25–26) | — |
| 0.10.1 | 2026-11-21 | Entwurfsüberarbeitung: Versionszeile am Entwurfsstatus ausgerichtet (die Zeile 0.10.0 trug zuvor die Nummer 1.0.0); Anforderungen vor die Historie geordnet; technische Festlegungen verhaltensbeschreibend gefasst; LH-FA-20 bis 27 und LH-QA-23 bis 26 in Ziel-Form; offene Entscheidungen und „Schwellwert offen“ ausgewiesen; LH-RB-06 und LH-RB-07 ergänzt, LH-RB-05 zurückgezogen (Inhalt in den offenen Entscheidungen); Draft-Änderung ohne Change Request: LH-FA-02 um das Kriterium „autoritativer Writer“ und LH-FA-23 um die Release-Sperre bei offenem Mandantenmodell ergänzt | — |
| 0.10.2 | 2026-11-21 | LH-RB-07: Nachweis auf die Integrations-E2E begrenzt (Keycloak-Version als Berichtsinhalt entfällt) | — |

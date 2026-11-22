# Lastenheft — Metadata-driven IAM/IGA

**Version:** 0.18.2 (`Major.Minor.Patch`; Entwurf, nicht akzeptiert)
**Status:** Draft
**Autor:** Projektteam (Entwurf mit KI-Unterstützung), **Datum:** 2026-11-22

---

## 1. Zweck und Geltungsbereich

Ziel ist **Open IAM als primär einbettbares, quelloffenes IAM-/IGA-Library-Framework für Kotlin/Java-Anwendungen**, auf Basis eines wiederverwendbaren, deploymentunabhängigen Kotlin/JVM-Business-Logic-Frameworks (BLF), mit kundenseitig ausschließlich deklarativ anpassbarer Fachlogik mit frei definierbarem Objektmodell, Identitätslebenszyklus, Governance, ereignisgesteuerten Prozessen, Berechnungen und Provisionierung. Zum System gehören veröffentlichbare IAM-/IGA-Libraries, der framework- und domänenunabhängige BLF-Kern, eine Embedded Runtime für modulare Monolithen, eine optionale Distributed Runtime für Microservices sowie IAM-spezifische Backend-Funktionen, Metadatenverwaltung, Integrationsschnittstellen, Berechnungs- und Prozessverarbeitung und fachliches Audit. Die Embedded Runtime (einbettbare Library im modularen Monolithen) ist Pflichtlieferung jedes Release; die Distributed Runtime (Kubernetes-Microservices) und jeder weitere Server-Adapter sind als Betriebsadapter (siehe Glossar) für den Host optional. Liefert ein Release ein Betriebsadapter-Artefakt aus, gelten für jedes ausgelieferte Betriebsadapter-Artefakt die Parität (LH-FA-11, LH-QA-10) und die Runtime-übergreifende E2E (LH-FA-22, LH-FA-23, LH-QA-21) als Release-Gate; ohne Betriebsadapter-Artefakt entfallen die Läufe gegen einen Betriebsadapter und werden als „nicht ausgeliefert“ ausgewiesen; **ein separater IAM-Server ist keine Voraussetzung für die Embedded-Nutzung**. Metadaten werden über die Metadaten-API der Library gepflegt (typisierte In-Process-API, bei Einsatz eines Betriebsadapters zusätzlich dessen Schnittstelle); eine vorgegebene Benutzeroberfläche gehört nicht zum System (siehe §5). Provisionierungsziele sind optional: Sie sind kein Pflicht-Provisionierungsziel des Hosts und kein Pflichtbestandteil der Lieferung; ein Connector wird nur ausgeliefert, wenn der Auftraggeber ein Zielsystem der Familie betreibt oder eine reproduzierbare Testumgebung dafür existiert (LH-FA-05). LH-FA-25 und LH-FA-28 bis LH-FA-31 gelten je für jeden ausgelieferten Connector der jeweiligen Familie; ein Release ohne Connector einer Familie verletzt die Anforderung nicht, weist die Familie aber als „nicht ausgeliefert“ aus. Grundmodell ist die Single-Tenant-Installation: Eine Installation gehört genau einem Mandanten, und Mandanten werden durch getrennte Installationen getrennt (LH-FA-23, LH-QA-07).

**Abnahmeverständnis:** Jedes funktionale Kriterium besitzt Happy Path, Boundary, Negative und expliziten Out-of-Scope. Die Szenarien sind Soll-Kriterien für die Abnahme, keine Behauptung bereits bestandener Tests. Die Zielwerte der Qualitätsanforderungen sind vereinbart und stehen in der jeweiligen Anforderung.

### Offene Entscheidungen

Derzeit sind keine Entscheidungen des Auftraggebers offen. Eine neue offene Entscheidung wird hier mit Thema und betroffenen Anforderungen geführt und mit ihrer Entscheidung wieder entfernt; solange sie hier steht, ist jede von ihr betroffene Größe ausdrücklich offen und kein Wert in diesem Dokument dadurch vereinbart.

## 2. Stakeholder

| Stakeholder | Rolle | Erwartung |
|---|---|---|
| Plattformbetreiber | Betrieb und Sicherheit | Kontrollierbare Deployments, Wiederanlauf und Diagnose |
| Kundenadministrator | Modellkonfiguration | Eigene Objekttypen und Regeln über die Metadaten-API ohne Anwendungsprogrammierung |
| IAM-Fachverantwortliche | Prozess- und Governance-Owner | Nachvollziehbare Identitäts- und Berechtigungsprozesse |
| Entwickler/Integrator | Framework-Embedding, API- und Connector-Nutzer | In-Process-API, versionierte Verträge und stabile Erweiterungspunkte |
| Auditor | Prüfung | Unveränderbar nachvollziehbare fachliche Ereignisse |

## 3. Funktionale Anforderungen

### LH-FA-01 — Dynamische Objektmodelle

**Beschreibung:** Kundenadministratoren pflegen über die Metadaten-API ohne Anwendungsdeployment typisierte Objekttypen, Pflichtfelder, Wertebereiche, Referenzen und Kardinalitäten als versionierte Metadaten definieren.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein berechtigter Administrator und ein Schemaentwurf mit Text-, Zahlen- und Referenzattribut liegen vor. Wenn: der Entwurf validiert und veröffentlicht und anschließend eine gültige Instanz über die API angelegt wird. Dann: die Instanz wird gegen den veröffentlichten Snapshot validiert, mit Schema-Version gespeichert und ist wieder lesbar; kein Anwendungscode und kein Deployment wurden geändert.
- **Boundary:** Gegeben: Ein optionales Attribut fehlt und eine erlaubte Referenz-Kardinalität wird exakt erreicht. Wenn: die Instanz angelegt wird. Dann: das fehlende optionale Attribut ist zulässig und die Grenzkardinalität wird akzeptiert.
- **Boundary (Wertebereich):** Gegeben: Ein Zahlenattribut mit dem Wertebereich 1 bis 100. Wenn: Instanzen mit dem Wert 1 und mit dem Wert 100 angelegt werden. Dann: beide Grenzwerte werden akzeptiert.
- **Negative:** Gegeben: Ein Pflichtattribut fehlt oder eine Referenz überschreitet die definierte Kardinalität. Wenn: die Instanz angelegt wird. Dann: die Anfrage wird mit einem strukturierten Validierungsfehler samt Attributpfad abgelehnt; es entsteht keine Instanz.
- **Negative (Wertebereich):** Gegeben: Dasselbe Zahlenattribut mit dem Wertebereich 1 bis 100. Wenn: eine Instanz mit dem Wert 0 oder mit dem Wert 101 angelegt wird. Dann: die Anfrage wird mit einem strukturierten Validierungsfehler samt Attributpfad abgelehnt; es entsteht keine Instanz.

**Out-of-Scope:** Automatische Generierung beliebiger kundeneigener UI-Komponenten.

---

### LH-FA-02 — Objekt- und Relationsverwaltung

**Beschreibung:** Objekte und Relationen können versionskontrolliert angelegt, geändert und gelöscht werden; Schreibkonflikte verhindern stille Datenverluste. Ein Objekt kann nicht gelöscht werden, solange eingehende Referenzen auf es bestehen; jede Löschung wird auditiert. Objekt- und Relationszustand wird ausschließlich über die autoritative Objektkomponente innerhalb ihrer Transaktion geändert.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein berechtigter Client liest Objekt O mit Version 5. Wenn: er mit erwarteter Version 5 ein Attribut ändert. Dann: die Änderung wird atomar gespeichert und die neue Objektversion 6 zurückgegeben.
- **Boundary:** Gegeben: Zwei Clients lesen O mit Version 5; Client A schreibt zuerst erfolgreich. Wenn: Client B danach mit erwarteter Version 5 schreibt. Dann: Client B erhält einen strukturierten Konfliktfehler mit eindeutiger Fehlerkennung (Konflikt-Status der Schnittstelle); der Zustand von A bleibt unverändert.
- **Boundary (Löschen):** Gegeben: Objekt O wurde von einem anderen Objekt referenziert; die letzte eingehende Referenz wurde entfernt. Wenn: O gelöscht wird. Dann: die Löschung gelingt, O ist nicht mehr lesbar und die Löschung ist im Audit nachvollziehbar.
- **Negative:** Gegeben: Eine Relation verletzt die veröffentlichte Kardinalität oder verweist auf ein nicht existentes Ziel. Wenn: sie gespeichert werden soll. Dann: die Änderung wird vollständig abgelehnt; weder Relation noch zugehöriges Outbox-Ereignis werden angelegt.
- **Negative (Löschen):** Gegeben: Objekt O wird noch von mindestens einem anderen Objekt referenziert. Wenn: die Löschung von O angefordert wird. Dann: die Löschung wird mit einer eindeutigen Fehlerkennung abgelehnt; O und die referenzierenden Objekte bleiben unverändert.
- **Negative (autoritativer Writer):** Gegeben: Objekt- oder Relationszustand soll auf einem anderen Weg geändert werden als über die autoritative Objektkomponente innerhalb ihrer Transaktion (etwa durch einen direkten Schreibzugriff eines Adapters, Connectors oder Prozessschritts auf den Zustand). Wenn: die Änderung versucht wird. Dann: ist sie unzulässig und wird abgewiesen; der Zustand bleibt unverändert. Zusätzlich erkennt eine Architekturprüfung Umgehungen im Code.

**Out-of-Scope:** Verteilte ACID-Transaktionen über mehrere Zielsysteme; kaskadierendes Löschen referenzierter Objekte.

---

### LH-FA-03 — Berechnete Attribute und dauerhafte Neuberechnung

**Beschreibung:** Deklarative Value Templates berechnen Attribute auf Basis versionierter Regeln; Änderungen an Objekten und Relationen stoßen dauerhafte, deduplizierbare Neuberechnungen an.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein veröffentlichtes azyklisches Template leitet displayName aus zwei Textfeldern ab. Wenn: eines der Quellfelder geändert wird. Dann: ein Neuberechnungsauftrag entsteht und der Zielwert wird deterministisch aktualisiert; die auslösende Version ist nachvollziehbar.
- **Boundary:** Gegeben: Dasselbe Änderungsereignis wird mindestens zweimal zugestellt. Wenn: die Verarbeitung beide Zustellungen abarbeitet. Dann: das Endergebnis entspricht einer einmaligen Verarbeitung und es entstehen keine doppelten wirksamen Änderungen.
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

**Beschreibung:** Zielsysteme werden über austauschbare Connectoren mit einem berechneten Sollzustand abgeglichen; Fehler und Wiederholungen sind kontrolliert. Das Ergebnis jedes Provisionierungsauftrags (erfolgreich, fehlgeschlagen, Quarantäne, manuelle Entscheidung) wird als Audit-Ereignis erfasst (LH-FA-06). Eine Verbindung zu einem Zielsystem ohne Transportabsicherung wird für keinen Connector aufgebaut. Ein Connector wird ausgeliefert, wenn der Auftraggeber ein Zielsystem der Familie betreibt oder eine reproduzierbare Testumgebung dafür existiert; andernfalls wird er nicht ausgeliefert. Eine feste Reihenfolge der Connectoren gibt es nicht.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Zielsystem ist angebunden und eine berechtigte Änderung erzeugt einen Provisionierungsauftrag. Wenn: der Connector die Operation erfolgreich bestätigt. Dann: der Auftrag wechselt nachvollziehbar auf erfolgreich, speichert externe Korrelation sowie Ergebnis ohne Secrets, und das Ergebnis wird als Audit-Ereignis erfasst.
- **Boundary:** Gegeben: Das Zielsystem meldet einen temporären Fehler und wird nach einem Retry wieder erreichbar. Wenn: die Retry-Policy ausgeführt wird. Dann: derselbe logische Auftrag wird erneut versucht und erreicht ohne doppelte wirksame Anlage den Sollzustand, soweit das Zielsystem Idempotenz unterstützt; andernfalls erfolgt Vorab-Abgleich.
- **Boundary (Quarantäne):** Gegeben: Die letzte nach Retry-Policy zulässige Wiederholung eines Auftrags gelingt bzw. scheitert. Wenn: der Auftrag ausgeführt wird. Dann: gelingt sie, endet der Auftrag als erfolgreich ohne Quarantäne; scheitert sie, sind die Wiederholungen erschöpft und der Auftrag wechselt in Quarantäne.
- **Negative:** Gegeben: Der Connector erhält ungültige Zugangsdaten, einen dauerhaften Validierungsfehler oder eine vom Zielsystem dauerhaft abgelehnte Operation. Wenn: eine Operation gestartet wird. Dann: der Auftrag erhält einen dauerhaften Fehlerstatus mit diagnostizierbarem Fehlercode; keine unendliche Retry-Schleife; das Ergebnis wird als Audit-Ereignis erfasst.
- **Negative (Quarantäne):** Gegeben: Die Wiederholungen eines Auftrags sind erschöpft oder der Zielzustand nach einer Operation lässt sich nicht aufklären. Wenn: der Auftrag nicht abgeschlossen werden kann. Dann: wechselt er in Quarantäne und wird nicht automatisch weiterverarbeitet; den Ausgang bestimmt ausschließlich eine autorisierte, auditierte manuelle Entscheidung (Wiederaufnahme oder Verwerfen). Eine nicht ausdrücklich berechtigte Entscheidung wird abgewiesen (Deny-by-default); der Auftrag bleibt in Quarantäne und der Versuch wird auditiert.
- **Negative (Transport):** Gegeben: Für ein Zielsystem ist keine Transportabsicherung der Verbindung gegeben. Wenn: eine Operation gestartet wird. Dann: wird keine Verbindung aufgebaut und keine Zugangsdaten werden übertragen; der Auftrag endet in einem nachvollziehbaren Fehlerstatus, nicht in stillschweigendem Erfolg.

**Out-of-Scope:** Garantierte Unterstützung aller denkbaren Zielsysteme; der Umfang ausgelieferter Connectoren ergibt sich aus der Regel der Beschreibung, eine Aufnahme weiterer Zielsysteme braucht eine Änderung des Lastenhefts.

---

### LH-FA-06 — Governance, Autorisierung und Audit

**Beschreibung:** Alle Zugriffe (Lesen und Schreiben) auf Objekte und Attribute unterliegen einer standardmäßig verweigernden Policy; fachliche Änderungen sind nachvollziehbar auditierbar. Audit-Ereignisse sind append-only: Ein einmal erfasstes Ereignis wird nicht geändert oder gelöscht; ein Ablauf ist nur durch das dokumentierte, selbst als Ereignis erfasste Aufbewahrungsverfahren zulässig. Ein Ereignis wird 12 Monate im Online-Speicher aufbewahrt und danach in ein Archiv überführt, in dem es bis zum Ablauf der regulatorischen Frist des Auftraggebers verbleibt; erst danach darf das Aufbewahrungsverfahren es entfernen. Audit-Ereignisse tragen nur Kennungen, keine Klartext-Personendaten.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Akteur besitzt eine explizite Berechtigung zur Änderung eines freigegebenen Attributs. Wenn: er die Änderung ausführt. Dann: die Mutation gelingt und ein dauerhaftes Audit-Ereignis mit Akteur, Aktion, Objektbezug, Zeit und Korrelations-ID wird erzeugt.
- **Boundary:** Gegeben: Ein Akteur darf Objekt O lesen, aber nicht das geschützte Attribut A; die Policy legt für A ausdrücklich fest, ob A ausgeblendet oder der Abruf verweigert wird. Wenn: er O abruft. Dann: genau das in der Policy für A festgelegte Verhalten tritt ein (entweder A fehlt in der Antwort oder der Abruf wird verweigert, nie beides) und keine geschützten Werte werden offengelegt.
- **Boundary (Archiv):** Gegeben: Ein Audit-Ereignis ist älter als 12 Monate, die regulatorische Frist ist noch nicht abgelaufen. Wenn: das Aufbewahrungsverfahren ausgeführt wird. Dann: wird das Ereignis ins Archiv überführt, bleibt dort lesbar und unverändert und wird nicht entfernt; die Überführung wird selbst als Audit-Ereignis erfasst.
- **Boundary (Aufbewahrung):** Gegeben: Ein Audit-Ereignis, dessen Aufbewahrung nach dem dokumentierten Verfahren abgelaufen ist, und ein Ereignis, dessen Aufbewahrung nicht abgelaufen ist. Wenn: das Aufbewahrungsverfahren ausgeführt wird. Dann: wird nur das abgelaufene Ereignis entfernt, das nicht abgelaufene bleibt unverändert, und die Entfernung wird selbst als Audit-Ereignis erfasst.
- **Negative:** Gegeben: Ein Akteur ohne Schreibberechtigung versucht eine Mutation. Wenn: die Anfrage ausgeführt wird. Dann: sie wird mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung ohne Zustandsänderung abgewiesen; die Ablehnung wird ohne geheime Nutzlast protokolliert.
- **Negative (Attribut ohne Festlegung):** Gegeben: Ein Akteur darf Objekt O lesen, aber nicht das geschützte Attribut A; die Policy legt für A weder Ausblenden noch Verweigern fest. Wenn: er O abruft. Dann: wird der Wert von A nicht offengelegt; A fehlt in der Antwort (ausgeblendet), und der Abruf der übrigen Attribute von O gelingt.
- **Negative (Schreiben ohne Festlegung):** Gegeben: Ein Akteur darf Objekt O lesen, aber nicht das geschützte Attribut A ändern; die Policy legt für A weder Ausblenden noch Verweigern fest. Wenn: er A ändern will. Dann: wird die Änderung mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung abgelehnt; der Zustand bleibt unverändert.
- **Negative (Lesen ohne Policy):** Gegeben: Ein Akteur ohne ausdrückliche Leseberechtigung und ein Objekt, für das keine Policy-Festlegung besteht. Wenn: er das Objekt oder ein Attribut abruft. Dann: der Zugriff wird verweigert; es werden keine Werte offengelegt.
- **Negative (Audit append-only):** Gegeben: Ein bestehendes Audit-Ereignis, dessen Aufbewahrung nicht abgelaufen ist. Wenn: seine Änderung oder Löschung über den Anwendungspfad versucht wird. Dann: sie wird abgelehnt, das Ereignis bleibt unverändert, und der Versuch wird selbst als Audit-Ereignis erfasst; eine Manipulation am Audit-Speicher wird erkennbar (Hash-Verkettung der Ereignisse, deren Kettenkopf täglich signiert wird).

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

**Beschreibung:** Dieselben veröffentlichten Metadaten- und Regelpakete müssen ohne fachliche Anpassung in Monolith und Microservices verwendbar sein. Die Auswertung verwendet dieselbe versionierte Engine und dieselbe fachliche Semantik. Infrastrukturabhängige Zustellungs- und Latenzunterschiede sind ausdrücklich zulässig. Die Anforderung gilt für jedes ausgelieferte Betriebsadapter-Artefakt (siehe Glossar); ohne Betriebsadapter-Artefakt entfallen die Läufe gegen einen Betriebsadapter ausdrücklich.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein fixierter Schema- und Regel-Snapshot sowie identische Anfangsdaten und eine Folge von Commands. Wenn: die Konformitätssuite dieselbe Folge in beiden Betriebsmodellen ausführt und alle asynchronen Aufträge abgeschlossen sind. Dann: stimmen die kanonisch normalisierten fachlichen Objektzustände, Berechnungsresultate und Entscheidungen überein.
- **Boundary:** Gegeben: In der Distributed Runtime werden Ereignisse wiederholt oder in unterschiedlicher zulässiger Reihenfolge zugestellt. Wenn: die Verarbeitung innerhalb des dokumentierten, versionierten Testzeitfensters abgeschlossen wird. Dann: stimmt nach vollständiger Verarbeitung das fachliche Endergebnis mit dem der Embedded Runtime überein; technische Event-IDs und Zeitstempel dürfen abweichen. Wird das Zeitfenster überschritten, gilt der Test als fehlgeschlagen, nicht als bestanden.
- **Boundary (Release ohne Betriebsadapter-Artefakt):** Gegeben: Ein Release enthält kein Betriebsadapter-Artefakt. Wenn: die Konformitätssuite läuft. Dann: werden die Embedded-Läufe vollständig ausgeführt, die Läufe gegen einen Betriebsadapter im Ergebnisbericht als „nicht ausgeliefert“ ausgewiesen, weder als bestanden noch stillschweigend übersprungen.
- **Negative:** Gegeben: Eine Regel liefert in den Betriebsmodellen unterschiedliche fachliche Ergebnisse. Wenn: der gemeinsame Konformitätstest läuft. Dann: schlägt er mit Regelversion, Eingabedaten und einem fachlichen Ergebnis-Diff fehl; eine Veröffentlichung der betroffenen Runtime-Version wird blockiert.

**Out-of-Scope:** Identische Transaktionsgrenzen, Antwortzeiten oder globale ACID-Garantien zwischen Monolith und verteilten Diensten.

---

### LH-FA-12 — Zentrale Verwaltung und Nachvollziehbarkeit der Geschäftslogik

**Beschreibung:** Sämtliche kundenspezifischen Geschäftsentscheidungen werden ausschließlich über einen logisch zentralen, versionierten deklarativen Regelkatalog definiert. Technische Adapter und Connectoren dürfen keine eigenen kundenspezifischen Geschäftsentscheidungen enthalten. Der Katalog ermöglicht Abhängigkeitsanalyse, Simulation und Erklärung von Entscheidungen in beiden Betriebsmodellen. „Zentral“ bezeichnet die autoritative Definition und Veröffentlichung, nicht einen verpflichtenden zentralen Netzwerkdienst; die Embedded Runtime kann freigegebene Snapshots lokal laden.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine Regel zur Rollenzuweisung ist mit Version und Abhängigkeiten veröffentlicht. Wenn: ein berechtigter Anwender eine Teständerung simuliert. Dann: werden betroffene Objekte, die verwendete Regelversion, die begründete Entscheidung und die erwarteten Folgeaktionen ausgegeben und über die API abrufbar, ohne produktive Daten zu verändern.
- **Boundary:** Gegeben: Während einer laufenden Auswertung wird eine neue Regelversion veröffentlicht. Wenn: die Auswertung abgeschlossen wird. Dann: verwendet sie durchgängig den bei Start fixierten Snapshot; neue Auswertungen dürfen die neue freigegebene Version verwenden.
- **Negative:** Gegeben: Ein Connector oder Prozessadapter versucht eine kundenspezifische fachliche Entscheidung außerhalb des Katalogs zu implementieren oder ein Regelpaket enthält ausführbaren Kundencode. Wenn: Architektur- bzw. Publish-Validierung ausgeführt wird. Dann: wird die unzulässige Erweiterung zurückgewiesen; ein Gate-Test erkennt zusätzlich die verbotene Abhängigkeit.

**Out-of-Scope:** Automatisches Verstehen und Migrieren beliebiger bestehender OIM-Skripte.

---

### LH-FA-13 — Nachvollziehbares Threat Modeling

**Beschreibung:** Für Framework, IAM-/IGA-Anwendung, Embedded Runtime und Distributed Runtime werden schützenswerte Assets, Datenflüsse, Vertrauensgrenzen, Bedrohungen nach STRIDE, Risiken, Gegenmaßnahmen und Verifikationsnachweise versioniert dokumentiert. Jede Bedrohung besitzt eine eindeutige ID und einen verantwortlichen Owner; Owner ist der Security Owner (siehe Glossar). Änderungen an Trust Boundaries, Berechtigungsmodellen, Rule-Operationen oder externen Schnittstellen lösen eine Neubewertung vor Freigabe aus.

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
- **Boundary:** Gegeben: Eine Veröffentlichung findet während einer laufenden Auswertung statt, und beide Paketversionen sind freigegeben. Wenn: die Auswertung abgeschlossen wird. Dann: gilt die Snapshot-Bindung gemäß LH-FA-12 (Boundary); zusätzlich ist die Herkunft beider Paketversionen im Audit nachweisbar.
- **Negative:** Gegeben: Ein Paket wurde nach Freigabe manipuliert, ist nicht freigegeben oder enthält einen nicht zugelassenen Operator. Wenn: Laden oder Veröffentlichung versucht wird. Dann: wird es vor jeder fachlichen Wirkung abgelehnt, der letzte gültige Snapshot bleibt aktiv und der Vorfall wird auditiert.

**Out-of-Scope:** Kundenseitige Skripte, SQL-Ausführung und beliebige Code-Plugins.

---

### LH-FA-15 — Durchsetzung von Sicherheitsgrenzen und Missbrauchsschutz

**Beschreibung:** Kritische Objekt-, Rollen- und Provisionierungsoperationen erfordern durchgängig Authentisierung, kontextbezogene Autorisierung, überprüfbare Service-Identität (Distributed Runtime) und Least-Privilege-Rechte. Externe Daten und Connector-Ergebnisse sind unvertrauenswürdig. Die Regel-Engine begrenzt Rechenaufwand und Datenvolumen; Audit und Telemetrie dürfen keine Secrets offenlegen.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein autorisierter Request mit gültigem Kontext und freigegebenem Regel-Snapshot. Wenn: eine Berechtigungsänderung ausgeführt wird. Dann: wird die Autorisierung vor Mutation und Provisionierung geprüft; die Entscheidung ist im getrennten Audit mit korrelierbarer ID nachweisbar.
- **Boundary:** Gegeben: Eine gültige Regel erreicht die dokumentierte, versionierte Grenze für Evaluierungsschritte, Laufzeit, Rekursionstiefe oder Datenvolumen. Wenn: sie ausgewertet wird. Dann: beendet die Engine die Auswertung innerhalb der festgelegten Ressourcenbegrenzung deterministisch und ohne partielle Mutation.
- **Negative:** Gegeben: Ein unberechtigter Principal, eine manipulierte Nachricht, ein Replay ohne gültige Idempotenz oder ein Connector-Resultat mit unzulässigem Attribut. Wenn: die Operation verarbeitet wird. Dann: wird sie abgelehnt beziehungsweise dedupliziert; es entsteht keine unautorisierte Berechtigung und keine Secret-Ausgabe.

**Out-of-Scope:** Vollständige Kompromittierungssicherheit innerhalb einer gemeinsamen JVM; Modulgrenzen des Builds sind keine Sandbox.

---

### LH-FA-16 — Modulare Maven-Publikation und BOM

**Beschreibung:** Das generische Kotlin/JVM Business Logic Framework wird als versionierte Maven-Artefakte mit expliziten öffentlichen APIs und einem importierbaren BOM ausgeliefert. Die Embedded Runtime bleibt ohne Kubernetes, Kafka, Spring oder Netzwerk nutzbar; Betriebsadapter (etwa die Distributed Runtime) und Integrationen bleiben optionale Artefakte; ein Release ohne Betriebsadapter-Artefakt ist zulässig (LH-FA-11). Die endgültige Zahl und die Namen der veröffentlichten Funktionsartefakte werden durch die geprüfte Modulmatrix festgelegt, nicht durch eine starre Anzahl. Koordinaten und Veröffentlichungsweg legt LH-RB-13 fest.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein externes Gradle-Kotlin-DSL-Projekt und ein externes Maven-Projekt, die das BOM einer veröffentlichten Version importieren. Wenn: beide Projekte das Embedded-Runtime-Artefakt und einen freigegebenen Adapter ohne Einzelversionen auflösen. Dann: stammen alle BLF-Artefaktversionen aus dem BOM, die Beispielanwendung kompiliert und der Embedded-Smoke-Test läuft ohne Distributed-Infrastruktur.
- **Boundary:** Gegeben: Eine Veröffentlichung, die einen optionalen Adapter (etwa die Distributed Runtime) nicht ausliefert. Wenn: das BOM erzeugt wird. Dann: verwaltet es ausschließlich tatsächlich publizierte, im selben Release validierte BLF-Artefakte; nicht veröffentlichte Artefakte werden weder referenziert noch stillschweigend als verfügbar behauptet.
- **Negative:** Gegeben: Ein fehlender BOM-Eintrag, eine nicht existierende publizierte Version, ein zirkulärer Modulbezug oder eine direkte Spring-/Kafka-/Kubernetes-Abhängigkeit des Framework-Kerns. Wenn: die Release-Prüfung läuft. Dann: scheitert die Veröffentlichung mit einer eindeutigen Diagnose.

**Out-of-Scope:** Veröffentlichung sämtlicher vorgeschlagener Adapter; jeder Release liefert nur die Adapter aus, die er validiert, und eine Aufnahme weiterer Adapter in die Pflichtlieferung braucht eine Änderung des Lastenhefts; Verwaltung aller Drittanbieter-Abhängigkeiten der Kundenanwendung.

---

### LH-FA-17 — Kompatibilität und reproduzierbare Framework-Releases

**Beschreibung:** Öffentliche JVM-/Kotlin-APIs, Maven-POMs und BOM werden als gemeinsam getesteter Release-Train mit einheitlicher Framework-Version veröffentlicht. Kompatibilitätsprüfungen erkennen unerlaubte Binär-/API-Brüche; externe Verbraucherprojekte validieren Maven- und Gradle-Integration. Veröffentlichte Versionen werden nicht nachträglich überschrieben. Die Versionierung folgt SemVer 2.0: Vor 1.0 dürfen Minor-Versionen brechende Änderungen enthalten, sofern sie dokumentiert sind; ab 1.0 blockiert das API-Diff-Gate jeden Bruch in einer Minor- oder Patch-Version. BLF und IAM werden getrennt versioniert, und das IAM-BOM nennt die kompatible BLF-Versionsspanne.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Release-Kandidat mit identischer Version aller enthaltenen BLF-Artefakte. Wenn: API-, Metadaten-, Dependency-, Gradle-/Maven-Consumer- und Runtime-Conformance-Gates bestehen. Dann: werden Artefakte, BOM und Provenienz unter unveränderlichen Koordinaten veröffentlicht.
- **Boundary:** Gegeben: Ein bewusst inkompatibles API-Release, dessen Versionsanhebung genau der nach der Versionierungspolitik geforderten entspricht, und eine Migrationsnotiz. Wenn: das Release-Gate läuft. Dann: ist die Veröffentlichung nur nach ausdrücklicher gemeinsamer Freigabe durch Release-Manager und Security Owner zulässig; bleibt die Versionsanhebung auch nur geringfügig unter der geforderten, wird sie blockiert; eine neue Version ersetzt keine bereits veröffentlichte Version.
- **Boundary (vor 1.0):** Gegeben: Ein Release mit einer Version unter 1.0, der in der Minor-Version einen dokumentierten Bruch enthält, und ein Release, der denselben Bruch in einer Patch-Version enthält. Wenn: das Release-Gate läuft. Dann: ist der erste zulässig, der zweite wird blockiert; ab 1.0 werden beide blockiert.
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

- **Happy Path:** Gegeben: Eine neue Adapterimplementierung für einen Port. Wenn: sie gegen denselben Port-Contract wie die bestehenden Adapter geprüft wird. Dann: erfüllt sie die fachlichen Invarianten der Embedded Runtime und jedes ausgelieferten Betriebsadapters; Architektur- und Contract-Gates bestehen.
- **Boundary:** Gegeben: Eine Klasse überschreitet den dokumentierten, versionierten statischen Komplexitätsschwellwert und besitzt eine begründete, befristete Ausnahme. Wenn: das CI-Gate läuft. Dann: akzeptiert es die Überschreitung nur mit dokumentiertem Owner, Geltungsbereich und Ablaufdatum der Ausnahme; ein fachliches Review bleibt erforderlich.
- **Negative:** Gegeben: Ein Kernmodul importiert Spring, Kafka oder JPA, oder ein Connector führt kundenspezifische Berechtigungsentscheidungen aus. Wenn: das Architektur-Gate läuft. Dann: schlägt es mit identifizierbarer Regelverletzung fehl.

**Out-of-Scope:** Vollständiger maschineller Beweis aller SOLID-Prinzipien.

---

### LH-FA-21 — Port-Contracts und API-Kompatibilität

**Beschreibung:** Jeder austauschbare Driven Adapter erfüllt einen versionierten Port-Vertrag mit Vorbedingungen, Nachbedingungen, Fehlern, Transaktions- und Idempotenzsemantik. Öffentliche Maven-APIs werden auf Binärkompatibilität geprüft; inkompatible Änderungen benötigen eine explizite Versionsentscheidung.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Zwei Implementierungen desselben Ports und ein kompatibler Release-Kandidat. Wenn: dieselben Contract-Fixtures und der API-Diff laufen. Dann: bestehen beide Implementierungen die identischen Fixtures und der API-Diff meldet keinen Bruch.
- **Boundary:** Gegeben: Eine bewusst inkompatible API-Änderung mit dokumentiertem Breaking-Change-Entscheid, getroffen von Release-Manager und Security Owner gemeinsam, und mit Versionsanhebung genau auf der geforderten Höhe. Wenn: der Release freigegeben werden soll. Dann: ist die Freigabe zulässig; fehlt der Entscheid oder liegt die Anhebung unter der geforderten, blockiert das Gate.
- **Negative:** Gegeben: Eine Adapterimplementierung verletzt die vereinbarte Fehler- oder Idempotenzsemantik, oder ein Release enthält einen nicht freigegebenen ABI-Bruch. Wenn: Contract-Test bzw. Release-Gate laufen. Dann: blockiert das Gate.

**Out-of-Scope:** Erzwingen identischer technischer Latenzen oder interner Algorithmen der Adapter.

---

### LH-FA-22 — End-to-End-Tests für beide Framework-Runtimes

**Beschreibung:** Vollständige generische Framework-Abläufe werden vom öffentlichen Driving Port bis zum autoritativen Objektzustand, Audit, Outbox, Prozess und simulierten externen Zielsystem mit **denselben fachlichen Szenariodefinitionen** für die Embedded Runtime und jedes ausgelieferte Betriebsadapter-Artefakt geprüft. Embedded muss ohne Kubernetes, Kafka oder Temporal testbar sein; ein Betriebsadapter erhält zusätzliche Infrastruktur-/Netzwerkprüfungen und ist nur Gegenstand der Prüfung, wenn das Release ein Betriebsadapter-Artefakt ausliefert; sonst entfallen diese Läufe und werden als „nicht ausgeliefert“ ausgewiesen (LH-FA-11).

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein generisches Objekt wird erstellt und regelgesteuert geändert, nach derselben fachlichen Szenariodefinition. Wenn: das Szenario auf der Embedded Runtime und jedem ausgelieferten Betriebsadapter ausgeführt wird. Dann: liefern alle denselben normalisierten Objektzustand, dieselben fachlichen Entscheidungen und dieselben externen Wirkungen.
- **Boundary:** Gegeben: Ein asynchroner Prozess. Wenn: die Prüfung auf sein Ergebnis wartet. Dann: wartet sie zustandsbasiert bis zu einem dokumentierten, versionierten Deadline-Budget und vergleicht keine instabilen technischen Zeitstempel oder internen Event-Reihenfolgen.
- **Negative:** Gegeben: Eine Runtime erzeugt einen abweichenden fachlichen Effekt oder eine fehlende Audit-/Outbox-Wirkung, oder ein Test wird ohne Laufnachweis als bestanden markiert. Wenn: die E2E-Suite läuft. Dann: blockiert das Gate.

**Out-of-Scope:** UI-Tests und konkrete Joiner-Mover-Leaver-Fachprozesse der IAM-/IGA-Anwendung.

---

### LH-FA-23 — Wiederanlauf-, Sicherheits- und Release-E2E

**Beschreibung:** Verbindliche E2E-Fälle decken Regelpaket-Freigabe, Snapshot-Pinning, Fehler/Wiederanlauf, Idempotenz, konkurrierende Änderungen, unberechtigte Zugriffe, Audit und Secret-Redaction ab. Release-Gates unterscheiden schnelle Embedded-Smokes, vollständige Suiten für die Embedded Runtime und jedes ausgelieferte Betriebsadapter-Artefakt sowie zusätzliche Infrastrukturtests der Betriebsadapter; ohne Betriebsadapter-Artefakt entfallen die Läufe gegen einen Betriebsadapter und werden als „nicht ausgeliefert“ ausgewiesen (LH-FA-11). Ein Pflichtfall prüft die Mandantentrennung des Grundmodells der Single-Tenant-Installation: Zugriffe über Installationsgrenzen hinweg werden verweigert.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Provisionierungsauftrag wird nach simuliertem Crash wiederholt. Wenn: der Wiederanlauf abgeschlossen ist. Dann: ist genau eine fachliche Wirkung entstanden; Zustand, Audit und Outbox bleiben konsistent.
- **Boundary (Mandantentrennung):** Gegeben: Zwei getrennte Installationen A und B mit eigener Persistenz und ein Principal, der nur in A berechtigt ist. Wenn: er auf ein Objekt von B zugreift. Dann: wird der Zugriff verweigert, ohne Datenleck, Mutation oder Ereignis in B.
- **Negative:** Gegeben: Ein unberechtigter Request oder ein manipuliertes Regelpaket. Wenn: er bzw. es in der E2E-Suite verarbeitet wird. Dann: entsteht weder eine Mutation noch ein Outbox-Auftrag noch ein externer Effekt; entsteht eine solche Wirkung, schlägt der E2E-Test fehl.
- **Negative (Release-Freigabe):** Gegeben: Der Fall zur Mandantentrennung ist nicht ausgeführt, fehlgeschlagen oder ohne Laufnachweis. Wenn: eine Release-Freigabe angefordert wird. Dann: wird sie verweigert; ein nicht ausgeführter Pflichtfall wird weder als bestanden gewertet noch stillschweigend übersprungen.

**Out-of-Scope:** Ersatz von Unit-, Port-Contract-, Security-Negativ- oder Performance-Tests.

---

### LH-FA-24 — Providerneutrale Authentisierung

**Beschreibung:** Aufrufer werden über OIDC-Access-Tokens authentisiert, ohne die Anwendungsfälle an einen bestimmten Identity Provider zu koppeln; der Anwendungsfall erhält einen providerneutralen Sicherheitskontext.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein gültiges OIDC-Access-Token. Wenn: es geprüft wird. Dann: wird es als providerneutraler Sicherheitskontext an einen autorisierten Anwendungsfall übergeben.
- **Boundary:** Gegeben: Eine Schlüsselrotation, eine Uhrzeitabweichung innerhalb der dokumentierten, versionierten Toleranz oder ein ablaufendes Token. Wenn: das Token geprüft wird. Dann: folgt das Ergebnis der dokumentierten Toleranz- und Rotationsregel; eine Uhrzeitabweichung innerhalb der Toleranz führt nicht zur Abweisung, ein abgelaufenes Token außerhalb der Toleranz wird abgewiesen.
- **Negative:** Gegeben: Falscher Issuer oder falsche Audience, ungültige Signatur, abgelaufenes Token oder ID-Token statt Access-Token. Wenn: die Anfrage eintrifft. Dann: wird sie abgewiesen, bevor eine Mutation erfolgt.

**Out-of-Scope:** Keycloak als Pflicht-IdP oder IAM-Fachautorisierung allein aus Realm-Rollen.

---

### LH-FA-25 — Keycloak als optionales Provisionierungsziel

**Beschreibung:** Keycloak ist ein optionales Provisionierungsziel: Ein Connector setzt kataloggesteuerte Berechtigungsänderungen in Keycloak um und verifiziert den Zielzustand (Randbedingung: LH-RB-07). Die technische Identität des Connectors ist ein dedizierter Client mit Service-Account (Client Credentials), der nur die Rollen trägt, die für die Verwaltung von Benutzern, Gruppen und Rollenzuordnungen nötig sind; die Konfiguration des Realms gehört nicht dazu. Gegenstand sind die Zuordnung von Realm- und Client-Rollen sowie die Gruppenzuordnung. Die Policy der Anbindung verantwortet der Security Owner. Die Kriterien gelten für jeden ausgelieferten Keycloak-Connector.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein ausgelieferter Keycloak-Connector und eine autorisierte, kataloggesteuerte Berechtigungsänderung, die einen Provisionierungsauftrag erzeugt. Wenn: der Connector ihn ausführt. Dann: ist die Änderung in Keycloak umgesetzt und der Connector hat den Zielzustand verifiziert.
- **Boundary:** Gegeben: Eine Wiederholung nach Timeout, eine bereits vorhandene Zuordnung oder ein Rate Limit des Zielsystems. Wenn: der Auftrag erneut ausgeführt wird. Dann: entsteht keine doppelte fachliche Wirkung.
- **Negative:** Gegeben: Fehlende Adminrechte, unbekannte Realm-Zuordnung, ein dauerhaft fehlerhafter Zielzustand oder eine Verbindung ohne Transportabsicherung. Wenn: der Auftrag ausgeführt wird. Dann: endet er in einem nachvollziehbaren Fehler bzw. in Quarantäne, nicht in stillschweigendem Erfolg; eine Verbindung ohne Transportabsicherung wird nicht aufgebaut.
- **Negative (Rechtegrenze):** Gegeben: Ein Auftrag, der die Konfiguration des Realms ändern oder die Rechte des Service-Accounts erweitern würde. Wenn: der Auftrag ausgeführt wird. Dann: endet er in Quarantäne ohne Wirkung in Keycloak.

**Out-of-Scope:** Änderung der Konfiguration des Realms; Eine globale ACID-Transaktion mit Keycloak; generische Keycloak-Verwaltung im BLF-Kern; Verwaltung oder Synchronisation von Passwörtern der Zielbenutzer.

---

### LH-FA-26 — IAM-/IGA-Funktionen als einbettbare Libraries

**Beschreibung:** Kotlin-/Java-Hostanwendungen binden benötigte IAM-/IGA-Module direkt über veröffentlichte Maven-Artefakte ein und nutzen typisierte In-Process-APIs ohne separaten IAM-Server.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine externe JVM-Consumer-Anwendung bindet IAM-API, Identity und Access sowie Embedded Runtime ein. Wenn: sie die Ports initialisiert und einen autorisierten Identitäts- und Berechtigungsanwendungsfall ausführt. Dann: läuft dieser vollständig in-process.
- **Boundary:** Gegeben: Nur ein Teil der IAM-Module wird eingebunden. Wenn: die Anwendung gebaut und gestartet wird. Dann: sind unbenutzte Module keine Pflichtabhängigkeit; die übrigen auszuschließenden Pflichtabhängigkeiten nennt LH-QA-25.
- **Negative:** Gegeben: Eine Port-Implementierung fehlt oder die Modulversionen sind inkompatibel. Wenn: die Anwendung gebaut oder gestartet wird. Dann: entsteht ein eindeutiger Bootstrap-/Buildfehler, kein stillschweigender Remote-Fallback.

**Out-of-Scope:** Ein zwingend separat betriebener IAM-Server oder beliebiger kundenseitiger ausführbarer Regelcode.

---

### LH-FA-27 — Öffentliche IAM-Library-API und optionale Betriebsadapter

**Beschreibung:** Die IAM-Library stellt eine öffentliche, versionierte API bereit, die embedded und über optionale Betriebsadapter (siehe Glossar) nutzbar ist; Java-Consumer verwenden sie ohne Kotlin-spezifische Annahmen. Ohne Betriebsadapter-Artefakt im Release entfällt der Lauf über einen Betriebsadapter und wird als „nicht ausgeliefert“ ausgewiesen (LH-FA-11).

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Derselbe fachliche IAM-Anwendungsfall und die veröffentlichte IAM-API. Wenn: er embedded und über jedes ausgelieferte Betriebsadapter-Artefakt ausgeführt wird. Dann: stimmen Ergebnisse und Sicherheitsinvarianten überein.
- **Boundary:** Gegeben: Ein Java-Consumer. Wenn: er die dokumentierten Java-kompatiblen API-Oberflächen nutzt. Dann: benötigt er keine Kotlin-spezifischen Compilerannahmen.
- **Negative:** Gegeben: Eine Breaking Change ohne Versions-/ABI-Prüfung oder eine Adapterabhängigkeit im IAM-Domänenkern. Wenn: das Release- bzw. das Architektur-Gate läuft. Dann: blockiert das Release-Gate die Veröffentlichung bzw. schlägt das Architektur-Gate fehl.

**Out-of-Scope:** Pflicht-HTTP-Aufrufe innerhalb der eingebetteten IAM-Library.

---

### LH-FA-28 — SCIM 2.0 als optionales Provisionierungsziel

**Beschreibung:** Ein SCIM-2.0-Dienst (Service Provider) ist ein optionales Provisionierungsziel: Ein Connector setzt kataloggesteuerte Änderungen an Benutzern und Gruppen als SCIM-Client um und verifiziert den Zielzustand (Randbedingung: LH-RB-08). Das System ist dabei ausschließlich Client; es stellt keinen SCIM-Endpunkt bereit. Die Kriterien gelten für jeden ausgelieferten SCIM-Connector.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine autorisierte, kataloggesteuerte Änderung an einem Benutzer oder an einer Gruppenmitgliedschaft erzeugt einen Provisionierungsauftrag für ein ausgeliefertes SCIM-Zielsystem. Wenn: der Connector ihn ausführt. Dann: ist die Änderung im Zielsystem umgesetzt, der Connector hat den Zielzustand durch Lesen verifiziert, und der Auftrag speichert die externe Kennung der Zielressource ohne Secrets.
- **Boundary:** Gegeben: Eine Wiederholung nach Timeout, eine im Zielsystem bereits vorhandene Ressource, ein Rate Limit des Zielsystems oder ein Zielbestand, den das Zielsystem seitenweise liefert. Wenn: der Auftrag erneut ausgeführt oder der Zielzustand abgeglichen wird. Dann: entsteht keine doppelte fachliche Wirkung, eine vorhandene Ressource wird über ihre externe Kennung bzw. ihr Abgleichsmerkmal wiederverwendet, und der Abgleich berücksichtigt den gesamten Zielbestand, nicht nur die erste Seite.
- **Negative:** Gegeben: Ungültige Zugangsdaten, eine vom Zielsystem abgelehnte Operation, eine vom Zielsystem nicht unterstützte Operation, eine Verbindung ohne Transportabsicherung oder ein Zielzustand, der nach der Operation vom Sollzustand abweicht. Wenn: der Auftrag ausgeführt wird. Dann: endet er in einem nachvollziehbaren Fehler bzw. in Quarantäne, nicht in stillschweigendem Erfolg; eine Verbindung ohne Transportabsicherung wird nicht aufgebaut; Zugangsdaten erscheinen weder in Fehlermeldungen noch in Protokollen.

**Out-of-Scope:** Das System als SCIM-Server (eingehende Provisionierung durch fremde Systeme); SCIM-Bulk-Operationen; Verwaltung oder Synchronisation von Passwörtern der Zielbenutzer; herstellerspezifische Abweichungen vom Standard, soweit sie nicht über die Konfiguration des Connectors abbildbar sind; eine globale ACID-Transaktion mit dem Zielsystem; generische Verwaltung von SCIM-Zielsystemen im BLF-Kern.

---

### LH-FA-29 — LDAP als optionales Provisionierungsziel

**Beschreibung:** Ein LDAP-v3-Verzeichnisdienst ist ein optionales Provisionierungsziel: Ein Connector setzt kataloggesteuerte Änderungen an Benutzern und Gruppen als LDAP-Client um und verifiziert den Zielzustand (Randbedingung: LH-RB-09). Das System ist dabei ausschließlich Client; es stellt keinen LDAP-Dienst bereit. Referenzverzeichnis ist OpenLDAP; weitere Verzeichnisdienste, etwa Active Directory, werden nur ausgeliefert, wenn der Auftraggeber sie betreibt (LH-FA-05). Die Kriterien gelten für jeden ausgelieferten LDAP-Connector.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine autorisierte, kataloggesteuerte Änderung an einem Benutzer oder an einer Gruppenmitgliedschaft erzeugt einen Provisionierungsauftrag für ein ausgeliefertes Verzeichnis. Wenn: der Connector ihn ausführt. Dann: ist die Änderung im Verzeichnis umgesetzt, der Connector hat den Zielzustand durch Lesen verifiziert, und der Auftrag speichert den Distinguished Name des Zielobjekts ohne Secrets.
- **Boundary:** Gegeben: Eine Wiederholung nach Timeout, ein im Verzeichnis bereits vorhandener Eintrag oder bereits vorhandenes Gruppenmitglied, ein Verzeichnis, das Suchergebnisse seitenweise oder mit Verweisen auf andere Server liefert, oder ein Objekt, das zwischenzeitlich umbenannt oder verschoben wurde. Wenn: der Auftrag erneut ausgeführt oder der Zielzustand abgeglichen wird. Dann: entsteht keine doppelte fachliche Wirkung, ein vorhandenes Objekt wird über sein Abgleichsmerkmal wiederverwendet, und der Abgleich berücksichtigt den gesamten Zielbestand, nicht nur die erste Seite.
- **Negative:** Gegeben: Ungültige Zugangsdaten, fehlende Schreibrechte im Verzeichnis, ein Schemaverstoß, den das Verzeichnis ablehnt, eine Verbindung ohne Transportabsicherung oder ein Zielzustand, der nach der Operation vom Sollzustand abweicht. Wenn: der Auftrag ausgeführt wird. Dann: endet er in einem nachvollziehbaren Fehler bzw. in Quarantäne, nicht in stillschweigendem Erfolg; eine unverschlüsselte Verbindung wird nicht aufgebaut; Zugangsdaten erscheinen weder in Fehlermeldungen noch in Protokollen.

**Out-of-Scope:** Das System als LDAP-Server oder Verzeichnisdienst; Verwaltung oder Synchronisation von Passwörtern der Zielbenutzer; Verzeichnisreplikation und Schema-Administration des Zielverzeichnisses; herstellerspezifische Erweiterungen, soweit sie nicht über die Konfiguration des Connectors abbildbar sind; eine globale ACID-Transaktion mit dem Verzeichnis; generische Verzeichnisverwaltung im BLF-Kern.

---

### LH-FA-30 — Cloud- und Infrastruktur-Ziele als optionale Provisionierungsziele

**Beschreibung:** Die folgenden Cloud- und Infrastrukturdienste sind optionale Provisionierungsziele. Je ausgeliefertem Ziel setzt ein Connector kataloggesteuerte Änderungen an Identitäten und deren Zuordnung zu bereits im Ziel definierten Rollen, Berechtigungssätzen oder Policies um und verifiziert den Zielzustand (Randbedingung: LH-RB-10). Die Rollen-, Berechtigungssatz- und Policy-Definitionen selbst sind nicht Gegenstand. Der Connector authentisiert sich am Ziel über Workload-Identität bzw. OIDC-Föderation, nicht über langlebige Schlüssel. Je Konfiguration gilt genau ein Geltungsbereich (ein Konto, ein Projekt, eine Subscription bzw. ein Namespace des Ziels). Die Kriterien gelten für jeden ausgelieferten Connector. Gegenstand der Provisionierung ist je Ziel:

- **AWS IAM:** Benutzer und Gruppen innerhalb eines AWS-Kontos (API `iam`) sowie die Zuordnung bereits vorhandener Policies zu Benutzern, Gruppen und vorhandenen Rollen.
- **AWS IAM Identity Center:** Benutzer und Gruppen im Identity Store sowie die Zuweisung bereits definierter Berechtigungssätze an Identitäten für Konten (APIs `identitystore` und `sso-admin`); AWS IAM Identity Center ist ein vom AWS IAM getrenntes Ziel.
- **Google Workspace / Cloud Identity:** Benutzer, Gruppen und Gruppenmitgliedschaften; ausgeliefert nur, wenn der Auftraggeber Workspace nutzt und eine eigene reproduzierbare Emulation der Directory API für die Integrations-E2E existiert.
- **Azure RBAC:** ausschließlich Rollenzuweisungen an Identitäten auf einem festgelegten Geltungsbereich, aus bereits definierten Rollen; Benutzer und Gruppen des Verzeichnisdienstes Entra ID sind ein anderes Ziel und nicht Gegenstand.
- **Kubernetes RBAC:** ausschließlich Bindungen von Subjekten an vorhandene Rollen bzw. Cluster-Rollen.
- **HashiCorp Vault:** Entities und Gruppen sowie deren Zuordnung zu vorhandenen Policies.

Das System ist dabei ausschließlich Client des jeweiligen Ziels.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine autorisierte, kataloggesteuerte Änderung erzeugt einen Provisionierungsauftrag für ein ausgeliefertes Cloud- oder Infrastruktur-Ziel. Wenn: der Connector ihn ausführt. Dann: ist die Zuordnung im Ziel umgesetzt, der Connector hat den Zielzustand durch Lesen verifiziert, und der Auftrag speichert die externe Kennung des Zielobjekts ohne Secrets.
- **Boundary:** Gegeben: Eine Wiederholung nach Timeout, eine im Ziel bereits vorhandene Zuordnung, ein Rate Limit oder Throttling des Ziels, ein seitenweise gelieferter Zielbestand oder eine nur eventual-consistent sichtbare Änderung des Ziels. Wenn: der Auftrag erneut ausgeführt oder der Zielzustand abgeglichen wird. Dann: entsteht keine doppelte fachliche Wirkung, die Verifikation wartet im Rahmen der Retry-Policy auf die Sichtbarkeit der Änderung, und der Abgleich berücksichtigt den gesamten Zielbestand.
- **Negative:** Gegeben: Ungültige oder abgelaufene Zugangsdaten des Connectors, eine Zuordnung, die die Rechte des Connectors übersteigen würde, eine im Ziel nicht vorhandene Rolle oder Policy, eine vom Ziel abgelehnte Operation, eine Verbindung ohne Transportabsicherung oder ein Zielzustand, der nach der Operation vom Sollzustand abweicht. Wenn: der Auftrag ausgeführt wird. Dann: endet er in einem nachvollziehbaren Fehler bzw. in Quarantäne, nicht in stillschweigendem Erfolg; eine Verbindung ohne Transportabsicherung wird nicht aufgebaut; der Connector legt weder Rollen, Berechtigungssätze noch Policies selbst an noch erweitert er seine eigenen Rechte; Zugangsdaten erscheinen weder in Fehlermeldungen noch in Protokollen.
- **Negative (Authentisierung):** Gegeben: Eine Connector-Konfiguration hinterlegt einen langlebigen statischen Schlüssel statt einer Workload-Identität. Wenn: die Konfiguration validiert wird. Dann: wird sie abgewiesen; es wird keine Verbindung zum Ziel aufgebaut.

**Out-of-Scope:** Anlage und Änderung der Rollen-, Berechtigungssatz- und Policy-Definitionen im Ziel (nur die Zuordnung von Identitäten zu vorhandenen Definitionen), bei AWS IAM auch Inline- und Trust-Policies sowie Zugangsschlüssel und Anmeldeprofile der Benutzer; Verwaltung von Secrets, Schlüsseln, Workloads und sonstigen Ressourcen des Ziels; Zugriff auf Secret-Inhalte; Verwaltung oder Synchronisation von Passwörtern der Zielbenutzer; Verwaltung mehrerer Konten, Mandanten oder Cluster über die konfigurierten Geltungsbereiche hinaus; eine globale ACID-Transaktion mit dem Ziel; generische Cloud-Verwaltung im BLF-Kern.

---

### LH-FA-31 — JDBC-/Datenbank-Connector als optionales Provisionierungsziel

**Beschreibung:** Eine relationale Datenbank einer Anwendung ist ein optionales Provisionierungsziel: Ein Connector setzt kataloggesteuerte Änderungen an Benutzern und Rollen über JDBC um und verifiziert den Zielzustand (Randbedingung: LH-RB-11). Gegenstand ist je konfiguriertem Ziel entweder die Verwaltung von Datenbankkonten und -rollen oder von Benutzer- und Rollenzeilen in Tabellen der Anwendung. Die Abbildung auf Tabellen, Spalten bzw. Datenbankrollen ist deklarative Konfiguration des Connectors; das System führt keine vom Kunden formulierten SQL-Anweisungen aus (LH-QA-01). Unterstütztes Produkt ist PostgreSQL (LH-RB-11); die Verwaltung von Datenbankkonten und -rollen ist nur dafür vorgesehen. Die technische Datenbankrolle des Connectors hat nur die Rechte, die die Abbildung braucht, und ihre Zugangsdaten stammen aus der Secret-Verwaltung. Die Kriterien gelten für jeden ausgelieferten JDBC-Connector.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine autorisierte, kataloggesteuerte Änderung an einem Benutzer oder einer Rollenzuordnung erzeugt einen Provisionierungsauftrag für ein ausgeliefertes Datenbank-Ziel mit gültiger Abbildung. Wenn: der Connector ihn ausführt. Dann: ist die Änderung in der Datenbank umgesetzt, der Connector hat den Zielzustand durch Lesen verifiziert, und der Auftrag speichert die Schlüssel des Zielobjekts ohne Secrets.
- **Boundary:** Gegeben: Eine Wiederholung nach Timeout, ein bereits vorhandener Datensatz bzw. eine bereits vorhandene Rollenzuordnung, ein Sperr- oder Deadlock-Konflikt in der Datenbank oder ein Zielbestand, der nur seitenweise gelesen werden kann. Wenn: der Auftrag erneut ausgeführt oder der Zielzustand abgeglichen wird. Dann: entsteht keine doppelte fachliche Wirkung, jede Mutation läuft in einer lokalen Transaktion der Zieldatenbank, und der Abgleich berücksichtigt den gesamten Zielbestand.
- **Negative:** Gegeben: Ungültige Zugangsdaten, fehlende Datenbankrechte, eine Constraint-Verletzung in der Zieldatenbank, ein Attributwert mit SQL-Injection-Payload, ein nicht in der Abbildung konfigurierter Tabellen- oder Spaltenname, eine Verbindung ohne Transportabsicherung oder ein Zielzustand, der nach der Operation vom Sollzustand abweicht. Wenn: der Auftrag ausgeführt wird. Dann: endet er in einem nachvollziehbaren Fehler bzw. in Quarantäne, nicht in stillschweigendem Erfolg; Attributwerte werden ausschließlich als Parameter übergeben, nie als SQL-Text ausgeführt; Bezeichner stammen nur aus der validierten Abbildung und werden, auch wo das Produkt keine Parameter zulässt (etwa in Verwaltungsanweisungen für Datenbankkonten und -rollen), nur nach Validierung gegen die Abbildung und produktgerechter Quotierung verwendet, nie als vom Kunden formulierter SQL-Text; eine unverschlüsselte Verbindung wird nicht aufgebaut; Zugangsdaten erscheinen weder in Fehlermeldungen noch in Protokollen.

**Out-of-Scope:** Vom Kunden formulierte SQL-Anweisungen, Skripte oder Stored Procedures; Schemaänderungen an Anwendungsdaten (Tabellen, Spalten, Indizes) und Migrationen der Zieldatenbank, wobei die Verwaltung von Datenbankkonten und -rollen Gegenstand dieser Anforderung ist und von diesem Ausschluss nicht erfasst wird; Verwaltung oder Synchronisation von Passwörtern der Zielbenutzer; Zugriff auf Daten außerhalb der konfigurierten Abbildung; verteilte (XA-)Transaktionen und eine globale ACID-Transaktion mit dem Ziel; generische Datenbankverwaltung im BLF-Kern.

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

### LH-QA-05 — API-Performance

- **Anforderung:** Im Lastprofil der Messmethode liegt das 95. Perzentil der Antwortzeit bei Einzelobjekt-Leseoperationen (Abruf eines Objekts über seine Identität) unter 200 ms und bei Einzelobjekt-Mutationen (Änderung eines Attributs mit erwarteter Version, wie im Happy Path von LH-FA-02) unter 500 ms, ohne externe Provisionierungsdauer. Die Werte gelten für die Referenzanwendung und jedes ausgelieferte Betriebsadapter-Artefakt; im Embedded-Betrieb hängt die Leistung von Host und Persistenz ab, der Nachweis weist die Messwerte deshalb als Messung der Referenzanwendung aus.
- **Messmethode:** Reproduzierbarer Lasttest mit 1.000.000 Objekten zu je 10 Attributen, einer Mischung aus 90 % Lesen und 10 % Schreiben bei 100 Requests/s über 15 Minuten nach Cache-Warmup, auf einem CI-Runner mit 4 vCPU und 16 GB Arbeitsspeicher mit einer PostgreSQL-Instanz; Ergebnisprotokoll mit Perzentilen je Operationsart.

### LH-QA-06 — Skalierbarkeit und Queue-Verarbeitung

- **Anforderung:** Bei 10.000 unabhängigen Recalculation-Jobs erreicht der Durchsatz mit zwei Workern mindestens das 1,6-Fache des Durchsatzes mit einem Worker (80 % Effizienz), ohne Ergebnisabweichungen oder doppelte wirksame Änderungen; die Quote gilt nur für parallelisierbare Aufträge. Ein Provisionierungsauftrag erreicht das Zielsystem im 95. Perzentil in unter 60 Sekunden ab seiner Erzeugung.
- **Messmethode:** Vergleichstest mit einem und zwei Worker-Replikaten bei identischem Datensatz und derselben Umgebung wie LH-QA-05; die Beschleunigung ist der Median aus 5 Läufen; Durchsatz, Fehler, Duplikatwirkungen und Queue-Restbestand messen. Die Dauer bis zum Zielsystem wird gegen ein Fake-Zielsystem mit Effektjournal im Lastprofil gemessen.

### LH-QA-07 — Berechtigungsisolation

- **Anforderung:** Ein nicht autorisierter Akteur darf keine fremden oder geschützten Objekte/Attribute über API, Eventpayloads oder Fehlermeldungen auslesen; Deny-by-default gilt für alle Zugriffe (Lesen und Schreiben).
- **Messmethode:** Rollenmatrix-basierte Negativtests für Lesen, Schreiben, Listen, Referenzen und Fehlermeldungen; Zugriffe eines Principals einer Installation auf eine andere Installation (Single-Tenant-Installation, LH-FA-23).

### LH-QA-08 — Betrieb und Wiederherstellbarkeit

- **Anforderung:** Persistente Daten sind durch dokumentierte Backup-/Restore-Verfahren wiederherstellbar; ein Restore muss Konsistenz von Objekten, Schemaversionen, Outbox, Audit und Jobs erhalten. Das Recovery Point Objective beträgt höchstens 5 Minuten, das Recovery Time Objective höchstens 1 Stunde. Datenverlust entsteht nur in der Datenbank; Outbox-Ereignisse werden mindestens einmal zugestellt (LH-QA-02). Im Embedded-Betrieb sind Backup und Wiederherstellung Sache des Hosts; der Nachweis weist die Werte der Referenzanwendung aus. Die Verfügbarkeit eines Betriebsadapters beträgt 99,9 % je Kalendermonat.
- **Messmethode:** Wiederherstellung in isolierter Testumgebung; referenzielle Konsistenz und Replay-/Idempotenzverhalten prüfen; RPO und RTO als gemessene Werte im Ergebnisprotokoll ausweisen. Die Verfügbarkeit ergibt sich aus der Auswertung minütlicher Bereitschaftsprüfungen des Betreibers über den Kalendermonat; sie wird im Betrieb ausgewiesen, nicht im Test.

### LH-QA-09 — Embedded-Betrieb ohne verteilte Infrastruktur

- **Anforderung:** Alle Kernfunktionen des Business Logic Frameworks sind innerhalb eines einzelnen JVM-Prozesses aufrufbar. Verteilte Laufzeitkomponenten sind optionale Adapter; die Embedded Runtime ist kein reiner Demo- oder Testmodus.
- **Messmethode:** CI-Test der monolithischen Referenzanwendung ohne Kubernetes, Broker oder Workflow-Server; Ausführung der funktionalen Konformitätssuite einschließlich Neustart- und Wiederanlaufszenario.

### LH-QA-10 — Betriebsmodellübergreifende Konformität

- **Anforderung:** Für identische, versionierte Regelpakete, Anfangszustände und fachliche Eingaben liefern die Embedded Runtime und jedes ausgelieferte Betriebsadapter-Artefakt nach Abschluss aller ausstehenden Aufträge identische kanonische fachliche Ergebnisse; ohne Betriebsadapter-Artefakt im Release entfällt der Lauf gegen einen Betriebsadapter und wird als „nicht ausgeliefert“ ausgewiesen (LH-FA-11).
- **Messmethode:** Parametrisierte gemeinsame Testfälle mit Ergebnis-Diff für Objektzustand, Regelentscheidung, Fehlercode und Abhängigkeitseffekte; absichtliche Abweichung muss den Quality Gate fehlschlagen lassen.

### LH-QA-11 — Zentralität und Regeltransparenz

- **Anforderung:** Jede kundenspezifische fachliche Entscheidung ist auf eine veröffentlichte Regeldefinition und Version zurückführbar. Regeländerungen lassen sich vor Aktivierung validieren und simulieren; technische Connectoren führen Entscheidungen nur aus.
- **Messmethode:** Automatisierte Prüfungen für Snapshot-Pinning, Entscheidungsprotokolle, Simulation ohne Seiteneffekt, Abhängigkeitsanalyse und verbotene Geschäftslogik in Adaptern.

### LH-QA-12 — Threat-Model-Abdeckung und Security-Gates

- **Anforderung:** Jede produktive Trust Boundary und jeder privilegierte Datenfluss muss einem versionierten Threat Model zugeordnet sein; jede als hoch/kritisch eingestufte Bedrohung benötigt eine geprüfte Gegenmaßnahme oder eine ausdrückliche, befristete Risikoakzeptanz des Security Owners (höchstens 90 Tage, einmal verlängerbar).
- **Messmethode:** Review der DFDs, Bedrohungs-IDs und Traceability-Matrix; CI prüft fehlende Pflichtfelder/Referenzen. Fachliches Security-Review bleibt erforderlich.

### LH-QA-13 — Regelpaket-Integrität und Privilegientrennung

- **Anforderung:** Veröffentlichte Pakete sind unveränderlich und gegen Manipulation verifizierbar. Privilegierte Regeländerungen erfordern getrennte Rollen für Erstellung und Freigabe; die Engine akzeptiert keine ungeprüften Snapshots. Audit-Ereignisse sind append-only (LH-FA-06): Ein erfasstes Ereignis wird nicht geändert oder gelöscht; Änderung oder Löschung über den Anwendungspfad wird abgelehnt und erfasst; ein Ablauf ist nur durch das dokumentierte, selbst als Ereignis erfasste Aufbewahrungsverfahren zulässig; Manipulation am Speicher ist erkennbar. Die Aufbewahrungsdauer beträgt 12 Monate im Online-Speicher, danach bleibt ein Ereignis im Archiv bis zum Ablauf der regulatorischen Frist; die Manipulationserkennung beruht auf einer Hash-Verkettung der Ereignisse, deren Kettenkopf täglich signiert wird.
- **Messmethode:** Manipulations-, Rollenmissbrauchs-, Replay- und Snapshot-Wechseltests; Nachweis eines Audit-Eintrags ohne Secret-Inhalte; Negativtest, der ein bestehendes Audit-Ereignis über den Anwendungspfad zu ändern und zu löschen versucht (Ablehnung und Erfassung des Versuchs prüfen), Prüfung, dass nur das Aufbewahrungsverfahren Ereignisse nach Ablauf der regulatorischen Frist entfernt und die Entfernung wie die Überführung ins Archiv als Ereignis erfasst wird, sowie Prüfung am Speicher, ob eine nachträgliche Veränderung, Entfernung oder Einfügung an der Hash-Verkettung erkennbar wird.

### LH-QA-14 — Ressourcengrenzen und sichere Fehler

- **Anforderung:** Die Rule Engine setzt konfigurierbare, testbare Limits für Auswertungsschritte, Laufzeit, Rekursion und Datenvolumen gegen dokumentierte, versionierte Grenzwerte durch. Bei Grenzverletzung erfolgt ein sicherer Abbruch ohne partielle fachliche Mutation.
- **Messmethode:** Negativtests mit übergroßen, tief verschachtelten und zyklischen Eingaben; keine Teilmutation und strukturierte Fehlercodes. Die Grenzwerte sind dokumentiert und versioniert; ihre Überschreitung ist der Prüfgegenstand.

### LH-QA-15 — Modulgrenzen und Dependency-Hygiene

- **Anforderung:** Öffentliche BLF-Artefakte haben dokumentierte API- und Abhängigkeitsgrenzen; es gibt keine Modulzyklen. Der generische Kern hängt nicht von IAM, Spring, Kafka, Kubernetes oder technischen Adaptern ab. Runtime-Adapter verwenden denselben Engine-Kern.
- **Messmethode:** Abhängigkeitsgraph des Builds, Architekturregel-Tests, Fail-Fixtures mit verbotener Abhängigkeit und Conformance-Tests für die Embedded Runtime und jedes ausgelieferte Betriebsadapter-Artefakt.

### LH-QA-16 — Veröffentlichungsqualität und Kompatibilität

- **Anforderung:** Ein Release enthält ein gültiges Maven BOM mit ausschließlich publizierten BLF-Artefakten, vollständige Maven-Metadaten, unveränderliche Versionen und dokumentierte API-Kompatibilitätsentscheidungen.
- **Messmethode:** Maven- und Gradle-Consumer-Smoke-Tests in isolierten Projekten, API-Diff gegen letzte freigegebene Version, POM/BOM- und Artefakt-Repository-Prüfung; Release-Gate blockiert bei Fehlern.

### LH-QA-17 — SBOM-Vollständigkeit und Rückverfolgbarkeit

- **Anforderung:** 100 % der tatsächlich publizierten Framework-Artefakte besitzen einen nachprüfbaren SBOM-/Metadaten-Nachweis nach Artefakttyp; jedes veröffentlichte JAR besitzt eine SBOM im Format gemäß LH-RB-06. Aggregierte Release-SBOM und Artefaktliste stimmen überein.
- **Messmethode:** Schema-/Referenzvalidierung, Vergleich gegen Publikationsmanifest und Artefakt-Digests, negativer Tampering-Test.

### LH-QA-18 — Supply-Chain-Gates und Ausnahmedisziplin

- **Anforderung:** Keine Release-Freigabe bei nicht bewerteten Policy-Verstößen, ungültiger Signatur/Provenance oder unzulässiger Lizenz. Ausnahmen sind durch den Security Owner genehmigt, auf betroffene Komponente und Version begrenzt und befristet (höchstens 90 Tage, einmal verlängerbar; bei einer Schwachstelle mittlerer Schwere 30 Tage). Die Freigabe wird blockiert bei einer bekannten Schwachstelle mit CVSS-Wert ab 7,0, für die eine Korrektur verfügbar ist, bei einem Treffer in der Liste aktiv ausgenutzter Schwachstellen (KEV) und bei einer Lizenz, die AGPL, SSPL oder GPL ohne Classpath-Ausnahme ist. Der Vertrauensanker der Herkunftsnachweise ist die Identität des Build-Workflows (OIDC); bereits veröffentlichte Releases werden täglich neu bewertet, und bei einem Advisory der Schwere kritisch erscheint binnen 7 Tagen ein Release mit Korrektur.
- **Messmethode:** Negative Gate-Fixtures, Bericht-/Freigabeprüfung und verifizierter Veröffentlichungsnachweis; Schwellenwerte, Lizenzklassen und Fristen werden als Negativfixtures an der Grenze geprüft (Wert knapp unter und auf der Schwelle).

### LH-QA-19 — Architekturkonformität: prüfbare Ausnahmen und Durchsetzung

- **Anforderung:** Verbotene Modul-/Paketabhängigkeiten und Zyklen im Sinne von LH-QA-04 blockieren Pull Requests; technische Ausnahmen besitzen Regel-ID, Owner, Begründung, Scope und Ablaufdatum. SOLID-Heuristiken sind keine automatische Aussage über fachliche Qualität.
- **Messmethode:** Abhängigkeitsgraph des Builds, statische Architektur- und Code-Analyse, Review-Checkliste und Negativfixtures; abgelaufene Ausnahmen führen zum Gate-Fehler.

### LH-QA-20 — Adapter-Vertragskonformität und ABI-Stabilität

- **Anforderung:** Jeder veröffentlichte Adapter erfüllt seine Port-Contracts; öffentliche Maven-APIs werden gegen die letzte freigegebene Version verglichen. Die Embedded Runtime und jedes ausgelieferte Betriebsadapter-Artefakt verwenden dieselbe fachliche Engine.
- **Messmethode:** Gemeinsame Contract-Tests, Conformance-Fixtures, Kotlin-/JVM-ABI-Diff und isolierte Maven-/Gradle-Consumer-Smoke-Tests.

### LH-QA-21 — Reproduzierbare End-to-End-Abnahme

- **Anforderung:** Gemeinsame fachliche E2E-Fixtures laufen gegen die Embedded Runtime und jedes ausgelieferte Betriebsadapter-Artefakt mit identischen normalisierten Ergebnissen. Jeder Lauf ist isoliert, reproduzierbar, zeitlich begrenzt und einem Commit/Artefakt-Digest zugeordnet.
- **Messmethode:** E2E-Matrix, normalisierte Ergebnis-Diffs, deterministische Testdaten, maschinenlesbare Reports; fehlende oder nicht ausführbare Pflichtfälle blockieren die Freigabe; ohne Betriebsadapter-Artefakt im Release wird der Lauf gegen einen Betriebsadapter als „nicht ausgeliefert“ ausgewiesen (LH-FA-11).

### LH-QA-22 — Nachweis vollständiger Prozesswirkungen

- **Anforderung:** E2E-Assertions prüfen neben API-Antworten auch persistierten Zustand, Audit, Outbox, Prozessstatus, Snapshot-Version und beobachtete externe Effekte. Asynchrone Tests nutzen begrenztes Polling statt fixer Sleeps.
- **Messmethode:** Zustandsorakel, Fake-Zielsystem mit Effektjournal, Crash-/Replay- und Konkurrenz-Fixtures, isolierte Testumgebungen.

### LH-QA-23 — Sicherheit: Sicherheitsgrenzen und Datenminimierung

- **Anforderung:** Bei fehlender oder ungültiger Authentisierung bzw. Autorisierung erfolgt keine fachliche Mutation; Tokenvalidierung, Least Privilege und die Isolation externer Identitätsbereiche halten den Negativtests stand; Telemetrie, Audit und Fehlermeldungen enthalten keine Secrets (Secret-Redaktion).
- **Messmethode:** Negativtests für Tokenvalidierung, Least Privilege, Isolation externer Identitätsbereiche und Secret-Redaktion; in jedem Negativfall wird geprüft, dass keine fachliche Mutation stattgefunden hat.

### LH-QA-24 — Reproduzierbare Integrations-E2E

- **Anforderung:** Sofern ein Keycloak-Connector ausgeliefert wird, laufen seine Integrations-E2E reproduzierbar mit deterministischen Fixtures für jede ausgelieferte Runtime; ein fehlender oder nicht ausführbarer Test bzw. Runner blockiert das Gate und gilt nie als bestanden. Wird kein Keycloak-Connector ausgeliefert, weist das Ergebnis dies ausdrücklich aus.
- **Messmethode:** Reale Keycloak-Testinstanz, deterministische Fixtures, Zielzustands- und Audit-Assertions je ausgelieferter Runtime einschließlich der Rechtegrenze des Service-Accounts (LH-FA-25) mit Positiv- und Negativlauf; Gegenprobe: ein entfernter Test bzw. Runner lässt das Gate fehlschlagen.

### LH-QA-25 — Wartbarkeit: Library-First, minimale Laufzeitkopplung

- **Anforderung:** Für die in LH-FA-26 genannten Module (IAM-API, Identity und Access, Embedded Runtime) ist im aufgelösten Abhängigkeitsbaum weder ein separater IAM-Server noch Spring, Kafka, Kubernetes oder Keycloak eine Pflichtabhängigkeit; ihre Anwendungsfälle laufen in einer externen Kotlin- und einer externen Java-Consumer-Anwendung ohne separaten IAM-Server.
- **Messmethode:** Externe Kotlin- und Java-Consumer-Smoke-Tests ohne separaten IAM-Server; Abhängigkeitsbaum-Prüfung des veröffentlichten Artefakts gegen die genannten Pflichtabhängigkeiten; Gegenprobe: eine bewusst eingeführte Pflichtabhängigkeit lässt die Prüfung fehlschlagen.

### LH-QA-26 — Wartbarkeit: IAM-Publikations- und Kompatibilitätsqualität

- **Anforderung:** IAM-BOM, veröffentlichte POMs, API/ABI-Baselines, SBOM/Provenienz und Contract-/E2E-Parität werden an den tatsächlichen Release-Artefakten geprüft. Jedes im Release-Nachweis als implementiert ausgewiesene Gate besitzt einen archivierten Laufnachweis zu genau diesem Release; ein Gate ohne Laufnachweis wird nicht als implementiert oder bestanden ausgewiesen.
- **Messmethode:** Abgleich der im Release-Nachweis ausgewiesenen Gates gegen die archivierten Laufnachweise; Prüfung von IAM-BOM, POMs, API/ABI-Baselines, SBOM/Provenienz und Contract-/E2E-Parität an den veröffentlichten Artefakten; Gegenprobe: ein ausgewiesenes Gate ohne Laufnachweis lässt die Prüfung fehlschlagen.

### LH-QA-27 — Reproduzierbare SCIM-Integrations-E2E

- **Anforderung:** Sofern ein SCIM-Connector ausgeliefert wird, laufen seine Integrations-E2E reproduzierbar mit deterministischen Fixtures für jede ausgelieferte Runtime; ein fehlender oder nicht ausführbarer Test bzw. Runner blockiert das Gate und gilt nie als bestanden. Wird kein SCIM-Connector ausgeliefert, weist das Ergebnis dies ausdrücklich aus.
- **Messmethode:** Reale SCIM-Testinstanz (Service Provider), deterministische Fixtures, Zielzustands- und Audit-Assertions je ausgelieferter Runtime; Gegenprobe: ein entfernter Test bzw. Runner lässt das Gate fehlschlagen.

### LH-QA-28 — Reproduzierbare LDAP-Integrations-E2E

- **Anforderung:** Sofern ein LDAP-Connector ausgeliefert wird, laufen seine Integrations-E2E reproduzierbar mit deterministischen Fixtures für jede ausgelieferte Runtime; ein fehlender oder nicht ausführbarer Test bzw. Runner blockiert das Gate und gilt nie als bestanden. Wird kein LDAP-Connector ausgeliefert, weist das Ergebnis dies ausdrücklich aus.
- **Messmethode:** Reale LDAP-Testinstanz, deterministische Fixtures, Zielzustands- und Audit-Assertions je ausgelieferter Runtime; Gegenprobe: ein entfernter Test bzw. Runner lässt das Gate fehlschlagen.

### LH-QA-29 — Reproduzierbare Cloud- und Infrastruktur-Integrations-E2E

- **Anforderung:** Für jeden ausgelieferten Connector nach LH-FA-30 laufen die Integrations-E2E reproduzierbar mit deterministischen Fixtures für jede ausgelieferte Runtime; ein fehlender oder nicht ausführbarer Test bzw. Runner blockiert das Gate und gilt nie als bestanden. Ziele, für die kein Connector ausgeliefert wird, weist das Ergebnis ausdrücklich als nicht ausgeliefert aus.
- **Messmethode:** Je Ziel (AWS IAM und AWS IAM Identity Center zählen getrennt) eine reproduzierbare Testumgebung (Testinstanz oder Emulation); bei einer Emulation weist der Bericht ausdrücklich aus, dass sie Protokollverhalten und nicht echtes Cloud-Verhalten belegt; ein Lauf gegen ein echtes Testkonto ist eine optionale Zusatzprüfung; deterministische Fixtures, Zielzustands- und Audit-Assertions je ausgelieferter Runtime; Gegenprobe: ein entfernter Test bzw. Runner lässt das Gate fehlschlagen.

### LH-QA-30 — Reproduzierbare Datenbank-Integrations-E2E

- **Anforderung:** Sofern ein JDBC-Connector ausgeliefert wird, laufen seine Integrations-E2E je unterstütztem Datenbankprodukt reproduzierbar mit deterministischen Fixtures für jede ausgelieferte Runtime; ein fehlender oder nicht ausführbarer Test bzw. Runner blockiert das Gate und gilt nie als bestanden. Wird kein JDBC-Connector ausgeliefert, weist das Ergebnis dies ausdrücklich aus.
- **Messmethode:** Reale, isolierte Testdatenbank je Produkt, deterministische Fixtures, Zielzustands- und Audit-Assertions je ausgelieferter Runtime sowie Injection-Payloads aus LH-FA-31; Gegenprobe: ein entfernter Test bzw. Runner lässt das Gate fehlschlagen.

### LH-QA-31 — Usability: Einstieg und Fehlermeldungen

- **Anforderung:** Ein unabhängiger Entwickler baut mit der veröffentlichten Dokumentation einen lauffähigen Quickstart in höchstens 30 Minuten. Jede Fehlermeldung trägt einen stabilen Fehlercode (englischer Bezeichner) und einen Hinweis zur Behebung.
- **Messmethode:** Zeitmessung eines Quickstart-Durchlaufs durch einen Entwickler, der nicht zum Projektteam gehört, mit Protokoll im Release-Nachweis; automatisierte Prüfung, dass jeder dokumentierte Fehlercode einen Hinweis trägt; Gegenprobe: ein Fehlercode ohne Hinweis lässt die Prüfung fehlschlagen.

### LH-RB-01 — Plattform: Kotlin, JVM und Betriebsmodelle

- **Art:** technisch
- **Vorgabe:** Kotlin/JVM für Framework, Backend und Worker; produktiv unterstützter modularer Monolith ohne Kubernetes sowie Kubernetes als Zielplattform für den optional verteilten Betrieb. Unterstützt sind die zwei jüngsten JDK-LTS-Versionen (derzeit 21 und 25) sowie die aktuelle und die vorherige Kotlin-Minor-Version.
- **Nachweis:** Framework-JAR und monolithische Referenzanwendung ohne Cluster sowie, sofern ein Distributed-Betriebsadapter ausgeliefert wird, Kubernetes-Testbereitstellung der Distributed Runtime prüfen; Build und Konformitätstest laufen gegen jede unterstützte JDK- und Kotlin-Version.

### LH-RB-02 — Hexagonale Architektur

- **Art:** technisch
- **Vorgabe:** Hexagonale Architektur mit expliziten Driving und Driven Ports/Adaptern.
- **Nachweis:** Gemäß LH-QA-04 (Abhängigkeitsprüfung und automatisierte Architekturtests).

### LH-RB-03 — Telemetrie über OTLP

- **Art:** technisch
- **Vorgabe:** Telemetrie (Traces, Metriken, Logs) wird per OTLP an einen OpenTelemetry Collector als einheitlichen Empfänger exportiert (Anforderung: LH-QA-03); fachliches Audit wird unabhängig davon persistent gehalten.
- **Nachweis:** OTLP-Konfiguration, Telemetrie-Test und Audit-Integrationstest prüfen.

### LH-RB-04 — Eigenständiger Framework-Kern

- **Art:** technisch
- **Vorgabe:** Der Framework-Kern ist eigenständig und IAM-domänenunabhängig; Remote- und Persistenzintegration erfolgen nur über optionale Adapter gemäß LH-RB-02. Anforderungen: LH-FA-09, LH-FA-12; Grenzen: LH-QA-15.
- **Nachweis:** Gemäß LH-QA-15 sowie die Referenzanwendung in einer zweiten Beispieldomäne (LH-FA-09).

### LH-RB-05 — zurückgezogen (Randbedingung)

Der Eintrag war eine Liste offener Entscheidungen und keine Randbedingung. Die Nummer bleibt vergeben.

### LH-RB-06 — SBOM-Format CycloneDX

- **Art:** technisch
- **Vorgabe:** SBOMs werden maschinenlesbar im Format CycloneDX erzeugt (Anforderungen: LH-FA-18, LH-QA-17).
- **Nachweis:** Schema-Validierung jeder erzeugten SBOM gegen das Formatschema als Teil der Release-Prüfung (LH-QA-17).

### LH-RB-07 — Authentisierung über OIDC

- **Art:** technisch
- **Vorgabe:** Authentisierung erfolgt über OpenID Connect (OIDC); Keycloak ist kein Pflicht-IdP. Anforderungen: LH-FA-24, LH-FA-25.
- **Nachweis:** Tests der Tokenprüfung gemäß LH-FA-24 für die OIDC-Authentisierung; Sofern ein Keycloak-Connector ausgeliefert wird, Integrations-E2E gegen eine reale Keycloak-Testinstanz (LH-QA-24) für die Keycloak-Anbindung.

### LH-RB-08 — SCIM-2.0-Standard

- **Art:** technisch
- **Vorgabe:** Die Anbindung von SCIM-Zielsystemen folgt SCIM 2.0 (RFC 7642, RFC 7643, RFC 7644); das Zielsystem ist optional und kein Pflicht-Provisionierungsziel. Anforderung: LH-FA-28.
- **Nachweis:** Integrations-E2E gegen eine reale SCIM-Testinstanz (LH-QA-27).

### LH-RB-09 — LDAP-v3-Standard

- **Art:** technisch
- **Vorgabe:** Die Anbindung von Verzeichnisdiensten folgt LDAP v3 (RFC 4510 bis RFC 4519); das Zielsystem ist optional und kein Pflicht-Provisionierungsziel. Anforderung: LH-FA-29.
- **Nachweis:** Integrations-E2E gegen eine reale LDAP-Testinstanz (LH-QA-28).

### LH-RB-10 — Öffentliche Ziel-APIs der Cloud- und Infrastruktur-Ziele

- **Art:** technisch
- **Vorgabe:** Die Anbindung der Ziele nach LH-FA-30 erfolgt über die öffentlich dokumentierten APIs der jeweiligen Anbieter bzw. Projekte; die Ziele sind optional und kein Pflicht-Provisionierungsziel. Anforderung: LH-FA-30. AWS IAM und AWS IAM Identity Center sind getrennte Ziele mit eigenen APIs. Die Authentisierung am Ziel erfolgt über Workload-Identität bzw. OIDC-Föderation, nicht über langlebige Schlüssel.
- **Nachweis:** Integrations-E2E je ausgeliefertem Ziel (LH-QA-29).

### LH-RB-11 — JDBC als Zugriffsschnittstelle der Datenbank-Ziele

- **Art:** technisch
- **Vorgabe:** Der Zugriff auf Datenbank-Ziele erfolgt über JDBC; unterstütztes Produkt ist PostgreSQL; das Ziel ist optional und kein Pflicht-Provisionierungsziel. Anforderung: LH-FA-31.
- **Nachweis:** Integrations-E2E gegen eine reale Testdatenbank je unterstütztem Produkt (LH-QA-30).

### LH-RB-12 — Datenschutz: personenbezogene Daten

- **Art:** rechtlich
- **Vorgabe:** Das Löschen personenbezogener Daten ist das Löschen des Objekts als Command mit Restrict-Semantik (LH-FA-02); Audit-Ereignisse tragen nur Kennungen, keine Klartext-Personendaten (LH-FA-06). Die rechtliche Einordnung nach der Datenschutz-Grundverordnung nimmt der Datenschutzbeauftragte des Auftraggebers vor.
- **Nachweis:** Payload-Scanner mit synthetischen Personendaten über Audit-Ereignisse, Telemetrie und Fehlermeldungen ohne Treffer (LH-QA-03, LH-QA-23); schriftliche Bestätigung der rechtlichen Einordnung durch den Datenschutzbeauftragten des Auftraggebers vor der Abnahme.

### LH-RB-13 — Veröffentlichung über Maven Central

- **Art:** technisch
- **Vorgabe:** Release-Artefakte werden über das Central Portal von Maven Central veröffentlicht und signiert; die Group-ID ist `io.github.pt9912.openiam` (Anforderungen: LH-FA-16, LH-FA-17).
- **Nachweis:** Veröffentlichungsprüfung im isolierten Test-Repository mit Signatur- und Metadatenprüfung nach den Anforderungen des Central Portals (LH-QA-16).

## 5. Globale Out-of-Scope-Punkte

Die folgenden Punkte sind ausgeschlossen. Eine Aufnahme eines dieser Punkte braucht eine Änderung des Lastenhefts.

- Keine Funktionsparität zu One Identity Manager.
- Keine Ausführung kundeneigener Skripte, Plugins oder beliebiger SQL-Abfragen.
- Keine Verpflichtung zu einer bestimmten UI oder zu allen denkbaren Connectoren; ausgeliefert wird ein Connector nur nach der Regel in LH-FA-05.
- Keine Pflicht zur Nutzung von Kubernetes, Kafka oder Temporal im Monolithen.
- Keine Shared Multi-Tenancy: Mehrere Mandanten in einer Installation werden nicht zugesagt; Mandanten werden durch getrennte Installationen getrennt (LH-FA-23).
- Keine Anforderung an Bedienbarkeit, Barrierefreiheit und Internationalisierung einer Benutzeroberfläche. Begründung: Das System liefert keine vorgegebene Benutzeroberfläche. Einstieg, Dokumentation und Fehlermeldungen der Library regelt LH-QA-31; Fehler werden zusätzlich über stabile Fehlerkennungen maschinenlesbar ausgewiesen (LH-FA-08).

## 6. Glossar

| Begriff | Bedeutung im Lastenheft |
|---|---|
| Objekttyp (Object Type) | Versionierte, deklarative Definition eines Objekttyps |
| Objektinstanz (Object Instance) | Persistierte Instanz eines veröffentlichten Objekttyps; in den Kriterien kurz „Instanz“ |
| BLF | Business Logic Framework: der framework- und domänenunabhängige Kotlin/JVM-Kern |
| Metadaten-API | Schnittstelle der Library (typisierte In-Process-API, bei Einsatz eines Betriebsadapters zusätzlich dessen Schnittstelle), über die Objekttypen, Regelpakete und Prozessdefinitionen gepflegt und veröffentlicht werden |
| Regelpaket | Gemeinsam versioniertes, geprüftes und freigegebenes Bündel deklarativer Regeln |
| Snapshot | Unveränderlicher, veröffentlichter Stand der Schema- und Regelmetadaten, auf den sich eine Auswertung festlegt |
| Value Template | Eingeschränkter, validierter Ausdruck zur Wertberechnung |
| Driving Adapter | Technischer Eingang, der einen Inbound Port aufruft |
| Driven Adapter | Technischer Ausgang, der einen Outbound Port implementiert |
| Dauerhafte Warteschlange | Dauerhafte, wiederanlaufbare Warteschlange für Berechnungsaufträge; die Art der Persistenz legt das Lastenheft nicht fest |
| Outbox | In derselben Transaktion wie die Mutation gespeicherte Ereignisnachricht; benennt die Zusage, nicht das Umsetzungsmuster |
| Audit-Trail | Persistierter fachlicher Änderungs- und Entscheidungsnachweis aus append-only erfassten Audit-Ereignissen |
| Principal | Authentisierter Aufrufer (Person oder Dienst), dem Berechtigungen zugeordnet sind |
| Quarantäne | Zustand eines Provisionierungsauftrags, der nicht automatisch weiterverarbeitet wird, bis eine autorisierte, auditierte manuelle Entscheidung (Wiederaufnahme oder Verwerfen) vorliegt |
| Provisionierungsauftrag | Dauerhaft geführter Auftrag, einen Sollzustand in einem Zielsystem herzustellen; er trägt einen nachvollziehbaren Status (etwa erfolgreich, Fehlerstatus, Quarantäne) und die externe Korrelation zum Zielobjekt |
| Connector | Austauschbarer Driven Adapter, der Operationen an einem Zielsystem ausführt und dessen Zielzustand liest; er trifft keine kundenspezifischen fachlichen Entscheidungen (LH-FA-12) |
| Connector-Konfiguration | Versionierte, vor Aktivierung validierte Konfiguration eines Connectors ohne ausführbaren Code (LH-QA-01) |
| Sollzustand | Aus dem Regelkatalog berechneter Zustand, den ein Zielsystem erhalten soll |
| Zielzustand | Tatsächlicher, durch Lesen ermittelter Zustand im Zielsystem |
| Abgleichsmerkmal | Merkmal, über das ein vorhandenes Zielobjekt einem Objekt des Systems zugeordnet wird, damit es wiederverwendet statt doppelt angelegt wird |
| Provisionierungsziel (optional) | Zielsystem, an das ein Connector Änderungen weitergibt. „Optional“ heißt: kein Pflicht-Provisionierungsziel des Hosts und kein Pflichtbestandteil der Lieferung; ein Connector wird nach der Regel in LH-FA-05 ausgeliefert. Eine Familie ohne ausgelieferten Connector wird als „nicht ausgeliefert“ ausgewiesen, ohne die jeweilige Anforderung zu verletzen |
| Betriebsadapter | Optional ausgeliefertes Artefakt, das die Library in einem anderen Betriebsmodell als eingebettet betreibt (Distributed Runtime, Server-Adapter); Parität (LH-FA-11) und Runtime-übergreifende E2E (LH-FA-22) gelten für jedes ausgelieferte Betriebsadapter-Artefakt |
| Realm | Isolierter Identitätsbereich eines Keycloak-Servers; nur in den Keycloak-Anforderungen (LH-FA-25) verwendet |
| JDBC | Java-Standardschnittstelle für den Zugriff auf relationale Datenbanken; das System nutzt sie als Client für Datenbank-Ziele (LH-FA-31) |
| LDAP | Lightweight Directory Access Protocol v3 (RFC 4510–4519); Protokoll zum Zugriff auf Verzeichnisdienste. Das System tritt nur als Client auf (LH-FA-29) |
| SCIM | System for Cross-domain Identity Management 2.0 (RFC 7642–7644); Standardprotokoll zur Provisionierung von Benutzern und Gruppen. Das System tritt nur als Client auf (LH-FA-28) |
| Boundary | Grenzfall, der definiertes Verhalten verifiziert |
| SLO | Verbindlich vereinbartes Service-Level-Ziel; die Zielwerte stehen in LH-QA-05, LH-QA-06 und LH-QA-08 |
| Security Owner | Rolle `security-owner` mit benannter Vertretung; verantwortet Threat Model, Risikoakzeptanz und Ausnahmefreigaben sowie die Policy der Keycloak-Anbindung |
| Release-Manager | Rolle, die einen Release verantwortet; gibt einen inkompatiblen Release gemeinsam mit dem Security Owner frei |
| Embedded Runtime | Direkt in einer Host-JVM betriebene Framework-Laufzeit ohne Netzwerkzwang; Pflichtlieferung jedes Release |
| Distributed Runtime | Ausführungs- und Adapterkonfiguration für mehrere unabhängige Services; ein Betriebsadapter |
| Regelkatalog (Business Logic Catalog) | Zentrale, versionierte Quelle für deklarative fachliche Entscheidungen |
| Konformitätssuite | Dieselben fachlichen Testfälle für Embedded und Distributed Runtime |

## 7. Historie

Da der Dokumentstatus **Draft** ist, handelt es sich um eine überarbeitete Entwurfsfassung, nicht um eine akzeptierte Vertragsänderung. Die Historie dokumentiert Entwurfsänderungen; sie stellt keine fachliche Freigabe dar. Die Spalte „Verweis“ trägt nur externe Change Requests; keiner ist vermerkt.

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
| 0.11.0 | 2026-11-21 | Entwurfsüberarbeitung nach Review: Embedded Runtime als Pflichtlieferung, Distributed Runtime optional mit Gate-Regel (LH-FA-11, LH-FA-16, LH-FA-22, LH-QA-10, LH-QA-21); Deny-by-default für alle Zugriffe (LH-FA-06, LH-QA-07); Audit append-only (LH-FA-06, LH-QA-13); Kriterien für Wertebereiche und Löschen (LH-FA-01, LH-FA-02); Speicherlimit als Rechenaufwand und Datenvolumen (LH-FA-15); Boundary-Pfade LH-FA-14, LH-FA-17, LH-FA-21 geschärft; Out-of-Scope sachlich statt zeitlich formuliert (§5, LH-FA-05, LH-FA-16); Metadaten-API und Glossar ergänzt; LH-FA-03 technikneutral benannt; Randbedingungen mit aussagekräftigen Titeln; offene Entscheidungen zu Audit-Aufbewahrung, Datenschutz, Freigaberolle und Versionierung ergänzt | — |
| 0.12.0 | 2026-11-21 | SCIM 2.0 als optionales Provisionierungsziel (LH-FA-28, LH-QA-27, LH-RB-08); offene Entscheidung zum SCIM-Umfang ergänzt | — |
| 0.13.0 | 2026-11-21 | LDAP als optionales Provisionierungsziel (LH-FA-29, LH-QA-28, LH-RB-09); offene Entscheidung zum LDAP-Umfang ergänzt | — |
| 0.14.0 | 2026-11-21 | Cloud- und Infrastruktur-Ziele (AWS IAM / IAM Identity Center, Google Workspace / Cloud Identity, Azure RBAC, Kubernetes RBAC, HashiCorp Vault) als optionale Provisionierungsziele (LH-FA-30, LH-QA-29, LH-RB-10); offene Entscheidung zum Umfang ergänzt | — |
| 0.15.0 | 2026-11-21 | JDBC-/Datenbank-Connector als optionales Provisionierungsziel (LH-FA-31, LH-QA-30, LH-RB-11); offene Entscheidung zum Datenbank-Umfang ergänzt | — |
| 0.15.1 | 2026-11-21 | Offene Entscheidungen um Keycloak-Anbindung, Drift-Policy, Betriebsparameter der Provisionierung, Maven-Koordinaten, Freigabetechnik für Regelpakete, Nightly-Policy und Schlüsselabruf der Tokenprüfung ergänzt | — |
| 0.16.0 | 2026-11-21 | Entwurfsüberarbeitung nach Review: Betriebsadapter als Begriff, Parität und Runtime-übergreifende E2E durchgängig je ausgeliefertem Betriebsadapter-Artefakt (LH-FA-11, LH-FA-16, LH-FA-20, LH-FA-22, LH-FA-23, LH-FA-27, LH-QA-10, LH-QA-15, LH-QA-20, LH-QA-21, LH-RB-01); „optional“ bei Provisionierungszielen definiert, Kriterien je ausgeliefertem Connector (LH-FA-25, LH-FA-28 bis LH-FA-31, LH-QA-24, LH-RB-07, LH-RB-10); Audit-Aufbewahrung (LH-FA-06, LH-QA-13); Quarantäne, manuelle Entscheidung, Ergebnis-Audit und Transportabsicherung (LH-FA-05); LH-FA-30 und LH-FA-31 präzisiert; Passwörter der Zielbenutzer ausgeschlossen; Stakeholder und Usability-Ausschluss sachlich gefasst; Offene Entscheidungen auf Auftraggeber-Themen begrenzt; Glossar ergänzt | — |
| 0.16.1 | 2026-11-22 | Offene Entscheidung zur Keycloak-Version und zum Image-Digest der Testinstanz entfernt (kein Bestandssystem des Auftraggebers; technische Festlegung der Spezifikation); LH-RB-07 entsprechend | — |
| 0.17.0 | 2026-11-22 | Offene Entscheidungen auf Themen des Auftraggebers begrenzt: Web-Framework, Persistenz- und Messagingprodukt, Workflow-Engine, Uhrzeittoleranz, Grenzwerte der Regel-Engine, Komplexitätsschwellwert, Deadline-Budget, Drift-Policy, Positivlisten, Transportabsicherung je Ziel sowie Vertrauensanker und Freigabetechnik für Regelpakete sind technische Festlegungen des Projekts und stehen nicht mehr in der Tabelle; LH-FA-11, LH-FA-15, LH-FA-20, LH-FA-22, LH-FA-24 und LH-QA-14 verlangen dokumentierte, versionierte Grenzwerte statt eines offenen Werts | — |
| 0.18.0 | 2026-11-22 | Offene Entscheidungen des Auftraggebers entschieden und in die Anforderungen übernommen: Single-Tenant-Installation als Grundmodell und regulärer Fall zur Mandantentrennung (LH-FA-23, LH-QA-07, §5); Zielwerte für Performance, Skalierung, Verfügbarkeit, RPO und RTO (LH-QA-05, LH-QA-06, LH-QA-08); Audit-Aufbewahrung und Manipulationserkennung (LH-FA-06, LH-QA-13); Standardverhalten bei geschütztem Attribut (LH-FA-06); Security Owner, Release-Manager und befristete Ausnahmen (LH-FA-13, LH-FA-17, LH-FA-21, LH-QA-12, LH-QA-18, Glossar); Versionierung, JDK- und Kotlin-Unterstützung (LH-FA-17, LH-RB-01); Veröffentlichung über Maven Central mit Group-ID `io.github.pt9912.openiam` (LH-RB-13); Datenschutz (LH-RB-12); Usability (LH-QA-31); Regel zum Connector-Umfang (LH-FA-05); Anbindung von Keycloak, LDAP, Cloud- und Infrastruktur-Zielen und JDBC (LH-FA-25, LH-FA-29, LH-FA-30, LH-FA-31, LH-QA-29, LH-RB-10, LH-RB-11); Schwellenwerte der Supply-Chain-Gates (LH-QA-18) | — |
| 0.18.1 | 2026-11-22 | Cloud- und Infrastruktur-Ziele: AWS IAM und AWS IAM Identity Center als zwei getrennte Ziele geführt (LH-FA-30, LH-QA-29, LH-RB-10) | — |
| 0.18.2 | 2026-11-22 | Keycloak-Integrations-E2E: Messmethode um die Rechtegrenze des Service-Accounts ergänzt (LH-QA-24) | — |

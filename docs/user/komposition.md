# Eine Anwendung aus dem Framework zusammensetzen: Embedded Runtime und verteilte Komposition

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/spezifikation.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Entwickler/Integrator, der eine Anwendung mit dem Framework baut. Die Komposition, also die
Verdrahtung von Kern, Ports und Adaptern zu einer lauffähigen Anwendung, bilden Sie. Das Framework liefert die
Bausteine und diese Anleitung, aber keine fertige Komposition.

## 1. Was Sie bekommen und was Sie bilden

Das Framework liefert:

- den **Kern** (Objektmodell, Regeln, Entscheidungen, Prozesse) und die **Anwendungsschicht** mit den IAM-/IGA-Modulen
  als Libraries; zusammen bilden sie das Hexagon,
- die **Ports**, über die Kern und Anwendungsschicht Persistenz, Transaktion, Secrets, Messaging und Prozessausführung
  beziehen (Driven Ports) und über die Aufrufer ihre Anwendungsfälle auslösen (Driving Ports),
- je Technik einen optionalen **Adapter** zu diesen Ports, etwa den Persistenzadapter `blf-persistence-postgresql`, der
  PostgreSQL bedient; ein anderes Datenbankprodukt, einen anderen Broker oder einen eigenen Transport bedienen Adapter,
  die Sie selbst schreiben ([Einen eigenen Adapter schreiben](eigenen-adapter-schreiben.md)),
- das Testkit `blf-testing` mit den Vertragsfällen der Ports. Der Persistenzadapter leitet außerdem aus den
  registrierten Typen eine Schemadatei ab, als Hilfsartefakt für Ihre Skripte; das Framework führt nie DDL aus.

Sie bilden:

- den **Start** der Anwendung: Bootstrap, Konfiguration, Lifecycle und Dependency Injection. Das Framework steuert sie
  nicht selbst, sondern bietet dokumentierte Ports dafür,
- das **Schema** der Datenbank: Sie halten es mit einem eigenen Verfahren aktuell (Abschnitt 2.3),
- die **Auswahl der Adapter** und die Anbindung der Ports, für die Ihre Anwendung keinen Adapter des Frameworks nutzt,
- die **Betriebsform**: alles in einem JVM-Prozess (Embedded Runtime) oder mehrere unabhängige Services (verteilte
  Komposition).

Beide Betriebsformen verwenden dieselbe fachliche Engine. Dieselben Typmodule und Regelpakete laufen in beiden ohne
fachliche Anpassung; unterschiedlich sind nur Zustellung und Latenz der Ereignisse.

## 2. Embedded Runtime: alles in einem JVM-Prozess

Die Embedded Runtime braucht keinen IAM-Server, kein HTTP, kein Kubernetes, keinen Message Broker und keinen
Workflow-Server. Sie ist produktiv nutzbar und kein reiner Testmodus.

### 2.1 Bausteine einbinden

Binden Sie über das BOM des Frameworks die Artefakte ein, die Ihre Anwendung braucht: den Kern, die IAM-Module, die Sie
verwenden, und einen Persistenzadapter (den mitgelieferten für PostgreSQL oder Ihren eigenen). Alle Artefakte stammen
aus demselben Release; ein Modul aus einer anderen Version weist der Start ab (`PORT_NOT_CONFIGURED`).

### 2.2 Ports anbinden

Ihr Bootstrap verbindet die Driving-Ports (Ihre Aufrufe) und die Driven-Ports (Persistenz, Transaktion, Audit) in
derselben JVM. Fehlt ein erforderlicher Port, endet der Start mit einem typisierten Fehler, bevor die Anwendung eine
Anfrage annimmt:

| Fehlt oder stimmt nicht | Fehlerbild |
|---|---|
| Der Transaktionsadapter (`UnitOfWork`) | `TRANSACTION_ADAPTER_NOT_CONFIGURED`; die Datenhaltung bleibt unverändert |
| Ein anderer erforderlicher Port, oder ein Modul aus einer anderen Version | `PORT_NOT_CONFIGURED` |
| Ein `SecretProvider`, obwohl die Konfiguration eine Referenz auf ein Secret nennt | `PORT_NOT_CONFIGURED` |
| Eine Typdeklaration ist ungültig | `TYPE_REGISTRATION_INVALID` |

Persistente Mutationen laufen in **einer** lokalen Transaktion: Objekt- und Relationsänderung, Audit, Ausgangsnachricht
(Outbox) und die Anlage der Neuberechnungsaufträge. Die Aufträge verarbeiten lokale Worker aus einer persistenten
Warteschlange; nach einem Neustart setzen sie fort, ohne doppelte fachliche Wirkung. Einen verteilten Broker braucht
dafür nichts.

### 2.3 Typmodule registrieren und das Schema aktuell halten

Ihr Bootstrap lädt die Typmodule aus dem Classpath und registriert sie. Daraus leitet das Framework die Validierung und
einen unveränderlichen, versionierten Snapshot der Typen ab. Eine Änderung der Typen ist ein neues Release Ihrer
Anwendung und gilt mit dessen Start; das Framework lädt Typen nicht nach.

Das Framework migriert die Datenbank nicht und führt auch beim Start kein DDL aus. Das Schema halten Sie selbst
aktuell, mit einem Verfahren Ihrer Wahl, etwa einem Schritt Ihres Builds oder Ihrer Auslieferung. Als Hilfe leitet der
mitgelieferte Persistenzadapter aus den registrierten Typen eine Schemadatei in einem neutralen Format ab; Sie
erzeugen daraus die Skripte Ihres Datenbankprodukts. Die Verwendung ist kein Zwang. Je Release bietet sich diese
Reihenfolge an:

1. Typmodule in der neuen Version bauen.
2. Schemadatei ableiten und die Skripte erzeugen, im Build.
3. Skripte auf die Datenbank anwenden, mit einer eigenen Rolle, die DDL darf.
4. Anwendung in der neuen Version starten, mit einer Rolle ohne DDL-Rechte.

Das Framework prüft nicht, ob das Schema zu den Typen des Release passt. Einen Vergleich zweier Snapshots bietet es als
Funktion an; was Sie mit seinem Ergebnis tun, etwa migrieren oder ablehnen, entscheiden Sie.

### 2.4 Ihre Prüfung der Komposition

Prüfen Sie Ihre Komposition ohne verteilte Infrastruktur: Starten Sie die Anwendung auf einem Schema, das Sie für
dieses Release aktualisiert haben, und führen Sie die fachlichen Konformitätsfälle des Frameworks aus (dasselbe Szenario
muss in jeder Ihrer Kompositionen dieselben normalisierten Ergebnisse liefern). Beenden Sie die Anwendung zwischen
Commit und Verarbeitung eines Berechnungsauftrags: Nach dem Neustart wird der Auftrag aufgenommen.

## 3. Verteilte Komposition: mehrere unabhängige Services

Eine verteilte Komposition bilden Sie nur, wenn Ihr Betriebsmodell mehrere Services verlangt. Sie ersetzt keine
fachliche Regel; sie verteilt dieselbe Engine auf mehrere Prozesse.

### 3.1 Was sich gegenüber der Embedded Runtime ändert

- **Datenhaltung:** Eine Installation hat genau **eine** transaktionale Datenhaltung für Objekte, Aufträge, Outbox und
  Audit. Alle Services Ihrer Installation teilen sie. Nur so bleibt der Audit-Eintrag in der Transaktion der Mutation.
- **Messaging:** Ein Messaging-Adapter stellt die Ausgangsnachrichten zu. Der Nachrichtenschlüssel ist die
  Objektkennung; eine Reihenfolge folgt daraus nicht, und eine Nachricht kann mehrfach ankommen. Ihre Verbraucher sind
  idempotent.
- **Neuberechnung:** Statt im selben Commit legt ein Verbraucher die Aufträge aus den Ereignissen an und dedupliziert
  sie.
- **Prozesse:** Wollen Sie Prozessinstanzen von einer externen Workflow-Engine ausführen lassen, binden Sie deren
  Adapter ein; Status, Idempotenz und Fortsetzung der Instanz bleiben beim Framework. Ohne diesen Adapter führen Sie
  Prozesse wie in der Embedded Runtime aus.
- **Service-Identität:** Authentisieren Sie die Services am Broker gegenseitig (mTLS oder gleichwertig) und beschränken
  Sie sie per Zugriffsliste.

### 3.2 Dieselbe Reihenfolge je Release

Die Reihenfolge je Release gilt unverändert (Abschnitt 2.3): erst das Schema aktualisieren, dann alle Services starten.
Alle Services einer Installation laufen mit denselben Typmodulen desselben Release; das Framework vergleicht sie nicht
über Prozesse hinweg.

### 3.3 Plattform

Wie Sie die Services bereitstellen (Container, Orchestrierung, Hilfsprogramme für Vorab-Läufe), entscheidet Ihre
Plattform; das Framework schreibt sie nicht vor. Das Schema aktualisieren Sie vor dem Start der Services, mit einer
eigenen Rolle der Datenbank.

## 4. Weiterlesen

- [Einen eigenen Adapter schreiben](eigenen-adapter-schreiben.md): einen Adapter für einen Port des Frameworks
  schreiben und seine Konformität mit dem Testkit nachweisen.
- [TLS-Verbindungen betreiben](betrieb-transportabsicherung.md): Verbindungen zur Datenhaltung, zum Broker und zu den
  Zielsystemen sowie der Umgang mit Secrets.

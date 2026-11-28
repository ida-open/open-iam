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
- die ausgelieferte Policy `blf-policy` mit Berechtigungsmodell und Berechtigungsabfragen
  ([Autorisierung einrichten](autorisierung-einrichten.md)),
- die **Ports**, über die Kern und Anwendungsschicht Persistenz, Transaktion, Secrets, Messaging und Prozessausführung
  beziehen (Driven Ports) und über die Aufrufer ihre Anwendungsfälle auslösen (Driving Ports),
- je Technik einen **Adapter** zu diesen Ports, etwa den Persistenzadapter `blf-persistence-postgresql`, der
  PostgreSQL bedient; ein anderes Datenbankprodukt, einen anderen Broker oder einen eigenen Transport bedienen Adapter,
  die Sie selbst schreiben ([Einen eigenen Adapter schreiben](eigenen-adapter-schreiben.md)),
- das Testkit `blf-testing` mit den Vertragsfällen der Ports, darunter die Fälle zur Trennung der Mandanten. Der
  Persistenzadapter leitet außerdem aus den registrierten Typen eine Schemadatei ab, als Hilfsartefakt für Ihre
  Skripte; das Framework führt nie DDL aus.
- die **Mandantenfähigkeit**: Eine Installation bedient mehrere Mandanten, die das Framework in einer gemeinsamen
  Datenhaltung trennt, und die Verwaltung der Mandanten (Abschnitt 4).

Jedes Release enthält alle diese Bausteine, darunter jeden Adapter des Frameworks, auch die zu den Zielsystemen der
Provisionierung. Optional ist allein Ihre Nutzung: Kein Adapter ist Pflichtbestandteil Ihrer Anwendung, und Sie binden
nur ein, was Sie brauchen.

Sie bilden:

- den **Start** der Anwendung: Bootstrap, Konfiguration, Lifecycle und Dependency Injection. Das Framework steuert sie
  nicht selbst, sondern bietet dokumentierte Ports dafür,
- den **Mandantenkontext** an Ihren Driving Adaptern: Sie bestimmen, woher er stammt (Abschnitt 4.2),
- die **Eingänge des Betreibers** und ihre Absicherung ([Betreiber-Eingaben und Restore](betrieb-restore.md)),
- das **Schema** der Datenbank: Sie halten es mit einem eigenen Verfahren aktuell (Abschnitt 2.3),
- die **Auswahl der Adapter** und die Anbindung der Ports, für die Ihre Anwendung keinen Adapter des Frameworks nutzt,
- die **Betriebsform**: alles in einem JVM-Prozess (Embedded Runtime) oder mehrere unabhängige Services (verteilte
  Komposition).

Beide Betriebsformen verwenden dieselbe fachliche Engine. Dieselben Typmodule und Regelpakete laufen in beiden ohne
fachliche Anpassung; unterschiedlich sind nur Zustellung und Latenz der Ereignisse. Beide bedienen mehrere Mandanten
in einer Installation (Abschnitt 4).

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
| Eine Umsetzung von `PolicyPort` | `PORT_NOT_CONFIGURED` |
| Eine ungültige oder abweichende `INSTALLATION_ID` | `INSTALLATION_CONFIGURATION_INVALID` |
| Eine Typdeklaration ist ungültig | `TYPE_REGISTRATION_INVALID` |

Je nach eingebundenen Modulen brauchen Sie weitere Ports:

| Wenn Sie nutzen | binden Sie an |
|---|---|
| `blf-policy` | `CursorKeyProvider`, für den Security Officer `SystemRoleProvider` |
| die Identitätsverwaltung | `LookupKeyProvider`, `DurableMarkArchive` |
| die Persistenz (Löschprotokoll für den Restore) | `DeletionLogArchive` |
| führende Quellen | `IdentitySource`, etwa `open-iam-source-csv` |

Welche Identität ein Principal ist, führt das Framework selbst
([Principals zuordnen](autorisierung-einrichten.md#2-einem-principal-eine-identität-zuordnen)). Übergeben Sie beim
Start die Liste der Freigabeschlüssel und die Betreiberbindungen.

Persistente Mutationen laufen in **einer** lokalen Transaktion: Objekt- und Relationsänderung, Audit, Ausgangsnachricht
(Outbox) und die Anlage der Neuberechnungsaufträge. Die Aufträge verarbeiten lokale Worker aus einer persistenten
Warteschlange; nach einem Neustart setzen sie fort, ohne doppelte fachliche Wirkung. Einen verteilten Broker braucht
dafür nichts.

### 2.3 Typmodule registrieren und das Schema aktuell halten

Ihr Bootstrap lädt die Typmodule aus dem Classpath und registriert sie. Daraus leitet das Framework die Validierung und
einen unveränderlichen, versionierten Snapshot der Typen ab. Es gibt einen Typbestand je Installation: Alle Mandanten
verwenden dieselben Typen. Eine Änderung der Typen ist ein neues Release Ihrer Anwendung und gilt mit dessen Start für
alle Mandanten; das Framework lädt Typen nicht nach.

Das Framework migriert die Datenbank nicht und führt auch beim Start kein DDL aus. Das Schema, ein Schema für alle
Mandanten der Installation, halten Sie selbst aktuell, mit einem Verfahren Ihrer Wahl, etwa einem Schritt Ihres Builds
oder Ihrer Auslieferung. Als Hilfe leitet der mitgelieferte Persistenzadapter aus den registrierten Typen eine
Schemadatei in einem neutralen Format ab; Sie erzeugen daraus die Skripte Ihres Datenbankprodukts. Jede
mandantengebundene Tabelle der Datei trägt die Spalte `tenant_id`. Die Verwendung ist kein Zwang. Je Release bietet
sich diese Reihenfolge an:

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
Commit und Verarbeitung eines Berechnungsauftrags: Nach dem Neustart wird der Auftrag aufgenommen. Prüfen Sie die
Trennung der Mandanten mit zwei Mandanten (Abschnitt 4.4).

## 3. Verteilte Komposition: mehrere unabhängige Services

Eine verteilte Komposition bilden Sie nur, wenn Ihr Betriebsmodell mehrere Services verlangt. Sie ersetzt keine
fachliche Regel; sie verteilt dieselbe Engine auf mehrere Prozesse.

### 3.1 Was sich gegenüber der Embedded Runtime ändert

- **Datenhaltung:** Eine Installation hat genau **eine** transaktionale Datenhaltung für Objekte, Aufträge, Outbox und
  Audit. Alle Services Ihrer Installation und alle ihre Mandanten teilen sie. Nur so bleibt der Audit-Eintrag in der
  Transaktion der Mutation.
- **Messaging:** Ein Messaging-Adapter stellt die Ausgangsnachrichten zu. Der Nachrichtenschlüssel ist die
  Objektkennung; eine Reihenfolge folgt daraus nicht, und eine Nachricht kann mehrfach ankommen. Ihre Verbraucher sind
  idempotent. Die Ereignisse heißen `ObjectChanged.v2` und `RelationChanged.v2`; beide tragen das Pflichtfeld `tenantId`
  mit der Kennung ihres Mandanten. Ihr Verbraucher ordnet jede Nachricht damit dem Mandanten zu und arbeitet im
  Mandantenkontext der Nachricht; ein Ereignis ohne `tenantId` kann er keinem Mandanten zuordnen und weist es ab.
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

## 4. Mehrere Mandanten in einer Installation

Eine Installation bedient mehrere Mandanten. Ein **Mandant** ist ein Datenraum innerhalb der Installation: Seine
Objekte, Relationen, Ereignisse, Aufträge, sein Audit und seine Regelpakete gehören nur ihm. Die **Installation**
bleibt die Einheit aus Datenhaltung und Prozessen; Sie betreiben sie einmal, nicht je Mandant. Ein Mandant ist kein
externer Identitätsbereich eines Zielsystems (etwa ein Realm, eine Domäne, ein Konto oder ein Namespace): Ein Mandant
kann einen oder mehrere solcher Bereiche verwenden.

### 4.1 Was für alle Mandanten gleich ist und was sich unterscheidet

| Gleich für alle Mandanten der Installation | Je Mandant verschieden |
|---|---|
| Datenbank und Schema, Typbestand und Release | Objekte, Relationen, Ereignisse und Aufträge |
| Prozesse und Services der Komposition | Regelpakete, Konfiguration und Policies |
| Adapter und TLS-Profil | Zielsysteme der Provisionierung und führende Quellen |
| | Audit-Kette mit Absicherung und ihrem Signaturschlüssel, Schlüssel der Pseudonymisierung und Tresor |

Eindeutigkeit gilt je Mandant: Zwei Mandanten dürfen denselben Wert eines eindeutigen Felds tragen. Eine Relation
verbindet nur Objekte desselben Mandanten. Objektkennungen sind dagegen über die Installation eindeutig. Dasselbe
Klartext-Pseudonym unterscheidet sich zwischen zwei Mandanten, weil jeder Mandant einen eigenen Schlüsselsatz hat.

### 4.2 Der Mandantenkontext am Driving Adapter

Jeder Aufruf eines Ports trägt einen **Mandantenkontext**: Die Eingaben der Driving Ports und der Sicherheitskontext
nennen den Mandanten, und die Driven Ports bekommen ihn mit. Das Framework legt nur fest, dass der Kontext am Port
steht und dass er Pflicht ist. **Woher Ihr Driving Adapter ihn nimmt, entscheiden Sie**: aus einem Claim des Tokens,
aus dem Pfad, aus einem Header oder aus einer eigenen Quelle. Der OIDC-Adapter des Frameworks kann einen Claim lesen,
den Sie in der Konfiguration benennen.

Beachten Sie bei der Wahl der Quelle:

- Der Aufrufer darf den Mandanten nicht frei bestimmen, wenn er nur für einen anderen berechtigt ist. Leiten Sie ihn aus
  der Authentisierung ab oder prüfen Sie ihn gegen sie, bevor Sie den Port aufrufen.
- Ist der Kontext nicht vorhanden oder nicht eindeutig (zwei Quellen nennen verschiedene Mandanten), rufen Sie den Port
  nicht auf. Wird er doch aufgerufen, weist ihn das Framework vor jedem Zugriff ab: mit `TENANT_CONTEXT_MISSING`, wenn
  der Kontext fehlt, mit `TENANT_CONTEXT_AMBIGUOUS`, wenn er nicht eindeutig ist, und mit `TENANT_UNKNOWN` oder
  `TENANT_SUSPENDED` für einen unbekannten oder gesperrten Mandanten.
- Ein Driving Adapter, der Ereignisse empfängt (Consumer, Worker), nimmt den Mandanten aus der Nachricht bzw. dem
  Auftrag.

### 4.3 Verhalten bei Fehlern und über Mandantengrenzen

- Ein Objekt eines anderen Mandanten verhält sich für den Aufrufer wie ein nicht vorhandenes Objekt: derselbe Fehler,
  kein Hinweis auf seine Existenz.
- Es gibt keine mandantenübergreifende Abfrage, Auswertung oder Relation. Ein Objekt wechselt den Mandanten nicht.
- Einen Aufrufer mit Datenzugriff über alle Mandanten gibt es nicht. Auch die Berechtigung zur Verwaltung der Mandanten
  (Abschnitt 4.5) gibt keinen Zugriff auf die Daten eines Mandanten.
- Ein Aufruf an einen gesperrten Mandanten wird abgewiesen und ändert nichts.

### 4.4 Ihre Prüfung der Mandantentrennung

Starten Sie Ihre Komposition mit zwei Mandanten A und B und prüfen Sie: Ein Zugriff mit dem Kontext von A auf ein
Objekt von B liefert nichts, ändert nichts und verrät nichts; dasselbe Szenario liefert für jeden der beiden Mandanten
dieselben normalisierten Ergebnisse. Die Vertragsfälle des Testkits enthalten diese Fälle für jeden Port; Ihr eigener
Adapter besteht sie
([Einen eigenen Adapter schreiben](eigenen-adapter-schreiben.md#6-den-mandantenkontext-einhalten)).

### 4.5 Mandanten verwalten

Das Framework bringt die Verwaltung der Mandanten mit: anlegen, sperren, aufheben und löschen mit Frist. Anlegen,
aufheben und löschen bleiben beim Installationsverwalter, einem Principal ohne Datenzugriff und ohne Mandantenkontext.
Wer verwalten darf, entscheidet das Berechtigungsmodell der Installation bzw. Ihre Policy. Das Anlegen nimmt nur die
Kennung des Mandanten; die erste Berechtigung im neuen Mandanten und die ersten Identitäten richten Sie danach ein.
Sperren darf den Mandanten außerdem ein Principal des Mandanten selbst, dem die Policy des Mandanten die zusätzliche
Berechtigung zum Sperren des eigenen Mandanten zuteilt; aufheben kann er ihn nicht. Beachten Sie bei Ihrer Komposition:
Der Mandantenkontext des Driving Adapters muss auch diesen Aufruf im Kontext des Mandanten tragen. Die Schritte und
Fehlerbilder, auch zu den Schlüsseln beim Löschen, stehen in [Mandanten verwalten](mandanten-verwalten.md).

## 5. Weiterlesen

- [Zugriffe verwalten](zugriffe-verwalten.md): Rollenkatalog, Zugriffsanfragen mit Genehmigung, Funktionstrennung,
  befristete Zuweisungen, Rezertifizierung, Berechtigungsberichte und Active Directory als Ziel.
- [Mandanten verwalten](mandanten-verwalten.md): einen Mandanten anlegen, sperren, aufheben und löschen.
- [Autorisierung einrichten](autorisierung-einrichten.md): Principals, Berechtigungsmodell und Regelpakete.
- [Ziele und Quellen](ziele-und-quellen.md): Zielsysteme und führende Quellen.
- [Betreiber-Eingaben und Restore](betrieb-restore.md): Eingänge des Betreibers und Wiederherstellung.
- [Einen eigenen Adapter schreiben](eigenen-adapter-schreiben.md): einen Adapter für einen Port des Frameworks
  schreiben und seine Konformität mit dem Testkit nachweisen.
- [TLS-Verbindungen betreiben](betrieb-transportabsicherung.md): Verbindungen zur Datenhaltung, zum Broker und zu den
  Zielsystemen sowie der Umgang mit Secrets.

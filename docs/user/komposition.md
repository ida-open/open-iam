# Eine Anwendung aus dem Framework zusammensetzen

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/spezifikation.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Entwickler/Integrator, der eine Anwendung mit dem Framework baut. Die Komposition, also die
Verdrahtung von Kern, Ports und Adaptern zu einer lauffähigen Anwendung, bilden Sie. Das Framework liefert die
Bausteine und diese Anleitung, aber keine fertige Komposition.

## Bausteine auswählen und einbinden

**Wann:** zu Beginn und bei jedem Wechsel des Release.

**Voraussetzungen:** Java und Kotlin in einer [unterstützten Version](#nachschlagen-java--und-kotlin-versionen).

**Schritte:**

1. Wählen Sie die Bausteine. Das Framework liefert:
   - den **Kern** (Objektmodell, Regeln, Entscheidungen, Prozesse) und die **Anwendungsschicht** mit den
     IAM-/IGA-Modulen,
   - die Policy `blf-policy` mit Berechtigungsmodell und Berechtigungsabfragen
     ([Autorisierung einrichten](autorisierung-einrichten.md)),
   - Adapter: Persistenz für PostgreSQL (`blf-persistence-postgresql`), Ablage außerhalb der Datenhaltung in
     PostgreSQL (`blf-archive-postgresql`), Messaging für Apache Kafka (`blf-messaging-kafka`) und für NATS
     (`blf-messaging-nats`), Prozessausführung mit Temporal (`blf-process-temporal`), OIDC, OpenTelemetry, die führende
     Quelle aus CSV und die Connectoren der Zielsysteme,
   - Integrationen für Spring Boot (`blf-spring-boot-starter`) und Micronaut (`blf-micronaut`),
   - das Testkit `blf-testing`.
2. Binden Sie sie über die BOMs ein, `blf-bom` für den Kern und `open-iam-bom` für die IAM-Module. Die Group-ID ist
   `io.github.pt9912.openiam`; das Maven-Repository nennt die Release-Dokumentation. Beispiel für Gradle (die Version
   ist ein Platzhalter):

   ```kotlin
   dependencies {
       implementation(platform("io.github.pt9912.openiam:blf-bom:1.0.0"))
       implementation("io.github.pt9912.openiam:blf-engine")
       implementation("io.github.pt9912.openiam:blf-persistence-postgresql")
       testImplementation("io.github.pt9912.openiam:blf-testing")
   }
   ```

**Erfolg:** Alle Artefakte stammen aus demselben Release, und die Initialisierung gelingt.

**Wenn es scheitert:** Ein Modul aus einer anderen Version weist die Initialisierung ab (`PORT_NOT_CONFIGURED`).

**Grenzen:** Jedes Release enthält alle Bausteine. Optional ist allein Ihre Nutzung: Kein Adapter und keine Integration
ist Pflichtbestandteil Ihrer Anwendung, und keiner ist bevorzugt. Für ein anderes Produkt oder einen eigenen Transport
[schreiben Sie den Adapter selbst](eigenen-adapter-schreiben.md).

## Ports verdrahten

**Wann:** beim Aufbau Ihrer Komposition. Sie verbinden Driving Ports (Ihre Aufrufe) und Driven Ports (was das Framework
braucht). Die Betriebsform und die Auswahl der Adapter bestimmen Sie.

**Schritte:**

1. Binden Sie, was immer nötig ist: Persistenz mit Transaktionsadapter (`UnitOfWork`), eine Umsetzung von
   `PolicyPort` und `DeletionLogArchive`, außer die Ablage ist
   [abgeschaltet](betrieb-restore.md#ohne-ablage-betreiben).
2. Ergänzen Sie die [Ports je Modul](#nachschlagen-ports-je-modul).
3. [Richten Sie die Ablage ein](betrieb-restore.md#ablage-außerhalb-der-datenhaltung-einrichten) und, wenn Sie einen
   Messaging-Adapter binden, [den Broker](betrieb-messaging.md#dauerhaftigkeit-im-messaging-broker).
4. [Sichern Sie die Auslöser des Betreibers ab](betrieb-restore.md#auslöser-des-betreibers-absichern).
5. Bestimmen Sie an Ihren Driving Adaptern
   [den Mandanten jedes Aufrufs](#den-mandanten-eines-aufrufs-bestimmen).

**Erfolg:** [Die Initialisierung](#das-framework-initialisieren) gelingt.

**Wenn es scheitert:** `TRANSACTION_ADAPTER_NOT_CONFIGURED` (kein `UnitOfWork`; die Datenhaltung bleibt unverändert)
oder `PORT_NOT_CONFIGURED` mit dem Namen des fehlenden Ports.

Welche Identität ein Principal ist, verdrahten Sie nicht: Das führt das Framework selbst
([Principals zuordnen](autorisierung-einrichten.md#principals-identitäten-zuordnen)).

## Das Datenbankschema aktuell halten

**Wann:** vor dem ersten Betrieb und bei jedem Release, das die Typen ändert. Das Framework migriert die Datenbank
nicht und führt auch bei der Initialisierung kein DDL aus.

**Voraussetzungen:** eine Datenbankrolle, die DDL darf, und eine Betriebsrolle ohne DDL-Rechte.

**Schritte** (Vorschlag, die Verwendung ist kein Zwang):

1. Bauen Sie die Typmodule in der neuen Version.
2. Leiten Sie im Build die Schemadatei ab. Der Persistenzadapter erzeugt sie aus den registrierten Typen in einem
   neutralen Format; jede mandantengebundene Tabelle trägt `tenant_id`. Erzeugen Sie daraus die Skripte Ihres
   Datenbankprodukts.
3. Wenden Sie die Skripte mit der DDL-Rolle an.
4. Starten und initialisieren Sie die neue Version mit der Betriebsrolle.

Die [Ablage](betrieb-restore.md#ablage-außerhalb-der-datenhaltung-einrichten) hat ein eigenes Schema in einer eigenen
Datenbank, das Sie ebenfalls selbst anlegen.

**Erfolg und Grenzen:** Das Framework prüft **nicht**, ob das Schema zu den Typen passt; prüfen Sie das selbst. Es
bietet einen Vergleich zweier Snapshots an; was Sie mit dem Ergebnis tun, etwa migrieren oder ablehnen, entscheiden
Sie. Es gibt ein Schema für alle Mandanten und einen Typbestand je Installation. Eine Änderung der Typen ist ein neues
Release Ihrer Anwendung und gilt ab der Initialisierung mit ihm für alle Mandanten; das Framework lädt Typen nicht nach.

## Das Framework initialisieren

**Wann und wer:** Ihre Komposition, **je Prozess genau einmal und ausdrücklich**. Das Framework startet nicht selbst;
weder Konstruktion noch Verdrahtung initialisieren. Mit einer
[Integration](#mit-spring-boot-oder-micronaut-verdrahten) übernimmt diese den Aufruf.

**Voraussetzungen:** Ports und Konfiguration sind verdrahtet, die Schemata angelegt.

**Schritte:**

1. Rufen Sie `initialize` des Ports `FrameworkLifecycle` auf; nach einem Restore
   [mit der Restore-Angabe](betrieb-restore.md#datenhaltung-wiederherstellen).
2. Übergeben Sie danach die
   [Liste der Freigabeschlüssel](autorisierung-einrichten.md#die-liste-der-freigabeschlüssel-übergeben) und die
   [Betreiberbindungen](ziele-und-quellen.md#betreiberbindungen-übergeben).
3. Bedienen Sie Anfragen.

**Erfolg:** Der Zustand ist `READY`. Der Bericht nennt unter anderem den Zustand der Ablage, ausstehende Einträge, die
Dauerhaftigkeit im Broker und nicht erreichbare Ports (`unreachable`). `initialize` kehrt nach dem Start der Worker
zurück, nicht erst nach dem Abschluss der offenen Arbeit.

**Wenn es scheitert:** Die Prüfungen laufen in fester Reihenfolge; der erste Fehler beendet sie und nennt Code und
Gegenstand. Der Zustand ist wieder `CREATED`, nichts wird bedient, kein Worker läuft. Suchen Sie den Code in den
[Fehlerkennungen der Initialisierung](#nachschlagen-fehlerkennungen-der-initialisierung).

**Nicht initialisieren lässt nichts zu:** Solange der Zustand nicht `READY` ist, weist jede Operation jedes Driving
Ports mit `NOT_INITIALIZED` ab, auch Auswertung, Validierung und die Übergaben des Betreibers; es ändert sich nichts.

**Daran scheitert die Initialisierung nicht:**

- Broker oder Workflow-Engine sind nicht erreichbar: Der Bericht nennt es, Verbindung und Prüfung werden wiederholt,
  die Outbox puffert, Prozessinstanzen warten. Bis die Prüfung des Brokers gelingt, wird nichts versandt oder
  empfangen.
- Zielsysteme, führende Quellen, Aussteller und Telemetrie prüft sie nicht; ihr Ausfall ist ein Fehler des jeweiligen
  Auftrags oder Aufrufs.
- Das Datenbankschema prüft sie nicht gegen die Typen.

**Wiederholen:** Nach einem Fehler darf dieselbe Komposition `initialize` erneut aufrufen; alle Schritte laufen erneut.
Das Framework wiederholt nicht selbst und beendet den Prozess nicht. Nach `READY` liefert derselbe Aufruf den ersten
Bericht ohne Wirkung. Mehrere Instanzen dürfen gleichzeitig initialisieren.

**Folge:** Jede Initialisierung wendet die Ablage an, weil sie einen Restore nicht selbst erkennt, und nimmt offene
Aufträge wieder auf. Während eines Ausfalls der Ablage bedient eine neu gestartete Instanz deshalb nichts.

## Das Framework abschalten

**Wann:** beim Anhalten der Anwendung.

1. Rufen Sie `shutdown(timeout)` auf. Ohne Angabe gilt `FRAMEWORK_SHUTDOWN_TIMEOUT` (30 Sekunden).
2. Neue Aufrufe und neue Arbeit werden nicht mehr angenommen; laufende Aufrufe und Transaktionen enden bis zur Frist.

**Erfolg:** Der Zustand ist `CLOSED`. Der Bericht zählt, was offen blieb (`unfinished`); es wird später wieder
aufgenommen. Ein weiterer Aufruf hat keine Wirkung.

**Grenzen:** Erneut initialisieren Sie nur mit einer neuen Komposition. `shutdown` während der Initialisierung bricht
sie nach dem laufenden Schritt ab.

## Mit Spring Boot oder Micronaut verdrahten

**Wann:** wenn Ihre Anwendung eines dieser Frameworks nutzt; beide Integrationen sind optional.

**Voraussetzungen:** je Integration eine unterstützte Hauptversion des Anwendungsframeworks; für `blf-micronaut`
Java 25 oder neuer.

**Schritte:**

1. Binden Sie `blf-spring-boot-starter` oder `blf-micronaut` ein.
2. Stellen Sie die Implementierungen der Ports als Beans bereit. Die Integration bindet **keinen Adapter von sich
   aus**.
3. Setzen Sie die Konfigurationsschlüssel des Frameworks unverändert in der Konfiguration Ihres Anwendungsframeworks,
   für einen Restore `restore.id`, `restore.restoredAt`, `restore.lastKnownSequences` und
   `restore.installationSequence`.
4. Starten Sie den Container. Die Integration ruft `initialize` **selbst** genau einmal auf, bevor der Container die
   Anwendung als bereit meldet; abschalten lässt sich das nicht. Beim Anhalten ruft sie `shutdown`.

**Erfolg:** Der Container meldet die Anwendung als bereit.

**Wenn es scheitert:** Der Start bricht mit Code und Gegenstand der Ursache ab
([Fehlerkennungen](#nachschlagen-fehlerkennungen-der-initialisierung)). Ein nicht erreichbarer
Broker oder eine nicht erreichbare Workflow-Engine ist kein Fehler.

**Grenzen:** Spring Boot verdrahtet per Auto-Konfiguration, Micronaut zur Übersetzungszeit ohne Reflexion und ohne
Durchsuchen des Classpath zur Laufzeit. An welchem Startereignis `blf-micronaut` hängt und wie es zum Start des
HTTP-Servers liegt, ist noch nicht geprüft.

## Alles in einem JVM-Prozess betreiben

**Wann:** wenn Sie keinen verteilten Betrieb brauchen. Es braucht keinen IAM-Server, kein HTTP, kein Kubernetes, keinen
Message Broker und keinen Workflow-Server. Diese Form ist produktiv nutzbar und kein reiner Testmodus.

1. Binden Sie keinen Messaging-Adapter und keinen Prozess-Adapter.
2. Verdrahten Sie alle Ports lokal und initialisieren Sie.

**Erfolg und Folgen:** Persistente Mutationen laufen in **einer** lokalen Transaktion: Objekt- und Relationsänderung,
Audit, Ausgangsnachricht (Outbox) und die Anlage der Neuberechnungsaufträge. Lokale Worker verarbeiten die Aufträge aus
einer persistenten Warteschlange; nach einem Neustart setzen sie fort, ohne doppelte fachliche Wirkung.

## Auf mehrere Services verteilen

**Wann:** nur wenn Ihr Betriebsmodell mehrere Services verlangt. Die Verteilung ersetzt keine fachliche Regel; sie
verteilt dieselbe Engine auf mehrere Prozesse. Dieselben Typmodule und Regelpakete laufen ohne fachliche Anpassung;
unterschiedlich sind nur Zustellung und Latenz der Ereignisse.

**Voraussetzungen:** genau **eine** transaktionale Datenhaltung für Objekte, Aufträge, Outbox und Audit, die alle
Services und Mandanten teilen (nur so bleibt der Audit-Eintrag in der Transaktion der Mutation); ein Messaging-Broker.

**Schritte:**

1. Binden Sie einen Messaging-Adapter (`blf-messaging-kafka`, `blf-messaging-nats` oder Ihren eigenen). Ein Prozess
   bindet höchstens einen, und alle Prozesse verwenden denselben Broker.
2. Setzen Sie `INSTALLATION_ID` und
   [richten Sie den Broker ein](betrieb-messaging.md#dauerhaftigkeit-im-messaging-broker). Jeder Service authentisiert
   sich mit einer eigenen Identität (mTLS oder gleichwertig), deren Rechte allein seine Ziele und Abonnements umfassen.
3. Machen Sie Ihre Verbraucher idempotent. Der Nachrichtenschlüssel ist die Objektkennung; eine Reihenfolge folgt daraus
   nicht, und eine Nachricht kann mehrfach ankommen. `ObjectChanged.v2` und `RelationChanged.v2` tragen das Pflichtfeld
   `tenantId`: Ihr Verbraucher arbeitet im Mandantenkontext der Nachricht und weist ein Ereignis ohne `tenantId` ab.
4. Binden Sie den Calculation-Verbraucher des Frameworks ein. Mit einem Messaging-Adapter entstehen
   Neuberechnungsaufträge nicht im Commit der Änderung: Er legt sie aus den Ereignissen an und dedupliziert sie.
5. Deklarieren Sie eigene Ereignistypen vor der Initialisierung (Form `<Name>.v<Zahl>`), wenn Ihre Prozesse welche
   erzeugen oder erwarten; in allen Prozessen, die Instanzen ausführen oder Regelpakete aktivieren, dieselben. Das
   Framework vergleicht sie nicht.
6. Soll eine externe Workflow-Engine Prozessinstanzen ausführen, binden Sie deren Adapter; Status, Idempotenz und
   Fortsetzung bleiben beim Framework. Ohne Prozess-Adapter führen Sie Prozesse wie in einem JVM-Prozess aus.
7. Je Release: erst [das Schema aktualisieren](#das-datenbankschema-aktuell-halten), dann alle Services starten. Alle
   laufen mit denselben Typmodulen desselben Release; das Framework vergleicht sie nicht über Prozesse hinweg.
8. Stellen Sie Abweichungen (abgeschaltete Ablage, Abweichung beim Broker, TLS) auf allen Instanzen gleich ein.

**Erfolg:** Jeder Prozess initialisiert seine Komposition selbst mit Zustand `READY`.

**Grenzen:** Ein Prozess wartet nicht darauf, was ein anderer mit weiteren Modulen anwendet. Wie Sie die Services
bereitstellen (Container, Orchestrierung), entscheidet Ihre Plattform; das Framework schreibt sie nicht vor.

## Den Mandanten eines Aufrufs bestimmen

**Wann:** für jeden Driving Adapter. Jeder Aufruf eines Ports trägt einen **Mandantenkontext**; er steht in den
Eingaben und im Sicherheitskontext, und die Driven Ports bekommen ihn mit. Er ist Pflicht.

**Schritte:**

1. Wählen Sie die Quelle: ein Claim des Tokens (der OIDC-Adapter liest einen Claim, den die Konfiguration benennt), der
   Pfad, ein Header oder eine eigene Quelle. Ein Consumer oder Worker nimmt den Mandanten aus Nachricht oder Auftrag.
2. Der Aufrufer darf den Mandanten nicht frei bestimmen, wenn er nur für einen anderen berechtigt ist: Leiten Sie ihn
   aus der Authentisierung ab oder prüfen Sie ihn dagegen, bevor Sie den Port aufrufen.
3. Rufen Sie den Port nicht auf, wenn der Kontext fehlt oder zwei Quellen verschiedene Mandanten nennen.
4. Tragen Sie den Kontext auch beim Sperren des eigenen Mandanten mit ([Mandanten
   verwalten](mandanten-verwalten.md#den-eigenen-mandanten-sperren)).

**Wenn es scheitert:** Das Framework weist vor jedem Zugriff ab: `TENANT_CONTEXT_MISSING`, `TENANT_CONTEXT_AMBIGUOUS`,
`TENANT_UNKNOWN` oder `TENANT_SUSPENDED`. Ein gesperrter Mandant weist jeden Aufruf ab und ändert nichts.

## Die Komposition prüfen

**Wann:** bevor Sie produktiv gehen und nach jeder Änderung der Komposition. Verteilte Infrastruktur brauchen Sie für
die Grundprüfung nicht.

1. Initialisieren Sie auf einem Schema, das Sie für dieses Release aktualisiert haben.
2. Führen Sie die fachlichen Konformitätsfälle des Frameworks aus. Dasselbe Szenario muss in jeder Ihrer Kompositionen
   dieselben normalisierten Ergebnisse liefern.
3. Beenden Sie die Anwendung zwischen Commit und Verarbeitung eines Berechnungsauftrags. **Erfolg:** Nach der nächsten
   Initialisierung wird der Auftrag aufgenommen.
4. Legen Sie zwei Mandanten A und B an und greifen Sie mit dem Kontext von A auf ein Objekt von B zu. **Erfolg:** Es
   wird nichts geliefert, geändert oder verraten, und dasselbe Szenario liefert für beide Mandanten dieselben
   Ergebnisse. Die Vertragsfälle des Testkits enthalten diese Fälle für jeden Port; Ihr eigener Adapter
   [besteht sie](eigenen-adapter-schreiben.md#den-mandanten-im-adapter-getrennt-halten).

## Nachschlagen: Java- und Kotlin-Versionen

| Baustein | Java |
|---|---|
| alle Bausteine außer `blf-micronaut` | die zwei jüngsten JDK-LTS-Versionen; übersetzt für die ältere |
| `blf-micronaut` | **Java 25 oder neuer**, weil Micronaut 5 es verlangt |

Bei Kotlin sind die aktuelle und die vorherige Minor-Version unterstützt. Die übrigen Versionsnummern nennt die
Release-Dokumentation. Wer `blf-micronaut` nicht einbindet, braucht dessen höhere Version nicht.

## Nachschlagen: Ports je Modul

| Wenn Sie nutzen | binden Sie an |
|---|---|
| `blf-policy` | `CursorKeyProvider`, für den Security Officer `SystemRoleProvider` |
| die Identitätsverwaltung | `LookupKeyProvider`, `DurableMarkArchive` (außer bei abgeschalteter Ablage) |
| führende Quellen | `IdentitySource`, etwa `open-iam-source-csv` |
| eine Konfiguration mit Verweisen auf Secrets | `SecretProvider` |

## Nachschlagen: Fehlerkennungen der Initialisierung

In der Reihenfolge der Prüfungen, danach die Aufruffehler.

| Fehlerkennung | Ursache | Abhilfe |
|---|---|---|
| `TRANSACTION_ADAPTER_NOT_CONFIGURED` | Kein Transaktionsadapter | `UnitOfWork` anbinden |
| `PORT_NOT_CONFIGURED` | Ein verlangter Port oder Vertrag fehlt; Module aus verschiedenen Releases | Port anbinden; Versionen angleichen |
| `…_CONFIGURATION_INVALID` | Ein ungültiger oder widersprüchlicher Konfigurationswert | Den genannten Parameter korrigieren |
| `TYPE_REGISTRATION_INVALID` | Eine ungültige Typdeklaration | Typmodul korrigieren, neu bauen |
| `INSTALLATION_CONFIGURATION_INVALID` | `INSTALLATION_ID` ungültig, fehlend oder abweichend | Die Kennung der Installation setzen bzw. wiederherstellen |
| `PORT_UNAVAILABLE`, `ARCHIVE_UNAVAILABLE` | Datenhaltung bzw. Ablage nicht erreichbar oder die Ablage nicht lesbar | Verbindung herstellen |
| `TRANSPORT_NOT_SECURED` | Eine Verbindung lässt sich nicht absichern | [TLS-Fehler beheben](betrieb-transportabsicherung.md#eine-gescheiterte-verbindung-beheben) |
| `MESSAGING_CONFIGURATION_INVALID` | Ein erreichbarer Broker verletzt eine Anforderung (nennt Ziel und Einstellung) | [Broker korrigieren](betrieb-messaging.md#eine-gescheiterte-prüfung-des-brokers-beheben) |
| `NOT_INITIALIZED` | Ein Aufruf eines Driving Ports, bevor der Zustand `READY` ist | Erst initialisieren |
| `INITIALIZATION_STATE_INVALID` | Aufruf während der Initialisierung, nach dem Abschalten oder nach `READY` mit anderer Anfrage; ungültige `restoreId` | Nur einmal je Komposition mit gleicher Anfrage rufen |

## Hintergrund

**Mandanten.** Eine Installation bedient mehrere Mandanten in einer gemeinsamen Datenhaltung. Ein Mandant ist ein
Datenraum: Seine Objekte, Relationen, Ereignisse, Aufträge, sein Audit und seine Regelpakete gehören nur ihm. Die
Installation ist die Einheit aus Datenhaltung und Prozessen. Ein Mandant ist kein externer Identitätsbereich eines
Zielsystems (Realm, Domäne, Konto, Namespace); er kann mehrere solche Bereiche verwenden. Das Anlegen, Sperren und
Löschen steht in [Mandanten verwalten](mandanten-verwalten.md).

| Gleich für alle Mandanten | Je Mandant verschieden |
|---|---|
| Datenbank und Schema, Typbestand und Release | Objekte, Relationen, Ereignisse und Aufträge |
| Prozesse und Services der Komposition | Regelpakete, Konfiguration und Policies |
| Adapter und TLS-Profil | Zielsysteme der Provisionierung und führende Quellen |
| | Audit-Kette mit Absicherung und Signaturschlüssel, Schlüssel der Pseudonymisierung und Tresor |

**Über Mandantengrenzen.** Eindeutigkeit gilt je Mandant: Zwei Mandanten dürfen denselben Wert eines eindeutigen Felds
tragen. Eine Relation verbindet nur Objekte desselben Mandanten. Objektkennungen sind über die Installation eindeutig.
Dasselbe Klartext-Pseudonym unterscheidet sich zwischen Mandanten. Ein Objekt eines anderen Mandanten verhält sich wie
ein nicht vorhandenes: derselbe Fehler, kein Hinweis. Es gibt keine mandantenübergreifende Abfrage, Auswertung oder
Relation, kein Verschieben zwischen Mandanten und keinen Aufrufer mit Datenzugriff über alle; auch die Verwaltung der
Mandanten gibt keinen Zugriff auf ihre Daten.

**Aufbau.** Kern und Anwendungsschicht bilden das Hexagon; sie sprechen nach außen nur über Ports. Beide
Betriebsformen verwenden dieselbe fachliche Engine. Das Framework gibt Bootstrap, Konfiguration, Lifecycle und
Dependency Injection nicht vor.

# Messaging-Broker betreiben

**Art dieses Dokuments:** Betriebsanleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/specification.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Plattformbetreiber, der den Broker einrichtet und verantwortet, und für den Entwickler/Integrator,
der einen Messaging-Adapter einbindet.

**Wann Sie das brauchen:** nur wenn Ihre Komposition einen Messaging-Adapter bindet: `blf-messaging-kafka` (Apache
Kafka), `blf-messaging-nats` (NATS mit JetStream), keiner bevorzugt, oder einen
[eigenen](eigenen-adapter-schreiben.md#nachschlagen-besonderheiten-je-port). In einer Installation ohne Broker
arbeitet das Framework ohne Adapter mit einer persistenten lokalen Warteschlange und stellt im Prozess zu. Nutzt die
Installation einen Broker, stellt kein Prozess ohne Adapter zu
([Alles in einem JVM-Prozess betreiben](komposition.md#alles-in-einem-jvm-prozess-betreiben)).

## Dauerhaftigkeit im Messaging-Broker

Ein Ereignis gilt erst als versandt, wenn der Broker die Speicherung bestätigt hat. Versandt wird nur über einen
Broker, der für jedes Ziel diese Bedingungen erfüllt; sie sind fest und nicht konfigurierbar:

- jedes Ereignis in mindestens **drei Kopien auf verschiedenen Knoten** (Sie brauchen also mindestens drei Knoten),
- die Speicherung wird erst bestätigt, wenn mindestens zwei Kopien das Ereignis haben,
- keine Kopie wird führend, der ein bestätigtes Ereignis fehlt.

**Voraussetzungen für beide Broker:** Ziele (Topics bzw. Streams) legen **Sie** an und ändern sie; der Adapter legt nur
die Abonnements an. Alle Mandanten teilen die Ziele. Die Konfiguration des Adapters ordnet jedem
[Ereignistyp](#nachschlagen-ereignistypen) ein Ziel zu, auch Ihren
[deklarierten](komposition.md#auf-mehrere-services-verteilen); fehlt eines, ist das
`MESSAGING_CONFIGURATION_INVALID`. Planen Sie Topics bzw. Streams anhand dieser Liste.

### Topics in Apache Kafka anlegen

1. Betreiben Sie mindestens drei Broker.
2. Legen Sie je Ziel ein Topic mit den [Werten je Topic](#nachschlagen-einstellungen-je-kafka-topic) an. Setzen Sie sie
   ausdrücklich und verlassen Sie sich nicht auf die Vorgaben des Brokers.
3. Führen Sie das Topic der Offsets der Consumer-Gruppen in mindestens drei Kopien
   (`offsets.topic.replication.factor`). **Das prüft der Adapter nicht.**
4. Bestimmen Sie die Haltezeit der Offsets. Laufen sie ab, liest die Gruppe erneut ab dem Anfang.
5. Sorgen Sie dafür, dass niemand eine unsaubere Führungswahl von Hand erzwingt: Sie kann bestätigte Ereignisse
   verwerfen, und das System erkennt es nicht.

Der Adapter sendet fest mit `acks=all` und eingeschalteter Idempotenz.

### Streams in NATS anlegen

1. Betreiben Sie JetStream auf mindestens drei Servern; Core NATS reicht nicht.
2. Nennen Sie in der Konfiguration des Adapters je Ziel Stream, Subject und einen
   [Kurznamen](#die-namen-der-abonnements-bestimmen).
3. Legen Sie jeden Stream mit den [Eigenschaften](#nachschlagen-eigenschaften-je-nats-stream) an.
4. Bemessen Sie Höchstalter und Größe so, dass der Stream nicht vollläuft; ein voller Stream weist den Versand ab.

Dass der Server bei drei Kopien erst nach zwei Kopien bestätigt und keinen Knoten ohne bestätigtes Ereignis führen
lässt, setzt das Framework als Eigenschaft des Servers voraus; eine Einstellung dafür gibt es nicht.

### Die Namen der Abonnements bestimmen

**Wann:** vor der Initialisierung. Sie brauchen die Namen, um die Rechte zu vergeben.

1. Setzen Sie `INSTALLATION_ID` (1 bis 64 Zeichen aus `[A-Za-z0-9_-]`), je Installation verschieden. Mit einem
   Messaging-Adapter ist sie Pflicht.
2. Bilden Sie je [Rolle](#nachschlagen-verbraucherrollen) den Namen `blf_<INSTALLATION_ID>_<Rolle>`, zum Beispiel
   `blf_prod_recalculation`. Groß- und Kleinschreibung der Kennung bleiben erhalten.
3. **NATS:** Vergeben Sie in der Konfiguration des Adapters je Ziel einen Kurznamen (1 bis 32 Zeichen aus
   `[A-Za-z0-9-]`, ohne `_` und Punkt, darin eindeutig), in allen Prozessen der Installation denselben. Je Rolle und
   Ziel entsteht der Consumer `blf_<INSTALLATION_ID>_<Rolle>_<Kurzname>`, zum Beispiel
   `blf_prod_recalculation_objects`.

**Wenn es scheitert:** Eine fehlende oder ungültige `INSTALLATION_ID` ist `INSTALLATION_CONFIGURATION_INVALID`, ein
fehlender, ungültiger oder doppelter Kurzname `MESSAGING_CONFIGURATION_INVALID`.

**Grenzen:**

- Ob alle Prozesse denselben Kurznamen nennen, prüft das System nicht. Bei verschiedenen erhält dieselbe Rolle eine
  Nachricht mehrfach.
- Zwei Installationen mit derselben Kennung teilen an einem gemeinsamen Broker die Abonnements; das erkennt das System
  nicht.
- **Ändern Sie die Kennung oder einen Kurznamen nicht ohne Grund:** Es entstehen neue Abonnements, die ab der ältesten
  bewahrten Nachricht lesen. Die alten bleiben beim Broker, bis Sie sie entfernen. Ein Prozess, der erst nach einem
  Ereignis wirksam wurde, startet dafür nicht.

### Rechte am Broker vergeben

Jeder Dienst hat eine eigene Identität mit Rechten nur an seinen Zielen und
[Abonnements](#die-namen-der-abonnements-bestimmen). Zugangsdaten bezieht das Framework über den `SecretProvider`; die
TLS-Einstellungen stehen unter dem Verbindungsnamen `broker` ([TLS-Verbindungen](betrieb-transportabsicherung.md)).

1. Legen Sie je Dienst eine Identität an.
2. Geben Sie ihr die [Rechte je Broker](#nachschlagen-rechte-am-broker).
3. [Prüfen Sie](#prüfen-dass-der-broker-die-anforderungen-erfüllt) Versand und Empfang.

### Den Schreibzeitpunkt festlegen und prüfen

Wann der Broker auf den Datenträger schreibt, bestimmen Sie; der Adapter prüft es nicht.

- **Kafka:** Ohne eigene Angabe gilt die Vorgabe des Brokers.
- **NATS:**
  1. Setzen Sie `sync_interval`. In der Vorgabe bestätigt der Server, ohne zuvor geschrieben zu haben.
  2. Lesen Sie den Wert mit einem Benutzer des Systemkontos (`$SYS.REQ.SERVER.PING.VARZ`) oder am Überwachungsport;
     Konten der Anwendung können ihn nicht lesen.
  3. **Haben Sie `always` gesetzt, prüfen Sie `sync_always`, nicht den angezeigten `sync_interval`:** Der Server zeigt
     diesen auch dann unverändert an, wenn `always` gilt.

  Auch mit `always` sagt das System nicht zu, dass bestätigte Ereignisse einen Stromausfall überstehen.
  In der Vorgabe geht ein bestätigtes Ereignis verloren, wenn ein Knoten durch einen Stromausfall verliert, was er
  noch nicht geschrieben hat, und zugleich der andere Halter des Ereignisses ausfällt (in der Nachbildung beide im
  selben Schritt; ein Ausfall mit Abstand ist nicht gefahren). Ein einzelner Stromausfall verlor in der Nachbildung
  keines.

### Prüfen, dass der Broker die Anforderungen erfüllt

1. [Initialisieren](komposition.md#das-framework-initialisieren) Sie. Der Adapter prüft, dass jedes Ziel besteht und
   seine lesbare Konfiguration genügt; er ändert keine Ziele.
2. **Erfolg:** Der Bericht nennt `brokerDurability = REQUIRED`, und `unreachable` nennt den Broker nicht.

Nach gelungener Prüfung prüft der Prozess erst bei seiner nächsten Initialisierung erneut, auch nicht nach einem
Verbindungsabbruch. Initialisieren Sie neu, wenn Sie Einstellungen ändern.

### Eine gescheiterte Prüfung des Brokers beheben

Suchen Sie Ihre Meldung in [Fehlerbilder der Prüfung](#nachschlagen-fehlerbilder-der-prüfung-des-brokers), korrigieren
Sie die genannte Einstellung oder das Recht und initialisieren Sie neu.

### Mit weniger als drei Knoten arbeiten (Abweichung)

**Wann:** etwa in einem Entwicklungsaufbau mit einem Knoten. Nur ausdrücklich, mit Begründung und für die **ganze
Installation**.

1. Setzen Sie:

   ```text
   # Beispiel (Wert der Begründung als Platzhalter)
   messaging.durabilityDeviation              = true
   messaging.durabilityDeviationJustification = change:CHG-0000-0000
   ```

   Im Code dasselbe mit `MessagingDurabilityPolicy` (`deviation`, `justification`). Die Begründung ist ein Verweis auf
   Ihre Entscheidung, 1 bis 128 Zeichen aus `[A-Za-z0-9._:/-]`, kein Freitext.
2. Initialisieren Sie.

**Erfolg:** Der Bericht nennt `brokerDurability = DEVIATION` mit Begründung; jede Initialisierung meldet außerdem einen
Logeintrag `WARN` und das Ereignis `MESSAGING_DURABILITY_DEVIATION` im Audit der Installation, auch wenn der Broker die
Bedingungen erfüllt.

**Wenn es scheitert:** Abweichung ohne gültige Begründung, Begründung ohne Abweichung oder verschiedene Angaben in
Konfiguration und Code sind `MESSAGING_CONFIGURATION_INVALID`.

**Folgen:** Der Adapter bewertet nur die drei Bedingungen nicht. Alles andere bleibt: bestätigter Versand, die übrigen
Einstellungen des Ziels (bei NATS auch `storage` = `file`) und die Leserechte für die Prüfung. Ohne Messaging-Adapter
wirkt die Angabe nicht. **Mit der Abweichung können bestätigte Ereignisse schon mit dem Ausfall eines Knotens verloren
gehen.** Stellen Sie alle Instanzen gleich ein.

### Den Ausfall eines Knotens beurteilen

Wie weit zugestellt ist, hält der Broker fest. Bei **Kafka** steht das im Topic der Offsets, das Sie selbst in drei
Kopien führen; bei **NATS** legt der Adapter die Consumer mit nicht weniger Kopien als der Stream an. Fällt der einzige
Knoten aus, der den Stand führt, steht die Zustellung, bis er zurück ist oder Sie den Stand wiederherstellen; dabei
läuft die Aufbewahrungsfrist.

**Was das System nicht sichert:**

- Fallen die Knoten mit den Kopien gleichzeitig aus, bevor sie geschrieben haben, oder gehen die Datenträger verloren,
  sind bestätigte Ereignisse verloren, und die Reaktion Ihrer Verbraucher und der Prozesse auf sie unterbleibt. Die
  Neuberechnung holt das Framework nach Ablauf der Aufbewahrungsfrist nach.
- Das System prüft die Einstellungen, **nicht das Verhalten** des Brokers. Hält er die Bedingungen nicht ein oder
  bestätigt er vor dem Schreiben, kann auch der Ausfall einzelner Knoten Ereignisse kosten.

**Vor dem produktiven Betrieb:** Prüfen Sie an einem Testaufbau mit Ihrer Konfiguration, bei Kafka wie bei NATS, dass
die Zustellung nach dem dauerhaften Verlust eines Knotens samt Datenträger weiterläuft.

### Nachschlagen: Einstellungen je Kafka-Topic

| Einstellung je Topic | Wert |
|---|---|
| `replication.factor` | mindestens 3 |
| `min.insync.replicas` (wirksam) | mindestens 2 |
| `unclean.leader.election.enable` (wirksam) | `false` |
| `cleanup.policy` | `delete`, ohne Verdichtung |
| `retention.ms` | mindestens die [Aufbewahrungsfrist](#rückstände-und-aufbewahrung-versandter-ereignisse-überwachen) oder unbegrenzt |
| `retention.bytes` | `-1` |

### Nachschlagen: Eigenschaften je NATS-Stream

| Eigenschaft des Streams | Wert |
|---|---|
| `num_replicas` | mindestens 3 |
| `storage` | `file` |
| Aufbewahrung | `limits`, nicht `interest` und nicht `workqueue` |
| Verwerfen bei erreichtem Limit | `new` (die Voreinstellung `old` löscht die ältesten Nachrichten) |
| Höchstzahl je Subject | keine |
| Höchstalter | unbegrenzt oder mindestens die Aufbewahrungsfrist |
| Subjects | umfassen das Subject des Ziels |

### Nachschlagen: Verbraucherrollen

| Rolle | Wofür | Wann es sie gibt |
|---|---|---|
| `recalculation` | Neuberechnungsaufträge aus Änderungen anlegen | im JVM-Prozess, der diesen Verbraucher bindet |
| `process` | Prozesse auslösen und auf Ereignisse warten; sie erhält alle Ereignistypen | im JVM-Prozess, der die Prozessausführung bindet |
| `consumer` | die ausdrücklich [erklärten Verbraucher](komposition.md#verbraucher-neben-dem-broker-ausdrücklich-erklären) der Anwendung; sie erhält die Typen dieser Verbraucher | im JVM-Prozess, der Verbraucher bei der Initialisierung erklärt |

### Nachschlagen: Rechte am Broker

**Kafka** (mTLS oder SASL über TLS, ACLs je Identität; kein Recht auf dem Cluster):

1. Versand und Prüfung je Topic: `Write`, `Describe`, `DescribeConfigs`.
2. Empfang zusätzlich: `Read` auf jedem Topic und auf der Gruppe mit dem Abonnementnamen (`Describe` ist in `Read`
   enthalten). Mit Kafka 4.3.1 genügt das zum Anlegen der Gruppe, zum Empfang und zum Festschreiben der Offsets;
   **prüfen Sie es an Ihrer Version.**

**NATS** (TLS mit mTLS, Kennwort oder Token; Rechte auf Subjects):

1. Versand und Prüfung je Ziel: Veröffentlichen auf dem Subject und auf `$JS.API.STREAM.INFO.<Stream>`.
2. Abonnieren eines **eigenen** Antwortpräfixes je Dienstidentität, damit keine die Antworten einer anderen mitliest.
3. Empfang je Consumer (je Rolle und Ziel entsteht einer): Veröffentlichen auf
   `$JS.API.CONSUMER.CREATE.<Stream>.<Consumer>.<Subject>`, `$JS.API.CONSUMER.INFO.<Stream>.<Consumer>`,
   `$JS.API.CONSUMER.MSG.NEXT.<Stream>.<Consumer>` und `$JS.ACK.<Stream>.<Consumer>.>`.

**Prüfen Sie gegen Ihren Server,** dass das eigene Antwortpräfix und diese Rechte genügen, um den Consumer anzulegen,
abzuholen und zu bestätigen, und dass keine andere Dienstidentität die Antworten mitliest.

### Nachschlagen: Fehlerbilder der Prüfung des Brokers

| Was Sie sehen | Bedeutung | Abhilfe |
|---|---|---|
| `MESSAGING_CONFIGURATION_INVALID` mit Ziel und Einstellung | Eine Einstellung ist verletzt, fehlt oder ist nicht lesbar, auch mangels Recht; nicht prüfbar zählt wie verletzt | Ziel oder Rechte korrigieren, neu initialisieren |
| Die Initialisierung gelingt, `unreachable` nennt den Broker | Bis die nachgeholte Prüfung gelingt, wird weder versandt noch empfangen; Ereignisse bleiben anstehend | Broker erreichbar machen |
| Logeintrag `WARN` mit Ziel und Einstellung, Anwendung bereit | Die nachgeholte Prüfung scheitert und wird wiederholt | Die genannte Einstellung korrigieren |
| `MESSAGING_CONFIGURATION_INVALID` | Zwei Messaging-Adapter sind gebunden | Nur einen binden |

### Nachrichteneingang im Kern

Eine Brokerkomposition erstellt `BrokerIntakeBinding` in der Konfigurationsphase mit der
Installationskennung, den Modul- und Anwendungsdeklarationen für Prozessereignisse, der
Initialisierungsanfrage und den gebundenen Handlern. Sie übergibt die Bindung an
`BrokerMessageIntake`. Die Komposition meldet diese Instanz beim Adapter als
`MessageIntakePort` und beim Lebenszyklus als `InitializationParticipant` an.
Für den aktuellen Zustand verwenden der Lebenszyklus und der Intake dieselbe
`LifecycleWorkAdmission`. Der Lebenszyklus schreibt dort seine Übergänge und liefert aus
ihr `FrameworkLifecycle.state()`.

In der Brokerphase ruft die Komposition `verifyBroker(publisher, durability)` mit dem gebundenen
Adapter und der konfigurierten Dauerhaftigkeit auf. Der Aufruf reicht die Abonnementnamen
und Typmengen an `MessagePublisher.verify`. Die Rolle `process` erhält die Grundtypen der
Objekt- und Relationsereignisse sowie die Typen der gebundenen Modul- und Anwendungsdeklarationen
einschließlich der Typen für wartende Instanzen. Für `process` und `recalculation` entsteht nur
bei gebundenem Fachhandler ein Abonnement. Nach dem ersten `VERIFIED` liefert eine weitere
Prüfansteuerung den festgehaltenen Erfolg.

Der Adapter startet den Empfang nach `VERIFIED`. Der Kernport nimmt ihn mit `VERIFIED`,
`READY` und dem lokalen Startsignal des Lebenszyklus an. Der Übergang nach
`SHUTTING_DOWN` sperrt weitere Annahmen im selben Zustandswechsel. Bereits angenommene
Zustellungen laufen innerhalb der Frist des Lebenszyklus weiter. Die dabei noch offenen
Zustellungen sind über `pendingDeliveries()` beobachtbar. Der Lebenszyklus setzt am Fristende
`CLOSED` in derselben Zustandszelle. Ein dann noch offener Zustellversuch liefert `RETRY`.
Ein später bestätigter Datenbank-Commit bleibt bestehen. Bei der Wiederholung schützt die
Idempotenz des Empfängers vor einer doppelten Wirkung.

Der Port liest Urheber und Zeit aus der Outbox im Mandanten des empfangenen Headers. Er prüft die
Aufbewahrungsfrist und anschließend den Digest über Typ, die beiden Identifikationsheader und den
unveränderten Body. Beim Kernhandler gehören Prüfung und Wirkung in dieselbe Transaktion. Erklärte
Verbraucher erhalten die geprüfte Hülle nach diesem Prüfcommit und dürfen eigene Driving Ports aufrufen.
Der Adapter quittiert erst nach `ACKNOWLEDGE` des Ports. Bei einer erneuten Zustellung können auch
bereits erfolgreiche Verbraucher wieder aufgerufen werden.

## Zur Zustellung im Prozess zurückkehren

**Wann:** Die Installation gilt als Broker nutzend, weil `initialize` eines Prozesses mit Messaging-Adapter erfolgreich
war, und soll wieder ohne Broker laufen, etwa nach einem versehentlichen Start mit Adapter. Nur ausdrücklich, mit
Begründung und für die **ganze Installation**; das Framework kehrt nie von selbst zurück.

**Wer:** allein der Betreiber. Dafür gibt es keine Berechtigung, keine Rolle und keine Systemrolle; die Angabe nimmt
allein `initialize` (`FrameworkLifecycle`) entgegen, kein Command und kein anderer Port. **Betreiberpflicht:** Sichern
Sie den Aufruf so, dass ihn nur der Betreiber auslöst; wer ihn erreicht, kann der Broker Ereignisse entziehen.

**Voraussetzungen:**

- Kein Prozess der Installation läuft mit Messaging-Adapter. Das Framework prüft es nicht.
- `INSTALLATION_ID` ist gesetzt.
- Sie haben eine Begründung als Verweis auf Ihre Entscheidung: 1 bis 128 Zeichen aus `[A-Za-z0-9._:/-]`, kein Freitext.

1. Beenden Sie jeden Prozess mit Messaging-Adapter oder starten Sie ihn ohne.
2. Initialisieren Sie einen Prozess **ohne** Messaging-Adapter mit der Angabe
   `InitializationRequest.deliveryReturn { justification }`. Sie gilt allein für diese Initialisierung.
3. Starten Sie die übrigen Prozesse ohne Messaging-Adapter.

**Erfolg:** Der Prozess, der den Eintrag der Installation entfernt hat, berichtet `deliveryReturn = RETURNED` mit der
Begründung, meldet einen Logeintrag `WARN` und schreibt das Ereignis `MESSAGING_DELIVERY_RETURN` in das Audit der
Installation; es nennt die Begründung, keine Zeilen und keine Inhalte. Prozesse ohne Adapter stellen wieder im Prozess
zu, laufende mit dem nächsten Auslöser, ohne Neustart. Geben mehrere Prozesse die Angabe, entfernt genau einer den
Eintrag; die übrigen berichten `NONE_RECORDED`, ohne Ereignis. Dasselbe gilt für eine Installation, die nie einen
Broker nutzte.

**Wenn es scheitert:** Nichts wird entfernt.

| Fehler | Ursache | Abhilfe |
|---|---|---|
| `MESSAGING_CONFIGURATION_INVALID` | Ein Messaging-Adapter ist gebunden, oder die Begründung fehlt oder ist ungültig | Prozess ohne Adapter starten, Begründung korrigieren |
| `INSTALLATION_CONFIGURATION_INVALID` | `INSTALLATION_ID` fehlt oder ist ungültig | Kennung setzen |
| `PERSISTENCE_UNAVAILABLE` | Der Ausgang des Commits ist unbekannt, oder das Anhängen des Ereignisses scheiterte | Initialisierung wiederholen; die Wiederholung schadet nicht |

**Folgen für Ereignisse im Ausgang:** Die Rückkehr liefert nichts an den Broker nach und ändert keine Zeile.

- Eine Zeile mit `sentAt` ist zugestellt und bleibt es; ein neu angemeldeter Verbraucher erhält sie nicht.
- Eine Zeile ohne `sentAt` stellen die Prozesse im Prozess zu, und **der Broker erhält sie nie.** Ein Dienst, der sie
  über den Broker erwartet, erhält sie nicht. Das Framework meldet keinen Stand des Ausgangs; ob Zeilen ohne `sentAt`
  offen sind, sehen Sie nur in Ihrer Datenhaltung. Ist es nicht hinnehmbar, dass der Broker sie nie erhält, zählen Sie
  diese Zeilen vorher dort und kehren erst zurück, wenn keine offen ist, während ein Prozess mit Adapter noch läuft.
- Zugestellt wird mindestens einmal: Hat der Broker den Versand einer Zeile schon angenommen, ohne dass `sentAt`
  entstand, kann dieselbe Zeile zusätzlich im Prozess zugestellt werden. Machen Sie die Verbraucher idempotent.
- Läuft noch ein Prozess mit Adapter, versendet er weiter, und die übrigen stellen im Prozess zu; Zeilen gehen doppelt.

**Rückfall:** Initialisiert danach ein Prozess mit Messaging-Adapter erfolgreich, gilt die Installation wieder als
Broker nutzend, und kein Prozess ohne Adapter stellt im Prozess zu.

**Zusammen mit einem Restore:** Geben Sie die Rückkehr und die
[Restore-Angabe](betrieb-restore.md#datenhaltung-wiederherstellen) in derselben Initialisierung eines Prozesses ohne
Adapter, wirkt die Rückkehr nach den Schritten des Restores.

- Das Ereignis `MESSAGING_DELIVERY_RETURN` steht in der Kette der Installation hinter ihrem Ereignis `AUDIT_RESTORE`.
- Trägt der wiederhergestellte Stand das Merkmal nicht, berichtet der Prozess `NONE_RECORDED`, ohne Ereignis.
- Scheitert die Initialisierung in den Schritten des Restores, besteht das Merkmal weiter, und kein Ereignis der
  Rückkehr entsteht. Wiederholen Sie mit derselben `restoreId`: Die Schritte des Restores wirken kein zweites Mal, und
  die Rückkehr folgt.
- Scheitert das Anhängen des Ereignisses, ist es `PERSISTENCE_UNAVAILABLE`; das Merkmal besteht weiter.
- Die Zeilen, die das Anwenden der Ablage erzeugt, stellen die Prozesse ohne Adapter nach der Rückkehr im Prozess zu.

## Rückstände und Aufbewahrung versandter Ereignisse überwachen

**Wann:** laufend.

1. Legen Sie `EVENT_CAUSES_RETENTION` je Installation fest (ganze Tage, mindestens 1, Voreinstellung **30 Tage** ab
   dem Versand). So lange bewahrt das Framework von einem versandten Ereignis ohne Inhalt die Kennung, den Zeitpunkt,
   die auslösenden Personen und den Prüfwert der Nachricht auf. Ein ungültiger Wert ist `EVENT_CONFIGURATION_INVALID`.
2. Überwachen Sie die Rückstände Ihrer Verbraucher und die Metrik `blf.events.rejected`
   ([abgewiesene Zustellungen](#abgewiesene-zustellungen-untersuchen)).
3. Konfigurieren Sie am Broker keine Höchstzahl der Zustellungen und kein selbsttätiges Ablegen in ein Fehlerziel:
   Eine unbestätigte Nachricht wird ohne Höchstzahl erneut zugestellt.

**Folge:** Ein nach der Frist zugestelltes Ereignis wird ohne Wirkung abgewiesen (`CAUSES_MISSING`), auch wenn es noch
nie verarbeitet war, und gezählt. **Steht die Zustellung länger als die Frist still, unterbleibt die Reaktion von
Prozessen und Verbrauchern auf diese Ereignisse.** Die Neuberechnung berechneter Attribute unterbleibt nicht: Das
Framework legt die Aufträge ohne das Ereignis an. Nach einem Restore wirken Ereignisse aus dem Verlustfenster nicht.
Eine dauerhaft scheiternde Nachricht kann spätere aufhalten.

## Abgewiesene Zustellungen untersuchen

**Anlass:** `blf.events.rejected` steigt.

**Voraussetzungen:** ein [Observability-Adapter](komposition.md#telemetrie-und-protokoll-anbinden); ohne ihn fehlt die
Metrik, und es bleiben die Logeinträge.

**Schritte:**

1. Lesen Sie die Attribute der Metrik: `code` und `event_type`.
2. Folgen Sie der Tabelle:

| `code` | Bedeutung | Abhilfe |
|---|---|---|
| `EVENT_MESSAGE_MISMATCH` | Typ, Mandant, Ereigniskennung oder Inhalt der empfangenen Nachricht passen nicht zum Prüfwert, den das Framework beim Ereignis hält, oder es hält keinen | Wer verändert die Nachricht? Eine Zwischenstation, die Header oder Inhalt umschreibt oder neu serialisiert, ein fremder Absender auf dem Ziel, ein Adapter, der nicht byte-gleich weitergibt |
| `CAUSES_MISSING` | Das Framework hält zu dem Ereignis keine gültigen Angaben (mehr), etwa nach Ablauf der Aufbewahrungsfrist | Rückstände vermeiden; Frist prüfen |
| `TENANT_CONTEXT_MISSING` | Ereignis ohne `tenantId` | Weitergabe im Adapter prüfen |
| `unreadable` | Nachricht nicht lesbar (auch `event_type` ist dann `unreadable`) | Absender und Ziel prüfen |

**Wenn es scheitert:** Steigt der Zähler weiter, ist die Ursache nicht behoben; ein Ausfall der Datenhaltung ist keine
Abweisung, dann wird erneut zugestellt.

**Erfolg:** Der Zähler steigt nicht weiter. Eine abgewiesene Nachricht ist **endgültig ohne Wirkung** und quittiert; die
unveränderte Nachricht wirkt weiterhin genau einmal. Das Protokoll enthält keine Inhalte und keine Personendaten.

**Grenzen:** Der Prüfwert deckt die Angaben zur Nachverfolgung (Trace) nicht. Wer in die Datenhaltung schreibt, ändert
Nachricht und Prüfwert zugleich. **Verbraucher außerhalb des Frameworks prüfen nichts**; sichern Sie sie selbst ab.

## Nachschlagen: Inhalt eines Ereignisses

Kein Ereignis, auch keines eines von Ihnen deklarierten Typs, trägt Attributwerte, Pseudonyme, Namen, Begründungen oder
auslösende Personen. Es nennt Kennungen, Typen, Versionen, Zustände, Codes und Zeitpunkte. **Wer mehr braucht, liest
den Zustand über die Ports mit seiner Berechtigung** und sieht den Stand beim Lesen, nicht den beim Ereignis. Innerhalb
einer Version kommen allein optionale Felder hinzu; ignorieren Sie unbekannte.

## Nachschlagen: Ereignistypen

| `type` | Modul | Gegenstand | Nachrichtenschlüssel |
|---|---|---|---|
| `ObjectChanged.v2` | `blf-engine` | Objekt angelegt, geändert, gelöscht | Objekt |
| `RelationChanged.v2` | `blf-engine` | Beziehung angelegt oder gelöscht | Ausgangsobjekt |
| `IdentityLifecycleChanged.v1` | `open-iam-identity` | Lebenszyklus einer Identität | Identität |
| `ServiceIdentityResponsibilityLost.v1` | `open-iam-identity` | Dienstidentität ohne Verantwortliche | Dienstidentität |
| `SourceRunHeld.v1` | `open-iam-identity` | angehaltener Quellenlauf | Quelle |
| `RoleChanged.v1` | `open-iam-access` | Rolle | Rolle |
| `RoleAssignmentChanged.v1` | `open-iam-access` | Zuweisung | Identität |
| `AccessOfferChanged.v1` | `open-iam-access` | Zugriffsangebot | Angebot |
| `AccessGrantChanged.v1` | `open-iam-access` | Zugriff | Identität |
| `AccessRequestChanged.v1` | `open-iam-governance` | Zugriffsanfrage | Identität |
| `DeputyshipChanged.v1` | `open-iam-governance` | Vertretung | vertretene Identität |
| `SodConflictDetected.v1` | `open-iam-governance` | gemeldeter Funktionstrennungskonflikt | Identität |
| `RecertificationCampaignChanged.v1`, `RecertificationEscalated.v1` | `open-iam-governance` | Rezertifizierung | Kampagne |
| von Ihnen deklarierter Typ | `blf-process` | durch einen Prozess erzeugt | Objekt der Instanz, ohne eines die Instanz |

Ein Typ kommt nur vor, wenn sein Modul eingebunden ist, also an der Initialisierung teilnimmt. Ein Prozess, der mit
`trigger` oder `WAIT_FOR_EVENT` einen Typ eines nicht eingebundenen Moduls nennt, ist `PROCESS_DEFINITION_INVALID`.
Jede Nachricht trägt `tenantId`, `eventId` (bei erneuter Zustellung gleich) und den Trace-Kontext.

## Hintergrund

Die Anforderungen gehören zum Vertrag des Messaging-Ports; ein
[eigener Adapter](eigenen-adapter-schreiben.md#nachschlagen-besonderheiten-je-port) erfüllt sie oder verlangt dieselbe
Abweichung. Zugestellt wird mindestens einmal und ohne zugesagte Reihenfolge; Empfänger sind idempotent.



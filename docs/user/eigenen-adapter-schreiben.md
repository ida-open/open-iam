# Einen eigenen Adapter schreiben

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/spezifikation.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Entwickler/Integrator, der einen eigenen Adapter für einen Port des Frameworks schreibt. Das
Einbinden in die Anwendung steht in [Eine Anwendung zusammensetzen](komposition.md).

## Entscheiden, ob Sie einen eigenen Adapter brauchen

Kern und Anwendungsschicht sprechen nur über **Ports**; ein **Adapter** verbindet einen Port mit Technik oder
Zielsystem. Mitgeliefert sind unter anderem Adapter für PostgreSQL (Persistenz, Ablage), Apache Kafka, NATS und
Temporal; ob Sie sie nutzen, steht Ihnen frei. Schreiben Sie selbst, wenn Ihre Technik abweicht:

| Ihr Bedarf | Was Sie schreiben |
|---|---|
| Ein anderes Datenbankprodukt als PostgreSQL | Driven Adapter für **alle** Ports der Persistenz (und [Schema](#ein-anderes-datenbankprodukt-anbinden)) |
| Ein anderer Broker als Kafka oder NATS | Driven Adapter für `MessagePublisher`; für den Empfang ein Consumer als Driving Adapter von `MessageIntakePort` im selben Artefakt |
| Ein anderer Ablageort außerhalb der Datenhaltung | Driven Adapter für `DeletionLogArchive` und `DurableMarkArchive` |
| Eine andere Workflow-Engine | Driven Adapter für den Port der Prozessausführung |
| Eigenes Zielsystem, Secret-Speicher, Telemetrie-Export | Driven Adapter für den jeweiligen Port |
| Eine eigene führende Quelle statt CSV | Driven Adapter für `IdentitySource` |
| Eine eigene Policy | Umsetzung von `PolicyPort`; was dann fehlt: [Eigene Policy](autorisierung-einrichten.md#eine-eigene-policy-einsetzen) |
| Ein eigener Transport (REST, gRPC, Consumer, Worker) | [Driving Adapter](#einen-driving-adapter-schreiben) |

Ein Adapter ist **austauschbar**: Kern und IAM-Module bleiben unverändert, auch für die Mandanten. Dieselben Typmodule
und Regelpakete laufen mit Ihrem Adapter wie mit dem mitgelieferten, sobald er die Vertragsfälle besteht.

## Port, Modul und Vertrag finden

1. Suchen Sie den Port in [Ports und Module](#nachschlagen-ports-und-module).
2. Lesen Sie den Vertrag: Vorbedingungen, Nachbedingungen, Fehler, Transaktions- und Idempotenzsemantik,
   Mandantenkontext. Er steht in der Dokumentation der öffentlichen API (sie nennt je Port Art, Modul und Vertrag) und
   in den Vertragsfällen. Klären Sie fünf Fragen:

   | Frage | Beispiel |
   |---|---|
   | Was gilt davor und danach? | Ein Objekt trägt nach dem Speichern die nächste Version |
   | Welche Fehler mit welchem Code? | `OBJECT_VERSION_CONFLICT`, `UNIQUENESS_VIOLATED`, `OBJECT_REFERENCED` |
   | Welche Transaktionssemantik? | Objekt, Relation, Audit und Ausgangsnachricht in einer Transaktion |
   | Welche Idempotenz? | Wiederholte Zustellung ohne doppelte Wirkung |
   | Was gilt für den Mandanten? | Jeder Aufruf trägt den Kontext; der Adapter wirkt nur darin |

3. Ändert sich ein Port inkompatibel, hebt das Framework seine Version mit ausdrücklicher Entscheidung; binden Sie sich
   an eine veröffentlichte Version.

**Grenzen:** Nutzen Sie nur öffentliche APIs; Kenntnis des Quelltexts brauchen Sie nicht. Einen Port, den Sie nur über
ein internes Paket erreichen, weist das Framework im Release ab.

## Einen Driven Adapter schreiben

1. Legen Sie je Technik ein Artefakt an, das nur von den Ports und Ihrer Technik abhängt; Kern und IAM-Module hängen nie
   von Ihrem Adapter ab. Binden Sie die Artefakte über die BOMs ein
   ([Bausteine einbinden](komposition.md#bausteine-auswählen-und-einbinden)).
2. Bilden Sie nur **technische Effekte und Abbildungen** ab (speichern, versenden, lesen, übersetzen). Fachliche
   Entscheidungen gehören in Regelpakete und Typmodule.
3. Beziehen Sie Zugangsdaten über den Port der Secret-Verwaltung, nie aus Quelltext oder Repository.
4. Richten Sie Ihre Verbindungen zu Datenhaltung, Broker und Zielsystemen selbst nach dem
   [TLS-Profil](betrieb-transportabsicherung.md) aus; die Parameter übergibt das Framework nur den mitgelieferten
   Adaptern.
5. Melden Sie die Fehler des Vertrags mit seinem Code, ohne mehr Angaben als vorgesehen. Wo ein Zugriff ohne Recht
   abgewiesen wird, nennt der Fehler weder Kennung noch Existenz, und Sie prüfen die Berechtigung **vor** der Version.
6. Brauchen Sie einen Platz in der Initialisierung (verlangte Ports, Prüfung, Worker), nehmen Sie über
   `InitializationParticipant` teil.
7. Beachten Sie die [Besonderheiten je Port](#nachschlagen-besonderheiten-je-port).
8. [Halten Sie den Mandanten getrennt](#den-mandanten-im-adapter-getrennt-halten).
9. [Weisen Sie die Konformität nach](#den-adapter-mit-dem-testkit-nachweisen).

**Transaktion:** Der Adapter für `UnitOfWork` führt Berechtigungs-, Versions-, Schema- und Regelprüfung, Mutation von
Objekt und Relation, Audit und Outbox atomar aus und rollt alles zurück; ein gescheiterter Commit erzeugt keine
bestätigte Nachricht. Die Neuberechnungsaufträge gehören ohne Messaging-Adapter zu diesem Commit; in einer verteilten
Komposition legt ein Verbraucher sie aus den Ereignissen an und dedupliziert. Der Versand beginnt erst nach dem Commit
und darf Duplikate erzeugen.

## Ein anderes Datenbankprodukt anbinden

**Voraussetzungen:** alle Ports der Persistenz, auch `PseudonymVault`, Löschprotokoll und `PolicyDataSource` (Lesesicht
der ausgelieferten Policy mit Indizes auf Quelle und Ziel jeder Relation). Die Vertragsfälle prüfen auch, dass
gleichzeitige Änderungen keine Vier-Augen-Regel und keine Prüfung auf eigene Vorteile umgehen.

1. Setzen Sie die Ports um; der Adapter erfüllt dieselben Verträge wie der mitgelieferte, auch zu
   `UNIQUENESS_VIOLATED` und `OBJECT_REFERENCED`. Der **Dialekt** gehört zu Ihrem Adapter, ein Aufrufer wählt ihn nicht.
2. Leiten Sie Ihr Schema selbst ab: je Typ eine Tabelle, je Relation eine Tabelle, die Grundtabellen (Mandanten, Outbox,
   Audit, Aufträge, Löschprotokoll, Tresor, Datensätze der Module), Indizes aus den Ergänzungen am Feld und die
   Pseudonymisierung. Alle Mandanten teilen es; jede mandantengebundene Tabelle trägt `tenant_id` in Primärschlüssel und
   Indizes; Eindeutigkeit gilt je Mandant; gleiche Typen ergeben dasselbe Schema.
3. Bestimmen Sie selbst, wann und wie Sie es anwenden. Das Framework migriert nicht, veröffentlicht keinen Stand und
   prüft bei der Initialisierung nicht, ob das Schema passt; die Vertragsfälle prüfen es auch nicht, wohl aber das
   Verhalten, das es tragen muss.

Hilfen ohne Zwang:

| Baustein | Was Sie damit tun |
|---|---|
| Snapshot der Typen | unveränderlich, Versionskennung aus dem Inhalt; er beschreibt, was Ihr Schema abbilden muss |
| Vergleich zweier Snapshots | kompatibel oder inkompatibel mit Änderungsliste; Sie entscheiden |
| Schemaableitung des PostgreSQL-Adapters | Beispiel; öffentliche Funktion, leitet für andere Produkte nichts ab |

Der mitgelieferte Adapter gibt die Schemadatei in neutralem Format aus (`schema_format` `1.0`, die Spezifikation nennt
die Quelle seiner Beschreibung); Skriptgenerator oder Runner liefert das Framework nicht.

## Den Mandanten im Adapter getrennt halten

**Wann:** immer, Driving wie Driven. Ein Fehler zeigt einem Mandanten Daten eines anderen.

1. Lesen Sie den Mandanten nur aus dem Aufruf, nie aus globalem Zustand, Thread-Kontext oder geteiltem Cache.
2. Beschränken Sie **jede** Abfrage und Mutation darauf: Lesen, Schreiben, Löschen, Zählen, Suchen, Sortieren,
   Auftragswarteschlange, Outbox, Audit, Löschprotokoll, Tresor. Keine Abfrage ohne Mandanten, auch nicht für Wartung.
3. Ein fremdes Objekt gilt als nicht vorhanden: dasselbe Ergebnis und derselbe Fehler, auch beim Versionsvergleich.
4. Eindeutigkeit gilt je Mandant: Prüfen Sie sie mit einem Datenbankindex, der `tenant_id` einschließt.
5. Verbinden Sie mit Relationen nur Objekte desselben Mandanten; es gibt keinen Weg, ein Objekt zu verschieben.
6. Ereignisse: `ObjectChanged.v2` und `RelationChanged.v2` tragen `tenantId` (zusätzlich als Header, wo möglich).
   Nachrichtenschlüssel ist die Objektkennung (bei Relationen die des Ausgangsobjekts). Ein Messaging-Adapter gibt
   `tenantId` unverändert weiter, setzt es nie selbst und lässt es nie weg; er schreibt und liest nur `.v2`. Verbraucher
   lesen bekannte Felder, ignorieren unbekannte (neue Felder sind optional) und weisen ein Ereignis ohne `tenantId` ab.
7. Führen Sie Audit-Kette, Absicherung, Signatur- und Prüfschlüssel, Pseudonymisierungsschlüssel und Tresor je Mandant;
   nie mit dem Schlüssel eines anderen signieren oder prüfen; serialisiert wird nur innerhalb eines Mandanten.

**Typischer Fehler:** eine einzelne Abfrage ohne `tenant_id`. Sie fällt erst mit zwei Mandanten auf. Prüfen Sie jeden
Zugriffsweg und ergänzen Sie Fälle für eigene Hilfsabfragen, die das Testkit nicht kennt.

## Den Adapter mit dem Testkit nachweisen

**Voraussetzungen:** eine Testinstanz, die Ihr Adapter braucht (Datenbank, Broker, Zielsystem). Für Messaging: ein
Broker mit drei Knoten, geeignete und je Einstellung verletzende Ziele, eine Identität ohne Leserecht und das Anhalten
und Entfernen einzelner Knoten.

1. Binden Sie `blf-testing` nur als Testabhängigkeit ein; Ihr Adapter hängt zur Laufzeit nicht davon ab.
2. Rufen Sie je Port den Einstieg seiner öffentlichen API auf und übergeben Sie: Adapter oder Fabrik; Mittel, den
   Ausgangszustand herzustellen und zu lesen, für mindestens zwei Mandanten; die Testinstanz; für Fehler- und
   Idempotenzfälle die angebotene Fehlerinjektion.
3. Lesen Sie das Ergebnis. Jeder Fall legt Ausgangszustand, Aufruf und Ergebnis fest (Ergebnis oder Fehler, Zustand,
   Audit, Outbox, gegebenenfalls Wiederholung). Für gleiche fachliche
   Eingaben gelten gleiche Invarianten; technische Kennungen und Uhrzeiten werden normalisiert verglichen. Der Einstieg
   meldet jedes Ergebnis an Ihren Testlauf.

**Erfolg:** Alle Fälle bestehen, auch die [Isolationsfälle](#nachschlagen-isolationsfälle). Ein Port ohne Fall oder ohne
Isolations-Fall ist ein Fehler Ihres Prüfaufbaus. Der mitgelieferte Adapter besteht dieselben Fälle.

**Wenn es scheitert:** Der Bericht nennt Fall, Adapter und Ergebnis. Beheben Sie und wiederholen Sie. Erst dann kommt
der Adapter in eine Komposition.

## Den Adapter einbinden

1. Binden Sie ihn dort an seinen Port, wo Ihre Komposition die [Ports verdrahtet](komposition.md#ports-verdrahten).
2. [Initialisieren](komposition.md#das-framework-initialisieren) Sie.

**Wenn es scheitert:** siehe unten. Ob ein Port erforderlich ist, hängt von der Komposition ab: In einem JVM-Prozess
sind Broker und Workflow-Engine nicht erforderlich.

## Einen Driving Adapter schreiben

**Wann:** für REST, gRPC, einen Consumer oder einen Worker.

1. Wählen Sie den Driving Port. `BusinessLogicRuntime` ist die lokale API in derselben JVM; die IAM-Anwendungsfälle
   liegen in `open-iam-api`. Ein Transport ist optional und keine Voraussetzung für `evaluate` oder `validate`.
2. Bilden Sie den Transport ab: Anfrage lesen, DTOs auf die Eingaben abbilden, Ergebnis und Fehler zurückbilden. Die
   Eingaben tragen `schemaVersion`, `rulePackageVersion`, `correlationId` und den Mandantenkontext; Transport- oder
   IAM-spezifische Typen gehen nicht in die API des Frameworks ein.
3. Rufen Sie nur Driving Ports auf; Datenhaltung erreicht er nur mittelbar. Ein Objektzustand hat genau einen
   autoritativen Writer: ändern Sie ihn nur über den Port.
4. Treffen Sie im Adapter **keine eigene Entscheidung über Zugriff oder Inhalt**: nur authentisieren (etwa mit dem
   OIDC-Adapter), den providerneutralen Sicherheitskontext weitergeben. Die Identität bestimmt allein die Zuordnung des
   Frameworks; eine abweichende Angabe wird abgewiesen. Der Aussteller `system` ist von außen ungültig. Bieten Sie
   `PrincipalBootstrapPort` und `OperatorBindingPort` Principals nicht an.
5. [Bestimmen Sie den Mandanten](komposition.md#den-mandanten-eines-aufrufs-bestimmen) (Claim, Pfad, Header oder
   `tenantId` der Nachricht). Rufen Sie nicht auf, wenn er fehlt oder mehrdeutig ist.
6. Geben Sie die Fehlercodes weiter und ordnen Sie sie Ihrem Transport zu. Ein Consumer ist idempotent: Nachrichten
   können mehrfach kommen, eine Reihenfolge folgt aus dem Schlüssel nicht.
7. Weisen Sie ihn mit den Szenarien des Testkits gegen den Driving Port nach (auch mit zwei Mandanten; ein fehlender
   oder mehrdeutiger Kontext darf nicht zum Aufruf führen) und binden Sie ihn ein.

## Fehler beheben

Suchen Sie das [Fehlerbild](#nachschlagen-fehlerbilder), beheben Sie die Ursache und wiederholen Sie den Lauf.

## Nachschlagen: Ports und Module

Ein Port liegt in einem Kern-Modul oder im IAM-Modul seiner Fachlichkeit, nie in einem Adaptermodul.

| Art | Port | Modul |
|---|---|---|
| Driving | `FrameworkLifecycle`, `MessageIntakePort`, `BusinessLogicRuntime`, `RuleCatalogPort`, `PolicyQueryPort`, `UndeterminedValuePort`, `OperatorBindingPort` | `blf-api` |
| Driving | IAM-Anwendungsfälle, darunter `PrincipalLinkPort`, `PrincipalBootstrapPort`, `SourcePort`, `InventoryPort`, `TargetMappingPort`, `TargetAdoptionPort`, `AccessRequestPort`, `AccessOfferPort`, `AccessGrantPort`, `DeputyPort` | `open-iam-api` |
| Driven | Persistenz (Objekt- und Relationsspeicher mit `UnitOfWork`, Outbox, Audit, Aufträge, `TenantRegistry`, `PolicyDataSource`), `MessagePublisher`, Prozessausführung, Observability, `SecretProvider`, `PseudonymKeyProvider`, `PseudonymVault` | `blf-api` |
| Driven | `PolicyPort`, `SystemRoleProvider`, `CursorKeyProvider` | `blf-api` |
| Driven | `LookupKeyProvider`, `DeletionLogArchive`, `DurableMarkArchive` | `blf-api` |
| Driven | `IdentitySource` | `open-iam-identity` |
| Driven | `ProvisioningTarget`, auch mit dem lesenden `listAccounts` | `open-iam-provisioning` |

## Nachschlagen: Besonderheiten je Port

- `PolicyPort`: ohne zutreffende Erlaubnis und bei Fehlern verweigern, nichts über einen Entzug hinaus halten.
- `DeletionLogArchive`, `DurableMarkArchive`: `append` ist erst mit dem Commit erfolgreich; nur anfügen, Wiederholungen
  ohne zweite Wirkung; `list` je Mandant seitenweise in der Reihenfolge des Vertrags; `purge` entfernt allein die
  Vermerke eines Mandanten. Unabhängig vom Backup der Datenhaltung
  ([Ablage](betrieb-restore.md#ablage-außerhalb-der-datenhaltung-einrichten)).
- `MessagePublisher`: Er erfüllt den Vertrag samt
  [Dauerhaftigkeit](betrieb-messaging.md#dauerhaftigkeit-im-messaging-broker).
  `publish` gelingt erst mit bestätigter Speicherung; unbestätigte Nachrichten werden nie verworfen; je
  Verbraucherrolle besteht ein Abonnement über Ausfälle fort, unter dem [Namen, den das Framework
  nennt](betrieb-messaging.md#die-namen-der-abonnements-bestimmen). Legen Sie je Ziel mehr an, nennt Ihre
  Dokumentation, wie diese Namen entstehen. `verify` liefert bei `REQUIRED` nur `VERIFIED`, wenn jede Bedingung für
  jedes Ziel geprüft ist; was nicht prüfbar ist, ist ein Fehler. Sichert Ihr Broker eine Bedingung durch sein
  Verhalten, nennt Ihre Dokumentation sie. Kann er sie nicht erfüllen, scheitert `REQUIRED` stets, und versandt wird
  nur mit der [Abweichung](betrieb-messaging.md#mit-weniger-als-drei-knoten-arbeiten-abweichung). Der Adapter weicht
  nie aus eigener Einstellung ab. Ob Ihre Prüfung vollständig ist, verantworten Sie.
- `IdentitySource`: die Quelle vollständig oder gar nicht liefern; Typen und Werte prüft das Framework.
- `ProvisioningTarget`: `listAccounts` nur lesend; ein Eigentumsnachweis für angelegte Objekte
  ([je Ziel](ziele-und-quellen.md#den-eigentumsnachweis-wählen)); nur die Gegenstellen der Betreiberbindung verwenden.

## Nachschlagen: Isolationsfälle

| Isolationsfall (A greift auf B zu) | Erwartung |
|---|---|
| Lesen und Suchen mit dem Kontext von A | kein Objekt von B; es gilt als nicht vorhanden |
| Ändern und Löschen eines Objekts von B | scheitert wie bei fehlendem Objekt; B unverändert |
| Eindeutiges Feld mit gleichem Wert in A und B | beide Anlagen gelingen; ein zweites in A scheitert |
| Relation von A nach B | scheitert; keine Relation |
| Aufträge, Outbox, Audit, Absicherung, Löschprotokoll, Tresor | A sieht und ändert nichts von B |
| Ereignis mit `tenantId` von A | Nachricht trägt sie unverändert; ohne das Feld abgewiesen |

## Nachschlagen: Fehlerbilder

| Fehlerbild | Ursache | Abhilfe |
|---|---|---|
| `TRANSACTION_ADAPTER_NOT_CONFIGURED`; Datenhaltung unverändert | Kein `UnitOfWork` angebunden | Adapter anbinden |
| `PORT_NOT_CONFIGURED` | Port ohne Adapter oder Module verschiedener Versionen | Adapter anbinden; ein Release über das BOM |
| `TYPE_REGISTRATION_INVALID` | Ungültige Typdeklaration | Typmodul korrigieren, neu bauen |
| `MESSAGING_CONFIGURATION_INVALID` | Ziel ungenügend oder nicht prüfbar, oder zwei Adapter | Ziel bzw. `verify` korrigieren |
| `NOT_INITIALIZED` | Aufruf vor `READY` oder nach dem Abschalten | Erst `initialize`, dann bedienen |
| Vertragsfall scheitert | Fehler-, Transaktions- oder Idempotenzsemantik, Teil-Rollback oder falscher Code | Port und Fall korrigieren, wiederholen |
| Isolations-Fall scheitert | Abfrage ohne Mandant oder Index nicht je Mandant eindeutig | `tenant_id` in Index und Bedingung aufnehmen |
| `TENANT_CONTEXT_MISSING`, `TENANT_CONTEXT_AMBIGUOUS` | Driving Adapter setzt keinen oder zwei Mandanten | Quelle des Kontexts prüfen |
| Consumer weist Ereignis mit `TENANT_CONTEXT_MISSING` ab | `tenantId` verworfen oder keine `.v2`-Nachricht | Weitergabe im Messaging-Adapter prüfen |

## Hintergrund

Der Kern kennt weder Produkt noch Transport. Jeder Port, Driving wie Driven, ist öffentlich, dokumentiert und
versioniert. Eine Installation bedient mehrere Mandanten in einer gemeinsamen Datenhaltung; jeder Adapter hält sie
getrennt.

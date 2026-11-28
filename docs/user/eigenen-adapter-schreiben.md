# Einen eigenen Adapter schreiben: einen Port des Frameworks anbinden und die Konformität nachweisen

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/spezifikation.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Entwickler/Integrator, der einen eigenen Adapter für einen Port des Frameworks schreibt: für ein
anderes Datenbankprodukt, einen anderen Broker oder einen eigenen Transport. Wie Sie den fertigen Adapter in Ihre
Anwendung einbinden, steht in der Anleitung [Eine Anwendung aus dem Framework zusammensetzen](komposition.md).

## 1. Wann Sie einen eigenen Adapter brauchen

Das Framework schneidet sich hexagonal: Kern und Anwendungsschicht kennen weder ein Produkt noch einen Transport. Sie
sprechen nach außen nur über **Ports**, und ein **Adapter** verbindet einen Port mit einer Technik oder einem
Zielsystem. Das Framework liefert je Technik einen Adapter mit, in jedem Release; ob Sie ihn einbinden, steht Ihnen
frei. Wo Ihre Technik von ihm abweicht, schreiben Sie den Adapter selbst:

| Ihr Bedarf | Was Sie schreiben |
|---|---|
| Ein anderes Datenbankprodukt als PostgreSQL | einen Driven Adapter für alle Ports der Persistenz (Abschnitt 3 und 5) |
| Ein anderer Broker als der mitgelieferte | einen Driven Adapter für den Port des Messagings und, wenn Sie Ereignisse empfangen, einen Consumer als Driving Adapter im selben Artefakt (Abschnitt 3 und 4) |
| Eine andere Workflow-Engine | einen Driven Adapter für den Port der Prozessausführung (Abschnitt 3) |
| Ein eigenes Zielsystem, ein eigener Secret-Speicher, ein eigener Telemetrie-Export | einen Driven Adapter für den jeweiligen Port (Abschnitt 3) |
| Eine eigene führende Quelle statt der CSV-Datei | einen Driven Adapter für `IdentitySource` (Abschnitt 3) |
| Eine eigene Policy | eine Umsetzung von `PolicyPort`; was dann fehlt, steht in [Autorisierung einrichten](autorisierung-einrichten.md#5-eine-eigene-policy) |
| Ein eigener Transport, etwa eine REST-Schnittstelle, gRPC, ein Consumer oder ein Worker | einen Driving Adapter für einen Driving Port (Abschnitt 4) |

Der mitgelieferte Persistenzadapter `blf-persistence-postgresql` bedient PostgreSQL. Weitere Datenbankprodukte
bedienen Adapter, die Sie selbst schreiben; sie erfüllen dieselben Port-Verträge wie der mitgelieferte Adapter.

Ein Adapter ist **austauschbar**: Der Kern und die IAM-Module bleiben unverändert. Das gilt auch für die Mandanten:
Jeder Adapter bedient mehrere Mandanten einer Installation und hält sie getrennt (Abschnitt 6). Dieselben Typmodule
und Regelpakete laufen mit Ihrem Adapter wie mit dem mitgelieferten, sobald er die Vertragsfälle seines Ports besteht
(Abschnitt 3.4).

## 2. Was Sie vom Framework bekommen

- **Öffentliche Ports** im Kern und in der Anwendungsschicht. Jeder Port, Driving wie Driven, ist öffentlich,
  dokumentiert und versioniert. Ändert sich ein Port inkompatibel, hebt das Framework seine Version mit einer
  ausdrücklichen Entscheidung an; Ihr Adapter bindet sich an eine veröffentlichte Version.
- **Einen Vertrag je Port:** Vorbedingungen, Nachbedingungen, Fehler, Transaktions- und Idempotenzsemantik sowie den
  Mandantenkontext. Er steht in der Dokumentation der öffentlichen API des Ports und in seinen Vertragsfällen und ist
  die Grundlage Ihres Adapters.
- **Das Testkit `blf-testing`** mit den Vertragsfällen der Ports. Sie lassen sie gegen Ihren Adapter laufen und
  weisen damit nach, dass er den Vertrag erfüllt (Abschnitt 3.4). Das Testkit ist nur für Ihre Tests bestimmt; Ihr
  Adapter hängt zur Laufzeit nicht von ihm ab.
- **Dieselben Verträge für jeden Adapter:** Der mitgelieferte Adapter besteht dieselben Vertragsfälle wie Ihrer,
  auch die Fälle zur Trennung der Mandanten.

Sie brauchen für den Adapter nur öffentliche APIs des Frameworks und keine Kenntnis des Quelltexts. Das Framework weist
im Release einen Port ab, den Sie nur über ein internes Paket erreichen; einen solchen Weg sollen Sie nicht gehen.

### 2.1 Wo die Ports liegen

Ein Port liegt in einem Modul des Kerns oder in dem IAM-Modul seiner Fachlichkeit, nie in einem Adaptermodul:

| Art | Port | Modul |
|---|---|---|
| Driving | `BusinessLogicRuntime` (Auswertung und Validierung als lokale API), `RuleCatalogPort`, `PolicyQueryPort`, `UndeterminedValuePort`, `OperatorBindingPort` | `blf-api` |
| Driving | die Anwendungsfälle der IAM-Module, darunter `PrincipalLinkPort`, `PrincipalBootstrapPort`, `SourcePort`, `InventoryPort`, `TargetMappingPort` und `TargetAdoptionPort` | `open-iam-api` |
| Driven | Persistenz (Objekt- und Relationsspeicher mit `UnitOfWork`, Outbox, Audit, Aufträge, `TenantRegistry`, `PolicyDataSource`), Messaging, Prozessausführung, Observability, `SecretProvider`, `PseudonymKeyProvider`, `PseudonymVault` | `blf-api` |
| Driven | Autorisierung: `PolicyPort`, `SystemRoleProvider`, `CursorKeyProvider` | `blf-api` |
| Driven | Schlüssel und Ablage: `LookupKeyProvider`, `DeletionLogArchive`, `DurableMarkArchive` | `blf-api` |
| Driven | `IdentitySource`, eine führende Quelle | `open-iam-identity` |
| Driven | `ProvisioningTarget`, das Zielsystem einer Provisionierung, auch mit dem lesenden `listAccounts` für die Bestandsaufnahme | `open-iam-provisioning` |

Die Dokumentation der öffentlichen API nennt je Port Art, Modul und Vertrag. Für die Persistenz eines anderen
Datenbankprodukts setzen Sie alle Persistenz-Ports um, auch den `PseudonymVault`, das Löschprotokoll und
`PolicyDataSource` (Lesesicht der ausgelieferten Policy mit Indizes auf Quelle und Ziel jeder Relation): Auch für sie
gibt es Vertragsfälle. Sie prüfen auch, dass gleichzeitige Änderungen keine Vier-Augen-Regel und keine Prüfung auf
eigene Vorteile umgehen.

Binden Sie die Artefakte über das BOM des Frameworks ein: `blf-bom` für den Kern und `open-iam-bom` für die IAM-Module.
Die Group-ID ist `io.github.pt9912.openiam`; das Maven-Repository nennt die Release-Dokumentation. Alle Artefakte
stammen aus demselben Release, und ein Modul aus einer anderen Version weist der Start ab (`PORT_NOT_CONFIGURED`).

## 3. Einen Driven Adapter schreiben

Ein Driven Adapter setzt einen Port um, den der Kern oder die Anwendungsschicht verlangt: Persistenz, Messaging,
Prozessausführung, Audit, Observability, Policy, Secret-Verwaltung, Schlüssel, Ablage außerhalb der Datenhaltung,
führende Quelle und das Zielsystem einer Provisionierung.

Besonderheiten einzelner Ports:

- `PolicyPort`: ohne zutreffende Erlaubnis und bei Fehlern verweigern, nichts über einen Entzug hinaus halten.
- `DeletionLogArchive`, `DurableMarkArchive`: nur anfügen, wiederholte Einträge ohne zweite Wirkung, unabhängig vom
  Backup der Datenhaltung ([Restore](betrieb-restore.md#2-ablage-außerhalb-der-datenhaltung)).
- `IdentitySource`: die Quelle vollständig oder gar nicht liefern; Typen und Werte prüft das Framework.
- `ProvisioningTarget`: `listAccounts` nur lesend; ein Eigentumsnachweis für angelegte Objekte
  ([je Ziel](ziele-und-quellen.md#4-eigentumsnachweis-je-ziel)); nur die Gegenstellen der Betreiberbindung verwenden.

### 3.1 Den Port wählen

Suchen Sie den Port, dessen Technik Sie ersetzen (Abschnitt 2.1): Für ein anderes Datenbankprodukt sind das die Ports
der Persistenz, darunter der Transaktionsadapter `UnitOfWork`; für einen anderen Broker der Port des Messagings; für
eine andere Workflow-Engine der Port der Prozessausführung. Ein Adapter bedient einen oder mehrere Ports; legen Sie je
Technik ein Artefakt an, das nur von den Ports und Ihrer Technik abhängt.

### 3.2 Den Vertrag lesen

Der Vertrag des Ports legt fest, was Ihr Adapter zusichert. Lesen Sie vor dem ersten Code fünf Dinge:

| Frage an den Vertrag | Beispiel |
|---|---|
| Was muss gelten, bevor der Aufruf kommt, und was gilt danach? | ein Objekt trägt nach dem Speichern die nächste Version |
| Welche Fehler meldet der Adapter, und mit welchem Code? | `OBJECT_VERSION_CONFLICT`, `UNIQUENESS_VIOLATED`, `OBJECT_REFERENCED` |
| Welche Transaktionssemantik gilt? | Objekt, Relation, Audit und Ausgangsnachricht in einer Transaktion |
| Welche Idempotenz gilt? | eine wiederholte Zustellung erzeugt keine doppelte fachliche Wirkung |
| Was gilt für den Mandanten? | jeder Aufruf trägt den Mandantenkontext, und der Adapter wirkt nur innerhalb dieses Mandanten |

Zur Transaktionssemantik: Der Adapter für `UnitOfWork` führt Berechtigungsprüfung, Versionsprüfung, Schema- und
Regelprüfung, die Mutation von Objekt und Relation, das Audit und die Ausgangsnachricht (Outbox) atomar aus. Er
garantiert den Rollback aller Teile; ein fehlgeschlagener Commit erzeugt keine bestätigte Nachricht. Die Anlage der
Neuberechnungsaufträge gehört in der Embedded Runtime zu diesem Commit; in einer verteilten Komposition legt ein
Verbraucher sie aus den Ereignissen an und dedupliziert sie (siehe
[Verteilte Komposition](komposition.md#3-verteilte-komposition-mehrere-unabhängige-services)). Der Versand der
Ausgangsnachrichten beginnt erst nach dem Commit und darf Duplikate erzeugen; Verbraucher sind deshalb idempotent.

Jeder Aufruf eines Driven Ports trägt den Mandantenkontext des Aufrufers. Ihr Adapter wirkt nur im Mandanten dieses
Kontexts (Abschnitt 6).

Melden Sie die Fehler, die der Vertrag nennt, mit seinem Code. Ein Fehler enthält nicht mehr, als der Vertrag vorsieht.
Wo der Vertrag einen Zugriff ohne Recht abweist, nennt der Fehler weder die Kennung noch die Existenz des Objekts; die
Berechtigung prüft der Adapter vor der Version, damit ein Aufrufer ohne Leserecht keinen Versionskonflikt sieht.

### 3.3 Implementieren

- Bilden Sie nur **technische Effekte und Abbildungen** ab: speichern, versenden, lesen, übersetzen. Fachliche
  Entscheidungen, etwa kundenspezifische Regeln, gehören in Regelpakete und Typmodule, nicht in den Adapter.
- Hängen Sie sich nur an öffentliche Ports und Ihre Technik. Der Kern und die IAM-Module hängen nie von Ihrem Adapter
  ab; die Abhängigkeit zeigt vom Adapter zum Port.
- Beziehen Sie Zugangsdaten über den Port der Secret-Verwaltung, nie aus dem Quelltext oder einer Datei im
  Repository.
- Das TLS-Profil des Frameworks gilt für die mitgelieferten Adapter; das Framework übergibt ihnen die Parameter des
  Profils. Ihr Adapter bekommt sie nicht automatisch: Richten Sie seine Verbindungen zu Datenhaltung, Broker und
  Zielsystemen selbst nach dem Profil aus ([TLS-Verbindungen betreiben](betrieb-transportabsicherung.md)).

### 3.4 Die Vertragsfälle gegen den Adapter laufen lassen

Binden Sie `blf-testing` als Testabhängigkeit ein. Das Testkit bietet für jeden Port einen Einstieg in seiner
öffentlichen API, der die Fälle des Ports gegen Ihren Adapter ausführt. Sie übergeben ihm:

- Ihren Adapter oder seine Fabrik,
- die Mittel, den Ausgangszustand eines Falls im Adapter herzustellen und den Zustand nach dem Aufruf zu lesen, für
  mindestens zwei Mandanten,
- die Testinstanz, die Ihr Adapter braucht, etwa eine Datenbank, einen Broker oder ein Zielsystem; sie stellen Sie
  selbst bereit,
- für die Fehler- und Idempotenzfälle die Fehlerinjektion, die der Einstieg anbietet.

Ein Vertragsfall legt einen Ausgangszustand, einen Aufruf und das erwartete Ergebnis fest: Ergebnis oder Fehler, den
Zustand danach, das Audit, die Wirkung auf die Outbox und, wo der Vertrag es verlangt, eine Wiederholung des Aufrufs.
Die Isolations-Fixtures jedes Ports führen den Aufruf mit dem Kontext eines Mandanten gegen Daten eines zweiten aus
(Abschnitt 6.2).
Für gleiche fachliche Eingaben gelten gleiche Invarianten; technische Kennungen und Uhrzeiten vergleicht das Testkit
nach einer Normalisierung. Der Einstieg meldet das Ergebnis jedes Falls an Ihren Testlauf, und ein Port ohne Fall ist
ein Fehler Ihres Prüfaufbaus.

- Erfüllt Ihr Adapter den Vertrag, bestehen alle Fälle.
- Verletzt er ihn, etwa die Fehler- oder die Idempotenzsemantik, schlägt der betroffene Fall fehl, und der Bericht
  nennt Kennung des Falls, Adapter und Ergebnis.

Beheben Sie den Befund im Adapter und wiederholen Sie den Lauf. Erst wenn alle Fälle bestehen,
gilt der Adapter als konform und kommt in eine Komposition.

### 3.5 In die Komposition einbinden

Binden Sie den fertigen Adapter dort an seinen Port, wo Ihr Bootstrap die Ports verdrahtet
([Ports anbinden](komposition.md#22-ports-anbinden)). Fehlt ein erforderlicher Adapter, nennt der Start den Fehler:
`TRANSACTION_ADAPTER_NOT_CONFIGURED` für den Transaktionsadapter, sonst `PORT_NOT_CONFIGURED`. Ob ein Port erforderlich
ist, hängt von Ihrer Komposition ab: In der Embedded Runtime sind etwa Broker und Workflow-Engine nicht erforderlich.

## 4. Einen Driving Adapter schreiben

Ein Driving Adapter übersetzt einen Transport in den Aufruf eines Driving Ports: eine REST-Schnittstelle, gRPC, einen
Consumer von Ereignissen oder einen Worker. Er ist der Eingang in die Anwendungsfälle des Frameworks.

1. **Driving Port wählen.** Der Port der Laufzeit (`BusinessLogicRuntime`) steht als lokale API in derselben JVM bereit;
   die Anwendungsfälle der IAM-Module liegen in `open-iam-api` (Abschnitt 2.1). Dort steht auch der Vertrag des Ports.
   Ein Transport ist optional und keine Voraussetzung für `evaluate` oder `validate`.
2. **Transport abbilden.** Ihr Adapter liest die Anfrage des Transports (Pfad, Nachricht, Auftrag), bildet die
   Transport-DTOs auf die Eingaben des Ports ab und bildet das Ergebnis oder den Fehler zurück. Die Eingaben tragen
   `schemaVersion`, `rulePackageVersion` und `correlationId` sowie den Mandantenkontext; Transport- oder
   IAM-spezifische Typen gehen nicht in die API des Frameworks ein.
3. **Nur Driving Ports aufrufen.** Der Adapter ruft Anwendungsfälle über ihren Port auf; Datenhaltung und Driven
   Adapter erreicht er dadurch mittelbar. Ein fachlicher Objektzustand hat genau einen autoritativen Writer; Sie ändern
   ihn ausschließlich über den Port.
4. **Keine Fachregel im Adapter.** Berechtigung, Validierung und Entscheidung liegen im Framework. Ihr Adapter
   authentisiert den Aufrufer (bei einem Token etwa mit dem OIDC-Adapter des Frameworks) und reicht den
   providerneutralen Sicherheitskontext an den Port weiter; er trifft keine eigene Entscheidung über Zugriff oder
   Inhalt. Welche Identität der Principal ist, bestimmt allein die Zuordnung des Frameworks: Eine abweichende Angabe
   im Kontext wird abgewiesen. Der Aussteller `system` ist für Aufrufe von außen ungültig.
   `PrincipalBootstrapPort` und `OperatorBindingPort` bieten Sie Principals nicht an.
5. **Mandantenkontext bestimmen.** Ihr Adapter entscheidet, woher der Mandant eines Aufrufs stammt: aus einem Claim
   des Tokens (der OIDC-Adapter des Frameworks liest einen konfigurierbaren Claim), aus dem Pfad, aus einem Header oder
   aus der Nachricht eines Consumers (dann aus dem Feld `tenantId` des Ereignisses). Er setzt den Kontext in jeder
   Eingabe und im Sicherheitskontext. Er ruft den Port nicht auf, wenn der Kontext fehlt oder mehrdeutig ist, etwa weil
   Token und Pfad verschiedene Mandanten nennen. Ruft er ihn doch auf, weist das Framework den Aufruf vor jedem Zugriff
   ab.
6. **Fehler abbilden.** Geben Sie die Fehlercodes des Frameworks an den Aufrufer weiter und ordnen Sie sie Ihrem
   Transport zu, etwa einem Statuscode. Ein Consumer, der Ereignisse empfängt, ist idempotent: Eine Nachricht kann
   mehrfach ankommen, und eine Reihenfolge folgt aus dem Nachrichtenschlüssel nicht.

Auch für einen Driving Adapter gibt das Testkit die Fälle vor, hier als Szenarien gegen den Driving Port. Sie rufen
sie über denselben Einstieg wie in Abschnitt 3.4 auf. Ihr Adapter besteht, wenn seine Aufrufe des Driving Ports die
erwarteten Ergebnisse liefern, auch die Szenarien mit zwei Mandanten; weicht ein Ergebnis ab, schlägt das betroffene
Szenario fehl. Danach binden Sie ihn wie einen Driven Adapter in die Komposition ein (Abschnitt 3.5).

## 5. Sonderfall Persistenz: ein anderes Datenbankprodukt

Ein Adapter für ein anderes Datenbankprodukt erfüllt dieselben Port-Verträge wie der mitgelieferte, darunter die
Fälle zu `UNIQUENESS_VIOLATED` und `OBJECT_REFERENCED` (Abschnitt 3). Zusätzlich brauchen Sie ein Schema Ihres
Produkts, das zu den registrierten Typen passt. **Wie Sie es anlegen und aktualisieren, legt das Framework nicht
fest**: Es migriert keine Datenbank, veröffentlicht keinen Stand und prüft beim Start nicht, ob das Schema zu den Typen
passt. Sie leiten es in Ihrem Adapter selbst ab und bestimmen selbst, wann und wie Sie es anwenden. Der **Dialekt**
gehört zu Ihrem Adapter, und ein Aufrufer wählt ihn nicht. Die Vertragsfälle der Ports prüfen das Schema nicht; sie
prüfen aber das Verhalten, das es tragen muss, etwa die Eindeutigkeit je Mandant.

Als Hilfe bekommen Sie Bausteine, deren Verwendung kein Zwang ist:

| Baustein | Was Sie damit tun |
|---|---|
| Snapshot der Typen | Er ist unveränderlich, seine Versionskennung folgt aus dem Inhalt: Gleiche Typen ergeben dieselbe Version. Er beschreibt, was Ihr Schema abbilden muss. |
| Vergleich zweier Snapshots | Er klassifiziert den Unterschied zweier Stände als kompatibel oder inkompatibel und listet die Änderungen. Sie entscheiden, ob Sie migrieren oder ablehnen. |
| Schemaableitung des mitgelieferten Adapters | Sie zeigt an einem Beispiel, welche Tabellen und Eigenschaften zu den Typen gehören. Sie ist eine öffentliche Funktion des Adapters für PostgreSQL und leitet für ein anderes Produkt nichts ab. |

**Was Ihr Schema abbildet.** Ihr Adapter braucht je Typ eine Tabelle, je Relation eine Tabelle und die Grundtabellen des
Adapters, etwa für Mandanten, Ausgangsnachrichten, Audit, Neuberechnungsaufträge, Löschprotokoll, Tresor und die
Datensätze der eingebundenen Module; dazu
Eindeutigkeit und Indizes aus den Ergänzungen am Feld und die Pseudonymisierung der Attribute. Alle Mandanten teilen
dieses eine Schema. Jede mandantengebundene Tabelle trägt die Spalte `tenant_id`, die in Primärschlüssel und Indizes
eingeht; die Eindeutigkeit gilt je Mandant. Dieselben Typen ergeben dasselbe Schema.

**Die Schemadatei des mitgelieferten Adapters.** Der mitgelieferte Adapter leitet aus den Typen eine Schemadatei in
einem neutralen Format ab (`schema_format` `1.0`), ohne Datenbank; die Spezifikation nennt die Quelle ihrer
Beschreibung. Dieselben Typen ergeben dieselbe Datei; jede mandantengebundene Tabelle der Datei führt `tenant_id`, und
ihre Eindeutigkeitsindizes sind je Mandant. Aus ihr erzeugen Sie die Skripte eines Datenbankprodukts, wenn Sie ein
Werkzeug haben, das das Format liest. Das Framework liefert dafür weder einen Skriptgenerator noch einen Runner.

## 6. Den Mandantenkontext einhalten

Eine Installation bedient mehrere Mandanten in einer gemeinsamen Datenhaltung. Jeder Adapter, ob Driving oder Driven,
hält sie getrennt. Der Grund ist einfach: Ein Fehler hier zeigt einem Mandanten Daten eines anderen.

### 6.1 Was Ihr Adapter zusichert

- **Jeder Aufruf trägt den Mandantenkontext.** Ein Driven Adapter bekommt ihn mit jedem Aufruf eines Ports und liest
  ihn nur von dort, nie aus einem globalen Zustand, einem Thread-Kontext oder einem Cache, den mehrere Aufrufe teilen.
- **Jede Abfrage und jede Mutation ist auf den Mandanten beschränkt.** Das gilt für Lesen, Schreiben, Löschen,
  Zählen, Suchen und Sortieren ebenso wie für die Warteschlange der Aufträge, die Ausgangsnachrichten, das Audit, das
  Löschprotokoll und den Tresor. Eine Abfrage ohne den Mandanten gibt es nicht, auch keine für Wartungszwecke.
- **Ein fremdes Objekt gilt als nicht vorhanden.** Liegt das Objekt in einem anderen Mandanten, liefert der Adapter
  dasselbe Ergebnis und denselben Fehler wie bei einem Objekt, das es nicht gibt: Der Fehler nennt nicht, dass es
  existiert, und der Versionsvergleich zeigt ihn nicht.
- **Eindeutigkeit gilt je Mandant.** Ein eindeutiges Feld (Ergänzung am Feld) verletzt die Eindeutigkeit nur innerhalb
  seines Mandanten. Zwei Mandanten dürfen denselben Wert tragen, und der Adapter meldet dafür keinen
  Eindeutigkeitsfehler. Prüfen Sie das in der Datenbank mit einem Index, der `tenant_id` einschließt, nicht nur im
  Code.
- **Relationen verbinden nur Objekte desselben Mandanten.** Eine Relation zwischen Objekten zweier Mandanten ist ein
  Fehler.
- **Ereignisse tragen die Mandantenkennung.** Die Änderungsereignisse heißen `ObjectChanged.v2` und
  `RelationChanged.v2`. Ihr Pflichtfeld `tenantId` nennt den Mandanten des Ereignisses; wo der Transport Header kennt,
  steht die Kennung zusätzlich als Header. Der Nachrichtenschlüssel bleibt die Objektkennung (bei einer Relation die
  Kennung ihres Ausgangsobjekts). Ein Messaging-Adapter gibt `tenantId` unverändert weiter, setzt es nie selbst und
  lässt es nie weg. Ihr Adapter schreibt und liest nur die Version `.v2`.
- **Ereignisse folgen der Kompatibilitätsregel.** Ein Verbraucher liest die Felder, die er kennt, und ignoriert
  unbekannte; neue Felder einer Version sind immer optional. Dass `tenantId` Pflicht ist, gilt für jeden Verbraucher:
  Ein Ereignis ohne dieses Feld weist er ab, statt einen Mandanten zu raten.
- **Audit, Absicherung, Schlüssel und Tresor je Mandant.** Die Kette des Audits, ihre Absicherung, der Schlüssel, der
  die Absicherung signiert (und der Schlüssel, der sie prüft), die Schlüssel der Pseudonymisierung und der Tresor
  gehören zu genau einem Mandanten; ein Adapter für diese Ports führt sie getrennt. Die Absicherung eines Mandanten
  wird nie mit dem Schlüssel eines anderen signiert oder geprüft. Das Anhängen an die Kette serialisiert nur
  innerhalb eines Mandanten.
- **Kein Verschieben zwischen Mandanten.** Es gibt keinen Port, der ein Objekt aus einem Mandanten in einen anderen
  bringt, und Ihr Adapter bietet keinen Weg dafür.

### 6.2 Die Isolations-Fixtures des Testkits

Das Testkit führt je Port Fälle aus, die die Trennung prüfen. Jeder Fall legt Daten in zwei Mandanten A und B an und
ruft den Port mit dem Kontext von A auf. Er erwartet, dass der Zugriff über die Mandantengrenze nichts liefert, nichts
ändert und nichts verrät:

| Prüfung | Erwartung |
|---|---|
| Lesen und Suchen mit dem Kontext von A | Das Ergebnis enthält kein Objekt von B; ein Objekt von B gilt als nicht vorhanden |
| Ändern und Löschen eines Objekts von B mit dem Kontext von A | Der Aufruf scheitert wie bei einem fehlenden Objekt; B bleibt unverändert |
| Eindeutiges Feld mit gleichem Wert in A und B | Beide Objekte lassen sich anlegen; ein zweites Objekt in A mit demselben Wert scheitert |
| Relation von einem Objekt in A zu einem Objekt in B | Der Aufruf scheitert; es entsteht keine Relation |
| Aufträge, Ausgangsnachrichten, Audit, Absicherung des Audits, Löschprotokoll, Tresor | Ein Aufruf mit dem Kontext von A sieht und ändert keinen Eintrag von B |
| Ereignis mit der `tenantId` von A | Die Nachricht trägt `tenantId` von A unverändert; ohne dieses Feld wird sie abgewiesen |

Ein Adapter besteht erst, wenn auch diese Fälle bestehen; ein Port ohne Isolations-Fall ist ein Fehler Ihres
Prüfaufbaus. Für die Szenarien der Driving Adapter gilt dasselbe mit zwei Mandanten: Ein fehlender oder mehrdeutiger
Kontext darf nicht zu einem Aufruf des Ports führen.

### 6.3 Der Fehler, der kaum auffällt

Die häufigste Lücke ist eine einzelne Abfrage, die den Mandanten vergisst, etwa eine Suche über einen Index ohne
`tenant_id`. Sie liefert mit einem Mandanten korrekte Ergebnisse und fällt erst mit zwei Mandanten auf. Prüfen Sie
deshalb jeden Zugriff Ihres Adapters, nicht nur die Standardwege, und ergänzen Sie die Fälle des Testkits um die Pfade
Ihres Adapters, die das Testkit nicht kennt, etwa eigene Hilfsabfragen.

## 7. Typische Fehler und Fehlerbilder

| Fehlerbild | Ursache | Abhilfe |
|---|---|---|
| Der Start endet mit `TRANSACTION_ADAPTER_NOT_CONFIGURED`; die Datenhaltung bleibt unverändert | Es ist keine Implementierung des Ports `UnitOfWork` angebunden | Adapter für `UnitOfWork` in der Komposition anbinden (Abschnitt 3.5) |
| Der Start endet mit `PORT_NOT_CONFIGURED` | Ein erforderlicher Port hat keinen Adapter, oder ein Modul stammt aus einer anderen Version als die übrigen | Adapter für den genannten Port anbinden; alle Artefakte aus demselben Release über das BOM beziehen |
| Ein Vertragsfall des Testkits schlägt fehl | Der Adapter verletzt den Vertrag: Fehler-, Transaktions- oder Idempotenzsemantik, Rollback eines Teils oder ein falscher Fehlercode | Bericht lesen, Port und Fall im Adapter korrigieren, den Lauf wiederholen |
| Der Start endet mit `TYPE_REGISTRATION_INVALID` | Eine Typdeklaration ist ungültig | Typmodul korrigieren, neu bauen |
| Ein Isolations-Fall des Testkits schlägt fehl | Eine Abfrage oder Mutation Ihres Adapters berücksichtigt den Mandanten nicht, oder ein Index ist nicht je Mandant eindeutig | Den Zugriff ergänzen, der im Bericht genannt wird; `tenant_id` in Index und Bedingung aufnehmen; den Lauf wiederholen (Abschnitt 6.3) |
| Ein Aufruf wird mit `TENANT_CONTEXT_MISSING` oder `TENANT_CONTEXT_AMBIGUOUS` abgewiesen | Der Driving Adapter hat den Kontext nicht gesetzt oder zwei verschiedene Mandanten genannt | Quelle des Kontexts im Driving Adapter prüfen (Abschnitt 4, Schritt 5) |
| Ein Consumer weist ein Ereignis mit `TENANT_CONTEXT_MISSING` ab | Dem Ereignis fehlt `tenantId`: ein Messaging-Adapter hat das Feld verworfen, oder die Nachricht stammt nicht aus der Version `.v2` | Weitergabe im Messaging-Adapter prüfen; nur `ObjectChanged.v2` und `RelationChanged.v2` schreiben und lesen |

## 8. Weiterlesen

- [Eine Anwendung aus dem Framework zusammensetzen](komposition.md): die Ports anbinden, den Start prüfen und mehrere
  Mandanten in einer Installation betreiben.
- [TLS-Verbindungen betreiben](betrieb-transportabsicherung.md): das TLS-Profil, nach dem Sie die Verbindungen Ihres
  Adapters zu Datenhaltung, Broker und Zielsystemen ausrichten.

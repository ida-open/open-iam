# Einen eigenen Adapter schreiben

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/specification.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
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
| Eine andere Workflow-Engine | Driven Adapter für `ProcessExecution` und im selben Artefakt ein Worker als Driving Adapter von `ProcessStepPort` |
| Eigenes Zielsystem für die Konten der Identitäten | Driven Adapter für `ProvisioningTarget` |
| Eigenes Zielsystem einer anderen [Fachdomäne](ueberblick.md#provisionierung-für-jede-fachdomäne) | Connector: Driven Adapter für `TargetConnector` |
| Eigener Secret-Speicher, Telemetrie-Export, Schlüsselbestand des Audits | Driven Adapter für `SecretProvider`, `ObservabilityPort`, `AuditKeyProvider` |
| Schlüssel für Zuordnungen, Cursor und Pseudonyme, Zuteilung der Systemrolle | Driven Adapter für `LookupKeyProvider`, `CursorKeyProvider`, `PseudonymKeyProvider`, `SystemRoleProvider` |
| Eine eigene führende Quelle statt CSV oder SAP SuccessFactors | Driven Adapter für `IdentitySource` |
| Eine eigene Policy | Umsetzung von `PolicyPort`; was dann fehlt: [Eigene Policy](autorisierung-einrichten.md#eine-eigene-policy-einsetzen) |
| Ein eigener Transport (REST, gRPC, Consumer, Worker) | [Driving Adapter](#einen-driving-adapter-schreiben) |

Für `SecretProvider`, `AuditKeyProvider`, `LookupKeyProvider`, `CursorKeyProvider`, `PseudonymKeyProvider` und
`SystemRoleProvider` liefert das Framework keinen Adapter. Verlangt Ihre Komposition einen dieser Ports, schreiben Sie
ihn ([Besonderheiten je Port](#nachschlagen-besonderheiten-je-port)).

Ein Adapter ist **austauschbar**: Kern und IAM-Module bleiben unverändert, auch für die Mandanten. Dieselben Typmodule
und Regelpakete laufen mit Ihrem Adapter wie mit dem mitgelieferten, wenn er die Vertragsfälle besteht und Sie
selbst sichern, was die Fälle nicht prüfen: das Schema und das DDL eines
[Datenbankprodukts](#ein-anderes-datenbankprodukt-anbinden) und dass ein eigener Ablageort außerhalb der Datenhaltung
liegt.

## Port, Modul und Vertrag finden

1. Suchen Sie den Port in [Ports und Module](#nachschlagen-ports-und-module).
2. Lesen Sie den Vertrag: Vorbedingungen, Nachbedingungen, Fehler, Transaktions- und Idempotenzsemantik,
   Mandantenkontext. Er steht in der Dokumentation der öffentlichen API (sie nennt je Port Art, Modul und Vertrag) und
   in den Vertragsfällen. Klären Sie fünf Fragen:

   | Frage | Beispiel |
   |---|---|
   | Was gilt davor und danach? | Ein Objekt trägt nach dem Speichern die nächste Version |
   | Welche Fehler mit welchem Code? | `OBJECT_VERSION_CONFLICT`, `UNIQUENESS_VIOLATED`, `OBJECT_REFERENCED` |
   | Welche Transaktionssemantik? | Alles, was der Anwendungsfall in der Transaktion tut, oder nichts |
   | Welche Idempotenz? | Wiederholte Zustellung ohne doppelte Wirkung |
   | Was gilt für den Mandanten? | Jeder Aufruf trägt den Kontext; der Adapter wirkt nur darin |

3. Ändert sich ein Port inkompatibel, hebt das Framework seine Version mit ausdrücklicher Entscheidung; binden Sie sich
   an eine veröffentlichte Version.

**Grenzen:** Nutzen Sie nur öffentliche APIs; Kenntnis des Quelltexts brauchen Sie nicht. Einen Port, den Sie nur über
ein internes Paket erreichen, weist das Framework im Release ab.

## Einen Driven Adapter schreiben

**Anlass:** Ihre Technik weicht von den mitgelieferten Adaptern ab, oder für den Port gibt es keinen.

**Voraussetzungen:** Sie kennen [Port, Modul und Vertrag](#port-modul-und-vertrag-finden).

**Schritte:**

1. Legen Sie je Technik ein Artefakt an, das nur von den Ports und Ihrer Technik abhängt; Kern und IAM-Module hängen nie
   von Ihrem Adapter ab. Binden Sie die Artefakte über die BOMs ein
   ([Bausteine einbinden](komposition.md#bausteine-auswählen-und-einbinden)).
2. Bilden Sie nur **technische Effekte und Abbildungen** ab (speichern, versenden, lesen, übersetzen). Fachliche
   Entscheidungen gehören in Regelpakete und Typmodule.
3. Beziehen Sie Zugangsdaten über den Port der Secret-Verwaltung, nie aus Quelltext oder Repository.
4. Richten Sie Ihre Verbindungen zu Datenhaltung, Broker und Zielsystemen selbst nach dem
   [TLS-Profil](betrieb-transportabsicherung.md) aus; die Parameter übergibt das Framework nur den mitgelieferten
   Adaptern.
5. Melden Sie die Fehler des Vertrags mit seinem Code, ohne mehr Angaben als vorgesehen. Berechtigungen prüft Ihr
   Adapter nicht; das tut der Anwendungsfall, bevor er ihn zum Schreiben ruft.
6. Implementieren Sie für verlangte Ports, Prüfungen oder Worker die betreffenden Methoden von
   `InitializationParticipant` aus `blf-api`. Die Komposition bindet den Teilnehmer und seine Abhängigkeiten
   ausdrücklich vor ihrem Aufruf von `FrameworkLifecycle.initialize`. Für die Teilnahme am Lebenszyklus bietet
   das Testkit `LifecycleScenarios.runWithParticipants` mit einem frischen `LifecycleParticipationSubject` je Fall.
   [Aufbau der Fixture](../developer/bauen-und-testen.md#tests).
7. Beachten Sie die [Besonderheiten je Port](#nachschlagen-besonderheiten-je-port).
8. [Halten Sie den Mandanten getrennt](#den-mandanten-im-adapter-getrennt-halten).
9. [Weisen Sie die Konformität nach](#den-adapter-mit-dem-testkit-nachweisen).

**Transaktion:** Der Adapter für `UnitOfWork` ist allein die Transaktionsklammer: Er schreibt alles fest, was der
Anwendungsfall in ihr tut, oder nichts, und prüft weder Berechtigung noch Version, Schema oder Regeln. Er wiederholt
nichts selbst, sondern meldet Konflikt (`CONFLICT`), Ausfall (`UNAVAILABLE`) oder unbekannten Ausgang des Commits
(`OUTCOME_UNKNOWN`). Ihre Speicher sperren, vergleichen beim Schreiben die erwartete Version und melden verletzte
Eindeutigkeit, Referenzen und Kardinalität mit ihrem Code; alle gehören zum selben Adapter wie die `UnitOfWork`. Ein
gescheiterter Commit erzeugt keine bestätigte Nachricht. Der Versand beginnt erst nach dem Commit und darf Duplikate
erzeugen.

**Modulbindung:** Bieten Sie mit Ihrer `UnitOfWork` einen `ModuleUseStore` derselben Installation an
([SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 2 i)). Binden Sie alle
Artefakte gemeinsam mit `bind`. Vor der Arbeit schützt `protect` auch im Mandantenraum alle Namen bis Commit oder
Rollback. Eine verlorene oder geschlossene Bindung bleibt ungültig. Eine neue Initialisierung braucht eine neue Bindung.
`tryExclude` versucht im Installationsraum den sofortigen Ausschluss. Nur bei Erfolg darf dieselbe Transaktion mit
`provenEmpty` den Leerstand aller belegten Layouts prüfen. Bei unbekannter Herkunft bleibt das Modul eingetragen.

`PostgresModuleUseStore` erhält eine Quelle frischer physischer Verbindungen mit Autocommit ohne Wiederverbindung.
Planen Sie für jede nichtleere Bindung eine weitere Sitzung außerhalb des Arbeitsvorrats ein. Schließen Sie die Bindung
nach Ende der Arbeit. Bei leerem Bestand an Modulen braucht der Adapter keine zusätzliche Sitzung.

Prüfen Sie Ihren Adapter mit `ModuleUseContract.run` und dem Aufbau `ModuleUseSubject` aus `blf-testing`.
Stellen Sie dafür zwei unabhängige Transaktionsklammern für dieselbe Datenbank und den gemeinsamen Adapter bereit.
Ein Modul hat leere nachgewiesene Tabellen, das andere bleibt leer, wenn `occupy` beim ersten Daten einfügt.
`forgetProof` entfernt danach den Nachweis. Der Fall `PERS-CT-30` prüft auch den Verlust einer geschlossenen
Bindung gegenüber der neuen Bindung eines Replikats.

**Erfolg:** Der Adapter [besteht die Vertragsfälle](#den-adapter-mit-dem-testkit-nachweisen), und die Initialisierung
mit ihm gelingt.

**Wenn es scheitert:** [Fehlerbilder](#nachschlagen-fehlerbilder).

**Grenzen:** Ein Driven Adapter prüft keine Berechtigung und trifft keine fachliche Entscheidung.

## Ein anderes Datenbankprodukt anbinden

**Voraussetzungen:** alle Ports der Persistenz, auch `RecordStore`, `TenantRegistry`, `PseudonymVault` und
`PolicyDataSource` (Lesesicht der ausgelieferten Policy mit Indizes auf Quelle und Ziel jeder Relation). Die
Vertragsfälle prüfen auch, dass gleichzeitige Änderungen keine Vier-Augen-Regel und keine Prüfung auf eigene Vorteile
umgehen.

1. Setzen Sie die Ports einschließlich der Verträge zu `UNIQUENESS_VIOLATED` und `OBJECT_REFERENCED` um.
   Der **Dialekt** gehört zu Ihrem Adapter. Leiten Sie den Fehlercode eines Fremdschlüssels
   aus der Operation ab. Löschen einer referenzierten Zeile ist `OBJECT_REFERENCED` (im
   `RecordStore` `RecordViolation`), Schreiben einer Zeile mit fehlendem Ziel `RELATION_INVALID` bzw. `RecordViolation`.
   Der mitgelieferte Adapter behandelt deshalb die SQLSTATE `23001` und `23503` gleich: Ein ohne `ON DELETE RESTRICT`
   angelegter Fremdschlüssel weist das Löschen mit `23503` statt `23001` ab. Für den `RecordStore`, der die Datensätze
   der Module ohne Typbezug führt, gilt:
   - Er liest die Tabellen als **Schemaressourcen der Module** aus dem Classpath
     (`META-INF/open-iam/schema/<Artefaktname>.yaml`), ohne eine Klasse eines Moduls zu laden, und bedient allein die
     darin deklarierten Tabellen, nicht die Tabellen Ihrer übrigen Speicher.
   - Er setzt `tenant_id` selbst; Tabellen mit dem Präfix `blf_installation_` haben keinen Mandanten.
   - Er sperrt und vergleicht nach [SPEC-446 Nr. 3](../../spec/specification.md#spec-446--datensätze-und-recordstore).
     `get` mit Sperre hält auch einen unbelegten Schlüssel bis zum Transaktionsende. Eine wartende ausschließliche
     Sperre hat Vorrang vor späteren geteilten Anforderungen. Bereits geteilte Halter können die Sperre erneut nehmen.
   - `insert` meldet einen belegten Primärschlüssel als `RecordViolation` mit `primary_key`. `insertIfAbsent` liefert
     dafür `false`. Für konkurrierende Neuanlagen desselben Schlüssels kann der zweite Versuch `CONFLICT` liefern.
     `eraseTenant` löscht in Abhängigkeitsreihenfolge höchstens `limit` Datensätze des Mandanten.
   - Die API verwendet `RecordValue` für Felder, Schlüssel, Gleichheitsfilter, Grenzen und Cursor. Binden Sie die
     acht in SPEC-446 deklarierten Wertarten an die entsprechenden Typen Ihres Datenbankprodukts. Die Fälle von
     `record-store` laufen auf den Probetabellen der Ressource
     `io/github/pt9912/openiam/blf/testing/record-probe.yaml` aus `blf-testing`: zusammengesetzte Schlüssel, Schlüssel
     allein aus `tenant_id`, `uuid`, `datetime`, `json` mit Gleichheitsindex, Längengrenze, `decimal`, `date` und
     `boolean`. Bei einem Schlüssel allein aus `tenant_id` ist `key` die leere Liste, und der Mandant hat höchstens
     einen Datensatz, auch in `find` ohne Index. Legen Sie diese Tabellen in Ihrer Testumgebung an. Eigene
     Implementierungen und Aufrufer mit expliziten lesenden `TypedValue`-Typen stellen auf `RecordValue` um.
     Bauen Sie alle Aufrufer neu, die gegen die frühere JVM-Signatur von `Bound` kompiliert wurden.
     Schlüssel vom Typ `List<TypedValue>` können Sie in Kotlin weiter übergeben.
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

Die Schemadatei und die Modulressourcen verwenden das neutrale
[Schemaformat](../../spec/specification.md#spec-470--schemaformat-der-schemadatei) `1.0`. Die Skripte
Ihres Datenbankprodukts erzeugen Sie daraus selbst. Die PostgreSQL-CHECK-Ausdrücke erzeugt der Adapter. Ein Adapter für
ein anderes Datenbankprodukt verwendet dieselben Modulressourcen und erzeugt die Ausdrücke für seinen eigenen
Dialekt.

**Die Lesesicht der Policy** (`PolicyDataSource`): `view` bildet die Sicht in der übergebenen Transaktion, sie gilt nur
in ihr und liest allein den genannten Bereich, einen Mandanten oder die Installation; die Sicht der Installation führt
weder Objekte noch Beziehungen. Eine unbekannte oder fremde Kennung liefert nichts, Seiten sind aufsteigend und ohne
Lücke und Doppelte. Unbestimmte berechnete Werte stehen als unbestimmt, pseudonymisierte Attribute nur als Form, nie
als fehlend oder Klartext. Eine Beziehung ist als ruhend gekennzeichnet, wenn die übergebene Quelle der ruhenden
Beziehungen sie so nennt; ohne Quelle ist keine ruhend. Nach einem Commit sieht eine neue Sicht die Änderung.

`equalityForms(typeId, objectId, attributeId)` ist Pflicht: Sie liefert die gespeicherten Gleichheitsformen des
Werts, aufsteigend nach der Schlüsselkennung, nie Klartext. Leer ist sie für ein unbekanntes oder fremdes Objekt, ein
Attribut ohne Pseudonymisierung, ein rückführbar pseudonymisiertes Attribut und ein Attribut ohne Wert. Der Adapter
filtert nicht nach vernichteten Schlüsseln; das tut die Basis vor der Auswertung. Der Vertragsfall `PDS-CT-06` prüft
diese Randformen. Wer eine vorgesehene Änderung (`PlannedObjectChange`) selbst bildet, nennt in `afterEqualityForms`
je gesetztem pseudonymisierten Attribut die Formen des neuen Werts; fehlt ein Eintrag, ist ein Vergleich über das
Attribut nach der Änderung offen: Eine Erlaubnis bleibt möglich, und ein möglicher Vorteil zu eigenen Gunsten wird
abgewiesen.

`valueEqualityForms(typeId, objectId, attributeId, form)` ist ebenfalls Pflicht: Sie liefert die Gleichheitsformen, die
der Objektspeicher für dieses Objekt und Attribut unter `form` führt, aufsteigend nach der Schlüsselkennung, auch wenn
das Objekt inzwischen einen anderen Wert trägt. Zwei Antworten ohne Formen haben verschiedene Bedeutung:

- **leere Liste:** Das Objekt besteht, unter `form` ist aber nichts abgelegt, etwa bei einer nie gesetzten Form oder
  einem Attribut ohne Pseudonymisierung.
- **`null`:** Im Mandanten der Sicht besteht kein Objekt dieses Typs mit dieser Kennung. Das gilt auch für ein Objekt
  eines anderen Mandanten und für die Sicht der Installation.

Lesen Sie in der Transaktion der Sicht, damit deren eigene Schreibvorgänge zählen, und filtern Sie nicht nach
vernichteten Schlüsseln. Der Vertragsfall `PDS-CT-07` prüft Versionen, Mandanten, Entfernen eines Schlüssels und
Löschen.

**Gleichheitsformen im Objektspeicher:** `insert` und `update` erhalten in `equalityForms` je stabil pseudonymisiertem
Attribut die Formen des neuen Werts, je Schlüssel eine. Der Speicher führt sie zweimal:

- **geltender Stand:** Die genannten Formen ersetzen die bisherigen, eine leere Liste entfernt sie. Darauf beruhen
  Auswahl und Eindeutigkeit.
- **je Wert:** Dieselben Formen stehen zusätzlich unter der Form, die der übergebene Datensatz für das Attribut trägt.
  Eine spätere Änderung ergänzt hier nur; sie entfernt nichts und ändert keine vorhandene Form.

Nennt `equalityForms` Formen zu einem Attribut, das der Datensatz nicht als Form trägt, werfen Sie eine Ausnahme ohne
Fehlercode, bevor Sie auf die Datenhaltung zugreifen, auch bei veralteter Version. Ob die Form des Datensatzes unter den
genannten ist, prüfen Sie nicht; das stellt der Aufrufer sicher.

`delete` und `eraseTenant` entfernen beide Ablagen. `removeForms` wählt nach dem Schlüssel der einzelnen Form, zählt
beide Ablagen gemeinsam gegen `limit` und nennt erst dann 0, wenn beide keine Form des Schlüssels mehr führen. Die
Fälle `PERS-CT-01`, `PERS-CT-04`, `PERS-CT-21`, `PERS-CT-22`, `ISO-02` und `ISO-03` prüfen das über diese Zahl.

In `PERS-CT-04` muss der Speicher ein Objekt mit noch vorhandener ein- oder ausgehender Relation mit
`OBJECT_REFERENCED` stehen lassen. Beim Anlegen einer Relation müssen Quelle und Ziel mit ihrem deklarierten Typ im
Mandanten bestehen, andernfalls meldet der Relationsspeicher `RELATION_INVALID`.

**Erfolg:** Die Vertragsfälle mit den Kennungen `unit-of-work`, `counter-store`, `object-store`, `relation-store`,
`outbox-store`, `recalculation-store`, `audit-log`, `audit-chain-store`, `command-store`, `record-store` und
`policy-data-source` bestehen.

**Wenn es scheitert:** Der Bericht nennt Fall, Adapter und Ergebnis.

## Den Mandanten im Adapter getrennt halten

**Wann:** immer, Driving wie Driven. Ein Fehler zeigt einem Mandanten Daten eines anderen.

**Voraussetzungen:** Ihre Testdaten führen mindestens zwei Mandanten.

**Schritte:**

1. Lesen Sie den Mandanten nur aus dem Aufruf, nie aus globalem Zustand, Thread-Kontext oder geteiltem Cache.
2. Beschränken Sie **jede** Abfrage und Mutation darauf: Lesen, Schreiben, Löschen, Zählen, Suchen, Sortieren,
   Auftragswarteschlange, Outbox, Audit, Löschprotokoll, Tresor. Keine Abfrage ohne Mandanten, auch nicht für Wartung.
3. Ein fremdes Objekt gilt als nicht vorhanden: dasselbe Ergebnis und derselbe Fehler, auch beim Versionsvergleich.
4. Eindeutigkeit gilt je Mandant: Prüfen Sie sie mit einem Datenbankindex, der `tenant_id` einschließt.
5. Verbinden Sie mit Relationen nur Objekte desselben Mandanten; es gibt keinen Weg, ein Objekt zu verschieben.
6. Ereignisse: Jedes trägt `tenantId` (zusätzlich als Header, wo möglich). Den Nachrichtenschlüssel nennt der
   [Ereignisvertrag](betrieb-messaging.md#nachschlagen-ereignistypen). Ein Messaging-Adapter gibt Schlüssel, Header und
   Inhalt unverändert weiter, setzt `tenantId` nie selbst und lässt es nie weg. Verbraucher lesen bekannte Felder,
   ignorieren unbekannte (neue Felder sind optional) und weisen ein Ereignis ohne `tenantId` ab.
7. Führen Sie Audit-Kette, Absicherung, Signatur- und Prüfschlüssel, Pseudonymisierungsschlüssel und Tresor je Mandant;
   nie mit dem Schlüssel eines anderen signieren oder prüfen; serialisiert wird nur innerhalb eines Mandanten.

**Erfolg:** Die [Isolationsfälle](#nachschlagen-isolationsfälle) Ihres Ports bestehen.

**Wenn es scheitert:** Der typische Fehler ist eine einzelne Abfrage ohne `tenant_id`. Er fällt erst mit zwei Mandanten
auf. Prüfen Sie jeden Zugriffsweg.

**Grenzen:** Hilfsabfragen, die allein Ihr Adapter hat, kennt das Testkit nicht; ergänzen Sie dafür eigene Fälle.

## Den Adapter mit dem Testkit nachweisen

**Voraussetzungen:** eine Testinstanz, die Ihr Adapter braucht (Datenbank, Broker, Zielsystem). Für Messaging: ein
Broker mit drei Knoten, geeignete und je Einstellung verletzende Ziele, eine Identität ohne Leserecht und das Anhalten
und Entfernen einzelner Knoten.

1. Binden Sie das [Testkit für Ihren Port](#nachschlagen-ports-und-module) als Testabhängigkeit ein. Die Fälle zu
   `blf-api` liegen in `blf-testing`, die Fälle zu `open-iam-api` in `open-iam-testing`. Ihr Adapter braucht das
   Testkit zur Laufzeit nicht.
2. Rufen Sie je Port den Einstieg seiner öffentlichen API auf und übergeben Sie: Adapter oder Fabrik; Mittel, den
   Ausgangszustand herzustellen und zu lesen, für mindestens zwei Mandanten; die Testinstanz; für Fehler- und
   Idempotenzfälle die angebotene Fehlerinjektion. Für `outbox-store` gehören dazu die Mittel `OutboxRows`: die Zeilen
   lesen, erfahren, ob eine Zeile ihren Nutzinhalt noch führt, und eine Zeile ohne gültiges `CauseSet` schreiben.
   Lassen Sie `ContractTiming.clock` gegen Ihren Adapter auf der Wanduhr (`ContractClock.wall()`, der Vorgabewert).
   `ManualContractClock` ist für Testdoubles, deren Warten über dieselbe Uhr geht; ein echter Adapter wartet auf der
   Wanduhr.
   Für Prozessfälle braucht `ProcessEngineFixture` sowohl `restart()` für Engine und Worker als auch
   `setReachable(Boolean)` für den simulierten Ausfall. Stellt Ihre Fixture eine Testinstanz, können Sie
   `ContractEnvironment` mit `reachable(): Boolean` umsetzen. Die Aufbauten für Broker, Prozess-Engine,
   Empfänger, Quelle, Ziel, Verwahrung, Rollenquelle und Archiv reichen die Probe ihrer Fixture durch.
   Prüfen Sie direkt an der Testinstanz, ob sie erreichbar ist. Die Probe läuft vor dem Fall und danach
   vor dem Schließen des Aufbaus. Einen absichtlich ausgelösten Ausfall hebt der Fall zuvor auf.
3. Rufen Sie auf dem zurückgegebenen `ContractReport` die Methode `assertPassed()` auf. Sie lässt Ihren Test bei
   jedem gescheiterten oder nicht beobachtbaren Fall fehlschlagen. Jeder Fall legt Ausgangszustand, Aufruf und
   Ergebnis fest (Antwort oder Fehler, Zustand, Audit, Outbox, gegebenenfalls Wiederholung). Technische Kennungen
   und Uhrzeiten werden normalisiert verglichen.

Ist die Probe vor dem Fall negativ oder wirft sie, entfällt die Ausführung und der Fall erhält `ERROR`.
Dasselbe Ergebnis hat eine gescheiterte Nachprobe bei sonst erfolgreichem Fall. Eine Vertragsverletzung
bleibt dabei `FAIL` mit Hinweis auf die Testinstanz. Unerwartete Ausnahmen des Adapters, auch
`IOException`, ergeben `FAIL` mit Klasse und Meldung. Die übrigen Anzeigen für `ERROR` sind
`TransactionFailed` mit `UNAVAILABLE` oder `OUTCOME_UNKNOWN`, Ausnahmen aus Fabrik oder Mitteln und
abgelaufene Fristen. Bei einem Ausfallaufruf für gewöhnliche Ausnahmen ergibt ein `java.lang.Error`
ebenfalls `ERROR`. Nicht ausführbare und ganz geprüfte Fälle führen keinen Teilvermerk.

Für `target-connector` nennt der Bericht zu einer Ausnahme nie ihre Meldung, sondern Klasse und Stelle, auch bei
Fabrik, Mitteln und Schließen des Aufbaus: [Besonderheiten von `TargetConnector`](#nachschlagen-besonderheiten-je-port).

**Erfolg:** Alle Fälle bestehen, auch die [Isolationsfälle](#nachschlagen-isolationsfälle). Ein Port ohne Fall oder ohne
Isolations-Fall ist ein Fehler Ihres Prüfaufbaus. Der mitgelieferte Adapter besteht dieselben Fälle.

**Wenn es scheitert:** Der Bericht nennt Fall, Adapter und Ergebnis. Beheben Sie und wiederholen Sie. Erst dann kommt
der Adapter in eine Komposition.

### Beispiel für einen Secret-Speicher

Die öffentliche Fabrik übergibt je Fall eine frische Umsetzung von `SecretProvider` und die dazugehörige
`SecretVault` der Fixture. Im folgenden Test stellt `neuerTestaufbau()` Ihren Provider und den mit ihm verbundenen
Tresor auf. Der Vertrag liest Werte, beobachtet einen Wechsel und prüft das Verhalten bei einem Ausfall.

```kotlin
import io.github.pt9912.openiam.blf.testing.SecretProviderContract
import io.github.pt9912.openiam.blf.testing.SecretProviderSubject
import org.junit.jupiter.api.Test

class TresorVertrag {
    @Test
    fun vertragsfaelle() {
        SecretProviderContract.run("mein-tresor") {
            val (provider, tresor) = neuerTestaufbau()
            SecretProviderSubject(provider, tresor)
        }.assertPassed()
    }
}
```

### Audit-Ketten nachweisen

Ein `AuditEventDraft` trägt `tenantId` für die Kette eines Mandanten oder `installationId` für die Kette der
Installation. Beim Lesen kann die Mandantenkennung deshalb fehlen. Der bisherige vollständige
Mandantenkonstruktor bleibt für Java-Aufrufe verfügbar. Die Audit-Vertragsfälle lesen beide Ketten getrennt.
Die Feldgruppen `lifecycle`, `policyChange` und `tenantChange` tragen die zugehörigen fachlichen Angaben.
Lebenszyklusgründe und Kalendertage bleiben einzeln darstellbar. Die Felder `evaluations` und `decisionId` nennen
Auswertungen und Entscheidungskennungen. `allowlistChange`, `ruleApproval`, `archiveChange`, `messagingChange`,
`chainMaintenance`, `rejectionSummary` und `confirmation` tragen die Angaben ihrer jeweiligen Audit-Aktion.
Mandantenereignisse können außerdem Organisations-, Zeitzonen- und Principal-Angaben, Rückführung,
Pseudonymisierungslauf, rechterelevante Kennungen und Verweisentfernung typisiert führen. Die Verweisentfernung
erwartet die vom Aufrufer gebildeten Suchwerte. Beim Start zählt sie die genannten, beim Abschluss die entfernten
Referenzen. Technische Rückführungen nennen den Provisionierungsworker oder den Migrationslauf als Systemakteur.
Quellen- und Zielfelder ergänzen Änderungen aus Quellenläufen, Laufzustände, Bestandsaufnahme,
Zieleinstellungen und ihre Änderungen, Betreiberbindungen und Kontofreigaben. Die Bestandsaufnahme übernimmt
die 32 Bytes eines abgeleiteten Suchwerts für ein Konto. Den Suchwert bildet der Produzent. Bindungsänderungen
nennen die Kennungen und Eindeutigkeitserklärungen.
Der vorhandene `ChainedAuditWriter` bildet die Hashes der bisherigen Mandantenereignisse. Installationsereignisse
und Feldgruppen ohne kanonische Kodierung weist er vor dem Hashen und vor dem ersten Anhängen eines Stapels ab.

### Hintergrundarbeit der Installation nachweisen

Die Fälle von `BackgroundWorkScenarios` prüfen die Arbeit, die `ownedWork` des Aufbaus nennt. Führt der Adapter
`ISSUER_REJECTION_SUMMARY`, stellt seine `IssuerRejectionSummaryFixture` fällige Zählerzeilen im Bestand der
Installation her und liest fällige und bearbeitete Kennungen. Diese Fälle beginnen ohne vorbereitete Mandanten.
`groupSize` gibt für diese Arbeit den konfigurierten `EVENT_CAUSES_CLEANUP_BATCH_SIZE` an. Der Port bearbeitet
sie mit `WorkScope.Installation` und weist `Tenant` und `AllTenants` mit `SCHEMA_VALIDATION_FAILED` ab.

### Rollen und Zugriffe nachweisen

Binden Sie `open-iam-testing` als Testabhängigkeit ein. Die Fälle von `RoleCatalogContract`,
`RoleAssignmentContract`, `AccessOfferContract` und `AccessGrantContract` erwarten je Fall einen frischen Aufbau mit
`AccessFixture`. Über `forTenant(tenantId)` wählen Sie die Mittel für den zweiten Mandanten. `auditEvents()` liefert
Audit in Kettenreihenfolge und `outbox()` die ungesendeten Zeilen. Der physische Stand der Datensätze und ihrer
Relationen bleibt auch zwischen Fälligkeit und Worker-Aufruf lesbar.

Für `RoleCatalogSubject` liefern Sie den `IamBackgroundWorkPort` desselben Adapters. Der Rollenfall liest
`pendingRoleRecalculationJobs()` im ausgewählten Mandanten und verarbeitet dort `ROLE_RECALCULATION`. Jede
`RoleRecalculationJobView` enthält `roleId` und `causes`. Geben Sie je ausstehendem Auftrag einen Listeneintrag
zurück. Auch gleiche Einträge bleiben erhalten. Der Leseaufruf ändert den Zustand nicht.

Halten Sie die Worker während des Aufbaus und der Beobachtungen an. Der Fall setzt die Uhr mit `setNow(at)` und führt
fällige Übergänge über den mitgelieferten `IamBackgroundWorkPort` desselben Adapters aus. Die Grant-Fälle richten
`relation.delete` mit `allow(actor, action, on)` und `ResourceRef.Relation(sourceId, relationTypeId, targetId)` ein.
Die Kontexte dieser Aufrufe enthalten die Aktion nicht in `permissions`.

### Modulverträge der Rechteprüfung prüfen

Die öffentlichen Modulverträge stehen in `blf-api`. In `blf-testing` rufen Sie beim jeweiligen Einstieg
`run(adapterId, factory)` auf. Die Fabrik liefert für jeden Fall einen frischen Aufbau mit den Mandanten
`ContractTenants.A` und `ContractTenants.B`, der Umsetzung, ihrer `UnitOfWork` und den Mitteln für den Fallaufbau.
Der Bericht nennt Ihre Umsetzung als `adapterId`. Rufen Sie `assertPassed()` auf, damit ein fehlgeschlagener Fall
den Testlauf fehlschlagen lässt.

| Modulvertrag | Einstieg in `blf-testing` | Kennung im Bericht | Fälle |
|---|---|---|---|
| RightsChangeGuard | `RightsChangeGuardContract` | `rights-change-guard` | `ISO-01`, `RCG-CT-01` |
| PolicyModelCompiler | `PolicyModelCompilerContract` | `policy-model-compiler` | `ISO-01` |
| CalculatedValuePreview | `CalculatedValuePreviewContract` | `calculated-value-preview` | `ISO-01`, `CVP-CT-01` |
| EffectiveRoleSource | `EffectiveRoleSourceContract` | `effective-role-source` | `ISO-01`, `ERS-CT-01` |
| PlannedRelationSource | `PlannedRelationSourceContract` | `planned-relation-source` | `ISO-01`, `PRS-CT-01` |
| ResponsibilitySource | `ResponsibilitySourceContract` | `responsibility-source` | `ISO-01` |

Schließen Sie die Zugriffszählung `ModuleContractAccess` an die Zugriffe der geprüften Umsetzung an. Der Fall liest
den Zähler unmittelbar vor dem Aufruf und nach der Abweisung. Erfassen Sie auch Sperr- und Schreibzugriffe.
Für die Vorschau liest `PreviewStateReader` unabhängige Snapshots der festgeschriebenen Bestände vor dem Aufruf und
nach dem Commit. Halten Sie Werte und Versionen, Aufträge, Ereignisse und Audit je Mandant in diesen Snapshots fest.
`PreviewWorld.activateStand` aktiviert im Mandanten zwei berechnete Attribute des Typs `PreviewContract.TYPE`: `score`
nach der Regel, die das KDoc der Methode nennt, und `scores` vom Typ `IntegerList` mit dem einen Element `score`
desselben Objekts. `CVP-CT-01` fragt beide ab und erwartet `scores` als Liste, nicht als `MissingInput` und nicht als
Einzelwert.

`ERS-CT-01` und `PRS-CT-01` legen Zustände an, die `ISO-01` nicht anlegt: `RoleAssignments.assignEnded` stellt eine
beendete Zuweisung her, `PlannedAccess.reserveExisting` einen bestehenden und `PlannedAccess.reserveEnded` einen
beendeten Zugriff. Die Voreinstellung der drei Funktionen wirft `UnsupportedOperationException`; Ihre Fixture
überschreibt sie, sonst scheitern die beiden Fälle mit dieser Ausnahme, `ISO-01` besteht weiter.

Die Vormerkungsquelle erhält in `planned` als letzten Parameter den Prüfzeitpunkt `at: Instant`.
Eine Vormerkung ab ihrem Ende trägt nichts mehr bei. Offene ASSIGN-Anfragen zählen bis auf die über
`excludedRequestId` ausgenommene Anfrage. Vereinigen Sie gleiche Tripel erst nach diesem Ausschluss.
Für den Katalog richtet `PlannedAccess.reserve` die Vormerkungen vom Typ `contract-other-access` mit einem Ende
am 2. Januar 2029 um 00:00:00 UTC ein, die vom Typ `contract-access` mit einem Ende eine Sekunde später.
`PRS-CT-01` liest vor dem ersten Ende und genau zu diesem Zeitpunkt.

`RightsChange` nennt mit `unknown`, ob auslösende Urheber unbekannt sind. Mit `unknown` prüft ein eigener
`RightsChangeGuard` jede Identität des Mandanten und nimmt keine über `onlyBy`, `checked` oder `exemptAt` aus; ohne die
Angabe prüft er allein die genannten Handelnden, bei leerer Liste niemanden. Zulässig ist `unknown` beim Rückschreiben
einer Berechnung und in der Verarbeitung, in jedem anderen Kontext antwortet der Port mit `IllegalArgumentException`.
`RCG-CT-01` prüft das. Dafür legt Ihre `RightsModels` Objekte mit Attributen (`addInstance`), Beziehungen
(`addRelation`) und Rollen (`grantPermission`) an und aktiviert mit `allowReadWhen` eine Erlaubnis, die einen
Attributwert verlangt, über eine Beziehung oder ohne Weg.

## Den Adapter einbinden

1. Binden Sie ihn dort an seinen Port, wo Ihre Komposition die [Ports verdrahtet](komposition.md#ports-verdrahten).
2. [Initialisieren](komposition.md#das-framework-initialisieren) Sie.

**Wenn es scheitert:** siehe unten. Ob ein Port erforderlich ist, hängt von der Komposition ab: In einem JVM-Prozess
sind Broker und Workflow-Engine nicht erforderlich.

## Einen Driving Adapter schreiben

**Wann:** für REST, gRPC, einen Consumer oder einen Worker.

**Voraussetzungen:** Sie kennen den Driving Port und die Aussteller, deren Principals der Adapter annimmt.

**Schritte:**

1. Wählen Sie den Driving Port. `BusinessLogicRuntime` ist die lokale API in derselben JVM, `ObjectCommandPort` legt
   Objekte und Relationen an (`create`, `createRelation`), ändert (`update`) und entfernt sie (`delete`,
   `deleteRelation`), `ObjectQueryPort` liest und listet sie (`get`, `list`, `getRelation`, `listRelations`); die
   IAM-Anwendungsfälle liegen in `open-iam-api`. Die Vertragsfälle `OCP-SC` und `OQP-SC` registrieren diese
   beiden Objekt-Ports als `object-command` und `object-query`. Ein Transport ist optional und keine Voraussetzung
   für `evaluate` oder `validate`.
2. Bilden Sie den Transport ab: Anfrage lesen, DTOs auf die Eingaben abbilden, Ergebnis und Fehler zurückbilden. Die
   Eingaben tragen `schemaVersion`, `rulePackageVersion`, `correlationId` und den Mandantenkontext; die
   `correlationId` hat die [Form der Installation](komposition.md#die-form-der-korrelationskennung-festlegen), sonst
   weist der Port mit `SCHEMA_VALIDATION_FAILED` ab. Transport- oder IAM-spezifische Typen gehen nicht in die API des
   Frameworks ein.
3. Rufen Sie nur Driving Ports auf; Datenhaltung erreicht er nur mittelbar. Ein Objektzustand hat genau einen
   autoritativen Writer: ändern Sie ihn nur über den Port.
4. Treffen Sie im Adapter **keine eigene Entscheidung über Zugriff oder Inhalt**: nur authentisieren (etwa mit dem
   OIDC-Adapter), den providerneutralen Sicherheitskontext weitergeben. Die Identität bestimmt allein die Zuordnung des
   Frameworks; eine abweichende Angabe wird abgewiesen. Der Aussteller `system` ist von außen ungültig. Bieten Sie
   `PrincipalBootstrapPort`, `OperatorBindingPort`, `AllowlistPort`, `BackgroundWorkPort`, `AuditVerifier` und
   `AuditRetention` Principals nicht an: Sie nehmen keinen Sicherheitskontext
   ([Auslöser absichern](betrieb-restore.md#auslöser-des-betreibers-absichern)).
5. [Bestimmen Sie den Mandanten](komposition.md#den-mandanten-eines-aufrufs-bestimmen). Rufen Sie nicht auf, wenn er
   fehlt oder mehrdeutig ist. Stammt er nicht aus einem verifizierten Claim, sondern aus Pfad, Header oder Parameter,
   **setzen Sie ihn nur für einen Principal, den verifizierte Angaben der Authentisierung für diesen Mandanten
   ausweisen**, sonst `ACCESS_DENIED` vor jedem Datenzugriff. Der Vertragsfall zur Mandantenbindung prüft das: Ein
   Principal, den die Authentisierung nur für A ausweist und dessen `permissions` auch in B reichten, erhält für B
   `ACCESS_DENIED`, ohne dass ein Driven Port mit der Kennung von B gerufen wird.
   **Nimmt Ihr Adapter Principals eines Ausstellers an, bindet er außerdem jeden Aussteller an seine Mandanten:** je
   Aussteller ausdrücklich eine nicht leere Liste oder alle mit Begründung, ohne Voreinstellung, und `ACCESS_DENIED`
   für jeden anderen Mandanten, lesend, schreibend und bei der Mandantenverwaltung, gleich woher der Mandant stammt.
   Konfigurationen ohne oder mit beiden Angaben, mit leerer Liste und mit „alle“ bei leerer oder nur aus Leerraum
   bestehender Begründung weisen Sie ab. Der Vertragsfall zur Bindung der Aussteller prüft das
   mit zwei Ausstellern, einem allein für A und einem für alle. Der Liste der Mandanten übergeben Sie dieselben
   Mandanten. Weisen Sie einen gültig authentisierten Aufruf ab, weil sein Aussteller für den Mandanten nicht gilt,
   rufen Sie vor Ihrer Antwort `IssuerRejectionPort.record(issuer, principalId, tenantId, correlationId)` auf; scheitert
   das, antworten Sie mit seinem Fehler, ohne den Aufruf auszuführen. Der Port verlangt `INSTALLATION_ID`.
   Nehmen Sie den Suchwert eines pseudonymisierten Attributs allein im Inhalt einer Anfrage an, nie in ihrer Adresse,
   und sagen Sie in `AttributeQuery.addressUse`, was die Adresse trug: `NONE`, `VALUE` (den Suchwert) oder `OTHER`
   (Parameter, wo Ihre Schnittstelle keine nimmt). Das Feld hat keine Voreinstellung.
6. Geben Sie die Fehlercodes weiter und ordnen Sie sie Ihrem Transport zu. Ein Consumer ist idempotent: Nachrichten
   können mehrfach kommen, eine Reihenfolge folgt aus dem Schlüssel nicht. Geben Sie jedem ändernden Aufruf eine
   [`commandId`](komposition.md#wiederholungen-sicher-machen), die Ihr Client bei einer Wiederholung unverändert
   sendet, etwa nach `PERSISTENCE_UNAVAILABLE`.
7. Weisen Sie ihn mit den Szenarien des Testkits gegen den Driving Port nach (auch mit zwei Mandanten; ein fehlender
   oder mehrdeutiger Kontext darf nicht zum Aufruf führen) und binden Sie ihn ein.

**Erfolg:** Die Szenarien und die Vertragsfälle zu beiden Bindungen bestehen.

**Wenn es scheitert:** [Fehlerbilder](#nachschlagen-fehlerbilder).

**Grenzen:** Ob Ihr Adapter die Aussteller bindet, sieht das Framework nicht; allein der Vertragsfall belegt es.

Für `OperatorBindingPort.apply` verwenden alle Bindungen die Mandantenkennung des Aufrufs. Die Abweisung einer
Liste mit abweichender Kennung erhält den übernommenen Stand und meldet `OPERATOR_BINDING_INVALID`. Fehler und
Abweisungsereignis nennen die andere Kennung nicht.

Für `confirm` an `UndeterminedValuePort` übergeben Sie den `previewDigest` unverändert aus `preview`. Der SHA-256-Text
besteht aus 64 kleingeschriebenen Hexadezimalzeichen.

Die optionalen Fixture-Schnittstellen `LifecycleConfigurationFixture` und `PseudonymKeyReconciliationFixture`
stellen die Vorbedingungen für zusätzliche Einstiegsszenarien her. Bei der Hintergrundarbeit stellt
`makeDue(PSEUDONYMIZATION_RUN, tenantId, count)` genau `count` Läufe bereit. Den fälligen Abgleich des Schlüsselbestands
bereitet die zusätzliche Fixture separat vor. Die Fälle beobachten die Wirkung des Abgleichs nach `runDue`.

## Fehler beheben

Suchen Sie das [Fehlerbild](#nachschlagen-fehlerbilder), beheben Sie die Ursache und wiederholen Sie den Lauf.

Das Beispiel zu `PolicyPort` (`OWN-ADAPTER-04`) prüft die verfügbaren Fälle des direkten Portaufrufs im
Maven-Verbraucher. `POL-CT-06` prüft den Autorisierungsschritt mit Identitätszuordnung und einer entscheidenden
Handlung. Diese Fixture folgt mit der entsprechenden Handlung der Anwendungsschicht.
[Vertrag von `PolicyPort`](../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt).

## Nachschlagen: Ports und Module

Das API-Modul ist die Abhängigkeit für den öffentlichen Port. Für Ihre Adaptertests wählen Sie das Testkit derselben
Linie. Die verlinkten Abschnitte beschreiben den Vertrag, die API-Dokumentation die Signaturen und den Aufruf.

### Driven Ports

Die `portId` identifiziert Ihren Port im Vertragsbericht. Die Fallfamilie hilft Ihnen, im Testkit und in der
Spezifikation die Fälle zu finden. Je nach Port kommen [Isolationsfälle](#nachschlagen-isolationsfälle) hinzu.

| Port | API-Modul | Testkit | `portId` | Fallfamilie | Vertrag |
|---|---|---|---|---|---|
| `UnitOfWork` | `blf-api` | `blf-testing` | `unit-of-work` | `PERS-CT` | [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) |
| `ModuleUseStore` | `blf-api` | `blf-testing` | `module-use-store` | `PERS-CT-30` | [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) |
| `CounterStore` | `blf-api` | `blf-testing` | `counter-store` | `PERS-CT` | [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) |
| `ObjectStore` | `blf-api` | `blf-testing` | `object-store` | `PERS-CT` | [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) |
| `RelationStore` | `blf-api` | `blf-testing` | `relation-store` | `PERS-CT` | [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) |
| `OutboxStore` | `blf-api` | `blf-testing` | `outbox-store` | `PERS-CT` | [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) |
| `RecalculationStore` | `blf-api` | `blf-testing` | `recalculation-store` | `PERS-CT` | [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) |
| `AuditLog` | `blf-api` | `blf-testing` | `audit-log` | `PERS-CT` | [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) |
| `AuditChainStore` | `blf-api` | `blf-testing` | `audit-chain-store` | `PERS-CT` | [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) |
| `CommandStore` | `blf-api` | `blf-testing` | `command-store` | `PERS-CT` | [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) |
| `RecordStore` | `blf-api` | `blf-testing` | `record-store` | `PERS-CT` | [SPEC-446](../../spec/specification.md#spec-446--datensätze-und-recordstore), [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) |
| `TenantRegistry` | `blf-api` | `blf-testing` | `tenant-registry` | `PERS-CT` | [SPEC-301](../../spec/specification.md#spec-301--mandantenverwaltung), [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) |
| `MessagePublisher` | `blf-api` | `blf-testing` | `messaging` | `MSG-CT` | [SPEC-429](../../spec/specification.md#spec-429--messaging-port-vertrag-und-adapter) |
| `ObservabilityPort` | `blf-api` | `blf-testing` | `observability` | `OBS-CT` | [SPEC-455](../../spec/specification.md#spec-455--observability-port) |
| `ProcessExecution` | `blf-api` | `blf-testing` | `process-execution` | `PRC-CT` | [SPEC-454](../../spec/specification.md#spec-454--prozess-port) |
| `TargetConnector` | `blf-provisioning-api` | `blf-testing` | `target-connector` | `PTC-CT` | [SPEC-678](../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek), [SPEC-682](../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek) |
| `AuditKeyProvider` | `blf-api` | `blf-testing` | `audit-key` | `AKP-CT` | [SPEC-458](../../spec/specification.md#spec-458--port-des-schlüsselbestands-der-audit-prüfpunkte) |
| `PolicyPort` | `blf-api` | `blf-testing` | `policy` | `POL-CT` | [SPEC-382](../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) |
| `PolicyDataSource` | `blf-api` | `blf-testing` | `policy-data-source` | `PDS-CT` | [SPEC-388](../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz) |
| `PseudonymKeyProvider` | `blf-api` | `blf-testing` | `pseudonym-key` | `PKP-CT` | [SPEC-236](../../spec/specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor) |
| `SecretProvider` | `blf-api` | `blf-testing` | `secret` | `SPV-CT` | [SPEC-095](../../spec/specification.md#spec-095--berechtigungs--und-mandantengrenzen), [SPEC-500](../../spec/specification.md#spec-500--vertragsfälle-weiterer-driven-ports) |
| `LookupKeyProvider` | `blf-api` | `blf-testing` | `lookup-key` | `LKP-CT` | [SPEC-346](../../spec/specification.md#spec-346--zuordnung-der-principals), [SPEC-500](../../spec/specification.md#spec-500--vertragsfälle-weiterer-driven-ports) |
| `CursorKeyProvider` | `blf-api` | `blf-testing` | `cursor-key` | `CKP-CT` | [SPEC-388](../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz), [SPEC-500](../../spec/specification.md#spec-500--vertragsfälle-weiterer-driven-ports) |
| `SystemRoleProvider` | `blf-api` | `blf-testing` | `system-role` | `SRP-CT` | [SPEC-388](../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz), [SPEC-500](../../spec/specification.md#spec-500--vertragsfälle-weiterer-driven-ports) |
| `PseudonymVault` | `blf-api` | `blf-testing` | `pseudonym-vault` | `VLT-CT` | [SPEC-236](../../spec/specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor), [SPEC-500](../../spec/specification.md#spec-500--vertragsfälle-weiterer-driven-ports) |
| `DeletionLogArchive` | `blf-api` | `blf-testing` | `deletion-log-archive` | `DLA-CT` | [SPEC-411](../../spec/specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter), [SPEC-500](../../spec/specification.md#spec-500--vertragsfälle-weiterer-driven-ports) |
| `DurableMarkArchive` | `blf-api` | `blf-testing` | `durable-mark-archive` | `DMA-CT` | [SPEC-411](../../spec/specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter), [SPEC-500](../../spec/specification.md#spec-500--vertragsfälle-weiterer-driven-ports) |
| `Clock` | `blf-api` | `blf-testing` | `clock` | `CLK-CT` | [SPEC-226](../../spec/specification.md#spec-226--zeitgesteuerte-übergänge-und-löschfrist), [SPEC-500](../../spec/specification.md#spec-500--vertragsfälle-weiterer-driven-ports) |
| `IdentitySource` | `open-iam-api` | `open-iam-testing` | `identity-source` | `SRC-CT` | [SPEC-358](../../spec/specification.md#spec-358--port-der-führenden-quelle-und-csv-adapter), [SPEC-500](../../spec/specification.md#spec-500--vertragsfälle-weiterer-driven-ports) |
| `ProvisioningTarget` | `open-iam-api` | `open-iam-testing` | `provisioning-target` | `TGT-CT` | [SPEC-450](../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) |
| `TargetReferences` | `open-iam-api` | `open-iam-testing` | `target-references` | `REF-CT` | [SPEC-501](../../spec/specification.md#spec-501--ldap-verweise-auf-ehemalige-konten-finden-und-entfernen) |

### Driving Ports

Die Spalte „Testkit-Einstieg“ führt den öffentlichen Einstieg für Szenarien des jeweiligen Ports. Ein Strich bedeutet,
dass das Testkit für diesen Port keinen eigenen öffentlichen Einstieg führt. Für einen Adapter, der den Mandanten aus
Pfad, Header oder Parametern liest oder Principals eines Ausstellers annimmt, bietet `open-iam-testing` zusätzlich
`DrivingAdapterContract` mit den Isolationsfällen `ISO-08` und `ISO-09`.

| Port | API-Modul | Testkit-Einstieg | Vertrag |
|---|---|---|---|
| `AllowlistPort` | `blf-api` | `AllowlistScenarios` in `blf-testing` | [SPEC-336](../../spec/specification.md#spec-336--übernahme-der-freigeberschlüssel) |
| `AuditQueryPort` | `blf-api` | `AuditQueryContract` in `blf-testing` | [SPEC-481](../../spec/specification.md#spec-481--port-zum-lesen-der-audit-ereignisse) |
| `AuditRetention` | `blf-api` | `AuditRetentionContract` in `blf-testing` | [SPEC-482](../../spec/specification.md#spec-482--ports-der-prüfung-und-aufbewahrung-des-audits) |
| `AuditVerifier` | `blf-api` | `AuditVerifierContract` in `blf-testing` | [SPEC-482](../../spec/specification.md#spec-482--ports-der-prüfung-und-aufbewahrung-des-audits) |
| `BackgroundWorkPort` | `blf-api` | `BackgroundWorkScenarios` in `blf-testing` | [SPEC-486](../../spec/specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns) |
| `BusinessLogicRuntime` | `blf-api` | `RuntimeScenarios` in `blf-testing` | [SPEC-025](../../spec/specification.md#spec-025--framework-api-und-runtime), [SPEC-033](../../spec/specification.md#spec-033--lokaler-driving-port), [SPEC-456](../../spec/specification.md#spec-456--eingaben-und-ergebnisse-der-laufzeit-decision-trace) |
| `FrameworkLifecycle` | `blf-api` | `LifecycleScenarios` in `blf-testing` | [SPEC-428](../../spec/specification.md#spec-428--initialisierung-und-abschalten) |
| `IssuerKeyRecordPort` | `blf-api` | `IssuerKeyRecordContract` in `blf-testing` | [SPEC-480](../../spec/specification.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext) |
| `IssuerRejectionPort` | `blf-api` | `IssuerRejectionContract` in `blf-testing` | [SPEC-300](../../spec/specification.md#spec-300--mandantenkontext-und-isolation) |
| `MessageIntakePort` | `blf-api` | – | [SPEC-429](../../spec/specification.md#spec-429--messaging-port-vertrag-und-adapter) |
| `ObjectCommandPort` | `blf-api` | `ObjectCommandScenarios` in `blf-testing` | [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) |
| `ObjectQueryPort` | `blf-api` | `ObjectQueryScenarios` in `blf-testing` | [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) |
| `OperatorBindingPort` | `blf-api` | `OperatorBindingScenarios` in `blf-testing` | [SPEC-357](../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) |
| `PolicyQueryPort` | `blf-api` | `PolicyQueryScenarios` in `blf-testing` | [SPEC-387](../../spec/specification.md#spec-387--berechtigungsabfragen) |
| `ProcessInstanceQueryPort` | `blf-api` | – | [SPEC-491](../../spec/specification.md#spec-491--port-zum-lesen-der-prozessinstanzen) |
| `ProcessStepPort` | `blf-api` | – | [SPEC-454](../../spec/specification.md#spec-454--prozess-port) |
| `PseudonymizationRunPort` | `blf-api` | `PseudonymizationRunScenarios` in `blf-testing` | [SPEC-484](../../spec/specification.md#spec-484--ports-der-rückführung-und-der-läufe-der-pseudonymisierung) |
| `RecalculationJobPort` | `blf-api` | `RecalculationJobScenarios` in `blf-testing` | [SPEC-489](../../spec/specification.md#spec-489--port-der-neuberechnungsaufträge) |
| `ReidentificationPort` | `blf-api` | `ReidentificationScenarios` in `blf-testing` | [SPEC-484](../../spec/specification.md#spec-484--ports-der-rückführung-und-der-läufe-der-pseudonymisierung) |
| `RuleCatalogPort` | `blf-api` | – | [SPEC-041](../../spec/specification.md#spec-041--regelpaket-freigabenachweis) |
| `SchemaQueryPort` | `blf-api` | – | [SPEC-255](../../spec/specification.md#spec-255--snapshot-ableitung-version-und-vergleich) |
| `UndeterminedValuePort` | `blf-api` | `UndeterminedValueScenarios` in `blf-testing` | [SPEC-403](../../spec/specification.md#spec-403--bestätigen-unbestimmter-berechneter-werte) |
| `AccessGrantPort` | `open-iam-api` | `AccessGrantContract` in `open-iam-testing` | [SPEC-424](../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung), [SPEC-314](../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz) |
| `AccessOfferPort` | `open-iam-api` | `AccessOfferContract` in `open-iam-testing` | [SPEC-423](../../spec/specification.md#spec-423--zugriffsangebote-definition-und-freigabe), [SPEC-314](../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz) |
| `AccessReportPort` | `open-iam-api` | `AccessReportContract` in `open-iam-testing` | [SPEC-313](../../spec/specification.md#spec-313--berechtigungsberichte), [SPEC-314](../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz) |
| `AccessRequestPort` | `open-iam-api` | `AccessRequestContract` in `open-iam-testing` | [SPEC-310](../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung), [SPEC-314](../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz) |
| `DeputyPort` | `open-iam-api` | `DeputyContract` in `open-iam-testing` | [SPEC-412](../../spec/specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren), [SPEC-314](../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz) |
| `DormancyPort` | `open-iam-api` | – | [SPEC-340](../../spec/specification.md#spec-340--ruhende-beziehungen) |
| `IamBackgroundWorkPort` | `open-iam-api` | – | [SPEC-531](../../spec/specification.md#spec-531--driving-port-der-hintergrundarbeit-der-iam-module) |
| `IdentityLifecyclePort` | `open-iam-api` | – | [SPEC-224](../../spec/specification.md#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge) |
| `IdentityPort` | `open-iam-api` | – | [SPEC-341](../../spec/specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze) |
| `InventoryPort` | `open-iam-api` | `InventoryContract` in `open-iam-testing` | [SPEC-363](../../spec/specification.md#spec-363--bestandsaufnahme-der-zielsysteme), [SPEC-366](../../spec/specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze) |
| `OrganisationPort` | `open-iam-api` | – | [SPEC-337](../../spec/specification.md#spec-337--organisationsstruktur-und-vorgesetzte) |
| `PrincipalBootstrapPort` | `open-iam-api` | – | [SPEC-347](../../spec/specification.md#spec-347--wiederöffnen-des-startzustands-durch-den-betreiber) |
| `PrincipalLinkPort` | `open-iam-api` | – | [SPEC-349](../../spec/specification.md#spec-349--principal-zuordnung-ports-berechtigungen-audit-und-datensätze) |
| `ProvisioningOrderPort` | `open-iam-api` | `ProvisioningOrderContract` in `open-iam-testing` | [SPEC-483](../../spec/specification.md#spec-483--port-der-provisionierungsaufträge) |
| `RecertificationPort` | `open-iam-api` | `RecertificationContract` in `open-iam-testing` | [SPEC-312](../../spec/specification.md#spec-312--rezertifizierung), [SPEC-314](../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz) |
| `RoleAssignmentPort` | `open-iam-api` | `RoleAssignmentContract` in `open-iam-testing` | [SPEC-309](../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke), [SPEC-314](../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz) |
| `RoleCatalogPort` | `open-iam-api` | `RoleCatalogContract` in `open-iam-testing` | [SPEC-308](../../spec/specification.md#spec-308--rollenkatalog-und-freigabe-der-rollenänderung), [SPEC-314](../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz) |
| `SodExceptionPort` | `open-iam-api` | `SodExceptionContract` in `open-iam-testing` | [SPEC-311](../../spec/specification.md#spec-311--funktionstrennung-und-ausnahmen), [SPEC-314](../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz) |
| `SourcePort` | `open-iam-api` | – | [SPEC-366](../../spec/specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze) |
| `TargetAdoptionPort` | `open-iam-api` | `TargetAdoptionContract` in `open-iam-testing` | [SPEC-408](../../spec/specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme), [SPEC-366](../../spec/specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze) |
| `TargetMappingPort` | `open-iam-api` | `TargetMappingContract` in `open-iam-testing` | [SPEC-408](../../spec/specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme), [SPEC-366](../../spec/specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze) |
| `TargetReferencePort` | `open-iam-api` | – | [SPEC-501](../../spec/specification.md#spec-501--ldap-verweise-auf-ehemalige-konten-finden-und-entfernen) |
| `TenantAdministrationPort` | `open-iam-api` | – | [SPEC-301](../../spec/specification.md#spec-301--mandantenverwaltung) |

## Nachschlagen: Besonderheiten je Port

- `TenantRegistry`: `insert` und `update` speichern jedes Feld des Mandanten unverändert, auch alle Sperrzeiträume
  (`locks`); `update` ist ein Compare-and-Set auf die Version. Eine geteilte bzw. ausschließliche Sperre aus `find` hält
  bis zum Ende der Transaktion, und eine wartende ausschließliche geht später angeforderten geteilten vor. Ohne die
  Sperrzeiträume entziehen Kampagnen, deren Frist in einer Mandantensperre lag. Das Testkit führt dafür Vertragsfälle.
- `ObjectVersionProvenanceStore`: Den ergänzenden Vertrag ausdrücklich an den Objektwriter derselben
  Transaktionsbindung übergeben. Ein delegierender `ObjectStore` verwendet dieselbe Transaktion. Eine
  Altkomposition kann weiterhin vorhandene Versionen lesen. Eine neue Objektversion benötigt den Herkunftsport;
  fehlt er, endet die Schreibung mit `PORT_NOT_CONFIGURED`.
  Für den Vertragslauf kann `ObjectStoreSubject` den Herkunftsport desselben Adapters als viertes Argument erhalten.
  Bei einer gemeinsamen Implementierung genügt der Konstruktor mit drei Argumenten.
  Neue Herkunftsbelege enthalten in `changedAttributeIds` alle fachlich geänderten Attributkennungen.
  Eine Anlage ohne Attribute hat eine leere Menge. Bei einer Bestandsherkunft ohne aufgezeichnete Menge fehlt das Feld.
  Eine vorhandene Version ohne Beleg, eine fehlende Version und ein Lesefehler sind getrennte Ergebnisse.
  `record` ergänzt eine in der laufenden Transaktion geschriebene Version einmalig. Herkunft und Outbox
  werden mit der Version sichtbar. Die Löschung entfernt den Beleg mit der Historie.
- `RecalculationStore`: Der Berechnungsstand gilt je Mandant, Objekt, Attribut und Paket. Die bestehende Objektsperre
  deckt Vergleich und Fortschreibung auch beim ersten Abschluss ab. Der Adapter entfernt die Marker zusammen mit
  dem Objekt in derselben Transaktion.
- `PolicyPort`: ohne zutreffende Erlaubnis und bei Fehlern verweigern, nichts über einen Entzug hinaus halten. Je
  Attribut kommt eine Frage `attribute.read` bzw. `attribute.write`, auch bei ungeschützten Attributen. Ohne Festlegung
  zum Attribut ist die Antwort beim Lesen `ALLOW` oder `HIDE`, mit `explicit` stets `HIDE`; `DENY` weist den ganzen
  Abruf ab ([Eigene Policy](autorisierung-einrichten.md#eine-eigene-policy-einsetzen), `POL-CT-26`).
- `UnitOfWork`: Ein Aufruf im Faden einer offenen Transaktion ist ein Programmfehler und endet sofort, ohne Verbindung
  und Sperre. Bilden Sie die Lesewege einer Komposition aus derselben Instanz: `PostgresUnitOfWork.rightsSnapshot()` und
  `readOnlySnapshot()` teilen ihre Erkennung. Die Umsetzung des Objektports fragt vor dem Ändern die Leserechte und
  verrät ohne sie weder Existenz noch Version noch einen vergebenen Wert (`OCP-SC-05`, `OCP-SC-09`, `OCP-SC-11`).
- `SecretProvider`: `resolve(ref)` liefert zu `SecretRef { scope, name }` genau einen Wert der Art `PASSWORD`,
  `BEARER_TOKEN`, `CLIENT_CREDENTIALS { clientId, clientSecret }` oder `KEY_AND_CERTIFICATE_CHAIN`. Die Referenz steht
  in einer Betreiberbindung oder in der Konfiguration einer Verbindung der Installation, nie in der Konfiguration eines
  Mandanten. Das Framework hält den Wert nur für einen Auftragsversuch bzw. einen Verbindungsaufbau und ruft `resolve`
  für den nächsten erneut; eine Rotation hinter dem Port wirkt ab dann. Wie Sie Secrets verwahren, bestimmen Sie.
  Scheitert `resolve` für einen Auftrag, wird er später wiederholt. Bei einer Verbindung ohne Auftrag entsteht sie
  nicht; fehlen Schlüssel und Zertifikat der gegenseitigen Authentisierung, ist die Ursache `TRANSPORT_NOT_SECURED`.
  Nennt die Konfiguration eine Referenz und fehlt der Port, scheitert die Initialisierung (`PORT_NOT_CONFIGURED`).
  Kein Wert erscheint in Log, Trace, Audit, Auftrag oder Bericht. Das Testkit führt Vertragsfälle, auch zu den
  Fehlern.
- `LookupKeyProvider`: `activeKeyId(tenantId, purpose)`, `readableKeyIds(tenantId, purpose)` und
  `mac(tenantId, keyId, input)` (HMAC-SHA-256). `purpose` ist `PRINCIPAL_LINK`, `SOURCE_CORRELATION` oder
  `ACCOUNT_EXEMPTION`. Die Schlüssel haben 256 Bit, gehören je einem Mandanten und sind weder Pseudonymisierungs- noch
  Signaturschlüssel. Ist der Port nicht verfügbar oder fehlt in `readableKeyIds` eine noch genannte `keyId`, scheitert
  die Operation mit `PRINCIPAL_KEY_UNAVAILABLE`. Er ist Pflicht, sobald die Identitäten eingebunden sind; das Testkit
  führt Vertragsfälle.
- `CursorKeyProvider`: `current(tenantId)` nennt den Schlüssel, mit dem das Framework die Cursor der
  Berechtigungsabfragen verschlüsselt (AES-256-GCM), `byId(tenantId, keyId)` den, den ein Cursor nennt. Kennt Ihr
  Adapter ihn nicht mehr, wird der Cursor abgewiesen (`SCHEMA_VALIDATION_FAILED`). Pflicht mit `blf-policy`.
- `SystemRoleProvider`: `roles(tenantId, issuer, principalId)` nennt die Systemrollen eines Principals; es gibt allein
  `security-officer`. Das Framework fragt je Entscheidung. Wem Sie die Rolle zuteilen, bestimmen Sie; ohne Adapter
  hält sie niemand. Ist Ihre Quelle nicht erreichbar, liefern Sie nie die Rolle.
- `Clock`: `now()` liefert den Zeitpunkt Ihrer Zeitquelle ohne Zwischenspeicher; die Synchronisation der Uhr
  verantworten Sie.
- `PseudonymVault`: Er schreibt in der Transaktion des Aufrufers und derselben Datenhaltung; Einträge sind je Token und
  je Suchschlüssel eindeutig, ein Eintrag ohne Verweis wird entfernt, und jeder Mandant ist getrennt. Prüfen Sie den
  Geltungsraum und den Mandanten des `AttributeContext` vor Zugriff auf die Datenhaltung. Bei einem Widerspruch
  werfen Sie `ScopeViolation`, auch für einen abweichenden Kontext in `INSTALLATION`. Bei passenden Mandanten
  liefern `find` und `get` für einen unbekannten Eintrag `null`. `insert` mit `refCount` unter 1 und `eraseTenant`
  mit `limit` unter 1 ergeben `IllegalArgumentException` vor Zugriff auf die Datenhaltung.
  `insert` weist einen Eintrag mit vorhandenem Token oder Suchschlüssel
  mit `StoreViolation` und dem Code `UNIQUENESS_VIOLATED` samt `typeId` und `attributeId` des Kontexts ab und legt
  nichts an; `reseal` tut dasselbe für einen neuen Suchschlüssel, den ein anderer Eintrag trägt. `addRef` und `reseal`
  für einen unbekannten Eintrag werfen eine Ausnahme ohne Änderung, `release` kehrt dafür ohne Wirkung zurück.
  `eraseTenant(tx, tenantId, limit)` entfernt höchstens `limit` Einträge des Mandanten und nennt ihre Zahl; 0 heißt,
  dass keiner mehr besteht. `getForUpdate` sperrt einen vorhandenen Eintrag ausschließlich bis zum Ende der Transaktion
  und liefert danach seinen vollständigen aktuellen Stand, auch die Suchschlüssel, die der vorige Halter der Sperre
  festgeschrieben hat; für einen unbekannten Eintrag ist es `null`. `addRef`, `release`, `reseal` und `eraseTenant`
  warten auf dieselbe Sperre, `find` und `get` nicht. Die Meldung einer Ausnahme nennt weder Klartext noch
  Schlüsselmaterial.
- `PseudonymKeyProvider`: `keys(tenantId)`, `activeKeyId(tenantId, purpose)`, `keyState(tenantId, keyId)`,
  `mac(tenantId, keyId, input)`, `seal(tenantId, keyId, plaintext, aad)`, `open(tenantId, keyId, sealed, aad)`,
  `randomBytes(n)` und `destroyKeys(tenantId)`. Zwecke sind `MAC` und `VAULT` mit verschiedenen Schlüsseln je Mandant;
  das Schlüsselmaterial verlässt Ihre Verwahrung nicht. Je Zweck ist genau ein Schlüssel aktiv, nie ein widerrufener
  oder kompromittierter; ein ruhender bleibt lesbar. Ein später eingeführter Schlüssel eines Zwecks trägt ein späteres
  `validFrom` als jeder frühere; daran erkennt das Framework, welcher Tresorschlüssel der neuere ist. `activeKeyId`
  wirft, wenn die lokale Verwahrung keinen oder mehrere zugleich als aktiv bestimmte Schlüssel des Zwecks führt.
  Beim Wechsel dürfen verschiedene Instanzen je eine konsistente Auswahl für `MAC` führen. `keyState` wirft für
  einen Schlüssel, den der Mandant nie hatte,
  auch für den eines anderen Mandanten, und nennt sonst `keyId`, `purpose`, `bits`, `validFrom` und, soweit gesetzt,
  `retiredAt`, `revokedAt`, `compromisedFrom` und `destroyedAt`; `keys` nennt diesen Stand für jeden Schlüssel, den der
  Mandant je hatte, auch für vernichtete, und wirft, statt eine verkürzte Liste zu liefern. `randomBytes` liefert Zufall
  eines Generators der Klassen DRG.3, DRG.4, DRT.1, PTG.3 oder NTG.1 nach AIS 20/31; den Nachweis führt der Betreiber.
  Änderungen melden Sie nicht: Das Framework liest den Bestand und auditiert, was sich geändert hat. `destroyKeys`
  vernichtet beim Löschen eines Mandanten alle seine Schlüssel und liefert `DESTROYED`; lassen Sie den Betreiber
  vernichten, liefern Sie `PENDING`, bis er es Ihrem Adapter bestätigt hat. Fehlt für eine Mutation der von ihr
  benötigte aktive Schlüssel, scheitert sie mit `PSEUDONYMIZATION_UNAVAILABLE`. Das gilt auch für eine Provider-Sicht,
  die denselben Schlüssel als aktiv und ruhend führt. Ein neuer pseudonymisierter Wert benötigt einen aktiven `MAC`.
  Beim Siegeln oder Wiederverwenden eines Tresoreintrags ist zusätzlich der aktive `VAULT`-Schlüssel nach `SPEC-236`
  Nr. 7 nötig. Fortführen oder Entfernen ohne Klartext braucht für diesen Wert keine aktiven Schlüssel, vorhandene
  notwendige Tresoroperationen bleiben Teil der Transaktion. [Pseudonymisierung](pseudonymisierung.md)
- `DeletionLogArchive`, `DurableMarkArchive`: `append` ist erst mit dem Commit erfolgreich; nur anfügen, Wiederholungen
  ohne zweite Wirkung; `list` je Mandant seitenweise in der Reihenfolge des Vertrags; `purge` entfernt allein die
  Vermerke eines Mandanten. Unabhängig vom Backup der Datenhaltung
  ([Ablage](betrieb-restore.md#ablage-außerhalb-der-datenhaltung-einrichten)).
- `MessagePublisher`: Er erfüllt den Vertrag samt
  [Dauerhaftigkeit](betrieb-messaging.md#dauerhaftigkeit-im-messaging-broker).
  `publish` gelingt erst mit bestätigter Speicherung; unbestätigte Nachrichten werden nie verworfen; je
  Verbraucherrolle besteht ein Abonnement über Ausfälle fort, unter dem [Namen, den das Framework
  nennt](betrieb-messaging.md#die-namen-der-abonnements-bestimmen). Legen Sie je Ziel mehr an, nennt Ihre
  Dokumentation, wie diese Namen entstehen. Liefern Sie `type`, `tenantId`, `messageId` und `body` **byte-gleich**, wie
  Sie sie erhalten haben, an `MessageIntakePort`: Das Framework vergleicht sie mit dem Prüfwert des Ereignisses und
  weist Abweichungen mit `EVENT_MESSAGE_MISMATCH` ab. Die Vertragsfälle des Messaging senden dazu je eine Nachricht mit
  verändertem Typ und mit einem veränderten Byte im Inhalt (beide abgewiesen, ohne Wirkung) und danach die
  unveränderte (genau eine Wirkung). `verify` liefert bei `REQUIRED` nur `VERIFIED`, wenn jede Bedingung für
  jedes Ziel geprüft ist; was nicht prüfbar ist, ist ein Fehler. Sichert Ihr Broker eine Bedingung durch sein
  Verhalten, nennt Ihre Dokumentation sie. Kann er sie nicht erfüllen, scheitert `REQUIRED` stets, und versandt wird
  nur mit der [Abweichung](betrieb-messaging.md#mit-weniger-als-drei-knoten-arbeiten-abweichung). Der Adapter weicht
  nie aus eigener Einstellung ab. Ob Ihre Prüfung vollständig ist, verantworten Sie.
- `IdentitySource`: Die Komposition meldet den eigenen `adapterType` mit Ortsprüfung und Angabe zur Netznutzung
  für die Betreiberübergabe an. Das Profil muss dem Adaptervertrag entsprechen. Für CSV und SuccessFactors sind
  die Profile eingebaut. Die Quelle vollständig oder gar nicht liefern; Typen und Werte prüft das Framework. Einen
  Datensatz, dessen Werte Sie nicht eindeutig bestimmen können, kennzeichnen Sie mit `defect`. `position` ist die Stelle
  des Datensatzes in der Folge von `records()`: Die erste ist 1, jede folgende um 1 größer, keine fehlt und keine kommt
  doppelt vor, auch nicht bei einem Datensatz mit `defect`. Bricht das Lesen ab, melden Sie `SOURCE_UNAVAILABLE`, nie
  einen Teilinhalt als vollständig. `open` nennt Ihnen mit
  `exitDateColumn`, welche Spalte das Austrittsdatum ist: Führt Ihre Quelle mehrere Beschäftigungen je Person, liefern
  Sie dort nur einen Wert, wenn jede einen trägt. Liest Ihre Quelle ein
  System, in das auch ein Ziel schreibt, nennen Sie in `fieldKeys` die gelesenen Angaben, sonst erkennt das Framework
  keinen Kreislauf.
- `ProvisioningTarget`: `targetType`, `checkMapping`, `readState`, `apply`, `listAccounts`.
  - Der Lebenszyklus wirkt an Ihrem Ziel wie an jedem: Kennt es kein Deaktivieren, verlangt ein Auftrag den Entzug der
    Zuordnungen, und verwaltete Konten hindern das Löschen einer Identität. Die Ausnahmen für SAP SuccessFactors gelten
    allein für den ausgelieferten Connector; melden lässt sich dafür nichts, und seinen `targetType`
    `successfactors` wie die der übrigen ausgelieferten Connectoren verwenden Sie nicht. Nennen Sie in `writtenFields`
    die geschriebenen Angaben, wenn eine führende Quelle dasselbe System liest.
  - `checkMapping` prüft rein, ohne Verbindung, was nur Sie kennen (Klassen, Felder, Arten, `scope`, Eigentumsnachweis)
    und nennt je Verstoß den Feldpfad ohne Wert. Bildet Ihr Ziel die externe Kennung oder den Namen eines Objekts aus
    weiteren Feldern als Abgleichsmerkmal, `namingAttribute` und JDBC-Schlüsselspalten, nennen Sie diese in
    `identifyingFields`: Das Framework weist dort pseudonymisierte Attribute ab und prüft Ihre Angabe nicht. Legt eine
    Abbildung Identitäten auf eine Klasse, deren Rechte mehrere nutzen können (etwa Gruppe, annehmbare Rolle,
    Dienstkonto), melden Sie `identityOnMultiUserClass` wahr, sonst falsch; gewöhnliche Benutzerkonten zählen nicht
    dazu. Nennen Sie in `restrictingFields` die freigeschalteten Felder, in denen ein Wert allein einschränkt, sodass
    ohne ihn mehr erlaubt ist: Das Framework behandelt ihr Entfernen und Ändern als neues Recht. Bei einer Gruppenklasse
    melden Sie außerdem `accountDelete` falsch und löschen nie eine Gruppe. Das Framework kennt Ihre Klassen nicht und
    prüft die Meldung nicht: Von ihr hängt ab, ob [Rollen mit Rechten dort eine Genehmigung
    brauchen](ziele-und-quellen.md#rechte-an-gruppen-rollen-und-dienstkonten-eines-ziels-vergeben).
  - Melden Sie `serviceAccount` für ein Konto, unter dem ein Programm selbst handelt und das weder angelegt noch
    gelöscht werden darf: Das Framework ordnet es allein einer Dienstidentität nach Bestätigung zu, verlangt für Rollen
    mit Rechten dort eine Genehmigung und übergibt für es weder Attribute noch Container. Melden Sie
    `administrativeRights` für ein solches Konto, das wirksam Verwaltungsrechte Ihres Ziels trägt, auch aus Gruppen
    oder zusammengesetzten Rollen: Das Framework ordnet es dann nicht zu, und einem verwalteten gibt es nichts mehr
    dazu. Führt Ihre Aufzählung ein Konto nicht, suchen Sie es nach `serviceMatchValues`, verwaltete Konten von
    Programmen zusätzlich nach `serviceExternalIds`, und liefern jedes genau einmal, ein nicht vorhandenes gar nicht;
    sonst beachten Sie beide Angaben nicht.
  - `readState` und `listAccounts` schreiben nie. Bei mehr als einem Treffer nennt `matches` alle und `failure` bleibt
    leer: Die Mehrdeutigkeit (`MATCH_AMBIGUOUS`) bildet das Framework aus der Zahl der Treffer, Ihr Adapter meldet sie
    nicht.
  - Findet `readState` ein verwaltetes Konto nicht mehr, gelten Deaktivieren und Löschen als erledigt. Melden Sie
    deshalb **ein neu angelegtes Konto nie als Treffer über die Kennung** des gelöschten, sondern allein über das
    Abgleichsmerkmal, und melden Sie einen Fehler statt eines leeren Ergebnisses, wenn Sie nicht lesen können, etwa
    wegen fehlender Rechte. Sonst gilt eine Sperre als ausgeführt, während das Konto aktiv ist.
  - `apply` schreibt allein die Differenz zur Zielvorgabe und übernimmt nie ein vorhandenes Objekt
    (`ALREADY_PRESENT`). Auch die Wiederholung einer Anlage nach verlorener Antwort endet mit
    `ALREADY_PRESENT`, ohne ein zweites Objekt. Rufen Sie vor **jedem** schreibenden Aufruf `beforeWrite` und
    schreiben Sie nach `STOP` nicht
    mehr. Halten Sie den Eigentumsnachweis mit `recordCreation` vor dem Senden fest und melden Sie Kennungen mit
    `recordDelivered`. Mit `allowedChanges` schreiben Sie nichts darüber hinaus.
  - **Entzüge zuerst:** Senden Sie Deaktivieren, Löschen, Entziehen und das Entfernen zurückgenommener Werte
    freigeschalteter Felder vor jeder anderen Änderung und bevor Sie prüfen, was nur die übrigen brauchen (Definitionen,
    Fähigkeiten, Werte). Weist Ihr Ziel einen Entzug ab, senden Sie die übrigen dennoch. Schreiben Sie sie fest, bevor
    Sie weitermachen, nötigenfalls in eigenen Aufrufen oder Transaktionen. Neue Zuordnungen, das Aktivieren, neue Werte
    freigeschalteter Felder und Änderungen einschränkender Felder schreiben Sie erst, wenn alle Entzüge gelungen sind,
    sonst gar nicht. Vor der Bestätigung einer zugeordneten Übernahme schreiben Sie zuerst die Attribute, ohne
    freigeschaltete.
  - **Werte zurücknehmen:** `attributes` nennt je Feld den vollständigen Inhalt; entfernen Sie jeden anderen Wert,
    ausgenommen Abgleichsmerkmal und Kennzeichen, auch wenn Ihr Ziel sie im selben Feld führt (etwa als Tag). Lässt Ihr
    Ziel einen Wert nicht ohne Nachfolger entfernen, ersetzen Sie ihn in einem Aufruf (mehrere solche gemeinsam), erst
    nach den übrigen Entzügen. Nennt die Vorgabe keinen Nachfolger, bleibt der Wert; melden Sie die Ablehnung Ihres
    Ziels, den Ausgang des Auftrags bestimmt das Framework. Kennt Ihr Ziel nur das Ersetzen, senden Sie beim Entzug
    weder zurückgenommene noch neue Werte und ein Feld, das das Ziel bei Fehlen behält, ausdrücklich leer.
  - **Gemeinsame Zielobjekte:** Können Aufträge verschiedener Konten dasselbe Objekt ändern, etwa die Mitglieder einer
    Gruppe, rufen Sie `lockShared` vor jeder Änderung und vor dem Lesen, auf das sie sich stützt. Bilden Sie für
    dasselbe Objekt immer denselben Schlüssel, gleich auf welchem Weg Sie es erreichen. Nach `STOP` schreiben Sie nicht.
    Das Framework erzwingt den Aufruf nicht; allein der Vertragsfall belegt ihn.
  - Weisen Sie in `checkMapping` Attribute ab, über die Ihr Ziel Zustand, Anmeldung oder Rechte eines Kontos steuert.
    Was ein Betrieb bewusst pflegen darf, lassen Sie nur mit Eintrag in `releasedFields` zu; Zustand, Anmeldegeheimnis,
    Mitgliedschaft und Strukturfelder nie.
  - Fehler stehen in `ConnectorFailure`, nicht in Ausnahmen. Sie bewerten weder Berechtigungen noch Lebenszyklus.
  - Verbinden Sie sich allein mit den Gegenstellen der Betreiberbindung; bei einem eigenen Connector erzwingt das
    Framework das nicht, nur der Vertragsfall belegt es.
  - Seien Sie für gleichzeitige Aufrufe verschiedener Konten sicher.
  - Das Testkit führt dafür Vertragsfälle; sie müssen bestehen.
- `TargetReferences` (optional): `find` liest allein und liefert vollständig oder einen Fehler; `remove` entfernt genau
  den genannten Wert, nachdem `lockShared` zugesagt hat, und ersetzt nichts. `within(dn, base)` sagt ohne Verbindung, ob
  `dn` gleich `base` ist oder darunter liegt, nach den Vergleichsregeln Ihres Ziels und nie als Textvergleich vom Ende;
  im Zweifel nein. Ein maskiertes Komma gehört zum Wert und trennt keine Namensteile; ein Attributtyp als OID und sein
  Name gelten als verschieden, dieselbe OID auf beiden Seiten als gleich. Liefert `lockShared` `STOP`, schreibt
  `remove` für diesen Verweis nicht und meldet `KEPT` mit einem Fehler der Klasse `RETRYABLE` und einem `reasonCode`.
  Der Wert des Halters am früheren Distinguished Name ist dieser Name, wie der Aufruf ihn nennt.
  Davon hängt die Grenze zwischen Mandanten ab; das Framework prüft Ihre Antwort nicht. `find` liefert
  keinen Eintrag außerhalb der genannten Basen und löst keine Aliasse auf. Die Zugangsdaten sind die der
  Verweisfunktionen. Das Testkit führt dafür Vertragsfälle.
- `TargetConnector`: Er liest und schreibt Ressourcen einer Fachdomäne an ihrem Ziel; Auftrag, Sperren und Prüfungen
  führt die Provisionierungsbibliothek. Der Deskriptor nennt je Klasse die Operationen und Felder, die er beherrscht.
  Eine Operation, die er dort nicht nennt, weist `apply` mit `CAPABILITY_MISSING` ab, ohne das Ziel aufzurufen.
  - **Leer im Ziel:** Ermitteln Sie am Ziel für jedes Feld (`whenEmpty`) und für die Mitglieder (`membersWhenEmpty`),
    was ein Objekt ohne Eintrag zulässt. `UNRESTRICTED`: Es kann dann etwas zulassen, das es mit einem Eintrag nicht
    zuließe, etwa jede Quelle statt einer. Das gilt auch, wenn es von Produkt, Version oder Konfiguration abhängt.
    `NOT_UNRESTRICTED`: Das ist ausgeschlossen, auch weil das Ziel ein Leeren nicht zulässt. In jedem anderen Fall
    nennen Sie `UNKNOWN`; die Bibliothek behandelt es wie `UNRESTRICTED`. Eine Voreinstellung gibt es nicht.
    `membersWhenEmpty` bleibt genau dann leer, wenn die Klasse weder `ADD_MEMBER` noch `REMOVE_MEMBER` nennt.
  - **Grenzen des Connectors:** Eine Grenze, die allein Ihr Connector prüft, prüft er in jedem `apply` vor
    `beforeWrite` erneut.
  - **Nachweis:** `TargetConnectorContract.run` nimmt Ihre Angaben (`ConnectorContractSetup`) und eine Fabrik, die je
    Fall einen `ConnectorSubject` aus Connector und Mitteln am Ziel (`ConnectorTargetAccess`) aufbaut. Er liefert den
    Bericht und den Nachweis (`ConnectorEvidence`) mit einem Ergebnis je Klasse, Operation und Feld. Der Nachweis gilt
    allein für die Version des Connectors, das Zielprodukt, seine Version und die Konfiguration, die er nennt.
  - **Ihre Mittel am Ziel:** Der Vertrag vergleicht jede Wirkung mit dem Ziel selbst, nicht nur mit dem, was Ihr
    Connector liest. `snapshot` liefert deshalb den wirksamen Inhalt und liest am Connector vorbei, ohne Entwürfe und
    vorgemerkte Änderungen; nach dem Löschen liefert es nichts. `put` setzt genau den übergebenen Inhalt, auch doppelte
    Einträge, Mitglieder, Aktivsein und das Feld außerhalb des Deskriptors; `snapshot` zeigt ihn danach. `calls` zählt
    lesende und schreibende Zielaufrufe Ihres Connectors und die Antworten und Fehlertexte an ihn, die den Wert aus
    `credential` enthielten. Wirkt ein Mittel nicht, ist die Zeile `ERROR`, nicht bestanden. Ob `snapshot`,
    `opensWhenEmpty` und `log` die Wahrheit sagen, prüfen Sie. Kennt Ihr Ziel kein Aktivsein, nennt `snapshot`
    `active = true`.
  - **Schreiben und Entwurf:** `calls` zählt als schreibend nur den Aufruf, der den wirksamen Zustand ändern kann, bei
    einem Entwurf die Übernahme, auch eine abgewiesene oder unbeantwortete. Jeder andere Aufruf zählt als lesend, auch
    Sperren, Füllen, Prüfen, Verwerfen und Freigeben. Das gilt allein für die Zählung; den Ausgang eines stehen
    gebliebenen Entwurfs regelt [SPEC-678](../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek)
    Nr. 1. `WRITE_DELAYED` verzögert die Übernahme.
  - **Sperre:** `beforeNextWrite` löst nach dem letzten Lesen Ihres Connectors aus, auch wenn er dann eine Sperre
    hält. `intervene` ändert das Objekt so, wie es ein anderer Schreiber täte, und meldet `LOCKED_OUT`, wenn das Ziel
    das allein wegen der Sperre abweist. Das ist kein Fehler; der Nachweis nennt es. Jede andere Abweisung ist eine
    Ausnahme. `beforeNextLock` löst aus, unmittelbar bevor Ihr Connector eine Sperre nimmt, die andere Schreiber
    ausschließt. Nimmt er keine, geben Sie ein leeres `AutoCloseable` zurück; die Zeilen „Eingriff vor der Sperre“ und
    „Objekt entsteht vor der Sperre“ sind dann `OMITTED` mit „das Mittel sah keine Sperre“. Steht dieser Vermerk im
    Bericht eines Connectors, der eine Sperre nimmt, meldet Ihr Mittel sie nicht, und der Durchgang belegt nichts. Das
    Testkit erkennt das nicht in jedem Fall; halten Sie den Vermerk gegen die Beschreibung Ihres Connectors.
  - **Zugangsdaten:** Nach `exposeCredential(refused)` enthält jede Antwort Ihres Ziels an den Connector den Wert aus
    `credential`. Zählen Sie ab da jeden Zielaufruf, den auch `calls` zählt, beginnend bei 1, und weisen Sie jeden ab,
    dessen Nummer in `refused` liegt: Er ändert nichts, und sein Fehlertext enthält den Wert ebenso. Welche Art von
    Aufruf es ist, müssen Sie nicht unterscheiden. Das Testkit weist so nacheinander jeden Aufruf von `read`, `list` und
    jeder Operation ab, allein und mit allen folgenden, je in einem eigenen Aufbau aus Ihrer Fabrik. Ihre Fabrik läuft
    deshalb oft; jeder Aufbau beginnt ohne offene Sitzung, Sperre oder Entwurf. Alle Aufbauten dürfen dasselbe Ziel
    nutzen, auch wenn es seine Objekte behält: Das Testkit setzt dann über `put` dieselben Objekte erneut. Ihre Fabrik
    selbst legt nicht bei jedem Aufbau weitere Objekte der Klasse an. Endet die Folge nicht, während der Bestand wächst,
    ist die Zeile `ERROR`. Ändert sich das Ziel, obwohl Ihr Mittel jeden Aufruf abweisen soll, ebenso. Können
    Erfolgsantworten Ihres Ziels keinen freien Text tragen, geben Sie die drei Zeilen zur Antwort als nicht anwendbar
    an.
  - **Nach einer Abweisung:** `read` liefert dann `Unreadable` oder denselben Inhalt wie sonst, nie weniger und nie
    `Absent`. `list` nennt zu keinem Objekt weniger Einträge oder Mitglieder oder ein anderes Aktivsein, auch ohne
    `complete`, und `complete` allein mit jedem Objekt und dessen ganzem Inhalt. `apply` liefert `Applied` allein, wenn
    das Ziel den verlangten Stand führt. Auch Fehlertexte beim Verwerfen und Freigeben gehören weder ins Ergebnis noch
    ins Log, und ebenso wenig der Wert eines Felds mit `secret`.
  - **Ihre Beispielwerte:** `first` und `second` eines Felds sind verschieden. Setzt Ihr Ziel in ein leeres Feld selbst
    einen Wert ein, nennen Sie ihn in `insertedForAll`, wenn er alles erlaubt, oder in `insertedForNone`, wenn er nichts
    erlaubt. `inventoryObjects` ist eine Zahl von Objekten, die `list` auf mindestens zwei Seiten nennt; kommt alles auf
    einer Seite, entfällt die Zeile zum Seitenwechsel mit Grund und belegt nichts. Dasselbe gilt für `acrossPages`.
    Liefert Ihr Ziel große Seiten, verkleinern Sie für den Lauf die Seitengröße Ihres Connectors, statt
    `inventoryObjects` zu erhöhen. Ein Feld mit `changeable = false` versucht der Vertrag zu leeren und zu ändern, wenn
    die Klasse `UPDATE` nennt.
  - **Kennung:** Nennt Ihre Klasse ein `identityField`, erhält jedes `apply` außer `CREATE` die Kennung, die das `read`
    davor dort zeigte, in `targetIdentity`. Mit gesetztem `confirmedState` bleibt `targetIdentity` leer.
  - **Entfallene Zeilen:** `OMITTED` heißt, dass die Zeile nichts belegt; der Bericht nennt den Grund. Lesen Sie diese
    Zeilen, bevor Sie sich auf einen bestandenen Fall berufen.
  - **Nicht anwendbar:** Eine Prüfung nehmen Sie mit `ConnectorNotApplicable` allein dann aus, wenn es ihren Gegenstand
    am Ziel nicht gibt, und nennen den Grund. Dass Ihr Connector oder sein Client sie nicht erfüllen kann, ist keiner.
    Ob der Grund zutrifft, prüfen Sie; das Testkit prüft nur, dass er dasteht.
  - **Keine Werte im Bericht:** Die Meldung einer Ausnahme kann Werte Ihres Ziels tragen. Bericht und Nachweis nennen
    deshalb die Operation des Ports oder das Mittel und je Ausnahme und Ursache Klassenname, Klasse, Methode und Zeile.
    Das gilt auch für einen `java.lang.Error`, die Fabrik und das Schließen des Aufbaus. Nennen Sie in Ihren Gründen
    ebenfalls keinen Wert.
- `ProcessExecution`: `wake` und `cancel` sind idempotent und gelingen erst, wenn die Engine den Auftrag dauerhaft
  angenommen hat. Rufen Sie `advance` mindestens einmal und wiederholen Sie nach Ausnahme oder ausbleibender Antwort
  **ohne Höchstzahl**; folgen Sie `CONTINUE`, `WAIT` mit `delay` (erneut nach `delay`, früher allein nach `wake`) und
  `DONE`. Ein `WAIT` ohne `delay` lesen Sie als Wartezeit der Engine, nie als „allein nach `wake`“, sonst bliebe die
  Ausführung ohne weiteren Aufruf stehen. An die Engine gehen allein Mandant,
  Instanz- und Korrelationskennung; Sie lesen keine Definition und führen keinen fachlichen Zustand. Der Worker, der
  `ProcessStepPort` ruft, liegt im Paket `adapter.driving` desselben Artefakts; keines der beiden Pakete importiert das
  andere. Bieten Sie die Operation nicht über das Netz an. Ungültige Konfiguration weisen Sie beim Erzeugen ab.
  Die Vertragsfälle des Testkits für diesen Port müssen bestehen.
- `ObservabilityPort`: Keine Operation wirft, wartet auf den Empfänger oder verändert ein fachliches Ergebnis; begrenzt
  puffern, bei Überlauf verwerfen; keine eigenen Attributwerte, Tokens oder Secrets hinzufügen; Momentwerte im eigenen
  Exportabstand lesen. Auch dafür führt das Testkit
  Vertragsfälle.
- `AuditKeyProvider`: `keys` und `sign` je Mandant und Installation; Schlüssel eines anderen erscheinen nicht und
  signieren nicht. Ist die Schlüsselverwaltung nicht erreichbar, werfen Sie, nie ein leerer Bestand als Erfolg. Der
  Bestand liegt außerhalb der Datenhaltung. Auch dafür führt das Testkit Vertragsfälle.

## Nachschlagen: Isolationsfälle

| Isolationsfall (A greift auf B zu) | Erwartung |
|---|---|
| Lesen und Suchen mit dem Kontext von A | kein Objekt von B; es gilt als nicht vorhanden |
| Ändern und Löschen eines Objekts von B | scheitert wie bei fehlendem Objekt; B unverändert |
| Eindeutiges Feld mit gleichem Wert in A und B | beide Anlagen gelingen; ein zweites in A scheitert |
| Relation von A nach B | scheitert; keine Relation |
| Aufträge, Outbox, Audit, Absicherung, Löschprotokoll, Tresor | A sieht und ändert nichts von B |
| Ereignis mit `tenantId` von A | Nachricht trägt sie unverändert; ohne das Feld abgewiesen |
| Sperre des Mandanten während einer laufenden Mutation | nach dem Commit der Sperre wird keine Mutation mehr bestätigt |
| Driving Adapter mit Mandant aus Pfad, Header oder Parameter (Mandantenbindung) | für den nicht ausgewiesenen Mandanten `ACCESS_DENIED` |
| Driving Adapter mit Principals eines Ausstellers (Bindung der Aussteller) | für einen Mandanten, für den der Aussteller nicht gilt, `ACCESS_DENIED`; Konfiguration ohne oder mit beiden Angaben abgewiesen |

## Nachschlagen: Fehlerbilder

| Fehlerbild | Ursache | Abhilfe |
|---|---|---|
| `TRANSACTION_ADAPTER_NOT_CONFIGURED`; Datenhaltung unverändert | Kein `UnitOfWork` angebunden | Adapter anbinden |
| `PORT_NOT_CONFIGURED` | Port ohne Adapter oder Module unverträglicher Versionen | Adapter anbinden; Versionen über die BOMs |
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

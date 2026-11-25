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
Zielsystem. Das Framework liefert je Technik einen optionalen Adapter mit; wo Ihre Technik von ihm abweicht, schreiben
Sie den Adapter selbst:

| Ihr Bedarf | Was Sie schreiben |
|---|---|
| Ein anderes Datenbankprodukt als PostgreSQL | einen Driven Adapter für die Ports der Persistenz (Abschnitt 3 und 5) |
| Ein anderer Broker als der mitgelieferte | einen Driven Adapter für den Port des Messagings (Abschnitt 3) |
| Ein eigenes Zielsystem, ein eigener Secret-Speicher, ein eigener Telemetrie-Export | einen Driven Adapter für den jeweiligen Port (Abschnitt 3) |
| Ein eigener Transport, etwa eine REST-Schnittstelle, ein Consumer oder ein Worker | einen Driving Adapter für einen Driving Port (Abschnitt 4) |

Der mitgelieferte Persistenzadapter `blf-persistence-postgresql` bedient PostgreSQL. Weitere Datenbankprodukte
bedienen Adapter, die Sie selbst schreiben; sie erfüllen dieselben Port-Verträge wie der mitgelieferte Adapter.

Ein Adapter ist **austauschbar**: Der Kern und die IAM-Module bleiben unverändert, und dieselben Typmodule und
Regelpakete laufen mit Ihrem Adapter wie mit dem mitgelieferten.

## 2. Was Sie vom Framework bekommen

- **Öffentliche Ports** im Kern und in der Anwendungsschicht. Jeder Port, Driving wie Driven, ist öffentlich,
  dokumentiert und versioniert. Die Ports des Kerns liegen in `blf-api`, die Verträge der IAM-Module in `open-iam-api`.
  Ändert sich ein Port inkompatibel, hebt das Framework seine Version mit einer ausdrücklichen Entscheidung an; Ihr
  Adapter bindet sich an eine veröffentlichte Version.
- **Einen Vertrag je Driven Port:** Vorbedingungen, Nachbedingungen, Fehler sowie Transaktions- und
  Idempotenzsemantik. Er ist die Grundlage Ihres Adapters.
- **Das Testkit `blf-testing`** mit den Vertragsfällen der Ports. Sie lassen sie gegen Ihren Adapter laufen und
  weisen damit nach, dass er den Vertrag erfüllt. Das Testkit ist nur für Ihre Tests bestimmt; Ihr Adapter hängt zur
  Laufzeit nicht von ihm ab.
- **Dieselben Verträge für jeden Adapter:** Der mitgelieferte Adapter besteht dieselben Vertragsfälle wie Ihrer.

Sie brauchen für den Adapter nur öffentliche APIs des Frameworks und keine Kenntnis des Quelltexts. Müssen Sie für
einen Port ein internes Paket einbinden, ist das ein Mangel des Frameworks, den Sie melden.

Binden Sie die Artefakte über das BOM des Frameworks ein: Alle stammen aus demselben Release, und ein Modul aus einer
anderen Version weist der Start ab (`PORT_NOT_CONFIGURED`).

## 3. Einen Driven Adapter schreiben

Ein Driven Adapter setzt einen Port um, den der Kern oder die Anwendungsschicht verlangt: Persistenz, Messaging, Audit,
Observability, Policy, Secret-Verwaltung, Pseudonymisierungsschlüssel und das Zielsystem einer Provisionierung.

### 3.1 Den Port wählen

Suchen Sie den Port, dessen Technik Sie ersetzen: Für ein anderes Datenbankprodukt sind das die Ports der Persistenz,
darunter der Transaktionsadapter `UnitOfWork`; für einen anderen Broker der Port des Messagings. Ein Adapter bedient
einen oder mehrere Ports; legen Sie je Technik ein Artefakt an, das nur von den Ports und Ihrer Technik abhängt.

### 3.2 Den Vertrag lesen

Der Vertrag des Ports legt fest, was Ihr Adapter zusichert. Lesen Sie vor dem ersten Code vier Dinge:

| Frage an den Vertrag | Beispiel |
|---|---|
| Was muss gelten, bevor der Aufruf kommt, und was gilt danach? | ein Objekt trägt nach dem Speichern die nächste Version |
| Welche Fehler meldet der Adapter, und mit welchem Code? | `OBJECT_VERSION_CONFLICT`, `UNIQUENESS_VIOLATED`, `OBJECT_REFERENCED` |
| Welche Transaktionssemantik gilt? | Objekt, Relation, Audit, Ausgangsnachricht und Neuberechnungsauftrag in einer Transaktion |
| Welche Idempotenz gilt? | eine wiederholte Zustellung erzeugt keine doppelte fachliche Wirkung |

Zur Transaktionssemantik: Der Adapter für `UnitOfWork` führt Berechtigungsprüfung, Versionsprüfung, Schema- und
Regelprüfung, die Mutation von Objekt und Relation, das Audit, die Ausgangsnachricht (Outbox) und die Anlage der
Neuberechnungsaufträge atomar aus. Er garantiert den Rollback aller Teile; ein fehlgeschlagener Commit erzeugt keine
bestätigte Nachricht. Der Versand der Ausgangsnachrichten beginnt erst nach dem Commit und darf Duplikate erzeugen;
Verbraucher sind deshalb idempotent.

Melden Sie die Fehler, die der Vertrag nennt, mit seinem Code. Ein Fehler enthält nicht mehr, als der Vertrag vorsieht:
Er nennt weder die Kennung noch die Existenz eines Objekts, das der Aufrufer nicht lesen darf.

### 3.3 Implementieren

- Bilden Sie nur **technische Effekte und Abbildungen** ab: speichern, versenden, lesen, übersetzen. Fachliche
  Entscheidungen, etwa kundenspezifische Regeln, gehören in Regelpakete und Typmodule, nicht in den Adapter.
- Hängen Sie sich nur an öffentliche Ports und Ihre Technik. Der Kern und die IAM-Module hängen nie von Ihrem Adapter
  ab; die Abhängigkeit zeigt vom Adapter zum Port.
- Zugangsdaten holt Ihr Adapter über den Port der Secret-Verwaltung, nie aus dem Quelltext oder einer Datei im
  Repository.
- Verbindungen zu Datenhaltung, Broker und Zielsystemen folgen dem TLS-Profil des Frameworks
  ([TLS-Verbindungen betreiben](betrieb-transportabsicherung.md)).

### 3.4 Die Vertragsfälle gegen den Adapter laufen lassen

Binden Sie `blf-testing` als Testabhängigkeit ein und lassen Sie die Vertragsfälle Ihres Ports gegen den Adapter
laufen. Ein Vertragsfall legt einen Ausgangszustand, einen Aufruf und das erwartete Ergebnis fest: Ergebnis oder
Fehler, den Zustand danach, das Audit, die Wirkung auf die Outbox und, wo der Vertrag es verlangt, eine Wiederholung
des Aufrufs. Für gleiche fachliche Eingaben gelten gleiche Invarianten; technische Kennungen und Uhrzeiten vergleicht
das Testkit nach einer Normalisierung.

- Erfüllt Ihr Adapter den Vertrag, bestehen alle Fälle.
- Verletzt er ihn, etwa die Fehler- oder die Idempotenzsemantik, schlägt der betroffene Fall fehl, und der Bericht
  nennt Port und Fall.

Beheben Sie den Befund im Adapter und wiederholen Sie den Lauf. Erst wenn alle Fälle bestehen,
gilt der Adapter als konform und kommt in eine Komposition.

### 3.5 In die Komposition einbinden

Binden Sie den fertigen Adapter dort an seinen Port, wo Ihr Bootstrap die Ports verdrahtet
([Ports anbinden](komposition.md#22-ports-anbinden)). Fehlt der Adapter, nennt der Start den Fehler:
`TRANSACTION_ADAPTER_NOT_CONFIGURED` für den Transaktionsadapter, sonst `PORT_NOT_CONFIGURED`.

## 4. Einen Driving Adapter schreiben

Ein Driving Adapter übersetzt einen Transport in den Aufruf eines Driving Ports: eine REST-Schnittstelle, einen
Consumer von Ereignissen oder einen Worker. Er ist der Eingang in die Anwendungsfälle des Frameworks.

1. **Driving Port wählen.** Der Port der Laufzeit (`BusinessLogicRuntime`) steht als lokale API in derselben JVM bereit;
   die Anwendungsfälle der IAM-Module liegen in `open-iam-api`. Ein Transport ist optional und keine Voraussetzung für
   `evaluate` oder `validate`.
2. **Transport abbilden.** Ihr Adapter liest die Anfrage des Transports (Pfad, Nachricht, Auftrag), bildet die
   Transport-DTOs auf die Eingaben des Ports ab und bildet das Ergebnis oder den Fehler zurück. Die Eingaben tragen
   `schemaVersion`, `rulePackageVersion` und `correlationId`; Transport- oder IAM-spezifische Typen gehen nicht in die
   API des Frameworks ein.
3. **Nur Driving Ports aufrufen.** Der Adapter ruft Anwendungsfälle über ihren Port auf; Datenhaltung und Driven
   Adapter erreicht er dadurch mittelbar. Ein fachlicher Objektzustand hat genau einen autoritativen Writer; Sie ändern
   ihn ausschließlich über den Port.
4. **Keine Fachregel im Adapter.** Berechtigung, Validierung und Entscheidung liegen im Framework. Ihr Adapter
   authentisiert den Aufrufer (bei einem Token etwa mit dem OIDC-Adapter des Frameworks) und reicht den
   providerneutralen Sicherheitskontext an den Port weiter; er trifft keine eigene Entscheidung über Zugriff oder
   Inhalt.
5. **Fehler abbilden.** Geben Sie die Fehlercodes des Frameworks an den Aufrufer weiter und ordnen Sie sie Ihrem
   Transport zu, etwa einem Statuscode. Ein Consumer, der Ereignisse empfängt, ist idempotent: Eine Nachricht kann
   mehrfach ankommen, und eine Reihenfolge folgt aus dem Nachrichtenschlüssel nicht.

Lassen Sie danach die Vertragsfälle des Testkits gegen den Driving Adapter laufen und binden Sie ihn wie einen Driven
Adapter in die Komposition ein (Abschnitt 3.5).

## 5. Sonderfall Persistenz: ein anderes Datenbankprodukt

Ein Adapter für ein anderes Datenbankprodukt erfüllt dieselben Port-Verträge wie der mitgelieferte, darunter die
Fälle zu `UNIQUENESS_VIOLATED` und `OBJECT_REFERENCED` (Abschnitt 3). Zusätzlich brauchen Sie ein Schema und ein
Verfahren, es zu migrieren. **Wie Ihre Persistenz ihr Schema anlegt und migriert, legt das Framework nicht fest.**
Zwei Dinge gelten auch dann: Den Stand der Typen veröffentlicht nur die Schema-App, und beim Start veröffentlicht und
migriert das Framework nichts, sondern prüft.

Als Hilfe bekommen Sie Artefakte, deren Verwendung kein Zwang ist:

| Baustein | Was Sie damit tun |
|---|---|
| Schemaableitung und Schemadatei | Das Framework leitet aus den Typen eine Schemadatei in einem neutralen Format ab, ohne Datenbank. Sie ist die Grundlage für Ihre DDL. |
| Skriptgenerator | Ein Programm im Build, das aus der Schemadatei die Skripte Ihres Datenbankprodukts erzeugt. Es erfüllt den Vertrag des Skriptgenerators (unten). |
| Runner hinter dem Port `SchemaMigrationRunner` | Er wendet die Skripte in der Schema-App an, in der Reihenfolge ihrer Nummern, und führt einen eigenen Verlauf. |
| Versionszeichen | Die Schema-App schreibt es nach dem erfolgreichen Lauf; es ist die Version des abgeleiteten Persistenzschemas. |
| Prüfung beim Start | Das Framework vergleicht das Versionszeichen mit dem abgeleiteten und startet bei Abweichung nicht. |

**Schemaableitung und Schemadatei.** Ihr Adapter braucht das Schema, das zu den registrierten Typen passt: je Typ eine
Tabelle, je Relation eine Tabelle und die Grundtabellen des Adapters für Ausgangsnachrichten, Audit,
Neuberechnungsaufträge und die veröffentlichten Stände. Dieselben Typen ergeben dieselbe Schemadatei und damit denselben
Digest; er ist die Version des Persistenzschemas. Jede Änderung eines Typs ändert die Datei und den Digest, und beides
wandert in den Lauf der Schema-App.

**Skriptgenerator.** Er hat drei Operationen: `initial` erzeugt das vollständige Schema des Anfangsstands, `diff`
erzeugt das Skript von einem Stand zum nächsten (mit Rücknahme-Skript, wenn er es erzeugt), und das optionale
`compare` vergleicht die Schemadatei mit einer Datenbank, nur lesend. Er läuft im Build, ohne Datenbank und ohne Netz,
und seine Ausgabe ist bei gleichen Eingaben byte-gleich. Erzeugt er eine verlangte Änderung nicht vollständig, meldet er
`BLOCKED` mit Grund und schreibt weder Skript noch Rücknahme-Skript; der Build endet dann mit
`SCHEMA_GENERATION_BLOCKED`. Destruktive Operationen erzeugt er nur, wenn der Build sie zulässt. Sein Bericht nennt
Name und Version des Generators, die Zahl der Anweisungen, die Zahl der destruktiven Operationen, ob das Skript
vollständig in einer Transaktion läuft, und die Spalten, deren Gegenrichtung er nicht erzeugt.

**Runner.** Er erfüllt den Port `SchemaMigrationRunner` mit vier Operationen: `info` (Name und Version), `history`
(Verlauf der angewendeten Skripte mit Prüfsumme), `validate` (Abweichungen zwischen Verlauf und Skriptsatz melden,
ohne etwas zu ändern) und `migrate` (Skripte anwenden). Er wendet die Skripte unverändert und aufsteigend an, scheitert
ein Skript, wendet er keines weiter an, und er schreibt weder Versionszeichen noch veröffentlichte Stände: Das tut
danach die Schema-App. Er läuft im Prozess der Schema-App und nutzt nur die übergebene Verbindung.

**Versionszeichen und Prüfung beim Start.** Nach dem erfolgreichen Lauf des Runners schreibt die Schema-App das
Versionszeichen in derselben Transaktion, die den Stand der Typen veröffentlicht. Beim Start leitet das Framework den
Stand ab und vergleicht ihn mit dem veröffentlichten Stand; der mitgelieferte Adapter liest zusätzlich das
Versionszeichen und weist den Start bei Abweichung mit `SCHEMA_VERSION_MISMATCH` ab, ohne die Datenbank zu ändern. Sehen
Sie dieselbe Prüfung für Ihren Adapter vor, damit er sich wie der mitgelieferte verhält. Eine Abweichung der Struktur
bei unverändertem Versionszeichen erkennt das Framework nicht; diese Prüfung liegt beim Betreiber.

**Nachweis.** Das Testkit liefert für beide Werkzeuge Vertragsfälle und je einen Testbaustein: einen Test-Runner und
einen Test-Generator. Lassen Sie die Fälle gegen Ihren Runner und Ihren Generator laufen wie die Fälle der Ports
(Abschnitt 3.4). Ein Werkzeug, das einen Fall nicht besteht, gehört nicht in die Schema-App.

Wie die Schema-App aus Framework-Teil, Typmodulen, Runner und Skripten entsteht und wie ein Release läuft, steht in
[Typen ohne Neustart veröffentlichen](typen-ohne-neustart-veroeffentlichen.md).

## 6. Typische Fehler und Fehlerbilder

| Fehlerbild | Ursache | Abhilfe |
|---|---|---|
| Der Start endet mit `TRANSACTION_ADAPTER_NOT_CONFIGURED`; die Datenhaltung bleibt unverändert | Es ist keine Implementierung des Ports `UnitOfWork` angebunden | Adapter für `UnitOfWork` in der Komposition anbinden (Abschnitt 3.5) |
| Der Start endet mit `PORT_NOT_CONFIGURED` | Ein erforderlicher Port hat keinen Adapter, oder ein Modul stammt aus einer anderen Version als die übrigen | Adapter für den genannten Port anbinden; alle Artefakte aus demselben Release über das BOM beziehen |
| Ein Vertragsfall des Testkits schlägt fehl | Der Adapter verletzt den Vertrag: Fehler-, Transaktions- oder Idempotenzsemantik, Rollback eines Teils oder ein falscher Fehlercode | Bericht lesen, Port und Fall im Adapter korrigieren, den Lauf wiederholen |
| Der Start endet mit `SCHEMA_VERSION_MISMATCH` | Das Versionszeichen fehlt oder passt nicht zu den abgeleiteten Typen, weil die Schema-App für dieses Release nicht lief | Schema-App mit den Typen dieses Release ausführen, dann starten |
| Der Build endet mit `SCHEMA_GENERATION_BLOCKED` | Ihr Skriptgenerator erzeugt für eine Änderung kein Skript | Befund des Generators lesen und die Änderung so schneiden, dass er sie abbildet |
| Die Schema-App endet mit `SCHEMA_MIGRATION_BLOCKED` | Ein Skript scheiterte, oder Verlauf und Skriptsatz weichen ab | Befund im Bericht lesen, beheben und den Lauf desselben Release wiederholen |
| Der Start endet mit `TYPE_REGISTRATION_INVALID` | Eine Typdeklaration ist ungültig | Typmodul korrigieren, neu bauen |

## 7. Weiterlesen

- [Eine Anwendung aus dem Framework zusammensetzen](komposition.md): die Ports anbinden und den Start prüfen.
- [Typen ohne Neustart veröffentlichen](typen-ohne-neustart-veroeffentlichen.md): die Schema-App mit Runner und
  Skriptgenerator.
- [TLS-Verbindungen betreiben](betrieb-transportabsicherung.md): Verbindungen Ihres Adapters zu Datenhaltung, Broker
  und Zielsystemen.

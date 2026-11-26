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
| Ein anderes Datenbankprodukt als PostgreSQL | einen Driven Adapter für alle Ports der Persistenz (Abschnitt 3 und 5) |
| Ein anderer Broker als der mitgelieferte | einen Driven Adapter für den Port des Messagings und, wenn Sie Ereignisse empfangen, einen Consumer als Driving Adapter im selben Artefakt (Abschnitt 3 und 4) |
| Eine andere Workflow-Engine | einen Driven Adapter für den Port der Prozessausführung (Abschnitt 3) |
| Ein eigenes Zielsystem, ein eigener Secret-Speicher, ein eigener Telemetrie-Export | einen Driven Adapter für den jeweiligen Port (Abschnitt 3) |
| Ein eigener Transport, etwa eine REST-Schnittstelle, gRPC, ein Consumer oder ein Worker | einen Driving Adapter für einen Driving Port (Abschnitt 4) |

Der mitgelieferte Persistenzadapter `blf-persistence-postgresql` bedient PostgreSQL. Weitere Datenbankprodukte
bedienen Adapter, die Sie selbst schreiben; sie erfüllen dieselben Port-Verträge wie der mitgelieferte Adapter.

Ein Adapter ist **austauschbar**: Der Kern und die IAM-Module bleiben unverändert. Dieselben Typmodule und Regelpakete
laufen mit Ihrem Adapter wie mit dem mitgelieferten, sobald er die Vertragsfälle seines Ports besteht (Abschnitt 3.4).

## 2. Was Sie vom Framework bekommen

- **Öffentliche Ports** im Kern und in der Anwendungsschicht. Jeder Port, Driving wie Driven, ist öffentlich,
  dokumentiert und versioniert. Ändert sich ein Port inkompatibel, hebt das Framework seine Version mit einer
  ausdrücklichen Entscheidung an; Ihr Adapter bindet sich an eine veröffentlichte Version.
- **Einen Vertrag je Port:** Vorbedingungen, Nachbedingungen, Fehler sowie Transaktions- und Idempotenzsemantik. Er
  steht in der Dokumentation der öffentlichen API des Ports und in seinen Vertragsfällen und ist die Grundlage Ihres
  Adapters.
- **Das Testkit `blf-testing`** mit den Vertragsfällen der Ports. Sie lassen sie gegen Ihren Adapter laufen und
  weisen damit nach, dass er den Vertrag erfüllt (Abschnitt 3.4). Das Testkit ist nur für Ihre Tests bestimmt; Ihr
  Adapter hängt zur Laufzeit nicht von ihm ab.
- **Dieselben Verträge für jeden Adapter:** Der mitgelieferte Adapter besteht dieselben Vertragsfälle wie Ihrer.

Sie brauchen für den Adapter nur öffentliche APIs des Frameworks und keine Kenntnis des Quelltexts. Das Framework weist
im Release einen Port ab, den Sie nur über ein internes Paket erreichen; einen solchen Weg sollen Sie nicht gehen.

### 2.1 Wo die Ports liegen

Ein Port liegt in einem Modul des Kerns oder in dem IAM-Modul seiner Fachlichkeit, nie in einem Adaptermodul:

| Art | Port | Modul |
|---|---|---|
| Driving | `BusinessLogicRuntime` (Auswertung und Validierung als lokale API) und die weiteren Ports des Kerns | `blf-api` |
| Driving | die Anwendungsfälle der IAM-Module (Identität, Zugriff, Governance, Provisionierung) | `open-iam-api` |
| Driven | Persistenz (Objekt- und Relationsspeicher mit `UnitOfWork`, Outbox, Audit, Aufträge, Löschprotokoll), Messaging, Prozessausführung, Observability, Policy, `SecretProvider`, `PseudonymKeyProvider`, `PseudonymVault`, `DeletionLogArchive` | `blf-api` |
| Driven | `ProvisioningTarget`, das Zielsystem einer Provisionierung | `open-iam-provisioning` |

Die Dokumentation der öffentlichen API nennt je Port Art, Modul und Vertrag. Für die Persistenz eines anderen
Datenbankprodukts setzen Sie alle Persistenz-Ports um, auch den `PseudonymVault` und das Löschprotokoll: Auch für sie
gibt es Vertragsfälle.

Binden Sie die Artefakte über das BOM des Frameworks ein: `blf-bom` für den Kern und `open-iam-bom` für die IAM-Module.
Die Group-ID ist `io.github.pt9912.openiam`; das Maven-Repository nennt die Release-Dokumentation. Alle Artefakte
stammen aus demselben Release, und ein Modul aus einer anderen Version weist der Start ab (`PORT_NOT_CONFIGURED`).

## 3. Einen Driven Adapter schreiben

Ein Driven Adapter setzt einen Port um, den der Kern oder die Anwendungsschicht verlangt: Persistenz, Messaging,
Prozessausführung, Audit, Observability, Policy, Secret-Verwaltung, Pseudonymisierungsschlüssel und das Zielsystem
einer Provisionierung.

### 3.1 Den Port wählen

Suchen Sie den Port, dessen Technik Sie ersetzen (Abschnitt 2.1): Für ein anderes Datenbankprodukt sind das die Ports
der Persistenz, darunter der Transaktionsadapter `UnitOfWork`; für einen anderen Broker der Port des Messagings; für
eine andere Workflow-Engine der Port der Prozessausführung. Ein Adapter bedient einen oder mehrere Ports; legen Sie je
Technik ein Artefakt an, das nur von den Ports und Ihrer Technik abhängt.

### 3.2 Den Vertrag lesen

Der Vertrag des Ports legt fest, was Ihr Adapter zusichert. Lesen Sie vor dem ersten Code vier Dinge:

| Frage an den Vertrag | Beispiel |
|---|---|
| Was muss gelten, bevor der Aufruf kommt, und was gilt danach? | ein Objekt trägt nach dem Speichern die nächste Version |
| Welche Fehler meldet der Adapter, und mit welchem Code? | `OBJECT_VERSION_CONFLICT`, `UNIQUENESS_VIOLATED`, `OBJECT_REFERENCED` |
| Welche Transaktionssemantik gilt? | Objekt, Relation, Audit und Ausgangsnachricht in einer Transaktion |
| Welche Idempotenz gilt? | eine wiederholte Zustellung erzeugt keine doppelte fachliche Wirkung |

Zur Transaktionssemantik: Der Adapter für `UnitOfWork` führt Berechtigungsprüfung, Versionsprüfung, Schema- und
Regelprüfung, die Mutation von Objekt und Relation, das Audit und die Ausgangsnachricht (Outbox) atomar aus. Er
garantiert den Rollback aller Teile; ein fehlgeschlagener Commit erzeugt keine bestätigte Nachricht. Die Anlage der
Neuberechnungsaufträge gehört in der Embedded Runtime zu diesem Commit; in einer verteilten Komposition legt ein
Verbraucher sie aus den Ereignissen an und dedupliziert sie (siehe
[Verteilte Komposition](komposition.md#3-verteilte-komposition-mehrere-unabhängige-services)). Der Versand der
Ausgangsnachrichten beginnt erst nach dem Commit und darf Duplikate erzeugen; Verbraucher sind deshalb idempotent.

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
- die Mittel, den Ausgangszustand eines Falls im Adapter herzustellen und den Zustand nach dem Aufruf zu lesen,
- die Testinstanz, die Ihr Adapter braucht, etwa eine Datenbank, einen Broker oder ein Zielsystem; sie stellen Sie
  selbst bereit,
- für die Fehler- und Idempotenzfälle die Fehlerinjektion, die der Einstieg anbietet.

Ein Vertragsfall legt einen Ausgangszustand, einen Aufruf und das erwartete Ergebnis fest: Ergebnis oder Fehler, den
Zustand danach, das Audit, die Wirkung auf die Outbox und, wo der Vertrag es verlangt, eine Wiederholung des Aufrufs.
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

Auch für einen Driving Adapter gibt das Testkit die Fälle vor, hier als Szenarien gegen den Driving Port. Sie rufen sie
über denselben Einstieg wie in Abschnitt 3.4 auf. Ihr Adapter besteht, wenn seine Aufrufe des Driving Ports die
erwarteten Ergebnisse liefern; weicht ein Ergebnis ab, schlägt das betroffene Szenario fehl. Danach binden Sie ihn wie
einen Driven Adapter in die Komposition ein (Abschnitt 3.5).

## 5. Sonderfall Persistenz: ein anderes Datenbankprodukt

Ein Adapter für ein anderes Datenbankprodukt erfüllt dieselben Port-Verträge wie der mitgelieferte, darunter die
Fälle zu `UNIQUENESS_VIOLATED` und `OBJECT_REFERENCED` (Abschnitt 3). Zusätzlich brauchen Sie ein Schema und ein
Verfahren, es zu migrieren. **Wie Ihre Persistenz ihr Schema anlegt und migriert, legt das Framework nicht fest.**
Zwei Dinge gelten auch dann: Den Stand der Typen veröffentlicht nur die Schema-App, und beim Start veröffentlicht und
migriert das Framework nichts, sondern prüft.

**Grenze.** Die Schema-App des Frameworks leitet die Schemadatei mit dem Adapter für PostgreSQL ab und veröffentlicht
Snapshots und Versionszeichen in dessen Schema. Für ein anderes Produkt bietet das Framework dafür keinen Port. Das
Grundschema und die Typabbildung Ihres Dialekts, die Veröffentlichung der Snapshots, das Versionszeichen und seine
Prüfung beim Start setzen Sie in Ihrem Adapter und Ihrer Schema-App selbst um. Die Vertragsfälle der Ports prüfen diese
Teile nicht. Der **Dialekt** gehört zu Ihrem Adapter: Er gibt ihn an, der Skriptgenerator erhält ihn als Eingabe
`dialect`, und ein Aufrufer wählt ihn nicht.

Als Hilfe bekommen Sie Artefakte, deren Verwendung kein Zwang ist:

| Baustein | Was Sie damit tun |
|---|---|
| Schemaableitung und Schemadatei | Der Framework-Teil der Schema-App leitet aus den Typen mit seinem Kommando `derive` eine Schemadatei in einem neutralen Format ab, ohne Datenbank. Sie ist die Grundlage für Ihre DDL. |
| Skriptgenerator | Ein Programm im Build, das aus der Schemadatei die Skripte Ihres Datenbankprodukts erzeugt. Es erfüllt den Vertrag des Skriptgenerators (unten). |
| Runner hinter dem Port `SchemaMigrationRunner` | Er wendet die Skripte in der Schema-App an, in der Reihenfolge ihrer Nummern, und führt einen eigenen Verlauf. |
| Versionszeichen | Die Schema-App schreibt es nach dem erfolgreichen Lauf; es ist die Version des abgeleiteten Persistenzschemas. |
| Prüfung beim Start | Der mitgelieferte Adapter vergleicht das Versionszeichen mit dem abgeleiteten und startet bei Abweichung nicht; für Ihren Adapter sehen Sie sie selbst vor. |

**Schemaableitung und Schemadatei.** Ihr Adapter braucht das Schema, das zu den registrierten Typen passt: je Typ eine
Tabelle, je Relation eine Tabelle und die Grundtabellen des Adapters für Ausgangsnachrichten, Audit,
Neuberechnungsaufträge, Löschprotokoll, Tresor und die veröffentlichten Stände. Dieselben Typen ergeben dieselbe
Schemadatei und damit denselben Digest; er ist die Version des Persistenzschemas. Jede Änderung eines Typs ändert die
Datei und den Digest, und beides wandert in den Lauf der Schema-App. Das Format der Datei trägt die Version `1.0`
(`schema_format`); die Spezifikation nennt die Quelle seiner Beschreibung.

**Skriptgenerator.** Er ist ein Programm in einem Container, dessen Image Sie per Digest festlegen, und er hat drei
Operationen: `initial` erzeugt das vollständige Schema des Anfangsstands, `diff` erzeugt das Skript von einem Stand
zum nächsten (mit Rücknahme-Skript, wenn er es erzeugt), und das optionale `compare` vergleicht die Schemadatei mit
einer Datenbank; es liest über die übergebene Verbindung nur Katalog und Metadaten und ändert nichts. `initial` und
`diff` laufen im Build ohne Datenbank und ohne Netz, und ihre Ausgabe ist bei gleichen Eingaben byte-gleich.
Weitere Regeln, die Ihr Generator besteht:

- Erzeugt er eine verlangte Änderung nicht vollständig, meldet er `BLOCKED` mit Grund und schreibt weder Skript noch
  Rücknahme-Skript; der Build endet dann mit `SCHEMA_GENERATION_BLOCKED`. Er lässt kein Objekt still aus.
- Destruktive Operationen erzeugt er nur, wenn der Build sie zulässt.
- Ein CHECK der Form `<spalte> IN (…)` an einer Textspalte ist die Werteliste der Spalte: Eine geänderte Liste ersetzt
  den CHECK unter seinem Namen, dieselben Werte in anderer Reihenfolge ergeben keine Anweisung.
- Er übernimmt jeden Namen der Schemadatei unverändert und setzt Bezeichner so, dass ein reserviertes Wort Ihres
  Dialekts das Skript nicht bricht.
- Ein Skript enthält weder `BEGIN` noch `COMMIT`; der Bericht nennt, ob jede Anweisung in einer Transaktion läuft.

Sein Bericht nennt Name und Version des Generators, die Zahl der Anweisungen, die Zahl der destruktiven Operationen,
ob das Skript vollständig in einer Transaktion läuft, und die Spalten, deren Gegenrichtung er nicht erzeugt.

**Form der Skripte.** Der Build legt die Skripte im Verzeichnis `schema/` des Repositories Ihrer Anwendung ab:
`V<n>__<beschreibung>.sql` für das Skript mit der Nummer `n`, `rollback/R<n>__<beschreibung>.sql` für das
Rücknahme-Skript, `states/S<n>__<beschreibung>.yaml` für die Schemadatei des Zielstands und `reports/` für die Berichte
des Generators. Das Manifest nennt je Skript Nummer, Datei, SHA-256, Phase, Digest des Persistenzschemas, Zahl der
Anweisungen und der destruktiven Operationen und den Digest des Berichts, dazu den Dialekt und die Angaben zum
Generator. Ihr Runner erhält Nummer, Name und Inhalt jedes Skripts als Satz der Skripte.

**Runner.** Er erfüllt den Port `SchemaMigrationRunner` mit vier Operationen: `info` (Name und Version), `history`
(Verlauf der angewendeten Skripte mit Prüfsumme), `validate` (Abweichungen zwischen Verlauf und Skriptsatz melden,
ohne etwas zu ändern) und `migrate` (Skripte anwenden). Er wendet die Skripte unverändert und aufsteigend an, scheitert
ein Skript, wendet er keines weiter an, und er schreibt weder Versionszeichen noch veröffentlichte Stände: Das tut
danach die Schema-App. Eine Ausnahme: Beim ersten Skript führt er die Anweisungen aus, die die Schema-App ihm als
`firstScriptWrite` übergibt, in derselben Transaktion nach den Anweisungen des Skripts. Er läuft im Prozess der
Schema-App und nutzt nur die übergebene Verbindung.

**Versionszeichen und Prüfung beim Start.** Nach dem erfolgreichen Lauf des Runners schreibt die Schema-App das
Versionszeichen in derselben Transaktion, die den Stand der Typen veröffentlicht. Es hält genau eine Zeile mit dem
Digest des Persistenzschemas, der Phase, dem Ausgangsstand des Laufs, dem Zeitpunkt, Name und Version des Runners, dem
Digest des Manifests und der Liste der angewendeten Skripte mit SHA-256 und Prüfsumme des Runners. Beim Start leitet das
Framework den Stand ab und vergleicht ihn mit dem veröffentlichten Stand; der mitgelieferte Adapter liest zusätzlich
das Versionszeichen und weist den Start bei Abweichung mit `SCHEMA_VERSION_MISMATCH` ab, ohne die Datenbank zu ändern.
Für Ihren Adapter sehen Sie dieselbe Prüfung selbst vor, damit er sich wie der mitgelieferte verhält. Eine Abweichung
der Struktur bei unverändertem Versionszeichen erkennt das Framework nicht; diese Prüfung liegt beim Betreiber.

**Nachweis.** Das Testkit macht die Vertragsfälle für Runner und Generator auf demselben Weg zugänglich wie die der
Ports und enthält je einen Test-Runner und einen Test-Generator. Beide sind Prüfbausteine für Ihre Schema-App, keine
Prüflinge: Mit ihnen prüfen Sie Ihre Abläufe, ohne Ihren eigenen Runner oder Generator zu brauchen. Lassen Sie die
Fälle gegen Ihren Runner und Ihren Generator laufen wie die Fälle der Ports (Abschnitt 3.4). Ein Werkzeug, das einen
Fall nicht besteht, gehört nicht in die Schema-App.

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
- [TLS-Verbindungen betreiben](betrieb-transportabsicherung.md): das TLS-Profil, nach dem Sie die Verbindungen Ihres
  Adapters zu Datenhaltung, Broker und Zielsystemen ausrichten.

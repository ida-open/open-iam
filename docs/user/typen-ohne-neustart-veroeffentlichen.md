# Typen ohne Neustart veröffentlichen: den Framework-Teil der Schema-App einsetzen

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist die
[Spezifikation](../../spec/spezifikation.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Entwickler/Integrator, der die Schema-App seiner Anwendung zusammensetzt (Abschnitte 1 bis 3),
und für den Plattformbetreiber, der sie ausführt (Abschnitte 2 bis 8). Die Beispiele sind Platzhalter und enthalten
keine Zugangsdaten.

**Was das Framework liefert:** keine fertige Schema-App, sondern ihren Framework-Teil. Die Schema-App entsteht erst in
Ihrer Anwendung, wenn Sie den Framework-Teil mit den Typen Ihrer Anwendung zu einem Programm zusammensetzen. Ein
Beispiel für eine solche Schema-App und ihre Bereitstellung steht in der Dokumentation der Referenzanwendung
([Beispiel der Referenzanwendung](../referenzanwendung/kubernetes-helm.md)); es ist keine Vorgabe.

## 1. Was Sie zusammensetzen

Die Schema-App ist ein eigenes Programm neben Ihrer Anwendung, mit eigener Datenbankrolle. Sie leitet aus den Typen
eines Release das Persistenzschema ab, migriert die Datenbank des mitgelieferten Persistenzadapters (PostgreSQL; für
ein anderes Produkt siehe [Einen eigenen Adapter schreiben](eigenen-adapter-schreiben.md), Abschnitt 5) und
veröffentlicht den Stand der Typen, damit das Framework in der laufenden Anwendung ihn ohne Neustart übernimmt. Nur sie
veröffentlicht und migriert; das Framework in Ihrer Anwendung führt nie DDL aus, auch nicht beim Start.

Sie setzen aus vier Teilen ein Programm zusammen (Kommandozeile, ein Prozess je Lauf):

| Teil | Woher |
|---|---|
| Framework-Teil der Schema-App mit dem Port `SchemaMigrationRunner` | liefert das Framework |
| Typmodule Ihrer Anwendung und der IAM-Module, die Sie einsetzen | Ihre Anwendung und das Framework |
| ein Runner, der den Port `SchemaMigrationRunner` erfüllt, mit dem Treiber Ihres Datenbankprodukts | Ihre Wahl |
| die Skripte und das Manifest des Release | Ihr Build, mit einem Skriptgenerator Ihrer Wahl |

Die Schema-App enthält keinen Skriptgenerator, keine Geschäftslogik, keinen Driving Adapter, keinen Worker und keine
Regel-Engine, und sie läuft nie im Prozess Ihrer Anwendung. Welchen Runner und Generator Sie wählen,
legt das Framework nicht fest. Die Wahl ändert weder die Form der Skripte noch die Prüfungen, die Berichte oder die
Betriebsregeln in dieser Anleitung. Jedes Werkzeug muss die Verträge seines Ports bestehen; wie, steht in der
Spezifikation. Für ein anderes Datenbankprodukt als PostgreSQL schreiben Sie
den Adapter selbst ([Einen eigenen Adapter schreiben](eigenen-adapter-schreiben.md), Abschnitt 5).

## 2. Ein Release veröffentlichen

Ein Release durchläuft fünf Stufen. Die ersten drei laufen in Ihrem Build, die vierte führt der Betreiber aus, die
fünfte ist der Start Ihrer Anwendung:

1. Ableiten: aus den Typen entstehen die Snapshots, ihre Digests und die Schemadatei, ohne Datenbank.
2. Skripte erzeugen: der Generator erzeugt aus der Schemadatei die Skripte des Release.
3. Image bauen: Skripte, Manifest, Typmodule, Runner und Framework-Teil kommen in das Programm.
4. Lauf der Schema-App: Prüfungen, Migration, Versionszeichen und Veröffentlichung der Snapshots.
5. Start der Anwendung in der neuen Version: Das Framework veröffentlicht und migriert dabei nichts, sondern prüft
   nur.

**Die einzige Vorgabe an den Betrieb:** Stufe 4 ist abgeschlossen, bevor Stufe 5 beginnt. Zwischen beiden liegt kein
weiterer Migrationsschritt, die Schema-App migriert selbst.

**Was beim Start geschieht:** Das Framework vergleicht den Stand der Typen im Code mit dem veröffentlichten Stand.
Passt er nicht, startet die Anwendung nicht (`SCHEMA_VERSION_MISMATCH`, es gibt keinen Rückfall). Eine Instanz, die
mit einem älteren Release neu startet, nachdem ein neuer Stand veröffentlicht ist, startet also nicht; die laufenden
Instanzen bleiben unberührt. Sind die Typen eines Release unverändert, startet das Framework ohne neuen Lauf der
Schema-App.

**Was in laufenden Instanzen geschieht:** Jede Instanz prüft in einem festen Abstand, ob ein neuer Stand
veröffentlicht ist (Voreinstellung 60 Sekunden, einstellbar ab 1 Sekunde über `SCHEMA_RELOAD_INTERVAL`); die
Veröffentlichung beschleunigt das nur. Ein neuer Stand wird geprüft und dann ganz oder gar nicht aktiv. Auswertungen,
die danach beginnen, nutzen ihn; laufende bleiben auf ihrem Stand. Neue Felder sind sofort über die generischen
Schnittstellen, Regeln und die Pseudonymisierung nutzbar. Der typisierte Zugriff im Code braucht weiterhin ein neues
Release Ihrer Anwendung. Scheitert das Nachladen, bleibt der bisherige Stand aktiv, und das Framework ändert die
Datenbank dabei nie (Abschnitt 8).

**Wiederholbar:** Ein Lauf mit demselben Release ändert nichts, wenn der Stand schon veröffentlicht ist und kein
Skript aussteht. Zwei Läufe gleichzeitig sind ausgeschlossen: Ein zweiter Lauf endet mit Exit 2. Ein fehlgeschlagener
Lauf lässt das Versionszeichen unverändert; die Wiederholung desselben Release setzt ihn fort.

## 3. Die Kommandos der Schema-App

| Kommando | Wann | Wirkung |
|---|---|---|
| `derive` | im Build | leitet Snapshots, Digests und Schemadatei ab, ohne Datenbank |
| `plan` | vor dem Lauf | ändert die Datenbank nicht und nennt die ausstehenden Skripte |
| `migrate` | beim Release | wendet die Skripte an und veröffentlicht den Stand |
| `rollback` | bei einer Rücknahme | nimmt das Schema als Vorwärtskorrektur zurück (Abschnitt 6) |
| `approve` | vor `migrate` | legt eine Freigabe an (Abschnitt 4) |

**`plan` vor `migrate`:** Der Bericht `SchemaMigrationPlan` nennt je ausstehendem Skript den Umfang, ob es destruktive
Operationen enthält, ob es umkehrbar ist, und welche Freigaben der Lauf braucht. Er bricht an einer fehlenden Freigabe
nicht ab, sondern nennt sie. Ein anderer Befund beendet `plan` wie den Lauf selbst, mit demselben Code und derselben
Exit-Nummer.

**Berichte und Exit:** `migrate`, `rollback` und `approve` liefern den Bericht `SchemaMigrationReport`. Beide Berichte
gehören zum Nachweis des Release und sind mit ihrem SHA-256 zu archivieren. Exit 2 bedeutet einen Abbruch ohne
Änderung der Datenbank wegen ungültiger Eingabe oder Umgebung: etwa ein falscher Parameter, eine ungültige
Konfiguration, eine Prüfsumme, die nicht zum Release passt, ein zweiter gleichzeitiger Lauf oder eine TLS-Abweichung,
die sich nicht auditieren lässt.

**Reihenfolge der Prüfung im Lauf:** Zuerst alles, was keine Datenbank braucht (Typen laden und prüfen, Stände
ableiten, Prüfsummen vergleichen), dann die Berechtigung, dann die Schritte, die die Datenbank nur lesen, dann die
Skripte, zuletzt in einer Transaktion Versionszeichen, Veröffentlichung, Audit-Ereignis und das Ereignis
`SchemaPublished.v1`.

## 4. Berechtigung und Freigabe

**Berechtigung:** Jeder Lauf von `plan`, `migrate`, `rollback` und `approve` trägt den Access Token des startenden
Principals, den die Schema-App wie das Framework prüft. `plan`, `migrate` und `rollback` verlangen `schema.publish`;
es gilt Deny by default, die Policy ist Teil der Konfiguration der Schema-App. Ohne die Berechtigung endet der Lauf
mit `ACCESS_DENIED`, bevor er Typen, Verlauf oder Bestand liest, und wird als Ablehnung auditiert, soweit die
Datenbank erreichbar ist. Kein Kommando nimmt einen zweiten Token oder einen Principal als Parameter an.

**Wann ein zweiter Principal freigeben muss (Vier-Augen-Regel):**

- bei einem Lauf mit einer destruktiven Operation (ein Skript, dessen Manifest destruktive Operationen ausweist,
  und der Build des Release hat sie mit `SCHEMA_ALLOW_DESTRUCTIVE = true` erzeugt; Voreinstellung `false`),
- bei einem Lauf, der die Pseudonymisierung eines bestehenden Attributs einführt oder wechselt.

**So geben Sie frei:**

1. Ein anderer Principal als der, der den Lauf startet, führt vorab `approve` aus, mit `--kind DESTRUCTIVE` oder
   `--kind PSEUDONYMIZATION` und der Phase (`--phase`, Voreinstellung `expand`). Er braucht die Berechtigung
   `schema.destructive.approve` bzw. `schema.pseudonymization.approve`.
2. Die Freigabe gilt für genau ein Release und eine Phase, also nur für ein Programm mit demselben Manifest und
   denselben Ständen der Typen, und genau einmal. Sie verfällt nach 24 Stunden (`SCHEMA_APPROVAL_TTL`, einstellbar von
   5 Minuten bis 7 Tagen). Ein gescheiterter Lauf verbraucht sie nicht.
3. Dann startet der Principal `migrate`. Fehlt die Freigabe, ist sie abgelaufen oder hat der Starter sie selbst
   gegeben, endet der Lauf mit `SCHEMA_MIGRATION_BLOCKED` (destruktiv) bzw. `SCHEMA_CHANGE_NOT_APPROVED`
   (Pseudonymisierung), und die Datenbank bleibt unverändert.

Braucht der Stand keine Freigabe der verlangten Art, legt `approve` keinen Datensatz an und sagt das im Bericht. Das
ist kein Fehler.

## 5. Inkompatible Änderungen: Expand und Contract

Eine Änderung, die der bisherige Stand nicht lesen kann (etwa ein neues Pflichtfeld oder ein entferntes Attribut), ist
nur mit einer Migrationsstrategie `@MigratesFrom` zulässig und läuft in zwei Läufen von `migrate`:

1. **`expand`** (`--phase expand`, die Voreinstellung): Die Struktur wird erweitert und nichts verengt. Ein
   Attribut, das die Strategie auffüllt, trägt in der Datenbank noch keine Pflicht, entfernte Attribute und Typen
   bleiben bestehen. Die Schema-App veröffentlicht den neuen Stand und legt einen `SchemaMigrationRun` an, den der
   Worker Ihrer Anwendung in Gruppen abarbeitet. Alter und neuer Stand sind bis zum Abschluss gleichzeitig lesbar.
2. **`contract`** (`--phase contract`): Erst wenn der `SchemaMigrationRun` des betroffenen Typs abgeschlossen ist
   (`COMPLETED`), verengt dieser Lauf die Struktur (Pflicht, Entfernen). Vorher weist er sich mit
   `SCHEMA_MIGRATION_BLOCKED` ab. Destruktive Operationen laufen nur, wenn der Build die Skripte mit
   `SCHEMA_ALLOW_DESTRUCTIVE = true` erzeugt hat, und mit der Freigabe aus Abschnitt 4.

**Welche Änderungen kompatibel sind:**

- Kompatibel sind die Erweiterung von `@Decimal` (`scale` wird nicht kleiner, und die Stellen vor dem Komma,
  `precision − scale`, werden nicht weniger), eine größere Höchstlänge (`@Size(max)`) und ihr Wegfall, eine kleinere
  oder entfallene Mindestlänge (`@Size(min)`) und eine weitere Kardinalität.
- Inkompatibel sind jede andere Änderung von `@Decimal`, eine kleinere oder neue Höchstlänge, eine größere oder neue
  Mindestlänge und eine engere Kardinalität. Eine inkompatible Änderung von `@Decimal` deckt keine Migrationsstrategie
  ab; die Schema-App weist sie in Stufe 4 mit `SCHEMA_INCOMPATIBLE` ab.

**Ob der Build ein Skript erzeugt:** Das hängt an Ihrem Skriptgenerator. Erzeugt er für eine Änderung kein Skript,
auch nicht für eine kompatible, meldet er `BLOCKED`, und Stufe 2 endet mit `FAIL` und `SCHEMA_GENERATION_BLOCKED`. Der
Befund übernimmt Grund und Diagnosen des Generators und nennt je betroffener Spalte Tabelle, Spalte, Typ und Attribut;
es entsteht kein Skript, und das Manifest bleibt unverändert.

Braucht keine Änderung eine Strategie, sind beide Phasen gleich, und ein Lauf genügt. Beim gestaffelten Austausch der
Instanzen (Rolling Update) gilt dieselbe Reihenfolge: Instanzen des alten und des neuen Release laufen gleichzeitig,
sobald der Stand veröffentlicht ist, und jede arbeitet mit dem Stand, den sie aktiv hat. Ein Release, das eine nicht
mehr lesbare Struktur erwartet, ist nur über Expand und Contract zulässig.

## 6. Rücknahme

In der Voreinstellung wird ein früherer Stand der Typen nicht veröffentlicht. Eine Rücknahme ist nur mit zulässig,
wenn der Build des Release sie mit `SCHEMA_ALLOW_ROLLBACK = true` erzeugt, und sie ist ein Release, dessen Typmodule
den vorigen Stand ergeben:

1. Bauen Sie das Programm aus dem vorigen Stand der Typmodule. Der Generator erzeugt die Differenz vom aktuellen
   zum vorigen Stand.
2. Prüfen Sie mit `plan`, ob die Rücknahme destruktive Operationen enthält.
3. Führen Sie `rollback` aus. Es braucht dieselbe Berechtigung und dieselben Freigaben wie `migrate`.

`rollback` nimmt das Schema als Vorwärtskorrektur zurück und veröffentlicht die Snapshots des vorigen Stands erneut.
Eine laufende Instanz übernimmt ihn beim Nachladen.

**Was `rollback` voraussetzt:** Eine Rücknahme setzt den Stand voraus, den sie zurücknimmt. Sie wendet keine
Migrationsstrategie an und legt keinen Migrationslauf an. In den folgenden Fällen bleiben Schema, Versionszeichen,
Stände und Bestand unverändert:

- Steht außer dem Skript der Rücknahme ein weiteres aus (etwa weil ein Lauf des zurückzunehmenden Release nicht
  abgeschlossen ist), endet `rollback` vor jeder Änderung mit `SCHEMA_MIGRATION_BLOCKED` und nennt die ausstehenden
  Skripte. Abhilfe: zuerst den Stand herstellen, den die Rücknahme zurücknimmt (den Lauf `migrate` des
  zurückzunehmenden Release wiederholen), danach `rollback` erneut starten.
- Ist das zurückzunehmende Release eines mit Migrationsstrategie und bisher nur mit `expand` gelaufen, steht das
  Skript seiner Phase `contract` aus, und `rollback` endet ebenso. Eine Rücknahme aus dem Stand nach `expand` legt die
  Spezifikation nicht fest. Der Weg zurück: den Migrationslauf bis `COMPLETED` abschließen, den Lauf mit `contract`
  starten und danach `rollback`.
- Verletzt der Bestand eine Bedingung des früheren Stands, die die Schemadatei nicht selbst als Constraint ausdrückt
  (Wertebereich, Länge eines nicht pseudonymisierten Texts, Länge einer Liste, Kardinalität einer Relation,
  `precision` und `scale` eines `decimal`), zählt die Schema-App das vor jeder Änderung, ohne Werte auszulesen.
  `rollback` endet mit `SCHEMA_MIGRATION_BLOCKED` und nennt Typ, Attribut bzw. Relation, Bedingung und Anzahl.
  Abhilfe: den Bestand über die Anwendung so ändern, dass er den früheren Stand erfüllt, und `rollback` erneut
  starten.
- Verengt der frühere Stand die Länge eines pseudonymisierten Attributs, endet `rollback` stets vor jeder Änderung mit
  `SCHEMA_MIGRATION_BLOCKED` und nennt Typ und Attribut, auch wenn jeder Wert passt: Die Datenbank trägt nur das
  Pseudonym, und für die Prüfung wird kein Klartext zurückgeführt. Eine Abhilfe über den Bestand gibt es nicht; wer
  zurück muss, braucht ein Release, das die Länge des aktiven Stands behält.
- Verletzt der Bestand einen Constraint der Schemadatei des früheren Stands (Pflichtfeld, eindeutiger Index, CHECK
  einer Werteliste), etwa weil Objekte einen Wert tragen, den der frühere Stand nicht kennt, scheitert das Skript der
  Rücknahme und ist zurückgerollt. `rollback` endet mit `SCHEMA_MIGRATION_BLOCKED`.
- Ändert der frühere Stand die Pseudonymisierung eines Attributs, endet `rollback` vor jeder Änderung mit
  `SCHEMA_INCOMPATIBLE`, auch wenn kein Bestand betroffen ist.

`plan` führt dieselben Prüfungen aus und endet bei einem Befund einer Rücknahme wie `rollback`, mit demselben Code und
derselben Exit-Nummer; die Datenbank bleibt unverändert. Die Rücknahme ändert keinen Bestand; eine Bereinigung braucht
ein eigenes Release mit Migrationsstrategie.

**Nicht umkehrbare Skripte:** Erzeugt der Generator die Gegenrichtung eines Skripts nicht, kennzeichnet das Manifest
das Skript je betroffener Spalte als nicht umkehrbar, mit dem Grund des Generators, und `plan` nennt das Skript als
nicht umkehrbar. Wer eine solche Migration ausrollt, liest `plan` vorher: Danach führt kein Weg zurück außer einem
Release, das den erweiterten Stand behält. Ein Release der Rücknahme hinter einem solchen Skript entsteht im Build
nicht.

**Reihenfolge von Anwendung und Schema:** Das Framework legt sie nicht fest. Sie können das Schema zuerst zurücknehmen
und danach die Anwendung auf das vorige Release setzen: Laufende Instanzen übernehmen den Rücknahme-Stand beim
Nachladen, eine Instanz des aktuellen Release, die in dieser Zeit neu startet, startet nicht. Oder Sie nehmen zuerst
die Anwendung zurück und starten danach `rollback`: Instanzen des vorigen Release starten erst, wenn das
Versionszeichen zurückgesetzt ist, und sind bis dahin nicht bereit. Das Rücknahme-Skript, das der Generator mitliefern
kann, führt die Schema-App nie aus.

## 7. Datenbankrolle und Verbindung

**Rolle der Schema-App:** Sie läuft mit einer eigenen Rolle, die DDL-Rechte, Rechte auf den Verlauf des Runners und
Schreibrechte auf die Tabellen des Grundschemas (Versionszeichen, Snapshots und ihr Lebenszyklus, Läufe, Freigaben,
Audit, Outbox) hat. Sie liest Objekt- und Relationsdaten nur, um betroffene Objekte je Typ zu zählen, und schreibt sie
nie. Ob die Rolle Eigentümerin der Objekttabellen sein muss, bestimmt Ihr Datenbankprodukt.

**Rolle Ihrer Anwendung:** Das Framework in Ihrer Anwendung braucht keine Rechte zur Änderung des Schemas. Es liest
das Versionszeichen und die veröffentlichten Stände. Die Rechte vergibt der Plattformbetreiber.

**Abweichungen der Struktur:** Das Framework prüft beim Start nur das Versionszeichen gegen den Stand der Typen. Ob
Tabellen, Indizes und CHECKs der Datenbank dem veröffentlichten Stand entsprechen, prüfen Sie als Betreiber selbst,
etwa mit dem Vergleich Ihres Skriptgenerators (`compare`, wenn er ihn anbietet).

**Zugangsdaten:** Die Zugangsdaten der Rolle mit DDL-Rechten kommen aus Umgebungsvariablen oder Dateien des
Betreibers, nie aus dem Repository und nie aus dem Programm selbst.

**TLS zur Datenbank:** Die Verbindung der Schema-App zur Datenbank folgt demselben TLS-Profil wie die Verbindung Ihrer
Anwendung, hat aber eine eigene Konfiguration. Einstellungen, Abweichungen und die Erstinstallation mit Abweichung
stehen in der [Betriebsanleitung der Transportabsicherung](betrieb-transportabsicherung.md).

## 8. Wenn etwas scheitert

| Code | Bedeutung | Abhilfe |
|---|---|---|
| `ACCESS_DENIED` | Dem Principal fehlt die Berechtigung | Berechtigung nach Abschnitt 4 klären, Lauf wiederholen |
| `TYPE_REGISTRATION_INVALID` | Eine Typdeklaration ist ungültig, etwa ein nicht unterstützter Datentyp | Typmodul korrigieren, neu bauen |
| `SCHEMA_INCOMPATIBLE` | Die Änderung ist gegenüber dem aktiven Stand nicht zulässig, etwa ein früherer Stand ohne Rücknahme | Strategie nach Abschnitt 5 anlegen oder Rücknahme nach Abschnitt 6 |
| `SCHEMA_MIGRATION_BLOCKED` | Ein Skript scheiterte, eine Freigabe fehlt, oder `contract` kam vor `COMPLETED` | Befund im Bericht lesen und beheben, Lauf desselben Release wiederholen |
| `SCHEMA_CHANGE_NOT_APPROVED` | Ein Wechsel der Pseudonymisierung ist nicht freigegeben | Freigabe nach Abschnitt 4 anlegen |
| `SCHEMA_VERSION_MISMATCH` | Der Stand der Typen im Code passt nicht zum veröffentlichten Stand | Schema-App mit den Typen dieses Release ausführen, dann starten |
| `SCHEMA_RELOAD_FAILED` | Eine laufende Instanz konnte einen neuen Stand nicht übernehmen; der bisherige Stand bleibt aktiv | `reasonCode` lesen (unten), Ursache beheben; die Wiederholung folgt im nächsten Intervall |
| `SCHEMA_GENERATION_BLOCKED` | Der Generator erzeugt im Build (Stufe 2) für eine Änderung kein Skript | Befund lesen und die Änderung so schneiden, dass der Generator sie abbildet |
| `SCHEMA_CONFIGURATION_INVALID` | Ein Konfigurationswert liegt außerhalb des zulässigen Bereichs | Wert korrigieren |

**`reasonCode` bei `SCHEMA_RELOAD_FAILED`:** `SCHEMA_INCOMPATIBLE` (der Stand ist nicht lesbar oder nicht gedeckt),
`SNAPSHOT_DIGEST_MISMATCH`, `SNAPSHOT_ORDINAL_GAP` (veröffentlichte Stände passen nicht lückenlos aufeinander),
`SNAPSHOT_NOT_READABLE`, `SCHEMA_VERSION_MISMATCH` und `STORE_UNAVAILABLE` (Datenbank nicht erreichbar). Den Zustand
liest ein Principal mit `schema.read` über die Introspection als `SchemaReloadStatus`: letzter Erfolg, letzter Fehler
mit Ursache und der Stand, der aussteht. Die Metrik `blf.schema.reload` zeigt den Ausgang je Prüfung.

**Scheitert ein Skript mitten im Lauf:** Der Runner wendet kein weiteres Skript an und lässt das fehlgeschlagene nicht
teilweise angewendet. Früher angewendete Skripte desselben Laufs bleiben angewendet; Versionszeichen und
veröffentlichter Stand bleiben unverändert, und die Freigaben bleiben unverbraucht. Beheben Sie den Befund und
wiederholen Sie den Lauf desselben Release.

**Ein abgewiesener Lauf** schreibt nur das Audit-Ereignis der Ablehnung (und die Ereignisse einer wirksamen
TLS-Abweichung); Struktur, Verlauf, Versionszeichen, Stände und Objektdaten bleiben gleich. Auf einer Datenbank ohne
Audit-Tabelle schreibt er keines von beiden.

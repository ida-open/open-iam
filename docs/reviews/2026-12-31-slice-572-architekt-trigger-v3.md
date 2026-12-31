# Slice 572 · Neubewertung nach V-3

**31.12.2026 · Architect · Urteil zum Verifikationsbefund**

**[ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) und
  [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md) bleiben verbindlich. Beide
  Auslöser sind eingetreten.**
[ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) bleibt ebenfalls bestätigt und verlangt
  vor der Abnahme den erneuten vollständigen
Nachweis der betroffenen Aussagen. Die Korrektur und die Nachweise gehören in Slice 572.

## Abgrenzung zum ersten Urteil

Der Befund zu F-3 und F-5 betraf die Wahl der auszuschließenden Eigentümer. Die damalige Aussage
zum Korrekturstand galt für die fünf geprüften Reviewfälle. V-3 betrifft zwei weitere
Schreibentscheidungen, bei denen sogar der **richtige Artefaktname** gesperrt sein kann.
Der gemeinsame Maßstab ist die wirksam geschützte Transaktion für den tatsächlichen Bestand.

- Beim Austragen stützten sich `PostgresInstallationModules.inspect` und
  `PostgresModuleUseStore.provenEmpty` auf dieselbe unqualifizierte Tabellenlesung in
  `observeModuleTables`. Eine leere gleichnamige Historie vor `public` konnte beide Prüfungen
  erfüllen, obwohl die zugeordnete Historie Daten eines anderen Mandanten enthielt.
  `ModuleRegistry.deregister` konnte so den echten Eintrag ohne die für ihn erforderliche
  Leerheitsbestätigung entfernen. Ohne Eintrag fehlt das Modul bei der späteren Löschbindung.
- Beim Prozesswechsel konnte `ModuleOriginProof.extendResources` nach dem Anlegen der Tabellen
  die leere temporäre Herkunftstabelle sehen und die Fortschreibung auslassen. Der öffentliche
  Nachweis blieb damit auf dem alten Stand, obwohl die Änderung festgeschrieben werden konnte.

Für [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 4–6 gehört zum Schutz, dass
  Ausschluss, nachgewiesene Leerheit und Entfernung
denselben physischen Bestand betreffen und dass seine Änderung samt Herkunft atomar veröffentlicht
wird. Eine Freigabe auf Grundlage einer anderen Tabelle lässt einen schreibfähigen Weg außerhalb
dieses Schutzes zu. Die Gegenbeispiele sind aus dem regulären Ablauf hergeleitet. Ein fehlender
JDBC-Transaktionsbeginn, eine Umgehung der Sitzungsbestätigung, ein tatsächlich unzulässiger
Commit oder eingetretener Datenverlust sind damit nicht nachgewiesen. V-1 betrifft die Abweisung
an einem weiteren Empfänger, V-2 den fehlenden kombinierten Migrationsfall. Sie liefern keinen
zusätzlichen Beleg für ungeschützte Schreibarbeit.

[ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md) nennt den fehlenden Nachweis der
  vollständigen Layoutquelle ausdrücklich als Auslöser.
Die Gleichheit der logischen Namen und der beiden Prüfergebnisse trägt die Aussage über die
tatsächliche Quelle erst mit der Identität ihrer Relationen. Das erfordert eine Korrektur der
Bindung im Adapter. Die geschlossene fachliche Mengenoperation und die Portverträge können
bestehen bleiben. Die vorhandenen Transaktionseinstiege tragen diese Prüfung. Die Bedingung
für die Rückführung nach §4 von 572 liegt damit nicht vor. Eine Änderung der Spezifikation
oder eine ablösende ADR ist nicht erforderlich.

## Umfang der Korrektur und Prüfmaßstab

1. **K4.** Vorskript und gemeinsame Ersteinrichtung, Katalog- und Modulübernahme, beide
   Migrationswege, Prozessaktivierung, Wertformen sowie Text- und Urheberwechsel müssen
   von der Bestimmung der Eigentümer bis zum gemeinsamen Commit denselben Installationsstand
   treffen. Dazu gehören die vor und nach der Änderung bezeichneten Tabellen, der Bestandskatalog,
   die Herkunft, das Verzeichnis und die Sperrressource. Auch bei übergebenem DDL muss die
   nachfolgende Arbeit wieder diesen Bestand verwenden. Der Altfall ohne Nachweis und die
   Wiederherstellung aus unabhängigen Unterlagen behalten die Grenzen aus 771 §3.
2. **K3, K7, K10 und K11.** Verzeichnislesung, Registrierung, gemeinsamer Schlüssel, einzelne Zeile,
   beide Leerheitsprüfungen und Entfernung beziehen sich in der jeweiligen Transaktion auf die
   echten Ressourcen. Bei einer fehlenden oder verdeckten Tabelle sind eine eindeutig gebundene
   Lesung des Originals oder das vertragliche Scheitern zulässig. Keine Ersatzlesung aus einem
   vorangestellten oder temporären Schema. Fehlende, nicht lesbare oder belegte Pflichtbestände
   lassen den Eintrag unverändert und führen beim Austragen zu `IN_USE`. Bei technischem Lesefehler
   zuerst zurückrollen. Ein unbekannter Commit bleibt ein technischer Fehler.
3. **Prüfung.** Die echte leere, belegte und fehlende öffentliche Tabelle gegen einen
   Namenszwilling abgrenzen. Die beiden Leerheitsnachweise jeweils selbst beobachten. Auch
   eine gültige Kopie des Verzeichnisses, der Sperrtabelle, des Nachweises oder Katalogs ersetzt
   das Original nicht. Bei verweigerter Einrichtung bleiben Schema und gültige Herkunft zusammen
   unverändert. Die Kontrolle im freien Bestand muss weiterhin gelingen. V-2 verlangt dabei
   getrennt Ressource und frühere Historie desselben Artefakts, vollständige Leere und fehlenden
   Nachweis bei Leere. Verifikation und Nachschau halten die Gegenproben an ihre konkreten
   produktiven Empfänger.

## Belege vor Abnahme

Die Änderung der tatsächlich verwendeten Verzeichnis- und Layoutquelle berührt in
  [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) Nr. 1–3
die Wiederanwendungsbindung, die Registrierung, die Vollständigkeit und den Fehlerausgang der
lesenden Bindungsentscheidung sowie die Leerheitsprüfung beim Austragen. Der Verifier ordnet
diesen fünf Aussagen die tatsächlichen Quellen, die geschlossenen Relationen mit ihren unabhängigen
Werttabellen, die Erzeuger und Empfänger, die neutralen Struktur- und Vertragsgegenproben und die
regulären Wirkungs- und Fehlerausgänge erneut zu. Dazu gehören die Strukturprüfung beider JDKs
und PERS-CT-31 bis PERS-CT-33 in Memory und PostgreSQL. Die Pflichtportdeklaration selbst bleibt
unverändert. Historische Layouts und Laufzeitbindung haben nach Nr. 4 ihre eigenen weitergehenden
Belege einschließlich PERS-CT-30. Diese Pflichten gehören zur Abnahme von 572.

## Stand und Messung

Im Archiv des Verifikationsstands `427fcfb6b` und gegen den Hauptzweig-Vorgänger `24c68a5bf`
sind die V-3-Wege nachvollziehbar. Im Korrekturstand `0411455de` lesen beide Leerheitsprüfungen
die einzelnen Tabellen ausdrücklich in `public`. Verzeichnis- und Nachweiszugriffe prüfen die
Relationsidentität. Die Prozessaktivierung prüft vor der Tabellensperre auch ihre Quellen und Ziele.
Der Vergleich von aufgelöster Relation und öffentlicher Relation trennt eine verdeckte Tabelle
sowie eine fremde Tabelle bei fehlendem Original. Das bloße Fehlen beider Namen ersetzt keinen
Nachweis der Existenz. Die konkreten Lesungen und Prüfungen bleiben erforderlich.

**Erneuter Nachlauf für 572 §3 erforderlich.** `PostgresInstallationManifestStore.write` führt
in `checkDirectory` vor der Sperre nun eine zusätzliche SQL-Abfrage aus, ebenso der Lesezugang.
Beide Replikatprofile registrieren über `ModuleRegistry.register` und `manifest.write`.
`Laufmessung.kt` Zeilen 137–139, 165–166 und 211–222 zählt ab der frühesten Anforderung aller
erfassten Ausleihen. Die zusätzliche SQL-Arbeit liegt im Zeitfenster. Eine Aussage über die Größe
ihres Einflusses folgt daraus nicht. Gegenüber dem früheren Urteil ist der gemessene Ablauf
damit geändert. Der Vorlauf bleibt der Vergleich vor der Anbindung. Die bestehende Nachreihe
und das Urteil zu ihrer verfehlten Quote bleiben Belege des ausgewiesenen früheren Stands.
Den korrigierten Nachlauf mit beiden Profilen und Gegenproben separat sichern und auswerten.
Die Diagnose in 819 und die Release-Prüfung in 513 bleiben gesonderte Aufgaben.

## Ergänzende Abgrenzung der K4-Wege

Beim Abgleich der gesamten Klasse an `0411455de` ergaben sich zwei weitere Prüfstellen.
Die folgenden Kriterien sind mit dem Implementer abgestimmt.

- **H13 aus 771 §3.** `ModuleOriginProof.requireKeptOwners` bestimmt bei neuen Zuordnungen,
  ob ein Artefakt im Verzeichnis steht. `registeredArtifacts` las hierzu die vollständige Menge
  unmittelbar per SQL. Damit greift auch der Auslöser von
  [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md) zum Zugriff außerhalb des
  autoritativen Ports. SPEC-446 Nr. 5 verlangt für jede Verzeichnislesung den gemeinsamen
  Schlüssel. Bei vorhandenem Verzeichnis trägt der reguläre Eingang
  `InstallationManifestStore.read` mit `readComplete` in derselben offenen
  Installationstransaktion auf derselben Verbindung den Nachweis. Die geteilte Sperre gilt
  bis zu deren Ende. Eine Eigenverbindung oder ein gesonderter Commit trägt ihn nicht.
  Die Modulsperren bleiben vor den wartenden Zugriffen. Die Gegenprobe muss den gemeinsamen
  Schlüssel von einer bloßen Belegung der Tabelle unterscheiden. Bei tatsächlich fehlendem
  Verzeichnis eines Altstands gilt weiterhin die in 771 beschriebene Grenze.
- **Übergebene Wertform-DDL.** `ValueFormUpgradeRun.install` reicht den Text an
  `ProvisioningScript` weiter. Der Sicherungspunkt belegt die Transaktionsgrenze. Nach
  dem DDL müssen die anschließenden Einfügungen und die Herkunftsprüfung weiterhin denselben
  Bestand treffen. Die Prüfung aller betroffenen Namen samt Herkunft und Katalog nach jeder
  solchen Ausführung und vor der Weiterarbeit deckt auch diesen Übergang ab. Eine Kontrolle
  allein im späteren Schreiben der Herkunft greift zu spät, wenn ein vermeintlich fehlender
  Nachweis das Schreiben bereits entfallen lässt.

Die beiden Nacharbeiten betreffen die Bereitstellung. Das Urteil ist eine Architekturentscheidung
über die geltenden Anforderungen. Die Abnahme setzt geprüfte Korrekturen und die erneuten Belege
voraus. In §7 und im Trigger-Audit von wave-004-kern das Urteil zu
  [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md),
  [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md) und
[ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) samt Ergebnis der Nachverifikation und
  separater Messentscheidung verankern.

## Quellen

Neben dem Verifikationsbericht wurden `spec/specification.md` nach den einschlägigen Kennungen
und den Begriffen `ModuleUseStore`, `provenEmpty`, `InstallationManifestStore`, `TableFacts`,
`blf_installation_module`, Modulverzeichnis, Verzeichnislesung, Sperrpunkt, Herkunft der Tabellen,
Austragen und `search_path` sowie die zugehörigen Quellen und Aufrufstellen geprüft.
Maßgeblich sind [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung), SPEC-256 Nr. 1 und 9,
SPEC-428 Nr. 8 a)–g), SPEC-441 Nr. 2 i) und 9, SPEC-446 Nr. 5, SPEC-076 und SPEC-203 Nr. 2
sowie ARC-009 und ARC-103. Die Wahl des Schemas `public` gehört zur PostgreSQL-Umsetzung.
Für andere Adapter gilt die Identität des jeweils nachgewiesenen physischen oder logischen Bestands.
Geprüft an eigenen Archiven und dem Quellvergleich, ohne eigene Test-, Mess- oder Gateläufe.

## Restabgleich am Korrekturstand

Im eigenen Archiv von `9257adadf` gegen denselben Hauptzweig-Vorgänger sind die beiden
ergänzenden Wege im Quelltext abgedeckt. Bei hinzugekommenen Zuordnungen ermittelt
`ModuleOriginProof.publish` die Namen vor der Tabellensperre der Veröffentlichung.
`registeredArtifacts` prüft die Existenz in `public` und benutzt bei vorhandenem Verzeichnis
`read(tx).readComplete()` am dedizierten Store auf derselben offenen Verbindung. Das Ende
des lokalen Zugangs beendet die JDBC-Transaktion nicht. Ihr gemeinsamer Schlüssel bleibt
während der Entscheidung über die Zuordnung erhalten. Die Belegungsprüfung liest ausdrücklich
in `public`. Der Fall in `ModuleWriteIntegrationTest.kt` ab Zeile 221 isoliert den am echten
Schreibzugang ermittelten Schlüssel für den konkurrierenden Versuch. `PostgresValueFormUpgrade.kt`
Zeile 133 prüft nach jeder übergebenen DDL die Quellen, Ziele und Nachweistabellen vor dem
weiteren Zugriff. Der Fall ab Zeile 255 setzt den Namenszwilling erst im DDL. Bei betroffenen
Modultabellen hält `forTables` jetzt die Veröffentlichungssperre bereits vor der Identitätsprüfung.

Das Delta von `0411455de` bis `9257adadf` betrifft produktiv nur diese Wartungspfade.
Das Vorskript der Ersteinrichtung und das gemeinsame SQL zur erstmaligen Veröffentlichung
sowie die Start- und Arbeitswege der Messreplikate sind in diesem Delta unverändert.
**Der neue Nachlauf auf `0411455de` ist damit auch für `9257adadf` verwendbar**, sofern
er vollständig ausgewertet ist. Dies bewertet die Standbindung. Das Ergebnis des laufenden
Nachlaufs und die unabhängigen Laufbelege zu den Korrekturen bleiben gesondert zu prüfen.

## Ergänzung zur Qualifizierung der Systemkataloge

Am 31.12.2026 nach der Eingrenzung des verbleibenden Falls zu V-3. Auch die Quellen der
Katalogprüfung müssen die tatsächlichen PostgreSQL-Katalogrelationen sein. Die direkte
Qualifizierung mit `pg_catalog` genügt dafür. Dies umfasst in der Bereitstellung
`ModuleOriginProof.exists` und `publication`, beide Abfragen von `PostgresCatalogDigest` sowie
`ObjectVersionProvenanceUpgrade`. Für den Verzeichniszugriff sind die Kataloglesungen des
`PostgresRecordStore` in `PostgresStores.kt` maßgeblich. Eine Namensprüfung der Fachtabellen
allein belegt die Identität dieser technischen Quellen nicht.

**Der Nachlauf auf `0411455de` bleibt für eine reine Qualifizierung verwendbar**, wenn sich in
der sauberen Messumgebung dieselben Relationen ergeben und der Standvergleich dieselben
Operationen mit unveränderten Parametern, Filterbedingungen, Ergebnissen, Sperren, Caches,
Transaktionsgrenzen und derselben Anzahl von SQL-Aufrufen bestätigt. Der zusätzliche
Verzeichniszugriff aus der ersten Korrektur von V-3 ist bereits in diesem Nachlauf enthalten.
Eine neue Prüfoperation wäre gesondert zu beurteilen.

- Die beiden Compose-Dateien der Messung verwenden für die Replikate den Messdienst mit der
  Rolle `postgres` ohne spezielle Suchpfadoption. `Steuerung.kt` richtet die Datenbank ein und
  erzeugt daraus für jeden Lauf eine Kopie. `Replikat.kt` öffnet eigene Verbindungen. In diesem
  Ablauf sind keine temporären Katalogkopien vorgesehen.
- Die Registrierung benutzt `keyColumns` und `primaryKeyName` schon im erfassten Start.
  Die direkte Qualifizierung im SQL ändert dort den Text. Der Vergleich muss dieselben
  Katalogrelationen ergeben. Die Markierungen in `Verbindungen.kt` hängen nicht an diesen Namen.
- `Referenzschema.writeSchema` liefert die Veröffentlichung mit Modulherkunft allein für
  `modell` in `replay-layouts.sql`. Diese Prüfung betrifft die Einrichtung des Bestands vor
  dem Messfenster. Der zugrunde liegende fachliche Bestand und die Zuordnung bleiben gleich.
  Die Migrationswerkzeuge laufen in den Messreplikaten nicht.

Für die Übernahme genügen die Eingrenzung des tatsächlichen Deltas und die bestätigte
Katalogauflösung der sauberen Konfiguration, etwa der Vergleich der Relationsidentitäten
in der regulären PostgreSQL-Kontrolle. Die Gegenprobe mit einem temporären Namenszwilling
betrifft die Korrektheit außerhalb dieser Konfiguration. Die Entscheidung setzt keine
bytegleichen Abfragetexte oder identischen Laufzeiten voraus. Die konkreten Zeitwerte gelten
weiterhin für den dokumentierten Messstand. Die vorliegende Eingrenzung wurde ohne
Datenbankabfrage und vor dem endgültigen Qualifizierungsdiff vorgenommen.

## Tatsächlicher Produktivvergleich bis `df335dc6e`

Der Vergleich gegen den Messstand `0411455de` und das eigene Archiv bestätigen die
Eingrenzung des Messwegs unter dem Vorbehalt der PostgreSQL-Kontrolle.

- `PostgresRecordStore.keyColumns` und `primaryKeyName` setzen ausschließlich für die
  Verzeichnis- und Sperrtabelle `pg_catalog.` vor `pg_index`, `pg_attribute`,
  `pg_constraint` und `to_regclass`. Die Entscheidung fällt in der bestehenden
  `getOrPut`-Funktion beim erstmaligen Füllen des jeweiligen Eintrags. Das ist eine
  zusätzliche lokale Prüfung der Zugehörigkeit zu `ManifestTables.reserved`.
  Cache-Schlüssel, SQL-Operationen, Tabellenparameter, Filter, Reihenfolge und Anzahl
  der Zugriffe bleiben erhalten. Die vollständige Verzeichnislesung ruft
  `RecordQuery(limit = PAGE_SIZE)` mit `index = null` auf und ändert beim Blättern nur
  `after`. `indexColumns` gehört damit zu keiner dieser Verzeichnislesungen.
- `PostgresInstallationManifestStore.lockDirectory` führt unverändert die Auflösungsprüfung
  und danach das Lesen der Sperrressource im jeweiligen Sperrmodus aus. Die Behandlung
  fehlender Schlüsselspalten greift nun auch an diesem Zugriff und an der einzelnen
  Verzeichniszeile in `inspect`. Der reguläre Start erwirbt dieselben Sperren und benutzt
  dieselbe Registrierung auf derselben Arbeitsverbindung.
- Die Änderungen an `PostgresCatalogDigest` und `ObjectVersionProvenanceUpgrade` binden
  die Systemkataloge der Wartung. In `ModuleOriginProof` umfasst die Änderung auch
  `pg_catalog.pg_table_is_visible` in der Veröffentlichung bei der Ersteinrichtung
  des Modellprofils. Die übrigen Änderungen betreffen die oben abgeglichenen
  Wartungspfade. Weder die Quellsätze der Messung noch ihre Startskripte, Profile,
  Sitzungsbestätigung, Arbeits- und Commitmarkierungen oder Auswertung ändern sich.

`ModuleWriteIntegrationTest.shadowCatalog` prüft auf der jeweiligen Verbindung die
nichtleere gleiche Relationsidentität vor der temporären Tabelle und ihre Abweichung
danach. Die reguläre Registrierung und die bestätigte Lesung verwenden die drei
Schlüsselkataloge. Das ist der vorgesehene Vergleich der sauberen Kontrollumgebung,
keine zusätzliche Messabfrage in den Replikaten. Solange der erfolgreiche Lauf und die
Gegenprobe noch ausstehen, bleibt die Übernahme des Nachlaufs bedingt. Ein weiterer
Fehlerfang bei `register` ist am tatsächlichen Folgediff getrennt zu bestätigen.

## Abgleich des Fehlerfangs in `cd8948732`

Das weitere Produktivdelta seit `df335dc6e` betrifft allein
`PostgresInstallationManifestStore.kt`. Die gemeinsame Inline-Funktion
`withDirectoryMetadata` fängt die beiden Metadatenfehler auch beim ersten Eintragen
ab und beendet die Transaktion mit `ManifestUnreadable`. Der reguläre Start hat dieselbe
Namensprüfung, Sperrfolge, Menge der `insertIfAbsent`-Aufrufe und vollständige Nachlesung
vor demselben Commit. Der geänderte Fehlerfang bei `remove` betrifft nur das Werkzeug.
F-7 erfordert deshalb keinen weiteren Nachlauf. Der Vorbehalt zum Katalognachweis aus
dem Abgleich von `df335dc6e` gilt bis zu den gesonderten PostgreSQL-Belegen fort.

## PostgreSQL-Kontrolle und Prüfung verdeckter Tabellen bis `3c8e6a0db`

Der erneute PostgreSQL-Integrationslauf in `v-final.log` für `df335dc6e`
weist die Einheit als gefahren und bestanden aus. Der zugehörige Bericht von
`ModuleWriteIntegrationTest` unter `final` vom 31.12.2026 um
07:20:03 UTC enthält die vier erfolgreichen Vergleiche für Prozessaktivierung,
Veröffentlichung, physischen Katalog sowie Registrierung und bestätigte Lesung.
Die Auflösung der Katalogrelationen in der sauberen Kontrollumgebung ist damit
belegt. Die Gegenprobe mit den alten Zugriffen im ersten Versuch unter `catalog`
erreichte die Integration wegen eines Ausfalls im Ausstellerfall auf JDK 25 nicht.
Das dortige XML zählt nicht als Nachweis.

Im Folgeabgleich von `cd8948732` bis `3c8e6a0db` betrifft die einzige produktive
Änderung `ModuleOriginProof.publication`. Die Prüfung der nicht zugeordneten Tabellen
umfasst jede entsprechende Tabelle in `public` sowie die weiteren sichtbaren Tabellen.
Das geänderte Prädikat betrifft auch die Ersteinrichtung des Modellprofils. Hier ist
der Messzeitpunkt entscheidend. Nur für dieses Profil übergibt `Referenzschema.kt`
Zeilen 260–265 die Modulmenge zur Erzeugung von `replay-layouts.sql`. Die Steuerung
führt das gemeinsame Skript beim Aufbau des Ausgangsbestands aus und erstellt je Lauf
eine Datenbankkopie über `TEMPLATE` vor dem Replikatstart (`Steuerung.kt` Zeilen
105–106 und 187–194, `skalierungsmessung.sh` Zeilen 163–175 und 199–201).
Die zusätzliche Bedingung im Prüfprädikat schreibt keine weiteren Daten und ändert
an der regulären Vorlage weder Zuordnungen noch DDL. Der gemessene Ablauf bleibt
unverändert. Der geänderte Ausstellerfall ist eine Teständerung. Gegenprobe und
Nachweise der neuen K4- und F-7-Fälle bleiben gesondert zu prüfen.

## Verhältnis der beiden Nachreihen zu [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md)

**Der erste Nachlauf bleibt ein eingetretener Messauslöser.** Seine gültige Verfehlung
nach Einführung der Sitzungsbestätigung genügt für den zweiten Auslöser von
  [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md).
Ich bestätige die Entscheidung auch bei späterer Zielerreichung unverändert. Für den
Lieferstand gilt die korrigierte Reihe mit ihrem eigenen Ergebnis. Bei einer gültigen
Quote von mindestens 1,6 in A tritt der Messauslöser hier nicht erneut ein. Die
B-Kontrolle hat kein Quotenziel. Alle Ergebnisprüfungen, die Gegenproben und die
Gesamtauswertung gehören zur vollständigen Beurteilung dieser Reihe.

Die veränderte Fremdlast und das geänderte Produkt trennen die Nachreihen. Sie dürfen
weder zu einer Stichprobe vereinigt werden noch erlauben sie einen eindeutigen Schluss
auf die Kosten der Bestätigung. Auch ein höherer Faktor kann sich aus einem langsameren
Lauf mit einem Replikat ergeben. Je Stand sind beide absoluten Durchsätze mitzuführen.
Slice 819 behält daher die Diagnose der offenen Ursache bei aktivem Schutz einschließlich
der Wiederholbarkeit und getrennter Zeiten für Sperren, Bestätigung und übrige Arbeit.
Der Ausgangsbefund umfasst beide Nachreihen. Die Pflichtmessung vor Veröffentlichung in
513 und der gesonderte Auslöser für schreibfähige Arbeit bleiben davon unabhängig.

**Zwischenstand A am 31.12.2026 um 08:28 MEZ.** Die zehn erfolgreichen Laufzeilen in
`neu2.log` und die Ableitung `neu2-A.tsv` ergeben die
Mediane 177,992343840 s und 103,112099886 s je 10.000 Aufträge, entsprechend 56,18219
und 96,98183 Aufträgen/s. Die Quote **1,72620230** erreicht das Ziel. Gegenüber dem
ersten Nachlauf sank der Durchsatz mit einem Replikat und stieg mit zweien. Für die
15 Einzelwerte stimmen Bestätigungen und Schreib-Commits überein, insgesamt 100.000
bei gleichem Ergebnisdigest und ohne Rollback. Die CPU-Stichproben auf 1–3 liegen
zwischen 49 und 75 Prozent. Alle 30 A-Gegenproben sind richtig. Die abschließende
Bewertung setzt B und die Gesamtauswertung voraus.

## Urteil nach der Kataloggegenprobe

**Der Vorbehalt zur Katalogidentität ist ausgeräumt. Die Messreihe auf `0411455de` ist
für den Produktivstand `3c8e6a0db` und den unveränderten Produktivcode in `081b37623`
verwendbar.** Der letzte Schritt enthält lediglich Stempel und Abdeckungsmatrix. Die
Messwerte bleiben dem tatsächlichen Messstand zugeordnet. Dies ist die Entscheidung
zur Vergleichbarkeit der Stände. Das abschließende Messergebnis, die getrennte
Gegenprobe zum Prädikat in `public` und die Abnahme bleiben eigene Nachweise.

- `v-ready.log` und die Berichte unter `ready`
  dokumentieren den frischen PostgreSQL-Lauf für `3c8e6a0db` bis 08:31:55 MEZ.
  Alle 29 Fälle von `ModuleWriteIntegrationTest` einschließlich der Kontrollen zur
  Auflösung, der verdeckten Tabelle und der fehlenden Pflichtquellen sind bestanden.
  Der technische Startfehler bei fehlenden Verzeichnisschlüsseln ist auf JDK 21 und
  JDK 25 in `KompositionsStartTest` ebenfalls bestanden.
- Der erneute Gegenlauf unter `catalog2` auf Basis von `e88ef6e7b`
  erreicht PostgreSQL. Er verwendet die ergänzten Fälle mit auf den alten SQL-Text
  angepasster Beobachtung sowie zusätzlich ausgelassenen Verzeichnisprüfungen. Der
  Bericht vom 31.12.2026 um 07:27:21 UTC zeigt elf Fehlschläge in dieser Klasse.
  Beim Verzeichniszugriff scheitert die Schlüsselabfrage in `PostgresRecordStore.keyColumns`
  konkret an der fehlenden Spalte `i.indrelid` des Namenszwillings. Die Gegenfälle
  zu Katalog, Veröffentlichung und Herkunft scheitern ebenfalls. Die fehlenden
  Pflichtquellen liefern in den betroffenen Fällen die falsche Fehlerklasse.
  Diese kombinierte Gegenprobe belegt die Wirkung an den jeweiligen Empfängern.
  Sie isoliert weder den Anteil jeder einzelnen Änderung noch einen Laufzeitunterschied.

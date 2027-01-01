# Review-Report: slice-572 — 2026-12-31 · Nachschau zur Verifikation

**Review-Art:** Code, unabhängige Nachschau zu V-1 bis V-4 und den Gegenstellen der betroffenen Klassen

**Gegenstand:** Korrekturdelta des slice-572 mit 29 Dateien ab `427fcfb6bbc4335ce86f3ac1f9e481be96bd074a`
bis `272f27a37c175ab08ff1d5840473b31080a3d59d`.
Das erste Archiv dieser Nachschau enthält die 17 geänderten Dateien des Deltas bis
`9257adadf249842f45a87c20067b7f9367e526b5`. Der gemeinsame Hauptzweig-Vorgänger ist
`24c68a5bf168834af71f77c39bc49baf7edfb0fc`.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-31

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- Plan slice-572 mit der Präzisierung der Verifikationsfälle, H12 und H13 von slice-771,
  Verifikationsbefunde V-1 bis V-3 und Ergänzung V-4, beide vorhergehenden Codeberichte, Auslegung zu K4,
  Prüfung der Fabriken, Stellungnahme des Architect zu V-3 und zur Messung.
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung). ARC-008, ARC-009, ARC-055 und
  ARC-103. [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 1–6,
  [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md) Nr. 1–4 und 6,
  [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) Nr. 1–4 sowie die
  Prüfentscheidungen der vorigen Berichte.
  [ADR-0076](../plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) steht auf `Proposed`.
- `AGENTS.md` §§3–6, `harness/README.md`, `.claude/agents/reviewer.md`,
  `.claude/commands/implement-slice.md`, `v7.0.0` · `regelwerk/modul-10-review-harness.md`.
- Die Suche in der gesamten Spezifikation galt den einschlägigen Abschnittskennungen,
  `IssuerKeyRecordPort`, `isRecorded`, `InstallationManifestStore`, `blf_installation_module`,
  `blf_installation_module_lock`, `ModuleUse`, `provenEmpty`, `TableFacts`, `Sperrpunkt`,
  `Austragen`, `Formtabelle`, `PERS-CT-30` bis `PERS-CT-33`, `pg_temp` und `search_path`.
  Gelesen wurden insbesondere SPEC-480 Nr. 6 f) (1)–(4) mit SPEC-428 Nr. 2 b) und 8 a),
  SPEC-256 Nr. 1 und 9 f), SPEC-428 Nr. 8 b)–g), SPEC-441 Nr. 2 i) und 9 sowie
  SPEC-446 Nr. 5. Für den Strukturnachweis und die Messgrenze gelten SPEC-076 und
  SPEC-203 Nr. 2. Keine widersprechende Festlegung im geprüften Bereich.

## Findings

Diese Befunde betreffen den Zwischenstand `9257adadf`. Die Meldung erfolgte jeweils an
Implementer und Koordination.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-6 | HIGH | Eine leere temporäre Kopie von `pg_class` kann die öffentliche Herkunft trotz richtiger Auflösung aller benannten Modultabellen als fehlend erscheinen lassen. Die Prozessaktivierung kann so die Zieltabellen anlegen, während `extendResources` die Fortschreibung überspringt. | V-3, K4, SPEC-256 Nr. 1, [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 6 und [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md) Nr. 4 | `ModuleOriginProof.kt` · `SELECT 1 FROM pg_class WHERE oid = to_regclass(?)`, `ProcessActivationInstallation.java` · `ModuleOriginProof.INSTANCE.extendResources` | nein, der bisherige TEMP-Fall verdeckt die Herkunft oder eine Prozesstabelle | Sperrmenge aus abweichendem Bestand |
| F-7 | MEDIUM | Fehlt beim ersten Werkzeugzugriff eine reservierte Verzeichnistabelle ganz, stimmen beide fehlenden Namen überein. Die leere Schlüsselabfrage wirft dann vor der Fehlerbehandlung eine `IllegalArgumentException` und das Werkzeug meldet kein `IN_USE`. | K10, SPEC-428 Nr. 8 b), SPEC-446 Nr. 5, [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md) Nr. 1 | `PostgresStores.kt` · `require(columns.isNotEmpty() && "tenant_id" !in columns)`, `PostgresInstallationManifestStore.kt` · `val row = records.get(tx, null, ManifestTables.DIRECTORY` | nein, die Namenszwillinge der Probe haben öffentliche Entsprechungen | Ausnahme des Adapters außerhalb der Abbildung |
| F-8 | LOW | Drei neue Kotlin-Zeilen haben 123, 123 und 130 Zeichen. | Reviewer-Skill v18, [ADR-0076](../plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) noch offen | `ModuleOriginProof.kt` · `target: PostgresModuleInventory, registered: Set<String>?`, `PostgresReplayCatalogSetup.kt` · `modules.target.artifactNames, tables)` und `val tables = previous.tables + target.tables` | nein, manuelle Prüfung | Kotlin-Zeile über 120 Zeichen |

Die Klasse „Sperrmenge aus abweichendem Bestand“ kehrt nach F-3 und F-5 aus der ersten
Codeprüfung und V-3 aus der Verifikation wieder. Erforderlich ist die vollständige Abdeckung
derselben Quellenentscheidung über alle Zugänge, einschließlich der technischen Kataloge.
Der Fehler lässt sich nicht auf die bisher im Test verdeckte Herkunftstabelle begrenzen.
Zu F-7 führt auch ein leerer temporärer Ersatz für `pg_index` oder `pg_attribute` vor der
ersten Schlüsselabfrage. Ein fehlender öffentlicher Name ohne Ersatz bleibt davon unabhängig.

## Nachschau der Verifikationsbefunde

**V-1 · K3.** `Basiskomposition.issuerKeyRecord` verbindet die eigene Bereitschaft bei
jedem Aufruf mit der externen Prüfung. `AuditIssuerKeyRecord.isRecorded` prüft das Ergebnis
vor dem ersten Zugriff. Der gespeicherte Empfänger weist bei fehlender externer Bereitschaft
ab, erkennt anschließend den Verlust mit `PERSISTENCE_UNAVAILABLE` und sperrt die nächste
Anfrage mit `NOT_INITIALIZED`. Die beiden Gegenproben entfernen je eine der Prüfungen und
beobachten auf beiden JDKs beim betreffenden Aufruf den falschen Fehlercode.

Gegengelesen wurden in beiden Kompositionen auch die Übergaben an Laufzeit und Objektports,
Personen- und Organisationsanlage, Schema, Katalog und Allowlist, Betreiber und Aussteller,
Pseudonymisierung, Neuberechnung und Ereignisse, Prozess, Broker und Provisionierung. Die
Identity-Lesesicht gibt den bewachten Abfrageport weiter. Weitere Datenquellen für Identity
und Access arbeiten mit der übergebenen Transaktion. Die Wiederherstellungsprüfung verwendet
ihren Lesesnapshot im Start. Für die spätere Arbeitsaufnahme an einem ausgegebenen Empfänger
ist keine zweite fremde Bereitschaft an der eigenen Prüfung vorbei erkennbar.

**V-2 · K11.** `reducedLayout` nimmt die eigenständige Ressource `blf-catalog` aus der
übrigen Menge heraus und weist sie gemeinsam mit den Typen dem Artefakt `test-typen` zu.
Die aktuelle Deklaration behält allein die Ressource. Die beiden Beobachtungen laufen
unter eigenem Ausschluss in derselben Transaktion. Der getrennte Entfernungsversuch prüft
auch den zurückgelesenen Verzeichniseintrag. Der Fall trennt vollständige Leere, Belegung
nur der Ressource, Belegung nur der früheren Historie durch Mandant B und fehlende Herkunft
bei Leere. Das Werkzeug im Durchstich und der Versuch am Adapter sind getrennte Nachweise.

**V-3 · K4, K10 und K11.** Die beiden Leerheitsprüfungen lesen jeden tatsächlichen
Tabellenbefund ausdrücklich in `public`. Der aktive Beleg verlangt außerdem die aus
Ressource und Snapshots abgeleitete Domäne und bleibt an den gesperrten Zeilenzustand
gebunden. Die Gegenprobe mit der vorangestellten leeren Historie und der belegten
öffentlichen Historie trennt die Bestände. Das Entfernen der öffentlichen Historie lässt
die Lesung der unabhängigen Prüfung technisch scheitern.

Beim Vorskript und bei der gemeinsamen Ersteinrichtung gilt der Ausschluss vor dem DDL.
Die Übernahme und beide Migrationswege vergleichen die beteiligten Namen, einschließlich
der Zuordnung vor und nach der Änderung. Die Prozessaktivierung kennt das feste Artefakt,
die vier Quellen und beide Ziele. Der Text- und der Urheberwechsel verwenden die Tabellen
des gebundenen Plans. Die Wertformübernahme nimmt die Veröffentlichungssperre vor der ersten
Kataloglesung. Nach jedem ausgeführten Form-DDL prüft sie die betroffenen Quellen und Ziele
einschließlich der Herkunft vor der weiteren Lesung und Befüllung. Der Test erzeugt den
Namenszwilling erst im übergebenen DDL.

### H13 und die zusätzlichen Produktionswege nach
  [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md)

Bei hinzugekommenen Paaren aus Artefakt und Tabelle liest `ModuleOriginProof.publish` den
Bestand vor der Tabellensperre von `publication`. Fehlt das öffentliche Verzeichnis in einem
Altstand, gilt die H13-Grenze. Sonst nimmt `registeredArtifacts` den dedizierten Zugriff
`read(tx).readComplete()` auf der offenen Installationsverbindung. Das Schließen des lokalen
Zugangs löst keine JDBC-Sperre. Die Prüfung bestehender Eigentümer und der Belegung neuer
Zuordnungen liegt vor dem gemeinsamen Commit. Die Gegenprobe hält allein den am regulären
Schreibzugang ermittelten Schlüssel, ohne die zu lesenden Tabellen zu sperren.

| Aussage | Tatsächliche Quelle, Relation und Empfänger |
|---|---|
| Wiederanwendung | `ReferenceModuleRegistry` bildet die deklarierte Menge aus Ressourcen, Typanbietern und Teilnehmern. `requireReplayBinding` verwendet bei der Wirkung dieselbe aktive Transaktion. Ein fehlender Teilnehmer und ein Lesefehler bleiben unterscheidbar. |
| Registrierung | `ModuleRegistry.register` ruft nach Schutz `write(tx).register` auf. Die additive Nachlesung bindet die vollständige deklarierte Menge. Erst der bestätigte Rücklauf gibt den konkreten Start frei. |
| Vollständigkeit des lesenden Entscheids | `activeBinding` vergleicht den vollständigen Verzeichnisbestand mit den verfügbaren Artefakten über `ModuleBindingKernel.missing`. Leerheit der Differenz, fehlende Namen und unlesbarer Bestand haben getrennte Ausgänge. |
| Fehlerausgang und gemeinsamer Schlüssel | `PostgresManifestRead` prüft Anzahl, Seiten, eindeutige Namen und Cursorfortschritt unter dem Schlüssel des Zugangs. Auch der neue H13-Empfänger nutzt diese Lesung. Die Diagnose reicht keinen aktiven Beleg über den Commit hinaus. |
| Tabellenprüfung | `PostgresInstallationModules.inspect` verlangt alle deklarierten Tabellen in der Zuordnung. `ManifestFactsKernel` und `EmptyModuleProof` verlangen eindeutige vollständige Befunde und lesbare Leere. `remove` bindet diese Prüfung an den Zugang und den unveränderten Zeilenzustand. |

Die Pflichtportdeklaration ist unverändert. Historische Layouts und die Laufzeitbindung
verlangen weiterhin die eigenen Wirkungs- und Gegenbelege. Der vollständige konstruktive
Nachweis nach [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) einschließlich der
  unabhängigen Werttabellen bleibt Aufgabe der
Verifikation.

## Korrekturen und Gegenprüfung

Die weiteren Archive zu `df335dc6e` und `cd894873259829e133d0bd4df1724915c711e0f1`
belegen die Korrekturen am Code. Die ersten drei Verifikationsbefunde und F-6 bis F-8 sind damit
statisch behoben.

- **F-6.** Die Existenz- und Publikationsprüfung der Herkunft, die physische
  Kataloglesung und die Abfrage der historischen Spalten verwenden nun die Relationen
  aus `pg_catalog`. Das gilt auch für die Schlüsselmetadaten beider reservierter
  Verzeichnistabellen. Beim Abgleich der tatsächlichen Aufrufer waren `keyColumns`
  und `primaryKeyName` relevant. Die vollständige Verzeichnislesung gibt keinen
  sekundären Index vor. Der neue Prozessfall vergleicht den alten und den um beide
  Zieltabellen erweiterten Nachweis. Die weiteren Fälle verlangen die Zurückweisung einer
  nicht zugeordneten Tabelle und den gleichen physischen Katalog trotz temporärer Kopien.
- **F-7.** Der erste Teil der Korrektur erfasste den gemeinsamen Schlüssel und die einzelne
  Zeile beim Prüfen des Layouts. Am Stand `df335dc6e` bestand dieselbe Lücke noch in
  `register` beim ersten `records.insertIfAbsent` ohne öffentliche Verzeichnistabelle.
  Dieser weitere Einstieg wurde an Implementer und Koordination gemeldet. Jetzt umfasst
  `withDirectoryMetadata` auch diesen Aufruf. Der Fehler behält seine technische Ursache.
  Im Werkzeug führt er nach Rücknahme zu `IN_USE`, beim Start über
  `registerForInitialization` zu `InitializationFailed` mit `PERSISTENCE_UNAVAILABLE`
  und dem Parameter `blf_installation_module`. Getrennt geprüft wurden Lesung, Registrierung,
  Beobachtung und Entfernung. Die Prüfung der Zugehörigkeit eines Belegs bleibt vor der
  Fehlerabbildung. Der Vergleich vor der Entfernung liefert für unveränderte, fehlende und
  abweichende Zeilen die gleichen Ergebnisse wie zuvor. Der unbekannte Commitausgang bleibt
  ein technischer Fehler.
- **F-8.** Die drei beanstandeten Zeilen sind umgebrochen. Die Prüfung der neuen und
  geänderten Kotlin-Zeilen im Geltungsbereich der Regel ergab keine weitere Überschreitung.

### Messgrenze

Der neue Nachlauf gehört zum Messstand `0411455de`. Der zusätzliche Zugriff zur
Namensprüfung vor der Registrierung liegt im Messfenster und ist in diesem Stand enthalten.
Im Vergleich dazu qualifiziert die spätere Änderung die reservierten Katalogquellen.
Parameter, Filter, Caches, Sperren, Reihenfolge und Anzahl der SQL-Anweisungen bleiben beim
erfolgreichen Start gleich. Der Fehlerfang zu F-7 verändert den fehlerfreien Zugriff nicht.
`Steuerung.datenbank` führt das SQL der Ersteinrichtung vor den Messaufträgen aus. H13
und die nachträgliche Übernahme der Formtabellen laufen in keinem der Replikatprofile.
Die Entscheidung des Architect zur Übernahme des Nachlaufs verlangt zusätzlich den
Identitätsvergleich der Systemrelationen in der regulären PostgreSQL-Kontrolle.

### Mutations- und Laufbelege

- Die getrennten Varianten für die Bereitschaft des Ausstellerports trafen jeweils auf
  JDK 21 und 25 den neu hinzugekommenen Startfall. Beide Varianten lieferten bei der
  betroffenen Abweisung `PERSISTENCE_UNAVAILABLE` statt `NOT_INITIALIZED`.
- Die beiden Varianten zu V-2 und V-3 lieferten sechs bzw. fünf Fehler unter je
  16 Fällen von `ModuleWriteIntegrationTest`. Die erste überging die Ressourcentabelle
  beim unabhängigen Nachweis, die zweite die Historien. Der Kopienfall endet bei
  fehlerhaftem `provenEmpty` bereits an der ersten Zusicherung. Die Prüfung der beiden
  Verzeichniszugänge erfordert daher eine gesonderte Variante mit wirksamem `provenEmpty`.
- Die Gegenprobe zu H13 und zur Formübernahme traf genau zwei von 18 Fällen derselben
  Klasse. Ohne gemeinsamen Schlüssel scheitert die Übernahme nicht wie erwartet mit
  SQLSTATE 55P03. Ohne Nachprüfung der Quellen bleibt die erwartete Abweisung des erst
  im Form-DDL erzeugten Namenszwillings aus.
- Der erste Katalogversuch lief wegen eines Ausfalls der Ausstellerprobe im Test auf JDK 25
  nicht bis zur Adapterintegration. Das dort abgelegte ältere Integrations-XML wurde
  verworfen. Ein paralleler Archivzugriff konnte der Ausstellerprobe den ersten erkannten
  Verlust vorwegnehmen. Seit `bee61ff91` gilt der simulierte erste Ausfall nur für den
  anfragenden Faden. Der Verlust gilt danach weiterhin für die ganze Komposition.
- In der wiederholten Katalogprobe auf dem früheren Produktionsstand blieb
  `provenEmpty` wirksam. Der Testbeobachter erkannte dazu die frühere Schreibweise der
  Katalogabfrage. Unter 298 Fällen scheiterten genau elf. Die beiden direkten
  Verzeichniszugänge, das Fehlen der Verzeichnis- bzw. Sperrtabelle bei Inspektion,
  vollständiger Lesung und Registrierung, die verdeckten Schlüsselquellen, der physische
  Katalog, der Prozessnachtrag und die beiden Veröffentlichungsfälle trennen die jeweiligen
  Eingriffe. Die gemeinsame Variante belegt eine Abweichung je fehlgeschlagenem Fall.
  Wo der erste Fehler eine Schleife beendet, gibt es keinen getrennten Rotbeleg für ihre
  weiteren Durchläufe.

### Ergänzung V-4 und Stand der Messung

Im Archiv `3c8e6a0dba43ee3393dfa9aad0c69f38f4b758e5` ist **V-4 behoben**.
Die Prüfung der nicht zugeordneten Tabellen in `ModuleOriginProof.publication` schließt
alle normalen und partitionierten Tabellen des Schemas `public` sowie weitere sichtbare
Tabellen ein. Präfix und Zuordnung gelten für beide Mengen. Die Ausführung mit einer
temporären Sicht über einer öffentlichen unbekannten Tabelle muss ebenso scheitern wie
die mit einer weiteren sichtbaren temporären Tabelle. Beide Fälle prüfen den ausgebliebenen
Katalogeintrag. Der erste Fall scheiterte gezielt in der Variante mit alleiniger
Sichtbarkeitsprüfung. Die Änderung der Ersteinrichtung betrifft die Vorlage des Modellprofils
vor dem Start der Messreplikate.

Die PostgreSQL-Kontrollen vergleichen bei `shadowCatalog` die tatsächlich aufgelösten
Relationen vor und nach der temporären Überdeckung. Die reguläre Überprüfung der
Katalogquellen und die getrennten Fehler bei ihrer Überdeckung tragen damit die
Standabgrenzung des Architect. Eine Aussage über die Größe des Laufzeitunterschieds oder
eine Freigabe der Skalierungsquote folgt daraus nicht. Die Messauswertung erfolgt gesondert.

### Prüfstand vor der Übergabe

- Der Lauf vom 31.12.2026 bis 08:31:55 MEZ auf `3c8e6a0db` endete mit Exit 0.
  Die XML-Berichte enthalten je JDK 15 erfolgreiche Fälle in `KompositionsStartTest`.
  Von 298 PostgreSQL-Fällen bestanden alle, davon 29 in `ModuleWriteIntegrationTest`.
  Alle fünf Integrations- und Generatoreinheiten waren erfolgreich.
  Der Vertragslauf meldet 637 Erfolge. Die 80 Vertragsgegenproben entsprachen dem
  erwarteten Ergebnis. PERS-CT-30 bis PERS-CT-33 sind in Memory und PostgreSQL belegt.
- Geprüft wurden auch die Berichte von `ManifestStructureTest`, `ManifestKernelLawsTest`,
  `ManifestValueLawsTest`, `ModuleBindingLawsTest`, `ModuleRegistryTest`,
  `ManifestWiringTest`, `ManifestLayoutJdbcTest` und der Fall `MANIFEST_NEUTRAL_VALUES`
  in `ContractViolationTest`. Die Tests der unveränderten Einheiten des Kerns und
  von `blf-testing` wurden laut Stempeln übernommen. Die geänderten Testeinheiten
  der Referenzanwendung und des PostgreSQL-Adapters liefen auf beiden JDKs.
- Beide Pfadlisten gegen den letzten Codeprüfstand und den Messstand stimmen mit Git
  überein. Das Archiv `081b37623dfc648382592408b216b9de37460829` unterscheidet sich vom
  Positivlauf nur durch die Abdeckungsmatrix und sieben Stempeldateien.
  Die fünf Eingangshashes der geänderten
  Einheiten stimmen mit den Protokollen überein. Die Matrix enthält 5.040 gekennzeichnete
  Fälle und 565 Festlegungen ohne Nachweis bei null Befunden. Die Zunahme von 19
  entspricht zwei JVM-Fällen und 17 Integrationsfällen. `git diff --check` war leer.
- Die getrennte Gegenprobe zu V-4 auf `3c8e6a0db` beschränkte die Abfrage auf
  das Schema `public`. Der XML-Bericht vom 31.12.2026 um 08:42:55 MEZ enthält genau
  die beiden ausgewählten Fälle. Die temporäre Sicht über der unbekannten öffentlichen
  Tabelle blieb grün. Bei der sichtbaren fremden Tabelle blieb die erwartete
  `SQLException` aus. Damit versagt jeder der beiden Fälle bei Wegfall des zugehörigen
  Teils der Prüfung. Gradle endete mit Exit 1 und Make mit Exit 2. Der Testfilter
  schloss die Vertragssuite aus. Der deshalb fehlende Vertragsbericht führte beim
  Stempellauf zu `ERROR`. Der Nachweis stützt sich auf die einzelnen JUnit-Ergebnisse.

### Aufteilung der Tests

`make gates` meldete auf `081b37623` vier Treffer in `make solid-check`. Einmal überschritt
die Länge der Klasse `ModuleWriteIntegrationTest` den Grenzwert, dreimal die zyklomatische
Komplexität der JDBC-Proben. Die Nachschau des Archivs
`272f27a37c175ab08ff1d5840473b31080a3d59d` ergab Folgendes.

- Die beiden Testklassen teilen sich in 15 Fälle in `ModuleWriteIntegrationTest` und
  14 in `ModuleInventoryIntegrationTest`. Beide verwenden `MitPersistenzUmgebung`.
  Der Vergleich der Testnamen, Kennungen, Fallkörper und Zusicherungen ergab vollständige
  Übereinstimmung. Die gemeinsamen dateiprivaten Hilfsfunktionen behalten ihre Wirkung.
- `advisoryLock` prüft weiterhin die Funktion für den jeweiligen Schlüssel, `confirmBinding`
  zählt die Aufrufe des Startfadens unter denselben Bedingungen und `metadataQuery` behält
  die Schlüsselprüfung für Archiv, Sperre und Verzeichnis sowie den Übergang zu `moduleQuery`.
- Plan, Zielzeilen und Sensor nennen die Aufteilung. Das Delta enthält keine Änderung an
  den Produktionswegen oder an den Prüfschwellen.

Auf diesem Stand endete `make solid-check` am 31.12.2026 um 08:37:26 MEZ mit
Exit 0. Die Prüfung von 1.754 Kotlin- und zehn Java-Dateien ergab null Befunde.
Der frühere Gesamtlauf von `make gates` hatte auf `081b37623` Exit 2.
Der erneute Gesamtlauf, die frische Ausführung der aufgeteilten Fälle und die
physischen Durchstiche sind eigenständige Belege vor Abschluss des Slice.

Die Nachschau verwendet ausschließlich die übergebenen Laufbelege und die eigenen
Wegwerfkopien der geprüften Commits. Sie hat keine eigenen Gates oder Durchstiche gestartet.

## Negativbefunde

Die Zeilen beziehen sich auf das korrigierte Delta im Lieferstand.

| Bereich | Ergebnis |
|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` · Katalog, Verzeichnis, Formübernahme, Herkunft und Veröffentlichung | geprüft, ohne Befund |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` · Ressource, Historien, Kopien und fehlende Quellen | geprüft, ohne Befund |
| `blf/adapters/driven/blf-persistence-postgresql/src/test/` · SQL-Erwartungen und Fehlerursachen | geprüft, ohne Befund |
| `blf/core/blf-engine/` · Bindung und vollständige Lesung | geprüft, ohne Befund |
| `blf/core/blf-security/` · Ausstellerport | geprüft, ohne Befund |
| `blf/testing/blf-testing/` · Vertragsfälle und Gegenprobe | geprüft, ohne Befund |
| `referenzanwendung/src/main/` · Urheberwechsel und Übergabe zur Wiederanwendung | geprüft, ohne Befund |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/` · beide Kompositionen | geprüft, ohne Befund |
| `referenzanwendung/src/test/` · Start und Bereitschaft des gespeicherten Empfängers | geprüft, ohne Befund |
| `referenzanwendung/src/messung/` · Abgrenzung der Einrichtung von den Aufträgen | geprüft, ohne Befund |
| `docs/plan/planning/` · Präzisierungen zu den Korrekturen und H13 | geprüft, ohne Befund |
| `docs/developer/` · Abdeckungsmatrix | geprüft, ohne Befund |
| `harness/` · Target-Zeilen in den Änderungscommits | geprüft, ohne Befund |
| `harness/sensors/` · JVM- und Integrationstests | geprüft, ohne Befund |
| `stempel/` · Änderungen und Laufbelege | geprüft, ohne Befund |

## Summary

| Kategorie | Im Zwischenstand | Offen im Lieferstand |
|---|---|---|
| HIGH | 1 | 0 |
| MEDIUM | 1 | 0 |
| LOW | 1 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Sperrmenge aus abweichendem Bestand ·
Ausnahme des Adapters außerhalb der Abbildung · Kotlin-Zeile über 120 Zeichen

## Verdikt

**Merge-blockierend:** nein. F-6 bis F-8 sind im geprüften Delta behoben.
Die Korrekturen zu V-1 bis V-4 decken auch die geprüften Gegenstellen ab.

**Übergabe:** Der Stand kann in die unabhängige Nachverifikation gehen. Die
Finding-Klassen gehören in §7 der Slice-Closure. Über die DoD, das Ergebnis
der Skalierungsmessung und die Veröffentlichung entscheidet diese Nachschau nicht.

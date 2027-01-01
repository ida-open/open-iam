# `make integration-test` — fährt die Integrations- und Generator-Einheiten der Adapter gegen ihr echtes System

Die Rechte-Lesesicht hält eine gemeinsame Sperre auf der Mandantenzeile. Ein unabhängiger Zugriff
mit `FOR UPDATE NOWAIT` scheitert. Die Lesesicht weist die UPDATE-Anweisung auch im Zeitbudget
der Policy ab und verweigert den SELECT-Aufruf der Löschfunktion des Tresors.
Bei der Übernahme fehlender Formtabellen scheitert eine zweite Veröffentlichung schon während
der ersten Lesung des physischen Bestands. Für die Ermittlung der Eigentümer weist der Adapter einen
von einer temporären Tabelle verdeckten Modulnachweis oder Bestandskatalog ab. Das gilt auch dann,
wenn unter demselben Namen in `public` keine Tabelle besteht.
Beim Schemawechsel prüft der Lauf, dass Bindungen, laufende Arbeit und Werkzeugläufe die Änderung vor
wartenden Tabellensperren verhindern. Übernahme, Modul- und Katalogwechsel prüfen beide Seiten der Zuordnung
getrennt. Der Lauf erfasst auch die ältere Einrichtung ohne Nachweis.
Die Ersteinrichtung prüft das Vorskript und die Veröffentlichung getrennt.
Die Bestandsfälle in `ModuleInventoryIntegrationTest` prüfen die physischen Quellen.
Bei fehlender Zuordnung verhindert eine durch eine temporäre Sicht verdeckte Tabelle in
`public` ebenso wie eine sichtbare temporäre Tabelle den Eintrag des Katalogs.
Beim Austragen prüft der Lauf die belegte und die aktive Leerheit unter demselben Ausschluss.
Eine Zeile allein in der Ressource oder allein in der früheren Historie desselben Artefakts
verhindert beide Nachweise und die Entfernung. Eine leere Historie im vorangestellten
Schema verdeckt keine Daten und ersetzt keine fehlende Tabelle. Temporäre Kopien der
Verzeichnis- und Nachweistabellen ergeben keine Freigabe. Der Lauf prüft die Auflösung auch
bei der Prozessaktivierung, im Vorskript und vor und nach dem DDL der Modulmigration.
Die Übernahme einer neuen Zuordnung scheitert unter der isolierten Sperre des tatsächlichen
Verzeichnisschlüssels eines Schreibzugangs. Die Formübernahme weist eine im DDL erzeugte
temporäre Kopie des Nachweises ab und gelingt anschließend auf derselben Datenbank.
Ein frischer Zugang meldet das fehlende Verzeichnis und die fehlende Sperrtabelle als
Lesefehler beim Registrieren, beim vollständigen Lesen und beim Prüfen des Bestands.
Der unmittelbare Lesezugang prüft die Verzeichnistabellen separat.
Der Lauf vergleicht die Systemkataloge auf der regulären Verbindung und nach
der Anlage temporärer Namenszwillinge. Er prüft Prozess-DDL mit Herkunftsfortschreibung,
Zuordnung im Skript, physischen Katalog sowie Registrierung und bestätigte Lesung.
Auch bei leeren Tabellen fehlt
ohne Herkunftseintrag die Bestätigung der installierten Zuordnung.

Der PostgreSQL-Lauf prüft auch den Ausschluss von Modulen und den Verlust der Bindungssitzung während einer offenen
Transaktion. Die Bindung belegt für eine nichtleere Modulmenge eine eigene physische Verbindung außerhalb des Vorrats.
Die Gegenproben unterbrechen die Bindungssitzung und prüfen die Frist der Bestätigung sowie die Freigabe.

## Vertrag

Am PostgreSQL-Port `AuditLog` liest `PERS-CT-07` die bisherige und die ausgelassene Prozessauswahl als Kette
zurück. Der Fall prüft den festen alten Hash, die Verkettung und den kanonischen Inhalt der zweiten Auswahl.

Die PostgreSQL-Kette enthält einen ausgelassenen Prozessbefehl. Die Prüfung vergleicht den gespeicherten
Entwurf und den kanonischen Inhalt einschließlich Fehlercode und Kennzeichen mit den festen Auditvektoren.
Ein neuer Adapter liest die Kennzeichen einer Prozessinstanz. Belegt eine zweite Transaktion zwischen Prüfung
und Schreiben die eindeutige Form, bleiben Objekt und Schritt der ersten unverändert.

Das Migrationspaar `order-suspension-upgrade` ergänzt nach der Kontoanlage die Spalte für einen weiteren Versuch.
`PostgresRecordMigrationIntegrationTest` vergleicht Werte und Katalog der aufgerüsteten Tabelle mit dem Bestand
und dem Neuaufbau. · seit slice-788

Das Migrationspaar `issuer-rejection-upgrade` ergänzt den Zähler der Aussteller samt Fensterende und Höchstzahl.
PostgreSQL vergleicht den Katalog samt Fälligkeitsindex mit der Neuinstallation und prüft die Fortschreibung
des Modulnachweises.

Der PostgreSQL-Vertrag prüft die Schutzlage je Typ, Mitglied und Mandant. Gleichzeitige erste Vereinigungen
am selben Schlüssel erhalten beide Urheber.

Die Vertragsfälle des Keycloak-Connectors prüfen vor und nach jedem Fall die Erreichbarkeit über eine
Benutzerabfrage an der Admin-API. Der Zugriff umgeht die gezielt eingespielten Störungen des HTTPS-Proxys.

PostgreSQL liest nach Outbox-Bereinigung dieselbe Pseudonymform mit unterschiedlichen Positionsmengen erneut.

Eine Integrationseinheit (`integration-<Projekt>-jdk<z>`) fährt den Quellsatz `integration` eines Adapters gegen die
Testumgebung aus seiner Datei `src/integration/compose.yaml`, ohne Komposition und ohne Core; eine Generator-Einheit
(`ddl-<Projekt>`) erzeugt je Paar unter `src/integration/fixtures/ddl/` (`schema.yaml` und `schema.sql` daneben) das
DDL aus dem eingecheckten neutralen Schema und vergleicht es mit dem eingecheckten; je Migrationspaar (`before.yaml`,
`after.yaml`, `up.sql`, `down.sql`) erzeugt sie mit `schema migrate` Hin- und Rückweg und vergleicht jeden für sich.
Die Generator-Einheit hat jedes Projekt mit Paar oder Migrationspaar, auch eines ohne Quellsatz `integration`; ohne den
Quellsatz hat es keine Integrationseinheit.
Vertrag nach [`SPEC-542`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 2 bis 5 und
Nr. 8; Entscheidung [ADR-0102](../../docs/plan/adr/0102-teststufen-unit-integration-e2e.md).

Rot (Exit 1) heißt: Ein Fall einer Einheit ist rot, ihr Bericht trägt nicht `PASS`, er nennt andere Ports als die Datei
`src/integration/ports` des Projekts (je Zeile eine `portId`), die Menge ihrer Vertragsfälle je Port weicht von der des
Fake-Laufs im Bericht von `make contract-test` ab, oder ein erzeugtes DDL eines Paars oder Migrationspaars weicht vom
eingecheckten ab. Exit 2 heißt Werkzeugfehler oder fehlende Vorbedingung, nie grün: Hülle aus `make test` oder Bericht
von `make contract-test` fehlt, `STICHPROBE_INTEGRATION` nennt keine Einheit, eine Compose-Datei verletzt die Form,
Docker oder ein Image fehlt, der Bericht der Fälle fehlt, ein Paar hat kein `schema.sql`, einem Migrationspaar fehlt
eine seiner Dateien, ein Verzeichnis ist Paar und Migrationspaar zugleich, die Gegenprobe eines DDL-Vergleichs greift
nicht. Exit-Codes nach [`SPEC-121`](../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4.

Jeder Lauf von `make test` räumt den Bericht von `make contract-test` ab, auch der Lauf in `make spec-abdeckung`. Danach
endet `make integration-test` mit Exit 2, bis `make contract-test` erneut gelaufen ist. · seit slice-700

`make integration-test-<Projekt>` fährt die Einheiten eines Projekts, die Generator-Einheit zuerst. `make
integration-ddl-schreiben-<Projekt>` schreibt neutrale Schemas und DDL jedes Paars und Migrationspaars neu: beim Archiv
aus der ausgelieferten Ressource, bei der Persistenz aus dem Task `ddlAbleitung` des Adapters, der die neutralen Schemas
aus dem Snapshot und den Modulkopien im Testquelltext ableitet (Paare `auftrag-aktuell`, `auftrag-historisch`,
`berechnungsstand`, `berechnungsstand-vorher`, `formtabellen-vorher`, `grundschema`, `listenobjekt`, `policydaten`,
`referenzschema`, `satztabellen`, `schemaableitung`, `upgrade-vorher`, `urheberstaende`, `urheberstaende-vorher`;
Migrationspaare `access-read-upgrade`, `account-creation-upgrade`, `order-suspension-upgrade`, `auftrag-praezision`,
`auftrag-upgrade`, `formtabelle-code`, `formtabelle-email`, `formtabelle-mobilephone`, `identity-revision-upgrade`,
`process-original-state-upgrade`, `process-start-key-upgrade`, `process-step-deferrals-upgrade`,
`process-waiting-upgrade`, `pseudonym-state-upgrade`, `pseudonymization-run-upgrade`,
`reidentification-grant-upgrade`, `vermerk-upgrade`).
Keines der drei steht in `make gates`.

## Ablauf

`tools/repo/stempel.sh integration` liest die Hüllen, die `make test` unter `build/stempel/integration/` ablegt, prüft
die Vorbedingungen und die Form jeder Compose-Datei vor Docker und rechnet den Hash jeder Einheit. Eine Einheit mit
passendem Stempel wird übernommen, von sich aus fährt keine davon; passt jeder Stempel, startet der Lauf Docker nicht
([ADR-0213](../../docs/plan/adr/0213-keine-stichprobe-bei-make-integration-test.md)). Gefahren wird über
`tools/repo/integration-test.sh`: Compose-Projekt je Lauf, Gradle-Task `integrationTest` über `tools/repo/gradle.sh`,
danach `down -v`. Nach `PASS` schreibt der Lauf den Stempel einer Einheit, die keinen passenden hatte; eine Stichprobe
mit `PASS` schreibt nichts neu. Ist eine Einheit nicht `PASS`, löscht er ihren Stempel. `STICHPROBE_INTEGRATION`
macht im Aggregat eine Einheit mit passendem Stempel zur Stichprobe; eine andere fährt ohnehin. Die Wahl ist
freiwillig, kein Gate und keine Closure verlangt sie.

**Auswahl je Testklasse** ([`SPEC-542`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10
Nr. 13; [Sensor](klassenauswahl.md)). Nennt `freigabe.tsv` die Einheit, fährt ein Lauf ohne passenden Stempel allein
die Testklassen mit einem Grund und übernimmt die übrigen aus der Ablage des Benutzers. Fährt keine, startet Docker
nicht. `auswahl.txt` im Bericht der Einheit nennt je Testklasse `gelaufen` mit Grund oder `uebernommen` mit Commit;
ohne Auswahl nennt es den Grund. Nach den Tests und vor dem Abbau prüft das Skript jeden Dienst der Compose-Datei: Ein
ausgefallener Dienst, eine gescheiterte Einrichtung und ein Abbau mit Rest ergeben keinen Eintrag `PASS`.
`OPENIAM_KLASSENAUSWAHL_MODUS=aus` schaltet die Auswahl für einen Aufruf ab.

**Voller Lauf.** `VOLLER_LAUF=welle-closure make integration-test` (ebenso `release-kandidat` und `release`) fährt jede
Einheit mit Einträgen und die in `STICHPROBE_INTEGRATION` genannte ohne Stempel, Einträge und Aufzeichnung, bei
`release` jede Einheit. Der Bericht `build/reports/integration-test/voller-lauf.tsv` nennt Angabe, Commit und je Einheit
das Ergebnis. Ist eine Testklasse rot, für die ein Eintrag mit gleichem Eingang `PASS` sagt, löscht der Lauf alle
Einträge der Einheit und endet mit Exit 1.

`make stempel-check` rechnet die Hashes ohne Docker, nennt jede Einheit ohne gültigen Stempel und ist rot für eine
verletzte Form und für eine Abweichung der Zeilen „Umgestellte Adapter“ und „Teilweise umgestellte Adapter“ der
Spezifikation von den Projekten mit Quellsatz `integration`: Jedes steht in genau einer der beiden Zeilen.

## Beispiele

`make stempel-probe` (in `make gates`) fährt `tools/repo/integration-probe.sh` als Fixture-Satz
`fixtures-integration-probe` ([`SPEC-513`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6):
Ein passender Stempel wird übernommen; trotzdem fährt der Satz allein, wenn `STICHPROBE` ihn nennt. Eingänge sind das
Skript, seine Prüfer samt `build-logic/`, der Start von Gradle samt `gradle.properties` der Wurzel und was der
gestellte Build liest. Der Zustand der JDKs und von `.cache-gradle/` ist kein Eingang; ein Fehler daran fällt erst
auf, wenn der Satz fährt.

Der Satz prüft ohne Docker: Form je verbotener und erlaubter Schreibweise, Hash je eingebrachter Form und je Eingang
der Generator-Einheit, Vorbedingungen ohne Docker-Aufruf, Lauf mit Übernahme, Stichprobe und Löschen, die
Generator-Einheit eines Projekts ohne Hülle mit zwei Paaren, `STICHPROBE` in `make test`, `make stempel-check`,
`integration-test.sh ddl` und `ddl-schreiben` gegen einen Stellvertreter von `docker` (Paare und Migrationspaare:
Aufruf von `schema migrate`, Abweichung und Gegenprobe je DDL, Form, Schreiben), der Vergleich der Vertragsfälle, die
Umgebung, mit der `tools/repo/gradle.sh test` Gradle startet (ein Stellvertreter von `gradlew` findet kein `docker`
und keinen Socket unter `DOCKER_HOST`), und die Stufengrenze des Klassenpfads an einem gestellten Gradle-Build.

## Einheiten

- `blf-archive-postgresql`: Ablage gegen PostgreSQL mit TLS und eine fremde Datenhaltung. Die Bestandsabfrage des
  Löschprotokolls unterscheidet den angefragten Mandanten von einem Eintrag für einen anderen Mandanten. Für
  Lösch- und Aufnahmezeit und für den Vermerk liest der Fall den Mikrosekundenwert und den getrennten Rest
  aus den Archivzeilen. Die Generator-Einheit hält das Archiv-DDL.
- `open-iam-connector-keycloak`: Connector gegen Keycloak allein. Der Connector spricht mit einem HTTPS-Proxy im Test.
  Der Proxy leitet weiter, schreibt die schreibenden Aufrufe mit und spielt die Störungen der Vertragsfälle ein. Die
  Fälle laufen mit den Fähigkeiten `uniqueMatchKey` und `targetDerivedReasonCode`
  ([`SPEC-450`](../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) Nr. 10). Dazu
  kommen die Rechtegrenze des Service-Accounts, Fehlerantworten (Rechte, Geheimnis, fehlende Gruppe), der Realm
  `master` und ein Realm, dessen Name im Pfad kodiert werden muss: Admin API und Token-Endpunkt antworten unter dem
  prozentkodierten Segment, und Keycloak dekodiert es genau einmal; ein nicht geführter Name aus 255 Codepunkten
  außerhalb der BMP endet am Token-Endpunkt mit 404 und damit mit `TARGET_DEFINITION_MISSING`
  ([`SPEC-220`](../../spec/specification.md#spec-220--keycloak-gegenstand-operationen-und-abgleich) Nr. 1 c) (3)).
  Der Selbsttest (Nr. 9) besteht mit der Pflichteinrichtung; der Proxy führt die Anfragen in Reihenfolge und belegt
  Token, die drei Aufrufe des Selbsttests und danach die Suche. Zwei weitere Service-Accounts tragen zur
  Pflichteinrichtung `view-realm` bzw. eine Rolle aus einer Gruppe: `readState` und `apply` enden mit
  `INSUFFICIENT_RIGHTS` ohne Aufruf nach dem Selbsttest und ohne Schreiben. Den
  Realm des Ziels bringt `src/integration/realm-openiam-ziel.json` mit, den kodierten
  `src/integration/realm-kodiert.json`, beide mit der Pflichteinrichtung am Service-Account von `openiam-provisioning`;
  dass er im ersten dieselben Rollen und Gruppen trägt wie im Realm der Referenzanwendung, hält
  `RealmRechteKopplungTest` in `make test`.
- `blf-persistence-postgresql`: Generator- und Integrationseinheit der Persistenz (`SPEC-542` Anm. 10 Nr. 9).
  Die Schemafälle prüfen die reproduzierbare Ableitung, den Adapter-Rundlauf auf der Fixture und die Wirkung von
  Eindeutigkeit und Index. Ein zweiter Fixture-Klon prüft Aufbau und Speicherung mit DML-Rechten. Die JDBC-Spur
  hält die Anweisungen beider Transaktionen fest, die getrennte Katalogprobe den erhaltenen Schema- und Rechtstand.
  Die Objektfälle prüfen die Zeilensperre bis zum Transaktionsende und den Berechnungsstand bei veralteter Version und
  erfolgreicher Löschung. Die registrierte Relation prüft die Fehlerzuordnung bei einem doppelten Schlüssel.
  Die begrenzte registrierte Mandantentilgung liest die Marker am entfernten Objekt, am übrigen Objekt und beim zweiten
  Mandanten getrennt.
  Die Fälligkeitsprobe prüft die Lease-Grenze auf Nanosekunden und lässt verworfene Aufträge aus.
  Der Vertragsfall zu `due` nach eigener Änderung prüft, dass ein zweites `due` derselben Transaktion übernommene und
  nach `QUARANTINED` gesetzte Aufträge auslässt und den unverändert gelassenen wieder vorn liefert.
  Ein gespeicherter Versuchszähler außerhalb des Int-Bereichs behält seine JDBC-Fehlerklassifikation.
  Der Audit-Schreibpfad beobachtet in beiden Ketten die Kopfsperre, gespeicherte Ergänzungen und das gemeinsame
  Schreiben oder Rückrollen von Ereignis und Kopf.
  Cursor, Prüfpunkte, Archivpräfix und Kopf werden auch beim fortgeschriebenen Bestand aus dem gebundenen
  PostgreSQL-Lesebild beobachtet. Ohne Installationskennung liest `readHead` allein, ob die Installation einen
  Kettenkopf hat; jeder andere Zugriff auf ihre Kette wird abgewiesen.
  Beide Lesewege schließen Positionen bis einschließlich null ein und trennen die Mandanten. Die Prüfung liest
  fremde Installationskennungen auch bei gleicher Position über Seitengrenzen und hinter einer beschädigten Zeile.
  Der gewöhnliche Leseweg weist fremde Cursor ab und lässt fremde Zeilen aus.
  Die gemeinsamen Fälle der Urheberträger beobachten die einmalige Einrichtung, die transaktionale Mengenvereinigung,
  den Mandantenbestand, die reguläre Objektanlage mit der exakten Menge der Positionsurheber und die
  Kantenanlage und Entfernung mit fortgeschriebener Standmenge. Sie beobachten die typgebundene
  Objektträgerentfernung mit beiden Objektbezügen eines Zuweisungsschlüssels, die Verknüpfungslage und die
  begrenzte Erasure auf den echten PostgreSQL-Tabellen. Die Bestätigung prüft das Warten konkurrierender
  Transaktionen, den Mengenvergleich, die Bestätigenden und die Lesung älterer Positionen. Die Suche erfasst
  auch die Ersatzmengen und ein einzeln unbekanntes Attribut. Bei einem unbestimmten Wert bleiben Objekt
  und Historie erhalten. Der abgefangene Konflikt bricht die Transaktion ab.
  Lesung und Commit danach melden einen Programmfehler ohne Fehlercode.
  Die Abweisung des Abschlusses setzt die Prüfung des Konflikts und beider Folgeabfragen voraus.
  Bei fehlender Sperre, widersprüchlicher Änderung und fremdem Mandanten stammt die übermittelte
  Ausnahme vom geprüften Speicheraufruf.
  Ein Ausfall der Transaktion bei einer erwarteten Abweisung erreicht den Vertragsbericht als `ERROR`.
  Der Schemawechsel erhält bestehende Mengen und seine Wiederholung die Bestätigungen. Eine SQL-Abfrage
  vergleicht den gespeicherten Zeitpunkt je Art der bestätigten Lage.
  Der Rückstandsvertrag zählt den vollständigen mandantenbezogenen Bestand
  auch bei begrenzter Leseseite und nach Archivbestätigung, Abbruch und Objekttilgung.
  Der Einrichtungsdurchstich prüft den gebundenen vorherigen Katalog, den gemeinsamen Abschluss sowie die
  Wiederkehr nach späterer Mandantenanlage, fortbestehende historische Layouts, die Prüfung des Trägerschemas beim
  gebundenen Abschluss und das
  vollständige Rückrollen von DDL und Einrichtung.
  Zur Versionsherkunft hält die Einheit die registrierte Historie, die Transaktionsbindung und die Löschung.
  Nach der Bereinigung der Outbox liest sie den Positions-, Entscheidungs- und Branch-Bezug eines Prozessbefehls.
  Die Tresorfälle tragen Rollenbindung, Referenzänderung und die Wirkung bei Eindeutigkeitsverletzung. `VLT-CT-07`
  beobachtet die Sperre des gebundenen Eintrags an zwei Verbindungen bis Commit und Abbruch, auch gegen jede ändernde
  Operation; die Laufzeitrolle bindet allein über die freigegebene Funktion.
  Der Nachtrag gibt einem Tresor ohne diese Funktion die gebundene Lesung, ohne Einträge und Tabellenrechte zu ändern.
  Ein Fehler in jeder Tresorfunktion ist `TransactionFailed` nach seinem SQLSTATE, ohne die Meldung des Servers.
  `RechtepruefungLesefehlerIntegrationTest` lässt den Server Lesungen abweisen, die Wächter, Vorschau und Entscheidung
  erreichen: Datensätze, Sperre der Zähler, Lesesicht und Neuberechnung, mit Deadlock, Verbindungsverlust und
  fehlender Funktion. Jede endet mit dem eingestuften `TransactionFailed`. In `withinPolicyBudget` der Lesesicht gilt
  das für Deadlock und Verbindungsverlust; bei fehlender Funktion und abgelaufener Frist meldet die Lesesicht
  `POLICY_UNAVAILABLE`, und die Transaktion liest weiter. `ModulverzeichnisLesefehlerIntegrationTest` hält die
  Einstufung an beiden Tabellen des Modulverzeichnisses, bei abgelaufener Sperrzeit und Verbindungsverlust.
  · seit slice-825
  Der registrierte Objektspeicher ersetzt und entfernt Gleichheitsformen mit dem Wert, und von zwei gleichzeitigen
  Anlagen eines eindeutigen Klartexts gelingt je Schlüsselstand genau eine. · seit slice-317
  `PDS-CT-07` liest die Formen je Wert über die Lesesicht aus den Tabellen des registrierten Objektspeichers, auch nach
  dem Entfernen eines Schlüssels und dem Löschen. · seit slice-631
  Die Vertragsfälle `PERS-CT-28` laufen gegen PostgreSQL in den Aufbauten von Satz-, Relations-, Zähler- und
  Neuberechnungsspeicher: Nach der Verletzung oder dem gemeldeten `CONFLICT` endet `execute` mit einer Ausnahme, und
  nichts ist festgeschrieben. Die Fristfälle lassen den Lesegang der Policy an einer Sperre (`57014`) und an einer
  umbenannten Tabelle (`42P01`) mit `POLICY_UNAVAILABLE` enden; die Transaktion schreibt danach fest.

## Grenze

Keycloak spricht in der Einheit des Connectors HTTP. TLS endet am Proxy; die TLS-Einrichtung von Keycloak selbst prüft
`make keycloak-e2e-embedded`.

Die Probe fährt kein Docker. Dass `integration-test.sh` Compose, Gradle und den Generator richtig ruft, belegt allein
ein Lauf von `make integration-test`. Die Stufengrenze folgt den erklärten Projektkanten, nicht den aufgelösten
Klassenpfaden; eine Kante, die erst die Auflösung erzeugt (etwa über eine Ersetzungsregel), sieht sie nicht.

Den Snapshot der Persistenz (`registryStoreTypes`, `policyDataTypes`, `schemaAbleitungTypes` und `listenobjektTypes` in
`DdlFixtureQuellen`, Schemaressourcen der Core-Module als Kopie unter `ddl/referenzschema/module/`) hält
`DdlFixtureCoreTest` der Referenzanwendung in `make test` gegen den Core: Die Snapshots gleichen in jedem Feld außer
`version` denen, die die Typregistratur aus den Testtypen unter `referenzanwendung/src/test/` bildet; aus den Testtypen
und den Modulressourcen leitet der Adapter `schema.yaml` von `referenzschema`, `policydaten`, `schemaableitung` und
`listenobjekt` byte-gleich ab, `schema.yaml` von `berechnungsstand` gleicht der Ableitung des Berechnungsstands der
Referenzanwendung, und jede Kopie gleicht der Ressource ihres Moduls. Ebenfalls in `make test` hält
`DurchstichAltformTest` die Kopien aus dem Bestand des Quellsatzes `durchstich`: jeden Abschnitt einer Datei unter
`altformen/` gegen `schema/durchstich.sql`, die Modulkopien `durchstich-record.yaml` und `durchstich-record-values.yaml`
unter `ddl/schemaableitung/module/` und die ganzen Kopien `altformen/recalculation-job-legacy.sql` und
`ddl/auftrag-historisch/quelle/registry-text-v2.yaml` gegen die Ressourcen dieses Quellsatzes; was eine Altform nach der
Zeile `-- Ergaenzung` trägt, hält er nicht. `version` vergleicht der Fall nicht: Im Core ist sie der Hash über die
übrigen Felder, im Snapshot leer. Die Testtypen selbst sind nicht gegen einen Fall der E2E gehalten; die Modulressourcen
von `satztabellen` und `schemaableitung` gehören keinem Modul des Core.

Die Integrationseinheit der Persistenz fährt die Vertragsfälle der Ports aus ihrer Datei `ports` auf den DDL
`grundschema`, `policydaten`, `referenzschema` und `satztabellen`, die von `record-store` auf `satztabellen` mit dem
Speicher über dessen Modulressource. Diese Modulressource ist eine Kopie der Probedeklaration aus `blf-testing`
(`record-probe.yaml`, Probetabellen je Form des Doubles); weicht die Kopie ab, endet die Einheit, bevor ein Fall des
`record-store` läuft. Auf `referenzschema` weist ein Speicher mit Modulressourcen im Mandantenpfad jede
Operation auf einer nicht deklarierten Tabelle ab. Dazu fährt sie auf `grundschema` die Systemfälle der Speicher für
Mandanten, Befehle, Zähler, Outbox und Neuberechnung, auf `schemaableitung` die Ableitung des Schemas mit Schlüsseln,
Index und erzeugten Constraints, und auf Altformen der Referenzanwendung die Systemfälle von Recordstore, Mandantensatz,
Satzwerten, Objekt- und Relationsspeicher: Sperren und ihre Reihenfolge, Zeitpunkte auf die Nanosekunde, Altformen der
Spalten (JSONB, Mikrosekunden ohne Rest) und Seitenanker je Mandant sowie die zweite Lesung einer Transaktion, die
sieht, was eine andere Verbindung dazwischen an Objekt, Kante oder Urhebermenge festgeschrieben hat. Auf einer
lokalen Probetabelle liest der RecordStore BOOLEAN `false` und nach CAS dieselbe Spalte als SQL-`NULL`. Auf
`referenzschema` fährt sie die Signaturen
der Ports, die Provisionierungsaufträge (auch mit den Objekt- und Relationstabellen der Altform) und die Rechte des
Tresorschemas nach `PostgresVaultSetup` an eigenen Logins, dazu am registrierten Objektspeicher portable Werte in
Live-Spalte und Historie, Listengleichheit in Reihenfolge, eine im Mandanten mehrdeutige Kennung und den Beleg der
Versionsherkunft (Transaktionsbindung, Lesebereich, Schutz in der Historie, Löschung je Mandant) und lange
Principal-Paare in `iam_principal_link`: exakt gespeichert, über den Suchschlüssel gefunden, eine zweite äußere
JSON-Kodierung als dasselbe Paar abgewiesen. Auf `listenobjekt` prüft sie numerisch gleichwertige benannte
Dezimallistenänderungen mit Urheberfortschreibung
und unveränderter Nachbarposition sowie Text-, Ganzzahl- und Dezimallisten in
Objektspalte und Historie als exakte JSON-Strings und die Abweisung nichtkanonischer Werte. Auf `upgrade-vorher`
installiert sie den Hinweg je Migrationspaar und liest den Bestand im Schema des Moduls; die früheren Modulschemas
liegen allein unter `ddl/upgrade-vorher/module/`, die Zielschemas sind die Kopien unter `ddl/referenzschema/module/`
oder das Ausgangsschema des nächsten Paars: bei `process-waiting-upgrade` das von `process-start-key-upgrade`, bei
diesem das von `process-original-state-upgrade`, bei jenem das von `process-step-deferrals-upgrade`. Nach den vier
Prozess-Hinwegen und dem Nachschritt `postgresql-process-start-key.sql` trägt eine Bestandsinstanz ihren
gewöhnlichen Startschlüssel ohne Ereignisversion, Urheber, Belegfelder und Zahl der Durchläufe ohne Versuch. Nach
`process-original-state-upgrade` allein behält eine Instanz mit Startschlüssel ihre Werte, beginnt an den
vier Belegfeldern ohne Wert und liest Einträge, leere Listen, 0 und keinen
Wert je so, wie sie geschrieben sind. Nach `process-step-deferrals-upgrade` allein behält eine Instanz mit
Belegfeldern ihre Werte und beginnt an `step_deferrals` ohne Wert; Bestand und neue Zeile nehmen danach Zahlen an.
Der Hinweg `pseudonymization-run-upgrade` erhält erfassten Schlüsselstand und Siegelzeile.
Der anschließende Hinweg `reidentification-grant-upgrade` ergänzt die leere Freigabetabelle der Rückführung.
Nach `issuer-rejection-upgrade` ergänzt `rekey-count-upgrade` die Spalte `opened_count` ohne Wert an bestehenden
Läufen beider Arten. Der Katalog der Tabellen für Schlüsselstand, Siegel, Läufe und Freigaben gleicht dem der
Neuinstallation. Die Auditvektoren prüfen Ereignisse mit und ohne `unreadable`. · seit slice-740
Eine Folgeanlage mit derselben Triggerkennung kommt hinzu, eine wiederholte
Folgeanlage und ein wiederholter gewöhnlicher Schlüssel scheitern am eindeutigen Index. Auf `referenzschema` scheitert
dieselbe Folgeanlage aus einem zweiten Schritt (gleiche Elterninstanz, gleiches Ereignis) am eindeutigen Index, die zu
einem anderen Ereignis derselben Elterninstanz gelingt. Der Nachschritt `postgresql-process-follow-up-key.sql` bindet
Folgezeilen in `RUNNING`, `COMPLETED` und `FAILED` an den Folgeschlüssel im Text von `CanonicalJson`, lässt eine
gewöhnliche Zeile und Zeilen ohne `follow_up_of.instanceId` unberührt, vergibt bei zwei und drei Zeilen mit demselben
Schlüssel ihn an die kleinste `instance_id` als vorzeichenlose Bytefolge, vergibt einen belegten Schlüssel nicht, ein
zweiter Lauf ändert nichts, und in zwei Mandanten mit demselben Schlüssel gilt die Regel je Mandant.
Auf einer leeren Datenbank mit der Altform `record-types-legacy.sql` fährt sie den Vorschritt
`postgresql-record-types.sql` des Adapters mit Abbruch ohne Änderung und danach die Hinwege von
`process-waiting-upgrade`, `process-start-key-upgrade`, `process-original-state-upgrade` und
`process-step-deferrals-upgrade` mit dem Nachschritt; die
Prozesstabellen gleichen danach denen von `referenzschema`, die Tabellen der Kontoanlagen und der
Provisionierungsaufträge denen von `upgrade-vorher`, die Audit-Tabellen ihrer Altform bis auf `correlation_id`. Der
Hinweg `account-creation-upgrade` erhält Anlagenachweis, Zielpaar und Auftrag des Bestands, macht die Zielvorgabe
optional und ergibt für Kontoanlage, Zielpaar, Auftrag und
Ausnehmung den Katalog von `referenzschema`.
Der Speicher der Neuberechnung liest skalare und portable Vermerke aus derselben
Textspalte; portable Werte tragen einen Typ- und Formatmarker, die skalaren Leser weisen sie ab, und zwei Kodierungen
desselben Dezimalwerts gelten gleich. Die Altformen (Outbox mit `bytea`-Nutzdaten, Mandantentabelle, Objekt- und
Relationstabellen, Datensatztypen vor dem Vorschritt, Audit-Tabellen, Neuberechnung) liegen unter `altformen/` bei den
Fixtures; sie sind keine Paare nach Nr. 8. Die Sätze der Provisionierungsaufträge schreibt der Testtyp
`Provisionierungsauftrag` unter `src/test/` der Persistenz; `ProvisionierungsauftragKopplungTest` der Referenzanwendung
hält ihn in `make test` gegen `ProvisioningRecords` des Moduls `open-iam-provisioning`; die Spalten des Principal-Paars
schreibt der Testtyp `Principalpaar`, den `PrincipalpaarKopplungTest` gegen `PrincipalPair` des Moduls
`open-iam-identity` hält.

Auf `grundschema` prüft der Zählerfall am laufenden PostgreSQL den regulären Rechtesschlüssel der geteilten
Sitzungssperre. Ein eigener PostgreSQL-Zugang beobachtet sie während des Lesens und nach dem Rollback sowie
ihre Freigabe nach der Rückgabe derselben Verbindung an den Pool.

Auf `grundschema` fährt die Einheit die Audit-Ketten beider Geltungsräume: Wurzel, Rohwerte und Rollback samt Kopf,
die Sperre am Kopf beim konkurrierenden Append, Archivpräfix und Cursor, die Ergänzungen mit festen JSON-Orakeln,
Drift- und Governance-Spalten im Hash, tief verschachtelte Governance, die Bindung des ersten Installationsprüfpunkts
und das Lesebild der Prüfung (Seiten, Prüfpunkte und Kopf aus einem Stand, beschädigte Zeile an ihrer Stelle, leere
Ketten ohne Kopf-Anlage, beschädigter Prüfpunkt als `Damaged`, nicht lesbare Kette als `TransactionFailed`, Governance
mit leerem und ohne Feld). Prüfpunkte behalten Signaturzeit und große Sequenzen; die festen Vektoren
`audit/checkpoint-signatures.tsv` bestehen nach dem Rücklesen eine Signaturprüfung mit JCA. Auf der Altform
`audit-writer-legacy.sql`, die die Altform `durchstich-audit.sql` (Audit-Abschnitte des Durchstich-DDL) additiv
erweitert, schreibt sie Altketten ohne Neusiegelung fort. Die Glieder schreibt der Testtyp `Kettenglieder` unter
`src/test/` der Persistenz über den Port; `AuditKopplungCoreTest` der Referenzanwendung hält in `make test` seine
Glieder gegen `ChainedAuditWriter` des Core und die Vektordatei gegen die Testdatei von `blf-security`.

Auf `berechnungsstand-vorher` prüft die Einheit den Übergang zur Tabelle `blf_recalculation_stand`: überlappende
Altaufträge, historische Cursor der Aktivierungsgruppen, eine fehlende Quittung, eine vorinstallierte leere Zieltabelle
und einen vorhandenen Zielnamen weist er ab, ohne den Bestand zu ändern; mit verschobenem Cursor installiert er das DDL
von `berechnungsstand`. Auf `auftrag-historisch` installiert sie den Hin- und Rückweg von `auftrag-upgrade` mit dem
Katalog von `auftrag-aktuell` als Ziel und dem Abbruch des Rückwegs bei einer Aktivierungsursache; auf der Altform
`recalculation-job-legacy.sql` dazu `auftrag-praezision`, die Altform `durchstich-neuberechnung.sql` und die
Vertragsfälle des Auftragsspeichers. Am Grundschema nach dem Rückweg von `vermerk-upgrade` installiert sie dessen
Hinweg: Ein vorhandener Vermerk behält jedes Feld und führt keinen Auftrag, eine Wiederholung ändert nichts. Zwei
gleichzeitige Übergänge warten auf einen offenen Schreiber, und genau einer richtet die Spalte ein.

Die Löschung von Gleichheitsformen darf vor der Übernahme eine volle Gruppe aus der Formtabelle des geltenden Stands
entfernen. Reicht diese Tabelle allein nicht, scheitert die Gruppe atomar. Nach der Übernahme erreicht sie die leere
Gruppe über beide Ablagen hinweg und erhält die Formen des anderen Schlüssels. · seit slice-739

Auf `formtabellen-vorher` übernimmt die Einheit den Bestand mit den Hinwegen `formtabelle-*` in die Formtabellen der
Werte. Sie liest die Zeilen geltender und früherer Werte je Objekt, Attribut und Mandant und hält Klartext, Token und
fremde Schreibungen heraus. Laufende Prozessinstanzen, offene Ereignisse, geltende Formen ohne ihr Attribut in der
Historie und Formen der Historie ohne `pfm_` brechen den Lauf vor jeder Wirkung ab; ein Fehler in der letzten Tabelle
hinterlässt keine der vorigen. Der Lauf wartet auf einen offenen Schreiber und sieht dessen Instanz. Eine Wiederholung
füllt nichts nach, und eine `pfv_` ohne `pfm_` oder Objekttabelle bleibt der übrigen Migration. Den Weg über das Skript
und den Generator fährt kein Fall.

Alle Klassen der Einheit teilen eine Testumgebung je Lauf (`MitPersistenzUmgebung`). Jeder Fall, den die Inventur der
Teststufen als Integration der Persistenz führt, liegt in dieser Einheit, außer einem, der E2E ist: der
Fall „d migrate erhaelt alte Auftraege …“ von `RecalculationStandUpgradePostgresTest` läuft den Worker der
Neuberechnung und läuft hinter `make e2e-embedded`. Ein Diff allein in der Persistenz ändert keinen Auslöser der E2E
(`SPEC-542` Anm. 10 Nr. 7).

Der Wächter der Unit-Stufe erkennt Docker allein über den Namen im `PATH` und über `DOCKER_HOST`. Ein Test, der
`docker` über einen absoluten Pfad (`/usr/bin/docker`) startet oder den Standard-Socket direkt öffnet, kommt durch;
ob eine Bibliothek wie Testcontainers nach der fehlgeschlagenen Strategie über `DOCKER_HOST` auf den Standard-Socket
zurückgreift, ist nicht belegt.

Die Persistenzeinheit prüft an einer PostgreSQL-Datenbank die installationsweite Leerheit der aus
einer Modulressource und aus registrierten Typen abgeleiteten Tabellen nach SPEC-428 Nr. 8 b).
`ModultabellenNachweisIntegrationTest` prüft das Austragen gegen den Nachweis der Modultabellen (`SPEC-256` Nr. 1):
leere und in Objekt-, Historien- und Ressourcentabelle belegte Module, auch aus einem früheren Layout, und fehlende,
unvollständige, widersprüchliche und standfremde Nachweise. Ersteinrichtung, Übernahme, beide Wege der Migration, die
Prozessaktivierung, die Formtabellen der Werte und die Nachrüstung der Lauftabelle und der Freigabeliste
der Installation schreiben den Nachweis mit ihrem DDL
oder lassen Schema und Nachweis unverändert; je Präfix des Frameworks verhindert eine Tabelle ohne Zuordnung ihn.
`BereitstellungsskriptIntegrationTest` belegt: Ein Skript, das die gemeinsame Transaktion beendet, bricht jeden Weg mit
einer Anweisung an den Betreiber ab.
Ausgangspunkt eines Bestands ohne die Tabelle des Nachweises ist das Paar `modulherkunft-vorher`. Den Aufruf
`ModuleRegistry.deregister` selbst fährt `ModuleRegistryPostgresTest` in `make e2e-embedded`.

Die Persistenz stellt eine isolierte Falldatenbank samt Bestandskatalog mit pg_dump und pg_restore aus dem
gepinnten PostgreSQL-Dienst wieder her. Zwei eingeschränkt registrierte Leser, eine konkurrierende Schreibtransaktion
und getrennte Sicherungs- und Migrationsunterlagen prüfen den Bestand, die Zeilensperre und den Abbruch bei
unvollständiger Einrichtung. Die Katalogtabelle unterscheidet den fehlenden Nachweis von einem technischen Lesefehler.

Eigene Fälle lesen am Referenzschema die Zeilen beider Formtabellen eines stabil pseudonymisierten Attributs mit SQL:
Anlage, neuer Wert, Entfernen des Werts, Rückkehr unter einem neuen Schlüssel, Entfernen eines Schlüssels über beide
Tabellen, Löschen, Tilgung des Mandanten und Abbruch.

Die PostgreSQL-Integration fährt den gleichen Manifestkatalog (PERS-CT-31 bis PERS-CT-33) an der
Schemaressource und den Typ-/Historien-/Formentabellen. Reguläre Leser und Registrierungen verwenden
denselben transaktionsgebundenen Sperrpunkt, und der Aufbau prüft Bestandslesung und Transaktionsfehler.

## Einrichtung der Prozessaktivierung im Entwicklungsaltbestand

Die PostgreSQL-Integrationsfälle verwenden die abgeleiteten Paare `prozessaktivierung-vorher` und
`prozessaktivierung`. Der externe Installer prüft eine aktive Prozessdefinition, einen unklaren
Katalogstand, eine oder beide vorhandenen Zieltabellen sowie einen regulären Bestand mit historischen
Prozessständen und gebundenen Instanzen. Die Prüfung vergleicht den Fach- und DDL-Stand vor und nach
Abweisung sowie den Katalog nach erfolgreicher Einrichtung mit der frischen Ableitung. Die Vertragsfälle
`PERS-CT-02` und `PERS-CT-10` beobachten am PostgreSQL-Adapter den erneuten Zählererwerb und den
offenen numerischen Primärschlüsselbereich.

Die PostgreSQL-Prüfung liest auch Kennungen ungültiger Form aus Audit-Ereignissen ohne Kopf.

## Abschaltzustand der Ablage

Das Migrationspaar `archive-state-upgrade` ergänzt die Installationstabelle für den Abschaltzustand.
Der Persistenzlauf vergleicht den Katalog nach dem Hinweg mit der Neuinstallation und prüft den leeren Bestand.
Die Übernahme in die Formtabellen mit Modulnachweis richtet die Tabellen von `blf-engine` einschließlich
des Abschaltzustands aus der aktuellen Zuordnung und dem Referenzschema ein.

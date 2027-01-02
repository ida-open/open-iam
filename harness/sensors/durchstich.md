# `make e2e-embedded` — E2E der Basiskomposition gegen PostgreSQL

## Vertrag

Beide E2E-Targets führen das Vorskript zur Sperrung der Module vor dem DDL der Ersteinrichtung aus.

`ModuleWritePostgresTest` trennt die physische Sitzung vor einem Objektbefehl, vor dem Worker und zwischen
Lesung und Audit. In beiden Kompositionen weisen die zuvor erhaltenen Empfänger des Katalogs und der
Neuberechnung auch Aufrufe mit ungültiger Form und Arbeit über alle Mandanten ab.
In der Modellkomposition lässt ein abgewiesenes zweites `attach` die bestätigte Bindung wirksam.
Die ursprüngliche Instanz bleibt auch nach einer neuen Bindung gesperrt. Registry-Text und
Versionsherkunft prüfen die Sperre bei aktiver Bindung, geschützter Transaktion und Werkzeugzugriff.
Eine gleichnamige Herkunftstabelle im vorangestellten Fremdschema darf den Ausschluss nicht bestimmen.
`ModuleRegistryPostgresTest` prüft Ausschluss und Registrierung bei zwei Replikaten, auch ohne Verzeichniszeile.
Der Startversuch läuft bei vorhandenem und bei fehlendem Eintrag. Der Lauf vergleicht bei Daten die ganze
Verzeichniszeile. Zeilen des zweiten Mandanten, frühere Historie und fehlende Herkunft verhindern das Austragen.
Nach nachgewiesener Leere trägt das Werkzeug aus. Ohne das Modul wendet eine neue Instanz das Löschprotokoll an.
`ModelRecalculationPostgresTest` prüft den Modulschutz vor der ersten Rechtesperre des Ablehnungs-Audits.

`ProzessfortsetzungDurchstichTest` führt einen Prozess mit einer aktiven Rollenzuweisung bis zum Entzug.
Der Lauf prüft eine spätere Änderung bei einem eindeutigen Feld im Klartext und in beiden Pseudonymisierungsarten,
die Abweisung der Zuweisung an den Inhaber, das Entfernen der Eingabe und den Regelfehler bei Division durch null.
Er vergleicht alle Rollenzuweisungen des Inhabers und prüft im Audit die vollständige Folge von Vergabe,
gegebenenfalls Abweisung wegen eigenen Vorteils und Entzug mit Rolle, Empfänger, Ergebnis und Grund.
Bei einer Versetzung durch die Personalstelle ändert der Inhaber den Auftrag auf eine andere bestehende
Rolle. Der Lauf prüft die Abweisung beider Rollen am Elternauftrag und an der Folgeinstanz.
Ein neuer Kern liest das ausgelassene Feld oder die Sperre am Branch. Eine konkurrierende Schreibung nach der
Prüfung lässt den Versuch zurückrollen. Im nächsten Durchlauf lässt der Prozess den Befehl aus.

`RuntimeContractPostgresTest` fährt die Szenarien des Laufzeitports mit PostgreSQL vor und nach dem Start.
Alle vier Operationen bleiben nach einem Startfehler oder dem Schließen gesperrt. Der Einstieg mit Modell
wird vor der Initialisierung und nach dem Schließen geprüft. Kein solcher Aufruf darf eine Verbindung
aus dem Vorrat beziehen.
`RuntimePostgresTest` prüft Validierung und Simulation, gelesene Eigenschaften und Pfade, Gleichheitsabfragen,
Integritätsfehler beim Laden sowie die unveränderten Objekte, Aufträge und Outbox auch bei ungültiger Korrelation.
Die Simulation prüft das Recht am Altwert vor dem Vergleich. Ein gesperrtes Pfadziel führt mit und ohne Simulation
zur Abweisung. Die Policy verbirgt
Attribute über `HIDE`. Objektlesungen und Gleichheitsabfragen weist sie über `DENY` ab.

`ValidierungDurchstichTest` vergleicht die ausgewerteten Stände am Objektbefehl eines Principals und eines
Prozesses. Mehrere betroffene Objekte und eine ruhende Beziehung ergeben einen Eintrag der Vorschau.

`ArchivwiederanwendungPostgresTest` prüft den Beginn auf `AccessGrantChanged.v1` bei der Wiederanwendung des
Löscharchivs. Er vergleicht Identität, Urheber und Transaktion der Instanz mit der Outbox-Zeile und prüft nach
dem Start den Entzug der Beziehungen durch `DELETE_RELATION` und den Abschluss.
Ohne Governance weist die Übergabe den Auslöser und das Warten
auf `AccessRequestChanged.v1` ab. Die Broker-Fälle prüfen das Abonnement des Prozesskerns.

`IssuerRejectionPostgresTest` prüft die Abweisungen in zwei Instanzen, die Konkurrenz mit Sammelarbeit und
Kettenzugriff, die Kettenprüfung und den Worker nach Nachrüstung und Neustart. Bei abweichenden Uhren und
Einstellungen prüft er den Zeitbereich und die erste Abweisung nach dem Sammelereignis.

`GuardStandPostgresTest` prüft den eigenen Vorteil aus der Schutzlage an einer bestehenden Identität und
die Urheber der ersten Position einer neuen Identität.
`RelationStandPostgresTest` hält den Quellstand beim Relationsbefehl und beim Entknüpfen in beiden Reihenfolgen.
Eine Verknüpfung am Ziel trägt keine Urheber zur Kante bei.
Beim Archivstart prüft er die Angebotslage beider im gelöschten Angebot genannten Arten.

`CatchupScenarioDurchstichTest` fährt E2E-042 aus dem Fixture mit PostgreSQL und Broker-Double. Er prüft
je einen Befehl pro Lauf zwischen Pause und Wiederaufnahme. Er belegt Wertänderung und Relationsentzug
mit und ohne gespeicherte Zeile, das Leserecht,
Prozessstarts und die Gegenprobe innerhalb der Frist. Der verteilte Lauf gehört zu slice-512.

Die Closure dokumentiert Rechnerprofil, Limits, parallele Targets, Wartezeit ab erster Anfrage und Laufzeit.
Vor Parallelbetrieb gilt der Nachweis nach
[ADR-0239](../../docs/plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md)
mit gemeinsamer RAM-Reservierung und CPU-Einzelgrenzen nach
[ADR-0240](../../docs/plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
Ohne Nachweis seriell ausführen.

Der [Budget-Runner](../../docs/plan/adr/belege/0241/embedded.py) startet dasselbe Target bei freigegebenem
Profil und gemeinsam reserviertem RAM mit zwei Testprozessen. Der direkte Aufruf ohne Gruppenfreigabe und
die Abdeckungsmessung verwenden einen Prozess. Der Lauf vor dem Review und die Abschlussläufe von Slice und Welle
starten über den Runner ([Aufruf](../../docs/developer/bauen-und-testen.md#embedded-mit-zwei-testprozessen)).
Eine ungültige Gruppenfreigabe bricht vor dem Aufbau ab.
Die Freigabe bindet Rechner, Systemstart, Grenzen, Befehl des Targets, Startskripte, Compose-Dateien, Abgleich der
Fälle und die Dateien des Quellsatzes `durchstich`, die einen Dienst starten oder die Gruppe einrichten. Die übrigen
Tests gehören nicht dazu. Sie erlischt bei einem Verstoß gegen Trennung, Grenzen, Speicher oder Abbau. Nach einem
anderen Fehler mit zwei Gruppen ist der nächste Aufruf am selben Stand eine serielle Kontrolle, und nur ihr Bestehen
löscht die Freigabe ([Weg](../../docs/developer/bauen-und-testen.md#embedded-mit-zwei-testprozessen)). Einen Container,
der weder den Projektnamen noch die Kennzeichnung des Laufs trägt, sieht der Runner nicht. · seit slice-821
Der Gradle-Aufruf für das Schema übersetzt auch alle Klassen des Testaufrufs und endet vor dem Start der
Testprozesse. Beide Aufrufe laufen unter der Speichergrenze des Gradle-Scopes.
Vor dem Gruppenstart vergleicht das Skript die Buchung mit Prozesskennung, Prozessstart, Systemstart
und den vom Runner übergebenen Gesamtlimits. Der Freigabepfad gehört zum Arbeitsbaum und ist einmal einlösbar.
Die Testplattform bestimmt vor der Aufteilung Klassen und Methoden des gesamten Quellsatzes mit denselben
Tag-Ausschlüssen. Gradle verteilt Klassen auf die Prozesse. Jeder Prozess bindet vor der Testausführung
seine eigene PostgreSQL-Adresse, sein Compose-Projekt und sein Archiv.
Beide Gruppen schreiben temporäre Testdaten in ihr eigenes Verzeichnis. Der beim JVM-Start gelesene
Standardpfad ist im Parallelbetrieb schreibgeschützt. Tests verwenden dafür `@TempDir` oder einen
expliziten Pfad innerhalb der eigenen Gruppe. Zum Nachweis gehören die Messungen der gestarteten
Archivprojekte und der Containerkennungen der Schemageneratoren.

Der Abgleich prüft die Methoden gegen diese Auswahl. Er zählt auch jede zur Laufzeit registrierte Instanz
und vergleicht die bestandenen Fälle je Klasse und Anzeigename einschließlich der Häufigkeit mit den
JUnit-Berichten. Bei zwei Gruppen muss sich die Ausführung mindestens eines Falls je Gruppe zeitlich
überschneiden. Fehlende, geteilte oder doppelte Klassen, abweichende Methoden, unvollständige Fälle und
übersprungene Tests sperren den Erfolg. Der Lauf wechselt nach dem Start bei einem Fehler nicht auf seriell.
Der Runner schreibt den Erfolg erst nach der Prüfung der kopierten Berichte, der Dienstmessungen und des
Abbaus. Solange Prozesse, Testdaten oder Docker-Ressourcen verbleiben, bleibt der Platz belegt.

`DependencyAnalysisPostgresTest` prüft `REG-E2E-017` über die Basiskomposition. Er vergleicht aktive und frühere
Regelstände zweier Mandanten, liest zwei Wege zum selben Attribut und prüft das Ladeaudit nach einer Beschädigung.
Für `SEC-93` bindet er das Recht `schema.read`, für `E2E-020` den Kontextwechsel an dieser Abfrage. Die JDBC-Probe
sieht die vorbereiteten SQL-Anweisungen der Lesekomposition.

`EngineLimitsDurchstichTest` führt SEC-05 an der Basiskomposition aus. Die Fälle prüfen den Schreibstand und die
Outbox nach Abweisung, die Verdopplungskette, die vier exakten Grenzen, zyklische Eingaben und das erneute Öffnen mit
kleinerer Tiefe. Die Laufzeitprobe stellt die monotone Uhr. Sie gehört zum Einzelbericht der Komposition.

Die Objektport- und Quellschutz-Proben lesen die Positionsmengen frischer regulärer Befehle nach Outbox-Bereinigung.
Sie unterscheiden erneute Pseudonymsetzung, Replay und Änderung eines unverdeckten Nachbarattributs.
Nach Entfernen der optionalen Position findet die Formsuche das Objekt an dieser Position nicht mehr.

`make e2e-embedded` fährt die Fälle des Quellsatzes `durchstich` der Referenzanwendung ohne die Tags `keycloak` und
`ganzer-weg` gegen PostgreSQL aus Docker Compose; alle sind E2E nach `SPEC-542` Anm. 10 Nr. 1 c). Der Lauf erzeugt das
Schema aus den gepinnten Modulressourcen und wendet es auf jede Datenbank an. Die Fälle verwenden den
jeweiligen JDBC-Port. Der [Skripteinstieg](../../tools/repo/durchstich.sh) hält Aufbau und Abbau der Umgebung
zusammen. Die Fälle mit den Tags `keycloak` und `ganzer-weg` fährt `make keycloak-e2e-embedded`.

Das Modulschema des Katalogs liefert die Regelpakettabellen für den Bestandsaufbau und den Registry-Aufbau.
Die Registry-Proben installieren das aus den registrierten Snapshots erzeugte Schema. Beim Schema-Neustart liefert
der öffentliche Schemaport identische Snapshot-Versionen für dieselben Typen. Der Fall prüft den vollständigen
kompatiblen Felddiff für ein zusätzliches nullbares Feld. Ein inkompatibler Typstand startet am Altschema und
liefert seinen Snapshot am Schemaport. Der physische Katalog, Altobjekt und Historie halten ihre bisherigen Werte.
`SchemaRestartDurchstichTest` startet dafür Datenhaltung und Regelkatalog der Basiskomposition über
`Ausschnitt`. Den Start der vollen Anwendung am Altschema belegt ein eigener Fall in `GanzerWegTest` unter
`make keycloak-e2e-embedded`. · seit slice-848
Der Text-Upgrade-Fall liest die
historischen Ausgangs- und Zielstände der Registry ein und lässt d-migrate das Upgrade erzeugen. Er prüft
Katalog und Altwerte nach einem Abbruch und nach erfolgreichem Commit.
Er beobachtet Gleichheit, Seitenbildung und die Eindeutigkeit am Port.
Der [Registry-Upgrade-Einstieg](../../docs/referenzanwendung/registry-text-upgrade.md) verwendet denselben Runner.
Die Tests prüfen die Objekt- und Relationsports sowie einen Bestandsausschnitt aus dem Legacy-Aufbau.
Die Objektänderung liest Version 5, schreibt mit erwarteter Version 5 und prüft Version 6 per Rückgabe,
Rücklesen und Historie. Weitere Orakel prüfen Auditfolge und Kette sowie die Digests der gespeicherten
Outbox-Ereignisse. · seit slice-471
Die Herkunftsprobe prüft die gebundene Version und das tatsächliche Ereignis bei Anlage, Änderung und
Neuberechnung, Rollback mit Outbox, Lesefehler und den getrennten Altbestand; Transaktionsbindung, Schutz und Löschung
des Belegs prüft die Integrationseinheit der Persistenz. Die
Legacy-Historien erhalten die Herkunftsspalte über die erzeugte Differenz ihrer neutralen Schema-Projektion.
Der Upgrade-Nachweis prüft beide physischen Katalogprofile am gebundenen Installationseinstieg. Ein abweichender
Zielkatalog rollt die Hinzufügung zurück. Der dedizierte Objektport schreibt mit delegiertem Objektspeicher über
den ausdrücklich gebundenen Herkunftsport. Der Typ `audit_history` lässt seine Objekttabelle unverändert.
Ein Teilplan für eine Historie wird gegen beide vollständigen Kataloge vor DDL abgewiesen.

`FehlendeWerteDurchstichTest` vergleicht eine fehlende Eingabe mit zwei Ersatzwerten in einer Validierung und in
einer Entscheidung. Die Namen nach dem Prozessbefehl zeigen den genommenen Zweig. Nach dem Löschen der Relation
prüft der Fall das berechnete Attribut ohne Ersatz, mit Ersatz und mit einem fehlenden Wert im anderen Zweig
von `if` (`REG-E2E-005`). Die Übergabe einer Validierung für `role` scheitert mit der Regelkennung. Zusammen mit den
beiden Validierungen und dem Relationsbefehl unten belegt das `REG-E2E-006` bis auf das Löschen des Ziels der
Vorgesetztenbeziehung. · seit slice-646

Bei pseudonymisierten Werten vergleicht `ValidierungDurchstichTest` eine Quelle mit ihrem Ziel über einen
Schlüsselwechsel. Anlage, Änderung, Beziehungen und ein Prozessbefehl prüfen den geplanten Stand. Nach der Vernichtung
des gemeinsamen Schlüssels scheitert der Vergleich auch am unveränderten Wert mit sich selbst (`SPEC-238` Nr. 1).

Der Validierungsfall führt zwei Pakete mit Validierungen, eines mit einem berechneten Attribut und ein
Berechtigungsmodell am Objektport. Er prüft je Ereignis die ausgewerteten Stände, nach jeder Abweisung jede Zeile
außerhalb des Audits, das Zurückschreiben am verletzten Objekt, frühere Auditzeilen nach einem neuen Stand und eine
ruhende Beziehung aus der Identitätsverwaltung. Eine neue Beziehung zu einer ausgetretenen Identität zählt bei Anlage,
Änderung und `createRelation` als ruhend (`SPEC-461` Nr. 3, `SPEC-340` Nr. 3 d), `SPEC-123`; Objektteil von
`REG-E2E-013`). · seit slice-302

Der Prozessteil von `REG-E2E-013` prüft die Verzweigung nach `REQUEST_ACTION` bei wahrer und falscher Bedingung,
fehlendem Wert und fehlender Bedingung. Die Auswertung ändert allein die Instanz. Ein folgender Objektbefehl nennt
die Entscheidung der Instanz, die Validierungen und das Modell auch nach Wechsel des Prozesspakets.
· seit slice-303

Je Befehlsart eines Prozesses endet die Instanz ohne Wirkung in `FAILED`, wenn eine Validierung den Stand nach dem
Befehl verbietet, und wirkt, wenn sie allein den Stand davor verbietet; das Audit nennt je Befehl die ausgewerteten
Regeln. Ein nicht ladbarer Stand lässt keinen Befehl wirken. Mit Objekt- und Relationsbefehl führt eine verletzte
Validierung allein bei eigenem Vorteil zum Stand des Ereignisses, und wer sie zu seinen Gunsten öffnete, erhält das
Recht nicht.
Dazu Wiederholung und `FAILED` nach `retryPolicy` und die Rollenbefehle, die keine Validierung auswerten (`SPEC-461`
Nr. 3, `SPEC-401` Nr. 3 b), e) und Nr. 4 d), `SPEC-402` Nr. 7 f)). · seit slice-696

Die Neuberechnung mit einer Textregel beobachtet das abschließende Zeichenintervall, Begrenzung auf die
Textlänge und das ungesetzte berechnete Attribut bei fehlendem Eingabewert (`SPEC-460`, `SPEC-461`).

Textlisten speichern U+0000-haltige Elemente als JSON-Objekt mit Textstücken. Gewöhnliche Elemente bleiben JSON-Strings.
Der Registry-Speicher liest beide Formen als unveränderte Textliste zurück. Der Fachwert und seine Gleichheit sind
über Live-Werte, Zustandshistorie und COLUMN-Auswahl beobachtbar.
`AusdruckAbweisungDurchstichTest` prüft den Ausdruckspfad abgewiesener Pakete und die wirksame Tiefengrenze
(`REG-E2E-003`). `AusdruckWerteDurchstichTest` liest Zahlen, Text und Datum nach der Neuberechnung und beobachtet bei
Grenzüberschreitung Auftrag, Objektversion und Outbox sowie Fehler am Objektbefehl (`REG-E2E-004`).
`RegelpaketeDurchstichTest` hält für gleichzeitige Aktivierungen den Rechtezähler, bis beide Replikate warten.
Er prüft den gemeinsamen Graphen und trennt im Audit die Änderung von den Rückschreibungen (`REG-E2E-007`).
REG-E2E-016 liest sortierte Mehrfachpfade bei umgekehrter Kennungsvergabe, einschließlich leerer Listen und
mehrfach erreichter Ziele; exakte JSON-Strings je Element und die Abweisung nichtkanonischer Werte im Speicher prüft
die Integrationseinheit der Persistenz. Sie vergleicht Objektspalte und Historie vor und nach Neuberechnung.
Die Prozessprobe belegt für ein unbestimmtes Attribut `EVALUATION_BASIS_DORMANT` und das Ende vor dem Folgekommando.

Der BLF-Modellfall startet mit einem neutralen registrierten Typ, übernimmt die Freigeberliste und aktiviert signierte
Mandantenmodelle. Er prüft Policy-Entscheidungen auf Objektwerten, Attributschutz, Abweisungen und Lade-Audit.

Ein Prozess kopiert eine fremd geänderte Position und schreibt ein Literal. Beim folgenden Objektbefehl prüft die
Probe den gewählten Kandidaten, die markierte Identität und den Fehlerabschluss bei fehlendem Positionsbeleg. Ein
weiterer Fall liest die Rückwechselgrenze nach eigener Schreibung, Replay und Änderung außerhalb der Branch-Regel.
Ein nur am gesperrten Stand erreichbarer Schreibschritt prüft die Trennung desselben Literals auf beiden Kandidaten.
Ein Rollenfall verbindet dieselbe Kopie mit einer Rolle ohne Berechtigungen. Die ursprüngliche und die geänderte Wahl
zwischen zwei regulären Delegaten ergeben je eine aktive Zuweisung. Die Leseprobe ordnet ihr über die
Regelentscheidung der Instanz und das Ausführungsaudit den gespeicherten Kandidaten und den Empfänger zu. Sie
vergleicht die vollständigen gespeicherten Urheber mit den vor dem Befehl gelesenen Eingangspositionen,
Objektankern, Zuweisungslage und der wirksamen Instanz- und Versionsherkunft. Die historische Anlageursache
bleibt bei späterer fremder Fortschreibung wirksam; der bisherige Zuweisungsbestand und die Revision bleiben
bei der Abweisung unverändert. Der Fallback- und Entzugsfachfall verwendet eine regulär unabhängig angelegte
Identität und eine tatsächliche rechtmäßige RULE-Zuweisung.

Die Probe für rechtewirksame Objektbefehle läuft mit produktiver Principal- und Rollensicht. Sie beobachtet die erneute
Sperrwahl nach der Aktivierung eines Modellstands oder eines Regelpakets über eine zweite Verbindung und die
Versuchsschranke bei weiteren Standwechseln. Den Befehl mit eingebetteter Relation, die Weitergabe offener Urheber
tatsächlich gelesener Kanten und Endobjekte beim Rückschreiben und die erste Bestimmung aus der Anlage prüft
`make test` in `blf-testing` gegen die Doubles des Testkits. Die Entscheidung über den eigenen Vorteil an Objekt- und
Relationsbefehlen, je Quelle eines abgeleiteten Rechts und über weitere Principals der Person prüft `make test` im
Modul `blf-policy`.
Die Hintergrundverarbeitung läuft unter einem Modell ohne Erlaubnis für Rückschreiben und Zuweisung, mit einem
Regelpaket aus zwei berechneten Attributen und einem Prozess, der aus dem Ereignis des ersten Rückschreibens eine Rolle
zuweist. Statt des `DesiredStateRecorder` meldet die Zuweisung an einen Teilnehmer im Speicher. Setzt der Handelnde
die Abteilung einer anderen Identität, wirken beide Rückschreiben und die Zuweisung samt Relation `role_assignment`
und Audit `EXECUTED`, und die Ereignisse der Rückschreiben tragen ihn als Urheber. Setzt er die eigene, weist
die Zuweisungsschranke den Prozessbefehl aus dem Ereignis des ersten Rückschreibens ab (Instanz `FAILED`, Audit
`REJECTED`). Die spätere fremde Änderung erhält die Urheber gelesener Stände; der weitere Prozessbefehl wird
abgewiesen, Zuweisung und Relation unterbleiben. Ein eigenständiger Fall führt die gewöhnliche Rolle einer anderen
Person durch den tatsächlich wirksamen Prozess herbei. Ihre spätere gewöhnliche Änderung ohne Vorteil wird bis zur
zweiten Neuberechnung verarbeitet. Die unmittelbare Vorteilsprüfung weist den weiteren Befehl ohne Fachänderung und
Auftrag ab. Die freigegebene Änderung der Berechnungsregel erzeugt reguläre Aktivierungsaufträge; deren tatsächliche
Urheber und Freigabeangaben werden gelesen. Der Worker hält die begünstigende Zusammenfassung mit `COMPLETED`,
unbestimmtem Wert, Vermerk, Audit `REJECTED` und vollständig fortgeschriebenem Stand zurück.
Zwei weitere Fälle legen statt der Zuweisung mit `CREATE_RELATION` eine Beziehung von einem Prüfobjekt zur Identität
an, deren Abteilung der Handelnde gesetzt hat. Für eine andere Identität entsteht sie im zweiten Schritt mit Audit
`EXECUTED`. Für die eigene wird der Prozessschritt mit `OWN_ADVANTAGE_REJECTED` abgewiesen: Instanz `FAILED`, Audit
`REJECTED`, keine Beziehung.
Zwei Fälle setzen mit `UPDATE_OBJECT` `name` eines Prüfobjekts, das auf die Identität zeigt und unter dem Modell mit
der Rolle `team` Leserecht gibt. Jede Instanz legt vor dem Branch mit `CREATE_OBJECT` ein Prüfobjekt an.
Für eine andere Identität wirkt das Update
mit Audit `EXECUTED`. Für die eigene wird es mit `OWN_ADVANTAGE_REJECTED` abgewiesen. Die Instanz ist `FAILED`,
der Audit `REJECTED` und `name` am Ziel unverändert.
Die Neuberechnung nach einem Restore läuft mit einem Prüftyp, dessen berechnete Attribute eine Beziehung zu einem
haltenden Objekt lesen. Dessen Löschung steht allein in der Ablage und wird beim Start ohne Urheber angewendet. Gibt der
neue Wert einer Identität ein Recht, über einen Weg, ohne Weg, über das Ziel einer Beziehung oder über eine vorgemerkte
Beziehung, wird er unbestimmt mit Vermerk und Audit `REJECTED`, und das Lesen bleibt verweigert; ohne Gewinn wird er
geschrieben. Ergibt eine spätere Berechnung den Wert davor, endet der Vermerk. Entfernt die begünstigte Person die
Beziehung selbst, weist der Befehl mit `OWN_ADVANTAGE_REJECTED` ab.
Die Fallback-Probe mit `UPDATE_OBJECT` läuft in einer eigenen Datenbank mit Tresor und tokenisiertem Attribut: Weist
die Prüfung auf eigene Vorteile den gesperrten Stand ab, wirkt der Stand des Ereignisses, und der Commit gleicht bei
Rechtezähler, Tresorreferenzen und Audit dem Lauf ohne Fremdänderung.

Wird ein berechnetes Attribut nach dem Ereignis unbestimmt, endet die Rolle aus dem Stand des Ereignisses, mit fälligem
Befehl und mit fälligem `EVALUATE_RULE`; eine Zuweisung bleibt ein gescheiterter Versuch. Die Fälle schreiben den
unbestimmten Wert direkt im Speicher, ohne die Berechnung, die ihn abweist. Diese Kette fährt ein Fall
der Hintergrundverarbeitung: Die betroffene Person aktiviert eine Berechnung zu eigenen Gunsten, die Berechnung weist
den Wert ab, danach endet die Rolle mit `ADDED_IDENTITY` und Folgeinstanz. · seit slice-651

Die Laufzeitrolle des Tresors bindet einen Eintrag über die freigegebene Funktion und liest die Tabellen des Tresors
nicht selbst.

Die neutrale Neuberechnung belegt aus dem registrierten Schema die Rechtezählermodi beider Modellstände,
Modellwechsel während der Vorbereitung, Kausalbelege aus Objektport und Outbox, den wertfreien Update-Audit
sowie die abgewiesene Schreibtransaktion mit unverändertem Befehlsledger und die gezielte Entfernung erledigter
Job-Bezüge. Ein erlaubter No-op und sein Replay erzeugen zusammen einen Ledger-Eintrag. Der Writer-Fall prüft die
Thread- und Transaktionsbindung des Handles für ein unverändertes Update.

Das Ladeaudit von Prozess und Aktivierungsarbeit prüft gebundenen Paketstand, Korrelationskennung,
Rollback bei Ausfall der Audit-Datenhaltung und die ausbleibende Fachwirkung beim nächsten Versuch.
Nach Ende der letzten Prozess-Lease prüft der Fall die gemeinsame Festschreibung von Abweisung und Endzustand.

Die Principal-Probe beobachtet die vorgelagerte Auflösung am Objektlesepfad, das Abweisungs-Audit,
den Ruheeintrag im Commit, die Ruhenssicht vor und nach ihm und die Sperre am Zuordnungszähler.
Ein weiterer Fall belegt die Typregistratur an der
Relationsliste. Ruhenssicht nach dem Umhängen und die verlangte Mandantenzeitzone prüft `PrincipalReadsTest` von
`open-iam-identity` in `make test`. Die exakte Gleichheitsregel für lange
Principal-Paare im Speicher prüft die Integrationseinheit der Persistenz.
Das registrierte Identity-Profil startet mit gebundener Schlüsselverwahrung und TLS-geprüftem Archiv.
Die Probe prüft fehlende Startbindungen, Ausfall der gebundenen Ablage, das Anwenden eines vorhandenen
Vermerks und einer archivierten Löschung vor der Freigabe, die fachliche Personenanlage mit initialem
Lifecycle und Replay sowie die erfasste Abweisung einer
direkten Organisationsanlage und die Wartekante am Zähler. Der gebundene Anwendungsfall prüft die
Berechtigung, erfasst die Anlage einer Wurzel und weist beim Replay eine einmalige Revision nach.
Die erlaubte gewöhnliche Relation
schreibt den erhöhten Zähler und ihren Ruheeintrag im selben Commit. Das erzeugte
d-migrate-Upgrade fügt die Revisionsdatensätze hinzu und erhält bestehende Identitätsdaten.
Der Quellschutzfall prüft Wertgleichheit und wertfreies Audit. Der fachliche Urheber steht in
Versionsherkunft und Outbox. Ein geführter gleicher Klartext bleibt zulässig: Die
deterministische Form entsteht unter dem aktiven Schlüssel neu, das Token bleibt mit neuer Siegelung und einem weiteren
Verweis, und das Replay liefert das erste Ergebnis. Eine gewöhnliche Änderung führt das vorhandene
Token mit einem zusätzlichen Versionsverweis fort. Ein beim Provider fehlender erfasster
MAC-Schlüssel beendet den Vergleich wertfrei, auch wenn die gespeicherte Form weiterhin berechenbar ist.

Die Fälle zu geschützten Werten (`ProtectedValuesDurchstichTest`) schreiben stabile und rückführbare Attribute über den
Objektport: Gleichheit, Eindeutigkeit und Tresorverweise auch nach einem Schlüsselwechsel, Abbruch nach jedem Schreiben
und vor dem Commit, Wettbewerb zweier Mutationen um Siegelzeile und Eintrag, eine Instanz ohne den neuen Schlüssel und
Ausfälle der Schlüsselverwaltung ohne Klartext in Speicher, Log und Meldung. Je Tresorfunktion und an
der Siegelzeile wird ein Deadlock wiederholt, und ein anderer Datenbankfehler endet mit `PERSISTENCE_UNAVAILABLE`. Das
Protokoll des JDBC-Treibers ist aus. Mit freigegebenem Modell weist die Prüfung auf eigene Vorteile den eigenen Klartext
an einer anderen Identität ab.
· seit slice-317

Die Regelproben vergleichen geschützte Werte über einen Relationspfad beim Schlüsselwechsel. Sie prüfen außerdem
unzulässige Typen sowie die Abgrenzung von Klartext und Form an einer eigenen und an der ausgelieferten Policy.
· seit slice-615

Die Gleichheitsauswahl in der Basiskomposition prüft Seiten über mehrere lesbare Schlüssel nach dem
Schlüsselwechsel, Berechtigung und Abweisung, den Inhalt und Ausfall des Audits und die Tresorbelegung. In der
neutralen Komposition prüft eine signierte Policy an PostgreSQL auch eine Attributabweisung am lesbaren Nichttreffer.
Die Abfrage ruft den lokalen Driving Port mit einem typisierten Objektwert auf.

Die Schlüsselbestandsprobe prüft die Wartekante konkurrierender Siegelbindungen und den Abgleich hinter einem
wartenden Schreiber. Das neutrale d-migrate-Upgrade fügt die beiden Zustandstabellen hinzu
und erhält vorhandene Betreiberbindungen.

`ReidentificationDurchstichTest` führt `PSEUDO-E2E-006` am Port der Basiskomposition gegen PostgreSQL aus.
Er prüft die Freigabe für ein Attribut neben einer zweiten Freigabe, die Abweisungen und je Phase ein Ereignis.
Der Ablauf wird über eine neue Verbindung gelesen. Der Scanner prüft den Tabellenexport, den Tresor, die
Fehlerantworten sowie Logs und Telemetrie, auch bei einem Abbruch vor dem Commit. In Audit, Fehlerantworten,
Logs und Telemetrie sucht er auch das Token ohne sein Präfix. · seit slice-168

`PseudonymPurgeDurchstichTest` fährt die Bereinigung der Suchformen an der Komposition nach einer Wiederherstellung,
bei Ausfall des Schlüsselanbieters und bei fehlender Formtabelle bis zur Übernahme und Wiederaufnahme.
Laufende Bindungen sperren die Übernahme. Nach Stilllegung beider Instanzen und erfolgreicher Übernahme
schließt die neue Instanz denselben quarantänisierten Lauf nach Freigabe ab. Nach Ablauf der
Lease zählt der Fall je Lauf ein Start- und ein Abschlussereignis. Die Suche nach einem bekannten Wert findet vor
der Vernichtung beide Objekte. Danach nutzt sie noch vor der Bereinigung nur den verbliebenen Schlüssel und findet
allein das Objekt mit dessen Form. · seit slice-739

`PseudonymSchluesselabgleichDurchstichTest` fährt den Abgleich des Schlüsselbestands der Basiskomposition: zwei
gleichzeitige Abgleiche, Abbruch nach jedem Schreiben und vor dem Commit, den Beginn des Löschlaufs während eines
offenen Abgleichs, Widerruf und Kompromittierung eines Schlüssels samt Sichten, unter denen keine Mutation eine Form
bildet, eine Instanz mit älterer Sicht im aktiven, gesperrten und vorgemerkten Mandanten und den Worker mit
gesteuerter Uhr. Die Fälle prüfen die angelegten Läufe in `PENDING`. · seit slice-280

Die Access-Probe liest Rollenberechtigungen im halboffenen Gültigkeitsintervall.
Sie liest vorgemerkte Zugriffe vor und genau am Ende ihrer Gültigkeit bei unveränderter Uhr der Anwendung.
Sie prüft Mandantengrenze, Rolle und Identität
in beiden Richtungen, Ruhen nach einem Zuordnungswechsel und die Fehlerweitergabe bei nicht lesbarer Quelle.
Der Upgrade-Fall lässt d-migrate die Differenz der Access-Modulschemas erzeugen und liest eine Zuweisung aus
dem Altbestand weiterhin als unbefristet. Der ISO-01-Katalog der Verantwortung
läuft am PostgreSQL-Bestand, die Fixture zählt JDBC-Statement-Aufrufe; die Kataloge für Rollen und Vormerkungen
fährt `make test` im Test-Task von `open-iam-access`.

Die Lösch- und Relationsfälle beobachten PostgreSQL-Wartebeziehungen zweier Objektbefehle. Sie prüfen den
Digest-Entzug für abgelaufene und während der Löschplanung geschriebene Wertbefehle sowie die erste
Objektzeilensperre gegenläufiger Relationen. Der Legacy-Aufbau prüft Berechtigung und Pflichtteilnehmer bei
fehlender Relationstabelle. Ein Modellreplikat lässt Objektports erst nach geprüfter Anbindung zu.

Der Löschbereinigungsfall hält ein Token über mehrere Versionen und zwei Objekte und beobachtet den Zähler
nach beiden Löschungen. Das gelöschte Objekt führte zwei pseudonymisierte Werte nacheinander: Die Formen beider
entfallen, die des verbleibenden Objekts bleiben bis zu dessen Löschung.
Ein erzwungener Audit-Fehler prüft den Rollback von Historie, Gleichheitsformen, Tresor,
offenen Urhebern, Standträgern, Berechnungsvermerken, Digests, Outbox und Löschprotokoll. Der reguläre Commit
entfernt die Standträger des gelöschten Objekts und erhält den Bestand des verbleibenden Objekts.
Die Bereinigung umfasst skalare und portable Neuberechnungsvermerke. Die Prüfung zur Erstbestimmung und der
Objekt-Löschpfad lesen über die portable Fähigkeit, wenn der Speicher sie anbietet.

Ein wartender wertfreier Auftrag schließt anschließend ohne Rückschreibung ab. Beim Rückschreiben auf ein
bestehendes Objekt zählt der Worker
das beibehaltene Token in derselben Transaktion als weiteren Versionsverweis. Eine nicht verfügbare
Referenzerhöhung liefert `PSEUDONYMIZATION_UNAVAILABLE`, rollt die angelegte Objektversion zurück und
erhält die vorherige Referenzzahl.
Eine PostgreSQL-Sperrprobe hält die spätere von zwei Urheberzeilen.
Sie beobachtet, dass die Löschung an dieser Zeile wartet und der Workerabschluss am anderen Objekt an der früheren
Zeile auf die Löschung wartet. Anschließend schließen beide ihre Transaktionen ab.

Der Calculation-Fall verwendet die PostgreSQL-Komposition ohne Messaging und mit verifiziertem
Broker-Eingang. Er vergleicht Aufträge, offene Urheber, Ergebnisse und den wertfreien Rückschreib-Audit.
Die gemeinsame Löschung mehrerer Schritte prüft die unterschiedlichen Auftragsmengen aus lokalem Vorherbild
und Broker-Lesestand sowie das gleiche Endergebnis. Weitere Fälle prüfen Mehrfachzustellung und eine vor der
Zustellung gelöschte Quelle. Die Zustellung einer Blatt-Anlage erreicht die inzwischen verbundene Wurzel
mit einer eigenen Ursache; der Relationsauftrag bleibt getrennt.

Der Auftragsspeicherfall verwendet UUID- und Paketursachen in derselben Tabelle. Er prüft ihre Trennung und die
Einmaligkeit beim konkurrierenden Schreiben. Den d-migrate-Plan dieser Tabelle prüft die Integrationseinheit der
Persistenz.

Der Rückschreibvorrang prüft zwei Replikate mit PostgreSQL. Die Probe belegt die Bestätigung desselben Werts bei
wartender alter Vorbereitung, den alten Auftrag bei ausstehendem Nachfolger und die Grenze durch eine entfallene
Regel. Sie prüft außerdem Marker-Tilgung bei Objektlöschung, Rollback beim Lease-CAS und die Verarbeitung alter
Aufträge mit erhaltener oder fehlender Quittung nach dem neutralen Schema-Upgrade. Die Abweisungen des
Upgrade-Einstiegs prüft die Integrationseinheit der Persistenz. Der direkte Portfall
fängt den Konflikt unter der Objektsperre ab und liest die Marker vor und nach Commit.

Der Audit-Verifier prüft Ketten und Schlüssel je Geltungsraum mit einem schreibfreien Datenbank-Lesebild.
Die Fälle prüfen Altwerte, signierte Anker nach Kürzung, das ungeschützte Fenster bei verändertem Kopf und einen
Archivwechsel. Die Betreiber-JVM belegt ihre Statuscodes bei reiner Fristüberschreitung, beschädigter Datenstruktur
und SQL-Ausfall. Der Ausstellerleser findet Treffer online und im Archiv und wiederholt nach Konflikt. Schreib- und
Lesepfad der Ketten, ihre Ergänzungen und das Rücklesen fester Prüfpunktsignaturen prüft die Integrationseinheit der
Persistenz.

Die Paketaktivierungsprobe beobachtet offene Aufträge je betroffenem Typ, die Materialisierung mehrerer Regelstände,
das Fortsetzen im neuen JVM-Prozess nach erzwungenem Prozessabbruch und den Rollback von Paketaktivierung oder Gruppe.
Sie prüft außerdem Initialisierungsgrenze, Sperrordnung und eine veränderte historische Quittung.

Der Prozessfall aktiviert ein signiertes Paket und löst die Instanz aus einer Rollenzuweisung aus. Er liest Paketstand,
Identität und Outbox-Kennung aus PostgreSQL und wiederholt den Start mit derselben Zeile. Nach Aktivierung eines
Folgestands ohne diese Definition bleibt die nächste Zuweisung ohne weitere Instanz dafür. Der gezielte Schrittaufruf
lässt eine andere fällige Instanz unverändert. Im Adapterbetrieb liest ein Wake-Aufruf die festgeschriebene Vormerkung
aus PostgreSQL. Konkurrierende Worker übernehmen dieselbe Generation einmal. Ein ausgefallener Aufruf bleibt bis zur
Lease-Wiederaufnahme vorgemerkt. Der Fristfall liest vor und nach Fristende vorgemerkte Ereignisse über eine neue
Prozesskomposition. Die mandantenübergreifende Bereinigung nach einem Speicherfehler, eine nach der Auswahl neu
eingetragene Wartezeit des Weckauftrags und den Schrittlauf je Mandant prüft `make test` in `blf-testing` gegen die
Doubles des Testkits. Die Prozessrechteprobe läuft mit aktivem
Modell und zugeordnetem Principal. Die Verarbeitung weist die Rolle einer Identität zu, die nicht dem Auslöser
gehört, der Identität des Auslösers nicht, und beendet eine fremde Zuweisung, aber keine, deren Ende ein Verbot gegen
die auslösende Person aufhebt. Sie weist auch keine Rolle zu, wenn der Principal des Auslösers zwischen Auslösen und
Schritt der Identität zugeordnet wird; der Fall ändert die Zuordnung direkt im Speicher, ohne Anforderung und
Zustimmung. Die Abweisungen enden ohne Wiederholung in `FAILED`. Eine Erlaubnis mit einem Berechtigungsnamen der Rolle
hindert das Beenden nicht.
Die Fälle zu Zuweisen und Beenden prüfen Zuweisung, Relation, Ereignis, Audit und `assignmentRevision`, der Fall zur
Erlaubnis das Ergebnis der Prüfung. Dazu kommen ein erneuter Lauf desselben Schritts mit
derselben `commandId` ohne zweite Wirkung und der Rollback beim Scheitern des Sollzustands. Dass im Kontext
`PROCESSING` allein das Beenden nicht beendeter Zuweisungen den Rechtevergleich passiert, prüft `make test` in
`blf-policy` am Wächter. Die Prozesslesesicht prüft Mandant und Objektleserecht,
bindet den Cursor an die Filter und liest auch bei einer Abweisung ohne fachliches Audit. Der Wartefall verbraucht eine
Vormerkung aus der Zeit vor der Instanzanlage, setzt die Timerfrist und bereinigt nach Ablauf die erwarteten Ereignisse.
Eine Wake-Quittung trifft auf eine neuere Cancellation-Vormerkung, die anschließend an den Adapter geht. Die
Prozessvormerkung, der Broker-Eingang und die Bereinigung verwenden dieselbe konfigurierte Aufbewahrungsfrist.

E2E-046 prüft in der lokalen und der brokergebundenen Referenzkomposition die installierte Korrelationsform
an neuen Objektbefehlen und die buchstabengenaue Speicherung in Outbox, Audit und Prozessinstanz.
Nach einem Neustart ohne Tokenform wecken beide Referenzprofile die wartende Instanz mit derselben Referenz.
Das lokale Profil verbraucht den vor dem Neustart gespeicherten Treffer. Das Brokerprofil nimmt das zuvor
erzeugte Änderungsereignis mit Token-Kennung am regulären Eingang an. Bei einer UUID wartet die Instanz nach
einer Änderung mit abweichender Schreibung weiter und beendet sich nach der Änderung mit derselben Zeichenfolge.

Die Brokerkomposition registriert Prozess- und Calculation-Abonnement an einem Eingang. Eine echte, gespeicherte
Objektänderung startet über die Prozessrolle eine Instanz und erzeugt über die Calculation-Rolle einen Auftrag.
Erneute Zustellung wiederholt keine Wirkung. Löst ein Ereignis eine Instanz aus und erfüllt zugleich den Warteschritt
einer anderen, ändert der Commit keine; der Empfang der Prozessrolle legt an und setzt fort. Dass der gebundene Adapter
für beide Abonnements genügt, prüft `make test` in `referenzanwendung` am Start der Komposition.

Die Probe des Broker-Eingangs verwendet den Kernport, den Outbox-Writer und PostgreSQL. Sie prüft
Digestfelder, Frist, Rollenfilter und den Ausgang einer Verarbeitung vor und nach dem Commit. Die Reihenfolge der
Abweisungen nach Transportfeldern, Urhebern und Mandant, alte Prüfwerte, die gesperrte Aufnahme vor erfolgreicher
Brokerprüfung mit der Typmenge je Abonnement und eine einzelne erfolgreiche Adapterprüfung unter Konkurrenz prüft
`make test` in `blf-testing` gegen die Doubles des Testkits. Der Lauf hält
nach dem Wechsel nach `SHUTTING_DOWN` vor dem Stoppsignal an und prüft dort den Aufnahmestopp.
Ein am Commit gehaltener Zustellversuch liefert vor `CLOSED` nach dem Commit `ACKNOWLEDGE`. Ein
zweiter Fall schließt den Lebenszyklus vor dem Commit, erwartet `RETRY` und stellt die Nachricht an
eine neue Komposition zu. Der persistente Beleg des Testhandlers belegt die einmalige Wirkung.
Synthetische Teilnehmer belegen die getrennte Zustellung an Prozess- und Neuberechnungsanschlüsse.
Ein erklärter Verbraucher meldet einmal `RETRY`. Die Wiederholung ruft beide Verbraucher erneut auf,
und ein Verbraucher benutzt nach der Trace-Prüfung seine eigene Transaktion.

Ein signierter Policy-Stand prüft die numerische Gleichheit mit Dezimalwerten aus PostgreSQL.

Die Referenzanwendung prüft den leeren Modellkatalog, die Freigabe des ausgelieferten Beispiels,
die Ablehnung bei fehlender Unterschrift und gesperrter Identität sowie den Wechsel des Zielattributs.
Ein Relationswechsel führt über Berechnung und Zuweisung bis zum Leserecht und beim Rückweg zum Entzug.

Die PostgreSQL-Policy-Proben verwenden einen signierten Modellstand, persistierte Rollen und
Relationswege. Sie prüfen Leserichtung, Seiten und einen zweiten Commit zwischen Modell- und
Graphlesung sowie den regulären Objektport. Signierte Zeitregeln belegen die Entscheidung. Die Dezimalgrenze der
Prüffälle (Snapshot-Grenzen) und fehlende Relationsziele prüft `make test` in `blf-testing` mit `ModellKatalogTest`.
Eine wartende Liste sieht den Rechteentzug nach der üblichen exklusiven Sperre auch beim ersten
Zählereintrag. Die blockierte Graphabfrage und die kalte Modellabfrage nach einer verzögerten
Metadatenabfrage belegen die Restfrist. Bei einer nicht lesbaren Relation liefert der direkte
Policy-Port den Fehler und kann in derselben Transaktion lesen. Ein Sperrkonflikt erreicht den
Transaktionsträger. Das Produktprofil der IAM-Komposition hat seine eigene
Freigabe.

Der Austritt über alle Module ruft `eraseTenant` mit einem Mandanten auf jedem Satzspeicher der Basiskomposition, bis
keiner mehr Datensätze entfernt. Danach hat keine Mandantentabelle, die die Modulressourcen des Referenzschemas
hinzufügen, eine Zeile dieses Mandanten, und die Zeile eines zweiten Mandanten steht in jeder noch.

## Grenze — was das Grün nicht abdeckt

Das Ergebnis gilt für den PostgreSQL-Adapter in der Referenzkomposition mit dem Schema dieses Laufs.
Die eingebundene Archivstrecke verwendet eine getrennte PostgreSQL-Instanz.
Die Fälle der Hintergrundverarbeitung ersetzen den Teilnehmer für den Sollzustand: Mit dem `DesiredStateRecorder`
der Referenzkomposition scheitert jede Prozess-Zuweisung der registrierten Rolle mit `ClassCastException`, die Instanz
bleibt `RUNNING`; Träger ist slice-246. Von den Relationsbefehlen eines Prozesses fährt der Lauf allein
`CREATE_RELATION`; `DELETE_RELATION` und `REPLACE_RELATION` prüft `make test` in `blf-engine`. Die Objektbefehle
`CREATE_OBJECT` und `UPDATE_OBJECT` bindet die Referenzkomposition; ihre Werttypen, Kodierungen und Abweisungen prüft
`make test` in `blf-engine`.
Aufrufe gegen einen laufenden Keycloak-Server gehören zu `make keycloak-e2e-embedded`. Bei der regulären
Verifikation eines vorhandenen Legacy-Kontos liest der Lauf die neue Objektversion und ihre benannten Urheber
samt beibehaltener Ankerursache aus dem PostgreSQL-Adapter. Die Betreiberbindung eines
Keycloak-Ziels (Endpunkt `keycloak.invalid`) läuft hier, ohne Keycloak. Einen Bericht nach `SPEC-089` schreibt der Lauf
nicht selbst, sondern `make e2e-report` aus seinem Laufnachweis ([Sensor](e2e-report.md)); Szenario-Fixtures nach
`SPEC-083` hat er nicht.

## Ausgabe und Ausgänge

Gradle schreibt JUnit XML unter `referenzanwendung/build/test-results/durchstichTest/`. Vor dem Start legt
[`e2e-lauf.sh`](../../tools/repo/e2e-lauf.sh) den Laufnachweis `build/e2e/embedded/durchstichTest/lauf.tsv` an (Lauf,
Target, Komposition, `runId` des ersten Compose-Projekts, Commit, Hash des Arbeitsbaums, ob der Stand außerhalb von
`stempel/` ohne Änderungen ist, Gradle-Distribution) und entfernt die Berichte eines früheren Laufs; nach dem Abbau
kopiert es die JUnit-Berichte nach `junit/` daneben und hängt den Exit an. Bricht das Skript vor Gradle ab, fehlt die
Zeile `exit`. Dasselbe tut
`make keycloak-e2e-embedded` je Lauf unter `build/e2e/embedded/keycloakTest/` und `build/e2e/embedded/ganzerWegTest/`.
Exit 0 gilt für einen abgeschlossenen erfolgreichen Lauf. Bei Fehlern in Schemaaufbau oder Compose
endet das Skript mit dem Status der fehlgeschlagenen Anweisung. Testfehler meldet Gradle mit Fall
und Fehlerursache.

## Sperren

Docker Compose muss den gepinnten PostgreSQL-Dienst starten können. Der Lauf wartet auf dessen
Bereitschaft und benötigt das erfolgreich erzeugte und eingespielte Schema. Jede Gruppe erhält
einen eigenen Compose-Projektnamen. Beim Ende räumt das Skript dessen Container, Netz und Volumen auf.

## Bindung

E2E-Target nach Nr. 1 c) von [ADR-0102](../../docs/plan/adr/0102-teststufen-unit-integration-e2e.md), Pflichtläufe
nach Nr. 4 b) und c) dort, nie gestempelt; außerhalb von `make gates` nach
[ADR-0071](../../docs/plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
Die Spezifikation führt die Verträge zu
[Persistenzports](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler),
[RecordStore](../../spec/specification.md#spec-446--datensätze-und-recordstore),
[Freigeber-Übernahme](../../spec/specification.md#spec-336--übernahme-der-freigeberschlüssel) und
[Betreiberbindungen](../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber).

Der Fall für das Nachholen offener Neuberechnungen prüft fehlende und abgelaufene Outbox-Zeilen,
eine vorhandene unversandte Zeile, Gruppenrest, ruhende Mandanten und erneute Zustellung. Er liest Aufträge, Urheber
und berechnete Werte aus der produktiven Calculation-Komposition und hält deren Frist und Gruppengröße. Zwei
Sperrproben beobachten die Quellreihenfolge nach Typ und Kennung und die einmalige Auswahl einer Änderung ohne
Quellenzeile.

Der PostgreSQL-Durchstich startet die Komposition mit registriertem Identity- und Rollenprofil und leerer Ablage.
Er liest ihr Modulverzeichnis in einer zweiten Bindung und verwendet die gebundenen Provider für Vermerkabschluss
und die Prüfung nicht genehmigter Zuweisungen (SPEC-428 Nr. 8, SPEC-341 Nr. 1 i)).
Das Identity-Bestandsprofil verwendet die explizite Betreiberverwahrung zur Principal-Auflösung und schreibt einen
Vermerkabschluss über das gebundene Ledger.
Die Legacy-Fälle beider Durchstich-Targets provisionieren die Suchschlüssel ihrer Testmandanten beim Anlegen.
Die Replikate eines Testlaufs teilen die Verwahrung und eine separate PostgreSQL-Ablage mit laufbezogenen
Zugangsdaten und TLS-Vertrauen. Das gilt auch für die beiden Keycloak-Aufrufe.

Der Keycloak-Durchstich bindet für seine Testidentität die Zielregel `ALL` ohne Rollenzuweisung. Der echte
Sollzustandsschreiber schreibt einen PENDING-Auftrag zur Identität ohne registrierten `account`.
Der Start ohne Provisionierung und mit offenem Archiv meldet das fehlende Modul. Die Probe vergleicht den
vollständigen Auftrag, das Identitätsobjekt und den Archiveintrag vor und nach der Abweisung.

Der Archivstart mit verkleinerter Registrierung liest das vorhandene Objekt in einer eigenen PostgreSQL-Datenbank
und prüft seine tatsächlichen Relationsarten. An beiden Enden derselben Kante nennt die Abweisung die fehlende Art.
Der Lauf bindet einen Suchschlüsselprovider mit Material für den Testmandanten. Bei fehlendem Typ nennt die
Abweisung dessen Kennung. Ein wirklich fehlendes Objekt lässt den Start zu. Der Identity-Fall legt ein Objekt an,
bevor er dessen Löschung im Testarchiv einträgt und nach zwei Neustarts das entfernte Objekt samt Versionen und
Lebenszyklus prüft.

Die Startprobe mit zusätzlichem Artefakt trennt einen fehlenden Typprovider vom fehlenden Mutationsteilnehmer
bei unveränderter Artefaktdeklaration. Die verkleinerte Registrierung prüft die Archive der gebundenen
Identity-Ressource.
Das Startarchiv der neutralen Basistests gehört zum jeweiligen JUnit-Lauf. Der Aktivierungstest öffnet dieselbe
Ablage in der zweiten JVM mit ihrer eigenen TLS-Verbindung und den geschützten Clientdateien des Laufs.

Der reguläre Rollenfall im Standwahldurchstich mit der berechtigungsfreien Prüfrolle beobachtet zusätzlich
zur gebundenen Kandidaten-/Entscheidungs- und Audit-Zuordnung die tatsächlich gespeicherten Rollenursachen
gegen die unabhängig aus den vorhandenen gebundenen Quellen ermittelte Ursachensammlung.

Die Mehrfachpfad-Fälle prüfen die Zugehörigkeit eines Zahlenwerts zur typisierten Sammlung bei leerer, mehrfach
gefüllter und wieder geladener Liste. Die Neuberechnung schreibt ein UTC-Datumsresultat über den regulären Worker
in ein typisiertes Testobjekt; eine reguläre Policy-Zeitbedingung verwendet dieselbe Monatsarithmetik.

Der Fall zum Lesestand der Kandidaten wertet beide in einer Transaktion aus, während eine zweite Verbindung
dazwischen Zielobjekt, Kante oder Urhebermenge festschreibt. Beide lesen denselben Stand, der nächste Schritt den
neuen.

## Prozessaktivierung mit PostgreSQL

Die reguläre Paketfreigabe und der Objektbefehl erzeugen den gebundenen Prozessstand. Der Durchstich
prüft die tatsächlich erworbenen Paketsperren sowie zeitlich überlappende Aktivierungs- und Schrittcommits,
die Rücknahme bei Auditfehler mit veränderter Definitionsmenge und den gespeicherten Actor, Aktivierungszeitpunkt
und Urheber der jeweils ersten Abbruchfestlegung sowie den späteren tatsächlich gespeicherten Abbruchzeitpunkt.
Der Nachbarprozess läuft weiter.
Die vollständige fachliche Zustandsprojektion vor der Aktivierung stimmt im neu gebundenen Restore überein.
Der wiederhergestellte Datenstand lässt dieselbe Instanz bis zum erneuten Aktivieren fortfahren. Weitere Fälle prüfen
Neuaktivierung nach der Altbestandseinrichtung, Suspension, Adapteraufruf und Wiederanlauf mit CANCEL
sowie den Abbruch beim nächsten passenden Objektereignis oder fälligen Timer auch nach einem Folgestand ohne
Abbruchangabe. Der Brokereingang verwendet den Zeitpunkt der Outbox-Zeile bei verspäteter Zustellung. Direkte
Objektbefehle und Brokereingang prüfen die Ereigniszeitgrenze mit und ohne Prozessadapter. Die neutrale
Modellkomposition nimmt Prozessentwürfe entgegen und weist deren Aktivierung auditiert ab.

## Verarbeitung der Ereignisse nach dem Commit

`EreignisverarbeitungDurchstichTest` schreibt Ereignisse über Objektbefehle und setzt wartende Instanzen mit
`EVENT_PROCESSING` fort: in derselben Datenbanktransaktion wie `handledAt`, nach einem Abbruch vor dem Commit, mit zwei
Workern an derselben Zeile, nach einem Neustart durch den Worker und für den Altbestand in Gruppen. Ein Befehl mit und
einer ohne Standwahl melden das Ereignis, auf das ihre eigene Instanz danach wartet. Für die Sperrfolge überschneiden
sich ein Befehl, der eine Instanz auslöst, bzw. ein Wegwechsel mit Folgeinstanz und die Verarbeitung derselben
Korrelation in beiden Reihenfolgen. Eine Barriere an der Verbindung hält die erste Seite nach ihrer ersten Sperre, bis
PostgreSQL die zweite als wartend meldet oder diese ihre erste Sperre hat; gezählt wird der SQL-Zustand `40P01`.
Entsteht eine wartende Instanz, während ein Ereignis ihrer Korrelation verarbeitet wird, ist es danach vorgemerkt; hier
hält die erste Seite vor ihrem Commit. Den Worker der neutralen Komposition prüft `ModelRecalculationPostgresTest`. Mit
gebundenem Messaging-Adapter bleibt die Arbeit ohne Wirkung (`ProzessBrokerDurchstichTest`). · seit slice-735

## Sperrfolge der Provisionierungsaufträge

`AuftragssperrfolgeDurchstichTest` fährt den Worker, Objektbefehle und Gegenseiten als getrennte Kompositionen gegen
dieselbe Datenbank mit einem Ziel im Speicher. Eine Barriere an der Verbindung hält die erste Seite nach ihrer ersten
Zeilensperre, bis PostgreSQL die zweite als wartend meldet; gezählt werden die SQL-Zustände `40P01` und `40001`. Geprüft
sind Übernahme und `VERIFIED` gegen das Überholen in beiden Folgen, `VERIFIED` gegen eine Transaktion am Rechtezähler
und, bei unverändertem Konto, gegen eine Folge aus Konto und Paar. Während eines angehaltenen Zielaufrufs schreiben
Zuweisung, Aktivierung und Überholen fest, und keine dabei offene Transaktion des Workers bleibt es; eine Gegenprobe
hält eine offen. Ein nach der Auswahl gesperrter Mandant behält seinen Auftrag unverändert; der Mandant dahinter läuft.
· seit slice-785

Bei Sperre oder Löschvormerkung prüft `AuftragssperrfolgeDurchstichTest` das `STOP` vor dem ersten Schreiben und
zwischen zwei Entzügen. Der Entzug wartet. Die gelieferte Kennung steht während der Sperre am Nachweis der
Anlage und nach dem Aufheben am Paar. Der Worker führt beide Aufträge am Speicherziel zu Ende. Active Directory prüft
hier das ausstehende Aktivieren am Paar und nach der Verifikation an beiden Konten. Bei einem Ziel ohne
Aktivierungsmerkmal bleibt die Kontospalte leer. · seit slice-788

## Start mit Restore-Angabe

`RestoreAngabePostgresTest` stellt die Datenhaltung als Kopie der Datenbank wieder her, während die Ablage ihren Stand
behält. Der Start endet bei angehaltener Ablage mit `ARCHIVE_UNAVAILABLE`; danach erfasst er den Restore je Kette
einmal, wendet Löschung und Vermerk an und weist die Lücke aus. Zwei gleichzeitig startende Instanzen ergeben je Kette
ein Ereignis und einen Prüfpunkt. An der Erfassung allein prüft die Klasse das Nachholen eines ausstehenden
Prüfpunkts, auch von zwei Instanzen zugleich und mit einem Zeitpunkt in Nanosekunden, sowie die Installation ohne
Kennung mit und ohne Kettenkopf. Die Schlüssel entstehen im Lauf. · seit slice-578

## Urheber gelesener Stände

`ProzessHindernisDurchstichTest` prüft die Rolle für U nach einem ersten Schritt. U ermöglicht die Division durch einen
Wertwechsel oder gibt den Platz für eine Beziehung frei, jeweils vor dem ersten Versuch und nach einem gezählten
Fehlversuch. Die Zuweisung gelingt mit den Urhebern des Auslösers und der gelesenen Werte. Verwendet ein Zweig das
Divisionsergebnis oder liest der Rollenbefehl die Beziehung, scheitert die Zuweisung am eigenen Vorteil. Dasselbe gilt,
wenn U ein Ereignis mit passender Korrelation zum Warteschritt beiträgt. Bei einem Ereignis von X gelingt sie.
Auch bei der Auswahl der Identität über `result` scheitert die eigene Zuweisung. Der Lauf prüft die Gegenprobe
mit X sowie bei zutreffender und nicht zutreffender Regel Empfänger, Audit und Urheber.
Beide Varianten stehen in der Fallliste unter `SEC-53` (n) und
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g).

`ProzessUrheberDurchstichTest` fährt Prozesse, deren begünstigte Person einen gelesenen oder geprüften Stand selbst
geschrieben hat, während eine andere sie auslöst: Beziehung und Zielobjekt eines Pfads, fremd überschriebene und
gleiche Werte, auch pseudonymisiert und nach einem Schlüsselwechsel, den Auslöser `RelationChanged.v2`, die Kopie eines
Pfadwerts durch einen ersten Prozess, ein unverändertes berechnetes Attribut, die beendete eigene Zuweisung, den
Bestand vor der Einrichtung, verlangte Beziehungen ohne Wirkung, die selbst entfernte Beziehung und das selbst
angelegte Ziel sowie eine Position, die die Anlage nicht nennt. Gegenproben mit einer unbeteiligten Person wirken.
Schreibt eine Instanz einen Pfadwert und ändern sich danach Wert, Kante oder Zielobjekt, weist ihr späterer Schritt die
Rolle zu bzw. beendet die Zuweisung wie ohne die Änderung; die Urheber des damals gelesenen Werts zählen weiter.
Wer vor der Schreibung eine daneben gelesene Position geändert hat, zählt beim Rollenbefehl ebenfalls mit. Die Urheber
eines Pfadwerts zählen auch dann, wenn die Instanz den vorhandenen Wert schreibt, davor eine fremde Version entstand und
ihr Rollenbefehl den Wert zur Version des Ereignisses verwendet. Die Reihenfolge folgt aus einzeln gerufenen Schritten,
nicht aus Wartezeit.

Ein berechnetes Attribut trägt die Urheber jeder Eingabe, auch wenn ihre Änderung keinen neuen Wert ergab: die Eingabe
im nicht gewählten Zweig eines `if` ohne und mit späterem Wechsel des Zweigs, dieselbe Eingabe nach dem Zurücksetzen
durch eine andere Person und ein Glied eines `or`, das erst durch eine spätere Änderung allein trägt. In diesen
Lagen liegt die Eingabe an einem Objekt, das erst danach verknüpft wird, sodass der Auftrag ihren Schreiber nicht trägt;
in einer weiteren liegt sie am Objekt selbst. Je Lage entsteht die Rolle, wenn eine unbeteiligte Person schreibt.
Ruheeinträge, Zuweisungsschranke ohne Wirkung, eine nebenläufig festgeschriebene Kante sowie Relationsart und Attribut
einer späteren Schemaversion belegt `make test`.
Schreibt die Instanz einen Wert, den die begünstigte Person gesetzt hat, und liest der Rollenbefehl allein ein daraus
über zwei Stufen berechnetes Attribut vor dessen Neuberechnung, entsteht die Rolle nicht; die Gegenprobe wirkt.

## Regelpaket mit nicht ladendem aktiven Stand

`REG-E2E-021` in `RegelpaketAbloesungDurchstichTest` ändert den gespeicherten Inhalt aktiver Stände in PostgreSQL. Der
spätere Stand desselben Pakets wird aktiv, und die Arbeit berechnet jedes seiner Attribute neu. Das andere Paket wird
mit einem Ereignis zum nicht ladenden Stand abgewiesen; sind beide Inhalte geändert, wird jedes abgewiesen.

## Deklarierte Ereignisse aus einem Prozess

`REG-E2E-020` in `ProzessEreignisDurchstichTest` prüft die Ablehnung von Schleifen über Paketgrenzen, die konkurrierende
Aktivierung und die Trennung nach Mandant. Die Kette von drei Definitionen prüft den gemeinsamen Commit jeder Anlage
mit dem erzeugenden Schritt und die erneute Zustellung über die Ereignisverarbeitung. Beim Überschneiden von
`EVENT_PROCESSING` und `EMIT_EVENT` prüft der Fall die Sperrfolge, die einzige Instanz je Definition und die
Vormerkung beim Sender. Beide Seiten zählen `40P01` vor einer Wiederholung durch den Kern.
Der Durchstich prüft offene und feste Filter am selben Ereignis. Die Brokerrolle beginnt die Definition beim ersten
Empfang und lässt die Kennung bei erneuter Zustellung bestehen.
Der Durchstich liest aktive und eingereichte Stände nach einer Ablehnung und aktiviert die Gegenrichtung für einen
anderen Objekttyp. Ein abweichender Typfilter verhindert den Beginn bei einem typisierten Ereignis.

`ProzessEreignisDurchstichTest` erzeugt Ereignisse deklarierter Typen über Regelschritt und `BRANCH` in zwei Mandanten
und liest Umschlag und schreibende Transaktion je Zeile der Outbox. Ein gestellter Fehler am Schrittausgang nimmt die
Zeile zurück; ein zweiter Knoten übernimmt nach Ablauf der Lease, und ein Neustart setzt am nächsten Schritt fort. Ein
nicht deklarierter Typ scheitert bei Übergabe und Aktivierung. `ProzessPseudonymDurchstichTest` sucht Werte, Formen und
Person im Ereignis, `ProzessBrokerDurchstichTest` stellt eines über den Brokereingang zweimal zu und löscht das Objekt
vor dem Schritt.

Ohne Broker setzt das Ereignis nach dem Commit zwei wartende Instanzen des eigenen Mandanten fort, die des anderen
nicht, und erfüllt den Warteschritt der Instanz, die es erzeugt hat; der gestellte Fehler hinterlässt keine Vormerkung.
`ProzessEreignisVorteilDurchstichTest` prüft die eigene Begünstigung beim Prozessstart, beim Warten und bei
Befehlen und die Zurückstellung bei einem Modellausfall (`POL-E2E-033`). · seit slice-296

`ProzessWorkerStoerungDurchstichTest` startet die Komposition ohne eine Deklaration, die der Stand einer laufenden
Instanz nennt: Der `ProcessWorker` beendet die Instanzen eines zweiten Pakets im selben und in einem zweiten Mandanten;
die erste wartet und endet nach einem Start mit der Deklaration. · seit slice-775

`ProzessMandantensperreDurchstichTest` bricht `EVALUATE_RULE` und `END_ASSIGNMENT` nach der Übernahme ab und sperrt den
Mandanten während der Lease: Beim einzigen Versuch wirkt der Entzug nach dem Aufheben, vor wie nach Ablauf der Lease.
Nach einer Sperre vor der Übernahme endet die Instanz in `FAILED`. · seit slice-784

## Pseudonymisierte Werte aus einem Prozess

Bei der Entscheidung über einen Rollenentzug vergleicht `ProzessPseudonymDurchstichTest` eine ausgerechnete Karte
ohne Tresoreintrag mit einer gespeicherten. Die Wirkung der Ereignisgrundlage belegen Wahl und einmaliges Ende der
Zuweisung. Der Test zählt nach der Folgeinstanz die Einträge und Verweise im Tresor.

`ProzessPseudonymDurchstichTest` fährt Prozesse, die neue stabile und rückführbare Werte setzen, mit freigegebenem
Modell: Der Klartext der Identität der auslösenden Person führt auf die Ereignisgrundlage, auch wenn diese Identität
ihren Wert allein unter dem abgelösten Schlüssel trägt; sonst wird die geprüfte Form gespeichert. Ein verworfener
Versuch hinterlässt weder Eintrag noch Siegelzeile. Konflikte an Siegelzeile und Suchschlüssel stellt ein Eingriff in
die Schlüsselverwaltung her, der in einer zweiten Transaktion zuerst festschreibt, einmal mit der üblichen und einmal
mit nur einer erlaubten Transaktion. Weitere Fälle setzen ein geführtes Attribut nach einem Schlüsselwechsel und lassen
die Tresorfunktionen zum Suchen und Einfügen mit einem SQL-Fehler enden. · seit slice-650

## Gleichheit pseudonymisierter Werte in Regeln

`PseudonymRegelvergleichDurchstichTest` prüft zulässige Ausdrücke und das aktive Paket nach abgewiesenen
Ausdrücken. Der Vergleich über eine Relation läuft über einen Schlüsselwechsel, bei Widerruf, Kompromittierung
und Vernichtung sowie vor und nach `PURGE_KEY_FORMS`. Der Schlüsselanbieter wirft bei `keys` oder wartet bis zum
Fristablauf. Dieselbe Relation lässt sich nach der Störung anlegen.

`PseudonymProzessvergleichDurchstichTest` unterscheidet den Ereigniswert vom geltenden Wert beim Rollenentzug.
Fehlt ein gemeinsamer Schlüssel, prüft der Fall den Fehlercode am Auswertungsport und den Fehlversuch der
Prozessinstanz. Bei Ausfall der Schlüsselliste oder beschädigter Form prüft er Fälligkeit, Versuche und Zähler
bis zur Wiederherstellung sowie den einmaligen Entzug der Rolle oder der Relation. Nach dem Löschen des Objekts
sind dessen Formen aus beiden Ablagen entfernt.

`ProzessPseudonymDurchstichTest` vergleicht zunächst verschiedene Token. Eine zweite Transaktion ändert den
Partner vor dem Einfügen des Tokens. Beide Schreiber ziehen Token aus der vorgegebenen Folge. Die erneute
Validierung weist den Befehl ab. Fällt der Siegelschlüssel aus, wartet der Schritt und
schreibt danach den späteren Wert einmal. `PseudonymVergleichSpeicher` sucht die Klartexte in den Tabellen des
Mandanten, den dekodierten Ereignissen und dem Archiv. In Audit, Entscheidungsspuren, Beobachtungssignalen und
Fehlerantworten sucht er auch die Formen. Die Eingaben am Beobachtungsport werden vor der Puffergrenze
mitgeschnitten. · seit slice-636

## Eigene Schreibungen auf der Ereignisgrundlage

U ändert `anstoss`. Die Kopie nach `marke` greift, oder X hat dort denselben Wert schon gesetzt. In beiden Fällen
belegt der Durchstich den Entzug und die Folgeinstanz. Auf `ziel` schreibt der Prozess ein Literal. Der Träger dieser
Position nennt allein V, den Auslöser des Prozesses.

Ein nach dem Kopieren gelöschtes Pfadziel öffnet die Position. Der Durchstich vergleicht Entzug, Vergabe
und Zurückweisung bei hinzugekommener Identität am Rollenbestand, Instanzstatus und Audit.
U setzt `marke` auf „neu“. Führt der aktuelle Stand zur Vergabe und der mögliche Weg zum Entzug, prüft der Fall
das Ende der Rolle, genau eine Folgeinstanz und `REVOKED_IN_DOUBT` an Wegwechsel und Entzug.

`ProzessEreignisgrundlageDurchstichTest` fährt eine Instanz, deren erster Befehl ein Attribut aus Kopie, Literal, `max`
oder Pfadwert schreibt; das Ereignis führt danach zum Entzug der Rolle. Ändert die betroffene Person vor und nach dieser
Schreibung ihre Angaben und jemand anderes den Pfad, endet die Zuweisung trotzdem, auch wenn der gesperrte Stand
denselben Wert auf einem anderen Weg schreibt. Liest allein die Ereignisgrundlage eine Angabe der Person, erhält sie die
Rolle nicht; hat eine unbeteiligte Person die Angabe geschrieben, entsteht sie.

## Einrichtung der Urheberträger

Die PostgreSQL-Prüfung bindet den alten Schema- und Zielkatalog über das externe Einrichtungswerkzeug. Sie liest
nach dem Commit den unveränderten Gegenstand und seine Historie, den Urheberträger und das Audit im tatsächlichen
Bestand. Die gewöhnliche benannte Objektänderung auf dem eingerichteten Store hält die unbekannte Ersatzmenge
in der fortgeschriebenen Position und die benachbarte Position sowie den Anker. Der gebundene Telemetrieport
beobachtet die Zählung je Mandant mit Bestand, einschließlich der Wiederkehr ohne erneute Zählung oder Urheberänderung.
Der Legacy-Fall hält Identität, Rolle und Konto mit ihren historischen Attributen und Relationsarten fest und
beobachtet die Ersatzmenge einer späteren Position. Die Trägerlesungen der Durchstiche verwenden den aktuellen
Stand in ihrer Transaktion. Die Bestätigungsfelder gehören zum gebundenen Zielkatalog.

## Beispiele der Anleitung zur Komposition

`HintergrundarbeitDurchstichTest` startet die Worker über das Beispiel `Hintergrundarbeit` in einer eigenen Datenbank,
bis der Anzeigename einer neuen Person berechnet ist, und beobachtet nach dem Ende der Komposition, dass keiner ihrer
Fäden läuft. `ProzessTest` liest mit dem Beispiel `prozessinstanzen` Instanzen nach Status und Korrelationskennung über
mehrere Seiten.
· seit slice-742

## Freigabeschlüssel der Installation

`TenantAllowlistInstallationPostgresTest` übernimmt Listen für die Installation über zwei Instanzen aus
Datenhaltung und Regelkatalog der Basiskomposition (`Ausschnitt`), je Fall in einer leeren Datenbank mit dem
abgeleiteten Schema: Änderung und Kette der Installation,
gescheitertes Erfassen, zwei gleichzeitige Übergaben derselben und verschiedener Listen und eine Abweisung während einer
Übernahme. In den gleichzeitigen Fällen hält die erste Instanz vor dem Commit, bis die zweite an einer Sperre der
Datenbank wartet. · seit slice-743
`TenantAllowlistPostgresTest` fährt die Fälle der Mandantenliste über denselben Ausschnitt in einer eigenen Datenbank.
· seit slice-848

## Aufbau der Testklassen

Eine Testklasse startet die volle Basiskomposition oder einen Ausschnitt aus deren Bausteinen. Mit `objektausschnitt`
laufen Datenhaltung, Regelkatalog und Objekte ohne Prozesse, Pseudonyme, Identität, Zugriff und Provisionierung:
`EngineLimitsDurchstichTest`, `NeuberechnungTest`, `ObjectDeletionCauseLockDurchstichTest`,
`ObjectDeletionCleanupDurchstichTest`, `ObjectMutationLockDurchstichTest`, `ObjectVersionProvenancePostgresTest`,
`RecalculationPriorityPostgresTest`, `RecalculationStandUpgradePostgresTest`, `RegistryObjectPortDurchstichTest`,
`RuleActivationPostgresTest`, `RuleActivationProcessTest` und `RuntimeContractPostgresTest`. Die gemeinsamen Fixtures
nehmen den Aufbau als Parameter entgegen. Das Beispiel `Hintergrundarbeit` nimmt die volle Anwendung entgegen; seinen
Fall fährt `HintergrundarbeitDurchstichTest`. · seit slice-850

Für eine eingefügte Zeile mit fremder Installationskennung meldet die Operator-JVM `CHAIN_BROKEN` mit der
`auditId` der Zeile und Exit 1. Die fremde Kennung bleibt verdeckt.

Die Operator-Prüfung meldet Audit-Daten ohne Mandantensatz. Ein gleichzeitig angelegter Mandant bleibt im Lesebild
seiner Kette zugeordnet.

## Tresor beim Schlüsselwechsel

`PseudonymRekeyDurchstichTest` bindet die Basiskomposition an PostgreSQL. Die Fälle prüfen den Eintragszugriff
bei konkurrierenden Änderungen, Übernahmen, Auswahl, Eindeutigkeit, unvollständige Schlüsselsichten und den
Schlüsselstand je Lauf bis zur Vernichtung einschließlich Wiederherstellung und Rückführung. Zwei Instanzen
legen mit verschiedenen aktiven MAC-Schlüsseln gleichzeitig neue Werte vor und während des Laufs an.
Bei fehlendem Schlüssel bleiben Cursor und beide Tresortabellen bis zur Quarantäne unverändert. Nach
Wiederaufnahme prüft der Fall den letzten Cursor, den Fortschritt und die Rückführung. · seit slice-740

`TresorumstellungDurchstichTest` vergleicht Objekt und Historie, Abfrage und Rückführung vor dem Lauf, vor der
Übernahme, nach dem Commit der ersten Gruppe und nach Abschluss. Nach der Vernichtung prüft er Abfrage und Rückführung
jedes Objekts. Der Ausfall vor und nach einer Gruppe prüft Wiederaufnahmerecht und Objektzahl je Lauf.
`ReidentificationScanner` durchsucht auch diese Fälle und den Wechsel über mehrere Siegelschlüssel in
`PseudonymRekeyDurchstichTest`. Beim stabilen Wechsel prüft `ProtectedValuesDurchstichTest` die Treffer
am Port und das Suchereignis. Der Scanner prüft die Klartexte und die Formen vor und nach dem Wechsel
auch in den Ausgaben und den Fehlern der Eindeutigkeitsprüfung. `PseudonymSignals` erfasst Logeinträge,
Spanbeginn und Ergebnis, Zähler und Verteilungen vor der Puffergrenze des Testadapters. Bei Momentwerten
erfasst es den Namen bei der Anmeldung und sämtliche Messwerte jedes Abrufs durch den Adapter.

## Abschalten und Wiederanschließen der Ablage

`ArchivabschaltungPostgresTest` prüft die Abweisungen, mehrfache und gleichzeitige Starts, Installationsaudit,
Warnungen, Rückstand und Restore mit und ohne Angabe. Er belegt die Löschung eines Objekts und das Wirken
der Vermerke aus `E2E-029`. Den Löschlauf eines Mandanten deckt er nicht ab. Zu `SEC-70` prüft er das Abschalten,
den Ausfall im Betrieb, die Datenhaltung als Ablage und das Zurücksetzen ohne Angabe. Der Zugriff vor oder während
der Initialisierung gehört nicht zu diesem Fall.

## Mandantenkontext, Mandantengrenze und Leserechte am Objektport

Zwei Mandanten der Basiskomposition haben je ein aktives Berechtigungsmodell. `StatementRecording` zeichnet an
der Verbindungsquelle der Komposition die Anweisungen des aufrufenden Fadens mit ihren Werten auf. Anweisungen aus
anderen Fäden, etwa der Hintergrundarbeit, enthält der Mitschnitt nicht.

`TenantContextPostgresTest` ruft die Objektports ohne `tenantId`, im Verwaltungskontext, mit unbekanntem und mit
gesperrtem Mandanten auf und gibt dem Nachrichteneingang ein Ereignis ohne `tenantId`. Ohne Mandanten läuft im
aufrufenden Faden keine Anweisung. Bei unbekanntem und gesperrtem Mandanten lesen die Aufrufe den Mandantensatz,
lesende dazu höchstens den Rechtezähler. Nach der Aufhebung nennt der Mitschnitt Modell und Objekttabelle.
`TenantBoundaryPostgresTest` vergleicht jede Abweisung einer Kennung aus dem anderen Mandanten in Code und Text mit
der einer nicht vorhandenen, dazu Bestand und Audit des anderen Mandanten, den eindeutigen Wert je Mandant und die
Audit-Ketten.
`ObjectReadRightsPostgresTest` fährt die Rollenmatrix aus `SEC-29` (a) bis (e) und sucht den Canary in Antworten,
Abweisungen, Ereignissen, Audit und Ausgaben. Ausgenommen ist allein der Wert im gelieferten Objekt an einen Principal,
der ihn lesen darf. Ohne Festlegung sperrt allein ein Verbot das Attribut; ein Modell ohne dieses Verbot zeigt, dass es
sonst dem Objekt folgt. Ein zweites geschütztes Attribut darf (5) allein an Objekten einer Abteilung lesen. An einem
Objekt der anderen fehlt ihm dieses Attribut, und eine fehlende Kennung bleibt für ihn `OBJECT_NOT_FOUND`.
(3) liest nichts und ändert deshalb nichts; (4) ändert allein das Attribut, das er lesen darf. `validate` und
`evaluate`, mit und ohne Vorschlag, enden für (4) an einem Verbot zum ungeschützten Attribut bei zwei gespeicherten
Werten gleich (`SEC-79`), für (1) nennen sie den Unterschied.
· seit slice-798

## Attributfragen, Leserecht vor dem Ändern und Lesestand

`ReadRightsFixture` baut die Basiskomposition in zwei Formen: mit `RecordingPolicy`, einer eigenen Umsetzung des
Policy-Ports ohne geschütztes Attribut, und mit einem Mandantenmodell derselben Wirkung. Die Rechte eines Aufrufers
stehen in seinem Sicherheitskontext; derselbe Principal verliert ein Recht durch einen Aufruf ohne diese Angabe.

`AttributeQuestionsPostgresTest` fährt die Läufe (a) bis (e) aus `SEC-130` allein mit der eigenen Umsetzung. Er
vergleicht je Aufruf die Fragen zu Attribut A und sucht den Canary in Antworten, Ausgaben und Audit.
`ReadBeforeChangePostgresTest` fährt `SEC-131` mit beiden Formen und vergleicht nach jeder Abweisung alle Tabellen
außerhalb des Audits. Die Aufzeichnung ohne Leserechtsfrage entsteht, indem der Fall die Frage aus der gespeicherten
Zeile nimmt. U, der `object.read` für jede Typkennung hat, gibt es allein mit der eigenen Umsetzung.
Grenze: Die Folge der Fragen am Mandantenmodell zeichnet kein Fall auf; sie prüft `make test` am Kern.

`ReadStandPostgresTest` hält für `SEC-132` einen lesenden Aufruf an, während eine zweite Transaktion Status und Wert
ändert: die eigene Umsetzung an der letzten Frage, das Modell an der ersten Anweisung, die das geänderte Objekt unter
dem Rechtezähler liest. Bei der eigenen Umsetzung wird die Änderung während des Halts bestätigt, beim Modell wartet sie
laut `pg_blocking_pids` am Rechtezähler. Weitere Fälle prüfen `update` gegen eine Änderung des Status, die Wiederholung
nach dieser Änderung und Aufrufe im Faden einer offenen Transaktion, die keine zweite Verbindung leihen.
· seit slice-820

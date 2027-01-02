# `make test` — übersetzt die Projekte und fährt ihre Unit-Testeinheiten auf der JVM-Matrix

Die Modulregistrierung prüft Portpflicht, leere Menge, Bindung vor dem Eintrag, Sperre bis zum Commit,
anschließende Freigabe und Verlust bei laufender Komposition.
Fehlende Schlüsselspalten bei der ersten Registrierung führen zum technischen Startfehler
für `blf_installation_module` und zur Freigabe beider Verbindungen.
Die Startprobe prüft die Freigabe beider Verbindungen nach Bestätigungsfehlern
bei der Registrierung und bei der folgenden Arbeit. Sie zählt im Startfaden die Sitzung, ihre Bestätigungen
und den gemeinsamen Schutz vor einem Altwechsel. Nach einer ausgefallenen Bestätigung prüft sie die
Abweisung an Prozess, Betreiberübergabe, Hintergrundarbeit und Broker sowie das sofortige Schließen der Bindungssitzung.
Die gespeicherte Ausstellerprüfung verlangt die externe Bereitschaft.
Die JDBC-Probe meldet den Ausfall nur dem aufrufenden Faden. Der erste Ausfall der
Bestätigung trifft den zugelassenen Aufruf, der nächste scheitert an der internen Bereitschaft.
Die Prozessports für Schritte und Hintergrundarbeit weisen die Annahme ab.
Die direkte Übernahme über `claim` trifft auf den gesperrten Schreibweg.
Der Abschaltfall wartet vor dem Schließen auf den ersten Verbindungsabruf des Archivfadens.
Die JDBC-Probe zur Prozessaktivierung verlangt den Ausschluss und die Prüfung der Tabellennamen
vor der ersten wartenden Tabellensperre. Sie prüft die Suche nach der Herkunft über den
qualifizierten PostgreSQL-Systemkatalog. Die Startprobe bindet auch die Schlüssel des Verzeichnisses daran.
Der Werkzeuglauf prüft den Ausschluss vor der Lesung, beide Leerheitsnachweise,
die Rücknahme eines Probeeintrags nach Lesefehler und INFO erst nach bestätigtem Commit (K1 bis K3, K10).

Der Ergebnisabgleich für Embedded prüft die Testauswahl gegen die registrierten Fälle und JUnit-Berichte.
Die Gegenfälle decken Lücken, doppelte Fälle, geteilte Klassen und fehlende zeitliche Überschneidung ab.
Auch bei passendem XML fallen eine Methode ohne Instanz, eine Instanz ohne Methode und eine geteilte Klasse auf.
Eine leere Gruppe scheitert bereits vor dem Vergleich der Laufzeiten.

Der Speichervertrag von `AuditLog` prüft in `PERS-CT-07` auch die Kette einer bisherigen und einer ausgelassenen
Prozessauswahl mit festem Prüfwert für die erste und vorgegebenem kanonischem Inhalt für die zweite.
Bei einer gemeinsamen Kette mehrerer Mandanten schlagen `ISO-06` und `PERS-CT-07` fehl.

Das Testkit prüft die Engine mit den Speicherports aus `EngineWorld` auf Schema, Leserechte und Regelbefunde.
Die Simulation prüft Rechte vor Altwertvergleich und Eingabebudget, die Stellenzahl berechneter Dezimalwerte
und die Wirkung unbestimmter Zwischenergebnisse bei ruhenden Beziehungen.
Auch über der Schritt- und Tiefengrenze verlangt die Laufzeit Leserechte an allen Pfadzielen.
Die Ziele haben verschiedene eindeutige Codes. Die Fälle prüfen
den gemeldeten Grenznamen mit Berechtigung und das Audit der abgewiesenen Gleichheitsabfragen.
Für die Eingabegröße zählen die Fälle den gelesenen Namen je Weg und das Ergebnis einer Berechnung
bei der anschließenden Entscheidung. Ein verborgenes Nebenfeld ändert weder Wirkung noch Audit.
Ein lokaler Verbraucher simuliert die Zuweisung einer Redaktionsrolle und prüft Version, Abhängigkeit und Folgeaktion.
Die Laufzeitfälle prüfen die Abweisung einer unbekannten oder für `evaluate` ungeeigneten Regelkennung.
Ein fehlendes und ein verborgenes Ziel ergeben auch bei beschränkter Kardinalität denselben Relationsbefund.
Die Simulation weist auch einen unbekannten Enumerationswert und eine verkürzte UUID ab.
Bei einem Typbefund prüft die Validierung das Abfragerecht am unabhängigen Vergleich und protokolliert ihn.

Der Fall `CatchupScenarioTest` prüft das Fixture E2E-042 gegen sein Schema, einschließlich der Pflichtfelder,
begründeter Ausnahmen, Aktionsnamen und fremder Felder.
Er prüft die vollständige Schrittfolge vor dem Aufteilen in Varianten
und weist verfrühte Befehle und eine doppelte Wiederaufnahme ab.

## Vertrag

`ActiveCalculationInputsTest` vergleicht in `blf-engine` die vollständigen Mengen der gelesenen Attribute
und ihrer Eingänge am Auslösertyp. Der Lauf prüft unabhängige Berechnungen, Ketten im selben Paket
und über Paketgrenzen in beiden Ladefolgen sowie einen Weg über einen anderen Typ mit gleichnamigem
Attribut. Jede Abfrage erhält eine Transaktion mit dem Geltungsraum des jeweiligen Mandanten.
Derselbe Lader liest nach einem Standwechsel und beim Wechsel des Mandanten die aktiven Stände.
`CalculationInputsContractTest` ruft die Abfrage über den Vertrag `ProcessCandidateCauseEvaluation` und weist jeden
Zugriff auf Objekt-, Relations- und Urheberspeicher ab. Ein nicht ladbarer aktiver Stand eines anderen Pakets beendet
sie mit seinem Code, nie mit einer kleineren Menge.

`CalculatedInputCausesTest` in `blf-process` hält, wann der Prozesskern nach diesen Eingängen fragt, und die Urheber
eines eigenen Eintrags, den allein ein berechnetes Attribut liest: am Befehlsfeld, an der Regel einer Verzweigung und im
nächsten Eintrag. Bei offener Position hält sie den möglichen Entzug und den neuen Eintrag, wenn die offene Regel, eine
weitere Regel oder ein Feld das berechnete Attribut liest. N zählt keinen Eintrag. Die Antwort stellt der Test, die
Stufen prüfen die Fälle in `blf-engine`. `CalculationInputsUnavailableTest` fährt Zuweisung, Entzug, Relation,
Schreibung und Regelschritt ohne Antwort über die Höchstzahl der Versuche: Wartezeit, Zähler, Logeintrag,
Audit-Ereignis und unveränderte Instanz, danach die Wirkung mit der genauen Menge. `OpenCommandCausesTest` hält die
Urheber aller Felder eines Befehls mit einem offenen Feld; `ProcessStepReadCausesTest` in `blf-testing` fährt sie mit
der echten Auswertung, auch wenn ein anderer Ausdruck des Schritts an Aufwand, Zeit, Wert oder unbestimmtem Attribut
scheitert, und hält die Folge eines Fehlers der Datenhaltung. `ProcessOpenPrecedenceTest` in `blf-testing` fährt
denselben Vorrang der offenen Position über Kern und Auswertung bis zum Entzug, im Zweifel und ohne offene Position.
· seit slice-642

`RecalculationDeferralSignalsTest` in `blf-engine` hält Zähler und Logeintrag je Durchlauf einer Neuberechnung ohne
Versuch, auch mit unbestimmt gesetztem Attribut und bei der Prüfung einer abgelaufenen letzten Lease, erst nach dem
Commit. Die Wartezeit wächst über solche Durchläufe bis zur Höchstwartezeit, nach einem gezählten Versuch folgt sie
`attempts`. Gezählte Versuche, verlorene Lease, gesperrter Mandant und gescheiterte Buchung zählen nicht; ein werfender
oder fehlender Port ändert den Ausgang nicht.
· seit slice-642

`ForeignCommandRecordTest` prüft das Verwerfen fremder Kommandoaufzeichnungen vor Frist und Digest,
den Ausfall bei einem anderen Schlüssel desselben Mandanten und die Wiedergabe mit wertgleicher Kopie.
Prozess und Quellenlauf erhalten die Aufzeichnung für ihren jeweiligen Schlüssel ohne Inhaltsvergleich.
`AuditIssuerKeyRecordTest` prüft den Schlüsselnachweis hinter gemischten und vollständig fremden Seiten,
die Grenze vor der Filterung und den Abbruch bei wiederkehrender Position trotz eigenem Treffer.
Der Nachweis scheitert an wiederholten eigenen Kennungen innerhalb einer Seite und über Seiten hinweg.
Auch die Endkennung einer fremden Zeile schließt als verwendeter Cursor ein späteres eigenes Ereignis
mit dieser Kennung aus. Eine fremde Kennung vor dem Seitenende lässt den eigenen Treffer gleicher
Kennung auf derselben Seite oder auf der Folgeseite bestehen.
Beide Klassen prüfen die Warnung ohne Daten und an jeder Abweisung Code, Text und Ursache.

`CheckedProvenanceStoreTest` in `blf-model-tests` prüft die Hülle um die Versionsherkunft: Eine Version eines anderen
Mandanten fehlt allein und neben eigenen, eine eigene zu anderem Objekt, anderem Typ, außerhalb des Bereichs oder außer
der Folge ist ein Portausfall. `ProcessForeignRowsTest` in `blf-process` stellt je Lage dieselbe Instanz mit fremder und
mit fehlender Zeile: am gesperrten Objekt, an jeder Version der Historie und am Endobjekt einer gespeicherten Eingabe.
`ProcessEmitForeignObjectTest` vergleicht das Ereignis bei fremdem Objekt mit dem ohne bestehendes Objekt.
`ReidentificationKernelContractTest` vergleicht Ergebnis, Fragen und Auflösung der Rückführung bei fremdem, fehlendem
und eigenem Objekt, `RekeyEntriesTest` Zähler und Tresorzugriffe der Tresorumstellung mit und ohne fremde Version. Jede
Klasse führt dazu eine eigene Zeile zu anderer Kennung. Grenze: `typeOf` und die Einträge einer Objektseite tragen
keinen Mandanten.
· seit slice-791

`ModuleWriteUnitOfWorkTest` prüft in Installation und Mandant den Schutz der Arbeitstransaktion vor
jedem Aufruf der Facharbeit (A1), die Abweisung einer geschlossenen Bindung auch nach Neubindung (A2)
und den Ausschlussversuch für beide gebundenen Namen vor und nach Commit bzw. Rollback (A3).

`ObjectMutationPreparationTest` prüft die Vorbereitung eines Objektbefehls an zwei Zugängen zum selben
Speicher. Die Vorprüfung liest den Mandantensatz ohne Sperre. Bei fehlendem, gelöschtem, gesperrtem
oder zur Löschung vorgemerktem Mandanten prüft der Fall den Fehlercode und dass der Lesezugang
geschlossen bleibt. Bei aktivem Mandanten läuft der Leseauftrag nach Abschluss der Vorprüfung in
einer eigenen Transaktion. Dabei genügt eine wertgleiche Kennung. Nach einer Sperre prüft
der nächste Aufruf den Mandanten erneut. Nennt die Antwort auf `find` eine andere Kennung,
bricht die Vorprüfung in jedem Zustand des gelieferten Satzes mit `PERSISTENCE_UNAVAILABLE`
ab. Der Lesezugang bleibt geschlossen.

Bei Objekt- und Relationsbefehlen trennt `ObjectCommandTenantTest` im Testkit Vorprüfung,
Lesetransaktion und Schreibversuch. Bei Abweisung in der Vorprüfung erreicht der Aufruf weder die Sperrwahl
noch den Rechtezähler, auch bei Modellfehler. Im aktiven Mandanten liegt die geteilte Prüfung
bei beiden Zählermodi und Autorisierungswegen vor dem Vergleich der Stände.
`ObjectMutationSuspensionTest` protokolliert am Speicherdouble eine Sperre nach der Lesetransaktion
oder nach einem Versionskonflikt. Er prüft die Rücknahme der Zählererhöhung und die erneute Vorprüfung
beim Wiederholen. `ObjectMutationBindingTest` prüft den Aufbau ohne Registry.
`IdentityMutationTenantTest` bindet die Anlage von Personen und Organisationseinheiten an den
Objektport. Bei Abweisung in der Vorprüfung bleiben Modell und Principalzuordnung ungelesen. Nach der
Sperre eines zuvor aktiven Mandanten prüft der Fall bei beiden Zählermodi und Autorisierungswegen die
Antwortkennung vor dem Zustand, die Rücknahme der Erhöhung und den Abbruch vor dem Versionsvergleich.

`RuleGraphCalculationPreviewTest` prüft die Stände bei Abbruch der Vorschau. Die Fälle der Vorteileprüfung
prüfen, wann das Modell in der Antwort steht und welche Angaben das Ereignis des Befehls übernimmt.
`PendingValueRightsTest` prüft Lesefehler nach der ersten Rechnung und Ausnahmen im Regelaufruf.
Bei einer `IOException` vor, während und nach der ersten Rechnung prüft er die bis dahin ausgewerteten Stände.
`RecalculationBlockJobsTest` prüft die Sortierung mit einer Modellkennung vor dem Regelpaket.

Endet eine Lesung der Rechteprüfung am Speicher mit Konflikt oder Verbindungsverlust, halten diese Fälle den Ausgang:
`PostgresReadFailureTest` stuft am Adapter jede Lesung ein, die Wächter, Vorschau und Entscheidung erreichen, in der
Frist der Policy und außerhalb. `GuardReadFailureTest`, `PseudonymOwnAdvantageTest`, `SecurityTest` und
`PendingValueRightsTest` prüfen, dass Wächter, Autorisierungsschritt und Vorschau den Fehler unverändert weitergeben.
`UnreadPathFailureTest` und `PendingValueRightsTest` prüfen dasselbe an einem Pfad, den die Auswertung nicht liest.
`RightsReadFailureTest` prüft Wiederholung, Ende und Wirkung im Objektbefehl und mit einem Fehler im Wächter in
Neuberechnung und Prozessschritt. `RelationCommandReadFailureTest`, `ObjectCommandReadFailureTest` und
`AssignmentGateTest` halten an den ausgelieferten Befehlen des Prozesses, dass der Fehler des Wächters unverändert
herauskommt und nichts geschrieben ist. · seit slice-825

Für Regelresultate in Prozessfeldern prüft der Lauf die Unterscheidung beim Laden eines Stands.
Eine unbekannte Operation im Feld und `result` in einer Regel gelten als Integritätsfehler.
Der Prozesskern schreibt und liest mit der Engine die Belege zu Regelresultaten und Attributlesungen.
Er prüft die Urheber über einen ungewählten Zweig und unterscheidet bei der Standwahl auch ein Resultat,
das nur ein möglicher Weg trägt, von einem auf allen Wegen fehlenden. Für mehrere Felder mit demselben
Bezug prüft die Bindung der Lesungen den einmaligen Beitrag auch bei leerer oder unbekannter Urhebermenge.
Der Kern weist unpassende Ergebnislisten am regulären Schritt und am Kandidaten ab. Beim Zurücklesen
unterscheidet er den fehlenden Eintrag vom Eintrag einer übersprungenen Regel. Die erneute Auswertung
weist fremde Ergebnisse ab. Die Engine-Fälle verwenden die gebundenen Speicher von `EngineWorld`.
Die Übergabe prüft Form, Schrittfolge, Ausdruckstiefe und Typ. Auch im Modell ist `result` unzulässig.
Die Auswertung prüft Feldwerte, Lesungen bei fehlendem Objekt, das gemeinsame Schrittkonto, die Bezüge je Feld
beider Ausgaben und die erneute Auswertung mit und ohne gespeichertes Ergebnis.

`RequestedActionTest` prüft Form, Typ und Zulassung der Regel im Prozess. `ProcessStepReadCausesTest` prüft
`REQUEST_ACTION` über ruhende Beziehungen mit beiden Pfadsichten sowie die Grenzen für Schritte, Eingabebytes und
Zeit je Durchlauf. Die Felder eines Befehls teilen das Eingabebudget. `ProcessRuleAuditTest` prüft die Verzweigung
ohne Fachschreibung, die Zuordnung zur Instanz nach Standwahl und Wegwechsel sowie jede Abweisung. Das Audit
der Objekt-, Relations- und Rollenbefehle prüfen auch die Handlerfälle, darunter der Wächter mit eigener Aktion.
`ProcessRevocationTest` prüft den Entzug auf möglichen Wegen der Ereignisgrundlage, die Reihenfolge
bestehender Ziele, Sperre und Abweisung, den Halt vor `EMIT_EVENT`, Warten, Weg- und Ergebnisbelege sowie
Rechtezähler und Folgeinstanz. Zusammenläufe vor einer bereits bestätigten Wirkung, die wiederholte Verzweigung
desselben Ergebnisses und der Beitrag mehrerer Eingänge einer offenen Bedingung gehören zum Entzug.
Für eine auf O offene Rollenkennung prüft der Test den offenen Eintrag und den aktuellen Wert als
gültige UUID. Der Entzug kommt in diesem Fall nicht zur Vorbereitung.
Der Fall einer Regel allein auf O prüft den jüngsten Urheber ohne eigenen Eintrag. In der Engine prüft
`ProcessStepReadCausesTest` die direkte Lesung und den Relationspfad vor und nach der offenen Position.
Bei Verzweigungen hinter dem Befehl zählt `ProcessRevocationTest` die Übernahme der Kantenmengen vor dem Befehl.
Bei der Auswahl selbst begrenzen die Fälle die Zugriffe auf den Schritt hinter den Zusammenläufen.
Das gilt bei einer bestätigten Schreibung oder Meldung und bei widersprüchlichen Verzweigungen.
Für getrennte und zusammenlaufende Wege vergleicht der Test die erreichbaren Befehle, den ersten
Entzugsweg und die Sichtbarkeit eines Regelresultats am fälligen Befehl mit der direkten Ausführung.
Bei einer nur auf dem anderen Weg zutreffenden Regel prüft er den Wegwechsel bis zum ausgeführten Entzug.
Bei gleichen Zielen einer frühen Verzweigung und späterer Abfrage derselben Regel prüft er die
Reihenfolge der Entzüge gegen die direkte Ausführung und die tatsächlich gelöste Relation.
Auch nach einer abgewiesenen Vergabe wird kein Schreibbefehl im Zweifel
vorbereitet, selbst wenn er keinen Urheber betrifft. Die Auditfälle prüfen den Grund `REVOKED_IN_DOUBT`
und die unveränderte Prüfsumme einer bestehenden Auswahl. Bei einem nur auf einem Weg vorhandenen Ergebnis
prüft `ProcessResultKernelTest` den daraus geschriebenen offenen Wert und die Wahl mit und ohne möglichen Entzug.

`ProcessCommandStepTest` prüft die Abbildung eines vorgegebenen Resultats ohne Entscheidung an `commandContext`.
`ProcessUndeterminedAttributeTest` prüft am Handler die erneute Auswertung des Ereignisstands beim Entzug nach
einer unbestimmten Lesung am gesperrten Stand. `ProcessOriginalPseudonymTest` prüft die Aktion beim Vergleich
auf O über einen Schlüsselwechsel, bei Schlüsselausfall und bei ruhender Beziehung. Der wirksame Befehl
nennt die Entscheidung von O im Audit. · seit slice-303

`IssuerRejectionTest` prüft die Grenze je Aussteller, die Sammelarbeit, die Sperre vor der Uhr,
die Fälligkeit unter der Sperre, Gruppengröße, Rückrollen, Konfliktgrenze, Fehlerlog und Metrik nach dem Commit.
`IssuerRejectionWindowTest` prüft Rücksprünge vor den Fensterbeginn, innere Extremwerte des Überhangs und die
Bindung der Einstellungen bis zum Fensterwechsel. Er prüft Werte oberhalb von `Int.MAX_VALUE` nach erneutem
Öffnen und die Rücknahme beim Überlauf des Gesamtzählers.
`IssuerRejectionPersistenceTest` prüft falsche Schlüssel und Seiten, die Sperrfolge bis zum Audit und
bei abgewiesenen Aufrufen der Sammelarbeit in `BGW-SC-05` und `BGW-SC-08` alle Spalten der Zählerzeile.
`IssuerRejectionWorkerTest` prüft Abstand, Fortsetzung, Ende und
Konfigurationsgrenzen. Die Vertragsfälle zur Erfassung und zur Installationsarbeit laufen auch am Kern.

`ContractGateTest` prüft für den Laufport die Fixture-Kennungen, Ergebnisse und Teilvermerke von Double und Kern.
Der Einzeltest in `PseudonymizationRunPortTest` nutzt denselben Kernlauf mit `RunFixture`.

`ContractGateTest` führt die Rückführung am Double und an `DefaultReidentification` mit gemeinsamem Katalog aus.
Die Fälle unterscheiden den Umfang zweier Freigaben, Personen vor und nach Einbindung der Identitätsverwaltung
und den Wechsel des Leserechts bei neuer und wiederholter Anforderung vor und nach dem Löschen.
`PseudonymViolationTest` prüft die Verletzungen am Double. `ReidentificationKernelContractTest` zählt bei
gesperrtem Mandanten die gespeicherten Freigaben und prüft die Zähler von Provider und Tresor auch bei
Schlüsselzustand, Zufallsbytes und Mandantenoperationen. `ObjectPseudonymWriteTest` prüft bei Wiederholung
des Objektbefehls die genaue Folge der Aufrufe für die geschützten Attribute. · seit slice-168

Prozessbefehle prüfen die Schutzlage bei Anlage, Änderung und Entzug, bei unveränderten Werten und Kanten und
erneut nach den Wächtern. Bei Anlage tragen die Positionen auch die Ersatzmenge der Schutzlage.
Der Identitätswächter nennt die Verknüpfungslage der Quelle auch bei einer verlangten Beziehung ohne
Änderung.
Der Archivstart prüft die Angebotslage beider genannten Arten, die Wiederholung und den Abbruch mit Rollback.
Der Speichervertrag prüft die Schutzlage je Typ, Mitglied und Mandant, auch bei konkurrierender erster Vereinigung.

Die Kataloge für Broker, Observability, Quelle und Ziel prüfen die Einstufung abgefangener Ausnahmen.
Bei `verify` und `fieldKeys` bleibt ein Teilvermerk bei `FAIL` erhalten. Der zweite Aufruf von `unregister`
und das gestörte Lesen der Quelle unterscheiden Adapterfehler von Transaktionsausfällen. Beim erwarteten
Fehler von `publish` und bei verlorener Antwort des Ziels bleiben Transaktionsausfälle sichtbar.
Wirft das Mittel beim Lesen des Schreibzählers, meldet der Fall `ERROR`.

Akzeptiert der Broker ohne Dauerhaftigkeit `REQUIRED`, bleibt der Teilvermerk bei `FAIL` auch im JUnit-Bericht.
Die Nachprobe prüft die Lesbarkeit des Ziels und die laufenden Brokerknoten auch nach einer Vertragsverletzung.
Wirft die Brokersteuerung nach dem Eingriff, bleibt der Fall mit der Ursache im Bericht als `ERROR` sichtbar.
Die Nachprobe prüft freien Speicher, Erreichbarkeit, Verbraucher, Leserecht und den Wiederanlauf beider Knoten.
Die Observability-Fälle trennen Fehler des Exports und des Kontextmittels von Fehlern im Adapterblock.
Getrennte Fälle prüfen Vorprobe, Nachprobe und Vertragsbruch beim Ausfall der Testinstanz.
Die Berichtsproben trennen Ausfälle der Testinstanz vom Fehler des Adapters. Sie prüfen den Ausfall vor und
nach dem Fall, die Reihenfolge bis zum Schließen und den Erhalt eines Vertragsbruchs bei negativer Nachprobe.
Die Prozessfälle melden ein werfendes Mittel als `ERROR`, der Bericht führt dann keinen Teilvermerk.

Die Prüfung eigener Vorteile bewertet Vormerkungen zu `RightsChange.at`. Der Fall über denselben Weg in
`decide` erhält die Erlaubnis erst mit der bestehenden Beziehung.

Die Objektfälle prüfen den Entzug des Digests nach `subjects` mit einem Gegenfall derselben Kennung im zweiten
Mandanten. Bei einem historischen Token und fehlendem Tresor bleibt die Historie erhalten. Der Katalogfall prüft
die neue Schlüsselliste beim Aktivieren und die jeweilige historische Version beim Laden.

Schreiber und Nachberechnung prüfen den Herkunftsport vor der ersten Versionswirkung. Die Standwahl prüft
Eigen- und Fremdpositionen auch bei gleicher Pseudonymform.

`make test` übersetzt die Projekte und ihre gebundenen Quellsätze und fährt die Unit-Testeinheiten je JDK nach
`gradle/jvm-targets.properties`. Der Lauf übernimmt jedes Ergebnis mit passendem Stempel.
Aufnahme, Berichte und Wiederverwendung regeln `SPEC-024`, `SPEC-542` Anm. 10 und `SPEC-513`.
Die Messdateien für [Coverage](coverage-check.md) und die Herkunft für [Spec-Abdeckung](spec-abdeckung.md)
entstehen im selben Lauf. Die Referenzanwendung übersetzt auch den getrennten Statusdienst des Messarchivs.

## Ereignistypen des Frameworks

Die Unit-Fälle in `blf-model-tests`, `blf-rules` und `blf-testing` prüfen Erzeugerbindung, Typfilter,
`schemaRefs`, Zugriffe auf das auslösende Objekt, dessen Ableitung aus der Outbox und fehlerhafte Kennungen.
Bei Ereignissen ohne Objekt prüfen sie den Literalbefehl und das gesendete Ereignis.
`FrameworkEventTableTest` vergleicht die Namen aus `SPEC-465` Nr. 4 mit Reader, Deklarationsprüfung und
den IAM-Ereignissen der Basiskomposition. Er läuft für jede Test-JDK im eigenen Gradle-Task der
Referenzanwendung mit der Spezifikation als Eingang, auch wenn die Testeinheit einen gültigen Stempel hat.

## Vollständige Einzelschreiberprüfung

`blf-testing:writerFitness` läuft in der JVM-Matrix stets ungestempelt. Die Eingabebindung liest je Modul
und Quellart die tatsächlichen Kotlin-, Java- und Ressourcen-Hauptquellsätze samt Wurzeln und Dateimenge.
ARCH-NEG-41 und ARCH-NEG-42 halten die Schreiberpakete als Pfadsegmente und die genau benannten Schemaressourcen.
Der Prüfer vergleicht geprüfte und ermittelte Dateimengen und meldet jede Fundstelle mit Pfad, Zeile und Regelkennung.
Derselbe Quellsatz-Ermittlungs- und Prüfweg liest die neutralen Beispiele einschließlich zusätzlicher Hauptquellwurzel,
leerer und ausgenommener Quellsätze und konkreter erwarteter Befunde. Fehlende Ermittlung sowie fehlende oder
unlesbare Eingabedateien brechen den Lauf ab. Zusammengesetzte Namen und öffentliche Konstanten hält das Review
(SPEC-082, [ADR-0155](../../docs/plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md)).

## Logik in den Typmodulen

`TypeModuleLogicTest` und `TypeModuleValueTest` laufen im selben ungestempelten Task `blf-testing:writerFitness`. Der
erste prüft den Bestand, beide prüfen gestellte Module mit demselben Prüfer. Dieser liest die Kotlin- und
Java-Hauptquellen jedes Moduls unter `iam/types/` als Syntaxbaum und meldet jede Stelle mit ausführbarem Code als
`pfad:zeile: ARCH-NEG-12` (`SPEC-253` Nr. 1, `SPEC-082`). Der Prüfer führt die erlaubten Formen; jede andere ist ein
Befund. Frei sind feste Werte, weitergebende Konstruktoren und die Liste des Providers nach `SPEC-253` Nr. 1 e) sowie
erzeugter Code unter `build/` des Moduls.
Die Module des Manifests und die Verzeichnisse mit Build-Datei müssen dieselbe, nicht leere Menge sein. Ein
Syntaxfehler, eine fehlende oder unlesbare Datei und ein Modul ohne Quelldatei brechen den Lauf ab. Bei Rot nennt die
Konsole den Fall und den Pfad des Berichts; die Zeilen `pfad:zeile: ARCH-NEG-12` stehen in der Fehlermeldung des Falls
im Testbericht des Tasks `writerFitness`.

Grenze: Der Prüfer kennt allein die Namen, die das Modul deklariert, und löst sie über umschließende Typen, Import und
Paket auf. Drei Formen meldet er deshalb auch dann, wenn sie zulässig sind:

- eine Konstante, deren erster Namensteil in derselben Datei auch ein Parameter oder eine Property heißt,
- ein Interface außerhalb des Moduls an einer Kotlin-Klasse, die nur sekundäre Konstruktoren hat; dort steht eine
  Oberklasse in derselben Form,
- eine Oberklasse oder Konstante, die über einen Typalias oder einen geerbten Typ benannt ist.

Zwei Formen erkennt er nicht:

- einen Import aller Namen eines fremden Pakets, das selbst `listOf` oder `java` führt, an der Liste des Providers,
- eine Property, die ein Typ aus einer anderen Datei oder von außerhalb des Moduls vererbt und die eine gleichnamige
  importierte Aufzählungskonstante verdeckt.

## Testbindung der Kontoschreibung

Die Fälle in `open-iam-provisioning` prüfen nach einem gescheiterten Übergang nach `VERIFIED` den
Auftragszustand, die lesenden Wiederholungen und die Zielaufrufe bis zur Verifikation oder Quarantäne.
Gesonderte Fälle prüfen Konflikte beim Speichern von `VERIFIED` und beim Folgezustand: je Transaktion
die Wiederholung innerhalb des lokalen Budgets und den Portfehler nach dessen Erschöpfung.
Die Fälle zum Löschen des Quellobjekts prüfen beim Anwenden des Löschprotokolls Aufträge jedes Zustands, Paar und
Nachweis der Anlage und einen Worker, der nach der Antwort des Ziels angehalten war. Die Fälle zur gelieferten Kennung
prüfen, was ein Worker ohne gültige Lease noch festhält; `ProvisioningModuleStartTest` der Referenzanwendung hält die
Abweisung des regulären Löschbefehls für eine Identität (`SPEC-125`, `SPEC-119`, `SPEC-365`).

`SperrfolgeTest` zeichnet je Transaktion der Provisionierung die Sperren auf und vergleicht ihre Folge: Rechtezähler,
Mandantensatz, Konto, Paar, Auftrag, Nachweis der Anlage, Kettenkopf. `AuftragstransaktionenTest` prüft
die Art der Sperre am Rechtezähler, den Neubeginn nach einer Änderung des Kontos, die Wiederholung bei `CONFLICT`, den
nach der Auswahl gesperrten Mandanten, die Lease nach einer Wartezeit und das Überholen während eines Zielaufrufs.
`SperrfolgeAmPortTest` der Referenzanwendung vergleicht dieselbe Folge beim Ändern einer Identität mit zwei Zielen über
den Objektport und beim Anwenden des Löschprotokolls (`SPEC-386`, `SPEC-441`, `SPEC-301`). · seit slice-785

`AuftragsunterbrechungTest` prüft Entzüge und Erweiterungen bei einer Sperre oder Löschvormerkung während der
Bearbeitung, auch bei einer wiederholten Transaktion nach `CONFLICT`. Er vergleicht Aufträge, Paar, Konto, Audit und
Zielaufrufe und prüft das Fortsetzen nach Ablauf der Lease einschließlich der Zählergrenzen sowie die Kennung der
Anlage und das ausstehende Aktivieren. Wirkt der letzte Versuch schon vollständig, bleibt er bei der Übernahme und
nach der Verifikation gezählt. Weitere Fälle prüfen die Schreibfreigabe nach erneutem Lesen und weiteren Sperren,
das Löschen der Freigabe und das Lesen älterer Sätze. `StandCauseUpgradePlanTest` vergleicht die historischen
Kontopositionen mit und ohne das Merkmal der Aktivierung.
· seit slice-788

## Testbindung des Transaktionsbudgets

Die Fälle in `blf-engine`, `blf-catalog` und `blf-process` prüfen das Installationsbudget
`TRANSACTION_MAX_ATTEMPTS` an den Konstruktoren. Bei 0 und −1 prüfen sie Fehlercode, Parameter und
unveränderten Zustand. Die Konstruktion mit 1 gelingt (`SPEC-445`).

## Testbindung der Textoperationen

Die Testquellsätze von `blf-engine`, `blf-rules` und `blf-policy` prüfen die Textsignaturen,
Zeichenintervalle und Ordnung nach Unicode-Codepunkten, literale Suche und Ersetzung sowie
die kanonische Textform skalarer Werte (`SPEC-460`, `SPEC-443`).

## Attributfragen und Leserecht vor dem Ändern

`ObjectReadRightsBeforeChangeTest` in `blf-engine` hält jeden Aufruf des Autorisierungsschritts fest. Der Fall zur Folge
bricht an jedem Platz mit `HIDE`, `DENY` und `FAILED` ab: Objekt, Attribute nach Kennung, Ziele entfernter Relationen
nach der Textform ihrer Kennung. Weitere Fälle vergleichen die Abweisungen ohne Leserecht an Objekt, Quelle, Attribut
und Ziel mit veralteter Version, fehlender Kennung, vergebenem Wert und nicht deklarierter Relationsart, dazu die
Wiederholung mit einer Aufzeichnung ohne Leserechtsfragen, ihre Fragen auf Typebene nach dem Löschen und die Sperren der
lesenden Aufrufe. Weitere Fälle stellen zwischen zwei Lesungen desselben Aufrufs eine andere Lage her: Eine Relation
entsteht, verschwindet oder zeigt auf ein anderes Ziel. Sie halten die Zahl der Versuche, die vor der ersten Frage
gesperrten Objekte und die Antwort ohne Leserecht fest, auch beim Löschen eines Objekts.
`ObjectProcessRelationCommandsTest` prüft dafür den Konflikt der Prozessbefehle, `ArchiveDeletionReplayTest` die
Wiederholung eines Eintrags bei geändertem Typ und erfolglosem Löschen. `ObjectAttributeChecksTest` prüft `DENY` und
`FAILED` als Entscheidung eines eigenen Autorisierungsschritts, die Abweisung am Leserecht ohne Modellstand und das
Recht des Moduls bei der Wiederholung einer Anlage.
`ObjectPseudonymFailureTest` prüft den Inhaltsvergleich der Wiederholung vor dem Leserecht, `RuntimeBoundaryTest` ein
Verbot an einem ungeschützten Attribut bei `validate` und `evaluate`, `AttributeSelectionTest` dasselbe am Suchattribut;
beide prüfen Lesetransaktion und Sperrfolge ihrer Aufrufe.
`GrantPolicyTest` leitet die Antwort der festen Zuteilung aus dem Recht am Objekt ab. `PostgresUnitOfWorkTest` und
`MemoryDoublesTest` prüfen, dass eine offene Transaktion im selben Faden jede Instanz derselben Komposition bzw.
desselben Speichers ausschließt. · seit slice-820

## Testbindung der Policy-Fragen und numerischen Ausdrücke

`blf-policy` prüft geschachtelte Bedingungen mit fehlenden Argumenten und ihre Auswertung im Änderungsvergleich.
Die Typgegenproben unterscheiden Identität und Relationsziel anhand des Objekttyps bei gleicher Kennung. `blf-api`
prüft die Form von Relationsfragen und die zulässigen Aktionen für `explicit`. Die Fälle in `blf-engine`,
`blf-model-tests`
und `blf-policy` unterscheiden gelesene oder durchgereichte Dezimalwerte von berechneten Ergebnissen an der
Stellengrenze. Für ein berechnetes Einzelattribut mit zwei Nachkommastellen akzeptiert die Engine `1.23`
und liefert für `1.231` den Fehlercode `EVALUATION_ERROR`.

`blf-testing` prüft das Entfernen einer Relation über `deleteRelation` und `update` mit `removeRelations` am Objektport
mit `DefaultAuthorizationStep` und `TenantModelPolicy`. Die Fälle beobachten die Typ-Leseberechtigung bei fehlender
Relation und die Löschberechtigung bei vorhandener Relation. Der Policy-Vertrag prüft fremde und unbekannte Kennungen
für Identität und Relationsziel (`POL-CT-24`, `POL-CT-25`) und die Antwort ohne
Festlegung zum Attribut (`POL-CT-26`). Alle registrierten Policy-Fälle laufen am Double und am
Modell. Ein Katalogfall prüft die wiederholte Modelllöschung, die Mandantentrennung, den Schutz der höchsten Sequenz
und die erneute Einreichung mit Erstellerunterschrift vor der Freigabe.
· seit slice-375

Die Fälle der Wegsuche prüfen den Anfang bei vorgeschlagenen Beziehungen, überspringbare Schritte und die
Aufwandsbuchung je Durchlauf. Die Modellprüfung meldet den Ansatz für Regel- und Zielpfad unabhängig voneinander.
Sie prüft den Ansatz auch bei Fehlern an
`repeat` und an unbekannten Feldern im selben Schritt. · seit slice-377

`blf-policy` prüft die Quellen `principal.principalId`, `principal.principalType` und `principal.systemRoles` einer
Bedingung in der Entscheidung, im Prüffall und im Vergleich eigener Vorteile. `ModellSystemrolleTest` in `blf-testing`
beobachtet am Autorisierungsschritt, dass eine entzogene Systemrolle bei der nächsten Entscheidung nicht mehr gilt.
· seit slice-366

`blf-policy` prüft Entscheidung und Prüfung auf Vorteile über eine Lesesicht mit Zeilen eines anderen Mandanten:
Beziehungen, Subjekt, Ressource, Ziel, Identitäten und Objekte der Änderung, auch hinter vollen Seiten fremder Zeilen.
Vertragswidrige Antworten, ein gelesenes Objekt, das hinter einer Beziehung fehlt, die Zeitgrenze der Sicht, der
Vergleich von Pseudonymen im Prüffall und die Logeinträge gehören dazu. · seit slice-762

## Testbindung der Eingabebytegrenze

Die Engine-Fälle prüfen eingestellte Grenzen pro Regel und Prozessschritt, Pfade, Laufzeit, Warnungen beim Laden
und die Weitergabe in die Vorschau. Die Katalogfälle prüfen die Tiefe bei Übergabe und Aktivierung. Die Policy-Fälle
prüfen Modellbedingungen mit der eingestellten Wertgrenze und den Ausfall der Vorschau bei Zeitüberschreitung.

Der Engine-Unit-Fall prüft am vorbereiteten Pfadbild die Auswertung bei der regulären Standardgrenze
und den Fehler mit der benannten Bytegrenze unmittelbar darüber. Die Vorstufe liefert die Bytezahl des Pfadbilds.

## Testbindung der Neuberechnung

Der Testquellsatz von `blf-engine` prüft das Lesen der Änderungsursachen, mandantengetrennte Regelstände,
Lifecycle-Koordination sowie Bindungen, Fäden und die angeforderte Leerlaufdauer des Workers bis zur Nanosekunde.
Er prüft, dass die Übernahme an zurückgestellten letzten Leases vorbei fällige Nachfolger übernimmt, die Restmeldung
danach und bei einem Mandanten, der nach der Gruppe ruht, sowie die Rechtezählersperre der Restprobe. Die Gruppe
bleibt bei jeder Zusammensetzung des Fensters einer Runde bei der Übernahmegrenze; ein am Schreiben gescheiterter
erschöpfter Auftrag zählt nicht zu ihr. Der Vertragsfall zu `due` nach eigener Änderung läuft gegen das Double des
Testkits.
Der Testquellsatz von `blf-testing` prüft Claim, die Restmeldung für fällige Aufträge im Aufrufbereich,
ausbleibende Objektschreibvorgänge bei gleicher Berechnung sowie die Materialisierung und Fortsetzung der
Aktivierungsarbeit mit den gebundenen Speichern des Testkits.
Dort prüfen die Engine-Fälle am Broker-Eingang Rollenbindung und Arbeitsaufnahme, Frist und Prüfwert,
erklärte Verbraucher und die Auftragsanlage mit Quittung nach dem Commit. Der Vertragsfall zum Prüfwert läuft über
den Broker im Speicher gegen die Umsetzung des Eingangs. Die Szenarien von `ProcessStepPort` und
`ProcessInstanceQueryPort` laufen gegen den Prozesskern und seine Lesesicht.

Der Engine-Fall zum bestehenden Neuberechnungsvermerk prüft bei neu geschriebenen Eingaben den Fehlercode
`POLICY_UNAVAILABLE` und ausbleibende Änderungen am Vermerk. Bei `Allow` liefert dieselbe Berechnung den
neuen Wert und entfernt den Vermerk mit seiner gespeicherten Version.
`RecalculationUnknownRejectionTest` vergleicht im Testkit `ACCESS_DENIED` mit `POLICY_UNAVAILABLE` am Läufer.
Nach jeder Abweisung prüft er den gespeicherten Auftrag samt Versuchszähler und die ausbleibende Fachwirkung
mit und ohne Vermerk. Nach erneuter Fälligkeit durch den Test und Freigabe prüft er den neuen Wert ohne
Vermerk und bei vollständig neu geschriebener Eingabe das Ende des Vermerks.
`RecalculationRightCheckTest` zählt bei zwei Vermerken die Urheber des jeweils anderen.

Die regulären Runner-Fälle beobachten Standard-Lease, Wiederholungstermine, Backoff und das Ende nach
acht Versuchen. Ein delegierender Testport meldet Lease-CAS bei Übernahme, Abschluss und Fehler als
abgewiesen. Die Suite prüft den verworfenen Ausgang und die Rücknahme vorgemerkter Objekt- und Outbox-Schritte.

`blf-catalog` prüft die Abweisung direkter und transitiver Regelzyklen und den Erhalt der aktiven Stände.
`blf-engine` prüft die Neuberechnung allein bei Änderung eines gelesenen Attributs.
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)

## Testbindung des Katalogschutzes

Die Prozesskernfälle beobachten vor der fachlichen Schrittwirkung nach Rechtezähler und Mandantensatz
die geteilte Katalogeintragssperre des gebundenen Pakets, bei Befehlen nach dem Befehlsschlüssel.

## Testbindung der Prozessabbruchliste
Die Speicherkomposition prüft den kontinuierlichen Wirkbeginn, verspätete Ereignisse und die neue
Einführung einer beendeten Definition. Abbruchgruppen behalten den jeweils maßgeblichen Aktivator,
ruhen im gesperrten Mandanten und liefern die dauerhafte CANCEL-Vormerkung beim Wiederanlauf aus.
Die Ereignisprobe beobachtet Ledger-Entfernung vor Korrelation und Instanz und die Dublette ohne Aufbereitung.
Der Brokerträger beobachtet dieselbe Transaktion beim ersten SHARED-Erwerb, der tatsächlichen Trace-Lesung
und dem erneuten SHARED im Prozesskern.
Die Installerprobe hält die JDBC-Transaktionsgrenze, DDL-Abweisung und die ursprüngliche Rollback-Ausnahme fest.
Die Gruppenprobe beobachtet `more` an der letzten tatsächlich zu bearbeitenden Instanz. Sequenzmetadatenfälle
prüfen die exakte Zuordnung und den Abbruch ohne Inhalt. Die Fehlerpfade beobachten unveränderte Instanzen vor
Übernahme, Retry und Abschluss übernommener Versuche, echte Ladeaudits sowie ausstehende Gruppenarbeit und
verhinderte Ereignis- und Timerfortsetzungen bei ungeklärter Sequenz.

`blf-model-tests` liest fehlende, leere und gefüllte `processAborts` auch ohne neue Definition.
Die Formfälle prüfen Liste, Eintrag, Kennung und unbekanntes Feld mit Fehlerpfad. Die Modellfälle prüfen die
örtlichen Relationen für Teilnahme, historische Kennung, Sequenz, Wirkbeginne, Markierungsursprung und
Startzeitpunkt. Der Katalogfall beobachtet die gebundene Publikation bei seitenweisem Lesen der State-Zeilen.
Der neutrale Installerfall prüft die geschlossene Form der abgeleiteten Create-Anweisungen.

## Testbindung der Katalognachweise

Ein Katalogfall beobachtet den Teilnehmeraufruf nach regulärer Freigabe mit einer unterscheidbaren Uhr,
Aktivator und Urhebermenge, entfernt eine Definition und führt ihre Abbruchangabe in einem Folgestand.
Eine nie aktivierte Definition führt zum auditierten Fehler und erreicht den Teilnehmer nicht.

Die Prozessdefinition einer zweiten regulären Paketfreigabe wird bei doppelter aktiver Kennung abgewiesen
und auditiert. Nach Abwahl der Definition im ersten Paket kann der Stand des zweiten aktiviert werden.

Die Katalogfälle beobachten den Status beider Paketstände vor und nach ihrer Aktivierung anhand
von Paketkennung, Version und Digest. Die Snapshot-Fälle prüfen vollständige Kompatibilitätsberichte
und erhaltene Versionen und kanonische Bytes beider Eingaben. · seit slice-470

`RegelpaketAbloesungTest` aktiviert einen späteren Stand, während der aktive nicht lädt, und hält Zustände, Aufträge
und Auditfolge fest: je Ursache des Nichtladens, bei ladendem Stand, bei fehlerhaftem neuen Stand, bei Abweisung und
Wiederholung und bei nicht ladendem anderen Paket. Die Neuberechnung läuft danach bis ohne Rest.
`RegelpaketAbloesungAbbruchTest` prüft, welcher frühere Stand einen Prozessabbruch belegt.
`RegelpaketAbloesungAusnahmenTest` stört das Lesen der Stände und Schlüssel und den Zugang zu den Aufträgen; keine
dieser Ausnahmen gilt als nicht ladender Stand. Weist ein Auftrag oder der fehlende Zugang die Ablösung ab, steht das
Ereignis zum nicht ladenden Stand trotzdem in der Kette. Der Prozesskern der Fälle ist Teilnehmer der Aktivierung und
führt keinen Prozessschritt aus. · seit slice-829

## Testbindung der Schema- und Pseudonymformate

Die Unit-Tests für Snapshot und Schema vergleichen beide SHA-256-Werte mit separat gebildeten Sollwerten
über ihre jeweiligen kanonischen Bytes. Der Schema-Unit-Test prüft beide Pseudonymisierungsmodi und
die begrenzte Formspalte in der ausgegebenen Schemadatei. Der Pseudonymtest vergleicht die vollständige
reguläre `D1`-Form am zulässigen Längenrand. Die Schemafälle prüfen die führende Mandantenspalte in Indizes
und Fremdschlüsseln, die Indexart des Quellenformats und die geschlossene Constraint-Liste. Am typisierten
Schema prüfen sie Spaltenreihenfolge und Typen des Gleichheitsindex sowie die Spalte des erzeugten ENUM-CHECKs.

## Testbindung pseudonymisierter Attribute in Ausdrücken

`blf-rules` prüft die Verwendung pseudonymisierter Attribute in Bedingungen, berechneten Attributen und Befehlsfeldern
für beide Arten der Pseudonymisierung: die zulässigen Formen, je Operation der Regelsprache mit einem Textargument jede
Argumentstelle und die Meldung mit dem Ausdruckspfad. Eine Operation ohne Einordnung im Test lässt ihn scheitern.
`blf-catalog` prüft die Abweisung bei Übergabe und Aktivierung neben einem aktiven Vorgänger samt Audit, `blf-engine`
das Laden eines gespeicherten unzulässigen Stands (`SPEC-238` Nr. 1, `SPEC-041` d)). · seit slice-614

Der Vergleich über Relationspfade wird in der Berechnung auf denselben Typ und dasselbe Attribut begrenzt.
`ProtectedCalculationTest` prüft die Lektüre je Version und Wert, die gemeinsamen Schlüssel, Abbrüche,
Grenzen und die Wirkung beim Neustart. Das JDBC-Doppel prüft die Verdrahtung der Sicht und den Auftrag mit und ohne
Modell. · seit slice-615

## Testbindung der Validierungsregeln

`PseudonymizedAttributeUseTest` prüft die erlaubten Einzelpfade in `REJECT` mit beiden Arten der Pseudonymisierung
und die Abweisung anderer Verwendungen mit Regel und Ausdruckspfad (`SPEC-238` Nr. 1).
`ProtectedValidationTest` prüft die gespeicherten Werte, den gemeinsamen Leseweg bei ruhender Beziehung, den Ausfall
der Quelle, die öffentliche Löschung einer Beziehung und die Reihenfolge der Fehler in den Prozessbefehlen.
An einem Objekt- und einem Relationsbefehl stammt die Person mit eigenem Vorteil allein aus der Schutzlage.
Die Abweisung des Wächters geht dem Ausfall der Formenquelle vor. Ohne Wächter geht der Ausfall dem Vorteil vor,
der eigene Vorteil dem Auswertungsfehler. Mit einem anderen Urheber der Schutzlage bleibt der Auswertungsfehler.
`ProtectedValidationWriteTest` vergleicht neue Formen bei der Anlage und Änderung eines Objekts am Port und am
Prozessbefehl. `ProcessValidationStepTest` prüft die Sicht beider Kandidaten und den Rückgriff am Prozesskern.
`GeschuetzteBerechnungTest` bindet Validierungen mit und ohne Modell und prüft lesbare, vernichtete und tokenisierte
Werte am Handler der gebauten Komposition.

`blf-model-tests` und `blf-rules` prüfen Form, Typen und Lesewege einer Regel `REJECT`, `blf-catalog` ihre Übergabe und
Aktivierung. `blf-engine` prüft die Auswertung am geladenen Stand mit und ohne ruhende Beziehungen, die Reihenfolge der
Abweisungen und die Auditangaben je Auswertung (`SPEC-461` Nr. 3, `SPEC-340` Nr. 3 d)).
Am Objektport prüft `blf-engine` den vorgesehenen Stand mit neuen, entfernten und ersetzten Beziehungen, die Stelle
zwischen Eindeutigkeit, `MutationGuard` und der Prüfung auf eigene Vorteile, den unveränderten Bestand nach einer
Abweisung und `evaluations` je Ereignis samt Berechtigungsmodell (`SPEC-440` Nr. 5 i) bis k), `SPEC-123`).
Laufen beide Durchläufe mit und ohne ruhende Beziehungen, steht je Regel ein Eintrag im Audit.
`open-iam-identity` prüft, dass die Ruhenssicht vor dem Schreiben genau die Beziehungen nennt, für die der Teilnehmer
danach einen Ruheeintrag schreibt, und den Lebenszyklus je Aufruf und Identität höchstens einmal liest (`SPEC-341`
Nr. 1 f)).
`blf-security` prüft den Modellstand einer verneinten Frage. · seit slice-302
An den Objekt- und Relationsbefehlen eines Prozesses prüft `blf-engine` die Auswertung am vorgesehenen Stand, die Stelle
nach eigenem Vorteil und Eindeutigkeit, Befehle ohne Wirkung, Auswertungs- und Ladefehler, die Auditangaben und die
Abweisung ohne gebundene Validierungen. Die Urheber jedes gelesenen Stands gehen in Rechtevergleich und Wirkung ein,
auch hinter leeren und ruhenden Beziehungen, an jedem Schritt und Ziel eines Pfads, für jede Validierung, vor einem
gescheiterten Pfad und bei einer Änderung während der Vorbereitung. `blf-testing` prüft mit dem Prozesskern
Versuch, Rückgriff auf den Stand des Ereignisses, `FAILED` und die Aufzeichnung des Befehls (`SPEC-461`
Nr. 3, `SPEC-401` Nr. 3 b), e) und Nr. 4 d), `SPEC-402` Nr. 7). · seit slice-696

## Testbindung deklarierter Ereignisse

`DeclaredEventCyclesTest` verfolgt den Objekttyp über offene Auslöser bis zum schließenden Sendeschritt.
Die Prüfung lässt wartende Schritte und Objektänderungen durch Befehle zu. `RulePackageCatalogTest` belegt die
Übergabe ohne Teilnehmer, die Trennung der Mandanten und die Ablösung des eigenen Stands.
`ProcessEmitEventTest` prüft die Rücknahme der hörenden Instanzen bei einem Fehler nach dem Anhängen.
Er beginnt mit und ohne Objekt, an der Zeitgrenze und nach erneuter Zustellung.
Nach der Löschung bleibt die Objektkennung bis zum ersten Leseversuch erhalten. Ein fremder Typfilter schließt eine
Definition aus. Drei Zeitpunkte vor, am und nach dem Wirkbeginn erreichen den Brokerweg je zweimal.
Für unlesbare Inhalte prüfen `ProcessEmitEventTest` und `ProcessBrokerIntakeTest` die Rücknahme beim
Schreiben sowie die Quittung und den Abweisungszähler des Brokereingangs.

`EmitEventStepTest` liest den Schritt `EMIT_EVENT` mit und ohne Deklarationen und weist Typ, Feld und Sprung mit Pfad
ab; `DeklarierteEreignistypenTest` weist unzulässige, doppelte und vergebene Namen beim Bau ab.
`EmitEventCreationPathTest` hält die Anlage hinter ihm am Ziel eines `BRANCH` fern. `ProcessEmitEventTest` führt den
Kern über den Speichern des Testkits mit `OutboxEventWriter` aus: Umschlag und Zeitpunkt des Schritts, Urheber auch
über mehrere `BRANCH`, Rücknahme bei Fehler und gescheitertem Commit, verlorene Bestätigung, abgelaufene und neu
vergebene Lease, Versuche, gesperrter Mandant, Abbruch und die Übernahme nach dem Absturz im letzten Versuch.
`ProcessUndeterminedAttributeTest` hält einen Entzug hinter einem nicht ausgeführten Ereignis zurück und führt den am
`next` eines ausgeführten aus; `ProcessWegwechselTest` erreicht den Schritt nach einem Wegwechsel erneut.
`EmittedEventWaitingTest` führt danach `EVENT_PROCESSING` aus: Zwei wartende Instanzen einer Korrelation und die
Instanz, die auf ihr eigenes Ereignis wartet, laufen je einmal weiter; die eines anderen Mandanten und nach einem
Fehler hinter dem Anhängen bleiben ohne Vormerkung. · seit slice-296

## Verarbeitung der Ereignisse nach dem Commit

`EventProcessingTest` in `blf-testing` fährt `EVENT_PROCESSING` ohne Messaging-Adapter mit dem Prozesskern an den
In-Memory-Speichern: Der Schreiber legt Instanzen an, die Verarbeitung setzt wartende in der Transaktion fort, die
`handledAt` setzt. Die Fälle decken eine wartende und eine noch nicht wartende Instanz, ein Ereignis ohne wartende
Instanz, die Arbeit ohne Prozesskern, den gesperrten und den zur Löschung vorgemerkten Mandanten, das eigene Ereignis
eines Befehls mit und ohne Standwahl, das auslösende und ein älteres Ereignis, den festgelegten Abbruch, den
Altbestand in Gruppen und eine scheiternde Zeile mit Backoff und Ladeaudit. `RecalculationWorkerTest` und
`KompositionsStartTest` prüfen den Aufruf im Worker und die Bindung an den Betriebszustand. · seit slice-735

## Testbindung der Prozessausführung

Bei einem Auswertungsfehler prüft der Lauf die Wahl unter der Objektsperre, den Entzug und den Fall, dass auch
der Ereignisstand scheitert. Er prüft das Auslassen ohne Anwendung, die Reihenfolge der Abweisungen und der
Vorteileprüfung, die Zählung beim Schreibfehler und den Schutz vor einer späteren Zuweisung nach dem alten Wert.
Bei einer Relationsänderung bleibt der abgewiesene Befehl im gewöhnlichen Fehlerpfad. Unter ObjectChanged.v2
prüft der Lauf auch die fehlende Ereignisversion und das einschränkende UPDATE_OBJECT als einzigen Folgeschritt.
Bei ausgeschlossenen Fehlern, einem Konflikt beim Schreiben und fehlendem Entzug vergleicht der Lauf den
tatsächlich vorbereiteten Wert von O und N bei Änderungen durch die betroffene Person und durch einen Dritten.
Nach einer Kollision bleibt die Änderung von Hand an einem anderen Objekt erhalten, auch bei geschützten Feldern.
Bei der Anlage eines Objekts, einer Beziehung oder einer Zuweisung weist der gestellte Handler nur den Wert von N ab.
Bei einer offenen ausgelassenen Position zählt der bestehende Entzug im Zweifel auch am Regelschritt.
Das gilt auch bei gescheiterter Auswertung auf dem gesperrten Stand.
Die Gegenfälle prüfen das Fehlen der Zuweisung, die Wirkung hinter dem Warten und die fehlende Liste
einer früheren Instanz bei der nächsten Wahl. Nach einem Auswertungsfehler zählen auch die Urheber einer
nur auf dem gesperrten Stand erreichten Regel und einer später überschriebenen Fremdänderung.
Bei der abgewiesenen Ersetzung vor dem Entzug prüft der Lauf das zusätzliche Audit des eigenen Vorteils.
Er unterscheidet die Abweisung von einem Auswertungsfehler der Ersetzung und dem Scheitern eines
Rollen- oder Beziehungsentzugs vor einem weiteren Entzug. Nach einer ausgelassenen Pflichtangabe
zählt der erfolglose Entzug einen Versuch mit dem Fehler des gesperrten Stands. Die Auswahl der
nächsten Regel hängt bei Erfolg und Fehler von ihren Eingaben und den gelaufenen Weichen ab.
Nach einer Fremdnennung der ausgelassenen Eingabe endet die Sperre, bei der Änderung eines
anderen Felds bleibt sie bestehen. Ein bereits abgeschlossener Befehl sperrt eine unabhängige
Regel nicht. Die Vorschau endet vor der Regel hinter einem neuen Warteziel. Das gilt auch
für die nachträgliche Prüfung einer Eigenschreibung ohne Liste auf beiden damaligen Eingängen.
Die Vorbereitung einer Ersetzung meldet für dasselbe Ergebnis APPLIED, ob die
bisherige Beziehung besteht. Die Instanz liest die Kennzeichen für Rückwechsel und Auslassen wieder ein.
Die Auditfälle prüfen den Fehlercode, das Auslassen, die bisherige Prüfsumme und den Anschluss an die Kette.

`blf-process` prüft für beide Adapterbindungen die regulären Aufrufe eines vollständigen Worker-Durchlaufs.
`blf-testing` bindet den Kern an seine In-Memory-Speicher für Fälligkeit, Lease, Wiederanlauf sowie Wake und Cancel
mit beobachteter Referenz und Quittung. Die Prozesslesesicht hält den Rechtezähler unverändert. Die Schrittauswertung
bindet Paketkennung und Version und hält die Schreibmenge der Aufrufertransaktion unverändert.
Bei gleicher gespeicherter Pseudonymform prüft der Kern den Feldbeleg anhand der deklarierten Schreibposition.
Die Fälle decken Bestandsbefehle mit APPLIED oder NO_EFFECT und eine vom Schreiben unberührte Position ab.
Bei einer fremden Prozessschreibung mit identischer Form trennt die gebundene Definition das geschriebene Feld vom
unberührten Nachbarn. Der Test prüft die Fremdherkunft sowie die Rückwechselgrenze. Der Writer prüft APPLIED und
NO_EFFECT an derselben Objektversion mit einer gespeicherten Testform.

Die wertgebundene Kandidatenauswertung in `blf-engine` prüft Wert, fachlich gebundene Positionsversionen und
optionale direkte Positionsbeobachtung für jeden zugelassenen Ausdruckskonstruktor. Die interne Positionsbeobachtung
prüft die tatsächlichen direkten Attributlesungen für jede
gebundene Ausdrucksfunktion und am regulär geladenen neutralen Prozessstand. Die Fälle vergleichen erwartete
Positionsfolge und Versionsbezug je Regel und Feld, unveränderte Ergebnisse, Fehler und Auswertungsaufwände
mit und ohne Beobachtung. Technische Größenlesungen erzeugen keinen Positionsbeleg. Der Snapshot bleibt im
Aufruf und trägt keine neue Aussage über die vollständige Herkunft einer festgeschriebenen Wirkung.

Das Testkit bindet die reale Engine mit dem ergänzenden Kandidatenvertrag an die vom Prozesskern verwendete
Aufrufoperation und prüft je Regel oder Befehlsfeld die einmalige Auswertung, ihr reguläres Ergebnis und die
Positionsbeobachtung mit lokalem Diagnosebefund. Die Prozess-Unit prüft bisherige Adapter, leere und abweichende
Belegformen, die abgelösten Beobachtungslisten und die Übernahme aller direkt beobachteten Positionen bis zur
bisherigen neutralen Kandidaten-Lesemenge. Ein fehlender Auswertungsaufruf oder ein weitergehendes Ausdrucksprofil
liefert keinen bestätigten Gesamtbefund. Die Beobachtung verändert keine Schutzentscheidung.

## Testbindung der Abhängigkeitsanalyse

Der Test in `blf-engine` prüft die Auswahl der Regelstände, Zugriffsreihenfolge, Lesewege und Schreibziele sowie
Policy- und Speicherausfall. Die Referenzanwendung reicht allein die Analyse von `BLR-SC-09` an die Engine durch.
Die unbedingte Aktion der Testwelt ist dort eine konstante Entscheidung mit derselben leeren Lese- und Schreibmenge.
Die Paketaktivierung mit einer Aktion prüft der Fall nicht.

## Testbindung fehlender und nicht typprüfbarer Regelstände

`blf-engine` prüft die Objektanlage mit demselben aktiven Regelstand vor und nach einem Typwechsel.
Der unverträgliche Typ ergibt `RULE_SNAPSHOT_UNAVAILABLE`. Objektbestand, Historie, Outbox, Befehlsbuch
und Nachberechnungsaufträge sind nach dem Fehler unverändert.
`blf-testing` prüft denselben Fehler bei fehlender gebundener Version und weiterhin aktivem Nachfolgestand.
Die ausstehenden Schreiboperationen der Aufrufertransaktion bleiben unverändert (`SPEC-030`).

## Testbindung von Objektmutation und IAM-Zugriffssicht

Der Objektport im Testquellsatz von `blf-testing` bindet die führende Wurzelanlage, die Relationsplanung und
den Pseudonymvergleich an die beobachteten Speicherports. Die IAM-Tests verwenden die gebundenen Doubles
für Zählerschreibung, Teilnehmer und Quellschutz in `open-iam-identity` sowie für Rollendaten, Verantwortung
und vorgemerkte Zugriffe in `open-iam-access`.

Der Engine-Objektport meldet im Test bei verbleibenden gewöhnlichen Referenzen `OBJECT_REFERENCED`. Werte,
Versionen und Relationen bleiben im lokalen Testspeicher erhalten. Der Fall prüft auch das Ausbleiben
erfolgreicher Löschwirkungen in Audit und Outbox. Nach Entfernen der letzten Referenz prüft der erfolgreiche
Löschfall das fehlende Ziel und die erhaltenen Referenzierer sowie das ausgeführte Audit `OBJECT_DELETE`
und das löschende `ObjectChanged.v2`.

Ein Objektversionsfall beobachtet die Berechtigungsfrage vor dem Konflikt einer veralteten Version.
Er vergleicht Objektbestand, Historie, Befehle, Beteiligungen und die Fachwerte der Outbox. · seit slice-471

## Testbindung des PostgreSQL-RecordStore

Der Unit-Quellsatz von `blf-persistence-postgresql` beobachtet an der internen SQL-Naht die Mandantenbindung,
Schlüssel- und Vergleichsprädikate, Seitengrenzen und die Zuordnung der Schreibfehler. Für erneut gelesene Sperrseiten
prüft ein Savepoint-Modell die gelieferte Reihenfolge und die Menge der gehaltenen Advisory-Schlüssel. Der Quellsatz
liest deklarierte Spaltenformen und kompatible Katalogformen bestehender Tabellen aus gestellten Rohmetadaten.
Die Unit-Fälle zur Abbildung registrierter Objektwerte prüfen kanonische Dezimalwerte in Listen und geordnete Text- und
Ganzzahllisten in Spalte und Historie.
PostgreSQL-Constraint- und Sperrwirkung gehören zum gebundenen Integrationslauf.

Unit-Fälle prüfen den einzelnen Relationsfund, die Katalogbindung der historischen Relationsform und deren
tabellenübergreifendes Löschlimit. Typisierte Sperrschlüssel unterscheiden Wahrheitswert und Kalendertag.
Schemafälle prüfen Primär- und Fremdschlüsselformen. Weitere Fälle lesen unbestimmte Historienwerte und
migrierte Urhebertexte, prüfen exakte Audit-Gap-Grenzen und die leere Policy-Lesesicht ohne gültige Typbindung.

Das Löschbudget der deklarierten Tabellen läuft über eine Löschnaht je Tabelle: Restbudget, Reihenfolge, Summe und
Halt bei ausgeschöpftem Budget. Zu den Formen je Wert halten Fälle die gebundene Anweisung des Objektspeichers, den
Filter der Pseudonymisierung auf lesbare Schlüssel samt Ausfall und Frist sowie das Durchreichen in Vorher- und
Nachherbild einer Mutation. · seit slice-631
Die Policy-Lesesicht liest Objektseiten, Zahl und Seiten der Relationen beider
Richtungen mit dem Kennzeichen ruhend über die Satznaht. Die nicht umgesetzten Operationen des Objektspeichers öffnen
erst den Zugriff und scheitern dann. Outbox-Speicher, Sperrschlüssel, Sperrliste des Mandantensatzes und Geltungsraum
von Mandantenliste und Audit-Kette haben eigene Fälle. Die JDBC-Klassen aus `tools/repo/coverage/jdbc-ausnahmen.tsv`
trägt der Integrationslauf.

## Testbindung registrierter PostgreSQL-Objekte

Die Fälle des PostgreSQL-Adapters prüfen Mandantenbindung, Seitengrenze, Versionsbedingungen,
Historie und beide Formtabellen (geltender Stand und je Wert) des registrierten Objektspeichers an gebundenen
Aufträgen; der Schemafall hält die Ableitung der Formtabelle der Werte. Die Wertfälle
prüfen die vom Snapshot bestimmte Spaltenzuordnung, SQL-NULL und die kanonischen Formen von Text
und Dezimallisten. Die Adapter-Integration hält die tatsächliche Abfrage- und Schemawirkung.

## Testbindung des PostgreSQL-Befehlsspeichers

Die Unit-Fälle prüfen Aufruferschlüssel, Sperrauftrag, vollständige Aufzeichnung und Digest-Entzug. Die Bereinigung
prüft Zeitgrenze, Limit und Löschanzahl.
Die Adapter-Integration prüft die tatsächliche Auswahl und Reihenfolge der gelöschten Aufzeichnungen.

## Testbindung der PostgreSQL-Seiten und des Löschprotokolls

Die Unit-Fälle für Objekt- und Relationsseiten prüfen Cursor, Limit und Rückgabeform an der SQL-Naht.
Die Schreibfälle prüfen Versionsvergleich, Historienaufträge, Constraint-Zuordnung und verbleibendes Löschlimit.
Die Argumentfälle prüfen die Abweisung abweichender Mandantenzuordnung vor dem ersten Speicherauftrag.
Die Fälle des Löschprotokolls prüfen den fachlichen Schlüssel bei Aufzeichnung und Bestätigung sowie Limit und
Zeitpunkte ausstehender Einträge. Die Adapter-Integration prüft die tatsächliche Abfrage und Wirkung der Bestätigung.

## Testbindung der Neuberechnungsaufträge in PostgreSQL

Die Unit-Fälle prüfen Auftrags- und Ursachenschlüssel, gültige Wiederholung, Konflikt, Lease-Versionsvergleich,
Zeitpräzision sowie Zustands- und Seitenparameter an der SQL-Naht.
Die Fälle für Aktivierung und offene Urheber prüfen Aktivierungsversion, Eingabeschlüssel, Anheften und Abschluss. Die
Relationsbefehle lesen die kumulierte Kantenursache nach regulärer Anlage, Wiederholung und Gleichwertwirkung.
Die Ruheeintragsfälle beobachten Anlage, Erneuerung und Entfernung mit unterscheidbaren Ursachen sowie dem
jeweiligen gespeicherten Zustand. Die Objektanlage prüft die exakte Menge der ersten Positionsurheber.
Die Zuweisungsfälle beobachten die Vereinigung der Personen- und Zuweisungsstände bei wirksamer Handlung
und Gleichwertwirkung sowie den Zeitpunkt der Anwendung gegenüber der reinen Vorbereitung. Die gebundene
Speicherkomposition liest die fortgeschriebene Zuweisungslage nach Commit bei unverändertem Fachzustand. Beim
verifizierten Konto beobachtet der reguläre Auftragspfad die ersten Positionsursachen, weitere Urheber bei
Wertänderung und bei gleichwertiger Verifikation nach Commit sowie unveränderte gespeicherte Positionsmengen
bei reiner Verifikation ohne externe Kennung. Die benannte Objektänderung hält die gespeicherte
Wertform, vergleicht den gesperrten Stand und vereinigt allein geschriebene Positionen. Gleichwertige Berechnungen
und Objektbefehle lesen ihre fortgeschriebenen Urheber ohne weitere Version. Die Relationspfadberechnung beobachtet
die vollständigen Eingabemengen je Ausgabe, einschließlich einer leeren Kantenmenge und des nicht gewählten
Ausdruckszweigs, nach neuer Wertversion und nach gleichwertiger Mehrfachberechnung.
Der Abschluss bei fortbestehendem Vermerk beobachtet dessen unveränderte Urheberposition neben dem geschriebenen
anderen Ergebnis und seinem REJECTED-Audit.
Die Standträger-Unitfälle beobachten die gebundenen JDBC-Aufträge einschließlich Kennung, Ersatzmenge,
Vereinigung, Einrichtung, Wiederkehr und Restlimit. Die Referenz-Planfälle lesen das tatsächliche neutrale
Modell- und historische Legacy-Schema und beobachten gebundene Katalogabfragen, Positionsnamen und DDL-Digest.
Der Löschbudget-Fall beobachtet die Weitergabe des Restlimits nach jedem Teilergebnis.
Vermerkfälle prüfen Anlage, Versionsvergleich, Seitenanker und die Lesegeltung skalarer und portabler Ausgangswerte.
Die Markerfälle beobachten den Mandanten bei der Bindung, den Schlüssel der Lese- und Schreibaufträge,
die Attributfolgen und den Konflikt bei unvollständiger Fortschreibung. Die Bindungsabweisung lässt den Mitschnitt leer.
Die direkten Codec-Fälle lesen skalare Altformen und prüfen portable Typen, Dezimalgleichheit, Unicode und
die Abweisung ungültiger oder unbestimmter Ausgangswerte.
Die Zählerfälle beobachten am gebundenen Zugriff Rechte- und Paketschlüssel, Sperrmodus,
Vorzustand, Schreibauftrag und Rückgabestand. Die Tilgungsfälle prüfen Restlimit und Anzahl;
die PostgreSQL-Einheit trägt tatsächliche Sperr- und Löschwirkung.
Die Sitzungsfälle beobachten Sperrerwerb, Rücknahme, Autocommit und Freigabe am gebundenen Zugriff.
Sie prüfen die Identität des Primärfehlers und die Zuordnung unterdrückter Folgefehler.
Zu einem Objekt der Einrichtung lesen Fälle Relationsart und Attribut einer späteren Schemaversion: Beide beginnen ohne
`unknown`, und eine Instanz, die sie über eine Relation liest, wirkt. Nennt der Einrichtungssatz das Element, wird
der Befehl mit `CAUSES_MISSING` abgewiesen.

## Testbindung der PostgreSQL-Outbox

Die Unit-Fälle beobachten die Wahl des Zugriffs für die erste unversandte Seite, ihre Fortsetzung, die
unbehandelte Seite und die Einzelspur. Sie prüfen Mandant, Fortsetzungsposition und Seitenlimit an der
Lesenaht. Fehlende Ursprünge lassen den Cursor weiterlaufen. Die Projektion übernimmt Text- und JSONB-Ursprünge,
Zeilen- und JSON-Header, Base64URL und bytea sowie Restnanosekunden. Die Einzelspur liefert die erhaltenen Werte ohne
Nutzinhalt oder `null`, wenn die Zeile fehlt. Die native PostgreSQL-Einheit trägt Keyset-Ordnung, Spaltenformen und
Aufbewahrung nach dem Versand.

Für Markierungen prüfen die Unit-Fälle Transaktion, Mandant, Kennung, volle Zeit und den Rückgabewert bei
null oder einer geänderten Zeile. Die Löschfälle prüfen die übergebenen Grenzen und die tatsächliche Anzahl.
Ein nichtpositives Löschlimit endet nach der Transaktionsbindung vor der Anweisung; eine eigene Testklasse hält das
und das Limit eins an jeder löschenden Operation der Speicher. Die native
PostgreSQL-Einheit trägt die Wirkung der Markierungen, die Fristgrenze, das Löschbudget und die Rücknahme.

## Audit und Autorisierung in blf-security

Formatvektoren prüfen benachbarte Long-Folgenummern in den Prüfpunktbytes. Die Fälle am Audit-Writer beobachten
die Zurückweisung des gesamten Pakets bei fremdem Geltungsraum oder ungültigen I-JSON-Werten. Ein Konstruktorfall
prüft die JSON-Werte von `governance.before` und `after`. Am Autorisierungsschritt prüfen die Fälle die Felder
des Abbruchlogs bei Fehlern aus Lesesicht und Policy sowie die Fehlercodes bei inaktiver Identität und
Provider-Ausfall mit normalem und werfendem Log-Handler.

## Testbindung des PostgreSQL-Audits

Der Kopplungsfall vergleicht Core- und Testschreiber am öffentlichen Port. Er prüft die exakten Ausnahmetypen
für I-JSON-Zahl und fremde Kette sowie das Ausbleiben des ersten Aufrufs von `AuditLog.append`.
Die Unit-Fälle beobachten Kettenbindung, Kopfauftrag, Aufruf von `seal`, unveränderten Ereigniswert und
die Reihenfolge von Ereignis- und Kopfauftrag. Kanonische Ergänzungen und der Zeitwert liegen im typisierten
Schreibauftrag. Kopfsperre, SQL-Bindung und Rückrollen trägt die PostgreSQL-Einheit.
Die Audit-Lesefälle beobachten die gebundenen Kopf-, Seiten-, Prüfpunkt- und Präfixaufträge. Sie unterscheiden
vollständige und unlesbare Speicherzeilen sowie den Datenzugriffsfehler.
Die Kopffälle prüfen Anlage, Lesen mit und ohne Sperre, den fehlenden Kopf und die Projektion von Sequenz,
Auditkennung und Ereignishash. Für die Installationskette prüfen sie die Bindung vor der Projektion.
Der Objektbefehl bindet die gewählten Feldbelege an die tatsächlich geänderte Version. Die Standwahl prüft die
Übernahme je Attribut, die fremde Herkunft über eine eigene Feldkopie und fehlende Belege aktiver Bestandsinstanzen.
Die Fälle zum Lesestand ändern Zielobjekt, Kante oder Urhebermenge zwischen den Auswertungen beider Kandidaten in
derselben Transaktion. Sie prüfen gleiche Werte und die vollständige Urhebermenge je verwendeter Version,
die neue Lesung im nächsten Schritt, am gespeicherten Objekt und in der Berechnung, den Fehler der ersten
Lesung und den Aufwand an der Grenze.
Die Abteilung für die Wunschrolle trägt bereits vor der Änderung durch W unbekannte Herkunft.
Nach der Änderung stehen W und die unbekannte Herkunft gemeinsam am Träger.
Der Rollenbefehl trifft auf eine vor der Bestätigung gelesene Version und auf die bestätigte. Die Prüfung
beobachtet `CAUSES_MISSING` und die reguläre Zuweisung auch bei gemeinsamer Lesung derselben Position
direkt und über den Rückpfad im selben Ausdruck. Beide Operanden tauschen für die Gegenprobe die Plätze.
Der gebundene Speicher sieht jede verwendete Version der Position einmal. Der Prozesskern berechnet einen Eintrag
von O aus den Eingaben des Objektbefehls.
An der Rolle zählen die Version und die zusätzlichen Urheber des Eintrags.
Die Gegenproben zu `PERS-CT-29` verlieren die Versionsangabe
oder geben alle Urheber als Bestätigende aus. Das Double speichert je Lage den geprüften Zeitpunkt.
Der Vertrag prüft Abbruch nach Konflikt, Bestätigende je Träger und einzeln unbekannte Attribute.
Die Gegenprobe bindet einen Adapter mit eigener Ausnahme für Programmfehler. Sie unterscheidet
eine erfolgreiche Lesung und einen Fehlercode nach Abbruch vom Ausfall der Beobachtung.
Die Ausfallproben spielen `UNAVAILABLE` und `OUTCOME_UNKNOWN` beim Öffnen, bei der Bestätigung,
an Folgeabfragen, beim Abschluss und in konkurrierenden Transaktionen ein. Sie prüfen den Bericht
auch bei fehlgeschlagenem Aufbau, ungültiger Löschgrenze und fremdem Mandanten.
Weitere Gegenproben verlegen eine Abweisung auf das Öffnen, Sperren, Vereinigen oder den Abschluss
oder tauschen die weitergegebene Ausnahme aus.
Die Bestätigung am unbestimmten Wert erhält dessen Version und Wert.
Die Fälle zur Ereignisgrundlage lesen `original_state` nach jedem Schreibschritt: Versionen, Eingaben je Lesung und
Regelschritt, Urheber und übernommene Urheber, ohne Werte. Der folgende Schritt entscheidet auf O nach dem Eintrag.
Die Wahlfälle lesen Wirkung, Herkunft und Audit bei offener Position und bei fehlendem Versionsbeleg.
Sie verfolgen mögliche Wege über Verzweigung und Timer bis zur Identität des Befehls, die Kopie ohne Wirkung
und die Folgeinstanz beim Fehlerabschluss samt Rollback.
Wegwechsel, Abweisung, Rollback und Replay schreiben keinen; ein Eintrag, der nicht zur Definition passt, macht die
Position offen. Lesungen, die nicht zu ihrem Teilausdruck passen, beenden den Schritt vor der Schreibung; ein fehlender
oder nicht nachgewiesener Regelstand lässt ihn scheitern, ohne die Position offen zu machen. Die Engine-Fälle halten die
Lesungen je Teilausdruck und die erneute Auswertung auf ihnen, auch bei fehlendem Pfad und fremdem Mandanten.

Die Unit-Fälle zur Versionsherkunft beobachten Bereich, einmalige Ergänzung des Schreibnachweises und
Feldzuordnung im Codec.
Die Tresorfälle beobachten Kontext, Suchschlüssel und Bytewerte an gebundenen Aufträgen sowie die Ausgänge
bei Fund, Fehlen, Duplikat und begrenzter Tilgung. Die gebundene Lesung geht als eigener Auftrag weiter.
Die Texte der Einrichtung und des Nachtrags setzen dieselbe Funktion ein und prüfen die Rollen gleich. · seit slice-317

## Abgewiesene Löschung am Objektport

`ObjectPortViolationTest` verlangt am Speicher-Double für eine lesbare Quelle, eine verborgene Quelle
und beide gemeinsam jeweils `OBJECT_REFERENCED` als Code und als vollständige Meldung. Gibt das Double
gezielt die lesbare, die verborgene oder beide Kennungen aus, schlägt jeweils genau `OCP-SC-07` fehl.

## Geschützte Werte am Objektport

`ObjectPseudonymWriteTest`, `ObjectTokenWriteTest` und `ObjectPseudonymFailureTest` in `blf-testing` fahren den Kern mit
der Formbildung aus `blf-security` gegen den Speicher im Arbeitsspeicher: Formen und Eindeutigkeit nach einem
Schlüsselwechsel, Zahl der Tresorverweise je Version, Reihenfolge der Sperren, Wettbewerb um Siegelzeile und
Suchschlüssel samt Zählung der Wiederholungen und Ausfälle ohne Teilzustand. `PseudonymWriteFormsTest` hält einen
Datenbankfehler an der Siegelzeile unverändert. · seit slice-317

`ObjectPseudonymGuardTest` in `blf-testing` bindet in derselben Welt einen Wächter: Seine Abweisung lässt Objekte,
Tresoreinträge, Verweise und Siegelzeile unverändert, gibt beide Sperren vor dem Audit frei und geht der Eindeutigkeit
und einem Ausfall beim Schreiben der Formen vor. Lässt sich eine Form nicht bilden, endet der Befehl ohne Aufruf des
Wächters. Welche Form er sieht, prüfen `OCP-SC-20` und `OCP-SC-21`, am Kern in `ObjectPortKernelContractTest`. Die
Klasse prüft sie dazu bei einer Wiederholung nach `CONFLICT`, bei der Anlage durch ein führendes Modul und beim
Schreiben mit Beziehungen, samt den Gleichheitsformen der gesetzten Werte. Scheitert eine Lesung des Wächters, bleibt
keine Form, und nach einem Konflikt läuft der Befehl erneut.
Grenze: Die Sperren sind die des Speicher-Doubles; zwei Befehle, die gegenläufig auf Tresoreinträge warten, prüft kein
Fall.
· seit slice-832

`PseudonymProposalTest` und `ObjectPseudonymProcessTest` in `blf-testing` fahren dieselbe Welt für `CREATE_OBJECT` und
`UPDATE_OBJECT` eines Prozesses: Die Vorbereitung schreibt nichts, Prüfung und gespeicherter Wert tragen dieselbe Form,
der Wächter sieht bei gleichem Klartext die gespeicherte, und Ausfälle vor und beim Anwenden bleiben ohne Teilzustand.
Der eigene Vorteil und der Ausfall seiner Prüfung gehen einem vergebenen Wert vor.
Diese Fälle stehen am vorbereiteten Befehl. `ProcessPseudonymStepTest` fährt sie im Prozesskern: die eine gemeinsame
Wiederholung samt neuer Wahl bei Konflikten an Siegelzeile, Suchschlüssel und Token, die Höchstzahl der Durchläufe,
gezählte und ungezählte Versuche, den Ausfall von Siegelschlüssel und Tresor und den Rückgriff
auf die Ereignisgrundlage auch bei vergebenem Wert.
`StepConflictsTest` in `blf-process` hält den Code nach dem zweiten Konflikt. Die Validierung zwischen zwei Objekten
ist dabei ein gestellter Wächter.
· seit slice-650

`ProcessEqualityTest` vergleicht im gespeicherten Stand, an Kandidaten und auf gespeicherten Eingaben.
Es trennt ausgerechnete Klartexte von gespeicherten Werten aus der Zeit vor dem Wechsel der Deklaration.
`ProcessOriginalPseudonymTest` verfolgt die Eingaben über mehrere Schritte. Es prüft die Wahl bei Schlüsselwechsel,
fehlendem Token, möglicher Schreibung und Ausfall sowie den Eintrag bei gleichem Wert der Ereignisversion.
Beim Selbstvergleich hält eine verspätete Schlüsselliste den Schritt auf. Das gleichnamige Feld am fremden Objekt
bleibt auch bei Ausfall von `keys` beschreibbar. Steht der fremde Typ fest, bleibt `originalState` auch bei offener
Objektkennung unverändert. Der Test sucht in den Ausgaben nach Klartext und nach gespeicherten sowie allein für
den Vergleich ermittelten Formen.
`ProcessEqualityKernelTest` prüft den Ausfall und die erneute Wahl am Prozesskern. `GeschuetzteBerechnungTest` bindet
den Schritt mit und ohne das ausgelieferte Berechtigungsmodell. · seit slice-635

`ProcessStepDeferralTest` in `blf-testing` hält die Durchläufe ohne Versuch bei `PSEUDONYMIZATION_UNAVAILABLE` und den
beiden Codes der Policy: Zähler und Wartezeit bis zur Grenze, die eine Wirkung des Entzugs nach der Behebung, das
Rücksetzen durch neuen Schritt, gezählten Versuch und Absturz, keine Buchung ohne Lease, Abbruch, Ereignis je Durchlauf
und die Signale samt fehlendem und werfendem Adapter. · seit slice-633

`PseudonymAbgleichTest`, `PseudonymLaufanlageTest` und `PseudonymKeyWorkTest` in `blf-testing` fahren den Abgleich des
Schlüsselbestands im Arbeitsspeicher mit gesteuerter Uhr: Erfassung je Änderung mit ihrem Ereignis, ältere und
fehlerhafte Sichten, Wechsel der Siegelzeile, Läufe je Anlass, Zustand des Mandanten und Reihenfolge der Sperren,
Fälligkeit, Grenzen des Abstands, gleichzeitige Aufrufe und Unterbrechen. `PseudonymizationRunWorkerTest` in
`blf-security` hält den Faden: Arbeit und Geltungsraum, Leerlauf, Fortsetzen nach einem Ausfall und Ende.
· seit slice-280

`RekeyProgressTest`, `RekeyAttemptTest` und `RekeyEntriesTest` prüfen Gesamtzahl, Fortschritt, Wiederaufnahme,
Schlüsselabweichung, Quarantänegrund, mehrere Versionen und das Ereignis je Lauf des Migrationsauftrags.
Der Abbruch während der Gruppe lässt den nächsten Mandanten unberührt. Nach Reparatur eines unlesbaren Eintrags
durch ein anderes Objekt prüft der Rückführungsport den ursprünglichen Wert mit Antrag und Freigabe.
`PseudonymViolationTest` erkennt den Verlust von `unreadable` beim Fortsetzen. · seit slice-740

`PurgeGroupsTest` prüft die Löschgruppen je Mandant und Schlüssel, Fortschritt, Gruppengrenze, Wiederholung,
Quarantäne und den Abbruch vor der Übernahme bei unterbrochenem Schlüsselabgleich. Der letzte Versuch bestimmt den
Fehlercode, auch beim Wechsel zwischen Leaseablauf und Datenhaltungsfehler. Während des Backoffs zeigen `list` und
`read` den Lauf als `PENDING`. Die erneute Übernahme bewahrt den Anlagezeitpunkt. `PseudonymizationRunPortTest`
prüft Seitenfolge, Cursorbindung, Laufarten und das Audit bei Wiederholung nach Rechteentzug. Vor der ersten Gruppe
fehlt dem Tresorlauf die Gesamtzahl. `resume` bewahrt den Anlagezeitpunkt und setzt die gespeicherten Versuche
auf null. `PseudonymizationWorkContractTest` vergleicht
Formenlöschungen und abgeschlossene Läufe. `PseudonymLaufanlageTest` prüft die erneute Erfassung nach dem Restore
und die Fortsetzung offener Läufe. · seit slice-739

`TenantRunTest` in `blf-model-tests` fährt den Lauf über die Mandanten an gestelltem Adapter und gestellter Uhr:
Scheitern mit und ohne Code, Ursache, Fehler des Aufrufs, `Error`, Abbruch des Fadens, Zähler, Frist der Logeinträge und
werfender Adapter. `ProcessUnavailableStandTest` in `blf-testing` fährt den Prozesskern mit nicht ladbaren Instanzen je
Ursache und Schrittart, neben einem Entzug, über eine Gruppe hinaus und bis zur Behebung, dazu Abbruch und fremde
Übernahme zwischen Planung und Paketsperre, abgelaufene Lease, fehlendes Audit, `advance`, Signale und einen
scheiternden Mandanten je Arbeit. `WorkRoundsTest` in `blf-process` hält den Takt des Workers mit gestellter Zeit,
`ProcessWorkerTest` seine Bindung daran. · seit slice-775

Bei `TenantRunTest` laufen nach einem `LinkageError` die übrigen Mandanten. Am Ende hat der erste `Error`
Vorrang vor einer früheren oder späteren Ausnahme. Nur die Ausnahme zählt und erzeugt eine Warnung.
Ein VM-Fehler, fehlende Bereitschaft, Fadenabbruch oder ein `Error` beim Zählen beendet den Lauf sofort.
Der Einzelaufruf reicht beide Fehlerarten weiter. Ein neuer Lauf beginnt unbelastet. · seit slice-567

`WorkerErrorTest` prüft den Rückruf bei VM-Fehler, den Stopp einer Arbeit, den Wechsel des Fadens,
die Logfelder und die Momentwerte. `ProcessWorkerThreadsTest` prüft mit gestellter Uhr auch den Abstand
bis zum Wechsel des Fadens. `RecalculationWorkerTest` und `WorkRoundsTest` stellen die Uhr bis
zur Freigabe nach einem gezählten Fehler und einer späteren Ausnahme eines früheren Aufrufs.
`WorkerErrorTest` unterbricht oder schließt in der Wartezeit. Er prüft auch, dass der Momentwert über Schließen und
Neustart des Workers und bei zwei Workern eines Replikats einmal bis zu dessen Ende steht, und dass Zeile und Rückruf
einem gescheiterten Anhalten der Fäden folgen. Wo zwei Fäden denselben Schritt aufrufen könnten, hält die Probe den
zweiten bis zur Meldung des Fehlers fest.
`IamBackgroundWorkPortTest` prüft den Aufrufer ohne Faden mit Fehler
vor der Übernahme, beim Lesen und nach dem Schreiben. Die Fälle an den Läufern prüfen die Wirkung
des Aufschubs und die Höchstzahl nach Ablauf der Lease auch am Worker. · seit slice-567

`WorkerErrorCompositionTest` in der Referenzanwendung prüft jede Worker-Fabrik beider Kompositionen: den Rückruf mit
Status 1 samt Logzeile und die Sperre einer angehaltenen Arbeit samt Momentwert über alle Worker des Replikats bis zu
dessen Ende, auch für die Provisionierung. Ein weiteres Replikat und ein Neustart nehmen die Arbeit an. Die
Voreinstellung `Runtime.halt` läuft je Komposition in einer eigenen JVM, deren Shutdown-Hook ausbleibt.
· seit slice-567

`ProcessWorkerThreadsTest` prüft die ungezählte Verzweigung im Übergang eines Schritts mit Lease.
Die Zählung pro Aufruf und Mandant hält `WorkFailureTest` auch bei wiederverwendeten Fehlerobjekten fest.
`TenantFailureChecks`, `ProcessUnavailableStandTest` und `IamBackgroundWorkPortTest` prüfen den ersten Fehler,
den sofortigen Abbruch bei einem VM-Fehler und die Zähler der Mandantenausfälle an den Arbeitseingängen.
`PurgeGroupsTest` prüft das Unterbrechungszeichen beim Abgleich und in der Gruppe.
`ProcessUnavailableStandTest` und `ProcessStepDeferralErrorTest` prüfen beide Aufschubwege vor und nach
der Übernahme bei Fehlern der Meldung nach dem Commit. · seit slice-567

`RecalculationLeaseTest` und `ProcessLeaseTest` prüfen die Gruppengrenze vor dem letzten Versuch,
die Einzelübernahme nach Ablauf der Lease, die Wirkung eines Fehlers in der abschließenden Prüfung
und das Verhalten der übrigen fälligen Einheiten. Nach langsamer Vorbereitung läuft die volle
Frist ab Prüfungsbeginn. Die weitere Transaktion lässt den Stand bei gesperrtem Mandanten
unverändert, ebenso nach Zurückstellung und bei geänderter Frist derselben Version.
Die Folge der Fälligkeit gilt auch gegen die Folge der Kennung. Bei belegtem Platz zählt eine abgelaufene Lease
weder zur Gruppe noch zum Rest noch als vorausgehende Einheit. Kehrt ein Lauf nicht zurück, beginnt die nächste
nach seiner Frist. Der Prozessfall umfasst auch das Abschalten, den fälligen Entzug und die Prüfung in `advance`.
Ohne Übernahme beendete Einheiten bilden keine
eigene Gruppe und halten keine Einzelübernahme auf. Nach einem VM-Fehler sperrt allein `runDue` den Platz auf Dauer;
`advance` und `claim` lassen ihn frei. `ProcessLifecycleTest` prüft die nächste Instanz im Folgeaufruf.
`ExpiredLeaseSlotTest` prüft die Belegung bis zur Frist, die weitere Transaktion und die Sperre nach einem VM-Fehler.
· seit slice-567

`TenantFailureChecks` in `blf-testing` prüft Mandantenausfälle bei Neuberechnung, Nachholen, Regelaktivierung,
Ereignisverarbeitung und Pseudonymisierung. `IamBackgroundWorkPortTest` prüft sie für die Provisionierung.
Die Fälle prüfen den Weiterlauf für andere Mandanten, Zähler und Logfelder mit und ohne Fehlercode sowie
`PERSISTENCE_UNAVAILABLE` bei `ALL_TENANTS` und `TENANT`. `PseudonymLaufanlageTest`, `AuditTest` und
`FehlerwegeKontoTest` prüfen die Fehlerursache. `ProvisioningWorker` hält die Ausnahme in `lastFailure` und
schreibt Arbeit und Code ins Log. `PseudonymizationRunWorkerTest` und `RecalculationWorkerTest` prüfen
den erneuten Aufruf nach dem Backoff bei langem Leerlauf. Letzterer prüft auch den Fortschritt anderer Arbeiten
und die gemeinsame Frist der Fäden bei einer verspäteten Restmeldung. · seit slice-777

`ProcessWorkerThreadsTest` in `blf-process` fährt zwei Fäden des Workers auf gestellter Zeit: Zahl der Fäden,
gemeinsamer Takt, gemeinsames Backoff und Abschalten mit Frist, bei angehaltenem und wartendem Faden.
`ProcessLifecycleTest` in `blf-testing` fährt Kern und Worker über den Zuständen des Frameworks: ein angehaltener
Schritt neben einem zweiten Mandanten, keine Übernahme ab Beginn des Abschaltens, kein Commit nach seinem Ende,
`NOT_INITIALIZED` außer in `READY`. `ProcessTenantLockTest` ebenda hält die Zählung der Versuche nach einer Sperre des
Mandanten während, vor und nach der Lease, über `runDue` und `advance`. `KompositionsStartTest` hält die Zahl der Fäden
und das Abschalten der `Basiskomposition` bei angehaltenen Fäden, dazu die Eingänge, die ab Beginn des Abschaltens
nichts mehr annehmen, und den wirkungslosen zweiten Aufruf; `AbschaltenTest` hält die gemeinsame Frist mehrerer Worker.
· seit slice-784

`ProcessUndeterminedAttributeTest` in `blf-process` hält die Wahl bei einem unbestimmten Attribut: Entzug, Wegwechsel
und Regelresultat aus dem Stand des Ereignisses, den gescheiterten Versuch ohne Entzug, mit einem anderen Befehl davor,
ohne leere Liste und bei anderen Fehlern, Folgeinstanz und Auditgrund. `ProcessUndeterminedReadStandTest` in
`blf-testing` fährt sie mit der echten Auswertung und ändert Zielobjekt, Kante und Urhebermenge zwischen beiden
Kandidaten. · seit slice-651

## Testbindung des PostgreSQL-Archivs

Der Unit-Quellsatz von `blf-archive-postgresql` prüft die Voreinstellungen und die inklusive Untergrenze der
Zeitbudgets für den Verbindungsaufbau und je Anweisung direkt an der Konfigurationsklasse.

Die Archiv-Unit-Fälle beobachten Mandant, Schlüssel und Cursorübergang am typisierten Auftrag. Die Transaktionsfälle
prüfen den Erfolg erst nach Commit und die getrennten Fehlerbilder. Konfiguration, Auflösung je Rolle und TLS-Parameter
werden mit Fakes der Modulnähte geprüft. Der öffentliche Archivstart meldet ein nicht auflösbares Schreibrollen-Secret
als `ARCHIVE_CONFIGURATION_INVALID`; der Fehler gibt keine Secret-Werte aus.
Die PostgreSQL-Einheit belegt SQL-Wirkung, Rollenrechte und TLS-Verbindung.

## Testbindung der Referenzkomposition

Die speichergebundene Kompositionsprobe führt an beiden JDKs einen regulär freigegebenen Prozess mit realer
Objektanlage, Engine, Prozesskern, Rollenteilnehmer und gemeinsamen vertragstreuen Speicherports aus. Sie hält
nach [ADR-0140](../../docs/plan/adr/0140-speichergebundene-kompositionsproben.md) die beobachteten neutralen
Positions-, Versions-, Entscheidungs-, Transaktions- und Befehlsbezüge gegen die festgeschriebene zulässige
Rollenwirkung und deren Audit. Neutrale technische Formfälle prüfen die eindeutige Belegzuordnung. Die Testkante
zu den Test-Fixtures liegt im Testklassenpfad; die kombinierten E2E und die Adapter-Integrationsbelege bleiben
nach SPEC-542 Anm. 10 gebunden.

Die Unit-Fälle beobachten die gebundenen Pflichtports und Grenzwerte der Ereignisbereinigung an der Basiswurzel.
Eine Vorprüfung beobachtet den ersten Verbindungsbezug. Die regulären lokalen Starts von Basis- und
Modellkomposition prüfen den Bezug und das Schließen des konfigurierten Verbindungsvorrats sowie die
Katalogübergabe beim Aufbau. Der Basisfall prüft die statische Zielkonfiguration einschließlich Mandant,
Zielkennung, Bindungskennung und Adresse. Die Durchstiche tragen Start und Wirkung mit Testumgebung.
Die Unit-Fälle der Identitätssicht beobachten die Übergabe der gebundenen Transaktion, den Aufrufer und
seinen Urheber sowie den Audit-Entwurf bei einer fachlichen Abweisung. Der Durchstich der Principal-Zuordnung
hält die tatsächliche Policy-Lesesicht und das nach dem Rollback gespeicherte Audit.
Ein Unit-Fall am Objektport beobachtet den Auflösungs- und Policy-Aufruf in derselben Lesetransaktion.
Die Anlagefälle am Objektport prüfen bei verweigernder Policy und bei inaktiver Identität die neutrale
Fehlermeldung. Sie beobachten die gebundene Identität, die Policy-Frage im aktiven Fall und ausbleibende
Aufrufe für Objekt-Insert, Ledger-Put, Event-Writer und Audit-Append.
Die Archivvorprüfung beobachtet die getrennten Archivrollen, den Installationsaufruf für das Mandantenregister
und die Freigabegrenze bei einer Löschung, das Anwenden der Vermerke je Mandant und Kategorie, die eine Meldung je
Kategorie ohne ihr Modul und den Start ohne Ablage der Vermerke. PostgreSQL trägt Verbindungs- und Lesewirkung.
Die Audit-Komposition prüft die Betreiberliste aus der Installationssicht und denselben Lesestand für Kopf,
Prüfpunkte und Ereignisse je Kette. Der Durchstich trägt die produktive Betreiberbindung und PostgreSQL
das schreibfreie Lesebild.
Die Zielbindung beobachtet Lese- und Apply-Aufträge am Connector, die Referenzen des wirksamen
Betreiberstands und die getrennten Fehlerausgänge der Konfigurations- und Bindungsprüfung.
Die Freigabefälle prüfen Paketdigest und Ed25519-Nachweis für Regel- und Modellpakete anhand unabhängig
gebildeter kanonischer Bytes. Sie beobachten die Rollen und den Erstellernachweis ohne Freigabesignatur.
Modellfälle halten die Vorprüfung, das neutrale Schema und Auditentwürfe fest.
Lesesichtfälle beobachten die gebundenen Objektabfragen und die begrenzten Policy-Adapter.
`GleichheitsformenStartTest` baut die Basiskomposition mit und ohne Quelle der Gleichheitsformen, mit und ohne
`PseudonymKeyProvider` und mit und ohne ausgelieferte Policy: der Fehler mit dem Port vor der ersten Verbindung, der
gelungene Start, die Fälle ohne Bedarf und eine Anfrage ohne ausgelieferte Policy, die die Quelle nicht
liest. `PolicyQuellenTest` hält die daraus gebildeten Sichten. · seit slice-634
Brokerfälle halten die Abonnements und die Aufnahme einer regulären Nachricht vor und nach der Freigabe fest.
Upgradefälle prüfen die Dateibindung, die neutrale Historienprojektion und den ersten Quellverbindungsbezug
eines passenden Herkunftsplans. Die Schema-CLI-Fälle prüfen die Dateien der Offline-Profile anhand ihrer Bytes,
Schlüssel und Digests. · seit slice-466
`ValueFormUpgradePlanTest` hält die Schemapaare der Formtabellen der Werte gegen die Migrationspaare der Persistenz
und belegt je unvollständiger Schemadatei und je fehlender oder ungültiger Pflichtangabe den Fehler vor der Verbindung.
· seit slice-632
Die Registry-Migrationsfälle prüfen Manifestwerte sowie die Katalog- und DDL-Übergaben in der Installationssitzung.
Der Registry-Durchstich trägt die tatsächliche Installation. · seit slice-467
Schemafälle halten die neutralen Legacy-Tabellen und den DDL-Eingang vor dem Verbindungsbezug fest.
Die Offline-Auditfälle beobachten Prüfport, JSON-Bericht und Status sowie den TSV-Schlüsselbestand.
Die öffentliche Installationsprüfung beobachtet die Initialisierungsgrenze vor dem Verbindungsbezug.
Der gelesene öffentliche P-256-Schlüssel verifiziert eine feste Prüfpunktsignatur. · seit slice-467
Der Audit-CLI-Fall beobachtet Pflichtkonfiguration, Verbindungsausfall, Laufstatus und
JSON-Bericht. Die Broker-Startfälle prüfen Rollen, Typenmengen und Dauerhaftigkeit
bei der Erstprüfung sowie den gespeicherten Prüfzustand beim Wiederaufruf. Die Herkunftsprojektion
prüft die Legacy-Ressource und eine explizite Modelldatei an ihren neutralen Ausgabedateien. · seit slice-468
Die Referenzfälle prüfen Rollen, Modell- und Zielstände im gebundenen Lesestand, Worker-Konfiguration,
die Zugriffslesesicht im unregistrierten Profil und beide Modellpakete des Messprofils
mit produktiver Kandidatenprüfung. · seit slice-469
`BausteinUebergabenTest` stellt an der vollen Anwendung je Angabe einen Wert ein, der von der Vorgabe abweicht, und
liest ihn an einem Port von Datenhaltung oder Regelkatalog: Altschlüssel, Typstände ohne eigene Registry, Registry,
Berechtigungen, Form der Korrelationskennung, größte Ausdruckstiefe, Kennung der Installation und Uhr. Die übergebene
Laufzeitbindung antwortet allein zwischen Start und Ende der Anwendung und bindet einmal.
`AusschnittTest` startet Datenhaltung und Regelkatalog allein und zusammen mit den Objekten. Übernahme und
Schemaabfrage gelingen allein zwischen Start und Ende; Anlage, Änderung, Neuberechnung und Löschung gelingen ohne
weitere Teile. Ein Klassenlader weist dabei und bei der
Tabellenzuordnung für die Bereitstellung Basiskomposition, Prozesse, Ablage, Identität, Zugriff und Provisionierung ab;
die Klassendateien der Bausteine nennen keinen dieser Teile. Der Zugriff auf einen nicht gewählten Teil endet mit
dessen Namen. Beiträge bekommen die Regelstände, mit denen der Baustein rechnet, und das Mandantenmodell wirkt ohne den
Typ `role`.
In `GeschuetzteBerechnungTest` rechnet der Worker der vollen Anwendung ein vor der Aktivierung angelegtes Objekt neu.
`ObjektbeitraegeTest` hält an der vollen Anwendung, was sie den Objekten übergibt: Aufbewahrung der Befehlskennungen,
Gruppe, Lease, Übernahmemenge, Engine-Grenze samt Meldung, Planung mit Messaging, Abstand des Nachholens,
Schlüssel und Formen der Pseudonyme, Ruheeinträge, Prozessstart, Modulanlagen, Wächter und Reihenfolge weiterer
Teilnehmer. Aufbewahrung und Abstand des Nachholens sowie die Ereignisverarbeitung liest er als Felder.
`KompositionsStartTest` hält die Folge von Modulbindung und Vorrat beim Ende nach dem Fehler eines Teils.
· seit slice-848, Objekte seit slice-850

## Prüfungen der Port-Module

In `blf-api` prüfen die Fälle die Kombinationen aus Typ und Objekt je Ressourcenart. Die Textformen der
Laufzeiteingaben samt Änderung und der Vorschau enthalten allein Kennungen (`SPEC-128`). Die Fälle vergleichen
den ganzen Text bei Auswertung mit und ohne Simulation und bei jeder Verwendung der Anfrageadresse. Sie prüfen
auch die Gleichheit von `CauseSet`, die Namen und Standardmeldungen der Fehlercodes und die Paketbindung
eines Auftrags aus einer Aktivierung. Die Audit-Fälle prüfen Freigabekennungen
je Rückführungsphase, Systemakteure bei Verweisentfernung und Kontofreigabe, die Kopien des Suchwerts und
die zulässigen Ausgänge der Quellen-, Bestands- und Zielaktionen.

In `blf-provisioning-api` prüfen die Fälle die Pflichtangaben und die Gleichheit der Typen: Die Werte eines Felds sind
eine Menge typisierter Werte, und Textformen nennen weder Werte noch Mitglieder oder Schlüssel. · seit slice-824

Die Fälle des Connector-Vertrags in `blf-testing` fahren den Fake-Connector mit bedingtem Schreiben und mit neuem Lesen
nach einem Konflikt, je mit und ohne Sperre, über Entwurf und Übernahme oder unmittelbar, sowie ohne Versionsstand.
`TargetConnectorWaysTest` hält fest, dass jeder dieser Wege besteht, auch an einem gemeinsamen Ziel, das seine Objekte
behält, und welche Zeilen zu Sperre und Zugangsdaten dabei entfallen. `TargetConnectorViolationTest` spielt Verletzungen
ein und vergleicht je Verletzung die gescheiterten Zeilen, Operationen und Fälle mit der Sollmenge; jede Prüfung des
Vertrags scheitert an mindestens einer. Zu den Zugangsdaten weist das Ziel jeden Zielaufruf von `read`, `list` und jeder
Operation einzeln und mit allen folgenden ab. `TargetConnectorContractTest` prüft den Nachweis, den Ausgang je Zeile und
Fall bei Ausnahmen aus Port, Mitteln, Fabrik, Probe und Schließen sowie, dass Bericht und Nachweis weder Feldwerte noch
Zugangsdaten oder Fehlertexte nennen. `TargetConnectorProofTest` prüft, dass eine Zeile ohne gelaufenen Vorgang
`OMITTED` oder `ERROR` ist: Bestand und Einträge auf einer Seite, Klassen mit je einer oder keiner Operation, Mittel
ohne Wirkung, träge gebildete Mengen in Antworten; dazu die Kennung in jedem `apply`. · seit slice-824

## Testbindung der Java-Nutzbarkeit von `open-iam-api`

Ein Java-Fall liest jedes öffentliche Interface aus dem Klassenverzeichnis oder Archiv des Hauptquellsatzes von
`open-iam-api` und prüft jede Operation, die es selbst deklariert: keine `@JvmInline` Value Class in Parameter, Rückgabe
oder Typargument, kein von Kotlin veränderter Name und kein `suspend` (`SPEC-104`). Gestellte Kotlin-Interfaces des
Testquellsatzes geben je Zweig der Prüfung eine Gegenprobe. · seit slice-440

Die Prüfung der Voreinstellungen liest für dieselben Interfaces die Hilfsmethoden mit dem Suffix `$default`
am Interface und in `DefaultImpls`, soweit vorhanden. Eine Operation mit voreingestelltem Parameter im
Testquellsatz belegt die Erkennung (`SPEC-341` Nr. 10). Der Java-Fall unterscheidet die beiden Fundorte mit
eigenen Methodennamen. Gibt Kotlin dieselbe Hilfsmethode an beiden Orten aus, zählt ihr Name einmal.

## Grenze

Unit-Tests verwenden hier die gebundenen Speicher und internen Fakes im Prozess. Adapter gegen ihre Testumgebungen prüft
[`make integration-test`](integration-test.md). Kompositionen mit echten Infrastrukturadaptern belegen die
[Durchstiche](durchstich.md). Die Auswahl der JDKs und Berichte beschreibt die
[Bauanleitung](../../docs/developer/bauen-und-testen.md#tests).

## Ausgabe und Ausgänge

`make test` nennt pro Testeinheit Ausführung oder Übernahme und das Ergebnis, eine Stichprobe allein mit
`STICHPROBE=<Kennung>[,<Kennung>]` ([ADR-0210](../../docs/plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md)).
Ein Fehlschlag des Builds, einer Prüfung oder eines Belegabgleichs färbt das Target rot. `make stempel-check` prüft die
Belege im weiteren Gate-Lauf. Format, Herkunft und Artefaktpfade stehen unter
[Stempel der Test-Tasks](../../docs/developer/bauen-und-testen.md#stempel-der-test-tasks).

## Bindung

[`SPEC-024`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) ·
[ADR-0057](../../docs/plan/adr/0057-laufzeitversionen-je-baustein.md) ·
[ADR-0063](../../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) ·
[ADR-0070](../../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0099](../../docs/plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)

## Modulverzeichnis und verlangte Ports

Der Kern prüft im Speicherdouble die Bindung der installierten Module und ihrer Mutationsteilnehmer beim Anwenden
des Löschprotokolls sowie das Austragen unter Prüfung der Modul- und Typtabellen aller Mandanten,
auch eines früheren Layouts; ohne vollständigen Nachweis seiner Tabellen bleibt ein leeres Modul eingetragen.
Die Referenzanwendung prüft die Portpflichten der IAM-Teilnehmer bei den registrierten Typen und Ablagezuständen
nach SPEC-341 Nr. 1 i). Die Startprobe erfasst die festgeschriebenen Artefaktnamen der Basiskomposition.
Auch bei kleinerer Typregistrierung prüft die Basiskomposition die mitgebundene Identity-Ressource und beide Archive.
Die Unit-Startprobe verwendet die Prüfsitzung des Archivadapters und eine leere Mandantenliste. Ein zusätzlicher
Typprovider ohne deklarierten Eigentümer führt vor dem Eintragen zur ungültigen Installationskonfiguration.
Die getrennte Bindungsprobe hält das Artefakt im Verzeichnis und prüft das Fehlen seines deklarierten Teilnehmers.

Die Speicherfälle von Identity prüfen das atomare Erfassen eines CLEAR mit ClosedMark und ausstehendem Eintrag,
Rücknahme und Wiederholung. Access prüft den Zuweisungsbestand mit den Herkunftsarten DIRECT, RULE und REQUEST
für die angefragten Rollenberechtigungen und Identitäten.

Die Startprüfung zum Löschprotokoll prüft die Planung vor den Teilnehmersperren, den unter der Objektzeilensperre
vorgefundenen Bestand, zurückgerollte Revisionsänderungen und das gemeinsame Versuchslimit je Eintrag.

Die kleine Basiskomposition ohne Provisionierung prüft ihre verbliebenen Pflichtports und weist Zielkonfigurationen
für das fehlende Modul vor der ersten Datenbankverbindung ab.
Der Starttest mit Memory-Adaptern erzeugt über die Zielregel `ALL` einen Auftrag ohne Kontotyp oder Rollenzuweisung.
Für den
vollständigen und den verkleinerten Modulbestand verwendet er die Ressourcenauswahl und die Archivinitialisierung
der Referenzkomposition. Die Abweisung prüft er mit unverändertem Auftrag, Objekt und Archiveintrag.
Der gleiche Start mit offenem Archiv hält beim datenlosen installierten Modul und beim nicht lesbaren Verzeichnis an.
Nach regulärem Austragen durch den vollständigen Aufbau verarbeitet die kleinere speichergebundene Komposition die
archivierte Löschung und erreicht durch die Registrierungsfreigabe ihren Anfragezustand. Die speichergebundene
Ausnehmungsprobe führt den tatsächlichen Provisionierungsarchivstart aus und beobachtet je Zeile der Tabelle in
`SPEC-364` Nr. 7 a) Übergang, Akteur, `version`, Urheber und Zählung, dazu den wiederholten Start, den gesperrten
Mandanten mit späterem Aufheben der Sperre, Suchwert und Kennung der Vergleichsform und den Abbruch bei ungültiger
Nutzlast oder Widerspruch je feststehender Angabe. Zu einer beendeten Ausnehmung bleibt beides ohne Wirkung, eine
Frist feiner als Mikrosekunden gilt gekürzt, und ausstehend wird allein das `CLEAR` eines Endes durch Frist. Der
Ausnehmungsschutz der Provisionierung fährt den Schreibpfad gegen Ziel und Fachspeicher im Speicher: je Ausgang der
Prüfung und Schreibart, was im Ziel wirkt und mit welchem Grund der Auftrag endet, dazu zwei Kodierungen desselben
Abgleichswerts, die Lease nach einer langsamen Schlüsselverwahrung, das offene Sichtbarkeitsfenster und die Meldung
eines verschwundenen Kontos in der Transaktion von `VERIFIED`. `GelieferteKennungTest` stellt die Antwort einer Anlage
nach der Übernahme durch einen zweiten Worker zu und beobachtet Eigentum, die Geltung der Lease bis zur Übernahme und
bei Active Directory das ausstehende erste Aktivieren. Grenze: Erstübernahme, bestätigte Zuordnung und Felder der
Zielvorgabe führt er nicht.
Die Basiskomposition wendet einen archivierten Vermerk vor ihrer Freigabe an, ihr Worker legt das ausgenommene Konto
nicht an, und ein Vermerk mit widersprechender Kennung verhindert den Start. Ohne das Provisionierungsmodul startet sie
und lässt ihn für den nächsten Start mit dem Modul liegen. Sie ändert eine Identität mit bestehender
Rolle regulär und wendet eine Löschung neben ihr wieder an; der Auftrag trägt die Zuordnungen der Rolle.
`LegacyRoleObjectStoreTest` hält die Berechtigungsliste gegen den Spaltentext des Bestandsaufbaus.

`ProvisioningModuleStartTest` ist eine speichergebundene Kompositionsprobe der Unit-Stufe nach
[ADR-0140](../../docs/plan/adr/0140-speichergebundene-kompositionsproben.md). Sie bindet die realen
Referenz-Anlauf-, Identity- und Provisionierungsteilnehmer an die vertragsgeprüften Speicher- und Archivadapter
des Testkits. Die Probe belegt die Wirkung dieser gemeinsamen Bindung im Test-Task der Referenzanwendung. Reale
Adapterumgebungen tragen weiterhin ihre Integrations- und E2E-Fälle. Die zusätzliche Test-Fixtures-Kante ist
Teil der genauen Referenz-Build-Sollform im [Architektur-Sensor](architecture-check.md).

## Historische Herkunftsprüfung
Die historische Herkunftsprüfung in `blf-process` hält die erforderliche Wurzelmenge, sämtliche
verpflichtenden Versionsbezüge und die zugehörigen Beiträge gegen die autoritativen lokalen Fakten. Neutrale
Unit-Fälle prüfen vollständige, gemeinsam erreichbare, leere und unvollständige technische Belegformen,
mit direktem Befund der reinen Prüffunktion. Die bestehende Historiesemantik wird im regulären Prozessvertrag geprüft.
Der Prozessvertrag fährt die obligatorische geprüfte Kandidatenform über die regulären Vorbereitungspfade und
beobachtet die tatsächlichen gebundenen Werte sowie die Herkunfts- und Transaktionsbindung.

Die JVM-Strukturprüfung in `blf-testing` liest mit `javap` des jeweiligen gepinnten Test-JDKs die tatsächlichen
Hauptartefakte der Engine und des Prozesskerns. Sie prüft verpflichtende Herkunftsfelder, geschlossene Erzeugung
und die konkrete strukturelle Vorbereitungsbindung. Neutrale technische Fixtures prüfen die Befundursachen.
Die Formprüfung trägt Signaturen und symbolische Aufrufstellen, die fachlichen Verträge tragen die Wertsemantik.
Die reine Herkunftsprüfung prüft auch abgelöste Ursachenmengen, vollständige reguläre und alte Versionsfakten
am Historienpfad und den tatsächlichen Auswertungsfehlerkanal aktueller Bindungsabweichungen. Die technische
JVM-Selbstprobe hält fehlende, mehrfache und am falschen technischen Besitzer gebundene neutrale Aufrufstellen fest.

## Manifest-Kernfitness

Die Manifest-Kernfitness in `blf-testing` liest mit der Compiler- und Tree-API des Test-JDKs die tatsächlichen
Java-Kerne und prüft Baumform, Symboltypen und Standardoperationen. Neutrale Quellformen prüfen die Strukturgrenzen.
Die Wertgesetze prüfen die vollständige Befunddomäne und die Bindungsdifferenz auf neutralen endlichen Mengen.
Die Memory-Vertragsfälle prüfen den stabilen Verzeichnisbestand, den Transaktionsrücklauf und die Layoutbeobachtung.
Die Referenzanwendung prüft mit `javap` die gebauten Erzeuger der Belegtypen und die regulären
Start-, Registrierungs- und typisierten Wirkungsempfänger. Die reine neutrale Manifest-Vertragsprobe liefert
fiktive Wertantworten in einem eigenen wirkungslosen Testaufbau; die Befundtexte des Testkits werden einzeln geprüft.
Die Empfängermenge der Referenzprüfung stammt aus dem aufgelösten produktiven Runtime-Classpath des
Hauptquellsatzes. Die Prüfung umfasst auch die autoritative Verzeichnislesung, den Mengenkern und die
getrennten Ergebnisformen des tatsächlichen Modulbindungsentscheids.
Die neutrale JDBC-Unit-Probe bindet den tatsächlichen PostgreSQL-Manifestzugang an eine deklarierte Objekt- und
Historientabelle und beobachtet den regulären lesenden Verzeichniszugang sowie leere und belegte Layoutbefunde;
ohne Nachweis endet die Beobachtung mit einer Ausnahme.
`PostgresModuleInventoryTest` prüft die Unterlage der Modultabellen: Tabellen je Artefakt aus mehreren Layouts, die
kanonische Form mit ihren Ablehnungen und die Übereinstimmung mit dem Bestandskatalog.

Die regulären Reader-, Regel-, Policy- und Handler-Unit-Fälle prüfen typisierte interne Listen, UTC-Datumsausdrücke,
Enum-Domänenbindung, dieselbe Wertsemantik beider Auswerter und die tatsächlichen Lesepositionen. Die Paketliterale
für DATE, DATETIME und ENUM durchlaufen die gebundene Schrittauswertung bis zu den erneut gelesenen Objektwerten.

Weitere reguläre Fälle halten den leeren tatsächlichen Positionslesesatz der neuen Literale, bestimmte und offene
Restwerte mit typisierten internen und portablen Sammlungen, camelCase-Wirkungsziele und die gemischte `in`-Relation.

Die Datensatz-Prüffälle beobachten die tatsächlichen drei Feldwerte über reguläre Modellprüfung, gültige und
abweichende Erwartungen und die endlichen deklarierten Enum-Wertelisten je Datensatzart. Die Reader-Fälle
klassifizieren die gültigen Quell-/Attributnamen auch anhand der engeren Typ-/Relationskennungsform.

## Archivtransport und Initialisierungsbestand

Die Kompositionsfälle beobachten den vollständigen Long-Rückstand vor dem Start des Archivtransports,
seine Momentmetrik mit Registrierung und Abmeldung sowie die getrennten Start- und Worker-Leihen. Der
Transportfall verwendet die regulären Lösch- und Merkverbuchungen in der Memory-Datenhaltung, eine getrennte
Ablage, einen nicht bestätigten Versand, begrenzte Auslieferung nach Wiederanlauf einschließlich eines
Mandanteneintrags, erhaltene ClosedMark-Datensätze und den Rückstand nach Bestätigung. Der Backoff-Fall prüft
die erste Wartezeit und die Höchstwartezeit auch bei wiederholten Fehlern. Der Workerfall fährt die Schleife nach
einem Fehler der Ablage und einem des Fachspeichers bis zum gelieferten Rückstand, und bei einem dauerhaft scheiternden
Rückstand den der übrigen Mandanten und Arten ohne Wartezeit. `ArchiveRetriesTest` hält die Zählung je Rückstand
einschließlich dessen der Installation.

## Fachschreiber der Zugriffs- und Verknüpfungsdatensätze

Die Fachfälle in Access und Identity beobachten die gespeicherten Zustände unter den Einzelschreibern und die
zugehörigen Standursachen in derselben Transaktion. Bei Zugriffsdatensätzen wird die tatsächliche Relation in
beiden Richtungen verwendet. Beendigung, Wiederholung und Rücklauf erhalten die fachlichen Invarianten.
Beim Entfernen einer Verknüpfung werden Verknüpfungsdatensatz und Urheberlage gemeinsam fortgeschrieben.

Die Identity-Vermerkfälle beobachten die gespeicherten Sperrvermerke, die Vorrangfolge DELETED vor UNLINKED,
CLEAR und den ClosedMark, denselben Vermerk mit Suchwert unter anderem Schlüssel und den Widerspruch, die Vereinigung
der Personen einer Zurückhaltung und die Ursachenzuordnung bei Verknüpfungsentfernung an der tatsächlich angelegten
Identität. Die Modulkopien und das Referenzschema werden gegen die Ressourcen der gebauten Module gehalten.
`SourceMarkArchiveReplayTest` prüft die Wiederanwendung dieser Vermerke aus der Ablage: Wirkung und Nachweis je Eintrag,
Bezug der Zurückhaltung einer Anlage, Mandant, Wiederholung, ungültige und unzuverlässige Ablage und begrenzte Versuche
bei Konflikt. Dazu gehören der Vorrang des beendeten Vermerks vor jeder Nutzlast, das `CLEAR` mit Nutzlast und die
Textform der Suchwerte; ein `CLEAR` aus der Ablage wird nicht erneut ausstehend. `ArchivedIdentityDeletionTest` prüft
die Folgen einer archivierten Löschung für Principal, Lebenszyklus, erste Person, Ruheeinträge und Sperrvermerke.
Endet dabei ein Ruheeintrag, trägt die Kantenmenge der fortbestehenden Quelle auch die Urheber der Löschung; ebenso
vereinigt der Ruheeintrag einer neuen Relation zu einer ausgetretenen oder gelöschten Identität die Urheber des Aufrufs.

Fälle zum Verbindungsaufbau der Upgrade-Profile und der Audit-Prüfung halten Kennwort und Treibertext aus Meldung,
Ursache und Protokoll heraus. Fünf Profile und die Audit-Prüfung starten dafür als eigener Prozess; geprüft werden ihr
Status und ihre Ausgabe.

## Testbindung der Archivwiederanwendung

`ArchiveDeletionReplayTest` in `blf-testing` prüft den Ablauf je Eintrag an der Objektkomponente: Reihenfolge der
Entfernungen, Audit- und Outboxfolge, vollständiges Zurückrollen, Wiederholung bei Konflikt und eine zweite
Initialisierung nach der Vorablesung (`SPEC-125` g)). Endet das Modulverzeichnis in der Transaktion des Eintrags mit
`CONFLICT`, wiederholt er den Eintrag; `UNAVAILABLE` und ein nicht lesbarer Bestand beenden die Wiederanwendung nach
einem Lauf mit verschiedenem Code. `ModuleRegistryTest` hält dasselbe für die Prüfung vor dem ersten Eintrag und dass
ein Fehler der Datenhaltung am Verzeichnis weder Löschlauf noch Austragen freigibt. `BasiskompositionTest` startet die
Komposition mit einem archivierten Löscheintrag auf einem Tabellenbestand aus dem abgeleiteten Schema und beobachtet
die gespeicherte Wirkung, den ersten regulären Aufruf und den Start nach einem Fehler (`SPEC-428` Nr. 3 f)). Grenze:
Der Tabellenbestand wertet keine Fremdschlüssel und keine Sperren aus; das prüfen die Fälle gegen PostgreSQL.
· seit slice-315

## Testbindung der Restore-Angabe

Beim Restore der Installation zählt ein fremdes Ereignis weder für die erfassten Restores noch für den Zeitpunkt des
Kopfs. Hinter einer ganzen Seite fremder Ereignisse erkennt der Lauf den eigenen Restore weiterhin.

`RestoreErfassungTest` und `RestoreNachholenTest` in `blf-testing` prüfen das Erfassen eines Restores je Kette und das
Nachholen des Prüfpunkts an den Speicherdoubles: Nummer, Grenzen der Lücke, Anker, Schlüsselwahl, Ausfall des
Signierers, beschädigten Bestand und eine Kette über mehrere Leseseiten. `RestoreInitialisierungTest` prüft
Reihenfolge der Ketten, Teilnehmer und Ergebnis der Prüfung und die Wiederholung bei Konflikt,
`OperatorBindingOperationsTest` die einmalige Wirkung je `restoreId` und Mandant. In der Referenzanwendung beobachtet
`RestoreStartReihenfolgeTest` die Schritte des Starts und `BasiskompositionTest` den verlangten `AuditKeyProvider` und
auf dem Tabellenbestand das Zurücksetzen übergebener Bindungen. Grenze: Die Doubles sperren nicht; zwei Instanzen
prüft `RestoreAngabePostgresTest`.
· seit slice-578

## Testbindung der Betreiberübergabe

`OperatorBindingActorTest` in `blf-testing` prüft `changedBy` an der Übernahme über den Speicherdoubles: wann das
Entfernen eines Ziels einen handelnden Principal verlangt, den Vorrang der übrigen Prüfungen, die unveränderte
Datenhaltung nach der Abweisung, den Urheber im Ereignis und den Logeintrag je Übergabe. `ActingPrincipalTest` in
`blf-model-tests` hält die Zeichenklassen der Angabe, `ChainedAuditWriterTest` dieselben im Audit-Ereignis. Grenze: Die
Doubles sperren nicht; das Zurückrollen der Belegungen in PostgreSQL hält `OperatorBindingPostgresTest`.
· seit slice-602

## Rechteprüfung und Schreiber an den Objektpfaden

`blf-engine` führt jeden ändernden Befehl des Objektports und die Objekt- und Relationsbefehle des Prozesses gegen
einen Rechtevergleich, der mit `ACCESS_DENIED` ablehnt, einem Code außerhalb seines Vertrags: Der Aufrufer erhält
`POLICY_UNAVAILABLE`, das Audit allein die gemeldeten Auswertungen, und nichts wirkt
(`ObjectUnknownRightsAnswerTest`, `RelationUnknownRightsAnswerTest`). `AssignmentGateTest` prüft dasselbe ohne
gemeldete Auswertung beim Beenden einer Zuweisung. `ProcessStepDeferralTest` reicht dem Prozessschritt die fertige
Abweisung mit `POLICY_UNAVAILABLE` ein und belegt seine Wiederholung ohne Versuch.
`UncheckedModelInputTest` ändert die Eingabe eines rechterelevanten berechneten Attributs ohne gebundenen Vergleich:
Principal und Prozess werden abgewiesen, das Zurückschreiben der Berechnung nicht.
`ObjectWriterPreconditionsTest` belegt vor jedem Datenzugriff die verletzten Vorbedingungen von `ObjectWriter` (leere
Änderungsmenge, leeres `actors`, fremdes und verwendetes Handle) und die Abweisungen an der Grenze des Baustands.
`ObjectWriterActorsTest` belegt zwei Handelnde in Wächter und Vergleich und den ersten im Audit, dazu Principal und
Prozess.
`RelationEventsBeforeParticipantTest` belegt die Ereignisse in der Outbox vor dem Aufruf des Teilnehmers.
`GuardedPseudonymTest` belegt bei gleichem, verschiedenem und fehlendem Vergleich das Vergleichsergebnis und die Form im
Nachher des Wächters, an Objektport und Prozessbefehl (Form am Objektport seit slice-832).
Grenze: Die Doubles der Teilnehmer sperren nicht. Mehrere Änderungen je Aufruf weist der Schreiber ab (Träger
slice-770), `NONE` auch auf den Wegen, die es zulassen (Träger slice-705).
· seit slice-568

## Antworten der Speicher an den Objektpfaden

`StoreAnswersTest` in `blf-engine` führt Objektports und Prozessbefehle über Doubles, die vertragswidrig antworten:
Seiten außer der Ordnung, mit doppelter Kennung oder fremder Art, Objekte anderer Kennung, jede Verletzung an jeder
schreibenden Operation, Zeilen eines anderen Mandanten und Relationen ohne Ende. `CheckedStoresTest`, auch in
`blf-engine`, prüft dieselben Regeln an den Hüllen aus `blf-model`, mit den Lesungen je Seite, und die Wirkung eines
gescheiterten Pfads allein beim Lesen.
`RecalculationMissingEndTest` hält Neuberechnung und Anlage der Aufträge, `RuleGraphCalculationPreviewTest` und
`MutationReadViewTest` die Lesesicht. In `blf-testing` belegt `ModelRightsGuardContractTest` die Abweisung am
ausgelieferten Rechtevergleich und `RecalculationBlockJobsTest` ein verlorenes Compare-and-Set eines Vermerks.
`PendingValueRightsTest` führt denselben Rechtevergleich an einem Pfad, dessen Zielwert noch aussteht: Eine umgekehrte
Seite und ein Objekt anderer Kennung enden mit `POLICY_UNAVAILABLE`, ein Fehler der Auswertung am Pfad hält die Änderung
nicht an. `CandidateReadStandTest` führt den Prozessschritt über solche Antworten, `EngineObjectWriterTest`,
`RecalculationCatchupTest`, `CalculationBrokerRoleTest`, `RuleActivationWorkTest` und `ArchiveDeletionReplayTest` je
ihren Dienst. Grenze: `typeOf`, die Einträge der Objektseiten und Zählungen tragen keinen Mandanten; fremde Zeilen
dahinter hält der Isolationsvertrag des Adapters.
· seit slice-434

## Fremde Zeilen in der Neuberechnung

`CheckedRecalculationStoreTest` in `blf-engine` prüft jede Lesung von `RecalculationStore` an Doubles mit Zeilen zweier
Mandanten, je mit und ohne `PortableRecalculationBlocks`: Aufträge, Aktivierungsaufträge, offene Urheber und Vermerke,
`due` hinter mehr fremden als der Grenze, Seiten hinter fremden Zeilen mit jeder Zeile genau einmal, die Logeinträge
und Seiten außerhalb ihres Vertrags. Die Wirkung beim Leser halten `RecalculationClaimWindowTest`,
`RecalculationSchedulerTest`, `RecalculationCatchupTest`, `InitialCalculationProofTest`,
`RecalculationRightCheckTenantTest` und `RuleGraphCalculationPreviewTest`, die Aktivierung `RuleActivationWorkTest` in
`blf-testing`. Grenze: Zählungen und Berechnungsstände tragen keinen Mandanten; Ordnung und doppelte Kennungen einer
Seite sowie eine eigene Zeile mit anderer Kennung als verlangt prüft hier kein Fall.
· seit slice-783

## Testbindung der Beispiele zur Komposition

`BeispieleTest` in der Referenzanwendung führt die Beispiele der
[Anleitung](../../docs/user/komposition.md) aus: Verdrahtung mit eigenem Typ, `SecretProvider` und
`LookupKeyProvider` gegen ihre Verträge, Anlegen und Ändern einer Person mit wiederholter `commandId` und die Übergabe
der Betreiberbindung zu Keycloak. Speicher ist der Tabellenbestand. Die Beispiele zur Hintergrundarbeit und zum Stand
der Prozesse führt `make e2e-embedded` in `NeuberechnungTest` und `ProzessTest` aus. Grenze: Kein Lauf vergleicht den
Ausschnitt in der Anleitung mit der Datei; das hält das Review.
· seit slice-742

`KompositionsbeispieleTest` führt die Beispiele aus, die allein Ports brauchen: Initialisieren und die Bean eines
Containers an `MemoryLifecycle`, die Bindung des Mandanten an Anmeldung und Aussteller, den Sicherheitskontext aus den
Angaben eines bereits geprüften Tokens und die eigene Telemetrie gegen `OBS-CT`. Grenze: Initialisieren und Abschalten
laufen am Double, und kein Fall prüft ein Token.
· seit slice-805

## Driving Ports aus einer Activity

`ActivityPortsTest` in der Referenzanwendung ruft jede ändernde Operation jeder produktiven Umsetzung eines Driving
Ports im Ausführungskontext einer Activity, auf einem davon gestarteten Plattform- und virtuellen Thread und auf
dessen Kind. Die Ports hinter der Umsetzung zeichnen jeden Zugriff auf. Die Fälle halten Code, Text, Ursache und den
ganzen Logeintrag, den Vorrang von Bereitschaft und Sperre vor jeder Prüfung der Eingabe, die Warnung der
Betreiberübergabe auch vor der Bereitschaft und das Ende des Kontexts nach Rückkehr und Ausnahme. Zu den ändernden
Operationen zählt `read` am `ReidentificationPort`; es schreibt den Ablauf der Freigabe fest. Derselbe Aufruf erreicht
ohne Kontext und auf einem unabhängigen Thread einen Port oder endet mit dem Fehler seiner Eingabe.
`DrivingPortInventoryTest` hält die Schnittstellen beider API-Module und die Klassen auf dem Klassenpfad gegen die
Einordnung in `DrivingPorts` und die Aufrufe in `ActivityPorts`. Ein Port, eine Operation oder eine Umsetzung ohne
Eintrag wird rot. Ein Lambda einer Port-Schnittstelle führt keine Klasse und fällt nicht darunter.
`ActivityObjectPortTest` in `blf-testing` ruft Befehle und Lesungen am Objektport des Kerns und des Doubles an einem
gefüllten Bestand, auch mit je einer Eingabe für jede Formprüfung, `ActivityDoublesTest` die ändernden Operationen der
übrigen Doubles. Den Aufruf einer registrierten Activity durch den Prozesskern prüfen diese Fälle nicht.
· seit slice-776

## Testbindung der Freigeberschlüssel

`ActivityAllowlistTest` prüft am Port des Katalogs die Abweisung aus dem Ausführungskontext einer Activity
für Mandant und Installation vor dem Lesen der Liste, den Vorrang der Initialisierung und die Logmeldungen.
Die Fälle trennen unabhängige und geschachtelte Aufrufe, prüfen die Vererbung auf Plattform- und virtuelle Threads
und übergeben nach Rückkehr und Ausnahme auf denselben Threads erneut.
· seit slice-776

`TenantAllowlistInputTest` in `blf-catalog` prüft an der Übernahme über den Aufbau im Speicher den Urheber im Ereignis,
den Logeintrag je Übergabe und die ausgeschlossenen Zeichen von `keyId` und `principal`, danach eine Aktivierung gegen
den bisherigen Stand. Das Audit des Aufbaus weist ein Ereignis ab, das `AuditJson.requireAppendable` nicht zulässt.
· seit slice-782
`TenantAllowlistInstallationTest` prüft die Übernahme für die Installation: Kennung, Stände, Ereignis und Kette,
Abweisung, Fehlschlag mit Sperre, Konflikte und die Trennung vom Mandanten. `TenantAllowlistOrderTest` beginnt eine
Aktivierung, während die Übernahme desselben Mandanten vor dem Schreiben hält. Speicher ist der Aufbau im Test; das
Verhalten zweier Instanzen an PostgreSQL führt `TenantAllowlistInstallationPostgresTest` in `make e2e-embedded`.
· seit slice-743

Die Installationsprüfung meldet Audit-Daten ohne Mandantensatz und verwirft bei Registerfehlern alle Befunde.

## Ablage beim Start

Die Engine prüft Länge und Zeichen der Entscheidungsreferenz für Richtlinie und Konfiguration getrennt.
Die Komposition prüft Portpflicht, Zustandswechsel, Rückstand ohne Transport und den Lesefehler nach dem
Wiedereinschalten. Eine fremde Installationskennung scheitert bei vorhandener Abschaltzeile, nach einem Lesefehler
ohne diese Zeile und nach erfolgreichem Wiederanschluss. Im Speicher stehen die
Restore-Schritte und der Abbruch beim Schreiben des Zustands oder des Installationsereignisses unter Test.
Das Testkit prüft die Begründung der Abschaltung im Lebenszyklusvertrag mit eingespielten Verletzungen.

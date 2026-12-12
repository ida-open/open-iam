# `make durchstich` — PostgreSQL-Integration der Referenzanwendung prüfen

## Vertrag

`make durchstich` fährt die Persistenz- und Verwendungspfade der Referenzanwendung gegen PostgreSQL
aus Docker Compose. Der Lauf erzeugt das Schema aus den gepinnten Modulressourcen und wendet es
auf die Datenbank des Laufs an. Die Durchstichtests verwenden den veröffentlichten JDBC-Port.
Der [Skripteinstieg](../../tools/repo/durchstich.sh) hält Aufbau und Abbau der Umgebung zusammen.

Das Modulschema des Katalogs liefert die Regelpakettabellen für den Bestandsaufbau und den Registry-Aufbau.
Die Registry-Proben installieren das aus den registrierten Snapshots erzeugte Schema. Der Text-Upgrade-Fall liest die
historischen Ausgangs- und Zielstände der Registry ein und lässt d-migrate das Upgrade erzeugen. Er prüft
Katalog und Altwerte nach einem Abbruch und nach erfolgreichem Commit.
Er beobachtet Gleichheit, Seitenbildung und die Eindeutigkeit am Port.
Der [Registry-Upgrade-Einstieg](../../docs/referenzanwendung/registry-text-upgrade.md) verwendet denselben Runner.
Die Tests prüfen die Objekt- und Relationsports sowie einen Bestandsausschnitt aus dem Legacy-Aufbau.
Die Herkunftsprobe prüft die gebundene Version und das tatsächliche Ereignis bei Anlage, Änderung und
Neuberechnung, Rollback mit Outbox, Lesefehler, den getrennten Altbestand, Schutz und Löschung. Die
Legacy-Historien erhalten die Herkunftsspalte über die erzeugte Differenz ihrer neutralen Schema-Projektion.
Der Upgrade-Nachweis prüft beide physischen Katalogprofile am gebundenen Installationseinstieg. Ein abweichender
Zielkatalog rollt die Hinzufügung zurück. Der dedizierte Objektport schreibt mit delegiertem Objektspeicher über
den ausdrücklich gebundenen Herkunftsport. Der Typ `audit_history` lässt seine Objekttabelle unverändert.
Ein Teilplan für eine Historie wird gegen beide vollständigen Kataloge vor DDL abgewiesen.


Textlisten speichern U+0000-haltige Elemente als JSON-Objekt mit Textstücken. Gewöhnliche Elemente bleiben JSON-Strings.
Der Registry-Speicher liest beide Formen als unveränderte Textliste zurück. Der Fachwert und seine Gleichheit sind
über Live-Werte, Zustandshistorie und COLUMN-Auswahl beobachtbar.
Die Dezimallistenprobe belegt exakte JSON-Strings je Element, die Abweisung nichtkanonischer
Werte und den unveränderten Speichervertrag für Text- und Ganzzahllisten. REG-E2E-016 liest
sortierte Mehrfachpfade bei umgekehrter Kennungsvergabe, einschließlich leerer Listen und
mehrfach erreichter Ziele. Sie vergleicht Objektspalte und Historie vor und nach Neuberechnung.
Die Prozessprobe belegt für ein unbestimmtes Attribut `EVALUATION_BASIS_DORMANT` und das Ende vor dem Folgekommando.

Die Zulassungsprobe weist die Aktivierung eines vorbestehenden Entwurfs mit unzulässigem Rückkehrbereich ab.
Der Katalog erhält aktiven Stand und Entwurf, erfasst die Abweisung und berücksichtigt weiterhin den
Abhängigkeitsgraph des bereits aktiven Stands.

Der BLF-Modellfall startet mit einem neutralen registrierten Typ, übernimmt die Freigeberliste und aktiviert signierte
Mandantenmodelle. Er prüft Policy-Entscheidungen auf Objektwerten, Attributschutz, Abweisungen und Lade-Audit.

Die Probe für rechtewirksame Objektbefehle prüft Objekt und eingebettete Kundenrelation mit produktiver
Principal- und Rollensicht. Sie beobachtet den Rollback bei eigenem Vorteil und die erneute Sperrwahl
nach der Aktivierung eines Modellstands oder eines Regelpakets über eine zweite Verbindung, die Versuchsschranke
bei weiteren Standwechseln und die Weitergabe offener Urheber tatsächlich gelesener Kanten und Endobjekte beim
Rückschreiben. Anlegen mit eingebetteten Relationen gelingt, wenn es allein am neuen Objekt ein Recht gibt, und
wird abgewiesen, wenn es über das neue Objekt ein Recht an einer bestehenden Identität gibt. Die erste Bestimmung
eines berechneten Attributs aus der Anlage schreibt mit allein deren Urhebern ohne Vermerk zurück.
Löschen und die Relationsbefehle laufen unter aktivem Modell je einmal zulässig und einmal abgewiesen zu eigenen
Gunsten. Zulässig sind das Anlegen und Entfernen einer Relation an eine andere Identität und das Löschen eines Objekts
ohne Weg zum Handelnden, mit erhöhtem Rechtezähler, Outbox, Aufzeichnung und Audit `EXECUTED`, die Relationsbefehle
auch mit Auftrag. Abgewiesen mit unverändertem Bestand und Audit `REJECTED` sind das Anlegen einer Relation an die
eigene Identität, das Entfernen einer Relation, das ein Verbot des Handelnden entfallen lässt, und das Löschen eines
Objekts, mit dem ein Verbot des Handelnden an einer anderen Identität entfällt.
Je Quelle eines abgeleiteten Rechts aktiviert ein eigener Fall ein Modell, in dem deren Regel die einzige mit
Berechtigung ist: Gruppenmitgliedschaft und Vorgesetztenverhältnis über Prüfrelationen, die Abteilung über
`x_department` der Identität. Abgewiesen mit unverändertem Bestand und Audit `REJECTED` sind der Gewinn eines Rechts
und der Wegfall eines Verbots des Handelnden am Objektbefehl, bei Gruppe und Vorgesetzten auch der Gewinn über
`createRelation` und der Wegfall über `deleteRelation` und über das Löschen des Objekts, das die Relation trägt.
Dieselben Änderungen für eine andere Person mit derselben Berechtigung gelingen mit erhöhtem Rechtezähler, Outbox,
Aufzeichnung und Audit `EXECUTED`, an Objektbefehl und Relationsbefehlen mit Auftrag. Über den Principal der vom
Handelnden verantworteten Dienstidentität, über einen zweiten Principal seiner Identität und zugunsten der
Dienstidentität werden abgewiesen: an Gruppe und Vorgesetzten der Gewinn am Objektbefehl und über `createRelation`
und der Wegfall über `deleteRelation` und über das Löschen, an der Abteilung Gewinn und Wegfall am Objektbefehl.
Die Hintergrundverarbeitung läuft unter einem Modell ohne Erlaubnis für Rückschreiben und Zuweisung, mit einem
Regelpaket aus zwei berechneten Attributen und einem Prozess, der aus dem Ereignis des ersten Rückschreibens eine Rolle
zuweist. Statt des `DesiredStateRecorder` meldet die Zuweisung an einen Teilnehmer im Speicher. Setzt der Handelnde
die Abteilung einer anderen Identität, wirken beide Rückschreiben und die Zuweisung samt Relation `role_assignment`
und Audit `EXECUTED`, und die Ereignisse der Rückschreiben tragen ihn als Urheber. Setzt er die eigene, weist
die Zuweisungsschranke den Prozessbefehl aus dem Ereignis des ersten Rückschreibens ab (Instanz `FAILED`, Audit
`REJECTED`). Nachdem ein Prozess aus der Änderung einer anderen Person ihm die Rolle zugewiesen hat, wird das zweite
Rückschreiben mit seinen Urhebern abgewiesen: Der Wert ist unbestimmt, mit Vermerk und Audit `REJECTED`.

Die neutrale Neuberechnung belegt aus dem registrierten Schema die Rechtezählermodi beider Modellstände,
Modellwechsel während der Vorbereitung, Kausalbelege aus Objektport und Outbox, den wertfreien Update-Audit
sowie die abgewiesene Schreibtransaktion mit unverändertem Befehlsledger und die gezielte Entfernung erledigter
Job-Bezüge. Ein erlaubter No-op und sein Replay erzeugen zusammen einen Ledger-Eintrag. Der Writer-Fall prüft die
Thread- und Transaktionsbindung des Handles für ein unverändertes Update.

Das Ladeaudit von Prozess und Aktivierungsarbeit prüft gebundenen Paketstand, Korrelationskennung,
Rollback bei Ausfall der Audit-Datenhaltung und die ausbleibende Fachwirkung beim nächsten Versuch.
Nach Ende der letzten Prozess-Lease prüft der Fall die gemeinsame Festschreibung von Abweisung und Endzustand.

Die Principal-Probe beobachtet die vorgelagerte Auflösung am Objektlesepfad, das Abweisungs-Audit,
die Ruhenssicht und die Sperre am Zuordnungszähler. Weitere Fälle belegen die gespeicherte
Mandantenzeitzone und die Typregistratur an der Relationsliste. Der Installationslauf erzeugt
die exakte Gleichheitsregel für lange Principal-Paare. Der RecordStore weist das doppelte Tupel
auch mit einer zweiten äußeren JSON-Kodierung ab.
Das registrierte Identity-Profil startet mit gebundener Schlüsselverwahrung und TLS-geprüftem Archiv.
Die Probe prüft fehlende Startbindungen, Ausfall der gebundenen Ablage, Restore-Pflicht bei
einem vorhandenen Vermerk oder einer archivierten Löschung, die fachliche Personenanlage mit initialem
Lifecycle und Replay sowie die erfasste Abweisung einer
direkten Organisationsanlage und die Wartekante am Zähler. Der gebundene Anwendungsfall prüft die
Berechtigung, erfasst die Anlage einer Wurzel und weist beim Replay eine einmalige Revision nach.
Die erlaubte gewöhnliche Relation
schreibt den erhöhten Zähler und ihren Ruheeintrag im selben Commit. Das erzeugte
d-migrate-Upgrade fügt die Revisionsdatensätze hinzu und erhält bestehende Identitätsdaten.
Der Quellschutzfall prüft Wertgleichheit und wertfreies Audit. Der fachliche Urheber steht in
Versionsherkunft und Outbox. Die pseudonymisierte Abfrage prüft deterministische Form und Token mit
beibehaltenem Objektstand, Tresorverweis und Befehls-Replay. Eine gewöhnliche Änderung führt das vorhandene
Token mit einem zusätzlichen Versionsverweis fort. Ein beim Provider fehlender erfasster
MAC-Schlüssel beendet den Vergleich wertfrei, auch wenn die gespeicherte Form weiterhin berechenbar ist.

Die Schlüsselbestandsprobe liest erfasste gebrauchte MAC-Schlüssel auch nach erneuter Komposition.
Sie prüft den leeren Beginn, den Rollback der ersten Siegelzeile, die Wartekante konkurrierender Bindungen
und den abweichenden Provider-Stand. Das neutrale d-migrate-Upgrade fügt die beiden Zustandstabellen hinzu
und erhält vorhandene Betreiberbindungen.

Die Access-Probe liest Rollenberechtigungen im halboffenen Gültigkeitsintervall.
Sie beobachtet vorgemerkte Zugriffe bis vor Ablauf ihrer Gültigkeit sowie Mandantengrenze, Rolle und Identität
in beiden Richtungen, Ruhen nach einem Zuordnungswechsel und die Fehlerweitergabe bei nicht lesbarer Quelle.
Der Upgrade-Fall lässt d-migrate die Differenz der Access-Modulschemas erzeugen und liest eine Zuweisung aus
dem Altbestand weiterhin als unbefristet. Die ISO-01-Kataloge für Rollen, Vormerkungen und Verantwortung
laufen am PostgreSQL-Bestand. Die Fixture liefert offene Anträge über den Antragsvertrag und zählt
JDBC-Statement-Aufrufe.

Die Lösch- und Relationsfälle beobachten PostgreSQL-Wartebeziehungen zweier Objektbefehle. Sie prüfen den
Digest-Entzug für abgelaufene und während der Löschplanung geschriebene Wertbefehle sowie die erste
Objektzeilensperre gegenläufiger Relationen. Der Legacy-Aufbau prüft Berechtigung und Pflichtteilnehmer bei
fehlender Relationstabelle. Ein Modellreplikat lässt Objektports erst nach geprüfter Anbindung zu.

Der Löschbereinigungsfall hält ein Token über mehrere Versionen und zwei Objekte und beobachtet den Zähler
nach beiden Löschungen. Ein erzwungener Audit-Fehler prüft den Rollback von Historie, Gleichheitsformen, Tresor,
offenen Urhebern, Berechnungsvermerken, Digests, Outbox und Löschprotokoll.
Die Bereinigung umfasst skalare und portable Neuberechnungsvermerke. Die Speicherprobe liest beide JSON-Formen
und belegt Wertgleichheit für unterschiedliche Dezimal- und Textkodierungen. Einzelne UTF-16-Surrogate
weist der Speicher beim Lesen und Schreiben zurück. Weitere Fälle belegen die Versionsprüfung,
die Seitengrenze hinter einem gelöschten Schlüssel und die mandantenbezogene Bereinigung.
`PortableRecalculationBlocks` liefert alle bestimmten Objektwertformen aus der bestehenden Textspalte.
SQL-NULL, skalare JSON-Werte und die Pseudonymform behalten ihre Kodierung. Portable Werte tragen einen
Typ- und Formatmarker. Die bisherigen Leser geben darstellbare Zeilen zurück und weisen portable Zeilen
außerhalb ihres Wertebereichs ausdrücklich ab. Die Prüfung zur Erstbestimmung und der Objekt-Löschpfad
lesen über die portable Fähigkeit, wenn der Speicher sie anbietet.

Ein wartender wertfreier Auftrag schließt anschließend ohne Rückschreibung ab. Beim Rückschreiben auf ein
bestehendes Objekt zählt der Worker
das beibehaltene Token in derselben Transaktion als weiteren Versionsverweis. Eine nicht verfügbare
Referenzerhöhung liefert `PSEUDONYMIZATION_UNAVAILABLE`, rollt die angelegte Objektversion zurück und
erhält die vorherige Referenzzahl.
Eine PostgreSQL-Sperrprobe hält die spätere von zwei Urheberzeilen.
Sie beobachtet, dass die Löschung an dieser Zeile wartet und der Workerabschluss am anderen Objekt an der früheren
Zeile auf die Löschung wartet. Anschließend schließen beide ihre Transaktionen ab.

Die lokale Neuberechnung ändert ein Endattribut über den öffentlichen Objektport. Der Vorwärtsscan des
Testaufbaus belegt die Sollmenge der Aufträge über mehrere Seiten eingehender Kanten. Der Lauf prüft
Mandantentrennung, Ursachenversion, Urheber, Wiederholung, Rollback und das Rückschreiben des Workers.
Der Calculation-Fall verwendet dieselbe PostgreSQL-Komposition ohne Messaging und mit verifiziertem
Broker-Eingang. Er vergleicht Aufträge, offene Urheber, Ergebnisse und den wertfreien Rückschreib-Audit.
Die gemeinsame Löschung mehrerer Schritte prüft die unterschiedlichen Auftragsmengen aus lokalem Vorherbild
und Broker-Lesestand sowie das gleiche Endergebnis. Weitere Fälle prüfen Mehrfachzustellung und eine vor der
Zustellung gelöschte Quelle. Die Zustellung einer Blatt-Anlage erreicht die inzwischen verbundene Wurzel
mit einer eigenen Ursache; der Relationsauftrag bleibt getrennt.

Der Auftragsspeicherfall verwendet UUID- und Paketursachen in derselben Tabelle. Er prüft ihre Trennung und die
Einmaligkeit beim konkurrierenden Schreiben. Der separate d-migrate-Plan für diese Tabelle prüft den Zielkatalog,
den Erhalt alter UUID-Aufträge und den vollständigen Abbruch eines Rollbacks mit vorhandener Paketursache.

Der Rückschreibvorrang prüft zwei Replikate mit PostgreSQL. Die Probe belegt die Bestätigung desselben Werts bei
wartender alter Vorbereitung, den alten Auftrag bei ausstehendem Nachfolger und die Grenze durch eine entfallene
Regel. Sie prüft außerdem Marker-Tilgung bei Objektlöschung, Rollback beim Lease-CAS und die Verarbeitung alter
Aufträge mit erhaltener oder fehlender Quittung nach dem neutralen Schema-Upgrade. Der produktive
Upgrade-Einstieg weist überlappende Altaufträge, historische Cursor und einen vorhandenen Zielnamen
im Schema ab. Eine vorinstallierte leere Zieltabelle verdeckt den Konflikt im Altbestand nicht. Der direkte Portfall
fängt den Konflikt unter der Objektsperre ab und liest die Marker vor und nach Commit.

Der Audit-Verifier prüft Ketten und Schlüssel je Geltungsraum mit einem schreibfreien Datenbank-Lesebild.
Die Fälle prüfen Altwerte, feste Signaturvektoren nach PostgreSQL-Rücklesen, signierte Anker nach Kürzung,
das ungeschützte Fenster bei verändertem Kopf und einen Archivwechsel. Die Betreiber-JVM belegt ihre
Statuscodes bei reiner Fristüberschreitung, beschädigter Datenstruktur und SQL-Ausfall.

Die Paketaktivierungsprobe beobachtet offene Aufträge je betroffenem Typ, die Materialisierung mehrerer Regelstände,
das Fortsetzen im neuen JVM-Prozess nach erzwungenem Prozessabbruch und den Rollback von Paketaktivierung oder Gruppe.
Sie prüft außerdem Initialisierungsgrenze, Sperrordnung und eine veränderte historische Quittung.

Der Prozessfall aktiviert ein signiertes Paket und löst die Instanz aus einer Rollenzuweisung aus. Er liest Paketstand,
Identität und Outbox-Kennung aus PostgreSQL und wiederholt den Start mit derselben Zeile. Nach Aktivierung eines
Folgestands ohne diese Definition bleibt die nächste Zuweisung ohne weitere Instanz dafür. Der gezielte Schrittaufruf
lässt eine andere fällige Instanz unverändert. Im Adapterbetrieb liest ein Wake-Aufruf die festgeschriebene Vormerkung
aus PostgreSQL. Konkurrierende Worker übernehmen dieselbe Generation einmal. Ein ausgefallener Aufruf bleibt bis zur
Lease-Wiederaufnahme vorgemerkt. Der Fristfall liest vor und nach Fristende vorgemerkte Ereignisse über eine neue
Prozesskomposition. Die mandantenübergreifende Bereinigung erreicht nach einem Speicherfehler den nächsten Mandanten und
meldet anschließend den Fehler. Die Prozessrechteprobe läuft mit aktivem Modell und zugeordnetem Principal. Die
Verarbeitung weist die Rolle einer Identität zu, die nicht dem Auslöser gehört, der Identität des Auslösers nicht, und
beendet eine fremde Zuweisung, aber keine, deren Ende ein Verbot gegen die auslösende Person aufhebt. Beide Abweisungen
enden ohne Wiederholung in `FAILED`. Eine Erlaubnis mit einem Berechtigungsnamen der Rolle hindert das Beenden nicht.
Die Fälle zu Zuweisen und Beenden prüfen Zuweisung, Relation, Ereignis, Audit und `assignmentRevision`, die Fälle zur
Erlaubnis und im Kontext `PROCESSING` das Ergebnis der Prüfung. Dazu kommen ein erneuter Lauf desselben Schritts mit
derselben `commandId` ohne zweite Wirkung und der Rollback beim Scheitern des Sollzustands. Im Kontext `PROCESSING`
lässt der Rechtevergleich allein das Beenden nicht beendeter Zuweisungen zu; jedes weitere Delta, ein Verlängern und
eine schon beendete Zuweisung sind `POLICY_UNAVAILABLE`. Die Prozesslesesicht prüft Mandant und Objektleserecht, bindet
den Cursor an die Filter und liest auch bei einer Abweisung ohne fachliches Audit. Der Wartefall verbraucht eine
Vormerkung aus der Zeit vor der Instanzanlage, setzt die Timerfrist und bereinigt nach Ablauf die erwarteten Ereignisse.
Eine Wake-Quittung trifft auf eine neuere Cancellation-Vormerkung, die anschließend an den Adapter geht. Die
Prozessvormerkung, der Broker-Eingang und die Bereinigung verwenden dieselbe konfigurierte Aufbewahrungsfrist. Der
native Datensatz-Vorschritt und die von d-migrate erzeugte Prozessergänzung erhalten den Altbestand. Der
Katalogvergleich erfasst die bestehenden und neu ergänzten Tabellen samt Spalten, Constraints und Indizes.

E2E-046 prüft in der lokalen und der brokergebundenen Referenzkomposition die installierte Korrelationsform
an neuen Objektbefehlen und die buchstabengenaue Speicherung in Outbox, Audit und Prozessinstanz.
Nach einem Neustart ohne Tokenform wecken beide Referenzprofile die wartende Instanz mit derselben Referenz.
Das lokale Profil verbraucht den vor dem Neustart gespeicherten Treffer. Das Brokerprofil nimmt das zuvor
erzeugte Änderungsereignis mit Token-Kennung am regulären Eingang an. Bei einer UUID wartet die Instanz nach
einer Änderung mit abweichender Schreibung weiter und beendet sich nach der Änderung mit derselben Zeichenfolge.

Die Brokerkomposition registriert Prozess- und Calculation-Abonnement an einem Eingang. Eine echte, gespeicherte
Objektänderung startet über die Prozessrolle eine Instanz und erzeugt über die Calculation-Rolle einen Auftrag.
Erneute Zustellung wiederholt keine Wirkung. Der Start mit Prozessrolle erfordert eine Brokerbindung.

Die Probe des Broker-Eingangs verwendet den Kernport, den Outbox-Writer und PostgreSQL. Sie prüft
Digestfelder, Frist, alte Prüfwerte, Rollenfilter und den Ausgang einer Verarbeitung vor und nach dem Commit.
Eine Rollenprobe bindet den Adapter über dieselbe Typdeklaration. Sie prüft die gesperrte Aufnahme vor
erfolgreicher Brokerprüfung und eine einzelne erfolgreiche Adapterprüfung unter Konkurrenz. Der Lauf hält
nach dem Wechsel nach `SHUTTING_DOWN` vor dem Stoppsignal an und prüft dort den Aufnahmestopp.
Ein am Commit gehaltener Zustellversuch liefert vor `CLOSED` nach dem Commit `ACKNOWLEDGE`. Ein
zweiter Fall schließt den Lebenszyklus vor dem Commit, erwartet `RETRY` und stellt die Nachricht an
eine neue Komposition zu. Der persistente Beleg des Testhandlers belegt die einmalige Wirkung.
Synthetische Teilnehmer belegen die getrennte Zustellung an Prozess- und Neuberechnungsanschlüsse.
Ein erklärter Verbraucher meldet einmal `RETRY`. Die Wiederholung ruft beide Verbraucher erneut auf,
und ein Verbraucher benutzt nach der Trace-Prüfung seine eigene Transaktion.

Der numerische Durchstich aktiviert signierte Regelpakete und liest die berechneten Objektversionen.
Er prüft die exakte Auswertung gemischter Ganzzahl- und Dezimalwerte, Rundung, Extremwerte und leere
numerische Sammlungen. Rechenfehler lassen Objektversionen und Outbox unverändert. Der produktive
Schritt-Evaluator meldet den Fehlercode am gespeicherten Stand. Ein signierter Policy-Stand prüft
dieselbe Gleichheit mit Dezimalwerten aus PostgreSQL und die Snapshot-Grenzen seiner Prüffälle.

Die PostgreSQL-Policy-Proben verwenden einen signierten Modellstand, persistierte Rollen und
Relationswege. Sie prüfen Leserichtung, Seiten, ruhende Kanten, Mandantentrennung und einen
zweiten Commit zwischen Modell- und Graphlesung sowie den regulären Objektport. Signierte
Prozess- und Zeitregeln und fehlende Relationsziele belegen Entscheidung und Fehlerpfade.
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
bleibt `RUNNING`; Träger ist slice-246. Ein Prozessbefehl auf eine Beziehung des Objektmodells ist nicht belegt, die
Objektkomponente bindet für Prozesse keinen Relationsbefehl.
Aufrufe gegen einen laufenden Keycloak-Server gehören zu `make durchstich-keycloak` und
`make durchstich-ganzer-weg`. Der Release-Nachweis folgt den zugehörigen E2E-Fällen und Gates.

## Ausgabe und Ausgänge

Gradle schreibt JUnit XML unter `referenzanwendung/build/test-results/durchstichTest/`.
Exit 0 gilt für einen abgeschlossenen erfolgreichen Lauf. Bei Fehlern in Schemaaufbau oder Compose
endet das Skript mit dem Status der fehlgeschlagenen Anweisung. Testfehler meldet Gradle mit Fall
und Fehlerursache.

## Sperren

Docker Compose muss den gepinnten PostgreSQL-Dienst starten können. Der Lauf wartet auf dessen
Bereitschaft und benötigt das erfolgreich erzeugte und eingespielte Schema. Jeder Lauf erhält
einen eigenen Compose-Projektnamen. Beim Ende räumt das Skript dessen Container, Netz und Volumen auf.

## Bindung

Durchstich außerhalb von `make gates` nach
[ADR-0071](../../docs/plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
Die Spezifikation führt die Verträge zu
[Persistenzports](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler),
[RecordStore](../../spec/specification.md#spec-446--datensätze-und-recordstore),
[Freigeber-Übernahme](../../spec/specification.md#spec-336--übernahme-der-freigeberschlüssel) und
[Betreiberbindungen](../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber).

Der PostgreSQL-Durchstich für das Nachholen offener Neuberechnungen prüft fehlende und abgelaufene Outbox-Zeilen,
eine vorhandene unversandte Zeile, Gruppenrest, ruhende Mandanten und erneute Zustellung. Er liest Aufträge, Urheber
und berechnete Werte aus der produktiven Calculation-Komposition. Zwei Sperrproben beobachten die Quellreihenfolge
nach Typ und Kennung und die einmalige Auswahl einer Änderung ohne Quellenzeile.

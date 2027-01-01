# `make contract-test` — Vertragsberichte mit Prüfnachweis zusammenführen

`BLR-SC-03` prüft auch die Abweisung einer unbekannten oder für `evaluate` ungeeigneten Regelkennung.

## Vertrag

Für `audit-log` umfasst `PERS-CT-07` auch eine Kette aus bisheriger und ausgelassener Prozessauswahl. Der Fall
prüft die gelesenen Entwürfe, die feste Prüfsumme der ersten Auswahl, den Anschluss der zweiten und ihre
vollständigen kanonischen Bytes ohne Attribut und Wert.

Für `target-connector` laufen die Fälle des Connector-Vertrags am Fake-Connector des Testkits: Lesen, Schreiben, Lesen
je Operation samt mehreren Einträgen und Mitgliedern, deaktivierten Objekten und der Wirkung leerer Felder und
Mitgliedermengen, nicht beschriebene Operationen, Bestandsseiten, Zugangsdaten in Antworten und Fehlertexten je
Zielaufruf, Deskriptor, Kontext des Nachweises, Schreiben allein des genannten Mitglieds, Eingriffe nach dem letzten
Lesen und vor einer Sperre, Werte, die das Ziel nur ersetzt, Anlage neben einem vorhandenen Objekt und Inhalt
außerhalb des Deskriptors (`SPEC-682` Nr. 2). Die Wirkung eines `apply` vergleichen die Fälle mit dem Lesen und dem
Bestand des Connectors und mit dem Inhalt am Ziel; lief ein Vorgang nicht, ist die Zeile nie `PASS`. Ein Fall ist
`ERROR`, wenn eine seiner Zeilen nicht ausführbar war, sonst `FAIL`, wenn eine scheitert. `teil` nennt nicht
anwendbare und entfallene Zeilen mit ihrem Grund. Zu einer Ausnahme steht allein hier die Stelle statt der Meldung;
die übrigen Ports nennen weiter Klasse und Meldung. · seit slice-824

Die Fälle für `CalculatedValuePreview` prüfen die Einträge der ausgewerteten Attribute, auch bei Zeitablauf.
Die Fälle für `RightsChangeGuard` prüfen die Modellangabe getrennt von Entscheidung und Akteurspositionen.

`BackgroundWorkScenarios` prüft bei reiner Sammelarbeit den Geltungsraum der Installation und die Abweisung vor
`READY`. Die Fälle mit Mandantenarbeit nennen deren Fehlen im Teilvermerk. Am Kern und am Double für die
Sammelarbeit prüft `make test` die Menge dieser Vermerke. Am Kern vergleicht es nach jeder Abweisung in
`BGW-SC-05` und `BGW-SC-08` alle Spalten einschließlich Fensterende und Höchstzahl.

Bei Broker, Observability, Quelle und Ziel erreichen unerwartete Ausnahmen die gemeinsame Einstufung.
Der Bericht unterscheidet den Fehler des Mittels in `TGT-CT-06` von der verlorenen Antwort des Ziels.
Ein erwarteter Fehlercode der Quelle und die Abweisung einer ungeeigneten Brokerkonfiguration erfüllen
das jeweilige Orakel. Fehler der Transaktion mit `UNAVAILABLE` oder `OUTCOME_UNKNOWN` ergeben `ERROR`.

Bei `MSG-CT-10` nennt der Bericht ausgelassene Prüfungen auch dann, wenn der geprüfte Teil scheitert.
Nach dem Lesefehler in `TGT-CT-01` ist das Ziel wieder lesbar. Die Brokerprobe verlangt laufende Verbraucher,
Leserecht, verfügbare Ziele und alle verbliebenen Knoten. `MSG-CT-14` entfernt den führenden Knoten dauerhaft.
Die Brokerfälle versuchen die Wiederherstellung auch dann, wenn das Mittel beim Auslösen der Störung wirft.
Bei Observability sind Ausnahmen aus Export und Kontextmittel auch im Hintergrund Fehler des Aufbaus.
Die Berichte erfassen die Probe der Testinstanz vor und nach dem Fall, etwa beim Broker im Speicher.
Fehler der Brokersteuerung und der Vorbereitung von Schlüsseln und Rollen sind Fehler des Aufbaus.
Der Quellenvertrag setzt die Testdaten nach dem simulierten Ausfall vor der Nachprobe wieder ein.
Eine ausgefallene Instanz führt zu `ERROR`, ein vorher erkannter Vertragsbruch bleibt `FAIL`.

`PRS-CT-01` liest die Vormerkungen im selben Mandanten vor und am Ende einer Vormerkung. Die zweite,
später endende Vormerkung bleibt sichtbar.

Die Vorschau unterscheidet den Ablauf der Rechenzeit vom Verbrauch des Aufwandskontos. Der Fall prüft
`TimedOut` über den Vertrag des Speicherdoubles.

PERS-CT-20 unterscheidet vier Formen der Versionsherkunft. Die bestätigte Menge bleibt bei Wiederverwendung des
Eingabesets lesbar. Der Fall prüft Rollback, Mandantengrenze und Löschung.

Der Vertragslauf `stand-cause-store` (PERS-CT-29) prüft Einrichtung, transaktionale Urhebervereinigung,
Mandantengrenze, reguläre Objektanlage mit der exakten Positionsmenge und Anlageurhebern samt gemeinsamem
Rücklauf von Objekt und Erstträgern, die benannte Objektänderung einschließlich gleicher Werte, Entfernung,
Historie, ungenannter Positionen, Versionskonflikt und Rollback sowie neutrale fehlerhafte Zuordnungen und
Nachzustände mit unberührtem Objekt, Historie und Trägern, Kantenanlage und
Löschung, typgebundene Objektträgerentfernung von Anker, Attribut und Kantenmenge bei erhaltenem Nachbarbestand
und Erasure. Bei einer Zuweisung belegt er die Entfernung über
beide Objektbezüge. Die Verknüpfungslage übernimmt den Identitätsanker, vereinigt die Ursachen in beiden
Mandanten, übersteht Rollback und entfällt mit ihrer Identität. Die Angebotslage beginnt bei OPERATION, bleibt je
Art und Mandant getrennt und übersteht Objektlöschung sowie konkurrierende Vereinigungen. Die Schutzlage trennt Typ,
Mitglied und Mandant, beginnt ebenfalls bei OPERATION und übersteht Objektlöschung und konkurrierende Vereinigungen.
Die Bestätigung prüft je Stand die exklusive Sperre, die erstmalige Anlage, den Vergleich unter der Sperre,
die Bestätigenden nach wiederholter Bestätigung und die Versionsgrenze bei eigener und geerbter Menge.
Nach einem abgefangenen Konflikt scheitern leere und belegte Abfrage sowie der Commit mit einem Programmfehler
ohne festgelegte Ausnahmeklasse. Das gilt auch bei fehlender Sperre und Versionsangabe an einer Kantenmenge.
Bei Ausfall der Transaktion nach SPEC-087 bleibt die erwartete Abweisung unbeobachtbar.
Das gilt auch für die konkurrierende Arbeit und die Prüfung des Geltungsraums.
Bei der Abweisung ohne Sperre, beim widersprüchlichen Update und beim fremden Mandanten muss die
Ausnahme des geprüften Speicheraufrufs unverändert zurückkommen. Der Abschluss nach Konflikt zählt
erst, wenn der Vergleich oder die Anlage den Konflikt gemeldet hat und beide Folgeabfragen geprüft sind.
Bei fehlerhaften Urheberangaben gilt der Programmfehler, bei nichtpositiver Löschgrenze die
vorgeschriebene `IllegalArgumentException`.
Die Suche prüft die Seitenfolge, das einzeln unbekannte Attribut und die Ersatzmengen.
Bei `UndeterminedValue` bleiben Wert und Historie erhalten.
Der Fall beobachtet auch konkurrierende Schreiber, Rollback,
Mandantengrenze und das Entfernen aller Angaben mit dem Träger.

`make contract-test` führt die Berichte der Port- und Modulvertragsfälle aus `make test` zusammen.
Maßgeblich sind der aktuelle Testabschluss, die Herkunftszeile je Testkit-Modul und der Stempel
mit demselben Eingang. Der Bericht hält die Zuordnung zu Modul und Port sowie Teil-Vermerke fest.
Je registriertem Fall des Policy-Katalogs trägt der Bericht die Ausführung am Double und an `TenantModelPolicy`.
Für `reidentification` nennt er je Szenario `memory` und `core`, auch beim Wechsel des Leserechts und nach
dem Löschen des Objekts. Der Bericht grenzt die am Port sichtbaren Teile von Audit, Scanner und
Schnittstellentest ab. · seit slice-168
Er gleicht jede weitere Adapterkennung mit der Fallmenge des einmal registrierten Katalogs ab.
`RCG-CT-01` prüft `RightsChangeGuard` mit unbekannten Urhebern: gegen jede Identität über einen Weg und ohne Weg, neben
bekannten Handelnden, mit `onlyBy`, ohne Modell, in den unzulässigen Kontexten und im anderen Mandanten.
`PERS-CT-02` beobachtet erneutes Teilen desselben Zählers nach geteilter, ausschließlicher und erhöhender
Bindung mit Gegenanforderung einer zweiten Transaktion bis zur Freigabe.
`PERS-CT-11` lässt zwei Transaktionen denselben nicht geführten Mandantensatz lesen und anlegen; die zweite wartet und
endet mit `CONFLICT`. `PERS-CT-13` liest die Zeitpunkte der Outbox auf die Nanosekunde zurück, `PERS-CT-18` weist das
Ereignis einer fremden Kette aus `seal` ab, auch das einer anderen Installation. `PERS-CT-21` weist Suchwerte ab, die
nicht zum Attribut passen.
Die Fälle von `object-store` zählen über `removeForms` in einer abgebrochenen Transaktion die Gleichheitsformen des
geltenden Stands und die je Wert abgelegten: Ein neuer Wert, eine leere Liste und ein nicht genanntes Attribut lassen
frühere Formen stehen, Löschen, Tilgung und das Entfernen eines Schlüssels nehmen sie mit.
Formen zu einem Attribut, das der Datensatz nicht als Form trägt, weist der Speicher vor jedem Zugriff ab, auch bei
veralteter Version.
`PDS-CT-07` liest `valueEqualityForms` zu jeder Version eines Objekts mit wechselnden Werten, in der Transaktion der
Änderung, im anderen Mandanten mit gleicher Kennung und Form sowie nach dem Entfernen eines Schlüssels und dem Löschen.
· seit slice-631
`PERS-CT-09` schreibt und liest an einer `json`- und einer `biginteger`-Spalte ohne `required` je keinen Wert, die
leere Liste bzw. 0 und einen anderen Wert, mit `insert` und mit `update` von jedem Stand in jeden anderen. In
`expected` trifft jeder der drei Stände bei `update` und `delete` allein sich selbst.
· seit slice-640
`PERS-CT-10` beobachtet einen offenen numerischen Bereich mit Primärschlüssel-Präfix, erster Zeile, Fortsetzung
und leerem Ergebnis.
`VLT-CT-07` bindet einen Tresoreintrag in einer Transaktion: Eine zweite gebundene Lesung und jede ändernde Operation
warten bis zu ihrem Ende und sehen danach den festgeschriebenen Stand, nach Abbruch den vorherigen; `find` und `get`
antworten währenddessen. · seit slice-638
`OCP-SC-05`, `OCP-SC-09`, `OCP-SC-11`, `OCP-SC-12`, `OCP-SC-14`, `OQP-SC-01` und `OQP-SC-05` prüfen das Leserecht an
Objekt, Attribut und Ziel vor dem Ändern, die Antwort bei `HIDE` und `DENY` für ein Attribut, unbekannte Relationen
und nicht deklarierte Relationsarten. `OCP-SC-14` wiederholt dazu jeden Befehl ohne je eines seiner Rechte zum Ändern
und jede Anlage einer Relation ohne Leserecht am Ziel, auch nach dessen Löschen.
`POL-CT-26` prüft die Antwort der Policy zu einem Attribut ohne Festlegung.
· seit slice-820

`OCP-SC-07` prüft bei der Löschung eines referenzierten Objekts den Code `OBJECT_REFERENCED` und das Fehlen
der Kennungen der lesbaren und der verborgenen Quelle in der Meldung. Der Vertragsbericht erfasst den Lauf
am Speicher-Double. `ObjectPortKernelContractTest` führt denselben Fall in `make test` am Kern aus.
`OCP-SC-17` bis `OCP-SC-26` laufen gegen das Speicher-Double und gegen den Kern mit der Formbildung aus `blf-security`:
Werte setzen und entfernen, Wiederholung, Eindeutigkeit und Ausfälle der Schlüsselverwaltung und des Tresors.
· seit slice-317
`OCP-SC-20` (stabil) und `OCP-SC-21` (rückführbar) beobachten dazu zwei Wächter am Port: Bei Anlage und bei Änderung mit
abweichendem, gleichem und nicht verglichenem Klartext erhalten beide dieselbe gespeicherte Form, und fällt die
Formbildung aus, erhält keiner die Änderung. Grenze: Die Wächter lassen jede Änderung zu, und das Speicher-Double nennt
ihnen allein die Objektänderung; Abweisungen prüft `ObjectPseudonymGuardTest` in `make test` am Kern.
· seit slice-832
`OBP-SC-07` und `OBP-SC-08` entfernen Ziele ohne `changedBy` und beobachten Code, Ereignis, Stand, Belegungen und
Entfernungen, danach dieselbe Übergabe mit Principal. Sie laufen gegen das Speicher-Double und gegen
`AdoptOperatorBindings`. · seit slice-602
`PERS-CT-25` entfernt einen Vermerk der Neuberechnung mit veralteter und mit passender `version` und ohne Vermerk,
neben einem zweiten Vermerk desselben Objekts.
· seit slice-434
`ALW-SC-05` und `ALW-SC-06` prüfen für Mandant und Installation, wen das Ereignis bei Übernahme und Abweisung nennt,
wenn `changedBy` den Aussteller `system` trägt, `ALW-SC-06` außerdem ein Nichtzeichen in `keyId` und in `principal`.
Sie laufen gegen das Speicher-Double. · seit slice-782
`AllowlistKernelContractTest` fährt alle Szenarien `ALW-SC` gegen `TenantAllowlist` über den Fakes von `SatzWelt` und
liest Stand und Ereignisse aus Satzspeicher und Kette. · seit slice-743
`TGT-CT-16` vergleicht `matchKey` mit der Vergleichsregel, die der Aufbau des Ziels unabhängig nennt, ohne Zugriff auf
Ziel und Zugangsdaten, und liest den bekannten, den fehlenden und den nicht bestimmbaren Abgleichswert.
Die [Build- und Testanleitung](../../docs/developer/bauen-und-testen.md#tests) beschreibt den Testaufbau.

Der Fall `BGW-SC-07` von `background-work` stört einen Mandanten mit `PERSISTENCE_UNAVAILABLE`, einem anderen Code und
ohne Code. Er prüft für den einzelnen und für alle Mandanten das Ergebnis und ob fällige Einheiten liegen bleiben.
Bei `ALL_TENANTS` müssen die übrigen Mandanten weiterarbeiten.

## Grenze — was das Grün nicht abdeckt

Die Vertragsberichte gelten für die angegebenen Umsetzungen. Der Modelllauf verwendet `TenantModelPolicy` mit einem
Katalog und einer Lesesicht im Speicher.
Teil-Vermerke zeigen die Grenze je Fall. Produktive Adapterpfade belegen die Integrationseinheiten der umgestellten
Adapter (`make integration-test`) und die bestehenden E2E-Targets (`SPEC-542` Anm. 10 Nr. 1). Ein übernommener
Bericht gilt für den vom Stempel erfassten Eingang.
Der Bericht führt `RCG-CT-01` am Double. Gegen `ModelRightsChangeGuard` läuft derselbe Katalog in `make test`; dort
weicht allein der Unterfall mit `onlyBy` ohne unbekannte Urheber ab, und der Test hält genau diese Abweichung fest.
Mit `STICHPROBE` führt `make test` die genannten Einheiten erneut aus.

## Ausgabe und Ausgänge

JSON und JUnit XML liegen unter `build/reports/contract-test/`. `laufstatus` hält den aktuellen
Testabschluss, `herkunft` den Lauf oder die Stempelübernahme je Modul.

| Exit | Bedeutung |
|---|---|
| 0 | Testabschluss und geprüfte Vertragsfälle sind erfolgreich. |
| 1 | Eine Testeinheit oder ein Vertragsfall meldet einen Fehlschlag. |
| 2 | Der Bericht ist fehlerhaft, unvollständig oder ohne gültigen Nachweis, oder ein Fall meldet einen Ausführungsfehler. |

## Sperren

Eine fehlende oder unpassende Herkunft, ein fehlender Bericht, ein offener Belegentzug und ein
fehlender oder ungültiger aktueller Testabschluss verhindern den Summennachweis.
Das [Berichtsskript](../../tools/repo/contract-test.sh) gibt den konkreten Befund aus.

## Bindung

[ADR-0094](../../docs/plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) ·
[ADR-0070](../../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).

PERS-CT-22 und ISO-06 beobachten den vollständigen Long-Rückstand unabhängig von der Seitengrenze,
Mandanteneinträge, bestätigte Einträge, Erasure und Mandantengrenze. PERS-CT-18 trägt die Geltungsraumprüfung.
Der öffentliche Aufbau von PERS-CT-22 öffnet nach dem Einrichten der Daten getrennte Leser mit eingeschränkter
Registrierung. Er vergleicht ihre wirksamen Typen und Relationsarten mit der Anforderung und liest den tatsächlichen
Bestand unter den Objektkennungen beider Mandanten.

Der Vertrag `module-use-store` (PERS-CT-30) prüft in zwei unabhängigen Transaktionen die Bindung eines Moduls,
den Schutz der Arbeit in beiden Räumen bis Commit und Rollback sowie den Nachweis leerer Tabellen unter Ausschluss.
Das Speicherdouble mit wirkungslosem Schutz der Bindung meldet den Fall als verletzt.

Der Vertrag `installation-manifest-store` (PERS-CT-31 bis PERS-CT-33) meldet die vollständige stabile
Verzeichnislesung, den registrierten Nachzustand und tatsächliche Layoutbefunde am Speicherdouble. PERS-CT-33 verlangt,
dass ein leeres Layout ohne Nachweis seiner Herkunft und ein nicht lesbares keinen Leerheitsbeleg ergeben.

Der Audit-Kettenspeicher liefert die Kennungen in Bytefolge. Die Installationsprüfung erkennt eine Kette ohne
Mandantensatz.

Der Katalog von `PseudonymizationRunPort` meldet die Szenarien für `memory` und `core`. Der Teilvermerk grenzt
die Gruppen und das Migrationsereignis vom Port ab. Am Kern arbeitet der Port mit dem Datensatzspeicher.

Der Kern durchläuft die Szenarien von
`BackgroundWorkPort` für `PSEUDONYMIZATION_RUN`. Die Fixture misst entfernte Gruppen und Abgleiche getrennt und hält
die erste Gruppe nach der Übernahme an. Je Szenario zählt der Bericht des Kerns die Übernahmen am Formenspeicher gegen
die abgeschlossenen Läufe im Datensatzspeicher. · seit slice-739

## Konfiguration der Ablage

Der Bericht des Lebenszyklusvertrags umfasst in `FLC-SC-04` bei gebundener Konfigurations-Fixture Länge und
Zeichen der Begründung sowie eine Begründung bei eingeschalteter Ablage.

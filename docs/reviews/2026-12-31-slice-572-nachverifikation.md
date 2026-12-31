# Review-Report: slice-572 — 2026-12-31 · Erste Nachverifikation

**Review-Art:** Verifikation von DoD, Entscheidungen und Plan gegen Code nach Modul 11

**Gegenstand:** slice-572-schreibbindung-und-austragung-von-modulen-bauen.
Hauptzweig-Vorgänger `24c68a5bf168834af71f77c39bc49baf7edfb0fc`, erste Verifikation
`427fcfb6bbc4335ce86f3ac1f9e481be96bd074a`. Eigene Archive des Korrekturstands
`cd894873259829e133d0bd4df1724915c711e0f1`, der Nacharbeit bis
`3c8e6a0dba43ee3393dfa9aad0c69f38f4b758e5` und der Testaufteilung bei
`272f27a37c175ab08ff1d5840473b31080a3d59d`.
Abschließendes Archiv `f521936f7beea27796bbf7787442cef0f1cda412` mit sieben erzeugten Stempeldateien.

**Skill:** `.claude/agents/verifier.md` @ `24c68a5bf` · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-31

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

- Plan slice-572 §§1–8 mit Übergaben und Präzisierungen, Verifikation V-1 bis V-3, drei Codeberichte
  zu F-1 bis F-8, Übergabe des Implementers mit Standvergleichen, Mutationen, XML und Vertragsberichten.
  Urteile des Architect zu K4, Schreibwegen, Quellenidentität, Messung und Übertragbarkeit der Messstände.
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung). SPEC-076, SPEC-121, SPEC-190,
  SPEC-203,
  SPEC-256 Nr. 1 und 5, SPEC-386 Nr. 6, SPEC-428 Nr. 2–8, SPEC-441 Nr. 2 i) und 9, SPEC-446 Nr. 5,
  SPEC-480 Nr. 6 f), SPEC-514 und SPEC-542. ARC-008, ARC-009, ARC-055 und ARC-103.
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md),
  [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md),
  [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md) und
  [ADR-0242](../plan/adr/0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md). Konstruktion aus slice-564,
  Ausschluss aus slice-560, H3, H9, H12 und H13
  aus slice-771, Port- und Sitzungsvertrag aus slice-772.
- `AGENTS.md`, `harness/README.md`, `.claude/commands/implement-slice.md`,
  `v7.0.0` · `regelwerk/modul-11-verification.md`. Keine eigenen Test-, Gate- oder Messläufe.

## Findings

Der Befund betrifft den Zwischenstand `cd8948732`. Er ging vor der formalen Übergabe an Implementer
und Koordination. Die Wiederholung der Klasse aus F-3, F-5, V-3 und F-6 veranlasste den Abgleich
der gesamten Auswahl der tatsächlichen Bestände einschließlich der vorher unbekannten Namen.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-4 | HIGH | Eine gleichnamige temporäre Sicht verdeckt die bisher unbekannte öffentliche Tabelle für die Sichtbarkeitsprüfung. Die Sicht selbst fällt aus der Auswahl der Tabellen und die Veröffentlichung kann die fehlende Zuordnung übergehen. | SPEC-256 Nr. 1, [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 6, K4 und H9 von slice-771 | `ModuleOriginProof.kt` · `AND pg_catalog.pg_table_is_visible(c.oid)` (54 bei `cd8948732`) | ja, `make integration-test-blf-persistence-postgresql` mit der verdeckten Tabelle und der gesonderten sichtbaren Fremdtabelle | Sperrmenge aus abweichendem Bestand |

## Nachprüfung der Befunde und ihrer Gegenstellen

**V-4 ist bei `3c8e6a0db` behoben.** Die Publikation sucht gewöhnliche und partitionierte Tabellen mit
Framework-Präfix in `public` unabhängig von ihrer Sichtbarkeit und erfasst zusätzlich sichtbare Tabellen
im Suchpfad. Beide Alternativen unterliegen der Präfix- und Zuordnungsprüfung. Die Systemquelle ist
`pg_catalog.pg_class`. Unsichtbare Tabellen unbeteiligter fremder Schemata gehören nicht zur Installation.
Die Prüfung bekannter Namen bindet weiterhin die konkreten Relationen. Im Produkt gibt es nur diese Stelle
mit `pg_table_is_visible`. H9 gilt bei Ersteinrichtung, Übernahme, Migration und Fortschreibung.

| Auswahl der Publikation | Öffentliche Tabelle unter temporärer Sicht | Sichtbare fremde Tabelle |
|---|---|---|
| Beide Alternativen | Abweisung P0001 mit Tabellenname und leerem Bestandskatalog bestätigt | dieselbe Abweisung bestätigt |
| Nur sichtbare Tabellen | Fall rot, die Abweisung fehlt | grün |
| Nur Tabellen in public | grün | Fall rot, die Abweisung fehlt |

Die erste Auslassung gehört zur kombinierten Gegenprobe auf `e88ef6e7b`. Die zweite stammt
aus der isolierten Probe zu `3c8e6a0db`. Deren JUnit-Bericht enthält zwei Fälle mit einem gezielten
Fehlschlag. Der Filter ließ die Vertragssuite aus. Die Meldung des Integrationswrappers zum fehlenden
Bericht und Make-Exit 2 belegen die Mutation für sich allein nicht. Die reguläre Einheit lief ungefiltert.

**V-1, K3.** `Basiskomposition.issuerKeyRecord` verknüpft bei jedem Aufruf die interne Bereitschaft mit
der externen OIDC-Prüfung. `AuditIssuerKeyRecord.isRecorded` prüft das Ergebnis vor der Transaktion.
Der aufbewahrte Empfänger meldet zunächst NOT_INITIALIZED bei fehlender externer Bereitschaft.
Die erste zugelassene Abfrage erkennt den Verlust und meldet PERSISTENCE_UNAVAILABLE. Die Folgeabfrage
meldet NOT_INITIALIZED. Die Auslassung jeder Prüfung trifft auf beiden JDKs genau die jeweilige Abweisung.
Ein abgebrochener Versuch mit konkurrierender Archivarbeit prüfte die mittlere Abfrage zu spät.
Seit `bee61ff91` erzeugt das Double den ersten Fehler auf dem aufrufenden Faden. Der produktive
Bereitschaftsverlust gilt weiterhin für die ganze Komposition.

Erneut verfolgt wurden die ausgereichten Empfänger beider Kompositionen für Objekt- und Laufzeitoperationen,
Person und Organisation, Schema, Katalog, Allowlist, Betreiberübergabe, Aussteller, Pseudonymisierung,
Neuberechnung, Ereignisse, Prozess, Broker und Provisionierung. Die Identity-Lesesicht reicht den geprüften
Abfrageport weiter. Weitere Datenquellen arbeiten in der übergebenen Transaktion. Der Restore-Prüfer
mit eigenem Lesesnapshot stellt keine später aufrufbare Fachoperation bereit. Kein weiterer ausgegebener
Empfänger verlässt sich allein auf die Bereitschaft eines fremden Aufrufers.

**V-2, K11.** `reducedLayout` weist die Ressource `blf-catalog` zusammen mit den Snapshot-Typen
`test-typen` zu und nimmt sie aus der übrigen Ressourcenmenge heraus. Das heutige Layout desselben
Artefakts behält nur die Ressource. Je ein Satz in `blf_rule_package_sequence` bzw.
`obj_contract_other_object_history` für Mandant B verhindert einzeln den Leerheitsbeleg. Vor, zwischen
und nach den beiden Belegungen ist die vollständige Leere nachgewiesen. Unter demselben Ausschluss
werden der aktive Beleg und die unabhängige Leerheit geprüft. Der Entfernungsversuch liest danach
den Verzeichniszustand zurück. Bei fehlender Nachweiszeile bleibt das leere Modul eingetragen.
Auslassen der Ressourcentabelle bzw. der Historie bei der unabhängigen Prüfung trifft jeweils diesen Fall.
Das Übergehen des aktiven Belegs und der zweiten Leerheitsprüfung ist getrennt in K10 belegt.

**V-3 und F-6, K4/K10/K11.** Der Herkunftsnachweis, der Bestandskatalog und die reservierten Tabellen
müssen dieselbe Relation wie in `public` bezeichnen. Die Prüfungen in `inspect` und `provenEmpty`
lesen jede physische Modultabelle ausdrücklich dort. Die befüllte Historie in `public` bleibt trotz
leerem Namenszwilling im vorangestellten Schema sichtbar. Fehlt das öffentliche Original, scheitert die
unabhängige Lesung technisch. Beide leeren Namen in einem Identitätsvergleich belegen keine Existenz.

- Vorskript und gemeinsame Ersteinrichtung schließen die betroffenen Namen vor dem DDL aus. Übernahme
  und beide Migrationswege berücksichtigen die Eigentümer beider Stände und prüfen die Relationen nach
  übergebenem DDL erneut. Der installationsweite Ausschluss im Altfall begründet keine Herkunft.
  Der Prozesswechsel prüft die vier Quellen, die zwei Ziele und die Nachweistabellen. Beim Text- und
  Urheberwechsel gehören die Namen des gebundenen Plans und der physische Katalog zusammen.
- Bei Wertformen liegt die Veröffentlichungssperre vor der ersten Kataloglesung. Nach jedem ausgeführten
  Form-DDL werden die Quellen und Ziele einschließlich der Herkunft vor Nachlesung und Befüllung geprüft.
  Die zusätzliche Probe erzeugt den Namenszwilling erst im übergebenen DDL.
- Die technischen Kataloge für Herkunft, Veröffentlichung, Struktur und historische Spalten sowie die
  Verzeichnisschlüssel sind qualifiziert. Der Verzeichniszugang verwendet den Primärschlüssel. Ein
  sekundärer Index wird hier nicht angefordert. Die Kontrolle der Katalogidentität vor und nach Anlage
  der temporären Namen trennt diese Quellen. Die Ergänzungen des reinen Adaptergrundschemas ändern
  keine Modulzuordnung.
- Die ersten zwei Gegenproben auf `0411455de` treffen sechs bzw. fünf von 16 PostgreSQL-Fällen.
  Die Kopienprobe endet dort bereits bei der unabhängigen Prüfung. Erst die gesonderte Variante mit
  intakter unabhängiger Prüfung trifft die Verzeichniszugänge. Die kombinierte Katalogprobe trifft
  elf von 29 Fällen, darunter Schlüsselabfrage, Verzeichnis, Herkunft, V-4 und die fehlenden Quellen.
  Die Zuordnung gilt den betroffenen Empfängern. Die Probe isoliert keinen Laufzeitanteil.

**F-7 und F-8.** Ein frischer Zugang ohne Schlüsselmetadaten für Verzeichnis oder Sperrtabelle meldet
bei Lesung, Beobachtung und erster Registrierung ManifestUnreadable. Die Transaktion wird abgebrochen.
Das Werkzeug liefert IN_USE, der reguläre Start bei intakter Bindung PERSISTENCE_UNAVAILABLE mit
`blf_installation_module`. Der Programmfehler bei fremdem Leerheitsbeleg bleibt außerhalb dieser Abbildung.
Die fehlende Fehlerabbildung wird an beiden Pflichtquellen erkannt. Die beanstandeten langen Codezeilen
sind umgebrochen. Die ersten drei Verifikationsbefunde und F-1 bis F-8 sind damit im geprüften Stand behoben.

## Konstruktiver Nachweis nach [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md)
  und [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md)

Der Abgleich umfasst die fünf betroffenen Aussagen von SPEC-428 Nr. 8 g). Die Pflichtportdeklaration
bleibt unverändert. Die Beobachtungen beziehen sich auf die gebundenen Klassen von Memory und PostgreSQL
sowie die tatsächlich angeschlossenen Referenzkompositionen.

| Aussage | Tatsächliche Quelle, geschlossene Relation und Empfänger | Lauf und unterscheidbare Ausgänge |
|---|---|---|
| Wiederanwendung | `ReferenceModuleRegistry` bildet die Vereinigung der Ressourcen und Providerartefakte mit den tatsächlich gebundenen Typen. `replayArtifacts` nimmt erforderliche Teilnehmer nur bei passender Instanz auf. `requireReplayBinding(tx, tenantId)` verwendet den vollständigen Verzeichniswert in der aktiven Transaktion vor der Wirkung. | `ReferenceModuleBindingTest` und `ProvisioningModuleStartTest` unterscheiden fehlenden Teilnehmer, fehlendes Modul auch ohne Kontotyp, leeres registriertes Modul, reguläres Austragen und fehlende Anwendungspflicht. PERS-CT-31 trägt die installationsweite Quelle. |
| Registrierung | Beide Adapter verwenden den gemeinsamen Schlüssel. Die registrierten Namen umfassen den bisherigen Bestand und die deklarierten Artefakte. `ModuleRegistry.register` prüft die Teilnehmer und die Differenz zum tatsächlichen Nachzustand in der geschützten Installationstransaktion. Die einmalige private Freigabe entsteht nach bestätigtem Rücklauf. Die beiden Kompositionen verbrauchen sie über `start`. | PERS-CT-32 beobachtet Rollback, Konflikt, additive Wiederholung und den nur vollständig alten oder neuen Zustand bei unklarem Ausgang. `ModuleRegistryTest`, `KompositionsStartTest` und `ReferenceModuleBindingTest` prüfen fehlende Freigabe, Startfehler und erfolgreichen Start. |
| Vollständige lesende Entscheidung | `activeBinding` verwendet die tatsächlichen registrierten Namen und die gebundenen Artefakte. Für jeden Namen gilt genau erforderlich und nicht gebunden. Die kopierte, sortierte Sollmenge verliert genau die Namen der gebundenen Menge durch `removeAll`. Die leere Differenz ergibt Complete, sonst Missing mit den fehlenden Namen. `deletionBinding` ist die vorgelagerte Diagnose. | `ModuleBindingLawsTest` prüft alle 16 Paare der vier Teilmengen zweier neutraler Namen und schließt zusätzliche Namen aus. Registry- und Bindungsfälle prüfen den konkreten Empfänger. |
| Fehlerausgang der Lesung | Zählung und alle Seiten liegen unter dem gemeinsamen Transaktionsschlüssel. Eindeutige Namen, Cursorfortschritt und Kardinalität sind erforderlich. `DirectoryFacts` kopiert den Bestand. Die Entscheidung Unreadable erhält die Ursache getrennt vom fehlenden Teilnehmer. | PERS-CT-31 verwendet 130 zusätzliche Namen, Installation und Mandant, die gehaltene Lesung gegen einen konkurrierenden Schreiber, eine unlesbare Quelle und den abgewiesenen generischen Zugang. `ManifestValueLawsTest` prüft gleiche, kleinere und größere Kardinalität sowie die Änderung der Eingabemenge. |
| Vollständige Tabellenprüfung | Memory vereinigt die bereitgestellten aktuellen und früheren Layouts und verlangt alle aktuellen Ressourcen-, Objekt-, Versions-, Relations- und Formkoordinaten. PostgreSQL verlangt jede Tabelle aus `recordModuleTables` und `SnapshotSchemaTables.derive` im nachgewiesenen Bestand. `ManifestFactsKernel` und `EmptyModuleProof` verlangen identische Domänen, eindeutige Beobachtung und ausschließlich lesbare Leere. `remove` bindet die Identität des aktiven Belegs an denselben Zugang und den unveränderten Zeilenzustand. | PERS-CT-33 und `ManifestLayoutJdbcTest` prüfen Sollmenge, abgelaufenen Beleg, tatsächliche Entfernung, Belegung in B, fehlenden Nachweis und Unlesbarkeit. `ManifestKernelLawsTest` und `ManifestValueLawsTest` vergleichen vier Domänen mit je 16 Beobachtungen aus fehlend, leer, belegt und unlesbar sowie dem doppelten Befund. |

**Zusätzlicher Empfänger bei H13.** Bei neuen Zuordnungen prüft `registeredArtifacts` das tatsächliche
öffentliche Verzeichnis und verwendet `read(tx).readComplete()` auf der offenen Installationsverbindung
vor der exklusiven Tabellensperre der Veröffentlichung. Das Schließen des lokalen Zugangs beendet keine
JDBC-Transaktion. Der gemeinsame Schlüssel bleibt bis zum Ende gehalten. Bestehende Tabellen behalten
ihre Eigentümer. Neu zugeordnete belegte Tabellen erfordern ein eingetragenes Artefakt. Für den Altbestand
ohne Verzeichnis gilt H13 aus slice-771. Der Fall hält allein den am echten Schreibzugang festgestellten
Schlüssel. Die direkte Lesung ohne Schlüssel verfehlt das erwartete 55P03. Die Gegenprobe bei `9257adadf`
trifft diesen und den getrennten Form-DDL-Fall, insgesamt zwei von 18.

**Struktur und Gegenbelege.** `ManifestStructureTest` vergleicht die attribuierten Compilerbäume der
drei tatsächlichen Kernoperationen mit der geschlossenen Form. Die sechs neutralen Abweichungen betreffen
Ausdruck, Typ, Erzeugungsort, Rückgabetyp, Symbol und Modifikator. `ManifestWiringTest` prüft die
gebundenen Klassen, privaten Erzeuger und drei Startstellen beider Kompositionen sowie die Reihenfolge
bis zur Entfernung. Falscher Empfänger, vertauschte Reihenfolge, veränderte Resultatform und ausgelassener
Ausschluss werden erkannt. Das unveränderte Pflichtportgesetz umfasst die vier Kombinationen der beiden
bedingten Gruppen und die unbedingte Gruppe.

Auf JDK 21 und 25 enthalten die geprüften XML je zwei Struktur-, zwei Wert-, zwei Kerngesetzfälle,
einen Differenzfall, vier Verdrahtungsfälle, 15 Registry-, drei Bindungs-, sieben Provisionierungs-,
15 Start- und einen JDBC-Layoutfall ohne Fehler. `ContractViolationTest` enthält auf beiden JDKs die
ausgeführte Gegenprobe `installation-manifest-store MANIFEST_NEUTRAL_VALUES`. Sie verlangt die drei
konkreten Vertragsbefunde zu unvollständigem neutralem Bestand, falschem additivem Nachzustand und
abweichender Beobachtungsdomäne. Das ist von der separaten Katalogprobe mit 80 Fällen zu unterscheiden.
Die XML unveränderter Engine- und Testkit-Einheiten dokumentieren deren frühere Ausführung. Ihre
gültigen übernommenen Stempel tragen die Aussage zum aktuellen Eingang nach
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

In beiden regulären Vertragsberichten sind PERS-CT-30 bis PERS-CT-33 jeweils PASS. Die besondere
konstruktive Form trägt die fünf betroffenen Aussagen. Laufzeitbindung, historische Layouts und die
eigentliche Wirkung der Wiederanwendung behalten die weitergehenden Fälle aus §3 und
  [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) Nr. 4.

## Plan, Übergaben und Standbindung

- §§3 und 4 halten die Grenzen von A und B, die Reihenfolge nach slice-304, slice-562 und slice-699
  sowie die Übergaben zu slice-567, slice-776 und slice-816. Die frühe Hülle und ihre lokalen Sensorangaben
  bleiben getrennt. Das gemeinsame Skript hält den Ausschluss in der Transaktion vor dem DDL.
- Die Nacharbeit erweitert die geprüften Quellen und Fehlerausgänge der vorgesehenen Eingänge.
  Die Präzisierungen zu K3, K4, K10 und K11, H13, Testaufteilung und Sensorangaben sind vorhanden.
  Bei `272f27a37` umfasst der Vergleich gegen `24c68a5bf` 118 Pfade, 19 neue und 99 geänderte.
  Kein Produktdelta nach `3c8e6a0db` bis zur Testaufteilung. Keine zusätzliche öffentliche Portpflicht.
- Der Trigger aus [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) zu ungeschützten
  Wegen trat bei der Wahl der Sperrmenge und erneut bei der
  Prüfung eines abweichenden Bestands ein.
  [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md) greift auch wegen der
  unvollständigen Layoutquelle
  und des früheren direkten Verzeichniszugriffs bei H13. V-4 betrifft dieselbe Pflicht zum physischen
  Abgleich. Ein tatsächlich unzulässiger Produktionscommit oder Datenverlust ist nicht nachgewiesen.
  Der Architect bestätigt [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md),
  [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md) und
  [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md). Die vorhandenen Transaktionseinstiege
  tragen
  den Schutz. Kein Rückführungsgrund nach §4 und keine Absenkung der Anforderungen.

## Laufbelege

Die Übergabe bis `f521936f7` wurde über 48 Prüfsummeneinträge und 27 gegen Git verglichene Pfadlisten
geprüft. 8.498 Fallzeilen mit 826 verschiedenen Berichtspfad- und Hashpaaren stimmen mit den Prüfsummen
und der erneuten Gruppierung überein. Abgebrochene Versuche ohne aktuelle Integration zählen nicht.
Bei `3c8e6a0db` ergab der reguläre Lauf 298 erfolgreiche PostgreSQL-Fälle einschließlich der 29
K-Fälle, 637 erfolgreiche Verträge und 80 wie erwartet ausgegangene Katalogproben. Die Matrix enthält
5.040 Fälle mit Kennung, 565 Festlegungen ohne Nachweis und null Befunde.

Der erste Gesamtlauf bei `081b37623` endete wegen der Klassengröße und dreier Komplexitätsgrenzen
mit Exit 2. `272f27a37` trennt die Bestandsfälle in `ModuleInventoryIntegrationTest` ab und bündelt
die Hilfsoperationen der JDBC-Proben. Alle 29 Fallnamen und Tags bleiben erhalten. Die separate Prüfung
`make solid-check` endete um 08:37:26 MEZ mit null Befunden und Exit 0.

Die erneute Ausführung bei `272f27a37` endete um 08:52:09 MEZ mit Exit 0. Die vier geänderten
JVM-Einheiten liefen, 49 weitere hatten gültige Stempel. 637 Vertragsfälle und 80 Katalogproben
entsprachen den Erwartungen. Alle fünf Integrations- und Generatoreinheiten waren erfolgreich, darunter
die frisch ausgeführte PostgreSQL-Einheit mit 298 erfolgreichen Fällen.
PERS-CT-30 bis PERS-CT-33 stehen in beiden Berichten auf PASS.
Die 15 Fälle von `ModuleWriteIntegrationTest` und 14 von `ModuleInventoryIntegrationTest` sind grün.
Nach Angleichung allein des zweiten Klassennamens und Sortierung stimmen die 8.032 Matrixzeilen samt
Kopf und die 1.976 Fallnamen der archivierten JUnit-Sätze mit den Werten vor der Aufteilung überein.
Die Stempel der vier JVM-Einheiten und der PostgreSQL-Einheit stimmen mit den beobachteten Hashes überein.

`make gates` endete auf `f521936f7` um 08:58:14 MEZ mit Exit 0. Die Prozessprüfung meldet je JDK
4.056 geprüfte Quell- und JVM-Formen und null Befunde. Die Fallbilanz umfasst 5.412 auf dem
Hauptzweig-Vorgänger und 5.454 am Prüfstand. `make stempel-check` bestätigt Selbstprobe und Stempel.
Keine Integrations- oder Generatoreinheit ohne gültigen Stempel.

## Messung und Betriebsfolgen

Die Registrierung enthält seit `0411455de` die zusätzliche Namensprüfung vor der Sperre. Sie fällt
in das Zeitfenster der Ausleihen. Deshalb war ein neuer Nachlauf erforderlich. Von diesem Stand bis
`3c8e6a0db` betreffen die Änderungen die Wartungswege, die Abfrage der Systemkataloge, die Fehlerbehandlung
und die Prüfung unbekannter Tabellen. Die Einrichtung erzeugt die Vorlage vor den Messausleihen.
Beim regulären Start bleiben Parameter, Reihenfolge, Zahl der Anweisungen, Sperren, Caches und
Transaktionsgrenzen gleich. Die Katalogprobe vergleicht die Relationsidentitäten im freien Bestand
und nach Anlage der temporären Kopien. Damit gilt die Bestätigung des Architect zur Übertragbarkeit.
Die Zeiten sind dem tatsächlichen Messstand zugeordnet.

| Reihe | A mit einem Replikat | A mit zwei Replikaten | Faktor A | B mit einem Replikat | B mit zwei Replikaten |
|---|---|---|---|---|---|
| Vorlauf `d5a7ba804` | 50,05 | 76,81 | 1,53459254 | 35,96 | 42,60 |
| Erster Nachlauf `2cbbde5ff` | 60,31 | 81,28 | 1,34783763 | 33,63 | 47,50 |
| Korrigierter Nachlauf `0411455de` | 56,18 | 96,98 | 1,72620230 | 40,27 | 48,69 |

Durchsätze in Aufträgen je Sekunde aus jeweils fünf Läufen zu 10.000 Aufträgen. Die erneute Sortierung
der Dauern bestätigt die Mediane. Im korrigierten Profil A ergeben 177992343840 / 103112099886 ns
den Faktor 1,72620230. Damit ist das Ziel 1,6 erreicht. Für B ergeben 248341815294 / 205376734050 ns
den Vergleichswert 1,20920131. Für B gilt gemäß SPEC-203 Nr. 2 a) kein Quotenziel.

**Der Messvorbehalt ist aufgehoben.** Die 20 Läufe sind erfolgreich. Je Profil stimmen die 15
Replikatwerte der bestätigten Rückschreibungen mit den Schreib-Commits überein. Das sind zusammen
200.000 bestätigte Rückschreibungen samt Outbox bei je einer zusätzlichen Bindungssitzung pro Replikat.
Die zehn Kopien je Profil ergeben denselben Ergebnisdigest. Restbestand, Mehrfachübernahmen und
Rollbacks sind null. Der Rechtevorschub ist je Lauf null in A und 10.000 in B. Alle 30 Gegenproben
in A und alle 19 in B liefern das erwartete Ergebnis. Am 31.12.2026 endete der Sensor um 09:12:22 MEZ
mit Status 0. Die Archivprüfung meldet PASS, Make um 09:12:24 MEZ Exit 0. Um 09:12:28 MEZ waren
Container, Volumes und Netze abgebaut und die Buchung freigegeben.

Die 26 lokalen Prüfsummeneinträge und alle sieben Dateien des Archivzusatzes zu
  [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) sind
abgeglichen. Sensorprotokoll, Außenprotokoll und gekürzte Archivfassung liefern dieselbe Statistik.
Die 20 Laufzeilen in `nachlauf-2/laeufe.tsv` stimmen mit den Zeitwerten und Digests der Statistik
überein. Die Pfadliste entspricht dem Delta von `24c68a5bf` zu
`0411455de45f0460885533b693f25c5d2b328c95`. Das Schlussurteil des Architect in
`messbericht-slice-572-nachlauf-2.md` bestätigt
  [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) und die Messpflicht für `f521936f7`.

Der erste Nachlauf verfehlte das Ziel und löste die Neubewertung aus. Beide früheren Reihen endeten
wegen des Quotenziels mit Sensorstatus 1 und Make-Exit 2. Der spätere Erfolg hebt den Trigger nicht auf.
Gegenüber dem ersten Nachlauf sinkt der Durchsatz mit einem Replikat und steigt mit zweien. Wechselnde
Fremdlast und unterschiedliche Stände lassen keine kausale Zuordnung zum Bestätigungsschritt zu.
Ein Faden je Replikat belegt keine Konkurrenz mehrerer Fäden auf einer Bindungssitzung.
Die Ursachenfrage bleibt bei slice-819, die Pflichtmessung zur Veröffentlichung bei slice-513.

Die Betriebsanleitung verlangt vor dem ersten Einsatz Stilllegung und Wiederanlaufsperre der alten
Schreiber. Je schreibender Komposition mit Modulen kommt eine feste physische Sitzung außerhalb des
Arbeitsvorrats hinzu. Zwei Replikate mit je zehn Arbeitsverbindungen benötigen 22 Sitzungen zuzüglich
Werkzeug und Betrieb. Keine Wiederverbindung auf einer Ersatzsitzung. Bereits geschützte Arbeit kann
enden. Nach Ausfall ist die Freigabe durch den Server abzuwarten. IN_USE, technische Ausgänge,
unklarer Commit und der getrennte Schemawechsel sind beschrieben.

## DoD und Satztabelle vor der Planner-Closure

| Punkt aus §2 | Ergebnis und Grenze |
|---|---|
| 1 Bindung | A1–A3, K1–K3 und K9 bestätigt. Beide Kompositionen schützen vor Facharbeit und Rechtezähler. Leere Menge ohne Bindung oder Registrierung, fehlender Port bei nichtleerer Menge, Bindungsfehler, unklarer Commit und Rücknahmen bleiben getrennt. |
| 2 Austragen | K4–K8, K10 und K11 bestätigt. Ausschluss vor Nachweisen, zwei und eine verbleibende Instanz, fehlende Zeile, konkurrierender Start, Neuregistrierung, Daten, Löschprotokoll und bestätigtes INFO einschließlich Wiederholung. Keine Erfolgsmeldung bei unbekanntem Commit. |
| 3 Aufwand | Beide Profile und alle drei Reihen abgeglichen. Der korrigierte Nachlauf erfüllt die Messpflicht. |
| 4 Matrix und Mutationen | Die Erstverifikation trägt die unveränderten Gegenproben. Die oben geprüften Fälle schließen die offenen Zellen. Die Zuordnung der Satztabelle passt zu den tatsächlichen Stufen. |
| 5 Tags und Matrix | Erneut erzeugt, 5.040 Fälle mit Kennung, 565 Festlegungen ohne Nachweis, null Befunde. |
| 6 Vorabtest | Die Vorprüfung der Startverdrahtung bei `dd21eb7bc` mit 478 erfolgreichen Fällen und Exit 0 bleibt der einmalige Implementer-Beleg. Die Korrekturen betreffen bestehende Empfänger und Adapter. |
| 7 Gates und Stempel | Bestätigt auf `f521936f7` einschließlich des Stempelchecks. |
| 8 E2E an der Closure | Aufgabe der Koordination nach dem letzten Merge auf dem tatsächlichen Lieferstand. Der abgebrochene Versuch bei `427fcfb6b` mit Exit 143 zählt nicht. |
| 9 Review | Drei unabhängige Codeberichte mit abschließender Nachschau liegen zur Ablage vor. |
| 10 Closure-Notiz | §7 samt Lerneintrag steht beim Planner aus. |
| 11 Beobachtungen | Registerbelege und Zählung über die Evidenzdateien stehen beim Planner aus. |
| 12 Risiken | Ausgänge zu Aufwand, Schreibwegen und Übernahmen sind vor dem Übergang zu verankern. |
| 13 Welle | Anker, Folgeträger, Register und Trigger-Audit bleiben bei der Wellen-Closure. |

**Geltung der Zusagen.** Die Transaktion, die den Verlust feststellt, scheitert mit UNAVAILABLE.
Die Abbildung kann PERSISTENCE_UNAVAILABLE ergeben. Spätere Driving Ports melden NOT_INITIALIZED,
der Broker RETRY gemäß SPEC-428 Nr. 2 b). Bereits geschützte Arbeit darf enden. Der interne
Prozessaufruf ist kein zusätzlicher Driving Port. Die gesonderte Rechte-Lesesicht hält die gemeinsame
Mandantensperre und weist Schreiboperationen auch im Policy-Budget und beim Tresor ab.

CREATED, Frist, CLOSED und der neue Versuch derselben Komposition liegen bei slice-522 L-1 bis L-3.
K8 belegt die Anwendung des Löschprotokolls. Den Löschlauf trägt slice-510. Das dauerhafte Brokermerkmal
und die Fehlerabbildung seiner Rücknahme liegen bei slice-512 über slice-578, das Merkmal
`keeps_restriction_log` bei slice-565 gemäß slice-564. Diese Grenzen bleiben mit der DoD vereinbar.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| K3, gespeicherte Empfänger und Fabriken | Nach V-1 und F-2 keine weitere alleinige Fremdprüfung gefunden. |
| K4, K10 und K11 | Nach V-2 bis V-4 und F-6/F-7 keine weitere Abweichung im geprüften Quellen- und Wirkungsweg gefunden. |
| [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) | Keine Unterbrechung der fünf betroffenen Nachweisketten. Die sechste Pflichtportdeklaration bleibt unverändert. |
| Hard Rules §§3.1–3.6 und §5 | Keine neue Werkzeug- oder Herkunftspflicht, Suppression, gemischte Verschiebung, Änderung angenommener ADRs, zeitliche Architekturangabe oder Gate-Lockerung im Delta. |
| Hard Rules §§3.7–3.9 und §4 | Kommentar- und Sensorangaben abgeglichen. Die geänderten Stempel sind durch Laufbelege nachvollziehbar. Kein Hinweis auf manuelle Erzeugung oder neue abweichende Wertsemantik. |

## Summary

| Kategorie | Im Zwischenstand | Offen im geprüften Stand |
|---|---|---|
| HIGH | 1 | 0 |
| MEDIUM | 0 | 0 |
| LOW | 0 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Sperrmenge aus abweichendem Bestand

## Verdikt

**Merge-blockierend:** nein. Die drei Lieferpunkte Bindung, Austragen und Aufwand sind bestätigt.
V-1 bis V-4 und F-1 bis F-8 sind behoben. Die separaten Abschlussläufe und die Pflichten des Planners
bleiben Voraussetzung für die Closure.

**Übergabe:** Der Planner verankert V-4 als weiteren Beleg der wiederkehrenden Klasse und übernimmt
die Messreihen mit Standgrenzen, die Urteile zu
  [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md),
  [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md) und
  [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) sowie die Ergebnisse
der Rollen in §7. Die Registereinträge zu Aufwand, Fremdlast und den wiederholten Befundklassen sowie
die Aufnahme von slice-819 samt Planreview stehen vor der Closure an. Für die nacheinander ausgeführten
Abschlussläufe von `make e2e-embedded` und `make keycloak-e2e-embedded` gehören je Stand, Exit, Profil,
Limits, Überlappungen, Wartezeit und Laufzeit in §7. Die Welle prüft die Anker und Folgepflichten.

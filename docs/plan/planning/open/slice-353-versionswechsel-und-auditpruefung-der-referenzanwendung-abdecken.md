# Slice slice-353: Versionswechsel und Auditprüfung der Referenzanwendung abdecken

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ·
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) ·
[ADR-0097](../../adr/0097-postgresql-hash-regeln-fuer-gewoehnlichen-objekttext.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** `SPEC-282` Nr. 1 · `SPEC-256` Nr. 1, Nr. 2 a)–c) und Nr. 6 ·
`SPEC-441` Nr. 4 f) (1) · `SPEC-222` Nr. 4 und 6 · `SPEC-352` Nr. 3 und 4 · `SPEC-458` Nr. 1 und 3 ·
`SPEC-482` Nr. 1 und 2 · `SPEC-539` · `SPEC-542` Anm. 10 Nr. 6 und 7.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Unit-Fälle belegen die Bindung der Registry-Text- und Herkunftsupgrades an ihre Schemaartefakte
und Kataloge, die Auswahl der Schemaeingaben in der Referenzanwendung sowie die Offline-Ausgabe der
Auditprüfung und ihren öffentlichen Schlüsselbestand. §3 benennt, welche Datenbank- und Kompositionsbelege
die bestehenden Läufe tragen.

**Ist und Ziel:** Nach der Closure von
[slice-352](../done/slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md)
misst der Lauf den Modulwert und den Rest des Gegenstands mit `make coverage-check` auf dem Start-Commit.
§3 hält Commit, Exit, gemessene Zeilen, Untergrenze und ungedeckte Zeilen der betroffenen Klassen fest.
Ziel sind mindestens 80 % der Zeilen von `referenzanwendung` aus `make test`. §7 nennt einen vermessenen Rest
mit Träger, falls eine Spec-Lücke das Ziel verhindert. Die Moduluntergrenze folgt der Sperrklinke.

**Abgrenzung**

- Basiskomposition und schreibfreie Audit-Verdrahtung gehören zu
  [slice-351](../done/slice-351-basiskomposition-der-referenzanwendung-abdecken.md), Ziele, Freigabe und das
  fachliche Modell zu
  [slice-352](../done/slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md).
  Hier zählen deren Schema- und Audit-Eingänge als vorgegebene Eingaben der Referenzwerkzeuge.
- Die SQL-Wirkung des Audits und der Versionsherkunft im Adapter trägt
  [slice-340](../done/slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md), die externe Archivablage
  [slice-341](../done/slice-341-postgresql-archiv-abdecken.md), Wiederanwendung und explizite Abschaltung die
  [Slices 315](slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) und
  [316](slice-316-explizite-archivabschaltung-anbinden.md). Der Betreiberlauf verwendet den prüfenden Port.
  Aufbewahrung, Restore, Prüfpunktbildung, Signaturprüfung und Regelaktivierung haben dort bzw. im Kern ihre Träger.
- Der Build führt gepinnte Generatoren und reale PostgreSQL-Gegenproben (§3). Unit-Fälle beobachten Eingaben,
  Entscheidungen und Ausgaben der Anwendung an bestehenden Ports oder an den schmalen Nähten aus §3.
  Der Berechnungsstand-Installer trägt seine Altbestandsregeln im Adapter (slice-339). In `Referenzschema`
  zählt seine Delegation. `BlfModelMeasurement` gehört zur Messung von `make skalierungsmessung` (Welle §6).
- Bestehende Unit-Kommentare trägt
  [slice-459](../in-progress/slice-459-referenzanwendung-unit-testkommentare-in-tag-form-bringen.md).
  Die neuen Unit-Orakel liegen im Quellsatz `test`. Der bestehende PostgreSQL-Träger hält die physische Wirkung (§3).
  Ein Durchstich kann eine JDBC-Ausnahme tragen. Die Zeilenmessung verwendet ausschließlich `make test`.
- Die Katalog-Orakel für konkurrierende Objektversionen und Löschung, Aktivierung und Rückschreibvorrang,
  Mandantenlöschlauf sowie Prozess, Broker, Tresor und Keycloak liegen in der geplanten Welle 007 bei
  [456](slice-456-versionskonflikt-und-objektloeschung-im-e2e-belegen.md),
  [457](slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md),
  [458](slice-458-mandantenloeschlauf-im-e2e-belegen.md) und
  [463](slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md).
  Die Zuordnungen der Closures
  [429](../done/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md#7-closure-notiz),
  [431](../done/slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md#7-closure-notiz)
  und [455](../done/slice-455-offene-e2e-nachweise-der-referenzanwendung-zuschneiden.md#7-closure-notiz)
  halten deren noch offene Teile.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Lieferpunkte

- [ ] Versionswechsel. Die Fälle prüfen beide Schemaartefakte vor dem Öffnen der Installationsverbindung,
      den Ausgangskatalog unter Sperre vor DDL und den Zielkatalog vor Commit. Sie beobachten die unveränderte
      Generatorausgabe, die vollständige Historienmenge und den Rückweg bei Abweichung. Die Bestandsfälle
      gegen PostgreSQL belegen Text- und Herkunftserhalt und tatsächliches Rollback. Die Sperrwirkung braucht die
      in §3 benannte Beobachtung an der Datenbank.
- [ ] Schemaeingänge. Die vorhandenen Fixture-Bytevergleiche für Registry und Berechnungsstand bleiben Belege.
      Die Fälle halten die Auswahl der vorgesehenen Module und Tabellen je betroffenem Profil sowie die
      Delegation des Berechnungsstand-Installers. §3 weist die Datenbank- und Generatorbelege aus.
- [ ] Offline-Audit. Die Einsatzfälle unterscheiden Mandanten und Installation, fehlende und geladene leere
      Schlüsselbestände, die JSON-Ausgabe und die Rangfolge der fachlichen Status 0, 1 und 2. Die Prüfung
      erhält die bekannte Sequenz als Portargument. Die Datei liefert die öffentlichen Schlüssel des
      abgefragten Geltungsraums.

### Abnahme und Closure

- [ ] Die Satz- und Zustandsmatrix in §3 benennt je betroffener Zusage Fall, bestehende Probe mit Träger oder
      begründete Grenze. Eine JDBC-Ausnahme erfüllt bei tatsächlichem Eintrag §3 und §4.
- [ ] Untergrenze. Die Untergrenze des Moduls in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` folgt dem
      Schlusslauf nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
      Nr. 7 und steht an beiden Stellen gleich. §7 belegt mindestens 80 % oder den konkret vermessenen Rest
      mit einer Spec-Lücke und deren Träger.
- [ ] Nachweise gemäß [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten). Jede testbare Zusage aus §3
      verweist auf einen bestandenen Unit- oder Integrationsfall. Für jede Fehlerklasse nennt die Tabelle
      eine gezielte Gegenprobe mit Fall, Ausgang und Prüfstand. Offene Spec-Lücken haben ihren Träger in §7.
- [ ] Der Diff enthält Unit-Fälle, bei Bedarf den PostgreSQL-Fall und Testnähte aus §3, die generierte Matrix,
      Untergrenzen und Laufstempel. Jeder betroffene Fall trägt seine tatsächlich geprüften Stellen als `@spec`.
      `make spec-abdeckung` endet mit Exit 0 ohne Formbefund; die Matrix stammt aus dem letzten Merge-Stand.
- [ ] `make gates` und `make stempel-check` sind grün. Eine fehlende gültige Integrations- oder Generator-Einheit
      wird nach `make contract-test` mit `make integration-test` erneuert und ihr Stempel committet
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Wegen der Änderungen unter `referenzanwendung/` fährt die Closure alle E2E-Targets nach `SPEC-542`
      Anm. 10 Nr. 1 nacheinander. Das sind derzeit `make e2e-embedded` und `make keycloak-e2e-embedded`. Sie
      laufen nach letztem Merge von `main` in den Zweig und vor dem Merge nach `main`. §7 verankert Exit 0
      und Commit je Target. Bei Rot geht der Stand an den Implementer zurück
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).

- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/test/` (Vorschläge `RegistryTextUpgradeTest.kt`, `ReferenzschemaTest.kt`, `AuditOfflinePruefungTest.kt`) | neu oder gezielt ergänzen | Unit-Orakel der drei Lieferpunkte; `DdlFixtureCoreTest` als bestehender Beleg |
| `RegistryTextUpgrade.kt`, `RegistryTextUpgradePlan.kt`, `ObjectVersionProvenanceUpgrade.kt` unter `referenzanwendung/src/main/` | bedingt | Naht um physische Katalogoperationen; neutralen Plan bereits mit echten Dateien prüfen |
| `Referenzschema.kt` unter `referenzanwendung/src/main/` | bedingt | Auswahl und Delegation am Testeingang prüfen; Ableitung und Dateiausgabe verwenden die vorhandenen Schnittstellen |
| `AuditChainVerification.kt` unter `referenzanwendung/src/main/` | bedingt | Auswertung über vorhandenen `AuditVerifier` plus schmalen Mandantenleseeingang erreichbar machen; `AuditOperatorKeyFile` bereits über Datei testbar |
| `RegistryTextUpgradeDurchstichTest.kt` im Quellsatz `durchstich` | bedingt | Sperrwirkung und nach erfolgreichem Upgrade erhaltenes SQL-NULL am PostgreSQL-Träger beobachten |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Neu erzeugte Matrix, Test- und Messstempel aus echten Läufen |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | bei Anhebung | Sperrklinke, gleicher Wert in beiden Trägern |
| `tools/repo/coverage/`, `spec/specification.md` (`SPEC-537`, `SPEC-539`), Sensor-Zeile und -Beschreibung | bedingt | Folgepflicht bei der ersten geeigneten JDBC-Klassenausnahme |

**Startabgleich.** Der Bericht von `make coverage-check` nach Slice 352 zeigt die verbleibenden Zeilen von
`RegistryTextUpgrade`, `RegistryTextUpgradePlan`, `ObjectVersionProvenanceUpgrade`, `Referenzschema`,
`AuditChainVerification` und `AuditOperatorKeyFile`. Der Lauf ordnet die ungedeckten Entscheidungen zunächst
den Unit-Orakeln, dann den realen Trägern in der Matrix zu. Bleibt die Summe erreichbarer Zeilen unter dem
Abdeckungsziel oder passt der Rest nicht in eine Review-Sitzung, schneidet der Planner vorab nach Lieferwert.

[Slice 352](../done/slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md)
belegt 422 von 1.187 Unit-gedeckten Zeilen (35,5 %). Für 80 % sind auf dieser Basis 950 gedeckte Zeilen nötig.
Die sechs oben benannten Quellfamilien enthalten 342 offene Zeilen. Selbst bei vollständiger Deckung dieser
Familien bleiben mindestens 186 zusätzliche Zeilen bis zum Ziel. Für einen erweiterten Zuschnitt sind die feste
Projektion der Zielversionen, das Rollenmodell und die lokale Übergabe an den Anwendungsstart Kandidaten.
Der Start bleibt an den Abgleich eines fachlich belegbaren Zuschnitts bis 80 % gebunden.

### Nähte für prüfbare Entscheidungen

- `RegistryTextUpgradePlan`, die Manifestwerte sowie Projektion und Report-Abgleich der Herkunft verwenden
  echte temporäre YAML-, JSON- und DDL-Dateien. Die reine Planvalidierung erhält keine JDBC-Abstraktion.
  Für den Installationsablauf kommt bei Bedarf eine schmale transaktionale Katalogsicht hinzu: Tabellenmenge
  und physische Merkmale lesen, exklusiven Zugang und unveränderte DDL anfordern, Abschluss beobachten. Der
  Anwendungsablauf hält Vergleiche, Reihenfolge und die Entscheidung für Commit oder Rücknahme. Die produktive
  Umsetzung verwendet je Ausführung dieselbe PostgreSQL-Verbindung. Für die Herkunftsprüfung reicht die
  Sicht rohe Historienmerkmale; die Anwendung entscheidet über die erwartete volle Menge und Spaltenform.
- Schemaableitung verwendet die reale `TypeRegistry` mit kleinen Typen und die vorhandenen neutralen
  Schemaressourcen. Falls die Profilwahl eine Naht braucht, erhält sie Dateiziel, Konfiguration und
  Aufrufe der vorhandenen Upgrade-Einstiege statt eines Doubles für JDBC oder für den Schemaadapter.
- Der Auswertungsschritt erhält bei Bedarf die Mandantenauflistung und den bestehenden `AuditVerifier`
  als Eingänge. Die Produktionsbindung entsteht weiterhin über `AuditVerificationComposition`.
  Der Unit-Fall liefert Prüfberichte aus dem Port und liest die JSON-Ausgabe. Der Aufruf am Port und die
  Ausgabefelder werden getrennt beobachtet. Die bekannte Sequenz kommt aus dem Betreiberbestand in den Aufruf.
  Die Sequenz einer Befundstelle kommt aus dem Bericht. Für den Schlüsselbestand nutzt der Fall ein temporäres
  TSV mit öffentlichen Schlüsseln aus Testschlüsselpaaren.

### Satz- und Zustandsmatrix

| Stelle und Eingänge | Beobachtbares Ergebnis in Unit | Produkt- oder Integrationsbeleg und Grenze |
|---|---|---|
| `SPEC-282` Einleitung und Nr. 1 a)–c), `SPEC-256` Nr. 1 und 6. Registry mit gleichen Typen und Modulen, mit abweichender Typbeschreibung, Legacy- und Berechnungsstand-Profil. | Gleiche Eingabe liefert zweimal bytegleiche Datei. Unterschiedliche Typbeschreibung zeigt sich in der Registry-Datei. Profil- und Delegationsfälle prüfen Modul-/Tabellenmenge und den unveränderten Inhalt bis zum vorgesehenen Installereingang. | `DdlFixtureCoreTest` vergleicht `Referenzschema.registry` und `recalculationStands` jeweils bytegleich mit ihrem Commit-Fixture. `PostgresSchemaDurchstichTest` beobachtet die IAM-Modultabellen, die Command-Tabelle und zwei benannte Indizes der vorbereiteten Datenbank. `RecalculationStandUpgradePostgresTest` liest den Altbestand nach dem Generatorübergang und beobachtet den Worker. Generator, Adapterableitung und weitere Kompositionen haben ihre eigenen Läufe. Das Ablageschema trägt 341; Pins und Herkunft nach `SPEC-282` Nr. 2/3 hält der Build. |
| `SPEC-256` Nr. 2 a) und b), `SPEC-282` Nr. 1 c). Vollständiger gebundener Registry-Text-Plan; je abweichender Schemafingerabdruck, fehlender Konvertierungsbeleg, unzulässiger Planstatus oder abweichende DDL/Report-Fassung. Je passender und unpassender Ausgangs- und Zielkatalog. | Beide Dateifingerabdrücke und Katalogwerte separat gebunden. Artefaktabweichung stoppt vor Öffnen der Installationsverbindung. Ausgangsabweichung stoppt vor DDL; Zielabweichung endet mit Rücknahme. Der Erfolg verlangt die beobachtete Folge exklusiver Zugang, Prüfung des Ausgangs, DDL, Zielprüfung, Commit. | `RegistryTextUpgradeDurchstichTest` beobachtet Abweichungen beider Kataloge und den erhaltenen Ausgangsstand nach Zielabweichung. Der Rollback-Vergleich liest SQL-NULL direkt. Nach dem Erfolg liest der Fall Altwerte, fehlende optionale Werte und Historie am Objektport und prüft fachliche Gleichheit und Eindeutigkeit. Die Generatorausgabe trägt das SQL-Orakel. Erfolgreicher NULL-Erhalt und Sperrwirkung brauchen je eine direkte Datenbankbeobachtung. |
| `SPEC-256` Nr. 2 c), `SPEC-441` Nr. 4 f) (1). Schema mit echter Historie, zusätzlicher ähnlich benannter Objekttabelle und falscher Schlüsselform; vollständiger bzw. unvollständiger Plan; Ursprung ohne Spalte und Ziel mit nullable Herkunft, abweichender Typ oder Form. | Die Projektion übernimmt allein Historien mit dem vorgesehenen Schlüssel, deterministisch und mit der vorgesehenen Herkunftsspalte allein im Ziel. Unvollständige Historienmenge und falsche Spaltenform stoppen im jeweils zuständigen Katalogvergleich. | `ProvenanceUpgradeCatalogTest` prüft die vollständige Menge und weist einen Teilplan in der Vorbereitung gegen beide Referenzkataloge sowie bei der Installation vor DDL ab. `ObjectVersionProvenancePostgresTest` prüft alte Registry- und Legacy-Versionen ohne Beleg, die Zielabweichung mit Rollback im Registry-Pfad sowie den Herkunftsbeleg der neuen Registry-Version am Objektport. Herkunft nach Outbox-Bereinigung ist sein eigener Fall. Adapterpersistenz trägt Slice 340. |
| `SPEC-222` Nr. 4 a), e)–g), `SPEC-352` Nr. 4, `SPEC-482` Nr. 1 und 2. Ergebnis ohne Befund, nur `NOTICE`, `NOT_EXECUTED`, `MANIPULATION`, Mischung aus letzterem und nicht ausführbarer Prüfung. Mehrere Mandanten und Installation, bekannte und fehlende Sequenz je Geltungsraum. | Die Portaufrufe erhalten je Geltungsraum seine bekannte Sequenz. Die JSON-Zeilen nennen die geprüften Geltungsräume und vorhandenen Befundstellen, bei `NOT_EXECUTED` ohne Prüfgrenzen und mit leerer Befundliste. Die Ausgabe enthält keine Audit-Nutzinhalte oder Schlüssel. Status 1 hat Vorrang vor 2, sonst 0. | `AuditVerifierDurchstichTest` belegt AVR-SC-01 bis AVR-SC-03 mit dem PostgreSQL-Portaufbau der Vertragsfälle. Der Operator-JVM-Fall prüft die Status 0, 1 und 2 in getrennten Aufrufen und weist einen Befund bei erhöhter bekannter Sequenz aus. Ein weiterer JVM-Fall belegt `NOTICE` mit `FINDINGS`, Zeitfenster und Status 0. Die gemeinsame Rangfolge prüft der neue Unit-Fall. `StoredAuditVerifierTest` und die Adapterbelege tragen Kettenprüfung und Lesebild. Restore und Retention haben ihre eigenen Auslöser. |
| `SPEC-222` Nr. 4 h) und Nr. 6, `SPEC-352` Nr. 3, `SPEC-458` Nr. 1 und 3. Geladener leerer Geltungsraum, fehlender Geltungsraum, unlesbare oder mehrdeutige Datei, verschiedenes Schlüsselmaterial mit gleicher Kennung in getrennten Beständen, dasselbe Schlüsselpaar in zwei Bereichen, `ED25519` oder `ECDSA_P256` mit Metadaten. | Geltungsraum mit Zeile und ohne Schlüssel liefert leer. Fehlender Bestand ist ungeladen; eine unlesbare bzw. mehrdeutige Datei liefert keinen Teilbestand. Schlüssel und bekannte Sequenz werden je Bereich gelesen, Installation ohne Mandant. Die Einheit kennt nur öffentliche Schlüssel und bietet keinen wirksamen Signaturweg. | [Betreiberanleitung](../../../../docs/referenzanwendung/audit-pruefung.md) trägt TSV und öffentlichen Schlüsselbestand. Der JVM-Fall beobachtet einen ungeladenen Bereich und die Abweisung desselben öffentlichen Schlüssels in zwei Bereichen bei abweichender Base64-Darstellung. Die Prüfung der P-256-Kurve und die Signaturwirkung trägt die Kettenprüfung. Dateirechte gehören zur Ausführungsumgebung. |

Der Nachweisstand steht in
[429](../done/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md#7-closure-notiz)
§7. E2E-028 verlangt den Initialisierungsablauf. E2E-022 verlangt unter anderem ein manipuliertes Ereignis der
Installationskette nach Paketfreigabe. Die Matrix belegt den Betreiberaufruf und die beobachteten Portfälle.
START-E2E-001 verlangt den Anwendungsstart. Die Upgrade-Gegenproben belegen die in der
[Upgrade-Anleitung](../../../../docs/referenzanwendung/registry-text-upgrade.md) beschriebenen technischen Übergänge.
Die fachlichen Statuscodes stammen aus der Operator-JVM. Der dokumentierte direkte Skriptaufruf reicht sie unverändert
durch. `make audit-chain-verify` meldet ein fehlgeschlagenes Rezept mit seinem eigenen Exit-Code.

**Exklusiver Zugang.** Der vorhandene Text-Upgrade-Durchstich prüft Erfolg und Rücknahme an PostgreSQL. Die
Sperrzusage aus `SPEC-256` Nr. 2 b) braucht am bestehenden Träger zusätzlich die Beobachtung einer konkurrierenden
Verbindung, etwa eines abgewiesenen Zugriffs mit `NOWAIT` nach dem beantragten exklusiven Zugang und vor dem
ersten DDL. Der Unit-Fall beobachtet die Anforderung der Sperre und ihre Reihenfolge zum Katalogvergleich.

**Gezielte Gegenproben vor dem Review.** Die Zustands- und Satztabelle ordnet jeder testbaren Zusage den passenden
regulären Unit- oder Integrationsfall zu. Zu jeder Fehlerklasse nennt sie eine gezielte Gegenprobe, die den
zugesagten Fehlerausgang am richtigen Träger beobachtet. Bereits beobachtete Gegenproben behalten ihren
Prüfstand als Beleg. Für eine ausgewählte Code-Mutation gilt der getrennte Prüfstand nach `AGENTS.md` §6.

**JDBC-Ausnahme.** Eine Klasse ist erst mit JaCoCo-Zweigzahl 0 auf dem übersetzten Stand und mit einem
realen Beleg sämtlicher ausgelagerter Operationen geeignet. Gibt es nach dem Startabgleich noch keinen
Eintrag und trifft die Ausnahme tatsächlich zu, trägt dieser Slice die Auswertung, `make coverage-fixtures`,
`SPEC-537` und `SPEC-539` nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8. Sonst bleibt sie im Nenner.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`). [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`; seine [Folgeentscheidung](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ist `Accepted`.
[slice-352](../done/slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md)
liegt in `done/`.
Der Modul-WIP-Platz nach [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei. In Welle 004
sind weder 315, 316 noch ein gleichzeitig an der Referenzkomposition schreibender Slice in `in-progress/`.
§3 enthält die Startmessung und für eine geplante JDBC-Ausnahme den realen Integrations- oder Durchstichträger.

**Rückführungen**

- `in-progress` → `next`, wenn der gemessene Rest oder eine Testnaht den in §3 umrissenen Umfang sprengt.
  Der Planner teilt nach Lieferpunkt; eine notwendige weitergehende Änderung erhält eine eigene Planung.
- `in-progress` → `open`, wenn ein paralleler Kern-Slice die betroffene Komposition oder den genutzten
  Port ändert. Der Slice startet nach dessen Closure auf neu vermessenem Stand.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, `make coverage-check` meldet für `referenzanwendung` mindestens
80 % der Zeilen oder §7 nennt die Spec-Lücke, die es verhindert, und die Closure-Notiz verankert Review und
Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Teil der Restzeilen kann eine andere Normschicht oder eine unbelegte CLI-Variante betreffen.
  §3 misst den Abstand und §7 nennt den angemessenen Träger für eine konkrete Spec-Lücke.
- Die Katalogprüfung und die Statusrangfolge der Auditprüfung können in Fixtures plausibel aussehen,
  während eine echte Komposition anders reagiert. §3 führt für physische und betriebliche Wirkung
  getrennte reale Träger; das dokumentierte TSV grenzt die eingelesenen Bestände ab.
- Die Eignung einer JDBC-Klasse hängt von wirklich ausgeführten Operationen und der vom Compiler
  erzeugten Zweigzahl ab. §4 entscheidet anhand der beiden Belege über einen Eintrag.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Die Sub-Area `*` trägt die Testquellen der Referenzanwendung, die
schmalen Nähte am Hauptcode und die Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/fitness-mutation-wirkungslos` verlangt isolierte
Gegenproben je tragender Entscheidung. `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` bindet den
Neuschnitt an die Größe des gemessenen Rests. `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` und
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` berühren die Grenze zwischen Kompositionsorakel,
Adapterfall und Katalog-Szenario in §3. Fälle belegen die beobachtete Zusage, einschließlich der dokumentierten
Freiheit bei der Ausgabereihenfolge.

Alle berührten Sub-Areas GF.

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

**Verantwortlich:** Codex · Zweig: `slice-353`.

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Unit-Fälle belegen die Bindung der Upgrade-Pläne an ihre Schemaartefakte und die Projektion
der Versionshistorien, die Schemaauswahl der Referenzanwendung sowie Ausgaben, Status und Schlüsselbestand
der Offline-Auditprüfung. §3 ordnet die physische Wirkung den bestehenden PostgreSQL- und Kompositionsfällen zu.

**Etappe und Modulziel:** Der Operator hat am 2026-12-16 die fachlich belegbaren Fälle als Etappe freigegeben.
Der Abschluss belegt die drei Lieferpunkte. §7 hält den Modulwert, die Untergrenze und den gemessenen Rest bis
80 % fest und ordnet offene Fallfamilien ihren vorhandenen Nachweisplänen oder der offenen Planung zu.
Das Modulziel von 80 % Unit-Zeilenabdeckung gehört zur
[Wellen-Closure](../wave-011-testabdeckung.md#3-closure-trigger-welle-schließt).

**Abgrenzung**

- Basiskomposition und schreibfreie Audit-Verdrahtung gehören zu
  [slice-351](../done/slice-351-basiskomposition-der-referenzanwendung-abdecken.md), Ziele, Freigabe und das
  fachliche Modell zu
  [slice-352](../done/slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md).
  Hier zählen deren Schema- und Audit-Eingänge als vorgegebene Eingaben der Referenzwerkzeuge.
- Die SQL-Wirkung des Audits und der Versionsherkunft im Adapter trägt
  [slice-340](../done/slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md), die externe Archivablage
  [slice-341](../done/slice-341-postgresql-archiv-abdecken.md), Wiederanwendung und explizite Abschaltung die
  [Slices 315](../open/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) und
  [316](../open/slice-316-explizite-archivabschaltung-anbinden.md). Der Betreiberlauf verwendet den prüfenden Port.
  Aufbewahrung, Restore, Prüfpunktbildung, Signaturprüfung und Regelaktivierung haben dort bzw. im Kern ihre Träger.
- Der Build führt gepinnte Generatoren und reale PostgreSQL-Gegenproben (§3). Unit-Fälle beobachten Eingaben,
  Entscheidungen und Ausgaben der Anwendung an bestehenden Ports oder an den schmalen Nähten aus §3.
  Der Berechnungsstand-Installer trägt seine Altbestandsregeln im Adapter (slice-339). In `Referenzschema`
  zählt seine Delegation. `BlfModelMeasurement` gehört zur Messung von `make skalierungsmessung` (Welle §6).
- Bestehende Unit-Kommentare trägt
  [slice-459](../done/slice-459-referenzanwendung-unit-testkommentare-in-tag-form-bringen.md).
  Die neuen Unit-Orakel liegen im Quellsatz `test`. Der bestehende PostgreSQL-Träger hält die physische Wirkung (§3).
  Die Etappe misst die bestehenden JDBC-Klassen weiter im Modul. Für die Zeilenmessung zählt `make test`.
- Die Katalog-Orakel für konkurrierende Objektversionen und Löschung, Aktivierung und Rückschreibvorrang,
  Mandantenlöschlauf sowie Prozess, Broker, Tresor und Keycloak liegen in der geplanten Welle 007 bei
  [456](../open/slice-456-versionskonflikt-und-objektloeschung-im-e2e-belegen.md),
  [457](../open/slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md),
  [458](../open/slice-458-mandantenloeschlauf-im-e2e-belegen.md) und
  [463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md).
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

- [x] Versionswechsel. Die Unit-Fälle prüfen die gebundenen, versionierten Eingaben des Registry-Text-Plans
      und die vollständige Projektion der geeigneten Versionshistorien. §3 weist benachbarte physische
      Übergänge, Katalogabweichung und Rücknahme ihren bestehenden PostgreSQL-Fällen zu.
- [x] Schemaeingänge. Die vorhandenen Fixture-Bytevergleiche für Registry und Berechnungsstand bleiben Belege.
      Der Legacy-Fall hält die vorgesehenen Module und Tabellen. Der Berechnungsstand-Installer weist eine
      fehlende DDL-Datei vor der Verbindung ab. §3 weist die Datenbank- und Generatorbelege aus.
- [x] Offline-Audit. Die Einsatzfälle unterscheiden Mandanten und Installation, fehlende und geladene leere
      Schlüsselbestände, die JSON-Ausgabe und die Rangfolge der fachlichen Status 0, 1 und 2. Die Prüfung
      erhält die bekannte Sequenz als Portargument. Die Datei liefert die öffentlichen Schlüssel des
      abgefragten Geltungsraums.

### Abnahme und Closure

- [x] Die Satz- und Zustandsmatrix in §3 benennt je betroffener Zusage Fall, bestehende Probe mit Träger oder
      begründete Grenze.
- [x] Untergrenze. Die Untergrenze des Moduls in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` folgt dem
      Schlusslauf nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
      Nr. 7 und steht an beiden Stellen gleich. §7 nennt Ausgangs- und Schlussmessung mit Commit, gedeckten und
      gesamten Zeilen, Untergrenze sowie `max(0, ceil(0,8 × gesamte Zeilen) − gedeckte Zeilen)` als Modulrest.
      Der Schnitt hält die freigegebene Untergrenze von 35 % oder hebt sie nach der Sperrklinke an.
- [x] Nachweise gemäß [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten). Jede testbare Zusage der Etappe
      verweist in §3 auf einen bestandenen Unit- oder Integrationsfall. Für jede Fehlerklasse nennt die Tabelle
      eine gezielte Gegenprobe mit Fall, Ausgang und Prüfstand. §7 verankert die verbleibenden Nachweisgrenzen.
- [x] Der Diff enthält Unit-Fälle, schmale Testnähte nach Bedarf, die generierte Matrix, Laufstempel und eine
      nach der Sperrklinke fällige Anhebung. Jeder Fall trägt seine tatsächlich geprüften Stellen als `@spec`.
      `make spec-abdeckung` endet mit Exit 0 ohne Formbefund; die Matrix stammt aus dem letzten Merge-Stand.
- [x] `make gates` und `make stempel-check` sind grün. Eine fehlende gültige Integrations- oder Generator-Einheit
      wird nach `make contract-test` mit `make integration-test` erneuert und ihr Stempel committet
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Wegen der Änderungen unter `referenzanwendung/` fährt die Closure alle E2E-Targets nach `SPEC-542`
      Anm. 10 Nr. 1 nacheinander. Das sind derzeit `make e2e-embedded` und `make keycloak-e2e-embedded`. Sie
      laufen nach letztem Merge von `main` in den Zweig und vor dem Merge nach `main`. §7 verankert Exit 0
      und Commit je Target. Bei Rot geht der Stand an den Implementer zurück
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).

- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/test/` (Vorschläge `RegistryTextUpgradeTest.kt`, `ReferenzschemaTest.kt`, `AuditOfflinePruefungTest.kt`) | neu oder gezielt ergänzen | Unit-Orakel der drei Lieferpunkte; `DdlFixtureCoreTest` als bestehender Beleg |
| `RegistryTextUpgradePlan.kt`, `ObjectVersionProvenanceUpgrade.kt` unter `referenzanwendung/src/main/` | bedingt | Gebundene Dateien und reine Historienprojektion; die native Installation trägt ihr bestehender Datenbankpfad |
| `Referenzschema.kt` unter `referenzanwendung/src/main/` | bedingt | Auswahl und Delegation am Testeingang prüfen; Ableitung und Dateiausgabe verwenden die vorhandenen Schnittstellen |
| `AuditChainVerification.kt` unter `referenzanwendung/src/main/` | bedingt | Auswertung über vorhandenen `AuditVerifier` plus schmalen Mandantenleseeingang erreichbar machen; `AuditOperatorKeyFile` bereits über Datei testbar |
| `harness/README.md` §Sensors und `harness/sensors/test.md` | update | Geänderte Bindung des Unit-Sensors |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Neu erzeugte Matrix, Test- und Messstempel aus echten Läufen |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | bei Anhebung | Sperrklinke, gleicher Wert in beiden Trägern |

**Startabgleich.** Das Liefergate von
[Slice 459](../done/slice-459-referenzanwendung-unit-testkommentare-in-tag-form-bringen.md) auf `38797ec6d`
meldet Exit 0 und 422 von 1.187 Unit-gedeckte Zeilen (35,5 %) bei Untergrenze 35 %. Für 80 % sind bei diesem
Nenner 950 gedeckte Zeilen nötig, der Rest vor der Etappe beträgt 528 Zeilen.
Die untersuchten Dateien `RegistryTextUpgrade`, `RegistryTextUpgradePlan`, `ObjectVersionProvenanceUpgrade`,
`Referenzschema`, `AuditChainVerification` und `AuditOperatorKeyFile` enthalten zusammen 342 offene Zeilen.
Allein diese Familien lassen bei gleichem Nenner selbst bei vollständiger Deckung mindestens 186 Zeilen zum
Modulziel offen. Zielversionsprojektion, Rollenmodell und lokale Übergabe an den Anwendungsstart sind
Kandidaten für die weitere Modulplanung.

### Nähte für prüfbare Entscheidungen

- `RegistryTextUpgradePlan` und die Herkunftsprojektion verwenden echte temporäre YAML-, JSON- und DDL-Dateien.
  Der Unit-Fall liest die gebundenen Eingaben und prüft je eigener Fehlerklasse die Validierung. Die
  Herkunftsprojektion entscheidet anhand neutraler Tabellen und Schlüssel. Katalogvergleich, DDL, Commit und
  Rücknahme bleiben im bestehenden Installationsablauf mit derselben PostgreSQL-Verbindung.
- Schemaableitung verwendet die reale `TypeRegistry` mit kleinen Typen und die vorhandenen neutralen
  Schemaressourcen. Falls die Profilwahl eine Naht braucht, erhält sie Dateiziel, Konfiguration und
  Aufrufe der vorhandenen Upgrade-Einstiege statt eines Doubles für JDBC oder für den Schemaadapter.
- Der Auswertungsschritt erhält bei Bedarf die Mandantenauflistung und den bestehenden `AuditVerifier`
  als Eingänge. Die Produktionsbindung entsteht weiterhin über `AuditVerificationComposition`.
  Der Unit-Fall liefert Prüfberichte aus dem Port und liest die JSON-Ausgabe. Der Aufruf am Port und die
  Ausgabefelder werden getrennt beobachtet. Die bekannte Sequenz kommt aus dem Betreiberbestand in den Aufruf.
  Die Sequenz einer Befundstelle kommt aus dem Bericht. Für den Schlüsselbestand nutzt der Fall ein temporäres
  TSV mit öffentlichen Schlüsseln aus Testschlüsselpaaren.

**Erster Schnitt der Versionswechsel.** `RegistryTextUpgradeTest` schreibt im temporären Verzeichnis
ein neutrales Quell- und Zielschema, den Generatorbericht, die DDL und den Auftrag. Er bildet SHA-256
unabhängig und beobachtet den gültigen Übergang bis zum ersten Verbindungsbezug. Die Proben variieren
jeweils einen der vier Dateidigests oder das vorhandene Konvertierungsdiagnostikum. Der Aufrufer sieht
die Abweisung, bevor der Verbindungslieferant läuft. Die Bindung von Bericht und DDL mit gleichem Inhalt
ist der technische Dateivertrag. Exklusive Sperre, Katalogvergleich und Commit liegen beim Produktträger.

Die Herkunftsprojektion liefert geordnete neutrale Quell- und Zieltabellen aus zwei unsortierten geeigneten
Historien. Ähnlicher Tabellenname und abweichender Schlüssel allein reichen bei der Auswahl nicht aus.
Jedes Ziel ergänzt die Spalte `provenance` als einfaches nullable JSON; die Quelle führt den primären
Schlüssel ohne diese Spalte. Eine fehlende geeignete Historie und eine Historie mit verpflichtender
Herkunft lassen beide Projektionsdateien aus.

**Schemaeingang.** `ReferenzschemaTest` vergleicht das neutrale Legacy-Artefakt mit einer fest benannten
Modul- und Tabellenmenge. Die Module liefern ihre realen Ressourcen, die vier Adaptertabellen sind Teil der
Legacy-Ergänzung. Die vorhandenen `DdlFixtureCoreTest`-Fälle halten die Bytegleichheit des Registry-Artefakts
und der Berechnungsstand-Ergänzung. Die Probe auf fehlende DDL verwendet das reale temporäre Dateiziel und
einen Verbindungslieferanten, dessen Aufruf den Test fehlschlagen lässt.

**Offline-Auswertung.** `AuditChainVerification` erhält für die Auswertung die gelesene Mandantenliste, den
bestehenden `AuditVerifier` und den geladenen Schlüsselbestand. Der Produktionseinstieg baut weiterhin
`AuditVerificationComposition` und verwendet deren Mandantenliste und Prüfport. Die Unit-Probe zeichnet
die bekannten Sequenzen und die getrennten Geltungsräume auf. Sie hält die JSON-Ausgabe, Status 0/1/2
und den Vorrang eines gemeldeten Befunds der Schwere `MANIPULATION` vor `NOT_EXECUTED` fest. Ein regulärer
Portfehler bleibt als `NOT_EXECUTED` im betroffenen Geltungsraum sichtbar. Die tatsächliche Auditverifikation
trägt der bestehende Produktlauf.

Für geladene, fehlende und abgewiesene Bestände nutzt `AuditOfflinePruefungTest` eine temporäre TSV.
Die positive Probe liest getrennt einen öffentlichen Testschlüssel des Mandanten und der Installation.
Eine ungültige Sequenz macht nach dem TSV-Dateivertrag den gesamten Bestand ungeladen.

### Satz- und Zustandsmatrix

| Stelle und Eingänge | Beobachtbares Ergebnis in Unit | Produkt- oder Integrationsbeleg und Grenze |
|---|---|---|
| `SPEC-282` Nr. 1 a)–c), `SPEC-256` Nr. 1 und 6. Neutrale Registry-, Legacy- und Berechnungsstand-Artefakte, vorhandene bzw. fehlende DDL-Eingabedatei. | Registry- und Berechnungsstand-Bytes entsprechen dem eingecheckten Soll. `Referenzschema.legacy()` liefert die erwartete Modul- und Tabellenmenge. Eine fehlende DDL-Datei am Berechnungsstand-Installer endet vor Aufruf des Verbindungslieferanten. | `DdlFixtureCoreTest` trägt die bestehenden Bytevergleiche. `PostgresSchemaDurchstichTest` prüft die tatsächlichen Tabellen und Indizes. `RecalculationStandUpgradePostgresTest` liest den Altbestand nach dem Generatorübergang und prüft den Worker. Generator und Ablageschema haben ihre eigenen Läufe. |
| `SPEC-256` Nr. 2 a) und b), `SPEC-282` Nr. 1 c). Gültiger Registry-Text-Plan und je abweichender einzelner Dateifingerabdruck oder fehlender Konvertierungsbeleg. | Die Planvalidierung bindet Quell- und Zielartefakt getrennt. Der Fall bestimmt die erwarteten Dateidigests unabhängig aus den neutralen Dateien. Abweichung bzw. fehlender Beleg stoppt vor Öffnen der Installationsverbindung. DDL- und Reportbindung folgen der [Upgrade-Anleitung](../../../../docs/referenzanwendung/registry-text-upgrade.md). | `RegistryTextUpgradeDurchstichTest` trägt Katalogabweichungen vor DDL bzw. Commit und den erhaltenen Ausgangsstand nach Rücknahme. Der Erfolg liest Altwerte und fehlende optionale Werte am Objektport. Die direkte Beobachtung exklusiver Sperre und erfolgreichen SQL-NULL-Erhalts gehört zur Produktseite und bleibt offen. |
| `SPEC-256` Nr. 2 c), `SPEC-441` Nr. 4 f) (1). Neutrales Schema mit zwei geeigneten Versionshistorien in unsortierter Folge, ähnlich benannter Tabelle und abweichender Schlüsselform, Schema ohne geeignete Historie. | Die Projektion übernimmt die geeigneten Historientabellen anhand der Schlüssel, in der erwarteten Reihenfolge. Die Herkunftsspalte ist allein im Ziel vorhanden und lässt NULL zu. Ein Schema ohne geeignete Historie wird abgewiesen. | `ProvenanceUpgradeCatalogTest` weist einen Teilplan in Vorbereitung und Installation ab. `ObjectVersionProvenancePostgresTest` beobachtet Herkunft nach Erfolg und die erhaltenen Daten nach Zielabweichung. Den Persistenzport trägt Slice 340. |
| `SPEC-222` Nr. 4 a), e)–g), `SPEC-352` Nr. 4, `SPEC-482` Nr. 1 und 2. Ergebnis ohne Befund oder nur `NOTICE`, `NOT_EXECUTED`, gespeicherte Befundklasse `MANIPULATION`, Kombination der letzten beiden. Mehrere Mandanten und Installation mit bekannter oder fehlender Sequenz. | Mandant und Installation erhalten ihre eigene bekannte Sequenz am vorhandenen Prüfport. Die JSON-Zeilen nennen Geltungsraum und vorhandene Befundstelle, bei `NOT_EXECUTED` ohne Prüfgrenzen und mit leerer Befundliste. Die Auswertung verwendet die vom Port gelieferten Status und die Rangfolge 1 vor 2 vor 0 aus der [Betreiberanleitung](../../../../docs/referenzanwendung/audit-pruefung.md). | `AuditVerifierDurchstichTest` belegt AVR-SC-01 bis AVR-SC-03 mit dem PostgreSQL-Port, die Status 0/1/2 in getrennten Operatoraufrufen und `NOTICE` mit `FINDINGS`. `AuditPruefLesebildIntegrationTest` trägt die Adapterwirkung. Die gemeinsamen Unit-Orakel prüfen Übergabe und Ausgabe. |
| `SPEC-222` Nr. 4 h) und Nr. 6, `SPEC-352` Nr. 3, `SPEC-458` Nr. 1 und 3. Geladener leerer Geltungsraum, fehlender Geltungsraum, gültiger öffentlicher Schlüssel, ungültiges oder mehrdeutiges TSV. | Ein geladener leerer Bestand liefert die leere Menge, ein fehlender ist ungeladen. Ein gültiger Eintrag liefert den Schlüssel im richtigen Geltungsraum. Eine ungültige Zeile ergibt den dokumentierten Fehler für den gesamten Bestand. Die Unit-Probe arbeitet mit öffentlichen Testschlüsseln. | Die Betreiberanleitung trägt das TSV. Der vorhandene JVM-Fall beobachtet einen ungeladenen Bereich und die Abweisung desselben öffentlichen Schlüssels in zwei Bereichen. Signaturwirkung und Kurvenprüfung tragen eigene Produktfälle. |

Der Nachweisstand steht in
[429](../done/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md#7-closure-notiz)
§7. E2E-028 verlangt den Initialisierungsablauf. E2E-022 verlangt unter anderem ein manipuliertes Ereignis der
Installationskette nach Paketfreigabe. Die Matrix belegt den Betreiberaufruf und die beobachteten Portfälle.
START-E2E-001 verlangt den Anwendungsstart. Die Upgrade-Gegenproben belegen die in der
[Upgrade-Anleitung](../../../../docs/referenzanwendung/registry-text-upgrade.md) beschriebenen technischen Übergänge.
Die fachlichen Statuscodes stammen aus der Operator-JVM. Der dokumentierte direkte Skriptaufruf reicht sie unverändert
durch. `make audit-chain-verify` meldet ein fehlgeschlagenes Rezept mit seinem eigenen Exit-Code.

**Physische Nachweisgrenze.** Der vorhandene Text-Upgrade-Durchstich prüft Erfolg und Rücknahme an PostgreSQL.
Die Wirkung der exklusiven Sperre und unmittelbar nach dem erfolgreichen Upgrade erhaltenes SQL-NULL
bleiben am PostgreSQL-Träger offen. §7 weist diesen Rest neben dem gemessenen Unit-Rest aus.

**Gezielte Gegenproben vor dem Review.** Die Zustands- und Satztabelle ordnet jeder testbaren Zusage den passenden
regulären Unit- oder Integrationsfall zu. Zu jeder Fehlerklasse nennt sie eine gezielte Probe mit dem
vertraglichen Fehlerausgang am zuständigen Träger. Bereits beobachtete Gegenproben behalten ihren Prüfstand.

### Gelaufene Gegenproben und Ausgänge

`f05149fae` lief auf JDK 21 und JDK 25. Die Unit-Orakel beobachten die Grenzen vor Datenbankzugriff oder
am bestehenden Port. Zur physischen Wirkung gelten die in der Satztabelle benannten Prüfstände.

| Fehlerklasse | Fall und beobachteter Ausgang |
|---|---|
| Bindung der Upgrade-Eingänge | `RegistryTextUpgradeTest` · „Jede einzeln abweichende Dateibindung endet vor dem Verbindungsbezug“. Abweichender Quell-, Ziel-, DDL- oder Reportdigest führt jeweils zur Abweisung ohne Verbindungsbezug. |
| Konvertierungsbeleg | `RegistryTextUpgradeTest` · „Der Installer weist einen Plan ohne Konvertierungsbeleg vor der Verbindung ab“. Die sonst gebundene Typänderung endet vor dem Verbindungslieferanten. |
| Herkunftsprojektion | Abweichender Historienprimärschlüssel lässt keine geeignete Tabelle übrig. Verpflichtende Herkunft lässt sich nicht projizieren. In beiden Fällen entsteht keine Quell- oder Zielprojektion. |
| DDL-Eingang | `ReferenzschemaTest` · „Fehlende DDL für den Berechnungsstand lässt den Verbindungslieferanten unberührt“. Der fehlende Dateipfad ist die beobachtete Fehlerstelle. |
| Audit ohne ausführbare Prüfung | `AuditOfflinePruefungTest` · „Ein ungelaufener Geltungsraum ergibt Status zwei mit leerer Befundliste“ und „Ausfälle der Mandantenprüfung und der Installationsprüfung behalten ihre Geltungsräume“. Beide liefern `NOT_EXECUTED` ohne Prüfgrenzen. |
| Vorrang eines Befunds | `AuditOfflinePruefungTest` · „Ein gemeldeter Prüfungsbefund mit Fehlerstatus hat Vorrang vor Nichtausführung“. Vorliegender Bericht mit `MANIPULATION` liefert Status 1 und seine Auditkennung. |
| Ungeladener Schlüsselbestand | `AuditOfflinePruefungTest` · Ohne Scope-Zeile bleibt der Bestand ungeladen. Ein ungültiger Sequenzwert verhindert auch die Übernahme des ansonsten gültigen Teils. |

Die positiven Gegenstücke beobachten erste Verbindungsanfrage, geordnete neutrale Historien, die
unabhängige Legacy-Tabellenmenge, Status 0 bei Hinweisbefund und einen öffentlichen Schlüssel je
gebundenem Bereich. Der native Adapter hält weiterhin die tatsächliche Prüfkette, den Katalog und
die Datenbankwirkung.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`). [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`; seine [Folgeentscheidung](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ist `Accepted`.
[slice-352](../done/slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md)
liegt in `done/`.
[slice-459](../done/slice-459-referenzanwendung-unit-testkommentare-in-tag-form-bringen.md) liegt auf `main`
in `done/`. Der fachliche Etappenzuschnitt und der gemessene Startstand stehen in §1 und §3.
Der Modul-WIP-Platz nach [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei. In Welle 004
sind weder 315, 316 noch ein gleichzeitig an der Referenzkomposition schreibender Slice in `in-progress/`.

**Rückführungen**

- `in-progress` → `next`, wenn eine zusätzliche Testnaht den in §3 umrissenen Umfang sprengt.
  Der Planner teilt nach Lieferpunkt; eine notwendige weitergehende Änderung erhält eine eigene Planung.
- `in-progress` → `open`, wenn ein paralleler Kern-Slice die betroffene Komposition oder den genutzten
  Port ändert. Der Slice startet nach dessen Closure auf neu vermessenem Stand.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die drei Lieferpunkte sind durch die beobachteten Fälle belegt. `make gates` und die Produktdurchstiche sind
auf dem Lieferstand grün. `make coverage-check` bestätigt die nach Sperrklinke gültige Untergrenze. §7 verankert
Review und Verifikation und weist den gemessenen Modulrest bis 80 % zusammen mit den verbleibenden Trägern aus.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Teil der Restzeilen betrifft die Datenbankwirkung oder eine andere Normschicht.
  §3 ordnet vorhandene Träger zu und §7 hält den offenen Rest für die Modulplanung fest.
- Die Katalogprüfung und die Statusrangfolge der Auditprüfung können in Fixtures plausibel aussehen,
  während eine echte Komposition anders reagiert. §3 führt für physische und betriebliche Wirkung
  getrennte reale Träger; das dokumentierte TSV grenzt die eingelesenen Bestände ab.
- Der PostgreSQL-Nachweis für Sperrwirkung und erfolgreichen SQL-NULL-Erhalt braucht direkte
  Beobachtungen am vorhandenen Produktträger. §7 weist die noch offenen Orakel aus.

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

**Technischer Stand.** Auf `72c73f7be` tragen sieben Unit-Fälle die gebundenen Upgrade-Eingänge und die
Historienprojektion, zwei das Legacy-Schema und den DDL-Eingang, sieben die Auswertung und den öffentlichen
Schlüsselbestand der Offline-Auditprüfung. Die 16 neuen und zehn vorhandenen DDL-Fälle bestanden auf JDK 21
und 25. §3 hält die regulären Fehlerorakel je Familie und die Träger der nativen Beobachtungen fest.

| Messung | Commit | Unit-Zeilen | Untergrenze | Rest bis 80 % |
|---|---|---:|---:|---:|
| Ausgang | `38797ec6d` | 422/1.187 (35,5 %) | 35 % | 528 Zeilen |
| Etappe | `72c73f7be` | 597/1.187 (50,2 %) | 50 % | 353 Zeilen |

Der Gewinn beträgt 175 gedeckte Zeilen bei gleichem Nenner. Für das Modulziel sind bei diesem Nenner 950
abgedeckte Zeilen nötig. Die Sperrklinke erhöht die Untergrenze in `SPEC-539` und in der Gate-Konfiguration
auf 50 %. Das Modulziel bleibt in der [Wellen-Closure](../wave-011-testabdeckung.md#3-closure-trigger-welle-schließt).

**Verbleibende Nachweise.**

Der Abgleich der JaCoCo-Proben am technischen Stand ordnet die 590 insgesamt ungedeckten Zeilen
ohne Überschneidung diesen Bereichen zu. Die 353 Zeilen in der Tabelle oben sind der Zielabstand.

| Bereich | Ungedeckte Zeilen | Träger oder weiterer Prüfgegenstand |
|---|---:|---|
| `Basiskomposition` und `BlfModelComposition` | 335 | Weitere Modellprojektion und Rollenübergabe. Die produktive Policy-, Tenant- und Archivbindung trägt Welle 004. |
| `BlfModelMeasurement` | 57 | Skalierungsmessung in Welle §6. |
| Sechs Versionswechsel-, Schema- und Auditdateien dieser Etappe | 169 | Gemischte Anwendungs- und Produktpfade. Die verbleibende Katalog- und Installationswirkung gehört zu den nativen Trägern unten. |
| Übrige Kompositionsdateien | 29 | Unter anderem sechs offene Zeilen in der festen Zielversionsprojektion. Verdrahtung und Lesesichten werden getrennt nach ihrem Produktträger geprüft. |

Die Startparametergrenzen sind durch Slice 351 und Slice 352 belegt. Die offenen Startzweige führen zu
Pool-, Tenant- und Archivbindung. Die typisierte Lifecycle-Fehlerform bleibt beim Trigger der Welle 004.

Katalogvergleich, Rücknahme und Altbestand tragen `RegistryTextUpgradeDurchstichTest` und
`ObjectVersionProvenancePostgresTest`. Die exklusive Sperrwirkung und der direkte Erhalt von SQL-NULL nach
erfolgreichem Upgrade bleiben an diesem PostgreSQL-Produktträger offen. `AuditVerifierDurchstichTest` trägt
weiterhin die Wirkung mit echten Auditdaten. §1 verlinkt die vorhandenen Katalog- und Kompositionsträger.

**Laufbelege.** Der technische Vollgate-Lauf endete um 10:34:25 MEZ mit Exit 0. Die Vertragsprüfung meldet
558 bestandene Fälle. `make stempel-check` bestätigt die fünf gültigen Integrations- und
Generator-Einheiten. `make spec-abdeckung` meldet 2.338 Fälle mit Kennung, 505 Festlegungen ohne Nachweis
und 0 Formbefunde. Alle drei Integrationseinheiten melden `Einheit PASS`. `SPEC-458` erhält einen Unit-Beleg.

Die Produktdurchstiche liefen seriell nach dem Abgleich mit `main` (`8d2ae51dc`) auf `72c73f7be`.

| Target | Laufzeit MEZ | Exit | JUnit |
|---|---|---:|---|
| `make e2e-embedded` | 10:35:16 bis 10:39:48 | 0 | 172 Fälle in `durchstichTest` |
| `make keycloak-e2e-embedded` | 10:39:48 bis 10:42:04 | 0 | 12 Fälle in `keycloakTest`, 1 in `ganzerWegTest` |

Die drei Laufbelege nennen denselben Commit und Artefakt-Digest. Die JUnit-Berichte melden jeweils null
Fehler und übersprungene Fälle. Der spätere Lieferdiff besteht aus Closure-Dokumentation und Verweisen.

**Unabhängige Prüfung.** [Code-Review](../../../reviews/2026-12-16-slice-353-abschluss-review.md) und
[Verifikation](../../../reviews/2026-12-16-slice-353-abschluss-verifikation.md) verankern die Prüfungen.

**Risikoausgänge.** Modulrest und native Orakel bleiben mit den benannten Planungsträgern offen.
Das Risiko einer unzutreffenden Abbildung der Audit-Statusrangfolge ist in dieser Etappe durch den echten
Portträger und die abgeglichenen Fixtures aufgelöst. Die öffentlichen Testschlüssel entsprechen je
Geltungsraum der übergebenen Sequenz. Die Produktdurchstiche belegen den integrierten Stand.

**Steering-Loop.** Bei reihungsfreien Geltungsräumen prüfen die Orakel Menge und Anzahl. Der Fall ordnet
Prüfgrenze und bekannte Sequenz dem beobachteten Bereich zu. Zwei Registerbelege halten die Nachschau zur
[Reihungsfreiheit](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/evidence/slice-353.md)
und zur [Tag-Geltung](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-353.md) fest.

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

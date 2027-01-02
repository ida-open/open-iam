# Slice slice-850: Objekte und Regeln der Basiskomposition herauslösen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-020-basiskomposition-in-bausteinen](../wave-020-basiskomposition-in-bausteinen.md).

**Bezug:**
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md)

**Berührte Spec-Stellen:** `SPEC-283` Nr. 2 · `SPEC-382` Nr. 10 · `SPEC-386` Nr. 6 · `SPEC-428` Nr. 3
und Nr. 7. Der Slice ändert keinen dieser Texte.

**Verantwortlich:** pt9912, Zweig `slice-850`

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Objektkomponente, Regelstände, Neuberechnung und Laufzeit sind ein eigener Baustein, an den
die übrigen Teile sich anschließen. Zwölf E2E-Klassen starten danach ohne Identität, Zugriff, Prozesse,
Provisionierung und Ablage.

**Anlass.** Jede Objektänderung ruft heute alle gebundenen Teile, weil sie immer gebunden sind. Von
diesem Baustein hängen alle folgenden ab, und mit
[slice-860](../open/slice-860-aussteller-abweisungen-herausloesen-und-szenarioklassen-schmal-starten.md) befreit
er 20 Klassen; deshalb steht er vorn.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Teile, die sich anschließen: Sie folgen in eigenen Slices und werden hier nur als Beiträge
  entgegengenommen.
- `BlfModelComposition` bleibt bis auf den Aufruf von `WorkerBinding` unverändert:
  [slice-606](../open/slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md)
  verschiebt sie.
- Acht Klassen mit Szenariokennung, darunter die vier mit Mandantenmodell: `SPEC-283` Nr. 2 verlangt für
  Szenarien heute die Basiskomposition. Sie stehen in
  [slice-860](../open/slice-860-aussteller-abweisungen-herausloesen-und-szenarioklassen-schmal-starten.md); nur
  dafür ist die Regeländerung nötig.
- Kein geänderter Parameter am Konstruktor der Basiskomposition.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Baustein Objekte.** Objektkomponente, Regelstände, Neuberechnung, Nachholen, Abhängigkeiten,
      Auswahl und Laufzeit liegen in einer eigenen Klasse. Andere Teile schließen sich über benannte
      Beiträge an. Die Basiskomposition verhält sich wie vorher.
- [ ] **B. Ausschnitt.** Ein schmaler Start nimmt die Liste seiner Teile entgegen und ersetzt
      `KatalogAusschnitt` aus slice-848. Jede gemeinsame Fixture nimmt einen solchen Aufbau als
      Parameter; ohne Angabe baut sie bis zu ihrer Umstellung die volle Anwendung.
- [ ] **C. Umstellung.** Die zwölf Klassen der Tabelle starten schmal; kein Fall und keine Prüfung
      entfällt.

### Pflichtläufe und Abschluss

- [ ] `make gates` grün. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre Meldung.
- [ ] Der Slice ändert die Verdrahtung: Je ein zusätzlicher Lauf von `make e2e-embedded` über den Runner
      und von `make keycloak-e2e-embedded` ist vor dem Review grün.
- [ ] Der Diff ändert keinen Eingang der Freigabe für zwei Gruppen (`BOUND`, `MARKS` im
      [Runner](../../adr/belege/0241/embedded.py)).
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt
      es eine, läuft `make integration-test`, und die Stempel sind committet (`SPEC-542` Anm. 10 Nr. 6
      a)).
- [ ] Jedes bestehende E2E-Target läuft an der Closure einmal nacheinander mit Exit 0 (`SPEC-542` Anm.
      10 Nr. 6 b) und Nr. 7), nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach
      `main`. `make e2e-embedded` startet über den Runner im Modus `auto` mit `--closure`. §7 nennt
      Exit, Commit, Rechnerprofil, Limits, zeitgleiche Targets, Wartezeit, Laufzeit, Betriebsart und
      deren Grund.
- [ ] §7 nennt für `TenantAllowlistPostgresTest`, `TenantAllowlistInstallationPostgresTest` und
      `SchemaRestartDurchstichTest` den Eingang aus der Aufzeichnung von
      [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md) und ob er eine Klasse
      der Teile enthält, die sie nicht starten. Liegt die Aufzeichnung bei der Closure noch nicht auf
      `main`, geht die Aufgabe an den nächsten Slice der Welle; sein Plan nimmt sie im selben Zug auf.
- [ ] Die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor.
- [ ] §7 mit Lerneintrag, Beobachtungs-Register und einem Ausgang je Risiko aus §6. Die nächste
      Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

`K` steht für `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/`, `T` und `D`
für dasselbe Paket ohne `komposition/` unter `src/test/` und `src/durchstich/`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `K/Objekte.kt` | create | A |
| `K/Objektspeicher.kt` | create | A: Speicher, die vor Autorisierung und Regelkatalog stehen |
| `K/Basiskomposition.kt`, `K/WorkerBinding.kt` | update | A: setzt zusammen, reicht durch; Bindung ohne Typen der Worker |
| `K/BlfModelComposition.kt` | update | A: Aufruf von `WorkerBinding` |
| `T/komposition/Aufbau.kt`, `T/komposition/Ausschnitt.kt`, `T/komposition/AusschnittTest.kt` | create | B: Schnittstelle der Fixtures, Ausschnitt; ersetzen `KatalogAusschnitt` und seinen Test |
| `T/komposition/Objektausschnitt.kt`, `T/komposition/VolleAnwendung.kt`, `D/VollerAufbau.kt` | create | B: je Teil eine eigene Datei, damit der Ausschnitt keinen fremden Typ nennt; Adapter für die volle Anwendung mit den Teilen ohne eigenen Baustein; Bauart für ausdrücklich volle Klassen |
| `K/Referenzwerte.kt`, `T/komposition/BausteinUebergabenTest.kt` | update | B, C: Grants und Grundbestand sind ohne `Basiskomposition` erreichbar; Folge des entfallenen `KatalogAusschnitt` |
| `T/komposition/GeschuetzteBerechnungTest.kt` | update | A: Zelle U2 |
| `T/komposition/ObjektbeitraegeTest.kt` | create | A: Zellen U1 und O2 an der vollen Anwendung, soweit kein vorhandener Fall sie hält |
| `T/komposition/DrivingPortInventoryTest.kt` | update | A: Die Hülle um `ObjectCommandPort` liegt im Baustein |
| `D/AusdruckFixture.kt`, `D/RecalculationPriorityFixture.kt`, `D/TenantIsolationFixture.kt`, `D/ReadRightsFixture.kt`, `D/CalculationGraphFixture.kt`, `D/MutationRightsFixture.kt`, `D/ProtectedValuesFixture.kt`, `D/ProzessRechteFixture.kt`, `D/ObjektFallbackFixture.kt`, `D/ProzessUrheberFixture.kt`, `D/ProzessPseudonymFixture.kt` | update | B: Aufbau als Parameter; `RecalculationPriorityFixture` baut danach schmal |
| `D/ReadBeforeChangePostgresTest.kt`, `D/TenantContextPostgresTest.kt` | update | B: übergeben ab hier den vollen Aufbau ausdrücklich, samt Typ `role`; slice-860 ändert beide Dateien danach nicht |
| Die zwölf Testklassen der Tabelle | update | C |
| `D/HintergrundarbeitDurchstichTest.kt` | create | C: ein Fall aus `NeuberechnungTest`, der die volle Anwendung braucht |
| `D/TenantAllowlistPostgresTest.kt`, `D/TenantAllowlistInstallationPostgresTest.kt`, `D/SchemaRestartDurchstichTest.kt` | update | B: nutzen `Ausschnitt` statt `KatalogAusschnitt` |
| Testdateien in `D`, deren Hilfsfunktionen eine Fixture-Anwendung als `Basiskomposition` entgegennehmen | update | B: Typ `Aufbau`, sonst unverändert |
| `tools/repo/process-proof/` | update | A: gehaltene Körper am neuen Ort |
| `tools/repo/solid/ausnahmen.txt` | update | Zeilen der umgestellten Dateien zu `SOLID-E2E-01` entfallen, soweit es sie gibt |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/durchstich.md`, `harness/sensors/process-proof-check.md` | update | neue Fälle; was die umgestellten Klassen starten; gehaltene Körper |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Baustein Objekte.** Eingang: Datenhaltung, Regelkatalog, Autorisierung, Typen, Grenzen, Beobachtung,
Korrelation, `Objektspeicher` mit dem Tresor für die Löschung und wahlweise der Schlüsselport. Der
Tresor ist auch am Ausschnitt erreichbar. Formen, Gleichheit und Läufe der Pseudonyme bleiben ein
Beitrag und kommen mit slice-851. Beiträge anderer Teile, jeder darf fehlen: Mutationsteilnehmer,
Wächter, Modulanlagen, Rechteprüfung der Änderung, Formen pseudonymisierter Werte, Ruhenssicht, Auslöser
für Prozesse, Broker-Planung, Zielrechte. Ausgang: `ObjectCommandPort`, `ObjectQueryPort`,
`BusinessLogicRuntime`, die Arbeiten der Neuberechnung, Auswahl, Abhängigkeiten, dazu Befehlsbuch,
Auswertung, Regelstände der Worker, Ereignisschreiber und Planung der Neuberechnung; slice-852,
slice-853 und slice-855 nehmen sie entgegen.

**Baureihenfolge.** Die Speicher stehen vor Autorisierung und Regelkatalog, weil die Autorisierung mit
Identität die Beziehungen liest. Der Baustein legt zuerst Regelstände und Ereignisschreiber an.
Beiträge, die sie brauchen, sind Funktionen darüber; er wertet sie aus, bevor er die Objektkomponente
baut. Es bleibt bei den zwei heutigen Instanzen der Regelstände: eine über dem Katalog der Worker, eine
für die Laufzeit. Kein Beitrag legt eine eigene an.

**Muss vorher stehen:** Datenhaltung, `Objektspeicher`, Auftragsspeicher, Autorisierung, Regelkatalog,
`WorkerBinding`; dazu, soweit gewählt, Formen der Pseudonyme, Ruhenssicht, Zielrechte und die Angabe, ob
ein Broker plant. Zugriff, Mutationsteilnehmer und Wächter stehen vor der Objektkomponente, aber erst
nach Regelständen und Ereignisschreiber. Die Prozesse entstehen danach; der Ereignisschreiber ruft sie
erst beim Schreiben.

**Argumente der heutigen Teile.** `DH` steht für das, was die Datenhaltung liefert: Arbeitstransaktion,
Lesestand der Rechte, Mandanten, Audit-Kette, Audit-Schreiber, Zähler, Uhr, Bereitschaft. U1 geht die
Tabelle Zeile für Zeile durch. `PolicyQuellen`, Autorisierung und Mandantenmodell baut weiter die
Zusammensetzung.

| Heutiger Teil | Argumente und ihre Herkunft |
|---|---|
| `ObjectPersistence`, `PostgresRelationStore`, `PostgresStandCauseStore`, `PostgresOutboxStore`, `PostgresPseudonymVault` | übergebene Registry oder keine; eigene Klasse `Objektspeicher`, die die Zusammensetzung nach der Datenhaltung und vor Autorisierung und Regelkatalog anlegt; Eingang des Bausteins |
| `PostgresRecalculationStore` | kommt von außen: Der Regelkatalog nutzt denselben Auftragsspeicher |
| `DefaultCommandLedger` | Uhr, `commandRetentionDays`; Ausgang für Pseudonyme und Prozesse |
| `OutboxEventWriter` | Outbox; Beitrag Prozesse: Auslöser; mit Broker keiner |
| `RuleStands`, zwei Instanzen | `workerCatalog(catalog)` und `catalog`; Deklarationen, `engineLimits`, `engineObservability`, Uhr |
| `ProcessStepEvaluation` | Regelstände der Worker, Objekte, Beziehungen, Urheberstände, Auswertungsquelle der Policy; Beiträge Pseudonyme: Regelformen, Identität: Ruhenssicht. Der Objektport nutzt ihre Validierungen, die Prozesse nehmen sie entgegen |
| `RuleActivationWork` | `DH`, Aufträge, Objekte, `activationStand` des Katalogs, `eventCausesCleanupBatchSize`, `engineObservability` |
| `RecalculationScheduler` | Regelstände, Aufträge, Beziehungen, Uhr; Mandantenmodell: Modellquelle; Beiträge Messaging: Planung durch den Broker, Provisionierung: Zielrechte |
| `RecalculationCatchup` | `DH`, Aufträge, Outbox, Objekte, Planung, Aufbewahrung der Ereignisse (Beitrag Messaging oder Vorgabe), Gruppengröße, `engineObservability`, Typ eines Objekts mit und ohne Registry |
| `ObjectMutationRights` | Regelstände der Worker, Mandantenmodell, Zielrechte; Beiträge Zugriff: Rechtevergleich, Identität: Ruhenssicht |
| `ObjectComponent` | `DH`, Autorisierung, Katalog, Kennzeichen der Typen, Korrelation, Befehlsbuch, Objekte, Beziehungen, Urheberstände, Versionsherkunft, Ereignisse, Planung, Validierungen, Tresor, wahlweise Schlüsselport; Beiträge: Teilnehmer, Wächter, Modulanlagen, Gleichheit, Formen, `ObjectMutationRights` |
| `RecalculationRunner` | `DH`, Aufträge, Objekte, Beziehungen, Regelstände, Objektkomponente, Modell- und Zielrechte, `claimSize`, `leaseDuration`, Wächter aus `ObjectMutationRights`, Auswertungsquelle, `engineObservability` |
| `DependencyAnalysis`, `AttributeSelection`, `RuleRuntime` | `DH`, Autorisierung, Regelstände der Laufzeit, Katalog, Objekte, Beziehungen, Korrelation, Auswertungsquelle; Beiträge Pseudonyme: Abfrage- und Regelformen, Identität: Ruhenssicht |
| `RecalculationWorker` | Arbeiten oben, `eventCausesCleanupInterval`, `WorkerBinding`; Beitrag Prozesse: Fortsetzung wartender Instanzen |
| `WorkerBinding` | `engineObservability`, Uhr, `endJvm`; eine Instanz je Anwendung, von außen übergeben |

**`WorkerBinding`** nennt heute die Worker aller Teile. Sie nimmt danach die Fehlerbehandlung eines
Workers und den Namen seines Loggers entgegen; für die Provisionierung bleibt er
`open-iam.provisioning`, sonst `blf.worker`. `WorkerErrorCompositionTest` hält jede Worker-Fabrik. Jeder
Baustein bindet den seinen. Sonst lädt der Ausschnitt die Teile über sie mit.

**Mandantenmodell ohne IAM.** Ist ein Modell gewünscht, bindet der Ausschnitt `TenantModelPolicy` wie
`BlfModelComposition`, ohne Identität und Rolle. Die Typen `role` in `TenantIsolationFixture` und
`ReadRightsFixture` stehen dort allein, damit die Basiskomposition das Modell bindet; sie entfallen mit
slice-860.

**Ausschnitt.** Er hält seine Teile unter ihrem Schlüssel. Der Zugang zu einem Teil ist eine Erweiterung
in der Datei dieses Teils (`app.processes` in der Datei der Prozesse). So behalten die Testfälle ihren
Wortlaut, und die Klasse `Ausschnitt` nennt keinen Typ eines Teils, den sie nicht enthält. Fehlt ein
Teil, endet der Zugriff mit dessen Namen. Der Ausschnitt ruft dieselben Bausteine wie die
Basiskomposition; eine zweite Fassung der Verdrahtung entsteht nicht. Autorisierung, Start mit Fehlerweg
und Abschaltfolge liegen einmal in einer gemeinsamen Testhilfe. Braucht ein Baustein einen eigenen
Ausschnitt, setzt er darauf auf und führt sie nicht selbst aus.

**Gemeinsamer Typ.** Die Fixtures sprechen gegen eine Schnittstelle im Testquellsatz mit den Ports, die
sie nutzen. Der Ausschnitt erfüllt sie; für die volle Anwendung führt ein Adapter dieselben Teile unter
denselben Schlüsseln. Der Adapter entfällt mit der letzten Umstellung.

**Zusammensetzung.** Die Basiskomposition ruft den Baustein an der Stelle, an der das Teil heute
entsteht. Öffentliche Mitglieder und Konstruktorparameter bleiben. Im Nachweis der Prozessübergänge
zieht jeder gehaltene Körper mit um; das Review vergleicht die Einträge vorher und nachher.

**Abweichungen vom ersten Stand dieses Abschnitts**, vor dem Code der Testseite eingetragen:

- `NeuberechnungTest` enthält einen Fall zum Beispiel `Hintergrundarbeit`. Das Beispiel nimmt die volle
  Anwendung entgegen, und der Fall prüft die Fäden der Prozesse. Er zieht wortgleich in
  `HintergrundarbeitDurchstichTest` und startet dort weiter die volle Anwendung.
- Der Zugang zu Prozessen, Pseudonymen und Messaging liegt beim Adapter der vollen Anwendung, bis der
  Slice des Teils ihn in die Datei seines Bausteins zieht.
- `RuntimeContractPostgresTest` prüft die Laufzeitbindung am Ausschnitt. Dass die volle Anwendung die übergebene
  Bindung einmal und allein zwischen Start und Ende bedient, hält ein neuer Unit-Fall in `BausteinUebergabenTest`.
- `MutationRightsFixture` überschritt mit dem Aufbau die Klassengrenze aus `SPEC-180`. Eine Abfragehilfe ohne Zustand
  der Klasse steht deshalb in der Datei. Die nächste Umstellung trifft dieselbe Grenze wieder.
- Das Mandantenmodell ohne IAM nutzt keine der zwölf Klassen. Es entsteht hier und hat eine eigene Zelle
  O7; die ersten Klassen dazu stellt slice-860 um.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `KatalogAusschnittTest` „der Ausschnitt lädt keine Klasse der übrigen Teile“ | `AusschnittTest` „der Ausschnitt lädt keine Klasse der übrigen Teile“ | Ziel hält alles |
| `KatalogAusschnittTest` „die Klassendateien beider Bausteine nennen keinen der übrigen Teile“ | `AusschnittTest` „die Klassendateien der Bausteine nennen keinen der übrigen Teile“ | Ziel hält alles |
| `KatalogAusschnittTest` „der Ausschnitt ist allein zwischen Start und Ende bereit“ | `AusschnittTest` „der Ausschnitt ist allein zwischen Start und Ende bereit“ | Ziel hält alles |
| `NeuberechnungTest` „das Beispiel zur Hintergrundarbeit rechnet einen Auftrag und beendet seine Faeden“ | `HintergrundarbeitDurchstichTest` „das Beispiel zur Hintergrundarbeit rechnet einen Auftrag und beendet seine Faeden“ | Ziel hält alles |

### Testklassen und Zellen

**Testklassen dieses Slice** mit den Teilen, die sie danach starten:

| Testklasse | Teile |
|---|---|
| `EngineLimitsDurchstichTest` | Datenhaltung, Katalog, Objekte |
| `NeuberechnungTest` | Datenhaltung, Katalog, Objekte |
| `RecalculationPriorityPostgresTest` | Datenhaltung, Katalog, Objekte |
| `RecalculationStandUpgradePostgresTest` | Datenhaltung, Katalog, Objekte |
| `ObjectDeletionCauseLockDurchstichTest` | Datenhaltung, Katalog, Objekte |
| `ObjectDeletionCleanupDurchstichTest` | Datenhaltung, Katalog, Objekte |
| `ObjectMutationLockDurchstichTest` | Datenhaltung, Katalog, Objekte |
| `ObjectVersionProvenancePostgresTest` | Datenhaltung, Katalog, Objekte |
| `RegistryObjectPortDurchstichTest` | Datenhaltung, Katalog, Objekte |
| `RuleActivationPostgresTest` | Datenhaltung, Katalog, Objekte |
| `RuleActivationProcessTest` | Datenhaltung, Katalog, Objekte |
| `RuntimeContractPostgresTest` | Datenhaltung, Katalog, Objekte |

`RuntimeContractPostgresTest` baut zusätzlich eine `BlfModelComposition` und prüft, dass deren Laufzeitport vor der
Bereitschaft abweist. Sie enthält weder IAM noch Prozesse.

Keine der zwölf Klassen trägt eine Szenariokennung. Vier nennen in ihrer Beschreibung ein Szenario, zu
dem sie einen Teil belegen. `RuleActivationPostgresTest` hat einen Fall, der die Bindung des
Aktivierungsports in beiden Kompositionen prüft. Er prüft danach den Baustein; dass die volle Anwendung
ihn bindet, hält U2. `GanzerWegTest` zeigt es nicht: Dort liegt die Aktivierung vor der Anlage.

| Zelle | Aufbau | Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|---|
| U1 Übergaben | volle Anwendung, je Eingang des Bausteins ein Wert, der von der Vorgabe abweicht | der Wert wirkt am Port | je Eingang: Vorgabe statt des übergebenen Werts | Unit; ein vorhandener Fall genügt, §7 nennt ihn je Eingang |
| U2 Aktivierungsport | volle Anwendung in `GeschuetzteBerechnungTest`: Objekt anlegen, danach Paket aktivieren, fällige Arbeit ausführen; dann beenden | das vorhandene Objekt ist neu berechnet; nach dem Ende `NOT_INITIALIZED` | Aktivierungsport nicht an den Worker binden; Bindung an die Initialisierung weglassen | Unit |
| U3 Baureihenfolge | Ausschnitt mit einem Beitrag, der die übergebenen Regelstände festhält | vor der Objektkomponente ausgewertet; dieselbe Instanz wie in Planung und Auswertung | dem Beitrag eine neue Instanz geben | Unit |
| U4 Tresor | Löschen eines Objekts mit Tresorverweis im Ausschnitt | Tresorverweis freigegeben | Tresor nicht übergeben | E2E (`ObjectDeletionCleanupDurchstichTest`) |
| O1 Ohne Beiträge | Anlage, Änderung, Löschung, Neuberechnung im Ausschnitt ohne weiteren Teil | alle gelingen; kein Ereignis eines anderen Teils | einen fehlenden Beitrag als Fehler behandeln | Unit |
| O2 Mit Beiträgen | volle Anwendung, je Beitrag ein beobachteter Aufruf | jeder Beitrag in der bisherigen Reihenfolge gerufen | Reihenfolge der Teilnehmer vertauschen; je Beitrag einmal weglassen | Unit |
| O3 Fehlender Teil | Zugriff auf einen Teil, der nicht gewählt ist | Abbruch mit dem Namen des Teils | stillschweigend die volle Anwendung bauen | Unit |
| O4 Nichts Weiteres geladen | Klassenlader weist `Basiskomposition`, `blf.process`, `blf.archive`, `iam.identity`, `iam.access`, `iam.provisioning` ab | kein abgewiesener Name | Ruhenssicht der Identität fest binden | Unit |
| O5 Vorhandene Fälle | alle Fälle der zwölf Klassen | unverändert grün | je Fixture und je eigenem Aufbau eine: Neuberechnung nicht planen; Zeilensperre vor Befehlssperre nehmen | E2E |
| O6 Lesestand | gebaute Klassen; `ReadStandPostgresTest` in der vollen Anwendung | ein Lesestand je lesendem Aufruf | Laufzeit liest mit der Arbeitstransaktion | `make process-proof-check`, E2E |
| O7 Mandantenmodell ohne `role` | Ausschnitt mit Mandantenmodell, ein Modell mit einer Erlaubnis | Anlage mit der genannten Berechtigung gelingt, sonst `ACCESS_DENIED` | Grants statt des Modells binden | Unit |
| M1 Geladene Hauptklassen | jede umgestellte Klasse, vor und nach der Umstellung | Zahl sinkt; keine Klasse eines Teils, den sie nicht startet | Klasse baut wieder die `Basiskomposition` | Messung wie in slice-848 §3 |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD A; `SPEC-428` Nr. 3 und Nr. 7 | O2, dazu S1 bis S4 aus slice-848 |
| Übergaben an den Baustein; Ausschnitt ohne weitere Teile | U1, U3, U4, O4 |
| Bindung des Aktivierungsports in der vollen Anwendung | U2 |
| `SPEC-382` Nr. 10 | O6 |
| `SPEC-386` Nr. 6 | O5 |
| DoD B | O1, O3, O4 |
| DoD C | O5, M1 |
| Fitness Function der [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) und [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) | unverändert: eine Wurzel, kein Fall wechselt ungenannt die Stufe |
| Fitness Function der [ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) | `make process-proof-check` mit vollständiger Sollform |

## 4. Trigger

**Freigabe:** Der Nutzer hat die Unterteilung der Basiskomposition und ihren Bau am 2027-01-01 angeordnet.

**Start** (`next` → `in-progress`):

- [slice-848](../done/slice-848-datenhaltung-und-regelkatalog-der-basiskomposition-herausloesen.md)
  liegt in `done/` (erfüllt).
- Das [Planreview](../../../reviews/2027-01-01-slice-849-862-plan-review.md) ist ohne offenen
  blockierenden Befund.

**Nebeneinander.** Er läuft neben [slice-849](../open/slice-849-test-am-ganzen-als-regel-halten.md) und
[slice-861](../in-progress/slice-861-weg-des-tests-am-ganzen-vervollstaendigen.md) und wartet weder auf sie noch auf
ADR 0253: Keine seiner zwölf Klassen trägt eine Szenariokennung. `slice-661` ändert den Bau von
`resources` und die Artefakte; der spätere der beiden Zweige führt zusammen.

Ausnahmen, Matrix, Stempel und `soll.tsv` sind allen Slices der Welle gemeinsam. Der spätere Zweig
erzeugt Matrix, Stempel und `soll.tsv` aus dem zusammengeführten Stand neu.

**Rückführungen:**

- `in-progress` → `next`: C geht in einen eigenen Slice, wenn A und B zusammen für ein Review zu groß
  werden.
- `in-progress` → `open`: Eine Zelle lässt sich nur mit geändertem Verhalten der vollen Anwendung
  erfüllen.

## 5. Closure-Trigger

Alle Zellen aus §3 sind belegt, jedes E2E-Target ist auf dem Stand für `main` grün, Review und Verifikation liegen vor,
und §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Die Objektkomponente nimmt viele Angaben entgegen. Eine vergessene Angabe fällt auf eine Vorgabe
  zurück, ohne Fehler. O2 und die Übergabezelle halten sie einzeln. **Ausgang:** offen bis zur Closure.
- Eine Klasse zeigt ohne Identität ein anderes Verhalten, weil ihre Aussage doch davon abhängt. Dann
  bekommt sie diesen Teil und wechselt in den Slice, der ihn liefert; die Zuordnung wird vorher
  geändert. **Ausgang:** offen bis zur Closure.

- Aus slice-848: Die Messung M1 zählt geladene Klassen. Eine Klasse, die eine ausgeführte Methode nur
  nennt, lädt die JVM nicht immer; nach der Regel der Stempel je Testklasse zählt sie zum Eingang. Den
  Eingang der drei Klassen dort zeigt erst die Aufzeichnung aus `slice-845` (§2). **Ausgang:** offen bis
  zur Closure.

## 7. Closure-Notiz

**Mutationen der Unit-Zellen.** Jede lief für sich in einer Wegwerfkopie gegen alle Fälle von `:referenzanwendung:test`
und wurde rot.

| Zelle | Mutation | Roter Fall | Meldung |
|---|---|---|---|
| U2 | Aktivierungsport nicht an den Worker gebunden | `GeschuetzteBerechnungTest`, Objekt vor der Aktivierung | `Nicht neu berechnet` |
| U2 | Aktivierungsport nicht an die Initialisierung gebunden | derselbe Fall | `PERSISTENCE_UNAVAILABLE` statt `NOT_INITIALIZED` |
| U3 | Beitrag erhält eine neue Instanz der Regelstände | `AusschnittTest`, Regelstände | andere Instanz in `ProcessStepEvaluation` |
| O1 | fehlende Formen als Fehler | `AusschnittTest`, ohne weitere Teile | `Required value was null.` |
| O1 | fehlender Rechtevergleich als Fehler | derselbe Fall | `Required value was null.` |
| O3 | volle Anwendung statt des Abbruchs | `AusschnittTest`, nicht gewählter Teil | keine Ausnahme |
| O4 | `RecordDormancy` fest gebunden | `AusschnittTest`, geladene Klassen und Klassendateien | `RecordDormancy` und `iam/identity` statt `[]` |
| O7 | Grants statt des Modells | `AusschnittTest`, Mandantenmodell | keine Ausnahme statt `ACCESS_DENIED` |

**Fall je Eingang zu U1.** Die Mutation setzt die Vorgabe statt des übergebenen Werts ein.

| Eingang | Roter Fall in der vollen Anwendung |
|---|---|
| Uhr, `commandRetentionDays` | `ObjektbeitraegeTest`, Befehlskennung |
| `engineLimits`, `engineObservability` | `ObjektbeitraegeTest`, Grenzen |
| `claimSize`, `leaseDuration`, Gruppengröße | `ObjektbeitraegeTest`, Gruppe und Lease |
| Abstand des Nachholens | `ObjektbeitraegeTest`, Worker |
| Aufbewahrung der Ereignisse | `ObjektbeitraegeTest`, Messaging |
| Schlüsselport | `ObjektbeitraegeTest`, Pseudonymisierung |
| Deklarationen, Quelle der Auswertung | `GeschuetzteBerechnungTest` |
| Form der Korrelation | `BeispieleTest`, Korrelationskennung |
| Katalog der Worker | `KompositionsStartTest`, lokale Basiskomposition |
| `Objektspeicher` ohne Registry, Modellquelle | `BasiskompositionTest` |
| Autorisierung mit Grants statt der übergebenen | `ObjektbeitraegeTest`, `BeispieleTest` |
| Kennzeichen der Typen | `ObjektbeitraegeTest`, Wurzel und Person; Mutation im Baustein |
| `WorkerBinding` | `WorkerErrorCompositionTest` |
| Auftragsspeicher | kein Fall: Er trägt keinen Zustand und keine Angabe; `make process-proof-check` hält ihn |

**Fall je Beitrag zu O2.** Die Mutation lässt den Beitrag weg oder vertauscht die Reihenfolge.

| Beitrag | Roter Fall in der vollen Anwendung |
|---|---|
| Teilnehmer der Module; ihre Reihenfolge | `BasiskompositionTest`; `Identität … ohne Lebenszyklus` |
| weitere Teilnehmer | `ArchivbetriebTest`, `BasiskompositionTest`; ihre Reihenfolge `ObjektbeitraegeTest` |
| Rechtevergleich | `GeschuetzteBerechnungTest` |
| Wächter der Identität | `ObjektbeitraegeTest`, Attribut der Quelle |
| Modulanlagen für Wurzel und Person | `ObjektbeitraegeTest`, Wurzel und Person |
| Formen pseudonymisierter Werte | `ObjektbeitraegeTest`, Pseudonymisierung |
| Ruhenssicht | `ObjektbeitraegeTest`, ruhende Beziehung |
| Auslöser der Prozesse | `ObjektbeitraegeTest`, Anlage startet den Prozess |
| Fortsetzung wartender Instanzen | `ObjektbeitraegeTest`, Worker |
| Planung durch den Broker | `ObjektbeitraegeTest`, Messaging |
| Zielrechte | kein Fall: Die Quelle der Referenzanwendung nennt keine Attribute; `make process-proof-check` hält sie |

Offen bis zur Closure: je umgestellter Klasse die Zahl der Fälle vorher und nachher, beide Zahlen zu M1 und die
Mutationen der E2E-Zellen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Am 2027-01-01 im [Register](../observations/README.md) gesichtet, beim
Start zu wiederholen:

- [test-belegt-nicht-was-sein-name-sagt](../observations/BEO-ALL/test-belegt-nicht-was-sein-name-sagt/observation.md),
  verkörpert: Name und Beschreibung eines geänderten Falls nennen, was er danach belegt.

**Modus-Begründungsblock:** Alle berührten Sub-Areas GF.

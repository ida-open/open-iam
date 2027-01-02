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

- [x] **A. Baustein Objekte.** Objektkomponente, Regelstände, Neuberechnung, Nachholen, Abhängigkeiten,
      Auswahl und Laufzeit liegen in einer eigenen Klasse. Andere Teile schließen sich über benannte
      Beiträge an. Die Basiskomposition verhält sich wie vorher.
- [x] **B. Ausschnitt.** Ein schmaler Start nimmt die Liste seiner Teile entgegen und ersetzt
      `KatalogAusschnitt` aus slice-848. Jede gemeinsame Fixture nimmt einen solchen Aufbau als
      Parameter; ohne Angabe baut sie bis zu ihrer Umstellung die volle Anwendung.
- [ ] **C. Umstellung.** Die zwölf Klassen der Tabelle starten schmal; kein Fall und keine Prüfung
      entfällt.

### Pflichtläufe und Abschluss

- [x] `make gates` grün. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre Meldung.
- [ ] Der Slice ändert die Verdrahtung: Je ein zusätzlicher Lauf von `make e2e-embedded` über den Runner
      und von `make keycloak-e2e-embedded` ist vor dem Review grün. **Nicht erfüllt:** Review und E2E liefen
      auf Anordnung parallel. Beide Targets sind nach dem Review auf `395201f30` grün; Hauptquellen, Fixtures
      und E2E-Klassen sind seit dem reviewten Stand unverändert (§7).
- [x] Der Diff ändert keinen Eingang der Freigabe für zwei Gruppen (`BOUND`, `MARKS` im
      [Runner](../../adr/belege/0241/embedded.py)).
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt
      es eine, läuft `make integration-test`, und die Stempel sind committet (`SPEC-542` Anm. 10 Nr. 6
      a)).
- [x] Jedes bestehende E2E-Target läuft an der Closure einmal nacheinander mit Exit 0 (`SPEC-542` Anm.
      10 Nr. 6 b) und Nr. 7), nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach
      `main`. `make e2e-embedded` startet über den Runner im Modus `auto` mit `--closure`. §7 nennt
      Exit, Commit, Rechnerprofil, Limits, zeitgleiche Targets, Wartezeit, Laufzeit, Betriebsart und
      deren Grund.
- [ ] §7 nennt für `TenantAllowlistPostgresTest`, `TenantAllowlistInstallationPostgresTest` und
      `SchemaRestartDurchstichTest` den Eingang aus der Aufzeichnung von
      [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md) und ob er eine Klasse
      der Teile enthält, die sie nicht starten. Liegt die Aufzeichnung bei der Closure noch nicht auf
      `main`, geht die Aufgabe an den nächsten Slice der Welle; sein Plan nimmt sie im selben Zug auf.
      **Nicht erfüllt, weitergegeben an**
      [slice-851](../open/slice-851-pseudonyme-der-basiskomposition-herausloesen.md): Die Aufzeichnung liegt noch
      nicht auf `main`.
- [x] Die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] Unabhängiges [Review](../../../reviews/2027-01-02-slice-850-review.md) und
      [Verifikation](../../../reviews/2027-01-02-slice-850-verifikation.md) der DoD liegen vor.
- [x] §7 mit Lerneintrag, Beobachtungs-Register und einem Ausgang je Risiko aus §6.
- [ ] Die nächste Welle-Closure prüft die drei Paarungen. **Offen** bis dahin.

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
[ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md): Keine seiner zwölf Klassen trägt eine
Szenariokennung. `slice-661` ändert den Bau von `resources` und die Artefakte; der spätere der beiden Zweige führt
zusammen.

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
  zurück, ohne Fehler. O2 und die Übergabezelle halten sie einzeln. **Ausgang:** entfallen; §7 nennt je Angabe und
  Beitrag den Fall, der rot wird, oder die Prüfung, die sie ohne Fall hält.
- Eine Klasse zeigt ohne Identität ein anderes Verhalten, weil ihre Aussage doch davon abhängt. Dann
  bekommt sie diesen Teil und wechselt in den Slice, der ihn liefert; die Zuordnung wird vorher
  geändert. **Ausgang:** eingetreten an einem Fall: Das Beispiel zur Hintergrundarbeit braucht die volle Anwendung. Er
  steht jetzt in einer eigenen Klasse (§3 „Fall → Ziel“); die zwölf Klassen starten schmal.
- Aus slice-848: Die Messung M1 zählt geladene Klassen. Eine Klasse, die eine ausgeführte Methode nur
  nennt, lädt die JVM nicht immer; nach der Regel der Stempel je Testklasse zählt sie zum Eingang. Den
  Eingang der drei Klassen dort zeigt erst die Aufzeichnung aus `slice-845` (§2). **Ausgang:** weiter offen; die
  Aufzeichnung liegt noch nicht auf `main`.
  [slice-851](../open/slice-851-pseudonyme-der-basiskomposition-herausloesen.md) nimmt die Aufgabe in §2 auf.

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

**Mutationen der E2E-Zellen.** Sie liefen in Wegwerfkopien auf PostgreSQL. Ohne Mutation waren alle zwölf Klassen dort
grün.

| Testklasse | Zelle | Mutation | Roter Fall | Meldung |
|---|---|---|---|---|
| `NeuberechnungTest` | O5 | Neuberechnung nicht geplant | 10 von 13, darunter der Monatstag | `expected: <1> but was: <0>`, leere Liste der Aufträge |
| `EngineLimitsDurchstichTest` | O5 | Vorgabe statt der übergebenen Grenzen | Selbstbezüge; zehn Verdopplungen; Validierungsabbruch | `COMPLETED` statt `RETRY`; keine Ausnahme |
| `RecalculationPriorityPostgresTest` | O5 | abgeschlossener Stand nicht vermerkt | beide | `{}` statt `{preferred=2}` und `{preferred=1}` |
| `RecalculationStandUpgradePostgresTest` | O5 | dieselbe | Aufträge mit und ohne Paketquittung | `{}` statt `{preferred=1}` |
| `ObjectDeletionCauseLockDurchstichTest` | O5 | Urheber in umgekehrter Reihenfolge gesperrt | Löschen und Auftragsabschluss | `Die Löschung hält den früheren Urheber`, keine Ausnahme |
| `ObjectMutationLockDurchstichTest` | O5 | Objektzeile vor der Befehlssperre | wartender Wertbefehl; Digestentzug | `PostgreSQL meldet update nicht wartend auf delete` |
| `ObjectDeletionCleanupDurchstichTest` | U4 | Tresor nicht übergeben | historische Referenzen und wartende Werte | `PSEUDONYMIZATION_UNAVAILABLE` statt `PERSISTENCE_UNAVAILABLE` an `release_ref` |
| `ObjectVersionProvenancePostgresTest` | O5 | falsche Ereigniskennung in der Versionsherkunft | Ereignisherkunft; Registry-Upgrade | andere `eventId` in `ObjectVersionEvent` |
| `RegistryObjectPortDurchstichTest` | O5 | Vorabprüfung der Eindeutigkeit ohne Attributpfad | Spalteneindeutigkeit | `UNIQUENESS_VIOLATED` statt `properties.code` |
| `RuleActivationPostgresTest` | O5 | Aktivierungsarbeit nicht an die Initialisierung gebunden | Initialisierung der Aktivierungsarbeit | `SCHEMA_VALIDATION_FAILED` statt `NOT_INITIALIZED` |
| `RuleActivationProcessTest` | O5 | Vorgabe statt der übergebenen Gruppengröße | Prozessabbruch | dritte statt zweite Gruppe |
| `RuntimeContractPostgresTest` | O5 | Laufzeitport nicht an die Initialisierung gebunden | Laufzeitvertrag, `BLR-SC-02` und `BLR-SC-03` | `TENANT_CONTEXT_MISSING` statt `NOT_INITIALIZED` |
| `ReadStandPostgresTest` | O6 | Laufzeit liest mit der Arbeitstransaktion | `evaluate` und `validate` | `[direkt]` statt `ACCESS_DENIED` |

Der erste Durchgang belegte noch nicht jede Klasse. Ohne Versionsherkunft scheiterten Fälle von vier Klassen schon am
Aufbau (`PORT_NOT_CONFIGURED`). Vier Klassen blieben unter einer gemeinsamen Mutation grün:
`RecalculationPriorityPostgresTest`, `RecalculationStandUpgradePostgresTest`, `ObjectMutationLockDurchstichTest` und
`RuleActivationPostgresTest`. Jede bekam eine eigene Mutation. Für `RegistryObjectPortDurchstichTest`
waren drei weitere Anläufe nötig. Geänderte Zweige des Speichers für `23505` und `23P01` blieben ohne Wirkung: Der
Objektport prüft die Eindeutigkeit vor dem Schreiben selbst (`requireUnique`) und weist mit derselben Meldung ab.

**Fälle je umgestellter Klasse.** Vorher und nachher gleich: `EngineLimitsDurchstichTest` 4,
`RecalculationPriorityPostgresTest` 2, `RecalculationStandUpgradePostgresTest` 1,
`ObjectDeletionCauseLockDurchstichTest` 1, `ObjectDeletionCleanupDurchstichTest` 1, `ObjectMutationLockDurchstichTest`
3, `ObjectVersionProvenancePostgresTest` 4, `RegistryObjectPortDurchstichTest` 2, `RuleActivationPostgresTest` 7,
`RuleActivationProcessTest` 1 und `RuntimeContractPostgresTest` 1. `NeuberechnungTest` geht von 14 auf 13; der Fall zum
Beispiel `Hintergrundarbeit` steht mit seinen sieben Prüfungen in `HintergrundarbeitDurchstichTest`. Keine Klasse
verliert eine Prüfung; `RuntimeContractPostgresTest` hat eine mehr.

**Geladene Hauptklassen (M1).** Je Testklasse und Stand eine eigene Test-JVM, vorher auf `971c27a15`, nachher auf
`6df9d3065`. Seither ändern sich an Hauptquellen, Fixtures und E2E-Klassen dieses Slice keine Programmzeilen.

| Testklasse | gesamt vorher | nachher | beim Ausführen vorher | nachher | davon fremde Teile vorher | nachher |
|---|---|---|---|---|---|---|
| `EngineLimitsDurchstichTest` | 1308 | 989 | 1003 | 684 | 189 | 3 |
| `NeuberechnungTest` | 1414 | 1024 | 1109 | 719 | 228 | 3 |
| `RecalculationPriorityPostgresTest` | 1243 | 921 | 938 | 616 | 189 | 3 |
| `RecalculationStandUpgradePostgresTest` | 1223 | 917 | 918 | 612 | 181 | 3 |
| `ObjectDeletionCauseLockDurchstichTest` | 1317 | 977 | 1012 | 672 | 191 | 3 |
| `ObjectDeletionCleanupDurchstichTest` | 1326 | 994 | 1021 | 689 | 183 | 3 |
| `ObjectMutationLockDurchstichTest` | 1198 | nicht gemessen | 893 | nicht gemessen | 189 | nicht gemessen |
| `ObjectVersionProvenancePostgresTest` | 1237 | nicht gemessen | 932 | nicht gemessen | 181 | nicht gemessen |
| `RegistryObjectPortDurchstichTest` | 1164 | nicht gemessen | 859 | nicht gemessen | 179 | nicht gemessen |
| `RuleActivationPostgresTest` | 1223 | nicht gemessen | 918 | nicht gemessen | 173 | nicht gemessen |
| `RuleActivationProcessTest` | 1142 | nicht gemessen | 837 | nicht gemessen | 173 | nicht gemessen |
| `RuntimeContractPostgresTest` | 1326 | nicht gemessen | 1021 | nicht gemessen | 181 | nicht gemessen |

Für sechs Klassen fehlt die Messung nachher; der Lauf wurde unterbrochen. Am Quelltext geprüft: Alle sechs starten über
`objektausschnitt`, denselben Aufbau wie die gemessenen, und keine ruft die volle Anwendung.
`RuleActivationPostgresTest` und `RuntimeContractPostgresTest` bauen dazu eine `BlfModelComposition`. Dass der
Ausschnitt keinen fremden Teil lädt, hält O4 in `make test`. Das ersetzt die Zahl je Klasse nicht.

Die Erkennung ist der Teil, den JUnit vor dem ersten Fall lädt: alle Testklassen des Quellsatzes mit den Typen ihrer
Signaturen. Sie ist bei jeder gemessenen Testklasse auf beiden Ständen gleich: 305 Hauptklassen, darunter 27 fremder
Teile. Das Jar der Testhilfen `blf-testing-test-fixtures` zählt nicht mit. Die Ausführung beginnt im Protokoll mit
`JupiterEngineExecutionContext`; ihre Spalten zählen allein Klassen, die bis dahin nicht geladen waren. Fremde Teile
sind `Basiskomposition` mit ihren inneren Klassen und die Pakete `blf.process`, `blf.archive`, `blf.messaging` und
`iam`. Nachher bleiben davon `Identity`, `OrgUnit` und `IdentityTypeModule` aus dem
Artefakt der Typen; das ist kein Teil der Anwendung.

**Exit 1 der Einzelläufe.** Jeder Einzellauf zu Mutationen und M1 endet mit Exit 1, auch ohne roten Fall;
maßgeblich ist der JUnit-Bericht. Im Klon ist die Prüfung des
Fallbestands abgeschaltet, weil sie jede Auswahl einzelner Klassen abweist. Deshalb fehlt ihre Quittung `verified`;
`tools/repo/durchstich.sh` meldet „Prüfung des Fallbestands fehlt“, setzt den Exit auf 2, und der Runner meldet
„Embedded-Lauf fehlgeschlagen“. Die Messung berührt das nicht: Gradle und damit die Test-JVM sind vorher mit
`BUILD SUCCESSFUL` beendet, das Protokoll der geladenen Klassen ist dann geschlossen. Der JUnit-Bericht jeder gezählten
Messung nennt alle Fälle der Klasse ohne Fehler.

**Ein roter Lauf auf dem alten Stand.** `ObjectDeletionCleanupDurchstichTest` scheiterte beim ersten Messlauf auf
`971c27a15` in Zeile 198, `assertEquals(beforeWork - JOBS, snapshot(url) - JOBS)`. Diese Messung zählt nicht, sie wurde
wiederholt. Die Meldung ist nur mit ihren ersten 240 Zeichen erhalten und nennt die abweichende Zeile nicht. Das
Klassenladeprotokoll zeigt den Unterschied zu den grünen Läufen: Allein im roten lieferte der Faden `archive-delivery`
der vollen Anwendung zwischen den beiden Abbildern eine Löschung an das Archiv. Er bestätigt sie danach in
`blf_deletion_log`, und diese Tabelle steht im Abbild. Der Fall verlangte also Ruhe, während die Anwendung wie
vorgesehen im Hintergrund arbeitete; das ist ein Fehler des Tests, keiner des Produktcodes. Der Schluss stützt sich auf
das Protokoll, nicht auf die Zeile selbst. Der schmale Start lädt `ArchiveTransport` nicht, damit entfällt diese
Ursache. Wiederholt lief der Fall fünfmal je Stand grün.

### Läufe an der Closure

`make gates`: Exit 0 auf `c6b554ddc`, mit `main` bis `8c601e881`. Danach änderte der Zweig allein Markdown-Dateien.

**E2E.** Ausgelöst durch die geänderte Verdrahtung (§2). Beide Targets liefen nacheinander auf `395201f30`; der Stand
enthält `main` bis `971c27a15` und den Code von slice-842. Danach änderte der Zweig allein Markdown-Dateien, auch mit
dem letzten Merge von `main`.

| Target | Commit | Zeit am 2027-01-02 | Exit | Fälle | Wartezeit | Laufzeit |
|---|---|---|---|---|---|---|
| `make e2e-embedded` | `395201f30` | 03:05 bis 03:51 | 0 | 518 in 100 Klassen | 0,001 s | 2754 s |
| `make keycloak-e2e-embedded` | `395201f30` | 03:51 bis 03:55 | 0 | 16 | nicht erfasst | 241 s |

- **Fallzahl:** wie bei slice-848 mit 518 Fällen; die zusätzliche Klasse ist `HintergrundarbeitDurchstichTest`.
- **Betriebsart:** `make e2e-embedded` lief über den Runner (`auto --closure`) in einer Gruppe. Grund nach seiner
  Ausgabe: „keine Freigabe: kein Freigabelauf“.
- **Limits:** Build höchstens 300 % CPU und 3 GiB, PostgreSQL 200 % und 1 GiB, sechs weitere Grenzen mit je 100 % und
  256 oder 384 MiB. `make keycloak-e2e-embedded` lief mit höchstens 300 % CPU und 6 GiB für den aufrufenden Prozess
  und seine Kinder; die Container fallen nicht darunter.
- **Rechner:** 20 CPU-Kerne, 31 GiB RAM, davon beim Start 21 GiB verfügbar.
- **Zeitgleich beim Start:** `make gates` zu slice-843 und slice-845.

### Verlauf und Lerneintrag

- **Was hat funktioniert:** Der Baustein löste sich ohne Änderung am Kern. Alle zwölf Klassen starten ohne Identität,
  Zugriff und Prozesse.
- **Was ging anders als geplant:**
  - Das Beispiel zur Hintergrundarbeit in `NeuberechnungTest` braucht die volle Anwendung und steht jetzt in einer
    eigenen Klasse.
  - Drei Angaben hält an der Unit-Stufe kein Fall, sondern allein `make process-proof-check`: Auftragsspeicher,
    Zielrechte und die Abfrageformen der Auswahl. Ohne diese Formen meldet er einen Befund am Konstruktor von `Objekte`.
  - Der in §2 verlangte zusätzliche Lauf je Target fand nicht vor dem Review statt; Review und E2E liefen parallel.
    Seit dem reviewten Stand (`994fd5be0`) sind Hauptquellen, Fixtures und E2E-Klassen unverändert. Geändert sind dort
    allein Beschreibungen und ein Fallname in `ObjektbeitraegeTest`. Der volle Lauf steht auf dem Stand danach.
  - Der Runner setzt die Anrechnung eines Vorablaufs nach
    [ADR-0242](../../adr/0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md) nicht um.
- **Lerneintrag, geschärfte Regeln:**
  - Eine Mutation, die einen Port weglässt, bricht oft schon den Aufbau. Ein falscher Wert an derselben Stelle trifft
    die Prüfung.
    liegt in: `.claude/commands/implement-slice.md` `§Schritt 19` · seit slice-850
  - Ändert ein Slice Start oder Verdrahtung, beginnt das Review erst nach dem grünen Zusatzlauf. Ab
    `slice-851` gilt das für jeden Slice der Welle.
    liegt in: `.claude/commands/implement-slice.md` `§Schritt 18` · seit slice-850
  - Zählt ein Fall oder vergleicht er zwei Abbilder der Datenbank, nennt sein KDoc die Hintergrundfäden seines
    Aufbaus und wie er sie ausschließt. Die Meldung des Vergleichs nennt die abweichende Zeile.
    liegt in: `.claude/commands/implement-slice.md` `§Schritt 18` · seit slice-850
- **Finding-Klassen des Code-Reviews:** Beschreibung eines Falls geht über seinen Beleg hinaus (behoben) · Kommentar
  beschreibt die verworfene Alternative (behoben) · weiterer Start ohne genannten Grund (Grund in §3) · Klasse an der
  Größenschwelle (Hinweis in `slice-857`).
- **Beobachtungs-Register:** `evidence/slice-850.md` ergänzt in
  [fall-rot-an-anderer-stelle](../observations/BEO-ALL/fall-rot-an-anderer-stelle/observation.md) (Zähler 9, jetzt
  verkörpert),
  [mutationslauf-ohne-treffer-zaehlt-nicht-als-beleg](../observations/BEO-ALL/mutationslauf-ohne-treffer-zaehlt-nicht-als-beleg/observation.md)
  (Zähler 2),
  [Zusatzlauf nach dem Review](../observations/BEO-ALL/zusaetzlicher-e2e-lauf-nach-dem-review/observation.md)
  (mit `slice-848` Zähler 3, jetzt verkörpert),
  [Hintergrundlauf im Testaufbau](../observations/BEO-ALL/hintergrundlauf-aendert-den-testaufbau/observation.md)
  (Zähler 4, jetzt verkörpert) und
  [kommentar-beschreibt-nicht-den-code](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/observation.md).
- **Eingang der drei Klassen aus slice-848:** Die Aufzeichnung liegt noch nicht auf `main`.
  [slice-851](../open/slice-851-pseudonyme-der-basiskomposition-herausloesen.md) nimmt die Aufgabe auf.
- **Folge-Slices:**
  - [slice-859](../open/slice-859-test-am-ganzen-abschliessen.md): `HintergrundarbeitDurchstichTest` geht in
    `GanzerWegTest` auf.
  - [slice-851](../open/slice-851-pseudonyme-der-basiskomposition-herausloesen.md): Eingang der drei Klassen aus
    slice-848.
  - [slice-857](../open/slice-857-prozess-und-zugriffsklassen-schmal-starten.md): Klasse an der Größengrenze.
- **Risiken aus §6:** jedes mit Ausgang in §6. Die drei Paarungen prüft die nächste Welle-Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Am 2027-01-01 im [Register](../observations/README.md) gesichtet, beim
Start zu wiederholen:

- [test-belegt-nicht-was-sein-name-sagt](../observations/BEO-ALL/test-belegt-nicht-was-sein-name-sagt/observation.md),
  verkörpert: Name und Beschreibung eines geänderten Falls nennen, was er danach belegt.

**Modus-Begründungsblock:** Alle berührten Sub-Areas GF.

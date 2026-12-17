# Slice slice-336: Nachrichteneingang der Engine belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ·
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 2 b).

**Berührte Spec-Stellen:** [Neuberechnung Nr. 1 bis 3](../../../../spec/specification.md#lh-fa-03a--recalculation) ·
`SPEC-026` · `SPEC-094` · `SPEC-300` Nr. 4 und 8 · `SPEC-301` Nr. 6 a) · `SPEC-354` · `SPEC-402` Nr. 3 ·
`SPEC-418` · `SPEC-421` · `SPEC-428` Nr. 1, 3 und 7 ·
`SPEC-429` Nr. 1, 3 bis 7, 9 c) bis e) und 11 f), i), j) · `SPEC-465` Nr. 1 und 4 ·
`SPEC-492` Nr. 1, 2 und 8 · `SPEC-493` · `SPEC-539` (Untergrenzen) · `SPEC-542` Anm. 10 Nr. 7 (Auslöser für E2E).

**Verantwortlich:** Codex (Implementer, Zweig `slice-336`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Unit-Tests belegen am Broker-Eingang von `blf-engine` die Rollenbindung und Aufnahme, die Prüfung der
Nachricht und ihre Signale sowie Quittung, Wiederholung und deduplizierte Auftragsanlage der Neuberechnung.

**Ist und Ziel:** Am Startstand `dc37976f9` belegt `make coverage-check` 2.961 von 3.201 Zeilen (92,5 %) für
`blf-engine` bei 90 % Untergrenze nach `SPEC-539`. §3 verankert den Lauf. Die Messgröße stammt aus `make test`
([ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Fälle prüfen `blf-engine` im Quellsatz `test` von `blf-testing` gegen die dort gebundenen Doubles
  nach Nr. 2 b) von
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md).
  Brokerbetrieb, reale Adapter, Prozesslogik und Provisionierung haben eigene Vertrags- und Durchstichbelege. Der
  Zustellnachweis aus `SPEC-094` betrifft hier Wiederholung und fachliche Idempotenz bei der Auftragsanlage.
- Eine Testnaht im Hauptcode braucht vor dem Code eine begründete Zeile in §3. Eine Naht über Sichtbarkeit oder
  Konstruktor hinaus führt zurück zur Zerlegung.
- Kein Fall allein für die Prozentzahl — jeder Fall prüft eine Zusage aus den Kriterien der Anforderungen im Bezug oder
  der Spezifikationsstelle, die sie verfeinert; eine ausgeführte Zeile ohne Zusicherung zählt im Gate, belegt aber
  nichts ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), Konsequenz
  „Zeilenabdeckung misst Ausführung“).
- Kein Fall, der ein Verhalten gegen die Spezifikation festschreibt — zeigt ein Fall eine Abweichung, bekommt sie einen
  Träger mit Kennung (Folge-Slice in `open/`), und der Fall prüft die Zusage, nicht das Ist.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Bindung und Aufnahme: Fälle belegen die gebundenen Rollen und Typen samt Fehlern der Konfiguration, die
      Freigabe durch Broker-Prüfung und Lifecycle sowie das Verhalten aufgenommener Arbeit beim Abschalten
      (`SPEC-354`, `SPEC-418`, `SPEC-429` Nr. 5, 6 und 9 c) bis e), `SPEC-428` Nr. 1, 3 und 7,
      `SPEC-492` Nr. 1 und 8 a)).
- [x] Nachrichten und Signale: Fälle belegen verarbeitbare, fremde und unlesbare Nachrichten, Frist, Spur und
      Prüfwert einschließlich der Abweisungsreihenfolge sowie die Quittung und Fehler der erklärten Verbraucher
      mit den zugesagten Signalen (`SPEC-429` Nr. 3, 4 und 6, `SPEC-402` Nr. 3, `SPEC-300` Nr. 8, `SPEC-421`,
      `SPEC-492` Nr. 8 c) bis g), `SPEC-493`).
- [x] Neuberechnung: Fälle belegen das verifizierte Objekt- und Relationsereignis, Wiederholung ohne doppelte
      Auftragsanlage und Quittung nach dem Commit. Bei gescheiterter Transaktion bleibt die Zustellung offen, bei einem
      gesperrten Mandanten ruht die Neuberechnung (`SPEC-026`, `SPEC-094`, `SPEC-301` Nr. 6 a),
      [Neuberechnung Nr. 1 bis 3](../../../../spec/specification.md#lh-fa-03a--recalculation)
      und [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf)).
- [x] Vor neuen Fällen liegen in §3 Zustandsmatrix und Satztabelle vor. Die Matrix nennt die zulässigen und
      unzulässigen Stände je Eingang und die Paare an jeder festgelegten Rangfolge. Die Satztabelle ordnet jedem
      Satz der zitierten Spec-Stellen einen Fall, eine Probe mit Träger oder eine begründete Ausnahme zu. Der
      Sollausgang folgt aus Spezifikation und Lastenheft.
- [x] Der Closure-Lauf von `make coverage-check` hält mindestens die geltende Untergrenze 90. Schlägt das Gate
      eine höhere Untergrenze nach der Sperrklinke vor
      ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7), steigen
      `SPEC-539` und `tools/repo/coverage/untergrenzen.txt` gemeinsam mit Zeile in der Spec-Historie. Der letzte
      Lauf meldet für `blf-engine` keinen Hinweis auf eine höhere Untergrenze.
- [x] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins — und mit einem roten Fall beobachtet, in einem
      eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht
      in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder ist in §7 als Spec-Lücke benannt (Lehre aus
      slice-300).
- [x] Der Schnittbeleg in §7 (`git diff --stat` vom Start- bis zum Closure-Commit) hält Änderungen an den
      Testpfaden, der Testbindung, Matrix, Untergrenze und den Laufbelegen aus §3 sowie den Plan- und
      Review-Dokumenten fest. Der Diff der Hauptquellen ist auf begründete Testnähte aus §3 beschränkt.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` grün. Nennt `make stempel-check` eine Integrations- oder Generator-Einheit ohne gültigen
      Stempel, fährt die Closure `make integration-test` und committet die entstandenen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Die Closure hält in §7 fest, ob der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 berührt. Trifft
      das zu, fährt sie nach dem letzten Merge von `main` in den Zweig die bestehenden E2E-Targets nacheinander
      und hält je Target Exit und Commit fest
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags entfällt (interne Unit-Nachweise).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

**Startstand:** `dc37976f9`, `make coverage-check` mit Exit 0. `blf-engine` belegt 2.961 von 3.201 Zeilen (92,5 %)
und 2.039 von 2.584 Zweigen (78,9 %), Untergrenze 90 %. Das Target prüfte 22 Module. Der Lauf liegt unter
`.harness/state/runs/slice-336/start-coverage.log` <!-- d-check:ignore (Laufbeleg im Arbeitsbaum) -->. Das Ergebnis
entspricht dem kombinierten Stand aus
[slice-346 §7](../done/slice-346-ausfuehrung-und-aktivierung-der-neuberechnung-belegen.md#7-closure-notiz),
der Quittung, doppelte Zustellung und Broker-Prüfwert an diesen Slice übergibt.

Die Testdateien in der Tabelle liegen unter
`blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `BrokerIntakeBindingTest.kt` | neu | Rollen, Abonnementnamen, Typen und Konfigurationsgrenzen nach `SPEC-429` Nr. 5 und `SPEC-492` Nr. 1 und 8 a) |
| `BrokerMessageIntakeTest.kt` | ergänzen | Aufnahme, Abschalten, Transportfelder, Spur, Frist und Prüfwert |
| `BrokerConsumerIntakeTest.kt` | neu | Hülle, Quittung und Signale der erklärten Verbraucher |
| `CalculationBrokerRoleTest.kt` | neu | Mandantengebundene Auftragserzeugung und Wiederholung über den verifizierten Eingang mit Commit-Orakel |
| `BrokerEventRow.kt` | neu | Vollständige Ereigniszeilen als Eingabe-Fixture mit kanonischer Hülle und Prüfwert |
| `harness/README.md`, `harness/sensors/test.md` | update | Testbindung der neuen Broker-Eingangsfälle im Sensorindex und in der Sensorbeschreibung |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update bei Anhebung | Gekoppelte Untergrenze nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 |
| `docs/developer/spec-abdeckung.md` | neu erzeugt | Matrix aus `make spec-abdeckung` nach dem letzten Merge von `main` in den Zweig |
| `stempel/test-blf-testing-jdk21`, `stempel/test-blf-testing-jdk21.abdeckung`, `stempel/test-blf-testing-jdk25` | neu erzeugt | Beobachtete Ergebnisse der geänderten Unit-Testeinheiten. Weitere Stempel ändern allein die Läufe ihrer Einheiten (`AGENTS.md` §3.8). |

**Gegenstand:** `BrokerMessageIntake`, dessen private `BrokerIntakeAdmission`, `BrokerIntakeBinding`,
`BrokerDelivery`, `BrokerIntakeSignals` und `CalculationBrokerRole`. Die Fälle arbeiten über die vorhandenen
Schnittstellen gegen die gebundenen Doubles.

### Fixture und Orakel

- `EngineWorld` nutzt `MemoryBroker`, `MemoryDatabase`, `MemoryUnitOfWork`, `MemoryOutboxStore` und weitere gebundene
  Testkit-Doubles. Die Rollenfälle beobachten die Anfrage über `verification`, die Empfangsfälle rufen den Driving Port
  auf. Eine delegierende Beobachtung nimmt die Zahl der Transaktionen auf. Für einen Ausfall nach dem Schreiben setzt
  `ContractFaults` den nächsten Commit gezielt auf `UNAVAILABLE`. Eine defekte Trace-Lesung bleibt als Gegenfall zur
  Lesung eines historischen oder beschädigten Stands auf genau ein Feld beschränkt.
- Die Fixture schreibt Ereigniszeilen mit kanonischem Umschlag und `CauseSet`. Ein Objektereignis trägt die
  registrierte Snapshot-Version und die Änderungsart, ein deklariertes Ereignis Definition und Instanz. Der Fall
  übernimmt Typ, Header und Bytes aus derselben Zeile. `markSent` setzt den Fristbeginn und lässt die Spur über
  `trace` lesbar. Jeder Mandant verwendet eigene installationsweit eindeutige Objektkennungen, Relationen und einen
  eigenen Regelstand. Das Orakel liest Spur und Aufträge im gebundenen Speicher. Für die Zähler
  und Warnungen gilt die exportierte Liste aus `MemoryObservability` mit exakter Häufigkeit und zulässigen Feldern.
- Die Neuberechnung nutzt registrierte Snapshots für Objekte und Relationen sowie einen aktiven Stand je Mandant.
  `ObjectComponent` schreibt die Änderung und ihre offene Eingabe. Vor dem Empfang bleibt sie offen. Danach führen
  die erwarteten Aufträge Kennung und Version der Ursache, Objekt, Regelstand und Urheber. Die Löschung führt `sourceId`
  und `targetId` aus ihrer gespeicherten Hülle. Exakte Gleichheit beim Replay bezieht sich auf den festgeschriebenen
  Auftragsbestand.
- Für die Abschaltkante hält der Rollenhandler die bereits aufgenommene Zustellung an einem Rendezvous. Der Test stellt
  mit `LifecycleWorkAdmission` die vom Lifecycle gesetzten Zustände nach und liest `pendingDeliveries`. Ein Zähler
  bildet die Wirkung des Handlers in der Aufnahmetransaktion ab. Ein separater Leseaufruf prüft den festgeschriebenen
  Stand am Rendezvous. Der Abschluss vor Fristende erhöht diesen Stand genau einmal und liefert `ACKNOWLEDGE`.
  Am Fristende ist die Zustellung noch offen und ihr Zähler nicht festgeschrieben. Ein Abschluss danach liefert
  `RETRY`. Fristen im Fall beenden oder unterbrechen den Testfaden auch im
  Fehlerpfad. Die Ermittlung des allgemeinen Shutdown-Berichts gehört dem Lifecycle-Vertrag.

### Zustandsmatrix

| Eingang | Stände und Gegenproben | Sollausgang und Stelle |
|---|---|---|
| Abonnement | keine Teilnehmer, je eine Rolle, alle Rollen; bekannte Kern- und deklarierte Typen; mehrere Verbraucher mit überlappenden Typen | Je gebundener Rolle fester Name und exakte Typmenge, ohne Teilnehmer keine Rolle (`SPEC-429` Nr. 5 d), e), `SPEC-492` Nr. 8 b)). |
| Konfiguration | gültige Installationskennung mit 1 bzw. 64 Zeichen, leer, 65 Zeichen, fremdes Zeichen; Frist 1, 0, negativ; Verbrauchererklärung vollständig, fehlend, leer, fremd, Dublette; Verbraucher-ID mit 1/64 Zeichen, leer, 65 Zeichen, fremdes Zeichen, doppelt; Typmenge leer, fremd, gemischt, gültig | Nur gültige Konfiguration gebunden, falsche Angabe mit ihrem Fehlercode und Parameter (`SPEC-429` Nr. 5 f), `SPEC-354`, `SPEC-418`, `SPEC-492` Nr. 1 und 8 a)). |
| Aufnahme | `CREATED`, `INITIALIZING`, `READY` vorm Worker-Start; `READY` gestartet mit ungeprüftem Broker, `UNREACHABLE`, Adapterfehler, dann `VERIFIED`; gestoppter Teilnehmer; `SHUTTING_DOWN` und `CLOSED` mit bereits bestätigter Prüfung | `RETRY` ohne neue Verarbeitung bis `READY` mit Worker-Start und Broker-Freigabe; erst dann Wirkung. Nach `VERIFIED` bleibt die erste Bestätigung gültig (`SPEC-428` Nr. 3 h), Nr. 7, `SPEC-429` Nr. 9 c) bis e)). |
| Abschluss | aufgenommene Arbeit in `READY`; in `SHUTTING_DOWN` vor Frist beendet; beim Übergang nach `CLOSED` offen; neuer paralleler Aufruf nach Aufnahmestopp | Vor Frist ist die Festschreibung bei Quittung sichtbar, nach Frist liefert die bei `CLOSED` noch offene Zustellung `RETRY`; keine zweite Aufnahme, Zähler enthält genau die offene Arbeit und fällt danach zurück (`SPEC-428` Nr. 7, `SPEC-429` Nr. 6). |
| Rolle und Typ | unbekanntes Abonnement zugleich mit kaputter Hülle; unbekannter Ereignistyp zugleich ohne Mandant; bekannter, von Rolle nicht geführter Typ zugleich ohne Mandant; verarbeitbarer Typ | Für ein ungebundenes Abonnement kein fachlicher Zugriff; nicht lesbarer Typ wird gezählt, bekannter Fremdtyp wirkungslos quittiert, verarbeitbarer Typ geht zur Prüfung (`SPEC-429` Nr. 5 d), 6, `SPEC-421`). Der Bestand prüft `RETRY` für ungebundenes Abonnement als Orakel an der Fixture-Grenze. |
| Transport | Mandant vorhanden, fehlend, leer, ungültig; UUID vorhanden, fehlend, kaputt, verkürzt; fehlender Mandant plus kaputte UUID; weitere Header neben den zugesagten | Ein fehlender Mandant macht die Zustellung endgültig wirkungslos. Eine nicht lesbare Nachricht wird wirkungslos quittiert und gezählt. Bei der Meldung gilt die Mandantenprüfung am Eingang vor der Trace-Suche (`SPEC-300` Nr. 8, `SPEC-429` Nr. 4 und 6, `SPEC-421`). |
| Spur und Zeit | gültige Spur, keine Spur, gleicher Schlüssel nur im anderen Mandanten, Spur ohne Urheber; ohne `sentAt`, just vor, genau am und just nach Fristende, auch nach Entfernen; fehlende Spur, fehlende Urheber und abgelaufene Spur je zugleich mit verändertem Prüfwert | Gültige Urheber und Zeitpunkt kommen aus der Spur des Mandanten; fehlende oder abgelaufene Spur ergibt `CAUSES_MISSING` vor Prüfwertvergleich, ACK ohne fachliche Wirkung. Ausfall der Transaktion ergibt `RETRY`. (`SPEC-402` Nr. 3 a) bis e), h), `SPEC-300` Nr. 8). |
| Prüfwert | passende Hülle, abweichender registrierter Typ, abweichende Bytes, geänderte Schreibweise der UUID bei gleicher UUID, fremder Mandant ohne Spur und separate Spur mit gezielt verfälschtem Mandantenanteil des Prüfwerts; fehlender oder historischer Prüfwert; abweichender Trace-Kontext | Nur die vier geschützten Werte bestimmen den Vergleich, ein ungleicher/fehlender Prüfwert weist vor der Wirkung ab; anderer Trace-Kontext lässt dieselben vier Werte passieren (`SPEC-402` Nr. 3 g) bis i), `SPEC-429` Nr. 4 und 6). |
| Erklärte Verbraucher | passende und fremde Typen, bestätigende Teilnehmer, `RETRY`, Ausnahme, nachfolgender bestätigender Teilnehmer; abgewiesene Hülle; bereits bestätigtes Ereignis eines gesperrten Mandanten | Typgenaue Hülle und Aufrufe, ACK wenn alle bestätigen; andernfalls RETRY und je Fehlschlag genau ein Zähler und eine WARN-Meldung mit Korrelationskennung ohne Inhalt oder Ausnahme. Frist-/Prüfwertabweisung erreicht keinen Verbraucher. Sperre des Mandanten hält die Rolle bei bestätigtem Ereignis nicht an (`SPEC-492` Nr. 2, Nr. 8 c) bis g), `SPEC-493`). |
| Calculation-Consumer | verifiziertes Objekt- und Relationsereignis, Wiederholung nach Commit, auch einer Relationslöschung nach Anlage eines neuen vorgelagerten Schritts; gleiche Version anderer Ursache, gleiche Ursache mit neuer Version, anderer Mandant mit eigenen Objekt- und Ursachenkennungen bei gleicher Versionsnummer; fehlgeschlagener Commit und erneute Zustellung; gesperrter Mandant | Festgeschriebene Aufträge je Schlüssel und Mandant, Wiederholung ohne neuen Auftrag, kein ACK des Bruchs oder vor dem Commit; nach Wiederholung genau einmal wirksam. Gesperrte Neuberechnung ruht (`SPEC-026`, `SPEC-094`, `SPEC-429` Nr. 6, `SPEC-301` Nr. 6 a), Neuberechnung Nr. 1 bis 3). |

### Satztabelle

| Stelle | Fall, Probe oder Grenze |
|---|---|
| Neuberechnung Nr. 1 bis 3, `SPEC-026` | `CalculationBrokerRoleTest` belegt Objektänderung, gelöschte Relation, Versionsschlüssel, gespeicherte Urheber, Mandant und Commit. Ruheeinträge entstehen ohne Ereignis (Nr. 1). In-Prozess-Ausführung und lokale atomare Objekt-/Auditmutation führen `ObjectPortKernelContractTest` und `RecalculationCatchupTest`; slice-346 trägt Worker-Folge und unveränderte Berechnung. |
| `SPEC-094`, `SPEC-429` Nr. 3 und 6, Zuverlässigkeit | Die Calculation-Fälle wiederholen nach gelungenem oder gescheitertem Commit. Die Kernel-Fälle belegen die wirkungslose Abweisung bei geändertem Körper oder Typ. Der Verbraucher-Fall sendet zuerst den geänderten Körper, dann die ursprüngliche Hülle und belegt genau einen Aufruf. Adapterweiterleitung, Backoff, keine Fehlerablage und Broker-Aufbewahrung führen `MSG-CT` nach `SPEC-429` Nr. 11; Prozessabbruch vor/nach Commit führt `SPEC-087`. Schlüsselübertragung und Prozesswirkung bleiben im Adapter-/Durchstichbeleg. |
| `SPEC-300` Nr. 4 und 8, `SPEC-429` Nr. 1 und 4 | `BrokerMessageIntakeTest` belegt fehlenden Mandanten, Verarbeitung des angegebenen Mandanten und bytegleiche Hülle. `CalculationBrokerRoleTest` verwendet installationsweit eindeutige Objekte und prüft je Auftrag den richtigen Mandanten und seine Objekt- und Ursachenkennung. Der Schlüssel gehört zum Versand, die Typen und die Zustandsmenge zum Port. Kompositionsrolle, maximale Zahl gebundener Adapter und ein Broker je Installation gehören zu Initialisierungs- und Adapterbelegen. |
| `SPEC-402` Nr. 3, `SPEC-421` | Trace- und Fristfälle belegen a), c), e), h) sowie die Zählerattribute. Die Probe auf gesendete Hüllen setzt b) im gebundenen Speicher voraus und sieht den Prüfwert weiter in der Spur. Versand und unveränderliche Bytes nach g) führt `OutboxMessageDigestTest` mit `MSG-E2E-010`; Abgrenzung i) ist der Text der Festlegung. d) und f) halten `RecalculationCatchupTest` und E2E-027, die Vereinigung mehrerer Ursachen belegen die übergebenen Ausführungsfälle aus slice-346. |
| `SPEC-428` Nr. 1, 3 und 7, `SPEC-429` Nr. 9 c) bis e) | Aufnahme-/Abschaltfälle belegen die Teilnehmerkante: kein Zugriff vor `READY`, `startWorkers` und Freigabe, Abschluss vor/nach der Frist. Die vorhandenen Verifikationsfälle belegen gemeinsame Typmenge und gleichzeitige Prüfungen. Nachholen, Backoff, Initialisierungsbericht und `shutdown(timeout)` als Ganzes liegen bei den Lifecycle-/Broker-Vertragsfällen (`FLC-SC`, `MSG-CT`, E2E-028/-029/-051/-052); sie benötigen eine vollständige Komposition. |
| `SPEC-429` Nr. 5, 7 und 11 f), i), j) | `BrokerIntakeBindingTest` führt die gebundenen Rollen, Namen und Typmengen sowie ungültige Konfiguration. Brokerziele, gleiches Abonnement auf anderen Instanzen, Haltbarkeit, Annahme der ersten Zustellung und geänderte Installationskennung auf dem Broker führen `MSG-CT` nach Nr. 11 und `MSG-E2E-009`. Die Endpunktprüfung gegen veränderten Typ/Inhalt führt `MSG-E2E-010` zusätzlich am Adapter. |
| `SPEC-492` Nr. 1, 2 und 8, `SPEC-493` | Die Bindungsfälle prüfen die erklärten IDs und Typmengen. Der Eingangsfall prüft die Hülle, typgenaue Teilnehmer, Abweisung vor Aufruf, Fehler/Meldung, ACK und Nachweis der Zustellung bei bestehender Mandantensperre. Nr. 8 b), d), e), f), h), i) laufen an der Kompositionsgrenze bzw. am Broker (`MSG-CT`, E2E-047/-048/-049/-051/-052); die Aufrufe des Verbrauchers in den Driving Port sind dessen Testgegenstand. |
| `SPEC-465` Nr. 1 und 4 | Die regulären Vorzustände führen die vollständigen Feldmengen von Objekt, Relation und deklariertem Ereignis. Die Negativproben ändern erst die Transportfelder oder den gelesenen Prüfwert. Das Schreiben des Umschlags im produktiven Sender bleibt beim Ereignisvertrag. |
| `SPEC-539` | `make coverage-check` aus gültigen Unit-Stempeln misst die Untergrenze der Engine, einschließlich Engine-Ausführungen im Testquellsatz von `blf-testing`. |

### Benannt statt gebaut

- Die lokale Engine-Kante umfasst den Doppel-Nachweis von
  [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
  auf Ebene der Auftragsanlage. Die Ablehnung zyklischer Entwürfe trägt `RulePackageRejectionTest`, die Ergebniswerte
  des Workers tragen die Ausführungs- und Aktivierungsbelege in
  [slice-346](../done/slice-346-ausfuehrung-und-aktivierung-der-neuberechnung-belegen.md).
- Zu [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) prüft der Slice die
  Echtheit, Frist, hier zuständige Rollen und Quittung am Eingang. Publikation/Freigabe, die Invalidität von Prozess-
  Definitionen, der instanzgebundene Wiederanlauf und die Anzahl realer Brokerkopien liegen bei den entsprechenden
  Prozess-, Initialisierungs- und Adapterverträgen. Der Integrationstest für Prozessabbruch und realen Adapter aus
  [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) bleibt auf der dafür
  festgelegten Stufe. Die Fixture prüft den Commit vor Zustellbestätigung über den Driving Port.

**Mutationsproben:** Die Proben entfernen je einen prüfbaren Teil der Bindung, Eingangs- und Abschlussprüfung oder
verschieben die Fristgrenze. Die Auftragsproben brechen Mandant, Commit-Quittung und die Wiederholungswirkung jeweils
getrennt. Der isolierte Lauf dokumentiert den gebrochenen Ausdruck und den tatsächlich roten Fall. Eine verbleibende
Vertragsabweichung erhält in §7 einen Träger.

**Nachtrag zur Auftragsprobe:** Das Entfernen der Prüfung auf fehlende offene Eingabe blieb mit der reinen
Objektwiederholung grün. Bei einem Objekt liefert die leere Attributmenge keine Lesepfade. Ein zusätzlicher Fall
verarbeitet die Löschung der Relation `A → B` mit einem Regelpfad, der einen Vorgänger von A liest. Bei der ersten
Zustellung erreicht der direkte Pfad A und der längere Pfad keinen Vorgänger. Nach dem Commit legt ein regulärer
Relationsbefehl `C → A` an. Die Wiederholung der ursprünglichen Nachricht quittiert den vorhandenen Stand, ohne
für C einen Auftrag aus derselben Ursache anzulegen.

### Beobachtete Gegenproben

Die isolierten Läufe belegen 87 unterschiedliche rote Gegenproben.
Die Fälle von `CalculationBrokerRoleTest` liefen auf `c7745062d`, die übrigen Fälle auf `5efdc1ec9`.
Je Zeile wurde genau diese Änderung auf die Hauptquelle angewandt und für die bezeichnete Testklasse ausgeführt.
JUnit meldete mindestens die angegebenen Fehler, und der fokussierte Make-Aufruf endete mit Exit 2.
Testlisten, Mutationswerkzeug und Einzellaufprotokolle liegen unter
`.harness/state/runs/slice-336/` <!-- d-check:ignore (Laufbelege im Arbeitsbaum) -->.

| Stelle | Mutation | Roter Fall |
|---|---|---|
| `BrokerIntakeBinding` | `[A-Za-z0-9_-]{1,64}` durch `[A-Za-z0-9_-]{0,64}` ersetzen | `BrokerIntakeBindingTest` „Installationskennung reicht von einem bis zu 64 zulässigen Zeichen“ |
| `BrokerIntakeBinding` | `[A-Za-z0-9_-]{1,64}` durch `[A-Za-z0-9_-]{1,65}` ersetzen | `BrokerIntakeBindingTest` „Installationskennung reicht von einem bis zu 64 zulässigen Zeichen“ |
| `BrokerIntakeBinding` | `[A-Za-z0-9_-]{1,64}` durch `[A-Za-z0-9_-]{1,63}` ersetzen | `BrokerIntakeBindingTest` „Installationskennung reicht von einem bis zu 64 zulässigen Zeichen“ |
| `BrokerIntakeBinding` | `[A-Za-z0-9_-]{1,64}` durch `[A-Za-z0-9_.-]{1,64}` ersetzen | `BrokerIntakeBindingTest` „Installationskennung reicht von einem bis zu 64 zulässigen Zeichen“ |
| `BrokerIntakeBinding` | `retentionDays <= 0` durch `retentionDays < 0` ersetzen | `BrokerIntakeBindingTest` „Aufbewahrungsfrist muss mindestens einen ganzen Tag betragen“ |
| `BrokerIntakeBinding` | `retentionDays <= 0` durch `retentionDays <= 1` ersetzen | `BrokerIntakeBindingTest` „Aufbewahrungsfrist muss mindestens einen ganzen Tag betragen“ |
| `BrokerIntakeBinding` | Fehlende Erklärung bei leerer Anmeldung zur Fehlerprüfung durchreichen | `BrokerIntakeBindingTest` „nur gebundene Rollen führen den unveränderten Namen und ihre Typen“ · „Aufbewahrungsfrist muss mindestens einen ganzen Tag betragen“ · „Installationskennung reicht von einem bis zu 64 zulässigen Zeichen“ |
| `BrokerIntakeBinding` | `proposed == null && ports.isEmpty()` durch `proposed == null` ersetzen | `BrokerIntakeBindingTest` „Erklärung und Anmeldung enthalten dieselben eindeutigen Verbraucher“ |
| `BrokerIntakeBinding` | `proposed == null && ports.isEmpty()` durch `ports.isEmpty()` ersetzen | `BrokerIntakeBindingTest` „Erklärung und Anmeldung enthalten dieselben eindeutigen Verbraucher“ |
| `BrokerIntakeBinding` | `proposed.isNullOrEmpty()` durch `proposed == null` ersetzen | `BrokerIntakeBindingTest` „Erklärung und Anmeldung enthalten dieselben eindeutigen Verbraucher“ |
| `BrokerIntakeBinding` | `proposed.size != ports.size \|\|` entfernen | `BrokerIntakeBindingTest` „Erklärung und Anmeldung enthalten dieselben eindeutigen Verbraucher“ |
| `BrokerIntakeBinding` | `proposed.toSet() != ids \|\|` durch `false \|\|` ersetzen | `BrokerIntakeBindingTest` „Erklärung und Anmeldung enthalten dieselben eindeutigen Verbraucher“ |
| `BrokerIntakeBinding` | `ids.size != ports.size \|\|` entfernen | `BrokerIntakeBindingTest` „Erklärung und Anmeldung enthalten dieselben eindeutigen Verbraucher“ |
| `BrokerIntakeBinding` | `[a-z0-9-]{1,64}` durch `[a-z0-9-]{0,64}` ersetzen | `BrokerIntakeBindingTest` „Verbraucherkennung und Typmenge werden je Teilnehmer geprüft“ |
| `BrokerIntakeBinding` | `[a-z0-9-]{1,64}` durch `[a-z0-9-]{1,65}` ersetzen | `BrokerIntakeBindingTest` „Verbraucherkennung und Typmenge werden je Teilnehmer geprüft“ |
| `BrokerIntakeBinding` | `[a-z0-9-]{1,64}` durch `[a-z0-9-]{1,63}` ersetzen | `BrokerIntakeBindingTest` „Verbraucherkennung und Typmenge werden je Teilnehmer geprüft“ |
| `BrokerIntakeBinding` | `[a-z0-9-]{1,64}` durch `[A-Za-z0-9-]{1,64}` ersetzen | `BrokerIntakeBindingTest` „Verbraucherkennung und Typmenge werden je Teilnehmer geprüft“ |
| `BrokerIntakeBinding` | `it.types.isEmpty() \|\|` entfernen | `BrokerIntakeBindingTest` „Verbraucherkennung und Typmenge werden je Teilnehmer geprüft“ |
| `BrokerIntakeBinding` | `!knownTypes.containsAll(it.types)` durch `false` ersetzen | `BrokerIntakeBindingTest` „Verbraucherkennung und Typmenge werden je Teilnehmer geprüft“ |
| `BrokerIntakeBinding` | `!knownTypes.containsAll(it.types)` durch `it.types.none { type -> type in knownTypes }` ersetzen | `BrokerIntakeBindingTest` „Verbraucherkennung und Typmenge werden je Teilnehmer geprüft“ |
| `BrokerIntakeBinding` | `participants.flatMap { it.types }.toSet()` durch `participants.first().types` ersetzen | `BrokerIntakeBindingTest` „Verbraucherkennung und Typmenge werden je Teilnehmer geprüft“ · „nur gebundene Rollen führen den unveränderten Namen und ihre Typen“ |
| `BrokerIntakeBinding` | `if (role == BrokerKernelRole.RECALCULATION) CORE_EVENTS else knownTypes` durch `knownTypes` ersetzen | `BrokerIntakeBindingTest` „nur gebundene Rollen führen den unveränderten Namen und ihre Typen“ |
| `BrokerIntakeBinding` | `if (role == BrokerKernelRole.RECALCULATION) CORE_EVENTS else knownTypes` durch `CORE_EVENTS` ersetzen | `BrokerIntakeBindingTest` „nur gebundene Rollen führen den unveränderten Namen und ihre Typen“ |
| `BrokerIntakeBinding` | `blf_${installationId}_${role.subscriptionSuffix}` durch `blf_${installationId.lowercase()}_${role.subscriptionSuffix}` ersetzen | `BrokerIntakeBindingTest` „nur gebundene Rollen führen den unveränderten Namen und ihre Typen“ · „Installationskennung reicht von einem bis zu 64 zulässigen Zeichen“ |
| `BrokerIntakeBinding` | `blf_${installationId}_consumer` durch `blf_${installationId.lowercase()}_consumer` ersetzen | `BrokerIntakeBindingTest` „nur gebundene Rollen führen den unveränderten Namen und ihre Typen“ |
| `BrokerMessageIntake` | `state != LifecycleState.READY \|\| !started` durch `!started` ersetzen | `BrokerMessageIntakeTest` „Worker nimmt nur in READY nach Start und Brokerprüfung Arbeit auf“ |
| `BrokerMessageIntake` | `!started \|\| stopped` durch `stopped` ersetzen | `BrokerMessageIntakeTest` „Worker nimmt nur in READY nach Start und Brokerprüfung Arbeit auf“ |
| `BrokerMessageIntake` | `stopped \|\| !verified` durch `!verified` ersetzen | `BrokerMessageIntakeTest` „Brokeradapter verifiziert die gemeinsame Typmenge vor der Empfangsfreigabe“ |
| `BrokerMessageIntake` | `stopped \|\| !verified` durch `stopped` ersetzen | `BrokerMessageIntakeTest` „Brokeradapter verifiziert die gemeinsame Typmenge vor der Empfangsfreigabe“ |
| `BrokerMessageIntake` | `if (state == LifecycleState.CLOSED) IntakeResult.RETRY else result` durch `result` ersetzen | `BrokerMessageIntakeTest` „eine laufende Zustellung quittiert nur vor Ablauf der Abschaltfrist“ |
| `BrokerMessageIntake` | `if (state == LifecycleState.CLOSED) IntakeResult.RETRY else result` durch `if (state != LifecycleState.READY) IntakeResult.RETRY else result` ersetzen | `BrokerMessageIntakeTest` „eine laufende Zustellung quittiert nur vor Ablauf der Abschaltfrist“ |
| `BrokerMessageIntake` | `count++` durch `count += 2` ersetzen | `BrokerMessageIntakeTest` „eine laufende Zustellung quittiert nur vor Ablauf der Abschaltfrist“ |
| `BrokerMessageIntake` | `count--` durch `count -= 2` ersetzen | `BrokerMessageIntakeTest` „eine laufende Zustellung quittiert nur vor Ablauf der Abschaltfrist“ |
| `BrokerMessageIntake` | `if (it == BrokerVerdict.VERIFIED) admission.brokerVerified()` durch `admission.brokerVerified()` ersetzen | `BrokerMessageIntakeTest` „Brokeradapter verifiziert die gemeinsame Typmenge vor der Empfangsfreigabe“ |
| `BrokerMessageIntake` | Vorzeitige Rückgabe des bereits bestätigten `VERIFIED` entfernen | `BrokerMessageIntakeTest` „gleichzeitige Brokerpruefungen teilen den ersten bestaetigten Erfolg“ · „Brokeradapter verifiziert die gemeinsame Typmenge vor der Empfangsfreigabe“ |
| `BrokerMessageIntake` | `binding.roles[subscription] ?: return IntakeResult.RETRY` durch `binding.roles[subscription] ?: binding.roles.values.first()` ersetzen | `BrokerMessageIntakeTest` „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ |
| `BrokerMessageIntake` | `if (message.type !in role.types) return IntakeResult.ACKNOWLEDGE` durch `if (message.type !in role.types) return IntakeResult.RETRY` ersetzen | `BrokerMessageIntakeTest` „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ · „Brokeradapter verifiziert die gemeinsame Typmenge vor der Empfangsfreigabe“ |
| `BrokerMessageIntake` | Rollenfilter vor Prüfung bekannter Typen ausführen | `BrokerMessageIntakeTest` „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ · „nicht lesbare Transportfelder enden vor dem Persistenzzugriff“ |
| `BrokerMessageIntake` | `?: reject(IntakeRejection.CAUSES_MISSING) val causes` durch `?: throw RetryDelivery() val causes` ersetzen | `BrokerMessageIntakeTest` „Fristende hat Vorrang vor dem Prüfwert und fehlt bei offener Versandbestätigung“ · „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ |
| `BrokerMessageIntake` | `trace.causes ?: reject(IntakeRejection.CAUSES_MISSING)` durch `trace.causes ?: reject(IntakeRejection.EVENT_MESSAGE_MISMATCH)` ersetzen | `BrokerMessageIntakeTest` „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ |
| `BrokerMessageIntake` | `clock.now() >= it.plus(binding.retention)` durch `clock.now() > it.plus(binding.retention)` ersetzen | `BrokerMessageIntakeTest` „Fristende hat Vorrang vor dem Prüfwert und fehlt bei offener Versandbestätigung“ |
| `BrokerMessageIntake` | `clock.now() >= it.plus(binding.retention)` durch `clock.now() >= it.plus(binding.retention).minusNanos(1)` ersetzen | `BrokerMessageIntakeTest` „Fristende hat Vorrang vor dem Prüfwert und fehlt bei offener Versandbestätigung“ |
| `BrokerMessageIntake` | `clock.now() >= it.plus(binding.retention)` durch `clock.now() >= it.plus(binding.retention).plusNanos(1)` ersetzen | `BrokerMessageIntakeTest` „Fristende hat Vorrang vor dem Prüfwert und fehlt bei offener Versandbestätigung“ |
| `BrokerMessageIntake` | `it.plus(binding.retention) } == true` durch `it.plus(binding.retention) } != false` ersetzen | `BrokerMessageIntakeTest` „Fristende hat Vorrang vor dem Prüfwert und fehlt bei offener Versandbestätigung“ · „historischer Body Digest bleibt erhalten und wird im Intake abgewiesen“ · „eine laufende Zustellung quittiert nur vor Ablauf der Abschaltfrist“ · „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ · „Brokeradapter verifiziert die gemeinsame Typmenge vor der Empfangsfreigabe“ · „Worker nimmt nur in READY nach Start und Brokerprüfung Arbeit auf“ |
| `BrokerMessageIntake` | `reject(IntakeRejection.CAUSES_MISSING) } if (trace.messageDigest` durch `reject(IntakeRejection.EVENT_MESSAGE_MISMATCH) } if (trace.messageDigest` ersetzen | `BrokerMessageIntakeTest` „Fristende hat Vorrang vor dem Prüfwert und fehlt bei offener Versandbestätigung“ |
| `BrokerMessageIntake` | `trace.messageDigest == null \|\| trace.messageDigest != delivery.digest()` durch `trace.messageDigest != null && trace.messageDigest != delivery.digest()` ersetzen | `BrokerMessageIntakeTest` „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ |
| `BrokerMessageIntake` | `trace.messageDigest == null \|\| trace.messageDigest != delivery.digest()` durch `trace.messageDigest == null` ersetzen | `BrokerMessageIntakeTest` „historischer Body Digest bleibt erhalten und wird im Intake abgewiesen“ · „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ |
| `BrokerMessageIntake` | `outbox.trace(tx, delivery.tenantId, delivery.eventId)` durch `outbox.trace(tx, TenantId("intake-foreign"), delivery.eventId)` ersetzen | `BrokerMessageIntakeTest` „Fristende hat Vorrang vor dem Prüfwert und fehlt bei offener Versandbestätigung“ · „historischer Body Digest bleibt erhalten und wird im Intake abgewiesen“ · „eine laufende Zustellung quittiert nur vor Ablauf der Abschaltfrist“ · „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ · „Brokeradapter verifiziert die gemeinsame Typmenge vor der Empfangsfreigabe“ · „Worker nimmt nur in READY nach Start und Brokerprüfung Arbeit auf“ |
| `BrokerMessageIntake` | `signals.rejected(type, rejection.reason) IntakeResult.ACKNOWLEDGE` durch `signals.rejected(type, rejection.reason) IntakeResult.RETRY` ersetzen | `BrokerMessageIntakeTest` „Fristende hat Vorrang vor dem Prüfwert und fehlt bei offener Versandbestätigung“ · „historischer Body Digest bleibt erhalten und wird im Intake abgewiesen“ · „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ · „nicht lesbare Transportfelder enden vor dem Persistenzzugriff“ |
| `BrokerDelivery` | `tenant.isNullOrEmpty()` durch `tenant == null` ersetzen | `BrokerMessageIntakeTest` „nicht lesbare Transportfelder enden vor dem Persistenzzugriff“ |
| `BrokerDelivery` | `if (!TenantId.isValid(tenant)) reject(IntakeRejection.UNREADABLE)` durch `if (!TenantId.isValid(tenant)) reject(IntakeRejection.TENANT_CONTEXT_MISSING)` ersetzen | `BrokerMessageIntakeTest` „nicht lesbare Transportfelder enden vor dem Persistenzzugriff“ |
| `BrokerDelivery` | `headers["messageId"] ?: reject(IntakeRejection.UNREADABLE)` durch `headers["messageId"] ?: error("messageId fehlt")` ersetzen | `BrokerMessageIntakeTest` „nicht lesbare Transportfelder enden vor dem Persistenzzugriff“ |
| `BrokerDelivery` | Fehler des Parsers als Ausnahme statt endgültiger Abweisung beantworten | `BrokerMessageIntakeTest` „nicht lesbare Transportfelder enden vor dem Persistenzzugriff“ |
| `BrokerDelivery` | `if (!eventId.toString().equals(messageId, ignoreCase = true)) reject(IntakeRejection.UNREADABLE)` entfernen | `BrokerMessageIntakeTest` „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ |
| `BrokerDelivery` | `selectedHeaders.getValue("messageId"), body)` durch `eventId.toString(), body)` ersetzen | `BrokerMessageIntakeTest` „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ |
| `BrokerMessageIntake` | `if (checked.type !in consumer.types) continue` entfernen | `BrokerConsumerIntakeTest` „passende Verbraucher erhalten die Hülle auch nach Mandantensperre“ |
| `BrokerMessageIntake` | `} catch (failure: RuntimeException) { IntakeResult.RETRY` durch `} catch (failure: RuntimeException) { IntakeResult.ACKNOWLEDGE` ersetzen | `BrokerConsumerIntakeTest` „RETRY und Ausnahme signalisieren je einen Fehlschlag bis alle Verbraucher bestätigen“ |
| `BrokerMessageIntake` | `complete = false` durch `return IntakeResult.RETRY` ersetzen | `BrokerConsumerIntakeTest` „RETRY und Ausnahme signalisieren je einen Fehlschlag bis alle Verbraucher bestätigen“ |
| `BrokerMessageIntake` | `if (result != IntakeResult.ACKNOWLEDGE) {` durch `if (result == IntakeResult.ACKNOWLEDGE) {` ersetzen | `BrokerConsumerIntakeTest` „passende Verbraucher erhalten die Hülle auch nach Mandantensperre“ · „RETRY und Ausnahme signalisieren je einen Fehlschlag bis alle Verbraucher bestätigen“ · „abgewiesene Hülle erreicht keinen erklärten Verbraucher“ |
| `BrokerMessageIntake` | `return if (complete) IntakeResult.ACKNOWLEDGE else IntakeResult.RETRY` durch `return IntakeResult.ACKNOWLEDGE` ersetzen | `BrokerConsumerIntakeTest` „RETRY und Ausnahme signalisieren je einen Fehlschlag bis alle Verbraucher bestätigen“ |
| `BrokerDelivery` | Filter der an den Verbraucher gereichten Header entfernen | `BrokerConsumerIntakeTest` „passende Verbraucher erhalten die Hülle auch nach Mandantensperre“ |
| `BrokerDelivery` | `"messageId", "traceparent", "tracestate"` durch `"messageId", "tracestate"` ersetzen | `BrokerConsumerIntakeTest` „passende Verbraucher erhalten die Hülle auch nach Mandantensperre“ |
| `BrokerDelivery` | `"messageId", "traceparent", "tracestate"` durch `"messageId", "traceparent"` ersetzen | `BrokerConsumerIntakeTest` „passende Verbraucher erhalten die Hülle auch nach Mandantensperre“ |
| `BrokerIntakeSignals` | `observer.count("blf.events.delivery.failed", 1, attributes)` entfernen | `BrokerConsumerIntakeTest` „RETRY und Ausnahme signalisieren je einen Fehlschlag bis alle Verbraucher bestätigen“ |
| `BrokerIntakeSignals` | Fehlgeschlagene Zustellung mit `INFO` statt `WARN` melden | `BrokerConsumerIntakeTest` „RETRY und Ausnahme signalisieren je einen Fehlschlag bis alle Verbraucher bestätigen“ |
| `BrokerIntakeSignals` | `fields + ("correlation_id" to correlation)` durch `fields` ersetzen | `BrokerConsumerIntakeTest` „RETRY und Ausnahme signalisieren je einen Fehlschlag bis alle Verbraucher bestätigen“ |
| `CalculationBrokerRole` | `if (tenant?.state != TenantState.ACTIVE) return IntakeResult.RETRY` durch `if (tenant == null) return IntakeResult.RETRY` ersetzen | `CalculationBrokerRoleTest` „im gesperrten Mandanten bleibt die Neuberechnung offen“ |
| `BrokerMessageIntake` | `} catch (failure: RuntimeException) { IntakeResult.RETRY` durch `} catch (failure: RuntimeException) { IntakeResult.ACKNOWLEDGE` ersetzen | `CalculationBrokerRoleTest` „gescheiterter Commit bleibt offen und die erneute Zustellung legt den Auftrag an“ · „im gesperrten Mandanten bleibt die Neuberechnung offen“ |
| `BrokerMessageIntake` | `role.handler.receive(tx, event) != IntakeResult.ACKNOWLEDGE` durch `role.handler.receive(tx, event) == IntakeResult.ACKNOWLEDGE` ersetzen | `CalculationBrokerRoleTest` „gescheiterter Commit bleibt offen und die erneute Zustellung legt den Auftrag an“ · „Objektversion Relation und Mandant bestimmen die festgeschriebenen Auftragsursachen“ · „wiederholte Zustellung nutzt den abgeschlossenen Ursachenstand auch nach einer neuen Relation“ · „wiederholte Relationslöschung erzeugt keinen Auftrag über einen neuen Pfad“ · „im gesperrten Mandanten bleibt die Neuberechnung offen“ |
| `RecalculationScheduler` | `root.id, stand, change.id, change.version, forUpdate = false)` durch `root.id, stand, change.relation?.targetId ?: change.id, change.version, forUpdate = false)` ersetzen | `CalculationBrokerRoleTest` „Objektversion Relation und Mandant bestimmen die festgeschriebenen Auftragsursachen“ |
| `RecalculationScheduler` | `root.id, stand, change.id, change.version, forUpdate = false)` durch `root.id, stand, change.id, change.version + 1, forUpdate = false)` ersetzen | `CalculationBrokerRoleTest` „Objektversion Relation und Mandant bestimmen die festgeschriebenen Auftragsursachen“ |
| `RecalculationScheduler` | `it.changeId == event.eventId && it.jobs == null` durch `it.changeId == event.eventId` ersetzen | `CalculationBrokerRoleTest` „wiederholte Zustellung nutzt den abgeschlossenen Ursachenstand auch nach einer neuen Relation“ · „wiederholte Relationslöschung erzeugt keinen Auftrag über einen neuen Pfad“ |
| `RecalculationScheduler` | `it.changeId == event.eventId && it.jobs == null` durch `it.jobs == null` ersetzen | `CalculationBrokerRoleTest` „Objektversion Relation und Mandant bestimmen die festgeschriebenen Auftragsursachen“ |
| `RecalculationScheduler` | Auftragsmaterialisierung auch ohne offene Eingabe aufrufen | `CalculationBrokerRoleTest` „wiederholte Relationslöschung erzeugt keinen Auftrag über einen neuen Pfad“ |
| `BrokerIntakeBinding` | `[A-Za-z0-9_-]{1,64}` durch `[A-Za-z0-9_-]{2,64}` ersetzen | `BrokerIntakeBindingTest` „Installationskennung reicht von einem bis zu 64 zulässigen Zeichen“ |
| `BrokerIntakeBinding` | `[a-z0-9-]{1,64}` durch `[a-z0-9-]{2,64}` ersetzen | `BrokerIntakeBindingTest` „Verbraucherkennung und Typmenge werden je Teilnehmer geprüft“ |
| `BrokerIntakeBinding` | `CORE_EVENTS + declarations.eventTypes.map { it.type }` durch `CORE_EVENTS + declarations.eventTypes.filter { it.declared }.map { it.type }` ersetzen | `BrokerIntakeBindingTest` „nur gebundene Rollen führen den unveränderten Namen und ihre Typen“ |
| `BrokerIntakeBinding` | `CORE_EVENTS + declarations.eventTypes.map { it.type }` durch `CORE_EVENTS + declarations.eventTypes.filterNot { it.declared }.map { it.type }` ersetzen | `BrokerIntakeBindingTest` „Verbraucherkennung und Typmenge werden je Teilnehmer geprüft“ · „nur gebundene Rollen führen den unveränderten Namen und ihre Typen“ |
| `BrokerIntakeBinding` | `Duration.ofDays(retentionDays.toLong())` durch `Duration.ofHours(retentionDays.toLong())` ersetzen | `BrokerMessageIntakeTest` „Fristende hat Vorrang vor dem Prüfwert und fehlt bei offener Versandbestätigung“ |
| `BrokerMessageIntake` | `clock.now() >= it.plus(binding.retention)` durch `clock.now() >= trace.occurredAt.plus(binding.retention)` ersetzen | `BrokerMessageIntakeTest` „Fristende hat Vorrang vor dem Prüfwert und fehlt bei offener Versandbestätigung“ |
| `BrokerMessageIntake` | Hülle vor der Typprüfung auswerten | `BrokerMessageIntakeTest` „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ · „nicht lesbare Transportfelder enden vor dem Persistenzzugriff“ |
| `BrokerMessageIntake` | Prüfwert vor Ablauf der Frist prüfen | `BrokerMessageIntakeTest` „Fristende hat Vorrang vor dem Prüfwert und fehlt bei offener Versandbestätigung“ |
| `BrokerMessageIntake` | Prüfwert vor dem Lesen der Urheber prüfen | `BrokerMessageIntakeTest` „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ |
| `BrokerDelivery` | Ereigniskennung vor dem Mandanten aus den Headern lesen | `BrokerMessageIntakeTest` „nicht lesbare Transportfelder enden vor dem Persistenzzugriff“ |
| `BrokerDelivery` | `OutboxMessageDigest.hex(type, tenantId.value, selectedHeaders.getValue("messageId"), body)` durch `io.github.pt9912.openiam.blf.model.Sha256.hex(body)` ersetzen | `BrokerMessageIntakeTest` „Fristende hat Vorrang vor dem Prüfwert und fehlt bei offener Versandbestätigung“ · „historischer Body Digest bleibt erhalten und wird im Intake abgewiesen“ · „eine laufende Zustellung quittiert nur vor Ablauf der Abschaltfrist“ · „Brokeradapter verifiziert die gemeinsame Typmenge vor der Empfangsfreigabe“ · „Worker nimmt nur in READY nach Start und Brokerprüfung Arbeit auf“ |
| `BrokerIntakeSignals` | `observer.count("blf.events.rejected", 1, attributes)` entfernen | `BrokerMessageIntakeTest` „Fristende hat Vorrang vor dem Prüfwert und fehlt bei offener Versandbestätigung“ · „historischer Body Digest bleibt erhalten und wird im Intake abgewiesen“ · „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ · „nicht lesbare Transportfelder enden vor dem Persistenzzugriff“ |
| `BrokerIntakeSignals` | `mapOf("event_type" to type, "code" to reason.code)` durch `mapOf("event_type" to type)` ersetzen | `BrokerMessageIntakeTest` „Fristende hat Vorrang vor dem Prüfwert und fehlt bei offener Versandbestätigung“ · „historischer Body Digest bleibt erhalten und wird im Intake abgewiesen“ · „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ · „nicht lesbare Transportfelder enden vor dem Persistenzzugriff“ |

Die explizite Prüfung auf fehlenden Prüfwert führt zum selben Fehler wie sein Vergleich mit dem berechneten
String. Die Probe auf fehlenden Prüfwert tauscht daher den Kürzelschluss gegen einen Pfad, der ihn zulässt.
Der Worker-Start ändert nach einem permanenten Stopp keine Aufnahmeentscheidung: `enter` hält den Stopp
auch bei gesetztem Startflag. Die Eingangsprobe beobachtet die tragende Stoppbedingung in `enter`.


### Auswertung des Unit-Stands

Auf `4eae4d01a` liefen `make coverage-check`, `make spec-abdeckung`, `make contract-test` und
`make docs-check-host` in einem Lauf mit Exit 0. Die vier Broker-Testklassen melden auf JDK 21 und 25 je
21 bestandene Fälle. Die Engine erreicht 3.016 von 3.201 Zeilen (94,2 %) und 2.103 von 2.584 Zweigen (81,3 %).
Die Untergrenze nach `SPEC-539` liegt bei 90 %. Das Target meldet für `blf-engine` keine Anhebung.
Die Matrix enthält 1.673 Fälle mit Kennung und meldet 0 Formbefunde. Der Vertragsbericht meldet 558 Fälle `PASS`.
Laufprotokoll, Fallliste und JUnit-Berichte liegen unter
`.harness/state/runs/slice-336/` <!-- d-check:ignore (Laufbelege im Arbeitsbaum) -->.

`make integration-test` endete auf `dcaba1713` mit Exit 0. Die Integrationseinheiten für Archiv-PostgreSQL,
Persistenz-PostgreSQL und Keycloak liefen gegen ihre Testumgebungen und meldeten `PASS`. Die Generator-Einheit des
Archivs lief als Stichprobe. Das Target übernahm den gültigen Stempel der Generator-Einheit für Persistenz.
Lauf und Berichte liegen unter
`.harness/state/runs/slice-336/` <!-- d-check:ignore (Laufbelege im Arbeitsbaum) -->.

### Nacharbeit aus Review F-1 bis F-5

`make test`, `make coverage-check`, `make spec-abdeckung` und `make contract-test` belegen den Korrekturstand
`9cbaf411c`. Auf JDK 21 und 25 bestanden je 21 Broker-Fälle. Abdeckung und Fallzahl entsprechen dem Unit-Stand oben.
Die getrennten Kennungen aus F-1 sind in persistierten Objektänderungen, offenen Ursachen und Aufträgen sichtbar.
F-4 verwendet die vollständigen Feldmengen gemäß `SPEC-465` Nr. 1 und 4. F-5 bindet den Startfall an die
Teilnehmerfreigabe nach `SPEC-428` Nr. 1. Die isolierten Gegenproben auf `9cbaf411c` endeten wie folgt.

| Stelle | Einzelne Mutation | Roter Fall oder Orakel |
|---|---|---|
| `BrokerIntakeSignals.deliveryFailed` | Derselbe Zähleraufruf zweimal | Der Vergleich der Häufigkeiten im Fehlschlagfall von `BrokerConsumerIntakeTest` |
| `BrokerIntakeSignals.deliveryFailed` | Delta zwei statt eins | Derselbe Häufigkeitsvergleich mit veränderter Zählerprobe |
| `BrokerIntakeSignals.deliveryFailed` | Dieselbe Warnung zweimal | Der Vergleich der Warnungen je gescheitertem Verbraucher |
| `BrokerMessageIntake.receiveAdmitted` | Rollback nach der Handlerwirkung und trotzdem ACK | Der Abschaltfall erwartet bei ACK den festgeschriebenen Zählerstand eins und findet null |
| `BrokerIntakeAdmission.finish` | ACK nach `CLOSED` zulassen | Der Abschaltfall verlangt beim späten Abschluss `RETRY` |
| `BrokerIntakeAdmission.finish` | In `SHUTTING_DOWN` auch vor Fristende `RETRY` liefern | Der Abschaltfall verlangt bei Abschluss vor Fristende `ACKNOWLEDGE` |
| `BrokerIntakeAdmission.enter` | Zweite Aufnahme in `SHUTTING_DOWN` zulassen | Der Abschaltfall verlangt `RETRY` für neu eintreffende Arbeit |
| `BrokerMessageIntake.verify` | Spur im anderen Mandanten lesen | Transport-, Frist- und Abschaltfälle erkennen die fehlende Verarbeitung der richtigen Spur |
| `BrokerMessageIntake.verify` | Abweichenden vorhandenen Prüfwert akzeptieren | Der Transportfall weist den abweichenden Prüfwert ab |
| `BrokerMessageIntake.receiveAdmitted` | Rollenfremden Typ mit `RETRY` beantworten | Typfilter und Broker-Freigabefall verlangen wirkungsloses ACK |
| `RecalculationScheduler.scheduleRoot` | Quellobjekt statt der erreichten Wurzel im Auftrag speichern | Der Calculation-Fall vergleicht den Wurzelbezug je Mandant |
| `RecalculationScheduler.scheduleRoot` | Ursachenversion im Auftrag um eins erhöhen | Der Calculation-Fall vergleicht die auslösende Version |
| `RecalculationScheduler.receive` | Aufträge ohne offene Eingabe materialisieren | Der Wiederholungsfall prüft den unveränderten Auftragsbestand nach neuem Relationspfad |

Die Ergebnisliste `review-mutationen/ergebnisse.tsv` enthält die Fallnamen. Die einzelnen Logs zeigen den
Assertionsfehler und den Make-Exit 2. Die Berichte liegen unter
`.harness/state/runs/slice-336/` <!-- d-check:ignore (Laufbelege im Arbeitsbaum) -->.

### Gemeinsamer Stand nach Nacharbeit

Der Merge `09a47519d` bindet den Hauptzweigstand `565b9e0c4` ein. Die erzeugte Matrix war die einzige
Konfliktdatei. `make spec-abdeckung` und `make contract-test` endeten auf dem Merge mit Exit 0. Die Matrix
führt 1.902 Fälle mit Kennung und meldet 0 Formbefunde. Der Vertragsbericht meldet 558 Fälle `PASS`.
Matrix und beobachtete Unit-Stempel liegen in `148f9039f`.

`make integration-test` endete auf `148f9039f` mit Exit 0. Die drei Integrationsprüfungen liefen und meldeten `PASS`.
Die Generator-Einheit für Persistenz lief als Stichprobe. Das Target übernahm den gültigen Generator-Stempel
für das Archiv. Die Laufbelege liegen unter
`.harness/state/runs/slice-336/` <!-- d-check:ignore (Laufbelege im Arbeitsbaum) -->.

### Prüfpunkt aus Verifikation V-1

Der Verbraucher-Fall setzt eine eigene UUID im zulässigen Payload-Feld `targetId` und liest sie aus der tatsächlich
an den Eingang übergebenen Hülle. Jede WARN-Meldung des gescheiterten Zustellversuchs wird auf diesen Wert geprüft.
Der Prüfpunkt
bindet den inhaltsfreien Freitext nach `SPEC-492` Nr. 8 e) und Nr. 3 e). Die Gegenprobe übernimmt ausschließlich
`payload.targetId` aus der geprüften Nachricht in den Freitext. Stufe, Häufigkeit, strukturierte Felder und die beiden
beobachteten Verbraucherfehler behalten ihre Werte.

Auf dem isolierten Teststand `87587c296` bestanden die drei Fälle von `BrokerConsumerIntakeTest` im
unveränderten Lauf. Mit der einzelnen Übernahme von `payload.targetId` in den Freitext wurde der Fall
„RETRY und Ausnahme signalisieren je einen Fehlschlag bis alle Verbraucher bestätigen“ ausschließlich
an der Zusicherung `targetId im WARN-Freitext` rot. Das JUnit-XML führt einen Fehler bei drei Fällen.
Der fokussierte Make-Aufruf endete mit Exit 2. Die Berichte liegen unter
`.harness/state/runs/slice-336/verifikation-v1-mutation/` <!-- d-check:ignore (Laufbelege im Arbeitsbaum) -->.

Auf `2ba7db649` endeten `make coverage-check`, `make spec-abdeckung`, `make contract-test` und
`make docs-check-host` mit Exit 0. Die Matrix führt 1.902 Fälle mit Kennung und meldet 0 Formbefunde.
Der Vertragsbericht meldet 558 Fälle `PASS`. `blf-engine` erreicht 94,2 % Zeilen (3.016 von 3.201)
und 81,3 % Zweige (2.103 von 2.584) bei 90 % Zeilenuntergrenze.

Auf `dab56eb73` endete `make integration-test` mit Exit 0. Archiv-PostgreSQL, Persistenz-PostgreSQL und Keycloak
liefen erneut mit `PASS`. Die Generator-Einheit für Persistenz lief als Stichprobe. Das Target übernahm den gültigen
Generator-Stempel für das Archiv. Die Laufbelege liegen unter
`.harness/state/runs/slice-336/` <!-- d-check:ignore (Laufbelege im Arbeitsbaum) -->.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
und slice-346 liegen auf `main` in `done/`, und
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ist `Accepted`. Nach
[Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten) ist der Platz für den seriellen Modul-Slice frei und
kein aktiver Slice aus `wave-004-kern` ändert die Komponente (slice-296, slice-297). Maßstab sind die §3-Dateitabellen
der aktiven Pläne auf `main`. Die WIP-Ausnahme gilt für die Nachtag-Slices slice-426 und slice-429. Ihre
Testdateien liegen in den Integrationsquellen von Persistenz, Archiv und Keycloak-Connector beziehungsweise
in den Durchstichquellen der Referenzanwendung. Die gemeinsame Spec-Matrix entsteht für die Closure auf dem
kombinierten Stand.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fälle eines Liefer-Punkts brauchen eine Naht im Hauptcode,
  die über Sichtbarkeit oder Konstruktor hinausgeht, oder der Gegenstand passt nicht in einen Lauf; dann teilt der
  Planner ihn nach den Klassen aus §3, und ein vorgelagerter Slice trägt einen Umbau.
- `in-progress` → `open` (blockiert): Ein Slice aus `wave-004-kern`, der dieselbe Komponente ändert, geht nach
  `in-progress/`; dieser Slice wartet auf dessen Closure, weil seine Fälle sonst einen Stand prüfen, der gerade
  wechselt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, `make coverage-check` bestätigt die für `blf-engine`
geltende Untergrenze gemäß §2 und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Fixture kann einen Pflichtzustand an der Transaktions- oder Lifecycle-Grenze nicht herstellen. Die
  Satztabelle hält Aufbau und Träger der Probe fest. **Ausgang: eingetreten.** F-1 und F-4 fanden
  unzulässige Vorzustände. Die Nachschau bestätigt getrennte Kennungen und vollständige Hüllen.
- Zeigt ein Fall eine Vertragsabweichung, führt §7 den Befund und seinen Träger auf.
  **Ausgang: eingetreten.** §7 verankert die Hülle beim Produktversand aus Slice 145.
- `OutboxEventWriter` setzt derzeit kein `schemaVersion` auf `ObjectChanged.v2` (`SPEC-465` Nr. 1).
  Die [Anschlussbedingungen der Kernwelle](../wave-004-kern.md#anschlussbedingungen-aus-der-roadmap) führen den Befund
  aus `slice-145`. Der Trigger ist der Start des Slice zur Bindung des `EventWriter` an die Typregistratur.
  **Ausgang: weiter offen.** Die Empfangs-Fixture verwendet die registrierte Snapshot-Version
  und beobachtet separat die festgeschriebene Objektänderung mit ihrem offenen Eintrag.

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

### Ergebnis und unabhängige Prüfung

- **Lieferung:** Vier Unit-Testklassen und die Empfangs-Fixture in `blf-testing` belegen Rollenbindung, Aufnahme,
  Prüfung der Nachricht, Quittung, Fehlersignale und die atomare Übernahme der Neuberechnungsursache. Nach der
  Review-Nacharbeit bestanden je 21 Broker-Fälle auf JDK 21 und 25. Die Nachweise stehen in §3.
- **Mutationsbelege:** Die Erstprüfung beobachtete 87 verschiedene rote Proben. Die Review-Nacharbeit belegt
  13 gezielte rote Nachläufe auf `9cbaf411c`, darunter Wiederholungen von Proben der Erstprüfung. Die zusätzliche
  WARN-Gegenprobe auf `87587c296` wurde am isoliert übernommenen `payload.targetId` im Freitext rot. Das JUnit-XML
  führt genau einen Fehler bei drei Fällen, der fokussierte Make-Aufruf meldet Exit 2.
- **Rollenbelege:** [Review](../../../reviews/2026-12-14-slice-336-review.md),
  [Nachschau](../../../reviews/2026-12-14-slice-336-review-nachschau.md) und
  [Erstverifikation](../../../reviews/2026-12-14-slice-336-verifikation.md) sind in `049ae5892` übernommen.
  Die Nachschau bestätigt F-1 bis F-5. Die Erstverifikation bestätigt den technischen Stand `f41a772de` mit V-1
  zum Freitext-Orakel. Die Korrektur und ihr roter Nachweis stehen in §3.
- **Nachverifikation:** Der [Bericht](../../../reviews/2026-12-14-slice-336-nachverifikation.md) bestätigt auf
  `8b694db75` das Freitext-Orakel und die rote Nutzlast-Gegenprobe. V-1 ist geschlossen.

### Schnitt und Sensorbelege

- **Schnittbeleg:** `dc37976f9` ist der Startstand. Der Merge `09a47519d` bindet `565b9e0c4` ein, sodass
  `git diff --stat 565b9e0c4 8b694db75` den isolierten Lieferdiff mit 27 Dateien zeigt. Der Code-Diff liegt in fünf
  Dateien unter `blf-testing/src/test`. Dazu kommen Plan, Spec-Matrix, Sensorindex, Test-Sensor, drei
  Integrationsstempel sowie Unit-Stempel und deren Coverage-Messdateien. Der Reportimport in `049ae5892` ergänzt
  drei Dateien. Die Closure mit Nachverifikation und Register ist im endgültigen Vergleich
  `git diff --stat 195e5c878 28cffeb21` enthalten (33 Dateien).
- **Gemeinsame Läufe:** Die Erstverifikation bestätigt für `f41a772de` das Vollgate und gültige Integrations- und
  Generator-Stempel. Die Wiederholung nach V-1 ergibt auf `2ba7db649` 1.902 getaggte Fälle, 0 Formbefunde und 558
  Vertragsfälle `PASS`. `blf-engine` erreicht 94,2 % Zeilen (3.016 von 3.201) und 81,3 % Zweige (2.103 von 2.584)
  bei 90 % Zeilenuntergrenze. `make integration-test` endet auf `dab56eb73` mit Exit 0. Die drei Integrations- und
  zwei Generator-Einheiten sind gültig. Die beobachteten Integrationsstempel liegen in `8b694db75`.
- **Hauptzweig-Gates:** `make -j2 gates` auf `main` bei `28cffeb21` Exit 0 nach 319 s einschließlich
  Stempelprüfung und der Coverage von 94,2 % Zeilen und 81,3 % Zweigen bei 90 % Zeilenuntergrenze.
  `make spec-abdeckung` auf `1cc714f21` nach dem Hauptzweig-Merge ist grün; die Matrix blieb bytegleich.
  Der Hauptzweig-Nachlauf von `565b9e0c4` bis `195e5c878` umfasst allein Planungs- und Review-Dokumente.
  Die beobachteten Integrationsstempel aus `8b694db75` sind auf dem gemeinsamen Stand gültig.
- **E2E:** Der Pfadabgleich für den Lieferdiff ergibt nach `SPEC-542` Anm. 10 Nr. 7 keinen Auslöser. Die
  Slice-Closure kommt damit ohne E2E-Lauf aus.

### Steering Loop und offene Produktzusage

- **Steering-Loop-Eintrag:** Positiv-Fixtures für bereits geschriebene Broker-Ereignisse übernehmen die
  Invarianten des schreibenden Pfads. Die Broker-Fälle verwenden installationsweit eindeutige Objektkennungen und
  vollständige, typgerechte Hüllen. Das Log-Orakel prüft einen einzelnen vorhandenen Payload-Wert im WARN-Freitext
  als eigene Grenze. Die Gegenprobe behält Stufe, Häufigkeit und strukturierte Felder bei.
- **Beobachtungs-Register:**
  [Herstellbarkeit der Fixtures](../observations/BEO-ALL/pflichtfall-aufbau-nicht-herstellbar/evidence/slice-336.md)
  und [Gegenprobe zum WARN-Orakel](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-336.md).
- **Produktbefund:** `OutboxEventWriter` setzt für `ObjectChanged.v2` die Snapshot-Version nach `SPEC-465` Nr. 1
  noch nicht. Der Befund aus `slice-145` steht in den
  [Anschlussbedingungen der Kernwelle](../wave-004-kern.md#anschlussbedingungen-aus-der-roadmap) §4. Der Trigger
  ist der Start des Slice zur Bindung des `EventWriter` an die Typregistratur.
- **Drei Paarungen:** Die Wellen-Closure prüft Anker, Folge-Slice und Register.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`). Der Slice berührt Testquellen und
ihre Sensorbindung sowie bei Anhebung die Untergrenze in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** Im Stand von slice-346 sind für diesen Slice
`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`, `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`,
`BEO-ALL/tragende-stelle-ohne-fall` und `BEO-ALL/dod-verlangt-mehr-als-die-spezifikation` einschlägig.
§2 und §3 binden die Fallaufbauten, geprüften Aussagen, Mutationsproben und Bedingungen für E2E-Läufe.
Bei synchronisierten Testabläufen gilt auch `BEO-ALL/testdouble-beendet-seine-faeden-nicht`.

Alle berührten Sub-Areas GF.

# Slice slice-337: Prozesskern belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0021](../../adr/0021-workflow-engine.md) Nr. 1 bis 5 ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ·
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 2 b).

**Berührte Spec-Stellen:** [LH-FA-04.a](../../../../spec/specification.md#lh-fa-04a--prozessausführung) · `SPEC-454` ·
`SPEC-457` Nr. 1 und 2 · `SPEC-491` · `SPEC-124` · `SPEC-288` (Seitengrenzen) ·
`SPEC-486` (Hintergrundarbeit) · `SPEC-539` (Untergrenzen) · `SPEC-542` Anm. 10 (Stufen und Auslöser).

**Verantwortlich:** Codex (Implementer, Zweig `slice-337-umsetzung`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Unit-Fälle belegen Zuteilung, Fortsetzung und Abfragen der Prozessinstanzen in `blf-process` sowie die
schreibfreie Schrittauswertung am gebundenen Stand in `blf-engine`. Sie ergänzen die Produktnachweise aus
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) an den in §2 benannten Stellen.

**Ist und Ziel:** Die Vorabmessung `make coverage-check` auf `f4a6dcbb2` endete mit Exit 0. `blf-process` erreicht
85,7 % (794 von 926 Zeilen, Untergrenze 65, Hinweis auf 85), `blf-engine` erreicht 94,2 % (3016 von 3201 Zeilen,
Untergrenze 90, kein Anhebungshinweis). Die Startmessung steht in §3. `blf-process` hält das Zeilenziel von 80 %,
`blf-engine` die nach [slice-336](../done/slice-336-nachrichteneingang-der-engine-belegen.md) geltende Untergrenze 90.
Die Untergrenzen folgen je Modul der Sperrklinke des Closure-Laufs. Die Fälle tragen die fachlichen Orakel, die
auch bei bereits erreichter Zeilenabdeckung ausstehen.
Gemessen wird allein `make test` nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) aus
[slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Unit-Fälle im Quellsatz `test` prüfen den gebundenen Core-Vertrag und gemessene Zeilen aus `make test`.
  `make durchstich-abdeckung` liefert die ergänzende Diagnose. Der tatsächliche Prozessabbruch vor oder nach Commit
  mit Wiederzustellung nach
  [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) und die vollständige
  Wirkungskette nach [LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen)
  brauchen die Integrations- beziehungsweise E2E-Orakel. Die fehlenden Orakel zu `E2E-004` und `E2E-005` führt
  [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md).
- Kein Produktionscode außer zwingend nötigen Testnähten — §3 nennt jede Naht mit Grund vor dem Code; eine Naht über
  Sichtbarkeit oder Konstruktor hinaus ist eine Plan-Änderung und geht zurück zur Zerlegung.
- Broker-Eingang, Hüllenprüfung und Quittung trägt
  [slice-336](../done/slice-336-nachrichteneingang-der-engine-belegen.md).
  Hier gehören Start, Lease, Weckauftrag und Wirkung des Prozesskerns zu den Orakeln. Die Kernport-Szenarien
  `REG-E2E-018`, `SEC-95`, `E2E-040` und `SEC-93` führt
  [slice-153](../open/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md).
- Deklarierte Ereignisse, Activities und produktive Prozessausdrücke tragen
  [slice-296](../open/slice-296-deklarierte-prozessereignisse-erzeugen.md),
  [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) und
  [slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md). Den Wirksamkeitsbeginn und Abbruch bei
  Paketaktivierung belegt
  [slice-289](../open/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md).
  Kandidatengrundlagen für Prozessbefehle führt
  [slice-057](../open/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md).
  Die [Anschlussbedingungen der Kernwelle](../wave-004-kern.md#anschlussbedingungen-aus-der-roadmap) führen die
  Angleichung von `StepInputs.trace` und `decisionId`. Die Fälle zur Auswertung prüfen bis dahin den gemeinsamen
  Vertrag aus `SPEC-457` Nr. 1 und 2: Standbindung, `matched`, benannte Befehlsfelder und Fehler am Auswertungsport.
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

- [x] Zuteilung und Kern. `ProcessKernel` und `ProcessWorker` haben Fälle zur fälligen Übernahme, Fortsetzung aus
      dem gespeicherten Stand und Wiederholung offener Adapteraufrufe (`SPEC-124`, `SPEC-454`, `SPEC-486`).
      Die Werte und Portaufrufe in den Fällen beobachten die Entscheidungen von `ProcessDispatch` und
      `ProcessClaimPlanner` über den öffentlich gebundenen Kern.
- [x] Abfragen. Fälle durch `ProcessInstanceQueryPort` prüfen Mandanten- und Objektlesegrenzen, Ergebnisform,
      Filter und Seiten mit Cursor (`SPEC-491`, `SPEC-124`, `SPEC-288`).
- [x] Schrittauswertung. Fälle zu `ProcessStepEvaluation` in `blf-engine` beobachten die schreibfreie Bindung an
      Paket, Version, Digest, Definition und auslösendes Objekt sowie die Rückgabewerte und Fehler der im
      Gegenstand gebundenen Schritte (`SPEC-457` Nr. 1 und 2).
- [x] Untergrenze: `blf-process` hält mindestens 80 % Zeilen, `blf-engine` mindestens seine geltenden 90 %.
      Meldet `make coverage-check` auf dem Closure-Stand für eines der beiden Module eine höhere Untergrenze nach
      [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7, zieht der Lauf
      `SPEC-539` und `tools/repo/coverage/untergrenzen.txt` gleich nach und ergänzt die Spec-Historie. Der letzte
      Lauf meldet für beide Module keinen Anhebungshinweis. Bei einer Spec-Lücke nennt §7 Satz und Träger.
- [x] Vor neuen Fällen liegen in §3 Zustandsmatrix und Satztabelle vor. Die Matrix nennt die zulässigen und
      unzulässigen Eingabestände sowie die Paare an festgelegten Rangfolgen. Die Satztabelle ordnet jedem Satz
      im Gegenstand einen Fall, eine Probe mit Träger oder eine begründete Ausnahme zu. Die Sollausgänge folgen
      aus Spezifikation und Lastenheft.
- [x] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins — und mit einem roten Fall beobachtet, in einem
      eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht
      in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder ist in §7 als Spec-Lücke benannt (Lehre aus
      slice-300).
- [x] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Der Diff zeigt
      Testpfade und Testbindung aus §3, Matrix, Untergrenzen, Laufstempel sowie Plan- und Review-Dokumente.
      Ein Diff an Hauptquellen ist auf begründete Testnähte aus §3 beschränkt.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` ist grün. Nennt `make stempel-check` eine Integrations- oder Generator-Einheit ohne gültigen
      Stempel, fährt der Implementer `make contract-test` und `make integration-test` und committet die entstandenen
      Stempel. Die Verifikation prüft die Stempel auf ihrem Stand
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a), `SPEC-542` Anm. 10 Nr. 4 und 6 a)).
- [x] Die Closure hält in §7 fest, ob der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 berührt. Trifft
      das zu, fährt sie nach dem letzten Hauptzweig-Merge die bestehenden E2E-Targets nacheinander und
      hält je Target Exit und Commit fest
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/testing/blf-testing/src/test/` (`ProcessWorkTest.kt`, `ProcessWorld.kt`, `ProcessDispatchTest.kt`, `ProcessInstanceQueriesTest.kt`, `ProcessStepEvaluationTest.kt`, `EngineWorld.kt`) | neu, update | Gebundene Unit-Fixtures zu Prozesskern, Abfrage und Schrittauswertung nach [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 2 b) |
| `blf/core/blf-process/src/test/` (`ProcessWorkerTest.kt`) | update | Worker ruft je Adapterbindung die zuständige Arbeit auf |
| `harness/README.md` §Sensors, `harness/sensors/test.md` | bei Änderung der Testbindung | Betroffene Sensorzeile und Beschreibung im Commit der neuen Bindung |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | bei Anhebungshinweis | Die Untergrenze je Modul folgt dem Lauf auf dem Closure-Stand; beide Einträge bleiben gleich (Pin in `make docs-check`) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel und Messdateien, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Startmessung.** `make coverage-check` endete auf `1cc204347` mit Exit 0. `blf-process` erreicht 85,7 % der Zeilen
(794/926) und 57,5 % der Zweige (390/678), bei Untergrenze 65 und Hinweis auf 85. `blf-engine` erreicht
94,2 % der Zeilen (3016/3201) und 81,6 % der Zweige (2109/2584), bei Untergrenze 90 ohne Anhebungshinweis.
Der Pfadvergleich gegen `f4a6dcbb2` hält die Prozessklassen und ihre Fallträger im Schnitt der Tabelle.

- Bestandsanker auf `f4a6dcbb2`: `ProcessDispatch`, `ProcessKernel`, `ProcessClaimPlanner`, `ProcessInstanceQueries`
  samt internem `ProcessPageCursor` und `adapter/driving/ProcessWorker` liegen in `blf/core/blf-process/src/main/`,
  `ProcessStepEvaluation` in `blf/core/blf-engine/src/main/`. `ProcessWorkTest` prüft bereits Bereinigung nach einem
  Speicherfehler, Vorrang einer neuerlichen Weckfrist und den Mandantenschnitt des lokalen Laufs.
  `ProcessInstanceQueriesTest` prüft bereits Freigabe der Objektkennung, Fremd- und unbekannte Kennung, Sortierung,
  Filterbindung des Cursors und unveränderte Instanzen. `NumericRecalculationTest` hält den numerischen Fehler des
  Schritts. [slice-444](../open/slice-444-reaktionen-der-typregistrierung-der-schemaabfrage-und-des-snapshot-vergleichs-des-katalogs-festlegen.md)
  führt die offenen Vertragsentscheide zur Mandantenauswahl, zu Bereinigungsfehlern und zur Sperrfolge (Nr. 9 bis 11).
  Die neuen Fälle ergänzen die Zellen aus der Satztabelle. Der Startabgleich hält den Umfang je Klasse fest.
- Die Kernfälle laufen über `BackgroundWorkPort.runDue` (`PROCESS_STEP`, `PROCESS_WAKE`) oder
  `ProcessStepPort.advance`. Sie unterscheiden Mandant und Instanzzustand, Fälligkeit und gültige Lease, erneute
  Übernahme sowie `wake` und `cancel` nach dem Commit mit Fehler und Wiederholung. Beim `ProcessWorker` beobachtet
  ein Double von `BackgroundWorkPort` alle regulären Aufrufe bis zum Fadenabschluss nach dem ersten Durchlauf.
- Die Abfragefälle gehen über `ProcessInstanceQueryPort`. Sie beobachten Wirkungslosigkeit und Sicht, die
  Verknüpfung aller drei Filter und die Grenzen von `limit`. Auch ein Cursor aus einer anderen Abfrage darf keine
  Treffer außerhalb des Mandanten oder der verlangten Filter liefern. Form und Bindung des opaken Cursors bleiben
  Teil der Implementierung.
- `StepEvaluation.evaluate` belegt im Testkit den gebundenen Stand und die Digest-Prüfung, das Objekt der
  Definition und das Ergebnis eines gebundenen `EVALUATE_RULE` oder `APPLY_COMMAND`. Die Probe hält beobachtbare
  Schreibfreiheit in der Transaktion des Aufrufers und die fachlich definierten Fehlzustände. Zwei Pakete derselben
  Version liefern unterschiedliche Regelergebnisse. Befehl, Activity und externer Effekt laufen an ihren eigenen
  Trägern aus §1. `make durchstich-abdeckung` zeigt bei Bedarf die
  zusätzlichen Zeilen als Diagnose.
- Erwartungen kommen aus den Kriterien der Anforderungen im Bezug und aus den genannten Spec-Stellen, nicht aus der
  Ausgabe des Ist-Codes. Ein Fall, der nur mit dem Ist grün wird, ist ein Befund, kein Fall.
- Fehlt die Zusage für eine ungedeckte Zeile in der Spezifikation, bekommt sie keinen Fall; §7 nennt die Stelle als
  Spec-Lücke mit Träger. Ein Modul, das so unter dem Ziel bleibt, bleibt dort, bis der Träger entschieden ist.
- Die öffentlichen Ports und die gebundenen Doubles im Testkit tragen die Fälle ohne neue Testnaht
  ([ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 b)). Der direkte `StepEvaluation`-Fall bindet die Auswertung aus `blf-engine` separat vom Prozesskern.
- Einzelproben vor Review: Vergleich an der Fälligkeits- oder Lease-Grenze ändern, die alte Quittung trotz
  neuer Vormerkung übernehmen, einen Abfragefilter oder das Mandantenprädikat auslassen. Die Probe zur
  Auswertung lässt eine Digest-Prüfung weg oder reicht einen abweichenden Feldwert weiter. Jede Änderung
  steht mit dem erwarteten Port- oder Zustandsorakel in der Mutationstabelle.
- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

### Zustände und Satztabelle am Startstand

Die Kernel- und Leseklassen unter `blf/core/blf-process/` und `ProcessStepEvaluation` unter `blf-engine`
entsprechen in `277d14df1` dem Bestandsanker. `ProcessKernelTest` reicht bis an die in §6 genannte
Klassengrenze. Seine bestehenden Fälle zur abgelaufenen Übernahme, zur adressierten Instanz, zur Ereignisfrist
und zur Befehlswiederholung bleiben an ihrem Ort. `ProcessWorkerTest` hat zwei Fälle mit Bereinigungsfehler.
`ProcessWorkTest` und `ProcessInstanceQueriesTest` behalten die vorhandenen Zustandsproben.

| Stelle | Eingaben und Sollausgang | Probe, Träger oder begründete Grenze |
|---|---|---|
| `SPEC-454` Nr. 3 a), b) und d), `SPEC-124` Status und zuletzt festgeschriebener Schritt | Laufende aktive Instanz mit Fälligkeit vor, auf und nach der Grenze. Mit gültiger Lease wartet der frühe Aufruf und der Satz bleibt gleich. Am Ablauf nimmt der Kern den gespeicherten Schritt erneut auf. Unbekannte oder beendete Instanz meldet `DONE`. | `ProcessWorkTest`: Uhr und gespeicherter Satz an der Lease-Grenze, frische Kernbindung auf demselben Speicher und wiederholter Aufruf nach dem Commit. Gelöschter oder ruhender Mandant verbleibt beim vorhandenen Test bzw. Mandantenvertrag. |
| `SPEC-454` Nr. 3 c), e) und Nr. 7, `SPEC-124` Versuche und Timeout | Ein Aufruf führt höchstens einen Schritt. Er hält die Übernahme fest, nach einem erfolgreichen Schritt stehen der nächste Schritt und sein Ergebnis im Satz. Eine erschöpfte Policy endet mit `FAILED`. | `ProcessWorkTest`: gespeicherter Schritt vor Wiederanlauf, ein Handleraufruf nach erneuter Kernbindung, Übernahme einer abgelaufenen Lease und Versuchslimit. Die vorhandenen Replay-Fälle in `ProcessKernelTest` prüfen das Befehlsjournal. Branch-Kandidaten, Aktivierung und echter Prozessabbruch bleiben bei §1. |
| `SPEC-454` Nr. 4 und `SPEC-486` Nr. 1 | Fälliger Wake oder Cancel erreicht den Adapter mit der bei Übernahme gespeicherten Referenz. Ein Fehler lässt die Vormerkung bis zur nächsten Fälligkeit bestehen; Erfolg räumt sie. Wechseln Vormerkung oder Aufrufversion, lässt eine alte Quittung den neuen Auftrag bestehen. | `ProcessDispatchTest`: zustandserhaltendes Adapter-Double des Vertragskits mit jeweils beobachteten Wake- und Cancel-Referenzen sowie Satzständen vor Adapteraufruf und nach Quittung. Generation und Versuch werden getrennt geprüft. Cancel folgt auf den im Test festgeschriebenen Abbruch; die Abbruchentscheidung führt Slice 289. |
| `SPEC-486` Nr. 1 a), b), Nr. 2 und Nr. 3, `SPEC-454` Nr. 7 | Aktive Mandanten und lokale Fälligkeit. Leere Arbeit meldet 0 und `more = false`; eine noch fällige Einheit hinter der Gruppe hält `more = true`. Ein Worker wählt `PROCESS_STEP` bzw. `PROCESS_WAKE` mit `ALL_TENANTS`. Ein unzulässiger Geltungsraum meldet Validierungsfehler. | `ProcessWorkTest` prüft Gruppe und Geltungsraum, der bestehende Fall Mandantenschnitt. Der Nominalfall in `ProcessWorkerTest` prüft die exakte Aufrufliste am Ende des Fadens. Die vorhandenen Fälle mit Bereinigungsfehler prüfen die Fortsetzung. Reihenfolge bei Mandantenauswahl und Bereinigungsfehler führt Slice 444 Nr. 9 bis 11. |
| `SPEC-491` Nr. 1 und 2 | Erlaubtes `process.read` im eigenen Mandanten, Objekt lesbar oder verweigert, fehlendes Objekt. Unbekannte und fremde Kennung ergeben `ACCESS_DENIED`. Die Ansicht enthält Zustandsfelder und keine internen Ergebnisse oder Urheber. | `ProcessInstanceQueriesTest`: erwartetes `ProcessInstanceView` mit typisierten Zeitfeldern, getrennte Objektentscheidung und unveränderte gespeicherte Sätze. Die vorhandene Probe hält die Ablehnung der Prozesslesesicht und die fremde/fehlende Kennung. |
| `SPEC-491` Nr. 3 und `SPEC-288` | Fehlender Filteranteil, alle drei Angaben passen, je eine passt nicht. Leere Seite, volle Seite, nächster Cursor, letzte Seite, lückenlose Reihenfolge. `limit` fehlt, 0, 1, 1000 und 1001. | `ProcessInstanceQueriesTest`: eine Gegenzeile je Attribut, der Fehlzustand nach Ablauf des tatsächlichen Warteschritts, sortierte Seiten mit ausschließlich den erwarteten IDs. Unveränderte Prozesssätze, unveränderte Audit-Kette und derselbe gespeicherte Rechtezähler wie vor der Liste; opaker Cursor aus dem Port. |
| `SPEC-491` Nr. 4 und `SPEC-300` Nr. 3 | Initialisierung fehlt, Mandant fehlt/ungültig, Prozessrecht fehlt, Limit ungültig, Datenhaltung nicht verfügbar. Ein Fehler der Objektleseentscheidung mit Ausnahme von `ACCESS_DENIED` ist ein Fehler der Anfrage. | `ProcessInstanceQueriesTest`: eigenständige Inputs je Fehler, technische Ablehnung bleibt Fehler. Der Katalog der übrigen Policy-Fehler liegt an der Policy-Bindung. E2E-040 und SEC-93 führt Slice 153 gemäß §1. |
| `SPEC-457` Nr. 1, `SPEC-124` gebundener Stand, `SPEC-462` Nr. 2 c) und Nr. 4 | Gebundenes Paket, Version und Definition trotz einer anderen aktiven Version und eines weiteren Pakets derselben Version. Freigegebene und nicht erfüllte Regel, verschiedene typisierte Befehlsfeldwerte. Auslösendes Objekt wird in der Aufrufertransaktion gelesen, ohne Objektschreibzugriff. | `ProcessStepEvaluationTest`: zwei Paketkennungen derselben Version mit entgegengesetzten Regelergebnissen, eine weitere Version, zwei Definitionen mit unterschiedlichen Befehlswerten und beobachteter Objektleseaufruf. Die Änderung der Schreibmenge wird je Aufruf geprüft, auch auf Fehlerpfaden. Trace-Form und Activity-Parameter tragen die Anschlussbedingungen der Kernwelle und Slice 297. |
| `SPEC-457` Nr. 2 | Fehlende Standversion, abweichender Digest, fehlendes Objekt oder fehlender Befehlswert. Offen bleibt die Produktbindung weiterer Auswertungsgrenzen. | `ProcessStepEvaluationTest`: Fehlercode vor Schreibwirkung für jede dieser Varianten. Der vorhandene `NumericRecalculationTest` belegt den numerischen `EVALUATION_ERROR`. Produktive Ausdrucks- und Activity-Wege führen Slice 312 und 297. |

Der lokale Wiederanlauf in `ProcessWorkTest` belegt den gespeicherten Schritt, die einmalige Handlerwirkung und den
festgeschriebenen Endzustand. `ProcessKernelTest` prüft in den Fällen „END_ASSIGNMENT wiederholt unter SHARED und
entfernt die Aufzeichnung im Abschlusscommit“ und „ASSIGN_ROLE wiederholt ohne zweiten Handler und entfernt die
Aufzeichnung im Abschlusscommit“ den Inhalt des Befehlsjournals vor der Wiederholung, nach Wiederholung und nach
dem Abschluss. Ein realer Abbruch vor oder nach Commit,
Wiederzustellung und die vollständige Wirkungskette führen die in §1 genannten Nachweise. Die Grenzen der
Aktivierung, der Freigabe und ungültiger Definitionen liegen im Aktivierungs- und Katalogpfad; Aufbewahrung,
Nachrichtenechtheit, Quittung und Broker-Replikation liegen in den Messaging-Nachweisen. Die Payload-Prüfung
produktiver Prozessergebnisse folgt den Kompositionsfällen aus §1. Der Slice ändert keine dieser Bindungen.

Gelesen wurden zusätzlich `SPEC-166` für die Wartezeit des Adapteraufrufs, `SPEC-300` Nr. 3 für den
Mandantenkontext und `SPEC-462` Nr. 2 c), Nr. 4 und Nr. 7 für Objektlesung, Befehlsfelder und Frist.

Der Satzspeicher der Prozesssicht übernimmt die deklarierte Tabelle mit eindeutigem Mandanten-, Definitions- und
Trigger-Schlüssel. Die Folgeninstanz und ihr neukodierter Startschlüssel gehören zur Anlage von
[slice-057](../open/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md). Der erste Unit-Lauf wies das Feld
`start_key` im bisherigen Schemaaufbau ab. Für die Schrittauswertung lädt `PackageCatalog` die deklarierten
Befehlsfelder über seinen Aufrufer. Der erste Lauf wies das Testpaket ohne dessen Befehlsdeklaration ab.

### Geplante Einzelproben

- Fälligkeit an der Gleichheit ausschließen, Lease im frühen Aufruf übergehen, nächsten gespeicherten Schritt
  wieder auf den ersten setzen, Versuchslimit um einen Versuch erhöhen und Gruppenrest verwerfen.
- Erfolgreichen Adapteraufruf nicht räumen, den Backoff auf sofort setzen oder Generation und Versuch
  einzeln aus dem erwarteten Quittungsstand streichen.
- Worker-Bindung je Modus vertauschen, jeden der drei unabhängigen Listenfilter auslassen, die Seitengrenze
  und den fehlenden Folgekursor an voller letzter Seite um eins verschieben. Sicht und Geltungsbereich
  bleiben am öffentlichen Port in regulären Fällen beobachtbar.
- Die gebundene Version durch die aktive ersetzen, die Digest-Prüfung übergehen, eine falsche Definition
  wählen oder einen tatsächlich ausgewerteten Feldwert durch einen konstanten Wert ersetzen.

### Beobachtete Gegenproben

Jede Zeile steht für einen isolierten `make test`-Lauf mit genau einem Eingriff in die bezeichnete Hauptquelle.
Die Prozesskern- und Adapteraufrufproben liefen auf `338387809`, die beiden genauen Fälligkeitsgrenzen und die
Worker- und Auswertungsproben auf `176e77085`. Die Instanzsicht lief auf `eace2d723`. Die vier Gegenproben aus dem
Review zu zusätzlichem `PROCESS_STEP`, übergangenem Cancel-Retry und beiden Schreibvarianten liefen auf `f14e9f5d`.
Die beiden Gegenproben aus der Verifikation zu Paketkennung und Rechtezähler liefen auf `56ef5ced5`.
Auf JDK 21 und JDK 25 meldete JUnit den jeweils genannten Fall als fehlgeschlagen. Jeder Make-Aufruf endete mit
Exit 2. Die Patches, Einzellaufprotokolle und geprüften JUnit-Berichte liegen im Arbeitsbaum unter
`.harness/state/runs/slice-337/mutationen/` <!-- d-check:ignore (Laufbelege im Arbeitsbaum) -->.

| Stelle | Einzelner Eingriff | Roter Fall auf beiden JDKs |
|---|---|---|
| Prozesskern (`ProcessKernel`) | Indexgrenze `next_run_at <= now` exklusiv machen | `ProcessWorkTest` „Hintergrundlauf meldet fällige Instanzen hinter der Gruppe“ |
| Prozesskern (`ProcessKernel`) | Vorfälligkeit in `advance` übergehen | `ProcessWorkTest` „gueltige Lease wartet und ihr Ablauf gibt den begonnenen Schritt frei“ |
| Prozesskern (`ProcessKernel`) | An `next_run_at == now` in `advance` noch warten | `ProcessWorkTest` „gueltige Lease wartet und ihr Ablauf gibt den begonnenen Schritt frei“ |
| Übernahme (`ProcessClaimPlanner`) | Erschöpfung nach einem weiteren Versuch melden | `ProcessWorkTest` „abgelaufener letzter Versuch scheitert am gespeicherten Schritt“ |
| Prozesskern (`ProcessKernel`) | Nach der Festschreibung den bisherigen Schritt speichern | `ProcessWorkTest` „neuer Kern setzt gespeicherten Schritt fort und Wiederholung wirkt einmal“ |
| Prozesskern (`ProcessKernel`) | `more` trotz Folgeseite auf `false` setzen | `ProcessWorkTest` „Hintergrundlauf meldet fällige Instanzen hinter der Gruppe“ |
| Adapteraufruf (`ProcessDispatch`) | Wiederholung unmittelbar statt nach Backoff vormerken | `ProcessDispatchTest` „wake sieht die festgeschriebene Übernahme und wartet nach Fehler bis zum Backoff“ |
| Adapteraufruf (`ProcessDispatch`) | Fälligen Auftrag bei Zeitgleichheit noch zurückstellen | `ProcessDispatchTest` „wake sieht die festgeschriebene Übernahme und wartet nach Fehler bis zum Backoff“ |
| Adapteraufruf (`ProcessDispatch`) | Erfolgreiche Quittung lässt `execution_pending` stehen | `ProcessDispatchTest` „wake sieht die festgeschriebene Übernahme und wartet nach Fehler bis zum Backoff“ |
| Adapteraufruf (`ProcessDispatch`) | Generation aus dem Quittungsvergleich entfernen | `ProcessDispatchTest` „alte Wake Quittung lässt einen späteren Cancel mit gleicher Versuchszahl offen“ |
| Adapteraufruf (`ProcessDispatch`) | Versuch aus dem Quittungsvergleich entfernen | `ProcessDispatchTest` „frühere Wake Quittung lässt erneuten Versuch derselben Vormerkung offen“ |
| Hintergrundfaden (`ProcessWorker`) | `PROCESS_STEP` und `PROCESS_WAKE` vertauschen | `ProcessWorkerTest` „Worker waehlt Arbeit fuer beide Adapterbindungen“ |
| Instanzsicht (`ProcessInstanceQueries`) | Statusfilter auslassen | `ProcessInstanceQueriesTest` „jeder Filter schließt seine eigene Gegenzeile vor der Seitengrenze aus“ |
| Instanzsicht (`ProcessInstanceQueries`) | Definitionsfilter auslassen | `ProcessInstanceQueriesTest` „jeder Filter schließt seine eigene Gegenzeile vor der Seitengrenze aus“ |
| Instanzsicht (`ProcessInstanceQueries`) | Korrelationsfilter auslassen | `ProcessInstanceQueriesTest` „jeder Filter schließt seine eigene Gegenzeile vor der Seitengrenze aus“ |
| Instanzsicht (`ProcessInstanceQueries`) | Eine Zeile über die Seitengröße aufnehmen | `ProcessInstanceQueriesTest` „jeder Filter schließt seine eigene Gegenzeile vor der Seitengrenze aus“ |
| Instanzsicht (`ProcessInstanceQueries`) | Folgeabfrage an der letzten Zeile der Vorseite einschließen | `ProcessInstanceQueriesTest` „jeder Filter schließt seine eigene Gegenzeile vor der Seitengrenze aus“ |
| Instanzsicht (`ProcessInstanceQueries`) | Standard von 100 auf 101 erhöhen | `ProcessInstanceQueriesTest` „Listenstandard schneidet bei hundert und die erlaubte Obergrenze ist tausend“ |
| Instanzsicht (`ProcessInstanceQueries`) | Mindestwert von 1 auf 0 senken | `ProcessInstanceQueriesTest` „Listenstandard schneidet bei hundert und die erlaubte Obergrenze ist tausend“ |
| Instanzsicht (`ProcessInstanceQueries`) | Höchstwert von 1000 auf 1001 erhöhen | `ProcessInstanceQueriesTest` „Listenstandard schneidet bei hundert und die erlaubte Obergrenze ist tausend“ |
| Instanzsicht (`ProcessInstanceQueries`) | Höchstwert von 1000 auf 999 senken | `ProcessInstanceQueriesTest` „Listenstandard schneidet bei hundert und die erlaubte Obergrenze ist tausend“ |
| Schrittauswertung (`ProcessStepEvaluation`) | Aktive Version 2 statt der gebundenen Version lesen | `ProcessStepEvaluationTest` „fehlende gebundene Version und abweichender Digest melden verschiedene Fehler“ |
| Schrittauswertung (`ProcessStepEvaluation`) | Nur auf leeren Digest prüfen | `ProcessStepEvaluationTest` „fehlende gebundene Version und abweichender Digest melden verschiedene Fehler“ |
| Schrittauswertung (`ProcessStepEvaluation`) | Erste statt der benannten Definition auswählen | `ProcessStepEvaluationTest` „Befehlsfelder folgen der genannten Definition und dem tatsächlich gelesenen Objekt“ |
| Schrittauswertung (`ProcessStepEvaluation`) | Die Identitätskennung aus den Befehlsfeldern entfernen | `ProcessStepEvaluationTest` „Befehlsfelder folgen der genannten Definition und dem tatsächlich gelesenen Objekt“ |
| Hintergrundfaden (`ProcessWorker`) | Nach `PROCESS_WAKE` zusätzlich `PROCESS_STEP` anfordern | `ProcessWorkerTest` „Worker waehlt Arbeit fuer beide Adapterbindungen“ |
| Adapteraufruf (`ProcessDispatch`) | Bei wiederholtem `CANCEL` ohne Adapteraufruf quittieren | `ProcessDispatchTest` „alte Wake Quittung lässt einen späteren Cancel mit gleicher Versuchszahl offen“ |
| Schrittauswertung (`ProcessStepEvaluation`) | Objektwerte unter derselben Versionsnummer überschreiben | `ProcessStepEvaluationTest` „Regel verwendet den gebundenen Stand und den Objektzustand des Aufrufers“ |
| Schrittauswertung (`ProcessStepEvaluation`) | Ein Objekt unter einer neuen Kennung anlegen | `ProcessStepEvaluationTest` „Regel verwendet den gebundenen Stand und den Objektzustand des Aufrufers“ |
| Schrittauswertung (`ProcessStepEvaluation`) | Ein festes Paket bei unveränderter Version laden | `ProcessStepEvaluationTest` „Regel verwendet den gebundenen Stand und den Objektzustand des Aufrufers“ |
| Instanzsicht (`ProcessInstanceQueries`) | Bei der Liste den Rechtezähler statt der geteilten Lesesperre erhöhen | `ProcessInstanceQueriesTest` „jeder Filter schließt seine eigene Gegenzeile vor der Seitengrenze aus“ |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`, und seine Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ist `Accepted`;
[slice-336](../done/slice-336-nachrichteneingang-der-engine-belegen.md) liegt in `done/`. Der Modul-WIP-Platz nach
[Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei. Keiner aus `wave-004-kern`, der dieselbe Komponente
ändert (slice-057, slice-061, slice-153, slice-289, slice-296, slice-297, slice-312), liegt in `in-progress/`. Die
Datei-Tabelle und die Startmessung in §3 werden vor dem Start am dann gültigen Hauptzweig abgeglichen.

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

Die DoD ist erfüllt, `make gates` ist auf `main` grün, `make coverage-check` meldet für `blf-process` mindestens 80 %
der Zeilen oder §7 nennt die Spec-Lücke, die es verhindert, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- **Abdeckungsziel:** Die am Prozessport belegbaren Zusagen reichen für das Zeilenziel.
  **Ausgang: entfallen.** Die Messung auf dem gemeinsamen Stand ergibt 87,7 %.
- **Abweichung an der Schema-Bindung:** Der erste Aufbau wies `start_key` am bestehenden Instanzschema ab.
  **Ausgang: eingetreten.** Die Unit-Fälle zur Lesesicht nutzen den vorhandenen Mandanten-, Definitions- und
  Trigger-Schlüssel. Die Folgeninstanz mit neuem Startschlüssel trägt
  [slice-057](../open/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md). Die Angleichung von
  `StepInputs.trace` und `decisionId` trägt die
  [Anschlussbedingung der Kernwelle](../wave-004-kern.md#anschlussbedingungen-aus-der-roadmap).
- Wand `ProcessKernelTest`: ab der Zeile `class` 567 Zeilen, 33 Zeilen Spielraum unter `MAX_LINES_PER_CLASS` (600,
  `SPEC-180`). Ein Fall oder KDoc dort misst den Spielraum vorher; reicht er nicht, ziehen Fälle mit Eintrag in
  `### Fall → Ziel` in eine Klasse desselben Pakets, die Schwelle bleibt. Derselbe Hinweis steht bei
  [slice-444](../open/slice-444-reaktionen-der-typregistrierung-der-schemaabfrage-und-des-snapshot-vergleichs-des-katalogs-festlegen.md)
  (Nr. 9 und Nr. 11).
  **Ausgang: entfallen.** `ProcessKernelTest` ist zwischen Start und integriertem Stand bytegleich. Die
  ergänzten Fälle stehen in den in §3 benannten Testklassen. Der Spielraum für Folgearbeiten ist in Slice 444
  verankert.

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

### Lieferung und unabhängige Prüfung

- **Zuteilung und Kern:** `ProcessWorkTest` prüft die Lease-Grenze, die Fortsetzung ab gespeichertem Schritt,
  Versuchslimit, einmalige Handlerwirkung und fällige Restarbeit. `ProcessDispatchTest` prüft gespeicherte
  Vormerkung, Adapterreferenz bei Wake und Cancel, Generation, Versuch und Quittung. `ProcessWorkerTest`
  vergleicht die vollständige Aufrufliste am beobachteten Fadenende. Die vorhandenen Befehls-Replay-Fälle in
  `ProcessKernelTest` tragen den Nachweis zum Journal.
- **Abfragen:** Die typisierte Prozesssicht belegt Mandantengrenze, gesonderten Objektzugriff, getrennte Filter,
  Cursor und Seitengrenzen. Die Listenprobe vergleicht Prozesssätze, Audit-Kette und Rechtezähler vor und nach
  der Abfrage.
- **Schrittauswertung:** Zwei Pakete gleicher Version liefern am gleichen Objekt unterschiedliche Regelergebnisse.
  Die weiteren Orakel halten Version, Digest, Definition, Objektlesung in der Aufrufertransaktion, typisierte
  Befehlsfelder und Fehlerausgänge. Die Schreibmenge der Aufrufertransaktion wird bei jedem Ausgang verglichen.
- **Rollenbelege:** [Review](../../../reviews/2026-12-15-slice-337-review.md) in `87d4903dd`,
  [Nachschau](../../../reviews/2026-12-15-slice-337-nachreview.md) in `aeb1ad83b` und
  [Verifikation](../../../reviews/2026-12-15-slice-337-verifikation.md) in `34e48920e` sind auf `main`
  eingebunden. F-1 bis F-4, der lokale Zeitrahmen N-1 sowie V-1 und V-2 sind geschlossen. Für F-5 hält die
  Nachschau zwei lokale Python-Textbearbeitungen ohne vorgeschriebenen Scope fest. Eine reine Markdown-
  Bearbeitung der Closure wiederholte den Ablaufbefund. Die fachlichen Sensor- und Stempelbelege stammen
  aus den gekapselten Make-Läufen.
- **Validator:** Für den internen Test-Slice entfällt die Validierung auf End-Nutzer-Wert. Die Doku zur
  geänderten Testbindung steht im Sensor-Index und in der Sensorbeschreibung.

### Schnitt und Laufbelege

- **Schnitt:** `1cc204347` ist der gemessene Startstand und `277d14df1` der Anspruchsstand.
  `git diff --stat 277d14df1 dc242dc37` umfasst den Weg bis zum integrierten Stand und die begleitenden
  Planungsänderungen auf `main`. `git diff --stat 87f4ab5ff dc242dc37` zeigt den Lieferdiff in 40 Dateien.
  Die Quelländerungen liegen in den Unit-Quellsätzen von `blf-process` und `blf-testing`. Dazu gehören Test-Sensor,
  Spec-Matrix, Abdeckungsuntergrenze samt Spec-Historie, Laufstempel sowie Plan und drei Berichte. Hauptquellen
  und Testnähte bleiben unverändert. Die Satztabelle lag in `b54284999` vor den Fällen in `29facdd39`.
- **Fälle und Gegenproben:** Die Umzugsbilanz auf `cd4181895` steigt von 2.434 auf 2.453 Fälle und meldet weder
  eine bilanzpflichtige Änderung noch einen Befund. §3 belegt 31 getrennte rote Gegenproben in den jeweiligen
  Zieltests auf JDK 21 und 25. Die Verifikation ordnet sie ihren committeten Probenständen zu.
- **Vertrag und Matrix:** `make contract-test` ergab 558 bestandene Fälle. Der Verifier erzeugte die Matrix auf
  `cd4181895` bytegleich und beobachtete 1.996 Fälle mit Kennung, 512 Festlegungen ohne Nachweis im Gesamtbestand
  und 0 Formbefunde. Der Stand enthält den letzten Hauptzweig-Merge des Implementers.
- **Integration:** `make integration-test` auf `be5651873` ergab Exit 0 nach 228 s und fünf gültige Einheiten.
  Archiv, Persistenz und Keycloak liefen neu, eine Generator-Einheit als Stichprobe. `5fd5b8884` trägt die drei
  erneuerten Adapterstempel. Der Verifier bestätigte auf `cd4181895` die Integrations- und Generator-Stempel.
- **Abdeckung:** Gegenüber `1cc204347` steigt `blf-process` von 85,7 % (794/926) auf 87,7 % (813/926)
  der Zeilen bei 63,2 % der Zweige. Die Untergrenze steigt von 65 auf 85. `blf-engine` steigt von 94,2 %
  (3016/3201) auf 94,8 % (3037/3201) der Zeilen bei 82,1 % der Zweige. Die Untergrenze liegt bei 90.
  Der Verifier hält beide Messungen auf `cd4181895` ohne Anhebungshinweis fest.
- **Hauptzweig-Gates:** `make gates` auf `dc242dc37` ergab Exit 0 nach 318 s. Der Gate-Inhaltshash
  entspricht dem sauberen Arbeitsbaum. `test-blf-engine-jdk21` und `test-referenzanwendung-jdk21` liefen
  mit `STICHPROBE` als zwei explizite Stichproben gemäß `SPEC-024` Nr. 6 und meldeten PASS.
  Der erste Hauptzweiglauf auf `dc242dc37` ergab Exit 0 nach 322 s. Bei unverändertem Laufstempel streute
  allein die JaCoCo-Messdatei `stempel/test-blf-testing-jdk21.abdeckung`. Der Lauf und die Messabweichung
  sind archiviert. Vor dem Wiederholungslauf wurde die gemessene Datei auf den committeten Stand zurückgesetzt.
  Der Implementer-Lauf auf `cd4181895` ergab Exit 0 nach 316 s bei sauberem Arbeitsbaum und passendem
  Gate-Inhaltshash. Die Streuung der JaCoCo-Stichprobe auf `72ac81768` ist im Nachbericht als Zwischenlauf
  festgehalten.
- **E2E-Kriterium:** Der Pfad- und Inhaltsabgleich zum Lieferdiff ergibt nach `SPEC-542` Anm. 10 Nr. 7 keinen
  Auslöser. Die Wellen-Closure trägt ihre E2E-Pflichtläufe.

### Steering Loop und offene Produktbelege

- **Steering-Loop-Eintrag:** Je zugesagtem Satz verbindet die Testmatrix einen unterscheidbaren Eingang oder
  eine Gegenprobe mit einem eigenen beobachteten Ergebnis. Abwesenheit und Vollständigkeit brauchen die
  gesamte relevante Wirkungsmenge. Der Worker-Fall vergleicht die Aufrufliste bis zum Fadenende, der
  Auswertungsfall die Schreibmenge je Ausgang. Die eigene Paketwahl und der gespeicherte Rechtezähler haben
  getrennte Gegenproben. Bei einem Befund gleicht die Nachrunde auch die übrigen Sätze und Assertions ab.
- **Beobachtungs-Register:**
  [`BEO-ALL/tragende-stelle-ohne-fall`](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-337.md)
  und
  [`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder`](../observations/BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder/evidence/slice-337.md).
- **Produktbelege:** [slice-057](../open/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md) trägt die
  Kandidatenauswertung und Folgeninstanz.
  [slice-289](../open/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md)
  trägt Aktivierung, Wirkbeginn und tatsächlichen Abbruch.
  [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md)
  §3 trägt externe Wirkung, Crash und Wiederzustellung für `E2E-004` und `E2E-005`. Die Mandantenauswahl,
  Bereinigungsfehler und Sperrfolge stehen in
  [slice-444](../open/slice-444-reaktionen-der-typregistrierung-der-schemaabfrage-und-des-snapshot-vergleichs-des-katalogs-festlegen.md)
  Nr. 9 bis 11. Die Trace-Form und die API-Angleichung stehen in den
  [Anschlussbedingungen der Kernwelle](../wave-004-kern.md#anschlussbedingungen-aus-der-roadmap) §4.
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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen und die
Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`,
`BEO-ALL/tragende-stelle-ohne-fall`, `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` und
`BEO-ALL/testdouble-beendet-seine-faeden-nicht` sind einschlägig. §2 und §3 binden zulässige Vorzustände,
Mutationsproben und Tags an das beobachtete Orakel. Der Fall beendet Fäden seines Doubles.

Alle berührten Sub-Areas GF.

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
`SPEC-486` (Hintergrundarbeit) · `SPEC-539` (Untergrenzen).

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

- [ ] Zuteilung und Kern. `ProcessKernel` und `ProcessWorker` haben Fälle zur fälligen Übernahme, Fortsetzung aus
      dem gespeicherten Stand und Wiederholung offener Adapteraufrufe (`SPEC-124`, `SPEC-454`, `SPEC-486`).
      Die Werte und Portaufrufe in den Fällen beobachten die Entscheidungen von `ProcessDispatch` und
      `ProcessClaimPlanner` über den öffentlich gebundenen Kern.
- [ ] Abfragen. Fälle durch `ProcessInstanceQueryPort` prüfen Mandanten- und Objektlesegrenzen, Ergebnisform,
      Filter und Seiten mit Cursor (`SPEC-491`, `SPEC-124`, `SPEC-288`).
- [ ] Schrittauswertung. Fälle zu `ProcessStepEvaluation` in `blf-engine` beobachten die schreibfreie Bindung an
      Paket, Version, Digest, Definition und auslösendes Objekt sowie die Rückgabewerte und Fehler der im
      Gegenstand gebundenen Schritte (`SPEC-457` Nr. 1 und 2).
- [ ] Untergrenze: `blf-process` hält mindestens 80 % Zeilen, `blf-engine` mindestens seine geltenden 90 %.
      Meldet `make coverage-check` auf dem Closure-Stand für eines der beiden Module eine höhere Untergrenze nach
      [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7, zieht der Lauf
      `SPEC-539` und `tools/repo/coverage/untergrenzen.txt` gleich nach und ergänzt die Spec-Historie. Der letzte
      Lauf meldet für beide Module keinen Anhebungshinweis. Bei einer Spec-Lücke nennt §7 Satz und Träger.
- [ ] Vor neuen Fällen liegen in §3 Zustandsmatrix und Satztabelle vor. Die Matrix nennt die zulässigen und
      unzulässigen Eingabestände sowie die Paare an festgelegten Rangfolgen. Die Satztabelle ordnet jedem Satz
      im Gegenstand einen Fall, eine Probe mit Träger oder eine begründete Ausnahme zu. Die Sollausgänge folgen
      aus Spezifikation und Lastenheft.
- [ ] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins — und mit einem roten Fall beobachtet, in einem
      eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht
      in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder ist in §7 als Spec-Lücke benannt (Lehre aus
      slice-300).
- [ ] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Der Diff zeigt
      Testpfade und Testbindung aus §3, Matrix, Untergrenzen, Laufstempel sowie Plan- und Review-Dokumente.
      Ein Diff an Hauptquellen ist auf begründete Testnähte aus §3 beschränkt.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` ist grün. Nennt `make stempel-check` eine Integrations- oder Generator-Einheit ohne gültigen
      Stempel, fährt der Implementer `make contract-test` und `make integration-test` und committet die entstandenen
      Stempel. Die Verifikation prüft die Stempel auf ihrem Stand
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a), `SPEC-542` Anm. 10 Nr. 4 und 6 a)).
- [ ] Die Closure hält in §7 fest, ob der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 berührt. Trifft
      das zu, fährt sie nach dem letzten Hauptzweig-Merge die bestehenden E2E-Targets nacheinander und
      hält je Target Exit und Commit fest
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
| `blf/testing/blf-testing/src/test/` (`ProcessWorkTest.kt`, `ProcessInstanceQueriesTest.kt`, passende neue Klassen) | neu, update | Gebundene Unit-Fixtures zu Prozesskern, Abfrage und Schrittauswertung nach [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 2 b) |
| `blf/core/blf-process/src/test/` (`ProcessKernelTest.kt`, `ProcessWorkerTest.kt`) | nur bei begründetem Bedarf | Vorhandene modulinterne Fälle und Hilfen, siehe Klassengrenze in §6 |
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
  ein Double von `BackgroundWorkPort` die gewählte Arbeit über ein begrenztes Beobachtungsfenster.
- Die Abfragefälle gehen über `ProcessInstanceQueryPort`. Sie beobachten Wirkungslosigkeit und Sicht, die
  Verknüpfung aller drei Filter und die Grenzen von `limit`. Auch ein Cursor aus einer anderen Abfrage darf keine
  Treffer außerhalb des Mandanten oder der verlangten Filter liefern. Form und Bindung des opaken Cursors bleiben
  Teil der Implementierung.
- `StepEvaluation.evaluate` belegt im Testkit den gebundenen Stand und die Digest-Prüfung, das Objekt der
  Definition und das Ergebnis eines gebundenen `EVALUATE_RULE` oder `APPLY_COMMAND`. Die Probe hält beobachtbare
  Schreibfreiheit und die fachlich definierten Fehlzustände. Befehl, Activity und externer Effekt laufen an
  ihren eigenen Trägern aus §1. `make durchstich-abdeckung` zeigt bei Bedarf die zusätzlichen Zeilen als Diagnose.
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

- Das Ziel von 80 % ist mit Fällen zu Zusagen der Spezifikation nicht erreichbar, weil ungedeckte Zeilen keine Zusage
  tragen oder nur bei einem Fehler des Werkzeugs laufen.
- Ein Fall zeigt ein Verhalten gegen die Spezifikation; der Befund braucht einen Träger, bevor das Modul das Ziel
  erreichen kann.
- Wand `ProcessKernelTest`: ab der Zeile `class` 567 Zeilen, 33 Zeilen Spielraum unter `MAX_LINES_PER_CLASS` (600,
  `SPEC-180`). Ein Fall oder KDoc dort misst den Spielraum vorher; reicht er nicht, ziehen Fälle mit Eintrag in
  `### Fall → Ziel` in eine Klasse desselben Pakets, die Schwelle bleibt. Derselbe Hinweis steht bei
  [slice-444](../open/slice-444-reaktionen-der-typregistrierung-der-schemaabfrage-und-des-snapshot-vergleichs-des-katalogs-festlegen.md)
  (Nr. 9 und Nr. 11).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen und die
Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`,
`BEO-ALL/tragende-stelle-ohne-fall`, `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` und
`BEO-ALL/testdouble-beendet-seine-faeden-nicht` sind einschlägig. §2 und §3 binden zulässige Vorzustände,
Mutationsproben und Tags an das beobachtete Orakel. Der Fall beendet Fäden seines Doubles.

Alle berührten Sub-Areas GF.

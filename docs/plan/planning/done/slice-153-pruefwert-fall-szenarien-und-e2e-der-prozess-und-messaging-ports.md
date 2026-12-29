# Slice slice-153: Prüfwert-Fall, Szenarien und E2E der Prozess- und Messaging-Ports

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0058](../../adr/0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md).

**Berührte Spec-Stellen:** `SPEC-429` Nr. 11 · `SPEC-454` Nr. 3, 4, 8, 10 und 12 · `SPEC-491` Nr. 1 bis 3 und Nr. 5 ·
`SPEC-299` Nr. 2 · `SPEC-081` · §Bereiche der Vertragskennungen (Zeile `MSG-CT`)

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-153`

**Autor:** Claude Code (Architect). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Fälle und Szenarien, die
[`slice-139`](../done/wave-002-ports/slice-139-prozess-messaging-und-observability-ports.md) als „Benannt statt
gebaut“ führt,
laufen gegen die Umsetzungen des Kerns: der Prüfwert-Fall `MSG-CT-15` (`SPEC-429` Nr. 11 f)) gegen `MessageIntakePort`
aus `blf-engine`, die Szenarien `REG-E2E-018` und `SEC-95` gegen `ProcessStepPort` und `E2E-040` und `SEC-93` gegen
`ProcessInstanceQueryPort` aus `blf-process` (`SPEC-454` Nr. 12 e)).

**Herkunft:** `slice-139`, §3 „Benannt statt gebaut“ und Review F-1 bis F-3. Der Fall und die Szenarien brauchen die
Umsetzungen; der Testkit-Ersatz von `slice-139` ist keine (`SPEC-454` Nr. 12 e)), und kein anderer Slice nennt sie.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Umsetzungen von `MessageIntakePort`, `ProcessStepPort` und `ProcessInstanceQueryPort` selbst — `wave-004-kern`;
  dieser Slice schreibt Fall und Szenarien dagegen und startet erst, wenn sie in `done/` liegen.
- `MSG-CT` und `PRC-CT` gegen Kafka, NATS und Temporal sowie `MSG-E2E-009`, `MSG-E2E-010` und `PRC-E2E-001` —
  `wave-006-adapter`; sie brauchen die Adapter und ihre Testumgebungen.
- Die Angleichung der Typen in `Process.kt` an `SPEC-457` und `SPEC-401` (`StepInputs.trace`, `ProcessDeclarations`,
  `ProcessCommands`) — Zeile `wave-004-kern` der Roadmap, mit Trigger.
- Die Zahlen, Orakel und Typen der Fälle von `slice-139` nach der Festlegung der Spezifikation (`delay`, Untergrenzen,
  `end(result)`, `Registration`) — sie gehören in `slice-139` selbst.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `MSG-CT-15` (`SPEC-429` Nr. 11 f) und i)) steht im Testkit mit den Mitteln des Aufrufers (Umsetzung von
      `MessageIntakePort`, anstehende Verarbeitung unter einer `eventId`), läuft in `blf-testing` (`src/test`) grün
      gegen die Umsetzung aus `blf-engine` und rot gegen eine, die ein verändertes `type` oder Byte in `body` nicht
      abweist; ohne die Mittel führt der Bericht den Fall nicht als bestanden (`SPEC-081`).
- [x] `REG-E2E-018` und `SEC-95` laufen gegen `ProcessStepPort`, `E2E-040` und `SEC-93` gegen
      `ProcessInstanceQueryPort`, je gegen die Umsetzung in `blf-process`, grün; was ein Lauf braucht, das es noch nicht
      gibt, steht im Bericht als Lücke, nicht als bestanden.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-testing` (`main`): `MessagingContract.kt`, `MessagingFixtures.kt` | update | `MSG-CT-15` im Testkit; Mittel des Aufrufers `PendingIntake` an `MessagingSubject`, Weiterleitung des Ersatzes `RecordingIntake` an die Umsetzung; ohne Mittel `ERROR` |
| `blf-testing` (`testFixtures`): `EngineDefect.kt` | update | zwei Verletzungen der Umsetzung: verändertes `type` bzw. Byte in `body` nicht abgewiesen |
| `blf-testing` (`test`): `PendingIntakes.kt` (neu), `MemoryEngineContracts.kt`, `EngineContractsTest.kt`, `EngineContractViolationTest.kt` | neu/update | Lauf von `MSG-CT-15` gegen `BrokerMessageIntake` aus `blf-engine`, Soll-Liste `MSG-CT-01` bis `-15`, rote Läufe der beiden Verletzungen |
| `blf-testing` (`test`): `ProcessStepScenarioTest.kt` (neu), `ProcessWorld.kt` | neu/update | `REG-E2E-018` und `SEC-95` gegen `ProcessKernel` als `ProcessStepPort`; `ProcessWorld` erhält aufgezeichnetes Audit und eine Auswertung, die scheitern kann |
| `blf-testing` (`test`): `ProcessInstanceQueryScenarioTest.kt` (neu) | neu | `E2E-040` und `SEC-93` (Teil des Ports) gegen `ProcessInstanceQueries` |
| `harness/sensors/test.md` | update | Satz zu den Engine-Fällen nennt den Prüfwert-Fall und die Port-Szenarien |
| `docs/plan/planning/open/slice-446-…` | update | Nr. 8 nennt den umbenannten Fall aus `EngineContractsTest` |
| `docs/plan/planning/open/slice-463-…`, `slice-304-…`, `slice-248-…` | update | Träger mit Kennung: gleichzeitige `advance` aus `SEC-95` (463), `SEC-93` mit `schema.read` (304) und mit `recalculation.resume` (248) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `spec/specification.md` §Bereiche der Vertragskennungen, Historie | update | Zeile `MSG-CT` von `01–14` auf `01–15`: `SPEC-429` Nr. 11 g) definiert `MSG-CT-15`, die Bereichstabelle führt ihn nicht, und `make spec-abdeckung` weist die Kennung aus dem Bericht ab (`vertrag-kennung-nicht-definiert`) |

- **Planänderung 2026-12-17** (Implementer): Die Läufe liegen in `blf-testing/src/test`, nicht in
  `blf-engine/src/test` und `blf-process/src/test`. Grund: `MSG-CT-15` ist ein Fall des Testkits und läuft dort,
  wo Testkit und Umsetzung zugleich im Klassenpfad liegen. `.a-check.yml` lässt in den Build-Dateien von
  `blf-engine` und `blf-process` allein Projektkanten auf `blf-api`, `blf-model` (und `blf-rules`) zu;
  `blf-testing` führt `blf-engine` und `blf-process` schon als `testImplementation`, und dort liegen
  `BrokerMessageIntakeTest`, `ProcessWorkTest` und `ProcessInstanceQueriesTest` mit `ProcessWorld` und `SatzWelt`.
  Die Szenarien laufen weiter gegen die Umsetzungen der beiden Module; nur der Ort des Testquelltexts ändert sich.
  Ziel, Liefer-Punkte und Abgrenzung bleiben.

**Gelesen wurden:** `SPEC-429` Nr. 1, 4, 6, 9, 11 a) bis j); `SPEC-454` Nr. 1 bis 4, 7 bis 12 mit e); `SPEC-491`
Nr. 1 bis 5; `SPEC-299` Nr. 2 a) bis d); `SPEC-081` (nicht ausführbare Tests); `SPEC-402` Nr. 3 h); die Zeilen
`REG-E2E-018` (SPEC-466), `SEC-93` und `SEC-95` (SPEC-057), `E2E-040` (SPEC-085), `THR-070`, `THR-073`;
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) (Lastenheft 0.105.1)
mit allen Kriterien, [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)
Boundary und Negative. Gelesener Code: `BrokerMessageIntake.receiveAdmitted`/`verify`,
`ProcessKernel.advance`/`fail`/`backoff`, `ProcessDispatch.run`, `ProcessInstanceQueries`.

**Matrix der Stände und Erwartung je Zelle** (vor dem ersten Fall):

| Port / Kennung | Stand | Erwartung | Stelle |
|---|---|---|---|
| `MSG-CT-15` | anstehende Verarbeitung, Nachricht mit anderem `type` derselben Rolle | `ACKNOWLEDGE`, ein `EVENT_MESSAGE_MISMATCH` mehr, keine Wirkung | `SPEC-429` Nr. 11 f), Nr. 6 |
| `MSG-CT-15` | dieselbe, ein Byte in `body` verändert | wie oben | `SPEC-429` Nr. 11 f) |
| `MSG-CT-15` | danach die unveränderte | `ACKNOWLEDGE`, genau eine Wirkung, kein weiterer Mismatch | `SPEC-429` Nr. 11 f) |
| `MSG-CT-15` | Aufbau ohne Mittel (`pendingIntake == null`) | Fall im Bericht mit `ERROR`, nie `PASS` | `SPEC-429` Nr. 11 i), `SPEC-081` |
| `MSG-CT-15` | Umsetzung nimmt anderes `type` an / verändertes Byte an | Fall `FAIL` | `SPEC-299` Nr. 2 c) |
| `REG-E2E-018`, `SEC-95` | Backoff läuft | `WAIT`, `delay` bis `nextRunAt`; Schritt, Versuche, Urheber, Ergebnisse, Status gleich; kein Audit, kein Befehl | `SPEC-454` Nr. 3 b), d) |
| `REG-E2E-018`, `SEC-95` | Timer läuft | wie oben | `SPEC-454` Nr. 3 b) |
| `REG-E2E-018` | Lease eines anderen Aufrufs | wie oben, Versuche bleiben 1 | `SPEC-454` Nr. 3 b) |
| `REG-E2E-018`, `SEC-95` | Ereignis fehlt, Frist läuft | wie oben | `SPEC-454` Nr. 3 b) |
| `SEC-95` | zweiter Aufruf unmittelbar nach dem ersten im Wartezustand | beide `WAIT` ohne Wirkung | `SPEC-454` Nr. 3 b) |
| `SEC-95` | unbekannte Instanz, fremde Korrelationskennung, unbekannter Mandant, gelöschter Mandant | `DONE`, keine Wirkung | `SPEC-454` Nr. 3 a) |
| `SEC-95` | gesperrter Mandant (`SUSPENDED`) | `WAIT` mit `delay` des Backoffs nach SPEC-166 für Versuch 1 (1,6 s bis 2,4 s), keine Wirkung | `SPEC-454` Nr. 3 a) |
| `SEC-95` | `wake` vorgemerkt, Lauf `PROCESS_WAKE` zweimal; `cancel` vorgemerkt, zweimal | je genau ein Aufruf mit genau `ProcessExecutionRef`, der zweite Lauf ruft nichts; Schritt und Versuche gleich | `SPEC-454` Nr. 4, Nr. 8 |
| `SEC-95` | nach erfolgreichem `wake`: Uhr über `STEP_TIMEOUT`, dann `restoreExecutions` (neue Initialisierung) | vor dem Restore kein Aufruf; danach genau ein `wake` mit der Ausführung, ein weiterer Lauf ruft nicht | `SPEC-454` Nr. 4, Nr. 10, `SPEC-124` |
| `E2E-040` | Instanzen in `RUNNING`, `COMPLETED`, `FAILED`, `ABORTED` | `get`/`list` mit Filtern: Status, Schritt, Korrelationskennung wie gespeichert | `SPEC-491`, `SPEC-085` |
| `E2E-040`, `SEC-93` | ohne `process.read`; fremde Instanz; unbekannte Kennung | `ACCESS_DENIED`, nichts geändert | `SPEC-491` Nr. 1, 2 |
| `E2E-040`, `SEC-93` | mit `process.read`, ohne Leserecht am Objekt | `subjectId` fehlt | `SPEC-491` Nr. 1 |
| `E2E-040` | zwei Instanzen in `RUNNING`, je zwei Filterangaben zugleich, `definitionId` mit mehreren Treffern, `limit` 1 | Filter gelten zugleich; aufsteigend nach `instanceId`; höchstens `limit` mit Cursor | `SPEC-491` Nr. 3 |
| `SEC-93` | Sicht | allein die Felder von `ProcessInstanceView` nach `SPEC-491`, kein `causes`, Ergebnis, Wert, vorgemerktes Ereignis | `SPEC-491` Nr. 2 |

**Kriterien der `LH-*` im Bezug gegen den Weg:**
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Negative (veränderte
Nachricht) hält `MSG-CT-15` bis auf „das Protokoll enthält ihren Inhalt nicht“; das hält `BrokerMessageIntakeTest`
„Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ (Signale genau `code` und
`event_type`). Boundary (Absturz nach Schritt) hält `ProcessWorkTest` „neuer Kern setzt gespeicherten Schritt fort
und Wiederholung wirkt einmal“. Negative (Schritt-Typ), Negative (Freigabe), Boundary (neuer Stand), Negative
(Inhalt der Ereignisse) und Boundary (Aufbewahrungsfrist) liegen nicht auf dem Weg dieses Slice und stehen hier als
nicht gehalten. [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)
Negative hält der rote Lauf von `MSG-CT-15` unter den beiden Verletzungen; Boundary (eigener Adapter): der
öffentliche Einstieg `MessagingContract.run` mit dem Mittel an `MessagingSubject`.

**Benannt statt gebaut:**

- `SEC-95` „gleichzeitige Aufrufe führen genau einen Schritt aus“: Der Satzspeicher des Testkits erkennt keinen
  Schreibkonflikt zweier Transaktionen; die Zusage hängt am Compare-and-Set der Datenhaltung und braucht PostgreSQL
  mit dem Prozesskern, also das E2E-Gerüst (§4). Träger:
  [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md), Zeile `SEC-95` in §3
  und Liefer-Punkt der DoD.
- `SEC-95` `ARCH-NEG-20`: Kein Gate hält die Regel heute; `tools/repo/architecture/beispiele` führt kein Beispiel mit
  `ProcessStepPort`. Träger:
  [slice-078](../done/slice-078-zonenregeln-fuer-audit-pseudonym-schluessel-und-processstepport.md), dessen §1
  Nr. (3) die Regel für `ProcessStepPort` nennt; kein Fall dieses Slice.
- `SEC-93` außerhalb von `ProcessInstanceQueryPort` (`schema.read` mit `analyzeDependencies`, `recalculation.resume`
  mit `list`/`resume`): `SPEC-454` Nr. 12 e) ordnet diesem Slice allein den Teil des Ports zu. Träger des Teils
  `schema.read`: [slice-304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md); Träger des Teils
  `recalculation.resume`:
  [slice-248](../open/slice-248-produktive-neuableitung-und-auftragsentscheidungen-belegen.md); beide nennen `SEC-93`
  in der DoD.
- `E2E-040` in den Kompositionen („beide“) und `REG-E2E-018` als E2E: Träger
  [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md).
- `ABORTED` entsteht über keinen Port des Kerns (Abbruchanforderung:
  [slice-289](../done/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md));
  die Fälle setzen den
  Status im Satzspeicher.
- Die Mittel des Aufrufers der Fälle von `ProcessExecution` in `SPEC-454` Nr. 12 (§6, dritter Punkt) legt der
  Architect fest; dieser Lauf ändert die Spezifikation allein in der Bereichstabelle (Zeile `MSG-CT`).
- **Planänderung 2026-12-17** (Implementer, nach `make spec-abdeckung` Exit 2): Die Bereichstabelle der
  Vertragskennungen zieht `SPEC-429` Nr. 11 g) nach; eine neue Festlegung ist das nicht.
- **Planänderung 2026-12-17** (Implementer, nach Review F-1 bis F-4 und F-6): Ein Fall in `ProcessStepScenarioTest`
  beobachtet die Vormerkung nach erfolgreichem `wake` über Uhr und neue Initialisierung; ein Fall in
  `ProcessInstanceQueryScenarioTest` hält `SPEC-491` Nr. 3, der Tag des ersten Falls nennt Nr. 1 allein. Die Träger
  der Liste darunter sind mit Kennung in den offenen Slices eingetragen.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `EngineContractsTest` „der Bericht fuehrt MSG-CT-15 nicht und traegt gegen das Double ohne Einschraenkung keinen Teil-Vermerk“ | `EngineContractsTest` „ohne Mittel fuehrt der Bericht MSG-CT-15 als nicht ausfuehrbar und gegen das Double keinen Teil-Vermerk“ | Ziel hält alles |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[`slice-139`](../done/wave-002-ports/slice-139-prozess-messaging-und-observability-ports.md)
liegt in `done/`. [slice-277](../done/slice-277-produktiven-nachrichteneingang-anbinden.md) und
[slice-278](../done/slice-278-produktive-prozessports-anbinden.md) liegen in `done/` und liefern
`MessageIntakePort` in
`blf-engine` sowie `ProcessStepPort` und `ProcessInstanceQueryPort` in `blf-process`. Kein Slice in `in-progress/`
ändert `MessagingContract` oder die Szenarien.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Szenario braucht die Referenzanwendung oder PostgreSQL;
  der Slice schneidet es ab und führt es mit dem E2E-Gerüst.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-429` Nr. 11 oder `SPEC-454` Nr. 12 ändert Aufbau oder Orakel.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- `MSG-CT-15` braucht eine anstehende Verarbeitung unter einer `eventId`, die nur der Kern herstellt; der Aufbau ist
  nicht über eine Operation des Ports herstellbar (`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`) — **Ausgang:** bei
  Closure.
- Die Umsetzungen entstehen in mehreren Slices von `wave-004-kern`; der Start wartet auf die letzte von ihnen —
  **Ausgang:** bei Closure.
- Die Mittel des Aufrufers der Fälle von `ProcessExecution` (Neustart von Engine und Worker, Erreichbarkeit der
  Engine, Ersatz von `ProcessStepPort` mit Aufrufjournal, Wartezeit) stehen im Testkit (`ProcessExecutionSubject`,
  `ScriptedStepPort`), nicht in `SPEC-454` Nr. 12
  (`BEO-ALL/mittel-des-aufrufers-der-faelle-ohne-spezifikation`); der Architect legt sie vor dem Start in Nr. 12 fest,
  wie `SPEC-429` Nr. 11 e) und `SPEC-455` Nr. 7 sie führen — **Ausgang:** bei Closure.
- Ein Szenario ist nach Lesung äquivalent zu einem, das der Kern schon trägt (`REG-E2E-018` und `SEC-95` überlappen) —
  **Ausgang:** bei Closure.
- Teile der Szenarien sind mit den Mitteln dieses Slice nicht prüfbar: gleichzeitige `advance` (`SEC-95`), `ARCH-NEG-20`
  und `SEC-93` außerhalb des Ports — **Ausgang:** weiter offen, mit Träger nach §3 „Benannt statt gebaut“
  (slice-463, slice-078, slice-304, slice-248).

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

**Belege.** Code-Review: [Report](../../../reviews/2026-12-17-slice-153-review.md) in `584e39a21` (vier MEDIUM,
F-1 bis F-4). Nachschau: [Report](../../../reviews/2026-12-17-slice-153-review-2.md) in `080a8c615`; F-1 bis F-4 und
F-6 geschlossen, je für die ganze Klasse, N-1 (INFO) ohne Handlung. Verifikation:
[Bericht](../../../reviews/2026-12-17-slice-153-verifikation.md) in `f42a4ab5d` an `080a8c615`; DoD bestätigt für die
drei Liefer-Punkte, den Haken „Tags“, `make gates`, Review und Doku, Mutationen V-M1 und V-M2 rot, kein HIGH, kein
MEDIUM. V-3 (LOW) ist mit dieser Notiz im Kopf nachgezogen; V-1 und V-2 (INFO) brauchen keine Handlung.

**DoD.** Die Liefer-Punkte stützen sich auf die Tabelle „Abgleich mit der Definition of Done“ der Verifikation. Offen
bleibt allein die Prüfung der drei Paarungen durch die Closure von [wave-004-kern](../wave-004-kern.md).

**Gates und Stempel.** `main` (`2271acea1`) ist in `774b921d8` zusammengeführt; die Matrix ist danach in `6053e0eff`
neu erzeugt, ein Lauf der Verifikation erzeugt sie bytegleich. `gates-passed.head` nennt `080a8c615`. `make
stempel-check` endet laut Verifikation mit Exit 0 und nennt keine Integrations- oder Generator-Einheit ohne gültigen
Stempel ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); die Integrationsstempel stehen in
`a5241e624`.

**E2E.** Keine Pflicht. Der Diff gegen `main` ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: keine Datei unter
`referenzanwendung/`, keine Datei des Rahmens nach `SPEC-513` Anm. 6 Satz 3, kein Skript eines E2E-Targets
([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md); Verifikation §„Spezifikation,
ADR, E2E“).

- **Was hat funktioniert:** Die Fälle laufen gegen die echten Umsetzungen `BrokerMessageIntake`, `ProcessKernel` und
  `ProcessInstanceQueries`; ersetzt sind allein Rollen-Handler, Auswertung, Befehls-Handler und Audit-Schreiber. Der
  Prüfwert-Fall prüft den Digest der Umsetzung, nicht den des Ersatzes: Unter `INTAKE_IGNORES_TYPE` und
  `INTAKE_IGNORES_BODY` wird er rot. Die Matrix der Stände in §3 stand vor dem ersten Fall und trug die Orakel.
- **Was ging anders als geplant:** Der Ort der Läufe wanderte nach `blf-testing/src/test` (Planänderung in §3), weil
  `.a-check.yml` Testkanten von `blf-engine` und `blf-process` auf `blf-testing` nicht zulässt. Die Bereichstabelle der
  Vertragskennungen zog `SPEC-429` Nr. 11 g) nach (Planänderung nach `make spec-abdeckung` Exit 2). Das Review fand
  zwei Teile aus „Benannt statt gebaut“ ohne Träger, der die Kennung nennt (F-1, F-2), eine Mutation, deren Folge der
  Fall nicht sah (F-3, M8), und einen Tag, der mehr nannte als der Rumpf (F-4); alle im Slice geschlossen.
- **Steering-Loop-Eintrag:**
  - *Benannte Spec-Lücke mit Träger:* `SPEC-454` Nr. 12 nennt die Mittel des Aufrufers der Fälle von
    `ProcessExecution` nicht vollständig: Neustart von Engine und Worker (`PRC-CT-04`) und Erreichbarkeit der Engine
    (`PRC-CT-06`) stehen allein im Testkit (`ProcessEngineFixture.restart`, `setReachable` in
    `ProcessExecutionContract.kt`); Nr. 12 nennt den Ersatz von `ProcessStepPort` mit Aufrufjournal und a) die
    Wartezeit. Dieser Slice führt keinen `PRC-CT`-Fall und hat die Lücke nicht geschlossen. Träger:
    [slice-446](../in-progress/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md)
    Nr. 10 (Architect), eingetragen in Ziel, DoD, §3 und Closure-Trigger dort; Register
    `BEO-ALL/mittel-des-aufrufers-der-faelle-ohne-spezifikation`. Kein eigener Slice: Der Schnitt hat keine eigene
    Zusage, und slice-446 entscheidet in derselben Welle schon `SPEC-429` Nr. 11 i) und `SPEC-455` Nr. 7, die
    Nachbarstellen derselben Frage.
  - *Wiederkehr, gezählt:* `BEO-ALL/benannt-statt-gebaut-ohne-traeger`. Ein „Vorschlag“ in „Benannt statt gebaut“
    ist kein Träger: slice-463 führte `SEC-95` in keiner Zeile, und `SEC-93` außerhalb des Ports nannte kein Slice
    (F-2); `ARCH-NEG-20` stand als gehalten, obwohl kein Gate ein Beispiel mit `ProcessStepPort` führt (F-1). Die
    Regel aus Schritt 24 von `.claude/commands/implement-slice.md` („Ein genannter Träger führt den konkreten
    übernommenen Satz …“) hielt erst nach dem Review; keine neue Regel.
- **Beobachtungs-Register (`../observations/`):** `evidence/slice-153.md` angelegt in
  `BEO-ALL/tragende-stelle-ohne-fall` (F-3, Mutation M8),
  `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (F-4),
  `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (F-1, F-2),
  `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (V-3) und
  `BEO-ALL/mittel-des-aufrufers-der-faelle-ohne-spezifikation` (§6, drittes Risiko; dort auch der Träger im Stand).
  Keine neue Klasse. Keine Klasse erreicht mit diesem Slice genau drei Evidence-Dateien; `tragende-stelle-ohne-fall`,
  `tag-nennt-mehr-als-der-fall-prueft`, `benannt-statt-gebaut-ohne-traeger` und `kopf-des-plans-hinter-diff-und-dod`
  liegen schon darüber, die Closure von [wave-004-kern](../wave-004-kern.md) liest sie in ihren
  Steering-Loop-Einträgen; `mittel-des-aufrufers-der-faelle-ohne-spezifikation` steht bei zwei. Ohne Eintrag: F-5,
  F-7, N-1, V-1 und V-2 (INFO, ohne Handlung).
- **Folge-Slices:** keiner neu. Getragen von bestehenden Slices in `open/`, je mit der Kennung im Plan (Verifikation
  §„Träger von ‚Benannt statt gebaut‘ und §6“):
  [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md) (gleichzeitige `advance`
  aus `SEC-95`; `E2E-040` in den Kompositionen, `REG-E2E-018` als E2E),
  [slice-078](../done/slice-078-zonenregeln-fuer-audit-pseudonym-schluessel-und-processstepport.md)
  (`ARCH-NEG-20`),
  [slice-304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) (`SEC-93` mit `schema.read`),
  [slice-248](../open/slice-248-produktive-neuableitung-und-auftragsentscheidungen-belegen.md) (`SEC-93` mit
  `recalculation.resume`),
  [slice-289](../done/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md)
  (`ABORTED` über die
  Abbruchanforderung) und
  [slice-446](../in-progress/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md)
  Nr. 10
  (Mittel von `ProcessExecution`).
- **Risiken aus §6:**
  - Aufbau von `MSG-CT-15` über keine Operation des Ports herstellbar: *entfallen*. Der Aufbau läuft über das Mittel
    des Aufrufers `MessagingSubject.pendingIntake` nach `SPEC-429` Nr. 11 i); ohne Mittel führt der Bericht den Fall
    als `ERROR` (DoD-Punkt 1, Verifikation „Aufbau der Fälle, nachgerechnet“).
  - Start wartet auf die letzte Umsetzung der Welle: *entfallen*. `slice-277` und `slice-278` lagen beim Start in
    `done/` und liefern alle drei Umsetzungen; der Lauf brauchte keine weitere.
  - Mittel des Aufrufers von `ProcessExecution` nicht in `SPEC-454` Nr. 12: *eingetreten*. Der Architect hat sie vor
    dem Start nicht festgelegt, und dieser Slice baut keinen `PRC-CT`-Fall. Folge-Slice
    [slice-446](../in-progress/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md)
    Nr. 10; Register `BEO-ALL/mittel-des-aufrufers-der-faelle-ohne-spezifikation`.
  - `REG-E2E-018` und `SEC-95` äquivalent: *entfallen*. Sie teilen die vier Wartezustände, die Fälle tragen dort beide
    Kennungen; der Lease-Fall trägt allein `REG-E2E-018`, Bestand, gesperrter Mandant und `wake`/`cancel` allein
    `SEC-95` (Review, Negativbefund zu Prüffrage 5). Keines ist im anderen enthalten.
  - Teile der Szenarien mit den Mitteln dieses Slice nicht prüfbar: *eingetreten*, getragen von den Folge-Slices
    slice-463 (gleichzeitige `advance`), slice-078 (`ARCH-NEG-20`), slice-304 und slice-248 (`SEC-93` außerhalb des
    Ports), je mit der Kennung in Ziel oder DoD. Der Plan führte den Punkt als „weiter offen“; mit Trägern ist er
    eingetreten, nicht offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): jede DoD-Zeile gegen die
Liste „Ausdrücklich NICHT“ gelesen; `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`: der Aufbau von `MSG-CT-15` über die
Mittel des Aufrufers; `BEO-ALL/abschliessende-liste-unvollstaendig` (offen): die Menge der Szenarien ist die aus
`SPEC-454` Nr. 12 e) und `SPEC-491` Nr. 5.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

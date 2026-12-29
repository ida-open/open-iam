# Slice slice-567: Fehlerbehandlung der Worker nach `java.lang.Error`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) (Scope).

**Berührte Spec-Stellen:** `SPEC-486` Nr. 1 b) und Nr. 5 · `SPEC-004` j) · `SPEC-454` Nr. 7 · `SPEC-531` Nr. 5 ·
`SPEC-428` Nr. 7 · `SPEC-382` Nr. 1 b) · `SPEC-128` · `SPEC-455` Nr. 2 c) und Nr. 5 · `SPEC-992` · `SPEC-993` ·
`ARC-008` — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner, Schnitt aus
[slice-290](../done/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md)).
**Datum:** 2026-12-19;
fortgeschrieben 2026-12-26.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: Zeile F03 von [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §6
(festgelegt nach der Antwort des Betreibers) und das Risiko in §6 von
[slice-290](../done/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md),
das den Schnitt dem Planner
zuweist; geschnitten bei der Einsortierung am 2026-12-19
([Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md), Zeile slice-290).

**Ziel:** Ein `java.lang.Error` lässt keinen Worker still stehen, kostet keine unbeteiligte Einheit einen Versuch und
ist für den Betreiber sichtbar. Das gilt für jeden Worker, der beim Start des Slice auf `main` liegt:
`RecalculationWorker`, `ProcessWorker`, `PseudonymizationRunWorker` (heute allein der Abgleich des Schlüsselbestands)
und `ProvisioningWorker`. Messbefehl: `git grep -ln 'runDue(' -- '*/adapter/driving/*.kt'`.

**Entscheidungen des Architects** (zum [Planreview](../../../reviews/2026-12-25-slice-567-plan-review.md), F-1 bis F-3;
der Text steht in der Spezifikation, sein [Review](../../../reviews/2026-12-25-spec-486-error-review.md) ist
eingearbeitet):

1. **Übernahme:** Der Aufruf bearbeitet schon übernommene Einheiten nicht weiter. Eine Einheit, deren vorige Lease ohne
   Ausgang ablief oder deren letzter Versuch ansteht, wird danach allein übernommen. So kostet eine defekte jede andere
   ihrer Gruppe höchstens einen Versuch, nie den letzten, auch nach einem Neustart der JVM oder einem Absturz. Ein neues
   Feld braucht es nicht. Je Replikat und Arbeit läuft zugleich höchstens eine Einheit mit abgelaufener Lease. Der Platz
   lebt allein im Prozess und endet mit dem Lauf oder der neuen Lease, bei der Prüfung nach dem letzten Versuch mit
   deren Ende samt der weiteren Transaktion, auch mit einem Fehler, längstens nach `ORDER_LEASE_DURATION`. Nach einem
   `VirtualMachineError` wird er nicht wieder frei.
2. **Mandanten:** Ein anderer `Error` beendet allein die Arbeit in seinem Mandanten. `TenantRun` bearbeitet die übrigen
   und wirft danach den ersten `Error`; ein `VirtualMachineError` endet sofort.
3. **Kennzeichnung:** am Faden, in `blf-model` neben `TenantRun`. Sie gilt für den Aufruf: Kam auch nur ein `Error` aus
   einer Einheit ohne Zählung, hält die Arbeit an. Jeder Aufruf beginnt ohne Kennzeichnung.
4. **Prüfung nach dem letzten Versuch:** Eine zweite Transaktion beendet die Einheit ohne erneute Prüfung, danach
   verlässt der `Error` den Aufruf, auch ein `VirtualMachineError`. Sie wirkt allein, wenn Zustand, `leaseVersion` und
   abgelaufene Lease noch dieselben sind und der Mandant `ACTIVE` ist.

**Hingenommen:** Die übrigen Einheiten der Gruppe warten einmal bis zum Ablauf ihrer Lease, auch ein Entzug. Endet der
Prozess, verliert auch eine Einheit einer anderen Gruppe, die gerade in einem anderen Faden läuft, diesen Versuch; er
kann ihr letzter sein. Scheitern sehr viele Einheiten eines Mandanten mit `VirtualMachineError`, kostet jede einzeln
Neustarts. Ein `VirtualMachineError` an einer Einheit ohne Zählung startet die JVM bei jedem Neustart erneut (F03).
Bei einer Höchstzahl von 1 läuft jede Einheit allein. Beim Abschalten verliert ein Schritt seinen letzten Versuch,
wenn er bis zur Frist nicht fertig ist oder wenn die Frist zwischen seiner Übernahme und seinem Beginn endet; ebenso,
wenn die Plattform den Prozess vorher beendet. Die Instanz endet `FAILED`, und ein Entzug bleibt aus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `ISSUER_REJECTION_SUMMARY` —
  [slice-745](../in-progress/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md). Wer von beiden als Zweiter
  auf `main` geht, bindet dessen Worker an die Behandlung und ergänzt W3.
- `EVENT_DELIVERY` — [slice-711](slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md);
  Pseudonymisierungslauf mit Lease —
  [slice-739](../in-progress/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md);
   Quellenlauf —
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).
- Limits und Fehlerdaten am Laufzeiteinstieg —
  [slice-290](../done/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md).
- Keine Zeitsteuerung für `ProvisioningWorker`.
- Keine Zählung für Arbeiten ohne Zählung — in F03 verworfen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Anhalten der JVM:** W1, W6, W7 und W10.
- [ ] **Fortsetzen oder anhalten:** W2 bis W5, W8, W9 und W13 bis W15.
- [ ] **Meldung:** W11 und W12; die Betreiberanleitung nennt beide Metriken und den Neustart.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| neue Klasse in `blf-model` neben `TenantRun.kt` | neu | Kennzeichnung am Faden, dazu die gemeinsame Behandlung: Fehlerart, angehaltene Arbeiten, Rückruf einmal, Zeile, Momentwert |
| `TenantRun.kt`, `TenantRunTest.kt` | update | anderer `Error` erst nach den übrigen Mandanten; der Fall aus [slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) (M8, Teil `Error`) wird zu W13 |
| `FrameworkLog.kt` (`blf-model`) | update | Momentwert an- und abmelden, ohne Adapter ohne Wirkung |
| `RecalculationWorker.kt` | update | Behandlung, neuer Faden |
| `RecalculationRunner.kt` · `claimDue`, `recoverExhausted` | update | Kennzeichnung; Grenze der Gruppe; Platz für die Einheit mit abgelaufener Lease; Beenden in zweiter Transaktion |
| `ProcessWorker.kt`, `WorkThreads.kt`, `WorkRounds.kt` | update | Behandlung und neuer Faden, die Fäden führt `WorkThreads`; angehaltene Arbeit fällt aus dem Takt |
| `ProcessKernel.kt` · `claimGroup`, `finishExpiredLease`; `ProcessClaimPlanner.kt` · `verifyExpiredLease` | update | dasselbe; `claimGroup` ordnet heute nach Kennung, die Grenze folgt der Fälligkeit der gelesenen Seite; `more` auch bei Einheiten hinter der Grenze |
| `PseudonymizationRunWorker.kt` | update | Behandlung |
| `ProvisioningWorker.kt`, `OrderProcessor.kt` | update | Behandlung in `runOnce`; Kennzeichnung |
| `Basiskomposition.kt` | update | Rückruf hinter einer austauschbaren Stelle, Beobachtungs-Adapter an die Worker |
| Tests: `RecalculationWorkerTest.kt`, `ProcessWorkerTest.kt`, `BasiskompositionTest.kt`, neue Klassen in `blf-model`, `blf-security` und `open-iam-provisioning` | neu / update | Zellen |
| `docs/user/auftraege-und-warteschlangen.md`, `docs/user/komposition.md` | update | Metriken, Neustart, Rückruf; Versuche beim Abschalten, Text unten |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `tools/repo/process-proof/soll.tsv`, `stempel/` | update, soweit nötig | Matrix, Beschreibung der neuen Fälle, Sollform, Stempel aus den Läufen |

Die Behandlung steht einmal in `blf-model`, nicht je Worker: Jeder dieser Worker darf das Modul schon verwenden, auch
`open-iam-provisioning`. `OrderProcessor` übernimmt je Auftrag einzeln und braucht allein die Kennzeichnung.

**Text für `docs/user/komposition.md`,** im Commit mit dem Code; er ersetzt den Absatz „Ein Schritt, der erst nach dem
Ende der Komposition fertig wird, …“ unter „Prozesse anhalten“:

> Ein Schritt, der erst nach dem Ende der Komposition fertig wird, hat keine Wirkung. Seine Übernahme läuft ab und
> zählt als Versuch. Sind Versuche übrig, führt ein anderes Replikat ihn danach aus. Schritte, die hinter einem
> anderen warteten, verlieren dabei höchstens diesen Versuch, nie den letzten. War es für den laufenden Schritt der
> letzte erlaubte Versuch, endet die Instanz `FAILED`, und ein Entzug bleibt aus. Erlauben Sie deshalb mehr als einen
> Versuch und wählen Sie die Frist länger als den längsten Schritt; so lange muss auch Ihre Plattform warten.

**Größe:** etwa 12 Kotlin-Dateien im Hauptquelltext.

**Matrix nach Klassen.** „Anderer `Error`“ ist ein geworfener `LinkageError`. Jeder Fehler wird geworfen, nie ausgelöst.
Je Worker heißt: `RecalculationWorker`, `ProcessWorker`, `PseudonymizationRunWorker`.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| W1 | `OutOfMemoryError` und `StackOverflowError` aus `runDue`, je Worker, mit und ohne `onFatal` | `onFatal` genau einmal mit demselben Fehler; danach kein Aufruf von `runDue`, und alle Fäden enden; ohne Rückruf endet allein der Worker | Unit | Faden läuft weiter; Rückruf je Faden; `StackOverflowError` wie ein anderer `Error` |
| W2 | anderer `Error` aus einer Einheit mit Lease: `RECALCULATION`, `PROCESS_STEP`, `PROVISIONING_ORDER` vor und nach dem ersten schreibenden Aufruf; dazu die Kennzeichnung eines früheren Aufrufs; derselbe `Error` als Objekt danach ohne Zählung | die Arbeit läuft weiter; die Einheit kommt nach Ablauf der Lease wieder und endet nach ihrer Höchstzahl (`QUARANTINED` bzw. `FAILED`); der zweite Aufruf hält an | Unit | Arbeit hält an; Ablauf zählt nicht; Kennzeichnung bleibt stehen |
| W3 | anderer `Error` ohne Zählung, je ein Fall: `RULE_ACTIVATION`, `RECALCULATION_CATCHUP`, `EVENT_PROCESSING`, `BRANCH` in `PROCESS_STEP`, `PROCESS_WAKE`, `PROCESS_ABORT`, `PROCESS_CLEANUP`, Abgleich des Schlüsselbestands; dazu `RECALCULATION` und `PROVISIONING_ORDER` vor der Übernahme; dazu ein Aufruf mit zwei Mandanten: `Error` in A mit Zählung, in B ohne, und umgekehrt | kein zweiter Aufruf dieser Arbeit; die übrigen Arbeiten desselben Workers laufen weiter; die Arbeit hält an, sobald ein `Error` ohne Zählung dabei ist | Unit | Einheit ohne Zählung fortsetzen; ganzer Worker hält an; fehlende Kennzeichnung gilt als gezählt; allein der erste `Error` entscheidet |
| W4 | A, B und C in einer Übernahme, A wirft bei jedem Lauf, je `LinkageError` und `StackOverflowError` (danach neuer Worker auf demselben Bestand); C trägt einen Entzug; für `RECALCULATION` und `PROCESS_STEP`; dazu zwei Fäden auf demselben Bestand: A und B nach Ablauf zugleich fällig, A angehalten, daneben eine gewöhnliche Einheit D; eigener Lauf: A wirft einen `StackOverflowError`, ein zweiter Faden ruft `runDue` vor dem Rückruf auf | der erste Aufruf endet bei A, B und C laufen nicht; nach Ablauf der Lease je eigene Übernahme, B und C wirken und haben je einen Versuch verloren; A endet nach seiner Höchstzahl; mit zwei Fäden beginnt B nicht, solange A läuft, D läuft; kehrt A nicht zurück, beginnt B nach Ablauf der Lease von A; im eigenen Lauf wird B nicht übernommen | Unit | Gruppe trotz abgelaufener Lease; Einzelübernahme allein für A; kein Platz; Platz bis zur Rückkehr; `more` zählt B; Platz nach einem `VirtualMachineError` frei |
| W5 | verbrauchte Versuche, letzte Lease abgelaufen, die erneute Prüfung wirft je `LinkageError` und `StackOverflowError`; für `RECALCULATION`, `PROCESS_STEP` und `advance`; daneben eine zweite fällige Einheit; eigener Lauf: Die zweite Transaktion scheitert; eigener Lauf: Zwischen beiden Transaktionen stellt ein anderer Aufruf die Einheit nach `PENDING` zurück, oder der Mandant wird gesperrt; eigener Lauf mit zwei Fäden: Die Prüfung ist angehalten, daneben ist eine Einheit mit abgelaufener Lease fällig; dazu: Die angehaltene Prüfung kehrt nicht zurück; eigener Lauf: Die weitere Transaktion wirft einen `LinkageError` | die Einheit ist beendet, ohne Ereignis einer Ladeabweisung; der `Error` verlässt den Aufruf, `LinkageError` als gezählt; der nächste Aufruf übernimmt die zweite, die keinen Versuch verloren hat; im eigenen Lauf prüft der nächste Aufruf erneut; zurückgestellt oder gesperrt: Die Einheit bleibt; mit zwei Fäden beginnt die andere erst nach dem Ende der Prüfung samt weiterer Transaktion; kehrt die Prüfung nicht zurück, beginnt die andere nach `ORDER_LEASE_DURATION`; nach dem `LinkageError` der weiteren Transaktion ist der Platz frei | Unit | `Error` ohne Beenden; erneute Prüfung in der zweiten Transaktion; `VirtualMachineError` ausgenommen; Vergleich allein auf `leaseVersion`; Prüfung belegt keinen Platz; Platz endet vor der weiteren Transaktion; Platz bis zur Rückkehr der Prüfung; Platz nach einem Fehler der weiteren Transaktion belegt |
| W6 | `RecalculationWorker` mit zwei Fäden: a) beide zugleich mit `OutOfMemoryError`; b) einer damit, der andere in einem laufenden Aufruf; c) beide zugleich in einer Arbeit, die angehalten wird; a) bis c) ebenso für die Fäden des `ProcessWorker` | a) ein Rückruf; b) der Rückruf wartet nicht auf den anderen Faden; c) nach dem Anhalten beginnt kein Faden sie mehr, ein laufender Aufruf endet | Unit | Rückruf nach dem Warten; Anhalten je Faden |
| W7 | `onFatal` a) ruft `close` des Workers, b) wirft; c) das Schreiben der Logzeile wirft | a) kehrt zurück; b) der Worker ist beendet; c) der Rückruf läuft dennoch | Unit | `close` wartet auf den eigenen Faden; Log vor dem Rückruf ohne Schutz |
| W8 | `ProvisioningWorker.runOnce`: `OutOfMemoryError`; anderer `Error` mit und ohne Lease; danach ein weiterer Aufruf | 0 bearbeitet, keine weitere Gruppe; mit Lease bearbeitet der nächste Aufruf wieder; ohne Lease und nach `OutOfMemoryError` ruft er `runDue` nicht mehr | Unit | `Error` erreicht den Aufrufer; angehaltene Arbeit läuft wieder an |
| W9 | Fortsetzen: Wartezeit, dann ein neuer Faden; `close` während der Wartezeit; Abbruch des Fadens | nicht vor der Wartezeit; nach `close` entsteht kein Faden; genau so viele Fäden wie vorher | Unit | sofortiger Neustart; Faden nach `close`; alter und neuer Faden zugleich |
| W10 | Basiskomposition: Rückruf an jedem Worker | die austauschbare Stelle erhält den Aufruf mit Status 1; ihr Standardwert ist `Runtime.halt` | Unit | ein Worker ohne Rückruf; `exit` statt `halt` |
| W11 | Logzeile bei W1, W2 und W3; der Fehler trägt einen Prüfwert als Nachricht und Ursache | eine Zeile je Fehler mit `operation` und `error` (`VIRTUAL_MACHINE_ERROR` bzw. `ERROR`), sonst weder Typ noch Nachricht noch Stapel; auch ohne Adapter | Unit | Typ oder Ausnahme im Log |
| W12 | Momentwert vor und nach dem Anhalten, zwei angehaltene Arbeiten, nach `close`, ohne Adapter | vorher kein Wert, danach je Arbeit 1 mit `work`; `iam.work.halted` für `PROVISIONING_ORDER`; nach `close` abgemeldet; ohne Adapter ohne Wirkung | Unit | Zähler statt Momentwert; Name des Kerns für die IAM-Arbeit; nicht abgemeldet |
| W13 | drei Mandanten, `LinkageError` in A; dazu in B eine Ausnahme; dazu in C ein zweiter `Error`; Gegenlauf `OutOfMemoryError` in A; je Arbeit mit `TenantRun` einmal | C läuft, der Aufruf endet mit dem `Error` aus A; B zählt in `blf.work.tenant.failed`, A nicht; im Gegenlauf beginnen B und C nicht | Unit | Abbruch bei A; `PERSISTENCE_UNAVAILABLE` statt `Error`; `VirtualMachineError` läuft weiter |
| W14 | Grenze der Gruppe: gewöhnliche Einheiten vor, zwischen und hinter einer mit abgelaufener Lease und einer mit letztem Versuch; `maxAttempts` 1; daneben eine unverändert gelassene | die Gruppe endet davor, `more` ist wahr, die einzelne läuft allein, in der Folge der Fälligkeit; die unverändert gelassene hält nichts auf | Unit | Einheit übersprungen statt Grenze; `more` falsch; Reihenfolge nach Kennung |
| W15 | geordnetes Abschalten, `PROCESS_STEP`, zwei Fäden: A, B und C sind in dieser Folge fällig, C trägt einen Entzug und steht vor dem letzten Versuch; ebenso mit C bei `maxAttempts` 1. A läuft über die Frist, B wartet hinter A; den zweiten Faden hält eine Instanz eines anderen Mandanten an. Danach arbeitet ein neuer Kern nach Ablauf der Leases weiter | beim Abschalten ist C nicht übernommen, `stepAttempts` von C ist vor seinem Lauf unverändert, sein Entzug wirkt; A und B haben je einen Versuch verloren und laufen je allein | Unit | Grenze vor dem letzten Versuch entfällt: C endet beim Abschalten `FAILED` |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-486` Nr. 5, Einleitung: `Error` unverändert, Transaktion ohne Wirkung, Lease bleibt | W2 |
| `SPEC-486` Nr. 1 b): Sätze zum `Error` | W13 |
| Nr. 5, Kennzeichnung; ohne sie gilt c) | W2, W3 |
| Nr. 5 a): Fäden, keine Einheit mehr, Zeile, Rückruf, `halt(1)`, ohne Rückruf | W1, W6, W7, W10 |
| Nr. 5 b): Zeile, Wartezeit, neuer Faden, Ende über die Zählung; Worker ohne eigenen Faden | W2, W9, W11; W8 |
| Nr. 5 e), `SPEC-004` j), `SPEC-454` Nr. 7: eigene Gruppe, ein Platz je Replikat und Arbeit | W4, W5, W14, W15 |
| `SPEC-428` Nr. 7: Einheit mit Lease nach der Frist; `SPEC-486` Nr. 5 e): beim Abschalten | W15 allein für `PROCESS_STEP`, weil `RecalculationWorker.close` ohne Frist wartet; die Gruppengrenze für `RECALCULATION` belegen W4 und W14; letzter Versuch des laufenden Schritts: `ProcessLifecycleTest` (die Lease läuft ab) und W2 (Ende nach der Höchstzahl); Frist der Neuberechnung: Ausnahme, [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) |
| Nr. 5 f): Prüfung nach dem letzten Versuch, zweite Transaktion nur bei unverändertem Stand | W5 |
| ebenda: Pseudonymisierungslauf, `DOMAIN_PROVISIONING_ORDER`, Neuableitung, Quellenlauf | Ausnahme: [slice-739](../in-progress/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md), [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md), [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md); die Neuableitung trägt der Slice ihres Workers |
| Nr. 5 c): Arbeit hält an, übrige laufen; Neustart nimmt sie wieder auf | W3, W6, W8; Neustart: der Zustand liegt allein im Worker, Review |
| ebenda: Beginn eines Quellenlaufs, Probelauf | Ausnahme: [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) |
| Nr. 5 d), `SPEC-128` | W11 |
| `SPEC-531` Nr. 5, `SPEC-993` | W8, W12 |
| `SPEC-992`, `SPEC-455` Nr. 2 c) und Nr. 5 | W12 |
| DoD Anhalten der JVM / Fortsetzen oder anhalten / Meldung | W1, W6, W7, W10 / W2 bis W5, W8, W9, W13 bis W15 / W11, W12 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Die Texte des Architects zu `SPEC-486` Nr. 1 b) und Nr. 5, `SPEC-004` j) und
`SPEC-454` Nr. 7 stehen auf `main`. Erfüllt am 2026-12-25.
[slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) prüft „`Error` sofort“ noch nach
dem früheren Satz (M8); W13 löst diesen Teil ab.

**Start** (`next` → `in-progress`):
[slice-777](../done/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md)
und
[slice-784](../done/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md) liegen in `done/`, und
mit ihnen [slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) und
[slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md). Kein Slice in `in-progress/`
nennt in §3 `ProcessKernel.kt`, `ProcessClaimPlanner.kt`, `ProcessWorker.kt`, `RecalculationRunner.kt`,
`OrderProcessor.kt` oder die Basiskomposition (Ort: die Pläne in `in-progress/`), namentlich
[slice-785](../done/slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md) und
[slice-788](slice-788-mandantensperre-waehrend-eines-provisionierungsauftrags-beachten.md).
[slice-745](../in-progress/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md) und
[slice-711](slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md) halten den Start nicht an. Das
[Planreview](../../../reviews/2026-12-25-slice-567-plan-review.md) ist eingearbeitet, und der Nutzer hat den Bau nach
Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-777 und slice-784.

**Berührungen:**

- [slice-784](../done/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md) ändert dieselbe
  Übernahme. Seine Rücknahme eines Versuchs nach einer Sperre gilt vor der Frage, ob der letzte Versuch ansteht.
  Sein §6 übergibt, dass ein Abschalten auch nicht begonnene Schritte einen Versuch kostet (W15).
- `ProcessKernel` steht knapp unter der Grenze der Klassengröße (`SPEC-180`;
  [Review zu slice-784](../../../reviews/2026-12-25-slice-784-review.md), F-5). Der erste Slice, der die Klasse
  erweitert, zieht einen Teil mit eigener Aufgabe heraus, etwa das Ende einer abgelaufenen Übernahme.
- [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md): Die eigene Gruppe einer Activity und die
  nach Nr. 5 e) sind dieselbe Grenze. Wer als Zweiter baut, nutzt die des Ersten.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): W4, W5 und W14 mit `RecalculationRunner.kt`, `ProcessKernel.kt` und
  `ProcessClaimPlanner.kt` gehen zuerst, die Worker als eigener Slice danach. Umgekehrt nicht: Ohne W4 schadet der
  Neustart. Der erste Teil nützt schon bei jedem Absturz.
- `in-progress` → `open` (blockiert): Der Rückruf oder die Kennzeichnung verlangt eine Änderung an einem Port; der
  Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, die E2E-Targets sind an der Closure gefahren, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Für den Abgleich des Schlüsselbestands plante kein Slice einen Träger seiner Fälle. — **Ausgang:** entfallen; dieser
  Slice trägt sie (W3).
- Ein Fall mit `OutOfMemoryError` stört die JVM des Testlaufs, wenn er den Fehler wirklich auslöst statt ihn zu werfen.
  — **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 und am 2026-12-25 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` — jede Zelle der Matrix in §3 trägt eine Mutation.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

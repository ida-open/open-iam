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

**Berührte Spec-Stellen:** `SPEC-486` Nr. 1 b) und c) und Nr. 5 · `SPEC-004` j) · `SPEC-454` Nr. 7 ·
`SPEC-531` Nr. 1 und 5 · `SPEC-428` Nr. 7 · `SPEC-382` Nr. 1 b) · `SPEC-128` · `SPEC-455` Nr. 2 c) und Nr. 5 ·
`SPEC-992` · `SPEC-993` · `SPEC-241` Nr. 2 a) · `SPEC-1011` · `SPEC-1012` · `SPEC-283` Nr. 7 ·
`SPEC-542` Anm. 10 · `ARC-008` — gelesen, nicht geändert.

**Verantwortlich:** Claude (slice-567)

**Autor:** Claude (Planner, Schnitt aus
[slice-290](../done/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md)).
**Datum:** 2026-12-19;
fortgeschrieben 2026-12-26. Parallelstart geplant von Codex am 2026-12-30. Kompositionen übernommen von
Claude am 2026-12-31.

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
`RecalculationWorker`, `ProcessWorker`, `PseudonymizationRunWorker`, `IssuerRejectionWorker`
und `ProvisioningWorker`. Erhebung auf `main` bei `c329ab525` mit
`git grep -ln 'runDue(' -- '*/adapter/driving/*.kt'` und Prüfung der Aufrufe im Hauptcode.
[slice-745](../done/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md) §7 übergibt den Worker
des Ausstellers für W3.
[slice-739](../done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md)
§1 und §7 übergeben die gemeinsame Behandlung am Lauf mit Lease. Die
[Verifikation von 739](../../../reviews/2026-12-29-slice-739-verifikation.md) belegt B17 und B18 am Lauf.
W2, W3 und W13 prüfen den Anschluss an den Worker und erhalten die Lauf-Fälle.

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

- Ausstellerzähler und Pseudonymisierungslauf selbst — die Umsetzung liegt bei 745 und 739.
- `EVENT_DELIVERY` — [slice-711](../open/slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md).
- Quellenlauf —
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).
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

- [x] **Anhalten der JVM:** W1, W6, W7 und W10.
- [x] **Fortsetzen oder anhalten:** W2 bis W5a, W8, W9, W12a und W13 bis W15 mit W14a.
- [x] **Meldung:** W11, W12 und W12a. Betreiberanleitung und Beispiel unterscheiden die Fehlerarten,
      beide Namensräume der Metriken und die Wiederaufnahme nach einem Neustart.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] Der Slice ändert beide Verdrahtungen der Referenzanwendung. Der Implementer fährt `make e2e-embedded`
      einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure
      bleiben geschuldet.
- [x] §7 nennt je E2E-Lauf auch Rechnerprofil, Limits, zeitgleiche Targets, Wartezeit ab erster Anfrage und
      Laufzeit nach `SPEC-542` Anm. 10 Nr. 6 b). Ohne Nachweis der Parallelität laufen die Targets seriell.
- [x] `make gates` grün. Unabhängige Verifikation der DoD liegt vor.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

### A. Fehler innerhalb eines Mandanten

| Datei | Art | Aufgabe |
|---|---|---|
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/TenantRun.kt` | ändern | In `all` den ersten gewöhnlichen `Error` der Mandantenarbeit merken und nach den übrigen Mandanten im Original werfen. Sofortige Ausgänge und `one` erhalten. |
| `blf/testing/blf-model-tests/src/test/kotlin/io/github/pt9912/openiam/blf/model/TenantRunTest.kt` | ergänzen | W13 am gemeinsamen Lauf. M8 in derselben Methode für `VirtualMachineError` und `NOT_INITIALIZED` erhalten. Den gewöhnlichen `Error` mit eigenem Gegenlauf belegen. |
| `harness/README.md` §Sensors und `harness/sensors/test.md` | ergänzen | Nur die eigenen Fälle bei `make test` im Fall-Commit |

| Zelle | Fall am echten `TenantRun` in sortierter Folge A, B, C | Erwartung | Stufe | Rote Mutation |
|---|---|---|---|---|
| W13a | `LinkageError` in A, normale Ausnahme in B, Erfolg bzw. zweiter `Error` in C. Gegenlauf mit Ausnahme vor dem ersten `Error`. | Alle drei laufen. Identischer erster `Error` hat Vorrang. Allein die normale Ausnahme zählt und erzeugt das WARN-Signal. | Unit | Sofort abbrechen, letzten Fehler oder normale Ausnahme vorziehen, `Error` als Scheitern zählen |
| W13b | Geworfener `OutOfMemoryError` in A bzw. in B nach einem `LinkageError` in A. Einzelaufruf mit beiden Arten. | Sofort derselbe Fehler, kein weiterer Mandant, kein Mandantensignal. Auch ein zweiter Aufruf auf demselben Faden startet unbelastet. | Unit | VM-Fehler aufschieben, ersten Fehler über den Aufruf hinaus halten |
| W13c | Nach gewöhnlichem `Error` in A folgt in B jeweils `NOT_INITIALIZED`, `InterruptedException` oder ein weiterer `Error` bei gesetztem Unterbrechungszeichen. M18 prüft den Meldeweg auch nach dem ersten `Error`. | Sofortiger Ausgang bleibt erhalten, kein C, Unterbrechungszeichen beim Abbruch gesetzt. | Unit | Früheren Fehler anstelle des sofortigen Ausgangs werfen, Fehler des Meldewegs als Mandantenfehler behandeln |

Die Proben werfen vorbereitete Fehlerobjekte. A belegt W13 am Modell mit `make test` im Bericht von
`blf-model-tests` und roten Mutationen in Wegwerfkopien des committeten Stands. Die Erzeugnisse bleiben
dort. Die Probe je Arbeit und die Unterscheidung nach Zählung bleiben in B. A startet keinen
Worker neu und ändert weder den Arbeitsport noch `WorkResult` oder `FrameworkLog`.

### B. Übernahme, Worker und Komposition nach Übergabe

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `WorkerLoop.kt` in `blf-model` | neu | Gemeinsamer Zustand, unterbrechbare Pause, Fadenwechsel und Ende. Der Prozessworker behält die Frist und die eigene Uhr. |
| `WorkerErrorTest.kt` und `WorkerSignals.kt` in `blf-testing` | ergänzen / neu | W1, W2, W3, W6, W7, W9, W11 und W12 an den vier Workern mit Fäden. |
| `WorkFailure.kt`, `WorkerErrors.kt` in `blf-model` und `TenantRun.kt` | ergänzen / neu | Kennzeichnung je Aufruf am Faden, Sperre und Momentwert je Arbeit im Replikat (`HaltedWork`, endet mit der Komposition), Rückruf einmal je Worker, Zeile |
| `WorkFailureTest.kt`, `TenantFailureChecks.kt`, `WorkerSignals.kt`, `IamBackgroundWorkPortTest.kt` | ergänzen / neu | Zählung je Aufruf und W13 an den Arbeitseingängen. |
| `FrameworkLog.kt` (`blf-model`) | update | Momentwert an- und abmelden, ohne Adapter ohne Wirkung. Das Abmelden ruft allein das Ende des Replikats. |
| `ExpiredLeaseSlot.kt` in `blf-model`, `ProcessClaimGroup.kt` im Prozesskern | neu | Platz mit Frist und Freigabe über die Transaktionsgrenze. `ProcessClaimGroup` liest die fälligen Instanzen seitenweise mit `dueRows` und wählt die Gruppe vor den Paketsperren aus. `ProcessKernel` gibt Abfrage und Transaktion vor. |
| `RecalculationClaimWindowTest.kt`, `RecalculationWorkFixture.kt`, `ProcessUnavailableStandTest.kt`, neue `RecalculationLeaseTest.kt`, `ProcessLeaseTest.kt` und `ExpiredLeaseSlotTest.kt` | ergänzen / neu | W4, W5, W14 und W15 an den Übernahmen, gesonderte Kontrolle der Platzfrist |
| `WorkRoundsTest.kt`, `RecalculationWorkerTest.kt` | ergänzen | W9 bei überlappenden Fehlern derselben Arbeit mit gestellter Zeit |
| `RecalculationWorker.kt`, `RetryPace.kt` | update | Behandlung, neuer Faden und gemeinsamer Abstand bis zum nächsten Aufruf der Arbeit nach einem gezählten Fehler. |
| `RecalculationRunner.kt` · `claimDue`, `recoverExhausted` | update | Kennzeichnung; Grenze der Gruppe; Platz für die Einheit mit abgelaufener Lease; Beenden in zweiter Transaktion |
| `ProcessWorker.kt`, `WorkThreads.kt`, `WorkRounds.kt` | update | Behandlung und neuer Faden, die Fäden führt `WorkThreads`; angehaltene Arbeit fällt aus dem Takt |
| `ProcessKernel.kt` · `claimGroup`, `finishExpiredLease` und `ProcessClaimPlanner.kt` · `verifyExpiredLease` | update | Grenze der Gruppe und Platz wie bei der Neuberechnung. Die Grenze folgt der Fälligkeit, die Sperrfolge danach der Kennung. `more` erfasst bearbeitbare Einheiten hinter der Grenze. |
| `ProcessWaitingSteps.kt` · `settleBranches` | ergänzen | Bei W3 allein die Entscheidung über das gespeicherte Ergebnis als ungezählt kennzeichnen. `ProcessWorkerThreadsTest.kt` löst den Fehler im Lesen dieses Ergebnisses aus. |
| `StepDeferralSignals.kt` in `blf-process` | update | Bei der Meldung nach dem Commit die Ausnahme des Adapters je Aufruf verwerfen und den `Error` unverändert weitergeben. |
| `ProcessUnavailableStandTest.kt` in `blf-testing` | ergänzen | W13e bis W13g bei Wiederholung ohne Übernahme, auch mit abgelaufener Lease oder gehaltener Lease einer anderen Instanz derselben Gruppe. |
| `ProcessStepDeferralErrorTest.kt` in `blf-testing` | neu | W13e nach Rückgabe des Versuchs mit der vorhandenen `ProcessDeferralWorld`, auch am Worker. |
| `PseudonymizationGroups.kt` in `blf-security` | ergänzen | Bei W2 allein `perform(scope, claim)` als gezählt kennzeichnen. Fehler der Übernahme davor oder der Restprüfung danach fallen unter W3. Die Gruppen bleiben unverändert. |
| `ProcessLifecycleTest.kt` | ergänzen | Nach dem Abschalten die weitere Instanz im Folgeaufruf prüfen. |
| `ProcessEmitEventTest.kt` | ergänzen | Nach W14a beendet ein Aufruf die erschöpfte Instanz und führt die später fällige aus. Der Fall legt die Folge der Fälligkeit fest. |
| `RecalculationRunnerClaimTest.kt` | unverändert | Der Fall zur erschöpften Lease gilt nach W14a in seiner Fassung vor diesem Slice. |
| `PseudonymizationRunWorker.kt`, `PseudonymKeyWork.kt`, `IssuerRejectionWorker.kt` | update | Kennzeichnung am Lauf mit Lease und am Abgleich auseinanderhalten, Fehlerbehandlung beider Worker. Bei `ALL_TENANTS` überlässt `PseudonymKeyWork` die Fehlerfolge `TenantRun` aus A (W13d). |
| `PseudonymizationRunWorkerTest.kt`, `PurgeGroupsTest.kt`, `PseudonymKeyWorkTest.kt`, `IssuerRejectionWorkerTest.kt`, `ProcessWorkerThreadsTest.kt` | prüfen und ergänzen | B17 bis B19 aus 739, W1 bis W3, W6, W7, W9, W11 bis W13 je betroffener Arbeit |
| `ProvisioningWorker.kt`, `OrderProcessor.kt` | update | Behandlung in `runOnce`; Kennzeichnung |
| `WorkerBinding.kt` in `komposition` der Referenzanwendung | neu | Sperre des Replikats, Log mit Beobachtungsadapter und Rückruf mit Status 1 an einer Stelle für beide Kompositionen. Je Worker-Typ eine Form von `bind`, weil die Worker keinen gemeinsamen Typ haben. |
| `Basiskomposition.kt`, `BlfModelComposition.kt` | ändern | Jede Worker-Fabrik bindet über `WorkerBinding`. Das umfasst auch `BlfModelComposition.worker()`. Die austauschbare Stelle ist der Parameter `endJvm` beider Konstruktoren, ohne Angabe `Runtime.halt`. `close` beendet die Momentwerte des Replikats. |
| `WorkerErrorCompositionTest.kt`, `WorkerProbe.kt` und `HaltChild.kt` im Testquellsatz der Referenzanwendung | neu | W10 und W12a an beiden Kompositionen. Die Probe wirft beim Verbindungsbezug der gewählten Arbeit. Den Standard `Runtime.halt` belegt eine eigene JVM je Komposition mit Exit 1 ohne Lauf ihres Shutdown-Hooks. Die Kindprozesse starten in `make test` ohne Netz und Datenbank. |
| Tests: `RecalculationWorkerTest.kt`, `ProcessWorkerTest.kt`, neue Klassen in `blf-model`, `blf-security` und `open-iam-provisioning` | neu / update | Zellen |
| `docs/user/auftraege-und-warteschlangen.md`, `docs/user/komposition.md` | ändern | Weiterlauf, Stopp je Arbeit im Replikat, Rückruf, Neustart und Metriken nach Fehlerart, Versuche beim Abschalten und Pseudonymisierungslauf mit Lease |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/Hintergrundarbeit.kt` | ändern | Beispiel und Abdruck in `docs/user/komposition.md` zusammen nachziehen, insbesondere die Aussage zu `letzteFehler`. |
| `JvmProofPolicy.java` in `tools/repo/process-proof/` | update | Die Auswahl folgt den verschobenen Körpern: `ProcessClaimGroup` ganz, `ProcessKernel.verifyBudget`, `ProcessClaimPlanner.verify` und `ProcessClaimPlan.needsVerification`. Letztere trägt die Bedingung, die vorher im gehaltenen `plan` stand. Kein Eintrag entfällt. Mutationen je Körper: Sperrfolge, Abbruchentscheidung unter der Sperre, Marke, Aufschub, Audit, Grenze, Platz, Seitenfolge, Bedingung, Prüfung, Prüfplatz, Beenden. |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `tools/repo/process-proof/soll.tsv`, `stempel/` | update, soweit nötig | Matrix, Beschreibung der neuen Fälle, Sollform, Stempel aus den Läufen |

**Fäden und Rollen.** `RecalculationWorker.kt`, `PseudonymizationRunWorker.kt` und
`IssuerRejectionWorker.kt` erzeugen und starten ihre Fäden jeweils in `adapter.driving`, wie
`WorkThreads.kt` für den Prozessworker (`SPEC-279` Nr. 2 b), `SPEC-082` `ARCH-NEG-40`).
`WorkerLoop` verwaltet die Zuordnung unter derselben Sperre wie das Schließen.
Auf dem neuen Faden ruft erst der Worker den Driving Port auf. Der Port öffnet die Transaktion
auf diesem Faden. Der Wechsel nach W2 folgt der Rückkehr aus dem Port und übergibt weder eine
offene Transaktion noch eine laufende Prüfung beim Laden. Bei W13 tragen die aufrufenden Tests
den Nachweis der gemeinsamen Fälle aus `TenantFailureChecks`.

Die Behandlung steht einmal in `blf-model`, nicht je Worker: Jeder dieser Worker darf das Modul schon verwenden, auch
`open-iam-provisioning`. `OrderProcessor` übernimmt je Auftrag einzeln und braucht allein die Kennzeichnung.

Die Komposition hält die Sperre einer Arbeit für das Replikat über die Lebensdauer eines Workers
hinaus. Die Sperre gilt weiter für andere und neu erzeugte Worker desselben Replikats. An ihr hängt auch der
Momentwert: 1 je Arbeit, die das Replikat angehalten hat, gleich wie viele Worker sie melden. Er endet erst mit der
Komposition (`SPEC-486` Nr. 5 c), `SPEC-992`, `SPEC-993`). Ein anderes Replikat verwaltet Sperren und Werte getrennt.
Das Beispiel zur Hintergrundarbeit und sein Abdruck unterscheiden normale Ausnahmen vom
`VirtualMachineError` und vom übrigen `Error` mit und ohne Zählung. Sie nennen die Namensräume
`blf` und `iam` für `work.tenant.failed` und `work.halted` sowie die Bedingung für die Wiederaufnahme.

**Text für `docs/user/komposition.md`,** im Commit mit dem Code; er ersetzt den Absatz „Ein Schritt, der erst nach dem
Ende der Komposition fertig wird, …“ unter „Prozesse anhalten“:

> Ein Schritt, der erst nach dem Ende der Komposition fertig wird, hat keine Wirkung. Seine Übernahme läuft ab und
> zählt als Versuch. Sind Versuche übrig, führt ein anderes Replikat ihn danach aus. Schritte, die hinter einem
> anderen warteten, verlieren dabei höchstens diesen Versuch, nie den letzten. War es für den laufenden Schritt der
> letzte erlaubte Versuch, endet die Instanz `FAILED`, und ein Entzug bleibt aus. Erlauben Sie deshalb mehr als einen
> Versuch und wählen Sie die Frist länger als den längsten Schritt; so lange muss auch Ihre Plattform warten.

**Matrix nach Klassen.** „Anderer `Error`“ ist ein geworfener `LinkageError`. Jeder Fehler wird geworfen, nie ausgelöst.
Je Worker heißt: `RecalculationWorker`, `ProcessWorker`, `PseudonymizationRunWorker`, `IssuerRejectionWorker`.
Für den Worker ohne eigenen Faden gilt W8.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| W1 | `OutOfMemoryError` und `StackOverflowError` aus `runDue`, je Worker, mit und ohne `onFatal` | `onFatal` genau einmal mit demselben Fehler; danach kein Aufruf von `runDue`, und alle Fäden enden; ohne Rückruf endet allein der Worker | Unit | Faden läuft weiter; Rückruf je Faden; `StackOverflowError` wie ein anderer `Error` |
| W2 | anderer `Error` aus einer Einheit mit Lease: `RECALCULATION`, `PROCESS_STEP`, `PSEUDONYMIZATION_RUN` (Lauf mit Lease, B17 aus 739), `PROVISIONING_ORDER` vor und nach dem ersten schreibenden Aufruf; dazu die Kennzeichnung eines früheren Aufrufs; derselbe `Error` als Objekt danach ohne Zählung | die Arbeit läuft weiter; die Einheit kommt nach Ablauf der Lease wieder und endet nach ihrer Höchstzahl (`QUARANTINED` bzw. `FAILED`); der zweite Aufruf hält an | Unit | Arbeit hält an; Ablauf zählt nicht; Kennzeichnung bleibt stehen |
| W3 | anderer `Error` ohne Zählung, je ein Fall: `RULE_ACTIVATION`, `RECALCULATION_CATCHUP`, `EVENT_PROCESSING`, `BRANCH` in `PROCESS_STEP`, `PROCESS_WAKE`, `PROCESS_ABORT`, `PROCESS_CLEANUP`, `ISSUER_REJECTION_SUMMARY`, Abgleich des Schlüsselbestands; dazu `RECALCULATION` und `PROVISIONING_ORDER` vor der Übernahme; dazu ein Aufruf mit zwei Mandanten: `Error` in A mit Zählung, in B ohne, und umgekehrt | kein zweiter Aufruf dieser Arbeit; die übrigen Arbeiten desselben Workers laufen weiter; die Arbeit hält an, sobald ein `Error` ohne Zählung dabei ist | Unit | Einheit ohne Zählung fortsetzen; ganzer Worker hält an; fehlende Kennzeichnung gilt als gezählt; allein der erste `Error` entscheidet |
| W4 | A, B und C in einer Übernahme, A wirft bei jedem Lauf, je `LinkageError` und `StackOverflowError` (danach neuer Worker auf demselben Bestand); C trägt einen Entzug; für `RECALCULATION` und `PROCESS_STEP`; dazu zwei Fäden auf demselben Bestand: A und B nach Ablauf zugleich fällig, A angehalten, daneben eine gewöhnliche Einheit D; eigener Lauf: A wirft einen `StackOverflowError`, ein zweiter Faden ruft `runDue` vor dem Rückruf auf | der erste Aufruf endet bei A, B und C laufen nicht; nach Ablauf der Lease je eigene Übernahme, B und C wirken und haben je einen Versuch verloren; A endet nach seiner Höchstzahl; mit zwei Fäden beginnt B nicht, solange A läuft, D läuft; kehrt A nicht zurück, beginnt B nach Ablauf der Lease von A; im eigenen Lauf wird B nicht übernommen | Unit | Gruppe trotz abgelaufener Lease; Einzelübernahme allein für A; kein Platz; Platz bis zur Rückkehr; `more` zählt B; Platz nach einem `VirtualMachineError` frei |
| W5 | verbrauchte Versuche, letzte Lease abgelaufen, die erneute Prüfung wirft je `LinkageError` und `StackOverflowError`; für `RECALCULATION`, `PROCESS_STEP` und `advance`; daneben eine zweite fällige Einheit; eigener Lauf: Die zweite Transaktion scheitert; eigener Lauf: Zwischen beiden Transaktionen stellt ein anderer Aufruf die Einheit nach `PENDING` zurück, oder der Mandant wird gesperrt; eigener Lauf mit zwei Fäden: Die Prüfung ist angehalten, daneben ist eine Einheit mit abgelaufener Lease fällig; dazu: Die angehaltene Prüfung kehrt nicht zurück; eigener Lauf: Die weitere Transaktion wirft einen `LinkageError` | die Einheit ist beendet, ohne Ereignis einer Ladeabweisung; der `Error` verlässt den Aufruf, `LinkageError` als gezählt; der nächste Aufruf übernimmt die zweite, die keinen Versuch verloren hat; im eigenen Lauf prüft der nächste Aufruf erneut; zurückgestellt oder gesperrt: Die Einheit bleibt; mit zwei Fäden beginnt die andere erst nach dem Ende der Prüfung samt weiterer Transaktion; kehrt die Prüfung nicht zurück, beginnt die andere nach `ORDER_LEASE_DURATION`; nach dem `LinkageError` der weiteren Transaktion ist der Platz frei | Unit | `Error` ohne Beenden; erneute Prüfung in der zweiten Transaktion; `VirtualMachineError` ausgenommen; Vergleich allein auf `leaseVersion`; Prüfung belegt keinen Platz; Platz endet vor der weiteren Transaktion; Platz bis zur Rückkehr der Prüfung; Platz nach einem Fehler der weiteren Transaktion belegt |
| W6 | `RecalculationWorker` mit zwei Fäden: a) beide zugleich mit `OutOfMemoryError`; b) einer damit, der andere in einem laufenden Aufruf; c) beide zugleich in einer Arbeit, die angehalten wird; a) bis c) ebenso für die Fäden des `ProcessWorker` | a) ein Rückruf; b) der Rückruf wartet nicht auf den anderen Faden; c) nach dem Anhalten beginnt kein Faden sie mehr, ein laufender Aufruf endet | Unit | Rückruf nach dem Warten; Anhalten je Faden |
| W7 | `onFatal` a) ruft `close` des Workers, b) wirft; c) das Schreiben der Logzeile wirft; d) das Anhalten der Fäden wirft | a) kehrt zurück; b) der Worker ist beendet; c) der Rückruf läuft dennoch; d) Zeile und Rückruf folgen je einmal mit dem ersten Fehler, ein weiterer Aufruf der Arbeit unterbleibt | Unit | `close` wartet auf den eigenen Faden; Log vor dem Rückruf ohne Schutz; Anhalten ohne Schutz |
| W8 | `ProvisioningWorker.runOnce`: `OutOfMemoryError`; anderer `Error` mit und ohne Lease; danach ein weiterer Aufruf | 0 bearbeitet, keine weitere Gruppe; mit Lease bearbeitet der nächste Aufruf wieder; ohne Lease und nach `OutOfMemoryError` ruft er `runDue` nicht mehr | Unit | `Error` erreicht den Aufrufer; angehaltene Arbeit läuft wieder an |
| W9 | Fortsetzen: Wartezeit, dann ein neuer Faden; `close` während der Wartezeit; Abbruch des Fadens | nicht vor der Wartezeit; nach `close` entsteht kein Faden; genau so viele Fäden wie vorher | Unit | sofortiger Neustart; Faden nach `close`; alter und neuer Faden zugleich |
| W10 | Geworfener `VirtualMachineError` an jeder Worker-Fabrik der Basiskomposition einschließlich `provisioningWorker()` und `pseudonymizationWorker()` mit Schlüsselverwaltung, dazu an `BlfModelComposition.worker()` | Jeweils genau ein Aufruf der ausgetauschten Stelle mit Status 1. Der Standard ist `Runtime.halt`. | Unit | Rückruf an je einer Fabrik entfernen, auch am Modell-Einstieg, `exit` statt `halt` |
| W11 | Logzeile bei W1, W2 und W3; der Fehler trägt einen Prüfwert als Nachricht und Ursache | eine Zeile je Fehler mit `operation` und `error` (`VIRTUAL_MACHINE_ERROR` bzw. `ERROR`), sonst weder Typ noch Nachricht noch Stapel; auch ohne Adapter | Unit | Typ oder Ausnahme im Log |
| W12 | Momentwert vor und nach dem Anhalten, zwei angehaltene Arbeiten, nach `close` des meldenden Workers, nach seinem Neustart im selben Replikat, zwei Worker desselben Replikats mit gleichzeitigem Fehler derselben Arbeit, nach dem Ende des Replikats, ohne Adapter | vorher kein Wert, danach je Arbeit genau ein Wert 1 mit `work`; `iam.work.halted` für `PROVISIONING_ORDER`; nach `close` und Neustart des Workers unverändert ein Wert und kein Aufruf der Arbeit; mit dem Ende des Replikats abgemeldet, ein späteres Anhalten meldet keinen mehr an; ohne Adapter ohne Wirkung | Unit | Zähler statt Momentwert; Name des Kerns für die IAM-Arbeit; Abmeldung beim Schließen des Workers; ein Wert je Worker; nach dem Ende des Replikats nicht abgemeldet oder neu angemeldet |
| W12a | Je Komposition eine Arbeit ohne Zählung anhalten, in der Basiskomposition auch die IAM-Arbeit vor Übernahme. Ein zweiter Worker existiert bereits, ein weiterer entsteht nach dem Schließen des ersten. Getrenntes Replikat und Neustart als Gegenläufe. | Nach dem Stopp kein neuer Aufruf der Arbeit durch beide Worker desselben Replikats, auch nach dem Schließen des meldenden Workers. Der Momentwert bleibt dabei genau einmal 1 und endet mit der Komposition. Laufende Aufrufe dürfen enden. Übrige Arbeiten laufen weiter. Das andere und das neu gestartete Replikat nehmen die Arbeit an. | Unit | Sperre je Worker führen, beim Schließen oder Erzeugen eines Workers zurücksetzen oder über Replikate teilen; Momentwert mit dem Worker abmelden; ihn beim Schließen je einer Komposition nicht abmelden |
| W13 | drei Mandanten, `LinkageError` in A; dazu in B eine Ausnahme; dazu in C ein zweiter `Error`; Gegenlauf `OutOfMemoryError` in A; je Arbeit mit `TenantRun` einmal | C läuft, der Aufruf endet mit dem `Error` aus A; allein B zählt einmal, für `PROVISIONING_ORDER` in `iam.work.tenant.failed`, für Kernarbeiten in `blf.work.tenant.failed`, jeweils ohne Eintrag im anderen Zähler. Im Gegenlauf beginnen B und C nicht | Unit | Abbruch bei A, `PERSISTENCE_UNAVAILABLE` statt `Error`, `VirtualMachineError` läuft weiter, IAM- und Kernzähler vertauschen oder beide erhöhen |
| W13d | `PSEUDONYMIZATION_RUN`, `ALL_TENANTS`, fälliger Abgleich und fällige Gruppe je Mandant. A wirft in `removeForms` mit Lease, B in `keys` vor der Übernahme. Ebenso mit vertauschten Fehlerorten. Zwei verschiedene `LinkageError`, B setzt unmittelbar vor dem Wurf das Unterbrechungszeichen. Gegenlauf ohne Zeichen. | Mit Zeichen sofort derselbe Fehler aus B, Zeichen gesetzt, C beginnt keinen Abgleich. Ohne Zeichen läuft C samt Gruppe, danach derselbe Fehler aus A. Im Gegenlauf am Worker gilt W3 in beiden Reihenfolgen. | Unit | B in ein leeres Ergebnis umwandeln und A werfen, Zeichen löschen, C trotz Abbruch beginnen, ohne Abbruch den letzten Fehler werfen oder allein den Fehler mit Lease werten |
| W13e | `PROCESS_STEP`, Meldung der gebuchten Wiederholung. Je `count` und `log` einzeln mit `IllegalStateException` und mit `LinkageError`, bei `TENANT` und `advance`. Gegenlauf mit `OutOfMemoryError`. | Bei Ausnahme beide Signale je einmal versucht, `processed` 1 bzw. `WAIT` mit dem gebuchten Backoff. Jeder `Error` erreicht den Aufrufer sofort als dasselbe Objekt. Nach dem Wurf kein weiteres Signal dieser Meldung. Die Buchung bleibt in allen Fällen erhalten. | Unit | Je Signal auch den `Error` verschlucken, den `Error` ersetzen, die Ausnahme durchlassen, beide Aufrufe zusammen abfangen, nach dem `Error` weiter melden, die Buchung zurücknehmen oder in `finishStepFailure` die im übergebenen Objekt noch sichtbare, bereits beendete Lease als gehalten werten |
| W13f | `PROCESS_STEP`, `ALL_TENANTS`. A meldet die Wiederholung, B hat einen fälligen Entzug. Der Adapter wirft in A je bei `count` und `log` einen `LinkageError`, im Gegenlauf einen `OutOfMemoryError`. Dazu der gewöhnliche Meldefehler zusammen mit einem anderen `LinkageError` am Schritt mit gehaltener Lease in einem weiteren Mandanten, in beiden Reihenfolgen. | B wirkt beim gewöhnlichen Fehler genau einmal, danach erreicht der erste `Error` unverändert den Aufrufer. W3 gilt auch im gemischten Fall. Beim VM-Fehler beginnt B nicht, sofort derselbe Fehler, am Worker W1. | Unit | Meldung außerhalb des Mandanten behandeln, VM-Fehler sammeln, allein den ersten oder letzten Fehler für W3 werten |
| W13g | `PROCESS_STEP`, `ALL_TENANTS`, Meldung in `claimDue`. In A trägt a) die nicht ladbare Instanz eine abgelaufene Lease oder b) allein eine andere Instanz derselben Gruppe eine gültige Lease. Je ein `LinkageError` bei `count` bzw. `log`. | Aufschub in A bleibt gebucht. Der Entzug in B wirkt einmal, danach derselbe Fehler. In beiden Fällen hält der Worker `PROCESS_STEP` an (W3), `blf.work.halted` ist dafür 1 (W12). | Unit | In `claimDue` a) jedes gesetzte `leaseUntil` der aufgeschobenen Instanz als gehalten werten oder b) die Lease einer anderen übernommenen Instanz der Gruppe zurechnen |
| W14 | Grenze der Gruppe: gewöhnliche Einheiten vor, zwischen und hinter einer mit abgelaufener Lease und einer mit letztem Versuch; `maxAttempts` 1; daneben eine unverändert gelassene | die Gruppe endet davor, `more` ist wahr, die einzelne läuft allein, in der Folge der Fälligkeit; die unverändert gelassene hält nichts auf | Unit | Einheit übersprungen statt Grenze; `more` falsch; Reihenfolge nach Kennung |
| W15 | geordnetes Abschalten, `PROCESS_STEP`, zwei Fäden: A, B und C sind in dieser Folge fällig, C trägt einen Entzug und steht vor dem letzten Versuch; ebenso mit C bei `maxAttempts` 1. A läuft über die Frist, B wartet hinter A; den zweiten Faden hält eine Instanz eines anderen Mandanten an. Danach arbeitet ein neuer Kern nach Ablauf der Leases weiter | beim Abschalten ist C nicht übernommen, `stepAttempts` von C ist vor seinem Lauf unverändert, sein Entzug wirkt; A und B haben je einen Versuch verloren und laufen je allein | Unit | Grenze vor dem letzten Versuch entfällt: C endet beim Abschalten `FAILED` |

**W5 am Beginn der Prüfung und nach ihrem Rollback.** Für Neuberechnung, Prozessgruppe und
`advance` zwischen Fälligkeitszeitpunkt und Prüfung die Uhr vorstellen. Eine zweite abgelaufene
Lease bleibt bis unmittelbar vor Ablauf von `ORDER_LEASE_DURATION` ab Prüfungsbeginn liegen und
ist mit Ablauf der Frist bearbeitbar. Die Prüfung beginnt mit der Leseprobe am ausgewählten
Kandidaten. Eine echte Übernahme behält ihre eigene Lease. Gegenprobe je Eingang mit Fristbeginn
bei der Suche. Nach dem Rollback den Mandanten sperren, beim Prozess auch bei gleicher
`leaseVersion` den Stand ändern. Die weitere Transaktion lässt den Stand unverändert, der gleiche
Fehler verlässt den Aufruf. Gegenproben ohne Prüfung auf `ACTIVE` und mit bloßem Versionsvergleich.

**W5a, Fehler außerhalb von `runDue`.** `SPEC-486` Nr. 5 e) gilt allein für `runDue`, f) auch für `advance`. Die
dauerhafte Sperre des Platzes nach einem `VirtualMachineError` gehört deshalb allein zum Weg von `runDue`. Auf dem
anderen Weg ist der Platz nach dem Aufruf frei, und eine dauerhafte Sperre aus `runDue` hält ihn nicht auf. Dasselbe
gilt für die Übernahme mit `claim` des Prozesskerns und der Neuberechnung, die ohne Worker aufgerufen wird. Die
Neuberechnung hat keinen Eingang wie `advance`.

| Lauf am selben Kern bzw. Läufer | Erwartung | Rote Mutation |
|---|---|---|
| Schritt wirft in `advance` je Versuch `StackOverflowError`, danach `advance` nach Ablauf der letzten Lease | `FAILED` nach der Höchstzahl, wie mit `LinkageError` | dauerhafte Sperre auch bei `advance` |
| Prüfung nach dem letzten Versuch wirft `StackOverflowError` in `claim`, für `RECALCULATION` und `PROCESS_STEP`; danach `runDue` mit einer weiteren abgelaufenen Lease | die geprüfte Einheit ist beendet, `runDue` übernimmt die weitere | dauerhafte Sperre auch bei `claim`, je Läufer |
| derselbe Fehler in `runDue`, je Läufer; danach `runDue` und `advance` bzw. `claim` | `runDue` lässt die weitere abgelaufene Lease unverändert, ohne Rest; der andere Weg nimmt sie | Platz nach `runDue` wieder frei; Sperre aus `runDue` gilt für den anderen Weg |

**W14a, Einheiten ohne Übernahme.** Eine Einheit, die der Aufruf ohne Übernahme abschließt oder unverändert lässt,
bildet keine eigene Gruppe und steht keiner im Weg (`SPEC-486` Nr. 5 e)). Abgeschlossen sind verbrauchte Versuche mit
und ohne abgelaufene Lease, beim Prozess auch der vorgemerkte Abbruch, ungültige Urheber und das Ende eines
Warteschritts. Eine abgeschlossene Einheit belegt weiter eine Stelle der Gruppengröße (`SPEC-004` j)). Der Prüfplatz ist
nach gelungener Prüfung frei.

| Folge der Fälligkeit, je für `RECALCULATION` und `PROCESS_STEP` | Erwartung | Rote Mutation |
|---|---|---|
| gewöhnlich, verbraucht mit abgelaufener Lease, verbraucht ohne Lease, gewöhnlich | ein Aufruf bearbeitet alle, ohne Rest | je Läufer: verbrauchte Einheit bildet eine eigene Gruppe |
| verbraucht mit abgelaufener Lease, übrig mit abgelaufener Lease, gewöhnlich | der erste Aufruf beendet die erste, übernimmt die zweite allein und meldet Rest | je Läufer: abgeschlossene Einheit zählt als vorausgehende; Prüfplatz nach gelungener Prüfung belegt |

**Abgleich beider Arbeiten je Zelle.** Die
[Verifikation](../../../reviews/2026-12-31-slice-567-verifikation.md) fand mit
V-1 und V-2 zwei Zellen, die nur für `RECALCULATION` belegt waren. Die Tabelle stellt W4, W5, W5a, W14 und W14a für
beide Arbeiten nebeneinander. „Belegt“ steht für einen Fall in `RecalculationLeaseTest` bzw. `ProcessLeaseTest`, „neu“
für eine geschlossene Lücke.

| Zelle | Erwartung | `RECALCULATION` | `PROCESS_STEP` | Rote Mutation der neuen Fälle |
|---|---|---|---|---|
| W4 | je Fehlerart: nach dem Ablauf je eigene Übernahme, B und C verlieren einen Versuch, A endet nach der Höchstzahl | belegt | belegt | |
| W4 | nach einem `VirtualMachineError` übernimmt `runDue` keine abgelaufene Lease mehr | belegt | belegt | |
| W4 | neben dem belegten Platz läuft D, B wartet und zählt nicht zum Rest | belegt | belegt | |
| W4 (V-1) | A kehrt nicht zurück: B beginnt nach Ablauf der Lease von A, nicht vorher | belegt | neu | Platz ohne Ende |
| W5 | je Fehlerart beendet allein die geprüfte Einheit, die nächste verliert nichts | belegt | belegt, auch `advance` | |
| W5 | die weitere Transaktion scheitert: der Fehler der Prüfung bleibt, der nächste Aufruf prüft erneut | belegt | `runDue` belegt, `advance` neu | Fehler der Folge erreicht bei `advance` den Aufrufer |
| W5 | Mandant gesperrt: die Einheit bleibt | belegt | belegt, auch `advance` | |
| W5 | die Einheit ist zurückgestellt: sie bleibt | belegt | neu, auch `advance` | Vergleich allein auf `leaseVersion` |
| W5 | allein die Frist derselben Lease ist anders: die Einheit bleibt | neu | neu, auch `advance`; der frühere Fall änderte zugleich die Fälligkeit | je Arbeit: Vergleich ohne Frist |
| W5 | Platz ab Beginn der Prüfung für `ORDER_LEASE_DURATION` | belegt | belegt, auch `advance` | |
| W5a | je Eingang, wie dort | belegt | belegt | |
| W14 | die Gruppe endet vor einem letzten Versuch, auch bei `maxAttempts` 1 | belegt | belegt | |
| W14 (V-2) | die Gruppe endet vor einer abgelaufenen Lease mit übrigen Versuchen, diese läuft danach allein | belegt | neu | Grenze allein vor dem letzten Versuch |
| W14 | die Folge der Fälligkeit gilt auch gegen die Folge der Kennung | neu | belegt | Folge nach Kennung |
| W14 | eine unverändert gelassene belegt keine Stelle der Gruppe, vor und hinter der übernommenen | belegt | neu | ausgelassene zählt zur Gruppengröße; hinter voller Gruppe als Rest |
| W14 | eine unverändert gelassene zählt für einen letzten Versuch nicht als vorausgehende | neu | neu | je Arbeit: ausgelassene zählt als vorausgehende |
| W14a | beide Folgen der Tabelle oben | belegt | belegt | |

**Gesteuerter Ablauf statt Wartezeit.** Kein Fall mit genauer Zahl der Aufrufe oder Zeilen hängt an der Dauer eines
Aufrufs. Führt der Prozessworker zwei Fäden, hält die Probe den zweiten in `PROCESS_ABORT` fest, bis der erste Schritt
gemeldet hat. Das betrifft `ProcessLeaseTest`, `WorkerSignals.checkStopped` mit `ProcessStepDeferralErrorTest` und
`ProcessUnavailableStandTest` sowie `WorkerErrorTest`. Beleg: Mit eingebauter Verzögerung über dem Abstand des Workers
im ersten Aufruf bleiben alle Fälle grün, und die Mutationen „Arbeit läuft weiter“ bleiben rot.

**W9 mit überlappenden Aufrufen.** Nach einem gezählten Fehler scheitert der früher begonnene
Aufruf mit einer Ausnahme. Sein kürzeres Backoff verkürzt die Wartezeit des Fadenwechsels nicht.
Den Zeitpunkt vor und an der Grenze an beiden Taktgebern prüfen. Gegenprobe je Taktgeber mit
unbedingtem Überschreiben des Termins. Für Unterbrechung und Schließen die Wartephase des
betroffenen Fadens abwarten. Die Pause reicht über die Frist des Tests hinaus. Die Rückkehr
erfordert den Abbruch, der Aufruf erhält keinen Nachfolger.

**W13d bis W13g konkretisieren W13 in B.** Jede Variante erhält einen frischen Bestand und eigene Fehlerobjekte.
Die Reihenfolge folgt den Mandantenkennungen. Zähler und Log für gescheiterte Mandanten bleiben in diesen Fällen
leer. Die Fälle prüfen am Port die Fehleridentität und beim Abbruch das Zeichen.
W1 und W3 prüfen die Folgen gesondert am Worker.

- **W13d** in `PurgeGroupsTest` legt aktive Mandanten samt `PURGE_KEY_FORMS` ohne vorgezogenen Abgleich an.
  Aufrufe des Providers und der Gruppe getrennt erfassen. Beim Fehler in `keys` bleibt der Lauf unverändert
  fällig. Beim Fehler in `removeForms` bleibt die Lease belegt, die Gruppe wirkt nicht. Beim Abbruch bleibt
  auch C unverändert. Das Zeichen vor dem Aufräumen prüfen und in `finally` löschen. B17 und B18 aus 739
  bleiben erhalten, ebenso B19 mit `InterruptedException` beim Lesen der Schlüssel.
  Dort bleibt es beim Ergebnis `WorkResult(1, true)` und gesetztem Zeichen vor der Gruppe.
- **W13e** prüft `claimDue` und `advance` sowie `finishStepFailure` über beide Aufrufe.
  In `ProcessUnavailableStandTest` fehlt die Deklaration wie in M14 aus 775. In
  `ProcessStepDeferralErrorTest` scheitert die Anwendung des Befehls wie in D8 aus 633
  mit `PSEUDONYMIZATION_UNAVAILABLE`. Der Adapter wirft gezielt beim Zähler
  `blf.process.step.deferred` bzw. beim zugehörigen Logeintrag. In beiden Aufbauten die erste Buchung
  ohne Jitter prüfen. Der Schritt wartet, `stepAttempts` ist wie vor dem Durchlauf, `stepDeferrals` ist 1
  und `nextRunAt` liegt zwei Sekunden nach der festen Uhrzeit. Vor der Übernahme bleibt die Lease
  unverändert, nach Rückgabe des Versuchs ist sie frei. Der Entzug hat keine Wirkung. Ein erneutes
  `advance` vor Fälligkeit liefert `WAIT` ohne neue Buchung oder Meldung. Die Wiederholung durch eine
  Engine nach `SPEC-454` Nr. 5 bleibt Sache des Adapters. Die direkte Weitergabe bei `advance` folgt
  aus der gemeinsamen Schrittausführung nach Nr. 7 und der Unterscheidung zwischen Ausnahme und
  `Error` in `SPEC-382` Nr. 1 b).
- **W13f** nutzt den Aufbau mit fehlender Deklaration und einen ladbaren Entzug wie in M1 aus 775.
  Die Meldung gehört zur Arbeit im Mandanten und folgt dem Commit. Die Buchung aus W13e bleibt erhalten.
  Der Fehler trifft weder eine gehaltene zählende Lease noch die Prüfung nach `SPEC-486` Nr. 5 f).
  Für beide Buchungswege den `ProcessWorker` mit `ALL_TENANTS` prüfen. Beim gewöhnlichen Fehler hält
  er `PROCESS_STEP` an, die übrigen Arbeiten laufen weiter (W3). Beim VM-Fehler endet er nach W1.
  Für `advance` entfällt der Workerweg.
  M18 an `TenantRun` betrifft die Meldung über einen gescheiterten Mandanten außerhalb seiner Arbeit.
  W7 und W11 betreffen die eigene Logzeile des Workers.
- **W13g** läuft pro Variante einmal direkt am Port und einmal über den `ProcessWorker`.
  Einziger Fehler ist der Wurf bei der Aufschubmeldung von A. B hat wie in W13f einen fälligen Entzug.
  In A bleiben bei der nicht ladbaren Instanz alle Felder bis auf `stepDeferrals` und `nextRunAt`
  unverändert. Den Aufschub wie in W13e mit fester Uhr prüfen. Der Worker ruft `PROCESS_STEP` auch
  nach seiner Wartezeit kein zweites Mal auf. Die übrigen Arbeiten laufen weiter.
  - a) Wie in M5 aus 775 übernimmt der vollständige Kern die Instanz mit `claim` einmal. Die Uhr
    um `STEP_TIMEOUT` bis zum Ablauf der Lease vorstellen. Vor dem Aufruf ohne Deklaration prüfen,
    dass `leaseUntil` gesetzt und abgelaufen ist. Diese Lease, ihre Version und der bereits gebuchte
    Versuch bleiben erhalten. Keine weitere Instanz in A trägt eine Lease.
  - b) Wie in M2 aus 775 liegt neben der neuen Instanz ohne Deklaration ein später fälliger, ladbarer
    Entzug eines zweiten Pakets in A. Beide sind jetzt fällig und passen in die Gruppe. Es ist der
    erste von mehreren erlaubten Versuchen des Entzugs. Die Gruppe schreibt den Aufschub und die
    Übernahme des Entzugs zusammen fest. Beide Zeilen vor und nach dem Aufruf vergleichen. Der Entzug
    in A behält die gültige Lease und den ersten Versuch, ohne zu wirken. Die aufgeschobene Instanz
    bleibt ohne Lease.

**Gelesen wurden** für diese Fälle auch `SPEC-236` Nr. 4, `SPEC-124`, `SPEC-166`, `SPEC-684`,
`SPEC-454` Nr. 3 b) und c) und Nr. 5 sowie `SPEC-455` Nr. 2 b) und Nr. 4.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-486` Nr. 5, Einleitung: `Error` unverändert, Transaktion ohne Wirkung, Lease bleibt | W2 |
| `SPEC-486` Nr. 1 b) und c), `SPEC-1011` | W13a bis W13c in A, W13 je Arbeit in B einschließlich W13d bis W13g an `runDue` |
| `SPEC-124`, `SPEC-684`, `SPEC-455` Nr. 2 b) und Nr. 4, `SPEC-454` Nr. 3 b) und c) und Nr. 7 | W13e bis W13g für die Wiederholung ohne Versuch, D8 aus 633 und M14 aus 775 für die Signale |
| `SPEC-486` Nr. 5 a) bis c) bei der Meldung nach Commit über `runDue` | W1 und W3 mit W13e und W13f |
| `SPEC-486` Nr. 5 b) und c), `SPEC-992` bei der Meldung in `claimDue` | W13g mit W3 und W12 für die abgelaufene eigene Lease und die gehaltene Lease einer anderen Instanz |
| `SPEC-531` Nr. 1, `SPEC-1012` | W13 an `OrderProcessor` für `PROVISIONING_ORDER` |
| `SPEC-241` Nr. 2 a) und `SPEC-486` Nr. 5 b) und c) | W2 und W3 einschließlich der Unterscheidung Lauf und Abgleich, B17 bis B19 aus 739 mit W13 und W13d |
| Nr. 5, Kennzeichnung; ohne sie gilt c) | W2, W3 |
| `SPEC-486` Nr. 5 a), `SPEC-283` Nr. 7, Fäden, keine Einheit mehr, Zeile, Rückruf, `halt(1)`, ohne Rückruf | W1, W6, W7 sowie W10 an beiden Kompositionen |
| Nr. 5 b): Zeile, Wartezeit, neuer Faden, Ende über die Zählung; Worker ohne eigenen Faden | W2, W9, W11; W8 |
| Nr. 5 e), `SPEC-004` j), `SPEC-454` Nr. 7: eigene Gruppe, ein Platz je Replikat und Arbeit | W4, W5, W5a, W14, W14a, W15 |
| `SPEC-428` Nr. 7: Einheit mit Lease nach der Frist; `SPEC-486` Nr. 5 e): beim Abschalten | W15 allein für `PROCESS_STEP`, weil `RecalculationWorker.close` ohne Frist wartet; die Gruppengrenze für `RECALCULATION` belegen W4 und W14; letzter Versuch des laufenden Schritts: `ProcessLifecycleTest` (die Lease läuft ab) und W2 (Ende nach der Höchstzahl); Frist der Neuberechnung: Ausnahme, [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) |
| Nr. 5 f): Prüfung nach dem letzten Versuch, zweite Transaktion nur bei unverändertem Stand | W5, W5a |
| ebenda: `DOMAIN_PROVISIONING_ORDER`, Neuableitung, Quellenlauf | Ausnahme: [slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md), [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md); die Neuableitung trägt der Slice ihres Workers |
| Nr. 5 c): Arbeit hält an, übrige laufen; Neustart nimmt sie wieder auf | W3, W6, W8 sowie W12a an beiden Kompositionen |
| ebenda: Beginn eines Quellenlaufs, Probelauf | Ausnahme: [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) |
| Nr. 5 d), `SPEC-128` | W11 |
| `SPEC-531` Nr. 5, `SPEC-993` | W8, W12 und W12a |
| `SPEC-992`, `SPEC-455` Nr. 2 c) und Nr. 5 | W12 und W12a |
| DoD Anhalten der JVM / Fortsetzen oder anhalten / Meldung | W1, W6, W7, W10 / W2 bis W5, W8, W9, W12a, W13 bis W15 / W11, W12, W12a |
| Fitness Function [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) | Unit ohne Docker und Schemaableitung mit `make test`, Adapterkanten mit `make architecture-check`, Klassenpfad, DDL und Fallmenge der Integration gegen den Vertragsbericht in den bestehenden Integrationseinheiten. Stempelprüfung und E2E samt Matrix nach §2. Stufenzuordnung im Review, Belege der Slice-Closure in der Verifikation, Wellenprüfung bei der Wellen-Closure. |
| Fitness Function [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) | Beispiele und Mutationen mit `make spec-abdeckung-selbsttest`, Bestand mit `make spec-abdeckung`, Tag gegen Testrumpf im Review |
| Fitness Function [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) | E2E-Belege nach §2 und §7 bei der Closure. Die Verifikation wiederholt die Läufe nicht. Die Wellen-Closure prüft den Beleg. |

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
[slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md). Für B gelten die Pfadsperren unten.
Für die jeweils übergebenen Pfade darf kein anderer Lauf `ProcessKernel.kt`, `ProcessClaimPlanner.kt`,
`ProcessWorker.kt`, `RecalculationRunner.kt`, `OrderProcessor.kt` oder eine der beiden Kompositionen
in §3 beanspruchen oder diese Pfade ändern. Das betrifft insbesondere
[slice-785](../done/slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md) und
[slice-788](../done/slice-788-mandantensperre-waehrend-eines-provisionierungsauftrags-beachten.md).
[slice-745](../done/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md) und
[slice-711](../open/slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md) halten den Start nicht an. Das
[Planreview](../../../reviews/2026-12-25-slice-567-plan-review.md) ist eingearbeitet, und der Nutzer hat den Bau nach
Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-777 und slice-784.

**Start von A.** Neben 562, 699, 572, 799 und 791 gilt die Freigabe ausschließlich für §3 A.
Vor dem Anspruch liegen das unabhängige Planreview zum Parallelstart ohne blockierenden
Befund und der erneute Pfadabgleich vor. Der Planner prüft §3 und §4 aller laufenden Pläne auf `main`
und den Zweigen, `git diff --name-only main...<zweig>` und `git status --short --untracked-files=all`
in allen Arbeitsbäumen einschließlich der Prüfbäume und hält das Ergebnis hier fest. Die Kotlin-Pfade
und die vorausgesetzten Verträge aus §3 A sind frei. Der Anspruch liegt vor dem Bau auf `main`.
Ein eigener Implementer übernimmt den Slice in eigenem Zweig und Arbeitsbaum und wiederholt den Abgleich
vor dem ersten Code.

**Anspruch für A.** Nach dem [Planreview](../../../reviews/2026-12-30-slice-567-plan-review-parallel.md)
und der [Nachschau](../../../reviews/2026-12-30-slice-567-plan-review-parallel-r2.md) ohne offenen Befund
hat der Planner bei `e59fb2719` die Pläne auf `main` und in den Arbeitsbäumen von 562, 699, 572 und 799,
ihre Zweigdiffs, die Prüfbäume von 699 und die Kopien beider Planreviews erneut abgeglichen.
Die Änderungen an Standwahl und Prozessfortsetzung in 699 belegen keinen der Kotlin-Pfade aus A.
Beide Pfade sind frei. 791 A berührt keinen davon. Die Verträge für die Mandantenarbeit sind unverändert.
Auf den beiden Sensorpfaden gilt die Begrenzung auf die Angaben der eigenen Fälle.

**Sperre bis zur Übergabe.** A darf neben dem eigenen Plan allein die Dateien aus §3 A ändern.
In `harness/README.md` und `harness/sensors/test.md` gilt das nur für die eigenen Angaben im Fall-Commit.
Alle späteren Pfade sind benannt und bleiben ohne Anspruch. Gesperrt bleiben insbesondere gemeinsame Tests
und Fixtures, Ports, Signaturen, Komposition, JVM-Sollformen, gemeinsame Sensorfassung, Matrix und Stempel.
Kein Teil geht vorab auf `main`.

**Übergaben.** Vor jeder weiteren Etappe hält der Implementer hier die ausdrückliche Übergabe durch die
Koordination mit integriertem Hauptzweig-Commit und übergebenen Pfaden fest. Er übernimmt diesen Stand
in den eigenen Zweig und wiederholt den Abgleich für alle betroffenen Pfade einschließlich der Nachweise.
Bei fehlender Übergabe, geändertem Vertrag oder weiterer Überschneidung meldet er das vor der Änderung.
Die betroffene Arbeit ruht bis zur Klärung und zum erneuten Abgleich.

**Abgleich am 2026-12-30.** Bei `c329ab525` liegen die Vorgänger einschließlich 735, 785 und 788 in
`done/`. In den Plänen, Zweigdiffs und Arbeitsbäumen von 562, 699, 572 und 799 sind die beiden
Kotlin-Pfade aus A frei. `FrameworkLog`, `WorkResult` und die verwendeten Fehlerklassen bleiben gleich.
[slice-791](../in-progress/slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md) A hat eigene Kotlin-Pfade.
Die Überschneidung in den Sensoren beschränkt sich auf die eigenen Angaben.

**Abgleich des Implementers vor A.** Auf `main` bei `a56478e38` sind die beiden Kotlin-Pfade und ihre
Verträge frei. Geprüft sind §3 und §4 der laufenden Pläne auf dem Hauptzweig und den Zweigen von
562, 567, 572, 699, 791 und 799, ihre Zweigdiffs und die Arbeitsbäume einschließlich der Prüfkopien.
Die gemeinsamen Sensorpfade betreffen getrennte Fälle. Der Planentwurf zu 816 betrifft den E2E-Lauf.

**Start von B an den Workern.** Erst nach 562 und 699 in `done/` übernimmt B den
Prozesskern mit der Prozessfortsetzung aus 699 und die Fälle der Neuberechnung aus 562.
An `RecalculationRunner.kt` übergibt die Koordination die Änderung und den Import aus 791 nacheinander.
Der zweite übernimmt vor der Änderung den integrierten Stand des ersten.
Vor dem Einbau der Wiederaufnahme müssen W4, W5 und W14 grün und deren Mutationen rot sein. W15 bleibt geschuldet.

**Übergabe der Worker am 2026-12-31.** Die Koordination übergibt den Stand
`a49c6856ba03a388797b777d23da2dd094cb2b5c` auf `main` mit 562 und 699 in `done/`.
Freigegeben sind die Workerpfade aus §3 B mit gemeinsamer Behandlung in `blf-model`, dem
Prozesskern samt Prozessfortsetzung aus 699, `ProcessClaimPlanner.kt`, Neuberechnung samt
Fällen aus 562, Pseudonymisierung, Aussteller und Provisionierung sowie die zugehörigen Prüfungen.
`RecalculationRunner.kt` geht zuerst an 567, danach an 791. Die beiden Kompositionen mit
Worker-Fabriken, Konstruktorformen und ihren Tests, `Hintergrundarbeit.kt`, Anleitung und
gemeinsame Nachweise bleiben bis zur gesonderten Übergabe nach 572 und 799 gesperrt.

**Abgleich nach der Übernahme.** Auf dem integrierten Stand sind §3 und §4 der laufenden Pläne auf
`main` und den Zweigen, die Zweigdiffs und die Arbeitsbäume von 567, 568, 572, 699, 776, 791, 799
und 816 abgeglichen. Die Nennungen der Workerpfade in 776 und des Imports in 791 gehören zu späteren
Übergaben. 568 liest den Läufer. Für die eigenen Fälle werden allein die zugehörigen Sensorangaben
ergänzt. Die übrigen Sperren gelten weiter.

**Konkretisierung zu den Workern am 2026-12-31.** Die Koordination bestätigt die Kennzeichnung
in `PseudonymizationGroups.kt` an `perform(scope, claim)`. In `run` beginnt sie nach dem Commit
der Übernahme und endet vor dem Lesen des Rests. Bei unmittelbarer Quarantäne entfällt sie.
Die beiden genannten Prozessfälle betreffen die Fortsetzung der übergebenen Arbeit. Der erneute
Abgleich der Pläne, Zweigdiffs und Arbeitsbäume einschließlich 642 und der Prüfbäume ergibt für
diese Pfade keine Überschneidung. Die Koordination übergibt für W13 auch die Störungen in
`TenantFailureChecks.kt`, `ProcessUnavailableStandTest.kt` und `IamBackgroundWorkPortTest.kt`.
Die späteren Testpfade von 791 und 799 sind getrennt. Im `RecalculationRunner.kt` bleiben der
Einstieg `runDue` mit der Bereitschaftsprüfung und die dafür nötige vertragsneutrale Verdrahtung
572 vorbehalten. 567 bearbeitet nur die internen Stellen für die Übernahme, Ausführung und
Kennzeichnung. Die Übernahme des Stands von 572 wahrt diese Trennung. Für
`ProcessWaitingSteps.kt` hat die Koordination im übergebenen Prozesskern die Kennzeichnung der
Verzweigung bestätigt. Die übrigen Warteschritte bleiben unverändert. Der Abgleich der laufenden Pläne,
Zweigdiffs und Arbeitsbäume ergibt dafür keine weitere Belegung.

**Nacharbeit der Worker am 2026-12-31.** Die Koordination übergibt für W9 auch
`WorkRoundsTest.kt` und `RecalculationWorkerTest.kt`. Der Abgleich der laufenden Pläne auf
`main` und den Zweigen, der Zweigdiffs und Arbeitsbäume ergibt dafür keine weitere Belegung.
Die Pfadgrenzen für 572 und die späteren Übergaben an 642, 776 und 791 bleiben erhalten.

**Trennung der Rollen am 2026-12-31.** Die Koordination bestätigt die gemeinsame Steuerung und
den Start der Fäden in den vorhandenen Workerpaketen aus §3 B. Die geschlossene Menge der Module
mit zweiter Rolle bleibt unverändert. Alle betroffenen Dateien gehören zu den übergebenen
Workerpfaden.

**Übergabe beider Kompositionen.** Bis zur Übergabe bleiben `Basiskomposition.kt` und
`BlfModelComposition.kt` samt Fällen aus 572 B für diese Arbeit gesperrt. Erst nach 572 und 799 in
`done/` übernimmt B beide Kompositionen mit den Worker-Fabriken, Konstruktorformen, Tests,
`Hintergrundarbeit.kt`, Anleitung und gemeinsamen Nachweisen.
Die Folge 562 → 699 → 572 → 799 bleibt erhalten. Der jeweils andere Teil von B bleibt bis zu seiner
eigenen Übergabe gesperrt. Vor der Integration sind beide Übergaben und sämtliche Belege aus §2 nötig.

**Übergabe der Kompositionen am 2026-12-31.** Die Koordination übergibt den Stand
`fc11045b9e44016541c5bc1e4b41c18fd3f20bdd` auf `main` mit 562, 699, 572, 799 und 816 in `done/`.
Freigegeben sind `Basiskomposition.kt` und `BlfModelComposition.kt` mit Worker-Fabriken und
Konstruktorformen, `BasiskompositionTest.kt`, `BlfModelCompositionTest.kt`, die weiteren
Kompositionstests aus §3 B, `Hintergrundarbeit.kt`, `docs/user/auftraege-und-warteschlangen.md`,
`docs/user/komposition.md`, `tools/repo/process-proof/soll.tsv` und die gemeinsamen Nachweise
(Sensors, Matrix, Stempel). 791, 776, 568 und 642 ruhen. Der Import aus 791 in
`RecalculationRunner.kt` bleibt dort.

**Abgleich der Kompositionen.** Der Zweig enthält den übergebenen Stand. Im `RecalculationRunner.kt`
steht die Bereitschaftsprüfung aus 572 in `runDue` vor jeder Arbeit, die Übernahme aus 567 ist unverändert.
Geprüft sind §3 und §4 der laufenden Pläne, die Zweigdiffs gegen `main` und die Arbeitsbäume von
568, 642, 776, 791 und 798. Kein Zweigdiff berührt einen übergebenen Pfad außer den Sensorangaben
der eigenen Fälle. 798 legt neue Dateien unter `referenzanwendung/src/durchstich/` an und liest die
Basiskomposition. Die Nennungen der Kompositionen und der Sollform in den Plänen der ruhenden Slices gehören zu
späteren Übergaben.

**Übergabe der Auswahl des Prozessnachweises am 2026-12-31.** Die Koordination übergibt
`tools/repo/process-proof/JvmProofPolicy.java` für die verschobenen Körper der Übernahme samt Sollform. Nach ihrem
Abgleich nennt kein Zweigdiff gegen `fc11045b9` und kein laufender Plan von 568, 642, 776, 791 oder 798 die Datei. Die
Auswahl darf nicht schwächer werden.

**Nacharbeit zum Code-Review am 2026-12-31.** Das [Review](../../../reviews/2026-12-31-slice-567-review.md) widerlegt
die frühere Annahme, die Messung ende mit dem Worker. Die Spezifikation gilt vor dem Plan. Die Koordination gibt die
Änderung von W12, W12a und §3 frei. F-1 steht in W12 und W12a, F-2 in W5a, F-3 unter „Gesteuerter Ablauf“, F-4 in W7 d),
F-5 in der Anleitung und F-6 in W14a.

**Berührungen:**

- [slice-784](../done/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md) ändert dieselbe
  Übernahme. Seine Rücknahme eines Versuchs nach einer Sperre gilt vor der Frage, ob der letzte Versuch ansteht.
  Sein §6 übergibt, dass ein Abschalten auch nicht begonnene Schritte einen Versuch kostet (W15).
- `ProcessKernel` steht knapp unter der Grenze der Klassengröße (`SPEC-180`;
  [Review zu slice-784](../../../reviews/2026-12-25-slice-784-review.md), F-5). Der erste Slice, der die Klasse
  erweitert, zieht einen Teil mit eigener Aufgabe heraus, etwa das Ende einer abgelaufenen Übernahme.
- [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md): Die eigene Gruppe einer Activity und die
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
- Ein Abbruch nach einem früheren Fehler darf keine weitere Einheit beginnen. W13c und die Proben zum
  Abbruch in `TenantRunTest` bleiben erhalten. **Ausgang:** entfallen. Der Fall „fehlende Bereitschaft und Abbruch
  haben Vorrang vor einem früheren Error“ belegt W13c, W13d den Abbruch in der Gruppe der Pseudonymisierung. Die
  Mutation, die die Unterbrechung missachtet, wird rot
  ([Verifikation](../../../reviews/2026-12-31-slice-567-verifikation.md), Probe 14).
- Ein Fall mit `OutOfMemoryError` stört die JVM des Testlaufs, wenn er den Fehler wirklich auslöst statt ihn zu werfen.
  — **Ausgang:** entfallen. Jeder Fall wirft ein vorbereitetes Fehlerobjekt, keiner füllt den Speicher. Den Standard
  `Runtime.halt` prüfen eigene Kindprozesse mit Speicher- und Zeitgrenze (`HaltChild.kt`).
- `make process-proof-check` hielt den Körper der Prozessübernahme in `ProcessKernel.claimGroup` und die Bedingung der
  Prüfung in `ProcessClaimPlanner.plan`. Beide sind in diesem Slice verschoben. **Ausgang:** entfallen. Die Auswahl hält
  sie am neuen Ort (§3 B), ohne einen Eintrag zu verlieren.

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

**Läufe nach der Verifikation am 31.12.2026.** Die Fälle zu V-1, V-2 und den weiteren Lücken aus §3 ändern Testcode
außerhalb der Ausnahme nach `SPEC-542` Anm. 10 Nr. 6. Die E2E-Läufe auf `f65e06ab0` weiter unten gelten deshalb für den
Lieferstand nicht mehr. Rechner und Limits sind dieselben wie dort. Zeiten in MEZ.

| Lauf | Commit | Exit und Ergebnis |
|---|---|---|
| Zwölf Mutationen zu den neuen Fällen aus §3 | `bd9b55a5d` | Jede rot am Fall ihrer Zelle, Basis grün. |
| `make gates`, 16:49:16 bis 16:58:18 | `bd9b55a5d` | Exit 0. `make stempel-check` nannte danach drei Integrationseinheiten mit ungültigem Stempel. |
| `make -j1 contract-test integration-test`, 16:59:03 bis 17:04:51 | `bd9b55a5d` | Exit 0. 637 Vertragsfälle bestanden, fünf Einheiten `PASS`. |
| `make stempel-check`, danach `make spec-abdeckung` | `bd9b55a5d` mit den neuen Stempeln | Exit 0. Kein ungültiger Integrationsstempel. Matrix und Stempel stehen in `3881a0215`. |
| `make e2e-embedded`, 17:06:00 bis 17:39:02 | `3881a0215` | Exit 0. 478 Fälle bestanden, keiner übersprungen. Wartezeit 0,1 s, Laufzeit 1.982 s. |
| `make keycloak-e2e-embedded`, 17:39:02 bis 17:42:07 | `3881a0215` | Exit 0. 14 Fälle und ein Fall bestanden, keiner übersprungen. Wartezeit 0,1 s, Laufzeit 185 s. |
| `make gates` auf dem Endstand, 17:42:54 bis 17:45:45 | `7ec88419e` | Exit 0. Seit `3881a0215` ändert sich allein dieser Plan. |

- **Stand:** `3881a02157917b4a61e537641c7977ee06a9f7bc` enthält `main` mit `a28437292`. Alle drei Laufnachweise nennen
  diesen Commit, einen sauberen Baum und
  `artifactDigest` `sha256:9692baeff3ef6de378634fd0d46aaae0d5879efbc9afbb55513b9af1c8a9c7c8`.
- **`runId`:** `openiam-durchstich-1455810-13829`, `openiam-keycloak-2260656-17893`, `openiam-keycloak-2322502-20197`.
- **Verbrauch der Scopes:** Embedded mit 708 s CPU-Zeit und 6,2 s Drosselung, Keycloak mit 148 s und 3,8 s. Kein Prozess
  endete am Speicherlimit.
- **Zeitgleich:** Beide Targets liefen seriell und ohne weiteren E2E-Lauf. Neben Embedded liefen eine Mutation aus der
  ersten Zeile und fremde `make`-Aufrufe.
- **Keine Anrechnung** eines früheren Laufs, aus den Gründen am Ende dieses Abschnitts.

**Läufe vor der Verifikation am 31.12.2026.**
Rechner `legion7i16` mit 20 logischen CPUs und 32.580.616 KiB RAM. Zeiten in MEZ.

| Lauf | Commit | Exit und Ergebnis |
|---|---|---|
| `make -j1 contract-test integration-test`, 15:31:46 bis 15:37:41 | `cf9f81f58` | Exit 0. 637 Vertragsfälle bestanden, fünf Einheiten `PASS`. Archiv, Persistenz und Keycloak-Connector liefen neu. |
| `make spec-abdeckung`, danach `make stempel-check` | `cf9f81f58` mit den neuen Stempeln | Exit 0. Kein ungültiger Integrationsstempel. Matrix und Stempel stehen in `f65e06ab0`. |
| `make e2e-embedded`, 15:39:00 bis 16:16:03 | `f65e06ab0` | Exit 0. 478 Fälle bestanden, keiner übersprungen. Wartezeit 0,1 s, Laufzeit 2.223 s. |
| `make keycloak-e2e-embedded`, 16:16:03 bis 16:19:26 | `f65e06ab0` | Exit 0. `keycloakTest` mit 14 Fällen und `ganzerWegTest` mit einem Fall bestanden, keiner übersprungen. Wartezeit 0,1 s, Laufzeit 203 s. |
| `make gates`, 16:20:24 bis 16:23:39 | `2cda0fdc4` | Exit 0. Gegenüber `f65e06ab0` ist allein dieser Plan geändert. |

- **Stand:** `f65e06ab0bcc90581767d4ba3cfe1c6ae6690811` enthält `main` mit `a28437292`. Alle drei Laufnachweise nennen
  diesen Commit, einen sauberen Baum und
  `artifactDigest` `sha256:ec013cc65ef9cb9c858f1a5ed8f33a6a8879e9aa02b971b00fe3338acad76772`.
- **`runId`:** `openiam-durchstich-3988715-13663`, `openiam-keycloak-489218-1650`, `openiam-keycloak-530525-27003`.
- **Limits:** je Target ein Scope mit 6 GiB und 300 % CPU, dazu je Dienst PostgreSQL 1 GiB und 200 %, Keycloak 1,5 GiB
  und 200 %, ein Archiv 512 MiB und 100 %, der Generator 1 GiB und 100 %.
- **Verbrauch der Scopes:** Embedded mit 774 s CPU-Zeit und 3,9 s Drosselung, Keycloak mit 172 s und 4,8 s. Kein Prozess
  endete am Speicherlimit. Die Dienste sind nur in Stichproben alle 20 s erfasst.
- **Zeitgleich:** Beide Targets liefen seriell und ohne weiteren E2E-Lauf. Die Stichproben zeigen daneben fremde
  Aufrufe, darunter `make test`, `make full-check` und `make gates`. Welchem Arbeitsbaum sie gehörten, ist offen.

**Keine Anrechnung des Vorabtests.** Vor dem Code-Review lief `make e2e-embedded` auf `b4f0c501e`, vor der Nachschau auf
`5794b0fd4` (14:50:31 bis 15:21:40), beide mit Exit 0. Beide Läufe waren direkte Aufrufe ohne Stempel des Runners nach
[ADR-0242](../../adr/0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md), und der Commit hat gewechselt
(`SPEC-542` Anm. 10 Nr. 6 b) (2), (3) und (5)). Deshalb lief die ganze Folge auf `f65e06ab0`.

- **Was hat funktioniert:** Die gemeinsame Behandlung in `blf-model` trägt alle fünf Worker. W4, W5 und W14 lagen vor
  der Wiederaufnahme, wie in §4 verlangt. `make process-proof-check` hält die verschobenen Körper der Übernahme.
- **Was ging anders als geplant:**
  - Das [Review](../../../reviews/2026-12-31-slice-567-review.md) fand drei blockierende Befunde. Die Messung einer
    angehaltenen Arbeit endete mit dem Worker statt mit dem Replikat, so stand es auch im Plan (F-1). Ein
    `VirtualMachineError` in `advance` sperrte den Platz auf Dauer (F-2). Drei Fälle hingen an echter Zeit (F-3).
    Die [Nachschau](../../../reviews/2026-12-31-slice-567-review-r2.md) bestätigt die Korrekturen zu F-1 bis F-6.
  - Die [Verifikation](../../../reviews/2026-12-31-slice-567-verifikation.md) fand am Prozesskern zwei Zellen ohne Fall
    (V-1, V-2). Die [Nachverifikation](../../../reviews/2026-12-31-slice-567-verifikation-r2.md) bestätigt sie als
    behoben. Weil sich Testcode änderte, liefen beide E2E-Targets erneut.
  - Die Läufe von `make e2e-embedded` starteten direkt und liefen damit in einem Testprozess, auch die beiden an der
    Closure. Der [Budget-Runner](../../../developer/bauen-und-testen.md#embedded-mit-zwei-testprozessen) mit zwei
    Gruppen kam nicht zum Einsatz, weil weder der Auftrag noch die Rollen ihn nannten. Die Belege bleiben gültig.
    Ob der Runner zwei Gruppen gewählt hätte, ist nicht geprüft. Zwei Arbeiten in eigenen Zweigen, beim Abschluss
    noch nicht auf `main`, setzen hier an: `e2e-runner-in-rollen` nennt den Runner in den Rollen, slice-821 ändert die
    Bindung der Freigabe für zwei Gruppen.
- **Steering-Loop-Eintrag:**
  - Neuer Sensor: Die Fälle zu Fehlern der Worker, zu Übernahme und Platz laufen in `make test`,
    liegt in `harness/sensors/test.md`.
  - Neuer Sensor: Die Sollform hält `ProcessClaimGroup` und die Prüfung nach der letzten Lease,
    liegt in `harness/sensors/process-proof-check.md`.
  - Gelernt: Gilt eine Zelle für zwei Arbeiten, braucht jede ihren eigenen Fall und ihre eigene rote Mutation. Der Fall
    an der Neuberechnung blieb grün, während derselbe Bruch am Prozesskern unbemerkt blieb. §3 führt dafür die Tabelle
    „Abgleich beider Arbeiten je Zelle“. Die Klasse ist als `BEO-ALL/tragende-stelle-ohne-fall` schon verkörpert.
- **Beobachtungs-Register (`../observations/`):** je Klasse eine Datei `evidence/slice-567.md`.
  - Neu: `BEO-ALL/pflichtlauf-am-vorgesehenen-runner-vorbei` (direkter Aufruf der Embedded-Läufe) und
    `BEO-ALL/sperre-ohne-ausgang-auf-dem-zweiten-eingang` (F-2).
  - Wieder aufgetreten: `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest` (F-1),
    `BEO-ALL/flackernder-fall-unter-last` (F-3), `BEO-ALL/aufraeumen-endet-beim-ersten-fehler` (F-4),
    `BEO-ALL/anleitung-verweist-auf-nicht-sichtbare-daten` (F-5), `BEO-ALL/tragende-stelle-ohne-fall` (V-1, V-2) und
    `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` (2.167 Sekunden).
  - Ohne Eintrag: F-6 kostete allein zusätzliche Aufrufe und ist behoben, F-7 ist kein Mangel, F-8 ist durch die Läufe
    oben erledigt. `BEO-ALL/weitere-einheit-nach-fadenabbruch` trat nicht wieder auf.
- **Folge-Slices:** Keine neuen. Die Ausnahmen der Satztabelle tragen
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md),
  [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) und
  [slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).
  [slice-711](../open/slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md) bindet `EVENT_DELIVERY` an die
  gemeinsame Behandlung, [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) nutzt die
  Gruppengrenze. `RecalculationRunner.kt` geht nach der Integration an
  [slice-791](../in-progress/slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md).
- **Risiken aus §6:** Alle vier entfallen, Begründung dort. Keines bleibt offen.
- **Paarungen:** Bei diesem Abschluss geprüft. Beide Zielorte tragen `seit slice-567`, die genannten Folge-Slices liegen
  im Lifecycle, die genannten Kennungen liegen mit Beleg im Register. Das Kästchen in §2 setzt die Wellen-Closure.
- **Übernahme:** Die genannten Commits liegen im Zweig. Sie kommen ohne Rebase und ohne Squash auf `main`.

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

**Vorgelagert — offene Beobachtungen sichten:** [Register](../observations/README.md) am 2026-12-30
erneut gesichtet. `BEO-ALL/weitere-einheit-nach-fadenabbruch` betrifft W13c und §6.
Die verkörperte Regel `BEO-ALL/tragende-stelle-ohne-fall` gilt für jede Mutation in §3.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

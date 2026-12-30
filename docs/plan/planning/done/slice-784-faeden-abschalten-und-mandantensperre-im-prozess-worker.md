# Slice slice-784: Fäden, Abschalten und Mandantensperre im Prozess-Worker

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md) (Sperre des Mandanten)

**Berührte Spec-Stellen:** `SPEC-454` Nr. 3 c) und Nr. 7 · `SPEC-1010` · `SPEC-301` Nr. 1 f) · `SPEC-428` Nr. 2 und Nr.
7 · `SPEC-486` Nr. 1 — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-784.

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein angehaltener Schritt hält weder die Prozesse anderer Mandanten noch das Abschalten auf, und eine Sperre
des Mandanten kostet einen Schritt keinen Versuch, sodass ein Entzug nicht an ihr scheitert.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-297-plan-review-2.md), F-5): aus
[slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md). Beide Teile gelten für jeden Schritt und
brauchen keine Activity.

**Ist, gelesen am 2026-12-25:** `ProcessWorker` führt einen Faden; `close` wartet ohne Grenze auf den laufenden Aufruf.
Eine Übernahme, deren Lease nach einer Sperre des Mandanten abläuft, zählt als gescheiterter Versuch.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Activity, keine Plätze und keine eigene Gruppe für Activities —
  [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md).
- Kein `FrameworkLifecycle.shutdown` —
  [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) baut es. Hier endet der
  Worker mit der Frist und nennt
  die Zahl der noch laufenden Aufrufe, die `unfinished` aufnimmt.
- Keine Behandlung von `java.lang.Error` im Worker —
  [slice-567](../in-progress/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Fäden:** Der Worker führt `PROCESS_WORKER_THREADS` Fäden mit gemeinsamem Backoff und gemeinsamem Takt je Arbeit
      und endet mit der Frist. F1 und F3 bis F5 sind belegt.
- [x] **Sperre des Mandanten:** Sie zählt bei keinem Schritt als Versuch. F2 ist belegt.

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
- [x] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [x] `make gates` grün.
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

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `ProcessWorker.kt` in `blf-process` | update | Fäden, gemeinsames Backoff und gemeinsamer Takt je Arbeit, Abschalten mit Frist; keine Unterbrechung eines laufenden Schritts |
| `ProcessClaimPlanner.kt`, `ProcessTransitions.kt` | update | Übernahme nach einer Sperre des Mandanten geht vom früheren Wert von `stepAttempts` aus, vor jeder Prüfung der Höchstzahl |
| `WorkThreads.kt`, `LifecycleUnitOfWork.kt` in `blf-process` | neu | Fäden eines Workerlaufs mit Zeitquelle und Ende mit der Frist; Transaktionen des Kerns prüfen den Zustand vor dem Beginn und vor dem Festschreiben |
| `ProcessKernel.kt`, `ProcessClaimBooking.kt` | update | `locks` des Mandanten an die Planung der Übernahme, in `claimDue` und `advance`; Zustand der Komposition |
| `WorkRounds.kt` | update | Takt und Backoff für alle Fäden gemeinsam; `PROCESS_STEP` läuft in mehreren Fäden zugleich, `PROCESS_CLEANUP` in einem |
| `tools/repo/process-proof/`, `soll.tsv` | update, soweit nötig | Sollform des geänderten Übergangs; das Delta wird vor dem Fortschreiben gelesen |
| `Basiskomposition.kt` | update | `PROCESS_WORKER_THREADS` prüfen und übergeben; Frist beim Abschalten |
| `ProcessWorkerThreadsTest.kt`, `ManualWorkerTime.kt` (`blf-process`), `ProcessLifecycleTest.kt`, `ProcessTenantLockTest.kt` (`blf-testing`) | neu | F1, F3 bis F5 und F2, Stufe Unit |
| `WorkRoundsTest.kt`, `ProcessWorkerTest.kt`, `KompositionsStartTest.kt` | update | Takt über mehrere Fäden (F3); Zahl der Fäden und Abschalten über die Komposition (F1, F4, F5) |
| Fixtures und Tests, die `ProcessKernel` bauen | update | Zustand als Parameter; `ProcessWorld` mit Haltepunkt vor der Auswertung |
| `ProzessMandantensperreDurchstichTest.kt` unter `referenzanwendung/src/durchstich/` | neu | F2 |
| `Abschalten.kt` (Referenzanwendung), `AbschaltenTest.kt`; `ArchiveTransportTest.kt` | neu; update | Gemeinsame Frist mehrerer Worker; Abweisung der Hintergrundarbeit außerhalb von `READY`; jeder Teil endet, auch wenn ein anderer scheitert (F4) |
| `CalculationMessaging.kt`, `ArchiveTransport.kt` | update | Ab Beginn des Abschaltens keine Zustellung und keine Lieferung mehr (F4) |
| Plan [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) | update | übernimmt Frist und Zählung aller Worker und den sichtbaren Startfehler |
| `NeuberechnungTest.kt` | update | Beide Fäden des Beispiels laufen und enden mit der Komposition (F4) |
| `docs/user/auftraege-und-warteschlangen.md` | update | Sperre des Mandanten zählt nicht als Versuch |
| `docs/user/komposition.md`, `Hintergrundarbeit.kt` | update | Zahl der Fäden, Frist beim Abschalten |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/test.md`, `harness/sensors/durchstich.md`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (der Test hält Schritte über ein Double an, ohne Wartezeit):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| F1 | zwei Fäden, ein angehaltener Schritt von A, eine fällige Instanz von B; `PROCESS_WORKER_THREADS` 1 | B wirkt, bevor A weiterläuft; `INSTALLATION_CONFIGURATION_INVALID` | Unit | ein Faden; Wert nicht geprüft |
| F2 | `EVALUATE_RULE` und `APPLY_COMMAND` mit `END_ASSIGNMENT`, `maxAttempts` 1: Sperre des Mandanten nach der Übernahme, Aufheben vor und nach Ablauf der Lease; Gegenlauf: Sperre begann und endete vor der Übernahme, dann Absturz | der Schritt wirkt danach, `stepAttempts` 1; im Gegenlauf `FAILED` | Unit, E2E | Sperre zählt als Versuch; jede Sperre in `locks` zählt; Korrektur erst nach der Prüfung der Höchstzahl |
| F3 | zwei Fäden, eine Arbeit scheitert dauerhaft; dazu `PROCESS_CLEANUP` | zwischen zwei Aufrufen der gescheiterten Arbeit liegt das Backoff, gleich welcher Faden sie ruft; `PROCESS_CLEANUP` läuft je Abstand einmal | Unit | jeder Faden führt eigene Zeiten |
| F4 | Abschalten mit Frist, während ein Schritt angehalten ist, dahinter eine weitere fällige Instanz; er kehrt nach der Frist zurück; Gegenlauf: Er endet vorher; ein wartender Faden ohne Arbeit | endet mit der Frist und nennt einen laufenden Aufruf; der späte Schritt schreibt nichts fest, seine Lease läuft ab; keine neue Übernahme nach Beginn des Abschaltens; der angehaltene Faden wird nicht unterbrochen; im Gegenlauf wirkt der Schritt; ohne Arbeit endet es sofort | Unit | Warten ohne Grenze; später Schritt schreibt fest; Unterbrechung des Fadens; Übernahme während des Abschaltens |
| F5 | `runDue` und `advance` vor dem Bereitsein und nach dem Abschalten | `NOT_INITIALIZED`, keine Übernahme | Unit | Prüfung fehlt an einer der beiden |

Der `ProcessKernel` erhält den Zustand wie `RecalculationCatchup` und `EventProcessing` als Abfrage von der
Komposition. Er prüft ihn zuerst in `runDue` und `advance` und noch einmal in jeder Transaktion eines Schritts vor dem
Festschreiben. Bis zur Frist dürfen übernommene Schritte festschreiben; eine neue Übernahme beginnt schon vorher nicht
mehr.

Der Konstruktor von `ProcessKernel` ohne Zustand bleibt als verborgene Form erhalten und gilt als `READY`. Die
`Basiskomposition` beendet zuerst die Prozess-Worker bis zur Frist und erreicht `CLOSED`, bevor Archivtransport und
Brokerrollen enden; deren Ende begrenzt die Frist nicht, das bleibt bei
[slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md).

**Eingänge ab Beginn des Abschaltens** (nach dem [Review](../../../reviews/2026-12-25-slice-784-review.md), F-1):

| Eingang | Stand nach diesem Slice |
|---|---|
| Prozess-Worker, `processSteps` | keine Übernahme; laufende Aufrufe mit Frist |
| Brokereingang beider Rollen | `RETRY` ab dem Aufruf |
| Archivtransport | keine weitere Lieferung ab dem Aufruf |
| Neuberechnung über `worker`, Provisionierung über `provisioningWork` | neue Aufrufe `NOT_INITIALIZED` |
| Aktivierung, Nachholen, Ereignisse, Schlüsselabgleich, Objektbefehle | `NOT_INITIALIZED`, Bestand |

Grenze zu [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md): Ein schon
laufender Aufruf der vom Aufrufer gestarteten Worker geht noch durch seine Mandanten; `close` hält ihn nicht an und
zählt ihn nicht. Dasselbe gilt für `RecalculationRunner`, wenn der Aufrufer ihn ohne `worker` direkt ruft. Der Aufrufer
beendet diese Worker vor der Komposition, wie es das Beispiel `Hintergrundarbeit` zeigt. Frist und Zählung über alle
Worker gehören zu `FrameworkLifecycle.shutdown`; der DoD-Punkt „Abschalten aller Worker“ dort trägt sie.

**Rot gesehene Mutationen**, je in einer Wegwerfkopie des committeten Stands:

| Zelle | Mutation |
|---|---|
| F1 | ein Faden; Wert ungeprüft; die Komposition prüft oder übergibt die Zahl nicht |
| F2, Unit | Sperre zählt als Versuch; jede Sperre zählt nicht; ohne Unter- oder Obergrenze; Grenzen um den Gleichstand verschoben; Höchstzahl vor der Korrektur; `runDue` oder `advance` ohne `locks`; `stepDeferrals` immer 0 oder immer erhalten |
| F2, E2E | Sperre zählt als Versuch; jede Sperre zählt nicht; Höchstzahl vor der Korrektur |
| F3 | eigene Zeiten je Faden; älterer Erfolg verkürzt, älteres Scheitern verlängert das Backoff; `PROCESS_CLEANUP` neben sich selbst; mehrere Fäden mit Adapter |
| F4 | Warten ohne Grenze; Unterbrechung; neuer Aufruf oder neue Übernahme im Abschalten; später Schritt schreibt fest; Transaktion nach dem Ende; Zahl der laufenden Aufrufe fehlt; die Komposition erreicht `CLOSED` nicht, erst nach dem Ende der übrigen Teile oder wartet nicht auf den Worker; ein Faden endet beim Schließen nicht (Unit, E2E); Brokereingang, Archivtransport, Neuberechnung oder Provisionierung nehmen im Abschalten weiter an; volle Frist je Worker; zweites `close` wirkt; Abschalten wartet nicht auf das Fadenende; ein Fehler oder eine Unterbrechung lässt Teile offen; das Unterbrechungszeichen geht verloren; das Beispiel schließt die Prozesse vor der Komposition (E2E) |
| F5 | Prüfung fehlt in `runDue` oder in `advance`; die Komposition übergibt immer `READY` |

**Delta in `soll.tsv`:**

| Körper | Grund |
|---|---|
| `InstanceTransition.Claim`: Konstruktor, `attemptsBefore`, `taken` | Die Übernahme zählt ab dem Wert vor einer nicht gezählten; geschrieben werden dieselben Felder |
| `ProcessClaimPlanner.plan`, `ProcessKernel.claimPlan`, `claimGroup`, `advance`, `ProcessClaimBooking.claim` | Sperren des Mandanten bis zur Planung, `attemptsBefore` bis zur Buchung; `advance` prüft zuerst den Zustand |
| `ProcessKernel.<init>` | Zustand als Parameter, Transaktionen über `LifecycleUnitOfWork`, verborgene Form ohne Zustand |
| `retrying` | dieselbe Transaktion über `LifecycleUnitOfWork` |
| `applyWithRights`, `fail`, `finishExpiredLease`, `readLeasedDefinition` | Lesung des aktiven Mandanten als Funktion der Datei, damit die Klasse unter `SPEC-180` bleibt; Bedingung und Sperre gleich |
| `Basiskomposition.<init>` | Zahl der Fäden, Zustand statt Wahrheitswert; auf dem Stand von slice-743 mit der Kennung der Installation neu gebildet |

Keine Zeile gibt einem Körper eine neue Schreibung einer Prozesstabelle.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-454` Nr. 3 c), `SPEC-301` Nr. 1 f): Sperre des Mandanten zählt nicht, auch für die Höchstzahl | F2; Schritt `INVOKE_ACTIVITY`: Ausnahme, [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) A4 |
| `SPEC-454` Nr. 7, `SPEC-1010`: Fäden je Replikat, ungültiger Wert | F1 |
| `SPEC-454` Nr. 7: Plätze und Gruppe einer Activity | Ausnahme: [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) W2 bis W4 |
| `SPEC-454` Nr. 7: mit Prozess-Adapter führt der Worker keine Schritte aus | Bestand; die Zahl der Fäden gilt allein ohne Adapter |
| `SPEC-486` Nr. 1 b), Backoff nach einem gescheiterten Aufruf | F3; ein Faden: Bestand aus [slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) M15 |
| `SPEC-428` Nr. 7: Ende mit der Frist, offene Arbeit gezählt | F4; `FrameworkLifecycle`: Ausnahme, [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) |
| `SPEC-428` Nr. 2: `NOT_INITIALIZED` vor dem Bereitsein und nach dem Abschalten | F5 |
| [ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md), Fitness Function: „Eine Sperre des Mandanten zählt als Versuch“ | F2 |
| DoD Fäden / Sperre des Mandanten | F1, F3 bis F5 / F2 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) liegt in `done/`. Kein
Slice in `in-progress/` nennt in §3 `ProcessKernel.kt`, `ProcessWorker.kt`, `ProcessClaimPlanner.kt` oder
`ProcessTransitions.kt` (Ort: die Pläne in `in-progress/`). Das
[Planreview](../../../reviews/2026-12-25-slice-784-plan-review.md) ist eingearbeitet, und der Nutzer hat den Bau nach
Angabe des Koordinators am 2026-12-25 freigegeben. Er wartet weder auf
[slice-767](../open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md) noch auf
[slice-776](../in-progress/slice-776-driving-ports-im-kontext-einer-activity-sperren.md).

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) beginnt.

**Berührungen — sie halten den Start nicht an; wer als Zweiter auf `main` geht, zieht nach:**

- [slice-804](../done/slice-804-gehaltene-koerper-ohne-treffer-in-process-proof-check-melden.md)
  geht voraus: Benennt dieser Slice einen gehaltenen Körper um, meldet `make process-proof-check` den alten Eintrag.
- [slice-806](../done/slice-806-decideforauthorization-in-process-proof-check-halten.md) ändert
  `tools/repo/process-proof/soll.tsv`; er läuft nicht neben diesem Slice.
- [slice-642](../open/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md),
  [slice-648](../done/slice-648-entzug-im-zweifel.md),
  [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md),
  [slice-653](../open/slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md),
  [slice-699](../in-progress/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md),
  [slice-736](../done/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md) und
  [slice-767](../open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md) ändern `ProcessKernel.kt`; sie laufen nicht
  neben diesem Slice.
- [slice-567](../in-progress/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md)
  ändert `ProcessWorker.kt` und
  die Übernahme; er folgt diesem Slice und gilt für jeden Faden.
- [slice-699](../in-progress/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md),
  [slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md),
  [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) und
  [slice-653](../open/slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md) ändern
  `ProcessTransitions.kt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): F2 geht als eigener Slice voraus, weil er Entzüge schützt.
- `in-progress` → `open` (blockiert): Zwei Fäden brechen eine Zusage des Prozesskerns, die `SPEC-454` Nr. 7 nicht
  regelt; der Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Zwei Fäden rufen `BackgroundWorkPort` zugleich auf; eine Umsetzung, die das nicht verträgt, fällt erst hier auf. —
  **Ausgang:** entfallen. Der Worker ruft allein `ProcessKernel`; dessen gemeinsamer Zustand liegt in nebenläufigen
  Tabellen oder je Faden, und gleichzeitige Aufrufe gab es schon über mehrere Replikate (Review, Schwerpunkt 1).
- Ein geordnetes Abschalten kostet auch übernommene, noch nicht begonnene Schritte einen Versuch; beim letzten endet die
  Instanz `FAILED`, und ein Entzug bleibt aus. Das Abschalten gibt sie nicht zurück; dass ein wartender Schritt nie
  seinen letzten Versuch verliert, baut
  [slice-567](../in-progress/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md)
  (`SPEC-486` Nr. 5 e)). — **Ausgang:** weiter offen, Träger slice-567 (W15). Bis dahin rät die Anleitung zu mehr als
  einem erlaubten Versuch.
- Die Frist begrenzt allein das Warten auf die Prozess-Worker; das Ende von Archivtransport und Brokerrollen begrenzt
  sie nicht. Hängt eines davon, endet das Abschalten nicht. — **Ausgang:** weiter offen, Träger
  [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md), DoD-Punkt „Abschalten
  aller Worker“. Festschreiben kann der Prozesskern dann schon nicht mehr.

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

**Closure am 2026-12-25.** Mehrere Fäden führen die Prozesse aus, ein
angehaltener Schritt hält weder andere Mandanten noch das Abschalten auf, und eine Sperre des Mandanten kostet keinen
Versuch.

- **E2E und Matrix:** Der Slice ändert die Komposition; beide E2E-Targets sind geschuldet (`SPEC-542` Anm. 10 Nr. 7).
  Sie liefen auf dem gemeinsamen Stand mit
  [slice-771](../done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md), `09e5533b9`, mit Exit
  0: `make e2e-embedded` 318 Fälle, `make keycloak-e2e-embedded` 15. Vorher liefen `NeuberechnungTest`
  und `ProzessMandantensperreDurchstichTest` gezielt auf `e5174200c`, 16 von 16 Fällen grün.
  Die Matrix ist nach dem Einmischen neu erzeugt, 0 Befunde.
- **Was hat funktioniert:** Der Kern prüft den Zustand in jeder Transaktion vor dem Festschreiben
  (`LifecycleUnitOfWork`). Ein später Schritt wirkt deshalb nicht, ohne dass sein Faden unterbrochen wird. Die Sperre
  des Mandanten kommt ohne neues Feld aus: Verglichen werden ihr Beginn, die Übernahme und das Ende der Lease.
- **Was ging anders als geplant:**
  - Der Plan sprach vom Prozess-Worker. Die Frist ließ aber Brokereingang und Archivtransport bis zu 30 Sekunden weiter
    Arbeit annehmen (Review F-1). Jetzt nimmt ab dem Aufruf kein Eingang der
    Tabelle in §3 mehr an, ausgenommen der direkte Aufruf von `RecalculationRunner` (slice-522).
  - Nach F-4 wirkt ein zweites `close` nicht. Damit blieb offen, was ein Fehler im ersten übersprang (N-1). Jetzt endet
    jeder Teil, auch wenn ein früherer scheitert.
  - `make e2e-embedded` vor dem Review war auf `c118373f3` rot, 316 von 317: `NeuberechnungTest` erwartete den alten
    Fadennamen. Behoben in `f146bb1ad`.
- **Review und Verifikation:** [Planreview](../../../reviews/2026-12-25-slice-784-plan-review.md) eingearbeitet,
  [Review](../../../reviews/2026-12-25-slice-784-review.md) frei nach N-1,
  [Verifikation](../../../reviews/2026-12-25-slice-784-verifikation.md) frei nach V-1. F-1 bis F-4, F-6, N-1 bis N-3 und
  V-1 bis V-5 sind umgesetzt.
- **Lerneintrag, benannte Lücke:** Die Matrix nannte für das Abschalten den Worker, nicht die übrigen Eingänge und nicht
  den Fehler mitten im Abschalten. Verlängert ein Slice das Abschalten um eine Wartezeit, wirkt sie auf alles, was
  danach endet.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Ändert ein Slice das Abschalten, führt §3 jeden Eingang der
  Komposition mit seinem Stand ab dem Aufruf und je Teil den Lauf, in dem ein früherer scheitert.
- **Verkörpert:** nichts.
- **Beobachtungs-Register:**
  - Neu:
    [Abschalten erreicht nicht jeden
    Eingang](../observations/BEO-ALL/abschalten-erreicht-nicht-jeden-eingang/evidence/slice-784.md)
    (F-1) und
    [Aufräumen endet beim ersten
    Fehler](../observations/BEO-ALL/aufraeumen-endet-beim-ersten-fehler/evidence/slice-784.md)
    (N-1).
  - Beleg zu [Flackernder Fall unter Last](../observations/BEO-ALL/flackernder-fall-unter-last/evidence/slice-784.md)
    (V-1), [Tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-784.md) (F-6,
    V-2) und
    [Übergebener Befund ohne Träger](../observations/BEO-ALL/uebergebener-befund-ohne-traeger/evidence/slice-784.md)
    (N-3, V-3).
- **Folge-Slices:** keiner neu.
  - [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) trägt Frist und Zählung
    aller Worker, die Frist für Archivtransport und Brokerrollen und den sichtbaren Startfehler.
  - [slice-567](../in-progress/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md)
    trägt mit W15 den letzten Versuch
    eines wartenden Schritts beim Abschalten.
  - `ProcessKernel` steht knapp unter der Grenze der Klassengröße (F-5). Den Hinweis tragen slice-567,
    [slice-642](../open/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) und
    [slice-776](../in-progress/slice-776-driving-ports-im-kontext-einer-activity-sperren.md).
- **Drei Paarungen:** Anker entfällt, es ist keine Regel verkörpert. Folge-Slices und Belege im Register liegen vor. Die
  Prüfung der Wellen-Closure steht aus.
- **Risiken aus §6:** eines entfallen, zwei weiter offen mit Träger; Ausgänge dort.

### Läufe

| Target | Commit | Exit |
|---|---|---|
| `make e2e-embedded` vor dem Review, 316 von 317 Fällen grün | `c118373f3` | rot |
| `make solid-check`, `make process-proof-check`, `make test`, `make contract-test`, `make integration-test`, `make spec-abdeckung` | `b52fb3574` | 0 |
| `make stempel-check`, `make gates` | `b316acf90` | 0 |
| `make solid-check`, `make process-proof-check`, `make architecture-check`, `make test`, `make contract-test`, `make integration-test` auf dem gemeinsamen Stand | `d146a85f6` | 0 |
| `make stempel-check`, `make gates` auf dem gemeinsamen Stand | `30b9cff73` | 0 |
| `make e2e-embedded` | `09e5533b9` | 0 |
| `make keycloak-e2e-embedded` | `09e5533b9` | 0 |
| `make gates` auf `main` | `e60375221` | 0 |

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-process`, die
Referenzanwendung und eine Seite der Anwenderdokumentation.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/uebergebener-befund-ohne-traeger` und
`BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.

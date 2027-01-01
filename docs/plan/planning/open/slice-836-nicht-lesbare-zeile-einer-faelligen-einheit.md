# Slice slice-836: Nicht lesbare Zeile einer fälligen Einheit

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant). `wave-004-kern`
schließt ohne ihn.

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf)

**Berührte Spec-Stellen:** `SPEC-004` j) · `SPEC-005` Nr. 4 a) · `SPEC-124` · `SPEC-128` · `SPEC-441` Nr. 1 a), Nr. 6
und Nr. 9 (`PERS-CT-37`) · `SPEC-454` Nr. 3 b), Nr. 4 und Nr. 7 · `SPEC-455` · `SPEC-462` Nr. 6 a) und c) · `SPEC-486`
Nr. 1 d) · `SPEC-684` · `SPEC-1016`. Die Texte liegen auf `main`; der Slice baut sie.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Lässt sich die gespeicherte Zeile eines fälligen Auftrags oder einer fälligen Prozessinstanz nicht lesen, hält
sie die übrigen fälligen Einheiten ihres Mandanten nicht auf, und der Betreiber erfährt, welche Zeile es ist.
Ein Ereignis wirkt auf die übrigen Instanzen seiner Korrelation auch dann, wenn die Zeile einer Instanz nicht lesbar
ist, ihr Stand nicht lädt oder ihre Zuordnung ungeklärt ist; diese holt es nach.

**Heutiges Verhalten:** Eine nicht lesbare Zeile lässt den Mandanten scheitern. Jeder Aufruf trifft
wieder auf sie; spätere fällige Einheiten laufen nicht, auch keine, die etwas entziehen soll. `SPEC-004` j) verlangt für
Aufträge, dass keiner einen später fälligen aufhält.

**Warum ein eigener Slice:** `SPEC-486` Nr. 5 f) beendet eine Einheit nur, wenn ihre `leaseVersion` und ihr Zustand
unverändert sind. Beide fehlen, wenn die Zeile nicht lesbar ist. Der Ausgang von
[slice-837](slice-837-pruefung-nach-dem-letzten-versuch.md) passt deshalb nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ausnahmen nach dem Lesen der Zeile — slice-833 und slice-837.
- Ein Ausfall der Datenhaltung — er trifft nicht eine Zeile und bleibt ein Scheitern des Mandanten.
- Das Reparieren der Zeile — dafür ist der Betreiber zuständig.
- Die Anlage neuer Instanzen aus einem aktiven Stand, der nicht lädt — das Ersetzen des Stands liefert
  [slice-829](../in-progress/slice-829-beschaedigtes-regelpaket-durch-neuen-stand-ersetzen.md).
- Dieselbe Regel für Provisionierungsaufträge, fällige Zuweisungen und die Rollenneuberechnung — sie braucht eine eigene
  Festlegung; [slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Übrige Einheiten:** Neuberechnung, Prozessschritt und Abbruch bearbeiten die lesbaren fälligen Einheiten neben
      einer nicht lesbaren (NZ-1 bis NZ-3, NZ-5 bis NZ-8, NZ-10, NZ-11, NZ-16).
- [ ] **Sichtbarkeit:** Die nicht lesbare Zeile ist gemeldet, ohne ihren Inhalt zu nennen (NZ-4), und die
      Anwenderdoku nennt Erkennen und Beheben.
- [ ] **Ereignisse:** Keine laufende Instanz hält ein Ereignis für andere auf, und eine übergangene holt es genau
      einmal nach (NZ-9, NZ-9 G, NZ-12 bis NZ-15, NZ-17 bis NZ-25).

### Abnahme- und Closure-Pflichten

- [ ] §3 nennt je Zelle den Ausgang am Stand vor dem Bau (rot oder grün), und jede Zelle wird unter ihrer Mutation rot;
      die Satztabelle stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
      `make e2e-embedded` startet dafür über den Budget-Runner im Modus `auto` mit `--closure`; §7 nennt auch
      Betriebsart und Grund.
- [ ] `make gates` grün.
- [ ] Unabhängiges Review und unabhängige Verifikation mit Berichten unter `docs/reviews/`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben, oder §7 nennt, dass keine Beobachtung anfiel.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; die Sätze liegen auf `main` |
| `blf/ports/blf-api/src/main/` (`Persistence.kt`) | update | `StoredJob`; Rückgabe von `due` und `unfinished` |
| `PostgresRecalculationStore.kt`, `MemoryRecalculationStoreJobs.kt` | update | nicht lesbare Zeile als `StoredJob` ohne `job`; allein Fehler der Überführung fangen, nie Fehler des Lesens |
| `CheckedRecalculationStore.kt`, `RuleGraphCalculationPreview.kt` | update | Prüfung des Mandanten am `StoredJob`; nicht lesbarer Auftrag steht aus |
| `RecalculationRunner.kt` (`claimDue`, `hasDueJobs`) | update | übergehen wie einen unveränderten Auftrag, nicht in `more`; das Fenster je Runde verdoppeln, in beiden Lesungen |
| `ProcessClaimGroup.kt` (`dueRows`), `ProcessKernel.kt` (`readRemainingDue`, `advance`, Gruppe des Abbruchs) | update | je Zeile überführen, hinter ihr weiterlesen; die Restprobe darf nicht bei einer Zeile enden |
| `ProcessWaitingEvents.kt` | update | Instanz übergehen und fällig setzen statt scheitern, auch in `prepareEventAborts`; allein die zwei Codes aus dem Laden der Definition fangen; Audit je Stand einmal in die gelieferte Liste |
| `ProcessAwaiting.kt`, `ProcessClaimPlanner.kt`, `ProcessWaitingSteps.kt`, `ProcessTransitions.kt` | update | Nachholen vor der Beurteilung von `WAIT_FOR_EVENT`; Auswahl wie `forNewInstance`, erst Abgleich ohne `causes`, dann Überführung der fehlenden; jeder Ausgang schreibt die ergänzte Liste; nicht lesbarer Eintrag ergibt `ClaimDeferral`; `forNewInstance` übergeht ihn |
| `ProcessTransitions.kt`, `DispatchMaintenance` | update | Übergang, der allein `next_run_at` und `execution_pending` setzt, gebunden an Transaktion, Mandant und `instance_id` der gesperrten Zeile, ohne `ProcessInstance`; Bedingung `status` `RUNNING` und `next_run_at` gleich `wait_until` |
| `tools/repo/process-proof/soll.tsv`, bei Bedarf `JvmProofPolicy.java` | update | Sollform der neuen Schreib- und Lesewege; der neue Übergang steht als eigene zulässige Form, kein allgemeiner Schreibweg |
| `blf/testing/blf-testing/src/test/.../ProcessActivationTest.kt` | update | neue Erwartung, siehe unten |
| `EventProcessingTest.kt` | read | Ladeabweisung eines anderen `WaitingProcesses` behält Scheitern und Audit |
| `InMemory.kt`, `RecalculationClaimWindowTest.kt`, `CheckedRecalculationStoreTest.kt`, `RuleGraphCalculationPreviewTest.kt` in `blf-engine` | update | Umsetzungen des Ports in den Tests |
| `RecalculationStoreContract.kt`, `RecalculationStoreScope.kt`, `RecalculationStoreSupport.kt` | update | `PERS-CT-37` samt Eingriff der Fixture |
| Signal für `blf.work.row.unreadable` in `blf-engine` und `blf-process` | create | Zähler je Aufruf, Logeintrag höchstens einer je Replikat, Arbeit und Zeile in 300 s. Übergehen und Melden nutzt den gemeinsamen Baustein in `blf-model` neben `TenantRun.kt`, mit dem Namen des Zählers als Parameter; wer zuerst baut, dieser Slice oder slice-839, legt ihn an |
| Signaturstand der Ports | update | `make port-signaturen-schreiben` |
| Testquellen von `blf-engine`, `blf-process`, `blf-testing`, `blf-persistence-postgresql` | create, update | NZ-1 bis NZ-25 |
| `docs/user/auftraege-und-warteschlangen.md` | update | Erkennen und Beheben |
| `harness/README.md`, `harness/sensors/`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Zeilen der geänderten Targets, Matrix und Stempel aus den Läufen |

**Festlegung**

Die Zeile bleibt unverändert und fällig. Jeder Aufruf übergeht sie, bearbeitet die übrigen und meldet sie.
Erkannt wird sie daran, dass der Speicher sie mit Kennung geliefert hat, ihr Inhalt sich aber nicht in Auftrag oder
Instanz überführen lässt. Scheitert das Lesen selbst oder fehlt die Kennung, scheitert der Mandant wie bisher.

Ein Ereignis wirkt sofort auf die lesbaren Instanzen seiner Korrelation und ist damit abgeschlossen bzw. quittiert. Die
nicht lesbare holt es nach der Heilung aus `ExpectedEvent` nach, genau einmal. `RestingEvent` trägt das nicht: Es ist
noch nicht gebaut (slice-744), gilt für gesperrte Mandanten und entsteht nicht, wenn zur `eventId` schon ein
`ExpectedEvent` besteht; seine Verarbeitung wirkte aus demselben Grund nicht. Das Nachholen braucht weder Tabelle noch
Arbeit noch Port.

Dasselbe gilt für eine lesbare Instanz, deren Stand nicht lädt oder deren Zuordnung ungeklärt ist: Das Ereignis übergeht
sie, und sie holt es nach. Grenze: Das betrifft laufende Instanzen. Lädt ein **aktiver** Stand bei der Anlage neuer
Instanzen nicht, bleibt das Verhalten wie im Bestand.

**Wo das Ereignis nach `SPEC-041` i) entsteht:** `markWaiting` ergänzt es in der Liste der Audits, die `advance`
liefert; `ProcessEvents.append` schreibt sie als Letztes in der Transaktion, die das Ereignis abschließt, je Stand
einmal. `EventProcessing.auditRejection` schreibt dafür keines mehr, weil kein Fehler es erreicht; es bleibt für die
übrigen Ladeabweisungen. Ein Ereignis entsteht allein bei einer vermerkten `RejectedRulePackageLoad`, nicht bei
ungeklärter Zuordnung mit ladbarem Inhalt. Jede spätere Übernahme der Instanz schreibt wie bisher ihr eigenes.

**Passung:**

- slice-829 ändert den Katalog: Ereignisse über nicht ladbare frühere Stände in
  der Aktivierung und deren Abweisung. Die Spezifikation und `blf-process` ändert er nicht. Das sind eigene Vorgänge;
  doppelte Ereignisse entstehen nicht. Nach der Ablösung bleiben laufende Instanzen an ihren alten Stand gebunden: Sie
  holen das Ereignis nach, sobald er wieder lädt, oder brechen über `processAborts` ab. Beide Slices ändern `soll.tsv`;
  slice-829 geht voraus, sonst wird die Sollform nach dem Zusammenführen neu abgeleitet.
- Entscheidung aus slice-642 (`SPEC-457` Nr. 6 i)): bleibt. Ein fälliger Entzug wartet weiter, wenn sein Schritt die
  Frage nach den Eingängen stellt und ein fremder Stand nicht lädt. Die Verarbeitung eines Ereignisses stellt diese
  Frage nicht. Sie bringt die gesunde Instanz bis zu diesem Schritt; dort gilt die Entscheidung unverändert.

Die Übernahme braucht für das Nachholen keine Sperre auf die `correlationId`: Die Verarbeitung des Ereignisses hält die
nicht lesbare Zeile bis zum Commit gesperrt, die Heilung folgt also danach und die Übernahme findet den Eintrag. Eine
Vormerkung zwischen Lesen und Schreiben der Übernahme weist `lockUnchanged` als Konflikt ab.

**Lastenheft und ADR:**

- Lastenheft: [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
  [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) bleiben, der Ausgang verfeinert
  sie.
- ADR: keine. Komponenten, Abhängigkeiten und Zahl der Operationen bleiben; geändert ist die Rückgabeform zweier
  Operationen eines noch nicht veröffentlichten Ports. Im ADR-Bestand fand die Suche keine Festlegung dazu;
  [ADR-0159](../../adr/0159-ausweg-bei-fehlerhaften-vermerken-der-ablage.md) betrifft Vermerke der Ablage.

**Zellen:**

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| NZ-1 | drei fällige Aufträge, Zeile des ersten ohne gültiges `CauseSet` | die zwei übrigen im selben Aufruf bearbeitet, der Aufruf scheitert nicht, `processed` 2, `more` falsch; Zeile unverändert | a) Lesefehler beendet die Gruppe; b) Zeile zählt in `more` | Unit, Integration |
| NZ-2 | drei fällige Instanzen, Zeile der ersten nicht lesbar, eine übrige mit `END_ASSIGNMENT` | wie NZ-1, die Zuweisung endet genau einmal | wie NZ-1 | Unit, Integration |
| NZ-3 | mehr nicht lesbare Zeilen als die Gruppengröße, dahinter eine lesbare; je Arbeit | die lesbare im selben Aufruf bearbeitet; bei u nicht lesbaren Zeilen und Gruppengröße g liest die Übernahme der Neuberechnung unter 4·(u+g) Zeilen, ihre Restprobe unter 4·(u+1) | a) nicht lesbare Zeile zählt in der Gruppe; b) Fenster wächst je Runde um eine Gruppe | Unit |
| NZ-4 | NZ-1 und NZ-2 dreimal innerhalb von 300 s, einmal danach | Zähler steigt je Aufruf um 1 je Zeile; zwei Logeinträge mit `operation`, `tenant_id`, `job_id` bzw. `instance_id`; weder Inhalt noch Text der Ausnahme | a) Zeile still übergangen; b) Eintrag je Aufruf; c) Ausnahmetext im Log | Unit |
| NZ-5 | `TransactionFailed` beim Lesen; gelieferte Prozesszeile ohne `instanceId` | Mandant gescheitert, `blf.work.tenant.failed` um 1, `blf.work.row.unreadable` unverändert | jede Ausnahme gilt als nicht lesbare Zeile | Unit |
| NZ-6 | Auftrag und Instanz aus NZ-1 und NZ-2 in lesbaren Zustand zurückgesetzt, je eine mit Entzug | nächster Aufruf bearbeitet sie, Versuch 1, der Entzug wirkt genau einmal | Übergehen setzt Zustand, Versuch oder Lease | Unit, Integration |
| NZ-7 | `advance` mit nicht lesbarer Instanz | `WAIT` mit der Höchstwartezeit, keine Lease, kein Versuch, gemeldet | Ausnahme verlässt `advance` | Unit |
| NZ-8 | festgelegter Abbruch, zwei laufende Instanzen, eine nicht lesbar; danach lesbar | die andere bricht im ersten Aufruf ab, die Festlegung bleibt offen; danach bricht auch die zweite ab | a) Festlegung schließt; b) Gruppe scheitert | Unit |
| NZ-9 | zwei Instanzen einer `correlationId` warten, eine nicht lesbar; Ereignis trifft ein; danach lesbar | die lesbare läuft sofort weiter, das Ereignis ist abgeschlossen; die andere ist fällig und verbraucht es nach der Heilung genau einmal, auch nach erneuter Zustellung | a) Verarbeitung scheitert; b) Nachholen fehlt; c) Nachholen ohne Abgleich der `eventId` | Unit, Integration |
| NZ-9 G | PostgreSQL, zwei Verbindungen: a) die Verarbeitung hält die nicht lesbare Zeile, währenddessen Heilung und Übernahme; b) ein Ereignis wird zwischen Lesen und Schreiben der Übernahme vorgemerkt | a) Heilung wartet auf den Commit, danach wirkt das Ereignis genau einmal; b) Konflikt, die Wiederholung verbraucht es genau einmal | a) Verarbeitung sperrt die übergangene Zeile nicht; b) Schreiben ohne `lockUnchanged` | Integration |
| NZ-10 | Vorschau mit berechnetem Attribut, dessen Objekt einen nicht lesbaren offenen Auftrag hat | der Wert gilt als ausstehend | nicht lesbarer Auftrag zählt nicht als offener | Unit |
| NZ-11 | `PERS-CT-37` an Double und PostgreSQL | nach der Tabelle der Spezifikation | `due` lässt die Zeile aus oder endet mit einer Ausnahme | Vertrag, Integration |
| NZ-12 | wie NZ-9, Heilung nach `waitUntil`; a) `occurredAt` davor, b) danach; der Folgeschritt ist `END_ASSIGNMENT` | a) Ereignis erfüllt den Schritt, die Zuweisung endet; b) `FAILED` | a) Zeitpunkt des Nachholens zählt; b) Frist ohne Wirkung | Unit |
| NZ-13 | nicht lesbare Instanz versäumt zwei Ereignisse, nach der Heilung trifft ein drittes ein; zwei Warteschritte | die zwei frühesten nach `occurredAt` erfüllen die Schritte, jedes einen | das zuletzt eingetroffene gewinnt | Unit |
| NZ-14 | Empfang der Rolle `process` mit nicht lesbarer Instanz; danach Ereignis einer anderen Korrelation | beide verarbeitet, kein Fehler, neue Instanz aus dem ersten angelegt | `RETRY` statt Abschluss | Unit |
| NZ-15 | Heilung nach `expiresAt` | nichts nachgeholt, Ende nach Ablauf der Frist | abgelaufener Eintrag zählt | Unit |
| NZ-16 | Gruppe voll, dahinter a) nur nicht lesbare Zeilen, b) auch eine lesbare; je Arbeit | `more` a) falsch, b) wahr | a) Restprobe zählt jede Zeile; b) Restprobe endet bei der ersten nicht lesbaren | Unit |
| NZ-17 | Prozess-Adapter gebunden, nicht lesbare wartende Instanz, Ereignis, danach lesbar | `executionPending` `WAKE`; `advance` liefert `WAIT`, nach der Heilung `CONTINUE` | kein `WAKE` | Unit |
| NZ-18 | zwei fällige Instanzen verschiedener Korrelation im Warteschritt; ein nachzuholender Eintrag der ersten hat ungültige `causes`; danach lesbar | die gesunde läuft im selben Aufruf weiter; die erste bleibt `RUNNING` ohne Versuch, `stepDeferrals` plus 1, Zähler und Logeintrag mit `PERSISTENCE_UNAVAILABLE` und `event_id`; danach verbraucht sie das Ereignis genau einmal | Lesefehler beendet die Gruppe | Unit, Integration |
| NZ-19 | nicht lesbarer Eintrag, a) dessen `eventId` in `awaited` steht, b) auf dessen Typ die Instanz nicht wartet, c) abgelaufen | Instanz läuft ohne Wiederholung weiter | Überführung vor dem Abgleich | Unit |
| NZ-20 | Anlage einer Instanz mit nicht lesbarem Eintrag ihrer Korrelation | Mutation und Anlage gelingen; der Warteschritt wird nach NZ-18 wiederholt | Anlage scheitert | Unit |
| NZ-21 | zwei Instanzen warten, der gebundene Stand der einen lädt nicht: a) Inhalt fehlt (`RULE_SNAPSHOT_UNAVAILABLE`), b) Inhalt weicht vom `digest` ab (`RULE_PACKAGE_INTEGRITY_FAILED`); danach lädt er | die andere läuft sofort weiter, das Ereignis ist abgeschlossen; verlangt `SPEC-041` i) ein Ereignis, genau eines dafür, auch bei zwei Instanzen desselben Stands und nach erneuter Zustellung; die übergangene verbraucht das Ereignis danach genau einmal | a) Verarbeitung scheitert; b) kein Audit; c) Audit je Instanz | Unit |
| NZ-22 | wie NZ-21, Stand ladbar, Zuordnung ungeklärt: a) Definition wartet auf das Ereignis, b) sie wartet nicht darauf; danach geklärt ohne Abbruch | a) übergangen, kein Ereignis nach `SPEC-041` i), danach genau einmal nachgeholt; b) unverändert | a) vormerken trotz ungeklärter Zuordnung; b) fällig gesetzt | Unit |
| NZ-23 | Verarbeitung eines Ereignisses, das Laden der Definition endet mit `TransactionFailed` bzw. `PERSISTENCE_UNAVAILABLE` | Ereignis scheitert und bleibt offen, nichts geschrieben | jeder Fehler gilt als übergangene Instanz | Unit |
| NZ-24 | übergangene Instanz im laufenden Backoff, `nextRunAt` ungleich `waitUntil` | `nextRunAt` bleibt | Fälligkeit immer gesetzt | Unit |
| NZ-25 | Wegwechsel auf einen Warteschritt, auf dessen Typ der verlassene Weg nicht wartete; Ereignis traf vorher ein | Ereignis erfüllt den Schritt genau einmal | Nachholen allein für übergangene Instanzen | Unit |

**Neue Erwartung in `ProcessActivationTest.kt`**, Fall „ungeklaerte Timer und Ereignisse setzen die Instanz nicht
fort“, Zweig `event`: `world.process` endet ohne Ausnahme; `awaited`, Schritt, Status, Versuche und Lease der Instanz
bleiben; `next_run_at` ändert sich allein, wenn es vorher gleich `wait_until` war; kein Ereignis nach `SPEC-041` i).
Der Zweig ohne Ereignis und der Abbruch nach `unavailableSequences.clear()` bleiben, mit zwei `PROCESS_INSTANCE_ABORT`
am Ende. Der Name des Falls stimmt weiter.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-486` Nr. 1 d): hält keine andere auf, zählt weder in der Gruppe noch in `processed` oder `more` | NZ-1, NZ-2, NZ-3 |
| `SPEC-486` Nr. 1 d): Lesen scheitert oder Kennung fehlt | NZ-5 |
| `SPEC-486` Nr. 1 d) (1) | NZ-1, NZ-6 |
| `SPEC-486` Nr. 1 d) (2), `SPEC-1016`, `SPEC-128` | NZ-4, NZ-7 |
| `SPEC-486` Nr. 1 d) (3): erst nach der Übernahme unlesbar | Grenze, keine Zelle |
| `SPEC-004` j) | NZ-1 |
| `SPEC-005` Nr. 4 a) | NZ-8 |
| `SPEC-124`, `SPEC-454` Nr. 3 b) | NZ-2, NZ-7 |
| `SPEC-441` Nr. 1 a) und Nr. 6 | NZ-10, NZ-11 |
| `SPEC-462` Nr. 6 a): übrige Instanzen und Abschluss hängen nicht an ihr | NZ-9, NZ-14 |
| `SPEC-462` Nr. 6 a), `SPEC-454` Nr. 4 und Nr. 7: Fälligkeit und `WAKE` | NZ-9, NZ-17 |
| `SPEC-462` Nr. 6 c): Nachholen, Frist, `expiresAt` | NZ-9, NZ-12, NZ-13, NZ-15 |
| `SPEC-462` Nr. 6 a): Stand lädt nicht, Zuordnung ungeklärt, Ereignis nach `SPEC-041` i) | NZ-21, NZ-22 |
| `SPEC-462` Nr. 6 a): jeder andere Fehler | NZ-23 |
| `SPEC-462` Nr. 6 a): sonst ändert sie nichts an ihr | NZ-24 |
| `SPEC-462` Nr. 6 c): schon in `awaited`; Wegwechsel | NZ-19 a), NZ-25 |
| `SPEC-462` Nr. 6 c): nicht lesbarer Eintrag; `SPEC-124`, `SPEC-684`, `SPEC-128` | NZ-18, NZ-19, NZ-20 |
| `SPEC-462` Nr. 6 c): Gleichzeitigkeit | NZ-9 G |
| `SPEC-486` Nr. 1 d): `more` und Zahl der Lesungen | NZ-3, NZ-16 |
| DoD Übrige Einheiten / Sichtbarkeit / Ereignisse | NZ-1 bis NZ-3, NZ-5 bis NZ-8, NZ-10, NZ-11, NZ-16 / NZ-4 / NZ-9, NZ-9 G, NZ-12 bis NZ-15, NZ-17 bis NZ-25 |

**Text der Anwenderdoku**, `docs/user/auftraege-und-warteschlangen.md`, nach „Ausfall in einem Mandanten“. Der Bau trägt
ihn ein.

> ## Nicht lesbare Zeile
>
> Lässt sich die gespeicherte Zeile eines Neuberechnungsauftrags oder einer Prozessinstanz nicht lesen, übergeht der
> Worker sie und bearbeitet die übrigen. Die Zeile bleibt unverändert. Was an ihr hängt, auch der Entzug eines Rechts,
> bleibt aus, bis sie wieder lesbar ist.
>
> - **Erkennen:** `blf.work.row.unreadable` steigt fortgesetzt. Die Warnung nennt `operation`, `tenant_id` und `job_id`
>   bzw. `instance_id`. Die Liste der Neuberechnungsaufträge kann solange mit `PERSISTENCE_UNAVAILABLE` scheitern.
>   Ereignisse, auf die die Prozessinstanz wartet, holt sie nach, wenn ihre Zeile innerhalb von
>   `EVENT_CAUSES_RETENTION` (Vorgabe 30 Tage) ab der Verarbeitung des Ereignisses wieder lesbar ist. Danach endet sie
>   nach Ablauf ihrer Frist mit `FAILED`; prüfen Sie dann, ob ein Recht von Hand zu entziehen ist.
> - **Beheben:** Stellen Sie den beschädigten Wert aus der Sicherung wieder her. Betreiben Sie eine ältere Fassung des
>   Frameworks als die, die die Zeile schrieb, stellen Sie auf die neuere um. Löschen Sie die Zeile nicht: Ein
>   ausstehender Entzug ginge verloren. Prüfen Sie ein dringendes Recht und entziehen Sie es gegebenenfalls von Hand.
>   Steigt `blf.process.step.deferred` mit `PERSISTENCE_UNAVAILABLE`, ist ein gespeichertes Ereignis nicht lesbar; die
>   Warnung nennt `instance_id` und `event_id`. Stellen Sie seinen Wert ebenso wieder her.
> - **Danach** ist nichts zu tun: Der nächste Aufruf bearbeitet die Zeile.

Dazu eine Zeile in der Tabelle der Signale.

**Hingenommen:**

- Wird eine Zeile erst nach ihrer Übernahme unlesbar, kann ein Aufruf scheitern; nach Ablauf der Lease wird sie
  übergangen.
- Ein unbekannter Wert in `status` macht die Zeile nicht fällig; kein Lauf bemerkt sie.
- Der Aufwand je Aufruf wächst linear mit der Zahl nicht lesbarer Zeilen, ebenso die Zahl der Warnungen.
- Versäumte Ereignisse sind nach `expiresAt` nicht mehr nachholbar.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Nutzer hat den Bau am 2027-01-01 erlaubt.

**Start** (`next` → `in-progress`), alle Bedingungen:

- [slice-837](slice-837-pruefung-nach-dem-letzten-versuch.md) liegt in `done/`; er baut die
  Prüfung auf demselben Übernahmeweg. Ihm gehen slice-833 und slice-774 voraus.
- [slice-829](../in-progress/slice-829-beschaedigtes-regelpaket-durch-neuen-stand-ersetzen.md) liegt in `done/`
  (erfüllt); beide ändern `tools/repo/process-proof/soll.tsv`.
- Die Sätze zu den Spec-Stellen im Kopf liegen gegengelesen auf `main` (erfüllt).
- Das unabhängige Planreview ist bestanden ([Planreview](../../../reviews/2027-01-01-slice-832-836-plan-review.md),
  erfüllt).
- `wave-014-nachtraege-am-kern` ist eröffnet.
- Kein anderer laufender Slice ändert `RecalculationRunner.kt`, `ProcessKernel.kt`, `ProcessWaitingEvents.kt`,
  `ProcessAwaiting.kt` oder `tools/repo/process-proof/soll.tsv`.

**Bindung nach außen:** Dieser Slice liegt vor dem ersten Release in `done/`
([Roadmap](../in-progress/roadmap.md#nächste-wellen), `wave-008-release`).

**Rückführungen:**

- `in-progress` → `next`: Ein Port braucht mehr als die geänderte Rückgabe von `due` und `unfinished`; dann geht das
  mit seinem Vertragsfall voraus.
- `in-progress` → `open`: Eine Zeile lässt sich nicht übergehen, ohne dass ein Entzug verloren geht; der Architect
  entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist grün, Review und Verifikation liegen vor, und die Closure-Notiz nennt
den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Entzug an der nicht lesbaren Zeile bleibt aus, bis der Betreiber sie heilt; NZ-4 macht sie sichtbar. —
  **Ausgang:** bei der Closure.
- Nach `EVENT_CAUSES_RETENTION` ist ein versäumtes Ereignis nicht nachholbar. — **Ausgang:** bei der Closure.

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

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert
`blf-engine`, `blf-process`, Port, Speicher, Testkit und Prozessnachweis und eine Seite der Anwenderdoku.

**Vorgelagert — offene Beobachtungen sichten:** Einschlägig ist
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`. Die übrigen Einträge sichtet
der Übergang nach `next/`.

Alle berührten Sub-Areas GF.

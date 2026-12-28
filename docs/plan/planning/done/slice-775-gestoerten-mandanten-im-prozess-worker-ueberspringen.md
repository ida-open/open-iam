# Slice slice-775: Gestörten Mandanten im Prozess-Worker überspringen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)

**Berührte Spec-Stellen:** `SPEC-486` Nr. 1 a) bis c), Nr. 3, Nr. 4 und Nr. 5 · `SPEC-531` Nr. 1 · `SPEC-124` ·
`SPEC-005` Nr. 3 und Nr. 4 a) · `SPEC-454` Nr. 3 b) und Nr. 7 · `SPEC-041` i) · `SPEC-442` Nr. 1 c) · `SPEC-455` Nr. 2
b) und Nr. 4 · `SPEC-128` · `SPEC-684` · `SPEC-1011` — vor dem Bau festgelegt, im Slice nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-775.

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Lädt der gebundene Stand einer Prozessinstanz nicht, wartet allein sie; alle übrigen Instanzen ihres Mandanten
und alle anderen Mandanten laufen weiter. Scheitert die Hintergrundarbeit eines Mandanten aus einem anderen Grund,
laufen die übrigen Mandanten weiter. Der Betreiber erfährt beides.

**Ist, gelesen am 2026-12-25** auf `main` und auf dem Zweig von
[slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md):

- **Ursache:** Der Lauf über alle Mandanten im `ProcessKernel` fängt je Mandant allein `PERSISTENCE_UNAVAILABLE`. Jeder
  andere Code verlässt die Schleife; die Mandanten dahinter kommen nicht an die Reihe, bei jedem Lauf wieder dieselben.
- **Auslöser bei `PROCESS_STEP`:** Die Übernahme lädt die Definition jeder fälligen Instanz: nicht der aktive, sondern
  der gebundene Stand einer fälligen Instanz zählt. Eine Ladeabweisung mit Stand wird dort schon zu
  `PERSISTENCE_UNAVAILABLE` und hält allein ihren Mandanten an. `RULE_SNAPSHOT_UNAVAILABLE` hält auch die Mandanten
  dahinter an: Inhalt abgewiesen (etwa nach einer entfernten Deklaration), Stand oder Definition fehlt, Zuordnung der
  Sequenz ungeklärt.
- **Innerhalb eines Mandanten:** Die Übernahme plant die ganze Gruppe in einer Transaktion; eine nicht ladbare Instanz
  hält alle übrigen an, auch die anderer Pakete.
- **Kein Signal:** `ProcessWorker` hält die Ausnahme allein in `lastFailure`; Log und Metrik schweigen.

| Lauf | Befund |
|---|---|
| `PROCESS_STEP` | betroffen |
| `RECALCULATION_CATCHUP` | betroffen: lädt die aktiven Stände des Mandanten, dieselbe Schleife; auch `RULE_PACKAGE_INTEGRITY_FAILED` |
| `RECALCULATION` | Auftrag selbst nicht, sein Fehler wird gebucht; betroffen allein die Prüfung nach dem letzten Versuch bei einem Code, den sie nicht kennt |
| `PROCESS_WAKE`, `PROCESS_ABORT`, `PROCESS_CLEANUP` | laden keinen Stand; dieselbe Schleife |
| `RULE_ACTIVATION` | nicht betroffen: Ladefehler werden `PERSISTENCE_UNAVAILABLE` |
| `EVENT_PROCESSING` | nicht betroffen: Jede Zeile hat ihre Transaktion, jede Ausnahme verschiebt allein sie |
| `PSEUDONYMIZATION_RUN` ([slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md)) | betroffen allein bei einem Code außer `PERSISTENCE_UNAVAILABLE`: dieselbe Schleife. Ein Ausfall des Schlüsselanbieters ist abgefangen. |
| `PROVISIONING_ORDER` | nicht betroffen: Fehler werden je Auftrag gebucht |
| Zustellung an die Ablage | nicht betroffen: Fehler und Wartezeit je Mandant und Art |
| Versand der Outbox | kein eigener Lauf im Hauptquelltext |

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-775-plan-review.md)): Dieser Slice
trägt den Prozesskern,
[slice-777](../in-progress/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md) die
übrigen
Läufe. Sie ändern Dateien, an denen slice-434 und slice-280 arbeiten.

**Festgelegt** (Antwort des Architect, 2026-12-25; keine ADR nötig):

1. **Fehler eines Mandanten** (`SPEC-486` Nr. 1 b)): gilt für jeden Fehlercode und jede Ausnahme ohne Code. Der Aufruf
   endet mit `PERSISTENCE_UNAVAILABLE`, bei `TENANT` ebenso. Unverändert bleiben `java.lang.Error`, `NOT_INITIALIZED`,
   `SCHEMA_VALIDATION_FAILED` wegen `work` oder `scope`, `TENANT_UNKNOWN` bei `TENANT` und der Abbruch des aufrufenden
   Fadens, dieser ohne Meldung. Der Fehler trägt die Ausnahme des ersten gescheiterten Mandanten als Ursache. Der Worker
   ruft die Arbeit danach nach dem Backoff aus `SPEC-166` erneut auf, spätestens nach seinem Abstand.
2. **Meldung** (`SPEC-486` Nr. 1 c)): Zähler `blf.work.tenant.failed` bzw. `iam.work.tenant.failed` je Scheitern mit
   `work` und `code`; Logeintrag `WARN` mit `operation`, `tenant_id`, `code`, je Replikat, Arbeit, Mandant und Code
   höchstens einer in 300 s.
3. **Einzelne Instanz** (`SPEC-124`, `SPEC-005` Nr. 4 a)): Eine nicht ladbare Instanz wird ohne
   Versuch mit Backoff wiederholt (2 s bis 300 s), gemeldet wie jeder Durchlauf ohne Versuch
   (`blf.process.step.deferred`), und hält keine andere auf.
4. **Ort:** Der Lauf über alle Mandanten samt Meldung liegt als eine Klasse `TenantRun` in `blf-model`, neben
   `FrameworkLog` und `TransactionAttempts`. `blf-process`, `blf-engine` und `blf-security` hängen schon davon ab,
   `open-iam-provisioning` erhält es über `open-iam-api`.
   [slice-777](../in-progress/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md)
   nutzt sie unverändert.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Wiederanlauf nach `java.lang.Error` —
  [slice-567](../open/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md).
- Kein anderer Lauf über alle Mandanten als die des Prozesskerns und kein Vertragsfall —
  [slice-777](../in-progress/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md)
  trägt `blf-engine`,
  `blf-security`, `open-iam-provisioning` und `background-work`; sie ändern Dateien aus slice-434 und slice-280. Bis
  dahin hält dort ein Fehler außer `PERSISTENCE_UNAVAILABLE` weiter die Mandanten dahinter auf.
- Eine nicht lesbare Zeile einer Instanz hält weiter ihren Mandanten auf; der Kern kann in ihr nichts buchen.
- Keine Meldung je Mandant, wenn schon das Lesen der Mandantenliste scheitert; der Aufrufer erhält den Fehler.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Trennung:** Eine Instanz, deren Stand nicht lädt, hält keine andere Instanz auf, und ein scheiternder Mandant
      bei den Läufen des Prozesskerns keinen anderen, auch nicht durch den Abstand des Workers; der Aufruf endet dann
      mit `PERSISTENCE_UNAVAILABLE` (M1 bis M6, M8, M10 bis M12, M15, M16 und M18).
- [x] **Meldung:** Der Betreiber sieht die wartende Instanz und den scheiternden Mandanten mit Code, ohne Inhalt (M9 und
      M14).
- [x] **Anleitung:** `docs/user/komposition.md` sagt nicht mehr, dass eine entfernte Deklaration Prozessschritte in
      anderen Mandanten anhält; `docs/user/auftraege-und-warteschlangen.md` nennt beide Meldungen, was hilft und dass
      die Instanz danach von selbst weiterläuft, spätestens nach 5 Minuten.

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
- [x] `make gates` grün. — Exit 0 auf `9fe7764c2`; auf `main` Exit 0 (`724ce65de`), siehe §7.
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
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` | update | Lauf über alle Mandanten; Code am Ende |
| `ProcessClaimPlanner.kt`, `ProcessTransitions.kt` in `blf-process` | update | Wiederholung ohne Übernahme |
| `ProcessClaimBooking.kt` in `blf-process` | neu | Buchung der Übernahme samt Wiederholung ohne Versuch und Audit, aus `ProcessKernel` herausgezogen (Klassengröße) |
| `ProcessWorker.kt` | update | Backoff statt Abstand nach einem gescheiterten Aufruf (M15) |
| `WorkRounds.kt` neben `ProcessWorker.kt` | neu | Takt je Arbeit, mit gestellter Zeit prüfbar |
| `ProvisioningBackoff.kt` in `blf-model` | neu | bisher `StepBackoff` in `StepFailure.kt`; ein Driving Adapter darf den Kern nicht importieren |
| `TenantRun.kt` in `blf-model` | neu | Lauf über alle Mandanten samt Meldung nach `SPEC-486` Nr. 1 b) und c); ersetzt `acrossTenants` und nimmt auch `TENANT`. [slice-777](../in-progress/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md) nutzt sie unverändert |
| `FrameworkLog.kt` in `blf-model` | update | verwirft eine Ausnahme des Beobachtungs-Adapters (`SPEC-455` Nr. 4) |
| `TenantRunTest.kt` in `blf-model-tests` | neu | M8, M9, M16 und M18 an der Klasse |
| `tools/repo/process-proof/AuthorityRules.java`, `soll.tsv` | update | die Buchung ohne Übernahme als eigener `InstanceTransition` mit `ProcessAuthority.Package`; ihr Schreibort in der Ortsregel; das Delta wird vor dem Fortschreiben gelesen |
| `tools/repo/process-proof/JvmProofPolicy.java`, `soll.tsv` | update | die umgezogenen Körper der Übernahme behalten ihre Prüfsumme, siehe „Körper der Übernahme“ |
| `ProcessActivationTest.kt`, `ProcessEmitEventTest.kt` und weitere Fälle, die an der Übernahme `RULE_SNAPSHOT_UNAVAILABLE` erwarten | update | erwarten danach die Wiederholung ohne Versuch; kein Fall entfällt |
| `ProcessUnavailableStandTest.kt` in `blf-testing` samt `ProcessWorld.kt` | neu / update | M1 bis M6, M8, M11, M12, M12a, M12b, M14 am Prozesskern; mehrere Mandanten und Pakete gibt es dort |
| `WorkRoundsTest.kt` und `ProcessWorkerTest.kt` in `blf-process` | neu / update | M15 |
| `ProzessWorkerStoerungDurchstichTest.kt` unter `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/`, mit eigener Datenbank | neu | M10 |
| `ProzessLadeauditDurchstichTest.kt` im selben Verzeichnis | update | erwartet nach der Ladeabweisung vor der Übernahme die Wiederholung ohne Versuch statt der Ausnahme; kein Fall entfällt |
| `docs/user/komposition.md`, `docs/user/auftraege-und-warteschlangen.md` | update | In der Tabelle „Eigene Ereignistypen“ unter „Prozesse ausführen“ entfällt die Zeile „Zu früh entfernt, in anderen Mandanten?“, und „Zu früh entfernt, im selben Mandanten?“ wird „Zu früh entfernt?“; Meldung |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** 9 Kotlin-Dateien im Hauptquelltext, davon 4 neu.

**Matrix nach Klassen** (Mandanten A, B und C in `ACTIVE`, aufsteigend nach Kennung, je mit einer fälligen Einheit.
„Lädt nicht“ meint den gebundenen Stand der Instanz. „Wartet“ heißt: `RUNNING`, gleicher Schritt, `stepAttempts` und
Lease unverändert, `stepDeferrals` um 1 erhöht, `nextRunAt` nach dem Backoff):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| M1 | `PROCESS_STEP`, die Instanz von A lädt nicht, weil die Deklaration fehlt; aktiv ist in A je ein anderer, ladbarer Stand und derselbe | B und C führen ihren Schritt aus; die Instanz von A wartet; der Aufruf gelingt | Unit | Ladefehler verlässt die Übernahme; allein in `PERSISTENCE_UNAVAILABLE` umgesetzt |
| M2 | ein Mandant, zwei Pakete: Instanz des ersten lädt nicht, die des zweiten führt eine Entziehung aus und ist später fällig | die Entziehung wirkt im selben Aufruf; die erste wartet | Unit | Übernahme endet an der ersten nicht ladbaren Instanz |
| M3 | wie M2, mehr nicht ladbare Instanzen als eine Gruppe, alle früher fällig | die ladbare Instanz läuft, sobald die Gruppen davor gebucht sind, ohne Ablauf eines Backoffs | Unit | `nextRunAt` bleibt; `more` ist falsch |
| M4 | wie M2, je Auslöser: Stand fehlt; Definition fehlt im Stand; falscher Digest; Zuordnung der Sequenz ungeklärt | wie M2 | Unit | je Auslöser: verlässt die Übernahme |
| M5 | wie M1, die Instanz steht je an einem Schritt mit Lease, an `WAIT_FOR_EVENT` mit vorgemerktem Ereignis und `WAIT_FOR_TIMER` | sie wartet; vorgemerktes Ereignis und `waitUntil` bleiben | Unit | Schritt ohne Lease ausgenommen; Ereignis verbraucht |
| M6 | M1 über mehr Durchläufe als `maxAttempts` mit steuerbarer Uhr; danach lädt der Stand wieder | nie `FAILED`; der Abstand wächst bis 300 s; danach wirkt der Schritt genau einmal | Unit | Durchlauf zählt als Versuch; Abstand wächst nicht |
| M8 | A, B, C; in B je einzeln ein Fehlercode außer `PERSISTENCE_UNAVAILABLE`, eine Ausnahme ohne Fehlercode, ein `java.lang.Error`; je mit `ALL_TENANTS` und `TENANT` B; dazu `NOT_INITIALIZED` und `TENANT_UNKNOWN` aus B | bei den ersten beiden Ende mit `PERSISTENCE_UNAVAILABLE`, bei `ALL_TENANTS` laufen A und C; der Fehler trägt die Ausnahme aus B als Ursache; der `Error` verlässt den Aufruf unverändert; `NOT_INITIALIZED` endet sofort; `TENANT_UNKNOWN` wird bei `ALL_TENANTS` ohne Meldung ausgelassen und verlässt `TENANT` unverändert | Unit | allein `PERSISTENCE_UNAVAILABLE` gefangen; allein Fehler mit Code gefangen; Code des Mandanten durchgereicht; Ursache fehlt; `Error` gefangen; `NOT_INITIALIZED` umgesetzt; `TENANT_UNKNOWN` gemeldet |
| M9 | B scheitert: zwei Läufe innerhalb von 300 s, einer danach, einer mit anderem Code; dann B gesund | Zähler 4, je mit `work` und `code`; Logeinträge 3, `WARN` mit `operation`, `tenant_id` B und `code`; weder A noch C noch Text der Ausnahme; ohne Fehlercode fehlt `code`; gesund nichts | Unit | Meldung fehlt; jeder Lauf schreibt einen Eintrag; Code des Aufrufs statt des Mandanten; Text der Ausnahme enthalten |
| M10 | Start der Komposition ohne eine Deklaration, die der gebundene Stand einer laufenden Instanz in A nennt; dazu laufende Instanzen eines zweiten Pakets in A und in B; `ProcessWorker` läuft | die Instanzen des zweiten Pakets in A und die in B erreichen ihr Ende; die erste bleibt `RUNNING`; nach einem Start mit der Deklaration endet auch sie | E2E | Ladefehler verlässt die Übernahme |
| M11 | `advance` für eine nicht ladbare fällige Instanz | `WAIT` mit der Wartezeit, keine Ausnahme; die Instanz wartet | Unit | Ausnahme verlässt `advance` |
| M12a | Abbruch wird zwischen Planung und Paketsperre festgeschrieben, je im Gruppenlauf und in `advance`, je Budget erschöpft und offen; dazu: die Festlegung lässt die Zuordnung ungeklärt | `ABORTED` mit einem Ereignis `PROCESS_INSTANCE_ABORT` statt `FAILED` oder Übernahme, Befehlsschlüssel in derselben Transaktion entfernt; bei ungeklärter Zuordnung wartet die Instanz | Unit | je Stelle: erneute Prüfung entfällt |
| M12b | ein anderer Kern mit der Deklaration übernimmt die Instanz zwischen Planung und Paketsperre ihrer Wiederholung ohne Versuch, je im Gruppenlauf und in `advance` | die Übernahme bleibt unverändert, ein Versuch, keine Meldung einer Wiederholung; der Gruppenlauf zählt 0, `advance` nennt `WAIT` | Unit | Wiederholung ohne Instanzsperre, eine abgewiesene Schreibung gilt als gebucht |
| M12 | nicht ladbare Instanz, je einzeln: festgelegter Abbruch; abgelaufene Lease mit `stepAttempts` an der Höchstzahl; Ladeabweisung mit scheiterndem Audit | `ABORTED`; wartet; nichts ist gebucht, und der Mandant scheitert nach M8 | Unit | Abbruch verlangt den Stand; `FAILED`; Buchung ohne Audit |
| M14 | M1 mit Beobachtungs-Adapter | `blf.process.step.deferred` um 1 mit `code`; ein Logeintrag mit `tenant_id`, `instance_id`, `step_id`, `code`; keine Meldung nach M9; bei einer Ladeabweisung mit Stand genau ein Ereignis nach `SPEC-041` i) je Durchlauf | Unit | Meldung fehlt; Mandant gemeldet; Ereignis fehlt |
| M15 | `ProcessWorker`: A scheitert dauerhaft, B hat mehr Fälliges als eine Gruppe; je `PROCESS_CLEANUP` mit `cleanupInterval` 1 h und `PROCESS_STEP` mit `idleWait` 1 h; danach A wieder gesund | B ist lange vor Ablauf des Abstands fertig; zwischen zwei Aufrufen der gescheiterten Arbeit liegt das Backoff; die übrigen Arbeiten des Workers laufen in ihrem Takt; nach dem ersten Erfolg gilt wieder der Abstand | Unit | Worker wartet den Abstand ab; ruft ohne Wartezeit erneut auf; `PROCESS_CLEANUP` ausgenommen |
| M16 | Faden während A unterbrochen; dazu: A gelingt bei gesetztem Zeichen | kein weiterer Mandant, keine Meldung; bei Gelingen das bisherige Ergebnis und `more` wahr | Unit | Abbruch als Scheitern des Mandanten gefangen; `more` falsch |
| M18 | Beobachtungs-Adapter wirft in `count` bzw. in `log`, während B scheitert | A und C laufen; Ende mit `PERSISTENCE_UNAVAILABLE`, Ursache ist die Ausnahme aus B | Unit | Ausnahme des Adapters verlässt `FrameworkLog` |

M8, M9, M16 und M18 laufen an `TenantRun`; dazu im Prozesskern je Arbeit ein Fall zu M8 mit `ALL_TENANTS` und `TENANT`,
der auch Zähler und `operation` prüft.

**`TenantRun`:** `all(work, tenants, run)` und `one(work, tenantId, run)`, gebaut mit `FrameworkLog`, `Clock` und dem
Namen des Zählers.

- `counter` ist der volle Name. `blf-process`, `blf-engine` und `blf-security` reichen `blf.work.tenant.failed`,
  `open-iam-provisioning` `iam.work.tenant.failed`. `blf-model` nennt keinen Namen der IAM-Module.
- `work` ist der Name der Konstante aus `BackgroundWork` bzw. `IamBackgroundWork`.
- Je Umsetzung von `BackgroundWorkPort` bzw. `IamBackgroundWorkPort` besteht genau eine Instanz; sie hält die Drossel.
- `all` sortiert nach der Kennung. `TENANT_UNKNOWN` lässt den Mandanten in `all` ohne Meldung aus (`DELETED` während des
  Aufrufs) und verlässt `one` unverändert.
- `NOT_INITIALIZED` und jeder `java.lang.Error` verlassen beide sofort und unverändert. Die Prüfung von `work` und
  `scope` und das Lesen der Mandantenliste liegen davor, beim Aufrufer.
- **Abbruch des Fadens:** eine `InterruptedException` oder jedes Scheitern bei gesetztem Unterbrechungszeichen; es
  verlässt den Aufruf unverändert und ohne Meldung, das Zeichen bleibt gesetzt. Gelingt der Mandant trotz gesetzten
  Zeichens, endet `all` mit dem bisherigen Ergebnis und `more` wahr, ohne einen weiteren zu beginnen.
- Jedes andere Scheitern zählt und wird gemeldet. Am Ende steht `BlfException(PERSISTENCE_UNAVAILABLE)` mit der ersten
  Ausnahme als `cause`, gesetzt mit `initCause`; `BlfException` behält ihre Signatur. Der Text nennt keinen Inhalt.
- **Drossel:** Schlüssel Arbeit, Mandant und Code, Zeit aus `Clock`, atomar je Schlüssel. Beim Schreiben eines Eintrags
  entfallen abgelaufene Schlüssel.
- `FrameworkLog` verwirft eine Ausnahme des Beobachtungs-Adapters in `count` und `log` (`SPEC-455` Nr. 4), nie einen
  `Error`. Das tut es heute nicht; es gilt danach auch für seine drei anderen Aufrufer.

**Nicht in der Klasse:** die Wartezeit des Workers nach einem gescheiterten Aufruf. Sie bleibt im Worker, mit dem
Backoff aus `SPEC-166`: `ProvisioningBackoff` in `blf-model`.

**Buchung:** `FailedAttempt` passt nicht, es löscht die Lease. Der neue Übergang schreibt allein `step_deferrals` und
`next_run_at`. Er entsteht unter der Paketsperre, nachdem der Abbruch dort erneut geprüft ist, in derselben
Transaktion wie die Übernahme der übrigen. Die Meldung folgt nach dem Commit.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `ProcessActivationTest` „ungeklaerte Zuordnung laesst neue Uebernahme unveraendert und verbucht den laufenden Versuch“ | `ProcessActivationTest` „ungeklaerte Zuordnung wiederholt die neue Uebernahme ohne Versuch und verbucht den laufenden“ | Ziel hält alles |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-486` Nr. 1 b) und c), `SPEC-1011`, für den Prozesskern | M8, M9, M15, M16; übrige Läufe: Ausnahme, [slice-777](../in-progress/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md) |
| `SPEC-1012`; `SPEC-486` Nr. 4, Vertragsfall; `SPEC-492` Nr. 3 e) | Ausnahme: [slice-777](../in-progress/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md) |
| `SPEC-486` Nr. 3: allein die genannten Codes verlassen den Port | M8; übrige Läufe: Ausnahme, [slice-777](../in-progress/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md) |
| `SPEC-455` Nr. 4: Ausnahme des Beobachtungs-Adapters verworfen | M18 |
| `SPEC-486` Nr. 1 a): je Mandant höchstens eine Gruppe, aufsteigend | M3, M8; Reihenfolge und Gruppe: Bestand, `BGW-SC-06` |
| `SPEC-486` Nr. 1 b): Ausnahme als Ursache, in keinem Log | M8, M9 |
| `SPEC-486` Nr. 1 b): `DELETED` während des Aufrufs ausgelassen | M8 |
| `SPEC-005` Nr. 3 und Nr. 4 a), `SPEC-124`: kein Versuch, Wiederholung, hält keine andere auf | M1 bis M6, M12, M12b |
| `SPEC-005` Nr. 4 b) und c): Abbruch vor der Paketsperre | M12a |
| `SPEC-454` Nr. 3 b): `WAIT` ohne Lease und Versuch | M11 |
| `SPEC-684`, `SPEC-128`: Meldung je Durchlauf | M14 |
| `SPEC-041` i), `SPEC-442` Nr. 1 c): Ereignis und Buchung in einer Transaktion | M12, M14 |
| `SPEC-454` Nr. 7: der Worker führt fällige Instanzen aus | M3, M10 |
| `SPEC-486` Nr. 5: `Error` unverändert | M8; Behandlung im Worker: Ausnahme, [slice-567](../open/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md) |
| [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), `SPEC-300` Nr. 11 (getrennt sind Daten, nicht Betriebsmittel) | Ausnahme: verlangt die Trennung des Laufs nicht; sie folgt aus `SPEC-486` |
| DoD Trennung / Meldung / Anleitung | M1 bis M6, M8, M10 bis M12, M15, M16, M18 / M9, M14 / Review |
| [ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) Nr. 2: Schreibort der Buchung | `make process-proof-check` |

- **Planänderung 2026-12-25** (Implementer): Die Buchung liegt in `ProcessClaimBooking`, weil `ProcessKernel` mit ihr
  über 600 Zeilen käme; die Ortsregel nennt sie als Schreibort. Das Backoff liegt in `blf-model`, weil
  `make architecture-check` den Import aus dem Kern in den Worker abweist. `StepDeferralSignals` bleibt unverändert.
- **Planänderung 2026-12-25 nach dem [Review](../../../reviews/2026-12-25-slice-775-review.md):** `JvmProofPolicy` nennt
  die neuen Orte der Übernahme, M12a kommt dazu. M15 belegt den Takt; dass jeder Aufruf dabei die übrigen Mandanten
  bedient, belegt M8.

### Körper der Übernahme

`make process-proof-check` hält diese Körper je mit Prüfsumme. Jeder auf `main` gehaltene hat einen Ersatz.

| Bisher | Jetzt |
|---|---|
| `ProcessKernel.claimDue` mit drei Lambdas und Sortierung | `ProcessKernel.claimGroup` mit drei Lambdas und Sortierung; `claimDue` bleibt gehalten und meldet |
| `ProcessKernel.claimOne` | `ProcessClaimBooking.claim` |
| `ProcessKernel$FailurePlan` samt `Exhausted` und `Retry`, 19 Einträge | `FailurePlan` samt `Exhausted` und `Retry`, dieselben 19 |
| `ProcessKernel.failurePlan`, `ProcessClaimPlanner.plan` | dieselben, mit anderem Rückgabetyp |
| `ProcessKernel.advance` samt Lambdas | dieselben; die Buchung daraus in `ProcessKernel.advanceClaim` |
| Konstruktoren von `Due` und `AdvanceRead` | dieselben, mit den wiederholten Instanzen |
| — | neu gehalten: `ProcessKernel.claimPlan`, `ProcessClaimBooking.defer`, `append`, Konstruktor und Felder, `InstanceTransition.DeferredClaim` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md)
liegt auf `main`. Kein Slice in `in-progress/` nennt in §3 `ProcessKernel.kt` (Ort: die Pläne in `in-progress/`). Das
[Planreview](../../../reviews/2026-12-25-slice-775-plan-review.md) ist eingearbeitet. Der Nutzer hat den Bau nach Angabe
des Koordinators am 2026-12-25 freigegeben, nach slice-296.

**Berührung:** [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) ändert ebenfalls
`soll.tsv`; beide dürfen zugleich laufen, wer später auf `main` geht, erzeugt die Sollform neu.
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) berührt keine
Datei dieses Slice.

**Bindung nach außen:** Dieser Slice geht den übrigen Slices an `ProcessKernel.kt` voraus:
[slice-642](../open/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md),
[slice-648](../open/slice-648-entzug-im-zweifel.md),
[slice-699](../open/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md),
[slice-774](../open/slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md) und
[slice-767](../open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): M9 und M15 gehen als eigener Slice direkt danach; M1 bis M8, M10 bis M12, M14 und
  M16 bleiben.
- `in-progress` → `open` (blockiert): Der Bau findet eine Lage, die `SPEC-486` Nr. 1 b) und c) oder `SPEC-124` nicht
  nennt; der Architect entscheidet.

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

- **Verzögerung nach der Behebung:** Lädt der Stand wieder, läuft die Instanz spätestens nach 300 s weiter, ein
  geschuldeter Entzug also ebenso spät. — **Ausgang:** weiter offen als festgelegtes Verhalten, ohne Folge-Slice. M6
  hält die Höchstzeit, die Anleitung nennt sie.
- **Benachbarter Text:** [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) ändert `SPEC-454`
  Nr. 3 c)
  und den Prozesskern; wer zweiter ist, gleicht an. — **Ausgang:** weiter offen; zweiter ist
  [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md), er gleicht an.
- **Nicht lesbare Zeile:** Lässt sich die Zeile einer Instanz nicht lesen, scheitert weiter der ganze Mandant; die
  Meldung nennt ihn. — **Ausgang:** weiter offen, bewusst ausgeschlossen (§1), ohne Folge-Slice. Die übrigen Mandanten
  laufen weiter (M8), der Betreiber sieht Mandant und Code (M9).
- **Gemeinsame Klasse mit einem Nutzer:** `TenantRun` hat bis
  [slice-777](../in-progress/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md)
  allein den Prozesskern
  als
  Nutzer. Passt ihre Form dort nicht, ändert
  [slice-777](../in-progress/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md)
  sie samt Prozesskern. —
  **Ausgang:** weiter offen; das trägt slice-777 §6.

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

**Closure am 2026-12-25.** Eine Instanz, deren Stand nicht lädt, wartet und hält keine andere mehr auf. Scheitert ein
Mandant in einem Lauf des Prozesskerns, laufen die übrigen weiter, und der Betreiber sieht Mandant und Code.

- **Auf `main` nach dem Merge (`724ce65de`):** `make test`, `make spec-abdeckung` und `make gates` Exit 0, 2026-12-25.
- **E2E und Matrix:** Beide E2E-Targets liefen gemeinsam für slice-280 und slice-775. Nach `9fe7764c2` ändern sich
  allein Markdown-Dateien außerhalb von `referenzanwendung/`, auch durch den letzten Merge von `main`; sie lösen nach
  `SPEC-542` Anm. 10 Nr. 6 keinen Lauf aus. Die Matrix ist nach diesem Merge neu erzeugt und unverändert.
- **Was hat funktioniert:** `TenantRun` trägt Lauf, Meldung und Drossel an einer Stelle und ist dort mit gestellter Uhr
  geprüft; der Prozesskern braucht je Arbeit nur einen Fall dazu.
- **Was ging anders als geplant:**
  - Der Umbau zog die Übernahme in neue Methoden und Klassen. 31 gehaltene Körper fielen aus der Auswahlliste von
    `make process-proof-check`, und das Gate blieb grün (Review F-1). Jeder hat jetzt einen Ersatz, siehe „Körper der
    Übernahme“ in §3.
  - Zwei Wettläufe zwischen Planung und Paketsperre hatten keinen Fall: der Abbruch (Review F-2) und die Übernahme durch
    einen anderen Kern (Verifikation V-1). M12a und M12b kamen dazu; der Code war an beiden Stellen richtig.
- **Review und Verifikation:** [Planreview](../../../reviews/2026-12-25-slice-775-plan-review.md),
  [Review mit Nachschau](../../../reviews/2026-12-25-slice-775-review.md),
  [Verifikation](../../../reviews/2026-12-25-slice-775-verifikation.md) und
  [Nachschau](../../../reviews/2026-12-25-slice-280-775-nachschau.md) am gemeinsamen Stand frei. F-1 bis F-4, V-1 und
  V-3 sind behoben. Der Fall zu V-1 wird unter seiner Mutation rot.
- **V-2 und V-4 ohne Änderung:** Das Backoff zählt ab Beginn der Runde; `SPEC-486` Nr. 1 b) nennt keinen
  Bezugszeitpunkt. `harness/README.md` ändert allein slice-280.
- **Lerneintrag, benannte Lücke:** `make process-proof-check` hält Körper unter ihrem Namen. Verschwindet der Name,
  verschwindet die Prüfung ohne Befund, und das Fortschreiben der Sollform nimmt das hin. Wer einen gehaltenen Körper
  verschiebt, vergleicht deshalb die Sollform vor und nach dem Umbau und nennt je weggefallener Zeile ihren Ersatz.
- **Verkörpert:** nichts. Den Wächter dazu baut
  [slice-804](../done/slice-804-gehaltene-koerper-ohne-treffer-in-process-proof-check-melden.md).
- **Beobachtungs-Register:** Beleg zu
  [Wächter verliert seinen
  Gegenstand](../observations/BEO-ALL/waechter-verliert-gegenstand-beim-umbau/evidence/slice-775.md) (F-1), der dritte;
  Ausgang `geplant` mit slice-804. Belege zu [Tragende Stelle ohne
  Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-775.md) (F-2, V-1), [Kommentar beschreibt nicht
  den Code](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-775.md) (F-3) und [Anleitung nach
  dem Merge falsch](../observations/BEO-ALL/anleitung-nach-dem-zusammenfuehren-falsch/evidence/slice-775.md) (V-3).
  `BEO-ALL/uebergebener-befund-ohne-traeger` ohne Beleg: Nachschau F-1 hat mit slice-777 einen Träger. F-4 ohne Eintrag:
  im Slice behoben.
- **Folge-Slices:** übrige Läufe
  [slice-777](../in-progress/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md); Wiederanlauf nach
  `java.lang.Error` [slice-567](../open/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md); Wächter
  slice-804.
- **Drei Paarungen:** Anker entfällt, es ist keine Regel verkörpert. Folge-Slices und Belege im Register liegen vor. Die
  Prüfung der Wellen-Closure steht aus.
- **Risiken aus §6:** vier weiter offen; Ausgänge dort.

### Läufe

| Target | Commit | Exit |
|---|---|---|
| `make process-proof-check`, `make test`, `make contract-test`, `make integration-test` | `dc8c25af3` | 0 |
| `make gates` | `9fe7764c2` | 0 |
| `make e2e-embedded` | `9fe7764c2` | 0 |
| `make keycloak-e2e-embedded` | `9fe7764c2` | 0 |
| `make test`, `make spec-abdeckung`, nach dem letzten Merge von `main` | `5eaede9e7` | 0 |
| `make gates` auf `main` | `724ce65de` | 0 |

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-process`,
`blf-engine`, die Tests der Referenzanwendung und die Anwenderdokumentation.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/uebergebener-befund-ohne-traeger` und
`BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.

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
b) · `SPEC-128` · `SPEC-684` · `SPEC-1011` · `SPEC-1012` — vor dem Bau festgelegt, im Slice nicht geändert.

**Verantwortlich:** —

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
[slice-296](../in-progress/slice-296-deklarierte-prozessereignisse-erzeugen.md):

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
| `PSEUDONYMIZATION_RUN` ([slice-280](../in-progress/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md)) | nicht betroffen: Ein Ausfall des Schlüsselanbieters ist kein Fehler des Mandanten |
| `PROVISIONING_ORDER` | nicht betroffen: Fehler werden je Auftrag gebucht |
| Zustellung an die Ablage | nicht betroffen: Fehler und Wartezeit je Mandant und Art |
| Versand der Outbox | kein eigener Lauf im Hauptquelltext |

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

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Wiederanlauf nach `java.lang.Error` — [slice-567](slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md).
- An `RULE_ACTIVATION` und `PROVISIONING_ORDER` ändert sich allein der Lauf über alle Mandanten und die Meldung; ihre
  Buchung je Einheit bleibt.
- Keine Trennung je Paket bei `RECALCULATION_CATCHUP`: Ein Eintrag legt die Aufgaben aller Pakete zusammen an.
- Eine nicht lesbare Zeile einer Instanz hält weiter ihren Mandanten auf; der Kern kann in ihr nichts buchen.
- Keine Meldung je Mandant, wenn schon das Lesen der Mandantenliste scheitert; der Aufrufer erhält den Fehler.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Trennung:** Eine Instanz, deren Stand nicht lädt, hält keine andere Instanz auf (M1 bis M6, M10 bis M12), und
      ein scheiternder Mandant keinen anderen, auch nicht durch den Abstand des Workers; der Aufruf endet dann mit
      `PERSISTENCE_UNAVAILABLE` (M7, M8, M13, M15, M16).
- [ ] **Meldung:** Der Betreiber sieht die wartende Instanz und den scheiternden Mandanten mit Code, ohne Inhalt (M9,
      M14).
- [ ] **Anleitung:** `docs/user/komposition.md` sagt nicht mehr, dass eine entfernte Deklaration Prozessschritte in
      anderen Mandanten anhält; `docs/user/auftraege-und-warteschlangen.md` nennt beide Meldungen, was hilft und dass
      die Instanz danach von selbst weiterläuft, spätestens nach 5 Minuten.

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
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` | update | Lauf über alle Mandanten; Code am Ende |
| `RecalculationCatchup.kt`, `RecalculationRunner.kt` in `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/` | update | dieselbe Trennung |
| Umsetzung von `runDue` je Lauf | update | Meldung (M9); der Worker kennt keinen Mandanten |
| `ProcessClaimPlanner.kt`, `ProcessTransitions.kt`, `StepDeferralSignals.kt` in `blf-process` | update | Wiederholung ohne Übernahme, Meldung |
| `RuleActivationWork.kt` in `blf-engine`, `OrderProcessor.kt` in `open-iam-provisioning` | update | derselbe Lauf über alle Mandanten, `SPEC-486` Nr. 1 b) und c) |
| `BackgroundWorkScenarios.kt` und `MemoryBackgroundWork.kt` in `blf-testing` | update | Vertragsfall nach `SPEC-486` Nr. 4 (M13) |
| `ProcessWorker.kt`, `RecalculationWorker.kt`, `ProvisioningWorker.kt` und jeder weitere Worker mit `ALL_TENANTS` | update | Backoff statt Abstand nach einem gescheiterten Aufruf (M15) |
| `PseudonymKeyWork.kt` in `blf-security`, sobald [slice-280](../in-progress/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) auf `main` liegt | prüfen | setzt denselben Port um |
| `EventProcessing.kt` in `blf-engine` | update | derselbe Lauf über alle Mandanten: Code, Ursache und Meldung |
| neue Klasse in `blf-process`; Klassen zu Nachholen und Neuberechnung in `blf-engine` (Tests) | neu / update | Zellen der Stufe Unit |
| neue Klasse unter `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/`, mit eigener Datenbank | neu | M10 |
| `docs/user/komposition.md`, `docs/user/auftraege-und-warteschlangen.md` | update | Satz unter „Deklaration entfernen“ endet nach „nichts zu tun haben“; Meldung |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `tools/repo/process-proof/soll.tsv`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Sollform, Stempel aus den Läufen |

**Größe:** etwa 14 Kotlin-Dateien im Hauptquelltext (Schätzung).

**Matrix nach Klassen** (Mandanten A, B und C in `ACTIVE`, aufsteigend nach Kennung, je mit einer fälligen Einheit.
„Lädt nicht“ meint den gebundenen Stand der Instanz. „Wartet“ heißt: `RUNNING`, gleicher Schritt, `stepAttempts` und
Lease unverändert, `stepDeferrals` um 1 erhöht, `nextRunAt` nach dem Backoff):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| M1 | `PROCESS_STEP`, die Instanz von A lädt nicht, weil die Deklaration fehlt; aktiv ist in A je ein anderer, ladbarer Stand und derselbe | B und C führen ihren Schritt aus; die Instanz von A wartet; der Aufruf gelingt | Unit | Ladefehler verlässt die Übernahme; allein in `PERSISTENCE_UNAVAILABLE` umgesetzt |
| M2 | ein Mandant, zwei Pakete: Instanz des ersten lädt nicht, die des zweiten führt eine Entziehung aus und ist später fällig | die Entziehung wirkt im selben Aufruf; die erste wartet | Unit | Übernahme endet an der ersten nicht ladbaren Instanz |
| M3 | wie M2, mehr nicht ladbare Instanzen als eine Gruppe, alle früher fällig | die ladbare Instanz läuft, sobald die Gruppen davor gebucht sind, ohne Ablauf eines Backoffs | Unit | `nextRunAt` bleibt; `more` ist falsch |
| M4 | wie M2, je Auslöser: Stand fehlt; Definition fehlt im Stand; falscher Digest; Zuordnung der Sequenz ungeklärt | wie M2 | Unit | je Auslöser: verlässt die Übernahme |
| M5 | wie M1, die Instanz steht je an einem Schritt mit Lease, an `BRANCH`, `WAIT_FOR_EVENT` mit vorgemerktem Ereignis und `WAIT_FOR_TIMER` | sie wartet; vorgemerktes Ereignis und `waitUntil` bleiben | Unit | Schritt ohne Lease ausgenommen; Ereignis verbraucht |
| M6 | M1 über mehr Durchläufe als `maxAttempts` mit steuerbarer Uhr; danach lädt der Stand wieder | nie `FAILED`; der Abstand wächst bis 300 s; danach wirkt der Schritt genau einmal | Unit | Durchlauf zählt als Versuch; Abstand wächst nicht |
| M7 | `RECALCULATION_CATCHUP`, gestört ist A, B, C, je mit abgewiesenem Inhalt und mit falschem Digest; `RECALCULATION` mit einem Code, den die Prüfung nach dem letzten Versuch nicht kennt; `RULE_ACTIVATION`, `EVENT_PROCESSING` und `PROVISIONING_ORDER`, je mit einer Ausnahme ohne Fehlercode | die übrigen Mandanten werden bearbeitet; der Eintrag bzw. Auftrag des gestörten bleibt; bei `PROVISIONING_ORDER` heißt der Zähler `iam.work.tenant.failed` | Unit | je Lauf: allein `PERSISTENCE_UNAVAILABLE` gefangen |
| M8 | A, B, C; in B je einzeln ein Fehlercode außer `PERSISTENCE_UNAVAILABLE`, eine Ausnahme ohne Fehlercode, ein `java.lang.Error`; je mit `ALL_TENANTS` und `TENANT` B | bei den ersten beiden Ende mit `PERSISTENCE_UNAVAILABLE`, bei `ALL_TENANTS` laufen davor A und C; der Fehler trägt die Ausnahme aus B als Ursache; der `Error` verlässt den Aufruf unverändert | Unit | allein `PERSISTENCE_UNAVAILABLE` gefangen; allein Fehler mit Code gefangen; Code des Mandanten durchgereicht; Ursache fehlt; `Error` gefangen |
| M9 | B scheitert: zwei Läufe innerhalb von 300 s, einer danach, einer mit anderem Code; dann B gesund | Zähler 4, je mit `work` und `code`; Logeinträge 3, `WARN` mit `operation`, `tenant_id` B und `code`; weder A noch C noch Text der Ausnahme; ohne Fehlercode fehlt `code`; gesund nichts | Unit | Meldung fehlt; jeder Lauf schreibt einen Eintrag; Code des Aufrufs statt des Mandanten; Text der Ausnahme enthalten |
| M10 | Start der Komposition ohne eine Deklaration, die der gebundene Stand einer laufenden Instanz in A nennt; dazu laufende Instanzen eines zweiten Pakets in A und in B; `ProcessWorker` läuft | die Instanzen des zweiten Pakets in A und die in B erreichen ihr Ende; die erste bleibt `RUNNING`; nach einem Start mit der Deklaration endet auch sie | E2E | Ladefehler verlässt die Übernahme |
| M11 | `advance` für eine nicht ladbare fällige Instanz | `WAIT` mit der Wartezeit, keine Ausnahme; die Instanz wartet | Unit | Ausnahme verlässt `advance` |
| M12 | nicht ladbare Instanz, je einzeln: festgelegter Abbruch; abgelaufene Lease mit `stepAttempts` an der Höchstzahl; Ladeabweisung mit scheiterndem Audit | `ABORTED`; wartet; nichts ist gebucht, und der Mandant scheitert nach M8 | Unit | Abbruch verlangt den Stand; `FAILED`; Buchung ohne Audit |
| M13 | Vertragsfall `background-work`: Scheitern von B mit `PERSISTENCE_UNAVAILABLE`, anderem Code und ohne Code, je mit `ALL_TENANTS` und `TENANT` | wie M8 | Vertrag | eingespielte Verletzung je Mutation aus M8 außer `Error` und Ursache |
| M14 | M1 mit Beobachtungs-Adapter | `blf.process.step.deferred` um 1 mit `code`; ein Logeintrag mit `tenant_id`, `instance_id`, `step_id`, `code`; keine Meldung nach M9; bei einer Ladeabweisung mit Stand genau ein Ereignis nach `SPEC-041` i) je Durchlauf | Unit | Meldung fehlt; Mandant gemeldet; Ereignis fehlt |
| M15 | A scheitert dauerhaft, B hat mehr Fälliges als eine Gruppe; Abstand 1 h; je Worker | B ist lange vor Ablauf des Abstands fertig | Unit | Worker wartet den Abstand ab |
| M16 | Faden während A unterbrochen | kein weiterer Mandant, keine Meldung | Unit | Abbruch als Scheitern des Mandanten gefangen |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-486` Nr. 1 a): je Mandant höchstens eine Gruppe, aufsteigend | M3, M8; Reihenfolge und Gruppe: Bestand, `BGW-SC-06` |
| `SPEC-486` Nr. 1 b): jedes Scheitern, die übrigen bearbeitet, danach `PERSISTENCE_UNAVAILABLE` | M7, M8, M13 |
| `SPEC-486` Nr. 1 b): Backoff statt Abstand nach gescheitertem Aufruf | M15 |
| `SPEC-486` Nr. 1 b): Ausnahme als Ursache, in keinem Log | M8, M9 |
| `SPEC-486` Nr. 1 b): Abbruch des Fadens | M16 |
| `SPEC-486` Nr. 1 b): `DELETED` während des Aufrufs ausgelassen | Ausnahme: kein neuer Fall; `blf-engine` und `open-iam-provisioning` lassen ihn schon aus, in `blf-process` prüft es das Review |
| `SPEC-486` Nr. 1 c), `SPEC-1011`, `SPEC-1012`: Signal und Häufigkeit | M9, M7 |
| `SPEC-486` Nr. 3: allein die genannten Codes verlassen den Port | M7, M8, M13 |
| `SPEC-005` Nr. 3 und Nr. 4 a), `SPEC-124`: kein Versuch, Wiederholung, hält keine andere auf | M1 bis M6, M12 |
| `SPEC-454` Nr. 3 b): `WAIT` ohne Lease und Versuch | M11 |
| `SPEC-684`, `SPEC-128`: Meldung je Durchlauf | M14 |
| `SPEC-041` i), `SPEC-442` Nr. 1 c): Ereignis und Buchung in einer Transaktion | M12, M14 |
| `SPEC-486` Nr. 4: Vertragsfall | M13 |
| `SPEC-454` Nr. 7: der Worker führt fällige Instanzen aus | M3, M10 |
| `SPEC-486` Nr. 5: `Error` unverändert | M8; Behandlung im Worker: Ausnahme, [slice-567](slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md) |
| `SPEC-492` Nr. 3 e): Trennung je Zeile bei `EVENT_PROCESSING` | Ausnahme: Bestand, unverändert; der Lauf über die Mandanten M7 |
| [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), `SPEC-300` Nr. 11 (getrennt sind Daten, nicht Betriebsmittel) | Ausnahme: verlangt die Trennung des Laufs nicht; sie folgt aus `SPEC-486` |
| DoD Trennung / Meldung / Anleitung | M1 bis M8, M10 bis M13, M15, M16 / M9, M14 / Review |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Die Fassung der Spezifikation zu `SPEC-486` Nr. 1 b) und c) und zu „Übernahme nicht
möglich“ in `SPEC-124` liegt auf `main`, und §3 führt M1 bis M16.

**Start** (`next` → `in-progress`): [slice-296](../in-progress/slice-296-deklarierte-prozessereignisse-erzeugen.md)
liegt auf `main`. Kein Slice in `in-progress/` nennt in §3 `ProcessKernel.kt`, `RecalculationCatchup.kt` oder
`RecalculationRunner.kt` (Ort: die Pläne in `in-progress/`). Ein Planreview dieses Slice liegt unter
`docs/reviews/` und ist eingearbeitet. Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben,
nach dem Planreview und nach slice-296.

**Bindung nach außen:** Dieser Slice geht den übrigen Slices an `ProcessKernel.kt` voraus:
[slice-642](slice-642-urheber-ueber-berechnete-attribute-zaehlen.md), [slice-648](slice-648-entzug-im-zweifel.md),
[slice-699](slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md),
[slice-774](slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md) und
[slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): M7, M13 und M15 außerhalb des `ProcessWorker` mit `blf-engine`,
  `open-iam-provisioning` und dem Vertragsfall gehen als eigener Slice direkt danach. Bis dahin
  hält dort ein Fehler außer `PERSISTENCE_UNAVAILABLE` weiter die Mandanten dahinter auf.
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
  geschuldeter Entzug also ebenso spät. — **Ausgang:** bei der Closure.
- **Benachbarter Text:** [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) ändert `SPEC-454` Nr. 3 c)
  und den Prozesskern; wer zweiter ist, gleicht an. — **Ausgang:** bei der Closure.
- **Nicht lesbare Zeile:** Lässt sich die Zeile einer Instanz nicht lesen, scheitert weiter der ganze Mandant; die
  Meldung nennt ihn. — **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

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

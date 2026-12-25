# Slice slice-735: Wartende Prozessinstanzen ohne Broker nach dem Commit fortsetzen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) ·
[ADR-0006](../../adr/0006-transaktionale-outbox.md) · [ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md)

**Berührte Spec-Stellen:** `SPEC-492` Nr. 3 a), Nr. 4, 5 und 6 · `SPEC-440` Nr. 6 g) und h) · `SPEC-441` Nr. 5 ·
`SPEC-462` Nr. 6 · `SPEC-005` Nr. 4 c) · `SPEC-301` Nr. 5 b) und Nr. 6 a) · `SPEC-386` Nr. 6 · `SPEC-454` Nr. 7 ·
`SPEC-486` · `SPEC-420` · `SPEC-166` — gelesen, nicht geändert. Die zwei Sätze aus §4 liegen auf `main`.

**Verantwortlich:** Claude (Implementer), Zweig slice-735.

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Ohne Messaging-Adapter legt der Commit des Schreibers allein neue Instanzen an. Wartende Instanzen verarbeitet
`EVENT_PROCESSING` nach dem Commit; dieselbe Transaktion setzt `handledAt`. Ein Prozess, der auf das Ereignis seines
eigenen Befehls wartet, läuft damit weiter.

**Anlass:** Heute macht `ProcessKernel.start` beides im Commit des Schreibers. Wartet die Instanz auf das Ereignis ihres
eigenen `APPLY_COMMAND`, endet jeder Versuch mit `CONFLICT`, und sie steht am Ende auf `FAILED`; das Plan-Review zu
slice-296 hat das rot gesehen. Der Code weicht von `SPEC-492` Nr. 3 a) ab. Der Teil war in
[slice-711](../open/slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md) geplant und ist vorgezogen, weil
[slice-296](../in-progress/slice-296-deklarierte-prozessereignisse-erzeugen.md) erst danach schließen kann.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Verbraucher, `EVENT_DELIVERY`, `sentAt` —
  [slice-711](../open/slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md)
  (I4, I5, Z1 bis Z11): eigener Liefer-Punkt ohne Wirkung auf Instanzen.
- Merkmal der Installation mit Broker (`SPEC-492` Nr. 7 b) und c)) —
  [slice-711](../open/slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md) (Z10): Vor
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) legt es niemand an. Bis
  dahin
  schützt allein der gebundene Adapter des eigenen Prozesses (I9).
- `E2E-041`, `E2E-044`, `SEC-87` und `SEC-88` —
  [slice-711](../open/slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md) (X1 bis X4), weil sie Verbraucher
  brauchen.
- Der Weg mit Broker (`ProcessKernel.receive`) — Anlage und Vormerken bleiben dort zusammen, in der Transaktion des
  Empfangs.
- `EMIT_EVENT` und deklarierte Typen — [slice-296](../in-progress/slice-296-deklarierte-prozessereignisse-erzeugen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [x] **Trennung:** Der Commit des Schreibers legt neue Instanzen an und ändert keine wartende; ein Schritt darf auf das
      Ereignis seines eigenen Befehls warten (I6, I7, I8, I11).
- [x] **Verarbeitung:** `EVENT_PROCESSING` verarbeitet jede offene Zeile genau einmal wirksam (I1, I2, I3, I5, I12,
      I13, I16, I17).
- [x] **Lauf:** Der Worker der Referenzanwendung führt die Arbeit aus, auch nach einem Neustart (I9, I10, I15, I18).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot, auf committetem
      Stand in einer Wegwerfkopie; die Satztabelle in §3 stimmt mit dem gebauten Stand überein.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [x] `make port-signaturen-check` und `make process-proof-check` sind grün; der Signaturstand nennt allein den neuen
      Vertrag `WaitingProcesses`
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
- [x] Die Anwenderdokumentation nennt, dass eine wartende Instanz nach dem Commit weiterläuft, nicht in ihm.
- [x] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      jedes E2E-Target nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)). — Exit 0 auf `405475f00`.
- [x] `make gates` grün. — Exit 0 auf `405475f00` und auf `main` nach dem Merge (`4e966852f`).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

### Festlegungen für den Bau

1. **Eine Transaktion je Zeile.** `unhandled` liest ohne Zeilensperre, `markHandled` ist das Compare-and-Set. Liefert es
   `false`, rollt die Transaktion zurück. Eine Gruppe hat höchstens `SPEC-420` Zeilen, `more` nach `SPEC-486` Nr. 1.
2. **Sperrfolge der Verarbeitung** (`SPEC-386` Nr. 6): Rechtezähler geteilt, Mandantensatz geteilt mit Prüfung auf
   `ACTIVE`, bei Abbrüchen der Schlüssel der `commandId`, Korrelation, Instanzen aufsteigend, Audit.
3. **Sperrfolge im Schritt** (`SPEC-462` Nr. 6 d)): `ProcessCommandStep.candidate` sperrt die Korrelation der eigenen
   Instanz, bevor es die Instanz sperrt, zusammen mit der einer Folgeinstanz und in aufsteigender Folge. `undetermined`
   sperrt die Instanz und ruft danach `pathChange`, das eine Folgeinstanz anlegen kann; auch dort steht die Korrelation
   der Folgeinstanz vor der Instanz. Der Weg ohne Standwahl sperrt schon richtig.
4. **Anlage im Commit:** `start` hält weder `ExpectedEvent` fest noch merkt es vor. Heute bricht ein vorhandener Eintrag
   den ganzen Aufruf ab; diese Abkürzung entfällt für die Anlage, die ihren Schutz gegen Doppel an der Instanz selbst
   hat. Die Anlage sperrt weiter die Korrelation und liest die vorhandenen Einträge.
5. **Verarbeitung:** `ExpectedEvent` festhalten, dann vormerken bzw. einen festgelegten Abbruch ausführen. Besteht der
   Eintrag schon, wirkt sie nicht erneut und setzt `handledAt`.
6. **Scheitert eine Zeile,** bleibt sie offen und wird nach dem Backoff (`SPEC-166`) erneut versucht; die übrigen laufen
   weiter. `unhandled` kennt kein `after`. Vorschlag: gescheiterte Kennungen im Speicher des Replikats führen und die
   Gruppe um ihre Zahl größer lesen; dann braucht es keinen neuen Port.
7. **Worker:** in `blf-engine`, Paket `adapter.driving`, eingebunden in der Basiskomposition. Mit Messaging-Adapter
   ist die Arbeit ohne Wirkung.

### Abgleich mit dem Code am 2026-12-24

Gelesen am Stand `df4150482`. Die Festlegungen 1 bis 7 gelten; genauer:

- **Eigene Klasse:** Das Festhalten, Vormerken und Abbrechen zieht aus `ProcessEvents` nach `ProcessWaitingEvents`
  (neue Datei in `blf-process`). `ProcessKernel` setzt `WaitingProcesses` um und reicht weiter; er wächst um zwei
  Zeilen, weil `solid-check` 600 Zeilen je Klasse zulässt und der Zweig von slice-296 dort schon nahe ist.
- **Zu 1:** `markHandled` steht vor der Verarbeitung. Liefert es `false`, hat die Transaktion noch nichts geschrieben;
  sie endet ohne Wirkung statt mit einem Rollback.
- **Zu 3:** `candidate` und `undetermined` nutzen dieselbe Funktion: beide Korrelationen aufsteigend, dann die Instanz.
- **Zu 6:** Ein Konflikt nach den Versuchen nach `SPEC-445` und jede Ausnahme der Verarbeitung gelten der Zeile. Eine
  andere Ausnahme der Datenhaltung endet für den Mandanten mit `PERSISTENCE_UNAVAILABLE` (`SPEC-486` Nr. 1 b)).
- **Zu 7:** Der vorhandene Worker erhält einen weiteren Port; ein eigener entsteht nicht. „Mit Messaging-Adapter“ ist in
  der Basiskomposition `calculationMessaging != null`. `BlfModelComposition` hat keinen Prozesskern: Ihre Arbeit setzt
  allein `handledAt`.
- **Ladeabweisung (`SPEC-041` i)):** Bisher schrieb der Schreibweg das Audit, wenn der Stand einer wartenden Instanz
  nicht ladbar war. Diese Lesung liegt jetzt in `EVENT_PROCESSING`; dort entsteht es in eigener Transaktion mit der
  `correlationId` des Ereignisses, wie bei `RULE_ACTIVATION`. Dafür steht unten die Zelle I14.
- **Prüfer der Prozessübergänge:** `JvmProofPolicy.java` und `AuthorityRules.java` in `tools/repo/process-proof/`
  nennen die Orte namentlich. Die Kanten von `markOne` und `markWaiting` ziehen mit der Klasse um, `accept` zu `create`;
  es fällt keine weg.
- **Teststufe von I1, I2 und I12:** Die Integrationseinheit der Persistenz hängt nach der Build-Form in `.a-check.yml`
  allein von `blf-testing` ab, nicht von `blf-engine` und `blf-process`; die Regel bleibt unverändert. Der
  PostgreSQL-Teil dieser Zellen läuft deshalb in `make e2e-embedded` mit der Basiskomposition und Objektbefehlen.
- **Prozessrolle am Broker:** Die Basiskomposition bindet den Prozesskern immer. Mit Messaging-Adapter führt sie deshalb
  stets die Rolle `process` (`SPEC-429` Nr. 5 d), `SPEC-440` Nr. 6 h)); der Schalter `processEventsFromBroker` entfällt.
  Vor der Trennung setzte der Commit des Schreibers wartende Instanzen auch in der Form ohne diese Rolle fort, danach
  täte es niemand.

### Dateien

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Process.kt`, `tools/repo/ports/signaturstand.txt` | update | Vertrag `WaitingProcesses` neben `ProcessStarter` |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/` (Umsetzung von `EVENT_PROCESSING`) | neu | Verarbeitung |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/adapter/driving/RecalculationWorker.kt` | update | Lauf |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` | update | Trennung von `accept`; `receive` ruft beide Teile |
| ebenda `ProcessWaitingEvents.kt` | neu | Fortsetzung wartender Instanzen |
| `tools/repo/process-proof/JvmProofPolicy.java`, `AuthorityRules.java` | update | Orte der umgezogenen Übergänge |
| ebenda `ProcessCommandStep.kt` | update | Sperrfolge |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt`, dort auch `BlfModelComposition.kt` prüfen; `tools/repo/process-proof/soll.tsv` | update | Verdrahtung und ihr Nachweis |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/BackgroundWorkScenarios.kt` samt Speicherdoppel | update | Ruhen im gesperrten Mandanten prüfen statt als ungeprüft ausweisen |
| `blf/core/blf-engine/src/test/`, `blf/core/blf-process/src/test/`, `blf/testing/blf-testing/src/test/`, `referenzanwendung/src/durchstich/` | neu / update | Fälle je Teststufe, bestehende Fälle unten |
| `referenzanwendung/src/test/`: `KompositionsStartTest.kt`, `BasiskompositionTest.kt` | update | Prozessrolle folgt aus dem Adapter (I15 a); ein Fall entfällt |
| `referenzanwendung/src/durchstich/`: `ProzessKorrelationDurchstichTest.kt`, `CalculationMessagingDurchstichTest.kt`, `ProzessBrokerDurchstichTest.kt`, `CalculationGraphFixture.kt` | update | I15 b; mit Adapter beide Abonnements; der Schalter der Fixture heißt `withProcess` und gilt Regelpaket und Recht |
| `docs/user/auftraege-und-warteschlangen.md`, `harness/sensors/durchstich.md`, `harness/sensors/test.md`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Verhalten, Sensor-Beschreibungen, Matrix, Stempel aus den Läufen. `harness/README.md` bleibt unverändert: Die Zeilen von `make test` und `make e2e-embedded` haben die erlaubte Länge schon erreicht, und die Bindung ändert sich nicht |

**Größe:** etwa 6 Kotlin-Dateien im Hauptcode, keine Tabelle, keine DDL.

**Bestehende Fälle, die das Vormerken im Commit erwarten können.** Sie rufen danach zusätzlich `EVENT_PROCESSING` auf
oder starten den Worker; ihre Erwartung an das Ergebnis bleibt:

- `blf-process`: `ProcessKernelTest`, `ProcessKernelFixture`, `ProcessKernelGrundlageTest`,
  `ProcessUndeterminedAttributeTest`
- `blf-testing`: `ProcessWorld`, `ProcessInstanceQueriesTest`, `ProcessActivationTest`, `RuleActivationRejectionTest`
- `blf-engine`: `RuleStandsLoadCheckTest`
- `referenzanwendung`: `ProzessTest`, `ProzessArbeitsTest`, `ProzessKorrelationDurchstichTest`,
  `ProzessStandwahlPostgresTest`, `ProzessAktivierungDurchstichTest`
- Fälle, die offene Zeilen über `unhandled` lesen (`MutationRightsFixture`, `ModelRecalculationPostgresTest`,
  `RecalculationPriorityFixture`, `BrokerIntakePostgresFixture`): Mit laufendem Worker verschwinden Zeilen aus dieser
  Lesung.

### Zellen

**Zustandsraum:** Zeile (`handledAt` leer, gesetzt) × `ExpectedEvent` (fehlt, besteht) × Instanz (keine, wartend, noch
vor dem Warteschritt, vom Ereignis selbst angelegt, mit festgelegtem Abbruch) × Mandant (aktiv, gesperrt, zur Löschung
vorgemerkt) × Adapter (keiner, gebunden) × Prozesskern (gebunden, keiner).

„E2E“ läuft in `make e2e-embedded`, „Unit“ in `make test`, „Integration“ in `make integration-test`. Die Zellen sind im
Zuschnitt gelesen ([Nachschau](../../../reviews/2026-12-24-ereignisse-eines-prozesses-review.md),
Teil 3), der Plan im Planreview ([Bericht](../../../reviews/2026-12-24-slice-735-bis-738-plan-review.md)). Jede
Zelle ist gefahren und wird unter ihrer Mutation rot. I4 ist hier nicht vergeben, sie bleibt in slice-711.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| I1 | wartende Instanz, passendes Ereignis; daneben eine, die den Warteschritt noch nicht erreicht hat | jede läuft einmal weiter; `handledAt` in derselben Transaktion; Urheber aus der Zeile | Unit, E2E | `handledAt` in eigener Transaktion |
| I2 | (a) Abbruch vor dem Commit; (b) zwei Worker zugleich | genau eine Fortsetzung und ein Eintrag | E2E | (a) `handledAt` vor der Verarbeitung festgeschrieben; (b) `false` von `markHandled` übergangen und der vorhandene Eintrag nicht beachtet |
| I3 | Zeile ohne wartende Instanz; danach entsteht eine, die auf den Typ wartet und deren auslösendes Ereignis nicht später entstand; daneben ohne Prozesskern | `handledAt` gesetzt und `ExpectedEvent` festgehalten, sonst keine Wirkung; die spätere Instanz merkt es bei der Anlage vor; ohne Prozesskern allein `handledAt` | Unit | Eintrag nur bei wartender Instanz |
| I5 | Mandant gesperrt bzw. zur Löschung vorgemerkt, daneben ein aktiver; danach `RESUME` bzw. `CANCEL_DELETION`; danach `eraseTenant` der Outbox | `handledAt` leer, Instanz unverändert, kein Eintrag, Ergebnis `WorkResult(0, false)` für diesen Mandanten; der aktive läuft; danach `RESUME` bzw. `CANCEL_DELETION`: genau einmal; nach `eraseTenant` ist die Zeile unverarbeitet entfernt | Unit | Zustand des Mandanten nicht geprüft |
| I6 | eigene Instanz: `APPLY_COMMAND`, danach `WAIT_FOR_EVENT` auf das Ereignis des Befehls; je mit und ohne Standwahl | der Schritt gelingt beim ersten Versuch, der Befehl wirkt einmal; nach `EVENT_PROCESSING` ist der Warteschritt erfüllt (bisher W4 in slice-296) | Unit, E2E | Vormerken im Commit des Schreibers |
| I7 | auslösendes Ereignis, dessen Instanz schon im Commit entstand und auf denselben Typ wartet | keine zweite Instanz, keine Vormerkung an ihr selbst; `handledAt` gesetzt | Unit | Verarbeitung legt auch Instanzen an; Vergleich mit `triggerEventId` entfällt |
| I8 | Befehl mit Standwahl, dessen Ereignis eine neue Instanz anlegt, zugleich `EVENT_PROCESSING` für dieselbe Korrelation; ebenso ein Wegwechsel mit Folgeinstanz. Überschneidung über eine Barriere gesteuert: Die erste Seite hält nach ihrer ersten Sperre an, bis die Datenbank die zweite als wartend ausweist oder diese ihre erste Sperre erhalten hat; mit Zeitgrenze | beide enden ohne Verklemmung, kein Versuch verbraucht (bisher W7 in slice-296); keine Transaktion endet mit `40P01`. Der Fall zählt diesen SQL-Zustand an der `UnitOfWork`, weil der Kern ihn als `CONFLICT` ohne Versuch wiederholt. | E2E | eigene Instanz vor der Korrelation gesperrt |
| I9 | (a) vor `READY`; (b) nach `shutdown`; (c) mit Messaging-Adapter | keine Wirkung, `handledAt` bleibt leer | Unit | (a), (b) Arbeit läuft unabhängig vom Zustand; (c) Arbeit läuft mit Adapter |
| I10 | Neustart nach dem Commit des Ereignisses, vor seiner Verarbeitung | die wartende Instanz läuft danach einmal weiter | E2E | Worker nicht eingebunden |
| I11 | wartende Instanz mit festgelegtem Abbruch, passendes Ereignis | `ABORTED` mit einem Audit in der Transaktion der Verarbeitung; der Schreiber ändert die Instanz nicht (`SPEC-005` Nr. 4 c)) | Unit | Abbruch im Commit des Schreibers |
| I12 | Altbestand: mehr offene Zeilen als eine Gruppe, deren Ereignis schon vorgemerkt bzw. verbraucht ist, je mit bestehendem und mit abgelaufenem Eintrag | `handledAt` gesetzt, keine zweite Vormerkung und kein zweiter Warteschritt erfüllt; erste Gruppe mit `more` wahr, letzte mit `more` falsch | Unit, E2E | Vergleich mit den schon vermerkten Kennungen entfällt; Lauf ohne Gruppe |
| I13 | die älteste Zeile scheitert dauerhaft (Stand ihrer Instanz nicht ladbar), Gruppengröße 1 | sie bleibt offen und wird nach dem Backoff erneut versucht; spätere Zeilen werden verarbeitet; ein zweiter Mandant mit offener Zeile läuft im selben Aufruf weiter | Unit | Ausnahme beendet den Lauf; immer nur die erste Gruppe; Ausnahme einer Zeile beendet den Lauf über die Mandanten |
| I14 | der Stand der wartenden Instanz ist beim Laden abgewiesen | die Zeile bleibt offen; je Versuch ein `RULE_PACKAGE_CHANGE` mit `LOADED`, `REJECTED` und der `correlationId` des Ereignisses | Unit | Ausnahme ohne Audit vermerkt |
| I15 | Basiskomposition mit Messaging-Adapter, ohne weitere Angabe: (a) Abonnements beim Start; (b) Ereignis mit Startdefinition und wartender Instanz | (a) genau `recalculation` und `process` mit ihren Typen; (b) der Commit legt keine Instanz an und ändert keine; vor dem Empfang ist `awaited` der wartenden leer; nach dem Empfang der Rolle `process` ist die neue angelegt, und die wartende läuft einmal weiter; eine zweite Zustellung derselben Nachricht ändert nichts | (a) Unit, (b) E2E | (a) Rolle `process` fehlt; (b) Schreiber ruft `ProcessStarter` auch mit Adapter; Empfang der Rolle `process` legt an, ohne wartende Instanzen fortzusetzen |
| I16 | Anlage einer Instanz im Commit des Schreibers und Verarbeitung eines offenen Ereignisses derselben Korrelation, auf das sie wartet, überschneiden sich. Die erste Seite hält nach ihren Schreibungen vor dem Commit an, bis die Datenbank die zweite als wartend ausweist oder diese geendet hat; beide Reihenfolgen | die zweite Seite wartet; danach steht das Ereignis genau einmal in `awaited` der neuen Instanz, und sie läuft einmal weiter | E2E | Anlage ohne Sperre der Korrelation, in beiden Reihenfolgen |
| I17 | offenes Ereignis der Korrelation von vor dem Auslöser, verarbeitet nach der Anlage; daneben eines mit demselben Zeitpunkt wie der Auslöser | das ältere setzt `handledAt` und bleibt ohne Vormerkung; das gleichzeitige zählt | Unit | Vergleich mit `triggerOccurredAt` entfällt |
| I18 | neutrale Modellkomposition mit offenem Ereignis | ihr Worker setzt `handledAt` | E2E | Worker ohne `EVENT_PROCESSING` |

**Zu I12:** Vor der Trennung hat der Schreiber jedes Ereignis schon verarbeitet, aber nie `handledAt` gesetzt. Eine
Instanz führt auch verbrauchte Ereignisse weiter; daran erkennt die Verarbeitung sie, wenn der Eintrag abgelaufen ist.

### Satztabelle

| Satz | Zelle oder Ausnahme mit Grund |
|---|---|
| `SPEC-492` Nr. 3, Anlage im Commit | I6, I7 |
| `SPEC-492` Nr. 3 a), wartende Instanzen nach dem Commit | I1, I2, I3, I12 |
| `SPEC-492` Nr. 4, Urheber aus der Zeile | I1 |
| `SPEC-492` Nr. 5, Verarbeitung ruht im gesperrten Mandanten (Satz aus §4) | I5; Zustellung an Verbraucher: [slice-711](../open/slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md) |
| `SPEC-492` Nr. 6, Lauf | I9, I10, I13 |
| `SPEC-041` i), Audit einer Ladeabweisung | I14 |
| `SPEC-440` Nr. 6 h), `WaitingProcesses` legt keine Instanz an und ruft allein `EVENT_PROCESSING` (Satz aus §4) | I3, I7, I11 |
| `SPEC-440` Nr. 6 h), `SPEC-429` Nr. 5 d), mit Adapter legt allein die Rolle `process` an | I15 |
| `SPEC-462` Nr. 6 a) und c), Vormerken und Festhalten | I1, I3, I7 |
| `SPEC-462` Nr. 6 d), `SPEC-386` Nr. 6, Sperrfolge | I8 |
| `SPEC-462` Nr. 6 d), Anlage und Verarbeitung nacheinander unter der Sperre der Korrelation | I16 |
| `SPEC-462` Nr. 6, ein Ereignis zählt nicht vor dem Auslöser | I17 |
| `SPEC-005` Nr. 4 c), Abbruch durch das nächste Ereignis | I11 |
| `SPEC-301` Nr. 5 b), eine entfernte offene Zeile bleibt ohne Wirkung | I5; den Löschlauf selbst belegt slice-458 |
| `SPEC-166`, Backoff einer gescheiterten Zeile | I13 |
| `SPEC-420`, Größe einer Gruppe | I12 |
| `SPEC-441` Nr. 5, `unhandled` und `markHandled` | I2, I12 |
| `SPEC-454` Nr. 7, Anlage im Commit der Mutation | I6, I7 |
| `SPEC-486` Nr. 1 und Nr. 1 a), Gruppe und Mandanten | I5, I12, I13 |
| `SPEC-486` Nr. 5 (`Error` im Worker) | Ausnahme: [slice-567](../open/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md); `EVENT_PROCESSING` zählt dort zu c), Arbeit ohne Zählung |
| `SPEC-492` Nr. 3 b) bis g), Nr. 7, Nr. 8 | Ausnahme: [slice-711](../open/slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md) bzw. [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) (Warten auf ein Ereignis) | I1, I6 |
| [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b), Aufträge ruhen im gesperrten Mandanten | I5 |
| [ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md), Fitness Function, Zeile „Smoke der Basiskomposition“ (Betrieb und Wiederanlauf ohne Broker) | I10 in E2E für die Instanzen; für Verbraucher X1 in slice-711 |
| ebenda, Zeile „E2E ohne Messaging-Adapter“ | Ausnahme: [slice-711](../open/slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md) und [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), die Szenarien brauchen Verbraucher |
| ebenda, Zeilen „Vertragsfälle“, „E2E je Adapter“, „E2E“ (`E2E-027`), „Security-Negativtests“, „Architekturtest“ | Ausnahme: gelten dem Adapter; dieser Slice ändert ihn nicht |
| [ADR-0006](../../adr/0006-transaktionale-outbox.md), Fitness Function, Zeile „Smoke der Basiskomposition“ (Crash nach Commit verliert kein Event) | I2 (a), I10 |
| ebenda, Zeilen zu `E2E-005`, `E2E-011` und `REG-E2E-011` | Ausnahme: [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md); Inhalt und Anhängen der Zeile bleiben gleich |

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `BasiskompositionTest` „Broker-Prozessbetrieb verlangt einen Intake vor dem Start“ | `KompositionsStartTest` „Die Basiskomposition fordert die Abonnements ihrer gebundenen Brokerrollen an“ | Ziel hält alles |

Die Form „Rolle ohne Adapter“ lässt sich nicht mehr angeben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Bau ist vom Nutzer freigegeben (2026-12-24).

**Einplanung** (`open` → `next`): Planreview bestanden
([Bericht](../../../reviews/2026-12-24-slice-735-bis-738-plan-review.md)).

**Start** (`next` → `in-progress`):

- Erfüllt am 2026-12-24: Die beiden Sätze der Spezifikation sind geprüft und liegen auf `main`. Nach `SPEC-492` Nr. 5
  ruht die Verarbeitung der Instanzen im gesperrten Mandanten, bis er wieder `ACTIVE` ist; `SPEC-440` Nr. 6 g) und h)
  nennen den Vertrag `WaitingProcesses` neben `ProcessStarter`.
- [slice-567](../open/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md) liegt in `done/` oder nicht in
  `in-progress/`: Beide ändern den Worker.
- Außer slice-296 und slice-634 nennt kein Slice in `in-progress/` in §3 `ProcessKernel.kt`, `ProcessCommandStep.kt`
  oder `Basiskomposition.kt`.

**Folge auf `main` bei gemeinsamen Dateien:**

1. [slice-634](../done/slice-634-quelle-der-gleichheitsformen-beim-start-verlangen.md) geht zuerst; er ist gebaut
   und berührt allein die Startprüfung in `Basiskomposition.kt`.
2. Dieser Slice folgt vor [slice-296](../in-progress/slice-296-deklarierte-prozessereignisse-erzeugen.md). Dessen Zellen
   W1, W3, P3 und die Reste von E13 und R1 werden erst mit der Trennung grün; umgekehrt braucht hier keine Zelle
   `EMIT_EVENT`. slice-296 zieht `ProcessKernel.kt` und `Basiskomposition.kt` nach und baut bis dahin seine übrigen
   Zellen.
3. slice-567 kommt danach. Er wartet ohnehin auf slice-290 und nimmt `EVENT_PROCESSING` mit auf.

**Bindung nach außen:** in `done/`, bevor
[slice-296](../in-progress/slice-296-deklarierte-prozessereignisse-erzeugen.md) schließt und bevor
[slice-711](../open/slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md) startet.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Festlegung 6 braucht einen neuen Port oder eine Tabelle.
- `in-progress` → `open` (blockiert): I8 zeigt trotz der Sperrfolge aus Festlegung 3 eine Verklemmung; der Architect
  entscheidet.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Eine wartende Instanz läuft erst nach dem nächsten Durchlauf des Workers weiter, bei Leerlauf nach bis zu 1 s
  (`SPEC-512`), bisher im Commit. Fälle mit knapper Frist können daran scheitern. — **Ausgang:** entfallen. Der volle
  Lauf von `make e2e-embedded` auf `d3022a3c0` war mit 285 Fällen grün. Die Verzögerung steht in der
  Anwenderdokumentation.
- Altbestand: Der erste Lauf geht alle Zeilen ohne `handledAt` durch. Es gibt kein Release, und Gruppen begrenzen die
  Last. — **Ausgang:** entfallen. I12 belegt die Gruppen und dass ein vermerktes Ereignis nicht erneut wirkt.
- `sentAt` setzt erst slice-711; bis dahin bleiben Zeilen liegen wie heute. — **Ausgang:** weiter offen, Träger
  [slice-711](../open/slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md): `sentAt` gehört dort zum Ziel.
- Läuft die Frist eines Warteschritts in der Sperre des Mandanten ab, kann nach dem Aufheben der Ablauf vor dem ruhenden
  Ereignis wirken, und die Instanz geht auf `FAILED`. Die Spezifikation legt die Reihenfolge nicht fest. Betroffen sind
  allein Zeilen, die bei der Sperre noch offen waren. — **Ausgang:** entfallen. Das Review hat die Festlegung gefunden
  (F-5): Nach `SPEC-462` Nr. 6 b) zählt, was beim Ablauf vorgemerkt ist. Die Anwenderdokumentation nennt es, auch für
  einen Rückstand der Worker.
- Eine dauerhaft scheiternde Zeile bleibt offen, ohne dass der Betreiber eine Meldung erhält. — **Ausgang:** weiter
  offen, im Register als
  [Arbeit scheitert ohne Zähler](../observations/BEO-ALL/scheiternde-arbeit-ohne-zaehler/evidence/slice-735.md). Genauer
  als oben: Jeder gescheiterte Versuch steht als `WARNING` im Log, ein Zähler fehlt. Ein Signal legt `SPEC-492` Nr. 3 e)
  allein für Verbraucher fest; die Frage geht an den Architect.
- Auf dem Weg mit Broker prüft die Rolle `process` den Zustand des Mandanten nicht. Dieser Slice ändert daran nichts;
  die Festlegung steht noch aus. — **Ausgang:** weiter offen, im Register als
  [Empfang bei Sperre](../observations/BEO-ALL/broker-empfang-im-gesperrten-mandanten/evidence/slice-735.md).
  Die Frage geht an den Architect.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

**Closure am 2026-12-25.** Ohne Messaging-Adapter legt der Commit des Schreibers allein neue Instanzen an.
Wartende setzt der Worker danach fort, in derselben Transaktion wie `handledAt`. Ein Prozess, der auf das Ereignis
seines eigenen Befehls wartet, läuft damit weiter statt auf `FAILED` zu enden. Mit Adapter folgt die Rolle `process`
immer aus dem gebundenen Adapter; der Schalter `processEventsFromBroker` ist entfallen.

- **Gemeinsame Läufe:** `make gates`, `make e2e-embedded` und `make keycloak-e2e-embedded` liefen auf `405475f00`
  zusammen mit [slice-602](../done/slice-602-ziel-nur-mit-handelndem-principal-entfernen.md), je Exit 0; danach
  kommen allein Dateien unter `docs/` dazu.
- **Nach dem Merge:** `make gates` auf `main`, `4e966852f`, Exit 0.
- **Was hat funktioniert:** Der Planreview fand vor dem Bau, dass die Mutation zu I8 an der ersten Erwartung grün
  bliebe, weil der Kern eine Verklemmung still wiederholt. Der Fall zählt deshalb `40P01`.
- **Was ging anders als geplant:**
  - Die Trennung machte aus der Form „Adapter ohne Prozessrolle“ einen Stillstand; I15 und der Wegfall des Schalters
    kamen beim Bau hinzu, ebenso I14.
  - Die Verifikation fand zwei Zusagen ohne Fall; I16 bis I18 kamen danach. Der Hauptcode blieb unverändert.
- **Review und Verifikation:** beide ohne Fehler im Code
  ([Review mit Nachschau](../../../reviews/2026-12-24-slice-735-review.md),
  [Verifikation](../../../reviews/2026-12-25-slice-735-verifikation.md)). F-1 bis F-5 und N-1 sind behoben. V-1 schließt
  I16, V-2 schließt I17, V-3 schließt I18, V-4 die Dateitabelle in §3.
- **Lerneintrag, benannte Lücke:** Kein Fall hielt die Sperre der Korrelation in der Anlage (V-1). Ohne sie geht ein
  Ereignis verloren, und alles blieb grün.
  - Die Zellen folgten dem neuen Code. Die Sperre in der Anlage war alt und unverändert; tragend wurde sie erst durch
    die Trennung. Vorher nahm ein Aufruf beide Teile vor.
  - Die Satztabelle führte die Sperre in einer Zeile als „Sperrfolge“ und verwies auf I8. I8 belegt, dass nichts
    verklemmt, nicht, dass nichts verloren geht.
  - Das Review las die Sperre im Code und hielt das Rennen zu Recht für gelöst, mutierte sie aber nicht. Eine richtige
    Begründung ersetzte den Beleg.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Teilt ein Slice einen Ablauf in zwei Teile, die nebeneinander
  laufen, bekommt jede Sperre, die beide teilen, eine Zelle mit Überschneidung und der Frage nach Verlust, auch wenn ihr
  Code unverändert ist. Die Mutation nimmt die Sperre je Seite einzeln weg.
- **Verkörpert:** nichts. Die Regel zur tragenden Stelle ohne Fall besteht schon.
- **Beobachtungs-Register:** Beleg zu
  [Tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-735.md) (V-1, V-2); neu
  sind die beiden Einträge aus §6. Von den vier Einträgen aus §8 trat keiner ein. Übrige Befunde ohne Eintrag: im Slice
  behoben.
- **Übergaben:**
  - [slice-296](../in-progress/slice-296-deklarierte-prozessereignisse-erzeugen.md) hat diesen Zweig schon eingemischt
    und seine wartenden Zellen gebaut. Er zieht I16 bis I18 mit dem nächsten Merge nach und bildet `soll.tsv` neu.
  - [slice-280](../in-progress/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) und
    [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) folgen
    auf `main` nach slice-296, [slice-567](../open/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md) nimmt
    `EVENT_PROCESSING` mit auf; ihre Pläne nennen es schon.
  - [slice-742](../in-progress/slice-742-code-beispiele-in-der-anleitung-zur-komposition.md) sagt beim Beispiel zur
    Hintergrundarbeit, dass `RecalculationWorker` auch wartende Instanzen fortsetzt.
- **Drei Paarungen:** Anker entfällt, es ist keine Regel verkörpert. Die Folge-Slices liegen vor. Zu den zwei offenen
  Fragen aus §6 gibt es noch keinen Slice; der Architect entscheidet zuerst. Die Belege im Register liegen vor. Die
  Prüfung der Wellen-Closure steht aus.
- **Risiken aus §6:** drei entfallen, drei weiter offen; Ausgänge dort.

### Mutationen zu I16 bis I18

In einer Wegwerfkopie von `07039f898`, je Mutation einzeln. Ohne Mutation sind die Fälle grün.

| Zelle | Mutation | Rot |
|---|---|---|
| I16 | Anlage ohne Sperre der Korrelation | „Anlage und Verarbeitung derselben Korrelation verlieren kein Ereignis“, in zwei Läufen |
| I17 | Vergleich mit `triggerOccurredAt` entfällt | „Ereignis von vor dem Ausloeser setzt die wartende Instanz nicht fort“ |
| I18 | Worker ohne `EVENT_PROCESSING` | „Worker der neutralen Komposition verarbeitet die offenen Ereignisse“ |

I16 bricht unter der Mutation in der Reihenfolge ab, die zuerst läuft. Dass ohne die Sperre beide Reihenfolgen das
Ereignis verlieren, belegen die zwei Proben der Verifikation.

### Läufe

| Target | Commit | Exit |
|---|---|---|
| `make e2e-embedded`, vor dem Review | `c5ca9ea01` | 0 |
| `make e2e-embedded` | `d3022a3c0` | 0 |
| `make keycloak-e2e-embedded` | `d3022a3c0` | 0 |
| `make gates` | `d3022a3c0` | 0 |
| `make process-proof-check` | `07039f898` | 0 |
| `make test` | `07039f898` | 0 |
| `make gates`, gemeinsam mit slice-602 | `405475f00` | 0 |
| `make e2e-embedded`, gemeinsam mit slice-602 | `405475f00` | 0 |
| `make keycloak-e2e-embedded`, gemeinsam mit slice-602 | `405475f00` | 0 |

Die Läufe auf `d3022a3c0` gelten für den Endstand nicht mehr: I16 bis I18 und slice-602 ändern Testquellen und
Hauptcode.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert
`blf-api`, `blf-engine`, `blf-process` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** beim Bau am 2026-12-24 gegen das
[Register](../observations/README.md) gesichtet. Es berühren den Slice: `BEO-ALL/fitness-mutation-wirkungslos` (jede
Mutation wird vor dem Lauf auf Wirkung am Text geprüft), `BEO-ALL/rot-bedingung-eines-falls-nicht-benannt` (Spalte „Rote
Mutation“ in §3), `BEO-ALL/hintergrundlauf-aendert-den-testaufbau` (Fälle, die offene Zeilen lesen, laufen ohne Worker)
und `BEO-ALL/waechter-verliert-gegenstand-beim-umbau` (Kanten in `AuthorityRules.java` ziehen um).

Alle berührten Sub-Areas GF.

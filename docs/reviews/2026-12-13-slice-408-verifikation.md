# Verifikation: slice-408 — 2026-12-13

**Gegenstand:** slice-408, Zweig `slice-408`, Stand `2c36cb6fe` auf der Basis `12e16723b`. Der Stand enthält die
Nacharbeit zum Review und dessen Nachschau. `main` ist nicht hineingemergt.

**Prüfgrundlage:** DoD, §1 (Ausgang je Punkt E1 bis E13, „Ausdrücklich NICHT“), §3 (Datei-Tabelle, Matrix,
Mutationen, „Benannt statt gebaut“), §5 und §6 des Plans; §3 von slice-332 (E1 bis E13, V7, V9, K2);
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4;
`SPEC-357` Nr. 1 bis 7, `SPEC-445`, Fehlercode `INSTALLATION_CONFIGURATION_INVALID`, `SPEC-440` Nr. 6 g),
`SPEC-539`, `SPEC-542` Anm. 10 Nr. 6 und Nr. 7;
[LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) i),
[LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) a);
CO-008 R-45 und R-46 gegen die Carveout-Vorlage (`v7.0.0` · `templates/docs/plan/carveouts/carveout.template.md`);
das Review von slice-408 samt Nachschau (F-1 bis F-6, N-1).

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Alle Läufe mit `systemd-run --user --scope -p MemoryMax=…` und `timeout`, vorher `pgrep -ax make` ohne Treffer,
höchstens einer zur selben Zeit.

- **`make test`** im Arbeitsbaum des Zweigs (8G): Exit 0. 46 von 48 stempelbaren Einheiten übernommen, Stichprobe
  `test-open-iam-testing-jdk25` und `test-referenzanwendung-jdk21`, beide `PASS`. Die Testklassen des Slice liefen
  dabei nicht, weil ihr Stempel übernommen wurde; sie liefen im Wegwerfbaum (unten).
- **`make stempel-check`** ohne Docker (4G): Exit 0 mit „Selbstprobe und Stempel gueltig“. Keine Integrations- oder
  Generator-Einheit wird mit fehlendem oder ungültigem Stempel genannt
  ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- **`make coverage-check`** (4G): Exit 0, 22 Module, keines unter der Untergrenze. `blf-security` hat 97,6 % Zeilen
  (993/1017) bei der Untergrenze 95.
- **Gezielte Gradle-Tests** in einem Wegwerf-Arbeitsbaum von `2c36cb6fe` neben dem Repo (6G, danach entfernt):
  `:blf-security:test` und `:blf-testing:test` mit `--tests '*OperatorBinding*'`. Grün: `OperatorBindingCodecTest` 3,
  `OperatorBindingValidationTest` 12, `OperatorBindingAdoptionTest` 3, `OperatorBindingOperationsTest` 23 Fälle, ohne
  Fehler und Auslassung. Das sind die 40 Fälle der Mutationstabelle und der Fall zu E5' aus der Nacharbeit.
- **Mutationen** im selben Wegwerfbaum, je ein Lauf mit demselben Filter, danach zurückgesetzt:

  | Mutation | Änderung | Ergebnis |
  |---|---|---|
  | M17 (E8) | `releaseClaims`: `require(limit >= 0)` | rot: allein „Freigabe mit Grenze unter 1 ist ein Programmfehler und gibt nichts frei“ |
  | M21 (E11) | `notifyRemoval`: `distinct()` entfernt | rot: allein „ein Ziel zweier Kennungen wird einmal entfernt und das Ereignis nennt beide“ |
  | M9 (E10) | Endpunkt: `scheme.isNotEmpty()` statt `isNotBlank()` | rot: „Endpunkt nennt Schema und Host …“ und „Angabe aus Leerraum nennt nichts …“ |

  Jede wird so rot, wie die Mutationstabelle in §3 sagt.
- **`make docs-check-host`** auf dem Stand mit diesem Bericht: Exit 0.

Gelesen habe ich die folgenden Belege des Implementers, ohne sie zu wiederholen:

- `.harness/state/gates-passed.head` nennt `ae4262803`. Damit ist `make gates` an dem Stand grün durchgelaufen, nach
  dem allein Stempel (`439b74adc`, `23f77a1d9`) und die Nachschau des Reviews (`2c36cb6fe`, eine Datei unter
  `docs/reviews/`) folgen. Die Stempel deckt mein Lauf von `make stempel-check`, die Datei mein Lauf von
  `make docs-check-host`.
- Die Mutationstabelle in §3 (M1 bis M31) und M30 in der Nachschau des Reviews.

Nicht gefahren habe ich `make gates`, `make integration-test` und die E2E-Targets. Der Diff ändert keinen Auslöser
nach `SPEC-542` Anm. 10 Nr. 7, siehe V-2.

## DoD

- **E1 und E2:** erfüllt. `AdoptOperatorBindings` führt `TRANSACTION_MAX_ATTEMPTS = 5` als Vorgabe und weist ein
  Budget unter 1 beim Aufbau mit `BlfException(INSTALLATION_CONFIGURATION_INVALID)` ab, wie `SPEC-445` und die Zeile
  des Fehlercodes sagen. `Basiskomposition` übergibt kein Budget (Aufruf `AdoptOperatorBindings(…, sourceProfiles,
  targetRemoval)`). Fälle: „ohne Angabe wiederholt die Uebernahme CONFLICT bis zu fuenf Versuchen“, „Budget unter 1 ist
  INSTALLATION_CONFIGURATION_INVALID beim Aufbau“. Mutationen M1 bis M4 rot (Beleg des Implementers).
- **E3 bis E6, E7 b), E8 bis E13:** erfüllt.
  - Je Punkt steht ein Satz in `SPEC-357` an der Stelle aus §1: Nr. 1 (E13), Nr. 2 (E3, E6, E7 b), E9, E10, E12),
    Nr. 2 a) (E8), Nr. 4 (E11), Nr. 5 (E5), Nr. 7 c) (E4). Jeden Satz habe ich gegen die Codestelle gelesen
    (Tabelle unter „Stichprobe der Klasse“).
  - Die Historie hat die Zeile vom 2026-12-13. Sie nennt allein `SPEC-357` mit Nummern und Inhalte, keine ADR, keinen
    Slice, keine Welle und keinen Commit.
  - Je aufgezählter Regel gibt es einen Fall in beiden Richtungen. Die Matrix in §3 hat für jede Zelle ihren Fall;
    E5' kam mit F-1 dazu. Für die Regeln gibt es je eine rote Mutation; M25 ist mit Grund als äquivalent geführt
    (Review F-6 nennt die Bedingung).
  - V7 (`Kennung ausserhalb der Form in removedBindingIds ist ungueltig`), V9 (`einzelnes Surrogat in location …`)
    und K2 (`settings in anderer Reihenfolge …`) behalten Ort und Namen. Ihr KDoc nennt den Satz, und das Wort
    „Lesart“ kommt darin nicht mehr vor. V7 hat die Ränder 64 und 65 dazubekommen.
- **E7 a):** erfüllt. Träger ist CO-008 R-45 mit der Zeile `wave-005-iam` der Roadmap, die R-45 samt Trigger nennt.
  Die Code-Stelle stimmt: `Basiskomposition.kt` hat `targetRemoval: TargetRemovalParticipant? = null`. Zur Form des
  Carveouts siehe V-1.
- **`make gates` grün, E2E an der Closure:** erfüllt für `make gates` (Beleg oben). Nach
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b) läuft an dieser Closure kein E2E-Target
  (V-2).
- **Review, Verifikation, Closure-Notiz, Register:** Review mit Nachschau und diese Verifikation liegen vor.
  Closure-Notiz mit Lerneintrag, Fortschreibung des Beobachtungs-Registers und die Ausgänge der Punkte aus §6 (V-4)
  stehen aus und gehören zur Closure.
- **DoD gegen „Ausdrücklich NICHT“, „Benannt statt gebaut“ und die Grenzen von slice-332:** ohne Befund. Keine Zeile
  der DoD verlangt eine Änderung des Lastenhefts, den `TargetRemovalParticipant`, den Weg in
  `BetreibergebundenesZiel` oder den Löschlauf. Für E7 a) verlangt die DoD allein den Träger. Der Satz zu E8 gilt der
  Freigabe, nicht dem Löschlauf. Die Fälle aus slice-332 ändern allein ihr KDoc und, bei V7, die zusätzlichen Ränder.

## Entscheidungs-Konformität

- **[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7:** Für
  `blf-security` ergibt die Regel bei 97,6 % die Untergrenze 95. Das ist die geltende, also bleibt sie, und
  `make coverage-check` nennt für das Modul keinen Hinweis. `blf-testing` hat die Ausnahme `testkit`. Ein Anheben ist
  nicht nötig. `SPEC-539` und `tools/repo/coverage/untergrenzen.txt` führen dieselbe Zeile. Die Hinweise zu anderen
  Modulen (etwa `blf-engine`, `blf-process`, `open-iam-access`) betreffen Module, die der Slice nicht berührt.
- **[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a), Nr. 4:** Alle neuen Fälle sind Unit
  ohne Testumgebung. Die Stempel der Integrationseinheiten sind gültig (Nr. 4 a)), und einen Auslöser nach Nr. 4 b)
  gibt es nicht (V-2).
- **`SPEC-445`:** Vorgabe 5, Mindestwert 1 und der Fehlercode stehen schon vor dem Slice im Bestand. Der Code folgt dem
  Bestand. Dass andere Klassen ein Budget unter 1 mit `require` abweisen, trägt CO-008 R-46 mit Trigger in
  `wave-004-kern`.
- **Lastenheft:** unverändert. Kein neuer Satz widerspricht
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) i),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) a) oder
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog).
- **Hard Rules:** kein `@Suppress`, keine Wanduhr in den neuen Fällen, kein Move. Jede Betreffzeile nennt
  `slice-408`, und keine Commit-Nachricht nennt `SPEC-` oder `ARC-`. Kein Port-Modul ist berührt; die neue öffentliche
  Konstante liegt in `blf-security`.

## Stichprobe der Klasse „Präzisierung quantifiziert weiter als ihr Träger“

Die Klasse trat in slice-409 dreimal auf und im Review dieses Slice zweimal (F-1, F-2). Ich habe deshalb alle elf
neuen Sätze selbst gegen ihre Codestelle gelesen, mit ihren Quantoren:

| Satz | Codestelle | Ergebnis |
|---|---|---|
| Nr. 1, „hängt allein von ihrem Wert ab“ | `OperatorBindingCodec.write` über `CanonicalJson` (Schlüssel `sortedBy`) | getragen; Listen behalten ihre Reihenfolge und gehören zum Wert, wie in der Gleichheit von `OperatorBinding` |
| Nr. 2, „jede Kennung in `removedBindingIds`“ | `check`: `(ids + removed).any { !BINDING_ID.matches(it) }` | getragen, Ränder 64 und 65 |
| Nr. 2, „Jeder Eintrag in `endpoints` …“ | `valid`: Schema, Host, `port in 1..MAX_PORT`, für beide Rollen | getragen |
| Nr. 2, „nennt nichts“ mit der Menge des Leerraums | `isBlank`/`isNotBlank`/`isNullOrBlank`, in Kotlin `Character.isWhitespace` oder `isSpaceChar` | getragen; die Vereinigung beider ist genau die genannte Menge |
| Nr. 2, einzelnes Surrogat | `canEncode(OperatorBindingCodec.write(binding))` | getragen; der Codec schreibt jede aufgezählte Angabe, die übrigen sind durch Aufzählung oder Muster auf ASCII begrenzt |
| Nr. 2, Quellprofil, „unter jeder anderen Kennung entsteht sie“ | `init`: `isBlank()` oder `in BUILT_IN_SOURCES` | getragen (Spannung zum Satz davor: V-4) |
| Nr. 2, `referenceSecretRefs` an einer Quelle | `validSource`: `referenceSecretRefs == null` | getragen |
| Nr. 2 a), Freigabe „höchstens die genannte Zahl ab 1“ | `releaseClaims`: `require(limit > 0)` vor jedem Zugriff, `limit` der Abfrage, Rückgabe der Seitengröße; scheitert `unclaim`, endet der Aufruf mit Ausnahme | getragen |
| Nr. 4, „je Ziel einmal“, „nennt jede dieser Kennungen“ | `notifyRemoval` (`distinct()`), `audit` (`removals.map { it.bindingId }`) | getragen |
| Nr. 5, nicht `ACTIVE` und danach | `activeTarget` (`ready`, Zustand), `applyLocked`, `reject`, `unavailable`, `applyRestore` | getragen; jede Stelle, die `ready` setzt oder nimmt, entspricht einer Bedingung des Satzes; jede Übergabe prüft den Mandanten zuerst und endet bei nicht aktivem mit `TENANT_*` |
| Nr. 7 c), Wechsel einer Erklärung | `declarationKey` (`targetId`, `adapterType`, Klasse), `declarationChanges` | getragen, solange die Zuordnung nach a) injektiv ist (Review F-6) |

Weitere Treffer gibt es nicht. Die Klasse ist damit für diesen Diff abgedeckt.

## Plan gegen Code

Jede Zeile der Datei-Tabelle in §3 hat ihre Änderung im Diff. Hauptcode ist allein `AdoptOperatorBindings` geändert,
wie §1 sagt („Code ändert sich allein für E1 und E2“). Die Komposition ist unverändert. Jede Zelle der Matrix hat
ihren Fall mit genauer Erwartung. Kein Fall ist entfernt oder verlegt.

Zusätzlich zur Tabelle ändert der Diff CO-008 und den Plan von `wave-004-kern`. Das sind die Träger aus F-3 und F-5,
die §1, die DoD und §6 nennen; in der Datei-Tabelle fehlen die beiden Zeilen (V-3).

## Befunde

### V-1 — LOW: CO-008 nennt R-45 und R-46 im Abschnitt „Auflösungs-Trigger“ nicht

Die Carveout-Vorlage verlangt je Ausnahme einen Auflösungs-Trigger und einen Folge-Slice. CO-008 erfüllt das als
Sammel-Carveout so: „Je Punkt der Tabelle: Er ist aufgelöst, wenn sein Folge-Slice in `done/` liegt …“, und für
Zeilen ohne Folge-Slice: „Bei R-3, R-6b, R-12, R-13, R-34b, R-37, R-39, R-40, R-41b und R-44 nennt die Tabelle die
Roadmap-Auslöser. Die Trägerwelle schneidet daran den ausführenden Slice.“ R-45 und R-46 sind von dieser Art: In der
Spalte „Folge-Slice“ stehen die Zeile `wave-005-iam` der Roadmap bzw. der Plan von `wave-004-kern`, beide mit Trigger.
In der Aufzählung fehlen sie aber. Nach dem Wortlaut des Abschnitts hätten sie damit keinen Weg zur Auflösung, denn
die allgemeine Regel setzt einen Folge-Slice voraus. Die Zeilen selbst sind vollständig. Spalten, Code-Stelle,
Spec-Stelle, Trigger, Nachweis und „Grenze im Code“ habe ich gegen den Code gelesen, und sie stimmen.

Daneben führt der Kopf „Abgedeckte Befunde“ die Quelle nicht (Review von slice-408, F-3 und F-5). Dasselbe gilt schon
für R-44, deshalb ist das kein eigener Befund.

**Verlangt:** An der Closure nimmt der Abschnitt „Auflösungs-Trigger“ R-45 und R-46 in die Aufzählung auf. Das ist
eine Zeile. Das blockiert den Merge nicht.

### V-2 — INFO: Kein E2E-Lauf an dieser Closure

DoD Zeile 4 und §5 nennen „die bestehenden E2E-Targets“. Der Diff ändert außerhalb von `docs/`, `spec/` und
`stempel/` allein `blf/core/blf-security/src/main/`, `blf/core/blf-security/src/test/` und
`blf/testing/blf-testing/src/test/`. Keine Datei liegt unter `referenzanwendung/`, im Rahmen nach `SPEC-513` oder unter
den Skripten aus `SPEC-542` Anm. 10 Nr. 7. Nach Nr. 6 b) und
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b), auf die die DoD verweist, fährt die Closure
deshalb keines. §5 sollte das so sagen.

### V-3 — INFO: Datei-Tabelle, Welle, Stand gegen `main`

- Die Datei-Tabelle in §3 nennt weder `docs/plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md` noch
  `docs/plan/planning/wave-004-kern.md`. Beide gehören zum Diff (Plan gegen Code). Die Closure trägt die zwei Zeilen
  nach.
- Der Plan-Kopf sagt „Welle: keine“. `wave-011-testabdeckung` führt slice-408 nicht, weder auf dem Zweig noch auf
  `main`. Gehört der Slice zu dieser Welle, trägt der Planner das an der Closure ein.
- Ein Probe-Merge mit `origin/main` (`5d097ef9e`) gibt einen Konflikt in `spec/specification.md`: Zwei Zeilen der
  Historie vom 2026-12-13 stoßen aneinander, und beide bleiben stehen. Nach dem Merge laufen `make gates` und die
  Stempel der Einheiten neu, deren Eingänge `main` mitändert.
  N-1 des Reviews gilt weiter: Der Stand-Vermerk `7ff7dea68` in CO-008 löst auf `main` nur nach einem Merge ohne
  Rebase auf. Bei einem Rebase wird er auf den neuen Commit gezogen.

### V-4 — INFO: Ausgänge aus §6 für die Closure

- **E9:** Die Spannung, die die Nachschau zu F-2 nennt, bestätige ich. Im selben Absatz behält ein Satz die Kennungen
  ausgelieferter Adapter diesen vor. Der neue Satz lässt ein Quellprofil unter `keycloak` zu, und der Fall belegt das.
  Ein Widerspruch ist das nicht: Der erste Satz sagt, was der Betreiber tun darf, der zweite, was die Prüfung tut.
  Der Ausgang „Frage an den Architect, bei gewollter Abweisung ein Slice in `open/`“ ist benannt und gehört an die
  Closure.
- **E5:** §6 nennt als Risiko „Eine Festlegung zu E5 berührt die Sperre des Mandanten für Zielaufrufe außerhalb der
  Bindung“. Der Satz in Nr. 5 sagt allein, was `blf-security` herausgibt. Der Weg darüber hinaus steht unter
  „Ausdrücklich NICHT“ bei slice-352. Nach diesem Stand ist der Ausgang „entfallen“, mit Verweis auf slice-352. Die
  Closure hält ihn fest.
- **R-46:** Der Ausgang ist mit CO-008 und dem Plan von `wave-004-kern` belegt.

## Verdikt

**Die DoD ist bis zur Closure erfüllt. Kein Befund blockiert den Merge.**

- E1 und E2 sind gebaut, mit Fall und Mutation. E3 bis E6, E7 b) und E8 bis E13 sind je durch einen Satz in
  `SPEC-357` festgelegt. Der Satz folgt dem Code, die Historie hat ihre Zeile, und je Regel gibt es einen Fall in
  beiden Richtungen. E7 a) ist offen, mit Träger CO-008 R-45.
- Gelaufen sind `make test`, `make stempel-check`, `make coverage-check` und `make docs-check-host` mit Exit 0, dazu
  die 41 Fälle des Slice und drei eigene Mutationen, die wie im Plan rot werden.
- Alle elf neuen Sätze habe ich gegen ihren Träger gelesen. Keiner quantifiziert weiter als sein Träger.
- Die Untergrenze von `blf-security` bleibt 95. `SPEC-539` und die Konfiguration sind gleich.

Offen für die Closure sind:

- V-1: R-45 und R-46 in die Aufzählung des Abschnitts „Auflösungs-Trigger“ von CO-008 aufnehmen;
- V-2: §5 auf [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b) stellen, ohne E2E-Läufe;
- V-3: die zwei Zeilen der Datei-Tabelle nachtragen, die Welle klären, den Konflikt in der Historie lösen und danach
  `make gates` fahren (N-1 beachten);
- V-4: die Ausgänge aus §6 (E9, E5);
- die Pflichten der Closure aus der DoD: Notiz mit Lerneintrag (die Klasse „Präzisierung quantifiziert weiter als ihr
  Träger“ gehört hinein, mit F-1 und F-2 aus dem Review und ohne Treffer in der Verifikation) und Register.

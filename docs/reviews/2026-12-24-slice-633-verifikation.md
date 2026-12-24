# Verifikations-Report: slice-633 — Prozessschritt bei Ausfall der Schlüsselverwaltung wiederholen — 2026-12-24

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-633`, fester Stand `078c19dc6`, Basis `0a8038a95`. Der Zweig lief während der Prüfung weiter; aus
`879818655` sind allein die Fälle zu V1 nachgeprüft, der Merge `9342b7fb6` nicht.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link.

**Eingangs-Kontext:**

- `slice-633` §1 bis §8 mit DoD, Satztabelle und D1 bis D9; der Review-Report war kein Eingang
- [SPEC-124](../../spec/specification.md#spec-124--prozessinstanz),
  [SPEC-128](../../spec/specification.md#spec-128--logfelder),
  [SPEC-166](../../spec/specification.md#3-defaults-und-konstanten),
  [SPEC-382](../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 7,
  [SPEC-401](../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 3 e),
  [SPEC-454](../../spec/specification.md#spec-454--prozess-port) Nr. 3 c) und Nr. 11,
  [SPEC-455](../../spec/specification.md#spec-455--observability-port),
  [SPEC-457](../../spec/specification.md#spec-457--verträge-zwischen-prozesskern-katalog-und-auswertung) Nr. 2,
  [SPEC-684](../../spec/specification.md#5-metriken-und-tracing-felder)
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) Nr. 6,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4,
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten
- Logs des Implementers (`gates`, `integration-test`, `e2e-embedded`), Laufnachweis der E2E, Gate-Nachweis

---

## Kritikalität

- **Wiederholung: sicherheitskritisch.** Geschützt ist der Entzug einer Berechtigung. Zählt der Ausfall als Versuch,
  endet die Instanz `FAILED`, und die Berechtigung bleibt dauerhaft bestehen. Bucht ein Durchlauf ohne Lease, kann er
  den Stand eines anderen überschreiben. Die Mutationen dazu sind selbst gefahren.
- **Sichtbarkeit: unkritisch für die Wirkung.** Fehlt das Signal, bleibt die Entscheidung gleich, aber ein ausbleibender
  Entzug fällt später auf. Die Mutationen sind trotzdem selbst gefahren.

## DoD

| Punkt | Stand | Beleg |
|---|---|---|
| Liefer-Punkt Wiederholung | erfüllt | Code und D1 bis D7, D9; alle tragenden Mutationen rot; eigene Proben zu Regelschritt, mehreren Instanzen und Bestandszeile grün |
| Liefer-Punkt Sichtbarkeit | erfüllt | Zähler mit `code`, Logeintrag mit fünf Feldern ohne Werte, beides nach dem Commit (D8). Am gebauten System hält es der E2E-Fall |
| Jede Zelle mit Fall und roter Mutation | erfüllt, eine Ergänzung nach dem Stand | D1 bis D9 bestätigt. Abbruch und Sperre zwischen Fehler und Buchung ohne Fall (V1), mit `879818655` geschlossen |
| Satztabelle stimmt mit dem Stand überein | erfüllt bis auf V2 | Tabelle unten |
| `make e2e-embedded` vor dem Review | erfüllt | Laufnachweis: Exit 0, Commit `b7b3c1e2a`, sauberer Baum. Bis `078c19dc6` ändern sich allein zwei Testdateien, der Plan und Stempel |
| `@spec` und Matrix | erfüllt | Alle neuen Fälle tragen Tags; die Matrix führt SPEC-684 erstmals mit einem Unit- und einem E2E-Fall |
| Stempel der Integrations- und Generator-Einheiten | erfüllt für `078c19dc6` | `integration-test`: 5 Einheiten `PASS`; `gates` endet mit „Selbstprobe und Stempel gueltig“ ohne Hinweis auf eine Einheit. Nach dem Merge neu zu prüfen |
| Alle E2E-Targets an der Closure | **ausstehend** | Der Diff ändert `referenzanwendung/src/main` und damit einen Auslöser nach SPEC-542 Anm. 10 Nr. 7 |
| `make gates` grün | erfüllt für `078c19dc6` | Der Gate-Nachweis nennt genau diesen Commit. Nach dem Merge neu |
| Review | **ausstehend** zur Bestätigung | Report liegt seit `879818655` unter `docs/reviews/`, hier nicht gelesen |
| Closure-Notiz, Register, Ausgang der Risiken, Paarungen | **ausstehend** | §7 „Entsteht bei der Closure“ |

Keine Zeile der DoD sagt etwas zu, das §1 ausschließt.

## Sätze der Spezifikation

| Satz | Code | Fall | Ausgang |
|---|---|---|---|
| SPEC-124: Wiederholung bei `PSEUDONYMIZATION_UNAVAILABLE` aus Auswertung oder Befehl, jede Ursache | `StepFailure.deferral` prüft allein den Code | D1, D2, Bestandsfälle; Regelschritt: V8 | bestätigt |
| SPEC-124: bleibt `RUNNING`, wirkt nach der Behebung, lässt sich abbrechen | `failurePlan` ohne Höchstzahl | D4, D7 | bestätigt |
| SPEC-124: `stepAttempts` wie vor der Übernahme, `stepDeferrals` + 1, `nextRunAt` aus dem Backoff, mit gültiger Lease | `failurePlan`, `held`, Compare-and-Set | D1, D3, D7 | bestätigt |
| SPEC-124: neuer Schritt und gezählter Versuch setzen auf 0 | `StepProgress`, `WaitProgress`, `FailedAttempt`, `ExpiredBudget`, `Claim` nach Ablauf | D4, D5 | bestätigt |
| SPEC-124: Bestandsinstanz und neue Instanz 0 | `decode`, Anlage | D9 | bestätigt, dazu eigene Probe durch den Kern |
| SPEC-124, SPEC-128, SPEC-684: Zähler und Logeintrag je Durchlauf wegen eines Fehlers | `StepDeferralSignals` | D8 | bestätigt |
| SPEC-124, SPEC-684: `RECALCULATION_PENDING` beim langen Warten auf eine Neuberechnung | nicht gebaut | keiner | gehört zu `slice-642` und `slice-652` (V2) |
| SPEC-166: 2 s, Faktor 2, Jitter, höchstens 300 s auch nach dem Jitter | `StepBackoff` | D3 mit drei Jitterwerten | bestätigt |
| SPEC-382 Nr. 7: Policy-Codes mit der Wartezeit aus `stepDeferrals` | dieselbe Codemenge | D3, Bestandsfall der Vorteilsprüfung | bestätigt |
| SPEC-401 Nr. 3 e): Ereignis je Durchlauf, jede andere Abweisung zählt | `fail` schreibt das Ereignis mit der Buchung | D6, D7 | bestätigt |
| SPEC-454 Nr. 3 c): Absturz zählt, Ergebnis `WAIT` mit der Wartezeit | `Claim`, `status` | D3, D5 | bestätigt |
| SPEC-454 Nr. 11: Spalte `step_deferrals` | Schema, Migrationspaar | D9 | bestätigt, Hin- und Rückweg selbst gefahren |
| SPEC-455 Nr. 2 b), Nr. 4, Nr. 5: nach dem Commit, werfender und fehlender Adapter | `finishStepFailure`, `StepDeferralSignals` | D7, D8 | bestätigt |
| SPEC-457 Nr. 2: der Code ist ein Fehler der Auswertung | `ProcessClaimPlanner` | D5, erschöpftes Budget | bestätigt |
| [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Zeile „Prozesskern-Tests, Ausfall“ | wie oben | D1 bis D5, D8 | bestätigt mit gestelltem Fehler; echtes `keys` in `slice-636` |

## Selbst gefahrene Mutationen

Eigener Klon. Alle Änderungen am Kern lagen als Schalter in einer Übersetzung, je Lauf war genau einer aktiv; ohne
Schalter waren alle Fälle grün. Gefahren wurden `ProcessStepDeferralTest`, `ProcessPseudonymStepTest` und vier Klassen
aus `blf-process` (104 Fälle ohne eigene Proben), JDK 21.

| Mutation | Ergebnis | Fall (Auswahl) |
|---|---|---|
| `PSEUDONYMIZATION_UNAVAILABLE` fehlt in der Liste | rot | „ein Ausfall der Pseudonymisierung zählt auf keinem Weg einen Versuch“ und zehn weitere, V8 |
| `POLICY_UNAVAILABLE` bzw. `POLICY_LIMIT_EXCEEDED` fehlt | rot | „die Wartezeit wächst mit den Durchläufen ohne Versuch bis zur Grenze“ |
| nur Abweisungen bzw. nur Ausnahmen der Auswertung ausgenommen | rot | „… zählt auf keinem Weg einen Versuch“ |
| `stepAttempts` bleibt erhöht | rot | derselbe |
| Höchstzahl auch ohne Versuch | rot | „nach der Behebung wirkt der Entzug genau einmal“ |
| Wartezeit aus der Versuchszahl; um eine Stufe versetzt; Policy-Codes bei 2 s | rot | „die Wartezeit wächst …“ |
| Grenze vor dem Jitter | rot | allein „die Wartezeit wächst …“ |
| neuer Schritt setzt nicht zurück | rot | „nach der Behebung wirkt der Entzug genau einmal“ |
| gezählter Versuch setzt nicht zurück | rot | allein „ein gezählter Versuch beginnt die Durchläufe ohne Versuch neu“ |
| Absturz bzw. Ende nach erschöpftem Budget setzt nicht zurück | rot | allein „ein Absturz zählt als Versuch und beginnt die Durchläufe neu“ |
| jede Übernahme setzt zurück | rot | „die Wartezeit wächst …“ |
| Buchung ohne Lease | rot | allein „ohne Lease und ohne Commit bleibt der Durchlauf ohne Buchung und Signal“ |
| Signal vor dem Commit; Signal ohne Buchung | rot | derselbe |
| neue `commandId` je Durchlauf | rot | „nach der Behebung wirkt der Entzug genau einmal“ |
| Ereignis nur beim ersten Durchlauf | rot | „jeder Durchlauf erfasst das Ereignis seiner Abweisung“ |
| Zähler fehlt; Log fehlt; Kennung am Zähler; `step_id` bzw. `tenant_id` falsch | rot | „… zählt auf keinem Weg einen Versuch“ |
| Signal bei gezähltem Versuch | rot | „jeder andere Fehler zählt als Versuch“ |
| Ausnahme des Adapters schlägt durch; ohne Adapter kein Eintrag | rot | „ein fehlender oder scheiternder Adapter hält den Schritt nicht auf“ |
| Leseprobe ohne den Code | rot | „ein Absturz zählt als Versuch …“ |
| Bestandszeile ohne Wert scheitert | rot | „eine Bestandszeile ohne step_deferrals gilt als 0“ und sechs weitere |
| Anlage ohne Wert | rot | „die Anlage aus ObjectChanged bindet Ereignisgrundlage, …“ |
| Warteschritt schreibt 99 statt 0 | **grün** | ohne Folge: Vor einem Warteschritt hat der Schrittwechsel schon auf 0 gesetzt, das Weglassen der Zeile ändert nichts |
| Buchung übersieht den Abbruch; Signal trotz Abbruch | **grün** am Stand, rot mit `879818655` | „ein Abbruch vor der Buchung beendet die Instanz ohne Signal“ (V1) |
| Buchung im gesperrten Mandanten | am Stand allein beiläufig rot in `blf-process`, rot mit `879818655` | „ein gesperrter Mandant lässt den Durchlauf ohne Buchung und Signal“ (V1) |
| Signal trotz gesperrtem Mandanten | **grün** am Stand, rot mit `879818655` | derselbe (V1) |
| `Basiskomposition` ohne `observability` am Kern | E2E rot, `make test` **grün** | `ProzessPseudonymDurchstichTest` „Konflikte an Siegelzeile und Suchschlüssel teilen sich eine Wiederholung“: Zähler erwartet, leere Liste erhalten; ohne Mutation 7 von 7 grün. Alle 242 Unit-Fälle der Referenzanwendung bleiben mit der Mutation grün (V3) |

## Eigene Proben

Alle grün am Stand `078c19dc6`; sie lagen allein im Klon.

| Probe | Ergebnis |
|---|---|
| Ausfall am Regelschritt statt am Befehl, vier Durchläufe | Zähler und vier Signale, danach nächster Schritt mit 0 |
| Handler wirft den Code als `BlfException` statt als Abweisung, in `prepare` und `apply` | wie bei der Abweisung, der Entzug wirkt einmal |
| fünf Instanzen bei zwei je Übernahme, zwei davon mit Ausfall | Die drei anderen enden; jede wirkt genau einmal, auch bei getrennter Behebung. Eine wartende Instanz hält keine andere auf |
| Bestandszeile mit SQL-NULL durch Übernahme, Fehler und Erfolg | beginnt bei 1 und 2 s bzw. 0 |
| Zahl über fünf Milliarden | 300 s, kein Überlauf |
| Abbruch bzw. Sperre des Mandanten zwischen Fehler und Buchung | `ABORTED` bzw. Lease bleibt stehen; kein Signal |
| Migration an PostgreSQL mit einer Bestandsinstanz | Die drei früheren Paare und `process-step-deferrals-upgrade`: Werte unverändert, Spalte SQL-NULL, Spalten, Indizes und Bedingungen gleich der Neuinstallation. Rückweg nach geschriebener Zahl: Tabelle wie vorher, übrige Werte unverändert; der zweite Hinweg gelingt |

## Befunde

| Nr. | Schwere | Befund | Empfehlung |
|---|---|---|---|
| V1 | mittel, bekannt | Am geprüften Stand hielt kein Fall, dass ein Abbruch oder eine Sperre des Mandanten zwischen Fehler und Buchung ohne Zählung und Signal endet. Der Code war richtig, die eigenen Proben belegen es | Erledigt mit `879818655`: Beide neuen Fälle sind grün und unter ihren Mutationen rot, selbst gefahren |
| V2 | niedrig | Die Satztabelle nennt für SPEC-124, SPEC-684 und SPEC-128 „Zähler und Log“ ohne Einschränkung. Der Teil mit `RECALCULATION_PENDING` ist hier nicht gebaut; `slice-642` und `slice-652` führen ihn | In der Zeile ergänzen, wer diesen Teil trägt |
| V3 | niedrig | Die Verdrahtung des Beobachters hält allein ein E2E-Fall, kein Fall in `make test`. Der Plan sagt das so zu | Kein Umbau nötig; an der Closure muss `make e2e-embedded` deshalb am Stand für `main` laufen |
| V4 | niedrig | §3 nennt `ProcessKernelTest.kt` und `docs/user/komposition.md` nicht, beide sind geändert; `harness/README.md` §Sensors ist genannt und unverändert | Tabelle an der Closure angleichen |
| V5 | Hinweis | Abstürze bleiben auch während eines Ausfalls gezählt: Läuft die Lease eines Schritts insgesamt so oft ab, wie Versuche erlaubt sind, endet die Instanz `FAILED`, und der Entzug bleibt aus. Das verlangt SPEC-454 Nr. 3 c), der Satz in der Betreiberdoku „ohne Höchstzahl“ sagt es nicht | Einen Satz in `docs/user/auftraege-und-warteschlangen.md` ergänzen |

## Plan gegen Code

Die Festlegungen aus §3 sind umgesetzt: Absturz und Ende setzen auf 0, der Zähler trägt allein `code`, gezählt wird nach
dem Commit. Die Ausschlüsse aus §1 sind eingehalten: kein Vergleich pseudonymisierter Werte, keine Änderung an der
Neuberechnung, keine Anzeige von `stepDeferrals`. Schwellen und Ausnahmen der Gates sind nicht gelockert.

## Rest für die Closure

1. Auf dem Stand für `main` nach dem Merge: `make gates`, Stempel der Integrations- und Generator-Einheiten.
2. Alle E2E-Targets nacheinander auf diesem Stand, Exit und Commit je Target in §7; dort auch der Lauf vor dem Review
   (`b7b3c1e2a`, Exit 0).
3. V2 und V4 im Plan, V5 in der Betreiberdoku.
4. Ausgänge der Risiken aus §6. Vorschlag: „Instanz kann lange warten“ weiter offen, so entschieden in
   [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) Nr. 6; „E2E wartet auf 2 s“ entfallen,
   sobald die E2E-Läufe an der Closure grün sind.
5. Closure-Notiz mit Lerneintrag, Beobachtungs-Register, Paarungen, dieser Report unter `docs/reviews/`.

## Verdikt

**Bestätigt mit Auflagen.** Beide Liefer-Punkte sind erfüllt und mit roten Mutationen belegt, V1 ist geschlossen. Kein
Befund verlangt eine Änderung am Code. Offen sind die Läufe auf dem Stand für `main` und die Closure-Pflichten.

# Verifikation slice-106: retryAfter der Zielantwort wird gelesen — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6) und
die Zusagen von `SPEC-166`, `SPEC-119` Nr. 3, `SPEC-137` Nr. 11 c) und `SPEC-450` mit
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), nicht gegen den Diff; den hat das
[Review](2026-12-02-slice-106.md) getan.

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Gebaut hat slice-106 w3, reviewt hat w2 (0 HIGH, 2 MEDIUM,
1 LOW, 4 INFO; F-2 und F-3 sind in `2cc1016` und `be5fc55` eingearbeitet). Verifiziert hat w1 (Maschine `open-iam-w1`,
Arbeitsbaum `/Development/open-iam-verif-106`, detached). Eine Implementer-Datei liegt nicht vor; die Behauptung sind
die DoD, die Commit-Folge, §3 des Plans und der Review-Bericht. Keine Aussage daraus ist ohne eigenen Lauf übernommen.

**Stand:** `ab81101`. Der Arbeitsbaum war vor und nach den Läufen sauber (nur der verlinkte `.harness/state`).
Slice-Commits: `a6dafbc` Plan, `20def72` Code, `a1ce3e7` und `2cc1016` Fälle, `be5fc55` Plan, `bbcc43f` und `ab81101`
Stempel. Der Bereich `a54911e..ab81101` enthält auch Commits von slice-113 und slice-117; gelesen sind die Commits
des Slice einzeln.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Ergebnis:** Die DoD (1) ist bestätigt, denn `ProvisioningLimits.wait` liefert `min(max(Backoff, r), 300 s)` an allen
Stellen, die nach einem Fehler des Ziels eine Frist setzen, und drei eigene Mutationen am Produktcode sowie X5, X7 und
X8 sind rot an Testfehlern; `make gates` und die drei Durchstich-Targets enden auf dem Stand mit Exit 0. Offen sind die
Closure-Punkte (Closure-Notiz, Review-Kästchen, `CO-008`-Zeile R-43) und zwei benannte Lücken ohne Träger (F-6, F-4).

## DoD Zeile für Zeile

| Nr. | Behauptung (§2) | Beleg (selbst geprüft oder gefahren) | bestätigt |
|---|---|---|---|
| 1 | Frist `min(max(Backoff, r), Höchstwartezeit)`, `r` über der Höchstwartezeit ergibt genau sie, kein Jitter auf `r`; Fall über, unter, über der Höchstwartezeit, rot unter Mutation | Tabelle unten; Mutationen A bis D rot | ja |
| 2 | `make gates` grün | Exit 0, 47 s, `solid-check: 7 Befund(e), davon 0 FAIL`, `stempel-check` gültig | ja |
| 3 | Review durchgeführt, Report, kein Self-Review | [Report](2026-12-02-slice-106.md) von w2 (Bauer w3), Stand `bbcc43f`; Behebung F-2/F-3 in `2cc1016`, `be5fc55` | ja |
| 4 | Closure-Notiz mit Steering-Loop-Lerneintrag | §7 steht auf „offen bis zur Closure“ | nein, steht aus |
| 5 | Jedes Risiko aus §6 trägt einen Ausgang | zwei Zeilen: „entfallen“ und „offen, Träger `slice-117`“; die Zeile R-43 fehlt in `CO-008` | ja, mit V-2 |

Die Kästchen in §2 sind nicht gesetzt (steht beim Planner/Implementer, nicht beim Verifier).

### DoD (1) je Wert und Stelle

Die Fälle sind am Code gelesen; je Stelle gibt es einen Fall, der unter der genannten Mutation rot wird.

| `r` | Erwartete Frist (Backoff 4 s) | Fall | Stelle |
|---|---|---|---|
| 3 s (unter) | 4 s | `waitAfterRead(2, 3 s)` | `readFailed` |
| 4 s (auf) | 4 s | `waitAfterRead(2, 4 s)` | `readFailed` |
| 30 s (über) | 30 s | `waitAfterRead(2, 30 s)`; `ProvisioningTest` Lesen | `readFailed` |
| 301 s, 100 000 s, 3 600 s | genau 300 s | `OrderStateMachineTest`, `ProvisioningTest` | `readFailed`, `run` |
| 300 s (auf der Höchstwartezeit) | 300 s | `waitAfterRead(2, 300 s)` | `readFailed` |
| 299 s | 299 s (kein Aufschlag) | dito | `readFailed` |
| ohne `r`, `r` = 0, `r` = -5 s | 4 s | dito | `readFailed` |
| 900 s nach dem Senden, `RETRYABLE` | 300 s | `applyFailed(..., writeSent = true)` | `retryAfterWrite` |
| 50 s nach dem Senden, `OUTCOME_UNKNOWN` | 50 s, `RECONCILING` | dito | `retryAfterWrite` |
| 40 s ohne Senden, `OUTCOME_UNKNOWN` | 40 s, `readRetries` 1 | `applyFailed(..., writeSent = false)` | `readFailed` |
| 90 s vor dem ersten schreibenden Aufruf | 90 s, `attempts` 0 | `ProvisioningTest` mit `rejectApply` | `settleFailed` |
| 60 s, 2 s, ohne `r`; lesbar | 60 s, 4 s, 4 s; sofort | `mismatch(...)` | `mismatch` |
| 45 s Lesefehler nach `ACCEPTED` | 45 s, `RECONCILING` | `ProvisioningTest` | `verify` |
| 120 s nach abgewiesenem Entzug, `RETRYABLE` und `OUTCOME_UNKNOWN` | 120 s | `RevocationOutcomeTest` | `readBeforeEnd` |
| 7,5 s und 1,999 s | 7,5 s und 2 s | Millisekunden genau | `readFailed` |

Versuchs- und Lesezähler bleiben: Der Fall `retryAfter ändert weder Versuchs- noch Lesezähler` vergleicht den Auftrag
mit und ohne `r` bis auf `nextRunAt`. Der Rest der Zähler steht in Zeile 2 der Tabelle (`attempts` 0 bzw. 1).
Nicht abgedeckt als eigener Fall sind `r` über 300 s an `mismatch` und `OUTCOME_UNKNOWN` mit `r` durch den
`OrderProcessor` nach dem Senden; beide laufen durch dieselbe Funktion `wait`, deren Deckel Mutation B an den anderen
Stellen rot macht (V-4).

## Plan §3 gegen den Diff

| Zeile §3 | Diff | Urteil |
|---|---|---|
| `ProvisioningLimits.wait(retry, retryAfter)` neu | `OrderStateMachine.kt`, dazu `HIGHEST_WAIT` als einzige Quelle auch für `backoff` | gleich; `HIGHEST_WAIT` steht nicht in §3 (INFO) |
| `readFailed`, `applyFailed` über `retryAfterWrite` | beide Stellen nehmen `failure.retryAfter`; `retryAfterWrite` bekommt den Parameter | gleich |
| `mismatch` mit `retryAfter`, Vorgabe `null` | Signatur `mismatch(order, readable, now, retryAfter = null)` | gleich |
| `OrderProcessor.verify` reicht `failure.retryAfter` durch | eine Zeile in `verify`; keine weitere Änderung dort (die Umbenennung `settleFailed` gehört zu slice-113) | gleich |
| `OrderStateMachineTest.kt` update | sieben neue Fälle | gleich |
| `ProvisioningTest.kt`: „ein Fall“ | fünf Fälle | mehr als geplant, Zeile veraltet (V-3) |
| — | `Doubles.kt` (`unavailableRetryAfter`), `RevocationOutcomeTest.kt` (zwei Fälle X7/X8) | nicht in §3 (V-3) |

Out-of-Scope (§1): Connector, Werte und Zähler unberührt; `src/main` ändert nur `OrderStateMachine.kt` und
`OrderProcessor.kt`;
`spec/` und `harness/README.md` unverändert.

## Befunde des Reviews: Ausgang je Befund

| Befund | Ausgang | Beleg | vorhanden |
|---|---|---|---|
| F-1 MEDIUM, Jitter fehlt | offen, Träger `slice-117` in `open/` (Entscheidung des Architects dort eingetragen); §6 nennt ihn; `CO-008`-Zeile R-43 schreibt der Planner mit der Closure | Plan §6; `slice-117` §1 | ja; R-43 steht aus |
| F-2 MEDIUM, X5/X7/X8 ohne Fall | je ein Fall; X5 rot in `ProvisioningTest` (vor dem Senden), X7 und X8 rot in `RevocationOutcomeTest` | eigener Lauf, Tabelle Mutationen | ja |
| F-3 LOW, §6 „entschieden“ | §6 „entfallen“, DoD (1) an `SPEC-166` angeglichen; §4 führt die Rückführung als Bedingung weiter | Plan | ja, mit V-5 |
| F-4 INFO, Auslegung | §3 „liegt beim Architect“; kein Träger, keine Entscheidung im Repo | Plan §3 | nein (V-6) |
| F-5 INFO, Pflichtlauf | gehört dem Verifier | Abschnitt Läufe | ja |
| F-6 INFO, Randformen von `Retry-After` | benannte Grenze in §3, „gehört einem Slice des Connectors“; kein Slice dazu in `open/` | `grep` nach `Retry-After` | benannt, ohne Träger (V-6) |
| F-7 INFO, äquivalente Mutation | keine Handlung nötig | — | ja |

## Mutationen (eigene, am Produktcode, Wegwerfkopie)

Kopie aus `git archive` von `ab81101` im Scratchpad (`.../scratchpad/mut`, eigenes Git), nie im Arbeitsbaum; je Lauf
`bash tools/repo/gradle.sh test`. Der unmutierte Lauf ohne die Stempel der Einheit `open-iam-provisioning` (also mit
Testlauf, beide JDKs) endet mit Exit 0 in 49 s. Jede Mutation scheitert an Testfehlern (Task `test` und `testJdk25`
rot), keine an der Übersetzung.

| Nr. | Mutation | Ergebnis |
|---|---|---|
| A | `maxOf(backoff, retryAfter)` zu `minOf` | rot, 13 verschiedene Fälle in drei Klassen |
| B | Deckel in `wait` entfernt (`r` über 300 s bleibt) | rot, 3 Fälle (`r` über der Höchstwartezeit, Schreibweg, Auftrag) |
| C | `OUTCOME_UNKNOWN` nach dem Senden reicht `r` nicht durch | rot, 1 Fall (Schreibweg, `OrderStateMachineTest`) |
| D | `verify` reicht `failure.retryAfter` nicht an `mismatch` (M8) | rot, 1 Fall (`ProvisioningTest`, Lesefehler nach `ACCEPTED`) |
| X5 | `RETRYABLE` ohne gesendeten Aufruf verwirft `r` | rot, 1 Fall (`ProvisioningTest`, vor dem ersten Aufruf) |
| X7 | `readBeforeEnd` baut bei `OUTCOME_UNKNOWN` eine Antwort ohne `r` | rot, 1 Fall (`PROV-E2E-022`, unbekannter Ausgang) |
| X8 | `readBeforeEnd` verwirft `r` bei `RETRYABLE` | rot, 1 Fall (`PROV-E2E-022`, vorübergehend) |

Sieben von sieben rot. Die Tabelle M1 bis M11 des Plans ist nicht nachgefahren; A (M2), B (M3), C (M7b) und D (M8)
treffen vier ihrer Zeilen.

## Läufe

| Lauf | Ergebnis | Dauer |
|---|---|---|
| `docker ps -a` vor den Läufen | leer; nach den Läufen ebenfalls leer | — |
| `make durchstich` | Exit 0, `BUILD SUCCESSFUL` | 60 s |
| `make durchstich-keycloak` | Exit 0, `BUILD SUCCESSFUL` | 45 s |
| `make durchstich-ganzer-weg` | Exit 0, `ganzerWegTest` ausgeführt | 36 s |
| `make gates` | Exit 0; `uebernommen PASS` für `open-iam-provisioning` und `referenzanwendung` auf beiden JDKs | 47 s |

Seriell auf dem Stand `ab81101` gefahren. Der Pflichtlauf nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) gilt, weil der Slice
Produktcode
ändert. `make gates` hat keinen Stempel neu geschrieben (`git status` sauber).

## Befunde

**HIGH:** keine.

**MEDIUM:** keine.

**LOW**

- **V-1: Closure-Voraussetzung `CO-008` R-43.** `slice-117` §1 und der Plan §6 setzen voraus, dass der Planner die Zeile
  R-43 mit der Closure von slice-106 schreibt. `CO-008` führt sie nicht (`grep` ohne Treffer, letzte Zeile R-42). Offen
  bis zur Closure.
- **V-2: §7 und die Kästchen stehen aus.** Closure-Notiz „offen bis zur Closure“, Kästchen in §2 ungesetzt.
- **V-3: §3 nennt nicht alle Dateien.** `Doubles.kt` und `RevocationOutcomeTest.kt` stehen nicht in der Tabelle;
  `ProvisioningTest.kt` heißt „ein Fall“, im Code sind es fünf. Der Bestand der Fälle stimmt, die Zeilen sind veraltet.

**INFO**

- **V-4: Teile des Raums ohne eigenen Fall.** `r` über 300 s an `mismatch` und `OUTCOME_UNKNOWN` mit `r` durch den
  `OrderProcessor` nach dem Senden haben nur den Fall auf der Zustandsmaschine. Die Stellen nutzen dieselbe `wait`.
- **V-5: §4 führt eine entschiedene Frage weiter.** Die Rückführung nennt „Wer gewinnt, wenn `r` über 300 s liegt?“;
  `SPEC-166` entscheidet es, §6 sagt „entfallen“. Als Bedingung harmlos, beim Closure zu streichen.
- **V-6: F-4 und F-6 ohne Träger.** Die Auslegung von `retryAfter` bei `OUTCOME_UNKNOWN`
  („liegt beim Architect“) und das
  Lesen des Headers im Connector (HTTP-Datum, Wert über `Long.MAX_VALUE`) stehen als benannte Grenze in §3, ohne Slice
  in `open/` und ohne Zeile in §6. Zur Closure einen Ausgang geben (Folge-Slice oder Halbsatz in `SPEC-166`).
- **V-7: Vorbehalt zu `SPEC-166` und Jitter.** Die Spezifikation verlangt Jitter ±20 %; der Stand führt keinen. Die DoD
  (1) fordert ihn nicht mehr; Ausgang F-1.

## Offen bis zur Closure (§6 und Voraussetzungen)

- Closure-Notiz mit Lerneintrag (§7), Kästchen in §2.
- `CO-008` Zeile R-43 (Träger `slice-117`), geschrieben vom Planner.
- Ausgang zu F-4 und F-6 (V-6).
- §4 bereinigen (V-5), §3 nachziehen (V-3).

## Grenzen

- Die Läufe stützen sich auf Stempel: `make gates` hat die Tests von `open-iam-provisioning` übernommen, nicht neu
  gefahren; den Testlauf belegt allein der unmutierte Lauf der Wegwerfkopie ohne Stempel (Exit 0).
- Die Durchstiche belegen den Stand der Testumgebung und die Erfolgswege; sie fahren die Fälle dieses Slice nicht
  (Fristen nach Fehlern des Ziels).
- Flackern ist nicht untersucht (je Lauf einmal); die Fälle rechnen mit einer festen Uhr.
- Kein Wert aus `Retry-After` des echten Keycloak ist geprüft; das Lesen des Headers ist Gegenstand des Connectors.

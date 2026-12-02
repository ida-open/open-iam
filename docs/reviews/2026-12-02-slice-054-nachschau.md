# Review-Report: slice-054, Nachschau — 2026-12-02

**Review-Art:** Code, Nachschau der Findings F-1 bis F-12 aus dem Report `docs/reviews/2026-12-02-slice-054.md` und der
Lücken, die ihre Korrekturen öffnen. Keine neue Breitensuche; die DoD ist nicht geprüft.

**Vorbehalt:** Reviewer auf w2; w3 hat slice-054 gebaut und die Befunde eingearbeitet. Jede Aussage über das Verhalten
trägt einen eigenen Lauf, keine Angabe von w3 ist übernommen.

**Gegenstand:** slice-054, Korrekturen `a8ed2e9` (Befunde F-1, F-3 bis F-7, F-10, §3 Nr. 12 bis 16) und `684b357`
(Stempel, neu die Einheiten der Referenzanwendung); Diff `0f1a14a..684b357`, Stand `684b357`. Die Kennungen
`eb22ed2` und `d842ff3` aus dem Auftrag sind nach dem Rebase diese beiden Commits.

**Skill:** `.harness/skills/reviewer.md` Version 8 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Eingangs-Kontext:** erster Report zu slice-054 (F-1 bis F-12); Plan slice-054 §3 Nr. 1 bis 16 und §6;
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) und Boundary „abgewiesener Entzug“,
[LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel); `SPEC-220` Nr. 5 und Nr. 5 a),
`SPEC-450` Nr. 6 f), `SPEC-137` Nr. 11, `SPEC-119` Nr. 3, `SPEC-531` Nr. 1; `AGENTS.md` §3.

## Ausgang der Findings

| Finding | Ausgang | Beleg (eigene Probe bzw. Mutation) |
|---|---|---|
| F-1 Reihenfolge Deaktivieren | geschlossen, Rest N-2 | Der Connector sendet bei `DISABLED` zuerst `PUT enabled=false`, dann den Entzug (`change`). Mutation Na (Deaktivieren hinter die Entzüge): `make test` rot, `bei DISABLED deaktiviert der Connector zuerst, …`. Mutation Nb (die Folge von vor dem Review: Deaktivieren nach dem Entzug und nach der Abweisung): rot in drei Fällen, darunter `weist Keycloak den Entzug der Rollen mit 403 ab, ist das Konto dennoch deaktiviert …` und `weist Keycloak das Deaktivieren mit 403 ab, gehen die Entzüge dennoch …`. Mutation Nc (403 bricht sofort ab): rot im Fall des 403 beim Deaktivieren. Beide 403-Fälle enden `INSUFFICIENT_RIGHTS`, ohne `POST` und ohne `GET …/available`. `FakeTarget` folgt derselben Reihenfolge. |
| F-2 Rückruf | offen | Auf `684b357` liegt weder ein Eintrag in `CO-008` (letzter ist R-33) noch ein Slice in `open/`, der den Rückruf nennt; §3 Nr. 1 kündigt den Eintrag an. Der Träger fehlt weiter, sobald `CO-006` aufgelöst ist. Wartet auf w3. |
| F-3 `Revocations.pending` | geschlossen | Mutation M8 (Zeile entfernt): rot, `steht neben einer verbotenen Zuordnung kein Entzug aus, endet der Auftrag ohne Aufruf`. |
| F-4 Zeitgrenze des Schreibaufrufs | geschlossen | Mutation M10 (fest 30 s allein in `exchange`): rot, `die Zeitgrenze des Schreibaufrufs folgt TargetTimeouts, der Ausgang ist unbekannt`. |
| F-5 Gruppengröße | geschlossen | Mutation M12 (Default 1000): rot, `ein Aufruf bearbeitet eine Gruppe von höchstens …, 500` (501 Aufträge, 500 und `more`, dann einer). |
| F-6 Kopplung | geschlossen für `Basiskomposition.keycloak`; Rest N-3 | Mutation M13 (Bindung mit `TargetTimeouts()`): `make test` rot in `BasiskompositionTest`. Mutation M13b (`OrderProcessor` liest die Voreinstellung statt `binding.timeouts`): rot, `das Schreibbudget ist die Summe der Zeitgrenzen …`. Der Parameter `targetTimeouts` der Komposition entfällt. |
| F-7 Zielvorgabe per `copy` | geschlossen | `Revocations.goal` nennt die Felder einzeln. Mutation M7 (siebtes Feld an `TargetObject`): rot, `die Zielvorgabe übernimmt Subjekt, Klasse, Abgleichsmerkmal und Kennung, und TargetObject hat sechs Felder`. |
| F-8 `TargetTimeouts` | benannt (§3 Nr. 12) | Werttyp, Aufnahme in den Signaturstand und Regel für Connectoren liegen bei `wave-002-ports` und Architect; kein Code berührt. |
| F-9 Anker als Blatt | benannt (§3 Nr. 13) | Grenze genannt, kein Fall; unverändert INFO. |
| F-10 Laufzeit-Fälle | teilweise: Fälle geschlossen, Flackern bleibt (N-1) | Die drei Zeitfälle (300 ms, Rand 4 s) brauchen 0,31 bis 0,46 s, auch unter Last. Der Fall im eigenen Prozess wartet jetzt vor dem Lesen und beendet den Prozess nach 120 s. Das Stocken von 30 s in anderen Fällen besteht fort. |
| F-11 Schreibweise | benannt (§3 Nr. 14) | Grenze genannt, `CO-008` R-9 unverändert; INFO. |
| F-12 Lease ohne Obergrenze | benannt (§3 Nr. 15) | Die Spezifikation nennt keine; INFO. |

## Neue Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Ein Fall in `KeycloakTargetTest` hängt bis zur Zeitgrenze von 30 s, wenn die Kerne überlastet sind; der eigene Thread-Pool beseitigt das nicht. Mit 24 Schleifen auf 8 Kernen: Stand `684b357` in 4 von 14 Suite-Läufen (JDK 21 und 25, 7 Läufe), davon 1 Lauf rot auf beiden JDKs (`Lesen ohne Treffer, …`, `lesender 5xx und 429 …`, jeweils 30 s, `RETRYABLE` statt der erwarteten Klasse). Dieselbe Testdatei von vor dem Review, ohne Pool, stockt unter gleicher Last in 2 von 10 Suite-Läufen. Ohne Last: 10 Läufe auf 2 JDKs (20 Suite-Läufe), kein Stocken, Suite 4,9 bis 6,2 s. Die Ursache ist nicht bestimmt; sie liegt nicht allein am Dispatcher-Thread. | `AGENTS.md` §3.1 (`make test` ist in `make gates`); slice-054 §3 Nr. 16 | `KeycloakTargetTest.kt` · `private val workers = Executors.newCachedThreadPool()` | ja — `make test STICHPROBE=test-open-iam-connector-keycloak-jdk21,test-open-iam-connector-keycloak-jdk25` unter Last | Flackernder Fall unter Last |
| N-2 | MEDIUM | Als Abweisung gilt allein 403: Weist Keycloak das Deaktivieren mit 400 ab (`OPERATION_REJECTED`), sendet der Connector den Entzug der Rollen nicht (Probe: Aufrufe `GET user`, `PUT user`, Ende `FAILED`). `SPEC-450` Nr. 6 f) und die Boundary „abgewiesener Entzug“ nennen jede Abweisung; KDoc und `SPEC-220` Nr. 5 a) allein die 403. Weder §3 Nr. 8 noch ein Träger nennt den Fall. | `SPEC-450` Nr. 6 f); [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) | `KeycloakTarget.kt` · `if (failure.failure.reasonCode != INSUFFICIENT_RIGHTS) throw failure` | ja — Fall mit `PUT` 400 und `DELETE` 204, erwartet `DELETE` gesendet | Benannte Auslassung ohne Träger |
| N-3 | INFO | Das Pflichtfeld `timeouts` der Bindung hält die Kopplung nur über den Helfer `Basiskomposition.keycloak`: `ProvisioningTargetBinding(…, timeouts = …)` und `binding.copy(timeouts = …)` nehmen jeden Wert, und ein anderer Connector gibt seine Zeitgrenzen nicht heraus (`ProvisioningTarget` hat keinen Zugriff). §3 Nr. 3 nennt es („dort prüft nichts“). | `SPEC-119` Nr. 3; Register `BEO-ALL/zugesagte-grenze-als-verstellbarer-default` | `DesiredStateRecorder.kt` · `val timeouts: TargetTimeouts,` | nein | Zugesagte Grenze als Default |

## Proben und Sensoren

Im Worktree `/Development/open-iam-review-054b` auf `684b357`; jede Mutation und jede Probedatei danach mit
`git checkout -- .` zurückgesetzt, der Arbeitsbaum vor dem Commit sauber, kein Stempel von Hand geschrieben.

| Befehl bzw. Probe | Exit | Maßgebliche Zeilen |
|---|---|---|
| `make test` (Stand `684b357`) | 0 | `26 von 28 stempelbaren Einheiten uebernommen`; `test-referenzanwendung-jdk21` und `-jdk25` stehen im Stempelplan, `uebernommen PASS` |
| Mutationen Na, Nb, Nc, M7, M8, M10, M12, M13, M13b, je `make test` | 2 | je rot in den genannten Fällen (Tabelle oben), keine bleibt grün |
| `make test STICHPROBE=…keycloak-jdk21,…-jdk25`, 10 Läufe ohne Last | 0 | je 22 Tests, 0 Fehler; Zeitfälle 0,31 bis 0,39 s; Suite 4,9 bis 6,2 s |
| derselbe Aufruf, 7 Läufe mit 24 Schleifen auf 8 Kernen | 6 × 0, 1 × 2 | Zeitfälle 0,31 bis 0,46 s; Stocken von 30 s in 4 von 14 Suite-Läufen (N-1) |
| Testdatei von `0f1a14a`, 5 Läufe unter Last | 2 | Stocken von 30 s in 2 von 10 Suite-Läufen (die erwarteten Fehler der alten Reihenfolge gelten nicht als Befund) |
| Probe `PUT` 400, `DELETE` 204 | 0 | `result=(FAILED, OPERATION_REJECTED) calls=[GET user, PUT user]` (N-2) |
| `make solid-check` (in `make gates`) | 0 | `8 Befund(e), davon 0 FAIL` |
| `make gates` | 0 | `d-check: 507 Datei(en) geprüft, 0 Befund(e)`; `stempel-check: Selbstprobe und Stempel gueltig` |
| `make stempel-check` | 0 | 28 Einheiten, die der Referenzanwendung eingeschlossen |
| `make docs-check` mit diesem Report | 0 | `d-check: 508 Datei(en) geprüft, 0 Befund(e)` |

Hard Rules `AGENTS.md` §3: kein `@Suppress`, `@SuppressWarnings`, `noqa` im Diff; `.a-check.yml`, `tools/` und
`repo.mk` unverändert; zwei Commits mit `slice-054` und Anforderungskennung, ohne `SPEC-`- oder `ARC-`-Kennung.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `KeycloakTarget.change`, `refusable` | geprüft; N-2; 403 am Entzug und am Deaktivieren, danach kein `ACTIVATE` und keine Zuordnung, `INSUFFICIENT_RIGHTS` am Ende |
| `OrderProcessor`, `ProvisioningTargetBinding`, `Basiskomposition.keycloak` | geprüft; N-3; der Parameter `targetTimeouts` der Komposition und `timeouts` im `OrderProcessor` entfallen, das Schreibbudget kommt aus `binding.timeouts` |
| `Revocations`, `RevocationsTest` | geprüft, ohne Befund |
| `ProvisioningTest`, `Doubles.kt` (`FakeTarget`) | geprüft, ohne Befund: Reihenfolge Deaktivieren, Entzug, Aktivieren, Zuordnung wie der Connector |
| `BasiskompositionTest`, Stempel der Referenzanwendung | geprüft, ohne Befund; Einheit im Plan, `make stempel-check` grün |
| `GanzerWegTest`, `KeycloakDurchstichTest`, `ProzessTest` | gelesen, ohne Befund; die Durchstiche sind nicht erneut gefahren (Gegenstand der ersten Runde, Änderung allein am Aufbau der Bindung) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Flackernder Fall unter Last · Benannte Auslassung ohne Träger · Zugesagte Grenze als
Default

## Verdikt

**Merge-blockierend:** nein. F-1 ist geschlossen, kein HIGH bleibt; F-3 bis F-7 sind unter je einer Mutation rot. Offen
sind F-2 (Träger fehlt), N-1 (Stocken unter Last, von der Änderung nicht eingeführt und nicht beseitigt) und N-2 (Rest
von F-1 für andere Abweisungen als 403). Sie blockieren die Closure von slice-054, bis F-2 und N-2 einen Träger
(Eintrag in `CO-008`, Slice in `open/`) oder einen Fall haben und N-1 entschieden ist: Der Slice bestimmt die Ursache,
oder ein Slice in `open/` trägt sie; der eigene Pool allein belegt nichts, weil das Stocken auch mit ihm auftritt.

**Übergabe:** F-2 und N-2 an den Planner (Träger), N-1 an den Implementer (Ursache bestimmen); die Finding-Klassen gehen
in die Closure-Notiz §7 von slice-054. Dieser Report ersetzt keine Verifikation.

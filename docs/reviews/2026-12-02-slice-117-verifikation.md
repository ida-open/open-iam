# Verifikation slice-117: Jitter im Backoff der Provisionierung — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6) und
die Zusagen von `SPEC-166`, `SPEC-119` Nr. 3, `SPEC-161` mit
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), nicht gegen den Diff; den hat das
[Review](2026-12-02-slice-117.md) getan.

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Gebaut hat slice-117 w3, reviewt hat w2 (0 HIGH, 2 MEDIUM,
5 INFO). Verifiziert hat w1 auf der Maschine open-iam-w1 (Arbeitsbaum `/Development/open-iam-verif-117`, detached).
Eine Implementer-Datei liegt nicht vor; die Behauptung sind die DoD, die Commit-Folge, §3 des Plans und der
Review-Report. Keine Aussage daraus ist ohne eigenen Lauf übernommen.

**Stand:** `aebeba6`, zugleich `origin/main`. Die Slice-Commits mit Code sind `8cf9d6d`, `34c9f07`, `d2f9d18`
(Nachbesserung nach dem Review). Der Arbeitsbaum war vor und nach allen Läufen sauber (`git status`: allein
`.harness/state`, verlinkt auf den Hauptbaum). `docker ps -a` war vor und nach den Läufen leer.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Ergebnis:** Alle drei Liefer-Punkte der DoD und der Pflichtlauf nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) sind bestätigt (alle Läufe
Exit 0, fünf Keycloak-Läufe ohne Fehlschlag); acht von neun eigenen Mutationen sind rot, die neunte (Rundung) ist
eine im Plan benannte Grenze; Befunde: 0 HIGH, 0 MEDIUM, 1 LOW, 2 INFO; offen sind die Closure-Punkte.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 0 | 1 | 2 |

## DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; die Spalte „bestätigt“ ist das Ergebnis dieser Prüfung.

| Nr. | Zusage (§2) | Beleg (selbst geprüft oder gefahren) | bestätigt |
|---|---|---|---|
| 1 | Jitter ±20 % mit Zufallsquelle als Parameter | `ProvisioningLimits.backoff(retry, random)` und `wait(retry, retryAfter, random)` im Code; Band `JITTER = 0.2`; Fall `der Jitter liegt im Band ±20 %` (1,6 / 2,0 / 2,4 s und 6,4 / 8,0 / 9,6 s); V4 (±40 %) rot | ja |
| 1 | Quelle an `readFailed`, `applyFailed`, `mismatch`, `visibilityWait` Pflichtparameter ohne Default; nur `OrderProcessor` trägt `random: Random = Random.Default` | Diff gelesen: `OrderStateMachine.kt` ohne Default an den vier Funktionen und `retryAfterWrite`; `OrderProcessor.kt` trägt ihn als letzten Konstruktor-Parameter; `Random.Default` steht allein dort; zehn Aufrufstellen reichen `random` durch | ja |
| 1 | bei gesetzter Quelle rein | Fall `die Quelle wirkt auf jede Wartezeit` und `FixedRandom`; keine Uhr und keine globale Quelle in den Funktionen | ja |
| 2 | Reihenfolge: Basis auf 300 s kappen, Jitter, erneut kappen, `max` mit `r`, Höchstwartezeit zuletzt | `backoff`: `coerceAtMost(300 s)` · Jitter · `roundToLong` · `minOf(…, HIGHEST_WAIT)`; `wait`: `minOf(max(backoff, r), HIGHEST_WAIT)`; kein Jitter auf `r` (V2 rot); `max` mit gejittertem Backoff (V3 rot) | ja |
| 2 | nie über 300 s, auch mit Quelle am oberen Rand | `backoff(8, upper)` = 300 s statt 307,2 s; `backoff(9, upper)` = 300 s; `wait(40, 1 s, upper)` = 300 s; V1 (Höchstwartezeit vor dem Jitter) rot | ja |
| 3 | Fälle mit fester Quelle: unterer Rand, Mitte, oberer Rand | `OrderStateMachineTest` · Band (Basis 2 s und 8 s); Mitte über `NO_JITTER` (`FixedRandom(0.5)`) | ja |
| 3 | Höchstwartezeit nach dem Jitter | `OrderStateMachineTest` · `die Höchstwartezeit gilt nach dem Jitter …` (256 s und 300 s, beide Ränder) | ja |
| 3 | `r` ohne Jitter; `r` im Band: `max(jitter(Backoff), r)` | `retryAfter bekommt keinen Jitter …` und `liegt retryAfter im Jitter-Band …` (beide Ausgänge des `max`) | ja |
| 3 | Jitter im Sichtbarkeitsfenster, `visibleUntil` als Deckel | `im Sichtbarkeitsfenster läuft der Jitter mit …` (Fenster 300 s und 2 s; direkt und über `mismatch`); V7 und V8 rot | ja |
| 3 | Mutation „Höchstwartezeit vor dem Jitter“ und je eine zu den zwei Entscheidungen aus §6 rot | V1 rot; Entscheidung 1 (`r` ohne Jitter, gejittertes Backoff im `max`): V2, V3 rot; Entscheidung 2 (Fenster mit Jitter, Deckel): V7, V8 rot | ja |
| — | Quelle aus dem `OrderProcessor` bis zur Frist (Weitergabe) | `JitterQuelleTest` (sechs Fälle) und ein Fall in `OrderStateMachineTest` zählen die Ziehungen; zwei Weitergaben auf `Random.Default` (V5a, V5b) rot | ja |
| 4 | `make gates` grün | Exit 0, 60 s; siehe Läufe und Grenzen | ja |
| 5 | Review durchgeführt, Report unter `docs/reviews/` | [Report](2026-12-02-slice-117.md) liegt vor, Reviewer w2 ≠ Bauer w3 | ja |
| 6 | Closure-Notiz mit Lerneintrag | §7 trägt „offen bis zur Closure“; Closure-Handlung, keine Verifikation | offen (Closure) |
| 7 | Jedes Risiko aus §6 trägt einen Ausgang | beide Risiken tragen „entschieden, eingelöst mit dem Fall“; der Fall ist gesehen (V1 bis V3, V7, V8) | ja |

**Vergleich mit „Ausdrücklich NICHT“ (seit slice-113).** Der Plan führt keinen Abschnitt „Benannt statt gebaut“, nur
„Ausdrücklich NICHT“ (§1): `retryAfter`, Zählung und Werte, `blf`, Spezifikation und Lastenheft. Keine DoD-Zeile sagt
etwas davon zu. Der Diff ändert weder `spec/` noch `blf` noch eine Zählung noch die Werte (2 s, Faktor 2, 300 s). Die
Rundung (`roundToLong`) ist in §3 als Grenze benannt, die DoD sagt dazu nichts zu. Vorgänger-Grenzen:
`slice-106` übergibt den Jitter als R-43 an diesen Slice (gebaut); `slice-113` nennt R-41 mit Träger `slice-116`,
davon berührt der Slice nichts. Kein Befund an der DoD.

## Plan §3 gegen den Diff

| Zeile des Plans | Diff | Abweichung |
|---|---|---|
| `OrderStateMachine.kt` · `backoff`, `wait` | Parameter `random`, Jitter, Höchstwartezeit zuletzt | keine |
| `OrderStateMachine.kt` · `readFailed`, `applyFailed`, `mismatch`, `retryAfterWrite`, `visibilityWait` | reichen die Quelle durch | keine |
| `OrderProcessor.kt` | Parameter `random: Random = Random.Default`, zehn Stellen | keine |
| `OrderStateMachineTest.kt`, `ProvisioningTest.kt` | Fälle laut §3; Fall durch den Prozessor auf die Millisekunde | keine |
| nicht im Plan der ersten Fassung: `JitterQuelleTest.kt`, `Doubles.kt`, weitere Tests | aus F-1 des Reviews, in §3 „Nachbesserung“ nachgetragen | im Plan fortgeschrieben |
| `KeycloakDurchstichTest.kt` | Uhr um 3 s statt 2 s (F-2); in §3 nachgetragen | im Plan fortgeschrieben |

`spec/`, `harness/README.md` §Sensors und der Port `iam/ports` sind im Diff unberührt; der Rückführungs-Trigger aus §4
ist nicht eingetreten. R-43 in
[CO-008](../plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md): Zeile steht mit Träger `slice-117`, ist noch
nicht aufgelöst; die Auflösung gehört zur Closure (siehe V-1).

## Ausgänge der Review-Befunde

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 MEDIUM Weitergabe der Quelle ohne Fall | behoben | `34c9f07`: `JitterQuelleTest`, Ziehungen gezählt; V5a, V5b rot |
| F-2 MEDIUM Test mit fester Frist 2 s | behoben | `d2f9d18`: 3 s; fünf Läufe grün |
| F-3 INFO oberer Rand von `FixedRandom` | als Grenze in §3 benannt | Plan §3 „Grenzen“ |
| F-4 INFO Rundung | als Grenze in §3 benannt | Plan §3 „Grenzen“; V6 grün, siehe V-3 |
| F-5 INFO Jitter bei 300 s einseitig | keine Aktion verlangt | Festlegung von `SPEC-166`; Fälle halten beide Seiten |
| F-6 INFO R-43 und Plan-Text | offen bis zur Closure | siehe V-1 |
| F-7 INFO Pflichtlauf | erledigt | diese Verifikation |

## Mutationen

Je eine Wegwerfkopie (`git clone` des Stands, detached auf `aebeba6`) im Scratchpad, nie im Arbeitsbaum, je einzeln mit
`make test`. Unmutierter Ausgangslauf V0: Exit 0 (28 von 30 Einheiten aus Stempeln übernommen, der Rest gefahren). Die
Übersetzung gelang jeweils; rot heißt Exit 2 an Testfehlern auf JDK 21 und 25.

| # | Mutation | Plan | Ergebnis | Rot an |
|---|---|---|---|---|
| V1 | Höchstwartezeit nur vor dem Jitter (Kappung in `backoff` und `wait` am Ende entfernt) | M1 | **rot** | Höchstwartezeit nach dem Jitter; `retryAfter` über der Höchstwartezeit (zwei Klassen); 11 Zeilen |
| V2 | Jitter auch auf `r` | M2 | **rot** | `retryAfter bekommt keinen Jitter`; `liegt retryAfter im Jitter-Band` |
| V3 | `max` mit dem ungejitterten Backoff | M3 | **rot** | dieselben zwei Fälle |
| V4 | Band ±40 % statt ±20 % | M7 | **rot** | 31 Zeilen, darunter alle sechs Fälle der `JitterQuelleTest` |
| V5a | `alreadyPresent` gibt `Random.Default` statt `random` weiter | P3 | **rot** | `JitterQuelleTest` · bestehendes Objekt im Fenster |
| V5b | `readBeforeEnd` · `applyFailed` mit `Random.Default` | P6 | **rot** | `JitterQuelleTest` · Lesen nach abgewiesenem Entzug |
| V6 | `roundToLong` durch `toLong` | — | **grün** | kein Fall; bekannte Grenze (V-3) |
| V7 | `visibleUntil` nicht als Deckel (zusätzlich) | M5 | **rot** | Fenster, zwei Fälle |
| V8 | `visibilityWait` ohne Jitter (zusätzlich) | M4 | **rot** | Fenster; vier Fälle der `JitterQuelleTest` |

Zählung: neun Mutationen (V1 bis V8, V5 in zwei Weitergaben), acht rot, eine grün (V6); die sechs verlangten Arten sind
gefahren (V1; V2 und V3; V4; V5a und V5b; V6), dazu V7 und V8 für die zweite Entscheidung aus §6.

## Läufe

Seriell auf `aebeba6`, Reihenfolge wie unten. Die Dauer ist die Wanduhr von `make`; Gradle selbst brauchte bei den
Keycloak-Läufen je 21 s.

| Lauf | Exit | Dauer | Anmerkung |
|---|---|---|---|
| `make durchstich` | 0 | 58 s | `durchstichTest` gefahren |
| `make durchstich-keycloak` 1 | 0 | 45 s | `keycloakTest` gefahren (2 Tasks ausgeführt) |
| `make durchstich-keycloak` 2 | 0 | 44 s | wie 1 |
| `make durchstich-keycloak` 3 | 0 | 45 s | wie 1 |
| `make durchstich-keycloak` 4 | 0 | 45 s | wie 1 |
| `make durchstich-keycloak` 5 | 0 | 44 s | wie 1 |
| `make durchstich-ganzer-weg` | 0 | 36 s | `ganzerWegTest` gefahren |
| `make gates` | 0 | 60 s | 28 von 30 Einheiten aus Stempeln übernommen (siehe Grenzen); `docs-check`, `solid-check` (7 Befunde, 0 FAIL), 19 Beispiele |

Fehlschläge in den fünf Keycloak-Läufen: keine. Die Frist nach dem ersten Fehler liegt zwischen 1,6 s und 2,4 s;
der Test
schiebt die Uhr um 3 s, der Abstand zum Rand beträgt 0,6 s und hängt nicht mehr von der Dauer von `unpause` ab.

## Befunde

### V-1. LOW — Plan-Text und Zeile R-43 tragen den Zustand vor dem Slice

- `pfad`: Plan §1 („die der Planner von `slice-106` mit dessen Closure schreibt; dieser Slice legt sie nicht an“);
  [CO-008](../plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) Zeile R-43 (Spalte „Grenze im Code“:
  „ja, KDoc Z. 22 ‚ohne Jitter‘“; Zeilenangabe Z. 22 bis 25 und Z. 32 bis 34)
- `befund`: `slice-106` ist `done/`, die Zeile liegt; der Satz in §1 steht in der Zukunft. Die KDoc „ohne
  Jitter“ ist mit dem Diff weg, die Zeilenbereiche stimmen nicht mehr. Die DoD führt keinen Punkt für die Auflösung
  von R-43 (nur „Jedes Risiko aus §6 trägt einen Ausgang“, und R-43 steht nicht in §6). Das ist die
  Sache der Closure; der Review hat es als F-6 INFO geführt.
- Erwartete Aktion: Die Closure löst R-43 auf (Zeile nach dem Muster der aufgelösten Zeilen, Eintrag im
  Änderungsprotokoll)
  und nennt es in §7; sonst bleibt eine gebaute Abweichung im Register, die der Code nicht mehr hat.

### V-2. INFO — die Durchstiche belegen den Jitter nicht

- `befund`: `KeycloakDurchstichTest` und die Referenzanwendung (`Basiskomposition` mit `Random.Default`) laufen mit
  zufälligem Jitter; ein Lauf belegt „der Auftrag ist nach 3 s fällig“, nicht das Band. Das Band halten allein die
  Fälle mit fester Quelle. Das ist Absicht des Plans (§3 „Komposition trägt keine Quelle“), kein Mangel.

### V-3. INFO — `roundToLong` ist durch keinen Fall gehalten

- `befund`: V6 ist grün wie X1 im Review (F-4). Der Plan nennt die Abweichung zu `blf` (höchstens 1 ms) als Grenze;
  keine
  Zusage der Spezifikation hängt daran. Ohne Folge.

## Grenzen dieser Verifikation

- **`make gates` übernahm 28 von 30 Einheiten aus Stempeln;** die Tests von `open-iam-provisioning` fuhren im Gate nicht
  neu (nur die Stichprobe `test-open-iam-domain-jdk25` und `fixtures-solid-check`). Gefahren hat die Suite in meinen
  Mutationsläufen (der Hash ändert sich, die Einheit fährt): V6 ändert für alle Fälle nichts und war grün, V1 bis V5, V7
  und V8 waren an den genannten Fällen rot und sonst grün. Einen Lauf der unmutierten Provisionierung ohne Stempel auf
  `aebeba6` habe ich nicht gefahren.
- **Fünf Läufe sind eine Stichprobe,** kein Beweis für Flackerfreiheit. Der Fall hängt an einem Rand von 0,6 s und an
  der Uhr der Referenzanwendung, nicht mehr an der Dauer von `unpause`.
- Die Mutationen sind von Hand gewählt; keine Aussage über jede mögliche Änderung. Die 24 Mutationen des Reviews liefen
  auf `e1d9fda`, meine neun auf `aebeba6`.
- Nicht geprüft: Closure-Notiz (leer bis zur Closure), Kästchen der DoD (setzt der Planner), Wirkung des Jitters im
  Betrieb gegen ein echtes Ziel.

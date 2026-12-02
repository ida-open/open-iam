# Slice slice-117: Jitter im Backoff der Provisionierung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`.

**Welle:** ohne Welle — es gibt keine Closure-Bedingung, die von der DoD verschieden ist.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) (Scope),
[ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) (Bezug wie `slice-060`, der den Auftrag der Provisionierung
einführt).

**Berührte Spec-Stellen:** `SPEC-166` (Jitter ±20 %, Höchstwartezeit nach dem Jitter) · `SPEC-210` (nur gelesen: der
Lesezähler ändert sich nicht).

**Verantwortlich:** open-iam-w3 (Agent), Zweig slice-117.

**Autor:** Planner. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** `SPEC-166` verlangt Jitter ±20 % auf das Backoff und die Höchstwartezeit (300 s) nach dem Jitter.
`ProvisioningLimits.backoff` in `open-iam-provisioning` rechnet ohne Jitter; `RecalculationRunner` und `ProcessKernel`
in `blf` haben ihn. Der Slice führt den Jitter in der Provisionierung ein, mit einer Zufallsquelle als Parameter, sodass
die Zustandsmaschine rein bleibt. Die Lücke ist eine gebaute Abweichung, die schon vor `slice-106` bestand: Er löst die
Zeile R-43 von [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) auf, die der Planner von
`slice-106` mit dessen Closure schreibt; dieser Slice legt sie nicht an.

In `min(max(Backoff, r), Höchstwartezeit)` meint „Backoff“ hier das gejitterte: `min(max(jitter(Backoff), r), 300 s)`,
ohne Jitter auf `r` (Entscheidung des Architects, §6).

**Muster im Bestand:** `RecalculationRunner.backoff` und `ProcessKernel.backoff` (`blf`) nehmen
`min(Basis, 300 s) · (1 + random.nextDouble(-0,2; 0,2))` und kappen das Ergebnis erneut auf 300 s; `random` ist ein
Konstruktor-Parameter `kotlin.random.Random = Random.Default`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- **`retryAfter`** — `slice-106` baut `ProvisioningLimits.wait(retry, retryAfter)`; dieser Slice setzt auf dessen
  Stand auf und ändert nicht, wie `r` gelesen wird. `SPEC-166` legt fest, dass auf `r` kein Jitter liegt.
- **Versuchs- und Lesezählung, Werte von Anfangswartezeit, Faktor und Höchstwartezeit** — der Slice ändert, wann
  innerhalb des Backoffs ein Versuch beginnt, nicht wie viele es gibt.
- **`blf`** — der Jitter ist dort gebaut; er dient nur als Muster.
- **Spezifikation und Lastenheft** — `SPEC-166` sagt das Verhalten schon; der Code zieht nach.

## 2. Definition of Done

Drei Liefer-Punkte:

- [ ] **(1) Jitter:** Das Backoff der Provisionierung trägt Jitter ±20 % nach `SPEC-166`; die Zufallsquelle ist ein
      Parameter von `ProvisioningLimits.backoff`/`wait` und der Funktionen der Zustandsmaschine, die sie rufen, und
      kommt aus dem `OrderProcessor`; bei gesetzter Quelle bleiben die Funktionen rein.
- [ ] **(2) Höchstwartezeit nach dem Jitter:** Das Ergebnis liegt nie über 300 s, auch nicht mit der Quelle am oberen
      Rand (Höchstwartezeit als letzte Operation, anders als ein Deckel allein vor dem Jitter).
- [ ] **(3) Beleg:** Fälle mit gesetzter Quelle (deterministisch): unterer Rand, oberer Rand, Mitte, Höchstwartezeit
      nach dem Jitter, Zusammenspiel mit `r` aus `slice-106` (`r` ohne Jitter; liegt `r` im Jitter-Band, ist das
      Ergebnis `max(jitter(Backoff), r)`), Jitter im Sichtbarkeitsfenster mit `visibleUntil` als äußerem Deckel; die
      Mutation „Höchstwartezeit vor dem Jitter“ und je eine Mutation zu den zwei Entscheidungen aus §6 sind rot.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/`, kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `OrderStateMachine.kt` · `ProvisioningLimits.backoff`, `wait` | update | Parameter `random: Random`; Jitter auf das Backoff, dann Höchstwartezeit als äußerste Operation (`SPEC-166`) |
| `OrderStateMachine.kt` · `readFailed`, `applyFailed`, `mismatch`, `retryAfterWrite`, `visibilityWait` | update | reichen die Quelle durch; reine Funktionen bei gesetzter Quelle |
| `OrderProcessor.kt` | update | Konstruktor-Parameter `random: Random = Random.Default` wie in `blf`; reicht ihn an die Funktionen |
| `OrderStateMachineTest.kt` | update | Fälle nach `SPEC-166` mit fester Quelle (siehe DoD 3); die Fälle von `slice-106` laufen mit Quelle, die den Jitter 0 liefert |
| `ProvisioningTest.kt` | update | ein Fall durch den `OrderProcessor` mit gesetzter Quelle: `nextRunAt` liegt im Band |

**Verfeinerung des Implementers (Schritt 4):**

- Signaturen: `ProvisioningLimits.backoff(retry, random)` und `wait(retry, retryAfter, random)`; `random: Random` ist an
  `readFailed`, `applyFailed`, `visibilityWait` und `mismatch` (vor `retryAfter`) ein Pflichtparameter ohne Default,
  damit ein Aufrufer ihn nicht vergisst; nur `OrderProcessor` trägt `random: Random = Random.Default`.
- `backoff` rechnet `min(Basis, 300 s) · (1 + random.nextDouble(-0,2; 0,2))` in Millisekunden (gerundet) und kappt das
  Ergebnis erneut auf 300 s wie das Muster in `blf`; `wait` nimmt `max` mit `r` und kappt zuletzt.
- Test-Doubles: `Doubles.kt` führt `FixedRandom(fraction)` und `NO_JITTER` (Mitte, Jitter 0); jede Konstruktion des
  `OrderProcessor` in Tests und jeder Aufruf der Zustandsmaschine nennt die Quelle, damit die Fälle von `slice-106` und
  `slice-113` ohne Jitter unverändert laufen.
- Fälle: `OrderStateMachineTest` (Band, Höchstwartezeit nach dem Jitter bei Backoff 256 s und 300 s, `r` ohne Jitter,
  `r` im Band, Quelle je Funktion, Sichtbarkeitsfenster mit Deckel) und `ProvisioningTest` (ein Fall durch den
  `OrderProcessor` mit der Quelle am unteren Rand, auf die Millisekunde).
- Der Port in `iam/ports` bleibt unberührt; der Rückführungs-Trigger aus §4 tritt nicht ein.

**Mutationen**, je einzeln in einer Wegwerfkopie, mit `make test`, jede rot an einem Testfehler, nicht an der
Übersetzung: M1 Höchstwartezeit vor dem Jitter · M2 Jitter auf `r` · M3 `max` mit dem ungejitterten Backoff · M4 Jitter
im Sichtbarkeitsfenster entfällt · M5 `visibleUntil` nicht als Deckel · M6 Band 0 bis +20 % statt ±20 % · M7 Band ±40 %
· M8 Quelle ignoriert (immer Mitte).

| M | Änderung an `OrderStateMachine.kt` bzw. `OrderProcessor.kt` | Rot an (je JDK 21 und 25) |
|---|---|---|
| M1 | Kappung auf 300 s nur vor dem Jitter, nicht danach | `OrderStateMachineTest` · Höchstwartezeit gilt nach dem Jitter |
| M2 | Jitter auch auf `r` | `OrderStateMachineTest` · `r` bekommt keinen Jitter; `r` im Jitter-Band |
| M3 | `max` mit dem ungejitterten Backoff statt dem gejitterten | `OrderStateMachineTest` · `r` im Jitter-Band; `r` bekommt keinen Jitter |
| M4 | `visibilityWait` rechnet ohne Jitter | `OrderStateMachineTest` · im Sichtbarkeitsfenster läuft der Jitter mit |
| M5 | `visibleUntil` nicht als Deckel | `OrderStateMachineTest` · Sichtbarkeitsfenster (zwei Fälle) |
| M6 | Band 0 bis +20 % statt ±20 % | mehrere Fälle von `OrderStateMachineTest`, darunter das Band |
| M7 | Band ±40 % | mehrere Fälle von `OrderStateMachineTest` und der Fall durch den `OrderProcessor` |
| M8 | Quelle ignoriert (Jitter immer 0) | mehrere Fälle von `OrderStateMachineTest` und der Fall durch den `OrderProcessor` |
| M9 | `OrderProcessor` reicht seine Quelle nicht weiter, nimmt `Random.Default` | `ProvisioningTest` · Zufallsquelle des Prozessors; zwei Fälle von `EigentumsnachweisTest`, `ProvisioningTest` · Ausfall des Ziels |

Jede Mutation lief einzeln in einer Wegwerfkopie des Stands mit `make test` und endete mit Exit 2 an Testfehlern; die
Übersetzung gelang (M9 nach einer ersten Fassung, die nicht übersetzte und deshalb nicht zählt).

**Nachbesserung nach dem Review ([F-1](../../../reviews/2026-12-02-slice-117.md), F-2, F-3).** Acht Weitergaben der
Quelle hielten keinen Fall. Die Fälle in `JitterQuelleTest` und ein Fall in `OrderStateMachineTest` zählen die
Ziehungen (`FixedRandom.draws`): Ein Übergang zieht genau einmal aus der Quelle des Prozessors, und die Frist ist die
des unteren Rands (1,6 s). Eine andere Quelle, auch `Random.Default`, zieht nicht aus ihr; der Fall ist damit
deterministisch rot, nicht nur in einem Teil der Läufe.

| P | Weitergabe, die `Random.Default` statt `random` nimmt | Rot an (`JitterQuelleTest`, wo nicht anders genannt) |
|---|---|---|
| P1 | `plan`: Warten im Fenster, Zweig ohne Sperre | Abweichung und Warten im Fenster |
| P2 | `plan`: Warten im Fenster, Zweig mit Sperre | Warten im Fenster neben einem verbotenen Teil |
| P3 | `alreadyPresent`: `mismatch` | bestehendes Objekt im Sichtbarkeitsfenster |
| P4 | `verify`: `mismatch` bei lesbarem Istzustand | Abweichung und Warten im Fenster |
| P5 | `verify`: `mismatch` bei nicht lesbarem Istzustand | nicht lesbarer Istzustand nach `ACCEPTED` |
| P6 | `readBeforeEnd`: `applyFailed` | Lesen nach einem abgewiesenen Entzug |
| P7 | `settleSuperseded`: `visibilityWait` | überholter Auftrag im Sichtbarkeitsfenster |
| P8 | `OrderStateMachine.mismatch`: `visibilityWait` | Fall in `OrderStateMachineTest` und zwei Fälle in `JitterQuelleTest` |

Jede Mutation lief einzeln in einer Wegwerfkopie mit `make test`, Exit 2 an Testfehlern. Der Fall zu P3 setzt einen
Auftrag mit offenem Fenster und ohne unbekannten Ausgang selbst ein: Ohne ihn erreicht kein Lauf `alreadyPresent` im
Fenster.

**F-2:** `KeycloakDurchstichTest` · „nach einem Ausfall des Ziels holt der Auftrag die Wirkung nach“ schiebt die Uhr
um 3 s statt 2 s; die Frist liegt zwischen 1,6 s und 2,4 s. `Basiskomposition` bleibt unverändert (`Random.Default`);
die Komposition trägt keine Quelle für einen Test.

**Grenzen:** `FixedRandom` mit dem Anteil 1 liefert `0,19999999999999998` statt `0,2` (die Standard-Umsetzung von
`Random.nextDouble(from, until)` ist halboffen); die Fälle am oberen Rand belegen die Grenze 1,2 · Basis und die
Kappung, keinen Wert, den eine echte Quelle trifft. Die Rundung auf Millisekunden (`roundToLong`) weicht vom Kürzen in
`blf` um höchstens 1 ms ab; kein Fall hält sie, und keine Zusage hängt an ihr.

**Offen für die Wahl des Implementers:** `visibilityWait` nutzt `backoff(1)` für das Lesen im Sichtbarkeitsfenster;
`SPEC-166` nennt Jitter für „Wiederholungen“, das Fenster gehört zu `SPEC-161`. Der Plan führt den Jitter auch dort
durch (gleiche Funktion), die Grenze am Fensterende (`visibleUntil`) bleibt der äußere Deckel.

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-106` und `slice-113` sind `done/`; beide ändern `OrderStateMachine.kt` und
`OrderProcessor.kt` und laufen nacheinander, nicht neben diesem Slice.

**Rückführungen:**

- `in-progress` → `open`: Die Zufallsquelle verlangt eine Änderung des Ports `iam/ports` (ein Parameter am
  `OrderProcessor` wie in `blf` genügt nach Plan); das ist eine Spec-Lücke für den Architect.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- **Entscheidung des Architects, 2026-12-02 (`SPEC-166`):** Das Backoff in `min(max(Backoff, r), Höchstwartezeit)` ist
  das gejitterte; auf `r` wird kein Jitter angewandt, die Höchstwartezeit ist die letzte Operation, also
  `min(max(jitter(Backoff), r), 300 s)`. Der Plan schreibt es aus („Backoff meint hier das gejitterte“); ein Fall hält
  die Lesart: liegt `r` im Jitter-Band, ist das Ergebnis `max(jitter(Backoff), r)`, mit gesehener Mutation. —
  **Ausgang:** entschieden, eingelöst mit dem Fall.
- **Entscheidung des Architects, 2026-12-02 (`SPEC-166`, `SPEC-161`):** Der Jitter läuft im Sichtbarkeitsfenster
  (`visibilityWait`) mit, denn das Lesen dort ist eine Wiederholung mit Backoff; `visibleUntil` bleibt der äußere
  Deckel, das Ergebnis liegt nie über dem Ende des Fensters. Ein Fall mit gesehener Mutation hält beides. —
  **Ausgang:** entschieden, eingelöst mit dem Fall.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine, die diesen Gegenstand treffen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

# Slice slice-106: retryAfter der Zielantwort wird gelesen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`.

**Welle:** ohne Welle — es gibt keine Closure-Bedingung, die von der DoD verschieden ist.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung).

**Berührte Spec-Stellen:** `SPEC-166` (`max(Backoff, r)` bei Antwort mit Wartezeit) · `SPEC-135` (429).

**Verantwortlich:** open-iam-w3 (Agent), Zweig slice-106.

**Autor:** Planner. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** `SPEC-166` verlangt bei einer Zielantwort mit Wartezeit `r` die Wartezeit `max(Backoff, r)`;
`ConnectorFailure.retryAfter` wird in `open-iam-provisioning` nirgends gelesen. Der Slice liest es beim Setzen der
nächsten Frist und belegt es mit einem Fall. Die Lücke gilt schon vor `slice-065`; dessen Nachschau (N-1) und die
Verifikation (V-3) haben sie übergeben.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Das Lesen des Headers `Retry-After` im Connector — jeder Connector setzt `retryAfter` selbst; hier geht es um den
  Verbraucher, der das Feld nie liest. Ein Connector, der es nicht setzt, ist ein eigener Befund.
- Eine Änderung von Anfangswartezeit, Faktor oder Höchstwartezeit — die Werte bleiben, wie `SPEC-166` sie führt.

## 2. Definition of Done

- [ ] **(1)** Die nächste Frist eines wiederholten Auftrags ist `min(max(Backoff, retryAfter), Höchstwartezeit)` nach
      `SPEC-166`; ein `retryAfter` über der Höchstwartezeit ergibt genau sie, auf `retryAfter` liegt kein Jitter. Fall
      mit `retryAfter` über und unter dem Backoff und über der Höchstwartezeit, rot unter Mutation.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/`, kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `OrderStateMachine.kt` · `ProvisioningLimits.wait(retry, retryAfter)` | neu | `min(max(backoff(retry), r), 300 s)` nach `SPEC-166`; ohne `r` gleich `backoff(retry)`; `r` über der Höchstwartezeit ergibt genau sie |
| `OrderStateMachine.kt` · `readFailed`, `applyFailed` (über `retryAfterWrite`) | update | die Frist `nextRunAt` kommt aus `wait(…, failure.retryAfter)` statt aus `backoff(…)` |
| `OrderStateMachine.kt` · `mismatch` | update | nicht lesbarer Istzustand nach `ACCEPTED` nimmt das `retryAfter` des Lesefehlers als Parameter (Vorgabe `null`) |
| `OrderProcessor.kt` · `verify` | update | gibt `failure.retryAfter` an `mismatch` weiter; sonst keine Änderung dort |
| `OrderStateMachineTest.kt` | update | Fälle: `r` unter, auf, über dem Backoff und über der Höchstwartezeit, ohne `r`, `OUTCOME_UNKNOWN`, Schreibweg, nicht lesbar nach `ACCEPTED` |
| `ProvisioningTest.kt` | update | ein Fall durch den `OrderProcessor`: Zielantwort `RETRYABLE` mit `retryAfter` setzt die Frist |

**Out-of-Scope-Prüfung (§1):** Werte, Versuchs- und Lesezähler und der Connector bleiben. Die Wartezeit der
Provisionierung führt heute **keinen Jitter**; ihn einzuführen ändert die reinen Funktionen der Zustandsmaschine
(Zufallsquelle) und steht in §1 nicht. Der Slice hält die Höchstwartezeit als **äußerste** Operation, sodass ein
späterer Jitter vor sie tritt, und meldet die Lücke dem Architect. `r` und Höchstwartezeit widersprechen sich nicht:
`SPEC-166` nennt `min(max(Backoff, r), Höchstwartezeit)`, kein Jitter auf `r`; die Rückführung nach `open/` entfällt.

**Benannte Grenzen** (kein Produktcode dafür in diesem Slice):

- `KeycloakTarget` liest `Retry-After` als nichtnegative ganze Zahl von Sekunden; ein HTTP-Datum und ein Wert über
  `Long.MAX_VALUE` ergeben kein `retryAfter`, also den Backoff statt der Höchstwartezeit. Das Lesen des Headers steht
  nicht in diesem Slice (§1); es gehört einem Slice des Connectors.
- `retryAfter` gilt auch bei `OUTCOME_UNKNOWN` und beim nicht lesbaren Istzustand nach `ACCEPTED`: `SPEC-166` knüpft die
  Formel an ein `Retry-After` des Ziels, nicht an eine Fehlerklasse. Die Auslegung liegt beim Architect.

**Mutationen**, je einzeln in einer Wegwerfkopie des Arbeitsstands, jede mit `make test` gefahren; alle rot an einem
Testfehler, nicht an der Übersetzung:

| Nr. | Änderung am Code | rot in |
|---|---|---|
| M1 | `retryAfter` ignoriert (`wait` ohne `r`) | 10 Fälle |
| M2 | `minOf` statt `maxOf` | 10 Fälle |
| M3 | Höchstwartezeit nicht auf das Ergebnis angewandt | `r` über 300 s, Schreibweg, Auftrag |
| M4 | `r` über der Höchstwartezeit ignoriert statt auf sie gedeckelt | `r` über 300 s, Schreibweg, Auftrag |
| M5a | Einheit: Millisekunden von `r` als Sekunden | 9 Fälle |
| M5b | Einheit: ganze Sekunden von `r` als Millisekunden | 10 Fälle |
| M6 | `readFailed` liest `retryAfter` nicht | Lesepfad, Auftrag |
| M7a | `applyFailed` `RETRYABLE` nach Schreiben reicht `r` nicht durch | Schreibweg, Auftrag |
| M7b | `applyFailed` `OUTCOME_UNKNOWN` nach Schreiben reicht `r` nicht durch | Fall `OUTCOME_UNKNOWN` |
| M7c | `retryAfterWrite` rechnet ohne `r` | Schreibweg, Auftrag |
| M8 | `OrderProcessor.verify` reicht `r` nicht an `mismatch` | Fall durch den `OrderProcessor` |
| M9 | Jitter auf `r` (Aufschlag 20 %) | 9 Fälle |
| M10 | `mismatch` rechnet ohne `r` | nicht lesbar nach `ACCEPTED`, Auftrag |
| M11 | `r` unter dem Backoff gilt (kein `max`) | 5 Fälle |
| X5 | `applyFailed` `RETRYABLE` ohne gesendeten Aufruf verwirft `r` | rot, Fall vor dem ersten schreibenden Aufruf |
| X7 | `readBeforeEnd` baut bei `OUTCOME_UNKNOWN` eine Antwort ohne `r` | rot, Fall Lesen nach abgewiesenem Entzug mit unbekanntem Ausgang |
| X8 | `readBeforeEnd` verwirft `r` bei `RETRYABLE` | rot, Fall Lesen nach abgewiesenem Entzug vorübergehend |

Nicht auslösbar: „Höchstwartezeit vor dem Jitter", weil die Wartezeit der Provisionierung keinen Jitter führt (siehe
oben).

## 4. Trigger

**Start** (`next` → `in-progress`): frei.

**Rückführungen:**

- `in-progress` → `open`: Die Höchstwartezeit und `r` widersprechen sich in `SPEC-166` (Wer gewinnt, wenn `r` über 300 s
  liegt?); die Antwort legt der Architect fest.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- `r` über der Höchstwartezeit: `SPEC-166` entscheidet es (gedeckelt auf die Höchstwartezeit), der Fall steht unter M4
  in §3 — **Ausgang:** entfallen.
- Der Jitter der Provisionierungs-Wartezeit fehlt seit `slice-041` und liegt außerhalb dieses Slice — **Ausgang:**
  offen, Träger `slice-117` in `open/`.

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

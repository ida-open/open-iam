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

- [x] **(1)** Die nächste Frist eines wiederholten Auftrags ist `min(max(Backoff, retryAfter), Höchstwartezeit)` nach
      `SPEC-166`; ein `retryAfter` über der Höchstwartezeit ergibt genau sie, auf `retryAfter` liegt kein Jitter. Fall
      mit `retryAfter` über und unter dem Backoff und über der Höchstwartezeit, rot unter Mutation.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/`, kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben, kein Zähler gesetzt.
- [x] Jedes Risiko aus §6 trägt einen Ausgang.
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen, siehe §7.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `OrderStateMachine.kt` · `ProvisioningLimits.wait(retry, retryAfter)` | neu | `min(max(backoff(retry), r), 300 s)` nach `SPEC-166`; ohne `r` gleich `backoff(retry)`; `r` über der Höchstwartezeit ergibt genau sie |
| `OrderStateMachine.kt` · `readFailed`, `applyFailed` (über `retryAfterWrite`) | update | die Frist `nextRunAt` kommt aus `wait(…, failure.retryAfter)` statt aus `backoff(…)` |
| `OrderStateMachine.kt` · `mismatch` | update | nicht lesbarer Istzustand nach `ACCEPTED` nimmt das `retryAfter` des Lesefehlers als Parameter (Vorgabe `null`) |
| `OrderProcessor.kt` · `verify` | update | gibt `failure.retryAfter` an `mismatch` weiter; sonst keine Änderung dort |
| `OrderStateMachineTest.kt` | update | Fälle: `r` unter, auf, über dem Backoff und über der Höchstwartezeit, ohne `r`, `OUTCOME_UNKNOWN`, Schreibweg, nicht lesbar nach `ACCEPTED` |
| `ProvisioningTest.kt` | update | fünf Fälle durch den `OrderProcessor`: Lesefehler, Schreibweg, nicht lesbar nach `ACCEPTED`, `RETRYABLE` vor dem Senden (X5), Auftrag |
| `RevocationOutcomeTest.kt` | update | zwei Fälle zu `PROV-E2E-022`: Lesen nach abgewiesenem Entzug scheitert mit `retryAfter`, `RETRYABLE` und `OUTCOME_UNKNOWN` (X7, X8) |
| `Doubles.kt` | update | Testdouble `unavailableRetryAfter` für die Fälle mit `retryAfter` |

**Out-of-Scope-Prüfung (§1):** Werte, Versuchs- und Lesezähler und der Connector bleiben. Die Wartezeit der
Provisionierung führt heute **keinen Jitter**; ihn einzuführen ändert die reinen Funktionen der Zustandsmaschine
(Zufallsquelle) und steht in §1 nicht. Der Slice hält die Höchstwartezeit als **äußerste** Operation, sodass ein
späterer Jitter vor sie tritt, und übergibt die Lücke als R-43 in CO-008 an `slice-117` (§6).
`r` und Höchstwartezeit widersprechen sich nicht:
`SPEC-166` nennt `min(max(Backoff, r), Höchstwartezeit)`, kein Jitter auf `r`; die Rückführung nach `open/` entfällt.

**Benannte Grenzen** (kein Produktcode dafür in diesem Slice):

- `KeycloakTarget` liest `Retry-After` als nichtnegative ganze Zahl von Sekunden; ein HTTP-Datum und ein Wert über
  `Long.MAX_VALUE` ergeben kein `retryAfter`, also den Backoff statt der Höchstwartezeit. Das Lesen des Headers steht
  nicht in diesem Slice (§1); Träger ist die Zeile `wave-006-adapter` der
  [Roadmap](../in-progress/roadmap.md) (je Connector das Lesen des `Retry-After`, Zahl und HTTP-Datum).
- `retryAfter` gilt auch bei `OUTCOME_UNKNOWN` und beim nicht lesbaren Istzustand nach `ACCEPTED`: `SPEC-166` knüpft die
  Formel an ein `Retry-After` des Ziels, nicht an eine Fehlerklasse. Der klärende Halbsatz in `SPEC-166` ist
  Liefer-Punkt (1) von [`slice-108`](../in-progress/slice-108-spec-luecken-aus-dem-review-von-slice-065.md).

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

**Rückführungen:** keine; `SPEC-166` entscheidet, dass ein `r` über der Höchstwartezeit genau sie ergibt (§6).

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- `r` über der Höchstwartezeit: `SPEC-166` entscheidet es (gedeckelt auf die Höchstwartezeit); der Fall steht unter M4
  in §3 und ist rot unter Mutation (Verifikation B, drei Fälle) — **Ausgang:** entfallen.
- Der Jitter der Provisionierungs-Wartezeit fehlt seit `slice-041` (Review F-1, Verifikation V-7) — **Ausgang:** offen,
  Träger [`slice-117`](../done/slice-117-jitter-im-backoff-der-provisionierung.md)
  die Abweichung führt die Zeile R-43
  in [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md).
- Das Lesen des Headers `Retry-After` im Connector (HTTP-Datum; Wert über `Long.MAX_VALUE` ergibt im Keycloak-Connector
  kein `retryAfter`, also den Backoff statt der Höchstwartezeit; Review F-6) — **Ausgang:** offen, Träger die Zeile
  `wave-006-adapter` der [Roadmap](../in-progress/roadmap.md).
- Auslegung von `retryAfter` bei `OUTCOME_UNKNOWN` und beim nicht lesbaren Istzustand nach `ACCEPTED` (Review F-4, die
  Spezifikation nennt keine Fehlerklasse) — **Ausgang:** offen, Träger
  [`slice-108`](../in-progress/slice-108-spec-luecken-aus-dem-review-von-slice-065.md)
  (Halbsatz in `SPEC-166`, Liefer-Punkt
  (1); dort schon aufgenommen).
- X12 (`r` gleich 0 gilt als „kein `r`“) — **Ausgang:** entfallen; die Mutation ist äquivalent, `max(Backoff, 0)` ist
  `Backoff` (Review F-7), kein Fall nötig.
- `r` über 300 s an `mismatch` und `OUTCOME_UNKNOWN` mit `r` nach dem Senden durch den `OrderProcessor` haben nur den
  Fall auf der Zustandsmaschine (Verifikation V-4) — **Ausgang:** benannte Grenze; alle Stellen laufen durch dieselbe
  Funktion `wait`, deren Deckel die Mutation B an den anderen Stellen rot macht.

## 7. Closure-Notiz

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr; ein anderer Kontext hat sie nicht
gelesen.

- **Was hat funktioniert:** `ProvisioningLimits.wait` liefert `min(max(Backoff, r), 300 s)` an allen Stellen, die nach
  einem Fehler des Ziels eine Frist setzen (Lesefehler, Schreibweg, nicht lesbar nach `ACCEPTED`, Lesen nach
  abgewiesenem Entzug). Die Verifikation fand 0 HIGH und 0 MEDIUM; ihre Mutationen A bis D und X5, X7, X8 sind rot an
  Testfehlern. `make gates` und die drei Durchstich-Targets enden auf `ab81101` mit Exit 0 (Pflichtlauf nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) auf dem Stand der Verifikation).
- **Was ging anders als geplant:**
  - Der Jitter fiel erst im Review auf (F-1), nicht im Plan: `SPEC-166` verlangt ihn, die Provisionierung führt ihn
    seit `slice-041` nicht, und der Plan meldete die Lücke nur in §3. Sie hat jetzt R-43 in CO-008 und `slice-117`.
  - F-2: Die Mutationen X5, X7, X8 blieben grün, drei Weitergaben von `r` (vor dem Senden, in `readBeforeEnd` bei
    `OUTCOME_UNKNOWN` und bei `RETRYABLE`) hatten keinen Fall; behoben mit `2cc1016`, die drei sind jetzt rot.
  - F-3 und V-5: §4, §6 und die DoD führten die Frage „`r` über 300 s“ als offen, obwohl `SPEC-166` sie entscheidet;
    berichtigt, §4 hat keine Rückführung mehr.
  - V-3: §3 nannte `Doubles.kt` und `RevocationOutcomeTest.kt` nicht und `ProvisioningTest.kt` mit einem Fall statt
    fünf; nachgezogen.
  - Die Tabelle der Mutationen M1 bis M11 trägt keine Mutation an Versuchsnummer, Deckel von `backoff`,
    `visibilityWait` und `readBeforeEnd`; die Reviewer-Mutationen X1 bis X13 trafen sie alle.
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Eine Formel, die
  an mehreren Stellen gilt, führt der Plan mit einem Fall je Stelle, an der ihr Eingang weitergereicht wird; eine
  Stelle, die einen Parameter nur durchreicht, ist tragend (F-2). Und eine Abweichung, die der Plan beim Lesen der
  Spec sieht, geht mit Kennung an einen Träger, nicht als Satz in §3 (F-1). **Benannte Spec-Lücke:** die Auslegung bei
  `OUTCOME_UNKNOWN` und nicht lesbarem Istzustand (F-4), Träger `slice-108`. Es wurde nichts verkörpert, deshalb steht
  kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-106.md`, kein Zähler gesetzt:
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-2: X5, X7, X8; geschlossen)
  - `BEO-ALL/auslassung-ohne-benennung` (F-1: Jitter nur in §3 benannt; jetzt R-43 und `slice-117`)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (V-6: F-4 und F-6 ohne Träger; jetzt `slice-108` und `wave-006-adapter`)
  - `BEO-ALL/plan-tabelle-neben-dem-code` (V-3: Datei-Tabelle in §3)
  - Keine Klasse trifft: F-5 (Pflichtlauf auf dem Stand der Verifikation, gehört ihr) und F-7.
- **Folge-Slices:** [`slice-117`](../done/slice-117-jitter-im-backoff-der-provisionierung.md) (Jitter, R-43);
  [`slice-108`](../in-progress/slice-108-spec-luecken-aus-dem-review-von-slice-065.md) (Halbsatz zur Auslegung von
  `retryAfter`); die Zeile `wave-006-adapter` der [Roadmap](../in-progress/roadmap.md) (Lesen des `Retry-After` je
  Connector).
- **Carveouts:** In [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) ist R-43 neu, Träger
  `slice-117`.
- **Risiken aus §6:** alle mit Ausgang (siehe §6): zwei entfallen, drei offen mit Träger, eine benannte Grenze.
- **Drei Paarungen:** Anker: keine Regel verkörpert, kein Anker nötig. Folge-Slice: `slice-117` liegt als Datei in
  `open/`, `slice-108` und `wave-006-adapter` tragen die übrigen Punkte. Register: die Dateien oben.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine, die diesen Gegenstand treffen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

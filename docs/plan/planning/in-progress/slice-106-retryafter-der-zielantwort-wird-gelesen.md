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

- [ ] **(1)** Die nächste Frist eines wiederholten Auftrags ist `max(Backoff, retryAfter)` nach `SPEC-166`, die
      Höchstwartezeit gilt nach dem Jitter wie dort festgelegt; Fall mit `retryAfter` über und unter dem Backoff, rot
      unter Mutation.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/`, kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-provisioning` · Berechnung der nächsten Frist (Stelle suchen: Aufrufer von `PROVISIONING_BACKOFF`) | update | `retryAfter` einbeziehen |
| `open-iam-provisioning` · Tests | update | Fälle zu [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) / `SPEC-166` |

## 4. Trigger

**Start** (`next` → `in-progress`): frei.

**Rückführungen:**

- `in-progress` → `open`: Die Höchstwartezeit und `r` widersprechen sich in `SPEC-166` (Wer gewinnt, wenn `r` über 300 s
  liegt?); die Antwort legt der Architect fest.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- `r` über der Höchstwartezeit ist in `SPEC-166` nicht entschieden — **Ausgang:** bei Closure.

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

# Review-Report: slice-280, `reasonCode` eines Pseudonymisierungslaufs in Quarantäne — 2026-12-24

**Review-Art:** Design — Klarstellung der Spezifikation und Zelle M2 des Plans.

**Gegenstand:** Commit `e28d199a6` (SPEC-241 Nr. 2 c), Historie, slice-280 §3, §4 und §6).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

**Eingangs-Kontext:** [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
(Bezug des Commits, nicht erneut gelesen); SPEC-004, SPEC-235 Nr. 3, SPEC-236 Nr. 5 und Nr. 8, SPEC-241 Nr. 2,
SPEC-441 Nr. 2 e), SPEC-484; `AGENTS.md`. Die Entscheidung selbst war laut Auftrag nicht Gegenstand.

**Belege:** Alles gelesen, kein Test und kein `make`-Lauf gefahren.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R-1 | LOW | M2 prüft `PERSISTENCE_UNAVAILABLE` allein mit `UNAVAILABLE`. SPEC-441 Nr. 2 e) führt auch ein bis zur Grenze wiederholtes `CONFLICT` und `OUTCOME_UNKNOWN` dorthin. Eine Umsetzung, die diese beiden als `PSEUDONYMIZATION_UNAVAILABLE` meldet, bliebe grün. | SPEC-441 Nr. 2 e), SPEC-236 Nr. 8 | slice-280 §3, M2 (a) | ja, `make test` | Teilfall ohne Fall |
| R-2 | LOW | „keine Meldung, keine Ursache, kein Wert“ hat in M2 keine rote Mutation. | SPEC-241 Nr. 2 c) | slice-280 §3, M2, Spalte „Rote Mutation“ | ja, `make test` | Tragende Stelle ohne Fall |
| R-3 | INFO | Fällt die Datenbank beim letzten Versuch ganz aus, scheitert auch das Festschreiben der Quarantäne. Ein anderer Worker sieht danach nur die abgelaufene Lease und meldet `RECALCULATION_ATTEMPTS_EXHAUSTED`. Der Text („etwa mit dem Ablauf der Lease“) lässt das zu, sagt es aber nicht. | SPEC-004 b), e) | SPEC-241 Nr. 2 c) | nein | — |

## Wortlaut zu den Findings (vom Auftraggeber verlangt)

- **R-1:** M2 (a): „jeder Versuch scheitert mit `TransactionFailed` aus dem Tresor, je eigener Lauf mit `UNAVAILABLE`,
  mit `OUTCOME_UNKNOWN` und mit `CONFLICT` bis `TRANSACTION_MAX_ATTEMPTS`“. Zusätzliche rote Mutation: „allein
  `UNAVAILABLE` ergibt `PERSISTENCE_UNAVAILABLE`“.
- **R-2:** Zusätzliche rote Mutation: „die Meldung der Ausnahme steht im Ereignis“; die Ausnahmen der Fälle tragen dafür
  einen erkennbaren Text.
- **R-3, freigestellt:** SPEC-241 Nr. 2 c), nach dem Satz zum Ablauf der Lease: „Das gilt auch, wenn die Quarantäne im
  letzten Versuch nicht festgeschrieben werden konnte.“

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| SPEC-236 Nr. 5 und Nr. 8 | Kein Widerspruch. Nr. 5 nimmt `TransactionFailed` ausdrücklich aus, Nr. 8 verweist dafür auf SPEC-441 Nr. 2 e) |
| SPEC-441 Nr. 2 e) | Kein Widerspruch; der neue Text verweist darauf, statt die Zuordnung zu wiederholen |
| SPEC-004 | Kein Widerspruch. e) nennt den Code des Neuberechnungsauftrags; für den Lauf gilt die besondere Regel in SPEC-241, wie schon vorher. Ein eigenes Feld für den letzten Code ist nicht nötig: Der letzte Versuch setzt die Quarantäne selbst |
| SPEC-484 | Kein Widerspruch. Die Sicht des Laufs zeigt keinen `reasonCode`; er steht allein im Audit |
| SPEC-235 Nr. 3 | Ungültiger Tresoreintrag endet weiter mit `PSEUDONYMIZATION_UNAVAILABLE`, über SPEC-241 Nr. 2 b) gedeckt |
| M2, genannte Mutationen | Jede wird rot: „alles `PSEUDONYMIZATION_UNAVAILABLE`“ in (a) und (c), „erster Versuch“ in (c) und (d), „vorletzter“ in (e), „immer `RECALCULATION_ATTEMPTS_EXHAUSTED`“ in (a) bis (d) |
| M2, Teststufe | Mit gestelltem Tresor, Provider und Uhr in `make test` herstellbar |
| slice-280 §4 und §6 | Stimmen mit dem Text der Spezifikation überein; die fehlende Baufreigabe ist genannt |
| Decken-Regel | Der Text der Spezifikation und ihre Historie nennen weder ADR noch Slice |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Teilfall ohne Fall · Tragende Stelle ohne Fall

## Verdikt

**Annehmbar, nichts blockiert.** M2 trägt die Entscheidung. R-1 und R-2 gehören vor dem Start von slice-280 in die
Zelle; eine Nachschau ist nicht nötig.

# Review-Report: Urheber der Folgen und Grenzen am Vermerk (slice-618, slice-619) — 2026-12-23

**Review-Art:** Design — ADR gegen Lastenheft, Spezifikation und angenommene ADRs.

**Gegenstand:** Zweig `spec-vermerk` @ `606368710` (nicht auf `main`):
[ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) (Proposed) und ADR-Index.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h), l)
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) ·
  [ADR-0083](../plan/adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md) ·
  [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md)
- SPEC-386 Nr. 8 und 9 a) und SPEC-402 Nr. 7 im selben Commit; Report
  `2026-12-23-spec-vermerk-neuberechnung-review.md` mit drei Nachschauen
- `AGENTS.md` (Hard Rules)

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Die Folgepflicht verlangt Beiträge auch am offenen Eintrag; diese Stelle (SPEC-386 Nr. 8 e)) fehlt in `Schärft:`. | `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation | `docs/plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md` · „Beiträge je Stelle am Vermerk und am offenen Eintrag“ | nein | `Schärft:` unvollständig |

## Antworten auf die Prüffragen

1. **Lesart zu [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) Nr. 1:** vertretbar. „Daraus“ lässt sich auf
   den Anteil der einzelnen Änderung beziehen, und die ADR nennt offen, dass der Satz wörtlich strenger ist. Eine
   Auslegung durch eine angenommene ADR genügt; „Supersedes: keine“ passt. Ein Vorteil entsteht nicht: Liest ein Prozess
   ein anderes Attribut, zählt dessen Urhebermenge.
2. **Erste Grenze** (C stellt den Weg zu einer früheren Angabe von U her): vom Lastenheft getragen. Us Änderung hatte
   für sich keine Wirkung, und die auslösende Handlung ist die von C, das geprüft wird.
3. **Zweite Grenze** (Abhängigkeit vom Zeitpunkt): getragen, soweit allein gewöhnliche Änderungen zusammenwirken. Genau
   so grenzt die ADR sie ein. Für Aktivierungen gilt die strengere Zusage; sie ist Gegenstand von slice-621.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Alternativen (drei, je mit Trade-off) | geprüft, ohne Befund |
| Fitness Function: `POL-E2E-058` bis `POL-E2E-061`, `make test` | geprüft, ohne Befund |
| Re-Evaluierungs-Trigger, Bedingung je hingenommener Bedrohung | geprüft, ohne Befund |
| Referenz-Richtung und Index; die ADR nennt slice-618 und slice-619 allein in der Geschichte | geprüft, ohne Befund |
| Bestand ohne die ADR zu slice-621: kein Verweis darauf | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** `Schärft:` unvollständig

## Verdikt

**Merge-blockierend:** nein. **Vorlagereif:** ja.

**Entscheidungen des Operators mit der Annahme der ADR:**

1. Gilt die Lesart zu [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) Nr. 1?
2. Sind die beiden Grenzen hinnehmbar?

**Übergabe:** F-1 an den Architect. Der Report ersetzt keine Verifikation.

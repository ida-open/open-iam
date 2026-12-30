# Review-Report: slice-704 — Nachschau zur Abgrenzung von R6 — 2026-12-29

**Review-Art:** Plan, gezielte Nachschau zu F-1 in `2026-12-29-slice-704-plan-review-r6.md`.

**Gegenstand:** slice-704 §§1 bis 3 und slice-705 §§1 bis 4 im Diff „Gewöhnliches Entfernen und Entzug am Writer
getrennt belegen“.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 (Codex, Reviewer) · **Datum:** 2026-12-29

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), ARC-061 und `AGENTS.md` §§3 bis 6.
- SPEC-238 Nr. 1 e) und f), SPEC-440 Nr. 6 a) und b), SPEC-461 Nr. 3 a), b) und d).
- Verifikation von slice-302 V-1, Planreview zu slice-704 F-3 und die Trigger von slice-705.
- Suche nach `WriteValidations.NONE`, `WriteValidations.APPLY`, `validations = NONE`, `ObjectWriteChange`,
  `deleteRelation`, `Entzug ohne Validierung` und `PSEUDONYMIZATION_UNAVAILABLE`.

## Findings

| ID | Ausgang | Nachweis am Plan |
|---|---|---|
| F-1 | behoben | R6 fordert am Objektport `deleteRelation` mit `APPLY`. Den Entzug mit `NONE` am Writer belegt N1 (c) in slice-705 für beide Fehler samt Gegenprobe. |

Der Vergleich `ne(a, a)` bleibt am Quellobjekt nach dem geplanten Entfernen erreichbar. Der Vorrang eines fehlenden
Werts kann die beiden Fehler daher nicht verdecken. R6 verlangt einen Abruf der Formen in allen drei Fällen.
Ohne lesbare Form gilt `EVALUATION_ERROR`, bei Ausfall von `keys` gilt `PSEUDONYMIZATION_UNAVAILABLE`.
Beide Male bleibt die Beziehung bestehen. Mit lesbarer Form ist die Bedingung falsch und die Entfernung gelingt.

N1 (c) hält für dieselben Ausfälle die Ergebnisse unter `APPLY` fest. Bei `NONE` gelingt die Entfernung ohne
Validierungseintrag und ohne Abruf von `valueEqualityForms`. Damit fällt auch ein Aufruf mit anschließend ignoriertem
Fehler auf. Der bisherige Umfang von N1 einschließlich des E2E-Falls (a) bleibt erhalten.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/in-progress/` | geprüft, ohne Befund. Zielgrenze, Lieferpunkt, Zustandsraum, R6 und Satztabelle stimmen überein. |
| `docs/plan/planning/open/` | geprüft, ohne Befund. N1 (c) trägt beide Varianten. Der Start von slice-705 setzt weiterhin den Abschluss von slice-704 voraus. |
| `docs/reviews/` | geprüft, ohne Befund. Der Erstbericht enthält das ursprüngliche Finding und sein Verdikt. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. „Zelle nicht baubar“ ist mit F-1 des Erstberichts erfasst.

## Verdikt

**Merge-blockierend:** nein. F-1 ist im Plan geschlossen.

**Übergabe:** Diese Nachschau bewertet die Zuordnung der Testfälle. Der jeweilige Slice belegt sie beim Bau.
Kein Build und keine Testausführung in dieser Nachschau.

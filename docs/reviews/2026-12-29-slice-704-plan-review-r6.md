# Review-Report: slice-704 — Abgrenzung von R6 — 2026-12-29

**Review-Art:** Plan. Geprüft sind R6 vor der Korrektur und die vorgeschlagene Zuordnung der Fälle.

**Gegenstand:** slice-704 §§1 bis 3 und slice-705 §§1 bis 4, besonders N1 (c).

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

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | R6 fordert einen erfolgreichen Entzug, den der Writer im Stand von slice-704 gar nicht annehmen kann. Ein Test über die Löschung eines Objekts würde auch dann bestehen, wenn der spätere Entzug an der Validierung scheitert. | [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik), SPEC-440 Nr. 6 b), SPEC-461 Nr. 3 a) und d) | slice-704 §3 · „Entzug mit `validations = NONE` bei ausgefallenem `keys`“ | nein, Planprüfung | Zelle nicht baubar |

Die Klasse entspricht F-3 im Planreview vom 25.12.2026. Die Zuordnung umfasst beide Fehler und beide Schreibwege.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/` | geprüft, ohne Befund. Das gewöhnliche Entfernen über den Objektport bleibt geprüft. Die Ausnahme für einen Entzug ist auf die in SPEC-461 Nr. 3 d) genannten Wege beschränkt. |
| `blf/ports/blf-api/` | geprüft, ohne Befund. `ObjectWriteChange` umfasst `Create` und `Update`. |
| `blf/core/blf-engine/` | geprüft, ohne Befund. `EngineObjectWriter.open` verlangt `APPLY`. `ArchivedObjectDeletion` entfernt Beziehungen beim Löschen eines Objekts nach Nr. 3 a). `ObjectComponent.deleteRelation` validiert die Quelle vor dem Schreiben. |
| `docs/plan/planning/open/` | geprüft, ohne Befund. slice-705 führt die Entfernung im Writer und die Ausnahme an N1 ein. Sein Start setzt die Closure von slice-704 voraus. Den fachlichen Anlass belegen slice-508 und slice-509. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zelle nicht baubar.

## Verdikt

**Merge-blockierend:** ja für die ursprüngliche R6. Die vorgeschlagene Korrektur deckt die Festlegung mit folgender
Aufteilung ab. Die eingearbeitete Planfassung und die Tests sind noch offen.

| Prüfpunkt | slice-704 R6 am Objektport | slice-705 N1 (c) am Writer |
|---|---|---|
| Weg | `deleteRelation` mit `APPLY` | `LEADING_MODULE`, ausschließlich Entfernen mit `NONE` |
| Schlüsseldienst ausgefallen | `PSEUDONYMIZATION_UNAVAILABLE`, Beziehung bleibt | Beziehung entfernt |
| Kein gemeinsamer lesbarer Schlüssel | `EVALUATION_ERROR`, Beziehung bleibt | Beziehung entfernt |
| Gegenprobe | Mit lesbaren Formen und zulässigem Vergleich gelingt die Entfernung. | Mit `APPLY` erreicht die Validierung denselben Vergleich. |
| Beobachtbarkeit | Der Vergleich erreicht die Formenquelle auch am geplanten Stand. | Kein Abruf der Formen und kein Validierungseintrag in `evaluations`, auch eine ausgeführte und anschließend ignorierte Prüfung fällt auf. |

**Übergabe:** Bei fehlendem Vergleichswert greift SPEC-238 Nr. 1 e) vor dem Fehler. Ein Pfad, der allein über die
entfernte Beziehung zum Vergleichswert führt, trägt diese Fälle deshalb nicht. N1 (a), (b), die bisherige Abdeckung
und die Prüfungen je Teststufe bleiben bestehen. Die getrennte Freigabe für den Bau von slice-705 bleibt offen.

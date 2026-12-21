# Review-Report: slice-308 · gezielte Nachschau — 2026-12-21

**Review-Art:** Code, gezielte Nachschau der fünf Befunde des ursprünglichen Reviews.

**Gegenstand:** `43a88e2c2..599612565`, Prüfstand `599612565c05086700968e2e2e8ca3377ede21a3`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** Codex · **Datum:** 2026-12-21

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

- [Ursprünglicher Code-Review](2026-12-21-slice-308-code-review.md) auf `43a88e2c2`, slice-308 §§2–5.
- SPEC-253 Nr. 2, SPEC-386 Nr. 4 a), SPEC-457 Nr. 5 e), SPEC-460 Nr. 3–6 und 10,
  [ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md).
- Tatsächlich beobachtete reguläre `make test`-Berichte beider JDKs, Doku-/SOLID-Ausgang des Implementers.

## Befunde der gezielten Nachschau

| Befund | Ausgang | Tatsächlicher Abgleich |
|---|---|---|
| F-1 | geschlossen | `EvaluatorPositionObservationTest` nennt DATE, DATETIME, ENUM und die drei portablen Listentypen mit unabhängig erwarteten Werten und leeren Positionsmengen. Der zweite Literaltest bindet die fünf intern typisierten Listenelementtypen in `size`/`isEmpty` mit ihren beobachtbaren Werten und leeren Positionen an den regulären Beobachtungspfad. Der vollständige Funktionssatz bleibt erhalten. |
| F-2 | geschlossen | `MutationConditionReaderTest` beobachtet bestimmte interne BOOLEAN-Sammlung, leere und fehlende Werte und ein Datumsergebnis. Der reguläre offene Restwertfall hält die Elementtypbindung und vergleicht tatsächliche gleiche und verschiedene Restformen. Die portable Textliste aus dem Literal und die gelesene portable Form ergeben denselben `Fixed`-Wert. Der normale offene Datumsausdruck bleibt als Restwert gebunden. |
| F-3 | geschlossen | `RulePackageReaderTest` liest das gültige CamelCase-Ziel `displayName` am normalen `SetCalculated`-Effekt und prüft beim ungültigen Ziel den genauen Pfad `$.rules[0].effect.attributeId`. Die bestehenden Regel-/Prozess-Kennungsfälle gelten unverändert. |
| F-4 | geschlossen | Der KDoc-Text in `ExpressionValues.kt` ist wortgleich umgebrochen, keine geänderte Produktsemantik, die neuen Zeilen halten 120 Zeichen. |
| F-5 | geschlossen | `RuleCheckerTest` nimmt beide gemischten numerischen Argumentreihen von `in` an. `EvaluatorTest` beobachtet je Reihe den gleichen und einen verschiedenen Zahlenwert am regulären Auswerter. Die bisherigen `containsItem`-Orakel und die Policy-`in`-Orakel bleiben erhalten. |

## Beobachtete Laufbelege

Der Reviewer hat die aktuellen JUnit-XML-Berichte für `test` und `testJdk25` gelesen. Die fünf betroffenen
Klassen melden je JDK die folgenden Fälle ohne Fehler, Fehlschläge oder Auslassungen.

| Testklasse | Fälle je JDK |
|---|---:|
| `EvaluatorPositionObservationTest` | 6 |
| `EvaluatorTest` | 22 |
| `MutationConditionReaderTest` | 17 |
| `RuleCheckerTest` | 22 |
| `RulePackageReaderTest` | 16 |

Das tatsächliche Protokoll des Implementer-Laufs meldet `BUILD SUCCESSFUL`. Der Originalbericht ist im
Korrekturcommit bytegleich übernommen. Die `make test`-Sensorbindung ist im Index und in der Beschreibung
nachgezogen. Produktionsquellen enthalten seit dem ursprünglichen Review ausschließlich die KDoc-Korrektur.
Der Reviewer hat keinen eigenen schweren Lauf ausgeführt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Geänderte reguläre Positions-, Restwert-, Typ- und Parser-Orakel | geprüft, ohne neuen Befund |
| Geänderter Produktquelltext von `ExpressionValues.kt` | geprüft, ohne semantisches Delta |
| Geänderte Sensorbindung und §3 des Slice-Plans | geprüft, ohne neuen Befund |

## Summary

| Kategorie | Anzahl neuer Befunde |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

Alle fünf ursprünglichen Befunde sind geschlossen. Keine weiteren fachlichen Befunde im geprüften Delta.
Die tatsächliche Abnahme der gesamten DoD, der kombinierten Readerform mit 289 und der
regulären E2E-Fälle bleibt Verifier-Aufgabe.

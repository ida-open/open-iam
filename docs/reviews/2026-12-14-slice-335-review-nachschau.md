# Review-Report: slice-335 — Nachschau — 2026-12-14

**Review-Art:** Code-Review, gezielte unabhängige Nachschau.

**Gegenstand:** slice-335, Korrekturdiff `ecb43633f..84d0dc350`, F-1 bis F-6 des Erstberichts.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-14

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

- Erstbericht zu `ecb43633f`, Korrekturdiff `ecb43633f..84d0dc350`, Plan slice-335 §§1–3 und AGENTS.md §§3–6.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) Boundary,
  [LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 1–3 und 5,
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf); `SPEC-004` h) und i),
  `SPEC-300`
  Nr. 4, `SPEC-386` Nr. 4 e), 8 e) und 9 a), `SPEC-440` Nr. 2 a) und g), `SPEC-441` Nr. 2 e),
`SPEC-445`, `SPEC-486`, `SPEC-542` Anm. 10;
  [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- Statischer Abgleich der Git-Objekte, `git diff --check` ohne Befund. Der Implementer berichtet bestandene Unit-Fälle
  auf beiden JDKs. Die gezielten Mutationsläufe gehören zum Implementer-Nachweis.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | INFO | Die zusätzlichen direkten Helper-Eingaben setzen `display_name` als bestimmten oder unbestimmten Vorwert bei Objektversion 1. Sie prüfen den lokalen Vergleich, während Version 1 im regulären Anlegepfad kein berechnetes Attribut per Command trägt und jedes spätere Schreiben die Version erhöht. | `SPEC-440` Nr. 2 a) und g), `SPEC-386` Nr. 9 a) | `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/InitialCalculationProofTest.kt` · „Die Anlage belegt die erste Bestimmung eines fehlenden oder unbestimmten Werts“ und `val alreadySet = stored.copy` | nein — Einordnung des Aufbaus durch Quellenabgleich | Synthetischer Zustand im Helper-Fall |

## Nachschau der Befunde

| Befund | Ausgang | Beleg im Korrekturdiff |
|---|---|---|
| F-1 | geschlossen | `assertProofUnavailable` prüft `ErrorCode.POLICY_UNAVAILABLE` in jedem ablehnenden Fall einschließlich des portablen Vermerks. Der Übergang auf `EVALUATION_ERROR` führt damit zum Fehlschlag des Tests. `prepare(before)` bindet die Eingabeversion und bildet den berechneten Kandidaten mit der Folgeversion. Der Spätversionsfall behält die Versionsnummer der Anlage im Auftrag. |
| F-2 | geschlossen | Die Testdaten leiten vier und fünf aufeinanderfolgende Konflikte aus dem unabhängigen Wert `transactionLimit = 5` nach `SPEC-445` ab. Beim Produktionswert vier scheitert der Erfolgsfall. Bei sechs erreicht der Erschöpfungsfall die erfolgreiche sechste Ausführung und scheitert an seinem Fehlerorakel. |
| F-3 | geschlossen | Mandant B erhält eine andere Objekt- und Ereigniskennung. Der Typ-Lookup verwendet den Mandanten des Aufrufs und der gespeicherten Zeile. Nach dem Ausfall bleiben die Zeilen von Mandant A offen, und die Zeile von Mandant B bindet seinen Auftrag. |
| F-4 | geschlossen | Fallname und Assertion beschreiben die Abweisung bei einem Vermerk am Eingang oder Ergebnis. Die Tags der anderen Erstbestimmungsfälle schreiben ihnen keine Vereinigung der Urheber mehr zu. |
| F-5 | geschlossen | Die beiden weitergehenden Lastenheft-Tags entfallen aus den Fällen und aus der Matrix. Die technischen Tags zum Auftragsschlüssel und Nachholen bleiben an den beobachteten Folgen. |
| F-6 | geschlossen | `anzeige` liest den geänderten Vornamen, `suche` liest nur den Nachnamen. Das explizite Soll führt bei beiden Anlagen die beiden Stände und bei der Änderung allein `anzeige`. Ein zusätzlicher Suchauftrag macht Mengen- und Größenvergleich rot. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine/src/test/` | Geprüft, F-1 bis F-6 geschlossen. N-1 bezeichnet die Grenze des direkten Helper-Aufbaus. |
| `docs/plan/planning/` | Geprüft, ohne Befund zur Abgrenzung von Mutationsäquivalenz und E2E-Auslösern. |
| `docs/developer/` | Geprüft, ohne Befund. Die Matrix bildet die entfernten Tags ab. |
| `docs/reviews/`, `stempel/` | Geprüft, ohne Befund aus dem Diff. Die Laufherkunft bleibt Teil der Verifikation. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Synthetischer Zustand im Helper-Fall.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-6 sind am Korrekturdiff fachlich geschlossen.

**Übergabe:** Der Nachschau-Bericht geht an den Implementer und den Verifier.

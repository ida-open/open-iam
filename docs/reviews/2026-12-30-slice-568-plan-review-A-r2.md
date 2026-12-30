# Review-Report: slice-568 — Nachschau Teilstart A — 2026-12-30

**Review-Art:** Plan, Nachschau zu F-1 und angrenzenden Stellen von RC-2.

**Gegenstand:** slice-568 §3 A und zugehörige Satztabelle. Eigene Wegwerfkopie aus
`git archive` von `main` bei `dd7a404b7`, korrigierter Entwurf mit `git apply` übernommen.
SHA-256 des Diffs `22f1ae56cebf8976444eed3eb00bfde6e87f9ee7072eb054e8696d94fdf5fb3d`.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 (Codex, Reviewer) · **Datum:** 2026-12-30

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

- Erster Planreview zum Teilstart A von slice-568, F-1, MEDIUM, „Tragende Stelle ohne Fall“.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  SPEC-386 Nr. 9 a) (2) und (3), SPEC-388 Nr. 1 a),
  ARC-003, ARC-085,
  [ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) Nr. 2,
  slice-625, slice-627, slice-628 und `AGENTS.md` §§3 und 6.
- Abgleich des geänderten Aufbaus mit `PortableRecalculationBlock`, `RecalculationBlockJob`,
  `RecalculationBlockInput`, `CauseSet.equals`, `BlockBaselineWorld` und `RecalculationRightCheck`.

---

## Findings

| ID | Kategorie im ersten Lauf | Ausgang | Beleg |
|---|---|---|---|
| F-1 | MEDIUM | geschlossen | RC-2b verlangt zwei gespeicherte Aufträge mit verschiedenen Urhebermengen und einen dritten Auftrag für die Prüfung. Der Vergleich mit dem vorgegebenen Vermerk vor dem ersten Lauf und nach jeder Abweisung erkennt den Verlust einer Zuordnung, vertauschte Urheber bei gleicher Gesamtmenge und das Kippen von `rewritten`. |

Keine neuen Befunde im geprüften Ausschnitt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/open/` | Geprüft, ohne Befund. RC-2b grenzt die künftigen Beiträge mit `revision` und `rejected` ausdrücklich aus. Speicherung, Eintragen und Ablösen bleiben bei 625, 627 und 628. |
| `blf/ports/blf-api/` | Geprüft, ohne Befund. Das Datenmodell hält beide Zuordnungen in `jobs`, die gemeinsame Menge in `causes` und die Eingabe in `inputs`. Die Gleichheit umfasst auch die einzelnen Urhebermengen. |
| `blf/testing/blf-testing/` | Geprüft, ohne Befund. `seedBlock` nimmt die beiden Aufträge und beide Varianten der Eingabe an. `block()` liest den Stand in einer eigenen Transaktion. |
| `blf/core/blf-engine/` | Geprüft, ohne Befund. Bei von `baseline` abweichendem Ergebnis erreicht `checkBlocked` für beide Werte von `rewritten` den Guard. Der erlaubte Folgelauf zum Beenden in RC-2d benutzt die vollständig neu geschriebene Eingabe. |

## Summary

| Kategorie | Anzahl offener Befunde |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen Klassen.

## Verdikt

**Merge-blockierend:** nein. F-1 ist im korrigierten Plan geschlossen.

**Übergabe:** Zurück an die Planung zum erneuten Pfadabgleich nach §4. Die Nachschau umfasst
keinen Testlauf und keine Verifikation.

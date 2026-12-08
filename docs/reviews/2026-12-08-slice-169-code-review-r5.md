# Review-Report: slice-169 — 2026-12-08 — R5

**Review-Art:** Code-Nachschau des Mutantenkatalogs.
**Gegenstand:** `slice-169`, Diff `8594fc73..33ee8187`.
**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-08.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v7.0.0` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v7.0.0` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- [Erstbericht](2026-12-08-slice-169-code-review.md) und
  [R4](2026-12-08-slice-169-code-review-r4.md).
- `SPEC-236` Nr. 5 c), `SPEC-440` Nr. 2 b) und c), `AGENTS.md` §§3–6.
- XML von `ObjectPortViolationTest` aus dem JDK-21-Lauf des integrierten Stands `3590e0a9`.

## Findings

Keine neuen Findings.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `CMD_UPDATE_NO_VERSION_BUMP`, `CMD_UPDATE_BUMPS_BY_TWO` | `OCP-SC-17` wechselt das gewöhnliche Attribut bei fortgeführten Pseudonymen. Die Version steigt genau um eins. Beide Mutanten verletzen diesen Schritt. Die erwarteten sieben früheren Fälle bleiben erhalten, hinzu kommt je `OCP-SC-17`. |
| `CMD_UPDATE_NULL_KEEPS_VALUE` | `OCP-SC-17` sendet für beide pseudonymisierten Attribute `null` und verlangt anschließend nur das gewöhnliche Attribut. Der Mutant lässt die Werte stehen. Die beobachtete Menge ist `OCP-SC-03` und `OCP-SC-17`. |
| `CMD_UPDATE_DROPS_UNNAMED` | `OCP-SC-17` vergleicht bei der ersten Änderung beide unverändert fortgeführten Pseudonyme. Der Mutant löscht sie. Die beobachtete Menge ist `OCP-SC-03`, `OCP-SC-04`, `OCP-SC-05` und `OCP-SC-17`. |

Der Abgleich der XML-Mengen vor und nach der Korrektur mit den jeweiligen Katalogzeilen war exakt.
Der Diff ändert die Erwartungsmengen, und die fachlichen Orakel und Gegenadapter bleiben wirksam.

`git diff --check` endete für den Katalog-Diff ohne Befund. Diese Nachschau liest den vorhandenen JDK-21-Bericht.
Der Gate-Lauf auf dem endgültigen Stand folgt separat.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein.

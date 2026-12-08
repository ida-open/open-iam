# Review-Report: slice-173 — 2026-12-08 — R5

**Review-Art:** Code-Nachschau des Mutantenkatalogs.
**Gegenstand:** `slice-173`, Diff `d35700a1..87cef514`.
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

- [Erstbericht](2026-12-08-slice-173-code-review.md) und
  [R4](2026-12-08-slice-173-code-review-r4.md).
- `SPEC-357` Nr. 2 und 3, `AGENTS.md` §§3–6.
- XML von `DrivingViolationTest` aus dem JDK-21-Lauf des integrierten Stands `3590e0a9`.

## Findings

Keine neuen Findings.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `OB_INVALID_APPLIED` | Die fremde Kennung erzwingt die Abweisung der gesamten Übergabe. `expectInvalid` liest den übernommenen Stand vor und nach dem Aufruf nach `bindingId` sortiert. Der Mutant schreibt trotzdem die Eingabeliste. |
| `OB_INVALID_NOT_RECORDED` | Derselbe Fehler verlangt genau ein weiteres Ereignis `REJECTED` im Aufrufmandanten. Der Mutant lässt es aus. |
| Beide Katalogzeilen | Die beobachtete Menge ist je `OBP-SC-03`, `OBP-SC-04`, `OBP-SC-05`, `OBP-SC-06` und `OBP-SC-11`. |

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

# Review-Report: slice-169 — 2026-12-08 — R3

**Review-Art:** Code-Nachschau.
**Gegenstand:** `slice-169`, Diff `6a1e5972..f2a37165`.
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
  [R2](2026-12-08-slice-169-code-review-r2.md).
- `slice-169` §§1 und 3, `SPEC-236` Nr. 3 und 8 h), `SPEC-244`, `SPEC-304` Nr. 1.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und `AGENTS.md` §§3–6.

## Findings

Keine neuen Findings.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 · vorbereiteter Mandant | `PKP-CT-05` verwendet B. Sein bisheriger MAC-Schlüssel ruht vor der Längenprobe. Beide Einführungen haben fortschreitende Zeitpunkte und die Probe endet vor der Vernichtung seiner Schlüssel. |
| F-1 · Längenrand | Die Probe verlangt die Abweisung durch `activeKeyId` für den 127-Bit-Schlüssel auch bei abgewiesener Einführung. Der 128-Bit-Schlüssel liefert seine Kennung. `ACTIVE_KEY_IGNORES_SIZE` umgeht im Speicher-Double allein den Längenfilter und betrifft damit den negativen Rand. |

F-2 bleibt ein Hinweis aus dem Erstbericht. Beim späteren Testkit-Ausbau in `slice-225` lässt sich ein noch
vorhandenes Token ohne neuen Klartext gesondert vom Wiederverwenden mit neuem Klartext prüfen.

`git diff --check 6bd4da75 f2a37165` endete ohne Befund. Diese Nachschau startete keine Build- oder Testläufe.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 ist hinsichtlich der beanstandeten Stellen behoben.

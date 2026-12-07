# Review-Report: slice-180, Spezifikation G-8 und G-9, Nachschau — 2026-12-07

**Review-Art:** Spec. Nachschau zu F-1.

**Gegenstand:** `slice-180`, Stand `a140beebc03169401eda950238ff3f71acf8f106`, Basis `eb7d38fe`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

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

- `slice-180` §1 und F-1 der Erstprüfung.
- [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 4 e) (3).
- [SPEC-411](../../spec/specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter).

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 | Erledigt. `pendingDeletions` benennt die vorzeichenlose Byteordnung der `objectId` beim Gleichstand von `deletedAt` direkt. Der Eintrag ohne Objektkennung steht weiterhin zuerst, und `limit` begrenzt das Präfix. Der Diff enthält genau diese Stelle. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 ist erledigt.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Nachschau war statisch.

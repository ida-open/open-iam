# Review-Report: slice-216, Spezifikation G-4 und G-5 — 2026-12-07

**Review-Art:** Spec. Begrenzte Prüfung der Prüfreihenfolgen.

**Gegenstand:** `588886041ccb7741b12997c44d6853634d5c7e5d`, Basis `18081a85`.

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

- Architect-Übergabe zu `slice-216`, Fragen 4 und 5.
- [SPEC-239](../../spec/specification.md#spec-239--rückführung) Nr. 3 und 4,
  [SPEC-236](../../spec/specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor) Nr. 5.
- [SPEC-346](../../spec/specification.md#spec-346--zuordnung-der-principals) Nr. 3 und
  [SPEC-300](../../spec/specification.md#spec-300--mandantenkontext-und-isolation) Nr. 3.

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| G-167-4 | `execute` erreicht die tatsächliche Auflösung durch Provider und Tresor nach Berechtigung und Leserecht, `requestedBy`, Zustand und Freigabefrist. Der Fehler bei dieser Auflösung folgt der vorhandenen Ausfallregel aus `SPEC-236`. Ein vorhandener Ablehnungsgrund wie ein fehlender Tresoreintrag behält seine Fehlerform. |
| G-217-1 | Die Suche nach a) geht Nr. 3 b) weiter voraus. Auch eine Identitätsangabe ohne gefundene Zuordnung ergibt den bestehenden Mismatch. Bei gefundener Zeile wird ein Widerspruch vor der fehlenden oder inaktiven Identität der Zuordnung geprüft. Die Schrittfolge ändert weder den vorgelagerten Kontext noch die Suche nach a) oder deren Fehler. |
| Lieferumfang | Der Commit präzisiert zwei Stellen in der Spezifikation. Die übrigen Produktentscheidungen und der geplante Zuschnitt sind kein Teil dieses Diffs. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. Beide Präzisierungen übernehmen den Vorrang aus den bestehenden Fachregeln.

**Übergabe:** Lokal an den Architect per Review-Report. Die Prüfung war statisch.

# Review-Report: slice-187, Spezifikation G-185-1, Nachschau — 2026-12-07

**Review-Art:** Spec. Nachschau zu F-1 und F-2.

**Gegenstand:** `b09b039dd88e97b4baea072b7855b47784d775be`, Basis `ba41baa4`.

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

- F-1 und F-2 der Erstprüfung zu `slice-187` G-185-1.
- [SPEC-300](../../spec/specification.md#spec-300--mandantenkontext-und-isolation) Nr. 2 e).
- [SPEC-482](../../spec/specification.md#spec-482--ports-der-prüfung-und-aufbewahrung-des-audits) Nr. 9.

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 | Erledigt. `ART-SC-01` ordnet den Commit-Zeitpunkt den Fristen beider Vorgänge zu. Der Positionsnachweis steht im Satz zur Entfernung. Das entspricht dem bereits archivierten, abgelaufenen Glied hinter der Aufbewahrungsgrenze. |
| F-2 | Erledigt. `IRP-SC-02` nennt den Aufruf am Fensterende als Auslöser des Sammelereignisses und der folgenden Einzelabweisung. Der Teil-Vermerk wahrt die Grenze zur Hintergrundarbeit. |
| Umfang | Die beiden Textstellen sind die einzigen Änderungen gegenüber der Erstprüfung. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 und F-2 sind erledigt.

**Übergabe:** Lokal an den Architect per Review-Report. Die Nachschau war statisch.

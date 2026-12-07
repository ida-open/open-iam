# Review-Report: slice-193, Spezifikation G-163-2, Nachschau — 2026-12-07

**Review-Art:** Spec. Nachschau zum Starttrigger von `slice-215`.

**Gegenstand:** `slice-193`, Teilentscheidung G-163-2, Stand `8c314d7defebabf77d95dd7873798ebb8b9c1d61`.
Basis `5f8c70b0`.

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

- F-1 der Erstprüfung sowie `slice-215` §1 und §4.
- [SPEC-087](../../spec/specification.md#spec-087--asynchronität-fehler-und-recovery) und
  [SPEC-500](../../spec/specification.md#spec-500--vertragsfälle-weiterer-driven-ports).

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 | Erledigt. `SPEC-087` ordnet die Ausfallaufrufe der Fälle LKP, DLA, DMA, AKP, PKP, SPV und PRC anhand der tatsächlichen Aufrufe zu. Die Tabelle umfasst beide Archivoperationen, beide Audit-Schlüsseloperationen für Mandant und Installation und beide Aufrufe an die ausgefallene Prozess-Engine. Im gemischten Fall wirkt die Einstufung für den bezeichneten Aufruf. Das fachliche Orakel für fremde Schlüssel oder unbekannte Referenzen bleibt maßgeblich. |
| Starttrigger und Grenze | `slice-215` §4 verweist auf die betroffenen Ausfallaufrufe aus §1 und verlangt weiterhin Veröffentlichung auf `main`, abgeschlossenes `slice-192` und freie Arbeitsdateien. `SPEC-382` und die getrennten Transaktions- und Laufzeitpfade bleiben im Diff unberührt. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 ist erledigt. Die fachliche Voraussetzung von `slice-215` ist damit bestimmt.
Der tatsächliche Start folgt den verbleibenden Bedingungen in §4.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Nachschau war statisch.

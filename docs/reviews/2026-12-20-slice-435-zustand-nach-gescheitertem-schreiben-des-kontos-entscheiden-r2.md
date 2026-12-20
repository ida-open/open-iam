# Review-Report: slice-435-zustand-nach-gescheitertem-schreiben-des-kontos-entscheiden — 2026-12-20

**Review-Art:** Code, Nachschau zu F-1 bis F-3 des ersten Berichts.

**Gegenstand:** slice-435-zustand-nach-gescheitertem-schreiben-des-kontos-entscheiden.
Basis auf dem Hauptzweig `f80f31f2d`. Nachschau an OrderProcessor, OrderTransitionConflictTest,
FehlerwegeKontoTest, KontoEigentumTest und den Laufbelegen in §7 des Slice-Plans.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-20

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

- Erster Bericht desselben Slice, F-1 bis F-3, sowie Slice-Plan §3 und §7.
- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), SPEC-441 Nr. 2 d) und e), SPEC-445,
  SPEC-253 Nr. 10 c), SPEC-119 Nr. 3 und AGENTS.md §§3–6.

## Findings

Keine offenen Findings aus der Nachschau.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 · Transaktionskonflikt | Behoben. VERIFIED und Folgezustand wiederholen bei CONFLICT dieselbe lokale Transaktion mit demselben bereits berechneten Auftrag. Im Konfliktfall bleiben Zielaufrufe und Zähler außerhalb dieser Schleife. OrderTransitionConflictTest prüft beide Stellen mit einem einmaligen Konflikt und bei ausgeschöpftem Budget einschließlich Fehlercode, Zahl der Ausführungen und dauerhaftem Auftragszustand. |
| F-2 · Ausfallmeldung | Behoben. Bei UNAVAILABLE und bestätigtem Rollback wird der Folgezustand gespeichert. Der Port meldet danach PERSISTENCE_UNAVAILABLE. FehlerwegeKontoTest prüft den Fehler am Worker, RECONCILING, die Zähler sowie den späteren Abschluss ohne weiteres Zielschreiben. OUTCOME_UNKNOWN verlässt den Versuch direkt. |
| F-3 · Fallbeschreibung | Behoben. Der Name des ACCOUNT_REPLACED-Falls nennt die unveränderten Kontodaten und den Wechsel des Auftrags nach RECONCILING. Die Assertions in KontoEigentumTest prüfen beides. |

§7 hält die beobachteten Abweichungen für beide Schreibstellen und für den verlorenen Fehlercode auf JDK 21 und 25 fest.
Für den geprüften Implementierungsstand meldet die Übergabe `make gates` grün. Die Nachschau erfolgte statisch.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** Freigabe zur unabhängigen Verifikation.

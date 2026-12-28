# Review-Report: slice-615 — 2026-12-27

**Review-Art:** Nachschau

**Gegenstand:** slice-615, `74a6f8c24..1ebccb01d`

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 · **Datum:** 2026-12-27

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

[Erstbericht](2026-12-27-slice-615.md) F-1 und F-2, slice-615 §3 S1 und S2,
[Spezifikation](../../spec/specification.md) `SPEC-238` Nr. 1 a) und f) und
[ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) Nr. 1 und 2.

## Findings

| ID | Ergebnis | Beleg |
|---|---|---|
| F-1 | behoben | `ProtectedCalculationTest.kt` · `run(7, bytes, 400_000)` und `run(7, bytes, 400_001)` |
| F-2 | behoben | `ProtectedCalculationTest.kt` · `if (!forUpdate) preparationTx = tx` und `assertSame(preparationTx ?: tx, transaction)` |

## Negativbefunde

**F-1 · Zeit im Vergleich.** In `Evaluator.kt` zählen `and`, der Vergleich, die beiden Attributausdrücke und
die beiden Lesezugriffe je einen Schritt. Vor dem Lesen der Formen sind 600 000 ns verbraucht. Die beiden
Lesungen rücken die Uhr jeweils um 9 000 000 ns vor, während die Messung ruht. Das zweite Argument von `and`
verbraucht weitere 400 000 bzw. 400 001 ns. Die Summe erreicht genau 1 ms bzw. überschreitet die Grenze um 1 ns.
Verwirft der Wiederanlauf die bisherige Zeit, liefert auch der zweite Ausdruck einen Wert und die Fehlerprobe
schlägt fehl. Die getrennten Schritt- und Bytegrenzen liegen bei sieben Schritten und der Summe beider Formlängen.

**F-2 · Sicht der Neuberechnung.** `RecalculationRunner.prepare` liest das Objekt mit `forUpdate = false` und
reicht dieselbe Transaktion in `RecalculationPreparation.prepare` weiter. Das Testdoppel merkt sich die Transaktion
am Objektzugriff. Die Quelle vergleicht sie beim Öffnen der Sicht nach Identität. Eine zweite Transaktion im selben
Mandanten verletzt diese Prüfung. In der Vorschau prüft die Quelle die Identität gegen das direkt übergebene `tx`.

Beide Befunde betreffen die Testabdeckung in `blf-engine`. Die statische Nachschau umfasst die beiden Korrekturen
und die zugehörigen Aufrufwege. Der Implementer meldet für jede gezielte Gegenprobe einen Fehlschlag auf JDK 21
und JDK 25 sowie erfolgreiche Läufe von `make test` und `make gates` am korrigierten Stand. Die Nachschau hat diese
Läufe nicht wiederholt.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen Klassen

## Verdikt

**Merge-blockierend:** nein. F-1 und F-2 sind geschlossen.

**Übergabe:** Verifier für die Prüfung der Lieferpunkte und der Laufbelege.

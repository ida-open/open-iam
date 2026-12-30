# Review-Report: slice-787 — Nachverifikation — 2026-12-30

**Review-Art:** Gezielte Nachverifikation von V-1 zu O19.

**Gegenstand:** Basis `5a043f04a` auf `main` und die Änderungen aus §3 auf dem Zweig `slice-787` bis
„JVM-Sollformen und Laufbelege für die korrigierten Vergleiche nachziehen“. Der Quellstand der Verifikation
ist unverändert.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- Slice-787 §§2 und 3, SPEC-238 Nr. 1 c), SPEC-457 Nr. 5 a) und Befund V-1 der Verifikation.
- `AGENTS.md` §§3 und 6, `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für
  DoD-Testbehauptungen.
- Ergänzung des Implementers, je Operation Patch, Protokoll und JUnit-Bericht sowie die beiden regulären
  JUnit-Berichte von `ProcessOriginalPseudonymTest`.

## Findings

Keine neuen Befunde. V-1 ist geschlossen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Aufbau | Beide Patches passen einzeln auf den geprüften Stand. In `Evaluator.evaluatedCall` wird nur bei der jeweils genannten Operation das ausgerechnete Argument im Modus `TOKENIZED` als fehlend behandelt. Der weitere Unterschied zum Quellstand ist der Klassenfilter der Wegwerfkopie. Der Test bleibt unverändert. |
| `exists` | `787-O19-exists.xml` nennt den Operator `exists` an `ProcessOriginalPseudonymTest.kt` Zeile 164. Der Schritt bleibt in `RUNNING`, erwartet ist `COMPLETED`. |
| `isNull` | `787-O19-isNull.xml` nennt an derselben Stelle `isNull`. Die vorangehenden Prüfungen einschließlich `exists` sind durchlaufen. Wieder steht `RUNNING` anstelle von `COMPLETED`. |
| Kontrollen | Jeder gefilterte Lauf von `make test` endet mit Exit 2 und genau einem fehlgeschlagenen Fall unter zehn ausgeführten Fällen. Die regulären XML-Berichte für JDK 21 und 25 stimmen jeweils bytegenau mit den übergebenen Grünkontrollen überein. Alle zehn Fälle bestehen auf beiden JDKs. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein. Die getrennten Proben belegen den zweiten Bruch von O19. Die beiden Lieferpunkte
und die für diesen Einzelstand fälligen Sensorbelege sind damit bestätigt.

**Übergabe:** An die Closure. Der gemeinsame Fall R3/O6 und die Zusammenführung nach §4 bleiben beim später
integrierenden Slice. Die Abschlussläufe auf dem Stand für `main` bleiben der Closure vorbehalten.

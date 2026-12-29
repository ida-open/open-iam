# Review-Report: slice-704 — Nachschau — 2026-12-29

**Review-Art:** Gezielte unabhängige Nachschau zu F-1 bis F-3 aus dem [Erstbericht](2026-12-29-slice-704.md)

**Gegenstand:** Zuordnung der drei Testfälle in slice-704 und ihre Abbildung in der erzeugten Matrix.
Geprüfter Baum `83fe715c6ab64f0b9879da4ab6fe63571e263500`.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 (Codex, Reviewer) · **Datum:** 2026-12-29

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

- Erstbericht, Nacharbeit des Implementers, `AGENTS.md` §§3.7 und 3.8 und die Testkörper von R3, R5 und
  dem Durchstich zum Schlüsselwechsel.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) und
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 f), 3 c) und 5.
- Abgleich des Erstberichts zu SPEC-235 Nr. 5, SPEC-238 Nr. 1 und SPEC-461 Nr. 3 mit den sieben Zeilen in
  `build/spec-abdeckung/faelle.tsv`, der Matrix und den Testprotokollen.

## Findings

| ID | Ausgang | Nachweis |
|---|---|---|
| F-1 | behoben | R3 in `ProtectedValidationTest.kt` nennt zwei Objekte mit stabilen Formen ohne gemeinsamen lesbaren Schlüssel. Der Fall prüft den Auswertungsfehler, die Geheimhaltung und den unveränderten Bestand. Selbstvergleich und gemischte Arten bleiben dem Folgefall zugeordnet. |
| F-2 | behoben | `ValidierungDurchstichTest.kt` trägt die Anforderung zum Schlüsselwechsel als Boundary. Die Fallliste weist die Gleichheit in Validierungen vor und nach dem Wechsel aus. Der Fall zeigt auch den Fehler bei Verlust des gemeinsamen Schlüssels. Die vollständige Abnahme von PSEUDO-E2E-014 bleibt bei slice-636. |
| F-3 | behoben | R5 in `ProtectedValidationTest.kt` weist bei fehlendem Zielwert die Änderung ab. Auch bei Ausfall der Formenquelle bleibt die Zahl geöffneter Sichten null. Der Fall zählt nur für SPEC-238 Nr. 1 e), f) und SPEC-461 Nr. 3 b). Die Zuordnung zu SPEC-235 Nr. 5 entfällt. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine/src/test` | geprüft, ohne Befund. Außerhalb der Tags ist die Datei bytegleich. Die XML-Berichte für JDK 21 und 25 zeigen je elf bestandene Fälle einschließlich R3 und R5. |
| `referenzanwendung/src/durchstich` | geprüft, ohne Befund. Außerhalb der Tags ist die Datei bytegleich. Die Fallliste bewertet die Ausführung der E2E-Fälle nicht. |
| `docs/developer` | geprüft, ohne Befund. Die Matrix zählt zwei E2E-Fälle zur Boundary der Pseudonymisierung und 29 Unit-Fälle zu SPEC-235. Beide Änderungen stimmen mit der Fallliste überein. |
| `stempel` | geprüft, ohne Befund. Der mit `make gates` belegte Baum entspricht dem geprüften Stand. |

Die Nachschau gleicht den Diff mit `704-nach.log`, `704-nach-tsv.log` und den erzeugten Dateien ab.
Der Lauf des Implementers bestand einschließlich `make spec-abdeckung` und `make stempel-check`.
Für die unveränderte Ausführung des Durchstichs gilt der Beleg im Erstbericht. Kein eigener Gradle-Lauf.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen Klassen.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-3 sind geschlossen.

**Übergabe:** Zur unabhängigen Verifikation. Die gemeinsame Prüfung mit slice-563 nach §4 von slice-704
steht am zusammengeführten Stand aus.

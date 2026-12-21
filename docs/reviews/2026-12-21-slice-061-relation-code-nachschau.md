# Review-Report: slice-061 — Nachschau der Relations- und Typträgerbefunde

**Review-Art:** Code, gezielte Nachschau R-1 und R-2.

**Gegenstand:** `99dae004c`, auf den korrigierten Teilumfang von `cfeec6557` begrenzt.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex · **Datum:** 2026-12-21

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

- Teilreview `2026-12-21-slice-061-relation-code-review.md`, Befunde R-1 und R-2.
- SPEC-402 Nr. 7 b), c) und g), SPEC-441 Nr. 4 g), SPEC-340 Nr. 1, SPEC-401 Nr. 3 b).
- [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md), AGENTS.md §3.7.
- Commits `cfeec6557` und `99dae004c`, R5-/R6-Laufbelege.

## Findings der Nachschau

| Befund | Ausgang | Nachgeprüfter Beleg |
|---|---|---|
| R-1 (MEDIUM) | geschlossen | `ObjectProcessRelationCommandsTest` nutzt unterschiedliche Ursachen/Occurrences in regulären CREATE- und DELETE-NO_EFFECT-Transaktionen und beobachtet kumulierte Mengen plus unveränderten Relationsbestand. Der vorbereitete wirkungsgleiche CREATE hält den Stand bis zum tatsächlichen `apply` und beobachtet danach die Vereinigung bei unveränderter Relation und Audit. |
| R-1 (MEDIUM) | geschlossen | `ObjectMutationCommandRightsTest` beobachtet die frühere Standmenge und den zusätzlichen COMMAND-Eintrag des tatsächlichen Principals bei unverändertem Relations-, Versions- und Fachbestand. |
| R-1 (MEDIUM) | geschlossen | `DormancyTest` verwendet drei unterscheidbare Ursachen, beobachtet die kumulative Menge je regulärer Transaktion, die Versionen 1 und 2 und die tatsächliche Entfernung des Ruheeintrags. |
| R-1 (MEDIUM) | geschlossen | `ObjektUndRelationsspeicherIntegrationTest` hält zwei tatsächliche Kantenquellen mit typverschiedener, gleichlautender Kennung und beobachtet beide Kantenmengen. Entfernung vereinigt eine zusätzliche Ursache in die betroffene Menge, erhält die Nachbar-Kantenmenge und die Nachbarrelation. |
| R-2 (MEDIUM) | geschlossen | Das KDoc „`apply` mit der Vereinigung des Kantenstands zurück, ohne Relation und Audit zu schreiben“ entspricht `ObjectProcessRelationCommands.apply` sowie den regulären Orakeln. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Fester Änderungsumfang | Prüfung ausschließlich der übergebenen Befunde am committeten Diff. Keine weiteren Fehler im Korrekturbereich festgestellt. |
| Reguläre Unit-Prüfung | R5 meldet `gelaufen PASS` für Engine und Identity auf beiden JDKs (Log Zeilen 767–768, 793–794). R6 übernimmt identische Hashes. Die Stempel von `99dae004c` enthalten dieselben tatsächlichen Prüfungsergebnisse. |
| PostgreSQL und Vertragsbericht | R6 meldet 596 Vertragsfälle PASS (Zeile 1525) und echte PostgreSQL-Integration PASS, Hash `8967d3f5d36d53438c7a16ef9f34db79e439bf803824a485b8ea06f4781ee8f2` (Zeilen 1587–1588). Der Integrationsstempel in `99dae004c` hat genau diesen Hash und PASS. |

## Summary

| Kategorie | Anzahl offener Befunde |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

## Verdikt

**Merge-blockierend:** nein, für die beiden gezielt nachgeprüften Teilbefunde. R-1 und R-2 sind geschlossen.
Die übrigen Arbeiten des Slice-061, der gesonderte Formabgleich und die reguläre Closure bleiben unabhängig
davon fällig.
Die Nachschau hat lesend geprüft und keine eigenen Testläufe oder Produktänderungen vorgenommen.

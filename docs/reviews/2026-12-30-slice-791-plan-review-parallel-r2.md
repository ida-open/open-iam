# Review-Report: slice-791 — Nachschau zum parallelen Start — 2026-12-30

**Review-Art:** Gezielte Nachschau zum Plan, F-1 bis F-4 aus dem
[Erstbericht](2026-12-30-slice-791-plan-review-parallel.md).

**Gegenstand:** slice-791, §4 von slice-799 und die Übergaben zu slice-567 in Welle 4.
Zwei Wegwerfkopien von `main` bei `c329ab525`. Die erste enthält den Erststand mit Korrekturdelta,
die zweite den eingefrorenen Gesamtstand. Der Vergleich mit `cmp` bestätigt für alle fünf Dateien
dieselben Inhalte.

| Eingabe | Prüfsumme |
|---|---|
| Korrekturdelta, SHA-256 | `93ada60366014fdba299d68fca9caf5f786eafe2d36c59dfc86c3f50daaf17c5` |
| Gesamtstand, SHA-256 | `ac72ec6c0abc3903fe5df68b40bec911b1d0ad69679718e55ee581c34f6724a1` |

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 (Codex, Reviewer) · **Datum:** 2026-12-30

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

- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) und e),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  ARC-055, ARC-056, ARC-071 und ARC-072. SPEC-300 Nr. 5, SPEC-441 Nr. 1 a) und Nr. 7 a),
  SPEC-480 Nr. 6 f) und
  [ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md).
- `AGENTS.md` §§3 bis 6, [slice-783 F-1](2026-12-25-slice-783-review.md) und
  `BEO-ALL/weiterlesen-ohne-eigene-grenze`. Die übrigen Vertragsstellen stehen im Erstbericht.
- §§3 und 4 von slice-791, slice-799 und slice-567, §6 von slice-791, wave-004-kern und Drift-Log.

---

## Findings

Keine offenen Befunde. Die Nachschau prüft die Korrekturen am Plan.

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 MEDIUM | erledigt | 799 §4 Nr. 3 erlaubt vor dem Bau und vor B ausdrücklich die reine Aufrufernennung der Basiskomposition in 791. Auch der spätere Import der Objektkomponente und die spätere Änderung der Worker-Fabriken in 567 sind genannt. Ein Anspruch oder eine Änderung vor dem Abschluss von 799 bleibt gesperrt. |
| F-2 MEDIUM | erledigt | 791 §3 A verlangt Fortschritt über alle bisher gelesenen Seiten. S2b erwartet bei A → A nach der zweiten und bei A → B → A nach der dritten Lesung `PERSISTENCE_UNAVAILABLE`. Jeder weitere Zugriff lässt die Probe scheitern. Ein Vergleich allein mit dem letzten Cursor fällt im zweiten Fall auf. |
| F-3 MEDIUM | erledigt | S2c prüft die gelieferte Größe vor Filterung und Treffer. Bei genau `PAGE_SIZE` zählt der eigene Treffer. Bei einem Eintrag mehr mit einem fremden Eintrag und frühem eigenem Treffer muss der Leser ohne weitere Lesung mit `PERSISTENCE_UNAVAILABLE` enden. |
| F-4 LOW | erledigt | Die Aufruferliste beschreibt beide Wege der Typabfrage. Ohne Register liefert `find` eine Objektantwort mit Mandant aus dem fest gebundenen Speicher. Mit Register erfolgt die Abfrage über `typeOf`. Die Engine erhält jeweils den Typ. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/` | geprüft, ohne Befund. Satztabelle und Risiko nennen S2b und S2c. Die beiden Kompositionen gehen erst nach 572 und 799 an 567. Für die Neuberechnung bleiben die Übergaben nacheinander bestehen. |
| `spec/` und `docs/plan/adr/` | geprüft, ohne Befund. Die Fälle unterscheiden den fehlenden Nachweis von einem Ausfall des Speichers. |
| `blf/core/blf-security/` und `blf/testing/blf-testing/` | geprüft, ohne Befund. Der delegierende Testzugang kann die Antworten von `records` vor der Suche verändern und die Zahl der Zugriffe begrenzen. |
| `referenzanwendung/` | geprüft, ohne Befund. `Basiskomposition.kt` und `ObjectPersistence.of` bestätigen den beschriebenen Weg über `LegacyRoleObjectStore` und `PostgresObjectStore`. |

## Summary

| Kategorie | Offen |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. Die Klassen des Erstberichts bleiben dort erfasst.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-4 sind auf dem geprüften Planstand erledigt.

**Übergabe:** Vor dem Anspruch wiederholt die Planung den Pfadabgleich nach §4.
Allein A darf nach dem Anspruch auf dem Hauptzweig im eigenen Zweig und Arbeitsbaum beginnen.
Der Implementer wiederholt den Abgleich vor dem ersten Code. B wartet auf 562, 699, 572 und 799
in `done/` sowie die ausdrückliche Übergabe des integrierten Stands mit Pfaden.

**Grenze:** Der Bericht umfasst die benannten Korrekturen. Tests, Mutationen, Gates und die unabhängige
Verifikation der Lieferung stehen aus.

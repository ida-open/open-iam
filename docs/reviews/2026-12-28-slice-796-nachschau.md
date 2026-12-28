# Review-Report: slice-796 — 2026-12-28

**Review-Art:** Nachschau
**Gegenstand:** slice-796, Korrektur `ffa301f00` nach dem Erstbericht.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 · **Datum:** 2026-12-28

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
- [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
  [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) ·
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md)
- `AGENTS.md` §3, `ARC-019`, `ARC-034`, slice-304 zur Portbindung und slice-303 zur Aktionswirkung.
- [ADR-0009](../plan/adr/0009-zentraler-business-logic-catalog.md) und
  [ADR-0050](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md).
- Vorbefunde aus slice-615, slice-290, slice-614, slice-772 und slice-785 zu Orakeln und Aussagegrenzen.

Der Erstbericht vom selben Tag nennt die drei Befunde in A2 und A4. Die Prüfung umfasst deren Korrekturdiff am
getrennten Arbeitsbaum. Gegen `SPEC-300` Nr. 3 d), `SPEC-042` h) und `SPEC-456` Nr. 7 sind die Ausgänge gelesen.
Eigene Testläufe und Änderungen am Liefercode entfallen in dieser Nachschau.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Geschlossen. Der Marker steht gegen aufgezeichnete Logeinträge und beide Ausgabeströme. | A2 | `DependencyAnalysisPostgresTest.kt` · `assertTrue(logs.none` | ja, `make e2e-embedded` | Zusage weiter als Testorakel |
| F-2 | MEDIUM | Geschlossen. Die unbekannte und die gesperrte Kennung erhalten je ein geleertes SQL-Protokoll und eine geschlossene Prüfung der zulässigen Anweisungen. | A2 | `DependencyAnalysisPostgresTest.kt` · `val query = sql.drop(1).single()` | ja, `make e2e-embedded` | Zusage weiter als Testorakel |
| F-3 | MEDIUM | Geschlossen. Ablehnung und Entscheidung erwarten unterschiedliche Lesewege im selben Stand. | A4 | `DependencyAnalysisTest.kt` · `"email", emptyList()` und `DependencyAnalysisPostgresTest.kt` · `"name", emptyList()` | ja, `make test` und `make e2e-embedded` | Zusage weiter als Testorakel |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine/src/test` | Geprüft, ohne weiteren Befund. Die Ablehnung liest lokal, die Entscheidung im Pfadfall über beide Relationen. |
| `referenzanwendung/src/durchstich` | Geprüft, ohne weiteren Befund. Die Logkontrolle hat eine Positivprobe. Der gemeinsam genutzte Aufbau stellt die Ausgaben und die Logstufen auch bei einer Ausnahme wieder her. Eine zusätzliche vorbereitete SQL-Lesung verletzt die geforderte Einermenge nach der Sperre. |
| `docs/plan/planning/in-progress` | Geprüft, ohne Befund. Die Testhilfe steht im Plan. |
| `harness` | Geprüft, ohne Befund an der Beschreibung der Pfadprobe. |
| `tools/repo/process-proof` | Geprüft, ohne Befund. Der JDK-spezifische Sollwert für die Installation bleibt in den beiden Versionsdateien. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-3 sind geschlossen.

**Übergabe:** Verifier zur Prüfung der Belege.

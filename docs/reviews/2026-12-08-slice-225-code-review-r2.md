# Review-Report: slice-225 · Nachschau — 2026-12-08

**Review-Art:** Gezielte Nachschau des Code-Reviews.

**Gegenstand:** `slice-225`, `5709045a..bb71dd3d`.

**Skill:** `.harness/skills/reviewer.md` @ `bb71dd3d` · **Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- Erstreview zu `slice-225`, F-1 bis F-5, und Korrekturdiff auf `bb71dd3d`.
- Plan §§1 und 3, `SPEC-236` Nr. 5, 7 a) und 8, `SPEC-242` und `AGENTS.md` §§3.7 und 4.
- Gelieferter Doku-Gate-Auszug mit 0 Befunden. Die beiden JDK-Matrizen liefen bei dieser Nachschau noch.

---

## Findings

Das §Output-Schema des Reviewer-Skills und `v7.0.0` · `regelwerk/modul-10-review-harness.md`
§Ziel-Form: Reviewer-Skill führen die Befunde.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| — | — | Keine neuen Findings | — | — | — | — |

## Nachschau der bestehenden Befunde

| Befund | Ausgang am betrachteten Stand |
|---|---|
| F-1 | Behoben. Die Beobachtung zählt jeden `find`-Versuch je Mandant vor Fehlereinsteuerung und Tresorzugriff. Drei Abweisungen halten den Zähler gleich, und die erfolgreiche Wiederverwendung nach Abgleich belegt, dass der Zähler anspricht. Der Mutant `CMD_PSEUDO_VAULT_FIND_BEFORE_SEAL_ROW` verlegt allein die Suche vor die fortbestehende Schranke. `OCP-SC-22` nennt die Teilgrenze der Fixture ohne Zähler. |
| F-2 | Behoben. Provider- und Tresorausfall tragen verschiedene, vom Auftragsklartext getrennte Meldungen. Bei Create, Update und der unveränderten Fortführung über `addRef` darf die fachliche Meldung diese Textmarke nicht enthalten. `CMD_PSEUDO_FAILURE_EXPOSES_ADAPTER_MESSAGE` behält den richtigen Fehlercode und übernimmt allein den fremden Meldungstext. |
| F-3 | Offen bis Planner-Closure. Der Planungsträger muss `PSEUDO-E2E-011` in der Kernwelle konkret führen: Objekt, Tresor, Outbox und neutrale Antwort samt Log bei Ausfall sowie Erfolg nach Wiederherstellung. Der beobachtbare Start ist der Bau der produktiven Kern-Pseudonymisierung. Der vorliegende Diff enthält diesen Planungsnachtrag noch nicht. |
| F-4 | Behoben. Die Sensorzelle ist gekürzt, die ausformulierte Bindung folgt im Sensorabsatz. Das Doku-Gate meldet am betrachteten Stand 0 Befunde. |
| F-5 | Offen, LOW. Die Zeile des `ContractCase` zu `OCP-SC-26` bleibt 122 Zeichen lang. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-testing/src/main` | Im Nachtrag keine neuen Befunde. Der Pflichtfall mit dem Zähler behält die Prüfung von Fehlercode und fehlender Wirkung. |
| `blf-testing/src/test` | Im Nachtrag keine neuen Befunde. Beide neuen Mutanten sind getrennt registriert und halten ihren jeweiligen alternativen Pfad. Die Matrixergebnisse bleiben Teil der anschließenden Verifikation. |
| `docs/developer` und `harness` | Im Nachtrag keine neuen Befunde. Die Zusatz-Fixture und ihre Teilgrenzen sind an beiden Stellen auffindbar. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** Der korrigierte Code hat keinen offenen MEDIUM- oder HIGH-Befund. Die Closure setzt für den
Produktbeleg den konkreten Planungsträger aus F-3 voraus.

**Übergabe:** F-3 an die Planner-Closure. Testmatrix und integriertes Gate gehören zum Verifikationsnachweis.

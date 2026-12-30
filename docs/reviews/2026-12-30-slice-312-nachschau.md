# Review-Report: slice-312 — 2026-12-30

**Review-Art:** Gezielte Nachschau des Codes zu F-1 bis F-6

**Gegenstand:** slice-312 auf Basis `f0f58b843` des lokalen `main`. Geprüft wurden „Engine-Fälle zu den gebundenen
Speichern verschieben“ und „Ergebnislisten an das Feld binden und Eingabebelege prüfen“ sowie ihr Inhalt nach
„gemeinsamen Stand mit der Auditprüfung von 789 herstellen“. Die gesonderte Korrektur des Ausnahmepfads aus
slice-789 gehört zur dortigen Prüfung.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- Plan slice-312 §3 mit P7a, P11a und R-1a, Erstbericht F-1 bis F-6, zweite Übergabe und zugehörige
  Mutationsdiffs, JUnit-Berichte, Fallliste und Matrix.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), ARC-004,
  [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md),
  [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
- `AGENTS.md` §§3–6, `harness/README.md`, `.claude/agents/reviewer.md`, `.claude/commands/implement-slice.md`.
  Der übrige Kontext des Erstberichts gilt fort. Die Suche nach `result`, `resultSteps`, `evaluateRecorded`,
  `RecordedFieldInputs`, `EVALUATION_ERROR`, `CAUSES_MISSING` und `SEC-53` betrifft insbesondere SPEC-124,
  SPEC-401 Nr. 4 a) (2) und (5), SPEC-402 Nr. 7 e) und 8, SPEC-457 Nr. 5 b), d) und 6 c) bis e), h),
  SPEC-460 Nr. 10 und 11, SPEC-462 Nr. 3 und 4, SEC-53 (n) sowie SPEC-542 Anm. 10 Nr. 1 a).

## Findings

Keine neuen Befunde.

| Erstbefund | Ausgang | Nachprüfung |
|---|---|---|
| F-1 HIGH | behoben | `ReadBinding` vergleicht für jedes Befehlsfeld die gemeldete Liste mit `expr.resultStepIds()`. `inputNodes` liefert die Reihenfolge des ersten Auftretens. Der Kandidat durchläuft zusätzlich den Abgleich beider Träger. Ohne den neuen Vergleich meldeten der reguläre und der Kandidatenfall `STEPPED` statt `FAILED`, und die umgekehrte Reihenfolge blieb zulässig. Die reguläre Gegenprobe führt die Urheber der zusätzlichen Regel bis zur Wirkung. |
| F-2 MEDIUM | behoben | `ProcessStepEvaluation.evaluateRecorded` prüft alle gelieferten Ergebnisschlüssel gegen das konkret geladene Feld. Eine andere frühere Regel und eine zusätzliche fremde Kennung ergeben `EVALUATION_ERROR`. Die leere Map erlaubt den Ersatz. Beim Entfernen der Prüfung fehlte die erwartete Ausnahme. |
| F-3 HIGH | behoben | Auf die reine Verschiebung von `ProcessResultEvaluationTest` folgte die Umstellung auf `EngineWorld` in `blf-testing`. Der Fall nutzt `MemoryUnitOfWork`, `MemoryObjectStore`, `MemoryRelationStore` und `MemoryStandCauseStore`. Ohne vorhandenes Objekt gelingt der reine Regelbezug. Die zusätzliche Attributlesung scheitert. |
| F-4 HIGH | behoben | Beide Fälle in `ProzessHindernisDurchstichTest` stehen in der gemeinsamen Fallliste mit Anforderung, Kriterium und der jeweiligen Variante von SEC-53 (n). P12 nennt als Teil der Prozessausführung die Wahl des Empfängers und prüft je Ergebnis eine abgeschlossene Instanz, Zuweisung, Audit und Urheber. Die Matrix zählt die Durchstiche als „nicht bewertet“. |
| F-5 MEDIUM | behoben | Die beiden Fälle zu gültigem `unknown` nennen die Weitergabe nach SPEC-457 Nr. 6 d) und SPEC-402 Nr. 8. Der Fall zur direkten Beobachtung vergleicht `observed.fieldReads` mit der vollständigen Feldzuordnung und je einer leeren Liste. |
| F-6 MEDIUM | behoben | `ProcessOriginalStateRecordingTest` setzt im gespeicherten Beleg gezielt einen vorhandenen Eintrag ohne `matched`, eine leere Eingabeliste und eine fremde Kennung ein. Allein der erste Fall ergibt den Ersatzwert. Bei reiner Duplikatprüfung ergab die verlorene Eingabe einen weiteren Eingabebeleg statt `Open`. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/domain/blf-model` | geprüft, ohne Befund. Gleiche Regelschritte zählen beim ersten Bezug, einzelne Attributknoten bleiben über ihren Pfad unterscheidbar. |
| `blf/core/blf-process` | geprüft, ohne Befund. Die fehlerhaften Kandidatenangaben stammen in beiden Trägern aus derselben gestellten Liste. Die Fälle zu offenen Wegen enthalten die Bezüge auch im Ausdruck. |
| `blf/core/blf-engine` | geprüft, ohne Befund. Die Prüfung fremder Kennungen erfolgt vor der erneuten Feldauswertung. |
| `blf/testing/blf-testing` | geprüft, ohne Befund. Die Tests trennen fehlendes Objekt, fehlendes Ergebnis und fremde Kennung. |
| `referenzanwendung/src/durchstich` | geprüft, ohne Befund. Geändert wurden die Zuordnungen der beiden Fälle im KDoc. |
| `docs/plan/planning` und `docs/developer` | geprüft, ohne Befund. Die ergänzten Zellen und die neu erzeugte Fallliste decken die Korrekturen ab. |
| `harness` und `harness/sensors` | geprüft, ohne Befund. Der gemeinsame Stand erhält die Angaben zu den Korrekturen. |

Der Vergleich der Korrektur mit der archivierten Zusammenführung zeigt auf den betroffenen Pfaden allein
Ergänzungen im Sensorindex und in den Beschreibungen zu Test und Durchstich. `git diff --check` blieb ohne
Befund. Die drei Rücknahmen treffen in den übergebenen JUnit-Berichten fünf Fälle. Der wiederhergestellte
gefilterte Gradle-Lauf war erfolgreich, die Stempelprüfung weist den Teillauf ab. Am gemeinsamen Stand melden
die betroffenen Testeinheiten für beide JDKs und `make contract-test` PASS. Sämtliche Zeilen des Auszugs zu
F-4 und F-5 sind in der vollständigen Fallliste enthalten. Diese Nachschau wertet die Laufberichte aus und
trifft keine Aussage zum Abschluss des gesamten Gate-Laufs oder der E2E-Abnahme.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen Klassen.

## Verdikt

**Merge-blockierend:** nein. Alle sechs Befunde des Erstberichts sind für den geprüften Stand behoben.

**Übergabe:** Die unabhängige Verifikation prüft die Lieferpunkte. Für die Closure gelten die Klassen des Erstberichts.

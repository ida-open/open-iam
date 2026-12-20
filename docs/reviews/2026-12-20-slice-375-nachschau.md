# Review-Report: slice-375 — 2026-12-20

**Review-Art:** Gezielte Nachschau des Code-Reviews vom 19. Dezember. Gegenstand sind F-1 bis F-4 und die zwei
Typfälle zur Klärung aus F-5.

**Gegenstand:** slice-375 auf `40a51b0de`, Archiv des committeten Baums. Geprüfte Änderungen gegenüber dem ersten
Review: Plan der Nacharbeit, Code in `fabf0db2c`, ergänzter Vertragsfall in `f1d643342` und die zugehörigen
Planbelege.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-20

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

**Eingangs-Kontext:** slice-375 §§1–3 und §6, Review vom 19. Dezember,
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md), ARC-082/083, AGENTS.md §§3–4. Die Nachschau beruht auf
Quelltext und Tests im Archiv. Die Mutationsläufe sind in §3 des Plans belegt. Eigene Testläufe: keine.

## Findings

Keine neuen Findings. Ausgang je Befund des ersten Reviews:

| Befund | Ergebnis am korrigierten Stand |
|---|---|
| F-1 HIGH | Behoben. In `ObjectRelationWriter.removal` ergibt die fehlende Relation ausschließlich die Frage `object.read` mit `ALL_OF_TYPE`. Nur im Zweig mit vorhandener Relation entsteht `relation.delete`, mit deren tatsächlichem Ziel. `addition` setzt Art und Ziel aus dem Befehl. Die Relationsfragen aus eingebetteten Änderungen laufen über dieselben Methoden. `ModellRelationEntfernenTest` führt beide Entfernungswege über den Autorisierungsschritt aus. Für eine unbekannte Relation mit Typ-Leserecht prüft er `OBJECT_NOT_FOUND` samt Abweisungsaudit, bei verweigertem Typ-Leserecht `ACCESS_DENIED` ohne fachliches Abweisungsaudit. Für die vorhandene Relation prüft der Fall die Berechtigung zum Entfernen. |
| F-2 MEDIUM | DoD-Punkt 3 korrigiert. Er nennt die tatsächlichen Läufe der Testkit-Fixtures gegen Double und Verbraucher-Beispiel und die eigenständigen Fälle in `TenantModelPolicyTest`. Der offene Läufer aller Vertragsfälle gegen die ausgelieferte Policy steht in §6. Der Planner schuldet zur Closure einen Träger mit Kennung. |
| F-3 MEDIUM | Behoben. `ExpressionBudget.value` prüft die Wertgröße. `NumericExpressions.extremum` übernimmt das gewählte Element oder Argument, einschließlich DECIMAL aus Liste oder Skalaren. Die Arithmetik führt über `represent` beziehungsweise `decimal` weiterhin die Ergebnisprüfung aus. `DecimalListEvaluationTest` und `NumericExpressionsTest` enthalten die Randfälle. |
| F-4 LOW | Behoben. Das KDoc in `ModelInputDecisionTest` beschreibt nun `not(isNull(total))` als Bedingung. Die anschließende Aufzählung der Funktionen mit unverändertem Rückgabewert beginnt bei `coalesce`. |
| F-5 INFO, Typfälle | Die Präzisierung in SPEC-382 Nr. 1 c) und h) deckt beide Fälle. Der Test „ein Objekt anderen Typs mit derselben Kennung ist weder Identitaet noch Ziel“ ersetzt die Identität durch eine Einheit derselben Kennung und erhält DENY. Beim Relationsziel prüft er DENY für ein Dokument und ALLOW für eine Einheit unter gleicher Kennung und derselben Erlaubnis. |

**Abgleich der Festlegungen:** Suchbegriffe `relation.delete`, `deleteRelation`, `removeRelations`, `38 Stellen`,
`Relationsart`, `Kennung`, `POL-CT-24` und `POL-CT-25`. Maßgeblich sind SPEC-126, SPEC-382 Nr. 1 und 8, SPEC-383
Nr. 3, SPEC-440 Nr. 2 c) und 4 e) sowie SPEC-460 Nr. 7 a). Die Suche im Hauptquelltext nach Relationsaktionen und
Fragenerzeugern bestätigt die Korrektur an der gemeinsamen Stelle.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine` | Fragenerzeugung und Stellenprüfung geprüft, ohne Befund. |
| `blf/domain/blf-model` | Numerische Berechnung und Extremwertauswahl geprüft, ohne Befund. |
| `blf/core/blf-policy` | Typ-Gegenproben und KDoc geprüft, ohne Befund. |
| `blf/testing/blf-testing` | Objektportfälle und Double für fehlende Relationen geprüft, ohne Befund. |
| `spec/`, `docs/plan/planning/` | Rückbindung der Korrekturen und Wortlaut von DoD-Punkt 3 geprüft, ohne neuen Befund. |

## Summary

| Kategorie | Neue Findings |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend aus der Nachschau:** nein. Übergabe an den Verifier. Der Träger für F-2 bleibt eine Aufgabe der
Closure.

# Review-Report: slice-798 — Vorziehen des Vertragsfalls S7 — 2026-12-30

**Review-Art:** Plan gegen Spezifikation, Entscheidungen und Parallelplanung.

**Gegenstand:** slice-798, §4 von slice-799, wave-004-kern und Drift-Log. Der Entwurf
`1f893bb7ec2c5ada6585ce746deaa8ed7c444b25` (Git-Blob des Patches) ließ sich mit
`git apply --check` und `git apply` auf einer eigenen Archivkopie von `3afd3c876` prüfen.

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

- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme). ARC-002, ARC-071, ARC-072 und
  ARC-082.
  THR-001 und THR-048.
- SPEC-057 Anm. 7 und 8, SPEC-085, SPEC-125 b), SPEC-126, SPEC-299 Nr. 2 b) und c),
  SPEC-383 Nr. 3, SPEC-385 Nr. 7, SPEC-440 Nr. 2, SPEC-542 Anm. 10 Nr. 6 und 7.
  Suchbegriffe umfassten `OBJECT_REFERENCED`, `Referenzierer`, `OCP-SC-07`, `SEC-29`,
  `E2E-010`, `E2E-020`, `object.update`, `object.delete` und `relation.create`.
- [ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0049](../plan/adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) und
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
Abgrenzung zu [ADR-0006](../plan/adr/0006-transaktionale-outbox.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md),
  [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md),
  [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
- `AGENTS.md` §§3 bis 6, `harness/README.md`, `.claude/commands/implement-slice.md` Nr. 9 bis 13,
  `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.
  Reviews vom 25.12. zu slice-304, slice-796, slice-798, vom 28.12. zu slice-797 und vom
  30.12. zu slice-568 und slice-799.
- Statischer Abgleich mit den Plänen von slice-562, slice-567, slice-568, slice-572, slice-699,
  slice-776, slice-791, slice-799 und slice-816, mit den offenen Plänen zu denselben Pfaden
  und Verträgen sowie mit den Übergaben von slice-796 und slice-797.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die DoD verlangt vom Testkit die Abweisung ohne Angaben zu den Referenzierern. Ein Double mit der
  Meldung `OBJECT_REFERENCED (2)` bestünde S7 und alle drei Kennungsproben, während S5 Typ und Zahl ausschließlich am
  Kern prüft. | [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), SPEC-126 | slice-798 §2 ·
  „verlangt `OBJECT_REFERENCED` ohne Referenzierer“ und §3 · „S5 vollständig, S7 beide Kennungen“ | nein, die
  geplanten Proben lassen diese Variante durch | Prüfung schwächer als Zusage |
| F-2 | MEDIUM | Q17 gewährt den fünf Principals Leserechte nach der Matrix, aber weder `object.update` noch
  `object.delete` oder `relation.create`. Mit diesem Aufbau bleibt die auf Schreibberechtigte beschränkte S5 leer,
  obwohl Fall (e) für jeden Principal gilt, und S2 kann bereits am fehlenden Änderungsrecht mit `ACCESS_DENIED` enden.
  | [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), SPEC-057 Anm. 7 und 8 | slice-798 §3 B ·
  „mit dem Aufbau von Q17“, S5 · „je Principal mit Schreibrecht“ | nein, statischer Abgleich des Plans mit
  `BlfModelMeasurement.queryMatrix()` und `ObjectComponent.update` und `delete` | Rollenmatrix ohne erforderliche
  Rechte |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/open/` | Abseits F-1 und F-2 geprüft, ohne Befund. slice-460 und slice-637 nennen die Kern-Fixture für spätere Arbeiten. slice-512 wartet für die weitere Komposition auf slice-798. Die Fälle A2 und Q18 verbleiben bei slice-796 und slice-797. |
| `docs/plan/planning/in-progress/` | Geprüft, ohne Befund. Für S7 beansprucht keiner der anderen Pläne eine der vier Dateien. RC-2 von slice-568 prüft den gespeicherten Auftrag in einer eigenen Klasse. RC-1 und die Relationswege bleiben in dessen B. Die Kern-Fixture bleibt bei slice-799. |
| `docs/plan/planning/` | Geprüft, ohne Befund. Welle, Drift-Log und §4 von slice-799 stimmen zur Übergabe überein. Alle E2E-Fälle einschließlich M7 bleiben bis zum Abschluss von slice-799 gesperrt. S7 wird dann am integrierten Stand wiederholt. |
| `spec/` und `docs/plan/adr/` | Geprüft, ohne weiteren Befund. Die Unterscheidung zwischen gemischten Quellen bei S7 und einzelnen Quellen bei S5 ist fachlich begründet. |
| `blf/testing/blf-testing/` | Abseits F-1 geprüft, ohne Befund. Die bestehende Prüffunktion sucht allein die verborgene Kennung. Beide Einzelverletzungen decken die Lücke. `ObjectPortViolationTest` vergleicht exakte Fehlermengen und schließt Fehler des Aufbaus aus. |
| `blf/ports/blf-api/` und `blf/core/blf-engine/` | Geprüft, ohne Befund. Bei sperrender Referenz wirft `ObjectRelationWriter.objectRemovalRelations` eine `BlfException` allein mit dem Code. Der Standardtext ist dessen Name. S7 erreicht die Stelle über das Löschrecht und die passende Version. |
| `referenzanwendung/` | Abseits F-2 geprüft, ohne Befund. Q17 verwendet nur den Typ `NeutralPerson` ohne Relation. Die gleichen eindeutigen Werte von Q18 sind in `PseudonymSchluesselabgleichDurchstichTest` mit `ProtectedValuesFixture.mail` belegt. Die vier Testkit-Dateien, 127 Kotlin-Dateien und fünf Tag-Stellen des angegebenen Stands `7cd0fee43` stimmen mit der Messung überein. |
| `harness/` | Geprüft, ohne Befund. `make test` trägt die Prüfung am Kern und die Gegenproben. `make contract-test` führt die Berichte einschließlich des Doubles zusammen. Die eigenen Sensoreinträge entstehen mit dem Fall. Zusammenführung, Matrix und Stempel bleiben in B, die Runner bei slice-816. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Prüfung schwächer als Zusage · Rollenmatrix ohne erforderliche Rechte.

## Verdikt

**Merge-blockierend:** ja. F-1 betrifft den Umfang von A, F-2 die Übergabe an B.
Beide Befunde gehen zur Nachschau an den Planner.

**Grenze des Reports.** Die Freigabe vom 25.12. nennt slice-798 nach slice-799.
Dieser Bericht erteilt keine Freigabe für den Parallelstart. Der erneute Abgleich der Zweige und
Arbeitsbäume einschließlich der Prüfbäume vor dem Anspruch bleibt bei der Koordination.
Die Prüfung war statisch. Es liefen keine Builds, Gates oder Mutationen.

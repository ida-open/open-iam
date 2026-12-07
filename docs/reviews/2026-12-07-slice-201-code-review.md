# Review-Report: slice-201, Zwischenstand — 2026-12-07

**Review-Art:** Code.

**Gegenstand:** `slice-201`, Diff `515ea30e..cf195a08`, Stand `cf195a08ffc902dcc76b759aadd2187531cd9b36`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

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

- `slice-201` §1 und §3, [AGENTS.md](../../AGENTS.md).
- [SPEC-299, SPEC-311, SPEC-313, SPEC-314, SPEC-315, SPEC-402, SPEC-412 und SPEC-531](../../spec/specification.md).
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
  [LH-FA-41](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen),
  [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte).
- [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md), Proposed.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `DeputySubject` und `SodExceptionSubject` tragen Fixture und `GovernanceTriggers` separat. Die öffentlichen Fabriken nehmen damit ein zweites Mittelobjekt neben der einen zusammengesetzten Fixture und dem separat vorgesehenen `work` entgegen. | `SPEC-299` Nr. 2 d) (1), (2) e), `slice-201` §3 | `DeputyContract.kt` und `SodExceptionContract.kt` · `val triggers: GovernanceTriggers` | nein — die vorgeschriebene öffentliche Fixture-Form ist am Typ ablesbar | Auslöser außerhalb der Fixture-Vereinigung |
| F-2 | MEDIUM | `SOD-SC-08` liest nur Audit und einen späteren leeren Worker-Lauf. Ein Port, der beim Austritt `EXPIRED` statt `ENDED` speichert und `ENDED` protokolliert, besteht. | `SPEC-311` Nr. 4 e) und 6 d), `slice-201` §3 | `SodExceptionContract.kt` · „Austritt beendet die Ausnahme“, „die Ausnahme lebt bei Rückkehr wieder auf“ | ja — `make contract-test` mit demselben Audit und falschem am Port sichtbaren Zustand nach Austritt oder Rückkehr | Audit ersetzt die Zustandsbeobachtung |
| F-3 | MEDIUM | `SOD-SC-06` besitzt nur eine ablaufende Ausnahme mit bestehendem Konflikt. Ein Worker, der für jeden Ablauf eine Meldung und deren Audit und Outbox anlegt, besteht auch `SOD-SC-07`, weil dieser Fall die Konfliktwirkungen ausblendet. | `SPEC-311` Nr. 6 und 6 b), `slice-201` §3 | `SodExceptionContract.kt` · `expires`, `recordsException` | ja — `make contract-test` mit einer ablaufenden Ausnahme ohne Konflikt und künstlicher Meldung | Meldung ohne positiven Nachweis des Konflikts |
| F-4 | MEDIUM | Der Double setzt den Scheduler als einzigen Urheber der zeitgesteuerten Outbox und SoD-Meldung; die Fälle prüfen den fachlichen Urheber nicht. Beim Ablauf muss `causes.actors` die festlegende bzw. genehmigende Person tragen, während der Audit-Auslöser der technische Actor `system/governance-scheduler` ist, dessen `principalId` die Orakel ebenfalls nicht prüfen. | `SPEC-402` Nr. 1 und 2 `SCHEDULE`, `SPEC-412` Nr. 7, `SPEC-314` Nr. 4 | `MemoryAccessEffects.kt` · `val causes = CauseSet.of`; `MemorySodExceptions.kt` · `ActorRecord("system", "governance-scheduler")`; `GovernanceDue.kt` · `checksSystemAudit` | ja — `make contract-test` mit ausgetauschtem Urheber oder einem falschen Audit-Principal | Technischer Audit-Auslöser als fachlicher Ereignisurheber |
| F-5 | MEDIUM | `RPT-SC-10` beobachtet vom physischen Zugriff nur `state`, `SOD-SC-06` von den Zuweisungen die Datensätze ohne ihre Relationen. Ein Bericht, der die Relation ohne Änderung des Datensatzes entfernt, und ein Ablauf, der eine Zuweisungsrelation ohne Änderung ihrer Zeile entfernt, bleiben grün. | `SPEC-313` Nr. 4 und 6, `SPEC-315` Nr. 6, `SPEC-311` Nr. 6 b), `slice-201` §3 | `AccessReportContract.kt` · `grantRecord(grant)?.state`; `SodExceptionContract.kt` · `assignments.map(run.fixture::assignmentRecord)` | ja — `make contract-test` mit alleiniger Löschung der physischen Relation | Physische Beziehung fehlt in der Wirkungsmessung |
| F-6 | MEDIUM | Der Aufbau für `PREEXISTING` beschreibt eine Relation über den Relationsport. Der Double hält die Relation in einer eigenen Map des Bericht-Fixture, die allein die Berichtsumsetzung liest. Der Bestand hinter `relationExists` kennt sie nicht. | `SPEC-299` Nr. 2 d) (1), `SPEC-313` Nr. 2, AGENTS.md §3.7 | `MemoryAccessReportFixture.kt` · `existingRelations.getOrPut`; `MemoryAccessWorld.kt` · `relationExists` | ja — `make contract-test` mit derselben bestehenden Relation in Bericht und Fixture-Lesesicht | Bericht testet einen separaten Bestand statt der Beziehung |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Direkter Arbeitsport und Zeitgrenze | Der Fall ruft `GOVERNANCE_DUE` über `IamBackgroundWorkPort` in Mandant A auf. Die gesetzte Uhr trennt eine Sekunde vor Fälligkeit vom Grenzzeitpunkt. Ergebniszahl, `more`, öffentlicher Zustand bzw. SoD-Meldung und Wiederholung werden im einfachen Aufbau beobachtet. Gruppengröße ist als Teilgrenze benannt. |
| Vertretung · Lebenszyklus und Vorgesetzte | Die Fälle lesen Zustand, Grund und Version unmittelbar nach dem Anlass und prüfen die beendete Vertretung nach Rückkehr bzw. Wiederherstellung. Zwei getrennte Austritte, die Sicherheitssperre der Festlegenden sowie Bestand der selbst festgelegten Vertretung beim Wechsel sind aufgebaut. |
| Berichtsgrenzen und Katalog | Abruf und Export werden beim `PREEXISTING`-Eintrag und beim Grenzzeitpunkt am Ergebnis verglichen. Der Katalog ordnet die neuen Fehler an die tatsächlich durchlaufenen Orakel und verlangt Mengen-Gleichheit. Die statische Prüfung belegt keine Ausführung der Gegenproben. |
| Deklarierter Zwischenstand | Der Plan benennt Gruppengröße, weitere Lebenszyklus-Anlässe, Ablehnungsformen und weitere Berichtsfelder als Teilgrenzen. Die portübergreifende Trennung nach `SPEC-311` Nr. 5 bleibt offen. Der Zwischenstand liefert deshalb keine Schließung von `slice-201`. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 6 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Auslöser außerhalb der Fixture-Vereinigung · Audit ersetzt die Zustandsbeobachtung ·
Meldung ohne positiven Nachweis des Konflikts · Technischer Audit-Auslöser als fachlicher Ereignisurheber ·
Physische Beziehung fehlt in der Wirkungsmessung · Bericht testet einen separaten Bestand statt der Beziehung.

## Verdikt

**Merge-blockierend:** ja. F-1 bis F-6 betreffen öffentliche Fixture-Form, vertragskonforme Doubles und die Orakel.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Prüfung war statisch.

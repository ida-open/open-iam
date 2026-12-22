# Review-Report: Welle 004, Runtime-Strang slice-302 bis slice-305 — 2026-12-21

**Review-Art:** Plan.

**Gegenstand:** R1 der gemeinsamen Umplanung auf `a8ce056a0`, neun Plan-Dateien;
SHA-256 `511c1dcd3a06e1ab7f56c3b2cb149de3c36c208cb0d9bad760db1dfe35c23932`.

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

- R1-Patch und feste Kopien in `runtime-strang-r1`, zugehöriger Architect-Startabgleich und Planner-Entwurf.
- Ausgangspläne 302–305, 290, 312, 061, 315, 566, 561, 434, 568, 569, 567, Wellenplan und Roadmap auf `a8ce056a0`.
- [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz).
- SPEC-025/026/029/033/041/042/123/238/279/440/441/442/456/461/462; REG-E2E-006, REG-E2E-013, REG-E2E-014,
  REG-E2E-017, SEC-29, SEC-93 und E2E-039; ARC-008, ARC-045–048, ARC-103.
- [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md),
  [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md).
- AGENTS.md, Harness-README, Harness-Konventionen, Reviewer-Skill, Baseline v7.0.0 Modul 5/8/10.
- Lesender Abgleich mit `Runtime.kt`, `RuntimeScenarios.kt`, `RuntimeReadScenarios.kt`, `RuntimeFixture.kt`,
  den derzeitigen Runtime-Testumsetzungen sowie mit den Vorbefunden der Slices 301 und 308 und CO-008 R-19/R-20.

## Findings

Die Spalten folgen dem Output-Schema des Reviewer-Skills.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Schreib- und Prozess-Lieferpunkte nennen Abweisungs-/Ladeaudit und Instanzbindung. Der verbindliche Auditbeleg der ausgewerteten Stände einschließlich Ständen ohne Treffer bei erfolgreicher und abgewiesener Änderung, historischer Version und der Decision-ID eines nachgelagerten Prozessbefehls fehlt als konkretes PG-Orakel beider Lieferwerte; die 304-Abnahme am lesenden Port trägt diese Schreibwirkungen nicht. | SPEC-123 „Ausgewertete Regeln“, SPEC-440 Nr. 2 h), SPEC-456 Nr. 5, REG-E2E-013, [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 4 | 302 §2 „Fehlercode `VALIDATION_RULE_REJECTED`, Audit“; 303 §2 „tatsächliche Regelergebnis samt Decision-ID und Instanzbindung“ | nein, Planinhalt; im Bau PG | Tragende Stelle ohne Fall |
| F-2 | MEDIUM | Die bisherige ausdrückliche Kataloggrenze ohne Fachobjekt-Lesung fehlt im neuen Ziel- und Lieferabschnitt. Der SEC-93-Teilsatz zur Abweisung ohne Wirkung ist gegenüber dem alten konkreten Fehlerorakel nur als „normierte Abweisung“ formuliert. | SPEC-456 Nr. 7, SEC-93, REG-E2E-017, Reviewer-Skill §Prüfungen im Plan- und Code-Review | 304 §2 „Der Teil von SEC-93 mit `schema.read` belegt normierte Abweisung“ | nein, Planinhalt; im Bau PG | Übernommene Abnahmegrenze nicht ausdrücklich zugeordnet |
| F-3 | MEDIUM | R1 weist die Übernahme sachlich zu, führt jedoch die vom Lifecycle verlangte ausdrückliche Empfängerzeile `Übernimmt:` in §1 von 304 nicht. Die 305-Übernahme-Closure braucht diese Zeile sowie die verbindliche Zählung des übernommenen Gegenstands beim Nehmer; der R1-Wellenplan führt 305 weiterhin als eigene Tabellenzeile, weil die eigentliche Übernahmeentscheidung aussteht. | v7.0.0 · `regelwerk/modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer übernimmt | 304 §1 „Der Gegenstand von [Slice 305]“; Wellenplan §4 „Typisierte Gleichheitsauswahl, Übergabe an 304“ | nein, Planinhalt | Übernommener Gegenstand ohne Übernahmefeld |
| F-4 | LOW | Der Bauplan in 290 §3 bezeichnet weiter `evaluate` als Ergebnis von 303, obwohl der neue Trigger und der tatsächlich empfangende Plan die öffentliche Bindung 304 zuweisen. | AGENTS.md §3.7, Reviewer-Skill §Prüfungen im Plan- und Code-Review | 290 §3 „`BusinessLogicRuntime.evaluate` aus slice-303“ | nein, Planinhalt | Veraltete Trägerzuordnung |
| F-5 | MEDIUM | Nach 303 sind 312 und 304 zugleich anschlussfähig. Beide planen Änderungen an `Evaluator.kt`; die konkrete serielle Übergabe zwischen diesen beiden Lieferwerten ist im Wellenplan für diesen Fall nicht aufgelöst. Die allgemeine Übergaberegel erlaubt die Koordination, hat aber noch keinen konkreten Besitzer dieser gemeinsam beanspruchten Datei nach 303. | AGENTS.md §6 Parallele Läufe, Wellenplan §5 Einsortierung | 312 §3 „Paketmodell, `RuleChecker`, `Evaluator` und `StepEvaluation`“; 304 §3 „`RuleStands.kt`, `Evaluator.kt`“; Wellenplan §5 „312 bleibt nach 303 gebunden“ | nein, Planinhalt | Gemeinsamer Dateipfad ohne konkrete Übergabe |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Patch und Basis | SHA-256 stimmt. `git apply --check` auf a8ce056a0 erfolgreich. Keine Repoänderung. |
| SPEC-025/033 und öffentliche Bindung | geprüft, ohne Befund. Alle vier Methoden gemeinsam produktiv in 304; BLR-SC-01 sowie `RuntimeScenarios.run` und ergänzende PG-Fälle verpflichtend. |
| 302 Paket-/Schreibwirkung | geprüft, ohne weiteren Befund. Signierte Paketannahme, geregelte Typmerkmale, Abweisung, Fehlerdaten, Rollback/Standurheber und materielle Prüfgrenzen bleiben erhalten. |
| 303 Paket-/Prozesswirkung | geprüft, ohne weiteren Befund. Beide Wirkungen, Regeltypprüfung, gebundenes Regelergebnis, BRANCH, Decision-ID, Prozessfortsetzung und Ladeaudit im realen Prozesspfad. |
| 304 validate/evaluate | geprüft, ohne Befund. Die ursprüngliche Aufruf-/Schema-/Regelprüfung, Berechtigung, wertfreier Trace, Simulation, Lesbarkeit, Audit und ausbleibende Fachwirkung sind konkret übernommen. Die feste Testkit-Teilvermerkgrenze ist durch zusätzliche vollständige Portfälle abgedeckt. |
| 304 findByAttribute/305 | geprüft, ohne fachlichen Befund. Sämtliche ursprünglichen Such-, Korrelations-, Typ-/Policy-, Seiten-/Cursor-, Schlüssel-, Tresor-, Audit- und E2E-039/SEC-29-Pflichten sind im dritten Lieferpunkt enthalten. |
| LH-/Spec-Abdeckung | geprüft, ohne Befund. Alle sieben aus 303 übernommenen Produktpositionen besitzen in 304 weiterhin den ausdrücklich geschuldeten bestandenen getaggten Fall und Matrixbeleg. |
| 290/312 und Urheberfolge | geprüft, ohne weiteren Befund. 290 hängt an vollständiger Runtime-Closure 304, 312 an Prozesslieferung 303; 061 → 315 → 566 → 561 bleibt. 302 gibt die 566-Prozessdateien bis zur Integration frei. Die Starttrigger von 434/568/569 sperren während paralleler `blf-engine`-Hauptquelltextarbeit. Kein zyklischer Trigger festgestellt. |
| Lieferpunkte und Closure | geprüft, ohne weiteren Befund. 302 und 303 je drei eigenständige Produktlieferpunkte; 304 drei Produktlieferpunkte mit prüfungsübergreifendem bestehenden Vertragslauf. Unabhängige Reviews, Verifikationen, Matrix/Gates, E2Es und geltende Risiken bleiben bindend. |
| 305 Lifecycle | geprüft, ohne weiteren Befund. Die Entscheidung steht aus; die 305-Datei bleibt in open. Die Lieferpunkte bleiben bei einer späteren Übernahme leer und die Risikobelege gehören in die dafür vorgesehene Closure-Notiz. |

Suchgegenstände der Festlegungsprüfung waren `BusinessLogicRuntime`, die vier Operationsnamen, `BLR-SC-01`,
`VALIDATION_RULE_REJECTED`, `evaluations`, `Ausgewertete Regeln`, `REG-E2E-013`, `REG-E2E-014`, `E2E-039`,
`REG-E2E-017`, `SEC-93`, `SEC-29`, `RuleStands`, `Evaluator`, die genannten Slice-Kennungen und gemeinsam genutzten
Schreib-/Prozessdateien. REG-E2E-014 umfasst auch IAM-Produktpfade außerhalb des generischen Kerns und behält die
bisherige 302-Abgrenzung zu diesen Pfaden. Die vorliegende Planung verlangt den regulären Kern und seine Prüfgrenzen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall · Übernommene Abnahmegrenze nicht ausdrücklich zugeordnet ·
Übernommener Gegenstand ohne Übernahmefeld · Veraltete Trägerzuordnung · Gemeinsamer Dateipfad ohne konkrete Übergabe.

## Verdikt

**Merge-blockierend:** ja, bis zum eng begrenzten Abgleich der Findings. Der fachliche Schnitt und die gemeinsame
vollständige Bindung gemäß bereits geltender Spezifikation sind tragfähig. Die Befunde betreffen die konkrete
Abnahmezuordnung, die Übernahmeform und eine Dateihandhabung im gemeinsamen Plan.

**Übergabe:** Planner für R2, danach gezielte unabhängige Nachschau. Operatorfreigabe der Planumstellung und
Lifecycle-Entscheidung vor Anspruch. Ausschließlich lesende Planprüfung; keine Produkttests oder Änderungen am Repo.

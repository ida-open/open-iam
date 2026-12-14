# Slice slice-422: Testkommentare von blf-policy und blf-model-tests in Tag-Form bringen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Accepted; Nr. 1 und Nr.
5) · [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md). Keine Anforderung des Lastenhefts.

**Berührte Spec-Stellen:** —

**Verantwortlich:** Codex (Implementer, Zweig `slice-422`).

**Autor:** Claude (Planner, Schnitt aus
[slice-410](../done/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md)). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede Kennung aus Lastenheft und Spezifikation, die ein Kommentar der Testquellen (`src/test`) von `blf-policy`
und `blf-model-tests` heute nennt, steht in der Tag-Form nach
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, wo der Fall sie prüft. Der
Bestand liegt bei 38 Testdateien mit 421 Fällen (`blf-policy` 28 Dateien mit 359 Fällen, `blf-model-tests` 10 mit 62),
davon sieben Dateien mit 129 Fällen schon mit `@spec` (`blf-policy` sechs mit 124, `blf-model-tests` eine mit 5), 23
Dateien mit 270 Fällen mit Kennung im Kommentar (`blf-policy` 18 mit 227, `blf-model-tests` 5 mit 43) und acht Dateien
mit 22 Fällen ohne Kennung (`blf-policy` 4 mit 8, `blf-model-tests` 4 mit 14); dazu fünf Hilfsdateien ohne Fall in
`blf-policy`. Ist ein Lauf zu klein für 421 Fälle, teilt der Planner nach Modul.

**Übernimmt:** `slice-410` (der Teil, den §3 nennt; die übrigen Teile tragen die Slices der Welle, die §3 in der
Tabelle der Abgrenzung nennt).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Fälle und keine geänderten Assertions — der Slice ändert nur Kommentare und KDoc
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5); Lücken zeigt die Matrix,
  die Fälle tragen Fall-Slices des Planners.
- Kein Tag für eine Kennung, die der Fall nicht prüft, und kein Tag für Lücken, die ein anderer Slice als Ist ohne
  Festlegung führt — ein Tag behauptete einen Nachweis, den es nicht gibt.
- Keine Tags in den fünf Dateien ohne Fall (`DecisionFixture.kt`, `GuardFixture.kt`, `ModelFixture.kt`,
  `ModelReadings.kt`, `OwnAdvantageModel.kt`) — sie sind Hilfsdateien; ein Tag an einer Klasse ohne Fall gilt für keinen
  Fall und das Werkzeug meldet ihn als Hinweis.
- Keine Zuordnung für Fälle, deren Kommentar keine Kennung nennt — das ist kein Umformen, sondern ein neues Urteil
  gegen den Wortlaut der Spezifikation; die Fälle der Test-Slices tragen ihre Tags selbst, der Rest bleibt unter *Ohne
  Nachweis* sichtbar, und §7 nennt je Datei die Zahl der Fälle ohne Kennung.
- Kein strenger Modus und keine Formprüfung in `make gates` — die Entscheidung darüber ist der erste
  Re-Evaluierungs-Trigger der ADR und folgt der Closure des letzten Nachtag-Slice, nicht ihr voraus.
- Kein Umbenennen von Fällen — die Kennung gehört in das KDoc, nicht in den Namen; ein umbenannter Fall wäre für `make
  umzugsbilanz` ein Wegfall.
- Keine Testquellen anderer Module und keine Quellsätze `integration` und `durchstich` — jede Gruppe hat einen eigenen
  Slice (Tabelle in §3), damit sich die Läufe nicht überschneiden.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Umformen: Die Testquellen von `blf-policy` und `blf-model-tests` nennen keine Kennung aus Lastenheft oder
      Spezifikation mehr allein im Kommentar, wo der Fall sie prüft; jede Ausnahme (Kennung ohne Prüfung, Fall ohne
      Kennung) steht mit Datei in §7.
- [ ] Matrix: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form
      ([Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); die Matrix liegt mit Commit vor, erzeugt nach
      dem letzten Merge von `main` in den Zweig.
- [ ] `make gates` grün; die Stempel der berührten Einheiten sind committet (`AGENTS.md` §3.8) und `make
      stempel-check` nennt keine Einheit ohne gültigen Stempel; `make umzugsbilanz` meldet keinen Wegfall.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Testquellen (`src/test`) von `blf-policy` und `blf-model-tests` | update | Tag-Form nach Nr. 1 und 5 der ADR; nur KDoc und Kommentare |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert (`AGENTS.md` §3.8) |

Abgrenzung je Modul — neue Fälle trägt der Test-Slice, den Bestand dieser Slice:

| Modul | Neue Fälle: Test-Slice (Tag-Pflicht in seinem Plan) | Bestand: dieser Slice | Start dieses Moduls |
|---|---|---|---|
| `blf-policy` | [slice-411](../done/slice-411-jede-lese-regel-des-modellberichts-in-beiden-richtungen-belegen.md) (`done/`), Slices aus wave-004-kern zur Policy (slice-364, slice-365, slice-366, slice-375 bis slice-378, slice-415) | Fälle, die nach deren Closure noch keinen Tag tragen | jetzt für Dateien ohne offenen Test-Slice |
| `blf-model-tests` | [slice-411](../done/slice-411-jede-lese-regel-des-modellberichts-in-beiden-richtungen-belegen.md) (`done/`) | Fälle, die heute keinen Tag tragen | jetzt |

**Dateien des Gegenstands** — gemessen am Stand von `main` (`3715130c8`, 2026-12-13) mit `git ls-files` über den
Verzeichnissen `src/test` von `blf-policy` und `blf-model-tests` (`.kt` und `.java`); Fälle sind die Zeilen mit `@Test`,
`@TestFactory`, `@ParameterizedTest` oder `@RepeatedTest` am Zeilenanfang, Kennungen die `LH-`, `SPEC-` und
Katalog-Kennungen im Text der Datei. Summe: 38 Dateien mit Fall (421 Fälle), davon 7 mit `@spec` (129 Fälle), 23 mit
Kennung im Kommentar (270) und 8 ohne Kennung (22); 5 Hilfsdateien ohne Fall. Der Lauf misst am Start neu (Schritt 12
von `implement-slice.md`); weicht die Messung ab, gilt sie, und §1 und die DoD ziehen im selben Commit nach.

| Modul | Datei | Fälle | `@spec`-Zeilen | Kennungen im Kommentar | erwartete Festlegungen |
|---|---|---|---|---|---|
| blf-policy | `AssignmentEndComparisonTest.kt` | 6 | 0 | SPEC-386 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `ChangeEvaluationGuardTest.kt` | 12 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) SPEC-186 SPEC-382 SPEC-385 SPEC-386 SPEC-388 SPEC-460 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `ChangeKindGuardTest.kt` | 20 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-385 SPEC-386 SPEC-388 SPEC-389 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `DecisionFixture.kt` | 0 | — | SPEC-382 SPEC-385 SPEC-388 SPEC-463 | kein Fall, kein Tag-Ziel |
| blf-policy | `GrantPolicyTest.kt` | 4 | 0 | — | am Start zu messen |
| blf-policy | `GuardFixture.kt` | 0 | — | SPEC-388 | kein Fall, kein Tag-Ziel |
| blf-policy | `GuardPreviewTest.kt` | 13 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-386 SPEC-388 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `ModelCaseReadTest.kt` | 27 | 14 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-253 SPEC-254 SPEC-308 SPEC-382 SPEC-383 SPEC-384 SPEC-385 SPEC-387 SPEC-388 SPEC-460 SPEC-463 | Tags vorhanden; Rest am Start zu messen |
| blf-policy | `ModelCaseReadingTest.kt` | 10 | 1 | SPEC-387 | Tags vorhanden; Rest am Start zu messen |
| blf-policy | `ModelCaseStateTest.kt` | 4 | 0 | SPEC-384 SPEC-388 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `ModelConditionMatrixTest.kt` | 10 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-340 SPEC-385 SPEC-460 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `ModelConditionNestingTest.kt` | 1 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-340 SPEC-385 SPEC-460 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `ModelDecisionTest.kt` | 32 | 1 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-186 SPEC-382 SPEC-384 SPEC-385 SPEC-460 | Tags vorhanden; Rest am Start zu messen |
| blf-policy | `ModelDuplicateReadingTest.kt` | 4 | 1 | SPEC-387 | Tags vorhanden; Rest am Start zu messen |
| blf-policy | `ModelFixture.kt` | 0 | — | SPEC-384 SPEC-387 SPEC-388 SPEC-463 | kein Fall, kein Tag-Ziel |
| blf-policy | `ModelPackageReadTest.kt` | 34 | 8 | SPEC-006 SPEC-027 SPEC-186 SPEC-308 SPEC-383 SPEC-384 SPEC-387 SPEC-388 SPEC-460 SPEC-463 | Tags vorhanden; Rest am Start zu messen |
| blf-policy | `ModelPathDecisionTest.kt` | 21 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-043 SPEC-172 SPEC-208 SPEC-382 SPEC-384 SPEC-385 SPEC-390 SPEC-391 SPEC-460 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `ModelPathTest.kt` | 1 | 0 | — | am Start zu messen |
| blf-policy | `ModelReadings.kt` | 0 | — | SPEC-387 | kein Fall, kein Tag-Ziel |
| blf-policy | `ModelRuleReadingTest.kt` | 17 | 1 | SPEC-387 | Tags vorhanden; Rest am Start zu messen |
| blf-policy | `ModelViolationReportTest.kt` | 22 | 0 | SPEC-387 SPEC-463 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `MutationConditionMatrixTest.kt` | 10 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-186 SPEC-340 SPEC-385 SPEC-386 SPEC-460 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `MutationConditionReaderTest.kt` | 7 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-001 SPEC-172 SPEC-385 SPEC-386 SPEC-460 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `MutationModelComparisonTest.kt` | 3 | 0 | SPEC-386 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `OwnAdvantageCommandTest.kt` | 9 | 0 | SPEC-386 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `OwnAdvantageModel.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| blf-policy | `OwnAdvantageSourcesTest.kt` | 54 | 0 | SPEC-386 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `PolicyGraphEdgeTest.kt` | 1 | 0 | POL-E2E-001 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `ProcessRuleDecisionTest.kt` | 1 | 0 | — | am Start zu messen |
| blf-policy | `RightsChangeGuardTest.kt` | 17 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) SPEC-386 SPEC-388 SPEC-392 SPEC-441 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `RightsRelevanceTest.kt` | 2 | 0 | SPEC-386 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `TenantModelPolicyTest.kt` | 15 | 0 | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) SPEC-041 SPEC-382 SPEC-384 SPEC-385 SPEC-388 SPEC-393 | wie Spalte davor; Stelle am Start zu messen |
| blf-policy | `TypeQuestionPrecedenceTest.kt` | 2 | 0 | — | am Start zu messen |
| blf-model-tests | `ApprovalTupleTest.kt` | 2 | 0 | SPEC-464 | wie Spalte davor; Stelle am Start zu messen |
| blf-model-tests | `AuditJsonTest.kt` | 4 | 0 | SPEC-268 | wie Spalte davor; Stelle am Start zu messen |
| blf-model-tests | `AuditStoredGroupsTest.kt` | 7 | 0 | SPEC-123 SPEC-268 SPEC-352 | wie Spalte davor; Stelle am Start zu messen |
| blf-model-tests | `AuditSupplementTest.kt` | 3 | 0 | — | am Start zu messen |
| blf-model-tests | `CanonicalJsonTest.kt` | 4 | 0 | — | am Start zu messen |
| blf-model-tests | `CorrelationIdFormTest.kt` | 1 | 0 | — | am Start zu messen |
| blf-model-tests | `JsonReaderTest.kt` | 6 | 0 | — | am Start zu messen |
| blf-model-tests | `NumericExpressionsTest.kt` | 16 | 0 | SPEC-460 | wie Spalte davor; Stelle am Start zu messen |
| blf-model-tests | `PolicyExpressionPartsTest.kt` | 5 | 1 | SPEC-387 | Tags vorhanden; Rest am Start zu messen |
| blf-model-tests | `RulePackageReaderTest.kt` | 14 | 0 | SPEC-463 SPEC-464 | wie Spalte davor; Stelle am Start zu messen |

Kosten der Läufe: Eingang einer Test-Einheit sind die Verzeichnisse der Projekte, die Gradle in ihrem Klassenpfad
nennt ([`docs/developer/bauen-und-testen.md`](../../../developer/bauen-und-testen.md) §Stempel der Test-Tasks). Ein
Kommentar in `src/test` ändert damit den Hash der Einheit des Moduls und jeder Einheit, die das Projekt im Klassenpfad
nennt; `make test` fährt sie, statt zu übernehmen, und `make gates` schreibt neue Stempel. Das ist der erwartete
Stand, nicht belegt; der Lauf nennt je Einheit `gelaufen` oder `uebernommen`. Eine Integrationseinheit, deren Hülle
das Modul einschließt, ist danach ohne gültigen Stempel; `make stempel-check` nennt sie, und die Closure fährt `make
integration-test` mit Docker. Jedes Bestandsmodul ohne Docker-Bedarf bleibt bei `make test`.

- Vorgehen nach Nr. 5 der ADR, je Datei: Kennung im KDoc der Klasse oder des Falls wird `@spec`, der Unterpunkt bleibt
  Freitext; eine Kennung im Zeilenkommentar im Rumpf wandert als `@spec` an das KDoc des Falls; ein Fall, der die
  Festlegung nicht prüft, bekommt den Tag nicht. Ein Tag an der Klasse gilt für jeden Fall (Nr. 1 e)); prüfen
  verschiedene Fälle verschiedene Festlegungen, sitzt der Tag am Fall.
- Das Review liest jeden Tag, der aus einem Zeilenkommentar an das KDoc wandert, vollständig gegen den Wortlaut der
  Festlegung, den Rest stichprobenweise je Datei (`AGENTS.md` §3.7, letzter Absatz). Satztabelle und Zustandsraum der
  DoD eines Test-Slice entfallen hier: Der Slice schreibt keinen Fall, er formt Kommentare um; das Review hält die
  Zuordnung Tag → Festlegung gegen den Wortlaut.
- Erkennung: Fall und Klasse liefert `tools/repo/umzugsbilanz.sh`; `make spec-abdeckung` nennt einen Tag an einer
  Klasse ohne Fall als Hinweis und einen Tag vor keinem Ziel als Befund `ohne-ziel`.
- Messung am Start: Zahl der Dateien, Fälle und Kennungen je Modul, mit `grep` über die Quellen; trägt der Lauf sie
  nicht, teilt der Planner nach Modulen (§4).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
ist `Accepted`, `make spec-abdeckung` und sein Selbsttest liegen auf `main`;
[slice-411](../done/slice-411-jede-lese-regel-des-modellberichts-in-beiden-richtungen-belegen.md) liegt in `done/`; die
Test-Slices der Policy (slice-364, slice-365, slice-366, slice-375 bis slice-378, slice-415) liegen in `open/` und
halten diesen Slice nicht auf, solange keiner in `in-progress/` liegt. Für eine Datei, die einer von ihnen in
`in-progress/` ändert, wartet das Umformen auf dessen Closure (Rückführung unten). Kein Slice in `in-progress/` ändert
Testdateien eines Moduls dieser Gruppe in großem Umfang.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Umformen und sein Review passen nicht in einen Lauf;
  dann teilt der Planner die Gruppe nach Modulen.
- `in-progress` → `open` (blockiert): Ein Slice in `in-progress/` ändert Testdateien eines Moduls dieser Gruppe in
  großem Umfang; das Umformen dieses Moduls wartet auf dessen Closure.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

`make spec-abdeckung` endet ohne Befund der Form, die Matrix liegt mit Commit vor, und `make gates` ist grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Tag an der Klasse gilt für jeden ihrer Fälle
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 e)); eine Klasse, deren
  Fälle verschiedene Festlegungen prüfen, meldet Nachweise, die einzelne Fälle nicht tragen. Das Umformen setzt den
  Tag dann an die Fälle statt an die Klasse.
- Der Slice ändert den Eingang vieler Einheiten (§3, Kosten der Läufe); `make gates` fährt sie alle.
- Die Matrix im Repo ist nach einem Merge von `main` veraltet (`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`): Ein
  Merge-Konflikt dort wird nie von Hand gelöst, die Matrix wird neu erzeugt.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Kommentare
in Testquellen, Stempel und die Matrix dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name, das Review liest ihn
gegen den Wortlaut; `BEO-ALL/zusage-ohne-prueffall` — die Matrix macht sie sichtbar;
`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` — die Matrix wird nach dem letzten Merge von `main` neu erzeugt.

Alle berührten Sub-Areas GF.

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

**Berührte Spec-Stellen:** [`SPEC-545`](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 12.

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
Bestand liegt bei 38 Testdateien mit 422 Fällen (`blf-policy` 28 Dateien mit 360 Fällen, `blf-model-tests` 10 mit 62).
Sieben Dateien mit 130 Fällen haben bereits mindestens einen Tag (`blf-policy` sechs mit 125, `blf-model-tests` eine
mit 5).
21 weitere Dateien mit 264 Fällen nennen eine Kennung im Kommentar (`blf-policy` 18 mit 227, `blf-model-tests` drei
mit 37). Zehn Dateien mit 28 Fällen haben keine Kennung im Kommentar (`blf-policy` vier mit 8, `blf-model-tests` sechs
mit 20). Dazu kommen sechs Hilfsdateien ohne Fall in `blf-policy`. Ist ein Lauf zu klein für 422 Fälle, teilt der
Planner nach Modul.

**Übernimmt:** `slice-410` (der Teil, den §3 nennt; die übrigen Teile tragen die Slices der Welle, die §3 in der
Tabelle der Abgrenzung nennt).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Fälle und keine geänderten Assertions — der Slice ändert nur Kommentare und KDoc
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5); Lücken zeigt die Matrix,
  die Fälle tragen Fall-Slices des Planners.
- Kein Tag für eine Kennung, die der Fall nicht prüft, und kein Tag für Lücken, die ein anderer Slice als Ist ohne
  Festlegung führt — ein Tag behauptete einen Nachweis, den es nicht gibt.
- Keine Tags in den sechs Dateien ohne Fall (`DecisionFixture.kt`, `GuardFixture.kt`, `ModelFixture.kt`,
  `ModelNeighbors.kt`, `ModelReadings.kt`, `OwnAdvantageModel.kt`) — ihre Klassen liefern Aufbau und Hilfsfunktionen.
  Ein Klassentag ohne Fall ergibt einen Hinweis des Werkzeugs.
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

- [x] Umformen: Die Testquellen von `blf-policy` und `blf-model-tests` nennen keine Kennung aus Lastenheft oder
      Spezifikation mehr allein im Kommentar, wo der Fall sie prüft; §7 nennt je Datei die verbleibenden Fälle ohne Tag
      und die Kennungen, die der vorhandene Fall nicht belegt.
- [x] Matrix: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form
      ([Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); die Matrix liegt mit Commit vor, erzeugt nach
      dem letzten Merge von `main` in den Zweig.
- [x] `make gates` grün; die Stempel der berührten Einheiten sind committet (`AGENTS.md` §3.8) und `make
      stempel-check` nennt keine Einheit ohne gültigen Stempel; `make umzugsbilanz` meldet keinen Wegfall.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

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

**Dateien des Gegenstands** — gemessen am Hauptzweigstand `1c42bd929` mit `git ls-files` über `src/test` beider
Module (`.kt` und `.java`). Die Fallzahl zählt Fall-Annotationen. Die Kennungen erfassen KDoc, Block- und
Zeilenkommentare.
Am Start hat `ModelCaseReadingTest.kt` einen weiteren Fall und `ModelNeighbors.kt` ist Teil des Quellsatzes.
Kennungen allein in Testnamen liegen außerhalb der Umformung. Die Fallzahl je Datei bezeichnet ihren ganzen Bestand.
Die Spalte der Tag-Zeilen zählt die Basis vor dem Umformen. Die letzte Spalte hält den Abgleich der Nacharbeit.

| Modul | Datei | Fälle | `@spec`-Zeilen | Kennungen im Kommentar | erwartete Festlegungen |
|---|---|---|---|---|---|
| blf-policy | `AssignmentEndComparisonTest.kt` | 6 | 0 | SPEC-386 | SPEC-386 Nr. 7 b) an der Klasse. Jeder Fall prüft, wann ein Verbotsname ab dem Prüfzeitpunkt entfällt oder fortbesteht. |
| blf-policy | `ChangeEvaluationGuardTest.kt` | 12 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) SPEC-186 SPEC-382 SPEC-385 SPEC-386 SPEC-388 SPEC-460 | SPEC-386 am jeweiligen Vergleich; SPEC-385 und SPEC-460 an Auswertung und Typen; SPEC-186 an der Arithmetik. Die Guard-Ausgänge und die Übergabe der Kandidaten zählen nach SPEC-388; der Kandidatenfall bestimmt den Wert nicht. |
| blf-policy | `ChangeKindGuardTest.kt` | 20 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-385 SPEC-386 SPEC-388 SPEC-389 | SPEC-386 für Aufwand, Vorrang, verglichene Sichten und Vorschläge; SPEC-384 Nr. 2 g) für die Prozessregel im Guard. Verglichen werden Aufwandgrenzen und beim frühen Abbruch nur Dokumente desselben Typs. |
| blf-policy | `DecisionFixture.kt` | 0 | 0 | SPEC-382 SPEC-385 SPEC-388 SPEC-463 | Hilfsdatei ohne Fall |
| blf-policy | `GrantPolicyTest.kt` | 4 | 0 | — | keine Kennung im Kommentar |
| blf-policy | `GuardFixture.kt` | 0 | 0 | SPEC-388 | Hilfsdatei ohne Fall |
| blf-policy | `GuardPreviewTest.kt` | 13 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-386 SPEC-388 | SPEC-386 zum Vorfilter, Vergleich und gemeinsamen Aufwand; SPEC-388 zu Auswertung der gelieferten Vorschauergebnisse und zu übergebenen Auswahlen. Die Vorschauwerte, Fehlerantworten und der Vorschauanteil stammen aus dem Double. |
| blf-policy | `ModelCaseReadTest.kt` | 27 | 14 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-253 SPEC-254 SPEC-308 SPEC-382 SPEC-383 SPEC-384 SPEC-385 SPEC-387 SPEC-388 SPEC-460 SPEC-463 | SPEC-388 zur Ausgabe von checkCandidate; SPEC-384 und SPEC-387 zu Prüffallform, Ergebnis und Bericht. SPEC-463 Nr. 1 a) am Gegenfall mit Leerzeichen in der Prozess-Paketkennung. SPEC-382 Nr. 1 h) am geprüften Ressourcenformat der Prüffälle. |
| blf-policy | `ModelCaseReadingTest.kt` | 11 | 1 | SPEC-387 | vorhandener Klassentag SPEC-387 Nr. 9 b) (4) |
| blf-policy | `ModelCaseStateTest.kt` | 4 | 0 | SPEC-384 SPEC-388 | SPEC-388 zu find, page, count und relations der bereits aufgebauten Sicht. Der relations-Fall beobachtet den ausgegebenen Ruhenswert der vorbereiteten CaseEdge; die Umwandlung der Datei in eine Ausgangslage prüft er nicht. |
| blf-policy | `ModelConditionMatrixTest.kt` | 10 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-340 SPEC-385 SPEC-460 | SPEC-460 zu Argumenten, SPEC-385 zur ausgewerteten Bedingung, SPEC-340 zum unbestimmten Wert. Die Einzel- und Paarmatrizen vergleichen tatsächlichen und erwarteten Ausgang für die eingetragenen Stände. |
| blf-policy | `ModelConditionNestingTest.kt` | 1 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-340 SPEC-385 SPEC-460 | SPEC-460 Nr. 10 a), b), c) und e) für das vorhandene Ergebnis, Fehler in Argumenten und den fehlenden Wert unter not; SPEC-340 für unbestimmte Werte, SPEC-385 für die Policy-Ausgänge. Der Stand FEHLT unter isNull und beiden coalesce-Positionen ist ausgeschlossen. |
| blf-policy | `ModelDecisionTest.kt` | 32 | 1 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-186 SPEC-382 SPEC-384 SPEC-385 SPEC-460 | SPEC-385 je beobachteter Entscheidungsregel, SPEC-384 zur angewendeten Modellstruktur; SPEC-186 und SPEC-460 zur Ausdrucksauswertung. identity.active und die Prozessfrage ohne Principal liefert das Fixture. Die fehlende und die unbekannte Zielreferenz führen im betreffenden Fall zu einem der zugelassenen Verweigerungsausgänge. |
| blf-policy | `ModelDuplicateReadingTest.kt` | 4 | 1 | SPEC-387 | vorhandener Klassentag SPEC-387 Nr. 9 b) (4) |
| blf-policy | `ModelFixture.kt` | 0 | 0 | SPEC-384 SPEC-387 SPEC-388 SPEC-463 | Hilfsdatei ohne Fall |
| blf-policy | `ModelNeighbors.kt` | 0 | 0 | SPEC-387 | Hilfsdatei ohne Fall |
| blf-policy | `ModelPackageReadTest.kt` | 34 | 8 | SPEC-006 SPEC-027 SPEC-186 SPEC-308 SPEC-383 SPEC-384 SPEC-387 SPEC-388 SPEC-460 SPEC-463 | SPEC-388 zur Inhaltsprüfung, SPEC-384, SPEC-387 und SPEC-463 zu Paketform, Modell und Bericht; übrige Kennungen je Fall. Das positive Quellenbeispiel belegt die Annahme der eingesetzten Quellen, die übrigen Principal-Quellen sind ausgeschlossen. |
| blf-policy | `ModelPathDecisionTest.kt` | 21 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-043 SPEC-172 SPEC-208 SPEC-382 SPEC-384 SPEC-385 SPEC-390 SPEC-391 SPEC-460 | SPEC-385 zur Wegauswertung und ihren Grenzen; SPEC-390, SPEC-391, SPEC-208, SPEC-043 an den jeweiligen Grenzen; SPEC-384 zum Wiederholungsmaß; SPEC-382 an Datenfehlern, SPEC-172 an der Knotenzählung. Der NEW-Aufwand betrifft die geprüfte vorgeschlagene Beziehung. |
| blf-policy | `ModelPathTest.kt` | 1 | 0 | — | keine Kennung im Kommentar |
| blf-policy | `ModelReadings.kt` | 0 | 0 | SPEC-387 | Hilfsdatei ohne Fall |
| blf-policy | `ModelRuleReadingTest.kt` | 17 | 1 | SPEC-387 | vorhandener Klassentag SPEC-387 Nr. 9 b) (4) |
| blf-policy | `ModelViolationReportTest.kt` | 22 | 0 | SPEC-387 SPEC-463 | SPEC-387 am Klassen-KDoc: Jeder Fall prüft die Liste der Verstöße mit Feldpfaden; die Formprobe aus SPEC-463 beobachtet unlesbares JSON und doppelte Schlüssel. |
| blf-policy | `MutationConditionMatrixTest.kt` | 10 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-186 SPEC-340 SPEC-385 SPEC-386 SPEC-460 | SPEC-386 zum Vergleich, SPEC-385 zur Auswertung und Aufwandzählung, SPEC-340 zum unbestimmten Wert, SPEC-460 und SPEC-186 zu Zahlen bzw. Arithmetik. Die 38-Stellen-Grenze aus SPEC-460 Nr. 7 a) zählt an Rechenergebnissen, nicht an gelesenen Werten. |
| blf-policy | `MutationConditionReaderTest.kt` | 7 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) SPEC-001 SPEC-172 SPEC-385 SPEC-386 SPEC-460 | SPEC-386 zum Restausdruck und Vergleich, SPEC-385 zu fehlenden Werten; SPEC-460 und SPEC-172 an Auswertungs- und Aufwandfällen. Direkte Fälle der Werteprüfung beobachten Werte und Schritte, keine veröffentlichte Guard-Grenze. |
| blf-policy | `MutationModelComparisonTest.kt` | 3 | 0 | SPEC-386 | SPEC-386 Nr. 4 e) an der Klasse. Der erste Fall prüft die neu angelegte Identität als i, die beiden Gegenstände danach sind entfernte x. |
| blf-policy | `OwnAdvantageCommandTest.kt` | 9 | 0 | SPEC-386 | SPEC-386 Nr. 4 an der Klasse. Jeder Fall vergleicht ein vorbereitetes Delta je Guard-Aufruf. Die Einzelfall-Tags nennen der Prüfung zugrundeliegende Wege, relevante Objekte oder Abweisung. |
| blf-policy | `OwnAdvantageModel.kt` | 0 | 0 | — | Hilfsdatei ohne Fall |
| blf-policy | `OwnAdvantageSourcesTest.kt` | 54 | 0 | SPEC-386 | SPEC-386 Nr. 4 und 5 an der Klasse. Der Guard entscheidet über vorbereitete Änderungen für die vom Double gelieferten Identitäten. Die Fälle beobachten weder die Erzeugung des Deltas noch die Auflösung der Person durch das IAM-Modul. |
| blf-policy | `PolicyGraphEdgeTest.kt` | 1 | 0 | POL-E2E-001 | kein Tag; der Unit-Fall prüft ruhende und fremde Kanten, die Katalogverweise beschreiben den verwendeten Modellaufbau |
| blf-policy | `ProcessRuleDecisionTest.kt` | 1 | 0 | — | keine Kennung im Kommentar |
| blf-policy | `RightsChangeGuardTest.kt` | 17 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) SPEC-386 SPEC-388 SPEC-392 SPEC-441 | SPEC-386 und SPEC-388 am beobachteten Guard-Ergebnis je Fall, SPEC-392 am Standardbudget. Das Double gibt die Zuordnung vor. Die Serie weiterer Delta-Bestandteile im Kontext PROCESSING erhält keinen Tag für das reine Beenden einer Zuweisung. |
| blf-policy | `RightsRelevanceTest.kt` | 2 | 0 | SPEC-386 | SPEC-386 Nr. 1 für Attributquellen an der Klasse und am Fall für die Zusammenfassung der Sperrwahl. Beide Fälle beobachten Rückgabedaten aus dem aktiven Modell; die Sperrnahme nach Nr. 6 bleibt außerhalb der Resultate. |
| blf-policy | `TenantModelPolicyTest.kt` | 15 | 0 | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) SPEC-041 SPEC-382 SPEC-384 SPEC-385 SPEC-388 SPEC-393 | SPEC-382, SPEC-384, SPEC-385, SPEC-388, SPEC-393 und SPEC-041 je geprüfter Zusage zu Stand, Mandant, Frist und Entscheidung. Ladefehler und Fristfehler liefern die Doubles. Der deleteTenant-Fall beobachtet nur den anderen Mandanten. |
| blf-policy | `TypeQuestionPrecedenceTest.kt` | 2 | 0 | — | keine Kennung im Kommentar |
| blf-model-tests | `ApprovalTupleTest.kt` | 2 | 0 | — | keine Kennung im Kommentar; SPEC-464 im Testnamen |
| blf-model-tests | `AuditJsonTest.kt` | 4 | 0 | — | keine Kennung im Kommentar; SPEC-268 im Testnamen |
| blf-model-tests | `AuditStoredGroupsTest.kt` | 7 | 0 | SPEC-123 SPEC-268 SPEC-352 | SPEC-123 zur Rekonstruktion aus gültiger Speicherung, zu den Zeitpunkten und der Anzahl in der Projektion sowie zum Weglassen der leeren Liste. SPEC-268 zur Zeitdarstellung, SPEC-352 zur Rekonstruktion mit `installationId` aus dem Kopf. Der separate `policyChange`-Codec trägt die Feldform nach SPEC-123 Sicherheitsrichtlinie. Die beiden negativen Mandanten-Codec-Fälle zählen nach §7 als Fälle ohne Tag. |
| blf-model-tests | `AuditSupplementTest.kt` | 3 | 0 | — | keine Kennung im Kommentar |
| blf-model-tests | `CanonicalJsonTest.kt` | 4 | 0 | — | keine Kennung im Kommentar |
| blf-model-tests | `CorrelationIdFormTest.kt` | 1 | 0 | — | keine Kennung im Kommentar |
| blf-model-tests | `JsonReaderTest.kt` | 6 | 0 | — | keine Kennung im Kommentar |
| blf-model-tests | `NumericExpressionsTest.kt` | 16 | 0 | SPEC-460 | SPEC-460 je Fall zur geprüften Form, Signatur oder Auswertung. Der Vergleichsfall prüft den Zahlenwert und die Textgleichheit, nicht die Signaturprüfung des Lesers. |
| blf-model-tests | `PolicyExpressionPartsTest.kt` | 5 | 1 | SPEC-387 | vorhandenen Tag SPEC-387 nutzen |
| blf-model-tests | `RulePackageReaderTest.kt` | 14 | 0 | SPEC-464 | SPEC-464 an Fällen, die den Digest und die ausgewertete DECIDE-Regel mit Prozessschritten aus dem Beispiel prüfen. Die vorbereitete Datei liefert die Eingabe, der erwartete Digest und die gelesenen Teile sind Orakel. |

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
- Gelesen wurden die Festlegungen in der Dateitabelle gegen Aufbau und Zusage der Fälle. Katalogverweise des
  Graphmodells bleiben Kontext, soweit der Fall nur eine Graphkante prüft. Verweise in Testnamen bleiben im Namen.

**Nacharbeit zur Finding-Klasse „Tag nennt mehr, als der Fall prüft“.** Die Tabelle hält für die geänderten
Testdateien die Reichweite der Tags gegen die Rümpfe fest. Für Klassentags war jeder Empfänger Gegenstand des Abgleichs.
Bei Tags mit mehreren Teilregeln waren die Teilregeln einzeln Gegenstand des Abgleichs. Betrachtet wurden auch
nur im Fixture gesetzte Zustände, Ergebnisse eines Doubles und Verzweigungen, die einen Vergleich auslassen. §7
nennt die Fälle ohne Tag sowie die Zuordnungen, die auf die tatsächlich beobachtete Zusage begrenzt sind.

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

**Fälle ohne Tag nach der Umformung.**

| Modul | Datei | Fälle | Grund |
|---|---|---|---|
| blf-policy | `GrantPolicyTest.kt` | 4 | Kommentar ohne Kennung |
| blf-policy | `ModelPathTest.kt` | 1 | Kommentar ohne Kennung |
| blf-policy | `ModelDecisionTest.kt` | 1 | Die unvollständige Relationsfrage und die Frage mit unbekanntem Ziel werden verweigert. Der Fall beobachtet weder die Erzeugung einer vollständigen Frage noch vergleicht er das Ergebnis bei einem fremden Ziel. |
| blf-policy | `PolicyGraphEdgeTest.kt` | 1 | Katalogverweise beschreiben den Modellkontext. Die Assertions prüfen die Wirkung ruhender und fehlender Kanten beim Lesen, weder Rolle und zeitabhängige Änderung im vollständigen POL-E2E-001 noch die übrigen referenzierten Katalogfälle. |
| blf-policy | `ProcessRuleDecisionTest.kt` | 1 | Kommentar ohne Kennung |
| blf-policy | `TypeQuestionPrecedenceTest.kt` | 2 | Kommentar ohne Kennung |
| blf-policy | `RightsChangeGuardTest.kt` | 1 | Die Probe mit zusätzlichen Deltas im Kontext `PROCESSING` enthält keine Handelnden. Sie belegt keinen Vorteilsvergleich beim Entfallen eines Verbotsnamens nach SPEC-386 Nr. 7 b) und prüft keine der Aufrufphasen des Guards nach SPEC-388 Nr. 1 a). |
| blf-policy | `TenantModelPolicyTest.kt` | 1 | `deleteTenant` wird zweimal aufgerufen, doch die einzige Entscheidung gilt dem anderen Mandanten. Die Assertions beobachten die Entfernung der Festlegungen nach SPEC-382 Nr. 1 g) und ihre idempotente Wiederholung am betroffenen Mandanten nicht. |
| blf-model-tests | `ApprovalTupleTest.kt` | 2 | Kommentar ohne Kennung; SPEC-464 steht allein im Testnamen |
| blf-model-tests | `AuditJsonTest.kt` | 4 | Kommentar ohne Kennung; SPEC-268 steht allein im Testnamen |
| blf-model-tests | `AuditStoredGroupsTest.kt` | 2 | Der Lesecodec des Mandanten-Supplements wirft für unbekannte oder fehlende Felder, eine großgeschriebene UUID, explizites `null` und ungültige Gruppen- oder Listenformen `IllegalArgumentException`. Die Proben enden beim Codec. |
| blf-model-tests | `AuditSupplementTest.kt` | 3 | Kommentar ohne Kennung |
| blf-model-tests | `CanonicalJsonTest.kt` | 4 | Kommentar ohne Kennung |
| blf-model-tests | `CorrelationIdFormTest.kt` | 1 | Kommentar ohne Kennung |
| blf-model-tests | `JsonReaderTest.kt` | 6 | Kommentar ohne Kennung |
| blf-model-tests | `RulePackageReaderTest.kt` | 12 | SPEC-464 an Fällen, die den Digest und die ausgewertete DECIDE-Regel mit Prozessschritten aus dem Beispiel prüfen. Die vorbereitete Datei liefert die Eingabe, der erwartete Digest und die gelesenen Teile sind Orakel. |

**Kennungen im Kontext.** Die Hilfsdateien in §1 haben keinen Testfall. Die folgenden Verweise stehen für einen
Aufbau, einen anderen Testgegenstand oder eine Grenze der beobachteten Zusage.

- `ChangeEvaluationGuardTest.kt`: SPEC-460 Nr. 3 b) erklärt beim Typfehler den Aufbau mit offenen Quellen;
  der Wächterfall erzeugt kein ungültiges Listenargument für `containsItem`.
- `ModelCaseReadTest.kt`: Die Prozessfrage mit `a b` wird am Feld `process.packageId` abgewiesen. Dieser Gegenfall
  trägt SPEC-463 Nr. 1 a). Der Verweis auf SPEC-460 Nr. 3 b) beim Principal ohne Eintrag beschreibt die Grenze für
  `principal.systemRoles`.
- `ModelDecisionTest.kt`: Die Verweise im Klassen-KDoc auf Grenzen und ruhende Beziehungen benennen die Fälle in
  `ModelPathDecisionTest.kt`. Die Auswertung von `principal.issuer` belegt keine weiteren Principal-Attribute.
- `ModelPackageReadTest.kt`: Zu SPEC-460 Nr. 3 b) benennt der Tag die im Test enthaltenen Quellen.
  `principal.principalId`, `principal.principalType` und `principal.systemRoles` bleiben die Grenze des Falls.
- `MutationConditionMatrixTest.kt` und `MutationConditionReaderTest.kt`: Der Verweis auf
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) gilt für den Einsatz im Wächter.
  Die direkten Vergleiche prüfen Auswertungswerte und gezählte Schritte. Eine Ablehnung an der veröffentlichten
  Grenze prüfen unter anderem die Fälle in `ChangeEvaluationGuardTest.kt` und `RightsChangeGuardTest.kt`.
- `MutationConditionReaderTest.kt`: SPEC-001 beschreibt den Typ des Aufbaus. Der Fall ordnet vorbereitete
  `DATETIME`-Werte nach SPEC-460 Nr. 6 und prüft keine Konvertierung nach UTC.
- `OwnAdvantageSourcesTest.kt`: Die Fälle erhalten vorbereitete Änderungen in der Form des Wächteraufrufs. Sie
  prüfen dessen Ergebnis für die Identitäten und Beziehungen, nicht die Erzeugung des Deltas in der Engine.
- `RightsRelevanceTest.kt`: SPEC-386 Nr. 6 ist der Verbraucher der Zusammenfassung. Die Assertions prüfen
  `mutationModel` und `activeReadReferences`, keine Sperrnahme oder Sperrreihenfolge.

**Grenzen der Zuordnung nach der Nacharbeit.**

| Datei | Ausführung und Grenze der Tags |
|---|---|
| `ChangeEvaluationGuardTest.kt` | `Kandidaten der Vorschau nennen jedes gelesene x` prüft die übergebene Auswahl nach SPEC-388 Nr. 1 d). Das Double meldet keine Werte. Bestimmung aus gespeicherten Eingaben nach SPEC-386 Nr. 4 g) entfällt als Tag. Ausnahmen der Sicht und Vertrags-Doubles prüft der Fall am Guard nach SPEC-388 Nr. 1 a); die Fehlerabbildung von `decide` nach SPEC-382 Nr. 1 b) liegt außerhalb des Falls. |
| `GuardPreviewTest.kt` | Bei `berechneter Wert subject bleibt in der Vorpruefung offen` liefert das Double die Werte mit `pending = false`. Getaggt bleibt der Vorfilter samt Verwendung der Vorschau nach SPEC-386 Nr. 4 f). Die zweite Kandidatenprobe prüft nur die Auswahl nach SPEC-388 Nr. 1 d). Fehlerantworten gibt das Double vor; der Guard liefert die zugehörigen Fehlercodes und bucht den gemeldeten Aufwand. |
| `ModelConditionNestingTest.kt` | `if (expected != null)` lässt `FEHLT` für `isNull` und beide `coalesce`-Positionen aus. Getaggt sind die ausgeführten Stände. Das fehlende Ergebnis unter diesen Wrappern bleibt bei Abweichung A1 aus slice-330 und ihrem Träger [slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md). |
| `ModelDecisionTest.kt` | `DecisionFixture.process()` gibt die Prozessfrage ohne Principal vor. SPEC-385 Nr. 3 und SPEC-460 Nr. 3 b) belegen ihre Auswertung und das Lesen von `principal.issuer`; die Herstellung nach SPEC-382 Nr. 1 i) ist der Aufbau. `subject(active = false)` liefert das Kennzeichen bereits. Die Bestimmung von `active` nach SPEC-382 Nr. 1 c) liegt außerhalb des Falls. |
| `ChangeKindGuardTest.kt` | Der Guard ignoriert Prozessregeln bei der Prüfung für Identitäten nach SPEC-384 Nr. 2 g). SPEC-385 Nr. 1 trägt die Entscheidung über eine Prozessfrage; eine solche Frage wird im Guard-Fall nicht ausgeführt. Beim gleichen Aufwand beobachtet der Fall Grenzwerte, keine Objektsuche des Vorfilters. |
| `ModelCaseStateTest.kt` | Die Sicht erhält `CaseEdge.dormant` als vorbereitete Eingabe und gibt sie in `relations` aus. Die Eingabeform aus SPEC-384 Nr. 4 wird in dieser Klasse nicht gelesen und zählt hier nicht als Nachweis. |
| `MutationConditionMatrixTest.kt` | Der Größenfall prüft einen gelesenen Text auf der Grenze und darüber. Die 39 Stellen eines gelesenen `DECIMAL` sind ein eigener Sachverhalt gegenüber Rechenergebnissen aus SPEC-460 Nr. 7 a). Den gelesenen Zahlenwert trägt [slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md). |
| `TenantModelPolicyTest.kt` | Der Ladefehler kommt aus dem Katalog-Double. Der Fall prüft `rejectedStand` nach SPEC-041 i) und das Weiterreichen, kein Audit-Ereignis. Der Fristen-Fall beobachtet den Aufruf mit 1000 ms, das Lesen des Katalogs im Aufruf und die Abbildung der vom Double gemeldeten Fristüberschreitung. Beim Mandanten-Löschen bleibt [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) Kontext. |
| `AuditStoredGroupsTest.kt` | SPEC-123 Manipulationserkennung a) (2) bis (4) regelt die kanonische Ausgabe und deren Neubildung. Die beiden isolierten Abweisungen beschädigten Mandanten-Supplement-Texts beobachten den Eingang des Codecs. SPEC-441 Nr. 7 regelt die Rückgabe beschädigter Ereignisstrukturen durch `verificationRecords`. SPEC-222 Nr. 4 e) regelt den Befund `HASH_MISMATCH` der Kettenprüfung. Beide Operationen liegen außerhalb dieser Codec-Proben. |
| `AuditStoredGroupsTest.kt` | Die positiven Mandanten- und Installationsfälle vergleichen die aus gültiger Speicherung gelesenen Entwürfe und deren Inhalt. Der Zeitfall vergleicht den Inhalt von `rejectionSummary` mit der erwarteten Projektion sowie mit der getrennten Speicherform. Der Fall der leeren Liste prüft das Fehlen des Schlüssels vor der Rekonstruktion und danach den gleichen Inhalt. Der Installationsfall rekonstruiert `installationId` aus dem Kopf. Der zusätzliche Abweisungszweig für `null` in `reasonCode` bleibt ein Codec-Gegenfall. Der separate `policyChange`-Codec hält die Feldform nach SPEC-123 Sicherheitsrichtlinie fest. |

- **Geliefert.** Test-KDoc in `blf-policy` und `blf-model-tests` in Tag-Form nach
  [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) überführt. Die Testquellen tragen
  422 Fälle. Die Fallliste weist 376 eindeutige getaggte Fälle mit Ergebnis `PASS` aus den Testeinheiten aus (348 von
  360 in `blf-policy`, 28 von 62 in `blf-model-tests`). Das Inventar in §7 führt die übrigen 46 Fälle je Datei.
- **Review und Verifikation.** Die Nacharbeit schloss F-1 bis F-3. Nach N-1 entfielen die zwei Audit-Tags für
  Abweisungen durch den Lesecodec. V-1 betraf den Ort der zugehörigen Tabellenzeile, die `e2b338b67` wortgleich von §3
  nach §7 verschob. Die unabhängige Nachverifikation bestätigte danach den dateiweisen Abgleich.
  [Review](../../../reviews/2026-12-14-slice-422-review.md),
  [Nachschau](../../../reviews/2026-12-14-slice-422-review-nachschau.md),
  [Verifikation](../../../reviews/2026-12-14-slice-422-verifikation.md),
  [Nachverifikation](../../../reviews/2026-12-14-slice-422-nachverifikation.md).
- **Läufe auf dem Implementer-Zweig.** Mit Hauptzweigbasis `1c42bd929` liefen `make gates -j2` und `make spec-abdeckung`
  auf `231397cb5` mit Exit 0. Die Matrix in diesem Commit entspricht dem unabhängigen Matrixlauf und hat null
  Formbefunde. `make umzugsbilanz` meldete auf diesem Stand null Wegfälle. Die Unit-Stempel der vier betroffenen
  Projekte liegen mit Commit vor. `make stempel-check` meldete bei der Nachverifikation von `e2b338b67` gültige Stempel
  für alle Integrations- und Generator-Einheiten. Der vollständige Gate-Lauf bleibt `231397cb5` zugeordnet.
  Laufbelege im Implementer-Arbeitsbaum unter `.harness/state/runs/slice-422/nachschau-fix/` und `verifier-fix/`.
- **Kombinierter Stand.** Nach der Integration von `main` endete `make spec-abdeckung` auf `f01ddc314` mit Exit 0
  und null Formbefunden. Die Matrix enthält die Zuordnungen dieses Slice zusammen mit dem Stand des Tabellenlesers.
  `5eca372da` und `cd088bd90` tragen dieselben Dateibäume wie `231397cb5` und `e2b338b67`. Zwischen den jeweiligen
  Paaren änderte sich bei der Korrektur der Lifecycle-Nachrichten keine Datei.
- **Gate-Beleg auf `main`.** `make gates -j2` endete auf `6d75d6309` mit Exit 0. `make stempel-check` meldete alle
  Integrations- und Generator-Stempel gültig. Der Lauf schrieb eine Abdeckungsmessdatei von `blf-testing` neu,
  die zusammen mit diesem Beleg vorliegt.
- **E2E und Validator.** Der Slice-Diff enthält keinen E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Der Validator
  entfällt bei einem internen Testnachweis ohne Änderung am öffentlichen Vertrag.
- **Risiken aus §6.** (1) Zuordnung über Klassen-Tags: entfallen. F-3 und N-1 wurden im Slice bereinigt, die fünf
  tragenden Audit-Fälle sind einzeln getaggt. (2) Ausstehende Läufe für geänderte Testeingänge:
  entfallen. Die betroffenen Einheiten sind gelaufen und ihre Stempel sind committet. (3) Matrix nach Integration
  veraltet: entfallen. Der Matrixlauf auf `f01ddc314` erzeugte die gemeinsame Matrix nach dem letzten Merge von `main`.
  Die Closure von [wave-011-testabdeckung](../wave-011-testabdeckung.md) liest
  `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`.
- **Beobachtungs-Register.** Evidence `slice-422.md` liegt in `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`,
  `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder`, `BEO-ALL/abschliessende-liste-unvollstaendig` und
  `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`.
- **Lerneintrag (geschärfte Regel).** Für das Inventar der Fälle ohne Tag gleicht die Verifikation je Datei die
  Quellfälle mit den eindeutigen Fällen aus `build/spec-abdeckung/faelle.tsv` ab und prüft den Rest gegen die
  Inventartabelle in §7. V-1 zeigte eine in §3 eingetragene Zeile, die in §7 fehlte.
  Die Regel `liegt in` `docs/plan/planning/wave-011-testabdeckung.md §5`, seit slice-422.
  Regel 11 der Welle gilt auch für die nach F-3 neu gesetzten Tags.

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

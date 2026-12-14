# Slice slice-421: Testkommentare von blf-engine, identity, access und domain in Tag-Form bringen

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

**Verantwortlich:** —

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

**Ziel:** Jede Kennung aus Lastenheft und Spezifikation, die ein Kommentar der Testquellen (`src/test`) von
`blf-engine`, `open-iam-identity`, `open-iam-access`, `open-iam-domain` und den `-types`-Projekten von Identität und
Zugriff heute nennt, steht in der Tag-Form nach
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, wo der Fall sie prüft. Der
Bestand liegt bei 42 Testdateien mit 316 Fällen in zwei Gruppen (Stand 2026-12-13); zusammen tragen 20 Dateien mit 171
Fällen schon `@spec`, 10 Dateien mit 52 Fällen nennen eine Kennung im Kommentar und 12 Dateien mit 93 Fällen keine;
dazu sechs Hilfsdateien ohne Fall. Umzuformen sind 22 Dateien mit 145 Fällen.

1. `blf-engine`: 23 Testdateien mit 208 Fällen, davon neun Dateien mit 105 Fällen schon mit `@spec` (Fälle von
   slice-334), vier Dateien mit 16 Fällen mit Kennung im Kommentar und zehn Dateien mit 87 Fällen ohne Kennung; dazu
   drei Hilfsdateien ohne Fall. Die Test-Slices der Engine bringen ihre neuen Fälle mit Tag; dieser Slice nimmt, was
   dann noch ohne Tag ist.
2. `open-iam-identity`, `open-iam-access`, `open-iam-domain` und ihre `-types`-Projekte: 19 Testdateien mit 108 Fällen
   (`open-iam-identity` 11 Dateien mit 69 Fällen, davon 9 Dateien mit 55 Fällen schon mit `@spec`; `open-iam-access` 4
   mit 29, davon 2 mit 11 Fällen schon mit `@spec`; `open-iam-domain` 2 mit 8; die `-types`-Projekte 2 mit 2), dazu
   drei Hilfsdateien ohne Fall. Ohne `@spec` sind acht Dateien mit 42 Fällen (sechs mit Kennung im Kommentar, 36 Fälle;
   zwei ohne, 6 Fälle).

Der Slice trägt den Gegenstand von `slice-425`: Beide Gruppen formen allein Kommentare um, brauchen keine Testumgebung
und laufen mit `make test`, und kein Start-Trigger einer Gruppe hängt an einem Slice der anderen.

**Übernimmt:** `slice-410` (der Teil, den §3 nennt; die übrigen Teile tragen die Slices der Welle, die §3 in der
Tabelle der Abgrenzung nennt) und `slice-425` (Gegenstand, §3 und DoD sind hier zusammengeführt).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Fälle und keine geänderten Assertions — der Slice ändert nur Kommentare und KDoc
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5); Lücken zeigt die Matrix,
  die Fälle tragen Fall-Slices des Planners.
- Kein Tag für eine Kennung, die der Fall nicht prüft, und kein Tag für Lücken, die ein anderer Slice als Ist ohne
  Festlegung führt — ein Tag behauptete einen Nachweis, den es nicht gibt.
- Keine Tags in den sechs Dateien ohne Fall (`InMemory.kt`, `RecalculationFixture.kt`, `UnusedStores.kt`,
  `IdentityWelt.kt`, `RecordSicht.kt`, `AccessMemory.kt`) — sie sind
  Hilfsdateien; ein Tag an einer Klasse ohne Fall gilt für keinen Fall und das Werkzeug meldet ihn als Hinweis.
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

- [ ] Umformen: Die Testquellen von `blf-engine`, `open-iam-identity`, `open-iam-access`, `open-iam-domain` und ihren
      `-types`-Projekten nennen keine Kennung aus Lastenheft oder Spezifikation mehr allein im Kommentar, wo der Fall
      sie prüft; jede Ausnahme (Kennung ohne Prüfung, Fall ohne Kennung) steht mit Datei in §7.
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
| Testquellen (`src/test`) von `blf-engine` | update | Tag-Form nach Nr. 1 und 5 der ADR; nur KDoc und Kommentare |
| Testquellen (`src/test`) von `open-iam-identity`, `open-iam-access`, `open-iam-domain` und ihren `-types`-Projekten | update | dito |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert (`AGENTS.md` §3.8) |

Abgrenzung je Modul — neue Fälle trägt der Test-Slice, den Bestand dieser Slice:

| Modul | Neue Fälle: Test-Slice (Tag-Pflicht in seinem Plan) | Bestand: dieser Slice | Start dieses Moduls |
|---|---|---|---|
| `blf-engine` | [slice-334](../done/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md) (`done/`), [slice-335](../done/slice-335-neuberechnung-der-engine-belegen.md), [slice-346](../done/slice-346-ausfuehrung-und-aktivierung-der-neuberechnung-belegen.md), [slice-336](../done/slice-336-nachrichteneingang-der-engine-belegen.md), [slice-337](../open/slice-337-prozesskern-belegen.md), [slice-437](../open/slice-437-reihenfolgen-und-schritte-der-objektpfade-der-engine-auf-die-spezifikation-stellen.md), [slice-438](../done/slice-438-mandantenkennung-der-aufrufe-der-engine-belegen.md), [slice-439](../open/slice-439-loeschen-und-rechtepruefung-der-engine-zu-den-restlichen-zusagen-belegen.md) | Fälle, die nach deren Closure noch keinen Tag tragen | jetzt für Dateien ohne offenen Test-Slice; zweckmäßig nach slice-337 |
| `open-iam-identity`, `-types` | [slice-413](../done/slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md), [slice-416](../in-progress/slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md) | Fälle, die nach deren Closure noch keinen Tag tragen | nach der Closure von slice-413 und slice-416 |
| `open-iam-access`, `-types` | [slice-416](../in-progress/slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md), [slice-407](../done/slice-407-zustandsfaelle-der-rollen-und-vormerkungsquelle-im-katalog.md) | Fälle, die nach deren Closure noch keinen Tag tragen | nach der Closure von slice-416 |
| `open-iam-domain` | — (kein Test-Slice offen) | Fälle, die heute keinen Tag tragen | jetzt |

**Dateien des Gegenstands** — gemessen am Stand von `main` (`232675949`, 2026-12-13) mit `git ls-files` über den
Verzeichnissen `src/test` von `blf-engine`, `open-iam-identity`, `open-iam-access`, `open-iam-domain` und den
`-types`-Projekten von Identität und Zugriff (`.kt` und `.java`); Fälle sind die Zeilen mit `@Test`, `@TestFactory`,
`@ParameterizedTest` oder `@RepeatedTest` am Zeilenanfang (Messbefehl je Datei:
`grep -cE '^\s*@(Test|TestFactory|ParameterizedTest|RepeatedTest)\b'`), Kennungen die `LH-`, `SPEC-` und
Katalog-Kennungen im Text der Datei. Summe: 42 Dateien mit Fall (316 Fälle), davon 20 mit `@spec` (171 Fälle), 10 mit
Kennung im Kommentar (52) und 12 ohne Kennung (93); 6 Hilfsdateien ohne Fall. Je Gruppe: `blf-engine` 23 Dateien mit 208
Fällen (9 mit `@spec` (105), 4 mit Kennung (16), 10 ohne (87), 3 Hilfsdateien), Identität, Zugriff und Domain 19 mit 108
(11 mit `@spec` (66), 6 mit Kennung (36), 2 ohne (6), 3 Hilfsdateien). Der Lauf misst am Start neu (Schritt 12 von
`implement-slice.md`); weicht die Messung ab, gilt sie, und §1 und die DoD ziehen im selben Commit nach.

| Modul | Datei | Fälle | `@spec`-Zeilen | Kennungen im Kommentar | erwartete Festlegungen |
|---|---|---|---|---|---|
| blf-engine | `DecimalListEvaluationTest.kt` | 4 | 0 | — | am Start zu messen |
| blf-engine | `EngineObjectWriterTest.kt` | 13 | 22 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-235 SPEC-236 SPEC-356 SPEC-440 SPEC-441 | Tags vorhanden; Rest am Start zu messen |
| blf-engine | `EvaluatorTest.kt` | 14 | 20 | SPEC-340 SPEC-460 | Tags vorhanden; Rest am Start zu messen |
| blf-engine | `InMemory.kt` | 0 | — | SPEC-441 | kein Fall, kein Tag-Ziel |
| blf-engine | `MutationReadViewTest.kt` | 10 | 13 | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-388 SPEC-441 | Tags vorhanden; Rest am Start zu messen |
| blf-engine | `NumericEvaluationTest.kt` | 3 | 0 | — | am Start zu messen |
| blf-engine | `ObjectAttributeChecksTest.kt` | 4 | 6 | SPEC-126 SPEC-385 SPEC-440 | Tags vorhanden; Rest am Start zu messen |
| blf-engine | `ObjectCommandContentTest.kt` | 4 | 0 | — | am Start zu messen |
| blf-engine | `ObjectComponentSpecTest.kt` | 3 | 0 | SPEC-440 | wie Spalte davor; Stelle am Start zu messen |
| blf-engine | `ObjectComponentTest.kt` | 33 | 0 | — | am Start zu messen |
| blf-engine | `ObjectDeletionCleanupTest.kt` | 6 | 12 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-125 SPEC-235 SPEC-240 SPEC-441 | Tags vorhanden; Rest am Start zu messen |
| blf-engine | `ObjectMutationCommandRightsTest.kt` | 22 | 5 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) SPEC-041 SPEC-356 SPEC-366 SPEC-386 SPEC-440 SPEC-441 SPEC-442 | Tags vorhanden; Rest am Start zu messen |
| blf-engine | `ObjectMutationHooksTest.kt` | 3 | 0 | — | am Start zu messen |
| blf-engine | `ObjectMutationRightsOrderTest.kt` | 4 | 0 | SPEC-440 SPEC-442 | wie Spalte davor; Stelle am Start zu messen |
| blf-engine | `ObjectMutationRightsTest.kt` | 3 | 0 | SPEC-386 | wie Spalte davor; Stelle am Start zu messen |
| blf-engine | `ObjectWriteBackTest.kt` | 8 | 13 | SPEC-041 SPEC-042 SPEC-123 SPEC-236 SPEC-386 SPEC-440 SPEC-441 | Tags vorhanden; Rest am Start zu messen |
| blf-engine | `OutboxEventWriterTest.kt` | 6 | 0 | SPEC-268 SPEC-440 SPEC-465 | wie Spalte davor; Stelle am Start zu messen |
| blf-engine | `OutboxMessageDigestTest.kt` | 1 | 0 | — | am Start zu messen |
| blf-engine | `RecalculationFixture.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| blf-engine | `RecalculationLoadAuditTest.kt` | 5 | 0 | — | am Start zu messen |
| blf-engine | `RecalculationRightCheckTest.kt` | 19 | 18 | SPEC-386 SPEC-388 SPEC-402 SPEC-440 SPEC-441 | Tags vorhanden; Rest am Start zu messen |
| blf-engine | `RecalculationTest.kt` | 27 | 0 | — | am Start zu messen |
| blf-engine | `RelationEvaluationBudgetTest.kt` | 5 | 0 | — | am Start zu messen |
| blf-engine | `RuleGraphCalculationPreviewTest.kt` | 9 | 7 | SPEC-172 SPEC-388 | Tags vorhanden; Rest am Start zu messen |
| blf-engine | `TextListCommandTest.kt` | 2 | 0 | — | am Start zu messen |
| blf-engine | `UnusedStores.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| open-iam-identity | `AssignmentRevisionTest.kt` | 4 | 5 | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-341 SPEC-441 | Tags vorhanden; Rest am Start zu messen |
| open-iam-identity | `DormancyTest.kt` | 6 | 10 | [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) SPEC-340 SPEC-341 SPEC-346 SPEC-441 | Tags vorhanden; Rest am Start zu messen |
| open-iam-identity | `IdentityWelt.kt` | 0 | — | SPEC-224 SPEC-340 SPEC-346 | kein Fall, kein Tag-Ziel |
| open-iam-identity | `ModuleCreationTest.kt` | 3 | 5 | [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) SPEC-337 SPEC-338 SPEC-341 | Tags vorhanden; Rest am Start zu messen |
| open-iam-identity | `MutationGuardTest.kt` | 4 | 7 | [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) SPEC-253 SPEC-337 SPEC-356 SPEC-362 | Tags vorhanden; Rest am Start zu messen |
| open-iam-identity | `MutationParticipantTest.kt` | 10 | 27 | [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) SPEC-224 SPEC-253 SPEC-337 SPEC-340 SPEC-341 SPEC-346 SPEC-386 | Tags vorhanden; Rest am Start zu messen |
| open-iam-identity | `PrincipalLookupTest.kt` | 7 | 8 | SPEC-346 SPEC-348 | Tags vorhanden; Rest am Start zu messen |
| open-iam-identity | `PrincipalReadsTest.kt` | 3 | 0 | — | am Start zu messen |
| open-iam-identity | `PrincipalResolutionTest.kt` | 11 | 25 | [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) SPEC-338 SPEC-339 SPEC-340 SPEC-346 SPEC-348 SPEC-382 | Tags vorhanden; Rest am Start zu messen |
| open-iam-identity | `RecordIdentityDirectoryTest.kt` | 11 | 0 | SPEC-224 SPEC-341 | wie Spalte davor; Stelle am Start zu messen |
| open-iam-identity | `RecordSicht.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| open-iam-identity | `RecordSourceAttributesTest.kt` | 1 | 3 | [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) SPEC-356 | Tags vorhanden; Rest am Start zu messen |
| open-iam-identity | `SamePersonTest.kt` | 9 | 9 | [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) SPEC-338 SPEC-348 | Tags vorhanden; Rest am Start zu messen |
| open-iam-access | `AccessMemory.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| open-iam-access | `AccessSourcesContractTest.kt` | 7 | 6 | SPEC-304 SPEC-388 | Tags vorhanden; Rest am Start zu messen |
| open-iam-access | `AssignmentGateTest.kt` | 17 | 0 | SPEC-268 SPEC-309 SPEC-314 SPEC-465 | wie Spalte davor; Stelle am Start zu messen |
| open-iam-access | `RoleResponsibilitiesContractTest.kt` | 4 | 8 | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-304 SPEC-388 | Tags vorhanden; Rest am Start zu messen |
| open-iam-access | `RoleResponsibilitiesTest.kt` | 1 | 0 | SPEC-388 | wie Spalte davor; Stelle am Start zu messen |
| open-iam-domain | `IdentityLifecycleTest.kt` | 3 | 0 | — | am Start zu messen |
| open-iam-domain | `RoleOwnerPrincipalTest.kt` | 5 | 0 | [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) SPEC-308 SPEC-463 | wie Spalte davor; Stelle am Start zu messen |
| open-iam-access-types | `AccessTypesTest.kt` | 1 | 0 | SPEC-253 | wie Spalte davor; Stelle am Start zu messen |
| open-iam-identity-types | `IdentityTypesTest.kt` | 1 | 0 | SPEC-253 | wie Spalte davor; Stelle am Start zu messen |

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
[slice-334](../done/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md) liegt in `done/`.
Für `blf-engine`: Die Test-Slices der Engine (slice-335, slice-336, slice-337, slice-346, slice-437 bis slice-439)
liegen in `open/` und halten diesen Slice nicht auf, solange keiner in `in-progress/` liegt; für eine Datei, die einer
von ihnen in `in-progress/` ändert, wartet das Umformen auf dessen Closure (Rückführung unten), und zweckmäßig startet
der Slice nach slice-337, damit er nur den Rest nimmt. Für Identität und Zugriff:
[slice-413](../done/slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md) und
[slice-416](../in-progress/slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md)
ändern Testquellen
von `open-iam-identity` und `open-iam-access`; ihre neuen Fälle tragen Tags nach ihrem Plan, und dieser Slice startet
nach ihrer Closure und nimmt den Rest. Kein Slice in `in-progress/` ändert Testdateien eines Moduls dieser Gruppe in
großem Umfang.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Umformen und sein Review passen nicht in einen Lauf;
  dann teilt der Planner die Gruppe nach den zwei Gruppen aus §1 (`blf-engine`; Identität, Zugriff und Domain).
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

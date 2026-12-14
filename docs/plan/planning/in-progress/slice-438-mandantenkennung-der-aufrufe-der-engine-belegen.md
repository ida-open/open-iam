# Slice slice-438: Mandantenkennung der Aufrufe der Engine belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md) — Test-Slice ohne eigene Untergrenze; der Slice
schließt die Klasse „Tragende Stelle ohne Fall“ an der Mandantenkennung.

**Bezug:** [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).

**Berührte Spec-Stellen:** `SPEC-441` Nr. 2 g) · `SPEC-300` Nr. 3 und Nr. 6 · `SPEC-126` (Mandantengrenze) · `SPEC-388`
Nr. 1.

**Verantwortlich:** Claude (Zweig `slice-438`).

**Autor:** Claude (Planner, Closure von slice-334). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jedes Mandanten-Argument eines Aufrufs der Engine an Speicher, Tresor, Guard, Participant und Policy in den
Klassen des Gegenstands von slice-334 ist in `:blf-engine:test` belegt: Ein Fall mit zwei Mandanten wird rot, wenn der
Aufruf den Mandanten eines anderen Auftrags oder Aufrufers nennt.

Herkunft: Verifikation von [slice-334](../done/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md), V-2.
Die Klasse „Tragende Stelle ohne Fall“ (F-5, F-6, N-2, N-4 im Review) trat dort wieder auf, an der Mandantenkennung.
Der Plan sagte „Rechteprüfung ohne Mandant“ als Mutationsprobe zu (§3), die Tabelle führte sie nicht. Die Verifikation
mutierte sieben Aufrufe mit Mandantenkennung und fünf Stellen von `checkManaged`; sie blieben in `:blf-engine:test`
grün, weil die Doubles die Kennung nicht auswerten:

- `RecalculationRightCheck`: fremder Mandant bei `jobs.openCauses`, `blockAccess.of`, `guard.open`, `removeBlock`
  (vier; `:blf-testing:test` fängt sie).
- `ObjectDeletionCleanup`: fremder Mandant bei `objects.versions` (`:blf-testing:test` fängt sie) und im
  `AttributeContext` der Freigabe (**auch in `blf-testing` grün**).
- `ObjectWriteBack`: `mutations.applied(tx, job.tenantId, …)` (**auch in `blf-testing` grün**).
- `ObjectComponent`: die fünf `checkManaged`-Stellen (`create`, `update`, `delete`, zwei Relationspfade;
  `MANAGED_TYPE_WRITE_REJECTED`): in `blf-engine` ungeprüft, `update` in `blf-testing` rot.

Die Liste „Zeilen und Zweige ohne Fall“ in slice-334 §3 führt die `checkManaged`-Stellen nicht, weil ihre Zeilen laufen:
Die Zeilenabdeckung findet keine tragende Stelle, die ein Lauf ausführt, ohne ihr Ergebnis zu prüfen. **Die Liste
dieses Slice entsteht darum aus dem Code, nicht aus den Fällen:** jede Stelle mit einem Mandanten-Argument in
`blf/core/blf-engine/src/main/` (`git grep -n tenantId`), gehalten gegen die Spezifikation (`SPEC-441` Nr. 2 g), Mandant
des Aufrufs nach `SPEC-300` Nr. 3 und Nr. 6,
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)), je Stelle ein Fall oder
eine Zeile mit Grund (kein Mandant im Aufruf, Konstante).

Die Doubles bekommen die Auswertung der Kennung: ein Double, das Zeilen je Mandant führt (oder bei fremder Kennung
nichts findet und verzeichnet), statt sie zu ignorieren; die Doubles stehen in `InMemory.kt` und den Testklassen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Fall der Reihenfolge und Schrittfolge
  ([slice-437](../open/slice-437-reihenfolgen-und-schritte-der-objektpfade-der-engine-auf-die-spezifikation-stellen.md))
  — andere Klasse; beide Slices berühren `ObjectWriteBackTest`, deshalb keine gleichzeitige Arbeit.
- Keine Änderung von `src/main` — fängt ein Fall mit zwei Mandanten einen Mangel des Codes, bekommt er einen Träger
  (Folge-Slice mit Spezifikationsstelle), und der Fall prüft die Zusage.
- Keine Fälle der Mandantenkennung in den Modulen außerhalb von `blf-engine` — `blf-testing` fängt fünf der sieben
  Aufrufe; seine
  Fälle bleiben, wie sie sind, und zählen nicht als Beleg dieses Slice.
- Kein Werkzeug für Mutationsproben (etwa PIT) — ein solches Gate braucht eine ADR und die Entscheidung des Menschen
  (`BEO-ALL/tragende-stelle-ohne-fall`); der Slice belegt mit eigenen Mutationen im Wegwerfbaum.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Zustandsraum und Satztabelle: §3 trägt vor dem ersten Fall die Liste aller Mandanten-Argumente in
      `blf/core/blf-engine/src/main/` aus `git grep -n tenantId` (Klasse, Aufruf, Ziel: Speicher, Tresor, Guard,
      Participant, Policy) mit den Ständen „eigener Mandant“ und „fremder Mandant“ je Zelle und dem Fall oder dem Grund
      der Ausnahme; die Satztabelle führt jeden Satz von `SPEC-441` Nr. 2 g) und `SPEC-300` Nr. 6 zur Mandantengrenze
      mit Zelle und Fall.
- [ ] Fälle: Die Doubles werten die Mandantenkennung aus; je Zelle ein Fall, der unter der Mutation „fremder Mandant“ in
      `:blf-engine:test` rot wird — darunter die sieben Aufrufe aus der Verifikation V-2. Die fünf
      `checkManaged`-Stellen von `ObjectComponent` (`MANAGED_TYPE_WRITE_REJECTED`) tragen kein Mandanten-Argument und
      stehen nicht in der Liste aus `git grep`; für sie gilt je Stelle ein Fall, der unter der Mutation „Aufruf
      entfernt“ rot wird (§3), und §3 nennt die Stelle der Zusage vor dem Fall. Ein Fall, der nur in `blf-testing` rot
      wird, zählt nicht.
- [ ] Tags: Jeder neue oder geänderte Fall trägt `@spec` mit der Stelle, die er prüft, die Stellennummer ist gegen den
      Wortlaut gelesen; `make spec-abdeckung` ist gelaufen, die Matrix ist committet.
- [ ] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur `blf/core/blf-engine/src/test/` und
      `stempel/`, dazu die Matrix `docs/developer/spec-abdeckung.md`; `src/main` bleibt unberührt.
- [ ] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/test/` (`InMemory.kt`, `UnusedStores.kt` und eigene Doubles der Testklassen) | update | Doubles führen Zeilen je Mandant und verzeichnen eine fremde Kennung |
| `blf/core/blf-engine/src/test/` (`RecalculationRightCheckTest`, `ObjectDeletionCleanupTest`, `ObjectWriteBackTest`, `ObjectComponentTest`, Testklassen der Zellen aus der Liste) | update | je Zelle ein Fall mit zwei Mandanten |
| `docs/developer/spec-abdeckung.md` | update | Matrix nach `make spec-abdeckung` |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Dateien des Gegenstands** — gemessen am Stand von `main` (`3715130c8`, 2026-12-13) mit `git ls-files` über die zehn
Testdateien aus dem Diff von slice-334 (`git diff --name-only d5071dac2 -- blf/core/blf-engine/src/test/`) und die zwei
Dateien `ObjectComponentTest.kt` und `UnusedStores.kt`, die §3 nennt (`.kt` und `.java`); Fälle sind die Zeilen mit
`@Test`, `@TestFactory`, `@ParameterizedTest` oder `@RepeatedTest` am Zeilenanfang, Kennungen die `LH-`, `SPEC-` und
Katalog-Kennungen im Text der Datei. Summe: 10 Dateien mit Fall (138 Fälle), davon 9 mit `@spec` (105 Fälle), 0 mit
Kennung im Kommentar (0) und 1 ohne Kennung (33); 2 Hilfsdateien ohne Fall. Der Lauf misst am Start neu (Schritt 12 von
`implement-slice.md`); weicht die Messung ab, gilt sie, und §1 und die DoD ziehen im selben Commit nach.

Größe der Liste: `git grep -n tenantId -- blf/core/blf-engine/src/main` nennt am Stand von `main` 436 Zeilen in 36
Dateien; die Liste des Slice filtert sie nach Aufrufen an Speicher, Tresor, Guard, Participant und Policy.

| Datei | Fälle | `@spec`-Zeilen | Kennungen im Kommentar | erwartete Festlegungen |
|---|---|---|---|---|
| `EngineObjectWriterTest.kt` | 13 | 22 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-235 SPEC-236 SPEC-356 SPEC-440 SPEC-441 | Zellen der Liste aus `git grep -n tenantId` am Start zu messen |
| `EvaluatorTest.kt` | 14 | 20 | SPEC-340 SPEC-460 | Zellen der Liste aus `git grep -n tenantId` am Start zu messen |
| `InMemory.kt` | 0 | — | SPEC-441 | kein Fall, kein Tag-Ziel |
| `MutationReadViewTest.kt` | 10 | 13 | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-388 SPEC-441 | Zellen der Liste aus `git grep -n tenantId` am Start zu messen |
| `ObjectAttributeChecksTest.kt` | 4 | 6 | SPEC-126 SPEC-385 SPEC-440 | Zellen der Liste aus `git grep -n tenantId` am Start zu messen |
| `ObjectDeletionCleanupTest.kt` | 6 | 12 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-125 SPEC-235 SPEC-240 SPEC-441 | `SPEC-441` Nr. 2 g), `SPEC-300` Nr. 3 und Nr. 6, `SPEC-126`, `SPEC-388` Nr. 1 (aus §Bezug); Zellen am Start zu messen |
| `ObjectMutationCommandRightsTest.kt` | 22 | 5 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) SPEC-041 SPEC-356 SPEC-366 SPEC-386 SPEC-440 SPEC-441 SPEC-442 | Zellen der Liste aus `git grep -n tenantId` am Start zu messen |
| `ObjectWriteBackTest.kt` | 8 | 13 | SPEC-041 SPEC-042 SPEC-123 SPEC-236 SPEC-386 SPEC-440 SPEC-441 | `SPEC-441` Nr. 2 g), `SPEC-300` Nr. 3 und Nr. 6, `SPEC-126`, `SPEC-388` Nr. 1 (aus §Bezug); Zellen am Start zu messen |
| `RecalculationRightCheckTest.kt` | 19 | 18 | SPEC-386 SPEC-388 SPEC-402 SPEC-440 SPEC-441 | `SPEC-441` Nr. 2 g), `SPEC-300` Nr. 3 und Nr. 6, `SPEC-126`, `SPEC-388` Nr. 1 (aus §Bezug); Zellen am Start zu messen |
| `RuleGraphCalculationPreviewTest.kt` | 9 | 7 | SPEC-172 SPEC-388 | Zellen der Liste aus `git grep -n tenantId` am Start zu messen |
| `ObjectComponentTest.kt` | 33 | 0 | — | `SPEC-441` Nr. 2 g), `SPEC-300` Nr. 3 und Nr. 6, `SPEC-126`, `SPEC-388` Nr. 1 (aus §Bezug); Zellen am Start zu messen; `checkManaged`: Aufruf entfernt |
| `UnusedStores.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |

**Messung am Start** (Stand `4b4a72440`, Zweig `slice-438`, vor dem ersten Fall; Zählregel wie oben): Die zwölf Dateien
und ihre Zahlen stimmen mit der Tabelle überein — 10 Dateien mit Fall, 138 Fälle, davon 105 in den neun Dateien mit
`@spec`, 33 in `ObjectComponentTest.kt` ohne Kennung. §1 und die DoD bleiben, wie sie stehen.
`git grep -n tenantId` nennt am Start 36 Dateien; die Liste gilt den Klassen des Gegenstands von slice-334
(Lesesicht, Schreiben, Rückschreiben, Aufräumen nach dem Löschen, Rechteprüfung der Neuberechnung, Vorschau) und den
Klassen, die sie aufrufen.

**Suchbegriffe** (gegen das Risiko in §6): neben `tenantId` die Begriffe `scope`, `job.`, `instance.` und `caller.`.
`caller.tenantId` und `job.tenantId` sind Mandanten des Aufrufers bzw. des Auftrags und stehen in der Liste;
`instance.` führt in `blf-engine` kein Mandanten-Argument. `scope` kommt in `RecalculationRunner`,
`RecalculationCatchup` und `RuleActivationWork` als `WorkScope` des Betreibers vor: Der Mandant stammt dort aus
`WorkScope.Tenant` bzw. aus dem Mandantensatz der Auflistung, und die Klassen sind nicht Gegenstand von slice-334. Sie
stehen nicht in der Liste; ihre Fälle trägt
[slice-346](../open/slice-346-ausfuehrung-und-aktivierung-der-neuberechnung-belegen.md) (Ausführung und Aktivierung der
Neuberechnung), das beide Klassen nennt.

**Satztabelle** (jeder Satz zur Mandantengrenze, mit Zelle und Fall; die Zellen sind „eigener Mandant“ = Aufruf mit dem
Mandanten des Geltungsraums, „fremder Mandant“ = Aufruf mit einem anderen):

| Stelle | Satz | Zelle | Fall |
|---|---|---|---|
| `SPEC-441` Nr. 2 g) | Jede Operation eines Speichers nimmt `tx` und `tenantId`; zu `TENANT(t)` passt allein `t` | fremder Mandant am Speicher: Double wirft `ScopeViolation` (`requireOwnTenant`) | der Fall der Zelle wird rot, weil die Ausnahme den Lauf abbricht |
| `SPEC-441` Nr. 2 g) (3) | Ein Mandant im Argument ist gleich dem `tenantId` des Aufrufs | `CommandKey` des Ledgers (`ObjectComponent.key`) und `DeletionEntry` des Löschprotokolls: `InMemoryLedger` und der Speicher des Löschprotokolls werten den Mandanten des Arguments aus | `ObjectMutationCommandRightsTest`, `ObjectComponentTest` |
| `SPEC-300` Nr. 2 d) | Der Mandant eines Auftrags, Ereignisses und einer Prozessinstanz ist der ihres Auslösers | Aufrufe mit `job.tenantId`, `event.tenantId` | Tabelle „Neue und geänderte Fälle“ unten |
| `SPEC-300` Nr. 3 | Prüfung am Driving Port im Mandanten des Aufrufs | `caller.tenantId` in `ObjectListings`, `ObjectCommandLedger`, `ObjectRelationWriter` | Tabelle „Neue und geänderte Fälle“ unten |
| `SPEC-300` Nr. 6 | Ein Datensatz eines anderen Mandanten verhält sich wie nicht vorhanden | Lesen mit fremder Kennung liefert nichts: Double findet bei fremdem Mandanten nichts oder wirft | `InMemory.kt` führt die Zeilen je Mandant; `ObjectListingsTenantTest` |
| `SPEC-126` | Existenzaussagen nur im Mandanten des Aufrufs | `objects.typeOf`, `objects.find` | Tabelle „Neue und geänderte Fälle“ unten |
| `SPEC-388` Nr. 1 | Autorisierung im Mandanten des Aufrufs | `guard.open`, `AttributeContext` | Tabelle „Neue und geänderte Fälle“ unten |
| `SPEC-440` Nr. 5 f) | verwalteter Typ bzw. verwaltete Relation: `MANAGED_TYPE_WRITE_REJECTED` | die fünf Stellen von `checkManaged` (ohne Mandanten-Argument) | fünf Fälle in `ObjectMutationCommandRightsTest`, Mutation „Aufruf entfernt“ |

**Liste der Mandanten-Argumente** (aus `git grep -n tenantId` und den Suchbegriffen; je Klasse die Zahl der
Kandidaten, die der Mutationslauf einzeln ersetzt, das Ziel und der Fall; „eigener Mandant“ ist die Zelle, in der der
Fall den Aufruf mit dem Mandanten des Geltungsraums prüft, „fremder Mandant“ die Mutation `TenantId("fremd")` des
Ausdrucks; die Doubles nehmen allein den Mandanten des Geltungsraums, `requireOwnTenant` in `InMemory.kt`):

| Klasse | Kandidaten | Ziele | Fälle (eigener Mandant) |
|---|---|---|---|
| `EngineObjectWriter` | 14 Aufrufe, 5 Bedingungen | Rechte (`prepare*`), Speicher (`objects`, `events`), Tresor (`AttributeContext`, `addRef`), Scheduler | `EngineObjectWriterTest`, `ObjectMutationCommandRightsTest` |
| `ObjectDeletionCleanup` | 3 Aufrufe, 3 Bedingungen | Speicher (`versions`), Tresor (`release`, `AttributeContext`) | `ObjectDeletionCleanupTest` |
| `ObjectWriteBack` | 5 | Speicher (`update`), Teilnehmer (`applied`), Audit | `ObjectWriteBackTest` |
| `RecalculationRightCheck`, `RecalculationBlockAccess` | 5 und 7 | Speicher der Aufträge und Vermerke (gewöhnlich und für bestimmte Werte), Wächter (`open`) | `RecalculationRightCheckTenantTest` |
| `RuleGraphCalculationPreview`, `PreviewTargets` | 11 und 2, 3 Bedingungen | Speicher der Aufträge, Lesesicht, Vermerke | `RuleGraphCalculationPreviewTest` |
| `MutationReadView` | 3 Bedingungen | Lesesicht | `MutationReadViewTest` |
| `ObjectMutationRights` | 11, 2 Bedingungen | Policy (Modell, Abbildungen), Regelstände, Wächter, Ruhen | `ObjectMutationRightsTest`, `ObjectMutationRightsOrderTest`, `ObjectMutationCommandRightsTest` |
| `ObjectRelationWriter` | 24 | Speicher (Objekte, Relationen), Teilnehmer (`lockBeforeObjects`) | `ObjectMutationCommandRightsTest`, `ObjectRemovalLocksTenantTest` |
| `ObjectMutationHooks`, `ObjectTransactions` | 4 und 4 | Teilnehmer (`lock`, `lockBeforeObjects`, `applied`, `rejected`), Zähler, Audit | `ObjectMutationCommandRightsTest` |
| `ObjectListings` | 5 | Speicher (`page`, `typeOf`, `find`, `bySource`, `byTarget`) | `ObjectListingsTenantTest` |
| `ObjectCommandLedger`, `OutboxEventWriter` | 2 und 2 | Speicher (`find`, `dropDigests`, `append`), Prozessstarter | `ObjectComponentTest`, `ObjectMutationCommandRightsTest`, `OutboxEventWriterTest` |
| `ObjectCommandContent` | 5 | Tresor (Schlüsselverwahrung: aktiver Schlüssel, Zustand, `mac`) | `ObjectCommandContentTest` |
| `ObjectComponent` | 40, 7 Zweige von `checkManaged` | Speicher, Ledger, Zähler, Teilnehmer, Audit, Wächter | `ObjectComponentTest`, `ObjectMutationCommandRightsTest` |
| `RelationExpressionReads`, `ReverseRelationReads` | 3 Bedingungen | Prüfung der Zeilen, die der Speicher liefert | `RelationRowsOfForeignTenantTest` |

Nicht in der Liste, mit Träger: `RecalculationScheduler` (Fälle der Neuberechnung:
[slice-335](../open/slice-335-neuberechnung-der-engine-belegen.md)), `RecalculationRunner`, `RecalculationCatchup`,
`RuleActivationWork` ([slice-346](../open/slice-346-ausfuehrung-und-aktivierung-der-neuberechnung-belegen.md)),
`ProcessStepEvaluation` ([slice-337](../open/slice-337-prozesskern-belegen.md)),
`InitialCalculationProof` ([slice-335](../open/slice-335-neuberechnung-der-engine-belegen.md)).
`RecalculationPreparation`, `RecalculationPriority` und `RuleStands` gehören zum Ausführungspfad der Neuberechnung und
sind in keinem offenen Slice mit Namen geführt; ihre Mandanten-Argumente sind einzeln gemutet und stehen unten. Keine
dieser Klassen ist Gegenstand von slice-334 mit Namen. Die Mutationen des `RecalculationScheduler` stehen unten mit
Ausgang (erster Lauf der Reihe, vor den Fällen der Vermerke), ohne dass dieser Slice sie schließt.

**Vor dem ersten Fall:** Der Implementer schreibt die Liste aus dem Code (`git grep -n tenantId
blf/core/blf-engine/src/main/`), je Treffer Klasse, Aufruf und Ziel, und hält jede Zeile gegen die Spezifikation. Die
Liste der Verifikation (sieben Aufrufe, fünf `checkManaged`) ist der Anfang, nicht die Grenze. Keine Zeile wird
weggelassen, weil ihre Zeile in `make coverage-check` gedeckt ist.

**Mutationen, geplant (jede einzeln, Erwartung: rot in `:blf-engine:test`):**

| Stelle | Mutation | Erwartung |
|---|---|---|
| `RecalculationRightCheck` · `jobs.openCauses` | Mandant eines fremden Auftrags | rot |
| `RecalculationRightCheck` · `blockAccess.of` | fremder Mandant | rot |
| `RecalculationRightCheck` · `guard.open` | fremder Mandant | rot |
| `RecalculationRightCheck` · `removeBlock` | fremder Mandant | rot |
| `ObjectDeletionCleanup` · `objects.versions` | fremder Mandant | rot |
| `ObjectDeletionCleanup` · `AttributeContext` der Freigabe | fremder Mandant | rot |
| `ObjectWriteBack` · `mutations.applied` | fremder Mandant | rot |
| `ObjectComponent` · `checkManaged` in `create`, `update`, `delete` | Aufruf entfernt (je einzeln) | rot |
| `ObjectComponent` · `checkManaged` der zwei Relationspfade | Aufruf entfernt (je einzeln) | rot |
| weitere Zeilen der Liste aus `git grep` | fremder Mandant | rot |

**Mutationsläufe (geplant, vor dem Review nach dem letzten Fall):** Jede Mutation einzeln, in einem Wegwerfbaum des
committeten Stands neben dem Repo (`AGENTS.md` §6), Sensor `:blf-engine:test` über `make test`-Wege des Moduls; bleibt
sie dort grün, läuft zusätzlich `:blf-testing:test`, und der Fall gehört dann in `blf-engine`, nicht dorthin
verschoben. Jeder Lauf unter `systemd-run --user --scope -q -p MemoryMax=8G` mit `timeout`, nach `free -g` und
`pgrep -ax make`, nie neben einem fremden `make`. Die Tabelle aus Stelle, Mutation und rotem Fall steht in §3; eine
Mutation, die grün bleibt, bekommt einen Fall oder steht in §7 als benannte Grenze mit Träger.

**Mutationsläufe, gefahren** (Wegwerfkopie des Stands nach den Fällen zu Vorschau und Vermerken neben dem Repo, je Kandidat ein Lauf von
`:blf-engine:test`, 236 Fälle; der Ausdruck des Mandanten wird durch `TenantId("fremd")` ersetzt, eine Bedingung durch
`false` bzw. `true`, ein Aufruf von `checkManaged` entfällt, und der Typ- und der Relationszweig werden einzeln
abgeschaltet). Der erste Lauf vor den Doubles der späteren Klassen ließ von 167 Kandidaten 53 überleben; er gilt nicht als Beleg, die
Überlebenden sind mit den Fällen unten geschlossen und neu gefahren.

| Klasse | Kandidaten | rot | Überlebende |
|---|---|---|---|
| `EngineObjectWriter` | 19 | 19 | — |
| `ObjectDeletionCleanup` | 6 | 6 | — |
| `ObjectWriteBack` | 5 | 5 | — |
| `RecalculationRightCheck` | 5 | 5 | — |
| `RecalculationBlockAccess` | 7 | 6 | Zeile 46 (nicht tragend) |
| `RuleGraphCalculationPreview`, `PreviewTargets` | 16 | 16 | — |
| `MutationReadView` | 3 | 3 | — |
| `ObjectMutationRights` | 13 | 11 | Zeilen 135 und 148 (Doppelsicherung, zusammen rot im Nachlauf) |
| `ObjectRelationWriter` | 24 | 24 | — |
| `ObjectMutationHooks`, `ObjectTransactions` | 8 | 8 | — |
| `ObjectListings` | 5 | 5 | — |
| `ObjectCommandLedger`, `OutboxEventWriter` | 4 | 4 | — |
| `ObjectCommandContent` | 5 | 5 | — |
| `ObjectComponent` (darunter die fünf Aufrufe und zwei Zweige von `checkManaged`) | 47 | 47 | — |
| `RelationExpressionReads`, `ReverseRelationReads` | 6 | 3 | Zeilen 119, 124 und 41 (im Nachlauf mit Fall rot) |

Zusammen 173 Kandidaten, davon 167 rot, 6 grün (die Zeile `ObjectRelationWriter` 147 meldete der Treiber einmal als
Übersetzungsfehler; von Hand gefahren ist sie rot). Die Zeilen der fünf `checkManaged`-Stellen und der beiden Zweige
sind rot in den Fällen `create`/`update`/`delete`/`createRelation`/`deleteRelation weist einen verwalteten Typ … ab`
von `ObjectMutationCommandRightsTest`.

**Nachlauf zu den sechs Überlebenden** (Wegwerfkopie des Stands mit den Fällen von `RelationRowsOfForeignTenantTest`
und der zwei Fälle zu fremden Zeilen in `ObjectMutationCommandRightsTest`, `:blf-engine:test`, 241 Fälle; die Fälle
lassen die Form der Antwort offen, `ScopeViolation` oder Fehler der Auswertung, und prüfen die Wirkung):

| Stelle | Mutation | Ergebnis |
|---|---|---|
| `RelationExpressionReads` 119 (Mandant der Kante) | Bedingung `false` | rot — `eine Relation eines anderen Mandanten aus dem Speicher wird nicht gefolgt` |
| `RelationExpressionReads` 124 (Mandant des Ziels) | Bedingung `false` | rot — `ein Zielobjekt eines anderen Mandanten aus dem Speicher wird nicht gelesen` |
| `ReverseRelationReads` 41 | Bedingung `false` | rot — `eine Relation eines anderen Mandanten liefert keine Quelle des rückwärts gelesenen Pfads` |
| `ObjectMutationRights` 135 allein, 148 allein | Bedingung `true` | grün — die andere Prüfung fängt die Zeile (`update`); beim Löschen geht der Zugriff auf den Relationsspeicher mit dem Mandanten des gespeicherten Objekts voraus und wirft `ScopeViolation` |
| `ObjectMutationRights` 135 und 148 zugleich | beide `true` | rot — `das Ändern eines vom Speicher gelieferten Objekts eines anderen Mandanten erreicht den Guard nicht` |
| `ObjectMutationRights` 148 mit `ObjectRelationWriter` 210 und 215 (Mandant des gespeicherten Objekts durch den des Geltungsraums ersetzt) | alle drei zugleich | rot — `das Löschen eines vom Speicher gelieferten Objekts eines anderen Mandanten erreicht den Guard nicht` |

**Die sechs Überlebenden und ihr Ausgang:**

- `RecalculationBlockAccess` Zeile 46 (`portableOf`, Mandant im Schlüssel eines gelesenen Vermerks): **nicht tragend** —
  `git grep 'key.tenantId'` findet in `blf-engine` keine Stelle, die ihn liest; der Vermerk, der geschrieben wird,
  entsteht in `RecalculationRightCheck` mit dem Mandanten des Auftrags (rot).
- `ObjectMutationRights` Zeilen 135 und 148: **zwei Prüfungen derselben Aussage** (Doppelsicherung), einzeln nicht
  tragend, zusammen belegt (Tabelle oben). Die Form der Antwort (im Ist `IllegalStateException` der Engine, `ScopeViolation`
  des Speichers) legt keine Stelle der Spezifikation für die Engine fest; `SPEC-388` Nr. 1 nennt `ScopeViolation` für
  eine übergebene Instanz an einen Vertrag. Die Fälle prüfen die Wirkung (kein Guard, kein Schreiben) und lassen beide
  Formen zu.
- `RelationExpressionReads` 119/124 und `ReverseRelationReads` 41: **mit Fall geschlossen** (Tabelle oben). Die Fälle
  prüfen, dass die fremde Zeile weder gefolgt noch gelesen wird (`SPEC-300` Nr. 5); ob die Engine sie ablehnt (im Ist
  `EVALUATION_ERROR` „Ungültiger Relationspfad“) oder übergeht, steht nirgends (Suche mit `Relationspfad`,
  `Zeile eines anderen Mandanten`, `liefert`) und bleibt in den Fällen offen.

**Übergabe an den Planner (Träger je Zeile).** Die Fälle schließen die Wirkung; offen ist je Zeile die Reaktion, die
die Spezifikation festlegen kann. Dieser Slice schreibt in keine fremde Slice-Datei; die Zeilen sind so gefasst, dass
der Planner sie bei der Closure übernimmt.

| Zeile | Wortlaut der Stelle im Code | Ausgang | Nummer im Träger | Vorschlag |
|---|---|---|---|---|
| `ObjectMutationRights` 135/148 | `check(change.after?.tenantId == write.tenantId)`; `check(objects.all { … it.tenantId == write.tenantId })` | Fälle vorhanden, Form der Antwort offen (Programmfehler der Engine, `ScopeViolation` am Speicher) | keine: [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) führt sechzehn Stellen (Nr. 3 ist „Vertragswidrige Eingaben der Lesesicht“, nicht Zeilen des Speichers); eine neue Stelle | Träger fehlt: neue Stelle in slice-434 „Zeile oder Objekt eines anderen Mandanten aus dem Speicher“ mit der Reaktion der Engine; danach legt der Fall sich auf eine Form fest |
| `RelationExpressionReads` 119/124, `ReverseRelationReads` 41 | `edge.tenantId != source.tenantId`; `target.tenantId != source.tenantId`; `edge.tenantId != tenantId` → `invalidPath()` | Fälle vorhanden, Reaktion offen (Ist: `EVALUATION_ERROR`) | slice-434 Nr. 10 führt den Fehler eines aufgelösten Pfads (`PORT_NOT_CONFIGURED`), nicht die Zeile eines anderen Mandanten | dieselbe neue Stelle wie oben, oder Nr. 10 um diese Zeile erweitern |
| `RuleStands` 41 (Nachschlagen) und 91 (Ablegen) im Cache-Schlüssel `key(tenantId, stand)` | `loaded[key(tenantId, stand)]` | grün einzeln: ein falscher Schlüssel kostet allein ein erneutes Laden; die gemeinsame Mutation (Schlüssel ohne Mandanten, ein Stand eines Mandanten für einen anderen) ist nicht gefahren | kein Träger: kein offener Slice nennt `RuleStands` | Träger fehlt: Punkt für [slice-346](../open/slice-346-ausfuehrung-und-aktivierung-der-neuberechnung-belegen.md) (Ausführungspfad) mit dem Fall „Stand des Mandanten `b` wird nicht aus dem Cache von `a` geliefert“ |
| `RecalculationPreparation` (10 Kandidaten), `RecalculationPriority` (2), `RuleStands` ohne 41/91 (5) | `job.tenantId` bzw. `tenantId` als Argument von Speicher, Regelständen und Rechten | alle rot, in `RecalculationTest` und `RecalculationLoadAuditTest`; kein Überlebender, nichts zu übernehmen | — | — |

**`RecalculationScheduler`** (erster Lauf, nicht Gegenstand): 27 Kandidaten, davon 17 grün — Träger
[slice-335](../open/slice-335-neuberechnung-der-engine-belegen.md), das den Scheduler mit Namen führt.

**Neue und geänderte Fälle** (Tag, Mutation, die ihn rot macht; alle Mutationen oben gesehen):

| Klasse des Falls | Fall | Tag | rot unter |
|---|---|---|---|
| `RecalculationRightCheckTenantTest` | sieben Fälle: `guard.open`, `openCauses`, `blocksOf`, `removeBlock`, `putBlock`, dazu `portableBlocksOf` und `putPortableBlock` | `SPEC-441` Nr. 2 g), `SPEC-388` Nr. 1 a), `SPEC-300` Nr. 2 d) | `RecalculationRightCheck` (5), `RecalculationBlockAccess` (6) |
| `ObjectDeletionCleanupTest` | Löschung nennt Speicher und Tresor den Mandanten; fremder Geltungsraum liest keine Versionen | `SPEC-441` Nr. 2 g) | `ObjectDeletionCleanup` (6) |
| `ObjectWriteBackTest` | Rückschreiben nennt Speicher und Mitschreibenden den Mandanten des Auftrags | `SPEC-441` Nr. 2 g), `SPEC-300` Nr. 2 d) | `ObjectWriteBack` (5) |
| `ObjectListingsTenantTest` | `list`, `getRelation`, `listRelations` ab Quelle und auf Ziel | `SPEC-441` Nr. 2 g), `SPEC-300` Nr. 6 | `ObjectListings` (5) |
| `ObjectRemovalLocksTenantTest` | Typ ohne Löschdeklaration und mit Pflichtteilnehmer | `SPEC-441` Nr. 2 g), `SPEC-300` Nr. 2 b) | `ObjectRelationWriter` 187, 192, 239 |
| `ObjectMutationCommandRightsTest` | Löschung nennt Teilnehmern und Löschprotokoll den Mandanten; Abweisung nennt ihn dem Teilnehmer; fünf Fälle zu `checkManaged` | `SPEC-300` Nr. 2 b), `SPEC-441` Nr. 2 g), `SPEC-440` Nr. 5 f) | `ObjectMutationHooks` (4), `ObjectTransactions`, `ObjectComponent`, `checkManaged` (7) |
| `ObjectCommandContentTest` | Schlüsselverwahrung beim neuen Aufruf und bei der Wiederholung | `SPEC-443` Nr. 3, `SPEC-236` Nr. 1 | `ObjectCommandContent` (5) |
| `OutboxEventWriterTest` | Schreiber nennt dem `ProcessStarter` den Mandanten | `SPEC-300` Nr. 2 b) | `OutboxEventWriter` Zeile 53 |
| `RuleGraphCalculationPreviewTest` | Vorschau in fremder Transaktion und mit fremdem Objekt, ohne Zugriff auf Lesesicht und Regelstände; Vermerke mit dem Speicher für bestimmte Werte | `SPEC-388` Nr. 1, `SPEC-441` Nr. 2 g) | `RuleGraphCalculationPreview` 50 (2), 258, `RecalculationBlockAccess` 26 |
| `RelationRowsOfForeignTenantTest` | eine Relation, ein Zielobjekt und eine Relation des Rückwärtspfads eines anderen Mandanten aus dem Speicher werden weder gefolgt noch gelesen; ablehnen oder übergehen sind beide zulässig (Ist: `EVALUATION_ERROR`) | `SPEC-300` Nr. 5, `SPEC-441` Nr. 2 g) | `RelationExpressionReads` 119, 124, `ReverseRelationReads` 41 |
| `ObjectMutationCommandRightsTest` | ein vom Speicher geliefertes Objekt eines anderen Mandanten erreicht beim Löschen und beim Ändern den Guard nicht; `ScopeViolation` und `IllegalStateException` sind beide zulässig (Ist je nach Pfad) | `SPEC-388` Nr. 1 | `ObjectMutationRights` 135 und 148 zugleich (Ändern); 148 mit `ObjectRelationWriter` 210 und 215 (Löschen) |

Die Doubles in `InMemory.kt` und in den Testklassen nehmen allein den Mandanten des Geltungsraums und werfen sonst
`ScopeViolation` (`requireOwnTenant`); `InMemoryLedger` wertet den Mandanten des Schlüssels aus. Die Fälle, deren
Mutation der Aufruf des Doubles allein meldet (etwa die Teilnehmer), halten die genannten Mandanten fest, sodass ein
Fall rot wird, auch wenn eine andere Stelle dieselbe Ausnahme wirft. Die Zahl der Aufrufe legt kein Satz fest: Die Fälle
der Vermerke und der Löschung prüfen „mindestens ein Aufruf, alle im eigenen Mandanten“; allein
`ObjectCommandContentTest` nennt die Zahl sechs, im KDoc als Ist-Stand beider Wege.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`open` → `next` → `in-progress`):
[slice-334](../done/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md)
liegt in `done/` und gemergt auf `main`; kein Slice in `in-progress/` ändert Testdateien von `blf-engine` in großem
Umfang;
[slice-437](../open/slice-437-reihenfolgen-und-schritte-der-objektpfade-der-engine-auf-die-spezifikation-stellen.md)
liegt nicht zugleich in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Liste aus `git grep` hat mehr als rund 40 Zeilen mit Fall; dann teilt der
  Planner nach Klasse (Rechteprüfung, Löschen, Schreiben, Komponente).
- `in-progress` → `open` (blockiert): Ein Fall zeigt, dass ein Aufruf den Mandanten falsch nennt; dann trägt ein
  eigener Slice mit Spezifikationsstelle die Korrektur des Codes, und dieser Slice wartet auf ihn.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Liste aus `git grep` übersieht einen Aufruf, dessen Mandant nicht `tenantId` heißt (etwa aus einem Objekt
  gelesen). — **Ausgang:** weiter offen, bis der Lauf es zeigt; der Implementer ergänzt die Suche um `scope`,
  `job.` und `instance.` und nennt die Suchbegriffe in §3.
- Ein Double, das Zeilen je Mandant führt, ändert das Verhalten bestehender Fälle. — **Ausgang:** die bestehenden Fälle
  laufen vor dem ersten neuen Fall grün (`make test`), und die Umzugsbilanz zeigt keinen Wegfall.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen von
`blf-engine`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 gesichtet. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jeder Teil einer tragenden Stelle einzeln mutieren;
`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (verkörpert).

Alle berührten Sub-Areas GF.

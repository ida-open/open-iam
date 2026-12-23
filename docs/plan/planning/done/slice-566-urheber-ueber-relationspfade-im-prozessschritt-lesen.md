# Slice slice-566: Urheber über Relationspfade im Prozessschritt lesen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) (Scope);
[ADR-0072](../../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md),
[ADR-0021](../../adr/0021-workflow-engine.md),
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
[ADR-0151](../../adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md).

**Berührte Spec-Stellen:** `SPEC-402` Nr. 7 d) bis i) · `SPEC-057` (`SEC-53`) · `SPEC-124` · `SPEC-401` Nr. 2 bis 4 ·
`SPEC-457` Nr. 6 · `SPEC-461` Nr. 1 · `SPEC-462` Nr. 2 a) bis c) · `SPEC-465` Nr. 4 · `ARC-004` · `ARC-087`

**Verantwortlich:** Claude (Implementer), Zweig slice-566.

**Autor:** Claude (Planner, Schnitt aus
[slice-061](../done/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md)). **Datum:** 2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: Liefer-Punkt „Schritt“ von
[slice-061](../done/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md),
geschnitten bei der Einsortierung nach
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) (Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md), Zeile slice-061, Teil 061b).
slice-061 behält Träger und Einrichtung; dieser Slice liest sie im Schritt.

**Bedrohung, im Wortlaut** (Grenze `ARC-004` mit `ARC-087`; Eigenschaft, die sie verletzt: die Urheber nach
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und die Prüfung auf Vorteile, Fall `SEC-53`
zu `THR-046`): Eine Prozessinstanz liest beim Schritt auch Objekte, die eine Regel oder ein Befehlsfeld über Relationen
erreicht, und Instanzen entstehen auch aus anderen Ereignissen als `ObjectChanged.v2` (`RelationChanged.v2`,
deklarierte Ereignisse). Ändert eine Person ein so gelesenes Objekt oder eine Beziehung zu ihren Gunsten, nachdem die
Instanz entstanden ist, prüft die Instanz ihre Wirkung allein gegen die Urheber ihres Ereignisses und des auslösenden
Objekts. Beispiel: Die Regel liest die Abteilung über die Relation `x_abteilung`; P2 hängt sich an eine andere
Abteilung, während die Instanz von P1 läuft, und die Instanz weist P2 mit den Urhebern {P1} eine Rolle zu.

**Ziel:** Jede Lesung eines Schritts bringt die Urhebermenge aus dem neuesten Stand ihres Trägers mit, für O und N
gleich; Regelresultate tragen ihre Ursachenzuordnung nach SPEC-124; die Urheber einer Wirkung umfassen die Stände,
die der Befehl nach `SPEC-402` Nr. 7 f) Einleitung prüft; ein fehlender Träger liefert die Ersatzmenge.
Das gilt ausdrücklich
auch für die Objektbefehle in `blf-engine`: `UPDATE_OBJECT` vereinigt die Menge der Position `$id` des Zielobjekts,
gelesen aus ihrem Träger unter der Objektsperre nach dem Wert (`SPEC-402` Nr. 7 d) und f)), mit den Urhebern der
Wirkung, die der Schritt übergibt; Objektereignis und Audit tragen diese Vereinigung statt allein der `causes` der
Instanz. `CREATE_OBJECT` hat kein Zielobjekt und trägt die Urheber der Wirkung. Beim Auslöser
`RelationChanged.v2` liest `EventTrigger` die Quelle der Relation als auslösendes Objekt, mit dem Typ aus
`relationTypeId`, im Stand beim Schritt (`SPEC-465` Nr. 4, `SPEC-462` Nr. 2 b) und c)). So legt es
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) fest; die Sätze stehen in
`SPEC-402` Nr. 7.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Träger `StandCauseStore`, Pflichtangabe `causes` an `ObjectStore` und `RelationStore`, die Schreibwege, die die
  Mengen vereinigen, und das Upgrade der Einrichtung —
  [slice-061](../done/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md); dieser Slice liest
  sie und setzt ihn
  voraus (§4).
- Das auslösende Objekt selbst und die Standwahl —
  [slice-545](../done/slice-545-eigenaenderungen-mit-positionsbelegen.md) und
  die Slices davor; ihre Standwahl ist die Grundlage der Lesungen hier.
- Bedingungen außerhalb der Stände nach
  [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) (Einzelschreiber, `Offers`,
  `Link` , Policy-Bedingung) —
  [slice-561](../open/slice-561-einzelschreiber-angebotslage-und-verknuepfungslage-bauen.md);
  Schutzlage und Bestätigung —
  [slice-563](../open/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md) und
  [slice-562](../open/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md). Sie setzen diesen
  Slice voraus.
- Kein Befehl `REQUEST_ASSIGNMENT` und keine Urheber der Stände, die der Antrag prüft (`SPEC-402` Nr. 7 f)): Der
  Befehl hat noch keinen Handler; beides baut
  [slice-616](../open/slice-616-prozessbefehl-request-assignment-bauen.md).
- Keine Prüfung der Funktionstrennung und keine Urheber der Zuweisungslagen, die sie liest (`SPEC-402` Nr. 7 f),
  Fall W-5 in `SEC-53`): Kein Handler prüft sie, ohne sie gibt es keine Lesung. Beides baut
  [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md).
- Kein Eintrag `originalState` nach `SPEC-401` Nr. 4 a) (1) bis (5) samt den Fällen dazu in Nr. 4 h), kein gemeinsamer
  Lesestand von O und N (`SPEC-457` Nr. 5 a)) und nicht die Fälle `SEC-53` (n) bis (p): Sie kamen mit
  [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)
  und dem Lastenheft 0.118.0 nach dem Bau hinzu. Alles trägt
  [slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md).
- Prüfung auf Vorteile über den Weg hinaus, den die Instanz geht (`SPEC-386`, `SPEC-404`) — `wave-005-iam`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Lesungen: Jede Lesung eines Schritts bringt die Menge aus dem neuesten Stand ihres Trägers mit, für O und N
      gleich; Regelresultate tragen `results[].causes` nach SPEC-124 einschließlich der fachlichen `$id`-Lesung
      ihres auslösenden Objekts; die Urheber einer Wirkung umfassen die Stände, die der Befehl
      nach `SPEC-402` Nr. 7 f) Einleitung prüft; Ersatz bei fehlendem Träger; `EventTrigger` liest bei
      `RelationChanged.v2` die Quelle (`SPEC-402` Nr. 7 d) bis i), `SPEC-124`, `SPEC-465` Nr. 4). Je Glied ein Fall
      in `blf-process` zu [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) mit
      roter Mutation in einem eigenen Arbeitsbaum (`AGENTS.md` §6). Objektbefehle: Objektereignis und Audit von
      `UPDATE_OBJECT` tragen die Vereinigung der Menge von `$id` des Zielobjekts mit den Urhebern der Wirkung, die von
      `CREATE_OBJECT` die Urheber der Wirkung; je ein Fall in `ObjectProcessObjectCommandsTest` mit einem Urheber, der
      allein in der Menge von `$id` steht, rot unter der Mutation „Handler übernimmt allein die übergebenen Urheber“.
      Die Stände, die der Antrag prüft, trägt
      [slice-616](../open/slice-616-prozessbefehl-request-assignment-bauen.md); die Zuweisungslagen, die die
      Funktionstrennung liest, trägt
      [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md).
- [x] Durchstich: Die Fälle `SEC-53` (a) bis (g) (`SPEC-057`) sind belegt, im Durchstich oder als Einheitsfall
      (`SPEC-402` Nr. 7 l)), je auf der Stufe aus §3, „Stufe der Fälle“. Im Durchstich liegen darunter das Beispiel
      aus §1, ein Fall mit `RelationChanged.v2` und der nicht gewählte Zweig (D8), je mit erzwungener Reihenfolge.
      Jeder Fall wird rot unter seiner Mutation aus der Fitness Function von
      [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) und aus `SEC-53` (a)
      bis (g). Ausgenommen sind die Angebotslage in (g) und `EMIT_EVENT` (Träger: §3, Satztabelle) und die Mutation
      „Prüfung der Funktionstrennung bringt keine Menge“ (W-5; Träger:
      [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md)). Zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g).
- [x] Aus slice-315 übernommen: Die Zellen ND-1 und ND-3 aus §3 sind belegt, jede unter ihrer Mutation rot.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
- [x] Ändert der Diff den Start oder die Verdrahtung der Komposition, fährt der Implementer `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Das ist eine Vorgabe des Operators vom 2026-12-22
      nach dem roten Closure-Lauf von slice-315; die E2E-Läufe an der Closure bleiben geschuldet.
- [x] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); der Diff ändert Durchstich-Tests unter
      `referenzanwendung/`, ein Auslöser nach `SPEC-542` Anm. 10 Nr. 7, und die Closure fährt die E2E-Targets nach
      Nr. 1 dort.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; die Sätze nach [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) stehen |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` | update | Mengen je Lesung aus dem neuesten Stand, Ergebnisursachen nach SPEC-124, Urheber der Wirkung, Ersatz bei fehlendem Träger |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessCommandStep.kt` | update | Urheber der Wirkung umfassen die nach `SPEC-402` Nr. 7 f) geprüften Stände |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/EventTrigger.kt` | update | `RelationChanged.v2` liest die Quelle der Relation als auslösendes Objekt |
| `blf-model`: `RulePackage.kt`, `ProcessStateFacts.java`; `blf-rules`: `RuleChecker.kt`; `RulePackageReaderTest.kt`, `RuleCheckerTest.kt`, `RuleCheckerRelationspfadTest.kt`, `ProcessStateFactsTest.kt` | update / Abgleich | Tatsächliche minimale Paket- und Typprüfung der im Slice zugesagten Pfadlesungen für `DECIDE` und Befehlsfelder der bereits ausführbaren Schritte sowie des Relationsauslösers. Bestehende geprüfte Modell- und Ausdrucksformen erhalten. |
| `blf-engine`: `ProcessStepEvaluation.kt`, `Evaluator.kt`; `ProcessPositionObservationTest.kt` | update | Regulär gebundene Wert- und Herkunftslesung desselben Schrittausdrucks, gemeinsame Pfadlesung mit Standbezügen aus 061/R2, tatsächlicher Kandidat und unabhängige direkte Positionsbeobachtung. |
| `blf-api`: interner Herkunftsvertrag nach freigegebener R2-Fassung (`ProcessReadCauses.kt`, eigene Zeile) | neu | Verpflichtende neutrale Herkunftsübergabe der tatsächlichen regulären Auswertung. Die bestehenden öffentlichen Auswertungsformen und die getrennte tatsächliche direkte Positionsbeobachtung bleiben nach SPEC-457 Nr. 5 c) und e) erhalten. |
| `blf-process`: `ProcessInstances.kt`, `ProcessTransitions.kt`, `ProcessStandwahl.kt`, `ProcessExecutionAuthority.kt` | update | Persistierte Ergebnisursachen und tatsächlicher regulärer Branch-/Fortsetzungsbezug, die gewählte Kandidatengrundlage, Auslöser-/Startzuordnung und bestehender Zustandsbeleg. |
| `blf/core/blf-process/src/test/` | update | Fälle zum Liefer-Punkt „Lesungen“; `EventTriggerTest.kt`, `ProcessInstancesTest.kt`, `ProcessKernelTest.kt`, `ProcessKernelGrundlageTest.kt`, `ProcessCommandStepTest.kt`, `ProcessOwnWritesTest.kt`, `StandwahlObservationTest.kt`; neu `ProcessReadCausesTest.kt`, `ProcessStandwahlCausesTest.kt`; Aufbau in `ProcessKernelFixture.kt`, `StandwahlFixture.kt`, `CauseEvaluations.kt`. |
| `referenzanwendung`: `Basiskomposition.kt`, `MultiRelationPathDurchstichTest.kt`, `ProzessHerkunftSpeicherTest.kt` | update | Tatsächliche Bindung der Step-Auswertung mit den zuständigen Stand- und Relationslesern; regulärer Produktaufruf und Erhalt der Ergebnis-, Herkunfts- und Speicherbelege. |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectProcessObjectCommands.kt` | update | `UPDATE_OBJECT` liest die Menge von `$id` des Zielobjekts unter der Objektsperre und vereinigt sie mit den Urhebern der Wirkung für Objektereignis und Audit |
| `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/`: `ObjectProcessObjectCommandsTest.kt`, `ObjectProcessRelationCommandsTest.kt` | update | Fälle der Objekt- und Relationsbefehle zum Liefer-Punkt „Lesungen“ |
| `InMemory.kt` im selben Paket | update | Speicher-Double mit den Urheberträgern der Befehlstests |
| `ObjectCommandsFixture.kt`, `RelationCommandsFixture.kt` im selben Paket | neu | Aufbau der beiden Befehlstests als eigene Klasse; die Testklassen halten so die Grenze `MAX_LINES_PER_CLASS` |
| `ProzessUrheberFixture.kt`, `ProzessUrheberDurchstichTest.kt`, `StandCauseUpgradePostgresTest.kt`, `BrokerIntakePostgresFixture.kt` unter `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` | neu / update | `SEC-53` mit erzwungener Reihenfolge, Beispiel aus §1, `RelationChanged.v2` |
| `referenzanwendung/src/test/`: `BasiskompositionTest.kt` | update | ND-1 |
| `ProzessLadeauditDurchstichTest.kt` (Durchstich), `ProzessHerkunftPruefer.kt` (Test) unter `referenzanwendung/src/` | update | Aufbau und Prüfung folgen den Resultaten mit `causes` |
| `blf-testing`: `SpaetereSchemaversionProzessTest.kt`; `blf-persistence-postgresql`: `JdbcStandCausesTest.kt` | neu / update | L11 (W-6): Bestand einer späteren Schemaversion bis zur Wirkung und am JDBC-Träger |
| `open-iam-identity`: `MutationParticipantTest.kt`, `ArchivedIdentityDeletionTest.kt` | update | W-4: Anlage und Ende eines Ruheeintrags vereinigen die Urheber des Aufrufs |
| `docs/user/regelpakete.md`, `harness/sensors/durchstich.md`, `harness/sensors/test.md` | update | Auslöser `RelationChanged.v2`, Urheber gelesener Stände, neue Testklassen |
| `slice-509`, `slice-616` unter `docs/plan/planning/open/`; Berichte zu slice-566 unter `docs/reviews/` | update / neu | Träger der ausgenommenen Befehle und von W-5; Ergebnisse von Review und Verifikation |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach `make spec-abdeckung`; Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |
| `blf-api`: `ProcessReadCauses.kt` | neu | Vertrag nach [ADR-0151](../../adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md): `StepCauseEvaluation`, `ProcessCandidateCauseEvaluation` und ihre Ergebnisformen |
| `blf-process`: `ProcessPathWrite.kt`, `ProcessHistoricalWrite.kt`, `ProcessPathWriteTest.kt` | neu / update | Frühere Eigenschreibung mit Relationspfad gilt nach ihrem gespeicherten Beleg (Zellen H0 bis H13) |
| `blf-process`: `ProcessReadBinding.kt` | neu | Bindet je Auswertung die Urheber der gelesenen Stände an Resultat und Wirkung |
| `tools/repo/process-proof/`: `soll.tsv`, `AuthorityRules.java` | update | Sollform und zulässige Übergänge der geänderten Prozessklassen |
| `blf-process`: `ProcessCandidateObservation.kt`, `CheckedProcessCandidate.kt`, `ProcessClaimPlanner.kt` | update | Kandidatenauswertung mit Ursachen, Bindung der Ursachen an den geprüften Kandidaten, Endzustand bei ungültigen gespeicherten Ursachen |
| `blf-engine`: `ObjectProcessRelationCommands.kt`, `ProcessCommandChecks.kt` | update | Kantenmenge der Quelle und `$id` von Quelle und Ziel gehen in die Urheber des Relationsbefehls ein (`SPEC-402` Nr. 7 f), `SEC-53` (e)) |
| `blf-testing`: `ProcessStepReadCausesTest.kt` (neu), `ProcessStepEvaluationTest.kt`, `ProcessActivationTest.kt`, `ProcessInstanceQueryScenarioTest.kt`; Aufbau in `ProcessWorld.kt`, `EngineWorld.kt`, `NumericRecalculationTest.kt`, `ProcessCandidateObservationBindingTest.kt` | neu / update | Auswertung mit Ursachen am echten Evaluator über die Speicher-Doubles; Abfrage und Abbruch bei ungültiger Menge |
| `tools/repo/ports/signaturstand.txt` | update | Signaturstand der Ports folgt dem Vertrag aus `ProcessReadCauses.kt` |

Die Zeilen zu `RulePackage.kt`, `RuleChecker.kt` und ihren Tests umfassen den vorgezogenen Bauabschnitt;
`RuleCheckerTest.kt` ändert allein er. Gelesen und unverändert: `RelationExpressionReads.kt`, `RuleStands.kt`,
`Process.kt`, `ProcessCandidates.kt`, `ProcessWaitingSteps.kt`, `ProzessTest.kt`,
`EvaluatorPositionObservationTest.kt`, `ProcessCandidateObservationTest.kt`, `ProcessStandwahlTest.kt`,
`ProcessWorkerTest.kt`.

### Matrix der Lesungen und Satztabelle

Stufe U ist `make test`, D ist `make e2e-embedded`. „Träger“ steht für den Eintrag in `StandCauseStore`.

**Lesungen der Auswertung** (`ProcessStepReadCausesTest` in `blf-testing`, echter Evaluator, je Zelle am regulären
Aufruf und am Kandidaten, also für O und N):

| Zelle | Lesung | Erwartung (Spec-Stelle) | Rote Mutation | Stufe |
|---|---|---|---|---|
| L1 | direktes Attribut, Träger vorhanden, Wert vorhanden und fehlend | Menge der Position (`SPEC-402` Nr. 7 e)) | direkte Lesung auslassen | U |
| L2 | Attribut über einen Pfad | Menge der Zielposition und jeder durchlaufenen Kantenmenge | Zielposition auslassen; Kantenmenge auslassen | U |
| L3 | Pfad ohne Ziel | Menge der leeren Kantenmenge | leere Kantenmenge auslassen | U |
| L4 | Träger der Position fehlt | Ersatz: Menge von `$id` (Nr. 7 h)) | Ersatz ohne `$id` | U |
| L5 | Träger der Position und von `$id` fehlen | `unknown` | Ersatz leer | U |
| L6 | `$id` im Ausdruck und `$id` des auslösenden Objekts bei `EVALUATE_RULE` | Menge von `$id`; Subjektbeitrag `CAUSES` | Subjektbeitrag auslassen | U |
| L7 | Regel oder Feld allein aus Konstanten | Ausdrucksbeitrag `KNOWN_EMPTY`; beim Befehl auch der Subjektbeitrag | leeren Beitrag als fehlend melden | U |
| L8 | Kante wird zwischen dem Lesen der Relationen und dem des Trägers festgeschrieben (W-3) | die Menge enthält deren Urheber | Träger vor den Relationen lesen | U |
| L9 | `DECIDE` ohne `when` | trifft zu (`SPEC-461` Nr. 1) | fehlendes `when` als falsch | U |
| L10 | Auslöser `RelationChanged.v2` mit `relationTypeId` | auslösendes Objekt hat den Quelltyp der Relationsart (`SPEC-462` Nr. 2 b)) | Zieltyp statt Quelltyp | U |
| L11 | Relationsart einer späteren Schemaversion an einem Objekt der Einrichtung (W-6) | Kantenmenge ohne `unknown`; die Instanz wirkt (Nr. 7 h) (1)) | Ersatz der Kantenmenge immer aus `$id` | U |

**Resultat, Wirkung und Auslöser** (`ProcessReadCausesTest`, `ProcessStandwahlCausesTest`, `ProcessInstancesTest`,
`EventTriggerTest` in `blf-process`):

| Zelle | Glied | Erwartung (Spec-Stelle) | Rote Mutation | Stufe |
|---|---|---|---|---|
| R1 | Regelschritt | `results[].causes` ist Subjekt- und Regelbeitrag (`SPEC-124`) | Subjektbeitrag nicht im Resultat | U |
| R2 | Befehl hinter einem `BRANCH` | Urheber der Wirkung sind Instanz, Felder und das Resultat des `BRANCH` auf dem Weg | Resultat auslassen; Felder auslassen | U |
| R3 | Regelschritt ohne `BRANCH` auf dem Weg | sein Resultat geht nicht in die Wirkung ein (Nr. 7 e)) | alle Resultate vereinigen | U |
| R4 | gespeichertes Resultat ohne Menge | `unknown`, Entzug erlaubt, sonst `CAUSES_MISSING` (Nr. 7 i), Nr. 8) | fehlende Menge als leer | U |
| R5 | gespeicherte Menge ungültig | fällige Instanz endet `FAILED` ohne Versuchszählung, die übrigen laufen; Abfrage und Abbruch bleiben (`SPEC-457` Nr. 6) | Dekodierfehler bricht den Lauf ab | U |
| R6 | Ergebnis der Auswertung unvollständig | `CAUSES_MISSING`, `FAILED`, keine Wirkung, kein Resultat | Form nicht prüfen | U |
| R7 | Auswertung ohne Ursachenvertrag gebunden | `PORT_NOT_CONFIGURED` bei der Initialisierung, Kandidatenvertrag allein mit Standwahl | Bindung nicht prüfen | U |
| R8 | O und N je mit eigenen Lesungen | jeder Kandidat trägt die Mengen seiner Lesungen; die Bestimmung hinzugekommener Identitäten bleibt unverändert | Mengen von O für N; Mengen in die Bestimmung | U |
| R9 | Wegwechsel und Rücktransport | Resultatmengen bleiben erhalten | `copyPaketform` ohne Menge | U |
| T1 | `RelationChanged.v2` | auslösendes Objekt ist `sourceId`, `relationTypeId` und `change` gelesen (`SPEC-465` Nr. 4) | `targetId` lesen | U |
| T2 | Auslöser mit `relationTypeId` bzw. `change` | startet allein bei Übereinstimmung; Vorfilter und Modell prüfen beide, darum auch in `ProcessStateFactsTest.kt` | `relationTypeId` nicht vergleichen | U |
| T3 | Definition ohne feststehenden Objekttyp, die `resource` liest oder eine Regel führt | `PROCESS_DEFINITION_INVALID` (`SPEC-462` Nr. 2 b)) | Prüfung auslassen | U |

**Geprüfte Stände der Befehle** (`ObjectProcessObjectCommandsTest`, `ObjectProcessRelationCommandsTest` in
`blf-engine`):

| Zelle | Befehl | Erwartung (Spec-Stelle) | Rote Mutation | Stufe |
|---|---|---|---|---|
| B1 | `UPDATE_OBJECT` | Ereignis und Audit tragen Wirkung und Menge von `$id` | Handler übernimmt allein die übergebenen Urheber | U |
| B2 | `CREATE_OBJECT` | Ereignis und Audit tragen die Urheber der Wirkung | Handler ergänzt fremde Menge | U |
| B3 | `UPDATE_OBJECT` mit `NO_EFFECT` | die genannten Positionen vereinigen die Urheber (Nr. 7 b)) | bei `NO_EFFECT` nicht vereinigen | U |
| B4 | `CREATE_RELATION`, `REPLACE_RELATION` | Urheber umfassen Kantenmenge der Quelle, `$id` von Quelle und Ziel | Handler vereinigt die geprüfte Kantenmenge nicht; `$id` des Ziels nicht | U |
| B5 | geprüfter Stand mit `unknown` | `CAUSES_MISSING` ohne Wirkung; `DELETE_RELATION` wirkt und vereinigt `unknown` in die Kantenmenge | Prüfung vor dem Lesen der Stände | U |
| B6 | Zuweisungsbefehle | die Zuweisungsschranke liest `$id` von Identität und Rolle und die Zuweisungslagen (gebaut mit slice-061) | Zuweisungslage auslassen | U |

**Durchstich** (`ProzessUrheberDurchstichTest`, Reihenfolge erzwungen über einzeln ausgeführte Schritte):

| Zelle | Fall | Erwartung | Rote Mutation |
|---|---|---|---|
| D1 | Beispiel aus §1: P2 hängt sich an eine andere Abteilung, während die Instanz von P1 läuft | `OWN_ADVANTAGE_REJECTED`, keine Rolle | direkte bzw. Pfadlesung auslassen |
| D2 | Person ändert ein über die Relation gelesenes Objekt | wie D1 | Zielposition auslassen |
| D3 | U ändert das Attribut, V überschreibt es; V schreibt denselben Wert, auch pseudonymisiert und nach Schlüsselwechsel, dort am quellgeführten Attribut von `identity` | wie D1 | Menge an der letzten Änderung beenden |
| D4 | `RelationChanged.v2` löst aus | wie D1; die Gegenprobe zugunsten einer anderen Person wirkt | Zielobjekt als auslösendes Objekt |
| D5 | W-1, X-1: eigene Prozessschreibung aus einer Pfadlesung, auch mit gleichem Wert; ein zweiter Prozess liest das Attribut | Ereignis des zweiten Prozesses trägt die Urheber der gelesenen Stände | Prozessschreibung vereinigt allein die Urheber der Instanz |
| D5a | X-1, Ablauf A-2': gleicher Wert in Schritt 1 nach einer fremden Zwischenversion, danach `ASSIGN_ROLE` derselben Instanz unter O | keine neue Version; mit U wie D1, mit X statt U entsteht die Rolle | Menge zur verwendeten Version lesen |
| D6 | W-2: berechnetes Attribut ohne Formänderung | wie D1 | Zurückschreiben vereinigt allein die Ursachen des Auftrags |
| D7 | U beendet die eigene Rolle A, ein Prozess weist ihr A erneut zu; der Teil von W-5 zur Zuweisungslage | `OWN_ADVANTAGE_REJECTED`, keine Rolle; W-5 mit Rolle B: slice-509 | Zuweisungsschranke vereinigt die Zuweisungslage nicht |
| D8 | W-2, Ablauf A-3: `c = if(flag, x, y)`, `flag` falsch; U setzt `x`, `c` bleibt; V setzt `flag`, ein Prozess liest `c` | wie D1; mit X statt U entsteht die Rolle | Zurückschreiben vereinigt allein die Mengen des gewählten Zweigs |
| Da | (a) Bestand vor der Einrichtung | `FAILED` mit `CAUSES_MISSING`; die Position trägt `unknown` und V | Anlegen ohne Ersatzmenge |
| Db | (b) Relation, die besteht, anlegen; die fehlt, entfernen | Kantenmenge enthält die `causes` | bei `NO_EFFECT` nicht vereinigen |
| Dc | (c) Ruheeinträge anlegen, erneuern, entfernen; übrige Wege siehe unter der Tabelle | Kantenmenge enthält je Weg die `causes` (Einheitsfall in `DormancyTest`) | `RENEW` vereinigt nicht; `REMOVE` vereinigt nicht |
| Dd | (d) Zuweisungsschranke ohne Wirkung | Zuweisungslage enthält die `causes` (Einheitsfälle in `AssignmentGateTest`) | Schranke vereinigt nur bei Wirkung |
| De | (e) U entfernt die eigene Relation mit `max` 1, ein Prozess legt für U eine neue an, auch auf ein von U angelegtes Ziel | `OWN_ADVANTAGE_REJECTED` | wie B4 |
| Df | (f) nicht genannte Position eines von U angelegten Objekts | `OWN_ADVANTAGE_REJECTED` | Ersatz ohne `$id` |
| Dg | (g) Einrichtung mit zwei Mandanten und mehreren Objekten (`StandCauseUpgradePostgresTest`) | je Mandant ein `CAUSES_UNKNOWN` | Ereignis je Objekt; Einrichtungsstand fehlt |

**Stufe der Fälle** aus `SEC-53`, die nicht im Durchstich liegen. `SPEC-402` Nr. 7 l) lässt Durchstich- und
Einheitsfälle zu, ohne sie einem Fall zuzuordnen; die Spalte „beide“ in `SPEC-057` nennt die Kompositionen, keine
Teststufe.

| Fall | Stufe | Festlegung | Beleg |
|---|---|---|---|
| (c) Ruheeintrag | U | `SPEC-340` Nr. 1 legt den Schreiber als Anwendungsklasse fest, `SPEC-402` Nr. 7 l) lässt den Einheitsfall zu. W-4 ([ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md)) teilt sich: Träger `PERS-CT-29` in `make contract-test` und `make integration-test`, Schreiber Dc (`DormancyTest`) in `make test`, mit der Mutation aus W-4 | Dc, `DormancyTest`; `MutationParticipantTest`, `ArchivedIdentityDeletionTest` |
| (d) Schranke ohne Wirkung | U | `SPEC-402` Nr. 7 l) | Dd, `AssignmentGateTest` |
| nebenläufige Relation | U | [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md), W-3: `make test` | L8 |
| neue Relationsart | U | [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md), W-6: `make test` | L11, `SpaetereSchemaversionProzessTest`: Relationsart und Attribut bis zur Wirkung der Instanz, je mit Gegenprobe; Kantenmenge am JDBC-Träger in `JdbcStandCausesTest` |
| nicht gewählter Zweig | U und D | [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md), W-2: `make e2e-embedded` | U: `RelationPathRecalculationTest`, aus slice-061; D: D8, `ProzessUrheberDurchstichTest` mit den fünf Lagen unter der Tabelle |

Einheitsfälle für Dc und Dd lässt `SPEC-402` Nr. 7 l) zu. Zwei Wege bestehen im Code: die Anlage einer Relation
zu einer ausgetretenen oder gelöschten Identität und das Ende ohne Bestätigung durch die archivierte Löschung. Ihre
Fälle prüfen die Kantenmenge in `MutationParticipantTest` und `ArchivedIdentityDeletionTest`. Austritt und Bestätigen
haben allein ihren Port; ihre Fälle entstehen mit slice-623, beim Löschen der Identität mit
slice-460, bei der Verantwortung mit slice-462. Der Einheitsfall
belegt die drei Änderungsarten des Schreibers `DormantRelationWriter`, über den nach `SPEC-402` Nr. 7 g) jeder dieser
Wege schreibt.

**Lagen von D8** (W-2), je mit U abgewiesen und mit X wirksam; `c` ist `bereich`, `flag` ist `anstoss`. In den ersten
vier ist `x` der Name einer Einheit, den U ändert, bevor V den Eintrag an sie hängt; der Auftrag trägt damit allein V,
und Menge(`c`) erhält U nur aus Menge(`x`):

- `zweig`: Der Zweig mit `x` bleibt nicht gewählt.
- `wechsel`: V wählt ihn danach (Ablauf A-3).
- `zurueck`: wie `wechsel`; X setzt `x` vorher auf den alten Wert zurück.
- `oder`: `c = x oder y`; X nimmt `y` danach zurück (Beispiel zu Option M).
- `direkt`: Ablauf A-3 mit `x` am Eintrag selbst; der Auftrag trägt U.

Nach der Änderung hat `c` keine neue Version. Mutationen: allein die Mengen des gewählten Zweigs (`zweig`, `wechsel`,
`zurueck`), keine Vereinigung ohne neue Version (alle), allein die Ursachen des Auftrags (alle außer `direkt`).

**Grenze von L11:** Das Objekt der Einrichtung liegt auf dem Pfad der Lesung. Ist es selbst das auslösende, liest jeder
`EVALUATE_RULE` die Menge seiner `$id` mit `unknown` (`SPEC-402` Nr. 7 e)), und allein ein entziehender Befehl wirkt.

**Frühere Eigenschreibung aus einem Relationspfad** (Befund F-1 des Reviews): Schritt 1 schreibt `marke` aus dem Pfad
zur Einheit, danach ändert sich der Pfad, dann wirkt ein Rollenbefehl. O verwendet die beim eigenen Schritt bekannten
Eingaben und Ergebnisse (`SPEC-401` Nr. 4 a) (6)); die Instanz endet `COMPLETED` mit der Wirkung des Vergleichslaufs.
Stufe D ist `ProzessUrheberDurchstichTest`, Stufe U `ProcessPathWriteTest` in `blf-process`.

Die Zellen H0 bis H13 folgen der Fassung von `SPEC-401` Nr. 4 a) vor
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md). Sie gilt nach Nr. 4 a)
(6) für jede Instanz ohne `originalState` weiter, und dieser Slice legt die Liste an keiner Instanz an. Nr. 4 a) (1)
bis (5) ist hier eine Ausnahme, Träger
[slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md);
das betrifft vor allem H8 bis H12.

| Zelle | Änderung nach Schritt 1 | `ASSIGN_ROLE` | `END_ASSIGNMENT` | Stufe |
|---|---|---|---|---|
| H0 | keine (Vergleichslauf) | Rolle zugewiesen | bestehende Zuweisung beendet | D, U |
| H1 | Wert am Pfadziel, durch Unbeteiligte X | wie H0 | wie H0 | D, U |
| H2 | Kante beendet | wie H0 | wie H0 | D, U |
| H3 | Kante hinzugekommen | wie H0 | wie H0 | D |
| H4 | Kante beendet und Zielobjekt gelöscht; das Löschen entfernt Objekt, Historie und Urheberträger | wie H0 | wie H0 | D |
| H5 | Wert bzw. Kante, durch die betroffene Person U | wie H0; U zählt nicht, der Schritt las ihre Änderung nicht | wie H0 | D |
| H6 | Wert durch X, der gelesene Wert stammt von U | `OWN_ADVANTAGE_REJECTED` (`SPEC-402` Nr. 7 c) (3)) | Entzug verlangt keine Prüfung | D |

| Zelle | Lage der früheren Schreibung | Erwartung | Stufe |
|---|---|---|---|
| H7 | Regel mit Pfad entschied den Weg | O behält die damalige Entscheidung | D, U |
| H8 | Schritt wirkte nach einer Fremdänderung auf N | je Regel und Feld: gleiche direkte Lesung gilt; ohne Pfad zählt die Auswertung auf O | U |
| H9 | wie H8, direkte Lesung eines Ausdrucks mit Pfad weicht ab | fehlender Beleg (`SPEC-401` Nr. 4 g)); die Auswertung am heutigen Pfad zählt nicht | U |
| H10 | Beleg passt nicht zu Definition, Auswertung oder Wert | fehlender Beleg | U |
| H11 | gelesene Position ist ungeklärt | fehlender Beleg | U |
| H12 | der Schritt ergibt heute keinen Feldwert | Schreibung mit Pfad gilt; Fehler der Datenhaltung bleiben sichtbar | U |
| H13 | vor der Schreibung auf N änderte U bzw. X eine gelesene Position | U zählt mit, `OWN_ADVANTAGE_REJECTED` (`SPEC-402` Nr. 7 c) (3)); bei X entsteht die Rolle | D |

**Satztabelle der DoD:**

| Satz | Zellen oder Ausnahme |
|---|---|
| Jede Lesung bringt die Menge aus dem neuesten Stand mit, für O und N gleich | L1 bis L6, L8, R8 |
| Regelresultate tragen `results[].causes` samt `$id`-Lesung | L6, R1, R4, R5, R9 |
| Wirkung umfasst die geprüften Stände nach Nr. 7 f) Einleitung | R2, R3, B1 bis B6, De |
| Antrag nach Nr. 7 f) | Ausnahme: `REQUEST_ASSIGNMENT` hat keinen Handler, ohne ihn gibt es keine Lesung. Befehl, Prüfungen und Urheber der gelesenen Stände baut [slice-616](../open/slice-616-prozessbefehl-request-assignment-bauen.md) |
| Funktionstrennung nach Nr. 7 f) | Ausnahme: Die Prüfung der Funktionstrennung ist nicht gebaut, ohne sie gibt es keine Lesung. Prüfung, Urheber der gelesenen Zuweisungslagen und Fall W-5 baut [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md). Hier belegt: die Zuweisungslage der zugewiesenen Rolle (B6, D7) |
| Ersatz bei fehlendem Träger | L4, L5, Da, Df |
| `EventTrigger` liest bei `RelationChanged.v2` die Quelle | L10, T1 bis T3, D4 |
| `UPDATE_OBJECT` und `CREATE_OBJECT` | B1 bis B3 |
| Fälle `SEC-53`, Beispiel aus §1, erzwungene Reihenfolge | Im Durchstich D1 bis D8, Da, Db, De bis Dg; als Einheitsfall Dc, Dd, L8 und L11 (Tabelle „Stufe der Fälle“) |
| `EMIT_EVENT` (W-7), `result`-Knoten, Activity | Ausnahme: Schrittarten und Knoten bauen slice-296, slice-312 bzw. slice-297; der Vertrag führt `resultSteps` bereits |
| Angebotslage in (g) | Nicht in diesem Slice: der Stand `Offers` ist nicht gebaut; Träger ist [slice-561](../open/slice-561-einzelschreiber-angebotslage-und-verknuepfungslage-bauen.md) (§1) |
| Fälle (h) bis (m) | Ausnahme: slice-561, slice-562 und slice-563 (§1) |
| Fälle (n) bis (p) | Ausnahme: seit dem Lastenheft 0.118.0; Träger ist [slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md) |
| `SPEC-401` Nr. 4 a) (1) bis (5) und die Fälle dazu in Nr. 4 h) | Ausnahme: neu gefasst mit [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md); Träger ist [slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md). H0 bis H13 belegen Nr. 4 a) (6) |
| ND-1, ND-3 | Tabelle „Aus slice-315 übernommen“ |

**Vorgezogener Bauabschnitt: Paket- und Typbindung (freigegeben am 2026-12-22).** Der eigenständig
auf der gelieferten 061-Grundlage prüfbare Abschnitt nutzt den regulären Paketreader und Checker für die
Relationspfade im `when` der bereits ausführbaren `DECIDE`-Regeln und in den Feldern der bereits ausführbaren
`APPLY_COMMAND`-Schritte, einschließlich der vorhandenen `properties.<attributeId>`-Form.
Der gebaute Stand liest in `RulePackage.kt` die Ausdrücke der `DECIDE`-Regeln und der regulären Befehls- und
Property-Felder über `boundedRelationExpression` mit der gemeinsamen Relationspfadform und Tiefengrenze.
Der Typchecker in `RuleChecker.kt` verwendet die bereits aus 061 verfügbare typisierte Traversierung über
registrierte Relationsdefinitionen bis zum Endtyp. `checkProcess` prüft die Literalbindung der Relationsart.
Die Fälle über diese regulären Einstiege belegen die fachliche Zulassung und Wert-/Pfadtypbindung eigenständig
auf der gelieferten 061-Grundlage. Die Normgrenzen von `SPEC-460`, `SPEC-461` Nr. 1 und `SPEC-462` Nr. 3/4
bleiben vollständig wirksam.

Die erste Dateireservierung ist auf folgende tatsächliche Pfade begrenzt:

- `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/RulePackage.kt`
- `blf/core/blf-rules/src/main/kotlin/io/github/pt9912/openiam/blf/rules/RuleChecker.kt`
- `blf/testing/blf-model-tests/src/test/kotlin/io/github/pt9912/openiam/blf/model/RulePackageReaderTest.kt`
- `blf/core/blf-rules/src/test/kotlin/io/github/pt9912/openiam/blf/rules/RuleCheckerTest.kt`

Der reguläre Reader- und Checker-Vertragsnachweis in `make test` umfasst auf neutralen registrierten
Typschemata die zulässigen `DECIDE`- und Befehlsfeldformen mit dem tatsächlichen, beim Lesen erhaltenen Pfad
und einem zum Endtyp passenden Ausdruck; skalare und mehrwertige Pfade mit den geltenden Typregeln;
angegebene leere/ungültige Pfade, unbekannte Relation, fehlender Endtyp, unpassender Endattribut-/Ergebnistyp
und der normierte Ausdrucksfeldpfad bei der Ablehnung; die unveränderten Quellen-, Operator-, Tiefen-,
Deklarations- und Typgrenzen der jeweils regulären Eingangskontexte. `properties.<attributeId>` bleibt an die
vorhandene Feld-/Attributform gebunden. Die Fälle beobachten die normale Reader- und Checker-Ausgabe.
Die bestehende Prüfung geschützter Relationswerte und die sonstigen bereits geltenden Modell- und
Paketvertragsfälle bleiben wirksam. Die vollständige Prozessausdrucksabnahme einschließlich `result` verbleibt
wie unten in 312. `RelationChanged.v2` einschließlich seines Auslöserfilters und der tatsächlichen
Quelltyp-/Objektbindung gehört zum anschließenden regulären Produktpfad; es verlangt den durchgehenden
Modell-, Auslöser- und Kernel-Anschluss, der im ersten Abschnitt nicht beansprucht wird.

Die Strukturprüfung nach
[ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) und
[ADR-0149](../../adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) erfasst diese Methoden.
Ihre tatsächlichen Form-Diffs sind aus den real kompilierten Klassen beider gepinnter JDKs festgestellt.
Die bereits freigegebene gemeinsame Sollform, Sensorbeschreibungen, Signaturstand und Matrix werden erst nach
der tatsächlichen Dateiübergabe aus 315 und dem gemeinsamen integrierten Stand unabhängig geprüft und
fortgeschrieben. Ein Zwischenstand mit formaler Abweichung bleibt im eigenen Zweig; vollständige Gates und
alle §2-Nachweise sind vor der Übergabe zur Closure verbindlich. Die übliche Speichergrenze, höchstens zwei
schwere Läufe und die getrennten Worktree-Caches gelten.

**Geprüfter Zwischenstand (2026-12-22):** Der Paket-/Typvorbau liegt auf Zweig `slice-566` im Commit
`90f2cfd2f616fbb0509c917de03d3eea1d2e3645` über der Hauptzweigbasis `b6c747045`. Der Diff trägt die vier
reservierten Modell-/Checker-/Testdateien und 54 durch den tatsächlichen Unit-Lauf erzeugte Stempel-/Messdateien.
`make test` R2 Exit 0, 49 stempelbare Einheiten PASS. Die tatsächlichen Reader- und Checker-JUnit-Berichte
enthalten zusammen 94 bestandene Fälle, 47 pro JDK und davon sieben neue Fälle pro JDK. Der unabhängig geprüfte
Abgleich und die belegten Strukturabweichungen stehen mit den Berichten in §7. Die Dateiübergabe nach §4 liegt vor:
slice-315 ist auf `main`, der Zweig führt diesen Stand. Alle DoD-Punkte bleiben verbindlich.

**Planpräzisierung 2026-12-22 (Planner):**
 Der tatsächliche Prozessleseweg aus §2 setzt die minimale reguläre
Paket-/Checker-Bindung der `DECIDE`- und Befehls-Pfadwerte und des `RelationChanged.v2`-Auslösers voraus.
566 baut diese Eingänge und ihren realen Wert-/Herkunftslesepfad auf dem integrierten 061-/315-Stand mit dem
vorhandenen gemeinsamen Reader/Evaluator. Er belegt die eigene Zusage am regulären Produktpfad. Die vollständige
Prozessausdrucks-/Compiler-/Typ-/Pfadabnahme einschließlich `result`-Knoten bleibt in 312 §2. Der vorhandene
Verbrauch gespeicherter Regelresultate und der Branch-/Wegursachen erhält hier die Herkunftsbindung; 312 verwendet
sie für die dort geschuldete vollständige `result`-Auswertung. Die produktiven weiteren Schrittarten folgen
ihren bereits zugeordneten Trägern.

Die gemeinsam nachgeprüfte und freigegebene R2-Fassung
[ADR-0151](../../adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md) präzisiert den verpflichtenden
internen Herkunftsvertrag der regulären Auswertung. Die tatsächliche einmalige Auswertung in der bestehenden
Transaktion liefert den fachlich gebundenen Root-Stand `$id`, die Regel- bzw. Feldbeiträge einschließlich einer
gegebenenfalls nachweislich leeren Ausdrucksursachenmenge und die tatsächlich ausgewerteten Ergebnisbezüge.
Die Formen von `StepInputs`, `CandidateStepInputs`, `CandidateDependencies` und der direkten Positionsbeobachtung
bleiben bestehen. Die vollständig gebundene Resultatursachenmenge wird als gültiges `CauseSet` in
`results[].causes` zusammen mit dem tatsächlichen Resultat im selben Commit geführt. Die bestehende
Auswertungsform, Felder, Weg- und Versionsbelege bleiben gültig. Umsetzung des präzisierten internen Vertrags
setzt die gemeinsame unabhängige Prüfung und Operatorfreigabe voraus.

Konkrete interne Vertragsbindung nach R2 in `blf-api`: `StepCauseEvaluation` mit `evaluateWithCauses` und
`StepInputsWithCauses`, `ProcessCandidateCauseEvaluation` und `CandidateStepInputsWithCauses`, bei gebundener
`ObservedProcessCandidateEvaluation` gemeinsam mit deren tatsächlich beobachteter Ergebnisform aus demselben
Auswertungsaufruf. `StepReadCauses` trägt den verpflichtenden Subjektbeitrag und je tatsächlicher Regel bzw. je
Befehlsfeld einen `ExpressionReadCauses` mit `StandReadContribution` (`CAUSES` oder `KNOWN_EMPTY`) und den
wirklich ausgewerteten `resultSteps`. Die Regel-/Feldform folgt den tatsächlich ausgeführten Eingängen. Der
Root-Beitrag bei `EVALUATE_RULE` ist `CAUSES` aus der fachlich gebundenen `$id`-Lesung. Bei den übrigen
ausgewerteten Schritten hat der Beitrag ohne eine fachlich erforderliche Objektlesung die Form `KNOWN_EMPTY`.
Die tatsächliche reguläre
Auswertung und die aktivierte Standwahl benötigen die in R2 ausdrücklich festgelegten Bindungen; bei gebundenem
beobachteten Kandidatenvertrag trägt derselbe Aufruf auch den geschuldeten Beobachtungsbeleg. Das vollständige
Ergebnis wird dem wirklichen Schritt- und Kandidatenaufrufer gebunden übergeben.

**Reguläre Belege für §2 (nach der freigegebenen R2-Fassung):**

- `ProcessStepEvaluationTest.kt` und `ProcessPositionObservationTest.kt`: je ein regulärer tatsächlicher
  Auswertungsaufruf auf der normalen und der gewählten Kandidatengrundlage mit den verpflichtend gebundenen
  Herkunftsbeobachtungen derselben Auswertung. Reguläre neutrale Vertragsfälle halten die exakte Regel- bzw.
  Feldzuordnung, `KNOWN_EMPTY` als leeren Ausdrucksbeitrag, `CAUSES` für den verpflichtenden Root-Stand und die
  tatsächlichen `resultSteps`. Kandidatenfälle beobachten die eine reguläre Ergebnisform, bei gebundener direkter
  Positionsbeobachtung mit `observed` aus demselben Aufruf; die ausschließende Form und die vollständige
  Regel-/Feldzuordnung sind regulär zu prüfen. Reguläre reine konstante `DECIDE`-Regeln mit `when` wahr und
  falsch und ohne `when`: der lesende Vor-Bau-Abgleich auf `c8471dd38` zeigt beim fehlenden `when` in
  `ProcessStepEvaluation` den Rücklauf falsch (`result?.value == TypedValue.Bool(true)`). 566 gleicht diesen
  Fachfall an die geltende Regelsemantik nach SPEC-461 Nr. 1 an. Die echte konstante Auswertung hat einen bekannten
  leeren Ausdrucksbeitrag und liest den fachlich nötigen `$id`-Stand des auslösenden Objekts. Beide tatsächlichen
  Auswertungseingänge binden die neueste geltende Standursachenmenge zur jeweiligen Wertgrundlage. Regulär gelesene
  fehlende Attributwerte, leere Kantenmengen, nichtleere Mengen und Ersatzmengen bei fehlendem Träger tragen ihre
  geschuldete Herkunft. Die getrennten tatsächlichen direkten Positions-/Versionsbelege bleiben erhalten.
  Bei der Feldform ohne fachlich erforderliche Objektgrundlage belegt der reguläre Fall den Subjektbeitrag
  `KNOWN_EMPTY`. Die tatsächlichen Ergebnisbezüge je Regel und Feld tragen die erste Auftretensreihenfolge und
  stimmen bei Kandidaten mit `CandidateDependencies` überein.
- `ProcessKernelTest.kt`, `ProcessCommandStepTest.kt`, `ProcessStandwahlTest.kt`, `ProcessInstancesTest.kt` und
  `ProcessWegwechselTest.kt` prüfen beide tatsächlichen Ergebniserzeuger `ProcessKernel.applyStep` und
  `ProcessStandwahl` mit der vollständigen gebundenen Ergebnisursachenmenge. `ProcessInstances`-Codec,
  `StepResult.copyPaketform` und `ProcessTransitions` führen die gültige `causes`-Form bei Wiederlesung,
  regulärem Wegwechsel und erneuter Speicherung der Ergebnisliste vollständig weiter. Der konkrete reguläre
  Fortsetzungsfall umfasst eine gültige bekannte Menge, eine tatsächlich unbekannte Menge und das alte
  Ergebnis ohne Ursachenfeld mit der vorgeschriebenen `unknown`-Auslegung. Neuen erfolgreichen Ergebnissen
  ist die vollständige gültige Ursachenzuordnung gebunden. Die geschlossene `CauseSet`-Form bleibt gültig.
- Reguläre Kompositions-, Auswertungs- und Speicherfehlerfälle an `ProcessKernelFixture.kt`,
  `ProcessKernelTest.kt`, `ProcessWorkerTest.kt`, `ProcessInstancesTest.kt` und den tatsächlichen Start-/Abfrage-
  und Abbruchträgern: die fehlende Pflichtbindung der regulären Auswertung bzw. Standwahl liefert
  `PORT_NOT_CONFIGURED` im Initialisierungsweg. Ein unvollständiges Ergebnis der tatsächlich gebundenen Auswertung
  führt vor Fachwirkung über den bestehenden `CAUSES_MISSING`-Finalfehler zu `FAILED` ohne Wiederholung mit der
  geschuldeten Instanz-CAS-/Lease-Bindung. Reguläre Bestands-/Codec-Lesung mit `unknown`, ungültige persistierte
  Ursachenform und tatsächliches späteres fälliges Fortführen prüfen; die tatsächliche Instanzgruppe erhält ihre
  geschuldete unabhängige Claim-/Worker-Fortsetzung. Abfrage, Abbruch und Übernahme-Metadatenlesung bleiben am
  geltenden Vertrag gebunden. Der vorab feststehende Abbruch, fehlende Fälligkeit und fremde Lease haben ihre
  bestehende Wirkung. Ein übernommener Versuch behält seine Zählung, der ungeclaimte Fehlerabschluss zählt
  keinen Schrittversuch. Nach gültig festgeschriebenem Fehlerabschluss liefert `advance` `DONE`, der
  Gruppenworker zählt diese Instanz und verarbeitet die übrige fällige Arbeit. Die jeweiligen
  vorhandenen Lade-, Versions-/Feld-/Weg-Herkunfts-, temporären Speicher- und Transaktionsfehlerfolgen bleiben
  gültig. Ein unbestätigter Fehlerabschluss lässt keinen bestätigten Zustand `FAILED` entstehen. Gescheiterte
  Auswertungen und Transaktionen erzeugen keinen festgeschriebenen neuen Resultatbeleg. Audit folgt der tatsächlich
  abgewiesenen Aktion; der technische Herkunftsfehler erzeugt allein keine neue fachliche Aktion. Der öffentliche
  Instanzabfrage-, Audit- und Ereignisinhalt bleibt nach dem geltenden Vertrag erhalten.
- `ProzessHerkunftSpeicherTest.kt` belegt am tatsächlichen Memory-Kompositionspfad die bestehende gebundene
  Feld-/Entscheidungs-/Versions- und Wirkungsherkunft und deren reguläre Fortführung. Die realen
  PostgreSQL-Nachweise in `ProzessTest.kt` und `ProzessStandwahlPostgresTest.kt` beobachten den tatsächlich
  gebundenen Regel-/Kandidatenaufruf, gespeicherte vollständige Ergebnisursachen nach Commit und regulärem
  Wiederanlauf, reguläre erlaubte Folgewirkung mit vollständiger Instanz-, Ergebnis- und weiterer
  Ursachenvereinigung, tatsächlichen Fachzustand und bestehenden Audit-/Ereignis-/Schritt-CAS-Beleg.
  312 setzt die vollständige `result`-Knoten-Eingabe und ihre regulären Produktfälle auf dieser Ergebnisbindung fort.
- Der bestehende Nachweis zu den tatsächlichen Prozess-, Positions-, Wert- und Ausdrucksformen wird bei der
  Änderung der internen Resultatform vollständig erhalten und auf dem realen integrierten Stand unabhängig
  geprüft. `make process-proof-check`, `make spec-abdeckung`, `make gates`, reguläre Integration und die
  bestehenden seriellen Closure-E2Es halten ihre bisherigen Pflichten.

### Aus slice-315 übernommen

Quelle ist die [Nachschau D](../../../reviews/2026-12-22-slice-315-code-nachschau-d.md) zu slice-315. Dort hätte jede
Änderung unter `referenzanwendung/` die E2E-Läufe der Closure entwertet; dieser Slice ändert die Pfade ohnehin.

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| ND-1 | `BasiskompositionTest`: Aufbau ohne Typregister mit einem vorhandenen Objekt; Start mit archivierter Löschung zu ihm | `InitializationFailed` mit `PERSISTENCE_UNAVAILABLE`, Bestand unverändert | `recordDeletion` des Bestandsspeichers endet ohne Ausnahme | Unit |
| ND-3 | `BrokerSignalsProbe.gauge` nimmt allein `blf.archive.pending.age` an | jede andere Momentmetrik ist ein Fehler; die Fälle mit dieser Probe bleiben grün | die Komposition meldet eine Momentmetrik unter anderem Namen | E2E |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-061](../done/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md) und slice-545 liegen in
`done/`. Mit 061 stehen `StandCauseStore`, die Pflichtangabe `causes` und die Ersatzmenge auf `main`.
[ADR-0151](../../adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md) ist Accepted.
Der nach unabhängiger Prüfung durch den Operator freigegebene vorgezogene Paket-/Typabschnitt besitzt eine
konkrete Dateireservierung nach §3. Der Startabgleich hält den tatsächlichen Besitz, den eigenen Zweig/Worktree
und die regulären Modell-/Checker-Prüfeinheiten fest. Der geprüfte 302-Teilstand `36b6c5250` bleibt auf seinem
Zweig; seine gemeinsame Parser-/Checker-Schreibarbeit ist nach §3 des 302-Plans bereits freigehalten.
Der Planner hat auf `2f0691ed5`, dem aktuellen 315-Commit `aa49f915f` einschließlich Arbeitsbaum und dem
geprüften 317-Teilstand `5a11724a8` festgestellt, dass keine dieser laufenden Lieferungen die vier reservierten
Dateien im ersten Abschnitt benötigt oder ändert. Die konkrete Prüfung wird bei der tatsächlichen Beanspruchung
wiederholt. Es wird keine 302-Teillieferung vorausgesetzt. Den unabhängigen Nachweis und die Zustimmung zur
Umplanung hält die Roadmap fest.

**Anschluss des vollständigen Produktpfads:**
[slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) liegt in `done/`.
566 integriert den tatsächlichen 315-Lieferstand einschließlich Replay-/READY- und Teilnehmervertrag. Die
konkreten Schreibübergaben der gemeinsamen API-, Auswertungs-, Prozess-, Writer-, Persistenz-, Kompositions-
und Prüfformenpfade einschließlich Signaturen, Strukturprüfung und Sensoren liegen vor. Der vorgezogene
Abschnitt bleibt bis zur gesamten Lieferung im eigenen Zweig. Der anschließende Bau der regulären
Prozesslesungen umfasst die vollständigen bisherigen 566-Lieferpunkte, einschließlich RelationChanged-Auslöser,
Auswertungs- und Resultatursachenvertrag, Objektbefehle und alle Produkt- und Durchstichbelege nach §2.
`ObjectProcessObjectCommands.kt` und alle übrigen geteilten Prozessdateien bleiben nach bestätigter Übergabe
bis zur tatsächlichen Integration von 566 bei 566. 302 übernimmt nach 566-Closure den integrierten Stand und
führt beide legitimen Parser-/Checker-Erweiterungen mit ihren Fällen zusammen. Die Urheberreihenfolge der
vollständigen Lieferungen 315 → 566 → 561 → 563 → 562 und die gemeinsame 317-/302-Writerbindung gelten fort.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Lesungen verlangen eine Änderung am Port
  `StandCauseStore` in `blf-api`, die slice-061 nicht gebaut hat; dann geht sie in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert): Eine Lesung des Schritts hat keinen Träger nach `SPEC-402` Nr. 7 b) und keine
  Ersatzmenge nach h); dann folgt eine Festlegung vor dem Bau.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, die E2E-Targets sind an der Closure gefahren, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Urheber über Relationspfade wachsen mit jedem gelesenen Objekt, und die Prüfung auf Vorteile weist mehr ab als
  nötig (aus slice-061 §6). — **Ausgang:** entfallen: Den Umfang der Urheber verlangt `SPEC-402` Nr. 7; die Gegenproben
  mit einer unbeteiligten Person wirken (D1 bis D8).
- Der Satz „Antrag“ aus `SPEC-402` Nr. 7 f) hatte keinen Träger, weil `REQUEST_ASSIGNMENT` keinen Handler hat. —
  **Ausgang:** eingetreten und übergeben:
  [slice-616](../open/slice-616-prozessbefehl-request-assignment-bauen.md) trägt Befehl, Prüfungen und
  Urheber; §1 und §2 sind darauf angepasst.
- Die Prüfung der Funktionstrennung gibt es noch nicht; §2 sagte die Stände, die sie liest, und den Fall W-5 trotzdem
  zu (Verifikation V-1). — **Ausgang:** eingetreten und übergeben:
  [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) trägt Prüfung,
  Urheber und Fall; §1, §2 und §3 sind darauf angepasst.
- Wirkte eine frühere Eigenschreibung nach einer Fremdänderung auf N und liest derselbe Ausdruck einen Pfad und die
  geänderte Position, nennt der gespeicherte Beleg die Wirkung auf O nicht (`SPEC-441` Nr. 4 f), Zelle H9). Die
  Instanz endet dann mit `PROVENANCE_MISSING`, sobald sie die Position liest. Auch `END_ASSIGNMENT` unterbleibt dann:
  Die Person behält die Rolle, selbst wenn der Pfad unverändert ist. — **Ausgang:** eingetreten und
  übergeben: [slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md).
- Ein Feld ohne Pfad, dessen direkte Lesung sich vor der Eigenschreibung fremd geändert hat, bleibt ungeklärt, wenn ein
  anderes Feld desselben Schritts heute keinen Wert ergibt; der Auswertungsport wertet allein ganze Schritte aus. —
  **Ausgang:** eingetreten und übergeben, ebenfalls slice-617.
- O verliert eine eigene Schreibung, wenn die Instanz auf O und N verschiedene Wege ging, auch wenn der Schritt auf
  beiden gleich wirkt. Das gilt auf `main` schon; mit den hier zugelassenen Relationspfaden wird der Kreis der
  betroffenen Definitionen größer. — **Ausgang:** eingetreten und
  übergeben: [slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md).
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`). —
  **Ausgang:** eingetreten und in diesem Slice behoben: Zwei Mutationen zu D8 blieben zuerst grün, der Fall D5a fehlte
  (§7).
- Ein früherer Schritt scheitert, eine Person beseitigt das Hindernis, und ein späterer Schritt wirkt für sie. —
  **Ausgang:** entfallen: Nach [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) gilt
  sie dadurch nicht als auslösend (Lastenheft 0.118.0). Die Prüffälle `SEC-53` (n) bis (p) trägt slice-617.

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

**Zwischenstand des vorgezogenen Paket-/Typabschnitts, 2026-12-22:** Die unabhängigen Berichte beziehen sich auf
`90f2cfd2f616fbb0509c917de03d3eea1d2e3645` im eigenen Zweig, Basis `b6c747045` auf `main` und die vier in §3
reservierten Quell-/Testdateien sowie die 54 tatsächlichen Stempel-/Messdateien.

- [Code-Review](../../../reviews/2026-12-22-slice-566-vorbau-code-review.md) und
  [Verifikation](../../../reviews/2026-12-22-slice-566-vorbau-verifikation.md) bestätigen den begrenzten Bauabschnitt
  ohne Befund. `make test` R2 ist auf beiden gepinnten JDKs grün, 21 Reader- und 26 Checker-Fälle je JDK, davon
  je sieben neue Fälle. Gesamtzahl der beiden Klassen 94 PASS, 0 FAIL, 0 ERROR, 0 Skip.
- `make process-proof-check` prüft je JDK 3531 Formen und meldet drei Formabweichungen an `RulePackageReader`
  (Klassenform sowie Memberformen von `commandStep` und `decideRule`). Target Exit 1, Make Exit 2. Die Berichte
  belegen die tatsächlichen Abweichungen für die gemeinsame spätere Sollformprüfung. Sollform, Signatur,
  Sensorbeschreibungen und Matrix bleiben bis zur regulären Dateiübergabe unverändert.
- Der vorgezogene geprüfte Abschnitt verbleibt auf seinem Zweig. Vollständige Prozesslesungen,
  RelationChanged-Auslöser, Herkunfts-/Ergebnis-/Wirkungsbindung,
  gemeinsame Writer-/API-/Persistenz-/Kompositionsnachweise, Sollform-, Gate-, Stempel-, Matrix-, Review-/
  Verifikations- und Closure-E2E-Pflichten bleiben in diesem Slice vollständig gebunden. Der Zwischenstand
  erfüllt keine Teil-Closure und setzt keines der DoD-Häkchen aus §2.

**Closure, 2026-12-23.**

- **Was hat funktioniert:** Ein Prozessschritt zählt die Urheber jedes Stands, den er über Relationspfade liest, auch
  im nicht gewählten Zweig und bei gleichem Wert. Wer den gelesenen Stand geändert hat, bekommt über den Prozess keine
  Rolle; mit einer unbeteiligten Person wirkt derselbe Ablauf.
- **Was ging anders als geplant:** Das Review fand, dass eine frühere eigene Schreibung mit dem heutigen statt dem
  damals gelesenen Pfad beurteilt wurde (F-1); das ist behoben. Die Verifikation fand Zusagen ohne Bau (V-1) und
  fehlende Fälle aus der Fitness Function von
  [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md), zuletzt den Ablauf A-2'
  (N-1). Der Code war dort richtig; den Fall trägt Zelle D5a (`7352be8c9`), unter der genauen Mutation wird allein er
  rot. slice-617 nannte seine Trägerschaft zuerst nicht (N-3); der Plan ist nachgezogen.
- **Berichte:** [Code-Review](../../../reviews/2026-12-22-slice-566-code-review.md) und
  [Verifikation](../../../reviews/2026-12-23-slice-566-verifikation.md).
- **Läufe an der Closure**, alle nach dem letzten Merge von `main` (`8531e1827`) in den Zweig:

  | Target | Commit | Exit | Umfang |
  |---|---|---|---|
  | `make test` | `75caf6c78` | 0 | |
  | `make contract-test` | `75caf6c78` | 0 | 597 Fälle |
  | `make spec-abdeckung` | `75caf6c78` | 0 | 0 Befunde |
  | `make stempel-check` | `75caf6c78` | 0 | jede Integrationseinheit gültig gestempelt |
  | `make docs-check-host` | `bc16336f8` | 0 | |
  | `make e2e-embedded` | `bc16336f8` | 0 | 232 Fälle, keiner übersprungen |
  | `make keycloak-e2e-embedded` | `bc16336f8` | 0 | 15 Fälle, keiner übersprungen |
  | `make gates` | `bc16336f8` | 0 | |

  Von `75caf6c78` bis `bc16336f8` ändern sich dieser Plan, die Matrix und Stempel samt Messdatei. Nach `bc16336f8`
  ändern sich nur Dateien, die nach `SPEC-542` Anm. 10 Nr. 6 keinen Lauf auslösen.
- **Frühere Läufe**, durch die Tabelle ersetzt:

  | Target | Commit | Exit | Umfang |
  |---|---|---|---|
  | `make e2e-embedded`, vor dem Review | `2496617aa` | 0 | |
  | `make test`, `make contract-test`, `make integration-test`, `make stempel-check`, `make spec-abdeckung` | `a5264d041` | je 0 | |
  | `make e2e-embedded`, erster Lauf | `ec02933db` | 2 | 24 von 209 Fällen rot |
  | `make e2e-embedded`, zweiter Lauf | `ec02933db` | 0 | 231 Fälle, keiner übersprungen |
  | `make keycloak-e2e-embedded`, `make gates` | `ec02933db` | je 0 | |

  `make integration-test` lief an der Closure nicht erneut: Die Stempel sind gültig. Zum roten Lauf las der Implementer
  bei allen 24 Fällen `No such image` zu d-migrate, keine andere Meldung. Die Meldungen wurden vor dem zweiten Lauf in
  den Testberichten gelesen; die Berichte sind überschrieben. Wer das Image entfernte, ist nicht bekannt. Danach wurde
  es neu geholt.
- **Steering-Loop-Eintrag, geschärfte Regel:** Die Satztabelle bestand, führte aber die Fitness Function von
  [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) nicht Zeile für Zeile mit
  ihrer Teststufe. Darum fielen W-2, W-4, W-6 und A-2' erst in der Verifikation auf. Die Satztabelle eines Bau-Slice
  umfasst jetzt jede dieser Zeilen.
  liegt in `.claude/agents/planner.md` (Absatz zur Satztabelle) · seit slice-566
- **Benannte Spec-Lücke (F-3):** `SPEC-402` Nr. 7 e) und `SPEC-457` Nr. 6 d) nannten verschiedene Regelresultate.
  Es gilt `SPEC-402`; `SPEC-457` ist auf `main` berichtigt (`79da986d6`).
- **Grenze gegenüber der Spezifikation:** Der Code folgt zu `SPEC-401` Nr. 4 a) der Fassung vor
  [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md); die neue baut
  slice-617.
- **Beobachtungs-Register:**
  [Tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-566.md),
  [DoD sagt Ungebautes zu](../observations/BEO-ALL/dod-sagt-ungebautes-zu/evidence/slice-566.md).
- **Folge-Slices:**
  [slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md)
  (`originalState`, gemeinsamer Lesestand, `SEC-53` (n) bis (p); vor dem Start zu teilen),
  [slice-616](../open/slice-616-prozessbefehl-request-assignment-bauen.md) (Antrag),
  [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) (Funktionstrennung, W-5).
- **Startbedingungen, die dieser Slice erfüllt:** Vorgänger für slice-316, slice-614, slice-630, slice-633 und
  slice-634 sowie für den gemeinsamen Teil von slice-302 und slice-317, sobald er auf `main` liegt.
- **Risiken aus §6:** Jedes trägt dort seinen Ausgang.
- **Paarungen:** Die Closure von `wave-004-kern` prüft sie und setzt den Haken.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6; `BEO-ALL/urheberregeln-oeffnen-ketten` (verkörpert seit
slice-558) gilt dem Gegenstand und ist mit
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) beantwortet.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

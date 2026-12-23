# Slice slice-556: Gleichheit pseudonymisierter Werte und Zahlzweige im Modell festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) ·
[ADR-0123](../../adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) (Accepted).

**Berührte Spec-Stellen:** `SPEC-385` Nr. 4 a) und 8 c) · `SPEC-386` Nr. 4 a) · `SPEC-388` Nr. 1 b), 7 b) und e) ·
`SPEC-235` Nr. 7 b) · `SPEC-237` Nr. 4 · `SPEC-238` Nr. 1 · `SPEC-240` Nr. 3 · `SPEC-186` Nr. 5 · `SPEC-460` Nr. 5
und 6 · `THR-028`.

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-556`

**Autor:** Claude (Planner). **Datum:** 2026-12-18.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein **Architect-Durchgang** schließt zwei Spec-Fragen aus
[slice-364](../done/slice-364-ausdruecke-und-werte-des-modells-angleichen.md) §3 und §6. Danach gleicht der
Implementer im selben Slice Code und Fälle an die Festlegung an. Die Spezifikation ist das Zielbild. Trägt ihr Wortlaut
die Zusage, folgt der Code. Ist der Wortlaut falsch oder lückenhaft, wird er korrigiert, und erst dann folgt der Code.

- **a) Gleichheit zweier pseudonymisierter Werte in der Bedingung eines Modells.**
  [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) sagt in
  „Reihenfolge, Regeln und Abfragen“ zu, dass die deklarativen Regeln ein pseudonymisiertes Attribut als Gleichheit mit
  einem anderen Wert desselben Attributs sehen. Nach Boundary (Regeln) liefert das ein reproduzierbares Ergebnis. Das
  Modell gehört nach [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) e) zum Regelkatalog
  (Verifikation von slice-364). `SPEC-238` Nr. 1 legt den Vergleich über Gleichheitsformen (`SPEC-235` Nr. 7) allein
  für Regeln und berechnete Attribute fest, `SPEC-385` schwieg dazu. Vor diesem Slice lieferte die Lesesicht der
  Policy allein die Form (`PseudonymizedValue`), und `eq` und `ne` zweier solcher Werte waren unbekannt: Ein Verbot traf
  zu, eine Erlaubnis nicht. Gebaut ist der Vergleich über `equalityForms` nach `SPEC-385` Nr. 4 a). Festzulegen sind
  der Ausgang je Stand, auf welchem Weg die Gleichheitsformen die Auswertung der Policy erreichen (Port, Sicht oder
  Vergleich im Adapter) und was `MutationConditionReader` im Änderungsvergleich daraus macht (`SPEC-386` Nr. 4 a)).
  Hat der Weg Architektur-Wirkung, entsteht eine ADR mit den Stellen in
  `Schärft:`. Ändert sie den Port, schärft sie [ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) oder löst sie
  ab.
- **b) Umwandlung `INTEGER` nach `DECIMAL` bei `if` und `coalesce`.** `SPEC-460` Nr. 5 nennt die Umwandlung
  `INTEGER` nach `DECIMAL` als die einzige selbsttätige. Nr. 6 verlangt für `if` die Argumente `BOOLEAN, T, T` und für
  `coalesce` mindestens zwei `T`. Nr. 6 sagte nicht, ob die Umwandlung dort gilt. Vor diesem Slice wiesen
  `ModelExpressionTypes` und `RuleChecker.ifType` bzw. `coalesceType` (`blf-rules`) Zweige `INTEGER` und `DECIMAL` ab
  (Lesart in slice-364 §3, Fall T2 mit `Grenze`-Satz); gebaut ist die Annahme mit Ergebnis `DECIMAL` (Z1 bis Z4).
  Festzulegen ist, ob die Umwandlung gilt und welchen Typ das Ergebnis hat. Ebenso, ob der Typ eines
  Restausdrucks im Änderungsvergleich dann statisch bleibt, wie `SPEC-386` Nr. 4 a)
  voraussetzt. Gilt die Umwandlung, folgen Regel und Modell.

**Bündelung:** Beide Fragen liegen in der Auswertung von Bedingungen, die Entscheidung und Änderungsvergleich teilen
(`ExpressionValues`). Beide entscheidet der Architect vor dem Code. Die dritte Frage aus slice-364 §6 betrifft das
fehlende Argument unter Vergleich, Logik und `containsItem` (`SPEC-460` Nr. 10 a) gegen `SPEC-385` Nr. 4). Sie trägt
[slice-375](../done/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md),
der dieselbe Lesart schon festlegt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein fehlendes Argument unter Vergleich, Logik, `containsItem`, `isNull` und `coalesce` —
  [slice-375](../done/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md)
  legt die Lesart von `SPEC-385` Nr. 4 fest.
- Keine Gleichheitsauswahl über pseudonymisierte Attribute (`SPEC-238` Nr. 3) —
  [slice-305](../done/slice-305-typisierte-gleichheitsauswahl-anbinden.md).
- Kein Schreiben der Gleichheitsformen (`SPEC-235` Nr. 7 a)) —
  [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md); dieser Slice liest sie.
- Keine weitere Verwendung pseudonymisierter Werte im Modell über `SPEC-186` Nr. 5 hinaus — die Menge ist geschlossen.
- Kein Vergleich pseudonymisierter Werte in Regeln und berechneten Attributen (`SPEC-238` Nr. 1) — die Festlegung
  betrifft allein Bedingungen eines Berechtigungsmodells; ob die Engine gegen die Gleichheitsformen statt gegen die Form
  im Objektzustand vergleicht, prüft dieser Slice nicht (akzeptiertes Negativ: eine Regel liest ein pseudonymisiertes
  Attribut nur an `resource` ohne Pfad, beide Werte stammen damit aus demselben Objekt).
  **Berichtigung 2026-12-22:** Das ist der Stand des Codes, nicht die Regel. `SPEC-238` Nr. 1 lässt `exists`, `isNull`
  und `eq`/`ne` desselben Attributs auch über Relationspfade zu und verlangt den Vergleich über die Gleichheitsformen.
  Die Abweisung unzulässiger Formen trägt
  [slice-614](../in-progress/slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md),
  Pfade und Vergleich trägt
  [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md).
- Kein `in` und kein `containsItem` in Regeln, kein `in` im Modell — `SPEC-460` Nr. 5 nennt beide in der Menge der
  Argumente mit gemeinsamem Typ; der Bestand führt sie dort nicht (`RuleChecker.callType`, Modell nach
  `docs/user/autorisierung-einrichten.md` „Bedingung“), und das bleibt unverändert. Im Modell mischt `containsItem`
  Zahlen. Die Sammlungsausdrücke der Regeln bindet
  [slice-308](../done/slice-308-sammlungs-regelausdruecke-anbinden.md) an; für sie gilt dann die Umwandlung nach
  `SPEC-460` Nr. 5.
- Keine Änderung am Lastenheft — beide Fragen sind technische Festlegungen. Verlangt die Antwort zu a) eine andere
  Zusage als [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  greift die Rückführung in §4.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Festlegung: a) in `SPEC-385` Nr. 4 a), `SPEC-386` Nr. 4 a) und `SPEC-388` Nr. 7 b) mit `PDS-CT-06`, die Menge
      der Nutzer der Gleichheitsformen in `SPEC-235` Nr. 7 b), `SPEC-237` Nr. 4, `SPEC-238` Nr. 1 und `SPEC-240` Nr. 3
      nachgezogen; b) in `SPEC-460` Nr. 5; je eine Zeile der Historie. Architektur-Wirkung von a):
      [ADR-0123](../../adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) (Accepted,
      `Schärft:` mit den Stellen); der Code zu a) beginnt erst, wenn der Operator sie angenommen hat (§4).
- [x] Gleichheit im Modell: `PolicyReadView.equalityForms` nach `SPEC-388` Nr. 7 b) in jeder Umsetzung der Lesesicht,
      `PDS-CT-06` im Testkit; `eq` und `ne` zweier pseudonymisierter Werte desselben Attributs ergeben in
      `checkCandidate`, in der Entscheidung und im Änderungsvergleich je Zelle P1 bis P7 die Erwartung aus §3, mit
      `ALLOW`- und `DENY`-Fall zu
      [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute).
      Weder Form noch Gleichheitsform erreicht Entscheidung, Erklärung oder Fehlermeldung; im Restausdruck zählt ein
      pseudonymisierter Wert nach `SPEC-386` Nr. 4 a). Jedes Glied der neuen Bedingung ist einzeln mutiert (Spalte
      Mutation in §3), in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [x] Zahlzweige: `if` und `coalesce` nehmen `INTEGER` und `DECIMAL` gemischt an und ergeben `DECIMAL`, in
      `ModelExpressionTypes`, `RuleChecker` und in der Auswertung (`ExpressionValues`, `Evaluator`), mit Fall je Zelle
      Z1 bis Z4 in Regel und Modell, zu [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).
      Der `Grenze`-Satz an T2 in `ModelExpressionTypesTest` entfällt; T2 erwartet die Annahme und nennt `SPEC-460`
      Nr. 5.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
- [x] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8). Den Spec-Commit prüft ein
      unabhängiger Nachreview.
- [x] Doku-Update: `docs/user/autorisierung-einrichten.md`, Abschnitt „Bedingung“. Statt „Ein solcher Vergleich ist
      unbekannt: Ein Verbot trifft zu, eine Erlaubnis nicht.“ steht: Gleich sind zwei gespeicherte Werte mit demselben
      Klartext, auch nach einem Wechsel des Schlüssels; unbekannt ist der Vergleich bei einem vorgeschlagenen Wert, nach
      der Vernichtung des gemeinsamen Schlüssels und bei Werten verschiedener Art. „`if` mit zwei Zweigen desselben
      Typs“ nennt, dass `INTEGER` und `DECIMAL` sich in `if` und `coalesce` mischen und `DECIMAL` ergeben.
- [x] Doku-Update: `docs/user/eigenen-adapter-schreiben.md`, Abschnitt „Die Lesesicht der Policy“, nennt
      `equalityForms` als Pflichtoperation mit ihren Randformen und `PDS-CT-06`, und dass der Adapter nicht nach
      vernichteten Schlüsseln filtert; dazu `afterEqualityForms` der vorgesehenen Änderung für eigene Anwendungsfälle
      ([LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)).
- [x] Signaturstand: `make port-signaturen-schreiben` nach der Port-Änderung, `make port-signaturen-check` grün.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-385`, `SPEC-460`, Historie) | update | Festlegung a) und b) |
| `docs/plan/adr/0123-…`, `docs/plan/adr/README.md` | create, update | Weg der Gleichheitsformen zur Policy: [ADR-0123](../../adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) Accepted |
| `blf/core/blf-policy/src/main/` (`ExpressionValues`, `ModelEvaluation`, `ModelCaseState`, `MutationCondition`, `ModelExpressionTypes`) | update | Vergleich zweier pseudonymisierter Werte nach `SPEC-385` Nr. 4 a) und `SPEC-386` Nr. 4 a); Prüffall mit Textgleichheit; Typ und Wert von `if` und `coalesce` |
| `blf/core/blf-rules/src/main/kotlin/…/rules/RuleChecker.kt`, `blf/core/blf-engine/src/main/kotlin/…/engine/Evaluator.kt` | update | `ifType`, `coalesceType`; gewählter `INTEGER`-Wert als `DECIMAL`; `checkTyped` liefert mit dem Graphen die Aufrufe `if` und `coalesce` vom Typ `DECIMAL` (`CheckedPackage`) |
| `blf/domain/blf-model/src/main/kotlin/…/model/DecimalChoices.kt` | create | gemeinsame Regel der Zahlzweige für Regel und Modell: Ergebnistyp gemischter Zahlen, Menge der Aufrufe nach Identität, Umwandlung des gewählten Werts |
| Weg der Menge zur Auswertung: `RuleStands` (`LoadedStand.decimalChoices`), `ProcessStepEvaluation`, `RecalculationPreparation`, `RuleGraphCalculationPreview` (`blf-engine`); `ModelPackageReader`, `ModelEvaluation` (`ModelRule.decimalChoices`), `MutationCondition`, `MutationModelComparison`, `ModelRightsChangeGuard` (`blf-policy`) | update | Die Auswertung kennt keine Typen; ein fehlendes Argument `DECIMAL` von `coalesce` zeigt seinen Typ nicht am Wert. Die Typprüfung sammelt die Aufrufe vom Typ `DECIMAL`, der geladene Stand bzw. die Regel des Modells trägt sie zu jeder Auswertung derselben Ausdrücke |
| `blf/ports/blf-api/src/main/kotlin/…/api/PolicyData.kt` | update | `PolicyReadView.equalityForms` (`EqualityForm` liegt schon in `blf-api`) |
| `blf/ports/blf-api/src/main/kotlin/…/api/PlannedChange.kt` | update | `PlannedObjectChange.afterEqualityForms`, `SPEC-388` Nr. 1 b) |
| Erzeuger von `PlannedObjectChange` in Hauptquellen (`git grep "PlannedObjectChange("`): `EngineObjectWriter`, `ObjectComponent` (Schreibweg der Engine pseudonymisiert nicht und weist neue pseudonymisierte Werte mit `PSEUDONYMIZATION_UNAVAILABLE` ab, `SPEC-235` Nr. 4: leere Abbildung); `ObjectWriteBack`, `RecalculationRightCheck` (berechnete Werte, nie pseudonymisiert: leere Abbildung); Testkit `RightsChangeGuardContract`, `CalculatedValuePreviewContract` | update | `SPEC-388` Nr. 1 b): Feld ohne Standardwert, jeder Erzeuger nennt es |
| Erzeuger in Testquellen: `MutationReadViewTest`, `ObjectMutationCommandRightsTest`, `ObjectMutationRightsTest`, `RuleGraphCalculationPreviewTest` (`blf-engine`); `ChangeEvaluationGuardTest`, `ChangeKindGuardTest`, `GuardFixture`, `MutationModelComparisonTest`, `OwnAdvantageCommandTest`, `OwnAdvantageSourcesTest`, `RightsChangeGuardTest` (`blf-policy`); `RecalculationBlockBaselineTest` (`blf-testing`); `MutationGuardTest`, `MutationParticipantTest` (`open-iam-identity`) | update | dieselbe Ursache |
| Umsetzungen der Lesesicht in Hauptquellen: `PostgresPolicyDataSource` (gespeicherte Formen, ohne Filter), `MutationReadView` (Vorherbild aus der Sicht, Nachherbild aus `afterEqualityForms`, leere Liste für entfernte), `ModelCaseState` (Prüffall), `MemoryPolicyData` (Testkit), `BlfObjectPolicyData`, `NoPolicyData` (Referenzanwendung) | update | dieselbe Ursache, `SPEC-388` Nr. 7 b) |
| Umsetzungen der Lesesicht in Test- und Beispielquellen (`git grep "override fun relations("`): `PolicyDatenSicht` (Integration Postgres), `MutationReadViewTest`, `RuleGraphCalculationPreviewTest`, `DecisionFixture`, `GrantPolicyTest`, `GuardFixture`, `ModelPathTest`, `MutationModelComparisonTest`, `SecurityTest`, `blf-testing/verbraucher` `BeispielPolicy` | update | dieselbe Ursache; Doubles ohne pseudonymisierte Werte liefern die leere Liste |
| `blf/core/blf-security/src/main/` (neuer Dekorator um `PolicyDataSource`, Aufruf von `keys` über das Paket `frist`), Komposition (`Basiskomposition`, `BlfModelComposition`), `PolicyQuellen` (Referenzanwendung: die drei Quellen der Basiskomposition im Dekorator) | create, update | `SPEC-388` Nr. 7 b): Formen eines Schlüssels mit `destroyedAt` ab der Vernichtung weglassen; Restfrist; Ausfall `POLICY_UNAVAILABLE`; erhält `BudgetedPolicyReadView` (Nr. 7 e)); gehört zu `ARC-061` (`ARCH-NEG-11`) |
| `tools/repo/ports/signaturstand.txt` | update | `make port-signaturen-schreiben` |
| `docs/user/eigenen-adapter-schreiben.md` | update | Doku-DoD |
| `blf/testing/blf-testing/src/main/kotlin/…/PolicyDataSourceContract.kt` | update | `PDS-CT-06` mit allen Randformen |
| `blf/core/blf-policy/src/test/` (`ModelExpressionTypesTest`, `ModelExpressionValuesTest`, `MutationConditionReaderTest`, `MutationConditionMatrixTest` mit leerer Menge), `ModelDecisionTest`, `RuleCheckerTest` (`blf-rules`), `NumberBranchEvaluationTest` und `NumberBranchRecalculationTest` (`blf-engine`, neu), `RecalculationFixture` mit dem Typ `zaehler`, `RuleGraphCalculationPreviewTest` mit `best`, `ProcessStepEvaluationTest` (`blf-testing`) | update, create | Fall je Zelle der Matrix |
| `docs/user/autorisierung-einrichten.md` | update | Satz zum Vergleich pseudonymisierter Werte, `if` und `coalesce` |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix und Stempel aus den Läufen |
| `blf/core/blf-policy/src/main/kotlin/…/policy/PseudonymEquality.kt` | create | Vergleich zweier Werte über ihre Gleichheitsformen nach `SPEC-385` Nr. 4 a), gemeinsam für Entscheidung und Vergleich vorher und nachher; `PseudonymSource` (gespeichert oder nachher ohne Formen) |
| `ModelRightsChangeGuard` (`blf-policy`) | update | Vorfilter über `subject.*` liest pseudonymisierte Werte ohne Herkunft: unbekannt |
| `PostgresRegisteredObjectStore` (`blf-persistence-postgresql`) | update | Formen-Tabelle des Typs je `DETERMINISTIC`-Attribut lesen, aufsteigend nach `key_id` |
| Vertragstypen mit rückführbarem Attribut `token`: `DdlFixtureQuellen` (Test), `PolicyDatenTestTypes` (Referenzanwendung), DDL-Fixture `policydaten` (`make integration-ddl-schreiben-blf-persistence-postgresql`) | update | `PDS-CT-06` braucht einen rückführbar pseudonymisierten Wert im Vertragstyp |
| Testkit: `PolicyDefect` (`VIEW_FORMS_IGNORE_TENANT`, `VIEW_FORMS_UNSORTED`), `PolicyViolationTest`, `ContractGateTest` | update | Jeder neue Defekt fällt genau in `PDS-CT-06`; die Kennung `policy-data-source` führt sechs Fälle |
| `DecisionFixture.WithForms`, `GuardWorld.forms`/`formsFailure` (Test, `blf-policy`) | update | Gleichheitsformen und Ausfall der Sicht je Fall |
| `PseudonymEqualityDecisionTest`, `PseudonymOwnAdvantageTest` (`blf-policy`), `ReadableEqualityFormsTest` (`blf-security`), `PolicyQuellenTest` (Referenzanwendung) | create | Fälle zu P1 bis P7w und `SEC-530` |

**Zustandsraum.** „Erlaubnis“ und „Verbot“ meinen eine Regel, deren Bedingung allein der Vergleich ist; „unbekannt“
heißt: Erlaubnis `DENY`, Verbot trifft zu (`DENY`), nie `FAILED`.

| Zelle | Stand | Stelle | Erwartung | Mutation |
|---|---|---|---|---|
| P1 | zwei `D1`-Werte mit gemeinsamer Gleichheitsform: (i) gleiche Form im Objektzustand, (ii) Formen im Objektzustand unter verschiedenen Schlüsseln, gemeinsame unter dem früheren | `SPEC-385` Nr. 4 a), `SPEC-388` Nr. 7 b) | `eq` wahr, `ne` falsch: Erlaubnis mit `eq` `ALLOW`, mit `ne` `DENY`; Verbot mit `eq` `DENY` | Vergleich der Form im Objektzustand statt der Gleichheitsformen: (ii) wird unbekannt bzw. ungleich, Fall rot |
| P2 | zwei `D1`-Werte, unter einem gemeinsamen Schlüssel verschiedene Gleichheitsformen | ebenda | `eq` falsch, `ne` wahr: Erlaubnis mit `eq` `DENY`, mit `ne` `ALLOW` | „gemeinsamer Schlüssel“ als „gleiche `keyId` irgendwo“ ohne Formvergleich bzw. `ne` als `not eq` über unbekannt: Fall rot |
| P3 | zwei `D1`-Werte ohne gemeinsamen Schlüssel (disjunkte Schlüssel); `D1` neben `T1`; ein Wert ohne Form (Klartext aus dem Bestand) | `SPEC-385` Nr. 4 a), `SPEC-388` Nr. 7 b), `SPEC-240` Nr. 3 | unbekannt unter `eq` und `ne`; kein `EVALUATION_ERROR`, kein `POLICY_UNAVAILABLE` | ungleich statt unbekannt: Verbot mit `ne` greift nicht mehr bzw. Erlaubnis mit `ne` `ALLOW`, Fall rot; Ausnahme statt unbekannt: `FAILED`, Fall rot |
| P3v | zwei `D1`-Werte, deren einzige gemeinsame Form unter einem Schlüssel liegt, den `keys` mit `destroyedAt` nennt, die Vernichtung noch nicht erfasst und `PURGE_KEY_FORMS` nicht gelaufen; dazu derselbe Fall mit einem Fehler von `keys` | `SPEC-388` Nr. 7 b), `SPEC-240` Nr. 3, `SPEC-235` Nr. 7 d) | unbekannt unter `eq` und `ne` ab der Vernichtung, wie P3; der Dekorator nennt die Form nicht. `keys` wirft, blockiert über die Restfrist oder liefert nichts: Entscheidung und Abfrage `POLICY_UNAVAILABLE`, Vergleich vorher und nachher weist mit `POLICY_UNAVAILABLE` ab, nie `ACCESS_DENIED` oder `ALLOW`; danach erreichbar: nächste Sicht liest neu (`SEC-530` (d)) | Formen eines vernichteten Schlüssels zählen (Filter am erfassten Stand oder kein Dekorator): `eq` wahr, Erlaubnis `ALLOW`, Fall rot; Ausfall als leere Liste: unbekannt, Verbot `DENY` statt `POLICY_UNAVAILABLE`, Fall rot; Aufruf ohne Frist: Entscheidung blockiert, Fall rot; Ausfall gehalten: Aufruf danach rot |
| P4 | zwei `T1`-Werte, gleiche und verschiedene Form | `SPEC-385` Nr. 4 a), `SPEC-237` Nr. 4 | gleiche Form: `eq` wahr; verschiedene: `eq` falsch, `ne` wahr; nie unbekannt | `T1` über `equalityForms` (leer): unbekannt, Fall rot |
| P5 | ein Wert fehlt (Attribut nicht gesetzt); ein Wert unbestimmt | `SPEC-385` Nr. 4 | fehlend: unbekannt. Unbestimmt ist nicht erreichbar: Pseudonymisiert sind nur nicht berechnete Attribute (`SPEC-235` Nr. 1), kein Fall | fehlender Wert als ungleich: Fall rot |
| P6 | `subject.*` gegen `resource.*` (Ressource vom Typ `identity`) und `resource.*` gegen `target.*` desselben Attributs; gleiche `attributeId` an verschiedenen Typen; `proposed` gegen gespeicherten Wert bei `NEW` | `SPEC-186` Nr. 5, `SPEC-385` Nr. 8 c) | Quellen wie P1/P2 entschieden; verschiedene Typen: `RULE_PACKAGE_REJECTED` am Knoten des `attr` (`SPEC-387` Nr. 9 b) (1)); `proposed`: unbekannt, keine Anfrage trägt Form (`POL-CT-19` unverändert) | Vergleich mit dem vorgeschlagenen Wert über Formen: Erlaubnis `ALLOW`, Fall rot |
| P7 | P1 bis P4 im Änderungsvergleich: (i) beide Seiten bestimmt, nachher mit dem neu gesetzten Wert; (ii) pseudonymisierter Wert neben offenem Teil (`subject.*` geändert nach `SPEC-386` Nr. 4 b)); (iii) vorher und nachher offen mit gleichem Klartext unter verschiedenen Schlüsseln | `SPEC-386` Nr. 4 a) | (i) wie P1 bis P4 mit den Formen der Mutation: eine Änderung, nach der `eq` für `i` wahr wird, ist `OWN_ADVANTAGE_REJECTED`, dieselbe für eine andere Person gelingt; (ii) offen, Erlaubnis möglich: eigener Vorteil abgewiesen; (iii) Restausdrücke gleich, kein Vorteil | (ii) unbekannt statt offen: Vorteil übersehen, Fall rot; (iii) Gleichheit der Form statt nach `SPEC-385` Nr. 4 a): Vorteil gemeldet, Fall rot; (i) nachher ohne die Formen der Mutation: unbekannt, Vorteil übersehen, Fall rot |
| P7w | Änderung wie P7v, `after` trägt die neue Form, `afterEqualityForms` nennt das Attribut nicht | `SPEC-388` Nr. 1 b), `SPEC-386` Nr. 4 a) | Nachherbild leere Liste, Vergleich nachher offen: `OWN_ADVANTAGE_REJECTED`; dieselbe Änderung, die keine Regel für `i` liest, gelingt | Nachherbild nennt die Formen der Lesesicht (vorheriger Wert X): `eq` falsch, Vorteil übersehen, Fall rot; fehlende Formen als unbekannt statt offen: Erlaubnis nicht möglich, Vorteil übersehen, Fall rot |
| P7v | Änderung eines gespeicherten `D1`-Werts X auf den Klartext Y der eigenen Identität, Bedingung `eq(resource.a, subject.a)`; gespeicherte Formen von X unter K1, Y der Identität unter K1, neue Form unter K2 mit Gleichheitsformen unter K1 und K2 in `afterEqualityForms`; dazu ein Attribut, das die Änderung entfernt | `SPEC-388` Nr. 1 b), `SPEC-386` Nr. 4 a) | `OWN_ADVANTAGE_REJECTED` (`SEC-530` (b)); dieselbe Änderung zu Gunsten einer anderen Person gelingt; entferntes Attribut: nachher leere Liste, unbekannt | Nachherbild reicht `equalityForms` an die Quelle durch (`by source`): Formen von X, `eq` falsch, Vorteil übersehen, Fall rot; Formen nicht in `afterEqualityForms`: unbekannt, Erlaubnis nicht möglich, Vorteil übersehen, Fall rot |
| Z1 | `if(BOOLEAN, INTEGER, DECIMAL)` und `if(BOOLEAN, DECIMAL, INTEGER)` in Regel und Modell | `SPEC-460` Nr. 5, 6 | angenommen, Typ `DECIMAL`; der gewählte `INTEGER`-Zweig ergibt `DECIMAL` desselben Zahlenwerts. `if(BOOLEAN, INTEGER, TEXT)` bleibt abgewiesen, Pfad am Knoten | Prüfung zurück auf Typgleichheit: Annahme rot; Ergebnistyp des ersten Zweigs: Typ `INTEGER`, Fall rot |
| Z2 | `coalesce(INTEGER, DECIMAL)`, `coalesce(DECIMAL, INTEGER, INTEGER)` | ebenda | angenommen, Typ `DECIMAL`, geliefert das erste nicht fehlende Argument als `DECIMAL`; `coalesce(INTEGER, TEXT)` abgewiesen | `types.first()` als Ergebnistyp: Typ `INTEGER` beim ersten Fall, rot |
| Z3 | Ergebnis von Z1 und Z2 unter `eq` mit `INTEGER` und `DECIMAL`, unter `lt`, in `add` | ebenda, Nr. 7 | `eq` vergleicht den Zahlenwert (`1` gleicht `1.0`), `lt` ordnet, `add` ergibt `DECIMAL` | `add` mit `INTEGER`-Ergebnis: Typ rot |
| P3m | Sicht mit `scope = INSTALLATION` über einer Quelle, die entgegen `SPEC-388` Nr. 7 d) für ein Objekt Gleichheitsformen nennt; mit und ohne Schlüssel-Provider | `SPEC-388` Nr. 7 b) | `equalityForms` liefert die leere Liste, `keys` wird nicht gerufen (Zahl der Aufrufe 0); ohne Provider ebenso leere Liste, kein `POLICY_UNAVAILABLE`. Code: `ReadableEqualityForms.Readable.filter` liefert ohne Mandant mit `tenantId ?: return emptyList()` die leere Liste; das KDoc nennt sie | Durchreichen der Quelle (`return forms`): Liste nicht leer, Fall rot; `keys` unter `INSTALLATION` gelesen: Zahl der Aufrufe 1, Fall rot |
| P3r | Quelle ohne `BudgetedPolicyReadView` (etwa `MemoryPolicyData`) im Dekorator mit Provider; Entscheidung über `withinPolicyBudget` mit steuerbarer `nanoTime`, Restfrist beim Aufruf von `keys` kleiner als `POLICY_MAX_DURATION`; dazu derselbe Abruf außerhalb von `withinPolicyBudget` | `SPEC-388` Nr. 7 b) und e) | Die Sicht des Dekorators ist `BudgetedPolicyReadView`, auch über dieser Quelle; `keys` erhält die Restfrist der Entscheidung, nicht `POLICY_MAX_DURATION`; die Arbeit in `withinPolicyBudget` läuft unverändert mit demselben Ergebnis wie ohne Dekorator; außerhalb gilt `POLICY_MAX_DURATION` ab dem Aufruf. Code: `ReadableEqualityForms.view` liefert stets eine budgetierte Sicht; über einer Quelle ohne Budget führt ihr `withinPolicyBudget` allein `forms.within(timeoutMillis) { … }` aus | eigene unbudgetierte Sicht für die Quelle ohne Budget: Sicht nicht budgetiert, Frist von `keys` `POLICY_MAX_DURATION`, Fall rot; `withinPolicyBudget` ohne gesetzte Restfrist: Frist voll, Fall rot; `work` nicht ausgeführt oder zweimal: Ergebnis bzw. Zahl der Aufrufe rot |
| P7t | Bedingung `eq(resource.a, subject.a)` einer Erlaubnis, `a` ist `TOKENIZED`; die Änderung setzt `resource.a` von der Form X auf (i) die `T1`-Form der eigenen Identität, (ii) eine andere `T1`-Form; `afterEqualityForms` nennt `a` nicht | `SPEC-386` Nr. 4 a), `SPEC-388` Nr. 1 b), `SPEC-237` Nr. 4 | Kein offener Vergleich: (i) `eq` nachher bestimmt wahr, Erlaubnis nachher sicher und vorher nicht, `OWN_ADVANTAGE_REJECTED`; (ii) `eq` nachher bestimmt falsch, kein Vorteil, die Änderung gelingt. Code folgt (`MutationModelComparison.pending` hält allein `D1.` offen, `PseudonymEquality` vergleicht `T1` nach Form); neuer Fall | `D1.`-Glied in `pending` entfernt (auch `T1` offen): (ii) abgewiesen, Fall rot; `T1` nachher nicht nach Form verglichen (unbekannt): (i) Erlaubnis nicht möglich, Vorteil übersehen, Fall rot |
| P7n | Änderung setzt einen `D1`-Wert, `afterEqualityForms` nennt das Attribut nicht, das Nachherbild nennt für ihn die leere Liste; daneben ein Attribut, das `after` nicht mehr trägt | `SPEC-388` Nr. 1 b), `SPEC-386` Nr. 4 a) | Die leere Liste entscheidet nicht: Vergleich nachher offen, Änderung zu eigenen Gunsten `OWN_ADVANTAGE_REJECTED`; entferntes Attribut fehlender Wert, unbekannt. Code folgt bereits (`MutationModelComparison.pending`, `MutationReadView`); Fälle wie P7w und P7v, kein neuer Code | Vergleich liest die leere Liste des Nachherbilds (`pending` stets falsch): unbekannt, Erlaubnis nachher nicht möglich, Vorteil übersehen, Fall rot; entferntes Attribut als offen: Vorteil gemeldet, wo keiner ist, Fall rot |
| Z4 | Z1 als Restausdruck im Änderungsvergleich: Bedingung offen; Bedingung bestimmt, vorher `INTEGER`-Zweig `1`, nachher `DECIMAL`-Zweig `1.0` | `SPEC-386` Nr. 4 a) | offen: Restausdruck behält `if` mit seinen Argumenten; bestimmt: beide Werte `DECIMAL` 1, gleich, kein Vorteil | Typ des gewählten Zweigs statt des Knotens: `INTEGER` 1 gegen `DECIMAL` 1, Vorteil gemeldet, rot |

**Fälle zu P1 bis P7w:**

| Zelle | Fälle |
|---|---|
| P1, P2, P3, P4, P5 | `PseudonymEqualityDecisionTest` je Zelle (Erlaubnis und Verbot mit `eq` und `ne`); `MutationConditionReaderTest` „bestimmte pseudonymisierte Werte vergleicht der Leser nach ihren Formen“ und „pseudonymisierter Wert ist im Vergleich vorhanden und ohne Herkunft unbekannt“; Prüffall: `ModelExpressionValuesTest` „pseudonymisierter Wert ist vorhanden und im Pruefall nach Textform gleich“ und „Pruefall liest einen pseudonymisierten Wert als Form“ |
| P3v | `ReadableEqualityFormsTest` (Filter je Randform der Lesbarkeit: Zweck, `destroyedAt`, nicht in `keys`, lesbar mit `retiredAt`, `revokedAt`, `compromisedFrom`; „Gleichheit ueber einen Schluesselwechsel bleibt mit lesbarem frueheren Schluessel“; `keys` wirft, läuft ab, liefert keine Liste; Ausfall nicht gehalten, Restfrist, ohne Provider; „Restfrist endet mit der Entscheidung und folgt der kuerzeren Frist“ und „Error aus keys bleibt ein Error“ zu N-3 der Nachschau); `PolicyQuellenTest` je Quelle der Basiskomposition (Autorisierung, Vergleich vorher und nachher, Vorschau); `PseudonymEqualityDecisionTest` „P3v Ausfall der Gleichheitsformen ist POLICY_UNAVAILABLE“; `PseudonymOwnAdvantageTest` „P3v Ausfall der Gleichheitsformen weist den Vergleich ab“ (`SEC-530` (d)) |
| P3m | `ReadableEqualityFormsTest` „Sicht ohne Mandant nennt keine Gleichheitsformen“ (neu) mit einer Quelle, die unter `INSTALLATION` Formen nennt, mit und ohne Provider |
| P3r | `ReadableEqualityFormsTest` „Restfrist gilt auch ueber einer Quelle ohne Budget“ (neu) |
| P7t | `PseudonymOwnAdvantageTest` „P7t gesetzter rueckfuehrbarer Wert ist nachher ueber seine Form bestimmt“ (neu), beide Stände |
| P7n | wie P7w und P7v; `PseudonymOwnAdvantageTest` „P7n entfernter Wert ist fehlend und nicht offen“ (neu) |
| P6 | `PseudonymEqualityDecisionTest` „P6 vorgeschlagener Wert ist unbekannt“ (`SEC-530` (a)), „P6 Ressource gegen Ziel desselben Attributs“, „P6 gleiches Attribut an verschiedenen Typen wird abgewiesen“ |
| P7 | `PseudonymOwnAdvantageTest` „P7 eigener Wert neben offenem Teil vergleicht den Restausdruck“ (`SEC-530` (c)); `MutationConditionReaderTest` „pseudonymisierter Wert neben offenem Teil bleibt im Restausdruck“ |
| P7v | `PseudonymOwnAdvantageTest` „P7v Wert zu eigenen Gunsten mit Formen der Mutation wird abgewiesen“ (`SEC-530` (b)); `MutationReadViewTest` „Nachherbild nennt die Gleichheitsformen der Mutation“ (auch entferntes Attribut) |
| P7w | `PseudonymOwnAdvantageTest` „P7w fehlende Formen der Mutation machen den Vergleich offen“; `MutationConditionReaderTest` „fehlende Formen nachher machen den Vergleich offen“; `MutationReadViewTest` wie P7v |
| `PDS-CT-06` | `PolicyDataSourceContract` gegen `MemoryPolicyData` (`make test`) und `PostgresPolicyDataSource` (`make integration-test-blf-persistence-postgresql`) |

**Mutationsproben zu a)** im Wegwerfbaum aus `git archive` von `6c7258f6c`, je Probe allein die Testklassen der Zelle,
jede einzeln zurückgenommen, alle rot: Form im Objektzustand statt Gleichheitsform (P1), gemeinsamer Schlüssel ohne
Formvergleich (P2), ungleich und Ausnahme statt unbekannt (P3), `T1` über die Gleichheitsformen (P4), fehlender Wert
als ungleich (P5), vorgeschlagener Wert über die Textform, `target.*` ohne Formen, gleiche `attributeId` an
verschiedenen Typen angenommen (P6), Prüffall ohne Textgleichheit, Ausfall als leere Liste in der Entscheidung, im
Dekorator und im Wächter, Formen vernichteter Schlüssel gezählt, Ausfall gehalten, `keys` ohne Frist, ohne Restfrist
und auf dem Thread des Aufrufs, Budget der Sicht verloren (P3v, `SEC-530` (d)), Restausdruck unbekannt statt offen und
nach Form statt nach `SPEC-385` Nr. 4 a) (P7), Nachherbild ohne die Formen der Mutation und durch die Quelle (P7v),
kein offener Vergleich ohne Formen, unbekannt statt offen und Nachherbild mit den Formen der Quelle (P7w).

**Mutationsproben nach Review und Verifikation** im Wegwerfbaum aus `git archive` von `5119253b1`, Ausgangslauf grün,
je Probe `ReadableEqualityFormsTest` bzw. `PolicyQuellenTest`, alle rot: frühere Schlüssel mit `retiredAt`,
`revokedAt` und `compromisedFrom` zusammen und je einzeln nicht lesbar (M2 der Verifikation), Zweck ignoriert,
vernichteter Schlüssel lesbar, ein Schlüssel, den `keys` nicht nennt, lesbar, keine Liste als leere Liste (M6),
Autorisierung, Vergleich vorher und nachher und Vorschau je ohne Dekorator, ruhende Beziehungen vom Aufrufer.

**Mutationsproben zu P3m, P3r und P7n** im Wegwerfbaum aus `git archive` von `2c37bcf28`, Ausgangslauf grün, rot:
Quelle unter `INSTALLATION` durchgereicht und `keys` unter `INSTALLATION` gelesen („Sicht ohne Mandant nennt keine
Gleichheitsformen“); Sicht über einer Quelle ohne Budget nicht budgetiert, Restfrist dort nicht gesetzt, Arbeit nicht
oder zweimal ausgeführt („Restfrist gilt auch ueber einer Quelle ohne Budget“); `pending` stets falsch („P7w fehlende
Formen der Mutation machen den Vergleich offen“). „Entferntes Attribut als offen“ in `pending`
blieb grün und ist gleichwertig: Der Leser fragt die Herkunft nur, wenn beide Werte `PseudonymizedValue` sind, ein
entfernter Wert erreicht `pending` nie. Dieselbe Mutation im Leser (`eq` mit fehlendem und pseudonymisiertem Wert als
Restausdruck) ist rot („P7n entfernter Wert ist fehlend und nicht offen“).

**Mutationsproben zu P7t** im Wegwerfbaum aus `git archive` von `b3a3a599a`, Ausgangslauf grün, beide rot in „P7t
gesetzter rueckfuehrbarer Wert ist nachher ueber seine Form bestimmt“: `D1.`-Glied in `pending` entfernt, Stand (ii)
abgewiesen; `T1` neben `T1` in `PseudonymEquality` unbekannt statt nach Form verglichen, Stand (i) zugelassen.

**Mutationsproben zu N-3 der Nachschau** im Wegwerfbaum aus `git archive` von `af3688408`, Ausgangslauf grün, je Probe
`make test`, alle rot in `ReadableEqualityFormsTest`: Frist nach `withinPolicyBudget` nicht zurückgesetzt und
geschachtelte Frist ohne Minimum („Restfrist endet mit der Entscheidung und folgt der kuerzeren Frist“); `Error` aus
`keys` als keine Liste (`POLICY_UNAVAILABLE`) behandelt („Error aus keys bleibt ein Error“).

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `ModelExpressionValuesTest` „pseudonymisierter Wert ist vorhanden und sein Vergleich unbekannt“ | `ModelExpressionValuesTest` „pseudonymisierter Wert ist vorhanden und im Pruefall nach Textform gleich“ | `PseudonymEqualityDecisionTest` „P3 ohne gemeinsamen Schluessel und ohne Form ist unbekannt“ |
| `MutationConditionReaderTest` „pseudonymisierter Wert ist im Vergleich vorhanden und unbekannt“ | `MutationConditionReaderTest` „pseudonymisierter Wert ist im Vergleich vorhanden und ohne Herkunft unbekannt“ | `MutationConditionReaderTest` „fehlende Formen nachher machen den Vergleich offen“ · `MutationConditionReaderTest` „pseudonymisierter Wert neben offenem Teil bleibt im Restausdruck“ |

**Fälle zu Z1 bis Z4:**

| Zelle | Regel | Modell |
|---|---|---|
| Z1 | `RuleCheckerTest` „if und coalesce mischen INTEGER und DECIMAL zum Typ DECIMAL“; `NumberBranchEvaluationTest` „gewaehlter INTEGER-Wert von if und coalesce ist DECIMAL“ | `ModelExpressionTypesTest` „if verlangt boolesche Bedingung und Zweige desselben Typs“ (T2); `ModelExpressionValuesTest` „gewaehlter INTEGER-Wert von if und coalesce ist DECIMAL“; `ModelDecisionTest` „gewaehlter INTEGER-Wert in der Bedingung des Ziels ist DECIMAL“ |
| Z2 | dieselben zwei Fälle; `NumberBranchRecalculationTest` „die Neuberechnung rechnet mit dem gewaehlten INTEGER-Wert als DECIMAL“ (auch Z3); `RuleGraphCalculationPreviewTest` „die Vorschau nennt den gewaehlten INTEGER-Wert als DECIMAL“ | `ModelExpressionTypesTest` „coalesce und Rechnung mischen INTEGER und DECIMAL“; `ModelExpressionValuesTest` wie Z1 |
| Z3 | `RuleCheckerTest` wie Z1 (`add`, `eq`, `lt`); `NumberBranchEvaluationTest` „add ueber den gewaehlten Wert rechnet in DECIMAL“; `ProcessStepEvaluationTest` „Regel des Schritts rechnet mit dem gewaehlten INTEGER-Wert als DECIMAL“ | `ModelExpressionTypesTest` wie Z2; `ModelExpressionValuesTest` wie Z1; `MutationConditionReaderTest` „Verbot ueber subject rechnet mit dem gewaehlten INTEGER-Wert als DECIMAL“ |
| Z4 | — (kein Änderungsvergleich in Regeln) | `MutationConditionReaderTest` „bestimmtes if vom Typ DECIMAL liefert DECIMAL und offenes behaelt seine Zweige“ und „gewaehlter Zweig traegt im Restausdruck den Typ des Knotens“ |

Den Typ `DECIMAL` beobachten die Fälle am Ziel einer Regel (ein berechnetes Attribut `INTEGER` nimmt ihn nicht) und im
Modell an `substring`, das als Beginn allein `INTEGER` annimmt; den Wert an `add` mit dem größten `INTEGER`, dessen
Summe über 64 Bit allein als `DECIMAL` gelingt, und an `coalesce` mit fehlendem Argument `DECIMAL`.

Gelesen wurden zu b): `SPEC-460` Nr. 7 und 10 c), `SPEC-461` Nr. 2, `SPEC-387` Nr. 9 b) (1).

**Satztabelle** (geänderte Sätze der Spezifikation mit ihrem Ausgang im Bestand):

| Satz | Ausgang |
|---|---|
| `SPEC-385` Kopf: Ausführung auch von [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | Kopf; kein Code |
| `SPEC-385` Nr. 4 a) | `eq` und `ne` zweier pseudonymisierter Werte aus Objekten der Sicht entscheidet `ModelEvaluation` über `PseudonymEquality` nach ihren Gleichheitsformen, sonst bleiben sie in `ExpressionValues` unbestimmt; `ModelCaseState` liefert die Textgleichheit des Prüffalls; P1 bis P6 |
| `SPEC-386` Nr. 4 a), Typ nach `SPEC-460` Nr. 5 und Nr. 6 | Präzisierung des Verweises (Nr. 7 legt keinen Typ fest); `MutationCondition` typisiert nach dem Knoten; Z4 |
| `SPEC-386` Nr. 4 a), pseudonymisierte Werte | `MutationCondition.evaluate` lässt einen pseudonymisierten Wert neben einem offenen Teil im Restausdruck stehen; `MutationReadView` nachher mit den Formen aus `afterEqualityForms`, nie denen des vorherigen Werts; P7, P7v |
| `SPEC-388` Nr. 1 b): `afterEqualityForms` ohne Standardwert, „gesetzt“, Vorher- und Nachherbild, leere Liste für einen gesetzten Wert ohne Formen | `PlannedChange.kt`; alle Erzeuger nach der Dateitabelle mit leerer Abbildung; `MutationReadView`; P7v, P7w |
| `SPEC-235` Nr. 4: Pflicht jedes pseudonymisierenden Schreibwegs mit Prüfung auf eigene Vorteile | Schreibweg der Engine pseudonymisiert nicht und weist ab (Bestand bleibt); den produktiven Writer trägt [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) mit Pflichtfall in dessen DoD |
| `SPEC-386` Nr. 4 a): fehlende Formen nachher machen den Vergleich offen | `MutationCondition`; P7w |
| `SPEC-388` Tabelle, Nr. 7 Signatur und b), `PDS-CT-06` | Port in `blf-api` wächst; jede Umsetzung der Lesesicht nach der Dateitabelle; Vertragsfall im Testkit nennt gespeicherte Formen |
| `SPEC-388` Nr. 7 b): Dekorator mit derselben Bedingung wie Auswahl und Regeln (`keys` ohne `destroyedAt`, `SPEC-236` Nr. 3 a)), Restfrist, Ausfall `POLICY_UNAVAILABLE` | neuer Dekorator in `blf-security`, in jeder Komposition um die `PolicyDataSource` der Policy, des Vergleichs vorher und nachher und der Vorschau; P3v |
| `SPEC-081` `ARCH-NEG-11`: Dekorator gehört zu `ARC-061`; `spec/architecture.md` `ARC-061`, `ARC-083` | kein Gate (`ARCH-NEG-11` hält das Review); der Dekorator liegt in `blf-security`, kein anderer Teil des Lesepfads ruft `keys` |
| `SPEC-082` `ARCH-NEG-40` a): Paket `frist` ruft auch `keys` | Aufruf des Dekorators über `frist`; `architecture-check` unverändert |
| `SPEC-057` `SEC-530`, `THR-028` Negativtest | Fälle (a) bis (d) in `make test`, getaggt mit `SEC-530`; P3v, P6, P7, P7v |
| `SPEC-235` Nr. 7 b): geschlossene Liste der Nutzer der Gleichheitsformen | Gleichheitsauswahl und Eindeutigkeit unverändert; Regeln siehe §1; Modell neu über `SPEC-385` Nr. 4 a) |
| `SPEC-237` Nr. 4: Gleichheit rückführbarer Formen auch im Modell | P4; kein weiterer Code |
| `SPEC-238` Nr. 1: Zulässigkeit im Modell, Auswertung nach `SPEC-385` Nr. 4 a) | `ModelExpressionTypes.protectedOutside` hält die Zulässigkeit schon (Paar aus `typeId` und `attributeId`); P6 |
| `SPEC-240` Nr. 3: Modell nutzt Formen eines vernichteten Schlüssels ab der Vernichtung nicht mehr | Dekorator nach `SPEC-388` Nr. 7 b); P3v |
| `SPEC-460` Nr. 5: Menge der Argumente mit gemeinsamem Typ | `eq`/`ne` mischen Zahlen schon (`RuleChecker.comparisonType`, `ModelExpressionTypes.comparable`); `containsItem` im Modell ebenso; `in` und Regeln mit `containsItem` siehe §1; `if` und `coalesce` nehmen gemischte Zahlen an und ergeben `DECIMAL` (Z1 bis Z4) |
| `THR-028` Minderung und Negativtest `SEC-530` | kein Code; P6, P7, P7v |
| `SPEC-388` Nr. 7 b): Sicht mit `scope = INSTALLATION` liefert die leere Liste, ohne `keys` zu lesen | `ReadableEqualityForms` liefert die leere Liste; P3m |
| `SPEC-388` Nr. 7 b) und e): Restfrist auch über einer Quelle ohne Budget, Sicht des Dekorators stets budgetiert | `ReadableEqualityForms` liefert stets eine budgetierte Sicht; P3r |
| `SPEC-386` Nr. 4 a), `SPEC-388` Nr. 1 b): offen allein ein gesetzter `DETERMINISTIC`-Wert ohne Formen; ein gesetzter `TOKENIZED`-Wert ist nachher über seine Form bestimmt | `MutationModelComparison.pending` (nur `D1.`) und `PseudonymEquality` (`T1` nach Form) folgen; P7t |
| `SPEC-388` Nr. 1 b), `SPEC-386` Nr. 4 a): leere Liste eines gesetzten Attributs entscheidet keinen Vergleich | `MutationModelComparison`, `MutationReadView` folgen schon; P7n |
| Rückverfolgung [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | kein Code |

Die Spalte Erwartung gilt mit den Spec-Commits dieses Slice; für a) mit
[ADR-0123](../../adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md), die der Operator angenommen
hat (`Accepted`).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-364 liegt in `done/` und ist nach `main` gemergt. Kein Slice in
`in-progress/` ändert `ExpressionValues.kt`, vor allem nicht
[slice-375](../done/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md). Für den
Code-Teil
gilt dazu: Die Festlegung in §2 steht mit Spec-Commit im Zweig, und die Spalte der Erwartung in §3 ist gefüllt. Der Code
zu a) beginnt erst, wenn
[ADR-0123](../../adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) `Accepted` ist; b) wartet darauf
nicht.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein neuer Port der Lesesicht für a) braucht Umsetzungen in
  mehr als einem Adapter; dann trennt der Planner b) mit dem Code von a) ab. Nicht eingetreten: Der Planner trennt
  nicht, weil b) zwei Typregeln und zwei Auswertungsstellen ändert und a) nicht vergrößert; die Umsetzungen der
  Lesesicht folgen einer Ursache (Dateitabelle in §3).
- `in-progress` → `open` (blockiert): Die Antwort zu a) verlangt eine andere Zusage als
  [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute); dann wartet der
  Slice auf den Change Request des Operators.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review, Nachreview des
Spec-Commits und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Vergleich, der zwei pseudonymisierte Werte gleich nennt, kann ein Recht gewähren. Jede Zelle P1 bis P6 braucht
  deshalb einen `DENY`-Fall neben dem `ALLOW`-Fall.
- Die Gleichheitsformen in der Lesesicht dürfen weder Klartext noch Form in Entscheidung, Erklärung, Audit-Ereignis
  oder Fehlermeldung tragen; im Restausdruck steht der Wert intern nach `SPEC-386` Nr. 4 a) und verlässt ihn nie
  ([LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Negative „Wert
  für die Policy“).
- Kein Schreibweg im Bestand füllt `afterEqualityForms`: `ObjectComponent.applyWrite` ruft `rightsMutation.check`
  ohne Pseudonymisierung, und `EngineObjectWriter.afterObjectWrite` weist jeden neuen pseudonymisierten Wert mit
  `PSEUDONYMIZATION_UNAVAILABLE` ab. Dieser Slice lässt die Abweisung stehen und füllt das Feld leer; ein Vorteil
  geht dabei nicht still durch, weil ein gesetzter Wert ohne Formen den Vergleich offen macht (P7w). Den Schreibweg,
  der pseudonymisiert und das Feld füllt, trägt
  [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) (DoD mit Pflichtfall). P7v
  prüft am Guard mit gebildeter Änderung, nicht über den Objektport.
- Grenze: `BlfObjectPolicyData.equalityForms` wirft `PORT_NOT_CONFIGURED` wie schon `count` und `relations`. Die
  Klasse ist keine Quelle einer Komposition (Verwender allein `PolicyLesesichtTest` und
  `ObjectVersionProvenancePostgresTest` mit fester Erlaubnis) und steht nicht unter `PDS-CT`; wird sie Quelle einer
  Komposition, gilt `PDS-CT-06`.
- Grenze: `BlfModelComposition` gibt dem Dekorator keinen Schlüssel-Provider. Ein Vergleich zweier pseudonymisierter
  Werte endet dort mit `POLICY_UNAVAILABLE`, nie unbekannt (`SPEC-388` Nr. 7 b)); erreichbar ist er nicht, weil die
  Registrierung des Profils kein pseudonymisiertes Attribut führt und das Modell `eq` darüber dann nicht annimmt.
  Dasselbe gilt für `Basiskomposition` mit `pseudonymKeys` `null`. Die drei Quellen der Basiskomposition hält
  `PolicyQuellenTest`; die Quelle von `BlfModelComposition` hat keinen Fall, weil die Komposition beim Bau die
  Datenhaltung braucht. Aus demselben Grund hat die Übergabe in `Basiskomposition` an `PolicyQuellen` (`pseudonymKeys`,
  Verwendung von `comparison` und `preview`) keinen Unit-Fall (Nachschau N-3 (3)): Ohne
  `tenantPolicyEnabled`, das die PostgreSQL-Registry verlangt, sind `comparison` und `preview` `null`. `null` statt
  Provider endet in `POLICY_UNAVAILABLE`, nie in `ALLOW`; dass Vergleich und Vorschau die Quellen aus
  `PolicyQuellen` erhalten, hält das Review (`SPEC-388` Nr. 7 b)).
- Grenze: Abfrage und Erklärung des Query-Ports haben keinen Fall, weil `PolicyQueryPort` in den Hauptquellen keine
  Umsetzung hat; die Erwartung „Abfrage `POLICY_UNAVAILABLE`“ aus P3v ist hier unerreichbar. Träger:
  [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md), dessen Ziel
  `SPEC-385` Nr. 4 a) und `SEC-530` als Pflichtfälle des Query-Ports nennt.
- Sicht ohne Mandant: `SPEC-388` Nr. 7 b) legt die leere Liste fest, ohne `keys` zu lesen; der Code liefert sie (P3m
  in §3). Ebenso gilt die Restfrist für `keys` auch über einer Quelle ohne Budget (P3r).
- Rückführung nach §4 (`in-progress` → `next`): entfallen. Die Operation der Lesesicht braucht Umsetzungen im
  Persistenzadapter, im Testkit und in der Referenzanwendung; der Planner trennt b) dennoch nicht ab, weil b) klein
  ist und den Umfang von a) nicht ändert (§4).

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

**Ergebnis.** a) Zwei pseudonymisierte Werte desselben Attributs vergleicht das Berechtigungsmodell über ihre
Gleichheitsformen ([ADR-0123](../../adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md),
Accepted mit `c57d23366` vor dem ersten Code zu a)): `PolicyReadView.equalityForms` mit `PDS-CT-06` in jeder
Umsetzung der Lesesicht, `PseudonymEquality` für Entscheidung und Vergleich vorher und nachher, der Dekorator
`ReadableEqualityForms` (`blf-security`) nennt allein Formen lesbarer `MAC`-Schlüssel, ruft `keys` über `frist` mit
der Restfrist und macht aus Ausfall `POLICY_UNAVAILABLE`; `PlannedObjectChange.afterEqualityForms` trägt die Formen
der Mutation ins Nachherbild, ein gesetzter `DETERMINISTIC`-Wert ohne Formen hält den Vergleich offen, ein gesetzter
`TOKENIZED`-Wert ist über seine Form bestimmt. b) `if` und `coalesce` mischen `INTEGER` und `DECIMAL` zum Typ
`DECIMAL` in Regel und Modell, der gewählte `INTEGER`-Wert wird `DECIMAL`.

**Belege.** [Spec-Review](../../../reviews/2026-12-18-slice-556-spec.md),
[Spec-Nachschau](../../../reviews/2026-12-18-slice-556-spec-nachschau.md),
[Code-Review](../../../reviews/2026-12-18-slice-556-code.md),
[Verifikation](../../../reviews/2026-12-18-slice-556-verifikation.md),
[Nachschau](../../../reviews/2026-12-18-slice-556-nachschau.md),
[Nachreview des Spec-Commits](../../../reviews/2026-12-18-slice-556-nachreview-spec.md) (`71d3cc963`, `b3a3a599a`,
`593af9061`, `228bb066b`). Die Spec-Commits nach dem Review (`856d9c994`, `400755c5a`, `71d3cc963`) hat je ein
unabhängiger Leser geprüft (Code-Review, Nachschau, Nachreview).

**Nachbesserung an der Closure.** R-1: Der ganze Plan ist nach „heute“, „heutiger Code“, „ändert sich“, „wird
gebaut“, „weicht ab“, „wie bisher“, „Proposed“ und „falls“ durchsucht; §1 a) und b), die Dateitabelle (ADR-Zeile,
`ModelRightsChangeGuard`), die Mutationsspalte von P3r, drei Zeilen der Satztabelle (`SPEC-385` Nr. 4 a),
`SPEC-386` Nr. 4 a), `SPEC-460` Nr. 5) und der Absatz zur Spalte Erwartung nennen den gebauten Stand (`c900a3fa9`).
R-2: Der Rumpf von P7t setzt `alias` auf `TOKENIZED`, lässt ihn in `afterEqualityForms` weg und erwartet in beiden
Ständen den Ausgang des Vergleichs über die Form in `after`; das ist der Satz „Ein `TOKENIZED`-Attribut … fehlt in
`afterEqualityForms` immer; seinen gesetzten Wert vergleicht der Vergleich vorher und nachher bestimmt über die Form in
`after`“ in `SPEC-388` Nr. 1 b). Der Fall trägt ihn als Tag (`af3688408`). N-3 (1) und (2): zwei Fälle in
`ReadableEqualityFormsTest` (`af3688408`), drei Mutationen rot (§3, „Mutationsproben zu N-3 der Nachschau“). N-3 (3):
Grenze in §6. Die Umwandlung nach `SPEC-460` Nr. 5 für `in` und `containsItem`, die §1 an slice-308 gibt, stand dort
nicht; Ziel und DoD von slice-308 führen sie jetzt (`0c9c685db`).

**DoD.** `main` ist seit `75b2d9eab` im Zweig, `e902eb9a9` ist der letzte Stand von `main` und Vorfahr von `HEAD`;
`git merge main` hat nichts zu mergen. Auf `b312ef199` `make gates` Exit 0: d-check 0 Befunde, 47 von 49 Einheiten
übernommen, `contract-test` 561 Fälle PASS, `coverage-check` 0 Module unter der Untergrenze, `make umzugsbilanz` Basis
`e902eb9a9`, Fälle 3109 → 3154, bilanzpflichtig 2, Befunde 0; die Stempel der Fälle dieser Closure stehen in
`af3688408`; spätere Läufe änderten keine Messdatei. `make stempel-check` Exit 0, „Selbstprobe und Stempel gueltig“,
keine Integrations- oder Generator-Einheit ohne gültigen Stempel
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); `make integration-test` lief nicht.
`make spec-abdeckung` Exit 0, 2726 Fälle mit Kennung, 0 Befunde, Matrix in `66c902f48`. Mutationen: §3, jede rot außer
der dort begründet gleichwertigen zu P7n.

**E2E an der Closure** (`SPEC-542` Anm. 10 Nr. 7: `PolicyQuellen.kt`, `Basiskomposition.kt` und weitere Dateien unter
`referenzanwendung/`; [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)),
nacheinander auf `cbf778ebb`, dem Stand nach dem letzten Merge von `main`; danach ändern sich nur diese Notiz, die DoD
und das Register:

| Target | Exit | Fälle | Dauer |
|---|---|---|---|
| `make e2e-embedded` | 0 | 181 im Lauf `durchstichTest`, keiner rot oder übersprungen | 330 s |
| `make keycloak-e2e-embedded` | 0 | 12 im Lauf `keycloak`, 1 im Lauf `ganzer-weg`, keiner rot oder übersprungen | 168 s |

**Befunde und ihr Ausgang.**

- Spec-Review F-1 (Formen der Mutation ohne Träger): geschlossen, `afterEqualityForms` in `SPEC-388` Nr. 1 b)
  (`27ffb1b32`, `856d9c994`), P7v; der Schreibweg mit Formen ist Pflichtfall in
  [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) (DoD: Formen eines
  `DETERMINISTIC`-Werts in `afterEqualityForms`).
- Spec-Review F-2 (Dekorator gegen `ARCH-NEG-11`): geschlossen, `ARC-061`, `ARC-083` und `ARCH-NEG-11` nennen ihn
  (`27ffb1b32`), bestätigt in der Spec-Nachschau.
- Spec-Review F-3 (Ausfall und Frist von `keys`): geschlossen, `SPEC-388` Nr. 7 b) mit `POLICY_UNAVAILABLE` und Frist
  über `frist`; P3v.
- Spec-Review F-4 (Umsetzungen der Lesesicht, Signaturstand, Doku): geschlossen, Dateitabelle, DoD-Zeilen
  Signaturstand und `eigenen-adapter-schreiben.md`.
- Spec-Review F-5 (Wortlaut der ADR): geschlossen vor der Annahme (`27ffb1b32`, Rest N-5 in `856d9c994`).
- Spec-Review F-6 (§6 gegen den Restausdruck): geschlossen, §6 nennt Entscheidung, Erklärung, Audit-Ereignis und
  Fehlermeldung.
- Spec-Review F-7 (`PDS-CT-06` ohne zwei Randformen): geschlossen, unbekannte Kennung und Attribut ohne
  `DETERMINISTIC` im Vertragsfall.
- Spec-Review F-8 (Ausschluss ohne Träger): geschlossen, §1 nennt slice-308; an der Closure trägt slice-308 den Satz
  in Ziel und DoD (oben).
- Spec-Review F-9 (Budget des Abrufs): geschlossen; die Sicht des Dekorators ist stets `BudgetedPolicyReadView`
  (`SPEC-388` Nr. 7 e)), P3r.
- Spec-Review F-10 (`THR-028` ohne Prüfung): geschlossen, `SEC-530` in `THR-028`, `SPEC-057` und RTM; Fälle (a) bis
  (d) getaggt.
- Spec-Nachschau N-1 (Erzeuger der Formen): geschlossen in `856d9c994`: Feld ohne Standardwert, jeder Erzeuger nennt
  es, ohne Formen offen (P7w), Writer mit Pflichtfall in slice-317 (oben).
- Spec-Nachschau N-2 (Erzeuger in der Dateitabelle): geschlossen, Dateitabelle nennt alle Erzeuger in Haupt- und
  Testquellen.
- Spec-Nachschau N-3 (`frist` und `ARCH-NEG-11`): geschlossen, `ARC-061`, `ARCH-NEG-11` und `ARCH-NEG-40` a) nennen den
  Aufruf über `frist` gleich (Code-Review, Prüfung von `856d9c994`).
- Spec-Nachschau N-4 (Beginn der Frist im Vergleich): geschlossen, `SPEC-388` Nr. 7 b) „ab dem Aufruf von `keys`“.
- Spec-Nachschau N-5 (`Schärft:` ohne `SPEC-057`, `SPEC-113`): geschlossen in `856d9c994`.
- Spec-Nachschau N-6 (RTM [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)
  ohne `PDS-CT-06`): geschlossen in `856d9c994`.
- Spec-Nachschau N-7 (Lesart zum noch nicht gespeicherten Wert): geschlossen,
  [ADR-0123](../../adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) Nr. 4 hält sie fest; der
  Operator hat die ADR angenommen.
- Code-Review F-1 bis F-10: geschlossen, je mit Beleg in der Nachschau (Tabelle „Ausgang je Befund“): F-1
  `PolicyQuellenTest`, F-2 „P3v keys ohne Liste ist POLICY_UNAVAILABLE“, F-3 Doku „offen“, F-4 KDoc zum `Error`, F-5
  P3m mit Festlegung in `400755c5a`, F-6 und F-7 Grenzen in §6, F-8 Ziel von
  [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) mit `SPEC-385`
  Nr. 4 a) und `SEC-530` (a), (d) als Pflichtfällen des Query-Ports, F-9 P3r mit Festlegung, F-10 P7n mit Festlegung.
- Verifikation V-1 bis V-8: geschlossen, je mit Beleg in der Nachschau: V-1 Lesbarkeit je Randform mit roter Mutation
  M2, V-2 wie F-2 (M6 rot), V-3 wie F-1, V-4 wie F-3, V-5 Matrix nach dem Merge (`e1df47db8`, `0051c3cfa`; an der
  Closure erneut, oben), V-6 Kopf, DoD und Geschichte der ADR „Accepted“, V-7 Dateitabelle, V-8 Grenzen in §6.
- Nachschau N-1 (Reichweite für `TOKENIZED`): geschlossen, `SPEC-386` Nr. 4 a) und `SPEC-388` Nr. 1 b) auf
  `DETERMINISTIC` eingeschränkt (`71d3cc963`), P7t mit zwei roten Mutationen; bestätigt im Nachreview.
- Nachschau N-2 (Plan nennt den Stand vor dem Bau): geschlossen, an den zitierten Stellen vor dem Nachreview, im ganzen
  Plan an der Closure (R-1).
- Nachschau N-3: (1) und (2) geschlossen an der Closure mit Fall und roter Mutation; (3) ohne Unit-Fall, Grenze in §6:
  Die Übergabe hängt an `tenantPolicyEnabled` mit PostgreSQL-Registry, `null` statt Provider endet in
  `POLICY_UNAVAILABLE`, die Wahl der Quellen hält das Review.
- Nachreview R-1: geschlossen an der Closure (oben).
- Nachreview R-2: geschlossen an der Closure, Tag `SPEC-388` Nr. 1 b) an P7t (oben).
- Nachreview R-3 (Pseudonymisierung vor der Prüfung für `TOKENIZED`): ohne Aktion. Der Reviewer nennt Code und
  Spezifikation unter `SPEC-235` Nr. 3 gleichwertig; der Writer liegt mit Pflichtfall in slice-317, dessen DoD sagt:
  „Der Writer pseudonymisiert vor der Prüfung auf eigene Vorteile“.
- Nachreview R-4 (Token nach Verlust aller Schlüssel eines Eintrags): ohne Aktion. Vergleich und Policy nach dem Commit
  nennen dann beide ungleich, kein Vorteil geht durch
  ([LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c)).

Kein behebbarer Befund ist offen.

**Risiken aus §6.**

1. Gleichheit gewährt ein Recht: *entfallen*. Jede Zelle P1 bis P6 hat einen `DENY`-Fall neben dem `ALLOW`-Fall
   (`PseudonymEqualityDecisionTest`, Verifikation „Zellen P1 bis P7 … mit Erlaubnis und Verbot“).
2. Form oder Klartext in Entscheidung, Erklärung, Audit oder Fehlermeldung: *entfallen*. Die Entscheidung trägt weder
   `D1.` noch `T1.`, `Pseudonym.toString` trägt keine Form (Code-Review und Verifikation, Negativbefunde).
3. Kein Schreibweg füllt `afterEqualityForms`: *eingetreten*, Folge-Slice
   [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md), DoD mit Pflichtfall;
   bis dahin hält ein gesetzter Wert ohne Formen den Vergleich offen (P7w), ein Vorteil geht nicht still durch.
4. `BlfObjectPolicyData.equalityForms` wirft `PORT_NOT_CONFIGURED`: *entfallen* für diesen Slice; die Klasse ist keine
   Quelle einer Komposition. Wird sie eine, gilt `PDS-CT-06` (§6).
5. `BlfModelComposition` ohne Schlüssel-Provider und die Übergabe der Basiskomposition: *entfallen*; fail-closed mit
   `POLICY_UNAVAILABLE`, ohne pseudonymisierte Attribute in der Registrierung unerreichbar (§6).
6. Abfrage und Erklärung des Query-Ports ohne Fall: *eingetreten*, Folge-Slice
   [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md), dessen Ziel
   `SPEC-385` Nr. 4 a) und `SEC-530` (a), (d) als Pflichtfälle des Query-Ports nennt.
7. Sicht ohne Mandant und Restfrist ohne Budget: *entfallen*, festgelegt und gebaut (P3m, P3r).
8. Rückführung `in-progress` → `next`: *entfallen* (§4, §6).

**Lerneintrag.**

- *Geschärfte Regel:* Ein Plan, der den Stand des Codes vor dem Bau nennt („heute“, „Code weicht ab“, „wird gebaut“),
  schreibt einen Zustand, der mit dem Code-Commit verfällt; die Klasse kehrte in Nachschau (N-2) und Nachreview (R-1)
  wieder, weil jede Korrektur die gemeldete Stelle schloss. Die Regel zum Nachzug im ganzen Plan galt dem Wortlaut nach
  für Mengen von Befunden, Fällen und Trägern, nicht für den Stand des Codes.
  liegt in: `.claude/commands/implement-slice.md §Pre-completion-Checkliste Schritt 17` · seit slice-556
  (Satz „Nennt der Plan den Stand des Codes vor dem Bau“, `cbf778ebb`).

**Beobachtungs-Register.** `evidence/slice-556.md` angelegt in:

- `BEO-ALL/tragende-stelle-ohne-fall` (Spec-Review F-7; Code-Review F-1, F-2; Verifikation V-1, V-2, V-3; Nachschau
  N-3), verkörpert;
- `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (Spec-Nachschau N-1, N-2, N-3, N-5; Nachschau N-2; Nachreview
  R-1), verkörpert;
- `BEO-ALL/zugesagte-handlung-ohne-port` (Spec-Review F-1, Spec-Nachschau N-1), verkörpert;
- `BEO-ALL/plan-tabelle-neben-dem-code` (Spec-Review F-4, Spec-Nachschau N-2, Verifikation V-7), verkörpert;
- `BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge` (Spec-Review F-6, Verifikation V-6, Nachschau N-2,
  Nachreview R-1), verkörpert, `state.md` nennt die geschärfte Regel;
- `BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht` (Code-Review F-3, Verifikation V-4), verkörpert;
- `BEO-ALL/kommentar-beschreibt-nicht-den-code` (Code-Review F-4), verkörpert;
- `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (Code-Review F-5), verkörpert;
- `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` (Verifikation V-5), geplant (slice-495);
- `BEO-ALL/auslassung-ohne-benennung` (Verifikation V-8; Code-Review F-6, F-7, F-8), verkörpert;
- `BEO-ALL/praezisierung-laesst-lesart-offen` (Code-Review F-10, Nachschau N-1), offen, mit diesem Slice 4×, die
  Wellen-Closure von [wave-004-kern](../wave-004-kern.md) liest ihn;
- `BEO-ALL/frist-deckt-nur-einen-teil-des-weges` (Spec-Review F-3, Spec-Nachschau N-4, Code-Review F-9), offen;
- `BEO-ALL/korrektur-erzeugt-neue-luecke` (Spec-Review F-5, Spec-Nachschau N-5), verkörpert;
- `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` (Spec-Review F-8, slice-308 an der Closure), verkörpert;
- `BEO-ALL/festlegung-widerspricht-architekturregel-derselben-spezifikation` (Spec-Review F-2, Spec-Nachschau N-3),
  neu, offen.

`BEO-ALL/spec-commit-nach-dem-review` (Sichtung in §8) ist nicht aufgetreten: Jeder Spec-Commit nach dem Review hatte
einen unabhängigen Leser. Kein Eintrag erreicht mit diesem Slice genau 3×.

**Folge-Slices.** Keiner neu. Träger bestehen: slice-317 (Risiko 3, Spec-Review F-1, Nachreview R-3), slice-514
(Risiko 6, Code-Review F-8), slice-308 (§1, Spec-Review F-8), slice-375 (§1, fehlendes Argument).

**Was ging anders als geplant:** Der Spec-Commit des Architects wurde dreimal nach Reviews geschärft (Formen der
Mutation, Sicht ohne Mandant und Restfrist, `TOKENIZED` nachher); die Closure schloss R-1, R-2 und N-3 (1), (2) selbst,
weil sie Plantext, Tag und zwei Fälle betrafen; der Code des Gegenstands blieb unverändert.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `spec/`, `blf-policy`
und `blf-rules`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-18 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): jedes Glied einzeln mutieren.
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt`: T2 aus slice-364 hält die Lesart zu b) fest.
`BEO-ALL/spec-commit-nach-dem-review`: Nachreview des Spec-Commits.

Alle berührten Sub-Areas GF.

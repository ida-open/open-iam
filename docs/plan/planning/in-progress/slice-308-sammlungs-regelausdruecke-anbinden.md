# Slice slice-308: Sammlungs- und Datumsausdrücke in Regel und Policy anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) ·
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).

**Berührte Spec-Stellen:** SPEC-043 · SPEC-186 · SPEC-460 mit Nr. 3 d) · SPEC-253 Nr. 2 · SPEC-383 Nr. 2 a).

**Verantwortlich:** Codex (Implementer), Zweig slice-308.

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

**Freigabe der Umplanung:** Der Operator hat am 20.12.2026 den Start nach §4 und die Integrationsfolge nach §5
freigegeben. Die [Nachschau](../../../reviews/2026-12-20-slice-308-start-nachschau.md) schließt die drei Befunde
des [Planreviews](../../../reviews/2026-12-20-slice-308-start-planreview.md).

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Typisierte Listenliterale und Sammlungen aus Relationspfaden stehen der spezifizierten
Zugehörigkeits- und Sammlungsprüfung zur Verfügung. Typgeprüfte Datums- und Zeitliterale, Vergleiche und
Datumsoperationen werden in der produktiven Regel- und Policy-Auswertung in UTC nach SPEC-460 Nr. 9 ausgewertet. Der
Leser der Ausdrücke nimmt `name` eines `attr` in der Form nach SPEC-460 Nr. 3 d) an, so dass Attribute mit
Großbuchstaben, die Felder der Datensätze und die Namen von `principal` und `call` lesbar sind.

**Übernimmt:** [slice-309](../done/slice-309-datums-regelausdruecke-anbinden.md) — Zusammenlegung vom 2026-12-19 bei der
Einsortierung nach
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) (Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md)): Beide erweitern dieselbe
Ausdrucksfamilie in Paketmodell, `RuleChecker`, `Evaluator` und Policy-Auswertung und denselben PostgreSQL-Durchstich;
zusammen berühren sie 16 Dateien im Bestand und etwa fünf neue oder Doku-Dateien (Messung in §3).

**Abgrenzung**

- Übernommen aus [slice-364](../done/slice-364-ausdruecke-und-werte-des-modells-angleichen.md) §1: In der
  Bedingung eines Berechtigungsmodells nimmt die Typprüfung von `ModelPackageReader` `in`, `size`, `isEmpty`,
  `distinct` und die Literale `ENUM` und `LIST<…>` an, und `ExpressionValues` wertet sie aus. `containsItem` über jede
  Liste und Attribute `ENUM` und `LIST<TEXT>` liefert slice-364.
- [Slice 285](../done/slice-285-mehrfachpfade-und-listen-in-regeln-auswerten.md) trägt die bestehende
  Relationsauflösung und Ordnung. Dieser Slice verbindet die daraus entstehenden Werte mit den
  Sammlungsoperatoren und typisierten Literalen.
- Der interne Ausdruckswert erhält die Elementtypen aus SPEC-460. Registrierte persistierbare
  Attributtypen und deren Abbildung gelten nach SPEC-253.
- Übernommen aus [slice-528](../done/slice-528-objektbefehle-eines-prozesses-anbinden.md) §1: `properties`
  der Objektbefehle `CREATE_OBJECT` und `UPDATE_OBJECT` (SPEC-401 Nr. 1 e)) setzt Attribute vom Typ `DATE`,
  `DATETIME` und `ENUM` heute nicht, weil kein Ausdruck der gelesenen Teilmenge diese Typen hat. Mit den Literalen
  dieses Slice werden sie setzbar; den Fall nennt der Liefer-Punkt „Auswertung“.
- Übernommen aus
  [slice-556](../done/slice-556-gleichheit-pseudonymisierter-werte-und-zahlzweige-im-modell-festlegen.md) §1:
  `SPEC-460` Nr. 5 nennt `in` und `containsItem` in der Menge der Argumente mit gemeinsamem Typ; `INTEGER` und
  `DECIMAL` mischen sich dort mit der Umwandlung nach `DECIMAL`. Das gilt für `in` und `containsItem` in Regeln und für
  `in` in der Bedingung eines Berechtigungsmodells.
- Übernommen aus slice-364 §1 (über slice-309): In der Bedingung eines Berechtigungsmodells nimmt die Typprüfung von
  `ModelPackageReader` `dateAdd`, `dateDiff` und das Literal `DATE` an, und `ExpressionValues` wertet sie aus.
  Attribute vom Typ `DATE` und ihr Vergleich liefert slice-364.
- Die Datumsauswertung verarbeitet die übergebenen Werte. Die Betriebsuhr bleibt im Auswertungskontext und erzeugt
  keine neue Ausdrucksfunktion; die Ergebnisdarstellung folgt der vorhandenen kanonischen Datums- und Zeitform.
- Keine Zeitzone der Installation — `slice-529` (`wave-005-iam`); die Auswertung rechnet in UTC.
- Übernommen aus [slice-365](../done/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md) §3 (G5): Der
  Leser in `RulePackage.kt` prüft `name` eines `attr` (Z. 438) und `attributeId` einer Wirkung (Z. 253) mit
  `IDENTIFIER` = `[a-z][a-z0-9_]{0,39}`, enger als SPEC-253 Nr. 2 und SPEC-460 Nr. 3 d). Dieser Slice ändert beide
  Stellen, weil er dieselbe Datei für die Literale ändert, und baut die zwei Zellen von G1, die darauf warten:
  `resource.offerId` und `resource.relationTypeId` mit gleichem und anderem Wert sowie ein `ENUM`-Feld eines
  Datensatzes gegen eine Konstante außerhalb seiner Werteliste. `typeId` und Relationskennungen behalten `IDENTIFIER`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Typprüfung: Typisierte Listenliterale und Sammlungsoperationen `in`, `containsItem`, `size`, `isEmpty`, `distinct`
      sind von der Paketannahme bis zur Auswertung bindbar. `ENUM`-Literale folgen der Werteliste des registrierten
      Attributs. Falsche Elementtypen, fremde Enum-Konstanten und ein skalarer Wert an einer Sammlungsposition werden an
      der Typprüfung abgewiesen. `DATE` und `DATETIME` sind typgeprüfte Literale und Operanden; `dateAdd` und `dateDiff`
      prüfen literal angegebene Einheiten je Typ, eine ungültige Form oder Einheit liefert den verorteten Paketfehler.
      Das gilt auch in der Bedingung eines Berechtigungsmodells (Übernahme aus slice-364 in §1): `ModelPackageReader`
      nimmt `in`, `size`, `isEmpty`, `distinct`, `dateAdd`, `dateDiff` und die Literale `ENUM`, `DATE` und `LIST<…>` an,
      und je Funktion und Literal belegt ein Prüffall über `checkCandidate` `ALLOW` und `DENY`. Namensform nach SPEC-460
      Nr. 3 d) (Übernahme aus slice-365 in §1): je Quelle `resource`, `subject`, `target`, `principal` und `call` ein
      Fall mit einem Namen, den `IDENTIFIER` abweist (`approvalRequired`, `offerId`, `principalId`,
      `proof.attestation.keyBound`), und ein Fall außerhalb der Form mit Feldpfad `….name`; `$id` bei `resource` in
      Regel und Prozessdefinition angenommen, in einer Bedingung eines Berechtigungsmodells abgewiesen, je mit Fall;
      `attributeId` einer Wirkung mit Großbuchstaben angenommen und in ihrer konkreten Form regulär geprüft.
      In `blf-policy` der Fall „Feld eines Datensatzes gegen eine Konstante“ (`resource.state` gegen `APPROVED`
      bei `ACCESS_REQUEST`: `ALLOW` bei gleichem, `DENY` bei anderem Wert), dazu die zwei offenen Zellen von G1:
      `resource.offerId` und `resource.relationTypeId` mit gleichem Wert `ALLOW`, mit anderem `DENY`; ein `ENUM`-Feld
      gegen eine Konstante außerhalb seiner Werteliste (`CAMPAIGN` mit `REQUESTED`) ist ein Verstoß am Knoten.
      Die genau sechs besonderen technischen Kausalaussagen zu diesem Lieferpunkt folgen der vollständigen
      konstruktiven Nachweisform nach SPEC-460 Nr. 12 und
      [ADR-0149](../../adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md): die quellenabhängige
      Namensform des Ausdrucks, die Namensform des Wirkungsziels, die konkrete vollständige Enum-Domäne
      und die drei tatsächlichen Datensatzwerte `state`, `offerId` und `relationTypeId`. Der Nachweis verbindet
      je Gegenstand die vollständigen realen Quell-, Typ-, Wert-, Erzeugungs-, Lese- und Konsumformen
      mit ihrer geschlossenen fachlichen Relation, den wirksamen Brücken, den konkreten neutralen
      technischen Formbelegen und den regulären Orakeln. Bei jedem der drei genannten Felder werden passende,
      andere und fehlende Werte und der tatsächliche fachliche Ausgang und die unabhängig gelesene
      Prüffallerwartung im gebundenen Modellfall beobachtet. Die technische Formprüfung hält auf beiden
      gepinnten JDKs die tatsächlichen Hauptartefakte an den unabhängig bestätigten Sollformen.
      Die übrigen Kausal-, Typ-, Form-, Wert-, Fehler-, Sicherheits- und regulären Abnahmepflichten bleiben gültig.
- [ ] Auswertung: Der produktive Pfad unterscheidet leere und fehlende Werte. Gleiche Werte und mehrere getrennte
      Relationswege bleiben bis zur verlangten Deduplikation erhalten. `distinct` behält das erste Vorkommen. `in` und
      `containsItem` nehmen `INTEGER` und `DECIMAL` gemischt an und vergleichen nach Zahlenwert (`SPEC-460` Nr. 5,
      Übernahme aus slice-556 in §1). Datums- und Zeitvergleiche, Monats- und Jahresende, negative Abstände, volle
      Einheiten und der Bereich 0001 bis 9999 sind belegt; ein Ergebnis außerhalb des Bereichs liefert
      `EVALUATION_ERROR`, ein fehlender Operand bleibt nach SPEC-460 Nr. 10 fehlend, und die Fälle unterscheiden ihn vom
      Fehler. Objektbefehle (Übernahme aus slice-528 in §1): Die Übergabeprüfung nimmt in `properties` ein Literal
      `DATE` und `DATETIME` an einem Attribut desselben Typs und ein `ENUM`-Literal der Werteliste an einem
      `ENUM`-Attribut an und weist eine Konstante außerhalb der Werteliste mit `PROCESS_DEFINITION_INVALID` ab (Fälle
      in `ObjectCommandCheckTest`); ein `UPDATE_OBJECT` mit je einem solchen Wert wirkt am Handler (Fall in
      `ObjectCommandLiteralUpdateTest`). Der Satz in `docs/user/regelpakete.md` „Attribute vom Typ `DATE`, `DATETIME`
      und `ENUM` setzt `properties` noch nicht“ fällt im selben Commit.
- [ ] Durchstich und Policy: Der gleiche Zugehörigkeitstest liefert für einen typgleichen Listenwert in Regel und
      Policy dasselbe Ergebnis, mit Fall zu `in` und `containsItem` gemischter Zahlen in Regel und Modell. Ein
      PostgreSQL-Fall verwendet eine Mehrfachrelation und prüft das beobachtbare Regelelement bei leerer, mehrfacher
      und erneut geladener Liste. Ein produktiver Berechnungsfall schreibt einen Datumswert typkorrekt zurück, ein
      Policy-Fall belegt dieselbe Semantik an einer Zeitbedingung.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); der Diff ändert Durchstich-Tests unter
      `referenzanwendung/`, ein Auslöser nach `SPEC-542` Anm. 10 Nr. 7, und die Closure fährt die E2E-Targets nach
      Nr. 1 dort.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/RulePackage.kt` | update | Literale `LIST<…>`, `ENUM`, `DATE`, `DATETIME` und Einheiten im Paketmodell; `name` eines `attr` je Quelle und `attributeId` einer Wirkung nach SPEC-460 Nr. 3 d) |
| `blf/core/blf-rules/src/main/kotlin/io/github/pt9912/openiam/blf/rules/RuleChecker.kt` | update | Typprüfung der Sammlungs- und Datumsfunktionen |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/Evaluator.kt` | update | Auswertung; neue Dateien für Sammlungs- und Datumsausdrücke nach dem Muster von `TextExpressions.kt`, falls `Evaluator` die Schwelle von `make solid-check` überschreitet |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/` (`ModelPackageReader`, `ModelExpressionTypes`, `ExpressionValues`, `MutationCondition`) | update | Bedingung eines Berechtigungsmodells; `MutationCondition` nur, wenn slice-391 Frage 1 die Auswertung nicht mitbenutzt |
| `blf/testing/blf-model-tests/src/test/kotlin/io/github/pt9912/openiam/blf/model/RulePackageReaderTest.kt` | update | Paketfehler der Literale und Einheiten; Namensform je Quelle und der Wirkung |
| `blf/core/blf-rules/src/test/kotlin/io/github/pt9912/openiam/blf/rules/RuleCheckerTest.kt`, `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/EvaluatorTest.kt` | update | Typprüfung und Auswertung |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/` (`ModelConditionMatrixTest`, `ModelExpressionTypesTest`, `ModelExpressionValuesTest`) | update | Prüffälle über `checkCandidate` |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/` (`ModelCaseRecordsTest`, `ModelDecisionTest`) | update | Feld eines Datensatzes gegen eine `ENUM`-Konstante; `offerId` und `relationTypeId` mit gleichem und anderem Wert; Konstante außerhalb der Werteliste des Felds (G1 aus slice-365); `principal.principalId` lesbar |
| `blf/core/blf-rules/src/test`, `ObjectCommandCheckTest.kt` | update | Typ und Enum-Werteliste bei der Paketübergabe nach §2. |
| `blf/core/blf-engine/src/test`, `ObjectCommandLiteralUpdateTest.kt` | neu | Paketliterale über die reguläre Schrittauswertung an den gebundenen Handler für `UPDATE_OBJECT` geben. Ergebnis und gespeicherte Werte am Objekt lesen. Die Klasse verwendet die bestehenden In-Memory-Speicher und den Katalog mit eigenem Testschema. |
| `ProcessStepEvaluation.kt`, `ModelEvaluation.kt` | prüfen, bei neuen Ausdrucksvarianten anpassen | Literale in der Abhängigkeitslesung sowie in der Policy-Auswertung. |
| `ObjectProcessObjectCommands.kt`, `ObjectComponent.kt`, `InMemory.kt` | lesen | Bindung des Handlers, Weitergabe der typisierten Werte und vorhandene Testanschlüsse auf dem Hauptzweig. |
| `docs/user/regelpakete.md` | update | Abschnitt über die zulässigen Typen in `properties`. |
| `harness/README.md` §Sensors | update | Bindung von `make test` und `make e2e-embedded` zusammen mit den zugehörigen Fällen nach AGENTS.md §4. |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (`MultiRelationPathDurchstichTest`, `NeuberechnungTest`, `TenantPolicyRuleDurchstichTest`) | update | PostgreSQL-Fall der Mehrfachrelation, Datumswert zurückgeschrieben, Zeitbedingung der Policy |
| `harness/sensors/durchstich.md`, `harness/sensors/test.md` | update | neue Fälle der Targets (`AGENTS.md` §4) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

- Umfang der Zusammenlegung (2026-12-19): 16 Dateien und 102 Fälle im Bestand, dazu etwa zwei neue Dateien und die
  drei Doku-Dateien der Tabelle; gemessen mit

  ```bash
  git ls-files blf referenzanwendung/src/durchstich | grep -cE '/(Evaluator|ExpressionValues|ModelExpressionTypes|ModelPackageReader|MutationCondition|RuleChecker|RulePackage)\.kt$|/(EvaluatorTest|ModelConditionMatrixTest|ModelExpressionTypesTest|ModelExpressionValuesTest|RuleCheckerTest|RulePackageReaderTest|MultiRelationPathDurchstichTest|NeuberechnungTest|TenantPolicyRuleDurchstichTest)\.kt$'
  ```

- Vor dem Code nennt §3 die Zustandsmatrix je Funktion (Sammlung: leer · fehlend · mehrfach · gemischte Zahlen;
  Datum: Monats- und Jahresende · negativer Abstand · Bereichsgrenze · fehlender Operand) mit Erwartung und Mutation je
  Zelle und die Satztabelle der Stellen im Kopf.
- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

- **Startabgleich 2026-12-21:** `main` steht auf `a7f05e1d0`, Slices 285, 528 und 564 liegen in `done/`.
  Die unabhängigen Abschlussbelege von 377 und 545 stehen in deren §7. Slice 289 läuft auf Zweig `slice-289`,
  verantwortlich Codex (Implementer), geprüfter Stand `9a638aba3` mit der laufenden Integration von `e401bfce2`.
  Der Lieferdiff berührt `RulePackage.kt` und `RulePackageReaderTest.kt`; der Implementer von 289 hat beide
  Fachpfade ausdrücklich freigegeben. 289 hat im weiteren Ablauf auch die Sensoren `test` und `durchstich` samt Index
  freigegeben. Die
  erzeugte Matrix entsteht durch den tatsächlichen Lauf; nach dem gemeinsamen Merge wird sie erneut erzeugt. Der
  tatsächliche Reader-Körper ist Teil seiner Strukturprüfung und wird auf dem
  gemeinsamen Lieferstand erneut abgeglichen. Der Anspruch von 308 umfasst die getrennten Produktpfade
  und die freigegebenen Reader-Dateien; neue gemeinsame Schreibzugriffe folgen §4.


### Bauabgleich 2026-12-21 (Implementer)

Der erste reguläre Testlauf findet die fortbestehenden Ladeprüfungen in `RuleStandsLoadCheckTest`,
`ProcessKernelTest`, `RuleActivationRejectionTest` und `TenantModelPolicyTest`, deren Fall eine bislang ungelesene
Operation `dateAdd` nennt.
Der Fall verwendet das weiterhin ungelesene `result` mit derselben Form und vollständigem ursprünglichen
Abweisungs-/Audit-Orakel. 289 hat den konkreten syntaktischen Testpfad `ProcessKernelTest.kt` dafür freigegeben.
`EvaluatorPositionObservationTest` erhält sieben weitere reguläre Sollwert-/Lesepositionsfälle und hält weiterhin
alle Reader-Operationen. `CollectionDateExpressionsTest` trägt die gemeinsame Literal- und Datumstabelle. Der
bestehende normale
Handler-Testaufbau aus `ObjectProcessObjectCommandsTest` bindet die Eingaben des Paketstands für
`ObjectCommandLiteralUpdateTest` an den tatsächlichen Handler.

Der gemeinsame Leser und die beiden Typprüfer tragen die neu hinzukommenden Typen. Der Ausdruck führt eine
interne typisierte Sammlung einschließlich der fünf zusätzlichen Elementarten; ObjectValue und persistierbare
Attributformen behalten ihre bisherige Repräsentation. Die zusätzliche gemeinsame reine Wertfunktion liegt in
`blf-model`. `MutationCondition` besitzt einen eigenen Literalbesucher und führt die interne Sammlung in seinen
bestimmten Restwerten. `ModelEvaluation` führt dieselbe Wert- und Funktionsform, der Evaluator erhält seine
äußeren ObjectValue-Ausgänge und beobachteten Positionen. Der reguläre Datumsdurchstich erhält eine eigene
Typdeklaration im Testaufbau von `NeuberechnungTest`; die Referenztypen bleiben erhalten. Die gelesenen
Fachpfade und die Testträger in der Tabelle sind auf dem Startstand vorhanden. Die zusätzlichen Parser-, Typ-
und Auswertungsfälle halten jeweils den zugehörigen Ausdruckspfad oder den fachlich gespeicherten Wert.

| Festlegung / Zustandsraum | Erwartung | Träger |
|---|---|---|
| SPEC-460 Nr. 1–4, 11: skalare und acht Listenliteraltypen; leer, befüllt, ungültige Form oder Element | Deklarierter Elementtyp bleibt bei leerer Liste erhalten; ungültige Form am betroffenen Knoten abgewiesen. | Reader- und Modelltypfälle |
| SPEC-460 Nr. 3 d): zulässige Attribut- und Quellnamen, unzulässige Form, `$id` je Kontext | Feldpfad der Formverletzung; zulässige Namen im passenden Kontext; Typprüfung bindet tatsächlich vorhandene Quellen. | Reader, ModelPackageReader, Prüffälle zu RecordFields |
| SPEC-460 Nr. 3 c), 4, 6, 10: fehlender Einzelpfad, leere Sammlung, mehrfacher Weg, gleichwertige und gemischte Zahlen | Sortierung nach Elementwert, Mehrfachwege erhalten, `distinct` behält erstes Element, fehlend bleibt fehlend. | RuleChecker, Evaluator, MultiRelationPathDurchstichTest |
| SPEC-460 Nr. 5–6: `in`, `containsItem`, `size`, `isEmpty`, `distinct`; falscher Elementtyp, Werteliste ENUM | Gemeinsamer Zahlentyp, passende Domäne, falscher Typ am Ausdruck abgewiesen; Ergebnis und Elementtyp je Funktion. | RuleChecker, ModelExpressionTypes, Evaluator, ModelExpressionValues |
| SPEC-460 Nr. 4–6, 9–11: DATE/DATETIME, positive und negative Einheiten, Monats-/Jahresende, fehlender Operand, Ergebnisjahr | UTC und volle Einheiten; Ergebnis außerhalb 0001..9999 liefert EVALUATION_ERROR; fehlender Operand fehlt. | Reader, RuleChecker, Evaluator, ModelExpressionValues, NeuberechnungTest |
| SPEC-460 Nr. 7, 10–11, SPEC-043: Wert- und Aufwandsgrenzen; vorhandene bestimmte/offene Restbedingung | Vorhandene Fehler- und Wertgrenzen sowie fachlich gleiche bestimmte Werte und Restwerte. | Budget-, Modell- und MutationCondition-Fälle |
| SPEC-401 Nr. 1 e), SPEC-457 Nr. 5: DATE, DATETIME, ENUM als registrierte Objektattribute | Typgerechter Ausdruck erreicht den gebundenen Handler; gespeicherte Werte erneut gelesen. Fremde Konstante wird regulär bei der Übergabe abgewiesen. | ObjectCommandCheckTest, ObjectCommandLiteralUpdateTest |
| SPEC-460 Nr. 3 c), 9: produktive berechnete Sammlung, Datumswert und Policy-Zeitbedingung | Geladener und wieder geladener Ergebniswert im regulären PostgreSQL-Pfad. | MultiRelationPathDurchstichTest, NeuberechnungTest, TenantPolicyRuleDurchstichTest |

Die Grenzfälle verletzen je eine Eingabeform oder einen Typ beziehungsweise beobachten die bedingte fachliche
Wirkung. Die tatsächliche unabhängige Verifikation des Lieferstands hält die bisherigen Belegketten von 377,
545 und 289. Die Diagnose- und Prüfnachweise beziehen sich auf die tatsächlichen regulären Ausgänge.

Der Code-Review auf `43a88e2c2` veranlasst gezielte reguläre Orakelergänzungen: `EvaluatorPositionObservationTest`
hält alle neuen Literalarten und ihre leeren Lesepositionsmengen; `MutationConditionReaderTest` beobachtet bestimmte
und offene innere Restwerte mit portablen und nicht portablen Sammlungen sowie Datum; `RulePackageReaderTest` hält
camelCase am Wirkungsziel samt Formabweichung. `EvaluatorTest` und `RuleCheckerTest` prüfen die Zahlenmischung bei
`in` in beiden Richtungen. Der KDoc-Zeilenumbruch berichtigt ausschließlich die Form.

Die regulären Reader-Fälle kontrastieren die tatsächlich noch für Typ- und Relationskennungen geltende enge
Namensform mit gültigen Attribut-/Quellnamen. `ModelCaseRecordsTest` prüft die vollständigen deklarierten
ENUM-Wertelisten der Datensatzarten an unverändertem Modellprüfer sowie je `state`, `offerId`, `relationTypeId`
gleichen, anderen und fehlenden Wert. Eine falsche Prüffall-Erwartung am tatsächlich vorhandenen gleichen Wert
liefert den tatsächlichen regulären Prüfausgang und `passed=false`. Die bestehenden besonderen Abnahmepflichten
werden durch diese normalen Wertfälle geprüft; die weitergehende Bewertung des Nachweises führt der Verifier.

### Ergänzender technischer Prüfumfang (2026-12-21)

Architect und unabhängiger Reviewer haben einen zusätzlichen Nachweis der gebauten Namens-, Domänen- und
Datensatzwertrelationen geprüft. Der
[Vor-Bau-Review](../../../reviews/2026-12-21-slice-308-konstruktiver-nachweis-entwurf-review.md)
benennt die vollständige Initialisierung der tatsächlichen Muster- und Feldquellen sowie die Rückgabebrücken bis
zum tatsächlichen Prüfresultat. Die regulären Reader-Fälle prüfen zusätzlich die Namenslängengrenze der drei
Attributquellen und des Wirkungsziels. Der ergänzende Prüfumfang ist am integrierten Stand mit der vorhandenen
JVM-Formprüfung aus 289 gebaut und ausgeführt. Die unabhängige
[Gesamtverifikation](../../../reviews/2026-12-21-slice-308-konstruktive-verifikation-gesamt.md) bestätigt
alle sechs konkreten technischen Kausalaussagen. Nach dem gemeinsamen
[Review R2](../../../reviews/2026-12-21-slice-308-adr-0149-spec-review-r2.md) hat der Operator am 21.12.2026
[ADR-0149](../../adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) und die Spezifikation R2
ausdrücklich angenommen. Die sechs besonderen Aussagen in §2 folgen der angenommenen Nachweisform.
Die [E2E-Verifikation](../../../reviews/2026-12-21-slice-308-e2e-verifikation.md) und der gezielte
unabhängige Tagabgleich veranlassen die acht reinen KDoc-Zuordnungskorrekturen in `b27330886`.
Sie lassen Testorakel und Produkt unverändert; die endgültige Abnahme fährt beide E2E-Targets erneut.

| Schreibpfad | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/process-proof/ExpressionProofPolicy.java` | neu | Der geschlossene ausgewählte JVM-Formkreis hält die tatsächlichen Muster, Enum-Domäne und drei Datensatzwerte bis zum regulären Ergebnis, einschließlich Wertträgern und Kotlin-Brücken. |
| `tools/repo/process-proof/ExpressionNeutralFixtures.java`, `fixtures/NeutralExpressionForms.java` unter dem Werkzeugpfad | neu | Unabhängig festgelegte neutrale Anzeigeformen belegen Empfänger, Deskriptor, Datenposition und Rückgabeverbrauch im tatsächlichen Formvergleich. |
| `build.gradle.kts`, `tools/repo/process-proof/ProofInput.java`, `JvmShapes.java`, `ProcessProofFitness.java`, `tools/repo/process-proof.sh` | update | Gebaute Hauptartefakte von `blf-rules` und `blf-policy` ergänzen, Auswahl und Neutralformen an den bestehenden Lauf binden. |
| `tools/repo/process-proof/soll*.tsv` | update | Tatsächliche Formen der integrierten Hauptartefakte beider JDKs anhand des unabhängig geprüften fachlichen Quellen- und Konsumpfads festlegen. |
| `repo.mk`, `harness/README.md`, Sensorbeschreibung zu `process-proof-check` unter `harness/sensors/` | update | Bestehende Gate-Bindung um den ergänzenden Formkreis erweitern und den tatsächlich ausgeführten Sensorvertrag dokumentieren. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-528](../done/slice-528-objektbefehle-eines-prozesses-anbinden.md)
und [slice-564](../done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md)
liegen auf dem Hauptzweig in `done/`. Die Durchstichdateien `MultiRelationPathDurchstichTest.kt` und
`NeuberechnungTest.kt` aus 564 sind damit integriert. Die Listenwerte und Mehrfachpfade aus
[slice-285](../done/slice-285-mehrfachpfade-und-listen-in-regeln-auswerten.md) liegen auf dem Hauptzweig.

Beim Anspruch hält der Implementer von 308 in §3 den Hauptzweigstand und für jeden laufenden Slice Zweig,
Verantwortlichen, geprüften Zweigstand sowie Schreibpfade aus Plan und Lieferdiff fest. Die Verantwortlichen von
377 und 545 bestätigen für ihren jeweiligen Abnahmestand die reservierten Produkt-, Fixture- und Testdateien
einschließlich ausstehender Änderungen. Für 377 umfasst der geprüfte Kotlin-Diff `ModelPath.kt`, `ModelRelations.kt`,
`ModelPathDecisionTest.kt` und `ModelRuleReadingTest.kt`. Eine vorgesehene Änderung an `ModelPackageReader.kt`
sperrt den Start von 308. Der Abgleich erfasst auch bei 545 die in §2 benannten Prüfträger und den Schreibpfad des
Objektbefehls. Eine gemeinsame Produkt-, Test- oder Fixture-Schreibdatei sperrt den Start. Der jeweils
Verantwortliche meldet den Pfad einer neuen Abnahmeforderung vor dem ersten Schreibzugriff an den von 308.
Dieser gleicht die Änderungen beider Lieferumfänge erneut ab und hält bei einer Überschneidung nach §4 an.

Bis 377 und 545 mit ihrer jeweiligen bestätigten Closure auf dem Hauptzweig liegen, arbeitet 308 auf dem eigenen
Zweig an disjunktem Produktionscode und bereitet dort seine Nachweise vor. Die Fall- und Sensoränderungen
erstellt und committet 308 erst nach Übernahme beider integrierter Stände, wie in §5 festgelegt.

**Rückführungen**

- `in-progress` → `next`: Die gemeinsame Typ- oder Wertrepräsentation braucht einen eigenen Lieferwert.
- `in-progress` → `open`: Ein laufender Slice benötigt dieselbe Produkt-, Fixture- oder Testdatei, dieselbe
  Dokumentationsstelle steht zur gleichzeitigen Änderung an oder der Nachweis benötigt unintegrierten Code eines
  anderen Slice. Bei dieser Feststellung hält 308 vor der kollidierenden Änderung an.
- `in-progress` → `open`: Das benötigte Eingabe- oder Ergebnisformat ist im Produktaufbau nicht bindbar.

## 5. Closure-Trigger

377 und 545 gehen vor 308 nach `main`. 377 §7 und 545 §7 müssen die vollständige Abnahme
einschließlich des in 377 als V-2 und in 545 als F-1 geführten offenen Punkts am jeweiligen Lieferstand belegen.
308 hält deren Beleganker und den gemeinsamen Hauptzweigstand in §7 fest.

Nach Integration beider Slices übernimmt der Implementer von 308 diesen Hauptzweigstand und prüft, dass die
Target-Zeilen und Sensorbeschreibungen die Aussagen beider Slices tragen. Auf dieser Fassung ergänzt er in
den Zeilen für `make test` und `make e2e-embedded` die Zusagen aus 308, in den zugehörigen Sensoren die
Absätze zu den Ausdrücken und den Mehrfachpfaden. Jeder geänderte Fall kommt nach AGENTS.md §4 im selben
Commit wie die zugehörige Target-Zeile und Sensorbeschreibung. Für den Handlerfall kommt im selben Commit
der Absatz zu `properties` in `docs/user/regelpakete.md` nach §2 mit.

Auf dem endgültigen gemeinsamen Lieferstand führt 308 den neuen Handlerfall aus. Die aus dem Paket ausgewerteten
drei Literale erreichen den gebundenen Handler mit den auf diesem Stand geltenden Port- und Beleganforderungen.
Belegt sind `APPLIED` und die drei Attribute am erneut gelesenen Objekt. §7 nennt den tatsächlich ausgeführten
Handlerpfad, Testeinheit, Stand und Ausgang. Der Lauf der Paketprüfung belegt die schemafremde Enum-Konstante
nach §2. Nach dem letzten Merge von `main` erzeugt 308 die Matrix und führt die Läufe aus §2 einschließlich
der E2E-Targets auf dem Lieferstand durch. Stempel schreiben allein ihre Prüfeinheiten.
Die Verifikation prüft die Auswirkungen der Änderungen von 308 auf die belegten Aussagen von 377 und 545,
insbesondere auf die gebundene Relationsauswertung und den Schreibpfad des Objektbefehls. §7 nennt je Aussage den
Beleg und seinen Stand. Braucht eine betroffene Aussage einen erneuerten Nachweis, wartet der Merge von 308 auf
dessen Bestätigung am gemeinsamen Stand.

Die sechs in §2 benannten besonderen technischen Kausalaussagen tragen die vollständigen konstruktiven
Nachweisketten nach SPEC-460 Nr. 12 einschließlich aller dort geforderten tatsächlichen fachlichen
Wert-, Typ-, Form- und Ergebnisbeobachtungen und konkreten neutralen technischen Formbelege. Der vollständige
bisherige Prozessformkreis und die Ortsregeln nach SPEC-082 sowie die tatsächlichen regulären Katalog- und
Prozesswirkungen aus 289 bleiben am gemeinsamen Lieferstand verifiziert. Die unabhängige Verifikation bestätigt
alle sechs Kausalaussagen und den Erhalt der gebundenen Belegketten von 377, 545 und 289; die übrigen
Kausalbeleg-, Rotbeleg-, Sicherheits-, Fach-, Integrations-, E2E- und Release-Pflichten bleiben verbindlich.

Der produktive Pfad und sein PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine leere Sammlung könnte in einer Bedingung wie ein fehlender Wert behandelt werden.
  **Ausgang:** bei Closure.
- Die Länge eines Monats oder eine Zeitumstellung könnte die Anzahl voller Einheiten verändern (aus
  [slice-309](../done/slice-309-datums-regelausdruecke-anbinden.md) §6).
  **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

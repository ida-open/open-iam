# Slice slice-375: Fehlende Argumente, gelesene Werte und unvollständige Anfragen der Policy angleichen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) ·
[ADR-0134](../../adr/0134-registrierte-adapterlaeufe-je-vertragsfall.md).

**Berührte Spec-Stellen:** `SPEC-385` Nr. 3, Nr. 4 und Nr. 7 c) · `SPEC-460` Nr. 1, Nr. 7 a) und Nr. 10 a), c) ·
`SPEC-382` Nr. 1 c), g), h), Nr. 5 f) und Nr. 8 · `SPEC-384` Nr. 2 d) und Nr. 6 b) · `SPEC-041` g) (3) ·
`SPEC-440` Nr. 2 c) und Nr. 4 e) · `SPEC-545` Anm. 12 Nr. 2 b), 3, 4 und 5 · `SPEC-126` (Existenzaussagen).
Die Form der Vorhandenheit von Identität und Ziel in `SPEC-382` Nr. 1 c) und h) legt der Architect in 237921f63
fest (Review F-5).

**Verantwortlich:** Codex (Implementer), Zweig slice-375.

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Auswertung einer `condition` folgt bei einem fehlenden Argument und bei einem aus der Sicht gelesenen
`DECIMAL` den festgelegten Stellen (slice-558 §3, F34 und F35):

- `SPEC-385` Nr. 4: Ein fehlender Wert reicht durch jede Funktion bis zum Ergebnis der Bedingung, außer durch
  `exists`, `isNull` und `coalesce`, auch geschachtelt; `isNull(eq(rank, 1))` und `coalesce(eq(rank, 1), true)` sind
  wahr (`SPEC-460` Nr. 10 a) und c)), E80 wird rot.
- `SPEC-460` Nr. 7 a): Die Grenze von 38 Stellen gilt allein für Ergebnisse von Funktionen; ein gelesener `DECIMAL`
  wird exakt gelesen und verglichen, `checkDigits` am gelesenen Wert entfällt, Q6 wird rot.

Dazu antwortet die Policy auf drei Anfragen, die etwas nennen, was Sicht oder Frage nicht tragen, nach den
festgelegten Stellen (slice-558 §3, F38 bis F40; Ziel, Zustandsraum und Herkunft in
[slice-378](../done/slice-378-antwort-der-policy-auf-unvollstaendige-anfragen-festlegen.md) §1): eine Identität, die im
Mandanten der Anfrage nicht vorhanden ist (`SPEC-382` Nr. 1 c) und Nr. 8, `POL-CT-24`, E07 wird rot); `explicit`
außerhalb von `attribute.*` und `relation.*` und eine Relationsfrage ohne `relationTypeId` oder `targetId` lassen sich
nicht bilden (`SPEC-382` Nr. 1 h) und Nr. 8, `POL-CT-25`, `SPEC-385` Nr. 7 c), E35 wird rot); ein Ziel, das im
Mandanten der Anfrage nicht vorhanden ist, verweigert jede Umsetzung (`SPEC-382` Nr. 1 h)).

Der Architect präzisiert in `SPEC-382` Nr. 1 c) und h), welchen Typ das Objekt mit der angegebenen Kennung haben muss:
`identity` für die Identität und den Zieltyp der Relationsart für das Ziel. Die Typgegenproben stehen in Matrix C-Typ.

Der Slice gleicht Code und Fälle in `blf-policy`, `PolicyRequest` in `blf-api` und die Policy-Vertragsfälle im Testkit
an diese Stellen an.

**Erweiterung nach dem Code-Review (2026-12-19, F-1 und F-3 des
[Reviews](../../../reviews/2026-12-19-slice-375-review.md)):**

- Erzeuger von Fragen: Weil `PolicyRequest` eine Relationsfrage ohne `targetId` nicht mehr bilden lässt, darf kein
  Erzeuger von `Question` sie stellen. `ObjectRelationWriter.removal` stellt bei einer unbekannten Relation
  (`deleteRelation` mit nicht vorhandener `relationId`, `update` mit einer `removeRelations`-Kennung, die nicht an
  der Quelle hängt) keine Frage `relation.delete`; die Existenzaussage entscheidet allein die Typentscheidung
  `object.read` auf `ALL_OF_TYPE` des Quelltyps (`SPEC-440` Nr. 4 e) und Nr. 2 c), `SPEC-126`). Die Suche nach
  jedem Erzeuger steht in §3.
- Engine: `SPEC-460` Nr. 7 a) gilt nach Nr. 1 auch für Regeln. `Evaluator` prüft die Stellen nicht mehr an jedem
  Knoten, sondern allein `NumericExpressions` an berechneten Werten; `NumericExpressions.extremum` reicht ein Argument
  von `min` und `max` ohne Stellenprüfung durch.

**Vertragslauf der ausgelieferten Policy (F-2, Operatorentscheidung vom 2026-12-20):** Das Testkit bindet zwei Instanzen
von `TenantModelPolicy` an denselben Modellkatalog und dieselben Objekte je Mandant. Die vom Testkit angebotenen Fälle
laufen über `PolicyContract.run`. Der Bericht von `make contract-test` weist ihren Ausgang unter `blf-policy` aus.

**Übernimmt:** [slice-378](../done/slice-378-antwort-der-policy-auf-unvollstaendige-anfragen-festlegen.md) —
Zusammenlegung vom 2026-12-19 bei der Einsortierung nach
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) (Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md)): Beide ändern `ModelEvaluation` und
`ModelDecisionTest` unter derselben Matrix der Auswertung; zusammen berühren sie elf Dateien (Messung in §3).

Übernommen aus [slice-364](../done/slice-364-ausdruecke-und-werte-des-modells-angleichen.md) §6 (Code-Review
F-5): `SPEC-460` Nr. 10 a) sagt allen Funktionen außer `exists`, `isNull` und `coalesce` ein fehlendes Ergebnis zu,
wenn ein Argument fehlt. `ExpressionValues` liefert es allein für Rechen- und Textfunktionen und `if`
(`YIELDS_MISSING`). Vergleich (`eq`, `ne`, `lt`, `le`, `gt`, `ge`), Logik (`and`, `or`, `not`) und `containsItem` mit
fehlendem Argument bleiben unbestimmt, also ist `isNull(eq(x, fehlend))` unbekannt statt wahr. Die Spezifikation ist
das Zielbild, und `SPEC-385` Nr. 4 bestätigt Nr. 10 a): Der Code folgt für jede dieser Funktionen, auch für die
Typen, die slice-364 neu annimmt (`UUID`, `DATE`, `ENUM`, Listen aus Zahlen), und der Kommentar an `YIELDS_MISSING`
nennt die Stelle, die die Menge trägt.

Herkunft: [slice-330](../done/wave-011-testabdeckung/slice-330-laden-und-auswerten-des-berechtigungsmodells-belegen.md)
§6 (Verifikation
r6, Auflage A-2). Abweichung A1: `isNull(eq(rank, 1))` und `coalesce(eq(rank, 1), true)` mit fehlendem `rank` ergeben
`DENY`, wo `SPEC-385` Nr. 4 `ALLOW` sagt; die Mutation E80 bleibt grün. Lücke: Der Code prüft jeden gelesenen Wert auf
38 Stellen (`checkDigits`) und ergibt `FAILED`; die Mutation Q6 bleibt grün.

**Zustandsraum:** Die Schachtelungsmatrix aus slice-330 §3 mit 14 inneren Funktionen unter `isNull`, `coalesce(innen,
x)`, `coalesce(x, innen)` und `not`, je in den Ständen vorhanden, fehlt, unbestimmt und Fehler. slice-330 prüft 182
Zellen und nimmt die 42 Zellen „fehlt“ unter `isNull` und `coalesce` aus (3 × 14). Dieser Slice gibt diesen 42 Zellen
ihre Erwartung nach `SPEC-385` Nr. 4. Für den gelesenen `DECIMAL` sind es die Stände 38 und 39 Stellen, je unter
Vergleich, Rechenart und `isNull`.

**Bündelung:** Beide Punkte liegen in der Auswertung von `ModelEvaluation` unter `SPEC-460`, und ihre Fälle stehen
in derselben Matrix.

**Gleichlauf mit dem Änderungsvergleich:** Der Wächter gegen Änderungen zu eigenen Gunsten wertet Bedingungen in
`MutationConditionReader` aus;
[slice-391](../done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md) legt in seiner
Frage 1 fest, ob dieser die Auswertung aus `ModelEvaluation` mitbenutzt. Mitbenutzt: Jede Änderung dieses Slice an der
Auswertung wirkt auch im Wächter, die Fälle von slice-391 laufen mit, und ein roter ist eine Plan-Änderung. Nicht
mitbenutzt: Dieser Slice gleicht `MutationConditionReader` im selben Diff an, mit einem Fall je geänderter Zelle durch
`RightsChangeGuard.check`. Betroffen sind das fehlende Argument unter `exists`, `isNull` und `coalesce` und
die Grenze von 38 Stellen für gelesene Werte (`checkDigits`); ob der Vergleich diese Prüfung führt, legt Frage 1 von
slice-391 fest.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Operatoren, Funktionen oder Typen des Profils —
  [slice-364](../done/slice-364-ausdruecke-und-werte-des-modells-angleichen.md).
- Der Vertragslauf liest `principal.principalId`. Die drei spezifizierten Principalnamen mit Großbuchstaben passieren
  die Namensprüfung der Ausdrucksquelle. Die Auswertung ihrer Werte in weiteren Kombinationen bleibt Gegenstand von
  [slice-366](../in-progress/slice-366-principal-quellen-im-modellausdruck-belegen.md).
- Keine Prüfung der Anfrage beim Aufrufer der Policy über die Erzeuger hinaus, die eine nicht mehr bildbare Frage
  stellten (Erweiterung oben) — der Slice legt die Antwort der Policy fest; welche Fragen ein Aufrufer sonst stellt,
  ist nicht Gegenstand.
- Kein Aufwand der Relationsauswertung —
  [slice-377](../done/slice-377-wege-und-aufwand-der-relationsauswertung-angleichen.md).
- Keine Zelle der Schachtelungsmatrix außer den 42 — die übrigen 182 belegt slice-330.
- Das Lastenheft bleibt außerhalb des Slice. Die Form der Vorhandenheit konkretisiert den technischen Vertrag aus
  `SPEC-382` für die Lesesicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Fehlendes Argument: Die 42 Zellen „fehlt“ unter `isNull`, `coalesce(innen, x)` und `coalesce(x, innen)` tragen
      in `ModelConditionNestingTest` ihre Erwartung nach `SPEC-385` Nr. 4 mit Spec-Stelle; die Ausnahme im Fall
      entfällt, und er prüft 224 Zellen gegen die Zahl. Der Code folgt `SPEC-385` Nr. 4, E80 ist rot, jedes Glied der
      geänderten Bedingung ist einzeln mutiert in einem eigenen Arbeitsbaum (`AGENTS.md` §6). Je eine Zelle unter
      `isNull` für Vergleich, Logik und `containsItem` mit fehlendem Argument (Übernahme aus slice-364 in §1) folgt
      derselben Stelle, im Entscheid und im Änderungsvergleich.
- [x] Gelesener `DECIMAL`: Fälle zu 38 und 39 Stellen aus der Sicht unter Vergleich, Rechenart und `isNull`, je mit
      Erwartung nach `SPEC-460` Nr. 7 a) zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell): `checkDigits` am gelesenen Wert
      entfällt, ein Fall mit 39 Stellen liest und vergleicht exakt, Q6 ist rot. In der Engine (`SPEC-460` Nr. 1) liest
      ein Fall einen `DECIMAL` mit 39 Stellen innerhalb von `precision` und reicht ihn durch `if`, `coalesce`, `min` und
      `max` ohne `EVALUATION_ERROR`; ein daraus berechneter Wert über 38 Stellen bleibt `EVALUATION_ERROR`. Die
      Stellenprüfung am Knoten und am Ergebnis von `min`/`max` ist je einzeln mutiert und rot.
- [x] Unvollständige Anfragen: `POL-CT-24` und `POL-CT-25` stehen im Testkit nach `SPEC-382` Nr. 8 und laufen gegen
      das gebundene Double und das Verbraucher-Beispiel; gegen `TenantModelPolicy` stehen gleichwertige Fälle mit
      Aufbau und Orakel der Tabelle in `SPEC-382` Nr. 8 in `TenantModelPolicyTest`. Der vollständige Lauf von
      `PolicyContract.run` meldet für `blf-policy` dieselben Fallkennungen wie für das Double und je Fall `PASS`.
      Die Matrix zählt jeden registrierten Fall einmal, wenn alle Umsetzungen nach
      [ADR-0134](../../adr/0134-registrierte-adapterlaeufe-je-vertragsfall.md) bestanden haben. Fehlende, mehrdeutige
      und fremde Ausführungen sind Befunde der zugehörigen Berichtszeilen.
      Kein Erzeuger von `Question` stellt eine Frage, die `PolicyRequest`
      abweist: Je Weg der Matrix D in §3 ein Fall über `ObjectComponent` mit `DefaultAuthorizationStep` und
      `TenantModelPolicy`, rot unter seiner Mutation. Je Zelle der Matrix aus §1 von slice-378 ein Fall zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) mit genau einer Erwartung nach
      `SPEC-382` Nr. 1 c) oder h), unter einer Erlaubnis und einem Verbot; E07 und E35 sind rot; jedes Glied der
      geänderten Bedingungen ist einzeln mutiert in einem eigenen Arbeitsbaum. Je Zelle der Matrix C-Typ in §3 ein Fall,
      rot unter `FIND-OHNE-TYP` bzw. `ZIELTYP-AUS-RESSOURCE`.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` grün; die Closure fährt die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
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
| `spec/specification.md` (Stellen im Kopf) | update | Der Architect präzisiert die Typbindung in `SPEC-382` Nr. 1 c) und h) (237921f63). Die übrigen Festlegungen aus slice-558 (F34, F35, F38 bis F40) binden die Umsetzung. |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelEvaluation.kt` | update | Lesung: `ModelRules.inputs` verweigert schon eine Identität und ein Ziel, die die Sicht des Mandanten nicht führt (`view.find … ?: return null`), also `SPEC-382` Nr. 1 c) und h) ohne Änderung; die eigene Zeile der Relationsfrage ohne Art oder Ziel entfällt: `PolicyRequest` lässt sie nicht mehr bilden, und eine nicht registrierte Art verweigert das Lesen des Ziels (`targetType ?: return null`); die Mutation der Zeile blieb als gleichwertig grün |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ExpressionValues.kt` | update | Ein fehlendes Argument ergibt in jeder Funktion außer `exists`, `isNull` und `coalesce` ein fehlendes Ergebnis (`SPEC-460` Nr. 10 a)); die Menge `YIELDS_MISSING` entfällt, an ihre Stelle tritt die Menge der drei (`DETERMINING`), die auch der Vergleich liest. `checked` prüft je Knoten allein die Wertgröße (`SPEC-385` Nr. 6); die Stellen prüft `NumericExpressions` an jedem berechneten Wert. `min` und `max` liefern ein Argument unverändert, auch nach `DECIMAL` gewandelt, ohne Stellenprüfung (`SPEC-460` Nr. 7 a)) |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/TenantModelPolicy.kt` | update | `decide` gibt das `DENY` aus `ModelRules.decide` mit dem Stand zurück. `deleteTenant` entfernt die Festlegungen über die gebundene Katalogablage. `POL-CT-11` prüft die Mandantentrennung und die wiederholte Löschung |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/MutationCondition.kt` | update | slice-391 Frage 1 ist „Mitbenutzung: ja“ (dort §3): Änderungen an `ExpressionValues` wirken im Vergleich mit. Eigene Stellen bleiben: Der Reader ruft `checked` für gelesene Werte selbst (Lesen der Quelle), entscheidet in `evaluate` neben einem offenen Teil über das fehlende Argument und in `logical` über `and` und `or`; beide ergeben bei einem fehlenden Argument ohne unbestimmtes ein fehlendes Ergebnis |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Authorization.kt` | update | `PolicyRequest` weist die unbildbaren Anfragen ab (`IllegalArgumentException`); `explicit` hängt an der Aktion, also prüft `PolicyRequest`, nicht `Resource` |
| `tools/repo/ports/signaturstand.txt` | update | Textstand nach geänderter `blf-api` (`make port-signaturen-schreiben`); den Textstand ändert auch slice-528, also entsteht er nach dem letzten Merge von `main` in den Zweig neu, nie von Hand gemischt |
| Aufrufer von `PolicyRequest` im Hauptquelltext (Gruppe, ein Grund): `blf-policy` `ModelCaseReader.kt`, `blf-security` `DefaultAuthorizationStep.kt`, `blf-testing` `PolicyEntryCases.kt`, `PolicyRequests.kt`, `PolicyShapeCases.kt` | read | Kein Aufrufer darf eine Anfrage bilden, die die neue Prüfung abweist; bildet einer sie, ist das ein Befund vor dem Code und keine stille Anpassung. `DefaultAuthorizationStep.kt` ändert der Slice nicht, er liegt in `blf-security` (slice-570) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PolicyContract.kt`, `PolicyIsolationCases.kt` | update | `POL-CT-24` und `POL-CT-25` in `PolicyIsolationCases.kt` (beide hängen am Mandanten der Anfrage); `PolicyContract.run` legt je Fall die Identität der Anfragen in A und B an, weil jede Umsetzung eine Identität verweigert, die der Mandant nicht führt (`SPEC-382` Nr. 1 c)), und die Fälle sie bisher nicht anlegen |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PolicyRequests.kt`, `PolicyEntryCases.kt` | update | `IDENTITY_ID` wird eine Objektkennung (UUID), weil die Identität ein Objekt des Mandanten ist; `POL-CT-07` legt das Ziel seiner Relationsfrage an (`SPEC-382` Nr. 1 h)) |
| `blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryPolicy.kt`, `PolicyDefect.kt` | update | Das gebundene Double verweigert Identität und Ziel, die die Sicht des Mandanten nicht führt; je Prüfung eine eingespielte Verletzung (Identität bzw. Ziel nicht geprüft) |
| `blf/testing/blf-testing/verbraucher/src/test/kotlin/beispiel/BeispielPolicy.kt` | update | Die eigene Umsetzung des Verbraucher-Beispiels besteht dieselben Fälle; ihre Liste nennt `POL-CT-24` und `POL-CT-25` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ContractGateTest.kt`, `PolicyViolationTest.kt` | update | Katalog der Vertragsfälle und die eingespielten Verletzungen; die roten Fälle je Verletzung nach dem Lauf |
| `blf/ports/blf-api/src/test/kotlin/io/github/pt9912/openiam/blf/api/PolicyRequestTest.kt` | create | Bilden einer `PolicyRequest` je Aktionsart mit und ohne `explicit` und je fehlender Angabe der Relationsfrage (`SPEC-382` Nr. 1 h)) |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelFixture.kt` | update | Attribut `total` (`DECIMAL`, `precision` 45) am Dokument für gelesene Werte über 38 Stellen innerhalb von `precision` |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelConditionNestingTest.kt` | update | 42 Zellen „fehlt“; die Zahl 182 im Fall wird 224 |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelDecisionTest.kt` | update | Der Fall „Relationsfrage ohne bekanntes Ziel wird nicht erlaubt“ (`DENY` oder `FAILED`) geht in den Fall mit genauer Erwartung in `ModelInputDecisionTest.kt` auf (Fall → Ziel); die Klasse bleibt unter der Schwelle von `make solid-check` (`MAX_LINES_PER_CLASS`) |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelInputDecisionTest.kt` | create | Fälle zu fehlendem Wert in geschachtelten Funktionen, zu 38 und 39 Stellen und zu den Zellen der unvollständigen Anfragen; eigene Klasse, weil `ModelDecisionTest.kt` mit ihnen die Schwelle von `make solid-check` überschritt (erster Lauf von `make gates`). Die Mutationen liefen, als die Fälle noch in `ModelDecisionTest.kt` standen; ihr Wortlaut ist unverändert; Matrix C-Typ (Objekt anderen Typs unter `identityId` bzw. `targetId`); KDoc der Fälle zum gelesenen `DECIMAL` nennt `isNull` nicht mehr unter den durchreichenden Funktionen (Review F-4) |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/TenantModelPolicyTest.kt` | update | Zellen der unvollständigen Anfragen über die Policy des Mandanten |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/MutationConditionMatrixTest.kt`, `MutationConditionReaderTest.kt`, `ChangeEvaluationGuardTest.kt` | update | Änderungsvergleich: die Zellen mit fehlendem Argument in B1, B2, neben einem offenen Teil und unter `eq` im Leser folgen `SPEC-460` Nr. 10 a), der gelesene `DECIMAL` mit 39 Stellen ist ein Wert; je Zelle unter `isNull` (Vergleich, Logik, `containsItem`) und für den gelesenen `DECIMAL` ein Fall durch `RightsChangeGuard.check` in `ChangeEvaluationGuardTest.kt`, das die Zellen des Wächters über das Delta führt (DoD Punkt 1 „im Entscheid und im Änderungsvergleich“). `RightsChangeGuardTest.kt` ändert sich nicht |
| `blf-testing` (Testaufbau der Modellpakete und `ContractGateTest`) | update | Je Fall ein eigener Modellbestand, zwei Policy-Instanzen, echte Entscheidungen, Modelldaten getrennt je Mandant. Die Port-Berichte werden je Adapter geprüft. |
| `TenantModelPolicy.deleteTenant` und gebundene Katalogablage | update | `POL-CT-11` beobachtet den Zugriff vor und nach wiederholter Entfernung der Policy-Festlegungen eines Mandanten. |
| `docs/developer/bauen-und-testen.md` | update | Öffentlicher Vertrag des Testkits: Identität der Anfragen als Objekt des Typs `identity`, Ziel der Relationsfrage vom Typ der Ressource, `POL-CT-24` und `POL-CT-25`; die Relationsart der Fälle verbindet Objekte desselben Typs, ihr Zieltyp ist der Typ der Ressource (Form der Vorhandenheit nach 237921f63) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/contract-test.md` | update | Bindung der Unit-Fälle zu Policy-Fragen, fehlenden Argumenten und Dezimalwerten sowie zur Relationsentfernung am Objektport |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectRelationWriter.kt` | update | Review F-1: `removal` stellt `relation.delete` allein mit gefundener Relation; ohne sie entscheidet die Typfrage `object.read` auf `ALL_OF_TYPE` (`SPEC-440` Nr. 4 e), Nr. 2 c), `SPEC-126`). Diff allein in `removal`; slice-528 ändert in derselben Datei `INSERT_VIOLATIONS` |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/Evaluator.kt` | update | Review F-3: `ExpressionBudget.value` prüft allein die Wertgröße; die Stellen prüft `NumericExpressions` an berechneten Werten (`SPEC-460` Nr. 7 a), Nr. 1) |
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/NumericExpressions.kt` | update | Review F-3: `extremum` liefert das gewählte Argument, auch nach `DECIMAL` gewandelt, ohne Stellenprüfung |
| `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/DecimalListEvaluationTest.kt` | update | Der Fall „38 Stellen können ins Ziel geschrieben werden, 39 überschreiten die Ausdrucksgrenze“ prüft gelesene 39 Stellen und ein Literal mit 39 Stellen als `EVALUATION_ERROR`; nach `SPEC-460` Nr. 7 a) sind beide kein berechneter Wert. Er geht in einen Fall mit der Matrix E auf (Fall → Ziel) |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ModellWelt.kt` | update | Der Objektport bekommt einen Relationsspeicher und die Welt eine Ablage von Objekten und Relationen, damit `deleteRelation` und `update` mit `removeRelations` über `DefaultAuthorizationStep` und `TenantModelPolicy` laufen |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ModellRelationEntfernenTest.kt` | create | Matrix D: Entfernen einer unbekannten Relation über den Objektport mit der Policy des Mandanten |
| `blf/testing/blf-model-tests/src/test/kotlin/io/github/pt9912/openiam/blf/model/NumericExpressionsTest.kt` | update | Review F-3: Der Fall „jedes DECIMAL-Ergebnis haelt die 38 Stellen“ erwartet für `min` und `max` das gewählte Argument mit 39 Stellen statt `EVALUATION_ERROR`; eine Rechnung auf diesem Ergebnis bleibt ein Fehler (`SPEC-460` Nr. 7 a)) |
| `blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryObjectCommands.kt` | update | Das Double der Objektports folgt Matrix D: Eine fehlende oder fremde Relation einer deklarierten Art beantwortet allein das Lesen des Quelltyps, ohne vorher `relation.delete` zu verlangen; bei nicht deklarierter Art bleibt die Reihenfolge |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ObjectRelationWriteScenarios.kt` | update | `OCP-SC-09` erwartete für eine fehlende Relation mit Lesen des Typs und ohne `relation.delete` `ACCESS_DENIED`. Nach `SPEC-440` Nr. 4 e), `SPEC-126` und `SPEC-382` Nr. 1 h) ist es `OBJECT_NOT_FOUND`; dazu der Stand „`relation.delete` ohne Lesen“ mit `ACCESS_DENIED`. Rot am Kern vor der Angleichung, das Double danach angeglichen |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ObjectWriteScenarios.kt` | update | Das Szenario zu `removeRelations` mit unbekannter oder fremder Kennung bekommt den Stand „Lesen des Typs, `update`, kein `relation.delete`“ mit `OBJECT_NOT_FOUND`; die Mutation `LOESCHRECHT-ZUERST-UPDATE` am Double blieb ohne ihn grün |

**Messung gegen den Ist-Stand am Start (2026-12-19, `main` auf 19b9dbe8a):**

- Die Messung der Zusammenlegung (Block unten) ergibt weiter elf Dateien.
- `checkDigits` ruft in `blf-policy` allein `ExpressionValues.checked`; `checked` rufen `ModelEvaluation` (gelesener
  Wert) und `MutationCondition` (Literale und gelesene Werte). Außerhalb von `blf-policy` liegt `checkDigits` in
  `blf-model` (`NumericExpressions.kt`), am Start auch mit einem Aufruf aus `Evaluator` in `blf-engine`.
  Die Erweiterung aus F-3 in §1 umfasst beide Dateien und die Randfälle in Matrix E.
- `YIELDS_MISSING` ist Rechenart, Text und `if`; Vergleich, Logik und `containsItem` fehlen (Übernahme aus slice-364).
- `ModelConditionNestingTest` prüft 182 Zellen (`assertEquals(182, checked)`); die Ausnahme der Stände „fehlt“ unter
  `isNull` und `coalesce` steht in den Hüllen (`Wrapper`) als Erwartung `null` für den Stand `FEHLT`.
- `POL-CT-24` und `POL-CT-25` stehen in der Spezifikation und nirgends im Quelltext. `POL-CT-20` bis `POL-CT-23` fehlen
  im Testkit ebenso; sie sind nicht Gegenstand dieses Slice.
- `PolicyRequest` hat heute keinen `init`-Block; `Resource` prüft allein die Passung von Art und Typ.
- Fälle im Bestand: `ModelDecisionTest` 35, `TenantModelPolicyTest` 22, `MutationConditionReaderTest` 15,
  `MutationConditionMatrixTest` 10, `RightsChangeGuardTest` 21, `ContractGateTest` 11, `ModelConditionNestingTest` 1
  (`grep -c "@Test"`).
- Keine dieser Dateien ändert ein Slice in `in-progress/` (slice-528: `blf-api` `Process.kt`, `ProcessCandidates.kt`,
  `Catalog.kt`, Engine, Prozess, Durchstich; slice-557: `blf-persistence-postgresql`). Gemeinsam sind allein die
  erzeugten Stände `tools/repo/ports/signaturstand.txt`, `docs/developer/spec-abdeckung.md` und `stempel/`.

- Vor dem Code: §3 trägt die Matrix der 42 Zellen, der Stände des gelesenen `DECIMAL` und der unvollständigen
  Anfragen (Zustandsraum in §1 von slice-378) mit der Erwartung je Zelle und ihrer Spec-Stelle, dazu die Satztabelle
  der Stellen im Kopf.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `TenantModelPolicyTest` „deleteTenant ist idempotent“ | `ModellKatalogTest` „Modell loeschen wahrt Mandantengrenze und hoechste Aktivierungssequenz“ | Ziel hält alles |
| `ModelDecisionTest` „Relationsfrage ohne bekanntes Ziel wird nicht erlaubt“ | `ModelInputDecisionTest` „Relationsfrage mit unbekanntem Ziel ergibt DENY und ohne Ziel laesst sie sich nicht bilden“ | Ziel hält alles |
| `DecimalListEvaluationTest` „38 Stellen können ins Ziel geschrieben werden, 39 überschreiten die Ausdrucksgrenze“ | `DecimalListEvaluationTest` „gelesene und durchgereichte 39 Stellen sind ein Wert, berechnete ueber 38 ein Fehler“ | Ziel hält alles |

### Vertragslauf gegen die ausgelieferte Policy (F-2)

Der registrierte Katalog umfasst `POL-CT-01` bis `POL-CT-05`, `POL-CT-07` bis `POL-CT-19`, `POL-CT-24`,
`POL-CT-25`, `ISO-01` und `ISO-03`. Jede dieser Kennungen muss im Bericht einmal je Umsetzung stehen.
`POL-CT-06` und `POL-CT-20` sind dem Autorisierungsschritt in slice-161 zugeordnet, `POL-CT-21` bis `POL-CT-23`
den verifizierten Nachweismerkmalen in slice-536.

| Stelle | Fall und erwartete Beobachtung |
|---|---|
| `ModelContractWorld`, `ContractModelRules` | Zwei Policy-Instanzen erhalten kanonische Modellstände, eine gemeinsame mandantengebundene Datenquelle und die Objekte der Fixture. Der Modellcompiler prüft jede neue Festlegung. `POL-CT-12` beobachtet auch die Abweisung von `tenant.manage` in einem Mandantenmodell. |
| `PolicyContract`, `PolicyShapeCases` | `OBJECT` bezeichnet nach Nr. 1 h) ein vorhandenes Objekt. Prozessfragen nennen nach Nr. 5 f) das geschützte Attribut mit `explicit` und eine gültige Prozesskennung. |
| `RulePackageReader.attributeExpression` | Die Erlaubnis in `POL-CT-24` und `POL-CT-25` liest den Principal. Die in `SPEC-384` Nr. 2 d) benannten Felder der Quelle `principal` behalten ihren Namen. |
| `RulePackageCatalog`, `TenantModelPolicy` und ihre Bindung in den Referenzkompositionen | Die Löschung entfernt den aktiven Stand und erhält die höchste Aktivierungssequenz. Eine Wiederholung lässt den anderen Mandanten und seine Erlaubnisse unberührt. Danach genügt für die Einreichung die Erstellerunterschrift. Die Aktivierung erfordert weiterhin die Freigabe. |
| `ContractGateTest` | Der JUnit-Fall prüft die Ergebnisse von `POL-CT-17` und `POL-CT-18` auf beiden Adaptern. Sein `@spec` trägt die Prozessbindung, die Hilfsfunktionen liefern die Fälle. |
| `GateCatalog`, `ContractGateTest`, Katalogprüfung und Proben | Jeder zusätzliche Adapterlauf wird mit jeder registrierten Fallkennung abgeglichen. Eine fehlende Ergebniszeile ergibt einen Fehler des Prüfaufbaus. |

Die Matrix prüft die Anmeldung aus `kataloge` vor den Ergebnissen. Gegenproben halten beide Reihenfolgen, `FAIL`
je Umsetzung, fehlende und doppelte Läufe, eine unregistrierte Umsetzung, eine mehrdeutige Anmeldung sowie den
fremden Bericht. Ein Fall ohne eine einzige Ergebniszeile steht mit `0` in der Matrix. Ein fehlendes oder leeres
Modulfeld gilt bei der Anmeldung der Kennung `-` als unregistrierte Ausführung. Die Gegenprobe über getrennte
Testkit-Berichte bleibt bestehen. Der Operator hat die
[Entscheidung](../../adr/0134-registrierte-adapterlaeufe-je-vertragsfall.md) und die präzisierte Spezifikation nach
[Designreview](../../../reviews/2026-12-20-adr-0134-design-review.md) am 2026-12-20 freigegeben.

Der erste `make test` mit dem Modellvertrag meldete auf beiden JDKs Fehler in `POL-CT-02`, `POL-CT-11`,
`POL-CT-17`, `POL-CT-18`, `POL-CT-19`, `POL-CT-24` und `POL-CT-25`. Der Ausgang nach der Korrektur ist für
jede Umsetzung und jeden Fall im Vertragsbericht der Testeinheit belegt.

### Satztabelle der Stellen im Kopf (Implementer, 2026-12-19)

| Stelle | Satz | Träger im Code nach dem Bau | Fall |
|---|---|---|---|
| `SPEC-385` Nr. 4 | fehlender Wert reicht durch jede Funktion außer `exists`, `isNull`, `coalesce`, auch geschachtelt; `isNull(eq(rank, 1))` und `coalesce(eq(rank, 1), true)` wahr, `eq(rank, 1)` unbekannt | `ExpressionValues.operation` (fehlendes Argument ergibt `null`), `ModelEvaluation.matches` (`null` an der Spitze ist unbekannt) | Matrix A |
| `SPEC-460` Nr. 10 a), c) | Fehlt ein Argument, fehlt das Ergebnis, außer bei den drei; `isNull` wahr bei fehlendem Argument, `coalesce` erstes nicht fehlendes | wie oben; im Vergleich `MutationConditionReader.evaluate` und `logical` | Matrix A, A-V |
| `SPEC-460` Nr. 7 a) | Grenze von 38 Stellen allein für berechnete Werte; gelesener `DECIMAL` wird exakt gelesen und verglichen; `if`, `coalesce`, `min`, `max` reichen ein Argument unverändert durch | `ExpressionValues.checked` ohne Stellenprüfung, `ExpressionValues.extremum`; berechnete Werte prüft `NumericExpressions` | Matrix B |
| `SPEC-385` Nr. 3 | Nicht berührt: die fehlende Quelle bleibt unbekannt, auch unter `isNull` | `ModelEvaluation.matches` (`missingSource`) | bestehender Fall `ohne Identitaet treffen permission und path nicht zu und subject ist unbekannt` |
| `SPEC-385` Nr. 7 c) | `explicit` außerhalb von `attribute.*` und `relation.*` und `relation.*` ohne Ziel lassen sich nicht bilden; fremdes Ziel verweigert | `PolicyRequest.init`, `ModelRules.inputs` | Matrix C2, C3 |
| `SPEC-382` Nr. 1 c) | Identität, die der Mandant nicht führt, auch allein in einem anderen: Verweigerung bei jedem `active`, gleich wie in keinem Mandanten | `ModelRules.inputs` (`view.find("identity", …) ?: return null`) | Matrix C1 |
| `SPEC-382` Nr. 1 h) | Form der `PolicyRequest`; Ziel einer Frage `relation.*`, das der Mandant nicht führt: `DENY`, gleich wie in keinem Mandanten | `PolicyRequest.init`, `ModelRules.inputs` (`view.find(targetType, …) ?: return null`) | Matrix C2, C3 |
| `SPEC-382` Nr. 8 | jede Umsetzung verweigert für Identität und Ziel, die der Mandant nicht führt; `POL-CT-24`, `POL-CT-25` | Testkit `PolicyIsolationCases`, gebundenes Double `MemoryPolicy`, `BeispielPolicy` | `POL-CT-24`, `POL-CT-25` |

### Matrix der Stände und Erwartung je Zelle (vor dem ersten Fall)

**A — fehlendes Argument** (`ModelConditionNestingTest`): 14 innere Funktionen (`and`, `or`, `not` je mit Wert wahr und
falsch über `eq(amount, …)`, `eq`, `ne`, `lt`, `le`, `gt`, `ge` über `amount`, `containsItem` wahr und falsch über
`name`) unter vier Hüllen, Stand „fehlt“ (Attribut nicht gesetzt). Die 42 neuen Zellen:

| Hülle | Erwartung bei „fehlt“ | Stelle |
|---|---|---|
| `isNull(innen)` | wahr | `SPEC-460` Nr. 10 a), c); `SPEC-385` Nr. 4 |
| `coalesce(innen, x)` mit `x` = Gegenwert des Werts bei „vorhanden“ | Wert von `x` | `SPEC-460` Nr. 10 a), c) |
| `coalesce(x, innen)` | Wert von `x` | `SPEC-460` Nr. 10 c) |

Die übrigen 182 Zellen (`not` bei „fehlt“ unbekannt, „vorhanden“, „unbestimmt“, „Fehler“) bleiben; der Fall zählt 224.
Rot unter: E80 je Funktion (fehlendes Argument ergibt unbestimmt statt fehlend) für jede der zehn Funktionen `eq`, `ne`,
`lt`, `le`, `gt`, `ge`, `and`, `or`, `not`, `containsItem` einzeln.

**A-V — dieselbe Stelle im Änderungsvergleich** (`MutationConditionMatrixTest`, `RightsChangeGuardTest`):

| Zelle | Erwartung | Stelle |
|---|---|---|
| `and`/`or` über ein Paar mit fehlendem (`M`), ohne unbestimmtes (`U`) Glied, auch neben offenem Teil und neben absorbierendem Glied | fehlend (`Fixed(null)`) | `SPEC-460` Nr. 10 a), b) |
| `and`/`or` mit `U` | unbestimmt | `SPEC-340` Nr. 7 b), `SPEC-385` Nr. 4 |
| `not(M)` | fehlend | `SPEC-460` Nr. 10 a) |
| `eq(offen, M)` | fehlend | `SPEC-460` Nr. 10 a) |
| Guard: Bedingung `isNull(eq(rank, 1))`, `isNull(and(eq(rank, 1), true))`, `isNull(containsItem(codes, rank))` vor und nach einer Änderung ohne `rank` | Bedingung wahr in beiden Ständen, Änderung erlaubt; mit gesetztem `rank` vorher falsch, nachher wahr: abgewiesen | `SPEC-386` Nr. 4 a) mit `SPEC-460` Nr. 10 a), c) |

**B — gelesener `DECIMAL`** (`ModelDecisionTest`, Attribut `total` mit `precision` 45): Stände 38 und 39 Stellen.

| Ausdruck | 38 Stellen | 39 Stellen | Stelle |
|---|---|---|---|
| Vergleich `eq(total, total)` und `gt(total, 0)` (ein Literal über 38 Stellen ist kein gelesener Wert) | wahr | wahr | `SPEC-460` Nr. 7 a) |
| `isNull(total)`, im Fall als `not(isNull(total))` | falsch | falsch | `SPEC-460` Nr. 7 a), Nr. 10 c) |
| Rechenart `eq(add(total, 0), total)` | wahr | `FAILED` `POLICY_UNAVAILABLE` (berechnet, über 38) | `SPEC-460` Nr. 7 a), `SPEC-385` Nr. 6 |
| `eq(coalesce(total, 0), total)`, `eq(if(gt(total, 0), total, 0), total)`, `eq(max(total, 0), total)`, `eq(min(total, total), total)` | wahr | wahr | `SPEC-460` Nr. 7 a) |

Rot unter: Q6 (Stellenprüfung in `checked`): die Zeilen Vergleich, `isNull` und Durchreichen bei 39 Stellen werden
`FAILED`; Stellenprüfung am Ergebnis von `if`/`coalesce`: die Zeile Durchreichen; `max` über `NumericExpressions`:
die Zeile Durchreichen. Im Vergleich (`MutationConditionMatrixTest`) liest der Reader 39 Stellen als Wert, im Guard
erlaubt eine Änderung an einem Objekt mit 39 Stellen.

**C — unvollständige Anfragen** (`ModelDecisionTest`, `TenantModelPolicyTest`, `PolicyRequestTest`, Testkit).
Je Zelle unter einer Erlaubnis ohne Bezug zur Identität bzw. zum Ziel und unter einem Verbot, das ohne Identität bzw.
ohne Ziel nicht träfe (Weg bzw. Zieltyp), neben einer allgemeinen Erlaubnis:

| Teil | Stand | Erwartung | Stelle |
|---|---|---|---|
| C1 Identität | vorhanden, `active` wahr | nach der Regel (`ALLOW` unter der Erlaubnis) | `SPEC-385` Nr. 2 |
| C1 | vorhanden, `active` falsch | `DENY` (bestehender Fall) | `SPEC-385` Nr. 2 |
| C1 | unbekannt, `active` wahr bzw. falsch | `DENY` | `SPEC-382` Nr. 1 c) |
| C1 | allein im anderen Mandanten, `active` wahr | `DENY`, ganze Entscheidung gleich der für unbekannt; im anderen Mandanten `ALLOW` | `SPEC-382` Nr. 1 c), `POL-CT-24` |
| C2 `explicit` | gesetzt bei `attribute.read`, `attribute.write`, `relation.create`, `relation.delete` | gebildet | `SPEC-382` Nr. 1 h) |
| C2 | gesetzt bei `object.read`, `object.create`, `calculated.value.read`, `campaign.manage` | `IllegalArgumentException` | `SPEC-382` Nr. 1 h), `SPEC-385` Nr. 7 c) |
| C2 | nicht gesetzt bei jeder dieser Aktionen | gebildet | `SPEC-382` Nr. 1 h) |
| C3 Ziel der Relationsfrage | vorhanden | nach der Regel | `SPEC-385` Nr. 1 |
| C3 | ohne `targetId`, ohne `relationTypeId`, ohne beide | `IllegalArgumentException` | `SPEC-382` Nr. 1 h) |
| C3 | unbekannt | `DENY` | `SPEC-382` Nr. 1 h) |
| C3 | allein im anderen Mandanten | `DENY`, ganze Entscheidung gleich der für unbekannt; im anderen Mandanten `ALLOW` | `SPEC-382` Nr. 1 h), `POL-CT-25` |

Rot unter: E07 (eine unbekannte Identität wie eine fehlende, `view.find … ?: return null` entfernt): C1 unbekannt und
fremd; Ziel nicht geprüft (`?: return null` am Ziel entfernt): C3 unbekannt und fremd; je Glied von `PolicyRequest.init`
(`explicit`, `relation.`, `attribute.` als Ausnahme, `relationTypeId`, `targetId`): C2 bzw. C3, darunter E35. Im
Testkit je eingespielte Verletzung (Identität bzw. Ziel nicht geprüft) `POL-CT-24` bzw. `POL-CT-25` in
`PolicyViolationTest`.

**C-Typ — Typ des gefundenen Objekts** (`ModelInputDecisionTest`; `SPEC-382` Nr. 1 c) und h) in der Fassung von
237921f63):

| Teil | Stand | Erwartung | Stelle |
|---|---|---|---|
| C1 Identität | kein Objekt `identity`, aber ein Objekt anderen Typs (`org_unit`) mit der `identityId` als Kennung | `DENY` wie nicht vorhanden, unter einer Erlaubnis ohne Bezug zur Identität | `SPEC-382` Nr. 1 c) |
| C3 Ziel | `relation.create` mit Erlaubnis „Ziel jedes“; unter der `targetId` liegt ein Objekt vom Typ der Ressource (`document`), keins vom Zieltyp der Relationsart (`org_unit`) | `DENY` wie nicht vorhanden | `SPEC-382` Nr. 1 h) |

Rot unter: `FIND-OHNE-TYP` (die Identität wird unter jedem Typ gesucht): C1; `ZIELTYP-AUS-RESSOURCE` (das Ziel wird
unter `resource.typeId` statt unter dem Zieltyp der Relationsart gesucht): C3.

**Suche nach jedem Erzeuger von Policy-Fragen (Review F-1, 2026-12-19):** `grep -rn "Question(" … src/main` außerhalb
der Testkits und `grep` nach `"relation.create"`, `"relation.delete"`, `explicit` in `blf-engine`, `blf-security`,
`blf-process`, `blf-catalog` und `iam`. Fragen `relation.*` stellt allein `ObjectRelationWriter`: `addition` stets mit
`relationTypeId` und `targetId` aus dem Befehl, `removal` mit `targetId = relation?.targetId` — ohne gefundene Relation
ohne Ziel. Diese Wege erreichen `removal` ohne Relation: `deleteRelation` mit unbekannter `relationId` und mit nicht
deklarierter `relationTypeId`, `update` mit einer `removeRelations`-Kennung, die im Mandanten fehlt oder an einer
anderen Quelle hängt. `explicit` setzt kein Erzeuger im Hauptquelltext (allein `CommandRecordJson` liest es aus einer
Aufzeichnung zurück). Befehle eines Prozesses (`ObjectProcessRelationCommands`) fragen die Policy nicht. Die
Wiederholung eines `commandId` (`ObjectCommandLedger`) fragt die aufgezeichneten Fragen erneut; aufgezeichnet wird nur
ein erfolgreicher Befehl, und jeder Weg ohne Relation endet vorher mit einer Abweisung.

**D — Entfernen einer unbekannten Relation** (`ModellRelationEntfernenTest`, `ObjectComponent` mit
`DefaultAuthorizationStep` und `TenantModelPolicy`, Relation `document_unit` von `policy_document` nach `org_unit`).
Je Weg drei Stände der Erlaubnis `object.read` am Quelltyp; `relation.delete` ist in jedem Stand erlaubt, damit die
Antwort allein an der Typfrage hängt, und in einem weiteren Stand allein `relation.delete` ohne Lesen. Der Stand
„Lesen ohne `relation.delete`“ zeigt, dass keine Frage `relation.delete` gestellt wird:

| Weg | Stand | Erwartung | Stelle |
|---|---|---|---|
| `deleteRelation`, unbekannte `relationId` | `object.read` am Typ ohne Bedingung | `OBJECT_NOT_FOUND`, Audit `REJECTED` | `SPEC-440` Nr. 4 e), `SPEC-126` |
| dto. | `object.read` am Typ ohne Bedingung, kein `relation.delete` | `OBJECT_NOT_FOUND`, Audit `REJECTED` | `SPEC-440` Nr. 4 e), `SPEC-382` Nr. 1 h) |
| dto. | `object.read` am Typ mit Bedingung (eingeschränkt) | `ACCESS_DENIED` | `SPEC-126` |
| dto. | kein `object.read`, nur `relation.delete` | `ACCESS_DENIED` | `SPEC-126` |
| `deleteRelation`, nicht deklarierte `relationTypeId` | `object.read` und `relation.delete` an `policy_document` | `ACCESS_DENIED` (Typentscheidung über einen Typ ohne Erlaubnis, Deny-by-default) | `SPEC-126` |
| `update` mit `removeRelations`, Kennung fehlt im Mandanten | `object.update` am Objekt, `object.read` am Typ ohne Bedingung | `OBJECT_NOT_FOUND`, Audit `REJECTED` | `SPEC-440` Nr. 2 c), Nr. 4 e) |
| dto., Relation hängt an einer anderen Quelle | dto. | `OBJECT_NOT_FOUND`, Audit `REJECTED` | `SPEC-440` Nr. 2 c) |
| dto., Kennung fehlt und fremde Quelle | `object.update`, `object.read` am Typ, kein `relation.delete` | `OBJECT_NOT_FOUND`, Audit `REJECTED` | `SPEC-440` Nr. 2 c), `SPEC-382` Nr. 1 h) |
| dto., Kennung fehlt | `object.update`, kein `object.read` | `ACCESS_DENIED` | `SPEC-126` |
| Gegenprobe: `deleteRelation` einer vorhandenen Relation | `object.read` an Quelle und Ziel, kein `relation.delete` | `ACCESS_DENIED`, kein Audit `REJECTED` | `SPEC-383` Nr. 3 |
| dto. | `object.read` an Quelle und Ziel, `relation.delete` | die Frage `relation.delete` mit `targetId` besteht; danach `POLICY_UNAVAILABLE` mit Audit, weil die Welt keine Prüfung auf eigene Vorteile bindet | `SPEC-382` Nr. 1 h), `SPEC-440` Nr. 5 k) |

Rot unter: `LOESCHFRAGE-OHNE-ZIEL` (die Frage `relation.delete` auch ohne Relation, `targetId = null`): jede Zelle ohne
Relation endet mit `IllegalArgumentException`. `TYPFRAGE-FEHLT` (keine Typfrage ohne Relation): die Zellen „kein
`object.read`“ und „eingeschränkt“ ergeben `OBJECT_NOT_FOUND`. `LOESCHRECHT-ZUERST` (das Double verlangt
`relation.delete` vor der Typfrage): `OCP-SC-09` am Double, Stand „Lesen ohne `relation.delete`“.

**E — gelesene und durchgereichte Werte der Engine** (`DecimalListEvaluationTest`, Liste über einen Pfad, Attribut
`amounts` mit `precision` 39):

| Ausdruck | Stand | Erwartung | Stelle |
|---|---|---|---|
| gelesene Liste | 38 bzw. 39 Stellen | Wert; geschrieben in `precision` 39 | `SPEC-460` Nr. 7 a), c) |
| Literal `DECIMAL` | 39 Stellen | Wert (kein berechneter Wert) | `SPEC-460` Nr. 7 a) |
| `if(true, liste, liste)`, `coalesce(liste, liste)` | 39 Stellen | Wert | `SPEC-460` Nr. 7 a) |
| `min(liste)`, `max(liste)` | 39 Stellen | Element als `DECIMAL` | `SPEC-460` Nr. 7 a) |
| `max(Literal 39 Stellen, 1)` | mit `INTEGER` gemischt | `DECIMAL` mit 39 Stellen | `SPEC-460` Nr. 7 a) |
| `add(max(liste), 0)`, `add(Literal, 0)` | 39 Stellen | `EVALUATION_ERROR` | `SPEC-460` Nr. 7 a) |

Rot unter: `KNOTEN-STELLEN` (Stellenprüfung in `ExpressionBudget.value`): gelesene Liste, Literal, `if`, `coalesce`;
`EXTREMUM-LISTE` (Element von `min`/`max` über `decimal`): `min(liste)`, `max(liste)`; `EXTREMUM-ARGUMENTE` (gemischtes
Ergebnis über `decimal`): `max(Literal, 1)`.

**Vertrag des Policy-Ports.** `PolicyContract.run` führt dieselben registrierten Fälle gegen das gebundene Double und
gegen `TenantModelPolicy` aus. Die Katalogprüfung verlangt je Umsetzung jede registrierte Kennung mit Ergebnis.
`TenantModelPolicyTest` prüft `POL-CT-24` und `POL-CT-25` zusätzlich mit Aufbau und Orakel aus `SPEC-382` Nr. 8.

### Mutationen (Implementer, 2026-12-19)

Gefahren in einem eigenen Arbeitsbaum des committeten Stands (`git worktree`, `AGENTS.md` §6): e90839483 für die Zeilen
bis `UNBESTIMMT-NACH-FEHLEND`; `LOG-ORDER` und `ZIELTYP-GLIED` waren dort grün (erster Lauf, e90839483) und sind auf
c6aa6f0d4 bzw. cfe20e40d behoben, `ART-UNGEPRUEFT` auf cfe20e40d. Je Mutation die Klassen der `blf-policy`-Fälle bzw.
`PolicyRequestTest` bzw. das Verbraucher-Beispiel; rot heißt Exit 1 mit den genannten Fällen.

| Kennung | Mutation | Rot |
|---|---|---|
| E80-`eq`, `ne`, `lt`, `le`, `gt`, `ge`, `and`, `or`, `not`, `containsItem` (je einzeln) | in `ExpressionValues.operation` ergibt die Funktion bei fehlendem Argument unbestimmt statt fehlend | je `ModelConditionNestingTest` „Schachtelungsmatrix“; dazu `eq`: `ModelInputDecisionTest` „fehlender Wert reicht durch geschachtelte Funktionen“, `MutationConditionReaderTest`, Wächter; `gt`: Matrix B7; `and`: B1, Wächter; `or`: B1; `not`: B2; `containsItem`: Wächter |
| `LOG-NULL` | `logical`: fehlendes Glied ergibt unbestimmt | `MutationConditionMatrixTest` B1, „offener Teil neben fehlendem und unbestimmtem Wert“ |
| `LOG-ORDER` | `logical`: fehlend vor unbestimmt geprüft | „offener Teil neben fehlendem und unbestimmtem Wert“ (Fall mit `and(O, M, U)` und `or(O, U, M)`) |
| `EVAL-NULL` | `evaluate`: fehlendes Argument neben offenem Teil ergibt unbestimmt | „offener Teil …“, `MutationConditionReaderTest` „if bleibt mit offener Bedingung stehen …“ |
| `UNBESTIMMT-NACH-FEHLEND` | `operation` prüft das fehlende Argument vor dem unbestimmten | `MutationConditionMatrixTest` B1 |
| Q6 | `checked` prüft die Stellen des gelesenen Werts | `ModelInputDecisionTest` „gelesener DECIMAL …“, Matrix „Grenzen je Knoten …“, Wächter „gelesener DECIMAL …“ |
| `MINMAX-RECHNET` | `min`/`max` über `NumericExpressions` (Stellenprüfung am Ergebnis) | dieselben drei |
| `WAHL-GEPRUEFT` | Stellenprüfung am Ergebnis von `if` und `coalesce` | `ModelInputDecisionTest` „gelesener DECIMAL …“, Matrix „Grenzen je Knoten …“ |
| E07 | `inputs`: unbekannte Identität wie fehlende | `ModelInputDecisionTest` „unbekannte Identitaet ergibt DENY bei jedem active“, `TenantModelPolicyTest` `POL-CT-24` |
| `ZIEL-UNGEPRUEFT` | `inputs`: Ziel nicht in der Sicht wie ohne Werte | `ModelInputDecisionTest` „Relationsfrage mit unbekanntem Ziel …“, `TenantModelPolicyTest` `POL-CT-25` |
| `ART-UNGEPRUEFT` | nicht registrierte Art liest das Ziel als `org_unit` | `ModelInputDecisionTest` „Relationsfrage mit unbekanntem Ziel …“ |
| `ZIELTYP-GLIED` | eigene Zeile „`relation.*` ohne Art“ entfernt | grün, gleichwertig; Zeile entfernt (Datei-Tabelle) |
| E35 | `explicit` außerhalb der Aktionen angenommen (`require(true)`) | `PolicyRequestTest` „explicit allein bei attribute und relation“ |
| `EXPLICIT-OHNE-RELATION`, `EXPLICIT-OHNE-ATTRIBUTE` | je ein Glied der Ausnahme entfernt | `PolicyRequestTest` „explicit …“ (bei `relation` auch „Relationsfrage ohne Art oder Ziel …“) |
| `OHNE-ART`, `OHNE-ZIEL`, `RELATION-GLIED` | je ein Glied der zweiten Prüfung entfernt | `PolicyRequestTest` „Relationsfrage ohne Art oder Ziel …“ bzw. „explicit …“ |
| `BEISPIEL-IDENTITAET`, `BEISPIEL-ZIEL` | Prüfung im Verbraucher-Beispiel abgeschaltet | `Vertragsprobe` (Beleg `OWN-ADAPTER-04`) |
| Testkit-Double | `POLICY_UNKNOWN_IDENTITY_ALLOWED`, `POLICY_IDENTITY_ACROSS_TENANTS`, `POLICY_UNKNOWN_TARGET_ALLOWED`, `POLICY_TARGET_ACROSS_TENANTS` | `PolicyViolationTest`: je `POL-CT-24` bzw. `POL-CT-25`; `VIEW_FIND_IGNORES_TENANT` zusätzlich beide |
| `LOESCHFRAGE-OHNE-ZIEL` | `removal` stellt `relation.delete` auch ohne Relation (`targetId = null`) | `ModellRelationEntfernenTest` beide Wege ohne Relation; `ObjectPortKernelContractTest` `OCP-SC-05`, `OCP-SC-09` |
| `TYPFRAGE-FEHLT` | ohne Relation keine Typfrage | dieselben |
| `LOESCHRECHT-ZUERST` | Double verlangt bei `deleteRelation` `relation.delete` vor der Typfrage | `ContractGateTest` (`OCP-SC-09` am Double) |
| `LOESCHRECHT-ZUERST-UPDATE` | Double verlangt bei `removeRelations` `relation.delete` vor der Typfrage | `ContractGateTest` (Szenario zu `removeRelations`); vor dem Stand ohne `relation.delete` grün, darum ergänzt |
| `KNOTEN-STELLEN` | `ExpressionBudget.value` prüft wieder die Stellen jedes Knotens | `DecimalListEvaluationTest` „gelesene und durchgereichte 39 Stellen …“ |
| `EXTREMUM-LISTE` | `min`/`max` einer Liste prüfen die Stellen (`::decimal`) | dieselbe, `NumericExpressionsTest` „jedes DECIMAL-Ergebnis haelt die 38 Stellen“ |
| `EXTREMUM-ARGUMENTE` | `min`/`max` mehrerer Argumente prüfen die Stellen | dieselben |
| `FIND-OHNE-TYP` | die Identität gilt auch als Objekt der Typen `org_unit` oder `document` | `ModelInputDecisionTest` „ein Objekt anderen Typs mit derselben Kennung …“ |
| `ZIELTYP-AUS-RESSOURCE` | das Ziel wird unter `resource.typeId` statt unter dem Zieltyp der Relationsart gesucht | dieselbe, `ModelDecisionTest` (6 Fälle), `TenantModelPolicyTest` `POL-CT-25` |

Die Mutationen der Review-Befunde liefen am 2026-12-19 im Wegwerfbaum auf 62ac605e9, die Relations-Mutationen erneut auf
f1d643342, jede rot.

- Umfang der Zusammenlegung (2026-12-19): elf Dateien, 82 Fälle im Bestand; gemessen mit

  ```bash
  git ls-files blf/core/blf-policy blf/ports/blf-api/src/main blf/testing/blf-testing/src | grep -cE '/(ExpressionValues|ModelEvaluation|MutationCondition|TenantModelPolicy|Authorization|PolicyContract)\.kt$|/(ModelConditionNestingTest|ModelDecisionTest|MutationConditionReaderTest|TenantModelPolicyTest|ContractGateTest)\.kt$'
  ```

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.
- **Planänderung 2026-12-19** (Planner): Die Festlegung aus slice-558 (F34, F35) ist eingearbeitet; der Liefer-Punkt
  „Festlegung“ entfällt, die übrigen nennen die festgelegten Stellen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-365](../done/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md)
liegt in `done/`; beide ändern `ModelEvaluation` und `ModelDecisionTest`.
Kein Slice, der `blf-policy`, `Authorization.kt` in `blf-api` oder `PolicyContract.kt` ändert, liegt in `in-progress/`
(Ort: die Pläne in `in-progress/`).
[slice-391](../done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md) liegt schon in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): `SPEC-385` Nr. 4 verlangt eine Änderung außerhalb von
  `ModelEvaluation`, etwa im Parser von `blf-model`, oder eine Antwort verlangt eine neue Fehlerkennung im Vertrag von
  `PolicyPort`; dann teilt der Planner nach Stelle im Code bzw. nach Punkt.
- `in-progress` → `open` (blockiert): Eine Zelle der Matrix entscheidet keine der festgelegten Stellen; dann geht sie
  vor dem Code als Frage an die Spezifikation.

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

- `SPEC-385` Nr. 4 ändert, wann ein Verbot mit `isNull` oder `coalesce` über einem Vergleich zutrifft; ein Verbot, das
  heute bei fehlendem Argument zutrifft, träfe dann nicht mehr zu, und ein Recht würde gewährt. Jede Zelle, deren
  Ergebnis sich ändert, braucht deshalb einen Fall unter einem Verbot.
- Eine Antwort, die eine unvollständige Anfrage nicht verweigert, kann ein Recht gewähren. Jede Zelle braucht deshalb
  einen Fall unter einem Verbot (aus
  [slice-378](../done/slice-378-antwort-der-policy-auf-unvollstaendige-anfragen-festlegen.md) §6).
- F-2: Die Fitness Function von [ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) braucht einen eigenständigen
  Berichtseintrag je Fall für `blf-policy`. DoD-Punkt 3 bindet diese Prüfung an den Vertragsbericht.
- Ohne die Frage `relation.delete` bei unbekannter Relation antwortet der Port einem Principal mit uneingeschränktem
  Lesen des Typs und ohne `relation.delete` mit `OBJECT_NOT_FOUND` statt `ACCESS_DENIED`. Das folgt `SPEC-126`;
  Matrix D hält beide Stände.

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

Das [Code-Review](../../../reviews/2026-12-19-slice-375-review.md) und die
[gezielte Nachschau](../../../reviews/2026-12-20-slice-375-nachschau.md) belegen die Korrekturen in §3. Die Nachschau
übergibt den damaligen Stand an den Verifier. Die [Verifikation](../../../reviews/2026-12-20-slice-375-verifikation.md)
prüft die Lieferpunkte vor der Erweiterung um den Vertragsläufer und nennt V-1 bis V-4. Nach der unabhängigen
Nachschau hat der Operator die Präzisierung
von `SPEC-382` Nr. 1 c) und h) aus 237921f63 am 2026-12-20 freigegeben. Der Vertragsläufer aus F-2 gehört nach §1
und §2 zu slice-375. Das [Review des Vertragslaufs](../../../reviews/2026-12-20-slice-375-vertragslauf-review.md)
benennt K-1 zur erneuten Einreichung nach Modelllöschung und K-2 zum Kommentar der Kennungsform. Der Katalogfall
scheiterte auf beiden JDKs vor der Korrektur bei der Einreichung mit `ACCESS_DENIED`. Nach der Korrektur bestehen die
Einreichung als Entwurf, die Abweisung der Aktivierung ohne Freigabe und der Wiederaufbau mit Freigabe `make test`.
Die [Nachschau zum Vertragslauf](../../../reviews/2026-12-20-slice-375-vertragslauf-nachschau.md) bestätigt K-1
und K-2. Die [Verifikation des Vertragslaufs](../../../reviews/2026-12-20-slice-375-vertragslauf-verifikation.md)
belegt alle registrierten Fälle auf JDK 21 und 25 und den Rot-Grün-Wechsel zu K-1. Die sieben Einzelbefunde des
allerersten Rotlaufs sind in §3 als Beobachtung des Implementers festgehalten. Für V-1 und V-2 bestätigt der
Verifier die Plan- und Sensorkorrekturen.

**Lieferung.** Die Schachtelungsmatrix prüft alle 224 Zellen einschließlich der 42 fehlenden Werte. Erlaubnis,
Verbot und Änderungsvergleich folgen der Regel für fehlende Argumente. Der gelesene oder durchgereichte
`DECIMAL` mit 39 Stellen bleibt exakt. An einem Rechenergebnis greifen die 38 Stellen auch in der Engine.
Die Typgegenproben halten Identität und Relationsziel mit gleicher Kennung im falschen Typ. Das Entfernen
einer unbekannten Relation läuft über beide Wege des Objektports und die echte Autorisierung (Matrix D).

**Vertrag und Befunde.** Für den Prüfumfang aus §3 führt der Vertragsbericht für `blf-policy` und `memory` jeweils
dieselben 22 Ergebnisse mit `PASS`: `POL-CT-01` bis `POL-CT-05`, `POL-CT-07` bis `POL-CT-19`, `POL-CT-24`,
`POL-CT-25`, `ISO-01` und `ISO-03`. F-2 hat
seinen Träger im vorliegenden Slice. Die Fälle außerhalb des registrierten Katalogs haben ihre bestehenden Träger:
[slice-161](../open/slice-161-pol-ct-06-entscheidende-handlung-ueber-den-autorisierungsschritt.md) trägt
`POL-CT-06` und `POL-CT-20` am Autorisierungsschritt,
[slice-536](../open/slice-536-verifizierte-nachweismerkmale-in-sicherheitskontext-und-policy-fuehren.md) die
Nachweismerkmale für `POL-CT-21` bis `POL-CT-23`. Die öffentlichen Aufbaubedingungen des Testkits stehen in
[„Bauen und testen“](../../../../docs/developer/bauen-und-testen.md).

**Abdeckungsmatrix.** Am 2026-12-20 hat der Operator nach dem
[Design-Review](../../../reviews/2026-12-20-adr-0134-design-review.md)
[ADR-0134](../../adr/0134-registrierte-adapterlaeufe-je-vertragsfall.md) angenommen und `SPEC-545` Anm. 12
freigegeben. Die Fallliste weist jede gültige Ausführung mit ihrem Ergebnis aus. Für denselben Fall tragen die
beiden Adapter gemeinsam eins zur Matrix bei, wenn beide bestanden haben. Der Nachweis der Prozessbindung
für `POL-CT-17` und `POL-CT-18` steht am ausführenden `ContractGateTest`. Das
[Matrix-Review](../../../reviews/2026-12-20-slice-375-matrix-review.md) hat zwei Befunde beigetragen.
Die [Nachschau](../../../reviews/2026-12-20-slice-375-matrix-nachschau.md) hat die Korrekturen von M-1 und M-2
mit vier Gegenproben bestätigt. Auch bei zwei fehlenden Läufen steht die Kennung mit null Beiträgen in der Matrix.
Nur ein ausdrückliches `modul` mit dem Wert `-` zählt für den angemeldeten Adapter dieser Kennung.
Der Selbsttest des Matrixlesers bestand mit 75 Beispielen und 118 erkannten Mutationen.

**Matrix und Integration auf dem Lieferstand.** Die
[Verifikation der Adapterabdeckung](../../../reviews/2026-12-20-slice-375-adapterabdeckung-verifikation.md)
bestätigt V-3 und V-4. Der in 4e9a550b0 eingecheckte Matrix-Blob `a173278452b029fe5df65179f6b308b4700a2b88`
entstand nach dem Merge von `main`. Die 589 bestandenen Vertragsausführungen gehören zu 567 verschiedenen
Paaren aus Port und Fixture. Sämtliche 495 Kennungen haben die erwartete Summe. `make spec-abdeckung` meldete
null Formbefunde. Alle fünf Einheiten von `make integration-test` haben passende PASS-Stempel. Die Matrix weist
die drei registrierten Integrationseinheiten PostgreSQL-Archiv, PostgreSQL-Persistenz und Keycloak mit PASS aus.

**Risiken aus §6.**

1. Fehlender Wert unter einem Verbot: *entfallen*. `ModelConditionNestingTest` prüft die Zustände mit einer Erlaubnis
   und einem Verbot neben `read_all`. Die Fälle am Änderungsvergleich prüfen dieselben Ausdrücke am Rechtewechsel.
2. Erlaubnis durch eine unvollständige Anfrage: *entfallen*. Matrix C prüft die Zugriffsentscheidung auch mit einem
   Verbot. Nicht bildbare Anfragen enden vor der Auswertung. Für die Verwechslung eines Objekttyps liefert
   Matrix C-Typ beide Gegenproben mit identischer Kennung.
3. Fehlender Bericht der ausgelieferten Policy: *entfallen*. Der Vertragsbericht ordnet die registrierten Kennungen
   beiden Umsetzungen zu. Die Katalogprüfung verwirft fehlende, zusätzliche und doppelte Ergebniszeilen.
4. Preisgabe der Existenz beim Entfernen: *entfallen*. Die Matrix D hält `OBJECT_NOT_FOUND` bei uneingeschränktem
   Typ-Leserecht und `ACCESS_DENIED` ohne dieses Recht, auch bei vorliegendem Löschrecht. Der Fall prüft den Audit
   der Abweisung.

**Lerneintrag.** Neuer Sensor im vorhandenen Vertragsgate: Der Katalogabgleich hält jede zusätzlich gebundene
Umsetzung einzeln gegen dieselbe Sollmenge. Eine Probe entfernt die Zeile nur aus dem Adapterlauf. Die Ergebnisse
des Doubles bleiben vollständig, und das Gate muss die fehlende Adapterzeile melden. Die Regel und ihre Grenze
stehen in der [Sensorbeschreibung](../../../../harness/sensors/contract-test.md).
Die Bindung der Policy-Fälle an Double und Modell liegt in `harness/sensors/test.md`.
Der [Matrixleser](../../../../harness/sensors/spec-abdeckung.md#art-und-ergebnis) ordnet die Ergebnisse den
registrierten Umsetzungen zu. Seine Gegenproben unterscheiden doppelte Ergebnisse im zuständigen Bericht von
einem unberechtigten zweiten Bericht desselben Falls und halten die Zählung unabhängig von der Ergebnisreihenfolge.

**Beobachtungs-Register.** Für jede Klasse zählt ein Beleg dieses Slice:

| Klasse und Beleg | Befund |
|---|---|
| [BEO-ALL/indirekter-erzeuger-verletzt-neue-vorbedingung](../observations/BEO-ALL/indirekter-erzeuger-verletzt-neue-vorbedingung/evidence/slice-375.md) | F-1 |
| [BEO-ALL/dod-sagt-ungebautes-zu](../observations/BEO-ALL/dod-sagt-ungebautes-zu/evidence/slice-375.md) | F-2 |
| [BEO-ALL/uebergebener-befund-ohne-traeger](../observations/BEO-ALL/uebergebener-befund-ohne-traeger/evidence/slice-375.md) | F-3 |
| [BEO-ALL/kommentar-beschreibt-nicht-den-code](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-375.md) | F-4, K-2 |
| [BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/evidence/slice-375.md) | F-5 |
| [BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge](../observations/BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge/evidence/slice-375.md) | V-1 |
| [BEO-ALL/target-zeile-hinter-dem-inhalt](../observations/BEO-ALL/target-zeile-hinter-dem-inhalt/evidence/slice-375.md) | V-2 |
| [BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet](../observations/BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet/evidence/slice-375.md) | V-3 |
| [BEO-ALL/datensatz-besteht-ohne-aktiven-stand](../observations/BEO-ALL/datensatz-besteht-ohne-aktiven-stand/evidence/slice-375.md) | K-1 |
| [BEO-ALL/schluessel-ohne-dimension-des-datenmodells](../observations/BEO-ALL/schluessel-ohne-dimension-des-datenmodells/evidence/slice-375.md) | Zweiter Adapterlauf |
| [BEO-ALL/gemeldeter-fall-ohne-ergebnis-fehlt-in-der-matrix](../observations/BEO-ALL/gemeldeter-fall-ohne-ergebnis-fehlt-in-der-matrix/evidence/slice-375.md) | M-1 |
| [BEO-ALL/ersatz-fuer-fehlendes-feld-ist-gueltige-kennung](../observations/BEO-ALL/ersatz-fuer-fehlendes-feld-ist-gueltige-kennung/evidence/slice-375.md) | M-2 |

Keiner der eingetragenen Belege erreicht mit diesem Slice erstmals die Schwelle für die Wellen-Closure.

**Closure-Läufe.** Der Signaturstand wurde beim Merge von `main` in 062019dec neu erzeugt.
Auf dem sauberen Lieferstand 4e9a550b0 endeten alle drei Läufe mit Exit 0. `make gates` bestätigte auch
`make stempel-check`. In `make e2e-embedded` bestanden alle 184 PostgreSQL-Fälle in 317,28 s. In
`make keycloak-e2e-embedded` bestanden die zwölf Keycloak-Fälle und der Fall des ganzen Wegs in 151,04 s.
Beide E2E-Läufe dauerten zusammen 468,32 s. Es gab weder Fehler noch übersprungene Fälle.
Die drei Paarungen prüft die Closure von
[wave-004-kern](../wave-004-kern.md).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-policy`,
`blf-api`, `blf-engine`, `blf-model`, `blf-catalog`, die Referenzkompositionen und die zugehörigen Testmodule.
`spec/specification.md` trägt die Präzisierung von `SPEC-382` Nr. 1 c) und h) zur Typbindung. Die Testbindung steht
im Harness.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 beim Start erneut durchgegangen. Treffer:

- `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Glied der geänderten Bedingungen einzeln mutieren.
- `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (verkörpert) — die Matrix steht in §3 vor dem ersten Fall.
- `BEO-ALL/zusage-als-spec-luecke-gefuehrt` (verkörpert) — „Lücke“ erst, wenn der Wortlaut den Punkt nicht trägt.
- `BEO-ALL/rot-bedingung-eines-falls-nicht-benannt` (offen, 3×) — die Matrix in §3 nennt je Fall die Mutation, unter
  der er rot wird (E80, Q6, E07, E35 und die Glieder der geänderten Bedingungen).
- `BEO-ALL/eingabepruefung-vor-berechtigung` (offen, 2×) — die unbildbare Anfrage endet in `PolicyRequest` mit
  `IllegalArgumentException` nach `SPEC-382` Nr. 8; der Slice ändert keinen Driving Port und keine Reihenfolge von
  Eingabe- und Berechtigungsprüfung.
- `BEO-ALL/generierte-methoden-verlieren-binaersignatur` (offen, 2×) — ein `init`-Block in `PolicyRequest` ändert
  keinen Konstruktorparameter; kommt einer hinzu, ist das eine Plan-Änderung.
- `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` (geplant) — Matrix und Signaturstand entstehen nach dem letzten
  Merge von `main` in den Zweig.

Alle berührten Sub-Areas GF.

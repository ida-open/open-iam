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
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-385` Nr. 3, Nr. 4 und Nr. 7 c) · `SPEC-460` Nr. 7 a) und Nr. 10 a), c) · `SPEC-382`
Nr. 1 c), h) und Nr. 8.

**Verantwortlich:** Claude (Implementer), Zweig slice-375.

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

Der Slice gleicht Code und Fälle in `blf-policy`, `PolicyRequest` in `blf-api` und die Policy-Vertragsfälle im Testkit
an diese Stellen an.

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
- Keine Quellen `principal.*` — [slice-366](../open/slice-366-principal-quellen-im-modellausdruck-lesen.md).
- Keine Prüfung der Anfrage beim Aufrufer der Policy — der Slice legt die Antwort der Policy fest; ob ein Aufrufer
  eine solche Anfrage stellen darf, ist nicht Gegenstand.
- Kein Aufwand der Relationsauswertung —
  [slice-377](../open/slice-377-wege-und-aufwand-der-relationsauswertung-angleichen.md).
- Keine Zelle der Schachtelungsmatrix außer den 42 — die übrigen 182 belegt slice-330.
- Keine Änderung an Lastenheft und Spezifikation — alle Punkte sind festgelegt (`SPEC-385` Nr. 4, `SPEC-460` Nr. 7
  a), `SPEC-382` Nr. 1 c), h) und Nr. 8); eine Lücke, die der Bau findet, greift die Rückführung in §4.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Fehlendes Argument: Die 42 Zellen „fehlt“ unter `isNull`, `coalesce(innen, x)` und `coalesce(x, innen)` tragen
      in `ModelConditionNestingTest` ihre Erwartung nach `SPEC-385` Nr. 4 mit Spec-Stelle; die Ausnahme im Fall
      entfällt, und er prüft 224 Zellen gegen die Zahl. Der Code folgt `SPEC-385` Nr. 4, E80 ist rot, jedes Glied der
      geänderten Bedingung ist einzeln mutiert in einem eigenen Arbeitsbaum (`AGENTS.md` §6). Je eine Zelle unter
      `isNull` für Vergleich, Logik und `containsItem` mit fehlendem Argument (Übernahme aus slice-364 in §1) folgt
      derselben Stelle, im Entscheid und im Änderungsvergleich.
- [ ] Gelesener `DECIMAL`: Fälle zu 38 und 39 Stellen aus der Sicht unter Vergleich, Rechenart und `isNull`, je mit
      Erwartung nach `SPEC-460` Nr. 7 a) zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell): `checkDigits` am gelesenen Wert
      entfällt, ein Fall mit 39 Stellen liest und vergleicht exakt, Q6 ist rot.
- [ ] Unvollständige Anfragen: `POL-CT-24` und `POL-CT-25` stehen im Testkit nach `SPEC-382` Nr. 8 und laufen gegen
      `blf-policy`; je Zelle der Matrix aus §1 von slice-378 ein Fall zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) mit genau einer Erwartung nach
      `SPEC-382` Nr. 1 c) oder h), unter einer Erlaubnis und einem Verbot; E07 und E35 sind rot; jedes Glied der
      geänderten Bedingungen ist einzeln mutiert in einem eigenen Arbeitsbaum.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün; die Closure fährt die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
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
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; festgelegt in slice-558 (F34, F35, F38 bis F40) |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelEvaluation.kt` | update | fehlendes Argument und gelesener Wert nach `SPEC-385` Nr. 4 und `SPEC-460` Nr. 7 a); Antwort nach `SPEC-382` Nr. 1 c) und h) |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ExpressionValues.kt` | update | `YIELDS_MISSING` für Vergleich, Logik und `containsItem` (Übernahme aus slice-364); `checked` prüft heute je Knoten Wertgröße und Stellen (`checkDigits`), die Stellenprüfung gilt nach `SPEC-460` Nr. 7 a) allein für Ergebnisse von Funktionen, die Wertgröße (`SPEC-385` Nr. 6) bleibt für jeden Knoten |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/TenantModelPolicy.kt` | update | unbekannte Identität und unbekanntes Ziel im Mandanten der Anfrage |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/MutationCondition.kt` | update | slice-391 Frage 1 ist „Mitbenutzung: ja“ (dort §3): Änderungen an `ExpressionValues` wirken im Vergleich mit. Eigene Stellen bleiben: Der Reader ruft `checked` für gelesene Werte selbst (Lesen der Quelle) und entscheidet in `evaluate` über `YIELDS_MISSING` bei unbestimmtem Argument; beide folgen denselben Stellen |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Authorization.kt` | update | `PolicyRequest` weist die unbildbaren Anfragen ab (`IllegalArgumentException`); `explicit` hängt an der Aktion, also prüft `PolicyRequest`, nicht `Resource` |
| `tools/repo/ports/signaturstand.txt` | update | Textstand nach geänderter `blf-api` (`make port-signaturen-schreiben`); den Textstand ändert auch slice-528, also entsteht er nach dem letzten Merge von `main` in den Zweig neu, nie von Hand gemischt |
| Aufrufer von `PolicyRequest` im Hauptquelltext (Gruppe, ein Grund): `blf-policy` `ModelCaseReader.kt`, `blf-security` `DefaultAuthorizationStep.kt`, `blf-testing` `PolicyEntryCases.kt`, `PolicyRequests.kt`, `PolicyShapeCases.kt` | read | Kein Aufrufer darf eine Anfrage bilden, die die neue Prüfung abweist; bildet einer sie, ist das ein Befund vor dem Code und keine stille Anpassung. `DefaultAuthorizationStep.kt` ändert der Slice nicht, er liegt in `blf-security` (slice-570) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PolicyContract.kt` und die Fall-Datei des Testkits (`PolicyIsolationCases.kt` für die Mandantenfälle, `PolicyShapeCases.kt` für die Form der Anfrage) | update | `POL-CT-24`, `POL-CT-25`; `PolicyContract.kt` sammelt die Fall-Listen und ändert sich nur, wenn eine neue Liste hinzukommt |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ContractGateTest.kt`, `PolicyViolationTest.kt` | update | Katalog der Vertragsfälle und die eingespielte Verletzung je neuem Fall, falls sie die Kennungen führen |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelConditionNestingTest.kt` | update | 42 Zellen „fehlt“; die Zahl 182 im Fall wird 224 |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelDecisionTest.kt` | update | Fälle zu 38 und 39 Stellen; Zellen der unvollständigen Anfragen |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/TenantModelPolicyTest.kt` | update | Zellen der unvollständigen Anfragen über die Policy des Mandanten |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/MutationConditionReaderTest.kt`, `MutationConditionMatrixTest.kt`, `RightsChangeGuardTest.kt` | update | Änderungsvergleich: je geänderter Zelle unter `isNull` (Vergleich, Logik, `containsItem`) und je Stand des gelesenen `DECIMAL` ein Fall durch `RightsChangeGuard.check` (DoD Punkt 1 „im Entscheid und im Änderungsvergleich“) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Messung gegen den Ist-Stand am Start (2026-12-19, `main` auf 19b9dbe8a):**

- Die Messung der Zusammenlegung (Block unten) ergibt weiter elf Dateien.
- `checkDigits` ruft in `blf-policy` allein `ExpressionValues.checked`; `checked` rufen `ModelEvaluation` (gelesener
  Wert) und `MutationCondition` (Literale und gelesene Werte). Außerhalb von `blf-policy` liegt `checkDigits` in
  `blf-model` (`NumericExpressions.kt`) und wird von `Evaluator` in `blf-engine` gerufen; beide bleiben unberührt, ihre
  Änderung wäre die Rückführung nach §4.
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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-policy`,
`Authorization.kt` in `blf-api` und das Testkit in `blf-testing`; `spec/specification.md` liest er nur.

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

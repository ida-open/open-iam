# Review-Report: slice-308 — 2026-12-21

**Review-Art:** Code, Abgleich des abgegrenzten Lieferdiffs mit Plan, Spec und Konventionen.

**Gegenstand:** `2eda1897d..43a88e2c2`, Prüfstand `43a88e2c2dd56174368cf79f57f73dae3ff24cdd`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** Codex · **Datum:** 2026-12-21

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

- `slice-308` §§1–5, vorgelagerte Umplanung und Bauabgleich, die eingegrenzten Übergaben von 377, 545 und 289.
- [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md),
  [ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler).
- SPEC-186, SPEC-460 Nr. 1–11, ergänzend SPEC-001, SPEC-043, SPEC-172, SPEC-253/254, SPEC-383,
  SPEC-385, SPEC-386, SPEC-401 und SPEC-457. Architekturzuordnung der gemeinsamen Ausdrucksform und
  gebundenen Auswertung; `AGENTS.md` §§3–4, Harness-Konventionen und Reviewer-Skill.
- Vorherige Reviewbefunde zu `slice-375` und Positionsbeobachtung von `slice-545`, Plan-Nachschau von `slice-308`.

## Findings

Jedes Finding folgt dem §Output-Schema des Reviewer-Skills und der Baseline
`v7.0.0` · `regelwerk/modul-10-review-harness.md`.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die neue gemeinsame Evaluator-Repräsentation der DATE-, DATETIME-, ENUM- und Listenliterale führt keinen eigenständigen Fall in der bisherigen neutralen Literal-/Lesepositionstabelle. Die neuen sieben Operatorfälle decken den Funktionssatz, für die neuen Literalknoten bleibt die Zusage der leeren tatsächlichen Positionsmenge auf die Codelektüre beschränkt. | SPEC-457 Nr. 5 e), [ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md), Plan §5 | `EvaluatorPositionObservationTest.kt` · `Literale und Kennung sind keine Lesepositionen` | ja, `make test` | Tragende Stelle ohne Fall |
| F-2 | MEDIUM | Für die neu eingeführte innere Restwertform gibt es im bestehenden Reader-/Matrixträger keinen neuen bestimmten oder offenen Restwertfall. Die gemeinsame normale Werterelation für die portablen und intern typisierten Sammlungen und die neue Datumsliteralform bleibt an diesen neuen Restwertpfaden ohne Testbeobachtung. | SPEC-386 Nr. 4 a), SPEC-460 Nr. 4/6/10, Plan §3 Zustandsraum „vorhandene bestimmte/offene Restbedingung“ | `MutationCondition.kt` · `data class FixedCollection` und `fixedValue` | ja, `make test` | Tragende Stelle ohne Fall |
| F-3 | MEDIUM | Der neue Test der Namensform beobachtet `attr` je Quelle. Die eigenständige Namensprüfung der berechneten Wirkung mit CamelCase-Attributkennung hat keinen passenden gültigen Fall und keinen Fehlerfall unter ihrem Feldpfad im geänderten Reader-/Typträger. | SPEC-460 Nr. 3 d), SPEC-253 Nr. 2, Plan §2 | `RulePackage.kt` · `matches(it, ATTRIBUTE_ID, "$effectPath.attributeId")` | ja, `make test` | Tragende Stelle ohne Fall |
| F-4 | LOW | Der neue KDoc-Satz „Die gemeinsame Sammlungsform trägt auch die nicht portablen Elementtypen“ ist zusammen mit dem Folgesatz 183 Zeichen lang. | Reviewer-Skill, Kotlin-Zeile über 120 Zeichen | `ExpressionValues.kt` · `Die gemeinsame Sammlungsform trägt` | nein | Neue Kotlin-Zeile über 120 Zeichen |
| F-5 | MEDIUM | Die gemischte `in`-Relation im Regelpfad ist im Evaluator-Test noch typgleich belegt, während die gemischten `containsItem`-Fälle und die gemischte Policy-`in`-Relation eigene reguläre Orakel besitzen. Die ausdrücklich übernommene gemeinsame Zahlenwertzusage für `in` im Regelpfad bleibt ohne ihren gemischten Wertfall. | SPEC-460 Nr. 5, Plan §2 Auswertung und Durchstich/Policy | `EvaluatorTest.kt` · `eval(call("in", integer(1), attr("ints")))` | ja, `make test` | Tragende Stelle ohne Fall |

## Prüfungen und Ergebnis

- Die neue interne `ExpressionCollection` bewahrt den deklarierten Elementtyp auch für leere Sammlungen und hält
  eine unveränderliche Kopie der skalaren Elemente. `ObjectValue` und die persistierbare Listenmenge bleiben
  unberührt. Zugehörigkeit hält die gemeinsame numerische Gleichheit, Deduplikation die erste Position; gelesene
  Dezimalwerte behalten ihren Wert, die numerischen Funktionen behalten ihre bisherigen Berechnungsgrenzen.
- Der Reader akzeptiert ausschließlich die festgelegten Formvarianten. Datum und Zeitpunkt erhalten denselben
  Literalweg für Regel, Prozess und Policy. Die registrierte Enum-Domäne liegt im Typabgleich beider Verbraucher;
  der Objektbefehl bindet die passenden Eigenschaften und behält die bestehende Handler-/Schreibgrenze.
- `DateExpressions` rechnet mit übergebenen Werten, UTC und vollen kalendarischen Einheiten. Die regulären Fälle
  lesen Monats-/Jahresende, negative Abstände, Bereichsfehler und Präzision. Die Auswerter lassen fehlende Werte
  außerhalb der bestimmenden Funktionen fehlen und behalten die allgemeine linksseitige Argumentreihenfolge.
- Die bestehende geschlossene Funktionsmenge der Positionsbeobachtung enthält nun die sieben neuen Operationen.
  Der eigentliche Kandidaten- und normale Auswertungsaufruf delegiert weiterhin in denselben Reader-/Wertpfad.
  Die vorhandenen Regel- und Prozess-`$id`-Fälle und die Policy-Formabweisung sind erhalten. Die Merge-Fassung
  mit 289 muss die tatsächlich geänderte Reader-Form erneut abgleichen; §3 und §5 halten diesen Anschluss fest.
- Die normalen Testfälle verwenden den bestehenden Handlerträger einschließlich erneuter Objektlesung. Die drei
  PostgreSQL-Testträger binden Mehrfachrelation, DATE-Rückschreibung am Testtyp und reguläre UTC-Zeitbedingung.
  Der Reviewer hat deren Quellen gelesen; der tatsächliche E2E-Lauf wird separat beobachtet.
- Der Abgleich der zusammenhängenden Festlegungen verwendete `SPEC-460`, `LIST<T>`, `dateAdd`, `dateDiff`,
  `ENUM`, `containsItem`, `maxValueBytes`, `attributeId`, `lesende Positionen`; die gelesenen Normstellen
  sind im Eingangs-Kontext genannt. Keine neu bestätigte widersprechende Norm oder neue Portoperation im Diff.
- Die tatsächliche JDK-Matrix meldet gemäß Implementer den Exit 0, ebenso SOLID. Der Vollgate-/Integrationslauf
  läuft. Die statische Prüfung hat keine eigenen schweren Läufe, keine Änderungen am Prüfstand oder Eingriffe
  in produktive Schutzvorkehrungen ausgeführt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/domain/blf-model/src/main` · Reader, reine Sammlung, Datum, Enum-Bindung | geprüft, ohne bestätigten Produktbefund |
| `blf/core/blf-rules/src/main` · Typen, Wirkungen, Regel- und Prozess-Reader | geprüft, ohne bestätigten Produktbefund |
| `blf/core/blf-engine/src/main` · gemeinsame Wertfunktion, Budgets, Positionswerte | geprüft, ohne bestätigten Produktbefund |
| `blf/core/blf-policy/src/main` · gemeinsame Wertform, Restwert, Typen und Fehlergrenzen | geprüft, ohne bestätigten Produktbefund, F-4 zur Form |
| `blf/*/src/test` · geänderte reguläre Prüforakel | geprüft, F-1 bis F-3 sowie F-5 |
| `referenzanwendung/src/durchstich` · drei reguläre Fachträger | geprüft, ohne weiteren Quellbefund |
| `harness/`, `docs/user/regelpakete.md`, Plan §3 | geprüft, keine abgesenkte Schwelle und keine neue Portoperation |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall · Neue Kotlin-Zeile über 120 Zeichen.

## Verdikt

Die zentrale Produktverbindung ist statisch fachlich schlüssig. Die begrenzten regulären Orakelergänzungen
gehören vor der abschließenden unabhängigen Verifikation in denselben Slice. Die tatsächliche Abnahme der
vollständigen DoD, der kombinierten 289-Readerform und der regulären E2E-Fälle bleibt Verifier-Aufgabe.

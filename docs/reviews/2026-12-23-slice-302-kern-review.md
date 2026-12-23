# Review-Report: slice-302 (erster Teil, Validierungskern) — 2026-12-23

**Review-Art:** Code — gegen Plan, Entscheidungen und Hard Rules.

**Gegenstand:** Zweig `slice-302`, Stand `ee5a54827` gegen `main` `e328a3b7f`: Merge `ff4058f25`, dann `d818b7e12`,
`4354310d9`, `046eca4da` und `ee5a54827`. Paketmodell, Regelprüfer und Validierungskern, ohne Aufrufer im Schreibpfad.

**Skill:** `.harness/skills/reviewer.md` Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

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

**Eingangs-Kontext:**

- Plan slice-302, §3 mit der Matrix P1 bis K3 und §4
- [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md)
- `SPEC-461` Nr. 1, 3 und 6, `SPEC-460` Nr. 3, 5, 10 und 11, `SPEC-340` Nr. 3 d), `SPEC-341` Nr. 1 f), `SPEC-238` Nr. 1,
  `SPEC-123`, `SPEC-440` Nr. 5
- [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  `AGENTS.md` §3 und §4, Istnachweis und Nachschau R8 zur Formfortschreibung

**Was lief (Wegwerfkopien, danach gelöscht):** der Kern von `make process-proof-check`
(`tools/repo/process-proof.sh`) am Stand `ee5a54827` und am Stand `e328a3b7f`, je Exit 0 auf beiden JDKs. Dazu zehn
Mutationen mit den engen Fällen aus `blf-rules` und `blf-engine` und ein gestellter Probefall. Kein `make gates`,
kein vollständiges `make test`, kein Lauf gegen PostgreSQL.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Dass die Auswertung die dezimalen Aufrufe des Stands übergibt, hält kein Fall: Ohne das Argument bleiben alle 13 Fälle grün. Ablauf bei Bruch: `REJECT` mit `lt(add(coalesce(rank, amount), 1), 1)`, `rank` der größte `INTEGER`, `amount` vom Typ `DECIMAL` und nicht gesetzt; heute keine Ablehnung, ohne das Argument ist derselbe Fall rot. Der Code selbst ist richtig. | `SPEC-460` Nr. 5 und Nr. 10 c) | `ValidationRules.kt` · `decimalChoices = stand.decimalChoices` | ja — Fall in `ValidationRulesTest`, Probe: heute grün, ohne das Argument rot | Tragende Stelle ohne Fall |
| F-2 | LOW | Zwei weitere Stellen derselben Auswertung hält kein Fall: die UUID-Attribute für die Größenrechnung (`emptySet()` bleibt grün) und der Zweig für einen unbestimmten Wert (`true` statt Fehler bleibt grün). Die erste verschiebt allein die Eingabegrenze; die zweite ist nicht erreichbar, solange eine Validierung keine berechneten Attribute liest. | `SPEC-460` Nr. 11; `SPEC-461` Nr. 3 f) | `ValidationRules.kt` · `UndeterminedValue -> throw BlfException(ErrorCode.EVALUATION_BASIS_DORMANT)` | ja — Fall in `ValidationRulesTest` | Tragende Stelle ohne Fall |
| F-3 | LOW | Vier neue Zeilen im Hauptquelltext sind länger als 120 Zeichen: zwei im KDoc, die Parameterzeile von `evaluateView` und der Aufruf des `Evaluator`. | Reviewer-Skill, Zeilenlänge | `ValidationRules.kt` · `Die vorbereiteten Lesesichten einer Validierung.` | ja — Zeilenlänge zählen | Zeile über 120 Zeichen |
| F-4 | INFO | Den vorgesehenen Stand erzwingt die Schnittstelle nicht: `ValidationReads` nimmt dieselben Typen wie der gespeicherte Bestand. Übergäbe der Anschluss die rohen Stores, liefe eine neue oder entfernte Relation gegen den alten Stand. KDoc und Plan §3 nennen die Pflicht; die Matrix des Anschlusses ist noch nicht geschrieben. | `SPEC-461` Nr. 3 b); `SPEC-440` Nr. 5 j) | `ValidationReads.kt` · „Den vorgesehenen Stand zeigen [objects] und [relations]; der Aufrufer stellt ihn her.“ | ja — erst mit dem Anschluss | Pflicht des Aufrufers allein im Text |
| F-5 | INFO | Nennt ein Pfad mit höchstens einem Ziel ein Attribut, das der Zieltyp nicht führt, liefert der `Evaluator` einen fehlenden Wert statt `EVALUATION_ERROR`; bei Sammlungen kommt der Fehler. Der Stand ist auf `main` derselbe, und die Prüfung beim Laden weist ein solches Paket vorher ab. | `SPEC-461` Nr. 6 | `Evaluator.kt` · `val target = path.targets.singleOrNull() ?: return Evaluated(null, emptyList())` | ja — Fall mit gestelltem Pfadbild | Fehlercode nicht an jeder Lesestelle |

## Antworten zu den Schwerpunkten

1. **Sollform:** bestätigt. Der eigene Neubau ergibt 3651 Formen je JDK und keinen Befund, am Vergleichsstand 3562.
   Das Delta ist aus den JVM-Körpern beider Stände neu gebildet, nicht aus `soll.tsv`. Seine Klassen:
   - Neu im Umfang, weil die Auswahl sie jetzt nennt: `AttributeRead`, `AttributeRef`, `CheckedPackage`,
     `RuleChecker$ValueType`. Es sind reine Datenträger.
   - Neu gebaut: `Effect$Reject`, `ManagedTypeIds`, `rejectRule`, `condition`, `validationCondition` samt Meldung,
     `attributeValueType`. `attrType` und `boundedRelationExpression` gab es schon; neu ist ihre Auswahl.
   - Entfallen und mit einem zusätzlichen `boolean` neu: `resultType`, `typeOf`, `typeOf$args`, `typeOf$lambda$1`. Der
     Körper reicht den Wert allein weiter.
   - Geändert: `rule` um den Zweig `REJECT`, `decideRule` durch das Herausziehen von `condition`, `checkTyped` um den
     Zweig `Effect$Reject` und die Lesewege. Der Rest der Differenz sind verschobene Register und Sprungziele.
   - `DECIDE`, berechnete Attribute und Befehlsfelder rufen mit dem Vorgabewert `false`; ihre Prüfung ist unverändert.
     Keine Form eines Prozessübergangs ist betroffen.
2. **Merge:** nichts verloren. Die Sperren aus slice-614 und slice-566 gelten für `REJECT`: Ohne die Argumentprüfung
   für Validierungen werden sechs Fälle rot, ohne die Pfadsperre einer. Vom entfernten Fall stehen die direkten Formen,
   das Literal und `lower` in `PseudonymizedAttributeUseTest`, jetzt auch für `REJECT`. Seine Formen über einen Pfad
   waren dort zulässig und sind jetzt abgewiesen; das ist die Grenze aus slice-614, der Plan nennt slice-615.
   Ein Auslöser ohne Objekttyp kommt bei `REJECT` nicht vor, weil jede Regel einen registrierten Typ hat.
3. **Fehlercode:** durch `SPEC-461` Nr. 6 wörtlich gedeckt. Kein bestehender Fall erwartet den alten Code. Prozess und
   Vorschau behandeln `EVALUATION_ERROR` als Auswertungsfehler, die Neuberechnung nimmt für einen fehlenden Pfad schon
   denselben Code. Die Aufrufer bereiten jeden gelesenen Pfad vor, die Stelle ist also nur bei einem Baufehler
   erreichbar. Ein nicht gebundener Relationsleser bleibt `PORT_NOT_CONFIGURED`.
4. **`ValidationReads`:** Die zweite Sicht ist richtig: Sie lässt genau die erreichten ruhenden Beziehungen aus, hat ein
   eigenes Budget und zählt gleich. Ohne das Auslassen werden drei Fälle rot, ohne die Wertung vier. Erzwungen wird der
   vorgesehene Stand nicht (F-4). `CandidateReads` und `RuleGraphCalculationPreview` überlagern dieselben Typen schon,
   der Anschluss braucht also keine andere Schnittstelle.
5. **Hinweis auf die fehlende Wirkung:** klar gesagt, in Plan §3 („weist bis dahin keine Änderung ab“, mit der Folge
   für `main`) und in `harness/sensors/test.md`. Übergabe und Aktivierung nehmen `REJECT` auf diesem Zweig schon an;
   `docs/user/regelpakete.md` beschreibt das Zielbild. Deshalb trägt allein die Bedingung, dass der Zweig vorher nicht
   nach `main` geht.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-model`: `RulePackage.kt`, `ManagedTypeIds.kt` | geprüft, ohne Befund |
| `blf-rules`: `RuleChecker.kt` und seine Fälle | geprüft, ohne Befund; drei Mutationen rot |
| `blf-catalog`: `TypeRules.kt`, `RejectRuleCatalogTest` | gelesen, ohne Befund |
| `blf-engine`: `RuleStands.kt`, `RelationExpressionReads.kt`, `ValidationReads.kt` | geprüft, außer F-4 ohne Befund |
| Reihenfolge, Typfilter, Audit-Einträge vor einem Fehler | gelesen, ohne Befund; Typfilter als Mutation rot |
| `tools/repo/process-proof/` | geprüft, ohne Befund |
| Entfernte oder abgeschwächte Fälle gegenüber `main` | keine |
| Inline-Suppression, ADR-Änderung, Schwellen | keine im Diff |
| Stempel und Matrix | nicht neu gefahren; Sache des Gate-Laufs und des Verifiers |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall · Zeile über 120 Zeichen · Pflicht des Aufrufers allein im
Text · Fehlercode nicht an jeder Lesestelle

## Verdikt

**Merge-blockierend:** nein für die Weiterarbeit auf dem Zweig; kein Befund zeigt ein falsches Verhalten. F-1 ist eine
behebbare Lücke dieses Slice und gehört vor seinen Merge geschlossen, ohne eigene Nachschau. Nach `main` geht der Zweig
erst mit dem Anschluss an den Schreibpfad; dieser Teil bekommt ein eigenes Review.

**Übergabe:** Findings gehen an den Implementer, die Klassen in die Closure §7. Der Report ersetzt keine Verifikation.

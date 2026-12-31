# Review-Report: slice-699 — 2026-12-30

**Review-Art:** Code, unabhängige Nachschau zu F-14 bis F-17.

**Gegenstand:** slice-699, gemeinsamer Vorgänger auf main `2b630e52bff72b04f8d9646126cc53626e5e96b9`.
Die lokalen Prüfstände auf dem Zweig `slice-699` umfassen die Dateien aus §3 des Slice.

| Stand | Geprüfter Commit |
|---|---|
| Voriger Reviewstand | `0baed27c21e019b012e79f16f760fad654b8ce5f` |
| Ergänzung des Prüfplans | `129251623a655f1772bb4fb152e75c7696bb58fd` |
| Lieferstand | `5119d56c909d4dc96322d858203ff339ea7ba88f` |

Die vollständige Pfadliste stimmt mit dem Git-Vergleich überein. Ohne `stempel/` ergeben sich folgende SHA-256-Werte.

| Vergleich bis zum Lieferstand | SHA-256 |
|---|---|
| Seit dem gemeinsamen Vorgänger | `15e35e2f2d290fbb3a7fe47df44af946073ffb52b9366ff5b6c3719baad3dad3` |
| Seit dem vorigen Review | `c67af4bcdfde0abf9590a0cd8272446b87a4fba74984c62c7329557d2dd7e6e6` |

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- slice-699 §§1–4 und 6, insbesondere die Ergänzung in §3 zu Z1, R11, Z4, Z7, R3 und Z2.
  Vorige Berichte zu F-1 bis F-17, Übergabe, Diffs, Laufberichte und archivierte XML-Suiten.
  Abgrenzung zu slice-616, slice-621, slice-622, slice-703 und slice-750.
  Frühere Befunde zu slice-303, slice-648, slice-696 und slice-787.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h) und Boundary zum Scheitern nach
  späterer Änderung, [ARC-004](../../spec/architecture.md#arc-004).
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 2 bis 4 und 6,
  [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) Nr. 1 bis 6,
  [ADR-0212](../plan/adr/0212-weiterlaufen-bei-unbestimmtem-attribut.md), jeweils in geltendem Umfang.
  Abgleich mit [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) und
  [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md).
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 2 und 4,
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und 2,
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §§3–6, `harness/README.md`, `.claude/agents/reviewer.md` und
  `.claude/commands/implement-slice.md` Schritte 14 und 18–22, „Läufe und Speicher“.

**Abgleich der Spezifikation**

Suche im gesamten Dokument nach `SPEC-(123|124|386|401|402|457|462)`, `POL-E2E-064`, `CommandRejected`,
`REPLACE_RELATION`, `OWN_ADVANTAGE_REJECTED`, `EVALUATION_BUDGET_EXCEEDED`, `PROVENANCE_MISSING`,
`RETURN_LIMIT`, `PROCESS_STEP_SELECTION`, `processSelection`, `REJECTED_FALLBACK`, `rejectedCode`,
`branchReturns`, `afterRejection`, `originalState`, `adoptedCauses`, `omitted`, `result`, „liest“ und „gelesen“.
Maßgeblich sind [SPEC-123](../../spec/specification.md#spec-123--audit-ereignis) Z. 3922–3944,
[SPEC-124](../../spec/specification.md#spec-124--prozessinstanz) Z. 4720–4753,
[SPEC-401](../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 3 e), Nr. 4 a) (5) bis (7),
b) bis f), h) und k), besonders Z. 6018–6025, 6075–6080, 6261–6265 und 6355–6411.
Weitere Bezüge sind SPEC-402 Nr. 7 e), SPEC-457 Nr. 6 b) bis d), SPEC-460 Nr. 10 und 11,
[SPEC-462](../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities)
Nr. 1 bis 4 sowie POL-E2E-064.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-18 | HIGH | Liest eine Weiche das ausgelassene Feld und wertet die folgende Regel erfolgreich nur ein anderes Feld aus, gilt das Ergebnis von N. Die Instanz kann ohne Auswahl und ohne den auf O fälligen Entzug enden. | SPEC-401 Nr. 4 h) fünfzehntens, k) (4), (5), SPEC-123, slice-699 §3 | `ProcessStandwahl.kt` Z. 350–364 · `val reads = n.evaluated.inputs.ruleDependencies?.reads.orEmpty().mapTo(mutableSetOf()) { it.attributeId }` | nein, der neue Fall prüft die Weiche bei einem Fehler | Gelesene Wegeingabe bei erfolgreicher Regel übergangen |
| F-19 | HIGH | Nach einer belegten eigenen Schreibung ohne Liste läuft die Nachprüfung des damaligen O über ein noch ausstehendes Warteziel hinweg. Ein Fehler der erst dahinter fälligen Regel hält den bereits erreichten Entzug auf N auf. | SPEC-401 Nr. 4 a) (6), c), [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 4 | `ProcessStandwahl.kt` Z. 625–627 · `val o = candidate(tx, historical, definition, ProcessDecisionBasis.Candidate.O, original, lockedVersion)` | nein, der Timerfall hat keine eigene Schreibversion | Vorschau legt eine künftige Verzweigung vorzeitig fest |

### Gegenfälle

Beide Fälle folgen aus dem geprüften Quellstand. Für sie lagen beim Schreiben dieser Nachschau keine roten Läufe vor.

- **F-18.** In `ProcessFallbackRouteTest.kt` Z. 208–226 bleibt nach der ausgelassenen Kopie auf N
  `ziel = nein`, auf O gilt `ziel = ja`. Die erste Weiche führt auf O zu `zusatz`. Im Gegenfall gilt für
  `teiler` auf N der zulässige Wert 2 und auf O weiterhin 1. Auf `zusatz` folgt eine Weiche mit Entzug bei
  Treffer und `END` sonst. Die Auswertung auf N liefert regulär `false`. Die gesperrte Position `ziel`
  steht allein an der ersten Weiche. In `ProcessStandwahl.kt` Z. 348–364 erreicht sie die Prüfung der
  direkten Lesungen von `zusatz` nicht. Das Ergebnis von N führt zum Ende. Die Wegeingabe zählt dagegen
  im Fehlerfall über `ruleInputs` in Z. 374–385. Auf O träfe `zusatz` zu und die Instanz erreichte den Entzug.
  Die Aussage zu den Weichen in `harness/sensors/test.md` Z. 423–425 reicht über den geprüften Fehlerfall hinaus.
  Die vollständige Abdeckung der Wegeingaben umfasst erfolgreiche und gescheiterte Regelauswertungen,
  die aufgehobene Sperre nach einer Fremdnennung und das abgeschlossene, unabhängige Befehlsfeld aus F-16.
- **F-19.** Im Timerfall aus `ProcessFallbackRouteTest.kt` Z. 143–165 fehlt wie in Z5 die Liste.
  Auf N führt die erste Weiche zur Kopie und von dort zum Entzug. Die Kopie gelingt und ändert das
  auslösende Objekt. Auf O führt die Weiche zu `pause` und erst danach zu `zusatz` mit einem direkten
  Teiler 0. Die Definition enthält keinen Relationspfad. Beim Entzug liest `ProcessStandwahl.kt` Z. 501–506
  die belegte Eigenversion über `ProcessVersionHistory.kt` Z. 113–126. `checkedPositions` wertet beide
  damaligen Kandidaten aus. Sein Abbruchkriterium in Z. 546 sucht allein die Kopie. O erreicht sie nie.
  `walk` läuft in Z. 766–772 über die Pause hinweg. Der Fehler aus `zusatz` erreicht Z. 213 vor der Wahl
  des regulär auswertbaren N. Die Einschränkung der äußeren Vorschau in Z. 179–194 greift hier nicht.
  Für die seit F-4 und F-14 wiederkehrende Klasse ist die vollständige Abdeckung der Kandidatenaufrufe
  erforderlich, einschließlich der Prüfung der Eigenschreibungen mit und ohne Liste.

### Ausgang je Befund des vorigen Reviews

| ID | Ausgang | Nachvollzogener Beleg |
|---|---|---|
| F-14 | Ausgangsfall behoben | `ProcessRejection.kt` Z. 81–108 und `ProcessFallbackRouteTest.kt` Z. 143–165. Der Wechsel erreicht die Pause ohne vorzeitige Auswertung für beide Resultate und für den gestellten Fehler. Die Bestandsvariante bleibt in F-19 offen. |
| F-15 | behoben | `ProcessRejection.kt` Z. 27–29, `ProcessStandwahl.kt` Z. 251–261 und `ProcessCommandStep.kt` Z. 237–238, 316–333, 471 und 495. Der Versuch zählt mit dem Fehler von N, die Abweisung von O bleibt sichtbar. `ProcessRejectionTest.kt` Z. 490–504 und der erfolgreiche Gegenfall in `ProcessFallbackRouteTest.kt` Z. 93–108 trennen Zählung und Code der Auswahl. |
| F-16 | Ausgangsfall behoben | `ProcessRejection.kt` Z. 110–123 trennt beim Fehler die Weichen und die Regel vom abgeschlossenen Befehlsfeld. `ProcessFallbackRouteTest.kt` Z. 174–226 prüft den Folgeentzug mit Code, den fehlenden Folgeentzug mit Versuch und die Wegeingabe beim Fehler. Die erfolgreiche Folgeauswertung bleibt in F-18 offen. |
| F-17 | behoben | Alle drei Glieder in `ProcessCommandStep.kt` Z. 329 wurden einzeln entfernt. Die zugehörigen roten Fälle sind unten aufgeführt. |

### Laufbelege und Grenzen

Die Nachschau lief lesend im eigenen Abzug per `git archive`. Ich habe keine Builds, Tests oder Mutationen
gestartet. Drei lesende Python-Aufrufe zur Auswertung der gelieferten Belege liefen ohne den vorgeschriebenen
Speicherdeckel, ohne `timeout` und ohne `-I`. Die Zählungen der XML-Suiten und den Abgleich der Stempel habe ich
mit `awk` wiederholt. Der Lieferbaum blieb unberührt.

Auf JDK 21 und 25 meldet `r2red` je 357 Fälle mit drei Fehlern. Alle drei Varianten von F-14 fallen auf,
F-15 endet mit `FAILED` und F-16 liefert den fehlenden Code bzw. `STEPPED` anstelle von `RETRY`.
In `r2branch` fällt bei Entfernung der Weicheneingaben genau der Fall in Z. 208 unter 358 Fällen je JDK aus.

Für F-17 belegt jeder getrennte Lauf 354 Prozessfälle je JDK. Die Zeilen beziehen sich auf
`ProcessRejectionTest.kt` im Lieferstand.

| Lauf | Entfallenes Glied | Rote Fälle je JDK |
|---|---|---|
| `r2replace` | `replace` | Z. 467, beide Varianten mit Rollen- oder Beziehungsentzug vor einem weiteren Entzug |
| `r2later` | `route.later` | Z. 444, 510, 527, letzter Entzug mit zweitem Fehler, fehlende Eingabe und Begünstigung nach dem Wechsel |
| `r2rejection` | `rejection != null` | Z. 426, Auswertungsfehler der Ersetzung vor einem weiteren Entzug |

Die archivierte Auswahl aus `r2fixed` und `r2final` enthält je JDK 80 erfolgreiche Fälle in fünf Prozesssuiten,
darunter acht in `ProcessFallbackRouteTest` und 28 in `ProcessRejectionTest`. Die 358 Fälle des gesamten Moduls
sind in dieser Auswahl nicht einzeln nachzählbar. Die Hashes der beiden regulär gelaufenen Prozesseinheiten
entsprechen den im Schlusslauf übernommenen. Die sechs neuen Fälle sind mit passenden Tags in der Fallliste
enthalten. Die Auswertung des Teilers 0 ist im Testdouble gestellt.

Der kombinierte Lauf auf dem Lieferstand mit `make gates` und `make stempel-check` endet mit Exit 0.
53 von 53 stempelbaren Einheiten wurden übernommen. Einschließlich der Persistenz und ihres DDL-Generators
stimmen 55 verschiedene protokollierte Eingangshashes mit den Dateien und deren `PASS` überein.
`make contract-test` meldet 637 erfolgreiche Vertragsfälle, `make spec-abdeckung` 4940 gekennzeichnete
Fälle und null Befunde. `make process-proof-check` meldet je JDK 4049 Formen ohne Befund.
Die Bindung umfasst auch `select` und dessen Standardwert. Der frühere Vorlauf von `make e2e-embedded`
auf `26b0e028b304ce4a0e480d9d2be2aa5335964afe` umfasst 465 grüne Fälle einschließlich der sechs zur Fortsetzung.

Für Archiv und Keycloak meldet `make stempel-check` ungültige Integrationseingänge.
Der gemeinsame Stand mit slice-562, `make integration-test`, die erneute Stempelprüfung und der
E2E-Abschluss bleiben gemäß Plan offen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-process/src/main` · Fehlerzählung, Code der Auswahl und Bedingung der Ersetzung | geprüft, ohne Befund |
| `blf/core/blf-process/src/test` · Gegenfälle zu F-15 und F-17 | geprüft, ohne Befund |
| `docs/developer` · Kennungen der sechs neuen Fälle | geprüft, ohne Befund |
| `docs/plan/planning` · Dateien und Abgrenzung der geänderten Prüfung | geprüft, ohne Befund |
| `harness/` · Zuordnung der Targets | geprüft, ohne Befund |
| `harness/sensors/` · Beschreibung der JVM-Auswahl | geprüft, ohne Befund |
| `tools/repo/process-proof` · Auswahl und Sollformen der geänderten Methoden | geprüft, ohne Befund |
| `stempel/` · im Schlusslauf übernommene Einheiten | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Gelesene Wegeingabe bei erfolgreicher Regel übergangen ·
Vorschau legt eine künftige Verzweigung vorzeitig fest

## Verdikt

**Merge-blockierend:** ja. In F-18 kann der Entzug entfallen, in F-19 scheitert der Versuch vor dem Entzug.

**Übergabe:** Zurück an den Implementer. Die Klassen gehen in §7 der Closure und den Zähler.
Die Prüfung der Lieferpunkte und der abschließenden Laufbelege bleibt beim Verifier.

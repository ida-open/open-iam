# Review-Report: slice-699 — 2026-12-30

**Review-Art:** Code, unabhängige Nachschau zu F-18 und F-19 sowie den direkt betroffenen Nachbarfällen.

**Gegenstand:** slice-699, gemeinsamer Vorgänger auf main `2b630e52bff72b04f8d9646126cc53626e5e96b9`.
Die lokalen Prüfstände auf dem Zweig `slice-699` umfassen die Dateien aus §3 des Slice.

| Stand | Geprüfter Commit |
|---|---|
| Voriger Reviewstand | `5119d56c909d4dc96322d858203ff339ea7ba88f` |
| Ergänzung zu Weichen und Vorschau | `04fb350ce6ef9801f41b0192964639976af393df` |
| Ergänzung zum gespeicherten Weg | `3c00741a94af5cedbf12e692bd91666c4655a82b` |
| Lieferstand | `5ff31d72cb12c5c7a215436296f63af570cd01c0` |

Die Pfadliste stimmt mit dem Git-Vergleich überein. Für die abgeglichenen Diffs gelten folgende SHA-256-Werte.

| Umfang | SHA-256 |
|---|---|
| Seit dem gemeinsamen Vorgänger ohne `stempel/` | `fc8eaf1187fb304e6d7eac02b8a7e37ee4ae67fcc959d5907134f84d8f4f312a` |
| Seit dem vorigen Review ohne `stempel/` | `f0e9912cf900b41aaddb671cdee1c68dbff1b908994dee6e08e0e063c40da3d9` |
| `r3core` vor neuen Sollformen | `585e62d4f7ad021a269c134b20a809e702beb22b78fae4026cb0321ad3cff9d4` |
| Delta der JVM-Sollformen | `afd6ad8d4a1b826bc78fa239c4a8ef222596a93661d25613d0ea99c3f7b09a2a` |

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

- slice-699 §§1–3 und 6 mit Z1, Z4, Z5, Z7 und R11, Berichte zu F-1 bis F-19, Übergabe zur vierten Nachschau,
  Git-Vergleiche, Mutationsdiffs, Laufprotokolle, Fallliste und XML-Belege.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h),
  [ARC-004](../../spec/architecture.md#arc-004). Abgrenzung zu slice-616, slice-621, slice-622, slice-703
  und slice-750 sowie Befunde zu slice-303, slice-648 und slice-787.
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 2 bis 4, 6 und 7,
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md),
  [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) Nr. 1 bis 6,
  [ADR-0212](../plan/adr/0212-weiterlaufen-bei-unbestimmtem-attribut.md), jeweils in geltendem Umfang.
  Abgleich mit [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) und
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md).
- [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5,
  `AGENTS.md` §§3–6, `harness/README.md`, `.claude/agents/reviewer.md` und
  `.claude/commands/implement-slice.md` Schritte 14, 18–22 sowie „Läufe und Speicher“.

**Abgleich der Spezifikation**

Suche im gesamten Dokument nach `SPEC-(123|124|386|401|402|457|462)`, `POL-E2E-064`, `CommandRejected`,
`REPLACE_RELATION`, `OWN_ADVANTAGE_REJECTED`, `EVALUATION_BUDGET_EXCEEDED`, `PROVENANCE_MISSING`,
`RETURN_LIMIT`, `PROCESS_STEP_SELECTION`, `processSelection`, `REJECTED_FALLBACK`, `rejectedCode`,
`branchReturns`, `afterRejection`, `originalState`, `adoptedCauses`, `omitted`, `result`, „liest“, „gelesen“,
„Kurzschluss“, „jedes Argument“ und „tatsächlich gelesen“.

Gelesen wurden [SPEC-123](../../spec/specification.md#spec-123--audit-ereignis) Z. 3930–3944,
[SPEC-124](../../spec/specification.md#spec-124--prozessinstanz) Z. 4720–4753,
[SPEC-401](../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 3 e), Nr. 4 a) (5) bis (8),
b) bis d), h), i) und k), besonders Z. 6018–6025, 6075–6080, 6261–6265 und 6355–6411.
Weitere Bezüge sind SPEC-402 Nr. 7 e), SPEC-457 Nr. 5 b), d) und e), SPEC-460 Z. 10300 und 10409,
[SPEC-462](../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities)
Nr. 1 bis 4 und POL-E2E-064.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-20 | MEDIUM | Die Fallliste weist dem Beleg der Kopie auch k) (1) zu. Selbst bei falscher Erreichbarkeit des Entzugs nach einer Abweisung bleiben alle vier Varianten grün, weil beide Befehle regulär wirken. | `.claude/commands/implement-slice.md` Schritt 18, [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5 | `ProcessFallbackRouteTest.kt` Z. 305 · `@spec SPEC-401 Nr. 4 a) (6), c), k) (1)` | ja, Zuordnung in der Fallliste von `make spec-abdeckung` und Abgleich mit dem Test | Tag reicht über den geprüften Fall hinaus |

### Ausgang je Befund des vorigen Reviews

**F-18 ist fachlich behoben.** In `ProcessStandwahl.kt` Z. 349–359 zählen die direkten Lesungen der Regel
und die Eingaben der durchlaufenen Weichen. `ProcessRejection.kt` Z. 110–140 verfolgt dafür die verwendeten
Resultate rückwärts. Die Lesung im abgeschlossenen Befehl bleibt getrennt. Nur eine jüngere Fremdnennung
derselben Eingabe hebt die Sperre im geprüften Fall auf. Die Beobachtung bezieht sich auf die einzelne Auswertung.
Die Urheber der Weichen und der Fremdänderungen gehen über Z. 358 und 389 in die Fortsetzung ein.
`ProcessCommandStep.kt` Z. 430–439 hält die Wahl und das Ergebnis fest.

`ProcessFallbackRouteTest.kt` Z. 230–274 prüft die Wahl von O mit Entscheidung, Auswahlgrund ohne Fehlercode
und tatsächlichem Entzug sowohl ohne spätere Änderung als auch nach einer neuen Notiz. Nach der Fremdnennung
von `ziel` entscheidet N ohne weitere Auswahl. Z. 276–301 trennt den abgeschlossenen Entzug vom Eingang
der erfolgreichen Regel. Die Gegenstücke bei einem Auswertungsfehler stehen in Z. 168–228.

**F-19 ist fachlich behoben.** `ProcessPathWrite.kt` Z. 60–71 und 138–158 verwendet die Entscheidungen im
Feldbeleg für den damaligen Weg. `ProcessStandwahl.kt` Z. 614–644 bindet bei der Nachprüfung ohne Relationspfad
beide damaligen Kandidaten an dieselbe Vorschaugrenze. Der andere Weg endet vor der ausstehenden Wirkung
nach `ProcessRejection.kt` Z. 81–108. Die Prüfung der einzelnen Feldbelege und der typisierten Wirkung bleibt
in `ProcessHistoricalWrite.kt` erhalten. Bei einem Relationspfad gilt die getrennte Prüfung am gespeicherten
Beleg. Mit Liste liest `ProcessVersionHistory.recorded` die Einträge. Die gesonderte Suche nach a) (7) bei
einem unbestimmten Attribut und leerer Liste ist vom historischen Vergleich unabhängig.

Der Fall in `ProcessFallbackRouteTest.kt` Z. 303–340 prüft den Timer auf der abweichenden Seite von O und N,
jeweils mit und ohne Liste. Die Kopie steht mit Herkunft an Version 3. Danach wirkt genau ein Rollenentzug.
Der Test stellt den Fehler bei Teiler 0 in Z. 343–353. Der Aufruf der Zusatzregel bleibt aus.

**F-20 betrifft die Zuordnung dieses Tests.** Die Fixture weist in Z. 30 keinen Befehl ab. Die Variante mit
`collide()` und Wechsel zum Timer steht in Z. 143–165. Der neue Fall ruft `collide()` nicht auf.
`ProcessCommandStep.kt` Z. 236–254 kehrt nach erfolgreicher Vorbereitung zurück. Ob nach einer Abweisung
ein Entzug erreichbar wäre, bestimmt hier keinen Ausgang. Die Fallliste führt dennoch k) (1).
Wie bei F-10 ist die vollständige Deckung zwischen den geänderten Tags und ihren tatsächlich geprüften
Teilsätzen erforderlich. Die beiden neuen Prüfungen zu F-18 grenzen ihre Tags auf die Ausgänge der Regel ein.

### Laufbelege und Grenzen

Die Nachschau lief lesend in einer eigenen Wegwerfkopie aus `git archive`. Ich habe keine Tests,
Builds oder Mutationen gestartet. Die archivierten roten XML-Ergebnisse stimmen je JDK 21 und 25 überein.

| Lauf | Gegenprobe | Rote Fälle je JDK |
|---|---|---|
| `r3red` | Voriger Stand mit neuen Gegenfällen | 2 von 360, Weiche und Kopie |
| `r3mirror` | Auch der jeweils andere historische Eingang | 1 von 360, Kopie |
| `r3active` | Sperre trotz jüngerer Fremdnennung | 2 von 361, Weiche und bestehender Zuweisungsfall |
| `r3past` | Sämtliche früheren Befehlsfelder zählen | 1 von 361, abgeschlossener Entzug |
| `r3history` | Vorschau für das damalige N ohne Grenze | 1 von 361, Kopie |
| `r3historico` | Vorschau für das damalige O ohne Grenze | 1 von 361, Kopie |

Die XML-Auswahl aus `r3core` und `r3final` enthält je JDK 83 grüne Fälle in fünf Suiten, darunter elf
in `ProcessFallbackRouteTest`. Die Gesamtzahl der grünen Modulprüfungen lässt sich an dieser Auswahl allein
nicht nachzählen. Die Hashes der beiden Prozesseinheiten aus `r3core` stimmen mit denen aus `r3final` überein.
Das Delta der JVM-Sollformen stimmt nach Vereinheitlichung der Diff-Köpfe mit dem Git-Vergleich überein.
Es betrifft `decide`, `checkedPositions`, `expected`, `preview`, `recordedPath` und zugehörige Lambdas.

Der kombinierte Lauf mit `make gates` und `make stempel-check` endete mit Exit 0.
53 von 53 stempelbaren Einheiten wurden übernommen. Einschließlich der Persistenz und ihres DDL-Generators
stimmen 55 verschiedene protokollierte Eingangshashes mit den Dateien und deren `PASS` überein.
`make contract-test` meldet 637 erfolgreiche Vertragsfälle, `make spec-abdeckung` 4943 gekennzeichnete
Fälle und null Befunde. `make process-proof-check` meldet je JDK 4056 Formen ohne Befund.
Für Archiv und Keycloak meldet `make stempel-check` ungültige Integrationseingänge.
Der gemeinsame Stand mit slice-562, `make integration-test`, die erneute Stempelprüfung und der
E2E-Abschluss bleiben gemäß Übergabe offen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-process/src/main` · Weicheneingaben, Fremdnennung und historische Vorschau | geprüft, ohne Befund |
| `blf/core/blf-process/src/test` · Wirkungen, Entscheidungen und Gegenfälle zu F-18 und F-19 | geprüft, ohne Befund |
| `docs/developer` · Zählung der neuen Fälle in der Matrix | geprüft, ohne Befund |
| `docs/plan/planning` · Planung der fachlichen Änderungen und Dateiumfang | geprüft, ohne Befund |
| `harness/` · Zuordnung der Targets | geprüft, ohne Befund |
| `harness/sensors/` · Beschreibung von Weichen, Vorschau und JVM-Auswahl | geprüft, ohne Befund |
| `tools/repo/process-proof` · Auswahl und Sollformen der geänderten Methoden | geprüft, ohne Befund |
| `stempel/` · im Schlusslauf übernommene Einheiten | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tag reicht über den geprüften Fall hinaus

## Verdikt

**Merge-blockierend:** ja, F-20 gemäß Implementierungsschritt 21. Beide fachlichen Korrekturen tragen.

**Übergabe:** Zurück an den Implementer. Die Klasse geht in §7 der Closure und den Zähler.
Die Prüfung der Lieferpunkte und der abschließenden Laufbelege bleibt beim Verifier.

# Verifikation zu slice-326 — 2026-12-11

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Spezifikation, mit Plan-vs-Code-Diff.

**Gegenstand:** `slice-326`, Zweig `slice-326`. Startstand `54827e32c`, Kopf des Zweigs vor dem Merge `f11529cb3`
(Nachschau r2 abgelegt), Merge von `main` (`24b8b0967`) als `47f3f0cc5` = verifizierter Stand. Konflikte des Merges in
`spec/specification.md` und `tools/repo/coverage/untergrenzen.txt`, gelöst mit `blf-engine 70` aus dem Slice und
`blf-policy 65` aus `main`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-11.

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

- Plan `slice-326` §1 bis §6, darin der Vermerk des Architects, die Fortschreibungen des Implementers und beide
  Mutationstabellen in §3; §7 ist leer.
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md); `SPEC-388` Nr. 1 d), `SPEC-304` Nr. 1
  (`CVP-CT-01`), `SPEC-001`, `SPEC-539`, `SPEC-386` Nr. 9 (Vermerk und `baseline`).
- Reviews `2026-12-11-slice-326-code.md` (F-1 bis F-7) und `2026-12-11-slice-326-nachschau.md` (N-1), beide nicht
  merge-blockierend; offen F-1 (angenommen) und F-5 (Träger benannt, nicht eingetragen).
- slice-331 und slice-334 (beide `open/`).
- Sensor-Belege des Implementers: Mutationstabellen in §3, Stempel und Gate-Nachweis bis `c82e31e03`
  (`.harness/state/gates-passed.head` im Arbeitsbaum = `c82e31e03`). **Für den Merge-Stand `47f3f0cc5` lag kein
  Gate-Beleg vor**; alle Sensoren unten hat der Verifier selbst gefahren.
- AGENTS.md §3, §4, §6.

---

## Eigene Läufe

Strikt nacheinander. `make gates` in der Kopie mit kurzem Pfad `/Development/ida-open/v326` (Klon ohne Hardlinks,
`checkout 47f3f0cc5`, Werkzeuge aus `.harness/state` des Arbeitsbaums kopiert), unter
`systemd-run --user --scope -p MemoryMax=12G`; die Kopie ist danach entfernt. Die Durchstiche im Arbeitsbaum, ebenfalls
mit 12 GB. Vor jedem Durchstich und unmittelbar vor dem Start prüfte `docker ps` auf fremde Durchstich-, PostgreSQL- und
Keycloak-Container. Vor `make durchstich` und `make durchstich-keycloak` lief allein die Registry von k3d. Nach
`make durchstich-keycloak` liefen zwei fremde Durchstiche (Arbeitsbäume slice-330 und slice-323); der Verifier
wartete 781 s, 13 Prüfungen im Abstand von 60 s, bis beide beendet waren. Eigene Container haben die Skripte selbst
entfernt; fremde wurden nicht berührt.

| Lauf | Stand | Exit | Dauer | Fälle | Anmerkung |
|---|---|---|---|---|---|
| `make gates` | `47f3f0cc5` | **2** | 662 s | — | `make test` rot: `:blf-policy:compileTestKotlin FAILED`, `MutationModelComparisonTest.kt:76:13 Unresolved reference 'ObjectValuePreviewResult'` (V-1). `environment-check` und `baseline-verify` grün, die Gate-Kette endet an `test`. 35 von 45 Einheiten übernommen; `test-blf-engine`, `test-blf-testing`, `test-referenzanwendung` je JDK 21 und 25 `gelaufen PASS`, `test-blf-policy` je JDK `ERROR`. Wegen Gradle-Exit 1 behält `stempel.sh` je Einheit den Altbeleg und löscht die beiden Stempel der Stichprobe; **kein Stempel geschrieben**, daher nichts kopiert, kein Commit, kein zweiter Lauf. |
| `make port-signaturen-check` | `47f3f0cc5`, Arbeitsbaum | 0 | — | — | einzeln, weil `make gates` vorher endete |
| `make docs-check-host` | `47f3f0cc5`, Arbeitsbaum | 0 | — | — | 2081 Dateien, 0 Befunde |
| `make architecture-check` | `47f3f0cc5`, Arbeitsbaum | 0 | — | — | 0 Befunde |
| `make compose-pin-check` | `47f3f0cc5`, Arbeitsbaum | 0 | — | — | 12 Image-Zeilen |
| `make durchstich` | `47f3f0cc5` | 0 | 802 s | `durchstichTest` 432, 0 Fehlschläge, 0 Fehler, 0 ausgelassen | |
| `make durchstich-keycloak` | `47f3f0cc5` | 0 | 72 s | `keycloakTest` 13, 0/0/0 | |
| `make durchstich-ganzer-weg` | `47f3f0cc5` | 0 | 54 s | `ganzerWegTest` 1, 0/0/0 | |

Fallzahlen aus den JUnit-Berichten unter `referenzanwendung/build/test-results/`. Der Diff ändert Dateien außerhalb von
`docs/`, `spec/` und `stempel/`, die kein Markdown sind; der Beleg nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) ist Pflicht. Die drei
Durchstiche belegen `47f3f0cc5`; die Durchstich-Quellen übersetzen ohne die Testquellen von `blf-policy`.

`make solid-check`, `make coverage-check`, `make stempel-check` und die Fixture-Gates liefen auf `47f3f0cc5` nicht, weil
`make gates` an `test` endete.

**Gegenprobe zum Merge** (Wegwerfkopie `/Development/ida-open/v326g` von `47f3f0cc5`, `MemoryMax=6G`, danach entfernt):
Allein Zeile 76 von `MutationModelComparisonTest.kt` auf `PreviewResult.Values(emptyList(), 0)` gesetzt, dann
`make test` Exit 0 (649 s; `test-blf-policy` je JDK `PASS`) und `make coverage-check` Exit 0, 22 Module, 0 unter der
Untergrenze. Die Stempel dieser Kopie stammen aus einem geänderten Stand und sind nicht übernommen
(AGENTS.md §3.8). Damit ist V-1 der einzige Grund für das rote `make test`.

**Ist nach dem Merge** (Bericht von `make coverage-check` der Gegenprobe):

| Modul | Zeilen | Untergrenze | Regel nach `SPEC-539` | Ergebnis |
|---|---|---|---|---|
| `blf-engine` | 71,6 % (2278 von 3178) | 70 | größtes Vielfaches von 5 unter 71,6 = 70 | folgt der Regel, kein Hinweis |
| `blf-policy` | 70,0 % (846 von 1208, 70,03 %) | 65 | 70 | Hinweis „nach der Regel waere die Untergrenze 70 %“ (H-3) |

Vor den Fällen der Engine nannte §3 64,2 %, danach 71,2 %; der Merge bringt Code und Fälle aus `main` dazu, die Regel
ergibt weiter 70. `SPEC-539` und `untergrenzen.txt` sind Zeichen für Zeichen gleich (`make docs-check-host` grün, Pin
`coverage-line-floor`); netto gegen `main` ändert sich allein `blf-engine 60` zu `blf-engine 70`, keiner der übrigen 21
Einträge sinkt.

**Mutationsproben** (eigene, dieselbe Wegwerfkopie mit der Korrektur aus der Gegenprobe, je `:blf-engine:test` über
den Gradle-Wrapper mit dem gepinnten JDK 21, offline, `MemoryMax=6G`). Basis: `make test` der Gegenprobe mit
`test-blf-engine` `PASS`, `RuleGraphCalculationPreviewTest` 3 Fälle grün. Beide Stellen hat weder §3 noch ein Review
gefahren.

| Nr. | Stelle | Mutation | Ergebnis |
|---|---|---|---|
| V1 | `RuleGraphCalculationPreview.previewed`, Zeile 95 | `... == null && afterView... == null` zu `\|\|`: ein Wert, dessen Objekt vorher oder nachher fehlt (geplante Anlage oder Löschung), ergibt `MissingInput` | **grün**, 122 Fälle von `blf-engine`, 0 rot (V-2) |
| V2 | `RuleGraphCalculationPreview.evaluate` | `ExpressionBudget(onStep = {})`: ausgewertete Ausdrucksknoten zählen nicht zum Aufwand | **grün**, 122 Fälle, 0 rot (V-3) |

## Was der Diff ändert

`git diff --stat 24b8b0967 47f3f0cc5` (netto gegen `main`):

| Bereich | Netto gegen `main` |
|---|---|
| `blf-api` | `CalculatedValuePreview.kt` (`PreviewValues` mit `ObjectValue?`, KDoc), `CalculatedObjectValuePreview.kt` gelöscht |
| `blf-engine` | `RuleGraphCalculationPreview.kt` (Supertyp, Methodenname, Typnamen), `RuleGraphCalculationPreviewTest.kt` neu |
| `blf-policy` | `ModelRightsChangeGuard.kt`, `MutationModelComparison.kt`, `MutationModelComparisonTest.kt` (Typnamen) |
| `blf-testing` | `CalculatedValuePreviewContract.kt`, `MemoryPreview.kt`, `PolicyDefect.kt`, `PolicyViolationTest.kt` |
| `spec/specification.md` | `SPEC-388` Nr. 1 d), `CVP-CT-01` in `SPEC-304` Nr. 1, `SPEC-539`, drei Historie-Zeilen |
| `tools/repo/` | `ports/signaturstand.txt`, `coverage/untergrenzen.txt` |
| `docs/` | Plan, zwei Reviews, `docs/user/eigenen-adapter-schreiben.md` |
| `stempel/` | Stand `c82e31e03`, vor dem Merge |

`git grep` nach `CalculatedObjectValuePreview`, `previewObjectValues`, `ObjectPreviewValues`, `PreviewedObjectValue`
und `ObjectValuePreviewResult` trifft außerhalb von Plan, `done/` und `docs/reviews/` genau eine Stelle:
`MutationModelComparisonTest.kt:76`, eingebracht durch den Merge (V-1).

## Abgleich mit der Definition of Done

| DoD-Zeile | Beleg | Ergebnis |
|---|---|---|
| Entscheidung des Architects als Satz der Spezifikation mit Historie-Zeile oder ADR | Vermerk in §3 (Variante 2), `SPEC-388` Nr. 1 d) mit zwei Sätzen, Historie 2026-12-11 (zwei Zeilen), ohne ADR- oder Slice-Verweis | erfüllt |
| `blf-api`, `blf-engine`, Signaturstand folgen; Vertragsfälle gegen den festgelegten Vertrag | Diff oben; `make port-signaturen-check` Exit 0; `CVP-CT-01` mit `scores` als `IntegerList`, Defekte `PREVIEW_LIST_AS_MISSING` und `PREVIEW_LIST_AS_SCALAR` in `PolicyViolationTest`; `test-blf-testing` je JDK `PASS` | erfüllt; Lücken V-2, V-3 an den Fällen der Engine |
| Sicht nennt den Vertrag in `ARC-085` und in der Vertragstabelle | `spec/architecture.md`: `ARC-085` und Zeile `CalculatedValuePreview` · `blf-api` · `blf-engine`; keine Änderung nötig | erfüllt |
| `make gates` grün | Lauf auf `47f3f0cc5` Exit 2 | **nicht erfüllt** (V-1) |
| Review mit Report | Code-Review und Nachschau r2 | erfüllt |
| Doku-Update bei Änderung eines öffentlichen Vertrags | `blf-api` ist nach `SPEC-440` Nr. 6 keine öffentliche API; der Aufbau des Testkits steht in `docs/user/eigenen-adapter-schreiben.md` | erfüllt |
| Closure-Notiz, Register, Ausgänge der Risiken, Paarungen | §7 leer | offen bis zur Closure (A-2 bis A-5) |

**Abgleich mit „Ausdrücklich NICHT“ und den Grenzen der Vorgänger:** Keine DoD-Zeile sagt Verhalten der Vorschau oder
Fälle am Guard zu; beides schließt §1 aus. Die Fälle gegen `RuleGraphCalculationPreview` nimmt §1 ausdrücklich herein
und begründet das mit slice-334 und `wave-011-testabdeckung`. Kein Befund an der DoD.

## Entscheidungs-Konformität

Prüfung jedes Teils von `SPEC-388` Nr. 1 d) gegen Code und Fälle:

| Teil der Aussage | Code | Fall | Ergebnis |
|---|---|---|---|
| Einziger Vertrag für die Vorschau berechneter Objektwerte, abgegrenzt von `UndeterminedValuePort.preview` | ein Interface in `blf-api`, einzige Umsetzung `RuleGraphCalculationPreview`; zweiter Name entfernt | `git grep` oben | erfüllt bis auf V-1 |
| `PreviewValues { before: ObjectValue?, after: ObjectValue? }` | Typ wörtlich; Signaturstand gleich | — | erfüllt |
| Jeder Wert in seiner Form nach `SPEC-001`, auch eine Liste | Engine reicht `ObjectValue` ohne Projektion durch; keine Verzweigung nach Wertart in der Vorschau | Engine: `IntegerList` vorher und nachher, Ordnung nach REG-E2E-016; Katalog: `CVP-CT-01` mit `IntegerList`; Gegenproben Liste als `MissingInput` und als Einzelwert rot | erfüllt für `IntegerList`; `TextList`, `DecimalList`, `Decimal`, `Date`, `DateTime` ohne eigenen Fall, ohne eigenen Code-Pfad (H-1). Ein blockierter Listenwert ist nicht darstellbar (H-2) |
| `MissingInput` allein bei fehlender Referenz, nie bei der Form | `PreviewMissing` an zwei Stellen, beide fehlende Objekte | Beziehung zu unbekannter Person und unbekannter Kandidat ergeben `MissingInput`; Liste ergibt Werte | positiv belegt; „allein“ gegenüber geplanter Anlage oder Löschung ohne Fall (V-2) |
| Aufwand: `effort` in `0..remainingEffort`, erster Schritt über der Grenze `LimitExceeded`; Zählung je Beziehung und Ausdrucksknoten nach `SPEC-172` | `PreviewEffort.step` vor jedem Schritt, `consumed >= max` | `remainingEffort` gleich dem gemeldeten Aufwand ergibt Werte, eins darunter `LimitExceeded` | Grenze belegt; die Zählung selbst nicht, die Erwartung des Falls stammt aus dem Lauf (V-3) |
| Keine Schreibwirkung | unverändert | `CVP-CT-01` und Schreib-Defekte | erfüllt |

**Fälle gegen das Ist:** Die Erwartungen von `CVP-CT-01` (7 → 11, `[7]` → `[11]`) sind aus Faktor und Eingabe
gerechnet, die der Engine (`[3, 5]` → `[5, 7]`) aus der Ordnung nach REG-E2E-016, nicht aus der Kantenfolge; beide
schreiben nicht das Ist fest. Allein der Aufwandsfall leitet seine Grenze aus dem gemeldeten Aufwand ab (V-3).

**[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) und
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell):** Der Vertrag bleibt Teil des Policy-Ports in
`blf-api`; Modulabhängigkeiten, Schichtung und Fitness Functions bleiben unverändert (`make architecture-check`
0 Befunde). Die Begründung „keine ADR“ im Vermerk trägt. Kein Verhalten der Prüfung auf eigene Vorteile ändert sich;
die drei Durchstiche sind grün.

## Plan-vs-Code-Diff

| Plan §3 | Diff | Abweichung |
|---|---|---|
| `spec/specification.md` `SPEC-388` Nr. 1 d), `CVP-CT-01`, Historie | ja | — |
| `spec/architecture.md` keine Änderung | keine | — |
| `blf-api` `CalculatedValuePreview.kt` update, `CalculatedObjectValuePreview.kt` delete | ja | — |
| `blf-engine` `RuleGraphCalculationPreview` update | ja, nur Namen und Typen | — |
| `blf-engine` `RuleGraphCalculationPreviewTest` neu | ja, drei Fälle | V-2, V-3 |
| `docs/user/eigenen-adapter-schreiben.md` | ja | — |
| `blf-policy` Typnamen | ja | Merge: eine Stelle aus `main` nicht nachgezogen (V-1) |
| `blf-testing` Fall, Speicher-Umsetzung, Defekte | ja | — |
| `tools/repo/ports/signaturstand.txt` | ja | — |
| `untergrenzen.txt` und `SPEC-539` nach der Regel | ja, `blf-engine 70` | — |
| Schritt 6: `grep` leer | auf `c82e31e03` erfüllt, auf `47f3f0cc5` ein Treffer | V-1 |
| Schritt 7: `make gates` | auf `c82e31e03` belegt, auf dem Merge nicht gefahren | V-1 |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | HIGH | Der Merge von `main` übersetzt nicht. `main` bringt mit slice-321 in `MutationModelComparisonTest` die Hilfsfunktion `compareDocument`, die `ObjectValuePreviewResult.Values` aufruft; der Typ entfällt in diesem Slice. Textuell ohne Konflikt, semantisch gebrochen. `make test` und damit `make gates` sind auf `47f3f0cc5` rot; für den Merge lag kein Gate-Beleg vor (`gates-passed.head` = `c82e31e03`). Dieselbe Klasse wie F-1 des Code-Reviews (Stand übersetzt nicht), jetzt am Merge. | DoD „`make gates` grün“; Plan §3 Schritt 6 und 7; AGENTS.md §6 | `MutationModelComparisonTest.kt:76` · »ObjectValuePreviewResult.Values(emptyList(), 0), MutationEffort(1000))« | ja — `make gates` Exit 2; Gegenprobe mit `PreviewResult.Values` grün | Stand des Zweigs übersetzt nicht |
| V-2 | LOW | `SPEC-388` Nr. 1 d) sagt „`MissingInput` folgt allein einer fehlenden Referenz“ und „Eine ausdrücklich geplante Anlage hat einen abwesenden Vorherstand“ (`null`, ebenso nachher bei Löschung). Kein Fall in `make test` belegt die Gegenseite: Fehlt das Objekt nur vorher oder nur nachher, muss ein Eintrag mit `null` entstehen, nicht `MissingInput`. Probe V1 macht daraus `MissingInput` und bleibt in allen 122 Fällen von `blf-engine` grün. | `SPEC-388` Nr. 1 d); Plan §3 „Fehlende Referenz“ | `RuleGraphCalculationPreview.kt` · »if (beforeView.find(ref.typeId, ref.objectId) == null && afterView.find(ref.typeId, ref.objectId) == null)« | ja — Probe V1 | Negativseite einer Allein-Aussage ohne Fall |
| V-3 | LOW | Der Aufwandsfall prüft die Grenze relativ zum gemeldeten Aufwand. Ob dieser nach `SPEC-172` zählt (jede geprüfte Beziehung und jeder ausgewertete Ausdrucksknoten), prüft kein Fall: Probe V2 zählt keine Ausdrucksknoten mehr und bleibt grün. Die Erwartung des Falls stammt aus dem Lauf, nicht aus der Spezifikation. | `SPEC-388` Nr. 1 d) Absatz `remainingEffort`; slice-331 DoD „keine Erwartung aus der Ausgabe eines Laufs“ als Muster | `RuleGraphCalculationPreviewTest.kt` · »val effort = values(preview.preview(tx, tenant, raised, selection)).effort« | ja — Probe V2 | Orakel aus dem Lauf |
| H-1 | INFO | Die Form-Aussage ist allein mit `IntegerList` belegt. Die Vorschau verzweigt nicht nach Wertart; M1 des Reviewers (jeder Nicht-`TypedValue` wird `MissingInput`) wird rot. Ein Fall je Listenart trüge keinen weiteren Code-Pfad. | `SPEC-001`, `SPEC-388` Nr. 1 d) | `RuleGraphCalculationPreviewTest.kt` · »DataType.LIST, elementType = DataType.INTEGER« | nein | — |
| H-2 | INFO | `SPEC-386` Nr. 9 und `SPEC-388` Nr. 1 nennen `baseline` als `ObjectValue`; `RecalculationBlock.baseline` in `blf-api` ist `TypedValue?`, und `RecalculationRightCheck.block` bricht für einen Listenwert mit `POLICY_UNAVAILABLE` ab. Ein blockierter Listenwert erreicht die Vorschau deshalb nie; die Aussage „auch eine Liste“ gilt nur, weil der Weg davor endet. Bestand vor dem Slice und liegt nach §1 außerhalb („Verhalten“). Träger: keiner gefunden. | `SPEC-386` Nr. 9, `SPEC-388` Nr. 1 d) | `Persistence.kt` · »val baseline: TypedValue?,« | ja — am Code gelesen | Port weicht von der Wertform der Spezifikation ab |
| H-3 | INFO | Nach dem Merge liegt `blf-policy` bei 70,03 %, `make coverage-check` meldet „nach der Regel waere die Untergrenze 70 %“. Die Auflösung `blf-policy 65` aus `main` senkt nichts; Anheben ist nicht Gegenstand dieses Slice. Träger: slice-331 DoD-Zeile Untergrenze. | `SPEC-539` | Ausgabe `make coverage-check` · »blf-policy — nach der Regel waere die Untergrenze 70 %« | ja | — |
| H-4 | INFO | N-1 der Nachschau gilt fort mit neuen Zahlen: `blf-engine` nach dem Merge 71,6 % (2278 von 3178), Untergrenze 70; slice-334 §1 nennt 64,2 % und 60. | slice-334 §1 | slice-334 · »`blf-engine` 64,2 % (2020 von 3146 Zeilen, Untergrenze 60)« | ja | Ausgangszahl eines offenen Slice überholt |

**Klasse über die Runden:** „Stand des Zweigs übersetzt nicht“ tritt nach F-1 (Plan-Commit `6faa142ac`) zum zweiten
Mal auf, jetzt am Merge `47f3f0cc5`. Verlangt ist deshalb die Abdeckung der Klasse, nicht die Korrektur der einen
Zeile: Jeder Commit, der von diesem Zweig auf `main` geht, übersetzt, und der Merge-Stand hat vor der Übergabe einen
eigenen grünen `make gates` (A-1).

## Auflagen an die Closure

- **A-1** — V-1 schließen und die Klasse abdecken. Weil `47f3f0cc5` noch nicht gepusht ist, die Konfliktauflösung
  des Merges um die Zeile 76 ergänzen, statt einen weiteren nicht übersetzenden Stand auf `main` zu bringen; dann
  `make gates` auf dem neuen Merge-Stand, Stempel des Laufs committen, zweiter `make gates` ohne Diff unter `stempel/`.
  §7 nennt jeden Commit des Zweigs, der nicht übersetzt; nach A-1 nur noch `6faa142ac` (F-1, angenommen).
- **A-2** — Durchstiche: Die Läufe dieses Berichts belegen `47f3f0cc5`. Ändert die Korrektur gegenüber `47f3f0cc5`
  allein `blf/core/blf-policy/src/test/` und `stempel/`, nennt §7 den Beleg mit diesen Dateien (AGENTS.md §6); sonst
  laufen die drei Durchstiche nach
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) neu.
- **A-3** — F-5: Die Closure erweitert die DoD von slice-331 um die vier Punkte aus §6 Risiko 2: Abbildung
  `MissingInput` → `POLICY_UNAVAILABLE`, `LimitExceeded` → `POLICY_LIMIT_EXCEEDED`, Buchung des Vorschauaufwands im
  Budget der Prüfung, Wahl zwischen `all` und `withoutDormant` in `MutationModelComparison`. Ausgang des Risikos:
  „weiter offen“, Träger slice-331.
- **A-4** — V-2 und V-3: entweder je ein Fall in `RuleGraphCalculationPreviewTest` (geplante Anlage oder Löschung
  ergibt `null`, nicht `MissingInput`; Aufwand mit einer aus `SPEC-172` gerechneten Zahl) mit roter Probe V1 bzw. V2,
  oder §7 nennt beide mit Träger slice-334, und dessen §1 nimmt sie auf. H-2 bekommt einen Slice in `open/`, §7 nennt
  die Kennung. H-4 geht an den Planner von slice-334.
- **A-5** — §7 mit Lerneintrag und den Finding-Klassen beider Reviews und dieses Berichts; Beobachtungs-Register
  fortgeschrieben; Ausgang für jedes Risiko aus §6 (Risiko 1 entfallen, Risiko 3 `toString` weiter offen mit
  Begründung aus F-7); F-1 als angenommen vermerkt.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 2 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Stand des Zweigs übersetzt nicht (Wiederholung von F-1) · Negativseite einer
Allein-Aussage ohne Fall · Orakel aus dem Lauf · Port weicht von der Wertform der Spezifikation ab · Ausgangszahl eines
offenen Slice überholt

## Verdikt

**DoD nicht erfüllt; Merge-blockierend: ja, bis V-1 geschlossen und `make gates` auf dem Merge-Stand grün ist.**
Belegt auf `47f3f0cc5` sind die Entscheidung in `SPEC-388` Nr. 1 d) mit Historie, die Umstellung von `blf-api`,
`blf-engine`, `blf-policy` und `blf-testing` auf einen Vertrag, der Signaturstand, die Sicht, die Untergrenze
`blf-engine 70` nach `SPEC-539` für das Ist nach dem Merge und die drei Durchstiche. Nicht erfüllt ist `make gates`:
Eine Testdatei aus `main` nennt den entfernten Typ. Die Korrektur ist eine Zeile; die Gegenprobe zeigt, dass danach
`make test` und `make coverage-check` grün sind. V-2 und V-3 blockieren nicht; sie brauchen einen Fall oder einen
Träger (A-4). F-5 hat mit slice-331 einen benannten Träger; die Erweiterung seiner DoD steht aus (A-3).

**Übergabe:** an den Planner und den Implementer. Dieser Bericht ersetzt kein Review; er prüft Zusage und Beleg, nicht
den Diff gegen Plan und Hard Rules.

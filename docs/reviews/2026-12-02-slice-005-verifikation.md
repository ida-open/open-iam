# Verifikation slice-005: Suppression- und SOLID-Gate `make solid-check` — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3 samt
Abweichungen, §6) und Spezifikation, nicht gegen den Diff; das haben Review und Nachschau getan.

**Gegenstand:** slice-005 auf `3c17eec` (detached, Arbeitsbaum `open-iam-verif-005`). Anspruch `ff2c855`/`2f043dc`,
Bau ab `dc67af8`, Korrekturen nach Review und Nachschau bis `e464edc`, Stempel `3c17eec`. Der Plan-Code-Vergleich läuft
ab `96f25f9` (nach dem Move nach `in-progress/`), nicht ab `15c7f0f`: Der Bau (`dc67af8` bis `54862ea`) liegt davor.

**Modell:** claude-opus-5-5 · **Datum:** 2026-12-02 · Rechner open-iam-w3. Implementer w2, Review und Nachschau w1.

**Vorbehalt:** Der Auftraggeber (w3) hat slice-005 weder gebaut noch reviewt, hat aber das Gate-Muster aus slice-045
bis slice-047 (Stempel, Fixture-Sätze, `architecture-check`) begleitet. Die Stellen, die dieses Muster übernehmen
(Satzliste in `tools/repo/stempel.sh`, Fixture-Lauf), sind hier gegen `SPEC-513` gelesen und durch einen ungestempelten
Lauf belegt, nicht aus der Erinnerung.

**Eingang:** Slice-Plan [slice-005](../plan/planning/in-progress/slice-005-solid-check.md);
[Review](2026-12-02-slice-005.md) und [Nachschau](2026-12-02-slice-005-nachschau.md);
[LH-FA-20](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung); `SPEC-077`,
`SPEC-080`, `SPEC-111`, `SPEC-178` bis `SPEC-181`, `SPEC-513` Anm. 6;
[ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md),
[ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md); `AGENTS.md` §3.2, §3.6, §3.8;
Entscheidung des Operators vom 2026-12-02 (Option A, Plan §3).

## Urteil

**DoD bestätigt für die drei Liefer-Punkte, `make gates`, Review und Doku-Update.** Die Closure-Pflichten (Notiz,
Register, Ausgänge der Risiken, Paarungen) sind offen und gehören zur Closure. Kein HIGH, kein MEDIUM; 1 LOW, 3 INFO.
Der Pflichtbeleg nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) liegt
mit diesem Bericht vor: alle drei Durchstich-Targets Exit 0 auf `3c17eec`.

## Läufe (selbst gefahren, auf `3c17eec`)

| Lauf | Exit | Dauer | Beobachtung |
|---|---|---|---|
| `make build-fetch` (mit Netz) | 0 | 42,1 s | Build des Prüfers aufgelöst (`:detekt:aufloesen`, `:aufloesen`) |
| `make gates` | 0 | 27,2 s | `GATE_CHECKS` endet auf `… architecture-fixtures solid-check solid-fixtures stempel-check`; `solid-check: 8 Befund(e), davon 0 FAIL`, `fixtures-solid-check uebernommen PASS`, `stempel-check` gültig; danach kein geänderter Stempel |
| `make solid-check` | 0 | 8,1 s | acht Befunde, je `PASS` mit `AUS-001` bis `AUS-007` |
| `make solid-fixtures` | 0 | 15,4 s | Stempel übernommen (Hash `eb25bbe5…`) |
| `bash tools/repo/solid-fixtures.sh` (ungestempelt) | 0 | 19,9 s | `19 Beispiele, 36 Befunde wie erwartet; 8 Ausnahme-, 10 Konfigurationsfaelle und Pruefmenge ohne Kotlin Exit 2 vor den Werkzeugen, fremde Regel Exit 2 danach` |
| `make durchstich` | 0 | 20,9 s | `BUILD SUCCESSFUL` |
| `make durchstich-keycloak` | 0 | 40,8 s | `BUILD SUCCESSFUL` |
| `make durchstich-ganzer-weg` | 0 | 31,3 s | `BUILD SUCCESSFUL` |

Der ungestempelte Lauf deckt sich mit dem übernommenen Stempel (`AGENTS.md` §3.8: Der Stempel behauptet keinen Lauf,
den es nicht gab).

## Eigene Mutationen

Auf committetem Stand im Arbeitsbaum, je mit `git checkout --` zurückgesetzt; `git status` danach leer. Verschieden von
denen des Reviews (Konfigurationsschlüssel, Suppression-Formen, Fixture-Ausnahmen).

| # | Mutation | Erwartet | Ergebnis |
|---|---|---|---|
| M-V1 | `allowedComplexity: 15` → `40` in `tools/repo/solid/detekt.yml` | rot (Lockerung) | **Exit 0**; sechs Befunde entfallen, fünf gültige Ausnahmen ohne Befund bleiben stumm (V-1) |
| M-V2 | `approvedBy` von `AUS-005` → `w2` | nach Spec nicht rot | Exit 0, `PASS AUS-005` (V-2) |
| M-V3 | `expiresAt` von `AUS-003` → `2026-12-01` (gestern, Projektausnahme) | rot | Exit 1, `JsonReader.kt:138: MAX_CYCLOMATIC_COMPLEXITY FAIL AUS-003`; JUnit `failures="1"` |

## DoD je Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| **1 Suppression**, vier Formen je `SOLID-SUP-01`, Target an `GATE_CHECKS` | bestätigt | `erwartet.txt`: `S01` (`@Suppress`), `S02` (`@file:Suppress`), `J01` (`@SuppressWarnings`, `@java.lang.SuppressWarnings` in Java), dazu `S03`, `S04`, `S06`, `S07`, `J02`, `J03`; ungestempelter Lauf grün. `repo.mk` Z. 95 `GATE_CHECKS += solid-check solid-fixtures`, `make -pn gates` bestätigt. `git grep` nach Suppression in `*.kt`, `*.java`, `*.kts` außerhalb der Fixtures ohne Treffer. `AGENTS.md` §3.2 nennt das Target |
| **2 Heuristiken**, vier Schwellen mit Anfangswerten, je roter Fall, JSON und JUnit XML | bestätigt | `detekt.yml`: 15, 60, 600, 11 = `SPEC-178` bis `SPEC-181`; `H01` bis `H04` je `FAIL`, dazu Fall genau auf der Schwelle; `build/reports/solid-check/` trägt `solid-check.json` (`ruleId`, `modul`, `datei`, `zeile`, `ergebnis`, `exceptionId`) und `solid-check.xml` |
| **3 Ausnahmen nach `SPEC-080`**, gültig Exit 0 mit `exceptionId`, abgelaufen Exit 1 (`ARCH-NEG-06`), unvollständig oder scope-fremd Exit 2, alles in `solid-fixtures` | bestätigt | `A01` `PASS`, `A02` `FAIL` mit `exceptionId`, `A03`/`A04` (Ränder aus F-7, N-3); `E01` leeres Feld, `E02` sieben Felder, `E05` fehlende Datei, `E06` Datei außerhalb der Prüfmenge, dazu `E03`, `E04`, `E07`, doppelte Kennung — je Exit 2 vor den Werkzeugen. Am Projekt: M-V3 |
| `make gates` grün | bestätigt | Exit 0, 27,2 s (Tabelle oben) |
| Review, Report liegt vor, kein Self-Review | bestätigt | Review w1 auf `54862ea` (1 HIGH, 3 MEDIUM), Nachschau w1 auf `5d68bc4` (2 MEDIUM); N-1 und N-2 in `e464edc` mit `S07` und `J03` belegt, N-3 mit `A04`, N-4 in `7ead56b` (slice-064 §1). Implementer w2 |
| Doku-Update | bestätigt | `harness/README.md` §Sensors Z. 72 f., `harness/sensors/solid-check.md` (Vertrag, Regeln, Ausnahmen, Beispiele, Grenze), `AGENTS.md` §3.2, `SPEC-513` Nr. 1 und 3 im eigenen Commit `1afe1d2` |
| Closure-Notiz, Register, Ausgänge der Risiken, Paarungen der Welle | offen bis Closure | §7 „Offen“; §6 führt zehn Risiken mit „bei Closure“ (V-4) |

## Die sieben Ausnahmen gegen die Entscheidung

`tools/repo/solid/ausnahmen.txt` Z. 3–9, `AUS-001` bis `AUS-007`: je acht nicht leere Felder in der Folge von
`SPEC-080`, `owner` und `approvedBy` `operator`, `expiresAt` 2027-03-31, `reviewIssue` `slice-064`, Regel je eine
Schwelle, keine `SOLID-SUP-01`. Jede trägt im Lauf mindestens einen Befund: `AUS-001` `PostgresStores.kt:195`,
`AUS-002` `RuleChecker.kt:119`, `AUS-003` `JsonReader.kt:138`, `AUS-004` `RulePackage.kt:187` und `:275`, `AUS-005`
`OrderProcessor.kt:120`, `AUS-006` und `AUS-007` `Steuerung.kt:145` — acht Befunde, sieben Ausnahmen, wie Plan §3.
`slice-064` liegt in `open/`. Detekt `2.0.0-alpha.6` steht im Katalog, wie entschieden.

## Eingangsliste `fixtures-solid-check` gegen `SPEC-513`

`SATZ_EINGANG[fixtures-solid-check]` in `tools/repo/stempel.sh` Z. 47–49 nennt `tools/repo/solid/detekt.yml`,
`tools/repo/solid/pruefer`, `tools/repo/solid/fixtures`, `tools/repo/solid-check.sh`, `tools/repo/solid-fixtures.sh`,
`tools/repo/gradle.sh`, `gradle/libs.versions.toml`, `gradle/wrapper`, `gradle/jvm-targets.properties`, `gradlew`,
`tools/repo/tool-pins.txt`, `tools/repo/stempel.sh` — dieselben zwölf wie Anm. 6 Nr. 3, kein Rahmen, keine Werte. Nr. 1
nennt den Satz; [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c) ist damit erfüllt.

## Entscheidungs-Konformität

- [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md): Detekt und Konsist tragen `solid-check`;
  Überschreitung ist Befund, außer eine Ausnahme nach `SPEC-080` deckt sie. Konform. Konsist als Programm über
  `JavaExec` statt Test ist in Plan §3 benannt; die Messschwelle aus §6 für eine Folge-ADR (warm > 10 s bzw. > 30 s)
  ist nicht erreicht (8,1 s, 19,9 s).
- [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md): `architecture-check` bekommt keine Ausnahme;
  `.a-check.yml` ist in keinem Commit des Slice berührt. Konform.
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md): Satz erst mit Nennung in `SPEC-513` Einheit,
  `solid-check` über Projektquellen ungestempelt. Konform.
- [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a): Der Slice ändert
  `tools/repo/solid*`, `repo.mk`, `gradle/libs.versions.toml`; Pflichtlauf auf dem verifizierten Stand oben, Exit 0.
- `AGENTS.md` §3.2 (Regel gehalten, Gate in der Kette), §3.6 (siehe V-1), §3.8 (Stempel deckt sich mit dem Lauf).

## Plan §3 gegen den Code

Vereinigung der Dateien aus den Commits mit `slice-005` ab `dc67af8` ohne `stempel/` und `docs/reviews/`: Jede Zeile der
Plan-Tabelle hat ihren Hunk (Detekt-Konfiguration, Build des Prüfers samt Prüfsummen, Ausnahmen, slice-064, beide
Skripte, Fixtures, `stempel.sh`, `gradle.sh`, Katalog, Inventar, `SPEC-513`, `repo.mk`, `harness/README.md`,
Sensor-Doku, `AGENTS.md` §3.2). Ohne Plan-Zeile: `harness/sensors/architecture-check.md` (drei Zeilen, `63ba471`). Im
Ansatz abweichend: Bericht mit Feld `zeile`, fremde Regel endet nach den Werkzeugen mit Exit 2 (V-3).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad |
|---|---|---|---|---|
| V-1 | LOW | Eine gelockerte Schwelle bleibt grün: M-V1 hebt `allowedComplexity` auf 40, `make solid-check` endet mit Exit 0, und die fünf gültigen Ausnahmen ohne Befund melden nichts. Die Sensor-Doku sagt „jede Lockerung braucht eine ADR“, §Grenze nennt die Lockerung über den Wert nicht. Für slice-064 heißt das auch: Eine Ausnahme, deren Befund ein Umbau beseitigt, bleibt stumm stehen und deckt bis 2027-03-31 einen neuen. Keine Zusage gebrochen — `SPEC-077` legt die wirksamen Schwellen in die Konfiguration, §3.6 hält der Reviewer. | `AGENTS.md` §3.6; `harness/sensors/solid-check.md` §Grenze | `tools/repo/solid/detekt.yml`; `tools/repo/solid-check.sh` (Fall `A-GUELTIG-OHNE` grün) |
| V-2 | INFO | `approvedBy` ist freier Text; M-V2 (`w2` statt `operator`) bleibt grün. `SPEC-080` nennt keinen Kreis der Genehmigenden; die Entscheidung „approvedBy operator“ hält das Review, nicht das Gate. | `SPEC-080`; Plan §3 | `tools/repo/solid/ausnahmen.txt` |
| V-3 | INFO | Plan-Text neben dem Code: Plan §3 nennt den Bericht `ruleId\|modul\|datei\|ergebnis\|exceptionId`, der Code schreibt zusätzlich `zeile`; Plan sagt, die Exit-2-Fälle enden vor dem ersten Werkzeug, der Fall fremde Regel endet danach; `harness/sensors/architecture-check.md` fehlt in der Tabelle. Die Sensor-Doku beschreibt jeweils den Code. | Baseline-Regelwerk `modul-09-implementierung.md` §Rücksprungkanten (Plan lebt in §3) | Plan §3 |
| V-4 | INFO | Für die Closure: DoD-Kästchen sind ungesetzt, §7 „Offen“, §6 trägt zehn Risiken mit „bei Closure“, eines als eingetreten. Messwerte dafür: `make gates` 27,2 s, `make solid-check` 8,1 s, ungestempelte Beispiele 19,9 s, Durchstich-Targets oben. | Plan §2, §6, §7 | Plan |

## An den Planner

Kein Ausgang im Code vor der Closure nötig. V-1 gehört in slice-064 (stumme Ausnahme nach Umbau) oder als Zeile in die
§Grenze der Sensor-Doku; V-3 in die Fortschreibung von Plan §3; V-4 in die Closure-Notiz.

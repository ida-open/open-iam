# Verifikation zu slice-327 — 2026-12-10

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Spezifikation.

**Gegenstand:** `slice-327`, Stand `33712e02871c131564ca94020f3bc8b7b81e6b53` auf dem Zweig `slice-327`.
Grundlage ist `git diff main...33712e028` (Merge-Basis `f86cf6275`; `main` steht inzwischen auf `a28796f34`).

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-10.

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

- `slice-327` §1 (Abgrenzung), §2 (die vier Liefer-Punkte und der Gate-Lauf; die Closure-Pflichten macht der
  Planner), §3 mit „Wahlen des Implementers“, „Benannt statt gebaut“, Mutationstabelle, „Befunde des engsten Sensors“
  und „Laufzeit“, §6, §8.
- [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9,
  [ADR-0100](../plan/adr/0100-jacoco-artefakte-allein-agent-und-core.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 1, 3 a) und 4,
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md).
- `SPEC-540` mit Anm. 9; Bezug `SPEC-537` Anm. 8 Nr. 1 bis 4, 6 und 10; Fortschreibung `SPEC-024`, `SPEC-513` Anm. 6.
- Beleg `docs/plan/adr/belege/0099/durchstiche/` (Lauf auf `0999b2e7d`). Ein Code-Review zu `slice-327` lag bei
  Beginn nicht vor; den während der Verifikation abgelegten `2026-12-10-slice-327-code.md` hat sie nicht gelesen.
- **Eigene Läufe** in einem Wegwerf-Arbeitsbaum (`git worktree add --detach`) auf `33712e028`, Werkzeuge aus
  `.harness/state/` kopiert, danach entfernt: `make durchstich` (Exit 0, `durchstichTest` 365 Fälle, 9 min 36 s),
  `make durchstich-keycloak` (Exit 0, 13 Fälle), `make durchstich-ganzer-weg` (Exit 0, 1 Fall), je ohne Fehlschlag,
  Fehler oder Auslassung in den JUnit-Berichten; danach kein Verzeichnis `build/durchstich-abdeckung/` und keine
  Ausführungsdaten — ohne die Variable misst kein Agent. Dann `make gates` (Exit 0, 1 min 38 s, 43 von 45 Einheiten
  übernommen, zwei in der Stichprobe `PASS`, `git status` danach leer). `tools/harness/working-tree-hash.sh` im
  Hauptarbeitsbaum gleich `gates-passed.diffsha`, `gates-passed.head` gleich `33712e028`.
- **Nachrechnung des Belegs** mit `openiam.abdeckung.Abdeckung auswerten` aus `build/stempel/abdeckung/werkzeug`:
  die Messdateien unter `stempel/` des Stands ergeben `roh-test.txt` byte-gleich; die drei Messdateien unter
  `build/durchstich-abdeckung/` des Belegs ergeben `roh-durchstiche.txt` und, mit den Messdateien aus `make test`,
  `roh-vereinigt.txt` byte-gleich. `bericht.tsv` folgt aus den drei Rohausgaben; die Tabelle in der `README.md` des
  Belegs stimmt in allen 22 Zeilen mit `bericht.tsv` überein (Prozent abgeschnitten wie das Skript).
- **Eigene Mutationsproben** am Skript `tools/repo/durchstich-abdeckung.sh` des Stands in einem Wegwerf-Baum mit
  Stellvertretern für `durchstich.sh` und `durchstich-keycloak.sh`, die die Ausführungsdaten des Belegs ablegen; kein
  Docker. Den Durchstich-Lauf mit Agent (rund 9 Minuten) hat der Verifier nicht wiederholt: Der Beleg liegt auf
  `0999b2e7d`, und von dort bis `33712e028` ändern sich allein Dokumente.

---

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| 1 — Target außerhalb von `make gates`, Agent aus dem Katalog an den Durchstich-Tasks, Auswertung von `make coverage-check` je Modul, Zeilen und Zweige allein und vereinigt; Exit 0 mit Bericht, Exit 2 bei Werkzeugfehler oder rotem Durchstich, nie ein Bericht über einen roten Lauf | erfüllt | `repo.mk`: `durchstich-abdeckung` mit Ordnungskante `\| test`, nicht in `GATE_CHECKS`; `make -n gates` nennt es nicht. `openiam.stempel`: Agent nur mit `openiam.durchstich.abdeckung`, ohne `openiam.stempel.lauf`, `isEnabled` allein für `durchstichTest`, `keycloakTest`, `ganzerWegTest`, `toolVersion` aus `libs.versions.toml` (0.8.15); keine neue Komponente in `verification-metadata.xml`. Auswertung ist `Abdeckung.auswerten`, dreimal. Stellvertreter-Lauf ohne Mutation: Exit 0, `bericht.tsv` ab Zeile 2 byte-gleich mit dem Beleg. Exit 2 ohne `bericht.tsv` in eigenen Proben, siehe unten. |
| 2 — `SPEC-<NNN>` in §7 neben `SPEC-537` mit Gegenstand, Messdaten und Ort außerhalb von `stempel/`, Bericht, Exit, Grenze; `harness/README.md` unter den Werkzeugen | erfüllt | `SPEC-540` in der Tabelle §7, Anm. 9 Nr. 1 bis 8 (Gegenstand, Ablauf, Messung, Messdaten unter `build/`, Auswertung, Bericht, Exit, Grenze). `SPEC-537` Anm. 8 Nr. 1 und 10 verweisen auf Anm. 9; Adressierung „`SPEC-537` Anm. 8 Nr. …“ in `SPEC-024`, `SPEC-513` Anm. 6 und `coverage-fixtures.sh` einheitlich, keine Stelle „`SPEC-537` Nr.“ ohne Anm. mehr. Decken-Regel: die hinzugefügten Zeilen nennen keine ADR, keinen Slice, keine Welle. Zeile in `harness/README.md` unter „Werkzeuge — … kein Gate“, Sensor-Datei mit Ausgängen und Grenze. Spec, Sensor-Datei und Skript nennen dieselben Exit-2-Zweige. |
| 3 — erster Bericht auf einem Stand von `main` als Beleg mit Commit, je Modul beide Werte | erfüllt bis auf den Stand (V-1) | `belege/0099/durchstiche/` mit `bericht.tsv`, Rohausgaben, `lauf.log` (Exit 0, `real` 9 min 6 s); Kopf `# stand 0999b2e7d… sauber`. Inhalt nachgerechnet, siehe oben. `0999b2e7d` liegt nicht auf `main` (`git branch --contains` nennt allein `slice-327`), und `main` ist seit der Merge-Basis weitergegangen. |
| 4 — je Liefer-Punkt mindestens eine Mutation mit Exit 2, Tabelle in §3 | erfüllt, mit Grenze (V-3) | Tabelle in §3 mit fünf Zeilen. Die Zweige des Skripts hat der Verifier selbst gesehen (unten). Die zwei Mutationen in `build-logic` (Agent aus, fremdes Paket) sind Aussage des Implementers; ihre Wirkung endet in denselben zwei Skript-Zweigen, die der Verifier mit Stellvertretern rot sah. |
| `make gates` grün | erfüllt | eigener Lauf auf `33712e028`, Exit 0; Nachweis-Dateien gleich Stand und Arbeitsbaum. |
| Review, Doku-Update, Closure-Notiz, Register, Risiken, Paarungen | nicht Gegenstand | Closure-Pflichten, prüft der Planner. Der Code-Review liegt seit der Verifikation als ungetrackte Datei vor. `docs/developer/bauen-und-testen.md` nennt das Target. |

**Durchstich-Beleg nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3
a).** Der Diff ändert `build-logic/`, `repo.mk` und Skripte unter `tools/repo/`; der Beleg ist verlangt. Der Lauf von
`make durchstich-abdeckung` im Beleg fährt die drei Targets mit Agent und ersetzt sie nach dem Plan nicht. Ein
eigener Beleg des Implementers ohne Agent war für den Verifier nicht einsehbar; die drei Targets liefen deshalb im
Wegwerf-Arbeitsbaum auf `33712e028`, alle drei Exit 0. Auflage nach `AGENTS.md` §6 in V-1.

## Konformität mit der Entscheidung

| Frage | Ergebnis | Beleg |
|---|---|---|
| Eigener Lauf außerhalb von `make gates`, mit demselben Werkzeug, berichtet, keine Schwelle, nie gestempelt ([ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9) | ja | Kein Vergleich mit einer Zahl im Skript außer „mehr als null gedeckt“; Messdaten unter `build/durchstich-abdeckung/`, Bericht unter `build/reports/`; keine Datei unter `stempel/` geschrieben. Eintrag in der Spezifikation mit dem Bau (`SPEC-540`). |
| Allein Agent und Core ([ADR-0100](../plan/adr/0100-jacoco-artefakte-allein-agent-und-core.md) Nr. 1, 3) | ja | Plugin `jacoco` nur für den Agent; kein Report-Task wird gefahren, `ant`/`report` nicht aufgelöst; der Lauf mit `--offline --dependency-verification strict` war grün. `verification-metadata.xml` unverändert. |
| Testumgebung außerhalb von `make gates` ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 1) | ja | nicht in `GATE_CHECKS`, `make help` sagt „KEIN Gate“. |
| Einordnung als Messwerkzeug nach Nr. 4, kein Pflichtlauf nach Nr. 3 | offen (V-2) | Nr. 4 nennt allein `make skalierungsmessung`; die Lesart steht als Tatsache in der Sensor-Datei. |
| Agent nur in diesem Lauf, `make test` unberührt | ja | Bedingung `lauf == null`; eigene Durchstiche ohne Variable ohne Ausführungsdaten; `make gates` mit unveränderten Messdateien (`git status` leer). |
| Testklassen des Quellsatzes `durchstich` fallen weg | ja | `testClassesDirs` im Lauf gelesen; in den drei Messdateien des Belegs keine Klasse mit `Durchstich` oder `Test` im Namen. |

## Mutationsproben

Am Skript des Stands, Wegwerf-Baum mit Stellvertretern der Durchstiche, Herkunft und Messdateien aus `make test`.

| Probe | Liefer-Punkt | Mutation | Ergebnis |
|---|---|---|---|
| M0 | 1 | keine | Exit 0, `bericht.tsv` gleich dem Beleg bis auf die Zeile `# stand` (`unbekannt geaendert` ohne git) |
| M1 | 1 | `durchstich.sh` endet mit 1 | Exit 2, „durchstich endet mit Exit 1 — kein Bericht …“, kein `bericht.tsv`, keine weiteren Targets |
| M2 | 1 | keine Ausführungsdaten | Exit 2, „keine Ausfuehrungsdaten … der Agent lief nicht“ |
| M3 | 1 | Ausführungsdaten ohne Klasse | Exit 2, „nennt keine Klasse“ |
| M4 | 1 | fremde Klassen-Kennung | Exit 2, Befund `fremde-kennung` der Auswertung |
| M5 | 1 | Klassenzeilen ohne ausgeführte Probe | Exit 2, Befund `unlesbar` |
| M6 | 2 | Kopf von `stempel/test-blf-api-jdk21.abdeckung` mit anderem Hash | Exit 2 vor dem ersten Durchstich |
| M7 | 3 | `herkunft` fehlt | Exit 2, kein Bericht allein über die Durchstiche |
| M8 | 2 | Einheit der Herkunft `FAIL` | Exit 2 vor dem ersten Durchstich |
| M9 | 1 | Aufruf mit Argument | Exit 2 |

## Plan gegen Code

| Plan §3 | Code | Abweichung |
|---|---|---|
| `repo.mk`, `durchstich-abdeckung.sh` | wie geplant, Ordnungskante `\| test` | — |
| `openiam.stempel` | wie geplant; `Abdeckung.java` unverändert | — |
| `gradle.sh` | reicht die Variable bei `durchstich`, `keycloak`, `ganzer-weg` weiter | — |
| Spezifikation | wie geplant | — |
| `coverage-fixtures.sh`, Harness-Doku, Entwickler-Doku, Belege, `stempel/` | wie geplant | — |
| Vereinigung: „sonst nennt der Bericht allein die Durchstiche“ (§3 oben) | Exit 2 ohne Herkunft | unter „Wahlen des Implementers“ vor dem Code begründet; `SPEC-540` Anm. 9 Nr. 7 sagt dasselbe |
| Exit-2-Zweig „drei Auswertungen zählen verschiedene Gesamtwerte“ | im Skript und in `SPEC-540` | in der Exit-Liste der Wahlen nicht genannt (INFO, ohne ID) |
| §1 Abgrenzung | keine Schwelle, kein Stempel des Laufs, kein Lauf in `make gates`, keine Datei unter `src/durchstich`, keine Tests, kein Mutationslauf | — |
| `0999b2e7d..33712e028` | allein `docs/plan/adr/belege/0099/` und der Plan | — |

## Befunde

| ID | Schwere | Befund | Quelle | Pfad |
|---|---|---|---|---|
| V-1 | LOW (Auflage) | DoD 3 verlangt den Bericht „auf einem Stand von `main`“; `0999b2e7d` liegt allein auf `slice-327`. `main` ist seit der Merge-Basis `f86cf6275` weitergegangen, unter anderem mit der Umbenennung von `slice-328`, die auch den Plan von `slice-327` ändert; der Zweig wird also nicht vorgespult. Nach `AGENTS.md` §6 nennt die Closure nach dem Zusammenführen den Commit auf `main`, oder für einen umgeschriebenen Stand den Vorgänger auf `main` und die Dateien bis zum belegten Stand — oder der Lauf läuft neu. Dasselbe gilt für den Durchstich-Beleg nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und für den Gate-Lauf; nach dem Rebase `make docs-check` wegen der umbenannten Datei. | DoD 3, `AGENTS.md` §6 | `docs/plan/adr/belege/0099/durchstiche/bericht.tsv` »# stand 0999b2e7d« |
| V-2 | MEDIUM | Die Einordnung als Messwerkzeug nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 4 ist eine Lesart: Nr. 4 nennt allein `make skalierungsmessung`, und Nr. 1 erfasst „jeden Test mit Testumgebung über Docker Compose“, Nr. 3 verlangt den Pflichtlauf für „jedes spätere Target nach Nr. 1“. Der Plan legt die Lesart dem Operator vor, die Sensor-Datei schreibt sie aber schon als Tatsache. Für diesen Slice folgenlos — der Lauf ist auf dem Code-Stand belegt; für jede spätere Closure entscheidet sie, ob 9 Minuten Pflicht sind. Der Operator bestätigt die Lesart vor der Closure oder der Architect klärt sie (Nachtrag oder Folge-ADR). | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 1, 3, 4 | `harness/sensors/durchstich-abdeckung.md` »Einordnung als Messwerkzeug nach« |
| V-3 | INFO | DoD 4 verlangt je Liefer-Punkt eine Mutation mit Exit 2. Liefer-Punkt 2 (Spezifikation) und 3 (Beleg) sind Dokumente; die Tabelle bildet sie auf Vereinigung und Herkunft ab. In der Sache tragen M6 und M7 die Zusagen von `SPEC-540` Nr. 2 und 5; dem Wortlaut nach ist eine Dokument-Zeile nicht mutierbar. Die zwei Mutationen in `build-logic` hat der Verifier nicht wiederholt. | DoD 4 | Plan §3 »Mutationsproben« |
| V-4 | INFO | §8 sagt, „der Bericht macht sichtbar, welche Zeilen allein `make durchstich-ganzer-weg` erreicht“. „Benannt statt gebaut“ und `SPEC-540` Nr. 8 sagen: kein Wert je Target. Die DoD sagt es nicht zu; der Satz in §8 widerspricht der Abgrenzung. | Plan §8, „Benannt statt gebaut“ | Plan §8 »welche Zeilen allein `make durchstich-ganzer-weg` erreicht« |
| V-5 | INFO | Fehlen die Klassenverzeichnisse aus `module` (etwa nach `make clean` ohne `make test`, direkter Aufruf), zählt die Auswertung jedes Modul mit 0 Zeilen ohne Befund, und das Skript endet mit Exit 2 und „die Durchstiche decken zusammen keine Zeile — der Agent erfasste nichts“. Exit und kein Bericht stimmen; die Ursache nennt die Meldung falsch. Im Target verhindert die Ordnungskante den Fall. Beobachtet im ersten Stellvertreter-Lauf. | `SPEC-540` Nr. 7 | `tools/repo/durchstich-abdeckung.sh` »der Agent erfasste nichts« |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| DoD-Zeilen gegen „Benannt statt gebaut“, „Ausdrücklich NICHT“ und die Grenzen von `slice-320` | Keine Liefer-Zeile sagt einen Wert je Target, Kindprozesse mit Agent, einen HTML-/XML-Bericht, eine Schwelle, einen Stempel oder neue Durchstich-Fälle zu. „Gezielte Mutationsproben“ (DoD 4) ist kein Mutationslauf nach §1. Ohne Befund an der DoD (V-4 betrifft §8). |
| Beleg gegen Code von `0999b2e7d` | Kopf `# stand 0999b2e7d… sauber`; Stempel-Hashes in `lauf.log` gleich der Herkunft des Stands; Rohausgaben nachgerechnet byte-gleich; Lauf begann nach dem Commit (16:00:37, Messdaten ab 16:07), nächster Commit 16:10:46. Ohne Befund. |
| `0999b2e7d..33712e028` | nur `docs/plan/adr/belege/0099/` und der Slice-Plan. Ohne Befund. |
| Decken-Regel der Spezifikation | keine ADR, kein Slice, keine Welle in den hinzugefügten Zeilen. Ohne Befund. |
| [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0100](../plan/adr/0100-jacoco-artefakte-allein-agent-und-core.md), [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) nach `Accepted` | im Diff unverändert. Ohne Befund. |
| Hard Rules | keine Suppression, keine gesenkte Schwelle, Stempel vom Lauf geschrieben (eigener `make gates` übernimmt sie auf gleichem Hash), keine neue Komponente in den Prüfsummen, Target-Zeile im selben Commit wie das Target. Ohne Befund. |
| `make docs-check` | Exit 0 mit diesem Report. |

## Verdikt

**DoD-konform, Freigabe für die Closure mit Auflagen.** Liefer-Punkte 1, 2 und 4 sind erfüllt, Punkt 3 bis auf den
Stand auf `main`. Der Beleg passt zum Code von `0999b2e7d`, danach ändern sich nur Dokumente. `make gates` und die drei
Durchstiche liefen beim Verifier auf `33712e028` mit Exit 0. Die Abgrenzung in §1 gilt. Kein Befund blockiert den
Code. Auflagen für die Closure: V-1 (Commit auf `main` für Bericht, Durchstiche und Gates nach dem Zusammenführen
nennen oder neu fahren) und V-2 (Lesart [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
Nr. 4 vom Operator bestätigen lassen).

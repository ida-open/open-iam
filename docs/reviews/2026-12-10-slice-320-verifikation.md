# Verifikation zu slice-320 — 2026-12-10

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Spezifikation.

**Gegenstand:** `slice-320`, Stand `4770b9f42c82000193b652c4cc50f19e6a3668a6` auf dem Zweig `slice-320`.
Grundlage ist `git diff main...4770b9f42` (Merge-Basis `0d63d83db`, gleich dem Kopf von `main`).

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

- `slice-320` §1 (Abgrenzung), §2 (nur die drei Liefer-Punkte und der Gate-Lauf; die Closure-Pflichten macht der
  Planner), §3 mit „Weg (Implementer)“, „Werkzeug-Abweichung“, „Benannt statt gebaut“, „Herkunft der Komponenten“ und
  „Nach dem Code-Review“, §6.
- [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 1 bis 11 und
  [ADR-0100](../plan/adr/0100-jacoco-artefakte-allein-agent-und-core.md) (löst Nr. 1 in der Artefaktmenge ab),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- `SPEC-537` mit Anm. 8, `SPEC-538`, `SPEC-539`; Fortschreibung von `SPEC-513` Anm. 6, `SPEC-024`, `SPEC-294` Anm. 3.
- Code-Review `2026-12-10-slice-320-code.md` (F-1 bis F-4 im Plan behandelt). Den zweiten Durchgang (`-r2`) hat diese
  Verifikation nicht gelesen.
- **Eigene Läufe**, in einem Wegwerf-Arbeitsbaum (`git worktree add --detach`) auf `4770b9f42`, danach entfernt:
  `make test` (Exit 0; 43 von 45 stempelbaren Einheiten übernommen, Stichprobe `test-open-iam-access-jdk25` und
  `test-open-iam-api-jdk21` mit `PASS`; danach `git status` leer, die neu geschriebene Messdatei ist byte-gleich;
  68 s mit Übersetzen), `make coverage-check coverage-fixtures stempel-check` (Exit 0),
  `tools/repo/coverage-fixtures.sh` direkt, ohne Stempel (Exit 0, alle Fälle, 1,6 s), `tools/repo/coverage-check.sh`
  direkt (Exit 0, 1,2 s),
  `make stempel-probe` (311 Fälle, 0 abweichend), `make docs-check` (0 Befunde), `tools/harness/working-tree-hash.sh`.
  Fünf Mutationsproben, siehe unten. Kein Durchstich-Lauf durch den Verifier.

---

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| 1 — ADR wählt Werkzeug, Messgröße und Messort, vergleicht mindestens drei Alternativen (Kover, JaCoCo, Mutationstest), nennt Fitness Function, gemessene Laufzeit von `make test` mit und ohne Messung und Re-Evaluierungs-Trigger | erfüllt, mit Grenze (V-1) | [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md): Werkzeug A bis D (Nichts, Kover, JaCoCo, PIT) mit Trade-offs, Messort M1 bis M6; Messgröße Zeilen und Zweige (Nr. 2), Gate auf Zeilen; Fitness Function mit fünf Zeilen; acht Trigger. Laufzeit 303 s ohne, 315 s mit Messung, belegt in `belege/0099/run.log` und den `BUILD SUCCESSFUL`-Zeilen von `base.log` und `jacoco.log`. Gemessen sind die Test-Tasks über Gradle direkt, nicht `make test` (V-1). [ADR-0100](../plan/adr/0100-jacoco-artefakte-allein-agent-und-core.md) vergleicht vier Optionen zur Artefaktmenge und belegt ihre Fitness Function in `belege/0100/`. |
| 2 — `specification.md` §7 und §3 führen mit neuen `SPEC-<NNN>` Werkzeug, Messgegenstand, Schwellwerte, Ausnahmen mit Ort und Form, Berichtsformat, Exit-Codes, übernommene Stempel und JDK-Matrix; die ADR schärft sie in `Schärft:` | erfüllt | §7: `SPEC-537` mit Anm. 8 Nr. 1 (Werkzeug, Gegenstand, JDK-Matrix), Nr. 2 (Messdatei), Nr. 3 (Herkunft), Nr. 4 (Aggregation, Haltekriterium), Nr. 5 (Konfiguration, Ort und Form der Ausnahme), Nr. 6 (Exit), Nr. 7 (Bericht nach SPEC-081), Nr. 9 (Beispiele), Nr. 10 (Grenze); übernommene Stempel in `SPEC-513` Anm. 6 Satz 2, 3, 8, 9. §3: `SPEC-538` (Ziel 80 %, keine Schwelle), `SPEC-539` (Untergrenzen mit Regel). `SPEC-024` und `SPEC-294` Anm. 3 fortgeschrieben; Historie mit drei Zeilen. [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) `Schärft:` nennt alle sechs Stellen. Decken-Regel: Die hinzugefügten Zeilen nennen keine ADR, keinen Slice, keine Welle. Hinweis V-2. |
| 3 — Gate in `make gates` mit Pin und Prüfsumme des Werkzeugs, Zeile in `harness/README.md` §Sensors, Fall unter der Schwelle rot | erfüllt | `repo.mk`: `GATE_CHECKS += coverage-check coverage-fixtures`, Ordnung nach `test`. Pin `jacoco = "0.8.15"` in `gradle/libs.versions.toml`; 13 Prüfsummen für acht Komponenten in `gradle/verification-metadata.xml`, ohne `ant` und `report` ([ADR-0100](../plan/adr/0100-jacoco-artefakte-allein-agent-und-core.md) Nr. 1). Zwei Zeilen in §Sensors, Sensor-Beschreibung `harness/sensors/coverage-check.md`. Fall `unter` in `make coverage-fixtures`: Exit 1, JSON `FAIL`, ein `failure`. Am echten Bestand: Untergrenze `blf-api` auf 95 gesetzt → Exit 1 mit „blf-api Zeilen 91.6 % unter der Untergrenze 95 %“ und `pinsync-mismatch` in `make docs-check`. |
| `make gates` grün | erfüllt | `.harness/state/gates-passed.head` nennt `4770b9f42`; der Arbeitsbaum-Hash des sauberen Stands im Wegwerf-Arbeitsbaum ist `5de0aff7…d5226`, gleich `gates-passed.diffsha`. Im Hauptarbeitsbaum weicht er ab, weil dort der untracked Report `-r2` liegt. Dass alle Stempel ohne Lauf übernommen werden, bestätigt, dass sie zum Stand gehören. |
| Review, Doku-Update, Closure-Notiz, Register, Risiken, Paarungen | nicht Gegenstand | Closure-Pflichten, prüft der Planner. Der Code-Review liegt vor; `docs/developer/bauen-und-testen.md` nennt die Messdatei. |

**Durchstich-Beleg nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3
a).** Der Diff ändert `build-logic/` und Skripte unter `tools/repo/`; der Beleg ist verlangt. Die JUnit-Berichte unter
`referenzanwendung/build/test-results/` liegen vor: `durchstichTest` 365 Fälle in 66 Dateien, `keycloakTest` 13,
`ganzerWegTest` 1, jeweils ohne Fehlschlag, Fehler oder Auslassung, geschrieben 14:36:44 bis 14:38:37 Uhr;
`4770b9f42` ist um 14:28:25 Uhr festgeschrieben, und danach liegt kein Commit. Die Angabe des Implementers ist damit
plausibel. Grenze in V-5.

## Konformität mit der Entscheidung

| Frage | Ergebnis | Beleg |
|---|---|---|
| Nur auf dem Übersetzungsziel gemessen (Nr. 4) | ja | `openiam.stempel`: `isEnabled = gemessen` mit `gemessen = name == "test"`; `test` läuft nach `openiam.library` auf `compileJdk`, `testJdk<n>` auf höheren JDK. `stempel.sh gemessen` liest das Ziel aus `gradle/jvm-targets.properties`. 21 Messdateien, alle `-jdk21`, keine `-jdk25`. `durchstichTest`, `keycloakTest` und `ganzerWegTest` sind Test-Tasks außer `test` und laufen ohne Agent; ohne `make test` wird das Plugin nicht angewendet. |
| Messdatei neben dem Stempel (Nr. 5) | ja | `stempel_ablage` legt `stempel/<Kennung>.abdeckung` in derselben Gruppe ab; `plan` übernimmt nur mit passendem Kopf (`messung_vorhanden`), `loeschen` entfernt sie mit. `make stempel-probe` deckt Plan, Abschluss, Stichprobe und Prüfung. Mutationsprobe M5 unten. |
| Aggregiert (Nr. 3) | ja | `Abdeckung.auswerten` führt alle Messdateien in einen `ExecutionDataStore` zusammen und analysiert jedes Modul gegen diesen. Beleg: `blf-model` ohne eigenen Test-Task 78,2 %, `open-iam-access-types` 100 % (eigene Tests in der Erkundung 8,7 %). |
| Untergrenzen nach der Regel aus Nr. 7 | ja | Alle 20 Zahlen in `untergrenzen.txt` gleich dem größten Vielfachen von 5 unter dem Ist aus dem eigenen Lauf, von Hand nachgerechnet; `blf-archive-postgresql` 0/309 → 0. Kein Hinweis auf eine höhere Untergrenze. Die Formel im Skript (`5 * (ceil(20 * lc / lt) - 1)`) trifft „unter“ auch auf glatten Vielfachen; Fall `hinweis` hält das. `SPEC-539` und Konfiguration gleich, `pinsync` hält sie. |
| Ausnahmemenge geschlossen (Nr. 8) | ja | `TESTKITS` im Skript allein `blf-testing` und `open-iam-testing`, sonst Exit 2; `SPEC-537` Anm. 8 Nr. 5 und 6 sagen dasselbe. Fall `testkit-fremd`; Mutationsprobe M2 rot. |
| Herkunft geprüft (Nr. 11, `AGENTS.md` §3.1) | ja, als Aussage des Plans | Plan §3 nennt je Komponente Version, Repository, Signaturergebnis und Fingerabdruck, mit Grenze der Schlüsselserver. Die 13 Prüfsummen hält Gradle mit `--dependency-verification strict`. Die Signaturprüfung selbst hat der Verifier ohne Netz nicht wiederholt (V-4). |

## Mutationsproben

Alle im Wegwerf-Arbeitsbaum, jede einzeln zurückgesetzt.

| Probe | Mutation | Ergebnis |
|---|---|---|
| M1 | Haltekriterium `-ge` → `-gt` | `coverage-fixtures` rot: `auf` Exit 1 statt 0 |
| M2 | `beta` in `TESTKITS` | rot: `testkit-fremd` Exit 0 statt 2 |
| M3 | Befunde der Auswertung ignoriert | rot: `fremde-kennung`, `doppelt`, `unvertraeglich`, `byte-ordnung` |
| M4 | Untergrenze `blf-api 95` am echten Bestand | `coverage-check` Exit 1; `make docs-check` `pinsync-mismatch` |
| M5 | Messdatei an `test-blf-api-jdk25` | `stempel.sh check` rot: „gehoert zu keiner gemessenen Einheit“ |

## Plan gegen Code

| Plan §3 | Code | Abweichung |
|---|---|---|
| ADR und Index | [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0100](../plan/adr/0100-jacoco-artefakte-allein-agent-und-core.md), Index mit Teilablösung | [ADR-0100](../plan/adr/0100-jacoco-artefakte-allein-agent-und-core.md) ist nicht in der Datei-Tabelle, aber unter „Werkzeug-Abweichung“ genannt |
| `specification.md` §3, §7, Historie | wie geplant | — |
| Versionskatalog, Prüfsummen | `jacoco`, `jacoco-core`, `jacoco-agent`; 8 Komponenten | Artefaktmenge nach [ADR-0100](../plan/adr/0100-jacoco-artefakte-allein-agent-und-core.md), nicht nach [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 1, wie geplant |
| `build-logic`, `openiam.stempel`, `Abdeckung.java` | wie geplant; Task `abdeckungWerkzeug` am Wurzelprojekt | — |
| `stempel.sh`, `gradle.sh` | wie geplant | — |
| `coverage-check.sh`, `coverage-fixtures.sh`, `tools/repo/coverage/` | wie geplant, Fälle über [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 10 hinaus (F-1, F-2) | — |
| `stempel-probe.sh` | Fälle in Plan, Abschluss, Stichprobe, Prüfung | — |
| `repo.mk`, `.d-check.yml`, §Sensors, Sensor-Datei | wie geplant | — |
| — | `docs/developer/bauen-und-testen.md`, `tools/repo/environment-inventory.txt` | nicht in der Tabelle (V-3) |
| §1 Abgrenzung | kein Lastenheft, kein Mutationstest, keine Durchstich-Messung, keine nachgezogenen Tests | — |

## Befunde

| ID | Schwere | Befund | Quelle | Pfad |
|---|---|---|---|---|
| V-1 | LOW | DoD 1 verlangt die gemessene Laufzeit „von `make test` mit und ohne Messung“. [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) nennt 303 s und 315 s für die Test-Tasks `test` über Gradle direkt, nur JDK 21, ohne Stempel, einzeln ohne Wiederholung, die 315 s samt Report-Task. Den Lauf über `make test` mit Stempeln nennt die ADR selbst als nicht gemessen. In der Sache ist der Kostenanteil der Messung belegt, und die nicht gemessenen JDK-25-Tasks laufen ohne Agent; dem Wortlaut nach ist der Punkt nicht erfüllt. Eigene Beobachtung als Hinweis: `make test` mit 43 übernommenen Einheiten 68 s samt Übersetzen, `coverage-check` 1,2 s. Der Planner nimmt die Abweichung in die Closure auf oder fordert einen Lauf nach. | DoD 1, Plan §6 Risiko 1 | `docs/plan/adr/belege/0099/README.md` »nicht `make test`« |
| V-2 | INFO | Die Fortschreibungen verweisen auf „SPEC-537 Nr. 1“, „Nr. 2“ und „Nr. 9“ (`SPEC-024`, `SPEC-513` Anm. 6). `SPEC-538` und `SPEC-539` nennen dagegen „SPEC-537 Anm. 8“. Die Nummern stehen unter Anm. 8; die Zeile `SPEC-537` verweist dorthin, die Stelle ist auffindbar. Die Adressierung ist uneinheitlich. | `SPEC-537`, `SPEC-024`, `SPEC-513` Anm. 6 | `spec/specification.md` »die gemessenen Einheiten (SPEC-537 Nr. 1)« |
| V-3 | INFO | Die Datei-Tabelle in §3 nennt `docs/developer/bauen-und-testen.md` und `tools/repo/environment-inventory.txt` nicht. Die zweite ist unter „Nach dem Code-Review“ (F-3) begründet, die erste ist Doku-Update. | Plan §3 | `docs/developer/bauen-und-testen.md` »Je Projekt misst die Einheit auf seinem Übersetzungsziel« |
| V-4 | INFO | Die Signaturprüfung nach [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 11 ist eine Aussage des Plans mit Fingerabdrücken. Signaturdateien und Schlüsselring sind nicht abgelegt. Ohne Netz hat der Verifier sie nicht wiederholt. Die Prüfsummen hält der strikte Build. | [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 11, `AGENTS.md` §3.1 | Plan §3 »Herkunft der Komponenten« |
| V-5 | LOW | Die Durchstich-Berichte sind über Zeitstempel an `4770b9f42` gebunden, nicht über einen Hash, und weisen den Exit-Code nicht selbst aus. `4770b9f42` liegt noch nicht auf `main`. Nach `AGENTS.md` §6 nennt die Closure einen Commit auf dem Hauptzweig oder lässt die Durchstiche neu laufen. | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), `AGENTS.md` §6 | `referenzanwendung/build/test-results/` |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| DoD-Zeilen gegen „Benannt statt gebaut“, §1 und Vorgänger-Grenzen | Keine Liefer-Zeile sagt die Durchstich-Messung, einen Mutationstest oder nachgezogene Tests zu. Ohne Befund. |
| [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) und [ADR-0100](../plan/adr/0100-jacoco-artefakte-allein-agent-und-core.md) nach `Accepted` (`AGENTS.md` §3.5) | [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) nach `9850f7588` unverändert; die Teilablösung steht in [ADR-0100](../plan/adr/0100-jacoco-artefakte-allein-agent-und-core.md) mit Tabelle der Stellen. Ohne Befund. |
| [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 6, Exit-Zweige | Jeder Exit-2-Zweig aus Nr. 6 und `SPEC-537` Anm. 8 Nr. 6 hat einen Fall in `coverage-fixtures.sh`; M1 bis M3 rot. Ohne Befund. |
| [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 5, Stichprobe | Die Stichprobe schreibt die Messdatei neu; im eigenen Lauf byte-gleich, `git status` leer. Ohne Befund. |
| `SPEC-081`, Bericht | `coverage-check.json` mit `gate`, `status`, `ziel`, `befunde[]` mit den Feldern aus Anm. 8 Nr. 7, `einheiten[]`; JUnit XML mit einem Fall je Modul. Ohne Befund. |
| Decken-Regel | Die hinzugefügten Zeilen in `spec/specification.md` nennen keine ADR, keinen Slice, keine Welle; `make docs-check` 0 Befunde. Ohne Befund. |
| Hard Rules | Keine Suppression, keine gesenkte Schwelle, Stempel und Messdateien durch den Gate-Lauf gedeckt (alle übernommen auf gleichem Hash), keine neue Komponente ohne Herkunftsangabe. Ohne Befund. |
| [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Trigger | `coverage-check` 1,2 s (Schwelle 15 s); Messdateien zusammen 400 072 Byte (Schwelle 5 MB). Kein Trigger eingetreten. |
| `make docs-check` | Exit 0, 0 Befunde auf `4770b9f42`; auch mit diesem Report. |

## Verdikt

**DoD-konform, Freigabe für die Closure mit Auflagen.** Die drei Liefer-Punkte sind erfüllt, und der Gate-Lauf auf
`4770b9f42` ist belegt. Der Code folgt den sechs geprüften Punkten der Entscheidung. Die Abgrenzung in §1 bleibt
erhalten. Kein Befund ist blockierend. Für die Closure: V-1 (Laufzeit nicht über `make test`) aufnehmen oder einen
Lauf nachfordern. V-5 verlangt einen Durchstich-Beleg auf dem Hauptzweig.

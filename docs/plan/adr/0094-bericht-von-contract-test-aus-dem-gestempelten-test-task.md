# ADR-0094: Der Bericht von `contract-test` stammt aus dem gestempelten Test-Task des Testkits

**Status:** Accepted

**Datum:** 2026-12-04

**Autor:** Claude Code (Architect)

**Supersedes:** [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) und
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md), je allein in den Stellen, die §Umfang der
Ablösung nennt: „jeder Contract-Test“ in Nr. 3 der 0070, soweit er die Fälle des Testkits gegen Testdoubles im Speicher
meint, und die Ausnahme der Stufe „Pull Request“ in Nr. 1 der 0071 für dieselben Fälle.

**Bezug:**
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md),
[ADR-0092](0092-testkit-der-iam-ports-als-eigenes-modul.md)

**Schärft:** [`SPEC-513`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-024`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports),
[`SPEC-299`](../../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

`make contract-test` fährt über `tools/repo/gradle.sh contract` die Test-Tasks `:blf-testing:test` und
`:open-iam-testing:test` ohne Stempel, in jedem `make gates`, nur um den Bericht je Modul zu schreiben
(`build/reports/contract-test/<modul>/`), den `tools/repo/contract-test.sh` zu einem Bericht zusammenführt. Dieselben
zwei Test-Tasks fährt `make test` unter Stempel
([ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 a)): als Einheit `test-blf-testing-jdk<n>` und
`test-open-iam-testing-jdk<n>`. Gemessen im Slice-Anlass: `make gates` 5,5 bis 6 Minuten statt 40 Sekunden, davon der
zweite Lauf der Testkits 4 min 40 s bis 4 min 54 s (mehr als 1800 Tests, rund 409 Fälle); `make test` mit Treffern
21 s. Die Fälle laufen im Speicher gegen Testdoubles ([ADR-0092](0092-testkit-der-iam-ports-als-eigenes-modul.md)),
ohne Netz, Dienst oder Compose.

Was dagegen steht: [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 3 nennt „jeden Contract-Test“ unter
dem, was nie gestempelt wird, und
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 1 lässt für die Prüfungen der Stufe „Pull
Request“ (darunter die betroffenen Fixtures von `make contract-test`, `SPEC-054`, `SPEC-088`, `SPEC-111`) Nr. 3
unverändert gelten; Nr. 5 der 0071 lässt das Release-Gate seine Contract-Tests selbst fahren, nie übernommen.
Eine Lockerung braucht eine ADR (`AGENTS.md` §3.6). Der Grund der Ausnahme in der 0070 war der Contract-Test
gegen einen Adapter mit Testumgebung, dessen Umgebung außerhalb der Hülle liegt; das trifft die Fälle gegen
Testdoubles im Speicher nicht: Ihr Eingang ist die Hülle der zwei Testkit-Projekte, wie bei jedem Test-Task.

Lesart der Anforderungen, ohne Lastenheft-Änderung:
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) („laufen dieselben
Contract-Fixtures“) und
[`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) („nicht
ausgeführter Contract-Test blockiert die Freigabe“) verlangen die Freigabe, nicht jede Übergabe; die Freigabe
bleibt unberührt (Nr. 4).
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
verlangt, dass eine Änderung erst nach grünem Gate in den Hauptzweig kommt; ein übernommenes `PASS` ist ein Lauf
mit gleichem Eingang ([ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 1), und das Gate bleibt in
`make gates`.

Vorgaben des Operators: `make gates` ist schnell, Stempel statt Wiederholung, kein Volllauf, die einfachste Form,
die die wesentlichen Fehlerklassen hält, Restlücken als akzeptierte Negative.

## Entscheidung

Wir wählen **den Bericht aus der vorhandenen Einheit des Test-Tasks, ohne eigenen Lauf und ohne neue Einheit**
(Option D).

1. **Keine neue Einheit.** Die Fälle des Testkits laufen im Test-Task `test` bzw. `testJdk<n>` von `blf-testing` und
   `open-iam-testing` und sind Teil von dessen Einheit nach [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md)
   Nr. 2 a). Eingang des Hashes, Stempelname, Selbstprobe der Hash-Funktion und Stichprobenrotation bleiben, wie
   die 0070 sie festlegt; die Einheiten heißen `test-blf-testing-jdk<d>` und `test-open-iam-testing-jdk<d>`,
   `<d>` ist `default` aus `gradle/jvm-targets.properties`. Der Hash der Einheit ist der des Berichts: Der Bericht
   ist eine Funktion derselben Hülle, Rahmen und Plattform.
2. **Bericht neben dem Stempel.** Der Test-Task schreibt seinen Bericht (JSON und JUnit XML, wie
   `ContractGateTest` ihn heute schreibt) in sein leeres Arbeitsverzeichnis. Der Lauf legt ihn nach beobachtetem
   `PASS` mit dem Stempel als `stempel/<Kennung>.bericht.json` und `stempel/<Kennung>.bericht.xml` ab. Das Format des
   Stempels bleibt (vier Zeilen); ein Stempel ohne beide Berichtsdateien passt nicht, die Einheit fährt. Wo der
   Test-Task des `default` ein `PASS` ohne Bericht liefert, ist es `ERROR`. Der Bericht der übrigen JDK ist kein
   Eingang des Gates.
3. **`make contract-test` fährt nichts mehr.** Es liest die Berichte, die der Lauf von `make test` im selben
   `make gates` nach `build/reports/contract-test/<modul>/` gelegt hat (aus dem Lauf oder aus den Dateien neben dem
   Stempel), führt sie wie bisher zusammen und trägt daneben `herkunft`: je Modul Einheit, Entscheidung
   (`gelaufen`, `stichprobe`, `uebernommen`, `nicht-stempelbar`), Hash und Ergebnis der Einheit. Ein Ergebnis der
   Einheit außer `PASS` macht das Gate rot, auch bei einem Bericht `PASS`; ein fehlender Bericht oder eine fehlende
   `herkunft`, oder ein Hash, der dem Stempel nicht gleicht, ist Exit 2. Das ist ein übernommenes `PASS` mit
   Herkunft, kein `SKIPPED`.
4. **Was bleibt ungestempelt:** Contract-Tests mit Testumgebung, die Contract-Tests des Release-Gates
   ([ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 5) und jeder E2E-Lauf. Wer das
   Release-Gate baut, fährt die Testkits ohne Stempel.
5. **Stichprobe schärft sich an einer Stelle.** Trifft die Stichprobe
   ([ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 8) eine der zwei Einheiten, vergleicht der Lauf den
   frischen Bericht Byte für Byte mit dem abgelegten; eine
   Abweichung ist „nicht `PASS`“: Stempel und Berichtsdateien werden gelöscht, Exit 1. Der Bericht trägt weder Zeit
   noch Rechner, also ist er bei gleichem Eingang gleich; ein Unterschied zeigt einen verdeckten Eingang, einen
   wackelnden Test oder einen von Hand geänderten Bericht.
6. **Lockerung.** Dass `make gates` die Fälle des Testkits nicht in jedem Lauf fährt, sondern ihr Ergebnis mit
   gleichem Eingang übernimmt, ist eine Lockerung nach `AGENTS.md` §3.6; diese ADR ist die dort verlangte. Die
   Schwelle bleibt: jeder Fall, jede Verletzungsprobe und der Status nach `SPEC-081` sind unverändert; was die Fälle
   prüfen, ändert diese ADR nicht.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts tun: zweiter Lauf der Testkits in jedem `make gates` | Stärkster Beleg; kein Mechanismus | 4 min 40 s bis 4 min 54 s je Lauf für Tests, die `make test` schon fährt; gegen die Vorgabe des Operators; wächst mit jedem Port |
| B — Eigene Einheit `contract-test-<modul>` mit zweitem Gradle-Lauf und Stempel | Das Gate bleibt ein eigener Lauf; klarer Name | Hash und Hülle gleichen denen der Test-Einheit: Bei jeder Änderung am Testkit fahren dieselben Tests zweimal; der Bericht muss trotzdem abgelegt werden; die Menge der Einheiten in Nr. 2 der 0070 wächst; Stichprobe und Mutationsprobe doppelt |
| C — Bericht ohne Ablage aus dem Stempel rekonstruieren (Stempel allein `PASS`) | Keine Dateien neben dem Stempel | Ohne die Fälle keine `befunde[]`; ein Bericht ohne Befund ist `ERROR` nach `SPEC-081`; ein erfundener Bericht wäre ein grüner Platzhalter (`SPEC-111`) |
| **D — Bericht im Test-Task schreiben, mit dem Stempel ablegen, `contract-test` liest nur (gewählt)** | Ein Lauf liefert Test und Bericht; keine neue Einheit, kein zweiter Hash; Selbstprobe, Rotation und Mutationsprobe der 0070 gelten ohne Änderung; der Stempel gilt nach `git pull` in jedem Klon | Zwei Dateien (rund 130 KB) neben den Stempeln, die sich nur ändern, wenn sich die Fälle ändern; `make contract-test` hängt vom Lauf von `make test` ab (Ordnungskante besteht) |
| E — `contract-test` aus `make gates` nehmen, nur an der Closure | Kein Mechanismus | Gegen `SPEC-111` („jeder Gate-Lauf“ führt die betroffenen Fixtures) und [`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung); eine stille Lockerung der Schwelle |

## Umfang der Ablösung

[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) und
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) (beide Accepted); alles Übrige gilt weiter,
darunter Nr. 8 der 0070 und Nr. 5 der 0071:

| Stelle | Ausgang |
|---|---|
| 0070 Nr. 3, „jeder Contract-Test“, soweit er die Fälle des Testkits gegen Testdoubles im Speicher meint | abgelöst durch Nr. 1 und 3: gestempelt als Teil der Einheit des Test-Tasks; der Rest („mit Testumgebung“, Release-Gate, E2E) bleibt |
| 0070 §Konsequenzen, „Contract-Tests, E2E-Läufe und Publikations-Gates sind nie gestempelt“, soweit es diese Fälle meint | abgelöst: nur noch mit Testumgebung, im Release-Gate und E2E |
| 0071 Nr. 1, Ausnahme „Stufe Pull Request“, soweit sie die Fälle des Testkits nennt | abgelöst durch Nr. 3: Für sie gilt Nr. 2 a) der 0070 |

## Konsequenzen

- Positiv: `make gates` fährt die Testkits nur bei geändertem Eingang und in der Stichprobe; `contract-test` braucht
  dann Sekundenbruchteile. Die Messung steht in der Closure-Notiz des Slice.
- Negativ, akzeptiert: Eine Änderung am Rahmen, an `tools/repo/stempel.sh` oder `build-logic` fährt jede Einheit
  einmal, auch die zwei Testkits (Nr. 4 c) der 0070); der erste Lauf nach dieser ADR ist ein voller.
- Negativ, akzeptiert: Ein von Hand geänderter Bericht neben passendem Stempel hält, bis die Stichprobe die Einheit
  trifft (bei zwei von rund 45 Einheiten im Mittel nach etwa 20 Ständen) oder sich ein Eingang ändert. Grund: wie ein
  von Hand geschriebener Stempel (0070 §Konsequenzen), den die Hard Rule `AGENTS.md` §3.8 verbietet; die Dateien liegen
  unter `stempel/` und fallen unter dieselbe Regel.
- Negativ, akzeptiert: Ruft jemand `tools/repo/contract-test.sh` ohne `make test` davor, liest es den Stand des letzten
  Laufs; die Prüfung des Hashes gegen den Stempel fängt einen geänderten Stempel, keinen geänderten Eingang. Grund:
  Das Target trägt die Ordnungskante nach `test`, und das Gate läuft nur über `make`.
- Negativ, akzeptiert: Das Release-Gate ist noch nicht gebaut; fehlt ihm der Lauf ohne Stempel, übernimmt es still.
  Trigger: ein Release-Gate nach `SPEC-090` kommt in die Gate-Kette.
- Folgepflicht (Spezifikation, mit der Annahme): `SPEC-513` Anm. 6, `SPEC-024`, `SPEC-081`, `SPEC-299` Nr. 2 tragen die
  Festlegung; sie stehen im selben Stand wie diese ADR.
- Folgepflicht (Code und Harness, Slice): `tools/repo/stempel.sh` (Bericht ablegen und lesen, Stichprobe, `check`),
  `build-logic/src/main/kotlin/openiam.stempel.gradle.kts` (Bericht im Arbeitsverzeichnis),
  `tools/repo/contract-test.sh` und dessen Probe, das Kommando `contract` in `tools/repo/gradle.sh` entfällt, Zeile
  von `make contract-test` in `harness/README.md` §Sensors ohne Zahl, `docs/developer/bauen-und-testen.md`; der
  ADR-Index vermerkt bei 0070 und 0071 die Teilablösung.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Stempel-Prüfung nach [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) | Eine Berichtsdatei unter `stempel/` ohne Stempel ihrer Einheit, ohne ihre zweite Datei, für eine andere Einheit als die zwei Testkit-Einheiten oder mit Status außer `PASS` macht sie rot (Exit 1) — hält Nr. 2 | `make stempel-check` |
| `contract-test.sh` | Ohne Bericht oder `herkunft` eines Moduls, mit einem Hash, der dem Stempel nicht gleicht, Exit 2; Ergebnis der Einheit außer `PASS` oder ein Befund `FAIL`, Exit 1 — hält Nr. 3 | `make contract-test` |
| Probe der Zweige | Je Zweig von `contract-test.sh` ein Fall gegen `herkunft` und Berichte statt Gradle | `make contract-test-probe` (kein Gate) |
| Probe von `stempel.sh` | Je Berichts-Zweig von `plan`, `abschluss`, `loeschen` und `check` ein Fall; hält Nr. 2 und Nr. 5 | `make stempel-probe` (in `make gates`) |
| Stichprobe (Nr. 5) | Ein Bericht, der vom abgelegten abweicht, löscht den Stempel und gibt Exit 1, sobald die Auswahl die Einheit trifft | `make gates` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- die Stichprobe einen Bericht abweichend findet (ein Fall): ein verdeckter Eingang oder ein wackelnder Test;
- ein Release-Gate nach `SPEC-090` in die Gate-Kette kommt (Nr. 4);
- ein Port der Testkits eine Testumgebung braucht, die im Test-Task liegt;
- die zwei Dateien neben dem Stempel in einer Welle mehr als fünf Merge-Konflikte von Hand verlangen;
- [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) `Deprecated` oder abgelöst wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-04 | Proposed | — |
| 2026-12-08 | Accepted | Freigabe des Operators für die vorliegende Fassung |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).

# Verifikation slice-003: Build-Gerüst der Module und `make test` — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2 und Closure-Pflichten),
Plan (§3, §6) und die Spezifikation, nicht gegen den Diff; das haben Review und Nachschau getan.

**Vorbehalt:** Verifier hat den Slice weder gebaut noch reviewt; Nachverifikation nach Abschluss; w2 baute mit. Der
Verifier läuft auf w1 und steht außerhalb von Bau und Review.

**Gegenstand:** `slice-003` (Welle `wave-001-geruest-und-gates`), nach der Closure `done/` und archiviert. Die
Commits des Slice laufen von `ce6e3b8` bis `99d88e0`, die Closure ist `b870692` (Inhalt) und `81036ae` (reiner Move).
Geprüft ist der Hauptzweig `main` auf `7b184e2`. Eine Implementer-Datei liegt nicht vor; die Behauptung ist die DoD
selbst samt Closure-Notiz.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02 · frischer Kontext, Rechner open-iam-w1.

**Eingang:**

- Slice-Plan aus `docs/plan/planning/done/wave-001-geruest-und-gates/archive.zip` (§1, §2, §3, §6, §7; die Datei im
  Archiv ist die eingefrorene Fassung, in `done/` liegt die Kurzfassung)
- Review und Nachschau von `slice-003` im selben Archiv (`docs/reviews/2026-12-01-slice-003-build-geruest.md`)
- `docs/plan/planning/done/wave-001-geruest-und-gates-results.md`
- [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
  [LH-RB-01](../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle); `SPEC-024`, `SPEC-107`,
  `SPEC-110`, `SPEC-199`, `SPEC-279`, `SPEC-487`
- [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md), [ADR-0008](../plan/adr/0008-generischer-framework-kern.md),
  [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md),
  [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md),
  [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md),
  [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md); zum Rechtsstand
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) und
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
- `AGENTS.md` §3, `harness/README.md` §Sensors, `.claude/agents/verifier.md`

## Urteil

**Die Liefer-Punkte der DoD und alle Closure-Pflichten sind bestätigt; das offene Kästchen der drei Paarungen ist von
der Welle-Closure gedeckt. Kein HIGH und kein MEDIUM, vier LOW, die keinen DoD-Punkt kippen (L-1 bis L-4).**
Bestätigt ist teils durch eigene Probe (Zuordnung der Module, Kanten, roter Test, Schlüssel-Gegenprobe, Werkzeug-
Gate), teils nur über Belege Dritter (`make gates` grün, netzloser Lauf); das steht je Zeile.

## Tabelle je DoD-Punkt

Quellen der Belege: **E** = eigene Probe dieses Laufs, **R** = Review und Nachschau, **W** = Results-Notiz der Welle,
**L** = Lesen von Repo-Stand und Skripten.

| # | Behauptung der DoD | Beleg | bestätigt |
|---|---|---|---|
| 1 | Jedes Artefakt aus `SPEC-107` und `SPEC-110` hat im Gradle-Build seinen Ort mit nur erlaubten Projektkanten, übersetzt mit den gepinnten JDKs für die Ziel-JDK nach `SPEC-199` | **E:** Die 43 Artefaktnamen der beiden Matrizen (aus `spec/specification.md` gelesen) stehen deckungsgleich in `settings.gradle.kts`, nichts fehlt, nichts ist zu viel; 43 `build.gradle.kts` unter `blf/` und `iam/`, jedes mit `openiam.library` oder `openiam.bom`. **E:** Jede `project(...)`-Kante gegen die Spalten „Erlaubte Abhängigkeit“ und „Verboten“ gelesen: keine Kante in die Verbotsspalte, kein Zyklus, keine Fremdabhängigkeit im Kern (die einzige externe, `libs.postgresql`, liegt in `blf-persistence-postgresql`). **E:** Auf dem Stand der Closure (`99d88e0`) deckt sich jede Kante der 42 Projekte mit der Tabelle in §3. **E:** `gradle/jvm-targets.properties` führt `supported=21,25`, `default=21`, `blf-micronaut=25`; `tool-pins.txt` pinnt `jdk21` und `jdk25`; `gradle.properties` schaltet Auto-Detect und Auto-Download ab. **R/E:** `BuildNachweisTest` prüft JDK des Laufs und Class-Version 65 in `blf-api` auf 21 und 25; lokale Ergebnisse unter `blf/ports/blf-api/build/test-results/` zeigen beide Tasks. | ja, mit L-1 (Ziel 25 von `blf-micronaut` ohne Klasse nicht belegt) |
| 2a | `make test` übersetzt alle Module und fährt die Tests ohne Netz | **L/E:** `make -n test` ruft `tools/repo/gradle.sh test`; das Skript fährt Task `jvmMatrixTest` (Klassen, Testklassen, `test`, `testJdk<n>` je JDK ab Ziel) mit `--offline`, `--dependency-verification strict` und Proxy auf einem geschlossenen Port. **R:** Lauf im Netz-Namespace grün, 53 Tasks. Ohne Netz selbst nicht gefahren. | ja (Netzlosigkeit über Aufruf und R, nicht über eigenen Lauf) |
| 2b | hängt an `GATE_CHECKS` | **E:** `repo.mk` führt `GATE_CHECKS += build-tools-verify test`; `make -n gates` zeigt `bash tools/repo/gradle.sh test` zwischen `docs-check` und `compose-pin-check`, danach `stempel.sh check` und `record-gates.sh`. | ja |
| 2c | ein absichtlich roter Test lässt `make gates` fehlschlagen (`SPEC-024`) | **E:** Wegwerfklon von `7b184e2`, Assertion in `BuildNachweisTest` auf `999` gesetzt, `bash tools/repo/gradle.sh test` (der Rezept-Inhalt von `make test`): `blf-api:test` und `blf-api:testJdk25` FAILED, `BUILD FAILED`, Exit 1; die Stempel der Einheiten wurden gelöscht, nichts blieb als `PASS` stehen. `record-gates` hängt an `$(GATE_CHECKS)` und `make` bricht ohne `-k` an der roten Voraussetzung ab; `make gates` selbst nicht gefahren. Der Rot-Beleg zeigt zugleich, dass ein Stempel den roten Test nicht verdeckt. | ja |
| 3 | `make gates` grün | **R:** Nachschau (Proben, `env -i`, ohne Netz). **W:** frischer Klon von `18eff96`, zwei Läufe gleichzeitig, Exit 0 in 45,6 s und 64,1 s, `make test` übernimmt 24 von 26 Einheiten. Die Closure-Notiz nennt „grün auf frischem Klon, Stand `99d88e0`“ ohne Ausgabe. Selbst nicht gefahren (Auftrag). | ja, indirekt (I-2) |
| 4 | Review durchgeführt, Report unter `docs/reviews/` liegt vor, kein Self-Review | Der Bericht `2026-12-01-slice-003-build-geruest.md` mit Nachschau liegt im Archiv der Welle (Archivierung nach `done/`, vom Doku-Gate über `skip-pattern` zugelassen). Skill Version 6. Ob der Reviewer-Kontext vom Bau getrennt war, sagen die Artefakte nicht. | ja für „Report liegt vor“; Kontext-Trennung nicht prüfbar (I-3) |
| 5 | Doku-Update, falls ein öffentlicher Vertrag berührt ist | **L:** `harness/README.md` §Sensors führt `make test`, `make build-tools-verify`, `make build-fetch`, `make build-checksums` mit Bindung; `docs/developer/bauen-und-testen.md` und `harness/sensors/environment-check.md` liegen; `README.md` und `README.de.md` nennen Gerüst und Gates (Zeile 57 bzw. 58) und verweisen auf die Entwicklerdoku; `SPEC-487` und `SPEC-024` führen die Targets. | ja |
| 6 | Closure-Notiz mit Steering-Loop-Lerneintrag | §7 trägt „Was hat funktioniert“, „anders als geplant“, Reviews, Steering-Loop-Eintrag (benannte Spec-Lücke zu den Basispaketen, Träger `slice-039`), Register, Folge-Slices. Reihenfolge der Commits nach `AGENTS.md` §3.3: Inhalt `b870692`, danach reiner Move `81036ae` (0 Zeilen geändert). | ja, mit L-4 |
| 7 | Beobachtungs-Register fortgeschrieben | `BEO-ALL/folgepflicht-einer-adr-ohne-traeger` und `BEO-ALL/zugesagte-versionsbreite-ungebaut` existieren, je `evidence/slice-003.md` nicht leer; `state.md` der zweiten trägt `offen`. Zwei weitere Belege (`pruefsummen-ohne-herkunftspruefung`, `waechter-zusage-gilt-am-rand-nicht`) trug erst die Closure von `slice-039` nach. | ja, mit L-2 |
| 8 | Jedes Risiko aus §6 trägt einen Ausgang | Vier Risiken, vier Ausgänge: zweimal entfallen (Belege `make build-fetch`, `tool-pins.txt`: **E** bestätigt), einmal eingetreten (`slice-039` liegt als Datei unter `done/wave-010-durchstich/`), einmal weiter offen (Register-Eintrag besteht, `offen`). | ja |
| 9 | (offen) Die drei Paarungen prüft die Closure der Welle | Siehe unten. | ja, von der Welle gedeckt |

### Das offene Kästchen gegen die Results-Notiz

Die Results-Notiz (Abschnitt „Verifikation“) führt die drei Paarungen: (a) jeder Zielort mit `liegt in` trägt
`seit wave-001-geruest-und-gates`, (b) jeder genannte Folge-Slice liegt als Datei vor, (c) jede genannte Register-
Kennung ist ein Verzeichnis mit nicht leerem `evidence/`. Für `slice-003` nachgeprüft:

- **(a)** §7 von `slice-003` trägt kein Feld `liegt in`; die Paarung trifft ihn nicht. Die Hard-Rule-Änderungen der
  Welle, die aus `slice-003` herrühren (`AGENTS.md` §3.1 und §4), tragen `seit wave-001-geruest-und-gates`.
- **(b)** `slice-039` liegt unter `docs/plan/planning/done/wave-010-durchstich/`. Die Liste der Results-Notiz nennt ihn
  nicht (sie führt nur die Folge-Slices der Welle selbst); die Datei besteht.
- **(c)** Beide in §7 genannten Kennungen sind Verzeichnisse mit nicht leerem `evidence/slice-003.md`.

Das Kästchen bleibt im eingefrorenen Archiv offen, wie der Auftrag es verlangt; die Prüfung ist erfolgt und trägt.

## ADR-Konformität der Bezüge aus §1

| ADR | Status | Befund |
|---|---|---|
| [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md) | Accepted | Verzeichnisse nach Rolle im Hexagon, Hauptrolle je Verzeichnis; konform. |
| [ADR-0008](../plan/adr/0008-generischer-framework-kern.md) | Accepted | Port-Module blieben zum Closure-Stand angehalten, Ports in `blf-api`; konform. Später durch [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) bewegt, nicht Gegenstand dieser Prüfung. |
| [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md) | Accepted | Ein Gradle-Projekt je Artefakt, `java-platform` für beide BOMs ohne Einträge; Publikation laut §1 nicht Teil. |
| [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) | Accepted | Laut §1 Sache von `slice-004` und `slice-005`; vom Gerüst nicht berührt. |
| [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md) | Accepted | Nr. 1 (21 für alle, geprüft auf beiden) und Nr. 3 (Ort `gradle/jvm-targets.properties`) erfüllt; Nr. 2 (`blf-micronaut` 25) nur als Wert, siehe L-1. |
| [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) | Accepted | Wrapper mit Prüfsumme, Abhängigkeiten mit `verification-metadata.xml` (`verify-signatures=false`, vom Slice als Grenze genannt); die Folgepflicht „Gate für die Versionen der Build-Werkzeuge“ ist mit `make build-tools-verify` geliefert und läuft: im Hauptbaum Exit 0 mit sechs Werkzeugen, im Wegwerfklon mit falschem Patch-Pin (Verzeichnis fehlt) Exit 1. |

## Plan-vs-Code (§3 gegen heutigen Stand)

Jede Datei der Tabelle und der Nacharbeit besteht (`settings.gradle.kts`, `build-logic/`, `gradle.properties`,
`gradlew`, `gradle/wrapper/`, `gradle/libs.versions.toml`, `gradle/verification-metadata.xml`,
`gradle/jvm-targets.properties`, `tools/repo/gradle.sh`, `tools/repo/build-tools-verify.sh`,
`tools/repo/environment-inventory.txt`, `repo.mk`, `.viper.sh`, `.gitignore`, die drei README, `docs/developer/`,
`harness/sensors/environment-check.md`, `BuildNachweisTest.kt`). Der rote Gegenfall war laut Plan zeitweise und liegt
nicht im Baum. Auf dem Stand der Closure stimmten Orte und Kanten mit der Tabelle überein.

**Spätere Änderungen anderer Slices, keine Abweichung des Slice:**

- `blf-api` liegt unter `blf/ports/` (Plan: `blf/core/`), `open-iam-api` unter `iam/ports/`, neu `iam/domain/` mit
  `open-iam-domain`: 43 statt 42 Projekte. Das ist die Umsetzung der im Plan „angehaltenen“ Port- und Domain-Module
  ([ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md), `slice-039`).
- Die zwölf Connectoren hängen an `open-iam-api` (Plan: `open-iam-provisioning`), die zwei Quellen ohne
  `open-iam-identity`, `open-iam-identity` neu an `open-iam-domain`; `SPEC-110` nennt heute dieselbe Richtung.
- `make test` übernimmt gestempelte Einheiten (`stempel/`,
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)),
  `tools/repo/gradle.sh` trägt weitere Unterbefehle; dazu `referenzanwendung` als 44. Gradle-Projekt außerhalb der
  Matrizen (`SPEC-283`).

## Befunde

### HIGH

Keiner.

### MEDIUM

Keiner.

### LOW

**L-1: Das Übersetzungsziel 25 von `blf-micronaut` hat keinen dauerhaften Nachweis.** DoD-Punkt 1 verlangt „übersetzt
mit den gepinnten JDKs für die Ziel-JDK nach `SPEC-199`“. Das JAR `blf/adapters/driving/blf-micronaut/build/libs/
blf-micronaut.jar` enthält allein das Manifest; das Modul hat keine Quelle und keinen Test, es gibt keinen Stempel
`blf-micronaut`. Die Nachschau des Reviews hielt fest, dass eine gelöschte Zeile `blf-micronaut=25` grün bleibt: den
Wert selbst hält kein Test. Der Ausnahmewert ist in der Konfiguration richtig und gegen Tippfehler im Schlüssel
geschützt (eigene Probe: `blf-micronault=25` bricht den Build mit „unbekannte Schluessel“, Exit 2). Sein Wirken auf
Klassen ist es nur, sobald das Modul Code hat. Weder §6 noch das Register noch ein Slice in `open/`, `next/` oder
`in-progress/` trägt das; die Fitness Function der ADR (`make consumer-smoke`,
[ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md))
gehört zur Release-Welle. Beleg: `gradle/jvm-targets.properties` · `blf-micronaut=25`, Inhalt des JAR. Das kippt den
DoD-Punkt nicht, weil die Nachschau die Grenze benannt hat; es fehlt der Träger mit Kennung.

**L-2: Die Finding-Klassen des Reviews sind nur teilweise ins Register gewandert.** Der Bericht führt fünf Klassen und
sagt, sie „gehen in die Slice-Closure §7“. §7 trägt zwei Einträge (`folgepflicht-einer-adr-ohne-traeger` aus F-1,
`zugesagte-versionsbreite-ungebaut` aus F-9); `waechter-zusage-gilt-am-rand-nicht` (F-3) und
`pruefsummen-ohne-herkunftspruefung` (im §7 unter „Offen“ genannt) trug erst `slice-039` nach, der selbst vermerkt „dort
in §7 genannt, nicht eingetragen“. Für die drei Klassen „Konfigurationsschlüssel ohne Abgleich fällt still auf den
Default“, „Plan widerspricht sich selbst“ und „Skript verlangt mehr als die zugesagte Mindestversion“ trägt kein
Register-Eintrag einen Beleg `slice-003`. Ob sie unter anderem Namen zählen, ist aus den Artefakten nicht
prüfbar. Beleg: `docs/plan/planning/observations/` (Suche nach `slice-003` findet nur vier Dateien).

**L-3: Der Ausgang von N-3 der Nachschau fehlt in der Closure-Notiz.** Die Nachschau sagt, N-1 bis N-3 „gehören mit
Ausgang in die Closure-Notiz“. N-1 (`make docs-check` ohne Werkzeugprüfung) steht in §7 unter „Offen“ und ist in
`harness/sensors/environment-check.md` auf die geltende Zusage zurückgenommen; N-2 steht nachgezogen in
`harness/README.md` §Safety. N-3 (ob „`.viper.sh` installiert nur“ heißt, dass es Versionen nicht vergleicht; „zu
klären mit dem Nutzer“) kommt in §7 nicht vor, und `.viper.sh` vergleicht weiter, wie sein Kopf es zusagt. Die Vorgabe
des Nutzers ist damit weder als erfüllt noch als ausgelegt festgehalten. Beleg: Slice §7 (Archiv), Nachschau N-3,
`.viper.sh` · „Zusage: Exit 0 nur, wenn jedes Werkzeug“.

**L-4: Die benannte Spec-Lücke zu den Basispaketen hat keinen sichtbaren Ausgang.** §7 legt sie auf `slice-039`
(„legt sie mit dem ersten Code fest“). Dessen Plan wiederholt allein den Satz („werden mit dem ersten Code festgelegt“);
seine Closure-Notiz nennt kein Ergebnis dazu. `spec/specification.md` sagt „Basispaket gleich der Group-ID“
(`SPEC-201`) und „Basispaket des Moduls“ (`SPEC-279` Nr. 2 a)), aber keinen Paketnamen je Modul; der Code nutzt
`io.github.pt9912.openiam.blf.api`, `...blf.model`, `...iam.domain`. Ob das die Lücke schließt oder sie offen blieb,
ist nicht erkennbar. Das ist der Steering-Loop-Eintrag des Slice, dessen Träger geschlossen ist, ohne ihn zu quittieren.

### INFO

**I-1: Beleg der drei Durchstich-Targets.** Der Slice ändert Dateien außerhalb von `docs/`, `spec/`, `stempel/`,
`.claude/` und `.harness/`, die kein Markdown sind; nach `.claude/agents/verifier.md` und
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) wäre der Beleg ein Befund.
Die Closure-Notiz führt keinen. Er war nicht möglich und nicht verlangt: Die Closure fiel auf 2026-12-01, die ADR ist
`Accepted` am 2026-12-02, und `repo.mk` kannte auf dem Stand `99d88e0` kein Target `durchstich` (Prüfung per
`git show 99d88e0:repo.mk`). Der Pflichtlauf der Welle steht in der Results-Notiz: je Exit 0 auf einem frischen Klon
von `18eff96`, der auf `main` liegt; dieser Stand enthält den Code von `slice-003`, ist aber nicht der Stand der
Closure des Slice. Die Targets sind hier **nicht gefahren**.

**I-2: Der Beleg „`make gates` grün“ der Closure-Notiz ist eine Behauptung ohne Ausgabe.** Er trägt über die
Nachschau des Reviews (Proben mit Befund und Exit) und über die Results-Notiz (Läufe mit Zeit und Zählung auf
`18eff96`). Auf `99d88e0` selbst liegt kein Lauf-Protokoll im Repo.

**I-3: Der Review-Bericht liegt nur noch im Archiv.** `docs/reviews/` führt ihn nicht mehr; der Weg dorthin ist
`archive.zip` der Welle. Das ist der vorgesehene Ablauf der Archivierung und das Doku-Gate lässt ihn über
`skip-pattern` zu. Ob der Reviewer-Kontext vom Bau getrennt war („kein Self-Review“), nennt der Bericht nicht; der
Verifier kann es aus den Artefakten weder bestätigen noch widerlegen.

**I-4: Die Wegwerfprobe übernahm keinen Stempel.** In der Kopie des Hauptzweigs (mit gebrochenem Test in `blf-api`)
meldete der Lauf „0 von 28 stempelbaren Einheiten übernommen“, alle fuhren. Das erklärt sich plausibel daraus, dass
fast jede Einheit von `blf-api` abhängt und dessen Verzeichnis in die Hülle des Hashes fällt; untersucht ist es nicht,
und es ist kein Gegenstand von `slice-003`.

**I-5: Die Herkunftsprüfung der Prüfsummen bleibt Grenze.** `gradle/verification-metadata.xml` führt 66 Komponenten,
`verify-signatures` ist `false`. Der Slice nennt es unter „Offen“, und `AGENTS.md` §3.1 trägt die Regel dazu seit
`wave-001-geruest-und-gates`; sie galt zur Zeit des Slice noch nicht und ist hier nicht rückwirkend angewandt.

## Grenzen

- **Nicht gefahren:** `make gates`, `make docs-check` im Sinne eines Volllaufs der Gates, die drei Durchstich-Targets,
  `make build-fetch`, `.viper.sh`, jeder Lauf mit Docker oder ohne Netz im Namespace.
- **Eigene Läufe, alle in einer Wegwerfkopie (`git clone` des committeten Stands im Scratchpad, ohne Änderung des
  Hauptbaums):** (1) `tools/repo/gradle.sh test` mit rot gesetztem Test: Exit 1, 59 s, ein Gradle-Lauf über alle
  Module mit allen Tests (das war mehr als ein enger Sensor; die Kopie ist verworfen). (2) `tools/repo/gradle.sh test`
  mit `blf-micronault=25`: Exit 2 nach 7 s. (3) `tools/repo/build-tools-verify.sh` mit falschem Patch-Pin: Exit 1.
  Im Hauptbaum nur lesend: `tools/repo/build-tools-verify.sh` (Exit 0), `make -n test`, `make -n gates`.
- Die Probe (3) setzt ein fehlendes Verzeichnis, keine gemeldete falsche Version in vorhandenem Verzeichnis; diese Form
  hat die Nachschau des Reviews belegt (Exit 1) und dieser Lauf nicht wiederholt.
- Netzlosigkeit von `make test` ist über Aufruf (`--offline`, Proxy auf geschlossenem Port) und über die Probe des
  Reviews belegt, nicht über einen eigenen Lauf im Netz-Namespace.
- Ob eine Matrix-Zeile im Wortlaut „erlaubt“ lässt, was die Kante im Code tut, ist für die Spalte „Erlaubte
  Abhängigkeit“ gelesen, nicht maschinell geprüft; `make architecture-check` (Allowlists der Build-Dateien) ist hier
  nicht gefahren (braucht Docker).
- Der Slice-Plan wurde aus der entpackten, eingefrorenen Fassung im Archiv gelesen; die Kurzfassung unter `done/` ist
  nicht gegen sie abgeglichen.

# Slice slice-320: Testabdeckung als Gate festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) ·
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md). Keine Anforderung des Lastenhefts:
Die Abdeckung ist ein Werkzeug der Entwicklung, keine Zusage an den Auftraggeber.

**Berührte Spec-Stellen:** `specification.md` §7 (Festlegungen der Harness-Werkzeuge) · `specification.md` §3
(Defaults und Konstanten).

**Verantwortlich:** Claude (Zweig `slice-320`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make gates` misst die Abdeckung der Kotlin-Hauptquellen durch die Tests in `make test` und bricht unter
einer festgelegten Schwelle.

Heute führt weder die Spezifikation noch der Build ein Werkzeug oder eine Schwelle für die Abdeckung von Zeilen oder
Zweigen. „Abdeckung“ meint dort die Matrix Anforderung → Szenario und die Abdeckung des Bedrohungsmodells.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Anforderung im Lastenheft — die Abdeckung bleibt Werkzeug der Entwicklung, ihre Werte schärft eine ADR ohne
  Change Request (Baseline-Regelwerk `modul-03-spec.md` §Ziel-Form: Spezifikation, „Obligatorisch“).
- Kein Mutationstest — seine Laufzeit darf die Entwicklung nicht bremsen; ob und wann ein Mutationssensor außerhalb
  von `make gates` läuft, entscheidet der Operator als eigenen Vorgang. Die ADR führt ihn allein als verglichene
  Alternative.
- Keine Abdeckung der Durchstiche (`src/durchstich`) — sie laufen mit Testumgebung außerhalb von `make gates`
  ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)); die SPEC nennt diese Grenze.
- Kein Nachziehen fehlender Tests in Bestandsmodulen — liegt ein Modul unter der Schwelle, nennt die Spezifikation
  den Anfangswert oder die Ausnahme mit Grund; das Schließen der Lücke ist Arbeit der Slices des Moduls.
- Kein Lauf der Durchstich-Messung nach
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9 — er misst die
  Tasks des Quellsatzes `durchstich` mit Testumgebung und hat keine Schwelle; er wird ein eigener Folge-Slice mit
  seinem Eintrag in der Spezifikation. Bis dahin hält das Gate für die drei Adapter mit Durchstichen allein die
  Sperrklinke aus den Tests ohne Testumgebung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Eine ADR wählt Werkzeug, Messgröße (Zeilen, Zweige) und Messort und vergleicht mindestens drei Alternativen,
      darunter Kover, JaCoCo und Mutationstest; sie nennt die Fitness Function, die gemessene Laufzeit von `make test`
      mit und ohne Messung und den Re-Evaluierungs-Trigger.
- [x] `specification.md` §7 und §3 führen mit neuen `SPEC-<NNN>` Werkzeug, Messgegenstand, Schwellwerte,
      Ausnahmen mit Ort und Form, Berichtsformat und Exit-Codes sowie die Behandlung übernommener Stempel und der
      JDK-Matrix; die ADR schärft sie in `Schärft:`.
- [x] Das Gate steht in `make gates` mit Pin und Prüfsumme des Werkzeugs, Zeile in `harness/README.md` §Sensors und
      einem Fall, der unter der Schwelle rot wird.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind in der Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/` und ADR-Index | neu / update | Wahl von Werkzeug, Messgröße und Messort |
| `spec/specification.md` §3, §7 und Historie | update | `SPEC-537` bis `SPEC-539` neu; `SPEC-513` Anm. 6, `SPEC-024`, `SPEC-294` Anm. 3 fortgeschrieben |
| `gradle/libs.versions.toml`, `gradle/verification-metadata.xml` | update | JaCoCo 0.8.15 mit Prüfsummen ([ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)) |
| `build-logic/build.gradle.kts`, `openiam.stempel.gradle.kts`, neu `Abdeckung.java` unter `build-logic/src/main/java` | update / neu | Agent am Test-Task `test`, Umwandlung in die Textform, Liste der Module, Auswertung |
| `tools/repo/stempel.sh`, `tools/repo/gradle.sh` | update | Messdatei in der Beleggruppe, Herkunft der Messung, Satz `fixtures-coverage-check`, Prüfung |
| `tools/repo/coverage-check.sh`, `tools/repo/coverage-fixtures.sh`, `tools/repo/coverage/` | neu | Gate, Konfiguration mit Untergrenzen und Ausnahmen, Fixture-Satz |
| `tools/repo/stempel-probe.sh` | update | Fälle der Messdatei in Plan, Abschluss und Prüfung |
| `repo.mk`, `.d-check.yml`, `harness/README.md` §Sensors, `harness/sensors/coverage-check.md` | neu / update | Targets in `make gates`, Pin der Untergrenzen, Bindung, Grenze und Ausgänge |

Stempel, JDK-Matrix, Lizenz und Herkunft entscheidet
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 1 bis 11.

**Weg (Implementer).**

- **Gemessene Einheit:** `test-<Projekt>-jdk<z>` mit `<z>` aus `gradle/jvm-targets.properties` (Eintrag des Artefakts,
  sonst `default`), das ist der Task `test`. `openiam.stempel` wendet unter `make test` das Gradle-Plugin `jacoco` an,
  schaltet den Agent an jedem anderen Test-Task ab und setzt am Task `test` `includes = io.github.pt9912.openiam.*`
  und die Ausführungsdaten ins Arbeitsverzeichnis.
- **Textform:** Ein `doLast` am Task `test` wandelt die Ausführungsdaten mit `org.jacoco.core` in Zeilen
  `klasse <Kennung, 16 Hex> <Name> <Proben als 0 und 1>`, in Byte-Ordnung des Namens; weg fallen Klassen ohne
  ausgeführte Probe und die Testklassen des eigenen Projekts. `stempel.sh abschluss` setzt die drei Kopfzeilen
  `format 1`, `einheit`, `hash` davor und legt `stempel/<Kennung>.abdeckung` mit dem Stempel ab (wie die Berichte nach
  [ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md)). Ein Stempel einer gemessenen
  Einheit ohne passende Messdatei wird nicht übernommen. Die Stichprobe schreibt die Messdatei neu.
- **Auswertung:** Dieselbe Java-Klasse (`Abdeckung`, im Build `build-logic`, ohne Kotlin zur Laufzeit) läuft in
  `make coverage-check` ohne Gradle-Start: `make test` legt unter `build/stempel/abdeckung/` die Herkunft je gemessener
  Einheit, die Liste der Module mit ihren Klassenverzeichnissen und den Klassenpfad samt JDK ab. Sie zählt Zeilen und
  Zweige je Modul aus den Bündel-Zählern von JaCoCo und meldet fremde Klassen-Kennungen. Untergrenzen, Ausnahmen,
  Exit-Codes und Bericht nach [`SPEC-081`](../../../../spec/specification.md#spec-081--ci-gates-und-reports) trägt
  `tools/repo/coverage-check.sh`, wie bei `solid-check`.
- **Konfiguration:** `tools/repo/coverage/untergrenzen.txt`, eine Zeile `untergrenzen:` mit allen Modulen und je
  Modul einer Zahl oder `testkit`; der Pin `coverage-line-floor` in `.d-check.yml` hält die Zeile gleich der Zelle von
  `SPEC-539`.
- **Fixture-Satz `fixtures-coverage-check`:** übersetzt zwei Beispielmodule und eine Testklasse aus
  `tools/repo/coverage/fixtures/` mit dem gepinnten JDK, fährt sie mit dem Agent, wandelt mit `Abdeckung` und fährt
  `coverage-check.sh` gegen eigene Herkunft, Module und Konfiguration. Fälle: unter der Untergrenze Exit 1, genau auf
  ihr Exit 0, über ihr mit Hinweis auf eine höhere Untergrenze Exit 0, `testkit` Exit 0, fehlende Messdatei, fremde
  Klassen-Kennung, Einheit ohne `PASS`, Modul ohne Eintrag, Eintrag ohne Modul je Exit 2. Eingänge: Prüfer
  (`build-logic`, Skripte, Fixtures), Pins (`gradle/libs.versions.toml`, `gradle/verification-metadata.xml`,
  `gradle/jvm-targets.properties`, `tools/repo/tool-pins.txt`) und `stempel.sh`.

**Werkzeug-Abweichung, entschieden in**
[ADR-0100](../../adr/0100-jacoco-artefakte-allein-agent-und-core.md)**:** Die Auswertung braucht allein
`org.jacoco.core` mit ASM, die Messung `org.jacoco.agent`. `org.jacoco.ant` und `org.jacoco.report` aus
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 1 bezieht der Build nicht,
weil der Bericht nach `SPEC-081` aus dem Skript kommt und kein Report-Task läuft.

**Bindung der Fälle:** Keine `LH-*`; die Fälle binden an die Fitness Function von
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md): `make coverage-fixtures`
(Nr. 10), `make stempel-probe` und `make stempel-check` (Messdatei der Beleggruppe), `make docs-check` (`pinsync`),
`make build-tools-verify` und der Build mit Prüfsummen.

**Benannt statt gebaut:** Die Durchstich-Messung (Nr. 9, §1). Ein Pfad, der nur unter einer anderen JDK als dem
Übersetzungsziel läuft, zählt nicht (Nr. 4, Grenze). Eine von Hand geänderte Messdatei mit passendem Hash hält, bis die
Stichprobe sie überschreibt (Nr. 5, Grenze).

**Herkunft der Komponenten** (`AGENTS.md` §3.1, Nr. 11), geprüft am 2026-12-10 vor dem Commit der Prüfsummen: Jede
Datei und ihre `.asc` aus Maven Central (`https://repo1.maven.org/maven2/`) in ein leeres Verzeichnis geladen, SHA-256
gegen den Eintrag in `gradle/verification-metadata.xml` gehalten (alle 13 gleich), Schlüssel von `keyserver.ubuntu.com`
und `keys.openpgp.org` in einen leeren Schlüsselring, `gpg --verify` je Datei. Keine Vorabversion; kein Schlüssel
abgelaufen oder widerrufen.

| Komponente | Version | Repository | Dateien | Signatur | Fingerabdruck |
|---|---|---|---|---|---|
| `org.jacoco:org.jacoco.agent` | 0.8.15 | Maven Central | jar, pom | gültig | `A413 F67D 71BE EC23 ADD0 CE0A CB43 338E 060C F9FA` (Evgeny Mandrikov, CODE SIGNING KEY) |
| `org.jacoco:org.jacoco.core` | 0.8.15 | Maven Central | jar, pom | gültig | wie oben |
| `org.jacoco:org.jacoco.build` (Eltern-POM) | 0.8.15 | Maven Central | pom | gültig | wie oben |
| `org.ow2.asm:asm` | 9.10.1 | Maven Central | jar, pom | gültig | `A5BD 02B9 3E7A 4048 2EB1 D66A 5F69 AD08 7600 B22C` (Eric Bruneton) |
| `org.ow2.asm:asm-commons` | 9.10.1 | Maven Central | jar, pom | gültig | wie `asm` |
| `org.ow2.asm:asm-tree` | 9.10.1 | Maven Central | jar, pom | gültig | wie `asm` |
| `org.ow2.asm:asm-bom` | 9.10.1 | Maven Central | pom | gültig | wie `asm` |
| `org.ow2:ow2` (Eltern-POM) | 1.5.1 | Maven Central | pom | gültig | `10F3 C7A0 2ECA 55E5 02BA DCF3 991E FB94 DB91 127D` (Antoine Mottier, OW2) |

Grenze: Die Schlüssel kommen von Schlüsselservern; dass ein Fingerabdruck dem Herausgeber gehört, belegt kein
unabhängiger Kanal. Beide Server lieferten für JaCoCo und ASM denselben Schlüssel, der für `ow2` liegt nur bei
`keys.openpgp.org`. Gradle prüft die Signaturen nicht selbst (`verify-signatures` bleibt aus); die Prüfsumme hält die
Artefakte ab jetzt.

**Nach dem Code-Review** (Report `docs/reviews/2026-12-10-slice-320-code.md`):

- **Fälle für jeden Exit-2-Zweig (F-1):** `make coverage-fixtures` nimmt fünf Fälle auf: fremder Kopf, leere Herkunft,
  Klasse in zwei Modulen, unverträgliche Messdaten, Messdatei außer Byte-Ordnung. Jeder ist an seiner Mutation
  rot gesehen.
- **`testkit` als geschlossene Menge (F-2):** `coverage-check.sh` nimmt `testkit` allein für `blf-testing` und
  `open-iam-testing` an, sonst Exit 2; zwei Fälle (`testkit` an `blf-testing`, an einem anderen Modul).
- **Python der Probe von [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) (F-3):**
  Gewählt ist eine Zeile `python3` mit Prüfform `Anwesenheit` und Pflichtgrad `optional` in
  `tools/repo/environment-inventory.txt`, kein Vermerk im Beleg. Die Belege einer angenommenen ADR werden abgelegt, wie
  sie gelaufen sind (`docs/plan/adr/belege/README.md`); ihr Aufruf (`parse.py` über `reports.txt`) steht im `README.md`
  des Belegs schon, ein Vermerk ändert ihn nicht und hielte das Werkzeug weiter aus dem Inventar. Die übrigen Werkzeuge
  der Proben stehen bereits in diesem Inventar (`od`, `head`, `seq`, `sleep`, Kontext „Proben unter
  `docs/plan/adr/belege/`"), AGENTS.md §3.1 verlangt den Eintrag. `pflicht` wäre falsch: Kein Gate und kein Skript unter
  `tools/` ruft Python, die Belege laufen nie in einem Gate, und ein Rechner ohne Python soll die Gates fahren.
  `optional` meldet ein fehlendes Python als Warnung. Die Zeile deckt auch die Proben anderer ADRs mit Python
  (`probe.py`, `lauf.sh`).
- **Koordinaten von JaCoCo (F-4):** `openiam.stempel` liest Agent und Core aus dem Versionskatalog (`jacoco-agent`,
  `jacoco-core`); keine Zeichenkette nennt sie ein zweites Mal.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Operator priorisiert den Slice; kein anderer Slice hält `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Messung mit Stempeln verlangt eine Änderung des
  Stempelformats; dann trägt ein eigener vorgelagerter Slice diese Änderung.
- `in-progress` → `open` (blockiert): Kein Werkzeug ist mit geprüfter Herkunft ohne Netz lauffähig.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die ADR ist angenommen, `make gates` bricht im Fall unter der Schwelle und ist auf dem Hauptzweig grün, und die
Closure-Notiz verankert den Review.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Messung verlängert `make test` spürbar oder hebt die Übernahme der Stempel faktisch auf; die ADR nennt die
  gemessene Laufzeit mit und ohne Messung. — **Ausgang:** entfallen: Die Übernahme wirkt, eine übernommene Einheit
  liefert ihre Messdatei ohne Lauf (Verifikation: 43 von 45 Einheiten übernommen, Messdatei der Stichprobe
  byte-gleich). Gemessen nach der Einführung: `make test` mit Übernahme 18 s bis 68 s, ohne Übernahme 10 min 08 s bis
  10 min 51 s; `make coverage-check` rund 1 s. Den Anteil der Messung an einer gefahrenen Einheit belegt die
  Erkundung der ADR (303 s ohne, 315 s mit Messung). Einen einzelnen Lauf von `make gates` mit rund 65 s liest das
  Trigger-Audit von `wave-011-testabdeckung` gegen den Trigger „im Mittel einer Welle über 60 s“ der
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und der
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md).
- Ein Anfangswert unter dem Bestand wirkt nicht; einer darüber bricht Bestandsmodule ohne eigenen Slice. —
  **Ausgang:** entfallen: Die Anfangswerte folgen der Regel aus
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 auf dem ersten Lauf des
  Gates; Review und Verifikation haben alle Zahlenwerte nachgerechnet, kein Modul liegt darunter. Das Anheben auf das
  Ziel trägt `wave-011-testabdeckung`.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** Die Messdatei neben dem Stempel hält die Übernahme: Eine übernommene Einheit liefert ihre
  Messdaten ohne Lauf, die Auswertung über alle Einheiten misst Module, deren Tests anderswo liegen
  (`open-iam-access-types` 100 % statt 8,7 % aus den eigenen Tests). Die Mutationsproben von Review, Nachschau und
  Verifikation fanden jede Lücke im Fallsatz, bevor der Stand nach `main` ging; kein geprüftes Szenario ließ das Gate
  falsch grün.
- **Was ging anders als geplant:** Der erste Review fand fünf Exit-2-Zusagen ohne Fall (F-1), eine geschlossene
  Ausnahmemenge, die das Skript für jedes Modul annahm (F-2), und ein Werkzeug der Probe ohne Inventar (F-3); die
  Korrektur steht in §3 „Nach dem Code-Review“, die Nachschau hat jede Mutation rot gesehen. Die Artefaktmenge Agent
  und Core setzte `7310470ad` um, bevor
  [ADR-0100](../../adr/0100-jacoco-artefakte-allein-agent-und-core.md) sie in `753e8f3ee` entschied (F-7); §3 führte
  sie bis dahin als vorgelegt, und die ADR war vor der Closure angenommen.
- **Review:** [Code-Prüfung](../../../reviews/2026-12-10-slice-320-code.md) ·
  [Nachschau](../../../reviews/2026-12-10-slice-320-code-r2.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-10-slice-320-verifikation.md).
- **Belege mit Commit** (`AGENTS.md` §6, Verifikation V-5): `make gates` ist grün auf `4770b9f42` und auf
  `2352b6a44`, dem Merge in `main`. `make durchstich` (365 Fälle), `make durchstich-keycloak` (13) und
  `make durchstich-ganzer-weg` (1) liefen grün auf `4770b9f42`; die JUnit-Berichte binden sich über Zeitstempel an
  diesen Stand, nicht über einen Hash. `4770b9f42` ist zweiter Elter-Vorfahr des Merges und damit Vorfahr von `main`
  (`git merge-base --is-ancestor`). Bis `2352b6a44` ändern sich allein
  `docs/reviews/2026-12-10-slice-320-code-r2.md`, `docs/reviews/2026-12-10-slice-320-verifikation.md` und
  `harness/sensors/coverage-check.md` (`git diff --stat 4770b9f42 2352b6a44`); keine Datei unter `src/`,
  `build-logic/`, `gradle/` oder `tools/`.
- **Laufzeit (V-1):** Die DoD-Zeile 1 verlangt die Laufzeit „von `make test`“ mit und ohne Messung;
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) misst die Test-Tasks `test`
  über Gradle direkt (303 s ohne, 315 s mit Messung, JDK 21) und nennt den Lauf über `make test` als nicht gemessen.
  Die Zeile ist abgehakt, mit dieser Abweichung im Messweg; ein Nachlauf ist nicht gefordert. Begründung: Der Agent
  misst in der JVM der Test-Tasks, die `make test` und der Erkundungslauf gleich fahren; `make test` fügt allein das
  Schreiben der Messdatei hinzu. Was das Risiko in §6 fragt, belegen die Läufe nach der Einführung: mit Übernahme
  18 s bis 68 s, ohne Übernahme 10 min 08 s bis 10 min 51 s für alle Einheiten auf beiden JDK, davon gemessen nur die
  auf JDK 21; `make gates` rund 1 min 05 s, `make coverage-check` rund 1 s, weit unter dem Trigger von 15 s. Ein
  Vergleichslauf ohne Messung verlangte einen Arbeitsbaum mit zurückgenommenem `build-logic` und änderte an dieser
  Bewertung nichts. Gezählt in `BEO-ALL/dod-messung-auf-anderem-weg-erhoben`.
- **Notizen mit Ausgang** (Nachschau R-2 bis R-4, Verifikation V-2 bis V-4, Code-Prüfung F-5 bis F-8):
  - R-1 (LOW, Grenze-Zeile nennt eine Review-Regel ohne Träger): behoben in `3eff49e0d`; die Sensor-Beschreibung sagt,
    dass für `build-logic` und die Skripte keine Grenze der Zeilenlänge gilt. Mit F-6 gezählt, siehe
    Steering-Loop-Eintrag.
  - R-2 (Fall `byte-ordnung` hängt an der Ordnung der Klassen-Kennungen): hingenommen. Kippt die Ordnung mit einem
    anderen JDK, endet der Fall mit Exit 0 statt 2 und `make coverage-fixtures` wird rot, also laut, nie falsch grün;
    der Lauf, der die JDK-Pins ändert, sieht es im selben `make gates`.
  - R-3 (Dateiname des Agent-JARs wiederholt Artefakt und Version): hingenommen; weichen Katalog und Name ab, scheitert
    `single` beim Konfigurieren laut.
  - R-4 (Pflichtgrad der Werkzeuge der Proben uneinheitlich): hingenommen; `pflicht` für `od`, `head`, `seq` und
    `sleep` ist der strengere Wert, `python3` bleibt `optional`, weil kein Gate und kein Skript unter `tools/` es ruft.
    Keine der beiden Formen lässt eine Prüfung falsch grün.
  - V-2 (Spezifikation adressiert `SPEC-537` teils mit „Nr.“, teils mit „Anm. 8“): Träger
    [slice-327](../in-progress/slice-327-abdeckung-durch-die-durchstiche-messen.md), der neben `SPEC-537`
    den Eintrag der Durchstich-Messung schreibt und die Adressierung im selben Abschnitt angleicht.
  - V-3 (Datei-Tabelle in §3 ohne `docs/developer/bauen-und-testen.md` und `tools/repo/environment-inventory.txt`):
    hier festgehalten; die erste ist Doku-Update, die zweite steht unter „Nach dem Code-Review“ (F-3).
  - V-4 (Signaturprüfung nicht nachfahrbar, Signaturdateien und Schlüsselring nicht abgelegt): hingenommen; §3 nennt
    Fingerabdrücke und die Grenze der Schlüsselserver, die Prüfsummen hält der strikte Build. Die Grenze trägt die
    Regel in `AGENTS.md` §3.1 mit ihrem Auflösungs-Trigger.
  - F-5 (Klassenpfad aus dem Cache von Gradle): als Grenze in `harness/sensors/coverage-check.md` benannt; der
    Fehlerfall ist Exit 2, nie grün.
  - F-8 (HIGH „Decken-Regel verletzt“ nennt jede Datei außerhalb von `spec/`): Der Reviewer-Skill nimmt die Dateien
    eines Harness-Werkzeugs in der Spezifikation und Code-Pfade der Sicht aus, wie Baseline-Regelwerk
    `modul-03-spec.md` §Ziel-Form: Spezifikation und §Ziel-Form: Architektur-Sicht sie zulassen
    (`.harness/skills/reviewer.md` Version 11).
- **Steering-Loop-Eintrag:** Reviewer-Skill geschärft: Eine Zeile über 120 Zeichen außerhalb von `src/main` unter
  `blf/` und `iam/` ist kein Befund, auch nicht INFO, und eine Sensor-Beschreibung nennt dafür keine Review-Regel —
  liegt in `.harness/skills/reviewer.md §Klassifikation, „Kotlin-Zeile über 120 Zeichen“`.
  Auslöser: `BEO-ALL/zeile-ueber-120-ausserhalb-src-main` (slice-177, slice-183, slice-320 — 3×).
- **Beobachtungs-Register:**
  `BEO-ALL/zeile-ueber-120-ausserhalb-src-main`
  ([F-6, R-1](../observations/BEO-ALL/zeile-ueber-120-ausserhalb-src-main/evidence/slice-320.md); 3×, verkörpert) ·
  `BEO-ALL/tragende-stelle-ohne-fall`
  ([F-1](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-320.md)) ·
  `BEO-ALL/zugesagte-grenze-als-verstellbarer-default`
  ([F-2](../observations/BEO-ALL/zugesagte-grenze-als-verstellbarer-default/evidence/slice-320.md)) ·
  `BEO-ALL/werkzeug-eines-skripts-ohne-inventar`
  ([F-3](../observations/BEO-ALL/werkzeug-eines-skripts-ohne-inventar/evidence/slice-320.md)) ·
  `BEO-ALL/beleg-und-gelaufener-stand-getrennt`
  ([V-5](../observations/BEO-ALL/beleg-und-gelaufener-stand-getrennt/evidence/slice-320.md)); die vier sind
  verkörpert, ihre Regel griff im Review bzw. in der Verifikation · neu
  `BEO-ALL/umsetzung-vor-der-abloesenden-adr`
  ([F-7](../observations/BEO-ALL/umsetzung-vor-der-abloesenden-adr/evidence/slice-320.md)) · neu
  `BEO-ALL/dod-messung-auf-anderem-weg-erhoben`
  ([V-1](../observations/BEO-ALL/dod-messung-auf-anderem-weg-erhoben/evidence/slice-320.md)).
- **Folge-Slices:** [slice-327](../in-progress/slice-327-abdeckung-durch-die-durchstiche-messen.md) misst die
  Abdeckung durch die Durchstiche nach
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9
  (Folgepflicht „eigener Bau“), vorgesehen für `wave-011-testabdeckung`.
- **Risiken aus §6:** Beide entfallen, siehe §6.
- **Drei Paarungen** (Slice ohne Welle, hier geprüft): Anker — der Zielort des Steering-Loop-Eintrags trägt
  `· seit slice-320`; Folge-Slice — `slice-327` liegt als Datei in `open/`; Register — jede genannte
  `BEO-ALL/<slug>` ist ein Verzeichnis mit nicht leerem `evidence/`. Alle drei grün.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Der Slice berührt allein Build, Gate-Kette und Spezifikation; das Repo
führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten.

Alle berührten Sub-Areas GF.

# Slice slice-576: Selbsttests der Prüfskripte als Fixture-Sätze stempeln

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle — die Closure-Bedingung ist die DoD.

**Bezug:**
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 1, 2 c), 3, 4 b), 7 und 8 ·
[ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) (Probe von `stempel.sh`) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) (Messdatei beim Stempel) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a) und Nr. 4 ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Vorgang beim Selbsttest der
Abdeckung) · [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** `SPEC-513` (§7, Tabellenzeile und Anm. 6 Nr. 1, 3, 6, 9 und 10) · `SPEC-294` Anm. 3 ·
`SPEC-542` Anm. 10 Nr. 10 (Proben) und Nr. 7 (Auslöser der E2E, gelesen) · `SPEC-283` Nr. 4 (gelesen).

**Verantwortlich:** Claude (Implementer), Zweig slice-576.

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make gates` übernimmt die drei Selbsttests der Prüfskripte — `e2e-report-selbsttest`, `stempel-probe` und
`integration-probe` — bei unverändertem Eingang aus einem Stempel und fährt sie bei geändertem Eingang und als
Stichprobe. Auftrag des Operators vom 2026-12-22.

**Anlass.** `make gates` auf `main` (`3ed157878`, Merge mit Dokumentänderungen und drei Messdateien) dauerte knapp
9 Minuten, obwohl der Lauf 47 von 49 stempelbaren Einheiten übernahm. Aus Dateizeiten geschätzt, nicht gemessen:
`umzugsbilanz`, `e2e-report-selbsttest` und `stempel-check` zusammen rund 4 Minuten; die beiden Proben,
`process-proof-check`, `contract-test` und `coverage-check` zusammen rund 3 Minuten. Welchen Anteil die drei
Selbsttests haben, ist offen; darum steht die Messung je Target vor dem Umbau. Vorabhinweis aus dem Review vom
2026-12-22, je ein Lauf in einer Wegwerfkopie: `e2e-report-selbsttest` 230 s, `stempel-probe` 26 s;
`integration-probe` ist nicht gemessen. Die Messung nach §2 ersetzt er nicht.

**Vorgabe des Operators vom 2026-12-22:** Auch `stempel-probe` bekommt einen Stempel. Das Ob ist entschieden; das Wie
steht in §3, Antwort 3: Vor der Übernahme läuft in jedem `make stempel-probe` eine kurze Kernprobe des Vergleichs.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Parallelisierung der Gates — anderer Vorgang: Er ändert Ordnungskanten und Speicherbedarf, nicht die Einheiten.
- `process-proof-check`, `solid-check` und `umzugsbilanz` — sie prüfen den Projektbestand selbst, nicht ihr Skript an
  gestellten Fällen; [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c) deckt sie nicht. Die
  Beispiele von `solid-check` und `umzugsbilanz` sind schon gestempelt.
- `contract-test` und `coverage-check` — sie fahren keinen Test, sondern werten die Ablagen des letzten `make test` aus.
- `stempel-check` — er prüft bei jedem Lauf die Stempel, auf die sich die Übernahme stützt.
- Die Laufzeitschwelle von `make gates` — sie gehört
  [slice-487](../open/slice-487-laufzeitschwelle-von-make-gates-entscheiden.md). Dieser Slice liefert Messwerte, keine
  Schwelle;
  [slice-487](../open/slice-487-laufzeitschwelle-von-make-gates-entscheiden.md) schließt die Beschleunigung aus und
  ist keine Vorbedingung dieses Slice.
- Weniger Fälle oder Mutationen in den Selbsttests — das wäre eine Senkung des Prüfumfangs (`AGENTS.md` §3.6).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] **Messung.** Die Laufzeit jedes Targets von `make gates` und die Gesamtzeit sind auf demselben Rechner vor und
      nach dem Umbau gemessen, je Seite drei Läufe mit gültigen Stempeln, `make -j1` und dokumentierter Fremdlast
      (Verfahren in §3). `stempel-probe` und `integration-probe` stehen getrennt. §7 nennt je Selbsttest die Zeit
      gefahren und übernommen, die Zeit der ungestempelten Teile (Kernprobe, Listenabgleich) und die Ersparnis im
      Vollgate; der Messbericht liegt nach [`belege/README.md`](../../adr/belege/README.md) unter `belege/0070/`. Die
      Messung „vorher“ ist abgelegt, bevor ein Skript geändert wird.
- [x] **Bindung.** Die Sätze `fixtures-e2e-report-selbsttest`, `fixtures-stempel-probe` und
      `fixtures-integration-probe` sind mit den Eingängen nach `SPEC-513` Anm. 6 Nr. 3 in `tools/repo/stempel.sh`
      registriert, laufen in `make gates` nach `test` und vor `stempel-check` und haben je einen Stempel aus einem
      beobachteten `PASS`. Kernprobe und Listenabgleich laufen ungestempelt vor ihrem Satz. Kopfkommentare,
      Sensorzeilen und Sensor-Beschreibungen, die heute „nie übernommen“ sagen, sind nachgezogen.
- [x] **Gegenproben.** Jede Zelle der Matrix unten hat für jeden der drei Sätze einen Fall mit beobachtetem Ausgang;
      Zeile 12 gilt für `repo.mk`, Zeile 8, 9 und 11 gelten für `stempel-probe`, Zeile 10 für `e2e-report-selbsttest`.
      Die Satztabelle ordnet jedem Satz von `SPEC-513` Anm. 6 Nr. 1 bis 10, der Fixture-Sätze betrifft, Zelle mit Fall,
      Probe mit Träger oder Ausnahme mit Grund zu.

| Nr. | Stand | Erwarteter Ausgang |
|---|---|---|
| 1 | Eingang gleich, Stempel gültig, nicht in der Stichprobe | `uebernommen PASS` mit Kennung und Hash, das Skript läuft nicht |
| 2 | je Eingang aus §3 einzeln geändert | anderer Hash, das Skript läuft |
| 3 | fremde Datei geändert (Projektquelle, `docs/`, Skript eines anderen Satzes; bei `fixtures-e2e-report-selbsttest` auch `repo.mk` und `referenzanwendung/build.gradle.kts`) | gleicher Hash, Übernahme |
| 4 | Stichprobe zieht den Satz, über `STICHPROBE` und über die Rotation | das Skript läuft trotz gültigem Stempel |
| 5 | Stichprobe rot (Exit 1 und Exit 2 des Skripts) | Exit 1, Stempel gelöscht, Einheit gemeldet |
| 6 | geänderter Eingang, Skript mit Exit 1 | Exit 1, kein Stempel |
| 7 | geänderter Eingang, Skript mit Exit 2 | Exit 2, kein Stempel |
| 8 | defekter Mechanismus: a) Hash ohne die Prüfsummen der Dateien, auch bei ausgeschalteter Selbstprobe; b) `tools/repo/stempel.sh` fehlt in der Eingangsliste von `fixtures-stempel-probe` | Kernprobe Exit 1 vor der Übernahme, kein Satz läuft, kein Stempel ändert sich |
| 9 | defekter Mechanismus: `satz` übernimmt jeden vorhandenen Stempel ohne Vergleich des Hashes | wie Zeile 8 |
| 10 | `laeufe.tsv` nennt ein Target, das in `repo.mk` fehlt, oder einen Task, der in `referenzanwendung/build.gradle.kts` fehlt | Listenabgleich Exit 1; er liest keinen Stempel |
| 11 | defekter Mechanismus: rotes Ergebnis des Laufskripts wird grün, je Mutation nach `SPEC-513` Anm. 6 Nr. 10: Exit 1 gilt als `PASS`; Exit verworfen; `FAIL` endet mit 0; `ERROR` endet mit 0; fremder Exit gilt als `PASS`; alter Stempel bleibt; rote Stichprobe endet mit 0 | wie Zeile 8 |
| 12 | Rezeptzeile der Kernprobe oder des Listenabgleichs in `repo.mk` fehlt, ohne diesen Aufruf oder in anderer Folge | `make docs-check-host` rot (`pinsync-no-match` oder `pinsync-mismatch`); Probe einmalig in einer Wegwerfkopie, Beleg in §7 |

- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Pflichtläufe am Stand für `main`: `make integration-test`, soweit `make stempel-check` eine Integrations- oder
      Generator-Einheit ohne gültigen Stempel nennt ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr.
      4 a)), und jedes E2E-Target nach `SPEC-542` Anm. 10 Nr. 7
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)); Exit und Commit in §7.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/belege/0070/` | neu | Messung vorher und nachher mit Skript und Protokoll |
| `spec/specification.md` | mit den Antworten geändert (Architect) | `SPEC-513` Tabellenzeile, Anm. 6 Nr. 1, 3, 9 und 10, Historie; `SPEC-542` Anm. 10 Nr. 10. Der Bau folgt ihr |
| `tools/repo/stempel.sh` | update | drei Einträge je in `SATZ_LAUF` und `SATZ_EINGANG`; dazu `gradle.properties` in `SATZ_EINGANG` von `fixtures-solid-check`; Vergleich und Wahl bleiben |
| `tools/repo/stempel-kernprobe.sh` | neu | Kernprobe nach Antwort 3, ohne Argument: Sie prüft `tools/repo/stempel.sh` ihres Baums; die Mutanten legt `stempel-probe.sh` in gestellte Bäume und ruft dort die Rezeptzeile |
| `tools/repo/stempel-probe.sh` | update | Kopf; Fälle der Zeilen 1 bis 7 an gestellten Sätzen, 8, 9 und 11 über die Kernprobe mit Mutanten; 2a und 3a, dafür auch `fixtures-solid-check` und `fixtures-coverage-check` |
| `tools/repo/integration-probe.sh` | update | Kopf „nie uebernommen“ |
| `tools/repo/solid-fixtures.sh` | update | `gradle.properties` in der Dateiliste der Grenzprobe, deren Wurzel die Dateien trägt, die `solid-check` liest |
| `harness/sensors/solid-check.md` | update | Eingänge des Satzes um `gradle.properties` und `tools/repo/bind-worktree-tools.sh` ergänzen |
| `tools/repo/e2e-report-selbsttest.sh` | update | Kopf „kein Stempel“; Aufruf `liste` fährt allein den Listenabgleich am Klon, der Aufruf ohne Argument alles Übrige und als Träger der Zeile 10 dieselbe Funktion an gestellten Bäumen (vollständig Exit 0, Target fehlt, Task fehlt je Exit 1, Datei fehlt oder nicht lesbar je Exit 2) |
| `repo.mk` | update | `e2e-report-selbsttest` und `stempel-probe` mit den Rezeptzeilen nach `SPEC-513` Anm. 6 Nr. 10, danach in `stempel-probe` der Satz `fixtures-integration-probe`. Ordnungskanten wie bei `spec-abdeckung-selbsttest`: nach `test`, wenn der Aufruf `test` einbezieht, vor `stempel-check`; ein Einzelaufruf fährt `make test` nicht. `CACHE_QUELL_CHECKS` bleibt gültig |
| `harness/README.md` §Sensors, `harness/sensors/e2e-report.md`, `harness/sensors/integration-test.md`, `docs/developer/bauen-und-testen.md` | update | Übernahme, Stichprobe, Grenze; heute „nie übernommen“ |
| `stempel/` | vom Lauf erzeugt | neue Sätze; dazu alle übrigen Einheiten, weil `repo.mk` und `tools/repo/stempel.sh` ihr Eingang sind |
| `.d-check.yml` | update | zwei Pins im Block `pinsync`: Quelle Spezifikation und Quelle `repo.mk`, je Rezeptzeile nach `SPEC-513` Anm. 6 Nr. 10; im selben Commit wie `repo.mk` |

### Eingänge am Quelltext (Stand `8315b7a00`)

`tools/repo/stempel.sh` (Hash-Funktion samt Eingangsliste) ist nach
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 c) Eingang jedes Satzes.

| Selbsttest | Gelesene Dateien des Repos | Außerhalb der Dateien |
|---|---|---|
| `e2e-report-selbsttest` | `tools/repo/e2e-report-selbsttest.sh`, `tools/repo/e2e-report.sh`, `tools/repo/e2e-lauf.sh`, `tools/repo/e2e-report/beispiele.sh`, `tools/harness/working-tree-hash.sh`; allein der Listenabgleich, kein Eingang (Antwort 2): `tools/repo/e2e-report/laeufe.tsv`, `repo.mk`, `referenzanwendung/build.gradle.kts` | git ohne Konfiguration des Rechners, gestellte Repositorys; kein git-Zustand des Klons |
| `stempel-probe` | `tools/repo/stempel-probe.sh`, `tools/repo/stempel-kernprobe.sh` (neu, Antwort 3), `tools/repo/stempel.sh`, `tools/repo/gradle.sh` (endet im gestellten Baum an der Vorprüfung) | git ohne Konfiguration des Rechners, gestellte Repositorys |
| `integration-probe` | `tools/repo/integration-probe.sh`, `tools/repo/stempel.sh`, `tools/repo/integration-test.sh`, `tools/repo/gradle.sh`, `tools/repo/tool-pins.txt`, `gradlew`, `gradle.properties` der Wurzel, `gradle/wrapper/`, `gradle/jvm-targets.properties`, `gradle/libs.versions.toml`, `gradle/verification-metadata.xml`, `build-logic/` | echter Gradle-Lauf (`gradle.sh gestellt`) mit JDK aus `.harness/state/tools` und Ablage `.cache-gradle/`, ohne Netz |

1. **`e2e-report-selbsttest` prüft nicht nur Skripte.** Ein Schritt hält jedes Target aus `laeufe.tsv` gegen `repo.mk`
   und jeden Task gegen `referenzanwendung/build.gradle.kts`, also eine Build-Datei eines Projekts. Alles Übrige liest
   allein Prüfer und gestellte Läufe. Den Schritt regelt Antwort 2.
2. **`integration-probe` prüft auch `build-logic/`.** Die Stufengrenze des Klassenpfads läuft in einem gestellten
   Gradle-Build mit einer Kopie von `build-logic/`. Das ist der Prüfer dieses Falls und kein Projektquelltext;
   `fixtures-coverage-check` hat `build-logic/` ebenso als Eingang, `fixtures-solid-check` fährt ebenso Gradle.
3. **Ein Target, zwei Skripte.** `make stempel-probe` ruft beide Proben; `stempel.sh satz` kennt je Kennung ein Skript.
   Es bleiben zwei Kennungen unter demselben Target (Antwort 4), damit eine Änderung an `build-logic/` die 322 Fälle
   von `stempel-probe` nicht fahren lässt.

### Fragen an den Architect (vor dem Code)

Beantwortet vom Architect am 2026-12-22; Begründung und Belege unter der Tabelle.

| Nr. | Frage | Fundstellen | Antwort |
|---|---|---|---|
| 1 | Genügt [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md), oder braucht es eine Folge-ADR? Und deckt sie die Übernahme als Lockerung nach `AGENTS.md` §3.6 auch für diese drei Sätze? | Dafür: Nr. 2 c) nimmt „den Fixture-Satz jedes weiteren Gates, dessen Lauf allein seinen Prüfer und seine Fixtures liest“ ohne eigene ADR auf, mit Eintrag in der Spezifikation (`SPEC-513` Anm. 6 Nr. 1 ebenso); Nr. 1 nennt die Übernahme eine Lockerung und sich selbst die verlangte ADR; Nr. 3 führt keinen der drei Selbsttests; [slice-464](../done/wave-011-testabdeckung/slice-464-spec-abdeckungs-selbsttest-als-fixture-satz-stempeln.md) ging diesen Weg ohne Folge-ADR. Dagegen: [slice-464](../done/wave-011-testabdeckung/slice-464-spec-abdeckungs-selbsttest-als-fixture-satz-stempeln.md) stützte sich auf einen eigenen Trigger in [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und nannte den Stempel für `e2e-report-selbsttest` einen „eigenen Entscheidungsgegenstand“; [ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) und [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) führen `make stempel-probe` in ihrer Fitness Function als Lauf in `make gates`; den Fall, dass der Mechanismus seine eigene Probe übernimmt, behandelt keine ADR. | Ja, sie genügt; keine Folge-ADR. Nr. 2 c) deckt die drei Sätze, Nr. 1 ist die nach §3.6 verlangte ADR. |
| 2 | Wie geht der Abgleich von `laeufe.tsv` mit `repo.mk` und `referenzanwendung/build.gradle.kts`? | [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 b): Build-Dateien der Projekte sind kein Eingang eines Fixture-Satzes. Wege: der Abgleich läuft ungestempelt in jedem `make gates` und der Rest ist der Satz; oder beide Dateien werden Eingang, dann fährt der Satz bei jeder Änderung an ihnen und die Regel braucht eine Ausnahme. | Der Abgleich läuft ungestempelt in jedem Lauf vor dem Satz; `repo.mk`, die Build-Datei und `laeufe.tsv` sind kein Eingang (`SPEC-513` Anm. 6 Nr. 3). |
| 3 | Wie bleibt die Probe des Mechanismus wirksam, wenn der Mechanismus über ihren Lauf entscheidet? | Zwingend: Jede Änderung an `tools/repo/stempel.sh`, an der Probe und an allem, was sie liest, lässt sie fahren; die Stichprobe zieht sie regelmäßig; ein defekter Mechanismus übernimmt sie nicht (Matrix Zeile 8 und 9). `stempel.sh` als Eingang deckt Zeile 9 nicht: Vergleicht der Defekt den Hash nicht mehr, übernimmt `satz` trotz geändertem Eingang. Die Selbstprobe hält nur die Hash-Funktion. Zu entscheiden ist, wer den Vergleich unabhängig von `satz` hält, etwa ein kleiner eigener Vergleich vor der Übernahme oder ein Kern der Probe, der immer fährt. | Eine Kernprobe in eigenem Skript, ungestempelt in jedem Lauf vor der Übernahme; sie hält Vergleich und roten Ausgang (`SPEC-513` Anm. 6 Nr. 10). |
| 4 | Darf `integration-probe` als Satz mit echtem Gradle-Lauf gelten, und bleiben es zwei Kennungen (Punkt 3 oben)? | `SPEC-513` Anm. 6 Nr. 1 schließt Tests mit Testumgebung aus; Gradle ohne Netz ist keine. Der Zustand von `.cache-gradle/` und der JDKs liegt außerhalb des Hashes (Nr. 9, Grenze), wie bei `fixtures-solid-check`. | Ja; Eingänge wie in der Tabelle oben samt `build-logic/`, Wrapper und Pins (`SPEC-513` Anm. 6 Nr. 3). Zwei Kennungen unter `make stempel-probe` (Nr. 1). |

**Zu 1.** [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c) nimmt den Fixture-Satz „jedes
weiteren Gates“ auf, „dessen Lauf allein seinen Prüfer und seine Fixtures liest“, mit Eintrag in der Spezifikation und
„ohne eigene ADR“. Jeder der drei erfüllt das, `e2e-report-selbsttest` ohne den Listenabgleich. Keiner steht in Nr. 3.
Die Lockerung nach `AGENTS.md` §3.6 ist die Übernahme; Nr. 1 entscheidet sie für jede Einheit nach Nr. 2. Die
Gegengründe tragen nicht:

- [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) brauchte einen eigenen Trigger,
  weil ihre Nr. 4 „ohne Stempel“ festlegt. Für die drei Selbsttests legt das keine ADR fest.
- [ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) und
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) nennen `make stempel-probe` als Target in ihrer Fitness
  Function, [ADR-0115](../../adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) ebenso
  `make e2e-report-selbsttest`. Target, Fälle und Platz in `make gates` bleiben; ein übernommenes Ergebnis ist `PASS`
  mit Herkunft (Nr. 1).
- Die Kernprobe lockert nichts und bringt keine neue Fehlerklasse: Sie hält einen Teil dessen, was `stempel-probe`
  prüft, in jedem Lauf. Ihre Festlegung steht in der Spezifikation.

**Zu 2.** Der Abgleich ist eine Prüfung des Bestands, kein Beispiel, und besteht aus zwei `grep` je Zeile einer kurzen
Liste. Wären beide Dateien Eingang, führe der ganze Satz bei jeder Änderung an `repo.mk`, und die Build-Datei
widerspräche [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 b). `laeufe.tsv` liest nur der
Abgleich; die Beispiele stellen ihre eigene. Seine Gegenproben (Zeile 10) liegen im Satz selbst; so bleibt
`e2e-report-selbsttest.sh` außerhalb der Eingänge von `fixtures-stempel-probe`.

**Zu 3.** Die Selbstprobe in `make stempel-check` und vor jedem `satz` hält allein die Hash-Funktion an einem festen
Baum. Eingangslisten, den Vergleich in `satz`, die Wahl des Skripts und die Wertung seines Exits hält sie nicht, und
sie steht in `stempel.sh` selbst. Das Ergebnis der vollen Probe erreicht `make` künftig allein über `satz`, also über
den Prüfling. Die Kernprobe hält darum beide Enden dieses Wegs an einer Kopie von `stempel.sh` mit dem echten Satz
`fixtures-stempel-probe`:

- **Vergleich:** Jede Änderung an `stempel.sh` lässt die volle Probe fahren.
- **Roter Ausgang:** Endet sie rot, endet `satz` rot, und es bleibt kein Stempel, auch kein alter.

Erst mit beiden trägt die volle Probe das Übrige: den Vergleich in `plan`, den Entzug und die Zeilen 1 bis 7 der
Matrix. Die Kernprobe selbst ruft `make` direkt. Ein zweiter Vergleich neben `satz` entfällt; er brauchte eine zweite
Hash-Funktion.

Erprobt am 2026-12-22 mit einem Entwurf außerhalb des Repos an `stempel.sh` vom Stand `b7c38f91f`, ergänzt um den
Eintrag des Satzes: elf Fälle, intakt Exit 0, ein Lauf 2,6 s unter Fremdlast. Rot wurden alle 15 Mutationen: die zehn
aus `SPEC-513` Anm. 6 Nr. 10, dazu ein Satz, der nie übernimmt, ein falsches Laufskript, eine übergangene Stichprobe,
ein übergangenes fehlendes Laufskript und `ERROR` mit Exit 1.

Die Rezeptzeilen in `repo.mk`, die Kernprobe und Listenabgleich vor ihrem Satz rufen, hält das vorhandene Modul
`pinsync` in `make docs-check` gegen die Spezifikation: Fehlt eine Zeile, weicht sie ab oder steht sie doppelt, ist der
Lauf rot. Der Pin hält die Zeile, nicht das Target: Stünde sie unter einem anderen Target von `repo.mk`, bliebe er
grün; das hält das Review. Akzeptierte Negative: Wer eine Prüfung und ihren Gegenhalt im selben Commit unwirksam macht
(Kernprobe und Mechanismus, Rezeptzeile und Pin), wird vom Lauf nicht gefunden; das hält das Review. Ein Defekt, der
nur außerhalb des gestellten Baums wirkt, und eine neu gelesene Datei außerhalb der Eingangsliste bleiben bis zur
Stichprobe.

**Zu 4.** Gradle ohne Netz und Docker ist keine Testumgebung im Sinn von `SPEC-513` Anm. 6 Nr. 1;
`fixtures-solid-check` fährt es ebenso, und `fixtures-coverage-check` hat `build-logic/` als Eingang. Die JDKs stehen
über ihre Pins im Hash; den Zustand der abgelegten JDKs und von `.cache-gradle/` nennt Nr. 9 als Grenze. Ein eigenes
Target `integration-probe` entfällt, weil `SPEC-542` und [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
die Fälle unter `make stempel-probe` nennen.

### Geschlossene Mengen der Spezifikation gegen den Bestand

| Stelle | Ausgang |
|---|---|
| `SPEC-513` Anm. 6 Nr. 1, Aufzählung der Sätze | drei Sätze ergänzt; „je Gate ein“ um die zwei Sätze von `make stempel-probe` ergänzt |
| `SPEC-513` Anm. 6 Nr. 1, „Nie gestempelt sind“ | Listenabgleich und Kernprobe ergänzt |
| `SPEC-513`, Tabellenzeile | zwei Targets ergänzt, dazu das bisher fehlende `make spec-abdeckung-selbsttest` |
| `SPEC-513` Anm. 6 Nr. 3, Eingänge je Satz | drei Listen ergänzt, gegen jeden Zugriff der Skripte auf die Wurzel gelesen |
| `SPEC-513` Anm. 6 Nr. 6 bis 8, `SPEC-542` Anm. 10 Nr. 4 | unverändert: Sie gelten für jeden Fixture-Satz |
| `SPEC-513` Anm. 6 Nr. 10, roter Ausgang | Fälle der Kernprobe: 1, 2, Signal, fehlendes Skript, Stichprobe mit Exit 1. Den Zweig „Stichprobe mit Exit 2“ hält nicht sie, sondern Zeile 5 der Matrix in `stempel-probe.sh`; deren Rot erreicht `make` über den gehaltenen Weg „Exit 1 nach geändertem Eingang“. Der Zweig „nicht stempelbar“ teilt die letzte Wertung und schreibt keinen Stempel |
| `SPEC-294` Anm. 3, Aufzählung der Pins | zwei Rezeptzeilen ergänzt |
| `SPEC-542` Anm. 10 Nr. 10 | nennt den Satz, der ihre Läufe trägt |
| `SPEC-532` Anm. 7 Nr. 5 (Selbstprobe der Ports), `make contract-test-probe`, `make pre-push-probe` | kein Satz: Die erste läuft in Millisekunden bei jedem Aufruf, die zwei anderen stehen nicht in `make gates` |

### Satztabelle zu `SPEC-513` Anm. 6

Zelle ist die Zeile der Matrix in §2 oder eine der Zellen 2a, 3a und 10a unter der Tabelle; ihre Fälle fährt für jeden
der drei Sätze die Funktion `zellen` in `tools/repo/stempel-probe.sh`, sofern kein anderer Träger steht.

| Nr. | Aussage zu Fixture-Sätzen | Träger |
|---|---|---|
| 1 | Die drei Selbsttests sind Einheiten mit je eigener Kennung | Zeile 1; Aufruf der drei Kennungen in `repo.mk` |
| 1 | Listenabgleich und Kernprobe sind nie gestempelt | Zeile 8 bis 11: Beide laufen vor `satz`; Zeile 12 hält die Folge |
| 2 | Vier Zeilen, geschrieben allein nach `PASS`; ein fremder Hash lässt fahren | Zeile 2, 6 und 7; die Form prüft `make stempel-check` am Stempel |
| 2 | Bericht der Testkit-Einheit und Messdatei | Ausnahme: gelten nur für Test-Tasks |
| 3 | Eingänge je Satz, Projektquellen und Build-Dateien der Projekte nicht | Zeile 2 je Eingang, Zeile 3 je fremder Datei; die Liste steht in der Probe selbst |
| 3 | Listenabgleich in jedem Lauf, seine Gegenproben im Satz | Zeile 10 und Zelle 10a, `liste_fall` und `liste_datei_fall` in `tools/repo/e2e-report-selbsttest.sh` |
| 3 | Fixture-Satz mit Gradle: der Start von `gradlew` ist Eingang, auch bei `fixtures-solid-check` | Zellen 2a und 3a |
| 4 | Hash-Funktion, Selbstprobe, „nicht stempelbar“ | vorhandene Selbstprobe von `stempel.sh` vor jedem `satz`; Zeile 8 a). Ausnahme: kein Fall je Satz für „nicht stempelbar“, die Funktion ist für alle Einheiten dieselbe |
| 5 | Rahmen der Test-Läufe und Beleggruppen | Ausnahme: gilt nur für `make test`; `gradle.sh` prüft `integration-probe.sh` |
| 6 | Übernahme, Stichprobe über Rotation und `STICHPROBE`, Entwertung bei Rot | Zeile 1, 4 und 5 |
| 7 | Übernommen ist `PASS` mit Kennung und Hash | Zeile 1, Vergleich der Ausgabezeile |
| 8 | `make stempel-check` nimmt die Stempel nach den Targets der Sätze an | Ordnungskante in `repo.mk`; Beleg ist der Lauf von `make gates` |
| 9 | Grenze | Ausnahme: benennt, was kein Lauf hält; §6 |
| 10 | Kernprobe: Übernahme und roter Ausgang | `tools/repo/stempel-kernprobe.sh`, elf Fälle |
| 10 | Zehn Mutationen machen sie rot | Zeile 8, 9 und 11, `KERN_MUTATIONEN`; „ohne Prüfsummen“ mit und ohne ausgeschaltete Selbstprobe |
| 10 | Verdrahtung beider Rezeptzeilen | Zeile 12, `pinsync` in `make docs-check` |

### Zellen zum Start von Gradle (nach dem Code-Review, Befund F-1)

Der Wrapper übernimmt `systemProp.*` aus der `gradle.properties` neben `gradlew`. Die Festlegung steht in `SPEC-513`
Anm. 6 Nr. 3, „Fixture-Satz mit Gradle“. Die Zellen ergänzen die Matrix in §2:

| Nr. | Stand | Erwarteter Ausgang |
|---|---|---|
| 2a | Sätze `fixtures-solid-check` und `fixtures-integration-probe`: je Eingang des Gradle-Starts einzeln geändert (`gradle.properties` der Wurzel, `tools/repo/gradle.sh`, `gradlew`, `gradle/wrapper/`, `gradle/jvm-targets.properties`, `tools/repo/tool-pins.txt`) | anderer Hash, das Skript läuft |
| 3a | dieselben zwei Sätze: `settings.gradle.kts` oder `build.gradle.kts` der Wurzel geändert; `fixtures-coverage-check`: `gradle.properties` der Wurzel geändert | gleicher Hash, Übernahme |

Rote Mutationen an einer Kopie von `tools/repo/stempel.sh`: `gradle.properties` fehlt in `SATZ_EINGANG` von
`fixtures-solid-check` und, einzeln, von `fixtures-integration-probe` (2a); `settings.gradle.kts` steht zusätzlich bei
`fixtures-solid-check`, `gradle.properties` zusätzlich bei `fixtures-coverage-check` (3a).

### Zelle zur fehlenden Datei im Listenabgleich (nach der Verifikation, Befund V-2)

`SPEC-513` Anm. 6 Nr. 3 legt Exit 2 fest, wenn eine der drei Dateien fehlt oder nicht lesbar ist. Die Zelle ergänzt
Zeile 10 der Matrix in §2:

| Nr. | Stand | Erwarteter Ausgang |
|---|---|---|
| 10a | gestellter Baum ohne `tools/repo/e2e-report/laeufe.tsv`, ohne `repo.mk` oder ohne `referenzanwendung/build.gradle.kts`, je einzeln; ebenso je Datei vorhanden, aber nicht lesbar | Listenabgleich Exit 2 mit `e2e-report-selbsttest: <Datei> fehlt` |

Rote Mutationen an einer Kopie von `tools/repo/e2e-report-selbsttest.sh`, in `listenabgleich`: `return 2` wird
`return 1`; je eine der drei Dateien fehlt in der Schleife; `-r` wird `-e`.

### Reihenfolge der Läufe an der Closure

`tools/repo/stempel.sh` und `repo.mk` sind Eingang der Integrations- und Generator-Einheiten; ihre Stempel passen auf
diesem Zweig nicht. Bis zu den Pflichtläufen nennt `docs/developer/spec-abdeckung.md` sie aus dem Stand davor als
`Einheit PASS` (Befund F-2). An der Closure laufen darum in dieser Folge: `make integration-test`, dann erneut
`make spec-abdeckung`; die Stempel und die neu erzeugte Matrix werden vor dem Merge committet.

### Messverfahren

Je Lauf `make -j1 --trace gates`, jede Ausgabezeile mit Zeitstempel in eine Datei; die Dauer eines Targets ist der
Abstand zwischen seiner Rezeptzeile und der des nächsten. Kernprobe und Listenabgleich stehen mit ihrem Satz in einer
Rezeptzeile; sie trennt der Zeitstempel ihrer Schlusszeile. „Vorher“ und „nachher“ laufen auf einem Stand, der sich
allein um diesen Slice unterscheidet, mit gültigen Stempeln und derselben Wahl über `STICHPROBE` aus zwei
Test-Einheiten; sonst trägt die Rotation den Unterschied. Die Gesamtzeit der Rotation folgt gesondert aus der Zahl der
Sätze: Eine gezogene Probe kostet in diesem Lauf ihre volle Zeit.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die vier Antworten in §3 und die Änderung der Spezifikation sind unabhängig geprüft
und liegen auf `main`. Kein Slice in `in-progress/` nennt in seiner
Datei-Tabelle `tools/repo/stempel.sh`, `repo.mk`, `tools/repo/gradle.sh` oder `build-logic/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Der Weg nach Antwort 3 verlangt in `stempel.sh` mehr als die Einträge der Sätze; dann geht
  `stempel-probe` in einen eigenen Slice. Beleg in §7.
- `in-progress` → `open`: Ein Selbsttest liest einen weiteren Eingang, den die Antworten nicht decken, oder die Messung
  „vorher“ zeigt für die drei Selbsttests zusammen weniger als 30 s je Lauf; dann entscheidet der Operator, ob der
  Umbau sich lohnt. Festgehalten im Messbericht unter `docs/plan/adr/belege/`.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die drei Sätze laufen auf dem Stand für `main` in `make gates` über ihren Stempel, `make stempel-check` nimmt ihn an,
und der Messbericht zeigt vorher und nachher. Review und Verifikation sind abgeschlossen, §7 trägt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein nicht erfasster Eingang hält ein altes `PASS`, bis die Stichprobe den Satz trifft; mit drei Sätzen mehr trifft sie
  jeden seltener (`BEO-ALL/eingangsmenge-eines-werkzeugs-ungeprueft`, nahe).
  **Ausgang:** weiter offen, `BEO-ALL/eingang-eines-stempels-fehlt`. Ein Fall trat ein (`gradle.properties`, F-1) und
  ist mit Festlegung und Zellen 2a und 3a geschlossen.
- Die Probe des Mechanismus wird durch den Mechanismus stumm; dagegen steht die Kernprobe (Antwort 3).
  **Ausgang:** entfallen; die Kernprobe läuft ungestempelt vor jeder Übernahme und wird unter jeder Mutation nach
  `SPEC-513` Anm. 6 Nr. 10 rot. Was allein das Review hält, nennt §3 zu Antwort 3.
- Die Änderung an `repo.mk` und `tools/repo/stempel.sh` entwertet jeden Stempel. Ein Zweig, der parallel Stempel
  schreibt, fährt nach dem Merge alles neu (`BEO-ALL/merge-nach-main-behaelt-veralteten-integrationsstempel`).
  **Ausgang:** weiter offen, in dieser Beobachtung; slice-315 läuft parallel und fährt nach dem Merge alles neu.
- Fremdlast verzerrt die Messung (`BEO-ALL/messung-unter-fremdlast`).
  **Ausgang:** eingetreten, ohne Folge-Slice: In sechs der sieben gewerteten Läufe lief zeitweise ein fremdes `make`.
  Der langsamste Lauf nachher (169,9 s) liegt weit unter dem schnellsten vorher (425,0 s); mehr sagt der Messbericht
  nicht zu.
- `solid-fixtures` kopiert den Gradle-Cache nach `stempel-probe`; wird die Probe übernommen, fehlt ein Lauf, der ihn
  füllt. Zu belegen an einem frischen Klon nach `make build-fetch`.
  **Ausgang:** entfallen; im frischen Klon auf `0ba492ff3` endeten `make build-fetch` und direkt danach
  `make solid-fixtures` ohne gültigen Stempel mit Exit 0, der Satz lief.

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

- **Was hat funktioniert:** Die drei Selbsttests laufen als Fixture-Sätze. Gemessen am 2026-12-22, je Seite drei Läufe
  mit fester Stichprobe, alle Exit 0; Sekunden, Verfahren und Fremdlast im
  [Messbericht](../../adr/belege/0070/messbericht-selbsttest-stempel.md):

| Teil | Vorher (`318edcf80`), Median | Gefahren (`0ba492ff3`), ein Lauf | Übernommen (`0ba492ff3`), Median |
|---|---:|---:|---:|
| `fixtures-e2e-report-selbsttest` | 234,4 | 239,2 | 0,2 |
| `fixtures-stempel-probe` | 26,3 | 38,1 | 0,3 |
| `fixtures-integration-probe` | 43,6 | 45,4 | 0,3 |
| Kernprobe, in jedem Lauf | — | 2,7 | 2,8 |
| Listenabgleich, in jedem Lauf | im Selbsttest | 0,01 | 0,01 |
| `make gates` | 446,4 | — | 148,2 |

  Die Ersparnis im Vollgate ist 298,2 s im Median. Sie entfällt, wenn sich ein Eingang aller Einheiten ändert, und
  sinkt um die Zeit des Satzes, den die Rotation zieht. Fälle, die nach der Messung dazukamen (Zellen 2a, 3a und 10a),
  stehen nicht in der Spalte „Gefahren“.
- **Zeile 12 der Matrix**, einmalig in einer Wegwerfkopie mit den Dateien aus `fa4cfc4db`: Unverändert endet der
  Doku-Check mit Exit 0. Je Rezeptzeile endet er mit Exit 1, wenn sie fehlt, ohne den ersten Aufruf steht oder die
  Folge wechselt (`pinsync-no-match`), und bei `;` statt `&&` (`pinsync-mismatch`). Code-Review und Verifikation haben
  das mit eigenen Mutationen bestätigt.
- **Zelle 10a:** fünf Mutationen von `listenabgleich`, je Exit 1 an genau den erwarteten Dateien.
- **Läufe an der Closure**, Commit und Exit an den Protokollen gelesen; `main` (`42dc79d51`) ist in `33517bfc9`
  enthalten:

| Lauf | Commit | Ergebnis |
|---|---|---|
| `make integration-test` | `33517bfc9` | Exit 0, fünf Einheiten gelaufen, `PASS`; Stempel in `c23b41a4a` |
| `make gates` | `c23b41a4a` | Exit 0, 49 von 52 übernommen; `fixtures-e2e-report-selbsttest` gelaufen, Stempel in `3fccfcbd0` |
| `make spec-abdeckung` | `3fccfcbd0` | Exit 0, Matrix unverändert, 0 Befunde |
| `make e2e-embedded` | `3fccfcbd0` | Exit 0 |
| `make keycloak-e2e-embedded` | `3fccfcbd0` | Exit 0 |
| `make gates` | `3fccfcbd0` | Exit 0, 50 von 52 übernommen, darunter die drei Sätze; `make stempel-check` nennt keine Einheit |

- **Was ging anders als geplant:** Der Bau hatte einen Eingang übersehen (Code-Review F-1): Der Gradle-Wrapper liest die
  `gradle.properties` neben `gradlew`. Dieselbe Lücke hatte der schon gestempelte Satz `fixtures-solid-check`; beide
  sind geschlossen. Die Verifikation fand zwei Regeln, die nur im Skript standen (V-1, V-2); sie stehen jetzt in der
  Spezifikation, V-2 mit Zelle 10a. Eine Rückführung nach §4 trat nicht ein.
- **Review und Verifikation:** [Code-Review](../../../reviews/2026-12-22-slice-576-code-review.md),
  [Nachschau](../../../reviews/2026-12-22-slice-576-code-nachschau.md) und
  [Verifikation](../../../reviews/2026-12-22-slice-576-verifikation.md). Danach entstanden `8a5666918`, `5a84e5093`
  (Spezifikation) und `4d91906d9` (Skript); das [Nachreview](../../../reviews/2026-12-22-slice-576-nachreview-spec.md)
  hat alle drei geprüft und blockiert nicht. Sein Befund R-1 (INFO) bleibt ohne Aktion: Als `root` gefahren, meldet der
  Selbsttest die drei Fälle „nicht lesbar“ rot.
- **Steering-Loop-Eintrag:** Benannte und geschlossene Spec-Lücke mit Sensor: Bei einem Fixture-Satz mit Gradle gehört
  der Start von `gradlew` zum Eingang (`SPEC-513` Anm. 6 Nr. 3); die Zellen 2a und 3a in `make stempel-probe` halten es
  in beide Richtungen. Gelernt: Eingänge, die ein Unterprozess liest, stehen nicht im Skript des Satzes. Ein Trace der
  Dateizugriffe (`strace`, auch auf fehlende Dateien) findet sie, das Lesen des Skripts nicht. Plan und
  Festlegung hatten die Liste am Quelltext gelesen; erst der Trace des Reviewers zeigte die Datei.
- **Beobachtungs-Register:** neu `BEO-ALL/eingang-eines-stempels-fehlt`; je ein Beleg `evidence/slice-576.md` in
  `BEO-ALL/messung-unter-fremdlast`, `BEO-ALL/merge-nach-main-behaelt-veralteten-integrationsstempel`,
  `BEO-ALL/spec-commit-nach-dem-review` und `BEO-ALL/nachweis-deckt-den-baum-nicht-den-commit` (V-3).
- **Folge-Slices:** keiner neu. Die Laufzeitschwelle entscheidet
  [slice-487](../open/slice-487-laufzeitschwelle-von-make-gates-entscheiden.md); die Messwerte stehen ihm zur Verfügung.
- **Paarungen:** Vorab geprüft: Kein Feld `liegt in` gesetzt, slice-487 liegt in `open/`, jede genannte Beobachtung hat
  ein nicht leeres `evidence/`. Das Häkchen setzt die nächste Wellen-Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Berührt ist allein der Default `*` (`ALL`); die Prüfskripte und die Gate-Kette
haben keine eigene Sub-Area, und der Slice braucht keine.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-22 nach Stempeln, Proben und Messungen gesichtet,
Zähler nach Dateien unter `evidence/`:

- `messung-unter-fremdlast` (5, verkörpert in den Regeln der Ablage) — das Messverfahren folgt ihnen.
- `ursache-vor-gleicher-messbasis-genannt` (1) — darum gleiche Basis und Zeitstempel je Target.
- `gestellter-lauf-meldet-wie-ein-befund` (1) — betrifft die Ausgabe von `stempel-probe`; bei Übernahme entfällt sie.
- `commit-loescht-stempel-seiner-einheiten` (2) — der Slice schreibt alle Stempel neu; ein weiterer Beleg wäre der
  dritte.
- `merge-nach-main-behaelt-veralteten-integrationsstempel` (1), `eingangsmenge-eines-werkzeugs-ungeprueft` (1) — in §6.

**Modus-Begründungsblock:** Alle berührten Sub-Areas sind nach den
[Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area) Greenfield.

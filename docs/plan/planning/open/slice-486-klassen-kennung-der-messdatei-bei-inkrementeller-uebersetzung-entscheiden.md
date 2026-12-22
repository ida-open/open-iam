# Slice slice-486: Klassen-Kennung und Schreiben der Messdatei bei gleichem Eingang entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle — die Closure-Bedingung ist die DoD.

**Bezug:** [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) ·
[ADR-0160](../../adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md) (Proposed).

**Berührte Spec-Stellen:** SPEC-513 (Anm. 6), SPEC-537 (Anm. 8), SPEC-540 (Anm. 9), SPEC-542 (Anm. 10), SPEC-545
(Anm. 12).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der Architect entscheidet über den ersten Re-Evaluierungs-Trigger von
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), der an der Closure von
`wave-011-testabdeckung` eingetreten ist: Auf `main` (`b9f5d0294`) übernahm `make gates` die Stempel
`test-blf-persistence-postgresql-jdk21` und `test-referenzanwendung-jdk21` mit passendem Hash, und `make coverage-check`
endete mit Exit 2 und dem Befund `fremde-kennung` für `PostgresOutboxStore` (Messdatei `096ebf266e6b5efb`, übersetzte
Klasse `55283bde72c76837`). Die Klasse war in der Arbeitskopie inkrementell neu übersetzt, ihre Quelle unverändert seit
`81e2bd207`. Ein frischer Worktree auf `3ff282526` übersetzte dieselbe Klasse passend, und `make coverage-check` war
grün. Zu entscheiden ist, ob die Annahme gleicher Klassendateien bei gleichem Eingang für inkrementelle Übersetzung
trägt, und wenn nicht, welcher Weg sie herstellt (etwa Übersetzung ohne inkrementellen Zustand für gestempelte
Einheiten, Kennung aus dem Stempellauf oder Entzug des Stempels bei fremder Kennung).

**Zweiter Gegenstand: Messdatei der Stichprobe** (Fund auf `main` `b63020241`, 2026-12-22). Zwei Läufe von `make gates`
endeten mit Exit 0, und derselbe Commit war danach nicht pushbar:

- Die Stichprobe folgt dem Hash des Arbeitsbaums; auf demselben Stand trifft jeder Lauf wieder
  `test-referenzanwendung-jdk21` (`SPEC-513` Anm. 6 Satz 6).
- Ihre Messdatei weicht bei gleichem Eingang und gleichem Stempel ab, und der Lauf schreibt sie neu (Satz 2).
- Der Gate-Nachweis deckt damit einen Baum, den kein Commit trägt, und der Pre-Push-Hook weist ab. Nach dem
  Wiederherstellen der committeten Messdatei (`.claude/commands/implement-slice.md` Schritt 18) passt der Nachweis
  nicht mehr.

**Entscheidung (Vorschlag des Architect, 2026-12-22):**
[ADR-0160](../../adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md). Der Stempel einer gemessenen
Einheit nennt die Prüfsumme ihrer Messdatei, und eine grüne Stichprobe schreibt nichts unter `stempel/`. Die
Hauptquellen werden ohne Zustand einer früheren Übersetzung übersetzt. Der Dateiaufbau der Stempel steht in
`harness/sensors/stempel-check.md`, die Regeln bleiben in der Spezifikation (Entscheidung des Operators, 2026-12-22).

Der Slice trägt Entscheidung und Bau: Spezifikation und Beschreibung nennen den Zielzustand und kommen zusammen mit dem
Code auf den Hauptzweig. Nimmt der Operator die ADR an und soll der Bau getrennt laufen, bleiben Spezifikation und
Beschreibung bis dahin auf dem Zweig.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an Stempeln oder Messdateien von Hand — `AGENTS.md` §3.8.
- Keine Lockerung des Pre-Push-Hooks und kein `--no-verify` als Ausweg — `AGENTS.md` §3.6.
- Kein Bau vor der Annahme der ADR — bis dahin ist sie ein Vorschlag.
- Kein Umzug der Beschreibung anderer Werkzeuge nach `harness/sensors/` — der Operator hat allein die Stempel genannt.
- Keine Sperre gegen zwei Gate-Läufe in derselben Arbeitskopie — akzeptiertes Negativ der ADR.
- Keine Änderung an Tests, deren Messung schwankt — die Schwankung ist nach der ADR kein Befund mehr.
- Keine Senkung einer Untergrenze — `AGENTS.md` §3.6.

## 2. Definition of Done

- [ ] Stempel gemessener Einheiten tragen die Prüfsumme ihrer Messdatei, und eine grüne Stichprobe lässt `stempel/`
      byte-gleich; jede Zelle S1 bis S11 in §3 ist mit ihrer roten Mutation belegt.
- [ ] Die Übersetzung der Hauptquellen hängt nicht am Verlauf der Arbeitskopie (Zelle U1 bis U3 in §3).
- [ ] [ADR-0160](../../adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md) ist `Accepted`;
      Spezifikation, `harness/sensors/stempel-check.md` und die Träger aus §3 stehen im selben Stand wie der Code.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`); unabhängige
      Verifikation belegt die DoD.
- [ ] `make gates` grün.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/0160-*.md`, `docs/plan/adr/belege/0160/`, `docs/plan/adr/README.md` | neu, update | Entscheidung, Probe, Index; Teilablösung bei 0070, 0094, 0099 mit der Annahme |
| `spec/specification.md` | update | Regeln der Stempel; Historie-Zeile mit der Annahme |
| `harness/sensors/stempel-check.md`, `harness/README.md` | neu, update | Dateiaufbau und Zeile im Index |
| `harness/sensors/coverage-check.md`, `harness/sensors/durchstich-abdeckung.md`, `docs/developer/bauen-und-testen.md` (Absatz zur Messdatei) | update | verweisen auf den Aufbau, nennen die Prüfsumme |
| `tools/repo/stempel.sh` | update | Stempel schreiben und lesen, Passprüfung, Stichprobe, Herkunft, `check`; auch `satz` und die Integrationseinheiten schreiben nach grüner Stichprobe nichts neu |
| `tools/repo/spec-abdeckung.sh`, `tools/repo/coverage-check.sh`, `tools/repo/durchstich-abdeckung.sh`, `build-logic/src/main/java/openiam/abdeckung/Abdeckung.java`, `repo.mk` | update | allein Kommentare, die für die Zeilenform auf `SPEC-537` oder `SPEC-513` zeigen |
| `gradle.properties`, `build-logic/src/main/kotlin/openiam.library.gradle.kts` | update | Kotlin und Java der Hauptquellen nicht inkrementell. Der Java-Task der Hauptquellen trägt die Einstellung als `inputs.property`, damit ein vorhandenes `build/` neu übersetzt wird; beim Kotlin-Task genügt die Einstellung selbst (gemessen, `belege/0160/altbestand.txt`). Die ersten Stempel nach dem Bau entstehen in einer Arbeitskopie ohne `build/`. |
| `tools/repo/stempel-probe.sh` | update | Zellen unten; gestellte Stempel gemessener Einheiten tragen die Prüfsumme |
| `.claude/commands/implement-slice.md` Schritt 18 | update | Die Regel zum Wiederherstellen der Messdatei entfällt |
| `docs/plan/planning/observations/BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing/state.md` | update | Stand nach dem Bau |
| `stempel/` | erzeugt | allein durch `make gates` und `make integration-test` |

`.githooks/pre-push`, `tools/harness/record-gates.sh` und `.gitattributes` bleiben unverändert.

**Festlegungen, Erwartung und rote Mutation** (Fall in `make stempel-probe`, wo nichts anderes steht):

| Zelle | Festlegung | Erwartung | Rote Mutation |
|---|---|---|---|
| S1 | `SPEC-513` Satz 2: Prüfsumme im Stempel | Stempel nach `PASS` nennt das SHA-256 der abgelegten Messdatei | Prüfsumme über den Kopf statt über alle Bytes |
| S2 | Satz 2: Messdatei geändert, Kopf gleich | Einheit fährt | Passprüfung ohne Vergleich der Prüfsumme |
| S3 | Satz 2: Stempel gemessener Einheit ohne Prüfsumme | Einheit fährt; `stempel-check` rot | fehlende Angabe gilt als passend |
| S4 | Satz 2: Prüfsumme an nicht gemessener Einheit (andere JDK, Fixture-Satz, Integration) | Einheit fährt; `stempel-check` rot, bei Integration ebenso | Angabe überall erlaubt |
| S5 | Satz 6: Stichprobe `PASS`, frische Messung weicht ab | Stempel, Berichte und Messdatei byte-gleich, Exit 0 | bisheriger Zweig, der die Messdatei neu schreibt |
| S6 | `SPEC-537` Nr. 3: Herkunft bei `stichprobe` | nennt die frische Messdatei unter `build/stempel/abdeckung/` mit dem Eingangs-Hash; `coverage-check` nimmt sie an | Herkunft nennt die abgelegte |
| S7 | Satz 6: Stichprobe nicht `PASS` | Stempel, Berichte und Messdatei gelöscht, Exit 1 | Beleggruppe bleibt liegen |
| S8 | Satz 8: Messdatei mit anderer Prüfsumme | `stempel-check` Exit 1 mit Datei und Grund | Vergleich in `check` entfernt |
| S9 | Satz 5: Gradle scheitert, alter Stempel mit anderem Hash | Beleggruppe samt Messdatei byte-gleich; stimmt die Prüfsumme nicht, wird sie entfernt | Gültigkeit ohne Prüfsumme geprüft |
| S10 | Satz 2 und 8: Stempel ohne Messdatei | Einheit fährt; `stempel-check` Exit 1 mit Datei und Grund | `check` geht allein die vorhandenen Dateien durch |
| S11 | Satz 6: Stichprobe `PASS` bei Fixture-Satz und Integrationseinheit | der Stempel wird nicht neu geschrieben (dieselbe Datei, dieselbe Änderungszeit) | bisheriges Schreiben mit gleichem Inhalt |
| U1 | `SPEC-537` Nr. 1: benutzte gegen frische Arbeitskopie | Ablauf wie `belege/0160/gegen.sh`, aber ohne `-Pkotlin.incremental` und mit `gradle.properties` und `build-logic/` des gebauten Stands über beiden Commits: Übersetzung von `7850d3dad` auf `b049d1788` ergibt dieselben Klassendateien wie die frische. Für Java nennt der Bericht die wirksame Einstellung des Tasks; einen Fall mit Abweichung gibt es nicht. | Kotlin-Einstellung zurückgenommen: `RecalculationPreparation` weicht ab |
| U2 | `SPEC-537` Nr. 6: fremde Klassen-Kennung | bleibt Exit 2 (`make coverage-fixtures`, vorhandener Fall) | vorhandene Mutation |
| U3 | `SPEC-537` Nr. 1: `build/` aus der Zeit vor dem Bau | inkrementell von `7850d3dad` auf `b049d1788` übersetzt, dann der gebaute Stand von `gradle.properties` und `build-logic/` darüber: `classes` ergibt dieselben Klassendateien wie frisch, und `:blf-engine:compileJava` läuft | Kotlin-Einstellung entfernt: `RecalculationPreparation` weicht ab; `inputs.property` entfernt: `:blf-engine:compileJava` bleibt `UP-TO-DATE` |

Der vorhandene Fall „Stichprobe, Messung weicht ab: Messdatei neu“ in `tools/repo/stempel-probe.sh` kippt zu S5.

**Alle Stellen, die den Aufbau eines Stempels oder einer Messdatei nennen** (Suche nach `format 1`, `vier Zeilen`,
`Kopf`, `Messdatei`, `.abdeckung`, `SPEC-513`, `SPEC-537`):

| Stelle | Ausgang |
|---|---|
| `SPEC-513` Anm. 6 Satz 2, 8 | nennen Angaben statt Zeilen |
| `SPEC-537` Anm. 8 Nr. 2; `SPEC-540` Anm. 9 Nr. 4 | nennen Angaben statt Zeilen |
| `SPEC-545` Anm. 12 Nr. 2 c) und Nr. 3 | verweisen auf die Geltung nach Anm. 6 Satz 2 |
| `SPEC-537` Nr. 6, `SPEC-540` (Messdatei mit fremder Kennung oder fremdem Hash) | „im Kopf“ entfällt |
| `SPEC-532` Anm. 7 | bleibt: Stand der Port-Signaturen, kein Stempel |
| `docs/developer/spec-abdeckung.md`, Zeilen `SPEC-513` und `SPEC-537` | bleibt: Kennungen und Ort sind gleich |
| Pin `stempel-kernprobe` in `.d-check.yml` | bleibt: Satz 10 ist unverändert |
| Die drei abgelösten ADRs (Kopf dieses Plans) | bleiben unverändert; die Teilablösung steht in der neuen ADR |

**Historie-Zeile der Spezifikation, einzutragen mit der Annahme:**

> Stempel: Prüfsumme der Messdatei bei gemessenen Einheiten, Geltung eines Stempels als eine Regel, grüne Stichprobe
> ändert `stempel/` nicht und liefert der Auswertung ihre frische Messung; Hauptquellen werden ohne Zustand einer
> früheren Übersetzung übersetzt; Angaben statt Zeilenfolge bei Stempel und Messdatei (SPEC-513, SPEC-537, SPEC-540,
> SPEC-542, SPEC-545)

## 4. Trigger

**Start** (`next` → `in-progress`): Die ADR ist angenommen, und kein Slice in `in-progress/` ändert
`build-logic/`, `tools/repo/stempel.sh` oder `tools/repo/coverage/`.

- `in-progress` → `next`: Der Operator nimmt die ADR nicht an.
- `in-progress` → `open`: Ein anderer Lauf ändert den Messort nach
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md).

## 5. Closure-Trigger

Die Entscheidung ist angenommen, die DoD bestätigt, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Bis zur Entscheidung kann `make gates` in einer Arbeitskopie mit inkrementellem Zustand rot sein, ohne dass der
  Stand fehlerhaft ist. **Ausgang** · siehe §7.

- Bis zur Entscheidung kann ein Commit trotz grüner Gates nicht pushbar sein, solange die Stichprobe eine Einheit mit
  schwankender Messung trifft. Jeder weitere Commit, auch einer allein an Doku, ändert die Wahl. **Ausgang** · siehe §7.

- Der Bau ändert den Hash jeder Einheit; auf dem Hauptzweig parallel entstandene Stempel passen danach nicht, und jeder
  offene Zweig fährt nach dem Merge einmal alles. **Ausgang** · siehe §7.

## 7. Closure-Notiz

Entsteht bei der Closure.



## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Der Gegenstand ist eine Entscheidung über ein Werkzeug der Entwicklung; er
berührt keinen Produktcode.

**Vorgelagert — offene Beobachtungen sichten.** Das [Beobachtungs-Register](../observations/README.md) wird beim
Übergang nach `next/` gesichtet. Der zweite Gegenstand ist die Beobachtung
`BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing` (Beleg slice-315); ihr Stand nennt diesen Slice als Träger.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.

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
[ADR-0160](../../adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md).

**Berührte Spec-Stellen:** SPEC-513 (Anm. 6), SPEC-537 (Anm. 8), SPEC-540 (Anm. 9), SPEC-542 (Anm. 10), SPEC-545
(Anm. 12).

**Verantwortlich:** Claude (Implementer), Zweig slice-486.

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

**Ziel:** Gleicher Eingang lässt `stempel/` nach `make gates` unverändert, und dieselben Quellen ergeben in jeder
Arbeitskopie dieselbe Klassen-Kennung. Der Slice baut, was
[ADR-0160](../../adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md) entscheidet.

**Erster Gegenstand: Klassen-Kennung.** Auslöser ist der erste Re-Evaluierungs-Trigger von
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), der an der Closure von
`wave-011-testabdeckung` eingetreten ist: Auf `main` (`b9f5d0294`) übernahm `make gates` die Stempel
`test-blf-persistence-postgresql-jdk21` und `test-referenzanwendung-jdk21` mit passendem Hash, und `make coverage-check`
endete mit Exit 2 und dem Befund `fremde-kennung` für `PostgresOutboxStore` (Messdatei `096ebf266e6b5efb`, übersetzte
Klasse `55283bde72c76837`). Die Klasse war in der Arbeitskopie inkrementell neu übersetzt, ihre Quelle unverändert seit
`81e2bd207`. Ein frischer Worktree auf `3ff282526` übersetzte dieselbe Klasse passend, und `make coverage-check` war
grün. Zu entscheiden war, ob die Annahme gleicher Klassendateien bei gleichem Eingang für inkrementelle Übersetzung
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

**Entscheidung (Operator, 2026-12-23):**
[ADR-0160](../../adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md) ist angenommen, der Bau in diesem
Slice freigegeben.

- Der Stempel einer gemessenen Einheit nennt die Prüfsumme ihrer Messdatei, und eine grüne Stichprobe schreibt nichts
  unter `stempel/`.
- Die Hauptquellen werden ohne Zustand einer früheren Übersetzung übersetzt.
- Wann ein Stempel gilt, steht allein in der Spezifikation. Sein Dateiaufbau steht allein in
  `harness/sensors/stempel-check.md`.

Spezifikation und Beschreibung nennen den Zielzustand. Sie liegen auf dem Zweig und kommen zusammen mit dem Code auf den
Hauptzweig.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an Stempeln oder Messdateien von Hand — `AGENTS.md` §3.8.
- Keine Lockerung des Pre-Push-Hooks und kein `--no-verify` als Ausweg — `AGENTS.md` §3.6.
- Kein Umzug der Beschreibung anderer Werkzeuge nach `harness/sensors/` — der Operator hat allein die Stempel genannt.
- Keine Sperre gegen zwei Gate-Läufe in derselben Arbeitskopie — akzeptiertes Negativ der ADR.
- Keine Änderung an Tests, deren Messung schwankt — die Schwankung ist nach der ADR kein Befund mehr.
- Keine Senkung einer Untergrenze — `AGENTS.md` §3.6.

## 2. Definition of Done

- [x] Stempel gemessener Einheiten tragen die Prüfsumme ihrer Messdatei, und eine grüne Stichprobe lässt `stempel/`
      byte-gleich; jede Zelle S1 bis S17 und G1 in §3 ist mit ihrer roten Mutation oder Gegenprobe belegt.
- [x] Die Übersetzung der Hauptquellen hängt nicht am Verlauf der Arbeitskopie (Zelle U1 bis U4 in §3), für Java belegt
      durch die wirksame Einstellung, nicht durch eine Abweichung.
- [x] [ADR-0160](../../adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md) ist `Accepted`;
      Spezifikation, `harness/sensors/stempel-check.md` und die Träger aus §3 stehen im selben Stand wie der Code; die
      zwei Regeln in Schritt 18 sind entfernt, und Zelle Z1 ist belegt.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`); unabhängige
      Verifikation belegt die DoD.
- [x] `make integration-test` hat jede Einheit neu gestempelt.
- [ ] `make gates` grün. Auf `513d43d0b` endete es mit Exit 0; der Lauf auf `main` nach dem Merge steht aus und erfolgt
      vor dem Push.
- [x] Der Diff ändert den Rahmen nach `SPEC-513` Anm. 6 Satz 3, einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die
      Closure fährt jedes E2E-Target nach Nr. 1 dort einmal, nacheinander, auf dem Stand für `main`; §7 nennt je Target
      Exit und Commit. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/0160-*.md`, `docs/plan/adr/belege/0160/`, `docs/plan/adr/README.md` | neu, update | Entscheidung, Probe, Index; Teilablösung bei 0070, 0094, 0099: erledigt mit der Annahme |
| `spec/specification.md` | update | Regeln der Stempel samt Historie-Zeile: auf dem Zweig, kommt mit dem Bau auf den Hauptzweig |
| `harness/sensors/stempel-check.md`, `harness/README.md` | neu, update | Dateiaufbau und Zeile im Index: auf dem Zweig, kommt mit dem Bau auf den Hauptzweig |
| `harness/sensors/coverage-check.md`, `harness/sensors/durchstich-abdeckung.md`, `docs/developer/bauen-und-testen.md` (Absatz zur Messdatei) | update | verweisen auf den Aufbau, nennen die Prüfsumme |
| `harness/sensors/integration-test.md` | update | Schreiben der Stempel nach grüner Stichprobe und `STICHPROBE_INTEGRATION` |
| `tools/repo/stempel.sh` | update | Stempel schreiben und lesen, Passprüfung, Stichprobe, Herkunft, `check`; auch `satz` und die Integrationseinheiten schreiben nach grüner Stichprobe nichts neu. `STICHPROBE_INTEGRATION` macht allein eine Einheit mit passendem Stempel zur Stichprobe (`SPEC-542` Anm. 10 Nr. 4); eine andere fährt als `gelaufen` und schreibt ihren Stempel |
| `tools/repo/spec-abdeckung.sh`, `tools/repo/coverage-check.sh`, `tools/repo/durchstich-abdeckung.sh`, `build-logic/src/main/java/openiam/abdeckung/Abdeckung.java` | update | Kommentare zeigen für den Dateiaufbau auf `harness/sensors/stempel-check.md`; `spec-abdeckung.sh` und `Abdeckung.java` weisen eine letzte Zeile ohne LF ab (Zelle S12) |
| `tools/repo/coverage-fixtures.sh` | update | Beispiele ohne letztes LF und mit CRLF (Zelle S12) |
| `gradle.properties`, `build-logic/src/main/kotlin/openiam.library.gradle.kts` | update | Kotlin und Java der Hauptquellen nicht inkrementell. Der Java-Task der Hauptquellen trägt die Einstellung als `inputs.property`, damit ein vorhandenes `build/` neu übersetzt wird; beim Kotlin-Task genügt die Einstellung selbst (gemessen, `belege/0160/altbestand.txt`). Die ersten Stempel nach dem Bau entstehen in einer Arbeitskopie ohne `build/`. |
| `tools/repo/stempel-probe.sh`, `tools/repo/integration-probe.sh` | update | Zellen unten, für Integrationseinheiten S4 und S11 in `tools/repo/integration-probe.sh`; gestellte Stempel gemessener Einheiten tragen die Prüfsumme |
| `tools/repo/spec-abdeckung/beispiele.sh`, `tools/repo/spec-abdeckung-selbsttest.sh` | update | `SPEC-545`: ein Beispiel für „Stempelform ungültig“ mit Prüfsumme am Integrationsstempel (Zelle S4) und eines ohne letztes LF (Zelle S12), dazu je die Mutation |
| `.claude/commands/implement-slice.md` Schritt 18 | update | Zwei Regeln entfallen im Commit des Baus: das Entfernen der Build-Verzeichnisse vor den Schlussläufen (seit slice-075) und das Zurücksetzen der Messdatei (seit wave-012-teststufen) |
| `docs/plan/planning/observations/BEO-ALL/`: `abdeckungsbit-schwankt-mit-dem-timing/state.md`, `worktree-verdeckt-fehler-des-hauptbaums/state.md` | update | Beide nennen diesen Slice als Träger; Stand nach dem Bau |
| `stempel/` | erzeugt | allein durch `make gates` und `make integration-test` |
| `referenzanwendung/src/durchstich/…/AustrittUeberAlleModuleTest.kt` | Testaufbau | Rot im Schlusslauf `make e2e-embedded` auf `9730c7bd7`: Der Archivversand der Komposition trug den Vermerk vor dem Zählen aus. Beide Mandanten tragen jetzt `erasureStartedAt`, damit überträgt er sie nicht. Belegt mit 3 s Verzögerung vor dem Zählen: alte Fassung rot, neue grün |

`.githooks/pre-push`, `tools/harness/record-gates.sh`, `.gitattributes` und `repo.mk` bleiben unverändert; `repo.mk`
nennt keine Zeilenform.

**Ein Slice, zwei Commits im Bau.** Der Slice wird nicht geschnitten. Die Übersetzung (`gradle.properties`,
`build-logic/`, Zellen U1 bis U4) und die Prüfsumme (`tools/repo/stempel.sh`, Proben, Kommentare, Zellen S1 bis S17)
sind je ein eigener Commit. Jede der zwei Regeln in Schritt 18 entfällt in dem Commit, der sie ersetzt. Beide Commits
ändern den Eingang jeder Test-Einheit; die Stempel entstehen einmal, nach dem zweiten.

**Festlegungen, Erwartung und rote Mutation** (Fall in `make stempel-probe`, wo nichts anderes steht). U1, U3, U4, G1
und Z1 sind einmalige Proben in einer Wegwerfkopie des committeten Stands; ihr Protokoll mit Commit, Befehl, Exit und
Ergebnis je Seite steht im Verifikationsbericht unter `docs/reviews/`.

| Zelle | Festlegung | Erwartung | Rote Mutation |
|---|---|---|---|
| S1 | `SPEC-513` Satz 2: Prüfsumme im Stempel | Stempel nach `PASS` nennt das SHA-256 der abgelegten Messdatei | Prüfsumme über den Kopf statt über alle Bytes |
| S2 | Satz 2: Messdatei geändert, Kopf gleich | Einheit fährt | Passprüfung ohne Vergleich der Prüfsumme |
| S3 | Satz 2: Stempel gemessener Einheit ohne Prüfsumme | Einheit fährt; `stempel-check` rot | fehlende Angabe gilt als passend |
| S4 | Satz 2: Prüfsumme an nicht gemessener Einheit (andere JDK, Fixture-Satz, Integration) | Einheit fährt; `stempel-check` rot, bei Integration ebenso; `make spec-abdeckung` nennt den Integrationsstempel „Stempelform ungültig“ (Beispiel in `make spec-abdeckung-selbsttest`) | Angabe überall erlaubt; im Selbsttest: der Leser überspringt die Zeile der Prüfsumme |
| S5 | Satz 6: Stichprobe `PASS`, frische Messung weicht ab | Stempel, Berichte und Messdatei byte-gleich, Exit 0 | Stichprobe veröffentlicht ihre Beleggruppe neu |
| S6 | `SPEC-537` Nr. 3: Herkunft bei `stichprobe` | nennt die frische Messdatei unter `build/stempel/abdeckung/` mit dem Eingangs-Hash; dass `coverage-check` sie liest, belegt G1 | Herkunft nennt die abgelegte |
| S7 | Satz 6: Stichprobe nicht `PASS` | Stempel, Berichte und Messdatei gelöscht, Exit 1 | Beleggruppe bleibt liegen |
| S8 | Satz 8: Messdatei mit anderer Prüfsumme | `stempel-check` Exit 1 mit Datei und Grund | Vergleich in `check` entfernt |
| S9 | Satz 5: Gradle scheitert, alter Stempel mit anderem Hash | Beleggruppe samt Messdatei byte-gleich; stimmt die Prüfsumme nicht, wird sie entfernt | Gültigkeit ohne Prüfsumme geprüft |
| S10 | Satz 2 und 8: Stempel ohne Messdatei | Einheit fährt; `stempel-check` Exit 1 mit Datei und Grund | `check` geht allein die vorhandenen Dateien durch |
| S11 | Satz 6: Stichprobe `PASS` bei Fixture-Satz und Integrationseinheit | der Stempel wird nicht neu geschrieben (dieselbe Datei, dieselbe Änderungszeit) | Stempel mit gleichem Inhalt neu geschrieben |
| S12 | Satz 2 und 8, `SPEC-537` Nr. 2: Messdatei ungültig, die Prüfsumme im Stempel passt zu ihr | `stempel-check` Exit 1 mit Datei und eigenem Grund je Fall: andere Formatversion, andere Kennung, anderer Eingangs-Hash, fremdes Feld, Klasse ohne ausgeführte Probe, Klassenname außerhalb von `io/github/pt9912/openiam/`, doppelte Klasse, Klasse außer Byte-Ordnung, letzte Zeile ohne LF (auch im Stempel). In jedem Fall fährt die Einheit außerdem: Passprüfung und `check` prüfen die Form mit derselben Funktion. Die Leser halten das letzte LF ebenso: `make coverage-check` endet mit Exit 2, `make spec-abdeckung` nennt den Integrationsstempel „Stempelform ungültig“. | je Grund seine Prüfung entfernt: Fall der Passprüfung und Fall von `check` werden rot; dazu die Passprüfung ohne Prüfung der Form; je Leser die Prüfung des LF entfernt: Beispiel in `make coverage-fixtures` und in `make spec-abdeckung-selbsttest` rot |
| S13 | Satz 8: Stempel einer Testkit-Einheit, beide Berichtsdateien fehlen | `stempel-check` Exit 1 mit Datei und Grund | `check` geht allein die vorhandenen Dateien durch |
| S14 | Satz 2: Form der Prüfsumme: doppelt, an falscher Stelle, Großbuchstaben, falsche Länge | je Form fährt die Einheit; `stempel-check` Exit 1 | je Form ihre Prüfung gelockert |
| S15 | Satz 6: Stichprobe `PASS`, eine andere Einheit rot, Gradle-Exit 0 | Beleggruppe der Stichprobe byte-gleich, Exit 1, keine Herkunft der Messung | Beleggruppe jeder Stichprobe bei rotem Abschluss gelöscht |
| S16 | [ADR-0160](../../adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md) Nr. 2, Satz 5: Stichprobe `PASS`, Gradle-Exit ungleich 0 | Beleggruppe samt Messdatei entfernt, Exit 1 | grüne Stichprobe bleibt liegen |
| S17 | Satz 5: Stempel nach Berichten und Messdatei | Verschieben der Messdatei scheitert: Exit 2, kein Stempel, Gruppe entzogen | Stempel vorher verschoben und Entzug ausgelassen |
| U1 | `SPEC-537` Nr. 1: benutzte gegen frische Arbeitskopie | Ablauf wie `belege/0160/gegen.sh`, aber ohne `-Pkotlin.incremental` und mit `gradle.properties` und `build-logic/` des gebauten Stands über beiden Commits: Übersetzung von `7850d3dad` auf `b049d1788` ergibt dieselben Klassendateien wie die frische. Das Protokoll nennt die wirksame Einstellung von `compileKotlin` und `compileJava` jedes Projekts mit `openiam.library`: nicht inkrementell. Einen Fall mit Abweichung gibt es für Java nicht. | Kotlin-Einstellung zurückgenommen: `RecalculationPreparation` weicht ab; Java-Einstellung zurückgenommen: das Protokoll nennt `compileJava` inkrementell |
| U2 | `SPEC-537` Nr. 6: fremde Klassen-Kennung | bleibt Exit 2 (`make coverage-fixtures`, vorhandener Fall) | vorhandene Mutation |
| U3 | `SPEC-537` Nr. 1: `build/` aus der Zeit vor dem Bau | inkrementell von `7850d3dad` auf `b049d1788` übersetzt, dann der gebaute Stand von `gradle.properties` und `build-logic/` darüber: `classes` ergibt dieselben Klassendateien wie frisch, und `:blf-engine:compileJava` läuft | `inputs.property` entfernt: `:blf-engine:compileJava` bleibt `UP-TO-DATE`. Die Kotlin-Einstellung hat eine eigene Reihe, weil schon das geänderte `build-logic/` Kotlin neu übersetzt: Altbestand mit dem gebauten `build-logic/`, aber ohne `kotlin.incremental=false` erzeugt; mit der Einstellung darüber gleicht `classes` der frischen Übersetzung, ohne sie bleibt `compileKotlin` `UP-TO-DATE`, und `RecalculationPreparation` weicht ab |
| U4 | [ADR-0160](../../adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md) Nr. 4: gleicher Eingang übersetzt nicht neu | zweiter Lauf von `classes` ohne Änderung: `compileKotlin` und `compileJava` jedes Projekts mit `openiam.library` sind `UP-TO-DATE` oder `NO-SOURCE` | `outputs.upToDateWhen { false }` an beiden Tasks |
| G1 | Ziel dieses Slice, Satz 6: gleicher Stand, `STICHPROBE=test-referenzanwendung-jdk21 make gates` zweimal | committeter Stand mit gültigen Stempeln: beide Läufe Exit 0, `git status` leer, der Nachweis nennt den Commit, `coverage-check` liest die Messdatei unter `build/stempel/abdeckung/`, und der Pre-Push-Hook, mit gestellter Ref-Zeile für `main` aufgerufen und ohne Push, endet mit Exit 0. Der Fall zählt allein, wenn die frische Messdatei in mindestens einem Lauf von der abgelegten abweicht. | Gegenprobe am Stand vor dem Bau, mit abweichender Messung: `stempel/` ist geändert, und der Hook weist ab |

Der Fall „abschluss Stichprobe, Messung weicht ab“ in `tools/repo/stempel-probe.sh` hält S5 und S6.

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

**Regeln in Schritt 18.** Bis der Bau auf dem Hauptzweig liegt, gelten beide Regeln weiter, auch für diesen Slice. Auf
einem laufenden Zweig entfallen sie, sobald er den Hauptzweig mit dem Bau einarbeitet. Ohne sie tragen Zelle S5 (nichts
zurückzusetzen) und die Zellen U1 und U3 (nichts zu löschen).

**Laufende Zweige**, vor dem Bau geprüft an `slice-566` (`ec02933db`) und `slice-582` (`60fcf5e8a`), an der Closure an
`slice-302` (`36b6c5250`), `slice-317` (`967ea069d`) und `slice-640` (`7bf795f56`): Kein Zweig ändert
`tools/repo/stempel.sh`, `tools/repo/stempel-probe.sh`, `build-logic/`, `gradle.properties` oder die Abdeckung.
`slice-582` ändert `repo.mk`, `tools/repo/gradle.sh`, `harness/README.md` und den Stempel `fixtures-stempel-probe`.

- **Stempel aus der Zeit vor dem Bau gelten nach dem Einarbeiten nicht.** `tools/repo/stempel.sh` ist Eingang jeder
  Einheit, also passt kein alter Eingangs-Hash; dem Stempel einer gemessenen Einheit fehlt außerdem die Prüfsumme. Das
  gilt in beide Richtungen: für den Zweig, der den Hauptzweig mit dem Bau einarbeitet, und für diesen Slice, wenn einer
  der Zweige vorher auf dem Hauptzweig liegt.
- **Wer als Zweiter kommt, fährt alles einmal:** `make gates` und `make integration-test`, und er committet die Stempel
  dieses Laufs. Bis dahin ist `make stempel-check` ohne vorherigen Lauf rot, und das ist richtig; die Datei wird nicht
  von Hand angepasst (`AGENTS.md` §3.8). Ein unpassender Integrationsstempel ist dort nur ein Hinweis, deshalb prüft die
  Closure des Zweigs ihn eigens (Schritt 18, Regel seit slice-384).
- **Konflikte unter `stempel/`** löst der Merge-Treiber mit der eigenen Seite; jede Auflösung ist sicher, weil die
  Einheit danach ohnehin fährt.
- **Meldung:** Der Lauf dieses Slice sagt den Läufen der offenen Zweige Bescheid, sobald der Bau auf dem Hauptzweig
  liegt.

| Zelle | Festlegung | Erwartung | Rote Mutation |
|---|---|---|---|
| Z1 | `SPEC-513` Satz 2 und 3: Stempel aus der Zeit vor dem Bau | Wegwerfkopie, Stand eines offenen Zweigs mit dem Bau zusammengeführt, `stempel/` von der Seite des Zweigs: `make test` übernimmt keine Einheit, die Targets der Fixture-Sätze keinen Satz, `make integration-test` ebenso keine Einheit (hier genügt der Vergleich mit `stempel.sh integration-hash`), danach ist `make stempel-check` grün | `SATZ_EINGANG[fixtures-umzugsbilanz]` ohne `tools/repo/stempel.sh`, schon im Stand, der den alten Stempel schrieb: Der Satz wird mit altem Stempel übernommen. Fehlt der Eintrag erst im neuen Stand, ändert sich mit der Liste auch der Hash, und der Satz fährt. |

Für Test- und Integrationseinheiten gibt es zu Z1 keine einzelne Mutation: Ihr Hash ändert sich an mehreren Dateien des
Rahmens.

## 4. Trigger

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` ändert `build-logic/`, `gradle.properties`,
`tools/repo/stempel.sh`, `tools/repo/stempel-probe.sh` oder `tools/repo/coverage/`. Am 2026-12-23 erfüllt, geprüft an
den Zweigen `slice-302`, `slice-317`, `slice-566` und `slice-582`. Eine Änderung an
`repo.mk` hält den Start nicht auf: Dieser Slice ändert die Datei nicht. `slice-582` ergänzt dort ein Target; als Teil
des Rahmens entwertet das Stempel, und dafür gilt §3 „Laufende Zweige“.

- `in-progress` → `open`: Ein anderer Lauf ändert den Messort nach
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md).

## 5. Closure-Trigger

Die DoD ist bestätigt, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Bis zum Bau kann `make gates` in einer Arbeitskopie mit inkrementellem Zustand rot sein, ohne dass der
  Stand fehlerhaft ist. **Ausgang:** entfallen. Die Hauptquellen übersetzt der Build ohne Zustand einer früheren
  Übersetzung, auch über einem `build/` aus der Zeit davor (Zellen U1 und U3).

- Bis zum Bau kann ein Commit trotz grüner Gates nicht pushbar sein, solange die Stichprobe eine Einheit mit
  schwankender Messung trifft. Jeder weitere Commit, auch einer allein an Doku, ändert die Wahl.
  **Ausgang:** entfallen. Eine grüne Stichprobe schreibt nichts unter `stempel/` (Zellen S5 und G1).

- Der Bau ändert den Hash jeder Einheit; auf dem Hauptzweig parallel entstandene Stempel passen danach nicht, und jeder
  offene Zweig fährt nach dem Merge einmal alles (§3, Laufende Zweige). **Ausgang:** eingetreten, wie geplant. Es
  betrifft slice-302, slice-317 und slice-640; danach ist es erledigt.

## 7. Closure-Notiz

**Closure, 2026-12-23.**

- **Was hat funktioniert:** Gleicher Eingang lässt `stempel/` nach `make gates` unverändert. In der Probe G1 maß die
  Stichprobe zweimal anders als die abgelegte Messdatei, der Arbeitsbaum blieb sauber, und der Pre-Push-Hook nahm den
  Commit an; vor dem Bau wies er ihn ab. Eine benutzte Arbeitskopie übersetzt dieselben Klassendateien wie eine
  frische. Zwei Handgriffe aus Schritt 18 entfallen damit.
- **Was ging anders als geplant:** Das Review fand, dass `make stempel-check` den Klassennamen und das letzte LF nicht
  prüfte (F-1). Seither prüfen Passprüfung und `check` die Messdatei mit derselben Funktion. Die Verifikation fand
  denselben Rand bei den beiden anderen Lesern, `make spec-abdeckung` und `make coverage-check` (V-1, V-2); auch sie
  weisen jetzt eine letzte Zeile ohne LF ab.
- **Roter Schlusslauf:** `make e2e-embedded` endete auf `9730c7bd7` mit Exit 2, weil in `AustrittUeberAlleModuleTest`
  ein Vermerk vor dem Zählen fehlte. Der Archivversand der Komposition trägt Vermerke aktiver Mandanten planmäßig
  aus. Rot war der Testaufbau, nicht das Produkt. Beide Mandanten tragen jetzt `erasureStartedAt`. Mit 3 s Verzögerung
  vor dem Zählen ist die alte Fassung rot und die neue grün.
- **Berichte:** [Review zu ADR und Plan](../../../reviews/2026-12-22-adr-0160-slice-486-review.md) ·
  [Code-Review](../../../reviews/2026-12-23-slice-486-review.md) mit Fix-Nachweis und Nachschau: 0 HIGH, 0 MEDIUM,
  3 LOW, 5 INFO, F-1 bis F-3 behoben ·
  [Verifikation](../../../reviews/2026-12-23-slice-486-verifikation.md): 0 HIGH, 0 MEDIUM, 3 LOW, 1 INFO. V-1 bis V-3
  behoben in `fe0faf8d9` und `32a527c97`, V-4 mit der Closure. Der Nachtrag der
  Verifikation bestätigt V-1 bis V-3.
- **Mutationen:** S1 bis S17 je rot in `make stempel-probe`, bei S4 und S11 auch an Integrationseinheiten; nach F-1
  sind die Mutationen der berührten Zellen neu gefahren und rot, nach V-1 und V-2 die neuen
  zu S12 in `make spec-abdeckung-selbsttest` und `make coverage-fixtures`. U1, U3, U4, G1 und Z1 belegen einmalige
  Proben; Protokolle im Verifikationsbericht.
- **Läufe an der Closure:**

  | Target | Commit | Exit |
  |---|---|---|
  | `make test` | `f5773a187` | 0 |
  | `make contract-test` | `7fcbe1488` | 0 |
  | `make integration-test` | `7fcbe1488` | 0 |
  | `make spec-abdeckung` | `513d43d0b` | 0 |
  | `make e2e-embedded` | `513d43d0b` | 0 |
  | `make keycloak-e2e-embedded` | `513d43d0b` | 0 |
  | `make gates` mit `make stempel-check` | `513d43d0b` | 0 |

  Auslöser der E2E-Läufe sind der geänderte Rahmen und `AustrittUeberAlleModuleTest.kt` (`SPEC-542` Anm. 10 Nr. 7).
  `7fcbe1488`, `513d43d0b` und `1d2b334bd` tragen allein die Stempel des Laufs davor. Danach kam `main` (`bb23bd03a`)
  mit Dateien allein unter `docs/` und `spec/`; das löst nach Nr. 6 dort keinen neuen Lauf aus.
  `tools/repo/stempel.sh check` endet auf dem Merge `83db73434` mit Exit 0.

  In `make integration-test` liefen vier Einheiten. `ddl-blf-archive-postgresql` war Stichprobe mit `PASS`; ihr Stempel
  stammt aus dem Bau, denn auf `9730c7bd7` liefen alle fünf Einheiten.

  `make gates` auf dem Merge steht aus: Der Zweig geht ohne Squash nach `main`, und der Lauf erfolgt dort vor dem Push.
  Bringt `main` vorher eine Datei außerhalb der Ausnahme, laufen auch die E2E-Targets erneut.
  Die Matrix nennt `SPEC-1001` noch nicht, das mit `main` (`bb23bd03a`) kam; auch dort fehlt es. `make spec-abdeckung`
  erzeugt sie auf `main` neu.
- **Lerneintrag, neuer Sensor:** Stempel und Messdatei gehören jetzt nachprüfbar zusammen. Fehlt die Prüfsumme oder
  weicht sie ab, fährt die Einheit, und `make stempel-check` ist rot. Zwei Regeln, die ein Lauf von Hand befolgen
  musste, sind durch den Bau ersetzt.
  liegt in `harness/sensors/stempel-check.md` §Vertrag · seit slice-486
- **Beobachtungs-Register:** verkörpert sind
  [Messdatei schwankt](../observations/BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing/state.md) und
  [Fehler allein im Hauptbaum](../observations/BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums/state.md). Belege zu
  [Messdatei schwankt](../observations/BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing/evidence/slice-486.md),
  [Wächter-Rand](../observations/BEO-ALL/waechter-zusage-gilt-am-rand-nicht/evidence/slice-486.md),
  [Target-Zeile](../observations/BEO-ALL/target-zeile-hinter-dem-inhalt/evidence/slice-486.md) und
  [Datei-Tabelle des Plans](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-486.md). Neu ist
  [Hintergrundlauf im Test](../observations/BEO-ALL/hintergrundlauf-aendert-den-testaufbau/evidence/slice-486.md).
- **Finding-Klassen ohne eigene Beobachtung:** F-2 (Beschreibung nennt nicht jeden Fall) ist behoben. F-4
  (`STICHPROBE_INTEGRATION` ohne passenden Stempel) beschreibt gewolltes Verhalten. F-5 (`build-logic` bleibt
  inkrementell) ist nach `SPEC-537` Anm. 8 Nr. 1 kein Gegenstand. F-6 ist mit `make integration-test` erledigt.
  V-4 (Aufzählung laufender Zweige) ist in §3 nachgezogen.
- **Restrisiken der Verifikation:** Schwankt der Wert eines Moduls um seine Untergrenze, greift der
  Re-Evaluierungs-Trigger von [ADR-0160](../../adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md). Die
  ganze Übersetzung eines geänderten Projekts und das Ändern von Messdatei und Prüfsumme zugleich von Hand sind dort
  bzw. in `AGENTS.md` §3.8 als bekannte Grenze geführt.
- **Folge-Slices:** slice-510 hält den Löschlauf in `AustrittUeberAlleModuleTest` an (F-7, Zelle M-1) und belegt, dass
  der Archivversand ab `erasureStartedAt` nichts überträgt (F-8, Zelle M-2). slice-302, slice-317 und slice-640 fahren
  nach dem Einarbeiten von `main` `make gates` und `make integration-test` einmal ganz.



## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Der Gegenstand ist ein Werkzeug der Entwicklung; er
berührt keinen Produktcode.

**Vorgelagert — offene Beobachtungen sichten.** Das [Beobachtungs-Register](../observations/README.md) ist am
2026-12-23 gesichtet. Träger ist dieser Slice für `BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing` und
`BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums`. Nahe liegen
`BEO-ALL/merge-nach-main-behaelt-veralteten-integrationsstempel` und `BEO-ALL/commit-loescht-stempel-seiner-einheiten`;
beide bleiben offen, §3 (Laufende Zweige) nennt den Umgang für den Übergang.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.

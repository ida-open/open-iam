# Slice slice-821: Freigabe für zwei Embedded-Gruppen an die Startumgebung binden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle. Die Freigabe lässt sich an den Proben und einem Freigabelauf prüfen.

**Bezug:** [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) ·
[ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) ·
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md) ·
[ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md).

**Berührte Spec-Stellen:** `SPEC-542` Anm. 10 Nr. 1 „Freigabe für zwei Gruppen“ a) bis e).

**Verantwortlich:** Claude (slice-821)

**Autor:** Claude (Architect). **Datum:** 2026-12-31.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der Lauf von `make e2e-embedded` mit zwei Gruppen bleibt freigegeben, wenn sich nur Tests ändern, und
startet ab 10 GiB verfügbarem RAM.

**Anlass.** Der [Runner](../../adr/belege/0241/embedded.py) bindet die Freigabe an den ganzen Quellsatz `durchstich`
und an `repo.mk`. Er löscht sie bei jeder Ausnahme, auch nach einem roten Test im seriellen Lauf und beim Ende in der
Warteschlange, bevor ein Test lief. Seit dem 25.12.2026 berühren 139 Commits die gebundenen Pfade, mit der Abgrenzung
aus `SPEC-542` 15.
Das ganze Verzeichnis kam im [Vorabreview zu slice-816](../../../reviews/2026-12-30-slice-816-review-vorab.md) (F-5)
wegen der Generatorgrenzen in `DerivedSchemaProbe.kt` hinzu. Die Abgrenzung am Inhalt erfasst diese Datei weiterhin.

**Entscheidungslage.** Keine Folge-ADR: Die ADRs zu Rechnerbudget, CPU-Limits und Gruppen verlangen den Beleg je
Rechner und eine neue Prüfung bei geänderten Diensten, Rechnern oder Grenzen und bei einem nur parallelen Fehler, keine
Bindung an Tests. Sie legen keine Speichergrenze der Gruppen fest.

**Ausdrücklich NICHT in diesem Slice**

- Keine Änderung an `tools/repo/gradle.sh`. Sie macht jeden Stempel der Test- und Integrationseinheiten ungültig, und
  nur dort oder in `gradle.properties` ließe sich der Heap von Gradle für diesen Lauf senken. Der Beleg für 3 GiB kommt
  deshalb aus der Messung (§3 C).
- Der Systemstart bleibt Teil der Freigabe. Mit ihm werden neue Kernel wirksam, und die Ablage unter
  `XDG_RUNTIME_DIR` endet mit ihm. Der Rechner startete seit dem 11.12.2026 einmal neu.
- Kein Paarnachweis für Targets verschiedener Slices. Er besteht für die geltenden Profile nicht, und die neuen Grenzen
  verlangen ihn neu. Bis dahin laufen solche Targets nacheinander.
- Keine Prüfung fester Ports und Pfade in Tests. Ein doppelt belegter Port macht den Lauf rot und führt über
  `SPEC-542` c) zur Kontrolle. Dass ein Test über einen festen Pfad fremde Daten liest und trotzdem besteht, bleibt
  akzeptiert: Datenbank, Archiv, Temporärverzeichnis und Projektname sind je Gruppe getrennt, den Rest hält das Review.

## 2. Definition of Done

- [x] **A. Geltung.** Die Freigabe folgt `SPEC-542` a). Eine Abweichung nennt der Runner in der Zeile `Profil`.
- [x] **B. Erlöschen.** Sie erlischt allein nach `SPEC-542` b) und c) und durch einen neuen Freigabelauf, sobald
      er seinen Platz gebucht hat (d)). Beim Warten nennt der Runner den Grund (e)).
      Nach einem roten Lauf mit zwei Gruppen ist der nächste am selben Stand die Kontrolle.
- [x] **C. Speicher.** Die Grenzen aus §3 wirken und stehen gleich in Diensten, Generatorstart und Runner. Ein
      Freigabelauf ohne Vorstand unter `build/` belegt sie auf dem Rechner ohne Speicherabbruch und legt die Freigabe
      ab.

### Pflichtläufe und Abschluss

- [x] `make gates` grün. `make stempel-check` ohne ungültigen Integrations- oder Generatorstempel.
- [x] `make e2e-embedded` und `make keycloak-e2e-embedded` an der Closure nacheinander mit Exit 0 am Übernahmestand
      (`SPEC-542` Anm. 10 Nr. 6 b) und 7). §7 nennt je Target Exit, Commit, Rechnerprofil, Limits, gleichzeitig laufende
      Targets, Wartezeit und Laufzeit.
- [x] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD.
- [x] Bauanleitung und Sensor nachgezogen.
- [x] §7 mit Lerneintrag, Register und Ausgang jedes Risikos. Die nächste Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/belege/0241/embedded.py` | update | A bis C: `profile`, `book`, `run`, `inspect_services`, `inspect_generators`, `ONE`, `TWO` |
| `docs/plan/adr/belege/0241/startprobe.py` | update | Zellen unten, Zahlen der neuen Profile |
| `docs/plan/adr/belege/0239/budget.py` | update | C: Archivgrenze in `EMBEDDED`, damit auch in `KEYCLOAK` |
| `docs/plan/adr/belege/0239/README.md` | update | Archivgrenze und Summen des Paartreibers |
| `referenzanwendung/compose-archive.yaml` | update | C: `mem_limit: 256m` |
| `tools/repo/durchstich-schema.sh`, `DerivedSchemaProbe.kt` | update | C: `--memory 384m` |
| `tools/repo/durchstich.sh` | update | C: Abbau findet Archivprojekte auch ohne Container (unten) |
| `referenzanwendung/build.gradle.kts` | update | C: getrennte Übersetzung |
| `tools/repo/architecture-referenzanwendung.gradle.kts`, `build.gradle.kts` im Baum der Architektur-Beispiele | update | Sollform und Beispiel zur Build-Datei |
| `spec/specification.md` | update | B: neuer Freigabelauf ersetzt die Freigabe ab der Buchung (`SPEC-542` d)) |
| `docs/plan/adr/belege/0241/dienstmessungen-freigabe.tsv` | neu | C: Messwerte je Dienst zum Freigabelauf |
| `docs/plan/adr/belege/0241/messbericht.md` | update | C: neuer Abschnitt zum Freigabelauf, ältere bleiben |
| `docs/developer/bauen-und-testen.md` | update | Geltung, Erlöschen, Weg nach rotem Lauf, 10 GiB, Freigabelauf, Ausgabe beim Warten |
| `harness/sensors/durchstich.md` | update | Geltung, Erlöschen und getrennte Übersetzung |

**Weiterer Vorgang im Zweig.** Der Zweig enthält auch die Umstellung auf a-check v0.29.1 mit eigenen Berichten
(`2026-12-31-a-check-*`). Sie gehört nicht zu diesem Slice, teilt mit ihm aber den Übernahmestand und die
Abschlussläufe.
Die Stempel im Diff schreiben die Läufe beider Vorgänge.

**Überschneidung.** Der Zweig `e2e-runner-in-rollen` (`0aa304511`) ändert in der Bauanleitung denselben Abschnitt und
kommt vorher auf `main`. Dieser Slice behält dessen Zeitgrenze von 18000 Sekunden und den Absatz zu Exit 124. Den Satz
„Während des Wartens gibt der Runner nichts aus“ ersetzt er durch den Grund beim Warten nach `SPEC-542` e).

**Stempel.** Die Änderungen unter `referenzanwendung/` machen die Testeinheiten der Referenzanwendung ungültig, die
Sollform den Satz `fixtures-architecture-check`. Die Integrationseinheiten behalten ihre Stempel,
`make integration-test` übernimmt sie.

**A.** Fest gebunden sind die heutigen Dateien ohne `repo.mk` und ohne den Quellsatz als Ganzes, dazu
`gradle.properties`, `openiam.library.gradle.kts`, `EmbeddedInventory.kt`, `EmbeddedResultCheck.kt` und die Ausgabe von
`make -n e2e-embedded`. Aus dem Quellsatz kommen die Treffer von `git grep -lF` für `"docker"` und `openiam.embedded` an
`HEAD` hinzu, ohne Dateien mit `@Tag("keycloak")` oder `@Tag("ganzer-weg")`. Heute sind das `ArchivePostgresFixture`,
`DerivedSchemaProbe` und `EmbeddedSession`. Der Arbeitsbaum muss wie bisher sauber sein.

**B.** Verstöße nach `SPEC-542` b) tragen einen eigenen Ausnahmetyp. Nur er löscht die Freigabe sofort, und nur bei zwei
Gruppen. Auch ein Dienst mit unbekannten Grenzen gehört dazu, der heute als `ValueError` endet. Beginn der Gruppen ist
das Bestehen von `2/project` im Arbeitsverzeichnis des Laufs.

Für c) braucht es keine eigene Ablage. Der Runner ergänzt den Laufnachweis `lauf.tsv` des roten Laufs um die Zeile
`kontrolle`. Der nächste Aufruf des Runners liest sie vor dem Buchen, vergleicht den `artifactDigest` mit dem
Arbeitsbaum und wählt bei Gleichheit seriell. Er hält Zeile und Digest im Speicher, weil `lauf.tsv` nach dem Buchen
gelöscht wird. Besteht der Lauf, löscht er die Freigabe. Sonst schreibt er die Zeile in `finally` zurück, auch nach
SIGTERM. Fehlt `lauf.tsv` dann, legt er sie mit `artifactDigest` und `kontrolle` an. Ein anderer Digest lässt die
Zeile entfallen, ebenso `qualify` und ein direkter Aufruf von `make e2e-embedded`, der keine Kontrolle ist. Andere
Arbeitsbäume berührt sie nicht. Löschen und Zeile stehen vor der Freigabe des Platzes. Bis dahin hält der belegte
Platz jeden weiteren E2E-Lauf zurück.

**Weg nach einem roten Abschlusslauf** für die Bauanleitung: zuerst die Kontrolle am unveränderten Stand, dann geht der
Slice nach [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 2 zurück, auch wenn
die Kontrolle besteht. Ihr Exit 0 ist kein Abschlussbeleg.

**C.** Rechnung für zwei Gruppen und für eine, in MiB:

| Einheit | Grenze alt | Grenze neu | Höchste Messung | Anzahl zwei / eine |
|---|---:|---:|---:|---|
| Gradle samt Testprozessen | 8.192 / 4.096 | 3.072 | 1.528 / 1.116, Abbruchprobe 2.135 | 1 / 1 |
| PostgreSQL | 1.024 | 1.024 | 1.024, davon Seitencache | 2 / 1 |
| Archiv | 512 | 256 | 111 | 8 / 4 |
| Schemagenerator | 1.024 | 384 | 161 | 2 / 1 |
| Steuerung | 256 | 256 | 28 | 1 / 1 |
| **Summe** | **16.640 / 8.448** | **8.192 / 5.760** | | |

- **PostgreSQL:** Ein laufender Dienst mit Spitze 1.024 MiB hielt bei der Ablesung 28 MiB anonymen und 156 MiB
  geteilten Speicher. Die Grenze griff 1.511-mal durch Rückgewinnung, ohne Speicherabbruch.
- **Archiv:** PostgreSQL ohne JVM, 6 MiB anonym und 24 MiB geteilt. Der geteilte Puffer kann auf 128 MiB wachsen.
  Die 256 MiB gelten auch für das Archiv in `tools/repo/auftragsmessung.sh`. Durchsatzwerte von vorher entstanden mit
  512 MiB und sind damit nur eingeschränkt vergleichbar.
- **Generator:** Die JVM leitet ihren Heap aus der Grenze ab: 256 MiB bei 1 GiB, 126 MiB bei 384 MiB. Das
  Referenzschema und seine Migration ergaben bei 384 MiB und 1 GiB bytegleiches DDL, Spitze 163 MiB.
- **Gradle, Testaufruf:** Drei vollständige Läufe mit zwei Testprozessen blieben bei erlaubten 8 GiB und `-Xmx2g` unter
  1.529 MiB. Je Testprozess gelten 512 MiB Heap.
- **Gradle, Übersetzung:** Im [Paarversuch](../../adr/belege/0239/messbericht-mix.md) erreichte ein Scope mit 3 GiB und
  einem Testprozess 2.963 MiB (`epair`), die serielle Kontrolle danach 979 MiB. Vermutlich trägt die Übersetzung die
  Differenz. Sie darf deshalb nicht im selben Gradle-Prozess vor zwei Testprozessen laufen. Den ersten Gradle-Aufruf
  des Targets macht heute schon `durchstich-schema.sh` für das Schema. Ist `OPENIAM_EMBEDDED_PROJECT` gesetzt, hängt
  `referenzschema` künftig auch von den Klassen des Quellsatzes `durchstich` und von `auditVerifikationKlassenpfad` ab.
  Dieser Prozess endet vor dem Start der Testprozesse. Die Grenze von 3 GiB gilt auch für ihn.
- **Beleg der Übersetzung:** Der Freigabelauf fährt in einem frischen Arbeitsbaum ohne `build/`. Seine Abbruchprobe
  übersetzt damit alles im Scope mit 3 GiB.

**Abbau nach Abbruch.** Der erste Freigabelauf am 31.12.2026 (`21bd87d90`) endete in der Abbruchprobe mit Exit 1, ohne
Speicherabbruch. Der Stopp traf das `docker compose down` eines Archivs der zweiten Gruppe, nachdem der Container
entfernt war. Netz und Volume blieben. `durchstich.sh` sucht die Archivprojekte allein über Container und fand das
Projekt deshalb nicht. Der Abbau sucht sie künftig über Container, Netze und Volumes. Sonst löscht jeder Abbruch in
diesem Augenblick die Freigabe nach `SPEC-542` b) und lässt den Platz belegt.

**Messung kurzlebiger Dienste.** Der zweite Freigabelauf (`70ce964de`) bestand die Abbruchprobe. Der Lauf mit zwei
Gruppen endete nach gut zwei Minuten mit einem Fehler des Runners: Ein Schemagenerator endete zwischen dem Öffnen und
dem Lesen von `/proc/<pid>/cgroup`. Der Kernel meldet dann `ESRCH`, bei einer entfernten Kontrollgruppe `ENODEV`. Der
Runner kennt nur `ENOENT`. Er behandelt künftig alle drei als beendeten Prozess.

**Speicherabbruch.** Bricht der Freigabelauf wegen Speicher ab, entsteht keine Freigabe. Liegt es an der Übersetzung,
bekommt Gradle in `gradle.sh` kleinere Grenzen für Heap und Metaspace. Das macht alle Stempel der Test- und
Integrationseinheiten einmal ungültig: `make gates` und `make integration-test` fahren, Stempel einchecken, dann
`qualify`. Offene Zweige übernehmen die Stempel unveränderter Einheiten mit `main`. Liegt es am Testaufruf, ist der
nächste Wert 4 GiB im Gradle-Scope, zusammen 9 GiB und mit Reserve 11 GiB. Er verletzt `SPEC-542` e) und geht vorher
an den Auftraggeber.

| Satz | Probe und Erwartung | Rote Mutation |
|---|---|---|
| A. Tests heben nichts auf | `startprobe.py` am gestellten git-Baum: Test geändert, Test neu, `repo.mk` an anderem Target geändert. Zwei Gruppen | Ganzer Quellsatz oder `repo.mk` gebunden |
| A. Startumgebung hebt auf | Je einzeln geändert: `durchstich.sh`, Compose-Datei, Grenze in `TWO`, `gradle.properties`, Befehl des Targets, `DerivedSchemaProbe.kt`. Eine Gruppe, Abweichung genannt | Je Eingang aus `profile` entfernt |
| A. Neue Datei mit Dienststart | Neue Datei mit `"docker"`, danach eine gebundene ohne den Ausdruck. Je eine Gruppe | Feste Dateiliste |
| A. Nicht beteiligte Dateien | Geändert: `KeycloakDurchstichTest`, `RuleActivationProcessTest`, `AuftragsdurchsatzMessung`. Zwei Gruppen | Tags nicht beachtet. `ProcessBuilder` als Ausdruck |
| B. Verstoß | Gemeinsamer Port, Dienst mit fremder Grenze, überzähliger Dienst, `oom_kill` vor und nach Beginn der Gruppen, Rest nach Abbau. Freigabe fehlt, bevor der Platz frei ist | Ausnahmetyp entfällt an der Stelle. Löschen nach der Freigabe des Platzes |
| B. Roter Test | Exit 1 nach Beginn der Gruppen. Freigabe bleibt, nächster Lauf gleichen Digests seriell. Grün löscht, rot behält die Zeile, anderer Digest läuft mit zwei Gruppen | Löschen bei jeder Ausnahme. Zeile ohne Wirkung. Digest nicht verglichen |
| B. Abbruch der Kontrolle | SIGTERM während der Kontrolle, einmal vor dem Anlegen von `lauf.tsv`, einmal danach. Freigabe bleibt, der nächste Aufruf ist wieder die Kontrolle | Zeile nicht in `finally` geschrieben. Nur an vorhandene `lauf.tsv` angehängt |
| B. Zweite Umgebung | Einrichtung der zweiten Umgebung scheitert, kein Fall begonnen. Nächster Lauf seriell | Beginn erst mit dem ersten Fall |
| B. Kein Abschlussbeleg | Kontrolle besteht. Die Zeile `Profil` nennt `Kontrolle nach rotem Lauf` | Grund `Kontrolle` wie im Modus `serial` |
| B. Ende beim Warten | `run` mit SIGTERM in `book`, einmal bei fehlendem Speicher, einmal bei belegtem Platz. Freigabe bleibt, kein Vermerk, Target nicht gestartet | `book` im Bereich, der löscht (heutiger Stand) |
| B. Ohne Aussage | Fehler vor Beginn der Gruppen, SIGTERM im Lauf, seriell rot ohne Vorlauf. Freigabe bleibt, kein Vermerk | Vermerk bei jedem Fehler |
| B. Grund beim Warten | Zu wenig Speicher, belegter Platz, wartender Abschluss, dann Wechsel. Je Wechsel eine Zeile, Speicher mit Bedarf und Bestand | Ausgabe entfernt. Zeile bei jeder Abfrage |
| C. Gleiche Grenzen | Werte aus Compose-Dateien, Skript und `DerivedSchemaProbe.kt` gleich den Profilen, `demand(TWO)` = 8 GiB, `demand(ONE)` = 5.760 MiB | Ein Wert auf den alten Stand |
| C. Getrennte Übersetzung | Im Freigabelauf ohne Vorstand melden alle `compile*` des Testaufrufs `UP-TO-DATE` | Abhängigkeit von `referenzschema` entfernt |
| C. Abbau ohne Container | `cleanup_group` mit Docker an einem Archivprojekt, von dem nur Netz und Volume stehen. Danach kein Rest | Suche allein über Container |
| C. Ende während der Messung | `ENOENT`, `ESRCH` und `ENODEV` beim Lesen von Prozess und Kontrollgruppe. Dienst und Generator gelten als beendet, `EACCES` bleibt ein Fehler | `ESRCH` oder `ENODEV` nicht behandelt. `EACCES` verschluckt |
| C. Abbruch verhindert Freigabe | `startprobe.py`: `oom_kill` in einer der drei Stufen von `qualify` gestellt. Keine Freigabe | Prüfung in `sample` entfernt |
| C. Freigabelauf | `qualify` mit Exit 0, gleiche Fälle, `oom_kill` 0 und Spitze je Einheit im Messbericht, die Übersetzung getrennt | entfällt, Messung |

**Einmalige Freigabe.** Reihenfolge vor dem Review: letztes Einbeziehen von `main`, `make gates` und
`make integration-test`, Stempel einchecken, dann einmal `embedded.py qualify` am selben Commit in einem frischen
Arbeitsbaum. Der Lauf enthält eine vollständige serielle Ausführung und trägt damit auch den Vorabtest. Vor
`qualify` läuft dort kein `make build-fetch`, weil es übersetzt; den Gradle-Cache legt
`tools/repo/worktree-add.sh` an. Der Lauf dauerte bisher 59 bis 70 Minuten ohne Wartezeit und ohne vollständige
Übersetzung. Danach fährt die Closure `auto --closure`
mit zwei Gruppen. `qualify` wiederholt sich nur, wenn sich bis dahin ein Eingang nach `SPEC-542` a) ändert. Nach der
Übernahme gilt die Freigabe für jeden Arbeitsbaum mit gleichen Eingängen, auch für die Abschlussläufe von slice-798,
sobald der Zweig `main` enthält.

## 4. Trigger

**Start** (`next` → `in-progress`). Das Review von Spezifikation und Plan ist ohne offenen Befund, der Zweig
`e2e-runner-in-rollen` liegt auf `main`, ein WIP-Platz ist frei. Die Übernahme liegt vor den Abschlussläufen von
slice-798.

- `in-progress` → `next`, wenn die Übersetzung in 3 GiB abbricht und `gradle.sh` geändert werden muss.
- `in-progress` → `open`, wenn der Testaufruf 8 GiB nicht einhält und der Auftraggeber über den Wert entscheiden muss.

## 5. Closure-Trigger

Die Freigabe liegt auf dem Rechner, und der Abschlusslauf von Embedded lief mit zwei Gruppen. Review und Verifikation
bestätigen §2. §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Die Übersetzung ohne Vorstand kommt mit 3 GiB nicht aus. Der Freigabelauf zeigt es, §3 C nennt den Weg. **Ausgang:**
  weiter offen. Der Freigabelauf übersetzte alles ohne Speicherabbruch, danach blieben rund 300 MiB Reserve (V-3). Mit
  wachsendem Quelltext kann das nicht mehr reichen. Träger ist `BEO-ALL/messwert-nahe-an-seiner-grenze`.
- Eine Hilfsklasse außerhalb des Quellsatzes `durchstich` startet einen Dienst. Die Suche am Inhalt sieht sie nicht.
  Im Lauf fällt ein Dienst unter dem Projektnamen nur mit fremder Grenze oder über der vorgesehenen Zahl auf, ein
  Container mit anderem Namen gar nicht. Das hält das Review. **Ausgang:** weiter offen. Im Bestand gibt es keine
  solche Klasse. Träger ist `BEO-ALL/waechter-zusage-gilt-am-rand-nicht`.
- Wer nach einem roten Lauf den Stand ändert, bekommt keine Kontrolle. Die Bauanleitung nennt die Reihenfolge.
  **Ausgang:** weiter offen, bisher nicht vorgekommen. Träger ist `BEO-ALL/kontrolle-ordnet-fehler-nicht-sicher-ein`.
- Ein auch seriell unsteter Test wird nach rotem Gruppenlauf in der Kontrolle grün und kostet eine Freigabe. Das folgt
  dem Re-Evaluierungs-Trigger von [ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md).
  **Ausgang:** weiter offen, bisher nicht vorgekommen. Träger ist derselbe Eintrag.
- `deviations` prüft, ob die Freigabe vorliegt, und liest sie danach. Löscht ein anderer Lauf sie dazwischen, endet
  ein wartender Aufruf mit `FileNotFoundError`, ohne zu buchen und ohne die Freigabe zu ändern (Review, F-3). Behoben
  wird das mit der nächsten nötigen Änderung an `embedded.py`, weil jede Änderung dort einen neuen Freigabelauf
  verlangt. **Ausgang:** weiter offen. Träger ist `BEO-ALL/pruefen-und-lesen-ohne-gemeinsame-sperre`.
- Nach einem unvollständigen Abbau behält der Runner seinen Platz. Bis jemand die Reste und die Buchung von Hand
  entfernt, startet am Rechner kein weiterer Lauf über den Runner. **Ausgang:** weiter offen. Der erste Freigabelauf
  traf den Fall. Seine Ursache ist behoben, andere Ursachen bleiben möglich. Träger ist
  `BEO-ALL/verwaister-platz-sperrt-jeden-weiteren-lauf`.

## 7. Closure-Notiz

**Geliefert.** Die Freigabe für zwei Gruppen überlebt geänderte Tests. Sie gilt am Rechner für jeden Arbeitsbaum mit
gleicher Startumgebung bis zum nächsten Systemstart. Zwei Gruppen reservieren 8 GiB statt 16,25 GiB und starten ab 10
GiB verfügbarem RAM.

### Abschlussläufe am 31.12.2026

Beide Targets liefen nacheinander auf `5c486709aab6132ca1fe58d55d1d7f80a9c60e8c`. Der Commit enthält die Spitze von
`main` (`b46aaa000`). Beide Laufnachweise nennen ihn mit sauberem Baum und `artifactDigest`
`sha256:cd9f0065048314c2717906d4d925f60e987a99ceb72a9195836bda0b5a09cf25`. Rechner `legion7i16` mit 20 logischen CPUs
und 32.580.616 KiB RAM. Zeiten in MEZ.

| Target | Zeit | Exit | Fälle | Wartezeit | Laufzeit |
|---|---|---|---:|---:|---:|
| `make e2e-embedded` | 19:43:40 bis 20:00:28 | 0 | 478 | 0,164 s | 1.007,49 s |
| `make keycloak-e2e-embedded` | 20:00:28 bis 20:03:07 | 0 | 14 und 1 | 0 s | 159 s |

- **Betriebsart:** Embedded startete über den Runner mit `auto --closure` und meldete `Profil Freigabe`. Es lief also
  mit zwei Gruppen. Verfügbar waren 15.865.688.064 Bytes RAM, kein Platz war belegt.
- **`runId`:** `openiam-durchstich-642884-25815`, `openiam-keycloak-1045227-19176`, `openiam-keycloak-1065994-7899`.
- **Limits Embedded:** Gradle samt Testprozessen 3 GiB und 600 % CPU, je Gruppe PostgreSQL mit 1 GiB und 200 % und bis
  zu vier Archive mit je 256 MiB und 100 %, je Schemagenerator 384 MiB und 100 %, Steuerung 256 MiB und 100 %.
- **Limits Keycloak:** Gradle 6 GiB und 300 % CPU, PostgreSQL 1 GiB und 200 %, Keycloak 1,5 GiB und 200 %, je Archiv
  256 MiB und 100 %, Schemagenerator 384 MiB und 100 %. Das Target startete direkt nach Embedded, ohne Runner und ohne
  Warten.
- **Verbrauch:** Der Gradle-Scope von Embedded brauchte 688 s CPU-Zeit bei 2,7 s Drosselung und höchstens 1.500 MiB.
  Der von Keycloak lag bei der letzten Stichprobe bei 95 s, 2,7 s und 867 MiB. Keine Messung zeigte einen
  Speicherabbruch.
- **Zeitgleich:** Kein anderer E2E-Lauf. Neben Embedded liefen `startprobe.py` und `make docs-check-host` aus einem
  anderen Arbeitsbaum. Stichproben alle 15 s ab 19:53 Uhr zeigen keinen weiteren `make`-Aufruf.
- **Keine Anrechnung** nach [ADR-0242](../../adr/0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md). Der
  Lauf vor dem Review gehörte zum Freigabelauf, und dieser zählt nicht (`SPEC-542` Anm. 10 Nr. 6 b) (5)).

Nach diesem Commit ändern sich `docs/developer/bauen-und-testen.md`, `startprobe.py`, Berichte, dieser Plan, Roadmap,
Register und eine Zeile im [Sensor](../../../../harness/sensors/durchstich.md). Alle fallen unter die Ausnahme nach
`SPEC-542` Anm. 10 Nr. 6, die Läufe gelten weiter.

### Weitere Belege

- **Gates und Integration:** `make gates` endete am 31.12.2026 um 19:42 Uhr grün. Der Nachweis des Laufs nennt
  denselben Digest wie die Abschlussläufe. `make integration-test` übernahm alle fünf Einheiten, `make stempel-check`
  nannte danach keinen ungültigen Stempel.
- **Freigabelauf:** Der dritte Versuch auf `d8f51f9c5` endete mit Exit 0 und 478 gleichen Fällen. Zwei Gruppen
  brauchten 1.017,40 s, die serielle Kontrolle 1.892,71 s ([Messbericht](../../adr/belege/0241/messbericht.md)).
- **Prüfung:** [Review](../../../reviews/2026-12-31-slice-821-review.md),
  [Nachschau](../../../reviews/2026-12-31-slice-821-review-r2.md) und
  [Verifikation](../../../reviews/2026-12-31-slice-821-verifikation.md) ohne blockierenden Befund. F-1, F-2, F-4, F-6,
  N-1, N-2 und V-1 sind behoben, V-2 mit diesem Abschluss. F-3 und V-3 stehen in §6.
- **Startprobe nach der Nachschau:** `startprobe.py` besteht mit 39 Fällen. Die drei Mutationen zu N-2 werden je in
  ihrem Fall rot. Das prüfte der Planner bei der Closure in einer Wegwerfkopie.

### Verlauf und Lerneintrag

- **Was hat funktioniert:** Der Freigabelauf fand Fehler, die gestellte Proben nicht zeigten. Die Korrekturen aus
  Review und Nachschau berührten keinen Eingang der Freigabe. Sie musste deshalb nicht wiederholt werden.
- **Was ging anders als geplant:** Erst der dritte Freigabelauf bestand. Der erste deckte auf, dass der Abbau Projekte
  ohne Container übersah. Der zweite brach ab, weil ein Generator endete, während der Runner seine Kontrollgruppe las.
- **Geschärfte Regel:** Eine Freigabe bindet nur, was ihre Zusage ändern kann. Vorher hing sie an allen Tests des
  Targets und verfiel mit fast jedem Slice, der schnellere Lauf kam so kaum zum Einsatz. Die Tests prüft jeder Lauf
  selbst, liegt in `harness/sensors/durchstich.md`. Die Festlegung trägt `SPEC-542` Anm. 10 Nr. 1.
- **Neuer Sensor:** `startprobe.py` hält Geltung, Erlöschen und Grenzen am gestellten Baum. Sie läuft von Hand und
  gehört nicht zu `make gates`. Wer `embedded.py` ändert, fährt sie.
- **Gelernt:** Ein Abbau darf seine Reste nicht an einer einzigen Ressource erkennen. Der Abbruch kann genau diese
  schon entfernt haben.

### Register und Folgen

- **Neu:** `BEO-ALL/messwert-nahe-an-seiner-grenze`, `BEO-ALL/kontrolle-ordnet-fehler-nicht-sicher-ein`,
  `BEO-ALL/pruefen-und-lesen-ohne-gemeinsame-sperre` und `BEO-ALL/verwaister-platz-sperrt-jeden-weiteren-lauf`.
- **Wieder aufgetreten:** `BEO-ALL/waechter-verbietet-ueber-die-klasse-hinaus`,
  `BEO-ALL/waechter-zusage-gilt-am-rand-nicht`, `BEO-ALL/tragende-stelle-ohne-fall`,
  `BEO-ALL/zwei-stellen-derselben-festlegung-ohne-abgleich`, `BEO-ALL/plan-tabelle-neben-dem-code` und
  `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`.
- **Stand ergänzt:** `BEO-ALL/pflichtlauf-am-vorgesehenen-runner-vorbei`. Der Pflichtlauf startete über den Runner.
- **Folge-Slices:** keine. Die offenen Risiken trägt das Register.
- **Offene Zweige:** Ein Runner ohne diesen Slice löscht dieselbe Freigabe bei jeder Ausnahme (F-5). Jeder offene
  Zweig übernimmt deshalb `main`, bevor sein nächster Embedded-Lauf startet.
- **Übernahme:** ohne Rebase und ohne Squash, damit die genannten Commits auf `main` liegen.
- **Paarungen:** Anker und Kennungen des Registers sind vorhanden. Die nächste Welle-Closure prüft sie erneut.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Sub-Area.** Der Start von Embedded hat eigene Skripte, eine eigene Festlegung in `SPEC-542` und eigene Proben.

**Register.** `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` betrifft die Laufzeit,
`BEO-ALL/messung-unter-fremdlast` die Zeiten des Freigabelaufs. §3 vergleicht deshalb Fälle und Speicher, nicht Zeiten.

Alle berührten Sub-Areas GF nach den [Konventionen](../../../../harness/conventions.md).

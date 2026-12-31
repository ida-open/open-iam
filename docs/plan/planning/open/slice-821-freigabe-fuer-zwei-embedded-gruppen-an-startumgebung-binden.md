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
[ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) ·
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md) ·
[ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md).

**Berührte Spec-Stellen:** `SPEC-542` Anm. 10 Nr. 1 „Freigabe für zwei Gruppen“ a) bis e).

**Verantwortlich:** —

**Autor:** Claude (Architect). **Datum:** 2026-12-31.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der Lauf von `make e2e-embedded` mit zwei Gruppen bleibt freigegeben, wenn sich nur Tests ändern, und
startet ab 10 GiB verfügbarem RAM.

**Anlass.** Der [Runner](../../adr/belege/0241/embedded.py) bindet die Freigabe an den ganzen Quellsatz `durchstich`
und an `repo.mk`. Er löscht sie bei jeder Ausnahme, auch nach einem roten Test im seriellen Lauf und beim Ende in der
Warteschlange, bevor ein Test lief. Seit dem 25.12.2026 berühren 139 Commits die gebundenen Pfade, mit der Abgrenzung
aus `SPEC-542` 23.
Das ganze Verzeichnis kam im [Vorabreview zu slice-816](../../../reviews/2026-12-30-slice-816-review-vorab.md) (F-5)
wegen der Generatorgrenzen in `DerivedSchemaProbe.kt` hinzu. Die Abgrenzung am Inhalt erfasst diese Datei weiterhin.

**Entscheidungslage.** Keine Folge-ADR: Die drei ADRs aus dem Bezug verlangen den Beleg je Rechner und eine neue Prüfung
bei geänderten Diensten, Rechnern oder Grenzen und bei einem nur parallelen Fehler, keine Bindung an Tests. Sie
legen keine Speichergrenze der Gruppen fest.

**Ausdrücklich NICHT in diesem Slice**

- Der Systemstart bleibt Teil der Freigabe. Mit ihm werden neue Kernel wirksam, und die Ablage unter
  `XDG_RUNTIME_DIR` endet mit ihm. Der Rechner startete seit dem 11.12.2026 einmal neu.
- Kein Paarnachweis für Targets verschiedener Slices. Er besteht für die geltenden Profile nicht, und die neuen Grenzen
  verlangen ihn neu. Bis dahin laufen solche Targets nacheinander.
- Keine Prüfung fester Ports und Pfade in Tests. Ein doppelt belegter Port macht den Lauf rot und führt über
  `SPEC-542` c) zur Kontrolle. Dass ein Test über einen festen Pfad fremde Daten liest und trotzdem besteht, bleibt
  akzeptiert: Datenbank, Archiv, Temporärverzeichnis und Projektname sind je Gruppe getrennt, den Rest hält das Review.

## 2. Definition of Done

- [ ] **A. Geltung.** Die Freigabe folgt `SPEC-542` a). Eine Abweichung nennt der Runner in der Zeile `Profil`.
- [ ] **B. Erlöschen.** Sie erlischt allein nach `SPEC-542` b) und c). Beim Warten nennt der Runner den Grund (e)).
- [ ] **C. Speicher.** Die Grenzen aus §3 wirken und stehen gleich in Diensten, Generatorstart und Runner. Ein
      Freigabelauf auf dem Rechner belegt sie ohne Speicherabbruch und legt die Freigabe ab.

### Pflichtläufe und Abschluss

- [ ] `make gates` grün. `make stempel-check` ohne ungültigen Integrations- oder Generatorstempel.
- [ ] `make e2e-embedded` und `make keycloak-e2e-embedded` an der Closure nacheinander mit Exit 0 am Übernahmestand
      (`SPEC-542` Anm. 10 Nr. 6 b) und 7). §7 nennt je Target Exit, Commit, Rechnerprofil, Limits, gleichzeitig laufende
      Targets, Wartezeit und Laufzeit.
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD.
- [ ] Bauanleitung und Sensor nachgezogen.
- [ ] §7 mit Lerneintrag, Register und Ausgang jedes Risikos. Die nächste Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/belege/0241/embedded.py` | update | A bis C: `profile`, `book`, `run`, `inspect_services`, `inspect_generators`, `ONE`, `TWO` |
| `docs/plan/adr/belege/0241/startprobe.py` | update | Zellen unten, Zahlen der neuen Profile |
| `docs/plan/adr/belege/0239/budget.py` | update | C: Archivgrenze in `EMBEDDED`, damit auch in `KEYCLOAK` |
| `referenzanwendung/compose-archive.yaml` | update | C: `mem_limit: 256m` |
| `tools/repo/durchstich-schema.sh`, `DerivedSchemaProbe.kt` | update | C: `--memory 384m` |
| `tools/repo/gradle.sh`, `tools/repo/durchstich.sh` | update | C: Übersetzung getrennt, JVM-Grenzen des Testaufrufs |
| `docs/plan/adr/belege/0241/messbericht.md` | update | C: neuer Abschnitt zum Freigabelauf, ältere bleiben |
| `docs/developer/bauen-und-testen.md` | update | Geltung, Erlöschen, Kontrolle nach rotem Lauf, 10 GiB, Freigabelauf |
| `harness/sensors/durchstich.md` | update | Geltung, Erlöschen und getrennte Übersetzung |

**Überschneidung.** Der Zweig `e2e-runner-in-rollen` hebt in der Bauanleitung die Zeitgrenze des Aufrufs auf 18000
Sekunden an und kommt vorher auf `main`. Dieser Slice bezieht ihn vor dem Bau ein, behält diesen Wert und ändert dort
allein die Absätze zu Freigabe und Speicher.

**A.** Gebunden sind die heutigen Dateien ohne `repo.mk` und ohne den Quellsatz als Ganzes, dazu `gradle.properties`,
die Ausgabe von `make -n e2e-embedded` und die Treffer von `git grep -lE` mit den drei Ausdrücken aus `SPEC-542` a)
im Quellsatz `durchstich` an `HEAD`. Der Arbeitsbaum muss wie bisher sauber sein.

**B.** Feststellungen des Runners nach `SPEC-542` b) tragen einen eigenen Ausnahmetyp. Nur er löscht die Freigabe, und
nur bei zwei Gruppen. Auch ein Dienst mit unbekannten Grenzen gehört dazu, der heute als `ValueError` endet. Für c)
legt der Runner den `artifactDigest` des roten Laufs neben die Freigabe, sobald eine Gruppe einen Fall begonnen hat.
Bei gleichem Digest wählt `auto` seriell. Ein bestandener serieller Lauf mit diesem Digest löscht die Freigabe.
Beim Warten schreibt `book` den Grund einmal und danach nur, wenn die Art des Grundes wechselt.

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
- **Generator:** Die JVM leitet ihren Heap aus der Grenze ab: 256 MiB bei 1 GiB, 126 MiB bei 384 MiB. Das
  Referenzschema und seine Migration ergaben bei 384 MiB und 1 GiB bytegleiches DDL, Spitze 163 MiB.
- **Gradle:** Mit `-Xmx2g` und zwei Testprozessen zu je 512 MiB Heap passen die Obergrenzen nicht in 3 GiB. Im
  [Paarversuch](../../adr/belege/0239/messbericht-mix.md) erreichte der Scope mit einem Testprozess schon 2.963 MiB
  (`epair`). Deshalb übersetzt `durchstich.sh` alles, was der
  Testaufruf braucht, vorher in einem eigenen Gradle-Aufruf mit den bisherigen Einstellungen. Der Testaufruf
  bekommt `-Dorg.gradle.jvmargs="-Xmx512m -XX:MaxMetaspaceSize=384m -Dfile.encoding=UTF-8"`.
  Seine Rechnung: Client 110, Gradle 512 + 384 + 150, Testprozesse 2 × (512 + 200), zusammen 2.580 MiB. Es bleiben
  492 MiB für Kindprozesse der Tests. Die 150 und 200 MiB außerhalb von Heap und Metaspace sind Annahmen, die der
  Freigabelauf prüft. Gemessen sind 467 MiB für den Gradle-Prozess und 360 MiB für einen Testprozess.

**Speicherabbruch.** Bricht der Freigabelauf wegen Speicher ab, entsteht keine Freigabe. Bricht auch der serielle Lauf
ab, gelten wieder 4 GiB für dessen Gradle-Scope. Für zwei Gruppen ist der nächste Wert 4 GiB im Gradle-Scope, zusammen
9 GiB und mit Reserve 11 GiB. Er verletzt `SPEC-542` e) und geht vorher an den Auftraggeber.

| Satz | Probe und Erwartung | Rote Mutation |
|---|---|---|
| A. Tests heben nichts auf | `startprobe.py` am gestellten git-Baum: Test geändert, Test neu, `repo.mk` an anderem Target geändert. Zwei Gruppen | Ganzer Quellsatz oder `repo.mk` gebunden |
| A. Startumgebung hebt auf | Je einzeln geändert: `durchstich.sh`, Compose-Datei, Grenze in `TWO`, `gradle.properties`, Befehl des Targets, `DerivedSchemaProbe.kt`. Eine Gruppe, Abweichung genannt | Je Eingang aus `profile` entfernt |
| A. Neue Datei mit Prozessstart | Neue Testdatei mit `ProcessBuilder`, danach eine gebundene ohne den Ausdruck. Je eine Gruppe | Feste Dateiliste |
| B. Verstoß | Gemeinsamer Port, unbekannter Dienst, `oom_kill`, abweichende Fallmenge, Rest nach Abbau, je bei zwei Gruppen. Freigabe fehlt | Ausnahmetyp entfällt an der Stelle |
| B. Roter Test | Exit 1 nach Beginn der Gruppen. Freigabe bleibt, nächster Lauf gleichen Digests seriell. Grün löscht, rot und anderer Digest löschen nicht | Löschen bei jeder Ausnahme. Kontrolle ohne Wirkung |
| B. Ende beim Warten | `run` mit SIGTERM in `book`, einmal bei fehlendem Speicher, einmal bei belegtem Platz. Freigabe bleibt, kein Vermerk, Target nicht gestartet | `book` im Bereich, der löscht (heutiger Stand) |
| B. Ohne Aussage | Fehler vor Beginn der Gruppen, SIGTERM im Lauf, seriell rot ohne Vorlauf. Freigabe bleibt, kein Vermerk | Vermerk bei jedem Fehler |
| B. Grund beim Warten | Zu wenig Speicher, belegter Platz, wartender Abschluss, dann Wechsel. Je Grund eine Zeile, Speicher mit Bedarf und Bestand | Ausgabe entfernt. Zeile bei jeder Abfrage |
| C. Gleiche Grenzen | Werte aus Compose-Dateien, Skript und `DerivedSchemaProbe.kt` gleich den Profilen, `demand(TWO)` = 8 GiB, `demand(ONE)` = 5.760 MiB | Ein Wert auf den alten Stand |
| C. Getrennte Übersetzung | Im Freigabelauf übersetzt der Testaufruf nichts (alle `compile*` `UP-TO-DATE`) und läuft mit den JVM-Grenzen | Vorlauf entfernt |
| C. Freigabelauf | `qualify` mit Exit 0, `oom_kill` 0 je Einheit, gleiche Fälle, Spitzen im Messbericht | entfällt, Messung |

**Einmalige Freigabe.** Vor dem Review, am sauberen Lieferstand nach dem letzten Einbeziehen von `main`, einmal
`embedded.py qualify` nach der Bauanleitung. Der Lauf enthält eine vollständige serielle Ausführung und trägt damit auch
den Vorabtest. Er dauerte bisher 59 bis 70 Minuten ohne Wartezeit. Danach fährt die Closure `auto --closure` mit zwei
Gruppen. Er wiederholt sich nur, wenn sich bis dahin ein Eingang nach `SPEC-542` a) ändert. Nach der Übernahme gilt
die Freigabe für jeden Arbeitsbaum mit gleichen Eingängen, auch für die Abschlussläufe von slice-798, sobald der Zweig
`main` enthält.

## 4. Trigger

**Start** (`next` → `in-progress`). Das Review von Spezifikation und Plan ist ohne offenen Befund, der Zweig
`e2e-runner-in-rollen` liegt auf `main`, ein WIP-Platz ist frei. Die Übernahme liegt vor den Abschlussläufen von
slice-798.

- `in-progress` → `next`, wenn die getrennte Übersetzung die Build-Datei der Referenzanwendung ändern müsste.
- `in-progress` → `open`, wenn der Freigabelauf 8 GiB nicht trägt und der Auftraggeber über den Wert entscheiden muss.

## 5. Closure-Trigger

Die Freigabe liegt auf dem Rechner, und der Abschlusslauf von Embedded lief mit zwei Gruppen. Review und Verifikation
bestätigen §2. §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Der Testaufruf kommt mit 512 MiB Heap für Gradle nicht aus. Der Freigabelauf zeigt es.
  **Ausgang:** offen bis zur Closure.
- Eine Hilfsklasse außerhalb des Quellsatzes `durchstich` startet einen Dienst. Die Suche am Inhalt sieht sie nicht, ein
  Dienst unter dem Projektnamen fällt im Lauf auf. **Ausgang:** offen bis zur Closure.
- Ein auch seriell unsteter Test wird nach rotem Gruppenlauf in der Kontrolle grün und kostet eine Freigabe. Das folgt
  dem Re-Evaluierungs-Trigger von [ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md).
  **Ausgang:** offen bis zur Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Sub-Area.** Der Start von Embedded hat eigene Skripte, eine eigene Festlegung in `SPEC-542` und eigene Proben.

**Register.** `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` betrifft die Laufzeit,
`BEO-ALL/messung-unter-fremdlast` die Zeiten des Freigabelaufs. §3 vergleicht deshalb Fälle und Speicher, nicht Zeiten.

Alle berührten Sub-Areas GF nach den [Konventionen](../../../../harness/conventions.md).

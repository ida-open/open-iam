# ADR-0211: Lokale Stempel für die Prüfung der Build-Werkzeuge und der Dokumente

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** teilweise [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md), allein Nr. 3 für
`make build-tools-verify` und `make docs-check-host`.

**Bezug:** keine Anforderung des Lastenhefts; die Laufzeit der Gates ist ein Werkzeug der Entwicklung.

**Schärft:** [`SPEC-513`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6 Nr. 1, 3 und
10 und neu Nr. 11, [`SPEC-487`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 4

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Die Prüfungen von Umgebung und Versionen und die Dokuprüfung laufen in jedem `make gates`, auch wenn sich nichts
geändert hat ([ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 3). Die Werkzeugprüfungen laufen zudem vor
jedem einzeln gerufenen Gate, und der Push-Hook ruft die Dokuprüfung ein weiteres Mal.

**Vorgabe des Operators vom 2026-12-23:** Werkzeug- und Dokuprüfung bekommen Stempel. `solid-check`,
`process-proof-check`, `contract-test` und `architecture-check` sind nicht Teil dieser Entscheidung.

**Gemessen** am 2026-12-23 auf einem Rechner unter Last (1-Minuten-Last 22 bis 38), je drei Läufe, wo nicht anders
genannt. „Merkmal“ ist die Zeit, um festzustellen, ob sich etwas geändert hat.

| Prüfung | Dauer allein | Merkmal | Lohnt ein Stempel? |
|---|---|---|---|
| `make docs-check-host` | 7,2 bis 8,0 s | 0,11 bis 0,14 s | ja |
| `make build-tools-verify` | 2,6 bis 4,2 s (sechs Läufe) | 0,10 bis 0,18 s | ja |
| `make compose-pin-check` | 0,17 bis 0,19 s | mindestens ein `git ls-files` und die Prüfsummen derselben Dateien | nein |
| `make a-check-verify` | 0,08 bis 0,11 s für die Abfrage bei Docker | dieselbe Abfrage | nein |
| `make baseline-verify` | 0,02 bis 0,05 s | dieselben Prüfsummen | nein |
| `environment-check`, `environment-check-repo`, `d-check-verify` | je unter 0,1 s | nicht gemessen; liegt nahe an der Prüfung selbst | nein |

Einzeln gerufen dauern `make a-check-verify`, `make baseline-verify` und `make compose-pin-check` 1,5 bis 4,3 s. Das ist
nicht ihre eigene Zeit: `make` fährt davor `build-tools-verify`. Dessen Stempel macht auch sie schnell. Auf einem
ruhigeren Rechner dauerten Dokuprüfung und `build-tools-verify` 4,0 s und 1,3 s
([Messbericht](belege/0070/messbericht-selbsttest-stempel.md)).

## Entscheidung

Wir wählen **rechnerlokale Stempel für genau zwei Prüfungen**.

1. **Zwei Prüfungen, geschlossen:** `make build-tools-verify` und `make docs-check-host`. Jede andere Prüfung von
   Umgebung und Versionen fährt weiter immer, weil das Feststellen einer Änderung so lange dauert wie sie selbst.
2. **Lokal, nie eingecheckt.** Der Stempel liegt unter `.harness/state/` und gilt für einen Arbeitsbaum. Die Prüfung der
   Build-Werkzeuge ist eine Aussage über diesen Rechner; auf einem anderen wäre sie falsch. Ein eingecheckter Stempel
   der Dokuprüfung änderte sich mit fast jedem Commit und mit jedem Merge.
3. **Merkmal der Build-Werkzeuge:** Modus und Inhalt der Repo-Dateien, die die Prüfung liest oder ausführt; die
   geschlossene Liste führt die Spezifikation. Dazu je Werkzeugverzeichnis und für die Gradle-Distribution der
   aufgelöste Pfad und je Datei Name, Art, Rechte, Größe, Änderungszeit und Zeit der Statusänderung, und was
   `tools/repo/gradle.sh` in `.cache-gradle/` abweist. Ein ausgetauschtes, neues oder fehlendes Werkzeug lässt die
   Prüfung fahren.
4. **Merkmal der Dokumente:** Pfad, Modus und Inhalt jeder versionierten und jeder neuen, nicht ignorierten Datei des
   Arbeitsbaums, dazu die Prüfsumme des Programms d-check. Von Dateien unter `stempel/` zählen allein Pfad und Modus:
   Dokumente verlinken sie, lesen sie aber nicht, und jeder Gate-Lauf schreibt sie neu. Bewusst zählt der ganze Baum
   und keine Liste der gelesenen Dateien: Die Prüfung liest auch Makefiles und Konfiguration und prüft, ob
   verlinkte Dateien bestehen. Eine Liste könnte unvollständig sein.
5. **Übernahme:** Passt das Merkmal, endet die Prüfung mit Exit 0 und sagt, dass sie übernommen hat. Sonst fährt sie.
   Einen Stempel schreibt sie allein nach Exit 0 und nur, wenn das Merkmal nach dem Lauf dasselbe ist wie davor. Vor dem
   Lauf fällt der alte Stempel weg. Lässt sich das Merkmal nicht bilden, fährt die Prüfung und schreibt keinen.
6. **Eine Stelle, drei Aufrufer.** Der Stempel wirkt im Target. Damit nutzen ihn `make gates`, ein einzeln gerufenes
   Gate und der Push-Hook gleich, ohne dass der Hook sich ändert. `make docs-check` bleibt ungestempelt und ist der Weg,
   die Dokuprüfung auf jeden Fall zu fahren.
7. **Lockerung.** Das ist eine Lockerung nach `AGENTS.md` §3.6, und diese ADR ist die dort verlangte. Kein Gate
   entfällt; übernommen wird allein ein beobachtetes grünes Ergebnis mit gleichem Merkmal.

`AGENTS.md` §3.8 und `make stempel-check` betreffen allein `stempel/` und bleiben. Von Hand geschriebene Stempel muss
nach Vorgabe des Operators kein Lauf finden; das gilt auch hier.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — wie bisher, immer fahren | Kein neues Skript | Rund 10 bis 12 s je Lauf unter Last; dieselbe Dokuprüfung vor dem Commit und beim Push |
| **B — lokal, zwei Prüfungen (gewählt)** | Fast die ganze Ersparnis mit einem kleinen Skript | Ein neuer Arbeitsbaum fährt jede einmal |
| C — lokal, alle Prüfungen von Umgebung und Versionen | Eine Regel für alle | Bei fünf oder sechs Prüfungen ohne messbaren Gewinn, dafür je ein weiteres Merkmal, das falsch sein kann |
| D — eingecheckt wie `stempel/` | Ein anderer Rechner übernimmt auch | Für Werkzeuge falsch; für Dokumente ein Konflikt bei fast jedem Merge |
| E — Dokumente mit einer Liste der gelesenen Dateien | Übernimmt auch nach reiner Codeänderung | Die Liste muss jeder Änderung der Prüfung folgen; der Gewinn von 7 bis 8 s fällt in Läufen an, die ohnehin Tests fahren |

## Konsequenzen

- Positiv: Ändert sich nichts, sinken beide Prüfungen zusammen unter Last von 9,8 bis 12,2 s auf erwartet 0,2 bis 0,4 s.
  Erwartet ist gerechnet aus der Zeit der Merkmale, nicht am Gebauten gemessen.
- Positiv: Jedes einzeln gerufene Gate startet unter Last rund 2,5 bis 4 s früher.
- Positiv: Wer vor dem Commit `make docs-check-host` fährt und danach pusht, fährt die Prüfung nicht noch einmal: Ein
  Commit ändert den Inhalt nicht.
- Grenze: Jede Änderung an einer Datei außerhalb von `stempel/`, auch an Code, lässt die Dokuprüfung fahren.
- Negativ, akzeptiert: Unbemerkt bleibt ein Werkzeug, dessen Inhalt bei gleichem Namen, gleicher Größe und gleichen
  Zeiten wechselt, und eine Änderung an Systembibliotheken, die ein Werkzeug nicht mehr starten lässt. Der nächste Lauf,
  der das Werkzeug braucht, scheitert dann selbst.
- Negativ, akzeptiert: Unbemerkt bleibt, wenn allein eine von git ignorierte Datei wechselt, die ein Dokument verlinkt
  oder die d-check liest. Sie erreicht `main` nie; ein frischer Klon fährt die Prüfung ohne Stempel.
- Negativ: Die Probe der neuen Skripte dauert erwartet 3 bis 5 s. Gerechnet ist das aus rund 90 gestellten Aufrufen, die
  ohne Aufbau der Fälle 2,0 bis 2,3 s brauchten; am Gebauten gemessen ist es nicht. In jedem `make gates` zehrte sie
  einen großen Teil der Ersparnis auf. Sie ist deshalb ein Fixture-Satz mit eingechecktem Stempel,
  `fixtures-lokaler-stempel-probe`, und fährt nur nach einer Änderung an ihren Eingängen.
- Folgepflicht (Annahme): Text aus [Entwurf der Spezifikation](#entwurf-der-spezifikation) mit Zeile in der Historie;
  Vermerk der Teilablösung bei ADR-0070 im Index.
- Folgepflicht (Bau): siehe [Ort im Repository](#ort-im-repository).

## Ort im Repository

| Datei | Was |
|---|---|
| `tools/repo/lokaler-stempel.sh` (neu) | Merkmal bilden, vergleichen, schreiben; sonst nichts |
| `tools/repo/d-check-gestempelt.sh` (neu) | ruft das abgelegte d-check mit seinen Argumenten; ohne Argument über den Stempel |
| `tools/repo/build-tools-verify.sh` | fragt am Anfang den Stempel, schreibt ihn nach Exit 0 |
| `tools/repo/lokaler-stempel-probe.sh` (neu) | die Fälle der Fitness Function, Laufskript des Fixture-Satzes |
| `tools/repo/stempel.sh`, `tools/repo/stempel-probe.sh` | Eintrag des Satzes `fixtures-lokaler-stempel-probe` mit seinen Eingängen |
| `repo.mk` | `docs-check-host: private DCHECK_CARRIER := tools/repo/d-check-gestempelt.sh`; `make stempel-probe` ruft den dritten Satz |
| `harness/README.md` §Sensors, `harness/sensors/environment-check.md`, `harness/sensors/docs-check.md` | Übernahme, Grenze; Zeile `make stempel-probe` nennt den dritten Stempel |

`private` begrenzt den Wert auf das Rezept von `docs-check-host`; die Prüfungen davor behalten das echte Programm. Das
ist an einem kleinen Makefile mit der installierten Version von GNU Make erprobt. `harness/mk/doc-gate.mk` gehört dem
Werkzeug `ai-harness-init` und bleibt unverändert.

**Bündelung.** `repo.mk` und `tools/repo/stempel.sh` gehören zum Rahmen nach SPEC-513 Anm. 6 Nr. 3. Der Bau macht
deshalb alle Stempel einmal ungültig und löst die E2E aus. Ist er fertig, bevor der Bau von
[ADR-0210](0210-keine-stichprobe-ueber-gueltige-stempel.md) abschließt, gehen beide in dieselbe Übernahme auf `main`;
dann fällt dieser Preis einmal an. Sonst geht der Bau von [ADR-0210](0210-keine-stichprobe-ueber-gueltige-stempel.md)
allein und wartet nicht.

## Fitness Function

Alle Fälle laufen im Satz `fixtures-lokaler-stempel-probe` von `make stempel-probe` und damit in `make gates`, außer L12
in einem gestellten Repository mit gestellten Werkzeugen, ohne Netz und Docker. Ein Zähler im gestellten Programm
belegt, ob es lief.

| Nr. | Fall | Erwartet | Rote Mutation |
|---|---|---|---|
| L1 | Beide Prüfungen zweimal ohne Änderung | Der zweite Lauf startet das Programm nicht, Exit 0, Ausgabe nennt die Übernahme | der Vergleich trifft nie zu |
| L2 | Werkzeug: Datei mit anderer Größe; mit gleicher Größe und anderer Änderungszeit; mit gleicher Größe und zurückgesetzter Änderungszeit; Verweis zeigt auf ein anderes Verzeichnis; Datei fehlt; Programm ohne Ausführbit; Datei durch einen Verweis ersetzt | Die Prüfung fährt, je Fall | Größe, Änderungszeit, Zeit der Statusänderung, aufgelöster Pfad, Name, Rechte oder Art entfällt aus dem Merkmal |
| L3 | Je Repo-Datei der Liste ein geänderter Inhalt; `gradlew` ohne Ausführbit; in `.cache-gradle/` je ein Init-Skript und eine `gradle.properties`; `.cache-gradle` ist ein Verweis | Die Prüfung fährt, je Fall | je Eintrag: er entfällt aus dem Merkmal |
| L4 | Dokumente: Markdown geändert; `.d-check.yml` geändert; verlinkte Datei gelöscht; neue, noch nicht versionierte Datei; Datei umbenannt; Modus geändert | Die Prüfung fährt, je Fall | Merkmal allein aus HEAD; allein aus `*.md`; ohne Pfad; ohne Modus |
| L5 | Allein der Inhalt einer Datei unter `stempel/` geändert, danach dieselbe Datei gelöscht | Erst übernommen, dann gefahren | `stempel/` zählt mit Inhalt; `stempel/` entfällt ganz |
| L6 | Geänderte Datei wird committet, Inhalt gleich | übernommen | der Hash von HEAD geht in das Merkmal ein |
| L7 | Anderes Programm d-check bei gleichem Baum | Die Prüfung fährt | die Prüfsumme des Programms entfällt |
| L8 | Prüfung endet mit 1 und mit 2, danach noch einmal | Exit unverändert, kein Stempel, auch nicht der alte; der zweite Lauf fährt | Stempel vor dem Lauf geschrieben; Exit verworfen; alter Stempel bleibt |
| L9 | Eine Datei ändert sich, während die Prüfung läuft | Exit der Prüfung, kein Stempel | das Merkmal nach dem Lauf entfällt |
| L10 | Das Merkmal lässt sich nicht bilden | Die Prüfung fährt, ihr Exit gilt, kein Stempel | ein leeres Merkmal gilt als gleich |
| L11 | Stempel leer, abgeschnitten oder von der anderen Prüfung | Die Prüfung fährt | jeder vorhandene Stempel gilt |
| L12 | `make -n docs-check-host` im echten Baum | Die Ausgabe nennt für die Dokuprüfung den gestempelten Aufruf und für `d-check-verify`, das davor läuft, das abgelegte Programm | `private` entfällt; die Zeile in `repo.mk` entfällt |
| L13 | d-check mit einem Argument über den gestempelten Aufruf | Das Programm läuft mit dem Argument, kein Stempel | Argumente werden verworfen |

Die Mutationen zu Größe, Änderungszeit, Rechten und Art streichen zugleich die Zeit der Statusänderung: Diese wechselt
bei jeder solchen Änderung mit und hielte den Fall sonst allein.

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text.

**SPEC-513 Anm. 6 Nr. 1** — „Nie gestempelt sind die Prüfungen von Umgebung und Versionen, `make docs-check`,“ wird:

> Nie so gestempelt sind die Prüfungen von Umgebung und Versionen und die Dokuprüfung (für zwei davon gilt Satz 11),

**SPEC-513 Anm. 6 Nr. 1** — „`make stempel-probe` hat zwei, je Skript einen mit dessen Namen“ wird „`make stempel-probe`
hat drei, …“. Nach dem Eintrag zu `fixtures-integration-probe` neu:

> , und `fixtures-lokaler-stempel-probe`, die gestellten Läufe der lokalen Stempel (Satz 11) durch
> `tools/repo/lokaler-stempel-probe.sh`

**SPEC-513 Anm. 6 Nr. 3** — am Ende neu:

> Bei `fixtures-lokaler-stempel-probe`: das Laufskript `tools/repo/lokaler-stempel-probe.sh`, die Prüfer
> `tools/repo/lokaler-stempel.sh`, `tools/repo/d-check-gestempelt.sh` und `tools/repo/build-tools-verify.sh`, für die
> Bindung des Targets `Makefile`, jede `*.mk` der Wurzel und `harness/mk/*.mk`, und `tools/repo/stempel.sh`.

**SPEC-513 Anm. 6 Nr. 10** — „vor seinen beiden Sätzen“ wird „vor seinen Sätzen“.

**SPEC-513 Anm. 6 Nr. 11** — neu, nach Nr. 10:

> 11. **Lokaler Stempel:** `make build-tools-verify` und `make docs-check-host` übernehmen ihr letztes grünes Ergebnis,
>     solange ihr Merkmal gleich ist; weitere Prüfungen mit lokalem Stempel gibt es nicht. Der Stempel liegt unter
>     `.harness/state/`, wird nie versioniert und gilt allein für diesen Arbeitsbaum. Er ist keine Einheit nach Satz 1:
>     Die Sätze 2 bis 10 gelten für ihn nicht. Ein übernommenes Ergebnis ist `PASS` nach SPEC-121 Nr. 2 mit Herkunft,
>     kein `SKIPPED`: Beleg ist der beobachtete Lauf mit gleichem Merkmal. **Merkmal der Build-Werkzeuge:** Modus und
>     Inhalt von `tools/repo/build-tools-verify.sh`, dem Skript des Stempels, `tools/repo/tool-pins.txt`,
>     `tools/repo/gradle.sh`, `gradlew`, jeder Datei unter `gradle/wrapper/`, `gradle/jvm-targets.properties`,
>     `gradle.properties` der Wurzel und jeder Datei unter `.mvn/`, falls es sie gibt; je Verzeichnis eines Werkzeugs
>     aus `tools/repo/tool-pins.txt` und für die Gradle-Distribution der aufgelöste Pfad und je Datei darin Name, Art,
>     Rechte, Größe, Änderungszeit und Zeit der Statusänderung; dazu, ob `.cache-gradle` ein Verweis ist, und die Namen
>     von Init-Skripten und `gradle.properties` darin, die `tools/repo/gradle.sh` abweist. Liest die Prüfung eine
>     weitere Datei, kommt sie mit derselben Änderung in diese Liste. **Merkmal der Dokumente:** Pfad, Modus und Inhalt
>     jeder versionierten und jeder neuen, nicht ignorierten Datei des Arbeitsbaums, bei Dateien unter `stempel/` allein
>     Pfad und Modus, und die Prüfsumme des Programms d-check. **Ablauf:** Bei gleichem Merkmal endet die Prüfung mit
>     Exit 0 und nennt die Übernahme. Sonst entfernt sie den Stempel und fährt. Sie schreibt ihn allein nach Exit 0 und
>     nur, wenn das Merkmal nach dem Lauf dem davor gleicht. Lässt sich das Merkmal nicht bilden oder ist der Stempel
>     nicht lesbar, fährt sie; ihr Exit gilt unverändert. `make docs-check` übernimmt nie. **Grenze:** Unbemerkt bleiben
>     ein Werkzeug mit anderem Inhalt bei gleichem Namen, gleicher Größe und gleichen Zeiten, eine Änderung außerhalb
>     der Werkzeugverzeichnisse, etwa an einer Systembibliothek, und eine von git ignorierte Datei, die ein Dokument
>     verlinkt oder d-check liest.

**SPEC-487 Anm. 4** — nach „`make build-tools-verify` holt nichts aus dem Netz.“ neu:

> Bei unverändertem Merkmal übernimmt es sein letztes grünes Ergebnis (Anm. 6 Satz 11).

**Gelesen und unverändert:** SPEC-023, SPEC-286, SPEC-294 und SPEC-504 sagen, was die Dokuprüfung prüft, nicht, wann sie
fährt. SPEC-054 verlangt sie beim Push „grün“; ein übernommenes Ergebnis ist grün. SPEC-542 Anm. 10 Nr. 7 trifft
`repo.mk` und `tools/repo/stempel.sh` über den Rahmen.

**Historie, mit der Annahme:**

> | 2026-12-23 | Lokaler Stempel für `make build-tools-verify` und `make docs-check-host`: Bei unverändertem Merkmal
> übernehmen sie ihr letztes grünes Ergebnis; Fixture-Satz
> `fixtures-lokaler-stempel-probe` neu (SPEC-513 Anm. 6 Nr. 1, 3, 10 und 11, SPEC-487 Anm. 4) |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine der beiden Prüfungen ein Ergebnis übernahm, das beim Fahren auf demselben Stand rot ist (ein Fall, ohne
  gestellten Fehler; festgehalten im Beobachtungs-Register unter `BEO-ALL/eingang-eines-stempels-fehlt`);
- eine neue Version von d-check etwas außerhalb des Arbeitsbaums oder die Historie von git liest (festgehalten im Plan
  des Slice, der die Version hebt).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed | Entscheidung des Operators: Stempel für Werkzeuge und Dokumente; Befunde des Reviews eingearbeitet |
| 2026-12-23 | `Accepted` durch den Operator | Text in die Spezifikation übernommen |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0211`.

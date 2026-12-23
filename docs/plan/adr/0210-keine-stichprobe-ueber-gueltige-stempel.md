# ADR-0210: Keine Stichprobe über gültige Stempel

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** teilweise, je allein in den Sätzen aus [Umfang der Ablösung](#umfang-der-ablösung):
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 8 und die Zeile „Stichprobe“ der Fitness Function,
[ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md),
[ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0102](0102-teststufen-unit-integration-e2e.md) und
[ADR-0160](0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md).

**Bezug:** keine Anforderung des Lastenhefts; die Laufzeit der Gates ist ein Werkzeug der Entwicklung.

**Schärft:** [`SPEC-513`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6 Nr. 6, 9 und 10,
[`SPEC-542`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 4

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

`make test` übernimmt eine Einheit, deren Stempel zum Eingang passt. Trotzdem fährt jeder Lauf zwei solche Einheiten neu
([ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 8). Diese Stichprobe sollte drei Dinge finden: einen
Eingang, den der Hash nicht kennt, einen wackligen Test und einen von Hand geschriebenen Stempel.

**Anlass.** Am 2026-12-23 lief `make gates` auf `main` nach einem reinen Doku-Merge. 50 von 52 Einheiten wurden
übernommen. Die Stichprobe traf `fixtures-spec-abdeckung-selbsttest`; der Satz lief über sieben Minuten und war noch
nicht fertig, als der Lauf beendet wurde.

**Vorgaben des Operators vom 2026-12-23.** Von Hand geschriebene oder kopierte Stempel muss die Prüfung nicht abfangen.
Einen festen Punkt für die Stichprobe, etwa die Closure, braucht es nicht. Die Stichprobe wird sofort und dauerhaft
abgeschaltet; der Bau ist freigegeben.

**Was die Stichprobe kostet.** Ohne einen der langsamen Sätze wenig, mit einem davon Minuten: 239 s für
`fixtures-e2e-report-selbsttest`, 45 s für `fixtures-integration-probe`, 38 s für `fixtures-stempel-probe`
([Messbericht](belege/0070/messbericht-selbsttest-stempel.md), ein Lauf je Satz unter Fremdlast), dazu der Fall oben.
Die Auswahl hängt am Hash des Arbeitsbaums, deshalb zieht auch eine Änderung allein an der Doku eine neue Stichprobe.

**Was sie gebracht hat.** In den Closure-Notizen, im Beobachtungs-Register und in den Review-Berichten steht kein Fund,
den sie gemacht hätte. Der eine belegte fehlende Eingang (`gradle.properties` neben `gradlew`,
`BEO-ALL/eingang-eines-stempels-fehlt`) fiel im Code-Review auf. Die belegten wackligen Tests
(`BEO-ALL/flackernder-fall-unter-last`) sind keiner Stichprobe zugeschrieben. Ob ein Fund ohne Eintrag blieb, ist nicht
geprüft.

## Entscheidung

Wir wählen: **Ein passender Stempel wird immer übernommen. Kein Lauf fährt von sich aus eine Einheit, deren Stempel
passt.**

1. **Keine automatische Stichprobe.** `make test` und damit `make gates` fahren genau die Einheiten ohne passenden
   Stempel. Das gilt für Test-Tasks und Fixture-Sätze, an jedem Stand, auch an einer Closure.
2. **Der Handschalter bleibt, ohne Pflicht.** `STICHPROBE=<Kennung>[,<Kennung>]` fährt die genannten Einheiten trotz
   passendem Stempel, mit dem heutigen Ausgang: `PASS` ändert unter `stempel/` nichts; sonst fallen Stempel und Belege,
   und der Lauf endet mit Exit 1. Bei einer Testkit-Einheit zählt auch eine Abweichung ihres Berichts. Kein Gate, keine
   Closure und kein Slice verlangt den Schalter. Er bleibt, weil sein Ausbau größer wäre als die Entscheidung: Es
   entfällt allein die Wahl nach dem Hash.
3. **Lockerung.** Das ist eine Lockerung nach `AGENTS.md` §3.6, und diese ADR ist die dort verlangte. Kein Gate
   entfällt, keine Schwelle sinkt; es entfällt die laufende Gegenprobe des Hashes.
4. **Die Regel aus `AGENTS.md` §3.8 bleibt:** Einen Stempel schreibt allein der Lauf seiner Einheit. Es ändert sich
   allein, wer einen Verstoß findet: `make stempel-check` weist weiter Form und Zugehörigkeit ab, alles Übrige hält das
   Review.
5. **Nicht hier entschieden:** `make integration-test` fährt weiter eine Integrations- oder Generator-Einheit mit
   passendem Stempel ([ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 3); siehe [Offene Frage](#offene-frage).

## Was dadurch unentdeckt bleibt

| Fall | Hält bis | Fällt vorher auf durch |
|---|---|---|
| **Verdeckter Eingang:** Uhrzeit, absoluter Pfad, Zustand eines Werkzeugs oder eine Datei, die der Hash nicht kennt, macht eine Einheit rot | sich ein bekannter Eingang der Einheit ändert | `STICHPROBE`, Review |
| **Wackliger Test:** wurde einmal grün gestempelt | wie oben; dann fährt er und kann rot werden | wie oben |
| **Stempel von Hand** mit passendem Hash | wie oben | Review; muss nach Vorgabe nicht gefunden werden |

Bisher traf die Stichprobe eine bestimmte Einheit im Mittel nach 26 neuen Ständen (2 von 52). Ein bekannter Eingang
ändert sich zurzeit häufig: Vom 2026-12-17 bis zum 2026-12-23 änderten auf `main` je Test-Einheit 28 bis 68 Commits
ihren Stempel, je Fixture-Satz 5 bis 14. Ruht die Entwicklung an einem Modul, hält ein falsches `PASS` entsprechend
länger; das ist hingenommen.

Zwei Wege helfen **nicht**: Ein frischer Klon übernimmt dieselben Stempel, denn sie sind eingecheckt. Und ein E2E-Lauf
prüft die Komposition, nicht den Fall der Einheit. Contract-Tests des Release-Gates und E2E-Läufe werden weiter nie
übernommen.

## Umfang der Ablösung

Alles hier nicht Genannte gilt fort. „Handschalter“ meint `STICHPROBE` nach Nr. 2.

| Stelle | Ausgang |
|---|---|
| [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md), Leitsatz der Entscheidung, „mit einer rotierenden Stichprobe statt eines Volllaufs“ | die Stichprobe entfällt; einen Volllauf gibt es weiter nicht |
| ADR-0070 Nr. 8, „Jeder `make gates` fährt zusätzlich zwei Einheiten …“ bis „bleibt auf demselben gleich“ | abgelöst durch Nr. 1 und 2 |
| ADR-0070 Nr. 8, „Ist eine solche Einheit nicht `PASS` …“ | gilt fort, allein für den Handschalter |
| ADR-0070 Nr. 8, kein Volllauf; jede Einheit fährt nach einer Änderung an Hash-Funktion oder Rahmen | gilt fort |
| ADR-0070 §Konsequenzen: „nur die zwei Einheiten der Stichprobe“; „bis die Stichprobe die Einheit trifft“ samt „Trigger je ein Fund der Stichprobe“; „Bei N gestempelten Einheiten …“ | abgelöst durch Nr. 1 und [Was dadurch unentdeckt bleibt](#was-dadurch-unentdeckt-bleibt) |
| ADR-0070 Fitness Function, Zeile „Stichprobe (Nr. 8)“ | abgelöst durch die Fitness Function hier |
| ADR-0070 Trigger „die Stichprobe eine Einheit nicht `PASS` findet“ | abgelöst durch den ersten Trigger hier |
| [ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) Nr. 5, Fitness-Zeile „Stichprobe (Nr. 5)“ und Trigger dazu | gelten fort, allein für den Handschalter |
| ADR-0094 §Konsequenzen: „und in der Stichprobe“; „bis die Stichprobe die Einheit trifft (…)“ | abgelöst: Die Testkits fahren nur bei geändertem Eingang; ein von Hand geänderter Bericht hält, bis ein Eingang sich ändert |
| [ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 5 und Nr. 6, soweit nach [ADR-0160](0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md) noch gültig | gelten fort, allein für den Handschalter |
| [ADR-0102](0102-teststufen-unit-integration-e2e.md) §Umfang, Zeile „Nr. 8, Stichprobe: gilt für `make gates` unverändert“ | abgelöst durch Nr. 1 |
| ADR-0102 Nr. 3, Auswahl „wie ADR-0070 Nr. 8“ | gilt fort: Die Wahl nach dem Hash des Arbeitsbaums bleibt dort, bis die offene Frage beantwortet ist |
| [ADR-0160](0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md) Nr. 1, Grund „Die Stichprobe vergleicht sie schon Byte für Byte“ | abgelöst: Die Berichte der Testkit-Einheiten bleiben ohne Prüfsumme. Ein von Hand geänderter Bericht hält, bis ein Eingang sich ändert; nach Vorgabe des Operators muss ihn kein Lauf finden |
| ADR-0160 Nr. 2 | gilt fort, allein für den Handschalter |
| ADR-0160 §Konsequenzen: „wird `make coverage-check` rot, sobald die Stichprobe die Einheit trifft“; Schwankung, „je nachdem, ob die Stichprobe seine Einheit trifft“ | abgelöst: Beides tritt allein mit dem Handschalter ein; ohne ihn zählt bei passendem Stempel immer dieselbe Messung |

[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) überlässt die Stichprobe der ADR-0070 und ändert sich nicht.
Zwei ADRs zum Gradle-Daemon nennen sie auch, gelten aber nicht mehr.
[ADR-0111](0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) nennt `stichprobe` allein als Wert der
Herkunft; der Wert bleibt.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — wie bisher, zwei Einheiten je Lauf | Findet verdeckte Eingänge ohne Zutun, im Mittel nach 26 Ständen | Hält Läufe um Minuten auf, auch nach reiner Doku; kein belegter Fund |
| B — nur Einheiten unter einer Dauergrenze | Kein langer Ausreißer | Die langsamen Sätze werden nie geprüft; die Dauer je Einheit muss gemessen und gepflegt werden |
| C — nur bei geändertem Code oder Build | Reine Doku bleibt schnell | Hält gerade die Läufe auf, die ohnehin fahren; dieselben Ausreißer |
| D — einmal je Slice-Closure | Gegenprobe bleibt, außerhalb des Alltags | Bei 52 Einheiten vergehen im Mittel 26 Closures bis zum Treffer; vom Operator abgelehnt |
| **E — keine, Handschalter bleibt (gewählt)** | Ein passender Stempel spart immer; kleinster Umbau; bei passendem Stempel ist auch die Auswertung der Abdeckung gleich | Ein verdeckter Eingang hält, bis ein bekannter sich ändert |
| F — keine, auch kein Handschalter | Ein Begriff weniger | Umbau an Übernahme, Abschluss, Bericht und Proben; wer eine Einheit gezielt nachfahren will, muss ihren Stempel löschen |

## Offene Frage

**Soll auch `make integration-test` keine Einheit mit passendem Stempel mehr fahren?** Dieser Lauf liegt nicht in
`make gates`. Er fährt heute eine von fünf Einheiten zusätzlich, gegen eine Testumgebung in Docker.

- **Ja:** Dieselbe Regel überall. Ein Unterschied, der allein an Docker oder am Kernel liegt, fällt dann erst auf, wenn
  das Release die Einheiten ohne Stempel fährt oder ein Eingang sich ändert.
- **Nein:** Der Lauf bleibt, wie er ist, und dauert um eine Einheit länger. Die Dauer je Einheit ist nicht gemessen.

Empfehlung: Ja, als eigene Änderung. Der Grund ist derselbe wie hier, und das Release bleibt als Netz. Bis zur Antwort
gilt der heutige Stand.

## Konsequenzen

- Positiv: Mit lauter passenden Stempeln fährt `make test` keine Einheit. Die Ausreißer aus dem Kontext entfallen.
- Negativ, akzeptiert: die Fälle aus [Was dadurch unentdeckt bleibt](#was-dadurch-unentdeckt-bleibt). Grund: Vorgabe des
  Operators; kein belegter Fund; Eingänge ändern sich häufig.
- Negativ, einmalig: Der Bau ändert `tools/repo/stempel.sh`. Die Datei ist Eingang jeder Einheit, deshalb passt danach
  kein Stempel mehr, und jede Einheit fährt einmal, auch die Integrations- und Generator-Einheiten mit
  `make integration-test` und Docker.
- Unberührt: Die nie gestempelten Prüfungen fahren weiter. Den Trigger „länger als 60 s“ aus ADR-0070 entscheidet diese
  ADR nicht.
- Folgepflicht (Annahme): Text aus [Entwurf der Spezifikation](#entwurf-der-spezifikation) mit Zeile in der Historie;
  Vermerk der Teilablösung im ADR-Index bei ADR-0070, 0094, 0099, 0102 und 0160.
- Folgepflicht (Bau): `tools/repo/stempel.sh`, `tools/repo/stempel-probe.sh`, Kommentare in
  `tools/repo/stempel-kernprobe.sh`, `tools/repo/e2e-report.sh` und `tools/repo/gradle.sh`; dazu die Texte aus
  [Texte außerhalb der Spezifikation](#texte-außerhalb-der-spezifikation).

## Fitness Function

Alle Fälle laufen in `make stempel-probe` und damit in `make gates`. Rot macht einen Fall die genannte Mutation von
`tools/repo/stempel.sh`.

| Nr. | Fall | Erwartet | Rote Mutation |
|---|---|---|---|
| P1 | Mindestens drei Einheiten mit passendem Stempel, darunter ein Fixture-Satz, ohne `STICHPROBE` | Der Plan nennt jede `uebernommen`; die Ausgabe nennt keine Stichprobe und als übernommen die Zahl der stempelbaren; das Laufskript des Satzes startet nicht | Wahl nach dem Hash des Arbeitsbaums wieder eingesetzt |
| P2 | Eine und zwei Einheiten mit passendem Stempel, ohne `STICHPROBE` | wie P1 | der Zweig „bei höchstens zwei alle“ bleibt stehen |
| P3 | Zu P1 eine Datei unter `docs/` geändert | Plan gleich wie davor | wie P1 |
| P4 | `STICHPROBE` nennt einen Satz mit passendem Stempel | Allein er fährt; `PASS`, Stempel nicht neu geschrieben | die genannte Wahl wird übergangen |
| P5 | Nach P4 `make test` ohne `STICHPROBE`, danach der Satz | Der Satz wird übernommen | der Abschluss lässt die alte Wahl in `build/stempel/saetze` stehen |
| P6 | `STICHPROBE` nennt eine Einheit ohne passenden Stempel | Exit 2, kein Lauf | die Prüfung der Kennung entfällt |
| P7 | Handschalter, Laufskript endet mit 1 und mit 2; Bericht einer Testkit-Einheit weicht ab | Exit 1, Stempel und Belege entfernt | die Kernprobe-Mutation `rote-stichprobe-endet-mit-0`; der Vergleich des Berichts entfällt |
| P8 | `make integration-test` mit lauter passenden Stempeln | genau eine Einheit fährt | auch dort entfällt die Wahl |

P4, P7 und P8 gibt es schon; sie bleiben. P1 bis P3 ersetzen den Fall „Rotation“.

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text.

**SPEC-513 Anm. 6 Nr. 6** — der Absatz heißt neu:

> 6. **Übernahme:** Passt der Stempel einer Einheit (Satz 2), übernimmt ihr Lauf ihr Ergebnis; jede andere fährt. Von
>    sich aus fährt kein Lauf eine Einheit mit passendem Stempel; für die Einheiten nach SPEC-542 Anm. 10 gilt dessen
>    Nr. 4. **Stichprobe von Hand:** `STICHPROBE=<Kennung>[,<Kennung>]` nennt `make test` Einheiten mit passendem
>    Stempel, die trotzdem fahren; kein Gate und keine Closure verlangt das. Eine Kennung ohne passenden Stempel ist
>    Exit 2, ebenso eine nach SPEC-542 Anm. 10 Nr. 2 oder Nr. 8 b), deren Stichprobe `STICHPROBE_INTEGRATION` festlegt
>    (Anm. 10 Nr. 4). Das Target eines Fixture-Satzes läuft nach `make test`, rechnet seinen Hash selbst und fährt als
>    Stichprobe, wenn der letzte Lauf von `make test` ihn mit diesem Hash nennt; ein Lauf ohne `STICHPROBE` nennt
>    keinen. Ausgenommen von der Reihenfolge sind `make spec-abdeckung-selbsttest`, `make e2e-report-selbsttest` und
>    `make stempel-probe`: Sie ziehen `make test` nicht ein. Zieht ein anderes Ziel des Aufrufs es ein, wie in
>    `make gates`, laufen auch sie danach. Sonst übernehmen sie einen Satz allein bei gleichem Hash (Satz 7) und fahren
>    ihn als Stichprobe, wenn der letzte Lauf von `make test` im Arbeitsbaum ihn mit diesem Hash nennt. Ist eine Einheit
>    der Stichprobe `PASS`, bleibt ihre Beleggruppe byte-gleich liegen: Der Lauf schreibt weder Stempel noch
>    Berichtsdateien noch Messdatei neu. Weicht ihre frische Messung von der abgelegten ab, ist das kein Befund; die
>    Auswertung liest die frische (SPEC-537 Anm. 8 Nr. 3). Ein Lauf, in dem jeder Stempel passt und jede Einheit der
>    Stichprobe `PASS` ist, lässt `stempel/` damit unverändert. Ist eine Einheit der Stichprobe nicht `PASS`, entwertet
>    der Abschluss ihre geprüfte Beleggruppe, meldet die Einheit und ihren Stempel und endet mit Exit 1. Bei einer
>    Testkit-Einheit (Satz 2) entwertet er auch eine Byte-Abweichung eines der beiden Berichte. Für den Abschluss bei
>    Gradle-Exit ungleich 0 gilt die Behandlung der Beleggruppe nach Satz 5. Einen Volllauf gibt es nicht. Der Bericht
>    nennt je Einheit `gelaufen`, `stichprobe`, `uebernommen` oder `nicht stempelbar` mit Kennung, Hash und Ergebnis,
>    die Zahl der übernommenen unter den stempelbaren, die mit `STICHPROBE` genannten Einheiten und jeden gelöschten
>    Stempel mit Einheit und Grund.

**SPEC-513 Anm. 6 Nr. 9** — vier Änderungen, der Rest bleibt:

- „halten ein `PASS`, bis die Stichprobe die Einheit trifft oder sich ein Eingang ändert“ wird „halten ein `PASS`, bis
  sich ein Eingang der Einheit ändert oder `STICHPROBE` sie nennt (Satz 6)“.
- „Die Stichprobe ersetzt sie nicht; `make coverage-check` wird mit ihr rot, wenn …“ wird „Auch ein Lauf mit
  `STICHPROBE` ersetzt sie nicht; `make coverage-check` wird mit ihm rot, wenn …“.
- „Bis zur Stichprobe hält ebenso eine Befundmenge …“ wird „Ebenso lange hält eine Befundmenge …“.
- Neu am Ende: „Ein frischer Klon deckt keinen dieser Fälle auf, er übernimmt dieselben Stempel.“

**SPEC-513 Anm. 6 Nr. 10** — in der Grenze wird „findet erst die Stichprobe (Satz 6)“ zu „findet erst ein Lauf, in dem
der Satz trotz passendem Stempel fährt (Satz 6)“.

**SPEC-542 Anm. 10 Nr. 4** — zwei Änderungen:

- „gewählt nach dem Hash des Arbeitsbaums wie SPEC-513 Anm. 6 Satz 6“ wird „gewählt nach dem SHA-256 über Pfad, Art und
  Prüfsumme jeder Datei des Arbeitsbaums außer `stempel/`; auf demselben Stand bleibt sie gleich“. Die Regel stand
  bisher allein in SPEC-513.
- „`make gates` nimmt diese Einheiten nicht in seine Stichprobe; es bleibt …“ wird „`make gates` fährt diese Einheiten
  nicht; es bleibt …“.

**Gelesen und unverändert:** SPEC-513 Anm. 6 Nr. 1, 5, 7 und 8; SPEC-537 Anm. 8 Nr. 3 und Nr. 10; SPEC-542 Anm. 10
Nr. 10 und Nr. 11; SPEC-545 Anm. 12 Nr. 5. Sie nennen die Stichprobe als Wahl von Hand, als Wert der Herkunft oder die
der Integrationsstufe, und das trifft weiter zu.

**Historie, mit der Annahme:**

> | 2026-12-23 | Stempel: Ein passender Stempel wird immer übernommen, `make test` fährt von sich aus keine Einheit mit
> passendem Stempel mehr; `STICHPROBE` bleibt als Wahl von Hand, die Auswahl der Integrationsstufe steht jetzt dort
> (SPEC-513 Anm. 6 Nr. 6, 9 und 10, SPEC-542 Anm. 10 Nr. 4) |

## Texte außerhalb der Spezifikation

Diese Texte ändert der Bau im selben Commit wie das Skript, damit sie nie etwas anderes sagen als der Lauf.

**`AGENTS.md` §3.8, Durchsetzung** — neu:

> **Durchsetzung:** `make stempel-check` in `make gates` weist Stempel ohne Einheit, ohne `PASS` und mit fremdem Feld
> ab. Einen von Hand geschriebenen Stempel mit passendem Hash findet kein Lauf von sich aus; hier und darüber hinaus
> hält der Reviewer die Regel. Auflösungs-Trigger: Die ADR wird `Deprecated` oder abgelöst.

Der Auflösungs-Trigger tritt mit dieser Teilablösung nicht ein: ADR-0070 Nr. 7, die Quelle der Regel, bleibt.

| Datei | Was sich ändert |
|---|---|
| `harness/README.md` §Sensors | Zeile `make spec-abdeckung-selbsttest`: das Wort „Stichprobe“ entfällt; Bindung an diese ADR bei `make test` und `make stempel-probe`. Zeile `make integration-test` bleibt |
| `harness/sensors/test.md` | „und prüft eine Stichprobe“ entfällt; Ausgabe: Stichprobe allein mit `STICHPROBE` |
| `harness/sensors/stempel-check.md` | Grenze: Den von Hand geschriebenen Stempel findet kein Lauf von sich aus. Eine geänderte Messdatei mit nachgetragener Prüfsumme fällt allein auf, wenn `STICHPROBE` die Einheit nennt und ein Modul mit der frischen Messung unter seine Untergrenze fällt |
| `harness/sensors/coverage-check.md` | Grenze der von Hand geänderten Messdatei: „wenn die Stichprobe die Einheit trifft“ wird „wenn `STICHPROBE` die Einheit nennt“ |
| `harness/sensors/contract-test.md` | „Die Stichprobe in `make test` führt ausgewählte Einheiten erneut aus“ wird „Mit `STICHPROBE` führt `make test` die genannten Einheiten erneut aus“ |
| `harness/sensors/architecture-check.md`, `e2e-report.md`, `spec-abdeckung.md` | Der Satz fährt trotz passendem Stempel allein, wenn `STICHPROBE` ihn nennt. In `e2e-report.md` entfällt zudem, die Stichprobe dürfe Stempel neu schreiben |
| `harness/sensors/integration-test.md` | nur §Beispiele: wie die Zeile darüber, und „fällt erst mit der Stichprobe auf“ wird „fällt erst auf, wenn der Satz fährt“. Die Beschreibung der Stichprobe von `make integration-test` bleibt |
| `docs/plan/planning/observations/BEO-ALL/eingang-eines-stempels-fehlt/state.md` | Zusatz: Eine Einheit mit fehlendem Eingang gilt weiter als `PASS`, bis sich ein bekannter Eingang ändert; keine Stichprobe trifft sie mehr von selbst. `observation.md` bleibt, sie ist ab Anlage unveränderlich |
| `docs/developer/bauen-und-testen.md` | §Stempel der Test-Tasks: Nach einer Änderung allein unter `docs/` oder `spec/` fährt keine Einheit; `STICHPROBE` als freiwillige Wahl |

`.claude/commands/close-welle.md` nennt allein die Stichprobe von `make integration-test` und bleibt.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- auf einem committeten Stand ein passender Stempel eine Einheit deckte, die beim Fahren mit demselben Eingang rot ist
  (ein Fall, ohne gestellten Fehler; festgehalten im Beobachtungs-Register unter
  `BEO-ALL/eingang-eines-stempels-fehlt`, bei einem wackligen Test unter `BEO-ALL/flackernder-fall-unter-last`).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed | Entscheidung des Operators vom 2026-12-23: Stichprobe sofort und dauerhaft abschalten, Bau freigegeben |
| 2026-12-23 | `Accepted` durch den Operator | Befunde des Reviews vorher eingearbeitet |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0210`.

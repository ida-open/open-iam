# ADR-0160: Prüfsumme der Messdatei im Stempel und Übersetzung ohne Verlauf

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** teilweise, je allein in den Sätzen aus [Umfang der Ablösung](#umfang-der-ablösung):
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 7,
[ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) Nr. 2,
[ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 5 und eine Konsequenz.

**Bezug:** keine Anforderung des Lastenhefts; Stempel und Abdeckung sind Werkzeuge der Entwicklung, keine Zusage an den
Auftraggeber. [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md),
[ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)

**Schärft:** [`SPEC-513`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) (Anm. 6 Satz 2, 5, 6, 8
und 9), [`SPEC-537`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) (Anm. 8 Nr. 1, 2, 3, 6 und
10), [`SPEC-540`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) (Anm. 9 Nr. 4 und 7),
[`SPEC-542`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) (Anm. 10 Nr. 4),
[`SPEC-545`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) (Anm. 12 Nr. 2 c) und Nr. 3)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

[ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) legt neben den Stempel einer gemessenen
Einheit ihre Messdatei und nimmt an, dass gleicher Eingang gleiche Klassendateien ergibt. Zwei Fälle brechen das:

**A — Die Messung schwankt.** Dieselben Tests erreichen bei gleichem Eingang nicht in jedem Lauf dieselben Stellen
(Threads, Zeitgrenzen, zufällig erzeugte Schlüssel). Die Stichprobe schreibt die Messdatei nach Nr. 5 dort neu. Der
Gate-Nachweis deckt dann einen Arbeitsbaum, den kein Commit trägt; der Pre-Push-Hook weist den geprüften Commit ab.
Stellt der Lauf die Datei nach der Regel in Schritt 18 von `.claude/commands/implement-slice.md` wieder her, passt der
Nachweis nicht mehr.

**B — Die Übersetzung hängt am Verlauf.** Der erste Re-Evaluierungs-Trigger der ADR-0099 ist eingetreten: Eine Messdatei
mit passendem Hash trägt eine andere Klassen-Kennung als die übersetzte Klasse, und `make coverage-check` ist Exit 2.
Die [Probe](belege/0160/README.md) zeigt die Ursache: Übersetzt Kotlin inkrementell auf dem Stand eines älteren Commits
weiter, erzeugt es für eine unveränderte Quelle anderen Bytecode als eine frische Übersetzung. Ohne inkrementellen Lauf
weicht keine von 3893 Klassendateien ab.

## Entscheidung

1. **Prüfsumme im Stempel.** Der Stempel einer gemessenen Einheit nennt zusätzlich das SHA-256 über alle Bytes ihrer
   Messdatei. Fehlt die Angabe oder weicht sie ab, passt der Stempel nicht, und die Einheit fährt. Der Stempel jeder
   anderen Einheit trägt die Angabe nicht; dort ist sie ein Fehler. Die Berichte der Testkit-Einheiten bekommen keine
   Prüfsumme: Die Stichprobe vergleicht sie schon Byte für Byte.
2. **Die Stichprobe schreibt nichts unter `stempel/`.** Ist sie `PASS` und endet Gradle mit Exit 0, bleiben Stempel,
   Berichte und Messdatei byte-gleich. Ihre frische Messdatei liegt unter `build/`, die Herkunft nennt sie, und
   `make coverage-check` wertet sie aus. Eine Abweichung zur abgelegten ist kein Befund. Ist die Stichprobe nicht
   `PASS`, gilt
   [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 8 unverändert. Endet Gradle anders, gilt für ihre
   Beleggruppe die Regel jedes roten Laufs.
3. **`make stempel-check`** ist rot, wenn die Prüfsumme oder die Messdatei fehlt, die Prüfsumme abweicht oder an einer
   nicht gemessenen Einheit steht.
4. **Übersetzung ohne Verlauf.** Der Build übersetzt die Hauptquellen eines Projekts, wenn er sie übersetzt, ganz und
   ohne Zustand einer früheren Übersetzung. Belegt ist der Fehler für Kotlin; für Java gilt dieselbe Regel vorsorglich.
   Die Einstellung ist Eingang der Übersetzung: Ein `build/` aus der Zeit davor übersetzt der Build beim ersten Lauf
   neu. Ein Projekt, dessen Eingang gleich bleibt, übersetzt Gradle weiterhin nicht neu. Eine fremde Klassen-Kennung
   bleibt Exit 2.
5. **Formatversion bleibt.** Kein Stempel überlebt den Umbau: Die Hash-Funktion ist Eingang jeder Einheit
   ([ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4). Ein alter Stempel fällt außerdem an der fehlenden,
   ein neuer unter dem alten Skript an der unbekannten Angabe auf.
6. **Ort der Beschreibung.** Wann ein Stempel gilt und wie der Lauf entscheidet, legt die Spezifikation fest; sie nennt
   die Angaben von Stempel und Messdatei und verlangt den Aufbau der Formatversion. Zeilenfolge und Schreibweise stehen
   allein in `harness/sensors/stempel-check.md`. Die vier Zeilen, die
   [ADR-0115](0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) für den Stempel einer
   Integrationseinheit nennt, bleiben: Er ist nicht gemessen und trägt keine Prüfsumme.

## Umfang der Ablösung

Alles Übrige der drei ADRs gilt weiter.

| Stelle | Ausgang |
|---|---|
| [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 7, „mit Format-Version, Kennung, Eingangs-Hash und `PASS`“ | ergänzt durch Nr. 1: bei gemessenen Einheiten auch die Prüfsumme der Messdatei |
| [ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) Nr. 2, „Das Format des Stempels bleibt (vier Zeilen)“ | abgelöst durch Nr. 1, soweit die Testkit-Einheit gemessen ist |
| [ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 5, „Die genaue Form legt `SPEC-537` fest. Das Format des Stempels bleibt (vier Zeilen)“ | abgelöst durch Nr. 1 und Nr. 6 |
| ADR-0099 Nr. 5, „dessen Messdatei fehlt oder einen anderen Hash nennt“ | ergänzt durch Nr. 1: oder eine andere Prüfsumme hat |
| ADR-0099 Nr. 5, „schreibt ihr Lauf die Messdatei neu“ | abgelöst durch Nr. 2 |
| ADR-0099 §Konsequenzen, „Eine von Hand geänderte Messdatei mit passendem Hash hält, bis die Stichprobe die Einheit trifft …“ | abgelöst durch Nr. 1 bis 3 und das Negativ unten |

## Verglichene Alternativen

Zu A:

| Option | Pro | Contra |
|---|---|---|
| A1 — Der Hook duldet eine Abweichung der Messdatei | Kein Umbau der Stempel | Lockert den Hook: Der Nachweis deckt den gepushten Stand nicht mehr ganz; der Arbeitsbaum bleibt nach jedem Lauf geändert |
| A2 — Tests so ändern, dass jede Messung gleich ausfällt | Beseitigt die Ursache | Betrifft jeden Test mit Threads, Zeitgrenzen oder Zufallswerten; jeder neue kann die Schwankung zurückbringen, und nichts hält sie fern |
| A3 — Stichprobe schreibt nicht, ohne Prüfsumme | Kleinster Umbau | Eine geänderte oder beim Merge gemischte Messdatei mit passendem Kopf bliebe unbemerkt; bisher überschreibt die Stichprobe sie |
| **A4 — Prüfsumme, und die Stichprobe schreibt nicht (gewählt)** | Gleicher Eingang lässt den Arbeitsbaum unverändert; Stempel und Messdatei gehören nachprüfbar zusammen | Eine Angabe mehr im Stempel; einmal fahren alle Einheiten |
| A5 — Messdatei nicht mehr in Git | Kein geänderter Arbeitsbaum | Eine übernommene Einheit hätte in einem frischen Klon keine Messung; jeder Klon müsste sie fahren |

Zu B:

| Option | Pro | Contra |
|---|---|---|
| B1 — Bei fremder Kennung den Stempel entziehen und neu fahren | Kein Eingriff in den Build | Schriebe die Kennung einer Arbeitskopie nach Git; in jedem frischen Klon wäre sie wieder fremd |
| B2 — Kennung nicht mehr prüfen | Kein roter Lauf | Proben würden falschen Zeilen zugeordnet; Lockerung eines Gates |
| B3 — Wie bisher `build/` von Hand löschen | Kein Umbau | Der rote Lauf kommt wieder, bei jedem Betroffenen neu |
| **B4 — Übersetzung ohne Verlauf (gewählt)** | Stellt die Annahme der ADR-0099 her, statt ihren Bruch zu behandeln | Eine kleine Änderung übersetzt das ganze Projekt; Kosten siehe Konsequenzen |

## Konsequenzen

- Positiv: Sind alle Stempel passend und die Stichprobe grün, ist der Arbeitsbaum nach `make gates` derselbe wie vorher;
  der Nachweis gilt für den Commit, und der Hook bleibt, wie er ist. Die Regel zum Wiederherstellen der Messdatei in
  Schritt 18 entfällt mit dem Bau.
- Positiv: Mischt ein Merge ohne Treiber eine Messdatei, passt ihre Prüfsumme nicht, und die Einheit fährt. Mit Treiber
  bleibt bei Stempel und Messdatei dieselbe Seite; beide ändern sich nur noch gemeinsam.
- Negativ, akzeptiert: Wer Messdatei und Prüfsumme von Hand ändert, fällt an der Prüfsumme nicht auf, und die
  Stichprobe überschreibt die Datei nicht mehr. Grund: Die Änderung steht im Diff und ist nach `AGENTS.md` §3.8
  verboten; hebt sie ein Modul über seine Untergrenze, wird `make coverage-check` rot, sobald die Stichprobe die Einheit
  trifft, weil dann die frische Messung zählt.
- Negativ, akzeptiert: Der Wert eines Moduls kann zwischen zwei Läufen um die schwankenden Zeilen abweichen, je nachdem,
  ob die Stichprobe seine Einheit trifft. Grund: So ist es schon heute; der Bericht nennt die Herkunft je Einheit.
- Negativ: Einmal fahren alle Test-Einheiten, Fixture-Sätze, Integrations- und Generator-Einheiten, weil sich die
  Hash-Funktion ändert. Der Bau braucht deshalb auch `make integration-test`.
- Negativ: Ein geändertes Projekt übersetzt der Build ganz. In der Probe dauerte die Übersetzung vom alten auf den neuen
  Stand 101 s statt 80 s, ein Lauf ohne Änderung 21 s statt 17 s, je ein Lauf neben fremder Arbeit auf dem Rechner. Für
  eine kleine Änderung an einem einzelnen Projekt ist der Aufwand nicht gemessen. Gemessen sind allein die Hauptquellen.
  Bei frischer Übersetzung war der Lauf ohne Verlauf einmal 48 s schneller und einmal 28 s langsamer. Gilt die
  Einstellung auch für die Testquellen, kommt deren Mehrzeit hinzu.
- Negativ, akzeptiert: Zwei gleichzeitige Gate-Läufe in derselben Arbeitskopie sperrt nichts. Grund: `AGENTS.md` §6
  verbietet sie; einmal beobachtet, und sein Schaden, eine neu geschriebene Messdatei bei gleichem Eingang, entfällt mit
  Nr. 2.
- Folgepflicht (Spezifikation): die Stellen unter `Schärft`.
- Folgepflicht (Bau, zusammen mit der Spezifikation auf den Hauptzweig): Laufskript, Build, Proben,
  `harness/sensors/stempel-check.md` mit ihrer Zeile in `harness/README.md`, Schritt 18.
- Folgepflicht (bei Annahme): Der ADR-Index vermerkt die Teilablösung bei den drei ADRs.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Stempel-Prüfung | Rot bei fehlender, abweichender oder unzulässiger Prüfsumme | `make stempel-check` |
| Gestellte Läufe | Stichprobe mit abweichender Messung und `PASS`: `stempel/` byte-gleich, Herkunft nennt die frische Datei; geänderte Messdatei: Einheit fährt | `make stempel-probe` |
| Auswertung | Fremde Klassen-Kennung ist Exit 2; hängt die Übersetzung wieder am Verlauf, fällt es hier auf | `make coverage-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- `make coverage-check` nach dem Bau noch einmal eine fremde Klassen-Kennung bei passendem Stempel meldet (ein Fall;
  festgehalten im Beobachtungs-Register `docs/plan/planning/observations/`);
- `make gates` nach dem Bau bei lauter passenden Stempeln und grüner Stichprobe eine Datei unter `stempel/` ändert (ein
  Fall; ebenda);
- ein Modul wegen der Schwankung seiner Messung seine Untergrenze in einem Lauf hält und in einem anderen auf demselben
  Stand reißt (ein Fall; ebenda);
- [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) oder
  [ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) `Deprecated` wird oder ganz abgelöst
  wird.

## Belege

[`belege/0160/`](belege/0160/README.md): Übersetzung inkrementell gegen frisch, Schwankung der Messung bei gleichem
Eingang, Kosten der vollen Übersetzung.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-22 | Proposed | [`belege/0160/`](belege/0160/README.md) |
| 2026-12-23 | Accepted. Operatorfreigabe; Befunde F-1 bis F-6 des Reviews übernommen | [Review](../../reviews/2026-12-22-adr-0160-slice-486-review.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).

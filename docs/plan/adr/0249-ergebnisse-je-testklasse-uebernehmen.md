# ADR-0249: Ergebnisse je Testklasse der Integration aus ausgeführten Methoden übernehmen

**Status:** Accepted

**Datum:** 2027-01-01

**Autor:** Claude Code (Architect)

**Bezug:** [LH-QA-20](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[LH-QA-19](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md),
[ADR-0100](0100-jacoco-artefakte-allein-agent-und-core.md),
[ADR-0221](0221-ausnahme-nennt-den-aufloesenden-slice.md)

**Supersedes:** teils [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md),
[ADR-0101](0101-abdeckungsziel-allein-an-make-test.md),
[ADR-0102](0102-teststufen-unit-integration-e2e.md) und
[ADR-0213](0213-keine-stichprobe-bei-make-integration-test.md), allein in den Stellen nach §Umfang der Ablösung.

**Schärft:** [SPEC-513](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6 Nr. 1,
[SPEC-540](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 9 Nr. 1 und 3,
[SPEC-542](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 4, 5, 6, 12 und 13

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Der Operator hat feingranulare Stempel vorgegeben; der Kontext von
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) hält es fest. Gebaut sind Stempel je Gradle-Projekt. Ihr
Eingang ist die ganze Projekthülle: Jede Änderung an `blf-model`, `blf-api` oder dem Testkit fährt alle Testklassen der
Persistenz-Integration, auch wenn keine den geänderten Code benutzt.

Die feinere Form ist nie geprobt worden. [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) verwarf sie in
Option E mit dem Satz, eine Analyse je Klasse übersehe Reflexion und Ressourcen still. Das gilt für eine Analyse des
Quelltexts. Eine Sonde in der Test-JVM sieht dagegen, was lief, auch über Reflexion, und hält gelesene Dateien fest.

**Was es bringt** ([Belege](belege/0249/README.md)), gerechnet über 23 Slices aus knapp zwei Wochen, die die Hülle der
Persistenz änderten, aus der Aufzeichnung aller 46 Testklassen mit der gebauten Sonde; jede Testklasse zählt mit ihrer
Dauer in diesem Lauf bei mittlerer Last 12 bis 20, zusammen 212 s:

| | heute | mit Übernahme |
|---|---|---|
| Testklassen der Persistenz-Integration, im Mittel | 212 s | 49 s, 23 % |
| Ersparnis je solchem Slice und Lauf | — | 2,7 min; auf stark belastetem Rechner mit 330 s rund 4 min |
| alle 23 Slices, je ein Lauf | 81 min | 19 min |
| Slices, in denen keine Testklasse fährt | 0 | 16 von 23 |

Vier der 23 Slices führen alle oder alle bis auf eine Testklasse: zwei wegen des Schemas, zwei wegen einer Klasse, durch
die jede Transaktion geht. Die übrigen drei führen eine bis fünf Testklassen, je Slice 84 bis 100 s; davon sind 84 s die
Vertragsfälle, die eine einzige Testklasse bilden. Die Sonde kostete im vollen Lauf rund 9 % mehr Rechenzeit; in der
Laufzeit ging das in der Schwankung unter. Die Rechnung nimmt an, dass keine Initialisierung eine Klasse über ihren
Namen sucht; die Aufzeichnung unterschied das noch nicht. Zählte jeder dort geladene Name für alle, blieben 60 s (28 %).
Die Zeit für das Vergleichen der Eingänge ist nicht gemessen und fehlt; die Grenze nach §Übergang Nr. 3 schließt beides
ein.

**Ob es trägt:** In neun Läufen warf je eine Methode der Persistenz eine Ausnahme. Rot wurden jedes Mal genau die
Testklassen, die sie laut Aufzeichnung ausführen, zwischen einer und neun von 20. Das belegt geworfene Ausnahmen in
ausgeführten Methoden, an 20 der damals 44 Klassen. Fünf Testklassen liefen außerdem je allein in einer JVM: Keine
führte eine Methode aus, die ihr nach Nr. 3 berechneter Eingang nicht enthält. Die übrigen Arten belegt erst die
Freigabe.

## Entscheidung

Wir wählen **Einträge je Testklasse, deren Eingang die ausgeführten Methoden bestimmen, für die Integrationseinheiten**
(Option D).

1. **Aufzeichnung.** Eine eigene Sonde ruft am Anfang jeder Methode der Projekte eine Ablage. Sie fügt kein Feld und
   keine Methode hinzu und ändert keinen Rückgabewert. Gelesene Dateien hält sie dort fest, wo das JDK sie öffnet, also
   auch, wenn eine Bibliothek liest. Sie benutzt ASM in der Version, die `org.jacoco.core` mitbringt und deren Prüfsumme
   schon im Build steht; ein Artefakt kommt nicht hinzu.
2. **Pflichtlauf.** Ein Integrationslauf mit Aufzeichnung gilt an der Slice-Closure wie einer ohne, solange die Freigabe
   der Einheit gilt. Die Freigabe ist eine versionierte Datei mit Commit, Messwerten und den Prüfsummen von Sonde,
   Auswertung und der Liste einmaliger Arbeit der Integration. Passt sie nicht, sind Aufzeichnung und Übernahme aus; der
   Lauf sagt das und gilt wie heute. Ihre Belege liefern Läufe in einer Kopie mit eigener Ablage; sie gelten nicht als
   Pflichtlauf.
3. **Ebene und Eingang.** Eine Testklasse in der gemeinsamen JVM der Einheit. Ihr Eingang sind die ausgeführten
   Methoden, der Aufbau der benutzten Klassen und die gelesenen Ressourcen. Eine JVM lädt und initialisiert eine Klasse
   nur einmal. Wer das auslöste, sagt deshalb nichts darüber, wer sie braucht; es zählt, wer sie benutzt: wer sie lädt,
   ausführt, in einer ausgeführten Methode nennt oder über ihren Namen sucht, über die ganze Kette der Typen. Der Aufbau
   einer Klasse und was in ihrer Initialisierung lief, zählt für jede Testklasse, die sie benutzt, und nicht für die
   übrigen. Dass die Suche nach Testklassen eine Klasse lud, zählt nicht. Dazu kommt ein gemeinsamer Eingang aus dem,
   was bei der Test-JVM und der Testumgebung ankommt, auch was vorher aus dem Stand erzeugt wird.
4. **Begründung je Klasse.** Jede gelaufene Klasse nennt die geänderte Stelle oder einen der sechs Gründe unten, warum
   ihr Eingang nicht bestimmbar ist. Einen Auffanggrund gibt es nicht; ein Unterschied ohne Grund beendet den Lauf mit
   Exit 2, und nichts wird übernommen. Dauerhafte Ausnahmen stehen mit Ursache und offenem Slice, der sie auflöst
   ([ADR-0221](0221-ausnahme-nennt-den-aufloesenden-slice.md)), in einer Liste, die leer beginnt und die ein Gate prüft.
5. **Ablage und Nachweis.** Einträge liegen außerhalb von Arbeitsbaum und git, je Rechner und Benutzer. Der eingecheckte
   Stempel der Einheit bleibt der Nachweis; er entsteht, wenn jede Klasse gelaufen oder übernommen ist. Der Bericht
   nennt, ob Aufzeichnung und Übernahme an waren und welche Klassen übernommen sind.
6. **Roter Lauf.** Seine bestandenen Klassen bekommen Einträge. Eine Klasse, die bei gleichem Eingang erst rot, dann
   grün war, ist `WECHSELND` und bekommt keinen, bis sich ihr Eingang ändert. Ein Ausfall der Testumgebung zählt nicht
   als Ergebnis einer Klasse.
7. **Volle Läufe.** An Welle-Closure, Release-Kandidat und Release fahren diese Einheiten alle Klassen, ohne Stempel,
   Einträge und Aufzeichnung. `make stempel-check` weist dort einen Nachweis mit Aufzeichnung oder Übernahme ab.
   Widerspricht ein Ergebnis einem Eintrag, endet der Lauf rot und löscht alle Einträge der Einheit.
8. **E2E als eigener Schritt.** `make e2e-embedded` und die Keycloak-E2E übernehmen nach dieser ADR nichts. Die
   Aufzeichnung läuft dort allein auf ausdrücklichen Aufruf und liefert Messwerte. Der Operator entscheidet den Schritt
   auf ihnen gesondert; eine Folge-ADR hält ihn fest. Auch dort ist die gesamte Zeit mit Übernahme die Grenze.

### Wann ein Eingang nicht bestimmbar ist

| Grund | Ursache | Weg, ihn bestimmbar zu machen |
|---|---|---|
| `NEU` | Die Testklasse hat noch keinen Eintrag | ein Lauf |
| `NICHT-BESTANDEN` | Ihr letztes Ergebnis ist nicht `PASS` | Fehler beheben, ein Lauf |
| `WECHSELND` | Bei gleichem Eingang gab es `PASS` und Fehlschlag; das Ergebnis hängt an etwas, das die Aufzeichnung nicht zeigt, etwa Zeit oder Last | Ursache beheben; mit geändertem Eingang endet der Grund |
| `UNGUELTIG` | Der Eintrag ist beschädigt oder aus einer anderen Fassung, oder die Sonde konnte eine Klasse nicht vorbereiten | ein Lauf; beim Fehler der Sonde deren Korrektur |
| `KIND-UNVOLLSTAENDIG` | Die Testklasse startet eine weitere JVM, deren Aufzeichnung fehlt; in der Integration tut das heute keine | die weitere JVM mit der Sonde starten; ein Lauf |
| `DATEI` | Die Test-JVM liest eine Datei des Arbeitsbaums außerhalb des Klassenpfads, selbst oder über eine Bibliothek | Datei als Ressource bereitstellen |

### Wann eine Änderung alle Klassen trifft

| Gegenstand | Warum alle | Enger als heute |
|---|---|---|
| Erzeugtes Schema | Welche Tabelle eine Testklasse berührt, ist nicht aufgezeichnet | Es zählt das Erzeugte, nicht der erzeugende Code |
| Argumente und Umgebung der Test-JVM | Sie gelten für die ganze JVM | Es zählt, was ankommt; eine Build-Datei ohne Wirkung zählt nicht |
| Fremde Bibliothek | Die Sonde zeichnet nur Methoden der Projekte auf | Ein JAR, aus dem keine Klasse geladen wurde, zählt nicht |
| Dienst der Compose-Datei | Jede Klasse der Einheit benutzt ihre Testumgebung | nein |
| JDK, Betriebssystem, Architektur | Jede Klasse läuft darauf | nein |

In den 23 ausgewerteten Slices kam davon allein das Schema vor: zwei Slices, 9 der 23 Punkte Restzeit. Eine
gewöhnliche Ressource zählt nur für die Klassen, die sie lesen; eine, die in einer Initialisierung gelesen wird, für
alle, weil die Sonde die lesende Klasse nicht festhält.

## Übergang

Eine Einheit bekommt ihre Freigabe, wenn vier Bedingungen erfüllt sind. Keine verlangt, künftige Slices abzuwarten.

1. **Reihenfolge.** Ein voller Lauf in umgekehrter Reihenfolge der Testklassen ordnet jeder Testklasse dieselben
   Methoden zu, einmalige Arbeit eingerechnet.
2. **Eingebaute Fehler.** Je Art der Änderung mindestens einer, darunter ein falscher Spaltentyp im Schema, ein
   Diensteintrag, ein Aufruf über Reflexion, ein neuer Überschreiber und einer in einer Hilfe für einmalige Arbeit. Die
   Liste steht fest, bevor die Auswahl gebaut ist. Jeder macht im vollen Lauf mindestens eine Klasse rot, sonst wird er
   ersetzt. Der Lauf mit Übernahme meldet dieselben Klassen rot. Startet keine Testklasse der Einheit eine JVM, belegt
   allein eine gestellte Testklasse in der Probe den Kindprozess; ein eingebauter Fehler darin gehört zum Schritt zu
   E2E.
3. **Gesamtzeit statt Mehrzeit.** Über die abgeschlossenen Slices, die die Einheit auslösten, beträgt je Einheit die
   Summe der Laufzeiten mit Übernahme höchstens die Hälfte der vollen Läufe ohne Aufzeichnung. Aufzeichnen, Vergleichen,
   Auf- und Abbau zählen mit. Drei Slices davon sind gefahren, die übrigen gerechnet. Eine eigene Grenze für die
   Mehrzeit der Sonde gibt es nicht: Sie steht in dieser Summe.
4. **Unbestimmte Eingänge.** Klassen, die allein wegen `WECHSELND`, `UNGUELTIG`, `KIND-UNVOLLSTAENDIG`, `DATEI` oder
   einer Ausnahme laufen, brauchen höchstens 2 % der Klassenzeit des vollen Laufs.

Hält eine Einheit Nr. 3 oder 4 nicht, bleibt es für sie beim Stempel je Projekt, und der Operator entscheidet auf den
Messwerten.

## Was damit gelockert wird

Das sind Lockerungen nach `AGENTS.md` §3.6; diese ADR ist die dort verlangte. Der Operator entscheidet jede mit der
Annahme.

- **Übernahme trotz geänderter Hülle.** Heute gilt ein Ergebnis nur bei gleicher Hülle des Projekts. Künftig gilt es
  auch, wenn sich darin Code ändert, den die Testklasse nicht ausführte.
- **Einträge aus einem roten Lauf.** Heute muss die Einheit in einem Lauf ganz bestehen. Künftig zählen die bestandenen
  Klassen weiter, während die rote korrigiert wird.
- **Pflichtlauf mit Sonde.** Jeder Lauf der freigegebenen Einheit zeichnet auf, auch der an der Slice-Closure; er läuft
  damit nicht mehr mit unveränderten Klassen. Ein zeitabhängiger Fehler, den die Sonde verdeckt, fiele erst im vollen
  Lauf ohne sie auf.

**Ein Fehler, der durchrutscht:** Ein Wert entsteht beim ersten Zugriff und bleibt in der JVM, etwa in einer selbst
geschriebenen Ablage, die nicht in der Liste einmaliger Arbeit steht. Testklasse A bildet ihn, Testklasse B benutzt ihn
nur. Ändert sich die Methode, die ihn bildet, fährt A, B wird übernommen. Ist der Wert nur für B falsch, bleibt das
grün. Ebenso bleibt ein Fehler unbemerkt, der nur in einer bestimmten Reihenfolge der Testklassen auftritt, oder einer,
der daran hängt, ob es eine Datei des Arbeitsbaums gibt. Dasselbe gilt für eine Initialisierung, die einen Zustand
außerhalb ihrer Klasse ändert, etwa einen Eintrag in einem gemeinsamen Verzeichnis, und nicht in der Liste steht. Das
findet der volle Lauf der Welle-Closure, wenn die Klasse dort rot wird; bis dahin liegt es auf `main`.

Dass ein Eingang fehlt, ist schon bei den groben Stempeln vorgekommen; das Register führt es unter
`BEO-ALL/eingang-eines-stempels-fehlt`.

## Umfang der Ablösung

Alles hier nicht Genannte gilt fort.

| Stelle | Ausgang |
|---|---|
| [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) §Alternativen, Option E, Teil „Test-Impact je Testklasse“ | abgelöst für die Integration; entfernter Cache und CI-Runner bleiben verworfen |
| [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 1, kein übernommenes Ergebnis für Tests mit Testumgebung | für Integrationseinheiten um die Einträge ergänzt; für E2E gilt es fort |
| [ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) Nr. 5, allein die Begründung „weil er sie mit Agent fährt“ | gilt nur für den Agenten von JaCoCo; dass der Messlauf die Pflichtläufe nicht ersetzt, gilt fort |
| [ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 2, Eingänge a) bis e) des Stempels | gelten für den eingecheckten Stempel fort; für die einzelne Testklasse tritt ihr Eintrag nach Nr. 2 bis 6 hier hinzu |
| [ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 2, „Den Stempel schreibt allein der Lauf der Einheit nach beobachtetem `PASS`“ | ergänzt: Beobachtet ist auch das `PASS` einer übernommenen Klasse in ihrem früheren Lauf |
| [ADR-0213](0213-keine-stichprobe-bei-make-integration-test.md) Nr. 1, „auch an der Closure einer Welle“ | abgelöst für Einheiten, die Einträge benutzen: Sie fahren dort ohne Stempel (Nr. 7). Für alle übrigen gilt es fort |
| [ADR-0213](0213-keine-stichprobe-bei-make-integration-test.md) Nr. 2, von Hand genannte Einheit | ergänzt: Sie fährt alle Klassen ohne Einträge; ein Widerspruch löscht auch diese |

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Stempel je Projekt beibehalten | Kein neuer Code; grober Eingang irrt selten | Jede Änderung in der Hülle fährt die ganze Integration |
| B1 — JaCoCo als Sonde | Schon im Build | Verzeichnet keine Methode, deren erster Aufruf eine Ausnahme wirft ([Belege](belege/0249/README.md)); fügt Feld und Methode hinzu, die Reflexion sieht |
| B2 — Eingang aus Quelltext oder Bytecode ableiten | Kein Aufzeichnen | Übersieht Reflexion; nimmt alles Erreichbare auf, auch wenn es nie läuft |
| C — geladene Klassen, eigene JVM je Testklasse | Einfache Aufzeichnung | Die Persistenz teilt eine Testumgebung mit 16 Vorlagen-Datenbanken; je JVM entstünde sie neu |
| **D — ausgeführte Methoden und Aufbau, gemeinsame JVM (gewählt)** | Kleinster Eingang, der Reflexion sieht; kein zusätzlicher Start | Einmalig gebildete Werte sind schwerer zuzuordnen; eigener Code für Aufzeichnung und Auswertung |
| D1 — wie D, aber Suche und Initialisierung zählen für alle Testklassen | Keine Zuordnung nötig | Jede neue Testmethode und jede neue Methode eines Speichers fährt alle 46 Testklassen; im Mittel 65 statt 49 s |
| E — wie D, aber eingecheckt | In jedem Klon vorhanden | Lange Listen je Klasse in git; bei parallelen Zweigen ständige Konflikte |
| F — wie D, sofort auch für E2E | Trifft den längsten Lauf | Hochgerechnet bleiben rund zwei Drittel der Zeit, mit der Mehrzeit der Versuchssonde bis zu vier Fünftel; zu unsicher vor den ersten Messwerten |

## Konsequenzen

- Positiv: im Mittel 2,7 Minuten weniger je Slice und Lauf, der die Hülle der Persistenz ändert, unter starker Last rund
  vier; gerechnet, nicht gefahren. Jede gelaufene Testklasse nennt ihren Grund.
- Negativ: Der große Posten bleibt: `make e2e-embedded` dauert mit zwei Gruppen 17 bis 20 Minuten und wird hierdurch
  nicht kürzer.
- Negativ: Die Integration ist an der Welle-Closure wieder ganz zu fahren, je nach Last vier bis sechs Minuten je
  Welle.
- Negativ: Der Stempel einer Einheit kann Klassen enthalten, die in einem früheren Lauf bestanden. Ein anderer Klon
  sieht das im Bericht, nicht im Stempel.
- Folgepflicht: `AGENTS.md` §3.8 und die Sensor-Beschreibung der Integration nennen die Übernahme je Klasse.
- `make test` bekommt keine Einträge: Der Lauf der Unit-Tests ist zu kurz, um den Aufwand zu tragen.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Proben ohne Docker | Je Grund, auch `WECHSELND`, ein Fall, der fährt, und einer, der übernimmt; ein nur über Reflexion benutzter Typ trifft jede Klasse, die ihn benutzt; kein Eintrag nach Rot, Abbruch, geändertem Eingang, Probelauf oder Ausfall der Testumgebung; eine Initialisierung, auch ein `by lazy` an `object`, `companion object` oder Dateiebene, zählt für jede Klasse, die sie mittelbar benutzt, und für keine andere; eine Methode der Liste zählt auch innerhalb einer Initialisierung für jede; Unterschied ohne Grund ist Exit 2 | `make aufzeichnung-probe` |
| Gleiche Ergebnisse mit und ohne Sonde | Bestandene, rote und übersprungene Fälle; Aufzählen von Feldern und Methoden liefert dasselbe | `make aufzeichnung-probe` |
| Freigabe | Geänderte Sonde: Aufzeichnung aus, Stempel entsteht wie heute; Nachweis mit Aufzeichnung an der Welle-Closure abgewiesen; ein Freigabelauf lässt Stempel und Einträge des Benutzers unverändert | `make aufzeichnung-probe` |
| Liste der Ausnahmen | Zeile ohne Ursache oder offenen Slice, mit unbekannter Klasse oder unbekanntem Grund und doppelte Zeile sind Exit 2 | Gate in `make gates`; der offene Slice auch in `make docs-check-host` |
| Gegenprobe im vollen Lauf | Nr. 7 | `make integration-test` an der Welle-Closure |

Rote Mutationen: Der Aufbau zählt allein bei der ladenden Testklasse; die Kette der Typen endet nach einer Stufe; eine
Initialisierung zählt allein bei Testklassen, die eine Methode der Klasse ausführen; was sie mittelbar auslöst, zählt
nicht; eine in ihr über den Namen gesuchte Klasse zählt nicht für alle; ein Eintrag der Liste zur einmaligen Arbeit
fehlt; das erzeugte Schema fehlt im Eingang; ein Probelauf schreibt einen Eintrag; eine erloschene Freigabe gilt weiter;
ein Ausfall der Testumgebung macht Klassen `WECHSELND`; die Sonde fügt ein Feld hinzu.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine Gegenprobe nach Nr. 7 einen Widerspruch findet (Messort: Ergebnis der Welle-Closure);
- der erste Bericht einer Welle mit Übernahme zeigt, dass mehr als die Hälfte der Klassenzeit trotzdem fuhr (Messort:
  Summen je Grund, zusammengefasst in der Closure-Notiz der Welle);
- die Liste der dauerhaften Ausnahmen eine Zeile bekommt.

## Belege

[`belege/0249/`](belege/0249/README.md)

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2027-01-01 | Proposed | Vorgabe des Operators zu feingranularen Stempeln |
| 2027-01-01 | Accepted | Entscheidung des Auftraggebers samt den zugehörigen Spezifikationstexten; Review `2027-01-01-adr-0249-review` mit Nachschau, dessen Befunde vor der Annahme eingearbeitet sind |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**. Spätere Korrekturen oder Schärfungen
entstehen als neue ADR mit `Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md` §Hard Rule für Accepted-ADRs).

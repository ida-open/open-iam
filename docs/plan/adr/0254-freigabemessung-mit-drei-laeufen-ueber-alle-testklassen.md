# ADR-0254: Freigabemessung der Übernahme mit drei Läufen über alle Testklassen

**Status:** Accepted

**Datum:** 2027-01-02

**Autor:** Claude Code (Architect)

**Bezug:** [LH-QA-19](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[LH-QA-20](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md),
[ADR-0252](0252-e2e-ergebnisse-je-testklasse-uebernehmen.md)

**Supersedes:** teils [ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md) und
[ADR-0252](0252-e2e-ergebnisse-je-testklasse-uebernehmen.md), allein in den Stellen nach §Umfang der Ablösung.

**Schärft:** [SPEC-542](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 12 und 13

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Bevor ein Lauf Ergebnisse einzelner Testklassen übernimmt, belegt eine Freigabemessung, dass die Auswahl keine
betroffene Klasse überspringt. [ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md) und
[ADR-0252](0252-e2e-ergebnisse-je-testklasse-uebernehmen.md) verlangen dafür je eingebautem Fehler einen vollen Lauf
und einen mit Auswahl. Bei zwölf Fehlern und 100 Testklassen sind das für `make e2e-embedded` mindestens 14 Läufe über
alle Klassen zu 50 bis 56 min, also 12 bis 13 Stunden. Der Operator hat diese Zeit nicht und verlangt höchstens etwa
drei solche Läufe. Die Persistenz der Integration braucht nach denselben Regeln 40 Läufe zu rund 6 min, also 4 Stunden.

**Gemessen** am 2027-01-02 in Vorläufen auf einem älteren Stand als dem der Freigabe, auf einem Rechner mit Fremdlast:

| Lauf | Dauer |
|---|---|
| E2E, alle 100 Klassen, mit Aufzeichnung | 3.358 s |
| E2E, keine Klasse fährt (Übersetzen, Schema, Auswahl) | 69 bis 142 s |
| E2E, drei kurze Klassen | 108 bis 120 s; 256 s nach einer Änderung an der Engine |
| Persistenz, alle 46 Klassen, mit Aufzeichnung | 342 und 378 s |

Kurze Läufe der Persistenz sind nicht gemessen; angenommen sind 2 bis 4 min.

**Woran die heutige Messung Zeit verliert.** Der volle Lauf je Fehler fährt auch die Klassen, die die Auswahl ohnehin
fahren lässt. Über das Überspringen sagen sie nichts: Eine Klasse zu viel zu fahren kostet Zeit, verdeckt aber keinen
Fehler. Gefragt sind allein die übersprungenen Klassen, und die sind grün, wenn die Auswahl stimmt. Grüne Klassen
verdecken einander nichts, deshalb dürfen mehrere Fehler zugleich eingebaut sein.

## Entscheidung

Wir wählen **zwei Läufe am unveränderten Stand und einen dritten, auf wenige Teile verteilten, in dem jede Testklasse
einmal mit allen Fehlern fährt, bei denen die Auswahl sie übersprang** (Option D).

1. **Reihenfolge.** Ein Lauf über alle Klassen vorwärts, dessen Einträge die übrige Messung benutzt, und einer
   rückwärts. Ein zweiter vorwärts fährt nur, wenn eine Abweichung anders nicht erklärt ist. Muss eine Klasse ohne
   Vorgängerin fahren, fährt sie allein, in frischer Testumgebung am selben Stand. Nennt diese Aufzeichnung eine andere
   oder weitere Klasse, zählt sie nicht. Der Messbericht sagt je so erklärter Methode, warum sie keine einmalige Arbeit
   ist.
2. **Auswahl je Fehler berechnen, ohne Testlauf.** Nennt jede Klasse den erwarteten Grund, ist der Fehler damit belegt:
   Übersprungen wird keine. Mehrere solche Fehler teilen eine Berechnung, wenn jede Klasse jeden Grund nennt.
3. **Wirkung.** Jeder andere Fehler fährt mit Auswahl und wenigen der ausgewählten Klassen; mindestens eine ist rot.
   Sonst wird er ersetzt.
4. **Übersprungene Klassen.** Jede Klasse fährt einmal, ohne Einträge und ohne Aufzeichnung, mit genau den Fehlern, bei
   denen die Auswahl sie übersprang. Klassen mit derselben Menge fahren in einem Lauf, einem *Teil*. Erwartet ist
   überall `PASS`. Beispiel: Die Auswahl überspringt Klasse K bei den Fehlern 1, 2 und 4 und wählt sie bei 3. K fährt
   mit 1, 2 und 4. Vor jedem Teil wird die Auswahl an dessen Stand berechnet: Jeder Fehler des Teils erscheint bei
   mindestens einer Klasse als Grund mit Gegenstand, und jede Klasse des Teils ist übersprungen. Sonst zählt der Teil
   nicht. Ohne diese Berechnung wäre auch ein Teil grün, in den ein Fehler gar nicht eingebaut ist.
5. **Ein roter Teil** fährt noch einmal, gleich bis auf die Fehler: ohne sie. In einem Teil fahren nur Klassen, die bei
   allen seinen Fehlern übersprungen waren; keine dürfte geänderten Code ausführen. Daraus folgt je roter Klasse:
   - **Ohne Fehler grün:** Die Fehler sind die Ursache. Die Klasse selbst oder eine Vorgängerin im Teil hat geänderten
     Code ausgeführt und war zu Unrecht übersprungen. Die Freigabe entsteht nicht, auch wenn die Klasse allein mit jedem
     Fehler grün ist; der Architect klärt die Ursache.
   - **Auch ohne Fehler rot:** An den Fehlern liegt es nicht allein. Die Klasse fährt allein, einmal mit den Fehlern des
     Teils und einmal ohne. Mit ihnen grün: Sie ist geprüft. Nur mit ihnen rot: keine Freigabe. In beiden rot: Sie ist
     ungeprüft, und die Freigabe entsteht erst, wenn sie allein mit den Fehlern besteht oder als Ausnahme mit offenem
     Slice in jedem Lauf fährt.
6. **Getrennt** bleiben Fehler, die sich nicht zusammen übersetzen lassen, und solche, die dieselbe Angabe berechnen und
   sich aufheben könnten. Die betroffenen Klassen fahren dann mehrmals.
7. **Breite.** Mindestens ein Fehler bricht im geänderten Code sofort ab und wird von wenigstens einem Zehntel und
   höchstens neun Zehnteln der Klassen erreicht. Sonst bewiese Nr. 4 fast nichts.
8. **E2E belegt das Eigene.** Auswahl und Sonde sind für beide Stufen derselbe Code. Arten, die die Persistenz mit
   denselben Prüfsummen von Sonde und gemeinsamer Auswertung belegt, wiederholt E2E nicht. Ohne deren geltende Freigabe
   entsteht auch die der E2E nicht. Für die übrigen Einheiten der Integration gilt dasselbe; sie fahren die Reihenfolge,
   den unveränderten Lauf und die gemeinsame Berechnung.
9. **Getrennte Dateien.** Was allein E2E benutzt, liegt in eigenen Dateien und zählt allein für die Freigabe der E2E;
   ebenso für die Integration. Zu den eigenen Dateien gehört auch, was die Reihenfolge und die Aufteilung der
   Testklassen festlegt: ihre Folge, die Zahl der Testprozesse und nach wie vielen Klassen ein neuer beginnt. Eine Probe
   belegt, dass die Integration ohne die Dateien der E2E fährt.
10. **Erneuerung** nach einer Änderung richtet sich nach dem, was sich geändert hat (Tabelle unter §Konsequenzen).
11. **Lauf vor dem Review.** Ändert der Slice den Start der E2E, ist vor dem Review ein voller Lauf fällig. Der Lauf
    vorwärts aus Nr. 1 erfüllt ihn, wenn er seriell über den Runner jede Klasse des Targets fuhr und jede bestand. Für
    die Messung zählt er weiter, solange sich außerhalb der Dokumente, der Stempel, der Freigabedatei und der Liste der
    eingebauten Fehler nichts ändert; der Runner und jede andere Datei der Freigabe nach Nr. 9 sind keine Dokumente.
    Sonst beginnt die Messung mit einem neuen. An der Closure wird er nicht angerechnet. Die übrigen Läufe der Messung
    folgen nach dem Review.

### Welche Fehler E2E noch fährt

| Fehler | Ausgang | Grund |
|---|---|---|
| `spaltentyp`, `bibliothek-treiber`, `dienst-verbindungen`, `jvm-prozessstart`, `umgebung-docker` | eine gemeinsame Berechnung | Schema, Klassenpfad, Dienste und JVM liest E2E mit eigenen Skripten ein |
| `methode-kindprozess` | bleibt | Nur E2E startet eine weitere JVM |
| `einrichtung-archiv` | bleibt | Aufbau des Archivs und Liste einmaliger Arbeit gibt es nur dort |
| Diensteintrag | bleibt | Bei E2E zählt er nur für seine Leser, in der Integration für alle |
| `methode-reflexion` | bleibt | Der Fehler, der nach Nr. 7 sofort abbricht, in der großen Anwendung |
| `methode-ausgefuehrt`, `methode-abweisung`, `methode-loeschen`, `aufbau-ueberschreiber`, `ressource-altform` | entfallen | Gleicher Code, von der Persistenz belegt |

Bei der Persistenz teilen sieben Fehler eine Berechnung: je einer der fünf Arten der ersten Zeile, die Einrichtung der
Testumgebung und der Diensteintrag. Sechs bleiben einzeln. `methode-ausgefuehrt` entfällt: Er rechnet wie
`methode-konstante` mit Bruchteilen von Sekunden (Nr. 6), und seine Art belegt `methode-abweisung`.

Die wirkliche Änderung entfällt bei E2E ebenfalls: Die erste Freigabe der Persistenz fährt drei davon.

## Was damit verloren geht

| Frage | Ausgang |
|---|---|
| Zwei Fehler heben sich auf | Möglich, wenn beide dieselbe Angabe berechnen: Einer macht aus 1.000 Nanosekunden 10, der andere setzt den Rest auf 0, und K sieht wieder einen gültigen Wert. Nr. 6 trennt solche. Übersehen wir ein Paar, bleibt ein Fehler nur unbemerkt, wenn die Auswahl K bei **beiden** zu Unrecht übersprang |
| Nicht zugleich übersetzbar | Nichts verloren: Der Lauf endet ohne Ergebnis, und Nr. 6 trennt sie. Die Fehler liegen in verschiedenen Dateien |
| Andere Vorgängerinnen | Verloren geht ein Hinweis: Ein Fehler lässt Klasse A falsche Daten hinterlassen, an denen die übersprungene K scheitert. Im vollen Lauf wäre K rot, im verteilten fährt A nicht mit. Das ist F1 der [ADR-0252](0252-e2e-ergebnisse-je-testklasse-uebernehmen.md); gesucht wird er an Welle-Closure und Release |
| Methode, die K nur nach anderen erreicht | Der Eintrag des Laufs über alle Klassen nennt sie, K ist dann ausgewählt. Verloren geht der Fall, dass dieser Lauf sie nicht sah und auch im verteilten die Vorgängerin fehlt (F6) |
| Zu kleine Treffermenge | Erreicht allein eine Klasse den Fehler, sind die übrigen 99 ohnehin grün. Nr. 7 verlangt deshalb einen breiten. Schwach wirkende Fehler, die K erreicht, ohne rot zu werden, zeigte auch der volle Lauf nicht |
| Keine Wirkung bei Fehlern, die alle Klassen auslösen | Für das Überspringen nichts verloren. Nicht gezeigt ist, dass der Fehler eine Klasse rot macht |
| Lauf vor dem Review mit Sonde | Ein zeitabhängiger Fehler, den die Sonde verdeckt, fällt vor dem Review nicht auf. Die Teile nach Nr. 4 fahren danach ohne Sonde, aber nicht die Klassen, die jeder Fehler auslöst |
| Fehler, den die Sonde verdeckt | Nr. 4 fährt ohne Sonde. Nicht verglichen sind die ausgewählten Klassen: Dort kann die Sonde eine rote verdecken (F4) |
| Fünf Fehler weniger bei E2E | Verloren geht, dass der gemeinsame Code nur in der großen Anwendung versagt, etwa bei einem überschriebenen `equals`, das allein dort wirkt. Das fiele an Welle-Closure oder Release auf, wenn die Klasse dort rot wird |
| Wirkliche Änderung bei E2E | Verloren geht der Fall einer Änderung an vielen Dateien zugleich. Der erste volle Lauf nach einer Übernahme vergleicht genau das je Klasse |

Das sind Lockerungen nach `AGENTS.md` §3.6; diese ADR ist die dort verlangte.

## Umfang der Ablösung

Alles hier nicht Genannte gilt fort, auch die 2 % für nicht bestimmbare Eingänge und die Zeitgrenze der Integration.

| Stelle | Ausgang |
|---|---|
| [ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md) §Übergang Nr. 2, „im vollen Lauf mindestens eine Klasse rot“ und „meldet dieselben Klassen rot“ | abgelöst durch Nr. 2 bis 7; die verlangten Arten von Fehlern gelten für die Persistenz fort; für die übrigen Ziele gilt Nr. 8 |
| [ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md) Nr. 2, „sie gelten nicht als Pflichtlauf“ | gilt fort, ausgenommen den Lauf vor dem Review nach Nr. 11 |
| [ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md) Nr. 2, Prüfsummen „von Sonde, Auswertung und der Liste“ | abgelöst durch Nr. 9: je Stufe die gemeinsamen und die eigenen Dateien |
| [ADR-0252](0252-e2e-ergebnisse-je-testklasse-uebernehmen.md) §Übergang Nr. 2, eingebaute Fehler und wirkliche Änderung | abgelöst durch Nr. 2 bis 8 |
| [ADR-0252](0252-e2e-ergebnisse-je-testklasse-uebernehmen.md), Tabelle der Läufe mit allen Klassen, Zeile „Freigabelauf der Aufzeichnung“ | abgelöst durch Nr. 4 und 10 |
| [ADR-0252](0252-e2e-ergebnisse-je-testklasse-uebernehmen.md) Fitness Function, Zeile „Eingebaute Fehler“, und dritter Re-Evaluierungs-Trigger | abgelöst durch die Zeilen unten |

## Verglichene Alternativen

Dauern für die E2E, aus den Messwerten oben gerechnet.

| Option | Läufe über alle Klassen | Pro | Contra |
|---|---|---|---|
| A — Messung wie bisher | 14, rund 12 bis 13 h | Zeigt auch F1 und verdeckte Fehler je Fehlerfall | Zeit fehlt; die Übernahme bliebe aus |
| B — gar keine Messung, Proben ohne Docker genügen | 0 | Sofort | Die Auswahl ist an der echten Anwendung nie geprüft; ein fehlender Eingang lässt rote Klassen als bestanden gelten |
| C — alle Fehler in einem einzigen Lauf über alle Klassen | 3, rund 3 bis 3½ h | Wenigste kurze Läufe | Eine Klasse, die ein Fehler rot macht, sagt über die anderen nichts; für sie bliebe das Überspringen ungeprüft |
| **D — jede Klasse einmal mit genau den übersprungenen Fehlern (gewählt)** | 3, der dritte verteilt, rund 3,2 bis 3,9 h | Jedes Überspringen ist geprüft, und jede rote Klasse widerlegt es unmittelbar | F1 und verdeckte Fehler werden hier nicht gesucht; neue Logik im Skript der Messung |
| E — wie D, der Lauf rückwärts zugleich mit den Fehlern | 2, rund 2,3 bis 3,0 h | Eine knappe Stunde weniger | Weicht eine Methode ab, ist offen, ob Reihenfolge, Fehler oder fehlende Klassen der Grund sind; die Aufzeichnung müsste mitlaufen und könnte Rot verdecken |
| F — Marken statt Fehler: geänderter Code meldet, welche Klasse ihn erreicht | 3 | Kein Verdecken, auch bei ausgewählten Klassen | Zweite Aufzeichnung, die selbst geprüft werden muss; belegt das Erreichen, nicht die Wirkung |

## Konsequenzen

- Positiv: Die Messung passt in einen Arbeitstag. Die E2E fährt alle Klassen drei- bis fünfmal, den Lauf vor dem Review
  eingerechnet; bisher waren es ohne ihn 14-mal. Gesamtzeit und höchste erwartete Zeit stehen unten.
- Negativ: Die Zahl der Teile des dritten Laufs steht erst nach der Berechnung fest. Gerechnet sind drei bis sechs bei
  E2E und vier bis acht bei der Persistenz; jeder weitere kostet bei E2E rund 3 bis 6 min.
- Negativ: Verlangt das Review eine Codeänderung, beginnt die Messung neu; verloren ist dann ein Lauf, den der Slice
  ohnehin schuldete.

**Dauer der ersten Freigabe**, serielle Läufe nacheinander:

| Teil | E2E | Persistenz |
|---|---|---|
| vorwärts und rückwärts | 2 × 56 min | 2 × 6 min |
| unverändert, keine Klasse fährt | 2 min | 2 bis 4 min (angenommen) |
| Auswahl berechnen | 5 Läufe zu 2 bis 4 min | 7 Läufe zu 2 bis 4 min (angenommen) |
| Wirkung | 4 Läufe zu 2 bis 4 min | 6 Läufe zu 2 bis 4 min (angenommen) |
| jede Klasse einmal, in 3 bis 6 bzw. 4 bis 8 Teilen | 55 bis 73 min | 14 bis 38 min (gerechnet) |
| Auswahl am Stand jedes Teils berechnen | 3 bis 12 min (1 bis 2 min je Teil, geschätzt) | 4 bis 16 min (geschätzt) |
| **Summe** | **rund 3,2 bis 3,9 h** | **rund 1 bis 2 h** |

Die Persistenz muss zuerst freigegeben sein; beides läuft nacheinander. Daraus folgt die **Gesamtzeit**:

| Fall | Zeit | E2E-Läufe über alle Klassen |
|---|---|---|
| Messung beider Stufen; der Lauf vor dem Review ist ihr Lauf vorwärts | rund 4 bis 6 h | 3, der dritte verteilt |
| dazu ein eigener Lauf vor dem Review, weil sich danach Code ändert, 50 bis 56 min | rund 5 bis 7 h | 4 |
| dazu ein zweiter Lauf vorwärts bei unerklärten Abweichungen, 56 min und 6 min | **höchstens erwartet rund 6 bis 8 h** | 5 |

Nicht eingerechnet sind 2 bis 4 min je Klasse, die allein fährt, und die Wiederholung eines roten Teils, bei E2E im
Mittel rund 10 bis 25 min; beides fällt nur bei einer Abweichung an. Ebenfalls nicht eingerechnet ist der Pflichtlauf an
der Closure. Er fährt noch einmal jede Klasse, 50 bis 56 min, weil die Einträge der Messung in deren eigener Ablage
bleiben; erst die Läufe danach übernehmen. Bei der Persistenz blieb im Vorlauf nach Abzug der Klasse, die die
Reihenfolge setzt, eine Testklasse mit Abweichungen; für E2E ist die Zahl unbekannt. Die Zeitgrenze der Integration mit
drei wirklichen Änderungen kommt nur bei ihrer ersten Freigabe hinzu, sechs Läufe zu höchstens rund 6 min.

**Was nach einer Änderung neu zu messen ist.** Bis dahin ist die Übernahme aus, und jeder Lauf gilt wie ohne sie:

| Geändert | Neu zu messen | Dauer |
|---|---|---|
| Produktcode, Tests, Abhängigkeiten, Dienste, Schema | nichts; sie sind Eingang der Klassen | – |
| Sonde, gemeinsame Auswertung, gemeinsame Liste oder gemeinsames Skript | Persistenz ganz, danach E2E ganz; die übrigen Einheiten der Integration nach Nr. 8, nicht eingerechnet | rund 4 bis 6 h |
| allein Dateien der E2E | E2E: ein Lauf vorwärts, unverändert, gemeinsame Berechnung, Berechnung und Wirkung für die weitere JVM; bei der Liste einmaliger Arbeit dazu rückwärts. Ändern sich diese Liste oder der Regelsatz, auch die Auswahl für `einrichtung-archiv` und den Diensteintrag, gehalten gegen die der letzten Freigabe im Messbericht: Fährt eine Klasse nicht mehr, ist das zu erklären | rund 1,1 bis 1,2 h; mit dieser Auswahl bis 1,3 h, mit ihr und rückwärts rund 2,1 bis 2,2 h |
| allein Dateien der Integration | dort dasselbe ohne weitere JVM | rund 10 bis 15 min (gerechnet) |

Die kürzere Erneuerung genügt, weil Sonde und Vergleich unverändert sind: Ein anderes Skript kann einen gemeinsamen Wert
nicht mehr weitergeben, und das zeigt die Berechnung. Verloren geht, dass kein Fehler in einer einzelnen Methode neu
belegt ist. Die Build-Datei der Referenzanwendung ändert sich oft aus anderem Grund; was darin Aufzeichnung und Auswahl
einrichtet und was nach Nr. 9 Folge und Aufteilung der Testklassen festlegt
(`junit.jupiter.testclass.order.default`, `maxParallelForks`, `forkEvery`), zieht deshalb in eine eigene Datei, und nur
diese zählt.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Probe mit gestellten Auswahlberichten | Aus drei Fehlern und fünf Klassen entstehen die erwarteten Teile: Jede Klasse fährt mit genau den Fehlern, bei denen sie übersprungen war; eine bei allen ausgewählte fährt nicht; zwei getrennte Fehler liegen nie im selben Teil. Ein Fehler, den am Stand des Teils keine Klasse nennt, oder eine dort ausgewählte Klasse des Teils: Der Teil zählt nicht | `make klassenauswahl-probe` |
| Probe mit gestellten Auswahlberichten | Klasse P ist zu Unrecht übersprungen und grün, hinterlässt aber einen falschen Wert, an dem K scheitert: Teil rot, ohne Fehler grün, keine Freigabe, auch wenn K allein grün ist. Teil mit und ohne Fehler rot: K allein mit Fehlern grün zählt als geprüft, nur mit Fehlern rot oder in beiden rot ohne Ausnahme ergibt keine Freigabe. Fehler ohne rote Klasse, kein breiter Fehler, Klasse ohne erwarteten Grund bei gemeinsamer Berechnung: keine Freigabe | `make klassenauswahl-probe` |
| Probe mit gestellten Aufzeichnungen | Lauf einer Klasse allein: genau sie zählt; mit einer zweiten oder fremden Klasse Exit 2 | `make klassenauswahl-probe` |
| Probe der Dateien | Geänderte E2E-Datei: Freigabe der Integration gilt, die der E2E nicht, und umgekehrt; geänderte gemeinsame Datei: keine gilt. Geänderte Folge der Testklassen, `maxParallelForks` oder `forkEvery` der E2E: deren Freigabe gilt nicht. Die Integration fährt, wenn die Dateien der E2E fehlen. E2E ohne Freigabe der Persistenz mit gleichen Prüfsummen: keine | `make klassenauswahl-probe` |
| Probe der Erneuerung | Geänderte Liste einmaliger Arbeit oder geänderter Regelsatz der E2E: ohne die Auswahl für `einrichtung-archiv` und den Diensteintrag oder mit einer unerklärt entfallenen Klasse keine Freigabe | `make klassenauswahl-probe` |
| Messung | Nr. 1 bis 8 am festen Stand | `make e2e-embedded`, `make integration-test` als Freigabelauf |

Rote Mutationen: Ein ausgelassener Fehler steht nicht im Bericht; ein Fehler fehlt im Stand eines Teils; eine Klasse
fährt mit einem Fehler, der sie ausgewählt hat; ein Teil fährt mit Einträgen oder Aufzeichnung; ein roter Teil gilt nach
grünen Läufen seiner Klassen allein als erklärt; der Lauf ohne Fehler entfällt; ein Lauf mit zwei Klassen zählt als
allein gefahren; eine E2E-Datei zählt für die Integration; eine gemeinsame Datei zählt nur für eine Stufe; die Folge der
Testklassen zählt für keine; der Lauf vor dem Review zählt nach einer Codeänderung noch für die Messung.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein voller Lauf an Welle-Closure oder Release einem Eintrag widerspricht, und einer der hier entfallenen Fehler oder
  Vergleiche das gezeigt hätte (Messort: Laufnachweis und Closure-Notiz der Welle);
- eine Messung beider Stufen länger als acht Stunden dauert (Messort: Messbericht);
- die Übernahme innerhalb einer Welle mehr als zweimal wegen einer Änderung an eigenen Dateien der Stufe erlischt
  (Messort: Geschichte der Freigabedatei).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2027-01-02 | Proposed | Vorgabe des Operators: höchstens etwa drei Läufe über alle Klassen |
| 2027-01-02 | Accepted | Entscheidung des Auftraggebers in Kenntnis von Dauer und Verlust, samt den zugehörigen Spezifikationstexten; Review `2027-01-02-adr-0254-review` mit Nachschau, dessen Befunde vor der Annahme eingearbeitet sind |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**. Spätere Korrekturen oder Schärfungen
entstehen als neue ADR mit `Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md` §Hard Rule für Accepted-ADRs).

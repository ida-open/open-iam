# ADR-0254: Freigabemessung der Übernahme mit drei Läufen über alle Testklassen

**Status:** Proposed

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
4. **Übersprungene Klassen.** Jede Klasse fährt einmal, ohne Einträge und ohne Aufzeichnung, mit genau den Fehlern,
   bei denen die Auswahl sie übersprang. Klassen mit derselben Menge fahren in einem Lauf. Erwartet ist überall `PASS`.
   Beispiel: Die Auswahl überspringt Klasse K bei den Fehlern 1, 2 und 4 und wählt sie bei 3. K fährt mit 1, 2 und 4.
5. **Eine rote Klasse** fährt mit jedem dieser Fehler einzeln. Ist sie dabei rot, hat die Auswahl sie zu Unrecht
   übersprungen, und die Freigabe entsteht nicht. Ist sie jedes Mal grün, liegt es an Daten einer Vorgängerin oder am
   Zusammenspiel; der Messbericht nennt beides, und die Freigabe darf entstehen.
6. **Getrennt** bleiben Fehler, die sich nicht zusammen übersetzen lassen, und solche, die dieselbe Angabe berechnen und
   sich aufheben könnten. Die betroffenen Klassen fahren dann mehrmals.
7. **Breite.** Mindestens ein Fehler bricht im geänderten Code sofort ab und wird von wenigstens einem Zehntel und
   höchstens neun Zehnteln der Klassen erreicht. Sonst bewiese Nr. 4 fast nichts.
8. **E2E belegt das Eigene.** Auswahl und Sonde sind für beide Stufen derselbe Code. Arten, die die Persistenz mit
   denselben Prüfsummen von Sonde und gemeinsamer Auswertung belegt, wiederholt E2E nicht. Ohne deren geltende Freigabe
   entsteht auch die der E2E nicht. Für die übrigen Einheiten der Integration gilt dasselbe; sie fahren die Reihenfolge,
   den unveränderten Lauf und die gemeinsame Berechnung.
9. **Getrennte Dateien.** Was allein E2E benutzt, liegt in eigenen Dateien und zählt allein für die Freigabe der E2E;
   ebenso für die Integration. Eine Probe belegt, dass die Integration ohne die Dateien der E2E fährt.
10. **Erneuerung** nach einer Änderung richtet sich nach dem, was sich geändert hat (Tabelle unter §Konsequenzen).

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
| Fehler, den die Sonde verdeckt | Nr. 4 fährt ohne Sonde. Nicht verglichen sind die ausgewählten Klassen: Dort kann die Sonde eine rote verdecken (F4) |
| Fünf Fehler weniger bei E2E | Verloren geht, dass der gemeinsame Code nur in der großen Anwendung versagt, etwa bei einem überschriebenen `equals`, das allein dort wirkt. Das fiele an Welle-Closure oder Release auf, wenn die Klasse dort rot wird |
| Wirkliche Änderung bei E2E | Verloren geht der Fall einer Änderung an vielen Dateien zugleich. Der erste volle Lauf nach einer Übernahme vergleicht genau das je Klasse |

Das sind Lockerungen nach `AGENTS.md` §3.6; diese ADR ist die dort verlangte.

## Umfang der Ablösung

Alles hier nicht Genannte gilt fort, auch die 2 % für nicht bestimmbare Eingänge und die Zeitgrenze der Integration.

| Stelle | Ausgang |
|---|---|
| [ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md) §Übergang Nr. 2, „im vollen Lauf mindestens eine Klasse rot“ und „meldet dieselben Klassen rot“ | abgelöst durch Nr. 2 bis 7; die verlangten Arten von Fehlern gelten fort |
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
| **D — jede Klasse einmal mit genau den übersprungenen Fehlern (gewählt)** | 3, der dritte verteilt, rund 3,1 bis 3,8 h | Jedes Überspringen ist geprüft, und jede rote Klasse widerlegt es unmittelbar | F1 und verdeckte Fehler werden hier nicht gesucht; neue Logik im Skript der Messung |
| E — wie D, der Lauf rückwärts zugleich mit den Fehlern | 2, rund 2,2 bis 2,8 h | Eine knappe Stunde weniger | Weicht eine Methode ab, ist offen, ob Reihenfolge, Fehler oder fehlende Klassen der Grund sind; die Aufzeichnung müsste mitlaufen und könnte Rot verdecken |
| F — Marken statt Fehler: geänderter Code meldet, welche Klasse ihn erreicht | 3 | Kein Verdecken, auch bei ausgewählten Klassen | Zweite Aufzeichnung, die selbst geprüft werden muss; belegt das Erreichen, nicht die Wirkung |

## Konsequenzen

- Positiv: Die Messung passt in einen halben Arbeitstag.
- Negativ: Die Zahl der Teile des dritten Laufs steht erst nach der Berechnung fest. Gerechnet sind drei bis sechs bei
  E2E und vier bis acht bei der Persistenz; jeder weitere kostet bei E2E rund 2 bis 4 min.
- Negativ: Der volle Pflichtlauf vor dem Review kommt für eine Änderung am Start der E2E hinzu, rund 50 bis 56 min. Er
  gehört nicht zur Messung und wäre ohnehin fällig.

**Dauer der ersten Freigabe**, serielle Läufe nacheinander:

| Teil | E2E | Persistenz |
|---|---|---|
| vorwärts und rückwärts | 2 × 56 min | 2 × 6 min |
| unverändert, keine Klasse fährt | 2 min | 2 bis 4 min (angenommen) |
| Auswahl berechnen | 5 Läufe zu 2 bis 4 min | 7 Läufe zu 2 bis 4 min (angenommen) |
| Wirkung | 4 Läufe zu 2 bis 4 min | 6 Läufe zu 2 bis 4 min (angenommen) |
| jede Klasse einmal, in 3 bis 6 bzw. 4 bis 8 Teilen | 55 bis 73 min | 14 bis 38 min (gerechnet) |
| **Summe** | **rund 3,1 bis 3,8 h** | **rund 1 bis 1¾ h** |

Dazu kommen, nur wenn die Reihenfolge Abweichungen zeigt, 2 bis 4 min je Klasse, die allein fährt, und ein zweiter Lauf
vorwärts: 56 min bei E2E, 6 min bei der Persistenz. Bei der Persistenz blieb im Vorlauf nach Abzug der Klasse, die die
Reihenfolge setzt, eine Testklasse mit Abweichungen; für E2E ist die Zahl unbekannt. Die Zeitgrenze der Integration mit
drei wirklichen Änderungen kommt nur bei ihrer ersten Freigabe hinzu, sechs Läufe zu höchstens rund 6 min.

**Was nach einer Änderung neu zu messen ist.** Bis dahin ist die Übernahme aus, und jeder Lauf gilt wie ohne sie:

| Geändert | Neu zu messen | Dauer |
|---|---|---|
| Produktcode, Tests, Abhängigkeiten, Dienste, Schema | nichts; sie sind Eingang der Klassen | – |
| Sonde, gemeinsame Auswertung, gemeinsame Liste oder gemeinsames Skript | Persistenz ganz, danach E2E ganz; die übrigen Einheiten der Integration nach Nr. 8, nicht eingerechnet | rund 4 bis 5½ h |
| allein Dateien der E2E | E2E: ein Lauf vorwärts, unverändert, gemeinsame Berechnung, Berechnung und Wirkung für die weitere JVM; bei der Liste einmaliger Arbeit dazu rückwärts | rund 1,1 bis 1,2 h; mit rückwärts rund 2,0 bis 2,1 h |
| allein Dateien der Integration | dort dasselbe ohne weitere JVM | rund 10 bis 15 min (gerechnet) |

Die kürzere Erneuerung genügt, weil Sonde und Vergleich unverändert sind: Ein anderes Skript kann einen gemeinsamen Wert
nicht mehr weitergeben, und das zeigt die Berechnung. Verloren geht, dass kein Fehler in einer einzelnen Methode neu
belegt ist. Die Build-Datei der Referenzanwendung ändert sich oft aus anderem Grund; was darin Aufzeichnung und Auswahl
einrichtet, zieht deshalb in eine eigene Datei, und nur diese zählt.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Probe mit gestellten Auswahlberichten | Aus drei Fehlern und fünf Klassen entstehen die erwarteten Teile: Jede Klasse fährt mit genau den Fehlern, bei denen sie übersprungen war; eine bei allen ausgewählte fährt nicht; zwei getrennte Fehler liegen nie im selben Teil | `make klassenauswahl-probe` |
| Probe mit gestellten Auswahlberichten | Zu Unrecht übersprungene Klasse: rot im Teil, rot mit dem einen Fehler, keine Freigabe. Rot nur im Teil: Freigabe mit Vermerk. Fehler ohne rote Klasse, kein breiter Fehler, Klasse ohne erwarteten Grund bei gemeinsamer Berechnung: keine Freigabe | `make klassenauswahl-probe` |
| Probe mit gestellten Aufzeichnungen | Lauf einer Klasse allein: genau sie zählt; mit einer zweiten oder fremden Klasse Exit 2 | `make klassenauswahl-probe` |
| Probe der Dateien | Geänderte E2E-Datei: Freigabe der Integration gilt, die der E2E nicht, und umgekehrt; geänderte gemeinsame Datei: keine gilt. Die Integration fährt, wenn die Dateien der E2E fehlen. E2E ohne Freigabe der Persistenz mit gleichen Prüfsummen: keine | `make klassenauswahl-probe` |
| Messung | Nr. 1 bis 8 am festen Stand | `make e2e-embedded`, `make integration-test` als Freigabelauf |

Rote Mutationen: Ein ausgelassener Fehler steht nicht im Bericht; eine Klasse fährt mit einem Fehler, der sie ausgewählt
hat; ein Teil fährt mit Einträgen oder Aufzeichnung; eine rote Klasse im Teil gilt ohne Einzellauf als erklärt; ein Lauf
mit zwei Klassen zählt als allein gefahren; eine E2E-Datei zählt für die Integration; eine gemeinsame Datei zählt nur
für eine Stufe.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein voller Lauf an Welle-Closure oder Release einem Eintrag widerspricht, und einer der hier entfallenen Fehler oder
  Vergleiche das gezeigt hätte (Messort: Laufnachweis und Closure-Notiz der Welle);
- eine Messung der E2E länger als fünf Stunden dauert (Messort: Messbericht);
- die Übernahme innerhalb einer Welle mehr als zweimal wegen einer Änderung an eigenen Dateien der Stufe erlischt
  (Messort: Geschichte der Freigabedatei).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2027-01-02 | Proposed | Vorgabe des Operators: höchstens etwa drei Läufe über alle Klassen |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**. Spätere Korrekturen oder Schärfungen
entstehen als neue ADR mit `Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md` §Hard Rule für Accepted-ADRs).

# ADR-0252: Ergebnisse je Testklasse bei den E2E übernehmen

**Status:** Accepted

**Datum:** 2027-01-02

**Autor:** Claude Code (Architect)

**Bezug:** [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[LH-QA-19](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md),
[ADR-0242](0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md)

**Supersedes:** teils [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md),
[ADR-0102](0102-teststufen-unit-integration-e2e.md),
[ADR-0112](0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
[ADR-0241](0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) und
[ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md), allein in den Stellen nach §Umfang der Ablösung.

**Schärft:** [SPEC-513](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6 Nr. 7,
[SPEC-542](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 1, 6, 12 und 13,
[SPEC-089](../../../spec/specification.md#spec-089--e2e-reportvertrag)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

`make e2e-embedded` ist der längste Pflichtlauf: 17 bis 20 min mit zwei Gruppen, 50 bis 71 min seriell. Jeder Lauf
fährt alle Testklassen, auch wenn nur eine betroffen ist. Der Operator will feingranulare Stempel gerade hier.
[ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md) übernimmt Ergebnisse je Testklasse in der Integration und
überlässt den Schritt zur E2E einer Folge-ADR.

**Was es bringt**, hochgerechnet aus 18 einzeln gefahrenen Testklassen und 24 Slices
([Belege](belege/0249/README.md), Abschnitt E2E):

| Slices | Testklassen, die fahren |
|---|---|
| 4 | keine |
| 3 | 3 bis 5 von 18 |
| 13 | 15 bis 17 von 18 |
| 4 | alle |

Im Mittel fahren 65 % der Klassenzeit. Für den ganzen Lauf mit zwei Gruppen sind das 68 bis 81 % der heutigen Zeit, also
rund 4 bis 5 min weniger; die Spanne folgt aus der Dauer von 17 bis 20 min und angenommenen 0 bis 16 % Mehrzeit der
Aufzeichnung. Angenommen ist, dass zwei Gruppen die Klassenzeit halbieren. Der Rest ist groß, weil fast jede Testklasse
die ganze Anwendung startet und im Ablauf fast jedes Modul benutzt.

**Was die Aufzeichnung kostet.** Gemessen sind zwei volle serielle Läufe mit 99 Testklassen, einer mit und einer ohne
Aufzeichnung: 7 % mehr Laufzeit (3.101 statt 2.911 s) und 19 % mehr Rechenzeit (1.147 statt 966 s). Beides gilt für eine
ältere Fassung der Sonde und entstand, während der Rechner anderes rechnete; die Laufzeit allein trägt deshalb keine
Aussage. In der Integration waren es unter gleicher Art von Last 19 bis 30 % mehr Rechenzeit. Der Wert der geltenden
Sonde steht vor dem Einschalten im Messbericht. Liegt er über 16 % der Laufzeit, ist die Ersparnis kleiner als oben.

Nicht eingerechnet sind wiederholte Läufe desselben Slice: nach einer roten Klasse, nach Korrekturen aus dem Review und
nach dem Einbeziehen von `main`. Dort ist der Abstand zum letzten Lauf klein.

## Entscheidung

Wir wählen **Einträge je Testklasse nach [ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md) auch für
`make e2e-embedded` und `make keycloak-e2e-embedded`** (Option C). Aufzeichnung, Gründe, Ausnahmeliste, Ablage und die
Regel für rote Läufe gelten unverändert; die Umsetzung dafür gibt es einmal. Keine Klasse fährt, weil sie die ganze
Anwendung startet: Der Start vergrößert ihren Eingang, mehr nicht. Abweichend oder zusätzlich gilt:

1. **Pflichtlauf und Wiederholung.** Ein Lauf mit Übernahme gilt an der Slice-Closure und vor dem Review wie ein voller.
   Jeder weitere Lauf, auch desselben Slice, übernimmt jede Klasse mit gleichem Eingang und beobachtetem `PASS`. Eine
   Obergrenze für die Zahl der Übernahmen gibt es nicht.
2. **Freigabe.** Übernommen wird erst mit der Freigabe des Targets, für jedes der beiden gesondert; ohne sie fährt jeder
   Lauf wie heute. Sie verlangt die Belege nach §Übergang.
3. **Weitere JVM.** Was ein Kindprozess ausführt, lädt und liest, samt seinen Archiven, Argumenten und seiner Umgebung,
   gehört zum Eingang der Testklasse, die ihn startet. Fehlt davon etwas, fährt sie mit `KIND-UNVOLLSTAENDIG`.
4. **Werte des Laufs.** Ports, Namen, Verzeichnisse, Budget und Zahl der Gruppen, die erst der Lauf vergibt, zählen
   nicht. Welche Variable, Eigenschaft oder welches Argument das ist, auch bei einer weiteren JVM, steht in einer
   geschlossenen Liste mit Grund. Für sie geht die Messung an zwei Läufen dem Lesen des Codes vor. Jeder andere Wert
   zählt. Eine Datei, die der Lauf vor den Tests anlegt, zählt mit ihrem Inhalt. Eine, die ein gestartetes Programm
   während des Tests erzeugt, zählt nicht selbst, wenn Programm oder Image-Digest, Aufruf und Quelle der Eingabe schon
   zählen: Ein geänderter Inhalt hat dann eine Ursache, die die Klasse fahren lässt. Auch diese Dateien stehen mit Grund
   in einer geschlossenen Liste, die ein Gate prüft. Jede andere, deren Inhalt vor dem Lauf unbekannt ist, lässt ihre
   Leser fahren.
5. **Soll.** Soll bleibt der ganze Bestand der Testklassen am aktuellen Stand. Jede ist genau einmal gefahren oder genau
   einmal übernommen; sonst ist der Lauf nicht erfolgreich.
6. **Gruppen.** Verteilt werden die Klassen, die fahren. Fährt keine, startet weder Testdienst noch Testprozess. Fährt
   eine, läuft eine Gruppe. Ab zwei Klassen laufen zwei nicht leere Gruppen, wenn die Voraussetzungen dafür erfüllt sind
   und kein Vorgänger nach Nr. 7 mitfährt. Dass sich Testfälle beider Gruppen zeitlich überschneiden, verlangt allein
   ein Lauf ohne übernommene Klasse: Die Überschneidung belegt den Parallelbetrieb, nicht die Ergebnisse, und zwei kurze
   Klassen verfehlen sie zufällig. Trennung, Grenzen und Abbau prüft jeder Lauf.
7. **Kontrolle nach einem Fehler.** Der serielle Lauf nach einem roten Lauf mit zwei Gruppen fährt mit Übernahme, also
   mindestens jede nicht bestandene Klasse. Vor ihr fahren auch die Klassen, die im roten Lauf in derselben Gruppe vor
   ihr liefen, in derselben Reihenfolge; ihr Grund ist `VORGAENGER`. Der Fehler, den das findet, ist F1: Ohne die Daten
   der Vorgänger bestünde die rote Klasse, und der Fehler verschwände ohne Änderung. Das gilt in jedem weiteren Lauf,
   bis die Klasse mit ihnen besteht, auch wenn sich ihr Eingang ändert. Ein solcher Lauf hat eine Gruppe, denn bei
   zweien steht die Reihenfolge nicht fest. Es entfällt, sobald die Testklassen keine Datenbank mehr teilen.
8. **Nachweis.** Der Laufnachweis nennt je Klasse `gelaufen` oder `uebernommen`, bei dieser `runId` und Commit ihres
   Laufs. Ein Lauf mit übernommenen Klassen stellt keinen Stempel zur Anrechnung nach
   [ADR-0242](0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md) aus; an seiner Stelle übernimmt die Closure
   je Klasse.
9. **Volle Läufe** gibt es nur, wo ein benannter Fehler sie verlangt (Tabelle unten). Der Lauf an Welle-Closure,
   Release-Kandidat und Release fährt ohne Einträge und ohne Sonde; `make e2e-report` weist einen anderen Nachweis ab.
   Ein Widerspruch löscht alle Einträge des Targets.
10. **Was für alle Klassen zählt**, steht mit Grund in der zweiten Tabelle. Enger als in der Integration zählt ein
    Diensteintrag, den eine Testklasse außerhalb einer Initialisierung liest, nur für sie. Einmalige Arbeit aus der
    Liste zählt nur dann enger, wenn ihre Zeile das mit Grund festlegt; das darf sie nur, wenn kein anderer Code den
    Zustand liest, den die Methode ändert.
11. **Schwankende Läufe.** Arbeit im Hintergrund erreicht nicht in jedem Lauf dieselben Methoden. Ebenso führt eine
    Testklasse manche Methode nur aus, wenn frühere Testklassen Daten hinterließen. Der Eingang einer Testklasse umfasst
    deshalb auch Methoden, Aufbau und Ressourcen, die allein ein früherer gespeicherter bestandener Lauf von ihr
    benutzte. Verglichen werden sie mit ihrem Stand in dem Lauf, der den neuen Eintrag schreibt; der übrige Eingang des
    früheren Laufs muss nicht gleich sein. Je Klasse bleiben höchstens acht solche Einträge, dazu der jüngste eines
    Laufs, in dem alle Testklassen fuhren: Allein er zeigt, was eine Klasse nur nach anderen ausführt. Was allein ein
    verdrängter beobachtet hat, zählt nicht mehr. Nennt ein anderer gespeicherter Eintrag eine selbst beobachtete
    Methode, einen Aufbau oder eine Ressource, die der passende nicht führt, und hat sich der Gegenstand seit dem Lauf
    des passenden geändert, fährt die Klasse. Dazu nennt jeder Eintrag den übersetzten Stand seines Laufs; verglichen
    wird mit diesem Stand, nicht mit dem des anderen Eintrags. So löst allein eine wirkliche Änderung einen Lauf aus.
    Das alles gilt auch in der Integration.
12. **Wechselnd oder behoben.** Besteht eine rote Klasse, weil sich der Eingang eines mitgefahrenen Vorgängers geändert
    hat, ist sie nicht `WECHSELND`: Die Änderung erklärt das neue Ergebnis.
13. **Vorgänger auch in der Integration.** Nr. 7 gilt auch für eine Integrationseinheit mit Einträgen: Nach einem roten
    Lauf fahren die Testklassen, die vor der roten liefen, mit dem Grund `VORGAENGER` mit, bis sie mit ihnen besteht.
    Der Fehler, den das findet: In der Persistenz hat jeder Testfall seine Datenbank, aber drei Testklassen legen Rollen
    an, die für den ganzen Datenbankserver gelten. Scheitert eine spätere daran, bestünde sie allein, und die Einheit
    bekäme ihren Stempel. Kosten entstehen nur nach einem roten Lauf, höchstens die Klassen vor der roten. Es entfällt,
    sobald keine Testklasse der Einheit etwas hinterlässt, das für den ganzen Testdienst gilt.
14. **Vorbereitung durch das Testgerüst.** Es lädt für eine Testklasse schon Klassen, bevor es ihren Beginn meldet. Sie
    zählen für diese Testklasse, nicht für alle; sonst hinge jede Klasse an allem, was die Felder einer anderen nennen.
    Läuft dabei oder sonst außerhalb jeder Testklasse eine Initialisierung, zählt sie für alle, weil sie Zustand setzen
    kann, den eine Klasse liest, ohne die initialisierte zu nennen. Was sich keiner Testklasse zuordnen lässt, zählt für
    alle. Das gilt auch in der Integration.

### Wann alle Klassen fahren

Diese Fehler kann die Auswahl nicht finden, weil die Sonde ihre Ursache nicht sieht:

- **F1:** Eine geänderte Klasse hinterlässt Daten in der gemeinsamen Datenbank, an denen eine übernommene scheitert.
- **F2:** Ein Wert entsteht beim ersten Zugriff oder in einer Initialisierung und wirkt außerhalb seiner Klasse; die
  Klasse, die ihn nur liest, wird übernommen.
- **F3:** Ein Test fragt nur, ob es eine Datei gibt, oder ein Aufruf außerhalb der JVM liest sie.
- **F4:** Ein zeitabhängiger Fehler, den die Sonde verdeckt.
- **F5:** Uhrzeit, Docker oder Kernel haben sich geändert, der Stand nicht.
- **F6:** Erreicht eine Testklasse nicht in jedem Lauf dieselben Methoden, fehlt im Vergleich eine, die kein
  gespeicherter Lauf erreichte; ändert sie sich, wird die Klasse übernommen. Ebenso bestätigt ein Lauf eine geänderte
  Methode, die er selbst nicht erreichte, wenn sie ein früherer erreicht hatte. Bei einer Methode, die nur nach anderen
  Testklassen läuft, ist das die Regel: Ihre Änderung lässt die Klasse fahren, aber ohne die anderen prüft der Lauf die
  Methode nicht, und die Klasse gilt trotzdem als bestanden. Einen Fehler darin findet erst ein voller Lauf, und nur,
  wenn die Klasse die Methode dort erreicht. Entfällt der volle Lauf am Ende der Welle, ist das der vor dem Release.

| Lauf | Fehler | Wann er entfällt oder sich ändert |
|---|---|---|
| Welle-Closure | F1 bis F6, solange sie erst auf `main` liegen und noch in keinem Release | Fährt nur, wenn ein Pflichtlauf seit dem vorigen vollen Lauf nach einer Änderung eine noch nicht bestätigte Klasse übernahm; sonst übernimmt auch die Welle-Closure. Ein Widerspruch macht jede Klasse wieder unbestätigt |
| Release-Kandidat | F1 bis F6 seit dem letzten vollen Lauf. Außerdem verlangt [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) je Release den ausgeführten Lauf | Entfällt, wenn am selben Commit und Artefakt-Digest schon ein voller Lauf bestand |
| Release | Dieselben, aber nur bei einem anderen Commit oder Digest als beim Kandidaten | Bei gleichem Commit und Digest entfällt er; der Lauf des Kandidaten ist sein Nachweis |
| Freigabelauf für zwei Gruppen | Die Gruppen brauchen gemeinsam zu viel Speicher oder stören einander. Ein Lauf mit wenigen Klassen erreicht diese Last nicht | Läuft nur, wenn sich sein Eingang ändert; entfällt mit dem Betrieb in zwei Gruppen |
| Freigabelauf der Aufzeichnung | Die Sonde oder der Vergleich übersieht einen Eingang; das zeigt nur der Vergleich mit allen Klassen | Läuft nur, wenn sich Sonde, Auswertung oder Liste ändern |

**Bestätigt** ist eine Klasse, wenn ein Pflichtlauf sie nach einer Änderung übernommen hatte und ein voller Lauf sie
danach mit gleichem Eingang bestanden hat. Das belegt je Klasse, dass ihre Aufzeichnung bei einer wirklichen Änderung
nichts übersah. Es belegt nicht, dass das bei jeder späteren so bleibt: F1, F4 und F6 können zwischen bestätigten
Klassen neu entstehen. Der Lauf der Welle entfällt trotzdem, weil der Release-Kandidat dieselben Fehler vor jeder
Auslieferung sucht; der Preis ist, dass ein solcher Fehler bis dahin auf `main` liegt. Eine feste Zahl von Läufen gibt
es nicht: Sie zählte auch Läufe, die nichts verglichen haben.

Der Messlauf der Abdeckung fährt ebenfalls alle Klassen, sucht aber keinen Fehler: Er misst, was sie ausführen, und
läuft nur auf Aufruf. Ohne Freigabe, als Probelauf und nach einem geänderten gemeinsamen Gegenstand (Tabelle unten)
fahren ebenfalls alle. Eine rote Klasse, eine Korrektur oder ein Merge von `main` ist für sich kein Anlass.

### Was für alle Klassen zählt

| Gegenstand | Fehler, den das findet | Wann es enger wird |
|---|---|---|
| Erzeugtes Schema | Falscher Spaltentyp in einer Tabelle, die eine Klasse benutzt; welche das sind, sieht die Sonde nicht. Hochgerechnet höchstens 1 Punkt der Klassenzeit | Wenn die Sonde die Tabellen je Klasse festhält |
| Dienste der Compose-Dateien des Targets | Andere Datenbank oder anderes Keycloak verhält sich anders; welchen Dienst eine Klasse anspricht, sieht die Sonde nicht | Wenn die Sonde die Verbindungen je Klasse festhält |
| Argumente, Umgebung, Eigenschaften der Test-JVM | Anderes Verhalten durch einen Wert, der für die ganze JVM gilt. Werte des Laufs zählen nicht (Nr. 4) | Wenn die Sonde das Lesen je Klasse festhält |
| Geladenes fremdes JAR, JDK | Geändertes Verhalten einer Bibliothek; ihre Methoden sieht die Sonde nicht | Wenn sie geladene fremde Klassen je Testklasse festhält |
| Was außerhalb jeder Testklasse lief oder vergeblich gesucht wurde, ausgenommen das Laden zur Vorbereitung einer Testklasse (Nr. 14) | Geänderter Aufbau des Testlaufs, der vor jeder Klasse wirkt | nein, es wirkt auf jede |
| Ressource oder Klasse, die eine Initialisierung liest oder über ihren Namen sucht | Geänderter Inhalt, den die Klasse behält | Wenn die Sonde die auslösende Klasse festhält; dann zählt sie nur für deren Benutzer |

## Übergang

Der Bau beginnt vor der Annahme; eingeschaltet wird die Übernahme erst danach. Die Freigabedatei entsteht, wenn belegt
ist:

1. **Reihenfolge und Gruppen.** Ein serieller Lauf in umgekehrter Reihenfolge und ein Lauf mit zwei Gruppen ordnen jeder
   Testklasse dieselben Methoden zu, einmalige Arbeit eingerechnet. Jede Abweichung ist erklärt. Erklärt ist auch eine
   Methode, die bei derselben Testklasse in zwei Läufen gleicher Reihenfolge und Aufteilung einmal lief und einmal
   nicht, und eine, die in einem Lauf desselben Stands fehlt, in dem die Testklasse als erste ihrer JVM fuhr: Sie läuft
   nur nach anderen. Beides gilt nicht, wenn sie in dem Lauf, in dem sie dort fehlt, bei einer anderen Testklasse
   derselben JVM lief, bei der sie im anderen fehlt: Dann ist sie einmalige Arbeit und steht in der Liste einmaliger
   Arbeit, oder der Messbericht begründet, warum sie es nicht ist. Der Messbericht nennt je Abweichung Methode und
   Testklasse. Solange das Target nur seriell übernimmt, genügen die seriellen Läufe; der Lauf mit zwei Gruppen ist vor
   der ersten Übernahme mit zwei Gruppen verlangt. Bis dahin hat jeder Lauf, der aufzeichnet, eine Gruppe, ausgenommen
   Freigabeläufe.
2. **Eingebaute Fehler** nach [ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md) §Übergang Nr. 2, dazu einer im
   Code eines Kindprozesses: mit Übernahme dieselben roten Klassen wie im vollen Lauf. Ein Freigabelauf fährt dazu eine
   wirkliche Änderung mit Auswahl; jede Klasse endet wie in einem vollen Lauf am selben Stand.
3. **Unbestimmte Eingänge** höchstens 2 % der Klassenzeit. Die zwei Klassen mit Kindprozess brauchen 22 von 1.858 s.

Hält das Target Nr. 3 nicht, bleibt die Übernahme aus, und der Operator entscheidet auf den Messwerten.

**Keine Zeitgrenze.** Die Freigabe verlangt keine Ersparnis: Eine Zeitgrenze fände keinen Fehler. Stattdessen nennt
jeder Lauf die Klassenzeit der übernommenen Klassen, die Zeit für Vergleich und Auswahl und die Summen je Grund. Die
Mehrzeit der Aufzeichnung steht im Messbericht; der einzelne Lauf kann sie nicht messen. Ein Lauf, in dem fast alles
fährt, kann deshalb länger dauern als heute.

**Was erst die Messung liefert:** der Rest je Slice über alle Testklassen, der Anteil von Initialisierung, Schema und
Start daran, die Mehrzeit und der Speicher der Aufzeichnung mit zwei Gruppen, die Zeit für Vergleich und Auswahl und der
Anteil der Klassenzeit, den fremde Archive sowie Umgebung und Argumente der JVM auslösen.

## Was damit gelockert wird

Das sind Lockerungen nach `AGENTS.md` §3.6; diese ADR ist die dort verlangte.

- **Merge ohne vollen E2E-Lauf.** Heute besteht vor jedem Merge mit E2E-Auslöser die ganze Suite am Stand, der nach
  `main` geht. Künftig stammen Ergebnisse unveränderter Klassen aus früheren Läufen.
- **Volle Läufe entfallen** unter den Bedingungen der Tabelle, auch an der Welle-Closure. Nach der ersten Welle mit
  Übernahme fährt deshalb meist kein voller Lauf mehr bis zum Release-Kandidaten.
- **Kein Nachweis der Überschneidung** in einem Lauf mit Übernahme (Nr. 6).

**Ein Fehler, der durchrutscht:** Viele Testklassen teilen eine Datenbank. Hinterlässt eine geänderte Klasse dort Daten,
an denen eine übernommene scheitern würde, bleibt das grün. Dazu kommen die Fälle nach
[ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md) §Was damit gelockert wird. Der volle Lauf der Welle-Closure
findet sie, wenn die Klasse dort rot wird, F6 also nur, wenn sie die Methode dort erreicht; bis dahin liegen sie auf
`main`. Entfällt dieser Lauf, findet sie erst der vor dem Release.

## Umfang der Ablösung

Alles hier nicht Genannte gilt fort.

| Stelle | Ausgang |
|---|---|
| [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) §Alternativen, Option E, Teil „Test-Impact je Testklasse“ | auch für beide Targets abgelöst |
| [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 3, „nie gestempelt … jeder E2E-Lauf“ | für beide Targets um die Einträge ergänzt; einen Stempel gibt es weiter nicht |
| [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 b) und [ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 4 c), Pflichtlauf an der Welle-Closure | bleibt, darf aber übernehmen, sobald der volle Lauf dort entfällt |
| [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 5 und [ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 4 d), E2E im Release-Gate | ein voller Lauf am selben Commit und Artefakt-Digest genügt |
| [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 1, „Sie bleiben nie gestempelt“, und [ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 4 b), „nie gestempelt“ | für beide Targets um die Einträge ergänzt; einen eingecheckten Stempel gibt es weiter nicht |
| [ADR-0112](0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 1, „laufen sie erneut“ | der erneute Lauf darf übernehmen |
| [ADR-0241](0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Nr. 1, „vollständige Suite“, Nr. 3, „Beide Gruppen enthalten Tests“ und Vorgabe aus dem ganzen Bestand, Nr. 4, „jeden erwarteten Fall genau einmal mit `PASS`“ | gilt für die fahrenden Klassen; der ganze Bestand bleibt Soll (Nr. 5), ein übernommener Fall zählt mit seinem früheren `PASS` |
| [ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md) Nr. 3, „Ihr Eingang sind die ausgeführten Methoden“ | auch für die Integration ergänzt um das, was allein ein früherer oder anderer gespeicherter bestandener Lauf benutzte (Nr. 11) |
| [ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md) Nr. 3, „und nicht für die übrigen“ | auch für die Integration: Eine Initialisierung außerhalb jeder Testklasse zählt für alle (Nr. 14) |
| [ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md) Nr. 6, „bei gleichem Eingang erst rot, dann grün“ | auch für die Integration ergänzt: nicht, wenn sich der Eingang eines mitgefahrenen Vorgängers geändert hat (Nr. 12) |
| [ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md) §Übergang Nr. 1, „dieselben Methoden“ | auch für die Integration: Eine nachgewiesen schwankende Methode und eine, die nachgewiesen nur nach anderen Testklassen läuft, sind keine Abweichung durch die Reihenfolge, eine zwischen Testklassen wandernde schon |
| [ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md) Nr. 4, „einen der sechs Gründe unten“, und die Tabelle dazu | für die Integration ergänzt um `VORGAENGER` (Nr. 13) |
| [ADR-0249](0249-ergebnisse-je-testklasse-uebernehmen.md) Nr. 8 | abgelöst für beide Targets |

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — immer alle Klassen | Einfachster Nachweis | 17 bis 20 min auch dann, wenn keine Klasse betroffen ist; für die meisten Läufe nennt niemand einen Fehler, den das findet |
| B — übernehmen nur bei wiederholten Läufen desselben Slice | Jeder Slice hat einen vollen Lauf | Der erste Lauf bleibt ganz; die 7 von 24 Slices mit wenigen Klassen gewinnen nichts |
| **C — übernehmen in jedem Lauf (gewählt)** | Gewinn im ersten und in jedem weiteren Lauf, gleiche Regeln wie in der Integration | Ein fehlender Eingang fällt erst im vollen Lauf auf |
| D — wie C, Änderungen am Start fahren nur feste Startklassen | Hochgerechnet 55 statt 65 % der Klassenzeit | Eine falsche Verdrahtung bleibt in den übrigen Klassen bis zur Welle-Closure unbemerkt |
| E — Testklassen mit weniger als der ganzen Anwendung | Kleinerer Eingang | Umbau der Komposition für höchstens 1 Punkt bei den Klassen, die nur Core und Datenbank brauchen |

## Konsequenzen

- Positiv: Betrifft ein Slice wenige Klassen, entfällt der größte Teil des Laufs. Nach einer roten Klasse fährt nicht
  alles neu.
- Negativ: 17 der 24 Slices führen trotzdem fast alles. Dafür wirken allein kürzere Starts und weniger Testdienste.
- Negativ: Der Schemagenerator läuft in jedem Lauf, auch wenn keine Klasse fährt, weil sein Ergebnis zum Eingang gehört.
- Negativ: Geänderter Runner und Abgleich heben die Freigabe für zwei Gruppen auf; ein neuer Freigabelauf ist fällig.
  Er zeichnet auf, damit der Speicherbedarf mit Aufzeichnung belegt ist.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Proben ohne Docker | Zwei gestellte Läufe mit anderem Port, Projektnamen, Laufverzeichnis und Arbeitsbaum: keine Klasse fährt; anderer Datenbankname oder unbekannte Variable: jede. Geänderter Inhalt einer angelegten Datei, geänderter Image-Digest, Aufruf oder Eingabe des Programms einer gelisteten Datei, nicht gelistete Datei: jede lesende | `make aufzeichnung-probe` |
| Proben ohne Docker | Auswahl von 0, 1, 2 und mehr Klassen; fehlender Eintrag einer nicht fahrenden, doppelte und fremde Klasse: kein Erfolg | `make aufzeichnung-probe` |
| Proben ohne Docker | Kindprozess: anderes Archiv, andere Umgebung, geänderte Methode treffen die startende Klasse; fehlende Kinddatei ist `KIND-UNVOLLSTAENDIG` | `make aufzeichnung-probe` |
| Proben ohne Docker | Klasse hinterlässt Daten, eine spätere ist rot: Der nächste und der übernächste Lauf fahren beide und bleiben rot, auch nach einem roten Lauf mit zwei Gruppen | `make aufzeichnung-probe` |
| Proben ohne Docker | Integrationseinheit: Klasse hinterlässt eine Rolle im Server, an der eine spätere scheitert: Der nächste Lauf fährt beide und bleibt rot, kein Stempel; nach der Korrektur fahren beide und bestehen | `make aufzeichnung-probe` |
| Proben ohne Docker | Zwei bestandene Läufe erreichen verschiedene Methoden: Jede davon geändert lässt die Klasse fahren, auch wenn der passende Eintrag sie nicht nennt; eine seit dessen Lauf unveränderte nicht. Räumt ein geänderter Vorgänger auf, ist die vorher rote Klasse nicht `WECHSELND` | `make aufzeichnung-probe` |
| Proben ohne Docker | Eine Methode läuft nur nach einer anderen Testklasse: Nach neun Läufen mit Auswahl lässt ihre Änderung die Klasse fahren; im Vergleich der Reihenfolgen ist sie erklärt, wenn sie im Lauf mit der Klasse an erster Stelle fehlt, sonst nicht. Ändert sich der Typ eines Feldes, fahren die Testklassen mit diesem Feld und keine andere; eine Initialisierung in der Vorbereitung trifft jede | `make aufzeichnung-probe`, `make klassenauswahl-probe` |
| Nachweis | Übernommene Klassen mit Herkunft; Nachweis mit Übernahme oder Aufzeichnung, wo ein voller Lauf verlangt ist: Exit 1; Welle-Closure ohne unbestätigte Übernahme: Übernahme gilt | `make e2e-report-selbsttest` |
| Bericht des Laufs | Nennt übernommene Klassenzeit, Zeit für Vergleich und Auswahl und Summen je Grund; Freigabe ohne Zeitangabe gilt | `make aufzeichnung-probe` |
| Eingebaute Fehler | Dieselben roten Klassen mit und ohne Übernahme | `make e2e-embedded` als Freigabelauf |
| Gegenprobe | Voller Lauf gegen vorhandene Einträge | beide Targets an der Welle-Closure |

Rote Mutationen: Ein Wert des Laufs zählt roh; eine unbekannte Variable zählt nicht; eine Klasse fehlt in beiden Listen;
eine steht in beiden Gruppen; eine einzelne Klasse verlangt zwei Gruppen; das Archiv des Kindprozesses fehlt im Eingang;
der Nachweis nennt eine übernommene Klasse gelaufen; ein Lauf mit Übernahme stellt den Stempel zur Anrechnung aus; die
Übernahme läuft ohne Freigabedatei; ein Widerspruch lässt Klassen bestätigt; nach einem roten Lauf fährt die rote Klasse
ohne ihre Vorgänger; eine Zeile der Liste zählt ohne Festlegung enger; allein der letzte Lauf bestimmt die Methoden;
verglichen wird mit dem Stand des anderen Eintrags; eine wandernde einmalige Methode gilt als schwankend; eine Klasse
ist trotz korrigiertem Vorgänger `WECHSELND`; eine vom Programm erzeugte Datei zählt ohne Zeile der Liste nicht; der
Image-Digest ihres Programms fehlt im Eingang; der Eintrag des Laufs mit allen Klassen fällt wie jeder andere weg; die
Vorbereitung einer Testklasse zählt für alle; eine Initialisierung in der Vorbereitung zählt nur für die Benutzer ihrer
Klasse.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der volle Lauf einer Welle-Closure einem Eintrag widerspricht (Messort: Laufnachweis und Closure-Notiz der Welle);
- die Läufe der ersten Welle mit Übernahme zusammen weniger Klassenzeit übernahmen, als Aufzeichnung, Vergleich und
  Auswahl kosteten (Messort: Summen in ihrer Closure-Notiz, Mehrzeit aus dem Messbericht);
- ein eingebauter Fehler der Freigabe nur im vollen Lauf rot wird (Messort: Messbericht).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2027-01-01 | Proposed | Vorgabe des Operators, feingranulare Stempel zuerst für die E2E zu bauen |
| 2027-01-02 | Accepted | Entscheidung des Auftraggebers samt den zugehörigen Spezifikationstexten; Review `2027-01-01-adr-0252-review` mit Nachschauen, dessen Befunde vor der Annahme eingearbeitet sind |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**. Spätere Korrekturen oder Schärfungen
entstehen als neue ADR mit `Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md` §Hard Rule für Accepted-ADRs).

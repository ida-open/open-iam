# Auswahl je Testklasse

## Vertrag

Ein Lauf fährt allein die Testklassen, deren Eingang sich gegenüber einem bestandenen Lauf geändert hat oder nicht
bestimmbar ist, und übernimmt für jede andere das gespeicherte Ergebnis mit Lauf und Commit. Was Eingang ist, welche
Gründe es gibt und wann ein Eintrag entsteht, legt `SPEC-542` Anm. 10 Nr. 13 fest, die Entscheidung trägt
[ADR-0249](../../docs/plan/adr/0249-ergebnisse-je-testklasse-uebernehmen.md).

Übernommen wird allein, was eine Freigabezeile in [`freigabe.tsv`](../../tools/repo/aufzeichnung/freigabe.tsv) nennt.
Ohne sie fährt jede Testklasse, und der Lauf nennt den Grund. Ebenso mit geänderter Sonde, Auswertung oder Datei, die
über den Vergleich entscheidet: Regelsatz, jede darin genannte Liste, das Laufskript und was der Regelsatz sonst unter
`skripte` nennt, `klassenauswahl.sh`, Auswertung und beide Gradle-Plugins. `klassenauswahl_dateien` zählt sie auf;
Freigabe, Freigabelauf und Stempel der Einheit benutzen diese eine Aufzählung. Nennt der Regelsatz eine Datei, die in
ihr fehlt, endet die Auswahl mit Exit 2. `gradle.sh` und `stempel.sh` stehen nicht darin: Sie übergeben der Auswahl
keinen Eingang. Gibt `gradle.sh` dem Testprozess anderes, als die Vorgabe nennt, fährt die Testklasse, die es benutzt.

Der Kern kennt weder Integration noch E2E. Ein Laufskript bindet
[`klassenauswahl.sh`](../../tools/repo/klassenauswahl.sh) ein; die Reihenfolge der Aufrufe steht in seinem Kopf. Ein
Ziel bringt mit:

| Was | Wo |
|---|---|
| Regelsatz: Geltung der Diensteinträge, Vorgängerinnen, Grenze der Zeit, Namen der Listen | `<name>.regelsatz` neben den Listen |
| Listen einmaliger Arbeit | wie in der [Aufzeichnung](aufzeichnung.md), vom Regelsatz durch Komma getrennt genannt |
| Werte, die je Lauf wechseln: Name, Regel, Grund | vom Regelsatz genannt |
| Testklassen, die immer fahren: Testklasse, Kennung, Ursache, offener Slice | vom Regelsatz genannt |
| Dateien, die ein gestartetes Programm im Test erzeugt: Pfad, Image, Aufruf, Quelle, Grund | vom Regelsatz genannt, oder `keine` |
| Laufskript und Build-Skript, die der Auswahl Angaben übergeben | vom Regelsatz unter `skripte` genannt |
| Jede Compose-Datei und jedes Skript, das Dienste startet | erstes Argument von `klassenauswahl_waehlen` |
| Ort des Laufverzeichnisses | `orte` im Arbeitsverzeichnis, vor der Auswahl |
| Arbeitsverzeichnis des Laufs mit `klassenpfad`, `testklassen`, `werkzeug` und `vorgabe` | Gradle-Task `klassenauswahlVorgabe` |

Nennt die Aufzeichnung eines Laufs eine Datei, die die Dienste bestimmt, und `klassenauswahl_waehlen` nicht, endet die
Auswahl mit Exit 2.

## Roter Lauf und Stempel

Jeder rote Lauf löscht das bestandene Ergebnis seiner roten Testklassen, gleich ob Auswahl und Aufzeichnung an waren.
Dasselbe gilt für jede gefahrene Testklasse ohne Ergebnis, etwa wenn der Testprozess in `@BeforeAll` stirbt. Endet der
Testprozess rot und keine Testklasse ist es, gilt kein Ergebnis dieses Laufs: `klassenauswahl_erklaert` sagt es dem
Laufskript, und es entwertet die Ergebnisse aller Testklassen, die es gefahren hat.
Wer nicht je Testklasse urteilt, etwa ein Lauf ohne Auswahl, ein Messlauf der Abdeckung oder ein Lauf, der vor dem
Urteil endet, ruft `klassenauswahl_verwerfen <ziel> [<Datei mit Testklassen>]`; ohne Datei gehen alle des Ziels.
Das entwertet allein bestandene Ergebnisse: Was eine rote oder wechselnde Testklasse festhält, bleibt. Der Aufruf
schreibt dazu einen Vermerk, den die nächste Auswahl einlöst wie den eines harten Endes.

Vor jedem Testprozess schreibt `klassenauswahl_vormerken`, welche Testklassen in Arbeit sind, neben die Einträge des
Ziels. `klassenauswahl_erledigt` löscht den Vermerk beim geordneten Ende, nach dem Urteil oder dem Verwerfen. Endet das
Laufskript durch `SIGKILL` oder mit dem Rechner, bleibt er. Die nächste Auswahl des Ziels fährt diese Testklassen mit
`NICHT-BESTANDEN`, verwirft ihr bestandenes Ergebnis und löscht den Vermerk. Der Vermerk eines laufenden Prozesses wirkt
nicht; einer, den sie nicht lesen kann, nennt jede Testklasse. Lässt er sich nicht schreiben, startet kein Testprozess.

Den Stempel der Einheit schreibt allein ein Lauf mit Auswahl oder einer mit `OPENIAM_KLASSENAUSWAHL_MODUS=aus`.
`stempel.sh` weist jeden anderen Modus, eine gesetzte Ablage und den Messlauf der Abdeckung mit Exit 2 ab.

## Aufbau einer Klasse

Zum Aufbau zählt, was die Spiegelung an einer Klasse liest, auch die Reihenfolge, in der die Klassendatei Felder,
Methoden, Schnittstellen, Record-Komponenten, innere und erlaubte Klassen, Parameter und Annotationen führt. Werden
zwei Felder getauscht, fährt jede Testklasse, die die Klasse benutzt. Ein umbenanntes `.java` oder `.kt` zählt
ebenso, weil ein Stacktrace die Quelldatei nennt. Nicht zählen Zeilennummern, Namen lokaler Variablen und Annotationen
an Anweisungen. Enthält eine Klassendatei ein Attribut, das die Auswertung nicht kennt, zählt die ganze Datei; dafür
gibt es keinen Fall, weil die Übersetzer dieses Repos kein solches schreiben.

## Was vom Rechner zählt

Betriebssystem, Architektur und Zeitzone mit ihren Regeln zählen für jede Testklasse (`JVM`). Jede Angabe, die die Sonde
aufzeichnet, hält die Auswahl gegen den Stand, oder `Eingang` nennt ihren Grund, warum sie nicht zählt. Kennt sie eine
Angabe oder Art nicht, fährt die Testklasse mit `UNGUELTIG`, und der Grund nennt die Angabe.

## Dateien im Laufverzeichnis

Das Laufskript legt sein Verzeichnis samt Inhalt vor der Auswahl an und nennt in `orte` je Ersatz aus der Liste
wechselnder Werte den Wert dieses Laufs. Eine dort gelesene Datei zählt dann mit ihrem Inhalt, und Regeln zur Datei
ersetzen darin, was je Lauf wechselt. Steht ein Ersatz mehrfach, etwa je Gruppe, zählt der Inhalt, wenn er an jedem Ort
derselbe ist; sonst fährt die Testklasse mit `UNGUELTIG`.

Was ein gestartetes Programm erst während des Tests schreibt, hat vor dem Lauf keinen Ort. Sein Inhalt folgt aus Image,
Aufruf und Eingabe des Programms. Nennt die Liste erzeugter Dateien Pfad und diese drei, zählen sie statt der Datei. Die
Auswahl prüft an jeder Testklasse, dass ihre Aufzeichnung das Image mit Digest, den Aufruf und die Quelle nennt; fehlt
eines, fährt sie mit `UNGUELTIG`, und der Grund nennt es. Jede andere Datei mit unbekanntem Ort ist `UNGUELTIG`.

## Schwankende Läufe und Vorgängerinnen

Arbeit im Hintergrund erreicht nicht in jedem Lauf dieselben Methoden. Ein Eintrag führt deshalb auch die Methoden,
Initialisierungen, Metadaten und Ressourcen, die allein ein früherer gespeicherter bestandener Lauf derselben
Testklasse benutzte; der Lauf nennt ihre Zahl. Je Testklasse bleiben höchstens acht bestandene Einträge, dazu der
jüngste eines Laufs, in dem alle Testklassen fuhren. Allein ein solcher Lauf zeigt, was eine Testklasse nur nach ihren
Vorgängerinnen ausführt, etwa weil diese Daten in einer gemeinsamen Datenbank hinterlassen.

Auch ein Lauf eines anderen Zweigs kann eine Methode erreicht haben, die der passende Eintrag nicht kennt. Jeder Eintrag
nennt deshalb den übersetzten Stand seines Laufs, der je Prüfsumme einmal neben den Einträgen liegt. Hat sich die
Methode seit diesem Stand geändert, fährt die Testklasse. Ihr Wert in dem anderen Eintrag zählt nicht, weil er aus
einem anderen Zweig stammen kann. Fehlt der Stand, ist der Grund `UNGUELTIG`.

`Klassenauswahl reihenfolge` hält drei Aufzeichnungen gegeneinander, zwei gleicher und eine umgekehrter Reihenfolge der
Testklassen. Was schon zwischen den gleichen schwankt, gilt als schwankend. Eine Methode, die allein mit der Reihenfolge
zu einer anderen Testklasse wandert, ist ungeklärt; sie gehört in die Liste einmaliger Arbeit (Exit 1). Jede andere
Abweichung ist erklärt, wenn die Methode in einem Lauf fehlt, in dem die Testklasse ohne Vorgängerin fuhr (`allein`);
der Bericht nennt sie mit Testklasse und Methode als `nach anderen`. Fehlt dieser Lauf, nennt er die Testklasse.

Mit `vorgaenger` auf `ja` hält ein roter Eintrag fest, welche Testklassen in derselben Gruppe vor der roten liefen. Sie
fahren mit dem Grund `VORGAENGER` mit, bis die rote einmal nach ihnen bestanden hat, auch wenn sich deren Eingang
geändert hat; in einem anderen Arbeitsbaum allein bei gleichem Eingang. Besteht die rote ohne sie, entsteht kein
Eintrag. Die Folge nennt `zusammen` im Arbeitsverzeichnis, die gelaufene Folge liest der Kern aus `reihenfolge`; das
Gradle-Plugin schreibt sie je Task. Hat ein Task mehrere Testprozesse, nennt `klassenauswahl_gruppen` je Testprozess
seine Ereignisse, und deren Folge gilt.

Das gilt nach jedem roten Lauf, auch nach einem vollen und einem mit abgeschalteter Auswahl. Hat eine Testklasse kein
Ergebnis, oder ist eine rot und ein Dienst der Testumgebung ausgefallen, entsteht kein roter Eintrag; dann fährt jede
Testklasse dieses Laufs wieder.

## `make klassenauswahl-listen`

Das Gate liest je Regelsatz die Ausnahmen, die wechselnden Werte und die erzeugten Dateien. Exit 2 mit Liste und Zeile
gibt es in der Liste der Ausnahmen bei fehlendem Feld, unbekannter Kennung, leerer Ursache, doppelter Zeile, unbekannter
Testklasse und abgeschlossenem oder fehlendem Slice, in der Liste der Werte bei einem Namen, den weder ein Skript noch
ein Quelltext nennt, in der Liste erzeugter Dateien bei fehlendem Feld, leerem Grund, doppelter Zeile, einem Pfad ohne
Wert des Laufs, einem Dienst ohne Image mit Digest und unbekannter Methode oder Ressource. Form, Regel und Muster der
Werte prüft `make aufzeichnung-werte-check`. `make docs-check-host` fährt `make klassenauswahl-listen` mit, weil ein
reiner Doku-Stand einen Slice abschließen kann.

## `make klassenauswahl-probe`

Gestellte Testklassen fahren mit dem Agenten der Aufzeichnung durch die Aufrufe von `klassenauswahl.sh`. Die Erwartung
nennt je Lauf genau die Klassen, die fahren. Ohne Netz, Docker und Gradle; kein Gate. Der Abschnitt zum Laufskript der
Integration fährt [`integration-test.sh`](../../tools/repo/integration-test.sh) mit Stellvertretern für Gradle und
Docker; `bash tools/repo/klassenauswahl-probe.sh laufskript` fährt ihn allein.

## `make klassenauswahl-freigabe`

`EINHEIT=<projekt> make klassenauswahl-freigabe` belegt die Auswahl für eine Integrationseinheit am sauberen Commit und
schreibt ihre Zeile in `freigabe.tsv`. Das Target läuft Stunden, braucht Docker und den Bericht von
`make contract-test`, ist kein Gate und kein Pflichtlauf. Es arbeitet in einem Klon außerhalb des Arbeitsbaums und mit
eigener Ablage; `stempel/` und die Einträge des Benutzers bleiben unberührt. Den Ablauf nennt der Kopf von
[`aufzeichnung-freigabe.sh`](../../tools/repo/aufzeichnung-freigabe.sh): drei Läufe zur Reihenfolge und je Testklasse,
die der Vergleich nennt, einer mit ihr an erster Stelle, ein voller Lauf und zwei mit Auswahl am selben Stand, je
eingebautem Fehler aus `fehler-<projekt>.tsv` ein voller und einer mit Auswahl, je Änderung unter `aenderungen/` die
Zeiten. Nach einem Abbruch setzt ein neuer Aufruf am selben Commit fort.

Die Messung bricht ab (Exit 2), wenn der Lauf am selben Stand eine Testklasse fährt, die `ausnahmen.tsv` nicht nennt.
Ebenso, wenn mit einem eingebauten Fehler keine Testklasse übernommen ist und eine gefahrene die Kennung des Fehlers
nicht als Grund nennt: Dann fuhr sie aus einem anderen Anlass, und ihr Rot belegt die Auswahl nicht.

Keine Zeile entsteht (Exit 1), wenn ein Fehler im vollen Lauf keine Testklasse rot macht, eine dort rote mit Auswahl
nicht rot ist, ein Grund mit bestimmbarem Eingang keinen Fehler hat, die Reihenfolge ungeklärt abweicht oder ein Wert
über seiner Grenze liegt.

## Ausgänge

| Exit | Bedeutung |
|---|---|
| 0 | jede Testklasse gelaufen und nicht rot, oder übernommen |
| 1 | eine Testklasse rot oder ohne Ergebnis, oder ein voller Lauf widerspricht einem Eintrag |
| 2 | Fehler der Eingabe, geänderter Stand während des Laufs, Unterschied ohne Grund: kein Ergebnis gilt, kein Eintrag entsteht |

## Grenze

- Was die [Aufzeichnung](aufzeichnung.md) nicht sieht, sieht die Auswahl nicht; der volle Lauf hält es gegen die
  Einträge.
- Ein ausgefallener Dienst macht für sich kein Ergebnis rot. Er verhindert Eintrag und Vermerk; rot ist der Lauf durch
  die Testklassen, die daran scheiterten.
- Eine Methode, die kein gespeicherter bestandener Lauf einer Testklasse erreichte, steht nicht in ihrem Eingang. Ändert
  sie sich, wird die Testklasse übernommen, auch wenn ihr nächster Lauf sie erreicht hätte. Der volle Lauf findet das.
- Besteht eine Testklasse nach der Änderung einer Methode, die allein ein früherer Lauf erreichte, gilt der neue Stand
  der Methode als bestätigt, auch wenn dieser Lauf sie nicht erreichte.
- Hat eine Testklasse eine Datei, die kein Stand nennt, mit anderem Inhalt gelesen, als nach dem Lauf da liegt, belegt
  ihr `PASS` den neuen Inhalt nicht; sie fährt im nächsten Lauf mit `UNGUELTIG`. Schreibt sie nach dem Lesen selbst
  dorthin oder ersetzt eine Regel Werte im Inhalt, fährt sie deshalb immer.
- Liegt eine gelesene Datei an einem Ort, den weder `orte` noch die Liste erzeugter Dateien nennt, fährt die Testklasse
  immer.
- Schreibt eine Testklasse durch einen Strom, den eine andere geöffnet hat, findet die Auswahl eine Änderung des
  Geschriebenen nicht und übernimmt eine dritte, die die Datei liest. Hat einmalige Arbeit die Datei angelegt, zählt ihr
  Inhalt.
- Endet das Laufskript durch `SIGKILL`, während ein eingecheckter Stempel mit gleichem Eingang vorliegt, bleibt dieser
  stehen; der Vermerk wirkt erst, wenn die Einheit wieder auswählt.
- Mit Auswahl ist der temporäre Ordner der Testprozesse je Aufruf von Gradle neu und leer. Liest eine Testklasse darin,
  was eine andere desselben Laufs schrieb, zählt es nicht, ebenso wenig der temporäre Ordner einer weiteren JVM.
- Die Version des Betriebssystemkerns zählt nicht.
- Ob Image, Aufruf und Quelle einer Zeile den Inhalt der erzeugten Datei ganz bestimmen, hält das Review; die Auswahl
  prüft, dass sie zählen.
- Nennt der Regelsatz `grenze-zeit` als `keine`, hält die Freigabe keine Zeit gegen die vollen Läufe; der Anteil der
  nicht bestimmbaren Gründe zählt weiter.
- Ein roter Lauf löscht das bestandene Ergebnis mit gleichem Eingang. Zeigte allein dieses, was die Testklasse nach
  ihren Vorgängerinnen ausführt, fehlt es, bis sie wieder in einem Lauf mit allen besteht.
- Steht `vorgaenger` im Regelsatz auf `nein`, fährt nach einem roten Lauf allein die rote Testklasse, auch wenn sie an
  Daten einer anderen scheiterte. Die Integration führt `ja`.
- Das Gate findet einen Namen auch in einem Kommentar; ob der Wert je Lauf wechselt, hält das Review.

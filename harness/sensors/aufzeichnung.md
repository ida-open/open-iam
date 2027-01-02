# Aufzeichnung des Eingangs je Testklasse

## Vertrag

Ein Werkzeug, kein Gate und kein Nachweis. `OPENIAM_AUFZEICHNUNG=1` vor `make integration-test` oder dem Target einer
Einheit fährt jede gewählte Einheit mit einem eigenen Agenten. Er hält je Testklasse fest, welche Methoden liefen und
was sie las, und die Vorschau sagt, welche Testklassen nach einer Änderung laufen müssten und warum. Übersprungen wird
nichts. Leer oder `0` ist aus; der Lauf ist dann derselbe wie ohne diese Einrichtung.

Ein Lauf mit Schalter ist ein Probelauf: `tools/repo/stempel.sh` liest und schreibt dabei keinen Stempel. Der Bericht
jeder Einheit unter `build/reports/integration-test/<Kennung>/` nennt in `aufzeichnung.txt` `Aufzeichnung an` oder
`Aufzeichnung aus`.

Teile:

- Der Agent liegt in `build-logic/src/main/java/openiam/aufzeichnung/`, die Sonde darunter in `sonde/`;
  `openiam.aufzeichnung` hängt ihn an den Task `integrationTest`.
- [`einmalig.tsv`](../../tools/repo/aufzeichnung/einmalig.tsv) nennt Methoden, deren Arbeit je JVM einmal geschieht
  oder einen eigenen Namen bekommt, je mit ihrer Einheit, dem Verzeichnis des Projekts.
- Die Liste wechselnder Werte einer Einheit nennt, was erst der Lauf vergibt, etwa Ordner und Projektname; ihre Regeln
  stehen unter „Werte“.
- [`ausnahmen.tsv`](../../tools/repo/aufzeichnung/ausnahmen.tsv) nennt Testklassen, deren Eingang auf Dauer nicht
  bestimmbar ist, je mit Kennung, Ursache und offenem Slice.
- `make aufzeichnung-probe` prüft beides an gestellten Testklassen, ohne Docker und Netz.

## Ablage

`build/aufzeichnung/<Kennung>/`, die vorige Aufzeichnung daneben unter `<Kennung>.vorher/`. Text in UTF-8, Felder durch
Tabulator getrennt, Zeilen in fester Ordnung. Daneben liegt `.schluessel`, siehe „Werte“.

| Datei | Inhalt |
|---|---|
| `kopf` | Format, Kennung, Commit, Arbeitsbaum, Ergebnis, je Testklasse ihr Testprozess, je Datei ihre Prüfsumme |
| `stand.tsv` | der übersetzte Stand: Aufbau, Verweise und Rümpfe je Klasse, Ressourcen, Tabellen, Archive, Dienste, Dateien des Build-Rahmens |
| `jvm-<n>/klasse-<Testklasse>.tsv` | Ergebnis und Eingang einer Testklasse |
| `jvm-<n>/init.tsv` | statische Initialisierungen; eine Methode zählt für jede Testklasse, die deren Klasse benutzt |
| `jvm-<n>/einmalig.tsv` | was für jede Testklasse dieses Testprozesses zählt |
| `jvm-<n>/gemeinsam.tsv` | Argumente, Systemeigenschaften, Umgebung, Einrichtung, geladene Archive, Fehler des Agenten |
| `jvm-<n>/laufzeit.tsv` | Millisekunden je Testklasse |

Zeilen eines Eingangs: `m` Methode mit Abschnitt, `c` geladene Klasse, `n` gesuchter Name, `r` Ressource, `d` Datei des
Arbeitsbaums, `o` Datei oder Programm mit der Prüfsumme jedes gelesenen Inhalts, `k` weitere JVM. Fragt der Test allein
nach einem Pfad, auch im Arbeitsbaum, steht unter `o` die Antwort als Prüfsumme: `Abfrage` mit Art, Ausführbarkeit und
Ziel eines Verweises, `Größe` dazu mit der Länge, `Ort` mit dem Pfad ohne Verweise. In
`einmalig.tsv` steht hinter `c` und `n` ein Grund: `suche` für das, was allein die Suche nach Testklassen vor dem ersten
Test lud oder fand, sonst, warum es für jede Testklasse zählt.

Eine Testklasse benutzt die Klassen, die sie lädt oder sucht und die eine ihrer ausgeführten Methoden nennt, dazu die
Kette ihrer Typen. Aus `init.tsv` kommen die Methoden dieser Klassen hinzu und was sie nennen, bis nichts mehr
hinzukommt. Dass die Suche oder eine Initialisierung eine Klasse lud, zählt für sich nicht; ein vergeblich gesuchter
Name zählt für jede Testklasse, ebenso eine Klasse, die eine Initialisierung über `Class.forName` oder eine Bibliothek
sucht.

JUnit bereitet eine Testklasse vor, bevor es ihren Beginn meldet. Was es dabei lädt, zählt zu dieser Testklasse,
innerhalb einer Testklasse zur laufenden; ein vergeblich gesuchter Name zählt auch hier für jede. Für jede Testklasse
zählt, was Projektcode oder eine andere Bibliothek zwischen zwei Testklassen lädt, was ein `ServiceLoader` findet und
was nach der letzten geladen wird. Dasselbe gilt, wenn eine andere Bibliothek die Hilfsklassen von JUnit benutzt, auch
in einer laufenden Testklasse: Als von JUnit geladen gilt allein, was vom Laden bis zum Testprozess von Gradle nur Code
aus JDK und JUnit auf dem Stapel hat. Läuft eine statische Initialisierung außerhalb jeder Testklasse, zählen ihre
Methoden ebenfalls für jede: Sie setzt womöglich Zustand, den eine Testklasse liest, ohne die Klasse zu nennen.

Wirkt eine Initialisierung innerhalb einer Testklasse nach außen, trägt sie sich etwa in einem gemeinsamen Verzeichnis
ein oder setzt sie eine Systemeigenschaft, gehört sie nach `einmalig.tsv`: Die Liste geht der Zuordnung über die Klasse
vor.

## Werte

Werte der Umgebung und der Systemeigenschaften, Zuweisungen in Argumenten, das Wort hinter einer Option wie `--password`
und der Inhalt von Dateien außerhalb des Arbeitsbaums stehen in keiner Datei und keiner Ausgabe im Klartext, sondern als
Prüfsumme mit einem zufälligen Schlüssel. Er liegt in `build/aufzeichnung/.schluessel`, entsteht beim ersten Lauf und
ist allein für den Besitzer lesbar; hat eine andere Person Rechte daran, startet der Testprozess nicht. Ein Lauf mit
einem anderen Schlüssel, etwa auf einem anderen Rechner, ist nicht vergleichbar und ergibt `UNGUELTIG`. Die Vorschau
nennt den Namen und `neu`, `entfallen` oder `geändert`.

Ein Wert, den erst der Lauf vergibt, unterscheidet sonst jeden Lauf vom vorigen. Die Konfiguration des Testprozesses
nennt dafür unter `wechselnd` eine Liste, je Zeile Name, Regel, Muster, Ersatz und Grund:

| Regel | Wirkung |
|---|---|
| `teil` | im Wert des Namens steht der Ersatz für jeden Treffer des Musters; `*` nennt jeden Wert, Pfad und jedes Argument, `Datei <Pfad>` den Inhalt einer Datei |
| `wert` | der Wert des Namens folgt ganz dem Muster; überall, wo er vorkommt, steht der Ersatz, bei weniger als sechs Zeichen allein unter seinem Namen. Nicht für Geheimnisse: Die Konfiguration einer weiteren JVM nennt ihn bis zum Abschluss lesbar |
| `verzeichnis` | wie `wert`; eine Datei darin zählt mit ihrem Inhalt und dem Pfad hinter dem Ersatz |
| `gesetzt` | statt des Werts steht der Ersatz, ein leerer Wert bleibt leer; Muster `-` |
| `pfade` | Liste von Pfaden, getrennt durch Doppelpunkt oder Komma: Außerhalb des Arbeitsbaums zählt allein der Name der Datei; Muster `-` |

`make aufzeichnung-werte-check` in `make gates` liest `tools/repo/aufzeichnung/wechselnd*.tsv` mit der Klasse, die auch
die Sonde benutzt, und weist einen Namen unter `wert` oder `verzeichnis` ab, der ein Passwort, Secret, Token oder einen
Key benennt. Ein Geheimnis unter einem anderen Namen sieht die Prüfung nicht.

Was ein Muster nicht trifft, zählt mit dem rohen Wert. Der Testprozess startet nicht, wenn ein Muster in leerem Text
oder in üblichen Wörtern, Zahlen, Pfaden und Adressen etwas trifft; ein Muster wie `[0-9]+` braucht einen Zusammenhang,
etwa `(?<=/)start-[0-9]+`. Ohne Liste wechselt allein der Name des Compose-Projekts der Integration.

## Vorschau

Nach einem Lauf mit Schalter vergleicht die Vorschau die vorige Aufzeichnung mit der neuen und schreibt nach
`build/reports/integration-test/<Kennung>/vorschau/`: `vorschau.tsv` (Testklasse, Grund, Gegenstand, Datei),
`summen.tsv` (je Grund Klassen und Laufzeit, auch derer, die allein deshalb laufen) und `fehlend.tsv` (Geändertes, das
es am Stand der Aufzeichnung nicht gibt).

| Grund | Bedeutung |
|---|---|
| `METHODE`, `AUFBAU`, `RESSOURCE` | eine ausgeführte Methode, der Aufbau einer benutzten Klasse oder eine gelesene oder vergeblich gesuchte Ressource ist anders, oder eine Datei oder ein Programm außerhalb des Arbeitsbaums |
| `SCHEMA`, `EINRICHTUNG`, `BIBLIOTHEK`, `DIENST`, `JVM`, `UMGEBUNG` | ein gemeinsamer Eingang ist anders; er trifft jede Testklasse |
| `NEU` | die Testklasse hat keine Aufzeichnung |
| `NICHT-BESTANDEN` | ihr letztes Ergebnis ist nicht `PASS` |
| `UNGUELTIG` | die Aufzeichnung ist beschädigt, von anderem Format, mit einem anderen Schlüssel entstanden oder der Agent konnte eine Klasse nicht umsetzen |
| `KIND-UNVOLLSTAENDIG` | sie startete eine weitere JVM, deren Trefferdatei fehlt |
| `DATEI` | sie liest eine Datei des Arbeitsbaums außerhalb des Klassenpfads |

Einen Auffanggrund gibt es nicht: Ein Unterschied ohne Zuordnung beendet die Vorschau.

## Ausgänge

- Mit Schalter gilt der Exit der Einheit. Gelingen die Fälle und scheitert Abschluss oder Vorschau, ist es Exit 2.
- Exit 2 vor dem ersten Test: ein anderer Wert des Schalters oder der Schalter zusammen mit
  `OPENIAM_DURCHSTICH_ABDECKUNG`.
- Keine gültige Aufzeichnung entsteht, wenn der Testprozess abbricht oder sich im Lauf eine Datei des Arbeitsbaums
  ändert; die Meldung nennt sie, die vorige Aufzeichnung bleibt. Ein roter Fall lässt die Aufzeichnung gültig.
- Ruft Projektcode in einer statischen Initialisierung `ClassLoader.loadClass`, endet der Abschluss mit Exit 2 und nennt
  die Methode: Das ist vom Laden durch die JVM nicht zu unterscheiden. `Class.forName` ist zulässig.
- Nennt eine Zeile von `einmalig.tsv` keine Klasse oder Methode ihrer Einheit oder eine unbekannte Einheit, endet der
  Abschluss mit Exit 2, auch nach einer Umbenennung.
- Die Vorschau endet mit Exit 2 bei einer unbekannten Angabe, mit der Testklasse, und bei einer fehlerhaften Zeile der
  Ausnahmen, mit ihrer Nummer.

## Grenze

- Die Generator-Einheiten fahren keinen Testprozess; für sie entsteht keine Ablage.
- Ob ein `java`, das ein anderes Programm startet, etwa eine Shell, lief, sieht die Sonde nicht.
- Was nativer Code oder ein anderes Programm liest, sieht sie nicht; vom Programm zählt die Datei selbst.
- Fragt ein Test nach dem Alter, dem Eigentümer oder erweiterten Attributen einer Datei, zählt allein, ob es sie gibt
  und wie groß sie ist: git und der Build übertragen das Übrige nicht. Auch freier Platz und Meldungen eines
  `WatchService` zählen nicht.
- Was ein Aufruf zum Anlegen, Löschen, Kopieren oder Umbenennen vorfindet, zählt nicht. Ein Test, dessen Ergebnis davon
  abhängt, ob `createNewFile` oder `deleteIfExists` etwas vorfand, fragt vorher nach dem Pfad.
- Behält ein statisches Objekt einen Wert, den die erste Testklasse außerhalb einer Initialisierung berechnet hat, zählt
  die Arbeit allein zu ihr. Eine solche Methode gehört nach `einmalig.tsv`, mit dem Abschnitt `initialisierung`, wenn
  allein die Benutzer ihrer Klasse zählen; von selbst fällt sie nicht auf.
- Das Laden einer Klasse zählt zu der Testklasse, die es auslöst; die Reihenfolge bestimmt, welche das ist. Zählt
  dadurch eine Initialisierung einmal zu einer Testklasse und einmal nicht, meldet der Vergleich der Reihenfolgen die
  Methode. Sie gehört dann mit dem Abschnitt `einmalig` in die Liste.
- Ein Compose-Wert mit absolutem Pfad oder einem Pfad außerhalb des Arbeitsbaums zählt als Text, nicht mit dem Inhalt
  der Datei.
- Eine Variable, die kein Code liest und deren Name weder das JDK, die Sprache, Docker, PostgreSQL noch das Repository
  betrifft, zählt nicht. Liest Projektcode oder eine Bibliothek die ganze Umgebung, zählt jede. Ausgenommen sind Gradle
  und JUnit für sich, alles vor dem ersten Test und aus dem PostgreSQL-Treiber `PgPassParser` und
  `PgServiceConfParser`: Dort zählen allein `PGPASSFILE`, `PGSERVICEFILE` und `PGSYSCONFDIR`. Die Probe hält diese Liste
  gegen den gepinnten Treiber.
- Öffnet eine Bibliothek oder eine statische Initialisierung des JDK eine Datei für sich, zählt sie für jede
  Testklasse, ebenso ein Archiv, das ein eigener Klassenlader außerhalb des Klassenpfads öffnet. Liest eine Bibliothek
  so eine Datei des Arbeitsbaums, läuft jede Testklasse mit `DATEI`.
- Liest Code die Umgebung über `ProcessBuilder.environment()`, sieht die Sonde das nicht; die Methode dient sonst dem
  Setzen von Variablen eines gestarteten Programms.
- Was die lesende Testklasse samt ihrer weiteren JVM oder einmalige Arbeit in diesem Lauf selbst erzeugt hat, zählt
  nicht, auch nicht als Name in einem Verzeichnis. Kommt eine andere Testklasse, eine Initialisierung oder ein Programm
  als Schreiber in Frage, zählt der Inhalt. Ein Programm erkennt die Sonde daran, dass danach eine andere Datei unter
  dem Pfad liegt, dass niemand sonst sie anlegte, oder bei einer Datei aus einmaliger Arbeit daran, dass Zeit oder
  Prüfsumme sich ohne gesehenes Schreiben änderten. So findet sie auch einen Strom, den einmalige Arbeit offen ließ.
  Überschreibt ein Programm eine Datei, die die Testklasse selbst angelegt hat, gilt die Testklasse als Erzeugerin.
  Schreibt eine Testklasse durch einen Strom, den eine andere geöffnet hat, sieht die Sonde das nicht.
- Ein Kennwort in einem anderen Wort eines Aufrufs, etwa hinter `-p`, steht im Klartext, wenn es keine Variable trägt.
- Dateien im Ordner der JVM für temporäre Dateien zählen nicht, außer in einem Verzeichnis aus der Liste wechselnder
  Werte.
- Die Version des Betriebssystemkerns zählt nicht, Name und Architektur des Betriebssystems zählen.
- Fehlt dem JDK eine Stelle, an der die Sonde Dateien, Namen, Fäden oder Prozesse verzeichnet, startet der Testprozess
  nicht und die Meldung nennt sie.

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
  oder einen eigenen Namen bekommt.
- [`ausnahmen.tsv`](../../tools/repo/aufzeichnung/ausnahmen.tsv) nennt Testklassen, deren Eingang auf Dauer nicht
  bestimmbar ist, je mit Kennung, Ursache und offenem Slice.
- `make aufzeichnung-probe` prüft beides an gestellten Testklassen, ohne Docker und Netz.

## Ablage

`build/aufzeichnung/<Kennung>/`, die vorige Aufzeichnung daneben unter `<Kennung>.vorher/`. Text in UTF-8, Felder durch
Tabulator getrennt, Zeilen in fester Ordnung.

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
Arbeitsbaums, `k` weitere JVM. Das Feld `suche` kennzeichnet, was allein die Suche nach Testklassen vor dem ersten Test
lud oder fand.

Eine Testklasse benutzt die Klassen, die sie lädt oder sucht und die eine ihrer ausgeführten Methoden nennt, dazu die
Kette ihrer Typen. Aus `init.tsv` kommen die Methoden dieser Klassen hinzu und was sie nennen, bis nichts mehr
hinzukommt. Dass die Suche oder eine Initialisierung eine Klasse lud, zählt für sich nicht; ein vergeblich gesuchter
Name zählt für jede Testklasse, ebenso eine Klasse, die eine Initialisierung über `Class.forName` oder eine Bibliothek
sucht.

Wirkt eine Initialisierung nach außen, trägt sie sich etwa in einem gemeinsamen Verzeichnis ein oder setzt sie eine
Systemeigenschaft, gehört sie nach `einmalig.tsv`: Die Liste geht der Zuordnung über die Klasse vor.

## Vorschau

Nach einem Lauf mit Schalter vergleicht die Vorschau die vorige Aufzeichnung mit der neuen und schreibt nach
`build/reports/integration-test/<Kennung>/vorschau/`: `vorschau.tsv` (Testklasse, Grund, Gegenstand, Datei),
`summen.tsv` (je Grund Klassen und Laufzeit, auch derer, die allein deshalb laufen) und `fehlend.tsv` (Geändertes, das
es am Stand der Aufzeichnung nicht gibt).

| Grund | Bedeutung |
|---|---|
| `METHODE`, `AUFBAU`, `RESSOURCE` | eine ausgeführte Methode, der Aufbau einer benutzten Klasse oder eine gelesene oder vergeblich gesuchte Ressource ist anders |
| `SCHEMA`, `EINRICHTUNG`, `BIBLIOTHEK`, `DIENST`, `JVM`, `UMGEBUNG` | ein gemeinsamer Eingang ist anders; er trifft jede Testklasse |
| `NEU` | die Testklasse hat keine Aufzeichnung |
| `NICHT-BESTANDEN` | ihr letztes Ergebnis ist nicht `PASS` |
| `UNGUELTIG` | die Aufzeichnung ist beschädigt, von anderem Format oder der Agent konnte eine Klasse nicht umsetzen |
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
- Die Vorschau endet mit Exit 2 bei einer unbekannten Angabe, mit der Testklasse, und bei einer fehlerhaften Zeile der
  Ausnahmen, mit ihrer Nummer.

## Grenze

- Die Generator-Einheiten fahren keinen Testprozess; für sie entsteht keine Ablage.
- Ob ein `java`, das ein anderes Programm startet, etwa eine Shell, lief, sieht die Sonde nicht.
- Was nativer Code liest, sieht sie nicht; ebenso Dateien außerhalb des Arbeitsbaums.
- Die Umgebung zählt, soweit der Testprozess eine Variable über `System.getenv` beim Namen nennt oder ihr Name das JDK,
  die Sprache, Docker, PostgreSQL oder das Repository betrifft. Ein Auszug der ganzen Umgebung zählt nicht.
- Die Version des Betriebssystemkerns zählt nicht, Name und Architektur des Betriebssystems zählen.
- Fehlt dem JDK eine Stelle, an der die Sonde Dateien, Namen, Fäden oder Prozesse verzeichnet, startet der Testprozess
  nicht und die Meldung nennt sie.

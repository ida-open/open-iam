# Auswahl je Testklasse

## Vertrag

Ein Lauf fährt allein die Testklassen, deren Eingang sich gegenüber einem bestandenen Lauf geändert hat oder nicht
bestimmbar ist, und übernimmt für jede andere das gespeicherte Ergebnis mit Lauf und Commit. Was Eingang ist, welche
Gründe es gibt und wann ein Eintrag entsteht, legt `SPEC-542` Anm. 10 Nr. 13 fest, die Entscheidung trägt
[ADR-0249](../../docs/plan/adr/0249-ergebnisse-je-testklasse-uebernehmen.md).

Übernommen wird allein, was eine Freigabezeile in
[`freigabe.tsv`](../../tools/repo/aufzeichnung/freigabe.tsv) nennt. Ohne sie, mit geänderter Sonde, Auswertung oder
Liste einmaliger Arbeit fährt jede Testklasse, und der Lauf nennt den Grund.

Der Kern kennt weder Integration noch E2E. Ein Laufskript bindet
[`klassenauswahl.sh`](../../tools/repo/klassenauswahl.sh) ein; die Reihenfolge der Aufrufe steht in seinem Kopf. Ein
Ziel bringt mit:

| Was | Wo |
|---|---|
| Regelsatz: Geltung der Diensteinträge, Vorgängerinnen, Grenze der Zeit, Namen der drei Listen | `<name>.regelsatz` neben den Listen |
| Liste einmaliger Arbeit | wie in der [Aufzeichnung](aufzeichnung.md) |
| Werte, die je Lauf wechseln: Name, Regel, Grund | vom Regelsatz genannt |
| Testklassen, die immer fahren: Testklasse, Kennung, Ursache, offener Slice | vom Regelsatz genannt |
| Arbeitsverzeichnis des Laufs mit `klassenpfad`, `testklassen`, `werkzeug` und `vorgabe` | Gradle-Task `klassenauswahlVorgabe` |

## Schwankende Läufe und Vorgängerinnen

Arbeit im Hintergrund erreicht nicht in jedem Lauf dieselben Methoden. Ein Eintrag führt deshalb auch die Methoden,
Initialisierungen, Metadaten und Ressourcen, die allein ein früherer gespeicherter bestandener Lauf derselben
Testklasse benutzte; der Lauf nennt ihre Zahl.

Mit `vorgaenger` auf `ja` hält ein roter Eintrag fest, welche Testklassen in derselben Gruppe vor der roten liefen. Sie
fahren mit dem Grund `VORGAENGER` mit, bis die rote einmal nach ihnen bestanden hat, auch wenn sich deren Eingang
geändert hat; in einem anderen Arbeitsbaum allein bei gleichem Eingang. Besteht die rote ohne sie, entsteht kein
Eintrag. Die Folge nennt `zusammen` im Arbeitsverzeichnis, die gelaufene Folge liest der Kern aus `reihenfolge`; das
Gradle-Plugin schreibt sie.

## `make klassenauswahl-listen`

Das Gate liest je Regelsatz beide Listen. Exit 2 mit Liste und Zeile gibt es bei fehlendem Feld, unbekannter Kennung
oder Regel, leerem Grund, doppelter Zeile, unbekannter Testklasse, abgeschlossenem oder fehlendem Slice und bei einem
Namen, den weder ein Skript noch ein Quelltext nennt. `make docs-check-host` fährt dieselbe Prüfung, weil ein reiner
Doku-Stand einen Slice abschließen kann.

## `make klassenauswahl-probe`

Gestellte Testklassen fahren mit dem Agenten der Aufzeichnung durch die Aufrufe von `klassenauswahl.sh`. Die Erwartung
nennt je Lauf genau die Klassen, die fahren. Ohne Netz, Docker und Gradle; kein Gate.

## Ausgänge

| Exit | Bedeutung |
|---|---|
| 0 | jede Testklasse gelaufen und nicht rot, oder übernommen |
| 1 | eine Testklasse rot oder ohne Ergebnis, ein Dienst ausgefallen, oder ein voller Lauf widerspricht einem Eintrag |
| 2 | Fehler der Eingabe, geänderter Stand während des Laufs, Unterschied ohne Grund: kein Ergebnis gilt, kein Eintrag entsteht |

## Grenze

- Was die [Aufzeichnung](aufzeichnung.md) nicht sieht, sieht die Auswahl nicht; der volle Lauf hält es gegen die
  Einträge.
- Der Abschnitt `initialisierung` der Liste einmaliger Arbeit ist Exit 2, solange die Sonde ihn nicht kennt.
- Eine Methode, die noch kein bestandener Lauf einer Testklasse erreichte, steht nicht in ihrem Eingang. Ändert sie
  sich, wird die Testklasse übernommen, auch wenn ihr nächster Lauf sie erreicht hätte. Der volle Lauf findet das.
- Steht `vorgaenger` im Regelsatz auf `nein`, fährt nach einem roten Lauf allein die rote Testklasse, auch wenn sie an
  Daten einer anderen scheiterte.
- Das Gate findet einen Namen auch in einem Kommentar; ob der Wert je Lauf wechselt, hält das Review.

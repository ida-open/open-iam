# Nachschau zum Review von slice-843 — 2027-01-02

**Gegenstand:** F-1 bis F-8 am Stand `09570e8bc`, dazu V-5 aus der Verifikation zu slice-842 und Commit `75985a7c8`.
Nicht Gegenstand ist die Zuordnung der JUnit-Vorbereitung in der Sonde; sie ändert slice-845.

**Läufe:** in Wegwerfkopien, mit den gestellten Testklassen und Stellvertretern der Proben. Eigene Gegenbeispiele am
festen Stand; die Proben gegen eine Kopie, in der die Korrekturen zurückgenommen sind. Kein Gate, kein Docker, kein E2E.

## Frühere Findings

| ID | Ergebnis | Selbst nachgestellt | Fall ohne die Korrektur |
|---|---|---|---|
| F-1 | behoben | Nach rotem Lauf mit `aus` und nach rotem Messlauf endet der nächste Lauf mit Exit 1, der übernächste auch; ein grüner Lauf mit `aus` lässt die Einträge stehen | rot: Lauf rot `aus`, Messlauf, Probelauf, ohne Freigabe, voll, Abbruch |
| F-2 | behoben | `freigabelauf`, `voll`, unbekannter Modus, eigene Ablage und Messlauf enden mit Exit 2 ohne Stempel; `auswahl` und `aus` stempeln allein nach Exit 0 des Laufskripts | rot: Freigabelauf, voller Lauf, fremde Ablage, je mit und ohne Stempel |
| F-3 | behoben | Wechsel des wirklichen `/etc` von Berlin auf Tokio: jede Testklasse fährt mit `JVM`, der Lauf ist rot. Betriebssystem und Architektur nur gestellt | rot: Regeln, Ziel, Name, `timezone`, Betriebssystem, Architektur |
| F-4 | behoben | Mein Gegenbeispiel mit neuer Zeile in der Liste wechselnder Werte: Übernahme aus, mit Grund | rot: jede Datei der Aufzählung |
| F-5 | behoben | über die Probe | rot: einmalige Liste, Liste wechselnder Werte, `klassenauswahl.sh` |
| F-6 | behoben | über die Probe | rot: Regelsatz und jede Liste |
| F-7 | behoben | über die Probe | rot: fremdes Verzeichnis |
| F-8 | behoben | gelesen | entfällt |

F-4 bis F-6 benutzen eine Aufzählung (`klassenauswahl_dateien`): Regelsatz, jede darin genannte Liste,
`klassenauswahl.sh`, Auswertung mit Sonde, beide Plugins. Nennt sie eine Liste des Regelsatzes nicht, oder fehlt eine
Datei, ist das Exit 2.

## V-5 und `75985a7c8`

- **V-5 ist behoben.** Überschreibt ein Programm die Datei aus einmaliger Arbeit an Ort und Stelle, fährt die lesende
  Testklasse nach der Änderung mit und wird rot. Ohne die neue Prüfung wird sie übernommen; dann sind fünf Fälle der
  Probe rot. Preis: Die lesende Testklasse fährt in jedem Lauf, mit genanntem Grund.
- **`75985a7c8` behebt allein unnötige Läufe, keinen echten Fehler.** Schreibt eine Testklasse über einen zweiten Namen
  und liest die Datei selbst, fuhr sie ohne den Commit in jedem Lauf; mit ihm wird sie übernommen. Liest eine andere
  Testklasse die Datei, fährt diese mit und ohne den Commit, und eine Änderung macht sie rot. Einen Weg, auf dem der
  Commit eine falsche Übernahme neu ermöglicht, habe ich nicht gefunden; geprüft sind harter Verweis, symbolischer
  Verweis und zweiter Name zusammen mit einem offenen Strom.

## Neue Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | `integration-test.sh` übergibt der Auswahl die Compose-Datei und den Zustand der Dienste, steht aber nicht in der Aufzählung. Nach einer fehlerhaften Änderung dort gilt die Freigabe weiter. Der Stempel der Einheit verfällt. | [ADR-0249](../plan/adr/0249-ergebnisse-je-testklasse-uebernehmen.md) §Übergang | `klassenauswahl.sh` · `klassenauswahl_dateien` | ja — gelesen | Freigabe gilt für Ungeprüftes |

N-1 setzt einen neuen Fehler im Skript voraus; heute ist keiner da. ADR und Spezifikation verlangen die Datei nicht.
Es genügt, sie aufzunehmen oder die Grenze in der Sensor-Beschreibung zu nennen.

## Nicht geprüft

Am unveränderten Stand liefen von `klassenauswahl-probe.sh` der Teil zum Laufskript (58 Läufe, grün) und die Abschnitte
zu Rechner, ungesehenem Schreiben und Freigabe, nicht die übrigen; von `integration-probe.sh` alles vor den
Klasseneinträgen. Meine gekürzte
Fassung meldete auch am unveränderten Stand `A15 frei`, weil ihr der vorbereitende Lauf fehlt; das ist kein Befund.
Nicht
geprüft sind außerdem Läufe mit Docker, Zeiten und DoD.

## Verdikt der Nachschau

**Merge-blockierend:** nein. F-1 bis F-8 und V-5 sind behoben. N-1 blockiert nicht.

# Zwei Embedded-Läufe auf einem Host

**Ergebnis:** Auf dem geprüften Rechner bestand das Paar `make e2e-embedded` × `make e2e-embedded` die Paarprobe.
Für andere Targets, andere Rechner und nicht koordinierte Aufrufe gilt dieser Beleg nicht.

Stand `7ee3b17ab`, 28.12.2026, 20 logische CPUs, 31 GiB RAM. Der Runner reservierte zwei Kerne und
2 GiB für den Host. Beide Profile zusammen belegten 18 Kernäquivalente und 12 GiB. Während des Versuchs
liefen keine anderen Projekt-Builds. Der erste Paarlauf nutzte einen warmen und einen kalten Gradle-Stand.
Die Laufzeiten belegen die Überlappung. Sie tragen keine Prognose für einen anderen Lieferstand.

| Lauf | Start | Ende | Sekunden | Ergebnis |
|---|---|---|---:|---|
| Kontrolle | 17:37:21 | 17:57:36 | 1215 | 368 grün |
| A | 17:57:38 | 18:19:00 | 1281 | 368 grün |
| B | 17:57:38 | 18:22:02 | 1464 | 368 grün |
| Partner | 18:22:04 | 18:42:22 | 1218 | 368 grün |
| Gezielter Abbruch | 18:22:04 | 18:22:42 | 38 | SIGINT, Exit −2 |

Jeder vollständige Lauf ergab die gleiche sortierte Liste aus Task, Klasse, Fall und Ergebnis.
SHA-256 der JSON-Daten in der Vergleichsprobe:
`a57706433eee34fa199794eb8c0b235076e6a71d3004ee3f061fd4a5666287a7`.
Beide vollständigen Partner liefen gleichzeitig für 1.280 Sekunden. Nach dem Abbruch lief der andere Partner
noch 1.180 Sekunden weiter. Keine gemessene Kontrollgruppe meldete eine Speichertötung. Kein Timeout.
Der Runner endete mit Exit 0. Die Reservierungsablage enthielt anschließend nur die Sperrdatei.
Die PostgreSQL-Ports werden dynamisch vergeben. Für das vollständige Paar waren es 40666 und 40675,
für das Abbruchpaar 40761 und 40760. Der Beobachter sah getrennte Netze, Volumes und Gradle-Verzeichnisse.
Der Treiber prüfte den Abbau der gemeldeten Projekte vor dem Freigeben ihrer Reservierungen.

Ein früherer Kontrollversuch mit drei Archivplätzen scheiterte am vierten Archivdienst. Zwei verbliebene
Archivprojekte dieses Versuchs wurden gezielt abgebaut und die verwaiste Reservierung erst danach entfernt.
Für weitere Messungen gelten vier Archivplätze. Die Stichproben können sehr kurzlebige Dienste übersehen.
Die Freigabe setzt weiterhin die gemeinsame Startentscheidung und die Prüfung auf fremde laufende Arbeit voraus.

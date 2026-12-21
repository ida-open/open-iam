# Skalierung mit konfigurierter Identity- und Archivbindung

Am 20. Dezember 2026 verarbeiteten beide Profile je fünf Paare mit 10.000 Aufträgen pro Lauf.
Profil A erreichte den geforderten Faktor 1,6 mit einer gemessenen Beschleunigung von **1,704**.
Profil B erreichte mit einem Replikat 60,75 und mit zwei Replikaten 71,55 Aufträge pro Sekunde.
Alle 20 Ergebnisprüfungen, die 30 Gegenproben von A und die 19 Gegenproben von B bestanden.
`make skalierungsmessung` endete mit Status 0.

## Ergebnisse

| Profil | Replikate | Median Laufzeit (s) | Median Aufträge/s | Vorschub des Rechtezählers pro Lauf |
|---|---:|---:|---:|---:|
| A, Identity | 1 | 127,808 | 78,24 | 0 |
| A, Identity | 2 | 75,004 | 133,33 | 0 |
| B, Modell | 1 | 164,616 | 60,75 | 10.000 |
| B, Modell | 2 | 139,761 | 71,55 | 10.000 |

Die Laufzeitverhältnisse der fünf A-Paare lagen bei 1,698, 1,720, 1,720, 1,662 und 1,686.
Je Profil stimmten die fachlichen Ergebnisse überein. Alle Läufe endeten ohne offene oder mehrfach übernommene
Aufträge. Die Rechtezähler von Profil B erreichten ausgehend von 3 den Stand 10.003.

## Messaufbau

Der gemessene Commit ist `3b500650f6587130777f16ed3f6358667670c49f` auf Basis von `98d91439a`.
Die produktiven Teilnehmer, das geschützte Testmaterial und die Auswertung sind im
[Slice-Plan](../../../planning/in-progress/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md)
beschrieben. Jede Messung startete auf einer eigenen Fachkopie. Der A-Aufbau prüfte die gemeinsame Verwahrung
mit einer frischen JVM vor deren Freigabe. B startete mit der Modellkomposition. Die Image-Digests und gemessenen
Prozess-, Speicher- und CPU-Zuteilungen stehen im [Laufprotokoll](skalierung-slice-564/voll.txt).

Auf dem Rechner `legion7i16` mit Intel Core i9-13900H, 20 logischen CPUs und 31,1 GB liefen Datenbank und
Worker auf den logischen CPUs 2, 4 und 6, die Steuerung auf CPU 8. Das externe PostgreSQL-Archiv war an
CPU 10 mit 2 GiB gebunden. Der Hilfsdienst für den Zertifikatsstatus teilte diesen Kern und erhielt 256 MiB.
Ein Replikat hatte einen Worker-Thread, eine Übernahmegröße von 16 und zehn Poolverbindungen. Aufbau, Seed,
Kopieren des Ausgangsbestands, Gegenproben und Auswertung lagen außerhalb der Laufzeitmessung.
Für den gesamten Messaufruf nennt das Protokoll 17:49:32 bis 18:38:30 UTC.

Der Host führte während des Rasters weitere begrenzte Arbeiten aus. Die [Parallelzeiten](skalierung-slice-564/last.tsv)
und die Hoststichproben des Laufs dokumentieren die Überschneidungen. Die beiden projektfremden Docker-Container
waren der lokale Registry-Dienst und ein BuildKit-Dienst.

## Einrichtung und Gegenproben
- Der reguläre A-Aufbau setzte einen Vermerk im eigenen Probemandanten. Eine zweite JVM las ihn, der Purger
  entfernte ihn und eine frische Sitzung sah die leere Liste. Mit abweichendem Purger-Kennwort blieb der über
  den Writer gesetzte Vermerk bis zum regulären Purge lesbar.
- Die Statusprobe beobachtete die Antworten für Blatt und Zwischenstelle nach der frischen A-Verbindung. Der
  fremde Vertrauensanker und der fehlende Lookup-Bestand führten jeweils zum erwarteten Fehler vor der Freigabe.
- Zwei Projekte desselben Nutzers öffneten gleichzeitig ihre eigenen Archive. Die geschützte Vergleichsprobe
  lieferte unterschiedliche Kennwerte der Verwahrung. Der Abbruch eines Launchers entfernte dessen Container,
  Netz, Volumes und privaten Pfad. Seine Protokoll- und CSV-Dateien blieben erhalten. Das andere Projekt erreichte
  anschließend die erwarteten vier Ausgänge der Marken-Vorprobe.
- Die Rechteprüfung verglich die effektiven Tabellen- und Schemarechte und erreichbare Rollen. Der befristete
  Entzug von INSERT in einer rückgerollten Prüftransaktion wurde erkannt. Der fehlerhafte Aufbau mit kollidierender
  Schemadefinition endete vor dem Laden. In einer getrennten Kopie meldete die lesende Abfrage für den Writer
  synthetisch ein zusätzliches UPDATE auf der Vermerktabelle. Das unveränderte Soll wies dies mit Status 1 vor
  dem Starten eines Workers ab. Die Datenbankrechte entsprachen dem regulären Aufbau.
  Die Suche nach dem frischen Wegwerfmaterial in Projektdaten, Prozessen,
  Protokollen und Ausgaben blieb ohne Treffer. Die Kontrollprobe mit einem erzeugten Testkennwort schlug an.
- Die Belegreservierung wies denselben Pfad, eine Berichtsdatei als Hauptziel, einen Nachfahren im Markenverzeichnis,
  einen Symlink und einen weiteren Namen derselben Datei in beiden Startreihenfolgen ab. Disjunkte Ziele konnten
  gleichzeitig reserviert und anschließend erneut genutzt werden.

Vor der Korrektur des B-Vergleichs ergab die erste B-Zelle 10.000 Wertabweichungen. Die lesende Kontrolle
der gespeicherten Werte bestätigte JSONB-Strings und Gleichheit des dekodierten Inhalts. Im kleinen Raster
auf dem angegebenen Messstand meldeten anschließend beide Profile für einen absichtlich abweichenden Wert
genau einen Fehler. Alle vier Läufe mit je 64 Aufträgen bestanden fachlich. Die A-Quote dieses kurzen Laufs
war 0,860 und ergab Sensorstatus 1. Das vollständige Raster oben trägt den Skalierungsnachweis.

[Laufdaten, Prüfsummen und Vorproben](skalierung-slice-564/README.md)

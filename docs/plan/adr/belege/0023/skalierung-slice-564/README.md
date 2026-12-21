# Rohbelege des Skalierungsrasters mit Archiv

Das vollständige Raster lief mit fester CPU-Zuordnung und fünf Paaren je Profil. Parameter,
Zuteilung, Versionen und Startzeit jeder Zelle enthält das [Protokoll](voll.txt). Die Optionen
für die Wiederholung beschreiben der [Sensor](../../../../../../harness/sensors/skalierungsmessung.md)
und der [Messbericht](../messbericht-slice-564.md).

| Datei | Inhalt |
|---|---|
| [voll-laeufe.tsv](voll-laeufe.tsv) | Ergebnis, Digest, Dauer und Laufmittel jeder der 20 Zellen |
| [messdaten.tar.gz](messdaten.tar.gz) | Ungekürzte Rechte- und Katalog-CSV des vollen Rasters sowie Marker und Sperrsicht der Vorproben |
| [last.tsv](last.tsv) | Beginn, Ende und Grenzen der zeitgleichen Hostläufe in UTC |
| [klein.txt](klein.txt) und [klein-laeufe.tsv](klein-laeufe.tsv) | Kleines Raster und Befund für je einen abweichenden A- und B-Wert |
| [b-vorbefund.txt](b-vorbefund.txt) und [b-wertlesung.txt](b-wertlesung.txt) | Befundauszug des früheren B-Laufs und Lesung des gespeicherten Werts |
| [markenvorprobe.txt](markenvorprobe.txt) und [sperrenprobe.txt](sperrenprobe.txt) | Erwartete Ausgänge der Markenerzeugung und echte PostgreSQL-Sperrsicht |
| [parallelstart.txt](parallelstart.txt) und [abbruch.txt](abbruch.txt) | Zwei getrennte Projekte und geregelter Abbruch eines Launchers |
| [teilstart.txt](teilstart.txt) | SQL-Fehler beim Einrichten auf frischem Bestand, Prüfung der Ausgaben |
| [rechte-gegenprobe.txt](rechte-gegenprobe.txt) | Ungekürztes Protokoll der synthetischen UPDATE-Antwort mit Abweisung vor der Freigabe |
| [belegansprueche.txt](belegansprueche.txt) | Kollisionsprüfung der Belegpfade |
| [sha256.txt](sha256.txt) | Prüfsummen der abgelegten Rohbelege |

Der Hauptlauf und die Vorproben verwendeten die vom Repository gepinnten Images. Die Zeilen
`ZUTEILUNG` halten den Digest der jeweiligen PostgreSQL- bzw. Temurin-Instanz fest.
Das Roharchiv enthält die vollständigen CSV-Dateien als `voll.rechte.csv` und `voll.katalog.csv`.
`markendaten/` und `sperrendaten/` bewahren die vom jeweiligen Lauf ausgegebenen Manifest-, TSV- und JFR-Dateien.
Pfade in den Originalprotokollen bezeichnen die Ausgaben auf dem Messrechner.

Das [Protokollarchiv](protokolle.tar.gz) hält die ursprünglichen Bytes der sechs Launcherprotokolle.
Die lesbaren Textfassungen entfernen Leerraum an den Zeilenenden.

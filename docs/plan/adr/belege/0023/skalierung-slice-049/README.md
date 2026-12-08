# Belege zu Slice 049

Der [Messbericht](../messbericht-slice-049.md) beschreibt Messung und Rechenweg.
Die Ablage folgt [MR-001](../../../../../../harness/conventions/MR-001-belege-der-adrs.md).

## Vollmessung

| Rohbeleg | Inhalt |
|---|---|
| [hauptlauf.txt](protokoll/hauptlauf.txt) | vollständiges Protokoll des Messstands 3cb76851 mit allen Zuteilungen, Laufurteilen und Gegenproben |
| [hauptlauf.txt.laeufe.tsv](protokoll/hauptlauf.txt.laeufe.tsv) | zwanzig Ergebnisse mit Laufzeit, Ergebnisdigest und getrennten Sperranteilen |
| [hauptlauf.txt.rechte.csv.gz](protokoll/hauptlauf.txt.rechte.csv.gz) | alle 425.060 Ausleihzeilen mit beiden Sperren und Commit-/Rollback-Marken, Gzip |
| [hauptlauf.txt.katalog.csv.gz](protokoll/hauptlauf.txt.katalog.csv.gz) | alle 200.030 produktiven Ladeprüfungen, Gzip |
| [hauptlauf-statistik.json](protokoll/hauptlauf-statistik.json) | aus den Roh-CSV berechnete Werte je Lauf |
| [host.txt](protokoll/host.txt) und [host-samples.txt](protokoll/host-samples.txt) | Host-Snapshots und 30-s-Stichprobe von K2–K9 |
| [nebenlauf-readmes.txt](protokoll/nebenlauf-readmes.txt) und [fremder-container-b.txt](protokoll/fremder-container-b.txt) | dokumentierte Nebenarbeit |
| [sensor-exit.txt](protokoll/sensor-exit.txt) und [make-exit.txt](protokoll/make-exit.txt) | Sensorstatus 1 für den Schwellenbefund und äußerer GNU-Make-Exit 2 |
| [betreiberentscheidung.md](protokoll/betreiberentscheidung.md) | bestätigte Beibehaltung der beiden Entscheidungen und Diagnose der Leistungslücke |

[SHA256SUMS](protokoll/SHA256SUMS) enthält die Prüfsummen der neun unveränderten Rohdateien. Zum Vergleich der
beiden großen CSV-Dateien zuerst Gzip dekodieren. [SHA256SUMS-GZIP](protokoll/SHA256SUMS-GZIP) prüft
die abgelegten komprimierten Dateien direkt. Gzip enthält die vollständigen CSV-Zeilen und erhält ihre Reihenfolge.

Beide Profile entstanden über die Driving Ports. A und B haben je fünf Paare mit 10.000 Aufträgen. Der
Probe- und der Vollstand unterscheiden sich in Planungsdokumenten und der Hilfezeile von Make.
Die gemessenen Quellen, SQL-/Schemaressourcen, Methoden und die Make-Rezeptzeile sind bytegleich.

## Vorproben und Gate

- [Funktionstest](protokoll/funktion.txt) mit vier Aufträgen je Profil und Replikatzahl.
- [Probe](protokoll/probe.txt) mit 1000 Aufträgen je Profil und Replikatzahl,
  [Laufdaten](protokoll/probe.txt.laeufe.tsv),
  [Rechte-CSV](protokoll/probe.txt.rechte.csv.gz) und [Katalog-CSV](protokoll/probe.txt.katalog.csv.gz).
  Die Testmaschine hatte protokollierte Fremdlast. Die Vorprobe dient dem Funktionsnachweis.
- [Koordinator-Gegenprobe](protokoll/koordinator.log) und ihr [Aufrufskript](protokoll/koordinator-probe.sh).
  Das Skript benötigt den auf `3cb76851` gebauten Messklassenpfad der Regel
  `make skalierungsmessung`. Es nimmt das Repository-Verzeichnis und den Pfad eines leeren
  Belegverzeichnisses als Argumente und erzeugt eine getrennte PostgreSQL-Instanz für die Fälle.
- [make gates auf 3cb76851](protokoll/gates-3cb76851.log), Exit 0.

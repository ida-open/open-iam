# Skalierungsmessung und Diagnose der Neuberechnung

`make skalierungsmessung` misst die produktiven PostgreSQL-Profile A und B mit einem und zwei Replikaten.
Es verwendet die gepinnten Images der [Compose-Umgebung](../../referenzanwendung/compose-messung.yaml).
Das Protokoll und die CSV-/TSV-Dateien bleiben bei fachlichem Befund oder technischem Abbruch erhalten.

## Diagnosemodus

```bash
MESSUNG_DIAGNOSE=an make skalierungsmessung AUFTRAEGE=1000 PROTOKOLL=/tmp/skalierung-diagnose.log
```

Drei Aus/An-Paare in Profil A vergleichen dieselben Bestandskopien mit zwei Replikaten. Profil B prüft
zusätzlich die Markierung der wirksamen Rechtezähler-Schreiboperationen. Die monotone Koordinatorzeit
beginnt bei der Freigabe und endet bei der ersten Abfrage mit terminalem Auftragsstand. Die Aufnahme
startet vor der Freigabe und zeichnet die Fachmarker während des Laufs auf. Stopp, Dump, Export und
Prüfung folgen nach dem Zeitfenster. Beide Betriebsarten prüfen fachlich Schreib-Commits, Rechtezähler,
Audit-Kette und Ergebnisse.

Der An-Modus speichert JFR, Endmanifest und geprüfte Intervalle je Replikat im Verzeichnis
`<PROTOKOLL>.marken`. Die Zeitdatei jedes Laufs enthält Betriebsart und Koordinatorfenster. Das Endmanifest
prüft Folge und Zählwerk unabhängig vom JFR-Dump. Zeitintervalle gelten nur lokal in einer JVM. Die
Restzeit eines Elternfensters zieht die Vereinigung seiner direkten Kinder ab. Summen über Fäden und
Replikate beschreiben belegte Kapazitätszeit. Die Puffereinstellungen des gepinnten JDK gelten für die
JFR-Aufnahme, deren Zielgröße auf 16 MiB begrenzt ist. Vollständigkeit bleibt auch bei Chunk-Verlust
ein eigenes Prüfkriterium.

## Isolierte Gegenproben

```bash
MESSUNG_DIAGNOSE=sperren make skalierungsmessung PROTOKOLL=/tmp/skalierung-sperren.log
MESSUNG_DIAGNOSE=vorprobe make skalierungsmessung PROTOKOLL=/tmp/skalierung-vorprobe.log
```

Die Sperrprobe speichert die Backend-Zuordnung für Advisory-, Relations- und Zeilenkonflikte mit
JFR und PostgreSQL-Sperrsicht. Die Vorprobe verwendet absichtlich unvollständige Aufnahmen, prüft
den Aus-Pfad ohne JFR und unterscheidet Fehler beim Start und beim Dump. Beide benutzen kleine
isolierte Bestände außerhalb des Messfensters.

## Ausgänge

Der direkte Sensorstatus meldet mit Exit 0 Erfolg, mit Exit 1 einen fachlichen Befund und mit Exit 2 einen
technisch ungültigen oder abgebrochenen Lauf. GNU Make meldet auf seiner Ebene Erfolg oder Rezeptfehler.
Die fachliche Auswertung liest den direkten Sensorstatus oder den Schlussdatensatz `ENDE … status=`.
Ein Abbruch vor dem Schlussdatensatz wird anhand des Protokolls als technischer Abbruch erkannt. Bei einem
Fehler in der Aufzeichnung bleibt das bereits ermittelte fachliche Ergebnis im Protokoll und im Lauf-TSV
überprüfbar. · seit wave-003-persistenz — Durchsetzung: Review.

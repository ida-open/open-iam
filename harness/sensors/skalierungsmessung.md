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
Audit-Kette und Ergebnisse. Vor dem Start vergleicht der Sensor für jedes Objekt die offenen Eingangsursachen und
ihre Jobzuordnung. Der Nachrichtendigest umfasst Typ, Mandant, Nachrichten-ID und Nutzbytes mit ihren Längenfeldern.

Der An-Modus speichert JFR, Endmanifest und geprüfte Intervalle je Replikat im Verzeichnis
`<PROTOKOLL>.marken`. Die Zeitdatei jedes Laufs enthält Betriebsart und Koordinatorfenster. Das Endmanifest
prüft Folge und Zählwerk unabhängig vom JFR-Dump. Zeitintervalle gelten nur lokal in einer JVM. Die
Restzeit eines Elternfensters zieht die Vereinigung seiner direkten Kinder ab. Summen über Fäden und
Replikate beschreiben belegte Kapazitätszeit. Die Puffereinstellungen des gepinnten JDK gelten für die
JFR-Aufnahme, deren Zielgröße auf 16 MiB begrenzt ist. Vollständigkeit bleibt auch bei Chunk-Verlust
ein eigenes Prüfkriterium.

Die Ergebnisprüfung liest im Legacy-Profil die Textspalten und im registrierten Modell die JSON-Strings.
Die Wertgegenprobe schreibt einen fachlich falschen Anzeigenamen in der jeweiligen Speicherdarstellung.

## Betriebsports der Profile

Profil A verwendet die produktive Identity-Komposition. Ein weiteres PostgreSQL-Archiv läuft mit einem eigenen
Kern (`MESSUNG_KERN_ARCHIV`, Voreinstellung 5) und 2 GiB außerhalb der Worker- und Steuerungskerne. Ein lokaler
Statusdienst beantwortet die Zertifikatsprüfung. Jede A-JVM liest die laufbezogenen Lookup-Schlüssel, den
öffentlichen Vertrauensanker und ihre zwei getrennten Archivzugänge. Vor dem Messfenster prüft der Launcher
Verbindung, Statusantworten, den Lookup-Portvertrag, effektive Rollenrechte und Setzen, Lesen und Entfernen einer
getrennten Probemarke. Eine transaktionale Gegenprobe entzieht dem Writer ein benötigtes Recht. Die Prüfung
muss den Entzug erkennen. Der Abschluss durchsucht die laufbezogenen Kommandoausgaben, Rohbelege und Containerdaten
nach dem Wegwerfmaterial. Der Modus `MESSUNG_DIAGNOSE=einrichtungsfehler` führt mit einer kollidierenden
Schemadefinition zum technischen Abbruch während der Einrichtung.
Profil B nutzt seine eigenen Compose-Clients. Das Protokoll nennt die tatsächliche Zuteilung. Der Lauf reserviert
seine Berichtdateien einschließlich des Markenverzeichnisses bis nach dem Export beim Abbau.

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

## Durchsatz der Provisionierungsaufträge

```bash
make auftragsmessung AUFTRAGSPROTOKOLL=/tmp/auftragsmessung.tsv
```

Der Lauf misst die Bearbeitung der Aufträge ([Skript](../../tools/repo/auftragsmessung.sh)) gegen PostgreSQL
mit einem Ziel im Speicher
ohne Wartezeit: mit einem und zwei Replikaten, je mit neuen und mit unveränderten Konten. Daneben ändert ein Faden
fortlaufend Identitäten. Jeder Lauf führt einen eigenen Mandanten. Das Protokoll nennt je Lauf Aufträge und Änderungen
je Sekunde, die mittlere Warte- und Haltezeit am Rechtezähler in Mikrosekunden und die Zahl seiner Sperren. Das Skript
nennt danach den Median je Reihe. Der Lauf prüft den Endstand: jeder Auftrag `VERIFIED`, je Identität ein Konto im Ziel.

Grenze: Beide Replikate laufen in einer JVM mit je eigenem Vorrat an Verbindungen; Kerne teilt der Lauf nicht zu. Die
Werte taugen zum Vergleich zweier Stände auf demselben Rechner. Einen Zielwert gibt es nicht.

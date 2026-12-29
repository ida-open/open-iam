# Verifikation von slice-645

**Stand** `7dc9aa3b5` auf `slice-645`, verglichen mit `40aafb159` und dem Plan §1–3.
Geprüft gegen die Bezüge des Plans, die Teststufen und die Bindung der Abschlussläufe aus dem Codebericht.

## Plan und Lieferung

Die drei Lieferpunkte betreffen die Basiskomposition nach SPEC-466. Der Diff enthält die vier geplanten
Durchstichdateien und den Unitfall in der Engine. Die Größenangabe von höchstens vier Kotlin-Dateien
zählt den in §3 eingeplanten Unitfall zusätzlich zu den vier Durchstichdateien zu knapp.
Der Hauptcode bleibt auf dem Basisstand. Die verteilte Wiederholung liegt bei slice-512,
die weiteren Szenarien bei slice-646 und slice-706.



**A1** Die sieben Ablehnungen prüfen Pfad und aktiven Stand.
Der Grenzfall schreibt den Text.
Der verlorene Pfad trifft alle sieben Fälle, die strengere Tiefe trifft die Annahme.

**A2** Division, beide Rundungsvorzeichen und Abrunden prüfen die gespeicherten Werte.
Die geänderte Präzision und Rundung treffen den Wertetest.

**A3** Die Grenzwerte werden gespeichert.
Beim Fehler bleiben Objekt und Outbox gleich, der Auftrag steht nach einem Versuch auf PENDING.
Der Unitfall erkennt das Entfernen der Skalenprüfung.

**A4 und A5** Die Länge zählt Codepunkte vor der Normalisierung, der Ausschnitt endet am Textende.
Monatsende und volle Monate werden einzeln verglichen.
Die Gegenproben treffen den Wertetest.

**A6 und A7** Zweite Schreibung und gemeinsamer Zyklus haben eigene Fehlercodes.
Die abgeschwächte Paketprüfung lässt eine erwartete Ausnahme ausfallen.

**A8** Zwei wartende Prozesse gehen der Freigabe voraus.
Die Gegenprobe verletzt die Eindeutigkeit des Gewinners.

**A9** Die Änderung nennt beide Pakete in Reihenfolge, jede Rückschreibung ihr Paket.
Die Gegenproben zeigen die fehlende zweite Auswertung und die fremde Paketkennung.


## Sensoren und Übergabe

Das Protokoll von `make gates` und `make spec-abdeckung` auf `e0b2c1a61` weist sieben zusätzliche Fälle,
4489 Fälle mit Kennung und null Matrixbefunde aus. `make stempel-check` meldet gültige Stempel und
keine offene Integrations- oder Generatoreinheit. Danach ändern sich Stempel der Referenzanwendung,
Sensorbeschreibung, Plan und Review. Die sechs Fälle der drei neuen Klassen im positiven XML haben
keinen Fehler und keine Überspringung. Die Mutationen liefen teils gebündelt.
Der Codebericht enthält keinen offenen Befund.

Die drei Lieferpunkte sind belegt. Zur Closure gehören die E2E-Targets auf dem Übernahmestand,
die Gates auf main, die aktualisierte Matrix, die Risikoausgänge, Register und Lerneintrag.
Die drei Paarungen prüft die Wellen-Closure.

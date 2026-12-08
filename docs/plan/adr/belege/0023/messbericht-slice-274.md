# Messbericht zu Slice 274 — Zeitzerlegung der Neuberechnung

Die größte wiederkehrende Differenz in Bestand A liegt in der übrigen Schreibzeit. Sie ergibt sich aus der
Schreibtransaktionszeit abzüglich der beiden gemessenen Sperrwarteintervalle und des JDBC-Commits. Pro bestätigtem
Schreib-Commit steigt sie im Median von **1,416 auf 2,385 ms**.
Die sonstigen Verbindungsabschnitte steigen von **2,216 auf 2,682 ms**. Beide Größen
steigen in allen fünf Paaren. Die Marker grenzen diese Abschnitte ein. Die einzelnen SQL-Operationen und ihre
Serverwartezeiten bleiben offen.

## Messgrundlage

Der Bericht wertet den eingefrorenen [Primärbeleg zu Slice 049](skalierung-slice-049/README.md) auf Mess-Commit
`3cb76851d3a09796959bdbd6c755f7273ccefb67` offline aus. Die zehn A-Läufe umfassen je 10.000 Aufträge der
Legacy-Basiskomposition ohne aktives Policy-Modell, mit `anzeigename/1.0.0`, aktiver Audit-Kette und
geteiltem Rechtezähler. Auftragseffekte, Ergebnisdigest, Rechte-Δ0, Restbestand 0 und Mehrfachübernahmen 0
sind in Primärprotokoll und Laufdaten belegt. Die neuen Summen stammen aus den einzelnen Ausleihmarken.

Je Worker-Replikat liefen ein Workerfaden, Übernahmegröße 16, zehn Verbindungen, 30 Sekunden Wartegrenze
und 30 Minuten Höchstalter. PostgreSQL 19.0 lief mit `fsync` und `synchronous_commit` auf CPU 2, 4 und 6
gemeinsam mit den Workern. Die Steuerung lief auf CPU 8. Das Protokoll bindet PostgreSQL- und
Eclipse-Temurin-Image per Digest, Temurin 21.0.13.1+2-LTS und den Gradle-Pin 9.9.3 im
[Gate-Protokoll](skalierung-slice-049/protokoll/gates-3cb76851.log). Der
[unabhängige Primärnachweis](../../../../reviews/2026-12-08-slice-049-verifikation.md)
ordnet die Fremdlast ein. Der README-Doku-Lauf auf anderen Kernen überlappte ein A-Messfenster.
Das negative Schwellenergebnis bleibt auch in der Sensitivitätsprüfung erhalten.

## Wandzeit und Verteilung

| Paar | 1 Replikat in s | 2 Replikate in s | Schreib-Commits bei 2 Replikaten |
|---:|---:|---:|---:|
| 1 | 60,780 | 41,224 | 4.992 / 5.008 |
| 2 | 61,177 | 40,571 | 4.992 / 5.008 |
| 3 | 63,206 | 39,919 | 4.976 / 5.024 |
| 4 | 63,703 | 42,120 | 5.040 / 4.960 |
| 5 | 63,682 | 41,527 | 5.008 / 4.992 |

Die Wandzeit ergibt sich je Lauf aus dem frühesten `angefordert` und dem letzten erfolgreichen Schreib-`commit_ende`.
Alle zehn Ergebnisse stimmen nanosekundengenau mit `dauer_ns` aus der Primär-TSV überein. Mit einem Replikat
entfallen alle 10.000 Schreib-Commits auf dasselbe Replikat. Das Verhältnis der Laufmediane bleibt
**1,533224 bei Ziel 1,600**. Replikatzeiten überlappen zwischen Replikaten. Die pro Auftrag normierte Summe
aller Replikatfenster hat einen Median von 6,321 ms bei einem und 8,245 ms bei zwei Replikaten.
Sie beschreibt zusammengezählte Replikatzeit.

## Zerlegung je Zeitklasse

Median und Spannweite in Millisekunden je Schreib-Commit, über die fünf Laufwerte jeder Konfiguration.
Ein Laufwert ist die Summe der Replikatzeiten der jeweiligen Klasse, geteilt durch 10.000.
Die [exakten Zeiten je Paar und Replikat](skalierung-slice-274/auswertung.tsv) stehen in Nanosekunden.
Der [maschinelle Vergleich](skalierung-slice-274/vergleich.tsv) enthält die einzelnen Spannweiten und die
Richtung der fünf Paardifferenzen. „5/5 höher“ bezieht sich auf den jeweiligen Zwei-Replikat-Lauf im selben Paar.

| Zeitklasse | 1 Replikat Median [Spannweite] | 2 Replikate Median [Spannweite] | Paare |
|---|---:|---:|---|
| Vorlauf | 0 [0–0] | 0,0043 [0,0005–0,0051] | 5/5 höher |
| Nachlauf | 0 [0–0] | 0,0058 [0,0002–0,0094] | 5/5 höher |
| Verbindungsbeschaffung | 0,153 [0,147–0,159] | 0,261 [0,251–0,274] | 5/5 höher |
| Rückgabe | 0,009 [0,009–0,010] | 0,014 [0,014–0,016] | 5/5 höher |
| Lease-Übernahme | 0,496 [0,444–0,508] | 0,600 [0,573–0,603] | 5/5 höher |
| Sonstige Transaktionen | 2,216 [2,054–2,222] | 2,682 [2,588–2,769] | 5/5 höher |
| Abgebrochene Transaktionen | 0 [0–0] | 0 [0–0] | 5/5 gleich |
| Aufrufwarteintervall am Rechtezähler | 0,057 [0,055–0,059] | 0,090 [0,085–0,098] | 5/5 höher |
| Aufrufwarteintervall am Audit-Kettenkopf | 0,045 [0,042–0,047] | 0,144 [0,137–0,150] | 5/5 höher |
| JDBC-Commit | 1,938 [1,916–1,954] | 2,044 [2,035–2,056] | 5/5 höher |
| Übrige Schreibzeit | 1,416 [1,348–1,435] | 2,385 [2,272–2,435] | 5/5 höher |
| Überlappung im Replikat | 0 [0–0] | 0 [0–0] | 5/5 gleich |
| Zeit ohne beobachteten Verbindungsaufruf | 0,013 [0,013–0,014] | 0,022 [0,021–0,024] | 5/5 höher |

Die halboffenen Replikatfenster überdecken die gemeinsame Wandzeit. Vorlauf endet beim ersten lokalen
`angefordert`. Nachlauf beginnt beim letzten lokalen Schreib-`commit_ende` und umfasst auch eine danach liegende
Rückgabe innerhalb der Wandzeit. Für die dazwischenliegende Mitte zerlegen `angefordert`, `erhalten`,
`commit_ende` beziehungsweise `rollback_ende` und `geschlossen` jede Verbindungsleihe. Bei
erfolgreichen Schreibvorgängen begrenzen `rechte_angefragt`/ `rechte_erhalten`,
`kopf_angefragt`/ `kopf_erhalten` und `commit_beginn`/ `commit_ende` die drei ausdrücklich ausgewiesenen
Teilintervalle. Die übrigen Teile der Schreibtransaktion bilden die übrige Schreibzeit. Der Auswerter
weist überlappende Intervalle genau einmal als Überlappung aus und bildet die unbesetzte Zeit über die
Intervallvereinigung. Jede der 15 Replikatzeilen schließt exakt zur Wandzeit.

Die separat beobachtete Regelpaketprüfung liegt bei 1,740 ms [1,613–1,758] bzw. 1,964 ms [1,907–2,020] pro
Schreib-Commit. Grundlage sind die pro Lauf summierten Differenzen `ende − beginn` der Katalog-CSV,
einschließlich der Ladeprüfungen zu Beginn, geteilt durch 10.000. Die Katalogfenster können sich mit den
Verbindungsabschnitten überschneiden und bleiben außerhalb der disjunkten Summe.

## Aussagegrenze

Die übrige Schreibzeit hat mit 0,970 ms die größte Differenz der Klassenmediane. Sie umfasst mehrere
Operationen innerhalb einer Transaktion. Für die zusätzliche Zeit in sonstigen Transaktionen von 0,466 ms
ist die Aufteilung nach Operation ebenfalls offen. Verbindungsbeschaffung umfasst die Leihe samt möglicher
Wartezeit, Validierung und JDBC-Aufwand. Die SQL-Warteintervalle umfassen den Umlauf zur Datenbank und
die JDBC-Commit-Zeit den gesamten Aufruf. Die Restzeit erlaubt keine Zuordnung zu CPU, Scheduling, Polling
oder unmarkierter Arbeit. Die Nanosekundenprüfung belegt die Rechenidentität der publizierten Marken.
Aus den Zeitklassen folgen weder eine isolierte Warteursache noch ein erreichbarer Speedup.

Die [Betreiberentscheidung](skalierung-slice-049/protokoll/betreiberentscheidung.md) behält
[ADR-0045](../../0045-aenderungen-zu-eigenen-gunsten.md) und
[ADR-0023](../../0023-audit-aufbewahrung-und-manipulationserkennung.md) bei. Der Schwellenwert bleibt bei 1,600.
Die Verringerung der Leistungslücke braucht eine getrennte Beobachtung der einzelnen Operationen. Die
[reproduzierbare Gegenprobe](skalierung-slice-274/README.md) belegt die Zeitgrenzen und die Ablehnung
ungültiger Eingaben.

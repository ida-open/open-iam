# Slice 572 · Schlussurteil zum korrigierten Nachlauf

**31.12.2026 · Architect · [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) bleibt
  unverändert bestätigt.**
Die Messpflicht aus 572 §§2–3 ist erfüllt. Der korrigierte Nachlauf auf `0411455de`
trägt den Produktivcode bis `f521936f7`. Profil A erreicht mit **1,72620230** das
Ziel von 1,6. Der Messauslöser ist im ersten Nachlauf eingetreten. Die Ursache des
Unterschieds und der Anteil der Bestätigung bleiben offen.

## Ergebnis am Lieferstand

| Profil | Replikate | Median s | Aufträge/s | Bindungssitzungen je Lauf | Warteanteil Rechte | Warteanteil Kette |
|---|---:|---:|---:|---:|---:|---:|
| A | 1 | 177,992343840 | 56,18 | 1 | 0,32 % | 0,53 % |
| A | 2 | 103,112099886 | 96,98 | 2 | 0,31 % | 0,95 % |
| B | 1 | 248,341815294 | 40,27 | 1 | 0,27 % | 0,42 % |
| B | 2 | 205,376734050 | 48,69 | 2 | 36,11 % | 0,24 % |

Je Zeile fünf Läufe zu je 10.000 Aufträgen. Der Quotient der Dauermediane
177992343840 / 103112099886 entscheidet für A gemäß SPEC-203 Nr. 2.
In B ist 1,20920131 ein Vergleichswert ohne Quotenziel. Die beiden Warteanteile
sind jeweils der Median der fünf Verhältnisse von Wartezeit zu Schreibtransaktionszeit.
In jedem A-Lauf übersteigt die Haltezeit am Kettenkopf die Wartezeit. Für die
frühere Zielverfehlung ist weiterhin weder die Dominanz der Kettenwartezeit nach
[ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) noch der Rechtezähler als Ursache nach
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) belegt.

In allen 20 Läufen zählt jedes Replikat je eine zusätzliche Bindungssitzung und
genau so viele bestätigte Schreibvorgänge wie abgeschlossene Commits. Insgesamt
sind das **200.000 bestätigte Rückschreibungen** in 30 Replikatwerten. Alle
Ergebnisprüfungen bestehen ohne Rollback, Restbestand oder Mehrfachübernahme.
Der Rechtevorschub je Lauf beträgt null in A und 10.000 in B. Je Profil gilt
derselbe Ergebnisdigest über alle zehn Kopien der korrigierten Reihe.
A besteht 30/30 und B 19/19 Gegenproben. Sensorstatus 0 um 09:12:22 MEZ,
Archivprüfung PASS und äußerer Make-Exit 0 um 09:12:24 MEZ.

In der Übergabe stimmen die Prüfsummen von `572neu.txt`, `572neu.txt.laeufe.tsv`,
`neu2.log`, `neu2-stats.tsv`, `neu2-mediane.tsv`, `neu2-parallel.txt` und
`paths-neu` mit `neu2-SHA256SUMS` überein. Die Ableitung aus dem Laufprotokoll
mit `v-review/stats.awk` liefert die übergebenen Einzelzeilen. Die nach Dauer
und Warteanteilen jeweils getrennt sortierten Werte bestätigen die Mediane.

## Einordnung des Auslösers

Der Vorlauf mit Faktor 1,53459254 lag bereits unter der Quote. Der erste Nachlauf
mit 1,34783763 verfehlte das Ziel nach Einführung der Sitzungsbestätigung. **Damit
ist der Messauslöser von [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md)
  eingetreten.** Der korrigierte Nachlauf löst ihn
bei erreichtem Ziel nicht erneut aus. Die Reihen bleiben getrennte Beobachtungen.
Eine vermischte Stichprobe oder die Auswahl des günstigeren Werts trägt das Urteil
nicht. Die an der Startausleihe geänderte Prüfung des Verzeichnisses verlangt die
korrigierte Reihe für den Lieferstand.

Gegenüber dem ersten Nachlauf sank der Durchsatz in A mit einem Replikat von 60,31
auf 56,18 Aufträge/s und stieg mit zweien von 81,28 auf 96,98. Die CPU-Stichproben
auf den logischen CPUs 1–3 reichen in A im Vorlauf von 67 bis 100 Prozent, im ersten
Nachlauf von 41 bis 99 und im korrigierten Nachlauf von 49 bis 75 Prozent.
Zeitgleiche Arbeiten sind in `neu2-parallel.txt` und in den Inventaren
des Messprotokolls dokumentiert. Die geänderte Last und der geänderte Stand lassen
die Ursache offen. Je Replikat arbeitet ein Faden mit eigener Bindungssitzung.
Konkurrenz mehrerer Fäden auf derselben Sitzung wird darin nicht isoliert.

Der Schutz bis zum Commit bleibt für das sichere Austragen und die Vollständigkeit
der Löschbindung erforderlich. Die unabhängige Neubewertung des Schreibwegs nach
[ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) und der Quellen nach
  [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md) sowie die Nachweispflichten von
  [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md)
bleiben bestehen. Der korrigierte Nachlauf belegt die erfassten Rückschreibungen.
Die übrigen Transaktionseinstiege gehören zu K3.

Slice 819 behält die Wiederholung und die zeitliche Trennung von Sperren,
Bestätigung und übriger Arbeit unter aktivem Schutz. §6 von 572 und die Beobachtungen
zum Aufwand und zur Fremdlast führen die Ursache als offen. In §7 und im
Auslöserabgleich der Welle beide Nachläufe samt Urteil nennen. Die Veröffentlichung
erfordert weiterhin den eigenen Lauf mit Gegenproben in Slice 513 gemäß
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
SPEC-121 und SPEC-203. Eine fehlende, ungültige oder zielverfehlende Pflichtmessung
sperrt die Veröffentlichung.

## Standbindung

Der Messstand ist `0411455de45f0460885533b693f25c5d2b328c95`. Die Pfadliste
[des Nachlaufs](../plan/adr/belege/0137/nachlauf-2/pfade.txt) stimmt mit dem Delta vom Hauptzweig-Vorgänger
`24c68a5bf168834af71f77c39bc49baf7edfb0fc` überein. Nach einem Rebase sind
Vorgänger und Pfadliste zusammen zu nennen. Die Zeitwerte bleiben dem Messstand
zugeordnet.

**Die Reihe trägt den Produktivcode bis `f521936f7beea27796bbf7787442cef0f1cda412`**
einschließlich des E2E-Stands `272f27a37c175ab08ff1d5840473b31080a3d59d`. Der
Prüfmaßstab für 572 §3 umfasst auch die Startausleihen. Die zusätzliche SQL-Prüfung
der Verzeichnisidentität vor der Sperre ist bereits enthalten. Sie war der Anlass
für den neuen Nachlauf. Der in [der Neubewertung](2026-12-31-slice-572-architekt-trigger-v3.md) dokumentierte
Abgleich bis `081b37623` trägt die späteren Korrekturen am Adapter.

- Die direkte Bindung der Systemkataloge trifft auf der sauberen Verbindung
  dieselben Relationen. Die PostgreSQL-Fälle prüfen dies vor dem Anlegen der
  Namenszwillinge. Anzahl und Reihenfolge der SQL-Zugriffe, Cache, Argumente,
  Sperrfolge und Transaktionsgrenzen im regulären Start bleiben erhalten. Die
  lokale Auswahl des Schemas und die präzisere Fehlerbehandlung ändern die
  gemessene Aufgabe nicht.
- Die geänderte Auswahl in der Veröffentlichung des Modellprofils läuft beim
  Aufbau des Ausgangsbestands vor der Kopie für den einzelnen Messlauf. Der
  reguläre Inhalt der Vorlage bleibt gleich. Weitere Änderungen betreffen
  Wartungswege außerhalb der gemessenen Arbeit.
- Von `081b37623` bis `272f27a37` betreffen die Änderungen Tests, Sensorbeschreibung
  und Planung. Bis `f521936f7` folgen ausschließlich sieben Stempeldateien.
  Die produktiven Quellsätze, Messskripte und Auswertung sind in diesem Delta
  unverändert. Spätere Änderungen am Messweg benötigen einen neuen Standabgleich.

## Gegenproben und Reichweite

Der technische Beleg zur Katalogidentität umfasst `v-review/ready` und die
Gegenprobe `v-review/catalog2` in der Übergabe. Für V-4 belegen die beiden
Fälle der Veröffentlichung die Notwendigkeit beider Bedingungen. Bei bloßer
Sichtbarkeit übersieht die Vorfassung die verdeckte Tabelle in `public`.
Die auf `public` beschränkte Variante unter `v-review/public` übersieht die
sichtbare fremde Tabelle. Im zweiten Versuch zählt ausschließlich das gezielte
JUnit-Ergebnis vom 31.12.2026 um 08:42:55 MEZ mit einem erwarteten Fehlschlag
in zwei Fällen. Der Testfilter ließ die Vertragssuite aus. Der deshalb fehlende
Vertragsbericht führte zum Fehler des Wrappers. Die reguläre Fassung besteht
beide Fälle auch nach Aufteilung der Tests.

Der erneute Lauf mit den aufgeteilten Fällen nach `v-split.log` enthält die
erfolgreiche PostgreSQL-Integration. Die beiden direkten Klassen bestehen mit
15 und 14 Fällen. Der Gatelauf in `v-split-gates.log` auf `f521936f7` war
erfolgreich. Die Prüfsummen beider Protokolle stimmen mit
[der Nachschau](2026-12-31-slice-572-code-nachschau-belege.md) überein. Getrennte Belege für E2E,
Verifikation und die weiteren Kriterien der Abnahme bleiben erforderlich.
Das Urteil wertet übergebene Laufdaten und eigene Archivvergleiche aus.
Es wurden keine eigenen Test- oder Messläufe gestartet.

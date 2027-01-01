# Neuberechnung mit Identitätsprüfung des Modulverzeichnisses

**Zweiter Nachlauf am 31.12.2026.** Profil A erreicht mit **1,72620230** das Ziel von 1,6.
Der Messauslöser aus dem ersten Nachlauf zu
[ADR-0137](../../0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) bleibt eingetreten.

## Messstand und Vergleich

Der [zweite Nachlauf](README.md) prüft die Schreibbindung auf `0411455de`. Beim Registrieren
prüft `PostgresInstallationManifestStore.write` die Identität des Verzeichnisses und der Sperrzeile
vor der Sperre mit einer zusätzlichen SQL-Abfrage. Die Registrierung gehört zum Start beider
Replikatprofile. `Laufmessung.kt` misst von der frühesten Anforderung einer erfassten Ausleihe
bis zum letzten Schreib-Commit. Die zusätzliche Abfrage fällt in dieses Fenster.
Die [früheren Reihen](messbericht-slice-572.md) belegen den jeweiligen Messstand.
Der Vergleich vor der Anbindung bleibt der Vorlauf auf `d5a7ba804`.

## Ergebnisse

Je Profil und Replikatzahl laufen fünf Einzelmessungen mit je 10.000 Aufträgen. Der Median ist der
dritte aufsteigend geordnete Wert von `LAUF dauer_ns` im [Protokoll](nachlauf-2/protokoll.txt).
Sekunden ergeben sich durch Division durch 10⁹, Aufträge pro Sekunde aus 10.000 × 10⁹ geteilt
durch die Mediandauer in Nanosekunden. Die Warteanteile je Lauf sind 100 × `rechte_warten_summe`
bzw. `kette_warten_summe` geteilt durch `schreib_tx_summe` aus `COMMIT_ZEITEN_NS`.
Je Spalte steht der Median der fünf Anteile. Die Sitzungen summieren `bindungssitzungen` aus
`GRUNDEINSTELLUNG` je Lauf über die Replikate.

| Profil | Replikate | Median s | Aufträge/s | Zusätzliche Bindungssitzungen | Warteanteil Rechte | Warteanteil Kette |
|---|---:|---:|---:|---:|---:|---:|
| A | 1 | 177,992343840 | 56,18 | 1 | 0,32 % | 0,53 % |
| A | 2 | 103,112099886 | 96,98 | 2 | 0,31 % | 0,95 % |
| B | 1 | 248,341815294 | 40,27 | 1 | 0,27 % | 0,42 % |
| B | 2 | 205,376734050 | 48,69 | 2 | 36,11 % | 0,24 % |

Maßgeblich für die Quote von Profil A ist der Quotient der Mediandauern mit einem und zwei Replikaten.
Für A gilt 177992343840 / 103112099886 = **1,72620230** gerundet. `QUOTE` nennt gerundet 1,726.
Profil B hat nach `SPEC-203` Nr. 2 a) kein Quotenziel.

## Bestätigungen und Ergebnisprüfung

Die [Statistik](nachlauf-2/statistik.tsv) ordnet jeder Zeile der
[Laufdaten](nachlauf-2/laeufe.tsv) die Replikatwerte aus dem Protokoll zu.
In Profil A stimmen die 15 Werte von `bestaetigte_schreibvorgaenge` aus `GRUNDEINSTELLUNG`
mit `abgeschlossene_commits` aus `AUFTEILUNG` je Replikat überein. Fünf Paare zu je zwei
Läufen mit 10.000 Aufträgen ergeben 100.000 bestätigte Rückschreibungen mit Outbox.
`PRUEFUNG` und `LAUF_EXIT` belegen zehn erfolgreiche Läufe mit demselben Ergebnisdigest,
ohne Restbestand, Mehrfachübernahme oder Rechtevorschub. `alle_rollback` ist jeweils null.
Die 30 A-Gegenproben unter `GEGENPROBE` ergaben das erwartete Ergebnis.
In B stimmen ebenfalls alle 15 Replikatwerte mit den Schreib-Commits überein. Alle zehn Läufe
bestanden ohne Rollback, Restbestand oder Mehrfachübernahme mit einem Rechtevorschub von
10.000 je Lauf. Zusammen belegen A und B damit 200.000 bestätigte Rückschreibungen mit Outbox.
`AUSWERTUNG` bestätigt denselben Ergebnisdigest innerhalb jedes Profils. Alle 19 Gegenproben
in B bestanden. Die Archivprüfung meldete `PASS`, `ENDE` den Status 0 und Make den Exit 0.

## Fremdlast und Aussagegrenze

Die [Aufzeichnung der Umgebung](nachlauf-2/umgebung.txt) belegt Start, Buchung und Zuteilung.
Die erste Anfrage für 16,25 GiB zuzüglich 2 GiB Reserve endete vor einer Buchung ohne Messlauf.
Der zweite Aufruf startete um 07:57:14 MEZ mit einem Budget von 12,5 GiB und 900 % CPU.
Der Bau erhielt 5 GiB, vor Compose sank die Grenze auf 2 GiB. Nur zur Schemaerzeugung ohne
Replikate und Steuerung durfte sie nach Kontrolle der laufenden Dienste bis auf 4 GiB steigen.
Zur Messung entfielen bis zu 10,25 GiB auf die Dienste und 2,25 GiB auf Aufruf und Aufsicht.
Die kleinste und größte Stichprobe über `cpu1` bis `cpu3` unter `AUSLASTUNG` in A betragen
49 und 75 Prozent.
In B reichen die entsprechenden Stichproben von 53 bis 96 Prozent.
Der Aufruf wartete 0,025 s und lief 4.509,876 s bis 09:12:24 MEZ (`wait` und `elapsed`).

In A überlappten Integrationsläufe und ihre Gegenproben mit der Messung. Um 08:19:37 MEZ
während A-lauf4-r1 kam eine fremde Prüfung hinzu. In B liefen beide Gateläufe, die getrennte
Prüfung der Veröffentlichungsbedingung und die Wiederholung der aufgeteilten Tests. Der serielle
Embedded-Durchstich begann während B-lauf2-r1. Weitere externe Prüfungen sind im Prozessbild
belegt. Die Zeitfenster je Lauf reichen von `LAUF start_ns` bis zur Summe aus `start_ns` und
`dauer_ns`, jeweils als Nanosekunden seit der Unix-Epoche in MEZ umgerechnet.
Der Aufbau isoliert die Messdienste in eigenen Containern. Die übrigen Prozesse können dieselben
Prozessorkerne nutzen. Die Zeitangaben belegen Überschneidungen, keine einzelne Ursache.

## Entscheidung und Reichweite

Der Architect bestätigt nach der PostgreSQL-Kontrolle die Übertragbarkeit auf `3c8e6a0db`.
In der regulären Umgebung erreichen die qualifizierten Katalogabfragen dieselben Relationen.
Parameter, Filter, Caches, Sperren, Reihenfolge und Anzahl der SQL-Anweisungen beim erfolgreichen
Start bleiben erhalten. Die Prüfung verdeckter Tabellen betrifft den Aufbau der Vorlage vor dem
Start der Messreplikate. Bis `f521936f7` ist der Produktivcode anschließend unverändert.

Gegenüber dem ersten Nachlauf sank der Durchsatz mit einem Replikat von 60,31 auf 56,18 Aufträge/s
und stieg mit zweien von 81,28 auf 96,98 Aufträge/s. Die beiden Nachläufe unterscheiden sich in
Produktstand und Fremdlast. Sie bleiben getrennt. Ihr Vergleich isoliert den Aufwand der
Sitzungsbestätigung nicht. Jedes Replikat benutzt eine eigene Sitzung.
Der Architect bestätigt am 31.12.2026 die Entscheidung unverändert. Die Messpflicht von Slice 572
ist erfüllt. Der Messauslöser tritt im korrigierten Lauf nicht erneut ein. Die Ursachenklärung und
die Reproduzierbarkeit der Quote bleiben in Slice 819 offen. Die Release-Prüfung trägt Slice 513.

Die lokale Messung liegt nach
[ADR-0071](../../0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 4
außerhalb von `make gates`. Das Mindestziel aus
[LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)
und die gesonderte Release-Messung mit Pflichtgegenproben nach `SPEC-121` und `SPEC-203` bleiben bestehen.
